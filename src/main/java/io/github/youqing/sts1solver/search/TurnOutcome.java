package io.github.youqing.sts1solver.search;

/**
 * Outcome of one turn (reference {@code TurnOutcome} in {@code Search/CombatPlan.cs:197-205}).
 *
 * <p>Record separately rather than subtracting adjacent nodes: player HP loss/recovery,
 * enemy HP loss, Block, and remaining energy are defined at the turn boundary; reconstructing from nodes afterward would include
 * still-changing block/energy from plans ending in mid-turn.
 *
 * <p>{@link #soldHp} is avoidable HP loss (difference from the best in the same group), used in final ordering key 15.
 */
public final class TurnOutcome {

    public final int turn;
    /** Total unblocked damage this turn. */
    public final int hpLost;
    /** Total HP recovered this turn (the earned portion). */
    public final int hpRecovered;
    /** Enemy HP removed this turn. */
    public final int enemyHpLost;
    /** Avoidable HP loss this turn (reference {@code SoldHp}). */
    public final int soldHp;
    /** Highest actual Block in the same group (reference {@code MaxBlock}). */
    public final int maxBlock;
    public final int actualBlock;
    public final int energyLeft;

    public TurnOutcome(int turn, int hpLost, int hpRecovered, int enemyHpLost, int soldHp,
                       int maxBlock, int actualBlock, int energyLeft) {
        this.turn = turn;
        this.hpLost = hpLost;
        this.hpRecovered = hpRecovered;
        this.enemyHpLost = enemyHpLost;
        this.soldHp = soldHp;
        this.maxBlock = maxBlock;
        this.actualBlock = actualBlock;
        this.energyLeft = energyLeft;
    }

    @Override
    public String toString() {
        return "TurnOutcome{T" + turn + " lost=" + hpLost + " sold=" + soldHp
                + " healed=" + hpRecovered + " enemy=" + enemyHpLost
                + " block=" + actualBlock + "/" + maxBlock + " energy=" + energyLeft + "}";
    }
}
