package com.sololeveling;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;

/**
 * The Amber Court, block by block, in its two arrangements. The place is worked out as one hollow: every hall, lane and the
 * Court say what air is theirs, and whatever stands next to that air is wall, so no door can be forgotten and nothing leaks.
 * Walls and drawn rims take their cells from the same {@link Skin}s.
 */
final class GateB1Place {
   /** The middle of the Court. */
   static final int CZ = -28;
   static final double RIM = 27.4;
   static final int LID = 67;
   private static final int X0 = -65, X1 = 65, Y0 = -14, Y1 = 80, Z0 = -67, Z1 = 66, W = X1 - X0 + 1, H = Y1 - Y0 + 1, D = Z1 - Z0 + 1;
   static final int COURT = 1, CANYON = 2, STEP = 3, POURING = 4, NURSERY = 5, SEALED = 6, LANE = 7;

   /** Six-sided pools in the Court's floor that are there from the start, and the cells that sink at half her health. */
   static final double[][] POOLS = {{0, -41.86}, {12, -34.93}, {-12, -21.07}, {6, -10.68}},
      SINKS = {{18, -24.54}, {-18, -31.46}, {-6, -10.68}, {-12, -41.86}, {0, -21.07}, {12, -41.86}};
   /** Where the larders stand, and the seventh cell behind the throne. */
   static final double[][] LARDERS = {{22.9, -20.9}, {22.7, -35.7}, {13.8, -47.6}, {-14.4, -47.2}, {-22.9, -35.1}, {-22.7, -20.3}};
   static final double[] SEVENTH = {0, -52};
   /** Where combs come down at the turn. */
   static final double[][] FALLEN = {{-9, -34}, {9, -20}, {0, -14}};
   /** Hanging combs: middle, foot, turned by; the first is her throne. */
   static final double[][] COMBS = {{0, -58, 10, 0}, {-24, -48, 24, 20}, {22, -50, 28, -24}, {-28, -34, 30, 62}, {28, -36, 26, -58}};
   /** Ropes of honey from the roof to the lake: x, z, thickness. */
   static final double[][] ROPES = {rope(20, 1.3), rope(75, 1.0), rope(140, 1.5), rope(215, 1.1), rope(300, 1.6), {-8, 10, 1.4}, {8, 11, 1.0}};

   private static double[] rope(double bearing, double thick) {
      return new double[] {Math.sin(Math.toRadians(bearing)) * 33, CZ - Math.cos(Math.toRadians(bearing)) * 33, thick};
   }

   /** A six-sided hall: its middle, a corner's distance, its floor and its height. */
   record Hall(int kind, double x, double z, double r, int y, int h) {
      /** How much of its width is left this high over its floor: it closes towards the roof. */
      double narrow(double up) {
         double t = Math.clamp((up / this.h - 0.6) / 0.4, 0.0, 1.0);
         return 1.0 - 0.45 * t * t;
      }

      boolean holds(double px, double pz, double less) {
         return six(px - this.x, pz - this.z, this.r - less);
      }
   }

   /** A way 7 wide and 8 high: points of x, z and the height of its floor. */
   record Lane(double[][] line) {
      /** How far a place lies from the middle of the way, and the floor there. */
      double[] near(double x, double z) {
         double best = 1e9, floor = 0;
         for (int i = 1; i < this.line.length; i++) {
            double[] a = this.line[i - 1], b = this.line[i];
            double dx = b[0] - a[0], dz = b[1] - a[1], t = Math.clamp(((x - a[0]) * dx + (z - a[1]) * dz) / (dx * dx + dz * dz), 0.0, 1.0), d = Math.hypot(x - a[0] - dx * t, z - a[1] - dz * t);
            if (d < best) {
               best = d;
               floor = a[2] + (b[2] - a[2]) * t;
            }
         }
         return new double[] {best, Math.round(floor * 2) / 2.0};
      }
   }

   private static final GateB1Place[] BOTH = new GateB1Place[2];
   final int arrangement;
   final Hall pouring, sealed, nursery;
   final List<Hall> halls = new ArrayList<>();
   final List<Lane> lanes = new ArrayList<>();
   /** The way over the lake to the Court, and the gate at its outer end. */
   final Lane bridge;
   final double[] gate;
   /** Pools in the Pouring Hall. */
   final double[][] hallPools;
   /** What a hunter stands on at each place, or NaN. */
   private final float[] ground = new float[W * D];

   static synchronized GateB1Place of(int arrangement) {
      int i = arrangement & 1;
      if (BOTH[i] == null) {
         BOTH[i] = new GateB1Place(i);
      }
      return BOTH[i];
   }

   private GateB1Place(int arrangement) {
      this.arrangement = arrangement;
      int s = arrangement == 0 ? -1 : 1;
      this.pouring = new Hall(POURING, s * 42, 36, 16, arrangement == 0 ? 0 : 4, 20);
      this.sealed = new Hall(SEALED, -s * 42, 36, 16, -3, 16);
      this.nursery = arrangement == 0 ? new Hall(NURSERY, -50, -4, 12, 5, 18) : null;
      this.halls.add(this.pouring);
      this.halls.add(this.sealed);
      this.hallPools = new double[][] {{s * 50, 44}, {s * 34, 29}, {s * 52, 31}};
      if (arrangement == 0) {
         this.halls.add(this.nursery);
         this.lanes.add(new Lane(new double[][] {{-4, 55, 0}, {-9, 54, 0}, {-27, 44, 0}, {-31, 42, 0}}));
         this.lanes.add(new Lane(new double[][] {{-43, 25, 0}, {-44, 21, 0}, {-49, 5.5, 5}, {-50, 2, 5}}));
         this.lanes.add(new Lane(new double[][] {{-50, -10, 5}, {-48.5, -15, 4.5}, {-44, -19.5, 2.5}, {-43, -27.5, 0}, {-37, -28, 0}, {-34, -28, 0}}));
         this.bridge = new Lane(new double[][] {{-39, -28, 0}, {-26, -28, 0}});
         this.gate = new double[] {-37, -28, 1, 0};
      } else {
         this.lanes.add(new Lane(new double[][] {{8, 23, 0}, {12.5, 25, 0}, {25, 30.5, 4}, {30, 33, 4}}));
         this.lanes.add(new Lane(new double[][] {{42, 26, 4}, {42, 19, 4}, {35.5, 6, 0}, {25.5, -2.5, 0}, {23, -5, 0}}));
         this.bridge = new Lane(new double[][] {{26.5, -1.5, 0}, {19, -9, 0}});
         this.gate = new double[] {26, -2, -0.7071, -0.7071};
      }
      this.lanes.add(new Lane(new double[][] {{-s * 4, 55, 0}, {-s * 10, 53.5, 0}, {-s * 28, 43.4, -3}, {-s * 32, 41.5, -3}}));
      for (int x = X0; x <= X1; x++) {
         for (int z = Z0; z <= Z1; z++) {
            this.ground[(x - X0) * D + z - Z0] = (float)this.floor(x, z);
         }
      }
   }

   // ---------------------------------------------------------------- the hollow

   /** Inside a six-sided figure with flat sides to north and south, this far to a corner. */
   static boolean six(double dx, double dz, double r) {
      double f = r * 0.8660254;
      return Math.abs(dz) <= f && Math.abs(dx) * 0.8660254 + Math.abs(dz) * 0.5 <= f;
   }

   private static final double[][] PROFILE = {{-14, 36}, {0, 36}, {14, 36.6}, {30, 37}, {44, 34.5}, {56, 27}, {64, 15}, {67, 7}};

   /** How wide the Court is at a height. */
   static double wide(double y) {
      for (int i = 1; i < PROFILE.length; i++) {
         if (y <= PROFILE[i][0]) {
            double[] a = PROFILE[i - 1], b = PROFILE[i];
            return a[1] + (b[1] - a[1]) * Math.clamp((y - a[0]) / (b[0] - a[0]), 0.0, 1.0);
         }
      }
      return 5;
   }

   private static double canyon(double y, double z) {
      double w = y <= 34 ? 11 : 11 - (y - 34) * 0.7;
      return z > 43 ? Math.min(w, 9) : w;
   }

   /** Whose air this block is, or 0. */
   private int air(int x, int y, int z) {
      if (y >= -7 && y < LID && Math.hypot(x, z - CZ) <= wide(y)) {
         return COURT;
      }
      if (z >= 3 && z <= 47 && y <= 41 && y >= (this.arrangement == 1 && z >= 16 ? 0 : -7) && Math.abs(x) <= canyon(y, z)) {
         return CANYON;
      }
      if (y >= 0 && y < 16) {
         double up = Math.max(0, y - 10) * 0.5;
         if (six(x, z - 56, 8.4 - up) || z >= 46 && z <= 51 && Math.abs(x) <= 9 - up) {
            return STEP;
         }
      }
      for (Hall hall : this.halls) {
         if (y >= hall.y && y < hall.y + hall.h && six(x - hall.x, z - hall.z, hall.r * hall.narrow(y - hall.y))) {
            return hall.kind;
         }
      }
      for (Lane lane : this.lanes) {
         double[] n = lane.near(x, z);
         double up = y - Math.floor(n[1]);
         if (up >= 0 && up < 8 && n[0] <= 3.6 - Math.max(0, up - 4) * 0.55) {
            return LANE;
         }
      }
      return 0;
   }

   private double floor(int x, int z) {
      double d = Math.hypot(x, z - CZ);
      if (d <= RIM || Math.abs(x) <= 5 && z >= -4 && z <= 5 || this.bridge.near(x, z)[0] <= 3.6 && d < 38) {
         return 0;
      }
      if (this.arrangement == 1 && Math.abs(x) <= (z > 43 ? 9 : 11) && z >= 14 && z <= 47 || six(x, z - 56, 8.4) || z >= 48 && z <= 51 && Math.abs(x) <= 9) {
         return 0;
      }
      for (Hall hall : this.halls) {
         if (hall.holds(x, z, 0)) {
            return hall.y;
         }
      }
      for (Lane lane : this.lanes) {
         double[] n = lane.near(x, z);
         if (n[0] <= 3.6 && d > 36) {
            return n[1];
         }
      }
      return Double.NaN;
   }

   /** The height a hunter stands at here, or NaN where the place has no floor. */
   double ground(double x, double z) {
      int bx = (int)Math.round(x), bz = (int)Math.round(z);
      return bx < X0 || bx > X1 || bz < Z0 || bz > Z1 ? Double.NaN : this.ground[(bx - X0) * D + bz - Z0];
   }

   /** The hall a place lies in, or null. */
   Hall hall(double x, double z) {
      for (Hall hall : this.halls) {
         if (hall.holds(x, z, 0)) {
            return hall;
         }
      }
      return null;
   }

   /** The film over the way to the bridge: every block of it. */
   List<int[]> film() {
      List<int[]> all = new ArrayList<>();
      int gx = (int)Math.round(this.gate[0]), gz = (int)Math.round(this.gate[1]);
      for (int x = gx - 6; x <= gx + 6; x++) {
         for (int z = gz - 6; z <= gz + 6; z++) {
            double dx = x - this.gate[0], dz = z - this.gate[1], along = dx * this.gate[2] + dz * this.gate[3], off = Math.abs(dx * this.gate[3] - dz * this.gate[2]);
            if (Math.abs(along) <= 0.75 && off <= 5) {
               for (int y = 0; y < 9; y++) {
                  all.add(new int[] {x, y, z});
               }
            }
         }
      }
      return all;
   }

   // ---------------------------------------------------------------- cells

   /** The cell of a comb a point lies in (column, row; odd columns stand half a step on) and how far it is from its edge. {@code r} is to a corner. */
   static double[] cell(double u, double v, double r) {
      double du = 1.5 * r, dv = Math.sqrt(3) * r, one = 1e9, two = 1e9;
      int i0 = (int)Math.round(u / du), bi = 0, bj = 0;
      for (int i = i0 - 1; i <= i0 + 1; i++) {
         double off = (i & 1) * 0.5;
         int j0 = (int)Math.round(v / dv - off);
         for (int j = j0 - 1; j <= j0 + 1; j++) {
            double a = u - i * du, b = v - (j + off) * dv, d = a * a + b * b;
            if (d < one) {
               two = one;
               one = d;
               bi = i;
               bj = j;
            } else if (d < two) {
               two = d;
            }
         }
      }
      return new double[] {bi, bj, (two - one) / (2 * dv)};
   }

   /** A comb wall unrolled: along it, up it, and back. */
   abstract static class Skin {
      final double cell;
      /** Columns once round, or 0 if it has two ends. */
      final int round;
      final double from, to, low, high;
      final int seed;

      Skin(double cell, int round, double from, double to, double low, double high, int seed) {
         this.cell = cell;
         this.round = round;
         this.from = from;
         this.to = to;
         this.low = low;
         this.high = high;
         this.seed = seed;
      }

      /** The point of the wall there, moved this far into the room. */
      abstract double[] at(double u, double v, double in);

      abstract double[] uv(double x, double y, double z);

      final double[] cellAt(double x, double y, double z) {
         double[] p = this.uv(x, y, z), c = GateB1Place.cell(p[0], p[1], this.cell);
         if (this.round > 0) {
            c[0] = Math.floorMod((int)c[0], this.round);
         }
         return c;
      }

      /** What a cell holds: 0 dark wax, 1 pale wood, 2 wax, 3 light, 4 nothing: it is open. */
      final int kind(int i, int j) {
         double q = smooth(i, j, 3.4, this.seed) * 0.8 + 0.2 * Sculpt.hash(i, j, this.seed + 1);
         if (Sculpt.hash(i, j, this.seed + 2) > 0.92) {
            return 4;
         }
         return q > 0.7 ? 3 : q > 0.55 ? 2 : q > 0.4 ? 1 : 0;
      }
   }

   static double smooth(double x, double z, double s, int seed) {
      x /= s;
      z /= s;
      int i = (int)Math.floor(x), j = (int)Math.floor(z);
      double u = x - i, w = z - j;
      u = u * u * (3 - 2 * u);
      w = w * w * (3 - 2 * w);
      return (Sculpt.hash(i, j, seed) * (1 - u) + Sculpt.hash(i + 1, j, seed) * u) * (1 - w) + (Sculpt.hash(i, j + 1, seed) * (1 - u) + Sculpt.hash(i + 1, j + 1, seed) * u) * w;
   }

   static final int ROUND = 48;
   private static final double UNROLLED = 36.0;

   /** The Court's wall, bending over into its roof. Along: the angle; up: the way along the bend. */
   static final class CourtSkin extends Skin {
      private static final double[] LONG = new double[PROFILE.length];

      static {
         for (int i = 1; i < PROFILE.length; i++) {
            LONG[i] = LONG[i - 1] + Math.hypot(PROFILE[i][0] - PROFILE[i - 1][0], PROFILE[i][1] - PROFILE[i - 1][1]);
         }
      }

      CourtSkin() {
         super(2 * Math.PI * UNROLLED / ROUND / 1.5, ROUND, 0, 2 * Math.PI * UNROLLED, 7, LONG[LONG.length - 1] - 1.5, 41);
      }

      @Override
      double[] at(double u, double v, double in) {
         double a = u / UNROLLED;
         int i = 1;
         while (i < PROFILE.length - 1 && v > LONG[i]) {
            i++;
         }
         double t = (v - LONG[i - 1]) / (LONG[i] - LONG[i - 1]), dy = PROFILE[i][0] - PROFILE[i - 1][0], dr = PROFILE[i][1] - PROFILE[i - 1][1], l = Math.hypot(dy, dr);
         double r = PROFILE[i - 1][1] + dr * t + 0.5 - in * dy / l, y = PROFILE[i - 1][0] + dy * t + in * dr / l;
         return new double[] {Math.cos(a) * r, y, CZ + Math.sin(a) * r};
      }

      @Override
      double[] uv(double x, double y, double z) {
         double a = Math.atan2(z - CZ, x), r = Math.hypot(x, z - CZ) - 0.5, best = 1e9, v = 0;
         for (int i = 1; i < PROFILE.length; i++) {
            double dy = PROFILE[i][0] - PROFILE[i - 1][0], dr = PROFILE[i][1] - PROFILE[i - 1][1], t = Math.clamp(((y - PROFILE[i - 1][0]) * dy + (r - PROFILE[i - 1][1]) * dr) / (dy * dy + dr * dr), 0.0, 1.0);
            double d = Math.hypot(y - PROFILE[i - 1][0] - dy * t, r - PROFILE[i - 1][1] - dr * t);
            if (d < best) {
               best = d;
               v = LONG[i - 1] + (LONG[i] - LONG[i - 1]) * t;
            }
         }
         return new double[] {(a < 0 ? a + Math.PI * 2 : a) * UNROLLED, v};
      }
   }

   /** One side of the canyon. */
   static final class CanyonSkin extends Skin {
      final int side;

      CanyonSkin(int side) {
         super(2.95, 0, 8, 43.4, -7, 41, side < 0 ? 52 : 57);
         this.side = side;
      }

      @Override
      double[] at(double u, double v, double in) {
         return new double[] {this.side * (canyon(v, u) + 0.5 - in), v, u};
      }

      @Override
      double[] uv(double x, double y, double z) {
         return new double[] {z, y};
      }
   }

   /** The wall of a hall: along its six sides, and up. */
   static final class HallSkin extends Skin {
      final Hall hall;

      HallSkin(Hall hall) {
         super(2.0, (int)Math.round(hall.r * 2), 0, hall.r * 6, 0.2, hall.h, 60 + hall.kind * 7);
         this.hall = hall;
      }

      @Override
      double[] at(double u, double v, double in) {
         double r = this.hall.r, s = u / r, k = this.hall.narrow(v);
         int side = Math.floorMod((int)Math.floor(s), 6);
         double t = s - Math.floor(s), a = side * Math.PI / 3, b = a + Math.PI / 3, reach = r * k + (0.5 - in) / 0.866;
         return new double[] {this.hall.x + reach * (Math.cos(a) * (1 - t) + Math.cos(b) * t), this.hall.y + v, this.hall.z + reach * (Math.sin(a) * (1 - t) + Math.sin(b) * t)};
      }

      @Override
      double[] uv(double x, double y, double z) {
         double a = Math.atan2(z - this.hall.z, x - this.hall.x);
         a = a < 0 ? a + Math.PI * 2 : a;
         int side = Math.min(5, (int)(a / (Math.PI / 3)));
         double q = a - side * Math.PI / 3 - Math.PI / 6;
         return new double[] {this.hall.r * (side + 0.5 + Math.tan(q) * 0.8660254), y - this.hall.y};
      }
   }

   /** The comb walls: the Court's, the canyon's two, then the halls' in their order. */
   List<Skin> skins() {
      List<Skin> all = new ArrayList<>(List.of(new CourtSkin(), new CanyonSkin(-1), new CanyonSkin(1)));
      for (Hall hall : this.halls) {
         all.add(new HallSkin(hall));
      }
      return all;
   }

   /** Air of the place at a point: for the rims, which leave out every door. */
   boolean hollow(double[] p) {
      return this.air((int)Math.round(p[0]), (int)Math.floor(p[1]), (int)Math.round(p[2])) != 0;
   }

   private Skin skin(List<Skin> skins, int kind, int x) {
      return switch (kind) {
         case COURT -> skins.get(0);
         case CANYON -> skins.get(x < 0 ? 1 : 2);
         case POURING -> skins.get(3);
         case SEALED -> skins.get(4);
         case NURSERY -> skins.get(5);
         default -> null;
      };
   }

   // ---------------------------------------------------------------- the blocks

   private static int at(int x, int y, int z) {
      return ((x - X0) * H + y - Y0) * D + z - Z0;
   }

   private static boolean room(int x, int y, int z) {
      return x >= X0 && x <= X1 && y >= Y0 && y <= Y1 && z >= Z0 && z <= Z1;
   }

   static BlockState slab(Block block, boolean top) {
      return block.defaultBlockState().setValue(SlabBlock.TYPE, top ? SlabType.TOP : SlabType.BOTTOM);
   }

   static BlockState light(int level) {
      return Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL, level);
   }

   private static BlockState candles(Block block, int count) {
      return block.defaultBlockState().setValue(CandleBlock.CANDLES, count).setValue(CandleBlock.LIT, true);
   }

   void build(FloorCanvas c) {
      byte[] air = new byte[W * H * D];
      for (int x = X0; x <= X1; x++) {
         for (int z = Z0; z <= Z1; z++) {
            for (int y = -9; y <= LID; y++) {
               air[at(x, y, z)] = (byte)this.air(x, y, z);
            }
         }
      }
      List<Skin> skins = this.skins();
      this.open(air, skins);
      for (int x = X0; x <= X1; x++) {
         for (int z = Z0; z <= Z1; z++) {
            for (int y = -10; y <= LID + 1; y++) {
               if (air[at(x, y, z)] != 0) {
                  continue;
               }
               int above = room(x, y + 1, z) ? air[at(x, y + 1, z)] : 0;
               if (above != 0) {
                  this.under(c, x, y, z, above, skins);
                  continue;
               }
               int own = this.beside(air, x, y, z);
               if (own != 0) {
                  this.wall(c, x, y, z, own, skins, room(x, y - 1, z) && air[at(x, y - 1, z)] != 0);
               }
            }
         }
      }
      this.court(c);
      this.lanes(c);
      this.halls(c);
      if (this.arrangement == 1) {
         this.street(c);
      }
      this.doorstep(c);
      this.lights(c, air);
   }

   /** Open cells go a block deeper into the wall. */
   private void open(byte[] air, List<Skin> skins) {
      List<int[]> deeper = new ArrayList<>();
      for (int x = X0 + 1; x < X1; x++) {
         for (int z = Z0 + 1; z < Z1; z++) {
            for (int y = 1; y < LID - 8; y++) {
               if (air[at(x, y, z)] != 0 || air[at(x, y - 1, z)] != 0 && air[at(x, y + 1, z)] != 0) {
                  continue;
               }
               int own = 0;
               for (Direction side : Direction.Plane.HORIZONTAL) {
                  own = Math.max(own, air[at(x + side.getStepX(), y, z + side.getStepZ())]);
               }
               Skin skin = own == 0 || own == LANE || own == STEP || own == SEALED ? null : this.skin(skins, own, x);
               if (skin != null) {
                  double[] cell = skin.cellAt(x, y, z);
                  if (skin.kind((int)cell[0], (int)cell[1]) == 4 && cell[2] > 0.55) {
                     deeper.add(new int[] {x, y, z, own});
                  }
               }
            }
         }
      }
      for (int[] one : deeper) {
         air[at(one[0], one[1], one[2])] = (byte)one[3];
      }
   }

   private int beside(byte[] air, int x, int y, int z) {
      int found = 0;
      for (int dx = -1; dx <= 1; dx++) {
         for (int dy = -1; dy <= 1; dy++) {
            for (int dz = -1; dz <= 1; dz++) {
               if (room(x + dx, y + dy, z + dz)) {
                  int a = air[at(x + dx, y + dy, z + dz)];
                  if (a != 0 && (found == 0 || dx * dx + dy * dy + dz * dz == 1)) {
                     found = a;
                     if (dx * dx + dy * dy + dz * dz == 1) {
                        return found;
                     }
                  }
               }
            }
         }
      }
      return found;
   }

   private void wall(FloorCanvas c, int x, int y, int z, int own, List<Skin> skins, boolean roof) {
      if (!room(x, y, z)) {
         return;
      }
      if (roof && own == COURT && y >= LID && six(x, z - CZ, 5.6) || roof && this.hatch(own, x, y, z)) {
         c.set(x, y, z, Blocks.BARRIER);
         return;
      }
      Skin skin = this.skin(skins, own, x);
      if (skin == null) {
         // lanes and the doorstep: ribs of darker wax
         double h = Sculpt.hash(x, y, z);
         boolean rib = Math.floorMod(own == STEP ? x + z : x + z * 2, 8) < 2;
         c.set(x, y, z, rib ? Blocks.STRIPPED_SPRUCE_WOOD : roof && h > 0.9 ? Blocks.SHROOMLIGHT : h > 0.45 ? Blocks.HONEYCOMB_BLOCK : h > 0.2 ? Blocks.YELLOW_TERRACOTTA : Blocks.BROWN_TERRACOTTA);
         return;
      }
      double[] cell = skin.cellAt(x, y, z);
      int kind = skin.kind((int)cell[0], (int)cell[1]);
      Block block = switch (own) {
         case SEALED -> kind == 3 ? Blocks.STRIPPED_DARK_OAK_WOOD : kind == 2 ? Blocks.BROWN_TERRACOTTA : kind == 1 ? Blocks.DARK_OAK_PLANKS : Blocks.BLACK_TERRACOTTA;
         case NURSERY -> kind == 3 ? Blocks.OCHRE_FROGLIGHT : kind == 2 ? Blocks.SMOOTH_SANDSTONE : kind == 1 ? Blocks.HONEYCOMB_BLOCK : kind == 4 ? Blocks.BROWN_TERRACOTTA : Blocks.YELLOW_TERRACOTTA;
         default -> kind == 3 ? Blocks.SHROOMLIGHT : kind == 2 ? Blocks.HONEYCOMB_BLOCK : kind == 1 ? Blocks.STRIPPED_SPRUCE_WOOD : kind == 4 ? Blocks.BLACK_TERRACOTTA : Blocks.BROWN_TERRACOTTA;
      };
      c.set(x, y, z, block);
   }

   private boolean hatch(int own, int x, int y, int z) {
      for (Hall hall : this.halls) {
         if (hall.kind == own && y == hall.y + hall.h && six(x - hall.x, z - hall.z, 3.9)) {
            return true;
         }
      }
      return false;
   }

   /** What lies under air: a hall's floor, a way, the lake. */
   private void under(FloorCanvas c, int x, int y, int z, int above, List<Skin> skins) {
      double h = Sculpt.hash(x, 7, z);
      if (y < -7) {
         if (Math.hypot(x, z - CZ) > 17) {
            c.set(x, y, z, Blocks.HONEY_BLOCK);
            c.set(x, y - 1, z, h > 0.93 ? Blocks.SHROOMLIGHT : Blocks.ORANGE_TERRACOTTA);
         }
         return;
      }
      if (above == SEALED && y == this.sealed.y - 1) {
         double[] f = cell(x - this.sealed.x, z - this.sealed.z, 3);
         c.set(x, y, z, f[2] < 0.5 ? Blocks.DARK_OAK_PLANKS : h > 0.8 ? Blocks.BROWN_TERRACOTTA : Blocks.MUD_BRICKS);
      } else if (above == POURING && y == this.pouring.y - 1) {
         double[] f = cell(x - this.pouring.x, z - this.pouring.z, 4);
         c.set(x, y, z, comb(f, 12));
      } else if (above == NURSERY && y == this.nursery.y - 1) {
         double[] f = cell(x - this.nursery.x, z - this.nursery.z, 3);
         c.set(x, y, z, f[2] < 0.5 ? Blocks.YELLOW_TERRACOTTA : Sculpt.hash((int)f[0], 3, (int)f[1]) > 0.6 ? Blocks.HONEYCOMB_BLOCK : Blocks.SMOOTH_SANDSTONE);
      } else if (above == LANE || above == STEP) {
         c.set(x, y, z, this.path(x, z, h));
      } else {
         // the sill of an open cell
         c.set(x, y, z, Blocks.BROWN_TERRACOTTA);
      }
   }

   private Block path(int x, int z, double h) {
      double d = 9;
      for (Lane lane : this.lanes) {
         d = Math.min(d, lane.near(x, z)[0]);
      }
      return d <= 1.6 ? Blocks.YELLOW_TERRACOTTA : d <= 2.6 ? Blocks.WAXED_CUT_COPPER : h > 0.5 ? Blocks.HONEYCOMB_BLOCK : Blocks.WAXED_CUT_COPPER;
   }

   /** A floor of cells: joints, three fills, and a light in the middle of one in nine. */
   private static Block comb(double[] f, int seed) {
      if (f[2] < 0.5) {
         return Blocks.BROWN_TERRACOTTA;
      }
      double q = Sculpt.hash((int)f[0], seed, (int)f[1]);
      if (f[2] > 3.0 && Sculpt.hash((int)f[0], seed + 1, (int)f[1]) > 0.86) {
         return Blocks.OCHRE_FROGLIGHT;
      }
      return q > 0.5 ? Blocks.HONEYCOMB_BLOCK : q > 0.25 ? Blocks.WAXED_CUT_COPPER : Blocks.ORANGE_TERRACOTTA;
   }

   /** Which of these cells of the Court's floor a place belongs to, or -1. */
   static int which(double[][] cells, double x, double z) {
      for (int i = 0; i < cells.length; i++) {
         if (six(x - cells[i][0], z - cells[i][1], 4.0)) {
            return i;
         }
      }
      return -1;
   }

   private void court(FloorCanvas c) {
      for (int x = -28; x <= 28; x++) {
         for (int z = CZ - 28; z <= 6; z++) {
            double d = Math.hypot(x, z - CZ);
            boolean tongue = Math.abs(x) <= 5 && z >= -4 && z <= 5;
            if (d > RIM && !tongue) {
               continue;
            }
            double[] f = cell(x, z - CZ, 4);
            boolean joint = f[2] < 0.5;
            Block block = tongue && d > RIM ? Math.abs(x) <= 1 ? Blocks.YELLOW_TERRACOTTA : Blocks.HONEYCOMB_BLOCK : comb(f, 5);
            if (which(POOLS, x, z) >= 0) {
               block = joint ? Blocks.WAXED_COPPER_BLOCK : Blocks.HONEY_BLOCK;
               c.set(x, -2, z, joint ? Blocks.BROWN_TERRACOTTA : Blocks.SHROOMLIGHT);
            } else if (joint && which(SINKS, x, z) >= 0) {
               // a careful hunter can see which will sink
               block = Blocks.GOLD_BLOCK;
            }
            c.set(x, -1, z, block);
            if ((d > RIM - 1.1 && !tongue || tongue && (Math.abs(x) == 5 && d > RIM - 1.1 || z == 5)) && this.bridge.near(x, z)[0] > 3.6) {
               c.set(x, 0, z, slab(Blocks.WAXED_CUT_COPPER_SLAB, false));
            }
         }
      }
      // what hangs under it, hollow
      for (int down = 1; down <= 6; down++) {
         double r = RIM - 0.35 * Math.pow(down, 1.7), inner = RIM - 0.35 * Math.pow(down + 1, 1.7) - 1.2;
         for (int x = -28; x <= 28; x++) {
            for (int z = CZ - 28; z <= 0; z++) {
               double d = Math.hypot(x, z - CZ);
               if (d <= r && d > inner && c.empty(x, -1 - down, z)) {
                  c.set(x, -1 - down, z, Sculpt.hash(x, down, z) > 0.4 ? Blocks.BROWN_TERRACOTTA : Blocks.HONEYCOMB_BLOCK);
               }
            }
         }
      }
      for (int x = -40; x <= 28; x++) {
         for (int z = CZ - 5; z <= 3; z++) {
            double d = Math.hypot(x, z - CZ), off = this.bridge.near(x, z)[0];
            if (d > RIM && d <= 37.2 && off <= 3.6) {
               c.set(x, -1, z, off <= 1.2 ? Blocks.YELLOW_TERRACOTTA : off <= 2.4 ? Blocks.WAXED_CUT_COPPER : Blocks.HONEYCOMB_BLOCK);
               if (off <= 2.2) {
                  c.set(x, -2, z, Blocks.BROWN_TERRACOTTA);
               }
               if (off > 2.9) {
                  c.set(x, 0, z, slab(Blocks.WAXED_CUT_COPPER_SLAB, false));
               }
            }
         }
      }
      // under the ropes the lake glows
      for (double[] rope : ROPES) {
         for (int x = -2; x <= 2; x++) {
            for (int z = -2; z <= 2; z++) {
               int bx = (int)Math.round(rope[0]) + x, bz = (int)Math.round(rope[1]) + z;
               if (Math.hypot(x, z) < 2.4 && !c.empty(bx, -9, bz)) {
                  c.set(bx, -9, bz, Blocks.SHROOMLIGHT);
               }
            }
         }
      }
      // the stalks' feet
      for (double[] one : LARDERS) {
         c.set((int)Math.round(one[0]), 3, (int)Math.round(one[1]), light(15));
      }
   }

   private void lanes(FloorCanvas c) {
      for (Lane lane : this.lanes) {
         for (int x = X0; x <= X1; x++) {
            for (int z = Z0; z <= Z1; z++) {
               double g = this.ground(x, z);
               if (Double.isNaN(g) || g == Math.floor(g) || lane.near(x, z)[0] > 3.6 || this.hall(x, z) != null) {
                  continue;
               }
               Block under = this.path(x, z, Sculpt.hash(x, 7, z));
               c.set(x, (int)Math.floor(g), z, slab(under == Blocks.YELLOW_TERRACOTTA ? Blocks.SMOOTH_SANDSTONE_SLAB : Blocks.WAXED_CUT_COPPER_SLAB, false));
            }
         }
      }
   }

   private void halls(FloorCanvas c) {
      int y = this.pouring.y;
      for (double[] pool : this.hallPools) {
         for (int x = -4; x <= 4; x++) {
            for (int z = -4; z <= 4; z++) {
               int bx = (int)pool[0] + x, bz = (int)pool[1] + z;
               if (six(x, z, 3.0)) {
                  c.set(bx, y - 1, bz, Blocks.HONEY_BLOCK);
                  c.set(bx, y - 2, bz, Blocks.SHROOMLIGHT);
               } else if (six(x, z, 4.1)) {
                  c.set(bx, y - 1, bz, Blocks.WAXED_COPPER_BLOCK);
               }
            }
         }
      }
      // a ring of candles round each hall's middle, and at its corners
      for (Hall hall : this.halls) {
         for (int i = 0; i < 6; i++) {
            double a = Math.PI / 3 * i;
            int x = (int)Math.round(hall.x + Math.cos(a) * (hall.r - 2.6)), z = (int)Math.round(hall.z + Math.sin(a) * (hall.r - 2.6));
            boolean way = hall.kind == POURING && i % 3 == 0;
            for (Lane lane : this.lanes) {
               way |= lane.near(x, z)[0] < 4.5;
            }
            if (!way && this.pool(x, z) < 0) {
               c.set(x, hall.y, z, hall.kind == SEALED ? Blocks.POLISHED_BLACKSTONE_BRICKS : Blocks.HONEYCOMB_BLOCK);
               c.set(x, hall.y + 1, z, candles(hall.kind == SEALED ? Blocks.BROWN_CANDLE : Blocks.YELLOW_CANDLE, 2 + i % 3));
            }
         }
      }
   }

   /** The pool of the Pouring Hall a place lies in, or -1. */
   int pool(double x, double z) {
      for (int i = 0; i < this.hallPools.length; i++) {
         if (six(x - this.hallPools[i][0], z - this.hallPools[i][1], 4.2)) {
            return i;
         }
      }
      return -1;
   }

   /** Five candle makers' stalls: their middles. */
   static final int[][] STALLS = {{-9, 19}, {-9, 30}, {-9, 41}, {9, 36}, {8, 44}};

   private void street(FloorCanvas c) {
      for (int x = -11; x <= 11; x++) {
         for (int z = 14; z <= 47; z++) {
            if (Math.abs(x) > (z > 43 ? 9 : 11)) {
               continue;
            }
            double[] f = cell(x, z, 4);
            c.set(x, -1, z, Math.abs(x) <= 1 ? Blocks.YELLOW_TERRACOTTA : comb(f, 9));
            if (z == 14 && Math.abs(x) <= 11) {
               c.set(x, 0, z, slab(Blocks.WAXED_CUT_COPPER_SLAB, false));
            }
         }
      }
      for (int i = 0; i < STALLS.length; i++) {
         int side = STALLS[i][0] < 0 ? -1 : 1, x0 = side < 0 ? STALLS[i][0] - 1 : STALLS[i][0] - 2, z0 = STALLS[i][1] - 2;
         int front = side < 0 ? x0 + 3 : x0;
         for (int x = x0; x <= x0 + 3; x++) {
            for (int z = z0; z <= z0 + 3; z++) {
               boolean post = (x == x0 || x == x0 + 3) && (z == z0 || z == z0 + 3);
               if (post) {
                  c.fill(x, 0, z, x, 2, z, Blocks.STRIPPED_SPRUCE_LOG);
               } else if (x == front) {
                  c.set(x, 0, z, Blocks.HONEYCOMB_BLOCK);
                  c.set(x, 1, z, candles(z % 2 == 0 ? Blocks.YELLOW_CANDLE : Blocks.ORANGE_CANDLE, 2 + (z + i) % 3));
               }
               boolean edge = x == front;
               c.set(x, 3, z, edge ? Blocks.WAXED_CUT_COPPER_STAIRS.defaultBlockState().setValue(StairBlock.FACING, side < 0 ? Direction.WEST : Direction.EAST) : Blocks.WAXED_CUT_COPPER.defaultBlockState());
            }
         }
         int back = side < 0 ? x0 : x0 + 3;
         c.set(back, 0, z0 + 1, Blocks.HONEYCOMB_BLOCK);
         c.set(back, 1, z0 + 1, candles(Blocks.WHITE_CANDLE, 4));
      }
   }

   private void doorstep(FloorCanvas c) {
      for (int x = -9; x <= 9; x++) {
         if (this.arrangement == 0) {
            c.set(x, 0, 48, slab(Blocks.WAXED_CUT_COPPER_SLAB, false));
            if (Math.abs(x) % 4 == 0) {
               c.set(x, 0, 48, Blocks.HONEYCOMB_BLOCK);
               c.set(x, 1, 48, candles(Blocks.YELLOW_CANDLE, 3));
            }
         }
      }
      for (int x = -8; x <= 8; x++) {
         for (int z = 48; z <= 64; z++) {
            if (six(x, z - 56, 8.4)) {
               double[] f = cell(x, z - 56, 3);
               if (Math.hypot(x, z - 56) < 6.5) {
                  c.set(x, -1, z, comb(f, 21));
               }
            }
         }
      }
   }

   private void lights(FloorCanvas c, byte[] air) {
      for (int x = X0 + 2; x <= X1; x += 6) {
         for (int z = Z0 + 3; z <= Z1; z += 6) {
            double g = this.ground(x, z);
            if (Double.isNaN(g)) {
               continue;
            }
            Hall hall = this.hall(x, z);
            int y = (int)Math.floor(g) + 4;
            if (air[at(x, y, z)] != 0 && c.empty(x, y, z)) {
               c.set(x, y, z, light(hall != null && hall.kind == SEALED ? 8 : 12));
            }
            if (hall != null && hall.kind != SEALED && air[at(x, y + 8, z)] != 0 && c.empty(x, y + 8, z)) {
               c.set(x, y + 8, z, light(11));
            }
         }
      }
      // the Court is lit high up as well: its rims are drawn, and drawn things take the light of the air
      for (int y = 12; y <= 60; y += 8) {
         double r = wide(y) - 4;
         for (int i = 0; i < 16; i++) {
            double a = Math.PI * 2 * (i + (y / 8 & 1) * 0.5) / 16;
            int x = (int)Math.round(Math.cos(a) * r), z = (int)Math.round(CZ + Math.sin(a) * r);
            if (c.empty(x, y, z)) {
               c.set(x, y, z, light(10));
            }
         }
      }
      for (int z = 12; z <= 44; z += 8) {
         for (int y = 6; y <= 38; y += 8) {
            for (int s = -1; s <= 1; s += 2) {
               if (c.empty(s * 6, y, z)) {
                  c.set(s * 6, y, z, light(10));
               }
            }
         }
      }
   }
}
