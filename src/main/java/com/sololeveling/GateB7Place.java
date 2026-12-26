package com.sololeveling;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;

/** The boat of the Long Odds, block by block: river, raft, two decks and the round hall (docs/gates/b7-long-odds.md, section 3). */
final class GateB7Place {
   /** Half the room, the hall's middle, its inner radius, the table's, the hub's, and the outer edge of the red and black. */
   static final int HALF = 63, CZ = -36;
   static final double HALL = 17.0, TABLE = 15.0, HUB = 3.0, FIELDS = 13.4;
   /** Where feet are on the upper deck, half the house's width, half the hull's. */
   static final int UP = 8, HOUSE = 17, HULL = 23;
   /** The great wheel's axle: its height, place and radius. */
   static final double AXLE = 3.4, WZ = 38.6, WHEEL = 8.2;
   /** How many red and black fields the table has. */
   static final int SECTORS = 12;

   private static final GateB7Place[] BOTH = {new GateB7Place(0), new GateB7Place(1)};

   static GateB7Place of(int arrangement) {
      return BOTH[arrangement & 1];
   }

   final int arrangement;
   /** The side the gangway is on, -1 west: the outer stair is on the same side in the second arrangement, bar and boat on the other. */
   final int side;
   /** Round things that stand in the way: x, feet, z, radius. */
   final List<double[]> solids = new ArrayList<>();
   final List<double[]> tables = new ArrayList<>(), machines = new ArrayList<>();

   private GateB7Place(int arrangement) {
      this.arrangement = arrangement;
      this.side = arrangement == 0 ? -1 : 1;
      this.tables.add(new double[] {-6.5, 19.0});
      this.tables.add(new double[] {6.5, 19.0});
      this.tables.add(new double[] {this.side * 11.2, 16.0});
      this.tables.add(new double[] {this.side * 11.4, 9.5});
      for (double[] t : this.tables) {
         this.solids.add(new double[] {t[0], 0, t[1], 1.6});
      }
      for (int row = -1; row <= 1; row += 2) {
         for (int i = 0; i < 6; i++) {
            // two rows back to back on each side of the aisle
            double z = -14 + i * 2;
            this.machines.add(new double[] {row * 7, z, 90 * row});
            this.machines.add(new double[] {row * 8, z, -90 * row});
            this.solids.add(new double[] {row * 7.5, 0, z, 1.2});
         }
      }
   }

   // ---------------------------------------------------------------- where is what

   /** Half the hull's width at this place along it; below 0 there is no hull. */
   static double hull(double z) {
      if (z > 29.5 || z < -61) {
         return -1;
      }
      double q = (-34 - z) / 27.0;
      return q <= 0 ? HULL + 0.4 : (HULL + 0.4) * Math.sqrt(Math.max(0, 1 - q * q));
   }

   static double out(double x, double z) {
      return Math.hypot(x, z - CZ);
   }

   static boolean hall(double x, double z) {
      return out(x, z) < HALL - 0.2;
   }

   /** Which field of the table this is: 0 red, 1 black, -1 off the colours (hub, edge, anywhere else). */
   static int colour(double x, double z) {
      double d = out(x, z);
      return d < HUB || d > FIELDS ? -1 : sector(x, z) & 1;
   }

   static int sector(double x, double z) {
      double a = Math.toDegrees(Math.atan2(x, -(z - CZ))) + 360.0;
      return (int)(a / (360.0 / SECTORS)) % SECTORS;
   }

   /** The middle of a field, so far from the hub, in degrees clockwise from the north. */
   static double middle(int sector) {
      return (sector + 0.5) * 360.0 / SECTORS;
   }

   /** The door between the second fight and the hall: x, z, half its width along x and along z. */
   double[] door() {
      return this.arrangement == 0 ? new double[] {0, -19, 2, 0} : new double[] {18 * this.side, CZ, 0, 2};
   }

   /** Room for a body here: inside the boat, on its deck, away from what stands there. */
   boolean fits(double x, double y, double z, double half) {
      if (hall(x, z)) {
         return out(x, z) < HALL - 1.2 - half;
      }
      boolean upper = y > 4;
      if (z > 2.5) {
         if (Math.abs(x) > HOUSE - 1.2 - half || z > 23.4 - half || z < 3.2 + half) {
            return false;
         }
         if (upper) {
            return Math.abs(x) > 13.4 + half || z < 5.6 - half;
         }
         if (z < 15.2 + half && Math.abs(x) > 5.0 - half && Math.abs(x) < 10.0 + half || -this.side * x > 10.2 - half && z > 7.2 - half && z < 19.8 + half) {
            return false;
         }
      } else {
         if (Math.abs(x) > HOUSE - 1.2 - half || z > 0.8 - half || z < -17.4 + half) {
            return false;
         }
         if (upper && (Math.abs(x) < 2.8 + half && z < -3 + half && z > -14 - half || z < -15 + half && Math.abs(x) > 4)) {
            return false;
         }
      }
      for (double[] s : this.solids) {
         if (Math.abs(s[1] - y) < 3 && Math.hypot(s[0] - x, s[2] - z) < s[3] + half) {
            return false;
         }
      }
      return true;
   }

   // ---------------------------------------------------------------- building it

   private static BlockState stair(Block block, Direction up) {
      return block.defaultBlockState().setValue(StairBlock.FACING, up);
   }

   private static BlockState top(Block slab) {
      return slab.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.TOP);
   }

   private static BlockState along(Block log, Direction.Axis axis) {
      return log.defaultBlockState().setValue(RotatedPillarBlock.AXIS, axis);
   }

   private static final BlockState HUNG = Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true);

   void build(FloorCanvas c) {
      this.river(c);
      this.hullAndDeck(c);
      this.house(c);
      this.saloon(c);
      this.arcade(c);
      this.cabinets(c);
      this.galleries(c);
      this.hall(c);
      this.roofs(c);
      this.raft(c);
   }

   private void river(FloorCanvas c) {
      for (int x = -HALF; x <= HALF; x++) {
         for (int z = -HALF; z <= HALF; z++) {
            c.set(x, -7, z, Blocks.BLACK_CONCRETE);
            if (Math.abs(x) == HALF || Math.abs(z) == HALF) {
               c.set(x, -6, z, Sculpt.WALL);
            } else if (Math.abs(x) >= hull(z)) {
               c.set(x, -6, z, Blocks.WATER);
            } else {
               c.set(x, -6, z, Blocks.DARK_OAK_PLANKS);
            }
         }
      }
   }

   private static boolean edge(int x, int z) {
      return Math.abs(x) < hull(z) && (Math.abs(x) + 1 >= hull(z) || Math.abs(x) >= hull(z + 1) || Math.abs(x) >= hull(z - 1));
   }

   private void hullAndDeck(FloorCanvas c) {
      for (int z = -61; z <= 29; z++) {
         for (int x = -HULL; x <= HULL; x++) {
            if (Math.abs(x) >= hull(z)) {
               continue;
            }
            boolean edge = edge(x, z);
            c.set(x, -1, z, edge ? Blocks.STRIPPED_DARK_OAK_WOOD.defaultBlockState() : Math.floorMod(x, 6) == 0 ? Blocks.STRIPPED_SPRUCE_WOOD.defaultBlockState() : Blocks.SPRUCE_PLANKS.defaultBlockState());
            if (edge) {
               for (int y = -5; y <= -2; y++) {
                  c.set(x, y, z, y == -3 ? Blocks.MANGROVE_PLANKS : y == -2 ? Blocks.BIRCH_PLANKS : Blocks.DARK_OAK_PLANKS);
               }
               boolean plank = z == 29 && this.side * x >= 14 && this.side * x <= 17;
               if (!plank) {
                  c.set(x, 0, z, Math.floorMod(x + z, 5) == 0 ? Blocks.STRIPPED_BIRCH_LOG : Blocks.BIRCH_FENCE);
               }
            }
         }
      }
      // the bow: a bitt, coils and a flagstaff
      c.fill(0, 0, -58, 0, 7, -58, Blocks.STRIPPED_DARK_OAK_LOG);
      c.set(0, 8, -58, Blocks.LANTERN);
      c.set(-3, 0, -56, Blocks.BARREL);
      c.set(3, 0, -56, Blocks.DARK_OAK_LOG);
      c.set(3, 1, -56, HUNG.setValue(LanternBlock.HANGING, false));
   }

   /** A wall of clapboard with tall lit windows, two storeys; {@code along} counts from corner to corner. */
   private static BlockState wall(int along, int y, boolean windows) {
      if (y == 7 || y == 14) {
         return Blocks.MANGROVE_PLANKS.defaultBlockState();
      }
      int k = Math.floorMod(along, 5), h = y < 7 ? y : y - 8;
      if (k == 0) {
         return Blocks.STRIPPED_BIRCH_LOG.defaultBlockState();
      }
      if (windows && (k == 2 || k == 3) && h >= 1 && h <= 4) {
         return Blocks.ORANGE_STAINED_GLASS.defaultBlockState();
      }
      if (windows && (k == 2 || k == 3) && h == 5) {
         return Blocks.MANGROVE_PLANKS.defaultBlockState();
      }
      return h == 0 ? Blocks.DARK_OAK_PLANKS.defaultBlockState() : Blocks.BIRCH_PLANKS.defaultBlockState();
   }

   private void house(FloorCanvas c) {
      for (int y = 0; y <= 14; y++) {
         for (int z = -19; z <= 24; z++) {
            for (int s = -1; s <= 1; s += 2) {
               c.set(s * HOUSE, y, z, wall(z + 21, y, true));
            }
         }
         for (int x = -16; x <= 16; x++) {
            c.set(x, y, 24, wall(x + 20, y, Math.abs(x) > 4));
            c.set(x, y, 2, wall(x + 20, y, false));
            c.set(x, y, -19, wall(x + 20, y, false));
         }
      }
      // floors: parquet below, boards above
      for (int x = -16; x <= 16; x++) {
         for (int z = -18; z <= 23; z++) {
            boolean aisle = Math.abs(x) <= 2;
            c.set(x, -1, z, Math.floorMod(x + z, 2) == 0 ? Blocks.SPRUCE_PLANKS : Blocks.STRIPPED_SPRUCE_WOOD);
            if (z == 2) {
               continue;
            }
            if (aisle) {
               c.set(x, -1, z, Math.abs(x) == 2 ? Blocks.YELLOW_TERRACOTTA : Blocks.RED_WOOL);
            }
            boolean floor = z < 2 || Math.abs(x) >= 13 || z <= 6 || z >= 21 && Math.abs(x) >= 5;
            if (floor) {
               boolean rim = z > 2 && (Math.abs(x) == 13 && z >= 6 && z <= 21 || z == 6 && Math.abs(x) <= 13 || z == 21);
               c.set(x, 7, z, rim ? Blocks.MANGROVE_PLANKS.defaultBlockState() : Math.floorMod(x, 4) == 0 ? Blocks.STRIPPED_DARK_OAK_WOOD.defaultBlockState() : Blocks.DARK_OAK_PLANKS.defaultBlockState());
            }
            c.set(x, 14, z, Math.floorMod(x, 8) == 4 && Math.floorMod(z, 7) == 3 ? Blocks.OCHRE_FROGLIGHT : Math.floorMod(x, 8) == 4 || Math.floorMod(z, 7) == 3 ? Blocks.STRIPPED_DARK_OAK_WOOD : Blocks.BIRCH_PLANKS);
            if (z < 2 && Math.floorMod(x, 8) == 4 && Math.floorMod(z, 7) == 3) {
               c.set(x, 7, z, Blocks.OCHRE_FROGLIGHT);
            }
         }
      }
      // doors: in from the after deck, on under the balcony, on above it
      door(c, 24, 0, 6);
      door(c, 2, 0, 6);
      door(c, 2, UP, UP + 4);
      if (this.arrangement == 0) {
         door(c, -19, 0, 6);
      }
      for (int s = -1; s <= 1; s += 2) {
         // to the gallery
         c.clear(s * HOUSE, UP, -11, s * HOUSE, UP + 3, -8);
         for (int y = UP; y <= UP + 4; y++) {
            c.set(s * HOUSE, y, -12, Blocks.STRIPPED_MANGROVE_LOG);
            c.set(s * HOUSE, y, -7, Blocks.STRIPPED_MANGROVE_LOG);
         }
         c.fill(s * HOUSE, UP + 4, -11, s * HOUSE, UP + 4, -8, along(Blocks.STRIPPED_MANGROVE_LOG, Direction.Axis.Z));
      }
   }

   private static void door(FloorCanvas c, int z, int from, int to) {
      for (int y = from; y <= to; y++) {
         c.set(-3, y, z, Blocks.STRIPPED_MANGROVE_LOG);
         c.set(3, y, z, Blocks.STRIPPED_MANGROVE_LOG);
      }
      c.clear(-2, from, z, 2, to, z);
      if (to == UP + 4) {
         c.fill(-3, to + 1, z, 3, to + 1, z, along(Blocks.STRIPPED_MANGROVE_LOG, Direction.Axis.X));
      }
   }

   // ---------------------------------------------------------------- the saloon

   private void saloon(FloorCanvas c) {
      for (int s = -1; s <= 1; s += 2) {
         // two flights up to the balcony
         for (int i = 0; i < 8; i++) {
            for (int x = 6; x <= 9; x++) {
               c.set(s * x, i, 14 - i, stair(x == 6 || x == 9 ? Blocks.MANGROVE_STAIRS : Blocks.DARK_OAK_STAIRS, Direction.NORTH));
               for (int y = 0; y < i; y++) {
                  c.set(s * x, y, 14 - i, y == i - 1 ? Blocks.MANGROVE_PLANKS : Blocks.DARK_OAK_PLANKS);
               }
            }
            if (i > 0) {
               c.set(s * 5, i, 14 - i, Blocks.DARK_OAK_FENCE);
               c.set(s * 5, i - 1, 14 - i, Blocks.DARK_OAK_FENCE);
               c.set(s * 10, i, 14 - i, Blocks.DARK_OAK_FENCE);
               c.set(s * 10, i - 1, 14 - i, Blocks.DARK_OAK_FENCE);
            }
         }
         c.fill(s * 5, 0, 14, s * 5, 1, 14, Blocks.STRIPPED_MANGROVE_LOG);
         c.fill(s * 10, 0, 14, s * 10, 1, 14, Blocks.STRIPPED_MANGROVE_LOG);
         c.set(s * 5, 2, 14, Blocks.LANTERN);
         // rails of the balcony, and what carries it
         for (int z = 7; z <= 20; z++) {
            c.set(s * 13, UP, z, Blocks.DARK_OAK_FENCE);
         }
         for (int z : new int[] {7, 14, 21}) {
            c.fill(s * 13, 0, z, s * 13, 6, z, Blocks.STRIPPED_DARK_OAK_LOG);
            c.fill(s * 13, UP, z, s * 13, 13, z, Blocks.STRIPPED_DARK_OAK_LOG);
            c.set(s * 12, 6, z, stair(Blocks.MANGROVE_STAIRS, s > 0 ? Direction.EAST : Direction.WEST).setValue(StairBlock.HALF, net.minecraft.world.level.block.state.properties.Half.TOP));
         }
         for (int x = 5; x <= 12; x++) {
            c.set(s * x, UP, 21, Blocks.DARK_OAK_FENCE);
            if (x > 9 || x < 6) {
               c.set(s * x, UP, 6, Blocks.DARK_OAK_FENCE);
            }
         }
         // small lamps under the balcony
         for (int z : new int[] {10, 18}) {
            c.set(s * 15, 6, z, HUNG);
            c.set(s * 15, 13, z, HUNG);
         }
      }
      for (int x = -4; x <= 4; x++) {
         c.set(x, UP, 6, Blocks.DARK_OAK_FENCE);
      }
      // the bar, with its glass wall behind
      int b = -this.side;
      for (int z = 8; z <= 19; z++) {
         c.set(b * 12, 0, z, Math.floorMod(z, 4) == 0 ? Blocks.STRIPPED_MANGROVE_LOG : Blocks.DARK_OAK_PLANKS);
         c.set(b * 12, 1, z, Blocks.SPRUCE_SLAB);
         c.set(b * 16, 0, z, Blocks.BARREL.defaultBlockState().setValue(net.minecraft.world.level.block.BarrelBlock.FACING, b > 0 ? Direction.WEST : Direction.EAST));
         c.set(b * 16, 1, z, top(Blocks.DARK_OAK_SLAB));
         c.set(b * 16, 3, z, top(Blocks.DARK_OAK_SLAB));
      }
      c.fill(b * 13, 0, 8, b * 14, 0, 8, Blocks.DARK_OAK_PLANKS);
      c.fill(b * 13, 1, 8, b * 14, 1, 8, Blocks.SPRUCE_SLAB);
      c.fill(b * 13, 0, 14, b * 13, 6, 14, Blocks.STRIPPED_DARK_OAK_LOG);
      for (double[] t : this.tables) {
         this.solid(c, t[0], 0, t[1], 1.25, 1);
      }
      // the piano stands against the other wall
      c.fill(this.side * 15, 0, 19, this.side * 16, 1, 21, Sculpt.WALL);
   }

   private void solid(FloorCanvas c, double x, int y, double z, double r, int high) {
      for (int i = (int)Math.floor(x - r); i <= Math.ceil(x + r); i++) {
         for (int k = (int)Math.floor(z - r); k <= Math.ceil(z + r); k++) {
            if (Math.hypot(i - x, k - z) <= r) {
               for (int h = 0; h < high; h++) {
                  c.set(i, y + h, k, Sculpt.WALL);
               }
            }
         }
      }
   }

   // ---------------------------------------------------------------- the arcade and the cabinets

   private void arcade(FloorCanvas c) {
      for (double[] m : this.machines) {
         c.fill((int)m[0], 0, (int)m[1], (int)m[0], 1, (int)m[1], Sculpt.WALL);
      }
      for (int s = -1; s <= 1; s += 2) {
         for (int z = -14; z <= -3; z += 11) {
            c.fill(s * 4, 0, z, s * 4, 6, z, Blocks.STRIPPED_MANGROVE_LOG);
         }
         // a runner between the machines and the wall, and a bench along it
         c.fill(s * 11, -1, -16, s * 12, -1, 0, Blocks.DARK_PRISMARINE);
         for (int z = -15; z <= -2; z++) {
            if (Math.floorMod(z, 7) > 2) {
               c.set(s * 16, 0, z, stair(Blocks.MANGROVE_STAIRS, s > 0 ? Direction.EAST : Direction.WEST));
            }
         }
         c.set(s * 16, 0, -17, Blocks.BARREL);
         c.set(s * 16, 0, 1, Blocks.POTTED_FERN);
         c.set(s * 15, 6, -8, HUNG);
      }
   }

   private void cabinets(FloorCanvas c) {
      for (int x = -16; x <= 16; x++) {
         for (int z = -18; z <= 1; z++) {
            if (Math.abs(x) <= 5 && z <= -2 && z >= -15) {
               c.set(x, 7, z, Math.abs(x) == 5 || z == -2 || z == -15 ? Blocks.YELLOW_TERRACOTTA : Blocks.DARK_PRISMARINE);
            }
         }
      }
      // the long table, and its chairs
      for (int z = -13; z <= -4; z++) {
         for (int x = -1; x <= 1; x++) {
            c.set(x, UP, z, x == 0 && (z == -13 || z == -4 || z == -8) ? Blocks.STRIPPED_DARK_OAK_LOG.defaultBlockState() : top(Blocks.DARK_PRISMARINE_SLAB));
         }
         if (Math.floorMod(z, 3) == 1) {
            c.set(-2, UP, z, stair(Blocks.MANGROVE_STAIRS, Direction.WEST));
            c.set(2, UP, z, stair(Blocks.MANGROVE_STAIRS, Direction.EAST));
         }
      }
      for (int s = -1; s <= 1; s += 2) {
         // sofas along the north wall, and screens
         for (int x = 6; x <= 14; x++) {
            c.set(s * x, UP, -18, x % 5 == 0 ? Blocks.BARREL.defaultBlockState() : stair(Blocks.MANGROVE_STAIRS, Direction.NORTH));
         }
         for (int z = 0; z >= -2; z--) {
            c.fill(s * 10, UP, z, s * 10, UP + 2, z, Blocks.DARK_OAK_TRAPDOOR.defaultBlockState().setValue(TrapDoorBlock.OPEN, true).setValue(TrapDoorBlock.FACING, s > 0 ? Direction.EAST : Direction.WEST));
         }
         for (int z : new int[] {-15, -4}) {
            c.set(s * 12, 13, z, HUNG);
         }
         c.set(s * 16, UP, 1, Blocks.POTTED_FERN);
      }
   }

   // ---------------------------------------------------------------- outside

   private void galleries(FloorCanvas c) {
      for (int s = -1; s <= 1; s += 2) {
         boolean flight = this.arrangement == 1 && s == this.side;
         for (int z = -19; z <= 28; z++) {
            for (int x = 18; x <= 22; x++) {
               c.set(s * x, 7, z, x == 22 ? Blocks.STRIPPED_BIRCH_WOOD : Blocks.SPRUCE_PLANKS);
               c.set(s * x, 14, z, x == 22 ? Blocks.MANGROVE_PLANKS.defaultBlockState() : top(Blocks.BIRCH_SLAB));
            }
            c.set(s * 22, UP, z, Blocks.BIRCH_FENCE);
            if (Math.floorMod(z, 6) == 4) {
               c.fill(s * 22, 0, z, s * 22, 6, z, Blocks.STRIPPED_BIRCH_LOG);
               c.fill(s * 22, UP, z, s * 22, 13, z, Blocks.STRIPPED_BIRCH_LOG);
               c.set(s * 21, 6, z, HUNG);
               c.set(s * 21, 13, z, HUNG);
            }
         }
         for (int x = 18; x <= 21; x++) {
            if (!flight) {
               c.set(s * x, UP, -19, Blocks.BIRCH_FENCE);
               continue;
            }
            // the stair outside, down to the hall's side door
            for (int i = 0; i < 8; i++) {
               c.set(s * x, 7 - i, -20 - i, stair(Blocks.SPRUCE_STAIRS, Direction.SOUTH));
               for (int y = Math.max(0, 5 - i); y < 7 - i; y++) {
                  c.set(s * x, y, -20 - i, Blocks.SPRUCE_PLANKS);
               }
            }
         }
         if (flight) {
            for (int i = 0; i < 8; i++) {
               c.set(s * 22, 7 - i, -20 - i, Blocks.BIRCH_PLANKS);
               c.set(s * 22, UP - i, -20 - i, Blocks.BIRCH_FENCE);
            }
         }
      }
      // round the back, over the after deck
      for (int x = -21; x <= 21; x++) {
         for (int z = 25; z <= 28; z++) {
            c.set(x, 7, z, z == 28 ? Blocks.STRIPPED_BIRCH_WOOD : Blocks.SPRUCE_PLANKS);
            c.set(x, 14, z, z == 28 ? Blocks.MANGROVE_PLANKS.defaultBlockState() : top(Blocks.BIRCH_SLAB));
         }
         c.set(x, UP, 28, Blocks.BIRCH_FENCE);
         if (Math.floorMod(x, 7) == 0) {
            c.fill(x, UP, 28, x, 13, 28, Blocks.STRIPPED_BIRCH_LOG);
            c.set(x, 13, 27, HUNG);
            if (Math.abs(x) != 14) {
               c.fill(x, 0, 28, x, 6, 28, Blocks.STRIPPED_BIRCH_LOG);
               c.set(x, 6, 27, HUNG);
            }
         }
      }
   }

   private void roofs(FloorCanvas c) {
      // a third small storey, and the pilot's house on it: nobody goes there
      box(c, -10, 15, -15, 10, 18, 12, 5);
      box(c, -4, 20, -13, 4, 23, -6, 4);
      for (int x = -11; x <= 11; x++) {
         for (int z = -16; z <= 13; z++) {
            boolean rim = Math.abs(x) == 11 || z == -16 || z == 13;
            c.set(x, 19, z, rim ? Blocks.MANGROVE_SLAB : Blocks.BIRCH_PLANKS);
         }
      }
      for (int x = -5; x <= 5; x++) {
         for (int z = -14; z <= -5; z++) {
            c.set(x, 24, z, Math.abs(x) == 5 || z == -14 || z == -5 ? Blocks.MANGROVE_SLAB : Blocks.MANGROVE_PLANKS);
         }
      }
      // two chimneys
      for (int s = -1; s <= 1; s += 2) {
         for (int y = 15; y <= 35; y++) {
            for (int x = -2; x <= 2; x++) {
               for (int z = -2; z <= 2; z++) {
                  double d = Math.hypot(x, z);
                  if (d <= 2.3 && d > 1.2) {
                     c.set(s * 13 + x, y, -4 + z, y == 22 || y == 29 || y == 35 ? Blocks.POLISHED_BLACKSTONE : Blocks.POLISHED_DEEPSLATE);
                  }
               }
            }
         }
      }
   }

   private static void box(FloorCanvas c, int x0, int y0, int z0, int x1, int y1, int z1, int step) {
      for (int x = x0; x <= x1; x++) {
         for (int z = z0; z <= z1; z++) {
            if (x != x0 && x != x1 && z != z0 && z != z1) {
               continue;
            }
            int k = Math.floorMod(x == x0 || x == x1 ? z - z0 : x - x0, step);
            for (int y = y0; y <= y1; y++) {
               c.set(x, y, z, k == 0 ? Blocks.STRIPPED_BIRCH_LOG : k != 1 && y > y0 && y < y1 ? Blocks.ORANGE_STAINED_GLASS : Blocks.BIRCH_PLANKS);
            }
         }
      }
      // somebody has left the light on
      c.fill((x0 + x1) / 2 - 2, y0, (z0 + z1) / 2 - 2, (x0 + x1) / 2 + 2, y0, (z0 + z1) / 2 + 2, Blocks.OCHRE_FROGLIGHT);
      c.set((x0 + x1) / 2, y0 + 1, z0 + 2, Blocks.OCHRE_FROGLIGHT);
      c.set((x0 + x1) / 2, y0 + 1, z1 - 2, Blocks.OCHRE_FROGLIGHT);
   }

   private void raft(FloorCanvas c) {
      for (int x = -8; x <= 8; x++) {
         for (int z = 52; z <= 62; z++) {
            boolean rim = Math.abs(x) == 8 || z == 52 || z == 62;
            c.set(x, -1, z, rim ? Blocks.STRIPPED_DARK_OAK_WOOD : Math.floorMod(z, 2) == 0 ? Blocks.SPRUCE_PLANKS : Blocks.STRIPPED_SPRUCE_WOOD);
            c.set(x, -2, z, rim ? Blocks.DARK_OAK_PLANKS : Blocks.SPRUCE_PLANKS);
            if (rim && Math.floorMod(x + z, 4) == 0) {
               c.fill(x, -5, z, x, -3, z, Blocks.DARK_OAK_LOG);
            }
            boolean way = this.side * x == 8 && z >= 53 && z <= 56;
            if (rim && !way) {
               c.set(x, 0, z, Blocks.DARK_OAK_FENCE);
            }
         }
      }
      for (int s = -1; s <= 1; s += 2) {
         for (int z = 52; z <= 62; z += 10) {
            c.fill(s * 8, 0, z, s * 8, 1, z, Blocks.STRIPPED_DARK_OAK_LOG);
            c.set(s * 8, 2, z, Blocks.LANTERN);
         }
      }
      c.set(-this.side * 6, 0, 60, Blocks.BARREL);
      c.set(-this.side * 6, 0, 61, Blocks.BARREL);
      c.set(-this.side * 5, 0, 61, Blocks.BARREL);
      c.set(-this.side * 6, 1, 61, Blocks.POTTED_FERN);
      // the gangway: across from the raft, then along the great wheel to the after deck
      for (int x = 9; x <= 17; x++) {
         for (int z = 53; z <= 56; z++) {
            this.plank(c, x, z, z == 53 && x < 14 || z == 56 || x == 17, z);
         }
      }
      for (int z = 30; z <= 52; z++) {
         for (int x = 14; x <= 17; x++) {
            this.plank(c, x, z, x == 14 || x == 17, x);
         }
      }
      // it hangs from posts with lamps
      for (int z = 32; z <= 53; z += 7) {
         c.fill(this.side * 18, -5, z, this.side * 18, 2, z, Blocks.STRIPPED_DARK_OAK_LOG);
         c.set(this.side * 18, 3, z, Blocks.LANTERN);
      }
   }

   private void plank(FloorCanvas c, int x, int z, boolean rail, int grain) {
      c.set(this.side * x, -1, z, Math.floorMod(grain, 2) == 0 ? Blocks.SPRUCE_PLANKS : Blocks.STRIPPED_SPRUCE_WOOD);
      if (rail) {
         c.set(this.side * x, 0, z, Blocks.SPRUCE_FENCE);
      }
   }

   // ---------------------------------------------------------------- the hall

   private void hall(FloorCanvas c) {
      int far = 19;
      for (int x = -far; x <= far; x++) {
         for (int z = CZ - far; z <= CZ + far; z++) {
            double d = out(x, z);
            if (d >= HALL + 1.3) {
               continue;
            }
            double a = Math.toDegrees(Math.atan2(x, -(z - CZ))) + 360;
            double k = a % 15.0;
            if (d >= HALL) {
               boolean rib = k < 1.8 || k > 13.2;
               for (int y = 0; y <= 14; y++) {
                  c.set(x, y, z, rib ? Blocks.STRIPPED_DARK_OAK_LOG : y == 0 || y == 1 ? Blocks.MANGROVE_PLANKS : y == 2 || y == 11 ? Blocks.DARK_OAK_PLANKS : y < 11 ? k > 4 && k < 11 ? Blocks.ORANGE_STAINED_GLASS : Blocks.BIRCH_PLANKS
                     : y == 14 ? Blocks.DARK_OAK_PLANKS : Blocks.DARK_PRISMARINE);
               }
               c.set(x, -1, z, Blocks.DARK_OAK_PLANKS);
               continue;
            }
            // the house's own wall ends where the round one stands
            c.clear(x, 0, z, x, 14, z);
            c.set(x, -1, z, this.felt(x, z, d));
            if (d > HALL - 1.1 && Math.floorMod((int)(a / 15), 2) == 0 && k > 5 && k < 10) {
               c.set(x, 12, z, Blocks.OCHRE_FROGLIGHT);
            }
         }
      }
      // the dome
      for (int y = 14; y <= 22; y++) {
         double r = 18.4 * Math.sqrt(Math.max(0, 1 - Math.pow((y - 14) / 8.6, 2))), over = 18.4 * Math.sqrt(Math.max(0, 1 - Math.pow((y - 13) / 8.6, 2)));
         double under = y == 22 ? 0 : 18.4 * Math.sqrt(Math.max(0, 1 - Math.pow((y - 13) / 8.6, 2)));
         for (int x = -far; x <= far; x++) {
            for (int z = CZ - far; z <= CZ + far; z++) {
               double d = out(x, z);
               if (d > r || d < Math.min(under, r - 1.2) || y == 14 && d >= HALL) {
                  continue;
               }
               double a = Math.toDegrees(Math.atan2(x, -(z - CZ))) + 360, k = a % 30.0, wide = 34 / Math.max(2, d);
               c.set(x, y, z, k < wide || k > 30 - wide || d < 2.6 ? Blocks.STRIPPED_DARK_OAK_WOOD : Blocks.BLUE_STAINED_GLASS);
            }
         }
      }
      double[] door = this.door();
      if (this.arrangement == 0) {
         c.clear(-2, 0, -20, 2, 6, -18);
         for (int x = -2; x <= 2; x++) {
            for (int z = -20; z <= -18; z++) {
               c.set(x, -1, z, Math.abs(x) == 2 ? Blocks.YELLOW_TERRACOTTA : Blocks.RED_WOOL);
            }
         }
         for (int s = -1; s <= 1; s += 2) {
            c.fill(s * 3, 0, -20, s * 3, 6, -18, Blocks.STRIPPED_MANGROVE_LOG);
         }
         c.fill(-3, 7, -20, 3, 7, -18, Blocks.MANGROVE_PLANKS);
      } else {
         int x0 = this.side * 16, x1 = this.side * 18;
         c.clear(x0, 0, CZ - 2, x1, 6, CZ + 2);
         c.fill(this.side * 17, 0, CZ - 3, x1, 6, CZ - 3, Blocks.STRIPPED_MANGROVE_LOG);
         c.fill(this.side * 17, 0, CZ + 3, x1, 6, CZ + 3, Blocks.STRIPPED_MANGROVE_LOG);
         c.fill(this.side * 17, 7, CZ - 3, x1, 7, CZ + 3, Blocks.MANGROVE_PLANKS);
         c.fill(this.side * 17, -1, CZ - 2, x1, -1, CZ + 2, Blocks.RED_WOOL);
      }
   }

   private Block felt(int x, int z, double d) {
      if (d < HUB) {
         return Blocks.DARK_PRISMARINE;
      }
      if (d <= FIELDS) {
         return colour(x, z) == 0 ? Blocks.RED_WOOL : Blocks.BLACK_WOOL;
      }
      if (d <= TABLE) {
         return Blocks.DARK_PRISMARINE;
      }
      return d < TABLE + 1 ? Blocks.DARK_OAK_PLANKS : Math.floorMod(sector(x, z), 2) == 0 ? Blocks.STRIPPED_DARK_OAK_WOOD : Blocks.MANGROVE_PLANKS;
   }
}
