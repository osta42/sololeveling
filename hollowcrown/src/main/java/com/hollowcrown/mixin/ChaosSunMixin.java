package com.hollowcrown.mixin;

import com.hollowcrown.WasteDaylight;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Born in Chaos has a sunlight rule of its own: it sets its skeletons alight, and takes the nightmare stalker and the
 * restless spirit out of the world, wherever they see the sky by day. For the Greywaste's and the valley's creatures the sky is hidden from that question. Nothing
 * happens where the mod is missing or has changed.
 */
@Pseudo
@Mixin(targets = {"net.mcreator.borninchaosv.procedures.DecrepitSkeletonPriObnovlieniiTaktaSushchnostiProcedure", "net.mcreator.borninchaosv.procedures.NightmareStalkerGonProcedure",
      "net.mcreator.borninchaosv.procedures.SpiritGonProcedure"}, remap = false)
abstract class ChaosSunMixin {
   @Redirect(method = "execute", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/LevelAccessor;canSeeSkyFromBelowWater(Lnet/minecraft/core/BlockPos;)Z"), require = 0)
   private static boolean hollowcrown$noSun(LevelAccessor sky, BlockPos at, LevelAccessor world, double x, double y, double z, Entity entity) {
      return !WasteDaylight.proof(entity) && !com.hollowcrown.Vale.proof(entity) && sky.canSeeSkyFromBelowWater(at);
   }
}
