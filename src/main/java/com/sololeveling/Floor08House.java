package com.sololeveling;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.SlabType;

/**
 * The glasshouses of floor 8 (docs/floors/08-physic-garden.md) as blocks. Two questions make them: how high the ground is
 * at a place ({@link #ground}) and how high the roof ({@link #roof}). Walls stand wherever ground ends, and behind every
 * pane there is earth, so no light and no eye gets out.
 */
final class Floor08House {
   static final int NONE = 0, PORCH = 1, SEED = 2, TRELLIS = 3, GREAT = 4, HARVEST = 5, SHADE = 6, DOOR = 7;
   /** The middle of the Great House and of its well. */
   static final int GZ = -12;
   private static final double R = 34;

   /** A bed's middle, the height of the ground it is in, and its place in the count of its house. */
   record Bed(double x, int y, int z, int n) {
   }

   static final List<Bed> SOWN = new ArrayList<>(), FLOWER = new ArrayList<>(), CUT = new ArrayList<>(), BARE = new ArrayList<>();
   /** Lights that are the day's in the Great House, the west half before the east, each half from the edge inward. */
   static final List<BlockPos> DAY = new ArrayList<>();
   /** The moonflowers' light, from the well outward. */
   static final List<BlockPos> MOON = new ArrayList<>();

   static {
      for (int side = -1; side <= 1; side += 2) {
         for (int i = 0; i < 8; i++) {
            double x = side * (7.5 + 5 * i);
            SOWN.add(new Bed(x, 0, 45, SOWN.size()));
            SOWN.add(new Bed(x, 0, 36, SOWN.size()));
            if (i > 0 && i < 6) {
               SOWN.add(new Bed(x, 0, 27, SOWN.size()));
            }
            CUT.add(new Bed(side * (10.5 + 5 * i), 6, -53, CUT.size()));
            CUT.add(new Bed(side * (10.5 + 5 * i), 6, -64, CUT.size()));
         }
         for (int i = 0; i < 6; i++) {
            for (int k = 0; k < 3; k++) {
               for (int north = -1; north <= 1; north += 2) {
                  double x = 7.5 + 5 * i;
                  int z = 8 + 8 * k;
                  if (Math.hypot(x, z) >= 17 && x + 1 < 29.5 && x + 1 + z + 2.5 < 29.5 * Math.sqrt(2)) {
                     FLOWER.add(new Bed(side * x, 3, GZ + north * z, FLOWER.size()));
                  } else if (k > 0 && i == 0) {
                     FLOWER.add(new Bed(side * x, 3, GZ + north * z, FLOWER.size()));
                  }
               }
            }
         }
      }
      for (int i = 0; i < 5; i++) {
         BARE.add(new Bed(-65.5 + 5 * i, 0, 4, BARE.size()));
         BARE.add(new Bed(-65.5 + 5 * i, 0, 12, BARE.size()));
         if (i > 2) {
            BARE.add(new Bed(-65.5 + 5 * i, 0, -31, BARE.size()));
            BARE.add(new Bed(-65.5 + 5 * i, 0, -23, BARE.size()));
         }
      }
      for (int x = -28; x <= 28; x += 7) {
         for (int z = -28; z <= 28; z += 7) {
            if (great(x, GZ + z) && great(x + Integer.signum(x) * 2, GZ + z + Integer.signum(z) * 2) && Math.hypot(x, z) > 9) {
               DAY.add(new BlockPos(x, 7, GZ + z));
            }
         }
      }
      for (int x = -22; x <= 22; x += 11) {
         for (int z = -22; z <= 22; z += 11) {
            if (Math.abs(x) + Math.abs(z) < 40) {
               DAY.add(new BlockPos(x, 23, GZ + z));
            }
         }
      }
      DAY.sort(java.util.Comparator.comparingDouble((BlockPos p) -> -Math.hypot(p.getX(), p.getZ() - GZ)).thenComparingLong(BlockPos::asLong));
      for (Bed b : FLOWER) {
         MOON.add(BlockPos.containing(b.x + 0.5, 4, b.z));
      }
      for (int i = 0; i < 10; i++) {
         double a = Math.PI * 2 * i / 10;
         MOON.add(new BlockPos((int)Math.round(Math.cos(a) * 11), 5, GZ + (int)Math.round(Math.sin(a) * 11)));
      }
      for (int i = 0; i < 12; i++) {
         double a = Math.PI * 2 * (i + 0.5) / 12;
         MOON.add(new BlockPos((int)Math.round(Math.cos(a) * 28), 9, GZ + (int)Math.round(Math.sin(a) * 28)));
      }
      MOON.sort(java.util.Comparator.comparingDouble((BlockPos p) -> Math.hypot(p.getX(), p.getZ() - GZ)).thenComparingLong(BlockPos::asLong));
   }

   private final FloorCanvas c;

   Floor08House(FloorCanvas c) {
      this.c = c;
   }

   // ---------------------------------------------------------------- the two questions

   static boolean great(double x, double z) {
      double u = Math.abs(x), v = Math.abs(z - GZ);
      return u < R && v < R && u + v < R * Math.sqrt(2);
   }

   static boolean well(double x, double z) {
      return Math.hypot(x, z - GZ) < 7.6;
   }

   private static boolean in(int v, int low, int high) {
      return v >= low && v <= high;
   }

   static int house(int x, int z) {
      int u = Math.abs(x);
      if (u <= 13 && in(z, 51, 68)) {
         return PORCH;
      }
      if (z == 50 && u <= 5) {
         return DOOR;
      }
      if (u <= 44 && in(z, 23, 49)) {
         return SEED;
      }
      if (z == 22 && (in(u, 37, 43) || u <= 13)) {
         return DOOR;
      }
      if (great(x, z)) {
         return GREAT;
      }
      if (in(z, -35, 21) && in(u, 37, 68)) {
         return x > 0 ? TRELLIS : SHADE;
      }
      if (in(z, -15, -8) && in(u, 34, 36) || z == -46 && u <= 6 || in(z, -46, -36) && in(u, 40, 45)) {
         return DOOR;
      }
      return in(z, -68, -47) && u <= 49 ? HARVEST : NONE;
   }

   /** How high feet stand here: whole or half blocks. NaN where there is no floor. */
   static double ground(int x, int z) {
      switch (house(x, z)) {
         case PORCH, SEED:
            return 0;
         case HARVEST:
            return 6;
         case GREAT:
            return Math.abs(x) <= 6 && z <= -41 ? 3 + 0.5 * (-40 - z) : 3;
         case TRELLIS:
            return x <= 43 && z >= 17 ? 0.5 * (23 - z) : 3;
         case SHADE:
            if (in(z, -15, -8) && x >= -41) {
               return 0.5 * (x + 42);
            }
            return z == -35 && in(x, -45, -40) ? 0.5 : 0;
         case DOOR:
            if (z == 50) {
               return 0;
            }
            if (z == 22) {
               return Math.abs(x) <= 13 ? 3 : x > 0 ? 0.5 : 0;
            }
            if (z == -46 && Math.abs(x) <= 6) {
               return 6;
            }
            if (z <= -36) {
               return x > 0 ? 3 + Math.min(3, 0.5 * (-36 - z)) : 0.5 * (-34 - z);
            }
            return 3;
         default:
            return Double.NaN;
      }
   }

   /** The block the roof is at over this place. */
   static int roof(int x, int z) {
      int u = Math.abs(x);
      return switch (house(x, z)) {
         case PORCH -> (int)Math.round(7.4 + 4.6 * Math.sqrt(1 - x * x / 225.0));
         case SEED -> (int)Math.round(12 + (49 - z) * 14 / 26.0);
         case GREAT -> {
            double dz = Math.abs(z - GZ), d = Math.max(Math.max(u, dz), (u + dz) / Math.sqrt(2)) / R;
            yield (int)Math.round(26 + 22 * Math.sqrt(Math.max(0, 1 - d * d)));
         }
         case HARVEST -> (int)Math.round(28 - Math.abs(z + 57.5) * 0.76);
         case TRELLIS -> u <= 48 ? 12 : u <= 62 ? (int)Math.round(12 + (u - 48) * 0.72) : 22 - (u - 62) / 2;
         case SHADE -> u <= 48 ? 12 : u <= 60 ? 12 + (u - 48) / 2 : 18 - (u - 60) / 3;
         case DOOR -> z == 22 && u <= 13 ? 26 : z == 50 ? 11 - u / 2 : (int)Math.ceil(ground(x, z)) + 8 - (z == -46 && u <= 6 ? u / 3 - 2 : 0);
         default -> 0;
      };
   }

   /** Where the sun goes when it is not in the sky: a box behind louvres in the west wall and in the east. */
   private static boolean horizon(int x, int y, int z) {
      return in(Math.abs(x), 34, 46) && in(y, 13, 25) && in(z, -19, -5);
   }

   private static boolean inside(int x, int y, int z) {
      double g = ground(x, z);
      return !Double.isNaN(g) && y >= g - 1 && y <= roof(x, z) || horizon(x, y, z);
   }

   // ---------------------------------------------------------------- building

   private static BlockState leaves(Block block) {
      return block.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true).setValue(LeavesBlock.DISTANCE, 1);
   }

   static BlockState light(int level) {
      return Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL, level);
   }

   private static double hash(int x, int y, int z) {
      return Sculpt.hash(x, y, z);
   }

   private static Block glass(int x, int y, int z) {
      double p = hash(x, y * 5 + 1, z);
      // paler where the moss behind is thin: in patches, not pane by pane
      double pale = Sculpt.blob(x + z, y * 2 + (x - z) / 3, 47);
      return p < 0.02 ? Blocks.GLASS : pale + 0.08 * p > 0.62 ? Blocks.LIME_STAINED_GLASS : Blocks.GREEN_STAINED_GLASS;
   }

   private static Block rib(int x, int y, int z) {
      return hash(x, y, z + 40) < 0.16 ? Blocks.WAXED_WEATHERED_CUT_COPPER : Blocks.WAXED_OXIDIZED_CUT_COPPER;
   }

   /** Earth in slanting layers with stones and roots, moss above it, and rock where nobody looks. */
   private static Block earth(int x, int y, int z) {
      double p = hash(x, y, z);
      double layer = y + 0.35 * x + 0.22 * z + 2 * Sculpt.blob(x + z, y, 8);
      if (y > 14 + 7 * Sculpt.blob(x - z, 3, 21)) {
         return p < 0.55 ? Blocks.MOSS_BLOCK : p < 0.8 ? Blocks.DEEPSLATE : Blocks.COBBLED_DEEPSLATE;
      }
      if (p < 0.05) {
         return Blocks.COBBLED_DEEPSLATE;
      }
      return switch (Math.floorMod((int)Math.floor(layer / 2), 5)) {
         case 0 -> Blocks.PACKED_MUD;
         case 1 -> p < 0.4 ? Blocks.MUDDY_MANGROVE_ROOTS : Blocks.MUD;
         case 2 -> Blocks.ROOTED_DIRT;
         case 3 -> Blocks.MUD;
         default -> Blocks.COARSE_DIRT;
      };
   }

   void build() {
      this.floors();
      this.walls();
      this.roofs();
      this.horizons();
      this.well();
      this.earthBehind();
      this.green();
      this.fittings();
      this.lights();
   }

   private void floors() {
      for (int x = -69; x <= 69; x++) {
         for (int z = -69; z <= 69; z++) {
            double g = ground(x, z);
            if (Double.isNaN(g) || well(x, z)) {
               continue;
            }
            int top = (int)Math.floor(g) - 1, low = top - 1;
            for (int[] n : new int[][] {{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
               double o = ground(x + n[0], z + n[1]);
               if (!Double.isNaN(o)) {
                  low = Math.min(low, (int)Math.floor(o) - 2);
               }
            }
            for (int y = low; y < top; y++) {
               this.c.set(x, y, z, Blocks.TUFF_BRICKS);
            }
            this.c.set(x, top, z, this.paving(x, z));
            if (g != Math.floor(g)) {
               this.c.set(x, top + 1, z, Blocks.TUFF_BRICK_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.BOTTOM));
            }
         }
      }
      for (List<Bed> beds : List.of(SOWN, FLOWER, CUT, BARE)) {
         for (Bed b : beds) {
            int x0 = (int)Math.floor(b.x);
            for (int x = x0; x <= x0 + 1; x++) {
               for (int z = b.z - 2; z <= b.z + 2; z++) {
                  this.c.set(x, b.y - 1, z, beds == BARE ? hash(x, 1, z) < 0.5 ? Blocks.COARSE_DIRT : Blocks.PACKED_MUD : hash(x, 2, z) < 0.4 ? Blocks.PACKED_MUD : Blocks.ROOTED_DIRT);
               }
            }
         }
      }
   }

   private Block paving(int x, int z) {
      double p = hash(x, 77, z);
      int u = Math.abs(x);
      switch (house(x, z)) {
         case PORCH -> {
            return u <= 2 ? Blocks.RED_WOOL : u == 3 ? Blocks.WAXED_CUT_COPPER : p < 0.07 ? Blocks.CRACKED_DEEPSLATE_TILES : Blocks.DEEPSLATE_TILES;
         }
         case GREAT -> {
            double dz = z - GZ, r = Math.hypot(x, dz), a = Math.atan2(dz, x), slice = Math.PI / 8, off = Math.abs(a / slice - Math.round(a / slice)) * slice * r;
            if (r < 9.6) {
               return Blocks.WAXED_WEATHERED_CUT_COPPER;
            }
            if (r < 15) {
               return off < 0.6 ? Blocks.WAXED_WEATHERED_CUT_COPPER : r > 14 ? Blocks.POLISHED_DEEPSLATE : Blocks.POLISHED_TUFF;
            }
            if (u <= 4 || Math.abs(dz) <= 4) {
               return u == 4 && Math.abs(dz) > 4 || Math.abs(dz) == 4 && u > 4 ? Blocks.POLISHED_DEEPSLATE : p < 0.08 ? Blocks.MOSSY_COBBLESTONE : (x + z & 3) == 0 ? Blocks.POLISHED_TUFF : Blocks.TUFF_BRICKS;
            }
            return p < 0.16 ? Blocks.MOSS_BLOCK : p < 0.3 ? Blocks.MOSSY_COBBLESTONE : Blocks.TUFF_BRICKS;
         }
         case SHADE -> {
            return p < 0.38 ? Blocks.MOSS_BLOCK : p < 0.75 ? Blocks.MOSSY_STONE_BRICKS : Blocks.MOSSY_COBBLESTONE;
         }
         case HARVEST -> {
            return in(z, -59, -57) ? Blocks.TUFF_BRICKS : z == -60 || z == -56 ? Blocks.POLISHED_TUFF : p < 0.1 ? Blocks.STRIPPED_SPRUCE_WOOD : Blocks.SPRUCE_PLANKS;
         }
         default -> {
            // the runner ends frayed where the soil begins
            if (u <= 2 && z >= 40 + 3 * p && z <= 50) {
               return Blocks.RED_WOOL;
            }
            if (u == 3 && z >= 43 && z <= 50) {
               return Blocks.WAXED_CUT_COPPER;
            }
            return p < 0.07 ? Blocks.MOSSY_COBBLESTONE : p < 0.13 ? Blocks.MOSS_BLOCK : (x * 3 + z) % 7 == 0 ? Blocks.POLISHED_TUFF : Blocks.TUFF_BRICKS;
         }
      }
   }

   private void walls() {
      for (int x = -69; x <= 69; x++) {
         for (int z = -69; z <= 69; z++) {
            boolean door = house(x, z) == DOOR;
            if (house(x, z) != NONE && !door) {
               continue;
            }
            int top = -99, low = 99;
            boolean porch = true;
            for (int dx = -1; dx <= 1; dx++) {
               for (int dz = -1; dz <= 1; dz++) {
                  int h = house(x + dx, z + dz);
                  if (h == NONE || door && h == DOOR) {
                     continue;
                  }
                  top = Math.max(top, roof(x + dx, z + dz));
                  low = Math.min(low, (int)Math.floor(ground(x + dx, z + dz)) - 1);
                  porch &= h == PORCH || h == DOOR && z > 40;
               }
            }
            if (door) {
               // a wall over the way through, its lowest block the arch
               int from = roof(x, z);
               for (int y = from; y <= Math.max(from, top); y++) {
                  this.c.set(x, y, z, y == from ? Blocks.WAXED_OXIDIZED_CUT_COPPER : z == 50 ? Blocks.DEEPSLATE_BRICKS : this.pane(x, y, z, from));
               }
               continue;
            }
            for (int y = low; y <= top; y++) {
               if (porch) {
                  this.c.set(x, y, z, y < 0 ? Blocks.DEEPSLATE_BRICKS : y < 4 ? y == 3 || Math.floorMod(x + z, 5) == 0 ? Blocks.STRIPPED_DARK_OAK_WOOD : Blocks.DARK_OAK_PLANKS : Math.floorMod(x + z, 10) == 0 ? Blocks.WAXED_OXIDIZED_CUT_COPPER : Blocks.DEEPSLATE_BRICKS);
               } else {
                  this.c.set(x, y, z, y < low + 3 ? y == low + 2 ? Blocks.POLISHED_TUFF : hash(x, y, z) < 0.2 ? Blocks.MOSSY_STONE_BRICKS : Blocks.DEEPSLATE_BRICKS : this.pane(x, y, z, low));
               }
            }
         }
      }
   }

   /** One place of a glass wall: a rib, or a pane between ribs. */
   private Block pane(int x, int y, int z, int low) {
      boolean slope = Math.abs(x) > 14 && Math.abs(x) < 34 && z > -46 && z < 22;
      int along = slope ? x : house(x, z + 1) != NONE || house(x, z - 1) != NONE ? x : z;
      return Math.floorMod(along, 6) == 0 || Math.floorMod(y - low, 8) == 3 ? rib(x, y, z) : glass(x, y, z);
   }

   private void roofs() {
      for (int x = -69; x <= 69; x++) {
         for (int z = -69; z <= 69; z++) {
            int h = house(x, z);
            if (h == NONE || h == DOOR) {
               continue;
            }
            int top = roof(x, z), low = top;
            for (int[] n : new int[][] {{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
               if (house(x + n[0], z + n[1]) == h) {
                  low = Math.min(low, roof(x + n[0], z + n[1]) + 1);
               }
            }
            for (int y = low; y <= top; y++) {
               this.c.set(x, y, z, this.roofing(h, x, y, z));
            }
         }
      }
   }

   private Block roofing(int h, int x, int y, int z) {
      boolean bar;
      switch (h) {
         case PORCH -> {
            return Math.floorMod(z, 6) == 0 ? Blocks.WAXED_OXIDIZED_CUT_COPPER : Blocks.DARK_OAK_PLANKS;
         }
         case GREAT -> {
            double dz = z - GZ, r = Math.hypot(x, dz), a = Math.atan2(dz, x), slice = Math.PI / 12, off = Math.abs(a / slice - Math.round(a / slice)) * slice * r;
            double d = Math.max(Math.max(Math.abs(x), Math.abs(dz)), (Math.abs(x) + Math.abs(dz)) / Math.sqrt(2));
            bar = r < 4 || off < (Math.round(a / slice) % 2 == 0 ? 0.75 : r > 14 ? 0.5 : 0) || Math.abs(d - 13) < 0.5 || Math.abs(d - 24) < 0.5;
         }
         case SEED -> bar = Math.floorMod(x, 6) == 0 || Math.floorMod(z, 9) == 0;
         case HARVEST -> bar = Math.floorMod(x, 6) == 0 || z == -57 || z == -58 || Math.floorMod(z + 57, 7) == 0;
         default -> bar = Math.floorMod(z, 6) == 0 || Math.floorMod(x, 8) == 0;
      }
      return bar ? rib(x, y, z) : glass(x, y, z);
   }

   private void horizons() {
      for (int side = -1; side <= 1; side += 2) {
         for (int u = 33; u <= 47; u++) {
            for (int y = 12; y <= 26; y++) {
               for (int z = -20; z <= -4; z++) {
                  boolean hollow = horizon(side * u, y, z);
                  boolean edge = y == 12 || y == 26 || z == -20 || z == -4;
                  if (hollow) {
                     this.c.air(side * u, y, z);
                  } else if (u == 47) {
                     this.c.set(side * u, y, z, Blocks.TERRACOTTA);
                  } else if (u >= 34 || edge && !this.c.empty(side * u, y, z)) {
                     this.c.set(side * u, y, z, u <= 34 ? Blocks.WAXED_CUT_COPPER : Blocks.WAXED_EXPOSED_CUT_COPPER);
                  }
               }
            }
         }
      }
   }

   private void well() {
      for (int x = -10; x <= 10; x++) {
         for (int dz = -10; dz <= 10; dz++) {
            double r = Math.hypot(x, dz);
            if (r < 7.6) {
               this.c.set(x, -11, GZ + dz, Blocks.BLACK_CONCRETE);
            } else if (r < 9) {
               for (int y = -11; y <= 1; y++) {
                  this.c.set(x, y, GZ + dz, y > -1 ? Blocks.TUFF_BRICKS : earth(x, y, GZ + dz));
               }
               // an unseen rail: the drawn one would let a creature through
               if (r < 8.6) {
                  this.c.set(x, 3, GZ + dz, Sculpt.WALL);
                  this.c.set(x, 4, GZ + dz, Sculpt.WALL);
               }
            }
         }
      }
      // the broken stair and the heap of roots on it
      for (int x = -13; x <= 13; x++) {
         for (int z = 23; z <= 25; z++) {
            double high = 0.5 * (26 - z) + (hash(x / 3, z, 5) < 0.4 ? 0.5 : 0);
            if (hash(x, z, 6) < 0.72) {
               for (int y = 0; y < (int)high; y++) {
                  this.c.set(x, y, z, hash(x, y, z) < 0.4 ? Blocks.TUFF_BRICKS : Blocks.POLISHED_TUFF);
               }
               if (high > (int)high) {
                  this.c.set(x, (int)high, z, Blocks.POLISHED_TUFF_SLAB);
               }
            }
         }
         for (int z = 22; z <= 23; z++) {
            for (int y = z == 22 ? 3 : 0; y <= 6; y++) {
               if (this.c.empty(x, y, z)) {
                  this.c.set(x, y, z, Sculpt.WALL);
               }
            }
         }
      }
   }

   private static boolean isGlass(BlockState state) {
      Block b = state.getBlock();
      return b == Blocks.GLASS || b == Blocks.LIME_STAINED_GLASS || b == Blocks.GREEN_STAINED_GLASS;
   }

   private void earthBehind() {
      List<int[]> behind = new ArrayList<>();
      int[][] six = {{1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}, {0, 0, 1}, {0, 0, -1}};
      for (int x = -69; x <= 69; x++) {
         for (int z = -69; z <= 69; z++) {
            for (int y = -2; y <= 49; y++) {
               BlockState state = this.c.exact(x, y, z);
               if (state == null || !isGlass(state)) {
                  continue;
               }
               for (int[] n : six) {
                  if (this.c.empty(x + n[0], y + n[1], z + n[2]) && !inside(x + n[0], y + n[1], z + n[2])) {
                     behind.add(new int[] {x + n[0], y + n[1], z + n[2]});
                  }
               }
            }
         }
      }
      for (int[] p : behind) {
         this.c.set(p[0], p[1], p[2], earth(p[0], p[1], p[2]));
      }
   }

   /** What grows of real leaves: climbers on the walls, moss in the corners, ferns in the shade. None of it can grow on. */
   private void green() {
      for (int x = -69; x <= 69; x++) {
         for (int z = -69; z <= 69; z++) {
            int h = house(x, z);
            if (h == NONE || h == DOOR || h == PORCH) {
               continue;
            }
            boolean wall = false, way = false;
            for (int[] n : new int[][] {{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
               wall |= house(x + n[0], z + n[1]) == NONE;
            }
            for (int dx = -2; dx <= 2; dx++) {
               for (int dz = -2; dz <= 2; dz++) {
                  way |= house(x + dx, z + dz) == DOOR;
               }
            }
            double g = ground(x, z);
            int foot = (int)Math.ceil(g);
            if (wall && !way && g == foot) {
               // a climber: high where the noise is, thinning upward, with flowers in the sun
               double reach = (h == GREAT ? 24 : h == TRELLIS ? 12 : h == SHADE ? 9 : h == SEED ? 7 : 5) * (Sculpt.blob(x + z, x - z, 31) * 1.7 - 0.45);
               for (int y = foot; y < foot + reach && y < roof(x, z) - 1; y++) {
                  if (!this.nearHorizon(x, y, z) && hash(x, y, z + 9) < 0.94 - 0.45 * (y - foot) / reach) {
                     double p = hash(x, y, z + 17);
                     if (this.c.empty(x, y, z)) {
                        this.c.set(x, y, z, leaves(p < (h == SHADE ? 0 : 0.22) ? Blocks.FLOWERING_AZALEA_LEAVES : p < 0.75 ? Blocks.AZALEA_LEAVES : Blocks.JUNGLE_LEAVES));
                     }
                  }
               }
               if (reach <= 0 && hash(x, 4, z) < 0.55) {
                  this.c.put(x, foot, z, Blocks.MOSS_CARPET);
               }
            } else if (h == SHADE && this.c.empty(x, 0, z) && !way && !(x >= -48 && x <= -37)) {
               BlockState under = this.c.exact(x, -1, z);
               double p = hash(x, 12, z);
               if (under != null && under.is(Blocks.MOSS_BLOCK) && p < 0.42) {
                  if (p < 0.12) {
                     this.c.set(x, 0, z, Blocks.LARGE_FERN);
                     this.c.set(x, 1, z, Blocks.LARGE_FERN.defaultBlockState().setValue(DoublePlantBlock.HALF, DoubleBlockHalf.UPPER));
                  } else {
                     this.c.set(x, 0, z, p < 0.34 ? Blocks.FERN : Blocks.MOSS_CARPET);
                  }
               }
            }
         }
      }
      // tufts that hang from the ribs of the dome, well clear of the sun's rail
      for (int i = 0; i < 40; i++) {
         double a = Math.PI * 2 * hash(i, 1, 50), r = 16 + 14 * hash(i, 2, 50);
         int x = (int)Math.round(Math.cos(a) * r), z = GZ + (int)Math.round(Math.sin(a) * r);
         if (Math.abs(z - GZ) < 10 || !great(x, z)) {
            continue;
         }
         int top = roof(x, z) - 1;
         for (int k = 0; k < 2 + 4 * hash(i, 3, 50); k++) {
            this.c.set(x, top - k, z, leaves(hash(i, k, 51) < 0.3 ? Blocks.FLOWERING_AZALEA_LEAVES : Blocks.AZALEA_LEAVES));
         }
      }
      // the basin
      for (int x = -58; x <= -51; x++) {
         for (int z = -16; z <= -9; z++) {
            boolean edge = x == -58 || x == -51 || z == -16 || z == -9;
            this.c.set(x, -2, z, Blocks.MOSSY_STONE_BRICKS);
            this.c.set(x, -1, z, edge ? Blocks.POLISHED_TUFF : Blocks.WATER);
            this.c.air(x, 0, z);
            this.c.air(x, 1, z);
            if (!edge && hash(x, 3, z) < 0.3) {
               this.c.set(x, 0, z, Blocks.LILY_PAD);
            }
         }
      }
   }

   private boolean nearHorizon(int x, int y, int z) {
      return Math.abs(x) > 30 && y > 9 && y < 28 && z > -23 && z < -1;
   }

   private void trellis(int x0, int z0, int x1, int z1) {
      for (int x = Math.min(x0, x1); x <= Math.max(x0, x1); x++) {
         for (int z = Math.min(z0, z1); z <= Math.max(z0, z1); z++) {
            for (int y = 3; y < 8; y++) {
               this.c.put(x, y, z, Blocks.BARRIER);
            }
         }
      }
   }

   /** The trellises: x0, z0, x1, z1. */
   static final int[][] TRELLISES = {{47, -27, 47, -17}, {47, -6, 47, 7}, {47, 16, 47, 21}, {37, 3, 46, 3}, {59, -27, 59, -4}, {59, 5, 59, 21}};

   private void fittings() {
      for (int[] t : TRELLISES) {
         this.trellis(t[0], t[1], t[2], t[3]);
      }
      // under what is drawn and must not be walked through: the still, benches, the violet main
      for (int x = -3; x <= 3; x++) {
         for (int z = -68; z <= -66; z++) {
            this.c.fill(x, 6, z, x, 8, z, Blocks.BARRIER);
         }
      }
      for (int side = -1; side <= 1; side += 2) {
         this.c.fill(side * 12, 0, 54, side * 13, 0, 60, Blocks.BARRIER);
      }
      this.c.fill(66, 3, -11, 67, 3, -7, Blocks.BARRIER);
      this.c.fill(-66, 0, -32, -64, 3, -30, Blocks.BARRIER);
      // racks over the harvest
      for (int z : new int[] {-52, -65}) {
         for (int x = -47; x <= 47; x++) {
            this.c.set(x, 18, z, Blocks.STRIPPED_DARK_OAK_LOG.defaultBlockState().setValue(net.minecraft.world.level.block.RotatedPillarBlock.AXIS, net.minecraft.core.Direction.Axis.X));
            if (Math.floorMod(x, 12) == 0) {
               for (int y = 19; y < roof(x, z); y++) {
                  this.c.set(x, y, z, Blocks.CHAIN);
               }
            }
         }
      }
      for (int side = -1; side <= 1; side += 2) {
         for (int z : new int[] {54, 65}) {
            this.c.set(side * 12, 6, z, Blocks.CHAIN);
            this.c.set(side * 12, 7, z, Blocks.CHAIN);
            this.c.set(side * 12, 5, z, Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
         }
      }
      for (int[] p : new int[][] {{-62, 8}, {-52, -2}, {-62, -20}, {-47, -27}, {-47, 17}}) {
         int y = roof(p[0], p[1]) - 1;
         for (; y > 7; y--) {
            this.c.set(p[0], y, p[1], Blocks.CHAIN);
         }
         this.c.set(p[0], 7, p[1], Blocks.SOUL_LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
      }
   }

   /** Where the small copper lamps stand on their posts, at the ends of rows: drawn, with a light in each. */
   static final int[][] POSTS = {{-11, 0, 41}, {11, 0, 41}, {-31, 0, 41}, {31, 0, 41}, {-41, 0, 31}, {41, 0, 31}, {-18, 0, 31}, {18, 0, 31}, {5, 3, -31}, {-5, 3, -31}, {5, 3, 7}, {-5, 3, 7},
      {26, 3, -7}, {26, 3, -17}, {-26, 3, -7}, {-26, 3, -17}, {40, 3, 8}, {52, 3, 19}, {55, 3, -12}, {63, 3, 12}, {63, 3, -20}, {52, 3, -31}, {8, 6, -49}, {-8, 6, -49}, {8, 6, -67}, {-8, 6, -67}, {38, 6, -58}, {-38, 6, -58}};

   private void lights() {
      for (int[] p : POSTS) {
         this.c.set(p[0], p[1] + 2, p[2], light(12));
      }
      for (int x = -36; x <= 36; x += 12) {
         for (int z = 27; z <= 45; z += 9) {
            if (this.c.empty(x, 6, z)) {
               this.c.set(x, 6, z, light(10));
            }
         }
      }
      for (int x = 42; x <= 66; x += 8) {
         for (int z = -31; z <= 17; z += 8) {
            if (this.c.empty(x, 9, z)) {
               this.c.set(x, 9, z, light(12));
            }
         }
      }
      for (int x = -44; x <= 44; x += 11) {
         for (int z : new int[] {-64, -52}) {
            if (this.c.empty(x, 12, z)) {
               this.c.set(x, 12, z, light(12));
            }
         }
      }
      for (int x = -64; x <= -40; x += 8) {
         for (int z = -30; z <= 18; z += 8) {
            if (this.c.empty(x, 4, z)) {
               this.c.set(x, 4, z, light(8));
            }
         }
      }
      this.c.set(0, 8, -64, light(13));
      this.c.set(0, 5, 62, light(12));
      for (int side = -1; side <= 1; side += 2) {
         this.c.set(side * 43, 7, -41, light(11));
         this.c.set(side * 39, 6, -11, light(10));
      }
      this.c.set(0, -7, GZ, light(6));
      for (BlockPos p : DAY) {
         if (this.c.empty(p.getX(), p.getY(), p.getZ())) {
            this.c.set(p.getX(), p.getY(), p.getZ(), light(15));
         }
      }
      for (BlockPos p : lamp(-25, 36, 0)) {
         this.c.set(p.getX(), p.getY(), p.getZ(), light(15));
      }
      for (BlockPos p : lamp(25, 36, 0)) {
         this.c.set(p.getX(), p.getY(), p.getZ(), light(15));
      }
   }

   /** The light a hanging lamp makes over the ground at this height. */
   static List<BlockPos> lamp(int x, int z, int ground) {
      return List.of(new BlockPos(x, ground + 4, z), new BlockPos(x - 4, ground + 3, z), new BlockPos(x + 4, ground + 3, z));
   }
}
