package com.hollowcrown;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.atomic.*;
import java.util.stream.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.*;

/**
 * Every block of the region as the mod writes it, camps, wayside pieces and the Citadel included, without starting the
 * game: one number for each column. Compares two versions of the code on the locked columns and looks for water on the
 * valley's own. Started by hollowcrown/tools/block-check.sh: save <file> | compare <file>
 */
public final class BlockCheck {
   /** Chunks each way that are built whole; beyond it only the chunks round camps. */
   static final int NEAR = 72;

   public static void main(String[] a) throws Exception {
      PrintStream out = System.out;
      net.neoforged.fml.loading.LoadingModList.of(List.of(), List.of(), List.of(), List.of(), Map.of());
      net.minecraft.SharedConstants.tryDetectVersion();
      net.minecraft.server.Bootstrap.bootStrap();
      if (Block.getId(Blocks.STONE.defaultBlockState()) <= 0) {
         BuiltInRegistries.BLOCK.forEach(b -> b.getStateDefinition().getPossibleStates().forEach(Block.BLOCK_STATE_REGISTRY::add));
      }
      TreeSet<Long> todo = new TreeSet<>();
      for (int x = -NEAR; x < NEAR; x++) {
         for (int z = -NEAR; z < NEAR; z++) {
            todo.add((long) x << 32 | z & 0xFFFFFFFFL);
         }
      }
      for (Camps.Camp c : Camps.ALL) {
         for (int x = c.x() - 24 >> 4; x <= c.x() + 24 >> 4; x++) {
            for (int z = c.z() - 24 >> 4; z <= c.z() + 24 >> 4; z++) {
               todo.add((long) x << 32 | z & 0xFFFFFFFFL);
            }
         }
      }
      long t = System.nanoTime();
      long[] keys = todo.stream().mapToLong(Long::longValue).toArray();
      int[][] sums = new int[keys.length][];
      Queue<String> wet = new java.util.concurrent.ConcurrentLinkedQueue<>();
      IntStream.range(0, keys.length).parallel().forEach(i -> sums[i] = chunk((int) (keys[i] >> 32), (int) keys[i], wet));
      out.printf("%d chunks in %.0f s%n", keys.length, (System.nanoTime() - t) / 1e9);
      if (a[0].equals("save")) {
         try (DataOutputStream o = new DataOutputStream(new BufferedOutputStream(new FileOutputStream(a[1])))) {
            o.writeInt(keys.length);
            for (int i = 0; i < keys.length; i++) {
               o.writeLong(keys[i]);
               for (int v : sums[i]) {
                  o.writeInt(v);
               }
            }
         }
      } else {
         Map<Long, int[]> old = new HashMap<>();
         try (DataInputStream in = new DataInputStream(new BufferedInputStream(new FileInputStream(a[1])))) {
            for (int n = in.readInt(); n > 0; n--) {
               long key = in.readLong();
               int[] v = new int[256];
               for (int k = 0; k < 256; k++) {
                  v[k] = in.readInt();
               }
               old.put(key, v);
            }
         }
         long locked = 0, off = 0, castle = 0, castleOff = 0, open = 0, openOff = 0;
         List<String> where = new ArrayList<>();
         for (int i = 0; i < keys.length; i++) {
            int[] was = old.get(keys[i]);
            for (int k = 0; k < 256; k++) {
               int x = ((int) (keys[i] >> 32) << 4) + (k >> 4), z = ((int) keys[i] << 4) + (k & 15);
               boolean same = was != null && was[k] == sums[i][k];
               if (Valley.locked(x, z)) {
                  locked++;
                  if (!same) {
                     off++;
                     if (where.size() < 20) {
                        where.add(x + "," + z);
                     }
                  }
               } else if (Valley.crag(x, z) <= 0) {
                  castle++;
                  castleOff += same ? 0 : 1;
               } else {
                  open++;
                  openOff += same ? 0 : 1;
               }
            }
         }
         out.printf("locked columns %d, different %d %s%n", locked, off, where);
         out.printf("castle columns %d, different %d%n", castle, castleOff);
         out.printf("valley columns %d, changed %d%n", open, openOff);
      }
      out.printf("valley columns with water, the crag's foot left out: %d %s%n", wet.size(), wet.stream().limit(12).toList());
      out.flush();
      System.exit(0);
   }

   private static int[] chunk(int cx, int cz, Queue<String> wet) {
      BlockState air = Blocks.AIR.defaultBlockState();
      LevelChunkSection[] sections = new LevelChunkSection[50];
      for (int i = 0; i < 50; i++) {
         sections[i] = new LevelChunkSection(new PalettedContainer<>(Block.BLOCK_STATE_REGISTRY, air, PalettedContainer.Strategy.SECTION_STATES), null);
      }
      ProtoChunk chunk = new ProtoChunk(new net.minecraft.world.level.ChunkPos(cx, cz), UpgradeData.EMPTY, sections, new net.minecraft.world.ticks.ProtoChunkTicks<>(),
            new net.minecraft.world.ticks.ProtoChunkTicks<>(), net.minecraft.world.level.LevelHeightAccessor.create(-64, 800), null, null);
      Fill.inside(chunk);
      int[] sum = new int[256];
      for (int s = 0; s < 50; s++) {
         LevelChunkSection section = sections[s];
         if (section.hasOnlyAir()) {
            continue;
         }
         for (int k = 0; k < 256; k++) {
            int h = sum[k];
            for (int y = 0; y < 16; y++) {
               BlockState b = section.getBlockState(k >> 4, y, k & 15);
               if (!b.isAir()) { // air is left out: a neighbour reaching into an empty section must not change this column's number
                  h = ((h * 31 + s) * 31 + y) * 0x01000193 + Block.getId(b);
               }
               if (!b.getFluidState().isEmpty()) {
                  int x = (cx << 4) + (k >> 4), z = (cz << 4) + (k & 15);
                  if (!Valley.locked(x, z) && Valley.crag(x, z) > ValleyPlants.CRAG_FOOT) {
                     wet.add(x + "," + (s * 16 - 64 + y) + "," + z);
                  }
               }
            }
            sum[k] = h;
         }
      }
      return sum;
   }
}
