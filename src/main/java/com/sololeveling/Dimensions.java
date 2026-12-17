package com.sololeveling;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.EntityTravelToDimensionEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Level gates on the dimensions: the Nether opens at hunter level 30, the End at 60. A hunter below the level is turned back
 * at the moment they try to go through (the travel event is cancelled), and a System line says what they need. A hunter who
 * is in a gated dimension below its level anyway (a level lowered after arriving) is sent to the overworld spawn.
 * Creative players and operators are never gated. Overworld travel is never gated.
 *
 * Hooks: registered on the event bus in {@link SoloLeveling}. Messages use the keys
 * {@code dimension.solo_leveling.nether_locked} and {@code dimension.solo_leveling.end_locked}, with the level as the argument.
 */
public final class Dimensions {
   public static final int NETHER_LEVEL = 30;
   public static final int END_LEVEL = 60;
   /** Ticks between two System lines to the same hunter, so standing in a portal does not flood the chat. */
   private static final long MESSAGE_GAP = 100L;
   /** The backstop runs every this many ticks. */
   private static final int CHECK_EVERY = 20;

   private static final Map<UUID, Long> LAST_MESSAGE = new HashMap<>();

   private Dimensions() {
   }

   /** The hunter level a dimension needs, or 0 when it is open to everyone. */
   public static int required(ResourceKey<Level> dimension) {
      if (dimension == Level.NETHER) {
         return NETHER_LEVEL;
      }
      if (dimension == Level.END) {
         return END_LEVEL;
      }
      return 0;
   }

   /** The rule itself: exempt players (creative, operators) are never gated; otherwise a level below the requirement is gated. */
   public static boolean gated(boolean exempt, int hunterLevel, int required) {
      return !exempt && hunterLevel < required;
   }

   /** Creative players and operators (permission level 2 and up) are never gated. */
   public static boolean exempt(ServerPlayer player) {
      return player.isCreative() || player.hasPermissions(2);
   }

   /** Whether this player may not enter this dimension yet. */
   public static boolean locked(ServerPlayer player, ResourceKey<Level> dimension) {
      return gated(exempt(player), Sys.data(player).level, required(dimension));
   }

   /** Cancels the trip for a hunter below the level, and says why. */
   @SubscribeEvent
   public static void onTravel(EntityTravelToDimensionEvent event) {
      if (event.getEntity() instanceof ServerPlayer player && locked(player, event.getDimension())) {
         event.setCanceled(true);
         tell(player, event.getDimension());
      }
   }

   /** Backstop: a hunter already in a gated dimension below its level goes back to the overworld spawn. */
   @SubscribeEvent
   public static void onTick(PlayerTickEvent.Post event) {
      if (!(event.getEntity() instanceof ServerPlayer player) || player.tickCount % CHECK_EVERY != 0) {
         return;
      }
      ResourceKey<Level> here = player.level().dimension();
      if (required(here) > 0 && locked(player, here)) {
         expel(player, here);
      }
   }

   /** Sends the hunter to the overworld spawn and tells them why. */
   static void expel(ServerPlayer player, ResourceKey<Level> from) {
      ServerLevel overworld = player.server.overworld();
      BlockPos spawn = overworld.getSharedSpawnPos();
      player.changeDimension(new net.minecraft.world.level.portal.DimensionTransition(overworld,
         Vec3.atBottomCenterOf(spawn), Vec3.ZERO, player.getYRot(), player.getXRot(),
         net.minecraft.world.level.portal.DimensionTransition.DO_NOTHING));
      tell(player, from);
   }

   /** The System line: the requirement for this dimension, at most one every {@link #MESSAGE_GAP} ticks. */
   static void tell(ServerPlayer player, ResourceKey<Level> dimension) {
      long now = player.level().getGameTime();
      Long last = LAST_MESSAGE.get(player.getUUID());
      if (last != null && now - last < MESSAGE_GAP) {
         return;
      }
      LAST_MESSAGE.put(player.getUUID(), now);
      String key = dimension == Level.END ? "dimension.solo_leveling.end_locked" : "dimension.solo_leveling.nether_locked";
      player.sendSystemMessage(Component.translatable(key, required(dimension)));
   }
}
