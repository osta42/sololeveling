package com.huntercampaign.chapters;

import com.huntercampaign.Steps;
import com.sololeveling.Explored;
import com.sololeveling.Floors;
import com.sololeveling.Sys;
import java.util.List;
import java.util.Set;
import net.minecraft.server.level.ServerPlayer;

/**
 * What the two other mods know and the story wants to: which boss has fallen, which floor is won. Asked, never told, so it does
 * not matter when or in which order something was done (docs/campaign/ENDING-HOOKS.md).
 */
final class EndingWatch {
   /** The floors of the main road. What lies between them is open as soon as the next of these is. */
   static final List<Integer> ROAD = List.of(1, 5, 10, 12, 15, 18, 19, 20);
   /** In the test there is no Citadel: then this is what has been won. Null: the real thing. */
   static Set<String> pretend;

   private EndingWatch() {
   }

   /** "mist": past the wall. "boss.0" to "boss.5", "vael", "floor.5". */
   static boolean won(ServerPlayer hunter, String what) {
      if (pretend != null) {
         return pretend.contains(what);
      }
      if (what.equals("mist")) {
         return hunter.position().horizontalDistance() < 2950.0;
      }
      if (what.startsWith("boss.")) {
         return (EndingBridge.fallen(hunter.serverLevel().getServer().overworld()) >> Integer.parseInt(what.substring(5)) & 1) != 0;
      }
      if (what.startsWith("floor.")) {
         int floor = Integer.parseInt(what.substring(6));
         return Floors.claimed(Sys.data(hunter), floor) || floor == Floors.FLOORS && Floors.cleared(hunter.server) >= floor;
      }
      if (what.startsWith("seen.")) {
         return Explored.seen(hunter, what.substring(5));
      }
      return Explored.beaten(hunter, what);
   }

   static int level(ServerPlayer hunter) {
      return Sys.data(hunter).level;
   }

   /** The way to this floor of the road is open. Never shuts one, never opens more than is needed. */
   static void open(ServerPlayer hunter, int floor) {
      int before = ROAD.stream().filter(one -> one < floor).reduce(0, Math::max);
      if ((before == 0 || won(hunter, "floor." + before)) && Floors.cleared(hunter.server) < floor - 1) {
         Floors.setCleared(hunter.server, floor - 1);
      }
   }

   /** Whether the road is at one of our steps, or behind them all. */
   static boolean ours(ServerPlayer hunter) {
      String step = Steps.now(hunter);
      return step.startsWith("c6_") || step.startsWith("c7_") || step.startsWith("c8_");
   }
}
