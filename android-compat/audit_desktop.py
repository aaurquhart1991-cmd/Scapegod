#!/usr/bin/env python3
"""Inventory desktop dependencies without modifying upstream Java sources."""
from pathlib import Path
import re
import json

root = Path(__file__).resolve().parents[1] / "2006Scape Client" / "src" / "main" / "java"
if not root.is_dir():
    raise SystemExit("Original client source directory missing")
pattern = re.compile(r"\b(?:java\.(?:awt|applet)|javax\.(?:swing|sound|imageio)|com\.sun\.jna)(?:\.[\w*]+)+")
report = {}
for path in sorted(root.rglob("*.java")):
    matches = {}
    for number, line in enumerate(path.read_text(encoding="utf-8", errors="replace").splitlines(), 1):
        for match in pattern.finditer(line):
            matches.setdefault(match.group(), []).append(number)
    if matches:
        report[str(path.relative_to(root))] = matches
print(json.dumps(report, indent=2))
print("Desktop-dependent files:", len(report), file=__import__("sys").stderr)
