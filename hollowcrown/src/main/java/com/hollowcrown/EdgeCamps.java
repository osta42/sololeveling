package com.hollowcrown;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChainBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.PipeBlock;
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
 * The four edge camps between the roads (OUTER_LANDS_SPEC.md, section 4; docs/overhaul/outer/camp-edge.md): what they
 * share. The camps themselves are EdgeRoadside, EdgeLodge, EdgeRock and EdgeCheckpoint. Heights: `dy` 0 is the land's
 * top block, 1 stands on it. {@link #put} measures from the land under its own column; {@link #on} lifts a whole piece.
 */
final class EdgeCamps extends OuterCamp {
   static final BlockState AIR = CampBuild.AIR, STONE = CampBuild.STONE, BARREL = CampBuild.BARREL, LANTERN = CampBuild.LANTERN;
   /** A tent's or cover's cloth: roof (whole, stair, slab) in two states of wear, and the hanging cloth of its walls. */
   record Cloth(BlockState full, Block stairs, Block slab, BlockState wornFull, Block wornStairs, Block wornSlab, BlockState wall, BlockState wornWall) {
   }

   static final Cloth BONE = new Cloth(b(Blocks.SMOOTH_SANDSTONE), Blocks.SMOOTH_SANDSTONE_STAIRS, Blocks.SMOOTH_SANDSTONE_SLAB,
         b(Blocks.SANDSTONE), Blocks.SANDSTONE_STAIRS, Blocks.SANDSTONE_SLAB, b(Blocks.SMOOTH_SANDSTONE), b(Blocks.SMOOTH_SANDSTONE));
   static final Cloth ASHEN = new Cloth(b(Blocks.LIGHT_GRAY_WOOL), Blocks.ANDESITE_STAIRS, Blocks.ANDESITE_SLAB,
         b(Blocks.STONE), Blocks.STONE_STAIRS, Blocks.STONE_SLAB, b(Blocks.LIGHT_GRAY_WOOL), b(Blocks.LIGHT_GRAY_WOOL));
   static final Cloth SLATE = new Cloth(b(Blocks.GRAY_WOOL), Blocks.POLISHED_DEEPSLATE_STAIRS, Blocks.POLISHED_DEEPSLATE_SLAB,
         b(Blocks.GRAY_WOOL), Blocks.POLISHED_TUFF_STAIRS, Blocks.POLISHED_TUFF_SLAB, b(Blocks.GRAY_WOOL), b(Blocks.GRAY_WOOL));

   static final BlockState LOG = b(Blocks.DARK_OAK_LOG), BARE = b(Blocks.STRIPPED_DARK_OAK_LOG), PALE_LOG = b(Blocks.STRIPPED_SPRUCE_LOG), SPRUCE = b(Blocks.SPRUCE_LOG);
   static final BlockState POLE = b(Blocks.DARK_OAK_FENCE), THIN = b(Blocks.SPRUCE_FENCE), PLANKS = b(Blocks.DARK_OAK_PLANKS), OLD_PLANKS = b(Blocks.SPRUCE_PLANKS);
   static final BlockState CHAIN = b(Blocks.CHAIN), BARS = b(Blocks.IRON_BARS), GRAVEL = b(Blocks.GRAVEL), EARTH = b(Blocks.COARSE_DIRT);
   static final BlockState RUBBLE = b(Blocks.COBBLED_DEEPSLATE), CRACKED = b(Blocks.CRACKED_STONE_BRICKS), BRICKS = b(Blocks.STONE_BRICKS), TUFF = b(Blocks.TUFF);
   static final BlockState HANGING = LANTERN.setValue(LanternBlock.HANGING, true);

   EdgeCamps(Camps.Camp camp) {
      super(camp);
   }

   @Override
   void draw() {
      switch (this.camp.name()) {
         case "pass-frost-edge" -> EdgeRoadside.draw(this);
         case "frost-ember-edge" -> EdgeLodge.draw(this);
         case "ember-verdant-edge" -> EdgeRock.draw(this);
         case "verdant-pass-edge" -> EdgeCheckpoint.draw(this);
         default -> throw new IllegalStateException(this.camp.name());
      }
      this.drifts();
      this.thin();
      this.knit();
   }

   static BlockState b(Block block) {
      return block.defaultBlockState();
   }

   // ---------------------------------------------------------------- small words

   /** Sets a block `dy` above the land under its own column. */
   void put(int u, int dy, int v, BlockState state) {
      this.set(u, this.lie(u, v) + dy, v, state);
   }

   /** A stair whose high side looks along (du, dv). */
   static BlockState stair(Block stairs, int du, int dv) {
      return stairs.defaultBlockState().setValue(StairBlock.FACING, facingTowards(du, dv));
   }

   static BlockState over(BlockState stair) {
      return stair.setValue(StairBlock.HALF, Half.TOP);
   }

   static BlockState topSlab(Block slab) {
      return slab.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.TOP);
   }

   /** A board standing upright on the side of its block that (du, dv) points to. */
   static BlockState board(Block trapdoor, int du, int dv) {
      return trapdoor.defaultBlockState().setValue(TrapDoorBlock.OPEN, true).setValue(TrapDoorBlock.FACING, facingTowards(du, dv).getOpposite());
   }

   static BlockState along(BlockState log, boolean u) {
      return axis(log, u ? Direction.Axis.X : Direction.Axis.Z);
   }

   static BlockState chain(boolean u) {
      return CHAIN.setValue(ChainBlock.AXIS, u ? Direction.Axis.X : Direction.Axis.Z);
   }

   /** A ladder on the wall that lies behind it along (du, dv). */
   static BlockState ladder(int du, int dv) {
      return Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, facingTowards(du, dv).getOpposite());
   }

   /** Loose ash, 1 to 7 eighths. */
   static BlockState ash(int eighths) {
      return Fill.state(Mat.of(Mat.ASH_LAYERS, Math.clamp(eighths, 1, 7)));
   }

   /** A sheet of cloth or hide hanging along u (or v): a wall block without its post is a thin panel. */
   static BlockState sheet(Block wall, boolean u) {
      BlockState s = wall.defaultBlockState().setValue(WallBlock.UP, false);
      return u ? s.setValue(WallBlock.EAST_WALL, WallSide.TALL).setValue(WallBlock.WEST_WALL, WallSide.TALL)
            : s.setValue(WallBlock.NORTH_WALL, WallSide.TALL).setValue(WallBlock.SOUTH_WALL, WallSide.TALL);
   }

   /** Fills a column from the land up to just under `dy` (counted from the camp's own height), so what stands there has a footing. */
   void footing(int u, int v, int dy, BlockState state) {
      for (int y = this.lie(u, v) - 1; y < dy; y++) {
         this.set(u, y, v, state);
      }
   }

   // ---------------------------------------------------------------- the ground

   /** Ground worn by feet: ragged patches, thinning out from (cu, cv) over `size` blocks. Never a disc. */
   void worn(int cu, int cv, double sizeU, double sizeV) {
      for (int u = (int) (cu - sizeU * 1.3); u <= cu + sizeU * 1.3; u++) {
         for (int v = (int) (cv - sizeV * 1.3); v <= cv + sizeV * 1.3; v++) {
            if (Math.abs(u) > 17 || Math.abs(v) > 17) {
               continue;
            }
            double d = Math.hypot((u - cu) / sizeU, (v - cv) / sizeV), n = this.patch(u, v, 4.0, 401) * 0.45 + this.patch(u, v, 1.9, 402) * 0.18;
            if (d + n < 0.86) {
               double m = this.patch(u, v, 2.6, 403);
               this.floor(u, v, m > 0.62 ? EARTH : m > 0.22 ? TUFF : GRAVEL);
            }
         }
      }
   }

   /** One stone of an old paved road, `off` 0 at its middle to 1 at its edge; the edges are broken away and drifted over. */
   void paving(int u, int v, double off) {
      double n = this.patch(u, v, 3.2, 411), m = this.patch(u, v, 1.7, 412);
      // it goes under the ash at both ends of the camp
      if (off * 0.8 + n * 0.55 + Math.max(0, Math.max(Math.abs(u), Math.abs(v)) - 13) * 0.13 > 0.86) {
         return;
      }
      int h = this.hash(u, 5, v) % 10;
      BlockState stone = n > 0.3 ? (h < 6 ? GRAVEL : RUBBLE) : m > 0.5 ? GRAVEL : h < 4 ? CRACKED : h < 7 ? RUBBLE : h < 9 ? b(Blocks.TUFF_BRICKS) : BRICKS;
      this.floor(u, v, stone);
   }

   /** The land's loose ash thins out towards swept ground, so a path has no cut edge of ash along it. */
   private void thin() {
      Map<Long, BlockState> thinned = new HashMap<>();
      for (int u = -17; u <= 17; u++) {
         for (int v = -17; v <= 17; v++) {
            int y = this.lie(u, v) + 1;
            if (this.get(u, y, v) != null) {
               continue;
            }
            double near = 5;
            for (int a = -4; a <= 4; a++) {
               for (int c = -4; c <= 4; c++) {
                  BlockState s = Math.abs(u + a) > 17 || Math.abs(v + c) > 17 ? null : this.get(u + a, this.lie(u + a, v + c) + 1, v + c);
                  if (s != null && s.isAir()) {
                     near = Math.min(near, Math.hypot(a, c));
                  }
               }
            }
            BlockPos p = this.at(u, y, v);
            int most = (int) Math.round(near * 1.6 - 0.8 + this.patch(u, v, 2.5, 404) * 0.8), lies = WasteGround.layers(p.getX(), p.getZ());
            if (near < 5 && most < lies) {
               thinned.put(p.asLong(), ash(most));
            }
         }
      }
      this.blocks.putAll(thinned);
   }

   /** Loose ash heaped on the windward west side of whatever stands on the ground, away from the open middle. */
   private void drifts() {
      Map<Long, BlockState> heaps = new HashMap<>();
      for (int u = -17; u <= 17; u++) {
         for (int v = -17; v <= 17; v++) {
            int y = this.lie(u, v) + 1;
            BlockPos p = this.at(u, y, v);
            if (dist(u, v - 3) < 10 || !this.free(u, y, v) || !this.free(u, y + 1, v) || this.keep.contains(key(u, v))) {
               continue;
            }
            BlockState floor = this.get(u, y - 1, v);
            if (floor != null && (floor.isAir() || !floor.isCollisionShapeFullBlock(EmptyBlockGetter.INSTANCE, BlockPos.ZERO))) {
               continue;
            }
            int deep = 0;
            for (int k = 1; k <= 3 && deep == 0; k++) {
               BlockState lee = this.blocks.get(p.east(k).asLong());
               if (lee != null && !lee.isAir() && lee.isCollisionShapeFullBlock(EmptyBlockGetter.INSTANCE, BlockPos.ZERO)) {
                  deep = 7 - 2 * k + this.hash(u, 6, v) % 3;
               }
            }
            if (deep > 1) {
               heaps.put(p.asLong(), ash(deep));
            }
         }
      }
      this.blocks.putAll(heaps);
   }

   /** Columns that must stay swept: floors, doorways. */
   private final java.util.Set<Long> keep = new java.util.HashSet<>();

   private static long key(int u, int v) {
      return (long) u << 32 | v & 0xFFFFFFFFL;
   }

   void sweep(int u0, int u1, int v0, int v1) {
      for (int u = u0; u <= u1; u++) {
         for (int v = v0; v <= v1; v++) {
            this.keep.add(key(u, v));
         }
      }
   }

   // ---------------------------------------------------------------- tents

   /**
    * A ridge tent of sewn canvas. (du, dv) is the way it opens; `half` its width to either side of the ridge, `len` its depth.
    * `wall`: canvas walls one high under the eaves, room to stand; without, the slope comes down to the ground. `torn` 0 to 3.
    */
   void canvas(int cu, int cv, int du, int dv, int half, int len, boolean wall, Cloth c, int torn, int seed) {
      int lift = wall ? 1 : 0, base = this.lie(cu, cv);
      int ridge = half + lift;
      for (int l = 0; l < len; l++) {
         int fromFront = len - 1 - l;
         boolean back = l == 0, front = fromFront == 0;
         for (int w = -half; w <= half; w++) {
            int u = cu + du * (l - len / 2) - dv * w, v = cv + dv * (l - len / 2) + du * w, aw = Math.abs(w);
            // the side the slope rises to
            int iu = w == 0 ? 0 : dv * Integer.signum(w), iv = w == 0 ? 0 : -du * Integer.signum(w);
            boolean old = this.patch(u, v, 2.3, 420 + seed) > 0.25;
            int roof = base + ridge - aw + 1;
            this.floor(u, v, this.hash(u, 0, v) % 3 == 0 ? GRAVEL : EARTH);
            this.sweep(u, u, v, v);
            for (int y = base + 1; y < roof; y++) {
               this.set(u, y, v, AIR);
            }
            // nothing shows daylight under the hem where the land falls away
            if (aw == half || back) {
               for (int y = this.lie(u, v) + 1; y <= base; y++) {
                  this.set(u, y, v, c.wall);
               }
            }
            boolean hole = torn > 0 && w < 0 && w > -half && l > 0 && fromFront > 1 && Math.abs(l - len / 2) + (half + w) % 2 < torn;
            if (aw == half && wall) {
               this.set(u, base + 1, v, old ? c.wornWall : c.wall);
            }
            if (w == 0) {
               boolean sag = len > 4 && l > 1 && fromFront > 1;
               this.set(u, roof - 1, v, front || back ? along(BARE, du != 0) : old ? c.wornFull : c.full);
               this.set(u, roof, v, sag ? AIR : (old ? c.wornSlab : c.slab).defaultBlockState());
            } else if (!hole) {
               this.set(u, roof, v, stair(front ? Blocks.DARK_OAK_STAIRS : old ? c.wornStairs : c.stairs, iu, iv));
            }
            if (back) {
               for (int y = base + 1; y < (aw == 0 ? roof - 1 : roof); y++) {
                  this.set(u, y, v, (y & 1) == 0 && old ? c.wornWall : c.wall);
               }
            }
            // the front: cloth to either side of a doorway, tied back
            if (front && aw > 1) {
               for (int y = base + 1; y < roof; y++) {
                  this.set(u, y, v, c.wall);
               }
            }
         }
      }
      // the ridge pole runs out over the door and rests on crossed poles
      int pu = cu + du * (len - len / 2), pv = cv + dv * (len - len / 2);
      this.set(pu, base + ridge, pv, along(BARE, du != 0));
      this.put(pu, 1, pv, null);
      for (int side = -1; side <= 1; side += 2) {
         int fu = pu - dv * side * (half - 1), fv = pv + du * side * (half - 1);
         for (int y = this.lie(fu, fv) + 1; y <= base + 1; y++) {
            this.set(fu, y, fv, THIN);
         }
      }
      // inside: a bedroll each side, something by the head
      int bu = cu - du * (len / 2 - 1), bv = cv - dv * (len / 2 - 1);
      for (int side = -1; side <= 1; side += 2) {
         if (half < 3 && side == 1) {
            continue;
         }
         int su = -dv * side * (half - 1), sv = du * side * (half - 1);
         BlockState roll = b(side < 0 ? Blocks.BROWN_CARPET : Blocks.GRAY_CARPET);
         this.put(bu + su, 1, bv + sv, b(Blocks.LIGHT_GRAY_CARPET));
         this.put(bu + su + du, 1, bv + sv + dv, roll);
      }
      this.put(bu, 1, bv, BARREL);
   }

   /** A lean-to: a cloth roof from two tall poles down to its low back edge at (cu, cv), rising along (du, dv), `len` wide. */
   void leanTo(int cu, int cv, int du, int dv, int len, Cloth c, int seed) {
      int base = this.lie(cu, cv);
      for (int k = 0; k < len; k++) {
         int o = k - len / 2;
         for (int l = 0; l <= 3; l++) {
            int u = cu + du * l + (du == 0 ? o : 0), v = cv + dv * l + (dv == 0 ? o : 0);
            this.floor(u, v, this.hash(u, 0, v) % 3 == 0 ? GRAVEL : EARTH);
            this.sweep(u, u, v, v);
            boolean old = this.patch(u, v, 2.0, 430 + seed) > 0.2;
            // half a block up for every block out
            this.set(u, base + 2 + (l + 1) / 2, v, l % 2 == 1 ? (old ? c.wornSlab : c.slab).defaultBlockState() : topSlab(old ? c.wornSlab : c.slab));
            if (l == 0) {
               this.set(u, base + 1, v, c.wall);
               this.set(u, base + 2, v, c.wornFull);
               for (int y = this.lie(u, v) + 1; y <= base; y++) {
                  this.set(u, y, v, c.wall);
               }
            }
            if (l == 3 && (k == 0 || k == len - 1)) {
               for (int y = this.lie(u, v) + 1; y <= base + 3; y++) {
                  this.set(u, y, v, POLE);
               }
            }
         }
      }
   }

   // ---------------------------------------------------------------- wagons

   /** A wheel three across, its axle at (u, base + 2, v), standing in the plane that runs along u (or v). */
   void wheel(int u, int base, int v, boolean u0) {
      for (int k = -1; k <= 1; k++) {
         int x = u + (u0 ? k : 0), z = v + (u0 ? 0 : k), iu = u0 ? -k : 0, iv = u0 ? 0 : -k;
         if (k == 0) {
            this.set(x, base + 1, z, b(Blocks.DARK_OAK_SLAB));
            this.set(x, base + 2, z, along(BARE, !u0));
            this.set(x, base + 3, z, topSlab(Blocks.DARK_OAK_SLAB));
         } else {
            this.set(x, base + 1, z, over(stair(Blocks.DARK_OAK_STAIRS, iu, iv)));
            this.set(x, base + 2, z, board(Blocks.DARK_OAK_TRAPDOOR, -iu, -iv));
            this.set(x, base + 3, z, stair(Blocks.DARK_OAK_STAIRS, iu, iv));
         }
      }
   }

   /** A wheel lying flat. */
   void fallenWheel(int cu, int cv) {
      for (int du = -1; du <= 1; du++) {
         for (int dv = -1; dv <= 1; dv++) {
            this.put(cu + du, 1, cv + dv, du == 0 && dv == 0 ? b(Blocks.SPRUCE_SLAB) : du != 0 && dv != 0 ? b(Blocks.DARK_OAK_TRAPDOOR) : b(Blocks.DARK_OAK_SLAB));
         }
      }
   }

   /**
    * A four-wheeled wagon, seven long and three wide between its wheels, its shafts along (du, dv). `cover`: how many of its hoops
    * still carry cloth, counted from the back; the others stand bare. -1: an open bed with its load.
    */
   void wagon(int cu, int cv, int du, int dv, int cover, Cloth c) {
      int base = this.lie(cu, cv);
      boolean u0 = du != 0;
      for (int l = -3; l <= 3; l++) {
         for (int w = -1; w <= 1; w++) {
            int u = cu + du * l - dv * w, v = cv + dv * l + du * w;
            this.sweep(u, u, v, v);
            this.set(u, base + 2, v, topSlab(w == 0 ? Blocks.SPRUCE_SLAB : Blocks.DARK_OAK_SLAB));
            if (w != 0) {
               this.set(u, base + 3, v, board(Blocks.SPRUCE_TRAPDOOR, -dv * w, du * w));
            } else if (l == 3) {
               this.set(u, base + 3, v, stair(Blocks.SPRUCE_STAIRS, -du, -dv)); // the driver's bench
            }
            int hoop = l + 3;
            if (cover < 0 || l == 3) {
               continue;
            }
            if (hoop < cover) {
               boolean old = this.patch(u, v, 2.0, 440) > 0.2;
               int iu = dv * w, iv = -du * w;
               if (w == 0) {
                  this.set(u, base + 6, v, (old ? c.wornSlab : c.slab).defaultBlockState());
                  if (hoop == 0) {
                     this.set(u, base + 5, v, c.wall);
                     this.set(u, base + 4, v, c.wornWall);
                  }
               } else {
                  this.set(u, base + 3, v, old ? c.wornWall : c.wall);
                  this.set(u, base + 4, v, c.wall);
                  this.set(u, base + 5, v, stair(old ? c.wornStairs : c.stairs, iu, iv));
               }
            } else if (hoop % 2 == 0) {
               this.set(u, base + 5, v, w == 0 ? along(BARE, !u0) : THIN);
               if (w != 0) {
                  this.set(u, base + 3, v, THIN);
                  this.set(u, base + 4, v, THIN);
               }
            }
         }
      }
      for (int l = -2; l <= 2; l += 4) {
         this.set(cu + du * l, base + 2, cv + dv * l, along(BARE, !u0));
         for (int w = -2; w <= 2; w += 4) {
            this.wheel(cu + du * l - dv * w, base, cv + dv * l + du * w, u0);
         }
      }
   }

   /** A two-wheeled cart tipped forward on its shafts: the bed slopes from the ground up to its open tail. */
   void cart(int cu, int cv, int du, int dv) {
      int base = this.lie(cu, cv);
      boolean u0 = du != 0;
      for (int l = -2; l <= 2; l++) {
         for (int w = -1; w <= 1; w++) {
            int u = cu + du * l - dv * w, v = cv + dv * l + du * w;
            this.sweep(u, u, v, v);
            // from two and a half blocks up at the tail to half a block at the front
            int half = 4 - l; // in half blocks
            int y = (half - 1) / 2;
            this.set(u, base + 1 + y, v, half % 2 == 0 ? topSlab(Blocks.SPRUCE_SLAB) : b(Blocks.SPRUCE_SLAB));
            if (w != 0) {
               this.set(u, base + 2 + y, v, board(Blocks.DARK_OAK_TRAPDOOR, -dv * w, du * w));
            }
         }
      }
      for (int w = -2; w <= 2; w += 4) {
         this.wheel(cu - dv * w, base, cv + du * w, u0);
      }
      this.set(cu, base + 1, cv, along(BARE, !u0));
      for (int w = -1; w <= 1; w += 2) {
         for (int l = 3; l <= 5; l++) {
            int u = cu + du * l - dv * w, v = cv + dv * l + du * w;
            if (Math.abs(u) <= 17 && Math.abs(v) <= 17) {
               this.put(u, 1, v, b(Blocks.SPRUCE_SLAB));
            }
         }
      }
   }

   // ---------------------------------------------------------------- goods

   /** Barrels and boxes in a stack: {u, v, height}. */
   void stores(int[]... at) {
      for (int[] a : at) {
         int y = this.lie(a[0], a[1]);
         for (int k = 1; k <= a[2]; k++) {
            int h = this.hash(a[0], k, a[1]) % 5;
            this.set(a[0], y + k, a[1], h < 2 ? BARREL.setValue(net.minecraft.world.level.block.BarrelBlock.FACING, Direction.UP) : h == 2 ? b(Blocks.STRIPPED_SPRUCE_WOOD)
                  : h == 3 ? b(Blocks.COMPOSTER) : OLD_PLANKS);
         }
         if (this.hash(a[0], 9, a[1]) % 3 != 0) {
            this.set(a[0], y + a[2] + 1, a[1], b(Blocks.SPRUCE_TRAPDOOR));
         }
      }
   }

   /** A post with an arm and a lantern; the arm reaches along (du, dv). */
   void lamp(int u, int v, int du, int dv, int high) {
      int y = this.lie(u, v);
      this.set(u, y + 1, v, b(Blocks.COBBLED_DEEPSLATE_WALL));
      for (int k = 2; k <= high; k++) {
         this.set(u, y + k, v, POLE);
      }
      this.set(u + du, y + high, v + dv, POLE);
      this.set(u + du, y + high - 1, v + dv, HANGING);
   }

   /** A pole for the garrison's banner. */
   void bannerPole(int u, int v, int high) {
      int y = this.lie(u, v);
      this.set(u, y + 1, v, LOG);
      for (int k = 2; k <= high; k++) {
         this.set(u, y + k, v, POLE);
      }
      this.poleBanners.add(this.at(u, y + high + 1, v));
   }

   /** A sharpened stake that carries a trophy while the garrison holds the camp. */
   void trophy(int u, int v, int high) {
      int y = this.lie(u, v);
      for (int k = 1; k <= high; k++) {
         this.set(u, y + k, v, THIN);
      }
      this.stakes.add(this.at(u, y + high + 1, v));
   }

   /** Crossed stakes on a beam, `len` long, along u (or v). */
   void cheval(int cu, int cv, boolean u0, int len) {
      for (int k = 0; k < len; k++) {
         int u = cu + (u0 ? k : 0), v = cv + (u0 ? 0 : k);
         this.put(u, 1, v, k % 2 == 0 ? THIN : along(PALE_LOG, u0));
         if (k % 2 == 0) {
            this.put(u, 2, v, along(PALE_LOG, u0));
            this.put(u, 3, v, THIN);
         } else {
            this.put(u, 2, v, along(PALE_LOG, u0));
            this.put(u, 1, v, AIR);
         }
      }
   }

   /** A rough boulder of the land's own rock, about r across each way. */
   void boulder(int cu, int cv, double r, int seed) {
      int n = (int) Math.ceil(r + 1);
      for (int u = cu - n; u <= cu + n; u++) {
         for (int v = cv - n; v <= cv + n; v++) {
            if (Math.abs(u) > 17 || Math.abs(v) > 17) {
               continue;
            }
            double d = Math.hypot(u - cu, (v - cv) * 1.15) + this.patch(u, v, 1.8, seed) * 0.5;
            int high = (int) Math.round((r - d) * 1.3 + 0.4);
            for (int k = 0; k <= high; k++) {
               this.put(u, k, v, (u + v + k & 3) == 0 ? RUBBLE : k == high ? TUFF : b(Blocks.DEEPSLATE));
            }
         }
      }
   }

   // ---------------------------------------------------------------- joining: nothing updates while a chunk is made

   /** Joins fences and bars to what stands beside them and turns stairs round corners, as the game does when a player builds. */
   private void knit() {
      Map<Long, BlockState> joined = new HashMap<>();
      this.blocks.forEach((key, state) -> {
         BlockPos p = BlockPos.of(key);
         BlockState now = state;
         if (state.getBlock() instanceof FenceBlock fence) {
            for (Direction d : Direction.Plane.HORIZONTAL) {
               BlockState n = this.near(p.relative(d));
               now = now.setValue(PipeBlock.PROPERTY_BY_DIRECTION.get(d), fence.connectsTo(n, sturdy(n, d.getOpposite()), d.getOpposite()));
            }
         } else if (state.getBlock() instanceof IronBarsBlock bars) {
            for (Direction d : Direction.Plane.HORIZONTAL) {
               BlockState n = this.near(p.relative(d));
               now = now.setValue(PipeBlock.PROPERTY_BY_DIRECTION.get(d), bars.attachsTo(n, sturdy(n, d.getOpposite())));
            }
         } else if (state.getBlock() instanceof StairBlock) {
            now = state.setValue(StairBlock.SHAPE, this.shape(state, p));
         }
         if (now != state) {
            joined.put(key, now);
         }
      });
      this.blocks.putAll(joined);
   }

   private static boolean sturdy(BlockState state, Direction side) {
      return state.isFaceSturdy(EmptyBlockGetter.INSTANCE, BlockPos.ZERO, side);
   }

   private BlockState near(BlockPos p) {
      BlockState s = this.blocks.get(p.asLong());
      return s != null ? s : p.getY() <= Terrain.height(p.getX(), p.getZ()) ? STONE : AIR;
   }

   private StairsShape shape(BlockState s, BlockPos p) {
      Direction f = s.getValue(StairBlock.FACING);
      BlockState front = this.near(p.relative(f)), back = this.near(p.relative(f.getOpposite()));
      if (sameHalf(front, s)) {
         Direction g = front.getValue(StairBlock.FACING);
         if (g.getAxis() != f.getAxis() && this.turns(s, p, g.getOpposite())) {
            return g == f.getCounterClockWise() ? StairsShape.OUTER_LEFT : StairsShape.OUTER_RIGHT;
         }
      }
      if (sameHalf(back, s)) {
         Direction g = back.getValue(StairBlock.FACING);
         if (g.getAxis() != f.getAxis() && this.turns(s, p, g)) {
            return g == f.getCounterClockWise() ? StairsShape.INNER_LEFT : StairsShape.INNER_RIGHT;
         }
      }
      return StairsShape.STRAIGHT;
   }

   private boolean turns(BlockState s, BlockPos p, Direction side) {
      BlockState n = this.near(p.relative(side));
      return !sameHalf(n, s) || n.getValue(StairBlock.FACING) != s.getValue(StairBlock.FACING);
   }

   private static boolean sameHalf(BlockState n, BlockState s) {
      return n.getBlock() instanceof StairBlock && n.getValue(StairBlock.HALF) == s.getValue(StairBlock.HALF);
   }
}
