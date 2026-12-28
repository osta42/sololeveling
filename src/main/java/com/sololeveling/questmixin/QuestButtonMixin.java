package com.sololeveling.questmixin;

import com.sololeveling.client.QuestSkin;
import com.sololeveling.client.QuestStates;
import dev.ftb.mods.ftblibrary.icon.Icon;
import dev.ftb.mods.ftblibrary.ui.Button;
import dev.ftb.mods.ftblibrary.ui.Panel;
import dev.ftb.mods.ftblibrary.ui.Theme;
import dev.ftb.mods.ftbquests.client.ClientQuestFile;
import dev.ftb.mods.ftbquests.client.gui.quests.QuestButton;
import dev.ftb.mods.ftbquests.client.gui.quests.QuestScreen;
import dev.ftb.mods.ftbquests.quest.Quest;
import dev.ftb.mods.ftbquests.quest.TeamData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** One page on the map: its plate, its icon, its state. */
@Pseudo
@Mixin(value = QuestButton.class, remap = false)
public abstract class QuestButtonMixin extends Button {
   @Shadow
   @Final
   protected QuestScreen questScreen;
   @Shadow
   @Final
   Quest quest;

   private QuestButtonMixin(Panel panel, Component t, Icon i) {
      super(panel, t, i);
   }

   @Shadow
   protected abstract String getShape();

   @Inject(method = "draw", at = @At("HEAD"), cancellable = true)
   private void solo_leveling$draw(GuiGraphics graphics, Theme theme, int x, int y, int w, int h, CallbackInfo info) {
      TeamData team = ClientQuestFile.getInstance().selfTeamData;
      if (ClientQuestFile.getInstance().canEdit()) {
         return; // whoever edits the book needs FTB's own marks
      }
      Minecraft mc = Minecraft.getInstance();
      QuestSkin.State state = QuestStates.of(team, this.quest);
      String shape = this.getShape();
      boolean selected = this.questScreen.getViewedQuest() == this.quest;
      QuestSkin.node(graphics, shape, x, y, w, h, state, this.isMouseOver(), selected);
      if (!this.icon.isEmpty()) {
         int s = (int)(w * 0.6F * (float)this.quest.getIconScale());
         this.icon.draw(graphics, x + (w - s) / 2, y + (h - s) / 2, s, s);
      }
      QuestSkin.nodeOver(graphics, shape, x, y, w, h, state, team.getRelativeProgress(this.quest), this.isMouseOver(), team.isQuestPinned(mc.player, this.quest.id),
         !this.quest.shouldHideLockIcon());
      info.cancel();
   }
}
