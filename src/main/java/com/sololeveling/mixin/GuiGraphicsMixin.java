package com.sololeveling.mixin;

import com.sololeveling.client.SystemRecolour;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Container titles print light on the System's navy panels (see {@link SystemRecolour#labelColour}). */
@Mixin(GuiGraphics.class)
public class GuiGraphicsMixin {
   @ModifyVariable(method = "drawString(Lnet/minecraft/client/gui/Font;Ljava/lang/String;FFIZ)I", at = @At("HEAD"), argsOnly = true, ordinal = 0)
   private int solo_leveling$lightText(int colour) {
      return SystemRecolour.labelColour(colour);
   }

   @ModifyVariable(method = "drawString(Lnet/minecraft/client/gui/Font;Lnet/minecraft/util/FormattedCharSequence;FFIZ)I", at = @At("HEAD"), argsOnly = true, ordinal = 0)
   private int solo_leveling$lightSequence(int colour) {
      return SystemRecolour.labelColour(colour);
   }
}
