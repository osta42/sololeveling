package com.sololeveling;

import java.util.HashMap;
import java.util.Map;

/**
 * The Mortuary's measures (docs/floors/05-mortuary.md, "Layout"): a round tower with a walk that winds down its wall.
 * Places are counted from the middle of the bottom floor. Angles are degrees clockwise from the south, seen from above:
 * 0 is under the lift, 90 west, 180 north, 270 east. Plain Java, so that the server, the shapes and the art agree.
 */
public final class Floor05Tower {
   /** What a block is; {@link Floor05} says which of the game's it becomes. */
   enum Kind {
      TILE, TILE_DARK, JOINT, GRATE, WATER, SEA, BED, HATCH, HATCH_RIM, QUARTZ, SLAB_FOOT, BACK, BACK_BRICK, WALK, WALK_HALF, RUNNER, RUNNER_HALF, UNDER, BAR, POST, LANTERN, HANGING,
      LANDING, LANDING_RIM, PASS_WALL, PASS_FLOOR, PASS_HALF, PASS_BACK, PASS_POST, DOME, RIB, CHUTE, GOLD, LINING, QUARTZ_BACK, WARM, BENCH, SHAFT, BRASS, UNSEEN_WALL, LIGHT_HIGH, LIGHT_LOW
   }

   /** The wall: where its drawers' fronts stand, and where the blocks behind them begin. */
   static final double FRONT = 39.7, BACK = 40.7;
   static final double WALK_IN = 35.0;
   static final int LAND = 24, KING = 46, TOP = 52, FACETS = 72, ROWS = 26;
   /** Where the walk is shut while the Mortician is fought, and its foot. */
   static final double GATE = 250.0, FOOT = 330.0;
   /** The eight hours long drawers come from, as angles: 7, 8, 9, 10, 11, 12, 1 and 2 o'clock. */
   static final int[] HOURS = {30, 60, 90, 120, 150, 180, 210, 240};
   /** The rows of the drawers that open in the moment, from the top. */
   static final int[] WAVE = {34, 24, 14, 4};

   private final Map<Long, Kind> blocks = new HashMap<>();

   private Floor05Tower() {
   }

   static double angle(double x, double z) {
      double t = Math.toDegrees(Math.atan2(-x, z));
      return t < 0 ? t + 360 : t;
   }

   static double x(double angle, double r) {
      return -Math.sin(Math.toRadians(angle)) * r;
   }

   static double z(double angle, double r) {
      return Math.cos(Math.toRadians(angle)) * r;
   }

   /** For the art: the direction from the middle to the wall at an angle. */
   public static double wallX(double angle) {
      return x(angle, 1);
   }

   public static double wallZ(double angle) {
      return z(angle, 1);
   }

   /** The yaw of something on the wall that faces the middle. */
   static float inward(double angle) {
      return (float)(angle + 180) % 360;
   }

   /** The smaller turn between two angles. */
   static double apart(double a, double b) {
      double d = Math.abs(a - b) % 360;
      return d > 180 ? 360 - d : d;
   }

   /** Height of the main walk at an angle; it runs from 10 to its foot at 330. */
   static double walk(double t) {
      return t <= 10 ? LAND : t >= FOOT ? 0 : LAND * (FOOT - t) / 320;
   }

   /** Height of the upper walk; it runs from 350 back to 185. */
   static double upper(double t) {
      double u = 360 - t;
      return u <= 10 ? LAND : u >= 174 ? KING : LAND + 22 * (u - 10) / 164;
   }

   /** Height of the porters' passage; it runs from 346 back to 194, level at both ends. */
   static double passage(double t) {
      return t >= 346 ? LAND : t <= 194 ? 0 : LAND * (t - 194) / 152;
   }

   /** Whether a walk, the landing, a door or a niche takes the wall here, between these heights. */
   static boolean taken(double t, double low, double high) {
      if (t > 8 && t < 352 && t <= FOOT + 2) {
         double h = walk(t);
         // the ramp is solid beneath
         if (high > (t > GATE - 3 ? -1 : h - 1.9) && low < h + 0.2) {
            return true;
         }
      }
      if (t >= 172 && t <= 352) {
         double h = upper(t);
         if (high > h - 1.9 && low < h + 0.2) {
            return true;
         }
      }
      double south = Math.min(t, 360 - t);
      return south < 11.5 && high > LAND - 2 && low < LAND + 0.2 || south < 6 && high > LAND && low < LAND + 6 || south < 13 && t > 180 && high > LAND && low < LAND + 4
         || south < 6 && low < 6 || apart(t, 180) < 9.5 && high > KING - 1.5 && low < KING || apart(t, 180) < 5 && high > KING && low < KING + 5 || apart(t, 188.5) < 4.5 && low < 4
         || alcove(t) && high > walk(t) && low < walk(t) + 4;
   }

   static boolean alcove(double t) {
      return apart(t, 90) < 4.2 || apart(t, 178) < 4.2;
   }

   /** The row a block of six drawers opens at, near the height asked for, or -1 where the walk leaves no room. */
   static int row(int hour, int wanted) {
      int[] tries = {0, 2, -2, 4, -4, 6};
      for (int by : tries) {
         int y = wanted + by;
         boolean free = y >= 0 && y < TOP - 2;
         for (int f = 0; free && f < 6; f++) {
            free = !taken((hour * 30 + 180 - 12.5 + f * 5 + 360) % 360, y - 0.5, y + 2.5);
         }
         if (free) {
            return y;
         }
      }
      return -1;
   }

   // ---------------------------------------------------------------- the blocks

   private void set(int x, int y, int z, Kind kind) {
      this.blocks.put(Sculpt.key(x, y, z), kind);
   }

   private void put(int x, int y, int z, Kind kind) {
      this.blocks.putIfAbsent(Sculpt.key(x, y, z), kind);
   }

   private void air(int x, int y, int z) {
      this.blocks.remove(Sculpt.key(x, y, z));
   }

   private boolean has(int x, int y, int z) {
      return this.blocks.containsKey(Sculpt.key(x, y, z));
   }

   static Map<Long, Kind> build() {
      Floor05Tower tower = new Floor05Tower();
      tower.wall();
      tower.dome();
      tower.ground();
      tower.passage();
      tower.walks();
      tower.landing();
      tower.king();
      tower.lights();
      return tower.blocks;
   }

   private void wall() {
      for (int x = -44; x <= 44; x++) {
         for (int z = -44; z <= 44; z++) {
            double r = Math.hypot(x, z), t = angle(x, z);
            if (r < 40.1 || r > 43.2) {
               continue;
            }
            for (int y = -1; y <= TOP + 1; y++) {
               if (r < BACK) {
                  // nobody walks through the fronts, which stand a little before the stepped blocks
                  this.set(x, y, z, y < 0 ? Kind.TILE_DARK : Kind.UNSEEN_WALL);
               } else if (r < 42.4 || t > 186 && t < 350) {
                  this.set(x, y, z, y % 6 == 0 ? Kind.BACK_BRICK : Kind.BACK);
               }
            }
         }
      }
   }

   private void dome() {
      for (int x = -44; x <= 44; x++) {
         for (int z = -44; z <= 44; z++) {
            double r = Math.hypot(x, z);
            if (r > 43.2) {
               continue;
            }
            double t = angle(x, z);
            double off = Math.sin(Math.toRadians(t % 30 - (t % 30 > 15 ? 30 : 0))) * r;
            boolean rib = Math.abs(off) < 0.9 && r > 6;
            if (r < 5.2) {
               // the chute: a black hole the dead come down by
               if (r > 3.8) {
                  for (int y = 59; y <= 63; y++) {
                     this.set(x, y, z, Kind.CHUTE);
                  }
               } else {
                  this.set(x, 63, z, Kind.CHUTE);
               }
               continue;
            }
            int y = roof(r);
            int down = Math.min(3, Math.max(0, y - roof(r + 1)));
            for (int k = 0; k <= 1 + down; k++) {
               this.set(x, y - down + k, z, Kind.DOME);
            }
            if (rib) {
               for (int k = 1; k <= 2; k++) {
                  this.set(x, y - down - k, z, Kind.RIB);
               }
            } else if (r < 6.6 || Math.abs(r - 22) < 0.6) {
               this.set(x, y - down - 1, z, Kind.RIB);
            }
         }
      }
   }

   private static int roof(double r) {
      return TOP + 1 + (int)Math.round(7.5 * Math.sqrt(Math.max(0, 1 - r * r / (43.5 * 43.5))));
   }

   private void ground() {
      for (int x = -41; x <= 41; x++) {
         for (int z = -41; z <= 41; z++) {
            double r = Math.hypot(x, z), t = angle(x, z);
            if (r > 40.8) {
               continue;
            }
            boolean spoke = r > 9 && (x == 0 || z == 0);
            Kind top;
            if (Math.abs(r - 24) < 1.05) {
               top = Kind.GRATE;
               boolean lamp = Math.abs(r - 24) < 0.8 && Math.abs(Math.sin(Math.toRadians(t % 15 - (t % 15 > 7.5 ? 15 : 0))) * r) < 0.6;
               this.set(x, -2, z, Kind.WATER);
               this.set(x, -3, z, lamp ? Kind.SEA : Kind.BED);
            } else if (Math.abs(r - 24) < 2.2) {
               top = Math.abs(r - 24) < 1.8 ? Kind.JOINT : Kind.TILE;
               this.set(x, -2, z, Kind.BED);
               this.set(x, -3, z, Kind.BED);
            } else if (r < 24) {
               top = spoke || Math.abs(r - 8) < 0.5 || Math.abs(r - 16) < 0.5 ? Kind.JOINT : Kind.TILE;
            } else {
               top = spoke || Math.abs(r - 32) < 0.5 ? Kind.JOINT : Kind.TILE_DARK;
            }
            double hatch = Math.hypot(x, z + 20);
            if (hatch < 3.6 && r < 23) {
               top = hatch < 2.6 ? Kind.HATCH : Kind.HATCH_RIM;
            }
            this.set(x, -1, z, top);
            this.put(x, -2, z, Kind.BED);
         }
      }
      // the slab they work at
      for (int x = -1; x <= 1; x++) {
         for (int z = -10; z <= -5; z++) {
            this.set(x, 0, z, x == 0 && (z == -9 || z == -6) || x != 0 && (z == -10 || z == -5) ? Kind.SLAB_FOOT : Kind.QUARTZ);
         }
      }
   }

   /** A half-stepped surface: whole blocks beneath, a half block on top where the height calls for it. */
   private int surface(int x, int z, double h, Kind whole, Kind half) {
      int halves = (int)Math.round(h * 2), base = Math.floorDiv(halves, 2);
      this.set(x, base - 1, z, whole);
      if ((halves & 1) == 1) {
         this.set(x, base, z, half);
         return base + 1;
      }
      return base;
   }

   private void walks() {
      for (int x = -41; x <= 41; x++) {
         for (int z = -41; z <= 41; z++) {
            double r = Math.hypot(x, z), t = angle(x, z);
            if (r < 34.4 || r >= BACK) {
               continue;
            }
            if (t > 9 && t < FOOT) {
               this.strip(x, z, r, t, walk(t), t <= 276, t > GATE);
            }
            if (t >= 185 && t < 351) {
               this.strip(x, z, r, t, upper(t), true, false);
            }
         }
      }
      // two places to stand aside, with a bench
      for (int x = -46; x <= 46; x++) {
         for (int z = -46; z <= 46; z++) {
            double r = Math.hypot(x, z), t = angle(x, z);
            if (r < 40.1 || r > 44.6 || !(apart(t, 90) < 5.6 || apart(t, 178) < 5.6)) {
               continue;
            }
            double at = apart(t, 90) < 6 ? 90 : 178;
            int y0 = (int)Math.floor(walk(at));
            boolean open = r < 43.4 && apart(t, at) < 3.6;
            for (int y = y0 - 1; y <= y0 + 4; y++) {
               if (!open) {
                  if (r >= BACK) {
                     this.set(x, y, z, Kind.BACK_BRICK);
                  }
               } else if (y >= y0 && y < y0 + 4) {
                  this.air(x, y, z);
               } else {
                  this.set(x, y, z, Kind.WALK);
               }
            }
            if (open && r > 42.3) {
               this.set(x, y0, z, Kind.BENCH);
            }
         }
      }
      for (double at : new double[] {90, 178}) {
         int x = (int)Math.round(x(at, 42)), z = (int)Math.round(z(at, 42));
         this.set(x, (int)Math.floor(walk(at)) + 3, z, Kind.HANGING);
      }
   }

   /** The innermost ring of the walk, with no gap at its corners. */
   private static boolean edge(int x, int z) {
      for (int dx = -1; dx <= 1; dx++) {
         for (int dz = -1; dz <= 1; dz++) {
            if (Math.hypot(x + dx, z + dz) < 34.4) {
               return true;
            }
         }
      }
      return false;
   }

   private void strip(int x, int z, double r, double t, double h, boolean rail, boolean solid) {
      boolean edge = edge(x, z);
      boolean red = r > 36.1 && r < 38.9 && Sculpt.hash(x, 5, z) > 0.12 + 0.3 * Sculpt.blob(x + 50, z + 50, 5);
      int feet;
      if (edge) {
         feet = (int)Math.ceil(Math.round(h * 2) / 2.0);
         this.set(x, feet - 1, z, Kind.WALK);
      } else {
         feet = this.surface(x, z, h, red ? Kind.RUNNER : Kind.WALK, red ? Kind.RUNNER_HALF : Kind.WALK_HALF);
      }
      if (rail && edge && h > 1) {
         boolean post = t % 10 < 1.65;
         this.set(x, feet, z, post ? Kind.POST : Kind.BAR);
         if (post && (int)(t / 10) % 3 == 0) {
            this.set(x, feet + 1, z, Kind.LANTERN);
         }
      }
      int low = solid ? 0 : (int)Math.floor(h) - 2;
      for (int y = low; y < Math.floor(h) - 1; y++) {
         this.set(x, y, z, solid ? Kind.WALK : Kind.UNDER);
      }
      if (!solid && t % 15 < 2 && r > 36.5) {
         // what carries it
         for (int k = 1; k <= (r > 39 ? 4 : r > 38 ? 3 : 1); k++) {
            this.put(x, low - k, z, Kind.UNDER);
         }
      }
   }

   private void landing() {
      // the shaft the car stands in
      for (int x = -6; x <= 6; x++) {
         for (int z = 39; z <= 50; z++) {
            double d = Math.hypot(x, z - 45);
            if (d > 5.2) {
               continue;
            }
            for (int y = LAND - 2; y <= TOP + 2; y++) {
               if (d <= 4.25 && y >= LAND && y <= TOP + 1) {
                  this.air(x, y, z);
               } else if (z > 42 || y < LAND) {
                  this.set(x, y, z, y < LAND ? Kind.LANDING : Kind.SHAFT);
               }
            }
         }
      }
      for (int x = -8; x <= 8; x++) {
         for (int z = 30; z <= 42; z++) {
            double r = Math.hypot(x, z);
            if (r > 42.4) {
               continue;
            }
            boolean deck = Math.abs(x) <= 7 && r < BACK;
            if (deck) {
               boolean rim = z == 30 || Math.abs(x) == 7 && r < WALK_IN;
               this.set(x, LAND - 1, z, rim ? Kind.LANDING_RIM : Math.abs(x) <= 1 ? Kind.RUNNER : Kind.LANDING);
               this.set(x, LAND - 2, z, Kind.UNDER);
               if (z > 33 && Math.abs(x) % 6 == 1) {
                  this.set(x, LAND - 3, z, Kind.UNDER);
                  if (z > 36) {
                     this.set(x, LAND - 4, z, Kind.UNDER);
                  }
               }
               for (int y = LAND; y < LAND + 5; y++) {
                  this.air(x, y, z);
               }
               if (rim) {
                  boolean post = Math.abs(x) == 7 && (z == 30 || z == 34) || z == 30 && Math.abs(x) == 3;
                  this.set(x, LAND, z, post ? Kind.POST : Kind.BAR);
                  if (post && z == 30) {
                     this.set(x, LAND + 1, z, Kind.LANTERN);
                  }
               }
            }
            // the way in from the car
            if (Math.abs(x) <= 3 && z >= 39) {
               for (int y = LAND; y < LAND + 6; y++) {
                  if (Math.abs(x) <= 2 && (y < LAND + 5 || z > 41) || Math.abs(x) == 3 && y < LAND + 4) {
                     this.air(x, y, z);
                  } else if (r >= BACK) {
                     this.set(x, y, z, Kind.BRASS);
                  }
               }
               this.set(x, LAND - 1, z, Kind.LANDING);
            } else if (Math.abs(x) == 4 && r >= BACK) {
               for (int y = LAND; y < LAND + 6; y++) {
                  this.set(x, y, z, Kind.BRASS);
               }
            }
         }
      }
      // the porters' door on its east side
      for (int x = 5; x <= 8; x++) {
         for (int z = 38; z <= 45; z++) {
            double r = Math.hypot(x, z);
            if (r < 39 || r > 46.3 || x == 8 && r < 43.2) {
               continue;
            }
            for (int y = LAND; y < LAND + 3; y++) {
               this.air(x, y, z);
            }
            this.set(x, LAND - 1, z, Kind.PASS_FLOOR);
            if (r >= BACK) {
               this.set(x, LAND + 3, z, Kind.PASS_POST);
            }
         }
      }
      // the lower gate: a dark recess behind drawn bars
      for (int x = -4; x <= 4; x++) {
         for (int z = 38; z <= 46; z++) {
            if (Math.hypot(x, z) < 40) {
               continue;
            }
            for (int y = -1; y <= 6; y++) {
               boolean hole = Math.abs(x) <= 3 && y >= 0 && y < 5 && z < 45;
               if (!hole) {
                  if (Math.hypot(x, z) >= BACK) {
                     this.set(x, y, z, z < 42 && y >= 0 ? Kind.BRASS : Kind.SHAFT);
                  }
               } else if (z == 41) {
                  this.set(x, y, z, Kind.UNSEEN_WALL);
               } else {
                  this.air(x, y, z);
               }
            }
         }
      }
   }

   private void passage() {
      for (int x = -4; x <= 48; x++) {
         for (int z = -48; z <= 48; z++) {
            double r = Math.hypot(x, z), t = angle(x, z);
            if (x < 0 || r < 42.2 || r > 47.4 || t < 184 || t > 354) {
               continue;
            }
            double h = passage(t);
            boolean open = r >= 43.2 && r <= 46.3 && t >= 185.5 && t <= 351;
            int y0 = (int)Math.floor(h);
            for (int y = y0 - 2; y <= y0 + 5; y++) {
               this.set(x, y, z, r < 43.2 && y >= y0 ? (int)(t / 2.5) % 3 == 0 ? Kind.PASS_POST : Kind.PASS_BACK : Kind.PASS_WALL);
            }
            if (open) {
               int feet = this.surface(x, z, h, Kind.PASS_FLOOR, Kind.PASS_HALF);
               for (int y = feet; y < feet + 3; y++) {
                  this.air(x, y, z);
               }
               if (r > 44.4 && r < 45.4 && t % 12 < 1.3) {
                  this.set(x, feet + 3, z, Kind.HANGING);
               }
            }
         }
      }
      // its door at the foot
      for (int x = 3; x <= 9; x++) {
         for (int z = -47; z <= -38; z++) {
            double r = Math.hypot(x, z);
            if (r < 39.5 || r > 44) {
               continue;
            }
            boolean open = x >= 5 && x <= 7;
            for (int y = 0; y <= 3; y++) {
               if (open && y < 3) {
                  this.air(x, y, z);
               } else if (r >= BACK && r < 43.2) {
                  this.set(x, y, z, Kind.PASS_POST);
               }
            }
            if (open) {
               this.set(x, -1, z, Kind.PASS_FLOOR);
            }
         }
      }
      // the cells hunters are shut in: one block high, so they lie
      for (int hour : HOURS) {
         int[] at = cell(hour);
         for (int x = -1; x <= 1; x++) {
            for (int y = -1; y <= 1; y++) {
               for (int z = -1; z <= 1; z++) {
                  this.put(at[0] + x, y, at[1] + z, Kind.PASS_BACK);
               }
            }
         }
         for (int y = -1; y <= 1; y++) {
            this.set(at[0], y, at[1], Kind.PASS_BACK);
         }
         this.air(at[0], 0, at[1]);
      }
   }

   /** The block of an hour's cell: x and z, at height 0. */
   static int[] cell(int hour) {
      double t = hour == 180 ? 174 : hour;
      return new int[] {(int)Math.round(x(t, 43)), (int)Math.round(z(t, 43))};
   }

   /** Inside one of the cells hunters are shut in. */
   static boolean inCell(double x, double y, double z) {
      if (y < -0.5 || y > 1.0) {
         return false;
      }
      for (int hour : HOURS) {
         int[] at = cell(hour);
         if (Math.abs(x - at[0]) < 0.8 && Math.abs(z - at[1]) < 0.8) {
            return true;
         }
      }
      return false;
   }

   private void king() {
      for (int x = -7; x <= 7; x++) {
         for (int z = -46; z <= -34; z++) {
            double r = Math.hypot(x, z);
            boolean niche = Math.abs(x) <= 2 && z >= -44 && z <= -40;
            if (r < BACK && z <= -35 && Math.abs(x) <= 6 && !niche) {
               this.set(x, KING - 1, z, z == -35 || Math.abs(x) == 6 && r < 39 ? Kind.LANDING_RIM : Math.abs(x) <= 2 ? Kind.RUNNER : Kind.LANDING);
               this.set(x, KING - 2, z, Kind.UNDER);
               for (int y = KING; y < KING + 5; y++) {
                  if (r < 40.1) {
                     this.air(x, y, z);
                  }
               }
               if (z == -35 || x == -6 && r < 39.5) {
                  boolean post = z == -35 && (Math.abs(x) == 6 || Math.abs(x) == 2) || x == -6 && z == -38;
                  this.set(x, KING, z, post ? Kind.POST : Kind.BAR);
                  if (post && Math.abs(x) == 2) {
                     this.set(x, KING + 1, z, Kind.WARM);
                  }
               }
            }
            if (Math.abs(x) <= 3 && z >= -45 && z <= -40 && r >= 40.1) {
               boolean hole = Math.abs(x) <= 2 && z > -45;
               for (int y = KING - 1; y <= KING + 4; y++) {
                  if (hole && y >= KING && y < KING + 4) {
                     this.air(x, y, z);
                  } else {
                     this.set(x, y, z, Math.abs(x) == 3 || y == KING + 4 ? r < 42 ? Kind.GOLD : Kind.LINING : y < KING ? Kind.LINING : Kind.QUARTZ_BACK);
                  }
               }
               if (Math.abs(x) == 2 && z == -44) {
                  this.set(x, KING + 3, z, Kind.WARM);
               }
               if (Math.abs(x) <= 2 && z == -41) {
                  for (int y = KING; y < KING + 4; y++) {
                     this.set(x, y, z, Kind.UNSEEN_WALL);
                  }
               }
            }
         }
      }
   }

   private void lights() {
      for (int x = -36; x <= 36; x += 6) {
         for (int z = -36; z <= 36; z += 6) {
            int sx = x + (Math.floorMod(z / 6, 2) == 0 ? 0 : 3);
            double r = Math.hypot(sx, z);
            if (r < 38) {
               this.put(sx, 3, z, r < 25 ? Kind.LIGHT_HIGH : Kind.LIGHT_LOW);
            }
         }
      }
      // the great lamp's own, and its shine on the wall and the dome
      for (int i = 0; i < 12; i++) {
         double a = i * 30 + 15;
         for (int y : new int[] {14, 28, 41, 52}) {
            this.put((int)Math.round(x(a, y == 41 ? 10 : 33)), y, (int)Math.round(z(a, y == 41 ? 10 : 33)), y == 41 ? Kind.LIGHT_HIGH : Kind.LIGHT_LOW);
         }
      }
      for (int t = 14; t < 326; t += 9) {
         this.put((int)Math.round(x(t, 37.5)), (int)Math.floor(walk(t)) + 3, (int)Math.round(z(t, 37.5)), Kind.LIGHT_LOW);
      }
      for (int t = 190; t < 350; t += 9) {
         this.put((int)Math.round(x(t, 37.5)), (int)Math.floor(upper(t)) + 3, (int)Math.round(z(t, 37.5)), Kind.LIGHT_LOW);
      }
      for (int x = -4; x <= 4; x += 4) {
         this.put(x, LAND + 4, 36, Kind.LIGHT_LOW);
         this.put(x, 5, 36, Kind.LIGHT_LOW);
         this.put(x, KING + 4, -37, Kind.LIGHT_HIGH);
      }
   }
}
