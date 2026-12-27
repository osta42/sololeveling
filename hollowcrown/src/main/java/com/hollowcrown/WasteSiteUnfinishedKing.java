package com.hollowcrown;

import java.util.List;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Unfinished King (docs/overhaul/WASTELAND.md, section 6): the statue for a tomb, brought in pieces and laid down in order from the head in
 * the west to the feet on their plinth in the east, on the timbers they came on. One goes in where the neck was to be joined and climbs to the eyes.
 * The plate on the plinth is blank.
 */
final class WasteSiteUnfinishedKing extends WasteSite {
   private static final Direction N = Direction.NORTH, E = Direction.EAST, S = Direction.SOUTH, W = Direction.WEST;
   private static final Direction.Axis X = Direction.Axis.X, Y = Direction.Axis.Y, Z = Direction.Axis.Z;
   private static final int HEAD_X = -33, HEAD_Z = -2, HAND_X = -9, HAND_Z = 24;

   WasteSiteUnfinishedKing() {
      super("unfinished-king");
   }

   @Override
   Waste.Rank rank() {
      return Waste.Rank.MAJOR;
   }

   /** Low dunes that run between the pieces. */
   @Override
   double ground(double dx, double dz, double land) {
      double roll = 1.5 * Math.sin(dx * 0.085 + dz * 0.05) * Math.sin(dz * 0.09 - 0.6) * Terrain.smooth(6, 16, Math.hypot(dx - HEAD_X, dz - HEAD_Z));
      double s = Terrain.smooth(40, this.reach + 26, Math.hypot(dx, dz));
      return (Math.floor(this.middle()) + 0.5 + roll) * (1 - s) + land * s;
   }

   @Override
   List<Guards> companies() {
      WasteHostiles.Who stone = WasteHostiles.who(WasteHostiles.LM + "dune_sentinel", EntityType.VINDICATOR);
      return List.of(new Guards(false, stone, stone, stone));
   }

   @Override
   void build(WasteKit k) {
      this.track(k);
      this.plinth(k);
      this.robe(k, 25, -5, 14, 7.6, 11);
      this.robe(k, 9, 3, -9, 7.2, 12);
      this.torso(k, -9, -5);
      this.arm(k);
      this.head(k);
      this.works(k);
      k.guard(0, HEAD_X + 4, k.g(HEAD_X + 4, 12) + 1, 12);
      k.guard(0, 2, k.g(2, -14) + 1, -14);
      k.guard(0, 17, k.g(17, 12) + 1, 12);
      k.drifts(0.7);
   }

   // ---------------------------------------------------------------- carving

   /** A shape in its own frame: a to its left, b along it, c out of its front. */
   private interface Shape {
      BlockState at(double a, double b, double c, int x, int y, int z);
   }

   /** Carves a shape whose frame stands at a point with three axes; every block asks where it lies in it. */
   private void carve(WasteKit k, double px, double py, double pz, double[] a, double[] b, double[] c, int r, Shape shape) {
      for (int x = (int) px - r; x <= px + r; x++) {
         for (int z = (int) pz - r; z <= pz + r; z++) {
            int lowest = Integer.MAX_VALUE;
            for (int y = (int) py - r; y <= py + r; y++) {
               double dx = x - px, dy = y - py, dz = z - pz;
               BlockState s = shape.at(dx * a[0] + dy * a[1] + dz * a[2], dx * b[0] + dy * b[1] + dz * b[2], dx * c[0] + dy * c[1] + dz * c[2], x, y, z);
               if (s != null && y >= k.g(x, z) - 3) {
                  k.set(x, y, z, s);
                  lowest = s.isAir() ? lowest : Math.min(lowest, y);
               }
            }
            // ash has filled what little was open below
            if (lowest != Integer.MAX_VALUE && lowest > k.g(x, z) + 1 && lowest <= k.g(x, z) + 2) {
               k.set(x, k.g(x, z) + 1, z, Blocks.LIGHT_GRAY_CONCRETE_POWDER);
            }
         }
      }
   }

   private static double[] unit(double x, double y, double z) {
      double l = Math.sqrt(x * x + y * y + z * z);
      return new double[] {x / l, y / l, z / l};
   }

   private static double[] cross(double[] a, double[] b) {
      return new double[] {a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0]};
   }

   private static WasteKit.Stuff marble(WasteKit k) {
      return k.worn(Blocks.CALCITE, Blocks.CALCITE, Blocks.CALCITE, Blocks.CALCITE, Blocks.DIORITE);
   }

   /** The finer stone of edges and folds. */
   private static BlockState fine(WasteKit k, int x, int y, int z) {
      return Blocks.SMOOTH_QUARTZ.defaultBlockState();
   }

   // ---------------------------------------------------------------- the head

   private void head(WasteKit k) {
      WasteKit.Stuff stone = marble(k);
      int g = k.g(HEAD_X, HEAD_Z);
      // it looks south, stood up by the masons to work on his face; drawn small and carved a fifth larger
      double big = 1.2;
      this.carve(k, HEAD_X, g, HEAD_Z, new double[] {-1 / big, 0, 0}, new double[] {0, 1 / big, 0}, new double[] {0, 0, 1 / big}, 28, (u, v, w, x, y, z) -> {
         double m = Math.abs(u);
         boolean hair = false; // rough stone, with the furrows between the locks darker
         // the skull, drawn in towards the chin
         double jaw = v < 8 ? 0.80 + 0.20 * Math.max(0, v + 1) / 9 : 1;
         double skull = Math.pow(m / (7.6 * jaw), 2.6) + Math.pow(Math.abs(v - 8.5) / 10.2, 3.2) + Math.pow(Math.abs(w) / (w > 0 ? 7.2 * (0.9 + 0.1 * jaw) : 8.0), 2.4);
         boolean solid = skull <= 1;
         boolean edge = false;
         // hair in long locks behind the ears, down to the neck
         if (w < 2.5 && v > -1.5 && v < 15 && Math.pow(m / 8.9, 2.6) + Math.pow(Math.abs(w + 0.5) / 9.2, 2.6) <= 1) {
            double lock = Math.sin(Math.atan2(u, w) * 11);
            solid = lock > -0.35 || Math.pow(m / 8.2, 2.6) + Math.pow(Math.abs(w + 0.5) / 8.5, 2.6) <= 1;
            hair = true;
            edge = lock <= -0.35;
         }
         // the smile: one row open, its corners up
         double smile = 4.6 + 0.13 * m * m;
         // the beard, cut square, in ropes
         if (v > -2.5 && v < smile - 0.4 && m < 5.9 && w > 2 && w < 9.0 - 0.09 * m * m) {
            boolean rope = Math.floorMod(Math.round(u * big), 3) == 0;
            solid = !rope || w < 8.2 - 0.09 * m * m;
            hair = true;
            edge = rope;
         }
         if (v > smile + 0.4 && v < smile + 1.7 && m < 4.9 && w > 4 && w < 8.9 - 0.07 * m * m) {
            solid = true;
            hair = true;
         }
         // the nose
         if (m < 1.55 && v > 6.6 && v < 12.6 && w > 5 && w < 7.0 + (12.8 - v) * 0.52) {
            solid = true;
            hair = false;
         }
         // cheeks and brows
         if (Math.hypot(m - 4.1, v - 8.0) < 1.9 && w > 4 && w < 7.0) {
            solid = true;
         }
         if (m > 1.0 && m < 6.2 && Math.abs(v - (12.9 - 0.10 * (m - 3.2) * (m - 3.2))) < 0.55 && w > 4 && w < 8.3 - 0.06 * m * m) {
            solid = true;
            hair = true;
         }
         // ears
         if (m > 6.8 && m < 8.7 && v > 7.6 && v < 11.4 && w > -0.6 && w < 1.7) {
            solid = true;
            hair = false;
         }
         // the crown: a band, and eight points that were never set, with the gold let in for them
         double r = Math.hypot(u / 8.7, w / 9.0), turn = (Math.toDegrees(Math.atan2(u, w)) + 360) % 45;
         if (v >= 14 && v < 17.4 && r <= 1 && r > 0.82) {
            solid = true;
            hair = v >= 15 && v <= 16.4;
            edge = false;
            if (v >= 15 && v <= 16.4 && Math.abs(turn - 22.5) < 6 && r > 0.93) {
               return Blocks.CHISELED_QUARTZ_BLOCK.defaultBlockState();
            }
         }
         double tall = 17.4 + (3.9 + 1.2 * Math.sin(Math.round(Math.atan2(u, w) * 4 / Math.PI) * 2.3));
         if (v >= 17.4 && v < tall && r <= 1 && r > 0.80 && (turn < 7.5 || turn > 37.5)) {
            return v > tall - 1.1 ? Blocks.GOLD_BLOCK.defaultBlockState() : fine(k, x, y, z);
         }
         // the eyes, open: almonds, with laughing corners
         if (m > 1.7 && m < 5.3 && w > 2 && v > 9.5 + 0.25 * Math.abs(m - 3.3) && v < 12.1 - 0.35 * Math.abs(m - 3.3)) {
            return w > 7.6 ? null : WasteKit.AIR;
         }
         if (!solid) {
            return null;
         }
         // hollow, as the masons made him, or he could not have been moved
         boolean room = Math.pow(m / 5.8, 2.8) + Math.pow(Math.abs(w + 0.3) / 5.7, 2.8) <= 1 && v > -4 && v < 15.6;
         if (room) {
            return WasteKit.AIR;
         }
         // the slit of the smile lets light in
         if (Math.abs(v - smile) <= 0.42 && m < 4.2 && w > 3) {
            return WasteKit.AIR;
         }
         return !hair ? fine(k, x, y, z) : edge ? Blocks.DIORITE.defaultBlockState() : Blocks.CALCITE.defaultBlockState();
      });
      this.inside(k, g);
   }

   /** Masons' floors in the hollow: the neck, the mouth, the eyes; a post with a ladder through all three. */
   private void inside(WasteKit k, int g) {
      int[] floors = {g - 1, g + 4, g + 10};
      for (int i = 0; i < 3; i++) {
         for (int x = -7; x <= 7; x++) {
            for (int z = -7; z <= 7; z++) {
               int wx = HEAD_X + x, wz = HEAD_Z + z;
               if (Math.hypot(x, z) < 6.9 && (i == 0 ? Math.hypot(x, z) < 6.2 : !k.solid(wx, floors[i], wz))) {
                  k.set(wx, floors[i], wz, i == 0 ? k.worn(Blocks.TUFF, Blocks.ANDESITE, Blocks.CALCITE).at(wx, g - 1, wz) : k.worn(Blocks.SPRUCE_PLANKS, Blocks.SPRUCE_PLANKS, Blocks.DARK_OAK_PLANKS).at(wx, floors[i], wz));
               }
               if (i == 0 && Math.hypot(x, z) < 6.2) {
                  k.clear(wx, wz, g, g + 1);
                  for (int y = g - 5; y < g - 1; y++) {
                     k.set(wx, y, wz, Blocks.TUFF);
                  }
               }
               if (Math.hypot(x, z) < 7.6) {
                  k.keep(wx, wz);
               }
            }
         }
      }
      for (int y = g; y <= g + 16; y++) {
         k.set(HEAD_X, y, HEAD_Z - 2, WasteKit.log(Blocks.STRIPPED_SPRUCE_LOG, Y));
         if (y <= g + 10) {
            k.set(HEAD_X + 1, y, HEAD_Z - 2, WasteKit.ladder(E));
         }
      }
      // in at the back, where the neck was to be joined
      for (int z = HEAD_Z - 15; z <= HEAD_Z - 6; z++) {
         for (int x = HEAD_X - 1; x <= HEAD_X + 1; x++) {
            int up = x == HEAD_X ? 3 : 2;
            for (int y = g + 1; y <= g + up; y++) {
               k.set(x, y, z, WasteKit.AIR);
            }
            if (z > HEAD_Z - 13) {
               k.foot(x, z, g, k.worn(Blocks.TUFF, Blocks.GRAVEL, Blocks.CALCITE));
            }
            k.keep(x, z);
         }
      }
      // mouth: a sheet between his teeth, a stool, a candle
      int m = g + 4;
      k.set(HEAD_X, m + 1, HEAD_Z + 4, Blocks.LECTERN.defaultBlockState().setValue(LecternBlock.FACING, N));
      k.set(HEAD_X - 2, m + 1, HEAD_Z + 2, WasteKit.stair(Blocks.SPRUCE_STAIRS, S));
      k.set(HEAD_X + 3, m + 1, HEAD_Z + 2, Blocks.BARREL);
      k.set(HEAD_X + 3, m + 2, HEAD_Z + 2, Blocks.CANDLE.defaultBlockState().setValue(CandleBlock.CANDLES, 2).setValue(CandleBlock.LIT, true));
      k.set(HEAD_X - 3, m + 1, HEAD_Z - 1, Blocks.STONECUTTER);
      // eyes: where a boy sat when it rained
      int e = g + 10;
      k.set(HEAD_X - 4, e + 1, HEAD_Z + 4, Blocks.GRAY_CARPET);
      k.set(HEAD_X - 3, e + 1, HEAD_Z + 4, Blocks.GRAY_CARPET);
      k.set(HEAD_X, e + 1, HEAD_Z + 5, Blocks.CANDLE.defaultBlockState().setValue(CandleBlock.CANDLES, 1).setValue(CandleBlock.LIT, true));
      k.chest(HEAD_X - 3, e + 1, HEAD_Z - 2, E, "hall");
      k.set(HEAD_X + 2, g + 9, HEAD_Z, hung(true));
   }

   private static BlockState hung(boolean lit) {
      return (lit ? Blocks.LANTERN : Blocks.SOUL_LANTERN).defaultBlockState().setValue(LanternBlock.HANGING, true);
   }

   // ---------------------------------------------------------------- the body

   /** The breast, on its back: shoulders to the west, a cloak clasped on it, a chain of office, folds down to the belt. */
   private void torso(WasteKit k, int cx, int cz) {
      WasteKit.Stuff stone = marble(k);
      int g = k.g(cx, cz);
      double[] b = unit(-1, 0.05, 0.10), c = unit(0.05, 1, 0.06), a = cross(b, c);
      a = unit(a[0], a[1], a[2]);
      c = cross(a, b);
      this.carve(k, cx, g + 3.0, cz, a, b, c, 18, (u, v, w, x, y, z) -> {
         double m = Math.abs(u), wide = v > 4 ? 10.5 - 0.22 * (v - 4) * (v - 4) * 0.5 : 8.6 + 0.12 * (v + 11);
         if (v < -11 + 1.2 * Math.sin(u * 0.9) || v > 10.5) {
            return null;
         }
         double body = Math.pow(m / wide, 2.8) + Math.pow(Math.abs(w) / (6.2 + 0.10 * v), 2.8);
         // folds of the robe, deeper towards the belt
         double fold = v < 3 ? 0.10 * Math.sin(u * 1.75) : 0;
         // the socket of the neck
         if (v > 7.5 && Math.hypot(u, w) < 3.6) {
            return v > 9.8 || w > 0 ? WasteKit.AIR : stone.at(x, y, z);
         }
         if (body > 1 + fold) {
            // the cloak's edges on both sides
            if (m > 4.6 && m < 6.6 && w > 0 && body < 1.42 && v > -8) {
               return fine(k, x, y, z);
            }
            // the chain
            double chain = v - (8.0 - 0.17 * (36 - m * m) * 0.75);
            if (w > 3 && body < 1.45 && Math.abs(chain) < 0.8 && m < 6.2) {
               return Math.round(u) % 2 == 0 ? Blocks.CHISELED_QUARTZ_BLOCK.defaultBlockState() : Blocks.SMOOTH_STONE.defaultBlockState();
            }
            return null;
         }
         if (v < -7.6 && v > -9.8 && body > 0.72) {
            return Blocks.SMOOTH_STONE.defaultBlockState(); // the belt
         }
         return fold < -0.07 && w > 0 ? Blocks.DIORITE.defaultBlockState() : stone.at(x, y, z);
      });
      this.cradle(k, cx - 7, cz, 11, true);
      this.cradle(k, cx + 6, cz, 11, true);
   }

   /** A drum of the long robe, lying: deep flutes, one end dressed flat with a square hole for the dowel. */
   private void robe(WasteKit k, int cx, int cz, double turn, double r, int length) {
      WasteKit.Stuff stone = marble(k);
      int g = k.g(cx, cz);
      double t = Math.toRadians(turn);
      double[] b = {Math.cos(t), 0, Math.sin(t)}, c = {0, 1, 0}, a = cross(b, c);
      double half = length / 2.0;
      this.carve(k, cx, g + r - 1.6, cz, a, b, c, (int) (r + length), (u, v, w, x, y, z) -> {
         double d = Math.hypot(u, w), flute = Math.cos(Math.atan2(u, w) * 12), out = r + 0.55 * flute;
         if (Math.abs(v) > half || d > out) {
            return null;
         }
         if (v > half - 2.5 && Math.abs(u) < 1.5 && Math.abs(w) < 1.5) {
            return WasteKit.AIR;
         }
         if (v < -half + 1.6 * k.noise(x * 1.3 + y, z * 1.3 - y, 3, 41) + 0.6) {
            return null; // the unfinished end is rough
         }
         return d > out - 1.4 && flute < -0.5 ? Blocks.DIORITE.defaultBlockState() : stone.at(x, y, z);
      });
      this.cradle(k, cx - 3, cz, (int) r + 2, true);
      this.cradle(k, cx + 3, cz, (int) r + 2, true);
   }

   /** Two baulks and wedges that keep a piece from rolling. */
   private void cradle(WasteKit k, int cx, int cz, int half, boolean across) {
      for (int side = -1; side <= 1; side += 2) {
         for (int i = 0; i < 4; i++) {
            int o = side * (half - 2 + i), x = across ? cx : cx + o, z = across ? cz + o : cz, y = k.g(x, z) + 1;
            if (!k.solid(x, y, z)) {
               k.set(x, y, z, WasteKit.log(Blocks.STRIPPED_DARK_OAK_LOG, across ? Z : X));
               if (i == 1) {
                  k.set(x, y + 1, z, WasteKit.stair(Blocks.DARK_OAK_STAIRS, across ? side > 0 ? N : S : side > 0 ? W : E));
               }
            }
         }
      }
   }

   /** The right arm, apart: a sleeve, and the hand open on its back with the fingers a little bent. */
   private void arm(WasteKit k) {
      WasteKit.Stuff stone = marble(k);
      int g = k.g(HAND_X, HAND_Z);
      double[] b = unit(-1, 0.0, 0.18), c = {0, 1, 0}, a = cross(b, c);
      // the sleeve, wide at its mouth
      this.carve(k, HAND_X + 14, g + 2.6, HAND_Z - 2.5, a, b, c, 14, (u, v, w, x, y, z) -> {
         double out = 3.9 + 0.13 * (v + 8) + 0.35 * Math.cos(Math.atan2(u, w) * 9), d = Math.hypot(u, w);
         if (v < -8 + 1.5 * k.noise(x * 1.5, z * 1.5 + y, 3, 43) || v > 7.5 || d > out) {
            return null;
         }
         if (v > 5 && d < out - 1.5) {
            return d < 2.9 ? stone.at(x, y, z) : WasteKit.AIR;
         }
         return v > 6.2 ? fine(k, x, y, z) : stone.at(x, y, z);
      });
      // wrist and palm
      this.carve(k, HAND_X, g + 1.4, HAND_Z, a, b, c, 13, (u, v, w, x, y, z) -> {
         if (v < -8 || v > 6) {
            return null;
         }
         double wide = v < -4 ? 2.7 : 2.7 + 2.2 * Terrain.smooth(-4, 0, v);
         double deep = v < -4 ? 2.5 : 1.9;
         double hollow = v > -2 && w > 0 ? 0.9 * Math.max(0, 1 - Math.hypot(u / 3.8, (v - 1.5) / 4.2)) : 0;
         return Math.pow(Math.abs(u) / wide, 3) + Math.pow(Math.abs(w) / (deep - hollow), 3) <= 1 ? fine(k, x, y, z) : null;
      });
      double[][] fingers = {{-3.9, 5.2, 0.86}, {-1.4, 6.8, 1.0}, {1.3, 6.4, 0.95}, {3.8, 4.8, 0.8}};
      for (double[] finger : fingers) {
         for (double s = 0; s <= 1; s += 0.03) {
            double along = 5 + finger[1] * Math.sin(s * 1.35), up = 1.0 + finger[1] * 0.85 * (1 - Math.cos(s * 1.55)), thick = 1.35 - 0.3 * s;
            this.ball(k, HAND_X, g + 1.4, HAND_Z, a, b, c, finger[0] * (1 + 0.06 * s), along, up, thick, WasteKit.of(Blocks.SMOOTH_QUARTZ), s > 0.93);
         }
      }
      for (double s = 0; s <= 1; s += 0.04) {
         this.ball(k, HAND_X, g + 1.4, HAND_Z, a, b, c, 4.4 + 3.2 * Math.sin(s * 1.4), -1.5 + 4.6 * s, 0.4 + 3.0 * s * s, 1.45 - 0.25 * s, WasteKit.of(Blocks.SMOOTH_QUARTZ), s > 0.92);
      }
      int px = (int) Math.round(HAND_X - 1.5), pz = HAND_Z, y = g + 8;
      while (!k.solid(px, y - 1, pz)) {
         y--;
      }
      k.chest(px, y, pz, E, "ruin");
      // a block to step up by
      int sx = px + 1, sz = pz - 6;
      k.foot(sx, sz, k.g(sx, sz) + 1, stone);
      k.foot(sx, sz + 1, k.g(sx, sz + 1) + 2, stone);
   }

   private void ball(WasteKit k, double px, double py, double pz, double[] a, double[] b, double[] c, double u, double v, double w, double r, WasteKit.Stuff stone, boolean nail) {
      double x = px + a[0] * u + b[0] * v + c[0] * w, y = py + a[1] * u + b[1] * v + c[1] * w, z = pz + a[2] * u + b[2] * v + c[2] * w;
      for (int i = (int) Math.floor(x - r); i <= x + r; i++) {
         for (int j = (int) Math.floor(y - r); j <= y + r; j++) {
            for (int l = (int) Math.floor(z - r); l <= z + r; l++) {
               if ((i - x) * (i - x) + (j - y) * (j - y) + (l - z) * (l - z) <= r * r) {
                  k.set(i, j, l, nail ? Blocks.CALCITE.defaultBlockState() : stone.at(i, j, l));
               }
            }
         }
      }
   }

   /** The plinth with both shoes and the hem on it. Its plate looks west, down the row of pieces; nobody has cut anything into it. */
   private void plinth(WasteKit k) {
      int cx = 40, g = k.g(cx, 0);
      WasteKit.Stuff base = k.worn(Blocks.SMOOTH_STONE, Blocks.SMOOTH_STONE, Blocks.STONE_BRICKS, Blocks.ANDESITE), stone = marble(k);
      for (int x = -6; x <= 6; x++) {
         for (int z = -9; z <= 9; z++) {
            int m = Math.max(Math.abs(x) + 3, Math.abs(z));
            k.foot(cx + x, z, g + 1, k.worn(Blocks.STONE_BRICKS, Blocks.CRACKED_STONE_BRICKS, Blocks.COBBLESTONE));
            if (m <= 8) {
               for (int h = 2; h <= 5; h++) {
                  k.set(cx + x, g + h, z, base);
               }
            }
            if (m == 8) {
               k.set(cx + x, g + 5, z, Blocks.POLISHED_DIORITE);
            }
         }
      }
      for (int z = -4; z <= 4; z++) {
         for (int h = 2; h <= 4; h++) {
            k.set(cx - 5, g + h, z, Math.abs(z) == 4 ? Blocks.SMOOTH_QUARTZ : Blocks.POLISHED_BLACKSTONE);
         }
      }
      double[] a = {0, 0, 1}, b = {0, 1, 0}, c = {-1, 0, 0};
      this.carve(k, cx + 1, g + 5, 0, a, b, c, 11, (u, v, w, x, y, z) -> {
         if (v < 0.5) {
            return null;
         }
         // shoes, toes to the west
         for (int side = -1; side <= 1; side += 2) {
            double e = Math.pow((u - side * 3.0) / 2.1, 2) + Math.pow((w - 2.2) / 4.4, 2) + Math.pow(v / 2.9, 2);
            if (e <= 1) {
               return fine(k, x, y, z);
            }
         }
         double d = Math.hypot(u / 1.25, (w + 1) * 1.15), flute = Math.cos(Math.atan2(u, w + 1) * 12);
         if (v < 6.5 + 1.6 * k.noise(x * 1.7, z * 1.7, 3, 47) && d < 5.0 + 0.4 * flute - 0.05 * v) {
            return flute < -0.5 ? Blocks.DIORITE.defaultBlockState() : stone.at(x, y, z);
         }
         return null;
      });
   }

   // ---------------------------------------------------------------- the masons' things

   /** The rollers they came in on, from the east. */
   private void track(WasteKit k) {
      for (int x = -40; x <= 46; x++) {
         for (int z = 9; z <= 12; z++) {
            int y = k.g(x, z);
            if (Math.hypot(x, z) > 48 || k.chance(x, 1, z) > 0.82) {
               continue;
            }
            k.set(x, y, z, k.worn(Blocks.GRAVEL, Blocks.TUFF, Blocks.CALCITE));
            k.keep(x, z);
         }
         if (Math.floorMod(x, 5) == 0 && Math.abs(x) < 40 && k.chance(x, 2, 0) < 0.6) {
            for (int z = 9; z <= 12; z++) {
               k.set(x, k.g(x, z), z, WasteKit.log(Blocks.STRIPPED_DARK_OAK_LOG, Z));
            }
         }
      }
   }

   private void works(WasteKit k) {
      // the crane by the head: two legs, a boom, a hook over the crown
      int cx = HEAD_X + 15, cz = HEAD_Z - 9, g = k.g(cx, cz);
      for (int side = -1; side <= 1; side += 2) {
         k.foot(cx + 1, cz + side * 4, k.g(cx + 1, cz + side * 4), WasteKit.of(Blocks.COBBLESTONE));
         k.beam(cx + 1, k.g(cx + 1, cz + side * 4), cz + side * 4, cx, g + 19, cz, Blocks.STRIPPED_DARK_OAK_LOG);
      }
      k.beam(cx + 9, k.g(cx + 9, cz - 2), cz - 2, cx, g + 19, cz, Blocks.STRIPPED_DARK_OAK_LOG);
      k.beam(cx, g + 19, cz, cx - 9, g + 27, cz + 5, Blocks.STRIPPED_SPRUCE_LOG);
      for (int y = g + 23; y <= g + 26; y++) {
         k.set(cx - 9, y, cz + 5, Blocks.CHAIN);
      }
      k.set(cx - 9, g + 22, cz + 5, WasteKit.log(Blocks.POLISHED_BASALT, X));
      // the drum the rope ran on
      for (int z = -2; z <= 2; z++) {
         k.set(cx + 3, k.g(cx + 3, cz) + 2, cz + z, Math.abs(z) == 2 ? Blocks.DARK_OAK_PLANKS.defaultBlockState() : WasteKit.log(Blocks.STRIPPED_SPRUCE_LOG, Z));
         if (Math.abs(z) == 2) {
            k.foot(cx + 3, cz + z, k.g(cx + 3, cz) + 1, WasteKit.of(Blocks.DARK_OAK_PLANKS));
         }
      }
      // blocks never cut, and chips
      WasteKit.Stuff stone = marble(k);
      for (int[] at : new int[][] {{4, 22, 3, 2}, {10, 25, 2, 3}, {22, 20, 3, 2}, {-26, 20, 2, 2}, {28, -22, 3, 3}, {-2, -26, 2, 2}}) {
         int y = k.g(at[0], at[1]);
         for (int x = 0; x < at[2]; x++) {
            for (int z = 0; z < at[3]; z++) {
               k.foot(at[0] + x, at[1] + z, y + 2 - (x + z) / 4, stone);
            }
         }
      }
      for (int i = 0; i < 70; i++) {
         int x = (int) (k.chance(i, 11, 2) * 80) - 40, z = (int) (k.chance(i, 12, 2) * 50) - 24;
         if (Math.hypot(x, z) < 46 && !k.solid(x, k.g(x, z) + 1, z)) {
            k.set(x, k.g(x, z), z, i % 2 == 0 ? Blocks.CALCITE : Blocks.DIORITE);
            if (i % 5 == 0) {
               k.set(x, k.g(x, z) + 1, z, WasteKit.slab(Blocks.DIORITE_SLAB, false));
            }
         }
      }
      // their shelter: a cloth on poles, a bench, his drawing board
      int sx = 14, sz = -21, sg = k.g(sx, sz);
      for (int x = -3; x <= 3; x++) {
         for (int z = -2; z <= 2; z++) {
            k.foot(sx + x, sz + z, sg, k.worn(Blocks.GRAVEL, Blocks.TUFF, Blocks.COARSE_DIRT));
            k.keep(sx + x, sz + z);
            if (Math.abs(x) == 3 && Math.abs(z) == 2) {
               for (int h = 1; h <= 3; h++) {
                  k.set(sx + x, sg + h, sz + z, Blocks.SPRUCE_FENCE);
               }
            }
            if (k.chance(sx + x, 8, sz + z) > 0.1 || Math.abs(x) == 3) {
               k.set(sx + x, sg + 4, sz + z, k.worn(Blocks.LIGHT_GRAY_WOOL, Blocks.BROWN_WOOL, Blocks.GRAY_WOOL));
            }
         }
      }
      k.set(sx - 2, sg + 1, sz - 1, Blocks.STONECUTTER);
      k.set(sx - 1, sg + 1, sz - 1, WasteKit.slab(Blocks.SPRUCE_SLAB, true));
      k.set(sx, sg + 1, sz - 1, WasteKit.slab(Blocks.SPRUCE_SLAB, true));
      k.set(sx + 1, sg + 1, sz - 1, Blocks.CARTOGRAPHY_TABLE);
      k.set(sx + 2, sg + 1, sz + 1, Blocks.BARREL);
      k.set(sx - 1, sg + 3, sz, hung(false));
      k.set(sx - 1, sg + 4, sz, Blocks.GRAY_WOOL);
   }
}
