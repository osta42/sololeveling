package com.huntercampaign.places;

import com.huntercampaign.Campaign;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.TicketType;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.FlatLevelSource;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * Makes the finished map (docs/campaign/MAP.md): bash campaign/tools/make-map.sh. Asks for the land of every place with tickets, a
 * number of chunks at a time, builds what stands there, looks whether its spots are good, saves, and stops. What is done is
 * written to progress.txt beside the world, so a stopped run goes on where it was. Does nothing without -Dhuntercampaign.map.
 */
@EventBusSubscriber(modid = Campaign.MODID)
@GameTestHolder("hunter_map")
public final class MapMaker {
   private static final boolean ON = Boolean.getBoolean("huntercampaign.map");
   private static final long MINUTES = Long.getLong("huntercampaign.map.minutes", 10L);
   private static final Path PROGRESS = Path.of("progress.txt");
   private static final TicketType<Unit> LAND = TicketType.create("campaign_map_land", (a, b) -> 0), SITE = TicketType.create("campaign_map_site", (a, b) -> 0);
   private static final int AT_ONCE = 96;
   /** So many chunks round every place are made too: what a hunter sees from its edge. */
   private static final int ROUND = 12;

   /** A piece of land and what is built on it, in this order. The box is what the building may touch, in blocks; null: along the spots of the ending. */
   private record Site(String name, List<String> places, int[] box, String... spots) {
   }

   private static final List<Site> SITES = List.of(
      new Site("threescore", List.of("town", "road", "pit"), around(-30141, -3165, -224, -432, 208, 208), "town.", "road.", "pit."),
      new Site("emptyfold", List.of("emptyfold"), around(-25085, 1314, -88, -368, 118, 68), "c2.", "emptyfold."),
      new Site("madder", List.of("madder"), around(-19275, -1500, -116, -88, 92, 88), "madder."),
      new Site("yard", List.of("yard"), around(-13310, 850, -190, -94, 94, 94), "yard."),
      new Site("camp", List.of("camp"), around(-3108, -52, -160, -70, 100, 70), "c5."),
      new Site("ending", List.of("ending"), null));

   private static final Set<String> DONE = new HashSet<>();
   private static final Set<ChunkPos> FLYING = new HashSet<>();
   private static ArrayDeque<ChunkPos> queue;
   private static List<ChunkPos> site = List.of();
   private static int at = -1, phase, waited, all;
   private static long began, phaseBegan, tickBegan, longest, said;
   private static boolean started, stopping, whole;
   private static volatile boolean finished;

   private MapMaker() {
   }

   private static int[] around(int x, int z, int x0, int z0, int x1, int z1) {
      return new int[] {x + x0, z + z0, x + x1, z + z1};
   }

   @GameTest(templateNamespace = "solo_leveling", template = "selftest", timeoutTicks = 20000000)
   @PrefixGameTestTemplate(false)
   public static void map(GameTestHelper helper) {
      helper.succeedWhen(() -> {
         if (ON && !finished) {
            throw new GameTestAssertException("the map is not finished");
         }
      });
   }

   private static void log(String what, Object... with) {
      Campaign.LOG.info("[map] " + what, with);
   }

   private static void done(String line) {
      DONE.add(line.split(" ", 2)[0]);
      try {
         Files.writeString(PROGRESS, line + "\n", StandardOpenOption.CREATE, StandardOpenOption.APPEND);
      } catch (IOException e) {
         throw new IllegalStateException(e);
      }
   }

   @SubscribeEvent
   public static void before(ServerTickEvent.Pre event) {
      tickBegan = System.nanoTime();
   }

   @SubscribeEvent
   public static void onTick(ServerTickEvent.Post event) {
      if (!ON || finished) {
         return;
      }
      longest = Math.max(longest, System.nanoTime() - tickBegan);
      MinecraftServer server = event.getServer();
      ServerLevel level = server.overworld();
      if (!started) {
         if (server.getTickCount() < 20) {
            return;
         }
         started = true;
         began = System.nanoTime();
         if (level.getChunkSource().getGenerator() instanceof FlatLevelSource || level.getSeed() != 3220L || level.getHeight() != 800) {
            log("FAILED this is not the land of seed 3220, 800 high (seed {}, height {})", level.getSeed(), level.getHeight());
            finished = true;
            return;
         }
         villages(level);
         try {
            if (Files.exists(PROGRESS)) {
               Files.readAllLines(PROGRESS).forEach(line -> DONE.add(line.split(" ", 2)[0]));
            }
         } catch (IOException e) {
            throw new IllegalStateException(e);
         }
      }
      stopping |= System.nanoTime() - began > MINUTES * 60_000_000_000L;
      try {
         work(server, level);
      } catch (RuntimeException e) {
         Campaign.LOG.error("[map] broke at {} phase {}", at < 0 ? "the start" : SITES.get(at).name, phase, e);
         log("FAILED it broke");
         finished = true;
      }
   }

   /** The land's own villages are left out of this map: one of ninety-six pieces would stand in the middle of Threescore. */
   private static void villages(ServerLevel level) {
      try {
         var state = level.getChunkSource().getGeneratorState();
         var field = state.getClass().getDeclaredField("possibleStructureSets");
         field.setAccessible(true);
         List<net.minecraft.core.Holder<net.minecraft.world.level.levelgen.structure.StructureSet>> sets = new ArrayList<>(state.possibleStructureSets());
         sets.removeIf(set -> {
            boolean out = set.unwrapKey().map(key -> key.location().getPath().contains("village")).orElse(false);
            if (out) {
               log("left out of the land: {}", set.unwrapKey().get().location());
            }
            return out;
         });
         field.set(state, List.copyOf(sets));
      } catch (ReflectiveOperationException e) {
         throw new IllegalStateException(e);
      }
   }

   private static void work(MinecraftServer server, ServerLevel level) {
      switch (phase) {
         case 0 -> { // the next piece
            if (stopping) {
               log("PAUSED after {} minutes; run it again to go on", MINUTES);
               end(server, level);
               return;
            }
            if (++at >= SITES.size()) {
               whole = true;
               log("every place stands");
               spots(level);
               end(server, level);
               return;
            }
            Site s = SITES.get(at);
            if (DONE.contains("built:" + s.name)) {
               return;
            }
            if (s.box == null) {
               Places.ALL.get("ending").build(level); // only names, from Hollow Crown's plan
            }
            List<ChunkPos> land = land(level, s);
            queue = new ArrayDeque<>(DONE.contains("land:" + s.name) ? List.of() : land);
            all = queue.size();
            log("{}: {} chunks of land", s.name, all);
            phase = 1;
            begin();
         }
         case 1 -> land(level);
         case 2 -> { // all of the site itself in the game at once, and its people's storage as well
            for (ChunkPos c : site) {
               if (level.getChunkSource().getChunkNow(c.x, c.z) == null || !level.areEntitiesLoaded(c.toLong())) {
                  return;
               }
            }
            Site s = SITES.get(at);
            StringBuilder took = new StringBuilder();
            for (String place : s.places) {
               long now = System.nanoTime();
               Places.ALL.get(place).build(level);
               took.append(String.format(Locale.ROOT, " %s %.1f s", place, (System.nanoTime() - now) / 1e9));
            }
            log("{}: built in{}", s.name, took);
            done("note:build " + s.name + took);
            waited = 0;
            phase = 3;
         }
         default -> { // the water runs, the sand falls; then it is looked at and put away
            if (++waited < 200) {
               return;
            }
            Site s = SITES.get(at);
            look(level, s);
            for (ChunkPos c : site) {
               level.getChunkSource().removeRegionTicket(SITE, c, 2, Unit.INSTANCE);
            }
            server.saveEverything(true, true, true);
            done("built:" + s.name);
            phase = 0;
         }
      }
   }

   private static void begin() {
      phaseBegan = System.nanoTime();
      longest = 0;
      waited = 0;
   }

   private static void land(ServerLevel level) {
      Site s = SITES.get(at);
      FLYING.removeIf(c -> {
         if (level.getChunkSource().getChunkNow(c.x, c.z) == null) {
            return false;
         }
         level.getChunkSource().removeRegionTicket(LAND, c, 0, Unit.INSTANCE);
         return true;
      });
      while (!stopping && FLYING.size() < AT_ONCE && !queue.isEmpty()) {
         ChunkPos c = queue.poll();
         level.getChunkSource().addRegionTicket(LAND, c, 0, Unit.INSTANCE);
         FLYING.add(c);
      }
      if (System.nanoTime() - said > 30_000_000_000L) { // an empty test game ticks far faster than twenty a second
         said = System.nanoTime();
         log("{}: {} of {} chunks, {} s, longest tick {} ms", s.name, all - queue.size() - FLYING.size(), all, (System.nanoTime() - phaseBegan) / 1000000000L, longest / 1000000L);
      }
      if (!FLYING.isEmpty()) {
         return;
      }
      if (!queue.isEmpty()) { // the time is up in the middle of it: what is made is made
         done(String.format(Locale.ROOT, "note:land %s %d chunks in %.0f s, longest tick %d ms, not the last", s.name, all - queue.size(), (System.nanoTime() - phaseBegan) / 1e9, longest / 1000000L));
         phase = 0;
         return;
      }
      if (all > 0) {
         log("{}: the land is there, {} chunks in {} s, longest tick {} ms", s.name, all, (System.nanoTime() - phaseBegan) / 1000000000L, longest / 1000000L);
         level.getServer().saveEverything(true, true, true);
         done(String.format(Locale.ROOT, "land:%s %d chunks in %.0f s, longest tick %d ms", s.name, all, (System.nanoTime() - phaseBegan) / 1e9, longest / 1000000L));
      }
      if (s.box == null) {
         done("built:" + s.name);
         phase = 0;
         return;
      }
      site = chunks(s.box, 1);
      for (ChunkPos c : site) {
         level.getChunkSource().addRegionTicket(SITE, c, 2, Unit.INSTANCE);
      }
      phase = 2;
   }

   private static List<ChunkPos> chunks(int[] box, int more) {
      List<ChunkPos> found = new ArrayList<>();
      for (int x = (box[0] >> 4) - more; x <= (box[2] >> 4) + more; x++) {
         for (int z = (box[1] >> 4) - more; z <= (box[3] >> 4) + more; z++) {
            found.add(new ChunkPos(x, z));
         }
      }
      return found;
   }

   /** In squares of eight, so that neighbours are made together. */
   private static List<ChunkPos> land(ServerLevel level, Site s) {
      List<ChunkPos> found = new ArrayList<>();
      if (s.box != null) {
         found.addAll(chunks(s.box, ROUND));
      } else { // along the way from the wall to the castle, as the story goes it
         Set<ChunkPos> way = new LinkedHashSet<>();
         List<Vec3> by = new ArrayList<>();
         for (String name : List.of("ash.wall", "ash.edge", "ash.inn", "ash.street", "ash.shoal", "ash.foot", "vale.mouth", "vale.gate", "keep.front", "keep.hall")) {
            if (Spots.get(level, name) != null) {
               by.add(Spots.get(level, name).at());
            }
         }
         for (int i = 1; i < by.size(); i++) {
            int steps = (int)Math.ceil(by.get(i).distanceTo(by.get(i - 1)) / 16.0);
            for (int n = 0; n <= steps; n++) {
               ChunkPos mid = new ChunkPos(BlockPos.containing(by.get(i - 1).lerp(by.get(i), n / (double)Math.max(1, steps))));
               for (int x = -ROUND - 2; x <= ROUND + 2; x++) {
                  for (int z = -ROUND - 2; z <= ROUND + 2; z++) {
                     if (x * x + z * z <= (ROUND + 2) * (ROUND + 2)) {
                        way.add(new ChunkPos(mid.x + x, mid.z + z));
                     }
                  }
               }
            }
         }
         found.addAll(way);
      }
      found.sort(Comparator.comparingInt((ChunkPos c) -> c.x >> 3).thenComparingInt(c -> c.z >> 3).thenComparingInt(c -> c.x).thenComparingInt(c -> c.z));
      return found;
   }

   // ---------------------------------------------------------------- is it good

   private static void look(ServerLevel level, Site s) {
      int many = 0, bad = 0;
      for (String begin : s.spots) {
         for (Map.Entry<String, Spots.Spot> e : Spots.under(level, begin).entrySet()) {
            many++;
            String fault = fault(level, e.getValue().at());
            int[] b = s.box;
            Vec3 p = e.getValue().at();
            if (p.x < b[0] || p.x > b[2] || p.z < b[1] || p.z > b[3]) {
               fault += " outside the land of its place";
            }
            if (!fault.isEmpty()) {
               bad++;
               log("{}: spot {} at {}:{}", s.name, e.getKey(), BlockPos.containing(p).toShortString(), fault);
            }
         }
      }
      AABB all = new AABB(s.box[0], level.getMinBuildHeight(), s.box[1], s.box[2], level.getMaxBuildHeight(), s.box[3]);
      level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, all).forEach(Entity::discard); // what fell off while it was built
      Map<String, Integer> who = new TreeMap<>();
      level.getEntitiesOfClass(Entity.class, all).forEach(one -> who.merge(one.getType().toShortString(), 1, Integer::sum));
      log("{}: {} spots, {} with a fault; who is there: {}", s.name, many, bad, who);
      done("note:spots " + s.name + " " + many + ", " + bad + " with a fault");
   }

   /** Empty: a hunter can stand here, dry. */
   public static String fault(ServerLevel level, Vec3 at) {
      String wrong = "";
      AABB body = new AABB(at.x - 0.3, at.y + 0.01, at.z - 0.3, at.x + 0.3, at.y + 1.8, at.z + 0.3);
      if (!level.noCollision(body)) {
         wrong += " not free (" + level.getBlockState(BlockPos.containing(at)).getBlock().getName().getString() + ", " + level.getBlockState(BlockPos.containing(at).above()).getBlock().getName().getString() + ")";
      }
      if (level.containsAnyLiquid(body)) {
         wrong += " wet";
      }
      if (level.noCollision(body.move(0.0, -1.1, 0.0))) {
         wrong += " in the air";
      }
      return wrong;
   }

   /** All of them in a file, to hold the names the scenes use against. */
   private static void spots(ServerLevel level) {
      StringBuilder text = new StringBuilder();
      Spots.under(level, "").forEach((name, spot) -> text.append(String.format(Locale.ROOT, "%s %.1f %.2f %.1f %.0f%n", name, spot.at().x, spot.at().y, spot.at().z, spot.yaw())));
      try {
         Files.writeString(Path.of("spots.txt"), text);
      } catch (IOException e) {
         throw new IllegalStateException(e);
      }
   }

   // ---------------------------------------------------------------- the end of a run

   private static void end(MinecraftServer server, ServerLevel level) {
      log("longest tick of this run while land was made: see progress.txt; it took {} s", (System.nanoTime() - began) / 1000000000L);
      finished = true;
   }

   /** The test game's own marks go: its far off field, its rules, its forced chunks. What stays is a world as anybody makes it, with the story's land in it. */
   @SubscribeEvent
   public static void onStopped(ServerStoppedEvent event) {
      if (!ON || !started) {
         return;
      }
      Path world = event.getServer().getWorldPath(LevelResource.ROOT).toAbsolutePath().normalize();
      try {
         Set<String> ours = new HashSet<>();
         ServerLevel level = event.getServer().overworld();
         for (Site s : SITES) {
            for (ChunkPos c : land(level, s)) {
               for (int x = -2; x <= 2; x++) { // the half made ones round it
                  for (int z = -2; z <= 2; z++) {
                     ours.add("r." + (c.x + x * 8 >> 5) + "." + (c.z + z * 8 >> 5) + ".mca");
                  }
               }
            }
         }
         int gone = 0;
         for (String folder : List.of("region", "entities", "poi")) {
            if (!Files.isDirectory(world.resolve(folder))) {
               continue;
            }
            try (Stream<Path> files = Files.list(world.resolve(folder))) {
               for (Path file : files.toList()) {
                  String[] r = file.getFileName().toString().split("\\.");
                  boolean middle = r.length > 2 && Math.abs(Integer.parseInt(r[1])) < 9 && Math.abs(Integer.parseInt(r[2])) < 9; // the castle stands there, in whatever run it was made
                  if (!middle && !ours.contains(file.getFileName().toString())) {
                     Files.delete(file);
                     gone++;
                  }
               }
            }
         }
         Files.deleteIfExists(world.resolve("data/chunks.dat")); // only the test's forced chunks
         log("{} files of the test game's own field taken out", gone);
         if (whole) {
            level(world.resolve("level.dat"), Spots.get(level, "road.cart"));
            Files.deleteIfExists(world.resolve("level.dat_old"));
            log("DONE the map lies in {}", world);
         }
      } catch (IOException | RuntimeException e) {
         Campaign.LOG.error("[map] could not clean up", e);
         log("FAILED the clean up");
      }
   }

   /** A survival world at its first morning; a new hunter wakes where the cart stands. */
   private static void level(Path file, Spots.Spot cart) throws IOException {
      CompoundTag tag = NbtIo.readCompressed(file, NbtAccounter.unlimitedHeap()), data = tag.getCompound("Data");
      data.putString("LevelName", "Hunter Campaign");
      data.putInt("GameType", 0);
      data.putBoolean("allowCommands", false);
      data.putBoolean("initialized", true);
      data.putLong("DayTime", 0L);
      data.putLong("Time", 0L);
      data.putBoolean("raining", false);
      data.putBoolean("thundering", false);
      data.putInt("rainTime", 0);
      data.putInt("thunderTime", 0);
      data.putInt("clearWeatherTime", 0);
      data.putByte("Difficulty", (byte)2);
      data.putBoolean("DifficultyLocked", false);
      data.put("GameRules", new GameRules().createTag());
      data.putInt("SpawnX", (int)Math.floor(cart.at().x));
      data.putInt("SpawnY", (int)Math.floor(cart.at().y));
      data.putInt("SpawnZ", (int)Math.floor(cart.at().z));
      data.putFloat("SpawnAngle", cart.yaw());
      data.remove("Player");
      // a test server turns the game's experiments on; a world with them warns whoever opens it, and its villagers trade differently
      List<String> experiments = List.of("bundle", "trade_rebalance");
      net.minecraft.nbt.ListTag features = new net.minecraft.nbt.ListTag(), on = new net.minecraft.nbt.ListTag(), off = new net.minecraft.nbt.ListTag();
      features.add(net.minecraft.nbt.StringTag.valueOf("minecraft:vanilla"));
      data.put("enabled_features", features);
      CompoundTag packs = data.getCompound("DataPacks");
      packs.getList("Enabled", net.minecraft.nbt.Tag.TAG_STRING).stream().filter(one -> !experiments.contains(one.getAsString())).forEach(on::add);
      experiments.forEach(one -> off.add(net.minecraft.nbt.StringTag.valueOf(one)));
      packs.put("Enabled", on);
      packs.put("Disabled", off);
      data.put("DataPacks", packs);
      log("packs of the world: {}", on);
      tag.put("Data", data);
      NbtIo.writeCompressed(tag, file);
   }
}
