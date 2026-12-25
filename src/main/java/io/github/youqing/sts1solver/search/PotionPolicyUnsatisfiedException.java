package io.github.youqing.sts1solver.search;

/**
 * No executable route satisfies the potion policy (reference {@code PotionPolicyUnsatisfiedException},
 * {@code CombatBeamSolver.FinalPlanOrdering.cs:274-282}）。
 *
 * <p>Why an exception rather than {@code null}: higher layers interpret {@code null} as nothing to do this turn
 * and end the turn, taking avoidable damage. The actual meaning is that the search space contains no route satisfying
 * forced potion use / at-least-one potion / disabled slots. These must be distinguishable events.
 *
 * <p>Message selection matches the reference, choosing one by priority:
 * <ol>
 *   <li>Force exists and is unsatisfied: {@code Required potion must be used, but search found no executable plan: <list>.}</li>
 *   <li>RequireAtLeastOne and no potion used: {@code Current potion strategy requires at least one potion, but search found no executable potion plan.}</li>
 *   <li>Otherwise: {@code Current potion strategy has no executable plan.}</li>
 * </ol>
 */
public class PotionPolicyUnsatisfiedException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public PotionPolicyUnsatisfiedException(String message) {
        super(message);
    }
}
