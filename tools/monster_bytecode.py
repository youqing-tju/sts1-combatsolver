#!/usr/bin/env python3
"""Extract a method's instructions from a javap -c dump to help translate monster AI.

Usage (first save the class dump in PowerShell):

    $javap -p -c -classpath lib/desktop-1.0.jar com.megacrit.cardcrawl.monsters.exordium.Sentry |
        Out-File -Encoding utf8 $env:TEMP\\monsters\\Sentry.txt

    python tools/monster_bytecode.py $env:TEMP/monsters/Sentry.txt getMove takeTurn

Split method bodies by javap indentation and print the selected method unchanged (excluding line number and local-variable tables).
"""
import io
import re
import sys


def methods(path):
    """Return {method name: [instruction lines...]}. javap indents bodies with 4 spaces and headers with 2."""
    text = io.open(path, encoding="utf-8", errors="replace").read().splitlines()
    out = {}
    cur = None
    for line in text:
        m = re.match(r"^  (?:public|protected|private|static).*?([A-Za-z_$][\w$]*)\(", line)
        if m:
            cur = m.group(1)
            out.setdefault(cur, [])
            continue
        if cur is None:
            continue
        if line.startswith("  }"):
            cur = None
            continue
        out[cur].append(line)
    return out


NOISE = (
    "SFXAction", "VFXAction", "FastShakeAction", "ShockWave", "WaitAction", "TalkAction",
    "TextAboveCreatureAction", "AnimatedSlow", "addToBottom", "actionManager",
    "Color.", "float ", "Hitbox", "hb.", "Animation", "StSLib", "GameActionManager",
)


def main(argv):
    compact = False
    args = []
    for a in argv[1:]:
        if a == "-v":
            compact = True
        else:
            args.append(a)
    if len(args) < 2:
        print(__doc__)
        return 1
    found = methods(args[0])
    for name in args[1:]:
        body = found.get(name)
        if body is None:
            print("=== %s : method not found ===" % name)
            continue
        print("=== %s (%d lines) ===" % (name, len(body)))
        for line in body:
            stripped = line.strip()
            if stripped.startswith("//") or not stripped:
                continue
            if compact and any(n in line for n in NOISE):
                continue
            print(line)
        print()
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv))
