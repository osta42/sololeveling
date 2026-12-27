package com.sololeveling.mixin;

import com.sololeveling.GateGuests;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** A boss of another mod changes no block of a sealed gate while it has its turn ({@link GateGuests}). */
@Mixin(Level.class)
public class LevelBlocksMixin {
   @Inject(method = "setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;II)Z", at = @At("HEAD"), cancellable = true)
   private void sololeveling$guests(BlockPos pos, BlockState state, int flags, int depth, CallbackInfoReturnable<Boolean> info) {
      if (GateGuests.holds((Level)(Object)this)) {
         info.setReturnValue(false);
      }
   }
}
