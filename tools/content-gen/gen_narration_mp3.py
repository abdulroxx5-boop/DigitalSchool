#!/usr/bin/env python3
"""
Build-time narration placeholder clips for Digital School.

Every clip this tool writes is a **synthetic placeholder**, never a human recording:
it is labelled as such inside the file (ID3v2 TIT2) and in `NarrationRegistry`
(`synthetic = true`), and the ledger in `docs/REMAINING_WORK.md` keeps the real
recording task open until a person records the lines.

Two modes:

  # 1) fill every registry entry that has no clip yet (the normal mode)
  python3 tools/content-gen/gen_narration_mp3.py --from-registry
  python3 tools/content-gen/gen_narration_mp3.py --from-registry --dry-run

  # 2) legacy demo: write ten hand-listed silent single-frame MP3s into a directory
  python3 tools/content-gen/gen_narration_mp3.py <out_dir>

Mode 1 reads `NarrationRegistry` through `verify_narration.load_registry()` (one source of
truth for the caption ↔ asset contract), and only ever *creates missing* files — existing
clips are never overwritten, so recorded audio is never clobbered.

Clip profile matches what already ships: MPEG-1 Layer III, 56 kbps, mono, 44100 Hz, with a
length that follows the caption (a syllable-toned placeholder per word). Encoding needs the
optional `lameenc` wheel (`pip install lameenc`); without it the tool says so loudly and
falls back to a silent single frame, which is a *valid but inaudible* clip.

The synthesis is deterministic — seeded from the caption text and language — so re-running
the tool reproduces byte-identical files.

Structure of the emitted MPEG-1 Layer III frame (44100 Hz, stereo, 128 kbps):
  header (32 bits) + side_info (32 bytes, stereo) + scalefactors (silence) + main_data
All multi-bit fields packed MSB-first.
"""

import hashlib
import math
import os
import random
import struct
import sys

SAMPLE_RATE = 44100
BITRATE = 128  # kbps
MODE = "stereo"

# Bitrate index table for MPEG-1 Layer III (ISO 11172-3 Table B.1)
BITRATE_INDEX = {32: 0, 40: 1, 48: 2, 56: 3, 64: 4, 80: 5, 96: 6,
                 112: 7, 128: 8, 160: 9, 192: 10, 224: 11, 256: 12, 320: 13}
SAMPLE_RATE_INDEX = {44100: 0, 48000: 1, 32000: 2}
MODE_CODE = {"stereo": 0b00, "joint_stereo": 0b01, "dual_channel": 0b10, "single_channel": 0b11}

# Scalefactor bands for MPEG-1 Layer III long blocks, 44100 Hz (21 bands + sfb21)
SFB_LONG_44100 = [0, 4, 8, 12, 16, 20, 24, 30, 38, 46, 56, 68, 80, 96, 114, 134, 158, 186, 220, 258, 300, 344]


class BitWriter:
    def __init__(self):
        self.bits = []
    def write(self, value, n):
        for i in range(n - 1, -1, -1):
            self.bits.append((value >> i) & 1)
    def align_to_byte(self):
        while len(self.bits) % 8:
            self.bits.append(0)
    def bytes(self):
        self.align_to_byte()
        out = bytearray()
        for i in range(0, len(self.bits), 8):
            byte = 0
            for b in self.bits[i:i + 8]:
                byte = (byte << 1) | b
            out.append(byte)
        return bytes(out)


def frame_header(bitrate=BITRATE, sample_rate=SAMPLE_RATE, mode=MODE):
    """MPEG-1 Layer III frame header, 4 bytes, protection bit=1 (no CRC)."""
    bw = BitWriter()
    bw.write(0x7FF, 11)          # frame sync (all ones)
    bw.write(0b11, 2)            # ID = MPEG-1
    bw.write(0b01, 2)            # Layer = III
    bw.write(1, 1)               # protection bit = 1 (no CRC)
    bw.write(BITRATE_INDEX[bitrate], 4)
    bw.write(SAMPLE_RATE_INDEX[sample_rate], 2)
    bw.write(0, 1)               # padding
    bw.write(0, 1)               # private
    bw.write(MODE_CODE[mode], 2) # mode = stereo
    bw.write(0, 2)               # mode extension
    bw.write(0, 1)               # copyright
    bw.write(1, 1)               # original
    bw.write(0, 2)               # emphasis
    return bw.bytes()


def side_info_stereo():
    """Side info for MPEG-1 Layer III stereo, 2 granules x 2 channels, 32 bytes."""
    bw = BitWriter()
    bw.write(0, 9)               # main_data_begin
    bw.write(0, 3)               # private bits (stereo)
    for granule in range(2):
        for channel in range(2):
            bw.write(0, 12)      # part2_3_length (no Huffman data for silence)
            bw.write(0, 9)       # big_values
            bw.write(1, 4)       # scalefac_compress (long block, 4 bits/rescale factor)
            bw.write(0, 1)       # window_switching_flag (long block)
            bw.write(0b000, 3)   # table_select[0]
            bw.write(0b000, 3)   # table_select[1]
            bw.write(0b000, 3)   # table_select[2]
            bw.write(0b000, 3)   # subblock_gain[0]
            bw.write(0b000, 3)   # subblock_gain[1]
            bw.write(0b000, 3)   # subblock_gain[2]
            bw.write(0, 1)       # scalefac_scale
            bw.write(1, 1)       # count1table_select
    bw.align_to_byte()
    return bw.bytes()


def scalefactors_stereo():
    """Scalefactors for silence: 2 granules x 2 channels x 21 bands. Value chosen so quantized
    samples are zero (any scalefactor works when big_values=0); use mid-range to be safe."""
    out = bytearray()
    # scalefac_l[21] per granule/channel, each 4 bits -> packed
    sf = [10] * 21  # arbitrary non-zero scalefactor
    for granule in range(2):
        for channel in range(2):
            # pack 4 bits per band, 21 bands -> 42 nibbles = 21 bytes (last nibble padded)
            nibbles = sf + [0]  # 22 nibbles
            for i in range(0, len(nibbles), 2):
                hi = nibbles[i]
                lo = nibbles[i + 1] if i + 1 < len(nibbles) else 0
                out.append((hi << 4) | lo)
    return bytes(out)


def id3_tag(title):
    """ID3v2.4 tag labelling the clip as synthetic. Returns bytes.

    Written as v2.4 on purpose: in v2.4 the *frame* size is synchsafe, which is what this
    function writes (v2.3 requires a plain big-endian frame size, so a v2.3 header here made
    mp3 parsers report "ID3v2 frame claims to be larger than the whole rest of the tag").
    """
    text = title.encode("utf-8")
    # ID3 header
    header = bytearray(b"ID3\x04\x00\x00\x00\x00\x00")  # ver4, rev0, no flags
    # TIT2 frame: <frame id><size 4 bytes synchsafe><flags 2><encoding><text>
    frame_id = b"TIT2"
    encoding = b"\x03"  # UTF-8 (valid in v2.4)
    body = encoding + text
    size = len(body)
    # synchsafe size (4 bytes, 7 bits each)
    s = [(size >> 21) & 0x7F, (size >> 14) & 0x7F, (size >> 7) & 0x7F, size & 0x7F]
    frame = frame_id + bytes(s) + b"\x00\x00" + body
    # update header size (total tag size = 10 + frame)
    tag_size = 10 + len(frame)
    header[6:10] = bytes([(tag_size >> 21) & 0x7F, (tag_size >> 14) & 0x7F,
                          (tag_size >> 7) & 0x7F, tag_size & 0x7F])
    return bytes(header) + frame


def make_mp3(title):
    data = frame_header() + side_info_stereo() + scalefactors_stereo()
    return id3_tag(title) + data


# ---------------------------------------------------------------------------
# Placeholder clip synthesis (mode 1)
# ---------------------------------------------------------------------------

CLIP_SAMPLE_RATE = 44100
CLIP_BITRATE = 56  # kbps, mono — the profile of every clip currently bundled
MAX_CLIP_SECONDS = 8.0

# Rough speaking pitch per language, Hz. Deliberately different so the English and
# Urdu placeholder of the same page do not sound identical.
VOICE_BASE_HZ = {"en": 236.0, "ur": 186.0}


def _words(text):
    """Split a caption into speakable word units for both scripts."""
    import re

    parts = re.split(r"[\s\u060c\u06d4\u061f\u06dd]+", text.strip())
    return [p for p in parts if p.strip(" .!?,;:،۔!?—-")]


def _syllables(word, language):
    """Rough syllable count — enough to make the clip length follow the caption."""
    letters = len([c for c in word if c.isalpha() or "\u0600" <= c <= "\u06ff"])
    if language == "ur":
        return max(1, round(letters / 2.6))
    return max(1, round(letters / 3.0))


def synth_pcm(text, language, sample_rate=CLIP_SAMPLE_RATE):
    """Deterministic speech-like placeholder PCM (16-bit mono little-endian).

    One short tone per syllable, pitch drifting down the sentence, with attack/release
    envelopes so the clip has no clicks. This is *not* intelligible speech — it is the
    labelled placeholder that stands in until a human records the line.
    """
    rng = random.Random(int(hashlib.sha256(f"{language}|{text}".encode("utf-8")).hexdigest()[:12], 16))
    base = VOICE_BASE_HZ.get(language, 220.0)
    words = _words(text) or [""]
    syl_units = sum(_syllables(w, language) for w in words) or 1

    syl_ms, gap_ms, word_ms = 118.0, 34.0, 96.0
    total_ms = syl_units * syl_ms + max(0, syl_units - 1) * gap_ms + max(0, len(words) - 1) * word_ms + 320.0
    scale = min(1.0, MAX_CLIP_SECONDS * 1000.0 / total_ms)
    syl_ms *= scale
    gap_ms *= scale
    word_ms *= scale

    def tone(freq, ms, amp, drift):
        n = int(sample_rate * ms / 1000.0)
        out = []
        for i in range(n):
            t = i / sample_rate
            phase = 2 * math.pi * freq * t * (1.0 + drift * t)
            v = math.sin(phase) + 0.34 * math.sin(2 * phase) + 0.12 * math.sin(3 * phase)
            # attack / release envelope, no hard edges
            a = min(1.0, (i / sample_rate) / 0.008)
            r = min(1.0, ((n - i) / sample_rate) / 0.035)
            out.append(v * a * r * amp)
        return out

    samples = []
    syl_index = 0
    for w_i, word in enumerate(words):
        for _ in range(_syllables(word, language)):
            pitch = base * rng.uniform(0.86, 1.22) * (1.0 - 0.012 * syl_index)
            amp = rng.uniform(0.72, 1.0)
            samples += tone(pitch, syl_ms, amp, rng.uniform(-0.004, 0.006))
            samples += [0.0] * int(sample_rate * gap_ms / 1000.0)
            syl_index += 1
        samples += [0.0] * int(sample_rate * word_ms / 1000.0)
    samples += [0.0] * int(sample_rate * 0.18)

    if not samples:
        samples = [0.0] * int(sample_rate * 0.2)
    peak = max(abs(s) for s in samples) or 1.0
    gain = 0.30 / peak
    fade = int(sample_rate * 0.010)
    pcm = bytearray()
    for i, s in enumerate(samples):
        v = s * gain
        if i < fade:
            v *= i / fade
        elif i > len(samples) - fade:
            v *= max(0.0, (len(samples) - i) / fade)
        pcm += struct.pack("<h", max(-32767, min(32767, int(v * 32767))))
    return bytes(pcm)


def encode_mp3(pcm, sample_rate=CLIP_SAMPLE_RATE):
    """Encode mono PCM to MP3, or return None when no encoder is installed."""
    try:
        import lameenc  # noqa: PLC0415 - optional dependency, imported on demand
    except ImportError:
        return None
    enc = lameenc.Encoder()
    enc.set_bit_rate(CLIP_BITRATE)
    enc.set_in_sample_rate(sample_rate)
    enc.set_channels(1)
    enc.set_quality(2)
    return bytes(enc.encode(pcm)) + bytes(enc.flush())


def placeholder_clip(text, language, asset_name=""):
    """Bytes of a labelled synthetic placeholder clip for one caption."""
    label = (
        "SYNTHETIC build-time placeholder (not a human recording) "
        f"[{language}] {asset_name}: {text[:80]}"
    )
    body = encode_mp3(synth_pcm(text, language))
    if body is None:
        # Valid but inaudible — loud on purpose, see the module docstring.
        print(
            "  WARNING: lameenc is not installed — writing a SILENT single-frame clip for "
            f"{asset_name}. Install `pip install lameenc` and re-run to get an audible "
            "placeholder.",
            file=sys.stderr,
        )
        return make_mp3(label)
    return id3_tag(label) + body


def from_registry(dry_run=False):
    """Create every bundled clip the registry references but that is missing on disk."""
    sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
    import verify_narration  # noqa: PLC0415 - same directory, single source of truth

    entries = verify_narration.load_registry()
    created = []
    silent = []
    present = 0
    for entry in entries:
        path = os.path.join(verify_narration.ROOT, "app/src/main/assets", entry["asset"])
        if os.path.isfile(path):
            present += 1
            continue
        name = os.path.basename(entry["asset"])
        data = placeholder_clip(entry["text"], entry["language"], name)
        if not data.startswith(b"ID3"):  # pragma: no cover - defensive
            silent.append(name)
        created.append((entry["asset"], len(data)))
        if not dry_run:
            os.makedirs(os.path.dirname(path), exist_ok=True)
            with open(path, "wb") as handle:
                handle.write(data)
    verb = "would create" if dry_run else "created"
    print(f"registry entries: {len(entries)}   clips already present: {present}   {verb}: {len(created)}")
    for asset, size in created:
        print(f"  {verb} {asset} ({size} bytes)")
    if silent:
        print(f"  NOTE: {len(silent)} clip(s) written silent (no encoder available).")
    return 0


def main():
    if "--from-registry" in sys.argv:
        return from_registry(dry_run="--dry-run" in sys.argv)

    out_dir = sys.argv[1] if len(sys.argv) > 1 else "/tmp/narration-test"
    os.makedirs(out_dir, exist_ok=True)

    clips = [
        ("en", "lesson_counting_1_10_teach_1", "Lets count with Momo one two three synthetic placeholder"),
        ("en", "lesson_counting_1_10_pick_1", "Tap the number three synthetic placeholder"),
        ("en", "lesson_counting_1_10_teach_2", "Three dots together make a small group synthetic placeholder"),
        ("en", "lesson_counting_1_10_pick_2", "Tap the card with three dots synthetic placeholder"),
        ("en", "lesson_letter_a_teach", "This is capital A synthetic placeholder"),
        ("ur", "lesson_counting_1_10_teach_1", "Urdu counting teach one synthetic placeholder"),
        ("ur", "lesson_counting_1_10_pick_1", "Urdu tap number three synthetic placeholder"),
        ("ur", "lesson_counting_1_10_teach_2", "Urdu three dots small group synthetic placeholder"),
        ("ur", "lesson_counting_1_10_pick_2", "Urdu tap card three dots synthetic placeholder"),
        ("ur", "lesson_letter_a_teach", "Urdu capital A synthetic placeholder"),
    ]
    for lang, name, title in clips:
        folder = os.path.join(out_dir, lang)
        os.makedirs(folder, exist_ok=True)
        path = os.path.join(folder, f"{name}.mp3")
        with open(path, "wb") as f:
            f.write(make_mp3(title))
        print(f"wrote {path} ({os.path.getsize(path)} bytes)")


if __name__ == "__main__":
    main()
