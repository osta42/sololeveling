package com.hollowcrown;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.ForkJoinWorkerThread;
import java.util.function.IntConsumer;
import java.util.stream.IntStream;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.biome.MultiNoiseBiomeSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.PositionalRandomFactory;
import net.minecraft.world.level.levelgen.RandomState;

/**
 * The land of any seed, read from the running world's own generator without making a chunk (SeedFinder).
 *
 * <p>RandomState alone is not enough with this pack's mods. Lithostitched, through which Regions Unexplored puts its biomes
 * in, bakes the world's seed into the biome source when the server starts, and keeps it in two places shared by the whole
 * game: its "fast noise" settings (also behind Tectonic's jungle pillars) and a static field. {@link #bind} gives all of
 * them another seed. So only one seed can be read in full at a time; its points are shared out over the threads instead.
 * Until a seed is bound, only {@link #roughKind} is right for it: climate without depth, and no Regions Unexplored.
 */
final class SeedFinderLand {
   static final String INJECTOR = "dev.worldgen.lithostitched.impl.worldgen.biomeinjector.internal.InjectorBiomeSource";
   private static final String WRAPPER = "dev.worldgen.lithostitched.api.worldgen.util.DensityFunctionWrapper";
   private static final String HOOKS = "dev.worldgen.lithostitched.impl.LithostitchedInternalHooks";
   /** Vanilla and Tectonic both let depth fall by 1 in 128 blocks; 320 is above every clamp Tectonic puts on it. */
   private static final int DEPTH_Y = 320, DEPTH_BLOCKS = 128;
   /** Ground lower than this (one above its top block) has the sea or a river over it. */
   static final double WATER_BELOW = 62.5, RIVER_BELOW = 66;

   static ServerLevel level;
   static NoiseBasedChunkGenerator generator;
   static BiomeSource source;
   static MultiNoiseBiomeSource root;
   static ForkJoinPool pool;
   /** Exact ground less quick ground, the middle value found by the self-check. */
   static double bias;

   final long seed;
   final RandomState random;
   private final Climate.Sampler sampler;

   SeedFinderLand(long seed) {
      this(seed, RandomState.create(generator.generatorSettings().value(), level.registryAccess().lookupOrThrow(Registries.NOISE), seed));
   }

   SeedFinderLand(long seed, RandomState random) {
      this.seed = seed;
      this.random = random;
      this.sampler = random.sampler();
   }

   static void open(ServerLevel overworld, int threads) throws ReflectiveOperationException {
      level = overworld;
      if (!(overworld.getChunkSource().getGenerator() instanceof NoiseBasedChunkGenerator noise)) {
         throw new IllegalStateException("not a normal world");
      }
      generator = noise;
      source = noise.getBiomeSource();
      BiomeSource inner = source;
      while (inner.getClass().getName().equals(INJECTOR)) {
         inner = (BiomeSource) inner.getClass().getMethod("directDelegate").invoke(inner);
      }
      if (!(inner instanceof MultiNoiseBiomeSource multi)) {
         throw new IllegalStateException("the overworld's biomes come from " + inner.getClass().getName() + ", which the seed finder does not know");
      }
      root = multi;
      ClassLoader loader = SeedFinderLand.class.getClassLoader();
      pool = new ForkJoinPool(threads, p -> {
         ForkJoinWorkerThread thread = ForkJoinPool.defaultForkJoinWorkerThreadFactory.newThread(p);
         thread.setContextClassLoader(loader);
         thread.setPriority(Thread.MIN_PRIORITY); // somebody may be playing on this PC
         return thread;
      }, null, false);
   }

   /** Runs the task for 0 to n-1 on the finder's threads and waits; safe to call from one of them. */
   static void each(int n, IntConsumer task) {
      if (ForkJoinWorkerThread.currentThread() instanceof ForkJoinWorkerThread worker && worker.getPool() == pool) {
         IntStream.range(0, n).parallel().forEach(task);
      } else {
         pool.submit(() -> IntStream.range(0, n).parallel().forEach(task)).join();
      }
   }

   /** Gives every seed-keeping part of the biome source and terrain this seed. Returns how many parts took it. */
   int bind() throws ReflectiveOperationException {
      int parts = 0;
      if (!net.neoforged.fml.ModList.get().isLoaded("lithostitched")) {
         return parts;
      }
      for (var entry : level.registryAccess().registries().toList()) {
         if (entry.key().location().getPath().endsWith("fast_noise_config")) {
            for (Object config : entry.value()) {
               method(config.getClass(), "bind", long.class).invoke(config, this.seed);
               parts++;
            }
         }
      }
      Field worldSeed = Class.forName(HOOKS).getField("WORLD_SEED");
      worldSeed.setLong(null, this.seed);
      parts++;
      Field randomField = RandomState.class.getDeclaredField("random");
      randomField.setAccessible(true);
      boolean legacy = generator.generatorSettings().value().useLegacyRandomSource();
      BiomeSource at = source;
      while (at.getClass().getName().equals(INJECTOR)) {
         // what its noises name is looked up again in this seed's RandomState, as Lithostitched does at server start
         DensityFunction.Visitor wrapper = (DensityFunction.Visitor) Class.forName(WRAPPER).getConstructor(long.class, boolean.class, RandomState.class, PositionalRandomFactory.class)
               .newInstance(this.seed, legacy, this.random, randomField.get(this.random));
         Field byType = at.getClass().getDeclaredField("injectorsByType");
         byType.setAccessible(true);
         for (Object list : ((Map<?, ?>) byType.get(at)).values()) {
            for (Object injector : (List<?>) list) {
               Method map = method(injector.getClass(), "mapAll", wrapper.getClass());
               map.invoke(injector, wrapper);
               parts++;
            }
         }
         Field manager = at.getClass().getDeclaredField("regionManager");
         manager.setAccessible(true);
         Object regions = manager.get(at);
         Field function = regions.getClass().getDeclaredField("regionFunction");
         function.setAccessible(true);
         Optional<?> mapped = ((Optional<?>) function.get(regions)).map(f -> ((DensityFunction) f).mapAll(wrapper));
         function.set(regions, mapped);
         parts += mapped.isPresent() ? 1 : 0;
         at = (BiomeSource) at.getClass().getMethod("directDelegate").invoke(at);
      }
      return parts;
   }

   private static Method method(Class<?> type, String name, Class<?> argument) throws NoSuchMethodException {
      Method found = type.getMethod(name, argument);
      found.setAccessible(true);
      return found;
   }

   /** One above the top block of the ground, within a few blocks: the land's wide shape, without its small noise. */
   double height(int x, int z) {
      return this.plainHeight(x, z) + bias;
   }

   double plainHeight(int x, int z) {
      return DEPTH_Y + DEPTH_BLOCKS * this.sampler.depth().compute(new DensityFunction.SinglePointContext(x, DEPTH_Y, z));
   }

   Holder<Biome> biome(int x, double y, int z) {
      return source.getNoiseBiome(x >> 2, (int) Math.floor(y) >> 2, z >> 2, this.sampler);
   }

   SeedFinderBiomes.Kind kind(int x, int z) {
      return SeedFinderBiomes.of(this.biome(x, this.height(x, z), z));
   }

   boolean water(int x, int z) {
      double h = this.height(x, z);
      return h < WATER_BELOW || h < RIVER_BELOW && SeedFinderBiomes.of(this.biome(x, h, z)).river;
   }

   /** The biome before Lithostitched's changes, at the surface. Right for any seed at any time, on any thread. */
   SeedFinderBiomes.Kind roughKind(int x, int z) {
      var at = new DensityFunction.SinglePointContext(x & ~3, 64, z & ~3);
      var point = Climate.target((float) this.sampler.temperature().compute(at), (float) this.sampler.humidity().compute(at), (float) this.sampler.continentalness().compute(at),
            (float) this.sampler.erosion().compute(at), 0F, (float) this.sampler.weirdness().compute(at));
      return SeedFinderBiomes.of(root.getNoiseBiome(point));
   }

   /** The ground and the water over it, one above their top blocks, as the generator's getBaseHeight gives them (OCEAN_FLOOR_WG, WORLD_SURFACE_WG). */
   record Column(int floor, int surface) {
      boolean wet() {
         return this.surface > this.floor;
      }
   }

   Column column(int x, int z) {
      NoiseColumn column = generator.getBaseColumn(x, z, level, this.random);
      var settings = generator.generatorSettings().value().noiseSettings().clampToHeightAccessor(level);
      int surface = level.getMinBuildHeight();
      for (int y = settings.minY() + settings.height() - 1; y >= settings.minY(); y--) {
         BlockState state = column.getBlock(y);
         if (surface == level.getMinBuildHeight() && Heightmap.Types.WORLD_SURFACE_WG.isOpaque().test(state)) {
            surface = y + 1;
         }
         if (Heightmap.Types.OCEAN_FLOOR_WG.isOpaque().test(state)) {
            return new Column(y + 1, surface);
         }
      }
      return new Column(level.getMinBuildHeight(), surface);
   }

   /** A short sum of the land at 64 fixed points, to hold a sampled seed against a real world of that seed. */
   String fingerprint() {
      long hash = 1125899906842597L;
      List<String> parts = new ArrayList<>();
      for (int i = 0; i < 64; i++) {
         int x = -3400 - i * 425, z = (i * 2749 % 9000 - 4500) * (i + 8) / 72;
         double h = this.plainHeight(x, z);
         parts.add(SeedFinderBiomes.of(this.biome(x, h, z)).id + " " + Math.round(h * 4));
      }
      for (String part : parts) {
         for (int i = 0; i < part.length(); i++) {
            hash = hash * 31 + part.charAt(i);
         }
      }
      return Long.toHexString(hash);
   }
}
