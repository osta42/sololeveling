package com.huntercampaign.chapters;

import com.huntercampaign.Campaign;
import com.huntercampaign.places.Spots;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/** What a hunter has put a hand to: somebody of the yard, or a thing at a named spot that a scene waits for. */
@EventBusSubscriber(modid = Campaign.MODID)
final class Chapter4Use {
   private static final Map<UUID, String> USED = new HashMap<>();
   /** Spots whose things answer now, for each hunter; and when a hand was last on one. */
   private static final Map<UUID, Map<String, Double>> WAITS = new HashMap<>();
   private static final Map<UUID, Integer> HOLDS = new HashMap<>();

   private Chapter4Use() {
   }

   static void used(ServerPlayer hunter, String what) {
      USED.put(hunter.getUUID(), what);
      HOLDS.put(hunter.getUUID(), hunter.server.getTickCount());
   }

   /** Whether this was used since somebody asked; asking takes it. */
   static boolean take(ServerPlayer hunter, String what) {
      return USED.remove(hunter.getUUID(), what);
   }

   static String peek(ServerPlayer hunter) {
      return USED.getOrDefault(hunter.getUUID(), "");
   }

   static void forget(ServerPlayer hunter) {
      USED.remove(hunter.getUUID());
      WAITS.remove(hunter.getUUID());
   }

   /** From now on a click within so many blocks of this spot is a use of it. */
   static void waits(ServerPlayer hunter, String spot, double near) {
      WAITS.computeIfAbsent(hunter.getUUID(), id -> new HashMap<>()).put(spot, near);
   }

   static void done(ServerPlayer hunter, String spot) {
      Map<String, Double> all = WAITS.get(hunter.getUUID());
      if (all != null) {
         all.remove(spot);
      }
   }

   /** Keeps a hand on it: a held use button comes again every few ticks. */
   static boolean holding(ServerPlayer hunter) {
      return hunter.server.getTickCount() - HOLDS.getOrDefault(hunter.getUUID(), -100) < 8;
   }

   @SubscribeEvent
   public static void onBlock(PlayerInteractEvent.RightClickBlock event) {
      if (event.getEntity() instanceof ServerPlayer hunter && event.getHand() == InteractionHand.MAIN_HAND && at(hunter, event.getPos())) {
         event.setCanceled(true);
         event.setCancellationResult(InteractionResult.SUCCESS);
      }
   }

   static boolean at(ServerPlayer hunter, BlockPos pos) {
      Map<String, Double> all = WAITS.get(hunter.getUUID());
      if (all == null || !(hunter.level() instanceof ServerLevel level)) {
         return false;
      }
      for (Map.Entry<String, Double> one : all.entrySet()) {
         Spots.Spot spot = Spots.get(level, one.getKey());
         if (spot != null && spot.at().distanceTo(Vec3.atCenterOf(pos)) < one.getValue()) {
            used(hunter, one.getKey());
            hunter.swing(InteractionHand.MAIN_HAND, true);
            return true;
         }
      }
      return false;
   }

   @SubscribeEvent
   public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
      if (event.getEntity() instanceof ServerPlayer hunter) {
         forget(hunter);
         HOLDS.remove(hunter.getUUID());
      }
   }
}
