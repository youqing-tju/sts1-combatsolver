package io.github.youqing.sts1solver.search;

/**
 * Global potion mode (reference {@code SolverPotionPolicy}, {@code PotionUsePolicy.cs:26-49}).
 *
 * <p>The three modes differ in constraint strength rather than preference:
 * <ul>
 *   <li>{@link #DISABLED} — explicit potion count in final route must be zero, even under a Force override (historical comment);</li>
 *   <li>{@link #SMART} — using no potion is allowed; potion use must buy survival (or victory); cost gate matches
 *       {@link PotionUsePolicy}；</li>
 *   <li>{@link #REQUIRE_AT_LEAST_ONE} — at least one potion, while still satisfying victory and additional-cost constraints.</li>
 * </ul>
 *
 * <p>{@code REQUIRE_AT_LEAST_ONE} is not Force for every slot: it requires at least one potion;
 * valuation determines which one.
 */
public enum SolverPotionPolicy {
    DISABLED,
    SMART,
    REQUIRE_AT_LEAST_ONE;

    /** Parse a configured name; return {@code null} if unknown (caller decides the fallback). */
    public static SolverPotionPolicy parse(String raw) {
        if (raw == null) {
            return null;
        }
        String trimmed = raw.trim();
        for (SolverPotionPolicy policy : values()) {
            if (policy.name().equalsIgnoreCase(trimmed)) {
                return policy;
            }
        }
        return null;
    }
}
