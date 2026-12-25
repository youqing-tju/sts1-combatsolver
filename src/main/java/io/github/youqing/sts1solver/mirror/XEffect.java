package io.github.youqing.sts1solver.mirror;

import io.github.youqing.sts1solver.sim.SimCard;
import io.github.youqing.sts1solver.sim.SimState;

/**
 * Effect of an X-cost card (Whirlwind).
 *
 * <p>X is determined at the instant of play and equals all current energy. The effect cannot use a fixed amount;
 * pass x explicitly. This matches game semantics (when {@code AbstractCard.cost == -1},
 * playing consumes all energy and the card reads {@code energyOnUse}).
 */
public interface XEffect extends Effect {

    void applyWithX(SimState state, int targetIndex, SimCard played, int x);

    @Override
    default void applyTo(SimState state, int targetIndex, SimCard played) {
        applyWithX(state, targetIndex, played, 0);
    }
}
