# STS1 Combat Solver: milestone handoff (2026-11-02)

> **For a new development session:** provide this complete file to the next agent. Read it first, then the milestone report and reference parity table listed in Section 8.
> This document retains only the **current facts, validation limits, and next steps**. The longer history from before 2026-11-02 23:00 is available using
> `git show 0683323:docs/handoff-prompt.md`. Older plans must not override the status in this document.

## 1. Project, reference implementation, and game locations

| Item | Local location | Repository/version |
|---|---|---|
| **Main project** | `C:\Users\22757\Desktop\sts1-combatsolver` | `https://github.com/youqing-tju/sts1-combatsolver`; branch **`master`** (not main) |
| **Reference STS2 CombatSolver** | `C:\Users\22757\Desktop\sts1-combatsolver\reference\sts2-combatsolver` | `https://github.com/Torch1230/CombatSolver`; independent clone, branch `main`, milestone commit `5c773caaec742bc55588bc9ee21c361326a732f0` |
| **Game root** | `C:\Users\22757\steam\steamapps\common\SlayTheSpire` | Legitimate STS1 installation + ModTheSpire |
| **Launcher** | `C:\Users\22757\steam\steamapps\common\SlayTheSpire\MTS-launch.cmd` | Launch using this entry point; fully restart after installing a new JAR |
| **Game JAR** | Main project `lib\desktop-1.0.jar`; source in game root | Verify original-game semantics with javap; untracked |
| **ModTheSpire JAR** | Main project `lib\ModTheSpire.jar`; source `C:\Users\22757\steam\steamapps\workshop\content\646570\1605060445\ModTheSpire.jar` | Synchronize via `tools/sync-libs.ps1`; untracked |
| **Live-game logs** | `C:\Users\22757\steam\steamapps\common\SlayTheSpire\solver-logs` | Group by date and build for analysis |
| **Live-game snapshots** | `C:\Users\22757\steam\steamapps\common\SlayTheSpire\solver-snapshots` | `turn-*.json` and `mismatch/*.json` |
| **Frozen evidence for this batch** | Main project `runs\2026-11-02-mirror-fidelity` | About 4.9 MB; excluded by `.gitignore`, local only, not on GitHub |
| **Default build directory** | `C:\Users\22757\.sts1-combatsolver\build` | Not workspace `build/`; parallel agents must configure separate `build.dir` values |

The main project is a Java 8 ModTheSpire mod limited to the Ironclad combat layer (Acts 1–4). Training, map navigation, card selection, shops, events, and campfires are deferred.
Modules: `capture / sim / mirror / search / eval / exec / ui / verify / diag / bootstrap`.

## 2. Milestone baseline

- **Functional code baseline:** `8df0d70`; `0683323` subsequently committed the milestone report and handoff. Use `git log -1 --oneline` for the actual latest commit.
- **Tests:** reran `./gradlew test --offline` at the 2026-11-02 milestone: **822 passed, 0 failures / 0 errors, 18 skipped**.
- **Installed JAR:** `build 1102-210032`.
- **Live-game loading limit:** the 20:38 game process loaded old `build 142939`; **210032 had not yet been validated in the live game**.
- **GitHub:** the default branch is `master`. Local commits were pushed at the milestone; verify with `git status --short --branch` and `git log -3 --oneline` when taking over.
- The reference directory is an independent third-party repository, not part of the main project's commits. Do not push to that repository or add `reference/` to the main repository.

## 3. Completed work in this milestone

Detailed delivery report: `docs/reports/2026-11-02-mirror-fidelity-report.md`.

### 3.1 Shadow/live comparison and evidence infrastructure

- Include `GameActionManager.currentAction` in the settlement gate and remove the forced decision after 90 frames. Unsettled states wait or produce diagnostics, not false mismatches.
- Use `settled()` both for capturing baselines and forming conclusions, including cards in flight. Partial states must no longer contaminate the next comparison.
- Implement complete versioned snapshots, strict/legacy parsers, `MismatchReplayTest`, `ContinuationPairProbeTest`, and `SnapshotReplayContractTest`.
- Include hand order in live differences; resolve selection coordinates against the source pile (HAND/DISCARD/DRAW/EXHAUST).
- Upgrade `ContinuationStamp` to **v6**: omit the `pendingMove` payload from comparison because it cannot be reconstructed on the live side without side effects; use jointly observable fields.

### 3.2 Mirror fixes

Using javap and original game data, fix BeatOfDeath triggering even after lethal damage; PenNib/Boot at the Heavy Blade strength multiplier entry; Brutality; Rupture; general upgrades; Madness rerolls; Fiend Fire batch exhaustion; native 10-card hand cap; Choker reset at turn boundary; whole-hand reverse-order discard; player debuff decrement at round end; and Spore Cloud's death interaction.

**Passing automated tests does not establish a closed loop in the live game.** Most of these items still require individual retests using build 210032 or later.

### 3.3 Plan quality and search findings

- Reference `FinalPlanOrdering` uses **18 keys**, not 17 as stated in older documents; `PotionStrategicCost` is not a separate 19th key.
- Matched-configuration A/B across 188 old snapshots (baseline `a2d82b3`): **7 loss-to-win, 0 win-to-loss**; total ending HP changed by -1. This does not establish an overall improvement in HP loss.
- `BeamWidthProbeTest` ran widths 135/270/540 on the same position: opening action, plan, ending HP, and score were identical. That position had converged at 135. **Investigate valuation and ordering keys rather than widening the beam to address reluctance to play powers.**

## 4. Evidence limits: do not misread older statistics

1. **Live data from old build 142939:** 111 MATCH / 27 MISMATCH (19.6%) over 138 comparisons, 22 DIFF WAIT, 25 DEPLOY_REPLAN, `SEARCH_REUSED=0`.
   These are old-build metrics, not results after the 210032 fixes.
2. The mismatch causes in that round were attributed to in-flight baseline capture, ledger fields, and the stamp payload; fixes were committed in `0d8126e` / `6a7ed38`. **Live validation of those fixes is pending.**
3. All 221 frozen mismatch dumps and 188 turn snapshots lack required fields of the new schema:
   `MismatchReplayTest` reports `replay=0 incomplete_schema=221`, and `ContinuationPairProbeTest` reports `total=0 incomplete_schema=188`.
   **Old samples are not an oracle and must not be used to compute continuation hit rates.** Do not add default values, delete fields, or relax comparison merely to produce passes.
4. A prior Corrupt Heart win (41→55 HP) demonstrates only that the build won that fight, not that every mirror or plan quality criterion is fully validated.

## 5. Next iteration (start here)

### 1. Validate the latest build before adding mechanics

```bash
./gradlew test --offline
./gradlew jar --offline
powershell -File tools/install.ps1
```

Exit the game completely and relaunch with `MTS-launch.cmd`. Confirm logs show **`build 1102-210032` or later** and play a fight of at least five turns.
Record real MATCH/MISMATCH/WAIT, DEPLOY_REPLAN, SEARCH_REUSED, and the first difference for each MISS; exclude WAIT from the mismatch rate.

### 2. Run two probes on new samples

```bash
./gradlew test --offline -Pexperiments --tests "*MismatchReplayTest" -Dcase=<new-dump-directory>
./gradlew test --offline -Pexperiments --tests "*ContinuationPairProbeTest" -DbatchPair=<new-snapshot-directory> -Dout=<pair.tsv>
```

Acceptance criteria:

- `incomplete_schema` must be 0; fix capture/schema first if it is not, and do not conclude a hit rate.
- Count continuation hits only for `SEARCH_REUSED` with `validation=exact_state_text`; deduplicate by build/run/combat/from_turn.
- Report HIT, state_mismatch, deployment_drift, continuation_missing, and manual_divergence together.
- If hits remain 0, fix the shadow using the first exact difference. Do not resynchronize, freeze, delete fields, or relax equality.

### 3. Investigate the actual valuation reason for reluctance to play powers

Use `BeamWidthProbeTest` and the complete candidate pool to compare reference valuation, ordering of all 18 keys, and tie handling.
Construct a distinguishing sample and a failing test before changing code. Do not revive the disproven diagnoses of insufficient search width, premature open-set exhaustion, or forcibly playing powers first.

### 4. Known items not yet fully validated

- `SpireShield` death cleanup: `Surrounded` / `BackAttack` are not yet modelled; identify corresponding behavior using the reference and javap.
- Cross-card flush baseline anchor (original Task 5D): needs an earlier native hook; do not compare mixed states.
- `AdoptRoute`, `RouteFrozen`, `play_depth`, `PotionRewardOutlook`, Amber restrictions, and the `SolverTheftPolicy.LetEscape` UI switch remain unimplemented. Do not invent equivalents absent from the reference implementation.

## 6. Strict engineering rules

1. **Follow the reference implementation; do not invent behavior. If the reference lacks a feature, do not add it.** Locate and understand the implementation before translating it to STS1 APIs. Do not change mechanics, defaults, constraint strength, state ordering, or failure semantics.
2. Within agreed objectives, independently investigate, edit, test, build, install, validate in the live game, and commit locally. Report evidence, risks, and rollback briefly. Ask only for incompatible product-semantic trade-offs, irreversible/external operations, or necessary exceptions to the strict rules.
3. **Prioritize the quality of play over speed.** Do not cut budgets, width, depth, or mechanisms merely for latency. Evaluate HP loss, win rate, returns, and plan reasonableness.
4. Track parity one item at a time against `docs/research/blueprint-parity.md`, with source evidence. Separate facts, hypotheses, candidate fixes, and validated conclusions.
5. Verify game semantics through javap. Check card text in the JAR's localization files and upgrade values in `UPGRADE_DESCRIPTION` / `upgrade()`, not from memory.
6. Explicitly reject unknown semantics (`ActionRejected`); never silently compute incorrect results.
7. Search runs on pure data in the background; live objects never enter background threads. Execute only on the main thread. Do not invoke `SimState.capture()` every frame on the rendering path.
8. Reference defaults to exact continuation: reuse on hit, identify the cause and recompute on miss. Do not freeze by default, execute mismatched routes, drop individual steps, or introduce local exceptions such as bounded AUTO.
9. Do not add a "return control when no surviving route exists" gate. Stop only under the reference's DeathTurn and LiveRisk semantics.
10. Do not rebuild the shadow from the live game after mismatch; eliminate root causes individually.
11. Keep all `.ps1` files ASCII-only. Gradle 9.8.2, `options.release=8`, class major version 52.
12. Do not use the old local `mods/SolverMod.jar` or removed `sts-solver` / `sts-agent`.
13. **Do not push without an explicit user request.** Do not delete `.workbuddy/`, `runs/`, or live-game evidence.

## 7. Key files

| File | Purpose |
|---|---|
| `docs/reports/2026-11-02-mirror-fidelity-report.md` | Full milestone report, commit list, A/B and live data |
| `docs/research/blueprint-parity.md` | Per-feature reference parity and source audit |
| `docs/research/mechanics-reference.md` | Original game mechanics and javap evidence |
| `engineering-notes.txt` | Engineering lessons and pitfalls |
| `src/main/java/io/github/youqing/sts1solver/search/BeamSolver.java` | Search, candidate pool, final selection |
| `src/main/java/io/github/youqing/sts1solver/search/Score.java` | Valuation; one starting point for power timing investigation |
| `src/main/java/io/github/youqing/sts1solver/search/ContinuationStamp.java` | Current v6 precise continuation stamp |
| `src/main/java/io/github/youqing/sts1solver/sim/SimState.java` | Shadow state, capture, diff, JSON |
| `src/main/java/io/github/youqing/sts1solver/sim/CombatFlow.java` | Turn flow and native timing mirror |
| `src/main/java/io/github/youqing/sts1solver/verify/ShadowTracker.java` | Stable comparison and mismatch persistence |
| `src/main/java/io/github/youqing/sts1solver/verify/AutoPilot.java` | Main-thread execution, replanning, continuation |
| `src/test/java/io/github/youqing/sts1solver/search/BeamWidthProbeTest.java` | Fixed-position width comparison |
| `src/test/java/io/github/youqing/sts1solver/search/MismatchReplayTest.java` | Strict replay of new mismatch dumps |
| `src/test/java/io/github/youqing/sts1solver/search/ContinuationPairProbeTest.java` | Exact adjacent-turn continuation pairing |

## 8. Rollback and repository scope

- See Section 7 of the milestone report for code rollback. Do not mix documentation commits into functional rollback.
- `lib/*.jar`, `reference/`, `runs/`, logs, snapshots, and local `local.properties` are excluded from the main repository.
- Run `python tools/audit_registry.py` before integrating new cards.
- The working tree should be clean after committing milestone documentation. If changes exist when taking over, identify their origins before resetting or deleting anything.
