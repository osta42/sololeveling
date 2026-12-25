package com.sololeveling;

import java.lang.reflect.Method;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * The magic a hunter's staff and robes bring to the Mage's skills, as a blade's damage goes into the melee ones (owner,
 * 2026-12-24: "make the mage skills count staff power").
 * A wand or staff of the spell mods counts through Spell Power's attributes, whichever school is strongest, with the
 * robes, the enchantments, Intelligence and the job already in them. A Silent Gear Expansion staff has no such
 * attribute: its bolt's damage is read from {@code com.sgexpansion.api.StaffPower} and gets Intelligence and the job
 * here. The stronger of the two counts, never both. Nothing here needs either mod.
 */
final class StaffPower {
   private static boolean looked;
   private static Method read;

   private StaffPower() {
   }

   static float of(Player player) {
      double best = 0.0;
      for (Stat.Bonus bonus : Stat.INTELLIGENCE.bonuses) {
         if (school(bonus)) {
            AttributeInstance power = BuiltInRegistries.ATTRIBUTE.getHolder(ResourceLocation.parse(bonus.attribute())).map(player::getAttribute).orElse(null);
            if (power != null) {
               best = Math.max(best, power.getValue());
            }
         }
      }
      float staff = staff(player);
      if (staff > 0.0F) {
         PlayerData data = Sys.data(player);
         best = Math.max(best, staff * factor(Jobs.of(data), data.rank(Stat.INTELLIGENCE)));
      }
      return (float)best;
   }

   /** The bolt damage of a Silent Gear Expansion staff in either hand; 0 without one. */
   static float staff(Player player) {
      return Math.max(expansion(player.getMainHandItem()), expansion(player.getOffhandItem()));
   }

   /** What Intelligence and the job multiply every spell school by, for a staff that has none. */
   static float factor(Jobs.Job job, int intelligence) {
      double factor = 1.0;
      for (Stat.Bonus bonus : Stat.INTELLIGENCE.bonuses) {
         if (school(bonus)) {
            factor += Stat.INTELLIGENCE.given(bonus, intelligence);
            break;
         }
      }
      for (Stat.Bonus bonus : job.bonuses) {
         if (school(bonus)) {
            factor *= 1.0 + bonus.perRank();
            break;
         }
      }
      return (float)factor;
   }

   private static boolean school(Stat.Bonus bonus) {
      return bonus.attribute().startsWith("spell_power:") && bonus.operation() == AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL;
   }

   private static float expansion(ItemStack stack) {
      if (!looked) {
         looked = true;
         try {
            read = Class.forName("com.sgexpansion.api.StaffPower").getMethod("of", ItemStack.class);
         } catch (ReflectiveOperationException | LinkageError e) {
            read = null;
         }
      }
      if (read == null || stack.isEmpty()) {
         return 0.0F;
      }
      try {
         return (float)read.invoke(null, stack);
      } catch (ReflectiveOperationException e) {
         read = null;
         return 0.0F;
      }
   }
}
