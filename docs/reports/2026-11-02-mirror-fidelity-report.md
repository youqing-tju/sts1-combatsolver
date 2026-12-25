# 2026-11-02 mirror-fidelity batch: delivery report

> Audience: youqing (project lead)
> Date: 2026-11-02 23:00
> Code status: `master` / functional HEAD `8df0d70` (not pushed at reporting time; see `docs/handoff-prompt.md` for final synchronization status)
> Tests: **822 passed** (0 fail / 0 err / 18 skipped)
> Installed: `build 1102-210032` (the live game loaded `142939` at 20:38; **210032 had not yet been validated in the live game**)

---

## I. Summary

Two things were completed today: **change differential comparisons from producing false mismatches to issuing verdicts only when state is genuinely settled**, and **repair 13 mirror gaps using bytecode evidence**.
The observed mismatch rate declined from the previous iteration's 46% to **19.6%**. Plan-quality A/B showed **7 losses converted to wins and 0 wins converted to losses**.
However, the cause of the solver's reluctance to play powers is **not search volume**: quadrupling the width made no difference in the measured position. The evidence points toward valuation or key ordering, the first investigation for the next iteration.

---

## II. Two work batches

### Batch one (14:00-14:45): snapshots and settlement gate (no live-game validation)

| Commit | Change |
|---|---|
| `e382207` | Trigger BeatOfDeath even when a played card deals lethal damage |
| `60ec7df` | Include PenNib/Boot at the Heavy Blade Strength multiplier entry |
| `f92b84e` | Complete v5 snapshot fields + strict/legacy parser modes + mismatch replay + preserve hand order |
| `20eb7c0` | Include `currentAction` in settlement gate and **remove forced verdict at 90 frames** |
| `a9f78e9` | Six model gaps (Brutality / Rupture / upgrade / Madness / Fiend Fire / 10-card cap) + Choker reset + reverse-order discard |
| `dc316e8` | Player Vulnerable/Weakened/Frail decrement at round end |
| `8ea4bd6` | Strict adjacent-turn Continuation pairing probe |
| `b375a2f` | Spore Cloud death interaction |
| `966db98` | Resolve selection coordinates according to source pile |

### Batch two (20:38-21:48): live-game validation and secondary repairs

| Commit | Change |
|---|---|
| `0d8126e` | Use `settled()` for baseline capture (including cards in flight) + narrow ledger diff scope + capture real Anger copies |
| `6a7ed38` | Exclude `pendingMove` payload from `ContinuationStamp` (reconstructing it on the live side consumes aiRng) |
| `8df0d70` | Width comparison probe (answer why computation finishes so quickly) |

---

## III. Live-game data (20:38-20:54, build 142939)

```
Comparisons   138: 111 MATCH / 27 MISMATCH (19.6%)
Unsettled     22 DIFF WAIT events (no verdict or mismatch count under the new convention)
Consequence   DEPLOY_REPLAN 25 times: 25 of 27 mismatches discarded the entire plan
Continuation  All 41 SEARCH_ events were MISS; SEARCH_REUSED = 0
```

Mismatch attribution:

| Field | Count | Root cause | Resolution |
|---|---:|---|---|
| `hand.size` | 14 | Baseline captured while a card was in flight, omitting a card | ✅ `0d8126e` |
| `angerCopiesGenerated` | 11 | `capture()` had never read it and always returned 0 | ✅ Capture implemented in `0d8126e` |
| `rng.CARD` | 12 | Consequence of the two causes above | ✅ Expected to disappear with root-cause fixes |
| `feedGrowth` | 2 | The original game has no counter, so capture can only return 0 | ✅ Excluded from diff (retained in ordering) |

**Sample evidence** (`004-True_Grit+.json`): `before.hand` contains 4 cards -> sim has 2, live has 3 (extra `Headbutt`).
The extra card was the preceding card just settling into place: baseline capture was slightly premature.

---

## IV. Evidence status of the 13 root causes

| Root cause | Original-game evidence (javap) | Automated tests | Live game |
|---|---|---|---|
| Settlement gate omitted `currentAction` | `getNextAction` removes before executing | ✅ 4 tests | Effective with build |
| Forced verdict after 90 frames | Invented local mechanism, removed | ✅ No verdict at 500 frames | Removed |
| Lethal card still triggers BeatOfDeath | No HP filter at tail of `UseCardAction` | ✅ | Pending retest |
| Heavy Blade omitted PenNib | `HeavyBlade.use` followed by `calculateCardDamage` | ✅ 3 tests | Pending retest |
| Brutality applied but ineffective | `atStartOfTurnPostDraw` draws + loses HP | ✅ 4 tests | Pending retest |
| Rupture applied only to HP-loss cards | `wasHPLost` for any actual HP loss | ✅ | Pending retest |
| Upgrade retained old cost/damage | Mechanical `CardExporter` data (42 cost changes / 110 damage changes) | ✅ | Pending retest |
| Invented Madness reroll cap | Recursive `findAndModifyCard` | ✅ | Pending retest |
| Fiend Fire draws contaminated the pool | `addToBot` draw follows batch | ✅ | Pending retest |
| Missing native 10-card cap | `MakeTempCardInHandAction.update` | ✅ | Pending retest |
| Player debuffs never decremented | `atEndOfRound` + `justApplied` | ✅ 5 tests | Pending retest |
| Spore Cloud death interaction | `SporeCloudPower.onDeath` | ✅ 3 tests | Pending retest |
| Selection coordinates searched hand only | True Grit+/Headbutt/Exhume source piles | ✅ 7 tests | Pending retest |

---

## V. Three important negative findings

**1. Old evidence cannot be used as an oracle.**
All 221 mismatch dumps and 188 turn snapshots lack v5 fields. `MismatchReplayTest` reports `replay=0 incomplete_schema=221`,
and `ContinuationPairProbeTest` reports `total=0 incomplete_schema=188`. This is not failure; the evidence does not support a conclusion.

**2. Zero continuation hits arise from non-comparable stamps, not necessarily mirror inaccuracy.**
Only the sim side has the `pendingMove` payload; the live side has one byte, so the stamps can never be equal.
Only after this fix can `SEARCH_REUSED` become nonzero (`6a7ed38`, stamp version upgraded to `v6`).

**3. Fast computation does not imply shallow search.**
Width 135/270/540 comparison for the same position (hand contains `Corruption` + `Dark Embrace+`):

| Width | Nodes | Time | First action | Ending HP | Score |
|---|---:|---:|---|---:|---:|
| 135 | 24,805 | 1,416 ms | Dark Embrace+ | 65 | 10001866000 |
| 270 | 31,043 | 1,503 ms | Dark Embrace+ | 65 | 10001866000 |
| 540 | 58,536 | 2,228 ms | Dark Embrace+ | 65 | 10001866000 |

**Identical outcomes.** If reluctance to play powers is confirmed, the cause lies in **the evaluation function or final ordering keys**, not search width.

---

## VI. Plan-quality A/B (188 old snapshots)

Baseline `a2d82b3` vs this batch:

```
Outcome    175 still wins / 7 loss -> win / 0 win -> loss / 6 still losses
Ending HP  Total -1 (mean -0.01); better / tied / worse = 24/140/24
Plan       Opening action changed 36, entire plan changed 71, actions +55, potion uses -2
```

The 7 reversals likely stem from Vulnerable finally decrementing. Previously, search estimated each later hit at 1.5 times damage, immediately predicting death.
The 24 slightly worse cases are side effects of the same numerical corrections; total HP moved very little, so individual attribution is deferred.

---

## VII. Unresolved items and risks

| Item | Status | Explanation |
|---|---|---|
| Retest latest build in the live game | ❌ | `210032` installed but game loaded `142939`; fully exit and restart game |
| `SpireShield` death cleanup | ❌ | `Surrounded`/`BackAttack` not modelled; no current equivalents |
| Cross-card flush baseline anchor (original Task 5D) | ❌ | Requires an earlier hook |
| Combined commit `a9f78e9` | ⚠️ | Six root causes share `Effects/CombatFlow`; splitting hunks would leave uncompilable intermediate states, so they are individually listed in the commit message |
| Parallel build collisions | ⚠️ | Multiple agents sharing `~/.sts1-combatsolver/build` overwrite one another; use separate `local.properties` |

Rollback: `git revert 8df0d70 6a7ed38 0d8126e e0de94f 966db98 b375a2f c4e54b6 8ea4bd6 dc316e8 a9f78e9 20eb7c0 f92b84e 60ec7df e382207` -> `4172fd1`.

---

## VIII. First work for the next iteration (priority order)

1. **Fully exit and relaunch the game**, verify `build 1102-210032` in the logs, and play a fight of at least 5 turns.
2. Run both probes to obtain the **first genuine** mismatch and continuation hit rates:
   ```bash
   ./gradlew test --offline -Pexperiments --tests "*MismatchReplayTest" -Dcase=<new-dump-directory>
   ./gradlew test --offline -Pexperiments --tests "*ContinuationPairProbeTest" -DbatchPair=<new-snapshot-directory>
   ```
   `incomplete_schema` must be 0; `SEARCH_REUSED` should begin to appear as nonzero.
3. **Investigate reluctance to play powers**: use `BeamWidthProbeTest` + candidate-pool scoring to locate incorrect valuation or key ordering.
   This is currently the issue most likely to affect poor play.

---

## IX. Deliverables

- Code: 12 commits (`e382207` ... `8df0d70`)
- Tests: `822`; 13 new test classes, 6 of which are reverse contracts preventing prior incorrect behavior from returning
- Tool: `tools/gen_card_upgrades.py` (generate upgrade table from mechanically exported game data)
- Probes: `MismatchReplayTest`, `ContinuationPairProbeTest`, `BeamWidthProbeTest`, `SnapshotReplayContractTest`
- Evidence: `runs/2026-11-02-mirror-fidelity/` (frozen logs, 221 dumps, 188 snapshots, two A/B TSVs, paired TSV)
- Documentation: this report + `docs/handoff-prompt.md` Section XIV + `engineering-notes.txt` entries 99-107
