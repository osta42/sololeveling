package com.sololeveling.questmixin;

import com.sololeveling.client.QuestSkin;
import dev.ftb.mods.ftblibrary.icon.Icon;
import dev.ftb.mods.ftblibrary.ui.Button;
import dev.ftb.mods.ftblibrary.ui.Panel;
import dev.ftb.mods.ftblibrary.ui.Theme;
import dev.ftb.mods.ftbquests.client.gui.quests.TabButton;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The buttons down the right side. */
@Pseudo
@Mixin(value = TabButton.class, remap = false)
public abstract class TabMixin extends Button {
   private TabMixin(Panel panel, Component t, Icon i) {
      super(panel, t, i);
   }

   @Inject(method = "draw", at = @At("HEAD"), cancellable = true)
   private void solo_leveling$draw(GuiGraphics graphics, Theme theme, int x, int y, int w, int h, CallbackInfo info) {
      QuestSkin.tab(graphics, x, y, w, h, this.isMouseOver());
      if (this.title.getContents() instanceof TranslatableContents t && t.getKey().equals("ftblibrary.gui.key_reference")) {
         QuestSkin.glyph(graphics, "keys", x + (w - 12) / 2, y + (h - 12) / 2, 12, 0xFFC8F4FF);
      } else {
         this.icon.draw(graphics, x + (w - 12) / 2, y + (h - 12) / 2, 12, 12);
      }
      info.cancel();
   }
}
