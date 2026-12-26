package com.sololeveling;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.SlabType;

/** The rooms of gate a4's tower, block by block, in both arrangements: section 3 of docs/gates/a4-long-fall.md. */
final class GateA4Place {
   /** Clear, without a frame. Behind a supplier so that the place can be drawn without the mod. */
   static Supplier<Block> pane = () -> FloorBlocks.CLEAR_ICE.get();

   /** The gangways of the main way and the side way: x, z, feet, in turn. Mirrored in arrangement 1. */
   private static final double[][][] GANGS = {
      {{-8, 67, 6, -20, 63, 6, -31, 57, 4, -40, 51, 3}, {-52, 28, 3, -52, 0, -2}, {-52, -37, -2, -47, -44, -2, -30, -55, -1, -15, -61, 0}, {8, 68, 6, 22, 61, 7, 36, 51, 9, 45, 45, 10}, {51, 32, 10, 53, 24, 9, 54, 15, 8},
         {30, -53, 2, 24, -58, 1, 15, -61, 0}},
      {{-8, 67, 6, -20, 63, 6, -31, 55, 3.5, -35, 51, 3}, {-52, 29, 3, -52, -5, 3}, {-49, -31, 3, -42, -44, 2.5, -30, -56, 1, -19, -61, 0}, {0, -59, 0, 0, -48, 0}, {8, 66, 6, 15, 63, 6, 21, 57, 6}, {57, -9, 4, 54, -20, 4, 51, -31, 4},
         {42, -44, 4, 32, -53, 2, 19, -62, 0}}
   };
   /** The Fallen Spire: from and to on its back, feet, and how thick there. */
   private static final double[][] SPIRES = {{54, 16, 8, 30, -54, 2}, {21, 57, 6, 57, -10, 4}};

   private final FloorCanvas c;
   private final int arrangement;
   private double ox, oy, oz;
   private int quarter;
   /** A gangway laid now is planked all along, also where something is already underfoot. */
   private boolean over;

   private GateA4Place(FloorCanvas c, int arrangement) {
      this.c = c;
      this.arrangement = arrangement;
   }

   static void build(FloorCanvas c, int arrangement) {
      GateA4Place p = new GateA4Place(c, arrangement);
      p.doorstep();
      if (arrangement == 0) {
         p.at(-48, 3, 40, 0).reading();
         p.at(-52, -2, -18, 0).stairwell();
         p.at(0, 0, -62, 0).garden();
         p.at(50, 10, 38, 0).belfry();
      } else {
         p.at(-48, 3, 40, 0).garden();
         p.at(-52, 3, -18, 0).reading();
         p.at(0, 0, -62, 1).stairwell();
         p.at(48, 4, -38, 0).belfry();
      }
      p.at(0, 0, 0, 0).spire(SPIRES[arrangement]);
      for (double[] gang : GANGS[arrangement]) {
         p.gang(gang);
      }
      p.arena();
   }

   // ---------------------------------------------------------------- setting blocks

   private GateA4Place at(double x, double y, double z, int quarter) {
      this.ox = x;
      this.oy = y;
      this.oz = z;
      this.quarter = quarter;
      return this;
   }

   private int[] to(int x, int y, int z) {
      int a = this.quarter == 1 ? -z : x, b = this.quarter == 1 ? x : z;
      int wx = (int)this.ox + a;
      return new int[]{this.arrangement == 1 ? -wx : wx, (int)this.oy + y, (int)this.oz + b};
   }

   private void set(int x, int y, int z, BlockState state) {
      int[] w = this.to(x, y, z);
      if (this.quarter == 1) {
         state = state.rotate(Rotation.CLOCKWISE_90);
      }
      if (this.arrangement == 1) {
         state = state.mirror(Mirror.FRONT_BACK);
      }
      this.c.set(w[0], w[1], w[2], state);
   }

   private void set(int x, int y, int z, Block block) {
      this.set(x, y, z, block.defaultBlockState());
   }

   private void put(int x, int y, int z, Block block) {
      int[] w = this.to(x, y, z);
      if (this.c.empty(w[0], w[1], w[2])) {
         this.set(x, y, z, block);
      }
   }

   private void air(int x, int y, int z) {
      int[] w = this.to(x, y, z);
      this.c.air(w[0], w[1], w[2]);
   }

   private boolean empty(int x, int y, int z) {
      int[] w = this.to(x, y, z);
      return this.c.empty(w[0], w[1], w[2]);
   }

   private static double hash(int x, int y, int z) {
      return Sculpt.hash(x, y, z);
   }

   /** Smooth chance over a plane, 0 to 1. */
   private static double soft(double x, double z, double size, int seed) {
      double u = x / size, v = z / size;
      int i = (int)Math.floor(u), j = (int)Math.floor(v);
      double a = u - i, b = v - j;
      a = a * a * (3 - 2 * a);
      b = b * b * (3 - 2 * b);
      return (hash(i, seed, j) * (1 - a) + hash(i + 1, seed, j) * a) * (1 - b) + (hash(i, seed, j + 1) * (1 - a) + hash(i + 1, seed, j + 1) * a) * b;
   }

   /** What hangs below a room where it was torn off: {@code edge} blocks in from its rim. */
   private void below(int x, int top, int z, double edge, boolean earth) {
      int deep = 1 + (int)(Math.min(edge, 9) * .55 * (.6 + soft(x, z, 5, 71)) + hash(x, 72, z) * 1.5);
      for (int d = 0; d < deep; d++) {
         int y = top - d;
         if (this.empty(x, y, z)) {
            this.set(x, y, z, earth && d < 2 ? Blocks.DIRT : earth && d == 2 ? Blocks.COARSE_DIRT : GateA4Pieces.torn(x, y, z));
         }
      }
      double h = hash(x, 73, z);
      if (h < .02 && edge > 2) {
         for (int d = 0; d < 2 + h * 200; d++) {
            this.set(x, top - deep - d, z, Blocks.CHAIN);
         }
      } else if (h < .035 && edge > 1.5) {
         for (int d = 0; d < 3; d++) {
            this.set(x, top - deep - d, z, Blocks.STRIPPED_SPRUCE_LOG);
         }
      }
   }

   private static BlockState leaves(Block block) {
      return block.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true);
   }

   private static BlockState beam(Direction.Axis axis) {
      return Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, axis);
   }

   private static BlockState stair(Block block, Direction facing) {
      return block.defaultBlockState().setValue(StairBlock.FACING, facing);
   }

   private static BlockState hung() {
      return Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true);
   }

   private void ball(int x, int y, int z, double r, Block a, Block b) {
      int n = (int)Math.ceil(r);
      for (int i = -n; i <= n; i++) {
         for (int j = -n; j <= n; j++) {
            for (int k = -n; k <= n; k++) {
               if (Math.sqrt(i * i + j * j + k * k) <= r + hash(x + i, y + j, z + k) * .5 - .2 && this.empty(x + i, y + j, z + k)) {
                  this.set(x + i, y + j, z + k, leaves(hash(i, j + 9, k) < .22 ? b : a));
               }
            }
         }
      }
   }

   private void flower(int x, int y, int z) {
      double h = hash(x, 81, z);
      if (h < .34 && this.empty(x, y, z)) {
         this.set(x, y, z, h < .16 ? Blocks.SHORT_GRASS : h < .2 ? Blocks.OXEYE_DAISY : h < .24 ? Blocks.CORNFLOWER : h < .27 ? Blocks.POPPY : h < .3 ? Blocks.AZURE_BLUET : Blocks.FERN);
      }
   }

   // ---------------------------------------------------------------- the Doorstep

   private void doorstep() {
      this.at(0, 6, 70, 0);
      for (int x = -12; x <= 12; x++) {
         for (int z = -10; z <= 11; z++) {
            double edge = 10.6 + soft(x, z, 4, 1) * 1.6 - Math.max(Math.abs(x), Math.abs(z) * 1.04 + .4);
            if (edge < 0) {
               continue;
            }
            boolean path = Math.abs(x + (z < -2 ? (z + 2) * .9 : 0)) <= 1.4 && z > -9;
            this.set(x, -1, z, path ? hash(x, 2, z) < .3 ? Blocks.STONE_BRICKS : hash(x, 2, z) < .55 ? Blocks.CRACKED_STONE_BRICKS : Blocks.ANDESITE : Blocks.GRASS_BLOCK);
            this.below(x, -2, z, edge, true);
            if (!path && Math.max(Math.abs(x), Math.abs(z)) > 4) {
               this.flower(x, 0, z);
            }
         }
      }
      // the front door in what is left of the front wall
      for (int x = -13; x <= -2; x++) {
         double top = x == -7 || x == -8 || x == -6 ? 7 : 7 - Math.abs(x + 7) * .75 + hash(x, 3, 0) * 1.7;
         for (int y = 0; y < top; y++) {
            boolean door = x >= -8 && x <= -6 && y < 4, frame = (x == -9 || x == -5) && y < 5 || x >= -8 && x <= -6 && y == 4;
            if (!door) {
               this.set(x, y, -9, frame ? Blocks.POLISHED_ANDESITE : y == 0 || y == 5 ? GateA4Pieces.trim(x, y, 5) : GateA4Pieces.brick(x, y, 5));
            }
         }
         if (this.empty(x, -1, -9)) {
            this.set(x, -1, -9, GateA4Pieces.trim(x, -1, 5));
            this.below(x, -2, -9, 2, false);
         }
      }
      for (int x = -8; x <= -6; x++) {
         this.set(x, -1, -8, Blocks.POLISHED_ANDESITE);
         this.set(x, -1, -7, Blocks.STONE_BRICKS);
         this.air(x, 0, -8);
      }
      for (int half = 0; half < 2; half++) {
         BlockState leaf = Blocks.DARK_OAK_DOOR.defaultBlockState().setValue(DoorBlock.FACING, Direction.NORTH).setValue(DoorBlock.HALF, half == 0 ? DoubleBlockHalf.LOWER : DoubleBlockHalf.UPPER);
         this.set(-8, half, -9, Blocks.POLISHED_ANDESITE);
         this.set(-6, half, -9, Blocks.POLISHED_ANDESITE);
         this.set(-7, half, -9, leaf.setValue(DoorBlock.OPEN, true));
      }
      for (int x = -8; x <= -6; x++) {
         this.set(x, 2, -9, Blocks.POLISHED_ANDESITE);
         this.set(x, 3, -9, Blocks.GLASS_PANE);
      }
      this.set(-7, 0, -8, Blocks.BROWN_CARPET);
      this.set(-9, 3, -8, Blocks.STONE_BRICK_WALL);
      this.set(-9, 4, -8, Blocks.LANTERN);
      // the garden round it: wall, gate, hedge, two lamps
      for (int x = -9; x <= 9; x++) {
         if (Math.abs(x) > 2) {
            this.set(x, 0, 9, x % 4 == 0 ? Blocks.STONE_BRICKS : GateA4Pieces.brick(x, 0, 9));
            this.set(x, 1, 9, x % 4 == 0 ? Blocks.STONE_BRICK_WALL : Blocks.STONE_BRICK_SLAB);
         }
      }
      for (int side = -1; side <= 1; side += 2) {
         for (int y = 0; y <= 3; y++) {
            this.set(side * 3, y, 9, y == 3 ? Blocks.CHISELED_STONE_BRICKS : Blocks.BRICKS);
         }
         this.set(side * 3, 4, 9, Blocks.LANTERN);
         this.set(side * 2, 0, 9, Blocks.DARK_OAK_FENCE);
         this.set(side * 2, 1, 9, Blocks.DARK_OAK_FENCE);
         for (int z = 2; z <= 8; z++) {
            this.set(side * 9, 0, z, leaves(hash(side, 0, z) < .3 ? Blocks.FLOWERING_AZALEA_LEAVES : Blocks.AZALEA_LEAVES));
            if (z != 5) {
               this.set(side * 9, 1, z, leaves(Blocks.AZALEA_LEAVES));
            }
         }
      }
      for (int y = 0; y <= 2; y++) {
         this.set(5, y, -8, y == 0 ? Blocks.STONE_BRICKS : Blocks.STONE_BRICK_WALL);
      }
      this.set(5, 3, -8, Blocks.LANTERN);
      for (int y = 0; y < 4; y++) {
         this.set(7, y, 6, Blocks.OAK_LOG);
      }
      this.ball(7, 5, 6, 2.6, Blocks.AZALEA_LEAVES, Blocks.FLOWERING_AZALEA_LEAVES);
   }

   // ---------------------------------------------------------------- the Reading Room

   private void reading() {
      double open = Math.atan2(-this.oz, -this.ox);
      for (int x = -17; x <= 17; x++) {
         for (int z = -17; z <= 17; z++) {
            double r = Math.hypot(x, z), a = Math.atan2(z, x);
            double off = Math.abs(Math.IEEEremainder(a - open, Math.PI * 2));
            double rim = off < 1.0 ? 14.2 + soft(x, z, 3, 4) * 1.8 : 15.6;
            if (r > rim) {
               continue;
            }
            this.set(x, -1, z, r > 13.4 ? GateA4Pieces.trim(x, -1, z) : r > 12.4 ? Blocks.DARK_OAK_PLANKS : Math.floorMod(x, 5) == 0 && r > 6.6 ? Blocks.DARK_OAK_PLANKS : Blocks.SPRUCE_PLANKS);
            this.below(x, -2, z, rim - r, false);
            if (r < 6.4) {
               this.set(x, 0, z, r > 5.4 ? Blocks.YELLOW_CARPET : r > 2.2 && r < 3.2 ? Blocks.YELLOW_CARPET : Blocks.RED_CARPET);
            }
            // the wall, higher at the back, with tall windows
            if (r > 14.3 && off > 1.0) {
               double top = 5 + Math.min(1, (off - 1.0) / .7) * 7 + soft(x * 2, z * 2, 3, 6) * 2.5;
               double deg = Math.toDegrees(a), bay = ((deg % 30) + 30) % 30;
               for (int y = 0; y < top; y++) {
                  boolean window = bay > 9 && bay < 21 && y >= 2 && y <= 8;
                  boolean frame = !window && bay > 6 && bay < 24 && y >= 1 && y <= 9;
                  if (window) {
                     if (y == 8 && (bay < 11.5 || bay > 18.5)) {
                        this.set(x, y, z, Blocks.STONE_BRICKS);
                     } else if (r < 15.2 && !(hash(x, y / 2, z) < .22)) {
                        this.set(x, y, z, Blocks.GLASS_PANE);
                     }
                     continue;
                  }
                  this.set(x, y, z, y == 0 || y == 10 || frame ? GateA4Pieces.trim(x, y, z) : GateA4Pieces.brick(x, y, z));
               }
               // the rest of the roof at the back
               if (off > 2.0) {
                  for (int y = 12; y <= 13; y++) {
                     this.set(x, y, z, y == 12 ? Blocks.POLISHED_ANDESITE : Blocks.WAXED_OXIDIZED_CUT_COPPER);
                  }
               }
            } else if (off > 2.15 && r > 7.5 + soft(x, z, 3, 8) * 3) {
               int y = 13 + (int)((15 - r) * .62);
               this.set(x, y, z, Math.floorMod((int)Math.round(Math.toDegrees(a)), 30) < 5 ? Blocks.WAXED_WEATHERED_CUT_COPPER : Blocks.WAXED_OXIDIZED_CUT_COPPER);
               this.put(x, y - 1, z, Blocks.WAXED_OXIDIZED_CUT_COPPER);
            }
            // shelves along the wall between the windows
            if (r > 12.6 && r <= 14.3 && off > 1.25) {
               double bay = ((Math.toDegrees(a) % 30) + 30) % 30;
               if (bay < 8 || bay > 22) {
                  for (int y = 0; y < 6; y++) {
                     if (y < 5 || hash(x, 90, z) < .5) {
                        this.set(x, y, z, y == 0 ? Blocks.DARK_OAK_PLANKS : Blocks.BOOKSHELF);
                     }
                  }
               }
            }
         }
      }
      // four shelves that stand free: cover
      for (int k = 0; k < 4; k++) {
         double a = open + 1.15 + k * 1.33;
         int cx = (int)Math.round(Math.cos(a) * 8.6), cz = (int)Math.round(Math.sin(a) * 8.6);
         boolean along = Math.abs(Math.cos(a)) > .7;
         for (int i = -2; i <= 2; i++) {
            for (int y = 0; y < 4; y++) {
               if (y == 3 && (i + k) % 3 == 0) {
                  continue;
               }
               this.set(cx + (along ? 0 : i), y, cz + (along ? i : 0), y == 0 || Math.abs(i) == 2 ? Blocks.DARK_OAK_PLANKS : hash(i, y, k) < .2 ? Blocks.CHISELED_BOOKSHELF : Blocks.BOOKSHELF);
            }
         }
      }
      // a lectern on the round carpet, a table, lamps hung from beams
      this.set(0, 0, 0, Blocks.LECTERN);
      for (int k = 0; k < 3; k++) {
         double a = open + Math.PI + (k - 1) * .8;
         for (double r = 8.5; r < 14; r += .5) {
            int x = (int)Math.round(Math.cos(a) * r), z = (int)Math.round(Math.sin(a) * r);
            this.put(x, 11, z, Blocks.DARK_OAK_PLANKS);
         }
         int x = (int)Math.round(Math.cos(a) * 9), z = (int)Math.round(Math.sin(a) * 9);
         this.set(x, 10, z, Blocks.CHAIN);
         this.set(x, 9, z, Blocks.CHAIN);
         this.set(x, 8, z, hung());
      }
      int tx = (int)Math.round(Math.cos(open) * 9), tz = (int)Math.round(Math.sin(open) * 9);
      for (int i = -1; i <= 1; i++) {
         this.set(tx + i, 0, tz, GateA4Pieces.slab(Blocks.DARK_OAK_SLAB, SlabType.TOP));
      }
      this.set(tx, 1, tz, Blocks.LANTERN);
   }

   // ---------------------------------------------------------------- the Stairwell, lying on its side

   private void stairwell() {
      for (int z = -23; z <= 22; z++) {
         for (int x = -10; x <= 10; x++) {
            for (int y = -4; y <= 17; y++) {
               double up = y + .5 - 7.0, r = Math.hypot(x, up), a = Math.atan2(up, x);
               double length = 19.5 + soft(a * 4 + 20, 3, 1.3, z < 0 ? 14 : 15) * 3.4;
               if (Math.abs(z) > length || r > 9.7) {
                  continue;
               }
               boolean band = Math.floorMod(z, 7) == 0;
               if (r > 8.2) {
                  // windows of the tower, in four rows; those underfoot are glazed so that one walks over the sky
                  int bay = Math.floorMod(z, 7);
                  double row = Math.abs(Math.IEEEremainder(a + Math.PI / 2, Math.PI / 2));
                  boolean window = bay >= 2 && bay <= 5 && row * r < 1.6 && y > 1;
                  boolean floor = Math.abs(x) <= 1 && y < 1 && bay >= 2 && bay <= 5;
                  if (!window && !floor) {
                     this.set(x, y, z, band || Math.abs(row * r - 2.2) < .6 && bay >= 1 && bay <= 6 && y > 1 ? GateA4Pieces.trim(x, y, z) : GateA4Pieces.brick(x, y, z));
                  }
               } else if (y == -1) {
                  boolean glass = Math.abs(x) <= 1 && Math.floorMod(z, 7) >= 2 && Math.floorMod(z, 7) <= 5;
                  this.set(x, y, z, glass ? pane.get() : Math.abs(x) == 2 || band ? GateA4Pieces.trim(x, y, z) : Blocks.SMOOTH_STONE);
               } else if (y >= 0 && r > 5.0 && up > -3.5) {
                  // the stair that wound up its wall
                  double turn = ((a - z * .27) % (Math.PI * 2) + Math.PI * 4) % (Math.PI * 2);
                  if (turn < .62) {
                     this.set(x, y, z, r > 7.3 ? Blocks.STONE_BRICKS : r < 5.8 ? Blocks.POLISHED_ANDESITE : Blocks.SMOOTH_STONE);
                  }
               }
            }
         }
      }
      // nothing hangs lower than a head over the floor
      for (int z = -23; z <= 22; z++) {
         for (int x = -5; x <= 5; x++) {
            for (int y = 0; y <= 4; y++) {
               this.air(x, y, z);
            }
         }
      }
      for (int z = -14; z <= 14; z += 14) {
         for (int side = -1; side <= 1; side += 2) {
            this.set(side * 6, 1, z, Blocks.POLISHED_ANDESITE);
            this.set(side * 6, 2, z, Blocks.LANTERN);
         }
      }
      // what fell and stayed: cover
      for (int[] at : new int[][]{{-4, -9}, {4, 5}, {-3, 12}}) {
         for (int i = 0; i < 2; i++) {
            for (int k = 0; k < 2; k++) {
               for (int y = 0; y < 1 + (i + k) % 2 * 2; y++) {
                  this.set(at[0] + i, y, at[1] + k, GateA4Pieces.torn(at[0] + i, y, at[1] + k));
               }
            }
         }
      }
   }

   // ---------------------------------------------------------------- the Garden Court

   private void garden() {
      for (int x = -18; x <= 18; x++) {
         for (int z = -14; z <= 14; z++) {
            double edge = Math.min(17.3 - Math.abs(x), 13.3 - Math.abs(z)) + soft(x, z, 3, 17) * .9;
            if (edge < .3) {
               continue;
            }
            double r = Math.hypot(x, z);
            boolean path = Math.abs(x) <= 2 || Math.abs(z) <= 2 || r < 6.4;
            boolean rim = edge < 1.4 && (Math.abs(x) > 16 || Math.abs(z) > 12);
            this.set(x, -1, z, rim ? GateA4Pieces.trim(x, -1, z) : path ? hash(x, 18, z) < .2 ? Blocks.MOSSY_COBBLESTONE : hash(x, 18, z) < .6 ? Blocks.STONE_BRICKS : Blocks.ANDESITE : Blocks.GRASS_BLOCK);
            this.below(x, -2, z, edge, !rim);
            if (rim && Math.abs(x) > 3 && Math.abs(z) > 3) {
               // the garden's wall, fallen in here and there
               double top = soft(x, z, 4, 19) * 5.5 - .6;
               boolean post = Math.floorMod(x + z, 6) == 0;
               for (int y = 0; y < (post ? top + 1.6 : top); y++) {
                  this.set(x, y, z, post ? GateA4Pieces.trim(x, y, z) : GateA4Pieces.brick(x, y, z));
               }
            } else if (!path) {
               boolean hedge = (Math.abs(x) == 4 && Math.abs(z) > 6 || Math.abs(z) == 4 && Math.abs(x) > 8) && Math.floorMod(x + z, 7) != 3;
               if (hedge) {
                  this.set(x, 0, z, leaves(hash(x, 20, z) < .2 ? Blocks.FLOWERING_AZALEA_LEAVES : Blocks.OAK_LEAVES));
               } else {
                  this.flower(x, 0, z);
               }
            }
         }
      }
      // the fountain: a basin, a stem and a bowl. What rises from it is drawn
      for (int x = -5; x <= 5; x++) {
         for (int z = -5; z <= 5; z++) {
            double r = Math.hypot(x, z);
            if (r <= 4.4) {
               this.set(x, -1, z, r < 3.3 ? Blocks.PRISMARINE_BRICKS : Blocks.STONE_BRICKS);
               if (r > 3.3) {
                  this.set(x, 0, z, Math.abs(x) == Math.abs(z) || x == 0 || z == 0 ? Blocks.CHISELED_STONE_BRICKS : Blocks.POLISHED_ANDESITE);
               } else {
                  this.set(x, 0, z, Blocks.WATER);
               }
            }
         }
      }
      for (int y = 0; y <= 2; y++) {
         this.set(0, y, 0, y == 2 ? Blocks.CHISELED_STONE_BRICKS : Blocks.POLISHED_ANDESITE);
      }
      for (int x = -1; x <= 1; x++) {
         for (int z = -1; z <= 1; z++) {
            if (x != 0 || z != 0) {
               this.set(x, 2, z, GateA4Pieces.slab(Blocks.STONE_BRICK_SLAB, SlabType.TOP));
            }
         }
      }
      for (int sx = -1; sx <= 1; sx += 2) {
         for (int sz = -1; sz <= 1; sz += 2) {
            for (int y = 0; y < 5; y++) {
               this.set(sx * 10, y, sz * 8, Blocks.OAK_LOG);
            }
            this.ball(sx * 10, 6, sz * 8, 3.0, Blocks.OAK_LEAVES, sx > 0 ? Blocks.FLOWERING_AZALEA_LEAVES : Blocks.AZALEA_LEAVES);
            // a bench under each, and a lamp
            for (int i = 0; i < 3; i++) {
               this.set(sx * (6 + i), 0, sz * 5, stair(Blocks.SPRUCE_STAIRS, sz > 0 ? Direction.SOUTH : Direction.NORTH));
            }
            this.set(sx * 5, 0, sz * 6, Blocks.STONE_BRICK_WALL);
            this.set(sx * 5, 1, sz * 6, Blocks.STONE_BRICK_WALL);
            this.set(sx * 5, 2, sz * 6, Blocks.LANTERN);
         }
      }
   }

   // ---------------------------------------------------------------- the Belfry

   private void belfry() {
      for (int x = -9; x <= 9; x++) {
         for (int z = -9; z <= 9; z++) {
            double edge = 8.6 + soft(x, z, 3, 24) * .8 - Math.max(Math.abs(x), Math.abs(z));
            if (edge < 0) {
               continue;
            }
            boolean in = Math.max(Math.abs(x), Math.abs(z)) <= 5;
            this.set(x, -1, z, in ? (x + z & 1) == 0 ? Blocks.POLISHED_ANDESITE : Blocks.SMOOTH_STONE : GateA4Pieces.trim(x, -1, z));
            this.below(x, -2, z, edge, false);
            boolean px = Math.abs(x) >= 6 && Math.abs(x) <= 8, pz = Math.abs(z) >= 6 && Math.abs(z) <= 8;
            if (px && pz) {
               boolean corner = Math.abs(x) != 7 && Math.abs(z) != 7;
               int top = 11 - (x > 0 && z < 0 ? 5 : 0) - (int)(hash(x, 25, z) * (x > 0 && z < 0 ? 2.5 : 0));
               for (int y = 0; y < top; y++) {
                  this.set(x, y, z, y == 0 || y == 8 || corner ? GateA4Pieces.trim(x, y, z) : GateA4Pieces.brick(x, y, z));
               }
            } else if ((px || pz) && Math.max(Math.abs(x), Math.abs(z)) == 8 && Math.min(Math.abs(x), Math.abs(z)) == 5 && !(x > 0 && z < 0)) {
               // springers of the arches
               this.set(x, 8, z, GateA4Pieces.trim(x, 8, z));
               this.set(x, 9, z, GateA4Pieces.brick(x, 9, z));
            }
         }
      }
      // the bell's frame, and half a roof
      for (int i = -8; i <= 8; i++) {
         this.put(i, 10, 0, Blocks.DARK_OAK_PLANKS);
         if (i < 7) {
            this.set(i, 10, 7, beam(Direction.Axis.X));
            this.set(-7, 10, i, beam(Direction.Axis.Z));
         }
         if (i > -6) {
            this.set(7, 10, i < 0 ? 7 : Math.min(7, i), beam(Direction.Axis.Z));
         }
      }
      for (int y = 11; y <= 17; y++) {
         int w = 9 - (y - 11) * 5 / 4;
         for (int x = -w; x <= w; x++) {
            for (int z = -w; z <= w; z++) {
               boolean shell = Math.max(Math.abs(x), Math.abs(z)) >= w - 1;
               if (shell && x - z < 3 + hash(x / 2, y, z / 2) * 5) {
                  this.set(x, y, z, Math.abs(x) == Math.abs(z) ? Blocks.WAXED_WEATHERED_CUT_COPPER : Blocks.WAXED_OXIDIZED_CUT_COPPER);
               }
            }
         }
      }
      this.set(-6, 0, 3, Blocks.BARREL);
      this.set(-6, 0, 2, Blocks.LANTERN);
      for (int side = -1; side <= 1; side += 2) {
         this.set(side * 6, 3, -5, Blocks.STONE_BRICK_WALL);
         this.set(side * 6, 4, -5, Blocks.LANTERN);
      }
   }

   // ---------------------------------------------------------------- the Fallen Spire

   private void spire(double[] s) {
      double dx = s[3] - s[0], dy = s[5] - s[2], dz = s[4] - s[1], length = Math.hypot(dx, dz);
      for (int x = (int)(Math.min(s[0], s[3]) - 12); x <= Math.max(s[0], s[3]) + 12; x++) {
         for (int z = (int)(Math.min(s[1], s[4]) - 12); z <= Math.max(s[1], s[4]) + 12; z++) {
            double t = ((x - s[0]) * dx + (z - s[1]) * dz) / (length * length);
            if (t < -.02 + hash(x, 26, z) * .03 || t > 1.02) {
               continue;
            }
            double across = ((x - s[0]) * -dz + (z - s[1]) * dx) / length;
            double thick = 9.2 - 7.6 * Math.clamp(t, 0, 1), axis = s[2] + dy * t - thick;
            for (int y = (int)Math.floor(axis - thick); y <= axis + thick; y++) {
               double up = y + .5 - axis, r = Math.hypot(across, up);
               if (r > thick || r < thick - 1.7) {
                  continue;
               }
               double a = Math.atan2(up, across);
               boolean rib = Math.abs(Math.IEEEremainder(a, Math.PI / 4)) * r < .55;
               int seam = (int)Math.floor(t * length);
               // holes where shingles went up
               if (soft(x + y, z, 3, 27) > .8 && up < 0) {
                  continue;
               }
               this.set(x, y, z, seam < 2 ? GateA4Pieces.trim(x, y, z) : rib || seam % 9 == 0 ? Blocks.WAXED_WEATHERED_CUT_COPPER : hash(x, y, z) < .1 ? Blocks.WAXED_WEATHERED_COPPER : Blocks.WAXED_OXIDIZED_CUT_COPPER);
            }
         }
      }
      this.over = true;
      this.gang(new double[]{s[0], s[1], s[2], s[3], s[4], s[5]});
      this.over = false;
   }

   // ---------------------------------------------------------------- gangways

   /** A way of planks through these points, falling and rising by half blocks, with posts at its sides. Opens walls it meets. */
   private void gang(double[] p) {
      this.at(0, 0, 0, 0);
      double total = 0;
      for (int leg = 0; leg + 3 < p.length; leg += 3) {
         total += Math.hypot(p[leg + 3] - p[leg], p[leg + 4] - p[leg + 1]);
      }
      double before = 0;
      for (int leg = 0; leg + 3 < p.length; leg += 3) {
         double x0 = p[leg], z0 = p[leg + 1], y0 = p[leg + 2], dx = p[leg + 3] - x0, dz = p[leg + 4] - z0, dy = p[leg + 5] - y0, l = Math.hypot(dx, dz);
         for (int x = (int)(Math.min(x0, x0 + dx) - 4); x <= Math.max(x0, x0 + dx) + 4; x++) {
            for (int z = (int)(Math.min(z0, z0 + dz) - 4); z <= Math.max(z0, z0 + dz) + 4; z++) {
               double raw = ((x - x0) * dx + (z - z0) * dz) / (l * l), t = Math.clamp(raw, 0, 1);
               double off = Math.hypot(x - x0 - dx * t, z - z0 - dz * t);
               if (off > 3.0 || raw < -.12 || raw > 1.12) {
                  continue;
               }
               double feet = Math.round((y0 + dy * t) * 2) / 2.0;
               int whole = (int)Math.floor(feet);
               boolean half = feet - whole > .4;
               double far = before + l * t;
               if (off <= 2.0) {
                  for (int y = whole + (half ? 1 : 0); y <= whole + 4; y++) {
                     if (!this.empty(x, y, z)) {
                        this.air(x, y, z);
                     }
                  }
                  Block plank = Math.floorMod((int)far, 6) == 0 || off > 1.5 ? Blocks.DARK_OAK_PLANKS : Blocks.SPRUCE_PLANKS;
                  boolean on = !this.over && !this.empty(x, whole - 1, z);
                  if (!on) {
                     this.set(x, whole - 1, z, plank);
                     if (off < .8 && this.empty(x, whole - 2, z)) {
                        this.set(x, whole - 2, z, beam(Math.abs(dx) > Math.abs(dz) ? Direction.Axis.X : Direction.Axis.Z));
                     }
                  }
                  if (half && this.empty(x, whole, z)) {
                     this.set(x, whole, z, GateA4Pieces.slab(plank == Blocks.DARK_OAK_PLANKS ? Blocks.DARK_OAK_SLAB : Blocks.SPRUCE_SLAB, SlabType.BOTTOM));
                  }
               } else if (off <= 2.75 && raw > 0 && raw < 1 && this.empty(x, whole - 1, z) && this.empty(x, whole, z) && far > 1.5 && far < total - 1.5) {
                  int post = Math.floorMod((int)far, 6);
                  this.set(x, whole - 1, z, Blocks.DARK_OAK_PLANKS);
                  this.set(x, whole, z, Blocks.DARK_OAK_FENCE);
                  if (post == 0) {
                     this.set(x, whole + 1, z, Blocks.DARK_OAK_FENCE);
                     if (Math.floorMod((int)far, 18) == 0) {
                        this.set(x, whole + 2, z, Blocks.LANTERN);
                     }
                  }
               }
            }
         }
         before += l;
      }
   }

   // ---------------------------------------------------------------- the Drawing Floor

   private void arena() {
      for (int x = -14; x <= 14; x++) {
         for (int z = -14; z <= 14; z++) {
            double r = Math.hypot(x, z);
            if (r > GateA4Pieces.CORE) {
               continue;
            }
            this.c.set(x, -1, z, GateA4Pieces.paper(x, z));
            int deep = 2 + (int)((GateA4Pieces.CORE - r) * .62 + soft(x, z, 4, 33) * 2.5 + hash(x, 34, z));
            for (int d = 0; d < deep; d++) {
               this.c.set(x, -2 - d, z, d == 0 ? Blocks.POLISHED_ANDESITE : GateA4Pieces.torn(x, -2 - d, z));
            }
            if (hash(x, 35, z) < .03) {
               for (int d = 0; d < 4; d++) {
                  this.c.set(x, -2 - deep - d, z, Blocks.CHAIN);
               }
            }
         }
      }
      for (int sector = 0; sector < 6; sector++) {
         this.lay(GateA4Pieces.cells(sector));
      }
      for (int k = 0; k < 3; k++) {
         this.lay(GateA4Pieces.cells(GateA4Pieces.FLIGHT + k));
      }
   }

   private void lay(List<GateA4Pieces.Cell> cells) {
      for (GateA4Pieces.Cell cell : cells) {
         this.c.set(cell.x(), cell.y(), cell.z(), cell.state());
      }
   }

   // ---------------------------------------------------------------- the ground it lands on

   /** Places the land has to meet: x, z, feet. */
   private static final double[][][] LAND = new double[2][][];

   private static double[][] meets(int arrangement) {
      if (LAND[arrangement] == null) {
         List<double[]> all = new ArrayList<>();
         double m = arrangement == 1 ? -1 : 1;
         double[][] rooms = arrangement == 0 ? new double[][]{{0, 70, 6, 10}, {-48, 40, 3, 14}, {-52, -30, -2, 9}, {-52, -18, -2, 9}, {-52, -6, -2, 9}, {-9, -62, 0, 12}, {9, -62, 0, 12}, {50, 38, 10, 8}}
            : new double[][]{{0, 70, 6, 10}, {-40, 40, 3, 12}, {-56, 40, 3, 12}, {-52, -18, 3, 14}, {-12, -62, 0, 9}, {0, -62, 0, 9}, {12, -62, 0, 9}, {48, -38, 4, 8}};
         for (double[] r : rooms) {
            all.add(new double[]{r[0] * m, r[1], r[2], r[3]});
         }
         for (double[] gang : GANGS[arrangement]) {
            for (int leg = 0; leg + 3 < gang.length; leg += 3) {
               for (double t = 0; t <= 1; t += .25) {
                  all.add(new double[]{(gang[leg] + (gang[leg + 3] - gang[leg]) * t) * m, gang[leg + 1] + (gang[leg + 4] - gang[leg + 1]) * t, gang[leg + 2] + (gang[leg + 5] - gang[leg + 2]) * t - .5, 1.5});
               }
            }
         }
         double[] s = SPIRES[arrangement];
         for (double t = 0; t <= 1; t += .1) {
            all.add(new double[]{(s[0] + (s[3] - s[0]) * t) * m, s[1] + (s[4] - s[1]) * t, s[2] + (s[5] - s[2]) * t - 5 * (1 - t), 3});
         }
         all.add(new double[]{0, 0, 0, 27});
         all.add(new double[]{0, -38, 0, 4});
         LAND[arrangement] = all.toArray(new double[0][]);
      }
      return LAND[arrangement];
   }

   /** How far out the grass is laid. */
   static final int MEADOW = 76;

   /** The topmost block of the land at this place: a meadow that meets the feet of every room. */
   static int land(int arrangement, int x, int z) {
      double sum = 0, weight = 0;
      for (double[] p : meets(arrangement)) {
         double d = Math.max(.6, Math.hypot(x - p[0], z - p[1]) - p[3]);
         double w = 1 / (d * d * d);
         sum += p[2] * w;
         weight += w;
      }
      double r = Math.hypot(x, z), wild = Math.min(1, Math.max(0, r - 30) / 12);
      double w = 1 / 27000.0;
      double base = r > 60 ? (r - 60) * .12 : 0;
      double feet = (sum + base * w) / (weight + w) + (soft(x, z, 9, 44) - .5) * 1.6 * wild * Math.min(1, .02 / weight);
      return (int)Math.round(feet) - 1;
   }

   static List<BlockPos> meadow() {
      List<BlockPos> all = new ArrayList<>();
      for (int x = -MEADOW; x <= MEADOW; x++) {
         for (int z = -MEADOW; z <= MEADOW; z++) {
            if (Math.hypot(x, z) <= MEADOW) {
               all.add(new BlockPos(x, 0, z));
            }
         }
      }
      all.sort(java.util.Comparator.comparingDouble(p -> p.getX() * p.getX() + p.getZ() * p.getZ()));
      return all;
   }
}
