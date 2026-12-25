package io.github.youqing.sts1solver.mirror.hooks;

/**
 * Combat hook points corresponding one-to-one with STS1 {@code AbstractPower} callbacks.
 *
 * <p>Each enum value has a specific bytecode caller, not an inference from card text:
 *
 * <pre>
 * START_OF_TURN             AbstractCreature.applyStartOfTurnPowers()
 *                           → All powers invoke atStartOfTurn() in order
 * START_OF_TURN_POST_DRAW   AbstractCreature.applyStartOfTurnPostDrawPowers()
 *                           → All powers invoke atStartOfTurnPostDraw() in order
 * END_OF_TURN_PRE_CARDS     AbstractRoom.applyEndOfTurnPreCardPowers()
 *                           → All powers invoke atEndOfTurnPreEndTurnCards(true) in order
 * END_OF_TURN               AbstractRoom.endTurn() → AbstractCreature.applyEndOfTurnTriggers()
 *                           → Invoke atEndOfTurn(true) only for the player
 * USE_CARD                  UseCardAction → power.onUseCard(card, action)
 * APPLY_POWER               ApplyPowerAction → power.onApplyPower(power, target, source)
 * GAINED_BLOCK              AbstractCreature.addBlock(float) → power.onGainedBlock(float)
 * </pre>
 *
 * <p>Note that {@code atEndOfTurnPreEndTurnCards} and {@code atEndOfTurn} occur at different times:
 * the former before hand discard (Metallicize), the latter afterward (Combust). Verified bytecode shows
 * {@code applyEndOfTurnTriggers} invokes only {@code atEndOfTurn} for the player.
 * Conflating these would make Metallicize late and Combust early.
 */
public enum HookPhase {
    START_OF_TURN,
    START_OF_TURN_POST_DRAW,
    END_OF_TURN_PRE_CARDS,
    END_OF_TURN,
    USE_CARD,
    APPLY_POWER,
    GAINED_BLOCK
}
