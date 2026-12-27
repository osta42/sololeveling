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
   private static final int HEAD_X = -33, HEAD_Z = -2, HAND_X = -8, HAND_Z = 25;
   /** The line he lies along, and where his shoulders begin on it. */
   private static final int LINE = -4, NECK = -19;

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
      this.body(k, 0, 20.5);
      this.body(k, 24, 35.5);
      this.body(k, 39, 50);
      this.leftArm(k);
      this.arm(k);
      this.head(k);
      this.works(k);
      k.guard(0, HEAD_X + 4, k.g(HEAD_X + 4, 12) + 1, 12);
      k.guard(0, 6, k.g(6, -19) + 1, -19);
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

   /** Half his width at a distance from the neck, and his height as he lies. */
   private static double wide(double v) {
      double w = 5.0 + 6.0 * Terrain.smooth(-1.5, 3.5, v);
      w -= 3.4 * Terrain.smooth(6, 17, v);
      return w + 3.0 * Terrain.smooth(18, 50, v);
   }

   private static double high(double v) {
      double h = 6.5 + 3.8 * Terrain.smooth(-1, 5, v);
      h -= 3.0 * Terrain.smooth(8, 17, v);
      return h + 2.4 * Terrain.smooth(19, 46, v);
   }

   /** One sawn length of him, lying on his back: broad smooth planes, the folds of the robe as long furrows that widen to the hem. */
   private void body(WasteKit k, double from, double to) {
      int g = k.g(NECK + (int) ((from + to) / 2), LINE);
      WasteKit.Stuff rough = marble(k);
      BlockState smooth = Blocks.SMOOTH_QUARTZ.defaultBlockState(), band = Blocks.SMOOTH_STONE.defaultBlockState(), dark = Blocks.DIORITE.defaultBlockState();
      for (int v = (int) Math.ceil(from); v <= to; v++) {
         double w = wide(v), h = high(v);
         boolean cut = v - 1 < from || v + 1 > to, belt = v >= 16 && v <= 18;
         for (int z = -14; z <= 14; z++) {
            for (int y = -2; y <= 14; y++) {
               double m = Math.abs(z), f = m / w;
               // how far out of the stone a block lies: below 1 is in it
               double in = Math.pow(m / w, 2.8) + Math.pow(Math.max(0, y) / h, 2.4);
               double skin = Math.pow(m / (w - 1.1), 2.8) + Math.pow(Math.max(0, y) / (h - 1.1), 2.4);
               double over = Math.pow(m / (w + 1.0), 2.8) + Math.pow(Math.max(0, y) / (h + 1.0), 2.4);
               BlockState s = null;
               if (in <= 1) {
                  s = cut ? Blocks.CALCITE.defaultBlockState() : smooth;
                  boolean outside = skin > 1;
                  if (outside && cut) {
                     s = smooth;
                  }
                  // furrows, a block deep, always at the same share of his width
                  if (outside && v > 18) {
                     for (double at : new double[] {0.36, 0.62, 0.86}) {
                        if (Math.abs(m - at * w) < 0.5 && y > 1) {
                           s = null;
                        }
                     }
                  } else if (!outside && v > 18 && Math.pow(m / (w - 2.1), 2.8) + Math.pow(Math.max(0, y) / (h - 2.1), 2.4) > 1) {
                     for (double at : new double[] {0.36, 0.62, 0.86}) {
                        s = Math.abs(m - at * w) < 0.5 && !cut ? dark : s;
                     }
                  }
                  // the last length was never dressed towards the hem
                  if (v > 44 && s != null) {
                     double left = k.noise(v * 1.5, z * 1.5 + y, 4, 41);
                     s = outside && left > 0.35 ? null : rough.at(NECK + v, g + y, LINE + z);
                  }
                  // holes for the dowels in every sawn face
                  if (m <= 1 && y >= 2 && y <= 4 && (v - 2 < from || v + 2 > to) && v > 1 && v < 49) {
                     s = Blocks.POLISHED_BLACKSTONE.defaultBlockState();
                  }
               } else if (over <= 1 && y >= 0) {
                  if (belt) {
                     s = m <= 2 && y > 4 ? Blocks.CHISELED_QUARTZ_BLOCK.defaultBlockState() : band;
                  } else if (v > 18 && v < 34 && m <= 1 && y > 4) {
                     s = band; // the sash's end
                  } else if (v >= 1 && v < 16 && y > 2 && Math.abs(m - (8.6 - 0.44 * v)) < 1.0) {
                     s = Blocks.CALCITE.defaultBlockState(); // the cloak's two borders, meeting at the belt
                  } else if (y > 4 && Math.hypot(z, v - 9.0) < 2.3) {
                     s = Math.hypot(z, v - 9.0) < 1.2 ? Blocks.CHISELED_QUARTZ_BLOCK.defaultBlockState() : band; // a seal on his breast
                  }
               }
               if (s != null) {
                  int x = NECK + v, wz = LINE + z;
                  if (y == -2) {
                     k.foot(x, wz, g - 2, WasteKit.of(Blocks.CALCITE));
                  }
                  k.set(x, g + y, wz, s);
               }
            }
         }
      }
      this.cradle(k, NECK + (int) from + 3, LINE, (int) wide(from + 3) + 2, true);
      this.cradle(k, NECK + (int) to - 3, LINE, (int) wide(to - 3) + 2, true);
      if (from > 0) {
         return;
      }
      // his right shoulder, sawn off square: that arm lies apart
      for (int x = -3; x <= 3; x++) {
         for (int y = 0; y <= 8; y++) {
            if (Math.hypot(x, y - 4) <= 3.7) {
               for (int z = 8; z <= 12; z++) {
                  k.set(NECK + 5 + x, g + y, LINE + z, z == 12 ? Math.hypot(x, y - 4) < 1.5 ? Blocks.POLISHED_BLACKSTONE : Math.hypot(x, y - 4) < 2.8 ? Blocks.CALCITE : Blocks.SMOOTH_QUARTZ : Blocks.SMOOTH_QUARTZ);
               }
            }
         }
      }
   }

   /** A round limb from one point to another. */
   private void limb(WasteKit k, double[] a, double[] b, double r0, double r1, WasteKit.Stuff stone) {
      double far = Math.sqrt((b[0] - a[0]) * (b[0] - a[0]) + (b[1] - a[1]) * (b[1] - a[1]) + (b[2] - a[2]) * (b[2] - a[2]));
      double[] none = {1, 0, 0}, up = {0, 1, 0}, side = {0, 0, 1};
      for (double s = 0; s <= 1; s += 0.35 / far) {
         this.ball(k, a[0] + (b[0] - a[0]) * s, a[1] + (b[1] - a[1]) * s, a[2] + (b[2] - a[2]) * s, none, up, side, 0, 0, 0, r0 + (r1 - r0) * s, stone, false);
      }
   }

   /** The left arm is still on him: down his side, and the hand laid on the belt. */
   private void leftArm(WasteKit k) {
      int g = k.g(NECK + 10, LINE);
      WasteKit.Stuff smooth = WasteKit.of(Blocks.SMOOTH_QUARTZ), band = WasteKit.of(Blocks.SMOOTH_STONE);
      double[] shoulder = {NECK + 4.5, g + 4.5, LINE - 11}, elbow = {NECK + 14.5, g + 3.5, LINE - 13}, wrist = {NECK + 14.5, g + 9.0, LINE - 5}, knuckles = {NECK + 14.5, g + 9.6, LINE - 1};
      this.limb(k, shoulder, elbow, 3.7, 3.2, smooth);
      this.limb(k, elbow, wrist, 3.2, 2.7, smooth);
      this.limb(k, wrist, new double[] {wrist[0], wrist[1] + 0.2, wrist[2] + 0.7}, 3.2, 3.2, band);
      this.limb(k, wrist, knuckles, 1.7, 1.7, WasteKit.of(Blocks.CALCITE));
      for (int i = 0; i < 4; i++) {
         for (int z = 0; z <= 3; z++) {
            k.set(NECK + 11 + 2 * i, g + (z < 3 ? 10 : 9), LINE + z, Blocks.CALCITE);
         }
      }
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

   /** The right arm, apart: sawn off at the shoulder, bent at the elbow, a wide sleeve with its hem, and the hand open on its back. */
   private void arm(WasteKit k) {
      int g = k.g(HAND_X, HAND_Z);
      WasteKit.Stuff smooth = WasteKit.of(Blocks.SMOOTH_QUARTZ), band = WasteKit.of(Blocks.SMOOTH_STONE);
      double[] top = {24, g + 3, 22.5}, elbow = {11, g + 3, 20}, cuff = {-1, g + 3.4, 24.5}, wrist = {HAND_X, g + 2.2, HAND_Z};
      this.limb(k, top, elbow, 3.9, 3.7, smooth);
      this.limb(k, elbow, cuff, 3.7, 4.4, smooth);
      // the sawn end: everything past the plane goes
      for (int x = 21; x <= 30; x++) {
         for (int z = 16; z <= 29; z++) {
            for (int y = g - 1; y <= g + 8; y++) {
               if (x > 23) {
                  if (y > k.g(x, z) && k.solid(x, y, z)) {
                     k.set(x, y, z, WasteKit.AIR);
                  }
               } else if (x == 23 && k.solid(x, y, z) && y > g - 1) {
                  double d = Math.hypot(z - 22.3, y - g - 3);
                  if (d < 2.7) {
                     k.set(x, y, z, d < 1.3 ? Blocks.POLISHED_BLACKSTONE : Blocks.CALCITE);
                  }
               }
            }
         }
      }
      // two furrows on the sleeve, and the hem round its mouth
      for (int x = 0; x <= 9; x++) {
         double share = (11 - x) / 12.0;
         int mid = (int) Math.round(20 + 4.5 * share);
         for (int d = -2; d <= 2; d += 4) {
            int y = g + 9;
            while (y > g && !k.solid(x, y, mid + d)) {
               y--;
            }
            k.set(x, y, mid + d, WasteKit.AIR);
            k.set(x, y - 1, mid + d, Blocks.DIORITE);
         }
      }
      for (int x = -4; x <= -1; x++) {
         for (int z = 18; z <= 32; z++) {
            for (int y = g - 1; y <= g + 10; y++) {
               double d = Math.hypot(z - 24.6, y - g - 3.4);
               if (x <= -3 && d <= 5.2 && y > k.g(x, z)) {
                  k.set(x, y, z, d > 3.9 ? band.at(x, y, z) : x == -4 ? WasteKit.AIR : Blocks.DIORITE.defaultBlockState());
               } else if (x < -3 && d <= 6 && y > k.g(x, z)) {
                  k.set(x, y, z, WasteKit.AIR);
               }
            }
         }
      }
      this.limb(k, new double[] {-3, g + 2.6, 24.6}, wrist, 2.3, 2.3, smooth);
      // the palm: eleven wide, a hollow in it
      int px = HAND_X - 1;
      for (int i = 0; i <= 9; i++) {
         double half = 2.6 + 2.9 * Terrain.smooth(-1, 4, i);
         for (int z = -6; z <= 6; z++) {
            if (Math.abs(z) > half) {
               continue;
            }
            boolean hollow = i > 2 && i < 8 && Math.abs(z) < 3;
            k.foot(px - i, HAND_Z + z, g + (hollow ? 1 : Math.abs(z) > half - 1.2 && i < 9 ? 3 : 2), smooth);
         }
      }
      // four fingers, two wide with a space between, rising at the last joint
      int[] length = {8, 10, 9, 7};
      for (int n = 0; n < 4; n++) {
         int z0 = HAND_Z - 5 + n * 3;
         for (int i = 1; i <= length[n]; i++) {
            double lift = 5.0 * Math.pow((double) i / length[n], 2.2);
            int low = g + 1 + (int) Math.round(lift), x = px - 9 - i;
            for (int z = z0; z <= z0 + 1; z++) {
               for (int y = i < 4 ? g : low; y <= low + 1; y++) {
                  k.set(x, y, z, i == length[n] && y == low + 1 ? Blocks.CALCITE : Blocks.SMOOTH_QUARTZ);
               }
               if (i > 3) { // the joint before stays joined to this one
                  k.set(x + 1, low, z, Blocks.SMOOTH_QUARTZ);
               }
               if (i == length[n] / 2) {
                  k.set(x, low + 1, z, WasteKit.slab(Blocks.SMOOTH_QUARTZ_SLAB, false)); // the crease
               }
            }
         }
      }
      // the thumb, out to the south
      for (int i = 0; i <= 7; i++) {
         int x = px - 2 - i * 3 / 4, z = HAND_Z + 5 + (i + 1) * 2 / 3, low = g + 1 + i / 3;
         for (int a = 0; a <= 1; a++) {
            for (int c = 0; c <= 1; c++) {
               for (int y = i < 3 ? g : low; y <= low + 1; y++) {
                  k.set(x - a, y, z + c, i == 7 && y == low + 1 ? Blocks.CALCITE : Blocks.SMOOTH_QUARTZ);
               }
            }
         }
      }
      k.chest(px - 5, g + 2, HAND_Z, E, "ruin");
      this.cradle(k, 17, 21, 6, true);
      this.cradle(k, 5, 22, 6, true);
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
      int cx = 40, g = k.g(cx, LINE);
      WasteKit.Stuff base = k.worn(Blocks.SMOOTH_STONE, Blocks.SMOOTH_STONE, Blocks.STONE_BRICKS, Blocks.ANDESITE), stone = marble(k);
      for (int x = -6; x <= 6; x++) {
         for (int z = -9; z <= 9; z++) {
            int m = Math.max(Math.abs(x) + 3, Math.abs(z));
            k.foot(cx + x, LINE + z, g + 1, k.worn(Blocks.STONE_BRICKS, Blocks.CRACKED_STONE_BRICKS, Blocks.COBBLESTONE));
            if (m <= 8) {
               for (int h = 2; h <= 5; h++) {
                  k.set(cx + x, g + h, LINE + z, base);
               }
            }
            if (m == 8) {
               k.set(cx + x, g + 5, LINE + z, Blocks.POLISHED_DIORITE);
            }
         }
      }
      for (int z = -4; z <= 4; z++) {
         for (int h = 2; h <= 4; h++) {
            k.set(cx - 5, g + h, LINE + z, Math.abs(z) == 4 ? Blocks.SMOOTH_QUARTZ : Blocks.POLISHED_BLACKSTONE);
         }
      }
      double[] a = {0, 0, 1}, b = {0, 1, 0}, c = {-1, 0, 0};
      this.carve(k, cx + 1, g + 5, LINE, a, b, c, 11, (u, v, w, x, y, z) -> {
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
         double d = Math.hypot(u / 1.25, (w + 1) * 1.15);
         boolean furrow = Math.abs(Math.abs(u) - 1.9) < 0.5 || Math.abs(Math.abs(u) - 4.0) < 0.5;
         if (v < 6.5 + 1.6 * k.noise(x * 1.7, z * 1.7, 3, 47) && d < 5.2 - 0.05 * v) {
            return furrow && d > 4.0 ? w > 0 && d > 4.6 ? null : Blocks.DIORITE.defaultBlockState() : v > 4.5 ? stone.at(x, y, z) : fine(k, x, y, z);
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
      int cx = HEAD_X + 12, cz = HEAD_Z - 17, g = k.g(cx, cz);
      for (int side = -1; side <= 1; side += 2) {
         k.foot(cx + 1, cz + side * 4, k.g(cx + 1, cz + side * 4), WasteKit.of(Blocks.COBBLESTONE));
         k.beam(cx + 1, k.g(cx + 1, cz + side * 4), cz + side * 4, cx, g + 19, cz, Blocks.STRIPPED_DARK_OAK_LOG);
      }
      k.beam(cx + 3, k.g(cx + 3, cz - 10), cz - 10, cx, g + 19, cz, Blocks.STRIPPED_DARK_OAK_LOG);
      k.beam(cx, g + 19, cz, cx - 10, g + 31, cz + 14, Blocks.STRIPPED_SPRUCE_LOG);
      for (int y = g + 25; y <= g + 30; y++) {
         k.set(cx - 10, y, cz + 14, Blocks.CHAIN);
      }
      k.set(cx - 10, g + 24, cz + 14, WasteKit.log(Blocks.POLISHED_BASALT, X));
      // the drum the rope ran on
      for (int z = -2; z <= 2; z++) {
         k.set(cx + 1, k.g(cx + 1, cz - 5) + 2, cz - 5 + z, Math.abs(z) == 2 ? Blocks.DARK_OAK_PLANKS.defaultBlockState() : WasteKit.log(Blocks.STRIPPED_SPRUCE_LOG, Z));
         if (Math.abs(z) == 2) {
            k.foot(cx + 1, cz - 5 + z, k.g(cx + 1, cz - 5) + 1, WasteKit.of(Blocks.DARK_OAK_PLANKS));
         }
      }
      // blocks never cut, and chips
      WasteKit.Stuff stone = marble(k);
      for (int[] at : new int[][] {{4, 34, 3, 2}, {13, 36, 2, 3}, {31, 18, 3, 2}, {-32, 24, 2, 2}, {28, -22, 3, 3}, {-2, -28, 2, 2}}) {
         int y = k.g(at[0], at[1]);
         for (int x = 0; x < at[2]; x++) {
            for (int z = 0; z < at[3]; z++) {
               k.foot(at[0] + x, at[1] + z, y + 2 - (x + z) / 4, stone);
            }
         }
      }
      for (int i = 0; i < 70; i++) {
         int x = (int) (k.chance(i, 11, 2) * 80) - 40, z = (int) (k.chance(i, 12, 2) * 50) - 24;
         if (Math.hypot(x, z) < 46 && Math.abs(z - LINE) > 13 && !k.solid(x, k.g(x, z) + 1, z)) {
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
