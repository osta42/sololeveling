package com.huntercampaign.chapters;

import com.huntercampaign.Campaign;
import com.huntercampaign.Steps;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.timers.TimerQueue;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * Measured on 2027-01-01: the pack's Better Snowy Biomes changes biomes up to 256 blocks round every hunter, every 90 seconds, by
 * 512 scheduled functions of "fillbiome"; wherever land there is only just being made the server stands still until it is (48 s
 * and 19 s in one go on a new world). While somebody is in this chapter, or its land is being made, its rounds are left out; its
 * own clock runs on, so they come back by themselves at most 90 seconds after.
 */
@EventBusSubscriber(modid = Campaign.MODID)
final class Chapter2Calm {
   private static final String FILL = "better_snowy_biomes:fill_";

   private Chapter2Calm() {
   }

   @SubscribeEvent
   public static void onTick(ServerTickEvent.Pre event) {
      MinecraftServer server = event.getServer();
      boolean making = server.getLevel(Level.OVERWORLD) != null && !Chapter2Ahead.ready(server.getLevel(Level.OVERWORLD));
      if (Chapter2Ahead.hunters(server).stream().map(Steps::now).noneMatch(step -> Chapter2Scenes.STEPS.contains(step) || making && Chapter2Ahead.WHEN.contains(step))) {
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
         Campaign.LOG.debug("[chapter2] {} pieces of the snow's round left out", fills.size());
      }
   }
}
