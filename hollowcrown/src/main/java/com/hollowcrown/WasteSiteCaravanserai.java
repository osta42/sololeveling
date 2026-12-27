package com.hollowcrown;

import java.util.List;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;

/**
 * The Caravanserai (docs/overhaul/WASTELAND.md, section 6): a square walled court on the western flats with a dry pool, an arcade all round,
 * stables and one corner tower. Empty by day. At night its guests come in and do nobody any harm, unless somebody harms one of them.
 */
final class WasteSiteCaravanserai extends WasteSite {
   private static final String NAME = "caravanserai", ANGRY = "hc_unpaid";
   private static final Direction N = Direction.NORTH, E = Direction.EAST, S = Direction.SOUTH, W = Direction.WEST;
   private static final Direction.Axis X = Direction.Axis.X, Y = Direction.Axis.Y, Z = Direction.Axis.Z;
   /** From the middle: the pillars of the arcade, the rooms' front, the outer wall; the roof over the ground; the tower's middle and its room's floor. */
   private static final int PILLARS = 13, FRONT = 16, WALL = 23, ROOF = 6, TOWER_X = 19, TOWER_Z = -19, STEWARD = 15;

   WasteSiteCaravanserai() {
      super(NAME);
   }

   @Override
   Waste.Rank rank() {
      return Waste.Rank.MAJOR;
   }

   @Override
   double ground(double dx, double dz, double land) {
      double s = Terrain.smooth(35, 62, Math.hypot(dx, dz));
      return (Math.floor(this.middle()) + 0.1) * (1 - s) + land * s;
   }

   @Override
   List<Guards> companies() {
      return List.of(new Guards(false, WasteHostiles.WRAITH, WasteHostiles.REVENANT, WasteHostiles.REVENANT, WasteHostiles.DECREPIT));
   }

   /** The guests come after dark. */
   @Override
   boolean guarded(ServerLevel level) {
      return !level.isDay();
   }

   // ---- building

   @Override
   void build(WasteKit k) {
      int g = k.y0;
      WasteKit.Stuff wall = k.worn(Blocks.SMOOTH_SANDSTONE, Blocks.SMOOTH_SANDSTONE, Blocks.SANDSTONE, Blocks.SANDSTONE, Blocks.CUT_SANDSTONE);
      WasteKit.Stuff cut = k.worn(Blocks.CUT_SANDSTONE, Blocks.CUT_SANDSTONE, Blocks.CHISELED_SANDSTONE), paving = k.worn(Blocks.CUT_SANDSTONE, Blocks.SMOOTH_SANDSTONE, Blocks.TERRACOTTA, Blocks.PACKED_MUD);
      for (int x = -WALL - 1; x <= WALL + 1; x++) {
         for (int z = -WALL - 1; z <= WALL + 1; z++) {
            this.column(k, g, x, z, wall, cut, paving);
         }
      }
      this.pool(k, g, cut);
      this.gate(k, g, wall, cut, paving);
      this.stables(k, g);
      this.guestRooms(k, g);
      this.safeRoom(k, g, wall);
      this.tower(k, g, wall, cut);
      this.outside(k, g, wall);
      // where the guests sit at night: under the arcade and beside the pool
      k.guard(0, 6, g + 1, -5);
      k.guard(0, -7, g + 1, 5);
      k.guard(0, 14, g + 1, 0);
      k.guard(0, 0, g + 1, 14);
      k.drifts(1.0);
   }

   private static Direction out(int x, int z) {
      return Math.abs(x) >= Math.abs(z) ? x > 0 ? E : W : z > 0 ? S : N;
   }

   /** One column of the four wings: outer wall, rooms, arcade, court. */
   private void column(WasteKit k, int g, int x, int z, WasteKit.Stuff wall, WasteKit.Stuff cut, WasteKit.Stuff paving) {
      int ax = Math.abs(x), az = Math.abs(z), m = Math.max(ax, az), t = Math.min(ax, az), roof = g + ROOF;
      Direction out = out(x, z), in = out.getOpposite();
      if (m == WALL + 1) {
         // half round buttresses, stepped at the top
         if (t % 6 == 3 && t < WALL) {
            k.foot(x, z, g + 4, wall);
            k.set(x, g + 5, z, WasteKit.stair(Blocks.SMOOTH_SANDSTONE_STAIRS, in));
         }
         return;
      }
      if (m < PILLARS && k.noise(x, z, 6, 52) + 0.4 * k.chance(x, 6, z) < 0.05) {
         return; // the court's paving has gone here, or lies under the ash
      }
      k.keep(x, z);
      k.foot(x, z, g, m >= FRONT && m < WALL ? k.worn(Blocks.TERRACOTTA, Blocks.PACKED_MUD, Blocks.CUT_SANDSTONE) : m == WALL || m == FRONT ? wall : paving);
      if (m == WALL) {
         for (int y = g + 1; y <= g + 8; y++) {
            k.set(x, y, z, y == g + 7 ? cut : wall);
         }
         if (t % 3 != 1) {
            k.set(x, g + 9, z, t % 3 == 0 ? wall.at(x, g + 9, z) : WasteKit.slab(Blocks.SMOOTH_SANDSTONE_SLAB, false));
         }
         if (t % 6 == 0 && t < FRONT) {
            k.set(x, g + 4, z, WasteKit.AIR); // a high slit for each room
         }
         return;
      }
      if (m < PILLARS) {
         return; // the court
      }
      for (int y = g + 1; y < roof; y++) {
         k.set(x, y, z, WasteKit.AIR);
      }
      boolean corner = t >= FRONT, south = z >= FRONT && ax < FRONT;
      k.set(x, roof, z, m > FRONT ? k.worn(Blocks.SMOOTH_SANDSTONE, Blocks.PACKED_MUD, Blocks.SMOOTH_SANDSTONE).at(x, roof, z) : wall.at(x, roof, z));
      if (m == FRONT || corner && t == FRONT) {
         boolean open = m == FRONT && t % 6 == 0 && t < 13, stall = south && m == FRONT && t < 14 && t % 6 != 3;
         for (int y = g + 1; y < roof; y++) {
            if (!(open && y <= g + 2) && !(stall && y <= g + 4)) {
               k.set(x, y, z, wall);
            }
         }
         if (open && !stall) {
            k.set(x, g + 3, z, WasteKit.slab(Blocks.CUT_SANDSTONE_SLAB, true));
         }
         if (stall && t % 6 != 0 && (t % 6 == 2 || t % 6 == 4)) {
            k.set(x, g + 4, z, WasteKit.under(Blocks.SMOOTH_SANDSTONE_STAIRS, t % 6 == 2 == x > 0 ? E : W));
         }
      } else if (m > FRONT) {
         if (!corner && (t == 3 || t == 9) && !(south && m < 19)) {
            for (int y = g + 1; y < roof; y++) {
               k.set(x, y, z, wall); // between two rooms
            }
         } else if ((corner ? ax : t) % 2 == 0) {
            k.set(x, roof - 1, z, WasteKit.log(Blocks.STRIPPED_ACACIA_LOG, out.getAxis())); // the beams
         }
      } else if (m == PILLARS) {
         // pillars and pointed arches to the court
         int step = t % 6;
         if (step == 3 || t == PILLARS) {
            for (int y = g + 1; y < roof; y++) {
               k.set(x, y, z, y == g + 1 || y == g + 4 ? cut : WasteKit.of(Blocks.SMOOTH_SANDSTONE));
            }
         } else {
            k.set(x, roof - 1, z, wall);
            if (step == 2 || step == 4) {
               Direction side = out.getAxis() == X ? z > 0 ? S : N : x > 0 ? E : W;
               k.set(x, roof - 2, z, WasteKit.under(Blocks.SMOOTH_SANDSTONE_STAIRS, step == 2 ? side : side.getOpposite()));
            }
         }
         k.set(x, roof, z, cut);
         k.set(x, roof + 1, z, t % 6 == 3 ? Blocks.CUT_SANDSTONE.defaultBlockState() : WasteKit.slab(Blocks.CUT_SANDSTONE_SLAB, false));
      }
      if (m == 14 && t % 12 == 6) {
         k.set(x, roof - 1, z, Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
      }
   }

   /** Eight points of cut stone round a basin that has been dry for a long time. */
   private void pool(WasteKit k, int g, WasteKit.Stuff cut) {
      for (int x = -7; x <= 7; x++) {
         for (int z = -7; z <= 7; z++) {
            int ax = Math.abs(x), az = Math.abs(z), m = Math.max(ax, az), sum = ax + az;
            boolean star = m <= 4 || sum <= 6, edge = star && !(Math.max(ax + 1, az) <= 4 || ax + 1 + az <= 6) || star && !(Math.max(ax, az + 1) <= 4 || ax + az + 1 <= 6);
            if (!star) {
               if (sum == 7 || m == 5 && sum < 10) {
                  k.set(x, g, z, Blocks.TERRACOTTA);
               }
               continue;
            }
            if (edge) {
               k.set(x, g + 1, z, WasteKit.slab(Blocks.CUT_SANDSTONE_SLAB, false));
               k.set(x, g, z, cut);
               continue;
            }
            k.set(x, g, z, WasteKit.AIR);
            k.set(x, g - 1, z, WasteKit.AIR);
            k.set(x, g - 2, z, k.noise(x, z, 3, 51) > 0.1 ? Blocks.CYAN_TERRACOTTA.defaultBlockState() : k.chance(x, 0, z) < 0.5 ? Blocks.PACKED_MUD.defaultBlockState() : Blocks.LIGHT_BLUE_TERRACOTTA.defaultBlockState());
            k.set(x, g - 3, z, Blocks.PACKED_MUD);
            if (m > 1 && k.chance(x, 5, z) < 0.10) {
               k.set(x, g - 2, z, Blocks.COARSE_DIRT);
               k.set(x, g - 1, z, Blocks.DEAD_BUSH);
            }
         }
      }
      // steps down on the west side, and the fountain nobody turned off
      k.set(-5, g, 0, WasteKit.stair(Blocks.SMOOTH_SANDSTONE_STAIRS, W));
      k.set(-5, g - 1, 0, cut);
      k.set(-4, g - 1, 0, WasteKit.stair(Blocks.SMOOTH_SANDSTONE_STAIRS, W));
      for (int y = g - 1; y <= g + 2; y++) {
         k.set(0, y, 0, y == g + 1 ? Blocks.CHISELED_SANDSTONE : Blocks.CUT_SANDSTONE);
      }
      for (Direction d : Direction.Plane.HORIZONTAL) {
         k.set(d.getStepX(), g + 2, d.getStepZ(), WasteKit.under(Blocks.SMOOTH_SANDSTONE_STAIRS, d.getOpposite()));
      }
      k.set(0, g + 3, 0, Blocks.SANDSTONE_WALL);
      k.set(0, g + 4, 0, WasteKit.slab(Blocks.CUT_SANDSTONE_SLAB, false));
   }

   /** The gate house to the west: a pointed arch six high, a band of glazed tiles, two lamps. */
   private void gate(WasteKit k, int g, WasteKit.Stuff wall, WasteKit.Stuff cut, WasteKit.Stuff paving) {
      for (int x = -25; x <= -PILLARS; x++) {
         for (int z = -6; z <= 6; z++) {
            int a = Math.abs(z);
            boolean deep = x >= -FRONT, front = x <= -24;
            if (deep && a > 3) {
               continue;
            }
            int arch = a <= 1 ? 6 : a == 2 ? 5 : 0;
            k.keep(x, z);
            k.foot(x, z, g, a <= 2 ? paving : wall);
            if (front) {
               for (int y = g + 1; y <= g + 12; y++) {
                  int h = y - g;
                  boolean band = h == 9 && a < 6;
                  k.set(x, y, z, h <= (a <= 1 ? 7 : a == 2 ? 6 : 0) && x == -25 || h <= arch ? WasteKit.AIR : band ? (z & 1) == 0 ? Blocks.WAXED_OXIDIZED_CUT_COPPER.defaultBlockState() : Blocks.WAXED_OXIDIZED_COPPER.defaultBlockState() : a == 6 || h == 8 || h == 10 ? cut.at(x, y, z) : wall.at(x, y, z));
               }
               if (a % 2 == 0) {
                  k.set(x, g + 13, z, x == -25 ? cut.at(x, g + 13, z) : WasteKit.slab(Blocks.CUT_SANDSTONE_SLAB, false));
               }
            } else if (a <= 3) {
               // the way through, vaulted
               for (int y = g + 1; y <= g + 7; y++) {
                  k.set(x, y, z, a <= 2 && y <= g + arch ? WasteKit.AIR : wall.at(x, y, z));
               }
               if (a <= 3 && (x == -20 || x == -17) && a == 3) {
                  k.set(x, g + 1, z, WasteKit.stair(Blocks.SANDSTONE_STAIRS, z > 0 ? S : N)); // seats for whoever keeps the gate
                  k.set(x, g + 2, z, WasteKit.AIR);
               }
            } else if (x > -WALL) {
               for (int y = g + ROOF + 1; y <= g + 7; y++) {
                  k.set(x, y, z, cut);
               }
            }
         }
      }
      for (int z = -2; z <= 2; z += 4) {
         k.set(-19, g + 5, z, WasteKit.AIR);
         k.set(-19, g + 5, z, Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
      }
      // the door leaves have been open so long that they stand in the ash
      for (int side = -1; side <= 1; side += 2) {
         for (int y = g + 1; y <= g + 4; y++) {
            k.set(-26, y, side * 3, y == g + 4 ? Blocks.ACACIA_FENCE : Blocks.ACACIA_PLANKS);
            k.set(-27, y, side * 3, y == g + 4 ? Blocks.ACACIA_FENCE : Blocks.STRIPPED_ACACIA_WOOD);
         }
      }
   }

   /** The south wing: stalls open to the arcade, troughs, straw, and a cart that came in and never left. */
   private void stables(WasteKit k, int g) {
      for (int x = -15; x <= 15; x++) {
         k.set(x, g + 1, 22, x % 3 == 0 ? Blocks.HAY_BLOCK.defaultBlockState() : x % 3 == 1 ? Blocks.CAULDRON.defaultBlockState() : WasteKit.slab(Blocks.ACACIA_SLAB, false));
         for (int z = 17; z <= 21; z++) {
            if (k.chance(x, 2, z) < 0.3) {
               k.set(x, g, z, Blocks.COARSE_DIRT);
            }
         }
         if (Math.abs(x) % 6 == 3 && Math.abs(x) < 13) {
            for (int z = 17; z <= 18; z++) {
               k.set(x, g + 1, z, Blocks.ACACIA_FENCE);
            }
         }
      }
      k.chest(-14, g + 1, 20, E, "cache");
      k.set(-15, g + 1, 20, Blocks.HAY_BLOCK);
      k.set(-15, g + 2, 21, Blocks.HAY_BLOCK);
      k.set(-15, g + 1, 21, Blocks.HAY_BLOCK);
      // the cart in the court
      for (int x = 6; x <= 9; x++) {
         for (int z = 9; z <= 10; z++) {
            k.set(x, g + 2, z, x == 9 ? Blocks.BARREL.defaultBlockState() : WasteKit.slab(Blocks.ACACIA_SLAB, false));
         }
      }
      for (int x : new int[] {6, 9}) {
         for (int z : new int[] {8, 11}) {
            k.set(x, g + 1, z, Blocks.ACACIA_FENCE);
         }
         k.set(x, g + 1, 9, WasteKit.log(Blocks.STRIPPED_ACACIA_LOG, Z));
         k.set(x, g + 1, 10, WasteKit.log(Blocks.STRIPPED_ACACIA_LOG, Z));
      }
      k.set(5, g + 1, 9, Blocks.ACACIA_FENCE);
      k.set(4, g + 1, 9, WasteKit.slab(Blocks.ACACIA_SLAB, false));
   }

   private static void bed(WasteKit k, int x, int y, int z, Direction head, Block bed) {
      BlockState s = bed.defaultBlockState().setValue(BedBlock.FACING, head);
      k.set(x, y, z, s.setValue(BedBlock.PART, BedPart.FOOT));
      k.set(x + head.getStepX(), y, z + head.getStepZ(), s.setValue(BedBlock.PART, BedPart.HEAD));
   }

   /** North, east and west: mats, jugs, and tables laid for more guests than there are rooms. */
   private void guestRooms(WasteKit k, int g) {
      Block[] mats = {Blocks.BROWN_CARPET, Blocks.ORANGE_CARPET, Blocks.LIGHT_GRAY_CARPET, Blocks.RED_CARPET};
      for (int side = 0; side < 3; side++) {
         for (int room = -2; room <= 2; room++) {
            if (side == 0 && Math.abs(room) <= 1 || side == 2 && room == 2) {
               continue; // the gate house; the room under the tower's door stays clear
            }
            int t = room * 6;
            for (int i = 0; i < 3; i++) {
               int a = 21, b = t - 1 + i;
               for (int far = 20; far <= a; far++) {
                  int x = side == 0 ? -far : side == 1 ? far : b, z = side == 2 ? -far : b;
                  if (k.chance(x / 2, room, z / 2) < 0.7) {
                     k.set(x, g + 1, z, mats[Math.floorMod(room * 3 + i + side, 4)]);
                  }
               }
            }
            int x = side == 0 ? -18 : side == 1 ? 18 : t + 2, z = side == 2 ? -18 : t + 2;
            k.set(x, g + 1, z, room % 2 == 0 ? Blocks.DECORATED_POT : Blocks.BARREL);
         }
      }
      // one long table under the east arcade and one under the north, laid
      for (int i = -4; i <= 4; i++) {
         for (int side = 0; side < 2; side++) {
            int x = side == 0 ? 15 : i, z = side == 0 ? i : -15;
            if (Math.abs(i) <= 1) {
               continue; // the way to the middle door
            }
            k.set(x, g + 1, z, WasteKit.slab(Blocks.ACACIA_SLAB, true));
            if (k.chance(x, 9, z) < 0.6) {
               k.set(x, g + 2, z, (i & 1) == 0 ? Blocks.CANDLE.defaultBlockState().setValue(CandleBlock.CANDLES, 2) : Blocks.FLOWER_POT.defaultBlockState());
            }
         }
      }
      // up to the roof from the middle room of the east wing, and what the smugglers kept there
      for (int y = g + 1; y <= g + ROOF; y++) {
         k.set(22, y, 2, WasteKit.ladder(W));
      }
      k.chest(20, g + ROOF + 1, 11, W, "cache");
      k.set(21, g + ROOF + 1, 11, Blocks.BARREL);
      k.set(21, g + ROOF + 1, 12, Blocks.BARREL);
      for (int x = 19; x <= 22; x++) {
         k.set(x, g + ROOF + 3, 11, Blocks.ORANGE_WOOL);
         k.set(x, g + ROOF + 3, 12, Blocks.ORANGE_WOOL);
         k.set(x, g + ROOF + 3, 13, Blocks.WHITE_WOOL);
      }
      for (int x : new int[] {19, 22}) {
         k.set(x, g + ROOF + 1, 13, Blocks.ACACIA_FENCE);
         k.set(x, g + ROOF + 2, 13, Blocks.ACACIA_FENCE);
      }
   }

   /** The south-east corner: a door that shuts, four beds, a fire. */
   private void safeRoom(WasteKit k, int g, WasteKit.Stuff wall) {
      for (int x = 17; x <= 22; x++) {
         for (int z = 17; z <= 22; z++) {
            k.set(x, g, z, (x + z & 1) == 0 ? Blocks.TERRACOTTA : Blocks.CUT_SANDSTONE);
         }
      }
      for (int x = 18; x <= 20; x++) {
         for (int z = 18; z <= 20; z++) {
            k.set(x, g + 1, z, x == 19 && z == 19 ? Blocks.ORANGE_CARPET : Blocks.RED_CARPET);
         }
      }
      BlockState door = Blocks.ACACIA_DOOR.defaultBlockState().setValue(DoorBlock.FACING, E);
      k.set(16, g + 1, 18, door.setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER));
      k.set(16, g + 2, 18, door.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER));
      bed(k, 18, g + 1, 21, S, Blocks.WHITE_BED);
      bed(k, 20, g + 1, 21, S, Blocks.ORANGE_BED);
      bed(k, 21, g + 1, 20, E, Blocks.WHITE_BED);
      k.set(17, g + 1, 22, Blocks.BARREL);
      k.set(17, g + 2, 22, Blocks.CANDLE.defaultBlockState().setValue(CandleBlock.CANDLES, 3).setValue(CandleBlock.LIT, true));
      // the hearth against the north wall, its chimney through the roof
      k.set(20, g, 17, Blocks.BRICKS);
      k.set(20, g + 1, 17, Blocks.CAMPFIRE.defaultBlockState().setValue(CampfireBlock.LIT, true));
      for (int x = 19; x <= 21; x += 2) {
         k.set(x, g + 1, 17, Blocks.BRICKS);
         k.set(x, g + 2, 17, Blocks.BRICKS);
      }
      for (int x = 19; x <= 21; x++) {
         k.set(x, g + 3, 17, x == 20 ? WasteKit.AIR : WasteKit.stair(Blocks.BRICK_STAIRS, x < 20 ? E : W));
      }
      for (int y = g + 2; y <= g + ROOF; y++) {
         k.set(20, y, 17, WasteKit.AIR);
      }
      for (int y = g + ROOF + 1; y <= g + ROOF + 3; y++) {
         for (Direction d : Direction.Plane.HORIZONTAL) {
            k.set(20 + d.getStepX(), y, 17 + d.getStepZ(), wall);
         }
      }
      k.set(22, g + 1, 17, Blocks.CAULDRON);
      k.set(18, g + 5, 19, WasteKit.log(Blocks.STRIPPED_ACACIA_LOG, X));
      k.set(18, g + 4, 19, Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
      k.set(23, g + 3, 20, Blocks.ORANGE_STAINED_GLASS);
      k.set(20, g + 3, 23, Blocks.ORANGE_STAINED_GLASS);
   }

   /** The steward's tower in the north-east corner: a stair in it, one room, a dome. */
   private void tower(WasteKit k, int g, WasteKit.Stuff wall, WasteKit.Stuff cut) {
      int f = g + STEWARD, top = f + 5;
      for (int x = -4; x <= 4; x++) {
         for (int z = -4; z <= 4; z++) {
            int wx = TOWER_X + x, wz = TOWER_Z + z, ax = Math.abs(x), az = Math.abs(z), m = Math.max(ax, az), n = Math.min(ax, az);
            k.keep(wx, wz);
            if (m >= 3) {
               k.foot(wx, wz, g, wall);
            }
            for (int y = g + 1; y <= top; y++) {
               int h = y - g;
               if (m <= 2) {
                  k.set(wx, y, wz, WasteKit.AIR);
               } else if (m == 3) {
                  boolean look = y >= f + 2 && y <= f + 3 && n <= 1;
                  k.set(wx, y, wz, look ? WasteKit.AIR : wall.at(wx, y, wz));
               } else if (h <= 9 || n >= 3 && h < STEWARD - 1) {
                  k.set(wx, y, wz, h == 9 ? cut : wall);
               } else if (y == f - 1) {
                  k.set(wx, y, wz, WasteKit.under(Blocks.SMOOTH_SANDSTONE_STAIRS, out(x, z).getOpposite()));
               } else if (y == f || y == top) {
                  k.set(wx, y, wz, cut);
               } else if (h > 9 && h < STEWARD - 1) {
                  k.set(wx, y, wz, WasteKit.AIR);
               } else if (y > f) {
                  // a gallery one block deep round the room, on little pillars
                  if (n == 4) {
                     k.set(wx, y, wz, WasteKit.of(Blocks.SMOOTH_SANDSTONE));
                  } else if (y == f + 1) {
                     k.set(wx, y, wz, Blocks.SANDSTONE_WALL);
                  }
               }
            }
            boolean well = x == -2 && z >= -1 && z <= 2;
            if (m <= 2 && !well) {
               k.set(wx, f, wz, Blocks.ACACIA_PLANKS);
            }
            // a tile band under the dome, then the dome
            if (m == 4) {
               k.set(wx, top + 1, wz, n % 2 == 0 ? WasteKit.slab(Blocks.CUT_SANDSTONE_SLAB, false) : cut.at(wx, top + 1, wz));
            }
         }
      }
      for (int x = -4; x <= 4; x++) {
         for (int z = -4; z <= 4; z++) {
            for (int y = 0; y <= 6; y++) {
               double d = Math.hypot(Math.hypot(x, z), 0.82 * y);
               if (d <= 3.9 && d > 2.8) {
                  k.set(TOWER_X + x, top + y, TOWER_Z + z, y == 1 ? Blocks.WAXED_OXIDIZED_COPPER : k.chance(x, y, z) < 0.1 ? Blocks.WAXED_WEATHERED_CUT_COPPER : Blocks.WAXED_OXIDIZED_CUT_COPPER);
               } else if (d <= 2.8) {
                  k.set(TOWER_X + x, top + y, TOWER_Z + z, WasteKit.AIR);
               }
            }
         }
      }
      k.set(TOWER_X, top + 5, TOWER_Z, Blocks.CUT_SANDSTONE);
      k.set(TOWER_X, top + 6, TOWER_Z, Blocks.SANDSTONE_WALL);
      k.set(TOWER_X, top + 7, TOWER_Z, Blocks.LIGHTNING_ROD);
      WasteBeacon.winding(k, TOWER_X, TOWER_Z, g, 5, Blocks.SMOOTH_SANDSTONE_STAIRS, cut);
      k.set(TOWER_X - 2, f, TOWER_Z - 2, Blocks.ACACIA_PLANKS);
      // the door, from the last room of the north wing
      for (int x = -4; x <= -3; x++) {
         for (int y = g + 1; y <= g + 2; y++) {
            k.set(TOWER_X + x, y, TOWER_Z + 2, WasteKit.AIR);
         }
         k.set(TOWER_X + x, g + 3, TOWER_Z + 2, cut);
      }
      // slits, one for each flight above the roof
      for (int[] s : new int[][] {{3, 0, 8}, {0, 3, 11}, {-3, 0, 14}}) {
         for (int out = 0; out <= 1; out++) {
            for (int y = 1; y <= 2; y++) {
               if (s[2] + y < STEWARD - 1 || out == 0) {
                  k.set(TOWER_X + s[0] + Integer.signum(s[0]) * out, g + s[2] + y, TOWER_Z + s[1] + Integer.signum(s[1]) * out, WasteKit.AIR);
               }
            }
         }
      }
      // the steward's things: his desk, his books, his bed
      k.set(TOWER_X + 1, f + 1, TOWER_Z - 2, Blocks.LECTERN.defaultBlockState().setValue(LecternBlock.FACING, S));
      k.set(TOWER_X + 2, f + 1, TOWER_Z - 2, Blocks.BOOKSHELF);
      k.set(TOWER_X + 2, f + 2, TOWER_Z - 2, Blocks.CANDLE.defaultBlockState().setValue(CandleBlock.CANDLES, 2).setValue(CandleBlock.LIT, true));
      k.chest(TOWER_X + 2, f + 1, TOWER_Z, W, "ruin");
      bed(k, TOWER_X + 1, f + 1, TOWER_Z + 2, E, Blocks.BROWN_BED);
      k.set(TOWER_X - 1, f + 1, TOWER_Z, Blocks.ACACIA_FENCE);
      k.set(TOWER_X - 1, f + 1, TOWER_Z + 1, Blocks.ACACIA_FENCE);
      k.set(TOWER_X - 1, f + 1, TOWER_Z + 2, Blocks.ACACIA_FENCE);
      k.set(TOWER_X, top, TOWER_Z, WasteKit.log(Blocks.STRIPPED_ACACIA_LOG, X));
      for (int x = -2; x <= 2; x++) {
         k.set(TOWER_X + x, top, TOWER_Z, WasteKit.log(Blocks.STRIPPED_ACACIA_LOG, X));
      }
      k.set(TOWER_X, top - 1, TOWER_Z, Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
   }

   /** Before the gate: hitching rails, a trough, bales nobody came back for. The gate house's own store with the second find. */
   private void outside(WasteKit k, int g, WasteKit.Stuff wall) {
      for (int z = 8; z <= 14; z++) {
         int y = k.g(-27, z) + 1;
         k.set(-27, y, z, Blocks.ACACIA_FENCE);
      }
      for (int[] b : new int[][] {{-28, -8, 1}, {-28, -9, 2}, {-27, -9, 1}, {-27, -10, 1}}) {
         for (int h = 1; h <= b[2]; h++) {
            k.set(b[0], k.g(b[0], b[1]) + h, b[1], h == 2 ? Blocks.WHITE_WOOL : Blocks.BROWN_WOOL);
         }
      }
      // the store south of the way through, entered from the arcade
      k.chest(-21, g + 1, 5, E, "ruin");
      k.set(-22, g + 1, 5, Blocks.BARREL);
      k.set(-22, g + 1, 7, Blocks.DECORATED_POT);
      k.set(-20, g + 1, 8, Blocks.BARREL);
      k.set(-20, g + 2, 8, Blocks.CANDLE.defaultBlockState().setValue(CandleBlock.LIT, true));
   }

   // ---- in the world

   private int company() {
      return this.area.id(Places.row(NAME).firstId());
   }

   /** With the light the guests are gone, unless somebody has begun something. */
   @Override
   void seen(ServerLevel level) {
      WasteHostiles.Company c = WasteHostiles.COMPANIES.stream().filter(o -> o.id() == this.company()).findFirst().orElse(null);
      if (c == null) {
         return;
      }
      List<Entity> here = WasteHostiles.standing(level, c);
      if (here.isEmpty() || here.stream().anyMatch(e -> e.getTags().contains(ANGRY) || e.getTags().contains(WasteHostiles.FALLEN))) {
         return;
      }
      for (Entity e : here) {
         if (level.isDay()) {
            WasteHostiles.burst(level, e);
            e.discard();
         } else if (e instanceof Mob m && m.getTarget() != null) {
            m.setTarget(null);
         }
      }
   }

   /** The guests touch nobody. Strike one of them and all of them mind. */
   @EventBusSubscriber(modid = HollowCrown.MODID)
   static final class Manners {
      private static boolean guest(Entity e) {
         return Places.of(NAME) instanceof WasteSiteCaravanserai here && e.getTags().contains(WasteHostiles.TAG + here.company());
      }

      @SubscribeEvent
      static void onTarget(LivingChangeTargetEvent event) {
         LivingEntity e = event.getEntity();
         if (event.getNewAboutToBeSetTarget() != null && e.level() instanceof ServerLevel && guest(e) && !e.getTags().contains(ANGRY)) {
            event.setCanceled(true);
         }
      }

      @SubscribeEvent
      static void onHurt(LivingDamageEvent.Post event) {
         LivingEntity e = event.getEntity();
         if (event.getSource().getEntity() instanceof ServerPlayer by && e.level() instanceof ServerLevel level && guest(e)) {
            for (Mob m : level.getEntitiesOfClass(Mob.class, e.getBoundingBox().inflate(80), Manners::guest)) {
               m.addTag(ANGRY);
               m.setTarget(by);
            }
         }
      }
   }
}
