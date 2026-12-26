package com.sololeveling;

import java.util.ArrayList;
import java.util.List;

/** Where in gate s6 everyone stands, as a table: also for the check that nobody stands in a wall. No game code here. */
final class GateS6Spots {
   static final char NOVICE = 'n', MAGPIE = 'm', LENDER = 'l', ANSWERER = 'a', SUNDERER = 's', QUICK = 'q';
   /** A red gate's guest, in the side way. */
   static final int GUEST = 7;

   private GateS6Spots() {
   }

   /** A kind of creature, how many of it one hunter meets, and all the places it may stand: x (for the first arrangement), z, turn. */
   record Spot(char kind, int usual, double[][] at) {
   }

   private static final Spot[][] FIRST = {
      // 1, the Yard: three rows on their stones, looking at whoever comes in; one behind them under the roof
      {new Spot(NOVICE, 7, new double[][] {{-6, 66, 0}, {6, 66, 0}, {0, 62, 0}, {-6, 62, 0}, {6, 62, 0}, {-3, 58, 0}, {3, 58, 0}, {0, 66, 0}, {0, 58, 0}, {-9, 60, 0}, {9, 60, 0}, {-9, 64, 0}, {9, 64, 0}, {0, 70, 0}}),
         new Spot(LENDER, 1, new double[][] {{0, 53, 0}, {-5, 53, 0}})},
      // 2, the Mere
      {new Spot(MAGPIE, 4, new double[][] {{-52, 47, -60}, {-47, 45, -60}, {-55, 41, -40}, {-44, 50, -100}, {-58, 49, -80}, {-50, 53, -140}, {-46, 40, -60}, {-59, 44, -80}}),
         new Spot(LENDER, 2, new double[][] {{-60, 40, -60}, {-54, 36, -40}, {-61, 51, -90}, {-49, 36, -30}}), new Spot(NOVICE, 2, new double[][] {{-41, 48, -90}, {-42, 44, -80}, {-43, 53, -110}, {-40, 41, -60}})},
      // 3, the Old School: the big one in the middle of the floor, back to back with nobody
      {new Spot(SUNDERER, 1, new double[][] {{-57, 5, 0}, {-52, 4, 0}}), new Spot(ANSWERER, 3, new double[][] {{-62, 8, 0}, {-52, 8, 0}, {-57, 0, 0}, {-65, 3, -40}, {-49, 3, 40}, {-57, 10, 0}}),
         new Spot(LENDER, 2, new double[][] {{-66, -1, -30}, {-48, -1, 30}, {-61, -2, 0}, {-53, -2, 0}}), new Spot(MAGPIE, 2, new double[][] {{-66, 11, -20}, {-48, 11, 60}, {-67, 6, -30}, {-47, 6, 90}})},
      // 4, the Shoulder
      {new Spot(QUICK, 1, new double[][] {{0, 32.4, 0}, {-2.6, 33.6, 0}}), new Spot(ANSWERER, 3, new double[][] {{-5, 36, 0}, {5, 36, 0}, {0, 38.5, 0}, {-8, 35, -30}, {8, 35, 30}, {3, 39, 0}}),
         new Spot(MAGPIE, 2, new double[][] {{-11, 36, -60}, {11, 36, 60}, {-10, 38, -60}, {10, 38, 60}})}
   };
   /** What stands otherwise by the east. */
   private static final Spot[][] SECOND = {
      // the Grove
      {new Spot(MAGPIE, 4, new double[][] {{52, 48, 60}, {47, 44, 60}, {54, 42, 40}, {46, 49, 90}, {58, 48, 80}, {51, 53, 140}, {45, 38, 60}, {60, 45, 80}}),
         new Spot(LENDER, 2, new double[][] {{61, 38, 60}, {54, 37, 40}, {62, 50, 90}, {46, 34, 30}}), new Spot(NOVICE, 2, new double[][] {{42, 47, 90}, {44, 42, 80}, {46, 54, 110}, {40, 44, 60}})},
      // the Split Rocks
      {new Spot(SUNDERER, 1, new double[][] {{57, 5, 0}, {58, 9, 0}}), new Spot(ANSWERER, 3, new double[][] {{61, 9, 0}, {53, 10, 0}, {57, 0, 0}, {66, 5, 40}, {50, 5, -40}, {57, 13, 0}}),
         new Spot(LENDER, 2, new double[][] {{57, -5, 0}, {70, 7, 60}, {54, -8, 0}, {71, -2, 50}}), new Spot(MAGPIE, 2, new double[][] {{61, 17, 0}, {56, 17, 0}, {48, 9, -60}, {71, 6, 60}})}
   };

   static Spot[] of(int group, int arrangement) {
      return arrangement == 1 && (group == 2 || group == 3) ? SECOND[group - 2] : FIRST[group - 1];
   }

   /** Where those of a wave come up: about the stone, out of each other's way. */
   static double[][] waves(int arrangement) {
      return arrangement == 0
         ? new double[][] {{-13, 62}, {13, 62}, {-9, 70}, {9, 70}, {-13, 65}, {13, 65}, {-4, 71}, {4, 71}, {-12, 59}, {12, 59}, {-8, 66}, {8, 66}}
         : new double[][] {{39, 46}, {61, 46}, {46, 56}, {54, 56}, {47, 34}, {55, 34}, {38, 50}, {62, 49}, {41, 54}, {61, 36}, {44, 36}, {62, 43}};
   }

   /** The ring the wall of swords stands on: {x, z}. */
   static List<int[]> wall() {
      List<int[]> out = new ArrayList<>();
      for (int x = -23; x <= 23; x++) {
         for (int z = -23; z <= 23; z++) {
            double r = Math.hypot(x, z);
            if (r >= 21.2 && r < 22.7) {
               out.add(new int[] {x, z});
            }
         }
      }
      return out;
   }

   /** Where the chest stands beside the stone of a hold. */
   static double[] chest(int arrangement) {
      return arrangement == 0 ? new double[] {4, -24, 60} : new double[] {46, -18, 46};
   }

   /** For the check: {x, foot, z} of everything here. */
   static List<double[]> all(int arrangement) {
      List<double[]> out = new ArrayList<>();
      for (int group = 1; group <= 4; group++) {
         for (Spot spot : of(group, arrangement)) {
            for (double[] at : spot.at) {
               out.add(new double[] {at[0], GateS6Hill.foot(at[0], at[1]), at[1], group, spot.kind});
            }
         }
      }
      for (double[] at : waves(arrangement)) {
         out.add(new double[] {at[0], GateS6Hill.foot(at[0], at[1]), at[1], 5, 'w'});
      }
      double[] c = chest(arrangement);
      out.add(new double[] {c[0], c[1], c[2], 6, 'c'});
      return out;
   }
}
