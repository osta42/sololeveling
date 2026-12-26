package com.sololeveling;

import static com.sololeveling.Floor04Ground.*;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;

/**
 * Floor 4, the Kennels (docs/floors/04-kennels.md): three rings of cages round a feeding pit, each bent open from the
 * inside. The straight way is barred; the hunter walks round, and the pack keeps pace behind the bars.
 */
public final class Floor04 extends FloorPlan {
   static DeferredHolder<EntityType<?>, EntityType<Floor04Beasts.Shorn>> shorn;
   static DeferredHolder<EntityType<?>, EntityType<Floor04Beasts.Hark>> hark;
   static DeferredHolder<EntityType<?>, EntityType<Floor04Beasts.Yoked>> yoked;
   private Floor04Fight fight;

   public Floor04() {
      super(4);
   }

   @Override
   public BoundingBox room() {
      return new BoundingBox(-60, -8, -60, 60, 42, 60);
   }

   @Override
   public BlockPos entry() {
      return new BlockPos(0, 0, 52);
   }

   @Override
   public BlockPos heart() {
      return new BlockPos(0, PIT_FLOOR, 0);
   }

   @Override
   public int fallBelow() {
      return -7;
   }

   /** Hunting Ground, reshaped: only a beast that no hunter looks at runs faster ({@link Floor04Beasts.Beast#go}). */
   @Override
   public boolean ownTwist() {
      return true;
   }

   /** The chains that loads and wheel hang by go up to the vault. */
   @Override
   public double reach(String shape) {
      return shape.equals("load") || shape.equals("wheel") ? 32.0 : super.reach(shape);
   }

   // ---------------------------------------------------------------- the blocks

   private static final BlockState GRATE = Blocks.WAXED_OXIDIZED_COPPER_GRATE.defaultBlockState();

   static BlockState light(int level) {
      return Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL, level);
   }

   private static Block mud(int x, int y, int z) {
      return Sculpt.hash(x, y * 5 + 1, z) < .17 ? Blocks.PACKED_MUD : Blocks.MUD_BRICKS;
   }

   @Override
   protected void build(FloorCanvas c) {
      for (int x = -60; x <= 60; x++) {
         for (int z = -60; z <= 60; z++) {
            double r = Math.hypot(x, z), b = bearing(x, z);
            boolean great = Math.abs(x) <= GREAT + 1 && z <= GREAT_FACE;
            if (r >= 60 && !great) {
               continue;
            }
            this.ground(c, x, z, r, b, great);
            if (great) {
               this.greatCage(c, x, z);
               if (r < 57) {
                  this.roof(c, x, z, r, b);
               }
               continue;
            }
            this.roof(c, x, z, r, b);
            if (r >= 58) {
               this.wall(c, x, z, r, b);
            } else if (r >= OUTER - .5) {
               this.outerRing(c, x, z, r, b);
            } else if (r >= MIDDLE_IN - .5 && r < MIDDLE_OUT + .5) {
               this.middleRing(c, x, z, r, b);
            } else if (r >= INNER_IN - .5 && r < INNER_OUT + .5) {
               this.innerRing(c, x, z, r, b);
            }
         }
      }
      this.liftBay(c);
      this.southGate(c);
      this.lights(c);
   }

   /** What is walked on. The pit is four lower, with a ramp from the east and one from the west. */
   private void ground(FloorCanvas c, int x, int z, double r, double b, boolean great) {
      if (r < PIT) {
         int way = Math.abs(x);
         if (Math.abs(z) <= 3 && way >= 7 && way <= 14) {
            // half a block down for each block in: 14 is half under the rim, 7 lies on the pit's floor
            int halves = 15 - way;
            int top = halves % 2 == 1 ? -(halves + 1) / 2 : -halves / 2 - 1;
            for (int y = PIT_FLOOR - 1; y < top; y++) {
               c.set(x, y, z, Math.abs(z) == 3 ? Sculpt.BLACK : Sculpt.DEEP);
            }
            boolean edge = Math.abs(z) == 3;
            if (halves % 2 == 1) {
               c.set(x, top, z, edge ? Blocks.POLISHED_BLACKSTONE_BRICK_SLAB : Blocks.DEEPSLATE_TILE_SLAB);
            } else {
               c.set(x, top, z, edge ? Sculpt.BLACK : Sculpt.DTILE);
            }
            return;
         }
         if (r < 3.4) {
            c.set(x, PIT_FLOOR - 1, z, GRATE);
            c.set(x, PIT_FLOOR - 3, z, Sculpt.BLACK);
         } else if (r < 4.4) {
            c.set(x, PIT_FLOOR - 1, z, Blocks.WAXED_OXIDIZED_CUT_COPPER);
         } else {
            // channels run to the drain
            boolean channel = Math.abs(turn(b * 8)) < 14 * 14 / r;
            c.set(x, PIT_FLOOR - 1, z, channel ? Blocks.POLISHED_BLACKSTONE : Math.abs(r - 9.5) < .5 ? Blocks.TUFF_BRICKS : Sculpt.hash(x, 3, z) < .16 ? Blocks.TUFF : Blocks.POLISHED_TUFF);
         }
         return;
      }
      if (r < PIT + 1.2) {
         for (int y = PIT_FLOOR - 1; y < -1; y++) {
            c.set(x, y, z, y == -2 ? Sculpt.OLDBRASS : Sculpt.DEEP);
         }
         c.set(x, -1, z, Sculpt.BLACK);
         return;
      }
      if (great) {
         double d = Math.hypot(x, z + 51.5);
         boolean sweep = Math.abs(Math.hypot(x - 4.5, z + 49) - 6.5) < 1.1 && x > 5;
         if (z == GREAT_FACE) {
            c.set(x, -1, z, Sculpt.BLACK);
         } else if (z > GREAT_BACK - 1) {
            c.set(x, -1, z, d < 5.4 && Sculpt.hash(x, 7, z) < .82 || sweep ? straw(x, z) : (Sculpt.hash(x, 9, z) < .3 ? Blocks.BLACKSTONE : Sculpt.hash(x, 9, z) < .5 ? Blocks.SMOOTH_BASALT : Blocks.POLISHED_BLACKSTONE).defaultBlockState());
         }
         return;
      }
      if (z <= -41 && z >= -45 && Math.abs(x) <= 4) {
         // the sill is carved, with the grooves in it
         c.set(x, -1, z, Sculpt.WALL);
         return;
      }
      for (double[] lever : LEVERS) {
         if (Math.max(Math.abs(x - Math.round(x(lever[1], lever[0]))), Math.abs(z - Math.round(z(lever[1], lever[0])))) <= 1) {
            c.set(x, -1, z, GRATE);
            c.set(x, -3, z, Sculpt.BLACK);
            return;
         }
      }
      boolean cage = r > OUTER && r < 58 && Math.abs(turn(b)) > 28 && Math.abs(turn(b - 180)) > 11.25
         || r > MIDDLE_IN && r < MIDDLE_OUT && Math.abs(turn(b)) > 11.25 && Math.abs(turn(b - 180)) > 11.25 || r > INNER_IN && r < INNER_OUT && inner(b) != null;
      if (cage) {
         double[] keeper = outer(1, 3);
         if (r > OUTER && b > keeper[0] && b < keeper[1]) {
            c.set(x, -1, z, Sculpt.OAK);
            return;
         }
         double n = Sculpt.blob(x + 200, z + 200, 11);
         if (Sculpt.hash(x, 21, z) < .012) {
            c.set(x, -1, z, Blocks.BONE_BLOCK.defaultBlockState().setValue(BlockStateProperties.AXIS, Sculpt.hash(x, 22, z) < .5 ? Direction.Axis.X : Direction.Axis.Z));
         } else if (n > .58) {
            c.set(x, -1, z, straw(x, z));
         } else {
            c.set(x, -1, z, n > .5 ? Blocks.ROOTED_DIRT : n > .4 ? Blocks.COARSE_DIRT : mud(x, 2, z));
         }
         return;
      }
      // the runner, whole at first, then torn
      boolean south = Math.abs(x) <= 2 && z >= 44;
      boolean west = Math.abs(r - OUTER_WALK) < 2.5 && x < 0 && b > 180;
      double worn = Math.max(0, (b - 285) / 75);
      if (south || west && Sculpt.blob(x + 300, z + 300, 5) * .7 + Sculpt.hash(x, 33, z) * .3 > worn * .85 + .02) {
         c.set(x, -1, z, Sculpt.RED);
         return;
      }
      if (west && b < 285 && Math.abs(r - OUTER_WALK) < 3.2) {
         c.set(x, -1, z, Sculpt.OLDBRASS);
         return;
      }
      boolean band = Math.abs(r - 26) < .5 || Math.abs(r - 31) < .5 || Math.abs(r - 41) < .5 || Math.abs(r - 46) < .5 || Math.abs(r - 17.5) < .5;
      if (band) {
         c.set(x, -1, z, Blocks.POLISHED_DEEPSLATE);
      } else {
         c.set(x, -1, z, Sculpt.DTILE);
      }
   }

   private static BlockState straw(int x, int z) {
      return Blocks.HAY_BLOCK.defaultBlockState().setValue(BlockStateProperties.AXIS, Sculpt.hash(x / 2, 5, z / 2) < .5 ? Direction.Axis.X : Direction.Axis.Z);
   }

   /** How far, across the ring, from the nearest of sixteen ribs. */
   private static double rib(double r, double b) {
      return Math.abs(Math.toRadians(Math.IEEEremainder(b, 22.5)) * r);
   }

   private void roof(FloorCanvas c, int x, int z, double r, double b) {
      if (r > 58.4) {
         return;
      }
      if (r < 8) {
         c.set(x, 38, z, r > 7 || Math.abs(x) % 4 == 0 || Math.abs(z) % 4 == 0 ? Sculpt.IRON : Sculpt.OCULUS);
         if (r > 6.9) {
            c.set(x, 37, z, Sculpt.OLDBRASS);
         }
         return;
      }
      int hi = (int)Math.floor(vault(r)), lo = Math.min(hi, (int)Math.floor(vault(Math.min(58, r + 1.3))));
      boolean rib = rib(r, b) < 1.1, ring = Math.abs(r - 22) < .8 || Math.abs(r - 38) < .8 || r < 10;
      for (int y = lo; y <= hi; y++) {
         c.set(x, y, z, rib || ring ? Sculpt.BLACK : Sculpt.TUFF);
      }
      if (rib || ring) {
         c.set(x, lo - 1, z, ring && !rib ? Sculpt.OLDBRASS : Sculpt.BLACK);
         if (rib && r > 40) {
            c.set(x, lo - 2, z, Sculpt.BLACK);
         }
      }
   }

   private void wall(FloorCanvas c, int x, int z, double r, double b) {
      double rib = rib(r, b);
      for (int y = 0; y <= 23; y++) {
         boolean face = r < 59;
         if (face && y >= 16 && y < 23 && rib > 2.2) {
            // blind arches between the ribs, above the cages
            double half = Math.toRadians(11.25) * r - 2.2, in = Math.toRadians(11.25) * r - rib;
            if (y < 19 || in < half * Math.sqrt(Math.max(0, 1 - Math.pow((y - 18.5) / 4.5, 2)))) {
               continue;
            }
         }
         if (y < 3) {
            c.set(x, y, z, mud(x, y, z));
         } else {
            c.set(x, y, z, y == 15 || y == 23 || face && rib < 1.2 ? Sculpt.BLACK : Sculpt.DEEP);
         }
      }
   }

   /** The bars between lo and hi: which part of a cage's face this block is. Posts at the ends, a hole in the middle. */
   private void face(FloorCanvas c, int x, int z, double r, double b, double lo, double hi, int high, double hole, boolean bars) {
      double end = Math.min(Math.abs(along(r, lo, b)), Math.abs(along(r, hi, b))), off = Math.abs(along(r, (lo + hi) / 2, b));
      for (int y = 0; y < high; y++) {
         if (end < .8) {
            c.set(x, y, z, Sculpt.IRON);
         } else if (bars && !(off <= hole && y < 4)) {
            c.set(x, y, z, Sculpt.WALL);
         }
      }
      c.set(x, high, z, Sculpt.BLACK);
   }

   private void outerRing(FloorCanvas c, int x, int z, double r, double b) {
      if (Math.abs(turn(b)) < 28 || Math.abs(turn(b - 180)) < 11.25) {
         // solid to look at: beside the great cage and round the lift
         if (r < OUTER + .5 && !(Math.abs(x) <= 5 && z > 0)) {
            for (int y = 0; y <= 15; y++) {
               c.set(x, y, z, y == 7 || y >= 14 ? Sculpt.BLACK : y < 3 ? Sculpt.BLACK : Sculpt.DEEP);
            }
         } else if (r < OUTER + .5) {
            for (int y = 9; y <= 15; y++) {
               c.set(x, y, z, y == 9 || y >= 14 ? Sculpt.BLACK : y == 11 ? Sculpt.OLDBRASS : Sculpt.DEEP);
            }
         } else {
            c.set(x, 15, z, Sculpt.BLACK);
         }
         return;
      }
      for (int side = -1; side <= 1; side += 2) {
         for (int i = 0; i < 7; i++) {
            double[] s = outer(side, i);
            if (b < s[0] || b >= s[1]) {
               continue;
            }
            boolean keeper = keeper(side, i);
            double end = Math.min(Math.abs(along(r, s[0], b)), Math.abs(along(r, s[1], b))), off = along(r, (s[0] + s[1]) / 2, b);
            if (r < OUTER + .5) {
               if (keeper) {
                  for (int y = 0; y < 7; y++) {
                     boolean door = Math.abs(off) <= 1.9 && y < 4, window = Math.abs(off) > 3.4 && Math.abs(off) < 6.6 && y >= 2 && y < 5;
                     if (!door) {
                        c.set(x, y, z, end < .8 ? Sculpt.IRON : window ? Sculpt.WALL : Sculpt.OAK);
                     }
                  }
                  c.set(x, 7, z, Sculpt.BLACK);
               } else {
                  this.face(c, x, z, r, b, s[0], s[1], 7, 1.9, true);
               }
               for (int y = 8; y < 14; y++) {
                  if (end < .8) {
                     c.set(x, y, z, Sculpt.IRON);
                  }
               }
               c.set(x, 14, z, Sculpt.BLACK);
               c.set(x, 15, z, Sculpt.OLDBRASS);
               return;
            }
            c.set(x, 7, z, r >= OUTER + 1.5 && Sculpt.hash(x, 7, z) < .3 ? Blocks.DEEPSLATE_TILES : Blocks.POLISHED_BLACKSTONE_BRICKS);
            c.set(x, 15, z, Sculpt.BLACK);
            if (end < .75) {
               for (int y = 0; y < 15; y++) {
                  if (y != 7) {
                     c.set(x, y, z, keeper ? Blocks.DARK_OAK_PLANKS : mud(x, y, z));
                  }
               }
            } else if (r >= BACK - .6) {
               for (int y = 0; y < 15; y++) {
                  if (y != 7) {
                     c.set(x, y, z, keeper && y < 7 ? Blocks.DARK_OAK_PLANKS : mud(x, y, z));
                  }
               }
            }
            return;
         }
      }
   }

   private void middleRing(FloorCanvas c, int x, int z, double r, double b) {
      int slot = (int)Math.round(b / 22.5) % 16;
      double mid = slot * 22.5, end = Math.toRadians(11.25) * r - Math.abs(along(r, mid, b));
      if (slot == 0 || slot == 8) {
         if (end < 1.1 && (r < MIDDLE_IN + 1 || r > MIDDLE_OUT - 1)) {
            // the gates' own posts
            for (int y = 0; y < 10; y++) {
               c.set(x, y, z, y == 8 ? Sculpt.OLDBRASS : Sculpt.IRON);
            }
         } else if (end < .75) {
            this.gateSide(c, x, z);
         } else if (slot == 0 && (r > MIDDLE_OUT - 1.5 || r < MIDDLE_IN + 1.5)) {
            for (int y = end < 1.9 ? 6 : end < 3.1 ? 7 : 8; y < 10; y++) {
               c.set(x, y, z, y == 9 ? Sculpt.OLDBRASS : Sculpt.BLACK);
            }
         }
         return;
      }
      boolean out = r >= MIDDLE_OUT - .5, in = r < MIDDLE_IN + .5;
      if (out || in) {
         this.face(c, x, z, r, b, mid - 11.25, mid + 11.25, 7, out ? 1.9 : 0, true);
         if (in && !through(mid)) {
            c.set(x, 0, z, end < .8 ? Sculpt.IRON : Sculpt.WALL);
         }
         c.set(x, 8, z, Sculpt.OLDBRASS);
      } else if (end < .75) {
         boolean gate = Math.abs(turn(b)) < 13 || Math.abs(turn(b - 180)) < 13;
         if (gate) {
            this.gateSide(c, x, z);
         } else {
            for (int y = 0; y < 7; y++) {
               c.set(x, y, z, mud(x, y, z));
            }
         }
         c.set(x, 7, z, Sculpt.BLACK);
      } else {
         c.set(x, 7, z, Math.abs(r - 36) < .5 ? Blocks.WAXED_OXIDIZED_CUT_COPPER.defaultBlockState() : GRATE);
      }
   }

   private void gateSide(FloorCanvas c, int x, int z) {
      for (int y = 0; y < 8; y++) {
         c.set(x, y, z, y < 2 || y == 7 ? Sculpt.BLACK : Sculpt.DEEP);
      }
   }

   /** The inner cage at a bearing, or null in one of the three gaps. */
   static double[] inner(double b) {
      for (double[] s : INNER) {
         double mid = (s[0] + s[1]) / 2;
         if (Math.abs(turn(b - mid)) <= (s[1] - s[0]) / 2) {
            return s;
         }
      }
      return null;
   }

   private void innerRing(FloorCanvas c, int x, int z, double r, double b) {
      double[] s = inner(b);
      if (s == null) {
         return;
      }
      if (r >= INNER_OUT - .5 || r < INNER_IN + .5) {
         this.face(c, x, z, r, b, s[0], s[1], 4, 1.9, true);
         return;
      }
      if (Math.min(Math.abs(along(r, s[0], b)), Math.abs(along(r, s[1], b))) < .75) {
         for (int y = 0; y < 4; y++) {
            c.set(x, y, z, mud(x, y, z));
         }
         c.set(x, 4, z, Sculpt.BLACK);
      } else {
         c.set(x, 4, z, GRATE);
      }
   }

   private void greatCage(FloorCanvas c, int x, int z) {
      boolean side = Math.abs(x) == GREAT + 1, back = z < GREAT_BACK;
      if (z < -59) {
         return;
      }
      if (side || back) {
         for (int y = 0; y <= 24; y++) {
            c.set(x, y, z, side && z == GREAT_FACE ? Blocks.POLISHED_BASALT : y % 8 == 7 || y < 3 ? Blocks.POLISHED_BLACKSTONE_BRICKS : Sculpt.hash(x, y, z) < .2 ? Blocks.CRACKED_DEEPSLATE_BRICKS : y < 14 ? mud(x, y, z) : Blocks.DEEPSLATE_BRICKS);
         }
      } else if (z == GREAT_FACE) {
         for (int y = 0; y < 23; y++) {
            double[] hole = hole(y + .5);
            if (Math.abs(x) == GREAT) {
               c.set(x, y, z, Sculpt.IRON);
            } else if (y >= 12 || x < hole[0] + .5 || x > hole[1] - .3) {
               c.set(x, y, z, Sculpt.WALL);
            }
         }
         c.set(x, 23, z, Sculpt.OLDBRASS);
      }
      c.set(x, 24, z, Sculpt.BLACK);
      if (z == GREAT_FACE || z == GREAT_FACE - 1) {
         c.set(x, 23, z, z == GREAT_FACE ? Sculpt.OLDBRASS : Sculpt.BLACK);
         c.set(x, 25, z, Sculpt.BLACK);
         if (Math.abs(x) % 4 == 1) {
            c.set(x, 26, z, Sculpt.IRON);
         }
      }
   }

   private void liftBay(FloorCanvas c) {
      for (int x = -6; x <= 6; x++) {
         for (int z = 46; z <= 58; z++) {
            boolean wall = Math.abs(x) == 6 || z == 58;
            c.set(x, 9, z, Sculpt.BLACK);
            for (int y = 0; y < 9; y++) {
               if (wall || z == 46 && Math.abs(x) == 5) {
                  c.set(x, y, z, y == 0 || y == 6 ? Sculpt.OLDBRASS : z % 4 == 2 || Math.abs(x) == 5 ? Sculpt.IRON : Sculpt.DEEP);
               } else {
                  c.air(x, y, z);
               }
            }
         }
      }
      for (int side = -1; side <= 1; side += 2) {
         c.set(side * 6, 4, 48, Sculpt.CANDLE);
         c.set(side * 6, 4, 56, Sculpt.CANDLE);
      }
   }

   /** The barriers of the south gate; the fight takes them away. */
   static boolean southGate(int x, int y, int z) {
      return z == 38 && Math.abs(x) <= 6 && y >= 0 && y < 8;
   }

   private void southGate(FloorCanvas c) {
      for (int x = -7; x <= 7; x++) {
         for (int y = 0; y < 8; y++) {
            if (c.empty(x, y, 38)) {
               c.set(x, y, 38, Sculpt.WALL);
            }
         }
      }
   }

   // ---------------------------------------------------------------- light

   private static void lamp(FloorCanvas c, double x, int y, double z, int level) {
      int bx = (int)Math.round(x), bz = (int)Math.round(z);
      if (c.empty(bx, y, bz)) {
         c.set(bx, y, bz, light(level));
      }
   }

   /** Which of the sixteen lamps over the outer walk burn before the floor is won: all in the west, one in three in the east. */
   public static boolean burns(int k) {
      double b = 11.25 + k * 22.5;
      return b > 180 || k % 3 == 1;
   }

   private void lights(FloorCanvas c) {
      for (int k = 0; k < 16; k++) {
         double b = 11.25 + k * 22.5;
         lamp(c, x(OUTER_WALK, b), 11, z(OUTER_WALK, b), burns(k) ? 15 : 7);
         lamp(c, x(52, b), 20, z(52, b), 10);
         lamp(c, x(34, b), 27, z(34, b), 9);
      }
      for (int k = 0; k < 40; k++) {
         double b = 4.5 + k * 9;
         lamp(c, x(OUTER_WALK, b), 3, z(OUTER_WALK, b), b > 180 ? 11 : 8);
      }
      for (int k = 0; k < 24; k++) {
         double b = 7.5 + k * 15;
         lamp(c, x(MIDDLE_WALK, b), 3, z(MIDDLE_WALK, b), 11);
         if (k % 3 == 0) {
            lamp(c, x(MIDDLE_WALK, b), 9, z(MIDDLE_WALK, b), 14);
         }
      }
      for (int k = 0; k < 12; k++) {
         lamp(c, x(RIM, k * 30 + 15), 3, z(RIM, k * 30 + 15), 12);
      }
      for (int k = 0; k < 6; k++) {
         lamp(c, x(8, k * 60 + 30), -2, z(8, k * 60 + 30), 13);
      }
      lamp(c, 0, -1, 0, 13);
      lamp(c, 0, 14, 0, 13);
      lamp(c, 0, 24, 0, 13);
      for (int k = 1; k < 16; k++) {
         if (k != 8) {
            lamp(c, x(36, k * 22.5), 5, z(36, k * 22.5), 7);
         }
      }
      for (double[] s : INNER) {
         double b = (s[0] + s[1]) / 2;
         lamp(c, x(22, b), 3, z(22, b), 11);
      }
      for (int side = -1; side <= 1; side += 2) {
         for (int i = 0; i < 7; i++) {
            double[] s = outer(side, i);
            double b = (s[0] + s[1]) / 2;
            lamp(c, x(52, b), 4, z(52, b), keeper(side, i) ? 13 : i % 2 == 0 ? 11 : 6);
            lamp(c, x(52, b), 11, z(52, b), 6);
         }
      }
      for (int x = -11; x <= 11; x += 11) {
         lamp(c, x, 6, -52, 11);
         lamp(c, x, 14, -52, 9);
         lamp(c, x, 21, -53, 8);
      }
      lamp(c, 0, 5, -44, 11);
      lamp(c, 0, 3, 36, 11);
      lamp(c, 0, 5, 41, 12);
      lamp(c, 0, 3, -36, 11);
      lamp(c, 0, 7, 48, 13);
   }

   // ---------------------------------------------------------------- shapes, creatures, fight

   @Override
   public List<String> shapes() {
      return List.of("hall", "wheel", "load", "shutter", "gate", "lever", "yoke", "shorn", "hark", "yoked");
   }

   @Override
   protected void shape(String name, SculptProps s) {
      Floor04Shapes.make(name, s);
   }

   @Override
   protected void register() {
      shorn = FloorMob.type(4, "shorn", Floor04Beasts.Shorn::new, 1.1F, 1.4F);
      hark = FloorMob.type(4, "hark", Floor04Beasts.Hark::new, 0.9F, 1.0F);
      yoked = FloorMob.type(4, "yoked", Floor04Beasts.Yoked::new, 2.4F, 2.8F);
   }

   @Override
   protected void attributes(EntityAttributeCreationEvent event) {
      // the power of each blow is given with the blow
      event.put(shorn.get(), FloorMob.stats(0.7, 1.0, 0.35).build());
      event.put(hark.get(), FloorMob.stats(0.6, 1.0, 0.22).build());
      event.put(yoked.get(), FloorMob.stats(2.5, 1.0, 0.2).add(net.minecraft.world.entity.ai.attributes.Attributes.KNOCKBACK_RESISTANCE, 1.0).build());
   }

   @Override
   public int enemies() {
      return 14;
   }

   @Override
   protected void begin(FloorStage stage) {
      this.fight = new Floor04Fight(stage);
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

   /** The fight a beast is in, or null for one that was only stood there to be looked at. */
   static Floor04Fight fight(FloorStage stage) {
      return stage != null && of(4) instanceof Floor04 plan && plan.fight != null && plan.fight.stage == stage ? plan.fight : null;
   }

   @Override
   public List<View> views() {
      return List.of(new View("lift", 0, 0.5, 48, 180, -6), new View("wheel", 0, 0.5, 23, 180, -36), new View("walk-west", x(43, 215), 0.5, z(43, 215), 105, -4),
         new View("walk-east", x(43, 140), 0.5, z(43, 140), -120, -4), new View("keeper", x(45, 98.4), 0.5, z(45, 98.4), -84, -2), new View("shutter", x(28, 330), 0.5, z(28, 330), 60, -4),
         new View("great", 0, 0.5, -34, 180, -14), new View("hole", 3, 0.5, -39, 168, -8), new View("claws", 0, 3, -40, 180, 50), new View("nest", 7, 1, -48, 125, 12),
         new View("rim", 0, 0.5, 17, 180, 10), new View("pit", 0, -3.5, 11, 180, -10), new View("high", 0, 24, 44, 180, 32), new View("above", 0, 34, 6, 180, 88),
         new View("shorn", 0, 0.5, 28, 90, 2, 40, "shorn", 0), new View("shorn-snap", 0, 0.5, 28, 90, 2, 12, "shorn", Floor04Beasts.Shorn.SNAP), new View("shorn-leap", 0, 0.5, 28, 90, 2, 14, "shorn", Floor04Beasts.Shorn.LEAP),
         new View("shorn-hamstring", 0, 0.5, 28, 90, 2, 13, "shorn", Floor04Beasts.Shorn.HAMSTRING), new View("shorn-eat", 0, 0.5, 28, 90, 4, 30, "shorn", Floor04Beasts.Shorn.EAT),
         new View("hark-cry", 0, 0.5, 28, 90, 0, 22, "hark", Floor04Beasts.Hark.CRY), new View("hark-listen", 0, 0.5, 28, 90, 0, 30, "hark", Floor04Beasts.Hark.LISTEN),
         new View("hark-rake", 0, 0.5, 28, 90, 4, 12, "hark", Floor04Beasts.Hark.RAKE), new View("yoked", 0, 0.5, 28, 90, 0, 40, "yoked", 0),
         new View("yoked-charge", 0, 0.5, 28, 90, 0, 24, "yoked", Floor04Beasts.Yoked.CHARGE), new View("yoked-hook", 0, 0.5, 28, 90, 0, 19, "yoked", Floor04Beasts.Yoked.HOOK),
         new View("yoked-stamp", 0, 0.5, 28, 90, 0, 18, "yoked", Floor04Beasts.Yoked.STAMP), new View("yoked-stuck", 0, 0.5, 28, 90, 0, 20, "yoked", Floor04Beasts.Yoked.STUCK),
         new View("shorn-rend", 0, 0.5, 28, 90, 2, 13, "shorn", Floor04Beasts.Shorn.REND), new View("hark-shriek", 0, 0.5, 28, 90, 0, 24, "hark", Floor04Beasts.Hark.SHRIEK),
         new View("yoked-toss", 0, 0.5, 28, 90, 0, 24, "yoked", Floor04Beasts.Yoked.TOSS), new View("yoked-wheel", 0, 0.5, 28, 90, 0, 10, "yoked", Floor04Beasts.Yoked.WHEEL));
   }
}
