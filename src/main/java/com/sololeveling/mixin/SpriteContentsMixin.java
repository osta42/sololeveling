package com.sololeveling.mixin;

import com.mojang.blaze3d.platform.NativeImage;
import com.sololeveling.client.SystemRecolour;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Container sprites on the GUI atlas (creative tabs, effect boxes) take the System's colours as they load. */
@Mixin(SpriteContents.class)
public class SpriteContentsMixin {
   @Shadow
   @Final
   private ResourceLocation name;
   @Shadow
   @Final
   private NativeImage originalImage;

   @Inject(method = "<init>(Lnet/minecraft/resources/ResourceLocation;Lnet/minecraft/client/resources/metadata/animation/FrameSize;Lcom/mojang/blaze3d/platform/NativeImage;Lnet/minecraft/server/packs/resources/ResourceMetadata;)V", at = @At("TAIL"))
   private void solo_leveling$recolour(CallbackInfo ci) {
      if (SystemRecolour.wantsSprite(this.name)) {
         SystemRecolour.recolour(this.originalImage);
      }
   }
}
