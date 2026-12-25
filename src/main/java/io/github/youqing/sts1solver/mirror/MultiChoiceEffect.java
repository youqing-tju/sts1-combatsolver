package io.github.youqing.sts1solver.mirror;

import io.github.youqing.sts1solver.sim.SimCard;
import io.github.youqing.sts1solver.sim.SimState;

/**
 * An effect selecting multiple cards from hand (Purity: up to 3/5).
 *
 * <p>The only difference from {@link ChoiceEffect} is that selection is a group of indexes rather than one.
 * For differential comparison, these indexes come directly from live state ({@code HandSelectDriver} reports each selection).
 * In search, pass {@code null} so the effect selects by its own policy; a 10-card hand has 1024 subsets,
 * which is impractical for beam search (the reference also limits candidates before expanding similar effects; see
 * {@code CardSelectionCardMirrors}）。
 */
public interface MultiChoiceEffect extends ChoiceEffect {

    /**
     * @param choices hand index array; {@code null} lets the effect choose by its own policy
     */
    void applyWithChoices(SimState state, int targetIndex, SimCard played, int[] choices);

    @Override
    default void applyWithChoice(SimState state, int targetIndex, SimCard played, int choiceIndex) {
        applyWithChoices(state, targetIndex, played,
                choiceIndex < 0 ? null : new int[]{choiceIndex});
    }

    @Override
    default void applyTo(SimState state, int targetIndex, SimCard played) {
        applyWithChoices(state, targetIndex, played, null);
    }
}
