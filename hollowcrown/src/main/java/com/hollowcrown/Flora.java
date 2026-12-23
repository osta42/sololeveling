package com.hollowcrown;

/**
 * Sets the library's trees, rocks and fallen wood (Trees) down across the region. Every object is decided by its
 * own position, so neighbouring chunks agree and every world gets the same land. No game classes.
 *
 * Forests are laid out the way map builders do it: the giants and old trees first, well apart; grown trees in the
 * gaps; young trees, bushes, logs and stones last; woods broken by open pockets; each kind thinning out towards
 * the edge of its range.
 */
public final class Flora {
   private Flora() {
   }

   /**
    * Above 0 the valley is wooded, below it open meadow. Redesigned 2026-12-21: fewer and larger meadows, placed for a
    * reason: water meadows along the rivers and lake shores, open downs across the middle of the valley; the higher
    * ground towards the mountains keeps its woods.
    */
   public static double woods(int x, int z) {
      double r = Math.sqrt((double) x * x + (double) z * z);
      double w = 0.8 * Terrain.fbm(x / 330.0, z / 330.0, 95, 2) + 0.2 * Terrain.fbm(x / 70.0, z / 70.0, 93, 2) + 0.1;
      w += 0.3 * Terrain.smooth(770, 940, r);
      if (r < Region.RANGE_INNER + 80) {
         double wet = 1 - Terrain.smooth(10, 95, Terrain.shore(x, z));
         if (wet > 0) {
            w -= 0.6 * wet * Terrain.smooth(-0.35, 0.1, Terrain.noise(x / 210.0, z / 210.0, 96));
         }
      }
      for (int[] ring : Terrain.RINGS) {
         w -= 0.6 * (1 - Terrain.smooth(26, 64, Math.hypot(x - ring[0], z - ring[1]))); // the standing stones stand in the open
      }
      return w;
   }

   /**
    * Above about 0.3 a wood stands on the castle's own meadow (inside the old palace ring); the groves there, their
    * floor and the pictures all read this one number.
    */
   public static double castleWood(int x, int z) {
      return Terrain.noise(x / 52.0, z / 52.0, 430);
   }

   private static final int[] ROCK_VALLEY = {Mat.STONE, Mat.MOSSY_COBBLE, Mat.ANDESITE, Mat.MOSS_CARPET};
   private static final int[] ROCK_FROST = {Mat.STONE, Mat.ANDESITE, Mat.COBBLE, Mat.of(Mat.SNOW_LAYERS, 2)};
   private static final int[] ROCK_EMBER = {Mat.SMOOTH_BASALT, Mat.BLACKSTONE, Mat.of(Mat.BASALT, 0), Mat.AIR};
   private static final int[] ROCK_VERDANT = {Mat.STONE, Mat.MOSSY_COBBLE, Mat.MOSS, Mat.MOSS_CARPET};
   private static final int[] ROCK_WASTE = {Mat.TUFF, Mat.COBBLED_DEEPSLATE, Mat.ANDESITE, Mat.ASH_CARPET};
   private static final int[] ROCK_WEST = {Mat.STONE, Mat.ANDESITE, Mat.COBBLE, Mat.AIR};

   /** What stands at one spot, once decided. */
   private static final class Spot {
      final int x, z, h;
      final double r, rise;
      final boolean rocky, valley;
      final int theme;
      private int ground = Integer.MIN_VALUE, slope = -1;

      Spot(int x, int z, int h) {
         this.x = x;
         this.z = z;
         this.h = h;
         this.r = Math.sqrt((double) x * x + (double) z * z);
         this.rise = Terrain.mountain(x, z);
         this.rocky = Land.rocky(x, z, this.rise);
         this.valley = this.r < Land.VALLEY_GROUND;
         this.theme = Terrain.theme(x, z);
      }

      int ground() {
         if (this.ground == Integer.MIN_VALUE) {
            this.ground = Terrain.oldHeight(this.x, this.z);
         }
         return this.ground;
      }

      /** The greatest difference in height two blocks away. */
      int slope() {
         if (this.slope < 0) {
            int g = this.ground();
            this.slope = Math.max(Math.max(Math.abs(Terrain.oldHeight(this.x + 2, this.z) - g), Math.abs(Terrain.oldHeight(this.x - 2, this.z) - g)),
                  Math.max(Math.abs(Terrain.oldHeight(this.x, this.z + 2) - g), Math.abs(Terrain.oldHeight(this.x, this.z - 2) - g)));
         }
         return this.slope;
      }

      /** A number from 0 to 1 that is this spot's own, different for each `n`. */
      double roll(int n) {
         return (Terrain.hash(this.x, this.z, 400 + n) & 0xFFFF) / 65536.0;
      }

      Trees.Shape of(Trees.Shape[] kind) {
         return kind[(this.h >>> 8) % kind.length];
      }
   }

   private interface Picker {
      /** The shape to stand at this spot, or null. */
      Trees.Shape pick(Spot spot);
   }

   /** True where a shape of the old layout may still stand: on the mountains, or near enough to them. */
   static boolean reaches(int x0, int z0) {
      return Valley.edge(x0 + 8, z0 + 8) < 1;
   }

   /** Old shapes that touch a locked column, by their place: they stay whole, also where they lean out over the valley. */
   private static final java.util.concurrent.ConcurrentHashMap<Key, Boolean> KEPT = new java.util.concurrent.ConcurrentHashMap<>();

   /** The golden larches: none may stand free in the green valley. */
   private static final java.util.Set<Trees.Shape> GOLD = java.util.stream.Stream.of(Trees.LARCH, Trees.LARCH_YOUNG).flatMap(java.util.Arrays::stream).collect(java.util.stream.Collectors.toSet());

   private record Key(Trees.Shape shape, int x, int z) {
   }

   /** Whether a shape of the old layout still stands on the valley side of the line: near the mountains all do, further in only those that reach a locked column. */
   private static boolean kept(Trees.Shape shape, int x, int z, int turns, boolean mirror) {
      if (Valley.locked(x, z) || Valley.edge(x, z) < 0.04 && !GOLD.contains(shape)) {
         return true;
      }
      return KEPT.computeIfAbsent(new Key(shape, x, z), k -> {
         for (int i = 0; i < shape.x.length; i++) {
            int dx = mirror ? -shape.x[i] : shape.x[i], dz = shape.z[i];
            for (int t = 0; t < turns; t++) {
               int old = dx;
               dx = -dz;
               dz = old;
            }
            if (Valley.locked(x + dx, z + dz)) {
               return true;
            }
         }
         return false;
      });
   }

   /** The old layout: everything on the mountains and at their foot. `now` is the valley side of a chunk on the line, or null. */
   static void place(Land.Ground ground, Land.Ground now, Land.Sink sink) {
      long nx = Math.min(Math.abs(ground.x0), Math.abs(ground.x0 + 15)), nz = Math.min(Math.abs(ground.z0), Math.abs(ground.z0 + 15));
      if (nx * nx + nz * nz < (long) (Region.PALACE - 40) * (Region.PALACE - 40)) {
         return; // the palace grounds are the palace's
      }
      scatter(ground, now, sink, 58, 26, 500, Flora::giant);
      scatter(ground, now, sink, 17, 18, 501, Flora::grown);
      scatter(ground, now, sink, 8, 9, 502, Flora::young);
      scatter(ground, now, sink, 5, 5, 503, Flora::small);
   }

   private static void scatter(Land.Ground ground, Land.Ground now, Land.Sink sink, int cell, int reach, int salt, Picker picker) {
      int x0 = ground.x0, z0 = ground.z0;
      for (int cx = Math.floorDiv(x0 - reach, cell); cx <= Math.floorDiv(x0 + 15 + reach, cell); cx++) {
         for (int cz = Math.floorDiv(z0 - reach, cell); cz <= Math.floorDiv(z0 + 15 + reach, cell); cz++) {
            int h = Terrain.hash(cx, cz, salt);
            int x = cx * cell + (h & 0xFF) % cell, z = cz * cell + (h >> 8 & 0xFF) % cell;
            long d2 = (long) x * x + (long) z * z;
            if (d2 > (long) (Region.FOG_WALL - 10) * (Region.FOG_WALL - 10) || d2 < (long) (Region.PALACE + 24) * (Region.PALACE + 24)) {
               continue;
            }
            // the roads to the four palace gates stay open, so the gates can be seen from the forest
            if (d2 < (long) (Region.PALACE + 140) * (Region.PALACE + 140) && Terrain.trail(x, z) < 15) {
               continue;
            }
            Spot spot = new Spot(x, z, Terrain.hash(cx, cz, salt + 50));
            Trees.Shape shape = picker.pick(spot);
            if (shape == null || shape.reach > reach) {
               continue;
            }
            // nothing on the camps, the trails, the water or the lava
            int clear = Math.min(6, 2 + shape.reach / 3);
            if (Camps.near(x, z, 9 + clear) || Terrain.trail(x, z) < 3 + clear) {
               continue;
            }
            if (nearRing(x, z, 13 + clear)) {
               continue;
            }
            if (spot.valley && spot.r < Region.RANGE_INNER + 80 && Terrain.shore(x, z) < 2 + clear) {
               continue;
            }
            if (spot.valley && Terrain.oldWater(x, z) != Terrain.NO_WATER) {
               continue;
            }
            if (spot.theme == Terrain.T_EMBER && (Terrain.lava(x, z) != Terrain.NO_WATER || Terrain.lava(x + 5, z) != Terrain.NO_WATER || Terrain.lava(x - 5, z) != Terrain.NO_WATER
                  || Terrain.lava(x, z + 5) != Terrain.NO_WATER || Terrain.lava(x, z - 5) != Terrain.NO_WATER)) {
               continue;
            }
            int[] rock = !spot.rocky ? (spot.valley ? ROCK_VALLEY : ROCK_WASTE) : spot.theme == Terrain.T_FROST ? ROCK_FROST : spot.theme == Terrain.T_EMBER ? ROCK_EMBER
                  : spot.theme == Terrain.T_VERDANT ? ROCK_VERDANT : ROCK_WEST;
            set(ground, now, sink, shape, x, z, spot.ground(), spot.h >>> 4 & 3, (spot.h >>> 6 & 1) == 1, rock);
         }
      }
   }

   private static boolean nearRing(int x, int z, int reach) {
      for (int[] ring : Terrain.RINGS) {
         if (Math.abs(x - ring[0]) <= reach && Math.abs(z - ring[1]) <= reach) {
            return true;
         }
      }
      return false;
   }

   /** Sets a shape down, turned and mirrored; only the blocks that fall in this chunk. */
   private static void set(Land.Ground ground, Land.Ground now, Land.Sink sink, Trees.Shape shape, int x, int z, int y0, int turns, boolean mirror, int[] rock) {
      boolean all = now == null || kept(shape, x, z, turns, mirror);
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
         boolean open = now != null && !Valley.locked(wx, wz);
         if (open && !all) {
            continue;
         }
         int y = y0 + 1 + shape.y[i];
         if (shape.lies) {
            int local = (open ? now : ground).at(wx, wz);
            if (Math.abs(local - y0) > 2) {
               continue;
            }
            y = local + 1 + shape.y[i];
         }
         int mat = Mat.turn(shape.mat[i], turns, mirror), id = Mat.id(mat);
         if (id == Mat.ROCK_A) {
            mat = rock[0];
         } else if (id == Mat.ROCK_B) {
            mat = rock[1];
         } else if (id == Mat.ROCK_C) {
            mat = rock[2];
         } else if (id == Mat.COVER) {
            mat = rock[3];
         }
         // no root or branch stands in a mountain stream or a pool of Verdant's falls
         if (mat != Mat.AIR && (open || y > Terrain.streamWater(wx, wz))) {
            sink.add(wx, y, wz, mat);
         }
      }
   }

   // ---- what grows where ----

   /** How thick Frost's trees stand here: none above the tree line, thinning as it nears. */
   private static double frostTrees(Spot s) {
      double line = Land.snowLine(s.x, s.z) + 60;
      return Terrain.clamp((line - s.ground()) / 45.0) * Terrain.clamp(0.35 + 0.9 * Terrain.fbm(s.x / 80.0, s.z / 80.0, 410, 2) + 0.4);
   }

   private static double verdantTrees(Spot s) {
      return Terrain.smooth(0.4, 0.68, Terrain.strength(s.x, s.z, Terrain.T_VERDANT)) * Terrain.clamp(0.75 + 0.6 * Terrain.fbm(s.x / 70.0, s.z / 70.0, 411, 2));
   }

   /** True inside an aspen copse: tight stands of five to nine trees out in the meadows. */
   private static boolean copse(int x, int z) {
      return Terrain.noise(x / 30.0, z / 30.0, 175) > 0.5;
   }

   /** True inside a thicket: hawthorns and bushes in loose clumps out on the open meadow (foliage pass, 2026-12-23). */
   public static boolean thicket(int x, int z) {
      return Terrain.noise(x / 27.0, z / 27.0, 182) > 0.42;
   }

   /** How near the castle a spot of the valley is: 1 out to 440 blocks, 0 from 700. Its woods there carry the castle's tall dark trees. */
   private static double castle(Spot s) {
      return 1 - Terrain.smooth(440, 700, s.r);
   }

   /** The rare giants and crags, a long way apart. */
   private static Trees.Shape giant(Spot s) {
      double u = s.roll(0);
      if (!s.rocky) {
         if (s.valley) {
            double w = woods(s.x, s.z);
            double near = castle(s);
            if (w > 0.1) {
               // round the castle sentinel pines and elder oaks stand over the autumn woods (foliage pass, 2026-12-23)
               double q = s.roll(2);
               return u < 0.5 + 0.3 * near ? (q < 0.6 * near ? s.of(Trees.SENTINEL) : q < 0.85 * near ? s.of(Trees.ELDER) : s.of(Trees.AUTUMN_GIANT)) : null;
            }
            if (w > -0.04 && u < 0.3 * near) {
               return s.of(Trees.SENTINEL); // and singly at the woods' edges
            }
            // in the meadows crags are rare
            if (w < -0.08) {
               return u < 0.05 ? s.of(Trees.OUTCROP) : null; // no lone giant trees (owner's form, 2026-12-21)
            }
            return null;
         }
         return u < 0.2 ? s.of(Trees.DEAD_BIG) : u < 0.32 ? s.of(Trees.OUTCROP) : null;
      }
      return switch (s.theme) {
         case Terrain.T_FROST -> u < 0.7 * frostTrees(s) && s.slope() <= 4 ? s.of(Trees.SPRUCE_OLD) : u > 0.85 && s.slope() <= 3 ? s.of(Trees.OUTCROP) : null;
         case Terrain.T_VERDANT -> u < 0.85 * verdantTrees(s) && s.slope() <= 4 ? s.of(Trees.JUNGLE_GIANT) : null;
         case Terrain.T_EMBER -> u < 0.25 && s.slope() <= 2 ? s.of(Trees.CHARRED_BIG) : u < 0.5 && s.slope() <= 2 ? s.of(Trees.BASALT_COLUMNS) : null;
         default -> u < 0.3 && s.slope() <= 3 ? s.of(Trees.OUTCROP) : null;
      };
   }

   /** Grown and old trees, the body of every forest. */
   private static Trees.Shape grown(Spot s) {
      double u = s.roll(0), v = s.roll(1);
      if (!s.rocky) {
         if (s.valley) {
            double w = woods(s.x, s.z);
            if (w < -0.04) {
               // open meadow: aspen copses, a slab of rock on a knoll
               if (copse(s.x, s.z)) {
                  return v < 0.6 ? s.of(Trees.ASPEN) : null;
               }
               // willows lean over the water meadows' banks (foliage pass, 2026-12-23)
               if (s.r < Region.RANGE_INNER + 80 && v < 0.3 && Terrain.shore(s.x, s.z) < 21) {
                  return s.of(Trees.WILLOW);
               }
               return u > 0.9 && Terrain.knoll(s.x, s.z) > 0.55 ? s.of(Trees.SLAB) : u > 0.99 ? s.of(Trees.BOULDER_BIG) : null;
            }
            if (u > Terrain.clamp(0.2 + 2.2 * w)) {
               return w < 0 && u > 0.985 ? s.of(Trees.BOULDER_BIG) : null;
            }
            // round the castle tall dark conifers stand among the autumn trees (foliage pass, 2026-12-23)
            double q = s.roll(2), near = castle(s);
            if (q < 0.36 * near) {
               return q < 0.1 * near ? s.of(Trees.SENTINEL) : q < 0.27 * near ? s.of(Trees.DARK_SPRUCE) : s.of(Trees.DARK_FIR);
            }
            // near Ember the forest has burnt; near Frost it turns to spruce
            double edge = Terrain.smooth(790, 950, s.r);
            if (s.theme == Terrain.T_EMBER && v < edge * 0.9) {
               return v < edge * 0.5 ? s.of(Trees.CHARRED) : null;
            }
            if (s.theme == Terrain.T_FROST && v < edge * 0.8) {
               return s.of(Trees.SPRUCE);
            }
            double a = Land.autumn(s.x, s.z);
            if (a < -0.12) {
               return v < 0.8 ? s.of(Trees.ASPEN) : s.of(Trees.AUTUMN_OAK);
            }
            if (a > 0.14) {
               return v < 0.45 ? s.of(Trees.MAPLE_OLD) : v < 0.8 ? s.of(Trees.MAPLE) : s.of(Trees.AUTUMN_OAK);
            }
            return v < 0.4 ? s.of(Trees.AUTUMN_OAK_OLD) : v < 0.85 ? s.of(Trees.AUTUMN_OAK) : s.of(Trees.MAPLE);
         }
         // the Greywaste: dead trees in loose stands, thickest towards the mountains, boulders between
         double stand = Terrain.fbm(s.x / 140.0, s.z / 140.0, 412, 2) + 0.25 * (1 - Terrain.smooth(1500, 2600, s.r));
         return u < 0.1 + 0.35 * Terrain.clamp(stand) ? (v < 0.75 ? s.of(Trees.DEAD) : s.of(Trees.DEAD_BROKEN)) : u > 0.95 ? s.of(Trees.BOULDER_BIG) : null;
      }
      switch (s.theme) {
         case Terrain.T_FROST:
            return u < 0.9 * frostTrees(s) && s.slope() <= 6 ? (v < 0.5 ? s.of(Trees.SPRUCE) : s.of(Trees.FIR)) : u > 0.93 && s.slope() <= 3 ? s.of(Trees.BOULDER_BIG) : null;
         case Terrain.T_VERDANT:
            return u < 0.8 * verdantTrees(s) && s.slope() <= 5 ? (v < 0.12 && s.slope() <= 1 ? s.of(Trees.WILLOW) : s.of(Trees.JUNGLE)) : u > 0.95 && s.slope() <= 3 ? s.of(Trees.BOULDER_BIG) : null;
         case Terrain.T_EMBER:
            return s.slope() > 2 ? null : u < 0.07 ? s.of(Trees.CHARRED) : u < 0.14 ? s.of(Trees.BASALT_COLUMNS) : u < 0.2 ? s.of(Trees.BOULDER_BIG) : null;
         default:
            // golden larches on the shoulders' lower slopes
            double larch = Terrain.clamp((250 - s.ground()) / 90.0) * Terrain.clamp(0.4 + Terrain.fbm(s.x / 75.0, s.z / 75.0, 413, 2));
            return u < larch && s.slope() <= 5 ? s.of(Trees.LARCH) : u > 0.95 && s.slope() <= 3 ? s.of(Trees.BOULDER_BIG) : null;
      }
   }

   /** Young trees and the middle-sized things that fill the gaps. */
   private static Trees.Shape young(Spot s) {
      double u = s.roll(0), v = s.roll(1);
      // boulder fields under the faces (owner's form): rocks gather in patches on the gentler ground of the range
      if (s.rocky && s.theme != Terrain.T_EMBER && s.slope() <= 3 && Terrain.noise(s.x / 38.0, s.z / 38.0, 420) > 0.42) {
         return u < 0.3 ? s.of(Trees.BOULDER) : u < 0.38 ? s.of(Trees.BOULDER_BIG) : null;
      }
      if (!s.rocky) {
         if (s.valley) {
            double w = woods(s.x, s.z);
            if (w < -0.04) {
               if (copse(s.x, s.z)) {
                  return v < 0.4 ? s.of(Trees.ASPEN) : v < 0.8 ? s.of(Trees.ASPEN_YOUNG) : null;
               }
               if (thicket(s.x, s.z) && u < 0.45) {
                  return v < 0.45 ? s.of(Trees.HAWTHORN) : s.of(Trees.MEADOW_BUSH);
               }
               return u > 0.992 ? s.of(Trees.BOULDER) : u > 0.98 ? s.of(Trees.LOG_OAK) : null;
            }
            // the wood's edge is feathered: young trees step out into the grass
            if (u > Terrain.clamp(0.12 + 1.5 * w) + (w < 0.03 ? 0.1 : 0)) {
               return w < 0 && u > 0.985 ? s.of(Trees.BOULDER) : null;
            }
            double edge = Terrain.smooth(790, 950, s.r);
            if (s.theme == Terrain.T_EMBER && v < edge * 0.9) {
               return v < edge * 0.35 ? s.of(Trees.CHARRED) : v < edge * 0.5 ? s.of(Trees.LOG_CHARRED) : null;
            }
            if (s.theme == Terrain.T_FROST && v < edge * 0.8) {
               return v < edge * 0.5 ? s.of(Trees.FIR) : s.of(Trees.FIR_YOUNG);
            }
            double a = Land.autumn(s.x, s.z);
            if (v > 0.9) {
               return s.of(Trees.LOG_OAK);
            }
            if (a < -0.12) {
               return v < 0.55 ? s.of(Trees.ASPEN) : v < 0.8 ? s.of(Trees.ASPEN_YOUNG) : s.of(Trees.AUTUMN_OAK_YOUNG);
            }
            return a > 0.14 ? (v < 0.5 ? s.of(Trees.MAPLE) : s.of(Trees.AUTUMN_OAK_YOUNG)) : v < 0.45 ? s.of(Trees.AUTUMN_OAK_YOUNG) : v < 0.7 ? s.of(Trees.MAPLE) : s.of(Trees.ASPEN_YOUNG);
         }
         double stand = Terrain.fbm(s.x / 140.0, s.z / 140.0, 412, 2) + 0.25 * (1 - Terrain.smooth(1500, 2600, s.r));
         double t = 0.03 + 0.14 * Terrain.clamp(stand);
         return u < t ? (v < 0.5 ? s.of(Trees.DEAD_SMALL) : v < 0.75 ? s.of(Trees.DEAD_BROKEN) : s.of(Trees.LOG_DEAD)) : u > 0.975 ? s.of(Trees.BOULDER) : null;
      }
      switch (s.theme) {
         case Terrain.T_FROST: {
            double f = frostTrees(s);
            // at the tree line only bent scrub is left
            if (f > 0 && f < 0.3 && u < 0.3 && s.slope() <= 5) {
               return v < 0.7 ? s.of(Trees.KRUMMHOLZ) : s.of(Trees.SNAG);
            }
            return u < 0.75 * f && s.slope() <= 7 ? (v < 0.45 ? s.of(Trees.FIR) : v < 0.8 ? s.of(Trees.FIR_YOUNG) : v < 0.9 ? s.of(Trees.SNAG) : s.of(Trees.LOG_SPRUCE))
                  : u > 0.95 && s.slope() <= 4 ? s.of(Trees.BOULDER) : u > 0.9 && Math.hypot(s.x - Terrain.GLACIER_X, s.z - Terrain.GLACIER_Z) < 100 && s.slope() <= 2 ? s.of(Trees.ICE_SHARDS) : null;
         }
         case Terrain.T_VERDANT:
            return u < 0.8 * verdantTrees(s) && s.slope() <= 6 ? (v < 0.5 ? s.of(Trees.JUNGLE_YOUNG) : v < 0.75 ? s.of(Trees.GREEN_BUSH) : v < 0.85 ? s.of(Trees.BAMBOO) : v < 0.93 ? s.of(Trees.LOG_JUNGLE) : s.of(Trees.BOULDER))
                  : null;
         case Terrain.T_EMBER:
            return s.slope() > 3 ? null : u < 0.04 ? s.of(Trees.CHARRED) : u < 0.07 ? s.of(Trees.LOG_CHARRED) : u < 0.14 ? s.of(Trees.BOULDER) : u < 0.17 ? s.of(Trees.BASALT_COLUMNS) : null;
         default: {
            double larch = Terrain.clamp((270 - s.ground()) / 90.0) * Terrain.clamp(0.4 + Terrain.fbm(s.x / 75.0, s.z / 75.0, 413, 2));
            return u < 0.7 * larch && s.slope() <= 6 ? (v < 0.6 ? s.of(Trees.LARCH_YOUNG) : s.of(Trees.LARCH)) : u > 0.95 && s.slope() <= 4 ? s.of(Trees.BOULDER) : null;
         }
      }
   }

   /** Bushes, stumps and stones. */
   private static Trees.Shape small(Spot s) {
      double u = s.roll(0), v = s.roll(1);
      if (!s.rocky) {
         if (s.valley) {
            double w = woods(s.x, s.z);
            if (Terrain.theme(s.x, s.z) == Terrain.T_EMBER && s.r > 870) {
               return u < 0.02 ? s.of(Trees.PEBBLE) : null;
            }
            if (w < -0.07 && thicket(s.x, s.z) && u < 0.3) {
               return s.of(Trees.MEADOW_BUSH);
            }
            if (Math.abs(w) < 0.07 && u < 0.2) {
               return s.of(Trees.AUTUMN_BUSH); // bushes along the wood's edge
            }
            return u < 0.1 * Terrain.clamp(0.3 + 2 * w) ? s.of(Trees.AUTUMN_BUSH) : u > 0.985 ? s.of(Trees.STUMP_OAK) : u > 0.965 ? s.of(Trees.PEBBLE) : null;
         }
         return u < 0.012 ? s.of(Trees.STUMP_DEAD) : u < 0.045 ? s.of(Trees.PEBBLE) : null;
      }
      switch (s.theme) {
         case Terrain.T_FROST:
            return u < 0.05 && s.slope() <= 3 ? s.of(Trees.PEBBLE) : null;
         case Terrain.T_VERDANT:
            return u < 0.22 * verdantTrees(s) && s.slope() <= 5 ? s.of(Trees.GREEN_BUSH) : u > 0.96 && s.slope() <= 3 ? s.of(Trees.PEBBLE) : null;
         case Terrain.T_EMBER:
            return u < 0.06 && s.slope() <= 2 ? s.of(Trees.PEBBLE) : null;
         default:
            return u < 0.05 && s.slope() <= 3 ? s.of(Trees.PEBBLE) : null;
      }
   }
}
