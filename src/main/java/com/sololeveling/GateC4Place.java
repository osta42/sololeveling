package com.sololeveling;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.SlabType;

/** The steppe: flat where hunters go, low hills at its rim, and the herd's six roads across it from edge to edge. */
final class GateC4Place {
   /** The middle of the round, and how far the land, the unseen wall and the flat part reach from it. */
   static final double MID = -2, LAND = 56, RIM = 50.5, FLAT = 43;
   /** Half a road's width. */
   static final double HALF = 3;

   /** One road: along x at this z, or along z at this x. */
   record Road(boolean row, double at) {
      /** How far a place is from its middle line. */
      double off(double x, double z) {
         return Math.abs((this.row ? z : x) - this.at);
      }
   }

   record Area(double x, double z, double r) {
   }

   private static final GateC4Place[] BOTH = {new GateC4Place(0), new GateC4Place(1)};
   final int arrangement;
   /** The three of the Drover's ground from north to south, the two that cross them, and the one between way in and areas. */
   final Road[] roads;
   final Area first, second, camp, stones;
   /** Bells: x, z, the road they call. */
   final double[][] bells;
   /** Tents: x, z, where the door looks (0 south, 1 west, 2 north, 3 east). Wagons that stand: x, z, turn. */
   final int[][] tents;
   final double[][] wagons;
   /** The tipped wagon. */
   final double[] tipped;

   private GateC4Place(int arrangement) {
      this.arrangement = arrangement;
      boolean one = arrangement == 1;
      this.roads = new Road[] {new Road(true, -32), new Road(true, -20), new Road(true, -8), new Road(false, -12), new Road(false, 12), new Road(true, one ? 6 : 29)};
      this.camp = one ? new Area(-27, 6, 12.5) : new Area(-26, 12, 11);
      this.stones = one ? new Area(27, 22, 11) : new Area(27, 8, 11);
      this.first = one ? this.stones : this.camp;
      this.second = one ? this.camp : this.stones;
      this.bells = one ? new double[][] {{-4, -28, 0}, {-7, -16, 1}, {4, -4, 2}, {-16, -26, 3}, {16, -14, 4}, {-17, 10, 5}, {16, 24, 4}, {19, 10, 5}}
         : new double[][] {{-4, -28, 0}, {-7, -16, 1}, {4, -4, 2}, {-16, -26, 3}, {16, -14, 4}, {-6, 25, 5}, {-16, 19, 3}, {-28, 25, 5}};
      this.tents = one ? new int[][] {{-34, 15, 2}, {-22, 16, 2}, {-33, -2, 0}} : new int[][] {{-35, 5, 3}, {-34, 19, 3}, {-22, 2, 0}};
      this.wagons = one ? new double[][] {{-23, -1.5, 75}, {-40, 12, 20}} : new double[][] {{-19, 11, 12}, {-27, 21, 80}};
      this.tipped = new double[] {one ? 36 : -36, -26};
   }

   static GateC4Place of(int arrangement) {
      return BOTH[arrangement & 1];
   }

   // ---------------------------------------------------------------- where things are

   static double far(double x, double z) {
      return Math.hypot(x, z - MID);
   }

   /** The road this place lies on, or -1. */
   int on(double x, double z, double wider) {
      for (int i = 0; i < this.roads.length; i++) {
         if (this.roads[i].off(x, z) < HALF + wider) {
            return i;
         }
      }
      return -1;
   }

   int nearest(double x, double z) {
      int best = 0;
      for (int i = 1; i < this.roads.length; i++) {
         if (this.roads[i].off(x, z) < this.roads[best].off(x, z)) {
            best = i;
         }
      }
      return best;
   }

   /** The top block's height: -1 where it is flat. */
   int land(int x, int z) {
      double d = far(x, z) - FLAT - 3 * noise(x, z, 9, 2);
      if (d <= 0) {
         return -1;
      }
      double road = 99;
      for (Road one : this.roads) {
         road = Math.min(road, one.off(x, z));
      }
      double cut = Math.clamp((road - HALF - 0.6) / 4, 0.0, 1.0);
      // and flat where hunters come in
      double door = Math.max(0, (Math.hypot(x, z - 42) - 5) * 0.6);
      return -1 + (int)Math.floor(Math.min(door, Math.min(6.5, d * (0.35 + 0.5 * noise(x, z, 12, 3))) * cut));
   }

   boolean safe(double x, double y, double z) {
      return y > -0.6 && far(x, z) < RIM - 1.5;
   }

   static double noise(double x, double z, double size, int seed) {
      return GateB3Place.noise(x, z, size, seed);
   }

   static double hash(int a, int b, int c) {
      return GateB3Place.hash(a, b, c);
   }

   // ---------------------------------------------------------------- blocks

   static BlockState slab(Block block, boolean top) {
      return block.defaultBlockState().setValue(SlabBlock.TYPE, top ? SlabType.TOP : SlabType.BOTTOM);
   }

   static BlockState stair(Block block, Direction to) {
      return block.defaultBlockState().setValue(StairBlock.FACING, to);
   }

   static BlockState log(Block block, Direction.Axis axis) {
      return block.defaultBlockState().setValue(RotatedPillarBlock.AXIS, axis);
   }

   void build(FloorCanvas c) {
      this.ground(c);
      for (int[] t : this.tents) {
         tent(c, t[0], t[1], t[2]);
      }
      this.yard(c);
      this.circle(c);
      this.tree(c);
      for (double[] b : this.bells) {
         cairn(c, (int)b[0], (int)Math.floor(b[1]));
      }
      this.grass(c);
      // the storm lets nobody out
      for (int x = -55; x <= 55; x++) {
         for (int z = -57; z <= 53; z++) {
            double d = far(x, z);
            if (d >= RIM && d < RIM + 1.45) {
               int foot = this.land(x, z) + 1;
               for (int y = foot; y < foot + 9; y++) {
                  if (c.empty(x, y, z)) {
                     c.set(x, y, z, Blocks.BARRIER);
                  }
               }
            }
         }
      }
   }

   private void ground(FloorCanvas c) {
      for (int x = -57; x <= 57; x++) {
         for (int z = -59; z <= 55; z++) {
            if (far(x, z) >= LAND + 1.5 * hash(x, z, 1)) {
               continue;
            }
            int top = this.land(x, z), road = this.on(x, z, -0.4 + 0.9 * hash(x, z, 4));
            int low = top;
            for (int[] d : new int[][] {{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
               low = Math.min(low, this.land(x + d[0], z + d[1]));
            }
            boolean edge = far(x, z) > LAND - 2;
            for (int y = edge ? -5 : low - 1; y < top; y++) {
               c.set(x, y, z, y < top - 2 ? Blocks.STONE : Blocks.DIRT);
            }
            c.set(x, top, z, road >= 0 ? this.trodden(x, z, road) : this.turf(x, z));
         }
      }
   }

   private Block turf(int x, int z) {
      double n = noise(x, z, 7, 6), h = hash(x, z, 7);
      return n > 0.80 && h > 0.35 ? Blocks.COARSE_DIRT : n < 0.16 && h > 0.5 ? Blocks.ROOTED_DIRT : Blocks.GRASS_BLOCK;
   }

   /** Two ruts and a worn middle: a road is known from afar by its lines. */
   private Block trodden(int x, int z, int road) {
      double d = this.roads[road].off(x, z), h = hash(x, z, 8), n = noise(x, z, 5, 9);
      if (d > 2.6) {
         return h > 0.55 ? Blocks.COARSE_DIRT : h > 0.25 ? Blocks.ROOTED_DIRT : Blocks.DIRT;
      }
      if (Math.abs(d - 1.6) < 0.7) {
         return n > 0.3 ? Blocks.PACKED_MUD : Blocks.COARSE_DIRT;
      }
      return h > 0.8 ? Blocks.COARSE_DIRT : n > 0.7 ? Blocks.PACKED_MUD : Blocks.DIRT_PATH;
   }

   private void grass(FloorCanvas c) {
      for (int x = -56; x <= 56; x++) {
         for (int z = -58; z <= 54; z++) {
            if (far(x, z) > LAND - 0.5 || Math.hypot(x, z - 42) < 3.6 || this.on(x, z, 0.4) >= 0 || this.indoors(x, z)) {
               continue;
            }
            int y = this.land(x, z) + 1;
            if (!c.empty(x, y, z) || !c.empty(x, y + 1, z) || c.empty(x, y - 1, z)) {
               continue;
            }
            double n = noise(x, z, 8, 11), h = hash(x, z, 12);
            // thin where the fights are, thick out on the steppe
            double open = Math.min(1, Math.max(0, (far(x, z + 18) - 14) / 26.0));
            if (this.near(this.first, x, z) || this.near(this.second, x, z)) {
               open = 0.15;
            }
            // and short where hunters come in and look out over it
            open *= Math.clamp((Math.hypot(x, z - 42) - 9) / 16, 0.0, 1.0);
            if (h < 0.06 + 0.26 * n + 0.22 * open) {
               if (h < 0.17 * n * open && c.empty(x, y + 1, z)) {
                  Block tall = hash(x, z, 13) > 0.86 ? Blocks.LARGE_FERN : Blocks.TALL_GRASS;
                  c.set(x, y, z, tall.defaultBlockState());
                  c.set(x, y + 1, z, tall.defaultBlockState().setValue(DoublePlantBlock.HALF, DoubleBlockHalf.UPPER));
               } else {
                  c.set(x, y, z, hash(x, z, 14) > 0.985 ? Blocks.DEAD_BUSH : hash(x, z, 15) > 0.9 ? Blocks.FERN : Blocks.SHORT_GRASS);
               }
            }
         }
      }
   }

   private boolean indoors(int x, int z) {
      for (int[] t : this.tents) {
         if (Math.hypot(x - t[0], z - t[1]) < 5) {
            return true;
         }
      }
      return false;
   }

   private boolean near(Area a, double x, double z) {
      return Math.hypot(x - a.x, z - a.z) < 6;
   }

   /** A post's foot: a heap of stones of the road. The post, its rags and the bell are carved. */
   private static void cairn(FloorCanvas c, int x, int z) {
      c.set(x, 0, z, Blocks.COBBLESTONE);
      c.set(x, 1, z, Blocks.ANDESITE_WALL);
      Block[] small = {Blocks.COBBLESTONE_SLAB, Blocks.ANDESITE_SLAB, Blocks.STONE_SLAB, Blocks.MOSSY_COBBLESTONE_SLAB};
      int[][] round = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
      for (int i = 0; i < 4; i++) {
         if (hash(x + i, z, 16) > 0.25) {
            c.set(x + round[i][0], 0, z + round[i][1], slab(small[i], false));
         }
      }
   }

   // ---------------------------------------------------------------- the camp

   /** A round felt tent, 7 across. {@code door}: 0 south, 1 west, 2 north, 3 east. */
   private static void tent(FloorCanvas c, int cx, int cz, int door) {
      int dx = door == 1 ? -1 : door == 3 ? 1 : 0, dz = door == 0 ? 1 : door == 2 ? -1 : 0;
      for (int x = -4; x <= 4; x++) {
         for (int z = -4; z <= 4; z++) {
            double d = Math.hypot(x, z);
            boolean way = dx != 0 ? x * dx >= 3 && z == 0 : z * dz >= 3 && x == 0;
            if (d < 3.7) {
               c.set(cx + x, -1, cz + z, d < 2.6 && (x + z & 1) == 0 ? Blocks.BROWN_WOOL : d < 2.6 ? Blocks.ORANGE_WOOL : Blocks.SPRUCE_PLANKS);
            }
            if (d >= 2.9 && d < 3.8) {
               boolean jamb = dx != 0 ? x * dx >= 3 && Math.abs(z) == 1 : z * dz >= 3 && Math.abs(x) == 1;
               for (int y = 0; y < 3; y++) {
                  if (way && y < 2) {
                     continue;
                  }
                  c.set(cx + x, y, cz + z, jamb ? Blocks.STRIPPED_SPRUCE_LOG : way ? Blocks.SPRUCE_PLANKS : y == 1 ? hash(x, z, 17) > 0.5 ? Blocks.ORANGE_TERRACOTTA : Blocks.ORANGE_WOOL : hash(cx + x, y, cz + z) > 0.7 ? Blocks.LIGHT_GRAY_WOOL : Blocks.WHITE_WOOL);
               }
            }
            // the roof: eaves, a cone in steps, a ring for the smoke
            if (d >= 3.5 && d < 4.6) {
               c.put(cx + x, 3, cz + z, Blocks.WHITE_WOOL);
               c.set(cx + x, 3, cz + z, slab(hash(x, z, 18) > 0.4 ? Blocks.SMOOTH_QUARTZ_SLAB : Blocks.BIRCH_SLAB, false));
            }
            if (d >= 2.2 && d < 3.5) {
               c.set(cx + x, 3, cz + z, (Math.abs(x) == 3 || Math.abs(z) == 3) && (x == 0 || z == 0) ? Blocks.STRIPPED_SPRUCE_WOOD : Blocks.WHITE_WOOL);
            }
            if (d >= 1.1 && d < 2.9) {
               if (d >= 2.2) {
                  c.set(cx + x, 4, cz + z, slab(Blocks.SMOOTH_QUARTZ_SLAB, false));
               } else {
                  c.set(cx + x, 4, cz + z, hash(x, z, 19) > 0.6 ? Blocks.LIGHT_GRAY_WOOL : Blocks.WHITE_WOOL);
               }
            }
            if (d >= 0.9 && d < 1.6) {
               c.set(cx + x, 5, cz + z, slab(Blocks.SPRUCE_SLAB, false));
            }
         }
      }
      // inside: a lamp from the ring, a bed, a chest that is not one
      c.set(cx, 4, cz, Blocks.SPRUCE_TRAPDOOR);
      c.set(cx, 3, cz, Blocks.CHAIN);
      c.set(cx, 2, cz, Blocks.LANTERN.defaultBlockState().setValue(net.minecraft.world.level.block.LanternBlock.HANGING, true));
      c.set(cx - 2 * dx - dz, 0, cz - 2 * dz - dx, Blocks.BARREL);
      c.set(cx - 2 * dx + dz, 0, cz - 2 * dz + dx, hash(cx, cz, 20) > 0.5 ? Blocks.LOOM : Blocks.CARTOGRAPHY_TABLE);
      c.set(cx - 2 * dx, 0, cz - 2 * dz, Blocks.RED_CARPET);
      // tent pegs
      for (int i = 0; i < 6; i++) {
         double q = i * 1.047 + 0.5;
         int px = cx + (int)Math.round(Math.cos(q) * 5.4), pz = cz + (int)Math.round(Math.sin(q) * 5.4);
         if (c.empty(px, 0, pz)) {
            c.set(px, 0, pz, Blocks.SPRUCE_FENCE);
         }
      }
   }

   /** Fire, hay, a pen with nothing in it, the loads of the wagons. */
   private void yard(FloorCanvas c) {
      int x = (int)this.camp.x, z = (int)this.camp.z;
      boolean one = this.arrangement == 1;
      int fx = one ? x + 1 : x + 1, fz = one ? z + 7 : z - 3;
      c.set(fx, 0, fz, Blocks.CAMPFIRE.defaultBlockState().setValue(CampfireBlock.SIGNAL_FIRE, false));
      int[][] seats = {{2, 0}, {-2, 1}, {0, 2}};
      for (int[] s : seats) {
         c.set(fx + s[0], 0, fz + s[1], log(Blocks.STRIPPED_SPRUCE_LOG, s[0] == 0 ? Direction.Axis.X : Direction.Axis.Z));
      }
      // the pen
      int px = one ? -42 : -41, pz = one ? -3 : 9, wide = one ? 5 : 4, deep = one ? 4 : 6;
      for (int i = 0; i <= wide; i++) {
         for (int k = 0; k <= deep; k++) {
            if (i == 0 || k == 0 || i == wide || k == deep) {
               if (hash(px + i, pz + k, 21) > 0.12 && !(i == wide && k == 2)) {
                  c.set(px + i, this.land(px + i, pz + k) + 1, pz + k, Blocks.SPRUCE_FENCE);
               }
            }
         }
      }
      int[][] hay = one ? new int[][] {{-28, 15}, {-28, 16}, {-27, 15}, {-38, 0}} : new int[][] {{-28, 6}, {-29, 6}, {-29, 7}, {-24, 22}};
      for (int i = 0; i < hay.length; i++) {
         c.set(hay[i][0], 0, hay[i][1], log(Blocks.HAY_BLOCK, i % 2 == 0 ? Direction.Axis.X : Direction.Axis.Y));
      }
      c.set(hay[0][0], 1, hay[0][1], log(Blocks.HAY_BLOCK, Direction.Axis.Z));
      for (double[] w : this.wagons) {
         under(c, w[0], w[1], w[2]);
      }
      under(c, this.tipped[0], this.tipped[1], 90);
   }

   /** What stands in the way where a wagon is drawn. */
   private static void under(FloorCanvas c, double x, double z, double turn) {
      double a = Math.toRadians(turn);
      for (double t = -1.5; t <= 1.5; t += 0.5) {
         for (double s = -0.6; s <= 0.6; s += 0.6) {
            int bx = (int)Math.floor(x + 0.5 + Math.sin(a) * t + Math.cos(a) * s), bz = (int)Math.floor(z + 0.5 + Math.cos(a) * t - Math.sin(a) * s);
            for (int y = 0; y < 2; y++) {
               if (c.empty(bx, y, bz)) {
                  c.set(bx, y, bz, Sculpt.WALL);
               }
            }
         }
      }
   }

   // ---------------------------------------------------------------- the stones

   private void circle(FloorCanvas c) {
      double x = this.stones.x, z = this.stones.z;
      for (int i = 0; i < 9; i++) {
         double q = i * Math.PI * 2 / 9 + 0.35;
         int sx = (int)Math.round(x + Math.cos(q) * 9.2), sz = (int)Math.round(z + Math.sin(q) * 9.2), high = 3 + (int)(4 * hash(i, 1, 22));
         if (this.on(sx, sz, 1.6) >= 0) {
            continue;
         }
         standing(c, sx, sz, high, Math.abs(Math.cos(q)) > 0.7, i);
      }
      // three that fell, and the rods somebody set between them
      int[][] rods = {{4, 3}, {-4, -2}, {1, -6}, {-3, 5}};
      for (int i = 0; i < rods.length; i++) {
         int rx = (int)x + rods[i][0], rz = (int)z + rods[i][1];
         c.set(rx, -1, rz, i % 2 == 0 ? Blocks.OXIDIZED_COPPER : Blocks.WEATHERED_COPPER);
         c.set(rx, 0, rz, i % 2 == 0 ? Blocks.OXIDIZED_CUT_COPPER_SLAB : Blocks.WEATHERED_CUT_COPPER_SLAB);
         if (i < 2) {
            c.set(rx, 0, rz, Blocks.COBBLED_DEEPSLATE_WALL);
            c.set(rx, 1, rz, Blocks.COBBLED_DEEPSLATE_WALL);
            c.set(rx, 2, rz, Blocks.LIGHTNING_ROD);
         }
      }
      for (int i = 0; i < 4; i++) {
         c.set((int)x - 2 + i, 0, (int)z - 3, i == 0 ? Blocks.MOSSY_COBBLESTONE_SLAB.defaultBlockState() : log(Blocks.POLISHED_BASALT, Direction.Axis.X));
      }
      // stones out on the steppe, one here and one there
      for (int i = 0; i < 40; i++) {
         int sx = (int)((hash(i, 2, 23) - 0.5) * 96), sz = (int)((hash(i, 3, 23) - 0.5) * 96) - 2;
         double d = far(sx, sz);
         if (d < 26 || d > 48 || this.on(sx, sz, 2) >= 0 || Math.abs(sx) < 10 && sz > 26 || Math.hypot(sx - this.camp.x, sz - this.camp.z) < 16 || Math.hypot(sx - x, sz - z) < 13 || Math.hypot(sx - this.tipped[0], sz - this.tipped[1]) < 8) {
            continue;
         }
         int foot = this.land(sx, sz) + 1;
         c.set(sx, foot, sz, Blocks.ANDESITE);
         c.put(sx + 1, foot, sz, Blocks.COBBLESTONE);
         if (hash(i, 4, 23) > 0.5) {
            c.set(sx, foot + 1, sz, Blocks.ANDESITE);
            c.set(sx, foot + 2, sz, slab(Blocks.ANDESITE_SLAB, false));
         }
      }
   }

   /** Two wide, one deep, split from above by lightning. */
   private static void standing(FloorCanvas c, int x, int z, int high, boolean alongZ, int seed) {
      Block[] rock = {Blocks.ANDESITE, Blocks.STONE, Blocks.TUFF, Blocks.COBBLED_DEEPSLATE, Blocks.MOSSY_COBBLESTONE};
      for (int k = 0; k < 2; k++) {
         int bx = x + (alongZ ? 0 : k), bz = z + (alongZ ? k : 0), top = high - (k == seed % 2 ? 0 : 1 + seed % 2);
         for (int y = 0; y < top; y++) {
            c.set(bx, y, bz, rock[(int)(hash(bx + y * 3, bz, 24) * (y == 0 ? 5 : 4))]);
         }
         c.set(bx, top, bz, k == seed % 2 ? stair(Blocks.ANDESITE_STAIRS, alongZ ? Direction.NORTH : Direction.WEST) : slab(Blocks.STONE_SLAB, false));
         if (seed % 3 == 0 && k == 0) {
            c.set(bx, Math.max(0, top - 1), bz, Blocks.SMOOTH_BASALT);
         }
      }
   }

   /** Dark, bare, split to the root, beside the tipped wagon. */
   private void tree(FloorCanvas c) {
      int s = this.arrangement == 1 ? 1 : -1, x = (int)this.tipped[0] + 5 * s, z = (int)this.tipped[1];
      for (int k = -1; k <= 1; k += 2) {
         double px = x, pz = z;
         for (int y = 0; y < 9; y++) {
            px += k * (y < 2 ? 0 : 0.42);
            pz += y > 5 ? 0.3 * k : 0;
            int bx = (int)Math.round(px + (k > 0 ? 0.6 : 0)), bz = (int)Math.round(pz);
            c.set(bx, y, bz, y < 3 ? Blocks.STRIPPED_DARK_OAK_WOOD : Blocks.DARK_OAK_WOOD);
            if (y == 5 || y == 7) {
               for (int i = 1; i <= 3; i++) {
                  c.put(bx + k * i, y + i / 2, bz + (y == 5 ? -1 : 1) * (i / 2), Blocks.DARK_OAK_WOOD);
               }
               c.put(bx + k * 4, y + 2, bz, Blocks.DARK_OAK_FENCE);
            }
         }
      }
   }

   /** The first place near here, going round, where nothing stands up to this height. */
   static boolean clear(GateStage stage, double x, double z, int wide, int high) {
      for (int dx = -wide; dx <= wide; dx++) {
         for (int dz = -wide; dz <= wide; dz++) {
            for (int y = 0; y < high; y++) {
               BlockPos at = stage.middle.offset((int)Math.round(x) + dx, y, (int)Math.round(z) + dz);
               if (!stage.level.getBlockState(at).getCollisionShape(stage.level, at).isEmpty()) {
                  return false;
               }
            }
         }
      }
      return true;
   }
}
