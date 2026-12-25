package io.github.youqing.sts1solver.sim;

/**
 * Type of one applied damage event, corresponding to original {@code DamageInfo.DamageType}.
 *
 * <p>The three original types differ in which parts of the pipeline recognize them, rather than damage magnitude (all checked against bytecode):
 *
 * <pre>
 *                Block   Torii   Flame Barrier   Intangible   Tungsten Rod
 * NORMAL           ✅        ✅            ✅        ✅        ✅
 * THORNS           ✅        ❌            ❌        ✅        ✅
 * HP_LOSS          ❌        ❌            ❌        ✅        ✅
 * </pre>
 *
 * <ul>
 *   <li>Block: {@code AbstractCreature.decrementBlock} first checks
 *       {@code if (info.type == HP_LOSS) return damage;} — only HP_LOSS bypasses Block.</li>
 *   <li>Torii / Flame Barrier: bytecode explicitly excludes {@code THORNS} and {@code HP_LOSS},
 *       and both require {@code info.owner != null}.</li>
 *   <li>Intangible: {@code if (damage > 1 && hasPower("IntangiblePlayer")) damage = 1;}
 *       regardless of type, so HP loss is also capped at 1.</li>
 *   <li>Tungsten Rod: {@code AbstractRelic.onLoseHpLast} runs unconditionally at the end of {@code damage()},
 *       so all three types are reduced by 1. This demonstrates that Tungsten Rod also applies to HP loss.</li>
 * </ul>
 *
 * <p>{@code LoseHPAction} is implemented as {@code target.damage(new DamageInfo(source, amount, HP_LOSS))}
 * — HP loss does not use a different pipeline; it is a type value of the same {@code damage()}. In the shadow,
 * HP loss also uses {@link CombatFlow#hitPlayer}, with type {@link #HP_LOSS}.
 */
public enum DamageKind {

    /** Normal attack: all three triggers enabled. */
    NORMAL,

    /** Non-attack damage such as Thorns / Constricted / Pain: uses Block but does not trigger Torii or Flame Barrier. */
    THORNS,

    /** HP loss ({@code LoseHPAction}): bypasses Block, otherwise same as {@link #THORNS}. */
    HP_LOSS
}
