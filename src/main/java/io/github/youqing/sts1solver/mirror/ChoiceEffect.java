package io.github.youqing.sts1solver.mirror;

import io.github.youqing.sts1solver.sim.SimCard;
import io.github.youqing.sts1solver.sim.SimState;

/**
 * Effect requiring selection of one card from hand (Armaments / Warcry / Burning Pact).
 *
 * <p>The reference models selection as part of an action ({@code PlanAction.Choice},
 * {@code src/Search/CombatPlan.cs:132}): search chooses both which card to play and which to select.
 * Pass choiceIndex down from the action accordingly.
 *
 * <p>{@code choiceIndex} refers to the index in hand after playing the current card.
 */
public interface ChoiceEffect extends Effect {

    void applyWithChoice(SimState state, int targetIndex, SimCard played, int choiceIndex);

    @Override
    default void applyTo(SimState state, int targetIndex, SimCard played) {
        applyWithChoice(state, targetIndex, played, -1);
    }
}
