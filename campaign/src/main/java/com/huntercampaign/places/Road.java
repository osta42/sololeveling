package com.huntercampaign.places;

import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/**
 * The hedge road on which the story begins, over the hill with the view and down to Threescore's south gate; and the road from the
 * town's north end through the wood to the Toll Pit. Coordinates and ground are the town's ({@link TownKit}).
 */
public final class Road {
   /** From far out, between hedges, over the hill, to the town. */
   static final double[] HEDGE = {170, 151, 152, 149, 130, 142, 112, 139, 94, 134, 76, 126, 62, 114, 51, 102, 45, 88, 36, 78, 32, 72};
   /** From the town's north end to where the Pit's own road begins. */
   static final double[] PIT = {-31, -80, -40, -104, -56, -130, -61, -160, -74, -188, -77, -208, -92, -225, -88, -240, -82, -251};
   private static final double HALF = 2.2;
   private static final int WRECK_X = 118, WRECK_Z = 141;

   private Road() {
   }

   static void init() {
      Places.ALL.put("road", Road::build);
   }

   static void build(ServerLevel level) {
      draw(level, TownGround.of(level).gone).place("road", null);
   }

   /** The cart that still stands, at the road's far end: there for the ride, gone afterwards. */
   public static void cart(ServerLevel level, boolean there) {
      turn(level, "cart", there);
   }

   /** The cart on its side in the ditch, with what fell off it. Gone when Tess has fetched it home. */
   public static void wreck(ServerLevel level, boolean there) {
      turn(level, "wreck", there);
   }

   private static void turn(ServerLevel level, String what, boolean there) {
      TownGround land = TownGround.of(level);
      if (land.gone.contains(what) == !there || !land.cleared.contains("road")) {
         return;
      }
      TownKit before = draw(level, land.gone);
      if (there) {
         land.gone.remove(what);
      } else {
         land.gone.add(what);
      }
      land.setDirty();
      draw(level, land.gone).change(before, null);
   }

   static double far(double x, double z) {
      return Math.min(TownKit.far(x, z, HEDGE), TownKit.far(x, z, PIT));
   }

   /** Ours and not the town's. */
   static boolean mine(int x, int z) {
      return !Town.mine(x, z) && (z > 60 && TownKit.lift(x, z) > 0.2 || far(x, z) < 9);
   }

   static TownKit draw(ServerLevel level, java.util.Set<String> gone) {
      TownKit k = new TownKit(level, Town.middle(level));
      k.bounds = (x, z) -> !Town.mine(x, z);
      Road road = new Road();
      for (int x = -110; x <= 182; x++) {
         for (int z = -256; z <= 180; z++) {
            if (mine(x, z)) {
               Town.ground(k, x, z);
            }
         }
      }
      road.hedges(k);
      road.pave(k);
      road.hill(k);
      road.bend(k);
      if (!gone.contains("cart")) {
         road.cart(k);
      }
      road.spots(k);
      if (!gone.contains("wreck")) {
         road.wreck(k);
      }
      for (int x = -110; x <= 182; x++) {
         for (int z = -256; z <= 180; z++) {
            if (mine(x, z)) {
               TownGreen.grass(k, x, z);
            }
         }
      }
      return k;
   }

   private void pave(TownKit k) {
      for (int x = -110; x <= 182; x++) {
         for (int z = -256; z <= 180; z++) {
            double a = TownKit.far(x, z, HEDGE), b = TownKit.far(x, z, PIT), in = HALF + 0.7 * (TownKit.noise(x, 5, z, 5) - 0.5) - Math.min(a, b);
            if (in > 0 && mine(x, z) && k.water(x, z) == null) {
               // two ruts and grass between them
               double mid = Math.min(a, b);
               if (mid < 0.6 && TownKit.chance(x, 40, z) < 0.45) {
                  k.keep(x, z);
                  continue;
               }
               Town.pave(k, x, z, a < b ? 2 : 1, in);
            }
         }
      }
   }

   /** Banks and hedges on both sides of the first stretch, a ditch along the south-west one. */
   private void hedges(TownKit k) {
      for (int x = 72; x <= 182; x++) {
         for (int z = 104; z <= 180; z++) {
            if (!mine(x, z)) {
               continue;
            }
            double d = TownKit.far(x, z, HEDGE);
            // which side: the sign of the cross product with the road's general way there
            boolean south = z > line(x);
            double along = TownKit.ramp(88, 104, x);
            int g = k.g(x, z);
            if (south && d > 2.5 && d < 5.7 && along > 0.5) {
               // the ditch: two deep in the middle, wet
               int deep = d > 3.6 && d < 4.8 ? 2 : 1;
               for (int y = g - deep + 1; y <= g; y++) {
                  k.set(x, y, z, TownKit.AIR);
               }
               k.set(x, g - deep, z, deep == 2 ? (TownKit.chance(x, 41, z) < 0.5 ? Blocks.MUD : Blocks.COARSE_DIRT) : TownKit.chance(x, 42, z) < 0.3 ? Blocks.ROOTED_DIRT : Blocks.GRASS_BLOCK);
               k.set(x, g - deep - 1, z, Blocks.DIRT);
               if (deep == 2 && TownKit.noise(x, 43, z, 5) > 0.55) {
                  k.set(x, g - 2, z, Blocks.WATER);
               }
               k.keep(x, z);
               continue;
            }
            double from = south ? 6.0 : 3.4;
            double thick = 1.6 + 0.9 * TownKit.noise(x, 44, z, 6);
            if (d >= from && d < from + thick && TownKit.noise(x, 45, z, 8) * along > 0.2) {
               k.keep(x, z);
               boolean wall = d < from + 0.9 && TownKit.noise(x, 46, z, 9) > 0.52;
               int high = 2 + (int) Math.round(1.6 * TownKit.noise(x, 47, z, 4) * along);
               for (int h = 1; h <= high; h++) {
                  double c = TownKit.chance(x, 48 + h, z);
                  if (h == 1 && wall) {
                     k.set(x, g + h, z, TownHouse.MOSSY);
                  } else if (c < 0.94) {
                     k.set(x, g + h, z, TownGreen.leaves(c < 0.5 ? Blocks.SPRUCE_LEAVES : c < 0.74 ? Blocks.OAK_LEAVES : c < 0.88 ? Blocks.AZALEA_LEAVES : Blocks.DARK_OAK_LEAVES));
                  }
               }
            }
         }
      }
      // here and there a tree stands in the hedge
      for (int[] at : new int[][]{{99, 128}, {121, 132}, {141, 137}, {159, 142}, {106, 143}, {129, 149}, {148, 158}}) {
         if (mine(at[0], at[1])) {
            TownGreen.tree(k, at[0], at[1], 1, 0.7 + 0.3 * TownKit.chance(at[0], 49, at[1]));
         }
      }
   }

   /** The road's z at this x, on the hedged stretch. */
   private static double line(double x) {
      for (int i = 0; i + 3 < HEDGE.length; i += 2) {
         if (x <= HEDGE[i] && x >= HEDGE[i + 2]) {
            return HEDGE[i + 1] + (HEDGE[i + 3] - HEDGE[i + 1]) * (x - HEDGE[i]) / (HEDGE[i + 2] - HEDGE[i]);
         }
      }
      return x > HEDGE[0] ? HEDGE[1] : 104;
   }

   /** The top: a milestone, a log to sit on, one old thorn that the wind has bent. */
   private void hill(TownKit k) {
      int x = 40, z = 90, g = k.g(x + 2, z + 4);
      k.foot(x + 2, z + 4, g, TownHouse.RUBBLE);
      k.set(x + 2, g + 1, z + 4, Blocks.STONE_BRICKS);
      k.set(x + 2, g + 2, z + 4, Blocks.MOSSY_COBBLESTONE_WALL);
      k.keep(x + 2, z + 4);
      for (int a = 0; a < 3; a++) {
         int lx = x - 4 + a, lz = z + 2, lg = k.g(lx, lz);
         k.keep(lx, lz);
         k.set(lx, lg + 1, lz, TownKit.log(Blocks.STRIPPED_OAK_LOG, Direction.Axis.X));
      }
      TownGreen.tree(k, 62, 100, 1, 0.55);
   }

   /** The last bend before the Pit: one man's post with a brazier, a stool and a pot of soup he has not got. */
   private void bend(TownKit k) {
      int x = -95, z = -222, g = k.g(x, z);
      for (int a = -1; a <= 1; a++) {
         for (int b = -1; b <= 1; b++) {
            k.keep(x + a, z + b);
            k.set(x + a, k.g(x + a, z + b), z + b, TownKit.mix(Blocks.COARSE_DIRT, Blocks.GRAVEL, Blocks.PACKED_MUD));
         }
      }
      k.set(x, g + 1, z, Blocks.CAMPFIRE);
      k.set(x - 2, k.g(x - 2, z) + 1, z, TownKit.stair(Blocks.SPRUCE_STAIRS, Direction.WEST));
      k.set(x - 1, k.g(x - 1, z - 2) + 1, z - 2, Blocks.BARREL);
      // a bar across half the road, a lamp on a pole
      int bz = -228;
      for (int a = -94; a <= -91; a++) {
         int h = k.g(a, bz);
         if (a == -94) {
            k.set(a, h + 1, bz, Blocks.COBBLESTONE_WALL);
            k.set(a, h + 2, bz, Blocks.SPRUCE_FENCE);
         }
      }
      int lx = -88, lz = -222, lg = k.g(lx, lz);
      k.keep(lx, lz);
      for (int y = lg + 1; y <= lg + 3; y++) {
         k.set(lx, y, lz, Blocks.SPRUCE_FENCE);
      }
      k.set(lx, lg + 4, lz, Blocks.LANTERN);
      // rocks from the rise, so that one does not see him before the bend
      for (int[] r : new int[][]{{-84, -218, 3}, {-82, -221, 2}, {-97, -230, 2}, {-87, -214, 2}}) {
         for (int a = -r[2]; a <= r[2]; a++) {
            for (int b = -r[2]; b <= r[2]; b++) {
               for (int c = -1; c <= r[2]; c++) {
                  if (Math.sqrt(a * a + b * b + c * c * 1.3) < r[2] - 0.2 + 0.7 * TownKit.noise(r[0] + a, c, r[1] + b, 2) && far(r[0] + a, r[1] + b) > 2.8) {
                     k.set(r[0] + a, k.g(r[0], r[1]) + c, r[1] + b, TownKit.mix(Blocks.TUFF, Blocks.STONE, Blocks.ANDESITE, Blocks.MOSSY_COBBLESTONE));
                     k.keep(r[0] + a, r[1] + b);
                  }
               }
            }
         }
      }
   }

   // ---------------------------------------------------------------- the carts

   private static void wheel(TownKit k, int x, int y, int z) {
      // in the plane of x and y
      k.set(x, y, z, TownKit.log(Blocks.STRIPPED_DARK_OAK_LOG, Direction.Axis.Z));
      k.set(x - 1, y, z, Blocks.SPRUCE_FENCE);
      k.set(x + 1, y, z, Blocks.SPRUCE_FENCE);
      k.set(x - 1, y + 1, z, TownKit.stair(Blocks.DARK_OAK_STAIRS, Direction.EAST));
      k.set(x + 1, y + 1, z, TownKit.stair(Blocks.DARK_OAK_STAIRS, Direction.WEST));
      k.set(x, y + 1, z, TownKit.slab(Blocks.DARK_OAK_SLAB, false));
      k.set(x - 1, y - 1, z, TownKit.under(Blocks.DARK_OAK_STAIRS, Direction.EAST));
      k.set(x + 1, y - 1, z, TownKit.under(Blocks.DARK_OAK_STAIRS, Direction.WEST));
      k.set(x, y - 1, z, TownKit.slab(Blocks.DARK_OAK_SLAB, true));
   }

   /** Heading west, the bench in front, a lantern on a pole, canvas over the load. */
   private void cart(TownKit k) {
      int x = 158, z = 149, g = -999;
      for (int a = -5; a <= 3; a++) {
         g = Math.max(g, k.g(x + a, z));
      }
      for (int a = -2; a <= 3; a++) {
         for (int b = -1; b <= 1; b++) {
            for (int y = g + 1; y <= g + 5; y++) {
               k.set(x + a, y, z + b, TownKit.AIR);
            }
            k.set(x + a, g + 2, z + b, a == -2 ? TownKit.slab(Blocks.SPRUCE_SLAB, false) : Blocks.SPRUCE_PLANKS.defaultBlockState());
            if (a >= 0) {
               boolean side = b != 0;
               k.set(x + a, g + 3, z + b, side ? TownKit.flap(Blocks.SPRUCE_TRAPDOOR, b < 0 ? Direction.SOUTH : Direction.NORTH) : a == 0 ? TownKit.AIR : a == 2 ? Blocks.BARREL.defaultBlockState() : Blocks.WHITE_WOOL.defaultBlockState());
               k.set(x + a, g + 5, z + b, side ? TownKit.AIR : Blocks.WHITE_WOOL.defaultBlockState());
               if (side) {
                  k.set(x + a, g + 4, z + b, Blocks.WHITE_WOOL);
               }
            }
         }
      }
      // the bench, and the board one puts one's feet on
      for (int b = -1; b <= 1; b++) {
         k.set(x - 1, g + 3, z + b, TownKit.slab(Blocks.SPRUCE_SLAB, false));
      }
      for (int b = -2; b <= 2; b += 4) {
         for (int a = 0; a <= 3; a += 3) {
            k.set(x + a, g + 1, z + b, TownKit.log(Blocks.STRIPPED_DARK_OAK_LOG, Direction.Axis.Z));
            k.set(x + a, g + 2, z + b, TownKit.slab(Blocks.DARK_OAK_SLAB, false));
         }
      }
      for (int b = -1; b <= 1; b += 2) {
         for (int a = -5; a <= -3; a++) {
            k.set(x + a, g + 2, z + b, TownKit.lid(Blocks.SPRUCE_TRAPDOOR, Direction.WEST, false));
         }
      }
      k.set(x - 2, g + 3, z - 1, Blocks.SPRUCE_FENCE);
      k.set(x - 2, g + 4, z - 1, Blocks.SPRUCE_FENCE);
      k.set(x - 2, g + 5, z - 1, Blocks.SPRUCE_FENCE);
      k.set(x - 3, g + 5, z - 1, Blocks.SPRUCE_FENCE);
      k.set(x - 3, g + 4, z - 1, Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
      k.spot("road.cart", x - 0.5, g + 3.5, z + 0.5, 90);
   }

   /** On its side, half in the ditch; a wheel has rolled off, the flour has burst, and what Tess carried for the town lies about. */
   private void wreck(TownKit k) {
      int x = WRECK_X, z = WRECK_Z, g = k.g(x, z - 3);
      // the floor of the cart stands upright now, facing the road
      for (int a = -3; a <= 2; a++) {
         for (int h = 1; h <= 3; h++) {
            k.set(x + a, g + h - 1, z, h == 3 && a == 2 ? TownKit.AIR : a == -3 ? TownKit.slab(Blocks.SPRUCE_SLAB, false) : Blocks.SPRUCE_PLANKS.defaultBlockState());
         }
         if (a >= -1) {
            // hoops and canvas lie out over the ditch
            k.set(x + a, g + 2, z + 1, TownKit.chance(a, 1, 1) < 0.8 ? Blocks.WHITE_WOOL.defaultBlockState() : TownKit.AIR);
            k.set(x + a, g + 1, z + 2, TownKit.chance(a, 2, 1) < 0.8 ? Blocks.WHITE_WOOL.defaultBlockState() : TownKit.AIR);
            k.set(x + a, g, z + 2, Blocks.WHITE_WOOL);
            k.set(x + a, g, z + 1, a == 0 ? Blocks.BARREL.defaultBlockState() : a == 2 ? TownKit.AIR : Blocks.HAY_BLOCK.defaultBlockState());
            k.set(x + a, g + 1, z + 1, TownKit.AIR);
         }
      }
      // on its side: one wheel lies in the air over its axle, the other has rolled off and leans by the road; the shafts are broken
      for (int y = g + 1; y <= g + 3; y++) {
         k.set(x + 1, y, z - 2, TownKit.log(Blocks.STRIPPED_DARK_OAK_LOG, Direction.Axis.Y));
      }
      for (int i = -1; i <= 1; i++) {
         for (int b = -3; b <= -1; b++) {
            if (i != 0 || b != -2) {
               k.set(x + 1 + i, g + 3, z + b, i != 0 && b != -2 ? TownKit.lid(Blocks.DARK_OAK_TRAPDOOR, Direction.NORTH, false) : TownKit.slab(Blocks.DARK_OAK_SLAB, false));
            }
         }
      }
      k.set(x - 2, g + 1, z - 1, TownKit.log(Blocks.STRIPPED_DARK_OAK_LOG, Direction.Axis.Y));
      k.set(x - 2, g + 2, z - 1, Blocks.SPRUCE_FENCE);
      wheel(k, x + 9, k.g(x + 9, 136) + 2, 136);
      for (int a = 4; a <= 6; a++) {
         k.soft(x - a, g + 1, z - 1, TownKit.lid(Blocks.SPRUCE_TRAPDOOR, Direction.WEST, false));
      }
      // flour
      for (int a = -7; a <= 8; a++) {
         for (int b = -6; b <= 1; b++) {
            double d = Math.hypot(a * 0.7, b + 2) + 1.5 * TownKit.chance(x + a, 60, z + b);
            int h = k.g(x + a, z + b);
            if (d < 2.3 && k.free(x + a, h + 1, z + b) && !k.free(x + a, h, z + b) && k.get(x + a, h, z + b).canOcclude()) {
               k.set(x + a, h + 1, z + b, Blocks.SNOW);
               k.keep(x + a, z + b);
            }
         }
      }
      k.set(x + 5, k.g(x + 5, z - 2) + 1, z - 2, Blocks.BARREL.defaultBlockState().setValue(BlockStateProperties.FACING, Direction.WEST));
      k.set(x - 5, k.g(x - 5, z - 4) + 1, z - 4, Blocks.WHITE_CARPET);
   }

   private void spots(TownKit k) {
      Town.spot(k, "road.start", 150, 149, 90);
      Town.spot(k, "road.load", WRECK_X + 3, WRECK_Z - 4, 90);
      Town.spot(k, "road.tess", WRECK_X + 5, WRECK_Z, 90);
      for (int i = 0; i < 3; i++) {
         Town.spot(k, "road.tollmen." + (i + 1), 99 - i * 3, 133 - i, -75);
      }
      ditch(k);
      Town.spot(k, "road.hill", 39, 91, 156);
      Town.spot(k, "road.pitbend", -92, -224, -20);
   }

   private void ditch(TownKit k) {
      for (int a = 5; a < 14; a++) {
         int x = WRECK_X - a;
         for (int z = (int) line(x) + 3; z < line(x) + 7; z++) {
            int g = k.g(x, z);
            BlockState floor = k.get(x, g - 2, z);
            if (k.get(x, g - 1, z) != null && k.free(x, g - 1, z) && k.free(x, g, z) && floor != null && floor.is(Blocks.COARSE_DIRT)) {
               k.spot("road.ditch", x + 0.5, g - 1, z + 0.5, -100);
               return;
            }
         }
      }
      throw new IllegalStateException("no dry place in the ditch");
   }
}
