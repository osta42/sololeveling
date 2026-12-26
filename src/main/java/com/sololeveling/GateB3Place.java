package com.sololeveling;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.BarrierBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;

/**
 * The lake and the two worlds at it. Only the upper one is thought out here; {@link #build} lays each of its blocks a second time under
 * the water, turned over: y becomes -2 - y. Between them, at -1, lies one layer of barrier with water in it, which carries whoever walks.
 */
final class GateB3Place {
   static final int X = 62, NORTH = -61, SOUTH = 60;
   /** The water's own layer. */
   static final int WATER = -1;
   /** The bridge: its middle, and its half ring. */
   static final double BRIDGE = -43.5, RING = 20;
   /** The Twins' water. */
   static final double TWINS_Z = -22, TWINS = 20;
   /** The flat rocks in it: x, z. */
   static final int[][] ROCKS = {{-11, -16}, {11, -14}, {1, -29}, {-13, -31}, {14, -30}};

   record Area(double x, double z, double r) {
      double far(double px, double pz) {
         return Math.hypot(px - this.x, pz - this.z) / this.r;
      }
   }

   private static final GateB3Place[] BOTH = {new GateB3Place(0), new GateB3Place(1)};
   /** 1 when the first area lies in the west, -1 in the east. */
   final int side;
   final Area first, second, reeds, stilts, islet;
   /** Mud banks: x, z, reach. Reed beds: x, z. Houses: x, z, 1 when its door looks south and -1 north. */
   final double[][] banks, beds;
   final int[][] houses;

   private GateB3Place(int arrangement) {
      this.side = arrangement == 0 ? 1 : -1;
      int s = this.side;
      this.first = new Area(-27 * s, 20, 14);
      this.second = new Area(28 * s, 0, 14);
      this.reeds = arrangement == 0 ? this.first : this.second;
      this.stilts = arrangement == 0 ? this.second : this.first;
      this.islet = new Area(-34 * s, -14, 6);
      double x = this.reeds.x, z = this.reeds.z;
      this.banks = new double[][] {{x - 9, z - 7, 2.6}, {x + 9, z + 6, 2.3}, {x - 2, z + 11, 2.8}, {x + 6, z - 11, 2.1}};
      this.beds = new double[][] {{x - 11, z - 3}, {x - 8, z - 10}, {x - 12, z + 5}, {x - 5, z + 12.5}, {x + 2, z + 13}, {x + 10, z + 10}, {x + 12.5, z + 3}, {x + 9, z - 9}, {x + 3, z - 13}, {x - 3, z - 12}, {x + 12, z - 4}, {x - 10, z + 10}};
      int hx = (int)this.stilts.x, hz = (int)this.stilts.z;
      this.houses = new int[][] {{hx - 9, hz - 8, 1}, {hx + 8, hz - 9, 1}, {hx - 8, hz + 8, -1}, {hx + 9, hz + 8, -1}};
   }

   static GateB3Place of(int arrangement) {
      return BOTH[arrangement & 1];
   }

   // ---------------------------------------------------------------- where the ground is

   /** How far out from the water's edge, in blocks: below 0 is lake. */
   static double shore(double x, double z) {
      double d;
      if (z < 0) {
         double t = Math.clamp((-z - 26) / 26, 0.0, 1.0);
         d = Math.abs(x) - (48 - 17 * t * t * (3 - 2 * t));
      } else {
         d = (Math.pow(Math.pow(Math.abs(x) / 48, 2.7) + Math.pow(z / 51, 2.7), 1 / 2.7) - 1) * 48;
      }
      return d + 3.4 * (noise(x, z, 11, 1) - 0.5) + 1.4 * (noise(x, z, 4, 2) - 0.5);
   }

   /** The top block of the land here, or -1 for water. */
   static int land(int x, int z) {
      double d = shore(x, z);
      if (d <= 0) {
         return WATER;
      }
      double h = d < 3 ? d * 0.35 : 1 + Math.pow(d - 3, 1.22) * 1.05 + (noise(x, z, 9, 3) - 0.5) * Math.min(7, d * 0.7);
      // the hills are round, not peaks
      double most = 17 + 8 * noise(x, z, 17, 7);
      h = h > most * 0.6 ? most * 0.6 + most * 0.55 * (1 - Math.exp(-(h - most * 0.6) / (most * 0.55))) : h;
      // a hollow behind the jetty, where a path would go on
      double gap = Math.clamp((Math.abs(x) - 5) / 7.0, 0.0, 1.0);
      return z > 40 ? (int)Math.floor(h * (0.25 + 0.75 * gap)) : (int)Math.floor(h);
   }

   static double noise(double x, double z, double size, int seed) {
      x /= size;
      z /= size;
      int i = (int)Math.floor(x), j = (int)Math.floor(z);
      double u = x - i, w = z - j;
      u = u * u * (3 - 2 * u);
      w = w * w * (3 - 2 * w);
      return (hash(i, j, seed) * (1 - u) + hash(i + 1, j, seed) * u) * (1 - w) + (hash(i, j + 1, seed) * (1 - u) + hash(i + 1, j + 1, seed) * u) * w;
   }

   static double hash(int a, int b, int c) {
      int h = a * 374761393 + b * 668265263 + c * 1274126177;
      h = (h ^ h >>> 13) * 1103515245;
      return ((h ^ h >>> 16) & 0xFFFF) / 65536.0;
   }

   static boolean jetty(double x, double z) {
      return Math.abs(x) < 4 && z > 39;
   }

   /** Where a hunter who has fallen, or strayed, may stand: the lake and what is in it, and the first steps of its shore. */
   boolean safe(double x, double y, double z) {
      if (Math.abs(x) > X || z < NORTH + 1 || z > SOUTH) {
         return false;
      }
      double d = shore(x, z);
      return y > -1.4 && (d < 0 ? y < 16 : jetty(x, z) || d < 7 && y < 14);
   }

   /** Out on the open lake, with this much room to every side. */
   boolean open(double x, double z, double room) {
      if (Math.abs(x) > X - 4 || z < BRIDGE + 4 || shore(x, z) > -room || jetty(x, z + room)) {
         return false;
      }
      if (this.islet.far(x, z) * this.islet.r < 5.6 + room) {
         return false;
      }
      for (double[] b : this.banks) {
         if (Math.hypot(b[0] - x, b[1] - z) < b[2] + room) {
            return false;
         }
      }
      for (int[] h : this.houses) {
         if (Math.abs(h[0] - x) < 4.5 + room && Math.abs(h[1] - z) < 4 + room) {
            return false;
         }
      }
      return true;
   }

   // ---------------------------------------------------------------- the upper world

   private final class Upper {
      final Map<Long, BlockState> all = new TreeMap<>();
      /** What is otherwise below. */
      final Map<Long, BlockState> under = new HashMap<>();

      void set(int x, int y, int z, BlockState state) {
         if (Math.abs(x) <= X && z >= NORTH && z <= SOUTH && y >= WATER) {
            this.all.put(BlockPos.asLong(x, y, z), state);
         }
      }

      void set(int x, int y, int z, Block block) {
         this.set(x, y, z, block.defaultBlockState());
      }

      /** Only where nothing is yet. */
      void put(int x, int y, int z, Block block) {
         if (!this.all.containsKey(BlockPos.asLong(x, y, z))) {
            this.set(x, y, z, block);
         }
      }

      void leaf(int x, int y, int z, Block block) {
         if (!this.all.containsKey(BlockPos.asLong(x, y, z))) {
            this.set(x, y, z, block.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true).setValue(LeavesBlock.DISTANCE, 1));
         }
      }

      void fill(int x0, int y0, int z0, int x1, int y1, int z1, Block block) {
         for (int x = x0; x <= x1; x++) {
            for (int y = y0; y <= y1; y++) {
               for (int z = z0; z <= z1; z++) {
                  this.set(x, y, z, block);
               }
            }
         }
      }
   }

   static BlockState slab(Block block, boolean top) {
      return block.defaultBlockState().setValue(SlabBlock.TYPE, top ? SlabType.TOP : SlabType.BOTTOM);
   }

   static BlockState stair(Block block, Direction to) {
      return block.defaultBlockState().setValue(StairBlock.FACING, to);
   }

   static BlockState log(Block block, Direction.Axis axis) {
      return block.defaultBlockState().setValue(RotatedPillarBlock.AXIS, axis);
   }

   static BlockState water() {
      return Blocks.BARRIER.defaultBlockState().setValue(BarrierBlock.WATERLOGGED, true);
   }

   /** The same block upside down. */
   static BlockState over(BlockState s) {
      if (s.hasProperty(SlabBlock.TYPE) && s.getValue(SlabBlock.TYPE) != SlabType.DOUBLE) {
         return s.setValue(SlabBlock.TYPE, s.getValue(SlabBlock.TYPE) == SlabType.TOP ? SlabType.BOTTOM : SlabType.TOP);
      }
      if (s.hasProperty(StairBlock.HALF)) {
         return s.setValue(StairBlock.HALF, s.getValue(StairBlock.HALF) == Half.TOP ? Half.BOTTOM : Half.TOP);
      }
      if (s.hasProperty(LanternBlock.HANGING)) {
         return s.setValue(LanternBlock.HANGING, !s.getValue(LanternBlock.HANGING));
      }
      return s;
   }

   void build(FloorCanvas canvas) {
      Upper u = new Upper();
      this.ground(u);
      this.bridge(u);
      this.jetty(u);
      this.banks(u);
      for (int i = 0; i < this.houses.length; i++) {
         this.house(u, this.houses[i][0], this.houses[i][1], this.houses[i][2], i);
      }
      this.walks(u);
      this.islet(u);
      for (int[] r : ROCKS) {
         rock(u, r[0], r[1]);
      }
      this.trees(u);
      // the water
      for (int x = -X; x <= X; x++) {
         for (int z = NORTH; z <= SOUTH; z++) {
            if (land(x, z) == WATER) {
               u.all.putIfAbsent(BlockPos.asLong(x, WATER, z), water());
            }
         }
      }
      u.all.forEach((at, state) -> {
         int x = BlockPos.getX(at), y = BlockPos.getY(at), z = BlockPos.getZ(at);
         canvas.set(x, y, z, state);
         if (y > WATER) {
            canvas.set(x, -2 - y, z, u.under.containsKey(at) ? u.under.get(at) : over(state));
         }
      });
      // where the lake runs on to the sky, and round the hills: nobody walks out of the morning
      for (int x = -X; x <= X; x++) {
         for (int y = 0; y < 12; y++) {
            if (canvas.empty(x, y, NORTH)) {
               canvas.set(x, y, NORTH, Blocks.BARRIER);
            }
         }
      }
   }

   private void ground(Upper u) {
      for (int x = -X; x <= X; x++) {
         for (int z = NORTH; z <= SOUTH; z++) {
            int top = land(x, z);
            if (top == WATER) {
               continue;
            }
            int low = top;
            for (Direction d : Direction.Plane.HORIZONTAL) {
               low = Math.min(low, land(x + d.getStepX(), z + d.getStepZ()));
            }
            for (int y = Math.min(top, low + 1); y <= top; y++) {
               u.set(x, y, z, earth(x, y, z, top));
            }
            if (low == WATER) {
               u.set(x, WATER, z, earth(x, WATER, z, top));
            }
         }
      }
   }

   private static Block earth(int x, int y, int z, int top) {
      double n = noise(x + y * 0.7, z - y * 0.4, 5, 5), m = hash(x, z, 6 + y);
      if (top <= 1) {
         return n > 0.62 ? Blocks.MOSS_BLOCK : m > 0.7 ? Blocks.DIORITE : m > 0.35 ? Blocks.CLAY : Blocks.ANDESITE;
      }
      if (y < top) {
         return m > 0.75 ? Blocks.TUFF : n > 0.55 ? Blocks.STONE : Blocks.ANDESITE;
      }
      if (n > 0.56) {
         return m > 0.55 ? Blocks.ANDESITE : m > 0.12 ? Blocks.STONE : Blocks.DIORITE;
      }
      return m > 0.93 ? Blocks.MOSSY_COBBLESTONE : Blocks.MOSS_BLOCK;
   }

   /** Half a ring of pale stone. The other half is under it. */
   private void bridge(Upper u) {
      for (int x = -26; x <= 26; x++) {
         for (int y = WATER; y <= 26; y++) {
            double r = Math.hypot(x, y + 1), a = Math.toDegrees(Math.atan2(y + 1, x));
            for (int z = -47; z <= -40; z++) {
               boolean edge = z == -47 || z == -40;
               boolean rib = Math.abs(((a + 7.5) % 15 + 15) % 15 - 7.5) < 1.5;
               double m = hash(x, y, z);
               if (r >= RING && r < RING + 2 && !edge) {
                  u.set(x, y, z, m > 0.86 ? Blocks.CALCITE : m > 0.12 ? r < RING + 1 ? Blocks.POLISHED_DIORITE : Blocks.STONE_BRICKS : Blocks.CRACKED_STONE_BRICKS);
               } else if (edge && r >= RING - 0.6 && r < RING + 2.6) {
                  u.set(x, y, z, r < RING + 0.4 ? Blocks.CALCITE : rib ? Blocks.CHISELED_STONE_BRICKS : m > 0.2 ? Blocks.STONE_BRICKS : Blocks.MOSSY_STONE_BRICKS);
               } else if (edge && rib && r >= RING + 2.6 && r < RING + 4.2) {
                  u.set(x, y, z, Blocks.POLISHED_DIORITE);
               } else if (edge && r >= RING + 2.6 && r < RING + 3.4) {
                  u.set(x, y, z, Blocks.STONE_BRICK_WALL);
               }
            }
         }
      }
      // feet of piled stone where it stands in the water
      for (int s = -1; s <= 1; s += 2) {
         for (int x = 17; x <= 27; x++) {
            for (int z = -50; z <= -37; z++) {
               double r = Math.max(Math.abs(x - 21.5) / 5.4, Math.abs(z + 43.5) / 6.4) + 0.16 * hash(x * s, z, 9);
               int top = r < 0.72 ? 1 : r < 0.9 ? 0 : r < 1.05 ? WATER : -2;
               for (int y = WATER; y <= top; y++) {
                  u.put(x * s, y, z, hash(x * s, y, z) > 0.4 ? Blocks.ANDESITE : Blocks.MOSSY_COBBLESTONE);
               }
            }
         }
      }
   }

   private static BlockState deck(int x, int z) {
      return hash(x / 2, z, 4) > 0.8 ? log(Blocks.STRIPPED_BIRCH_LOG, Direction.Axis.X) : Blocks.BIRCH_PLANKS.defaultBlockState();
   }

   private void jetty(Upper u) {
      for (int z = 40; z <= SOUTH; z++) {
         for (int x = -3; x <= 3; x++) {
            u.set(x, 0, z, Math.abs(x) == 3 ? log(Blocks.STRIPPED_BIRCH_LOG, Direction.Axis.Z) : deck(x, z));
            for (int y = 1; y < 8; y++) {
               u.all.remove(BlockPos.asLong(x, y, z));
            }
         }
         if (z % 6 == 4) {
            for (int s = -1; s <= 1; s += 2) {
               u.set(4 * s, WATER, z, Blocks.SPRUCE_LOG);
               u.set(4 * s, 0, z, Blocks.SPRUCE_LOG);
               u.set(4 * s, 1, z, Blocks.SPRUCE_LOG);
            }
         }
      }
      for (int x = -2; x <= 2; x++) {
         u.set(x, 0, 39, slab(Blocks.BIRCH_SLAB, false));
      }
      for (int s = -1; s <= 1; s += 2) {
         u.set(4 * s, 2, 40, Blocks.SPRUCE_FENCE);
         u.set(4 * s, 3, 40, Blocks.LANTERN);
         u.set(4 * s, 2, 52, Blocks.SPRUCE_FENCE);
         u.set(4 * s, 3, 52, Blocks.LANTERN);
      }
   }

   private void banks(Upper u) {
      for (double[] b : this.banks) {
         for (int x = (int)(b[0] - b[2] - 2); x <= b[0] + b[2] + 2; x++) {
            for (int z = (int)(b[1] - b[2] - 2); z <= b[1] + b[2] + 2; z++) {
               double d = Math.hypot(x - b[0], z - b[1]) + 1.1 * hash(x, z, 12);
               if (d < b[2] + 0.9) {
                  u.set(x, WATER, z, hash(x, z, 13) > 0.5 ? Blocks.MUD : Blocks.MOSS_BLOCK);
               }
               if (d < b[2] * 0.62) {
                  u.set(x, 0, z, hash(x, z, 14) > 0.35 ? Blocks.MOSS_BLOCK : Blocks.MUD);
               }
            }
         }
      }
   }

   /** Four walls on posts, three blocks over the water. Above its windows are dark; below they are lit. */
   private void house(Upper u, int cx, int cz, int door, int k) {
      int floor = 3;
      for (int x = -4; x <= 4; x++) {
         for (int z = -4; z <= 4; z++) {
            boolean rim = Math.abs(x) == 4 || Math.abs(z) == 4;
            u.set(cx + x, floor, cz + z, rim ? log(Blocks.STRIPPED_BIRCH_LOG, Math.abs(z) == 4 ? Direction.Axis.X : Direction.Axis.Z) : Blocks.BIRCH_PLANKS.defaultBlockState());
            if (Math.abs(x) == 3 && Math.abs(z) == 3) {
               for (int y = WATER; y < floor; y++) {
                  u.set(cx + x, y, cz + z, Blocks.SPRUCE_LOG);
               }
               u.set(cx + x, floor, cz + z, Blocks.SPRUCE_LOG);
            }
            if (Math.max(Math.abs(x), Math.abs(z)) == 3) {
               boolean corner = Math.abs(x) == 3 && Math.abs(z) == 3, way = z == 3 * door && Math.abs(x) <= 1;
               for (int y = floor + 1; y <= floor + 3; y++) {
                  boolean pane = !corner && !way && y == floor + 2 && (Math.abs(x) == 3 ? Math.abs(z) <= 1 : Math.abs(x) <= 1);
                  if (way && y < floor + 3) {
                     continue;
                  }
                  u.set(cx + x, y, cz + z, corner ? Blocks.SPRUCE_LOG : pane ? Blocks.TINTED_GLASS : y == floor + 1 ? Blocks.SPRUCE_PLANKS : Blocks.CALCITE);
                  if (pane) {
                     u.under.put(BlockPos.asLong(cx + x, y, cz + z), Blocks.OCHRE_FROGLIGHT.defaultBlockState());
                  }
               }
            }
         }
      }
      // the roof, steep, along x
      for (int i = 0; i <= 5; i++) {
         int y = floor + 3 + i;
         for (int x = -5; x <= 5; x++) {
            for (int s = -1; s <= 1; s += 2) {
               int z = s * (5 - i);
               if (i < 5) {
                  u.set(cx + x, y, cz + z, stair(Blocks.DEEPSLATE_TILE_STAIRS, s > 0 ? Direction.NORTH : Direction.SOUTH));
               } else {
                  u.set(cx + x, y, cz, slab(Blocks.DEEPSLATE_TILE_SLAB, false));
               }
               if (i > 0 && i < 4 && Math.abs(x) == 3) {
                  for (int q = -(4 - i); q <= 4 - i; q++) {
                     u.put(cx + x, y, cz + q, Math.abs(q) == 0 && i == 2 ? Blocks.SPRUCE_LOG : Blocks.CALCITE);
                  }
               }
            }
         }
      }
      // something left behind
      u.set(cx - 2, floor + 1, cz - 2 * door, k % 2 == 0 ? Blocks.BARREL : Blocks.LOOM);
      u.set(cx + 2, floor + 1, cz - 2 * door, k % 2 == 0 ? Blocks.CRAFTING_TABLE : Blocks.COMPOSTER);
   }

   /** Walks of planks from door to door, with steps down to the water. */
   private void walks(Upper u) {
      int hx = (int)this.stilts.x, hz = (int)this.stilts.z;
      for (int[] pair : new int[][] {{hx - 9, hz - 3, hz + 3, hx - 8}, {hx + 8, hz - 4, hz + 3, hx + 9}}) {
         for (int z = pair[1] - 1; z <= pair[2] + 1; z++) {
            for (int x = -1; x <= 1; x++) {
               u.put(pair[0] + x, 3, z, Blocks.BIRCH_PLANKS);
               u.put(pair[3] + x, 3, z, Blocks.BIRCH_PLANKS);
            }
         }
         int in = pair[0] < hx ? 1 : -1, mid = (pair[1] + pair[2]) / 2;
         int from = in > 0 ? Math.max(pair[0], pair[3]) + 2 : Math.min(pair[0], pair[3]) - 2;
         for (int i = 0; i < 3; i++) {
            for (int z = mid - 1; z <= mid + 1; z++) {
               u.set(from + in * i, 3 - i, z, stair(Blocks.BIRCH_STAIRS, in > 0 ? Direction.WEST : Direction.EAST));
               if (i == 1) {
                  u.put(from + in * i, 1, z, Blocks.BIRCH_PLANKS);
               }
            }
         }
         for (int z = mid - 2; z <= mid + 2; z += 4) {
            for (int y = WATER; y <= 3; y++) {
               u.set(from - in, y, z, y == 3 ? Blocks.SPRUCE_PLANKS : Blocks.SPRUCE_LOG);
            }
            u.set(from - in, 4, z, Blocks.SPRUCE_FENCE);
         }
      }
   }

   /** Moss, stones and one old pine that leans over the water. Its lowest branch points at the lake. */
   private void islet(Upper u) {
      int cx = (int)this.islet.x, cz = (int)this.islet.z, s = this.side;
      for (int x = -8; x <= 8; x++) {
         for (int z = -8; z <= 8; z++) {
            double d = Math.hypot(x, z) + 1.2 * hash(cx + x, cz + z, 15);
            if (d < 6.9) {
               u.set(cx + x, WATER, cz + z, hash(x, z, 16) > 0.5 ? Blocks.ANDESITE : Blocks.MOSS_BLOCK);
            }
            if (d < 5.7) {
               u.set(cx + x, 0, cz + z, hash(x, z, 17) > 0.86 ? Blocks.MOSSY_COBBLESTONE : Blocks.MOSS_BLOCK);
            }
         }
      }
      // the trunk: up from the far side, over towards the middle of the lake
      double[][] t = {{-3.2, 0}, {-3.0, 3}, {-2.0, 6}, {-0.4, 8.5}, {1.8, 10.5}};
      for (int i = 0; i + 1 < t.length; i++) {
         for (double q = 0; q <= 1; q += 0.1) {
            double px = t[i][0] + (t[i + 1][0] - t[i][0]) * q, py = t[i][1] + (t[i + 1][1] - t[i][1]) * q;
            for (int a = 0; a <= (i < 2 ? 1 : 0); a++) {
               for (int b = 0; b <= (i < 2 ? 1 : 0); b++) {
                  u.set(cx + s * ((int)Math.round(px) - a), (int)Math.round(py), cz + b, Blocks.SPRUCE_WOOD);
               }
            }
         }
      }
      // the low branch, out to the hook
      for (int i = 0; i < 6; i++) {
         u.set(cx + s * (-2 + i), 5, cz + 1 + (i > 3 ? 1 : 0), log(Blocks.SPRUCE_LOG, Direction.Axis.X));
      }
      double[][] pads = {{2, 12, 0, 4.0}, {-3, 9.6, 2, 3.2}, {4.4, 9.4, -2, 2.8}, {-4.4, 7, -2.4, 2.6}, {0, 14, 0, 2.3}, {-0.4, 6.8, 3, 2.2}};
      for (double[] p : pads) {
         for (int x = -5; x <= 5; x++) {
            for (int z = -5; z <= 5; z++) {
               for (int y = -1; y <= 1; y++) {
                  double d = Math.hypot(x, z) / p[3] + Math.abs(y - 0.2) * 0.34 + 0.18 * hash(x + (int)p[1], z, 18 + y);
                  if (d < 1) {
                     u.leaf(cx + s * (int)Math.round(p[0] + x), (int)Math.round(p[1]) + y, cz + (int)Math.round(p[2]) + z, Blocks.SPRUCE_LEAVES);
                  }
               }
            }
         }
      }
   }

   /** Where the hook hangs, from the end of the branch. */
   double[] hook() {
      return new double[] {this.islet.x + this.side * 3, 5, this.islet.z + 2};
   }

   private static boolean flat(int x, int z) {
      return Math.abs(x) + Math.abs(z) < 4;
   }

   private static void rock(Upper u, int cx, int cz) {
      for (int x = -2; x <= 2; x++) {
         for (int z = -2; z <= 2; z++) {
            if (flat(x, z)) {
               u.set(cx + x, WATER, cz + z, Blocks.SMOOTH_STONE);
               u.set(cx + x, 0, cz + z, slab(hash(cx + x, cz + z, 19) > 0.7 ? Blocks.STONE_BRICK_SLAB : Blocks.SMOOTH_STONE_SLAB, false));
            }
         }
      }
   }

   private void trees(Upper u) {
      List<int[]> laid = new ArrayList<>();
      for (int i = 0; i < 900 && laid.size() < 74; i++) {
         int x = (int)((hash(i, 1, 31) - 0.5) * 2 * (X - 2)), z = NORTH + 3 + (int)(hash(i, 2, 31) * (SOUTH - NORTH - 5));
         double d = shore(x, z);
         if (d < 2.5 || Math.abs(x) < 10 && z > 0 || hash(i, 3, 31) < d / 40) {
            continue;
         }
         if (laid.stream().anyMatch(o -> Math.hypot(o[0] - x, o[1] - z) < 4.6)) {
            continue;
         }
         laid.add(new int[] {x, z});
         int foot = land(x, z);
         if (hash(i, 4, 31) > 0.8) {
            birch(u, x, foot, z, i);
         } else {
            pine(u, x, foot, z, i);
         }
      }
   }

   private static void pine(Upper u, int x, int foot, int z, int seed) {
      int high = 9 + (int)(6 * hash(seed, 5, 31));
      for (int y = 1; y < high; y++) {
         u.set(x, foot + y, z, Blocks.SPRUCE_LOG);
      }
      u.leaf(x, foot + high, z, Blocks.SPRUCE_LEAVES);
      u.leaf(x, foot + high + 1, z, Blocks.SPRUCE_LEAVES);
      for (int y = 3; y < high; y++) {
         double t = (high - y) / (double)(high - 2), r = (y & 1) == 0 ? 0.8 + 2.7 * t : 0.4 + 1.6 * t;
         for (int a = -3; a <= 3; a++) {
            for (int b = -3; b <= 3; b++) {
               if ((a != 0 || b != 0) && Math.hypot(a, b) + 0.5 * hash(x + a, z + b, y) < r) {
                  u.leaf(x + a, foot + y, z + b, Blocks.SPRUCE_LEAVES);
               }
            }
         }
      }
   }

   private static void birch(Upper u, int x, int foot, int z, int seed) {
      int high = 6 + (int)(3 * hash(seed, 6, 31));
      for (int y = 1; y < high; y++) {
         u.set(x, foot + y, z, Blocks.BIRCH_LOG);
      }
      for (int a = -2; a <= 2; a++) {
         for (int b = -2; b <= 2; b++) {
            for (int y = -3; y <= 1; y++) {
               if (Math.hypot(Math.hypot(a, b), (y + 1) * 0.85) + 0.6 * hash(x + a, z + b, y) < 2.5) {
                  u.leaf(x + a, foot + high + y, z + b, Blocks.BIRCH_LEAVES);
               }
            }
         }
      }
   }

   // ---------------------------------------------------------------- what changes

   /** One tick of a rock going down: 1 lowers it to the water, 2 lets it go. */
   static void sink(GateStage stage, int rock) {
      int[] r = ROCKS[rock];
      for (int x = -2; x <= 2; x++) {
         for (int z = -2; z <= 2; z++) {
            if (flat(x, z)) {
               BlockPos at = stage.middle.offset(r[0] + x, 0, r[1] + z);
               stage.level.setBlock(at, Blocks.AIR.defaultBlockState(), 2);
               stage.level.setBlock(at.below(), water(), 2);
               stage.level.setBlock(at.below(2), Blocks.AIR.defaultBlockState(), 2);
            }
         }
      }
   }

   /** The bed of an ordinary lake, laid between two reaches from where the first ripple begins. */
   static void bed(GateStage stage, double cx, double cz, double from, double to) {
      int r = (int)Math.ceil(to);
      BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
      for (int x = Math.max(-X, (int)cx - r); x <= Math.min(X, (int)cx + r); x++) {
         for (int z = Math.max(NORTH, (int)cz - r); z <= Math.min(SOUTH, (int)cz + r); z++) {
            double d = Math.hypot(x - cx, z - cz);
            if (d < from || d >= to || land(x, z) != WATER && shore(x, z) > 1.5) {
               continue;
            }
            double n = noise(x, z, 6, 41), m = hash(x, z, 42);
            Block floor = n > 0.68 ? Blocks.MOSS_BLOCK : n > 0.45 ? Blocks.SAND : n > 0.3 ? m > 0.5 ? Blocks.CLAY : Blocks.SAND : m > 0.6 ? Blocks.GRAVEL : Blocks.CLAY;
            // it would fall where nothing holds it: sandstone and stone look the same from above
            at.set(stage.middle.getX() + x, stage.middle.getY() - 3, stage.middle.getZ() + z);
            stage.level.setBlock(at, (floor == Blocks.SAND ? Blocks.SMOOTH_SANDSTONE : floor == Blocks.GRAVEL ? Blocks.TUFF : floor).defaultBlockState(), 2);
            at.move(0, 1, 0);
            stage.level.setBlock(at, water(), 2);
         }
      }
   }
}
