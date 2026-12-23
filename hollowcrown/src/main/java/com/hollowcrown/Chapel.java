package com.hollowcrown;

import static com.hollowcrown.Citadel.*;
import static com.hollowcrown.Crag.*;
import static com.hollowcrown.CastleMeadow.*;
import static com.hollowcrown.CitadelTowers.*;
import static com.hollowcrown.CitadelKeep.*;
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

/** The chapel's eight-sided end behind the keep, seen from outside: walls, windows, buttresses, roof. */
final class Chapel {
   /** The apse: the chapel's eight-sided end behind the keep, with a tall window in each outer face. */
   static void apse(ChunkAccess chunk, int x, int z, double rho) {
      int dz = z + 34, lat = lateral(x, dz);
      BlockState laid = CitadelRooms.apseFloor(x, dz, rho, 0);
      set(chunk, x, F, z, laid != null ? laid : (x + z & 1) == 0 ? POLISHED : TILE);
      int eave = 88;
      for (int h = 1; h <= eave; h++) {
         int level = 0, next = eave;
         for (int k : KEEP) {
            if (k < h && k <= 64) {
               level = k;
            } else if (k >= h && k <= 64) {
               next = k;
               break;
            }
         }
         BlockState state = null;
         if (rho > 12) {
            int off = lat >= 100 ? lat - 100 : lat;
            boolean window = off <= 1 && h >= level + 3 && h <= Math.min(next - 3, level + 20) && dz < 6;
            state = window ? (rho > 13 ? AIR : stained(x, F + h, z)) : rho > 13 && h == eave ? TRIM : rho > 13 && h == eave - 4 ? AMETHYST : stone(x, F + h, z, 0);
         } else if (h == next) {
            laid = CitadelRooms.apseFloor(x, dz, rho, next);
            state = laid != null ? laid : next == 64 ? ((x + z & 1) == 0 ? POLISHED : TILE) : DARK_PLANKS;
         } else {
            state = CitadelRooms.apse(x, dz, rho, level, h - level);
         }
         if (state != null) {
            set(chunk, x, F + h, z, state);
         }
      }
      double rise = (15.5 - rho) * 1.7;
      int top = F + eave + (int) Math.round(rise);
      for (int y = Math.max(F + eave + 1, top - 2); y <= top; y++) {
         set(chunk, x, y, z, CONE);
      }
      if (rho > 2 && hip(x, dz, rho)) {
         set(chunk, x, top + 1, z, POLISHED);
      }
      if (rho < 0.8) {
         set(chunk, x, top + 1, z, AMETHYST);
         set(chunk, x, top + 2, z, ROD);
      }
   }

   /** The apse's buttresses: one at each corner, stepped back half way up and ending in a pinnacle. */
   static void buttress(ChunkAccess chunk, int x, int z, double ap) {
         // the apse's buttresses: one at each corner, stepped back half way up and ending in a pinnacle
         int top = ap <= 15.2 ? 84 : 44;
         for (int h = 0; h <= top + (ap <= 15.2 ? 9 : 1); h++) {
            set(chunk, x, F + h, z, h <= top ? stone(x, F + h, z, h > top - 4 ? 0.7 : 0) : ap > 15.2 ? SLAB : h == top + 9 ? AMETHYST : h == top + 1 ? CARVED : PILLAR);
         }
   }
}
