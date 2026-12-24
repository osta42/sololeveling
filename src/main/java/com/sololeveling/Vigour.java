package com.sololeveling;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameRules;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * Healing that keeps up with Vitality's health (2.49.0). Food heals a fixed amount, so 200 health would take minutes to
 * come back. A hunter with a rank of Vitality who is fed and out of the fight heals a share of their health each second.
 */
public final class Vigour {
   /** The share healed a second, the food it asks for (the game's own line for healing), and the quiet since the last hit in ticks. */
   static final float SHARE = 0.02F;
   static final int FOOD = 18, CALM_TICKS = 160;

   private Vigour() {
   }

   static float heals(float maxHealth, int vitality, int food, int quiet) {
      return vitality > 0 && food >= FOOD && quiet > CALM_TICKS ? maxHealth * SHARE : 0.0F;
   }

   @SubscribeEvent
   public static void onTick(PlayerTickEvent.Post event) {
      if (!(event.getEntity() instanceof ServerPlayer player) || player.tickCount % 20 != 11 || !player.isAlive() || player.isSpectator() || player.getHealth() >= player.getMaxHealth()
         || !player.level().getGameRules().getBoolean(GameRules.RULE_NATURAL_REGENERATION)) {
         return;
      }
      int quiet = player.hurtTime > 0 ? 0 : player.tickCount - player.getLastHurtByMobTimestamp();
      float heal = heals(player.getMaxHealth(), Sys.data(player).rank(Stat.VITALITY), player.getFoodData().getFoodLevel(), quiet);
      if (heal > 0.0F) {
         player.heal(heal);
      }
   }
}
