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

/** The healing conservatory's outer shell: frame, glass, dome. What grows in it is GardenRooms. */
final class GlassHouse {
   /** The healing conservatory: an eight-sided glass house with a dome, at the end of the east wing. */
   static void conservatory(ChunkAccess chunk, int x, int z, double rho) {
      int dx = x - 70, dz = z - 104, lat = lateral(dx, dz);
      boolean rib = lat == 0 || lat == 100 || lat == 5 || lat == 105;
      if (rho > 11) {
         boolean door = dz >= 9 && Math.abs(dx) <= 1;
         for (int h = 0; h <= 12; h++) {
            set(chunk, x, F + h, z, door && h >= 1 && h <= 3 ? AIR : h == 0 || h == 12 || rib ? TILE : h == 1 ? POLISHED : CLEAR);
         }
      } else {
         set(chunk, x, F, z, CitadelRooms.gardenFloor(dx, dz, rho));
      }
      double rise = Math.sqrt(Math.max(0, 13.2 * 13.2 - rho * rho)) * 0.75;
      int top = F + 12 + (int) Math.round(rise);
      set(chunk, x, top, z, rib || rho < 1.2 ? TILE : CLEAR);
      if (rho <= 11) {
         for (int h = 1; h < top - F; h++) {
            BlockState state = GardenRooms.inside(dx, dz, rho, h, top - F);
            if (state != null) {
               set(chunk, x, F + h, z, state);
            }
         }
      }
      if (rho < 0.8) {
         set(chunk, x, top + 1, z, AMETHYST);
         set(chunk, x, top + 2, z, ROD);
         set(chunk, x, top - 1, z, CHAIN);
         set(chunk, x, top - 2, z, CHAIN);
         set(chunk, x, top - 3, z, HANGING);
      }
   }
}
