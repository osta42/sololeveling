package com.hollowcrown;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * The proof run (gradle :hollowcrown:runProofServer -Pseed=N): generates whole chunks at fixed sites in a normal
 * world and writes, for each site, a checksum of every block and biome, the highest block and the time taken.
 * Two runs with different seeds must give the same checksums inside the region and different ones outside it.
 */
public final class Proof {
   private static volatile boolean finished;
   private boolean started;

   /** The test server will not start without a test and stops when its tests end: this one ends when the proof has. */
   @GameTest(templateNamespace = HollowCrown.MODID, template = "proof", timeoutTicks = 72000)
   @PrefixGameTestTemplate(false)
   public static void waitForProof(GameTestHelper helper) {
      helper.succeedWhen(() -> {
         if (!finished) {
            throw new GameTestAssertException("the proof has not finished");
         }
      });
   }

   private record Site(String name, int x, int z, boolean ours) {
   }

   private static final int SIDE = 8; // each site is 8 by 8 chunks
   private static final List<Site> SITES = List.of(
         new Site("far-warmup", -12000, 12000, false),
         new Site("far", 12000, 12000, false),
         new Site("far-2", 12000, -12000, false),
         new Site("blend-band", 3060, 0, false),
         new Site("greywaste", 2300, 300, true),
         new Site("frost", 0, -1150, true),
         new Site("ember", 1150, 0, true),
         new Site("verdant", 0, 1150, true),
         new Site("royal-pass", -1150, 0, true),
         new Site("valley", 500, 200, true),
         new Site("palace", 150, 150, true));

   @SubscribeEvent
   public void onTick(ServerTickEvent.Post event) {
      if (this.started) {
         return;
      }
      this.started = true;
      List<String> out = new ArrayList<>();
      try {
         this.run(event.getServer().overworld(), out);
      } catch (Throwable t) {
         HollowCrown.LOG.error("[hollowcrown proof] crashed", t);
         out.add("CRASHED " + t);
      }
      try {
         boolean tall = event.getServer().overworld().getMaxBuildHeight() > 320;
         Path file = Path.of("proof-" + Long.getLong("hollowcrown.seed", 1L) + (tall ? "-tall" : "-vanilla") + ".txt");
         Files.write(file, out);
         HollowCrown.LOG.info("[hollowcrown proof] written to {}", file.toAbsolutePath());
      } catch (Exception e) {
         HollowCrown.LOG.error("[hollowcrown proof] could not write the result", e);
      }
      finished = true;
   }

   private void run(ServerLevel level, List<String> out) {
      var generator = level.getChunkSource().getGenerator();
      line(out, "seed " + level.getSeed());
      line(out, "generator " + generator.getClass().getSimpleName() + (generator instanceof NoiseBasedChunkGenerator ? "" : " (NOT a normal world: the proof is void)"));
      line(out, "build limit y " + level.getMinBuildHeight() + " to " + level.getMaxBuildHeight());
      if (generator instanceof NoiseBasedChunkGenerator noise) {
         var settings = noise.generatorSettings().value().noiseSettings();
         line(out, "terrain generator y " + settings.minY() + " to " + (settings.minY() + settings.height()));
      }
      line(out, "site chunks checksum highest-block ms-per-chunk");
      for (Site site : SITES) {
         int cx = site.x >> 4, cz = site.z >> 4;
         long hash = 1125899906842597L;
         int highest = Integer.MIN_VALUE;
         long start = System.nanoTime();
         List<ChunkAccess> chunks = new ArrayList<>();
         for (int i = 0; i < SIDE; i++) {
            for (int j = 0; j < SIDE; j++) {
               chunks.add(level.getChunk(cx + i, cz + j));
            }
         }
         double ms = (System.nanoTime() - start) / 1e6 / chunks.size();
         for (ChunkAccess chunk : chunks) {
            LevelChunkSection[] sections = chunk.getSections();
            for (int s = 0; s < sections.length; s++) {
               LevelChunkSection section = sections[s];
               for (int q = 0; q < 64; q++) {
                  hash = hash * 31 + section.getNoiseBiome(q & 3, q >> 2 & 3, q >> 4).unwrapKey().map(key -> key.location().toString().hashCode()).orElse(0);
               }
               if (section.hasOnlyAir()) {
                  hash = hash * 31 + 7;
                  continue;
               }
               int baseY = chunk.getMinBuildHeight() + s * 16;
               for (int y = 0; y < 16; y++) {
                  for (int z = 0; z < 16; z++) {
                     for (int x = 0; x < 16; x++) {
                        BlockState state = section.getBlockState(x, y, z);
                        hash = hash * 31 + Block.getId(state);
                        if (!state.isAir() && baseY + y > highest) {
                           highest = baseY + y;
                        }
                     }
                  }
               }
            }
         }
         line(out, String.format("%s%s %d %016x %d %.1f", site.name, site.ours ? "*" : "", chunks.size(), hash, highest, ms));
      }
      line(out, "sites marked * are inside the region and must match between seeds");
   }

   private static void line(List<String> out, String text) {
      out.add(text);
      HollowCrown.LOG.info("[hollowcrown proof] {}", text);
   }
}
