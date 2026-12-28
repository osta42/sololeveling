package com.sololeveling.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.sololeveling.FriendlyFire;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** A sword's sweep pushes whoever stands by before it hurts them: it leaves out the hunter's party as it leaves out a team. See {@link FriendlyFire}. */
@Mixin(Player.class)
public abstract class SweepMixin {
   @WrapOperation(method = "attack", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;isAlliedTo(Lnet/minecraft/world/entity/Entity;)Z"))
   private boolean sololeveling$party(Player self, Entity bystander, Operation<Boolean> allied) {
      return allied.call(self, bystander) || FriendlyFire.friendly(self, bystander);
   }
}
