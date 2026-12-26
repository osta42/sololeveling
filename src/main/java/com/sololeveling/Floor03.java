package com.sololeveling;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.registries.DeferredHolder;

/**
 * Floor 3, the Instrument Works (docs/floors/03-instrument-works.md): the factory of the Head Surgeon's tools. Three
 * belts cross the hall, carry hunters and monsters alike, and stop before the presses fall. What the belts do is in
 * {@link Floor03Belts}, the fight in {@link Floor03Works}, the shapes in {@link Floor03Shapes}.
 */
public final class Floor03 extends FloorPlan {
   static DeferredHolder<EntityType<?>, EntityType<Floor03Mob.Caliper>> caliper;
   static DeferredHolder<EntityType<?>, EntityType<Floor03Mob.Journeyman>> journeyman;
   static DeferredHolder<EntityType<?>, EntityType<Floor03Mob.WalkingPress>> press;
   /** Doors through each belt's housings, west to east: from x, to x. */
   static final int[][] DOORS = {{-47, -39, -7, 7, 39, 43}, {-29, -19, 35, 43}, {-47, -39, 21, 39}};
   /** The narrow gaps halfway between two presses, 3 wide. */
   private static final int[][] GAPS = {{-24, 24}, {0, 16}, {-24, -8, 8}};
   /** Work benches: x, z, and whether whoever works there stands south (1) or north (-1) of it. */
   static final int[][] BENCHES = {{-12, 27, 1}, {-20, 27, 1}, {20, 27, 1}, {-38, 14, -1}, {8, -6, -1}, {38, -6, -1}, {-14, -37, 1}, {14, -37, 1}};
   /** Arc lamps: over the lanes, none before the great dummy as it is seen from the lift. */
   static final int[][] LAMPS = {{-32, 30}, {-8, 30}, {32, 30}, {-34, 10}, {9, 10}, {28, 10}, {-34, -10}, {-12, -10}, {28, -10}, {-30, -33}, {15, -30}, {30, -34}};
   /** The great dummy, and the steps it stands on. */
   static final int FORM_Z = -44, FORM_Y = 2;
   private Floor03Works works;

   public Floor03() {
      super(3);
   }

   @Override
   public BoundingBox room() {
      return new BoundingBox(-56, -4, -56, 56, 48, 56);
   }

   @Override
   public BlockPos entry() {
      return new BlockPos(0, 4, 48);
   }

   @Override
   public BlockPos heart() {
      return new BlockPos(0, 0, -33);
   }

   /** Nobody is set back on a belt or under a press. */
   @Override
   protected boolean safe(double x, double y, double z) {
      for (int at : Floor03Belts.Z) {
         if (y < 3.0 && Math.abs(z - at) < 4.2) {
            return false;
         }
      }
      return true;
   }

   /** Iron Hide, but one that can be broken: {@link Floor03Mob#crack}. */
   @Override
   public boolean ownTwist() {
      return true;
   }

   // ---------------------------------------------------------------- the blocks

   private static BlockState stair(Block block, Direction up) {
      return block.defaultBlockState().setValue(StairBlock.FACING, up);
   }

   private static BlockState top(Block slab) {
      return slab.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.TOP);
   }

   private static BlockState lamp(int level) {
      return Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL, level);
   }

   /** The roof's teeth: their south feet; each climbs northward to a wall of glass, so hunters look into the light. */
   private static final int[] TEETH = {53, 35, 18, 0, -18, -36, -54};

   /** How high the roof is over a line, and the tooth it belongs to. */
   private static int roof(int z) {
      for (int i = 0; i < 6; i++) {
         if (z <= TEETH[i] && z > TEETH[i + 1]) {
            return 33 + (int)Math.round(12.0 * (TEETH[i] - z) / (TEETH[i] - TEETH[i + 1] - 1));
         }
      }
      return 33;
   }

   @Override
   protected void build(FloorCanvas c) {
      this.ground(c);
      this.walls(c);
      this.roof(c);
      for (int b = 0; b < 3; b++) {
         this.line(c, b);
      }
      this.turns(c);
      this.dock(c);
      this.catwalk(c);
      this.bay(c);
      this.fittings(c);
      this.lights(c);
   }

   private void ground(FloorCanvas c) {
      BlockState bed = Blocks.POLISHED_BASALT.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.X);
      for (int x = -53; x <= 53; x++) {
         for (int z = -53; z <= 53; z++) {
            Sculpt.Mat m = Sculpt.DTILE;
            boolean walk = Math.abs(x) < 50 && (Math.abs(z - 30) < 2 || Math.abs(z - 10) < 2 || Math.abs(z + 10) < 2 || Math.abs(z + 31) < 2);
            if (walk) {
               m = Sculpt.PALE;
            } else if (Math.floorMod(x, 11) == 0) {
               // where the frame of the building stands on it
               m = Sculpt.BLACK;
            }
            c.set(x, -1, z, m);
            // worn through in places: what drips, and what is dragged
            double p = Sculpt.hash(x, 5, z);
            if (!walk && p < 0.035) {
               c.set(x, -1, z, Blocks.COBBLED_DEEPSLATE);
            } else if (!walk && p > 0.975) {
               c.set(x, -1, z, Blocks.POLISHED_BLACKSTONE);
            }
         }
      }
      for (int b = 0; b < 3; b++) {
         for (int x = -52; x <= (b == 2 ? 41 : 52); x++) {
            for (int z = -2; z <= 2; z++) {
               c.set(x, -1, Floor03Belts.Z[b] + z, bed);
            }
            for (int side = -3; side <= 3; side += 6) {
               c.set(x, -1, Floor03Belts.Z[b] + side, Sculpt.OLDBRASS);
            }
         }
         // the striped edge that means one thing only: a head comes down here
         for (int at : Floor03Belts.PRESSES[b]) {
            for (int x = -2; x <= 2; x++) {
               for (int side = -3; side <= 3; side += 6) {
                  c.set(at + x, -1, Floor03Belts.Z[b] + side, (x & 1) == 0 ? Blocks.BLACK_CONCRETE : Blocks.WAXED_CUT_COPPER);
               }
            }
         }
      }
   }

   private void walls(FloorCanvas c) {
      for (int along = -54; along <= 54; along++) {
         int near = Math.abs(along - 11 * Math.round(along / 11.0F));
         boolean pier = near <= 1;
         for (int side = -1; side <= 1; side += 2) {
            // the long walls follow the roof's teeth; the end walls stop under it
            this.wall(c, side * 54, along, Math.min(46, roof(along) + 1), pier, near, true, side);
            this.wall(c, along, side * 54, side > 0 ? 34 : 46, pier, near, false, side);
         }
      }
   }

   private void wall(FloorCanvas c, int x, int z, int high, boolean pier, int near, boolean side, int out) {
      for (int y = 0; y <= high; y++) {
         Sculpt.Mat m;
         if (y == 0 || y == 8 || y == 9) {
            m = y == 8 ? Sculpt.OLDBRASS : Sculpt.BLACK;
         } else if (y < 8) {
            m = near == 5 || y == 7 ? Sculpt.SPRUCE : Sculpt.OAK;
         } else if (y == 21 || y == 22) {
            m = y == 21 ? Sculpt.BLACK : Sculpt.OLDBRASS;
         } else {
            // tall blind windows, bricked up long ago
            boolean blind = near >= 3 && (y > 11 && y < 19 + (near == 5 ? 1 : 0) || y > 23 && y < 30 + (near == 5 ? 1 : 0));
            m = blind ? Sculpt.BLACK : Sculpt.DEEP;
         }
         c.set(x, y, z, m);
         int in = -out;
         if (pier) {
            int px = side ? x + in : x, pz = side ? z : z + in;
            c.set(px, y, pz, y % 11 == 9 ? Sculpt.BLACK : y < 2 ? Sculpt.BLACK : Sculpt.TUFF);
            // it stands wider at the foot, and spreads under the roof
            int deep = y < 3 ? 1 : y > 25 && y < 33 ? (y - 24) / 3 : 0;
            for (int d = 1; d <= deep && near == 0; d++) {
               c.set(side ? px + in * d : px, y, side ? pz : pz + in * d, y > 25 ? Sculpt.OLDBRASS : Sculpt.BLACK);
            }
         } else if ((y == 8 || y == 22) && near >= 2) {
            // a shelf of a cornice
            BlockState shelf = top(y == 8 ? Blocks.WAXED_EXPOSED_CUT_COPPER_SLAB : Blocks.POLISHED_BLACKSTONE_BRICK_SLAB);
            c.set(side ? x + in : x, y, side ? z : z + in, shelf);
         }
      }
   }

   private void roof(FloorCanvas c) {
      for (int z = -54; z <= 53; z++) {
         int y = roof(z);
         boolean glass = false;
         for (int i = 1; i <= 6; i++) {
            glass |= z == TEETH[i] + 1;
         }
         for (int x = -54; x <= 54; x++) {
            boolean rib = Math.floorMod(x, 11) == 0;
            if (rib) {
               c.set(x, y, z, Sculpt.OLDBRASS);
               c.set(x, y - 1, z, Sculpt.BLACK);
            } else {
               c.set(x, y, z, Math.floorMod(x, 11) == 5 ? Sculpt.BLACK : Sculpt.DTILE);
            }
            // where the slope climbs a step, nothing shows through
            if (roof(Math.min(53, z + 1)) < y - 1 && !glass) {
               c.set(x, y - 1, z, Sculpt.DTILE);
            }
         }
         if (glass) {
            // the upright side of the tooth, at its north end: grey panes, and a daylight that is none behind them
            for (int x = -53; x <= 53; x++) {
               for (int h = 34; h < y; h++) {
                  boolean bar = Math.floorMod(x, 11) == 0 || h == 39 || h == 34;
                  c.set(x, h, z, bar ? Blocks.WAXED_OXIDIZED_CUT_COPPER : Blocks.LIGHT_GRAY_STAINED_GLASS);
                  if (!bar) {
                     c.set(x, h, z - 1, Blocks.SEA_LANTERN);
                  }
               }
            }
         }
      }
      // tie beams: one under each valley, and four along, open before the great dummy
      for (int i = 1; i <= 5; i++) {
         int z = TEETH[i];
         for (int x = -53; x <= 53; x++) {
            c.set(x, 32, z, Sculpt.OAK);
            c.set(x, 31, z, Math.floorMod(x, 11) < 1 ? Sculpt.OLDBRASS : Sculpt.OAK);
         }
      }
      for (int x = -33; x <= 33; x += 22) {
         for (int z = -35; z <= 52; z++) {
            c.set(x, 31, z, Sculpt.OAK);
            // king posts up into the teeth
            if (Math.floorMod(z, 18) == 4) {
               for (int y = 32; y < roof(z); y++) {
                  c.set(x, y, z, Blocks.DARK_OAK_FENCE);
               }
            }
         }
      }
   }

   /** One belt's housings and presses. */
   private void line(FloorCanvas c, int b) {
      int z = Floor03Belts.Z[b];
      for (int x = -47; x <= (b == 2 ? 39 : 43); x++) {
         boolean open = false;
         for (int i = 0; i < DOORS[b].length; i += 2) {
            open |= x >= DOORS[b][i] && x <= DOORS[b][i + 1];
         }
         for (int gap : GAPS[b]) {
            open |= Math.abs(x - gap) <= 1;
         }
         if (open) {
            continue;
         }
         boolean window = Math.floorMod(x, 4) == 1;
         boolean stud = Math.floorMod(x, 8) == 4;
         for (int side = -1; side <= 1; side += 2) {
            c.set(x, 0, z + side * 3, Sculpt.BLACK);
            c.set(x, 1, z + side * 3, window ? Blocks.IRON_BARS.defaultBlockState() : Blocks.WAXED_OXIDIZED_CUT_COPPER.defaultBlockState());
            c.set(x, 2, z + side * 3, Sculpt.BLACK);
            c.set(x, 3, z + side * 3, Blocks.WAXED_OXIDIZED_CUT_COPPER_SLAB.defaultBlockState());
            if (stud) {
               c.set(x, 0, z + side * 4, Blocks.POLISHED_BLACKSTONE_WALL);
               c.set(x, 1, z + side * 4, stair(Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS, side > 0 ? Direction.NORTH : Direction.SOUTH));
            }
         }
      }
      for (int at : Floor03Belts.PRESSES[b]) {
         for (int side = -1; side <= 1; side += 2) {
            for (int dx = -1; dx <= 1; dx += 2) {
               for (int y = 0; y <= 9; y++) {
                  c.set(at + dx * 3, y, z + side * 3, y == 0 || y == 5 ? Sculpt.BLACK : Sculpt.IRON);
                  c.set(at + dx * 3, y, z + side * 4, y < 2 ? Blocks.POLISHED_BLACKSTONE_BRICKS : Blocks.WAXED_OXIDIZED_CUT_COPPER);
               }
            }
            // brackets, and the lintel between the legs
            for (int dx = -2; dx <= 2; dx++) {
               c.set(at + dx, 9, z + side * 4, Blocks.WAXED_OXIDIZED_CUT_COPPER);
               if (Math.abs(dx) == 2) {
                  c.set(at + dx, 8, z + side * 4, stair(Blocks.WAXED_OXIDIZED_CUT_COPPER_STAIRS, dx > 0 ? Direction.EAST : Direction.WEST).setValue(StairBlock.HALF, Half.TOP));
               }
            }
         }
         for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -5; dz <= 5; dz++) {
               boolean edge = Math.abs(dx) == 4 || Math.abs(dz) == 5;
               if (edge) {
                  if (Math.abs(dx) + Math.abs(dz) < 8) {
                     c.set(at + dx, 10, z + dz, top(Blocks.WAXED_EXPOSED_CUT_COPPER_SLAB));
                  }
               } else {
                  boolean shaft = Math.abs(dx) <= 1 && Math.abs(dz) <= 1;
                  if (!shaft) {
                     c.set(at + dx, 10, z + dz, Sculpt.BLACK);
                  }
                  if (Math.abs(dx) <= 2 && Math.abs(dz) <= 3 && !shaft) {
                     c.set(at + dx, 11, z + dz, Math.abs(dx) == 2 || Math.abs(dz) == 3 ? Blocks.WAXED_OXIDIZED_CUT_COPPER : Blocks.POLISHED_BLACKSTONE);
                  }
               }
            }
         }
      }
   }

   /** Where one belt turns into the next, shut in; the furnace the first comes out of. */
   private void turns(FloorCanvas c) {
      this.box(c, 48, -3, 53, 23, new int[] {20, 0});
      this.box(c, -53, -23, -48, 3, new int[] {0, -20});
      // the billet furnace
      for (int x = -53; x <= -48; x++) {
         for (int z = 15; z <= 25; z++) {
            int d = Math.abs(z - 20);
            for (int y = 0; y <= 8 - Math.max(0, d - 2); y++) {
               boolean mouth = d <= 2 && y < 4;
               if (!mouth) {
                  c.set(x, y, z, y == 5 ? Sculpt.OLDBRASS : (d & 1) == 0 ? Sculpt.BLACK : Sculpt.DEEP);
               } else if (x < -50) {
                  c.set(x, y, z, x == -51 ? Blocks.SHROOMLIGHT : Blocks.MAGMA_BLOCK);
               } else if (x == -48) {
                  // the curtain is drawn; nobody goes through it
                  c.set(x, y, z, Sculpt.WALL);
               }
            }
         }
      }
      for (int y = 9; y < 32; y++) {
         // its flue
         for (int z = 19; z <= 21; z++) {
            c.set(-52, y, z, y % 6 == 0 ? Sculpt.OLDBRASS : Sculpt.BLACK);
         }
      }
      // the end of the third belt: the heap lies on it
      for (int x = 40; x <= 50; x++) {
         for (int z = -24; z <= -16; z++) {
            int high = 4 - (int)(Math.hypot((x - 45) / 1.4, z + 20) * 0.9);
            for (int y = 0; y <= Math.max(0, high); y++) {
               c.set(x, y, z, Sculpt.WALL);
            }
         }
      }
   }

   private void box(FloorCanvas c, int x0, int z0, int x1, int z1, int[] mouths) {
      int face = x0 > 0 ? x0 : x1;
      for (int x = x0; x <= x1; x++) {
         for (int z = z0; z <= z1; z++) {
            boolean shell = x == face || z == z0 || z == z1;
            for (int y = 0; y <= 5; y++) {
               if (!shell && y < 5) {
                  continue;
               }
               boolean mouth = false;
               for (int m : mouths) {
                  mouth |= x == face && Math.abs(z - m) <= 2 && y < 3;
               }
               boolean grate = x == face && y > 0 && y < 4 && Math.floorMod(z, 5) != 2;
               if (mouth) {
                  c.set(x, y, z, Sculpt.WALL);
                  c.set(x0 > 0 ? x + 2 : x - 2, y, z, Blocks.BLACK_CONCRETE);
               } else {
                  c.set(x, y, z, y == 5 ? Blocks.WAXED_OXIDIZED_CUT_COPPER.defaultBlockState() : grate ? Blocks.WAXED_EXPOSED_COPPER_GRATE.defaultBlockState()
                     : Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState());
                  if (grate) {
                     c.set(x0 > 0 ? x + 3 : x - 3, y, z, Blocks.BLACK_CONCRETE);
                  }
               }
            }
         }
      }
   }

   private void dock(FloorCanvas c) {
      for (int x = -16; x <= 16; x++) {
         for (int z = 36; z <= 53; z++) {
            boolean rim = z == 36 || Math.abs(x) == 16;
            c.set(x, 3, z, Math.abs(x) <= 2 && z < 52 ? Sculpt.RED : rim ? Sculpt.BLACK : Sculpt.OAK);
            if (rim) {
               for (int y = 0; y < 3; y++) {
                  c.set(x, y, z, y == 0 ? Sculpt.BLACK : Math.floorMod(x + z, 4) == 0 ? Sculpt.OLDBRASS : Sculpt.DEEP);
               }
            }
            boolean gallery = x == 16 && z >= 42 && z <= 46;
            if (rim && Math.abs(x) > 5 && !gallery) {
               boolean post = Math.floorMod(x + z, 5) == 0;
               c.set(x, 4, z, post ? Blocks.POLISHED_BLACKSTONE_BRICK_WALL : Blocks.IRON_BARS);
               if (post) {
                  c.set(x, 5, z, Blocks.LANTERN);
               }
            }
         }
      }
      for (int x = -6; x <= 6; x++) {
         for (int k = 0; k < 3; k++) {
            int z = 35 - k, y = 2 - k;
            if (Math.abs(x) == 6) {
               for (int h = 0; h <= y + 1; h++) {
                  c.set(x, h, z, Sculpt.BLACK);
               }
               continue;
            }
            c.set(x, y, z, stair(Math.abs(x) <= 2 ? Blocks.RED_NETHER_BRICK_STAIRS : Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS, Direction.SOUTH));
            for (int h = 0; h < y; h++) {
               c.set(x, h, z, Sculpt.BLACK);
            }
         }
      }
      // crates stand here, drawn: they can be leaned on
      for (int[] at : Floor03Shapes.CRATES) {
         for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
               for (int y = 0; y < at[3]; y++) {
                  if (c.empty(at[0] + dx, at[1] + y, at[2] + dz)) {
                     c.set(at[0] + dx, at[1] + y, at[2] + dz, Sculpt.WALL);
                  }
               }
            }
         }
      }
   }

   private void catwalk(FloorCanvas c) {
      BlockState grate = Blocks.WAXED_EXPOSED_COPPER_GRATE.defaultBlockState();
      // from the dock east, and up
      for (int z = 42; z <= 46; z++) {
         boolean rail = z == 42 || z == 46;
         for (int x = 17; x <= 48; x++) {
            int y = x < 26 ? 3 : x < 32 ? x - 22 : 9;
            if (x >= 26 && x < 32) {
               c.set(x, y, z, stair(Blocks.WAXED_EXPOSED_CUT_COPPER_STAIRS, Direction.EAST));
               c.set(x, y - 1, z, Sculpt.OAK);
            } else {
               c.set(x, y, z, Sculpt.OAK);
               if (!rail) {
                  c.set(x, y, z, grate);
               }
            }
            if (rail && !(z == 42 && x > 43)) {
               c.set(x, y + 1, z, Blocks.IRON_BARS);
            }
         }
      }
      for (int z = -30; z <= 41; z++) {
         boolean stairs = false;
         for (int s : new int[] {10, -10, -26}) {
            stairs |= Math.abs(z - s) <= 1;
         }
         for (int x = 44; x <= 48; x++) {
            boolean rail = x == 44 || x == 48;
            c.set(x, 9, z, rail ? Blocks.DARK_OAK_PLANKS.defaultBlockState() : grate);
            if (x == 48 || x == 44 && !stairs || z == -30) {
               c.set(x, 10, z, Blocks.IRON_BARS);
            }
         }
         if (Math.floorMod(z, 11) == 0) {
            // brackets from the wall's piers
            for (int x = 49; x <= 52; x++) {
               c.set(x, 9, z, Sculpt.OAK);
               if (x > 50) {
                  c.set(x, 8, z, Sculpt.OLDBRASS);
               }
            }
         }
      }
      c.fill(48, 9, 42, 48, 9, 46, Blocks.DARK_OAK_PLANKS);
      c.fill(48, 10, 42, 48, 10, 46, Blocks.IRON_BARS);
      for (int z : new int[] {10, -10, -26}) {
         for (int k = 0; k < 10; k++) {
            int x = 43 - k, y = 9 - k;
            for (int dz = -1; dz <= 1; dz++) {
               c.set(x, y, z + dz, stair(Blocks.WAXED_EXPOSED_CUT_COPPER_STAIRS, Direction.EAST));
               if (y > 0 && dz != 0) {
                  c.set(x, y - 1, z + dz, Sculpt.OAK);
               }
            }
         }
         // two posts carry it
         for (int y = 0; y < 5; y++) {
            for (int side = -1; side <= 1; side += 2) {
               c.put(40, y, z + side, Blocks.DARK_OAK_FENCE);
            }
         }
      }
   }

   /** The fitting bay: the steps of the great dummy, and tool stores in the west wall. */
   private void bay(FloorCanvas c) {
      for (int x = -8; x <= 8; x++) {
         for (int z = -8; z <= 8; z++) {
            double d = Math.hypot(x, z);
            if (d < 8.3) {
               c.set(x, 0, FORM_Z + z, d > 7.2 ? Sculpt.OLDBRASS : Sculpt.BLACK);
            }
            if (d < 6.3) {
               c.set(x, 1, FORM_Z + z, d > 5.2 ? Sculpt.OLDBRASS : d < 2.0 ? Sculpt.OAK : Sculpt.PALE);
            }
            if (d < 1.6) {
               for (int y = 2; y < 6; y++) {
                  c.set(x, y, FORM_Z + z, Sculpt.WALL);
               }
            }
         }
      }
      for (int z : new int[] {10, -34}) {
         for (int x = -53; x <= -47; x++) {
            for (int side = -4; side <= 4; side += 8) {
               for (int y = 0; y < 5; y++) {
                  c.set(x, y, z + side, y == 4 || x == -47 ? Sculpt.OLDBRASS : Sculpt.SPRUCE);
               }
            }
            for (int dz = -4; dz <= 4; dz++) {
               c.set(x, 5, z + dz, top(Blocks.DARK_OAK_SLAB));
            }
         }
         c.set(-50, 4, z, Blocks.LANTERN.defaultBlockState().setValue(net.minecraft.world.level.block.LanternBlock.HANGING, true));
         c.set(-50, 5, z, Sculpt.OAK);
      }
   }

   private void fittings(FloorCanvas c) {
      for (int[] bench : BENCHES) {
         for (int dx = -1; dx <= 1; dx++) {
            c.set(bench[0] + dx, 0, bench[1], Sculpt.WALL);
         }
      }
      for (int i = 0; i < 5; i++) {
         for (int y = 0; y < 4; y++) {
            c.set(Floor03Shapes.STATIONS[i], y, -24, Sculpt.WALL);
         }
      }
      for (int[] rack : Floor03Shapes.RACKS) {
         for (int dx = -2; dx <= 2; dx++) {
            c.set(rack[0] + dx, 0, rack[1], Sculpt.WALL);
            c.set(rack[0] + dx, 1, rack[1], Sculpt.WALL);
         }
      }
   }

   private void lights(FloorCanvas c) {
      for (int[] at : LAMPS) {
         if (c.empty(at[0], 12, at[1])) {
            c.set(at[0], 12, at[1], lamp(15));
         }
      }
      for (int x = -48; x <= 48; x += 12) {
         for (int z : new int[] {31, 10, -10, -30, -46}) {
            if (c.empty(x, 5, z)) {
               c.set(x, 5, z, lamp(z == -46 ? 10 : 12));
            }
         }
      }
      // the steel is hot: its own light goes along every belt
      for (int b = 0; b < 3; b++) {
         for (int x = -44; x <= 44; x += 8) {
            if (c.empty(x, 1, Floor03Belts.Z[b])) {
               c.set(x, 1, Floor03Belts.Z[b], lamp(b == 0 ? 9 : 7));
            }
         }
         for (int at : Floor03Belts.PRESSES[b]) {
            for (int side = -6; side <= 6; side += 12) {
               if (c.empty(at, 4, Floor03Belts.Z[b] + side)) {
                  c.set(at, 4, Floor03Belts.Z[b] + side, lamp(12));
               }
            }
         }
      }
      // the dock and the foot of its stair, the great dummy from below, the far walls
      for (int x = -12; x <= 12; x += 12) {
         c.set(x, 9, 44, lamp(13));
      }
      c.set(0, 3, 31, lamp(12));
      for (int side = -1; side <= 1; side += 2) {
         c.set(side * 9, 4, -37, lamp(13));
         c.set(side * 11, 16, -38, lamp(14));
         c.set(side * 13, 26, -40, lamp(13));
         for (int z = -44; z <= 44; z += 22) {
            for (int y = 14; y <= 26; y += 12) {
               if (c.empty(side * 48, y, z)) {
                  c.set(side * 48, y, z, lamp(11));
               }
            }
         }
      }
      c.set(0, 20, -36, lamp(13));
      // under the roof, so that its frame is seen
      for (int x = -44; x <= 44; x += 22) {
         for (int z = -44; z <= 46; z += 18) {
            if (c.empty(x, 29, z)) {
               c.set(x, 29, z, lamp(10));
            }
         }
      }
   }

   // ---------------------------------------------------------------- shapes, creatures, the fight

   @Override
   public List<String> shapes() {
      return List.of("hall", "caliper", "journeyman", "walkingpress", "rivet", "grip");
   }

   @Override
   protected void shape(String name, SculptProps s) {
      Floor03Shapes.make(name, s);
   }

   @Override
   protected void register() {
      caliper = FloorMob.type(3, "caliper", Floor03Mob.Caliper::new, 0.8F, 2.2F);
      journeyman = FloorMob.type(3, "journeyman", Floor03Mob.Journeyman::new, 0.9F, 2.7F);
      press = FloorMob.type(3, "press", Floor03Mob.WalkingPress::new, 2.6F, 4.2F);
      NeoForge.EVENT_BUS.addListener(PlayerTickEvent.Pre.class, Floor03Belts::carry);
   }

   @Override
   protected void attributes(EntityAttributeCreationEvent event) {
      event.put(caliper.get(), FloorMob.stats(0.5, 1.0, 0.33).build());
      event.put(journeyman.get(), FloorMob.stats(1.0, 1.0, 0.24).build());
      event.put(press.get(), FloorMob.stats(2.5, 1.0, 0.19).add(net.minecraft.world.entity.ai.attributes.Attributes.KNOCKBACK_RESISTANCE, 1.0).build());
   }

   @Override
   public int enemies() {
      return 14;
   }

   @Override
   protected void begin(FloorStage stage) {
      this.works = new Floor03Works(stage);
      this.works.begin();
   }

   @Override
   protected void tick(FloorStage stage) {
      if (this.works != null && this.works.stage == stage) {
         this.works.tick();
      }
   }

   @Override
   protected void won(FloorStage stage) {
      if (this.works != null && this.works.stage == stage) {
         this.works.stop();
      }
   }

   /** The works of the fight this creature is in, or null. */
   static Floor03Works works(FloorStage stage) {
      return FloorPlan.of(3) instanceof Floor03 plan && plan.works != null && plan.works.stage == stage ? plan.works : null;
   }

   @Override
   public List<View> views() {
      List<View> all = new ArrayList<>();
      all.add(new View("lift", 0, 4.5, 46, 180, -4));
      all.add(new View("dock", 9, 6.5, 40, 165, 6));
      all.add(new View("belt-one", 6, 1.5, 28, 195, 6));
      all.add(new View("press-blow", -24, 2.0, 7, 180, -2));
      all.add(new View("lane-b", -44, 2.5, 10, -90, 2));
      all.add(new View("lane-c", 32, 2.5, -10, 90, 0));
      all.add(new View("furnace", -36, 2.0, 26, 115, 0));
      all.add(new View("form", 6, 1.5, -26, 162, -32));
      all.add(new View("form-far", 14, 6.0, -8, 165, -10));
      all.add(new View("heap", 30, 3.0, -13, -115, 8));
      all.add(new View("stations", 6, 3.0, -31, 45, 4));
      all.add(new View("catwalk", 46, 11.0, 34, 140, 18));
      all.add(new View("high", -40, 26.0, 40, 218, 32));
      all.add(new View("caliper-prick", -40, 0.5, -31, -90, 2, 12, "caliper", Floor03Mob.Caliper.PRICK));
      all.add(new View("caliper-span", -40, 0.5, -31, -90, 2, 16, "caliper", Floor03Mob.Caliper.SPAN));
      all.add(new View("journeyman-hammer", -40, 0.5, -31, -90, 2, 14, "journeyman", Floor03Mob.Journeyman.HAMMER));
      all.add(new View("journeyman-rivet", -40, 0.5, -31, -90, 2, 20, "journeyman", Floor03Mob.Journeyman.RIVET));
      all.add(new View("journeyman-asleep", -9, 0.8, 31, 130, 6));
      all.add(new View("press-stamp", -40, 1.0, -31, -90, -4, 24, "press", Floor03Mob.WalkingPress.STAMP));
      all.add(new View("press-stuck", -40, 1.0, -31, -90, -4, 38, "press", Floor03Mob.WalkingPress.STAMP));
      all.add(new View("press-shunt", -40, 1.0, -31, -90, -4, 20, "press", Floor03Mob.WalkingPress.SHUNT));
      all.add(new View("caliper-cut", -40, 0.5, -31, -90, 2, 20, "caliper", Floor03Mob.Caliper.CUT));
      all.add(new View("caliper-spring", -40, 0.5, -31, -90, 2, 5, "caliper", Floor03Mob.Caliper.SPRING));
      all.add(new View("journeyman-cast", -40, 0.5, -31, -90, 2, 14, "journeyman", Floor03Mob.Journeyman.CAST));
      all.add(new View("press-clamp", -40, 1.0, -31, -90, -4, 20, "press", Floor03Mob.WalkingPress.CLAMP));
      all.add(new View("press-hop", -40, 1.0, -31, -90, -4, 27, "press", Floor03Mob.WalkingPress.HOP));
      // the last, since from then on the floor is awake: the arm opens its hand
      all.add(new View("moment-open", 28, 1.2, -14, 170, 4, 62, null, -1));
      all.add(new View("moment-point", 24, 2.5, -12, 195, -4, 60, null, -1));
      return all;
   }
}
