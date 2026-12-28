package com.sololeveling.mixin;

import com.sololeveling.FriendlyFire;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** What enchantments do after a hit (Fire Aspect, Channeling): the sword's sweep asks for it even if the blow was refused. See {@link FriendlyFire}. */
@Mixin(EnchantmentHelper.class)
public abstract class PostAttackMixin {
   @Inject(method = "doPostAttackEffectsWithItemSource", at = @At("HEAD"), cancellable = true)
   private static void sololeveling$party(ServerLevel level, Entity target, DamageSource source, ItemStack weapon, CallbackInfo info) {
      if (FriendlyFire.friendly(source, target)) {
         info.cancel();
      }
   }
}
