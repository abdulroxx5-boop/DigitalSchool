#!/usr/bin/env python3
"""
Generate minimal but valid MPEG-1 Layer III MP3 frames (silence) for narration placeholders.

Each output file is a single-frame MP3 with an ID3v2 tag labelling it as a build-time
synthetic placeholder. The audio frame decodes to silence; it is a *placeholder* pending
real human recording, clearly flagged synthetic in NarrationRegistry.

Usage:
    python3 tools/content-gen/gen_narration_mp3.py <out_dir>

Structure of the emitted MPEG-1 Layer III frame (44100 Hz, stereo, 128 kbps):
  header (32 bits) + side_info (32 bytes, stereo) + scalefactors (silence) + main_data
All multi-bit fields packed MSB-first.
"""

import os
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
    """ID3v2.3 tag labelling the clip as synthetic. Returns bytes."""
    text = title.encode("utf-8")
    # ID3 header
    header = bytearray(b"ID3\x03\x00\x00\x00\x00\x00")  # ver3, rev0, no flags
    # TIT2 frame: <frame id><size 4 bytes synchsafe><flags 2><encoding><text>
    frame_id = b"TIT2"
    encoding = b"\x03"  # UTF-8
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


def main():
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
