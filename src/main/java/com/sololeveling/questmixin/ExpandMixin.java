package com.sololeveling.questmixin;

import com.sololeveling.client.QuestSkin;
import dev.ftb.mods.ftblibrary.ui.Panel;
import dev.ftb.mods.ftblibrary.ui.Theme;
import dev.ftb.mods.ftblibrary.ui.Widget;
import dev.ftb.mods.ftbquests.client.gui.quests.ExpandChaptersButton;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The left edge while the chapter list is put away. */
@Pseudo
@Mixin(value = ExpandChaptersButton.class, remap = false)
public abstract class ExpandMixin extends Widget {
   private ExpandMixin(Panel panel) {
      super(panel);
   }

   @Inject(method = "draw", at = @At("HEAD"), cancellable = true)
   private void solo_leveling$draw(GuiGraphics graphics, Theme theme, int x, int y, int w, int h, CallbackInfo info) {
      if (!QuestSkin.docked()) {
         QuestSkin.leftStrip(graphics, x, y, w, h, this.isMouseOver());
      }
      info.cancel();
   }
}
