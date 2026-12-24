package com.hollowcrown.mixin;

import com.hollowcrown.client.RoomClouds;
import com.hollowcrown.client.WasteAir;
import net.minecraft.client.CloudStatus;
import net.minecraft.client.Options;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * No clouds inside the Citadel's high rooms ({@link RoomClouds}), nor over a full ash storm (Sodium draws them without the storm's fog). The game asks this before it draws any clouds, so it is
 * the same as clouds turned off, whoever draws them (the game or Sodium); the player's own setting is not touched.
 */
@Mixin(Options.class)
public abstract class OptionsMixin {
   @Inject(method = "getCloudsType", at = @At("HEAD"), cancellable = true)
   private void hollowcrown$noCloudsInRooms(CallbackInfoReturnable<CloudStatus> info) {
      if (RoomClouds.hidden() || WasteAir.storm() > 0.75F) {
         info.setReturnValue(CloudStatus.OFF);
      }
   }
}
