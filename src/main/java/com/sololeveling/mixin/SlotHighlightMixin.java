package com.sololeveling.mixin;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** The square over a hovered slot glows System cyan instead of white (vanilla's white only; a mod's own colour stays). */
@Mixin(AbstractContainerScreen.class)
public class SlotHighlightMixin {
   @ModifyVariable(method = "renderSlotHighlight(Lnet/minecraft/client/gui/GuiGraphics;IIII)V", at = @At("HEAD"), argsOnly = true, ordinal = 3)
   private static int solo_leveling$cyan(int colour) {
      return colour == 0x80FFFFFF ? 0x704FD8FF : colour;
   }
}
