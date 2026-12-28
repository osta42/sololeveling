package com.sololeveling.questmixin;

import com.sololeveling.client.QuestSkin;
import dev.ftb.mods.ftblibrary.ui.Theme;
import dev.ftb.mods.ftbquests.client.ClientQuestFile;
import dev.ftb.mods.ftbquests.client.gui.quests.ChapterPanel;
import dev.ftb.mods.ftbquests.client.gui.quests.QuestScreen;
import dev.ftb.mods.ftbquests.quest.ChapterGroup;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The heading over a group of chapters. In edit mode FTB draws it itself, with its + button. */
@Pseudo
@Mixin(value = ChapterPanel.ChapterGroupButton.class, remap = false)
public abstract class GroupRowMixin extends ChapterPanel.ListButton {
   @Shadow
   @Final
   public ChapterGroup group;

   private GroupRowMixin(ChapterPanel panel) {
      super(panel, null, null);
   }

   @Inject(method = "draw", at = @At("HEAD"), cancellable = true)
   private void solo_leveling$draw(GuiGraphics graphics, Theme theme, int x, int y, int w, int h, CallbackInfo info) {
      if (!ClientQuestFile.getInstance().canEdit()) {
         QuestSkin.groupRow(graphics, this.title, x, y, w, h, this.group.isGuiCollapsed(), this.isMouseOver());
         info.cancel();
      }
   }

   @Inject(method = "getActualWidth", at = @At("RETURN"), cancellable = true)
   private void solo_leveling$width(QuestScreen screen, CallbackInfoReturnable<Integer> info) {
      info.setReturnValue(Math.min(QuestSkin.listCap(screen.width), info.getReturnValue()));
   }
}
