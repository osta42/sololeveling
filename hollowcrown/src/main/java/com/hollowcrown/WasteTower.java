package com.hollowcrown;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChainBlock;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;

/**
 * The Greywaste: the sunken tower, a bell tower that sank to its third storey and leans east. The great bell broke
 * through every floor and lies in the flooded hall at the foot. docs/overhaul/outer/ash-tower.md.
 *
 * Everything is described upright, in the tower's own frame, and read through its lean: `a` east (the lean), `b` north
 * (the entrance), `h` up from the ash at the middle. So courses, floors, stairs and windows all tilt together. Floors
 * and stairs are read twice a block, which gives slabs and lets one walk them without a jump.
 * An angle `phi` goes from north (0) over east (90).
 */
final class WasteTower {
   /** The lean, in degrees. */
   private static final double LEAN = Math.toRadians(12), COS = Math.cos(LEAN), SIN = Math.sin(LEAN);
   /** The wall's face and inside, and where the stair's ring begins. */
   private static final double FACE = 9.5, IN = 7.65, RING = 5.2;
   /** The floors, from the open belfry to the hall. The stair makes one turn between two, from START to END. */
   private static final double[] FLOORS = {20, 10, 0, -10, -20, -31};
   private static final double START = 35, END = 325;
   /** The hall: its floor, its outer wall, and where its water stands (a, on the floor). */
   private static final double HALL = -31, HALL_R = 12.6, SHORE = 1.6;
   /** The line down which the bell fell, straight in the world. */
   private static final double BELL_X = -3;

   private static final BlockState AIR = Blocks.AIR.defaultBlockState(), WATER = Blocks.WATER.defaultBlockState();
   private static final BlockState BRICK = Blocks.DEEPSLATE_BRICKS.defaultBlockState(), CRACKED = Blocks.CRACKED_DEEPSLATE_BRICKS.defaultBlockState();
   private static final BlockState TILE = Blocks.DEEPSLATE_TILES.defaultBlockState(), ROUGH = Blocks.COBBLED_DEEPSLATE.defaultBlockState();
   private static final BlockState SMOOTH = Blocks.POLISHED_DEEPSLATE.defaultBlockState();
   private static final BlockState PALE = Blocks.TUFF_BRICKS.defaultBlockState(), BAND = Blocks.POLISHED_TUFF.defaultBlockState();
   private static final BlockState FRAME = Blocks.STONE_BRICKS.defaultBlockState(), WORN = Blocks.ANDESITE.defaultBlockState();
   private static final BlockState ASH = Blocks.LIGHT_GRAY_CONCRETE_POWDER.defaultBlockState();
   private static final BlockState BEAM = Blocks.DARK_OAK_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Z);
   private static final BlockState BRONZE = Blocks.BROWN_TERRACOTTA.defaultBlockState(), BRONZE_LIP = Blocks.WAXED_EXPOSED_COPPER.defaultBlockState();
   private static final BlockState LAMP = Blocks.SOUL_LANTERN.defaultBlockState(), CHAIN = Blocks.CHAIN.defaultBlockState().setValue(ChainBlock.AXIS, Direction.Axis.Y);

   private final WastePiece p;
   /** The world height of h = 0 at the middle: the ash's surface. */
   private final int base;

   private WasteTower(WastePiece p) {
      this.p = p;
      this.base = p.y0 + 1;
   }

   static void build(WastePiece p) {
      WasteTower t = new WasteTower(p);
      t.drifts();
      t.turret();
      t.debris();
      t.tower();
      t.spills();
      t.bell();
      t.furnish();
      t.dropLoose();
      t.settle();
      t.dust();
   }

   // ---- the frame ----

   private double h(double x, double y) {
      return (y - this.base) * COS + x * SIN;
   }

   private double a(double x, double y) {
      return x * COS - (y - this.base) * SIN;
   }

   private double worldX(double a, double h) {
      return a * COS + h * SIN;
   }

   private double worldY(double a, double h) {
      return this.base + h * COS - a * SIN;
   }

   private static double phi(double a, double b) {
      double d = Math.toDegrees(Math.atan2(a, b));
      return d < 0 ? d + 360 : d;
   }

   /** How far two angles lie apart. */
   private static double apart(double one, double two) {
      double d = Math.abs(one - two) % 360;
      return d > 180 ? 360 - d : d;
   }

   /** Smooth noise in space, about -1 to 1. */
   private static double grain(double x, double y, double z, double size, int salt) {
      return Terrain.noise((x + 0.53 * y) / size, (z - 0.61 * y) / size, salt);
   }

   // ---- the ash outside ----

   /** The ash's true surface as the land has it. */
   private double land(int dx, int dz) {
      return Terrain.exact(this.p.site.x() + dx, this.p.site.z() + dz) + 0.5;
   }

   /** What the wind has heaped against the tower, or scoured away under its lean. */
   private double drift(int dx, int dz) {
      double b = -dz, r = Math.hypot(dx, b), f = phi(dx, b), n = Terrain.noise(dx / 7.0, dz / 7.0, 7201);
      double west = Math.max(0, Math.cos(Math.toRadians(f - 268))), out = Math.max(0, r - FACE);
      double high = 1.9 + 5.6 * west * west - 3.1 * Math.max(0, Math.cos(Math.toRadians(f - 95))), far = 13 + 8 * west;
      double d = high * (1 - Terrain.smooth(0, far, out + 1.2 * n));
      // the way in: a tongue of ash up to the window
      double tongue = Math.max(0, 1 - Math.abs(dx + 0.12 * (b - 9)) / 6.5);
      d = Math.max(d, 1.9 * Terrain.smooth(0, 0.7, tongue) * (b > 0 ? 1 - Terrain.smooth(1, 17, out) : 0));
      // and what lies against the fallen turret
      double[] t = along(dx, b);
      if (t[0] > -3 && t[0] < 29) {
         double ends = Terrain.smooth(-3, 4, t[0]) * (1 - Terrain.smooth(22, 29, t[0]));
         d += 1.7 * ends * (1 - Terrain.smooth(3, 9, Math.abs(t[1] + 2.5)));
      }
      return d;
   }

   private boolean under(int dx, int y, int dz) {
      return y < this.land(dx, dz) + 1 + this.drift(dx, dz);
   }

   private void drifts() {
      for (int dx = -38; dx <= 38; dx++) {
         for (int dz = -38; dz <= 38; dz++) {
            double s = this.land(dx, dz), d = this.drift(dx, dz) * (1 - Terrain.smooth(31, 38, Math.max(Math.abs(dx), Math.abs(dz))));
            if (Math.abs(d) < 0.06) {
               continue;
            }
            int was = (int) Math.floor(s), top = (int) Math.floor(s + d), thin = (int) ((s + d - top) * 8);
            for (int y = Math.min(was, top - 1); y <= top; y++) {
               this.p.set(dx, y, dz, ASH);
            }
            for (int y = top + 1; y <= was + 1; y++) {
               this.p.set(dx, y, dz, AIR);
            }
            this.p.set(dx, top + 1, dz, thin > 0 ? ash(thin) : AIR);
         }
      }
   }

   private static BlockState ash(int eighths) {
      return Fill.state(Mat.of(Mat.ASH_LAYERS, eighths));
   }

   // ---- the tower ----

   private void tower() {
      for (int dx = -26; dx <= 26; dx++) {
         for (int dz = -20; dz <= 20; dz++) {
            for (int y = this.base - 40; y <= this.base + 42; y++) {
               double a = this.a(dx, y + 0.5), h = this.h(dx, y + 0.5), b = -dz;
               BlockState s = h < -19.2 && !(h > -21 && Math.hypot(a, b) < IN) ? this.hall(a, b, h, dx, y, dz) : this.shaft(a, b, h, dx, y, dz);
               if (s != null) {
                  this.p.set(dx, y, dz, s);
               }
            }
         }
      }
   }

   /** Where the wall breaks off, by angle: whole on the leaning side, torn open to the north-west down to the first floor. */
   private static double crown(double f) {
      double n = Terrain.noise(Math.cos(Math.toRadians(f)) * 4 + 9, Math.sin(Math.toRadians(f)) * 4, 7202);
      double top = 32 + 8.5 * Math.cos(Math.toRadians(f - 95)) + 4.5 * n, tear = apart(f, 322);
      return Math.min(top, 12.2 + Math.pow(tear / 19, 2) * 13 + 2.2 * Terrain.noise(f / 7, 3, 7203));
   }

   /** The stair's surface at an angle, between floor k and the next below. */
   private static double stair(int k, double f) {
      return FLOORS[k] - (f - START) / (END - START) * (FLOORS[k] - FLOORS[k + 1]);
   }

   /** Floors and stairs: is this point of the inside built? */
   private boolean solid(double a, double b, double h, double worldX) {
      double r = Math.hypot(a, b), f = phi(a, b);
      if (r > IN + 0.8) {
         return false;
      }
      boolean ring = r > RING, turning = f > START && f < END;
      for (int k = 0; k < FLOORS.length; k++) {
         double floor = FLOORS[k];
         if (k < FLOORS.length - 1 && h <= floor && h > floor - 1.15 && !this.open(k, a, b, f, r, worldX)) {
            return true;
         }
         if (k < FLOORS.length - 1 && ring && turning) {
            double top = stair(k, f), below = FLOORS[k + 1];
            if (h <= top && (h > top - 1.2 || top - below < 2.7 && h > below)) {
               return true;
            }
         }
      }
      return false;
   }

   /** Where a floor is missing: the stairwell, the way the bell went, and what has fallen since. */
   private boolean open(int k, double a, double b, double f, double r, double worldX) {
      if (r > RING && f > START && f < END && stair(k, f) > FLOORS[k] - 4.3) {
         return true;
      }
      double rag = 0.7 * Terrain.noise(a / 1.7 + k * 9, b / 1.7, 7204);
      if (k == 0) {
         return f > 150 && f < 318 && r > 1.5 + rag || f >= 40 && f <= 150 && r < RING && a - 0.4 * b < -0.8 + rag;
      }
      return Math.hypot(worldX - BELL_X, b + 0.6) < (k == 1 ? 2.9 : 2.2) + rag;
   }

   /** Floors and stairs as blocks: a point in each half of the block decides between block, slab and air. */
   private BlockState inside(int dx, int y, int dz) {
      boolean low = this.solid(this.a(dx, y + 0.25), -dz, this.h(dx, y + 0.25), dx), high = this.solid(this.a(dx, y + 0.75), -dz, this.h(dx, y + 0.75), dx);
      if (!low && !high) {
         return null;
      }
      double a = this.a(dx, y + 0.5), r = Math.hypot(a, dz);
      boolean edge = r > RING - 0.2 && r < RING + 0.8, worn = grain(dx, y, dz, 5, 7205) > 0.25;
      if (low && high) {
         return edge ? BAND : worn ? ROUGH : TILE;
      }
      Block slab = edge ? Blocks.POLISHED_TUFF_SLAB : worn ? Blocks.COBBLED_DEEPSLATE_SLAB : Blocks.DEEPSLATE_TILE_SLAB;
      return slab.defaultBlockState().setValue(SlabBlock.TYPE, low ? SlabType.BOTTOM : SlabType.TOP);
   }

   /** Beams under a floor, north to south, so that they lie level in the leaning tower. */
   private boolean beam(double a, double b, double h, double worldX) {
      double r = Math.hypot(a, b), f = phi(a, b);
      if (r > IN || Math.abs(Math.abs(a) - 2.9) > 0.5) {
         return false;
      }
      for (int k = 0; k < FLOORS.length - 1; k++) {
         if (h <= FLOORS[k] - 1.15 && h > FLOORS[k] - 2.15) {
            boolean stairs = r > RING && f > START && f < END;
            return !stairs && !this.open(k, a, b, f, r, worldX);
         }
      }
      return false;
   }

   /** One block of the tower above the hall, or null outside it. */
   private BlockState shaft(double a, double b, double h, int dx, int y, int dz) {
      double r = Math.hypot(a, b), f = phi(a, b), top = crown(f);
      BlockState scar = this.scar(a, b, h, dx, y, dz);
      if (r <= IN) {
         BlockState s = this.inside(dx, y, dz);
         return s != null ? s : h > 45 ? null : this.beam(a, b, h, dx) ? BEAM : AIR;
      }
      double face = FACE - 0.012 * h, field = f / 45, off = field - Math.round(field), u = off * Math.PI / 4 * (FACE + 0.5);
      double pier = Math.abs(Math.abs(u) - Math.PI / 8 * (FACE + 0.5)); // from the middle of the buttress between two fields
      if (r > face + 2.4 || h > top) {
         return scar;
      }
      if (r < FACE + 0.6 && b > 0 && Math.abs(a) < 1.65 && h > 0 && h < 4 && this.under(dx, y, dz)) {
         return null; // the ash lies through the way in
      }
      BlockState window = this.window(a, b, h, r, f, u, face, dx, y, dz);
      if (window != null) {
         return window;
      }
      if (r > face) {
         double out = r - face;
         // string lines under each floor, over small corbels
         for (double floor : new double[] {10, 0, -10}) {
            if (h > floor - 1.6 && h <= floor - 0.6 && out < 1) {
               return BAND;
            }
         }
         // the belfry's gallery, carried on corbels
         if (h > 22.4 && h <= 23.4 && out < 1.9) {
            return BAND;
         }
         if (h > 23.4 && h <= 24.4 && out > 0.9 && out < 1.9 && Math.abs(u) > 0.6) {
            return PALE;
         }
         if (h > 19.4 && h <= 22.4 && out < 1 + 0.35 * (h - 19.4) - 0.2 && Math.floorMod((int) Math.round(f / 11.25), 2) == 0) {
            return h > 21.4 ? PALE : FRAME;
         }
         // buttresses in two stages, each ending in a slope
         if (pier < 1.05 && out < 1.75 && h <= 9.6 + (1.75 - out) * 1.1) {
            return h > 8.4 ? BAND : this.stone(dx, y, dz, h, true);
         }
         if (pier < 0.75 && out < 1 && h <= 19.4) {
            return this.stone(dx, y, dz, h, true);
         }
         return scar;
      }
      if (r < IN + 1.0 && h < 22) {
         return this.lining(dx, y, dz, h, pier);
      }
      // what the tear laid bare is rough
      if (top - h < 1.3) {
         return ROUGH;
      }
      return this.stone(dx, y, dz, h, false);
   }

   /** The wall's own stone: courses of tile between brick, worn paler towards the top, with cracked fields. */
   private BlockState stone(int dx, int y, int dz, double h, boolean trim) {
      double n = grain(dx, y, dz, 6, 7206), fine = grain(dx, y, dz, 2.3, 7207);
      if (trim) {
         return h > 14 + 6 * n ? PALE : fine > 0.5 ? ROUGH : SMOOTH;
      }
      if (n > 0.5) {
         return fine > 0.1 ? ROUGH : CRACKED;
      }
      if (h > 25 + 9 * n) {
         return PALE;
      }
      return Math.floorMod((int) Math.floor(h), 4) == 2 ? TILE : BRICK;
   }

   /** The rooms are lined paler than the outside, between dark strips, with a band over each floor. */
   private BlockState lining(int dx, int y, int dz, double h, double pier) {
      double over = Math.floorMod((long) Math.floor(h * 10), 100L) / 10.0;
      if (over < 1.1 || pier < 0.7) {
         return SMOOTH;
      }
      double n = grain(dx, y, dz, 5, 7216);
      return over > 5.5 && over < 6.5 ? BAND : n > 0.45 ? WORN : n < -0.4 ? Blocks.TUFF.defaultBlockState() : PALE;
   }

   /**
    * Windows: a great arch over every landing on the north, slits that climb with the stair, and the belfry's tall openings.
    * Below the ash they are packed with it. u is the way along the wall from the middle of the field.
    */
   private BlockState window(double a, double b, double h, double r, double f, double u, double face, int dx, int y, int dz) {
      double out = r - face;
      if (b > 0 && Math.abs(a) < 3.4) {
         for (int k = 1; k < 5; k++) {
            double sill = FLOORS[k] + (k == 2 ? 0 : 0.9), up = h - sill;
            double tall = k == 2 ? 1.2 : 0, arch = arch(Math.abs(a), up, 1.65, 3.2 + tall, 2.2), frame = arch(Math.abs(a), up + 0.2, 2.65, 3.6 + tall, 3);
            if (up > 0 && arch < 0) {
               return k > 2 ? ASH : k == 2 && this.under(dx, y, dz) ? null : AIR;
            }
            if (up > -1 && frame < 0 && out < (up > 3.4 + tall || up < 0 ? 1 : 0.6)) {
               return up < 0 ? BAND : FRAME;
            }
         }
      }
      if (h > 24.4) {
         double up = h - 25.6, arch = arch(Math.abs(u), up, 1.75, 5.4, 2.6), frame = arch(Math.abs(u), up, 2.6, 5.8, 3.4);
         if (up > 0 && arch < 0) {
            return AIR;
         }
         if (up > -1 && frame < 0 && out < 0.6) {
            return up < 0 ? BAND : FRAME;
         }
         return null;
      }
      for (int k = 0; k < 4; k++) {
         for (int at = 90; at <= 270; at += 90) {
            double up = h - stair(k, at) - 1.2, side = Math.abs(apart(f, at) * Math.PI / 180 * (FACE + 0.5));
            if (up > 0 && up < 3.2 && side < 0.6) {
               return h < 0.5 + (at == 270 ? 6.5 : at == 180 ? 1 : -1) ? ASH : AIR;
            }
            if (up > -1 && up < 4.2 && side < (up > 0 && up < 3.2 ? 1.1 : 1.5) && out < (up > 3.2 || up < 0 ? 1 : 0)) {
               return up < 0 || up > 3.2 ? PALE : SMOOTH;
            }
         }
      }
      return null;
   }

   /** Below 0 inside a pointed arch: `half` wide, upright to `spring`, then `rise` more to the point. */
   private static double arch(double side, double up, double half, double spring, double rise) {
      if (up <= spring) {
         return side - half;
      }
      double t = (up - spring) / rise;
      return t >= 1 ? 1 : side - half * Math.sqrt(1 - t * t);
   }

   /** Where the side turret hung before it fell: its corbel and a torn piece of its wall. */
   private BlockState scar(double a, double b, double h, int dx, int y, int dz) {
      double f = Math.toRadians(52), d = Math.hypot(a - 10.6 * Math.sin(f), b - 10.6 * Math.cos(f));
      if (h < 11 || h > 22 || d > 4.2) {
         return null;
      }
      if (h < 16) {
         return d < 0.5 + (h - 11) * 0.68 ? h > 15 ? BAND : Math.floorMod((int) Math.floor(h), 2) == 0 ? PALE : FRAME : null;
      }
      double torn = 21.5 - 1.3 * Math.max(0, a * Math.sin(f) + b * Math.cos(f) - 8.6) + 1.2 * grain(dx, y, dz, 3, 7208);
      return h < 16.8 && d < 3.9 ? TILE : d > 2.7 && d < 3.9 && h < torn ? this.stone(dx, y, dz, h, false) : null;
   }

   // ---- the hall ----

   private static boolean apse(double a, double b, double more) {
      return b < -10 && b > -16.4 - more && Math.abs(a) < 3.3 + more;
   }

   /** One block of the hall under the tower: the tower stands on eight piers, a walk goes round them, an apse lies south. */
   private BlockState hall(double a, double b, double h, int dx, int y, int dz) {
      double r = Math.hypot(a, b), f = phi(a, b), up = h - HALL;
      boolean apse = apse(a, b, 0), round = r < HALL_R;
      if (!round && !apse) {
         // the lining
         return up > -2 && up < 11.5 && (r < HALL_R + 1.6 || apse(a, b, 1.6)) ? this.stone(dx, y, dz, h, up > 0 && up < 1) : null;
      }
      if (up > 11.8) {
         return null;
      }
      if (up <= 0) {
         // the floor, in half steps down to the water
         double lowUp = this.h(dx, y + 0.25) - HALL, highUp = this.h(dx, y + 0.75) - HALL;
         if (up < -2.2) {
            return null;
         }
         boolean tread = r < 1.2 || Math.abs(r - 5) < 0.55 || Math.abs(r - 9.6) < 0.5;
         return lowUp <= 0 && highUp > 0 ? (tread ? Blocks.POLISHED_TUFF_SLAB : Blocks.DEEPSLATE_TILE_SLAB).defaultBlockState() : tread ? BAND : grain(dx, y, dz, 4, 7209) > 0.3 ? ROUGH : TILE;
      }
      double pier = Math.abs((f / 45 - 0.5) - Math.round(f / 45 - 0.5)) * Math.PI / 4 * 8.7;
      if (r > IN && r < 9.7) {
         // piers, and pointed arches between them
         double open = 3.415 - pier, arch = arch(open, up, 2.25, 4.2, 3.2);
         if (arch >= 0) {
            boolean ring = arch < 0.8 && up > 4.2;
            return up < 1.1 || up > 4.2 && up <= 5.2 && pier < 1.4 ? BAND : ring ? FRAME : up < 4.2 ? PALE : this.stone(dx, y, dz, h, false);
         }
      } else if (r > IN && !apse) {
         // the walk's vault: lowest at the outer wall, with a rib from every pier
         double vault = 8.2 - 0.5 * Math.pow(Math.max(0, r - 9.7), 1.6), rib = pier < 0.6 ? 0.9 : 0;
         if (up > vault - rib) {
            return rib > 0 ? PALE : BRICK;
         }
         if (r > HALL_R - 1 && pier < 0.9) {
            return up < 1.1 ? BAND : PALE;
         }
      }
      if (apse && (r > HALL_R - 0.6 || r > 9.7)) {
         double arch = arch(Math.abs(a), up, 3.2, 3.6, 3.4);
         if (arch >= 0) {
            return b > -13.2 ? FRAME : BRICK;
         }
         if (b < -12.6 && up <= 1) {
            return this.h(dx, y + 0.25) - HALL <= 1 && this.h(dx, y + 0.75) - HALL > 1 ? Blocks.POLISHED_TUFF_SLAB.defaultBlockState() : BAND;
         }
      }
      BlockState s = this.inside(dx, y, dz);
      if (s != null) {
         return s;
      }
      if (this.beam(a, b, h, dx)) {
         return BEAM;
      }
      return y < this.waterline() ? WATER : AIR;
   }

   /** The first dry height in the hall: water stands level where the leaning floor has gone under. */
   private int waterline() {
      return (int) Math.round(this.worldY(SHORE, HALL));
   }

   // ---- ash inside ----

   /** Ash that ran in through a window: a cone from its source over floor k, `high` at the wall. */
   private void spill(int k, double f, double r, double high, double slope) {
      double t = Math.toRadians(f), sa = r * Math.sin(t), sb = r * Math.cos(t), top = this.worldY(sa, FLOORS[k]) + high, sx = this.worldX(sa, FLOORS[k]);
      for (int dx = -26; dx <= 26; dx++) {
         for (int dz = -16; dz <= 16; dz++) {
            double surface = top - slope * Math.hypot(dx - sx, -dz - sb) + 0.35 * Terrain.noise(dx / 3.0, dz / 3.0, 7210 + k);
            double floor = this.worldY(this.a(dx, this.worldY(0, FLOORS[k])), FLOORS[k]);
            if (surface < floor + 0.15) {
               continue;
            }
            // up from the floor; whatever is built there stays
            for (int y = (int) Math.floor(floor) - 1; y <= surface; y++) {
               BlockState old = this.p.get(dx, y, dz);
               double r2 = Math.hypot(this.a(dx, y), dz), turn = phi(this.a(dx, y), -dz);
               if (old == null || r2 > (k == 5 ? HALL_R : IN + 0.4) || k < 5 && r2 > RING - 0.6 && turn > START - 3 && turn < 150) {
                  continue;
               }
               BlockState under = this.p.get(dx, y - 1, dz);
               if (!old.isAir() || under == null || under.isAir() || under.is(Blocks.WATER) || under.hasProperty(LanternBlock.HANGING)) {
                  continue;
               }
               int eighths = (int) Math.min(8, (surface - y) * 8);
               if (eighths <= 0) {
                  continue;
               }
               if (under.hasProperty(SlabBlock.TYPE) && under.getValue(SlabBlock.TYPE) == SlabType.BOTTOM) {
                  if (eighths < 4) {
                     continue;
                  }
                  this.p.set(dx, y - 1, dz, TILE);
               }
               this.p.set(dx, y, dz, eighths == 8 ? ASH : ash(eighths));
            }
         }
      }
   }

   private void spills() {
      this.spill(2, 0, 7.9, this.land(0, -8) + 1 + this.drift(0, -8) - this.base, 0.46);
      this.spill(2, 205, 7.5, 3.6, 0.62);
      this.spill(3, 0, 8.6, 2.6, 0.5);
      this.spill(3, 215, 7.6, 4.4, 0.62);
      this.spill(4, 238, 7.6, 3, 0.55);
      this.spill(4, 350, 8.6, 1.9, 0.5);
      this.spill(5, 292, 12.6, 5.4, 0.62);
   }

   // ---- the bell ----

   /** The great bell on its side in the hall's shallow water, its mouth to the stair. */
   private void bell() {
      double cx = BELL_X + 1.4, cy = this.waterline() + 1.7, cb = -1.6;
      double yaw = Math.toRadians(-28), tip = Math.toRadians(14); // the mouth looks north, a little west, and up
      double ax = Math.sin(yaw) * Math.cos(tip), ay = Math.sin(tip), ab = Math.cos(yaw) * Math.cos(tip);
      double[] profile = {3.6, 3.1, 2.7, 2.5, 2.4, 2.2, 1.4};
      for (int dx = -9; dx <= 9; dx++) {
         for (int dz = -9; dz <= 9; dz++) {
            for (int y = (int) cy - 5; y <= cy + 6; y++) {
               double x = dx - cx, v = y + 0.5 - cy, b = -dz - cb, t = x * ax + v * ay + b * ab, back = 3 - t;
               if (back < 0 || back >= 6.6) {
                  continue;
               }
               double r = Math.sqrt(Math.max(0, x * x + v * v + b * b - t * t)), at = profile[(int) back] + (profile[Math.min(6, (int) back + 1)] - profile[(int) back]) * (back % 1);
               if (r > at || this.p.get(dx, y, dz) == null) {
                  continue;
               }
               BlockState old = this.p.get(dx, y, dz);
               if (!old.isAir() && !old.is(Blocks.WATER)) {
                  continue;
               }
               if (r > at - 1.05 || back > 5.4) {
                  this.p.set(dx, y, dz, back < 1 || back > 3.4 && back < 4.4 ? BRONZE_LIP : BRONZE);
               } else if (r < 0.9 && back > 1.5) {
                  this.p.set(dx, y, dz, Blocks.POLISHED_BASALT.defaultBlockState());
               }
            }
         }
      }
   }

   // ---- small things ----

   /** The first free block above floor k at an angle and a distance from the middle. */
   private BlockPos stand(int k, double f, double r) {
      double t = Math.toRadians(f), a = r * Math.sin(t), b = r * Math.cos(t);
      int dx = (int) Math.round(this.worldX(a, FLOORS[k])), dz = (int) Math.round(-b), y = (int) Math.floor(this.worldY(a, FLOORS[k])) + 3;
      while (y > this.base - 45 && (this.p.get(dx, y - 1, dz) == null || this.p.get(dx, y - 1, dz).isAir())) {
         y--;
      }
      return new BlockPos(dx, y, dz);
   }

   /** Puts something on the floor, on a whole block. */
   private void put(int k, double f, double r, BlockState... up) {
      BlockPos at = this.stand(k, f, r);
      BlockState under = this.p.get(at.getX(), at.getY() - 1, at.getZ());
      if (under != null && under.hasProperty(SlabBlock.TYPE)) {
         this.p.set(at.getX(), at.getY() - 1, at.getZ(), TILE);
      } else if (under != null && under.hasProperty(net.minecraft.world.level.block.SnowLayerBlock.LAYERS)) {
         at = at.below();
      }
      for (int i = 0; i < up.length; i++) {
         this.p.set(at.getX(), at.getY() + i, at.getZ(), up[i]);
      }
   }

   /** A lantern on a chain from the ceiling over floor k. */
   private void hang(int k, double f, double r, int chain) {
      BlockPos at = this.stand(k, f, r);
      int x = at.getX(), z = at.getZ(), y = at.getY();
      while (y < at.getY() + 14 && this.p.get(x, y, z) != null && this.p.get(x, y, z).isAir()) {
         y++;
      }
      BlockState roof = this.p.get(x, y, z);
      if (roof == null || roof.isAir()) {
         return;
      }
      if (roof.hasProperty(SlabBlock.TYPE)) {
         this.p.set(x, y, z, TILE);
      }
      for (int i = 1; i <= chain; i++) {
         this.p.set(x, y - i, z, CHAIN);
      }
      this.p.set(x, y - chain - 1, z, LAMP.setValue(LanternBlock.HANGING, true));
   }

   private void furnish() {
      BlockState post = Blocks.POLISHED_DEEPSLATE_WALL.defaultBlockState();
      // the rail round each stairwell, with gaps
      for (int k = 1; k < 5; k++) {
         for (int f = 44; f <= 146; f += 17) {
            if (Terrain.hash(f, k, 7211) % 5 != 0) {
               this.put(k, f, RING - 0.75, post);
            }
         }
      }
      BlockState barrel = Blocks.BARREL.defaultBlockState(), planks = Blocks.DARK_OAK_PLANKS.defaultBlockState(), fence = Blocks.DARK_OAK_FENCE.defaultBlockState();
      BlockState step = Blocks.DARK_OAK_SLAB.defaultBlockState();
      // a lamp still burns in the torn floor: at night it shows from the road
      this.put(1, 338, 5.6, SMOOTH, LAMP);
      // the landing by the way in
      this.hang(2, 100, 2.6, 2);
      this.put(2, 332, 6.6, SMOOTH, LAMP);
      this.put(2, 158, 4, planks);
      this.put(2, 150, 3.3, step);
      // the ringers' room
      this.hang(3, 95, 2.4, 2);
      this.hang(3, 330, 6.2, 1);
      this.put(3, 172, 6.6, barrel, barrel);
      this.put(3, 163, 6.7, barrel);
      this.put(3, 112, 3.2, fence, Blocks.DARK_OAK_PRESSURE_PLATE.defaultBlockState());
      this.put(3, 85, 3.6, step);
      // the ringers' tomb, set north to south so it lies level
      this.tomb(4, -3.6, 1.6);
      this.hang(4, 60, 3, 2);
      this.hang(4, 262, 3.6, 2);
      this.hang(4, 178, 5.6, 1);
      this.hang(4, 5, 5.6, 1);
      BlockPos cache = this.stand(4, 166, 6.2);
      this.full(cache.below());
      this.p.chest(cache.getX(), cache.getY(), cache.getZ(), Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.NORTH), "cache");
      // the hall
      for (int f : new int[] {45, 135, 225, 315}) {
         this.hang(5, f, 10.8, 1);
      }
      this.hang(5, 180, 5, 3);
      this.hang(5, 270, 5, 4);
      this.hang(5, 0, 6.2, 2);
      this.hang(5, 90, 10.8, 1);
      this.hang(5, 0, 10.8, 1);
      this.put(5, 169, 14.6, SMOOTH, LAMP);
      this.put(5, 191, 14.6, SMOOTH, LAMP);
      BlockPos vault = this.stand(5, 180, 15);
      this.full(vault.below());
      this.p.chest(vault.getX(), vault.getY(), vault.getZ(), Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.NORTH), "vault");
   }

   /** A stone tomb three blocks long, its middle at a, b on floor k. */
   private void tomb(int k, double a, double b) {
      for (int i = -1; i <= 1; i++) {
         this.put(k, phi(a, b + i), Math.hypot(a, b + i), SMOOTH, (i == 1 ? Blocks.POLISHED_TUFF : Blocks.POLISHED_TUFF_SLAB).defaultBlockState());
      }
   }

   private void full(BlockPos at) {
      if (this.p.get(at.getX(), at.getY(), at.getZ()).hasProperty(SlabBlock.TYPE)) {
         this.p.set(at.getX(), at.getY(), at.getZ(), BAND);
      }
   }

   // ---- what fell outside ----

   /** The fallen turret's axis on the ground, a and b: how far along it a point lies and how far beside. */
   private static double[] along(double x, double b) {
      double ux = Math.cos(Math.toRadians(27)), ub = Math.sin(Math.toRadians(27)), px = x - 13.5, pb = b - 12.5;
      return new double[] {px * ux + pb * ub, px * ub - pb * ux};
   }

   /** The side turret on its side to the north-east, broken in two, its slate cap still on. */
   private void turret() {
      for (int dx = 8; dx <= 38; dx++) {
         for (int dz = -34; dz <= 0; dz++) {
            double[] t = along(dx, -dz);
            double ground = this.land(dx, dz);
            for (int y = this.base - 5; y <= this.base + 9; y++) {
               double s = t[0], w = t[1], v = y + 0.5 - (this.base + 3.7 - 0.08 * s);
               boolean second = s > 10.6;
               if (second) {
                  // the outer half rolled a little out of line
                  w -= 0.6 + 0.04 * (s - 10.6);
                  v += 0.5;
               }
               double r = Math.hypot(w, v), f = Math.toDegrees(Math.atan2(v, w));
               double start = 1.1 * Terrain.noise(f / 38, 1, 7212) + (v > 1 ? 1.4 : 0), gap = 9 + 0.8 * Terrain.noise(f / 34, 5, 7213);
               if (s < start || s > gap && s < gap + 1.6 || s > 25) {
                  continue;
               }
               double shell = s > 17 ? 5 - (s - 17) * 0.6 : Math.abs(s - 4.5) < 0.5 || Math.abs(s - 13) < 0.5 || s > 16 ? 4.55 : 3.9;
               if (r > shell) {
                  continue;
               }
               if (r < Math.min(shell, 3.9) - 1.25 && s < 21) {
                  if (y > ground + 1) {
                     this.p.set(dx, y, dz, v < -0.9 ? ASH : AIR);
                  }
                  continue;
               }
               boolean slit = (Math.abs(s - 6.5) < 1.3 || Math.abs(s - 14.7) < 0.8) && Math.abs(f - 62) < 9 && r > 2;
               if (slit) {
                  this.p.set(dx, y, dz, AIR);
               } else {
                  this.p.set(dx, y, dz, s > 17 ? Math.floorMod((int) s, 3) == 0 ? SMOOTH : TILE : r > 3.95 ? BAND : Math.floorMod((int) s, 4) == 2 ? TILE : BRICK);
               }
            }
         }
      }
   }

   /** Pieces of the crown, thrown the way it leans, sunk in the ash. */
   private void debris() {
      this.chunk(24, -7, 0.6, 20, 24, 3.6, 2.6);
      this.chunk(17.5, -11.5, 0.2, 75, -30, 2.4, 2.2);
      this.chunk(29, 2.5, 0, -35, 38, 2.6, 2.4);
      this.chunk(20.5, 3.5, -0.4, 100, 55, 2, 1.8);
      this.chunk(-12, 16.5, 0.3, 40, 24, 2.6, 2.2);
      this.chunk(11, -20, 0, 150, 40, 2, 1.6);
   }

   /** A slab of wall with a piece of its string line: half as long and high as given, turned, tipped over. */
   private void chunk(double x0, double b0, double up, double yaw, double tip, double half, double high) {
      double cy = Math.cos(Math.toRadians(yaw)), sy = Math.sin(Math.toRadians(yaw)), ct = Math.cos(Math.toRadians(tip)), st = Math.sin(Math.toRadians(tip));
      double ground = this.land((int) x0, (int) -b0) + 1 + up;
      for (int dx = (int) x0 - 6; dx <= x0 + 6; dx++) {
         for (int dz = (int) -b0 - 6; dz <= -b0 + 6; dz++) {
            for (int y = (int) ground - 4; y <= ground + 6; y++) {
               double x = dx - x0, b = -dz - b0, v = y + 0.5 - ground, u = x * cy + b * sy, w = -x * sy + b * cy;
               double n = w * ct - v * st, t = w * st + v * ct, rag = 0.9 * grain(dx, y, dz, 2.4, 7214);
               n += 0.045 * u * u; // it was a round wall
               boolean band = Math.abs(t - 0.6) < 0.55;
               if (Math.abs(u) < half + rag && Math.abs(t) < high + rag && n > -1 && n < (band ? 1.7 : 0.95)) {
                  this.p.set(dx, y, dz, band ? BAND : this.stone(dx, y, dz, t + 40, false));
               }
            }
         }
      }
   }

   // ---- the last touch ----

   /** Takes away what hangs on nothing after the breaks: above the ash everything must hold on to something that stands. */
   private void dropLoose() {
      Set<BlockPos> held = new HashSet<>();
      ArrayDeque<BlockPos> next = new ArrayDeque<>();
      int low = this.base - 2, high = this.base + 44, w = 39;
      for (int dx = -w; dx <= w; dx++) {
         for (int dz = -w; dz <= w; dz++) {
            BlockPos at = new BlockPos(dx, low, dz);
            held.add(at);
            next.add(at);
         }
      }
      while (!next.isEmpty()) {
         BlockPos at = next.poll();
         for (Direction d : Direction.values()) {
            BlockPos to = at.relative(d);
            if (to.getY() > low && to.getY() <= high && Math.abs(to.getX()) <= w && Math.abs(to.getZ()) <= w && this.built(to) && held.add(to)) {
               next.add(to);
            }
         }
      }
      for (int dx = -w; dx <= w; dx++) {
         for (int dz = -w; dz <= w; dz++) {
            for (int y = low + 1; y <= high; y++) {
               BlockPos at = new BlockPos(dx, y, dz);
               if (this.built(at) && !held.contains(at)) {
                  this.p.set(dx, y, dz, AIR);
               }
            }
         }
      }
   }

   private boolean built(BlockPos at) {
      BlockState s = this.p.get(at.getX(), at.getY(), at.getZ());
      return s == null ? at.getY() <= this.p.ground(at.getX(), at.getZ()) : !s.isAir();
   }

   /** Loose ash must lie on something: what would fall is taken away. */
   private void settle() {
      for (int dx = -38; dx <= 38; dx++) {
         for (int dz = -38; dz <= 38; dz++) {
            for (int y = this.base - 44; y <= this.base + 20; y++) {
               BlockState s = this.p.get(dx, y, dz), under = this.p.get(dx, y - 1, dz);
               if (s != null && under != null && under.isAir() && (s.is(ASH.getBlock()) || s.hasProperty(net.minecraft.world.level.block.SnowLayerBlock.LAYERS))) {
                  this.p.set(dx, y, dz, AIR);
               }
            }
         }
      }
   }

   /** Ash lies on every ledge under the open sky, deepest to the west. */
   private void dust() {
      for (int dx = -26; dx <= 38; dx++) {
         for (int dz = -34; dz <= 26; dz++) {
            int y = this.base + 44;
            while (y > this.base - 3 && (this.p.get(dx, y, dz) == null || this.p.get(dx, y, dz).isAir())) {
               y--;
            }
            BlockState s = this.p.get(dx, y, dz);
            if (s == null || !s.isCollisionShapeFullBlock(net.minecraft.world.level.EmptyBlockGetter.INSTANCE, BlockPos.ZERO) || s.is(ASH.getBlock())) {
               continue;
            }
            double n = Terrain.noise(dx / 4.0, dz / 4.0, 7215) + 0.3 - dx * 0.012;
            if (n > 0) {
               this.p.set(dx, y + 1, dz, ash(1 + (int) Math.min(3, n * 4)));
            }
         }
      }
   }
}
