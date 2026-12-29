package com.sololeveling.combatmixin;

import com.sololeveling.DualGrip;
import net.bettercombat.api.AttackHand;
import net.bettercombat.api.WeaponAttributes;
import net.bettercombat.logic.PlayerAttackHelper;
import net.bettercombat.logic.Pose;
import net.bettercombat.logic.WeaponRegistry;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Better Combat's own questions about the two hands, answered for a pair with a two-hander in it (DualGrip). */
@Mixin(value = PlayerAttackHelper.class, remap = false)
public abstract class PairHelperMixin {
   @Inject(method = "isDualWielding(Lnet/bettercombat/api/WeaponAttributes;Lnet/bettercombat/api/WeaponAttributes;)Z", at = @At("HEAD"), cancellable = true)
   private static void solo_leveling$pair(WeaponAttributes main, WeaponAttributes off, CallbackInfoReturnable<Boolean> cir) {
      if (DualGrip.pair(main, off)) {
         cir.setReturnValue(true);
      }
   }

   @Inject(method = "isTwoHandedWielding", at = @At("HEAD"), cancellable = true)
   private static void solo_leveling$oneHandEach(Player player, CallbackInfoReturnable<Boolean> cir) {
      if (DualGrip.pair(player.getMainHandItem(), player.getOffhandItem())) {
         cir.setReturnValue(false);
      }
   }

   @Inject(method = "getCurrentAttack", at = @At("RETURN"), cancellable = true)
   private static void solo_leveling$oneArm(Player player, int combo, CallbackInfoReturnable<AttackHand> cir) {
      AttackHand hand = cir.getReturnValue();
      if (hand != null && hand.attributes().isTwoHanded() && DualGrip.pair(player.getMainHandItem(), player.getOffhandItem())) {
         cir.setReturnValue(DualGrip.oneArm(hand));
      }
   }

   /** The stance of a two-hander needs both hands on it: in a pair that hand hangs as it does with a sword. */
   @Inject(method = "poseForPlayer", at = @At("RETURN"), cancellable = true)
   private static void solo_leveling$stance(Player player, CallbackInfoReturnable<Pose> cir) {
      WeaponAttributes main = WeaponRegistry.getAttributes(player.getMainHandItem());
      WeaponAttributes off = WeaponRegistry.getAttributes(player.getOffhandItem());
      if (DualGrip.pair(main, off)) {
         Pose pose = cir.getReturnValue();
         cir.setReturnValue(new Pose(main.isTwoHanded() ? "" : pose.base(), off.isTwoHanded() ? "" : pose.offHand()));
      }
   }
}
