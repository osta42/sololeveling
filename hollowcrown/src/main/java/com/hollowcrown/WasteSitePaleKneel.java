package com.hollowcrown;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Vector3f;

/**
 * The Pale Kneel (docs/overhaul/WASTELAND.md, section 6): a level white field, and in it one who kneels under a veil, 17 blocks high, turned to the
 * castle. No Lord, no guards. {@link KneelChange} changes it once for the world, from {@link #swaps}.
 *
 * <p>She is drawn in a frame of her own: u to the side, v up from the field, w forward to the castle.
 */
final class WasteSitePaleKneel extends WasteSite {
   /** To the castle, and to her side. */
   private static final double FAR = Math.hypot(1200, 2150), FX = -1200 / FAR, FZ = 2150 / FAR, UX = FZ, UZ = -FX;
   private static final int FLAT = 34;
   /** For drawing without the game only: the place as it is afterwards. */
   private static final boolean DRAW_AFTER = Boolean.getBoolean("hollowcrown.kneel.after");

   /** One block of the change: what the place was built with (null: the land's own air) and what comes instead. */
   record Swap(BlockPos at, BlockState from, BlockState to) {
   }

   private List<Swap> swaps;

   WasteSitePaleKneel() {
      super("pale-kneel");
   }

   @Override
   double ground(double dx, double dz, double land) {
      double s = Terrain.smooth(FLAT, this.reach + 10, Math.hypot(dx, dz));
      return (Math.floor(this.middle()) + 0.5) * (1 - s) + land * s;
   }

   /** Something pale sinks through the air above the field, a little of it, for whoever is still far. */
   @Override
   void seen(ServerLevel level) {
      if (KneelChange.of(level).changed) {
         return;
      }
      var white = new DustParticleOptions(new Vector3f(0.93F, 0.93F, 0.9F), 3);
      for (ServerPlayer p : level.players()) {
         double far = Math.hypot(p.getX() - this.x, p.getZ() - this.z);
         if (far > 70 && far < 340) {
            level.sendParticles(p, white, true, this.x + 0.5, Terrain.height(this.x, this.z) + 20, this.z + 0.5, 2, 3, 4, 3, 0);
         }
      }
   }

   // ---------------------------------------------------------------- the field

   @Override
   void build(WasteKit k) {
      this.field(k);
      this.hollows(k);
      this.figure(k);
      this.mend(k);
      Map<Long, BlockState> after = this.after(k.y0);
      List<Swap> all = new ArrayList<>();
      for (int x = -30; x <= 30; x++) {
         for (int z = -30; z <= 30; z++) {
            boolean hers = this.hers(x, z);
            for (int y = k.y0 + 22; y >= k.y0 - 2; y--) {
               BlockState is = k.p.get(x, y, z), to = after.get(BlockPos.asLong(x, y, z));
               if (to == null && hers && y > k.y0 && is != null && !is.isAir()) {
                  to = WasteKit.AIR;
               }
               if (to != null && !to.equals(is)) {
                  all.add(new Swap(new BlockPos(this.x + x, y, this.z + z), is, to));
                  if (DRAW_AFTER) {
                     k.set(x, y, z, to);
                  }
               }
            }
         }
      }
      this.swaps = List.copyOf(all);
   }

   /** What changes, from the top down. */
   List<Swap> swaps() {
      WastePiece.of(this.site());
      return this.swaps;
   }

   private static double u(double x, double z) {
      return x * UX + z * UZ;
   }

   private static double w(double x, double z) {
      return x * FX + z * FZ;
   }

   /** The ground she and what has drifted against her take up. */
   private boolean hers(int x, int z) {
      double u = u(x, z), w = w(x, z);
      return Math.abs(u) < 15 && w > -27 && w < 13;
   }

   private void field(WasteKit k) {
      for (int x = -FLAT - 3; x <= FLAT + 3; x++) {
         for (int z = -FLAT - 3; z <= FLAT + 3; z++) {
            double r = Math.hypot(x, z) + 3 * k.noise(x, z, 7, 31);
            if (r > FLAT || r > FLAT - 9 && 0.5 + 0.7 * k.noise(x, z, 3, 33) < (r - FLAT + 9) / 9) {
               continue;
            }
            double n = k.noise(x, z, 11, 32), c = k.chance(x, 2, z);
            Block b = n > 0.3 ? Blocks.WHITE_CONCRETE_POWDER : n < -0.42 && c < 0.6 ? Blocks.DIORITE : Blocks.CALCITE;
            int g = k.g(x, z);
            k.set(x, g - 1, z, Blocks.CALCITE);
            k.set(x, g, z, b);
            k.set(x, g + 1, z, WasteKit.AIR);
         }
      }
   }

   /** Where the others knelt: rings of worn places, two knees wide, in rows round her. Now and then somebody left a light or a cloth. */
   private void hollows(WasteKit k) {
      for (int ring = 0; ring < 2; ring++) {
         int n = ring == 0 ? 22 : 30;
         double r = ring == 0 ? 23.5 : 29.5;
         for (int i = 0; i < n; i++) {
            double a = Math.PI * 2 * (i + 0.5 * ring) / n;
            int x = (int) Math.round(Math.cos(a) * r), z = (int) Math.round(Math.sin(a) * r), g = k.g(x, z);
            if (k.chance(x, 11, z) < 0.12 || this.hers(x, z) && Math.abs(u(x, z)) < 10 && w(x, z) < 0) {
               continue; // the way in, behind her, and a gap here and there
            }
            // the two knees lie side by side, across the line to her
            boolean along = Math.abs(Math.cos(a)) > Math.abs(Math.sin(a));
            int ax = along ? 0 : 1, az = along ? 1 : 0, out = along ? (int) Math.signum(Math.cos(a)) : (int) Math.signum(Math.sin(a));
            for (int s = 0; s <= 2; s += 2) {
               int px = x + s * ax, pz = z + s * az;
               k.set(px, g - 1, pz, Blocks.CALCITE);
               k.set(px, g, pz, WasteKit.slab(Blocks.POLISHED_DIORITE_SLAB, false));
               k.set(px, g + 1, pz, WasteKit.AIR);
               k.keep(px, pz);
            }
            double c = k.chance(x, 12, z);
            int bx = x + (along ? out * 2 : 0), bz = z + (along ? 0 : out * 2);
            if (c < 0.2) {
               k.set(bx, k.g(bx, bz) + 1, bz, Blocks.WHITE_CANDLE.defaultBlockState().setValue(CandleBlock.CANDLES, 1 + (int) (c * 15)).setValue(CandleBlock.LIT, c < 0.11));
               k.keep(bx, bz);
            } else if (c > 0.86) {
               k.set(bx, k.g(bx, bz) + 1, bz, Blocks.WHITE_CARPET);
               k.keep(bx, bz);
            }
         }
      }
   }

   // ---------------------------------------------------------------- she

   private static double ball(double u, double v, double w, double ru, double rv, double rw) {
      return (Math.sqrt(u * u / (ru * ru) + v * v / (rv * rv) + w * w / (rw * rw)) - 1) * Math.min(ru, Math.min(rv, rw));
   }

   /** A limb from a to b, thick at one end and thin at the other. */
   private static double limb(double u, double v, double w, double au, double av, double aw, double ar, double bu, double bv, double bw, double br) {
      double du = bu - au, dv = bv - av, dw = bw - aw, t = Terrain.clamp(((u - au) * du + (v - av) * dv + (w - aw) * dw) / (du * du + dv * dv + dw * dw));
      double x = u - au - du * t, y = v - av - dv * t, z = w - aw - dw * t;
      return Math.sqrt(x * x + y * y + z * z) - ar - (br - ar) * t;
   }

   /** Two shapes that grow into each other. */
   private static double melt(double a, double b, double k) {
      double h = Math.max(k - Math.abs(a - b), 0) / k;
      return Math.min(a, b) - h * h * k / 4;
   }

   /** How the cloth is folded at a spot: -1 the bottom of a fold, 1 its crest. The folds run down from the head and out over the ground. */
   private static double fold(double u, double v, double w) {
      double a = Math.atan2(u, 1.5 - w);
      return Math.sin(a * 9 + 0.9 * Math.sin(v * 0.23 + 1) + 0.5 * Math.sin(a * 3 + v * 0.4));
   }

   /** The cloth from her shoulders to the ground, `in` blocks further in. */
   private static double mantle(double u, double v, double w, double in) {
      double t = Terrain.clamp((11.2 - v) / 11.2), ru = 4.3 + 3.3 * t - in, rw = 2.6 + 4.3 * t * t + 0.6 * t - in, c = 0.7 - 2.4 * t;
      return Math.max((Math.hypot(u / ru, (w - c) / rw) - 1) * Math.min(ru, rw), v - 11.2 + in);
   }

   /** Less than 0 inside the veil. */
   private static double veil(double u, double v, double w) {
      double m = Math.abs(u);
      double head = ball(u, v - 14.3, w - 3.4, 2.6, 2.6, 2.7), nape = limb(u, v, w, 0, 13.6, 2.8, 1.8, 0, 11, 0.4, 2.3);
      // from the brow it falls before the bowed face and on to the breast
      double fall = limb(u, v, w, 0, 13.4, 3.75, 2.4, 0, 10.0, 2.9, 2.6);
      double shoulders = limb(m, v, w, 0, 11.3, 0.6, 1.9, 3.6, 10.5, 0.8, 1.6);
      double body = melt(mantle(u, v, w, 0), shoulders, 1.6);
      // below the breast it parts like a curtain: there are her arms and her lap
      if (w > -0.5 && v < 6.6) {
         body = Math.max(body, 1.0 + 0.55 * (6.6 - v) - m);
      }
      double hood = melt(melt(head, nape, 0.8), fall, 1.0);
      if (v < 6.2) {
         hood = 1;
      }
      return melt(hood, body, 1.8) - 0.42 * Terrain.clamp((10.5 - v) / 7) * fold(u, v, w);
   }

   private static double gown(double u, double v, double w) {
      double m = Math.abs(u);
      double lap = limb(m, v, w, 2.1, 2.0, -3, 2.6, 2.1, 1.7, 6.2, 2.0);
      double arm = melt(limb(m, v, w, 3.4, 9.6, 1.4, 1.2, 3.4, 5.6, 2.6, 1.3), limb(m, v, w, 3.4, 5.6, 2.6, 1.3, 1.2, 4.6, 5.2, 1.0), 0.8);
      return melt(melt(lap, mantle(u, v, w, 1.1), 1), arm, 0.6);
   }

   /** The train behind her: how high the cloth lies. */
   private static double train(double u, double w) {
      if (w > -5 || w < -24) {
         return 0;
      }
      double t = (-5 - w) / 19, middle = 2.2 * Math.sin(t * 3.4) * t, wide = 6.6 + 2.6 * t, e = 1 - Math.pow(Math.abs(u - middle) / wide, 2);
      if (e <= 0) {
         return 0;
      }
      double round = Math.min(1, (1 - t) * 5);
      double f = Math.sin((u - middle) / wide * 9 + 0.8 * Math.sin(w * 0.35) + 0.4);
      return Math.sqrt(e) * Math.sqrt(round) * (0.55 + 2.6 * Math.pow(1 - t, 3) + 0.55 * f);
   }

   // ---------------------------------------------------------------- carved

   /** What fills a spot: nothing, her veil, the depth of one of its folds, her gown, or her hands. */
   private static final int NONE = 0, VEIL = 1, FOLD = 2, GOWN = 3, HAND = 4;

   private interface Stuff {
      int at(double u, double v, double w);
   }

   private static int she(double u, double v, double w) {
      if (ball(u, v - 4.6, w - 6.3, 1.6, 0.75, 1.3) < 0) {
         return HAND;
      }
      if (veil(u, v, w) < 0) {
         return fold(u, v, w) < (v > 9 ? -2 : -0.6) ? FOLD : VEIL;
      }
      if (gown(u, v, w) < 0) {
         return GOWN;
      }
      double high = train(u, w);
      return high >= 0.12 && v < high ? Math.sin(u * 1.4 + w * 0.3) < -0.85 ? FOLD : VEIL : NONE;
   }

   /** The block that fills this cell, null if hardly anything does. Slopes are smoothed with layers of snow, which no cloth here can be told from. */
   private static BlockState carve(Stuff stuff, int x, int y, int z, boolean on) {
      int[] of = new int[5];
      for (int c = 0; c < 32; c++) {
         double px = x + ((c & 1) != 0 ? 0.25 : -0.25), pz = z + ((c & 2) != 0 ? 0.25 : -0.25);
         of[stuff.at(u(px, pz), y - 1 + ((c >> 2) + 0.5) / 8, w(px, pz))]++;
      }
      int full = 32 - of[NONE];
      if (full >= 26 || full >= 16 && !on) {
         return (of[HAND] > 10 ? Blocks.SMOOTH_QUARTZ : of[GOWN] > full / 2 ? Blocks.CALCITE : of[FOLD] > full / 3 ? Blocks.CALCITE : Blocks.WHITE_WOOL).defaultBlockState();
      }
      return on && full >= 3 && of[HAND] < full / 2 ? Blocks.SNOW.defaultBlockState().setValue(SnowLayerBlock.LAYERS, Math.max(1, Math.round(full / 4F))) : null;
   }

   private static boolean whole(BlockState s) {
      return s != null && !s.is(Blocks.SNOW);
   }

   /** A hole a block high in the cloth, or one with cloth over it and on three sides, is closed: at this size it looks like damage. */
   private void mend(WasteKit k) {
      for (int pass = 0; pass < 2; pass++) {
         for (int x = -14; x <= 14; x++) {
            for (int z = -14; z <= 14; z++) {
               for (int y = k.y0 + 16; y > k.y0; y--) {
                  BlockState is = k.p.get(x, y, z), over = k.p.get(x, y + 1, z), under = k.p.get(x, y - 1, z);
                  if (!cloth(is) && cloth(over)) {
                     int round = 0;
                     for (Direction d : Direction.Plane.HORIZONTAL) {
                        round += cloth(k.p.get(x + d.getStepX(), y, z + d.getStepZ())) ? 1 : 0;
                     }
                     if (round >= 3 || round >= 2 && y <= k.y0 + 2 && w(x, z) < 3 || round >= 1 && cloth(under) && !under.is(Blocks.SMOOTH_QUARTZ)) {
                        k.set(x, y, z, over.is(Blocks.CALCITE) ? Blocks.CALCITE : Blocks.WHITE_WOOL);
                     }
                  }
               }
            }
         }
      }
   }

   private static boolean cloth(BlockState s) {
      return s != null && (s.is(Blocks.WHITE_WOOL) || s.is(Blocks.CALCITE) || s.is(Blocks.SMOOTH_QUARTZ));
   }

   private void figure(WasteKit k) {
      for (int x = -30; x <= 30; x++) {
         for (int z = -30; z <= 30; z++) {
            double u = u(x, z), w = w(x, z);
            if (Math.abs(u) > 13 || w < -26 || w > 11) {
               continue;
            }
            boolean any = false, on = true;
            for (int y = 1; y <= 19; y++) {
               BlockState s = carve(WasteSitePaleKneel::she, x, y, z, on);
               if (whole(s) && y > 1 && !on && k.p.get(x, k.y0 + y - 1, z) != null && k.p.get(x, k.y0 + y - 1, z).is(Blocks.SNOW)) {
                  k.set(x, k.y0 + y - 1, z, Blocks.WHITE_WOOL); // no gap in the cloth
               }
               on = whole(s);
               if (s != null) {
                  k.set(x, k.y0 + y, z, s);
                  any = true;
               }
            }
            if (!any && train(u, w) > 0.1) {
               k.set(x, k.y0 + 1, z, Blocks.WHITE_CARPET);
               any = true;
            }
            if (any) {
               k.keep(x, z);
            }
         }
      }
   }

   // ---------------------------------------------------------------- afterwards

   /** The veil as it lies when nobody is under it: long folds, a little higher where the head was. */
   private static double fallen(double u, double w) {
      double t = (3.5 - w) / 27.5;
      if (t < 0 || t > 1) {
         return 0;
      }
      double middle = 3.0 * Math.sin(t * 4.2) * t, wide = 7.4 - 2.4 * Math.sin(Math.min(1, t * 1.6) * Math.PI) + 3.4 * t * t, e = 1 - Math.pow(Math.abs(u - middle) / wide, 2);
      e = Math.min(e, Math.min(t * 7, (1 - t) * 6) * (0.8 + 0.2 * Math.sin(u * 1.1)));
      if (e <= 0) {
         return 0;
      }
      double f = Math.sin((u - middle) / wide * 10 + 1.1 * Math.sin(w * 0.27) + 0.6 * Math.sin(w * 0.11 + u * 0.3)), hood = 1.3 * Math.exp(-(u * u + (w + 1.5) * (w + 1.5)) / 7);
      return Math.sqrt(Math.min(1, e)) * (0.75 + 0.75 * f + hood + 0.35 * Math.sin(w * 0.5 + u * 0.9));
   }

   /** The desk: before the two hollows, its reader has the veil in front of them. Counted from the site. */
   static final int DESK_X = -6, DESK_Z = 11;

   private Map<Long, BlockState> after(int g) {
      Map<Long, BlockState> map = new HashMap<>();
      for (int x = -30; x <= 30; x++) {
         for (int z = -30; z <= 30; z++) {
            double u = u(x, z), w = w(x, z), m = Math.abs(u);
            // two knees in the earth
            double knee = Math.hypot((m - 3.0) / 1.7, (w - 5.6) / 2.7);
            if (knee < 1.36) {
               map.put(BlockPos.asLong(x, g - 1, z), Blocks.ROOTED_DIRT.defaultBlockState());
               map.put(BlockPos.asLong(x, g, z), knee < 1 ? WasteKit.AIR : (knee < 1.2 ? Blocks.ROOTED_DIRT : Blocks.COARSE_DIRT).defaultBlockState());
               continue;
            }
            boolean any = false, on = true;
            for (int y = 1; y <= 4; y++) {
               BlockState s = carve((a, v, b) -> v < fallen(a, b) ? Math.sin(a * 1.3 + b * 0.2) < -0.85 ? FOLD : VEIL : NONE, x, y, z, on);
               on = whole(s);
               if (s != null) {
                  map.put(BlockPos.asLong(x, g + y, z), s);
                  any = true;
               }
            }
            if (!any && fallen(u, w) > 0.1) {
               map.put(BlockPos.asLong(x, g + 1, z), Blocks.WHITE_CARPET.defaultBlockState());
            }
         }
      }
      // a few white flowers, in the hollows and on their edge
      int flowers = 0;
      for (double[] at : new double[][] {{-2.6, 6.4}, {-3.4, 4.6}, {2.4, 5.0}, {3.2, 6.9}, {-2.0, 3.0}, {4.9, 5.2}, {-4.6, 7.0}, {0.6, 6.2}}) {
         int x = (int) Math.round(at[0] * UX + at[1] * FX), z = (int) Math.round(at[0] * UZ + at[1] * FZ);
         for (int y = g - 1; y <= g; y++) {
            BlockState earth = map.get(BlockPos.asLong(x, y, z)), over = map.get(BlockPos.asLong(x, y + 1, z));
            if (earth != null && (earth.is(Blocks.ROOTED_DIRT) || earth.is(Blocks.COARSE_DIRT)) && (over == null || over.isAir())) {
               map.put(BlockPos.asLong(x, y + 1, z), Blocks.LILY_OF_THE_VALLEY.defaultBlockState());
               flowers++;
               break;
            }
         }
      }
      if (flowers < 5) {
         throw new IllegalStateException("only " + flowers + " flowers");
      }
      map.put(BlockPos.asLong(DESK_X, g + 1, DESK_Z), desk());
      return map;
   }

   static BlockState desk() {
      return Blocks.LECTERN.defaultBlockState().setValue(LecternBlock.FACING, Direction.SOUTH);
   }
}
