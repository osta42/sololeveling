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

/** The healing conservatory's outer shell: a stone arcade with tall lights, corner buttresses, a ribbed glass dome. What grows in it is GardenRooms. */
final class GlassHouse {
   static final int X = 70, Z = 104, R = 12;
   private static final BlockState DOME = Blocks.LIGHT_GRAY_STAINED_GLASS.defaultBlockState();
   private static final Masonry.Style STYLE = Masonry.WING;

   /** The dome's height over the ground floor at a distance from the middle. */
   private static int dome(double rho) {
      return 12 + (int) Math.round(Math.sqrt(Math.max(0, 13.2 * 13.2 - rho * rho)) * 0.75);
   }

   /** The healing conservatory: an eight-sided glass house with a dome, at the end of the east wing. */
   static void conservatory(ChunkAccess chunk, int x, int z, double rho) {
      int dx = x - X, dz = z - Z, top = dome(rho);
      if (rho > R - 1) {
         for (int h = 0; h < top; h++) {
            set(chunk, x, F + h, z, wall(dx, dz, h));
         }
      } else {
         set(chunk, x, F, z, CitadelRooms.gardenFloor(dx, dz, rho));
      }
      if (rho <= R - 1) {
         for (int h = 1; h < top; h++) {
            BlockState state = GardenRooms.inside(dx, dz, rho, h, top);
            if (state != null) {
               set(chunk, x, F + h, z, state);
            }
         }
      }
      // the dome's skin, closed down to the next ring where it steps
      BlockState skin = skin(dx, dz, rho);
      for (int h = Math.min(top, rho > R - 1 ? top : dome(rho + 1) + 1); h <= top; h++) {
         set(chunk, x, F + h, z, skin);
      }
      if (corner(dx, dz) && rho > 2.5) {
         set(chunk, x, F + top + 1, z, Masonry.SMOOTH.slab());
      }
      if (rho < 0.8) {
         set(chunk, x, F + top + 1, z, AMETHYST);
         set(chunk, x, F + top + 2, z, ROD);
         set(chunk, x, F + top - 1, z, CHAIN);
         set(chunk, x, F + top - 2, z, CHAIN);
         set(chunk, x, F + top - 3, z, HANGING);
      }
   }

   /** True on the eight lines that run from the middle to the corners. */
   private static boolean corner(int dx, int dz) {
      int ax = Math.abs(dx), az = Math.abs(dz);
      return Math.abs(Math.max(ax, az) * 0.4142 - Math.min(ax, az)) < 0.55;
   }

   private static BlockState skin(int dx, int dz, double rho) {
      boolean middle = dx == 0 || dz == 0 || Math.abs(dx) == Math.abs(dz);
      return rho < 2 || corner(dx, dz) || rho > 6.5 && rho <= 7.5 ? Masonry.SMOOTH.full() : middle ? Masonry.TILES.full() : DOME;
   }

   /** The wall: piers at the corners, tall pointed lights between them, a drum under the dome. */
   private static BlockState wall(int dx, int dz, int h) {
      Masonry.Spot s = Masonry.eight(dx, dz, h, R);
      int side = s.side(), edge = s.flat() ? 4 : 3;
      boolean south = s.flat() && dz > 0 && Math.abs(dx) <= 4;
      if (south && side <= 1 && h >= 1 && h <= 3) {
         return AIR;
      }
      if (h == 0) {
         return Masonry.BLACK.full();
      }
      if (h > 12) {
         return h == 13 || side >= edge ? Masonry.SMOOTH.full() : DOME;
      }
      if (h == 12) {
         return STYLE.band().full();
      }
      if (side >= edge) {
         return h <= 2 ? Masonry.BLACK.full() : h % 4 < 2 ? Masonry.SMOOTH.full() : Masonry.DEEP.full();
      }
      if (south && side <= 2 && h <= 5) {
         return h == 5 && side <= 1 ? Masonry.SMOOTH.full() : STYLE.frame().full();
      }
      int sill = south && side <= 1 ? 6 : 3;
      if (h < sill) {
         return h == sill - 1 ? Masonry.SMOOTH.full() : Masonry.BLACK.full();
      }
      BlockState light = null;
      for (Masonry.Bay b : south ? SOUTH : s.flat() ? FLAT : SLANT) {
         if (b.in(s.u()) >= 0) {
            light = Masonry.point(s, b, STYLE.frame(), 1);
            return light != null ? light : h > b.head() ? Masonry.DEEP.full() : CLEAR;
         }
      }
      return h == 11 ? Masonry.DEEP.full() : STYLE.frame().full();
   }

   /** Two broad pointed lights to a side; over the door a great one between two slim ones. */
   private static final Masonry.Bay[] FLAT = {new Masonry.Bay(1, 3, 3, 11), new Masonry.Bay(-3, 3, 3, 11)};
   private static final Masonry.Bay[] SLANT = {new Masonry.Bay(1, 2, 3, 10), new Masonry.Bay(-2, 2, 3, 10)};
   private static final Masonry.Bay[] SOUTH = {new Masonry.Bay(-1, 3, 3, 11), new Masonry.Bay(3, 1, 3, 9), new Masonry.Bay(-3, 1, 3, 9)};

   /** True where the garden's own masonry stands out from its walls. */
   static boolean stands(int x, int z) {
      double rho = rho(x - X, z - Z);
      return rho > R && rho <= R + 2 && (rho <= R + 1 || out(x - X, z - Z, 1) != null) && !built(x, z);
   }

   static void outwork(ChunkAccess chunk, int x, int z) {
      boolean door = Math.abs(x - X) <= 1 && z > Z;
      set(chunk, x, F, z, door ? Palace.paving(x, z) : Masonry.BLACK.full());
      for (int h = 1; h <= 14; h++) {
         BlockState state = out(x - X, z - Z, h);
         if (state != null) {
            set(chunk, x, F + h, z, state);
         }
      }
   }

   /** What stands out from the wall: stepped corner buttresses, plinth, the door's hood and lanterns, cornice and parapet. */
   private static BlockState out(int dx, int dz, int h) {
      Masonry.Spot s = Masonry.eight(dx, dz, h, R);
      int side = s.side(), out = s.out();
      boolean pier = corner(dx, dz) || (s.flat() ? side >= 5 : side >= 4), south = s.flat() && dz > 0;
      if (out == 2) {
         return pier && h <= 6 ? (h == 6 ? Masonry.lean(s, STYLE.band()) : h == 5 ? STYLE.band().full() : h <= 2 ? Masonry.BLACK.full() : Masonry.DEEP.full()) : null;
      }
      if (h == 12) {
         return Masonry.shelf(s, STYLE.band());
      }
      if (h > 12) {
         return pier ? Masonry.pinnacle(h - 10, 4, STYLE) : Masonry.parapet(s, 13, 1, STYLE);
      }
      if (pier) {
         return h == 11 ? STYLE.band().full() : h <= 2 ? Masonry.BLACK.full() : h == 6 ? Masonry.SMOOTH.full() : Masonry.DEEP.full();
      }
      if (south && side <= 3) {
         return side <= 2 ? (h == 5 ? Masonry.shelf(s, STYLE.band()) : side == 2 && h <= 4 ? (h == 4 ? Masonry.SMOOTH.full() : Masonry.SMOOTH.wall()) : null)
               : h == 5 ? Masonry.shelf(s, Masonry.SMOOTH) : h == 4 ? HANGING : h == 1 ? Masonry.BLACK.full() : h == 2 ? Masonry.lean(s, Masonry.SMOOTH) : null;
      }
      return h == 1 ? Masonry.BLACK.full() : h == 2 ? Masonry.lean(s, Masonry.SMOOTH) : null;
   }
}
