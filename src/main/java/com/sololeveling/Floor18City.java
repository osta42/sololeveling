package com.sololeveling;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;

/**
 * Where everything stands in the Sleeping City (docs/floors/18-sleeping-city.md): the streets as lines with a width, the
 * canal, the island's edge, and a house on every lot along them. Worked out once from numbers alone, so the blocks, the
 * carved fittings, the lit windows, the sleepers' moorings and the creatures' ways all agree.
 */
final class Floor18City {
   /** Which way a house looks: south, west, north, east. */
   static final int S = 0, W = 1, N = 2, E = 3;
   static final int[] DX = {0, -1, 0, 1}, DZ = {1, 0, -1, 0};
   /** The streets, as groups of windows: they light when the group that held the street is down. */
   static final int LONG = 0, COURT = 1, CROOKED = 2, LAMP = 3, SQUARE = 4, HANGING = 5;
   static final int SQUARE_X = 0, SQUARE_Z = -38, SQUARE_R = 27;
   private static final int R = 92;

   /** A street: its middle line, half its width, its group of windows. */
   record Street(double[][] line, double half, int group, boolean main) {
   }

   static final List<Street> STREETS = List.of(
      new Street(new double[][] {{0, 60}, {0, 48}, {-10, 38}, {-26, 29}, {-26, 11}, {-33, 4}}, 5.5, LONG, true),
      new Street(new double[][] {{-44, -14}, {-50, -30}, {-42, -42}, {-22, -42}}, 4.5, CROOKED, true),
      new Street(new double[][] {{2, 47}, {16, 40}, {34, 26}, {46, 16}}, 5.0, LONG, true),
      new Street(new double[][] {{46, 16}, {46, 2}, {48, -18}, {40, -32}, {22, -38}}, 5.0, LAMP, true),
      new Street(new double[][] {{-55, -8}, {-85, -8}}, 5.0, COURT, true),
      new Street(new double[][] {{48, -19}, {84, -22}}, 5.0, LAMP, true),
      new Street(new double[][] {{0, -60}, {0, -86}}, 6.4, SQUARE, true),
      // the narrow ones, to lose oneself in
      new Street(new double[][] {{-24, 9}, {-12, 5.5}, {20, 7.5}, {42, -2}}, 1.6, LONG, false),
      new Street(new double[][] {{5, 6}, {7, -2}, {1, -13}}, 1.9, SQUARE, false),
      new Street(new double[][] {{-22, 27}, {-9, 22.5}, {19, 24.5}, {41, 14}}, 1.6, LONG, false),
      new Street(new double[][] {{22, 34}, {15, 30}, {14, 24}}, 1.9, LONG, false),
      new Street(new double[][] {{62, -22}, {59, -42}, {42, -53}, {21, -53}}, 2.0, LAMP, false),
      new Street(new double[][] {{-66, -10}, {-68, -28}, {-60, -46}, {-38, -56}, {-18, -56}}, 2.0, CROOKED, false),
      new Street(new double[][] {{-40, 8}, {-52, 17}, {-70, 13}, {-72, -6}}, 1.8, COURT, false),
      new Street(new double[][] {{-22, 32}, {-34, 40}, {-26, 50}, {-6, 52}}, 1.8, LONG, false),
      new Street(new double[][] {{8, 48}, {28, 50}, {46, 38}, {44, 22}}, 1.8, LONG, false));
   static final double[][] CANAL = {{-96, 20}, {-40, 26}, {-26, 20}, {-10, 14}, {20, 16}, {46, 5}, {96, -7}};
   private static final double[][] EDGE = {{-9, -87}, {9, -87}, {18, -76}, {36, -71}, {51, -61}, {64, -46}, {76, -34}, {85, -28}, {85, -15}, {82, 8}, {76, 24}, {63, 42}, {50, 54}, {32, 61}, {15, 63}, {15, 87},
      {-15, 87}, {-15, 63}, {-34, 62}, {-50, 56}, {-63, 50}, {-74, 38}, {-79, 20}, {-81, 0}, {-86, -2}, {-86, -14}, {-79, -20}, {-73, -40}, {-62, -52}, {-52, -65}, {-35, -72}, {-18, -76}};
   /** The court: a wide open place. */
   static final int COURT_X0 = -59, COURT_X1 = -29, COURT_Z0 = -18, COURT_Z1 = 10;

   /** Where a Gable stands asleep, in the row with the others: middle of its plot. */
   static final double[][] PLOTS = {{-54.5, -34.5}, {53.5, -27.0}};

   /** One house: the left corner of its front as seen from the street, and how it is made. */
   static final class House {
      int id, x, z, face, wide, deep, storeys, wall, tile, kind, group;
      /** Kinds of roof: 0 eaves to the street, 1 gable to the street, 2 stepped gable, 3 mansard. */
      static final int EAVES = 0, GABLE = 1, STEPS = 2, MANSARD = 3;
      boolean near, timber, jetty, oriel, gate, ledges, shop;
      /** The top of its chimney. */
      double cx, cy, cz;

      int wx(double u, double v) {
         return (int)Math.floor(this.px(u, v) + 0.5);
      }

      int wz(double u, double v) {
         return (int)Math.floor(this.pz(u, v) + 0.5);
      }

      /** Along the front, to the right as one looks at it; and inwards. */
      double px(double u, double v) {
         return this.x + u * DX[(this.face + 3) % 4] - v * DX[this.face];
      }

      double pz(double u, double v) {
         return this.z + u * DZ[(this.face + 3) % 4] - v * DZ[this.face];
      }

      int high() {
         return this.storeys * 4;
      }

      double chance(int salt) {
         return Sculpt.hash(this.id, salt, 181);
      }

      /** The columns windows stand in. */
      int[] windows() {
         return this.wide == 5 ? new int[] {2} : this.wide == 7 ? new int[] {1, 5} : new int[] {1, 4, 7};
      }

      int door() {
         return this.gate ? -9 : this.wide == 5 ? (this.chance(3) < 0.5 ? 1 : 3) : this.wide == 7 ? (this.chance(3) < 0.5 ? 1 : 5) : this.chance(3) < 0.5 ? 1 : 7;
      }

      double top() {
         int h = this.high();
         return switch (this.kind) {
            case EAVES -> h + 3;
            case MANSARD -> h + 4.5;
            default -> h + (this.wide == 9 ? 6 : this.wide);
         };
      }
   }

   private static final int FREE = 0, STREET = 1, WATER = 2, OUT = 3, HOUSE = 4, COURTYARD = 5, KEPT = 6;
   final List<House> houses = new ArrayList<>();
   /** What each column is; from -R to R. */
   private final byte[] cell = new byte[(2 * R + 1) * (2 * R + 1)];
   private final short[] owner = new short[(2 * R + 1) * (2 * R + 1)];

   private static final class Holder {
      static final Floor18City CITY = new Floor18City();
   }

   static Floor18City get() {
      return Holder.CITY;
   }

   private static int at(int x, int z) {
      return (x + R) * (2 * R + 1) + z + R;
   }

   private int cell(int x, int z) {
      return Math.abs(x) > R || Math.abs(z) > R ? OUT : this.cell[at(x, z)];
   }

   // ---------------------------------------------------------------- lines

   static double toLine(double[][] line, double x, double z) {
      double best = 1e9;
      for (int i = 1; i < line.length; i++) {
         double ax = line[i - 1][0], az = line[i - 1][1], dx = line[i][0] - ax, dz = line[i][1] - az;
         double t = Math.clamp(((x - ax) * dx + (z - az) * dz) / (dx * dx + dz * dz), 0.0, 1.0);
         best = Math.min(best, Math.hypot(ax + dx * t - x, az + dz * t - z));
      }
      return best;
   }

   /** How far out of the streets a place lies, 0 or less in them. */
   static double paved(double x, double z) {
      double d = Math.hypot(x - SQUARE_X, z - SQUARE_Z) - SQUARE_R;
      d = Math.min(d, Math.max(Math.max(COURT_X0 - x, x - COURT_X1), Math.max(COURT_Z0 - z, z - COURT_Z1)) - 0.5);
      for (Street s : STREETS) {
         d = Math.min(d, (z < -60 && s.half == 6.4 ? Math.max(Math.abs(x) - s.half, -86.4 - z) : toLine(s.line, x, z) - s.half));
      }
      // the streets that end in stars are cut off clean
      return Math.max(d, Math.max(-85.4 - x, x - 84.4));
   }

   static double canal(double x, double z) {
      return toLine(CANAL, x, z) - 4.2;
   }

   /** Inside the island: how far from its edge, less than 0 outside. */
   static double inland(double x, double z) {
      boolean in = false;
      double best = 1e9;
      for (int i = 0, j = EDGE.length - 1; i < EDGE.length; j = i++) {
         double xi = EDGE[i][0], zi = EDGE[i][1], xj = EDGE[j][0], zj = EDGE[j][1];
         if (zi > z != zj > z && x < (xj - xi) * (z - zi) / (zj - zi) + xi) {
            in = !in;
         }
         best = Math.min(best, toLine(new double[][] {EDGE[i], EDGE[j]}, x, z));
      }
      return in ? best : -best;
   }

   boolean street(int x, int z) {
      int c = this.cell(x, z);
      return c == STREET || c == COURTYARD;
   }

   /** Paving laid between a street and the houses that stand back from it. */
   boolean court(int x, int z) {
      return this.cell(x, z) == COURTYARD;
   }

   boolean ground(int x, int z) {
      int c = this.cell(x, z);
      return c != OUT && c != WATER;
   }

   boolean water(int x, int z) {
      return this.cell(x, z) == WATER;
   }

   House house(int x, int z) {
      return Math.abs(x) > R || Math.abs(z) > R || this.owner[at(x, z)] == 0 ? null : this.houses.get(this.owner[at(x, z)] - 1);
   }

   /** The height of the ground: the steps to the window and Last Street rise. */
   static int level(int x, int z) {
      if (z >= 58 && Math.abs(x) <= 14) {
         return Math.min(6, z - 57);
      }
      return z <= -66 && Math.abs(x) <= 6 ? Math.min(8, -65 - z) : 0;
   }

   // ---------------------------------------------------------------- laying it out

   private Floor18City() {
      for (int x = -R; x <= R; x++) {
         for (int z = -R; z <= R; z++) {
            double paved = paved(x, z), rag = 1.6 * Sculpt.hash(Math.floorDiv(x, 3), Math.floorDiv(z, 3), 7);
            int c = FREE;
            if (canal(x, z) <= 0) {
               c = paved <= 0 && bridge(x) ? STREET : WATER;
            } else if (paved <= 0 && inland(x, z) > -3) {
               c = STREET;
            } else if (inland(x, z) < rag) {
               c = OUT;
            } else if (canal(x, z) < 1.2 || z >= 57 && Math.abs(x) <= 15 || z < -60 && Math.abs(x) < 8) {
               c = KEPT;
            }
            this.cell[at(x, z)] = (byte)c;
         }
      }
      // two gaps in the rows: what stands in them is no house
      this.plot(-57, -37, -52, -33);
      this.plot(52, -29, 55, -24);
      // along the wide streets first, then round the square and the court, then the narrow ones
      for (int i = 0; i < STREETS.size(); i++) {
         if (STREETS.get(i).main) {
            this.line(STREETS.get(i));
         }
      }
      double[][] round = new double[33][];
      for (int i = 0; i <= 32; i++) {
         round[i] = new double[] {SQUARE_X + SQUARE_R * Math.cos(Math.PI * 2 * i / 32), SQUARE_Z + SQUARE_R * Math.sin(Math.PI * 2 * i / 32)};
      }
      this.line(new Street(round, 0.4, SQUARE, true));
      this.line(new Street(new double[][] {{COURT_X0, COURT_Z0}, {COURT_X1, COURT_Z0}, {COURT_X1, COURT_Z1}, {COURT_X0, COURT_Z1}, {COURT_X0, COURT_Z0}}, 0.6, COURT, true));
      for (Street s : STREETS) {
         if (!s.main) {
            this.line(s);
         }
      }
      // what is left behind them
      for (int z = -72; z <= 60; z++) {
         for (int x = -80; x <= 80; x++) {
            int salt = (x + 100) * 200 + z + 100, wide = Sculpt.hash(salt, 2, 9) < 0.6 ? 7 : 5;
            if (this.cell(x, z) == FREE) {
               House h = this.make(x, z, (int)(4 * Sculpt.hash(salt, 1, 9)), wide, this.group(x, z), false);
               if (this.fits(h, 1)) {
                  this.add(h);
               }
            }
         }
      }
      this.ways();
      this.hatter = this.hatter();
      for (House h : this.houses) {
         this.finish(h);
      }
   }

   private void plot(int x0, int z0, int x1, int z1) {
      for (int x = x0; x <= x1; x++) {
         for (int z = z0; z <= z1; z++) {
            if (this.cell(x, z) == FREE) {
               this.cell[at(x, z)] = COURTYARD;
            }
         }
      }
   }

   /** The hatter's, where Long Street bends: the first ones stand before its window. */
   House hatter;

   private House hatter() {
      House climb = this.nearest(1, 40, true), best = null;
      double d = 1e9;
      for (House h : this.houses) {
         double q = Math.hypot(h.px(h.wide / 2, 0) + 16, h.pz(h.wide / 2, 0) - 31);
         if (h.near && !h.gate && h.wide >= 7 && h != climb && q < d) {
            d = q;
            best = h;
         }
      }
      best.shop = true;
      return best;
   }

   private static final double[][] ROUND = {{-10, 38}, {-26, 29}, {-26, 10}, {-34, 3}, {-42, -4}, {-44, -14}, {-50, -30}, {-42, -42}, {-24, -42}, {-14, -26}};
   private static final int[] CORNERS = {0, 2, 4, 6, 9};

   /** The far lamp's place when so many groups are down. */
   public static double[] round(int down) {
      return ROUND[CORNERS[Math.clamp(down, 0, 4)]];
   }

   /** Its place on the way there from the corner before, {@code went} blocks along; x, z, and which way it looks. */
   public static double[] round(int down, double went) {
      int to = CORNERS[Math.clamp(down, 0, 4)], from = down <= 0 ? 0 : CORNERS[Math.min(4, down) - 1];
      for (int i = from; i < to; i++) {
         double dx = ROUND[i + 1][0] - ROUND[i][0], dz = ROUND[i + 1][1] - ROUND[i][1], len = Math.hypot(dx, dz);
         if (went < len) {
            return new double[] {ROUND[i][0] + dx * went / len, ROUND[i][1] + dz * went / len, Math.toDegrees(Math.atan2(dx, dz)), 0};
         }
         went -= len;
      }
      return new double[] {ROUND[to][0], ROUND[to][1], 0, went};
   }

   /** The canal is crossed only by the two bridges. */
   private static boolean bridge(int x) {
      return Math.abs(x + 26) <= 6 || Math.abs(x - 46) <= 6;
   }

   private int group(double x, double z) {
      double best = 1e9;
      int group = SQUARE;
      for (Street s : STREETS) {
         double d = toLine(s.line, x, z) - s.half;
         if (d < best) {
            best = d;
            group = s.group;
         }
      }
      return Math.hypot(x - SQUARE_X, z - SQUARE_Z) - SQUARE_R < best ? SQUARE : group;
   }

   private House make(int x, int z, int face, int wide, int group, boolean near) {
      House h = new House();
      h.x = x;
      h.z = z;
      h.face = face & 3;
      h.wide = wide;
      h.deep = 5;
      h.near = near;
      h.group = group;
      return h;
   }

   /** Houses on both sides of a line, shoulder to shoulder, square to the four winds: along a slanting street they stand in steps. */
   private void line(Street s) {
      for (int i = 1; i < s.line.length; i++) {
         double ax = s.line[i - 1][0], az = s.line[i - 1][1], bx = s.line[i][0], bz = s.line[i][1], len = Math.hypot(bx - ax, bz - az), dx = (bx - ax) / len, dz = (bz - az) / len;
         for (int side = -1; side <= 1; side += 2) {
            double nx = -dz * side, nz = dx * side;
            // the wind the front looks to: towards the street
            int face = Math.abs(nx) > Math.abs(nz) ? nx > 0 ? W : E : nz > 0 ? N : S;
            int waited = 0;
            for (double t = -3; t <= len + 3; t += 0.5) {
               int seed = this.houses.size(), before = seed;
               boolean narrow = false;
               int first = (int)(3 * Sculpt.hash(seed, 11, 3));
               search:
               for (int k = 0; k < 3; k++) {
                  int wide = s.main ? new int[] {7, 9, 5}[(first + k) % 3] : new int[] {5, 7, 5}[(first + k) % 3];
                  for (double off = 0.6; off < 4.2; off += 0.5) {
                     double px = ax + dx * t + nx * (s.half + off), pz = az + dz * t + nz * (s.half + off);
                     House h = this.make(0, 0, face, wide, s.group, true);
                     // px, pz is the middle of its front
                     h.x = (int)Math.round(px - (wide / 2) * DX[(face + 3) % 4]);
                     h.z = (int)Math.round(pz - (wide / 2) * DZ[(face + 3) % 4]);
                     if (this.fits(h, 0) && this.fronts(h)) {
                        // a narrower one than was meant only where the meant one finds no room a little further on
                        if (k > 0 && waited < 7) {
                           narrow = true;
                           break search;
                        }
                        this.add(h);
                        break search;
                     }
                  }
               }
               waited = this.houses.size() > before ? 0 : narrow ? waited + 1 : waited;
            }
         }
      }
   }

   private boolean fits(House h, int margin) {
      for (int u = -margin; u < h.wide + margin; u++) {
         for (int v = -margin; v < h.deep + margin; v++) {
            int c = this.cell(h.wx(u, v), h.wz(u, v));
            if (c != FREE && !(margin > 0 && (u < 0 || v < 0 || u >= h.wide || v >= h.deep) && c != OUT && c != WATER)) {
               return false;
            }
         }
      }
      return true;
   }

   /** Its door opens on the street: every column of its front has paving within three blocks, and nothing between. */
   private boolean fronts(House h) {
      int touching = 0;
      for (int u = 0; u < h.wide; u++) {
         int gap = 1;
         while (gap <= 5 && !this.street(h.wx(u, -gap), h.wz(u, -gap))) {
            if (this.cell(h.wx(u, -gap), h.wz(u, -gap)) != FREE) {
               return false;
            }
            gap++;
         }
         if (gap > 5) {
            return false;
         }
         touching += gap <= 2 ? 1 : 0;
      }
      return touching >= 1;
   }

   private void add(House h) {
      this.houses.add(h);
      h.id = this.houses.size() - 1;
      for (int u = 0; u < h.wide; u++) {
         for (int v = 0; v < h.deep; v++) {
            this.cell[at(h.wx(u, v), h.wz(u, v))] = HOUSE;
            this.owner[at(h.wx(u, v), h.wz(u, v))] = (short)this.houses.size();
         }
         if (h.near) {
            for (int gap = 1; gap <= 5 && this.cell(h.wx(u, -gap), h.wz(u, -gap)) == FREE; gap++) {
               this.cell[at(h.wx(u, -gap), h.wz(u, -gap))] = COURTYARD;
            }
         }
      }
      // never the neighbour's colour or roof
      House next = null;
      for (House o : this.houses) {
         if (o != h && Math.abs(o.x - h.x) + Math.abs(o.z - h.z) <= 14) {
            next = o;
         }
      }
      int salt = h.id;
      do {
         h.wall = (int)(5 * Sculpt.hash(salt, 1, 77));
         h.kind = (int)(4 * Sculpt.hash(salt, 2, 77));
         salt += 1000;
      } while (next != null && (next.wall == h.wall || next.kind == h.kind));
      double roof = Sculpt.hash(h.id, 4, 77);
      h.tile = roof < 0.10 ? 2 : roof < 0.32 ? 1 : 0;
      h.storeys = h.near ? Sculpt.hash(h.id, 5, 77) < 0.45 ? 3 : 2 : Sculpt.hash(h.id, 5, 77) < 0.3 ? 3 : 2;
      h.timber = Sculpt.hash(h.id, 6, 77) < 0.55;
      h.jetty = h.near && Sculpt.hash(h.id, 7, 77) < 0.5;
      h.oriel = h.near && !h.jetty && h.wide >= 7 && Sculpt.hash(h.id, 8, 77) < 0.6;
      h.shop = h.near && h.wide >= 7 && Sculpt.hash(h.id, 9, 77) < 0.55;
   }

   /** Is there a way through this column on foot? House fronts and their sides stand in the way, their open backs do not. */
   boolean open(int x, int z) {
      if (!this.ground(x, z)) {
         return false;
      }
      House h = this.house(x, z);
      if (h == null) {
         return true;
      }
      int u = 0, v = 0;
      for (int a = 0; a < h.wide; a++) {
         for (int b = 0; b < h.deep; b++) {
            if (h.wx(a, b) == x && h.wz(a, b) == z) {
               u = a;
               v = b;
            }
         }
      }
      return h.gate && Math.abs(u - h.wide / 2) <= 1 || v > 0 && u > 0 && u < h.wide - 1;
   }

   /** What can be walked to from the window. */
   private boolean[] reached;

   /** Ground with no way to it, or from it, but over the roofs. */
   boolean shut(int x, int z) {
      return this.ground(x, z) && !this.reached[at(x, z)] && Math.hypot(x - SQUARE_X, z - SQUARE_Z) > 9;
   }

   /** The nearest paving one can walk away from. */
   double[] out(int x, int z) {
      double[] best = {0, 48};
      double d = 1e9;
      for (int a = -R; a <= R; a++) {
         for (int b = -R; b <= R; b++) {
            double q = Math.hypot(a - x, b - z);
            if (q < d && this.street(a, b) && this.reached[at(a, b)] && this.reached[at(Math.min(R, a + 1), b)] && this.reached[at(a, Math.min(R, b + 1))]) {
               d = q;
               best = new double[] {a, b};
            }
         }
      }
      return best;
   }

   /** Behind the houses nobody is shut in: where a yard has no way out, one house becomes a gate. */
   private void ways() {
      for (int round = 0; round < 60; round++) {
         boolean[] seen = new boolean[this.cell.length];
         ArrayDeque<int[]> next = new ArrayDeque<>();
         next.add(new int[] {0, 48});
         seen[at(0, 48)] = true;
         while (!next.isEmpty()) {
            int[] p = next.poll();
            for (int k = 0; k < 4; k++) {
               int x = p[0] + DX[k], z = p[1] + DZ[k];
               if (Math.abs(x) <= R && Math.abs(z) <= R && !seen[at(x, z)] && this.open(x, z)) {
                  seen[at(x, z)] = true;
                  next.add(new int[] {x, z});
               }
            }
         }
         this.reached = seen;
         House gate = null;
         for (House h : this.houses) {
            int m = h.wide / 2;
            if (!h.gate && h.wide >= 5 && !seen[at(h.wx(m, 2), h.wz(m, 2))] && seen[at(h.wx(m, -1), h.wz(m, -1))]) {
               gate = h;
               break;
            }
         }
         if (gate == null) {
            return;
         }
         gate.gate = true;
         gate.shop = false;
      }
   }

   private void finish(House h) {
      // the one by the fork, with ledges to climb by
      h.ledges = false;
      int u = h.wide == 5 ? h.chance(20) < 0.5 ? 1 : 3 : h.chance(20) < 0.5 ? 1 : h.wide - 2;
      int v = h.kind == House.EAVES || h.kind == House.MANSARD ? 3 : 2 + (int)(2 * h.chance(21));
      h.cx = h.px(u, v);
      h.cz = h.pz(u, v);
      h.cy = h.top() + 1.6;
   }

   /** The house whose front stands nearest to a place. */
   House nearest(double x, double z, boolean near) {
      House best = null;
      double d = 1e9;
      for (House h : this.houses) {
         double q = Math.hypot(h.px(h.wide / 2, 0) - x, h.pz(h.wide / 2, 0) - z);
         if (h.near == near && q < d) {
            d = q;
            best = h;
         }
      }
      return best;
   }

   // ---------------------------------------------------------------- the creatures' ways

   private static final double[][] NODES = {{0, 48}, {-10, 38}, {-26, 29}, {-26, 20}, {-26, 10}, {-34, 3}, {-42, -4}, {-44, -14}, {-50, -30}, {-42, -42}, {-24, -42}, {-14, -26}, {-14, -50}, {14, -26}, {14, -50}, {24, -38},
      {0, -16}, {0, -60}, {40, -32}, {48, -18}, {46, 2}, {46, 16}, {34, 26}, {16, 40}, {-72, -8}, {70, -21}, {-20, 7.5}, {-12, 5.5}, {5, 6.5}, {20, 7.5}, {38, 0}, {7, -2}, {1, -12}, {-19, 26}, {-9, 22.5}, {14, 24}, {19, 24.5},
      {38, 15.5}, {15, 30}, {22, 34}, {59, -42}, {42, -53}, {24, -53}, {-68, -28}, {-60, -46}, {-38, -56}, {-20, -55}, {-52, 17}, {-70, 13}, {-34, 40}, {-26, 50}, {-6, 52}, {28, 50}, {46, 38}};

   /** Nothing in the way on foot, straight from one place to the other, for a body this wide. */
   boolean clear(double x0, double z0, double x1, double z1) {
      double len = Math.hypot(x1 - x0, z1 - z0);
      int n = (int)Math.ceil(len * 1.5) + 1;
      for (int i = 0; i <= n; i++) {
         double x = x0 + (x1 - x0) * i / n, z = z0 + (z1 - z0) * i / n;
         if (!this.street((int)Math.round(x), (int)Math.round(z)) || Math.hypot(x - SQUARE_X, z - SQUARE_Z) < 8.6) {
            return false;
         }
      }
      return true;
   }

   /** The next corner on the shortest way through the streets, or the place itself if it can be seen. */
   double[] way(double x, double z, double tx, double tz) {
      if (this.clear(x, z, tx, tz)) {
         return new double[] {tx, tz};
      }
      int n = NODES.length;
      double[] far = new double[n];
      boolean[] done = new boolean[n];
      // measured from the goal, so that the first corner seen from here with the least left is the one
      boolean any = false;
      for (int i = 0; i < n; i++) {
         far[i] = this.clear(tx, tz, NODES[i][0], NODES[i][1]) ? Math.hypot(tx - NODES[i][0], tz - NODES[i][1]) : 1e9;
         any |= far[i] < 1e9;
      }
      if (!any) {
         int best = 0;
         for (int i = 1; i < n; i++) {
            best = Math.hypot(tx - NODES[i][0], tz - NODES[i][1]) < Math.hypot(tx - NODES[best][0], tz - NODES[best][1]) ? i : best;
         }
         far[best] = 0;
      }
      for (int round = 0; round < n; round++) {
         int i = -1;
         for (int k = 0; k < n; k++) {
            i = !done[k] && (i < 0 || far[k] < far[i]) ? k : i;
         }
         if (far[i] >= 1e9) {
            break;
         }
         done[i] = true;
         for (int k = 0; k < n; k++) {
            if (!done[k] && LINKS[i][k]) {
               far[k] = Math.min(far[k], far[i] + Math.hypot(NODES[i][0] - NODES[k][0], NODES[i][1] - NODES[k][1]));
            }
         }
      }
      int best = -1;
      double least = 1e9;
      for (int i = 0; i < n; i++) {
         double here = Math.hypot(x - NODES[i][0], z - NODES[i][1]);
         if (far[i] < 1e9 && here > 1.5 && here + far[i] < least && this.clear(x, z, NODES[i][0], NODES[i][1])) {
            least = here + far[i];
            best = i;
         }
      }
      if (best < 0) {
         for (int i = 0; i < n; i++) {
            if (best < 0 || Math.hypot(x - NODES[i][0], z - NODES[i][1]) < Math.hypot(x - NODES[best][0], z - NODES[best][1])) {
               best = i;
            }
         }
      }
      return NODES[best];
   }

   private static boolean[][] LINKS;

   /** Which corners see each other. Once, before the first fight. */
   void survey() {
      if (LINKS == null) {
         boolean[][] links = new boolean[NODES.length][NODES.length];
         for (int i = 0; i < NODES.length; i++) {
            for (int k = 0; k < i; k++) {
               links[i][k] = links[k][i] = this.clear(NODES[i][0], NODES[i][1], NODES[k][0], NODES[k][1]);
            }
         }
         LINKS = links;
      }
   }

   static double[][] nodes() {
      return NODES;
   }

   static boolean linked(int i, int k) {
      return LINKS[i][k];
   }
}
