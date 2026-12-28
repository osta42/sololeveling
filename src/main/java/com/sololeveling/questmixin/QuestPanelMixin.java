package com.sololeveling.questmixin;

import com.sololeveling.client.QuestSkin;
import dev.ftb.mods.ftblibrary.ui.Panel;
import dev.ftb.mods.ftblibrary.ui.Theme;
import dev.ftb.mods.ftbquests.client.ClientQuestFile;
import dev.ftb.mods.ftbquests.client.gui.quests.ChapterPanel;
import dev.ftb.mods.ftbquests.client.gui.quests.QuestPanel;
import dev.ftb.mods.ftbquests.client.gui.quests.QuestScreen;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The pages stand beside the chapter list, not under it, with the chapter's name over them. */
@Pseudo
@Mixin(value = QuestPanel.class, remap = false)
public abstract class QuestPanelMixin extends Panel {
   @Shadow
   @Final
   private QuestScreen questScreen;
   @Shadow
   double centerQuestX;

   private QuestPanelMixin(Panel panel) {
      super(panel);
   }

   private int solo_leveling$left() {
      if (QuestSkin.docked()) {
         for (Object w : this.questScreen.getWidgets()) {
            if (w instanceof ChapterPanel list && list.width >= 60) {
               return list.width;
            }
         }
      }
      return QuestSkin.STRIP;
   }

   private void solo_leveling$place() {
      int left = this.solo_leveling$left();
      this.setPosAndSize(left, 1, this.questScreen.width - left - QuestSkin.STRIP, this.questScreen.height - 2);
   }

   @Inject(method = "alignWidgets", at = @At("TAIL"))
   private void solo_leveling$beside(CallbackInfo info) {
      this.solo_leveling$place();
   }

   /** The list came, went or changed its width: the pages move over, and what was in the middle stays there. */
   @Inject(method = "draw", at = @At("HEAD"))
   private void solo_leveling$follow(GuiGraphics graphics, Theme theme, int x, int y, int w, int h, CallbackInfo info) {
      if (this.posX != this.solo_leveling$left()) {
         int before = this.width;
         this.solo_leveling$place();
         this.setScrollX(this.getScrollX() + (before - this.width) / 2.0);
      }
   }

   @Inject(method = "draw", at = @At("TAIL"))
   private void solo_leveling$header(GuiGraphics graphics, Theme theme, int x, int y, int w, int h, CallbackInfo info) {
      // FTB takes the middle of the screen for the middle of the pages; the place it remembers would creep
      double pitch = this.questScreen.getQuestButtonSize() + this.questScreen.getQuestButtonSpacing();
      this.centerQuestX += (this.posX + this.width / 2.0 - this.questScreen.width / 2.0) / pitch;
      ClientQuestFile file = ClientQuestFile.getInstance();
      this.questScreen.getSelectedChapter().ifPresent(chapter ->
         QuestSkin.header(graphics, chapter.getTitle(), file.selfTeamData.getRelativeProgress(chapter), this.posX, 0, this.width, this.questScreen.height, file.canEdit()));
   }
}
