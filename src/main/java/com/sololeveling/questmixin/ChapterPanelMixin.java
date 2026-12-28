package com.sololeveling.questmixin;

import com.sololeveling.client.QuestSkin;
import dev.ftb.mods.ftblibrary.ui.Panel;
import dev.ftb.mods.ftblibrary.ui.Theme;
import dev.ftb.mods.ftbquests.client.gui.quests.ChapterPanel;
import dev.ftb.mods.ftbquests.client.gui.quests.QuestScreen;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The chapter list: beside the pages for good whenever the screen has room for both, in a frame of its own. */
@Pseudo
@Mixin(value = ChapterPanel.class, remap = false)
public abstract class ChapterPanelMixin extends Panel {
   @Shadow
   @Final
   private QuestScreen questScreen;
   @Shadow
   boolean expanded;

   private ChapterPanelMixin(Panel panel) {
      super(panel);
   }

   @Inject(method = "isPinned", at = @At("HEAD"), cancellable = true)
   private void solo_leveling$docked(CallbackInfoReturnable<Boolean> info) {
      if (QuestSkin.roomy()) {
         info.setReturnValue(QuestSkin.docked());
      }
   }

   @Inject(method = "alignWidgets", at = @At("HEAD"))
   private void solo_leveling$out(CallbackInfo info) {
      if (QuestSkin.docked()) {
         this.expanded = true;
      }
   }

   @Inject(method = "shouldDraw", at = @At("HEAD"), cancellable = true)
   private void solo_leveling$stays(CallbackInfoReturnable<Boolean> info) {
      if (QuestSkin.docked()) {
         info.setReturnValue(true);
      }
   }

   @Inject(method = "drawBackground", at = @At("HEAD"), cancellable = true)
   private void solo_leveling$list(GuiGraphics graphics, Theme theme, int x, int y, int w, int h, CallbackInfo info) {
      QuestSkin.list(graphics, x, y, w, h, this.getContentHeight(), this.getScrollY());
      info.cancel();
   }

   @Inject(method = "draw", at = @At("TAIL"))
   private void solo_leveling$shade(GuiGraphics graphics, Theme theme, int x, int y, int w, int h, CallbackInfo info) {
      if (this.questScreen.isViewingQuest()) {
         QuestSkin.listShade(graphics, x, y, w, h);
      }
   }
}
