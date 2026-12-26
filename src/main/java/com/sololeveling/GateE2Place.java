package com.sololeveling;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;

/**
 * The Unreaped Field, block by block (docs/gates/e2-unreaped-field.md, section 3): a walled field of standing wheat with lanes in it,
 * the round threshing floor in its north, and rising land outside. Two arrangements of the lanes. Also what stands where.
 */
final class GateE2Place {
   /** The threshing floor: the z of its middle, how far its paving goes, and the outside of its wall. */
   static final int CZ = -13;
   static final double FLOOR = 11.4, RING = 13.0;
   static final int ROOM = 33, NORTH = -39, SOUTH = 34;
   /** Half the width of a lane. */
   static final double LANE = 1.9;
   /** The mill on its knoll: its middle, and how high its ground is. */
   static final int MX = -15, MZ = -33, MY = 4, SAILS = 13;

   /** A scarecrow that is only straw: {x, z, yaw}. A crow sits on each. */
   record Decoy(double x, double z, float yaw) {
   }

   /** Where mawkins and stooks wait, for each arrangement: {x, z}. The first few are for one hunter, the rest for a party. */
   static final double[][][] MAWKINS = {{{-7.6, 9}, {15.4, 13.6}, {-20.6, 4}, {5.4, 5.4}, {20.4, -9}, {-18, -15}, {-2.6, 16.6}, {17, 2}, {-21, 13}, {11.6, 18}}, {{-8.8, 17}, {9.4, 7.4}, {-20.4, 11}, {20.6, 5}, {0, 6.8}, {-20.6, -8}, {19.4, -13}, {12, 15}, {-12, 7}, {19, 12}}};
   static final double[][][] STOOKS = {{{-12, 7.6}, {13, 9}, {-18, -17.6}, {18.4, -15.4}, {2.6, 3.4}, {-19, 11}}, {{3, 13.8}, {-18, 15}, {19, 9.6}, {-18.6, -15.4}, {18.4, -15.6}, {-3, 9}}};

   private static final GateE2Place[] MADE = new GateE2Place[2];

   static synchronized GateE2Place of(int arrangement) {
      if (MADE[arrangement] == null) {
         MADE[arrangement] = new GateE2Place(arrangement);
      }
      return MADE[arrangement];
   }

   final int arrangement;
   final double[][][] lanes;
   /** Round places without wheat: {x, z, radius}. */
   final double[][] glades;
   /** The clearing no lane leads to. */
   final double[] doll;
   final List<Decoy> decoys = new ArrayList<>();
   final double[][] lamps;
   private final byte[][] tall = new byte[2 * ROOM + 1][SOUTH - NORTH + 1], solid = new byte[2 * ROOM + 1][SOUTH - NORTH + 1];
   private FloorCanvas c;

   private GateE2Place(int arrangement) {
      this.arrangement = arrangement;
      if (arrangement == 0) {
         this.lanes = new double[][][] {{{0, 27}, {0, 19}, {-10, 14}, {-10, 6}, {0, 2.5}, {0, -3}}, {{0, 19}, {13, 16}, {16, 6}, {8, 2.5}, {0, 2.5}}, {{-10, 14}, {-20, 12}, {-20, -6}, {-19, -16}}, {{16, 6}, {20.5, -4}, {19, -17}}};
         this.glades = new double[][] {{-10, 10, 4.6}, {14.5, 11, 4.4}, {-19, -17, 3.6}, {19, -18, 3.6}};
         this.doll = new double[] {19.5, 21.5};
         this.lamps = new double[][] {{-3, 21.5}, {-7, 5}, {3.6, 0.6}, {17.2, 14.6}, {-22.6, 9.4}, {23, -4}};
         this.decoys.add(new Decoy(-4.6, 11.6, 150));
         this.decoys.add(new Decoy(6.5, 21, 200));
         this.decoys.add(new Decoy(-20, -19.4, 0));
         this.decoys.add(new Decoy(20, 1.5, 100));
         this.decoys.add(new Decoy(6.4, 7.2, 20));
      } else {
         double[][] round = new double[21][];
         for (int i = 0; i <= 20; i++) {
            double a = Math.PI * 2 * i / 20;
            round[i] = new double[] {Math.sin(a) * 9.5, 11.5 + Math.cos(a) * 8.6};
         }
         this.lanes = new double[][][] {{{0, 27}, {0, 20}}, round, {{0, 3}, {0, -3}}, {{-9.5, 11.5}, {-20, 15}, {-20.5, -2}, {-18, -17}}, {{9.5, 11.5}, {20.5, 9}, {20, -8}, {18, -17}}};
         this.glades = new double[][] {{-20, 14, 4.2}, {20, 8, 4.2}, {-18.5, -18, 3.4}, {18.5, -18, 3.4}, {0, 11.5, 3.4}};
         this.doll = new double[] {-19.5, 23};
         this.lamps = new double[][] {{3, 21.8}, {-3.4, 0.8}, {-12.6, 14.6}, {12.6, 8.4}, {-23.2, -2}, {23, -6}};
         this.decoys.add(new Decoy(4.2, 17, 190));
         this.decoys.add(new Decoy(-15.6, 9.6, 60));
         this.decoys.add(new Decoy(16, 14.8, 200));
         this.decoys.add(new Decoy(-20, -19.8, 0));
         this.decoys.add(new Decoy(-4.4, 6.8, 330));
      }
      for (int x = -ROOM; x <= ROOM; x++) {
         for (int z = NORTH; z <= SOUTH; z++) {
            this.tall[x + ROOM][z - NORTH] = (byte)this.grows(x, z);
         }
      }
      FloorCanvas own = new FloorCanvas();
      this.build(own);
      for (int x = -ROOM; x <= ROOM; x++) {
         for (int z = NORTH; z <= SOUTH; z++) {
            boolean shut = away(x, z) > 0;
            for (int y = 0; y < 3 && !shut && this.tall(x, z) == 0; y++) {
               shut = !own.empty(x, y, z) && !own.exact(x, y, z).is(Blocks.LIGHT) && !own.exact(x, y, z).is(GateE2Wheat.state(GateE2Wheat.Part.STUBBLE).getBlock());
            }
            this.solid[x + ROOM][z - NORTH] = (byte)(shut ? 1 : 0);
         }
      }
   }

   // ---------------------------------------------------------------- the ground

   /** How far outside the field, in blocks; 0 or less inside. */
   static double away(double x, double z) {
      double dx = Math.abs(x) - 19, dz = Math.abs(z - 1.5) - 19.5;
      return dx > 0 && dz > 0 ? Math.hypot(dx, dz) - 6 : Math.max(dx, dz) - 6;
   }

   /** How far from the middle of the nearest lane or glade, less its half width: below 0 is on it. */
   double lane(double x, double z) {
      double best = 99;
      for (double[][] lane : this.lanes) {
         for (int i = 0; i + 1 < lane.length; i++) {
            double ax = lane[i][0], az = lane[i][1], bx = lane[i + 1][0] - ax, bz = lane[i + 1][1] - az;
            double t = Math.clamp(((x - ax) * bx + (z - az) * bz) / (bx * bx + bz * bz), 0, 1);
            best = Math.min(best, Math.hypot(x - ax - bx * t, z - az - bz * t) - LANE);
         }
      }
      for (double[] g : this.glades) {
         best = Math.min(best, Math.hypot(x - g[0], z - g[1]) - g[2]);
      }
      return Math.min(best, Math.max(Math.abs(x) - 4, 22 - z));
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

   /** How high the land is: 0 in the field, then its wall, then terraces that rise away from it. */
   static int high(int x, int z) {
      double d = away(x, z);
      if (d <= 0) {
         return 0;
      }
      if (Math.hypot(x - MX, z - MZ) < 5.5) {
         return MY;
      }
      return d <= 1.3 ? 3 : Math.min(4, 2 + (int)Math.floor((d - 1.3) / 3.4 + 1.3 * noise(x, z, 9, 3)));
   }

   int ground(int x, int z) {
      return high(x, z);
   }

   private int grows(int x, int z) {
      double d = away(x, z);
      if (d > 0) {
         return d <= 1.3 || Math.hypot(x - MX, z - MZ) < 6.5 ? 0 : 3;
      }
      double floor = Math.hypot(x, z - CZ);
      if (d > -0.6 || floor < RING + 0.7 || Math.hypot(x - this.doll[0], z - this.doll[1]) < 2.3 || this.lane(x, z) < 0.45 * noise(x, z, 3, 17)) {
         return 0;
      }
      return noise(x, z, 7, 21) > 0.58 ? 4 : 3;
   }

   /** How high the wheat stands in this column, 0 for none. */
   int tall(int x, int z) {
      return Math.abs(x) > ROOM || z < NORTH || z > SOUTH ? 0 : this.tall[x + ROOM][z - NORTH];
   }

   /** A piece of the field three blocks square, for the ending: the middle of its foot, and how much of it is wheat, 0 to 9. */
   record Patch(double x, double y, double z, int plants, int tall) {
   }

   List<Patch> patches() {
      List<Patch> all = new ArrayList<>();
      for (int x = -ROOM + 1; x < ROOM; x += 3) {
         for (int z = NORTH + 1; z < SOUTH; z += 3) {
            int n = 0, most = 0;
            double y = 0, sx = 0, sz = 0;
            for (int i = -1; i <= 1; i++) {
               for (int k = -1; k <= 1; k++) {
                  int t = this.tall(x + i, z + k);
                  if (t > 0) {
                     n++;
                     most = Math.max(most, t);
                     y += high(x + i, z + k);
                     sx += x + i;
                     sz += z + k;
                  }
               }
            }
            if (n > 1) {
               all.add(new Patch(sx / n, y / n, sz / n, n, most));
            }
         }
      }
      return all;
   }

   /** Something so wide can stand here: inside, and no wall, post or cart in it. */
   boolean fits(double x, double z, double half) {
      for (int i = (int)Math.round(x - half); i <= Math.round(x + half); i++) {
         for (int k = (int)Math.round(z - half); k <= Math.round(z + half); k++) {
            if (Math.abs(i) > ROOM || k < NORTH || k > SOUTH || this.solid[i + ROOM][k - NORTH] != 0) {
               return false;
            }
         }
      }
      return true;
   }

   static boolean onFloor(double x, double z) {
      return Math.hypot(x, z - CZ) < FLOOR;
   }

   // ---------------------------------------------------------------- all of it

   synchronized void build(FloorCanvas canvas) {
      this.c = canvas;
      for (int x = -ROOM; x <= ROOM; x++) {
         for (int z = NORTH; z <= SOUTH; z++) {
            int h = high(x, z);
            double p = Sculpt.hash(x, 4, z), d = away(x, z);
            if (h == 0) {
               this.c.set(x, -1, z, this.floor(x, z, p));
               this.c.set(x, -2, z, Blocks.DIRT);
            } else if (d <= 1.3) {
               this.wall(x, z);
            } else {
               for (int y = Math.max(-2, h - 4); y < h; y++) {
                  this.c.set(x, y, z, y == h - 1 ? p < 0.5 ? Blocks.COARSE_DIRT : p < 0.8 ? Blocks.ROOTED_DIRT : Blocks.GRASS_BLOCK : Blocks.DIRT);
               }
            }
            int tall = this.tall(x, z);
            for (int y = 0; y < tall; y++) {
               this.c.set(x, h + y, z, GateE2Wheat.at(y, tall));
            }
            if (tall == 0 && h == 0 && d < -0.6 && Math.hypot(x, z - CZ) > RING + 0.7 && this.lane(x, z) > -0.7 && p < 0.55 && Math.hypot(x - this.doll[0], z - this.doll[1]) > 1.4) {
               // the ragged edge of a lane: stubble, and here and there a poppy or a cornflower
               this.c.set(x, 0, z, p < 0.05 ? Blocks.POPPY.defaultBlockState() : p < 0.09 ? Blocks.CORNFLOWER.defaultBlockState() : GateE2Wheat.state(GateE2Wheat.Part.STUBBLE));
            }
         }
      }
      this.threshing();
      this.mill();
      this.way();
      this.lamps();
      this.things();
      this.light();
      this.c = null;
   }

   private Block floor(int x, int z, double p) {
      double r = Math.hypot(x, z - CZ), turn = Math.atan2(x, z - CZ);
      if (r < RING + 0.7) {
         if (r < 1.6) {
            return Blocks.CHISELED_STONE_BRICKS;
         }
         if (r > 10.4 && r < FLOOR) {
            return p < 0.3 ? Blocks.COBBLESTONE : p < 0.45 ? Blocks.MOSSY_COBBLESTONE : Blocks.STONE_BRICKS;
         }
         if (r >= FLOOR) {
            return Blocks.COARSE_DIRT;
         }
         // the track the ox went round and round on
         if (r > 5.4 && r < 7.2) {
            return p < 0.4 ? Blocks.PACKED_MUD : p < 0.7 ? Blocks.DIRT_PATH : Blocks.SMOOTH_SANDSTONE;
         }
         return ((int)Math.floor((turn + Math.PI) / (Math.PI / 8)) + (r > 7.2 ? 1 : 0) & 1) == 0 ? p < 0.2 ? Blocks.CUT_SANDSTONE : Blocks.SMOOTH_SANDSTONE : p < 0.25 ? Blocks.PACKED_MUD : Blocks.MUD_BRICKS;
      }
      double lane = this.lane(x, z);
      if (lane < 0.2) {
         // two ruts and trodden straw: a lane is paler than anything beside it
         return lane > -1.5 && lane < -0.8 && p < 0.8 ? Blocks.PACKED_MUD : p < 0.62 ? Blocks.DIRT_PATH : p < 0.8 ? Blocks.COARSE_DIRT : Blocks.PACKED_MUD;
      }
      return ((x + 100) % 3 == 0) ? Blocks.COARSE_DIRT : p < 0.75 ? Blocks.DIRT : Blocks.ROOTED_DIRT;
   }

   /** The field's own wall: dry stone, three high, and briar on top of it. */
   private void wall(int x, int z) {
      for (int y = -2; y < 3; y++) {
         double p = Sculpt.hash(x, y, z);
         this.c.set(x, y, z, p < 0.3 ? Blocks.MOSSY_COBBLESTONE : p < 0.75 ? Blocks.COBBLESTONE : p < 0.9 ? Blocks.STONE : Blocks.ANDESITE);
      }
      double top = noise(x, z, 4, 8);
      if (top > 0.4) {
         this.c.set(x, 3, z, leaves(Sculpt.hash(x, 3, z) < 0.3 ? Blocks.FLOWERING_AZALEA_LEAVES : Blocks.OAK_LEAVES));
      }
      if (top > 0.68) {
         this.c.set(x, 4, z, leaves(Blocks.OAK_LEAVES));
      }
   }

   private static BlockState leaves(Block block) {
      return block.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true);
   }

   /** The threshing floor's low wall with its one gap, the great post, and what was brought in before it stopped. */
   private void threshing() {
      for (int x = -14; x <= 14; x++) {
         for (int z = CZ - 14; z <= CZ + 14; z++) {
            double r = Math.hypot(x, z - CZ);
            if (r < FLOOR || r > RING || Math.abs(x) <= 2 && z > CZ) {
               continue;
            }
            for (int y = 0; y < 2; y++) {
               double p = Sculpt.hash(x, y, z);
               this.c.set(x, y, z, p < 0.35 ? Blocks.MOSSY_COBBLESTONE : p < 0.8 ? Blocks.COBBLESTONE : Blocks.ANDESITE);
            }
            if (r < RING - 0.7) {
               this.c.set(x, 2, z, Sculpt.hash(x, 9, z) < 0.8 ? slab(Sculpt.hash(x, 8, z) < 0.4 ? Blocks.MOSSY_COBBLESTONE_SLAB : Blocks.COBBLESTONE_SLAB) : leaves(Blocks.OAK_LEAVES));
            }
         }
      }
      for (int side = -1; side <= 1; side += 2) {
         this.c.fill(side * 3, 0, CZ + 11, side * 3, 3, CZ + 12, Blocks.STONE_BRICKS);
         this.c.set(side * 3, 4, CZ + 12, slab(Blocks.STONE_BRICK_SLAB));
         this.c.set(side * 3, 4, CZ + 11, Blocks.LANTERN);
      }
      // the great post, on the far side of the floor: Old Straw hangs on it until the field is quiet
      for (int x = -1; x <= 1; x++) {
         for (int z = -1; z <= 1; z++) {
            this.c.set(x, 0, CZ - 8 + z, x == 0 && z == 0 ? Blocks.STONE_BRICKS.defaultBlockState() : slab(Blocks.STONE_BRICK_SLAB));
         }
      }
      this.c.fill(0, 1, CZ - 8, 0, 11, CZ - 8, Blocks.STRIPPED_SPRUCE_LOG);
      for (int x = -4; x <= 4; x++) {
         if (x != 0) {
            this.c.set(x, 9, CZ - 8, Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.X));
         }
      }
      for (int side = -1; side <= 1; side += 2) {
         this.c.set(side * 3, 8, CZ - 8, Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
      }
      // sheaves by the wall: nine, and room for a thousand
      double[][] hay = {{-8.4, 4}, {-9.2, 0}, {8.6, 3}, {9.2, -1}};
      for (double[] h : hay) {
         int x = (int)Math.round(h[0]), z = CZ + (int)h[1];
         this.c.set(x, 0, z, Blocks.HAY_BLOCK);
         this.c.set(x, 0, z + 1, Blocks.HAY_BLOCK.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.X));
         if (h[1] > 0) {
            this.c.set(x, 1, z, Blocks.HAY_BLOCK.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Z));
         }
      }
   }

   private static BlockState slab(Block block) {
      return block.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.BOTTOM);
   }

   /** The mill on its knoll outside: stone below, boards above, a cap. Its sails are carved. */
   private void mill() {
      for (int y = 0; y < 17; y++) {
         double r = y < 13 ? 4.4 - y * 0.12 : 3.6 - (y - 13) * 0.85;
         for (int dx = -5; dx <= 5; dx++) {
            for (int dz = -5; dz <= 5; dz++) {
               double d = Math.hypot(dx, dz), p = Sculpt.hash(MX + dx, y, MZ + dz);
               if (d > r || y < 13 && d < r - 1.3) {
                  continue;
               }
               this.c.set(MX + dx, MY + y, MZ + dz, y == 13 ? Blocks.SPRUCE_PLANKS : y > 13 ? Blocks.DARK_OAK_PLANKS : y < 5 ? p < 0.3 ? Blocks.COBBLESTONE : Blocks.STONE_BRICKS : p < 0.16 ? Blocks.CALCITE : p < 0.3 ? Blocks.DIORITE : Blocks.WHITE_TERRACOTTA);
            }
         }
      }
      this.c.fill(MX, MY, MZ + 4, MX, MY + 1, MZ + 5, Blocks.AIR);
      this.c.fill(MX, MY, MZ + 3, MX, MY + 1, MZ + 3, Blocks.SPRUCE_PLANKS);
      for (int y : new int[] {5, 9}) {
         for (int[] at : new int[][] {{MX, MZ + 3}, {MX + 3, MZ}, {MX - 3, MZ}}) {
            if (y != 9 || at[0] != MX) {
               this.c.set(at[0], MY + y, at[1], Blocks.BLACK_STAINED_GLASS);
            }
         }
      }
      // the shaft the sails sit on, and the shaft of the hill under it
      this.c.set(MX, MY + 9, MZ + 4, Blocks.STRIPPED_DARK_OAK_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Z));
      this.c.set(MX, MY + 9, MZ + 5, Blocks.STRIPPED_DARK_OAK_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Z));
   }

   /** The way in: a gap in the wall that has grown shut with briar behind whoever came. */
   private void way() {
      for (int x = -3; x <= 3; x++) {
         for (int y = 0; y < 5; y++) {
            this.c.set(x, y, 28, leaves(Sculpt.hash(x, y, 28) < 0.35 ? Blocks.FLOWERING_AZALEA_LEAVES : Blocks.OAK_LEAVES));
         }
      }
      for (int side = -1; side <= 1; side += 2) {
         this.c.fill(side * 4, 0, 27, side * 4, 4, 28, Blocks.STONE_BRICKS);
         this.c.set(side * 4, 5, 27, Blocks.LANTERN);
         this.c.set(side * 4, 5, 28, slab(Blocks.STONE_BRICK_SLAB));
      }
   }

   /** Posts with a lantern on an arm, where lanes part: they lead on when the wheat shows nothing. */
   private void lamps() {
      for (double[] l : this.lamps) {
         int x = (int)Math.round(l[0]), z = (int)Math.round(l[1]);
         for (int y = 0; y < 5; y++) {
            this.c.set(x, y, z, y == 0 ? Blocks.STRIPPED_SPRUCE_LOG : Blocks.SPRUCE_FENCE);
         }
         int arm = this.lane(x - 1, z) < this.lane(x + 1, z) ? -1 : 1;
         this.c.set(x + arm, 4, z, Blocks.SPRUCE_FENCE);
         this.c.set(x + arm, 3, z, Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
      }
   }

   /** What the reapers left: carts, a rick in the middle of the Round, a well. */
   private void things() {
      if (this.arrangement == 0) {
         this.cart(15, 12);
         this.rick(-12, 11, 1.6, 3);
         this.rick(18, -20, 1.5, 3);
      } else {
         this.rick(0, 11, 2.3, 5);
         this.cart(-22, 15);
         this.rick(19, -20, 1.5, 3);
      }
      // where the last sheaf was tied: a cloth, a jug, a basket
      int x = (int)Math.round(this.doll[0]), z = (int)Math.round(this.doll[1]);
      this.c.set(x - 1, 0, z, Blocks.RED_CARPET);
      this.c.set(x - 1, 0, z + 1, Blocks.WHITE_CARPET);
      this.c.set(x, 0, z + 1, Blocks.RED_CARPET);
      this.c.set(x + 1, 0, z + 1, Blocks.DECORATED_POT);
      this.c.set(x + 1, 0, z - 1, Blocks.BARREL);
   }

   private void rick(int cx, int cz, double r, int h) {
      for (int y = 0; y < h; y++) {
         double wide = y < h - 2 ? r + 0.3 * y : r * (h - y) / 2.6;
         for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -4; dz <= 4; dz++) {
               if (Math.hypot(dx, dz) <= wide) {
                  this.c.set(cx + dx, y, cz + dz, Blocks.HAY_BLOCK.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Sculpt.hash(cx + dx, y, cz + dz) < 0.5 ? Direction.Axis.X : Direction.Axis.Z));
               }
            }
         }
      }
      this.c.set(cx, h, cz, Blocks.SPRUCE_FENCE);
   }

   /** A hay cart that was never loaded: its bed, four wheels, its shaft on the ground. */
   private void cart(int cx, int cz) {
      BlockState bed = Blocks.SPRUCE_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.TOP), side = Blocks.SPRUCE_TRAPDOOR.defaultBlockState().setValue(TrapDoorBlock.OPEN, true);
      for (int x = -1; x <= 1; x++) {
         for (int z = -2; z <= 1; z++) {
            this.c.set(cx + x, 0, cz + z, bed);
         }
      }
      for (int z = -2; z <= 1; z++) {
         this.c.set(cx - 1, 1, cz + z, side.setValue(TrapDoorBlock.FACING, Direction.EAST));
         this.c.set(cx + 1, 1, cz + z, side.setValue(TrapDoorBlock.FACING, Direction.WEST));
      }
      this.c.set(cx, 1, cz - 2, Blocks.HAY_BLOCK);
      this.c.set(cx, 0, cz + 2, Blocks.SPRUCE_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.NORTH));
   }

   /** Light no lamp explains, low over the lanes: evening. */
   private void light() {
      for (int x = -24; x <= 24; x += 6) {
         for (int z = -24; z <= 24; z += 6) {
            if (away(x, z) < -1 && this.c.empty(x, 5, z)) {
               this.c.set(x, 5, z, Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL, 7));
            }
         }
      }
   }
}
