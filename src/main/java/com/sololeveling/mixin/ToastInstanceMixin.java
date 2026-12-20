package com.sololeveling.mixin;

import com.sololeveling.client.SystemToasts;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.toasts.Toast;
import net.minecraft.client.gui.components.toasts.ToastComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Every pop-up that still shows is drawn in a System frame (owner, 2026-12-20): see {@link SystemToasts#render}. */
@Mixin(targets = "net.minecraft.client.gui.components.toasts.ToastComponent$ToastInstance")
public abstract class ToastInstanceMixin {
   @Redirect(method = "render", at = @At(value = "INVOKE",
      target = "Lnet/minecraft/client/gui/components/toasts/Toast;render(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/client/gui/components/toasts/ToastComponent;J)Lnet/minecraft/client/gui/components/toasts/Toast$Visibility;"))
   private Toast.Visibility solo_leveling$framed(Toast toast, GuiGraphics g, ToastComponent component, long time) {
      return SystemToasts.render(toast, g, component, time);
   }
}
