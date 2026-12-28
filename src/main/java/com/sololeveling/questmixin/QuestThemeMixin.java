package com.sololeveling.questmixin;

import com.sololeveling.client.QuestSkin;
import dev.ftb.mods.ftblibrary.ui.Theme;
import dev.ftb.mods.ftblibrary.ui.WidgetType;
import dev.ftb.mods.ftbquests.client.gui.FTBQuestsTheme;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Windows, buttons, menus and scroll bars of every FTB Quests screen. */
@Pseudo
@Mixin(value = FTBQuestsTheme.class, remap = false)
public abstract class QuestThemeMixin {
   @Inject(method = "drawGui", at = @At("HEAD"), cancellable = true)
   private void solo_leveling$window(GuiGraphics graphics, int x, int y, int w, int h, WidgetType type, CallbackInfo info) {
      QuestSkin.window(graphics, x, y, w, h);
      info.cancel();
   }

   @Inject(method = {"drawButton", "drawWidget"}, at = @At("HEAD"), cancellable = true)
   private void solo_leveling$button(GuiGraphics graphics, int x, int y, int w, int h, WidgetType type, CallbackInfo info) {
      QuestSkin.button(graphics, x, y, w, h, type == WidgetType.MOUSE_OVER, type != WidgetType.DISABLED);
      info.cancel();
   }

   @Inject(method = {"drawContainerSlot", "drawPanelBackground", "drawTextBox"}, at = @At("HEAD"), cancellable = true)
   private void solo_leveling$well(GuiGraphics graphics, int x, int y, int w, int h, CallbackInfo info) {
      QuestSkin.slot(graphics, x, y, w, h, false, false, false);
      info.cancel();
   }

   @Inject(method = "drawContextMenuBackground", at = @At("HEAD"), cancellable = true)
   private void solo_leveling$menu(GuiGraphics graphics, int x, int y, int w, int h, CallbackInfo info) {
      QuestSkin.menu(graphics, x, y, w, h);
      info.cancel();
   }

   @Inject(method = "drawScrollBar", at = @At("HEAD"), cancellable = true)
   private void solo_leveling$scroll(GuiGraphics graphics, int x, int y, int w, int h, WidgetType type, boolean vertical, CallbackInfo info) {
      QuestSkin.scrollBar(graphics, x, y, w, h, vertical);
      info.cancel();
   }
}
