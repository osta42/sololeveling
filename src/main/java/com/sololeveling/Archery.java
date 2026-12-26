package com.sololeveling;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.CrossbowItem;
import net.neoforged.fml.ModList;

/**
 * What an enchantment such as Power adds to a hunter's arrow (owner, 2026-12-26: "i need to be doing around 1-2k per hit",
 * "with skyforged bow with power ten and 100 of the stat").
 *
 * <p>Ranged Weapon API works out a full draw anew from the arrow's own damage, and Power is not in that, so it was lost. On
 * any other shot Power was multiplied by the arrow's speed, which that mod raises with Perception (about 17 times at 100)
 * while taking the same off the arrow's own damage only. Here Power counts on every shot, at the speed the bow alone gives.
 */
public final class Archery {
   private static final ResourceLocation VELOCITY = ResourceLocation.parse("ranged_weapon:velocity");
   private static final boolean RANGED = ModList.get() != null && ModList.get().isLoaded("ranged_weapon_api");

   private Archery() {
   }

   /** The arrow's blow with the enchantments counted once. {@code enchanted} is its base damage with them. */
   public static float blow(AbstractArrow arrow, float amount, double enchanted) {
      if (!RANGED || !(arrow.getOwner() instanceof ServerPlayer hunter) || arrow.getWeaponItem() == null) {
         return amount;
      }
      double pace = BuiltInRegistries.ATTRIBUTE.getHolder(VELOCITY).map(hunter::getAttribute)
         .map(speed -> 1.0 + speed.getValue() / (arrow.getWeaponItem().getItem() instanceof CrossbowItem ? 3.15 : 3.0)).orElse(1.0);
      return blow(amount, arrow.getBaseDamage(), enchanted, arrow.getDeltaMovement().length(), Math.max(1.0, pace), arrow.isCritArrow());
   }

   /** The sum itself; {@code pace} is how many times faster than its bow alone the arrow flies. */
   static float blow(float amount, double base, double enchanted, double speed, double pace, boolean full) {
      double extra = enchanted - base;
      if (extra <= 0.0 || base <= 0.0 || speed <= 0.0) {
         return amount;
      }
      double counted = extra * speed / pace;
      // a full draw's own blow holds none of it, and its luck (1.1 to 1.6 times) goes for this too
      return (float)(full ? amount + counted * amount / (base * speed) : Math.max(1.0, amount - extra * speed + counted));
   }

   /** Whether this is a hunter's full draw (or a crossbow's bolt). */
   static boolean fullDraw(net.minecraft.world.entity.Entity direct) {
      return direct instanceof AbstractArrow arrow && arrow.isCritArrow();
   }
}
