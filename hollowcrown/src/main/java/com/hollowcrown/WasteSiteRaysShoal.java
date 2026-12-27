package com.hollowcrown;

import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;

/**
 * Rays' Shoal, the ground of Vael (docs/overhaul/WASTELAND.md, 5.1): a pool of a river that is gone, filled with ash. Five
 * flat rocks stand out of it, a pier of bleached timber ends in the air, and beside the pier the washers' steps still go
 * down to where the water was. The dry bed comes in from the north-east and leaves to the south-west.
 */
final class WasteSiteRaysShoal extends WasteSite {
   private static final Direction N = Direction.NORTH, E = Direction.EAST, S = Direction.SOUTH, W = Direction.WEST;
   private static final Direction.Axis X = Direction.Axis.X, Y = Direction.Axis.Y, Z = Direction.Axis.Z;
   /** How deep the pool lies under the land, how far it is level, and the planks of the pier over it: where the water stood is a block below them. */
   private static final int DEEP = 6, LEVEL = 33, DECK = 5;
   /** The rocks: x, z, half length, half width, turned by. */
   private static final double[][] ROCKS = {{0, -21, 5.6, 4.4, 0.2}, {-20, -6, 5.0, 4.2, 1.1}, {20, -7, 5.4, 4.0, -0.7}, {-13, 16, 4.6, 4.2, 0.5}, {13, 15, 5.2, 4.3, -0.3}};
   /** Not kept: outside a game the mod's own ash is not there yet when this class is read. */
   private static BlockState pale() {
      BlockState ash = Fill.state(Mat.PALE_ASH);
      return ash.is(Blocks.SNOW) ? Blocks.CALCITE.defaultBlockState() : ash; // the drawing tools have no ash of ours and put a thin layer there
   }

   /** The way of the dry bed through its rim: north-east and south-west. */
   private static final double BED_X = 0.8, BED_Z = -0.6;

   WasteSiteRaysShoal() {
      super("rays-shoal");
   }

   @Override
   Waste.Rank rank() {
      return Waste.Rank.MAJOR;
   }

   private double floor() {
      return this.middle() - DEEP;
   }

   /** A level pool, its banks, dunes on the rim, and two gaps in them where the river came and went. */
   @Override
   double ground(double dx, double dz, double land) {
      double d = Math.hypot(dx, dz), wobble = 1.6 * Math.sin(Math.atan2(dz, dx) * 5 + 1) + 1.1 * Math.sin(Math.atan2(dz, dx) * 9);
      double bank = Terrain.smooth(LEVEL + 1 + wobble * 0.5, this.reach - 2, d);
      double rim = 2.6 * Math.exp(-Math.pow((d - 45 - wobble) / 6.5, 2));
      // the south side stays low: that is the way in, and the pier's bank
      double south = dz > 0 ? Math.exp(-Math.pow(dx / 15, 2)) : 0;
      double top = this.middle() * 0.45 + land * 0.55;
      double h = this.floor() * (1 - bank) + (top + rim * (1 - south)) * bank;
      double across = Math.abs(dx * BED_Z - dz * BED_X), along = dx * BED_X + dz * BED_Z;
      double bed = (1 - Terrain.smooth(5, 12 + 1.7 * Math.max(0, d - 37), across)) * Terrain.smooth(20, 34, Math.abs(along));
      double deep = this.floor() + 0.8 + 0.055 * Math.max(0, d - 34);
      h = h * (1 - bed) + Math.min(h, deep) * bed;
      double back = Terrain.smooth(this.reach + 2, this.reach + 26, d);
      return h * (1 - back) + land * back;
   }

   @Override
   double blend() {
      return 36;
   }

   @Override
   LordGround.Lord lord() {
      return LordGround.Lord.ash("vael", "ava", EntityType.RAVAGER, 27000, 195).at(0, -4, 0);
   }

   // ---------------------------------------------------------------- the blocks

   @Override
   void build(WasteKit k) {
      this.pool(k);
      for (int i = 0; i < ROCKS.length; i++) {
         this.rock(k, i);
      }
      this.bank(k);
      this.pier(k);
      this.steps(k);
      this.stones(k);
      this.washhouse(k);
      this.boat(k);
      this.reeds(k);
      k.drifts(0.7);
   }

   /** The pool's floor: soft ash, drawn into ripples by the wind as the water once drew the sand. */
   private void pool(WasteKit k) {
      for (int x = -this.reach; x <= this.reach; x++) {
         for (int z = -this.reach; z <= this.reach; z++) {
            double d = Math.hypot(x, z);
            if (d > 39) {
               continue;
            }
            int g = k.g(x, z);
            double broad = k.noise(x, z, 17, 1), fine = k.noise(x, z, 5, 2);
            BlockState top = broad + 0.35 * fine > 0.2 ? pale() : broad + 0.5 * fine < -0.42 ? Blocks.GRAVEL.defaultBlockState() : Blocks.LIGHT_GRAY_CONCRETE_POWDER.defaultBlockState();
            k.set(x, g, z, top);
            k.set(x, g - 1, z, Blocks.LIGHT_GRAY_CONCRETE_POWDER);
            k.set(x, g - 2, z, k.worn(Blocks.SANDSTONE, Blocks.SMOOTH_SANDSTONE, Blocks.TUFF));
            // ripples lie across the way the river ran, and bend round
            double s = (x * BED_X + z * BED_Z) * 0.95 + 3.2 * k.noise(x, z, 13, 3) + 0.05 * (x * BED_Z - z * BED_X);
            double r = Math.sin(s) * 1.5 + 1.1 + 0.8 * fine;
            int eighths = (int) Math.floor(r);
            if (d < 36 && eighths > 0) {
               k.set(x, g + 1, z, WasteKit.layers(false, Math.min(3, eighths)));
            } else {
               k.set(x, g + 1, z, WasteKit.AIR);
            }
            k.keep(x, z);
         }
      }
   }

   /** One flat rock: courses of sandstone the water has rounded, a step all round it, bare on top. */
   private void rock(WasteKit k, int n) {
      double[] r = ROCKS[n];
      int cx = (int) r[0], cz = (int) r[1], g = k.g(cx, cz);
      double c = Math.cos(r[4]), s = Math.sin(r[4]);
      for (int x = cx - 8; x <= cx + 8; x++) {
         for (int z = cz - 8; z <= cz + 8; z++) {
            double u = ((x - cx) * c + (z - cz) * s) / r[2], v = (-(x - cx) * s + (z - cz) * c) / r[3], q = Math.pow(Math.pow(Math.abs(u), 2.6) + Math.pow(Math.abs(v), 2.6), 1 / 2.6) + 0.09 * k.noise(x, z, 3.4, 4);
            if (q > 1.24) {
               continue;
            }
            if (q > 1.0) {
               // the step, half under ash
               if (k.chance(x, 1, z) < 0.86) {
                  k.foot(x, z, g, k.worn(Blocks.SANDSTONE, Blocks.SMOOTH_SANDSTONE));
                  k.set(x, g + 1, z, k.chance(x, 2, z) < 0.72 ? WasteKit.slab(k.chance(x, 3, z) < 0.4 ? Blocks.TUFF_SLAB : k.chance(x, 4, z) < 0.5 ? Blocks.SANDSTONE_SLAB : Blocks.SMOOTH_SANDSTONE_SLAB, false) : WasteKit.layers(false, 4));
               }
               continue;
            }
            k.foot(x, z, g, k.worn(Blocks.SANDSTONE, Blocks.TUFF));
            double stain = k.noise(x + n * 31, z, 4.2, 5);
            Block top = stain > 0.42 ? Blocks.TUFF : stain > 0.24 ? Blocks.ANDESITE : stain < -0.3 ? Blocks.SANDSTONE : Blocks.SMOOTH_SANDSTONE;
            k.set(x, g + 1, z, top);
            // dust lies in thin sheets on it, bare where feet and wings have been
            double dust = 2.4 * (q - 0.45) + 1.5 * k.noise(x, z, 5, 14);
            k.set(x, g + 2, z, dust > 0.75 ? WasteKit.layers(false, dust > 1.5 ? 2 : 1) : WasteKit.AIR);
         }
      }
      if (n == 1 || n == 2 || n == 3) {
         // an iron ring's stone and a stump of a mooring post at its outer edge, nothing in the middle
         double out = Math.hypot(cx, cz);
         int px = (int) Math.round(cx + cx / out * 3.2), pz = (int) Math.round(cz + cz / out * 3.2);
         k.set(px, g + 2, pz, WasteKit.log(Blocks.STRIPPED_SPRUCE_LOG, Y));
         if (n != 2) {
            k.set(px, g + 3, pz, Blocks.BIRCH_FENCE);
         }
      }
   }

   /** Ledges of the old bank, each a water's height above the last: the river left its lines on them. */
   private void bank(WasteKit k) {
      for (int x = -this.reach + 1; x < this.reach; x++) {
         for (int z = -this.reach + 1; z < this.reach; z++) {
            double d = Math.hypot(x, z), broad = k.noise(x, z, 15, 6);
            if (d < 37.5 || d > 46.5 || broad < 0.08 || Math.abs(x) < 9 && z > 0) {
               continue;
            }
            int g = k.g(x, z), base = (int) Math.round(this.floor()), over = g - base;
            double edge = Math.min(Math.min(d - 37.5, 46.5 - d) * 0.5, (broad - 0.08) * 7);
            if (over < 1 || edge < 0.25) {
               continue;
            }
            int top = base + (over + 1) / 2 * 2; // courses two high
            top = Math.min(top, g + 1);
            double tone = k.noise(x, z, 7, 15);
            Block pale = tone > 0.38 ? Blocks.SMOOTH_SANDSTONE : tone < -0.35 ? Blocks.ANDESITE : Blocks.TUFF;
            k.foot(x, z, top, (a, y, b) -> ((y - base) % 4 == 2 ? Blocks.SANDSTONE : (y - base) % 4 == 0 ? Blocks.ANDESITE : Blocks.TUFF).defaultBlockState());
            k.set(x, top, z, pale);
            if (top > g && k.chance(x, 5, z) < 0.3 && edge < 0.8) {
               k.set(x, top, z, WasteKit.slab(Blocks.TUFF_SLAB, false));
            } else if (k.noise(x, z, 5, 18) > 0.05) {
               k.set(x, top + 1, z, WasteKit.layers(false, k.noise(x, z, 5, 18) > 0.4 ? 2 : 1));
            }
         }
      }
   }

   /** A post from under the ash up: dark and soft where the river was, bleached above it. */
   private void post(WasteKit k, int x, int z, int top, int water) {
      for (int y = k.g(x, z) - 2; y <= top; y++) {
         k.set(x, y, z, WasteKit.log(y <= water - 2 ? Blocks.SPRUCE_LOG : y <= water ? Blocks.STRIPPED_SPRUCE_LOG : Blocks.STRIPPED_BIRCH_LOG, Y));
      }
   }

   /** From the bank out over the pool, broken in two places; its last frames stand alone. */
   private void pier(WasteKit k) {
      int base = (int) Math.round(this.floor()), deck = base + DECK, water = deck - 1;
      for (int z = 20; z <= 47; z++) {
         boolean gap = z == 31 || z == 32 || z <= 24;
         for (int x = -2; x <= 2; x++) {
            boolean lost = gap || z < 36 && k.chance(x, 7, z) < 0.16 && Math.abs(x) != 2 || z < 28 && x > 0;
            if (!lost && Math.hypot(x, z) < this.reach) {
               int g = k.g(x, z);
               for (int y = Math.max(deck, g); y <= deck + 3; y++) {
                  k.set(x, y, z, WasteKit.AIR);
               }
               boolean beam = Math.abs(x) == 2;
               Block plank = k.noise(x * 3, z, 3, 8) > 0.35 ? Blocks.OAK_PLANKS : Blocks.BIRCH_PLANKS;
               k.set(x, deck, z, beam ? WasteKit.log(Blocks.STRIPPED_BIRCH_LOG, Z) : plank.defaultBlockState());
               if (z > 38 && g < deck - 1) {
                  k.foot(x, z, Math.min(g + 1, deck - 1), k.worn(Blocks.SANDSTONE, Blocks.SMOOTH_SANDSTONE));
               }
               k.keep(x, z);
            }
         }
         if (z % 5 == 1 && z < 46) {
            // a frame: two posts, a beam under the planks
            int high = z == 21 ? deck - 2 : z == 26 ? deck + 1 : z == 41 ? deck + 3 : deck + 1;
            this.post(k, -3, z, high, water);
            this.post(k, 3, z, z == 21 ? deck + 1 : z == 26 ? deck - 1 : high, water);
            if (z > 21) {
               for (int x = -2; x <= 2; x++) {
                  k.set(x, deck - 1, z, WasteKit.log(Blocks.STRIPPED_SPRUCE_LOG, X));
               }
            } else {
               k.set(2, deck, z, WasteKit.log(Blocks.STRIPPED_BIRCH_LOG, X));
            }
         }
      }
      // rails, where they hold
      for (int z = 36; z <= 45; z++) {
         for (int side = -1; side <= 1; side += 2) {
            if (z % 5 != 1 && k.chance(side, 9, z) < 0.62) {
               k.set(side * 3, deck + 1, z, Blocks.BIRCH_FENCE);
               k.set(side * 3, deck, z, WasteKit.slab(Blocks.BIRCH_SLAB, true));
            }
         }
      }
      // the lantern somebody still tends, and its fellow that nobody does
      for (int side = -1; side <= 1; side += 2) {
         k.set(side * 2, deck + 3, 41, WasteKit.log(Blocks.STRIPPED_BIRCH_LOG, X));
         k.set(side * 2, deck + 2, 41, side < 0 ? Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true) : Blocks.CHAIN.defaultBlockState());
      }
      // planks that fell, with their beam, slid into the ash
      k.beam(-1, deck - 1, 33, -1, base + 1, 28, Blocks.STRIPPED_BIRCH_LOG);
      k.beam(1, base + 3, 24, 1, base + 1, 20, Blocks.STRIPPED_BIRCH_LOG);
      k.beam(0, base + 2, 23, 0, base + 1, 21, Blocks.BIRCH_PLANKS);
      for (int[] b : new int[][] {{-2, 30}, {0, 27}, {2, 31}, {4, 22}, {-5, 26}, {-4, 19}}) {
         k.set(b[0], k.g(b[0], b[1]) + 1, b[1], WasteKit.slab(Blocks.BIRCH_SLAB, false));
      }
      // a ladder on the first whole frame, for whoever comes back up
      for (int y = k.g(4, 36) + 1; y <= deck; y++) {
         k.set(4, y, 36, WasteKit.ladder(E));
         k.set(3, y, 36, y > deck - 1 ? WasteKit.log(Blocks.STRIPPED_BIRCH_LOG, Y) : k.p.get(3, y, 36));
      }
      k.set(4, deck + 1, 36, WasteKit.AIR);
      k.set(3, deck + 1, 36, WasteKit.AIR);
   }

   /** The washers' steps on the pier's west side, down to the ash. Under the pier beside them is a place only a child would use. */
   private void steps(WasteKit k) {
      int base = (int) Math.round(this.floor()), deck = base + DECK;
      for (int x = -13; x <= -5; x++) {
         for (int i = 0; i <= DECK; i++) {
            // the lowest step lies at z 34
            int z = 34 + i, y = base + 1 + i;
            boolean broken = k.chance(x, 11, z) < 0.12;
            k.foot(x, z, y - 1, k.worn(Blocks.SANDSTONE, Blocks.SMOOTH_SANDSTONE));
            if (i < DECK) {
               k.set(x, y, z, broken ? WasteKit.slab(Blocks.SMOOTH_SANDSTONE_SLAB, false) : WasteKit.stair(k.noise(x, z, 3, 17) > 0.25 ? Blocks.TUFF_STAIRS : k.noise(x, z, 3, 17) < -0.3 ? Blocks.SANDSTONE_STAIRS : Blocks.SMOOTH_SANDSTONE_STAIRS, S));
            }
            k.clear(x, z, y + 1, y + 4);
            k.keep(x, z);
         }
         for (int z = 40; z <= 43; z++) {
            k.foot(x, z, deck, k.worn(Blocks.CUT_SANDSTONE, Blocks.SMOOTH_SANDSTONE, Blocks.SANDSTONE));
            k.clear(x, z, deck + 1, deck + 4);
            k.keep(x, z);
         }
      }
      for (int side = 0; side < 2; side++) {
         int x = side == 0 ? -14 : -4;
         for (int i = 0; i <= DECK; i++) {
            k.foot(x, 34 + i, base + 1 + i, k.worn(Blocks.CUT_SANDSTONE, Blocks.SANDSTONE));
            if (i == 0 || i == DECK) {
               k.set(x, base + 2 + i, 34 + i, Blocks.SANDSTONE_WALL);
            }
         }
      }
      for (int x = -4; x >= -3 - 1; x--) {
         for (int z = 40; z <= 43; z++) {
            k.foot(x, z, deck, k.worn(Blocks.CUT_SANDSTONE, Blocks.SMOOTH_SANDSTONE));
            k.clear(x, z, deck + 1, deck + 3);
         }
      }
      // under the planks: a floor of boards, a lectern, a chest; the way in is from the ash, low, on the east side
      for (int z = 34; z <= 38; z++) {
         for (int x = -2; x <= 2; x++) {
            k.foot(x, z, base, (a, y, b) -> Blocks.BIRCH_PLANKS.defaultBlockState());
            for (int y = base + 1; y < deck; y++) {
               if (y < deck - 1 || z % 5 != 1) {
                  k.set(x, y, z, WasteKit.AIR);
               }
            }
            k.keep(x, z);
         }
         for (int y = base + 1; y < deck; y++) {
            if (z > 34) {
               k.set(-3, y, z, k.worn(Blocks.BIRCH_PLANKS, Blocks.STRIPPED_BIRCH_LOG));
               if (z != 36) {
                  k.set(3, y, z, k.chance(3, y, z) < 0.3 ? Blocks.BIRCH_FENCE.defaultBlockState() : Blocks.BIRCH_PLANKS.defaultBlockState());
               }
            }
         }
      }
      for (int x = -2; x <= 2; x++) {
         for (int y = base + 1; y < deck; y++) {
            k.set(x, y, 39, k.worn(Blocks.SANDSTONE, Blocks.SMOOTH_SANDSTONE));
         }
      }
      k.set(0, base + 1, 38, Blocks.LECTERN.defaultBlockState().setValue(LecternBlock.FACING, N));
      k.chest(-2, base + 1, 38, N, "cache");
      k.set(2, base + 1, 38, Blocks.BARREL);
      k.set(2, base + 2, 38, Blocks.FLOWER_POT);
      k.set(1, base + 3, 37, Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
      k.set(1, base + 4, 37, WasteKit.log(Blocks.STRIPPED_SPRUCE_LOG, X));
   }

   /** Rows of flat stones cloth was beaten on, and the poles it dried from. */
   private void stones(WasteKit k) {
      for (int i = 0; i < 6; i++) {
         int x = -18 - i * 3, z = 34 - i * 2 - i * i / 3;
         for (int a = 0; a <= 1; a++) {
            for (int b = 0; b <= 2; b++) {
               int g = k.g(x + a, z + b);
               k.foot(x + a, z + b, g, k.worn(Blocks.SMOOTH_SANDSTONE, Blocks.SANDSTONE));
               boolean tilted = i == 2 || i == 4;
               k.set(x + a, g + 1, z + b, tilted ? WasteKit.stair(Blocks.STONE_STAIRS, a == 0 ? E : W) : WasteKit.slab(Blocks.SMOOTH_STONE_SLAB, false));
               k.set(x + a, g + 2, z + b, WasteKit.AIR);
               k.keep(x + a, z + b);
            }
         }
      }
      // drying poles east of the pier: two lines, one still with a rag on it
      int[][] poles = {{8, 42}, {13, 42}, {18, 41}, {23, 39}};
      int[] tops = new int[4];
      for (int i = 0; i < 4; i++) {
         int x = poles[i][0], z = poles[i][1], g = k.g(x, z);
         tops[i] = g + 5 - i / 3;
         for (int y = g - 2; y <= tops[i]; y++) {
            k.set(x, y, z, y <= g ? WasteKit.log(Blocks.STRIPPED_BIRCH_LOG, Y) : Blocks.BIRCH_FENCE.defaultBlockState());
         }
      }
      for (int i = 0; i < 2; i++) {
         for (int x = poles[i][0] + 1; x < poles[i + 1][0]; x++) {
            int y = Math.min(tops[i], tops[i + 1]), z = 42;
            if (i == 1) {
               break;
            }
            k.set(x, y, z, WasteKit.log(Blocks.CHAIN, X));
            if (x == 10 || x == 11) {
               k.set(x, y - 1, z, Blocks.LIGHT_GRAY_WOOL);
               if (x == 10 && y - 3 > k.g(x, z)) {
                  k.set(x, y - 2, z, Blocks.LIGHT_GRAY_WOOL);
               }
            }
         }
      }
   }

   /** The hidden find: the washhouse in the eastern bank, up to its sill in ash, its door towards the pool. */
   private void washhouse(WasteKit k) {
      int cx = 39, cz = -14, f = (int) Math.round(this.floor()) + 1;
      WasteKit.Stuff wall = k.worn(Blocks.CUT_SANDSTONE, Blocks.SANDSTONE, Blocks.TUFF_BRICKS);
      // the dune has come over it from behind
      k.heap(cx + 2, cz, 9, (x, z) -> {
         double d = Math.hypot(Math.max(0, Math.abs(x - cx - 1) - 3), Math.max(0, Math.abs(z - cz) - 4)), west = Terrain.smooth(cx - 7, cx - 3, x);
         return Math.hypot(x, z) > this.reach - 1 ? 0 : Math.max(0, (f + 5.4 - d * 0.95 - k.g((int) x, (int) z)) * west * (1 - Terrain.smooth(4, 8, d)));
      }, WasteKit.of(Blocks.LIGHT_GRAY_CONCRETE_POWDER), false);
      for (int x = cx - 4; x <= cx + 4; x++) {
         for (int z = cz - 4; z <= cz + 4; z++) {
            boolean edge = Math.abs(x - cx) == 4 || Math.abs(z - cz) == 4, corner = Math.abs(x - cx) == 4 && Math.abs(z - cz) == 4;
            k.foot(x, z, f, edge ? wall : k.worn(Blocks.SMOOTH_STONE, Blocks.STONE_BRICKS, Blocks.CRACKED_STONE_BRICKS));
            for (int y = f + 1; y <= f + 4; y++) {
               if (!edge) {
                  k.set(x, y, z, y == f + 4 && x % 3 == 0 ? WasteKit.log(Blocks.STRIPPED_SPRUCE_LOG, X) : WasteKit.AIR);
               } else {
                  k.set(x, y, z, corner ? Blocks.SMOOTH_SANDSTONE.defaultBlockState() : wall.at(x, y, z));
               }
            }
            k.keep(x, z);
            // the roof: flat boards under the dune, broken in over the basin
            int g = k.g(x, z);
            boolean hole = Math.hypot(x - cx + 0.5, z - cz - 1) < 1.8;
            if (hole) {
               for (int y = f + 4; y <= Math.max(g, f + 8); y++) {
                  k.set(x, y, z, WasteKit.AIR);
               }
            } else {
               k.set(x, f + 5, z, Math.abs(x - cx) == 4 && x < cx ? WasteKit.slab(Blocks.SANDSTONE_SLAB, false) : Blocks.SPRUCE_PLANKS.defaultBlockState());
               double over = (x - cx + 1.5) * 0.45 + 0.8 * k.noise(x, z, 4, 16);
               for (int y = f + 6; y <= Math.max(g, f + 9); y++) {
                  k.set(x, y, z, y <= g || y < f + 6 + (int) over ? Blocks.LIGHT_GRAY_CONCRETE_POWDER.defaultBlockState() : y == f + 6 + (int) Math.max(0, over) && over > 0.15 ? WasteKit.layers(false, 1 + (int) ((over - (int) over) * 6)) : WasteKit.AIR);
               }
            }
         }
      }
      // door and way out to the pool
      for (int x = cx - 9; x <= cx - 4; x++) {
         for (int z = cz - 1; z <= cz + 1; z++) {
            if (x > cx - 5 || Math.hypot(x, z) > 33) {
               k.foot(x, z, f, x == cx - 4 ? wall : k.worn(Blocks.SMOOTH_SANDSTONE, Blocks.SANDSTONE));
               k.clear(x, z, f + 1, x == cx - 4 ? f + 3 : f + 6);
               k.keep(x, z);
            }
         }
      }
      for (int z = cz - 1; z <= cz + 1; z++) {
         int x = cx - 5;
         while (x > cx - 10 && (x > cx - 5 || Math.hypot(x, z) > 33)) {
            x--;
         }
         k.set(x, f, z, WasteKit.stair(Blocks.SMOOTH_SANDSTONE_STAIRS, E));
         k.clear(x, z, f + 1, f + 5);
         k.keep(x, z);
      }
      k.set(cx - 4, f + 3, cz - 1, WasteKit.under(Blocks.SANDSTONE_STAIRS, N));
      k.set(cx - 4, f + 3, cz + 1, WasteKit.under(Blocks.SANDSTONE_STAIRS, S));
      // the basin under the hole, ash in it instead of water
      for (int x = cx - 2; x <= cx + 1; x++) {
         for (int z = cz - 1; z <= cz + 2; z++) {
            boolean rim = x == cx - 2 || x == cx + 1 || z == cz - 1 || z == cz + 2;
            k.set(x, f + 1, z, rim ? WasteKit.slab(Blocks.SMOOTH_STONE_SLAB, false) : WasteKit.layers(false, 5));
         }
      }
      k.chest(cx + 3, f + 1, cz - 3, S, "ruin");
      k.set(cx + 3, f + 1, cz + 3, Blocks.CAULDRON);
      k.set(cx + 2, f + 1, cz + 3, Blocks.BARREL);
      k.set(cx - 3, f + 1, cz + 3, Blocks.COMPOSTER);
      k.set(cx + 3, f + 1, cz, Blocks.LOOM.defaultBlockState().setValue(net.minecraft.world.level.block.LoomBlock.FACING, W));
      k.set(cx - 3, f + 4, cz - 3, WasteKit.log(Blocks.STRIPPED_SPRUCE_LOG, X));
      k.set(cx - 3, f + 3, cz - 3, Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
   }

   /** A flat boat on its side by the south-western gap, where the last of the water went. */
   private void boat(WasteKit k) {
      int cx = -27, cz = 14, g = k.g(cx, cz);
      for (int i = -4; i <= 4; i++) {
         int wide = Math.abs(i) == 4 ? 0 : Math.abs(i) == 3 ? 1 : 2, x = cx + i;
         for (int w = -wide; w <= wide; w++) {
            int z = cz + w, lift = w > 0 ? w : 0;
            boolean hole = i == 1 && w == 0 || i == 2 && w == 1;
            k.set(x, g + lift, z, hole ? WasteKit.layers(false, 7) : WasteKit.log(k.chance(x, 13, z) < 0.35 ? Blocks.STRIPPED_OAK_LOG : Blocks.STRIPPED_BIRCH_LOG, X));
            if (lift > 0) {
               for (int y = g; y < g + lift; y++) {
                  k.set(x, y, z, Blocks.LIGHT_GRAY_CONCRETE_POWDER);
               }
            }
            if (w == wide && wide > 0) {
               k.set(x, g + lift + 1, z, WasteKit.slab(Blocks.BIRCH_SLAB, false));
            }
         }
      }
      k.set(cx - 1, g + 1, cz, Blocks.BIRCH_TRAPDOOR.defaultBlockState().setValue(TrapDoorBlock.HALF, Half.BOTTOM));
   }

   /** What is left of the reeds, along the old edge of the water. */
   private void reeds(WasteKit k) {
      for (int x = -40; x <= 40; x++) {
         for (int z = -40; z <= 40; z++) {
            double d = Math.hypot(x, z);
            if (d < 34 || d > 38 || k.noise(x, z, 7, 12) < 0.18 || k.chance(x, 15, z) > 0.4 || z > 28 && x > -16 && x < 10) {
               continue;
            }
            int g = k.g(x, z);
            BlockState there = k.p.get(x, g + 1, z);
            if (there != null && !there.isAir() || k.solid(x, g + 1, z) || k.solid(x, g + 2, z)) {
               continue;
            }
            k.set(x, g, z, Blocks.COARSE_DIRT);
            k.set(x, g + 1, z, Blocks.DEAD_BUSH);
         }
      }
   }

   // ---------------------------------------------------------------- seen from far

   /** The plume its fin draws, up to 340 blocks off; higher and thicker by night. */
   @Override
   void seen(ServerLevel level) {
      Mob lord = LordGround.fight(this).body;
      if (lord == null || !lord.isAlive()) {
         return;
      }
      boolean night = level.isNight();
      ParticleOptions ash = new BlockParticleOption(ParticleTypes.FALLING_DUST, Blocks.WHITE_CONCRETE_POWDER.defaultBlockState());
      for (ServerPlayer p : level.getPlayers(p -> !p.isSpectator() && Math.hypot(p.getX() - this.x, p.getZ() - this.z) < 340)) {
         double far = Math.hypot(p.getX() - lord.getX(), p.getZ() - lord.getZ());
         if (far < 40) {
            continue; // whoever stands by it sees the fin itself
         }
         for (int i = 0; i < (night ? 14 : 9); i++) {
            double up = level.random.nextDouble();
            level.sendParticles(p, ParticleTypes.CAMPFIRE_SIGNAL_SMOKE, true, lord.getX() + up * 5, lord.getY() + 1 + up * (night ? 16 : 10), lord.getZ() + up * 2, 0, 0.35, 0.8, 0.1, 0.07);
         }
         if (night) {
            level.sendParticles(p, ParticleTypes.END_ROD, true, lord.getX(), lord.getY() + 3, lord.getZ(), 6, 0.6, 5, 0.6, 0.01);
         }
         level.sendParticles(p, ash, true, lord.getX(), lord.getY() + 4, lord.getZ(), 12, 2, 3, 2, 0);
      }
   }
}
