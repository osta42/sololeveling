package com.sololeveling.mixin;

import com.mojang.blaze3d.platform.NativeImage;
import com.sololeveling.client.SystemRecolour;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Container textures take the System's colours as they load (see {@link SystemRecolour}). */
@Mixin(targets = "net.minecraft.client.renderer.texture.SimpleTexture$TextureImage")
public class TextureImageMixin {
   @Shadow
   @Final
   @Nullable
   private NativeImage image;

   @Inject(method = "load", at = @At("RETURN"))
   private static void solo_leveling$recolour(ResourceManager manager, ResourceLocation id, CallbackInfoReturnable<?> cir) {
      if (SystemRecolour.wantsTexture(id) && cir.getReturnValue() != null) {
         // null when the texture failed to load; Minecraft reports that itself
         SystemRecolour.recolour(id, ((TextureImageMixin) (Object) cir.getReturnValue()).image);
      }
   }
}
