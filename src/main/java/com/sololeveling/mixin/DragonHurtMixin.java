package com.sololeveling.mixin;

import com.sololeveling.FriendlyFire;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Saint's Dragons answer a blow (they dodge it, wake, remember the arrow) before the game asks whether it may land. A blow of
 * their own hunter or their hunter's party is refused before that, so they do not dodge from it either.
 */
@Pseudo
@Mixin(targets = {"com.leon.saintsdragons.server.entity.dragons.raevyx.Raevyx", "com.leon.saintsdragons.server.entity.dragons.ignivorus.Ignivorus",
   "com.leon.saintsdragons.server.entity.dragons.atroxiia.Atroxiia", "com.leon.saintsdragons.server.entity.dragons.cindervane.Cindervane",
   "com.leon.saintsdragons.server.entity.dragons.stegonaut.Stegonaut", "com.leon.saintsdragons.server.entity.dragons.varasuchus.Varasuchus",
   "com.leon.saintsdragons.server.entity.dragons.volitans.Volitans", "com.leon.saintsdragons.server.entity.dragons.nulljaw.Nulljaw"}, remap = false)
public abstract class DragonHurtMixin {
   @Inject(method = "hurt", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
   private void solo_leveling$ownHunter(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
      if (FriendlyFire.refuse(source, (Entity)(Object)this)) {
         cir.setReturnValue(false);
      }
   }
}
