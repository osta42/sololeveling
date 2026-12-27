package com.sololeveling;

import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerWakeUpEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** The ash's two kind places, remembered for each hunter: a bath in the Steam Terraces, a sleep in the Caravanserai. For the quest book. */
@EventBusSubscriber(modid = SoloLeveling.MODID)
public final class AshRest {
   static final String KEY = "ash.rest";
   static final int BATH = 1, BED = 2;

   private AshRest() {
   }

   static boolean both(ServerPlayer player) {
      return Sys.data(player).num(KEY) == (BATH | BED);
   }

   private static void had(ServerPlayer player, int what) {
      PlayerData data = Sys.data(player);
      if ((data.num(KEY) & what) == 0) {
         data.num(KEY, data.num(KEY) | what);
         Milestones.check(player);
      }
   }

   @SubscribeEvent
   public static void onTick(PlayerTickEvent.Post event) {
      if (event.getEntity() instanceof ServerPlayer player && player.tickCount % 20 == 3 && player.isInWater() && !player.isSpectator()
         && (Sys.data(player).num(KEY) & BATH) == 0 && Explored.bathes(player)) {
         had(player, BATH);
      }
   }

   /** Whoever lay long enough to sleep, whether or not the others let the night pass. */
   @SubscribeEvent
   public static void onWake(PlayerWakeUpEvent event) {
      if (event.getEntity() instanceof ServerPlayer player) {
         woke(player, player.isSleepingLongEnough());
      }
   }

   static void woke(ServerPlayer player, boolean slept) {
      if (slept && Explored.at(player, "caravanserai")) {
         had(player, BED);
      }
   }
}
