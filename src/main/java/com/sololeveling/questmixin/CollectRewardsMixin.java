package com.sololeveling.questmixin;

import com.sololeveling.client.QuestSkin;
import dev.ftb.mods.ftblibrary.icon.Icon;
import dev.ftb.mods.ftblibrary.ui.Button;
import dev.ftb.mods.ftblibrary.ui.Panel;
import dev.ftb.mods.ftblibrary.ui.Theme;
import dev.ftb.mods.ftbquests.client.gui.quests.CollectRewardsButton;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The present at the top right: gold while something waits to be taken. */
@Pseudo
@Mixin(value = CollectRewardsButton.class, remap = false)
public abstract class CollectRewardsMixin extends Button {
   private CollectRewardsMixin(Panel panel, Component t, Icon i) {
      super(panel, t, i);
   }

   @Shadow
   private boolean anyUnclaimedRewards() {
      throw new AssertionError();
   }

   @Inject(method = "draw", at = @At("HEAD"), cancellable = true)
   private void solo_leveling$draw(GuiGraphics graphics, Theme theme, int x, int y, int w, int h, CallbackInfo info) {
      QuestSkin.tab(graphics, x, y, w, h, this.isMouseOver());
      QuestSkin.present(graphics, x + (w - 12) / 2, y + (h - 12) / 2, 12, this.anyUnclaimedRewards());
      info.cancel();
   }
}
