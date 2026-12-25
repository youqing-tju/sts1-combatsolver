package io.github.youqing.sts1solver.mirror;

/**
 * Ironclad attack pool for Infernal Blade.
 *
 * <p>Why hardcoding is valid: decompilation confirms the call to
 * {@code AbstractDungeon.returnTrulyRandomCardInCombat(CardType.ATTACK)}，
 * It obtains the current character's attack pool (Ironclad = red cards), using {@code cardRandomRng}.
 * Red card coverage is 74/75; this pool is complete, with no missing information.
 *
 * <p>Values are generated from {@code cards.json} by {@code tools/gen_attack_pool.py}; do not edit manually.
 */
public final class AttackPool {

    /** {id, cost, dmg, upgradedCost, upgradedDmg} */
    public static final Object[][] CARDS = {
            {"Anger", 0, 6, 0, 8},
            {"Bash", 2, 8, 2, 10},
            {"Blood for Blood", 4, 18, 3, 22},
            {"Bludgeon", 3, 32, 3, 42},
            {"Body Slam", 1, 0, 0, 0},
            {"Carnage", 2, 20, 2, 28},
            {"Clash", 0, 14, 0, 18},
            {"Cleave", 1, 8, 1, 11},
            {"Clothesline", 2, 12, 2, 14},
            {"Dropkick", 1, 5, 1, 8},
            {"Feed", 1, 10, 1, 12},
            {"Fiend Fire", 2, 7, 2, 10},
            {"Headbutt", 1, 9, 1, 12},
            {"Heavy Blade", 2, 14, 2, 14},
            {"Hemokinesis", 1, 15, 1, 20},
            {"Immolate", 2, 21, 2, 28},
            {"Iron Wave", 1, 5, 1, 7},
            {"Perfected Strike", 2, 6, 2, 6},
            {"Pommel Strike", 1, 9, 1, 10},
            {"Pummel", 1, 2, 1, 2},
            {"Rampage", 1, 8, 1, 8},
            {"Reaper", 2, 4, 2, 5},
            {"Reckless Charge", 0, 7, 0, 10},
            {"Searing Blow", 2, 12, 2, 16},
            {"Sever Soul", 2, 16, 2, 22},
            {"Strike_R", 1, 6, 1, 9},
            {"Sword Boomerang", 1, 3, 1, 3},
            {"Thunderclap", 1, 4, 1, 7},
            {"Twin Strike", 1, 5, 1, 7},
            {"Uppercut", 2, 13, 2, 13},
            {"Whirlwind", -1, 5, -1, 8},
            {"Wild Strike", 1, 12, 1, 17},
    };

    private AttackPool() {
    }

    public static int size() {
        return CARDS.length;
    }

    public static String idAt(int index) {
        return (String) CARDS[index][0];
    }

    public static int costAt(int index) {
        return (Integer) CARDS[index][1];
    }

    public static int damageAt(int index) {
        return (Integer) CARDS[index][2];
    }

    public static int upgradedCostAt(int index) {
        return (Integer) CARDS[index][3];
    }

    public static int upgradedDamageAt(int index) {
        return (Integer) CARDS[index][4];
    }
}
