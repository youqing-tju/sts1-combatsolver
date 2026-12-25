# STS1 CombatSolver next-iteration implementation prompt (mirror fidelity, 2026-11-02)

Take over `C:\Users\22757\Desktop\sts1-combatsolver`, branch `master`. The implementation lead investigates, edits, tests, builds, installs, validates in the live game, and commits each item locally within the established objective, delivering evidence rather than stopping at a proposal.

## I. Overriding rules

**Do not invent behavior. Follow the reference and original-game mechanics. If the reference lacks a mechanism, do not implement it.**

- Do not rebuild the shadow from live state after mismatch, freeze by default, tolerate mismatches, omit stamp fields, use unordered hands for continuation, or add any resynchronization shortcut.
- Supply `javap` evidence for each original-game value/lifecycle and `file:line` evidence for each reference mechanism. Do not describe assumptions as root causes.
- Prioritize quality of play over latency; do not cut budgets, width, depth, or mechanisms for performance.
- Implement and commit locally within scope without waiting for confirmation on each step; do not push.

## II. Required reading and baseline

Read in order:

1. `docs/handoff-prompt.md`
2. `docs/plans/2026-11-02-mirror-fidelity-design.md`
3. `docs/plans/2026-11-02-mirror-fidelity.md` (the only implementation plan for this iteration)
4. `docs/research/blueprint-parity.md`
5. Root-level `engineering-notes.txt`

Current documentation HEAD `870125f`, code HEAD `a2d82b3`; handoff reports **784 tests passed**. Installed and loaded `build 1102-124214`. Verify Git and tests independently rather than trusting handoff.

18-key FinalPlanOrdering is complete and is not part of this iteration. Do not revive old P7/D5/UI/strict plans.

## III. Iteration objective and verified root causes

Objective: **make differential comparisons pass because the mirror follows real rules, and make Continuation hit because predictions are fulfilled.**

Do not guess card-by-card Block causes from the old handoff checklist. The audit established:

1. The first 7 one-Block differences came from premature comparisons before the tail queue of `onAfterUseCard` settled. The settlement gate omitted `GameActionManager.currentAction`.
2. A lethal Bash against the Heart still triggers BeatOfDeath, but the shadow skipped it at zero HP. This is a genuine model difference.
3. Heavy Blade's Strength multiplier entry omitted PenNib; application on the 9th and removal on the 10th already exist.
4. Fiend Fire's PenNib/pile/Power differences mostly arose from `forced after 90f` hitting valid intermediate states. Unsettled samples must not be genuine MISMATCH events.
5. Apotheosis's general upgradeOf leaves old cost/baseDamage. Reuse CardExporter's mechanical 16 cost-change + 34 damage-change data; do not create a Madness special case.
6. Madness must reroll until success rather than an invented hand-size cap. Ordinary diff must preserve hand order rather than treating it as unordered.
7. At turn end, discard the entire hand one card at a time from the tail as the original game does. Current forward-order addAll alters later trajectories through shuffle/RNG.
8. Brutality must draw amount in `START_OF_TURN_POST_DRAW` and lose amount HP via HP_LOSS, continuing to trigger clay/Rupture.
9. Velvet Choker does not reset across turns. Cross-card flush has a separate mistimed baseline where the live side already includes the next card's count. Do not combine these repairs.
10. True Grit/Headbutt selection coordinates are incorrect. SporeCloud, SpireShield death cleanup, and Vulnerable round-end tick have original-game evidence.
11. Fiend Fire must finish the current Exhaust batch before DarkEmbrace draws. Newly drawn cards must not contaminate the current random pool. Validate premature count comparisons separately from identity queue ordering.
12. Hand-generation effects such as Power Through must enforce the native 10-card cap and send overflow to discard. This is not a premature comparison.

## IV. Implement Tasks 0 -> 8; parallelize without editing the same files concurrently

1. **Task 0:** freeze logs, snapshots, and baseline by build/run; do not overwrite or mix run directories.
2. **Task 1:** complete v5 snapshots + one JSON parser + general replay of settled MISMATCH DUMP.
3. **Task 2:** settlement barrier including `currentAction + actions/cardQueue/limbo/screen`. Neither 90 frames nor cross-card transitions may force false mismatches; persist complete choices/source piles.
4. **Task 3:** BeatOfDeath, Heavy Blade+PenNib, Brutality; individual TDD/commits.
5. **Task 4:** general upgrades, Madness rerolls, hand-order-preserving diff, whole-hand reverse discard; individual TDD/commits.
6. **Task 5:** Choker reset -> HAND/DISCARD/EXHAUST selection coordinates -> SporeCloud/Vulnerable/Surrounded -> cross-card flush baseline.
7. **Task 6:** strict adjacent-turn ContinuationPairProbe; samples with missing fields only report incomplete_schema, excluded from hit-rate denominator.
8. **Tasks 7/8:** complete regression, plan-quality A/B, build/install/restart, live-game acceptance, documentation and rollback.

Lane A (ShadowTracker/snapshots/replay) and Lane B (Hooks/DamageCalc/Effects/CombatFlow) can run in parallel.
If Task 5 touches the same files, wait for the relevant lane to merge. Each root cause gets a separate RED/GREEN test and commit rather than a single enormous commit.

## V. Evidence and acceptance requirements

- Separate settled genuine mismatches, forced/unsettled samples, and old formats with missing fields. Neither of the latter two is an oracle for diff=0.
- `actions=[]` does not mean the current action has completed. Do not increase fixed frame delays instead of checking currentAction.
- Do not suppress every forced sample globally: no verdict while unsettled, but genuine differences still require reporting after settlement.
- Old 151 snapshot pairs lack v5 fields; do not compute a hit rate for them. Build 124214 live baseline after 12:56 was `SEARCH_REUSED=0/30`.
- A repaired field must no longer be the first live difference. If the relevant fights still have zero hits, do not describe continuation as resolved. Report win rate, mismatch rate, and continuation hit rate separately.
- Live-game objects stay on the main thread; background workers use pure data only; rendering does not capture.

## VI. Final delivery

Run each iteration:

```bash
./gradlew test --offline
./gradlew jar --offline
git diff --check
```

Final table: `Root cause | Commit | Original/reference evidence | Automation | Settled replay | Live game | Status`. List unresolved items, risks, and rollback separately. Update handoff, blueprint-parity, `engineering-notes.txt`, and implementation-plan status.

Start immediately: verify Git -> run the 784-test baseline -> freeze evidence -> begin Task 0.
