package com.sololeveling.questmixin;

import com.sololeveling.client.QuestSkin;
import dev.ftb.mods.ftblibrary.ui.Theme;
import dev.ftb.mods.ftbquests.client.gui.quests.DepSidePanel;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The arrows that open what comes before a page and what follows it. */
@Pseudo
@Mixin(targets = "dev.ftb.mods.ftbquests.client.gui.quests.ViewQuestPanel$DepSidePanelToggleButton", remap = false)
public abstract class DepArrowMixin {
   @Shadow
   @Final
   private boolean leftSide;
   @Shadow
   @Final
   private int uncompletedDeps;

   @Shadow
   private DepSidePanel getDepPanel() {
      throw new AssertionError();
   }

   @Inject(method = "drawIcon", at = @At("HEAD"), cancellable = true)
   private void solo_leveling$arrow(GuiGraphics graphics, Theme theme, int x, int y, int w, int h, CallbackInfo info) {
      DepSidePanel panel = this.getDepPanel();
      QuestSkin.arrow(graphics, x, y, w, h, this.leftSide != panel.isOpen(), panel.isEmpty(), this.leftSide && this.uncompletedDeps > 0);
      info.cancel();
   }
}
