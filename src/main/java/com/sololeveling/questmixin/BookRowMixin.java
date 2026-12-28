package com.sololeveling.questmixin;

import com.sololeveling.client.QuestSkin;
import dev.ftb.mods.ftblibrary.ui.Theme;
import dev.ftb.mods.ftblibrary.ui.input.MouseButton;
import dev.ftb.mods.ftbquests.client.ClientQuestFile;
import dev.ftb.mods.ftbquests.client.gui.quests.ChapterPanel;
import dev.ftb.mods.ftbquests.client.gui.quests.QuestScreen;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The first row: the book's name, how much of it is done, and the button that puts the list away or keeps it out. */
@Pseudo
@Mixin(value = ChapterPanel.ModpackButton.class, remap = false)
public abstract class BookRowMixin extends ChapterPanel.ListButton {
   private BookRowMixin(ChapterPanel panel) {
      super(panel, null, null);
   }

   private boolean solo_leveling$overPin() {
      return this.isMouseOver() && this.getMouseX() > this.getX() + this.width - 18;
   }

   @Inject(method = "draw", at = @At("HEAD"), cancellable = true)
   private void solo_leveling$draw(GuiGraphics graphics, Theme theme, int x, int y, int w, int h, CallbackInfo info) {
      ClientQuestFile file = ClientQuestFile.getInstance();
      if (!file.canEdit()) {
         QuestSkin.bookRow(graphics, this.title, x, y, w, h, file.selfTeamData.getRelativeProgress(file), this.isMouseOver(), this.solo_leveling$overPin());
         info.cancel();
      }
   }

   @Inject(method = "onClicked", at = @At("HEAD"), cancellable = true)
   private void solo_leveling$putAway(MouseButton button, CallbackInfo info) {
      if (QuestSkin.roomy() && this.getMouseX() > this.getX() + this.width - 18) {
         this.playClickSound();
         QuestSkin.tucked = !QuestSkin.tucked;
         this.chapterPanel.setExpanded(!QuestSkin.tucked);
         info.cancel();
      }
   }

   @Inject(method = "getActualWidth", at = @At("RETURN"), cancellable = true)
   private void solo_leveling$width(QuestScreen screen, CallbackInfoReturnable<Integer> info) {
      info.setReturnValue(Math.min(QuestSkin.listCap(screen.width), info.getReturnValue() + QuestSkin.rowExtra()));
   }
}
