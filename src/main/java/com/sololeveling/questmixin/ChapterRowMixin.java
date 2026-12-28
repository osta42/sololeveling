package com.sololeveling.questmixin;

import com.sololeveling.client.QuestSkin;
import dev.ftb.mods.ftblibrary.ui.Theme;
import dev.ftb.mods.ftblibrary.util.TooltipList;
import dev.ftb.mods.ftbquests.client.ClientQuestFile;
import dev.ftb.mods.ftbquests.client.gui.quests.ChapterPanel;
import dev.ftb.mods.ftbquests.client.gui.quests.QuestScreen;
import dev.ftb.mods.ftbquests.quest.Chapter;
import dev.ftb.mods.ftbquests.quest.TeamData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** One chapter: its icon, its name, and how far it is, or the present that waits in it. */
@Pseudo
@Mixin(value = ChapterPanel.ChapterButton.class, remap = false)
public abstract class ChapterRowMixin extends ChapterPanel.ListButton {
   @Shadow
   @Final
   private Chapter chapter;

   private ChapterRowMixin(ChapterPanel panel) {
      super(panel, null, null);
   }

   @Inject(method = "draw", at = @At("HEAD"), cancellable = true)
   private void solo_leveling$draw(GuiGraphics graphics, Theme theme, int x, int y, int w, int h, CallbackInfo info) {
      TeamData team = ClientQuestFile.getInstance().selfTeamData;
      int indent = this.chapter.getGroup().isDefaultGroup() ? 0 : 5;
      boolean closed = !this.chapter.hasAnyVisibleChildren();
      QuestSkin.chapterRow(graphics, this.title, x, y, w, h, indent, team.getRelativeProgress(this.chapter), ((QuestScreen)this.getGui()).isChapterSelected(this.chapter),
         this.isMouseOver(), closed, !closed && team.hasUnclaimedRewards(Minecraft.getInstance().player.getUUID(), this.chapter));
      this.icon.draw(graphics, x + 4 + indent, y + 1, 12, 12);
      info.cancel();
   }

   @Inject(method = "getActualWidth", at = @At("HEAD"), cancellable = true)
   private void solo_leveling$width(QuestScreen screen, CallbackInfoReturnable<Integer> info) {
      int indent = this.chapter.getGroup().isDefaultGroup() ? 0 : 5;
      info.setReturnValue(Math.min(QuestSkin.listCap(screen.width), Minecraft.getInstance().font.width(this.title) + 20 + indent + QuestSkin.rowExtra()));
   }

   /** A name that was cut can be read whole under the mouse. */
   @Inject(method = "addMouseOverText", at = @At("HEAD"))
   private void solo_leveling$whole(TooltipList list, CallbackInfo info) {
      if (Minecraft.getInstance().font.width(this.title) + 20 + 5 + QuestSkin.rowExtra() > this.width) {
         list.add(this.title);
      }
   }
}
