package com.hollowcrown;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChainBlock;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.block.state.properties.StairsShape;
import net.minecraft.world.level.block.state.properties.WallSide;

/**
 * Four edge camps in old ruins, one on each road: gatehouse (pass), defensive wall (frost), watchtower (ember),
 * courtyard (verdant). Each is drawn in its own file; this one holds what they share. The ruin comes first: heavy
 * masonry given as a whole shape and a line where it broke, with dressed faces, a rubble core that shows in the break,
 * footings under the ground and ash blown against its west side. Then the hunters' light things: canvas, poles, planks.
 */
final class EdgeRuins extends OuterCamp {
   /** Old stone: dressed face in two shades, cracked near the break, the lowest courses, the rubble core, dressed trim. */
   record Stone(BlockState face, BlockState shade, BlockState crack, BlockState base, BlockState core, BlockState coreB, BlockState trim,
                BlockState stairs, BlockState slab) {
   }

   interface Shape {
      boolean in(int u, int dy, int v);
   }

   /** The height at which the masonry broke off, over (u, v). */
   interface Break {
      double at(int u, int v);
   }

   // canvas: aged cloth, warm against the grey stone, sewn with greyer panels, the hem brown from the ground
   static final BlockState CLOTH = b(Blocks.SMOOTH_SANDSTONE), CLOTH_STAIRS = b(Blocks.SMOOTH_SANDSTONE_STAIRS), CLOTH_SLAB = b(Blocks.SMOOTH_SANDSTONE_SLAB);
   static final BlockState WORN = b(Blocks.POLISHED_ANDESITE), WORN_STAIRS = b(Blocks.POLISHED_ANDESITE_STAIRS), WORN_SLAB = b(Blocks.POLISHED_ANDESITE_SLAB);
   static final BlockState HEM = b(Blocks.MUD_BRICK_STAIRS), HEM_SLAB = b(Blocks.MUD_BRICK_SLAB);
   static final BlockState AIR = CampBuild.AIR, BARREL = CampBuild.BARREL, LANTERN = CampBuild.LANTERN;
   static final BlockState POLE = b(Blocks.SPRUCE_FENCE), LOG = b(Blocks.SPRUCE_LOG), DARK = b(Blocks.DARK_OAK_LOG), BARE = b(Blocks.STRIPPED_SPRUCE_LOG);
   static final BlockState PLANK = b(Blocks.SPRUCE_PLANKS), PLANK_SLAB = b(Blocks.SPRUCE_SLAB), PLANK_STAIRS = b(Blocks.SPRUCE_STAIRS);
   static final BlockState CHAIN = b(Blocks.CHAIN), HANGING = LANTERN.setValue(LanternBlock.HANGING, true), BARS = b(Blocks.IRON_BARS);
   static final BlockState GRAVEL = b(Blocks.GRAVEL), COARSE = b(Blocks.COARSE_DIRT);

   /** Ground kept clear of drifts: paths, the guards' places, floors. World columns. */
   private final Set<Long> kept = new HashSet<>();
   /** The feet of tall masonry and the flat tops of broken masonry, in the world: where ash gathers. */
   private final Set<BlockPos> feet = new HashSet<>(), ledges = new HashSet<>();

   EdgeRuins(Camps.Camp camp) {
      super(camp);
   }

   static BlockState b(Block block) {
      return block.defaultBlockState();
   }

   @Override
   void draw() {
      switch (this.camp.name()) {
         case "pass-edge" -> EdgeGatehouse.draw(this);
         case "frost-edge" -> EdgeWall.draw(this);
         case "ember-edge" -> EdgeWatch.draw(this);
         default -> EdgeCourt.draw(this);
      }
      this.waygate();
      this.hearth(6);
      this.drifts();
      this.join();
   }

   // ---------------------------------------------------------------- ground

   /**
    * The old road runs on through the camp and round the waygate, sunk and cracked; feet have worn the ground bare between
    * it, the hearth and the tents. Worn ground fades out in patches, so no edge of a pad shows.
    */
   void worn(BlockState paved, BlockState pavedB) {
      for (int u = -17; u <= 17; u++) {
         for (int v = -17; v <= 17; v++) {
            BlockPos p = this.at(u, 0, v);
            double way = Terrain.trail(p.getX(), p.getZ()), n = this.patch(u, v, 5, 501), d = dist(u, v), fire = dist(u, v - 6);
            if (way < 2.6 + 0.6 * n) {
               this.floor(u, v, n > 0.15 ? (this.patch(u, v, 1.7, 502) > 0.1 ? pavedB : paved) : n > -0.3 ? GRAVEL : COARSE);
               this.keep(u, v);
            } else if (fire < 4.2 + n || d < 4.6 + n || d < 10 && this.patch(u, v, 6.5, 503) > 0.12 + d / 22) {
               this.floor(u, v, fire < 3.4 + n ? COARSE : this.patch(u, v, 3, 504) > 0.25 ? b(Blocks.TUFF) : GRAVEL);
            }
         }
      }
   }

   void keep(int u, int v) {
      BlockPos p = this.at(u, 0, v);
      this.kept.add(BlockPos.asLong(p.getX(), 0, p.getZ()));
   }

   /** A guard's place, kept clear of ash. */
   void post(int u, int v) {
      this.guard(u, v);
      for (int du = -1; du <= 1; du++) {
         for (int dv = -1; dv <= 1; dv++) {
            this.keep(u + du, v + dv);
            if (this.get(u + du, 0, v + dv) == null) {
               this.floor(u + du, v + dv, this.patch(u + du, v + dv, 3, 504) > 0.25 ? b(Blocks.TUFF) : GRAVEL);
            }
         }
      }
   }

   // ---------------------------------------------------------------- old masonry

   void mass(Stone p, int u0, int u1, int v0, int v1, int h, Shape shape, Break line) {
      this.mass(p, u0, u1, v0, v1, h, shape, line, (u, dy, v) -> false);
   }

   /**
    * Masonry that once filled {@code shape} up to {@code h}, broken off along {@code line}. {@code trim} picks its dressed
    * parts: arch rings, string courses, jambs. Its footing goes three blocks under the land wherever the land lies.
    */
   void mass(Stone p, int u0, int u1, int v0, int v1, int h, Shape shape, Break line, Shape trim) {
      Shape solid = (u, dy, v) -> dy >= 1 && dy <= h && u >= u0 && u <= u1 && v >= v0 && v <= v1 && dy <= Math.round(line.at(u, v)) && shape.in(u, dy, v);
      for (int u = u0; u <= u1; u++) {
         for (int v = v0; v <= v1; v++) {
            int low = this.lie(u, v);
            if (solid.in(u, Math.max(1, low + 1), v)) {
               for (int dy = low - 2; dy <= 0; dy++) {
                  this.set(u, dy, v, p.base);
               }
               this.feet.add(this.at(u, low + 1, v));
            }
            for (int dy = 1; dy <= h; dy++) {
               if (!solid.in(u, dy, v)) {
                  continue;
               }
               boolean inside = shape.in(u - 1, dy, v) && shape.in(u + 1, dy, v) && shape.in(u, dy, v - 1) && shape.in(u, dy, v + 1);
               this.set(u, dy, v, trim.in(u, dy, v) ? p.trim : inside ? this.core(p, u, dy, v) : this.face(p, u, dy, v, line.at(u, v) - dy));
            }
         }
      }
      // steps along the break, and the curve of arches
      for (int u = u0; u <= u1; u++) {
         for (int v = v0; v <= v1; v++) {
            for (int dy = 1; dy <= h + 1; dy++) {
               if (solid.in(u, dy, v) || !this.free(u, dy, v)) {
                  continue;
               }
               Direction one = null;
               int sides = 0;
               for (Direction d : Direction.Plane.HORIZONTAL) {
                  if (solid.in(u + d.getStepX(), dy, v + d.getStepZ()) && !solid.in(u - d.getStepX(), dy, v - d.getStepZ())) {
                     one = d;
                     sides++;
                  }
               }
               if (shape.in(u, dy, v) && dy > 1 && solid.in(u, dy - 1, v)) {
                  double n = this.patch(u + dy, v - dy, 2.2, 511);
                  if (sides >= 1 && n > 0.05) {
                     this.set(u, dy, v, p.stairs.setValue(StairBlock.FACING, one));
                  } else if (sides == 0 && n > 0.35) {
                     this.set(u, dy, v, p.slab);
                  } else {
                     this.ledges.add(this.at(u, dy, v));
                  }
               } else if (!shape.in(u, dy, v) && sides == 1 && dy > 2 && solid.in(u, dy + 1, v)) {
                  this.set(u, dy, v, p.stairs.setValue(StairBlock.FACING, one).setValue(StairBlock.HALF, Half.TOP));
               }
            }
         }
      }
   }

   private BlockState core(Stone p, int u, int dy, int v) {
      return Terrain.noise((u + dy * 0.7) / 2.1, (v - dy * 0.6) / 2.1, 512) > 0 ? p.core : p.coreB;
   }

   /** The dressed face: dark lowest courses, long patches of a second shade, cracks only where it is close to the break. */
   private BlockState face(Stone p, int u, int dy, int v, double below) {
      double along = u + v, n = Terrain.noise(along / 5.5, dy / 2.6, 513 + (this.camp.route() + 1) * 7);
      if (dy <= 1 || dy <= 3 && n > (dy - 2) * 0.35) {
         return p.base;
      }
      if (below < 2.5 && Terrain.noise(along / 1.8, dy / 1.8, 514) > -0.1) {
         return p.crack;
      }
      return n > 0.28 ? p.shade : n < -0.55 ? p.crack : p.face;
   }

   /** A broken line through points {t, height}, straight between them, roughened a little. */
   double line(double at, int u, int v, double rough, double... pts) {
      double t = Math.floor(at / 2.6 + 0.5 * this.patch(u, v, 3.1, 518)) * 2.6 + 1.3; // masonry parts in blocks of courses, not in a slope
      double y = pts[1];
      for (int i = 0; i + 3 < pts.length; i += 2) {
         if (t >= pts[i]) {
            double k = Math.min(1, (t - pts[i]) / (pts[i + 2] - pts[i]));
            y = pts[i + 1] + (pts[i + 3] - pts[i + 1]) * k;
         }
      }
      return y + rough * this.patch(u, v, 2.3, 515);
   }

   /** A heap where masonry came down: blocks of it below, steps and slabs round the edge. */
   void rubble(Stone p, double cu, double cv, double ru, double rv, double h) {
      for (int u = (int) (cu - ru - 1); u <= cu + ru + 1; u++) {
         for (int v = (int) (cv - rv - 1); v <= cv + rv + 1; v++) {
            double q = Math.hypot((u - cu) / ru, (v - cv) / rv) + 0.3 * this.patch(u, v, 1.9, 516);
            if (q >= 1 || dist(u, v) > 17.4 || !this.free(u, this.lie(u, v) + 1, v)) {
               continue;
            }
            double top = h * (1 - q * q) + 0.35;
            int low = this.lie(u, v), whole = (int) top;
            this.set(u, low, v, p.coreB);
            for (int dy = low + 1; dy <= low + whole; dy++) {
               if (this.free(u, dy, v)) {
                  this.set(u, dy, v, Terrain.noise(u / 1.6, v / 1.6 + dy, 517) > 0.2 ? p.crack : this.core(p, u, dy, v));
               }
            }
            if (top - whole > 0.4 && this.free(u, low + whole + 1, v)) {
               this.set(u, low + whole + 1, v, (this.hash(u, 3, v) & 1) == 0 ? p.slab : p.stairs.setValue(StairBlock.FACING, facingTowards((int) Math.signum(cu - u), (int) Math.signum(cv - v))));
            }
         }
      }
   }

   // ---------------------------------------------------------------- what the hunters brought

   private BlockState cloth(int u, int v, BlockState whole, BlockState patch, int seed) {
      return this.patch(u, v, 2.4, 520 + seed) > 0.2 ? patch : whole;
   }

   /**
    * A ridge tent for three: seven wide, a steep roof with its hem on the ground, a log ridge standing out at both ends on
    * poles, a closed back, a door flap half tied back, bedrolls. {@code along}: the ridge runs along u; {@code high}: the
    * door is at the high end. {@code torn}: a panel hangs in.
    */
   void ridge(int cu, int cv, boolean along, boolean high, int half, boolean torn, int seed) {
      this.on(cu, cv, () -> {
         int door = high ? 1 : -1;
         for (int l = -half; l <= half; l++) {
            boolean back = l == -door * half, front = l == door * half;
            for (int w = -3; w <= 3; w++) {
               int u = along ? cu + l : cu + w, v = along ? cv + w : cv + l, aw = Math.abs(w), roof = 4 - aw;
               this.set(u, 0, v, aw < 3 ? COARSE : GRAVEL);
               this.keep(u, v);
               for (int dy = 1; dy < roof; dy++) {
                  this.set(u, dy, v, back ? (dy == 1 && aw == 2 ? this.cloth(u, v + 1, CLOTH, WORN, seed) : CLOTH) : AIR);
               }
               if (aw == 0) {
                  this.set(u, 3, v, axis(BARE, along ? Direction.Axis.X : Direction.Axis.Z));
                  this.set(u, 4, v, this.cloth(u, v, CLOTH_SLAB, WORN_SLAB, seed));
               } else if (!(torn && aw == 1 && w > 0 && l >= 0 && l < half)) {
                  this.set(u, roof, v, (aw == 3 ? HEM : this.cloth(u, v, CLOTH_STAIRS, WORN_STAIRS, seed)).setValue(StairBlock.FACING, inward(along, w)));
               }
               if (torn && aw == 1 && w > 0 && l == 0) {
                  this.set(u, 2, v, CLOTH_SLAB); // the torn panel, hanging in
               }
               if (front && w == -2) {
                  this.set(u, 1, v, CLOTH); // the flap that is still tied down
               }
            }
         }
         // the ridge pole's ends on their posts, and guy stakes
         for (int e = -1; e <= 1; e += 2) {
            int u = along ? cu + e * (half + 1) : cu, v = along ? cv : cv + e * (half + 1);
            this.set(u, 3, v, axis(BARE, along ? Direction.Axis.X : Direction.Axis.Z));
            for (int dy = 1; dy <= 2; dy++) {
               this.set(u, dy, v, POLE);
            }
            this.set(u, 4, v, POLE);
         }
         for (int k = -1; k <= 1; k += 2) {
            // two bedrolls, a pack at the back
            int l = -door * (half - 1);
            for (int i = 0; i < 2; i++) {
               int u = along ? cu + l + door * i : cu + k, v = along ? cv + k : cv + l + door * i;
               this.set(u, 1, v, i == 0 ? b(Blocks.WHITE_CARPET) : k > 0 ? b(Blocks.BROWN_CARPET) : b(Blocks.GRAY_CARPET));
            }
         }
      });
   }

   /**
    * Canvas stretched from a wall down to poles: from (u, v) it runs {@code n} blocks along and {@code out} blocks away from
    * the wall in the direction {@code away}, falling half a block each time from {@code top}.
    */
   void sheet(int u0, int v0, Direction away, int n, int out, int top, int seed, boolean torn) {
      boolean alongU = away.getAxis() == Direction.Axis.Z;
      for (int i = 0; i < n; i++) {
         for (int k = 0; k < out; k++) {
            int u = u0 + (alongU ? i : 0) + away.getStepX() * k, v = v0 + (alongU ? 0 : i) + away.getStepZ() * k;
            int half = top * 2 - k, dy = (half + 1) / 2;
            this.floor(u, v, this.patch(u, v, 3, 504) > 0 ? COARSE : GRAVEL);
            this.keep(u, v);
            if (torn && i == n / 2 && k >= out / 2) {
               continue;
            }
            this.set(u, dy, v, (k == out - 1 ? HEM_SLAB : this.cloth(u, v, CLOTH_SLAB, WORN_SLAB, seed)).setValue(SlabBlock.TYPE, half % 2 == 0 ? SlabType.TOP : SlabType.BOTTOM));
            if (k == out - 1 && (i == 0 || i == n - 1)) {
               for (int y = this.lie(u, v) + 1; y < dy; y++) {
                  this.set(u, y, v, POLE);
               }
            }
         }
      }
   }

   void bed(int u, int v, Direction head, Block colour) {
      this.on(u, v, () -> {
         this.set(u, 1, v, b(colour));
         this.set(u + head.getStepX(), 1, v + head.getStepZ(), b(Blocks.WHITE_CARPET));
      });
   }

   void barrel(int u, int v, int n) {
      this.on(u, v, () -> {
         for (int dy = 1; dy <= n; dy++) {
            this.set(u, dy, v, BARREL.setValue(BarrelBlock.FACING, Direction.UP));
         }
      });
      this.keep(u, v);
   }

   /** Packed supplies: plank boxes with lids. */
   void box(int u, int v, int n) {
      this.on(u, v, () -> {
         for (int dy = 1; dy <= n; dy++) {
            this.set(u, dy, v, PLANK);
         }
         this.set(u, n + 1, v, this.s.trapdoor);
      });
      this.keep(u, v);
   }

   /** A post with a lantern on an arm. */
   void lamp(int u, int v, Direction arm) {
      this.on(u, v, () -> {
         this.set(u, 1, v, DARK);
         for (int dy = 2; dy <= 4; dy++) {
            this.set(u, dy, v, POLE);
         }
         this.set(u + arm.getStepX(), 4, v + arm.getStepZ(), POLE);
         this.set(u + arm.getStepX(), 3, v + arm.getStepZ(), HANGING);
      });
      this.keep(u, v);
   }

   /** Two posts and a bar: tools and harness hang here. */
   void rack(int u, int v, boolean alongU, int n) {
      this.on(u, v, () -> {
         for (int i = 0; i < n; i++) {
            int x = alongU ? u + i : u, z = alongU ? v : v + i;
            this.set(x, 2, z, axis(BARE, alongU ? Direction.Axis.X : Direction.Axis.Z));
            if (i == 0 || i == n - 1) {
               this.set(x, 1, z, POLE);
            }
            this.keep(x, z);
         }
      });
   }

   /** A pole for one of the garrison's banners, its foot in a log. */
   void bannerPole(int u, int v) {
      int low = this.lie(u, v);
      this.on(u, v, () -> {
         this.set(u, 1, v, DARK);
         this.set(u, 2, v, POLE);
         this.set(u, 3, v, POLE);
      });
      this.poleBanners.add(super.at(u, low + 4, v));
      this.keep(u, v);
   }

   /** A stake the garrison sets a skull on. */
   void stake(int u, int v) {
      int low = this.lie(u, v);
      this.on(u, v, () -> {
         this.set(u, 1, v, POLE);
         this.set(u, 2, v, POLE);
      });
      this.stakes.add(super.at(u, low + 3, v));
      this.keep(u, v);
   }

   /** A banner on the +v face of the wall at (u, dy, v - 1). */
   void wallBanner(int u, int dy, int v) {
      this.wallBanners.add(super.at(u, dy, v));
   }

   void ladder(int u, int from, int to, int v, Direction out) {
      for (int dy = from; dy <= to; dy++) {
         this.set(u, dy, v, b(Blocks.LADDER).setValue(LadderBlock.FACING, out));
      }
   }

   static BlockState chain(Direction.Axis axis) {
      return CHAIN.setValue(ChainBlock.AXIS, axis);
   }

   BlockState flap(Direction facing, boolean top, boolean open) {
      return this.s.trapdoor.setValue(TrapDoorBlock.FACING, facing).setValue(TrapDoorBlock.HALF, top ? Half.TOP : Half.BOTTOM).setValue(TrapDoorBlock.OPEN, open);
   }

   // ---------------------------------------------------------------- weather, and joining up

   /** The wind is from the west: ash lies in wedges against that side of tall masonry, and thinly on broken tops. */
   private void drifts() {
      Map<BlockPos, Integer> wedge = new java.util.HashMap<>();
      for (BlockPos f : this.feet) {
         if (this.feet.contains(f.west()) || !this.full(f.above())) {
            continue;
         }
         double high = 11 + 9 * Terrain.noise(f.getX() / 6.0, f.getZ() / 4.5, 521);
         for (int k = 1; k <= 5; k++) {
            int e = (int) (high - 3.4 * (k - 1));
            if (e > 0) {
               wedge.merge(f.west(k), e, Math::max);
            }
         }
      }
      wedge.forEach((p, eighths) -> {
         int y = Terrain.height(p.getX(), p.getZ());
         if (this.kept.contains(BlockPos.asLong(p.getX(), 0, p.getZ())) || Math.hypot(p.getX() - this.camp.x(), p.getZ() - this.camp.z()) < 9
               || this.blocks.containsKey(BlockPos.asLong(p.getX(), y + 1, p.getZ()))) {
            return;
         }
         int e = eighths, dy = y + 1;
         while (e >= 8 && !this.blocks.containsKey(BlockPos.asLong(p.getX(), dy, p.getZ()))) {
            this.blocks.put(BlockPos.asLong(p.getX(), dy++, p.getZ()), Fill.state(Mat.ASH));
            e -= 8;
         }
         if (e > 0 && !this.blocks.containsKey(BlockPos.asLong(p.getX(), dy, p.getZ()))) {
            this.blocks.put(BlockPos.asLong(p.getX(), dy, p.getZ()), Fill.state(Mat.of(Mat.ASH_LAYERS, e)));
         }
      });
      for (BlockPos p : this.ledges) {
         double n = Terrain.noise(p.getX() / 3.0, p.getZ() / 3.0, 522);
         if (n > -0.1 && !this.blocks.containsKey(p.asLong()) && this.full(p.below())) {
            this.blocks.put(p.asLong(), Fill.state(Mat.of(Mat.ASH_LAYERS, 1 + (int) (n * 4))));
         }
      }
   }

   private boolean full(BlockPos p) {
      BlockState state = this.blocks.get(p.asLong());
      return state != null && state.isCollisionShapeFullBlock(EmptyBlockGetter.INSTANCE, BlockPos.ZERO);
   }

   private BlockState near(BlockPos p, Direction d) {
      BlockState state = this.blocks.get(p.relative(d).asLong());
      return state == null ? AIR : state;
   }

   /** Fences, bars and walls take hold of what stands beside them and stairs turn their corners, as if set by hand. */
   private void join() {
      for (Map.Entry<Long, BlockState> e : Map.copyOf(this.blocks).entrySet()) {
         BlockState state = e.getValue();
         Block block = state.getBlock();
         BlockPos p = BlockPos.of(e.getKey());
         if (block instanceof FenceBlock || block instanceof IronBarsBlock) {
            for (Direction d : Direction.Plane.HORIZONTAL) {
               BlockState by = this.near(p, d);
               boolean same = block instanceof FenceBlock ? by.getBlock() instanceof FenceBlock : by.getBlock() instanceof IronBarsBlock;
               state = state.setValue(PipeBlock.PROPERTY_BY_DIRECTION.get(d), same || by.isFaceSturdy(EmptyBlockGetter.INSTANCE, BlockPos.ZERO, d.getOpposite()));
            }
         } else if (block instanceof WallBlock) {
            BlockState over = this.near(p, Direction.UP);
            boolean covered = over.isFaceSturdy(EmptyBlockGetter.INSTANCE, BlockPos.ZERO, Direction.DOWN);
            int count = 0;
            for (Direction d : Direction.Plane.HORIZONTAL) {
               BlockState by = this.near(p, d);
               boolean on = by.getBlock() instanceof WallBlock || by.getBlock() instanceof IronBarsBlock || by.isFaceSturdy(EmptyBlockGetter.INSTANCE, BlockPos.ZERO, d.getOpposite());
               count += on ? 1 : 0;
               state = state.setValue(switch (d) {
                  case NORTH -> WallBlock.NORTH_WALL;
                  case SOUTH -> WallBlock.SOUTH_WALL;
                  case WEST -> WallBlock.WEST_WALL;
                  default -> WallBlock.EAST_WALL;
               }, on ? covered ? WallSide.TALL : WallSide.LOW : WallSide.NONE);
            }
            state = state.setValue(WallBlock.UP, count != 2 || !over.isAir());
         } else if (block instanceof StairBlock) {
            state = state.setValue(StairBlock.SHAPE, this.corner(p, state));
         } else {
            continue;
         }
         this.blocks.put(e.getKey(), state);
      }
   }

   /** The game's own rule for a stair's corner. */
   private StairsShape corner(BlockPos p, BlockState state) {
      Direction f = state.getValue(StairBlock.FACING);
      BlockState front = this.near(p, f), back = this.near(p, f.getOpposite());
      if (matches(front, state)) {
         Direction g = front.getValue(StairBlock.FACING);
         if (g.getAxis() != f.getAxis() && this.turns(p, state, g.getOpposite())) {
            return g == f.getCounterClockWise() ? StairsShape.OUTER_LEFT : StairsShape.OUTER_RIGHT;
         }
      }
      if (matches(back, state)) {
         Direction g = back.getValue(StairBlock.FACING);
         if (g.getAxis() != f.getAxis() && this.turns(p, state, g)) {
            return g == f.getCounterClockWise() ? StairsShape.INNER_LEFT : StairsShape.INNER_RIGHT;
         }
      }
      return StairsShape.STRAIGHT;
   }

   private static boolean matches(BlockState other, BlockState state) {
      return other.getBlock() instanceof StairBlock && other.getValue(StairBlock.HALF) == state.getValue(StairBlock.HALF);
   }

   private boolean turns(BlockPos p, BlockState state, Direction d) {
      BlockState by = this.near(p, d);
      return !matches(by, state) || by.getValue(StairBlock.FACING) != state.getValue(StairBlock.FACING);
   }
}
