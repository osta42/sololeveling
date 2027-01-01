package com.huntercampaign.places;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CrossCollisionBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;

/**
 * The drawing board of the Toll Pit: everything is drawn into an array first and written into the world once, so nothing that is
 * drawn can depend on what stood there, and a second build writes the same. u runs east, v south, h up from the pit's floor
 * (h 0 is the floor's own block). A cell that was never drawn stays as the land has it.
 */
class TollPitKit {
   static final int R = 78, DOWN = -14, UP = 92, W = 2 * R + 1, H = UP - DOWN + 1;
   static final BlockState AIR = Blocks.AIR.defaultBlockState(), WATER = Blocks.WATER.defaultBlockState();
   static final BlockState LOG = Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState(), BEAM = Blocks.STRIPPED_DARK_OAK_LOG.defaultBlockState(), BARK = Blocks.SPRUCE_LOG.defaultBlockState();
   static final BlockState PLANK = Blocks.SPRUCE_PLANKS.defaultBlockState(), DARK = Blocks.DARK_OAK_PLANKS.defaultBlockState(), PSLAB = Blocks.SPRUCE_SLAB.defaultBlockState(), PSTAIR = Blocks.SPRUCE_STAIRS.defaultBlockState();
   static final BlockState FENCE = Blocks.SPRUCE_FENCE.defaultBlockState(), DFENCE = Blocks.DARK_OAK_FENCE.defaultBlockState(), TRAP = Blocks.SPRUCE_TRAPDOOR.defaultBlockState();
   static final BlockState CHAIN = Blocks.CHAIN.defaultBlockState(), BARS = Blocks.IRON_BARS.defaultBlockState(), LAMP = Blocks.LANTERN.defaultBlockState(), LADDER = Blocks.LADDER.defaultBlockState();
   static final BlockState SLATE = Blocks.DEEPSLATE_TILES.defaultBlockState(), SLATE_SLAB = Blocks.DEEPSLATE_TILE_SLAB.defaultBlockState(), SLATE_STAIR = Blocks.DEEPSLATE_TILE_STAIRS.defaultBlockState();
   static final BlockState COBBLE = Blocks.COBBLED_DEEPSLATE.defaultBlockState(), COBBLE_SLAB = Blocks.COBBLED_DEEPSLATE_SLAB.defaultBlockState(), COBBLE_STAIR = Blocks.COBBLED_DEEPSLATE_STAIRS.defaultBlockState(), COBBLE_WALL = Blocks.COBBLED_DEEPSLATE_WALL.defaultBlockState();
   static final BlockState SAWN = Blocks.POLISHED_DEEPSLATE.defaultBlockState(), SAWN_SLAB = Blocks.POLISHED_DEEPSLATE_SLAB.defaultBlockState(), DEEP = Blocks.DEEPSLATE.defaultBlockState();
   static final Direction N = Direction.NORTH, E = Direction.EAST, S = Direction.SOUTH, O = Direction.WEST;

   private final BlockState[] cells = new BlockState[W * W * H];
   final int ox, oz, floor;
   /** The first few blocks the last writing changed, for the log. */
   final List<String> last = new ArrayList<>();

   TollPitKit(int ox, int oz, int floor) {
      this.ox = ox;
      this.oz = oz;
      this.floor = floor;
   }

   private static int index(int u, int h, int v) {
      return ((u + R) * W + v + R) * H + h - DOWN;
   }

   static boolean holds(int u, int h, int v) {
      return Math.abs(u) <= R && Math.abs(v) <= R && h >= DOWN && h <= UP;
   }

   void set(int u, int h, int v, BlockState state) {
      if (holds(u, h, v)) {
         this.cells[index(u, h, v)] = state;
      }
   }

   void set(int u, int h, int v, Block block) {
      this.set(u, h, v, block.defaultBlockState());
   }

   /** What is drawn there; null where the land stays. */
   BlockState get(int u, int h, int v) {
      return holds(u, h, v) ? this.cells[index(u, h, v)] : null;
   }

   boolean open(int u, int h, int v) {
      BlockState there = this.get(u, h, v);
      return there != null && there.isAir();
   }

   /** Only where nothing stands yet. */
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

   // ---------------------------------------------------------------- states

   static BlockState along(BlockState state, Direction.Axis axis) {
      return state.setValue(RotatedPillarBlock.AXIS, axis);
   }

   static BlockState along(BlockState state, Direction way) {
      return along(state, way.getAxis());
   }

   static BlockState stair(BlockState state, Direction up) {
      return state.setValue(StairBlock.FACING, up);
   }

   static BlockState under(BlockState stair, Direction up) {
      return stair.setValue(StairBlock.FACING, up).setValue(StairBlock.HALF, Half.TOP);
   }

   static BlockState top(BlockState slab) {
      return slab.setValue(SlabBlock.TYPE, SlabType.TOP);
   }

   static BlockState ladder(Direction away) {
      return LADDER.setValue(net.minecraft.world.level.block.LadderBlock.FACING, away);
   }

   static BlockState hanging() {
      return LAMP.setValue(LanternBlock.HANGING, true);
   }

   /** A board standing upright against the block behind it: an open trapdoor, seen from the side "out". */
   static BlockState board(Direction out) {
      return TRAP.setValue(TrapDoorBlock.OPEN, true).setValue(TrapDoorBlock.FACING, out);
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

   // ---------------------------------------------------------------- into the world

   /** Joins fences, walls, bars and stairs to what is beside them, then writes everything at once. Gives the count of blocks changed. */
   int write(ServerLevel level) {
      BlockGetter drawn = new BlockGetter() {
         @Override
         public BlockState getBlockState(BlockPos p) {
            BlockState state = TollPitKit.this.get(p.getX(), p.getY(), p.getZ());
            return state == null ? Blocks.STONE.defaultBlockState() : state;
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
      List<int[]> joined = new ArrayList<>();
      for (int u = -R; u <= R; u++) {
         for (int v = -R; v <= R; v++) {
            for (int h = DOWN; h <= UP; h++) {
               BlockState state = this.cells[index(u, h, v)];
               if (state != null && (state.getBlock() instanceof CrossCollisionBlock || state.getBlock() instanceof WallBlock || state.getBlock() instanceof StairBlock)) {
                  joined.add(new int[] {u, h, v});
               }
            }
         }
      }
      BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
      for (int[] c : joined) {
         int i = index(c[0], c[1], c[2]);
         this.cells[i] = join(this.cells[i], drawn, p.set(c[0], c[1], c[2]).immutable());
      }
      int changed = 0;
      for (int u = -R; u <= R; u++) {
         for (int v = -R; v <= R; v++) {
            for (int h = DOWN; h <= UP; h++) {
               BlockState state = this.cells[index(u, h, v)];
               if (state != null) {
                  p.set(this.ox + u, this.floor + h, this.oz + v);
                  if (level.getBlockState(p) != state) {
                     level.setBlock(p, state, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SUPPRESS_DROPS);
                     changed++;
                     if (changed <= 20) {
                        this.last.add("(" + u + ", " + h + ", " + v + ") " + state);
                     }
                  }
               }
            }
         }
      }
      return changed;
   }

   private static BlockState join(BlockState state, BlockGetter drawn, BlockPos p) {
      if (state.getBlock() instanceof StairBlock) {
         return state; // drawn as they are meant
      }
      for (Direction way : Direction.Plane.HORIZONTAL) {
         BlockPos q = p.relative(way);
         BlockState other = drawn.getBlockState(q);
         boolean full = other.isFaceSturdy(drawn, q, way.getOpposite()) && !Block.isExceptionForConnection(other);
         if (state.getBlock() instanceof WallBlock) {
            boolean to = full || other.getBlock() instanceof WallBlock || other.getBlock() instanceof net.minecraft.world.level.block.IronBarsBlock;
            BlockState above = drawn.getBlockState(p.above());
            var side = !to ? net.minecraft.world.level.block.state.properties.WallSide.NONE
               : above.isSolidRender(drawn, p.above()) ? net.minecraft.world.level.block.state.properties.WallSide.TALL : net.minecraft.world.level.block.state.properties.WallSide.LOW;
            state = state.setValue(switch (way) {
               case NORTH -> WallBlock.NORTH_WALL;
               case EAST -> WallBlock.EAST_WALL;
               case SOUTH -> WallBlock.SOUTH_WALL;
               default -> WallBlock.WEST_WALL;
            }, side);
         } else {
            boolean to = state.getBlock() instanceof net.minecraft.world.level.block.FenceBlock
               ? full || other.getBlock() instanceof net.minecraft.world.level.block.FenceBlock || other.getBlock() instanceof net.minecraft.world.level.block.FenceGateBlock
               : full || other.getBlock() instanceof net.minecraft.world.level.block.IronBarsBlock || other.getBlock() instanceof WallBlock;
            state = state.setValue(switch (way) {
               case NORTH -> CrossCollisionBlock.NORTH;
               case EAST -> CrossCollisionBlock.EAST;
               case SOUTH -> CrossCollisionBlock.SOUTH;
               default -> CrossCollisionBlock.WEST;
            }, to);
         }
      }
      if (state.getBlock() instanceof WallBlock) {
         state = state.setValue(WallBlock.UP, true);
      }
      return state;
   }
}
