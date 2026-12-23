package com.hollowcrown;

import static com.hollowcrown.RoomKit.*;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.AmethystClusterBlock;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.CrossCollisionBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.LightningRodBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SkullBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.block.state.properties.WallSide;

/** What the research wing's rooms are built from: a place inside a room, ceilings, lamps, shelves and small furniture. */
final class ResearchKit {
   static final Direction N = Direction.NORTH, S = Direction.SOUTH, E = Direction.EAST, W = Direction.WEST;
   static final Direction.Axis AX = Direction.Axis.X, AY = Direction.Axis.Y, AZ = Direction.Axis.Z;

   private ResearchKit() {
   }

   /**
    * One block inside a room, measured from the room's own north-west corner: `u` east from the door's wall, `v` south,
    * `h` up from the floor (1 is the first block of air, 9 the last under the ceiling); `e` and `s` count back from the
    * east and south walls. `p` is a fixed random number (0 to 99) for the block, `q` for its column.
    */
   static final class Spot {
      final Citadel.Block b;
      final int x, z, k, h, u, v, e, s, p, q;

      private Spot(Citadel.Block b, int x, int z, int k, int h, int u, int v, int e, int s, int p, int q) {
         this.b = b;
         this.x = x;
         this.z = z;
         this.k = k;
         this.h = h;
         this.u = u;
         this.v = v;
         this.e = e;
         this.s = s;
         this.p = p;
         this.q = q;
      }

      static Spot of(Citadel.Block b, int x, int z, int k, int h, int x1, int x2, int z1, int z2) {
         return new Spot(b, x, z, k, h, x - x1, z - z1, x2 - x, z2 - z, Palace.hash(x, k * 16 + h, z) % 100, Palace.hash(x, k + 300, z) % 100);
      }

      boolean at(int u, int v) {
         return this.u == u && this.v == v;
      }

      boolean in(int u1, int u2, int v1, int v2) {
         return this.u >= u1 && this.u <= u2 && this.v >= v1 && this.v <= v2;
      }

      /** Blocks from the nearer long wall. */
      int side() {
         return Math.min(this.v, this.s);
      }

      /** The nearer long wall. */
      Direction wall() {
         return this.v <= this.s ? N : S;
      }

      int mu(int step) {
         return Math.floorMod(this.u, step);
      }

      int mv(int step) {
         return Math.floorMod(this.v, step);
      }
   }

   // ---- single blocks ----

   static BlockState of(Block block) {
      return block.defaultBlockState();
   }

   /** Stairs with their high side toward `back`; `top` turns them over. */
   static BlockState st(Block block, Direction back, boolean top) {
      return block.defaultBlockState().setValue(StairBlock.FACING, back).setValue(StairBlock.HALF, top ? Half.TOP : Half.BOTTOM);
   }

   static BlockState slab(Block block, boolean top) {
      return block.defaultBlockState().setValue(SlabBlock.TYPE, top ? SlabType.TOP : SlabType.BOTTOM);
   }

   static BlockState log(Block block, Direction.Axis axis) {
      return block.defaultBlockState().setValue(RotatedPillarBlock.AXIS, axis);
   }

   static BlockState chain(Direction.Axis axis) {
      return log(Blocks.CHAIN, axis);
   }

   /** A trapdoor standing open, flat against the block behind it; `out` points away from that block. */
   static BlockState leaf(Block trapdoor, Direction out) {
      return trapdoor.defaultBlockState().setValue(TrapDoorBlock.FACING, out).setValue(TrapDoorBlock.OPEN, true);
   }

   /** A trapdoor lying flat at the top or the bottom of its block. */
   static BlockState flap(Block trapdoor, boolean top) {
      return trapdoor.defaultBlockState().setValue(TrapDoorBlock.HALF, top ? Half.TOP : Half.BOTTOM);
   }

   static BlockState cand(Block candle, int count, boolean lit) {
      return candle.defaultBlockState().setValue(CandleBlock.CANDLES, Math.max(1, Math.min(4, count))).setValue(CandleBlock.LIT, lit);
   }

   static BlockState gem(Block bud, Direction facing) {
      return bud.defaultBlockState().setValue(AmethystClusterBlock.FACING, facing);
   }

   static BlockState rod(Direction facing) {
      return Blocks.LIGHTNING_ROD.defaultBlockState().setValue(LightningRodBlock.FACING, facing);
   }

   static BlockState ladder(Direction out) {
      return Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, out);
   }

   static BlockState barrel(Direction facing) {
      return Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, facing);
   }

   static BlockState chest(Direction facing) {
      return Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, facing);
   }

   static BlockState skull(int turn) {
      return Blocks.SKELETON_SKULL.defaultBlockState().setValue(SkullBlock.ROTATION, turn & 15);
   }

   static BlockState soulHanging() {
      return Blocks.SOUL_LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true);
   }

   static BlockState pot(int pick) {
      return POTTED[Math.floorMod(pick, POTTED.length)];
   }

   /** A bookcase with worn gaps: mostly books, here and there a bare shelf. */
   static BlockState book(Spot s, int full) {
      return s.p < full ? BOOKS : s.p < full + (100 - full) / 2 ? TABLE : null;
   }

   /** What stands about on a bench or a shelf: `glass` for a laboratory, otherwise papers and candles. */
   static BlockState ware(Spot s, Block candle) {
      int i = s.q % 12;
      return i == 0 ? BREWING : i <= 2 ? cand(candle, 1 + s.q % 3, true) : i == 3 ? of(Blocks.FLOWER_POT) : i == 4 ? pot(s.q) : i == 5 ? cand(candle, 1, false) : null;
   }

   // ---- ceilings (blocks 7 to 9) ----

   /** Beams across the short way every `step` blocks, each on a bracket at the walls. */
   static BlockState beams(Spot s, Block log, Block stairs, int step, int off) {
      if (s.mu(step) != off) {
         return null;
      }
      return s.h == 9 ? log(log, AZ) : s.h == 8 && s.side() == 0 ? st(stairs, s.wall(), true) : null;
   }

   /** A coffered ceiling: beams both ways, with a boss where they cross. */
   static BlockState coffers(Spot s, Block log, BlockState boss, int su, int ou, int sv, int ov) {
      if (s.h != 9) {
         return null;
      }
      boolean a = s.mu(su) == ou, c = s.mv(sv) == ov;
      return a && c ? boss : a ? log(log, AZ) : c ? log(log, AX) : null;
   }

   /** The cross-section of a vault `e` blocks from its springing: 2 solid, 1 the stair under it, 0 open. */
   private static int arch(int e, int h) {
      int r = h - 7; // the row where the step stands
      return r < 0 ? 0 : e < r ? 2 : e == r ? 1 : 0;
   }

   /** A barrel vault the length of the room, with a heavier rib every `step` blocks. */
   static BlockState vault(Spot s, BlockState mass, Block stairs, BlockState rib, Block ribStairs, int step, int off) {
      boolean ribbed = step > 0 && s.mu(step) == off;
      int a = arch(ribbed ? s.side() - 1 : s.side(), s.h);
      if (ribbed && a == 0 && s.h == 9) {
         return rib;
      }
      return a == 2 ? (ribbed ? rib : mass) : a == 1 ? st(ribbed ? ribStairs : stairs, s.wall(), true) : null;
   }

   /** Vaulting that gathers onto the walls every `bay` blocks, as if on piers. */
   static BlockState groin(Spot s, BlockState mass, Block stairs, int bay, int off) {
      int m = Math.floorMod(s.u - off, bay), du = Math.min(m, bay - m), dv = s.side(), a = arch(Math.max(du, dv), s.h);
      if (s.h == 9 && a == 0 && du == 0) {
         return mass;
      }
      return a == 2 || a == 1 && du == 0 && dv == 0 ? mass : a == 1 ? st(stairs, dv >= du ? s.wall() : m <= bay / 2 ? W : E, true) : null;
   }

   // ---- lamps ----

   /** A lamp on a chain: the lamp `drop` above the floor. */
   static BlockState hang(Spot s, int u, int v, int drop, BlockState lamp) {
      return !s.at(u, v) || s.h < drop ? null : s.h == drop ? lamp : Citadel.CHAIN;
   }

   /** A timber wheel of candles on a chain, five across. */
   static BlockState wheel(Spot s, int u, int v, int at, Block candle) {
      int du = Math.abs(s.u - u), dv = Math.abs(s.v - v);
      if (du + dv == 0) {
         return s.h == at ? DESK : s.h == at - 1 ? Citadel.HANGING : s.h > at ? Citadel.CHAIN : null;
      }
      if (du > 2 || dv > 2 || du == 2 && dv == 2) {
         return null;
      }
      boolean rim = du == 2 || dv == 2;
      if (s.h == at) {
         return rim || du == 0 || dv == 0 ? TABLE : null;
      }
      return s.h == at + 1 && rim && (du == 0 || dv == 0) ? cand(candle, 4, true) : null;
   }

   /** Lamps on chains at several places, all at one height: u, v, u, v ... */
   static BlockState lamps(Spot s, int drop, int... at) {
      for (int i = 0; i < at.length; i += 2) {
         if (s.at(at[i], at[i + 1])) {
            return hang(s, at[i], at[i + 1], drop, Citadel.HANGING);
         }
      }
      return null;
   }

   /** A long shelf on a wall with things standing on it: the board at `at`, its load above, a bracket under it every four blocks. */
   static BlockState shelf(Spot s, int at, BlockState load) {
      return s.h == at ? TABLE : s.h == at + 1 ? load : s.h == at - 1 && s.mu(4) == 1 ? st(Blocks.DARK_OAK_STAIRS, s.wall(), true) : null;
   }

   /** A shallow blind bay on a long wall: piers every `step` blocks and a lintel between their heads. */
   static BlockState bays(Spot s, int step, int off, BlockState pier, Block stairs) {
      int m = Math.floorMod(s.u - off, step);
      return s.h > 7 ? null : m == 0 ? pier : s.h == 7 ? m == 1 ? st(stairs, W, true) : m == step - 1 ? st(stairs, E, true) : slab(Blocks.POLISHED_BLACKSTONE_BRICK_SLAB, true) : null;
   }

   // ---- pieces ----

   /** A brick hearth on a long wall, five wide and seven high, its fire in the middle. */
   static BlockState hearth(Spot s, int u, Direction wall, BlockState mass, Block stairs) {
      int d = Math.abs(s.u - u), row = wall == N ? s.v : s.s;
      if (row > 1 || d > 2) {
         return null;
      }
      if (row == 1) {
         return s.h == 1 && d == 0 ? slab(Blocks.POLISHED_DEEPSLATE_SLAB, false) : s.h == 4 && d <= 2 ? st(stairs, wall, true) : s.h == 5 && d == 2 ? cand(Blocks.CANDLE, 3, true) : null;
      }
      return d == 0 && s.h == 1 ? FIRE : d <= 1 && s.h <= 2 ? null : d == 1 && s.h == 3 ? st(stairs, s.u < u ? W : E, true) : d == 0 && s.h == 3 ? null
            : s.h <= 6 || s.h <= 9 && d <= 1 ? mass : null;
   }

   /** Joins fences, bars, panes and walls to what stands beside them. `near` answers for the four neighbours, north first. */
   static BlockState join(BlockState state, BlockState[] near, BlockState above) {
      Block block = state.getBlock();
      boolean[] on = new boolean[4];
      Direction[] ways = {N, E, S, W};
      for (int i = 0; i < 4; i++) {
         on[i] = joins(block, near[i], ways[i]);
      }
      if (block instanceof WallBlock) {
         WallSide side = above != null && (above.getBlock() instanceof WallBlock || above.canOcclude()) ? WallSide.TALL : WallSide.LOW;
         boolean straight = on[0] && on[2] && !on[1] && !on[3] || on[1] && on[3] && !on[0] && !on[2];
         return state.setValue(WallBlock.NORTH_WALL, on[0] ? side : WallSide.NONE).setValue(WallBlock.EAST_WALL, on[1] ? side : WallSide.NONE)
               .setValue(WallBlock.SOUTH_WALL, on[2] ? side : WallSide.NONE).setValue(WallBlock.WEST_WALL, on[3] ? side : WallSide.NONE)
               .setValue(WallBlock.UP, !straight);
      }
      return state.setValue(CrossCollisionBlock.NORTH, on[0]).setValue(CrossCollisionBlock.EAST, on[1])
            .setValue(CrossCollisionBlock.SOUTH, on[2]).setValue(CrossCollisionBlock.WEST, on[3]);
   }

   static boolean joinable(BlockState state) {
      return state.getBlock() instanceof CrossCollisionBlock || state.getBlock() instanceof WallBlock;
   }

   private static boolean joins(Block block, BlockState other, Direction way) {
      if (other == null) {
         return false;
      }
      Block o = other.getBlock();
      if (block instanceof FenceBlock) {
         return o instanceof FenceBlock || full(other);
      }
      return o instanceof IronBarsBlock || o instanceof WallBlock || full(other);
   }

   private static boolean full(BlockState state) {
      return state.isCollisionShapeFullBlock(net.minecraft.world.level.EmptyBlockGetter.INSTANCE, net.minecraft.core.BlockPos.ZERO);
   }
}
