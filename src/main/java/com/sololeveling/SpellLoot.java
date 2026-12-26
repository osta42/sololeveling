package com.sololeveling;

import java.lang.reflect.Method;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;

/**
 * Scrolls that teach a staff's spells, in the Citadel, the descent and from raid bosses, the strongest at the end (owner,
 * 2026-12-26). The scrolls are the gear mod's ({@code com.sgexpansion.api.SpellScrolls}); without it, or without Spell
 * Engine, there are none. Spell tiers go from 0 to 4. The odds are a builder's pick, see docs/MAGIC.md.
 */
final class SpellLoot {
   /** The odds of one, and the least and most tier it is. */
   record Odds(float chance, int least, int most) {
   }

   static final Odds REPLAY = new Odds(0.10F, 1, 3);
   static final Odds RAID_BOSS = new Odds(0.50F, 2, 3);

   private static boolean looked;
   private static Method random;

   private SpellLoot() {
   }

   static Odds odds(CitadelSpoils.Tier tier) {
      if (tier == CitadelSpoils.LAST || tier == CitadelSpoils.SURGEON || tier == CitadelSpoils.PATIENT) {
         return new Odds(1.0F, 4, 4);
      } else if (tier == CitadelSpoils.BOSS) {
         return new Odds(0.80F, 3, 4);
      } else if (tier == CitadelSpoils.HOARD) {
         return new Odds(0.60F, 3, 4);
      } else if (tier == CitadelSpoils.RARE) {
         return new Odds(0.35F, 2, 3);
      } else if (tier == CitadelSpoils.ROOM) {
         return new Odds(0.15F, 1, 3);
      } else if (tier == CitadelSpoils.STASH) {
         return new Odds(0.08F, 1, 2);
      } else if (tier == CitadelSpoils.FLOOR_1) {
         return new Odds(0.30F, 2, 3);
      } else if (tier == CitadelSpoils.FLOOR_6) {
         return new Odds(0.40F, 2, 4);
      } else if (tier == CitadelSpoils.FLOOR_11) {
         return new Odds(0.45F, 3, 4);
      } else if (tier == CitadelSpoils.FLOOR_16) {
         return new Odds(0.50F, 4, 4);
      }
      return REPLAY;
   }

   static void add(List<ItemStack> loot, ServerLevel level, Odds odds, RandomSource random) {
      if (random.nextFloat() < odds.chance) {
         ItemStack scroll = scroll(level, odds, random);
         if (!scroll.isEmpty()) {
            loot.add(scroll);
         }
      }
   }

   static ItemStack scroll(ServerLevel level, Odds odds, RandomSource source) {
      if (!looked) {
         looked = true;
         try {
            random = Class.forName("com.sgexpansion.api.SpellScrolls").getMethod("random", ServerLevel.class, int.class, int.class, RandomSource.class);
         } catch (ReflectiveOperationException | LinkageError e) {
            random = null;
         }
      }
      if (random == null) {
         return ItemStack.EMPTY;
      }
      try {
         return (ItemStack)random.invoke(null, level, odds.least, odds.most, source);
      } catch (ReflectiveOperationException | LinkageError e) {
         random = null;
         return ItemStack.EMPTY;
      }
   }
}
