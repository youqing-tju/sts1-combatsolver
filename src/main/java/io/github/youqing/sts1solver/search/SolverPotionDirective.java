package io.github.youqing.sts1solver.search;

/**
 * Directive for one potion slot (reference {@code SolverPotionDirective}).
 *
 * <p>{@link #SMART} means no override: persistence deletes the slot's record
 * instead of storing SMART. Otherwise changing potions in that slot would leave a stale user-setting record.
 */
public enum SolverPotionDirective {
    SMART,
    DISABLED,
    FORCE;

    /** User-readable panel label, not the enum constant name. */
    public String label() {
        switch (this) {
            case DISABLED:
                return "Disabled";
            case FORCE:
                return "Force";
            default:
                return "Smart";
        }
    }

    public static SolverPotionDirective parse(String raw) {
        if (raw == null) {
            return null;
        }
        String trimmed = raw.trim();
        for (SolverPotionDirective directive : values()) {
            if (directive.name().equalsIgnoreCase(trimmed)) {
                return directive;
            }
        }
        return null;
    }
}
