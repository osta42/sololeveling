package com.sololeveling;

import static com.sololeveling.Floor11Figures.CLOUD;
import static com.sololeveling.Floor11Figures.DEEPICE;
import static com.sololeveling.Floor11Figures.FROST;
import static com.sololeveling.Floor11Figures.GLOVE;
import static com.sololeveling.Floor11Figures.ICE;
import static com.sololeveling.Floor11Figures.RIME;
import static com.sololeveling.Floor11Figures.SHADOW;
import static com.sololeveling.Floor11Figures.SOOT;
import static com.sololeveling.Sculpt.BRASS;
import static com.sololeveling.Sculpt.IRON;
import static com.sololeveling.Sculpt.OLDBRASS;
import static com.sololeveling.Sculpt.STEEL;
import static com.sololeveling.Sculpt.hash;
import static com.sololeveling.Sculpt.mix;
import static com.sololeveling.Sculpt.v;

import com.sololeveling.Sculpt.Mat;
import java.util.ArrayList;
import java.util.List;

/** What is carved on floor 11 and is no creature: the hall's fittings in one shape, and the things that move or are used. */
public final class Floor11Shapes {
   static final Mat TUBELIGHT = Sculpt.mat(Sculpt.GLOW, 3, 0, 0xcfeeff), MILK = Sculpt.mat(Sculpt.GLOW, 2, 0, 0xb9e6ff), WHITELAMP = Sculpt.mat(Sculpt.GLOW, 4, 0, 0xf4fbff),
      ORANGE = Sculpt.mat(Sculpt.GLOW, 3, 0, 0xff9238), DIMORANGE = Sculpt.mat(Sculpt.GLOW, 1, 0, 0xb35a18), CHALK = Sculpt.mat(Sculpt.CLOTH, .1, 0, 0xc9c8bf, 0xb7b6ad, 0xd8d7cf),
      CORK = Sculpt.mat(Sculpt.ROCK, 0, 0, 0x94714a, 0x84633f, 0xa27f56, 0x755636), LEAD = Sculpt.mat(Sculpt.METAL, 0, .4, 0x5a6069, 0x50565e, 0x656c75),
      ENAMEL = Sculpt.mat(Sculpt.METAL, 0, .6, 0xc3ccd3, 0xb4bec6, 0xd2dae0), VERDI = Sculpt.mat(Sculpt.METAL, 0, .5, 0x4c8f7d, 0x43806f, 0x589d8a),
      PANE = Sculpt.mat(Sculpt.GLOW, .7, 0, 0x8fc4dd), WET = Sculpt.mat(Sculpt.TILE, .1, 0, 0x35505c, 0x2f4853), AIR = Sculpt.mat(Sculpt.GLOW, .8, 0, 0xe4f3fb),
      WOOD = Sculpt.mat(Sculpt.PLANK, 0, 0, 0x5b4128, 0x4f3822, 0x674a2f);

   /** A cluster of figures drawn whole when near, simply when far; {@code mid} and {@code whole} may be missing. */
   public record Group(String whole, String mid, String far, double x, double y, double z) {
   }

   public static final List<Group> GROUPS = new ArrayList<>();
   private static final List<int[]> CHUNKS = new ArrayList<>();

   static {
      for (int r = 0; r < Floor11Aisles.RUNS.size(); r++) {
         Floor11Aisles.Run run = Floor11Aisles.RUNS.get(r);
         int[] blocks = run.blocks();
         for (int from = 0; run.clear() && from < blocks.length; from += 3) {
            int to = Math.min(blocks.length, from + 3);
            String name = "k" + r + "_" + from;
            CHUNKS.add(new int[] {r, from, to});
            GROUPS.add(new Group(name, null, name + "f", run.x(), 3, (blocks[from] + blocks[to - 1]) / 2.0));
         }
      }
      for (int w = 0; w < 4; w++) {
         for (int g = 0; g < 4; g++) {
            double a = Math.PI * (w + .5) / 4, d = 22.5 + g * 3;
            GROUPS.add(new Group(g == 0 ? "h" + w + "_0" : null, "h" + w + "_" + g + "m", "h" + w + "_" + g + "f", Math.cos(a) * d, 6 + g * 7.5, -46 - Math.sin(a) * d));
         }
      }
   }

   private Floor11Shapes() {
   }

   static List<String> all() {
      return List.of("hall", "standee_coat", "standee_gown", "fanwing", "slump", "understudy", "bowed", "trolley", "rack_long", "rack_short", "grip", "breath", "slabs", "strip", "wedge", "draught", "tongs", "flywheels",
         "heap", "icicle");
   }

   static void make(String name, SculptProps s) {
      switch (name) {
         case "hall" -> hall(s);
         case "standee_coat" -> Floor11Figures.standee(s, false);
         case "standee_gown" -> Floor11Figures.standee(s, true);
         case "fanwing" -> Floor11Figures.fanwing(s);
         case "slump" -> Floor11Figures.slump(s);
         case "understudy" -> Floor11Figures.understudy(s, false);
         case "bowed" -> Floor11Figures.understudy(s, true);
         case "trolley" -> trolley(s);
         case "rack_long" -> rack(s, 13);
         case "rack_short" -> rack(s, 11);
         case "grip" -> grip(s);
         case "breath" -> breath(s);
         case "slabs" -> slabs(s);
         case "strip" -> strip(s);
         case "wedge" -> wedge(s);
         case "draught" -> draught(s);
         case "tongs" -> tongs(s, 0, 0, 0);
         case "flywheels" -> flywheels(s);
         case "heap" -> heap(s);
         case "icicle" -> icicle(s);
         default -> {
         }
      }
   }

   private static void root(SculptProps s) {
      s.bone("root", "", null);
      s.blocksAt(0, 0, 0, 0);
   }

   // ---------------------------------------------------------------- the hall

   private static void hall(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      racks(s);
      kept(s);
      overhead(s);
      walls(s);
      pipes(s);
      landing(s);
      office(s);
      thawing(s);
      crossing(s);
      house(s);
   }

   /** Brass, two cut corners, a hole, a loop of waxed linen, five figures and the star of six arms. Its pin at this place; it faces along {@code f}. */
   private static void tag(SculptProps s, double x, double y, double z, double f, int seed) {
      double k = 1;
      s.part(x, y - .62 * k, z - .15 * k, x + f * .03, y - .2 * k, z + .15 * k, BRASS);
      s.part(x, y - .22 * k, z - .09 * k, x + f * .028, y - .12 * k, z + .09 * k, BRASS);
      s.limb(v(x + f * .02, y - .14, z), v(x - f * .02, y + .06, z), .03, GLOVE);
      if (seed % 3 == 0) {
         for (int i = 0; i < 3; i++) {
            double a = Math.PI * i / 3;
            s.bar(v(x + f * .034, y - .5 - Math.sin(a) * .07, z - Math.cos(a) * .07), v(x + f * .034, y - .5 + Math.sin(a) * .07, z + Math.cos(a) * .07), v(1, 0, 0), .012, .02, SOOT);
         }
         s.part(x + f * .028, y - .36, z - .1, x + f * .04, y - .32, z + .1, SOOT);
      }
   }

   private static void racks(SculptProps s) {
      for (int r = 0; r < Floor11Aisles.RUNS.size(); r++) {
         Floor11Aisles.Run run = Floor11Aisles.RUNS.get(r);
         s.bone("r" + r, "root", null);
         s.blocksAt(0, 0, 0, 0);
         double x = run.x(), z0 = run.z0() - .5, z1 = run.z1() + .5;
         int[] blocks = run.blocks();
         for (int side = -1; side <= 1; side += 2) {
            double q = x + side * 1.5;
            // rails along the shelves' edges, uprights at every seam
            for (double y : new double[] {3.32, 7.32}) {
               s.part(q - .07, y, z0 - .04, q + .09, y + .2, z1 + .04, IRON);
            }
            s.part(q - .05, 0, z0, q + .07, .14, z1, IRON);
            for (int i = 0; i <= blocks.length; i++) {
               double z = i < blocks.length ? blocks[i] - 1.5 : blocks[i - 1] + 1.5;
               s.part(q - .08, 0, z - .09, q + .08, 7.9, z + .09, IRON);
               s.part(q - .1, 3.2, z - .16, q + .12, 3.62, z + .16, OLDBRASS);
            }
            // a number plate on its cheek, hoarfrost hanging from the upper shelf
            for (int i = 0; i < blocks.length; i++) {
               double h = hash(r, i, side + 5);
               s.shard(v(q + side * .02, 7.5, blocks[i] - 1 + h), v(q + side * .1, 6.8 - h * .5, blocks[i] - .9 + h), .16, FROST);
               if (h < .5) {
                  s.shard(v(q + side * .02, 3.5, blocks[i] + 1 - h), v(q + side * .08, 3.05 - h * .3, blocks[i] + .9 - h), .12, FROST);
               }
            }
         }
         for (double z : new double[] {z0 - .03, z1 + .03}) {
            s.part(x - .5, 4.2, z - .03, x + .5, 4.9, z + .03, BRASS);
            s.part(x - .32, 4.38, z - .05, x - .18, 4.72, z + .05, SOOT);
            s.part(x + .02, 4.38, z - .05, x + .32, 4.48, z + .05, SOOT);
         }
         // the tubes along the back of each shelf: the figures stand dark before them
         double back = x - run.face() * .4;
         for (int storey = 0; storey < 2; storey++) {
            double y = storey * 4 + 2.9;
            boolean gone = Floor11Aisles.missing(run.x(), 29, storey) && run.z0() == 27;
            double from = gone ? 33.6 : z0 + .6;
            if (from < z1 - .6 && run.clear()) {
               s.limb(v(back, y, from), v(back, y, z1 - .6), .1, TUBELIGHT);
               s.limb(v(back, y + .1, from), v(back, y + .1, z1 - .6), .16, ENAMEL);
            }
            for (int zc : blocks) {
               if (Floor11Aisles.missing(run.x(), zc, storey)) {
                  // carried off: a wet square, still the shape of a block
                  s.part(x - 1.2, 4.005, zc - 1.15, x + 1.2, 4.03, zc + 1.2, WET);
                  s.part(x - .6, 4.02, zc - .4, x + .9, 4.05, zc + .7, DEEPICE);
               } else if (!run.clear() && Floor11Aisles.pane(run.x(), zc, storey)) {
                  Floor11Figures.shadow(s, x, storey * 4, zc, run.face() * 90);
                  s.blocksAt(0, 0, 0, 0);
                  tag(s, x + run.face() * 1.52, storey * 4 + 2.75, zc + .9, run.face(), zc);
               }
            }
         }
      }
      // what the fan-winged hang from: brass arms under the shelves
      s.bone("hooks", "root", null);
      for (int[] h : Floor11Aisles.HOOKS) {
         double side = Math.signum(h[0]);
         s.limb(v(h[0] - side * .55, 5.3, h[1]), v(h[0] + side * .1, 5, h[1]), .1, OLDBRASS);
         s.limb(v(h[0] - side * .5, 4.6, h[1]), v(h[0], 5, h[1]), .07, OLDBRASS);
         s.ring(v(h[0], 4.85, h[1]), v(0, 0, 1), .14, .05, .05, 6, BRASS, 0);
      }
   }

   private static void kept(SculptProps s) {
      for (int[] chunk : CHUNKS) {
         Floor11Aisles.Run run = Floor11Aisles.RUNS.get(chunk[0]);
         int[] blocks = run.blocks();
         for (int lod = 0; lod < 2; lod++) {
            s.bone("k" + chunk[0] + "_" + chunk[1] + (lod == 0 ? "" : "f"), "root", null);
            for (int i = chunk[1]; i < chunk[2]; i++) {
               for (int storey = 0; storey < 2; storey++) {
                  if (Floor11Aisles.missing(run.x(), blocks[i], storey) || storey == 0 && Floor11Aisles.cell(run.x(), blocks[i]) >= 0) {
                     continue;
                  }
                  int seed = chunk[0] * 61 + blocks[i] * 2 + storey;
                  double shift = (hash(seed, 1, 51) - .5) * .5;
                  Floor11Figures.kept(s, run.x(), storey * 4, blocks[i] + shift, run.face() * 90, seed, lod * 2);
                  s.blocksAt(0, 0, 0, 0);
                  if (lod == 0) {
                     tag(s, run.x() + run.face() * 1.52, storey * 4 + 2.75, blocks[i] + .95, run.face(), seed);
                  }
               }
            }
         }
      }
      // the sleepers' blocks have their tags too
      s.bone("tags", "root", null);
      for (int i = 0; i < Floor11Aisles.CELLS.length; i++) {
         Floor11Aisles.Cell c = Floor11Aisles.CELLS[i];
         if (c.fx() != 0) {
            tag(s, c.x() + c.fx() * 1.52, 3.3, c.z() + .95, c.fx(), i * 3);
         }
         if (c.alone()) {
            for (int q = -1; q <= 1; q += 2) {
               for (int e = -1; e <= 1; e += 2) {
                  s.part(c.x() + q * 1.5 - .1, 0, c.z() + e * 1.5 - .1, c.x() + q * 1.5 + .1, 3.7, c.z() + e * 1.5 + .1, IRON);
               }
               s.part(c.x() - 1.62, 3.4, c.z() + q * 1.5 - .06, c.x() + 1.62, 3.62, c.z() + q * 1.5 + .06, OLDBRASS);
               s.part(c.x() + q * 1.5 - .06, 3.4, c.z() - 1.62, c.x() + q * 1.5 + .06, 3.62, c.z() + 1.62, OLDBRASS);
            }
         }
      }
      double[][] arc = {{4, 41}, {49, 86}, {94, 131}, {139, 176}};
      for (int w = 0; w < 4; w++) {
         for (int row = 0; row < 12; row++) {
            double r = 21.42 + row;
            int n = 6 + row / 4;
            for (int i = 0; i < n; i++) {
               // front row, beside the middle stair: one place is empty
               if (row == 0 && w == 2 && i == 0) {
                  continue;
               }
               double a = Math.toRadians(arc[w][0] + (arc[w][1] - arc[w][0]) * (i + .5 + .3 * (hash(row, i, w + 53) - .5)) / n), c = Math.cos(a), q = Math.sin(a);
               int seed = 4000 + w * 400 + row * 20 + i;
               for (int lod = row < 2 ? 0 : 1; lod < 3; lod++) {
                  s.bone("h" + w + "_" + row / 3 + (lod == 0 ? "" : lod == 1 ? "m" : "f"), "root", null);
                  Floor11Figures.kept(s, c * r, Floor11Aisles.ROW[row], -46 - q * r, Math.toDegrees(Math.atan2(-c, q)), seed, lod);
               }
            }
         }
      }
   }

   private static void shade(SculptProps s, double x, double y, double z, double roof) {
      s.limb(v(x, y + .3, z), v(x, roof, z), .07, IRON);
      s.disc(v(x, y + .34, z), v(0, 1, 0), .2, .2, 3, OLDBRASS);
      s.disc(v(x, y + .2, z), v(0, 1, 0), .5, .12, 5, ENAMEL);
      s.disc(v(x, y + .1, z), v(0, 1, 0), .78, .1, 6, ENAMEL);
      s.disc(v(x, y + .03, z), v(0, 1, 0), .36, .2, 4, TUBELIGHT);
   }

   private static void overhead(SculptProps s) {
      int[] aisles = {0, -10, 10, -20, 20, -30, 30, -41, 41};
      for (int i = 0; i < aisles.length; i++) {
         s.bone("lamps" + i, "root", null);
         s.blocksAt(0, 0, 0, 0);
         for (int z = -34; z <= 57; z += 9) {
            if (z > 3 && z < 23 && aisles[i] == 0) {
               continue;
            }
            shade(s, aisles[i], 7.4, z, Math.abs(aisles[i]) < 14 || z > 3 && z < 23 ? 26 : 16);
         }
         // the ducts the cold comes down from, a shuttered mouth over every aisle
         double x = aisles[i] + (aisles[i] < 0 ? -2.2 : 2.2);
         for (int part = 0; part < 2; part++) {
            double z0 = part == 0 ? 24 : -36, z1 = part == 0 ? 58 : 2, y = Math.abs(aisles[i]) < 14 ? 23 : 13;
            s.part(x - .75, y, z0, x + .75, y + 1.2, z1, VERDI);
            s.part(x - .6, y - .06, z0 + .1, x + .6, y + 1.3, z1 - .1, LEAD);
            for (double z = z0 + 1; z < z1; z += 5.5) {
               s.part(x - .84, y - .1, z - .12, x + .84, y + 1.3, z + .12, OLDBRASS);
               s.limb(v(x, y + 1.2, z), v(x, Math.abs(aisles[i]) < 14 ? 26 : 16, z), .08, IRON);
            }
            double m = (z0 + z1) / 2;
            s.part(x - .95, y - .5, m - 1.5, x + .95, y + .05, m + 1.5, OLDBRASS);
            for (int k = 0; k < 5; k++) {
               s.bar(v(x - .8, y - .5, m - 1.1 + k * .55), v(x + .8, y - .5, m - 1.1 + k * .55), v(0, .5, 1), .5, .05, VERDI);
            }
            s.shard(v(x - .5, y - .5, m), v(x - .6, y - 1.5, m + .1), .2, FROST);
            s.shard(v(x + .4, y - .5, m + .8), v(x + .4, y - 1.2, m + .8), .16, FROST);
         }
      }
      // the rail the tongs run on, across the Crossing, and four of them at rest
      s.bone("rail", "root", null);
      s.part(-44, 15.6, 12.8, 44, 15.9, 13.2, IRON);
      s.part(-44, 15.3, 12.94, 44, 15.62, 13.06, IRON);
      for (int x = -40; x <= 40; x += 10) {
         s.limb(v(x, 15.9, 13), v(x, 26, 13), .14, IRON);
         s.part(x - .3, 15.5, 12.7, x + .3, 16.1, 13.3, OLDBRASS);
      }
      int n = 0;
      for (double x : new double[] {-35, -28, -9, 38}) {
         s.bone("tongs" + n++, "root", v(x, 15.4, 13));
         tongs(s, x, 15, 13);
      }
   }

   /** Block tongs: a runner on its rail, a chain, two curved jaws. Their rail at this height. */
   private static void tongs(SculptProps s, double x, double y, double z) {
      s.blocksAt(0, 0, 0, 0);
      s.part(x - .4, y + .1, z - .28, x + .4, y + .4, z + .28, OLDBRASS);
      for (int q = -1; q <= 1; q += 2) {
         s.disc(v(x + q * .25, y + .75, z + .22), v(0, 0, 1), .17, .08, 5, STEEL);
         s.disc(v(x + q * .25, y + .75, z - .22), v(0, 0, 1), .17, .08, 5, STEEL);
      }
      for (int i = 0; i < 6; i++) {
         s.bar(v(x, y - i * .32, z), v(x, y - .36 - i * .32, z), (i & 1) == 0 ? v(1, 0, 0) : v(0, 0, 1), .16, .05, IRON);
      }
      double j = y - 2.1;
      s.disc(v(x, j, z), v(0, 0, 1), .22, .24, 5, BRASS);
      for (int q = -1; q <= 1; q += 2) {
         s.bar(v(x - q * .35, j + .35, z), v(x + q * .75, j - .7, z), v(0, 0, 1), .16, .14, STEEL);
         s.bar(v(x + q * .74, j - .64, z), v(x + q * .95, j - 1.5, z), v(0, 0, 1), .18, .15, STEEL);
         s.bar(v(x + q * .95, j - 1.45, z), v(x + q * .6, j - 2.1, z), v(0, 0, 1), .16, .13, STEEL);
         s.shard(v(x + q * .64, j - 2, z), v(x + q * .3, j - 2.25, z), .14, STEEL);
      }
   }

   private static void feather(SculptProps s, double x, double y, double z, double nx, double nz, int seed) {
      int n = 3 + (int)(hash(seed, 1, 61) * 3);
      for (int i = 0; i < n; i++) {
         double a = (i - (n - 1) / 2.0) * .55 + (hash(seed, i, 62) - .5) * .4, len = .5 + .7 * hash(seed, i, 63), side = Math.sin(a) * len, up = Math.cos(a) * len * (seed % 2 == 0 ? 1 : -1);
         s.bar(v(x, y, z), v(x + nx * len * .45 + nz * side, y + up, z + nz * len * .45 + nx * side), v(nz, 0, nx), .17, .04, FROST);
      }
   }

   private static void walls(SculptProps s) {
      s.bone("wallW", "root", null);
      s.blocksAt(0, 0, 0, 0);
      for (int z = -36; z <= 58; z += 4) {
         double y = 3 + 9 * hash(z, 2, 64);
         feather(s, -44.45, y, z + hash(z, 3, 64) * 2, 1, 0, z + 100);
         feather(s, -44.45, 11 + 4 * hash(z, 4, 64), z + 1.5, 1, 0, z + 201);
         // brass studs that hold the boards
         if (Math.floorMod(z, 8) == 0) {
            s.part(-44.5, 6.1, z - 3.4, -44.36, 6.32, z + 2.4, OLDBRASS);
         }
      }
      for (int side = -1; side <= 1; side += 2) {
         s.bone(side < 0 ? "endN" : "endS", "root", null);
         double z = side < 0 ? -37.45 : 59.45;
         for (int x = -42; x <= 42; x += 5) {
            if (Math.abs(x) > 14) {
               feather(s, x, 4 + 9 * hash(x, side, 65), z, 0, -side, x + 300 + side);
               s.part(x - 2, 6.1, z - .05, x + 1.6, 6.3, z + .05, OLDBRASS);
            }
         }
      }
      // steel edges and frost round the clear walls, and where a hand has wiped the first of them
      s.bone("clear", "root", null);
      for (int[] w : Floor11Aisles.WALLS) {
         s.part(w[0] - .5, w[3] - .02, w[2] - .56, w[1] + .5, w[3] + .16, w[2] + .56, IRON);
         s.part(w[0] - .5, 0, w[2] - .56, w[1] + .5, .1, w[2] + .56, IRON);
         for (int q = -1; q <= 1; q += 2) {
            double x = q < 0 ? w[0] - .42 : w[1] + .42;
            s.part(x - .1, 0, w[2] - .58, x + .1, w[3], w[2] + .58, IRON);
         }
         for (int i = 0; i < 6; i++) {
            double x = w[0] + (w[1] - w[0]) * hash(i, w[2], 66);
            s.shard(v(x, w[3], w[2] + .52), v(x + .2, w[3] - .5 - hash(i, w[2], 67), w[2] + .55), .16, FROST);
         }
      }
      double hz = 44.53;
      for (int i = 0; i < 26; i++) {
         // rime all round, in strokes, and the clear place in it
         double a = Math.PI * 2 * i * .382, r = .5 + .045 * i + .1 * hash(i, 1, 68), w = .5 + .3 * hash(i, 2, 68), c = Math.cos(a), q = Math.sin(a);
         s.bar(v(1 + c * r + q * w * .4, 1.7 + q * r - c * w * .4, hz), v(1 + c * r - q * w * .4, 1.7 + q * r + c * w * .4, hz), v(c, q, 0), .09 + .07 * hash(i, 3, 68), .012, i % 2 == 0 ? FROST : RIME);
      }
      for (int f = 0; f < 5; f++) {
         double a = Math.PI * (.25 + f * .125);
         s.bar(v(1 + Math.cos(a) * .12, 1.62 + Math.sin(a) * .12, hz), v(1 + Math.cos(a) * .34, 1.62 + Math.sin(a) * (f == 0 ? .26 : .36), hz), v(-Math.sin(a), Math.cos(a), 0), .06, .015, DEEPICE);
      }
      // the arch's ice: a steel sill and frost along its top
      s.bone("arch", "root", null);
      for (int i = 0; i < 26; i++) {
         double x = -12.4 + i;
         s.shard(v(x, 7.8, -38), v(x + .3, 8.5 + hash(i, 2, 69) * .7, -38 + hash(i, 3, 69) * .4), .3, i % 3 == 0 ? ICE : FROST);
      }
      s.part(-12.5, 0, -37.44, -2.6, .12, -37.36, OLDBRASS);
      s.part(2.6, 0, -37.44, 12.5, .12, -37.36, OLDBRASS);
      // the leaf of the cork door: as thick as a bed, lead on its face, hung with its seal
      s.bone("door", "root", null);
      s.part(-5.1, .1, 61.6, -3.9, 6.9, 68.4, CORK);
      s.part(-3.92, .2, 61.7, -3.78, 6.8, 68.3, LEAD);
      s.part(-5.24, .2, 61.7, -5.08, 6.8, 68.3, LEAD);
      for (double y : new double[] {.9, 3.4, 5.9}) {
         s.part(-3.8, y, 61.6, -3.68, y + .34, 68.4, IRON);
         s.limb(v(-4.5, y - .1, 61.5), v(-4.5, y + .5, 61.5), .5, OLDBRASS);
         for (int i = 0; i < 6; i++) {
            s.disc(v(-3.64, y + .17, 62.2 + i * 1.12), v(1, 0, 0), .1, .08, 3, OLDBRASS);
         }
      }
      s.ring(v(-3.4, 3.6, 66.4), v(1, 0, 0), .8, .12, .14, 14, BRASS, 0);
      for (int i = 0; i < 6; i++) {
         double a = Math.PI * i / 3;
         s.limb(v(-3.4, 3.6, 66.4), v(-3.4, 3.6 + Math.sin(a) * .8, 66.4 + Math.cos(a) * .8), .08, BRASS);
      }
      s.limb(v(-3.8, 3.6, 66.4), v(-3.25, 3.6, 66.4), .26, OLDBRASS);
      s.limb(v(-4.5, .15, 68.5), v(-4.5, 6.8, 68.5), .3, Sculpt.LEATHER);
      s.limb(v(-4.5, 6.95, 61.7), v(-4.5, 6.95, 68.4), .3, Sculpt.LEATHER);
   }

   private static void pipes(SculptProps s) {
      // coils as thick as a leg, back and forth, between the aisles and the walk
      double[][] parts = {{-34, -22}, {-18, -4}, {-4, 11}, {15, 30}, {30, 45}, {45, 59}};
      for (int p = 0; p < parts.length; p++) {
         s.bone("coil" + p, "root", null);
         s.blocksAt(0, 0, 0, 0);
         double z0 = parts[p][0] + .5, z1 = parts[p][1] - .1;
         for (int i = 0; i < 12; i++) {
            double y = .55 + i * 1.32;
            s.limb(v(44.75, y, z0), v(44.75, y, z1), .4, i % 4 == 1 ? LEAD : VERDI);
            double e = i % 2 == 0 ? z1 : z0;
            s.limb(v(44.75, y, e), v(44.75, Math.min(y + 1.32, 15.6), e), .44, VERDI);
            s.disc(v(44.75, y, i % 2 == 0 ? z0 + 1 : z1 - 1), v(0, 0, 1), .32, .16, 5, OLDBRASS);
            if (hash(p, i, 71) < .5) {
               double z = z0 + 1 + (z1 - z0 - 2) * hash(p, i, 72);
               feather(s, 44.5, y + .1, z, -1, 0, p * 20 + i);
               feather(s, 44.5, y - .1, z + 1.3, -1, 0, p * 20 + i + 7);
            }
         }
         for (double z : new double[] {z0 + 3, z1 - 3}) {
            s.part(44.95, 0, z - .12, 45.2, 15.8, z + .12, IRON);
         }
      }
      s.bone("walk", "root", null);
      for (int z = -34; z <= 74; z += 9) {
         shade(s, 47, 5.6, z, 7);
         s.part(48.3, 2.4, z - 3.5, 48.48, 2.6, z + 3.5, OLDBRASS);
      }
      for (int i = 0; i < 9; i++) {
         s.limb(v(48.45, 0, 14 + i), v(48.45, 5, 14 + i), .1, IRON);
      }
      s.part(48.35, 2.4, 13.5, 48.55, 2.6, 22.5, OLDBRASS);
   }

   private static void crate(SculptProps s, double x, double z, double turn, double size) {
      s.blocksAt(x, 0, z, turn);
      s.box(-size, .1, -size, size, size * 1.8, size, WOOD);
      for (int q = -1; q <= 1; q += 2) {
         for (double y : new double[] {.16, size * 1.8 - .16}) {
            s.box(-size - .06, y - .14, q * size - .06, size + .06, y + .14, q * size + .06, Sculpt.OAK);
            s.box(q * size - .06, y - .14, -size - .06, q * size + .06, y + .14, size + .06, Sculpt.OAK);
         }
         s.bar(v(-size * .7, .4, size + .02), v(size * .7, size * 1.45, size + .02), v(q, 1, 0), .14, .04, CHALK);
         s.bar(v(size * .7, .4, size + .03), v(-size * .7, size * 1.45, size + .03), v(q, 1, 0), .14, .04, CHALK);
      }
      s.box(-size - .04, .1, -.1, size + .04, size * 1.84, .1, IRON);
      s.blocksAt(0, 0, 0, 0);
   }

   private static void stool(SculptProps s, double x, double z) {
      s.disc(v(x, .74, z), v(0, 1, 0), .34, .12, 5, WOOD);
      for (int i = 0; i < 3; i++) {
         double a = Math.PI * 2 * i / 3 + .4;
         s.limb(v(x + Math.cos(a) * .2, .7, z + Math.sin(a) * .2), v(x + Math.cos(a) * .36, 0, z + Math.sin(a) * .36), .08, Sculpt.OAK);
      }
      // a scraper leaned beside it, and what it took off
      s.limb(v(x + .8, 0, z), v(x + 1.1, 1.7, z + .3), .07, WOOD);
      s.bar(v(x + .77, 0, z - .03), v(x + .84, .34, z + .05), v(0, 0, 1), .5, .04, STEEL);
      s.shard(v(x + .5, 0, z - .5), v(x + .9, .3, z - .6), .4, RIME);
      s.shard(v(x + .9, 0, z - .3), v(x + 1.2, .2, z - .7), .34, FROST);
   }

   private static void coilOfRope(SculptProps s, double x, double y, double z) {
      for (int i = 0; i < 3; i++) {
         s.ring(v(x, y + .08 + i * .13, z), v(0, 1, 0), .42 - i * .03, .13, .13, 9, CORK, 0);
      }
   }

   private static void cart(SculptProps s, double x, double z, double turn) {
      s.blocksAt(x, 0, z, turn);
      s.box(-1.1, .55, -1.8, 1.1, .75, 1.8, WOOD);
      s.box(-1.2, .45, -1.9, -1.02, .8, 1.9, IRON);
      s.box(1.02, .45, -1.9, 1.2, .8, 1.9, IRON);
      for (int q = -1; q <= 1; q += 2) {
         for (int e = -1; e <= 1; e += 2) {
            s.disc(v(q * .95, .26, e * 1.3), v(1, 0, 0), .26, .16, 5, STEEL);
            s.limb(v(q * .95, .3, e * 1.3), v(q * .95, .6, e * 1.3), .1, IRON);
         }
         s.limb(v(q * .9, .7, 1.8), v(q * .9, 1.9, 2.3), .09, BRASS);
         // straps that hang loose
         s.bar(v(q * 1.2, .74, -.6), v(q * 1.34, .08, -.5), v(0, 0, 1), .22, .04, Sculpt.LEATHER);
      }
      s.limb(v(-.9, 1.9, 2.3), v(.9, 1.9, 2.3), .1, BRASS);
      s.blocksAt(0, 0, 0, 0);
   }

   private static void landing(SculptProps s) {
      s.bone("landing", "root", null);
      crate(s, -12.6, 64.6, 8, .8);
      crate(s, -13.6, 66.6, -12, .7);
      crate(s, -12.5, 76.5, 4, .85);
      crate(s, -11.6, 78.6, 20, .6);
      crate(s, 13.6, 76.6, -6, .85);
      crate(s, 14.5, 78.5, 10, .6);
      crate(s, 13.5, 73.5, 14, .75);
      cart(s, -9, 64.5, 4);
      cart(s, 7.5, 77, 94);
      coilOfRope(s, 10.5, 0, 74.8);
      coilOfRope(s, -10, 0, 74);
      // the red runner, rolled and labelled: it goes back up in the evening
      s.limb(v(-15.3, .55, 71), v(-15.3, .55, 78), 1, Sculpt.RED);
      s.disc(v(-15.3, .55, 70.98), v(0, 0, 1), .56, .06, 6, Sculpt.RED);
      s.disc(v(-15.3, .55, 70.93), v(0, 0, 1), .3, .06, 5, Sculpt.ROYAL);
      for (double z : new double[] {72.4, 76.6}) {
         s.ring(v(-15.3, .55, z), v(0, 0, 1), .62, .06, .1, 8, CORK, 0);
      }
      s.part(-14.9, .9, 72.3, -14.5, 1.3, 72.36, GLOVE);
      // the theatre's hoist
      s.part(7.6, .02, 62.6, 12.4, .16, 67.4, WOOD);
      s.part(7.5, 0, 62.5, 12.5, .1, 67.5, IRON);
      s.part(8.4, .16, 63.2, 9.4, .24, 64.2, SOOT);
      s.part(9.5, .16, 63.2, 10.5, .24, 64.2, GLOVE);
      for (int q = -1; q <= 1; q += 2) {
         for (int e = -1; e <= 1; e += 2) {
            s.part(10 + q * 2.4 - .14, 0, 65 + e * 2.4 - .14, 10 + q * 2.4 + .14, 9, 65 + e * 2.4 + .14, WOOD);
            s.bar(v(10 + q * 2.4, 7.6, 65 + e * 2.4), v(10 + q * 1.2, 8.9, 65 + e * 2.4), v(0, 0, 1), .16, .16, WOOD);
         }
         s.part(7.6, 8.5, 65 + q * 2.4 - .16, 12.4, 8.9, 65 + q * 2.4 + .16, WOOD);
      }
      // a folded screen of the floor above
      for (int i = 0; i < 4; i++) {
         s.part(10.8 + i * .16, .2, 64.2, 10.88 + i * .16, 2.7, 66.2, Sculpt.APRON);
         s.part(10.78 + i * .16, .16, 64.1 + (i & 1) * 2.1, 10.9 + i * .16, 2.8, 64.2 + (i & 1) * 2.1, BRASS);
      }
      s.bone("ropes", "root", v(10, 9, 65));
      for (int q = -1; q <= 1; q += 2) {
         for (int e = -1; e <= 1; e += 2) {
            s.limb(v(10 + q * 1.9, .2, 65 + e * 1.9), v(10 + q * .3, 9.4, 65 + e * .3), .1, CORK);
         }
      }
      s.disc(v(10, 8.6, 65), v(1, 0, 0), .55, .2, 7, OLDBRASS);
      s.disc(v(10, 8.6, 65), v(1, 0, 0), .2, .4, 5, IRON);
      s.bone("landing", "", null);
      for (int[] p : new int[][] {{0, 77}, {-9, 70}, {5, 64}}) {
         shade(s, p[0], 6.6, p[1], 9);
      }
      // order slips on a spike board by the door
      s.part(4.7, 1.6, 61.54, 7, 3.2, 61.66, WOOD);
      for (int i = 0; i < 8; i++) {
         s.part(4.9 + (i % 4) * .52, 2.5 - (i / 4) * .7, 61.64, 5.25 + (i % 4) * .52, 3 - (i / 4) * .7 - hash(i, 1, 73) * .1, 61.7 + i % 2 * .02, GLOVE);
      }
   }

   private static void office(SculptProps s) {
      s.bone("office", "root", null);
      s.blocksAt(0, 0, 0, 0);
      // the seating plan: twelve arcs of brass pegs on a dark board. One peg is missing, front row, in the middle
      s.part(-44.5, .9, 65.3, -44.3, 6.1, 74.7, SOOT);
      s.part(-44.52, .7, 65.1, -44.2, .95, 74.9, OLDBRASS);
      s.part(-44.52, 6.05, 65.1, -44.2, 6.3, 74.9, OLDBRASS);
      s.part(-44.52, .7, 65.1, -44.2, 6.3, 65.35, OLDBRASS);
      s.part(-44.52, .7, 74.65, -44.2, 6.3, 74.9, OLDBRASS);
      for (int row = 0; row < 12; row++) {
         int n = 9 + row;
         double r = 1.15 + row * .27;
         for (int i = 0; i < n; i++) {
            double a = Math.PI * (i + .5) / n;
            if (row == 0 && i == 4) {
               s.part(-44.31, 1.28 + Math.sin(a) * r, 69.98 - Math.cos(a) * r, -44.29, 1.32 + Math.sin(a) * r, 70.02 - Math.cos(a) * r, GLOVE);
               continue;
            }
            double y = 1.3 + Math.sin(a) * r, z = 70 - Math.cos(a) * r;
            s.part(-44.32, y - .045, z - .045, -44.2, y + .045, z + .045, row % 4 == 0 ? Sculpt.GOLD : BRASS);
         }
      }
      s.limb(v(-44.27, 1.2, 68.6), v(-44.27, 1.2, 71.4), .05, CHALK);
      // desk, ledger, chair, lamp
      s.part(-35.4, .8, 68.6, -30.6, 1, 70.4, Sculpt.OAK);
      for (int q = -1; q <= 1; q += 2) {
         s.part(-33 + q * 2 - .4, 0, 68.7, -33 + q * 2 + .4, .8, 70.3, WOOD);
      }
      s.bar(v(-33.6, 1.08, 69.4), v(-32.9, 1.05, 69.5), v(0, 0, 1), 1, .1, GLOVE);
      s.bar(v(-32.9, 1.05, 69.5), v(-32.2, 1.08, 69.6), v(0, 0, 1), 1, .1, GLOVE);
      s.limb(v(-31.2, 1, 69), v(-31.2, 1.6, 69), .07, BRASS);
      s.disc(v(-31.2, 1.66, 69), v(0, 1, 0), .3, .12, 6, ENAMEL);
      s.disc(v(-31.2, 1.6, 69), v(0, 1, 0), .16, .1, 4, WHITELAMP);
      stool(s, -33, 71.6);
      // the glove rack: a wall of pairs, one hook empty
      s.part(-43.6, .1, 76.6, -38.4, 2.4, 76.9, WOOD);
      for (int i = 0; i < 14; i++) {
         double x = -43.1 + (i % 7) * .72, y = 2.1 - (i / 7) * 1;
         s.limb(v(x, y, 76.6), v(x, y + .06, 76.4), .05, BRASS);
         if (i != 9) {
            s.bar(v(x - .1, y, 76.44), v(x - .14, y - .62, 76.42), v(1, 0, 0), .2, .08, i % 3 == 0 ? SOOT : GLOVE);
            s.bar(v(x + .1, y, 76.4), v(x + .16, y - .6, 76.36), v(1, 0, 0), .2, .08, i % 3 == 0 ? SOOT : GLOVE);
         }
      }
      // coats that nobody called for
      s.limb(v(-28, 3.4, 78.3), v(-21, 3.4, 78.3), .08, BRASS);
      for (int i = 0; i < 9; i++) {
         double x = -27.6 + i * .76, low = 1 + .8 * hash(i, 2, 74);
         s.bar(v(x, 3.3, 78.2), v(x + .05, low, 78.15), v(.5, 0, 1), .75, .26, i % 4 == 0 ? Floor11Figures.WINE : i % 4 == 1 ? Floor11Figures.NIGHT : i % 4 == 2 ? SOOT : Floor11Figures.MOSS);
         s.bar(v(x - .1, 3.2, 78.05), v(x - .1, 2.1, 77.98), v(.5, 0, 1), .22, .2, i % 2 == 0 ? Floor11Figures.DOVE : SOOT);
      }
      shade(s, -33, 5.4, 70, 7);
      shade(s, -25, 5.4, 70, 7);
   }

   private static void thawing(SculptProps s) {
      s.bone("thaw", "root", null);
      s.blocksAt(0, 0, 0, 0);
      // the drain: one round hole, and a long way down
      s.ring(v(32, .06, 70), v(0, 1, 0), 1.5, .3, .16, 16, OLDBRASS, 0);
      s.disc(v(32, .03, 70), v(0, 1, 0), 1.4, .04, 8, SOOT);
      for (int i = -2; i <= 2; i++) {
         s.limb(v(32 + i * .5, .09, 70 - Math.sqrt(2.1 - i * i * .25)), v(32 + i * .5, .09, 70 + Math.sqrt(2.1 - i * i * .25)), .09, IRON);
      }
      // stove, its pipe, a kettle
      s.part(36, .3, 63, 39, 2.6, 64.5, IRON);
      s.part(35.8, 2.55, 62.8, 39.2, 2.8, 64.7, OLDBRASS);
      for (int i = 0; i < 4; i++) {
         s.limb(v(36.2 + (i % 2) * 2.6, 0, 63.2 + (i / 2) * 1.1), v(36.2 + (i % 2) * 2.6, .4, 63.2 + (i / 2) * 1.1), .2, IRON);
      }
      s.part(36.7, .8, 64.46, 38.3, 1.9, 64.58, OLDBRASS);
      for (int i = 0; i < 5; i++) {
         s.part(36.85 + i * .29, .95, 64.55, 37 + i * .29, 1.75, 64.62, Sculpt.AMBER);
      }
      s.limb(v(37.5, 2.7, 63.6), v(37.5, 9, 63.6), .5, IRON);
      s.disc(v(38.5, 3.1, 63.8), v(0, 1, 0), .32, .5, 6, OLDBRASS);
      s.limb(v(38.8, 3.1, 63.8), v(39.2, 3.35, 63.9), .1, BRASS);
      // the bench, a mug, its spill frozen in the air
      s.part(22.6, .7, 63.6, 27.4, .9, 66.4, WOOD);
      for (int q = -1; q <= 1; q += 2) {
         s.part(25 + q * 2.1 - .1, 0, 63.8, 25 + q * 2.1 + .1, .7, 66.2, Sculpt.OAK);
      }
      s.disc(v(27, 1.3, 65.4), v(1, .4, 0), .16, .34, 5, ENAMEL);
      s.shard(v(27.2, 1.34, 65.4), v(27.75, .75, 65.5), .16, Floor11Figures.WINE);
      s.shard(v(27.5, 1, 65.44), v(27.8, .4, 65.3), .1, Floor11Figures.WINE);
      s.shard(v(27.4, 1.1, 65.4), v(27.7, .9, 65.9), .09, Floor11Figures.WINE);
      coilOfRope(s, 24, .9, 64.6);
      // hot pipes round the walls, and lamps with brass behind them
      for (double y : new double[] {.5, 1.1}) {
         s.limb(v(20.6, y, 78.2), v(43.4, y, 78.2), .28, Sculpt.BRASS);
         s.limb(v(43.9, y, 73), v(43.9, y, 78.2), .28, Sculpt.BRASS);
      }
      for (int x = 23; x <= 42; x += 6) {
         s.disc(v(x, .8, 78.2), v(1, 0, 0), .34, .2, 5, OLDBRASS);
         s.disc(v(x, 4, 78.4), v(0, 0, 1), .55, .1, 7, BRASS);
         s.disc(v(x, 3.8, 78.05), v(0, 1, 0), .16, .3, 5, OLDBRASS);
         s.limb(v(x, 3.95, 78.05), v(x, 4.35, 78.05), .16, Sculpt.CANDLE);
      }
      // a rack of wet gloves over the channel
      s.limb(v(29, 2.6, 74), v(35, 2.6, 74), .07, BRASS);
      for (int i = 0; i < 8; i++) {
         s.bar(v(29.5 + i * .7, 2.6, 74), v(29.55 + i * .7, 1.9 - .1 * hash(i, 1, 75), 74.02), v(1, 0, 0), .26, .1, GLOVE);
      }
   }

   private static void crossing(SculptProps s) {
      s.bone("saw", "root", null);
      s.blocksAt(0, 0, 0, 0);
      // the bench on rollers, the frame, the blade half way down
      s.part(28.6, .7, 9.6, 35.4, .96, 12.4, WOOD);
      for (int i = 0; i < 8; i++) {
         s.limb(v(29 + i * .86, .98, 9.8), v(29 + i * .86, .98, 12.2), .16, STEEL);
         if (i % 3 == 0) {
            s.part(29 + i * .86 - .12, 0, 9.8, 29 + i * .86 + .12, .7, 12.2, IRON);
         }
      }
      for (int q = -1; q <= 1; q += 2) {
         s.part(32 + q * 3.1 - .14, .9, 10.86, 32 + q * 3.1 + .14, 4.1, 11.14, IRON);
         s.limb(v(32 + q * 3.5, 2.5, 11), v(32 + q * 3.5, 3.5, 11), .16, WOOD);
      }
      s.part(28.8, 4, 10.84, 35.2, 4.24, 11.16, OLDBRASS);
      s.part(28.6, 2.55, 10.97, 35.4, 3.05, 11.03, STEEL);
      for (int i = 0; i < 32; i++) {
         s.bar(v(28.8 + i * .2, 2.58, 11), v(28.9 + i * .2, 2.42, 11), v(0, 0, 1), .05, .1, STEEL);
      }
      // the dust of it
      for (int i = 0; i < 10; i++) {
         double x = 30 + 4 * hash(i, 1, 76), z = 13 + hash(i, 2, 76);
         s.shard(v(x, 0, z), v(x + .5, .24, z + .2), .5 * hash(i, 3, 76) + .2, i % 2 == 0 ? RIME : FROST);
      }
      // stools in the dead ends, and by the saw
      s.bone("stools", "root", null);
      stool(s, -20, 47.4);
      stool(s, 20, 47.4);
      stool(s, 36.8, 13.6);
      // brass numbers let into the floor where the aisles begin
      for (int i = 1; i <= 4; i++) {
         for (int q = -1; q <= 1; q += 2) {
            double x = q * (i < 4 ? i * 10 : 41);
            for (double z : new double[] {24.5, 1}) {
               s.ring(v(x, .02, z), v(0, 1, 0), .8, .08, .03, 12, OLDBRASS, 0);
               for (int k = 0; k < i; k++) {
                  s.part(x - (i - 1) * .16 + k * .32 - .05, 0, z - .35, x - (i - 1) * .16 + k * .32 + .05, .03, z + .35, BRASS);
               }
            }
         }
      }
      // the rolling racks' rails, with their teeth
      s.bone("tracks", "root", null);
      for (int[] r : Floor11Aisles.ROLLING) {
         for (int z : new int[] {r[1] + 1, r[2] - 1}) {
            for (double o : new double[] {-.3, .3}) {
               s.part(r[0] - 5.5, 0, z + o - .05, r[0] + 5.5, .035, z + o + .05, BRASS);
            }
            for (int i = 0; i < 28; i++) {
               s.part(r[0] - 5.4 + i * .4, 0, z - .12, r[0] - 5.24 + i * .4, .03, z + .12, OLDBRASS);
            }
         }
      }
      // warm grates: a brass lip, no frost
      s.bone("grates", "root", null);
      for (int[] g : Floor11Aisles.GRATES) {
         for (int q = -1; q <= 1; q += 2) {
            s.part(g[0] - 2.6, 0, g[1] + q * 2.5 - .08, g[0] + 2.6, .05, g[1] + q * 2.5 + .08, BRASS);
            s.part(g[0] + q * 2.5 - .08, 0, g[1] - 2.6, g[0] + q * 2.5 + .08, .05, g[1] + 2.6, BRASS);
         }
      }
      s.bone("stock", "root", null);
      for (double[] p : new double[][] {{-39, 8, 3}, {39, 18, 3}, {-39, 17, 2}}) {
         for (int q = -1; q <= 1; q += 2) {
            s.part(p[0] - 1.56, p[2] * .5 - .1, p[1] + q * 1.52 - .03, p[0] + 1.56, p[2] * .5 + .1, p[1] + q * 1.52 + .03, Sculpt.LEATHER);
            s.part(p[0] + q * 1.52 - .03, 0, p[1] - .1, p[0] + q * 1.52 + .03, p[2], p[1] + .1, Sculpt.LEATHER);
         }
         s.part(p[0] - .1, p[2] - .01, p[1] - 1.54, p[0] + .1, p[2] + .04, p[1] + 1.54, Sculpt.LEATHER);
      }
   }

   private static void house(SculptProps s) {
      // the strips under the rows' edges
      for (int row = 0; row < 12; row++) {
         s.bone("rl" + row, "root", null);
         s.blocksAt(0, 0, 0, 0);
         double r = 19.86 + row, y = Floor11Aisles.ROW[row] - .1;
         for (int i = 0; i < 24; i++) {
            double a = Math.PI * i / 24, b = Math.PI * (i + 1) / 24, m = Math.toDegrees((a + b) / 2);
            if (Math.min(Math.abs(m - 45), Math.min(Math.abs(m - 90), Math.abs(m - 135))) < 4) {
               continue;
            }
            double[] p = v(Math.cos(a) * r, y, -46 - Math.sin(a) * r), q = v(Math.cos(b) * r, y, -46 - Math.sin(b) * r);
            s.limb(p, q, .13, MILK);
            s.limb(v(p[0], y + .12, p[2]), v(q[0], y + .12, q[2]), .2, OLDBRASS);
         }
      }
      s.bone("rowfrost", "root", null);
      for (int i = 0; i < 56; i++) {
         int row = i % 12;
         double a = Math.PI * hash(i, 1, 81), r = 19.8 + row, x = Math.cos(a) * r, z = -46 - Math.sin(a) * r, y = Floor11Aisles.ROW[row];
         s.shard(v(x, y - .1, z), v(x * .985, y - .7 - .6 * hash(i, 2, 81), z), .2, FROST);
      }
      // brass posts on the stairs
      s.bone("stairs", "root", null);
      for (int k = 1; k < 4; k++) {
         double a = Math.PI * k / 4, c = Math.cos(a), q = Math.sin(a);
         for (int e = -1; e <= 1; e += 2) {
            double[] last = null;
            for (int row = 0; row < 12; row += 1) {
               double r = 20.4 + row, x = c * r - q * e * 1.3, z = -46 - q * r - c * e * 1.3, y = Floor11Aisles.ROW[row];
               double[] top = v(x, y + 1.1, z);
               s.limb(v(x, y, z), top, .09, OLDBRASS);
               if (last != null) {
                  s.limb(last, top, .08, BRASS);
               }
               last = top;
            }
         }
         // shut with a cord
         s.tube(v(c * 19.7 - q * 1.3, 1.1, -46 - q * 19.7 - c * 1.3), v(c * 19.7 + q * 1.3, 1.1, -46 - q * 19.7 + c * 1.3), .25, .12, Sculpt.RED);
         for (int e = -1; e <= 1; e += 2) {
            s.limb(v(c * 19.7 - q * e * 1.3, 0, -46 - q * 19.7 - c * e * 1.3), v(c * 19.7 - q * e * 1.3, 1.25, -46 - q * 19.7 - c * e * 1.3), .14, BRASS);
         }
      }
      // chalk: the ring, the table, four bridges, and the steps with their numbers
      s.bone("chalk", "root", null);
      s.ring(v(0, .012, -51), v(0, 1, 0), 11, .16, .02, 60, CHALK, .06);
      s.ring(v(0, .012, -51), v(0, 1, 0), 10.6, .05, .02, 60, CHALK, .2);
      for (int i = 0; i < 4; i++) {
         double a = Math.PI * i / 2, c = Math.cos(a), q = Math.sin(a);
         s.bar(v(c * 9.6, .014, -51 + q * 9.6), v(c * 12.6, .014, -51 + q * 12.6), v(-q, 0, c), .18, .02, CHALK);
      }
      for (int q = -1; q <= 1; q += 2) {
         for (int d = 0; d < 6; d++) {
            s.part(-3 + d * 1.04, 0, -55 + q * 1.5 - .06, -2.3 + d * 1.04, .022, -55 + q * 1.5 + .06, CHALK);
         }
         for (int d = 0; d < 3; d++) {
            s.part(q * 3 - .06, 0, -56.4 + d * 1.04, q * 3 + .06, .022, -55.7 + d * 1.04, CHALK);
         }
      }
      double[] last = null;
      for (int i = 0; i < MARKS.length; i++) {
         double x = MARKS[i][0], z = MARKS[i][1], a = i + 1 < MARKS.length ? Math.atan2(MARKS[i + 1][0] - x, MARKS[i + 1][1] - z) : 0, c = Math.cos(a), q = Math.sin(a);
         for (int e = -1; e <= 1; e += 2) {
            double fx = x + c * e * .24, fz = z - q * e * .24 + e * .12;
            s.bar(v(fx - q * .3, .013, fz - c * .3), v(fx + q * .3, .013, fz + c * .3), v(c, 0, -q), .24, .02, CHALK);
            s.bar(v(fx - q * .52, .013, fz - c * .52), v(fx - q * .36, .013, fz - c * .36), v(c, 0, -q), .18, .02, CHALK);
         }
         // its number, in strokes
         for (int k = 0; k <= i % 5; k++) {
            s.part(x + .8 + k * .16, 0, z - .2, x + .86 + k * .16, .022, z + .2, CHALK);
         }
         if (i > 4) {
            s.part(x + .72, 0, z - .3, x + 1.7, .022, z - .25, CHALK);
         }
         if (last != null) {
            for (int k = 1; k < 5; k++) {
               double[] p = mix(last, v(x, .013, z), k / 5.0);
               s.part(p[0] - .06, 0, p[2] - .06, p[0] + .06, .02, p[2] + .06, CHALK);
            }
         }
         last = v(x, .013, z);
      }
      // a stub of it, and a cloth
      s.limb(v(3.6, .06, -53), v(3.9, .06, -52.8), .1, CHALK);
      s.bar(v(4.2, .08, -53.4), v(5, .05, -53.1), v(0, 0, 1), .6, .12, GLOVE);
      s.bone("feet", "root", null);
      for (int i = 0; i < 9; i++) {
         double x = -16 + i * 4;
         s.disc(v(x, .16, -40.3), v(0, 1, 0), .3, .3, 6, OLDBRASS);
         s.bar(v(x - .42, .02, -39.92), v(x - .42, .62, -39.96), v(0, 0, 1), .1, .8, OLDBRASS);
         s.bar(v(x, .05, -39.9), v(x, .7, -40.02), v(1, 0, 0), .84, .07, ENAMEL);
         s.disc(v(x, .36, -40.3), v(0, 1, 0), .17, .16, 5, WHITELAMP);
      }
      // the work lamp over the boards
      s.bone("worklamp", "root", v(0, 36, -48));
      s.limb(v(0, 14.6, -48), v(0, 37.6, -48), .1, IRON);
      s.disc(v(0, 14.7, -48), v(0, 1, 0), .4, .5, 6, OLDBRASS);
      s.disc(v(0, 14.3, -48), v(0, 1, 0), 1.1, .3, 9, ENAMEL);
      s.disc(v(0, 14.05, -48), v(0, 1, 0), 1.7, .2, 10, ENAMEL);
      s.ring(v(0, 13.95, -48), v(0, 1, 0), 1.7, .1, .16, 16, OLDBRASS, 0);
      s.bone("workglow", "worklamp", v(0, 36, -48));
      s.disc(v(0, 13.95, -48), v(0, 1, 0), .8, .2, 7, WHITELAMP);
      // coils up the cheeks, west and east, to the height of the rows
      for (int q = -1; q <= 1; q += 2) {
         s.bone(q < 0 ? "coilsW" : "coilsE", "root", null);
         for (int i = 0; i < 20; i++) {
            double y = 1 + i * 1.5;
            s.limb(v(q * 34.2, y, -44.6), v(q * 34.2, y, -40.2), .42, i % 5 == 2 ? LEAD : VERDI);
            double z = i % 2 == 0 ? -44.4 : -40.4;
            s.limb(v(q * 34.2, y, z), v(q * 34.2, y + 1.5, z), .44, VERDI);
            if (i % 3 == 0) {
               feather(s, q * 34, y, -42.6 + hash(i, q, 82), -q, 0, i * 3 + q);
            }
         }
         // the cheek's face: a brass edge that climbs with the rows, frost in its joints
         for (int j = 0; j < 12; j++) {
            double x = q * (20 + j), y = Floor11Aisles.ROW[j + 1];
            s.part(x - .55, y - .02, -45.56, x + .55, y + .14, -44.42, OLDBRASS);
            s.part(x + q * .5 - .07, Floor11Aisles.ROW[j], -44.52, x + q * .5 + .07, y + .1, -44.4, OLDBRASS);
            if (j % 2 == 0) {
               feather(s, x, y - 2, -44.46, 0, 1, j * 5 + q + 40);
            }
         }
      }
      // the violet main: the only thing here that has not frozen
      s.bone("main", "root", null);
      s.limb(v(33, 0, -41), v(33, 34.5, -41), .9, OLDBRASS);
      for (int i = 0; i < 9; i++) {
         s.disc(v(33, .3 + i * 4, -41), v(0, 1, 0), .8, .3, 7, BRASS);
      }
      s.disc(v(33, 2.4, -41), v(0, 1, 0), .62, 1.5, 7, Sculpt.VIAL);
      for (int i = 0; i < 6; i++) {
         double a = Math.PI * i / 3;
         s.limb(v(33 + Math.cos(a) * .68, 1.6, -41 + Math.sin(a) * .68), v(33 + Math.cos(a) * .68, 3.2, -41 + Math.sin(a) * .68), .09, BRASS);
      }
   }

   /** The numbered marks on the boards, in the order they are walked. */
   public static final double[][] MARKS = {{0, -50}, {-5, -47}, {-8.5, -51.5}, {-5, -57}, {0, -60}, {5.5, -57}, {8.5, -51}, {5, -46}, {0, -44}};

   // ---------------------------------------------------------------- the trolley

   private static void trolley(SculptProps s) {
      root(s);
      s.box(-1.7, .62, -2, 1.7, .98, 2, WOOD);
      for (int q = -1; q <= 1; q += 2) {
         s.box(q * 1.7 - .1, .5, -2.1, q * 1.7 + .1, 1.08, 2.1, IRON);
         s.box(-1.8, .5, q * 2.05 - .1, 1.8, .9, q * 2.05 + .1, IRON);
         for (int e = -1; e <= 1; e += 2) {
            s.disc(v(q * 1.35, .3, e * 1.55), v(1, 0, 0), .3, .2, 6, STEEL);
            s.disc(v(q * 1.35, .3, e * 1.55), v(1, 0, 0), .12, .3, 4, OLDBRASS);
            s.bar(v(q * 1.35, .3, e * 1.55), v(q * 1.35, .66, e * 1.5), v(1, 0, 0), .34, .1, IRON);
         }
         // two straps over the block, buckled
         s.box(q * .95 - .08, .98, 1.5, q * .95 + .08, 4.03, 1.56, Sculpt.LEATHER);
         s.box(q * .95 - .08, .98, -1.56, q * .95 + .08, 4.03, -1.5, Sculpt.LEATHER);
         s.box(q * .95 - .08, 4, -1.56, q * .95 + .08, 4.06, 1.56, Sculpt.LEATHER);
         s.box(q * .95 - .2, 1.7, 1.52, q * .95 + .2, 2.05, 1.62, BRASS);
         s.limb(v(q * 1.3, .9, -2.1), v(q * 1.3, 2.1, -2.7), .1, BRASS);
      }
      s.limb(v(-1.3, 2.1, -2.7), v(1.3, 2.1, -2.7), .12, BRASS);
      for (int i = 0; i < 8; i++) {
         double a = Math.PI * 2 * i / 8;
         s.shard(v(Math.cos(a) * 1.5, 1, Math.sin(a) * 1.7), v(Math.cos(a) * 1.75, .5 - .3 * hash(i, 1, 83), Math.sin(a) * 2), .2, FROST);
      }
      // the order ticket
      s.bar(v(-.36, 1.02, 2.12), v(-.3, .56, 2.16), v(1, 0, 0), .5, .02, GLOVE);
      // the figure, on the deck
      Floor11Figures.waiting(s, 1.02);
      s.blocksAt(0, 0, 0, 0);
      s.bone("breath", "root", v(0, 2.62, .46));
      fogged(s, 0, 2.62, .46);
      s.bone("tag", "root", v(1.25, 3.7, 1.6));
      s.part(1.1, 3.02, 1.58, 1.4, 3.46, 1.62, BRASS);
      s.part(1.16, 3.44, 1.58, 1.34, 3.54, 1.62, BRASS);
      s.limb(v(1.25, 3.5, 1.6), v(1.25, 3.72, 1.58), .03, GLOVE);
      for (int i = 0; i < 3; i++) {
         double a = Math.PI * i / 3;
         s.bar(v(1.25 - Math.cos(a) * .08, 3.14 - Math.sin(a) * .08, 1.63), v(1.25 + Math.cos(a) * .08, 3.14 + Math.sin(a) * .08, 1.63), v(0, 0, 1), .02, .014, SOOT);
      }
      s.part(1.15, 3.28, 1.61, 1.35, 3.33, 1.63, SOOT);
      // the lamp over it
      s.bone("lamp", "root", v(0, 26, 0));
      s.limb(v(0, 6.4, 0), v(0, 26, 0), .08, IRON);
      s.disc(v(0, 6.4, 0), v(0, 1, 0), .24, .3, 5, OLDBRASS);
      s.disc(v(0, 6.2, 0), v(0, 1, 0), .7, .14, 8, ENAMEL);
      s.disc(v(0, 6.08, 0), v(0, 1, 0), 1.1, .12, 9, ENAMEL);
      s.bone("glow", "lamp", v(0, 26, 0));
      s.disc(v(0, 6, 0), v(0, 1, 0), .44, .18, 6, WHITELAMP);
   }

   /** Fog on the inner side of the ice before a mouth, facing south: many small soft spots. */
   private static void fogged(SculptProps s, double x, double y, double z) {
      for (int i = 0; i < 14; i++) {
         double a = i * 2.39996, r = .045 * Math.sqrt(i) * 1.5, k = .11 * (1 - i / 22.0);
         s.disc(v(x + Math.cos(a) * r, y + Math.sin(a) * r * .8, z + (i % 4) * .004), v(0, 0, 1), k, .012, 4, i % 3 == 0 ? FROST : AIR);
      }
   }

   private static void breath(SculptProps s) {
      root(s);
      s.bone("breath", "root", v(0, 1.72, 0));
      fogged(s, 0, 1.72, 0);
   }

   // ---------------------------------------------------------------- the rolling racks

   /** Its middle at the origin. The body is unseen blocks, so all of it is drawn; the wheel is at its south end in the short one, north in the long. */
   private static void rack(SculptProps s, int length) {
      root(s);
      double h = length / 2.0, w = length == 13 ? -h : h, out = Math.signum(w);
      s.bone("all", "root", v(0, 0, 0));
      for (int e = -1; e <= 1; e += 2) {
         // cheeks: two posts, cross-braces, a plate
         for (int q = -1; q <= 1; q += 2) {
            s.box(q * 1.36 - .14, .1, e * h - .16, q * 1.36 + .14, 8, e * h + .02 * e + .14, IRON);
            s.bar(v(-q * 1.3, .6, e * (h - .02)), v(q * 1.3, 3.2, e * (h - .02)), v(0, 0, 1), .1, .16, STEEL);
            s.bar(v(-q * 1.3, 4.3, e * (h - .02)), v(q * 1.3, 7.2, e * (h - .02)), v(0, 0, 1), .1, .16, STEEL);
            s.disc(v(q * .9, .22, e * (h - 1)), v(1, 0, 0), .24, .4, 6, BRASS);
         }
         s.box(-1.44, 3.3, e * h - .12, 1.44, 3.66, e * h + .12, OLDBRASS);
         s.box(-1.44, 7.5, e * h - .12, 1.44, 7.9, e * h + .12, OLDBRASS);
         s.box(-.5, 4.9, e * (h + .06) - .04, .5, 5.6, e * (h + .06) + .04, BRASS);
         s.box(-.34, 5.06, e * (h + .1) - .03, -.2, 5.44, e * (h + .1) + .03, SOOT);
         s.box(.04, 5.06, e * (h + .1) - .03, .34, 5.18, e * (h + .1) + .03, SOOT);
      }
      s.box(-1.4, .3, -h, 1.4, .46, h, OLDBRASS);
      for (double y : new double[] {3.42, 7.6}) {
         s.box(-1.52, y, -h + .05, 1.52, y + .2, h - .05, VERDI);
      }
      s.box(-1.15, .5, -h + .1, 1.15, 7.5, h - .1, RIME);
      int n = length / 3;
      double from = -n * 1.5;
      int panes = 0;
      for (int storey = 0; storey < 2; storey++) {
         double y0 = storey == 0 ? .5 : 3.7;
         for (int i = 0; i < n; i++) {
            double z0 = from + i * 3, zc = z0 + 1.5;
            for (int q = -1; q <= 1; q += 2) {
               double hh = hash(i + length, storey, q + 91);
               boolean pane = (i + storey * 2 + (q + 1) / 2 + length) % 4 < 2 && panes < 6;
               s.box(q * 1.36 - .07, y0, z0 - .07, q * 1.36 + .16 * q + .07, y0 + 3.2, z0 + .07, IRON);
               if (pane) {
                  panes++;
                  // rime all round, a wiped pane, and somebody dark in it
                  s.box(q * 1.16 - .2, y0 + .04, z0 + .1, q * 1.16 + .2, y0 + 2.9, zc - .55, CLOUD);
                  s.box(q * 1.17 - .2, y0 + .04, zc + .5, q * 1.17 + .2, y0 + 2.86, z0 + 2.9, RIME);
                  s.box(q * 1.15 - .2, y0 + 2.2, zc - .6, q * 1.15 + .2, y0 + 2.95, zc + .56, RIME);
                  s.box(q * 1.18 - .06, y0 + .04, zc - .58, q * 1.18 + .06, y0 + 2.24, zc + .54, PANE);
                  s.bar(v(q * 1.25, y0 + .05, zc), v(q * 1.25, y0 + 1.5, zc + .04), v(0, 0, 1), .52, .04, SHADOW);
                  s.bar(v(q * 1.26, y0 + 1.42, zc - .03), v(q * 1.26, y0 + 1.86, zc + .06), v(0, 0, 1), .26, .04, SHADOW);
                  s.bar(v(q * 1.265, y0 + 1.36, zc - .3), v(q * 1.265, y0 + 1.36, zc + .3), v(0, 1, 0), .18, .04, SHADOW);
                  s.bar(v(q * 1.27, y0 + 1.1, zc - .34), v(q * 1.27, y0 + 1.1, zc + .34), v(0, 1, 0), .12, .04, SHADOW);
               } else {
                  s.box(q * 1.14 - .2, y0 + .04, z0 + .09, q * 1.14 + .2 + q * hh * .1, y0 + 1.5 + hh * .6, z0 + 2.91, CLOUD);
                  s.box(q * 1.12 - .2, y0 + 1.4, z0 + .12, q * 1.12 + .22, y0 + 2.92, z0 + 2.88, RIME);
                  s.bar(v(q * 1.36, y0 + 2.4, z0 + .4 + hh), v(q * 1.38, y0 + .5, z0 + 1 + hh), v(0, 0, 1), .5, .12, RIME);
               }
               s.shard(v(q * 1.42, y0 + 2.96, z0 + .5 + hh), v(q * 1.48, y0 + 2.2 - hh * .4, z0 + .6 + hh), .16, FROST);
               tag(s, q * 1.44, y0 + 2.8, zc + 1.05, q, i * 3);
            }
         }
      }
      // a brass bar at its foot, that shines before it rolls
      for (int q = -1; q <= 1; q += 2) {
         s.box(q * 1.5 - .06, .1, -h + .2, q * 1.5 + .06, .3, h - .2, BRASS);
      }
      s.bone("warn", "all", v(0, 0, 0));
      for (int q = -1; q <= 1; q += 2) {
         s.box(q * 1.53 - .07, .08, -h + .15, q * 1.53 + .07, .33, h - .15, ORANGE);
      }
      s.bone("wheel", "all", v(0, 1.3, w + out * .42));
      double wz = w + out * .42;
      s.ring(v(0, 1.3, wz), v(0, 0, 1), .62, .1, .12, 14, BRASS, 0);
      for (int i = 0; i < 5; i++) {
         double a = Math.PI * 2 * i / 5;
         s.limb(v(0, 1.3, wz), v(Math.cos(a) * .62, 1.3 + Math.sin(a) * .62, wz), .08, OLDBRASS);
      }
      s.limb(v(0, 1.3, w), v(0, 1.3, wz + out * .1), .2, OLDBRASS);
      s.limb(v(.44, 1.74, wz), v(.44, 1.74, wz + out * .3), .1, WOOD);
      s.bone("all", "", null);
      s.disc(v(0, 1.3, w + out * .12), v(0, 0, 1), .36, .16, 7, IRON);
      s.bar(v(0, 1.2, w + out * .14), v(0, .3, w + out * .1), v(1, 0, 0), .3, .12, IRON);
   }

   /** What a hunter takes hold of: a floor plate with an arrow to each side. */
   private static void grip(SculptProps s) {
      root(s);
      s.box(-.62, 0, -.3, .62, .04, .3, OLDBRASS);
      for (int q = -1; q <= 1; q += 2) {
         s.bar(v(q * .12, .05, 0), v(q * .44, .05, 0), v(0, 0, 1), .07, .02, Sculpt.GOLD);
         s.bar(v(q * .34, .05, .13), v(q * .54, .05, 0), v(0, 0, 1), .07, .02, Sculpt.GOLD);
         s.bar(v(q * .34, .05, -.13), v(q * .54, .05, 0), v(0, 0, 1), .07, .02, Sculpt.GOLD);
      }
   }

   // ---------------------------------------------------------------- what comes and goes

   /** The front of a sleeper's block, three slabs that tip outwards. Its foot at the origin, facing south. */
   private static void slabs(SculptProps s) {
      root(s);
      for (int i = 0; i < 3; i++) {
         double y = i * .98;
         s.bone("s" + i, "root", v(0, i == 0 ? 0 : y, .4));
         for (int k = 0; k < 4; k++) {
            double x = -1.3 + k * .82, t = .1 * (hash(i, k, 93) - .5);
            s.bar(v(x, y + .03 + t, .1), v(x + t * 2, y + .97 + t, .12), v(1, t, 0), .8, .5 + t, k % 2 == 0 ? ICE : DEEPICE);
            s.shard(v(x + .3, y + .2, .3), v(x + .5, y + .9, .62), .22, ICE);
         }
      }
   }

   /** A warned lane: from its near end, southwards; one wide and one long, stretched by its art. */
   private static void strip(SculptProps s) {
      root(s);
      s.bone("left", "root", v(-.5, 0, 0));
      s.box(-.55, .02, 0, -.45, .07, 1, ORANGE);
      s.bone("right", "root", v(.5, 0, 0));
      s.box(.45, .02, 0, .55, .07, 1, ORANGE);
      s.bone("near", "root", v(0, 0, 0));
      s.box(-.5, .02, -.05, .5, .066, .05, ORANGE);
      s.bone("far", "root", v(0, 0, 1));
      s.box(-.5, .02, .95, .5, .066, 1.05, ORANGE);
      s.bone("line", "root", v(0, 0, 0));
      s.box(-.5, .025, -.06, .5, .085, .06, ORANGE);
      for (int i = 0; i < 6; i++) {
         s.bone("dash" + i, "root", v(0, 0, 0));
         s.bar(v(-.36, .03, -.16), v(0, .03, .16), v(0, 1, 0), .02, .1, DIMORANGE);
         s.bar(v(.36, .034, -.16), v(0, .034, .16), v(0, 1, 0), .02, .1, DIMORANGE);
      }
   }

   /** A warned wedge of 60 degrees, one long, from its point southwards. */
   private static void wedge(SculptProps s) {
      root(s);
      s.bone("edge", "root", v(0, 0, 0));
      for (int q = -1; q <= 1; q += 2) {
         s.bar(v(0, .01, 0), v(q * .5, .01, .866), v(0, 1, 0), .01, .02, ORANGE);
      }
      for (int i = 0; i < 6; i++) {
         double a = Math.toRadians(-30 + i * 10), b = Math.toRadians(-20 + i * 10);
         s.bar(v(Math.sin(a), .01, Math.cos(a)), v(Math.sin(b), .01, Math.cos(b)), v(0, 1, 0), .01, .02, ORANGE);
      }
      s.bone("sweep", "root", v(0, 0, 0));
      for (int i = 0; i < 6; i++) {
         double a = Math.toRadians(-30 + i * 10), b = Math.toRadians(-20 + i * 10);
         s.bar(v(Math.sin(a), .014, Math.cos(a)), v(Math.sin(b), .014, Math.cos(b)), v(0, 1, 0), .01, .015, DIMORANGE);
      }
   }

   /** Cold from a duct: 3 wide, 8 long, southwards, its middle at the origin; the open mouth over it. */
   private static void draught(SculptProps s) {
      root(s);
      s.bone("edge", "root", v(0, 0, 0));
      for (int q = -1; q <= 1; q += 2) {
         s.box(q * 1.5 - .05, .02, -4, q * 1.5 + .05, .08, 4, ORANGE);
         s.box(-1.5, .02, q * 4 - .05, 1.5, .076, q * 4 + .05, ORANGE);
      }
      for (int i = 0; i < 5; i++) {
         s.bar(v(-1.4, .03, -3.6 + i * 1.6), v(1.4, .03, -2.4 + i * 1.6), v(0, 1, 0), .02, .07, DIMORANGE);
      }
      // frost that gathers on the plates
      s.bone("rime", "root", v(0, 0, 0));
      for (int i = 0; i < 34; i++) {
         double x = -1.3 + 2.6 * hash(i, 1, 94), z = -3.7 + 7.4 * hash(i, 2, 94), a = Math.PI * hash(i, 3, 94), l = .2 + .4 * hash(i, 4, 94);
         s.bar(v(x - Math.cos(a) * l, .02 + (i % 5) * .004, z - Math.sin(a) * l), v(x + Math.cos(a) * l, .02 + (i % 5) * .004, z + Math.sin(a) * l), v(0, 1, 0), .02, .1, FROST);
      }
      s.bone("mouth", "root", v(0, 0, 0));
      for (int q = -1; q <= 1; q += 2) {
         s.box(q * 1.1 - .1, 0, -1.7, q * 1.1 + .1, .6, 1.7, OLDBRASS);
         s.box(-1.1, 0, q * 1.65 - .1, 1.1, .6, q * 1.65 + .1, OLDBRASS);
         s.bone(q < 0 ? "leafL" : "leafR", "mouth", v(q * 1, .05, 0));
         s.box(q * .5 - .48, .02, -1.55, q * .5 + .48, .09, 1.55, VERDI);
         s.box(q * .5 - .4, -.03, -.1, q * .5 + .4, .04, .1, BRASS);
         s.bone("mouth", "", null);
      }
      s.box(-1, .56, -1.6, 1, .66, 1.6, SOOT);
      for (int k = 0; k < 5; k++) {
         s.bone("air" + k, "root", v(0, 0, 0));
         for (int i = 0; i < 7; i++) {
            double x = -1.2 + 2.4 * hash(i, k, 95), z = -3.4 + 6.8 * hash(i, k, 96), y = 2 * hash(i, k, 97), l = .7 + 1.1 * hash(i, k, 98);
            s.bar(v(x, y, z), v(x + .05, y + l, z), v(1, 0, i % 2), .035, .035, AIR);
         }
      }
   }

   private static void flywheels(SculptProps s) {
      // against the recess's back wall, seen from the west; the origin at its foot
      root(s);
      s.box(-.5, 0, -4.2, .5, .5, 4.2, IRON);
      s.box(-.35, .5, -.7, .35, 3.6, .7, LEAD);
      s.disc(v(0, 3.7, 0), v(0, 0, 1), .6, 1.5, 7, OLDBRASS);
      s.limb(v(-.1, 4.2, 0), v(-.1, 5, 0), .5, VERDI);
      for (int q = -1; q <= 1; q += 2) {
         s.box(-.3, .5, q * 2.5 - .4, .3, 1.9, q * 2.5 + .4, LEAD);
         s.bone(q < 0 ? "wheel0" : "wheel1", "root", v(0, 2.3, q * 2.5));
         double[] c = v(-.05, 2.3, q * 2.5);
         s.ring(c, v(1, 0, 0), 1.65, .3, .3, 20, IRON, 0);
         s.ring(v(-.1, 2.3, q * 2.5), v(1, 0, 0), 1.45, .1, .3, 20, BRASS, 0);
         for (int i = 0; i < 6; i++) {
            double a = Math.PI * i / 3;
            s.limb(c, v(-.05, 2.3 + Math.sin(a) * 1.5, q * 2.5 + Math.cos(a) * 1.5), .16, OLDBRASS);
         }
         s.disc(c, v(1, 0, 0), .34, .5, 6, BRASS);
         s.disc(v(-.2, 2.3 + .7, q * 2.5), v(1, 0, 0), .14, .3, 4, STEEL);
         s.bone(q < 0 ? "rod0" : "rod1", "root", v(-.25, 3.7, 0));
         s.limb(v(-.25, 3.7, 0), v(-.25, 2.6, q * 2.4), .15, STEEL);
      }
      s.bone("root", "", null);
      s.disc(v(-.45, 1.6, 0), v(1, 0, 0), .4, .12, 7, BRASS);
      s.disc(v(-.52, 1.6, 0), v(1, 0, 0), .32, .06, 6, GLOVE);
   }

   /** What is left of one who stood: snow, with a pair of gloves on it. */
   private static void heap(SculptProps s) {
      root(s);
      s.bone("snow", "root", v(0, 0, 0));
      for (int i = 0; i < 16; i++) {
         double a = i * 2.39996, r = .11 * Math.sqrt(i) * 1.5;
         s.disc(v(Math.cos(a) * r, .05 + .1 * (1 - i / 16.0), Math.sin(a) * r), v(Math.cos(a) * .3, 1, Math.sin(a) * .3), .3 + .1 * hash(i, 1, 99), .22 - i * .008, 3, i % 3 == 0 ? FROST : RIME);
      }
      for (int q = -1; q <= 1; q += 2) {
         s.at(q * .16, .27, .06 * q, q * 24, 1);
         s.box(-1.5, 0, -2, 1.5, 1, 1.6, GLOVE);
         for (int f = 0; f < 4; f++) {
            s.bar(v(-1.1 + f * .74, .5, 1.4), v(-1.3 + f * .88, .2, 4.2), v(1, 0, 0), .66, .7, GLOVE);
         }
         s.bar(v(q * 1.3, .5, -.4), v(q * 2.6, .2, 1.4), v(1, 0, 0), .7, .7, GLOVE);
      }
      s.blocksAt(0, 0, 0, 0);
   }

   /** The needle that comes down in its ring. */
   private static void icicle(SculptProps s) {
      root(s);
      s.bone("fall", "root", v(0, 0, 0));
      s.shard(v(0, 5.4, 0), v(0, 0, 0), .5, ICE);
      s.shard(v(.1, 5.6, .1), v(.2, 2.6, .1), .4, DEEPICE);
      s.disc(v(0, 5.5, 0), v(0, 1, 0), .5, .24, 6, DEEPICE);
      s.limb(v(0, 5.5, 0), v(0, 6.6, 0), .3, ICE);
      s.disc(v(0, 6.6, 0), v(0, 1, 0), .42, .14, 6, ICE);
      s.bone("burst", "root", v(0, 0, 0));
      for (int i = 0; i < 9; i++) {
         double a = Math.PI * 2 * i / 9;
         s.shard(v(Math.cos(a) * .3, 0, Math.sin(a) * .3), v(Math.cos(a) * 1.5, .5 + .4 * hash(i, 1, 100), Math.sin(a) * 1.5), .26, i % 2 == 0 ? ICE : FROST);
      }
   }
}
