package io.github.youqing.sts1solver.mirror;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** The mirrored semantics of one card (one upgrade state). */
public final class CardMirror {

    public final String key;
    public final List<Effect> effects;
    /** Whether this card requires an enemy target (single-target attack/debuff). Search uses this to determine target branching. */
    public final boolean targeted;
    /** Whether to select one card from hand (Armaments/Warcry/Burning Pact). */
    public final boolean needsChoice;
    /** Exhaust after play (Siphon / Intimidate / Shockwave / Impervious / Fiend Fire, etc.). */
    public final boolean exhaustsOnPlay;

    /** Source pile for selection (hand / discard / exhaust). */
    public final ChoicePile choicePile;
    /** Cost changes during combat (Blood for Blood: reduce cost by 1 on each HP-loss event). */
    public final boolean costDropsWithHpLoss;

    /** Card-selection source. */
    public enum ChoicePile {
        HAND, DISCARD, EXHAUST
    }

    public CardMirror(String key, List<Effect> effects) {
        this(key, effects, false);
    }

    public CardMirror(String key, List<Effect> effects, boolean exhaustsOnPlay) {
        this(key, effects, exhaustsOnPlay, ChoicePile.HAND, false);
    }

    public CardMirror(String key, List<Effect> effects, boolean exhaustsOnPlay,
                      ChoicePile choicePile, boolean costDropsWithHpLoss) {
        this.exhaustsOnPlay = exhaustsOnPlay;
        this.choicePile = choicePile;
        this.costDropsWithHpLoss = costDropsWithHpLoss;
        this.key = key;
        this.effects = Collections.unmodifiableList(new ArrayList<Effect>(effects));
        boolean needsTarget = false;
        for (Effect e : effects) {
            if (e.needsMonsterTarget()) {
                needsTarget = true;
                break;
            }
        }
        this.targeted = needsTarget;

        boolean needsPick = false;
        for (Effect e : effects) {
            if (e instanceof ChoiceEffect) {
                needsPick = true;
                break;
            }
        }
        this.needsChoice = needsPick;
    }

    @Override
    public String toString() {
        return key + effects;
    }
}
