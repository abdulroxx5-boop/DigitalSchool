#!/usr/bin/env python3
"""Wrap a @Composable screen body in the Phase P0 landscape frame.

Usage: python3 tools/design/wrap_screen_in_frame.py <file.kt> <funName> [frameArgument]

The helper is deliberately mechanical, but it is not naive: it lexes the Kotlin source so that
strings, character literals and comments never confuse the brace matching (a parameter default
such as `= {}) {` would otherwise close the function early). It refuses to touch a file it
cannot parse cleanly, so a human still reviews the diff.
"""

from __future__ import annotations

import re
import sys


def lex(text: str) -> list[tuple[int, int, str]]:
    """Return the code characters of the file as (line, column, char) tuples.

    String literals, character literals and comments are dropped; their contents can never
    change the structure of the code.
    """
    code: list[tuple[int, int, str]] = []
    line = 0
    column = 0
    index = 0
    length = len(text)
    while index < length:
        char = text[index]
        pair = text[index : index + 2]
        if pair == "//":
            while index < length and text[index] != "\n":
                index += 1
            continue
        if pair == "/*":
            index += 2
            while index < length and text[index : index + 2] != "*/":
                if text[index] == "\n":
                    line += 1
                    column = 0
                index += 1
            index += 2
            continue
        if char == '"':
            if text[index : index + 3] == '"""':
                index += 3
                while index < length and text[index : index + 3] != '"""':
                    if text[index] == "\n":
                        line += 1
                        column = 0
                    index += 1
                index += 3
                continue
            index += 1
            while index < length:
                if text[index] == "\\":
                    index += 2
                    continue
                if text[index] == '"':
                    index += 1
                    break
                if text[index] == "\n":
                    line += 1
                    column = 0
                index += 1
            continue
        if char == "'":
            index += 1
            while index < length:
                if text[index] == "\\":
                    index += 2
                    continue
                if text[index] == "'":
                    index += 1
                    break
                if text[index] == "\n":
                    line += 1
                    column = 0
                index += 1
            continue
        if char == "\n":
            line += 1
            column = 0
            index += 1
            continue
        code.append((line, column, char))
        column += 1
        index += 1
    return code


def find_signature(code: list[tuple[int, int, str]], func_name: str) -> int:
    """Index into ``code`` of the ``fun <name>(`` token."""
    pattern = re.compile(r"fun\s+" + re.escape(func_name) + r"\s*\(")
    for index in range(len(code) - 1):
        if code[index][2] != "f":
            continue
        window = "".join(char for _, _, char in code[index : index + 40])
        if pattern.match(window):
            return index
    raise SystemExit("function %s not found" % func_name)


def body_brace(code: list[tuple[int, int, str]], signature_index: int) -> int:
    """Index into ``code`` of the ``{`` that opens the function body."""
    depth = 0
    for index in range(signature_index, len(code)):
        char = code[index][2]
        if char == "(":
            depth += 1
        elif char == ")":
            depth -= 1
            if depth == 0:
                # the body opens after the closing parenthesis of the parameter list
                for probe in range(index + 1, len(code)):
                    if code[probe][2] == "{":
                        return probe
                raise SystemExit("function body does not open with a brace")
    raise SystemExit("could not find the end of the parameter list")


def matching_brace(code: list[tuple[int, int, str]], open_index: int) -> int:
    """Index into ``code`` of the ``}`` that closes the brace at ``open_index``."""
    depth = 0
    for index in range(open_index, len(code)):
        char = code[index][2]
        if char == "{":
            depth += 1
        elif char == "}":
            depth -= 1
            if depth == 0:
                return index
    raise SystemExit("no matching closing brace")


def wrap(path: str, func_name: str, argument: str | None) -> None:
    with open(path, encoding="utf-8") as handle:
        text = handle.read()
    lines = text.split("\n")
    code = lex(text)

    signature_index = find_signature(code, func_name)
    open_index = body_brace(code, signature_index)
    close_index = matching_brace(code, open_index)

    open_line = code[open_index][0]
    close_line = code[close_index][0]
    if open_line == close_line:
        raise SystemExit("%s: single-line body is not supported" % func_name)

    body = lines[open_line + 1 : close_line]
    indented = [("    " + line) if line.strip() else line for line in body]

    argument = "" if argument is None else argument
    opener = "    DsLandscapeFrame(%s) {" % argument if argument else "    DsLandscapeFrame {"

    new_lines = (
        lines[: open_line + 1]
        + [opener]
        + indented
        + ["    }"]
        + lines[close_line:]
    )

    with open(path, "w", encoding="utf-8") as handle:
        handle.write("\n".join(new_lines))
    print("wrapped %s in %s (%s)" % (func_name, path.split("/")[-1], argument or "default frame"))


if __name__ == "__main__":
    if len(sys.argv) < 3:
        raise SystemExit(__doc__)
    wrap(sys.argv[1], sys.argv[2], sys.argv[3] if len(sys.argv) > 3 else None)
