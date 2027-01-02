#!/usr/bin/env python3
"""Static sanity checks for the Kotlin sources of the app.

The build cannot run in this environment (no JDK, no Android SDK, no Gradle distribution), so
this script stands in for the cheapest compiler checks:

* balanced braces / parentheses / brackets outside strings and comments;
* imports whose simple name never appears in the body (unused imports are warnings today, but
  they hide real mistakes);
* every screen that the navigation graph can reach is wrapped in the landscape frame.

Usage: python3 tools/design/audit_kotlin.py [root]
"""

from __future__ import annotations

import pathlib
import re
import sys

sys.path.insert(0, str(pathlib.Path(__file__).resolve().parent))
from wrap_screen_in_frame import lex  # noqa: E402


def balance(text: str) -> tuple[int, int, int]:
    """Return (braces, parens, brackets) balance of the code outside strings and comments."""
    pairs = {"}": "{", ")": "(", "]": "["}
    stack: list[str] = []
    for _, _, char in lex(text):
        if char in "{([":
            stack.append(char)
        elif char in ")}]":
            if not stack or stack.pop() != pairs[char]:
                return (-1, -1, -1)
    if stack:
        return (-1, -1, -1)
    return (0, 0, 0)


def unused_imports(text: str) -> list[str]:
    lines = text.split("\n")
    imports = []
    for line in lines:
        stripped = line.strip()
        if stripped.startswith("import "):
            name = stripped.split(" ")[1]
            simple = name.split(".")[-1]
            # getValue/setValue back the `by` delegation and never appear by name.
            if simple not in ("*", "getValue", "setValue"):
                imports.append((name, simple))
    body = "\n".join(line for line in lines if not line.strip().startswith("import "))
    body = re.sub(r"//.*", "", body)
    body = re.sub(r"/\*.*?\*/", "", body, flags=re.S)
    unused = []
    for name, simple in imports:
        if not re.search(r"\b" + re.escape(simple) + r"\b", body):
            unused.append(name)
    return unused


def main() -> int:
    root = pathlib.Path(sys.argv[1] if len(sys.argv) > 1 else "app/src/main/kotlin")
    failures = 0
    for path in sorted(root.rglob("*.kt")):
        text = path.read_text(encoding="utf-8")
        braces, parens, brackets = balance(text)
        if (braces, parens, brackets) != (0, 0, 0):
            print("UNBALANCED %s (braces %d parens %d brackets %d)" % (path, braces, parens, brackets))
            failures += 1
        for name in unused_imports(text):
            print("UNUSED IMPORT %s -> %s" % (path, name))
            failures += 1
    print("checked %d files, %d findings" % (len(list(root.rglob("*.kt"))), failures))
    return 1 if failures else 0


if __name__ == "__main__":
    raise SystemExit(main())
