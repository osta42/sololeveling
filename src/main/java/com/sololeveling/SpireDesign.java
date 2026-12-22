package com.sololeveling;

/**
 * The Spire's design: what stands where, as one pure function of a place. Nothing here touches the game, so the same
 * function raises the tower in a world ({@link Spire}) and draws it to a picture without one (tools/RenderSpire.java).
 *
 * The look: a white marble tower in three stages of ten tiers, each stage set back from the one under it; eight
 * buttress fins with gold spines and pinnacles; tall lancet windows of blue glass in gold arches on the eight faces; a
 * gatehouse and stair in the south face; and on top an open crown of eight gold ribs closed round a light, under a
 * needle. Two sizes: GRAND where the world is tall enough (Hollow Crown raises the build limit; the tower stands on a hill there), LESSER otherwise.
 */
public final class SpireDesign {
   public static final int TIERS = 10;
   /** Blocks of fill laid under the plaza where the ground is hollow. */
   public static final int FOUNDATION = 12;
   /** Up to this height above the plaza the land round the tower is cut away. */
   public static final int CLEARED = 40;
   private static final double[] COS = new double[16];
   private static final double[] SIN = new double[16];

   static {
      for (int i = 0; i < 16; i++) {
         COS[i] = Math.cos(Math.PI / 8.0 * i);
         SIN[i] = Math.sin(Math.PI / 8.0 * i);
      }
   }

   /** What stands at a place in the Spire. NONE is left as the world made it. */
   public enum Part {
      NONE, AIR, FILL, PLAZA_A, PLAZA_B, PLAZA_LINE, PODIUM, STEP, WALL, PLINTH, BAND, CORNICE, GOLD, GOLD_ALT, GLASS, GLOW, MULLION, FRAME, FIN, PINNACLE,
      ROD, PARAPET, LAMP, FLOOR_A, FLOOR_B, FLOOR_C, FLOOR_GOLD, LIGHT, DAIS, DAIS_CORE, CEILING, PILLAR, PILLAR_CAP, HALO, ROOF, ORB, ORB_SHELL, NEEDLE,
      BEACON
   }

   /**
    * One size of the tower. radii: the outer radius of each tier's wall. foot: how far from the centre the first
    * tier's buttresses stand. podium: steps from the plaza up to the hall floor, less one. porch: how far the
    * gatehouse stands out from the wall.
    */
   public record Form(int id, int tierHeight, int crown, int[] radii, int foot, int plaza, int podium, int porch, int portalHalf, int portalHeight) {
      public int body() {
         return TIERS * this.tierHeight;
      }

      /** Blocks from the hall floor to the tip. */
      public int height() {
         return this.body() + this.crown;
      }

      public int radius(int tier) {
         return this.radii[Math.clamp(tier, 0, TIERS - 1)];
      }

      /** The y, above the hall floor, of a tier's floor. */
      public int floorOf(int tier) {
         return tier * this.tierHeight;
      }

      /** True if the tier above this one is set well back from it (or there is none): the top of a stage. */
      public boolean stageTop(int tier) {
         return tier >= TIERS - 1 || this.radii[tier] - this.radii[tier + 1] >= 3;
      }

      /** How far south of the centre the foot of the gate stair is. */
      public int stairFoot() {
         return this.radii[0] + this.porch + 3 + this.podium;
      }
   }

   /** 150 blocks from hall floor to tip: the small tower in the court of the castle keep (owner 2026-12-22; it was 280). */
   public static final Form GRAND = new Form(1, 12, 30, new int[] {18, 17, 16, 13, 12, 11, 10, 7, 6, 6}, 26, 30, 3, 4, 3, 9);
   /** 240 blocks: fits under the normal build limit. */
   public static final Form LESSER = new Form(0, 20, 40, new int[] {26, 25, 24, 21, 20, 19, 18, 15, 14, 13}, 31, 34, 0, 0, 3, 9);

   /**
    * No tower at all: only the dais, laid into the floor of a hall another mod has built round the centre of the world
    * (the Hollow Crown's Citadel, owner 2026-12-22). One block high, six out.
    */
   public static final Form SANCTUM = new Form(2, 1, 0, new int[] {6, 6, 6, 6, 6, 6, 6, 6, 6, 6}, 6, 6, 0, 0, 1, 1);

   public static Form form(int id) {
      return id == GRAND.id ? GRAND : id == SANCTUM.id ? SANCTUM : LESSER;
   }

   private SpireDesign() {
   }

   /** The spoke (of the eight main ones, or the eight offset by 22.5 degrees) that points nearest to a place. */
   private static int spoke(int dx, int dz, int offset) {
      int best = offset;
      double most = -1.0E9;
      for (int k = offset; k < 16; k += 2) {
         double along = dx * COS[k] + dz * SIN[k];
         if (along > most) {
            most = along;
            best = k;
         }
      }
      return best;
   }

   /** True at, or within reach of, one of eight posts standing this far out on the main or the offset spokes. */
   private static boolean post(int dx, int dz, double distance, int reach, int offset) {
      for (int k = offset; k < 16; k += 2) {
         if (Math.abs(dx - (int)Math.round(distance * COS[k])) <= reach && Math.abs(dz - (int)Math.round(distance * SIN[k])) <= reach) {
            return true;
         }
      }
      return false;
   }

   public static int hash(int x, int y, int z) {
      int h = x * 73428767 ^ y * 912931 ^ z * 42317861;
      h ^= h >>> 13;
      h *= 0x5bd1e995;
      return (h ^ h >>> 15) & 0x7FFFFFFF;
   }

   /** True on every other step of a ring cut into this many steps. */
   private static boolean alternate(int dx, int dz, int steps) {
      double turn = (Math.atan2(dz, dx) + Math.PI) / (Math.PI * 2.0);
      return (int)Math.floor(turn * steps) % 2 == 0;
   }

   /** What stands at a place: dx and dz from the centre, rel above the hall floor (below it is negative). */
   public static Part part(Form f, int dx, int rel, int dz) {
      double d = Math.sqrt(dx * dx + dz * dz);
      int tall = f.tierHeight;
      int ground = -f.podium;
      if (f == SANCTUM) {
         // the core is amethyst, not a light: the owner wants no glowing stones in the Citadel's floors
         return rel != 0 ? Part.NONE : d <= 1.5 ? Part.GOLD : d <= 3.5 ? Part.DAIS : Math.abs(d - 5.0) <= 0.5 ? Part.FLOOR_GOLD : Part.NONE;
      }
      if (rel < ground - FOUNDATION || rel >= f.height() || d > f.plaza + 0.5) {
         return Part.NONE;
      }
      int km = spoke(dx, dz, 0);
      double lm = Math.abs(dx * SIN[km] - dz * COS[km]);
      if (rel < ground) {
         if (rel < ground - 1) {
            return Part.FILL;
         }
         return lm <= 0.8 || d > f.plaza - 1.5 || Math.abs(d - (f.foot + 3.0)) <= 0.5 ? Part.PLAZA_LINE : (int)Math.floor(d) / 4 % 2 == 0 ? Part.PLAZA_A : Part.PLAZA_B;
      }
      int ko = spoke(dx, dz, 1);
      double ao = dx * COS[ko] + dz * SIN[ko];
      double lo = Math.abs(dx * SIN[ko] - dz * COS[ko]);
      if (rel >= f.body()) {
         Part crown = crown(f, dx, rel - f.body(), dz, d, lm, ao, lo);
         return crown;
      }
      int tier = rel < 0 ? 0 : rel / tall;
      int h = rel - tier * tall;
      int r = f.radii[tier];
      if (tier == 0 && km == 4) {
         Part gate = gate(f, dx, h, dz, d, r);
         if (gate != null) {
            return gate;
         }
      }
      if (d > r + 0.5) {
         Part out = outside(f, tier, h, r, d, dx, dz, lm, ao, lo);
         return out != null ? out : rel - ground < CLEARED ? Part.AIR : Part.NONE;
      }
      if (h < 0) {
         return Part.PODIUM;
      }
      if (d > r - 1.5) {
         return wall(f, h, r, d, dx, rel, dz, lm);
      }
      return room(f, tier, h, r, d, dx, dz, lm);
   }

   // ---- the gate ----

   /** Half the width of the gate's opening at a height: straight sides under a pointed arch. Below 0 above the arch. */
   private static double gateHalf(Form f, int h) {
      int spring = f.portalHeight - (int)Math.round(f.portalHalf * 1.8);
      if (h <= spring) {
         return f.portalHalf;
      }
      if (h > f.portalHeight) {
         return -1.0;
      }
      return f.portalHalf * (1.0 - Math.pow((h - spring) / (double)(f.portalHeight - spring + 1), 1.7));
   }

   /** The gatehouse in the south face, its landing and the stair down to the plaza. Null where the gate has no say. */
   private static Part gate(Form f, int dx, int h, int dz, double d, int r) {
      int ax = Math.abs(dx);
      boolean grand = f.porch > 0;
      int side = f.portalHalf + (grand ? 4 : 2);
      if (dz <= 0 || ax > side || d <= r - 2.5) {
         return null;
      }
      int front = r + f.porch;
      int landing = front + 2;
      if (dz <= front) {
         int top = grand ? f.portalHeight + 10 - ax : f.portalHeight + 2;
         if (h > top) {
            return null;
         }
         if (h < 0) {
            return Part.PODIUM;
         }
         if (h == 0) {
            return ax == f.portalHalf ? Part.FLOOR_GOLD : Part.FLOOR_A;
         }
         double half = gateHalf(f, h);
         if (ax <= half) {
            return Part.AIR;
         }
         int spring = f.portalHeight - (int)Math.round(f.portalHalf * 1.8);
         if (ax <= half + 1.3 || h > f.portalHeight && h <= f.portalHeight + 1 && ax <= 1) {
            return h > spring ? Part.GOLD : Part.PILLAR;
         }
         if (grand && (h == top || h == top - 1 && ax == 0)) {
            return Part.GOLD;
         }
         if (ax == 0 && h == f.portalHeight + 4 && dz == front) {
            return Part.LAMP;
         }
         if (grand && ax >= side - 1) {
            return h % 8 == 7 ? Part.BAND : Part.PILLAR;
         }
         return d > r + 0.5 || grand ? Part.FRAME : null;
      }
      if (dz <= landing) {
         if (h < 0) {
            return Part.PODIUM;
         }
         if (h == 0) {
            return ax == f.portalHalf ? Part.FLOOR_GOLD : Part.FLOOR_A;
         }
         if (grand && ax == side && dz == landing) {
            return h <= 3 ? Part.PILLAR : h == 4 ? Part.LAMP : null;
         }
         return null;
      }
      int step = dz - landing - 1;
      if (step <= f.podium) {
         return h == -step ? Part.STEP : h < -step ? Part.PODIUM : null;
      }
      return null;
   }

   // ---- outside the wall ----

   /** How far a plain fin stands out from the wall at a height: a concave sweep from its foot to two blocks. */
   private static double sweep(double foot, int h, double top) {
      if (h >= top) {
         return 2.0;
      }
      double u = 1.0 - h / top;
      return 2.0 + (foot - 2.0) * u * u;
   }

   private static Part outside(Form f, int tier, int h, int r, double d, int dx, int dz, double lm, double ao, double lo) {
      int tall = f.tierHeight;
      boolean big = tall >= 40;
      if (h < 0) {
         if (d <= r + 3.5) {
            return Part.PODIUM;
         }
      } else {
         if (h < (big ? 3 : 1) && d <= r + 1.5) {
            return Part.PLINTH;
         }
         if (f.stageTop(tier)) {
            if (h == tall - 3 && d <= r + 1.5) {
               return Part.CORNICE;
            }
            if (h >= tall - 2 && d <= r + 2.5) {
               return h == tall - 2 && d > r + 1.5 ? Part.GOLD : Part.CORNICE;
            }
         } else if (h >= tall - (big ? 2 : 1) && d <= r + 1.5) {
            return Part.CORNICE;
         }
         if (tier > 0 && f.stageTop(tier - 1)) {
            // a stage begins with a swept skirt rising from the ledge of the stage below
            int prev = f.radii[tier - 1];
            int skirt = tall / 5;
            if (h <= skirt) {
               double u = 1.0 - h / (double)(skirt + 1);
               if (d <= r + 0.5 + (prev - 2.5 - r) * u * u) {
                  return h == skirt || lo <= 0.6 ? Part.GOLD : Part.ROOF;
               }
            }
         }
         if (tier > 0 && h == 0 && f.stageTop(tier - 1)) {
            int prev = f.radii[tier - 1];
            if (d > prev + 1.5 && d <= prev + 2.5) {
               if (lm <= 0.6) {
                  return Part.LAMP;
               }
               if (alternate(dx, dz, 2 * (int)Math.round(Math.PI * (prev + 2) / 2.0))) {
                  return Part.PARAPET;
               }
            }
         }
      }
      int hh = Math.max(h, 0);
      double foot = tier == 0 ? f.foot - r : f.radii[tier - 1] - r + 1;
      double wide = r >= 36 ? 1.5 : r >= 22 ? 1.0 : 0.6;
      double q = ao - r;
      if (foot >= 12.0) {
         Part flying = flying(f, h, r, foot, q, lo, dx, dz);
         if (flying != null) {
            return flying;
         }
      } else if (lo <= wide && q > 0.0 && foot > 1.5) {
         double top = tall * 0.8;
         if (q <= sweep(foot, hh, top)) {
            return hh >= 1 && q > sweep(foot, hh + 1, top) ? Part.GOLD : Part.FIN;
         }
      }
      if (tier > 0) {
         // a pinnacle stands at the foot of every fin, on the ledge of the tier below
         int prev = f.radii[tier - 1];
         boolean major = foot >= 6.0;
         int p = major ? tall / 2 : Math.max(4, tall / 5);
         if (h >= 1 && h <= p + 2) {
            if (post(dx, dz, prev + 0.5, 0, 1)) {
               return h <= p ? Part.PINNACLE : h == p + 1 ? Part.GOLD : Part.ROD;
            }
            if (major && big && h <= p / 3 && post(dx, dz, prev + 0.5, 1, 1)) {
               return h == p / 3 ? Part.CORNICE : Part.PINNACLE;
            }
         }
      }
      return null;
   }

   /** A flying buttress: a pier far out from the wall with a pinnacle on it, and an arched flyer rising to the wall. */
   private static Part flying(Form f, int h, int r, double foot, double q, double lo, int dx, int dz) {
      int tall = f.tierHeight;
      int pier = tall / 2;
      if (q <= 0.0 || q > foot || lo > 2.5) {
         return null;
      }
      if (q >= foot - 5.0) {
         if (h <= pier) {
            return h == pier || h == -f.podium + 2 ? Part.CORNICE : h < -f.podium + 2 ? Part.PLINTH : h == pier - 1 ? Part.GOLD : Part.FIN;
         }
         double centre = r + foot - 2.5;
         if (h <= pier + 6) {
            return post(dx, dz, centre, 1, 1) ? h == pier + 6 ? Part.CORNICE : Part.PINNACLE : null;
         }
         if (post(dx, dz, centre, 0, 1)) {
            return h <= pier + 18 ? Part.PINNACLE : h == pier + 19 ? Part.GOLD : h == pier + 20 ? Part.ROD : null;
         }
         return null;
      }
      if (lo > 1.5 || q < 0.5) {
         return null;
      }
      double u = Math.clamp((q - 2.0) / (foot - 7.0), 0.0, 1.0);
      double high = tall * 0.88;
      double top = pier + (high - pier) * (1.0 - u);
      double spring = tall * 0.2;
      double under = Math.min(top - 3.0, spring + (high - 5.0 - spring) * (1.0 - u * u));
      if (h > top || h < under) {
         return null;
      }
      return h > top - 1.0 ? Part.GOLD : Part.FIN;
   }

   // ---- the wall ----

   /** Half the width of a lancet at a height, or below 0 outside it. */
   private static double lancet(double half, int h, int foot, int head) {
      if (h < foot || h > head) {
         return -1.0;
      }
      double spring = head - Math.max(2.0, half * 2.4);
      if (h <= spring) {
         return half;
      }
      return half * (1.0 - Math.pow((h - spring) / (head - spring + 1.0), 1.6));
   }

   private static Part wall(Form f, int h, int r, double d, int dx, int rel, int dz, double lm) {
      int tall = f.tierHeight;
      if (h == 0 || h == tall - 1) {
         return Part.BAND;
      }
      boolean outer = d > r - 0.5;
      // the great lancet in the middle of each face
      double half = r < 16 ? 0.6 : r * 0.07;
      int foot = (int)Math.round(tall * 0.18);
      int head = (int)Math.round(tall * 0.8);
      double open = lancet(half, h, foot, head);
      if (open >= 0.0 && lm <= open) {
         if (half >= 2.0 && (lm <= 0.5 || h == (foot + head) / 2 - 2)) {
            return Part.MULLION;
         }
         return outer ? Part.GLASS : Part.GLOW;
      }
      if (h >= foot - 1 && h <= head + 1) {
         double around = Math.max(open, Math.max(lancet(half, h - 1, foot, head), lancet(half, h + 1, foot, head)));
         if (around >= 0.0 && lm <= around + 1.2) {
            return h > head - Math.max(2.0, half * 2.4) ? Part.GOLD : Part.FRAME;
         }
      }
      // a smaller lancet either side of it where the face is broad enough
      if (r >= 24) {
         double side = Math.abs(lm - r * 0.22);
         double small = half / 2.0;
         int low = (int)Math.round(tall * 0.28);
         int high = (int)Math.round(tall * 0.62);
         double gap = lancet(small, h, low, high);
         if (gap >= 0.0 && side <= gap) {
            return outer ? Part.GLASS : Part.GLOW;
         }
         if (h >= low - 1 && h <= high + 1) {
            double around = Math.max(gap, Math.max(lancet(small, h - 1, low, high), lancet(small, h + 1, low, high)));
            if (around >= 0.0 && side <= around + 1.2) {
               return h > high - Math.max(2.0, small * 2.4) ? Part.GOLD : Part.FRAME;
            }
         }
      }
      if (tall >= 40 && (h % (tall / 5) == 0 || h == tall - 5)) {
         return Part.BAND;
      }
      return Part.WALL;
   }

   // ---- inside ----

   private static Part room(Form f, int tier, int h, int r, double d, int dx, int dz, double lm) {
      int tall = f.tierHeight;
      boolean big = tall >= 40;
      boolean hall = tier == 0;
      if (h == 0) {
         if (d <= 1.5) {
            return hall ? Part.DAIS_CORE : Part.DAIS;
         }
         if (hall && d <= 3.5) {
            return Part.DAIS;
         }
         if (Math.abs(d - 5.0) <= 0.5) {
            return hall || (dx + dz & 1) == 0 ? Part.FLOOR_GOLD : Part.LIGHT;
         }
         if (Math.abs(d - (r - 5.0)) <= 0.7 && lm <= 0.5) {
            return Part.LIGHT;
         }
         if (hall && lm <= 0.5 && d > 6.0 && d < r - 6.0) {
            return Part.FLOOR_GOLD;
         }
         if (Math.abs(d - r / 2.0) <= 0.5 || Math.abs(d - (r - 3.0)) <= 0.5) {
            return Part.FLOOR_B;
         }
         return ((int)Math.floor(d) / 3 + (alternate(dx, dz, 16) ? 1 : 0)) % 2 == 0 ? Part.FLOOR_A : Part.FLOOR_C;
      }
      if (h == tall - 1) {
         if (d <= (hall && big ? 3.5 : 0.0) || Math.abs(d - 4.5) <= 0.5 && !hall) {
            return Part.LIGHT;
         }
         if (hall && Math.abs(d - 5.0) <= 0.5) {
            return Part.GOLD;
         }
         return Math.abs(d - r / 2.0) <= 0.7 && post(dx, dz, r / 2.0, 0, 1) ? Part.LIGHT : Part.CEILING;
      }
      // eight columns stand in a ring inside the wall
      double ring = r - (big ? 7.0 : 5.0);
      int stout = big && r >= 24 ? 1 : 0;
      if (post(dx, dz, ring, stout, 1)) {
         if (stout == 0) {
            return h == tall / 2 ? Part.LIGHT : Part.PILLAR;
         }
         return h % 10 == 5 ? Part.GOLD : h % 10 == 6 ? Part.LAMP : Part.PILLAR;
      }
      if ((h <= (big ? 2 : 1) || h >= tall - (big ? 3 : 2)) && post(dx, dz, ring, stout + 1, 1)) {
         return Part.PILLAR_CAP;
      }
      // a ring of gold and light hangs over the dais of the hall
      if (hall && h == (int)Math.round(tall * 0.56) && Math.abs(d - (big ? 9.0 : 5.0)) <= 0.6) {
         return Part.HALO;
      }
      return Part.AIR;
   }

   // ---- the crown ----

   /** How far from the centre a rib of the crown stands at a height: out from the rim, then in to close at the top. */
   private static double rib(Form f, double c, double top) {
      double u = Math.clamp(c / top, 0.0, 1.0);
      return f.radii[TIERS - 1] * Math.pow(Math.cos(Math.PI / 2.0 * u), 0.6) + 10.0 * f.crown / 100.0 * Math.sin(Math.PI * u);
   }

   private static Part crown(Form f, int dx, int c, int dz, double d, double lm, double ao, double lo) {
      int rim = f.radii[TIERS - 1];
      int tall = f.crown;
      double scale = tall / 100.0;
      if (c == 0) {
         return d <= rim + 2.5 ? d > rim + 1.5 ? Part.GOLD : Part.ROOF : Part.NONE;
      }
      // the needle: a spike held by the ribs, pointing up at the sky and down at the light
      double hold = tall * 0.62;
      double start = tall * 0.45;
      if (c >= start) {
         double thick = c <= hold ? 3.0 * scale * (c - start) / (hold - start) : 3.0 * scale * Math.pow(1.0 - (c - hold) / (tall - hold), 0.8);
         if (d <= thick + 0.3) {
            return c == tall - 1 ? Part.ROD : c == tall - 2 ? Part.BEACON : c >= tall - 12 * scale || c < hold - 2 ? Part.GOLD : Part.NEEDLE;
         }
      }
      // the light the crown is closed round
      double middle = tall * 0.3;
      double orb = Math.max(2.0, 6.0 * scale);
      double from = Math.sqrt(d * d + (c - middle) * (c - middle));
      if (from <= orb) {
         return from <= orb - 1.0 ? Part.ORB : Part.ORB_SHELL;
      }
      // a circlet round the rim, set with lights
      if (c <= Math.max(2, (int)Math.round(3 * scale)) && Math.abs(d - (rim + 1.0)) <= 0.9) {
         return lm <= 0.6 && c == 2 ? Part.ORB : Part.GOLD;
      }
      if (c <= hold) {
         double here = rib(f, c, hold);
         double next = rib(f, c + 1, hold);
         double thick = scale >= 0.8 ? 1.2 : 0.7;
         if (lo <= (scale >= 0.8 ? 1.5 : 0.6) && ao >= Math.min(here, next) - thick && ao <= Math.max(here, next) + thick) {
            return hash(dx, c, dz) % 5 == 0 ? Part.GOLD_ALT : Part.GOLD;
         }
         // a hoop binds the ribs where the crown is widest
         int low = (int)Math.round(hold * 0.42);
         if ((c == low || scale >= 0.8 && c == low + 1) && Math.abs(d - here) <= 0.7) {
            return Part.GOLD;
         }
      }
      // a small pinnacle between each pair of ribs
      int p = (int)Math.round(tall * 0.14);
      if (c <= p + 2 && post(dx, dz, rim + 1.0, 0, 0)) {
         return c <= p ? Part.PINNACLE : c == p + 1 ? Part.GOLD : Part.ROD;
      }
      return Part.NONE;
   }
}
