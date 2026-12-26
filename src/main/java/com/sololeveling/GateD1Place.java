package com.sololeveling;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;

/**
 * The Kiln Village, block by block (docs/gates/d1-kiln-village.md, section 3): a pit of banded clay, lanes between cottages and
 * bottle kilns, and the Yard. Two arrangements. Also where everything is: kilns, their heat, who stands where on the steps.
 */
final class GateD1Place {
   /** The Yard: its middle and how wide. */
   static final int CZ = -18, YARD = 19;
   static final int ROOM = 44, NORTH = -47, SOUTH = 42;
   /** What stops up the Yard Gate: x -3 to 3, z 0 to 1, so high. */
   static final int PLUG = 5;

   /** A bottle kiln: its middle, radius and height, and which way its mouth looks. */
   record Kiln(int x, int z, int r, int h, Direction to, boolean yard) {
      /** The middle of the ground its fire bakes. */
      double heatX() {
         return this.x + this.to.getStepX() * (this.r + 4.5);
      }

      double heatZ() {
         return this.z + this.to.getStepZ() * (this.r + 4.5);
      }

      /** Half the width of its mouth, and how high that is. */
      int half() {
         return this.r > 6 ? 2 : 1;
      }

      int mouth() {
         return this.r > 6 ? 5 : 3;
      }

      /** So many blocks out from its middle and so many to the side. */
      double outX(double out, double side) {
         return this.x + this.to.getStepX() * out - this.to.getStepZ() * side;
      }

      double outZ(double out, double side) {
         return this.z + this.to.getStepZ() * out + this.to.getStepX() * side;
      }

      boolean heats(double px, double pz) {
         return Math.hypot(px - this.heatX(), pz - this.heatZ()) <= HEAT;
      }
   }

   /** How wide the heat before a kiln reaches. */
   static final double HEAT = 5.7;

   /** A cottage; the door is in the middle of this side. {@code open} has no door and somebody at home. */
   record House(int x0, int z0, int x1, int z1, Direction door, boolean open) {
   }

   private static final GateD1Place[] MADE = new GateD1Place[2];

   static synchronized GateD1Place of(int arrangement) {
      if (MADE[arrangement] == null) {
         MADE[arrangement] = new GateD1Place(arrangement);
      }
      return MADE[arrangement];
   }

   final int arrangement;
   final List<Kiln> kilns = new ArrayList<>();
   final List<House> houses = new ArrayList<>();
   /** Lit blocks behind bars and windows, and fires: they go out when the place is let end. */
   final List<int[]> glows = new ArrayList<>(), fires = new ArrayList<>(), lamps = new ArrayList<>();
   private final boolean[][] blocked = new boolean[2 * ROOM + 1][SOUTH - NORTH + 1];
   private FloorCanvas c;

   private GateD1Place(int arrangement) {
      this.arrangement = arrangement;
      this.kilns.add(new Kiln(0, -39, 8, 36, Direction.SOUTH, true));
      if (arrangement == 0) {
         this.kilns.add(new Kiln(-17, -8, 5, 21, Direction.EAST, true));
         this.kilns.add(new Kiln(18, -20, 5, 22, Direction.WEST, true));
         this.kilns.add(new Kiln(-21, 18, 5, 21, Direction.EAST, false));
         this.kilns.add(new Kiln(12, 9, 5, 19, Direction.WEST, false));
         this.houses.add(new House(-7, 18, 2, 25, Direction.SOUTH, false));
         this.houses.add(new House(6, 18, 14, 25, Direction.SOUTH, false));
         this.houses.add(new House(-29, 24, -19, 31, Direction.NORTH, true));
         this.houses.add(new House(-29, 4, -21, 11, Direction.EAST, false));
         this.houses.add(new House(20, 4, 28, 11, Direction.SOUTH, false));
         this.houses.add(new House(-16, 4, -9, 11, Direction.SOUTH, false));
      } else {
         this.kilns.add(new Kiln(-18, -20, 5, 22, Direction.EAST, true));
         this.kilns.add(new Kiln(17, -8, 5, 21, Direction.WEST, true));
         this.kilns.add(new Kiln(-8, 17, 5, 21, Direction.WEST, false));
         this.kilns.add(new Kiln(8, 17, 5, 19, Direction.EAST, false));
         this.houses.add(new House(-29, 23, -20, 30, Direction.EAST, false));
         this.houses.add(new House(-29, 4, -22, 11, Direction.SOUTH, false));
         this.houses.add(new House(20, 23, 29, 30, Direction.WEST, true));
         this.houses.add(new House(22, 4, 29, 11, Direction.SOUTH, false));
         this.houses.add(new House(-16, 4, -9, 9, Direction.SOUTH, false));
         this.houses.add(new House(9, 4, 16, 9, Direction.SOUTH, false));
      }
      FloorCanvas own = new FloorCanvas();
      this.build(own);
      for (int x = -ROOM; x <= ROOM; x++) {
         for (int z = NORTH; z <= SOUTH; z++) {
            boolean shut = away(x, z) > 0;
            for (int y = 0; y < 4 && !shut; y++) {
               shut = !own.empty(x, y, z) && !own.exact(x, y, z).is(Blocks.LIGHT);
            }
            this.blocked[x + ROOM][z - NORTH] = shut;
         }
      }
   }

   // ---------------------------------------------------------------- the ground

   /** How far outside all that can be walked on, in blocks; 0 or less inside. */
   static double away(double x, double z) {
      double village = box(x, z, -29, 3, 29, 31), yard = Math.hypot(x, z - CZ) - YARD, gate = box(x, z, -3, -2, 3, 4), cut = box(x, z, -4, 30, 4, 39);
      return Math.min(Math.min(village, yard), Math.min(gate, cut));
   }

   private static double box(double x, double z, double x0, double z0, double x1, double z1) {
      double dx = Math.max(x0 - x, x - x1), dz = Math.max(z0 - z, z - z1);
      return dx > 0 && dz > 0 ? Math.hypot(dx, dz) : Math.max(dx, dz);
   }

   /** The steps of the pit: how high its ground is here. */
   static int high(int x, int z) {
      double d = away(x, z);
      if (d <= 0) {
         return 0;
      }
      if (z >= -4 && z <= 2) {
         // the wall between lanes and Yard
         return d < 3.4 ? 6 : 9;
      }
      if (z >= 40) {
         // behind the way in the land goes up at once: nothing is to be seen past it
         return 6 + 3 * Math.min(2, z - 40);
      }
      double n = z < -4 ? 0.3 * (Sculpt.hash(x / 3, 1, z / 3) - 0.5) : 2.6 * (noise(x, z, 6, 5) - 0.5);
      int most = 12 + 3 * (int)Math.floor(2.4 * noise(x, z, 13, 9));
      return Math.max(3, Math.min(most, 3 * (1 + (int)Math.floor((d + n) / 3.4))));
   }

   static double noise(double x, double z, double size, int seed) {
      x = x / size + 40;
      z = z / size + 40;
      int i = (int)Math.floor(x), j = (int)Math.floor(z);
      double u = x - i, w = z - j;
      u = u * u * (3 - 2 * u);
      w = w * w * (3 - 2 * w);
      return (Sculpt.hash(i, j, seed) * (1 - u) + Sculpt.hash(i + 1, j, seed) * u) * (1 - w) + (Sculpt.hash(i, j + 1, seed) * (1 - u) + Sculpt.hash(i + 1, j + 1, seed) * u) * w;
   }

   /** The layers the pit was dug through: they run on from step to step. */
   private static Block strata(int x, int y, int z) {
      int band = Math.floorMod((int)Math.floor(y + 1.6 * noise(x, z, 12, 8)), 12);
      double p = Sculpt.hash(x, y, z);
      return switch (band) {
         case 0, 1, 2 -> p < 0.12 ? Blocks.GRANITE : Blocks.TERRACOTTA;
         case 3 -> Blocks.WHITE_TERRACOTTA;
         case 4, 5 -> p < 0.15 ? Blocks.TERRACOTTA : Blocks.ORANGE_TERRACOTTA;
         case 6 -> Blocks.LIGHT_GRAY_TERRACOTTA;
         case 7, 8 -> p < 0.2 ? Blocks.PACKED_MUD : Blocks.BROWN_TERRACOTTA;
         case 9 -> Blocks.WHITE_TERRACOTTA;
         case 10 -> Blocks.RED_TERRACOTTA;
         default -> Blocks.PACKED_MUD;
      };
   }

   private Block floor(int x, int z) {
      double wet = noise(x, z, 4.5, 31), p = Sculpt.hash(x, 4, z), r = Math.hypot(x, z - CZ);
      if (r <= 4.3) {
         return r < 1.2 ? Blocks.CHISELED_STONE_BRICKS : r < 2.4 ? Blocks.SMOOTH_STONE : r < 3.4 ? Blocks.POLISHED_ANDESITE : Blocks.STONE_BRICKS;
      }
      if (r > 4.3 && r < 5.4) {
         return p < 0.5 ? Blocks.CLAY : Blocks.MUD;
      }
      for (Kiln kiln : this.kilns) {
         double d = Math.hypot(x - kiln.heatX(), z - kiln.heatZ());
         if (d <= HEAT) {
            return d > HEAT - 1.0 ? Blocks.CUT_RED_SANDSTONE : p < 0.08 ? Blocks.MAGENTA_TERRACOTTA : ((int)d & 1) == 0 ? Blocks.BRICKS : p < 0.2 ? Blocks.RED_TERRACOTTA : Blocks.ORANGE_TERRACOTTA;
         }
      }
      if (wet > 0.74) {
         return Blocks.CLAY;
      }
      if (wet > 0.62) {
         return Blocks.MUD;
      }
      return p < 0.34 ? Blocks.COARSE_DIRT : p < 0.62 ? Blocks.BROWN_TERRACOTTA : p < 0.74 ? Blocks.ROOTED_DIRT : p < 0.86 ? Blocks.PACKED_MUD : Blocks.MUD;
   }

   // ---------------------------------------------------------------- all of it

   synchronized void build(FloorCanvas canvas) {
      this.c = canvas;
      this.glows.clear();
      this.fires.clear();
      this.lamps.clear();
      int[][] top = new int[2 * ROOM + 3][SOUTH - NORTH + 3];
      for (int x = -ROOM - 1; x <= ROOM + 1; x++) {
         for (int z = NORTH - 1; z <= SOUTH + 1; z++) {
            top[x + ROOM + 1][z - NORTH + 1] = high(x, z);
         }
      }
      for (int x = -ROOM; x <= ROOM; x++) {
         for (int z = NORTH; z <= SOUTH; z++) {
            int i = x + ROOM + 1, j = z - NORTH + 1, h = top[i][j];
            if (h == 0) {
               this.c.set(x, -1, z, this.floor(x, z));
               this.c.set(x, -2, z, Blocks.PACKED_MUD);
               continue;
            }
            int low = Math.min(Math.min(top[i - 1][j], top[i + 1][j]), Math.min(top[i][j - 1], top[i][j + 1]));
            for (int y = Math.min(low, h - 1) - 1; y < h; y++) {
               boolean wall = z >= -4 && z <= 2 && away(x, z) < 3.4;
               this.c.set(x, y, z, wall ? Sculpt.hash(x, y, z) < 0.2 ? Blocks.PACKED_MUD : Blocks.MUD_BRICKS : y == h - 1 && Sculpt.hash(x, 9, z) < 0.6 ? Blocks.PACKED_MUD : strata(x, y, z));
            }
         }
      }
      // two old kilns, cold, far up on the rim
      this.bottle(36, -3, 4, 17, 11);
      this.bottle(-37, 17, 4, 15, 9);
      this.gate();
      for (House house : this.houses) {
         this.house(house);
      }
      for (Kiln kiln : this.kilns) {
         this.kiln(kiln);
      }
      this.ware();
      this.light();
      this.c = null;
   }

   /** Posts of mud brick beside the Yard Gate, a pot on each; nothing over it, since the Potter is tall. */
   private void gate() {
      for (int side = -1; side <= 1; side += 2) {
         for (int z = -2; z <= 3; z++) {
            for (int x = 4; x <= 5; x++) {
               this.c.fill(side * x, 0, z, side * x, 7, z, Sculpt.hash(x, 2, z) < 0.25 ? Blocks.BRICKS : Blocks.MUD_BRICKS);
            }
         }
         this.c.fill(side * 4, 8, -1, side * 5, 8, 2, slab(Blocks.MUD_BRICK_SLAB, SlabType.BOTTOM));
         this.c.set(side * 4, 8, 0, Blocks.MUD_BRICKS);
         this.c.set(side * 4, 9, 0, Blocks.DECORATED_POT);
         this.c.set(side * 5, 8, 2, Blocks.MUD_BRICKS);
         this.c.set(side * 5, 9, 2, Blocks.DECORATED_POT);
      }
   }

   /** The cells of the wet clay that stops up the Gate in a purge. */
   static List<int[]> plug() {
      List<int[]> all = new ArrayList<>();
      for (int x = -3; x <= 3; x++) {
         for (int z = 0; z <= 1; z++) {
            for (int y = 0; y < PLUG + (Sculpt.hash(x, 7, z) < 0.4 ? 0 : 1); y++) {
               all.add(new int[] {x, y, z});
            }
         }
      }
      return all;
   }

   // ---------------------------------------------------------------- kilns

   private static final double[][] BOTTLE = {{0, 1}, {0.105, 1.03}, {0.245, 1}, {0.385, 0.87}, {0.525, 0.645}, {0.665, 0.435}, {0.84, 0.34}, {0.945, 0.32}, {1, 0.42}};

   /** How wide a bottle is at this share of its height, as a share of its foot. */
   static double bottle(double t) {
      for (int i = 1; i < BOTTLE.length; i++) {
         if (t <= BOTTLE[i][0]) {
            double k = (t - BOTTLE[i - 1][0]) / (BOTTLE[i][0] - BOTTLE[i - 1][0]);
            return BOTTLE[i - 1][1] + (BOTTLE[i][1] - BOTTLE[i - 1][1]) * k;
         }
      }
      return BOTTLE[BOTTLE.length - 1][1];
   }

   private void bottle(int cx, int cz, int r, int h, int foot) {
      int reach = r + 1;
      for (int y = 0; y < h; y++) {
         double wide = bottle(y / (double)(h - 1)) * r + 0.35;
         boolean hoop = y == Math.round(h * 0.25) || y == Math.round(h * 0.4) || y == Math.round(h * 0.58) || y == Math.round(h * 0.8);
         for (int dx = -reach; dx <= reach; dx++) {
            for (int dz = -reach; dz <= reach; dz++) {
               double d = Math.hypot(dx, dz);
               if (d > wide) {
                  continue;
               }
               if (d > wide - 1.45) {
                  double p = Sculpt.hash(cx + dx, y, cz + dz);
                  this.c.set(cx + dx, foot + y, cz + dz, y == 0 ? Blocks.DEEPSLATE_TILES : hoop ? Blocks.POLISHED_GRANITE : y >= h - 2 ? Blocks.DEEPSLATE_BRICKS
                     : p < 0.17 ? Blocks.MUD_BRICKS : p < 0.27 ? Blocks.GRANITE : p < 0.31 + 0.4 * Math.max(0, y / (double)h - 0.6) ? Blocks.DEEPSLATE_BRICKS : Blocks.BRICKS);
               } else {
                  this.c.air(cx + dx, foot + y, cz + dz);
               }
            }
         }
      }
   }

   private void kiln(Kiln k) {
      this.bottle(k.x, k.z, k.r, k.h, 0);
      int half = k.half(), mouth = k.mouth();
      for (int side = -half - 1; side <= half + 1; side++) {
         int top = mouth + (Math.abs(side) == half ? 0 : half > 1 && Math.abs(side) == 1 ? 1 : half > 1 ? 1 : 1);
         for (int out = k.r - 2; out <= k.r + 1; out++) {
            int x = (int)Math.round(k.outX(out, side)), z = (int)Math.round(k.outZ(out, side));
            for (int y = 0; y <= mouth + 2; y++) {
               boolean in = Math.abs(side) <= half && y < top;
               if (!in) {
                  if (y < mouth + 2 || Math.abs(side) <= half) {
                     this.c.set(x, y, z, out == k.r + 1 && y == top ? Blocks.CHISELED_DEEPSLATE : Sculpt.hash(x, y, z) < 0.3 ? Blocks.DEEPSLATE_BRICKS : Blocks.BRICKS);
                  }
               } else if (out == k.r - 2) {
                  this.c.set(x, y, z, Blocks.SHROOMLIGHT);
                  this.glows.add(new int[] {x, y, z});
               } else if (out == k.r - 1) {
                  this.c.air(x, y, z);
                  if (y == 0) {
                     this.c.set(x, y, z, Blocks.CAMPFIRE);
                     this.fires.add(new int[] {x, y, z});
                  }
               } else if (out == k.r) {
                  this.c.set(x, y, z, Blocks.IRON_BARS);
               } else {
                  this.c.air(x, y, z);
               }
            }
         }
      }
      // the porch would hold a creature: its foot is a step no one stands under
      for (int side = -half; side <= half; side++) {
         int x = (int)Math.round(k.outX(k.r + 1, side)), z = (int)Math.round(k.outZ(k.r + 1, side));
         this.c.set(x, -1, z, Blocks.DEEPSLATE_TILES);
      }
      // smoke: a fire over hay in its neck
      this.c.set(k.x, k.h - 3, k.z, Blocks.HAY_BLOCK);
      this.c.set(k.x, k.h - 2, k.z, Blocks.CAMPFIRE.defaultBlockState().setValue(CampfireBlock.SIGNAL_FIRE, true));
      this.fires.add(new int[] {k.x, k.h - 2, k.z});
      for (Direction d : Direction.Plane.HORIZONTAL) {
         this.c.set(k.x + d.getStepX(), k.h - 3, k.z + d.getStepZ(), Blocks.DEEPSLATE_BRICKS);
      }
      this.lamp(k.outX(k.r + 2.5, 0), 3, k.outZ(k.r + 2.5, 0), 15);
      this.lamp(k.outX(k.r + 6.5, 0), 4, k.outZ(k.r + 6.5, 0), 13);
   }

   private void lamp(double x, int y, double z, int level) {
      int bx = (int)Math.floor(x + 0.5), bz = (int)Math.floor(z + 0.5);
      if (this.c.empty(bx, y, bz)) {
         this.c.set(bx, y, bz, Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL, level));
         this.lamps.add(new int[] {bx, y, bz});
      }
   }

   // ---------------------------------------------------------------- cottages

   private static BlockState slab(Block block, SlabType type) {
      return block.defaultBlockState().setValue(SlabBlock.TYPE, type);
   }

   private static BlockState stair(Block block, Direction up, Half half) {
      return block.defaultBlockState().setValue(StairBlock.FACING, up).setValue(StairBlock.HALF, half);
   }

   private static BlockState log(Direction.Axis axis) {
      return Blocks.STRIPPED_DARK_OAK_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, axis);
   }

   private static Block tile(int x, int y, int z) {
      double p = Sculpt.hash(x, y + 50, z);
      return p < 0.62 ? Blocks.BRICK_STAIRS : p < 0.82 ? Blocks.MUD_BRICK_STAIRS : Blocks.GRANITE_STAIRS;
   }

   private void house(House h) {
      int wall = 4;
      for (int x = h.x0; x <= h.x1; x++) {
         for (int z = h.z0; z <= h.z1; z++) {
            boolean edgeX = x == h.x0 || x == h.x1, edgeZ = z == h.z0 || z == h.z1;
            this.c.set(x, -1, z, h.open ? Sculpt.hash(x, 3, z) < 0.3 ? Blocks.PACKED_MUD : Blocks.DARK_OAK_PLANKS : Blocks.PACKED_MUD);
            for (int y = 0; y <= wall; y++) {
               if (!edgeX && !edgeZ) {
                  this.c.air(x, y, z);
                  continue;
               }
               int along = edgeX ? z - h.z0 : x - h.x0, length = edgeX ? h.z1 - h.z0 : h.x1 - h.x0;
               boolean post = edgeX && edgeZ || along == length || along == 0 || along % 3 == 0 && length - along > 1;
               double p = Sculpt.hash(x, y, z);
               if (y == wall) {
                  this.c.set(x, y, z, log(edgeX && !edgeZ ? Direction.Axis.Z : Direction.Axis.X));
               } else if (post) {
                  this.c.set(x, y, z, log(Direction.Axis.Y));
               } else {
                  this.c.set(x, y, z, y == 0 ? Blocks.MUD_BRICKS : p < 0.16 ? Blocks.CALCITE : p < 0.24 ? Blocks.PACKED_MUD : Blocks.WHITE_TERRACOTTA);
               }
            }
         }
      }
      this.door(h);
      this.windows(h);
      // the roof: its ridge the long way
      boolean east = h.x1 - h.x0 >= h.z1 - h.z0;
      int span = east ? h.z1 - h.z0 : h.x1 - h.x0, from = east ? h.x0 - 1 : h.z0 - 1, to = east ? h.x1 + 1 : h.z1 + 1, low = east ? h.z0 : h.x0, rows = span / 2 + 1;
      for (int i = -1; i < rows; i++) {
         int y = wall + 1 + i, a = low + i, b = low + span - i;
         for (int l = from; l <= to; l++) {
            if (a > b) {
               break;
            }
            if (a == b) {
               this.at(east, l, y, a, Blocks.BRICKS.defaultBlockState());
               break;
            }
            this.at(east, l, y, a, stair(tile(l, y, a), east ? Direction.SOUTH : Direction.EAST, Half.BOTTOM));
            this.at(east, l, y, b, stair(tile(l, y, b), east ? Direction.NORTH : Direction.WEST, Half.BOTTOM));
            if (l == from + 1 || l == to - 1) {
               for (int w = a + 1; w < b; w++) {
                  this.at(east, l, y, w, (w - low) * 2 == span || (w - low) * 2 == span + 1 ? log(Direction.Axis.Y) : Blocks.WHITE_TERRACOTTA.defaultBlockState());
               }
            } else if (!h.open && i == 0) {
               for (int w = a + 1; w < b; w++) {
                  this.at(east, l, y, w, Blocks.DARK_OAK_PLANKS.defaultBlockState());
               }
            }
         }
      }
      int ridge = wall + 1 + rows;
      for (int l = from; l <= to; l++) {
         int mid = low + span / 2;
         this.at(east, l, ridge, mid, slab(Blocks.MUD_BRICK_SLAB, SlabType.BOTTOM));
         if (span % 2 == 1) {
            this.at(east, l, ridge, mid + 1, slab(Blocks.MUD_BRICK_SLAB, SlabType.BOTTOM));
         }
      }
      // its chimney, smoking no more
      int cx = east ? h.x1 - 2 : h.x0 + 2, cz = east ? h.z0 + 2 : h.z1 - 2;
      for (int y = wall + 2; y <= ridge + 2; y++) {
         this.c.set(cx, y, cz, Sculpt.hash(cx, y, cz) < 0.4 ? Blocks.GRANITE : Blocks.BRICKS);
      }
      this.c.set(cx, ridge + 3, cz, Blocks.FLOWER_POT);
      if (h.open) {
         this.home(h);
      }
   }

   private void at(boolean east, int along, int y, int across, BlockState state) {
      this.c.set(east ? along : across, y, east ? across : along, state);
   }

   private void door(House h) {
      int mx = (h.x0 + h.x1) / 2, mz = (h.z0 + h.z1) / 2;
      boolean alongX = h.door.getAxis() == Direction.Axis.Z;
      int x = alongX ? mx : h.door == Direction.EAST ? h.x1 : h.x0, z = alongX ? h.door == Direction.SOUTH ? h.z1 : h.z0 : mz;
      if (h.open) {
         for (int k = 0; k <= 1; k++) {
            for (int y = 0; y < 3; y++) {
               this.c.air(alongX ? x + k : x, y, alongX ? z : z + k);
            }
         }
         for (int k = -1; k <= 2; k += 3) {
            this.c.fill(alongX ? x + k : x, 0, alongX ? z : z + k, alongX ? x + k : x, 3, alongX ? z : z + k, log(Direction.Axis.Y));
         }
         return;
      }
      // whoever opens it finds it stopped up with clay from within
      for (int y = 0; y < 2; y++) {
         this.c.set(x, y, z, Blocks.DARK_OAK_DOOR.defaultBlockState().setValue(DoorBlock.FACING, h.door.getOpposite()).setValue(DoorBlock.HALF, y == 0 ? DoubleBlockHalf.LOWER : DoubleBlockHalf.UPPER));
         this.c.set(x - h.door.getStepX(), y, z - h.door.getStepZ(), Blocks.CLAY);
      }
      this.c.set(x, 2, z, log(alongX ? Direction.Axis.X : Direction.Axis.Z));
   }

   private void windows(House h) {
      for (Direction d : Direction.Plane.HORIZONTAL) {
         boolean alongX = d.getAxis() == Direction.Axis.Z;
         int length = alongX ? h.x1 - h.x0 : h.z1 - h.z0;
         for (int k = 1; k < length; k++) {
            int x = alongX ? h.x0 + k : d == Direction.EAST ? h.x1 : h.x0, z = alongX ? d == Direction.SOUTH ? h.z1 : h.z0 : h.z0 + k;
            boolean post = k % 3 == 0 && length - k > 1;
            int mid = alongX ? (h.x0 + h.x1) / 2 - h.x0 : (h.z0 + h.z1) / 2 - h.z0;
            if (post || k % 3 == 2 && length - k != 1 || d == h.door && Math.abs(k - mid) <= 2) {
               continue;
            }
            this.c.set(x, 2, z, Blocks.ORANGE_STAINED_GLASS_PANE);
            if (!h.open) {
               int ix = x - d.getStepX(), iz = z - d.getStepZ();
               this.c.set(ix, 2, iz, Blocks.SHROOMLIGHT);
               this.glows.add(new int[] {ix, 2, iz});
            }
         }
      }
   }

   /** Laid for two. */
   private void home(House h) {
      double[] seat = this.seat();
      int x = (int)Math.round(seat[0]), z = (int)Math.round(seat[1]);
      this.c.set(x, 0, z + 1, stair(Blocks.DARK_OAK_STAIRS, Direction.SOUTH, Half.BOTTOM));
      this.c.set(x, 0, z - 1, slab(Blocks.DARK_OAK_SLAB, SlabType.TOP));
      this.c.set(x + 1, 0, z - 1, slab(Blocks.DARK_OAK_SLAB, SlabType.TOP));
      this.c.set(x + 1, 1, z - 1, Blocks.FLOWER_POT);
      this.c.set(x, 0, z - 2, stair(Blocks.DARK_OAK_STAIRS, Direction.NORTH, Half.BOTTOM));
      for (int k = 0; k < 3; k++) {
         this.c.set(h.x0 + 1, 0, h.z0 + 1 + k, k == 1 ? Blocks.CAULDRON : Blocks.BARREL);
      }
      this.c.set(h.x0 + 1, 1, h.z0 + 1, Blocks.DECORATED_POT);
      this.c.set(h.x1 - 1, 0, h.z1 - 1, Blocks.CAMPFIRE.defaultBlockState().setValue(CampfireBlock.LIT, false));
      this.lamp((h.x0 + h.x1) / 2.0, 3, (h.z0 + h.z1) / 2.0, 9);
   }

   /** Where the one who does not turn sits, looking north over the table. */
   double[] seat() {
      return this.arrangement == 0 ? new double[] {-22, 28} : new double[] {25, 27};
   }

   // ---------------------------------------------------------------- ware, and light

   private void ware() {
      int[][] racks = this.arrangement == 0 ? new int[][] {{19, 15, 1}, {24, 15, 1}, {19, 21, 1}, {24, 21, 1}, {19, 27, 1}, {-27, 13, 0}} : new int[][] {{-27, 14, 0}, {-27, 18, 0}, {26, 14, 0}, {26, 18, 0}, {-13, 29, 1}, {9, 29, 1}};
      for (int[] r : racks) {
         this.rack(r[0], r[1], r[2] == 1);
      }
      // single things along the walls: pots, water, sacks of clay
      for (int i = 0; i < 130; i++) {
         int x = (int)Math.floor(Sculpt.hash(i, 1, 60 + this.arrangement) * 57) - 28, z = (int)Math.floor(Sculpt.hash(i, 2, 60) * 58) - 27;
         if (away(x, z) > 0 || !this.c.empty(x, 0, z) || !this.aside(x, z)) {
            continue;
         }
         double p = Sculpt.hash(i, 3, 60);
         if (p < 0.36) {
            this.c.set(x, 0, z, Blocks.DECORATED_POT);
         } else if (p < 0.5) {
            this.c.set(x, 0, z, Blocks.WATER_CAULDRON.defaultBlockState().setValue(LayeredCauldronBlock.LEVEL, 1 + i % 3));
         } else if (p < 0.72) {
            this.c.set(x, 0, z, Blocks.CLAY);
            if (p < 0.62) {
               this.c.set(x, 1, z, Blocks.FLOWER_POT);
            }
         } else {
            this.c.set(x, 0, z, p < 0.86 ? Blocks.BARREL : Blocks.FLOWER_POT);
         }
      }
   }

   /** Against a wall, off the tiles, and not in anyone's way. */
   private boolean aside(int x, int z) {
      if (Math.abs(x) < 7 && z < 13 || Math.abs(x) < 8 && z > 26 || Math.hypot(x, z - CZ) < 14) {
         return false;
      }
      for (Kiln k : this.kilns) {
         if (Math.hypot(x - k.heatX(), z - k.heatZ()) < HEAT + 1.2 || Math.hypot(x - k.x, z - k.z) < k.r + 1.2) {
            return false;
         }
      }
      boolean wall = false;
      int free = 0;
      for (Direction d : Direction.Plane.HORIZONTAL) {
         boolean solid = !this.c.empty(x + d.getStepX(), 1, z + d.getStepZ());
         wall |= solid;
         if (!solid) {
            // the lane beside it stays three wide
            boolean wide = true;
            for (int k = 1; k <= 3; k++) {
               wide &= this.c.empty(x + d.getStepX() * k, 0, z + d.getStepZ() * k);
            }
            free += wide ? 1 : 0;
         }
      }
      return wall && free >= 1 && !this.doorstep(x, z);
   }

   private boolean doorstep(int x, int z) {
      for (House h : this.houses) {
         double mx = (h.x0 + h.x1) / 2.0 + h.door.getStepX() * ((h.x1 - h.x0) / 2.0 + 1.5), mz = (h.z0 + h.z1) / 2.0 + h.door.getStepZ() * ((h.z1 - h.z0) / 2.0 + 1.5);
         if (Math.hypot(x - mx, z - mz) < 2.6) {
            return true;
         }
      }
      return false;
   }

   /** Four blocks long: two shelves of ware drying. */
   private void rack(int x, int z, boolean alongX) {
      for (int k = 0; k < 4; k++) {
         int bx = alongX ? x + k : x, bz = alongX ? z : z + k;
         boolean post = k == 0 || k == 3;
         this.c.set(bx, 0, bz, post ? Blocks.DARK_OAK_FENCE.defaultBlockState() : slab(Blocks.SPRUCE_SLAB, SlabType.TOP));
         this.c.set(bx, 1, bz, post ? Blocks.DARK_OAK_FENCE : Sculpt.hash(bx, 1, bz) < 0.6 ? Blocks.DECORATED_POT : Blocks.FLOWER_POT);
         this.c.set(bx, 2, bz, slab(Blocks.SPRUCE_SLAB, SlabType.BOTTOM));
      }
   }

   private void light() {
      // grey day everywhere: unseen lights where no fire reaches
      for (int x = -27; x <= 27; x += 6) {
         for (int z = -36; z <= 36; z += 6) {
            if (away(x, z) < -1 && this.c.empty(x, 5, z)) {
               this.c.set(x, 5, z, Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL, 8));
            }
         }
      }
      for (int i = 0; i < 22; i++) {
         double a = Math.PI * 2 * i / 22;
         int x = (int)Math.round(Math.cos(a) * 25), z = CZ + (int)Math.round(Math.sin(a) * 25);
         if (z < -6 && this.c.empty(x, 12, z)) {
            this.c.set(x, 12, z, Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL, 9));
         }
      }
   }

   // ---------------------------------------------------------------- where things are

   /** Someone on the steps: their place and which way they look; {@code baked} was fired once. */
   record Waiter(double x, double y, double z, double yaw, double tall, boolean baked) {
   }

   /** Everyone the Potter could not let go of. */
   List<Waiter> crowd() {
      List<Waiter> all = new ArrayList<>();
      for (int row = 0; row < 3; row++) {
         double r = YARD + 1.8 + row * 3.4;
         int many = 30 + row * 4;
         for (int i = 0; i < many; i++) {
            double a = Math.PI * (1.02 + 0.96 * i / (many - 1.0));
            int x = (int)Math.round(Math.cos(a) * r), z = CZ + (int)Math.round(Math.sin(a) * r), y = high(x, z);
            boolean ok = Math.abs(x) < 34 && z > -44 && y > 0 && Sculpt.hash(i, row, 77) < 0.86;
            for (Kiln k : this.kilns) {
               ok &= Math.hypot(x - k.x, z - k.z) > k.r + 1.8;
            }
            for (int dx = -1; dx <= 1 && ok; dx++) {
               ok = high(x + dx, z) <= y;
            }
            if (ok) {
               all.add(new Waiter(x + (Sculpt.hash(i, row, 3) - 0.5) * 0.3, y, z, Math.toDegrees(Math.atan2(x, -(CZ - z))) + 180, 0.92 + 0.3 * Sculpt.hash(i, row, 5), Sculpt.hash(i, row, 6) > 0.84));
            }
         }
      }
      return all;
   }

   /** Level ground a body of this half width can stand on. */
   boolean fits(double x, double z, double half) {
      for (int bx = (int)Math.round(x - half); bx <= (int)Math.round(x + half); bx++) {
         for (int bz = (int)Math.round(z - half); bz <= (int)Math.round(z + half); bz++) {
            if (Math.abs(bx) > ROOM || bz < NORTH || bz > SOUTH || this.blocked[bx + ROOM][bz - NORTH]) {
               return false;
            }
         }
      }
      return true;
   }

   /** The nearest such ground to a place, or null within six blocks. */
   double[] near(double x, double z, double half) {
      for (int k = 0; k < 160; k++) {
         double a = k * 2.39996, r = 0.48 * Math.sqrt(k), px = x + Math.cos(a) * r, pz = z + Math.sin(a) * r;
         if (this.fits(px, pz, half)) {
            return new double[] {px, pz};
         }
      }
      return null;
   }

   /** The kiln whose heat reaches this place, or null. */
   Kiln heat(double x, double z) {
      for (Kiln kiln : this.kilns) {
         if (kiln.heats(x, z)) {
            return kiln;
         }
      }
      return null;
   }
}
