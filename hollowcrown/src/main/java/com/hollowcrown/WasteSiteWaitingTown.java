package com.hollowcrown;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

/**
 * The Waiting Town (docs/overhaul/WASTELAND.md, section 6): rooms by the night that grew into streets. Every floor lies at one height;
 * the ash has come up from the west, so that the last houses there stand in it to their gutters and are entered through the gable.
 * In the middle a tall crooked inn; under three of the houses a cellar street.
 */
final class WasteSiteWaitingTown extends WasteSite {
   private static final Direction N = Direction.NORTH, E = Direction.EAST, S = Direction.SOUTH, W = Direction.WEST;
   private static final Direction.Axis Y = Direction.Axis.Y;
   /** How far the cellar street's floor lies under the houses'. */
   private static final int CELLAR = 5;
   private static final int EAST_LANE = 24, WEST_LANE = -28;

   /** A house: its middle, half its width along the street and half its depth, where the door looks, storeys, how it is built (0 mud brick, 1 cobble and spruce, 2 planks), whether its roof is gone. */
   private record House(int x, int z, int w, int d, Direction door, int storeys, int style, boolean gable, boolean ruin) {
   }

   private static final House[] HOUSES = {
         new House(-37, -11, 5, 5, S, 2, 0, false, false), new House(-19, -10, 5, 4, S, 1, 1, false, false), new House(15, -10, 4, 5, S, 2, 2, true, false),
         new House(34, -10, 5, 4, S, 1, 0, false, false), new House(49, -10, 4, 4, S, 1, 1, true, true),
         new House(-37, 11, 5, 4, N, 1, 1, false, false), new House(-18, 11, 4, 5, N, 2, 0, true, false), new House(16, 12, 4, 5, N, 2, 1, true, false),
         new House(34, 11, 5, 5, N, 2, 2, false, false), new House(48, 10, 4, 4, N, 1, 0, true, false),
         new House(15, -30, 4, 5, E, 1, 0, false, false), new House(33, -29, 5, 4, W, 2, 1, true, false), new House(-37, -31, 4, 5, E, 1, 2, false, false),
         new House(15, 32, 5, 4, E, 1, 2, false, true), new House(-37, 30, 5, 4, E, 1, 0, false, false), new House(-18, 30, 5, 5, W, 1, 1, false, false)};
   /** Tents: middle, along which way the ridge runs. */
   private static final int[][] TENTS = {{-4, -33, 0}, {4, -41, 1}, {-9, -44, 0}, {-17, -34, 1}, {34, 28, 0}, {41, 35, 1}, {30, 40, 1}, {0, 36, 1}, {-6, 44, 0}, {45, -27, 0}};

   WasteSiteWaitingTown() {
      super("waiting-town");
   }

   @Override
   Waste.Rank rank() {
      return Waste.Rank.MAJOR;
   }

   /** Level where the town's floors are, up to five blocks of ash over it in the west. */
   @Override
   double ground(double dx, double dz, double land) {
      double ash = 5 * Terrain.smooth(10, 31, -dx + 3 * Math.sin(dz * 0.09));
      double s = Terrain.smooth(50, this.reach + 34, Math.hypot(dx, dz));
      return (Math.floor(this.middle()) + 0.1 + ash) * (1 - s) + land * s;
   }

   @Override
   List<Guards> companies() {
      return List.of(new Guards(false, WasteHostiles.REVENANT, WasteHostiles.DECREPIT, WasteHostiles.DECREPIT),
            new Guards(false, WasteHostiles.ELITES[Waste.BURIED], WasteHostiles.REVENANT),
            new Guards(true, WasteHostiles.REVENANT, WasteHostiles.DECREPIT, WasteHostiles.REVENANT),
            new Guards(false, WasteHostiles.DECREPIT, WasteHostiles.REVENANT));
   }

   /** Smoke from the inn's chimney, as if somebody were cooking. */
   @Override
   void seen(ServerLevel level) {
      for (ServerPlayer player : level.players()) {
         double far = Math.hypot(player.getX() - this.x, player.getZ() - this.z);
         if (far > 48 && far < 340) {
            level.sendParticles(player, ParticleTypes.CAMPFIRE_SIGNAL_SMOKE, true, this.x + INN_X - 4.5, Math.floor(this.middle()) + 35.5, this.z + INN_Z - 2.5, 3, 0.2, 0.4, 0.2, 0.01);
         }
      }
   }

   // ---------------------------------------------------------------- a frame turned with its house

   /** Draws with u along the street and v towards it, whichever way the house looks. */
   private record Turn(WasteKit k, int cx, int cz, Direction front) {
      Direction side() {
         return this.front.getClockWise();
      }

      int x(int u, int v) {
         return this.cx + this.side().getStepX() * u + this.front.getStepX() * v;
      }

      int z(int u, int v) {
         return this.cz + this.side().getStepZ() * u + this.front.getStepZ() * v;
      }

      void set(int u, int y, int v, BlockState s) {
         this.k.set(this.x(u, v), y, this.z(u, v), s);
      }

      void set(int u, int y, int v, Block b) {
         this.k.set(this.x(u, v), y, this.z(u, v), b);
      }

      void set(int u, int y, int v, WasteKit.Stuff s) {
         this.k.set(this.x(u, v), y, this.z(u, v), s);
      }

      void foot(int u, int v, int top, WasteKit.Stuff s) {
         this.k.foot(this.x(u, v), this.z(u, v), top, s);
      }

      int g(int u, int v) {
         return this.k.g(this.x(u, v), this.z(u, v));
      }

      void keep(int u, int v) {
         this.k.keep(this.x(u, v), this.z(u, v));
      }

      double chance(int u, int y, int v) {
         return this.k.chance(this.x(u, v), y, this.z(u, v));
      }

      /** The way along the street (positive u) or towards it (positive v). */
      Direction to(int du, int dv) {
         return dv > 0 ? this.front : dv < 0 ? this.front.getOpposite() : du > 0 ? this.side() : this.side().getOpposite();
      }

      BlockState log(Block b, boolean along) {
         return WasteKit.log(b, (along ? this.side() : this.front).getAxis());
      }

      void bed(Block b, int u, int y, int v, Direction head) {
         BlockState s = b.defaultBlockState().setValue(BedBlock.FACING, head);
         int x = this.x(u, v), z = this.z(u, v);
         this.k.set(x, y, z, s.setValue(BedBlock.PART, BedPart.FOOT));
         this.k.set(x + head.getStepX(), y, z + head.getStepZ(), s.setValue(BedBlock.PART, BedPart.HEAD));
      }

      void door(Block b, int u, int y, int v, Direction in, boolean open) {
         BlockState s = b.defaultBlockState().setValue(DoorBlock.FACING, in).setValue(DoorBlock.OPEN, open);
         this.set(u, y, v, s.setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER));
         this.set(u, y + 1, v, s.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER));
      }

      void shutter(Block b, int u, int y, int v, Direction out) {
         this.set(u, y, v, b.defaultBlockState().setValue(TrapDoorBlock.FACING, out).setValue(TrapDoorBlock.OPEN, true));
      }
   }

   private static BlockState hung(boolean lit) {
      return (lit ? Blocks.LANTERN : Blocks.SOUL_LANTERN).defaultBlockState().setValue(LanternBlock.HANGING, true);
   }

   private static BlockState candle(int n, boolean lit) {
      return Blocks.CANDLE.defaultBlockState().setValue(CandleBlock.CANDLES, n).setValue(CandleBlock.LIT, lit);
   }

   // ---------------------------------------------------------------- building

   @Override
   void build(WasteKit k) {
      int f = (int) Math.floor(this.middle());
      this.streets(k);
      this.square(k, f);
      this.cellar(k, f);
      for (int i = 0; i < HOUSES.length; i++) {
         this.house(k, HOUSES[i], i, f);
      }
      this.ladders(k, f);
      this.inn(k, f);
      for (int i = 0; i < TENTS.length; i++) {
         this.tent(k, TENTS[i], i);
      }
      this.fires(k);
      this.guards(k, f);
      k.drifts(0.55);
   }

   private static double bend(int x) {
      return 1.3 * Math.sin(x * 0.13);
   }

   /** One street from east to west and two lanes across it, cobble worn down to the gravel; in the west they go up over the ash and are lost in it. */
   private void streets(WasteKit k) {
      WasteKit.Stuff stone = k.worn(Blocks.COBBLESTONE, Blocks.COBBLESTONE, Blocks.GRAVEL, Blocks.PACKED_MUD, Blocks.MUD_BRICKS);
      for (int a = -62; a <= 62; a++) {
         for (int w = -2; w <= 2; w++) {
            this.pave(k, a, (int) Math.round(bend(a)) + w, w, stone);
            if (Math.abs(a) < 48) {
               this.pave(k, EAST_LANE + w, a, w, stone);
               this.pave(k, WEST_LANE + w, a, w, stone);
            }
         }
      }
      // lamps along the street
      for (int x = -56; x <= 58; x += 12) {
         int z = (int) Math.round(bend(x)) + (x / 12 % 2 == 0 ? 3 : -3);
         if (Math.abs(x) < 12 || Math.abs(x - EAST_LANE) < 4 || Math.abs(x - WEST_LANE) < 4) {
            continue;
         }
         this.lamp(k, x, z, z > 0 ? N : S, k.chance(x, 5, z) < 0.6);
      }
   }

   private void pave(WasteKit k, int x, int z, int w, WasteKit.Stuff stone) {
      double lost = Terrain.smooth(24, 46, -x) * 0.9 + Terrain.smooth(46, 62, Math.hypot(x, z)) * 0.7;
      if (Math.hypot(x, z) > 62 || k.chance(x, 2, z) < lost + (Math.abs(w) == 2 ? 0.35 : 0.04)) {
         return;
      }
      k.set(x, k.g(x, z), z, stone);
      if (Math.abs(w) < 2) {
         if (k.noise(x, z, 7, 14) < 0.35) {
            k.set(x, k.g(x, z) + 1, z, WasteKit.AIR);
         }
         k.keep(x, z);
      }
   }

   private void lamp(WasteKit k, int x, int z, Direction arm, boolean lit) {
      int g = k.g(x, z);
      k.foot(x, z, g, WasteKit.of(Blocks.COBBLESTONE));
      k.set(x, g + 1, z, Blocks.COBBLESTONE_WALL);
      for (int h = 2; h <= 4; h++) {
         k.set(x, g + h, z, Blocks.DARK_OAK_FENCE);
      }
      k.set(x + arm.getStepX(), g + 4, z + arm.getStepZ(), Blocks.DARK_OAK_FENCE);
      k.set(x + arm.getStepX(), g + 3, z + arm.getStepZ(), hung(lit));
   }

   /** South of the inn: a well, stalls whose cloths have faded, a dead tree, and a cart that was packed and never left. */
   private void square(WasteKit k, int f) {
      WasteKit.Stuff stone = k.worn(Blocks.COBBLESTONE, Blocks.MUD_BRICKS, Blocks.GRAVEL, Blocks.PACKED_MUD);
      for (int x = -10; x <= 9; x++) {
         for (int z = 2; z <= 24; z++) {
            double edge = Math.min(Math.min(x + 10, 9 - x), 24 - z);
            if (edge > 1 || k.chance(x, 7, z) < 0.55) {
               k.set(x, k.g(x, z), z, stone);
            }
         }
      }
      // the well
      int wx = -1, wz = 12, g = k.g(wx, wz);
      for (int x = -2; x <= 2; x++) {
         for (int z = -2; z <= 2; z++) {
            int m = Math.max(Math.abs(x), Math.abs(z)), n = Math.min(Math.abs(x), Math.abs(z));
            k.keep(wx + x, wz + z);
            if (m == 2) {
               k.foot(wx + x, wz + z, g, WasteKit.of(Blocks.MUD_BRICKS));
               if (n == 2) {
                  continue;
               }
               k.set(wx + x, g + 1, wz + z, WasteKit.slab(Blocks.COBBLESTONE_SLAB, false));
            } else {
               for (int y = g - 5; y <= g; y++) {
                  k.set(wx + x, y, wz + z, m == 1 ? k.worn(Blocks.STONE_BRICKS, Blocks.MOSSY_STONE_BRICKS, Blocks.COBBLESTONE).at(wx + x, y, wz + z) : y < g - 4 ? Blocks.STONE.defaultBlockState() : WasteKit.AIR);
               }
               k.set(wx + x, g + 1, wz + z, m == 1 ? Blocks.COBBLESTONE_WALL.defaultBlockState() : WasteKit.AIR);
            }
         }
      }
      for (int side = -1; side <= 1; side += 2) {
         for (int h = 1; h <= 4; h++) {
            k.set(wx + side, g + h, wz, WasteKit.log(Blocks.STRIPPED_DARK_OAK_LOG, Y));
         }
      }
      for (int x = -2; x <= 2; x++) {
         k.set(wx + x, g + 5, wz, WasteKit.slab(Blocks.DARK_OAK_SLAB, true));
         k.set(wx + x, g + 5, wz - 1, WasteKit.stair(Blocks.DARK_OAK_STAIRS, S));
         k.set(wx + x, g + 5, wz + 1, WasteKit.stair(Blocks.DARK_OAK_STAIRS, N));
      }
      k.set(wx, g + 4, wz, Blocks.CHAIN);
      k.set(wx, g + 3, wz, Blocks.CHAIN);
      // stalls
      this.stall(k, -8, 6, Blocks.LIGHT_GRAY_WOOL, Blocks.BROWN_WOOL);
      this.stall(k, 6, 7, Blocks.WHITE_WOOL, Blocks.LIGHT_GRAY_WOOL);
      this.stall(k, -8, 18, Blocks.GRAY_WOOL, Blocks.LIGHT_GRAY_WOOL);
      this.cart(k, 4, 17);
      this.tree(k, 6, 23);
   }

   private void stall(WasteKit k, int x, int z, Block one, Block two) {
      int g = k.g(x, z);
      for (int a = -2; a <= 2; a++) {
         for (int b = -1; b <= 1; b++) {
            k.foot(x + a, z + b, g, k.worn(Blocks.COBBLESTONE, Blocks.MUD_BRICKS));
            boolean post = Math.abs(a) == 2 && b != 0;
            if (post) {
               for (int h = 1; h <= (b < 0 ? 3 : 2); h++) {
                  k.set(x + a, g + h, z + b, Blocks.SPRUCE_FENCE);
               }
            }
            if (k.chance(x + a, 9, z + b) > 0.12 || post) {
               k.set(x + a, g + (b < 0 ? 4 : 3), z + b, (a & 1) == 0 ? one : two);
            }
         }
         if (Math.abs(a) < 2) {
            k.set(x + a, g + 1, z + 1, a == 0 ? Blocks.BARREL.defaultBlockState() : WasteKit.slab(Blocks.SPRUCE_SLAB, true));
         }
      }
      k.set(x - 1, g + 1, z - 1, Blocks.COMPOSTER);
      k.set(x + 1, g + 2, z + 1, candle(2, false));
   }

   /** Boxes and rolled beds under a black cloth. */
   private void cart(WasteKit k, int x, int z) {
      int g = k.g(x, z);
      for (int a = -2; a <= 2; a++) {
         for (int b = -1; b <= 1; b++) {
            k.set(x + a, g + 1, z + b, WasteKit.slab(Blocks.SPRUCE_SLAB, true));
            if (Math.abs(a) < 2) {
               k.set(x + a, g + 2, z + b, b == 0 ? Blocks.BARREL : Blocks.BLACK_WOOL);
               if (b == 0) {
                  k.set(x + a, g + 3, z + b, Blocks.BLACK_WOOL);
               }
            }
         }
      }
      for (int a = -1; a <= 1; a += 2) {
         for (int b = -2; b <= 2; b += 4) {
            k.set(x + a, g + 1, z + b, WasteKit.log(Blocks.STRIPPED_SPRUCE_LOG, Direction.Axis.Z));
         }
      }
      k.foot(x - 3, z, g + 1, WasteKit.of(Blocks.SPRUCE_PLANKS));
      k.set(x - 4, g + 1, z, Blocks.SPRUCE_FENCE);
   }

   private void tree(WasteKit k, int x, int z) {
      int g = k.g(x, z);
      k.beam(x, g - 1, z, x, g + 7, z, Blocks.STRIPPED_DARK_OAK_WOOD);
      k.beam(x, g + 5, z, x - 4, g + 8, z - 1, Blocks.DARK_OAK_WOOD);
      k.beam(x, g + 6, z, x + 3, g + 9, z + 1, Blocks.DARK_OAK_WOOD);
      k.beam(x, g + 7, z, x + 1, g + 10, z - 3, Blocks.DARK_OAK_WOOD);
      k.set(x + 1, g + 1, z, Blocks.STRIPPED_DARK_OAK_WOOD);
      k.set(x, g + 1, z - 1, Blocks.STRIPPED_DARK_OAK_WOOD);
      k.set(x - 3, g + 6, z - 1, hung(false));
   }

   // ---------------------------------------------------------------- the houses

   private static WasteKit.Stuff wall(WasteKit k, int style, boolean up) {
      return switch (style) {
         case 0 -> k.worn(Blocks.MUD_BRICKS, Blocks.MUD_BRICKS, Blocks.PACKED_MUD);
         case 1 -> up ? k.worn(Blocks.SPRUCE_PLANKS, Blocks.SPRUCE_PLANKS, Blocks.STRIPPED_SPRUCE_WOOD) : k.worn(Blocks.COBBLESTONE, Blocks.COBBLESTONE, Blocks.ANDESITE, Blocks.MOSSY_COBBLESTONE);
         default -> up ? k.worn(Blocks.PACKED_MUD, Blocks.LIGHT_GRAY_TERRACOTTA) : k.worn(Blocks.SPRUCE_PLANKS, Blocks.DARK_OAK_PLANKS);
      };
   }

   private void house(WasteKit k, House h, int number, int f) {
      Turn t = new Turn(k, h.x, h.z, h.door);
      Block post = h.style == 1 ? Blocks.SPRUCE_LOG : Blocks.DARK_OAK_LOG;
      Block steps = number % 4 == 2 ? Blocks.SPRUCE_STAIRS : number % 4 == 1 ? Blocks.COBBLED_DEEPSLATE_STAIRS : Blocks.DARK_OAK_STAIRS, planks = number % 4 == 2 ? Blocks.SPRUCE_PLANKS : Blocks.DARK_OAK_PLANKS;
      WasteKit.Stuff foot = k.worn(Blocks.COBBLESTONE, Blocks.COBBLESTONE, Blocks.MOSSY_COBBLESTONE, Blocks.ANDESITE);
      int w = h.w, d = h.d, eaves = f + 5 * h.storeys, doorAt = h.x % 2 == 0 ? -1 : 1;
      for (int u = -w; u <= w; u++) {
         for (int v = -d; v <= d; v++) {
            boolean edge = Math.abs(u) == w || Math.abs(v) == d, corner = Math.abs(u) == w && Math.abs(v) == d;
            t.foot(u, v, f, foot);
            t.keep(u, v);
            for (int y = f + 1; y <= eaves + Math.max(w, d) + 3; y++) {
               t.set(u, y, v, WasteKit.AIR);
            }
            if (!edge) {
               t.set(u, f, v, k.worn(Blocks.SPRUCE_PLANKS, Blocks.SPRUCE_PLANKS, Blocks.PACKED_MUD));
            }
            for (int s = 0; s < h.storeys; s++) {
               int base = f + 5 * s;
               if (s > 0 && !edge) {
                  t.set(u, base, v, planks);
               }
               if (edge) {
                  boolean stud = corner || Math.abs(v) == d && Math.abs(u) == w - 3 && w > 4 || Math.abs(u) == w && v == 0 && d > 4;
                  for (int y = base + 1; y <= base + 4; y++) {
                     t.set(u, y, v, stud ? WasteKit.log(post, Y) : wall(k, h.style, s > 0).at(t.x(u, v), y, t.z(u, v)));
                  }
                  t.set(u, base + 5, v, corner ? WasteKit.log(post, Y) : t.log(post, Math.abs(v) == d));
               }
            }
         }
      }
      // windows, some still with their glass, one shutter gone
      for (int s = 0; s < h.storeys; s++) {
         int y = f + 5 * s + 2;
         for (int side = -1; side <= 1; side += 2) {
            for (int c = -1; c <= 1; c += 2) {
               int u = c * (w == 4 ? 2 : w == 5 && Math.abs(c) == 1 ? 3 : 2);
               if (w > 4) {
                  u = c * 4 / 4 * (w - 1);
               }
               if (side > 0 && s == 0 && u == doorAt) {
                  continue;
               }
               this.window(t, u, y, side * d, t.to(0, side), number);
            }
            this.window(t, side * w, y, d > 4 ? 2 : 1, t.to(side, 0), number);
            this.window(t, side * w, y, d > 4 ? -2 : -1, t.to(side, 0), number);
         }
      }
      // the door, a step before it and a lantern over it
      boolean under = t.g(doorAt, d + 1) > f + 1;
      if (!under) {
         t.set(doorAt, f + 1, d, WasteKit.AIR);
         t.set(doorAt, f + 2, d, WasteKit.AIR);
         if (t.chance(0, 4, 0) < 0.7) {
            t.door(h.style == 1 ? Blocks.SPRUCE_DOOR : Blocks.DARK_OAK_DOOR, doorAt, f + 1, d, h.door.getOpposite(), number % 3 == 0);
         }
         t.set(doorAt, f, d, Blocks.COBBLESTONE);
         for (int a = -1; a <= 1; a++) {
            t.foot(doorAt + a, d + 1, Math.max(f, t.g(doorAt + a, d + 1)), foot);
            t.keep(doorAt + a, d + 1);
            t.keep(doorAt + a, d + 2);
            t.set(doorAt + a, f + 4, d + 1, CLOTH(number));
         }
         t.set(doorAt + 1, f + 3, d + 1, hung(number % 2 == 0));
      }
      this.fill(t, h, number, f, w, d);
      if (h.ruin) {
         this.broken(t, h, f, eaves);
      } else {
         this.roof(t, h, eaves, steps, planks, post);
         this.chimney(t, h, f, eaves);
      }
      this.gable(t, h, f, eaves);
   }

   private static Block CLOTH(int number) {
      return switch (number % 5) {
         case 0 -> Blocks.LIGHT_GRAY_WOOL;
         case 1 -> Blocks.BROWN_WOOL;
         case 2 -> Blocks.WHITE_WOOL;
         case 3 -> Blocks.GRAY_WOOL;
         default -> Blocks.BLACK_WOOL;
      };
   }

   private void window(Turn t, int u, int y, int v, Direction out, int number) {
      boolean front = out.getAxis() == t.front.getAxis();
      for (int h = 0; h < 2; h++) {
         t.set(u, y + h, v, t.chance(u, y + h, v) < 0.62 ? Blocks.GLASS_PANE.defaultBlockState() : Blocks.SPRUCE_FENCE.defaultBlockState());
      }
      for (int c = -1; c <= 1; c += 2) {
         int ou = front ? u + c : u + Integer.signum(u), ov = front ? v + Integer.signum(v) : v + c;
         if (t.chance(ou, y, ov) < 0.72 && t.g(ou, ov) < y) {
            t.shutter(number % 2 == 0 ? Blocks.SPRUCE_TRAPDOOR : Blocks.DARK_OAK_TRAPDOOR, ou, y, ov, out);
            t.shutter(number % 2 == 0 ? Blocks.SPRUCE_TRAPDOOR : Blocks.DARK_OAK_TRAPDOOR, ou, y + 1, ov, out);
         }
      }
   }

   /** Every roof one step up a block, an eave's width over the walls, with holes where the boards have gone. */
   private void roof(Turn t, House h, int eaves, Block steps, Block planks, Block post) {
      // along: the way the ridge runs; across: down to the eaves
      int along = h.gable ? h.d : h.w, across = h.gable ? h.w : h.d;
      for (int a = -along - 1; a <= along + 1; a++) {
         for (int c = -across - 1; c <= across + 1; c++) {
            int up = across + 1 - Math.abs(c), y = eaves + up, u = h.gable ? c : a, v = h.gable ? a : c;
            boolean end = Math.abs(a) == along;
            if (end && Math.abs(c) < across) {
               for (int i = eaves + 1; i < y; i++) {
                  t.set(u, i, v, c == 0 ? WasteKit.log(post, Y) : planks.defaultBlockState());
               }
            }
            double gone = t.k.noise(t.x(u, v), t.z(u, v), 5, 21);
            if (gone > 0.24 && gone < 0.33 && Math.abs(a) < along && up > 1) {
               t.set(u, y, v, t.k.chance(t.x(u, v), 6, t.z(u, v)) < 0.75 ? Blocks.GRAY_WOOL : Blocks.LIGHT_GRAY_WOOL); // mended with sailcloth
               continue;
            }
            if (gone > 0.33 && Math.abs(a) < along && up > 1) {
               if (gone < 0.38) {
                  t.set(u, y, v, WasteKit.slab(planks == Blocks.SPRUCE_PLANKS ? Blocks.SPRUCE_SLAB : Blocks.DARK_OAK_SLAB, false));
               }
               continue;
            }
            if (c == 0) {
               t.set(u, y, v, planks);
               t.set(u, y + 1, v, WasteKit.slab(planks == Blocks.SPRUCE_PLANKS ? Blocks.SPRUCE_SLAB : Blocks.DARK_OAK_SLAB, false));
            } else {
               Direction in = h.gable ? t.to(-Integer.signum(c), 0) : t.to(0, -Integer.signum(c));
               // boards from other houses: no roof here was mended twice with the same wood
               Block board = t.chance(u, 8, v) < 0.16 ? steps == Blocks.SPRUCE_STAIRS ? Blocks.DARK_OAK_STAIRS : Blocks.SPRUCE_STAIRS : steps;
               t.set(u, y, v, WasteKit.stair(board, in));
               if (up > 1) {
                  t.set(u, y - 1, v, WasteKit.under(steps, in.getOpposite()));
               }
            }
         }
      }
   }

   private void chimney(Turn t, House h, int f, int eaves) {
      int side = h.x % 3 == 0 ? 1 : -1, u = side * (h.w + 1), v = -1, top = eaves + (h.gable ? h.w : h.d) + 3;
      if (h.gable) {
         u = side * (h.w + 1);
         top = eaves + h.w + 2;
      }
      t.foot(u, v, f, WasteKit.of(Blocks.COBBLESTONE));
      WasteKit.Stuff brick = t.k.worn(Blocks.COBBLESTONE, Blocks.STONE_BRICKS, Blocks.CRACKED_STONE_BRICKS, Blocks.MUD_BRICKS);
      for (int y = f + 1; y <= top; y++) {
         t.set(u, y, v, brick);
         if (y <= f + 3) {
            t.foot(u, v - 1, f, WasteKit.of(Blocks.COBBLESTONE));
            t.foot(u, v + 1, f, WasteKit.of(Blocks.COBBLESTONE));
            t.set(u, y, v - 1, brick);
            t.set(u, y, v + 1, y == f + 3 && t.g(u, v + 1) < y ? WasteKit.stair(Blocks.COBBLESTONE_STAIRS, t.to(0, -1)) : brick.at(t.x(u, v + 1), y, t.z(u, v + 1)));
         }
      }
      t.set(u, top + 1, v, Blocks.COBBLESTONE_WALL);
      // the hearth inside
      t.set(side * h.w, f + 1, v, Blocks.CAMPFIRE.defaultBlockState().setValue(CampfireBlock.LIT, false));
      t.set(side * h.w, f + 2, v, WasteKit.under(Blocks.COBBLESTONE_STAIRS, t.to(side, 0)));
      t.set(side * h.w, f + 3, v, Blocks.CRACKED_STONE_BRICKS);
   }

   /** Roofless: walls broken down unevenly, the beams on the floor. */
   private void broken(Turn t, House h, int f, int eaves) {
      for (int u = -h.w; u <= h.w; u++) {
         for (int v = -h.d; v <= h.d; v++) {
            if (Math.abs(u) == h.w || Math.abs(v) == h.d) {
               boolean corner = Math.abs(u) == h.w && Math.abs(v) == h.d;
               int top = f + (corner ? 4 : 2) + (int) Math.round(2.2 * t.k.noise(t.x(u, v), t.z(u, v), 6, 33));
               for (int y = Math.max(f + 1, top + 1); y <= eaves + 1; y++) {
                  t.set(u, y, v, WasteKit.AIR);
               }
            }
         }
      }
      for (int i = 0; i < 4; i++) {
         t.set(-h.w + 1 + i, f + 1, -1, t.log(Blocks.STRIPPED_DARK_OAK_LOG, true));
      }
      t.set(-h.w + 2, f + 2, -1, t.log(Blocks.DARK_OAK_LOG, false));
   }

   /** Where the ash has come up to a gable, somebody has knocked it in: a way in from above, and a ladder down. */
   private void gable(Turn t, House h, int f, int eaves) {
      if (h.ruin || t.g(0, h.d + 1) <= f + 1 || h.gable) {
         return;
      }
      for (int side = -1; side <= 1; side += 2) {
         int g = t.g(side * (h.w + 1), 0), sill = h.storeys > 1 ? Math.max(g, f + 5) : Math.max(g, f + 3);
         if (g < sill - 1 || g < t.g(-side * (h.w + 1), 0)) {
            continue;
         }
         for (int y = sill + 1; y <= sill + 3; y++) {
            t.set(side * h.w, y, 0, WasteKit.AIR);
            t.set(side * (h.w + 1), y, 0, WasteKit.AIR);
         }
         t.set(side * h.w, sill, 0, Blocks.SPRUCE_PLANKS);
         t.keep(side * (h.w + 1), 0);
         t.keep(side * (h.w + 2), 0);
         if (h.storeys == 1) {
            for (int y = f + 1; y <= sill; y++) {
               t.set(side * h.w, y, 0, Blocks.SPRUCE_PLANKS);
               t.set(side * (h.w - 1), y, 0, WasteKit.ladder(t.to(-side, 0)));
            }
         }
         return;
      }
   }

   /** What is in them: every guest came for one night. */
   private void fill(Turn t, House h, int number, int f, int w, int d) {
      Block[] beds = {Blocks.BROWN_BED, Blocks.GRAY_BED, Blocks.LIGHT_GRAY_BED, Blocks.WHITE_BED, Blocks.BLACK_BED};
      int floor = f + 1, back = -d + 1;
      for (int s = 0; s < h.storeys; s++, floor += 5) {
         // beds, as many as go in, heads to the back wall
         for (int u = -w + 2; u <= w - 1; u += 2) {
            if (s == 0 && u > 0 || t.chance(u, floor, 1) < 0.2) {
               continue;
            }
            t.bed(beds[(number + u + 10) % 5], u, floor, back + 1, t.to(0, -1));
         }
         if (s == 0) {
            t.set(1, floor, 0, Blocks.SPRUCE_FENCE);
            t.set(1, floor + 1, 0, Blocks.BROWN_CARPET);
            t.set(2, floor, 0, WasteKit.stair(Blocks.SPRUCE_STAIRS, t.to(1, 0)));
            t.set(w - 1, floor, back, Blocks.BARREL);
            t.set(w - 1, floor + 1, back, candle(3, false));
            t.set(w - 2, floor, back, switch (number % 6) {
               case 0 -> Blocks.LOOM;
               case 1 -> Blocks.CAULDRON;
               case 2 -> Blocks.BOOKSHELF;
               case 3 -> Blocks.SMITHING_TABLE;
               case 4 -> Blocks.CARTOGRAPHY_TABLE;
               default -> Blocks.COMPOSTER;
            });
            t.set(-w + 1, floor, d - 1, Blocks.BARREL); // packed, and by the door
            t.set(-w + 1, floor + 1, d - 1, CLOTH(number + 2));
         } else {
            t.set(-w + 1, floor, d - 1, Blocks.BARREL);
            for (int u = -1; u <= 1; u++) {
               t.set(u, floor, 1, CLOTH_CARPET(number));
            }
            // the ladder up, in the corner by the door
            for (int y = floor - 5; y <= floor - 1; y++) {
               t.set(w - 1, y, d - 1, WasteKit.ladder(t.to(-1, 0)));
            }
         }
      }
      // each cache and find in a different house
      if (number == 3 || number == 8) {
         t.k.chest(t.x(-w + 1, 0), h.storeys > 1 ? f + 6 : f + 1, t.z(-w + 1, 0), t.to(1, 0), "cache");
      } else if (number == 12 || number == 0) {
         t.k.chest(t.x(-w + 1, 1), f + 1, t.z(-w + 1, 1), t.to(1, 0), number == 0 ? "ruin" : "cache");
      }
   }

   private static Block CLOTH_CARPET(int number) {
      return number % 2 == 0 ? Blocks.LIGHT_GRAY_CARPET : Blocks.BROWN_CARPET;
   }

   // ---------------------------------------------------------------- the cellar street

   private static final int[][] CELLARS = {
         // x0, z0, x1, z1: the way along, the way down, the three cellars, the tap room, the store
         {-38, 11, -17, 13}, {-19, 11, -17, 30}, {-40, 9, -34, 13}, {-20, 8, -15, 13}, {-21, 27, -15, 32}, {-29, 15, -23, 20}, {-14, 19, -10, 24}};

   private void cellar(WasteKit k, int f) {
      int c = f - CELLAR;
      Set<Long> open = new HashSet<>();
      for (int[] r : CELLARS) {
         for (int x = r[0]; x <= r[2]; x++) {
            for (int z = r[1]; z <= r[3]; z++) {
               open.add((long) x << 32 | z & 0xFFFFFFFFL);
            }
         }
      }
      // the two doors off the street
      open.add((long) -26 << 32 | 14 & 0xFFFFFFFFL);
      open.add((long) -25 << 32 | 14 & 0xFFFFFFFFL);
      open.add((long) -16 << 32 | 21 & 0xFFFFFFFFL);
      open.add((long) -15 << 32 | 21 & 0xFFFFFFFFL);
      WasteKit.Stuff wall = k.worn(Blocks.MUD_BRICKS, Blocks.MUD_BRICKS, Blocks.COBBLESTONE, Blocks.PACKED_MUD), floor = k.worn(Blocks.COBBLESTONE, Blocks.GRAVEL, Blocks.PACKED_MUD);
      for (long at : open) {
         int x = (int) (at >> 32), z = (int) at;
         for (int a = -1; a <= 1; a++) {
            for (int b = -1; b <= 1; b++) {
               if (!open.contains((long) (x + a) << 32 | (z + b) & 0xFFFFFFFFL)) {
                  for (int y = c; y <= c + 4; y++) {
                     k.set(x + a, y, z + b, wall);
                  }
               }
            }
         }
         k.set(x, c, z, floor);
         k.clear(x, z, c + 1, c + 3);
         k.set(x, c + 4, z, WasteKit.log(Blocks.STRIPPED_SPRUCE_LOG, x % 4 == 0 ? Direction.Axis.Z : Direction.Axis.X));
      }
      // house fronts below as above: doors that were painted on, lamps, a bench
      for (int x = -36; x <= -21; x += 5) {
         k.set(x, c + 3, 12, hung(x % 2 == 0));
      }
      for (int z = 16; z <= 28; z += 6) {
         k.set(-18, c + 3, z, hung(z % 4 == 0));
      }
      for (int x : new int[] {-31, -30, -23}) {
         k.set(x, c + 1, 11, WasteKit.stair(Blocks.SPRUCE_STAIRS, N));
      }
      for (int z = 11; z <= 13; z += 2) {
         k.set(-28, c + 1, z, WasteKit.log(Blocks.DARK_OAK_LOG, Y));
         k.set(-28, c + 2, z, WasteKit.log(Blocks.DARK_OAK_LOG, Y));
         k.set(-28, c + 3, z, WasteKit.log(Blocks.DARK_OAK_LOG, Y));
      }
      // the tap room under the lane
      for (int z = 17; z <= 19; z++) {
         k.set(-27, c + 1, z, WasteKit.slab(Blocks.DARK_OAK_SLAB, true));
         k.set(-29, c + 1, z, Blocks.BARREL);
         k.set(-29, c + 2, z, z == 18 ? candle(3, true) : Blocks.BARREL.defaultBlockState());
      }
      k.set(-27, c + 2, 18, candle(1, true));
      k.set(-24, c + 1, 19, Blocks.SPRUCE_FENCE);
      k.set(-24, c + 2, 19, Blocks.GRAY_CARPET);
      k.set(-23, c + 1, 19, WasteKit.stair(Blocks.SPRUCE_STAIRS, E));
      k.set(-25, c + 3, 18, hung(true));
      // the store: beds one over the other for those who could not pay for a window
      Turn t = new Turn(k, -12, 21, S);
      t.bed(Blocks.GRAY_BED, t.x(0, 0) == -12 ? 1 : 1, c + 1, 2, S);
      t.bed(Blocks.BROWN_BED, -1, c + 1, 2, S);
      k.set(-10, c + 1, 19, Blocks.BARREL);
      k.set(-10, c + 2, 19, candle(2, true));
      k.chest(-11, c + 1, 19, S, "ruin");
      k.chest(-40, c + 1, 10, E, "cache");
      k.set(-20, c + 1, 8, Blocks.BARREL);
      k.set(-15, c + 1, 32, Blocks.BARREL);
      k.set(-15, c + 2, 32, Blocks.BARREL);
      k.set(-16, c + 1, 32, Blocks.CAULDRON);
   }

   /** From each of the three cellars up into its house; called after the houses, whose floors they go through. */
   private void ladders(WasteKit k, int f) {
      int c = f - CELLAR;
      for (int[] at : new int[][] {{-34, 9}, {-15, 9}, {-15, 28}}) {
         for (int y = c + 1; y <= f; y++) {
            k.set(at[0], y, at[1], WasteKit.ladder(W));
            k.set(at[0] + 1, y, at[1], y == f ? Blocks.SPRUCE_PLANKS : Blocks.MUD_BRICKS);
         }
         k.clear(at[0], at[1], f + 1, f + 3);
      }
   }

   // ---------------------------------------------------------------- the inn

   private static final int INN_X = 0, INN_Z = -13, INN_W = 7, INN_D = 6;
   /** How far each storey leans over the one below: along the street and out over it. */
   private static final int[] LEAN = {0, 1, 2, 3}, OUT = {0, 1, 1, 1};

   private void inn(WasteKit k, int f) {
      Turn t = new Turn(k, INN_X, INN_Z, S);
      // u runs west here, v south
      WasteKit.Stuff foot = k.worn(Blocks.COBBLESTONE, Blocks.COBBLESTONE, Blocks.MOSSY_COBBLESTONE, Blocks.ANDESITE);
      WasteKit.Stuff[] walls = {k.worn(Blocks.COBBLESTONE, Blocks.STONE_BRICKS, Blocks.ANDESITE), k.worn(Blocks.MUD_BRICKS, Blocks.MUD_BRICKS, Blocks.PACKED_MUD), k.worn(Blocks.SPRUCE_PLANKS, Blocks.SPRUCE_PLANKS, Blocks.STRIPPED_SPRUCE_WOOD)};
      for (int s = 0; s < 3; s++) {
         int base = f + 5 * s;
         for (int a = -INN_W; a <= INN_W; a++) {
            for (int b = -INN_D; b <= INN_D; b++) {
               int u = a - LEAN[s], v = b + OUT[s];
               boolean edge = Math.abs(a) == INN_W || Math.abs(b) == INN_D, corner = Math.abs(a) == INN_W && Math.abs(b) == INN_D;
               t.keep(u, v);
               if (s == 0) {
                  t.foot(u, v, f, foot);
               }
               t.set(u, base, v, edge ? s == 0 ? foot.at(t.x(u, v), base, t.z(u, v)) : t.log(Blocks.DARK_OAK_LOG, Math.abs(b) == INN_D) : k.worn(Blocks.DARK_OAK_PLANKS, Blocks.SPRUCE_PLANKS).at(t.x(u, v), base, t.z(u, v)));
               for (int y = base + 1; y <= base + 5; y++) {
                  boolean stud = corner || Math.abs(b) == INN_D && a % 4 == 0 && s > 0 || Math.abs(a) == INN_W && b == 0;
                  t.set(u, y, v, !edge ? WasteKit.AIR : stud ? WasteKit.log(Blocks.DARK_OAK_LOG, Y) : walls[s].at(t.x(u, v), y, t.z(u, v)));
               }
            }
         }
         // windows: lit ones in the storeys above
         for (int a : new int[] {-6, -2, 2, 6}) {
            for (int side = -1; side <= 1; side += 2) {
               if (s == 0 && side > 0 && Math.abs(a) == 2) {
                  continue;
               }
               this.window(t, a - LEAN[s], base + 2, side * INN_D + OUT[s], t.to(0, side), a + 6);
            }
         }
         for (int b : new int[] {-3, 3}) {
            this.window(t, INN_W - LEAN[s], base + 2, b + OUT[s], t.to(1, 0), s);
            this.window(t, -INN_W - LEAN[s], base + 2, b + OUT[s], t.to(-1, 0), s);
         }
         // what carries the storey that leans out
         if (s > 0) {
            for (int a = -INN_W; a <= INN_W; a += 2) {
               if (OUT[s] > OUT[s - 1]) {
                  t.set(a - LEAN[s], base - 1, INN_D + OUT[s], WasteKit.under(Blocks.DARK_OAK_STAIRS, t.to(0, -1)));
               }
            }
            for (int b = -INN_D; b <= INN_D; b += 2) {
               t.set(-INN_W - LEAN[s], base - 1, b + OUT[s], WasteKit.under(Blocks.DARK_OAK_STAIRS, t.to(1, 0)));
            }
         }
      }
      this.innRoof(t, f + 15);
      this.innStairs(t, f);
      this.innRooms(t, f);
      // the door, wide, with a cloth over it and lamps
      for (int u = 0; u <= 1; u++) {
         t.set(u, f + 3, INN_D, Blocks.DARK_OAK_PLANKS);
         t.door(Blocks.DARK_OAK_DOOR, u, f + 1, INN_D, N, true);
      }
      for (int u = -1; u <= 2; u++) {
         t.set(u, f, INN_D + 1, foot);
         t.set(u, f, INN_D + 2, foot);
      }
      t.set(-1, f + 3, INN_D + 1, hung(true));
      t.set(2, f + 3, INN_D + 1, hung(true));
      t.set(-1, f + 4, INN_D + 1, Blocks.DARK_OAK_PLANKS);
      t.set(2, f + 4, INN_D + 1, Blocks.DARK_OAK_PLANKS);
      // the sign: a bed
      for (int v = INN_D + 2; v <= INN_D + 4; v++) {
         t.set(-6, f + 9, v, Blocks.DARK_OAK_FENCE);
      }
      t.set(-6, f + 8, INN_D + 4, Blocks.CHAIN);
      t.set(-6, f + 7, INN_D + 4, Blocks.WHITE_WOOL);
      t.set(-6, f + 8, INN_D + 3, Blocks.CHAIN);
      t.set(-6, f + 7, INN_D + 3, Blocks.DARK_OAK_PLANKS);
   }

   /** Two up for every one in; the ridge leans as the house does. */
   private void innRoof(Turn t, int floor) {
      int lean = LEAN[3], out = OUT[3], half = INN_D + 1;
      for (int a = -INN_W - 1; a <= INN_W + 1; a++) {
         for (int c = -half; c <= half; c++) {
            int up = half - Math.abs(c), y = floor + 2 * up, u = a - lean, v = c + out;
            boolean end = Math.abs(a) == INN_W, over = Math.abs(a) > INN_W;
            if (!over && Math.abs(c) < half) {
               t.set(u, floor, v, Math.abs(c) == INN_D ? t.log(Blocks.DARK_OAK_LOG, true) : Blocks.DARK_OAK_PLANKS.defaultBlockState());
               for (int i = floor + 1; i < y; i++) {
                  t.set(u, i, v, end ? c == 0 || Math.abs(c) == 3 ? WasteKit.log(Blocks.DARK_OAK_LOG, Y) : Blocks.SPRUCE_PLANKS.defaultBlockState() : WasteKit.AIR);
               }
            }
            Direction in = t.to(0, -Integer.signum(c == 0 ? 1 : c));
            if (c == 0) {
               t.set(u, y - 1, v, Blocks.DARK_OAK_PLANKS);
               t.set(u, y, v, Blocks.DARK_OAK_PLANKS);
               t.set(u, y + 1, v, WasteKit.slab(Blocks.DARK_OAK_SLAB, false));
            } else {
               double gone = t.k.noise(t.x(u, v), t.z(u, v), 6, 22);
               boolean cloth = gone > 0.3 && gone < 0.42 && !end && !over;
               t.set(u, y + 1, v, cloth ? Blocks.GRAY_WOOL.defaultBlockState() : gone >= 0.42 && !end && !over && up > 0 ? WasteKit.AIR : WasteKit.stair(t.chance(u, 8, v) < 0.12 ? Blocks.SPRUCE_STAIRS : Blocks.DARK_OAK_STAIRS, in));
               t.set(u, y, v, t.k.worn(Blocks.DARK_OAK_PLANKS, Blocks.DARK_OAK_PLANKS, Blocks.SPRUCE_PLANKS));
               if (up > 0) {
                  t.set(u, y - 1, v, WasteKit.under(Blocks.DARK_OAK_STAIRS, in.getOpposite()));
               }
            }
         }
      }
      // a round eye in each gable
      for (int side = -1; side <= 1; side += 2) {
         for (int b = -1; b <= 1; b += 2) {
            for (int h = 3; h <= 4; h++) {
               t.set(side * INN_W - lean, floor + h, b + out, Blocks.GLASS_PANE);
            }
         }
      }
      // two dormers over the street, each at a height of its own
      for (int[] at : new int[][] {{-4, 5}, {3, 4}}) {
         int m = at[0] - lean, low = floor + at[1];
         for (int v = 1; v <= INN_D - 1; v++) {
            int slope = floor + 2 * (half - v) + 1;
            for (int a = -1; a <= 1; a++) {
               for (int h = 0; h <= 3; h++) {
                  if (v == INN_D - 1) {
                     t.set(m + a, low + h, v + out, h == 0 || h == 3 ? Blocks.DARK_OAK_PLANKS.defaultBlockState() : a == 0 ? Blocks.GLASS_PANE.defaultBlockState() : WasteKit.log(Blocks.DARK_OAK_LOG, Y));
                  } else if (h > 0) {
                     t.set(m + a, low + h, v + out, WasteKit.AIR);
                  }
               }
            }
            for (int side = -1; side <= 1; side += 2) {
               for (int h = 0; h <= 3; h++) {
                  if (low + h > slope && v < INN_D - 1) {
                     t.set(m + side * 2, low + h, v + out, Blocks.SPRUCE_PLANKS);
                  }
               }
            }
         }
         for (int v = 1; v <= INN_D; v++) {
            t.set(m, low + 5, v + out, Blocks.DARK_OAK_PLANKS);
            t.set(m, low + 6, v + out, WasteKit.slab(Blocks.DARK_OAK_SLAB, false));
            for (int side = -1; side <= 1; side += 2) {
               t.set(m + side * 2, low + 4, v + out, WasteKit.stair(Blocks.DARK_OAK_STAIRS, t.to(-side, 0)));
               t.set(m + side, low + 5, v + out, WasteKit.stair(Blocks.DARK_OAK_STAIRS, t.to(-side, 0)));
               t.set(m + side, low + 4, v + out, Blocks.DARK_OAK_PLANKS);
            }
            t.set(m, low + 4, v + out, Blocks.DARK_OAK_PLANKS);
         }
      }
      // the chimney, three times mended, each time a little to the side
      int cu = 4;
      for (int y = floor + 1; y <= floor + 19; y++) {
         int shift = y > floor + 17 ? 1 : 0;
         t.set(cu + shift, y, -2, t.k.worn(Blocks.STONE_BRICKS, Blocks.CRACKED_STONE_BRICKS, Blocks.COBBLESTONE, Blocks.MUD_BRICKS));
         t.set(cu + shift, y, -3, t.k.worn(Blocks.STONE_BRICKS, Blocks.CRACKED_STONE_BRICKS, Blocks.COBBLESTONE, Blocks.MUD_BRICKS));
      }
      t.set(cu + 1, floor + 20, -2, Blocks.COBBLESTONE_WALL);
      t.set(cu + 1, floor + 20, -3, Blocks.COBBLESTONE_WALL);
   }

   /** Three flights, two blocks wide: along the back wall twice, then back over the middle of the house. */
   private void innStairs(Turn t, int f) {
      this.flight(t, f, 6, -1, -4);
      this.flight(t, f + 5, 0, -1, -4);
      this.flight(t, f + 10, -5, 1, -1);
   }

   /** Five steps from u onwards in the way `go`, in the rows v and v + 1. */
   private void flight(Turn t, int floor, int from, int go, int v) {
      for (int lane = v; lane <= v + 1; lane++) {
         for (int i = 1; i <= 5; i++) {
            int u = from + go * i;
            for (int y = floor + i + 1; y <= floor + Math.min(9, i + 4); y++) {
               t.set(u, y, lane, WasteKit.AIR);
            }
            t.set(u, floor + i, lane, WasteKit.stair(Blocks.SPRUCE_STAIRS, t.to(go, 0)));
            if (i > 1) {
               t.set(u, floor + i - 1, lane, WasteKit.under(Blocks.SPRUCE_STAIRS, t.to(-go, 0)));
            }
         }
      }
      for (int i = 1; i <= 4; i++) {
         t.set(from + go * i, floor + 6, v + 2, Blocks.DARK_OAK_FENCE); // a rail round the hole
      }
   }

   private void innRooms(Turn t, int f) {
      // the tap room: a bar, kegs, tables, a fire that is still warm
      int y = f + 1;
      for (int v = -1; v <= 3; v++) {
         t.set(-4, y, v, v == -1 ? Blocks.DARK_OAK_PLANKS.defaultBlockState() : WasteKit.slab(Blocks.DARK_OAK_SLAB, true));
         if (v != 1) {
            t.set(-6, y, v, WasteKit.log(Blocks.STRIPPED_SPRUCE_LOG, Direction.Axis.X));
            t.set(-6, y + 1, v, v % 2 == 0 ? Blocks.BARREL : Blocks.BOOKSHELF);
         }
      }
      t.set(-4, y + 1, 0, candle(3, true));
      t.set(-4, y + 1, 3, Blocks.BREWING_STAND);
      for (int[] at : new int[][] {{3, 0}, {4, 3}, {-1, 1}}) {
         t.set(at[0], y, at[1], Blocks.DARK_OAK_FENCE);
         t.set(at[0], y + 1, at[1], Blocks.LIGHT_GRAY_CARPET);
         t.set(at[0] + 1, y, at[1], WasteKit.stair(Blocks.SPRUCE_STAIRS, t.to(1, 0)));
         t.set(at[0] - 1, y, at[1], WasteKit.stair(Blocks.SPRUCE_STAIRS, t.to(-1, 0)));
      }
      t.set(INN_W, y, 1, Blocks.CAMPFIRE.defaultBlockState().setValue(CampfireBlock.LIT, false));
      t.set(INN_W, y + 1, 1, WasteKit.AIR);
      t.set(INN_W, y + 2, 1, Blocks.CRACKED_STONE_BRICKS);
      for (int h = 0; h <= 3; h++) {
         t.foot(INN_W + 1, 1, f, WasteKit.of(Blocks.COBBLESTONE));
         t.set(INN_W + 1, y + h, 1, Blocks.CRACKED_STONE_BRICKS);
      }
      t.set(1, f + 4, 1, hung(true));
      t.set(-3, f + 4, 2, hung(true));
      // two storeys of rooms by the night: thin walls, a bed in each, a door on the passage
      Block[] beds = {Blocks.BROWN_BED, Blocks.GRAY_BED, Blocks.WHITE_BED};
      for (int s = 1; s <= 2; s++) {
         int base = f + 5 * s + 1, front = INN_D + OUT[s] - 1, line = s == 1 ? 1 : 2;
         int lo = -INN_W - LEAN[s] + 1, hi = INN_W - LEAN[s] - 1;
         for (int u = lo; u <= hi; u++) {
            for (int h = 0; h < 4; h++) {
               t.set(u, base + h, line, Blocks.SPRUCE_PLANKS);
            }
         }
         for (int r = 0; r < 3; r++) {
            int u0 = lo + r * 4 + (r == 2 ? 1 : 0);
            if (r > 0) {
               for (int v = line; v <= front; v++) {
                  for (int h = 0; h < 4; h++) {
                     t.set(u0 - 1, base + h, v, Blocks.SPRUCE_PLANKS);
                  }
               }
            }
            t.door(Blocks.SPRUCE_DOOR, u0 + 1, base, line, t.to(0, 1), r == 1);
            t.bed(beds[r], u0 + 2, base, front - 1, t.to(0, 1));
            t.set(u0, base, front, Blocks.BARREL);
            t.set(u0, base + 1, front, candle(1 + r, r != 1));
         }
         t.set(LEAN[s] == 1 ? 3 : 2, base + 3, line - 1, hung(true));
      }
      // under the roof: the desk with the book, where the last of them kept the house
      int a = f + 16, lean = LEAN[3], out = OUT[3];
      t.set(-6, a, out + 1, Blocks.LECTERN.defaultBlockState().setValue(LecternBlock.FACING, t.to(1, 0)));
      t.set(-6, a, out - 1, Blocks.BOOKSHELF);
      t.set(-6, a + 1, out - 1, candle(4, true));
      t.set(-7, a, out - 2, Blocks.BOOKSHELF);
      for (int u = -4; u <= -2; u++) {
         for (int v = out + 1; v <= out + 2; v++) {
            t.set(u, a, v, Blocks.GRAY_CARPET);
         }
      }
      t.set(-2 - lean, a + 9, out, Blocks.CHAIN);
      t.set(-2 - lean, a + 8, out, Blocks.CHAIN);
      t.set(-2 - lean, a + 7, out, hung(true));
      t.k.chest(t.x(-9, out), a, t.z(-9, out), t.to(1, 0), "hall");
      t.set(-8, a, out + 3, Blocks.BARREL);
   }

   // ---------------------------------------------------------------- tents and fires

   private void tent(WasteKit k, int[] at, int number) {
      Turn t = new Turn(k, at[0], at[1], at[2] == 0 ? E : S);
      WasteKit.Stuff cloth = switch (number % 3) {
         case 0 -> k.worn(Blocks.LIGHT_GRAY_WOOL, Blocks.LIGHT_GRAY_WOOL, Blocks.WHITE_WOOL, Blocks.GRAY_WOOL);
         case 1 -> k.worn(Blocks.BROWN_WOOL, Blocks.BROWN_WOOL, Blocks.GRAY_WOOL);
         default -> k.worn(Blocks.GRAY_WOOL, Blocks.LIGHT_GRAY_WOOL, Blocks.GRAY_WOOL);
      };
      int base = Integer.MIN_VALUE;
      for (int u = -3; u <= 3; u++) {
         for (int v = -3; v <= 3; v++) {
            base = Math.max(base, t.g(u, v));
         }
      }
      boolean down = number == 2 || number == 6;
      for (int v = -3; v <= 3; v++) {
         for (int u = -3; u <= 3; u++) {
            t.foot(u, v, base, k.worn(Blocks.COARSE_DIRT, Blocks.PACKED_MUD, Blocks.GRAVEL));
            t.keep(u, v);
            int up = 4 - Math.abs(u);
            if (u == 0) {
               if (!down || v < 1) {
                  t.set(0, base + 4, v, t.log(Blocks.STRIPPED_SPRUCE_LOG, false));
               }
            } else if (!(down && v > 0 && up > 1) && t.chance(u, 3, v) > 0.07) {
               t.set(u, base + up, v, cloth);
            }
         }
      }
      for (int y = 1; y <= 3; y++) {
         t.set(0, base + y, -3, Blocks.SPRUCE_FENCE);
         if (!down) {
            t.set(0, base + y, 3, Blocks.SPRUCE_FENCE);
         }
      }
      t.bed(number % 2 == 0 ? Blocks.BROWN_BED : Blocks.GRAY_BED, 1, base + 1, -1, t.to(0, -1));
      t.set(-1, base + 1, -2, Blocks.BARREL);
      if (!down) {
         t.set(0, base + 3, 0, hung(number % 3 == 0));
      }
      if (number == 1 || number == 7) {
         k.chest(t.x(-1, -1), base + 1, t.z(-1, -1), t.to(1, 0), number == 1 ? "cache" : "ruin");
      }
   }

   private void fires(WasteKit k) {
      for (int[] at : new int[][] {{2, -34}, {36, 34}, {-4, 38}}) {
         int g = k.g(at[0], at[1]);
         k.foot(at[0], at[1], g, WasteKit.of(Blocks.COBBLESTONE));
         k.set(at[0], g + 1, at[1], Blocks.CAMPFIRE.defaultBlockState().setValue(CampfireBlock.LIT, false));
         k.keep(at[0], at[1]);
      }
   }

   private void guards(WasteKit k, int f) {
      k.guard(0, 30, f + 1, 0);
      k.guard(0, 10, f + 1, 2);
      k.guard(0, 2, f + 1, 8);
      k.guard(1, 6, f + 16, INN_Z + 2);
      k.guard(1, 3, f + 11, INN_Z);
      k.guard(2, -32, f - CELLAR + 1, 12);
      k.guard(2, -26, f - CELLAR + 1, 18);
      k.guard(2, -18, f - CELLAR + 1, 25);
      k.guard(3, 1, k.g(1, -36) + 1, -37);
      k.guard(3, -10, k.g(-10, -37) + 1, -38);
   }
}
