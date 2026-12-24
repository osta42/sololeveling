package com.hollowcrown;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.CrossCollisionBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.MultifaceBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SeaPickleBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.block.state.properties.WallSide;

/**
 * Digs a way down: first the hollow (`dig`), then `line`, which gives every block the hollow touches its stone, then what
 * stands in it. All heights count from the ground at the site's middle (0 is its top block).
 */
final class WasteUnderKit {
   static final int FLOOR = 0, WALL = 1, ROOF = 2;
   static final BlockState WATER = Blocks.WATER.defaultBlockState(), CHAIN = Blocks.CHAIN.defaultBlockState();
   static final BlockState LAMP = Blocks.SOUL_LANTERN.defaultBlockState(), HUNG = LAMP.setValue(LanternBlock.HANGING, true);
   static final BlockState DEAD = Blocks.LANTERN.defaultBlockState();

   /** The stone at a spot the hollow touches. `face`: FLOOR below it, WALL beside it, ROOF above it. */
   interface Paint {
      BlockState at(int room, int x, int y, int z, int face);
   }

   final WastePiece p;
   final int y0;
   private final Map<Long, Integer> hollow = new HashMap<>();
   private final Set<Long> joints = new HashSet<>();

   WasteUnderKit(WastePiece p) {
      this.p = p;
      this.y0 = p.y0;
   }

   /** The land's top block at x, z, counted from the middle's. */
   int top(int x, int z) {
      return this.p.ground(x, z) - this.y0;
   }

   private static long key(int x, int y, int z) {
      return BlockPos.asLong(x, y, z);
   }

   // ---- digging

   /** Takes a block out. Above the land it only clears the loose ash and dead bushes. */
   void dig(int room, int x, int y, int z) {
      if (Math.abs(x) >= this.p.site.reach() || Math.abs(z) >= this.p.site.reach()) {
         throw new IllegalStateException(this.p.site.name() + " has no room for a wall round " + x + " " + y + " " + z);
      }
      if (y <= this.top(x, z) + 2) {
         this.hollow.put(key(x, y, z), room);
      }
   }

   void box(int room, int x0, int y0, int z0, int x1, int y1, int z1) {
      for (int x = x0; x <= x1; x++) {
         for (int z = z0; z <= z1; z++) {
            for (int y = y0; y <= y1; y++) {
               this.dig(room, x, y, z);
            }
         }
      }
   }

   boolean dug(int x, int y, int z) {
      return this.hollow.containsKey(key(x, y, z));
   }

   /** Writes the hollow and the stone round it. */
   void line(Paint paint) {
      Map<Long, Integer> skin = new HashMap<>();
      for (Map.Entry<Long, Integer> e : this.hollow.entrySet()) {
         BlockPos at = BlockPos.of(e.getKey());
         this.p.set(at.getX(), this.y0 + at.getY(), at.getZ(), WastePiece.AIR);
         for (Direction d : Direction.values()) {
            int x = at.getX() + d.getStepX(), y = at.getY() + d.getStepY(), z = at.getZ() + d.getStepZ();
            if (!this.dug(x, y, z) && y <= this.top(x, z)) {
               int face = d == Direction.DOWN ? FLOOR : d == Direction.UP ? ROOF : WALL;
               // a block that is both, such as the top of a step, is a floor first, then a roof; the lower room number wins
               skin.merge(key(x, y, z), order(face) * 100 + e.getValue(), Math::min);
            }
         }
      }
      for (Map.Entry<Long, Integer> e : skin.entrySet()) {
         BlockPos at = BlockPos.of(e.getKey());
         int o = e.getValue() / 100, face = o == 0 ? FLOOR : o == 1 ? ROOF : WALL;
         BlockState stone = paint.at(e.getValue() % 100, at.getX(), at.getY(), at.getZ(), face);
         boolean falls = stone.getBlock() instanceof net.minecraft.world.level.block.FallingBlock && this.dug(at.getX(), at.getY() - 1, at.getZ());
         this.set(at.getX(), at.getY(), at.getZ(), falls ? Blocks.TUFF.defaultBlockState() : stone);
      }
   }

   private static int order(int face) {
      return face == FLOOR ? 0 : face == ROOF ? 1 : 2;
   }

   // ---- building

   void set(int x, int y, int z, BlockState s) {
      this.p.set(x, this.y0 + y, z, s);
      if (s.getBlock() instanceof WallBlock || s.getBlock() instanceof CrossCollisionBlock) {
         this.joints.add(key(x, y, z));
      }
   }

   void set(int x, int y, int z, Block b) {
      this.set(x, y, z, b.defaultBlockState());
   }

   void fill(int x0, int y0, int z0, int x1, int y1, int z1, BlockState s) {
      for (int x = Math.min(x0, x1); x <= Math.max(x0, x1); x++) {
         for (int z = Math.min(z0, z1); z <= Math.max(z0, z1); z++) {
            for (int y = Math.min(y0, y1); y <= Math.max(y0, y1); y++) {
               this.set(x, y, z, s);
            }
         }
      }
   }

   void fill(int x0, int y0, int z0, int x1, int y1, int z1, Block b) {
      this.fill(x0, y0, z0, x1, y1, z1, b.defaultBlockState());
   }

   BlockState get(int x, int y, int z) {
      return this.p.get(x, this.y0 + y, z);
   }

   /** Open space, as far as this piece knows. */
   boolean open(int x, int y, int z) {
      BlockState s = this.get(x, y, z);
      return s == null ? y > this.top(x, z) : s.isAir();
   }

   boolean solid(int x, int y, int z) {
      BlockState s = this.get(x, y, z);
      return s == null ? y <= this.top(x, z) : s.isCollisionShapeFullBlock(EmptyBlockGetter.INSTANCE, BlockPos.ZERO);
   }

   /** Only where there is air and something firm below. */
   void stand(int x, int y, int z, BlockState s) {
      BlockState under = this.get(x, y - 1, z);
      if (this.open(x, y, z) && (this.solid(x, y - 1, z) || under != null && under.getBlock() instanceof WallBlock)) {
         this.set(x, y, z, s);
      }
   }

   void chest(int x, int y, int z, Direction front, String table) {
      this.p.chest(x, this.y0 + y, z, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, front), table);
   }

   /** A lamp hanging `drop` blocks of chain under a roof at about y; the chain is made as long as the real roof needs. */
   void hang(int x, int y, int z, int drop, boolean lit) {
      int lamp = y - drop - 1, roof = lamp + 1;
      while (roof < lamp + 14 && this.open(x, roof, z)) {
         roof++;
      }
      if (!this.open(x, lamp, z) || !this.solid(x, roof, z)) {
         return;
      }
      for (int i = lamp + 1; i < roof; i++) {
         this.set(x, i, z, CHAIN);
      }
      this.set(x, lamp, z, lit ? HUNG : CHAIN);
   }

   /** A cold torch on the wall behind it, `out` away from the wall; it looks for that wall up to four blocks back. */
   void torch(int x, int y, int z, Direction out) {
      for (int i = 0; i < 5 && this.open(x, y, z); i++) {
         if (this.solid(x - out.getStepX(), y, z - out.getStepZ())) {
            this.set(x, y, z, facing(Blocks.SOUL_WALL_TORCH, out));
            return;
         }
         x -= out.getStepX();
         z -= out.getStepZ();
      }
   }

   /** Loose ash on a floor, 1 to 8 eighths. */
   void ash(int x, int y, int z, int eighths) {
      if (eighths > 0) {
         this.stand(x, y, z, eighths >= 8 ? Fill.state(Mat.ASH) : Fill.state(Mat.of(Mat.ASH_LAYERS, eighths)));
      }
   }

   /** Glow lichen on the side of the block in direction `on`, in the air at x, y, z. */
   void lichen(int x, int y, int z, Direction on) {
      if (this.open(x, y, z) && this.solid(x + on.getStepX(), y + on.getStepY(), z + on.getStepZ())) {
         this.set(x, y, z, Blocks.GLOW_LICHEN.defaultBlockState().setValue(MultifaceBlock.getFaceProperty(on), true));
      }
   }

   void pickles(int x, int y, int z, int n) {
      this.set(x, y, z, Blocks.SEA_PICKLE.defaultBlockState().setValue(SeaPickleBlock.PICKLES, n).setValue(SeaPickleBlock.WATERLOGGED, true));
   }

   /** A slow noise, -1 to 1, for patches of wear instead of single blocks. */
   double patch(int x, int y, int z, double size) {
      return Terrain.noise((this.p.site.x() + x + 0.37 * y) / size, (this.p.site.z() + z + 0.81 * y) / size, 7100);
   }

   int hash(int x, int y, int z) {
      return this.p.hash(x, y, z) & 0xFFFF;
   }

   // ---- block states

   /** A step that rises towards `up`. */
   static BlockState step(Block stairs, Direction up) {
      return stairs.defaultBlockState().setValue(StairBlock.FACING, up);
   }

   /** The same upside down: a bracket under a ledge, its thick side at `up`. */
   static BlockState bracket(Block stairs, Direction up) {
      return step(stairs, up).setValue(StairBlock.HALF, Half.TOP);
   }

   static BlockState slab(Block slab, boolean top) {
      return slab.defaultBlockState().setValue(SlabBlock.TYPE, top ? SlabType.TOP : SlabType.BOTTOM);
   }

   static BlockState along(Block pillar, Direction.Axis axis) {
      return pillar.defaultBlockState().setValue(RotatedPillarBlock.AXIS, axis);
   }

   static BlockState facing(Block b, Direction d) {
      return b.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, d);
   }

   /** Walls, bars and fences take hold of what stands beside them: nothing else does it while a chunk is made. */
   void join() {
      for (long j : this.joints) {
         BlockPos at = BlockPos.of(j);
         int x = at.getX(), y = at.getY(), z = at.getZ();
         BlockState s = this.get(x, y, z);
         boolean wall = s.getBlock() instanceof WallBlock;
         if (!wall && !(s.getBlock() instanceof CrossCollisionBlock)) {
            continue;
         }
         boolean covered = this.solid(x, y + 1, z) || this.get(x, y + 1, z) != null && this.get(x, y + 1, z).getBlock() instanceof WallBlock;
         boolean n = this.holds(x, y, z, Direction.NORTH), e = this.holds(x, y, z, Direction.EAST), so = this.holds(x, y, z, Direction.SOUTH), w = this.holds(x, y, z, Direction.WEST);
         if (wall) {
            WallSide side = covered ? WallSide.TALL : WallSide.LOW;
            s = s.setValue(WallBlock.NORTH_WALL, n ? side : WallSide.NONE).setValue(WallBlock.EAST_WALL, e ? side : WallSide.NONE)
                  .setValue(WallBlock.SOUTH_WALL, so ? side : WallSide.NONE).setValue(WallBlock.WEST_WALL, w ? side : WallSide.NONE)
                  .setValue(WallBlock.UP, !(n && so && !e && !w || e && w && !n && !so));
         } else {
            s = s.setValue(CrossCollisionBlock.NORTH, n).setValue(CrossCollisionBlock.EAST, e).setValue(CrossCollisionBlock.SOUTH, so).setValue(CrossCollisionBlock.WEST, w);
         }
         this.p.set(x, this.y0 + y, z, s);
      }
   }

   private boolean holds(int x, int y, int z, Direction d) {
      int nx = x + d.getStepX(), nz = z + d.getStepZ();
      BlockState s = this.get(nx, y, nz);
      return this.solid(nx, y, nz) || s != null && (s.getBlock() instanceof WallBlock || s.getBlock() instanceof CrossCollisionBlock);
   }
}
