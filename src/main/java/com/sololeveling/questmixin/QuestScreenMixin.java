package com.sololeveling.questmixin;

import com.sololeveling.client.QuestSkin;
import dev.ftb.mods.ftblibrary.ui.BaseScreen;
import dev.ftb.mods.ftblibrary.ui.Theme;
import dev.ftb.mods.ftbquests.client.gui.quests.QuestScreen;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The strip behind the buttons on the right; the sheet behind everything comes from the theme. */
@Pseudo
@Mixin(value = QuestScreen.class, remap = false)
public abstract class QuestScreenMixin extends BaseScreen {
   @Inject(method = "drawBackground", at = @At("TAIL"))
   private void solo_leveling$strip(GuiGraphics graphics, Theme theme, int x, int y, int w, int h, CallbackInfo info) {
      QuestSkin.strip(graphics, x + w - QuestSkin.STRIP, y, QuestSkin.STRIP, h);
   }

   /** No second frame round the whole screen. */
   @Inject(method = "drawForeground", at = @At("HEAD"), cancellable = true)
   private void solo_leveling$noFrame(GuiGraphics graphics, Theme theme, int x, int y, int w, int h, CallbackInfo info) {
      info.cancel();
   }
}
