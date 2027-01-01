package com.huntercampaign.places;

import static com.huntercampaign.places.TollPitKit.*;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** What people put into the hole: cranes, gate, sheds, the counting house, carts and stacks. */
final class TollPitWorks {
   private static final BlockState GLASS = Blocks.BROWN_STAINED_GLASS_PANE.defaultBlockState(), HAY = Blocks.HAY_BLOCK.defaultBlockState(), BARREL = Blocks.BARREL.defaultBlockState();
   private static final BlockState SAIL = Blocks.BROWN_WOOL.defaultBlockState();
   private final TollPitShape s;

   TollPitWorks(TollPitShape s) {
      this.s = s;
   }

   void all() {
      this.fall();
      this.weighground();
      this.cage();
      this.gate();
      this.longCrane();
      this.gantry();
      this.countingHouse();
      this.shed();
      this.bunks();
      this.pulpit();
      this.derrick(-32, -3, 21, E, 6);
      this.derrick(20, 34, 14, O, 6);
      this.stacks();
      this.tools();
      this.lamps();
      for (int[] f : new int[][] {{-11, 49}, {3, 49}, {22, 49}, {-17, -5}, {14, 17}, {-13, 28}, {-37, -19}, {22, 31}}) {
         this.fire(f[0], f[1]);
      }
   }

   /** A fire on a foot of stone, to see by and to warm one's hands. */
   private void fire(int u, int v) {
      int h = this.s.top(u, v);
      if (this.s.open(u, h + 1, v) && !this.s.wet[u + R][v + R]) {
         this.s.set(u, h + 1, v, COBBLE);
         this.s.set(u, h + 2, v, Blocks.CAMPFIRE);
      }
   }

   // ---------------------------------------------------------------- small things

   /** A post from h down to whatever carries it. */
   private void post(int u, int h, int v, BlockState state) {
      for (int y = h; y >= TollPitShape.SEA; y--) {
         BlockState there = this.s.get(u, y, v);
         if (there == null || !there.isAir() && !there.is(Blocks.WATER) && y < h) {
            return;
         }
         this.s.set(u, y, v, state);
      }
   }

   /** Cut slate stacked to go: a cover two or three high. */
   private void stack(int u, int v, int along, int across, int high) {
      int h = this.s.top(u, v);
      for (int a = 0; a < along; a++) {
         for (int b = 0; b < across; b++) {
            int x = u + a, z = v + b;
            if (this.s.top(x, z) != h || this.s.wet[x + R][z + R]) {
               continue;
            }
            double c = chance(x, h, z, 71);
            int top = high - (c < 0.18 && high > 1 ? 1 : 0);
            for (int y = 1; y <= top; y++) {
               this.s.set(x, h + y, z, chance(x, y, z, 72) < 0.75 ? SLATE : SAWN);
            }
            if (c > 0.45) {
               this.s.set(x, h + top + 1, z, c > 0.8 ? SAWN_SLAB : SLATE_SLAB);
            }
         }
      }
   }

   /** A two-wheeled cart with a load, its shafts on the ground. */
   private void cart(int u, int v, Direction way, boolean full) {
      int h = this.s.top(u, v);
      Direction side = way.getClockWise();
      for (int i = 0; i < 3; i++) {
         for (int w = 0; w < 2; w++) {
            int x = u + way.getStepX() * i + side.getStepX() * w, z = v + way.getStepZ() * i + side.getStepZ() * w;
            this.s.set(x, h + 1, z, i == 1 ? DARK : top(PSLAB));
            if (full) {
               this.s.set(x, h + 2, z, i == 0 ? SLATE_SLAB : chance(x, h, z, 73) < 0.6 ? SLATE : COBBLE);
            }
         }
      }
      for (int w = -1; w <= 2; w += 3) {
         int x = u + way.getStepX() + side.getStepX() * w, z = v + way.getStepZ() + side.getStepZ() * w;
         this.s.put(x, h + 1, z, Blocks.DARK_OAK_TRAPDOOR.defaultBlockState().setValue(BlockStateProperties.OPEN, true).setValue(BlockStateProperties.HORIZONTAL_FACING, w < 0 ? side.getOpposite() : side));
      }
      for (int w = 0; w < 2; w++) {
         int x = u + way.getStepX() * 3 + side.getStepX() * w, z = v + way.getStepZ() * 3 + side.getStepZ() * w;
         this.s.put(x, h + 1, z, along(CHAIN, way));
      }
   }

   private void hangLamp(int u, int h, int v, int chain) {
      for (int i = 0; i < chain; i++) {
         this.s.put(u, h - i, v, CHAIN);
      }
      this.s.put(u, h - chain, v, hanging());
   }

   private void lampPost(int u, int v, Direction arm) {
      int h = this.s.top(u, v);
      this.s.set(u, h + 1, v, COBBLE_WALL);
      for (int y = 2; y <= 4; y++) {
         this.s.set(u, h + y, v, FENCE);
      }
      this.s.set(u + arm.getStepX(), h + 4, v + arm.getStepZ(), FENCE);
      this.s.set(u + arm.getStepX(), h + 3, v + arm.getStepZ(), hanging());
   }

   /** Brackets on the faces, three over the heads of those who pass, about eight blocks apart. */
   private void lamps() {
      java.util.List<int[]> set = new java.util.ArrayList<>();
      for (int u = -50; u <= 50; u++) {
         for (int v = -52; v <= 52; v++) {
            int h = this.s.top(u, v);
            if (this.s.wet[u + R][v + R] || this.s.beyond[u + R][v + R] > -0.01 && h > 28 || h > 29) {
               continue;
            }
            for (Direction way : Direction.Plane.HORIZONTAL) {
               int x = u + way.getStepX(), z = v + way.getStepZ();
               if (this.s.top(x, z) >= h + 6 && this.s.open(u, h + 4, v) && this.s.open(u, h + 3, v) && this.s.open(u, h + 2, v)) {
                  BlockState wall = this.s.get(x, h + 4, z);
                  boolean near = false;
                  for (int[] o : set) {
                     near |= Math.abs(o[1] - h) < 5 && Math.hypot(o[0] - u, o[2] - v) < 9;
                  }
                  if (!near && (wall == null || wall.canOcclude())) {
                     set.add(new int[] {u, h, v});
                     this.s.set(u, h + 4, v, DFENCE);
                     this.s.set(u, h + 3, v, hanging());
                  }
                  break;
               }
            }
         }
      }
      for (int[] p : new int[][] {{-14, 15, 1}, {13, 16, 3}, {-19, -3, 1}, {17, -4, 3}, {-10, 30, 0}, {6, 19, 1}}) {
         this.lampPost(p[0], p[1], Direction.from2DDataValue(new int[] {2, 3, 0, 1}[p[2]]));
      }
   }

   // ---------------------------------------------------------------- the fall

   /** A spring out of the western wall, led across the bench in a cut channel, and down the sheer side into the black water. */
   private void fall() {
      for (int u = -41; u <= -26; u++) {
         for (int v = -17; v <= -14; v++) {
            boolean bed = v == -16 || v == -15;
            if (this.s.top(u, v) > 21 && bed) {
               for (int y = 22; y <= 23; y++) {
                  this.s.set(u, y, v, u == -41 ? COBBLE : AIR);
               }
               this.s.set(u, 24, v, along(BEAM, E));
            }
            this.s.set(u, 21, v, bed && u > -41 ? WATER : SAWN);
            this.s.set(u, 20, v, bed ? BLACK() : COBBLE);
         }
      }
      this.s.set(-25, 21, -16, WATER.setValue(BlockStateProperties.LEVEL, 1));
      this.s.set(-25, 21, -15, WATER.setValue(BlockStateProperties.LEVEL, 1));
      for (int h = 20; h >= 1; h--) {
         for (int v = -16; v <= -15; v++) {
            this.s.set(-25, h, v, WATER.setValue(BlockStateProperties.LEVEL, 8));
         }
      }
      // behind the falling water, dry: a hollow that is on nobody's plan
      for (int u = -30; u <= -26; u++) {
         for (int v = -17; v <= -14; v++) {
            for (int h = 1; h <= 5; h++) {
               boolean wall = u == -30 || v == -17 || v == -14 || h == 1 || h == 5;
               this.s.set(u, h, v, wall ? chance(u, h, v, 95) < 0.4 ? SAWN : BLACK() : AIR);
            }
         }
      }
      this.s.set(-29, 2, -15, facing(Blocks.CHEST, E));
      this.s.set(-29, 2, -16, Blocks.CANDLE.defaultBlockState().setValue(BlockStateProperties.LIT, true).setValue(BlockStateProperties.CANDLES, 3));
      // planks where the cart road crosses it
      for (int u = -36; u <= -30; u++) {
         for (int v = -17; v <= -14; v++) {
            this.s.set(u, 22, v, v == -17 || v == -14 ? PSLAB : PSLAB);
         }
      }
   }

   private static BlockState BLACK() {
      return TollPitShape.BLACK;
   }

   // ---------------------------------------------------------------- the Weigher's ground, Marrit's cage

   private void weighground() {
      for (int u = -11; u <= 5; u++) {
         for (int v = 18; v <= 29; v++) {
            double d = Math.hypot(u + 3, v - 23.5);
            if (this.s.top(u, v) != 7) {
               continue;
            }
            this.s.set(u, 7, v, d < 1.3 ? Blocks.CHISELED_DEEPSLATE.defaultBlockState() : d > 4.2 && d < 5.2 ? SAWN : d < 4.3 ? SLATE : chance(u, 7, v, 74) < 0.5 ? COBBLE : TollPitShape.TUFF);
            for (int y = 8; y <= 10; y++) {
               this.s.set(u, y, v, AIR);
            }
         }
      }
      // the great steelyard against the wall: a post, the long arm, a pan of slate on the short side, the weight on the long
      for (int y = 8; y <= 15; y++) {
         this.s.set(-3, y, 30, BEAM);
      }
      for (int u = -9; u <= 1; u++) {
         this.s.set(u, 14, 29, along(LOG, E));
      }
      this.s.set(-3, 15, 29, along(BEAM, S));
      for (int y = 11; y <= 13; y++) {
         this.s.set(1, y, 29, CHAIN);
         this.s.set(-9, y, 29, y == 11 ? Blocks.CHISELED_POLISHED_BLACKSTONE.defaultBlockState() : CHAIN);
      }
      for (int u = 0; u <= 2; u++) {
         this.s.set(u, 10, 29, top(PSLAB));
         this.s.set(u, 11, 29, u == 1 ? CHAIN : SLATE);
      }
   }

   private void cage() {
      // a bay cut into the wall: smith's corner behind bars
      for (int u = 28; u <= 33; u++) {
         for (int v = 10; v <= 15; v++) {
            for (int h = 7; h <= 11; h++) {
               boolean wall = u == 33 || v == 10 || v == 15;
               this.s.set(u, h, v, h == 7 ? SAWN : h == 11 ? COBBLE : wall ? chance(u, h, v, 75) < 0.5 ? SAWN : DEEP : u == 28 ? BARS : AIR);
            }
         }
      }
      this.s.set(28, 11, 10, SAWN);
      this.s.set(32, 8, 11, HAY);
      this.s.set(32, 8, 14, facing(Blocks.DAMAGED_ANVIL, N));
      this.s.set(31, 8, 14, Blocks.CAULDRON);
      this.s.set(32, 10, 12, hanging());
      this.s.set(28, 11, 12, along(BEAM, S));
      this.s.set(28, 11, 13, along(BEAM, S));
      this.s.set(28, 11, 11, along(BEAM, S));
      this.s.set(28, 11, 14, along(BEAM, S));
   }

   // ---------------------------------------------------------------- the gate

   // the gate is drawn twelve blocks further east than it stands
   private void g(int u, int h, int v, BlockState state) {
      this.s.set(u - 12, h, v, state);
   }

   private void g(int u, int h, int v, Block block) {
      this.s.set(u - 12, h, v, block);
   }

   private void gb(int a, int b, int c, int d, int e, int f, BlockState state) {
      this.s.box(a - 12, b, c, d - 12, e, f, state);
   }

   private void gl(int u, int h, int v, int chain) {
      this.hangLamp(u - 12, h, v, chain);
   }

   /** Air over the ground there, up to a height: what stands on the land needs it, the pit itself is clear already. */
   private void clear(int u0, int v0, int u1, int v1, int up) {
      for (int u = u0; u <= u1; u++) {
         for (int v = v0; v <= v1; v++) {
            this.s.box(u, this.s.top(u, v) + 1, v, u, up, v, AIR);
         }
      }
   }

   private void gate() {
      int h = 35;
      for (int v = 46; v <= 58; v++) {
         for (int u = 3; u <= 13; u++) {
            if (v > 48) {
               this.g(u, h, v, Math.abs(u - 8) <= 2 ? chance(u, h, v, 76) < 0.5 ? TollPitShape.GRAVEL : TollPitShape.TUFF : chance(u, h, v, 77) < 0.5 ? COBBLE : TollPitShape.TUFF);
            }
         }
      }
      // two piers of slate with a timber loft over the way
      for (int side = -1; side <= 1; side += 2) {
         int u0 = 8 + side * 4, u1 = 8 + side * 5;
         for (int u = Math.min(u0, u1); u <= Math.max(u0, u1); u++) {
            for (int v = 51; v <= 53; v++) {
               for (int y = h; y <= h + 5; y++) {
                  this.g(u, y, v, y == h + 5 ? SAWN : chance(u, y, v, 78) < 0.3 ? SLATE : Blocks.DEEPSLATE_BRICKS.defaultBlockState());
               }
            }
         }
         this.g(8 + side * 3, h + 5, 52, under(PSTAIR, side < 0 ? O : E));
         this.gl(8 + side * 3, h + 4, 54, 1);
         this.g(8 + side * 3, h + 5, 54, along(BEAM, S));
         this.g(8 + side * 4, h + 5, 54, along(BEAM, S));
      }
      for (int u = 2; u <= 14; u++) {
         for (int v = 50; v <= 54; v++) {
            this.g(u, h + 6, v, v == 50 || v == 54 ? along(BEAM, E) : PLANK);
         }
      }
      for (int u = 2; u <= 14; u++) {
         for (int v = 50; v <= 54; v++) {
            boolean post = (u == 2 || u == 14 || u == 8) && (v == 50 || v == 54);
            if (post) {
               this.gb(u, h + 7, v, u, h + 9, v, LOG);
            } else if (v == 50 || v == 54 || u == 2 || u == 14) {
               this.g(u, h + 7, v, v == 54 ? board(S) : FENCE);
            }
         }
      }
      this.roof(-11, 3, 49, 55, h + 10, E);
      // the toll beam, swung up on its post, and the scale they weigh a traveller's load on
      this.gb(4, h + 1, 56, 4, h + 2, 56, BEAM);
      for (int i = 0; i < 6; i++) {
         this.g(4, h + 3 + i, 56 + i / 3, i < 5 ? LOG : FENCE);
      }
      this.g(4, h + 2, 57, Blocks.ANVIL);
      this.g(4, h + 1, 57, COBBLE);
      for (int y = 1; y <= 4; y++) {
         this.g(13, h + y, 57, y == 1 ? COBBLE : FENCE);
      }
      for (int u = 11; u <= 15; u++) {
         this.g(u, h + 5, 57, along(LOG, E));
      }
      this.gb(11, h + 2, 57, 11, h + 4, 57, CHAIN);
      this.g(11, h + 1, 57, SLATE_SLAB);
      this.gb(15, h + 3, 57, 15, h + 4, 57, CHAIN);
      this.g(15, h + 2, 57, Blocks.CAULDRON);
      // palisade along the rim to both sides, uneven, with gaps where it was never finished
      for (int side = -1; side <= 1; side += 2) {
         for (int i = 6; i <= (side > 0 ? 30 : 22); i++) {
            int u = 8 + side * i, v = side > 0 ? 58 + (i > 20 ? (20 - i) / 2 : 0) : 52 - (i > 15 ? (i - 15) / 3 : 0), top = this.s.top(u - 12, v), tall = 3 + (chance(u, 0, v, 79) < 0.4 ? 1 : 0);
            if (this.s.beyond[u - 12 + R][v + R] < 1.0 || chance(u, 0, v, 80) < 0.1) {
               continue;
            }
            this.g(u, top, v, COBBLE);
            for (int y = 1; y <= tall; y++) {
               this.g(u, top + y, v, y == 1 && i % 4 == 0 ? COBBLE : BARK);
            }
            this.g(u, top + tall + 1, v, FENCE);
         }
      }
   }

   /** A slate roof with its ridge along the way given; u0..u1 and v0..v1 are its eaves. */
   private void roof(int u0, int u1, int v0, int v1, int h, Direction ridge) {
      boolean x = ridge.getAxis() == Direction.Axis.X;
      int a0 = x ? v0 : u0, a1 = x ? v1 : u1, l0 = x ? u0 : v0, l1 = x ? u1 : v1, deep = (a1 - a0) / 2;
      for (int i = 0; i <= deep; i++) {
         for (int l = l0; l <= l1; l++) {
            for (int end = 0; end < 2; end++) {
               int a = end == 0 ? a0 + i : a1 - i;
               Direction up = x ? end == 0 ? S : N : end == 0 ? E : O;
               int u = x ? l : a, v = x ? a : l;
               boolean ridgeRow = a0 + i == a1 - i;
               this.s.set(u, h + i, v, ridgeRow ? SLATE_SLAB : stair(chance(u, i, v, 81) < 0.08 ? COBBLE_STAIR : SLATE_STAIR, up));
               if (l == l0 + 1 || l == l1 - 1) {
                  // the gable
                  for (int b = a0 + i + 1; b < a1 - i; b++) {
                     this.s.set(x ? l : b, h + i, x ? b : l, DARK);
                  }
               }
            }
         }
      }
   }

   // ---------------------------------------------------------------- the Long Crane

   static final int MAST = -14, DECK = 50;

   private void longCrane() {
      int m = MAST;
      // the pier in the water
      for (int u = -17; u <= -11; u++) {
         for (int v = -17; v <= -11; v++) {
            boolean edge = u == -17 || u == -11 || v == -17 || v == -11;
            if ((u == -17 || u == -11) && (v == -17 || v == -11)) {
               continue;
            }
            for (int h = TollPitShape.SEA - 1; h <= 1; h++) {
               this.s.set(u, h, v, h == 1 ? edge ? SAWN : SLATE : chance(u, h, v, 82) < 0.5 ? COBBLE : Blocks.DEEPSLATE_BRICKS.defaultBlockState());
            }
            this.s.box(u, 2, v, u, 5, v, AIR);
         }
      }
      for (int h = 2; h <= DECK + 7; h++) {
         for (int a = -1; a <= 1; a += 2) {
            this.s.set(m - 1, h, m + a, LOG);
            this.s.set(m + 1, h, m + a, LOG);
         }
         if (h <= DECK) {
            this.s.set(m, h, m - 1, DARK);
            this.s.set(m, h, m, ladder(S));
         }
         if (h % 3 == 0 && h < DECK) {
            this.s.set(m + 1, h, m, along(BEAM, S));
            this.s.set(m - 1, h, m, along(BEAM, S));
         } else if (h < DECK) {
            this.s.set(m + 1, h, m, AIR);
            this.s.set(m - 1, h, m, AIR);
         }
      }
      for (int h : new int[] {11, 21, 31, 41, DECK}) {
         for (int a = -2; a <= 2; a++) {
            for (int b = -2; b <= 2; b++) {
               boolean corner = Math.abs(a) == 1 && Math.abs(b) == 1, edge = Math.abs(a) == 2 || Math.abs(b) == 2;
               if (corner || a == 0 && (b == 0 || b == -1)) {
                  continue;
               }
               this.s.set(m + a, h, m + b, edge ? top(PSLAB) : PLANK);
               this.s.set(m + a, h + 1, m + b, edge ? FENCE : AIR);
               this.s.set(m + a, h + 2, m + b, AIR);
            }
         }
         this.s.set(m + 2, h + 2, m + 2, FENCE);
         this.s.set(m + 2, h + 3, m + 2, LAMP);
         this.s.set(m - 2, h + 2, m + 2, FENCE);
         if (h < DECK) {
            this.s.set(m - 2, h + 3, m + 2, LAMP);
         }
         for (int a = -1; a <= 1; a += 2) {
            this.s.set(m + 2 * a, h - 1, m - 1, under(PSTAIR, a < 0 ? E : O));
            this.s.set(m + 2 * a, h - 1, m + 1, under(PSTAIR, a < 0 ? E : O));
         }
      }
      // the head: open at the sides, a cap, the jib out over the water and the chain that carries a load
      int top = DECK + 6;
      this.s.box(m, DECK + 1, m - 1, m, DECK + 5, m - 1, AIR);
      for (int u = m - 4; u <= m + 11; u++) {
         this.s.set(u, top, m - 1, along(BEAM, E));
         this.s.set(u, top, m + 1, along(BEAM, E));
         if ((u - m) % 3 == 0) {
            this.s.set(u, top, m, along(LOG, S));
         }
      }
      for (int i = 0; i < 5; i++) {
         // backstays from the cap down to the jib
         this.s.set(m + 1 + i * 2, top + 5 - i, m, along(LOG, E));
         this.s.set(m + 2 + i * 2, top + 5 - i, m, along(LOG, E));
      }
      this.s.box(m, top + 1, m, m, top + 6, m, BEAM);
      this.s.set(m, top + 7, m, Blocks.LIGHTNING_ROD);
      this.s.box(m - 4, top + 1, m - 1, m - 3, top + 1, m + 1, COBBLE); // the counterweight
      this.s.box(m - 4, top - 1, m - 1, m - 3, top - 1, m + 1, COBBLE);
      int hook = m + 10;
      this.s.box(hook, top, m, hook, top, m, along(BEAM, S));
      this.s.box(hook, 21, m, hook, top - 1, m, CHAIN);
      for (int a = -1; a <= 1; a++) {
         for (int b = -1; b <= 1; b++) {
            this.s.set(hook + a, 17, m + b, top(PSLAB));
            this.s.set(hook + a, 18, m + b, SLATE);
            this.s.set(hook + a, 19, m + b, a == 0 || b == 0 ? SLATE : SLATE_SLAB);
            this.s.set(hook + a, 20, m + b, a == 0 && b == 0 ? CHAIN : a == 0 ? along(CHAIN, S) : b == 0 ? along(CHAIN, E) : AIR);
         }
      }

      // the bridge from the rim: a long truss one can walk through
      int w0 = -49;
      for (int u = w0; u <= m - 3; u++) {
         for (int b = -1; b <= 1; b += 2) {
            this.s.set(u, DECK, m + b, along(BEAM, E));
            this.s.set(u, DECK + 1, m + b, (u - w0) % 5 == 0 ? LOG : FENCE);
            boolean upright = (u - w0) % 5 == 0;
            this.s.set(u, DECK + 2, m + b, upright ? FENCE : AIR);
            this.s.set(u, DECK + 3, m + b, upright ? FENCE : AIR);
            this.s.set(u, DECK + 4, m + b, along(LOG, E));
         }
         this.s.set(u, DECK, m, chance(u, 0, 0, 83) < 0.25 ? DARK : PLANK);
         this.s.box(u, DECK + 1, m, u, DECK + 3, m, AIR);
         if ((u - w0) % 5 == 0) {
            this.s.set(u, DECK + 4, m, along(LOG, S));
            if ((u - w0) % 10 == 5) {
               this.s.set(u, DECK + 3, m, hanging());
            }
         }
      }
      this.s.box(m - 2, DECK + 1, m, m - 2, DECK + 2, m, AIR); // out of the truss onto the mast's deck
      // raking struts under it, from the topmost bench's wall
      for (int i = 0; i < 9; i++) {
         for (int b = -1; b <= 1; b += 2) {
            this.s.put(-46 + i, DECK - 9 + i, m + b, LOG);
            this.s.put(-46 + i, DECK - 10 + i, m + b, LOG);
         }
      }

      // the tower on the rim, with the wheel men walk in to lift a load
      int c = -52;
      this.clear(c - 4, m - 4, c + 4, m + 9, DECK + 12);
      for (int a = -3; a <= 3; a++) {
         for (int b = -3; b <= 3; b++) {
            boolean corner = Math.abs(a) == 3 && Math.abs(b) == 3;
            if (corner) {
               this.post(c + a, DECK + 4, m + b, BEAM);
            }
            this.s.set(c + a, DECK, m + b, Math.abs(a) == 3 || Math.abs(b) == 3 ? along(BEAM, Math.abs(b) == 3 ? E : S) : PLANK);
            this.s.box(c + a, DECK + 1, m + b, c + a, DECK + 3, m + b, corner ? BEAM : AIR);
            if (!corner && (Math.abs(a) == 3 || Math.abs(b) == 3) && !(b == 0 && Math.abs(a) == 3)) {
               this.s.set(c + a, DECK + 1, m + b, FENCE);
            }
         }
      }
      this.roof(c - 4, c + 4, m - 4, m + 4, DECK + 4, E);
      this.hangLamp(c, DECK + 7, m, 3);
      int g = this.s.top(c - 4, m);
      for (int h = g + 1; h <= DECK; h++) {
         this.s.set(c - 3, h, m, DARK);
         this.s.set(c - 4, h, m, ladder(O));
      }
      this.s.box(c - 4, DECK + 1, m, c - 4, DECK + 3, m, AIR);
      this.s.set(c - 3, DECK, m, PLANK);
      // the wheel
      int wu = c, wv = m + 6, base = this.s.top(wu, wv), axle = base + 4;
      for (int a = -3; a <= 3; a++) {
         for (int y = -3; y <= 3; y++) {
            double d = Math.hypot(a, y);
            for (int b = 0; b < 2; b++) {
               this.s.set(wu + a, axle + y, wv + b, d > 2.5 && d < 3.7 ? PLANK : a == 0 && y == 0 ? along(BEAM, S) : (a == 0 || y == 0) && d <= 2.5 ? FENCE : AIR);
            }
         }
      }
      this.s.box(wu, axle, wv - 3, wu, axle, wv - 1, along(BEAM, S));
      for (int b = -1; b <= 2; b += 3) {
         this.s.box(wu, base + 1, wv + b, wu, axle - 1, wv + b, LOG);
         this.s.set(wu, axle, wv + b, along(BEAM, S));
      }
   }

   // ---------------------------------------------------------------- the gantry over the yard, where the loads hang

   /** The middles of the hanging loads; what is cut loose comes down under them. */
   static final int[][] LOADS = {{-6, 0}, {6, 0}, {0, 5}, {-6, 10}, {6, 10}, {0, -3}};

   private void gantry() {
      // four towers, a cap beam over each pair, three runners from the north to the south that carry the loads
      for (int v : new int[] {-4, 14}) {
         for (int side = -1; side <= 1; side += 2) {
            for (int u : new int[] {11, 13}) {
               this.s.box(side * u, 1, v, side * u, 14, v, u == 11 ? LOG : BEAM);
               this.s.set(side * u, 1, v, SAWN);
            }
            for (int h : new int[] {3, 7, 11, 14}) {
               this.s.set(side * 12, h, v, along(LOG, E));
            }
            this.s.set(side * 10, 14, v, under(PSTAIR, side < 0 ? O : E));
            this.s.set(side * 11, 14, v == -4 ? -3 : 13, under(PSTAIR, v == -4 ? N : S));
         }
         for (int u = -14; u <= 14; u++) {
            this.s.set(u, 15, v, along(BEAM, E));
         }
      }
      for (int u = -7; u <= 7; u += 14) {
         this.s.set(u, 14, -4, hanging());
         this.s.set(u, 14, 14, hanging());
      }
      for (int u : new int[] {-6, 0, 6}) {
         for (int v = -6; v <= 16; v++) {
            this.s.set(u, 16, v, along(LOG, S));
         }
      }
      for (int side = -1; side <= 1; side += 2) {
         for (int v = -3; v <= 13; v++) {
            this.s.set(side * 11, 15, v, along(BEAM, S));
         }
      }
      for (int[] load : LOADS) {
         int u = load[0], v = load[1];
         this.s.box(u, 14, v, u, 15, v, CHAIN);
         for (int a = -1; a <= 1; a++) {
            for (int b = -1; b <= 1; b++) {
               this.s.set(u + a, 11, v + b, top(PSLAB));
               this.s.set(u + a, 12, v + b, chance(u + a, 12, v + b, 84) < 0.7 ? SLATE : SAWN);
               this.s.set(u + a, 13, v + b, a == 0 && b == 0 ? CHAIN : a == 0 ? along(CHAIN, S) : b == 0 ? along(CHAIN, E) : AIR);
            }
         }
      }
      // the floor under it: slate, swept and level
      for (int u = -10; u <= 10; u++) {
         for (int v = -5; v <= 15; v++) {
            double c = chance(u, 0, v, 85), p = patch(u, v, 5, 86);
            this.s.set(u, 0, v, p > 0.3 ? c < 0.7 ? SLATE : SAWN : p < -0.35 ? c < 0.6 ? COBBLE : TollPitShape.TUFF : c < 0.55 ? SAWN : c < 0.8 ? SLATE : Blocks.CRACKED_DEEPSLATE_TILES.defaultBlockState());
            this.s.box(u, 1, v, u, 10, v, AIR);
         }
      }
   }

   // ---------------------------------------------------------------- the counting house

   private void countingHouse() {
      int u0 = 1, u1 = 11, v0 = -20, v1 = -10, f = 4;
      for (int u = u0; u <= u1; u += 5) {
         for (int v = v0; v <= v1; v += 5) {
            this.post(u, f - 1, v, BARK);
            this.s.set(u, f - 1, v, BARK);
         }
      }
      for (int u = u0; u <= u1; u++) {
         for (int v = v0; v <= v1; v++) {
            boolean rim = u == u0 || u == u1 || v == v0 || v == v1;
            this.s.set(u, f, v, rim ? along(BEAM, v == v0 || v == v1 ? E : S) : PLANK);
            this.s.box(u, f + 1, v, u, f + 11, v, AIR);
            if ((u - u0) % 5 != 0 && (v - v0) % 5 == 0) {
               this.s.set(u, f - 1, v, along(LOG, E));
            }
         }
      }
      // the walls: u 2..10, v -19..-13; the porch is before them
      int a0 = 2, a1 = 10, b0 = -19, b1 = -13;
      for (int u = a0; u <= a1; u++) {
         for (int v = b0; v <= b1; v++) {
            boolean eu = u == a0 || u == a1, ev = v == b0 || v == b1;
            if (!eu && !ev) {
               this.s.set(u, f, v, (u + v) % 2 == 0 ? PLANK : DARK);
               continue;
            }
            boolean post = eu && ev || ev && u == 6 && v == b0 || eu && v == -16;
            for (int y = 1; y <= 4; y++) {
               BlockState wall = post ? BEAM : y == 1 ? SAWN : y == 4 ? along(BEAM, ev ? E : S) : PLANK;
               boolean window = y == 2 || y == 3;
               if (window && !post && (ev && (u == 4 || u == 8 || v == b0 && (u == 3 || u == 9)) || eu && (v == -18 || v == -17 || v == -15 || v == -14))) {
                  wall = GLASS;
               }
               this.s.set(u, f + y, v, wall);
            }
         }
      }
      this.s.box(6, f + 1, b1, 6, f + 3, b1, AIR);
      this.s.set(6, f + 3, b1, AIR);
      this.s.set(5, f + 3, b1 + 1, hanging());
      this.s.set(7, f + 3, b1 + 1, hanging());
      for (int u = 5; u <= 7; u += 2) {
         this.s.set(u, f + 4, b1 + 1, PLANK);
      }
      this.roof(1, 11, -20, -12, f + 5, E);
      // a chimney of slate
      this.s.box(9, f + 1, -18, 9, f + 11, -18, Blocks.DEEPSLATE_BRICKS.defaultBlockState());
      this.s.set(9, f + 12, -18, COBBLE_WALL);
      this.s.set(8, f + 1, -18, Blocks.CAMPFIRE.defaultBlockState().setValue(BlockStateProperties.LIT, true).setValue(BlockStateProperties.SIGNAL_FIRE, false));
      // inside: the ledger on its desk, shelves of older ones, a small scale, his chair
      this.s.set(6, f + 1, -17, facing(Blocks.LECTERN, S));
      this.s.box(4, f + 1, -18, 7, f + 2, -18, Blocks.BOOKSHELF.defaultBlockState());
      this.s.set(5, f + 1, -18, facing(Blocks.CHISELED_BOOKSHELF, S));
      this.s.set(3, f + 1, -18, BARREL);
      this.s.set(3, f + 2, -18, BARREL);
      this.s.set(3, f + 1, -17, top(PSLAB));
      this.s.set(3, f + 1, -16, top(PSLAB));
      this.s.set(3, f + 2, -16, Blocks.LANTERN);
      this.s.set(3, f + 2, -17, Blocks.HEAVY_CORE);
      this.s.set(4, f + 1, -16, stair(PSTAIR, E));
      this.s.set(9, f + 1, -14, Blocks.DECORATED_POT);
      this.s.set(3, f + 1, -14, BARREL);
      this.s.set(9, f + 1, -15, facing(Blocks.CHEST, O));
      this.s.set(6, f + 5, -16, along(BEAM, E));
      this.hangLamp(6, f + 4, -16, 1);
      for (int u = 5; u <= 7; u++) {
         for (int v = -16; v <= -14; v++) {
            this.s.put(u, f + 1, v, u == 6 && v == -16 ? AIR : Blocks.GRAY_CARPET.defaultBlockState());
         }
      }
      // the porch rail, and the steps down to the yard
      for (int u = u0; u <= u1; u++) {
         boolean gap = u >= 5 && u <= 7;
         if (!gap && u != u1) {
            this.s.set(u, f + 1, v1, DFENCE);
         }
      }
      for (int v = v0; v < v1; v++) {
         if (v < -12) {
            this.s.set(u1, f + 1, v, DFENCE);
            this.s.set(u0, f + 1, v, DFENCE);
         }
      }
      for (int u = u0; u <= u1; u++) {
         this.s.set(u, f + 1, v0, DFENCE);
      }
      for (int u = 5; u <= 7; u++) {
         for (int i = 0; i < 4; i++) {
            this.s.set(u, f - i, v1 + 1 + i, stair(PSTAIR, N));
            this.s.set(u, f - i - 1, v1 + 1 + i, i == 3 ? SAWN : along(BEAM, E));
         }
         this.s.set(u, 0, -5, SAWN);
         this.s.set(u, 0, -6, SAWN);
      }
      // the western way: along to the crane's pier
      for (int u = -6; u <= 0; u++) {
         for (int v = -12; v <= -11; v++) {
            this.s.set(u, f, v, top(PSLAB));
            this.s.set(u, f + 1, v, AIR);
         }
         this.s.set(u, f + 1, -12, u % 3 == 0 ? FENCE : AIR);
      }
      this.post(-5, f - 1, -11, BARK);
      this.post(-5, f - 1, -12, BARK);
      for (int i = 0; i < 3; i++) {
         for (int v = -12; v <= -11; v++) {
            this.s.set(-7 - i, f - i, v, stair(PSTAIR, E));
         }
      }
      this.s.set(-10, 1, -12, SAWN);
      this.s.set(-10, 1, -11, SAWN);
      this.s.set(-10, 0, -12, COBBLE);
      this.s.set(-10, 0, -11, COBBLE);
      // a ladder out of the water at the eastern corner
      for (int y = -1; y <= f; y++) {
         this.s.set(u1 + 1, y, v1, ladder(E).setValue(BlockStateProperties.WATERLOGGED, y <= 0));
      }
      for (int y = 1; y <= 3; y++) {
         this.s.set(u1 + 1, f + y, v1, AIR);
      }
   }

   // ---------------------------------------------------------------- sheds

   private void shed() {
      int u0 = 30, u1 = 36, v0 = -14, v1 = -2, f = 14;
      for (int u = u0; u <= u1; u++) {
         for (int v = v0; v <= v1; v++) {
            this.s.set(u, f, v, chance(u, f, v, 91) < 0.4 ? TollPitShape.TUFF : COBBLE);
            this.s.box(u, f + 1, v, u, f + 7, v, AIR);
            int roof = f + 5 + (u - u0) / 3;
            this.s.set(u, roof, v, (u - u0) % 3 == 0 ? SLATE_SLAB : top(SLATE_SLAB));
            if (v == v0 || v == v1 || v == -8) {
               this.s.set(u, roof - 1, v, along(BEAM, E));
            }
            boolean frame = (v == v0 || v == v1 || v == -8) && (u == u0 || u == u1);
            if (frame) {
               this.s.box(u, f + 1, v, u, roof - 1, v, LOG);
            } else if (v == v0 && u > u0) {
               this.s.box(u, f + 1, v, u, roof - 2, v, PLANK);
            }
         }
      }
      for (int v = v0 + 1; v < v1; v++) {
         this.s.set(u0, f + 4, v, v == -8 ? LOG : top(PSLAB));
      }
      // the sorting table, slate by sizes along it, and where the hands sit
      for (int v = -12; v <= -6; v++) {
         if (v != -8) {
            this.s.set(32, f + 1, v, top(PSLAB));
            double c = chance(0, 0, v, 92);
            this.s.set(32, f + 2, v, c < 0.4 ? SLATE_SLAB : c < 0.6 ? SAWN_SLAB : AIR);
         }
      }
      this.hangLamp(33, f + 5, -11, 1);
      this.hangLamp(33, f + 5, -4, 1);
      for (int v : new int[] {-13, -12}) {
         this.s.box(35, f + 1, v, 36, f + 2, v, SLATE);
      }
      this.s.set(35, f + 1, -6, BARREL);
      this.s.set(36, f + 1, -6, BARREL);
   }

   private void bunks() {
      int u0 = 0, u1 = 15, v0 = -40, v1 = -36, f = 21;
      for (int u = u0; u <= u1; u++) {
         for (int v = v0; v <= v1; v++) {
            this.s.set(u, f, v, v == v1 ? COBBLE : PLANK);
            this.s.box(u, f + 1, v, u, f + 7, v, AIR);
            int roof = f + 5 - (v - v0) / 2;
            this.s.set(u, roof, v, (v - v0) % 2 == 0 ? top(SLATE_SLAB) : SLATE_SLAB);
            if (u % 5 == 0) {
               this.s.box(u, f + 1, v, u, v == v0 || v == v1 ? roof - 1 : f, v, LOG);
               this.s.set(u, f, v, COBBLE);
            }
            if (v == v0 && u % 5 != 0) {
               this.s.box(u, f + 1, v, u, f + 3, v, chance(u, 0, v, 93) < 0.5 ? PLANK : DARK);
            }
         }
         // straw to lie on, two rows high, a blanket here and there
         if (u % 5 != 0) {
            this.s.set(u, f + 1, v0 + 1, HAY);
            double c = chance(u, 0, 0, 94);
            this.s.set(u, f + 2, v0 + 1, c < 0.3 ? Blocks.BROWN_CARPET.defaultBlockState() : c < 0.5 ? Blocks.GRAY_CARPET.defaultBlockState() : AIR);
         }
      }
      this.s.set(4, f + 1, -35, Blocks.CAMPFIRE);
      this.s.set(6, f + 1, -35, along(LOG, S));
      this.s.set(13, f + 1, -37, Blocks.CAULDRON);
      this.s.set(14, f + 1, -37, BARREL);
   }

   /** Where the overseer stands and whistles: a boarded stage out over the benches, seen from everywhere. */
   private void pulpit() {
      int f = 24;
      for (int u = 34; u <= 39; u++) {
         for (int v = 11; v <= 16; v++) {
            this.s.set(u, f, v, u == 34 || u == 39 ? along(BEAM, S) : PLANK);
            this.s.box(u, f + 1, v, u, f + 5, v, AIR);
            if ((u == 34 || u == 39 || v == 11 || v == 16) && !(u == 39 && v == 12)) {
               this.s.set(u, f + 1, v, u == 34 ? board(O) : FENCE);
            }
         }
      }
      for (int u : new int[] {34, 39}) {
         for (int v : new int[] {11, 16}) {
            this.post(u, f - 1, v, LOG);
            this.s.box(u, f + 1, v, u, f + 4, v, LOG);
         }
      }
      this.roof(33, 40, 10, 17, f + 5, S);
      for (int i = 0; i < 3; i++) {
         this.s.set(40 + i, f - i, 12, stair(PSTAIR, O));
         this.s.box(40 + i, f - i + 1, 12, 40 + i, f + 3, 12, AIR);
         if (i < 2) {
            this.s.set(40 + i, f - i - 1, 12, PLANK);
         }
      }
      this.s.set(35, f + 4, 11, along(BEAM, E));
      this.hangLamp(35, f + 3, 11, 0);
   }

   /** A small crane on a bench's edge. */
   private void derrick(int u, int v, int f, Direction out, int reach) {
      for (int h = f + 1; h <= f + 8; h++) {
         this.s.set(u, h, v, LOG);
      }
      for (Direction way : Direction.Plane.HORIZONTAL) {
         if (way != out) {
            this.s.put(u + way.getStepX(), f + 1, v + way.getStepZ(), stair(PSTAIR, way.getOpposite()));
         }
      }
      for (int i = -2; i <= reach; i++) {
         this.s.set(u + out.getStepX() * i, f + 9, v + out.getStepZ() * i, along(BEAM, out));
      }
      this.s.set(u + out.getStepX(), f + 8, v + out.getStepZ(), under(PSTAIR, out.getOpposite()));
      this.s.set(u - out.getStepX() * 2, f + 8, v - out.getStepZ() * 2, COBBLE);
      int x = u + out.getStepX() * reach, z = v + out.getStepZ() * reach;
      for (int h = f + 8; h >= f + 3; h--) {
         this.s.set(x, h, z, CHAIN);
      }
      this.s.set(x, f + 2, z, Blocks.DEEPSLATE_TILE_WALL);
      this.s.set(x, f + 1, z, SLATE);
   }

   // ---------------------------------------------------------------- what lies about; the cover

   /** Places to crouch behind something while the guards change: u, v. Each has a stack or a cart beside it. */
   static final int[][] HIDES = {{-16, 44, 90}, {-27, 39, 90}, {-42, 17, 160}, {-33, 2, 180}, {-31, -11, 180}, {-18, -30, -90}, {11, -28, -90}, {21, -24, -45}, {29, 0, 0}, {21, 6, 0}, {14, 27, 90}, {-17, 24, 90}, {-22, 2, 180}, {-14, -5, -90},
      {9, 51, 180}, {25, 37, 90}, {2, 37, -90}, {42, 11, 180}, {43, -20, 0}, {26, 43, 90}};

   private void stacks() {
      int[][] them = {
         // topmost bench
         {-18, 42, 3, 1, 2}, {-17, 43, 1, 1, 2}, {-28, 37, 1, 3, 2}, {-26, 37, 1, 1, 2}, {-43, 14, 1, 2, 2}, {24, 42, 2, 3, 2}, {34, 33, 3, 1, 3}, {43, 10, 2, 4, 2}, {44, -20, 2, 2, 2},
         // third
         {-34, 3, 3, 1, 2}, {-32, 1, 1, 1, 2}, {-32, -9, 2, 1, 2}, {-29, -11, 1, 2, 2}, {-22, -33, 2, 2, 2}, {18, -38, 4, 2, 2}, {39, 14, 1, 4, 2}, {22, 37, 3, 2, 2}, {3, 37, 1, 2, 2}, {8, 52, 3, 1, 2},
         // second
         {-16, -28, 2, 1, 2}, {8, -27, 2, 1, 2}, {12, -27, 2, 1, 2}, {22, -22, 1, 2, 2}, {19, -23, 2, 1, 2}, {30, 2, 2, 1, 2}, {31, 8, 2, 3, 3}, {-20, 34, 4, 1, 2}, {-8, 32, 1, 3, 2},
         // first
         {20, 8, 2, 1, 2}, {22, 4, 1, 2, 2}, {13, 25, 3, 1, 2}, {15, 27, 1, 1, 2}, {-16, 22, 1, 3, 2}, {-19, 25, 2, 1, 2},
         // the yard
         {-21, 4, 3, 1, 2}, {-20, 2, 1, 2, 2}, {-15, -3, 2, 1, 2}, {-18, 9, 2, 3, 3}, {14, 0, 3, 2, 2}, {15, 11, 2, 3, 3}, {-15, 13, 3, 2, 2}, {17, -4, 1, 2, 1}};
      for (int[] one : them) {
         this.stack(one[0], one[1], one[2], one[3], one[4]);
      }
      this.cart(-26, 42, O, true);
      this.cart(-41, -14, N, true);
      this.cart(8, -30, E, true);
      this.cart(30, 12, S, true);
      this.cart(18, 19, O, true);
      this.cart(-16, 5, N, false);
      this.cart(19, 55, N, false);
   }

   private void tools() {
      // where the next blocks are being cut: a row of wedges, a saw frame, a bench with a vice
      for (int[] at : new int[][] {{-35, -5}, {20, -29}, {-6, -42}, {40, 24}, {18, 6}}) {
         int u = at[0], v = at[1], h = this.s.top(u, v);
         if (!this.s.open(u, h + 1, v) || this.s.wet[u + R][v + R]) {
            continue;
         }
         this.s.set(u, h + 1, v, Blocks.STONECUTTER);
         this.s.put(u + 1, h + 1, v, SAWN);
         this.s.put(u + 1, h + 2, v, SAWN_SLAB);
         this.s.put(u, h + 1, v + 1, facing(Blocks.GRINDSTONE, E).setValue(BlockStateProperties.ATTACH_FACE, net.minecraft.world.level.block.state.properties.AttachFace.FLOOR));
      }
      // an awning of old sailcloth over the smiths' things on the topmost bench
      int h = 28;
      for (int u = 26; u <= 31; u++) {
         for (int v = 38; v <= 41; v++) {
            if (this.s.top(u, v) == h) {
               this.s.put(u, h + 4 - (v == 38 ? 1 : 0), v, SAIL);
               if ((u == 26 || u == 31) && (v == 38 || v == 41)) {
                  this.s.box(u, h + 1, v, u, h + (v == 38 ? 2 : 3), v, FENCE);
               }
            }
         }
      }
   }

   static Block lid() {
      return Blocks.SPRUCE_TRAPDOOR;
   }
}
