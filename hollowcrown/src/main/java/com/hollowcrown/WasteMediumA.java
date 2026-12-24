package com.hollowcrown;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.CrossCollisionBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.block.state.properties.StairsShape;
import net.minecraft.world.level.block.state.properties.WallSide;

/**
 * The Greywaste: two watchtowers (WasteWatch), the shrine (WasteShrine), the old crossroads (WasteCrossroads) and the
 * channel bridge (WasteBridge). This class is also their sketch pad: heights count from the ground at the middle (h 0
 * is its highest solid block), and at the end it lays the drifts and the dust and joins walls, fences and stairs.
 */
final class WasteMediumA {
   static final Direction N = Direction.NORTH, E = Direction.EAST, S = Direction.SOUTH, W = Direction.WEST;

   private record Mound(double x, double z, double wind, double lee, double wide, double high) {
   }

   private final WastePiece p;
   /** The world height of h 0. */
   final int f;
   private final Map<Long, BlockState> blocks = new HashMap<>();
   private final List<Mound> mounds = new ArrayList<>();

   private WasteMediumA(WastePiece p) {
      this.p = p;
      this.f = p.y0;
   }

   static void build(WastePiece p) {
      WasteMediumA b = new WasteMediumA(p);
      switch (p.site.name()) {
         case "west-watchtower" -> WasteWatch.stone(b);
         case "east-watchtower" -> WasteWatch.timber(b);
         case "ash-shrine" -> WasteShrine.build(b);
         case "old-crossroads" -> WasteCrossroads.build(b);
         default -> WasteBridge.build(b);
      }
      b.finish();
   }

   // ---- setting ----

   private static long key(int x, int h, int z) {
      return BlockPos.asLong(x, h, z);
   }

   void put(int x, int h, int z, BlockState state) {
      this.blocks.put(key(x, h, z), state);
   }

   void put(int x, int h, int z, Block block) {
      this.put(x, h, z, block.defaultBlockState());
   }

   /** Only where nothing of this piece stands yet. */
   void soft(int x, int h, int z, BlockState state) {
      this.blocks.putIfAbsent(key(x, h, z), state);
   }

   void box(int x0, int h0, int z0, int x1, int h1, int z1, BlockState state) {
      for (int x = Math.min(x0, x1); x <= Math.max(x0, x1); x++) {
         for (int z = Math.min(z0, z1); z <= Math.max(z0, z1); z++) {
            for (int h = Math.min(h0, h1); h <= Math.max(h0, h1); h++) {
               this.put(x, h, z, state);
            }
         }
      }
   }

   /** Keeps a space empty: no land, no drift. */
   void air(int x0, int h0, int z0, int x1, int h1, int z1) {
      this.box(x0, h0, z0, x1, h1, z1, WastePiece.AIR);
   }

   BlockState at(int x, int h, int z) {
      return this.blocks.get(key(x, h, z));
   }

   boolean solid(int x, int h, int z) {
      BlockState s = this.at(x, h, z);
      return s == null ? h <= this.ground(x, z) : full(s);
   }

   private static boolean full(BlockState s) {
      return s.isCollisionShapeFullBlock(EmptyBlockGetter.INSTANCE, BlockPos.ZERO);
   }

   /** The land's highest solid block here, counted like h. */
   int ground(int x, int z) {
      return this.p.ground(x, z) - this.f;
   }

   /** Blocks to the middle of the nearest living road. */
   double trail(int x, int z) {
      return Terrain.trail(this.p.site.x() + x, this.p.site.z() + z);
   }

   /** A chest and its table; the space over it stays free so it opens. */
   void chest(int x, int h, int z, Direction facing, String table) {
      this.put(x, h, z, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, facing));
      this.air(x, h + 1, z, x, h + 1, z);
      this.tables.put(key(x, h, z), table);
   }

   private final Map<Long, String> tables = new HashMap<>();

   // ---- shapes and stone ----

   static BlockState stair(Block block, Direction up, boolean hanging) {
      return block.defaultBlockState().setValue(StairBlock.FACING, up).setValue(StairBlock.HALF, hanging ? Half.TOP : Half.BOTTOM);
   }

   static BlockState slab(Block block, boolean upper) {
      return block.defaultBlockState().setValue(SlabBlock.TYPE, upper ? SlabType.TOP : SlabType.BOTTOM);
   }

   static BlockState log(Block block, Direction.Axis axis) {
      return block.defaultBlockState().setValue(RotatedPillarBlock.AXIS, axis);
   }

   /** 0 to 1, steady for a place. */
   double unit(int x, int h, int z, int salt) {
      return (Terrain.hash(this.p.site.x() + x, this.p.site.z() + z, 7000 + h * 31 + salt) & 0xFFFF) / 65536.0;
   }

   /** Broad patches, about -1 to 1. */
   double patch(double x, double h, double z, double size, int salt) {
      return Terrain.noise((this.p.site.x() + x + 0.61 * h) / size, (this.p.site.z() + z - 0.73 * h) / size, 7300 + salt);
   }

   /** Stone in patches: the first block is the common one, the others come in veins, the last the rarest. */
   BlockState mix(int x, int h, int z, Block... of) {
      double v = 1.25 * this.patch(x, h, z, 4.5, 1) + 0.5 * (this.unit(x, h, z, 2) - 0.5);
      int i = v < 0.12 ? 0 : v < 0.36 ? 1 : v < 0.6 ? 2 : 3;
      return of[Math.min(i, of.length - 1)].defaultBlockState();
   }

   /** From two blocks below the land up to h: nothing stands on a slope with air under it. */
   void foot(int x, int h, int z, Block... of) {
      for (int y = Math.min(this.ground(x, z) - 2, h); y <= h; y++) {
         this.put(x, y, z, this.mix(x, y, z, of));
      }
   }

   // ---- ash ----

   /** A drift: a long slope to the west where the wind comes from, a short one behind. */
   void drift(double x, double z, double wind, double lee, double wide, double high) {
      this.mounds.add(new Mound(x, z, wind, lee, wide, high));
   }

   private double mound(int x, int z) {
      double best = 0;
      for (Mound m : this.mounds) {
         double wx = x + 1.6 * Terrain.noise((this.p.site.x() + x) / 6.0, (this.p.site.z() + z) / 6.0, 7401);
         double t = wx < m.x ? (m.x - wx) / m.wind : (wx - m.x) / m.lee, d = Math.hypot(t, (z - m.z) / m.wide);
         best = Math.max(best, m.high * (1 - Terrain.smooth(0, 1, d)));
      }
      return best;
   }

   private void finish() {
      int reach = this.p.site.reach();
      BlockState ash = Fill.state(Mat.ASH);
      for (int x = -reach; x <= reach; x++) {
         for (int z = -reach; z <= reach; z++) {
            double m = this.mound(x, z);
            if (m < 0.12 || this.trail(x, z) < 4.2) {
               continue;
            }
            double top = Terrain.exact(this.p.site.x() + x, this.p.site.z() + z) + 0.5 + m - this.f;
            int whole = (int) Math.floor(top), thin = (int) ((top - whole) * 8);
            boolean kept = false; // a space kept empty: the drift stops under it
            for (int h = this.ground(x, z) + 1; h <= whole && !kept; h++) {
               kept = this.at(x, h, z) == WastePiece.AIR;
               this.soft(x, h, z, ash);
            }
            if (!kept && thin > 0 && this.solid(x, whole, z)) {
               this.soft(x, whole + 1, z, layer(thin));
            }
         }
      }
      this.dust();
      this.join();
      this.blocks.forEach((k, s) -> {
         int x = BlockPos.getX(k), h = BlockPos.getY(k), z = BlockPos.getZ(k);
         String table = this.tables.get(k);
         if (table != null) {
            this.p.chest(x, this.f + h, z, s, table);
         } else {
            this.p.set(x, this.f + h, z, s);
         }
      });
   }

   static BlockState layer(int eighths) {
      return Fill.state(Mat.of(Mat.ASH_LAYERS, eighths));
   }

   /** Thin ash on what lies open to the sky, thicker on the sheltered east of things that stand higher. */
   private void dust() {
      Map<Long, Integer> tops = new HashMap<>();
      this.blocks.forEach((k, s) -> {
         if (!s.isAir()) {
            tops.merge(key(BlockPos.getX(k), 0, BlockPos.getZ(k)), BlockPos.getY(k), Math::max);
         }
      });
      tops.forEach((k, h) -> {
         int x = BlockPos.getX(k), z = BlockPos.getZ(k);
         BlockState s = this.at(x, h, z), over = this.at(x, h + 1, z);
         if (s.getBlock() instanceof AshLayers || !full(s) || h < this.ground(x, z) || over != null && this.tables.containsKey(key(x, h, z))) {
            return;
         }
         if (this.trail(x, z) < 4) {
            return;
         }
         int up = tops.getOrDefault(key(x - 1, 0, z), -99) > h + 1 ? 2 : 0;
         int n = (int) Math.round(3.4 * this.patch(x, h, z, 5, 9) + 0.9 + up);
         if (n > 0) {
            this.blocks.put(key(x, h + 1, z), layer(Math.min(n, 6)));
         }
      });
   }

   // ---- joining: nothing tells a block of its neighbours while a chunk is made ----

   private void join() {
      Map<Long, BlockState> done = new HashMap<>();
      this.blocks.forEach((k, s) -> {
         int x = BlockPos.getX(k), h = BlockPos.getY(k), z = BlockPos.getZ(k);
         Block b = s.getBlock();
         if (b instanceof StairBlock) {
            done.put(k, s.setValue(StairBlock.SHAPE, this.corner(s, x, h, z)));
         } else if (b instanceof FenceBlock || b instanceof IronBarsBlock) {
            done.put(k, s.setValue(CrossCollisionBlock.NORTH, this.joins(b, x, h, z, N)).setValue(CrossCollisionBlock.EAST, this.joins(b, x, h, z, E))
                  .setValue(CrossCollisionBlock.SOUTH, this.joins(b, x, h, z, S)).setValue(CrossCollisionBlock.WEST, this.joins(b, x, h, z, W)));
         } else if (b instanceof WallBlock) {
            boolean n = this.joins(b, x, h, z, N), e = this.joins(b, x, h, z, E), so = this.joins(b, x, h, z, S), w = this.joins(b, x, h, z, W);
            BlockState over = this.at(x, h + 1, z);
            boolean loaded = over != null && !over.isAir() && !(over.getBlock() instanceof AshLayers);
            WallSide side = loaded && full(over) ? WallSide.TALL : WallSide.LOW;
            boolean straight = n && so && !e && !w || e && w && !n && !so;
            done.put(k, s.setValue(WallBlock.NORTH_WALL, n ? side : WallSide.NONE).setValue(WallBlock.EAST_WALL, e ? side : WallSide.NONE)
                  .setValue(WallBlock.SOUTH_WALL, so ? side : WallSide.NONE).setValue(WallBlock.WEST_WALL, w ? side : WallSide.NONE).setValue(WallBlock.UP, !straight || loaded && !full(over)));
         }
      });
      this.blocks.putAll(done);
   }

   private boolean joins(Block b, int x, int h, int z, Direction d) {
      BlockState o = this.at(x + d.getStepX(), h, z + d.getStepZ());
      if (o == null) {
         return h <= this.ground(x + d.getStepX(), z + d.getStepZ());
      }
      return o.getBlock().getClass() == b.getClass() || b instanceof WallBlock && o.getBlock() instanceof IronBarsBlock || b instanceof IronBarsBlock && o.getBlock() instanceof WallBlock || full(o);
   }

   private StairsShape corner(BlockState s, int x, int h, int z) {
      Direction d = s.getValue(StairBlock.FACING);
      BlockState front = this.at(x + d.getStepX(), h, z + d.getStepZ()), back = this.at(x - d.getStepX(), h, z - d.getStepZ());
      if (stairs(front, s)) {
         Direction o = front.getValue(StairBlock.FACING);
         if (o.getAxis() != d.getAxis() && this.free(s, x, h, z, o.getOpposite())) {
            return o == d.getCounterClockWise() ? StairsShape.OUTER_LEFT : StairsShape.OUTER_RIGHT;
         }
      }
      if (stairs(back, s)) {
         Direction o = back.getValue(StairBlock.FACING);
         if (o.getAxis() != d.getAxis() && this.free(s, x, h, z, o)) {
            return o == d.getCounterClockWise() ? StairsShape.INNER_LEFT : StairsShape.INNER_RIGHT;
         }
      }
      return StairsShape.STRAIGHT;
   }

   private static boolean stairs(BlockState o, BlockState s) {
      return o != null && o.getBlock() instanceof StairBlock && o.getValue(StairBlock.HALF) == s.getValue(StairBlock.HALF);
   }

   private boolean free(BlockState s, int x, int h, int z, Direction d) {
      BlockState o = this.at(x + d.getStepX(), h, z + d.getStepZ());
      return !stairs(o, s) || o.getValue(StairBlock.FACING) != s.getValue(StairBlock.FACING);
   }
}
