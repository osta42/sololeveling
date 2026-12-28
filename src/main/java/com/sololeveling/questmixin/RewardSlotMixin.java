package com.sololeveling.questmixin;

import com.sololeveling.client.QuestSkin;
import dev.ftb.mods.ftblibrary.icon.Icon;
import dev.ftb.mods.ftblibrary.ui.Button;
import dev.ftb.mods.ftblibrary.ui.Panel;
import dev.ftb.mods.ftblibrary.ui.Theme;
import dev.ftb.mods.ftbquests.client.ClientQuestFile;
import dev.ftb.mods.ftbquests.client.gui.quests.RewardButton;
import dev.ftb.mods.ftbquests.quest.TeamData;
import dev.ftb.mods.ftbquests.quest.reward.Reward;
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

/** A reward sits in a slot: gold while it waits to be taken, violet once it was. */
@Pseudo
@Mixin(value = RewardButton.class, remap = false)
public abstract class RewardSlotMixin extends Button {
   @Shadow
   @Final
   Reward reward;

   private RewardSlotMixin(Panel panel, Component t, Icon i) {
      super(panel, t, i);
   }

   @Inject(method = "drawBackground", at = @At("HEAD"), cancellable = true)
   private void solo_leveling$slot(GuiGraphics graphics, Theme theme, int x, int y, int w, int h, CallbackInfo info) {
      TeamData team = ClientQuestFile.getInstance().selfTeamData;
      boolean taken = team.getClaimType(Minecraft.getInstance().player.getUUID(), this.reward).isClaimed();
      QuestSkin.slot(graphics, x, y, w, h, taken, !taken && team.isCompleted(this.reward.getQuest()), this.isMouseOver());
      info.cancel();
   }
}
