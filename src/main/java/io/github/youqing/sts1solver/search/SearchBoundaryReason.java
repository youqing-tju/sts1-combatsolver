package io.github.youqing.sts1solver.search;

/**
 * Reason a candidate route terminates here (reference {@code Search/SearchBoundaryReason}, {@code CombatPlan.cs:51-65}).
 *
 * <p>Required because final ordering key 13 is {@code PolicyBoundaryRank(features.BoundaryReason)},
 * which distinguishes completed routes from those truncated by budget or unknown effects. Substituting the search-wide
 * {@code lastStopReason} gives all candidates the same rank and makes this key meaningless.
 *
 * <p>Enum order does not affect ordering: rank is explicitly assigned by {@link FinalPlanOrdering#policyBoundaryRank},
 * and the reference throws for {@link #DYNAMIC_RESOLUTION} / {@link #MEMORY_NO_PROGRESS} rather than assigning a rank.
 */
public enum SearchBoundaryReason {
    /** Normal convergence (finished / reached terminal state). */
    NONE,
    /** Draw pile is empty and requires shuffling; the trajectory stops here. */
    SHUFFLE,
    /** No playable cards. */
    NO_CARDS,
    /** Encountered an unmirrored effect. */
    UNSUPPORTED_EFFECT,
    /** Deferred effect requiring additional context to resolve (reference {@code DynamicResolution}). */
    DYNAMIC_RESOLUTION,
    /** Waiting for player card selection. */
    PENDING_CHOICE,
    /** Event-level defeat (reference {@code EventDefeat}). */
    EVENT_DEFEAT,
    /** Turn-layer limit. */
    TURN_LIMIT,
    /** Node limit. */
    NODE_LIMIT,
    /** Time budget. */
    TIME_LIMIT,
    /** Repeated memory reclamation without progress (reference {@code MemoryNoProgress}). */
    MEMORY_NO_PROGRESS
}
