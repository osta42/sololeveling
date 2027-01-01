package com.hollowcrown;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.TreeMap;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.SimpleBitStorage;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.chunk.storage.RegionFile;
import net.minecraft.world.level.chunk.storage.RegionStorageInfo;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * Looks for a seed for the single player campaign: scores many seeds in one running server without making their chunks.
 * Started by hollowcrown/tools/seed-finder.sh, which says how. The journey comes in from the west (negative x).
 *
 * <p>First it checks itself: this world's own seed is sampled as any other seed would be and held against the running
 * generator and against chunks that are really made. Then batches of seeds get a first look by biome alone, many at once;
 * the best of each batch get the full look, one at a time (SeedFinderLand says why).
 *
 * <p>Writes into run/seeds, each line as soon as it is known: seeds.tsv (seeds with every place), failed.tsv (seeds that
 * got the full look and lack something), best.txt (the best twenty to read), biomes.txt (how the rules class each biome),
 * check.txt (the self-check), next.txt (where the next run goes on).
 */
public final class SeedFinder {
   /** Seeds given the first look together, and the most of them that go on to the full look. */
   private static final int BATCH = 240, FULL_LOOKS = 24;
   private static final int CHECK_POINTS = 200, CHECK_CHUNKS = 12, CHECK_FULL_CHUNKS = 4, BEST = 20;
   private static volatile boolean finished;
   private boolean started;
   private final List<String> check = new ArrayList<>();

   @GameTest(templateNamespace = HollowCrown.MODID, template = "proof", timeoutTicks = 20000000)
   @PrefixGameTestTemplate(false)
   public static void waitForSeeds(GameTestHelper helper) {
      helper.succeedWhen(() -> {
         if (!finished) {
            throw new GameTestAssertException("the seed finder has not finished");
         }
      });
   }

   @SubscribeEvent
   public void onTick(ServerTickEvent.Post event) {
      if (this.started) {
         return;
      }
      this.started = true;
      try {
         this.run(event.getServer().overworld());
      } catch (Throwable t) {
         HollowCrown.LOG.error("[seed finder] crashed", t);
      }
      finished = true;
   }

   private static void say(String line, Object... args) {
      HollowCrown.LOG.info("[seed finder] " + (args.length == 0 ? line : String.format(Locale.ROOT, line, args)));
   }

   private static long number(String name, long otherwise) {
      String value = System.getProperty("hollowcrown.seeds." + name, "");
      return value.isBlank() ? otherwise : Long.parseLong(value.trim());
   }

   private void run(ServerLevel level) throws Exception {
      int threads = (int) number("threads", Math.max(2, Runtime.getRuntime().availableProcessors() / 2));
      SeedFinderLand.open(level, threads);
      say("%d threads; biomes from %s over %s", threads, SeedFinderLand.source.getClass().getSimpleName(), SeedFinderLand.root.getClass().getSimpleName());
      List<String> classes = SeedFinderBiomes.list(SeedFinderLand.source.possibleBiomes());
      classes.forEach(SeedFinder::say);
      Files.write(Path.of("biomes.txt"), classes);

      boolean sound = this.check(level);
      Files.write(Path.of("check.txt"), this.check);
      String real = System.getProperty("hollowcrown.seeds.real", "");
      if (!real.isBlank()) {
         this.againstSavedWorld(Path.of(real));
         Files.write(Path.of("check.txt"), this.check);
      }
      if (!sound && !Boolean.getBoolean("hollowcrown.seeds.anyway")) {
         say("STOPPED: the sampled land is not this world's land, so scores would mean nothing (check.txt; -Panyway goes on regardless)");
      } else {
         this.search();
      }
      new SeedFinderLand(level.getSeed(), level.getChunkSource().randomState()).bind();
   }

   // ---- the search ----

   private final Map<Long, Map<String, String>> rows = new LinkedHashMap<>();

   private void search() throws Exception {
      this.readRows();
      String named = System.getProperty("hollowcrown.seeds.list", "");
      if (!named.isBlank()) {
         for (String one : named.split(",")) {
            this.full(new SeedFinderLand(Long.parseLong(one.trim())), true);
         }
         return;
      }
      Path nextFile = Path.of("next.txt");
      long next = number("from", Files.exists(nextFile) ? Long.parseLong(Files.readString(nextFile).trim()) : 1);
      long count = number("count", -1), minutes = number("minutes", count < 0 ? 30 : Long.MAX_VALUE / 60_000_000_000L);
      long begun = System.nanoTime(), until = minutes >= Long.MAX_VALUE / 60_000_000_000L ? Long.MAX_VALUE : begun + minutes * 60_000_000_000L;
      say("from seed %d, %s", next, count < 0 ? minutes + " minutes" : count + " seeds");
      long done = 0, looked = 0, good = 0, passedOver = 0;
      Map<String, Integer> dropped = new TreeMap<>();
      while ((count < 0 || done < count) && System.nanoTime() < until) {
         int size = (int) (count < 0 ? BATCH : Math.min(BATCH, count - done));
         long first = next;
         String[] why = new String[size];
         double[] marks = new double[size];
         SeedFinderLand.each(size, i -> {
            double[] mark = new double[1];
            why[i] = SeedFinderPlaces.rough(new SeedFinderLand(first + i), mark);
            marks[i] = mark[0];
         });
         List<Integer> order = new ArrayList<>();
         for (int i = 0; i < size; i++) {
            if (why[i] == null) {
               order.add(i);
            } else {
               dropped.merge(why[i], 1, Integer::sum);
            }
         }
         order.sort(Comparator.comparingDouble(i -> -marks[i]));
         passedOver += Math.max(0, order.size() - FULL_LOOKS);
         boolean whole = true;
         for (int i = 0; i < Math.min(order.size(), FULL_LOOKS); i++) {
            if (System.nanoTime() >= until) {
               whole = false; // the batch is looked at again next time
               break;
            }
            looked++;
            good += this.full(new SeedFinderLand(first + order.get(i)), false) ? 1 : 0;
         }
         if (whole) {
            next += size;
            done += size;
            Files.writeString(nextFile, next + "\n");
         }
         double spent = (System.nanoTime() - begun) / 6e10;
         say("%d seeds in %.1f minutes (%.0f a minute), %d got the full look, %d good, %d passed over; next %d; dropped: %s", done, spent, done / spent, looked, good, passedOver, next, dropped);
      }
      say("done: %d good seeds in seeds.tsv, the best in %s", this.rows.size(), Path.of("best.txt").toAbsolutePath());
   }

   private boolean full(SeedFinderLand land, boolean tell) throws Exception {
      long start = System.nanoTime();
      land.bind();
      SeedFinderPlaces.Result result = SeedFinderPlaces.judge(land);
      double seconds = (System.nanoTime() - start) / 1e9;
      if (result.failed != null) {
         append(Path.of("failed.tsv"), null, land.seed + "\t" + result.failed + "\t" + String.format(Locale.ROOT, "%.1f", result.total));
         if (tell) {
            say("seed %d FAILS: %s (%.1f s)", land.seed, result.failed, seconds);
            result.spots.forEach((name, spot) -> say("   %s %d %d %d %s, %.2f: %s", name, spot.x, spot.y, spot.z, spot.biome, spot.score, spot.told()));
            if (result.road != null) {
               say("   road: %s", result.road.told);
            }
         }
         return false;
      }
      Map<String, String> row = new LinkedHashMap<>();
      row.put("seed", Long.toString(result.seed));
      row.put("total", String.format(Locale.ROOT, "%.2f", result.total));
      result.spots.forEach((name, spot) -> {
         row.put(name, String.format(Locale.ROOT, "%.3f", spot.score));
         row.put(name + " x", Integer.toString(spot.x));
         row.put(name + " y", Integer.toString(spot.y));
         row.put(name + " z", Integer.toString(spot.z));
         row.put(name + " biome", spot.biome);
         row.put(name + " parts", spot.told());
      });
      row.put("Road", String.format(Locale.ROOT, "%.3f", result.road.score));
      row.put("water share", String.format(Locale.ROOT, "%.4f", result.road.waterShare));
      row.put("longest crossing", Integer.toString(result.road.longestWater));
      row.put("worst climb", Integer.toString(result.road.worstClimb));
      row.put("biomes met", Integer.toString(result.road.biomes));
      row.put("Road parts", result.road.told);
      row.put("fingerprint", result.fingerprint);
      append(Path.of("seeds.tsv"), String.join("\t", row.keySet()), String.join("\t", row.values()));
      this.rows.put(result.seed, row);
      this.writeBest();
      say("seed %d: %s of 100 (%.1f s); road %s", result.seed, row.get("total"), seconds, result.road.told);
      return true;
   }

   private static void append(Path file, String header, String line) throws IOException {
      String text = (header != null && !Files.exists(file) ? header + "\n" : "") + line + "\n";
      Files.writeString(file, text, StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
   }

   private void readRows() throws IOException {
      Path file = Path.of("seeds.tsv");
      if (!Files.exists(file)) {
         return;
      }
      List<String> lines = Files.readAllLines(file);
      String[] header = lines.get(0).split("\t", -1);
      for (String line : lines.subList(1, lines.size())) {
         String[] values = line.split("\t", -1);
         if (values.length == header.length) { // a line cut short when a run was stopped is left out
            Map<String, String> row = new LinkedHashMap<>();
            for (int i = 0; i < header.length; i++) {
               row.put(header[i], values[i]);
            }
            this.rows.put(Long.parseLong(values[0]), row);
         }
      }
   }

   private void writeBest() throws IOException {
      List<String> out = new ArrayList<>();
      List<Map<String, String>> best = this.rows.values().stream().sorted(Comparator.comparingDouble(row -> -Double.parseDouble(row.get("total")))).limit(BEST).toList();
      for (int i = 0; i < best.size(); i++) {
         Map<String, String> row = best.get(i);
         out.add((i + 1) + ". SEED " + row.get("seed") + ": " + row.get("total") + " of 100");
         for (String name : List.of("Threescore", "Toll Pit", "Emptyfold", "Madder", "Casting Yard", "Camp")) {
            out.add(String.format(Locale.ROOT, "   %-13s %s at %s %s %s, %s; %s", name, row.get(name), row.get(name + " x"), row.get(name + " y"), row.get(name + " z"), row.get(name + " biome"),
                  row.get(name + " parts")));
         }
         out.add(String.format(Locale.ROOT, "   %-13s %s: %s", "Road", row.get("Road"), row.get("Road parts")));
         out.add("");
      }
      Files.write(Path.of("best.txt"), out);
   }

   // ---- the self-check ----

   private void note(String line, Object... args) {
      String text = args.length == 0 ? line : String.format(Locale.ROOT, line, args);
      this.check.add(text);
      say("check: " + text);
   }

   private static String middle(double[] errors) {
      double[] sorted = Arrays.stream(errors).sorted().toArray();
      int n = sorted.length;
      return n == 0 ? "none" : String.format(Locale.ROOT, "a tenth under %.0f, middle %.0f, a tenth over %.0f, furthest %.0f and %.0f", sorted[n / 10], sorted[n / 2], sorted[n * 9 / 10], sorted[0], sorted[n - 1]);
   }

   /** True if the sampler gives this world's own land. */
   private boolean check(ServerLevel level) throws Exception {
      long seed = level.getSeed();
      this.note("world seed %d, generator y %d to %d", seed, level.getMinBuildHeight(), level.getMaxBuildHeight());
      var packs = level.getServer().getResourceManager();
      for (String file : new String[]{"minecraft:worldgen/noise_settings/overworld.json", "minecraft:worldgen/density_function/overworld/noise_router/depth.json",
            "minecraft:worldgen/multi_noise_biome_source_parameter_list/overworld.json", "minecraft:worldgen/noise/erosion.json", "minecraft:dimension_type/overworld.json"}) {
         this.note("%s: %s", file, packs.getResourceStack(ResourceLocation.parse(file)).stream().map(r -> r.sourcePackId()).toList() + " (the last one counts)");
      }
      Random dice = new Random(7);
      int[][] points = new int[CHECK_POINTS][];
      for (int i = 0; i < points.length; i++) {
         int x = -3400 - dice.nextInt(27000);
         points[i] = new int[]{x, (int) ((dice.nextDouble() * 2 - 1) * SeedFinderPlaces.SIDEWAYS * -x)};
      }
      // the running world, untouched: its own RandomState and its own biome source, before anything is bound
      SeedFinderLand own = new SeedFinderLand(seed, level.getChunkSource().randomState());
      SeedFinderLand.Column[] columns = new SeedFinderLand.Column[points.length];
      String[] biomes = new String[points.length];
      SeedFinderLand.each(points.length, i -> {
         columns[i] = own.column(points[i][0], points[i][1]);
         biomes[i] = SeedFinderBiomes.of(own.biome(points[i][0], columns[i].floor(), points[i][1])).id;
      });
      String fingerprint = own.fingerprint();
      int wrong = this.chunks(level, own, points);

      // the same as any other seed: away to another seed, and back
      SeedFinderLand other = new SeedFinderLand(seed ^ 0x5DEECE66DL);
      int parts = other.bind();
      int differ = 0;
      for (int i = 0; i < points.length; i++) {
         differ += SeedFinderBiomes.of(other.biome(points[i][0], columns[i].floor(), points[i][1])).id.equals(biomes[i]) ? 0 : 1;
      }
      this.note("another seed bound in %d parts: %d of %d biomes differ from this world's (should be most)", parts, differ, points.length);
      SeedFinderLand again = new SeedFinderLand(seed);
      again.bind();
      int[] miss = new int[3];
      double[] errors = new double[points.length];
      SeedFinderLand.each(points.length, i -> {
         SeedFinderLand.Column column = again.column(points[i][0], points[i][1]);
         boolean height = !column.equals(columns[i]), biome = !SeedFinderBiomes.of(again.biome(points[i][0], columns[i].floor(), points[i][1])).id.equals(biomes[i]);
         errors[i] = columns[i].floor() - again.plainHeight(points[i][0], points[i][1]);
         synchronized (miss) {
            miss[0] += height ? 1 : 0;
            miss[1] += biome ? 1 : 0;
         }
      });
      this.note("SAMPLER AGAINST THE RUNNING GENERATOR, %d points: %d heights and %d biomes wrong (must be 0)", points.length, miss[0], miss[1]);
      boolean same = again.fingerprint().equals(fingerprint);
      this.note("fingerprint of this world %s, sampled %s", fingerprint, same ? "the same" : "DIFFERENT");
      SeedFinderLand.bias = Arrays.stream(errors).sorted().toArray()[errors.length / 2];
      this.note("exact ground less quick ground: %s; %.1f is added to the quick ground from here on", middle(errors), SeedFinderLand.bias);
      this.againstEarlierRun(seed, fingerprint);
      return miss[0] == 0 && miss[1] == 0 && same && wrong * 100 <= CHECK_CHUNKS * 16 * 5;
   }

   /** Was this world's seed scored by an earlier run, as one of many? Then that run must have seen this land. */
   private void againstEarlierRun(long seed, String fingerprint) throws IOException {
      this.readRows();
      Map<String, String> row = this.rows.get(seed);
      if (row != null) {
         this.note("SEED %d AS AN EARLIER RUN SAMPLED IT FROM ANOTHER WORLD: %s", seed, fingerprint.equals(row.get("fingerprint")) ? "the same land" : "DIFFERENT LAND, the scores of seeds.tsv are void");
      }
   }

   /** Chunks really made, held against the sampler: as the terrain leaves the generator, and a few finished. Returns the columns and biomes that differ. */
   private int chunks(ServerLevel level, SeedFinderLand own, int[][] points) {
      int heights = 0, biomes = 0, all = 0;
      for (int c = 0; c < CHECK_CHUNKS; c++) {
         ChunkPos pos = new ChunkPos(points[c][0] >> 4, points[c][1] >> 4);
         ChunkAccess chunk = level.getChunk(pos.x, pos.z, ChunkStatus.NOISE, true);
         for (int i = 0; i < 16; i++) {
            int x = pos.getMinBlockX() + i % 4 * 4 + 1, z = pos.getMinBlockZ() + i / 4 * 4 + 2;
            SeedFinderLand.Column column = own.column(x, z);
            all++;
            heights += chunk.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, x, z) + 1 == column.floor() && chunk.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z) + 1 == column.surface() ? 0 : 1;
            biomes += chunk.getNoiseBiome(x >> 2, column.floor() >> 2, z >> 2).equals(own.biome(x, column.floor(), z)) ? 0 : 1;
         }
      }
      this.note("SAMPLER AGAINST %d REAL CHUNKS, %d columns: %d heights and %d biomes wrong (0, or a few where a structure flattens the ground)", CHECK_CHUNKS, all, heights, biomes);
      List<Double> errors = new ArrayList<>();
      int newWater = 0, otherBiomes = 0, columns = 0;
      for (int c = 0; c < CHECK_FULL_CHUNKS; c++) {
         ChunkPos pos = new ChunkPos(points[c][0] >> 4, points[c][1] >> 4);
         ChunkAccess chunk = level.getChunk(pos.x, pos.z, ChunkStatus.FULL, true);
         for (int i = 0; i < 16; i++) {
            int x = pos.getMinBlockX() + i % 4 * 4 + 1, z = pos.getMinBlockZ() + i / 4 * 4 + 2;
            SeedFinderLand.Column column = own.column(x, z);
            int top = chunk.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z) + 1;
            columns++;
            errors.add((double) (top - column.surface()));
            newWater += !column.wet() && !chunk.getFluidState(new BlockPos(x, top - 1, z)).isEmpty() ? 1 : 0;
            otherBiomes += chunk.getNoiseBiome(x >> 2, column.floor() >> 2, z >> 2).equals(own.biome(x, column.floor(), z)) ? 0 : 1;
         }
      }
      this.note("finished chunks less sampled ground, %d columns: %s; water the sampler cannot see (streams, ponds) in %d; other biome in %d", columns,
            middle(errors.stream().mapToDouble(d -> d).toArray()), newWater, otherBiomes);
      return heights + biomes;
   }

   /** A world saved by the whole pack (level.dat and some region files copied to this folder): does its land match the sampler with only the terrain jars loaded? */
   private void againstSavedWorld(Path folder) throws Exception {
      CompoundTag data = NbtIo.readCompressed(folder.resolve("level.dat"), NbtAccounter.unlimitedHeap()).getCompound("Data");
      long seed = data.getCompound("WorldGenSettings").getLong("seed");
      SeedFinderLand land = new SeedFinderLand(seed);
      land.bind();
      List<Double> errors = new ArrayList<>();
      int biomes = 0, columns = 0, chunks = 0;
      Map<String, Integer> pairs = new HashMap<>();
      List<Path> files;
      try (Stream<Path> list = Files.list(folder)) {
         files = list.filter(f -> f.getFileName().toString().endsWith(".mca")).sorted().toList();
      }
      for (Path file : files) {
         String[] name = file.getFileName().toString().split("\\.");
         int rx = Integer.parseInt(name[1]), rz = Integer.parseInt(name[2]);
         try (RegionFile region = new RegionFile(new RegionStorageInfo("seeds", Level.OVERWORLD, "chunk"), file, folder, false)) {
            for (int c = 0; c < 1024; c += 37) {
               ChunkPos pos = new ChunkPos((rx << 5) + c % 32, (rz << 5) + c / 32);
               if (!region.hasChunk(pos) || Region.kind(pos) != Region.OUTSIDE) {
                  continue;
               }
               CompoundTag chunk;
               try (var in = region.getChunkDataInputStream(pos)) {
                  chunk = in == null ? null : NbtIo.read(in);
               }
               if (chunk == null || !chunk.getString("Status").equals("minecraft:full")) {
                  continue;
               }
               long[] packed = chunk.getCompound("Heightmaps").getLongArray("MOTION_BLOCKING_NO_LEAVES");
               int bits = 1;
               while (bits < 12 && Math.ceilDiv(256, 64 / bits) < packed.length) {
                  bits++;
               }
               if (packed.length == 0 || Math.ceilDiv(256, 64 / bits) != packed.length) {
                  continue;
               }
               SimpleBitStorage map = new SimpleBitStorage(bits, 256, packed);
               chunks++;
               for (int i = 0; i < 4; i++) {
                  int lx = 2 + i % 2 * 8, lz = 2 + i / 2 * 8, x = pos.getMinBlockX() + lx, z = pos.getMinBlockZ() + lz;
                  SeedFinderLand.Column column = land.column(x, z);
                  columns++;
                  errors.add((double) (map.get(lx + lz * 16) + chunk.getInt("yPos") * 16 - column.surface()));
                  String saved = savedBiome(chunk, lx >> 2, column.floor() >> 2, lz >> 2), sampled = SeedFinderBiomes.of(land.biome(x, column.floor(), z)).id;
                  if (!sampled.equals(saved)) {
                     biomes++;
                     pairs.merge(sampled + " is " + saved, 1, Integer::sum);
                  }
               }
            }
         }
      }
      this.note("A WORLD SAVED BY THE WHOLE PACK, seed %d, %d chunks, %d columns: %d biomes differ %s; saved ground (with trees and buildings) less sampled: %s", seed, chunks, columns, biomes, pairs,
            middle(errors.stream().mapToDouble(d -> d).toArray()));
   }

   private static String savedBiome(CompoundTag chunk, int qx, int qy, int qz) {
      for (Tag tag : chunk.getList("sections", Tag.TAG_COMPOUND)) {
         CompoundTag section = (CompoundTag) tag;
         if (section.getByte("Y") == SectionPos.blockToSectionCoord(qy << 2)) {
            var palette = section.getCompound("biomes").getList("palette", Tag.TAG_STRING);
            if (palette.size() <= 1) {
               return palette.getString(0);
            }
            int bits = 32 - Integer.numberOfLeadingZeros(palette.size() - 1);
            return palette.getString(new SimpleBitStorage(bits, 64, section.getCompound("biomes").getLongArray("data")).get(((qy & 3) << 2 | qz) << 2 | qx));
         }
      }
      return "nothing";
   }
}
