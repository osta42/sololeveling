package com.hollowcrown;

import java.util.ArrayList;
import java.util.List;

/**
 * The dark forest: what stands on the range and at its foot, from the valley's last meadow to the first ash
 * (docs/overhaul/dark-range.md). The shapes are the library's (Trees); this decides where they stand. Every object is
 * decided by its own place, so neighbouring chunks agree. No game classes.
 *
 * Four layers, the tallest first, as in ValleyFlora: giants well apart; the canopy; young trees, fallen giants and
 * boulders; undergrowth. Tall weeping spruces and blackwoods in the damp, pines and spruces in the dry, bent pines on
 * the ledges, scrub at the tree line, dead trees where the ash begins.
 */
final class RangeFlora {
   private static final int[] ROCK = {Mat.COBBLED_DEEPSLATE, Mat.TUFF, Mat.MOSSY_COBBLE, Mat.MOSS_CARPET}, DRY = {Mat.COBBLED_DEEPSLATE, Mat.TUFF, Mat.DEEPSLATE, Mat.ASH_CARPET};
   private static final int[] CELL = {40, 12, 7, 5}, REACH = {26, 18, 10, 5}, SALT = {1100, 1101, 1102, 1103};
   /** How far a layer's feet keep from the feet of the layers before it. */
   private static final double[][] APART = {{}, {8}, {5, 3.6}, {3.5, 2.5, 2}};

   private RangeFlora() {
   }

   private record Placed(Trees.Shape shape, int x, int z, int h) {
   }

   private static final class Spot {
      final int x, z, h;
      final double u, v, dark, blight;
      final int ground, slope;

      Spot(int x, int z, int h, double dark, double blight) {
         this.x = x;
         this.z = z;
         this.h = h;
         this.dark = dark;
         this.blight = blight;
         this.u = (Terrain.hash(x, z, 1110) & 0xFFFF) / 65536.0;
         this.v = (Terrain.hash(x, z, 1111) & 0xFFFF) / 65536.0;
         int g = this.ground = Terrain.height(x, z);
         this.slope = Math.max(Math.max(Math.abs(Terrain.height(x + 2, z) - g), Math.abs(Terrain.height(x - 2, z) - g)),
               Math.max(Math.abs(Terrain.height(x, z + 2) - g), Math.abs(Terrain.height(x, z - 2) - g)));
      }

      Trees.Shape of(Trees.Shape[] kind) {
         return kind[(this.h >>> 8) % kind.length];
      }

      /** 1 well under the tree line, 0 at it. */
      double low() {
         return Terrain.clamp((Range.treeLine(this.x, this.z) - this.ground) / 24.0);
      }
   }

   /** True where this forest decides what stands: the range, and the strip at its foot that the valley leaves to it. */
   static boolean owns(int x, int z, double r) {
      return Valley.locked(x, z) || r > 625 && Valley.edge(x, z) < 0.07;
   }

   static void place(Land.Ground ground, Land.Sink sink) {
      int x0 = ground.x0, z0 = ground.z0;
      double r = Math.hypot(x0 + 8, z0 + 8);
      if (r < 690 || r > 1960) {
         return;
      }
      List<List<Placed>> layers = new ArrayList<>(4);
      for (int layer = 0; layer < 4; layer++) {
         List<Placed> found = new ArrayList<>();
         gather(x0, z0, layer, REACH[layer] + (layer == 0 ? 4 : 0), layers, found);
         layers.add(found);
      }
      for (List<Placed> found : layers) {
         for (Placed p : found) {
            set(ground, sink, p);
         }
      }
   }

   private static void gather(int x0, int z0, int layer, int reach, List<List<Placed>> before, List<Placed> found) {
      int cell = CELL[layer], play = Math.max(1, cell * 3 / 4);
      for (int cx = Math.floorDiv(x0 - reach, cell); cx <= Math.floorDiv(x0 + 15 + reach, cell); cx++) {
         for (int cz = Math.floorDiv(z0 - reach, cell) - 1; cz <= Math.floorDiv(z0 + 15 + reach, cell); cz++) {
            int h = Terrain.hash(cx, cz, SALT[layer]);
            int x = cx * cell + (h & 0xFF) % play + cell / 8, z = cz * cell + ((cx & 1) == 0 ? 0 : cell / 2) + (h >> 8 & 0xFF) % play;
            if (x < x0 - reach || x > x0 + 15 + reach || z < z0 - reach || z > z0 + 15 + reach) {
               continue;
            }
            double r = Math.sqrt((double) x * x + (double) z * z);
            if (!owns(x, z, r) || Range.ash(x, z, r)) {
               continue;
            }
            boolean close = false;
            for (int b = 0; b < layer && !close; b++) {
               double apart = APART[layer][b] * APART[layer][b];
               for (Placed p : before.get(b)) {
                  if ((double) (p.x - x) * (p.x - x) + (double) (p.z - z) * (p.z - z) < apart) {
                     close = true;
                     break;
                  }
               }
            }
            double way = close ? 0 : Math.min(Terrain.trail(x, z), r < Region.RANGE_INNER ? ValleyPaths.way(x, z) : 99);
            if (close || way < 3.2 || Terrain.fallsBank(x, z) < (layer < 2 ? 15 : 8)) { // the falls stand open
               continue;
            }
            Spot spot = new Spot(x, z, Terrain.hash(cx, cz, SALT[layer] + 50), Range.dark(x, z), Range.blight(x, z));
            Trees.Shape shape = layer == 0 ? giant(spot) : layer == 1 ? canopy(spot) : layer == 2 ? middle(spot) : low(spot);
            if (shape == null || shape.reach > REACH[layer]) {
               continue;
            }
            int clear = Math.min(6, 1 + shape.reach / 3);
            if (way < 3 + clear || Camps.near(x, z, 9 + clear) || Places.nearInner(x, z, 3 + clear) || wet(x, z, clear)) {
               continue;
            }
            found.add(new Placed(shape, x, z, spot.h));
         }
      }
   }

   /** Nothing stands in the falls' pools or on their banks. */
   private static boolean wet(int x, int z, int clear) {
      return Terrain.water(x, z) != Terrain.NO_WATER || Terrain.water(x + clear, z) != Terrain.NO_WATER || Terrain.water(x - clear, z) != Terrain.NO_WATER || Terrain.water(x, z + clear) != Terrain.NO_WATER
            || Terrain.water(x, z - clear) != Terrain.NO_WATER;
   }

   private static void set(Land.Ground ground, Land.Sink sink, Placed p) {
      Trees.Shape shape = p.shape;
      int x = p.x, z = p.z, turns = p.h >>> 4 & 3;
      boolean mirror = (p.h >>> 6 & 1) == 1;
      if (x + shape.reach < ground.x0 || x - shape.reach > ground.x0 + 15 || z + shape.reach < ground.z0 || z - shape.reach > ground.z0 + 15) {
         return;
      }
      int y0 = ground.at(x, z);
      int[] rock = Range.blight(x, z) > 0.55 ? DRY : ROCK;
      for (int i = 0; i < shape.x.length; i++) {
         int dx = mirror ? -shape.x[i] : shape.x[i], dz = shape.z[i];
         for (int t = 0; t < turns; t++) {
            int old = dx;
            dx = -dz;
            dz = old;
         }
         int wx = x + dx, wz = z + dz;
         if (!ground.inChunk(wx, wz)) {
            continue;
         }
         int y = y0 + 1 + shape.y[i];
         if (shape.lies) {
            int local = ground.at(wx, wz);
            if (Math.abs(local - y0) > 2) {
               continue;
            }
            y = local + 1 + shape.y[i];
         }
         int mat = Mat.turn(shape.mat[i], turns, mirror), id = Mat.id(mat);
         mat = id == Mat.ROCK_A ? rock[0] : id == Mat.ROCK_B ? rock[1] : id == Mat.ROCK_C ? rock[2] : id == Mat.COVER ? rock[3] : mat;
         if (mat != Mat.AIR && y > Terrain.water(wx, wz)) {
            sink.add(wx, y, wz, mat);
         }
      }
   }

   // ---- what stands where ----

   private static Trees.Shape giant(Spot s) {
      if (s.blight > 0.35) {
         return s.slope > 4 ? null : s.u < 0.5 * (1.2 - s.blight) ? s.of(Trees.DARK_DEAD) : s.u > 0.88 ? s.of(Trees.OUTCROP) : null;
      }
      if (s.dark < 0.2) {
         return s.u < 0.45 && s.slope <= 4 ? (s.v < 0.55 ? s.of(Trees.SENTINEL) : s.of(Trees.ELDER)) : null; // the valley's giants lead up to ours
      }
      if (s.u > 0.93 && s.slope <= 4) {
         return s.of(Trees.OUTCROP);
      }
      if (s.slope > 5 || s.u > 0.8 * s.low() || Range.glade(s.x, s.z) > -0.06) {
         return null;
      }
      double damp = Range.damp(s.x, s.z);
      return s.v < 0.36 + 0.5 * damp && s.slope <= 4 ? s.of(Trees.BLACKWOOD_OLD) : s.v < 0.8 ? s.of(Trees.WEEPING_OLD) : s.of(Trees.SENTINEL);
   }

   private static Trees.Shape canopy(Spot s) {
      double damp = Range.damp(s.x, s.z), low = s.low();
      if (s.blight > 0.3) {
         // the last living trees stand among the dead
         if (s.slope > 5 || s.u > 0.62 * (1.25 - s.blight)) {
            return s.u > 0.96 ? s.of(Trees.BOULDER_BIG) : null;
         }
         return s.v < 1.5 * (s.blight - 0.3) ? (s.v < 0.3 ? s.of(Trees.SNAG_TALL) : s.of(Trees.DARK_DEAD)) : s.of(Trees.DARK_SPRUCE);
      }
      if (s.dark < 0.3) {
         return s.u > 0.62 || s.slope > 5 ? null : s.v < 0.3 ? s.of(Trees.HILL_PINE) : s.v < 0.62 ? s.of(Trees.DARK_SPRUCE) : s.v < 0.85 ? s.of(Trees.FOREST_OAK) : s.of(Trees.BLACKWOOD);
      }
      // ledges and steep ground carry the bent pines
      if (s.slope >= 5) {
         return s.slope <= 9 && low > 0 && s.u < 0.6 ? s.of(Trees.BENT_PINE) : null;
      }
      if (Range.glade(s.x, s.z) > -0.03 || s.u > 0.84 * Terrain.clamp(0.2 + low)) {
         return s.u > 0.985 ? s.of(Trees.BOULDER_BIG) : null;
      }
      if (low < 0.5) {
         return s.v < 0.4 ? s.of(Trees.DARK_FIR) : s.v < 0.75 ? s.of(Trees.DARK_SPRUCE) : s.of(Trees.BENT_PINE);
      }
      double wet = Terrain.clamp(0.42 + 1.1 * damp);
      if (s.v < 0.62 * wet) {
         return s.v < 0.3 * wet ? s.of(Trees.BLACKWOOD) : s.of(Trees.WEEPING);
      }
      return s.v < 0.74 ? s.of(Trees.WEEPING) : s.v < 0.9 ? s.of(Trees.DARK_SPRUCE) : s.of(Trees.HILL_PINE);
   }

   private static Trees.Shape middle(Spot s) {
      double low = s.low();
      if (s.blight > 0.3) {
         return s.slope > 4 ? null : s.u < 0.2 * (1.2 - s.blight) ? (s.v < 0.45 ? s.of(Trees.SNAG_TALL) : s.v < 0.75 ? s.of(Trees.LOG_CHARRED) : s.of(Trees.DEAD_BROKEN)) : s.u > 0.975 ? s.of(Trees.BOULDER) : null;
      }
      // boulders gather in fields on the gentler ground
      if (s.dark > 0.5 && s.slope <= 3 && Terrain.noise(s.x / 36.0, s.z / 36.0, 1112) > 0.5) {
         return s.u < 0.34 ? s.of(Trees.BOULDER) : s.u < 0.42 ? s.of(Trees.BOULDER_BIG) : null;
      }
      if (s.slope > 6) {
         return low > 0 && s.slope <= 9 && s.u < 0.3 ? s.of(Trees.BENT_PINE_SMALL) : null;
      }
      if (low <= 0) {
         return s.u < 0.16 ? s.of(Trees.BENT_PINE_SMALL) : s.u > 0.94 ? s.of(Trees.BOULDER) : null;
      }
      if (Range.glade(s.x, s.z) > 0 || s.u > 0.5) {
         return s.u > 0.985 ? s.of(Trees.BOULDER) : null;
      }
      if (s.v > 0.9) {
         return s.slope <= 2 ? s.of(Trees.FALLEN_GIANT) : null;
      }
      if (s.v > 0.84) {
         return s.slope <= 3 ? s.of(Trees.HOLLOW_STUMP) : null;
      }
      return s.v < 0.3 ? s.of(Trees.DARK_FIR) : s.v < 0.46 ? s.of(Trees.FIR_SAPLING) : s.v < 0.62 ? s.of(Trees.BLACKWOOD_YOUNG) : s.v < 0.8 ? s.of(Trees.DARK_BUSH) : s.of(Trees.SNAG_TALL);
   }

   private static Trees.Shape low(Spot s) {
      if (s.slope > 5) {
         return null;
      }
      if (s.blight > 0.3) {
         return s.u < 0.03 ? s.of(Trees.STUMP_DEAD) : s.u < 0.06 ? s.of(Trees.PEBBLE) : null;
      }
      if (s.low() <= 0) {
         return s.u < 0.06 ? s.of(Trees.PEBBLE) : s.u < 0.12 ? s.of(Trees.DARK_BUSH) : null;
      }
      // brambles hang together in thickets, thickest round the glades
      double thicket = Terrain.noise(s.x / 24.0, s.z / 24.0, 1113) + (Math.abs(Range.glade(s.x, s.z)) < 0.12 ? 0.35 : 0);
      if (s.u < (thicket > 0.25 ? 0.4 : 0.1) && Range.glade(s.x, s.z) < 0.03) {
         return s.v < 0.75 ? s.of(Trees.DARK_BUSH) : s.of(Trees.FIR_SAPLING);
      }
      return s.u > 0.975 ? s.of(Trees.PEBBLE) : null;
   }
}
