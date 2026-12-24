package com.hollowcrown;

import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChainBlock;
import net.minecraft.world.level.block.CrossCollisionBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.RailBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.RailShape;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.block.state.properties.WallSide;

/**
 * The abandoned mine at the northern foot (OUTER_LANDS_SPEC.md section 4, camp B). A dark tor stands at the back of the
 * camp. A timbered porch leads into its drift, which bends right past a face of ore and ends in a rock fall. The
 * rails run out behind the waygate to a loading chute, under a trestle that carries an upper line from the tor to a
 * tipping stage over the spoil. An open store and the miners' hut stand on either side; the front right is left free.
 */
final class FootMine extends OuterCamp {
   /** The drift: its middle line, the porch's face, and the line of the inner passage behind the bend. */
   private static final int DRIFT = -10, FACE = -11, INNER = -16, END = 2;
   /** The trestle: its deck above the ground, its middle line, and the end of the stage. */
   private static final int DECK = 6, LINE = -13, TIP = 14;
   /**
    * The tor, as tilted blocks of rock: middle u, v, turn in degrees, half width, half depth, height, and how much
    * the top climbs per block along the width and the depth.
    */
   private static final double[][] ROCK = {
         {-13, -16.5, 8, 7.5, 5, 11.5, -0.3, -0.25}, {-15, -17.5, 38, 4, 3.4, 17.5, -0.45, 0.1}, {0, -17, -10, 7.5, 4.5, 7.5, -0.2, -0.2},
         {-19, -11, 28, 3, 4, 5.5, -0.2, -0.3}, {-3.5, -14.5, -18, 3.8, 3.6, 12, -0.4, -0.2}, {8, -18, 14, 4, 3.5, 4.2, -0.3, 0}, {-5.2, -11.2, 24, 1.8, 1.6, 5, 0.2, -0.4}};

   private static final BlockState GRAVEL = b(Blocks.GRAVEL), COARSE = b(Blocks.COARSE_DIRT), COBBLE = b(Blocks.COBBLESTONE), COBBLED = b(Blocks.COBBLED_DEEPSLATE);
   private static final BlockState TUFF = b(Blocks.TUFF), BASALT = b(Blocks.SMOOTH_BASALT), BLACK = b(Blocks.BLACKSTONE), DEEPSLATE = b(Blocks.DEEPSLATE);
   private static final BlockState POST = b(Blocks.STRIPPED_DARK_OAK_LOG), BARK = b(Blocks.DARK_OAK_LOG), SPRUCE = b(Blocks.SPRUCE_LOG), PEELED = b(Blocks.STRIPPED_SPRUCE_LOG);
   private static final BlockState PLANKS = b(Blocks.SPRUCE_PLANKS), DARK_PLANKS = b(Blocks.DARK_OAK_PLANKS), SLAB = b(Blocks.SPRUCE_SLAB), DARK_SLAB = b(Blocks.DARK_OAK_SLAB);
   private static final BlockState FENCE = b(Blocks.DARK_OAK_FENCE), STAIRS = b(Blocks.SPRUCE_STAIRS), DARK_STAIRS = b(Blocks.DARK_OAK_STAIRS), SLATE = b(Blocks.DEEPSLATE_TILE_STAIRS);
   private static final BlockState IRON_TRAP = b(Blocks.IRON_TRAPDOOR), RAIL = b(Blocks.RAIL), CHAIN = b(Blocks.CHAIN), HUNG = b(Blocks.LANTERN).setValue(LanternBlock.HANGING, true);
   private static final BlockState IRON = b(Blocks.RAW_IRON_BLOCK), COAL = b(Blocks.COAL_BLOCK), IRON_ORE = b(Blocks.IRON_ORE), COAL_ORE = b(Blocks.COAL_ORE);

   FootMine(Camps.Camp camp) {
      super(camp);
   }

   private static BlockState b(Block block) {
      return block.defaultBlockState();
   }

   @Override
   void draw() {
      this.trodden();
      this.tor();
      this.spoil();
      this.drift();
      this.porch();
      this.line();
      this.trestle();
      this.store();
      this.hut();
      this.yard();
      this.entrance();
      this.waygate();
      this.hearth(6);
      post(this, 0, -5);
      // the porch, under the trestle, the chute, the hut's corner, the store
      post(this, -10, -5);
      post(this, 5, -10);
      post(this, 10, -4);
      post(this, 10, 4);
      post(this, -11, 1);
      // out in the open, and by the way in
      post(this, -8, 7);
      post(this, 8, 8);
      post(this, 0, 11);
      post(this, -4, 11);
      post(this, 4, 11);
      post(this, -6, 1);
      post(this, 6, 1);
      settle(this);
      join(this);
   }

   // -- the ground: worn where the miners went, dead needles where nobody did

   private void trodden() {
      for (int u = -23; u <= 23; u++) {
         for (int v = -23; v <= 23; v++) {
            double d = dist(u, v), worn = this.patch(u, v, 4.5, 301) * 1.1;
            if (d > 22.5) {
               continue;
            }
            double way = Math.min(Math.min(seg(u, v, 0, 23, 0, 3), seg(u, v, 0, 4, -10, -7)), Math.min(seg(u, v, 0, 5, -13, -1), seg(u, v, 0, 5, 11, 3)));
            way = Math.min(way, seg(u, v, 3, 3, 23, -5));
            if (way < 1.3 + worn) {
               this.floor(u, v, this.hash(u, 3, v) % 4 == 0 ? COARSE : GRAVEL);
            } else if (dist(u, v - 4) < 8.5 + 2.5 * worn) {
               this.floor(u, v, worn > 0.25 ? this.s.trodB : worn < -0.5 ? GRAVEL : COARSE);
            } else if (worn > 0.42) {
               this.floor(u, v, this.s.patch);
            }
         }
      }
   }

   /** How far (u, v) lies from the stretch between two points. */
   static double seg(double u, double v, double u0, double v0, double u1, double v1) {
      double a = u1 - u0, b = v1 - v0, t = Math.clamp(((u - u0) * a + (v - v0) * b) / Math.max(1e-6, a * a + b * b), 0, 1);
      return Math.hypot(u - u0 - a * t, v - v0 - b * t);
   }

   // -- the tor

   /** The rock's height over the land, without the scree. */
   private double rock(int u, int v) {
      double best = 0, rough = this.patch(u, v, 2.6, 611), broad = this.patch(u, v, 6, 612);
      for (double[] k : ROCK) {
         double a = Math.toRadians(k[2]), du = u - k[0], dv = v - k[1];
         double p = du * Math.cos(a) + dv * Math.sin(a), q = dv * Math.cos(a) - du * Math.sin(a);
         double edge = Math.max(Math.abs(p) / k[3], Math.abs(q) / k[4]) + 0.13 * rough;
         if (edge < 1) {
            double h = k[5] + k[6] * p + k[7] * q + 0.9 * broad + 0.6 * rough;
            best = Math.max(best, edge > 0.8 ? h * 0.72 : h);
         }
      }
      // enough rock over the passage
      if (seg(u, v, DRIFT, FACE - 1, DRIFT, INNER) < 3.1 || seg(u, v, DRIFT, INNER, END + 2, INNER) < 3.1) {
         best = Math.max(best, 6 + rough);
      }
      // the upper line's ledge, and its boarded mouth behind
      if (u >= 1 && u <= 5 && Math.abs(v - LINE) <= 1) {
         best = DECK;
      }
      return dist(u, v) > 23 ? 0 : best;
   }

   private void tor() {
      for (int u = -23; u <= 23; u++) {
         for (int v = -23; v <= -6; v++) {
            if (dist(u, v) > 23) {
               continue;
            }
            double h = this.rock(u, v);
            boolean solid = h >= 1;
            if (!solid) {
               // scree against the foot of the rock
               for (int du = -3; du <= 3; du++) {
                  for (int dv = -3; dv <= 3; dv++) {
                     double r = this.rock(u + du, v + dv);
                     if (r >= 1) {
                        h = Math.max(h, Math.min(r * 0.6, 3.1) - 1.05 * dist(du, dv) + 0.5 * this.patch(u, v, 2.2, 613));
                     }
                  }
               }
               if (h <= 0.15 || Math.abs(u - DRIFT) <= 2 && v > FACE - 1 || dist(u, v) < 10.5 || Math.abs(u - 5) <= 2 && v >= -12) {
                  continue;
               }
            }
            int lie = this.lie(u, v), top = (int) Math.floor(h);
            for (int dy = 0; dy <= top; dy++) {
               this.set(u, lie + dy, v, solid ? this.strata(u, dy, v) : dy < top ? COBBLED : this.patch(u, v, 3, 614) > 0 ? GRAVEL : TUFF);
            }
            // dead needles and cinders lie where the rock is flat enough to hold them
            boolean flat = solid && Math.abs(this.rock(u + 1, v) - h) < 1.6 && Math.abs(this.rock(u - 1, v) - h) < 1.6 && Math.abs(this.rock(u, v + 1) - h) < 1.6;
            double soil = this.patch(u, v, 3.5, 615);
            if (flat && soil > 0.05) {
               this.set(u, lie + top, v, soil > 0.35 ? this.s.patch : COARSE);
            }
            int eighths = (int) Math.round((h - top) * 8);
            if (eighths > 1 && (flat || !solid)) {
               this.set(u, lie + top + 1, v, Fill.state(Mat.of(Mat.CINDER_LAYERS, eighths)));
            }
         }
      }
      this.snag(-19, -13, 6, 1);
      this.snag(1, -18, 8, 2);
      this.snag(-11, -19, 4, 3);
   }

   /** Beds of rock that dip to the right, each a few blocks thick. */
   private BlockState strata(int u, int dy, int v) {
      int bed = Math.floorMod((int) Math.floor((dy + 0.35 * u + 0.1 * v + 0.9 * this.patch(u, v, 5, 616)) / 1.6), 7);
      return switch (bed) {
         case 0 -> TUFF;
         case 1, 2 -> DEEPSLATE;
         case 3 -> BASALT;
         case 4, 5 -> COBBLED;
         default -> BLACK;
      };
   }

   /** The land's top at (u, v) with what this camp has put on it, against the camp's own height. */
   static int top(OuterCamp c, int u, int v) {
      int dy = c.lie(u, v) + 18;
      while (dy > c.lie(u, v) && (c.free(u, dy, v) || !c.get(u, dy, v).isCollisionShapeFullBlock(EmptyBlockGetter.INSTANCE, BlockPos.ZERO))) {
         dy--;
      }
      return dy;
   }

   private void snag(int u, int v, int tall, int seed) {
      snag(this, u, v, tall, seed);
   }

   /** A dead tree of the dark forest: a bare bent trunk with a few stubs of branches. */
   static void snag(OuterCamp c, int u, int v, int tall, int seed) {
      int y = top(c, u, v);
      BlockState wood = b(Blocks.DARK_OAK_WOOD), bare = b(Blocks.SPRUCE_WOOD), twig = b(Blocks.DARK_OAK_FENCE);
      int su = (seed & 1) == 0 ? 1 : -1, sv = (seed & 2) == 0 ? 1 : -1, bend = tall * 3 / 5;
      for (int dy = 0; dy <= tall; dy++) {
         int at = dy > bend ? u + su : u;
         c.set(at, y + dy, v, dy > bend ? bare : wood);
         if (dy == bend) {
            c.set(u + su, y + dy, v, bare);
         }
      }
      c.set(u + su, y + tall + 1, v, twig);
      c.set(u - su, y + 1, v, wood);
      // branches: out, then up
      c.set(u - su, y + bend, v, CampBuild.Builder.axis(bare, Direction.Axis.X));
      c.set(u - 2 * su, y + bend, v, twig);
      c.set(u - 2 * su, y + bend + 1, v, twig);
      c.set(u, y + bend - 1, v + sv, twig);
      c.set(u, y + bend - 1, v + 2 * sv, twig);
      c.set(u, y + bend, v + 2 * sv, twig);
      if (tall > 5) {
         c.set(u + su, y + tall - 1, v - sv, twig);
         c.set(u + 2 * su, y + tall - 1, v, twig);
         c.set(u + 2 * su, y + tall, v, twig);
      }
   }

   // -- the spoil: a cone of waste rock under the tipping stage

   private void spoil() {
      for (int u = 9; u <= 23; u++) {
         for (int v = -20; v <= -5; v++) {
            double h = 4.6 - 0.78 * Math.hypot(u - 17.5, (v + 11.5) * 1.05) + 0.7 * this.patch(u, v, 3, 617);
            if (h < 0.2 || dist(u, v) > 23) {
               continue;
            }
            int lie = this.lie(u, v), top = (int) Math.floor(h);
            double sort = this.patch(u, v, 3.2, 618);
            BlockState rubble = sort > 0.3 ? COBBLED : sort < -0.25 ? COARSE : GRAVEL;
            for (int dy = 0; dy <= top; dy++) {
               this.set(u, lie + dy, v, dy == top ? rubble : TUFF);
            }
            int eighths = (int) Math.round((h - top) * 8);
            if (eighths > 1) {
               this.set(u, lie + top + 1, v, Fill.state(Mat.of(Mat.CINDER_LAYERS, eighths)));
            }
         }
      }
   }

   // -- the drift

   private void drift() {
      this.on(DRIFT, FACE, () -> {
         for (int v = FACE; v >= INNER - 1; v--) {
            for (int u = DRIFT - 1; u <= DRIFT + 1; u++) {
               this.dig(u, v, 3);
            }
         }
         for (int u = DRIFT; u <= END; u++) {
            for (int v = INNER - 1; v <= INNER + 1; v++) {
               this.dig(u, v, 3);
            }
         }
         // the face they were working: a bay on the far side with the vein still in it
         for (int u = -5; u <= -2; u++) {
            this.dig(u, INNER - 2, u == -5 ? 2 : 3);
            for (int dy = 1; dy <= 4; dy++) {
               int h = (u * 5 + dy * 3 & 7);
               this.set(u, dy, INNER - 3, h < 3 ? IRON_ORE : h < 5 ? COAL_ORE : h == 5 ? b(Blocks.GOLD_ORE) : TUFF);
            }
         }
         this.set(-1, 2, INNER - 2, IRON_ORE);
         this.set(-6, 1, INNER - 2, COAL_ORE);
         this.set(-6, 2, INNER - 2, IRON_ORE);
         this.set(-7, 2, INNER + 2, COAL_ORE);
         this.set(-4, 3, INNER + 2, IRON_ORE);
         this.set(-5, 3, INNER + 2, IRON_ORE);
         // timber sets
         for (int v = FACE - 3; v >= INNER; v -= 3) {
            for (int side = -2; side <= 2; side += 4) {
               for (int dy = 1; dy <= 3; dy++) {
                  this.set(DRIFT + side, dy, v, BARK);
               }
            }
            for (int u = DRIFT - 2; u <= DRIFT + 2; u++) {
               this.set(u, 4, v, axis(POST, Direction.Axis.X));
            }
         }
         for (int u = -7; u <= END - 1; u += 4) {
            for (int side = -2; side <= 2; side += 4) {
               for (int dy = 1; dy <= 3; dy++) {
                  if (!(side == -2 && u == -3)) {
                     this.set(u, dy, INNER + side, BARK);
                  }
               }
            }
            for (int v = INNER - 2; v <= INNER + 2; v++) {
               this.set(u, 4, v, axis(POST, Direction.Axis.Z));
            }
         }
         this.set(-3, 3, INNER - 1, HUNG);
         this.set(DRIFT - 1, 3, FACE - 3, HUNG);
         // the rock fall: the roof came down on the last set, one leg snapped, the cap hanging
         for (int u = -1; u <= END + 1; u++) {
            for (int v = INNER - 1; v <= INNER + 1; v++) {
               int high = Math.min(4, u + 2 + (v == INNER ? -1 : 0) + (this.hash(u, 2, v) & 1));
               for (int dy = 1; dy <= high; dy++) {
                  int h = this.hash(u, dy, v) % 5;
                  this.set(u, dy, v, dy == high && h == 0 ? b(Blocks.COBBLED_DEEPSLATE_SLAB) : h < 2 ? COBBLED : h == 2 ? GRAVEL : TUFF);
               }
            }
         }
         this.set(-2, 1, INNER + 1, axis(BARK, Direction.Axis.X));
         this.set(-3, 1, INNER - 2, IRON);
         this.set(-5, 1, INNER - 2, CampBuild.BARREL);
         this.set(-8, 1, INNER + 1, CampBuild.COBWEB);
         this.set(DRIFT - 1, 3, INNER - 1, CampBuild.COBWEB);
      });
   }

   private void dig(int u, int v, int high) {
      this.set(u, -1, v, TUFF);
      this.set(u, 0, v, this.hash(u, 4, v) % 3 == 0 ? COARSE : GRAVEL);
      for (int dy = 1; dy <= high; dy++) {
         this.set(u, dy, v, CampBuild.AIR);
      }
   }

   // -- the porch: a heavy gabled frame before the drift, its feet on stone, held into the rock by low walls

   private void porch() {
      this.on(DRIFT, FACE, () -> {
         for (int v = FACE; v <= FACE + 3; v++) {
            for (int u = DRIFT - 4; u <= DRIFT + 4; u++) {
               for (int dy = 1; dy <= 9; dy++) {
                  if (v > FACE || Math.abs(u - DRIFT) <= 1 && dy <= 4) {
                     this.set(u, dy, v, CampBuild.AIR);
                  }
               }
               if (Math.abs(u - DRIFT) <= 1) {
                  this.dig(u, v, 4);
               }
            }
         }
         // two frames: at the rock and out in front
         for (int v = FACE; v <= FACE + 3; v += 3) {
            for (int side = -2; side <= 2; side += 4) {
               this.set(DRIFT + side, 0, v, COBBLED);
               this.set(DRIFT + side, 1, v, COBBLED);
               for (int dy = 2; dy <= 4; dy++) {
                  this.set(DRIFT + side, dy, v, BARK);
               }
            }
            for (int u = DRIFT - 3; u <= DRIFT + 3; u++) {
               this.set(u, 5, v, axis(POST, Direction.Axis.X));
            }
            for (int side = -1; side <= 1; side += 2) {
               this.set(DRIFT + side, 4, v, DARK_STAIRS.setValue(StairBlock.HALF, Half.TOP).setValue(StairBlock.FACING, facingTowards(side, 0)));
            }
         }
         // side plates, struts, and the gable
         for (int v = FACE; v <= FACE + 3; v++) {
            for (int side = -1; side <= 1; side += 2) {
               this.set(DRIFT + 2 * side, 5, v, axis(BARK, Direction.Axis.Z));
            }
         }
         for (int v = FACE; v <= FACE + 4; v++) {
            boolean rim = v == FACE + 4;
            for (int k = 1; k <= 4; k++) {
               for (int side = -1; side <= 1; side += 2) {
                  boolean gone = side > 0 && k == 3 && (v == FACE + 2 || v == FACE + 1);
                  this.set(DRIFT + k * side, 9 - k, v, gone ? CampBuild.AIR : (rim ? DARK_STAIRS : SLATE).setValue(StairBlock.FACING, facingTowards(-side, 0)));
               }
            }
            this.set(DRIFT, 8, v, axis(BARK, Direction.Axis.Z));
            this.set(DRIFT, 9, v, rim || v == FACE + 1 ? DARK_SLAB : b(Blocks.DEEPSLATE_TILE_SLAB));
         }
         for (int u = -1; u <= 1; u++) {
            this.set(DRIFT + u, 6, FACE + 3, u == 0 ? BARK : FENCE);
         }
         this.set(DRIFT, 7, FACE + 3, BARK);
         this.set(DRIFT, 4, FACE + 3, HUNG);
         this.wallBanners.add(this.at(DRIFT - 2, 5, FACE + 4));
         this.wallBanners.add(this.at(DRIFT + 2, 5, FACE + 4));
         // the cutting's own walls, dry stone, stepping down from the rock
         for (int side = -1; side <= 1; side += 2) {
            for (int v = FACE + 1; v <= FACE + 2; v++) {
               for (int dy = 0; dy <= 2; dy++) {
                  this.set(DRIFT + 3 * side, dy, v, dy == 1 ? COBBLE : COBBLED);
               }
            }
            this.set(DRIFT + 3 * side, 1, FACE + 3, COBBLED);
         }
      });
   }

   // -- the lower line: from the drift behind the waygate to the loading chute, on sleepers

   private void line() {
      for (int u = END - 4; u > DRIFT; u--) {
         this.rail(u, INNER, RailShape.EAST_WEST, true);
      }
      this.rail(DRIFT, INNER, RailShape.SOUTH_EAST, true);
      for (int v = INNER + 1; v < -7; v++) {
         this.rail(DRIFT, v, RailShape.NORTH_SOUTH, true);
      }
      this.rail(DRIFT, -7, RailShape.NORTH_EAST, false);
      for (int u = DRIFT + 1; u <= 12; u++) {
         int here = this.lie(u, -7);
         this.rail(u, -7, this.lie(u + 1, -7) > here ? RailShape.ASCENDING_EAST : this.lie(u - 1, -7) > here ? RailShape.ASCENDING_WEST : RailShape.EAST_WEST, false);
      }
      // two rails are gone, and the line ends at a buffer
      for (int u : new int[] {-3, 7}) {
         this.set(u, this.lie(u, -7) + 1, -7, CampBuild.AIR);
      }
      this.on(13, -7, () -> {
         this.set(13, 1, -7, axis(BARK, Direction.Axis.Z));
         this.set(13, 1, -8, axis(BARK, Direction.Axis.Z));
         this.set(13, 1, -6, axis(BARK, Direction.Axis.Z));
      });
      this.on(10, -7, () -> this.cart(10, -7, IRON, true));
      this.on(DRIFT, FACE - 1, () -> this.cart(DRIFT + 7, INNER, COAL, true));
      // one that left the rails
      this.on(-6, -9, () -> this.cart(-6, -9, null, false));
   }

   private void rail(int u, int v, RailShape shape, boolean inside) {
      int base = inside ? this.lie(DRIFT, FACE) : this.lie(u, v);
      this.set(u, base, v, (u + v & 1) == 0 ? PLANKS : GRAVEL);
      this.set(u, base + 1, v, RAIL.setValue(RailBlock.SHAPE, shape));
   }

   /** An ore cart: a load boxed in by iron plates; empty, an iron tub. */
   private void cart(int u, int v, BlockState load, boolean alongU) {
      if (load == null) {
         this.set(u, 1, v, b(Blocks.CAULDRON));
         this.set(u + 1, 1, v, IRON_TRAP.setValue(TrapDoorBlock.OPEN, false));
         return;
      }
      this.set(u, 1, v, load);
      for (int[] d : new int[][] {{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
         if ((d[0] != 0) == alongU && this.get(u + d[0], 1, v + d[1]) != null && this.get(u + d[0], 1, v + d[1]).is(Blocks.RAIL)) {
            continue;
         }
         this.set(u + d[0], 1, v + d[1], IRON_TRAP.setValue(TrapDoorBlock.OPEN, true).setValue(TrapDoorBlock.FACING, facingTowards(d[0], d[1])));
      }
   }

   // -- the trestle: the upper line from its boarded mouth in the tor to the tipping stage

   private void trestle() {
      // the deck is level: it stands over the land at its own middle
      this.on(9, LINE, () -> {
         // the boarded mouth
         for (int dy = 1; dy <= 3; dy++) {
            for (int side = -1; side <= 1; side += 2) {
               this.set(1, DECK + dy, LINE + side, BARK);
            }
            this.set(1, DECK + dy, LINE, dy == 2 ? CampBuild.AIR : axis(PEELED, Direction.Axis.Z));
            this.set(0, DECK + dy, LINE, COBBLED);
         }
         for (int v = LINE - 2; v <= LINE + 2; v++) {
            this.set(1, DECK + 4, v, axis(POST, Direction.Axis.Z));
         }
         for (int u = 2; u <= TIP; u++) {
            boolean stage = u >= TIP - 3;
            int half = stage ? 2 : 1;
            for (int v = LINE - half; v <= LINE + half; v++) {
               for (int dy = 1; dy <= 9; dy++) {
                  this.set(u, DECK + dy, v, CampBuild.AIR);
               }
               boolean gone = u == 8 && v == LINE + 1 || u == 9 && v != LINE - 1 || u == TIP && v == LINE + 2;
               if (u > 5) {
                  this.set(u, DECK, v, gone ? CampBuild.AIR : (u * 3 + v & 3) == 0 ? DARK_PLANKS : PLANKS);
                  if (Math.abs(v - LINE) == 1) {
                     this.set(u, DECK - 1, v, axis(BARK, Direction.Axis.X));
                  }
               }
            }
            if (u < TIP && u != 9) {
               this.set(u, DECK + 1, LINE, RAIL.setValue(RailBlock.SHAPE, RailShape.EAST_WEST));
            }
            // a rail along the far side and round the stage
            if (u > 5) {
               this.set(u, DECK + 1, LINE - half, u % 3 == 0 || stage ? FENCE : CampBuild.AIR);
               if (stage && u < TIP) {
                  this.set(u, DECK + 1, LINE + half, u == TIP - 1 ? CampBuild.AIR : FENCE);
               }
            }
         }
         for (int u = 7; u <= TIP - 1; u += 3) {
            this.bent(u);
         }
         this.gantry();
         this.chute();
         // the last cart, tipped at the end of the stage
         this.set(TIP, DECK + 1, LINE, b(Blocks.CAULDRON));
         this.set(TIP - 1, DECK + 1, LINE - 1, IRON);
      });
   }

   /** One frame of the trestle: two legs that spread to the ground, a cap, a tie and crossed braces. */
   private void bent(int u) {
      for (int side = -1; side <= 1; side += 2) {
         for (int dy = DECK - 1; dy >= -6; dy--) {
            int v = LINE + side * (dy >= 4 ? 1 : 2), ground = this.lie(u, v) - this.lie(9, LINE);
            if (dy < ground) {
               break;
            }
            this.set(u, dy, v, dy <= ground + 1 ? COBBLED : BARK);
         }
         this.set(u, 4, LINE + 2 * side, DARK_STAIRS.setValue(StairBlock.FACING, facingTowards(0, -side)));
      }
      for (int v = LINE - 1; v <= LINE + 1; v++) {
         this.set(u, 4, v, axis(POST, Direction.Axis.Z));
         this.set(u, DECK - 1, v, axis(POST, Direction.Axis.Z));
      }
   }

   /** The hoist over the stage: two tall posts, a beam, a tub on its chain. */
   private void gantry() {
      int u = TIP - 2;
      for (int side = -1; side <= 1; side += 2) {
         for (int dy = DECK; dy <= DECK + 8; dy++) {
            this.set(u, dy, LINE + 2 * side, BARK);
         }
         this.set(u - 1, DECK + 1, LINE + 2 * side, DARK_STAIRS.setValue(StairBlock.FACING, facingTowards(1, 0)));
         this.set(u, DECK + 7, LINE + side, DARK_STAIRS.setValue(StairBlock.HALF, Half.TOP).setValue(StairBlock.FACING, facingTowards(0, side)));
      }
      for (int v = LINE - 3; v <= LINE + 3; v++) {
         this.set(u, DECK + 8, v, axis(POST, Direction.Axis.Z));
      }
      this.set(u, DECK + 9, LINE - 2, FENCE);
      this.set(u, DECK + 9, LINE + 2, FENCE);
      this.poleBanners.add(this.at(u, DECK + 10, LINE + 2));
      // out over the edge the tub hangs free
      for (int dy = DECK + 7; dy >= DECK - 1; dy--) {
         this.set(u, dy, LINE + 3, dy == DECK - 1 ? b(Blocks.CAULDRON) : CHAIN);
      }
      // the way up: a ladder on the last frame's own post
      int lu = TIP, ground = this.lie(lu, LINE + 2) - this.lie(9, LINE);
      for (int dy = ground; dy <= DECK; dy++) {
         this.set(lu, dy, LINE + 1, BARK);
         if (dy > ground) {
            this.set(lu, dy, LINE + 2, b(Blocks.LADDER).setValue(LadderBlock.FACING, facingTowards(0, 1)));
         }
      }
   }

   /** The chute from the deck to the cart on the lower line. */
   private void chute() {
      int u = 10;
      for (int k = 0; k <= 3; k++) {
         int v = LINE + 2 + k, dy = DECK - 1 - k;
         this.set(u, dy, v, STAIRS.setValue(StairBlock.FACING, facingTowards(0, -1)));
         for (int side = -1; side <= 1; side += 2) {
            this.set(u + side, dy, v, b(Blocks.SPRUCE_TRAPDOOR).setValue(TrapDoorBlock.OPEN, true).setValue(TrapDoorBlock.FACING, facingTowards(side, 0)));
         }
         this.set(u, dy - 1, v, STAIRS.setValue(StairBlock.HALF, Half.TOP).setValue(StairBlock.FACING, facingTowards(0, 1)));
      }
      this.set(u, DECK + 1, LINE + 1, CampBuild.AIR);
      for (int dy = 0; dy <= 2; dy++) {
         this.set(u, dy, LINE + 4, dy == 0 ? COBBLED : BARK);
      }
   }

   // -- the store: an open-fronted shed on stone feet, its roof falling away from the camp

   private void store() {
      final int u0 = -19, u1 = -14, v0 = -3, v1 = 4;
      this.on(-14, 0, () -> {
         this.bed(u0, v0, u1, v1, -14, 0, GRAVEL);
         for (int v = v0; v <= v1; v++) {
            boolean frame = v == v0 || v == v1 || v == 0;
            for (int u = u0; u <= u1; u++) {
               double roof = 5.5 - (u1 - u) * 0.5;
               int top = (int) Math.floor(roof);
               boolean end = v == v0 || v == v1, back = u == u0;
               for (int dy = 1; dy <= top; dy++) {
                  boolean post = frame && (u == u0 || u == u1);
                  BlockState at = post ? dy == 1 ? COBBLED : BARK : back ? dy == 1 ? COBBLED : PLANKS : end && u < u1 - 1 ? dy == 1 ? COBBLED : dy == top && roof == top ? DARK_PLANKS : PLANKS : null;
                  if (at != null) {
                     this.set(u, dy, v, at);
                  }
               }
            }
         }
         // the beam along the front
         for (int v = v0; v <= v1; v++) {
            this.set(u1, 4, v, axis(POST, Direction.Axis.Z));
         }
         for (int v = v0 - 1; v <= v1 + 1; v++) {
            for (int u = u0 - 1; u <= u1 + 1; u++) {
               // half a block down for every block back
               int steps = Math.max(1, u1 + 1 - u), half = 12 - steps;
               boolean gone = (v == 2 || v == 3) && (u == u0 + 1 || u == u0 + 2) || v == 2 && u == u0 + 3;
               if (gone) {
                  continue;
               }
               boolean dark = this.patch(u, v, 2.8, 621) > -0.1;
               this.set(u, half / 2, v, (dark ? DARK_SLAB : b(Blocks.DEEPSLATE_TILE_SLAB)).setValue(SlabBlock.TYPE, half % 2 == 1 ? SlabType.TOP : SlabType.BOTTOM));
            }
         }
         // what is left in it
         this.crates(new int[][] {{u0 + 1, v0 + 1, 2}, {u0 + 2, v0 + 1, 1}, {u0 + 1, v0 + 2, 1}});
         this.set(u0 + 1, 1, 1, COAL);
         this.set(u0 + 1, 2, 1, COAL_ORE);
         this.set(u0 + 2, 1, 1, COAL);
         this.set(u0 + 1, 1, 2, COAL);
         this.set(u0 + 1, 1, 3, axis(PEELED, Direction.Axis.X));
         this.set(u0 + 2, 1, 3, axis(PEELED, Direction.Axis.X));
         this.set(u0 + 3, 1, 3, axis(PEELED, Direction.Axis.X));
         this.set(u1, 3, -2, HUNG);
      });
   }

   /** A floor at one height over uneven land: footings down to the land where it falls, the land cut where it rises. */
   private void bed(int u0, int v0, int u1, int v1, int au, int av, BlockState floor) {
      int own = this.lie(au, av);
      for (int u = u0; u <= u1; u++) {
         for (int v = v0; v <= v1; v++) {
            int land = this.lie(u, v) - own;
            for (int dy = Math.min(0, land); dy <= 0; dy++) {
               this.set(u, dy, v, dy < 0 ? COBBLED : floor);
            }
            for (int dy = 1; dy <= Math.max(1, land + 1); dy++) {
               this.set(u, dy, v, CampBuild.AIR);
            }
         }
      }
   }

   // -- the miners' hut: a stone foot, log walls, a slate roof with a corner gone, a chimney

   private void hut() {
      final int u0 = 13, u1 = 19, v0 = 0, v1 = 6, mid = 16;
      this.on(13, 3, () -> {
         this.bed(u0, v0, u1, v1, 13, 3, DARK_PLANKS);
         for (int u = u0; u <= u1; u++) {
            for (int v = v0; v <= v1; v++) {
               boolean eu = u == u0 || u == u1, ev = v == v0 || v == v1;
               if (!eu && !ev) {
                  continue;
               }
               int top = ev ? 3 + Math.max(0, 3 - Math.abs(u - mid)) : 3;
               for (int dy = 1; dy <= top; dy++) {
                  BlockState wall = dy == 1 ? (this.hash(u, dy, v) & 1) == 0 ? COBBLE : COBBLED : dy > 3 ? PLANKS : axis(SPRUCE, ev ? Direction.Axis.X : Direction.Axis.Z);
                  this.set(u, dy, v, eu && ev ? BARK : wall);
               }
               if (ev && u == mid) {
                  this.set(u, 4, v, axis(BARK, Direction.Axis.X));
               }
            }
         }
         // the door, with a step; two windows
         for (int dy = 1; dy <= 2; dy++) {
            this.set(u0, dy, 3, CampBuild.AIR);
         }
         this.set(u0, 3, 3, axis(POST, Direction.Axis.Z));
         this.set(u0, 2, 1, b(Blocks.IRON_BARS));
         this.set(u0, 2, 5, b(Blocks.SPRUCE_TRAPDOOR).setValue(TrapDoorBlock.OPEN, true).setValue(TrapDoorBlock.FACING, Direction.WEST));
         this.set(mid, 2, v1, b(Blocks.IRON_BARS));
         // the roof
         for (int v = v0 - 1; v <= v1 + 1; v++) {
            boolean rim = v == v0 - 1 || v == v1 + 1;
            for (int k = 1; k <= 4; k++) {
               for (int side = -1; side <= 1; side += 2) {
                  boolean gone = side > 0 && v >= 4 && (k == 2 || k == 3);
                  if (!gone) {
                     this.set(mid + k * side, 7 - k, v, (rim ? DARK_STAIRS : SLATE).setValue(StairBlock.FACING, facingTowards(-side, 0)));
                  }
               }
            }
            this.set(mid, 6, v, axis(BARK, Direction.Axis.Z));
            this.set(mid, 7, v, rim ? DARK_SLAB : b(Blocks.DEEPSLATE_TILE_SLAB));
         }
         // the chimney outside the far wall
         for (int dy = Math.min(0, this.lie(mid, v0 - 1) - this.lie(13, 3)); dy <= 8; dy++) {
            this.set(mid + 1, dy, v0 - 1, (this.hash(1, dy, 1) & 1) == 0 ? COBBLE : COBBLED);
            if (dy <= 3) {
               this.set(mid, dy, v0 - 1, COBBLED);
               this.set(mid + 2, dy, v0 - 1, COBBLED);
            }
         }
         this.set(mid + 1, 9, v0 - 1, b(Blocks.COBBLED_DEEPSLATE_WALL));
         this.set(mid + 1, 1, v0, b(Blocks.FURNACE).setValue(net.minecraft.world.level.block.FurnaceBlock.FACING, Direction.SOUTH));
         // inside: a bunk, a table, fallen slates
         this.set(u1 - 1, 1, 2, SLAB.setValue(SlabBlock.TYPE, SlabType.TOP));
         this.set(u1 - 1, 1, 3, SLAB.setValue(SlabBlock.TYPE, SlabType.TOP));
         this.set(u1 - 1, 2, 2, b(Blocks.WHITE_CARPET));
         this.set(u1 - 1, 2, 3, b(Blocks.BROWN_CARPET));
         this.set(u0 + 1, 1, 1, CampBuild.BARREL);
         this.set(u0 + 1, 1, 5, b(Blocks.CRAFTING_TABLE));
         this.set(u1 - 1, 1, 5, b(Blocks.DEEPSLATE_TILE_SLAB));
         this.set(u1 - 2, 1, 5, COBBLED);
         this.set(mid, 5, 2, HUNG);
      });
      this.on(21, 3, () -> this.crates(new int[][] {{21, 2, 1}, {21, 3, 2}, {21, 4, 1}}));
   }

   // -- the yard: pit props in a stack, two tents

   private void yard() {
      this.on(-16, 7, () -> {
         this.bed(-19, 6, -14, 8, -16, 7, COARSE);
         for (int row = 0; row < 3; row++) {
            for (int v = 6; v <= 8 - row; v++) {
               for (int u = -18 + (v & 1); u <= -14 - row; u++) {
                  this.set(u, 1 + row, v, axis((v + row & 1) == 0 ? SPRUCE : PEELED, Direction.Axis.X));
               }
            }
         }
      });
      this.pitch(-14, 12, true, true, false, 1);
      this.pitch(-9, 17, false, false, true, 2);
   }

   private void pitch(int u, int v, boolean along, boolean openHigh, boolean torn, int seed) {
      pitch(this, u, v, along, openHigh, torn, seed);
   }

   /** One of the camps' canvas tents on its own cut of ground. */
   static void pitch(OuterCamp c, int u, int v, boolean along, boolean openHigh, boolean torn, int seed) {
      c.on(u, v, () -> {
         for (int du = -2; du <= 2; du++) {
            for (int dv = -2; dv <= 2; dv++) {
               int land = c.lie(u + du, v + dv) - c.lie(u, v);
               for (int dy = Math.min(0, land); dy <= 2; dy++) {
                  c.set(u + du, dy, v + dv, dy <= 0 ? COARSE : CampBuild.AIR);
               }
            }
         }
         c.tent(u, v, along, openHigh, 5, 5, torn, seed);
      });
   }

   // -- the way in: two props with the holders' colours, a breastwork of waste stone and timber on either hand

   private void entrance() {
      for (int side = -1; side <= 1; side += 2) {
         int s = side;
         this.on(3 * s, 18, () -> {
            for (int dy = 0; dy <= 4; dy++) {
               this.set(3 * s, dy, 18, dy <= 1 ? COBBLED : dy <= 3 ? BARK : FENCE);
            }
            this.poleBanners.add(this.at(3 * s, 5, 18));
         });
         this.on(4 * s, 21, () -> {
            this.set(4 * s, 1, 21, FENCE);
            this.set(4 * s, 2, 21, FENCE);
            this.stakes.add(this.at(4 * s, 3, 21));
         });
         for (int k = 4; k <= (s < 0 ? 5 : 9); k++) {
            int u = k * s, high = 1 + (k % 3 == 0 ? 0 : 1);
            this.on(u, 18, () -> {
               for (int dy = 0; dy <= high; dy++) {
                  this.set(u, dy, 18, dy == 1 ? COBBLED : COBBLE);
               }
               this.set(u, high + 1, 18, (u & 1) == 0 ? b(Blocks.COBBLED_DEEPSLATE_SLAB) : axis(BARK, Direction.Axis.X));
            });
            if ((k & 1) == 0) {
               // sharpened props lean outward from it
               this.on(u, 19, () -> {
                  this.set(u, 0, 19, COARSE);
                  this.set(u, 1, 19, DARK_STAIRS.setValue(StairBlock.FACING, facingTowards(0, -1)));
                  this.set(u, 2, 19, FENCE);
               });
            }
         }
      }
   }

   // ---------------------------------------------------------------- shared with FootAltar

   /** A guard's place, swept clear three by three. */
   static void post(OuterCamp c, int u, int v) {
      c.guard(u, v);
      for (int du = -1; du <= 1; du++) {
         for (int dv = -1; dv <= 1; dv++) {
            int over = c.lie(u + du, v + dv) + 1;
            if (c.get(u + du, over, v + dv) == null) {
               c.set(u + du, over, v + dv, CampBuild.AIR);
            }
         }
      }
   }

   /**
    * The loose ash the land lays to round off its steps (WasteGround) can stand almost a block deep beside ground this
    * camp has swept, like a cut bank. This lets it run out in a slope, two eighths to a block. Run before join.
    */
   static void settle(OuterCamp c) {
      for (int u = -23; u <= 23; u++) {
         for (int v = -23; v <= 23; v++) {
            if (dist(u, v) > 23 || swept(c, u, v)) {
               continue;
            }
            BlockPos p = c.at(u, 0, v);
            if (!Range.ash(p.getX(), p.getZ(), Math.hypot(p.getX(), p.getZ())) || Terrain.trail(p.getX(), p.getZ()) <= 4) {
               continue;
            }
            double near = 9;
            for (int du = -4; du <= 4; du++) {
               for (int dv = -4; dv <= 4; dv++) {
                  if (dist(du, dv) < near && dist(u + du, v + dv) <= 23 && swept(c, u + du, v + dv)) {
                     near = dist(du, dv);
                  }
               }
            }
            double exact = Terrain.exact(p.getX(), p.getZ()) + 0.5;
            int lies = (int) ((exact - Math.floor(exact)) * 8), most = (int) Math.round(1.8 * near + 0.8 * Terrain.noise(p.getX() / 2.5, p.getZ() / 2.5, 619));
            if (lies > most) {
               c.set(u, c.lie(u, v) + 1, v, most < 1 ? CampBuild.AIR : Fill.state(Mat.of(Mat.ASH_LAYERS, most)));
            }
         }
      }
   }

   /** True where the camp has written something just above the ground, loose ash of its own aside. */
   private static boolean swept(OuterCamp c, int u, int v) {
      BlockState over = c.get(u, c.lie(u, v) + 1, v);
      return over != null && !(over.getBlock() instanceof net.minecraft.world.level.block.SnowLayerBlock);
   }

   /**
    * Fences, bars and walls joined to what stands beside them: nothing updates a block after a chunk is made, so
    * they would otherwise stand as bare posts. Run last.
    */
   static void join(OuterCamp c) {
      for (Map.Entry<Long, BlockState> entry : Map.copyOf(c.blocks).entrySet()) {
         BlockState state = entry.getValue();
         boolean wall = state.getBlock() instanceof WallBlock;
         if (!wall && !(state.getBlock() instanceof CrossCollisionBlock)) {
            continue;
         }
         BlockPos pos = BlockPos.of(entry.getKey());
         int links = 0;
         boolean[] on = new boolean[4];
         for (Direction d : Direction.Plane.HORIZONTAL) {
            BlockState other = c.blocks.get(pos.relative(d).asLong());
            boolean link = other != null && !other.isAir() && (other.getBlock() instanceof CrossCollisionBlock || other.getBlock() instanceof WallBlock
                  || other.isFaceSturdy(EmptyBlockGetter.INSTANCE, BlockPos.ZERO, d.getOpposite()));
            on[d.get2DDataValue()] = link;
            links += link ? 1 : 0;
            if (!wall) {
               state = state.setValue(PipeBlock.PROPERTY_BY_DIRECTION.get(d), link);
            }
         }
         if (wall) {
            state = state.setValue(WallBlock.SOUTH_WALL, side(on[0])).setValue(WallBlock.WEST_WALL, side(on[1])).setValue(WallBlock.NORTH_WALL, side(on[2]))
                  .setValue(WallBlock.EAST_WALL, side(on[3])).setValue(WallBlock.UP, !(links == 2 && on[0] == on[2]));
         }
         c.blocks.put(entry.getKey(), state);
      }
   }

   private static WallSide side(boolean on) {
      return on ? WallSide.LOW : WallSide.NONE;
   }

   static BlockState chain(Direction.Axis axis) {
      return CHAIN.setValue(ChainBlock.AXIS, axis);
   }
}
