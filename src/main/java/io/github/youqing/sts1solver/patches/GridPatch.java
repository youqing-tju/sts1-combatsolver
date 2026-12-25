package io.github.youqing.sts1solver.patches;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.screens.select.HandCardSelectScreen;
import com.megacrit.cardcrawl.ui.buttons.GridSelectConfirmButton;

import io.github.youqing.sts1solver.exec.GridSelector;
import io.github.youqing.sts1solver.exec.HandSelectDriver;

/**
 * Selection-grid driving hooks. Both are timing-sensitive; read {@link GridSelector} comments before changing them.
 */
public final class GridPatch {

    private GridPatch() {
    }

    /**
     * After card update: {@code hb.clicked} has just been overwritten by {@code Hitbox.update()},
     * and the screen reads it immediately in the same frame. Only this timing window works.
     */
    @SpirePatch(clz = AbstractCard.class, method = "update")
    public static class ClickCardInGrid {

        @SpirePostfixPatch
        public static void Postfix(AbstractCard __instance) {
            GridSelector.markClick(__instance);
        }
    }

    /** Confirm button: synthesize mouse input before update, restore afterward. */
    @SpirePatch(clz = GridSelectConfirmButton.class, method = "update")
    public static class ClickConfirmButton {

        @SpirePrefixPatch
        public static void Prefix(GridSelectConfirmButton __instance) {
            GridSelector.prepareConfirm(__instance);
        }

        @SpirePostfixPatch
        public static void Postfix(GridSelectConfirmButton __instance) {
            GridSelector.restoreInput();
        }
    }

    /**
     * Hand-selection screen (Dual Wield, Armaments, Warcry, etc.). This is a separate screen that was previously overlooked.
     */
    @SpirePatch(clz = HandCardSelectScreen.class, method = "update")
    public static class DriveHandSelect {

        @SpirePostfixPatch
        public static void Postfix(HandCardSelectScreen __instance) {
            HandSelectDriver.drive(__instance);
        }
    }
}
