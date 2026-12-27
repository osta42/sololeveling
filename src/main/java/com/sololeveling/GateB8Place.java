package com.sololeveling;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.SlabBlock;

/**
 * The ground of the Obsidian Flower: a hill under a black crust, a garden cut into its side, a glasshouse behind it, a cellar below, and the
 * open flower on top. Turns are degrees from the south, going east (arrangement 1: west).
 */
final class GateB8Place {
   /** The heart: how far one can walk in it; the cup of the flower round it: from, to, and how high. */
   static final double HEART = 26.5, CUP = 30.5;
   static final int LOW = -20, GARDEN = -14, HOUSE = -4, CELLAR = -14;
   /** How far out the ground reaches. */
   static final double EDGE = 60;
   /** Where the glasshouse stands: its middle on z, half its width and half its depth. */
   static final int GLASS_Z = -46, GLASS_X = 9, GLASS_D = 5;
   private static final GateB8Place[] BOTH = {new GateB8Place(0), new GateB8Place(1)};
   final int side;

   private GateB8Place(int arrangement) {
      this.side = arrangement == 0 ? 1 : -1;
   }

   static GateB8Place of(int arrangement) {
      return BOTH[arrangement & 1];
   }

   private static double n(int x, int y, int z) {
      return Sculpt.hash(x, y, z);
   }

   private static double soft(double x, double z, double s, int seed) {
      x /= s;
      z /= s;
      int i = (int)Math.floor(x), j = (int)Math.floor(z);
      double u = x - i, w = z - j;
      u = u * u * (3 - 2 * u);
      w = w * w * (3 - 2 * w);
      return (n(i, seed, j) * (1 - u) + n(i + 1, seed, j) * u) * (1 - w) + (n(i, seed, j + 1) * (1 - u) + n(i + 1, seed, j + 1) * u) * w;
   }

   private static Block pick(int x, int y, int z, Block... from) {
      return from[(int)(n(x, y, z) * from.length)];
   }

   // ---------------------------------------------------------------- where things are

   /** Degrees from the south, 0 to 360. */
   double turn(double x, double z) {
      double t = Math.toDegrees(Math.atan2(x * this.side, z));
      return t < 0 ? t + 360 : t;
   }

   double[] at(double turn, double far) {
      double a = Math.toRadians(turn);
      return new double[] {this.side * far * Math.sin(a), far * Math.cos(a)};
   }

   /** The middle of the garden, of the terrace before the glasshouse, of the cellar. */
   double[] garden() {
      double[] p = this.at(70, 45);
      return new double[] {p[0], GARDEN, p[1]};
   }

   double[] terrace() {
      return new double[] {0, HOUSE, -39};
   }

   /** The pot nobody sees: in the cellar, behind the great root. */
   double[] daisy() {
      return new double[] {this.side * -6.5, CELLAR, 5.5};
   }

   private static double ramp(double t, double a, double b, double from, double to) {
      return from + (to - from) * Math.clamp((t - a) / (b - a), 0.0, 1.0);
   }

   /** The way up, in halves of a block: where its middle is at this turn, or NaN where it is not. */
   private double way(double turn, double far) {
      if (turn > 330) {
         turn -= 360;
      }
      if (turn >= -9 && turn < 46) {
         return Math.abs(far - ramp(turn, 0, 46, 53, 47)) < 4 ? Math.round(2 * ramp(turn, 4, 44, LOW, GARDEN)) / 2.0 : Double.NaN;
      }
      if (turn >= 46 && turn <= 94) {
         return far > 35.5 && far < 54 ? GARDEN : Double.NaN;
      }
      if (turn > 94 && turn < 150) {
         return Math.abs(far - 45) < 3.8 ? Math.round(2 * ramp(turn, 98, 146, GARDEN, HOUSE)) / 2.0 : Double.NaN;
      }
      return Double.NaN;
   }

   /** The last steps, from the terrace into the flower. */
   private static double last(double x, double z) {
      return Math.abs(x) <= 3.5 && z > -36 && z <= -25 ? Math.round(2 * ramp(z, -35.5, -27, HOUSE, 0)) / 2.0 : Double.NaN;
   }

   private static boolean terrace(double turn, double far) {
      return turn >= 150 && turn <= 210 && far > 34.5 && far < 55;
   }

   /** Where feet stand here; NaN beyond the edge. */
   double height(int x, int z) {
      if (z > 50 && path(x, z)) {
         return LOW;
      }
      double far = Math.hypot(x, z), turn = this.turn(x, z);
      if (far > EDGE - 2.5 * soft(x, z, 5, 4)) {
         return Double.NaN;
      }
      if (far < HEART) {
         return 0;
      }
      double last = last(x, z);
      if (!Double.isNaN(last)) {
         return last;
      }
      if (far < CUP) {
         // the cup: black teeth of uneven height, eight of them higher
         double leaf = Math.abs(Math.sin(Math.toRadians(turn) * 4));
         return Math.floor(5 + 3 * leaf + 1.6 * n(x, 3, z));
      }
      double way = this.way(turn, far);
      if (!Double.isNaN(way)) {
         return way;
      }
      if (terrace(turn, far)) {
         return HOUSE;
      }
      // the hill itself, in ridges like cooled runs of it
      double ridge = 1.8 * Math.sin(Math.toRadians(turn) * 13 + soft(x, z, 9, 6) * 5), h = -3.5 - 16.5 * smooth((far - CUP) / 20) + ridge * Math.clamp((52 - far) / 10, 0.0, 1.0) + 1.4 * soft(x, z, 3, 7);
      return Math.max(LOW, Math.floor(h));
   }

   private static double smooth(double t) {
      t = Math.clamp(t, 0.0, 1.0);
      return t * t * (3 - 2 * t);
   }

   /** The old garden path, out to where one comes in. */
   private static boolean path(double x, double z) {
      return z > 50 && z < 68.5 - 0.09 * x * x && Math.abs(x + 0.8 * Math.sin(z * 0.3)) < 5.6;
   }

   /** Whether one walks here on purpose: road, garden, terrace, heart. */
   boolean walked(int x, int z) {
      double far = Math.hypot(x, z), turn = this.turn(x, z);
      return far < HEART || path(x, z) || !Double.isNaN(last(x, z)) || far >= CUP && (!Double.isNaN(this.way(turn, far)) || terrace(turn, far));
   }

   boolean safe(double x, double y, double z) {
      double h = this.height((int)Math.floor(x), (int)Math.floor(z));
      return this.walked((int)Math.floor(x), (int)Math.floor(z)) && Math.abs(y - h) < 1.2;
   }

   /** The gap in the cup, in blocks that are shut until both gardens are quiet. */
   static List<BlockPos> door() {
      List<BlockPos> all = new ArrayList<>();
      for (int x = -4; x <= 4; x++) {
         for (int y = -3; y <= 9; y++) {
            all.add(new BlockPos(x, y, -31));
         }
      }
      return all;
   }

   // ---------------------------------------------------------------- building

   void build(FloorCanvas c) {
      this.hill(c);
      this.cellar(c);
      this.beds(c);
      this.glasshouse(c);
      this.rim(c);
   }

   private void hill(FloorCanvas c) {
      int e = (int)EDGE;
      for (int x = -e; x <= e; x++) {
         for (int z = -e; z <= e + 9; z++) {
            double h = this.height(x, z);
            if (Double.isNaN(h)) {
               continue;
            }
            double least = h;
            boolean brink = false;
            for (int i = 0; i < 8; i++) {
               double o = this.height(x + (i % 3 - 1) * (i < 6 ? 1 : 2), z + (i / 3 - 1) * (i < 6 ? 1 : 2));
               if (Double.isNaN(o)) {
                  brink = true;
               } else {
                  least = Math.min(least, o);
               }
            }
            double far = Math.hypot(x, z);
            int top = (int)Math.floor(h) - 1, low = (int)Math.floor(least) - 3;
            if (brink || far > EDGE - 6) {
               low = LOW - 4 - (int)(9 * soft(x, z, 5, 11) * Math.clamp((far - 48) / 8, 0.2, 1.0));
            }
            for (int y = low; y <= top; y++) {
               c.set(x, y, z, y == top ? this.crust(x, z, h, far) : y < LOW - 3 ? pick(x, y, z, Blocks.DEEPSLATE, Blocks.TUFF, Blocks.COBBLED_DEEPSLATE) : this.face(x, y, z, far));
            }
            if (h > Math.floor(h)) {
               c.set(x, top + 1, z, (far < 40 ? Blocks.POLISHED_BLACKSTONE_BRICK_SLAB : n(x, 2, z) > 0.4 ? Blocks.COBBLED_DEEPSLATE_SLAB : Blocks.POLISHED_BLACKSTONE_BRICK_SLAB).defaultBlockState().setValue(SlabBlock.TYPE, net.minecraft.world.level.block.state.properties.SlabType.BOTTOM));
            } else {
               this.scatter(c, x, top + 1, z, far);
            }
         }
      }
   }

   /** What stands out of the side of a step. */
   private Block face(int x, int y, int z, double far) {
      if (far < CUP + 1.5) {
         double t = this.turn(x, z), vein = Math.abs(Math.sin(Math.toRadians(t) * 12 + y * 0.35));
         return vein < 0.09 && y > -6 ? Blocks.MAGMA_BLOCK : pick(x, y, z, Blocks.OBSIDIAN, Blocks.BLACK_CONCRETE, Blocks.OBSIDIAN, Blocks.POLISHED_BLACKSTONE, Blocks.GILDED_BLACKSTONE);
      }
      double w = soft(x + y, z - y, 5, 31);
      return w > 0.86 ? Blocks.MAGMA_BLOCK : w > 0.55 ? pick(x, y, z, Blocks.OBSIDIAN, Blocks.BLACKSTONE, Blocks.OBSIDIAN) : pick(x, y, z, Blocks.BLACKSTONE, Blocks.SMOOTH_BASALT, Blocks.COBBLED_DEEPSLATE);
   }

   private Block crust(int x, int z, double h, double far) {
      if (path(x, z)) {
         double off = Math.abs(x + 0.8 * Math.sin(z * 0.3));
         return off < 1.9 ? pick(x, 1, z, Blocks.STONE_BRICKS, Blocks.MOSSY_STONE_BRICKS, Blocks.CRACKED_STONE_BRICKS, Blocks.MOSSY_COBBLESTONE) : soft(x, z, 4, 5) + (z - 58) * 0.05 > 0.5 ? Blocks.GRASS_BLOCK : pick(x, 1, z, Blocks.COARSE_DIRT, Blocks.TUFF, Blocks.PODZOL);
      }
      double turn = this.turn(x, z);
      if (far < HEART) {
         return this.rose(x, z, far, turn);
      }
      if (!Double.isNaN(last(x, z))) {
         return Math.abs(x) == 3 ? Blocks.CHISELED_POLISHED_BLACKSTONE : Blocks.POLISHED_BLACKSTONE_BRICKS;
      }
      if (far < CUP) {
         return pick(x, 1, z, Blocks.OBSIDIAN, Blocks.CRYING_OBSIDIAN, Blocks.BLACK_CONCRETE, Blocks.OBSIDIAN);
      }
      if (terrace(turn, far)) {
         return Math.floorMod(x, 4) == 0 || Math.floorMod(z, 4) == 0 ? Blocks.DEEPSLATE_TILES : pick(x, 1, z, Blocks.POLISHED_DEEPSLATE, Blocks.POLISHED_DEEPSLATE, Blocks.CRACKED_DEEPSLATE_TILES);
      }
      double way = this.way(turn, far);
      if (!Double.isNaN(way)) {
         if (turn >= 46 && turn <= 94) {
            return pick(x, 1, z, Blocks.COBBLED_DEEPSLATE, Blocks.TUFF, Blocks.DEEPSLATE_BRICKS, Blocks.CRACKED_DEEPSLATE_BRICKS);
         }
         return pick(x, 1, z, Blocks.TUFF_BRICKS, Blocks.TUFF_BRICKS, Blocks.COBBLED_DEEPSLATE, Blocks.POLISHED_TUFF);
      }
      if (far > 50) {
         // at the very edge it is still what it was
         double green = soft(x, z, 6, 41) + (far - 55) * 0.12 + (z > 30 ? 0.18 : 0);
         return green > 0.86 ? Blocks.GRASS_BLOCK : green > 0.7 ? pick(x, 1, z, Blocks.COARSE_DIRT, Blocks.PODZOL) : pick(x, 1, z, Blocks.TUFF, Blocks.BASALT, Blocks.COBBLED_DEEPSLATE, Blocks.SMOOTH_BASALT);
      }
      double w = soft(x, z, 5, 33);
      return w > 0.84 ? Blocks.MAGMA_BLOCK : w > 0.5 ? pick(x, 1, z, Blocks.OBSIDIAN, Blocks.BLACKSTONE) : pick(x, 1, z, Blocks.SMOOTH_BASALT, Blocks.BLACKSTONE, Blocks.TUFF);
   }

   /** The floor of the heart: a flower of eight petals, laid in black glass with seams of copper. */
   private Block rose(int x, int z, double far, double turn) {
      if (far < 2.6) {
         return Blocks.SHROOMLIGHT;
      }
      if (far < 3.8) {
         return Blocks.CHISELED_POLISHED_BLACKSTONE;
      }
      double w = Math.toRadians(turn) * 4, out = 9 + 13 * Math.abs(Math.cos(w)), inner = 5 + 6.5 * Math.abs(Math.sin(w));
      if (Math.abs(far - out) < 0.62 || Math.abs(far - inner) < 0.55 && far > 4) {
         return Blocks.WAXED_CUT_COPPER;
      }
      if (far > out) {
         return pick(x, 1, z, Blocks.POLISHED_BLACKSTONE, Blocks.POLISHED_BLACKSTONE, Blocks.POLISHED_BLACKSTONE_BRICKS);
      }
      return far < inner ? pick(x, 1, z, Blocks.OBSIDIAN, Blocks.CRYING_OBSIDIAN, Blocks.OBSIDIAN, Blocks.OBSIDIAN) : pick(x, 1, z, Blocks.OBSIDIAN, Blocks.BLACK_CONCRETE, Blocks.OBSIDIAN);
   }

   private void scatter(FloorCanvas c, int x, int y, int z, double far) {
      if (path(x, z)) {
         if (Math.abs(x) > 2 && n(x, 9, z) > 0.62) {
            c.set(x, y, z, n(x, 9, z) > 0.93 ? Blocks.OXEYE_DAISY : n(x, 9, z) > 0.88 ? Blocks.POPPY : this.crust(x, z, 0, far) == Blocks.GRASS_BLOCK ? Blocks.SHORT_GRASS : Blocks.DEAD_BUSH);
         }
         return;
      }
      if (far < CUP || this.walked(x, z)) {
         return;
      }
      double r = n(x, 9, z);
      boolean green = far > 50 && this.crust(x, z, 0, far) == Blocks.GRASS_BLOCK;
      if (green) {
         if (r > 0.6) {
            c.set(x, y, z, r > 0.94 ? Blocks.OXEYE_DAISY : r > 0.9 ? Blocks.POPPY : Blocks.SHORT_GRASS);
         }
      } else if (r > 0.965 && far < 50) {
         c.set(x, y, z, Blocks.POLISHED_BLACKSTONE_WALL);
         if (r > 0.985) {
            c.set(x, y + 1, z, Blocks.POINTED_DRIPSTONE);
         }
      } else if (far > 50 && r > 0.97) {
         c.set(x, y, z, Blocks.DEAD_BUSH);
      }
   }

   /** Under the heart: a round cellar with one great root, a way in from the garden and one up to the terrace. */
   private void cellar(FloorCanvas c) {
      double a = 70, b = 160;
      for (int pass = 0; pass < 2; pass++) {
         for (int x = -13; x <= 13; x++) {
            for (int z = -13; z <= 13; z++) {
               double d = Math.hypot(x, z), roof = CELLAR + 3.4 + 4.6 * Math.sqrt(Math.max(0, 1 - d * d / 121));
               for (int y = CELLAR - 2; y <= -4; y++) {
                  boolean in = d < 11 && y >= CELLAR && y < roof, wall = d < 12.6 && y < roof + 1.6;
                  if (pass == 0 && wall && !in) {
                     c.set(x, y, z, y < CELLAR ? (n(x, 4, z) > 0.75 ? Blocks.ROOTED_DIRT : pick(x, 1, z, Blocks.PACKED_MUD, Blocks.COARSE_DIRT, Blocks.PACKED_MUD)) : pick(x, y, z, Blocks.ROOTED_DIRT, Blocks.DIRT, Blocks.ROOTED_DIRT, Blocks.MUDDY_MANGROVE_ROOTS));
                  } else if (pass == 1 && in) {
                     c.air(x, y, z);
                  }
               }
            }
         }
         this.tunnel(c, pass, a, 10, 37, CELLAR, GARDEN);
         this.tunnel(c, pass, b, 10, 36.5, CELLAR, HOUSE);
      }
      // shelves of jars and onions in nets, lamps, the root that everything above hangs from
      for (int i = 0; i < 18; i++) {
         double t = i * 20 + 6;
         if (Math.abs(t - a) < 24 || Math.abs(t - b) < 24) {
            continue;
         }
         double[] p = this.at(t, 9.6);
         int x = (int)Math.round(p[0]), z = (int)Math.round(p[1]);
         if (Math.hypot(x - this.daisy()[0], z - this.daisy()[2]) < 3) {
            continue;
         }
         c.set(x, CELLAR, z, i % 3 == 0 ? Blocks.BARREL : i % 3 == 1 ? Blocks.COMPOSTER : Blocks.HAY_BLOCK);
         if (i % 2 == 0) {
            c.set(x, CELLAR + 1, z, i % 4 == 0 ? Blocks.LANTERN : Blocks.DECORATED_POT);
         }
      }
      for (int y = CELLAR; y <= -5; y++) {
         double w = 1.2 + Math.max(0, (y + 9) * 0.5) + (y == CELLAR ? 0.8 : 0);
         for (int x = -4; x <= 4; x++) {
            for (int z = -4; z <= 4; z++) {
               if (Math.hypot(x, z) < w + 0.5 * n(x, y, z)) {
                  c.set(x, y, z, n(x, y + 40, z) > 0.86 ? Blocks.SHROOMLIGHT : Blocks.MUDDY_MANGROVE_ROOTS);
               }
            }
         }
      }
      for (int i = 0; i < 6; i++) {
         double[] p = this.at(i * 60 + 20, 7);
         int x = (int)Math.round(p[0]), z = (int)Math.round(p[1]), y = CELLAR + 6;
         while (y < -4 && c.empty(x, y, z)) {
            y++;
         }
         c.set(x, y - 1, z, Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
      }
   }

   private void tunnel(FloorCanvas c, int pass, double turn, double from, double to, double low, double high) {
      double[] d = this.at(turn, 1);
      int e = (int)to + 3;
      for (int x = -e; x <= e; x++) {
         for (int z = -e; z <= e; z++) {
            double along = x * d[0] + z * d[1], off = Math.abs(x * d[1] - z * d[0]);
            if (along < from || along > to || off > 3.6) {
               continue;
            }
            double feet = Math.round(2 * ramp(along, from + 2, to - 3.5, low, high)) / 2.0;
            int floor = (int)Math.floor(feet) - 1, roof = floor + (off < 1.2 ? 5 : 4);
            for (int y = floor - 1; y <= roof + 1; y++) {
               boolean in = off < 2.3 && y > floor && y < roof;
               if (pass == 0) {
                  boolean out = Math.hypot(x, z) > CUP + 1 && y >= this.height(x, z);
                  if (!in && !out && (Math.hypot(x, z) > 11 || y <= floor)) {
                     c.set(x, y, z, y == floor && off < 2.3 ? pick(x, 1, z, Blocks.PACKED_MUD, Blocks.COARSE_DIRT) : pick(x, y, z, Blocks.ROOTED_DIRT, Blocks.DIRT, Blocks.TUFF, Blocks.ROOTED_DIRT));
                  }
               } else if (in) {
                  if (y == floor + 1 && feet > Math.floor(feet)) {
                     c.set(x, y, z, Blocks.MUD_BRICK_SLAB);
                  } else {
                     c.air(x, y, z);
                  }
               }
            }
            if (pass == 1 && off < 0.6 && Math.floorMod((int)Math.round(along), 7) == 3 && along < to - 3) {
               c.set(x, roof - 1, z, Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
            }
         }
      }
      // a door frame where it comes out
      for (int k = -1; k <= 1; k += 2) {
         int x = (int)Math.round(d[0] * to + d[1] * 3 * k), z = (int)Math.round(d[1] * to - d[0] * 3 * k);
         for (int y = 0; y < 4; y++) {
            c.set(x, (int)high + y, z, Blocks.STRIPPED_DARK_OAK_LOG);
         }
         c.set(x, (int)high + 4, z, Blocks.LANTERN);
      }
   }

   /** The kitchen garden: beds edged in tile, with rows of what the crust left, a shed, cold frames. */
   private void beds(FloorCanvas c) {
      for (int x = -56; x <= 56; x++) {
         for (int z = -56; z <= 56; z++) {
            double far = Math.hypot(x, z), turn = this.turn(x, z);
            if (turn < 48 || turn > 92 || far < 37.5 || far > 53) {
               continue;
            }
            // three rings of beds with paths between and a way straight through
            double ring = far < 41 ? 0 : far > 49.4 ? 2 : 1;
            boolean bed = (far < 41 && far > 38.4 || far > 49.4 && far < 52) && Math.abs(turn - 70) > 4.5 && Math.floorMod((int)Math.floor(turn), 11) > 2;
            if (!bed) {
               continue;
            }
            boolean rim = ring == 0 ? far > 40.2 : far < 50.2;
            c.set(x, GARDEN - 1, z, Blocks.SOUL_SOIL);
            if (rim) {
               c.set(x, GARDEN, z, Blocks.DEEPSLATE_TILE_SLAB);
            } else if (n(x, 5, z) > 0.5) {
               c.set(x, GARDEN, z, n(x, 6, z) > 0.8 ? Blocks.COBWEB : n(x, 6, z) > 0.4 ? Blocks.BLACK_CANDLE : Blocks.DEAD_BUSH);
            }
         }
      }
      // the wall of the garden towards the drop
      for (int i = 0; i < 260; i++) {
         double t = 47 + i * 47 / 260.0;
         double[] p = this.at(t, 53.6);
         int x = (int)Math.round(p[0]), z = (int)Math.round(p[1]);
         if (Double.isNaN(this.height(x, z)) || n(x, 8, z) < 0.12) {
            continue;
         }
         c.set(x, GARDEN - 1, z, Blocks.COBBLED_DEEPSLATE);
         c.set(x, GARDEN, z, pick(x, 2, z, Blocks.DEEPSLATE_BRICKS, Blocks.COBBLED_DEEPSLATE, Blocks.TUFF_BRICKS));
         c.set(x, GARDEN + 1, z, i % 31 == 0 ? Blocks.SOUL_LANTERN : Blocks.DEEPSLATE_BRICK_SLAB);
      }
      // the shed, half taken by the flow
      double[] s = this.at(84, 40);
      int sx = (int)Math.round(s[0]), sz = (int)Math.round(s[1]);
      for (int x = -3; x <= 3; x++) {
         for (int z = -2; z <= 2; z++) {
            boolean wall = Math.abs(x) == 3 || Math.abs(z) == 2, post = Math.abs(x) == 3 && Math.abs(z) == 2, way = z == 2 && Math.abs(x) < 2;
            c.set(sx + x, GARDEN - 1, sz + z, Blocks.DARK_OAK_PLANKS);
            for (int y = 0; y < 4; y++) {
               if (wall && !(way && y < 3)) {
                  c.set(sx + x, GARDEN + y, sz + z, post ? Blocks.STRIPPED_DARK_OAK_LOG : y == 2 && z != 2 && Math.abs(x) % 2 == 0 ? Blocks.GLASS : Blocks.SPRUCE_PLANKS);
               } else {
                  c.air(sx + x, GARDEN + y, sz + z);
               }
            }
            c.set(sx + x, GARDEN + 4, sz + z, x < 0 ? Blocks.OBSIDIAN : Blocks.DARK_OAK_PLANKS);
            if (x < 1) {
               c.set(sx + x, GARDEN + 5, sz + z, pick(x, 5, z, Blocks.OBSIDIAN, Blocks.BLACKSTONE, Blocks.MAGMA_BLOCK));
            }
         }
      }
      c.set(sx - 2, GARDEN, sz - 1, Blocks.BARREL);
      c.set(sx + 2, GARDEN, sz - 1, Blocks.CRAFTING_TABLE);
      c.set(sx + 2, GARDEN + 1, sz - 1, Blocks.LANTERN);
   }

   /** The glasshouse: white iron and glass, every pane whole, and a petal of the flower leaning on it. */
   private void glasshouse(FloorCanvas c) {
      for (int x = -GLASS_X; x <= GLASS_X; x++) {
         for (int z = -GLASS_D; z <= GLASS_D; z++) {
            int zz = GLASS_Z + z;
            boolean end = Math.abs(x) == GLASS_X, front = Math.abs(z) == GLASS_D, rib = Math.floorMod(x, 3) == 0;
            boolean door = z == GLASS_D && Math.abs(x) <= 1 || z == GLASS_D && Math.abs(Math.abs(x) - 6) <= 1;
            int roof = HOUSE + 5 + (int)(3.6 * Math.sqrt(Math.max(0, 1 - z * z / 26.0)));
            c.set(x, HOUSE - 1, zz, Math.abs(z) <= 1 || Math.abs(x) <= 1 ? (x + zz & 1) == 0 ? Blocks.POLISHED_DIORITE : Blocks.POLISHED_DEEPSLATE : end || front ? Blocks.SMOOTH_QUARTZ : Blocks.MOSS_BLOCK);
            if (end || front) {
               for (int y = HOUSE; y <= (front ? HOUSE + 5 : roof); y++) {
                  if (door && y < HOUSE + 4) {
                     continue;
                  }
                  c.set(x, y, zz, y == HOUSE || rib && front || end && Math.abs(z) % 5 == 0 ? Blocks.SMOOTH_QUARTZ : y == HOUSE + 4 ? Blocks.QUARTZ_BRICKS : Blocks.GLASS);
               }
            }
            c.set(x, roof, zz, rib || end || z == 0 ? Blocks.SMOOTH_QUARTZ : Blocks.GLASS);
            // inside it is still summer
            boolean plot = Math.abs(z) > 1 && Math.abs(z) < GLASS_D && Math.abs(x) > 1 && Math.abs(x) < GLASS_X && !(z > 0 && Math.abs(Math.abs(x) - 6) <= 1);
            if (plot) {
               double r = n(x, 14, z);
               if (Math.abs(z) == 4) {
                  c.set(x, HOUSE, zz, r > 0.5 ? Blocks.FLOWERING_AZALEA_LEAVES : Blocks.AZALEA_LEAVES);
                  if (r > 0.7) {
                     c.set(x, HOUSE + 1, zz, Blocks.FLOWERING_AZALEA_LEAVES);
                  }
               } else if (r > 0.25) {
                  c.set(x, HOUSE, zz, pick(x, 15, z, Blocks.POPPY, Blocks.OXEYE_DAISY, Blocks.CORNFLOWER, Blocks.ALLIUM, Blocks.FERN, Blocks.PINK_TULIP, Blocks.ORANGE_TULIP));
               }
            }
         }
      }
      for (int x = -6; x <= 6; x += 6) {
         c.set(x, HOUSE + 7, GLASS_Z, Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
      }
      // pots along the terrace
      for (int s = -1; s <= 1; s += 2) {
         for (int i = 0; i < 3; i++) {
            c.set(s * (6 + i * 5), HOUSE, -37 + i, i == 1 ? Blocks.POTTED_AZALEA : Blocks.DECORATED_POT);
         }
         c.set(s * 5, HOUSE, -36, Blocks.POLISHED_BLACKSTONE_WALL);
         c.set(s * 5, HOUSE + 1, -36, Blocks.LANTERN);
      }
   }

   /** A kerb along the road where it falls away, and lamps on it. */
   private void rim(FloorCanvas c) {
      for (int k = -1; k <= 1; k += 2) {
         for (int y = 0; y < 5; y++) {
            c.set(4 * k, LOW + y, 58, y == 4 ? Blocks.STONE_BRICK_SLAB : Blocks.STONE_BRICKS);
         }
         c.set(3 * k, LOW + 3, 58, Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
      }
      for (int x = -3; x <= 3; x++) {
         c.set(x, LOW + 4, 58, Blocks.DARK_OAK_FENCE);
         c.set(x, LOW + 5, 58, n(x, 2, 2) > 0.45 ? Blocks.FLOWERING_AZALEA_LEAVES : Blocks.AZALEA_LEAVES);
      }
      for (int i = 0; i < 700; i++) {
         double t = i < 300 ? 5 + i * 42 / 300.0 : 96 + (i - 300) * 53 / 400.0, far = i < 300 ? ramp(t, 0, 46, 53, 47) + 4.4 : 49.3;
         double[] p = this.at(t, far);
         int x = (int)Math.round(p[0]), z = (int)Math.round(p[1]);
         double h = this.height(x, z);
         double road = Math.floor(this.way(t, far - 1));
         if (Double.isNaN(h) || this.walked(x, z) || h > road) {
            continue;
         }
         for (int y = (int)h; y <= road; y++) {
            c.set(x, y, z, y == (int)road ? (i % 45 == 0 ? Blocks.POLISHED_BLACKSTONE_BRICKS : Blocks.POLISHED_BLACKSTONE_WALL) : pick(x, y, z, Blocks.TUFF_BRICKS, Blocks.COBBLED_DEEPSLATE));
         }
         if (i % 45 == 0) {
            c.set(x, (int)road + 1, z, Blocks.LANTERN);
         }
      }
   }

   // ---------------------------------------------------------------- what it was

   /** For the ending: what is under the crust in this column, block by block: only faces that can be seen. */
   void green(int x, int z, java.util.function.BiConsumer<BlockPos, Block> set) {
      double h = this.height(x, z);
      if (Double.isNaN(h)) {
         return;
      }
      double far = Math.hypot(x, z), least = h, last = last(x, z);
      if (far >= CUP && this.walked(x, z) || !Double.isNaN(last)) {
         return;
      }
      for (int i = 0; i < 4; i++) {
         double o = this.height(x + (i == 0 ? 1 : i == 1 ? -1 : 0), z + (i == 2 ? 1 : i == 3 ? -1 : 0));
         least = Double.isNaN(o) ? least : Math.min(least, o);
      }
      int top = (int)Math.floor(h) - 1;
      for (int y = (int)Math.floor(least) - 1; y < top; y++) {
         set.accept(new BlockPos(x, y, z), n(x, y, z) > 0.3 ? Blocks.MOSS_BLOCK : Blocks.ROOTED_DIRT);
      }
      set.accept(new BlockPos(x, top, z), Blocks.GRASS_BLOCK);
      double r = n(x, 77, z);
      if (r > 0.62) {
         set.accept(new BlockPos(x, top + 1, z), r > 0.95 ? Blocks.OXEYE_DAISY : r > 0.92 ? Blocks.POPPY : r > 0.90 ? Blocks.CORNFLOWER : Blocks.SHORT_GRASS);
      } else if (far > CUP) {
         set.accept(new BlockPos(x, top + 1, z), Blocks.AIR);
      }
   }
}
