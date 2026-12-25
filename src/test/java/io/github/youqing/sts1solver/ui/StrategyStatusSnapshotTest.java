package io.github.youqing.sts1solver.ui;

import io.github.youqing.sts1solver.sim.SimState;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StrategyStatusSnapshotTest {
    @Test
    void potionRowsPreserveSlotsCostAndActionShape() {
        SimState s = new SimState();
        s.potions.add("Fire Potion");
        s.potions.add("Fruit Juice");
        s.potions.add(null);
        s.potionSlots = 3;

        StrategyStatusSnapshot view = StrategyStatusSnapshot.from(s);

        assertTrue(view.lines().contains(
                "Potion[1] Fire Potion · Active/target · Threshold 9 HP"));
        assertTrue(view.lines().contains(
                "Potion[2] Fruit Juice · Active · Threshold 18 HP"));
        assertTrue(view.lines().contains("Empty potion slots ×1"));
    }

    @Test
    void passivePotionDoesNotShowFakeActiveSpendingThreshold() {
        SimState s = new SimState();
        s.potions.add("FairyPotion");

        StrategyStatusSnapshot view = StrategyStatusSnapshot.from(s);

        assertTrue(view.lines().contains(
                "Potion[1] FairyPotion · Passive · No active-use threshold"));
        assertFalse(view.lines().get(0).contains("Threshold 9 HP"));
    }

    @Test
    void choicePotionIsLabelledAsChoice() {
        SimState s = new SimState();
        s.potions.add("PowerPotion");

        assertTrue(StrategyStatusSnapshot.from(s).lines().contains(
                "Potion[1] PowerPotion · Active/choice · Threshold 9 HP"));
    }

    @Test
    void emptySlotPlaceholderIsCountedAsEmptyNotAsAPotion() {
        SimState s = new SimState();
        s.potions.add("DistilledChaos");
        // 原版空槽是 PotionSlot 实例，ID 就是 "Potion Slot"（javap 核实），不是 null
        s.potions.add("Potion Slot");
        s.potions.add("Potion Slot");
        s.potionSlots = 3;

        StrategyStatusSnapshot view = StrategyStatusSnapshot.from(s);
        String all = String.join("\n", view.lines());

        assertTrue(view.lines().contains("Potion[1] DistilledChaos · Active · Threshold 9 HP"));
        assertTrue(view.lines().contains("Empty potion slots ×2"));
        assertFalse(all.contains("Potion Slot · Active"));
        assertFalse(all.contains("Potion[2] Potion Slot"));
    }

    @Test
    void relicWarningAndPositiveGrowthAreReadOnlyFacts() {
        SimState s = new SimState();
        s.hp = 63;
        s.maxHp = 83;
        s.relics.put("Shuriken", 2);
        s.relics.put("Test Relic", -1);
        s.playerPowers.put("Strength", 2);
        s.playerPowers.put("Dexterity", -3);
        s.playerPowers.put("Demon Form", 1);

        StrategyStatusSnapshot view = StrategyStatusSnapshot.from(s);
        String all = String.join("\n", view.lines());

        assertTrue(all.contains("Shuriken=2"));
        assertTrue(all.contains("Test Relic=-1"));
        assertTrue(all.contains("Unmirrored relics: 1: Test Relic"));
        assertTrue(all.contains("Growth HP/max 63/83"));
        assertTrue(all.contains("Strength=2"));
        assertTrue(all.contains("Demon Form=1"));
        assertFalse(all.contains("Dexterity="));
        assertFalse(all.contains("budget"));
        assertFalse(all.contains("Ignore out-of-combat gains"));
    }
}
