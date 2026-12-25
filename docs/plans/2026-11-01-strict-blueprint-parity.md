# Strict reference-parity correction plan (2026-11-01)

> **Overriding rule: do not invent behavior. If the reference lacks a mechanism, do not implement it. Previous user requests, minimal equivalence, local extensions, and UI adaptations do not provide exemptions.**
> Differences between STS1/STS2 APIs may change only the translation method, never mechanics, defaults, constraint strength, state ordering, or failure semantics.
> This file supersedes every inconsistent design in `2026-11-01-continuation-potion-design.md`; keep the old file only as a historical record.

## 1. Current facts and objective

Current HEAD `a927e8c`, 672 tests pass. However, some passing tests lock in invented behavior and **are not evidence of parity**.

Required corrections:

| Current behavior | Reference standard | Evidence |
|---|---|---|
| Adopt and freeze by default, continue despite mismatch | Not frozen by default; exact Continuation at turn start, replan on miss | `Runtime/SolverController.cs:133-158,1077-1140` |
| Conflate `AdoptRoute` and `RouteFrozen` as playing a plan to completion | Independent; freezing disables FullAuto and pauses automatic search, mismatched routes remain reference only | `SolverController.cs:128-158`; freeze-button tooltip in `UI/SolverOverlay.cs` |
| Drop only an unavailable step | DeploymentDrift clears source and replans from root | Potion/card/turn drift deployment branches of `SolverController.cs` |
| Ban play when no route survives | `Survives` is an ordering key; stop only under explicit mechanisms such as DeathTurn/LiveRisk | `CombatBeamSolver.FinalPlanOrdering.cs:246-270`; `SolverController.cs:2783,3086-3110` |
| Directly generate continuation from final node chain | best selects boundaries only; replay final plan and invoke `CapturePredicted` at boundaries | `CombatBeamSolver.Terminal.cs:337-390` |
| Single `ContinuationStamp.from` entry, sorted hand | `CaptureLive` / `CapturePredicted` separately normalize; all four piles retain order | `Runtime/ContinuationStamp.cs:68-182,337-349` |
| Global Disabled overrides Force | Explicit Force can still expand; Disabled sets only default of unregistered slots | `Search/PotionStrategySnapshot.cs:66-87` |
| Persist global PotionPolicy | Reference uses `[JsonIgnore]`, defaults new settings to Smart; persist only per-slot directives | `Runtime/SolverSettings.cs:94-96` |
| Invented `policyRevision` | Reference has no such field; strategy changes save, clear continuation/baseline, and trigger Manual search according to automatic-calculation state | `SolverController.cs:1899-1942,1964-2008` |
| Invent forced-potion supplementary search returning null when Force fails | Filter eligibility in unified candidate pool; throw `PotionPolicyUnsatisfiedException` if none qualify | `CombatBeamSolver.FinalPlanOrdering.cs:246-280` |
| Local bounded AUTO by clicking Tn, enhanced freeze diagnostics, adaptive 16 rows, etc. | A mechanism absent from the reference cannot count as parity; remove it in strict mode without inventing exceptions | Reference `ApplyCurrentTurn/AdoptRoute/RouteFrozen` have distinct semantics |

## 2. Implementation principles

1. **Remove invented behavior before fixing the shadow.** Do not continue masking mirror errors through freezing, dropping steps, or removing stamp fields.
2. Restoring reference behavior does not require paired A/B to demonstrate improvement; parity itself is acceptance. Use A/B only to assess correctness of translation of reference mechanisms.
3. Do not invent STS2-specific fields for STS1. Map only real STS1 state with corresponding reference semantics. Register unmirrored STS1 state supported by the reference as a gap rather than relaxing equality.
4. For each Task, first turn current incorrect behavior into a failing test, then implement the reference semantics. If old tests assert invented behavior, rewrite them as reverse contracts rather than deleting coverage.
5. Within scope, edit, test, build, install, validate in the live game, and commit locally. Do not push or cut search budgets.

---

## Task 1: Remove default freezing, single-step dropping, and the no-surviving-route prohibition

**Files:**
- Modify: `src/main/java/io/github/youqing/sts1solver/verify/AutoPilot.java`
- Modify: `src/main/java/io/github/youqing/sts1solver/search/AsyncSearch.java` (remove only fields/comments required by the prohibition; retain `survives` if ordering uses it)
- Modify: `src/main/java/io/github/youqing/sts1solver/search/BeamSolver.java` (preserve reference Survives ordering semantics only)
- Test: `src/test/java/io/github/youqing/sts1solver/verify/AdoptRouteTest.java`
- Test: `src/test/java/io/github/youqing/sts1solver/verify/NoSurvivingRouteTest.java`
- Test: `src/test/java/io/github/youqing/sts1solver/verify/AutoPilotContinuationTest.java`

**RED contracts:**
```java
@Test public void routeIsNotFrozenByDefault();
@Test public void stateMismatchReplansInsteadOfKeepingAdoptedRoute();
@Test public void unplayableStepReplansFromRootInsteadOfDroppingOnlyThatStep();
@Test public void noSurvivingRouteDoesNotInventDeploymentBan();
@Test public void deathTurnStopStillMatchesBlueprint();
@Test public void liveEndTurnRiskStopStillMatchesBlueprint();
```

`noSurvivingRouteDoesNotInventDeploymentBan` must distinguish the two conditions: `deathTurn == currentTurn` still stops as in the reference; `survives=false` alone must not introduce another gate.
Remove `ADOPT_ROUTE_TO_THE_END` and adopt branch altogether, rather than only changing the default from true to false and retaining an invented product switch.

**GREEN:** exact Continuation by default; any deployment drift clears old source and root-replans. No branches for playing through the plan, continuing despite mismatch, or dropping one individual step.

**Commit:** `fix(exec): restore blueprint deployment and survival semantics`

---

## Task 2: Remove local bounded AUTO and pseudo-Adopt/Freeze; retain only reference controls

**Files:**
- Modify: `src/main/java/io/github/youqing/sts1solver/verify/AutoPilot.java`
- Modify: `src/main/java/io/github/youqing/sts1solver/ui/SolverPanel.java`
- Modify/remove tests: `src/test/java/io/github/youqing/sts1solver/verify/BoundedAutoTargetTest.java`
- Modify/remove tests: `src/test/java/io/github/youqing/sts1solver/verify/RoutePreviewTest.java`
- Reference: `reference/sts2-combatsolver/src/Runtime/SolverController.cs:128-158`
- Reference: `reference/sts2-combatsolver/src/Runtime/SolverProgress.cs`
- Reference: `reference/sts2-combatsolver/src/UI/SolverOverlay.cs` (Adopt/Freeze buttons and tooltips)

**Requirements:**
1. Remove click-Tn-to-play-automatically-through-the-end-of-Tn and `BoundedAutoTarget`. Previous user approval is not an exemption.
2. Do not conflate `AdoptRoute` with `RouteFrozen`. If complete reference search takeover is not feasible this iteration, record both as unimplemented rather than implementing imitation buttons.
3. If implementing `RouteFrozen`, fully satisfy: default false; may be enabled only when neither searching nor deploying and a retained route exists; setting true sets `FullAutoEnabled=false` and cancels deferred search; while frozen, mismatched plans are reference only rather than being executed automatically; Manual search unfreezes.
4. Remove local enhancement that still performs turn-by-turn stamp diagnostics while frozen. Do not invent behavior absent from reference freeze logic.

**RED/GREEN:** no default freeze, no bounded target, independent Adopt and Freeze states. If not fully implemented, corresponding control paths must be absent rather than partial implementations.

**Commit:** `fix(ui): remove non-blueprint route control modes`

---

## Task 3: Reference replay capture and separate normalization paths for Continuation

**Files:**
- Modify: `src/main/java/io/github/youqing/sts1solver/search/ContinuationStamp.java`
- Modify: `src/main/java/io/github/youqing/sts1solver/search/ContinuationPlan.java`
- Modify: `src/main/java/io/github/youqing/sts1solver/search/BeamSolver.java`
- Modify: `src/main/java/io/github/youqing/sts1solver/verify/AutoPilot.java`
- Test: `src/test/java/io/github/youqing/sts1solver/search/ContinuationStampTest.java`
- Test: `src/test/java/io/github/youqing/sts1solver/search/ContinuationPlanTest.java`
- Test: `src/test/java/io/github/youqing/sts1solver/search/BeamSolverContinuationTest.java`
- Blueprint: `reference/sts2-combatsolver/src/Runtime/ContinuationStamp.cs:18-182,337-349`
- Blueprint: `reference/sts2-combatsolver/src/Search/CombatBeamSolver.Terminal.cs:337-390`
- Blueprint: `reference/sts2-combatsolver/src/Search/CombatPlan.cs:1696-1861`

**RED contracts:**
```java
@Test public void handOrderMattersExactlyLikeDrawDiscardAndExhaust();
@Test public void liveAndPredictedCaptureHaveSeparateNormalizationPaths();
@Test public void bestNodeSelectsBoundariesButFinalReplayCapturesTheirStates();
@Test public void replayMissingExpectedBoundaryFailsLoudly();
@Test public void pendingChoiceTerminalOrNonForkableBoundaryIsRejected();
@Test public void reusedResultKeepsBestNodeAndFiltersCurrentTurnActions();
```

**Implementation:**
1. Separate `CaptureLive` and `CapturePredicted`. Low-level append helpers may be shared, but do not replace both normalization paths with one `from(SimState)`.
2. Preserve original list order for hand/draw/discard/exhaust. Remove `sortedByFullKey` and tests treating the hand as an unordered multiset.
3. `PrepareContinuationCapture(best)` selects settled boundaries only. Replay final plan and invoke `CapturePredicted` at expected action/turn; fail explicitly if even one boundary is missing.
4. Reuse follows reference `SolverResult.TryCreateContinuation`: preserve original best route, filter current-turn actions using `StartTurnNumber`, trim forecast, and retain only later continuation entries. Do not return merely a local lookup and then invent execution semantics.
5. Do not delete fields to raise hit rate; repair the shadow if hits remain low.

**Commit:** `fix(search): replay final route for exact continuations`

---

## Task 4: Restore reference potion-strategy composition, persistence, and failure semantics

**Files:**
- Modify: `src/main/java/io/github/youqing/sts1solver/search/PotionStrategySnapshot.java`
- Modify: `src/main/java/io/github/youqing/sts1solver/search/PotionUsePolicy.java`
- Modify: `src/main/java/io/github/youqing/sts1solver/search/BeamSolver.java`
- Modify: `src/main/java/io/github/youqing/sts1solver/config/SolverConfig.java`
- Modify: `src/main/java/io/github/youqing/sts1solver/search/AsyncSearch.java`
- Modify: `src/main/java/io/github/youqing/sts1solver/verify/AutoPilot.java`
- Test: `src/test/java/io/github/youqing/sts1solver/search/PotionStrategySnapshotTest.java`
- Test: `src/test/java/io/github/youqing/sts1solver/search/PotionUsePolicyTest.java`
- Test: `src/test/java/io/github/youqing/sts1solver/search/PotionFinalAnswerPolicyTest.java`
- Test: `src/test/java/io/github/youqing/sts1solver/config/SolverConfigPotionStrategyTest.java`
- Test: `src/test/java/io/github/youqing/sts1solver/verify/PotionPolicyRevisionTest.java`

**RED contracts:**
```java
@Test public void globalDisabledStillAllowsExplicitForceDirective();
@Test public void globalDisabledDisablesOnlyUnregisteredSlotsByDefault();
@Test public void globalPolicyIsNotPersistedAndDefaultsToSmartOnNewSettings();
@Test public void onlyPerSlotDirectivesRoundTrip();
@Test public void forcedOnlyBaselineIsUsedWhenForceExists();
@Test public void optionalPotionsAreChargedAgainstForcedOnlyBaseline();
@Test public void requireAtLeastOneDropsToSmartAfterPotionAlreadyUsedThisCombat();
@Test public void unsatisfiedPolicyThrowsDedicatedExceptionInsteadOfPinnedRescueOrNull();
```

**Implementation:**
1. `AllowsExplicitUse` matches the reference line by line: explicit override takes precedence; global Disabled does not suppress Force; separate `forceAllDisabled` from the forced-only baseline.
2. Do not serialize global policy. Previously persisted global modes are not a reference persistence contract. Retain per-slot `(slot,potionId,directive)`.
3. Remove `policyRevision`, request/result generations, and associated tests. Use the reference strategy-change chain: validate slot+ID, reject during deployment, save, clear ContinuationSource/PendingBaseline, and start `SearchReason.Manual` only if automatic calculation is enabled.
4. Filter final eligibility in a unified candidate pool. If none qualify, use dedicated `PotionPolicyUnsatisfiedException` with reference reason text. Remove invented supplementary forced-potion search.
5. Retain the reference's exact forced-use slot+ID validation and four presets; do not revert correct components together with local inventions.

**Commit:** `fix(search): match blueprint potion policy composition`

---

## Task 5: Complete source audit and remove remaining behaviors absent from the reference but retained by default

**Files:**
- Modify: `docs/research/blueprint-parity.md`
- Modify: `docs/handoff-prompt.md`
- Modify: `engineering-notes.txt`
- Audit: `src/main/java/**`, `src/test/java/**`

Search and address every item:
- `ADOPT_ROUTE_TO_THE_END`, `ROUTE_FROZEN`, `adopt mode`, `retry/drop`
- `applyNoSurvivingRouteStop`, `no_surviving_route`
- `BoundedAutoTarget`, `AUTO → Tn`
- `sortedByFullKey`, `handIsAnUnorderedMultiset`
- `policyRevision`, global policy in `KEY_POTION_STRATEGY`
- Minimal equivalence, local extensions, project customization, user rules, UI adaptation

Classify each behavior into only one of:
1. **Present in the reference:** provide precise file:line and a contract test;
2. **Original STS1 behavior correction:** provide `javap` evidence; do not mislabel it as CombatSolver parity;
3. **Absent from the reference:** remove, without retaining by default.

**Commit:** `docs: enforce source-backed blueprint parity`

---

## Task 6: Verification and live-game acceptance

```bash
./gradlew test --offline
./gradlew jar --offline
git diff --check
```

Validate at least these live-game behaviors:
1. No default `ROUTE_FROZEN`; new turn with exact hit reports `SEARCH_REUSED`; miss replans with reference attribution.
2. An unavailable step/potion slot drift must trigger root replan, rather than dropping one step and continuing.
3. All routes failing to survive alone does not trigger an invented deployment ban; DeathTurn and LiveRisk still stop independently according to the reference.
4. Hand-order changes alter the stamp; missing boundary during final replay fails explicitly.
5. Global Disabled + per-slot Force may and may only use the forced potion. After restart, global returns to Smart and per-slot overrides remain.
6. A strategy change clears old continuation. AUTO off does not start a new search, and changes are rejected during execution.
7. No UI/log remnants of clicking Tn, local default freezing, or single-step dropping.

Record unrun live-game cases as unverified. The final report lists `Correction | Commit | Reference evidence | Automation | Live game | Status`, not merely passing tests.
