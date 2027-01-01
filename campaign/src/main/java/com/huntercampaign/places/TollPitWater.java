package com.huntercampaign.places;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.chunk.ChunkAccess;

/** The pool at the bottom is black: its water takes the murky colour of a swamp, over a black bed. The land's own biomes stay. */
final class TollPitWater {
   private TollPitWater() {
   }

   private static int dark(Biome biome) {
      int c = biome.getWaterColor();
      return 3 * (c >> 16 & 255) + 6 * (c >> 8 & 255) + (c & 255);
   }

   static void darken(ServerLevel level, TollPitShape s) {
      Holder<Biome> murk = level.registryAccess().registryOrThrow(Registries.BIOME).getHolderOrThrow(Biomes.SWAMP);
      level.registryAccess().registryOrThrow(Registries.BIOME).holders().sorted(java.util.Comparator.comparingInt(b -> dark(b.value()))).limit(12)
         .forEach(b -> com.huntercampaign.Campaign.LOG.info("[pit water] {} {}", b.key().location(), Integer.toHexString(b.value().getWaterColor())));
      Set<ChunkAccess> chunks = new HashSet<>();
      for (int u = -36; u <= 30; u += 4) {
         for (int v = -36; v <= 4; v += 4) {
            chunks.add(level.getChunk(s.ox + u >> 4, s.oz + v >> 4));
         }
      }
      for (ChunkAccess chunk : chunks) {
         // the noise's own sampler is not asked: a cell keeps what it has unless there is water of the pool in it or beside it
         chunk.fillBiomesFromNoise((x, y, z, sampler) -> {
            int u = (x << 2) - s.ox, h = (y << 2) - s.floor, v = (z << 2) - s.oz;
            if (h <= 0 && h >= TollPitKit.DOWN && Math.abs(u) < 34 && v > -34 && v < 2) {
               for (int a = -4; a <= 7; a++) {
                  for (int b = -4; b <= 7; b++) {
                     if (Math.abs(u + a) <= TollPitKit.R && Math.abs(v + b) <= TollPitKit.R && s.wet[u + a + TollPitKit.R][v + b + TollPitKit.R]) {
                        return murk;
                     }
                  }
               }
            }
            return chunk.getNoiseBiome(x, y, z);
         }, level.getChunkSource().randomState().sampler());
         chunk.setUnsaved(true);
      }
      level.getChunkSource().chunkMap.resendBiomesForChunks(List.copyOf(chunks));
   }
}
