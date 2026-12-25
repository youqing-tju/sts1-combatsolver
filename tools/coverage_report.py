#!/usr/bin/env python3
"""Mirror coverage report: registry vs the game's own card library.

Reads the registered keys straight out of MirrorRegistry.java (single source of
truth) and compares them with solver-data/cards.json, so "what is still missing"
never depends on my memory.

Usage:
    python tools/coverage_report.py [cards.json] [MirrorRegistry.java]
"""
import json
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
DEFAULT_CARDS = Path(r"C:/Users/22757/steam/steamapps/common/SlayTheSpire/solver-data/cards.json")
DEFAULT_REGISTRY = ROOT / "src/main/java/io/github/youqing/sts1solver/mirror/MirrorRegistry.java"
OUT = ROOT / "docs/research/coverage.md"

# Reasons for missing coverage, grouped by mechanic to enable individual fixes.
REASONS = {
    "Dual Wield": "Select from hand and duplicate the complete card (requires copying card objects)",
    "Exhume": "Select from the exhaust pile (requires cross-pile selection)",
    "Headbutt": "Select from the discard pile (requires cross-pile selection)",
    "Havoc": "Actually play the top card of the draw pile (recursive execution)",
    "Infernal Blade": "Random attack generation requires a complete attack pool + cardRng",
    "Rampage": "Permanent +5 each time played, requiring persistent per-card state",
    "Sentinel": "Gain energy on Exhaust, requiring an Exhaust trigger",
    "Searing Blow": "Growth curve over multiple upgrades (currently supports zero or one upgrade)",
    "Jack Of All Trades": "Generate a random colorless card; requires a colorless pool",
    "Metamorphosis": "Generate random attacks; requires an attack pool",
    "Transmutation": "X cost + random colorless card generation",
    "The Bomb": "Resolve after a three-turn delay",
    "Apotheosis": "Upgrade every card in the combat deck (including draw and discard piles)",
    "Enlightenment": "Reduce hand costs to 1 this turn (requires cost modifiers)",
    "Madness": "Set the cost of a random card in hand to 0",
    "Forethought": "Place a hand card on the bottom (requires bottom insertion)",
    "Thinking Ahead": "Draw 2 then put a card on top (feasible, integration pending)",
    "Secret Technique": "Retrieve a Skill from the draw pile",
    "Secret Weapon": "Retrieve an Attack from the draw pile",
    "Violence": "Retrieve 3 Attacks from the draw pile",
    "HandOfGreed": "Gain gold on lethal hit (gold is outside the combat model)",
    "RitualDagger": "Permanent growth on lethal hit",
    "ThroughViolence": "Card text needs verification",
    "Safety": "Card text needs verification",
    "BecomeAlmighty": "Event card (gain Strength)",
    "Beta": "Intermediate in the form chain (becomes Omega)",
    "Ghostly": "Intermediate in the form chain (becomes Intangible)",
    "FameAndFortune": "Event card (gain gold)",
    "LiveForever": "Event card (maximum HP)",
    "Blood for Blood": "Cost decreases with HP loss (requires dynamic cost)",
    "Dropkick": "",
    "Whirlwind": "",
}

SKIP_COLORS = {"CURSE", "STATUS"}

# Token cards unavailable to the Ironclad (classes in `cards/tempCards/` that also happen to be COLORLESS).
# Exclude them from the coverage denominator; including them previously misclassified Expunger as uncovered.
TOKEN_CARDS = {
    # Nine classes under cards/tempCards/ that the Ironclad cannot obtain.
    "Beta", "Expunger", "Insight", "Miracle", "Omega",
    "Safety", "Shiv", "Smite", "ThroughViolence",
    # Cards marked COLORLESS in cards.json but absent from cards/colorless in the actual JAR.
    "Ghostly",
}


def registered_keys(path: Path):
    text = path.read_text(encoding="utf-8")
    keys = set()
    # Match register / registerExhaust / registerHpCosted / registerDrawFrom* and other variants.
    for m in re.finditer(r'register\w*\("([^"]+)"', text):
        keys.add(m.group(1))
    return keys


def main():
    cards_path = Path(sys.argv[1]) if len(sys.argv) > 1 else DEFAULT_CARDS
    registry_path = Path(sys.argv[2]) if len(sys.argv) > 2 else DEFAULT_REGISTRY

    data = json.loads(cards_path.read_text(encoding="utf-8"))
    # cost == -2 denotes unplayable Status/Curse cards, which do not require mirroring.
    cards = [c for c in data["cards"]
             if c["color"] not in SKIP_COLORS and c["cost"] != -2
             and c["type"] != "STATUS"
             and c["id"] not in TOKEN_CARDS]
    keys = registered_keys(registry_path)

    rows = []
    for c in cards:
        base = c["id"]
        up = base + "+"
        rows.append((c["color"], base, base in keys, up in keys))

    total = len(rows)
    fully = sum(1 for r in rows if r[2] and r[3])
    partial = sum(1 for r in rows if r[2] != r[3])
    none = sum(1 for r in rows if not r[2] and not r[3])
    entries = len([r for r in rows for ok in (r[2], r[3]) if ok])

    lines = ["# Mirror Coverage Report (generated)", "",
             f"- Card pool: `{cards_path.name}` (excluding CURSE / STATUS / token cards)",
             f"- Registry: `{registry_path.name}`",
             f"- Total cards: **{total}**",
             f"- Full coverage (base + upgraded): **{fully}** | Partial coverage: {partial} | Missing coverage: **{none}**",
             f"- Registered entries: **{entries}**", ""]

    for color in ("RED", "COLORLESS"):
        subset = [r for r in rows if r[0] == color]
        got = [r for r in subset if r[2] or r[3]]
        lines.append(f"## {color}：{len(got)}/{len(subset)}")
        lines.append("")
        missing = [r for r in subset if not r[2] and not r[3]]
        if not missing:
            lines.append("All covered.")
            lines.append("")
            continue
        lines.append("| Card | Reason for missing coverage |")
        lines.append("|---|---|")
        for _, name, _, _ in sorted(missing):
            lines.append(f"| {name} | {REASONS.get(name, '(reason pending / feasible)')} |")
        lines.append("")

    OUT.parent.mkdir(parents=True, exist_ok=True)
    OUT.write_text("\n".join(lines) + "\n", encoding="utf-8")
    print(f"wrote {OUT}")
    print(f"total={total} full={fully} partial={partial} none={none} entries={entries}")


if __name__ == "__main__":
    main()
