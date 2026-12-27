package com.sololeveling;

/** What the art of the Foundling Moon asks of its place. */
public final class GateB5Look {
   private GateB5Look() {
   }

   /** How high over the ground it left this thing hangs, less what it stands on. */
   public static double adrift(int i) {
      return i < GateB5Shapes.ADRIFT.length ? GateB5Shapes.ADRIFT[i][1] - 0.45 : 0;
   }
}
