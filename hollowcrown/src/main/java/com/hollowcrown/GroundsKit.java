package com.hollowcrown;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.CrossCollisionBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.block.state.properties.WallSide;

/**
 * What the grounds' rooms (gatehouse, south range, rear blocks, arms, stair-top rooms, garden, courtyard) are built
 * from: shaped blocks, drawn floor plans, vaults and walls. All of it answers for one position at a time.
 */
final class GroundsKit {
   static final Direction N = Direction.NORTH, E = Direction.EAST, S = Direction.SOUTH, W = Direction.WEST;
   /** Stands for whatever lies outside a room when a fence or wall looks for something to join. */
   static final BlockState SOLID = Blocks.STONE.defaultBlockState();
   /** In a plan: this spot is empty on purpose, whatever the wall behind it would like to put there. */
   static final BlockState VOID = Blocks.AIR.defaultBlockState();

   private GroundsKit() {
   }

   // ---- shaped blocks ----

   static BlockState of(Block block) {
      return block.defaultBlockState();
   }

   static BlockState stair(Block block, Direction facing) {
      return of(block).setValue(StairBlock.FACING, facing);
   }

   /** A stair upside down: a bracket or the haunch of an arch; `facing` is the side it hangs on. */
   static BlockState corbel(Block block, Direction facing) {
      return stair(block, facing).setValue(StairBlock.HALF, Half.TOP);
   }

   static BlockState slab(Block block) {
      return of(block);
   }

   static BlockState slabTop(Block block) {
      return of(block).setValue(SlabBlock.TYPE, SlabType.TOP);
   }

   static BlockState log(Block block, Direction.Axis axis) {
      return of(block).setValue(RotatedPillarBlock.AXIS, axis);
   }

   static BlockState chain(Direction.Axis axis) {
      return of(Blocks.CHAIN).setValue(BlockStateProperties.AXIS, axis);
   }

   /** A trapdoor standing upright against the block behind it: `facing` is the way it looks. */
   static BlockState flap(Block block, Direction facing) {
      return of(block).setValue(TrapDoorBlock.FACING, facing).setValue(TrapDoorBlock.OPEN, true);
   }

   /** A trapdoor lying flat at the top (a shelf) or the bottom of its block. */
   static BlockState leaf(Block block, boolean top) {
      return of(block).setValue(TrapDoorBlock.HALF, top ? Half.TOP : Half.BOTTOM);
   }

   static BlockState face(Block block, Direction facing) {
      return of(block).setValue(BlockStateProperties.HORIZONTAL_FACING, facing);
   }

   static BlockState barrel(Direction facing) {
      return of(Blocks.BARREL).setValue(BarrelBlock.FACING, facing);
   }

   static BlockState chest(Direction facing) {
      return of(Blocks.CHEST).setValue(ChestBlock.FACING, facing);
   }

   static BlockState candle(Block block, int count) {
      return of(block).setValue(CandleBlock.CANDLES, count).setValue(CandleBlock.LIT, true);
   }

   /** Candles burnt out long ago. */
   static BlockState stub(Block block, int count) {
      return of(block).setValue(CandleBlock.CANDLES, count);
   }

   static BlockState bed(Block block, Direction head, boolean isHead) {
      return of(block).setValue(BedBlock.FACING, head).setValue(BedBlock.PART, isHead ? BedPart.HEAD : BedPart.FOOT);
   }

   static BlockState skull(int turn) {
      return of(Blocks.SKELETON_SKULL).setValue(BlockStateProperties.ROTATION_16, turn & 15);
   }

   static BlockState vine(Direction on) {
      return of(Blocks.VINE).setValue(on == N ? BlockStateProperties.NORTH : on == S ? BlockStateProperties.SOUTH : on == E ? BlockStateProperties.EAST : BlockStateProperties.WEST, true);
   }

   static BlockState leaves(Block block) {
      return of(block).setValue(BlockStateProperties.PERSISTENT, true);
   }

   /** `n` of one block, one on the other, then whatever stands on them. */
   static BlockState[] pile(int n, BlockState state, BlockState... rest) {
      BlockState[] out = new BlockState[n + rest.length];
      java.util.Arrays.fill(out, 0, n, state);
      System.arraycopy(rest, 0, out, n, rest.length);
      return out;
   }

   static int hash(int x, int salt, int z) {
      return Palace.hash(x, salt, z) % 100;
   }

   // ---- joining ----

   /** One room or yard, asked for the block at a position before anything is joined; SOLID outside it. */
   interface Raw {
      BlockState at(int x, int z, int hh);
   }

   private static boolean joins(BlockState to) {
      if (to == null) {
         return false;
      }
      Block b = to.getBlock();
      return b instanceof CrossCollisionBlock || b instanceof WallBlock || to.canOcclude() && !(b instanceof StairBlock) && !(b instanceof SlabBlock) && !(b instanceof TrapDoorBlock);
   }

   private static boolean lamp(BlockState s) {
      return s != null && s.getBlock() instanceof net.minecraft.world.level.block.LanternBlock && s.getValue(BlockStateProperties.HANGING);
   }

   /** A stair upside down gives a lantern nothing to hang from: it needs a link of chain first. */
   private static boolean under(BlockState s) {
      return s != null && s.getBlock() instanceof StairBlock;
   }

   /** Empty spots over a hanging lamp are chain, up to whatever is above, so nothing hangs from the air. */
   private static BlockState hangers(Raw raw, int x, int z, int hh) {
      if (lamp(raw.at(x, z, hh + 1)) && under(raw.at(x, z, hh + 2))) {
         return Citadel.HANGING;
      }
      for (int h = hh - 1; h > 0; h--) {
         BlockState s = raw.at(x, z, h);
         if (s != null && !s.isAir()) {
            return lamp(s) || s.is(Blocks.CHAIN) && s.getValue(BlockStateProperties.AXIS) == Direction.Axis.Y ? Citadel.CHAIN : null;
         }
      }
      return null;
   }

   /** Gives fences, bars, panes and low walls the arms they need: the game does not do it for blocks laid by worldgen. */
   static BlockState join(Raw raw, int x, int z, int hh) {
      BlockState state = raw.at(x, z, hh);
      if (state == null) {
         return hangers(raw, x, z, hh);
      }
      if (lamp(state) && under(raw.at(x, z, hh + 1))) {
         return Citadel.CHAIN;
      }
      Block b = state.getBlock();
      if (b instanceof CrossCollisionBlock) {
         return state.setValue(CrossCollisionBlock.NORTH, joins(raw.at(x, z - 1, hh))).setValue(CrossCollisionBlock.SOUTH, joins(raw.at(x, z + 1, hh)))
               .setValue(CrossCollisionBlock.EAST, joins(raw.at(x + 1, z, hh))).setValue(CrossCollisionBlock.WEST, joins(raw.at(x - 1, z, hh)));
      }
      if (b instanceof WallBlock) {
         boolean n = joins(raw.at(x, z - 1, hh)), s = joins(raw.at(x, z + 1, hh)), e = joins(raw.at(x + 1, z, hh)), w = joins(raw.at(x - 1, z, hh));
         BlockState over = raw.at(x, z, hh + 1);
         WallSide arm = joins(over) ? WallSide.TALL : WallSide.LOW;
         boolean straight = n && s && !e && !w || e && w && !n && !s;
         return state.setValue(WallBlock.NORTH_WALL, n ? arm : WallSide.NONE).setValue(WallBlock.SOUTH_WALL, s ? arm : WallSide.NONE)
               .setValue(WallBlock.EAST_WALL, e ? arm : WallSide.NONE).setValue(WallBlock.WEST_WALL, w ? arm : WallSide.NONE)
               .setValue(WallBlock.UP, !straight || over != null && !over.isAir());
      }
      return state;
   }

   // ---- floor plans ----

   /**
    * A floor plan drawn as text: north is up, one letter a column, each letter a stack of blocks from the floor up.
    * `.` is open floor. `^ v < >` are chairs whose backs are to the north, south, west and east.
    */
   static final class Plan {
      private final String[] rows;
      private final BlockState[][] key = new BlockState[128][];

      Plan(String... rows) {
         this.rows = rows;
         for (String row : rows) {
            if (row.length() != rows[0].length()) {
               throw new IllegalArgumentException("plan row of " + row.length() + ", not " + rows[0].length() + ": " + row);
            }
         }
         this.put('^', stair(Blocks.DARK_OAK_STAIRS, N)).put('v', stair(Blocks.DARK_OAK_STAIRS, S)).put('<', stair(Blocks.DARK_OAK_STAIRS, W)).put('>', stair(Blocks.DARK_OAK_STAIRS, E));
         this.put('.').put('|').put('T').put('_', VOID, VOID, VOID, VOID);
      }

      Plan put(char c, BlockState... stack) {
         this.key[c] = stack;
         return this;
      }

      /** Chairs of another wood. */
      Plan chairs(Block stairs) {
         return this.put('^', stair(stairs, N)).put('v', stair(stairs, S)).put('<', stair(stairs, W)).put('>', stair(stairs, E));
      }

      char letter(int col, int row) {
         return row < 0 || row >= this.rows.length || col < 0 || col >= this.rows[0].length() ? '.' : this.rows[row].charAt(col);
      }

      BlockState at(int col, int row, int hh) {
         BlockState[] stack = this.key[this.letter(col, row)];
         if (stack == null) {
            throw new IllegalStateException("no key for " + this.letter(col, row));
         }
         return hh <= stack.length ? stack[hh - 1] : null;
      }
   }

   // ---- arches, vaults, ceilings ----

   /** A pointed arch: 0 at the springing (t = 1) to 1 at the crown (t = 0). */
   static double pointed(double t) {
      return t >= 1 ? 0 : Math.pow(1 - t, 0.5);
   }

   /** A cross vault over one bay: `u`, `v` from its middle, `hu`, `hv` its half width and length. Null under the vault. */
   static BlockState groin(double u, double v, double hu, double hv, int hh, int spring, int crown, BlockState web, BlockState rib) {
      if (hh < spring) {
         return null;
      }
      double tu = Math.abs(u) / hu, tv = Math.abs(v) / hv, high = spring + (crown - spring) * Math.max(pointed(tu), pointed(tv));
      boolean ribbed = Math.abs(tu - tv) * Math.max(hu, hv) < 0.75;
      double under = ribbed ? high - 1 : high;
      return hh <= under ? null : ribbed && hh <= under + 1.01 ? rib : web;
   }

   /** A beamed ceiling: heavy beams `step` apart one way, lighter joists `cross` apart under the boards the other way (0 for none). */
   static BlockState beams(int along, int across, int hh, int tall, int step, int cross, BlockState heavy, BlockState light) {
      if (hh == tall - 1 && Math.floorMod(along, step) == 0) {
         return heavy;
      }
      return hh == tall - 1 && cross > 0 && Math.floorMod(across, cross) == 0 ? light : null;
   }

   /** Boards laid to a slope, `in` blocks from the eaves, `low` high there. Null under them. */
   static BlockState slope(int in, int hh, int low, Block stairs, BlockState board, Direction toEaves) {
      int at = low + in;
      return hh == at ? corbel(stairs, toEaves) : hh > at ? board : null;
   }

   // ---- walls ----

   /**
    * An arcaded wall one block deep: two-wide piers and pointed arches between them, in step with the windows (the
    * shell's windows are the middle two of every six blocks). `m` is the place in the six, `run` the way it counts.
    */
   static BlockState arcade(int m, int hh, int tall, Direction run, BlockState pier, BlockState cap, Block stairs, BlockState field) {
      if (m == 0 || m == 1) {
         return hh == 1 || hh == tall - 4 ? cap : pier;
      }
      boolean haunch = m == 2 || m == 5;
      int soffit = haunch ? tall - 3 : tall - 2;
      return hh < soffit ? null : hh == soffit ? corbel(stairs, m == 2 || m == 3 ? run.getOpposite() : run) : field;
   }

   /** A wall of boards one block deep between the windows: skirting, panels, a rail, plaster or paper above, a top plate. */
   static BlockState panel(int m, int hh, int tall, BlockState skirting, BlockState board, BlockState post, BlockState upper) {
      if (m == 3 || m == 4) {
         return hh >= tall - 1 ? post : hh == 1 ? skirting : null;
      }
      return m == 2 || m == 5 ? post : hh == 1 ? skirting : hh <= 3 ? board : hh == 4 || hh == tall - 1 ? post : upper;
   }

   /** Where a column stands against its room's nearest wall: how far off, the way into the room, the way the wall runs, the place in its six-block bay. */
   record Edge(int d, int m, Direction in, Direction run, boolean corner) {
   }

   static Edge edge(Citadel.Block b, int x, int z) {
      int dn = z - b.z1() - 2, ds = b.z2() - 2 - z, dw = x - b.x1() - 2, de = b.x2() - 2 - x, d = Math.min(Math.min(dn, ds), Math.min(dw, de));
      boolean corner = Math.min(dn, ds) == d && Math.min(dw, de) == d;
      if (dw == d || de == d) {
         return new Edge(d, Math.floorMod(z - b.z1(), 6), dw == d ? E : W, S, corner);
      }
      return new Edge(d, Math.floorMod(x - b.x1(), 6), dn == d ? S : N, E, corner);
   }

   /** A chandelier: a ring `r` wide at `drop` above the floor on chains, candles on it, lanterns under it. */
   static BlockState ring(int dx, int dz, int hh, int tall, int drop, double r, BlockState rim) {
      double d = Math.hypot(dx, dz);
      if (d > r + 0.5 || hh < drop - 1) {
         return null;
      }
      if (d > r - 0.5) {
         boolean hook = dx == 0 || dz == 0;
         return hh == drop ? rim : hh == drop - 1 ? (hook ? Citadel.HANGING : null) : hook && hh < tall ? Citadel.CHAIN : hh == drop + 1 && (dx + dz & 1) == 0 ? candle(Blocks.CANDLE, 3) : null;
      }
      return null;
   }
}
