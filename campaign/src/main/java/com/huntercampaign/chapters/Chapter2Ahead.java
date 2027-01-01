package com.huntercampaign.chapters;

import com.huntercampaign.Campaign;
import com.huntercampaign.Steps;
import com.huntercampaign.places.Spots;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.TicketType;
import net.minecraft.util.Unit;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.FlatLevelSource;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * The land of Emptyfold is made quietly beforehand, a few chunks at a time, while the hunter is still busy in Threescore: making
 * it in one go stops the game for minutes. Chunks once made are kept on disk; building only reads them back.
 */
@EventBusSubscriber(modid = Campaign.MODID)
final class Chapter2Ahead {
   private static final TicketType<Unit> TICKET = TicketType.create("campaign_c2_ahead", (a, b) -> 0);
   private static final List<String> WHEN = List.of("ruddock", "scales", "home", "c2_plan", "c2_bar");
   private static final int AT_ONCE = 6;
   private static List<ChunkPos> left;
   private static final List<ChunkPos> now = new ArrayList<>();
   private static long began;

   private Chapter2Ahead() {
   }

   /** Every chunk of the place is there, or has been. */
   static boolean ready(ServerLevel level) {
      return level.getChunkSource().getGenerator() instanceof FlatLevelSource || Spots.get(level, "c2.gate") != null || left != null && left.isEmpty() && now.isEmpty();
   }

   @SubscribeEvent
   public static void onTick(ServerTickEvent.Post event) {
      if (event.getServer().getTickCount() % 5 != 0) {
         return;
      }
      ServerLevel level = event.getServer().getLevel(Level.OVERWORLD);
      if (left != null && left.isEmpty() && now.isEmpty() || level == null || ready(level)) {
         return;
      }
      boolean wanted = false;
      for (ServerPlayer hunter : event.getServer().getPlayerList().getPlayers()) {
         wanted |= WHEN.contains(Steps.now(hunter));
      }
      if (wanted || !now.isEmpty()) {
         work(level, wanted);
      }
   }

   private static void work(ServerLevel level, boolean more) {
      if (left == null) {
         left = chunks(Chapter2Emptyfold.MIDDLE);
         began = System.nanoTime();
      }
      now.removeIf(chunk -> {
         if (level.getChunkSource().getChunkNow(chunk.x, chunk.z) == null) {
            return false;
         }
         level.getChunkSource().removeRegionTicket(TICKET, chunk, 0, Unit.INSTANCE);
         return true;
      });
      while (more && now.size() < AT_ONCE && !left.isEmpty()) {
         ChunkPos chunk = left.removeFirst();
         level.getChunkSource().addRegionTicket(TICKET, chunk, 0, Unit.INSTANCE);
         now.add(chunk);
      }
      if (left.isEmpty() && now.isEmpty()) {
         Campaign.LOG.info("[chapter2] the land of Emptyfold is made, in {} s", (System.nanoTime() - began) / 1000000000L);
      }
   }

   static List<ChunkPos> chunks(BlockPos mid) {
      List<ChunkPos> all = new ArrayList<>();
      for (int x = mid.getX() + Chapter2Emptyfold.FROM_X - 8 >> 4; x <= mid.getX() + Chapter2Emptyfold.TO_X + 8 >> 4; x++) {
         for (int z = mid.getZ() + Chapter2Emptyfold.FROM_Z - 8 >> 4; z <= mid.getZ() + Chapter2Emptyfold.TO_Z + 8 >> 4; z++) {
            if (Chapter2Emptyfold.touches((x << 4) + 8 - mid.getX(), (z << 4) + 8 - mid.getZ(), 14.0)) {
               all.add(new ChunkPos(x, z));
            }
         }
      }
      all.sort(Comparator.comparingInt((ChunkPos c) -> c.x).thenComparingInt(c -> c.z));
      return all;
   }

   @SubscribeEvent
   public static void onStopped(ServerStoppedEvent event) {
      left = null;
      now.clear();
   }
}
