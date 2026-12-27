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
 * What the beacons that came after the north-west one share: the watch lamp and the chart, the great basket that is laid and never lit,
 * a stair that winds in a five by five shaft and a ramp that winds round a round tower. How each looks is in its own file.
 */
abstract class WasteBeacon extends WasteSite {
   static final Direction N = Direction.NORTH, E = Direction.EAST, S = Direction.SOUTH, W = Direction.WEST;
   static final Direction.Axis X = Direction.Axis.X, Y = Direction.Axis.Y, Z = Direction.Axis.Z;
   /** The watch lamp stands south in every watch room. */
   private static final int LAMP_X = 0, LAMP_Z = 4;
   /** The watch room's floor and the roof under the basket, both over the ground. */
   final int room, roof;

   WasteBeacon(String name, int room, int roof) {
      super(name);
      this.room = room;
      this.roof = roof;
   }

   @Override
   String kind() {
      return "beacon";
   }

   /** Level for twelve blocks round the tower, then the land as it is. */
   @Override
   double ground(double dx, double dz, double land) {
      double s = Terrain.smooth(12, 26, Math.hypot(dx, dz));
      return this.middle() * (1 - s) + land * s;
   }

   // ---- building

   /** What the keeper left: the lamp, the chart, a desk with nothing on it, a chest, and the ladder to the basket in the north-west corner. */
   final void things(WasteKit k, int f, WasteKit.Stuff pier, Block foot) {
      k.set(LAMP_X, f + 1, LAMP_Z, foot);
      k.set(LAMP_X, f + 2, LAMP_Z, Blocks.WAXED_WEATHERED_COPPER_BULB);
      k.set(-3, f + 1, 2, Blocks.CARTOGRAPHY_TABLE);
      k.set(-2, f + 1, 3, Blocks.LECTERN.defaultBlockState().setValue(LecternBlock.FACING, N));
      k.set(-3, f + 1, -1, Blocks.BARREL);
      k.chest(-3, f + 1, 0, E, "cache");
      for (int h = 1; h < this.roof - this.room; h++) {
         k.set(-3, f + h, -3, pier);
         k.set(-2, f + h, -3, WasteKit.ladder(E));
      }
   }

   /** The great basket on a roof at height r: a foot, a cup of stone, iron round the wood. The same as the first beacon's. */
   static void basket(WasteKit k, int r, WasteKit.Stuff trim, Block stair, Block wall, Block log, Block bare) {
      for (int x = -2; x <= 2; x++) {
         for (int z = -2; z <= 2; z++) {
            int m = Math.max(Math.abs(x), Math.abs(z)), n = Math.min(Math.abs(x), Math.abs(z));
            if (m <= 1) {
               k.set(x, r + 1, z, trim);
               k.set(x, r + 2, z, trim);
               k.set(x, r + 3, z, WasteKit.log(log, X));
               k.set(x, r + 4, z, z == 0 ? Blocks.HAY_BLOCK.defaultBlockState() : WasteKit.log(bare, x == 0 ? X : Z));
            } else {
               k.set(x, r + 2, z, WasteKit.under(stair, Math.abs(x) == 2 ? x > 0 ? W : E : z > 0 ? N : S));
               for (int h = 3; h <= (n == 2 ? 5 : 4); h++) {
                  k.set(x, r + h, z, n == 2 ? wall : Blocks.IRON_BARS);
               }
            }
         }
      }
      k.set(0, r + 5, 0, Blocks.CAMPFIRE.defaultBlockState().setValue(CampfireBlock.LIT, false));
   }

   /** Flights of three steps in a five by five shaft, a landing in every corner; the first begins in the south-west one and goes north. */
   static void winding(WasteKit k, int cx, int cz, int g, int flights, Block step, WasteKit.Stuff landing) {
      Direction[] along = {N, E, S, W};
      int x = cx - 2, z = cz + 2, h = 0;
      for (int flight = 0; flight < flights; flight++) {
         Direction go = along[flight % 4];
         for (int s = 1; s <= 3; s++) {
            h++;
            int sx = x + go.getStepX() * s, sz = z + go.getStepZ() * s;
            k.set(sx, g + h, sz, WasteKit.stair(step, go));
            if (h > 1) {
               k.set(sx, g + h - 1, sz, WasteKit.under(step, go.getOpposite()));
            }
         }
         x += go.getStepX() * 4;
         z += go.getStepZ() * 4;
         k.set(x, g + h, z, landing);
      }
   }

   /** A round body that a ramp winds up: its outer radius, how much each turn takes from it, how high a turn climbs, where that ends, and from where it begins (0 south, 0.25 east). */
   record Ramp(double radius, double wide, double climb, double top, double from) {
      /** How far along the ramp a column is, in turns, or -1 outside. */
      double along(double x, double z) {
         double t = Math.atan2(x, z) / (2 * Math.PI) - this.from;
         t -= Math.floor(t);
         double s = Math.floor((this.radius - Math.hypot(x, z)) / this.wide - t) + t;
         return s < 0 ? -1 : s;
      }

      /** Its height there over the ground, in halves; -1 outside. */
      double high(double x, double z) {
         double s = this.along(x, z);
         return s < 0 ? -1 : Math.min(this.top, Math.round(2 * this.climb * s) / 2.0);
      }
   }

   /** Builds the body of a ramp; `body` below, `tread` on top. */
   static void ramp(WasteKit k, Ramp ramp, int g, WasteKit.Stuff body, WasteKit.Stuff tread, Block slab) {
      int r = (int) Math.ceil(ramp.radius);
      for (int x = -r; x <= r; x++) {
         for (int z = -r; z <= r; z++) {
            double h = ramp.high(x, z);
            if (h < 0) {
               continue;
            }
            int full = g + (int) Math.floor(h);
            k.keep(x, z);
            k.foot(x, z, g, body);
            for (int y = g; y <= full; y++) {
               k.set(x, y, z, y == full ? tread : body);
            }
            if (h > Math.floor(h)) {
               k.set(x, full + 1, z, WasteKit.slab(slab, false));
            }
         }
      }
   }

   // ---- in the world

   private int floor() {
      return Terrain.height(this.x, this.z);
   }

   /** Whoever stands in the watch room while the lamp burns has it, also long after it was lit. */
   private void gather(ServerLevel level) {
      BlockPos lamp = new BlockPos(this.x + LAMP_X, this.floor() + this.room + 2, this.z + LAMP_Z);
      BlockState state = level.isLoaded(lamp) ? level.getBlockState(lamp) : Blocks.AIR.defaultBlockState();
      if (state.getBlock() instanceof CopperBulbBlock && state.getValue(CopperBulbBlock.LIT)) {
         List<ServerPlayer> here = level.getPlayers(p -> !p.isSpectator() && Math.abs(p.getX() - this.x - 0.5) < 6 && Math.abs(p.getZ() - this.z - 0.5) < 6 && Math.abs(p.getY() - lamp.getY()) < 4);
         here.forEach(p -> Explored.lampOf(p, this));
      }
   }

   @Override
   void seen(ServerLevel level) {
      this.gather(level);
   }

   /** The lamp takes and burns from then on. The great basket does not. */
   @Override
   boolean used(ServerLevel level, ServerPlayer player, BlockPos at, BlockState state) {
      int g = this.floor();
      if (at.getX() == this.x + LAMP_X && at.getZ() == this.z + LAMP_Z && at.getY() == g + this.room + 2 && state.getBlock() instanceof CopperBulbBlock) {
         if (!state.getValue(CopperBulbBlock.LIT)) {
            level.setBlock(at, state.setValue(CopperBulbBlock.LIT, true), Block.UPDATE_ALL);
            level.playSound(null, at, SoundEvents.FLINTANDSTEEL_USE, SoundSource.BLOCKS, 1, 0.9F);
            player.displayClientMessage(Component.translatable("waste_beacon_north_west.lamp"), true);
         }
         this.gather(level);
         return true;
      }
      if (state.is(Blocks.CARTOGRAPHY_TABLE) && at.getY() == g + this.room + 1) {
         if (Explored.lamp(player, this.name)) {
            Pointing.quarter(player, this);
         } else {
            player.displayClientMessage(Component.translatable("waste_beacon_north_west.chart"), true);
         }
         return true;
      }
      boolean basket = Math.abs(at.getX() - this.x) <= 2 && Math.abs(at.getZ() - this.z) <= 2 && at.getY() >= g + this.roof + 2 && at.getY() <= g + this.roof + 6;
      if (basket && GreatFires.free(level, this)) {
         return false; // it has burned: a fire like any other
      }
      if (basket) {
         player.displayClientMessage(Component.translatable("waste_beacon_north_west.basket"), true);
      }
      return basket;
   }
}
