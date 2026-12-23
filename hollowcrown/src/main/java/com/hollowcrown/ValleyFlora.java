package com.hollowcrown;

import java.util.ArrayList;
import java.util.List;

/**
 * The valley's trees, bushes, logs and rocks (overhaul of 2026-12-23), from the castle's meadow to the mountains'
 * foot, all in green leaf. The shapes are the library's (Trees); this decides where they stand. Every object is
 * decided by its own place, so neighbouring chunks agree. No game classes.
 *
 * Four layers, the tallest first: the giants; the canopy; smaller trees and thickets; undergrowth, saplings, stumps
 * and stones. A layer keeps its distance from the ones before it, so crowns lean into each other but trunks never do.
 * Nothing here ever touches a locked column: near the mountains the old layout (Flora) still stands.
 */
final class ValleyFlora {
   private static final int[] ROCK = {Mat.STONE, Mat.MOSSY_COBBLE, Mat.ANDESITE, Mat.MOSS_CARPET};
   /** Blocks between a chunk and the furthest foot whose crown can reach it, for each layer. */
   private static final int[] CELL = {44, 12, 7, 5}, REACH = {26, 18, 9, 5}, SALT = {900, 901, 902, 903};
   /** How far a layer's feet keep from the feet of the layers before it. */
   private static final double[][] APART = {{}, {7.5}, {5, 3.6}, {3.5, 2.5, 2}};

   private ValleyFlora() {
   }

   /** One object, once decided. */
   private record Placed(Trees.Shape shape, int x, int z, int h) {
   }

   /** What a picker knows of a spot. */
   private static final class Spot {
      final int x, z, h;
      final double r, u, v, woods, crag, way;
      private int ground = Integer.MIN_VALUE;

      Spot(int x, int z, int h, double r, double crag, double way) {
         this.x = x;
         this.z = z;
         this.h = h;
         this.r = r;
         this.crag = crag;
         this.way = way;
         this.u = (Terrain.hash(x, z, 910) & 0xFFFF) / 65536.0;
         this.v = (Terrain.hash(x, z, 911) & 0xFFFF) / 65536.0;
         this.woods = Valley.woods(x, z);
      }

      Trees.Shape of(Trees.Shape[] kind) {
         return kind[(this.h >>> 8) % kind.length];
      }

      int slope() {
         if (this.ground == Integer.MIN_VALUE) {
            this.ground = Terrain.height(this.x, this.z);
         }
         int g = this.ground;
         return Math.max(Math.max(Math.abs(Terrain.height(this.x + 2, this.z) - g), Math.abs(Terrain.height(this.x - 2, this.z) - g)),
               Math.max(Math.abs(Terrain.height(this.x, this.z + 2) - g), Math.abs(Terrain.height(this.x, this.z - 2) - g)));
      }

      double cool() {
         return Valley.cool(this.x, this.z);
      }

      double damp() {
         return Valley.hollow(this.x, this.z);
      }
   }

   static void place(Land.Ground ground, Land.Sink sink) {
      int x0 = ground.x0, z0 = ground.z0;
      if (Valley.crag(x0 + 8, z0 + 8) < -20) {
         return; // the castle's own
      }
      for (int i = 0; i < Terrain.RINGS.length; i++) {
         int[] ring = Terrain.RINGS[i];
         if (Math.abs(ring[0] - x0 - 8) < 28 && Math.abs(ring[1] - z0 - 8) < 28) {
            set(ground, sink, Trees.STONE_RING[i % Trees.STONE_RING.length], ring[0], ring[1], 0, false);
         }
      }
      avenue(ground, sink);
      List<List<Placed>> layers = new ArrayList<>(4);
      for (int layer = 0; layer < 4; layer++) {
         List<Placed> found = new ArrayList<>();
         // the giants are gathered a little further out than they reach, so every later spot sees the ones beside it
         gather(x0, z0, layer, REACH[layer] + (layer == 0 ? 4 : 0), layers, found);
         layers.add(found);
      }
      for (List<Placed> found : layers) {
         for (Placed p : found) {
            set(ground, sink, p.shape, p.x, p.z, p.h >>> 4 & 3, (p.h >>> 6 & 1) == 1);
         }
      }
   }

   private static void gather(int x0, int z0, int layer, int reach, List<List<Placed>> before, List<Placed> found) {
      int cell = CELL[layer], play = Math.max(1, cell * 3 / 4);
      for (int cx = Math.floorDiv(x0 - reach, cell); cx <= Math.floorDiv(x0 + 15 + reach, cell); cx++) {
         for (int cz = Math.floorDiv(z0 - reach, cell) - 1; cz <= Math.floorDiv(z0 + 15 + reach, cell); cz++) {
            int h = Terrain.hash(cx, cz, SALT[layer]);
            // every other row is shifted by half a cell and each foot by its own amount: no grid shows
            int x = cx * cell + (h & 0xFF) % play + cell / 8, z = cz * cell + ((cx & 1) == 0 ? 0 : cell / 2) + (h >> 8 & 0xFF) % play;
            if (x < x0 - reach || x > x0 + 15 + reach || z < z0 - reach || z > z0 + 15 + reach) {
               continue;
            }
            double r = Math.sqrt((double) x * x + (double) z * z);
            if (r > 948 || Valley.locked(x, z)) {
               continue;
            }
            double crag = r > 260 ? 99 : Valley.crag(x, z);
            if (crag < 36) {
               continue; // owner 2026-12-22: no trees at the crag's base
            }
            boolean foot = r > 625 && Valley.edge(x, z) < 0.07;
            if (foot && Terrain.shore(x, z) > 9) {
               continue; // the old layout stands here; only the dry stream beds are dressed anew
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
            if (close) {
               continue;
            }
            double way = ValleyPaths.way(x, z);
            if (way < 3.2) {
               continue;
            }
            Spot spot = new Spot(x, z, Terrain.hash(cx, cz, SALT[layer] + 50), r, crag, way);
            Trees.Shape shape = layer == 0 ? giant(spot) : layer == 1 ? canopy(spot) : layer == 2 ? middle(spot) : low(spot);
            if (shape == null || shape.reach > REACH[layer]) {
               continue;
            }
            int clear = Math.min(6, 1 + shape.reach / 3);
            if (way < 3 + clear || Camps.near(x, z, 9 + clear) || nearRing(x, z, 13 + clear)) {
               continue;
            }
            // nothing leans over the causeway or stands in the avenue
            if (z > 120 && z < 235 && Math.abs(x) < 17 + shape.reach || z >= 235 && r < 450 && way < 15 + shape.reach && shape.top > 5) {
               continue;
            }
            if (r > 700 && touches(shape, x, z)) {
               continue;
            }
            if (shape.top > 3 && spot.slope() > 4) {
               continue;
            }
            found.add(new Placed(shape, x, z, spot.h));
         }
      }
   }

   /** True if any part of a shape could stand over a locked column (checked over its whole square). */
   private static boolean touches(Trees.Shape shape, int x, int z) {
      int n = shape.reach;
      if (Valley.edge(x, z) > 0.6 && Math.hypot(x, z) + n * 1.5 < 940) {
         return false;
      }
      for (int dx = -n; dx <= n; dx++) {
         for (int dz = -n; dz <= n; dz++) {
            if (Valley.locked(x + dx, z + dz)) {
               return true;
            }
         }
      }
      return false;
   }

   private static boolean nearRing(int x, int z, int reach) {
      for (int[] ring : Terrain.RINGS) {
         if (Math.abs(x - ring[0]) <= reach && Math.abs(z - ring[1]) <= reach) {
            return true;
         }
      }
      return false;
   }

   private static void set(Land.Ground ground, Land.Sink sink, Trees.Shape shape, int x, int z, int turns, boolean mirror) {
      if (x + shape.reach < ground.x0 || x - shape.reach > ground.x0 + 15 || z + shape.reach < ground.z0 || z - shape.reach > ground.z0 + 15) {
         return;
      }
      int y0 = ground.at(x, z);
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
         mat = id == Mat.ROCK_A ? ROCK[0] : id == Mat.ROCK_B ? ROCK[1] : id == Mat.ROCK_C ? ROCK[2] : id == Mat.COVER ? ROCK[3] : mat;
         if (mat != Mat.AIR && !(wx * (long) wx + wz * (long) wz >= 700L * 700 && Valley.locked(wx, wz))) {
            sink.add(wx, y, wz, mat);
         }
      }
   }

   // ---- what stands where ----

   /** Thickets: loose clumps of hawthorn and bush, along the woods' edges and here and there in the open. */
   private static boolean thicket(Spot s) {
      double n = Terrain.noise(s.x / 27.0, s.z / 27.0, 182);
      return n > (s.woods > -0.1 ? 0.16 : 0.46);
   }

   /** The tallest: sentinel pines, elder and giant oaks. In the woods or at their edges, never alone in the open. */
   private static Trees.Shape giant(Spot s) {
      if (s.woods < 0.05) {
         // an outcrop of rock breaks the meadow, rarely
         return s.woods < -0.1 && s.u < 0.035 && s.r > 330 ? s.of(Trees.OUTCROP) : null;
      }
      if (s.u > (s.woods < 0.1 ? 0.3 : 0.58)) {
         return s.u > 0.975 ? s.of(Trees.OUTCROP) : null;
      }
      double pine = 0.42 + 1.1 * s.cool() - 0.5 * s.damp();
      return s.v < pine ? s.of(Trees.SENTINEL) : s.v < pine + (1 - pine) * 0.68 ? s.of(Trees.ELDER) : s.of(Trees.AUTUMN_GIANT);
   }

   /** The body of the woods. Evergreens, oaks and birches lead over into one another; willows stand in the hollows. */
   private static Trees.Shape canopy(Spot s) {
      double w = s.woods, damp = s.damp();
      if (w < 0) {
         if (damp > 0.35 && w > -0.32 && s.u < 0.2) {
            return s.of(Trees.WILLOW);
         }
         // copses of birch out in the meadows, and slabs of rock
         if (w < -0.07 && Terrain.noise(s.x / 30.0, s.z / 30.0, 175) > 0.56 && s.crag > 70) {
            return s.u < 0.45 ? s.of(Trees.ASPEN) : null;
         }
         return s.u > 0.994 ? s.of(Trees.BOULDER_BIG) : s.u > 0.988 ? s.of(Trees.SLAB) : null;
      }
      // open at the edge, close in the heart
      if (s.u > Terrain.clamp(0.28 + 2.5 * w) * 0.95) {
         return s.u > 0.992 ? s.of(Trees.BOULDER_BIG) : null;
      }
      if (damp > 0.3 && s.v < 0.75 * damp) {
         return s.of(Trees.WILLOW);
      }
      double q = (Terrain.hash(s.x, s.z, 912) & 0xFFFF) / 65536.0, green = Terrain.clamp(0.24 + 1.5 * s.cool()), birch = Terrain.clamp(0.08 + 1.5 * Valley.pale(s.x, s.z));
      if (q < green) {
         return s.v < 0.4 ? s.of(Trees.DARK_SPRUCE) : s.v < 0.7 ? s.of(Trees.HILL_PINE) : s.of(Trees.DARK_FIR);
      }
      if (q < green + (1 - green) * birch) {
         return s.v < 0.5 ? s.of(Trees.TALL_BIRCH) : s.v < 0.9 ? s.of(Trees.ASPEN) : s.of(Trees.AUTUMN_OAK);
      }
      if (w > 0.12) {
         return s.v < 0.55 ? s.of(Trees.FOREST_OAK) : s.v < 0.75 ? s.of(Trees.AUTUMN_OAK_OLD) : s.v < 0.87 ? s.of(Trees.MAPLE_OLD) : s.of(Trees.AUTUMN_OAK);
      }
      return s.v < 0.4 ? s.of(Trees.AUTUMN_OAK) : s.v < 0.65 ? s.of(Trees.MAPLE) : s.v < 0.85 ? s.of(Trees.AUTUMN_OAK_OLD) : s.of(Trees.FOREST_OAK);
   }

   /** Blossom trees keep to a few places, two or three together. */
   private static boolean blossom(Spot s) {
      return Terrain.noise(s.x / 48.0, s.z / 48.0, 187) > 0.42;
   }

   /** Smaller trees between the great ones, young trees stepping out into the grass, thickets, fallen trunks. */
   private static Trees.Shape middle(Spot s) {
      double w = s.woods;
      if (w < -0.05) {
         if (thicket(s) && s.u < 0.42) {
            return s.v < 0.45 ? s.of(Trees.THORN) : s.of(Trees.GREEN_THICKET);
         }
         // a few blossom trees where the meadow meets the wood
         if (w > -0.13 && s.u > 0.978 && blossom(s)) {
            return s.of(Trees.BLOSSOM);
         }
         return s.u > 0.993 ? s.of(Trees.BOULDER) : null;
      }
      if (w < 0.06) {
         if (s.u > 0.52) {
            return s.u > 0.985 ? s.of(Trees.BOULDER) : s.u > 0.93 && blossom(s) ? s.of(Trees.BLOSSOM) : null;
         }
         return s.v < 0.2 ? s.of(Trees.THORN) : s.v < 0.4 ? s.of(Trees.GREEN_THICKET) : s.v < 0.55 ? s.of(Trees.ASPEN_YOUNG) : s.v < 0.75 ? s.of(Trees.AUTUMN_OAK_YOUNG) : s.cool() > 0 ? s.of(Trees.DARK_FIR) : s.of(Trees.UNDERWOOD);
      }
      if (s.u > 0.56) {
         return s.u > 0.988 ? s.of(Trees.BOULDER) : null;
      }
      double green = Terrain.clamp(0.25 + 1.4 * s.cool());
      if (s.v > 0.93) {
         return (s.h & 1) == 0 || green < 0.4 ? s.of(Trees.LOG_OAK) : s.of(Trees.LOG_SPRUCE);
      }
      if (s.v < green * 0.8) {
         return s.v < green * 0.45 ? s.of(Trees.DARK_FIR) : s.of(Trees.FIR_SAPLING);
      }
      return s.v < 0.45 ? s.of(Trees.UNDERWOOD) : s.v < 0.68 ? s.of(Trees.AUTUMN_OAK_YOUNG) : s.v < 0.8 ? s.of(Trees.ASPEN_YOUNG) : s.of(Trees.MAPLE);
   }

   private static Trees.Shape low(Spot s) {
      double w = s.woods;
      if (w < -0.05) {
         return thicket(s) && s.u < 0.24 ? s.of(Trees.GREEN_THICKET) : s.u > 0.994 ? s.of(Trees.PEBBLE) : null;
      }
      if (s.u < (w < 0.06 ? 0.2 : 0.15)) {
         return s.v < 0.6 ? s.of(Trees.UNDERWOOD) : s.v < 0.8 ? s.of(Trees.OAK_SAPLING) : s.cool() > -0.1 ? s.of(Trees.FIR_SAPLING) : s.of(Trees.GREEN_THICKET);
      }
      return s.u > 0.988 ? s.of(Trees.STUMP_OAK) : s.u > 0.972 ? s.of(Trees.PEBBLE) : null;
   }

   // ---- the avenue ----

   /** The cypresses along the way up to the bridge: x, z, which shape. Pairs of one height, never quite evenly spaced. */
   private static final int[][] AVENUE = avenue();

   private static int[][] avenue() {
      List<double[]> line = new ArrayList<>();
      for (double r = 446; r > 324; r -= 2) {
         double a = Terrain.routeAngle(Terrain.VERDANT_TRAIL, r);
         line.add(new double[] {r * Math.cos(a), r * Math.sin(a)});
      }
      double[] inner = ValleyPaths.inner(Terrain.VERDANT_TRAIL);
      for (int i = 0; i < inner.length; i += 2) {
         line.add(new double[] {inner[i], inner[i + 1]});
      }
      for (int z = 210; z >= 160; z -= 5) {
         line.add(new double[] {0, z});
      }
      List<int[]> out = new ArrayList<>();
      double since = 6, next = 6;
      for (int i = 1; i + 1 < line.size(); i++) {
         double[] a = line.get(i - 1), p = line.get(i), b = line.get(i + 1);
         since += Math.hypot(p[0] - a[0], p[1] - a[1]);
         if (since < next) {
            continue;
         }
         int h = Terrain.hash((int) p[1], 0, 920);
         since = 0;
         next = 11.5 + (h & 3) * 1.2;
         double tx = b[0] - a[0], tz = b[1] - a[1], len = Math.hypot(tx, tz);
         for (int side = -1; side <= 1; side += 2) {
            int k = h >> (side < 0 ? 4 : 8);
            double off = (p[1] < 216 ? 10.5 : 9.5) + (k & 3) * 0.7, on = (k >> 2 & 3) - 1.5;
            int x = (int) Math.round(p[0] - side * off * tz / len + on * tx / len), z = (int) Math.round(p[1] + side * off * tx / len + on * tz / len);
            if (!Camps.near(x, z, 10)) {
               out.add(new int[] {x, z, h >> 12 & 0xFF});
            }
         }
      }
      return out.toArray(new int[0][]);
   }

   private static void avenue(Land.Ground ground, Land.Sink sink) {
      if (ground.z0 < 130 || ground.z0 > 460 || Math.abs(ground.x0) > 220) {
         return;
      }
      for (int[] c : AVENUE) {
         set(ground, sink, Trees.CYPRESS[c[2] % Trees.CYPRESS.length], c[0], c[1], c[0] + c[1] & 3, false);
      }
   }
}
