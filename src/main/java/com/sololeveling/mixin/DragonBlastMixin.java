package com.sololeveling.mixin;

import com.sololeveling.Dragons;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** A fire breath's burst names no attacker: here Dragons is told whose it is. */
@Pseudo
@Mixin(targets = "com.leon.saintsdragons.server.entity.dragons.util.DragonDestructionManager", remap = false)
public abstract class DragonBlastMixin {
   @Inject(method = "damageEntities", at = @At("HEAD"), remap = false, require = 0)
   private static void sololeveling$from(ServerLevel level, @Coerce LivingEntity dragon, Vec3 at, double radius, float damage, int fireSeconds, CallbackInfo info) {
      Dragons.striking(dragon);
   }

   @Inject(method = "damageEntities", at = @At("RETURN"), remap = false, require = 0)
   private static void sololeveling$over(ServerLevel level, @Coerce LivingEntity dragon, Vec3 at, double radius, float damage, int fireSeconds, CallbackInfo info) {
      Dragons.struck(dragon);
   }
}
