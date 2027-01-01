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
 * it in one go stops the game for minutes. Then the village is built there, a few milliseconds in every tick.
 */
@EventBusSubscriber(modid = Campaign.MODID)
final class Chapter2Ahead {
   private static final TicketType<Unit> TICKET = TicketType.create("campaign_c2_ahead", (a, b) -> 0);
   static final List<String> WHEN = List.of("ruddock", "scales", "home", "c2_plan", "c2_bar");
   /** So many chunks are asked for at once; only half while the land round a hunter is still coming, for the game itself waits for that now and then. */
   private static final int AT_ONCE = 6;
   private static int atOnce = 3;
   private static List<ChunkPos> left;
   private static final List<ChunkPos> now = new ArrayList<>();
   private static final List<ChunkPos> held = new ArrayList<>();
   private static java.util.Deque<Runnable> jobs;
   private static boolean stands;
   private static int done;
   private static long longest;
   /** So much of a tick it may take: 25 ms. */
   private static final long BUDGET = 25_000_000L;
   private static long began;

   private Chapter2Ahead() {
   }

   /** Every hunter in every land. */
   static List<ServerPlayer> hunters(net.minecraft.server.MinecraftServer server) {
      List<ServerPlayer> all = new ArrayList<>();
      server.getAllLevels().forEach(level -> all.addAll(level.players()));
      return all;
   }

   /** The village stands. */
   static boolean ready(ServerLevel level) {
      return stands || level.getChunkSource().getGenerator() instanceof FlatLevelSource || left == null && Spots.get(level, "c2.gate") != null;
   }

   @SubscribeEvent
   public static void onTick(ServerTickEvent.Post event) {
      ServerLevel level = event.getServer().getLevel(Level.OVERWORLD);
      if (level == null || ready(level)) {
         return;
      }
      boolean wanted = false;
      for (ServerPlayer hunter : hunters(event.getServer())) {
         wanted |= WHEN.contains(Steps.now(hunter));
      }
      if (wanted || left != null) {
         if (event.getServer().getTickCount() % 10 == 0) {
            atOnce = hunters(event.getServer()).stream().allMatch(Chapter2Ahead::settled) ? AT_ONCE : 3;
         }
         work(level, wanted);
      }
   }

   /** All the land in sight of this hunter is there. */
   private static boolean settled(ServerPlayer hunter) {
      ChunkPos at = hunter.chunkPosition();
      int far = hunter.getServer().getPlayerList().getViewDistance();
      for (int x = -far; x <= far; x++) {
         for (int z = -far; z <= far; z++) {
            if (x * x + z * z < far * far && hunter.serverLevel().getChunkSource().getChunkNow(at.x + x, at.z + z) == null) {
               return false;
            }
         }
      }
      return true;
   }

   private static void work(ServerLevel level, boolean more) {
      long until = System.nanoTime() + BUDGET;
      if (left == null) {
         left = chunks(Chapter2Emptyfold.MIDDLE);
         began = System.nanoTime();
      }
      Chapter2Ground ground = Chapter2Ground.of(level);
      // a chunk that has come is read, and held until everything stands
      for (int i = now.size() - 1; i >= 0 && System.nanoTime() < until; i--) {
         ChunkPos chunk = now.get(i);
         if (level.getChunkSource().getChunkNow(chunk.x, chunk.z) != null) {
            Chapter2Watch.what = "reading";
            ground.read(level, chunk);
            held.add(now.remove(i));
         }
      }
      while (more && now.size() < atOnce && !left.isEmpty()) {
         ChunkPos chunk = left.removeFirst();
         level.getChunkSource().addRegionTicket(TICKET, chunk, 0, Unit.INSTANCE);
         now.add(chunk);
      }
      if (!left.isEmpty() || !now.isEmpty()) {
         Chapter2Watch.what = "";
         return;
      }
      if (jobs == null) {
         Campaign.LOG.info("[chapter2] the land of Emptyfold is made, in {} s", (System.nanoTime() - began) / 1000000000L);
         jobs = Chapter2Emptyfold.work(level, Chapter2Emptyfold.MIDDLE);
         done = 0;
      }
      while (!jobs.isEmpty() && System.nanoTime() < until) {
         Chapter2Watch.what = "building, piece " + done++;
         long at = System.nanoTime();
         Runnable piece = jobs.poll();
         try {
            piece.run();
         } catch (RuntimeException e) {
            Campaign.LOG.error("[chapter2] a piece of Emptyfold could not be built", e);
         }
         longest = Math.max(longest, (System.nanoTime() - at) / 1000000L);
      }
      Chapter2Watch.what = "";
      if (jobs.isEmpty()) {
         Campaign.LOG.info("[chapter2] Emptyfold stands: {} pieces, the longest {} ms, {} s since the first chunk", done, longest, (System.nanoTime() - began) / 1000000000L);
         held.forEach(chunk -> level.getChunkSource().removeRegionTicket(TICKET, chunk, 0, Unit.INSTANCE));
         held.clear();
         jobs = null;
         stands = true;
      }
   }

   static List<ChunkPos> chunks(BlockPos mid) {
      List<ChunkPos> all = new ArrayList<>();
      for (int x = mid.getX() + Chapter2Emptyfold.FROM_X - 8 >> 4; x <= mid.getX() + Chapter2Emptyfold.TO_X + 8 >> 4; x++) {
         for (int z = mid.getZ() + Chapter2Emptyfold.FROM_Z - 8 >> 4; z <= mid.getZ() + Chapter2Emptyfold.TO_Z + 8 >> 4; z++) {
            if (Chapter2Emptyfold.touches((x << 4) + 8 - mid.getX(), (z << 4) + 8 - mid.getZ(), 24.0)) {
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
      jobs = null;
      stands = false;
      now.clear();
      held.clear();
   }
}
