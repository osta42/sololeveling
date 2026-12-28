package com.sololeveling.questmixin;

import com.sololeveling.client.QuestSkin;
import dev.ftb.mods.ftblibrary.icon.Icon;
import dev.ftb.mods.ftblibrary.ui.Button;
import dev.ftb.mods.ftblibrary.ui.Panel;
import dev.ftb.mods.ftblibrary.ui.Theme;
import dev.ftb.mods.ftbquests.client.ClientQuestFile;
import dev.ftb.mods.ftbquests.client.gui.quests.TaskButton;
import dev.ftb.mods.ftbquests.quest.task.Task;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** A task sits in a slot, violet once it is done. */
@Pseudo
@Mixin(value = TaskButton.class, remap = false)
public abstract class TaskSlotMixin extends Button {
   @Shadow
   @Final
   Task task;

   private TaskSlotMixin(Panel panel, Component t, Icon i) {
      super(panel, t, i);
   }

   @Inject(method = "drawBackground", at = @At("HEAD"), cancellable = true)
   private void solo_leveling$slot(GuiGraphics graphics, Theme theme, int x, int y, int w, int h, CallbackInfo info) {
      QuestSkin.slot(graphics, x, y, w, h, ClientQuestFile.getInstance().selfTeamData.isCompleted(this.task), false, this.isMouseOver());
      info.cancel();
   }
}
