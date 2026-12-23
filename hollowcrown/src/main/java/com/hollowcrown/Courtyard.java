package com.hollowcrown;

import static com.hollowcrown.Citadel.*;
import static com.hollowcrown.Crag.*;
import static com.hollowcrown.CastleMeadow.*;
import static com.hollowcrown.CitadelTowers.*;
import static com.hollowcrown.CitadelKeep.*;
import static com.hollowcrown.Chapel.*;
import static com.hollowcrown.CitadelWings.*;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.chunk.ChunkAccess;

/** The Citadel's courtyard: cloister, herb beds, fountain. */
final class Courtyard {
   static void column(ChunkAccess chunk, int x, int z) {
      int ax = Math.abs(x);
      double fountain = Math.hypot(x, z - 71);
      boolean cloister = z >= 45 && (ax >= 23 || z >= 93 || z <= 48);
      if (cloister) {
         set(chunk, x, F, z, (x + z & 1) == 0 ? POLISHED : TILE);
         boolean post = (ax == 23 && z % 4 == 1 && z > 48 && z < 93) || ((z == 48 || z == 93) && ax <= 23 && ax % 4 == 3);
         if (post) {
            for (int h = 1; h <= 5; h++) {
               set(chunk, x, F + h, z, h == 5 ? CARVED : PILLAR);
            }
         }
         int out = Math.min(Math.min(27 - ax, z - 45), 97 - z);
         set(chunk, x, F + 6 + (3 - Math.min(3, out)) / 2, z, ROOF);
         if (out == 2 && (x + z) % 8 == 0) {
            set(chunk, x, F + 5, z, HANGING);
         }
         return;
      }
      if (fountain <= 6.5) {
         set(chunk, x, F, z, POLISHED);
         if (fountain > 5.3) {
            set(chunk, x, F + 1, z, TRIM);
         } else if (fountain < 1.2) {
            for (int h = 1; h <= 5; h++) {
               set(chunk, x, F + h, z, h == 5 ? AMETHYST : h == 4 ? CARVED : PILLAR);
            }
         } else if (fountain < 2.6) {
            set(chunk, x, F + 1, z, TRIM);
            set(chunk, x, F + 2, z, WATER);
         } else {
            set(chunk, x, F + 1, z, WATER);
         }
         return;
      }
      boolean path = ax <= 2 || Math.abs(z - 71) <= 2 || fountain <= 9.5 || z < 45;
      if (path) {
         set(chunk, x, F, z, ax == 0 || z == 71 ? TRIM : Palace.paving(x, z));
         return;
      }
      int pick = Palace.hash(x, 7, z) % 100;
      set(chunk, x, F, z, pick < 12 ? MOSS : GRASS);
      if (ax == 3 || Math.abs(z - 71) == 3 || ax == 22 || z == 49 || z == 92) {
         set(chunk, x, F + 1, z, HEDGE);
      } else if (pick >= 45) {
         set(chunk, x, F + 1, z, HERBS[pick % HERBS.length]);
      }
   }

}
