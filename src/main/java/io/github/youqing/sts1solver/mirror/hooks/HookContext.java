package io.github.youqing.sts1solver.mirror.hooks;

import io.github.youqing.sts1solver.sim.SimCard;
import io.github.youqing.sts1solver.sim.SimMonster;

/**
 * Hook callback inputs. Use fields appropriate to each phase; leave unused fields at their defaults.
 *
 * <p>Use one context object rather than seven callback interfaces: phase-shared values (current card, target)
 * are identical, and splitting interfaces would require seven separate registry entries.
 */
public final class HookContext {

    /** USE_CARD: card currently being played. */
    public SimCard card;
    /** USE_CARD: target enemy index, -1 means no target. */
    public int targetIndex = -1;

    /** APPLY_POWER: applied power ID and stacks. */
    public String appliedPower;
    public int appliedAmount;
    /** APPLY_POWER: enemy receiving the power. */
    public SimMonster appliedTo;

    /** GAINED_BLOCK: actual Block gained this time. */
    public int gainedBlock;

    public static HookContext none() {
        return new HookContext();
    }
}
