package com.hollowcrown;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CrossCollisionBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/**
 * What the caravan and the fighting pit share: pieces drawn in their own frame (l along, w across, turned as a whole),
 * worn ground, lines of wall that follow the land, dead trees, and the joints of fences and bars.
 */
abstract class FootFrame extends OuterCamp {
   static final BlockState BARREL = CampBuild.BARREL, HAY = CampBuild.HAY, AIR = CampBuild.AIR, BROWN_C = CampBuild.BROWN_C;
   static final BlockState BARREL_UP = BARREL.setValue(net.minecraft.world.level.block.BarrelBlock.FACING, Direction.UP);
   static final BlockState HANGING = CampBuild.LANTERN.setValue(LanternBlock.HANGING, true), LADDER = Blocks.LADDER.defaultBlockState();
   static final BlockState IRON_BARS = Blocks.IRON_BARS.defaultBlockState(), COPPER = Blocks.RAW_COPPER_BLOCK.defaultBlockState(), CHAIN = Blocks.CHAIN.defaultBlockState();
   private int cu, cv;
   private Rotation turn = Rotation.NONE;
   /** The ground the piece stands on, against the camp's own: the highest under it, so nothing is buried. */
   int base;
   /** How far inside worn ground each place lies, below nought outside it. */
   private final Map<Long, Double> worn = new HashMap<>();

   FootFrame(Camps.Camp camp) {
      super(camp);
   }

   final void stand(int cu, int cv, Rotation turn, int l0, int l1, int w0, int w1) {
      this.cu = cu;
      this.cv = cv;
      this.turn = turn;
      this.base = Integer.MIN_VALUE;
      for (int l = l0; l <= l1; l++) {
         for (int w = w0; w <= w1; w++) {
            int[] q = this.spot(l, w);
            this.base = Math.max(this.base, this.lie(q[0], q[1]));
         }
      }
      for (int l = l0; l <= l1; l++) {
         for (int w = w0; w <= w1; w++) {
            int[] q = this.spot(l, w);
            this.set(q[0], this.lie(q[0], q[1]) + 1, q[1], AIR); // loose ash
         }
      }
   }

   private int[] spot(int l, int w) {
      return switch (this.turn) {
         case CLOCKWISE_90 -> new int[] {this.cu - w, this.cv + l};
         case CLOCKWISE_180 -> new int[] {this.cu - l, this.cv - w};
         case COUNTERCLOCKWISE_90 -> new int[] {this.cu + w, this.cv - l};
         default -> new int[] {this.cu + l, this.cv + w};
      };
   }

   /** A block of the piece, dy above its base. */
   final void p(int l, int dy, int w, BlockState state) {
      int[] q = this.spot(l, w);
      this.set(q[0], this.base + dy, q[1], state.rotate(this.turn));
   }

   /** A block of the piece and the same down to the land. */
   final void down(int l, int dy, int w, BlockState state) {
      int[] q = this.spot(l, w);
      for (int y = this.base + dy; y > this.lie(q[0], q[1]); y--) {
         this.set(q[0], y, q[1], state.rotate(this.turn));
      }
   }

   /** Something lying on the land itself, wherever the piece stands. */
   final void ground(int l, int w, BlockState state) {
      int[] q = this.spot(l, w);
      this.set(q[0], this.lie(q[0], q[1]) + 1, q[1], state.rotate(this.turn));
   }

   /** Packs stone under a foot where the land falls away. */
   final void footing(int l, int w) {
      int[] q = this.spot(l, w);
      for (int y = this.base; y > this.lie(q[0], q[1]); y--) {
         this.set(q[0], y, q[1], this.s.hearthA);
      }
   }

   /** A canvas tent on the highest ground under it, a stone edge where the land falls away. */
   final void pitch(int u, int v, boolean along, boolean openHigh, boolean torn, int seed) {
      this.stand(u, v, Rotation.NONE, -2, 2, -2, 2);
      int high = this.base;
      int[] on = {u, v};
      for (int du = -2; du <= 2; du++) {
         for (int dv = -2; dv <= 2; dv++) {
            if (this.lie(u + du, v + dv) == high) {
               on = new int[] {u + du, v + dv};
            }
         }
      }
      this.on(on[0], on[1], () -> this.tent(u, v, along, openHigh, 5, 5, torn, seed));
      for (int du = -2; du <= 2; du++) {
         for (int dv = -2; dv <= 2; dv++) {
            if (this.lie(u + du, v + dv) < high) {
               this.set(u + du, high, v + dv, Math.max(Math.abs(du), Math.abs(dv)) == 2 ? this.s.hearthA : this.s.trodA);
            }
         }
      }
   }

   /** Ground worn bare round a point, with a ragged edge. */
   final void trod(double r, int cu, int cv) {
      for (int u = -23; u <= 23; u++) {
         for (int v = -23; v <= 23; v++) {
            this.wear(u, v, r - dist(u - cu, v - cv));
         }
      }
   }

   /** A path as wide as `half` to either side through the points u, v, u, v, ... */
   final void path(double half, int... pts) {
      for (int u = -23; u <= 23; u++) {
         for (int v = -23; v <= 23; v++) {
            double near = 99;
            for (int i = 0; i + 3 < pts.length; i += 2) {
               double du = pts[i + 2] - pts[i], dv = pts[i + 3] - pts[i + 1];
               double t = Math.clamp(((u - pts[i]) * du + (v - pts[i + 1]) * dv) / (du * du + dv * dv), 0, 1);
               near = Math.min(near, Math.hypot(u - pts[i] - du * t, v - pts[i + 1] - dv * t));
            }
            this.wear(u, v, half - near);
         }
      }
   }

   private void wear(int u, int v, double in) {
      double rag = this.patch(u, v, 3.0, 341) * 1.3;
      this.worn.merge((long) u << 32 | v & 0xFFFFFFFFL, in + rag, Math::max);
      if (in + rag > 0) {
         double kind = this.patch(u, v, 4.0, 343);
         this.floor(u, v, kind > 0.3 ? this.s.trodB : kind < -0.55 ? this.s.patch : this.s.trodA);
      }
   }

   /** The loose ash runs out towards worn ground instead of ending in a ledge. After the paths, before anything built. */
   final void feather() {
      for (Map.Entry<Long, Double> e : this.worn.entrySet()) {
         double out = -e.getValue();
         int u = (int) (e.getKey() >> 32), v = e.getKey().intValue();
         if (out < 0 || out > 3 || dist(u, v) > 23) {
            continue;
         }
         BlockPos p = this.at(u, 0, v);
         double lies = Terrain.exact(p.getX(), p.getZ()) + 0.5;
         int thin = (int) ((lies - Math.floor(lies)) * 8), most = 2 + (int) (out * 1.8);
         if (thin > most && this.get(u, this.lie(u, v) + 1, v) == null) {
            this.set(u, this.lie(u, v) + 1, v, Fill.state(Mat.of(Mat.ASH_LAYERS, most)));
         }
      }
   }

   /** The cells of a line, each sharing a side with the next, so a wall on them has no holes. */
   final List<int[]> line(int u0, int v0, int u1, int v1) {
      Set<Long> seen = new LinkedHashSet<>();
      List<int[]> cells = new ArrayList<>();
      int n = 2 * Math.max(Math.abs(u1 - u0), Math.abs(v1 - v0)) + 1, pu = u0, pv = v0;
      for (int i = 0; i <= n; i++) {
         int u = (int) Math.round(u0 + (u1 - u0) * (double) i / n), v = (int) Math.round(v0 + (v1 - v0) * (double) i / n);
         if (u != pu && v != pv && seen.add((long) u << 32 | pv & 0xFFFFFFFFL)) {
            cells.add(new int[] {u, pv});
         }
         if (seen.add((long) u << 32 | v & 0xFFFFFFFFL)) {
            cells.add(new int[] {u, v});
         }
         pu = u;
         pv = v;
      }
      return cells;
   }

   /** A dead tree of the forest that is giving way: a stem that leans, two broken boughs, a root or two. */
   final void dead(int u, int v, int height) {
      BlockState bark = Blocks.DARK_OAK_WOOD.defaultBlockState();
      int bend = height / 2 + 1;
      this.on(u, v, () -> {
         for (int dy = 0; dy <= bend; dy++) {
            this.set(u, dy, v, bark);
         }
         for (int dy = bend; dy <= height; dy++) {
            this.set(u, dy, v + 1, bark);
         }
         this.set(u, height + 1, v + 1, this.s.fence);
         this.set(u, height + 2, v + 1, this.s.fence);
         this.set(u - 1, bend, v, axis(bark, Direction.Axis.X));
         this.set(u - 2, bend, v, this.s.fence);
         this.set(u - 2, bend + 1, v, this.s.fence);
         this.set(u + 1, height, v + 1, this.s.fence);
         this.set(u + 1, height + 1, v + 1, this.s.fence);
      });
      this.on(u + 1, v, () -> this.set(u + 1, 1, v, this.s.stairs.setValue(StairBlock.FACING, Direction.WEST)));
      this.on(u, v - 1, () -> this.set(u, 1, v - 1, this.s.stairs.setValue(StairBlock.FACING, Direction.SOUTH)));
   }

   /** A fallen trunk along u, following the land. */
   final void trunk(int u, int v, int length) {
      for (int k = 0; k < length; k++) {
         int at = u + k;
         this.on(at, v, () -> this.set(at, 1, v, axis(Blocks.DARK_OAK_WOOD.defaultBlockState(), Direction.Axis.X)));
      }
   }

   /** Joins fences and bars to what stands beside them: nothing does it for them while a chunk is made. Last of all. */
   final void join() {
      for (Map.Entry<Long, BlockState> e : this.blocks.entrySet()) {
         BlockState state = e.getValue();
         if (!(state.getBlock() instanceof CrossCollisionBlock)) {
            continue;
         }
         BlockPos pos = BlockPos.of(e.getKey());
         for (Direction d : Direction.Plane.HORIZONTAL) {
            BlockState other = this.blocks.get(pos.relative(d).asLong());
            if (other == null) {
               continue;
            }
            boolean sturdy = !(other.getBlock() instanceof LeavesBlock) && other.isFaceSturdy(EmptyBlockGetter.INSTANCE, BlockPos.ZERO, d.getOpposite());
            boolean to = state.getBlock() instanceof FenceBlock f ? other.getBlock() instanceof FenceBlock || f.connectsTo(other, sturdy, d.getOpposite()) : state.getBlock() instanceof IronBarsBlock b && (other.getBlock() instanceof IronBarsBlock || b.attachsTo(other, sturdy));
            state = state.setValue(switch (d) {
               case NORTH -> BlockStateProperties.NORTH;
               case SOUTH -> BlockStateProperties.SOUTH;
               case WEST -> BlockStateProperties.WEST;
               default -> BlockStateProperties.EAST;
            }, to);
         }
         e.setValue(state);
      }
   }
}
