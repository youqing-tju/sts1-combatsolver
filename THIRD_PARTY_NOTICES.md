# Third-party sources and attribution

## Algorithm reference (MIT)

- **[Torch1230/CombatSolver](https://github.com/Torch1230/CombatSolver)**: the Slay the Spire 2 combat solver used as this project's reference.
  The turn-level Beam Search structure in `search/`, BFWS novelty search (`BfwsPackedNovelty` / `BfwsBoundedOpen` /
  `BfwsEscapeBudget`), width portfolio (the five members of `BeamWidthPortfolio` and its admission gate), retention ordering keys,
  strategic potion costs, and the organization of the mirrored monster AI are direct translations of the reference source code.
  Each ported and unported feature, and the reason for the latter, is documented in [docs/research/blueprint-parity.md](docs/research/blueprint-parity.md).

## Runtime dependencies (not distributed with this repository)

- **Slay the Spire** (Mega Crit Games): the original game, `desktop-1.0.jar`, card text, and artwork.
  This project does not include or distribute any game assets; users must own a legitimate copy of the game.
- **ModTheSpire** (Apache-2.0): mod loader, obtained from the Steam Workshop.
- **Gradle Wrapper** (Apache-2.0): build toolchain.

## Disclaimer

This project is not affiliated with or endorsed by Mega Crit Games. Copyright in all in-game terminology (card, relic, monster, and power names) belongs to Mega Crit Games; these terms are used only to describe game mechanics.
