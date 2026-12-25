package io.github.youqing.sts1solver.search;

/**
 * Potion strategy presets (reference {@code PotionStrategyPreset}).
 *
 * <p>{@link #ONLY_FORCED} is not global {@code RequireAtLeastOne}: it changes only which slots allow explicit use
 * (retaining Force slots, disabling other searchable potions), without requiring a potion in the final plan.
 */
public enum SolverPotionPreset {
    ALL_SMART,
    ALL_PROTECTED,
    ALL_FORCED,
    ONLY_FORCED;

    /** Panel cycle order: all Smart → protect all → force all → only forced. */
    public SolverPotionPreset next() {
        SolverPotionPreset[] all = values();
        return all[(ordinal() + 1) % all.length];
    }
}
