package com.huntercampaign.chapters;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CrossCollisionBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.block.state.properties.WallSide;
import net.minecraft.world.level.levelgen.Heightmap;

/**
 * The drawing board of the Casting Yard, as the Toll Pit has one: everything is drawn into an array first and written once, so a
 * second build writes the same. u runs east, v south, h up from the floor (h 0 is the floor's own block). What was never drawn
 * stays as the land has it.
 */
class Chapter4Kit {
   static final BlockState AIR = Blocks.AIR.defaultBlockState();
   static final Direction N = Direction.NORTH, E = Direction.EAST, S = Direction.SOUTH, O = Direction.WEST;
   final int r, down, up, w, tall;
   final BlockPos zero;
   /** The land's own height over the floor, as it was before the first build. */
   final int[] land;
   private final BlockState[] cells;
   /** The first few blocks the last writing changed, for the log. */
   final List<String> last = new ArrayList<>();

   Chapter4Kit(BlockPos zero, int r, int down, int up, int[] land) {
      this.zero = zero;
      this.r = r;
      this.down = down;
      this.up = up;
      this.w = 2 * r + 1;
      this.tall = up - down + 1;
      this.land = land;
      this.cells = new BlockState[this.w * this.w * this.tall];
   }

   private int index(int u, int h, int v) {
      return ((u + this.r) * this.w + v + this.r) * this.tall + h - this.down;
   }

   boolean holds(int u, int h, int v) {
      return Math.abs(u) <= this.r && Math.abs(v) <= this.r && h >= this.down && h <= this.up;
   }

   int land(int u, int v) {
      return this.land[(Math.clamp(u, -this.r, this.r) + this.r) * this.w + Math.clamp(v, -this.r, this.r) + this.r];
   }

   void set(int u, int h, int v, BlockState state) {
      if (this.holds(u, h, v)) {
         this.cells[this.index(u, h, v)] = state;
      }
   }

   void set(int u, int h, int v, Block block) {
      this.set(u, h, v, block.defaultBlockState());
   }

   BlockState get(int u, int h, int v) {
      return this.holds(u, h, v) ? this.cells[this.index(u, h, v)] : null;
   }

   boolean open(int u, int h, int v) {
      BlockState there = this.get(u, h, v);
      return there == null || there.isAir();
   }

   void put(int u, int h, int v, BlockState state) {
      if (this.open(u, h, v)) {
         this.set(u, h, v, state);
      }
   }

   void box(int u0, int h0, int v0, int u1, int h1, int v1, BlockState state) {
      for (int u = Math.min(u0, u1); u <= Math.max(u0, u1); u++) {
         for (int v = Math.min(v0, v1); v <= Math.max(v0, v1); v++) {
            for (int h = Math.min(h0, h1); h <= Math.max(h0, h1); h++) {
               this.set(u, h, v, state);
            }
         }
      }
   }

   void box(int u0, int h0, int v0, int u1, int h1, int v1, Block block) {
      this.box(u0, h0, v0, u1, h1, v1, block.defaultBlockState());
   }

   /** The topmost drawn block that is not air, looking down from here. */
   int top(int u, int v, int from) {
      for (int h = from; h >= this.down; h--) {
         BlockState there = this.get(u, h, v);
         if (there != null && !there.isAir()) {
            return h;
         }
      }
      return this.land(u, v);
   }

   /** One thing leaning from here to there: a beam, a rope, a brace. */
   void line(double u0, double h0, double v0, double u1, double h1, double v1, BlockState state) {
      int steps = (int)Math.ceil(Math.max(Math.abs(u1 - u0), Math.max(Math.abs(h1 - h0), Math.abs(v1 - v0))));
      for (int i = 0; i <= steps; i++) {
         double f = steps == 0 ? 0 : i / (double)steps;
         this.set((int)Math.round(u0 + (u1 - u0) * f), (int)Math.round(h0 + (h1 - h0) * f), (int)Math.round(v0 + (v1 - v0) * f), state);
      }
   }

   // ---------------------------------------------------------------- states

   static BlockState of(Block block) {
      return block.defaultBlockState();
   }

   static BlockState along(Block log, Direction.Axis axis) {
      return log.defaultBlockState().setValue(RotatedPillarBlock.AXIS, axis);
   }

   static BlockState stair(Block stair, Direction up) {
      return stair.defaultBlockState().setValue(StairBlock.FACING, up);
   }

   static BlockState under(Block stair, Direction up) {
      return stair(stair, up).setValue(StairBlock.HALF, Half.TOP);
   }

   static BlockState top(Block slab) {
      return slab.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.TOP);
   }

   static BlockState hanging(Block lantern) {
      return lantern.defaultBlockState().setValue(LanternBlock.HANGING, true);
   }

   static BlockState facing(Block block, Direction way) {
      return block.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, way);
   }

   // ---------------------------------------------------------------- chance, the same every time

   static double chance(int u, int h, int v, int seed) {
      long x = u * 73428767L ^ h * 912931L ^ v * 42317861L ^ seed * 1299721L;
      x = (x ^ x >>> 33) * 0xff51afd7ed558ccdL;
      x = (x ^ x >>> 33) * 0xc4ceb9fe1a85ec53L;
      return ((x ^ x >>> 33) >>> 11) / (double)(1L << 53);
   }

   /** Smooth, -1 to 1, patches about so many blocks wide. */
   static double patch(double u, double v, double wide, int seed) {
      double x = u / wide, y = v / wide;
      int a = (int)Math.floor(x), b = (int)Math.floor(y);
      double f = x - a, g = y - b;
      f = f * f * (3 - 2 * f);
      g = g * g * (3 - 2 * g);
      double top = chance(a, 0, b, seed) * (1 - f) + chance(a + 1, 0, b, seed) * f, low = chance(a, 0, b + 1, seed) * (1 - f) + chance(a + 1, 0, b + 1, seed) * f;
      return (top * (1 - g) + low * g) * 2 - 1;
   }

   static double smooth(double from, double to, double x) {
      double t = Math.clamp((x - from) / (to - from), 0.0, 1.0);
      return t * t * (3 - 2 * t);
   }

   @SafeVarargs
   static BlockState pick(double chance, Block... of) {
      return of[Math.min(of.length - 1, (int)(chance * of.length))].defaultBlockState();
   }

   // ---------------------------------------------------------------- the land

   /** The height of the topmost block of real ground: under trees, plants, snow and water. */
   static int ground(ServerLevel level, int x, int z) {
      level.getChunk(x >> 4, z >> 4);
      BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos(x, level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z) - 1, z);
      while (p.getY() > level.getMinBuildHeight()) {
         BlockState state = level.getBlockState(p);
         if (!state.is(BlockTags.LEAVES) && !state.is(BlockTags.LOGS) && !state.is(BlockTags.SNOW) && state.isSolidRender(level, p) || state.is(Blocks.SNOW_BLOCK) || state.is(Blocks.DIRT_PATH)) {
            break;
         }
         p.move(0, -1, 0);
      }
      return p.getY();
   }

   /** Trees on ground that was changed are felled; nothing is left hanging in the air. */
   void fell(ServerLevel level) {
      BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
      for (int u = -this.r + 1; u < this.r; u++) {
         for (int v = -this.r + 1; v < this.r; v++) {
            int top = this.top(u, v, this.up), high = level.getHeight(Heightmap.Types.WORLD_SURFACE, this.zero.getX() + u, this.zero.getZ() + v) - this.zero.getY();
            for (int h = top + 1; h <= Math.min(high, this.up); h++) {
               if (this.get(u, h, v) == null) {
                  BlockState there = level.getBlockState(p.set(this.zero.getX() + u, this.zero.getY() + h, this.zero.getZ() + v));
                  if (there.is(BlockTags.LEAVES) || there.is(BlockTags.LOGS) || there.is(Blocks.VINE) || there.is(Blocks.BEE_NEST) || there.is(Blocks.SNOW)) {
                     this.set(u, h, v, AIR);
                  }
               }
            }
         }
      }
   }

   // ---------------------------------------------------------------- into the world

   int write(ServerLevel level) {
      return this.write(level, -this.r, this.down, -this.r, this.r, this.up, this.r);
   }

   /** Joins fences, walls and bars to what is beside them, then writes this box of it at once. Gives the count of blocks changed. */
   int write(ServerLevel level, int u0, int h0, int v0, int u1, int h1, int v1) {
      BlockGetter drawn = this.drawn();
      BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
      int changed = 0;
      for (int u = u0; u <= u1; u++) {
         for (int v = v0; v <= v1; v++) {
            for (int h = h0; h <= h1; h++) {
               BlockState state = this.get(u, h, v);
               if (state == null) {
                  continue;
               }
               if (state.getBlock() instanceof CrossCollisionBlock || state.getBlock() instanceof WallBlock) {
                  state = join(state, drawn, new BlockPos(u, h, v));
               }
               p.set(this.zero.getX() + u, this.zero.getY() + h, this.zero.getZ() + v);
               if (level.getBlockState(p) != state) {
                  level.setBlock(p, state, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SUPPRESS_DROPS);
                  if (++changed <= 20) {
                     this.last.add("(" + u + ", " + h + ", " + v + ") " + state);
                  }
               }
            }
         }
      }
      return changed;
   }

   private BlockGetter drawn() {
      return new BlockGetter() {
         @Override
         public BlockState getBlockState(BlockPos p) {
            BlockState state = Chapter4Kit.this.get(p.getX(), p.getY(), p.getZ());
            return state == null ? p.getY() > Chapter4Kit.this.land(p.getX(), p.getZ()) ? AIR : Blocks.STONE.defaultBlockState() : state;
         }

         @Override
         public net.minecraft.world.level.material.FluidState getFluidState(BlockPos p) {
            return this.getBlockState(p).getFluidState();
         }

         @Override
         public net.minecraft.world.level.block.entity.BlockEntity getBlockEntity(BlockPos p) {
            return null;
         }

         @Override
         public int getHeight() {
            return 384;
         }

         @Override
         public int getMinBuildHeight() {
            return -64;
         }
      };
   }

   private static BlockState join(BlockState state, BlockGetter drawn, BlockPos p) {
      for (Direction way : Direction.Plane.HORIZONTAL) {
         BlockPos q = p.relative(way);
         BlockState other = drawn.getBlockState(q);
         boolean full = other.isFaceSturdy(drawn, q, way.getOpposite()) && !Block.isExceptionForConnection(other);
         if (state.getBlock() instanceof WallBlock) {
            boolean to = full || other.getBlock() instanceof WallBlock || other.getBlock() instanceof IronBarsBlock;
            WallSide side = !to ? WallSide.NONE : drawn.getBlockState(p.above()).isSolidRender(drawn, p.above()) ? WallSide.TALL : WallSide.LOW;
            state = state.setValue(switch (way) {
               case NORTH -> WallBlock.NORTH_WALL;
               case EAST -> WallBlock.EAST_WALL;
               case SOUTH -> WallBlock.SOUTH_WALL;
               default -> WallBlock.WEST_WALL;
            }, side);
         } else {
            boolean to = state.getBlock() instanceof FenceBlock ? full || other.getBlock() instanceof FenceBlock || other.getBlock() instanceof FenceGateBlock
               : full || other.getBlock() instanceof IronBarsBlock || other.getBlock() instanceof WallBlock;
            state = state.setValue(switch (way) {
               case NORTH -> CrossCollisionBlock.NORTH;
               case EAST -> CrossCollisionBlock.EAST;
               case SOUTH -> CrossCollisionBlock.SOUTH;
               default -> CrossCollisionBlock.WEST;
            }, to);
         }
      }
      return state.getBlock() instanceof WallBlock ? state.setValue(WallBlock.UP, true) : state;
   }
}
