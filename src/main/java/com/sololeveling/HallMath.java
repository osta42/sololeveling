package com.sololeveling;

/** The dice the halls were laid with, for drawing them the same. */
public final class HallMath {
   private HallMath() {
   }

   public static double hash(int x, int y, int z) {
      return Sculpt.hash(x, y, z);
   }

   /** Where a floor stands on the lift's dials, in radians clockwise from the top. */
   public static double angle(double floor) {
      return SculptProps.angle(floor);
   }
}
