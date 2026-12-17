package com.sololeveling;

import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.food.FoodProperties;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;

/**
 * Meals: a proper meal leaves the hunter Well Fed, and a Well Fed hunter earns more System XP from everything. A snack
 * does nothing; a feast does more and lasts longer. This is what the farm and the kitchen are for.
 */
public final class Meals {
   /** Food worth this much hunger is a meal; this much, a feast. */
   public static final int MEAL = 6;
   public static final int FEAST = 10;
   public static final float MEAL_BONUS = 0.10F;
   public static final float FEAST_BONUS = 0.20F;
   /** Ticks of Well Fed per point of hunger the food restores, and the most one meal gives. */
   public static final long TICKS_PER_POINT = 600L;
   public static final long LONGEST = 12000L;

   private Meals() {
   }

   /** 0 = a snack, 1 = a meal, 2 = a feast. */
   public static int tier(int nutrition) {
      return nutrition >= FEAST ? 2 : nutrition >= MEAL ? 1 : 0;
   }

   public static long duration(int nutrition) {
      return Math.min(LONGEST, nutrition * TICKS_PER_POINT);
   }

   public static float bonus(int tier) {
      return tier >= 2 ? FEAST_BONUS : tier == 1 ? MEAL_BONUS : 0.0F;
   }

   /** The tier the hunter is fed at right now. */
   public static int fed(PlayerData data, long now) {
      long left = data.time("fed.until") - now;
      return left > 0L && left <= LONGEST ? data.num("fed.tier") : 0;
   }

   /** XP with the Well Fed bonus on top. */
   public static long boosted(PlayerData data, long now, long amount) {
      return amount + Math.round(amount * (double)bonus(fed(data, now)));
   }

   /** Eats food worth this much hunger. A lesser meal never replaces a better one that is still running. */
   public static boolean eat(ServerPlayer player, int nutrition) {
      int tier = tier(nutrition);
      PlayerData data = Sys.data(player);
      long now = player.level().getGameTime();
      if (tier == 0 || tier < fed(data, now)) {
         return false;
      }
      data.num("fed.tier", tier);
      data.time("fed.until", now + duration(nutrition));
      player.sendOverlayMessage(Component.translatable(tier >= 2 ? "meal.solo_leveling.feast" : "meal.solo_leveling.meal",
         Math.round(bonus(tier) * 100.0F), duration(nutrition) / 1200L));
      player.syncData(SoloLeveling.DATA);
      return true;
   }

   @SubscribeEvent
   public static void onEaten(LivingEntityUseItemEvent.Finish event) {
      if (event.getEntity() instanceof ServerPlayer player) {
         FoodProperties food = event.getItem().get(DataComponents.FOOD);
         if (food != null) {
            eat(player, food.nutrition());
         }
      }
   }
}
