package com.sololeveling;

/**
 * Where everything of the Kennels is (docs/floors/04-kennels.md): rings about the middle of the feeding pit. Plain
 * numbers, shared by the blocks, the carved bars, the beasts' ways and the fight. A bearing is a compass angle: 0 north,
 * 90 east, 180 south, where the lift is.
 */
final class Floor04Ground {
   static final double PIT = 14.5, RIM = 16.8, INNER_IN = 19, INNER_OUT = 25, MIDDLE_WALK = 28.5, MIDDLE_IN = 32, MIDDLE_OUT = 40, OUTER_WALK = 43.5, OUTER = 47, BACK = 57.5;
   static final int PIT_FLOOR = -4;
   /** The six cages of the middle ring that go through, each with a shutter on its inner face. */
   static final int[] SHUTTERS = {45, 90, 135, 225, 270, 315};
   /** The three levers and the grates their meat falls on: bearing, distance of the grate, distance of the lever. */
   static final double[][] LEVERS = {{250, OUTER_WALK, 45.9}, {110, OUTER_WALK, 45.9}, {70, MIDDLE_WALK, 30.9}};
   private static final double GAP = Math.toDegrees(3.5 / 22);
   /** The five inner cages, from one bearing to another; between them are the three gaps. */
   static final double[][] INNER = {{-22.5, 22.5}, {22.5, 90 - GAP}, {90 + GAP, 180 - GAP}, {180 + GAP, 270 - GAP}, {270 + GAP, 337.5}};
   /** The great cage: half its width, its back and its face. */
   static final int GREAT = 17, GREAT_BACK = -57, GREAT_FACE = -46;

   private Floor04Ground() {
   }

   static double x(double r, double bearing) {
      return r * Math.sin(Math.toRadians(bearing));
   }

   static double z(double r, double bearing) {
      return -r * Math.cos(Math.toRadians(bearing));
   }

   /** 0 to 360. */
   static double bearing(double x, double z) {
      double b = Math.toDegrees(Math.atan2(x, -z));
      return b < 0 ? b + 360 : b;
   }

   /** From -180 to 180. */
   static double turn(double degrees) {
      return Math.IEEEremainder(degrees, 360);
   }

   /** Blocks along the ring from this bearing to that. */
   static double along(double r, double bearing, double to) {
      return Math.toRadians(turn(to - bearing)) * r;
   }

   /** The seven outer cages of each side; the side is 1 for the east. */
   static double[] outer(int side, int i) {
      double step = (168.75 - 28) / 7, a = 28 + step * i, b = a + step;
      return side > 0 ? new double[] {a, b} : new double[] {360 - b, 360 - a};
   }

   /** The Keeper's post stands where the fourth cage of the east side would. */
   static boolean keeper(int side, int i) {
      return side > 0 && i == 3;
   }

   static boolean through(double bearing) {
      for (int s : SHUTTERS) {
         if (Math.abs(turn(bearing - s)) < 1) {
            return true;
         }
      }
      return false;
   }

   /** The height of the vault's underside. */
   static double vault(double r) {
      return 23 + 15 * Math.sqrt(Math.max(0, 1 - r * r / (58.0 * 58.0)));
   }

   /** The great hole's edges at a height: where the innermost bent bars stand (west, east). It closes at 13. */
   static double[] hole(double y) {
      double low = smooth(y / 5), high = smooth((y - 5) / 8);
      return y < 5 ? new double[] {-2.9 - .5 * low, 2.9 + 2.5 * low} : new double[] {-3.4 + 2.4 * high, 5.4 - 4 * high};
   }

   static double smooth(double t) {
      t = Math.clamp(t, 0.0, 1.0);
      return t * t * (3 - 2 * t);
   }

   /** The barriers of a shutter: is this block, of its lowest four, one of them? */
   static boolean shutter(int x, int z, int bearing) {
      double r = Math.hypot(x, z);
      return r >= MIDDLE_IN - .5 && r < MIDDLE_IN + .5 && Math.abs(along(r, bearing, bearing(x, z))) <= 2.6;
   }
}
