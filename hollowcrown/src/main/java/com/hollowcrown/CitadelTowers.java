package com.hollowcrown;

import static com.hollowcrown.Citadel.*;
import static com.hollowcrown.Crag.*;
import static com.hollowcrown.CastleMeadow.*;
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

/** The Citadel's towers and turrets: walls, spires, galleries, winding stairs. */
final class CitadelTowers {
   /** A steep cone: a tiled shell with overhanging eaves, an amethyst finial and a rod. */
   static void cone(ChunkAccess chunk, int x, int z, Tower t, double d, double reach, boolean plain) {
      int dx = x - t.x(), dz = z - t.z(), base = F + t.top();
      boolean big = t.kind() != SLIM;
      double u = reach - d;
      // a big tower's spire flares out at the foot (a bell-cast eave) over its gallery
      double rise = big ? (u <= 2.6 ? u * 1.2 : 3.1 + (u - 2.6) * t.slope()) : u * t.slope();
      int top = base + (int) Math.round(rise);
      int from = !big ? (d > t.r() ? -1 : 1) : d > t.r() + 1.2 ? 0 : 1;
      for (int y = Math.max(base + from, top - (int) Math.ceil(t.slope()) - 1); y <= top; y++) {
         set(chunk, x, y, z, CONE);
      }
      if (big && d > 2 && hip(dx, dz, d)) {
         // a raised rib up each of the spire's eight edges
         set(chunk, x, top + 1, z, POLISHED);
      }
      if (d < 0.8) {
         set(chunk, x, top + 1, z, AMETHYST);
         set(chunk, x, top + 2, z, AMETHYST);
         set(chunk, x, top + 3, z, ROD);
      }
      if (big && !plain) {
         lucarne(chunk, x, z, Math.min(Math.abs(dx), Math.abs(dz)), t.r() + 2 - Math.max(Math.abs(dx), Math.abs(dz)), base, top);
      }
   }

   /** True on the eight lines that run out from a centre between the straight and the diagonal directions (an eight-sided shape's corners). */
   static boolean hip(int dx, int dz, double d) {
      double a = Math.atan2(dz, dx) / (Math.PI / 4) - 0.5;
      double off = Math.abs(a - Math.round(a)) * (Math.PI / 4);
      return d * Math.sin(off) < 0.55;
   }

   /**
    * One column of a small gabled window standing out of a steep roof (a lucarne), on each of the four straight sides:
    * `cross` blocks off its middle, `depth` blocks behind its front; only what stands above the roof is laid.
    */
   static void lucarne(ChunkAccess chunk, int x, int z, int cross, int depth, int base, int roofTop) {
      if (cross > 2 || depth < 0 || depth > 3) {
         return;
      }
      if (cross == 2) {
         if (depth <= 2 && base + 4 > roofTop) {
            set(chunk, x, base + 4, z, ROOF_SLAB.setValue(SlabBlock.TYPE, SlabType.TOP));
         }
         return;
      }
      if (cross == 1) {
         for (int y = roofTop + 1; y <= base + 4; y++) {
            set(chunk, x, y, z, stone(x, y, z, 0.3));
         }
         if (base + 5 > roofTop) {
            set(chunk, x, base + 5, z, ROOF);
         }
         return;
      }
      if (depth == 0) {
         for (int y = roofTop + 1; y <= base + 7; y++) {
            int up = y - base;
            set(chunk, x, y, z, up <= 1 || up == 5 ? TRIM : up <= 4 ? STAINED[0] : up == 6 ? ROOF : AMETHYST);
         }
      } else if (base + 6 > roofTop) {
         set(chunk, x, base + 6, z, ROOF);
      }
   }

   /** The gallery under a big tower's spire: a ring standing one block out from the wall, carried on corbels. */
   static void gallery(ChunkAccess chunk, int x, int z, Tower t) {
      for (int h = t.top() - 6; h <= t.top(); h++) {
         BlockState state = h == t.top() - 6 ? ((x + z & 1) == 0 ? CARVED : null) : h == t.top() - 5 || h == t.top() ? TRIM : h == t.top() - 2 ? AMETHYST : stone(x, F + h, z, 0.7);
         if (state != null) {
            set(chunk, x, F + h, z, state);
         }
      }
   }

   /** What stands against a big tower's foot in the open: a battered plinth, eight ribs up to the gallery, a band every twenty blocks. */
   static void skirt(ChunkAccess chunk, int x, int z, Tower t) {
      if (built(x, z)) {
         return;
      }
      boolean rib = hip(x - t.x(), z - t.z(), Math.hypot(x - t.x(), z - t.z()));
      for (int h = 0; h <= t.top() - 7; h++) {
         boolean band = h >= 20 && h % 20 == 0 && h < t.top() - 10;
         if (rib || h <= 3 || band) {
            set(chunk, x, F + h, z, band ? TRIM : stone(x, F + h, z, h > t.top() - 12 ? 0.7 : 0));
         } else if (h == 4 || h >= 21 && h % 20 == 1 && h < t.top() - 10) {
            set(chunk, x, F + h, z, SLAB);
         }
      }
   }

   /** The height (above the ground floor) up to which a tower's wall opens into the rooms beside it at a column; 0 if it does not. */
   static int opensInto(int x, int z, int h) {
      double rho = rho(x, z);
      if (rho <= 25 || rho <= 19.5 && h > TIER1) {
         return h <= TIER1 ? TIER1 : TIER2;
      }
      for (Block b : BLOCKS) {
         if (b.inside(x, z)) {
            return b.eave();
         }
      }
      return 0;
   }

   static void tower(ChunkAccess chunk, int x, int z, Tower t, double d) {
      int dx = x - t.x(), dz = z - t.z();
      double wall = t.kind() == SLIM ? 99 : t.r() - 1.6;
      if (t.kind() == SLIM) {
         for (int h = 0; h <= t.top(); h++) {
            boolean edge = d > t.r() - 1;
            set(chunk, x, F + h, z, edge && h == t.top() - 5 ? AMETHYST : edge && (h == t.top() - 2 || h % 20 == 0) ? TRIM : stone(x, F + h, z, h > t.top() - 4 ? 0.7 : 0));
         }
         return;
      }
      // the door faces the point (tx, tz): `along` runs toward it, `cross` across it
      double len = Math.max(1, Math.hypot(t.tx() - t.x(), t.tz() - t.z())), ux = (t.tx() - t.x()) / len, uz = (t.tz() - t.z()) / len;
      double along = dx * ux + dz * uz, cross = Math.abs(-dx * uz + dz * ux);
      int step = t.kind() == STAIR ? t.pitch() : 10;
      if (d > wall) {
         boolean edge = d > t.r() - 0.8;
         boolean slitColumn = (dx == 0 || dz == 0 || Math.abs(dx) == Math.abs(dz)) && opensInto(x, z, 1) == 0 && opensInto(x, z, 100) == 0;
         for (int h = 0; h <= t.top(); h++) {
            int hh = Math.floorMod(h, step), opens = opensInto(x, z, h);
            boolean door = opens > 0 && h < opens && along > 0 && cross <= 1.3 && hh >= 1 && hh <= 3 && (t.kind() == STAIR || h < opens);
            boolean keepDoor = door && (t.pitch() != 8 || isKeepLevel(h - hh));
            boolean merge = t.kind() == ROOMS && opens > 0 && h < opens && hh != 0;
            boolean slit = slitColumn && h > 6 && hh >= 3 && hh <= 6 && h < t.top() - 8;
            // a slit's glass sits one block back in the wall where the wall is two thick there
            boolean deep = t.dist(x - Integer.signum(dx), z - Integer.signum(dz)) > wall;
            boolean frame = slitColumn && deep && h > 6 && (hh == 2 || hh == 7) && h < t.top() - 8;
            BlockState state = keepDoor || merge ? AIR : slit ? (deep ? AIR : stained(x, F + h, z)) : frame ? TRIM : edge && h == t.top() - 6 ? AMETHYST
                  : edge && (h == t.top() - 3 || h == t.top() - 9) ? TRIM : stone(x, F + h, z, h > t.top() - 4 ? 0.7 : 0);
            set(chunk, x, F + h, z, state);
         }
         return;
      }
      set(chunk, x, F, z, POLISHED);
      if (t.kind() == ROOMS) {
         for (int h = 10; h <= t.top() - 8; h += 10) {
            set(chunk, x, F + h, z, PLANKS);
            if (d < 0.8) {
               set(chunk, x, F + h - 1, z, HANGING);
            }
         }
         // what the east wing puts in it: storeys of 10, hh 0 is the floor itself
         for (int h = 0; h < t.top() - 8; h++) {
            BlockState inside = CitadelRooms.turret(dx, dz, d, wall, h / 10, h % 10);
            if (inside != null) {
               set(chunk, x, F + h, z, inside);
            }
         }
         return;
      }
      int to = t.top() - 12;
      spiral(chunk, x, z, dx, dz, d, Math.atan2(uz, ux), t.pitch(), 0, to, wall);
      // every winding stair ends in a room of its own under the spire (owner 2026-12-22: the stairs "lead nowhere");
      // its floor is left open over the last steps
      double turn = (Math.atan2(dz, dx) - Math.atan2(uz, ux)) / (Math.PI * 2), end = to / (double) t.pitch();
      double before = end - turn - Math.floor(end - turn);
      if (d < 1.3 || before >= 0.4) {
         set(chunk, x, F + to + 1, z, d < 1.3 ? PILLAR : DARK_PLANKS);
         int theme = java.util.Arrays.asList(TOWERS).indexOf(t);
         for (int hh = 1; hh <= 13; hh++) {
            BlockState state = CitadelRooms.loft(theme, dx, dz, d, wall, hh, Palace.hash(x, 77 + hh, z) % 100);
            if (state != null) {
               set(chunk, x, F + to + 1 + hh, z, state);
            }
         }
         // a loot chest against the wall, away from the stair head
         double at = Math.atan2(uz, ux) + Math.PI * 2 * (end + 0.3);
         int cx = (int) Math.round(Math.cos(at) * (wall - 0.7)), cz = (int) Math.round(Math.sin(at) * (wall - 0.7));
         if (dx == cx && dz == cz) {
            Direction face = Math.abs(cx) > Math.abs(cz) ? (cx > 0 ? Direction.WEST : Direction.EAST) : cz > 0 ? Direction.NORTH : Direction.SOUTH;
            set(chunk, x, F + to + 2, z, Blocks.CHEST.defaultBlockState().setValue(net.minecraft.world.level.block.ChestBlock.FACING, face));
            set(chunk, x, F + to + 3, z, AIR);
         }
      }
   }

   static boolean isKeepLevel(int h) {
      if (h == 0) {
         return true;
      }
      for (int level : KEEP) {
         if (level == h) {
            return true;
         }
      }
      // the library's gallery
      return h == 32 || h == 40;
   }

   /**
    * One column of a winding stair round a newel: half-block steps that climb `pitch` blocks each turn and stand level
    * with every floor at the door's side.
    */
   static void spiral(ChunkAccess chunk, int x, int z, int dx, int dz, double d, double doorAngle, int pitch, int from, int to, double reach) {
      if (d < 1.3) {
         for (int h = from + 1; h <= to; h++) {
            set(chunk, x, F + h, z, h % pitch == 4 ? CARVED : PILLAR);
         }
         return;
      }
      if (d > reach) {
         return;
      }
      double turn = (Math.atan2(dz, dx) - doorAngle) / (Math.PI * 2);
      turn -= Math.floor(turn);
      for (int n = 0; from + n * pitch + turn * pitch <= to; n++) {
         int q = (int) Math.floor(2 * (n * pitch + turn * pitch));
         int y = F + from + 1 + q / 2;
         set(chunk, x, y, z, q % 2 == 0 ? SLAB : SLAB_TOP);
         if (d > reach - 1.2 && n > 0 && Math.floorMod(q, 2 * pitch) == pitch) {
            set(chunk, x, y + 4, z, HANGING);
            set(chunk, x, y + 5, z, TRIM);
         }
      }
   }

}
