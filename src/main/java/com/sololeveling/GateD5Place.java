package com.sololeveling;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.block.state.properties.WallSide;

/**
 * The hill of the Crows' Assize in blocks: a bare round hill in winter, a road up its west or its east side, a court of
 * drystone and hurdles on top, and one great tree. (docs/gates/d5-crows-assize.md)
 */
final class GateD5Place {
   static final int FOOT = -10, YARD = -7, ROWS = -2, BENCH = 4, BENCHZ = -15;
   static final double COURT = 18.4;
   /** The two yards on the road and the two places before the court: the west ones, mirrored in the east. */
   static final int YARDX = 19, YARDZ = 24, ROWX = 26, ROWZ = 5;
   static final int DOCKZ = 12;
   /** What shines, in arrangement 0: bell, mirror, key. */
   static final int[][] SHINES = {{-11, -8}, {9, 10}, {-12, 8}};
   /** Where the fourth stands, on the way, in the west. */
   static final int[] WAYSIDE = {-25, 13};
   /** The twelve posts: x in arrangement 0, z, and how high. */
   static final int[][] POSTS = new int[12][];

   static {
      for (int i = 0; i < 12; i++) {
         POSTS[i] = new int[] {i < 6 ? 13 : 15, -5 + i % 6 * 2, i < 6 ? 1 : 2};
      }
   }

   private static final BlockState TUFF = Blocks.TUFF.defaultBlockState(), COARSE = Blocks.COARSE_DIRT.defaultBlockState(), ROOTED = Blocks.ROOTED_DIRT.defaultBlockState(), STONE = Blocks.STONE.defaultBlockState(),
      ANDESITE = Blocks.ANDESITE.defaultBlockState(), COBBLE = Blocks.COBBLESTONE.defaultBlockState(), MOSSY = Blocks.MOSSY_COBBLESTONE.defaultBlockState(), MUD = Blocks.PACKED_MUD.defaultBlockState(), PODZOL = Blocks.PODZOL.defaultBlockState();
   private static final BlockState BARK = Blocks.ACACIA_WOOD.defaultBlockState(), SHADE = Blocks.DARK_OAK_WOOD.defaultBlockState();

   private GateD5Place() {
   }

   private static double chance(int x, int y, int z) {
      return Sculpt.hash(x * 7 + 3, y * 5 + 1, z * 11 + 5);
   }

   /** Soft noise, 0 to 1, in patches about so many blocks wide. */
   static double patch(double x, double z, double wide, int seed) {
      x = x / wide + 100;
      z = z / wide + 100;
      int i = (int)Math.floor(x), j = (int)Math.floor(z);
      double u = x - i, w = z - j;
      u = u * u * (3 - 2 * u);
      w = w * w * (3 - 2 * w);
      return (Sculpt.hash(i, j, seed) * (1 - u) + Sculpt.hash(i + 1, j, seed) * u) * (1 - w) + (Sculpt.hash(i, j + 1, seed) * (1 - u) + Sculpt.hash(i + 1, j + 1, seed) * u) * w;
   }

   private static double smooth(double t) {
      t = Math.clamp(t, 0, 1);
      return t * t * (3 - 2 * t);
   }

   /** Which side the way goes: -1 by the west, 1 by the east. */
   static int side(int arr) {
      return arr == 0 ? -1 : 1;
   }

   // ---------------------------------------------------------------- the lie of the land

   /** How far out from the hill's back: up to 19.5 it is the flat top. */
   static double out(double x, double z) {
      return Math.hypot(x, z - Math.clamp(z, -14.0, 0.0));
   }

   /** The road on the west side, from the foot (0) to the gateway (1): x, height, z. */
   static double[] road(double q) {
      double a = Math.toRadians(90 + 90 * q), r = 37 - 18 * q;
      double y = q < .1 ? FOOT : q < .25 ? FOOT + 3 * (q - .1) / .15 : q < .52 ? YARD : q < .77 ? YARD + 5 * (q - .52) / .25 : q < .88 ? ROWS : ROWS + 2 * Math.min(1, (q - .88) / .1);
      return new double[] {Math.cos(a) * r, y, Math.sin(a) * r};
   }

   /** How far from the road (either side of the hill), and how high it is there. */
   private static double[] nearRoad(double x, double z) {
      double best = 99, y = 0;
      double wx = -Math.abs(x);
      for (int i = 0; i <= 120; i++) {
         double[] p = road(i / 120.0);
         double d = Math.hypot(p[0] - wx, p[2] - z);
         if (d < best) {
            best = d;
            y = p[1];
         }
      }
      return new double[] {best, y};
   }

   private static double hill(double x, double z) {
      double d = out(x, z), y;
      if (d <= 19.5) {
         return 0;
      }
      if (d > 43) {
         return Math.max(-29, FOOT - Math.pow(d - 43, 1.45) * .75);
      }
      double t = (d - 19.5) / 16.5;
      y = FOOT * smooth(t) + (patch(x, z, 7, 3) - .5) * 2.4 * Math.min(1, (d - 19.5) / 6) * Math.min(1, Math.max(0, (41 - d) / 5));
      // the crag under the court's south wall
      double crag = Math.min(1, Math.max(0, (15 - Math.abs(x)) / 3));
      if (z > 0 && crag > 0) {
         double cliff = Math.max(FOOT, -7 * Math.min(1, (z - 19) / 2.4) - (z - 21) * .5 + (patch(x, z, 3, 8) - .5) * 3);
         y += (Math.min(y, cliff) - y) * crag;
      }
      return y;
   }

   /** The height of the ground, in halves. */
   static double ground(double x, double z) {
      double y = hill(x, z);
      double wx = Math.abs(x);
      if (out(x, z) > 19.3 && z > -8) {
         y += (FOOT - y) * smooth((6 - Math.hypot(x, z - 37)) / 1.5);
         double yard = Math.hypot(wx - YARDX, z - YARDZ);
         y += (YARD - y) * smooth((11.5 - yard) / 3);
         double rows = Math.max(Math.abs(wx - ROWX) - 5.5, Math.abs(z - ROWZ) - 5.5);
         y += (ROWS - y) * smooth((3 - rows) / 3);
         double[] road = nearRoad(x, z);
         double k = smooth((5.6 - road[0]) / 3.2);
         y += (road[1] - y) * k;
         if (road[0] < 2.6) {
            return Math.round(y * 2) / 2.0;
         }
      }
      return Math.round(y);
   }

   static boolean onRoad(double x, double z) {
      return z > -2 && out(x, z) > 18.5 && nearRoad(x, z)[0] < 2.1 + .5 * patch(x, z, 2, 9);
   }

   /** True where a hunter may be set back on after a fall. */
   static boolean safe(double x, double y, double z) {
      return out(x, z) < 40 && y > FOOT - 1.5;
   }

   /** What may not be dug: the court's floor, the bench, the posts, what shines, and the tree. */
   static boolean kept(int x, int y, int z) {
      if (Math.hypot(x, z) < 20 && y < 0 || Math.abs(x) <= 9 && z <= -11 && z >= -22 && y < 6) {
         return true;
      }
      return Math.hypot(x - GateD5Tree.X, z - GateD5Tree.Z) < 9 || y > 7 || Math.hypot(x, z) < 17 && y < 3 && Math.hypot(x, z - DOCKZ) > 5;
   }

   // ---------------------------------------------------------------- the build

   /** Fences and drystone tops are joined up once all of them stand. */
   private static final class Joined {
      final Map<BlockPos, Block> all = new HashMap<>();

      void add(int x, int y, int z, Block block) {
         this.all.put(new BlockPos(x, y, z), block);
      }

      void lay(FloorCanvas c) {
         for (Map.Entry<BlockPos, Block> e : this.all.entrySet()) {
            BlockPos at = e.getKey();
            BlockState s = e.getValue().defaultBlockState();
            boolean wall = e.getValue() instanceof WallBlock;
            boolean n = this.near(at, Direction.NORTH, wall), o = this.near(at, Direction.EAST, wall), u = this.near(at, Direction.SOUTH, wall), w = this.near(at, Direction.WEST, wall);
            if (wall) {
               s = s.setValue(WallBlock.NORTH_WALL, n ? WallSide.LOW : WallSide.NONE).setValue(WallBlock.EAST_WALL, o ? WallSide.LOW : WallSide.NONE).setValue(WallBlock.SOUTH_WALL, u ? WallSide.LOW : WallSide.NONE)
                  .setValue(WallBlock.WEST_WALL, w ? WallSide.LOW : WallSide.NONE).setValue(WallBlock.UP, !(n && u && !o && !w || o && w && !n && !u));
            } else {
               s = s.setValue(FenceBlock.NORTH, n).setValue(FenceBlock.EAST, o).setValue(FenceBlock.SOUTH, u).setValue(FenceBlock.WEST, w);
            }
            c.set(at.getX(), at.getY(), at.getZ(), s);
         }
      }

      private boolean near(BlockPos at, Direction way, boolean wall) {
         Block other = this.all.get(at.relative(way));
         return other != null && other instanceof WallBlock == wall;
      }
   }

   static void build(FloorCanvas c, int arr) {
      Joined joined = new Joined();
      land(c);
      fellWall(c, joined);
      yards(c, joined);
      rows(c, joined);
      court(c, joined, arr);
      bench(c);
      tree(c);
      closed(c, arr);
      joined.lay(c);
      snow(c);
      lights(c);
   }

   private static BlockState soil(int x, int z, double y) {
      double d = out(x, z), n = patch(x, z, 6, 12), k = chance(x, 0, z);
      if (onRoad(x, z)) {
         return k > .62 ? COBBLE : k > .3 ? ANDESITE : TUFF;
      }
      if (Math.hypot(x, z) < COURT) {
         double t = patch(x, z, 4, 21);
         return Math.hypot(x, z) < 6.2 && Math.hypot(x, z) > 5 || t > .72 ? k > .5 ? ANDESITE : TUFF : t < .3 ? COARSE : k > .22 ? MUD : COARSE;
      }
      double steep = Math.max(Math.abs(ground(x + 1, z) - ground(x - 1, z)), Math.abs(ground(x, z + 1) - ground(x, z - 1)));
      if (steep > 2.4 || n > .74 && d > 21) {
         return k > .7 ? ANDESITE : k > .12 ? STONE : COBBLE;
      }
      double heath = patch(x, z, 9, 33);
      if (heath > .66) {
         return k > .3 ? PODZOL : ROOTED;
      }
      return n > .52 ? k > .16 ? TUFF : COARSE : n > .3 ? k > .45 ? COARSE : k > .2 ? TUFF : ROOTED : k > .25 ? ROOTED : COARSE;
   }

   private static BlockState half(BlockState full) {
      Block slab = full.is(Blocks.COBBLESTONE) ? Blocks.COBBLESTONE_SLAB : full.is(Blocks.ANDESITE) ? Blocks.ANDESITE_SLAB : Blocks.TUFF_SLAB;
      return slab.defaultBlockState();
   }

   private static void land(FloorCanvas c) {
      for (int x = -53; x <= 53; x++) {
         for (int z = -67; z <= 53; z++) {
            double cx = x + .5, cz = z + .5;
            if (out(cx, cz) > 52.5) {
               continue;
            }
            double y = ground(cx, cz), low = y;
            for (int k = 0; k < 4; k++) {
               low = Math.min(low, ground(cx + (k == 0 ? 1 : k == 1 ? -1 : 0), cz + (k == 2 ? 1 : k == 3 ? -1 : 0)));
            }
            int top = (int)Math.floor(y);
            BlockState soil = soil(x, z, y);
            if (y - top > .2) {
               c.set(x, top, z, half(soil));
            }
            c.set(x, top - 1, z, soil);
            for (int h = top - 2; h >= Math.max(-30, (int)Math.floor(low) - 2); h--) {
               c.set(x, h, z, out(cx, cz) > 43 || chance(x, h, z) > .4 ? STONE : ANDESITE);
            }
            if (y == top && out(cx, cz) < 41 && Math.hypot(cx, cz) > COURT + 1 && !onRoad(cx, cz) && chance(x, 9, z) > .985 && (soil == COARSE || soil == ROOTED || soil == PODZOL)) {
               c.set(x, top, z, Blocks.DEAD_BUSH.defaultBlockState());
            }
         }
      }
   }

   private static BlockState dry(int x, int y, int z) {
      double k = chance(x, y, z);
      return k > .68 ? MOSSY : k > .34 ? COBBLE : k > .1 ? ANDESITE : STONE;
   }

   /** One stack of a drystone wall, so many high, from what is ground there; its top broken. */
   private static void stack(FloorCanvas c, Joined joined, int x, int z, int high, int seed) {
      int y0 = (int)Math.floor(ground(x + .5, z + .5));
      double lost = patch(x, z, 5, seed);
      int h = high - (lost > .74 ? 1 : 0);
      for (int y = y0 - 1; y < y0 + h; y++) {
         c.set(x, y, z, dry(x, y, z));
      }
      double k = chance(x, 77, z);
      if (lost < .6) {
         joined.add(x, y0 + h, z, k > .5 ? Blocks.COBBLESTONE_WALL : k > .25 ? Blocks.MOSSY_COBBLESTONE_WALL : Blocks.ANDESITE_WALL);
      } else if (k > .4) {
         c.set(x, y0 + h, z, k > .7 ? Blocks.COBBLESTONE_SLAB : Blocks.ANDESITE_SLAB);
      }
   }

   private static void fellWall(FloorCanvas c, Joined joined) {
      for (int x = -44; x <= 44; x++) {
         for (int z = -58; z <= 44; z++) {
            double d = out(x + .5, z + .5);
            if (d >= 41.5 && d < 42.6 && !(z > 0 && Math.abs(x) < 3)) {
               stack(c, joined, x, z, 2, 41);
            }
         }
      }
      // the gap they came through: two old gateposts
      for (int s = -1; s <= 1; s += 2) {
         for (int y = FOOT; y < FOOT + 4; y++) {
            c.set(s * 3, y, 41, y == FOOT + 3 ? Blocks.STRIPPED_SPRUCE_WOOD.defaultBlockState() : Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState());
         }
      }
   }

   private static void yards(FloorCanvas c, Joined joined) {
      // the Fold, in the west
      for (int x = -29; x <= -9; x++) {
         for (int z = 14; z <= 34; z++) {
            double d = Math.hypot(x + .5 + YARDX, z + .5 - YARDZ);
            if (d >= 7.6 && d < 8.7 && nearRoad(x + .5, z + .5)[0] > 2.3) {
               stack(c, joined, x, z, 2, 43);
            } else if (d < 7.4 && chance(x, 3, z) > .3 && !onRoad(x + .5, z + .5)) {
               c.set(x, YARD - 1, z, chance(x, 4, z) > .5 ? MUD : COARSE);
            }
         }
      }
      // a stone trough and a rack
      for (int x = -25; x <= -23; x++) {
         c.set(x, YARD, 28, x == -24 ? Blocks.STONE_BRICK_SLAB.defaultBlockState() : Blocks.STONE_BRICKS.defaultBlockState());
      }
      for (int i = 0; i < 4; i++) {
         joined.add(-14 + i, YARD, 21, Blocks.SPRUCE_FENCE);
      }
      // the Stones, in the east
      for (int i = 0; i < 9; i++) {
         double a = Math.toRadians(i * 40 + 12), px = YARDX + Math.cos(a) * 7, pz = YARDZ + Math.sin(a) * 7;
         if (nearRoad(px, pz)[0] < 2.8) {
            continue;
         }
         int x = (int)Math.floor(px), z = (int)Math.floor(pz), h = i == 0 ? 3 : 3 + (int)(chance(i, 5, 5) * 4), y0 = (int)Math.floor(ground(px, pz));
         boolean along = i % 2 == 0;
         for (int y = y0 - 1; y < y0 + h; y++) {
            BlockState s = chance(i, y, 8) > .8 ? Blocks.CALCITE.defaultBlockState() : chance(i, y, 9) > .5 ? STONE : ANDESITE;
            int lean = y - y0 > 2 ? 1 : 0;
            c.set(x + lean, y, z, s);
            if (y < y0 + h - 1) {
               c.set(x + lean + (along ? 1 : 0), y, z + (along ? 0 : 1), chance(i, y, 10) > .6 ? TUFF : STONE);
            } else {
               c.set(x + lean + (along ? 1 : 0), y, z + (along ? 0 : 1), Blocks.STONE_SLAB.defaultBlockState());
            }
         }
      }
      // one that fell
      for (int i = 0; i < 5; i++) {
         c.set(YARDX - 3 + i, YARD, YARDZ + 4, i == 4 ? Blocks.STONE_SLAB.defaultBlockState() : i % 2 == 0 ? STONE : ANDESITE);
      }
   }

   private static BlockState stair(Block block, Direction back) {
      return block.defaultBlockState().setValue(StairBlock.FACING, back);
   }

   private static void rows(FloorCanvas c, Joined joined) {
      // the Gallery: three rows, each a step higher, looking over the wall
      for (int row = 0; row < 3; row++) {
         int x = -26 - row * 2;
         for (int z = 1; z <= 9; z++) {
            for (int y = ROWS - 1; y < ROWS + row; y++) {
               c.set(x, y, z, dry(x, y, z));
               c.set(x - 1, y, z, dry(x - 1, y, z));
            }
            c.set(x, ROWS + row, z, z == 5 ? Blocks.SPRUCE_SLAB.defaultBlockState() : stair(Blocks.SPRUCE_STAIRS, Direction.WEST));
            c.set(x - 1, ROWS + row, z, z == 5 ? dry(x, row, z) : Blocks.SPRUCE_SLAB.defaultBlockState());
         }
      }
      for (int z = 0; z <= 10; z++) {
         stack(c, joined, -32, z, 4, 47);
      }
      // the Pens: hurdles to and fro, for those who are still waiting
      for (int k = 0; k < 4; k++) {
         int z = 1 + k * 3;
         for (int x = k % 2 == 0 ? 24 : 26; x <= (k % 2 == 0 ? 30 : 32); x++) {
            joined.add(x, ROWS, z, Blocks.SPRUCE_FENCE);
         }
      }
      for (int z = 1; z <= 10; z++) {
         joined.add(32, ROWS, z, Blocks.SPRUCE_FENCE);
      }
      // where the fourth shining thing stands, on either side
      for (int s = -1; s <= 1; s += 2) {
         int x = -s * WAYSIDE[0], y = (int)Math.floor(ground(x + .5, WAYSIDE[1] + .5));
         c.set(x, y - 1, WAYSIDE[1], dry(x, y - 1, WAYSIDE[1]));
         c.set(x, y, WAYSIDE[1], dry(x, y, WAYSIDE[1]));
         c.set(x, y + 1, WAYSIDE[1], Blocks.COBBLESTONE_SLAB.defaultBlockState());
      }
   }

   private static void court(FloorCanvas c, Joined joined, int arr) {
      int m = arr == 0 ? 1 : -1, open = side(arr);
      for (int x = -20; x <= 19; x++) {
         for (int z = -20; z <= 19; z++) {
            double cx = x + .5, cz = z + .5, d = Math.hypot(cx, cz);
            if (d < 17.8 || d >= 19 || z < -10 && Math.abs(cx) < 12.6) {
               continue;
            }
            if (Math.abs(cz) < 2.1) {
               if (x > 0 == open > 0) {
                  continue;
               }
               // walled up, and badly
               for (int y = 0; y < 3; y++) {
                  c.set(x, y, z, chance(x, y, z) > .3 ? COBBLE : Blocks.COBBLED_DEEPSLATE.defaultBlockState());
               }
               continue;
            }
            stack(c, joined, x, z, z > 12 ? 2 : 3, 51);
         }
      }
      // gateposts
      for (int s = -1; s <= 1; s += 2) {
         for (int k = -1; k <= 1; k += 2) {
            int x = s > 0 ? 18 : -19, z = k > 0 ? 2 : -3;
            for (int y = -1; y < 5; y++) {
               c.set(x, y, z, y == 4 ? Blocks.STRIPPED_SPRUCE_WOOD.defaultBlockState() : Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState());
            }
         }
      }
      // the dock: hurdles in a half ring, open to the bench
      for (int x = -4; x <= 4; x++) {
         for (int z = DOCKZ - 1; z <= DOCKZ + 4; z++) {
            double d = Math.hypot(x, z - DOCKZ);
            if (d >= 3.4 && d < 4.45 && (Math.abs(x) < 4 || z >= DOCKZ)) {
               joined.add(x, 0, z, Blocks.SPRUCE_FENCE);
            }
         }
      }
      // twelve posts
      for (int[] p : POSTS) {
         int x = p[0] * m;
         c.set(x, -1, p[1], COBBLE);
         for (int y = 0; y < p[2]; y++) {
            c.set(x, y, p[1], Blocks.SPRUCE_FENCE.defaultBlockState());
         }
      }
      // cairns for what shines
      for (int[] p : SHINES) {
         int x = p[0] * m;
         c.set(x, 0, p[1], dry(x, 0, p[1]));
         c.set(x, 1, p[1], Blocks.COBBLESTONE_SLAB.defaultBlockState());
         c.set(x + 1, 0, p[1], Blocks.ANDESITE_SLAB.defaultBlockState());
         c.set(x, 0, p[1] + 1, Blocks.COBBLESTONE_SLAB.defaultBlockState());
      }
   }

   /** Fieldstones, four high, a slab of slate for a desk, and steps behind. */
   private static void bench(FloorCanvas c) {
      for (int x = -8; x <= 8; x++) {
         for (int z = -17; z <= -12; z++) {
            boolean corner = Math.abs(x) == 8 && (z == -12 || z == -17);
            for (int y = 0; y < BENCH; y++) {
               boolean skin = Math.abs(x) >= 7 || z == -12 || z == -17 || y == BENCH - 1;
               if (skin && !(corner && y > 2)) {
                  c.set(x, y, z, y == BENCH - 1 ? Blocks.POLISHED_ANDESITE.defaultBlockState() : chance(x, y, z) > .72 ? Blocks.STONE_BRICKS.defaultBlockState() : dry(x, y, z));
               }
            }
         }
         if (Math.abs(x) <= 6) {
            c.set(x, 0, -11, Math.abs(x) == 6 ? Blocks.STONE_BRICK_SLAB.defaultBlockState() : stair(Blocks.STONE_BRICK_STAIRS, Direction.NORTH));
         }
         if (Math.abs(x) <= 4) {
            c.set(x, BENCH, -12, Math.abs(x) == 4 ? Blocks.COBBLED_DEEPSLATE.defaultBlockState() : Blocks.POLISHED_DEEPSLATE_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.TOP));
            if (Math.abs(x) == 4) {
               c.set(x, BENCH + 1, -12, Blocks.POLISHED_DEEPSLATE_SLAB.defaultBlockState());
            }
         }
      }
      // buttresses, and the way up at the back
      for (int s = -1; s <= 1; s += 2) {
         for (int y = 0; y < 3; y++) {
            c.set(s * 7, y, -11, y == 2 ? Blocks.COBBLESTONE_SLAB.defaultBlockState() : dry(s * 7, y, -11));
         }
      }
      for (int x = -2; x <= 2; x++) {
         for (int k = 0; k < 4; k++) {
            c.set(x, 3 - k, -18 - k, stair(Blocks.COBBLESTONE_STAIRS, Direction.SOUTH));
            for (int y = 0; y < 3 - k; y++) {
               c.set(x, y, -18 - k, dry(x, y, -18 - k));
            }
         }
      }
   }

   private static void tree(FloorCanvas c) {
      for (GateD5Tree.Bough b : GateD5Tree.boughs()) {
         if (b.thick() < .95) {
            continue;
         }
         double[] a = b.a(), e = b.b();
         double l = Math.sqrt(Math.pow(e[0] - a[0], 2) + Math.pow(e[1] - a[1], 2) + Math.pow(e[2] - a[2], 2));
         int n = (int)Math.ceil(l * 2);
         for (int i = 0; i <= n; i++) {
            double t = i / (double)n;
            log(c, a[0] + (e[0] - a[0]) * t, a[1] + (e[1] - a[1]) * t, a[2] + (e[2] - a[2]) * t, (b.w0() + (b.w1() - b.w0()) * t) / 2 * (b.deep() == 0 ? 1.08 : 1));
         }
      }
      // roots
      for (int i = 0; i < 9; i++) {
         double q = Math.PI * 2 * i / 9 + .3;
         if (Math.abs(Math.atan2(Math.cos(q), -Math.sin(q))) < .3) {
            continue;
         }
         for (double t = 0; t <= 1; t += .06) {
            double r = 2.4 + 7 * t, w = q + .25 * t;
            log(c, GateD5Tree.X + Math.cos(w) * r, 3.6 * (1 - t) * (1 - t) - .6 * t, GateD5Tree.Z + Math.sin(w) * r, 1.3 - .8 * t);
         }
      }
      // the hollow, on the side nobody sees
      c.clear(-1, 0, -33, 1, 2, -30);
      c.air(0, 3, -31);
      for (int s = -1; s <= 1; s += 2) {
         for (int y = -1; y < 4; y++) {
            c.set(s * 2, y, -31, BARK);
            c.set(s * 2, y, -30, SHADE);
         }
         c.set(s * 2, 0, -32, BARK);
      }
      for (int x = -1; x <= 1; x++) {
         c.set(x, 3 + (x == 0 ? 1 : 0), -31, BARK);
         c.set(x, 3 + (x == 0 ? 1 : 0), -30, SHADE);
         c.set(x, -1, -31, Blocks.ROOTED_DIRT.defaultBlockState());
         c.set(x, 0, -29, SHADE);
         c.set(x, 1, -29, SHADE);
         c.set(x, 2, -29, SHADE);
      }
   }

   private static void log(FloorCanvas c, double x, double y, double z, double r) {
      int n = (int)Math.ceil(r);
      if (r < .72) {
         bark(c, (int)Math.floor(x), (int)Math.floor(y), (int)Math.floor(z));
         return;
      }
      for (int i = -n; i <= n; i++) {
         for (int j = -n; j <= n; j++) {
            for (int k = -n; k <= n; k++) {
               int bx = (int)Math.floor(x) + i, by = (int)Math.floor(y) + j, bz = (int)Math.floor(z) + k;
               double d = Math.sqrt(Math.pow(bx + .5 - x, 2) + Math.pow(by + .5 - y, 2) + Math.pow(bz + .5 - z, 2));
               if (d <= r && d > r - 2.3) {
                  bark(c, bx, by, bz);
               }
            }
         }
      }
   }

   private static void bark(FloorCanvas c, int x, int y, int z) {
      c.set(x, y, z, patch(x + y * .3, z + y * .2, 2.6, 61) > .62 ? SHADE : BARK);
   }

   /** The road that is not the way: a great bough has come down over it. */
   private static void closed(FloorCanvas c, int arr) {
      int s = -side(arr);
      double[] p = road(.12);
      double x = -p[0] * s, z = p[2];
      if (s < 0) {
         x = p[0];
      } else {
         x = -p[0];
      }
      for (double t = -1; t <= 1.001; t += .05) {
         double lx = x + s * 1.5 + t * 1.5 * s, lz = z + t * 6.5, y = ground(lx, lz) + 1 + .8 * (1 - t * t);
         log(c, lx, y, lz, 1.15 - .3 * t);
      }
      for (int i = 0; i < 6; i++) {
         double a = i * 1.7, lx = x + s * 1.5, lz = z - 4 + i * 1.7;
         for (double t = 0; t < 1; t += .1) {
            double qx = lx + Math.cos(a) * t * 3, qz = lz + Math.sin(a) * t * 2;
            log(c, qx, ground(lx, lz) + 1.6 + t * (1.5 + i % 3), qz, .6);
         }
      }
   }

   /** A little snow, where the wind cannot get at it: east of whatever stands. */
   private static void snow(FloorCanvas c) {
      for (int x = -40; x <= 40; x++) {
         for (int z = -54; z <= 40; z++) {
            double cx = x + .5, cz = z + .5;
            if (out(cx, cz) > 41 || onRoad(cx, cz) || Math.hypot(cx, cz) < 15.5) {
               continue;
            }
            double y = ground(cx, cz);
            int top = (int)Math.floor(y);
            if (y != top || !c.empty(x, top, z) || c.empty(x, top - 1, z)) {
               continue;
            }
            boolean lee = !c.empty(x - 1, top, z) || !c.empty(x - 2, top, z) && chance(x, 5, z) > .35;
            if (lee && patch(x, z, 5, 71) > .34 || patch(x, z, 6, 72) > .86) {
               c.set(x, top, z, Blocks.SNOW.defaultBlockState());
            }
         }
      }
   }

   private static void glow(FloorCanvas c, int x, int y, int z, int level) {
      if (c.empty(x, y, z)) {
         c.set(x, y, z, Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL, level));
      }
   }

   private static void lights(FloorCanvas c) {
      for (int x = -48; x <= 48; x += 6) {
         for (int z = -60; z <= 48; z += 6) {
            if (out(x, z) < 50) {
               glow(c, x, (int)Math.floor(ground(x + .5, z + .5)) + 4, z, 14);
            }
         }
      }
      // among the boughs
      for (int x = -30; x <= 36; x += 7) {
         for (int z = -54; z <= 4; z += 7) {
            for (int y = 12; y <= 54; y += 7) {
               if (Math.hypot(Math.hypot(x - 4, z + 26) / 34, (y - 32) / 24.0) < 1) {
                  glow(c, x, y, z, 14);
               }
            }
         }
      }
   }

   static List<Block> stone() {
      return List.of(Blocks.COBBLESTONE, Blocks.MOSSY_COBBLESTONE, Blocks.ACACIA_WOOD, Blocks.ANDESITE);
   }
}
