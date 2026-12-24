package com.sololeveling.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.sololeveling.client.FarSight;
import net.minecraft.client.server.IntegratedServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** A world of one's own sends as much land as {@link FarSight} asks for; the first setting read there is the view distance. */
@Mixin(IntegratedServer.class)
public class IntegratedServerMixin {
   @ModifyExpressionValue(method = "tickServer", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/OptionInstance;get()Ljava/lang/Object;", ordinal = 0), require = 0)
   private Object solo_leveling$sent(Object chosen) {
      return FarSight.least((Integer)chosen);
   }
}
