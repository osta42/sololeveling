package com.sololeveling;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * The bell at the centre of the world (docs/STORY.md; owner, 2026-12-24: almost no told story, the place tells it). One
 * faint stroke at midnight out in the lands; now and then inside the Shroud, louder towards the Citadel; louder with
 * every floor of the descent; one stroke for the whole server when a boss of the Citadel falls. When the last floor is
 * cleared it strikes once more for everyone and never again. The sound itself is made on the client (BellSound).
 */
public final class KingsBell {
   /** PLACEHOLDERS. Ticks between strokes inside the Shroud and on a floor, and the wait after coming there. */
   static final int EVERY_LAND = 20 * 150, EVERY_FLOOR = 20 * 75, FIRST = 20 * 15;
   static final double SHROUD = 3000.0;
   static final float FAR = 0.07F;

   /** Where a hunter last was (a floor, or 0 for the land inside the Shroud) and when the next stroke is due. */
   private record Next(int place, long at) {
   }

   private static final Map<UUID, Next> NEXT = new HashMap<>();
   /** The Citadel's fallen bosses when last looked at, or -1 before the first look. */
   private static int fallen = -1;

   private KingsBell() {
   }

   /** How loud the bell is this far from the centre, inside the Shroud; louder once the lift stands open. */
   static float land(double far, boolean open) {
      double in = 1.0 - Math.clamp(far / SHROUD, 0.0, 1.0);
      return (float)(0.10 + 0.35 * in * in + (open ? 0.15 * in : 0.0));
   }

   /** How loud it is on a floor of the descent. He does not ring while a hunter stands at his bed. */
   static float floor(int floor) {
      return floor < 1 || floor >= Floors.FLOORS ? 0.0F : 0.36F + 0.03F * floor;
   }

   static boolean stopped(MinecraftServer server) {
      return Floors.cleared(server) >= Floors.FLOORS;
   }

   @SubscribeEvent
   public static void onServerTick(ServerTickEvent.Post event) {
      MinecraftServer server = event.getServer();
      long now = server.getTickCount();
      if (now % 20 != 0) {
         return;
      }
      if (stopped(server)) {
         // also for a world whose descent was over before this was built
         rest(server);
         return;
      }
      int bits = Milestones.citadel(server);
      if (fallen >= 0 && Integer.bitCount(bits) > Integer.bitCount(fallen)) {
         everyone(server, 0.8F);
      }
      fallen = bits;
      boolean midnight = server.overworld().getDayTime() % 24000L / 20L == 900L;
      for (ServerPlayer player : server.getPlayerList().getPlayers()) {
         int floor = Floors.floor(player);
         double far = Math.hypot(player.getX(), player.getZ());
         if (floor == 0 && (player.level().dimension() != Level.OVERWORLD || far > SHROUD)) {
            NEXT.remove(player.getUUID());
            if (midnight && player.level().dimension() == Level.OVERWORLD) {
               toll(player, FAR);
            }
            continue;
         }
         Next next = NEXT.get(player.getUUID());
         if (next == null || next.place != floor) {
            NEXT.put(player.getUUID(), new Next(floor, now + FIRST));
         } else if (now >= next.at) {
            NEXT.put(player.getUUID(), new Next(floor, now + (floor > 0 ? EVERY_FLOOR : EVERY_LAND)));
            toll(player, floor > 0 ? floor(floor) : land(far, bits == 63));
         }
      }
   }

   /** The descent is over: one stroke for every hunter, wherever they are, and the valley comes back to life. */
   static void last(MinecraftServer server) {
      everyone(server, 1.0F);
      rest(server);
   }

   private static void everyone(MinecraftServer server, float loud) {
      for (ServerPlayer player : server.getPlayerList().getPlayers()) {
         toll(player, loud);
      }
   }

   static void toll(ServerPlayer player, float loud) {
      if (loud > 0.0F) {
         PacketDistributor.sendToPlayer(player, new Net.Toll(loud, Floors.floor(player) > 0));
      }
   }

   private static java.lang.reflect.Method rest;
   private static boolean noValley;

   private static void rest(MinecraftServer server) {
      if (noValley) {
         return;
      }
      try {
         if (rest == null) {
            rest = Class.forName("com.hollowcrown.CitadelState").getMethod("rest", ServerLevel.class);
         }
         rest.invoke(null, server.overworld());
      } catch (ReflectiveOperationException | LinkageError e) {
         noValley = true;
      }
   }

   @SubscribeEvent
   public static void onStopped(ServerStoppedEvent event) {
      NEXT.clear();
      fallen = -1;
   }
}
