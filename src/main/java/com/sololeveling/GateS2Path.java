package com.sololeveling;

/** What the server and the art of gate s2 must agree on. Plain Java. */
public final class GateS2Path {
   private GateS2Path() {
   }

   /** Where his wheel is on its bow, in blocks from his feet: ahead and to the side. {@code t} from 0 to 1, there and back. */
   public static double[] bow(double t, int side) {
      double a = Math.PI * 2 * Math.clamp(t, 0, 1);
      return new double[]{7 - 7 * Math.cos(a), side * 5.5 * Math.sin(a)};
   }
}
