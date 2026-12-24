package com.sololeveling;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The ice of floor 12 (docs/floors/12-frozen-reservoir.md, "How the ice is laid", "How it cracks, breaks and heals"). The
 * upper half says what every cell of the lake and its shore is, and is the same for the blocks, the creatures' way and the
 * drawn cracks. The lower half is one fight's ice: which panes are cracked, going, open or scarred.
 */
public final class Floor12Ice {
   static final int R = 80, WIDE = R * 2 + 1;
   /** The height of feet on the ice, in the world. */
   public static final int WORLD_Y = Halls.Y;
   /** What a cell is. LAND is the Landing: hunters only. */
   static final byte ROCK = 0, QUAY = 1, STEP = 2, WHITE = 3, BLACK = 4, CUT = 5, SOLID = 6, DECK = 7, LAND = 8;
   static final byte[] KIND = new byte[WIDE * WIDE];
   /** The pane a cell belongs to, or -1. */
   static final short[] PANE = new short[WIDE * WIDE];
   /** Nothing solid in any of the nine cells round it: a creature can stand in its middle. */
   private static final boolean[] ROOM = new boolean[WIDE * WIDE];

   /** The white ridges, as the drawing has them. */
   static final double[][][] RIDGES = {{{-4, 58}, {-10, 40}, {-24, 28}, {-34, 16}}, {{-34, 16}, {-20, 4}, {-2, 2}, {16, 8}, {36, 20}}, {{36, 20}, {22, 36}, {6, 44}, {-8, 46}}, {{36, 20}, {67, 22}},
      {{-34, 16}, {-67, 14}}, {{-2, 2}, {-10, -14}, {-28, -24}, {-63, -28}}, {{16, 8}, {24, -8}, {20, -26}, {0, -32}, {-14, -27}, {-20, -19}}, {{24, -8}, {48, -14}, {67, -14}}, {{0, -32}, {-2, -60}},
      {{20, -26}, {46, -52}}, {{-28, -24}, {-32, -56}}};
   /** Lamps on poles where ridges meet, a step off the way. */
   static final double[][] POLES = {{0.6, 5.2}, {17.5, 4.4}, {27.6, -10.6}, {23.6, -27}, {-3.4, -34.6}, {-30.6, -20.8}, {-22.6, -16.4}, {-10.6, 48.6}, {29.4, 14.2}};
   /** Low heaps of broken ice: middle, and which way they lie. */
   static final List<double[]> HEAPS = new ArrayList<>();
   private static final java.util.Set<Integer> HEAPED = new java.util.HashSet<>();
   static final int STAIR_X = -34, STAIR_Z = 16;
   static final double BARGE_X = 38, BARGE_Z = 21, BARGE_COS = Math.cos(Math.toRadians(12)), BARGE_SIN = Math.sin(Math.toRadians(12));

   /** The panes: their cells (as indexes), middles, sides on the outside {x, z, nx, nz}, neighbours, how deep the middle lies. */
   static final int PANES;
   static final int[][] CELLS, NEXT;
   static final int[][][] SIDES;
   static final int[] MID_X, MID_Z, DEEP;
   static final boolean[] BREAKS;
   /** The most cells and sides a pane that breaks may have: the drawn one has as many parts. */
   public static final int MOST_CELLS = 52, MOST_SIDES = 36;

   static {
      paint();
      heaps();
      for (int z = -R + 1; z < R; z++) {
         for (int x = -R + 1; x < R; x++) {
            boolean free = true;
            for (int i = 0; i < 9 && free; i++) {
               byte k = KIND[at(x + i % 3 - 1, z + i / 3 - 1)];
               free = k != ROCK && k != SOLID && k != DECK && k != LAND;
            }
            ROOM[at(x, z)] = free;
         }
      }
      Arrays.fill(PANE, (short)-1);
      List<int[]> panes = panes();
      PANES = panes.size();
      CELLS = panes.toArray(int[][]::new);
      NEXT = new int[PANES][];
      SIDES = new int[PANES][][];
      MID_X = new int[PANES];
      MID_Z = new int[PANES];
      DEEP = new int[PANES];
      BREAKS = new boolean[PANES];
      for (int p = 0; p < PANES; p++) {
         measure(p);
      }
   }

   static int at(int x, int z) {
      return (z + R) * WIDE + x + R;
   }

   static byte kind(int x, int z) {
      return Math.abs(x) > R || Math.abs(z) > R ? ROCK : KIND[at(x, z)];
   }

   static byte kind(double x, double z) {
      return kind((int)Math.round(x), (int)Math.round(z));
   }

   static int pane(double x, double z) {
      int cx = (int)Math.round(x), cz = (int)Math.round(z);
      return Math.abs(cx) > R || Math.abs(cz) > R ? -1 : PANE[at(cx, cz)];
   }

   static boolean lake(double x, double z) {
      return x * x / (66.0 * 66) + (z + 2) * (z + 2) / (58.0 * 58) <= 1.0;
   }

   /** Inside the great hall: 0 in its middle, 1 at the wall. */
   static double round(double x, double z) {
      return Math.hypot(x / 74.0, (z + 2) / 66.0);
   }

   /** The height of the ground over the ice. */
   static double ground(double x, double z) {
      byte k = kind(x, z);
      return k == QUAY || k == LAND || k == DECK ? 1.0 : k == STEP ? 0.5 : 0.0;
   }

   /** The front of the frozen fall at this height. */
   static double front(double x, double y) {
      double up = Math.clamp(y / 30.0, 0, 1), half = half(y), side = Math.min(1, Math.abs(x) / half);
      return -65 + 11 * Math.pow(1 - up, 2.6) - 5 * Math.pow(side, 4) * (1 - up * 0.6) + 0.9 * fold(x, y);
   }

   static double half(double y) {
      double up = 1 - Math.clamp(y / 30.0, 0, 1);
      return 15.6 + 3.2 * up * up;
   }

   /** The fall's folds: up to 1 on their backs, down to -1 between them. */
   static double fold(double x, double y) {
      return (Math.sin(x * 0.92 + 0.6) + 0.6 * Math.sin(x * 2.1 + y * 0.05)) / 1.6;
   }

   /** Along and across the barge, its bow at +9. */
   static double along(double x, double z) {
      return (x - BARGE_X) * BARGE_COS + (z - BARGE_Z) * BARGE_SIN;
   }

   static double across(double x, double z) {
      return -(x - BARGE_X) * BARGE_SIN + (z - BARGE_Z) * BARGE_COS;
   }

   static double toLine(double x, double z, double[] a, double[] b) {
      double dx = b[0] - a[0], dz = b[1] - a[1], t = Math.clamp(((x - a[0]) * dx + (z - a[1]) * dz) / (dx * dx + dz * dz), 0, 1);
      return Math.hypot(x - a[0] - dx * t, z - a[1] - dz * t);
   }

   private static double toRidge(double x, double z) {
      double best = 1e9;
      for (double[][] ridge : RIDGES) {
         for (int i = 1; i < ridge.length; i++) {
            best = Math.min(best, toLine(x, z, ridge[i - 1], ridge[i]));
         }
      }
      return best;
   }

   private static void paint() {
      for (int z = -R; z <= R; z++) {
         for (int x = -R; x <= R; x++) {
            byte k = ROCK;
            if (lake(x, z)) {
               k = BLACK;
            } else if (round(x, z) <= 1) {
               k = QUAY;
            } else if (Math.abs(x) <= 12 && z > 50 && z <= 77) {
               k = LAND;
            }
            KIND[at(x, z)] = k;
         }
      }
      for (int z = -R + 1; z < R; z++) {
         for (int x = -R + 1; x < R; x++) {
            if (KIND[at(x, z)] == QUAY) {
               for (int i = 0; i < 9; i++) {
                  if (lake(x + i % 3 - 1, z + i / 3 - 1)) {
                     KIND[at(x, z)] = STEP;
                  }
               }
            }
         }
      }
      for (int z = -R + 1; z < R; z++) {
         for (int x = -R + 1; x < R; x++) {
            int c = at(x, z);
            boolean ice = KIND[c] == BLACK;
            int stair = Math.max(Math.abs(x - STAIR_X), Math.abs(z - STAIR_Z));
            double u = along(x, z), v = Math.abs(across(x, z)), hull = u > 5 ? 3.1 * Math.max(0, 9.4 - u) / 4.4 : 3.1;
            boolean fall = z < -40 && Math.abs(x) <= half(0) && z <= front(x, 0);
            if (fall && KIND[c] != ROCK) {
               KIND[c] = SOLID;
            } else if (ice && stair <= 4) {
               KIND[c] = SOLID;
            } else if (ice && u >= -9.2 && u <= 9.4 && v <= hull) {
               KIND[c] = v <= 1.6 && u < 6.4 || across(x, z) > 0 && u > 2.4 && u < 4.8 ? DECK : SOLID;
            } else if (ice && (u < -9.2 && u >= -10.3 && v <= 1.6 || across(x, z) > 3.1 && across(x, z) < 4.2 && u > 2.4 && u < 4.8)) {
               KIND[c] = STEP;
            } else if (ice && (stair <= 7 || u > -13 && u < 12.5 && v < 6 || toRidge(x, z) <= 2.5 || z < -40 && Math.abs(x) <= half(0) + 5 && z <= front(Math.clamp(x, -half(0), half(0)), 0) + 4.4)) {
               KIND[c] = WHITE;
            } else if (ice && x >= 30 && x <= 52 && z >= -35 && z <= -19) {
               KIND[c] = CUT;
            }
         }
      }
      for (int k = 0; k < 16; k++) {
         double[] p = pier(k);
         if (p != null) {
            fill((int)Math.round(p[0]), (int)Math.round(p[1]), 1);
         }
      }
      fill(69, -25, 1);
   }

   /** Where a pier stands, or null where the sluice takes its place. */
   static double[] pier(int k) {
      double a = Math.PI * 2 * (k + 0.5) / 16, x = Math.cos(a) * 72.4, z = Math.sin(a) * 64.4 - 2;
      return z < 0 && Math.abs(x) < 20 ? null : new double[] {x, z, a};
   }

   private static void fill(int x, int z, int r) {
      for (int i = -r; i <= r; i++) {
         for (int j = -r; j <= r; j++) {
            if (KIND[at(x + i, z + j)] != ROCK) {
               KIND[at(x + i, z + j)] = SOLID;
            }
         }
      }
   }

   private static void heaps() {
      int n = 0;
      for (double[][] ridge : RIDGES) {
         for (int i = 1; i < ridge.length; i++) {
            double[] a = ridge[i - 1], b = ridge[i];
            double l = Math.hypot(b[0] - a[0], b[1] - a[1]), dx = (b[0] - a[0]) / l, dz = (b[1] - a[1]) / l;
            for (double t = 8.5; t < l - 7; t += 15) {
               int side = (n++ & 1) * 2 - 1;
               double x = a[0] + dx * t - dz * 2 * side, z = a[1] + dz * t + dx * 2 * side;
               boolean free = Math.hypot(x - 24, z + 8) > 7 && Math.hypot(x + 36, z + 26) > 7 && Math.hypot(x, z - 40) > 9;
               for (int k = -1; k <= 1; k++) {
                  free &= kind(x + dx * k, z + dz * k) == WHITE;
               }
               for (double[] pole : POLES) {
                  free &= Math.hypot(x - pole[0], z - pole[1]) > 3;
               }
               if (free) {
                  HEAPS.add(new double[] {x, z, dx, dz});
                  for (int k = -1; k <= 1; k++) {
                     KIND[at((int)Math.round(x + dx * k), (int)Math.round(z + dz * k))] = SOLID;
                     HEAPED.add(at((int)Math.round(x + dx * k), (int)Math.round(z + dz * k)));
                  }
               }
            }
         }
      }
   }

   /** The black cells shared out by nearest point, each piece that hangs together a pane of its own. */
   private static List<int[]> panes() {
      int[] point = new int[WIDE * WIDE];
      Arrays.fill(point, -1);
      for (int z = -R; z <= R; z++) {
         for (int x = -R; x <= R; x++) {
            if (KIND[at(x, z)] != BLACK) {
               continue;
            }
            double best = 1e9;
            int gx = Math.floorDiv(x, 6), gz = Math.floorDiv(z, 6);
            for (int i = gx - 1; i <= gx + 2; i++) {
               for (int j = gz - 1; j <= gz + 2; j++) {
                  double px = i * 6 + 3.6 * (Sculpt.hash(i, j, 121) - 0.5), pz = j * 6 + 3.6 * (Sculpt.hash(i, j, 122) - 0.5), d = Math.hypot(x - px, z - pz);
                  if (d < best) {
                     best = d;
                     point[at(x, z)] = (i + 40) * 100 + j + 40;
                  }
               }
            }
         }
      }
      List<int[]> all = new ArrayList<>();
      int[] queue = new int[WIDE * WIDE], sides = {1, -1, WIDE, -WIDE};
      for (int c = 0; c < point.length; c++) {
         if (point[c] < 0 || PANE[c] >= 0) {
            continue;
         }
         int head = 0, tail = 0;
         queue[tail++] = c;
         PANE[c] = (short)all.size();
         while (head < tail) {
            int q = queue[head++];
            for (int s : sides) {
               if (point[q + s] == point[c] && PANE[q + s] < 0) {
                  PANE[q + s] = (short)all.size();
                  queue[tail++] = q + s;
               }
            }
         }
         all.add(Arrays.copyOf(queue, tail));
      }
      return all;
   }

   private static void measure(int p) {
      List<int[]> sides = new ArrayList<>();
      java.util.TreeSet<Integer> next = new java.util.TreeSet<>();
      double mx = 0, mz = 0;
      boolean held = false;
      for (int c : CELLS[p]) {
         int x = c % WIDE - R, z = c / WIDE - R;
         mx += x / (double)CELLS[p].length;
         mz += z / (double)CELLS[p].length;
         for (int i = 0; i < 9; i++) {
            int dx = i % 3 - 1, dz = i / 3 - 1, o = at(x + dx, z + dz);
            if (PANE[o] >= 0 && PANE[o] != p) {
               next.add((int)PANE[o]);
            }
            held |= KIND[o] == SOLID && !HEAPED.contains(o) || KIND[o] == DECK;
            if ((dx == 0) != (dz == 0) && PANE[o] != p) {
               sides.add(new int[] {x, z, dx, dz});
            }
         }
      }
      NEXT[p] = next.stream().mapToInt(i -> i).toArray();
      SIDES[p] = sides.toArray(int[][]::new);
      double best = -1e9;
      for (int c : CELLS[p]) {
         int x = c % WIDE - R, z = c / WIDE - R, deep = depth(p, x, z);
         double score = deep * 10 - Math.hypot(x - mx, z - mz);
         if (score > best) {
            best = score;
            MID_X[p] = x;
            MID_Z[p] = z;
            DEEP[p] = deep;
         }
      }
      BREAKS[p] = !held && CELLS[p].length >= 12 && CELLS[p].length <= MOST_CELLS && sides.size() <= MOST_SIDES;
   }

   /** Rings of cells between this one and the pane's edge: 0 on the edge. */
   private static int depth(int p, int x, int z) {
      for (int r = 1; r < 8; r++) {
         for (int i = -r; i <= r; i++) {
            if (pane(x + i, z - r) != p || pane(x + i, z + r) != p || pane(x - r, z + i) != p || pane(x + r, z + i) != p) {
               return r - 1;
            }
         }
      }
      return 7;
   }

   /** The pane that breaks nearest to a place. */
   static int nearestPane(double x, double z) {
      int best = 0;
      double least = 1e9;
      for (int p = 0; p < PANES; p++) {
         double d = Math.hypot(MID_X[p] - x, MID_Z[p] - z);
         if (BREAKS[p] && d < least) {
            least = d;
            best = p;
         }
      }
      return best;
   }

   // the floor's drawn things are the client's too: what they need, for its art
   public static int[][] sides(int pane) {
      return SIDES[Math.clamp(pane, 0, PANES - 1)];
   }

   public static int[] cells(int pane) {
      return CELLS[Math.clamp(pane, 0, PANES - 1)];
   }

   public static int cellX(int cell) {
      return cell % WIDE - R;
   }

   public static int cellZ(int cell) {
      return cell / WIDE - R;
   }

   public static int midX(int pane) {
      return MID_X[Math.clamp(pane, 0, PANES - 1)];
   }

   public static int midZ(int pane) {
      return MID_Z[Math.clamp(pane, 0, PANES - 1)];
   }

   // ================================================================ one fight's ice

   /** The steps of a pane; a drawn pane's state is {@code pane * 8 + step}. */
   public static final int SOUND = 0, CRACKED = 1, GOING = 2, OPEN = 3, HEALING = 4, SCAR = 5, CLOSING = 6;
   static final int GOES = 30, STAYS_OPEN = 300, STAYS_CRACKED = 240, HEALS = 24, MOST_OPEN = 6, MOST_CRACKED = 8;
   private static final int LAY = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SUPPRESS_DROPS;

   private final FloorStage stage;
   private final byte[] step = new byte[PANES];
   private final int[] left = new int[PANES];
   private final boolean[] kept = new boolean[PANES];
   private final FloorProp[] drawn = new FloorProp[PANES];
   /** Counts every change of what can be walked on. */
   private int version;
   private int clearing = -1;

   Floor12Ice(FloorStage stage) {
      this.stage = stage;
      BlockState black = FloorBlocks.BLACK_ICE.get().defaultBlockState();
      for (int[] cells : CELLS) {
         for (int c : cells) {
            BlockPos pos = this.pos(c);
            if (stage.level.getBlockState(pos) != black) {
               stage.level.setBlock(pos, black, LAY);
            }
         }
      }
   }

   private BlockPos pos(int cell) {
      return this.stage.middle.offset(cell % WIDE - R, -1, cell / WIDE - R);
   }

   int step(int p) {
      return p < 0 ? SOUND : this.step[p];
   }

   /** Holes, and what will be one in a moment. */
   private int count(boolean open) {
      int n = 0;
      for (byte s : this.step) {
         n += open ? s == OPEN || s == GOING ? 1 : 0 : s == CRACKED ? 1 : 0;
      }
      return n;
   }

   private void draw(int p, int to) {
      this.step[p] = (byte)to;
      FloorProp prop = this.drawn[p];
      if (prop == null || prop.isRemoved()) {
         prop = this.drawn[p] = this.stage.prop("pane", MID_X[p], 0, MID_Z[p], 0, p * 8 + to);
      }
      prop.state(p * 8 + to);
   }

   private void undraw(int p, int ticks) {
      if (this.drawn[p] != null) {
         this.drawn[p].passing(ticks);
         this.drawn[p] = null;
      }
   }

   private void sound(int p, net.minecraft.sounds.SoundEvent sound, float volume, float pitch) {
      this.stage.sound(sound, MID_X[p], 0, MID_Z[p], volume, pitch);
   }

   /** A white star in it. Struck again it goes. */
   boolean crack(int p) {
      if (p < 0 || !BREAKS[p] || this.clearing >= 0) {
         return false;
      }
      if (this.step[p] == CRACKED) {
         this.left[p] = STAYS_CRACKED;
         return true;
      }
      if (this.step[p] != SOUND || this.count(false) >= MOST_CRACKED) {
         return false;
      }
      this.draw(p, CRACKED);
      this.left[p] = STAYS_CRACKED;
      this.sound(p, SoundEvents.GLASS_HIT, 2.0F, 0.5F);
      this.sound(p, SoundEvents.CHAIN_HIT, 2.0F, 0.5F);
      return true;
   }

   /** Cracks a sound pane, sends a cracked one. */
   void strike(int p) {
      if (this.step(p) == CRACKED) {
         this.go(p, false);
      } else {
         this.crack(p);
      }
   }

   boolean canGo(int p, boolean first) {
      if (p < 0 || !BREAKS[p] || this.clearing >= 0 || this.step[p] != SOUND && this.step[p] != CRACKED || this.count(true) >= MOST_OPEN + (first ? 2 : 0)) {
         return false;
      }
      for (int n : NEXT[p]) {
         if (this.step[n] == GOING || this.step[n] == OPEN || this.step[n] == HEALING || !first && this.kept[n]) {
            return false;
         }
      }
      return true;
   }

   /** Its edge turns orange, and thirty ticks later it breaks. What may not go yet stays cracked. */
   boolean go(int p, boolean first) {
      if (!this.canGo(p, first)) {
         this.crack(p);
         return false;
      }
      this.draw(p, GOING);
      this.left[p] = GOES;
      this.version++;
      return true;
   }

   private void open(int p) {
      this.draw(p, OPEN);
      this.left[p] = STAYS_OPEN;
      this.version++;
      for (int c : CELLS[p]) {
         this.stage.level.setBlock(this.pos(c), Blocks.AIR.defaultBlockState(), LAY);
      }
      var at = this.stage.world(MID_X[p], 0.1, MID_Z[p]);
      this.stage.level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, FloorBlocks.PALE_ICE.get().defaultBlockState()), at.x, at.y, at.z, 40, 1.8, 0.1, 1.8, 0.2);
      this.stage.level.sendParticles(ParticleTypes.SPLASH, at.x, at.y, at.z, 24, 1.6, 0.1, 1.6, 0.2);
      this.sound(p, SoundEvents.GLASS_BREAK, 2.4F, 0.5F);
      this.sound(p, SoundEvents.GLASS_BREAK, 2.0F, 0.8F);
      this.sound(p, SoundEvents.GENERIC_SPLASH, 1.6F, 0.6F);
   }

   /** Keeps its neighbours whole, and a hole open, for the one who needs it. */
   void keep(int p, boolean on) {
      if (p >= 0) {
         this.kept[p] = on;
         if (!on && this.step[p] == OPEN) {
            this.left[p] = Math.min(this.left[p], 40);
         }
      }
   }

   /** A scar goes black and clear again. */
   void clear(int p) {
      if (p >= 0 && (this.step[p] == SCAR || this.step[p] == HEALING)) {
         this.lay(p, FloorBlocks.BLACK_ICE.get().defaultBlockState(), 0);
         this.step[p] = SOUND;
         this.undraw(p, 1);
         this.version++;
         this.sound(p, SoundEvents.FIRE_EXTINGUISH, 1.0F, 0.6F);
      }
   }

   /** The hole she left: black and clear at once, no scar. */
   void closeClear(int p) {
      if (p >= 0 && this.step[p] != SOUND) {
         this.lay(p, FloorBlocks.BLACK_ICE.get().defaultBlockState(), 0);
         this.kept[p] = false;
         this.draw(p, CLOSING);
         this.undraw(p, 30);
         this.step[p] = SOUND;
         this.version++;
      }
   }

   private void lay(int p, BlockState state, int deep) {
      for (int c : CELLS[p]) {
         if (deep <= 0 || depth(p, cellX(c), cellZ(c)) < deep) {
            BlockPos pos = this.pos(c);
            if (this.stage.level.getBlockState(pos) != state) {
               this.stage.level.setBlock(pos, state, LAY);
            }
         }
      }
   }

   /** The fight is won: from the middle outwards all of it is black and whole again. */
   void clearAll() {
      this.clearing = 0;
   }

   /** All cracks close: she is coming, and it is to be silent. */
   void hush() {
      for (int p = 0; p < PANES; p++) {
         if (this.step[p] == CRACKED) {
            this.left[p] = 1;
         }
      }
   }

   private boolean someoneIn(int p) {
      for (ServerPlayer player : this.stage.everyone()) {
         double y = this.stage.y(player.getY());
         if (y < 0.4 && y > -9 && pane(this.stage.x(player.getX()), this.stage.z(player.getZ())) == p) {
            return true;
         }
      }
      return Floor12Mob.under(this.stage, p);
   }

   void tick() {
      if (this.clearing >= 0) {
         this.clearing++;
         for (int p = 0; p < PANES && this.clearing <= 130; p++) {
            if (this.step[p] != SOUND && Math.hypot(MID_X[p], MID_Z[p] + 12) < this.clearing * 0.75) {
               this.closeClear(p);
            }
         }
         return;
      }
      for (int p = 0; p < PANES; p++) {
         switch (this.step[p]) {
            case CRACKED -> {
               if (--this.left[p] <= 0) {
                  this.draw(p, CLOSING);
                  this.undraw(p, 20);
                  this.step[p] = SOUND;
               }
            }
            case GOING -> {
               if (this.left[p] % 3 == 0) {
                  this.sound(p, SoundEvents.GLASS_STEP, 1.6F, 0.8F + 0.8F * (GOES - this.left[p]) / GOES);
               }
               if (--this.left[p] <= 0) {
                  this.open(p);
               }
            }
            case OPEN -> {
               if (this.left[p] > 0) {
                  this.left[p]--;
               }
               if (this.left[p] <= 0 && !this.kept[p] && !this.someoneIn(p)) {
                  this.draw(p, HEALING);
                  this.left[p] = 0;
                  this.sound(p, SoundEvents.POWDER_SNOW_PLACE, 1.6F, 0.6F);
               }
            }
            case HEALING -> {
               if (++this.left[p] % 5 == 0) {
                  this.lay(p, FloorBlocks.PALE_ICE.get().defaultBlockState(), this.left[p] / 5);
               }
               if (this.left[p] >= HEALS) {
                  this.lay(p, FloorBlocks.PALE_ICE.get().defaultBlockState(), 0);
                  this.step[p] = SCAR;
                  this.undraw(p, 2);
                  this.version++;
               }
            }
            default -> {
            }
         }
      }
   }

   // ---------------------------------------------------------------- the way over it

   /** ANY keeps out of holes; SURE to what holds; DEAF as ANY, but does not mind the orange. */
   static final int ANY = 0, SURE = 1, DEAF = 2;

   private boolean may(int c, int how) {
      if (!ROOM[c]) {
         return false;
      }
      int p = PANE[c];
      if (p < 0) {
         return true;
      }
      byte s = this.step[p];
      return s == SCAR || s != OPEN && s != HEALING && how != SURE && (s != GOING || how == DEAF);
   }

   boolean may(double x, double z, int how) {
      int cx = (int)Math.round(x), cz = (int)Math.round(z);
      return Math.abs(cx) < R && Math.abs(cz) < R && this.may(at(cx, cz), how);
   }

   /** How far every cell is from one hunter. Worked out again when they have moved or the ice has changed. */
   private static final class Field {
      int x = 999, z = 999, version;
      long when;
      final short[] far = new short[WIDE * WIDE];
   }

   private final Map<UUID, Field[]> fields = new HashMap<>();
   private final int[] queue = new int[WIDE * WIDE];
   private static final int[] ROUND = {1, -1, WIDE, -WIDE, WIDE + 1, WIDE - 1, -WIDE + 1, -WIDE - 1};

   short[] field(ServerPlayer hunter, int how) {
      Field[] mine = this.fields.computeIfAbsent(hunter.getUUID(), k -> new Field[3]);
      Field f = mine[how] == null ? mine[how] = new Field() : mine[how];
      long now = this.stage.age;
      int cx = Math.clamp((int)Math.round(this.stage.x(hunter.getX())), 1 - R, R - 1), cz = Math.clamp((int)Math.round(this.stage.z(hunter.getZ())), 1 - R, R - 1);
      if (f.x == 999 || f.version != this.version || now - f.when >= 10 && (cx != f.x || cz != f.z)) {
         f.x = cx;
         f.z = cz;
         f.when = now;
         f.version = this.version;
         this.spread(f.far, cx, cz, how);
      }
      return f.far;
   }

   private void spread(short[] far, int cx, int cz, int how) {
      Arrays.fill(far, Short.MAX_VALUE);
      int head = 0, tail = 0;
      for (int r = 0; r <= 40 && tail == 0; r++) {
         for (int z = Math.max(1 - R, cz - r); z <= Math.min(R - 1, cz + r); z++) {
            for (int x = Math.max(1 - R, cx - r); x <= Math.min(R - 1, cx + r); x++) {
               if (Math.max(Math.abs(x - cx), Math.abs(z - cz)) == r && this.may(at(x, z), how)) {
                  far[at(x, z)] = (short)r;
                  this.queue[tail++] = at(x, z);
               }
            }
         }
      }
      while (head < tail) {
         int c = this.queue[head++];
         for (int i = 0; i < 8; i++) {
            int n = c + ROUND[i];
            if (far[n] != Short.MAX_VALUE || !this.may(n, how)) {
               continue;
            }
            int row = ROUND[i] > 0 ? WIDE : -WIDE;
            if (i > 3 && !(this.may(c + row, how) && this.may(c + ROUND[i] - row, how))) {
               continue; // not round a corner
            }
            far[n] = (short)(far[c] + 1);
            this.queue[tail++] = n;
         }
      }
   }

   /** The next place to make for: a few cells down the field, as far as the way there is straight. Null if there is none. */
   double[] next(short[] far, double x, double z, int how) {
      int cx = Math.clamp((int)Math.round(x), 1 - R, R - 1), cz = Math.clamp((int)Math.round(z), 1 - R, R - 1);
      if (far[at(cx, cz)] == Short.MAX_VALUE) {
         return this.nearest(x, z, 24, how);
      }
      int best = at(cx, cz);
      for (int i = 0; i < 4; i++) {
         int from = best;
         for (int side : ROUND) {
            if (far[from + side] < far[best]) {
               best = from + side;
            }
         }
         if (best == from) {
            break;
         }
         if (i > 0 && !this.straight(x, z, cellX(best), cellZ(best), how)) {
            best = from;
            break;
         }
      }
      return new double[] {cellX(best), cellZ(best)};
   }

   boolean straight(double x, double z, double tx, double tz, int how) {
      double d = Math.hypot(tx - x, tz - z);
      for (double t = 0.4; t < d; t += 0.4) {
         if (!this.may(x + (tx - x) * t / d, z + (tz - z) * t / d, how)) {
            return false;
         }
      }
      return true;
   }

   /** The nearest cell a creature can stand in. */
   double[] nearest(double x, double z, int reach, int how) {
      double[] best = null;
      double least = 1e9;
      int cx = (int)Math.round(x), cz = (int)Math.round(z);
      for (int j = Math.max(1 - R, cz - reach); j <= Math.min(R - 1, cz + reach); j++) {
         for (int i = Math.max(1 - R, cx - reach); i <= Math.min(R - 1, cx + reach); i++) {
            double d = Math.hypot(i - x, j - z);
            if (d < least && this.may(at(i, j), how)) {
               least = d;
               best = new double[] {i, j};
            }
         }
      }
      return best;
   }
}
