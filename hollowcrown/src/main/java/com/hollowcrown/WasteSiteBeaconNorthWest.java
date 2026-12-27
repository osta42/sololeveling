package com.hollowcrown;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.CopperBulbBlock;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The north-west beacon: a slim watchtower of the ridges' own dark stone, thirty blocks high, one stair wound round its walls,
 * an open watch room of dark oak and over it an iron basket whose fire was laid and never lit. The keeper's lamp in the
 * watch room can be lit; the great fire cannot. It is also the example for places in a file of their own (HOW-TO-ADD.md).
 */
final class WasteSiteBeaconNorthWest extends WasteSite {
   private static final Direction N = Direction.NORTH, E = Direction.EAST, S = Direction.SOUTH, W = Direction.WEST;
   private static final Direction.Axis X = Direction.Axis.X, Y = Direction.Axis.Y, Z = Direction.Axis.Z;
   /** The watch room's floor, the roof under the basket, both over the ground; where the lamp stands. */
   static final int ROOM = 21, ROOF = 26, LAMP_X = 0, LAMP_Z = 4;

   WasteSiteBeaconNorthWest() {
      super("beacon-north-west");
   }

   @Override
   Waste.Rank rank() {
      return Waste.Rank.MEDIUM;
   }

   /** Level for ten blocks round the tower, then the ridge as it is. */
   @Override
   double ground(double dx, double dz, double land) {
      double s = Terrain.smooth(9, 16, Math.hypot(dx, dz));
      return this.middle() * (1 - s) + land * s;
   }

   @Override
   String kind() {
      return "beacon";
   }

   @Override
   List<Guards> companies() {
      return List.of(new Guards(false, WasteHostiles.DECREPIT, WasteHostiles.DECREPIT));
   }

   @Override
   void build(WasteKit k) {
      int g = k.y0;
      WasteKit.Stuff wall = k.worn(Blocks.DEEPSLATE_BRICKS, Blocks.DEEPSLATE_BRICKS, Blocks.CRACKED_DEEPSLATE_BRICKS, Blocks.COBBLED_DEEPSLATE);
      WasteKit.Stuff foot = k.worn(Blocks.BLACKSTONE, Blocks.COBBLED_DEEPSLATE, Blocks.TUFF);
      WasteKit.Stuff trim = k.worn(Blocks.POLISHED_BLACKSTONE_BRICKS, Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS);
      // the shaft
      for (int x = -5; x <= 5; x++) {
         for (int z = -5; z <= 5; z++) {
            int m = Math.max(Math.abs(x), Math.abs(z)), n = Math.min(Math.abs(x), Math.abs(z));
            if (m == 5) {
               k.foot(x, z, g, foot);
               continue;
            }
            k.keep(x, z); // no ash blows in
            k.foot(x, z, g, m <= 2 ? k.worn(Blocks.TUFF_BRICKS, Blocks.COBBLED_DEEPSLATE, Blocks.TUFF) : foot);
            for (int h = 1; h < ROOM; h++) {
               if (m <= 2) {
                  k.set(x, g + h, z, WasteKit.AIR);
               } else if (m == 3) {
                  k.set(x, g + h, z, n == 3 ? WasteKit.log(Blocks.POLISHED_BASALT, Y) : h == 6 || h == 13 ? trim.at(x, g + h, z) : wall.at(x, g + h, z));
               } else if (h <= 4) {
                  k.set(x, g + h, z, foot); // the thick foot
               } else if (n == 3 && h <= 17) {
                  k.set(x, g + h, z, wall); // a pair of ribs at every corner
               }
            }
         }
      }
      for (Direction d : Direction.Plane.HORIZONTAL) {
         Direction in = d.getOpposite(), side = d.getClockWise();
         for (int i = -4; i <= 4; i++) {
            int x = d.getStepX() * 4 + side.getStepX() * i, z = d.getStepZ() * 4 + side.getStepZ() * i, a = Math.abs(i);
            if (a == 4 && d.getAxis() == X) {
               continue;
            }
            if (a != 3) {
               k.set(x, g + 5, z, a == 4 ? WasteKit.slab(Blocks.COBBLED_DEEPSLATE_SLAB, false) : WasteKit.stair(Blocks.COBBLED_DEEPSLATE_STAIRS, in));
            } else {
               k.set(x, g + 18, z, WasteKit.stair(Blocks.DEEPSLATE_BRICK_STAIRS, in));
            }
            // what carries the watch room
            k.set(x, g + 20, z, WasteKit.under(Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS, in));
         }
         for (int i = -5; i <= 5; i++) {
            if (Math.abs(i) < 5) {
               k.set(d.getStepX() * 5 + side.getStepX() * i, g + 1, d.getStepZ() * 5 + side.getStepZ() * i, WasteKit.stair(Blocks.BLACKSTONE_STAIRS, in));
            }
         }
      }
      this.stair(k, g);
      this.door(k, g);
      this.room(k, g, trim);
      this.roof(k, g, trim);
      // the wood for the great fire, stacked against the east side, never carried up
      for (int z = -4; z <= 1; z++) {
         for (int h = 1; h <= 3; h++) {
            for (int x = 7; x <= 8; x++) {
               if (h < 3 || z < -1 && x == 7) {
                  k.foot(x, z, g, foot);
                  k.set(x, g + h, z, WasteKit.log(k.chance(x, h, z) < 0.3 ? Blocks.STRIPPED_DARK_OAK_LOG : Blocks.DARK_OAK_LOG, X));
               }
            }
         }
      }
      k.set(7, g + 1, 2, WasteKit.log(Blocks.DARK_OAK_LOG, Z));
      // blocks that have come off the ribs
      for (int[] b : new int[][] {{-7, 5}, {-8, 5}, {-7, 6}, {6, 7}, {-6, -7}}) {
         k.foot(b[0], b[1], k.g(b[0], b[1]) + 1, wall);
      }
      k.guard(0, 0, g + ROOM + 1, 0);
      k.guard(0, 3, g + ROOF + 1, 0);
      k.drifts(0.8);
   }

   /** Seven flights of three steps, one block wide, a landing in every corner; the first begins in the south-west one. */
   private void stair(WasteKit k, int g) {
      Direction[] along = {N, E, S, W};
      int x = -2, z = 2, h = 0;
      for (int flight = 0; flight < 7; flight++) {
         Direction go = along[flight % 4], out = go.getCounterClockWise();
         for (int s = 1; s <= 3; s++) {
            h++;
            int sx = x + go.getStepX() * s, sz = z + go.getStepZ() * s;
            k.set(sx, g + h, sz, WasteKit.stair(Blocks.DEEPSLATE_BRICK_STAIRS, go));
            if (h > 1) {
               k.set(sx, g + h - 1, sz, WasteKit.under(Blocks.DEEPSLATE_BRICK_STAIRS, go.getOpposite()));
            }
            if (s == 2 && flight > 0) {
               // a slit at eye height
               for (int out1 = 1; out1 <= (h < 5 ? 2 : 1); out1++) {
                  k.set(sx + out.getStepX() * out1, g + h + 2, sz + out.getStepZ() * out1, WasteKit.AIR);
                  k.set(sx + out.getStepX() * out1, g + h + 3, sz + out.getStepZ() * out1, WasteKit.AIR);
               }
            }
         }
         x += go.getStepX() * 4;
         z += go.getStepZ() * 4;
         k.set(x, g + h, z, Blocks.TUFF_BRICKS);
         k.set(x, g + h - 1, z, Blocks.DEEPSLATE_BRICKS);
      }
   }

   private void door(WasteKit k, int g) {
      for (int z = 3; z <= 5; z++) {
         k.clear(0, z, g + 1, g + 3);
      }
      k.set(0, g + 3, 4, WasteKit.slab(Blocks.POLISHED_BLACKSTONE_BRICK_SLAB, true));
      for (int side = -1; side <= 1; side += 2) {
         for (int h = 1; h <= 3; h++) {
            k.set(side, g + h, 4, Blocks.POLISHED_BLACKSTONE_BRICKS);
         }
         k.set(side, g + 1, 5, WasteKit.stair(Blocks.BLACKSTONE_STAIRS, side < 0 ? W : E));
      }
      k.set(0, g + 4, 4, Blocks.CHISELED_POLISHED_BLACKSTONE);
      for (int z = 5; z <= 9; z++) {
         for (int x = -1; x <= 1; x++) {
            if (z < 6 || k.chance(x, 0, z) < 0.75) {
               k.foot(x, z, k.g(x, z), k.worn(Blocks.TUFF_BRICKS, Blocks.COBBLED_DEEPSLATE, Blocks.GRAVEL));
            }
            k.keep(x, z);
         }
      }
   }

   private void room(WasteKit k, int g, WasteKit.Stuff trim) {
      int f = g + ROOM;
      for (int x = -4; x <= 4; x++) {
         for (int z = -4; z <= 4; z++) {
            int m = Math.max(Math.abs(x), Math.abs(z)), n = Math.min(Math.abs(x), Math.abs(z));
            boolean well = x == 2 && z >= -2 && z <= 1; // the last flight comes up here; its top step stays
            if (!well) {
               k.set(x, f, z, m == 4 ? trim.at(x, f, z) : m == 3 ? Blocks.DEEPSLATE_TILES.defaultBlockState() : Blocks.DARK_OAK_PLANKS.defaultBlockState());
            } else if (z < 1) {
               k.set(x, f, z, WasteKit.AIR);
            }
            for (int h = 1; h < ROOF - ROOM; h++) {
               boolean post = m == 4 && n == 4;
               k.set(x, f + h, z, post ? WasteKit.log(Blocks.DARK_OAK_LOG, Y) : m == 4 && h == 1 ? Blocks.POLISHED_BLACKSTONE_BRICK_WALL.defaultBlockState() : WasteKit.AIR);
            }
            if (m == 4 && n == 3) {
               // braces under the roof
               Direction to = Math.abs(x) == 3 ? x > 0 ? E : W : z > 0 ? S : N;
               k.set(x, f + 4, z, WasteKit.under(Blocks.DARK_OAK_STAIRS, to));
            }
         }
      }
      // a rail round the stair
      for (int z = -2; z <= 0; z++) {
         k.set(1, f + 1, z, Blocks.DARK_OAK_FENCE);
         k.set(3, f + 1, z, Blocks.DARK_OAK_FENCE);
      }
      for (int x = 1; x <= 3; x++) {
         k.set(x, f + 1, -3, Blocks.DARK_OAK_FENCE);
      }
      // the pier with the ladder to the basket
      for (int h = 1; h < ROOF - ROOM; h++) {
         k.set(-3, f + h, -3, trim);
         k.set(-2, f + h, -3, WasteKit.ladder(E));
      }
      // what the keeper left: the lamp to the south, the chart, a desk with nothing on it
      k.set(LAMP_X, f + 1, LAMP_Z, Blocks.CHISELED_POLISHED_BLACKSTONE);
      k.set(LAMP_X, f + 2, LAMP_Z, Blocks.WAXED_WEATHERED_COPPER_BULB);
      k.set(-3, f + 1, 3, Blocks.CARTOGRAPHY_TABLE);
      k.set(-2, f + 1, 3, Blocks.LECTERN.defaultBlockState().setValue(LecternBlock.FACING, N));
      k.set(-3, f + 1, -1, Blocks.BARREL);
      k.chest(-3, f + 1, 1, E, "cache");
   }

   private void roof(WasteKit k, int g, WasteKit.Stuff trim) {
      int r = g + ROOF;
      for (int x = -5; x <= 5; x++) {
         for (int z = -5; z <= 5; z++) {
            int m = Math.max(Math.abs(x), Math.abs(z)), n = Math.min(Math.abs(x), Math.abs(z));
            if (m == 5) {
               if (n < 5) {
                  k.set(x, r, z, WasteKit.under(Blocks.DEEPSLATE_TILE_STAIRS, Math.abs(x) == 5 ? x > 0 ? W : E : z > 0 ? N : S));
               }
               continue;
            }
            k.set(x, r, z, m == 4 ? trim.at(x, r, z) : Blocks.DEEPSLATE_TILES.defaultBlockState());
            if (m == 4) {
               k.set(x, r + 1, z, Blocks.POLISHED_BLACKSTONE_BRICK_WALL);
            }
            // the basket: a foot, a cup of stone, iron round the wood
            if (m <= 1) {
               k.set(x, r + 1, z, trim);
               k.set(x, r + 2, z, trim);
               k.set(x, r + 3, z, WasteKit.log(Blocks.DARK_OAK_LOG, X));
               if (z != 0) {
                  k.set(x, r + 4, z, WasteKit.log(Blocks.STRIPPED_DARK_OAK_LOG, x == 0 ? X : Z));
               }
            } else if (m == 2) {
               k.set(x, r + 2, z, WasteKit.under(Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS, Math.abs(x) == 2 ? x > 0 ? W : E : z > 0 ? N : S));
               for (int h = 3; h <= 4; h++) {
                  k.set(x, r + h, z, n == 2 ? Blocks.POLISHED_BLACKSTONE_WALL : Blocks.IRON_BARS);
               }
               if (n == 2) {
                  k.set(x, r + 5, z, Blocks.POLISHED_BLACKSTONE_WALL);
               }
            }
         }
      }
      for (int x = -1; x <= 1; x++) {
         k.set(x, r + 4, 0, Blocks.HAY_BLOCK);
      }
      k.set(0, r + 5, 0, Blocks.CAMPFIRE.defaultBlockState().setValue(CampfireBlock.LIT, false));
      k.set(-2, r, -3, WasteKit.ladder(E));
   }

   /** Whoever stands in the watch room while the lamp burns has it, also long after it was lit. */
   private void gather(ServerLevel level) {
      BlockPos lamp = new BlockPos(this.x + LAMP_X, this.floor() + ROOM + 2, this.z + LAMP_Z);
      BlockState state = level.isLoaded(lamp) ? level.getBlockState(lamp) : Blocks.AIR.defaultBlockState();
      if (state.getBlock() instanceof CopperBulbBlock && state.getValue(CopperBulbBlock.LIT)) {
         for (ServerPlayer p : level.getPlayers(p -> !p.isSpectator() && Math.abs(p.getX() - this.x - 0.5) < 6 && Math.abs(p.getZ() - this.z - 0.5) < 6 && Math.abs(p.getY() - lamp.getY()) < 4)) {
            Explored.lampOf(p, this);
         }
      }
   }

   @Override
   void seen(ServerLevel level) {
      this.gather(level);
   }

   private int floor() {
      return Terrain.height(this.x, this.z);
   }

   /** The lamp takes and burns from then on. The great basket does not. */
   @Override
   boolean used(ServerLevel level, ServerPlayer player, BlockPos at, BlockState state) {
      int g = this.floor();
      if (at.getX() == this.x + LAMP_X && at.getZ() == this.z + LAMP_Z && at.getY() == g + ROOM + 2 && state.getBlock() instanceof CopperBulbBlock) {
         if (!state.getValue(CopperBulbBlock.LIT)) {
            level.setBlock(at, state.setValue(CopperBulbBlock.LIT, true), Block.UPDATE_ALL);
            level.playSound(null, at, SoundEvents.FLINTANDSTEEL_USE, SoundSource.BLOCKS, 1, 0.9F);
            player.displayClientMessage(Component.translatable("waste_beacon_north_west.lamp"), true);
         }
         this.gather(level);
         return true;
      }
      if (state.is(Blocks.CARTOGRAPHY_TABLE) && at.getY() == g + ROOM + 1) {
         // the keeper's chart: who has the lamp can read it again
         if (Explored.lamp(player, this.name)) {
            Pointing.quarter(player, this);
         } else {
            player.displayClientMessage(Component.translatable("waste_beacon_north_west.chart"), true);
         }
         return true;
      }
      boolean basket = Math.abs(at.getX() - this.x) <= 2 && Math.abs(at.getZ() - this.z) <= 2 && at.getY() >= g + ROOF + 2 && at.getY() <= g + ROOF + 6;
      if (basket && GreatFires.free(level, this)) {
         return false; // it has burned: a fire like any other
      }
      if (basket) {
         player.displayClientMessage(Component.translatable("waste_beacon_north_west.basket"), true);
      }
      return basket;
   }
}
