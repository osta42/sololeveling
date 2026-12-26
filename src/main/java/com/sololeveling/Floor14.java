package com.sololeveling;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.block.state.properties.WallSide;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;

/**
 * Floor 14, the Incinerator (docs/floors/14-incinerator.md): six lanes of fire between twelve furnaces, and at the end a
 * wall that is only black. Here are the place and its pictures; {@link Floor14Fight} is the fire and the fight,
 * {@link Floor14Mobs} the four a fire leaves, {@link Floor14Shapes} what is carved.
 */
public final class Floor14 extends FloorPlan {
   /** The southernmost to the northernmost lane: each burns eight rows, from this one on. */
   static final int[] LOW = {28, 14, 0, -14, -28, -42};
   /** The middles of the five breaks between them, which never burn: six rows, from three north of this to two south. */
   static final int[] BREAKS = {25, 11, -3, -17, -31};
   static final double[][] CARTS = {{-29, 23, 90}, {36, -4, 0}, {-29, -32, 90}, {15, -33, 90}};
   private static final double[][] WAY = {{0, 47}, {0, 41}, {-8, 29}, {-8, 21}, {10, 14}, {10, 8}, {13, -1}, {11, -9}, {7, -14}, {7, -20}, {0, -30}, {0, -54}};

   private Floor14Fight fight;

   public Floor14() {
      super(14);
   }

   /** The middle of a lane's fire. */
   static double middle(int lane) {
      return LOW[lane] + 3.5;
   }

   /** The north-west foot of every pier, four by four. */
   static int[][] piers() {
      int[][] all = new int[22][];
      int n = 0;
      for (int z : BREAKS) {
         for (int x : new int[] {-43, -22, 19, 40}) {
            all[n++] = new int[] {x, z - 2};
         }
      }
      all[n++] = new int[] {-43, 40};
      all[n] = new int[] {40, 40};
      return all;
   }

   @Override
   public BoundingBox room() {
      return new BoundingBox(-55, -10, -65, 55, 57, 64);
   }

   @Override
   public BlockPos entry() {
      return new BlockPos(0, 0, 57);
   }

   @Override
   public BlockPos heart() {
      return new BlockPos(0, 0, -31);
   }

   /** The tunnel under the grates is seven down. */
   @Override
   public int fallBelow() {
      return -9;
   }

   @Override
   public boolean ownTwist() {
      return true;
   }

   @Override
   public double reach(String shape) {
      return switch (shape) {
         case "fire" -> 52.0;
         case "hearth" -> 40.0;
         case "names", "inked" -> 60.0;
         default -> 24.0;
      };
   }

   // ---------------------------------------------------------------- blocks

   /** How high the vault stands over this line. */
   private static int vault(int x) {
      return (int)Math.round(30 + 23 * Math.sqrt(Math.max(0, 1 - x * x / 2401.0)));
   }

   /** Ash under the chutes: how high it lies, in half blocks. */
   static double ash(int x, int z) {
      double big = 5 * (1 - Math.pow(Math.hypot(x, z + 3) / 8.6, 1.3)), one = 2 * (1 - Math.pow(Math.hypot(x - 30, z - 11) / 3.5, 1.4)), two = 2 * (1 - Math.pow(Math.hypot(x - 30, z + 17) / 3.5, 1.4));
      return Math.max(0, Math.round(Math.max(big, Math.max(one, two)) * 2) / 2.0);
   }

   /** Where feet stand here, on the ash or beside it. */
   static double ground(double x, double z, double wide) {
      double high = 0;
      for (int i = -1; i <= 1; i++) {
         for (int k = -1; k <= 1; k++) {
            high = Math.max(high, ash((int)Math.round(x + i * wide), (int)Math.round(z + k * wide)));
         }
      }
      return high;
   }

   /** Brick, blacker the higher it stands. */
   private static Block brick(int x, int y, int z) {
      double p = Sculpt.hash(x, y, z), at = y + (Sculpt.hash(x / 2 + 40, y / 2, z / 2 + 40) - 0.5) * 9;
      if (at < 14) {
         return p < 0.66 ? Blocks.BRICKS : p < 0.84 ? Blocks.GRANITE : p < 0.93 ? Blocks.MUD_BRICKS : Blocks.NETHER_BRICKS;
      }
      if (at < 28) {
         return p < 0.75 ? Blocks.NETHER_BRICKS : p < 0.9 ? Blocks.CRACKED_NETHER_BRICKS : Blocks.POLISHED_BLACKSTONE_BRICKS;
      }
      return soot(x, y, z);
   }

   private static Block soot(int x, int y, int z) {
      if (Sculpt.hash(x / 4 + 60, y / 4, z / 4 + 60) > 0.86) {
         return Blocks.COAL_BLOCK;
      }
      double p = Sculpt.hash(x, y, z);
      return p < 0.45 ? Blocks.POLISHED_BLACKSTONE_BRICKS : p < 0.62 ? Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS : Blocks.BLACKSTONE;
   }

   private static boolean trodden(int x, int z) {
      for (int i = 0; i + 1 < WAY.length; i++) {
         double dx = WAY[i + 1][0] - WAY[i][0], dz = WAY[i + 1][1] - WAY[i][1], t = Math.clamp(((x - WAY[i][0]) * dx + (z - WAY[i][1]) * dz) / (dx * dx + dz * dz), 0.0, 1.0);
         if (Math.hypot(WAY[i][0] + dx * t - x, WAY[i][1] + dz * t - z) < 1.1 + 1.3 * Sculpt.hash(x, 3, z)) {
            return true;
         }
      }
      return false;
   }

   static boolean tunnel(int x, int z) {
      return x >= -37 && x <= -30 && z >= -47 && z <= 46;
   }

   private static void lit(FloorCanvas c, int x, int y, int z, int level) {
      if (c.empty(x, y, z)) {
         c.set(x, y, z, Blocks.LIGHT.defaultBlockState().setValue(BlockStateProperties.LEVEL, level));
      }
   }

   private static BlockState slab(Block block) {
      return block.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.BOTTOM);
   }

   @Override
   protected void build(FloorCanvas c) {
      this.floors(c);
      this.shell(c);
      this.furnaces(c);
      this.standing(c);
      this.bay(c);
      this.steps(c, 42);
      this.steps(c, -47);
      this.lights(c);
   }

   private void floors(FloorCanvas c) {
      for (int x = -46; x <= 46; x++) {
         for (int z = -61; z <= 47; z++) {
            if (z < -42 && Math.abs(x) > 33 && !tunnel(x, z)) {
               continue;
            }
            int lane = -1, brk = -1;
            for (int i = 0; i < 6; i++) {
               lane = z >= LOW[i] && z < LOW[i] + 8 ? i : lane;
               brk = i < 5 && z >= BREAKS[i] - 3 && z <= BREAKS[i] + 2 ? i : brk;
            }
            double p = Sculpt.hash(x, 1, z);
            Block top;
            if (lane >= 0) {
               int r = z - LOW[lane];
               boolean open = tunnel(x, z);
               top = open || r % 4 == 1 || r % 4 == 2 ? Blocks.WAXED_EXPOSED_COPPER_GRATE : p < 0.12 ? Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS : Blocks.POLISHED_BLACKSTONE_BRICKS;
               if (!open && Sculpt.blob(x, z * 2, 14) > (r == 0 || r == 7 ? 0.5 : 0.68)) {
                  top = Blocks.GRAY_CONCRETE_POWDER;
               }
               if (!open) {
                  c.set(x, -2, z, p > 0.8 ? Blocks.COAL_BLOCK : Blocks.BLACKSTONE);
               }
            } else if (z <= -56) {
               top = z == -56 ? Blocks.WAXED_OXIDIZED_CUT_COPPER : (x & 3) == 0 ? Blocks.POLISHED_BLACKSTONE_BRICKS : Blocks.WAXED_EXPOSED_COPPER_GRATE;
               c.set(x, -2, z, Blocks.COAL_BLOCK);
            } else {
               boolean kerb = brk >= 0 ? z == BREAKS[brk] - 3 || z == BREAKS[brk] + 2 : z == 36 || z == -43;
               top = kerb ? Blocks.POLISHED_GRANITE : trodden(x, z) ? Blocks.SMOOTH_SANDSTONE : p < 0.62 ? Blocks.MUD_BRICKS : p < 0.86 ? Blocks.PACKED_MUD : Blocks.BRICKS;
               c.set(x, -2, z, Blocks.BLACKSTONE);
            }
            c.set(x, -1, z, top);
         }
      }
      // the way under the grates
      for (int x = -38; x <= -29; x++) {
         for (int z = -48; z <= 47; z++) {
            boolean wall = x == -38 || x == -29 || z == -48 || z == 47;
            c.set(x, -9, z, Blocks.BLACKSTONE);
            for (int y = -8; y <= -2; y++) {
               if (wall) {
                  c.set(x, y, z, Sculpt.hash(x, y, z) < 0.7 ? Blocks.BRICKS : Blocks.NETHER_BRICKS);
               }
            }
            if (!wall) {
               double q = Sculpt.blob(x, z, 41);
               c.set(x, -8, z, q > 0.6 ? Blocks.LIGHT_GRAY_CONCRETE_POWDER : q > 0.46 ? Blocks.GRAY_CONCRETE_POWDER : Blocks.MUD_BRICKS);
            }
         }
      }
   }

   private void shell(FloorCanvas c) {
      for (int z = -61; z <= 47; z++) {
         int side = z >= -42 ? 47 : 33;
         boolean rib = false, edge = false;
         for (int b : BREAKS) {
            rib |= z >= b - 2 && z <= b + 1;
            edge |= z == b - 3 || z == b + 2;
         }
         rib |= z >= 40 && z <= 43 || z >= -53 && z <= -50;
         for (int x = -side; x <= side; x++) {
            int low = vault(x), high = Math.max(low, vault(Math.max(0, Math.abs(x) - 1)));
            for (int y = low; y <= high; y++) {
               c.set(x, y, z, soot(x, y, z));
            }
            int deep = rib ? 3 : edge ? 1 : Math.abs(x) % 9 == 0 ? 1 : 0;
            for (int y = low - deep; y < low; y++) {
               c.set(x, y, z, y == low - deep && rib ? Blocks.POLISHED_BLACKSTONE_BRICKS : soot(x, y, z));
            }
            boolean end = z == 47 || z == -61 || z == -43 && Math.abs(x) >= 33;
            if (Math.abs(x) == side || end) {
               for (int y = 0; y < low; y++) {
                  boolean black = z == -61 && Math.abs(x) <= 32 && y <= 46;
                  c.set(x, y, z, black ? Blocks.BLACK_CONCRETE : y == 10 || y == 23 ? Blocks.POLISHED_GRANITE : brick(x, y, z));
               }
            }
         }
      }
      // the two shoulders beside the court
      for (int x = 34; x <= 47; x++) {
         for (int y = 0; y < vault(x); y++) {
            c.set(x, y, -43, brick(x, y, -43));
            c.set(-x, y, -43, brick(-x, y, -43));
         }
      }
      // buttresses on the walls between the furnaces, and ledges that catch the soot
      for (int s = -1; s <= 1; s += 2) {
         for (int b : BREAKS) {
            for (int y = 0; y < 34; y++) {
               for (int z = b - 1; z <= b; z++) {
                  c.set(s * 46, y, z, y % 11 == 10 ? Blocks.POLISHED_GRANITE : brick(s * 46, y, z));
               }
            }
         }
         for (int z = -56; z <= -46; z += 5) {
            for (int y = 0; y < 44; y++) {
               c.set(s * 32, y, z, y % 11 == 10 ? Blocks.POLISHED_GRANITE : brick(s * 32, y, z));
            }
         }
      }
   }

   private static int arch(int y) {
      return y < 7 ? 8 : y == 7 ? 6 : y == 8 ? 4 : 0;
   }

   private void furnaces(FloorCanvas c) {
      for (int lane = 0; lane < 6; lane++) {
         int lo = LOW[lane], hi = lo + 7;
         for (int s = -1; s <= 1; s += 2) {
            // floor, sides and roof of the throat
            for (int x = 47; x <= 54; x++) {
               for (int z = lo - 1; z <= hi + 1; z++) {
                  boolean wall = z < lo || z > hi;
                  c.set(s * x, -1, z, x < 51 ? (z & 1) == 0 ? Blocks.POLISHED_BLACKSTONE_BRICKS : Blocks.WAXED_EXPOSED_COPPER_GRATE : Blocks.MAGMA_BLOCK);
                  c.set(s * x, -2, z, Blocks.BLACKSTONE);
                  if (x == 47) {
                     continue;
                  }
                  c.set(s * x, 9, z, Blocks.NETHER_BRICKS);
                  for (int y = 0; y < 9; y++) {
                     if (wall) {
                        c.set(s * x, y, z, Sculpt.hash(x, y, z) < 0.8 ? Blocks.NETHER_BRICKS : Blocks.RED_NETHER_BRICKS);
                     } else if (x == 51) {
                        c.set(s * x, y, z, Blocks.BARRIER);
                     } else if (x == 53) {
                        c.set(s * x, y, z, bed(lane, s, y, z) ? Blocks.SHROOMLIGHT : y < 6 ? Blocks.MAGMA_BLOCK : Blocks.NETHER_BRICKS);
                     }
                  }
               }
            }
            // the mouth in the wall, and an arch of granite round it
            for (int y = 0; y < 9; y++) {
               int half = arch(y) / 2;
               for (int z = lo - 1; z <= hi + 1; z++) {
                  boolean open = z >= lo + 4 - half && z < lo + 4 + half;
                  if (open) {
                     c.air(s * 47, y, z);
                  } else {
                     c.set(s * 47, y, z, Blocks.POLISHED_GRANITE);
                  }
               }
            }
            for (int z = lo - 1; z <= hi + 1; z++) {
               c.set(s * 47, 9, z, Blocks.POLISHED_GRANITE);
            }
         }
      }
   }

   /** Which blocks of a furnace's back wall are its fire. */
   static boolean bed(int lane, int side, int y, int z) {
      return y < 5 && Sculpt.hash(z * 3 + side, y * 5 + 1, lane + 9) < 0.42 - y * 0.05;
   }

   private void standing(FloorCanvas c) {
      for (int[] pier : piers()) {
         for (int x = pier[0]; x < pier[0] + 4; x++) {
            for (int z = pier[1]; z < pier[1] + 4; z++) {
               boolean in = x > pier[0] && x < pier[0] + 3 && z > pier[1] && z < pier[1] + 3;
               for (int y = 0; !in && y < vault(x); y++) {
                  c.set(x, y, z, y == 0 || y == 9 || y == 26 ? Blocks.POLISHED_GRANITE : brick(x, y, z));
               }
            }
         }
         // a foot and a collar, one wider
         for (int x = pier[0] - 1; x <= pier[0] + 4; x++) {
            for (int z = pier[1] - 1; z <= pier[1] + 4; z++) {
               boolean ring = x < pier[0] || x > pier[0] + 3 || z < pier[1] || z > pier[1] + 3, corner = (x < pier[0] || x > pier[0] + 3) && (z < pier[1] || z > pier[1] + 3);
               if (ring && !corner && Math.abs(x) < 46) {
                  c.set(x, 26, z, slab(Blocks.POLISHED_BLACKSTONE_BRICK_SLAB));
               }
            }
         }
      }
      // arches from pier to pier along the hall, over every lane
      for (int lane = 1; lane < 5; lane++) {
         for (int x0 : new int[] {-22, 19}) {
            for (int z = LOW[lane] - 1; z <= LOW[lane] + 8; z++) {
               double t = (z - LOW[lane] - 3.5) / 5.4;
               int low = (int)Math.round(27 + 7 * Math.sqrt(Math.max(0, 1 - t * t)));
               for (int x = x0 + 1; x <= x0 + 2; x++) {
                  for (int y = low; y <= 37; y++) {
                     c.set(x, y, z, y == low || y == 37 ? Blocks.POLISHED_BLACKSTONE_BRICKS : brick(x, y, z));
                  }
               }
            }
         }
      }
      // fire walls
      int[][] walls = {{25, -18, -13}, {25, -3, 18}, {25, 22, 34}, {11, -34, -22}, {11, -18, 5}, {11, 15, 18}, {-17, -34, -22}, {-17, -18, 2}, {-17, 12, 18}};
      for (int[] w : walls) {
         for (int x = w[1]; x <= w[2]; x++) {
            for (int y = 0; y < 3; y++) {
               c.put(x, y, w[0], y < 2 && Sculpt.hash(x, y, w[0]) < 0.3 ? Blocks.NETHER_BRICKS : Blocks.BRICKS);
            }
            if (c.empty(x, 3, w[0])) {
               c.set(x, 3, w[0], slab(Blocks.MUD_BRICK_SLAB));
            }
         }
      }
      // ash
      for (int x = -9; x <= 34; x++) {
         for (int z = -22; z <= 15; z++) {
            double high = ash(x, z);
            if (high <= 0) {
               continue;
            }
            int full = (int)high;
            double p = Sculpt.hash(x, 9, z);
            for (int y = 0; y < full; y++) {
               c.set(x, y, z, y == full - 1 && high == full ? p < 0.55 ? Blocks.LIGHT_GRAY_CONCRETE_POWDER : p < 0.85 ? Blocks.WHITE_CONCRETE_POWDER : Blocks.GRAY_CONCRETE_POWDER : Blocks.ANDESITE);
            }
            if (high > full) {
               c.set(x, full, z, slab(p < 0.6 ? Blocks.ANDESITE_SLAB : Blocks.DIORITE_SLAB));
            }
         }
      }
      for (double[] cart : CARTS) {
         for (int i = -1; i <= 1; i++) {
            c.set((int)cart[0] + (cart[2] != 0 ? i : 0), 0, (int)cart[1] + (cart[2] != 0 ? 0 : i), Sculpt.WALL);
         }
      }
   }

   private void bay(FloorCanvas c) {
      for (int x = -15; x <= 15; x++) {
         for (int z = 47; z <= 63; z++) {
            boolean wall = Math.abs(x) == 15 || z == 63;
            if (z > 47) {
               c.set(x, -1, z, Math.abs(x) <= 2 ? Blocks.RED_WOOL : Blocks.DEEPSLATE_TILES);
               c.set(x, 12, z, z % 5 == 3 ? Blocks.POLISHED_DEEPSLATE : Blocks.DEEPSLATE_TILES);
               if (z % 5 == 3 && !wall) {
                  c.set(x, 11, z, Math.abs(x) > 12 ? Blocks.POLISHED_DEEPSLATE.defaultBlockState() : Blocks.DEEPSLATE_TILE_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.TOP));
               }
            }
            for (int y = 0; wall && z > 47 && y < 12; y++) {
               c.set(x, y, z, z % 5 == 3 || y == 0 || y == 7 ? Blocks.POLISHED_DEEPSLATE : Sculpt.hash(x, y, z) < 0.12 ? Blocks.CRACKED_DEEPSLATE_BRICKS : Blocks.DEEPSLATE_BRICKS);
            }
         }
      }
      // it opens wide on the hall
      for (int x = -11; x <= 11; x++) {
         for (int y = 0; y < 12; y++) {
            boolean open = Math.abs(x) <= (y < 9 ? 10 : y == 9 ? 9 : y == 10 ? 8 : 6);
            if (open) {
               c.air(x, y, 47);
            } else {
               c.set(x, y, 47, Blocks.POLISHED_GRANITE);
            }
         }
      }
      // the runner ends where the heat has been
      for (int z = 40; z <= 47; z++) {
         for (int x = -2; x <= 2; x++) {
            double p = Sculpt.hash(x, 7, z);
            if (p < (z - 39) / 7.5) {
               c.set(x, -1, z, Blocks.RED_WOOL);
            } else if (p < (z - 37) / 7.0) {
               c.set(x, -1, z, Blocks.BLACK_WOOL);
            }
         }
      }
      for (int i = 0; i < 6; i++) {
         int x = i < 3 ? -12 : 11, z = 50 + i % 3 * 4;
         c.fill(x, 0, z - 1, x + 1, 0, z + 2, Blocks.BARRIER);
      }
      for (int s = -1; s <= 1; s += 2) {
         for (int z = 51; z <= 61; z += 5) {
            c.set(s * 14, 7, z, Blocks.LANTERN.defaultBlockState().setValue(BlockStateProperties.HANGING, true));
            c.set(s * 14, 8, z, Blocks.POLISHED_DEEPSLATE);
         }
      }
   }

   /** Half steps from the hall down to the tunnel, four wide, going west from x -14; {@code z} is their north row. */
   private void steps(FloorCanvas c, int z) {
      for (int x = -29; x <= -14; x++) {
         for (int w = z - 1; w <= z + 4; w++) {
            boolean side = w == z - 1 || w == z + 4;
            int i = -15 - x;
            if (side || x == -14) {
               for (int y = -8; y <= -2; y++) {
                  if (x != -29) {
                     c.set(x, y, w, Blocks.BRICKS);
                  }
               }
               continue;
            }
            if (x == -29) {
               c.clear(x, -7, w, x, -4, w);
               c.set(x, -8, w, Blocks.MUD_BRICKS);
               continue;
            }
            double top = -(i + 1) / 2.0;
            int full = (int)Math.floor(top);
            boolean half = top > full;
            c.clear(x, full, w, x, x >= -21 ? -1 : -2, w);
            for (int y = Math.max(-9, full - 2); y < full; y++) {
               c.set(x, y, w, Blocks.MUD_BRICKS);
            }
            if (half) {
               c.set(x, full, w, slab(Blocks.MUD_BRICK_SLAB));
            }
         }
      }
      // a wall round the hole, too high to step over
      for (int x = -22; x <= -15; x++) {
         c.set(x, 0, z - 1, fence(x > -22, x < -15, false, x == -22));
         c.set(x, 0, z + 4, fence(x > -22, x < -15, x == -22, false));
      }
      for (int w = z; w < z + 4; w++) {
         c.set(-22, 0, w, fence(false, false, true, true));
      }
   }

   private static BlockState fence(boolean west, boolean east, boolean north, boolean south) {
      return Blocks.BRICK_WALL.defaultBlockState().setValue(WallBlock.WEST_WALL, west ? WallSide.LOW : WallSide.NONE).setValue(WallBlock.EAST_WALL, east ? WallSide.LOW : WallSide.NONE)
         .setValue(WallBlock.NORTH_WALL, north ? WallSide.LOW : WallSide.NONE).setValue(WallBlock.SOUTH_WALL, south ? WallSide.LOW : WallSide.NONE)
         .setValue(WallBlock.UP, !(west && east && !north && !south) && !(north && south && !west && !east));
   }

   /** The lamps of a furnace while its lane lives: x from the middle, height, strength. */
   static final int[][] GLOW = {{49, 4, 14}, {44, 5, 13}, {38, 5, 10}, {32, 5, 7}};

   private void lights(FloorCanvas c) {
      for (int lane = 0; lane < 6; lane++) {
         for (int s = -1; s <= 1; s += 2) {
            for (int[] g : GLOW) {
               lit(c, s * g[0], g[1], LOW[lane] + 3, g[2]);
            }
         }
      }
      for (int[] pier : piers()) {
         lit(c, pier[0] + 1, 5, pier[1] + 5, 11);
         lit(c, pier[0] + 1, 5, pier[1] - 1, 8);
      }
      // so that the ground can always be read
      for (int x = -42; x <= 42; x += 7) {
         for (int z = -57; z <= 44; z += 7) {
            if (z > -43 || Math.abs(x) < 32) {
               lit(c, x, 4, z, 9);
            }
         }
      }
      // enough on the brick above to know how high it goes
      for (int z = -52; z <= 44; z += 14) {
         for (int x = -36; x <= 36; x += 12) {
            if (z > -43 || Math.abs(x) < 30) {
               lit(c, x, 18, z, 9);
               lit(c, x, Math.min(32, vault(x) - 6), z, 6);
            }
         }
      }
      for (int x = -12; x <= 12; x += 6) {
         for (int z = 50; z <= 62; z += 6) {
            lit(c, x, 5, z, 10);
         }
      }
      for (int i = 0; i < 10; i++) {
         lit(c, -31, -4, 40 - i * 9, 11);
         lit(c, -35, -5, 36 - i * 9, 9);
      }
      for (int z : new int[] {43, -45}) {
         lit(c, -25, -4, z, 8);
         lit(c, -17, 1, z, 9);
      }
   }

   // ---------------------------------------------------------------- shapes

   @Override
   public List<String> shapes() {
      List<String> all = new java.util.ArrayList<>(List.of("hall", "fire", "door", "clinker", "raker", "pall", "pallhot", "tally", "tag", "hearth", "names", "inked", "reader0", "reader1", "reader2", "reader3"));
      for (int i = 0; i < Floor14Shapes.TAGS.length; i++) {
         all.add("sleeper" + i);
      }
      return all;
   }

   @Override
   protected void shape(String name, SculptProps s) {
      Floor14Shapes.draw(name, s);
   }

   /** Places the camera of the test stands on: the fight shows its scenes there to one who cannot be hurt. */
   static final double[] SEE_HUSH = {-6, 26}, SEE_BURN = {-8, 24}, SEE_MOMENT = {0, -33}, SEE_WALL = {0, -51}, SEE_END = {0, -41};

   @Override
   public List<View> views() {
      List<View> all = new java.util.ArrayList<>(List.of(new View("lift", 0, 0.5, 57, 180, -4), new View("hush", SEE_HUSH[0], 0, SEE_HUSH[1], 10, 12, 36, null, -1),
         new View("lane-burning", SEE_BURN[0], 0, SEE_BURN[1], 20, 8, 62, null, -1), new View("lane-along", -36, 0.5, 27, -80, 4, 60, null, -1),
         new View("under-the-grate", -33, -7, 24, 0, -30, 60, null, -1), new View("tunnel-sleepers", -31.5, -7, 2, 60, 22, 40, null, -1), new View("heap", 15, 0.5, 9, 128, -4),
         new View("furnace", 33, 0.5, 18, -90, -6)));
      Object[][] acts = {{"clinker", Floor14Mobs.Clinker.ROLL, 12}, {"clinker", Floor14Mobs.Clinker.CRACK, 20}, {"clinker", Floor14Mobs.Clinker.BOUNCE, 5}, {"clinker", Floor14Mobs.HEAT, 10}, {"raker", Floor14Mobs.Raker.HAUL, 12},
         {"raker", Floor14Mobs.Raker.HAUL, 21}, {"raker", Floor14Mobs.Raker.BACKHAND, 12}, {"raker", Floor14Mobs.Raker.BACKHAND, 16}, {"raker", Floor14Mobs.Raker.STOKE, 22}, {"raker", Floor14Mobs.Raker.EMBERS, 16}, {"raker", Floor14Mobs.Raker.EMBERS, 25}, {"raker", Floor14Mobs.Raker.VAULT, 17}, {"raker", Floor14Mobs.HEAT, 10},
         {"pall", Floor14Mobs.Pall.HEM, 12}, {"pall", Floor14Mobs.Pall.SIFT, 18}, {"pall", Floor14Mobs.Pall.FOLD, 24}, {"pall", Floor14Mobs.Pall.WRAP, 13}, {"pall", Floor14Mobs.Pall.WRAP, 19}, {"pall", Floor14Mobs.HEAT, 10}};
      for (Object[] a : acts) {
         all.add(new View(a[0] + "-" + a[1] + "-" + a[2], 9, 0, 24, 90, 4, (int)a[2], (String)a[0], (int)a[1]));
      }
      all.add(new View("moment-letters", SEE_MOMENT[0], 0, SEE_MOMENT[1], 180, -16, 112, null, -1));
      all.add(new View("moment-all", SEE_MOMENT[0], 0, SEE_MOMENT[1], 180, -16, 66, null, -1));
      all.add(new View("moment-rises", SEE_MOMENT[0], 0, SEE_MOMENT[1], 180, -4, 96, null, -1));
      Object[][] tally = {{Floor14Mobs.Tally.SLEEVE, 15}, {Floor14Mobs.Tally.SLEEVE, 20}, {Floor14Mobs.Tally.COUNT, 14}, {Floor14Mobs.Tally.BREATH, 26}, {Floor14Mobs.Tally.BREATH, 32},
         {Floor14Mobs.Tally.TOTAL, 30}, {Floor14Mobs.Tally.READ, 30}, {Floor14Mobs.Tally.NAME, 22}, {Floor14Mobs.Tally.NAME, 31}, {Floor14Mobs.Tally.SMOKE, 14}};
      for (Object[] a : tally) {
         all.add(new View("tally-" + a[0] + "-" + a[1], 4, 0, -44, 180, -6, (int)a[1], "tally", (int)a[0]));
      }
      all.add(new View("names", SEE_WALL[0], 0, SEE_WALL[1], 180, -4, 60, null, -1));
      all.add(new View("end-readers", SEE_END[0], 0.5, SEE_END[1], 180, -8, 320, null, -1));
      all.add(new View("end-ladder", 18, 0.5, -48, -148, -10, 40, null, -1));
      all.add(new View("high", 0, 30, 44, 180, 28));
      return all;
   }

   // ---------------------------------------------------------------- the fight

   @Override
   protected void register() {
      Floor14Mobs.register();
   }

   @Override
   protected void attributes(EntityAttributeCreationEvent event) {
      event.put(Floor14Mobs.CLINKER.get(), FloorMob.stats(0.5, 1.0, 0.3).build());
      event.put(Floor14Mobs.RAKER.get(), FloorMob.stats(1.0, 1.0, 0.22).build());
      event.put(Floor14Mobs.PALL.get(), FloorMob.stats(0.8, 1.0, 0.2).build());
      event.put(Floor14Mobs.TALLY.get(), FloorMob.stats(3.0, 1.0, 0.2).build());
   }

   @Override
   public int enemies() {
      return 15;
   }

   /** The fight going on here, or null. */
   static Floor14Fight on(FloorStage stage) {
      Floor14Fight fight = FloorPlan.of(14) instanceof Floor14 plan ? plan.fight : null;
      return fight != null && fight.stage == stage ? fight : null;
   }

   @Override
   protected void begin(FloorStage stage) {
      this.fight = new Floor14Fight(stage);
      this.fight.begin();
   }

   @Override
   protected void tick(FloorStage stage) {
      if (this.fight != null && this.fight.stage == stage) {
         this.fight.tick();
      }
   }

   @Override
   protected void won(FloorStage stage) {
      if (this.fight != null && this.fight.stage == stage) {
         this.fight.won();
      }
   }
}
