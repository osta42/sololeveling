package com.hollowcrown;

import it.unimi.dsi.fastutil.longs.Long2FloatOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.ToDoubleFunction;

/** The campaign's places and the road between them: what each needs, and the best spot for it on a seed's land (SeedFinder). */
final class SeedFinderPlaces {
   // ---- thresholds, all in blocks unless said otherwise ----
   /** A place may stand this far off the west-east line, as a share of its distance from 0,0. */
   static final double SIDEWAYS = 0.2;
   /** First look: points this far apart, in biomes only; a place needs this many of them that could hold it. */
   static final int ROUGH_STEP = 300, ROUGH_POINTS = 3;
   /** First look at the road: cells this wide; more sea cells in a row than this and the seed is dropped. */
   static final int ROUGH_ROAD_STEP = 256, ROUGH_ROAD_SEA = 0;
   /** Second look: squares this wide are dropped by their middle; what is left is searched closely. */
   static final int TILE = 160;
   /** The best spots by level ground and biome that get their surroundings judged, and how far apart they must be. */
   static final int SPOTS = 24, SPOT_GAP = 150;
   /** The best of those measured block for block, points a side, and how many good ones are enough. */
   static final int EXACT_TRIES = 6, EXACT_SIDE = 7, EXACT_KEEP = 2;
   /** The quick ground is smoother than the real one: it may not be rougher than this share of what is allowed. */
   static final double QUICK_RANGE = 1.0;
   /** Of the exact points, this many of the highest and of the lowest are left out of the range (a boulder, a hole). */
   static final int EXACT_TRIM = 2;

   static final int TOWN_WATER_NEAR = 60, TOWN_WATER_FAR = 250;
   static final boolean TOWN_NEEDS_WATER = true;
   static final int HILLS_NEAR = 400, HILLS_FAR = 1500, HILLS_FULL = 70, HILLS_LEAST = 15;
   static final double HILLS_WRONG_SIDE = 0.6;
   static final int PIT_NEAR = 250, PIT_FAR = 800, PIT_RISE_LEAST = 10, PIT_RISE_FULL = 30;
   static final int VIEW_NEAR = 120, VIEW_FAR = 600, VIEW_RISE = 14;
   static final int DYERS_WATER_NEAR = 55, DYERS_WATER_FAR = 160, CLIFF_NEAR = 80, CLIFF_FAR = 450, CLIFF_FULL = 30;
   static final boolean DYERS_NEED_WATER = true;
   static final int YARD_RIM_NEAR = 110, YARD_RIM_FAR = 400, YARD_RELIEF_FULL = 70;
   /** Nearer than this the fog wall's blend reshapes the land, so the sampled height is not what the world has. */
   static final int CAMP_TRUE_FROM = Region.FOG_WALL + Region.BLEND + 50;

   static final int ROAD_STEP = 64, ROAD_FINE = 16, ROAD_WATER_MOST = 200, ROAD_CELLS_MOST = 60000;
   /** What the road-finder pays: a block of water, and each block climbed or dropped, in blocks of flat walking. */
   static final double ROAD_WATER_COST = 12, ROAD_CLIMB_COST = 4, ROAD_HASTE = 1.25;
   static final int ROAD_CLIMB_FULL = 45, ROAD_BIOMES_FULL = 25, ROAD_BIOME_LENGTH = 64;

   enum Place {
      //          weight  from   to     side  half  range  (half: half the side of its level ground)
      THREESCORE("Threescore", 25, 30020, 30600, 6000, 55, 8, k -> k.town),
      EMPTYFOLD("Emptyfold", 14, 24500, 26500, 5000, 45, 8, k -> k.steppe),
      MADDER("Madder", 16, 18500, 21000, 4000, 50, 12, k -> k.dyers),
      YARD("Casting Yard", 15, 11000, 14000, 2600, 60, 12, k -> k.yard),
      CAMP("Camp", 7, 3100, 3500, 500, 40, 10, k -> k.camp);

      final String title;
      final double weight;
      final int from, to, side, half, range;
      final ToDoubleFunction<SeedFinderBiomes.Kind> suits;

      Place(String title, double weight, int from, int to, int side, int half, int range, ToDoubleFunction<SeedFinderBiomes.Kind> suits) {
         this.title = title;
         this.weight = weight;
         this.from = from;
         this.to = to;
         this.side = side;
         this.half = half;
         this.range = range;
         this.suits = suits;
      }

      boolean holds(int x, int z) {
         double r = Math.hypot(x, z);
         return x < 0 && r >= this.from && r <= this.to && Math.abs(z) < this.side && Math.abs(z) <= r * SIDEWAYS;
      }
   }

   static final double PIT_WEIGHT = 8, ROAD_WEIGHT = 15;

   static final class Spot {
      int x, z, y;
      String biome = "";
      double score;
      final Map<String, Object> parts = new LinkedHashMap<>();

      Spot(int x, int z) {
         this.x = x;
         this.z = z;
      }

      Spot part(String name, double value) {
         this.parts.put(name, Math.round(value * 100) / 100.0);
         return this;
      }

      double get(String name) {
         return this.parts.get(name) instanceof Number n ? n.doubleValue() : 0;
      }

      String told() {
         StringBuilder out = new StringBuilder();
         this.parts.forEach((k, v) -> out.append(out.isEmpty() ? "" : ", ").append(k).append(' ').append(v));
         return out.toString();
      }
   }

   static final class Road {
      double score, waterShare;
      int length, longestWater, worstClimb, biomes;
      final List<int[]> line = new ArrayList<>();
      String told = "";
   }

   static final class Result {
      long seed;
      /** Null when the seed has every place and a dry road. */
      String failed;
      double total;
      final Map<String, Spot> spots = new LinkedHashMap<>();
      Road road;
      String fingerprint;
   }

   private SeedFinderPlaces() {
   }

   private static double unit(double value) {
      return Math.max(0, Math.min(1, value));
   }

   // ---- first look: biomes only, before the seed is bound (any thread) ----

   /** Why the seed is dropped, or null; score[0] gets a rough mark to sort the rest by. */
   static String rough(SeedFinderLand land, double[] score) {
      Place[] order = {Place.CAMP, Place.YARD, Place.MADDER, Place.EMPTYFOLD, Place.THREESCORE};
      Map<Place, int[]> middle = new HashMap<>();
      for (Place place : order) {
         int step = place == Place.CAMP ? 100 : ROUGH_STEP, good = 0, all = 0;
         double sum = 0, nearest = Double.MAX_VALUE;
         for (int x = -place.to; x <= -place.from + place.to / 20; x += step) {
            for (int z = -place.side; z <= place.side; z += step) {
               if (!place.holds(x, z)) {
                  continue;
               }
               all++;
               double suits = place.suits.applyAsDouble(land.roughKind(x, z));
               sum += suits;
               if (suits >= 0.5) {
                  good++;
                  if (Math.abs(z) < nearest) {
                     nearest = Math.abs(z);
                     middle.put(place, new int[]{x, z});
                  }
               }
            }
         }
         if (good < ROUGH_POINTS) {
            return "no land for " + place.title;
         }
         score[0] += place.weight * unit(sum / all * 2);
      }
      Place[] way = Place.values();
      for (int i = 0; i + 1 < way.length; i++) {
         int[] a = middle.get(way[i]), b = middle.get(way[i + 1]);
         List<int[]> line = path(a[0], a[1], b[0], b[1], ROUGH_ROAD_STEP, (x, z) -> land.roughKind(x, z).sea ? 0 : 100);
         int run = 0;
         for (int[] p : line) {
            run = land.roughKind(p[0], p[1]).sea ? run + 1 : 0;
            if (run > ROUGH_ROAD_SEA) {
               return "sea before " + way[i + 1].title;
            }
         }
      }
      return null;
   }

   // ---- second look: the bound seed, points shared over the threads ----

   static Result judge(SeedFinderLand land) {
      Result result = new Result();
      result.seed = land.seed;
      result.fingerprint = land.fingerprint();
      Map<Place, List<Spot>> found = new HashMap<>();
      for (Place place : new Place[]{Place.CAMP, Place.YARD, Place.EMPTYFOLD, Place.MADDER, Place.THREESCORE}) {
         List<Spot> spots = search(land, place);
         if (spots.isEmpty()) {
            result.failed = "no spot for " + place.title;
            return result;
         }
         found.put(place, spots);
      }
      Spot town = null, pit = null;
      for (Spot spot : found.get(Place.THREESCORE)) {
         pit = pit(land, spot);
         if (pit != null) {
            town = spot;
            break;
         }
      }
      if (town == null) {
         result.failed = "no spot for the Toll Pit";
         return result;
      }
      result.spots.put("Threescore", town);
      result.spots.put("Toll Pit", pit);
      for (Place place : new Place[]{Place.EMPTYFOLD, Place.MADDER, Place.YARD, Place.CAMP}) {
         result.spots.put(place.title, found.get(place).get(0));
      }
      result.road = road(land, new ArrayList<>(result.spots.values()));
      result.total = PIT_WEIGHT * pit.score + ROAD_WEIGHT * result.road.score;
      for (Place place : Place.values()) {
         result.total += place.weight * result.spots.get(place.title).score;
      }
      if (result.road.longestWater > ROAD_WATER_MOST) {
         result.failed = "a water crossing of " + result.road.longestWater + " blocks";
      }
      return result;
   }

   /** The best spots for a place, best first, measured block for block. */
   private static List<Spot> search(SeedFinderLand land, Place place) {
      int lattice = place.half / 2; // five points a side over the level ground
      int x0 = -place.to, z0 = -place.side;
      int tilesX = (int) Math.ceil((place.to - place.from * Math.sqrt(1 - SIDEWAYS * SIDEWAYS)) / TILE), tilesZ = 2 * place.side / TILE + 1;
      Map<Long, Double> heights = new ConcurrentHashMap<>();
      List<Spot> all = java.util.Collections.synchronizedList(new ArrayList<>());
      SeedFinderLand.each(tilesX * tilesZ, t -> {
         int tx = x0 + t % tilesX * TILE, tz = z0 + t / tilesX * TILE;
         if (place.suits.applyAsDouble(land.kind(tx + TILE / 2, tz + TILE / 2)) <= 0) {
            return;
         }
         for (int i = Math.ceilDiv(tx - x0, lattice); x0 + i * lattice < tx + TILE; i++) {
            for (int j = Math.ceilDiv(tz - z0, lattice); z0 + j * lattice < tz + TILE; j++) {
               int x = x0 + i * lattice, z = z0 + j * lattice;
               if (!place.holds(x, z)) {
                  continue;
               }
               double low = Double.MAX_VALUE, high = -Double.MAX_VALUE;
               for (int a = -2; a <= 2 && high - low <= place.range * QUICK_RANGE; a++) {
                  for (int b = -2; b <= 2; b++) {
                     long key = (long) (i + a) << 32 ^ (j + b) & 0xFFFFFFFFL;
                     Double h = heights.get(key);
                     if (h == null) {
                        h = land.height(x0 + (i + a) * lattice, z0 + (j + b) * lattice);
                        heights.put(key, h);
                     }
                     low = Math.min(low, h);
                     high = Math.max(high, h);
                  }
               }
               if (low < SeedFinderLand.WATER_BELOW + 1 || high - low > place.range * QUICK_RANGE) {
                  continue;
               }
               double suits = place.suits.applyAsDouble(land.kind(x, z));
               if (suits > 0) {
                  Spot spot = new Spot(x, z).part("biome", suits).part("level", 1 - (high - low) / (place.range * QUICK_RANGE) * 0.7);
                  spot.score = suits * 0.6 + spot.get("level") * 0.4 - Math.abs(z) / (double) place.side * 0.05;
                  all.add(spot);
               }
            }
         }
      });
      List<Spot> best = new ArrayList<>();
      all.sort(order());
      for (Spot spot : all) {
         if (best.size() < SPOTS && best.stream().allMatch(s -> Math.hypot(s.x - spot.x, s.z - spot.z) >= SPOT_GAP)) {
            best.add(spot);
         }
      }
      SeedFinderLand.each(best.size(), i -> surroundings(land, place, best.get(i)));
      best.removeIf(spot -> spot.score <= 0);
      best.sort(order());
      List<Spot> kept = new ArrayList<>();
      for (int i = 0; i < Math.min(best.size(), EXACT_TRIES) && kept.size() < EXACT_KEEP; i++) {
         if (measure(land, place, best.get(i))) {
            kept.add(best.get(i));
         }
      }
      kept.sort(order());
      return kept;
   }

   /** Best first, and always in the same order whichever thread found them. */
   private static Comparator<Spot> order() {
      return Comparator.comparingDouble((Spot s) -> -s.score).thenComparingInt(s -> s.x).thenComparingInt(s -> s.z);
   }

   private static void mark(Place place, Spot spot) {
      double biome = spot.get("biome"), level = spot.get("level");
      spot.score = switch (place) {
         case THREESCORE -> 0.3 * biome + 0.25 * level + 0.2 * spot.get("water") + 0.25 * spot.get("hills");
         case EMPTYFOLD -> 0.4 * biome + 0.25 * level + 0.35 * spot.get("views");
         case MADDER -> 0.3 * biome + 0.2 * level + 0.25 * spot.get("water") + 0.25 * spot.get("cliffs");
         case YARD -> 0.4 * biome + 0.2 * level + 0.4 * spot.get("relief");
         case CAMP -> 0.35 * biome + 0.35 * level + 0.3 * spot.get("true ground");
      };
   }

   private static void surroundings(SeedFinderLand land, Place place, Spot spot) {
      double ground = land.height(spot.x, spot.z);
      boolean lost = false;
      switch (place) {
         case THREESCORE -> {
            int water = water(land, spot, TOWN_WATER_NEAR, TOWN_WATER_FAR);
            spot.part("water", water < 0 ? 0 : water <= 180 ? 1 : 0.7).parts.put("water at", water);
            lost = TOWN_NEEDS_WATER && water < 0;
            double best = 0;
            for (int d = 0; d < 16; d++) {
               double dx = Math.cos(Math.PI * d / 8), dz = Math.sin(Math.PI * d / 8);
               for (int r = HILLS_NEAR; r <= HILLS_FAR; r += 220) {
                  double rise = land.height(spot.x + (int) (dx * r), spot.z + (int) (dz * r)) - ground;
                  double worth = unit((rise - HILLS_LEAST) / (HILLS_FULL - HILLS_LEAST)) * (dx > 0.3 ? 1 : HILLS_WRONG_SIDE);
                  if (worth > best) {
                     best = worth;
                     spot.parts.put("hills are", "+" + Math.round(rise) + " at " + r + " " + side(dx, dz));
                  }
               }
            }
            spot.part("hills", best);
         }
         case EMPTYFOLD -> {
            int clear = 0;
            for (int d = 0; d < 24; d++) {
               boolean open = true;
               for (int r = VIEW_NEAR; r <= VIEW_FAR && open; r += 80) {
                  int x = spot.x + (int) (Math.cos(Math.PI * d / 12) * r), z = spot.z + (int) (Math.sin(Math.PI * d / 12) * r);
                  double h = land.height(x, z);
                  // a wood near by shuts the view as a hill does
                  open = h - ground <= VIEW_RISE && !(r <= 280 && SeedFinderBiomes.of(land.biome(x, h, z)).forest);
               }
               clear += open ? 1 : 0;
            }
            spot.part("views", clear / 24.0);
         }
         case MADDER -> {
            int water = water(land, spot, DYERS_WATER_NEAR, DYERS_WATER_FAR);
            spot.part("water", water < 0 ? 0 : 1).parts.put("water at", water);
            lost = DYERS_NEED_WATER && water < 0;
            double steepest = 0;
            for (int d = 0; d < 16; d++) {
               double dx = Math.cos(Math.PI * d / 8), dz = Math.sin(Math.PI * d / 8), before = Double.NaN;
               for (int r = CLIFF_NEAR; r <= CLIFF_FAR; r += 30) {
                  double h = Math.max(62, land.height(spot.x + (int) (dx * r), spot.z + (int) (dz * r)));
                  steepest = Double.isNaN(before) ? steepest : Math.max(steepest, Math.abs(h - before));
                  before = h;
               }
            }
            spot.part("cliffs", unit(steepest / CLIFF_FULL)).parts.put("steepest in 30", Math.round(steepest));
         }
         case YARD -> {
            List<Double> round = new ArrayList<>();
            for (int d = 0; d < 16; d++) {
               for (int r = YARD_RIM_NEAR; r <= YARD_RIM_FAR; r += 95) {
                  round.add(Math.abs(land.height(spot.x + (int) (Math.cos(Math.PI * d / 8) * r), spot.z + (int) (Math.sin(Math.PI * d / 8) * r)) - ground));
               }
            }
            round.sort(null);
            double relief = round.get(round.size() * 4 / 5); // a fifth of the land round it stands at least this far above or below
            spot.part("relief", unit(relief / YARD_RELIEF_FULL)).parts.put("relief is", Math.round(relief));
         }
         case CAMP -> spot.part("true ground", Math.hypot(spot.x, spot.z) >= CAMP_TRUE_FROM ? 1 : 0);
      }
      mark(place, spot);
      if (lost) {
         spot.score = -1;
      }
   }

   private static String side(double dx, double dz) {
      String ns = dz > 0.38 ? "south" : dz < -0.38 ? "north" : "", ew = dx > 0.38 ? "east" : dx < -0.38 ? "west" : "";
      return ns + ew;
   }

   /** How far the nearest water is, looking in 24 directions between the two distances, or -1. */
   private static int water(SeedFinderLand land, Spot spot, int near, int far) {
      for (int r = near; r <= far; r += 20) {
         for (int d = 0; d < 24; d++) {
            if (land.water(spot.x + (int) (Math.cos(Math.PI * d / 12) * r), spot.z + (int) (Math.sin(Math.PI * d / 12) * r))) {
               return r;
            }
         }
      }
      return -1;
   }

   /** The level ground measured with the generator's own columns. False if it is not good enough after all. */
   private static boolean measure(SeedFinderLand land, Place place, Spot spot) {
      int n = EXACT_SIDE * EXACT_SIDE;
      SeedFinderLand.Column[] columns = new SeedFinderLand.Column[n];
      SeedFinderLand.each(n, i -> columns[i] = land.column(spot.x - place.half + i % EXACT_SIDE * 2 * place.half / (EXACT_SIDE - 1),
            spot.z - place.half + i / EXACT_SIDE * 2 * place.half / (EXACT_SIDE - 1)));
      int[] floors = Arrays.stream(columns).mapToInt(SeedFinderLand.Column::floor).sorted().toArray();
      int range = floors[n - 1 - EXACT_TRIM] - floors[EXACT_TRIM];
      long wet = Arrays.stream(columns).filter(SeedFinderLand.Column::wet).count();
      spot.y = floors[n / 2];
      SeedFinderBiomes.Kind kind = SeedFinderBiomes.of(land.biome(spot.x, spot.y, spot.z));
      spot.biome = kind.id;
      spot.part("biome", place.suits.applyAsDouble(kind)).part("level", 1 - unit(range / (double) place.range) * 0.7);
      spot.parts.put("height range", range);
      spot.parts.put("with its bumps", floors[n - 1] - floors[0]);
      mark(place, spot);
      return range <= place.range && wet == 0 && place.suits.applyAsDouble(kind) > 0;
   }

   /** The quarry: a dry slope or stony rise near the town. */
   private static Spot pit(SeedFinderLand land, Spot town) {
      int turns = 32, rings = (PIT_FAR - PIT_NEAR) / 50 + 1;
      Spot[] all = new Spot[turns * rings];
      SeedFinderLand.each(all.length, i -> {
         int r = PIT_NEAR + i / turns * 50;
         Spot spot = new Spot(town.x + (int) (Math.cos(2 * Math.PI * (i % turns) / turns) * r), town.z + (int) (Math.sin(2 * Math.PI * (i % turns) / turns) * r));
         double h = land.height(spot.x, spot.z), low = h, high = h;
         for (int d = 0; d < 8; d++) {
            double to = land.height(spot.x + (int) (Math.cos(Math.PI * d / 4) * 40), spot.z + (int) (Math.sin(Math.PI * d / 4) * 40));
            low = Math.min(low, to);
            high = Math.max(high, to);
         }
         SeedFinderBiomes.Kind kind = SeedFinderBiomes.of(land.biome(spot.x, h, spot.z));
         if (low < SeedFinderLand.WATER_BELOW + 1 || kind.pit <= 0 || high - low < PIT_RISE_LEAST) {
            return;
         }
         spot.part("biome", kind.pit).part("slope", unit((high - low) / PIT_RISE_FULL)).parts.put("rise in 80", Math.round(high - low));
         spot.score = 0.35 * kind.pit + 0.5 * spot.get("slope") + 0.15 * (r <= 550 ? 1 : 0.5);
         all[i] = spot;
      });
      List<Spot> best = new ArrayList<>(Arrays.stream(all).filter(s -> s != null).toList());
      best.sort(order());
      for (int i = 0; i < Math.min(best.size(), EXACT_TRIES); i++) {
         Spot spot = best.get(i);
         SeedFinderLand.Column column = land.column(spot.x, spot.z);
         if (!column.wet()) {
            spot.y = column.floor();
            spot.biome = SeedFinderBiomes.of(land.biome(spot.x, spot.y, spot.z)).id;
            spot.parts.put("from town", Math.round(Math.hypot(spot.x - town.x, spot.z - town.z)));
            return spot;
         }
      }
      return null;
   }

   // ---- the road ----

   interface Ground {
      /** The ground's height; below SeedFinderLand.WATER_BELOW it is water. */
      double at(int x, int z);
   }

   /** The cheapest way on foot over a grid: round water where it can, over hills where they are low. */
   static List<int[]> path(int ax, int az, int bx, int bz, int step, Ground ground) {
      Long2FloatOpenHashMap heights = new Long2FloatOpenHashMap(), cost = new Long2FloatOpenHashMap();
      cost.defaultReturnValue(Float.MAX_VALUE);
      Long2LongOpenHashMap from = new Long2LongOpenHashMap();
      record Step(long cell, float cost, double guess) {
      }
      PriorityQueue<Step> open = new PriorityQueue<>(Comparator.comparingDouble(Step::guess));
      int goalX = Math.round((bx - ax) / (float) step), goalZ = Math.round((bz - az) / (float) step);
      long start = cell(0, 0), goal = cell(goalX, goalZ), closest = start;
      double closestBy = Double.MAX_VALUE;
      cost.put(start, 0);
      open.add(new Step(start, 0, 0));
      for (int looked = 0; !open.isEmpty() && looked < ROAD_CELLS_MOST; looked++) {
         Step now = open.poll();
         if (now.cost > cost.get(now.cell)) {
            continue;
         }
         int i = (int) (now.cell >> 32), j = (int) now.cell;
         double left = Math.hypot(goalX - i, goalZ - j);
         if (left < closestBy) {
            closestBy = left;
            closest = now.cell;
         }
         if (now.cell == goal) {
            break;
         }
         double here = known(heights, now.cell, ax, az, step, ground);
         for (int d = 0; d < 9; d++) {
            int di = d % 3 - 1, dj = d / 3 - 1;
            if (d == 4) {
               continue;
            }
            long next = cell(i + di, j + dj);
            double there = known(heights, next, ax, az, step, ground), far = step * Math.hypot(di, dj);
            double pay = there < SeedFinderLand.WATER_BELOW ? far * ROAD_WATER_COST : far + Math.abs(there - Math.max(here, 62)) * ROAD_CLIMB_COST;
            float total = (float) (now.cost + pay);
            if (total < cost.get(next)) {
               cost.put(next, total);
               from.put(next, now.cell);
               open.add(new Step(next, total, total + Math.hypot(goalX - i - di, goalZ - j - dj) * step * ROAD_HASTE));
            }
         }
      }
      List<int[]> line = new ArrayList<>();
      for (long at = closest; ; at = from.get(at)) {
         line.add(0, new int[]{ax + (int) (at >> 32) * step, az + (int) at * step});
         if (at == start) {
            break;
         }
      }
      line.add(new int[]{bx, bz}); // straight on when the search gave up, so that what lies between still counts
      return line;
   }

   private static long cell(int i, int j) {
      return (long) i << 32 | j & 0xFFFFFFFFL;
   }

   private static double known(Long2FloatOpenHashMap heights, long cell, int ax, int az, int step, Ground ground) {
      if (heights.containsKey(cell)) {
         return heights.get(cell);
      }
      float h = (float) ground.at(ax + (int) (cell >> 32) * step, az + (int) cell * step);
      heights.put(cell, h);
      return h;
   }

   private static Road road(SeedFinderLand land, List<Spot> stops) {
      int legs = stops.size() - 1;
      List<List<int[]>> lines = new ArrayList<>(java.util.Collections.nCopies(legs, null));
      SeedFinderLand.each(legs, i -> lines.set(i, path(stops.get(i).x, stops.get(i).z, stops.get(i + 1).x, stops.get(i + 1).z, ROAD_STEP, land::height)));
      Road road = new Road();
      lines.forEach(road.line::addAll);
      List<int[]> fine = new ArrayList<>();
      for (int i = 0; i + 1 < road.line.size(); i++) {
         int[] a = road.line.get(i), b = road.line.get(i + 1);
         int parts = (int) Math.ceil(Math.hypot(b[0] - a[0], b[1] - a[1]) / ROAD_FINE);
         for (int p = 0; p < parts; p++) {
            fine.add(new int[]{a[0] + (b[0] - a[0]) * p / parts, a[1] + (b[1] - a[1]) * p / parts});
         }
      }
      int n = fine.size();
      double[] heights = new double[n];
      boolean[] wet = new boolean[n];
      String[] biomes = new String[n];
      SeedFinderLand.each(n, i -> {
         int[] p = fine.get(i);
         heights[i] = land.height(p[0], p[1]);
         SeedFinderBiomes.Kind kind = SeedFinderBiomes.of(land.biome(p[0], heights[i], p[1]));
         biomes[i] = kind.id;
         wet[i] = heights[i] < SeedFinderLand.WATER_BELOW || heights[i] < SeedFinderLand.RIVER_BELOW && kind.river;
      });
      Map<String, Integer> met = new HashMap<>();
      double water = 0, run = 0, length = 0;
      int[] worstAt = {0, 0}, waterAt = {0, 0};
      for (int i = 0; i < n; i++) {
         double step = i == 0 ? 0 : Math.hypot(fine.get(i)[0] - fine.get(i - 1)[0], fine.get(i)[1] - fine.get(i - 1)[1]);
         length += step;
         met.merge(biomes[i], 1, Integer::sum);
         run = wet[i] ? run + ROAD_FINE : 0;
         water += wet[i] ? ROAD_FINE : 0;
         if (run > road.longestWater) {
            road.longestWater = (int) run;
            waterAt = fine.get(i);
         }
         int back = Math.max(0, i - ROAD_STEP / ROAD_FINE);
         int climb = (int) Math.round(Math.abs(Math.max(62, heights[i]) - Math.max(62, heights[back])));
         if (climb > road.worstClimb) {
            road.worstClimb = climb;
            worstAt = fine.get(i);
         }
      }
      road.length = (int) length;
      road.waterShare = water / Math.max(1, length);
      road.biomes = (int) met.values().stream().filter(c -> c * ROAD_FINE >= ROAD_BIOME_LENGTH).count();
      road.score = 0.35 * unit(1 - road.waterShare / 0.05) + 0.15 * unit(1 - road.longestWater / (double) ROAD_WATER_MOST) + 0.2 * unit(1 - road.worstClimb / (double) ROAD_CLIMB_FULL)
            + 0.3 * unit(road.biomes / (double) ROAD_BIOMES_FULL);
      road.told = String.format(Locale.ROOT, "%d long, %.1f%% water, longest crossing %d (near %d %d), worst climb %d in %d (near %d %d), %d biomes", road.length, road.waterShare * 100,
            road.longestWater, waterAt[0], waterAt[1], road.worstClimb, ROAD_STEP, worstAt[0], worstAt[1], road.biomes);
      return road;
   }
}
