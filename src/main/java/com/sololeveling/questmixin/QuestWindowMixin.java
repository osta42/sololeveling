package com.sololeveling.questmixin;

import com.sololeveling.client.QuestSkin;
import com.sololeveling.client.QuestStates;
import dev.ftb.mods.ftblibrary.icon.Icon;
import dev.ftb.mods.ftblibrary.ui.BlankPanel;
import dev.ftb.mods.ftblibrary.ui.ModalPanel;
import dev.ftb.mods.ftblibrary.ui.Panel;
import dev.ftb.mods.ftblibrary.ui.TextField;
import dev.ftb.mods.ftblibrary.ui.Theme;
import dev.ftb.mods.ftbquests.client.ClientQuestFile;
import dev.ftb.mods.ftbquests.client.gui.quests.QuestScreen;
import dev.ftb.mods.ftbquests.client.gui.quests.ViewQuestPanel;
import dev.ftb.mods.ftbquests.quest.Quest;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** An open page: a wider System window, its state on the upper edge. */
@Pseudo
@Mixin(value = ViewQuestPanel.class, remap = false)
public abstract class QuestWindowMixin extends ModalPanel {
   @Shadow
   @Final
   private QuestScreen questScreen;
   @Shadow
   private Quest quest;
   @Shadow
   private Icon icon;
   @Shadow
   private BlankPanel panelContent;
   @Shadow
   private TextField titleField;

   private QuestWindowMixin(Panel panel) {
      super(panel);
   }

   /** Wide enough that the text runs in long lines, never wider than the screen allows. */
   @ModifyConstant(method = "addWidgets", constant = @Constant(intValue = 200))
   private int solo_leveling$wide(int width) {
      return Math.max(200, Math.min(270, this.questScreen.width - 60));
   }

   /** A long title breaks into lines instead of pushing the window past the screen. */
   @ModifyConstant(method = "addWidgets", constant = @Constant(intValue = 500))
   private int solo_leveling$title(int width) {
      return Math.max(150, Math.min(300, this.questScreen.width - 120));
   }

   /** Room for the state's tag over a page as tall as the screen; and under a title of two lines the text used to run out of the window. */
   @Inject(method = "addWidgets", at = @At("TAIL"))
   private void solo_leveling$inside(CallbackInfo info) {
      if (this.quest != null && this.panelContent != null) {
         int most = this.parent.height - 18;
         if (this.height > most && this.height <= this.parent.height - 10) {
            this.setHeight(most);
            this.setY((this.parent.height - most) / 2);
         }
         this.panelContent.setHeight(Math.min(this.panelContent.height, this.height - this.panelContent.posY - 2));
      }
   }

   @Inject(method = "drawBackground", at = @At("HEAD"), cancellable = true)
   private void solo_leveling$window(GuiGraphics graphics, Theme theme, int x, int y, int w, int h, CallbackInfo info) {
      if (this.quest != null && this.titleField != null && this.panelContent != null) {
         QuestSkin.page(graphics, x, y, w, h, this.panelContent.posY, QuestStates.of(ClientQuestFile.getInstance().selfTeamData, this.quest));
         int size = Math.min(16, this.titleField.height + 2);
         this.icon.draw(graphics, x + 5, y + 4, size, size);
         info.cancel();
      }
   }
}
