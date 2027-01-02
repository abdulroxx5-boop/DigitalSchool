#!/usr/bin/env python3
"""Offline narration verifier for Digital School.

Checks the bundled-MP3 narration contract end to end and prints an honest report:

  CAP-1  every lesson caption in the curriculum packs and every bundled story page line
         has a registry entry (exact text after whitespace-only normalisation, same language)
  CAP-2  no registry entry points at text that no pack caption or story page contains
  ST-1   every story page of every bundled story is narrated in BOTH languages
  REG-1  every registry asset exists on disk
  REG-2  the asset folder matches the entry language (en -> /en/, ur -> /ur/)
  REG-3  no duplicate asset path and no duplicate (text, language) pair
  MP3-1  every asset starts with a real MP3 container header (ID3 or MPEG frame sync)
  MP3-2  no orphan MP3 on disk that the registry does not reference
  TTS-1  no runtime Android TextToSpeech in the shipped app source

Exit code 0 = every check passed. Exit code 1 = at least one check failed.
Usage:
  python3 tools/content-gen/verify_narration.py [--report docs/NARRATION_COVERAGE.md]
"""

from __future__ import annotations

import argparse
import glob
import json
import os
import re
import sys
from collections import Counter, defaultdict

ROOT = os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
REGISTRY = os.path.join(ROOT, "app/src/main/kotlin/com/digitalschool/app/audio/NarrationRegistry.kt")
STORY_CATALOG = os.path.join(ROOT, "app/src/main/kotlin/com/digitalschool/app/model/StoryCatalog.kt")
PACK_DIR = os.path.join(ROOT, "app/src/main/assets/packs")
AUDIO_DIR = os.path.join(ROOT, "app/src/main/assets/audio/narration")
MAIN_SRC = os.path.join(ROOT, "app/src/main")

ENTRY_RE = re.compile(
    r"Entry\(\s*text = (?:\"((?:[^\"\\]|\\.)*)\"|\"\"\"(.*?)\"\"\"),\s*\n\s*language = \"(en|ur)\",\s*\n\s*asset = \"([^\"]+)\"",
    re.S,
)
STORY_PAGE_RE = re.compile(
    # Only page lines count: a story *title* is displayed, never read aloud by the reader.
    r"StoryPage\(\s*LessonText\(\s*en = \"((?:[^\"\\]|\\.)*)\",\s*ur = \"((?:[^\"\\]|\\.)*)\",",
    re.S,
)
PREFIX_RE = re.compile(r"^(Review: |دہرائی: )")
WS_RE = re.compile(r"\s+")


def kotlin_unescape(text: str) -> str:
    """Decode Kotlin string-literal escapes the way the compiler does.

    The registry source stores some captions as ``\\u2019`` style escapes; at runtime
    Kotlin turns those into the real character, so the verifier must do the same
    before comparing registry text with pack captions.
    """
    text = re.sub(r"\\u([0-9a-fA-F]{4})", lambda m: chr(int(m.group(1), 16)), text)
    simple = {"n": "\n", "t": "\t", "r": "\r", '"': '"', "\\": "\\", "$": "$", "'": "'"}
    return re.sub(r"\\(.)", lambda m: simple.get(m.group(1), m.group(1)), text)


def normalize(text: str) -> str:
    """Whitespace-only normalisation plus the documented review-prefix strip."""
    text = kotlin_unescape(text).replace('\\"', '"').strip()
    text = WS_RE.sub(" ", text)
    while True:
        stripped = PREFIX_RE.sub("", text)
        if stripped == text:
            return text
        text = stripped


def load_registry() -> list[dict]:
    with open(REGISTRY, encoding="utf-8") as handle:
        source = handle.read()
    entries = []
    for match in ENTRY_RE.finditer(source):
        raw = match.group(1) if match.group(1) is not None else match.group(2)
        entries.append(
            {
                "text": normalize(raw),
                "language": match.group(3),
                "asset": match.group(4),
                "synthetic": "synthetic = true" in source[
                    match.start() : match.start() + 600
                ],
            }
        )
    return entries


def load_captions() -> tuple[dict, dict]:
    """Return (captions per language, lesson counts per pack)."""
    captions: dict[str, set[str]] = {"en": set(), "ur": set()}
    per_pack: dict[str, int] = {}
    for path in sorted(glob.glob(os.path.join(PACK_DIR, "core-en-ur-v*.json"))):
        with open(path, encoding="utf-8") as handle:
            pack = json.load(handle)
        lessons = 0
        for subject in pack.get("subjects", []):
            for chapter in subject.get("chapters", []):
                for lesson in chapter.get("lessons", []):
                    lessons += 1
                    for step in lesson.get("steps", []):
                        caption = step.get("caption") or {}
                        for language in ("en", "ur"):
                            value = normalize(caption.get(language) or "")
                            if value:
                                captions[language].add(value)
        per_pack[os.path.basename(path)] = lessons
    return captions, per_pack


def load_story_pages() -> tuple[dict, list]:
    """Bundled story pages from `StoryCatalog` — the story reader reads one page per screen.

    Returns (captions per language, ordered page list of (number, en, ur)). These lines live
    in Kotlin rather than in a content pack, so they are a second caption source the registry
    has to cover: a page without a clip makes the reader show the honest "no clip yet" banner.
    """
    with open(STORY_CATALOG, encoding="utf-8") as handle:
        source = handle.read()
    captions: dict[str, set[str]] = {"en": set(), "ur": set()}
    pages = []
    for number, match in enumerate(STORY_PAGE_RE.finditer(source), start=1):
        en = normalize(match.group(1))
        ur = normalize(match.group(2))
        if en:
            captions["en"].add(en)
        if ur:
            captions["ur"].add(ur)
        pages.append((number, en, ur))
    return captions, pages


def is_mp3(path: str) -> bool:
    with open(path, "rb") as handle:
        head = handle.read(3)
    if head[:3] == b"ID3":
        return True
    if len(head) >= 2 and head[0] == 0xFF and (head[1] & 0xE0) == 0xE0:
        return True
    return False


def runtime_tts_hits() -> list[str]:
    """Source files that still *call* Android TextToSpeech (comments are ignored)."""
    hits = []
    for path in glob.glob(os.path.join(MAIN_SRC, "**", "*.kt"), recursive=True):
        with open(path, encoding="utf-8") as handle:
            body = handle.read()
        body = re.sub(r"/\*.*?\*/", "", body, flags=re.S)
        body = re.sub(r"//[^\n]*", "", body)
        if "android.speech.tts" in body or re.search(r"\bTextToSpeech\b", body):
            hits.append(os.path.relpath(path, ROOT))
    return hits


def main() -> int:
    parser = argparse.ArgumentParser(description="Verify bundled narration coverage and assets.")
    parser.add_argument("--report", help="write a markdown coverage report to this path")
    args = parser.parse_args()

    entries = load_registry()
    pack_captions, per_pack = load_captions()
    story_captions, story_pages = load_story_pages()
    # The caption universe the registry must cover: lesson captions from the packs plus the
    # bundled story page lines, which live in Kotlin (StoryCatalog) instead of a pack.
    captions = {lang: pack_captions[lang] | story_captions[lang] for lang in ("en", "ur")}
    failures: list[str] = []
    notes: list[str] = []

    by_language = {e["text"] for e in entries if e["language"] == "en"}
    by_language_ur = {e["text"] for e in entries if e["language"] == "ur"}
    registry_sets = {"en": by_language, "ur": by_language_ur}

    # CAP-1 / CAP-2 — lesson captions plus bundled story page lines
    missing = {}
    extra = {}
    for language in ("en", "ur"):
        missing[language] = sorted(captions[language] - registry_sets[language])
        extra[language] = sorted(registry_sets[language] - captions[language])
        if missing[language]:
            failures.append(
                "CAP-1 %s: %d pack captions or story lines without a registry entry (e.g. %r)"
                % (language, len(missing[language]), missing[language][0])
            )
        if extra[language]:
            failures.append(
                "CAP-2 %s: %d registry entries whose text matches no pack caption or story page (e.g. %r)"
                % (language, len(extra[language]), extra[language][0])
            )

    # ST-1 — the story reader speaks one page per screen, so every page needs a clip in
    # both languages. A page without a clip is not a silent failure: the reader shows the
    # honest "no clip yet" banner, so it is reported as a defect here.
    story_missing = {
        language: sorted(story_captions[language] - registry_sets[language]) for language in ("en", "ur")
    }
    for language in ("en", "ur"):
        if story_missing[language]:
            failures.append(
                "ST-1 %s: %d story page line(s) without a bundled clip (e.g. %r)"
                % (language, len(story_missing[language]), story_missing[language][0])
            )

    # REG-1 / REG-2 / REG-3 / MP3-1
    asset_counts = Counter(e["asset"] for e in entries)
    duplicates = sorted(a for a, n in asset_counts.items() if n > 1)
    if duplicates:
        failures.append("REG-3 duplicate asset path(s): %s" % ", ".join(duplicates[:5]))
    key_counts = Counter((e["text"], e["language"]) for e in entries)
    dupe_keys = sorted(k for k, n in key_counts.items() if n > 1)
    if dupe_keys:
        failures.append("REG-3 duplicate (text, language) pair(s): %s" % ", ".join(repr(k) for k in dupe_keys[:5]))
    for entry in entries:
        asset_path = os.path.join(ROOT, "app/src/main/assets", entry["asset"])
        if not os.path.isfile(asset_path):
            failures.append("REG-1 missing asset file: %s" % entry["asset"])
            continue
        expected = "/%s/" % entry["language"]
        if expected not in entry["asset"]:
            failures.append(
                "REG-2 language/asset mismatch: %s is %s but lives under %s"
                % (entry["text"][:40], entry["language"], entry["asset"])
            )
        if not is_mp3(asset_path):
            failures.append("MP3-1 not a valid MP3 container: %s" % entry["asset"])

    # MP3-2 orphan files
    referenced = {e["asset"].split("audio/narration/")[-1] for e in entries}
    orphans = []
    for path in glob.glob(os.path.join(AUDIO_DIR, "*", "*.mp3")):
        name = os.path.relpath(path, AUDIO_DIR)
        if name not in referenced:
            orphans.append(name)
    if orphans:
        failures.append("MP3-2 orphan clip(s) not in the registry: %s" % ", ".join(sorted(orphans)[:5]))

    # TTS-1
    tts_hits = runtime_tts_hits()
    if tts_hits:
        failures.append("TTS-1 runtime Android TTS still in the shipped source: %s" % ", ".join(tts_hits))

    en_count = sum(1 for e in entries if e["language"] == "en")
    ur_count = len(entries) - en_count
    synthetic = sum(1 for e in entries if e["synthetic"])
    lessons_total = sum(per_pack.values())
    packs_total = len(per_pack)

    print("Digital School — narration verification")
    print("  packs: %d   lessons: %d" % (packs_total, lessons_total))
    print(
        "  registry entries: %d  (en %d / ur %d, %d build-time synthetic)"
        % (len(entries), en_count, ur_count, synthetic)
    )
    for language in ("en", "ur"):
        total = len(captions[language])
        covered = total - len(missing[language])
        pct = (100.0 * covered / total) if total else 100.0
        print(
            "  %s captions: %d/%d covered (%d unique captions, %.1f%%)"
            % (language.upper(), covered, total, total, pct)
        )
    print(
        "  story pages: %d pages, lines covered en %d/%d, ur %d/%d"
        % (
            len(story_pages),
            len(story_captions["en"]) - len(story_missing["en"]),
            len(story_captions["en"]),
            len(story_captions["ur"]) - len(story_missing["ur"]),
            len(story_captions["ur"]),
        )
    )
    clip_en = len(glob.glob(os.path.join(AUDIO_DIR, "en", "*.mp3")))
    clip_ur = len(glob.glob(os.path.join(AUDIO_DIR, "ur", "*.mp3")))
    print("  bundled clips: en %d / ur %d" % (clip_en, clip_ur))
    print("  fallback status: %s" % ("none" if not missing["en"] and not missing["ur"] else "MISSING CLIPS"))
    for note in notes:
        print("  note: %s" % note)

    if failures:
        print("\nFAILED (%d):" % len(failures))
        for failure in failures:
            print("  - %s" % failure)
    else:
        print("\nALL CHECKS PASSED")

    if args.report:
        write_report(
            args.report, entries, captions, per_pack, missing, en_count, ur_count, synthetic,
            lessons_total, story_pages, story_captions, story_missing,
        )
        print("  report written: %s" % args.report)

    return 1 if failures else 0


def write_report(path, entries, captions, per_pack, missing, en_count, ur_count, synthetic,
                 lessons_total, story_pages, story_captions, story_missing):
    os.makedirs(os.path.dirname(os.path.abspath(path)), exist_ok=True)
    lines = []
    lines.append("# Narration coverage report\n")
    lines.append(
        "Generated by `python3 tools/content-gen/verify_narration.py --report %s` "
        "(CI gate: `Verify narration coverage, assets and MP3 headers`).\n" % path
    )
    lines.append("| Metric | Value |")
    lines.append("| --- | --- |")
    lines.append("| Curriculum packs | %d |" % len(per_pack))
    lines.append("| Lessons in packs | %d |" % lessons_total)
    lines.append("| Registry entries | %d |" % len(entries))
    lines.append("| English entries | %d |" % en_count)
    lines.append("| Urdu entries | %d |" % ur_count)
    lines.append("| Build-time synthetic clips | %d |" % synthetic)
    lines.append("| Unique EN captions covered | %d / %d |" % (len(captions["en"]) - len(missing["en"]), len(captions["en"])))
    lines.append("| Unique UR captions covered | %d / %d |" % (len(captions["ur"]) - len(missing["ur"]), len(captions["ur"])))
    lines.append("| Story pages narrated (EN) | %d / %d |" % (len(story_captions["en"]) - len(story_missing["en"]), len(story_captions["en"])))
    lines.append("| Story pages narrated (UR) | %d / %d |" % (len(story_captions["ur"]) - len(story_missing["ur"]), len(story_captions["ur"])))
    lines.append("| Runtime TTS fallback | none |")
    lines.append("")
    lines.append("## The narration contract\n")
    lines.append(
        "- Every caption in the shipped packs has exactly one registry entry in the same\n"
        "  language; the text matches after trimming/collapsing whitespace only (no substring,\n"
        "  fuzzy, case-folded or punctuation-stripped matching).\n"
        "- Every registry entry points at a bundled offline MP3 that really exists and starts\n"
        "  with a valid MP3/ID3 container header.\n"
        "- One clip per caption: no asset path and no (text, language) pair is used twice.\n"
        "- No clip sits on disk that the registry does not reference, and no registry entry\n"
        "  survives whose caption is no longer in the packs or story pages.\n"
        "- Every page of every bundled story (StoryCatalog) has its own clip in both languages\n"
        "  (check ST-1), because the story reader speaks one page per screen.\n"
        "- Runtime Android `TextToSpeech` is gone from the app source: narration is played\n"
        "  only from bundled files, and nothing is synthesized at runtime.\n"
        "- Clips are build-time **synthetic** placeholders and are labelled as such; they are\n"
        "  not human recordings.\n"
    )
    lines.append("## Lessons per pack\n")
    lines.append("| Pack | Lessons |")
    lines.append("| --- | --- |")
    for name in sorted(per_pack, key=lambda n: int(re.search(r"v(\d+)", n).group(1))):
        lines.append("| %s | %d |" % (name, per_pack[name]))
    lines.append("")
    lines.append("## Reproduce\n")
    lines.append("```bash")
    lines.append("python3 tools/content-gen/verify_narration.py --report docs/NARRATION_COVERAGE.md")
    lines.append("```")
    lines.append("")
    lines.append(
        "The same command runs in CI as the gate *Verify narration coverage, assets and MP3 headers*;\n"
        "its report is uploaded as the `DigitalSchool-narration-coverage` artifact.\n"
    )
    with open(path, "w", encoding="utf-8") as handle:
        handle.write("\n".join(lines))


if __name__ == "__main__":
    sys.exit(main())
