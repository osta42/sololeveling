package com.huntercampaign;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.timers.TimerQueue;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * Measured on 2027-01-01: the pack's Better Snowy Biomes changes biomes up to 256 blocks round every hunter, every 90 seconds, by
 * 512 scheduled functions of "fillbiome"; wherever land there is only just being made the server stands still until it is (48 s
 * and 19 s in one go on a new world). While somebody is still in the story, its rounds are left out; its
 * own clock runs on, so they come back by themselves at most 90 seconds after.
 */
@EventBusSubscriber(modid = Campaign.MODID)
final class Calm {
   private static final String FILL = "better_snowy_biomes:fill_";

   private Calm() {
   }

   @SubscribeEvent
   public static void onTick(ServerTickEvent.Pre event) {
      MinecraftServer server = event.getServer();
      if (server.getPlayerList().getPlayers().stream().allMatch(hunter -> Steps.now(hunter).equals("end"))) {
         return;
      }
      TimerQueue<MinecraftServer> queue = server.getWorldData().overworldData().getScheduledEvents();
      List<String> fills = new ArrayList<>();
      for (String id : queue.getEventsIds()) {
         if (id.startsWith(FILL)) {
            fills.add(id);
         }
      }
      if (!fills.isEmpty()) {
         fills.forEach(queue::remove);
         Campaign.LOG.debug("{} pieces of the snow's round left out", fills.size());
      }
   }
}
