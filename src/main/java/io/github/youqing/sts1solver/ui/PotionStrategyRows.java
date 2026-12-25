package io.github.youqing.sts1solver.ui;

import java.util.ArrayList;
import java.util.List;

import io.github.youqing.sts1solver.search.PotionStrategySnapshot;
import io.github.youqing.sts1solver.search.SolverPotionDirective;

/**
 * Potion-area control model (pure data, directly exercisable in unit tests).
 *
 * <p>Derive each row's display and clickability from the slot view in `StrategyStatusSnapshot` and the current strategy.
 * The panel only draws Row and forwards clicks to {@code AutoPilot.cyclePotionDirective}.
 * Keep layout, hit-testing, and semantics separate so click-through issues do not get entangled with strategy logic.
 *
 * <p>Three rules (design §4.4):
 * <ol>
 *   <li>Only potion rows are clickable; relic/growth rows remain read-only facts;</li>
 *   <li>Non-searchable slots (passive potions/empty slots) have no usable control rather than a nonresponsive click;</li>
 *   <li>Lock all controls during automatic deployment/execution: clicks cannot change configuration (the controller also rejects them, not just UI graying).</li>
 * </ol>
 */
public final class PotionStrategyRows {

    private PotionStrategyRows() {
    }

    /** One potion-control row. */
    public static final class Row {
        /** One-based slot (matches {@code Potion[1]} label). */
        public final int slot;
        public final String potionId;
        public final String text;
        public final SolverPotionDirective directive;
        public final boolean searchable;
        public final boolean locked;

        Row(int slot, String potionId, String text, SolverPotionDirective directive,
            boolean searchable, boolean locked) {
            this.slot = slot;
            this.potionId = potionId;
            this.text = text;
            this.directive = directive;
            this.searchable = searchable;
            this.locked = locked;
        }

        public boolean clickable() {
            return searchable && !locked;
        }

        /** Display label: original snapshot row + current directive + clickability hint. */
        public String label() {
            if (!searchable) {
                return text + " · No control";
            }
            String suffix;
            if (locked) {
                suffix = " · " + directive.label() + " (AUTO locked)";
            } else {
                suffix = " · " + directive.label() + " (Click: " + nextName(directive) + ")";
            }
            return text + suffix;
        }
    }

    /** Generate control rows in slot order. */
    public static List<Row> build(List<StrategyStatusSnapshot.PotionSlotView> slots,
                                  PotionStrategySnapshot strategy, boolean locked) {
        List<Row> out = new ArrayList<Row>();
        if (slots == null) {
            return out;
        }
        PotionStrategySnapshot effective = strategy == null
                ? PotionStrategySnapshot.defaults() : strategy;
        for (StrategyStatusSnapshot.PotionSlotView view : slots) {
            // Displayed slot is one-based, policy key zero-based. Convert only here.
            int strategySlot = view.slot - 1;
            out.add(new Row(view.slot, view.potionId, view.text,
                    effective.directiveFor(strategySlot, view.potionId),
                    view.searchable, locked));
        }
        return out;
    }

    /** Cycle: Smart → Disabled → Force → Smart (consistent with design §4.1). */
    public static SolverPotionDirective cycle(SolverPotionDirective current) {
        if (current == null) {
            return SolverPotionDirective.DISABLED;
        }
        switch (current) {
            case SMART:
                return SolverPotionDirective.DISABLED;
            case DISABLED:
                return SolverPotionDirective.FORCE;
            default:
                return SolverPotionDirective.SMART;
        }
    }

    public static String nextName(SolverPotionDirective current) {
        return cycle(current).label();
    }
}
