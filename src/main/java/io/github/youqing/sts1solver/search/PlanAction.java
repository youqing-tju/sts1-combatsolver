package io.github.youqing.sts1solver.search;

/**
 * One search action, corresponding to {@code PlanActionKind} in reference {@code src/Search/CombatPlan.cs:8}.
 * The reference treats playing a card, using a potion, and ending the turn as first-class actions instead of always playing available cards before ending.
 */
public final class PlanAction {

    public enum Kind {
        PLAY_CARD,
        USE_POTION,
        END_TURN
    }

    public final Kind kind;
    /** Hand index (valid for PLAY_CARD). */
    public final int cardIndex;
    /** Target enemy index, -1 means unspecified. */
    public final int targetIndex;

    /**
     * Selected card index in hand after playing this card; -1 means no selection is required.
     * Corresponds to reference {@code PlanAction.Choice} ({@code src/Search/CombatPlan.cs:132}).
     */
    public final int choiceIndex;

    /**
     * Multi-selection ({@code PlanCardChoice.Cards} is a group): selected index array; {@code null} means single/no selection.
     *
     * <p>Reference {@code CardChoiceSpec} uses {@code MinCount/MaxCount} to permit multiple selections
     * (Gambler's Brew discards multiple cards; Elixir exhausts multiple). Single selection still uses {@link #choiceIndex}; do not mix these.
     */
    public final int[] choiceIndices;

    private PlanAction(Kind kind, int cardIndex, int targetIndex, int choiceIndex) {
        this(kind, cardIndex, targetIndex, choiceIndex, null);
    }

    private PlanAction(Kind kind, int cardIndex, int targetIndex, int choiceIndex,
                       int[] choiceIndices) {
        this.kind = kind;
        this.cardIndex = cardIndex;
        this.targetIndex = targetIndex;
        this.choiceIndex = choiceIndex;
        this.choiceIndices = choiceIndices;
    }

    public static PlanAction play(int cardIndex, int targetIndex) {
        return new PlanAction(Kind.PLAY_CARD, cardIndex, targetIndex, -1);
    }

    public static PlanAction play(int cardIndex, int targetIndex, int choiceIndex) {
        return new PlanAction(Kind.PLAY_CARD, cardIndex, targetIndex, choiceIndex);
    }

    /** Use one potion slot ({@code cardIndex} is reused as potion slot, corresponding to reference {@code UsePotion}). */
    public static PlanAction potion(int slotIndex, int targetIndex) {
        return new PlanAction(Kind.USE_POTION, slotIndex, targetIndex, -1);
    }

    /** Same, with a choice among three offered cards (potion selection screen). */
    public static PlanAction potion(int slotIndex, int targetIndex, int choiceIndex) {
        return new PlanAction(Kind.USE_POTION, slotIndex, targetIndex, choiceIndex);
    }

    /** Potion-triggered multiple selection (Gambler's Brew discards multiple / Elixir exhausts multiple). */
    public static PlanAction potionMulti(int slotIndex, int targetIndex, int[] choiceIndices) {
        return new PlanAction(Kind.USE_POTION, slotIndex, targetIndex, -1, choiceIndices);
    }

    public static PlanAction endTurn() {
        return new PlanAction(Kind.END_TURN, -1, -1, -1);
    }

    @Override
    public String toString() {
        if (kind == Kind.END_TURN) {
            return "END_TURN";
        }
        if (kind == Kind.USE_POTION) {
            if (choiceIndices != null) {
                StringBuilder sb = new StringBuilder("POTION[").append(cardIndex).append("]->")
                        .append(targetIndex).append(" pick[");
                for (int i = 0; i < choiceIndices.length; i++) {
                    if (i > 0) {
                        sb.append(',');
                    }
                    sb.append(choiceIndices[i]);
                }
                return sb.append(']').toString();
            }
            return "POTION[" + cardIndex + "]->" + targetIndex
                    + (choiceIndex >= 0 ? " pick[" + choiceIndex + "]" : "");
        }
        return "PLAY[" + cardIndex + "]->" + targetIndex
                + (choiceIndex >= 0 ? " pick[" + choiceIndex + "]" : "");
    }
}
