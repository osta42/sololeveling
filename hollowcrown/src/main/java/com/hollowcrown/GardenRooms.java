package com.hollowcrown;

import static com.hollowcrown.GroundsKit.*;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

/**
 * The royal conservatory: what grows and stands inside the glass house. One old tree has broken the fountain it was
 * planted in and filled the dome; round it four beds (healing herbs, a wet bed, a shade bed, the gardeners' bench).
 * Quiet on purpose. The glass itself is {@link GlassHouse}.
 */
final class GardenRooms {
   private static final BlockState KERB = of(Blocks.POLISHED_TUFF), OAK = Citadel.DARK_PLANKS, WOOD = of(Blocks.OAK_WOOD), CHAIN = Citadel.CHAIN;
   private static final Block[] HEALING = {Blocks.ALLIUM, Blocks.CORNFLOWER, Blocks.LILY_OF_THE_VALLEY, Blocks.AZURE_BLUET, Blocks.OXEYE_DAISY};
   private static final Block[] SHADE = {Blocks.FERN, Blocks.FERN, Blocks.BROWN_MUSHROOM, Blocks.RED_MUSHROOM, Blocks.FERN, Blocks.MOSS_CARPET};

   private GardenRooms() {
   }

   private static boolean path(int dx, int dz, double rho) {
      // the ring walk, a walk round the basin, the way in from the south door and the one from the apothecary
      return rho > 9.4 || rho > 3.5 && rho < 5 || Math.abs(dx) <= 1 && dz > 0 || dx < 0 && (dz == -4 || dz == -5) || Math.abs(dz) <= 1 && dx > 0;
   }

   static BlockState gardenFloor(int dx, int dz, double rho) {
      if (rho < 3.5) {
         return rho < 1.3 ? of(Blocks.ROOTED_DIRT) : rho < 2.7 ? KERB : of(Blocks.TUFF_BRICKS);
      }
      if (path(dx, dz, rho)) {
         int p = hash(dx, 21, dz);
         return p < 12 ? Citadel.MOSS : p < 55 ? of(Blocks.TUFF_BRICKS) : p < 80 ? of(Blocks.STONE_BRICKS) : of(Blocks.MOSSY_STONE_BRICKS);
      }
      return dx > 0 && dz < 0 ? of(Blocks.PODZOL) : hash(dx, 22, dz) < 35 ? Citadel.MOSS : Citadel.GRASS;
   }

   /** Kept for the shell as it was: the block standing on the garden's floor. */
   static BlockState gardenPlant(int x, int z, int dx, int dz, double rho) {
      return inside(dx, dz, rho, 1, 12);
   }

   /** The block `h` above the garden's floor; `top` is where the dome's glass lies over this column. */
   static BlockState inside(int dx, int dz, double rho, int h, int top) {
      return join((px, pz, hh) -> Citadel.rho(px, pz) > 11 ? SOLID : at(px, pz, Citadel.rho(px, pz), hh, top), dx, dz, h);
   }

   private static BlockState at(int dx, int dz, double rho, int h, int top) {
      if (rho < 0.8 && h >= top - 4 || h <= 3 && dz >= 9 && Math.abs(dx) <= 1) {
         return null; // the shell's hanging lamp, and the way in
      }
      BlockState tree = tree(dx, dz, h, top);
      if (tree != null) {
         return tree;
      }
      int pick = hash(dx, 23, dz);
      // vines down the frame and climbers at its foot
      if (rho > 10 && h >= 2 && h <= 11) {
         int lat = CitadelKeep.lateral(dx, dz);
         boolean post = lat == 4 || lat == 5 || lat == 6 || lat == 0;
         boolean straight = Math.max(Math.abs(dx), Math.abs(dz)) == 11;
         if (post && straight && !(dz == 11 && Math.abs(dx) <= 2) && h <= 4 + pick % 8) {
            return vine(Math.abs(dx) == 11 ? (dx > 0 ? E : W) : dz > 0 ? S : N);
         }
      }
      // baskets hung from the ribs
      if ((Math.abs(dx) == 7 && Math.abs(dz) == 3 || Math.abs(dx) == 3 && Math.abs(dz) == 7) && dx * dz > 0 && h >= 7) {
         return h == 7 ? Citadel.MOSS : h == 8 && top > 9 ? leaves(pick < 50 ? Blocks.FLOWERING_AZALEA_LEAVES : Blocks.AZALEA_LEAVES) : h < top ? CHAIN : null;
      }
      if ((dx == 8 && dz == 1 || dx == -7 && dz == 5) && h >= 6) {
         return h == 6 ? Citadel.HANGING : h < top ? CHAIN : null;
      }
      // the basin: a ring of kerb split by the roots, a little water left in it
      if (rho < 3.5) {
         boolean split = dx < 0 && dz > 0;
         if (rho >= 2.7) {
            return h == 1 && !(split && pick < 60) ? KERB : h == 2 && Math.abs(dx) == 3 && Math.abs(dz) == 0 ? of(Blocks.MOSS_CARPET) : null;
         }
         return h == 1 ? (split ? of(Blocks.MOSS_CARPET) : Citadel.WATER) : h == 2 && !split && pick < 35 && rho > 1.5 ? of(Blocks.LILY_PAD) : null;
      }
      if (path(dx, dz, rho)) {
         if (rho > 9.4) {
            // benches under the glass
            return h == 1 && dz == -10 && Math.abs(dx) >= 1 && Math.abs(dx) <= 2 ? stair(Blocks.DARK_OAK_STAIRS, N) : h == 1 && dx == 10 && Math.abs(dz) >= 2 && Math.abs(dz) <= 3 ? stair(Blocks.DARK_OAK_STAIRS, E) : null;
         }
         return h == 1 && pick < 5 && rho > 5 ? of(Blocks.SHORT_GRASS) : null;
      }
      boolean edge = path(dx + 1, dz, Citadel.rho(dx + 1, dz)) || path(dx - 1, dz, Citadel.rho(dx - 1, dz)) || path(dx, dz + 1, Citadel.rho(dx, dz + 1)) || path(dx, dz - 1, Citadel.rho(dx, dz - 1));
      if (dx > 0 && dz > 0) {
         // south-east, the wet bed: bamboo and great leaves
         if (edge) {
            return h == 1 ? slab(Blocks.MOSSY_STONE_BRICK_SLAB) : null;
         }
         int tall = pick < 32 ? 4 + pick % 5 : 0;
         if (tall > 0) {
            return h > tall ? null : of(Blocks.BAMBOO).setValue(BlockStateProperties.BAMBOO_LEAVES, h == tall ? net.minecraft.world.level.block.state.properties.BambooLeaves.LARGE
                  : h == tall - 1 ? net.minecraft.world.level.block.state.properties.BambooLeaves.SMALL : net.minecraft.world.level.block.state.properties.BambooLeaves.NONE).setValue(BlockStateProperties.AGE_1, 1);
         }
         return pick < 55 ? (h == 1 ? of(Blocks.BIG_DRIPLEAF_STEM) : h == 2 ? of(Blocks.BIG_DRIPLEAF) : null) : h == 1 ? of(pick < 80 ? Blocks.FERN : Blocks.BLUE_ORCHID) : null;
      }
      if (dx > 0) {
         // north-east, the shade bed: ferns and mushrooms on dead wood
         if (edge) {
            return h == 1 && pick < 80 ? slab(Blocks.MOSSY_COBBLESTONE_SLAB) : null;
         }
         if (dz == -5 && dx >= 4 && dx <= 7) {
            return h == 1 ? log(Blocks.DARK_OAK_LOG, Direction.Axis.X) : h == 2 ? (dx % 2 == 0 ? of(Blocks.MOSS_CARPET) : of(Blocks.BROWN_MUSHROOM)) : null;
         }
         if (pick < 18) {
            return h <= 2 ? of(Blocks.LARGE_FERN).setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, h == 1 ? DoubleBlockHalf.LOWER : DoubleBlockHalf.UPPER) : null;
         }
         return h == 1 ? of(SHADE[pick % SHADE.length]) : null;
      }
      if (dz < 0) {
         // north-west, the healing herbs: still in their rows, gone a little wild
         if (edge) {
            return h == 1 && pick < 88 ? slab(Blocks.POLISHED_TUFF_SLAB) : null;
         }
         return h == 1 ? (Math.floorMod(dx, 2) == 0 ? of(HEALING[Math.floorMod(dx / 2, HEALING.length)]) : pick < 30 ? of(Blocks.SHORT_GRASS) : null) : null;
      }
      // south-west, the gardeners' bench: pots, tools, a chest of cuttings
      if (dz == 3 && dx <= -4 && dx >= -7) {
         return h == 1 ? OAK : h == 2 ? of(new Block[] {Blocks.POTTED_BLUE_ORCHID, Blocks.POTTED_FERN, Blocks.POTTED_WITHER_ROSE, Blocks.POTTED_AZALEA}[-dx - 4]) : null;
      }
      if (dx == -5 && dz == 6) {
         return h == 1 ? chest(N) : null;
      }
      if (dx == -4 && dz == 6 || dx == -6 && dz == 5) {
         return h == 1 ? (dx == -4 ? of(Blocks.COMPOSTER).setValue(BlockStateProperties.LEVEL_COMPOSTER, 5) : barrel(Direction.UP)) : null;
      }
      if (dx == -3 && dz == 7) {
         return h == 1 ? of(Blocks.HAY_BLOCK) : h == 2 ? of(Blocks.LIGHTNING_ROD) : null;
      }
      return h == 1 && pick < 45 ? of(pick < 20 ? Blocks.FERN : Blocks.SHORT_GRASS) : null;
   }

   /** The tree: a leaning double trunk, four limbs, a crown pressed flat against the glass, creepers hanging from it. */
   private static BlockState tree(int dx, int dz, int h, int top) {
      double lean = h * 0.12, r = Math.hypot(dx - lean, dz + lean * 0.6);
      if (h <= 11 && r < (h <= 2 ? 1.5 : h <= 7 ? 1.05 : 0.75)) {
         return WOOD;
      }
      if (h >= 8 && h <= 11) {
         // limbs out to the four sides, rising
         int out = h - 7;
         if (Math.abs(dx - 1) + Math.abs(dz) == out + 1 && (dx == 1 || dz == 0 || dz == -1)) {
            return WOOD;
         }
      }
      double[][] crowns = {{1, 13.5, -1, 5.2, 2.8}, {-4, 12, 2, 3.6, 2.2}, {5, 11.5, 3, 3.2, 2.1}, {2, 11.5, -6, 3.2, 2}};
      for (double[] c : crowns) {
         double d = Math.sqrt(((dx - c[0]) * (dx - c[0]) + (dz - c[2]) * (dz - c[2])) / (c[3] * c[3]) + (h - c[1]) * (h - c[1]) / (c[4] * c[4]));
         if (d < 1 && h < top && Palace.hash(dx, h + 60, dz) % 100 < 88 - (d > 0.75 ? 30 : 0)) {
            return Palace.hash(dx, h + 90, dz) % 100 < 9 ? leaves(Blocks.FLOWERING_AZALEA_LEAVES) : leaves(Blocks.OAK_LEAVES);
         }
      }
      // creepers: whole strands, each hung from a leaf over it
      int strand = hash(dx, 71, dz);
      if (h >= 5 && h <= 14 && strand < 9 && Math.hypot(dx, dz) > 2.5 && Citadel.rho(dx, dz) < 9.4) {
         int foot = 5 + strand % 4;
         boolean held = false;
         for (int y = h + 1; y <= 16 && !held; y++) {
            BlockState over = crownAt(dx, dz, y, top, crowns);
            held = over != null;
         }
         return h >= foot && held ? of(Blocks.CAVE_VINES_PLANT).setValue(BlockStateProperties.BERRIES, strand % 3 == 0 && h % 3 == 0) : null;
      }
      return null;
   }

   private static BlockState crownAt(int dx, int dz, int h, int top, double[][] crowns) {
      for (double[] c : crowns) {
         double d = Math.sqrt(((dx - c[0]) * (dx - c[0]) + (dz - c[2]) * (dz - c[2])) / (c[3] * c[3]) + (h - c[1]) * (h - c[1]) / (c[4] * c[4]));
         if (d < 1 && h < top && Palace.hash(dx, h + 60, dz) % 100 < 88 - (d > 0.75 ? 30 : 0)) {
            return SOLID;
         }
      }
      return null;
   }
}
