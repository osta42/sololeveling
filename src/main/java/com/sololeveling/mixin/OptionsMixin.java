package com.sololeveling.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.sololeveling.client.FarSight;
import com.sololeveling.client.PackKeys;
import net.minecraft.client.Options;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Two floors of the descent are seen from farther off than the setting says (see {@link FarSight}), and the pack's default keys ({@link PackKeys}). */
@Mixin(Options.class)
public class OptionsMixin {
   /** What the game draws. */
   @ModifyExpressionValue(method = "getEffectiveRenderDistance", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/OptionInstance;get()Ljava/lang/Object;"), require = 0)
   private Object solo_leveling$drawn(Object chosen) {
      return FarSight.least((Integer)chosen);
   }

   /** What the game asks of the server; the first setting read there is the view distance. */
   @ModifyExpressionValue(method = "buildPlayerInformation", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/OptionInstance;get()Ljava/lang/Object;", ordinal = 0), require = 0)
   private Object solo_leveling$asked(Object chosen) {
      return FarSight.least((Integer)chosen);
   }

   /** "limited" is the second reading, once every mod has named its keys. */
   @Inject(method = "load(Z)V", at = @At("HEAD"), remap = false)
   private void solo_leveling$packKeys(boolean limited, CallbackInfo info) {
      if (limited) {
         PackKeys.beforeLoad((Options)(Object)this);
      }
   }

   @Inject(method = "load(Z)V", at = @At("RETURN"), remap = false)
   private void solo_leveling$moveKeys(boolean limited, CallbackInfo info) {
      if (limited) {
         PackKeys.afterLoad((Options)(Object)this);
      }
   }
}
