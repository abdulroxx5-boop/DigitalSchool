#!/usr/bin/env python3
"""
Register the teach captions that shipped packs contain but `NarrationRegistry` does not know yet.

Why a tool and not hand-editing: a caption is only spoken when three things agree — the pack,
`NarrationRegistry` (exact full text + exact language) and an MP3 on disk. Hand-registering the
~50 captions of a content batch is exactly the place where a typo silently becomes a "no clip yet"
banner in the classroom. This tool derives every entry from the pack itself, so the registry can
never claim a line the pack does not ship, and never misses a line it does.

Honesty rules kept from the existing registry:
  - entries are `synthetic = true`; nothing here is presented as a human recording
    (that stays ledger R4),
  - only *missing* entries are appended — an existing entry is never rewritten, so a real
    recording, once registered, is never downgraded,
  - the asset name is derived from the lesson's own title and position, and collisions are
    resolved explicitly instead of silently sharing a clip,
  - after appending, run `gen_narration_mp3.py --from-registry` (creates only missing clips) and
    then `verify_narration.py`, which is the gate that proves caption ↔ entry ↔ file agree.

Usage:
  python3 tools/content-gen/sync_narration_registry.py --dry-run
  python3 tools/content-gen/sync_narration_registry.py
"""

import json
import os
import re
import sys
import unicodedata

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)

import verify_narration as v  # noqa: E402  (one source of truth for paths and normalization)

REGISTRY = v.REGISTRY
PACK_DIR = v.PACK_DIR


def slugify(text: str, fallback: str) -> str:
    """A file-name-safe english-ish slug from a lesson title; falls back when there is no Latin text."""
    lowered = unicodedata.normalize("NFKD", text).encode("ascii", "ignore").decode("ascii").lower()
    words = re.findall(r"[a-z0-9]+", lowered)
    slug = "_".join(words[:6])
    return slug or fallback


def kotlin_escape(text: str) -> str:
    return text.replace("\\", "\\\\").replace('"', '\\"').replace("$", "\\$")


def caption_sources() -> dict:
    """Every teach caption the packs ship, keyed by (language, normalized text) → asset name hint."""
    found: dict[tuple, dict] = {}
    for path in sorted(__import__("glob").glob(os.path.join(PACK_DIR, "core-en-ur-v*.json"))):
        with open(path, encoding="utf-8") as handle:
            pack = json.load(handle)
        pack_number = re.search(r"v(\d+)$", os.path.basename(path)[:-5])
        pack_tag = "p%s" % (pack_number.group(1) if pack_number else "x")
        for subject in pack.get("subjects", []):
            for chapter_index, chapter in enumerate(subject.get("chapters", []), start=1):
                for lesson_index, lesson in enumerate(chapter.get("lessons", []), start=1):
                    for step in lesson.get("steps", []):
                        caption = step.get("caption")
                        if not caption:
                            continue
                        title = lesson.get("title", {})
                        for language in ("en", "ur"):
                            text = v.normalize(caption.get(language) or "")
                            if not text:
                                continue
                            key = (language, text)
                            if key in found:
                                continue  # first lesson to ship a line owns the clip name
                            found[key] = {
                                "title": title.get("en") or title.get("ur") or lesson.get("id", "lesson"),
                                "pack": pack_tag,
                                "chapter": chapter_index,
                                "lesson": lesson_index,
                            }
    return found


def asset_name(ref: dict, language: str, taken: set) -> str:
    """lesson_<title-slug>_<pack>_c<chapter>_l<lesson>_teach.mp3, made unique without silent sharing."""
    base = "lesson_%s_%s_c%d_l%d_%s_teach" % (
        slugify(ref["title"], ref["pack"]),
        ref["pack"],
        ref["chapter"],
        ref["lesson"],
        language,
    )
    name, suffix = base, 2
    while name in taken:
        name = "%s_%d" % (base, suffix)
        suffix += 1
    taken.add(name)
    return "audio/narration/%s/%s.mp3" % (language, name)


def render_entry(text: str, language: str, asset: str) -> str:
    return (
        "        register(\n"
        "            Entry(\n"
        '                text = "%s",\n'
        '                language = "%s",\n'
        '                asset = "%s",\n'
        "                synthetic = true,\n"
        "            )\n"
        "        )\n" % (kotlin_escape(text), language, asset)
    )


def main() -> int:
    dry_run = "--dry-run" in sys.argv

    with open(REGISTRY, encoding="utf-8") as handle:
        source = handle.read()

    registered = {(e["language"], e["text"]) for e in v.load_registry()}
    owned_assets = {e["asset"] for e in v.load_registry()}
    taken_names = {os.path.basename(a)[:-4] for a in owned_assets}

    sources = caption_sources()
    missing = [(language, text) for (language, text) in sorted(sources) if (language, text) not in registered]
    if not missing:
        print("Registry already covers every teach caption in the packs — nothing to add.")
        return 0

    blocks = []
    for language, text in missing:
        asset = asset_name(sources[(language, text)], language, taken_names)
        blocks.append(render_entry(text, language, asset))
        print("  + %s  %s" % (language, text if len(text) < 72 else text[:69] + "..."))

    batch = (
        "\n        // Batch R7 (content growth, 2 January 2027): teach captions of the newly authored\n"
        "// chapters, registered from the packs by tools/content-gen/sync_narration_registry.py.\n"
        "// Still synthetic placeholders — human recording remains ledger R4.\n" + "".join(blocks)
    )

    if dry_run:
        print("\n--dry-run: %d entry(ies) would be added; nothing written." % len(blocks))
        return 0

    marker = "\n    }\n}\n"
    if not source.endswith(marker):
        print("REFUSED: %s does not end with the expected seedRegistry() closing." % REGISTRY)
        return 1
    source = source[: -len(marker)] + batch + marker
    with open(REGISTRY, "w", encoding="utf-8") as handle:
        handle.write(source)
    print("\nAdded %d registry entries to %s." % (len(blocks), REGISTRY))
    print("Next: python3 tools/content-gen/gen_narration_mp3.py --from-registry")
    print("Then: python3 tools/content-gen/verify_narration.py --report docs/NARRATION_COVERAGE.md")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
