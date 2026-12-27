package com.sololeveling;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.VineBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.block.state.properties.WallSide;

/** The Tollbridge, block by block (docs/gates/e3-tollbridge.md, sections 3 and 4): three arches and a square over a gorge, the tower behind it, two cliffs, and a valley nobody sees until the end. */
final class GateE3Place {
   static final int SIDE = 44, FLOOR = -48;
   private final FloorCanvas c;
   private final int arr;

   private GateE3Place(FloorCanvas c, int arr) {
      this.c = c;
      this.arr = arr;
   }

   static void build(FloorCanvas c, int arrangement) {
      GateE3Place p = new GateE3Place(c, arrangement);
      p.valley();
      p.cliff(1);
      p.cliff(-1);
      p.woods();
      p.bridge();
      p.square();
      p.parapet();
      p.keepersRoom();
      p.tower();
      p.booth();
      p.bank();
      p.moss();
      // the cart is carved; this is what holds one back
      int cx = arrangement == 0 ? -3 : 3, cz = arrangement == 0 ? 20 : -8;
      c.fill(cx, 0, cz - 1, cx, 0, cz + 1, Blocks.BARRIER);
   }

   private static double hash(int x, int y, int z) {
      return Sculpt.hash(x, y, z);
   }

   // ---------------------------------------------------------------- the gorge

   /** Where the cliff's face stands: south (1) or north (-1), as its distance from the middle. It leans out towards the river. */
   static double face(int side, int x, int y) {
      double depth = Math.min(1.0, -y / 48.0), rough = 4.6 * Sculpt.blob(x + 200, y + 100, 31 + side) - 2.3 + 1.6 * Math.sin(x * 0.21 + side) * (0.4 + depth), ledge = 1.3 * Math.sin(y * 0.55 + x * 0.05);
      double z = (side > 0 ? 30.0 : 38.0) - 8.0 * depth * depth + rough + ledge * depth;
      // it keeps clear of the bridge's own foot, and of the square
      return side > 0 ? Math.max(z, 27.0 - 6.0 * depth) : Math.abs(x) < 13 ? Math.max(35.0, z) : z;
   }

   private static Block rock(int x, int y, int z) {
      double band = Math.sin(y * 0.7 + 0.8 * Math.sin(x * 0.09) + z * 0.05), h = hash(x, y, z);
      if (y < -34 && h > 0.25 + (y + 48) * 0.04) {
         return h > 0.8 ? Blocks.COBBLED_DEEPSLATE : Blocks.DEEPSLATE;
      }
      return band > 0.62 ? h > 0.4 ? Blocks.TUFF : Blocks.ANDESITE : band < -0.75 ? h > 0.3 ? Blocks.ANDESITE : Blocks.STONE : h > 0.86 ? Blocks.COBBLESTONE : h > 0.68 ? Blocks.ANDESITE : Blocks.STONE;
   }

   /** The height of the land behind the edge. */
   static double land(int side, int x, int z) {
      double back = side > 0 ? z - 39 : -z - 43, off = Math.abs(x) - (side > 0 ? 8.0 : 13.0), n = Sculpt.blob(x + 90, z + 90, 17 + side) - 0.45;
      double h = Math.max(0.0, back) * (side > 0 ? 0.85 : 1.05) + Math.max(0.0, off) * 0.34 + n * Math.min(5.0, Math.max(0.0, Math.max(off, back)) * 0.8);
      // the road goes on through it
      double road = side > 0 ? 0.0 : Math.max(0.0, 1.0 - Math.abs(x - 0.12 * (-z - 42)) / 4.0);
      return h * (1.0 - road);
   }

   private void cliff(int side) {
      for (int x = -SIDE; x <= SIDE; x++) {
         // up to the land above it, wherever that is
         int rim = (int)Math.floor(land(side, x, side * (int)Math.floor(face(side, x, -1)))) - 1;
         for (int y = FLOOR; y <= rim; y++) {
            int at = (int)Math.floor(face(side, x, Math.min(-1, y))), back = at;
            // no hole between two rows, nor between two columns
            for (int d = -1; d <= 1; d++) {
               back = Math.max(back, (int)Math.floor(face(side, x + d, Math.min(-1, y))) - Math.abs(d));
            }
            back = Math.max(back, (int)Math.floor(face(side, x, Math.min(-1, y + 1))));
            for (int z = at; z <= back; z++) {
               this.c.set(x, y, side * z, y == rim ? turf(x, side * z, 0) : rock(x, y, z));
            }
            double h = hash(x, y, 501 + side);
            if (h > 0.93 && y < -2) {
               this.vines(x, y, side * at - side, side, 2 + (int)(h * 997) % 6);
            }
         }
         int last = side > 0 ? 47 : 61;
         for (int z = (int)Math.floor(face(side, x, -1)); z <= last; z++) {
            int top = (int)Math.floor(land(side, x, side * z));
            int low = top;
            for (int[] d : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
               low = Math.min(low, (int)Math.floor(land(side, x + d[0], side * z + d[1])));
            }
            for (int y = low - 2; y <= top - 1; y++) {
               this.c.set(x, y, side * z, y == top - 1 ? turf(x, side * z, top - low) : y > top - 3 ? Blocks.DIRT : rock(x, y, z));
            }
            double g = hash(x, 503, z);
            boolean road = side > 0 ? Math.abs(x) < 7 : Math.abs(x) < 15 && z < 44 || Math.abs(x - 0.12 * (z - 42)) < 3.5;
            if (!road && top - low < 2 && g > 0.62 && this.c.exact(x, top - 1, side * z) != null && !this.c.exact(x, top - 1, side * z).is(Blocks.STONE)) {
               this.c.put(x, top, side * z, g > 0.95 ? Blocks.MOSS_CARPET : g > 0.8 ? Blocks.FERN : Blocks.SHORT_GRASS);
            }
         }
      }
   }

   private static Block turf(int x, int z, int steep) {
      double h = hash(x, 504, z), w = Sculpt.blob(x + 40, z + 140, 9);
      return steep > 2 ? h > 0.5 ? Blocks.STONE : Blocks.MOSSY_COBBLESTONE : w > 0.58 ? Blocks.MOSS_BLOCK : w < 0.32 && h > 0.35 ? Blocks.PODZOL : Blocks.GRASS_BLOCK;
   }

   /** They hang on the cliff's face, towards the gorge. */
   private void vines(int x, int y, int z, int side, int long_) {
      BlockState vine = Blocks.VINE.defaultBlockState().setValue(side > 0 ? VineBlock.SOUTH : VineBlock.NORTH, true);
      for (int i = 0; i < long_ && y - i > FLOOR + 2; i++) {
         if (this.c.empty(x, y - i, z) && !this.c.empty(x, y - i, z + side)) {
            this.c.set(x, y - i, z, vine);
         }
      }
   }

   private void valley() {
      for (int x = -SIDE; x <= SIDE; x++) {
         for (int z = -36; z <= 30; z++) {
            double r = Math.abs(z - GateE3Bridge.river(x)) - GateE3Bridge.RIVER, h = hash(x, 505, z);
            if (r < 0.0) {
               this.c.set(x, FLOOR - 2, z, h > 0.75 ? Blocks.ANDESITE : h > 0.45 ? Blocks.STONE : Blocks.CLAY);
               if (h > 0.985) {
                  this.c.set(x, FLOOR - 1, z, Blocks.MOSSY_COBBLESTONE);
                  this.c.set(x, FLOOR, z, Blocks.STONE);
               }
            } else {
               this.c.set(x, FLOOR - 1, z, r < 1.3 ? h > 0.5 ? Blocks.COARSE_DIRT : Blocks.ANDESITE : Sculpt.blob(x + 20, z + 70, 3) > 0.55 ? Blocks.MOSS_BLOCK : Blocks.GRASS_BLOCK);
               if (r > 1.0 && h > 0.7) {
                  this.c.set(x, FLOOR, z, h > 0.97 ? Blocks.CORNFLOWER : h > 0.94 ? Blocks.OXEYE_DAISY : h > 0.88 ? Blocks.FERN : Blocks.SHORT_GRASS);
               }
            }
         }
      }
   }

   private void woods() {
      // below: along the feet of the cliffs
      for (int i = 0; i < 44; i++) {
         int x = -42 + (int)(84 * hash(i, 511, 1)), s = i % 2 == 0 ? 1 : -1, z = s > 0 ? 8 + (int)(9 * hash(i, 512, 1)) : -17 - (int)(10 * hash(i, 512, 1));
         if (Math.abs(z - GateE3Bridge.river(x)) > GateE3Bridge.RIVER + 2.0 && !(Math.abs(x) < 13 && (z > 9 && z < 17 || z < -11)) && !(Math.abs(x) < 9 && z > -6 && z < 3)) {
            this.spruce(x, FLOOR, z, 7 + (int)(7 * hash(i, 513, 1)));
         }
      }
      // above: on both banks, away from the road
      int[][] south = {{-10, 38}, {11, 37}, {-15, 34}, {17, 35}, {-21, 39}, {24, 40}, {-29, 36}, {32, 37}, {-37, 40}, {39, 38}, {-8, 44}, {9, 45}, {-17, 45}, {18, 44}, {28, 45}, {-28, 45}, {2, 46}};
      int[][] north = {{-17, -43}, {18, -44}, {-23, -47}, {25, -46}, {-30, -44}, {31, -49}, {-37, -47}, {38, -45}, {-11, -50}, {12, -52}, {-19, -54}, {20, -56}, {-28, -55}, {28, -57}, {-6, -57}, {9, -59}, {-37, -57}, {38, -56}, {16, -48}};
      for (int[] t : south) {
         this.spruce(t[0], (int)Math.floor(land(1, t[0], t[1])), t[1], 8 + (int)(6 * hash(t[0], 514, t[1])));
      }
      for (int[] t : north) {
         this.spruce(t[0], (int)Math.floor(land(-1, t[0], t[1])), t[1], 9 + (int)(8 * hash(t[0], 514, t[1])));
      }
   }

   private void spruce(int x, int y, int z, int high) {
      BlockState leaf = Blocks.SPRUCE_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true);
      for (int i = 2; i <= high + 1; i++) {
         double r = i > high ? 0.4 : (0.5 + (high - i) * 0.30) * (i % 2 == 0 ? 1.0 : 0.62);
         r = Math.min(r, 3.2);
         for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
               int px = x + dx, pz = z + dz;
               if (Math.hypot(dx, dz) <= r + 0.3 * hash(px, y + i, pz) && Math.abs(px) <= SIDE && pz <= 47 && pz >= -61 && this.c.empty(px, y + i, pz)) {
                  this.c.set(px, y + i, pz, leaf);
               }
            }
         }
      }
      for (int i = -1; i <= high; i++) {
         this.c.set(x, y + i, z, Blocks.SPRUCE_LOG);
      }
   }

   // ---------------------------------------------------------------- the bridge

   /** Masonry, weathered; {@code low} is how wet it stands. */
   private static Block brick(int x, int y, int z) {
      double h = hash(x, y, z), w = Sculpt.blob(x + z + 60, y + 80, 5);
      return w > 0.62 && h > 0.3 ? Blocks.MOSSY_STONE_BRICKS : h > 0.9 ? Blocks.CRACKED_STONE_BRICKS : h > 0.82 ? Blocks.ANDESITE : Blocks.STONE_BRICKS;
   }

   private static Block paving(int x, int z) {
      double h = hash(x, 521, z), w = Sculpt.blob(x + 30, z + 60, 6);
      if (Math.abs(x) == 2 && h > 0.12) {
         return Blocks.POLISHED_ANDESITE;
      }
      return w > 0.66 && h > 0.35 ? h > 0.7 ? Blocks.MOSSY_COBBLESTONE : Blocks.MOSSY_STONE_BRICKS : h > 0.8 ? Blocks.ANDESITE : h > 0.62 ? Blocks.COBBLESTONE : h > 0.55 ? Blocks.CRACKED_STONE_BRICKS : Blocks.STONE_BRICKS;
   }

   private void bridge() {
      for (int z = -13; z <= 29; z++) {
         int low = z > 26 ? -13 : GateE3Bridge.under(z);
         boolean arch = low > -14 && z <= 26;
         for (int x = -6; x <= 6; x++) {
            boolean rim = Math.abs(x) == 6;
            if (GateE3Bridge.hole(this.arr, x, z)) {
               continue;
            }
            this.c.set(x, -1, z, rim ? Blocks.STONE_BRICKS : paving(x, z));
            if (arch) {
               for (int y = low; y <= -2; y++) {
                  // the ring of the arch is cut stone; behind it, rubble
                  boolean ring = y <= low + 1 || GateE3Bridge.under(z + 1) > y || GateE3Bridge.under(z - 1) > y;
                  this.c.set(x, y, z, ring ? rim ? Blocks.POLISHED_ANDESITE : brick(x, y, z) : rim ? brick(x, y, z) : Blocks.COBBLESTONE);
               }
            } else if (z > 26) {
               for (int y = low; y <= -2; y++) {
                  if (rim || z == 27) {
                     this.c.set(x, y, z, brick(x, y, z));
                  }
               }
            }
         }
      }
      // a band of cut stone under the parapet, one step out
      for (int z = -13; z <= 26; z++) {
         for (int s = -1; s <= 1; s += 2) {
            if (!GateE3Bridge.hole(this.arr, s * 6, z)) {
               this.c.set(s * 7, -2, z, Blocks.STONE_BRICK_STAIRS.defaultBlockState().setValue(StairBlock.HALF, Half.TOP).setValue(StairBlock.FACING, s > 0 ? Direction.WEST : Direction.EAST));
            }
         }
      }
      for (int pier : GateE3Bridge.PIERS) {
         this.pier(pier);
      }
      if (this.arr == 1) {
         // planks over the hole, on two beams
         for (int z = 1; z <= 11; z++) {
            for (int x = -5; x <= -4; x++) {
               if (this.c.empty(x, -1, z)) {
                  this.c.set(x, -1, z, hash(x, 522, z) > 0.3 ? Blocks.SPRUCE_PLANKS : Blocks.STRIPPED_SPRUCE_WOOD);
                  this.c.set(x, -2, z, Blocks.SPRUCE_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Z));
               }
            }
         }
         for (int z = 2; z <= 10; z += 8) {
            this.c.set(-6, 0, z, Blocks.SPRUCE_FENCE);
         }
      }
   }

   private void pier(int mid) {
      for (int y = -2; y >= FLOOR - 1; y--) {
         int more = y < -38 ? 2 : y < -22 ? 1 : 0;
         for (int z = mid - 2 - more; z <= mid + 2 + more; z++) {
            int d = Math.abs(z - mid), out = y >= -3 ? 9 : 6 + Math.max(0, 3 + more - d) + more;
            for (int x = -out; x <= out; x++) {
               boolean skin = Math.abs(x) >= out - 1 && Math.abs(x) > 5 || d == 2 + more || Math.abs(x) + d >= 8 + 2 * more && Math.abs(x) > 6;
               if (y >= -7 || skin || y % 9 == 0 && y < -20 && more != 0) {
                  this.c.set(x, y, z, (y + 60) % 11 == 0 && skin ? Blocks.POLISHED_ANDESITE : brick(x, y, z));
               }
            }
         }
      }
      // the refuges: three by three, with walls that never give
      for (int s = -1; s <= 1; s += 2) {
         for (int x = 6; x <= 9; x++) {
            for (int z = mid - 2; z <= mid + 2; z++) {
               this.c.set(s * x, -1, z, paving(s * x, z));
               if (x == 9 || Math.abs(z - mid) == 2) {
                  this.c.set(s * x, 0, z, brick(x, 0, z));
                  this.c.set(s * x, 1, z, Blocks.STONE_BRICK_SLAB);
               } else {
                  this.c.air(s * x, 0, z);
               }
            }
         }
         for (int e = -2; e <= 2; e += 4) {
            this.post(s * 9, mid + e, false);
         }
      }
   }

   private void post(int x, int z, boolean lamp) {
      this.c.set(x, 0, z, Blocks.STONE_BRICKS);
      this.c.set(x, 1, z, Blocks.CHISELED_STONE_BRICKS);
      if (lamp) {
         this.c.set(x, 2, z, Blocks.LANTERN);
      }
   }

   private void parapet() {
      for (GateE3Bridge.Piece p : GateE3Bridge.PIECES) {
         if (GateE3Bridge.gone(this.arr, p)) {
            continue;
         }
         for (int x = p.x0(); x <= p.x1(); x++) {
            for (int z = p.z0(); z <= p.z1(); z++) {
               this.c.set(x, 0, z, wall(x, z, p.outX() != 0));
            }
         }
      }
      for (int s = -1; s <= 1; s += 2) {
         for (int z : GateE3Bridge.POSTS) {
            this.post(s * 6, z, false);
         }
         this.post(s * 6, -14, true);
         for (int z = -14; z >= -34; z -= 5) {
            this.post(s * 11, z, z == -24 || z == -34);
         }
      }
   }

   /** One block of the parapet, joined along z or along x. */
   static BlockState wall(int x, int z, boolean along) {
      BlockState wall = (hash(x, 523, z) > 0.66 ? Blocks.MOSSY_STONE_BRICK_WALL : Blocks.STONE_BRICK_WALL).defaultBlockState().setValue(WallBlock.UP, false);
      return along ? wall.setValue(WallBlock.NORTH_WALL, WallSide.LOW).setValue(WallBlock.SOUTH_WALL, WallSide.LOW) : wall.setValue(WallBlock.EAST_WALL, WallSide.LOW).setValue(WallBlock.WEST_WALL, WallSide.LOW);
   }

   private void square() {
      for (int z = -34; z <= -14; z++) {
         for (int x = -11; x <= 11; x++) {
            double r = Math.hypot(x, z + 24);
            // a ring of cut stone in the paving, and a coin in the middle of it
            Block b = Math.abs(r - 7.0) < 0.5 ? Blocks.POLISHED_ANDESITE : r < 2.4 ? r < 1.2 ? Blocks.CHISELED_STONE_BRICKS : Blocks.POLISHED_ANDESITE : Math.abs(x) == 11 ? Blocks.STONE_BRICKS : paving(r < 7.5 ? x + 40 : x, z);
            this.c.set(x, -1, z, b);
            for (int y = -2; y >= -4; y--) {
               int in = y == -2 ? 0 : y == -3 ? 0 : 1;
               if (Math.abs(x) <= 11 - in && z <= -14 - in && (Math.abs(x) >= 10 - in || z >= -15 - in)) {
                  this.c.set(x, y, z, y == -3 && (x + z & 1) == 0 && (Math.abs(x) == 11 || z == -14) ? Blocks.POLISHED_ANDESITE : brick(x, y, z));
               }
            }
         }
      }
      // the great pier under it, round at its corners, wider at its foot
      for (int y = -5; y >= FLOOR - 1; y--) {
         int more = y < -40 ? 2 : y < -24 ? 1 : 0;
         double half = 9.4 + more, front = 8.4 + more;
         for (int x = -13; x <= 13; x++) {
            for (int z = -36; z <= -12; z++) {
               if (pillar(x, z, half, front) && (!pillar(x + 1, z, half, front) || !pillar(x - 1, z, half, front) || !pillar(x, z + 1, half, front))) {
                  this.c.set(x, y, z, (y + 60) % 11 == 0 ? Blocks.POLISHED_ANDESITE : brick(x, y, z));
               }
            }
         }
      }
      // blind arches between the pier and the square's edge
      for (int s = -1; s <= 1; s += 2) {
         for (int z = -32; z <= -17; z += 5) {
            for (int y = -8; y <= -5; y++) {
               this.c.put(s * (y < -6 ? 10 : 11), y, z, Blocks.POLISHED_ANDESITE);
               this.c.put(s * 10, y, z, Blocks.POLISHED_ANDESITE);
            }
         }
      }
      for (int x = -8; x <= 8; x += 4) {
         for (int y = -7; y <= -5; y++) {
            this.c.put(x, y, -15, Blocks.POLISHED_ANDESITE);
         }
      }
   }

   private static boolean pillar(int x, int z, double half, double front) {
      double a = Math.abs(x) / half, b = Math.max(0.0, (z + 24) / front);
      return z >= -36 && Math.pow(a, 6) + Math.pow(b, 6) <= 1.0;
   }

   // ---------------------------------------------------------------- what stands on it

   /** A stair in the floor of a refuge, and a room in the second pier. */
   private void keepersRoom() {
      int s = GateE3Bridge.stair(this.arr), mid = GateE3Bridge.PIERS[1];
      Direction down = s > 0 ? Direction.EAST : Direction.WEST;
      for (int i = 0; i < 5; i++) {
         int x = s * (7 - i);
         for (int y = -1 - i; y <= Math.min(-1, 1 - i); y++) {
            this.c.air(x, y, mid);
         }
         this.c.set(x, -2 - i, mid, Blocks.STONE_BRICK_STAIRS.defaultBlockState().setValue(StairBlock.FACING, down));
      }
      for (int i = -6; i <= 2; i++) {
         for (int z = mid - 1; z <= mid + 1; z++) {
            for (int y = -5; y <= -3; y++) {
               this.c.air(s * i, y, z);
            }
            this.c.set(s * i, -6, z, i % 3 == 0 ? Blocks.SPRUCE_PLANKS : paving(i + 50, z));
         }
      }
      for (int y = -5; y <= -3; y++) {
         this.c.air(s * 3, y, mid);
      }
      this.c.set(s * 3, -6, mid, Blocks.STONE_BRICKS);
      // a slit towards the valley, his shelf below it, a rug, a lamp
      for (int i = -9; i <= -7; i++) {
         this.c.air(s * i, -4, mid);
      }
      this.c.set(s * -6, -5, mid - 1, Blocks.BOOKSHELF);
      this.c.set(s * -6, -5, mid + 1, Blocks.BARREL);
      for (int i = -4; i <= 1; i++) {
         this.c.set(s * i, -5, mid - 1, Blocks.SPRUCE_SLAB);
      }
      for (int i = -3; i <= 0; i++) {
         this.c.set(s * i, -5, mid + 1, Blocks.RED_CARPET);
         this.c.set(s * i, -5, mid, Blocks.RED_CARPET);
      }
      this.c.set(0, -3, mid + 1, Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
   }

   private static Block towerStone(int x, int y, int z) {
      return y % 8 == 6 ? Blocks.POLISHED_ANDESITE : brick(x + 7, y, z);
   }

   private void tower() {
      int near = -35, far = -42;
      for (int y = 0; y <= 23; y++) {
         for (int x = -7; x <= 7; x++) {
            for (int z = far; z <= near; z++) {
               boolean skin = Math.abs(x) == 7 || z == near || z == far || y == 23 || y == 7;
               boolean corner = Math.abs(x) == 7 && (z == near || z == far);
               boolean door = Math.abs(x) <= 3 && y <= (Math.abs(x) == 3 ? 4 : Math.abs(x) == 2 ? 5 : 6);
               if (corner || !skin || door) {
                  continue;
               }
               this.c.set(x, y, z, towerStone(x, y, z));
            }
            // the passage has walls of its own
            if (y <= 7 && Math.abs(x) == 4) {
               for (int z = far; z <= near; z++) {
                  this.c.set(x, y, z, brick(x, y, z));
               }
            }
         }
      }
      for (int x = -13; x <= 13; x++) {
         for (int z = far - 1; z <= near; z++) {
            this.c.set(x, -1, z, Math.abs(x) < 4 ? paving(x, z) : Math.abs(x) < 8 ? Blocks.STONE_BRICKS : turf(x, z, 0));
         }
      }
      // cut stone round the gateway, and buttresses at its sides
      for (int s = -1; s <= 1; s += 2) {
         for (int y = 0; y <= 4; y++) {
            this.c.set(s * 4, y, near, Blocks.POLISHED_ANDESITE);
         }
         this.c.set(s * 3, 5, near, Blocks.POLISHED_ANDESITE);
         this.c.set(s * 2, 6, near, Blocks.POLISHED_ANDESITE);
         for (int y = 0; y <= 13; y++) {
            this.c.set(s * 7, y, near, brick(s * 7, y, near));
            if (y < 10) {
               this.c.set(s * 7, y, near + 1, y == 9 ? Blocks.STONE_BRICK_SLAB : brick(s * 7, y, near + 1));
            }
         }
         // slits, a lamp behind each
         for (int y : new int[]{10, 18}) {
            for (int k = 0; k < 2; k++) {
               this.c.set(s * 4, y + k, near, Blocks.IRON_BARS);
               this.c.set(s * 4, y + k, near - 1, Blocks.SHROOMLIGHT);
            }
         }
         // the wings, down to the cliffs
         for (int x = 8; x <= 16; x++) {
            int top = 5 - (x - 8) / 3;
            for (int y = 0; y <= top; y++) {
               this.c.set(s * x, y, near, brick(s * x, y, near));
               if (y < top) {
                  this.c.set(s * x, y, near - 1, brick(s * x, y, near - 1));
               }
            }
            if (x % 2 == 0) {
               this.c.set(s * x, top + 1, near, Blocks.STONE_BRICKS);
            }
         }
      }
      for (int x = -1; x <= 1; x++) {
         this.c.set(x, 7, near, Blocks.POLISHED_ANDESITE);
      }
      for (int x = 7; x <= 10; x++) {
         for (int s = -1; s <= 1; s += 2) {
            this.c.set(s * x, 0, -34, brick(s * x, 0, -34));
            this.c.set(s * x, 1, -34, Blocks.STONE_BRICK_SLAB);
         }
      }
      this.grating(true);
      this.turrets(near);
      this.roof(near, far);
   }

   private void grating(boolean shut) {
      for (int x = -3; x <= 3; x++) {
         for (int y = 0; y <= (Math.abs(x) == 3 ? 4 : Math.abs(x) == 2 ? 5 : 6); y++) {
            if (shut) {
               this.c.set(x, y, -37, Blocks.IRON_BARS);
            }
         }
      }
   }

   /** Two round turrets that hang on the front corners. */
   private void turrets(int near) {
      for (int s = -1; s <= 1; s += 2) {
         for (int y = 13; y <= 25; y++) {
            double r = y == 13 ? 0.8 : y == 14 ? 1.5 : 2.3;
            for (int x = -3; x <= 3; x++) {
               for (int z = -3; z <= 3; z++) {
                  double d = Math.hypot(x, z);
                  if (d <= r && (d > r - 1.1 || y < 16 || y == 25)) {
                     this.c.set(s * 7 + x, y, near + z, y == 15 || y == 22 ? Blocks.POLISHED_ANDESITE : y == 19 && Math.abs(x) < 1 && z > 0 ? Blocks.IRON_BARS : brick(s * 7 + x, y, near + z));
                  }
               }
            }
         }
         for (int y = 26; y <= 33; y++) {
            double r = 2.9 * (1.0 - (y - 26) / 7.6);
            for (int x = -3; x <= 3; x++) {
               for (int z = -3; z <= 3; z++) {
                  if (Math.hypot(x, z) <= r + 0.1) {
                     this.c.set(s * 7 + x, y, near + z, tile(x, y, z));
                  }
               }
            }
         }
         this.c.set(s * 7, 34, near, Blocks.LIGHTNING_ROD);
      }
   }

   private static Block tile(int x, int y, int z) {
      double h = hash(x, y, z);
      return h > 0.9 ? Blocks.CRACKED_DEEPSLATE_TILES : h > 0.8 ? Blocks.DEEPSLATE_BRICKS : Blocks.DEEPSLATE_TILES;
   }

   private void roof(int near, int far) {
      double mid = (near + far) / 2.0;
      for (int y = 24; y <= 40; y++) {
         double t = (y - 24) / 16.0, hx = 8.4 * Math.pow(1.0 - t, 0.86) + 0.6 * t * 2.0, hz = 4.9 * Math.pow(1.0 - t, 1.12) + 0.3;
         for (int x = -9; x <= 9; x++) {
            for (int z = far - 1; z <= near + 1; z++) {
               double dx = Math.abs(x) - hx, dz = Math.abs(z - mid) - hz;
               if (dx > 0 || dz > 0 || dx < -1.2 && dz < -1.6 && y < 39) {
                  continue;
               }
               this.c.put(x, y, z, tile(x, y, z));
            }
         }
      }
      for (int s = -1; s <= 1; s += 2) {
         this.c.set(s, 41, (int)Math.floor(mid), Blocks.LIGHTNING_ROD);
      }
   }

   /** Where a man sat who took the toll before him. */
   private void booth() {
      int s = this.arr == 0 ? 1 : -1;
      for (int y = 0; y <= 3; y++) {
         for (int x = 8; x <= 10; x++) {
            for (int z = -33; z <= -30; z++) {
               boolean corner = (x == 8 || x == 10) && (z == -33 || z == -30), open = x == 9 && z > -33 && z < -30;
               if (open) {
                  continue;
               }
               this.c.set(s * x, y, z, corner ? Blocks.STRIPPED_SPRUCE_LOG : y == 1 && x == 8 && z == -31 ? Blocks.SPRUCE_TRAPDOOR : y == 2 && x == 8 && z == -31 ? Blocks.AIR : Blocks.SPRUCE_PLANKS);
            }
         }
      }
      BlockState slab = Blocks.DARK_OAK_SLAB.defaultBlockState();
      for (int x = 7; x <= 11; x++) {
         for (int z = -34; z <= -29; z++) {
            this.c.set(s * x, 4, z, x == 9 ? slab.setValue(SlabBlock.TYPE, SlabType.DOUBLE) : x == 7 || x == 11 ? slab : slab.setValue(SlabBlock.TYPE, SlabType.TOP));
         }
      }
      this.c.set(s * 7, 3, -29, Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
      this.c.set(s * 7, 0, -32, Blocks.BARREL);
   }

   private void bank() {
      for (int z = 27; z <= 47; z++) {
         for (int x = -5; x <= 5; x++) {
            double edge = 3.6 + 1.2 * Math.sin(z * 0.5) + hash(x, 531, z);
            if (Math.abs(x) < edge || z < 31) {
               double h = hash(x, 532, z);
               this.c.set(x, -1, z, z < 30 ? paving(x, z) : h > 0.72 ? Blocks.COBBLESTONE : h > 0.6 ? Blocks.MOSSY_COBBLESTONE : h > 0.45 ? Blocks.GRAVEL : h > 0.3 ? Blocks.COARSE_DIRT : Blocks.ANDESITE);
               // gravel would fall if it were dug under
               if (h > 0.45 && h <= 0.6 && z >= 30) {
                  this.c.set(x, -1, z, Blocks.PACKED_MUD);
               }
               this.c.set(x, -2, z, Blocks.COBBLESTONE);
               for (int y = 0; y <= 5; y++) {
                  this.c.air(x, y, z);
               }
            }
         }
      }
      // two posts with lamps, where the bridge begins, and low walls to the cliff
      for (int s = -1; s <= 1; s += 2) {
         for (int y = 0; y <= 3; y++) {
            this.c.set(s * 6, y, 28, y == 3 ? Blocks.CHISELED_STONE_BRICKS : brick(s * 6, y, 28));
         }
         this.c.set(s * 6, 4, 28, Blocks.LANTERN);
         this.c.set(s * 6, 0, 27, Blocks.STONE_BRICKS);
         this.c.set(s * 6, 1, 27, Blocks.STONE_BRICK_SLAB);
         for (int x = 7; x <= 13; x++) {
            for (int y = -1; y <= (x > 11 ? 0 : 1); y++) {
               this.c.set(s * x, y, 28, y == 1 && x > 8 && hash(x, 533, s) > 0.6 ? Blocks.STONE_BRICK_SLAB : brick(s * x, y, 28));
            }
         }
      }
   }

   /** Moss in the corners, and weed that hangs from the bridge. */
   private void moss() {
      for (int z = -33; z <= 26; z++) {
         int half = z < -14 ? 10 : 5;
         for (int s = -1; s <= 1; s += 2) {
            if (hash(s, 541, z) > 0.8 && this.c.empty(s * half, 0, z) && !this.c.empty(s * half, -1, z)) {
               this.c.set(s * half, 0, z, Blocks.MOSS_CARPET);
            }
            int x = s * (z < -14 ? 12 : 7), long_ = 2 + (int)(5 * hash(s, 543, z));
            if (hash(s, 542, z) > 0.45) {
               BlockState vine = Blocks.VINE.defaultBlockState().setValue(s > 0 ? VineBlock.WEST : VineBlock.EAST, true);
               for (int y = -2; y > -2 - long_; y--) {
                  if (this.c.empty(x, y, z) && !this.c.empty(x - s, y, z)) {
                     this.c.set(x, y, z, vine);
                  }
               }
            }
         }
      }
   }
}
