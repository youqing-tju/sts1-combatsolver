# Slay the Spire 1 Combat Solver

An experimental in-process combat solver for **Slay the Spire** (the original game), implemented as a ModTheSpire mod. It captures the live combat state, builds an independent shadow simulation, searches for multi-turn action sequences, and passes the selected actions to the execution layer. The solver aims to estimate expected HP loss while choosing cards, targets, and turn boundaries.

This is a game-engineering side project exploring deterministic state modelling, heuristic search, and replay-based verification. My primary research project is [JetBot autonomous navigation](https://github.com/youqing-tju/jetbot-isaac-nav-open).

The search layer is a direct port of the corresponding implementation in [Torch1230/CombatSolver](https://github.com/Torch1230/CombatSolver) for Slay the Spire 2, not a novel search algorithm.

> **Recorded milestone (2026-11-02):** 822 unit and regression tests passed (18 skipped). Stable shadow/live comparisons, full snapshots and replay, an 18-key final plan ranking, and a v6 precise continuation stamp were implemented. The installed build `1102-210032` had **not yet completed live-game revalidation** at this milestone.
>
> For development context, validation limits, next steps, and local repository/game paths, see [the handoff guide](docs/handoff-prompt.md).

## Architecture

```
Combat begins
  │ capture/  Read live HP, energy, piles, relics, powers, enemy intent, and five RNG streams
  ▼
SimState (independent data-only shadow state, no references to live game objects)
  │ search/   Beam search + BFWS novelty + width combinations;
  │           each node applies mirrored card semantics from mirror/
  ▼
PlanAction[] (multi-turn plan: cards, targets, and end-turn actions)
  │ exec/     Execute the current turn's actions; panel shows real-time search and plan
  ▼
verify/       Compare every simulated outcome against the live game, field by field
              (DIFF MATCH / MISMATCH)
```

- **Full-information simulation:** the shadow state tracks draw-pile order and five RNG streams (`cardRandomRng`, `aiRng`, `shuffleRng`, `monsterRng`, `miscRng`) to predict future draws and enemy actions.
- **Mirrored mechanics:** `mirror/` models cards, relics, powers, and enemy AI from game bytecode. Unmodelled mechanics are explicitly rejected (`ActionRejected`) rather than silently approximated.
- **Replay-first debugging:** each executed card is a verification point. Mismatches are recorded for offline replay (`solver-snapshots/mismatch/*.json`), with a live-state snapshot at the start of each turn (e.g. `turn-A1F14T2.json`).

## Build and run

Requirements: a legitimate copy of Slay the Spire, ModTheSpire, a JDK (compiled with `--release 8`), and Gradle.

```powershell
# 1. Copy the two compilation JARs from the game and Workshop into lib/ (not tracked)
powershell -File tools/sync-libs.ps1

# 2. Run the full test suite and build the Java 8-compatible JAR
.\gradlew.bat test --offline
.\gradlew.bat jar --offline

# 3. Install into the game's mods/ directory, then fully restart MTS-launch.cmd
powershell -File tools/install.ps1
```

`lib/*.jar`, `reference/` (the reference implementation), and runtime logs or snapshots are not distributed in this repository. These are game-owned resources or local machine artifacts.

## Diagnostics and regression testing

| Tool | Purpose |
|---|---|
| `tools/audit_power_ids.py` | Cross-check power IDs in the source against the actual game JAR; incorrect IDs can silently fail. |
| `TurnReplayProbeTest` | `gradlew test -Dreplay=<turn-A1F14T2.json>` evaluates each candidate opening action as a fixed prefix and prints the scores for each simulated trajectory. |
| `tools/watch-solver.ps1` | Summarizes search duration, combination/exploration adoption, and slow-search counts from logs. |

## Project documentation

- **Development handoff:** [docs/handoff-prompt.md](docs/handoff-prompt.md)
- Milestone report: [2026-11-02 mirror fidelity](docs/reports/2026-11-02-mirror-fidelity-report.md)
- Design: [2026-10-20 design](docs/plans/2026-10-20-design.md)
- Implementation plan (M0–M5): [2026-10-20 plan](docs/plans/2026-10-20-m0-m5-plan.md)
- Reference implementation parity: [blueprint-parity.md](docs/research/blueprint-parity.md)
- Mechanics reference, with javap/bytecode evidence: [mechanics-reference.md](docs/research/mechanics-reference.md)

## License and attribution

MIT; see [LICENSE](LICENSE).

- No original game assets, card text, or artwork are distributed. A separately owned copy of Slay the Spire is required at runtime.
- This is an independent project, not affiliated with Mega Crit Games. Ensure mod use complies with applicable license terms and platform rules.
- Search algorithms are ported from [Torch1230/CombatSolver](https://github.com/Torch1230/CombatSolver). See [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md).
