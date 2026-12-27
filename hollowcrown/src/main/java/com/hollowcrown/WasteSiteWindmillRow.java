package com.hollowcrown;

import java.util.List;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

/**
 * Windmill Row (docs/overhaul/WASTELAND.md, section 6): three mills on a crest, their sails turned to the west wind. The middle one is
 * the tallest, with a gallery round it; the northern one is small; of the southern one only the foot stands, its cap and sails lie down the slope.
 */
final class WasteSiteWindmillRow extends WasteSite {
   private static final Direction N = Direction.NORTH, E = Direction.EAST, S = Direction.SOUTH, W = Direction.WEST;
   private static final Direction.Axis X = Direction.Axis.X, Y = Direction.Axis.Y, Z = Direction.Axis.Z;
   private static final int CREST = 7;
   private static final int MID = 0, SMALL = -26, FELL = 25;

   WasteSiteWindmillRow() {
      super("windmill-row");
   }

   @Override
   Waste.Rank rank() {
      return Waste.Rank.MAJOR;
   }

   /** A long dune from north to south, steeper on its lee side, level on top where the mills stand. */
   @Override
   double ground(double dx, double dz, double land) {
      double side = dx < 0 ? Terrain.smooth(9, 38, -dx) : Terrain.smooth(9, 32, dx), end = Terrain.smooth(30, 58, Math.abs(dz));
      double here = Math.floor(this.middle()) + 0.1 + CREST * (1 - side) * (1 - end);
      double s = Terrain.smooth(30, this.reach + 24, Math.hypot(dx, dz));
      return here * (1 - s) + (land + CREST * (1 - side) * (1 - end)) * s;
   }

   @Override
   List<Guards> companies() {
      return List.of(new Guards(false, WasteHostiles.IMP, WasteHostiles.IMP, WasteHostiles.IMP), new Guards(false, WasteHostiles.MUMMY, WasteHostiles.MUMMY));
   }

   /** The wind takes flour, or ash, off the crest. */
   @Override
   void seen(ServerLevel level) {
      double y = this.middle() + CREST + 21;
      for (ServerPlayer player : level.players()) {
         double far = Math.hypot(player.getX() - this.x, player.getZ() - this.z);
         if (far > 30 && far < 200) {
            level.sendParticles(player, new BlockParticleOption(ParticleTypes.BLOCK, Blocks.WHITE_WOOL.defaultBlockState()), true, this.x - 6.0, y, this.z + 0.5, 3, 0.3, 5.0, 5.0, 0.02);
         }
      }
   }

   @Override
   void build(WasteKit k) {
      this.path(k);
      this.mill(k, MID, 20, 5.7, 3.7, 12, 38, true);
      this.mill(k, SMALL, 14, 4.8, 3.4, 9, 20, false);
      this.fallen(k);
      this.yard(k);
      this.guards(k);
      k.drifts(0.6);
   }

   private void path(WasteKit k) {
      WasteKit.Stuff stone = k.worn(Blocks.COBBLESTONE, Blocks.GRAVEL, Blocks.COARSE_DIRT, Blocks.GRAVEL);
      for (int z = -30; z <= 34; z++) {
         int mid = 9 + (int) Math.round(1.5 * Math.sin(z * 0.17));
         for (int x = mid - 1; x <= mid + 1; x++) {
            this.tread(k, x, z, stone);
         }
      }
      for (int at : new int[] {MID, SMALL, FELL}) {
         for (int x = 5; x <= 9; x++) {
            this.tread(k, x, at, stone);
            this.tread(k, x, at + 1, stone);
         }
      }
      // down the lee side
      for (int x = 10; x <= 40; x++) {
         int z = 4 + (int) Math.round(2 * Math.sin(x * 0.16));
         this.tread(k, x, z, stone);
         this.tread(k, x, z + 1, stone);
      }
   }

   private void tread(WasteKit k, int x, int z, WasteKit.Stuff stone) {
      if (k.chance(x, 4, z) < 0.85) {
         k.set(x, k.g(x, z), z, stone);
         if (k.noise(x, z, 6, 3) < 0.3) {
            k.set(x, k.g(x, z) + 1, z, WasteKit.AIR);
         }
         k.keep(x, z);
      }
   }

   // ---------------------------------------------------------------- a mill

   /** The wall's distance from the middle at a height above the floor. */
   private static double round(double h, int high, double foot, double head) {
      return foot + (head - foot) * h / high;
   }

   private static WasteKit.Stuff board(WasteKit k) {
      return k.worn(Blocks.SPRUCE_PLANKS, Blocks.SPRUCE_PLANKS, Blocks.STRIPPED_SPRUCE_WOOD, Blocks.DARK_OAK_PLANKS);
   }

   private void body(WasteKit k, int cz, int f, int high, double foot, double head, int top) {
      WasteKit.Stuff stone = k.worn(Blocks.COBBLESTONE, Blocks.COBBLESTONE, Blocks.ANDESITE, Blocks.MOSSY_COBBLESTONE), wood = board(k);
      int r = (int) Math.ceil(foot) + 1;
      for (int x = -r; x <= r; x++) {
         for (int z = -r; z <= r; z++) {
            double d = Math.hypot(x, z);
            if (d > foot + 0.3) {
               continue;
            }
            k.keep(x, cz + z);
            k.foot(x, cz + z, f, d > foot - 0.9 ? stone : k.worn(Blocks.SPRUCE_PLANKS, Blocks.COBBLESTONE));
            for (int h = 1; h <= high; h++) {
               double out = round(h, high, foot, head) + 0.3;
               if (d > out) {
                  continue;
               }
               boolean wall = d > out - 1.15, floor = h % 5 == 0;
               if (wall && h > top + 1.8 * k.noise(x * 1.6, cz + z * 1.6, 4, 5)) {
                  continue; // broken off
               }
               if (wall) {
                  k.set(x, f + h, cz + z, h <= 5 ? stone.at(x, f + h, cz + z) : h == 6 || floor ? Blocks.DARK_OAK_PLANKS.defaultBlockState()
                        : Math.min(Math.abs(x), Math.abs(z)) == 0 || Math.abs(Math.abs(x) - Math.abs(z)) == 0 ? WasteKit.log(Blocks.STRIPPED_DARK_OAK_LOG, Y) : wood.at(x, f + h, cz + z));
               } else {
                  k.set(x, f + h, cz + z, floor && h <= top && (h < top - 2 || top >= high) ? Blocks.SPRUCE_PLANKS.defaultBlockState() : WasteKit.AIR);
               }
            }
         }
      }
      // the shaft in the middle, and the ladder on it
      for (int h = 1; h <= Math.min(high, top + 2); h++) {
         k.set(0, f + h, cz, WasteKit.log(Blocks.STRIPPED_SPRUCE_LOG, Y));
         if (h <= (top >= high ? high / 5 * 5 : Math.max(1, (top - 2) / 5 * 5))) {
            k.set(1, f + h, cz, WasteKit.ladder(E));
         }
      }
      // the door, to the lee
      int w = (int) Math.round(foot);
      for (int x = w - 1; x <= w + 1; x++) {
         k.set(x, f + 1, cz, WasteKit.AIR);
         k.set(x, f + 2, cz, WasteKit.AIR);
      }
      BlockState door = Blocks.SPRUCE_DOOR.defaultBlockState().setValue(DoorBlock.FACING, W).setValue(DoorBlock.OPEN, true);
      k.set(w, f + 1, cz, door.setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER));
      k.set(w, f + 2, cz, door.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER));
      k.foot(w + 1, cz, f, stone);
      k.foot(w + 1, cz + 1, f, stone);
      k.foot(w + 1, cz - 1, f, stone);
   }

   private void mill(WasteKit k, int cz, int high, double foot, double head, int arm, double angle, boolean gallery) {
      int f = k.g(0, cz);
      this.body(k, cz, f, high, foot, head, high + 9);
      // slits
      for (int h = 8; h < high; h += 5) {
         int at = (int) Math.round(round(h, high, foot, head));
         for (int[] d : new int[][] {{0, 1}, {0, -1}, {1, 0}}) {
            for (int out = at - 1; out <= at + 1; out++) {
               for (int up = 0; up <= 1; up++) {
                  int x = d[0] * out, z = cz + d[1] * out;
                  if (k.solid(x, f + h + up, z)) {
                     k.set(x, f + h + up, z, d[0] == 1 || out != at ? WasteKit.AIR : Blocks.GLASS_PANE.defaultBlockState());
                  }
               }
            }
         }
      }
      // the cap, a boat turned over
      int c = f + high;
      for (int x = -7; x <= 6; x++) {
         for (int z = -6; z <= 6; z++) {
            double d = Math.hypot(x / 1.18, z);
            for (int h = 0; h <= 6; h++) {
               double out = (head + 1.3) * Math.sqrt(Math.max(0, 1 - Math.pow(h / 6.6, 2)));
               if (d <= out) {
                  boolean shell = d > out - 1.25 || h >= 5;
                  double gone = k.noise(x + 40, cz + z, 4, 8);
                  if (h == 0) {
                     k.set(x, c, cz + z, d < head - 0.8 ? Blocks.SPRUCE_PLANKS : Blocks.DARK_OAK_PLANKS);
                  } else if (shell && (gone < 0.5 || h < 2)) {
                     k.set(x, c + h, cz + z, h == 1 ? WasteKit.log(Blocks.DARK_OAK_LOG, Math.abs(x) > Math.abs(z) ? Z : X) : k.worn(Blocks.DARK_OAK_PLANKS, Blocks.DARK_OAK_PLANKS, Blocks.SPRUCE_PLANKS).at(x, c + h, cz + z));
                  } else {
                     k.set(x, c + h, cz + z, WasteKit.AIR);
                  }
               }
            }
         }
      }
      k.set(1, c, cz, WasteKit.ladder(E));
      k.set(0, c, cz, WasteKit.log(Blocks.STRIPPED_SPRUCE_LOG, Y));
      // a hatch to look out of, on the lee side
      int back = (int) Math.floor((head + 1.3) * 1.18);
      for (int x = 3; x <= back + 1; x++) {
         for (int z = -1; z <= 1; z++) {
            for (int h = 1; h <= 3; h++) {
               k.set(x, c + h, cz + z, WasteKit.AIR);
            }
         }
      }
      // the axle and the sails
      int hub = c + 2, plane = -(int) Math.ceil((head + 1.3) * 1.18) - 1;
      for (int x = plane - 1; x <= 0; x++) {
         k.set(x, hub, cz, WasteKit.log(Blocks.STRIPPED_DARK_OAK_LOG, X));
      }
      k.set(0, c + 1, cz, WasteKit.log(Blocks.STRIPPED_SPRUCE_LOG, Y));
      for (int z = -1; z <= 1; z++) {
         for (int y = -1; y <= 1; y++) {
            if (z != 0 || y != 0) {
               k.set(plane + 2, hub + y, cz + z, WasteKit.log(Blocks.DARK_OAK_LOG, X)); // the brake wheel
            }
         }
      }
      for (int i = 0; i < 4; i++) {
         double a = Math.toRadians(angle + 90 * i);
         this.sail(k, arm, i * 31 + cz, (along, side, spar) -> new int[] {plane, (int) Math.round(hub + Math.sin(a) * along + Math.cos(a) * side), (int) Math.round(cz + Math.cos(a) * along - Math.sin(a) * side)});
      }
      if (gallery) {
         this.gallery(k, cz, f, high, foot, head);
      }
      this.inside(k, cz, f, high, gallery);
   }

   private interface Lay {
      int[] at(double along, double side, boolean spar);
   }

   /** One arm: the spar, a lattice behind it on one side, and on that what the wind has left of the cloth. */
   private void sail(WasteKit k, int arm, int salt, Lay lay) {
      for (double side = 0.9; side <= 3.2; side += 0.45) {
         for (double along = 2.6; along <= arm; along += 0.45) {
            int[] at = lay.at(along, side, false);
            double torn = k.noise(along * 2 + salt, side * 2 + salt, 4.2, 12) + 0.55 * along / arm;
            if (torn < 0.62) {
               k.set(at[0], at[1], at[2], k.worn(Blocks.WHITE_WOOL, Blocks.WHITE_WOOL, Blocks.LIGHT_GRAY_WOOL, Blocks.GRAY_WOOL));
            } else if (side > 2.8 || (int) (along / 1.8) % 2 == 0) {
               k.set(at[0], at[1], at[2], Blocks.SPRUCE_FENCE);
            }
         }
      }
      for (double along = 0; along <= arm + 0.5; along += 0.4) {
         int[] at = lay.at(along, 0, true);
         k.set(at[0], at[1], at[2], Blocks.STRIPPED_DARK_OAK_WOOD);
      }
   }

   /** A wooden walk round the middle mill, for whoever set the sails. */
   private void gallery(WasteKit k, int cz, int f, int high, double foot, double head) {
      int h = 6;
      double in = round(h, high, foot, head) + 0.3, out = 8.4;
      for (int x = -9; x <= 9; x++) {
         for (int z = -9; z <= 9; z++) {
            double d = Math.hypot(x, z);
            if (d <= in || d > out || x < -4) { // the sails go through there
               continue;
            }
            boolean gone = k.noise(x, cz + z, 4, 17) > 0.42;
            if (gone) {
               continue;
            }
            k.set(x, f + h, cz + z, k.worn(Blocks.SPRUCE_PLANKS, Blocks.SPRUCE_PLANKS, Blocks.DARK_OAK_PLANKS));
            if (d > out - 1) {
               k.set(x, f + h + 1, cz + z, Blocks.SPRUCE_FENCE);
            }
         }
      }
      for (int i = 0; i < 12; i++) {
         double a = Math.PI * 2 * i / 12;
         if (Math.cos(a) < -0.45 || i == 0) { // not in front of the door
            continue;
         }
         k.beam(Math.cos(a) * 5.6, f + 2, cz + Math.sin(a) * 5.6, Math.cos(a) * 7.6, f + h - 1, cz + Math.sin(a) * 7.6, Blocks.STRIPPED_SPRUCE_WOOD);
      }
      // out of the first floor
      for (int x = 3; x <= 6; x++) {
         k.set(x, f + h, cz - 1, Blocks.SPRUCE_PLANKS);
         k.set(x, f + h, cz, Blocks.SPRUCE_PLANKS);
         k.set(x, f + h + 1, cz, WasteKit.AIR);
         k.set(x, f + h + 2, cz, WasteKit.AIR);
      }
      k.set(2, f + 6, cz, WasteKit.stair(Blocks.SPRUCE_STAIRS, E));
      k.set(7, f + h + 1, cz + 2, WasteKit.AIR);
   }

   private static BlockState hung(boolean lit) {
      return (lit ? Blocks.LANTERN : Blocks.SOUL_LANTERN).defaultBlockState().setValue(LanternBlock.HANGING, true);
   }

   private void inside(WasteKit k, int cz, int f, int high, boolean middle) {
      // sacks and the meal bin on the ground
      k.set(-3, f + 1, cz + 1, Blocks.BARREL);
      k.set(-3, f + 1, cz, Blocks.WHITE_WOOL);
      k.set(-3, f + 1, cz - 1, Blocks.LIGHT_GRAY_WOOL);
      k.set(-3, f + 2, cz, Blocks.WHITE_WOOL);
      k.set(-1, f + 1, cz - 3, Blocks.COMPOSTER);
      k.set(1, f + 1, cz + 3, Blocks.HAY_BLOCK);
      k.set(-1, f + 4, cz + 1, hung(middle));
      // the stones
      int s = f + (middle ? 10 : 5);
      for (int x = -1; x <= 1; x++) {
         for (int z = -1; z <= 1; z++) {
            if (x < 1 && (x != 0 || z != 0)) {
               k.set(x - 1, s + 1, cz + z, Blocks.SMOOTH_STONE);
               k.set(x - 1, s + 2, cz + z, WasteKit.slab(Blocks.SMOOTH_STONE_SLAB, false));
            }
         }
      }
      k.set(0, s + 1, cz, Blocks.CHISELED_STONE_BRICKS);
      k.set(2, s + 1, cz + 2, Blocks.WHITE_WOOL);
      if (middle) {
         // the miller's slate, on the floor over his stones
         int d = f + 15;
         k.set(-2, d + 1, cz + 1, Blocks.LECTERN.defaultBlockState().setValue(LecternBlock.FACING, E));
         k.set(-2, d + 1, cz - 1, Blocks.BARREL);
         k.set(-2, d + 2, cz - 1, Blocks.CANDLE.defaultBlockState().setValue(CandleBlock.CANDLES, 3).setValue(CandleBlock.LIT, true));
         k.set(0, d + 1, cz + 2, Blocks.HAY_BLOCK);
         k.chest(-1, f + high + 1, cz + 2, N, "ruin");
         k.set(0, f + high + 1, cz - 2, Blocks.BARREL);
      } else {
         k.chest(-1, f + 11, cz + 1, E, "cache");
         k.set(0, f + 11, cz + 2, Blocks.HAY_BLOCK);
      }
   }

   /** The southern mill: a stump, the cap on its side down the slope, a sail flat in the ash. */
   private void fallen(WasteKit k) {
      int f = k.g(0, FELL);
      this.body(k, FELL, f, 14, 5.2, 3.4, 8);
      k.set(-2, f + 1, FELL + 1, Blocks.SMOOTH_STONE);
      k.set(-2, f + 1, FELL + 2, WasteKit.slab(Blocks.SMOOTH_STONE_SLAB, false));
      k.chest(-1, f + 1, FELL - 3, S, "cache");
      k.set(-3, f + 1, FELL - 1, Blocks.HAY_BLOCK);
      // the cap: half a barrel of ribs, mouth to the north
      int cx = -14, cz = FELL - 2, g = k.g(cx, cz);
      for (int x = -5; x <= 5; x++) {
         for (int z = -4; z <= 4; z++) {
            for (int h = -2; h <= 6; h++) {
               double d = Math.hypot(x, h - 1.0);
               if (d <= 5.2 && d > 4.0 && k.noise(x + z * 2, h * 2 + z, 3.5, 25) < 0.38 && Math.hypot(d, z * 0.7) < 5.8) {
                  k.set(cx + x, g + h, cz + z, z % 3 == 0 ? Blocks.STRIPPED_DARK_OAK_WOOD.defaultBlockState() : k.worn(Blocks.DARK_OAK_PLANKS, Blocks.SPRUCE_PLANKS).at(cx + x, g + h, cz + z));
               }
            }
         }
      }
      // the cross of sails, one arm dug in, one broken short
      int sx = -14, sz = FELL - 17;
      double[] turn = {20, 110, 200, 290};
      int[] arm = {11, 10, 5, 11};
      for (int i = 0; i < 4; i++) {
         double a = Math.toRadians(turn[i]);
         this.sail(k, arm[i], i * 17 + 400, (along, side, spar) -> {
            int x = (int) Math.round(sx + Math.cos(a) * along - Math.sin(a) * side), z = (int) Math.round(sz + Math.sin(a) * along + Math.cos(a) * side);
            return new int[] {x, k.g(x, z) + 1, z};
         });
      }
      k.beam(sx, k.g(sx, sz) + 1, sz, sx + 1, k.g(sx, sz) + 5, sz + 4, Blocks.STRIPPED_DARK_OAK_LOG);
      for (int i = 0; i < 26; i++) {
         int x = -4 - (int) (k.chance(i, 1, 3) * 12), z = FELL - 8 + (int) (k.chance(i, 2, 3) * 16);
         if (!k.solid(x, k.g(x, z) + 1, z)) {
            k.foot(x, z, k.g(x, z) + 1, i % 3 == 0 ? WasteKit.of(Blocks.COBBLESTONE) : board(k));
         }
      }
   }

   /** Between the mills: the bakehouse oven, a cart of loaves that nobody came for, sacks, a dead field on the lee side. */
   private void yard(WasteKit k) {
      int ox = 14, oz = -10, g = k.g(ox, oz);
      for (int x = -3; x <= 3; x++) {
         for (int z = -3; z <= 3; z++) {
            k.foot(ox + x, oz + z, g, k.worn(Blocks.COBBLESTONE, Blocks.ANDESITE));
            k.keep(ox + x, oz + z);
            for (int h = 1; h <= 4; h++) {
               double d = Math.sqrt(x * x + z * z + h * h * 0.8);
               if (d <= 3.35) {
                  k.set(ox + x, g + h, oz + z, d > 2.1 || h == 1 ? k.worn(Blocks.MUD_BRICKS, Blocks.MUD_BRICKS, Blocks.PACKED_MUD, Blocks.COBBLESTONE).at(ox + x, g + h, oz + z) : WasteKit.AIR);
               }
            }
         }
      }
      for (int x = -3; x <= -2; x++) {
         k.set(ox + x, g + 2, oz, WasteKit.AIR);
      }
      k.set(ox, g + 2, oz, Blocks.CAMPFIRE.defaultBlockState().setValue(CampfireBlock.LIT, false));
      for (int h = 3; h <= 7; h++) {
         k.set(ox + 1, g + h, oz, h == 7 ? Blocks.COBBLESTONE_WALL.defaultBlockState() : Blocks.MUD_BRICKS.defaultBlockState());
      }
      // four posts and a roof of cloth over where one stood to bake
      for (int z = -2; z <= 2; z += 4) {
         for (int h = 1; h <= 3; h++) {
            k.set(ox - 6, g + h, oz + z, Blocks.SPRUCE_FENCE);
         }
         k.foot(ox - 6, oz + z, g, WasteKit.of(Blocks.COBBLESTONE));
      }
      for (int x = -7; x <= -4; x++) {
         for (int z = -3; z <= 3; z++) {
            if (k.chance(ox + x, 3, oz + z) > 0.1) {
               k.set(ox + x, g + 4, oz + z, k.worn(Blocks.LIGHT_GRAY_WOOL, Blocks.WHITE_WOOL, Blocks.GRAY_WOOL));
            }
         }
      }
      for (int z = -3; z <= 3; z++) {
         k.set(ox - 3, g + 4, oz + z, Blocks.STRIPPED_SPRUCE_WOOD);
      }
      for (int h = 1; h <= 3; h++) {
         k.set(ox - 3, g + h, oz - 3, Blocks.SPRUCE_FENCE);
         k.set(ox - 3, g + h, oz + 3, Blocks.SPRUCE_FENCE);
      }
      k.set(ox - 5, g + 1, oz + 2, Blocks.BARREL);
      k.set(ox - 5, g + 1, oz + 1, Blocks.SMOKER);
      // the cart
      int cx = 14, cz = 12, cg = k.g(cx, cz);
      for (int x = -2; x <= 2; x++) {
         for (int z = -1; z <= 1; z++) {
            k.foot(cx + x, cz + z, cg, WasteKit.of(Blocks.GRAVEL));
            k.set(cx + x, cg + 1, cz + z, WasteKit.slab(Blocks.SPRUCE_SLAB, true));
            if (Math.abs(x) < 2) {
               k.set(cx + x, cg + 2, cz + z, k.chance(x, 5, z) < 0.55 ? Blocks.BARREL : Blocks.HAY_BLOCK);
            }
         }
      }
      for (int x = -1; x <= 1; x += 2) {
         for (int z = -2; z <= 2; z += 4) {
            k.foot(cx + x, cz + z, cg + 1, WasteKit.of(Blocks.STRIPPED_SPRUCE_WOOD));
         }
      }
      // the field
      for (int x = 17; x <= 32; x++) {
         for (int z = 13; z <= 27; z++) {
            int y = k.g(x, z);
            if (Math.hypot(x, z) > 41) {
               continue;
            }
            boolean rim = x == 17 || x == 32 || z == 13 || z == 27;
            if (rim) {
               if (k.noise(x, z, 4, 30) < 0.25) {
                  k.set(x, y, z, Blocks.COARSE_DIRT);
                  k.set(x, y + 1, z, Blocks.SPRUCE_FENCE);
               }
            } else if (k.noise(x, z, 6, 31) < 0.4) {
               k.set(x, y, z, z % 3 == 0 ? Blocks.COARSE_DIRT : Blocks.ROOTED_DIRT);
               k.set(x, y + 1, z, z % 3 == 1 && k.chance(x, 6, z) < 0.35 ? Blocks.DEAD_BUSH.defaultBlockState() : WasteKit.AIR);
            }
         }
      }
      // what is left of him who frightened the crows
      int py = k.g(24, 20);
      k.set(24, py, 20, Blocks.COARSE_DIRT);
      k.set(24, py + 1, 20, Blocks.SPRUCE_FENCE);
      k.set(24, py + 2, 20, Blocks.HAY_BLOCK);
      k.set(24, py + 2, 19, Blocks.SPRUCE_FENCE);
      k.set(24, py + 2, 21, Blocks.SPRUCE_FENCE);
      k.set(24, py + 3, 20, Blocks.CARVED_PUMPKIN);
      for (int z : new int[] {-14, 13, 30}) {
         int y = k.g(7, z);
         k.foot(7, z, y, WasteKit.of(Blocks.COBBLESTONE));
         for (int h = 1; h <= 3; h++) {
            k.set(7, y + h, z, Blocks.DARK_OAK_FENCE);
         }
         k.set(8, y + 3, z, Blocks.DARK_OAK_FENCE);
         k.set(8, y + 2, z, hung(z == 13));
      }
   }

   private void guards(WasteKit k) {
      k.guard(0, -2, k.g(0, MID) + 6, MID - 2);
      k.guard(0, 2, k.g(0, SMALL) + 6, SMALL - 1);
      k.guard(0, 2, k.g(0, FELL) + 1, FELL + 2);
      k.guard(1, 12, k.g(12, -3) + 1, -3);
      k.guard(1, 21, k.g(21, 17) + 1, 17);
   }
}
