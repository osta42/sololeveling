package com.hollowcrown;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;

/**
 * The Greywaste: the broken arch, what is left of a vaulted gallery that ran east and west (docs/overhaul/outer/ash-arch.md).
 * The south row still stands: two arches 40 high with a piece of the upper windows, a span missing, one pier alone. Of the
 * north row there are stumps. Everything is first drawn whole (`whole`), then broken stone by stone (`stands`): the walls
 * are pale facing over a dark core, so each break shows dark by itself.
 */
final class WasteArch {
   /** The two rows' middles (dz) and the piers' middles (dx). */
   private static final int SOUTH = 14, NORTH = -14;
   private static final int[] PIER = {-34, -9, 16, 41};
   /** Heights over the base: where the arches spring, the floor of the walk on top. */
   private static final int SPRING = 27, WALK = 42;
   /** The pier with the stair in it. */
   private static final int STAIR = PIER[1];

   private static final BlockState CALCITE = Blocks.CALCITE.defaultBlockState(), DRESSED = Blocks.POLISHED_DIORITE.defaultBlockState();
   private static final BlockState WALL = Blocks.DIORITE.defaultBlockState(), SMOOTH = Blocks.SMOOTH_QUARTZ.defaultBlockState(), STAINED = Blocks.ANDESITE.defaultBlockState();
   private static final BlockState CORE = Blocks.COBBLED_DEEPSLATE.defaultBlockState(), CORE_2 = Blocks.TUFF.defaultBlockState(), CORE_3 = Blocks.DEEPSLATE.defaultBlockState();
   private static final BlockState ASH = Blocks.LIGHT_GRAY_CONCRETE_POWDER.defaultBlockState();

   private final WastePiece p;
   /** The level the piers were built from. */
   private final int base;
   private final Set<Long> stone = new HashSet<>();

   private WasteArch(WastePiece p) {
      this.p = p;
      int sum = 0;
      for (int x : PIER) {
         sum += p.ground(x, SOUTH) + p.ground(x, NORTH);
      }
      this.base = Math.round(sum / 8F);
   }

   static void build(WastePiece p) {
      WasteArch a = new WasteArch(p);
      a.drifts();
      a.paving();
      a.row(SOUTH);
      a.row(NORTH);
      a.ribs();
      a.settle();
      a.fallen();
      a.stair();
      a.ledge();
      a.lieAsh();
   }

   // ---- the ash ----

   /** How high the wind has heaped the ash here, over the land's own height. It is 0 at the edge of the piece. */
   private static double heap(int x, int z) {
      // the great drift that has drowned the west bay: a long back to the west, a steeper hollowed front to the east
      double crest = -22 + 0.004 * (z - 8) * (z - 8) + 2.5 * Terrain.noise(z / 17.0, 3.3, 7100), u = x - crest;
      double h = 14 * slope(u < 0 ? -u / 25 : u / 20) * (z > 8 ? 1 - Terrain.smooth(15, 47, z) : 1 - Terrain.smooth(8, 47, -z));
      // a small one behind the wind of every pier, and a tail on its other side
      for (int c : PIER) {
         for (int row : new int[] {SOUTH, NORTH}) {
            double du = x - (c - 6), dz = z - row;
            h = Math.max(h, (row == SOUTH ? 3.6 : 4.4) * hump(Math.hypot(du / (du < 0 ? 12 : 8), dz / 10)));
         }
      }
      // ash that has run up on the fallen stones of the missing span
      h = Math.max(h, 2.6 * hump(Math.hypot((x - 25) / 13.0, (z - 25) / 11.0)));
      double edge = Math.min(46 - Math.abs(x), 46 - Math.abs(z));
      return h * Terrain.smooth(0, 9, edge) * (1 + 0.12 * Terrain.noise((x - 2093) / 9.0, (z - 138) / 9.0, 7101));
   }

   /** A dune's side: nearly straight, with a soft foot and a crest that keeps its edge. */
   private static double slope(double d) {
      return d >= 1 ? 0 : 1 - d + 0.3 / (2 * Math.PI) * Math.sin(2 * Math.PI * d);
   }

   private static double hump(double d) {
      return d >= 1 ? 0 : 0.5 + 0.5 * Math.cos(Math.PI * d);
   }

   private double surface(int x, int z) {
      return Terrain.exact(this.p.site.x() + x, this.p.site.z() + z) + 0.5 + heap(x, z);
   }

   /** The highest whole block of land or drift. */
   private int top(int x, int z) {
      return (int) Math.floor(this.surface(x, z));
   }

   private void drifts() {
      for (int x = -46; x <= 46; x++) {
         for (int z = -46; z <= 46; z++) {
            if (heap(x, z) < 0.06) {
               continue;
            }
            int from = this.p.ground(x, z), to = this.top(x, z);
            for (int y = from; y <= to; y++) {
               this.p.set(x, y, z, ASH);
            }
            this.layer(x, to + 1, z, this.surface(x, z) - to);
         }
      }
   }

   private void layer(int x, int y, int z, double part) {
      int n = Math.min(7, (int) (part * 8));
      this.p.set(x, y, z, n > 0 ? Fill.state(Mat.of(Mat.ASH_LAYERS, n)) : WastePiece.AIR);
   }

   /** The gallery's floor, in slabs of three, wherever the drifts leave it bare. */
   private void paving() {
      for (int x = -38; x <= 45; x++) {
         for (int z = -21; z <= 21; z++) {
            int tx = Math.floorDiv(x + 1, 5), tz = Math.floorDiv(z + 2, 5);
            double gone = Terrain.noise(tx / 2.1, tz / 2.1, 7102) + 0.5 * Terrain.noise(tx * 1.7, tz * 1.7, 7103);
            if (heap(x, z) > 0.5 || gone > 0.12 + 0.35 * (Math.abs(z) < 12 ? 1 : 0) - Math.max(0, Math.abs(z) - 17) * 0.1) {
               continue;
            }
            boolean joint = Math.floorMod(x + 1, 5) == 0 || Math.floorMod(z + 2, 5) == 0;
            this.p.set(x, this.top(x, z), z, joint ? CORE_2 : (tx + tz & 1) == 0 ? DRESSED : STAINED);
            this.p.set(x, this.top(x, z) + 1, z, WastePiece.AIR);
         }
      }
   }

   // ---- the gallery as it was built ----

   /** A pier's plan: ax, aw from its middle; h over the base. */
   private static boolean pier(int ax, int aw, int h) {
      if (h <= 3) {
         return ax <= 5 && aw <= 8 && ax + aw <= 12;
      }
      if (h <= 5) {
         return ax <= 4 && aw <= 7 && ax + aw <= 10;
      }
      if (h == 14 || h == 15) {
         return ax <= 4 && aw <= 5 && ax + aw <= 8 || ax <= 2 && aw <= 7 + h - 14; // a band round the shaft
      }
      if (h >= SPRING - 3 && h < SPRING) {
         int out = h == SPRING - 1 ? 1 : 0; // the capital
         return ax <= 4 && aw <= 5 + out || ax <= 2 && aw <= 7 + out;
      }
      return ax <= 3 && aw <= 5 && ax + aw <= 7 || ax <= 1 && aw <= 7 || h < SPRING && aw <= 1 && ax <= 4;
   }

   /** Is there stone here in the unbroken gallery? w from the row's middle, positive outwards (to the road). */
   private static boolean whole(int x, int h, int w) {
      int aw = Math.abs(w);
      double bay = Math.floorMod(x + 34, 25);
      int ax = (int) Math.min(bay, 25 - bay);
      if (h < SPRING) {
         return pier(ax, aw, h);
      }
      if (h <= WALK) {
         if (pier(ax, aw, h) && h < WALK - 2) {
            return true;
         }
         if (h >= WALK - 2) { // the cornice
            int d = h - (WALK - 2);
            return aw <= 4 + d || ax <= 3 && aw <= 6 + d || d == 0 && aw == 5 && (x & 1) == 0;
         }
         double r = Math.hypot(12.5 - ax, h - SPRING);
         // three orders, each standing out from the one within
         return aw <= 1 ? r >= 8.4 : aw <= 3 ? r >= 9.2 : aw <= 5 ? r >= 10.1 && r < 13 : aw == 6 && r >= 12.1 && r < 13;
      }
      // the upper windows, on the outer half of the wall
      int up = h - WALK;
      if (up > 13) {
         return false;
      }
      if (ax <= 2 && w >= 2 && w <= 5) { // clear of the stair, which comes out behind it
         return true;
      }
      if (up >= 12) {
         return w >= 0 && w <= 4 + (up - 12);
      }
      if (w < 1 || w > 3) {
         return false;
      }
      double mid = Math.abs(Math.floorMod((int) bay - 3, 6) - 3); // windows five wide between posts
      boolean open = up >= 3 && up <= 10 && mid < 2.5 && Math.hypot(mid, Math.max(0, up - 7.6)) < 2.9 && bay > 3 && bay < 22;
      return !open;
   }

   private static double unit(int a, int b, int salt) {
      return (Terrain.hash(a, b, salt) >>> 4 & 0xFFFF) / 65536.0;
   }

   /** Where the wall still ends: dx, height over the base. */
   private static final double[][] SKY = {{-46, 40}, {-37, 41}, {-32, 38}, {-28, 40}, {-25, 43}, {-19, 44}, {-14, 46}, {-12, 53}, {-9, 56.5}, {-4, 54}, {3, 55.5}, {7, 53}, {9, 50}, {12, 46}, {14, 45}, {18, 43}, {23, 40},
         {33, 31}, {38, 34}, {42, 37}, {46, 30}};
   private static final int[] STUMP = {11, 18, 7, 25};

   private static double sky(double x) {
      for (int i = 1; i < SKY.length; i++) {
         if (x <= SKY[i][0]) {
            double t = (x - SKY[i - 1][0]) / (SKY[i][0] - SKY[i - 1][0]);
            return SKY[i - 1][1] + t * (SKY[i][1] - SKY[i - 1][1]);
         }
      }
      return 0;
   }

   /** Where the pale facing has come away in sheets and the dark core shows. */
   private static boolean scar(double x, double h, int w) {
      return Terrain.noise(x / 9.0 + (w > 0 ? 0 : 40), h / 11.0, 7112) + 0.25 * Terrain.noise(x / 2.0, h / 2.0, 7113) > (h >= SPRING ? 0.3 : 0.38) + (h > SPRING - 4 && h < SPRING ? 9 : 0);
   }

   /** How far the wall reaches out over an opening that has lost its arch, at a height. */
   private static double reach(double h, double longest) {
      double u = h - SPRING;
      return u < 0 ? 9 : longest * (u < 8 ? 1 : Math.max(0.25, 1 - (u - 8) / 11));
   }

   /** Does the stone this block belongs to still stand? Whole stones fall, never single blocks. */
   private static boolean stands(int row, int x, int h, int w) {
      int course = Math.floorDiv(h, 2), at = Math.floorDiv(x + (course & 1) * 2, 4), side = Integer.signum(w / 3);
      double sx = at * 4 + 1.5 - (course & 1) * 2, sh = course * 2 + 0.5, rough = unit(at * 7 + side, course, 7110 + row) - 0.5;
      if (row == NORTH) {
         int i = Math.max(0, Math.min(3, Math.round((x + 34) / 25F)));
         return h < SPRING && sh <= STUMP[i] + 3 * rough + 0.6 * (x - PIER[i]) * (i == 1 ? 1 : -1);
      }
      if (sh > sky(sx) + 2.4 * rough) {
         return false;
      }
      if (h >= WALK - 2 && h <= WALK && Math.abs(w) > 4 && unit(Math.floorDiv(x, 3), 1 + Integer.signum(w), 7111) < 0.3) {
         return false; // the cornice has lost stones
      }
      if (h > 5 && h < WALK - 2 && !whole(x, h, w + Integer.signum(w)) && scar(sx, sh, w)) {
         return false;
      }
      if (h >= SPRING) {
         double out = x > 19 && x < 38 ? Math.min((sx - 19.5) - reach(sh, 7.5), (37.5 - sx) - reach(sh, 5)) : x > 44 ? sx - 44.5 - reach(sh, 2) : x < -37 ? -37.5 - sx - reach(sh, 6) : -9;
         return out + 1.6 * rough <= 0;
      }
      return true;
   }

   private void row(int row) {
      int out = row == SOUTH ? 1 : -1;
      for (int x = -46; x <= 46; x++) {
         for (int w = -8; w <= 8; w++) {
            int z = row + out * w, foot = this.p.ground(x, z) - 4 - this.base;
            for (int h = Math.min(foot, -4); h <= WALK + 13; h++) {
               if (!whole(x, h, w) || !stands(row, x, h, w) || h < foot) {
                  continue;
               }
               this.stone(x, this.base + h, z, this.face(row, x, h, w));
            }
         }
      }
   }

   private void stone(int x, int y, int z, BlockState s) {
      if (Math.abs(x) <= 46 && Math.abs(z) <= 46) {
         this.p.set(x, y, z, s);
         this.stone.add(BlockPos.asLong(x, y, z));
      }
   }

   private static BlockState core(int x, int y, int z) {
      double u = Terrain.noise(x / 2.7, z / 2.7 + y / 2.3, 7120);
      return u < -0.2 ? CORE_3 : u < 0.35 ? CORE : CORE_2;
   }

   /** Pale dressed stone where the wall had its face, the dark core within. */
   private BlockState face(int row, int x, int h, int w) {
      if (whole(x + 1, h, w) && whole(x - 1, h, w) && whole(x, h, w + 1) && whole(x, h, w - 1) && whole(x, h + 1, w) && whole(x, h - 1, w)) {
         return core(x, h, w + row);
      }
      int aw = Math.abs(w), bay = Math.floorMod(x + 34, 25), ax = Math.min(bay, 25 - bay);
      if (h >= WALK - 2 && h <= WALK || h == SPRING - 1 || h == 5 || h == 3 || h == 15 || h - WALK >= 12) {
         return CALCITE;
      }
      if (h > SPRING - 1 && h < WALK - 2) {
         double r = Math.hypot(12.5 - ax, h - SPRING);
         if (r < 13 && (aw > 3 || r < 11) && !(ax <= 3 && h > SPRING + 3)) {
            int joint = (int) (Math.toDegrees(Math.atan2(h - SPRING, 12.5 - ax)) / 11.3);
            return aw == 6 ? CALCITE : (joint & 1) == 0 ? CALCITE : DRESSED;
         }
         if (ax > 3) {
            return wet(x, h, w) > 0.3 ? STAINED : WALL; // the field between arch and cornice lies back and is a shade darker
         }
      }
      double wet = wet(x, h, w);
      return wet > 0.34 ? STAINED : wet > 0.02 ? WALL : CALCITE;
   }

   /** Rain has drawn dark streaks down from the cornice, damp has crept up from the ash; stone by stone. */
   private static double wet(int x, int h, int w) {
      int course = Math.floorDiv(h, 2), at = Math.floorDiv(x + (course & 1) * 2, 4), side = Integer.signum(w);
      return Terrain.noise(at * 1.3, course / 9.0 + side * 20, 7121) + 0.6 * (unit(at * 5 + side, course, 7122) - 0.5) + Math.max(0, 0.7 - h * 0.09);
   }

   /** The vault's ribs sprang from the inner face of each standing pier over the hall; the first stones of them are left. */
   private void ribs() {
      int[] angle = {58, 80, 68, 50};
      for (int i = 0; i < 4; i++) {
         for (int x = -1; x <= 1; x++) {
            for (int z = -2; z <= SOUTH - 5; z++) {
               for (int h = SPRING; h < SPRING + 13; h++) {
                  double r = Math.hypot(z - 0.0, h - SPRING), t = Math.toDegrees(Math.atan2(h - SPRING, z));
                  double end = angle[i] + (x == 0 ? 0 : 6 * (unit(x, i, 7131) - 0.7));
                  if (r >= 6.6 + (x == 0 ? 0 : 0.8) && r < 10.2 && t < end) {
                     this.stone(PIER[i] + x, this.base + h, z, t > end - 6 ? core(x, h, z) : ((int) (t / 11.3) & 1) == 0 ? CALCITE : DRESSED);
                  }
               }
            }
         }
      }
   }

   /** Takes away what the breaks have left hanging in the air. */
   private void settle() {
      Set<Long> held = new HashSet<>();
      ArrayDeque<Long> next = new ArrayDeque<>();
      for (long b : this.stone) {
         if (BlockPos.getY(b) <= this.p.ground(BlockPos.getX(b), BlockPos.getZ(b))) {
            held.add(b);
            next.add(b);
         }
      }
      while (!next.isEmpty()) {
         long b = next.poll();
         for (Direction d : Direction.values()) {
            long n = BlockPos.offset(b, d);
            if (this.stone.contains(n) && held.add(n)) {
               next.add(n);
            }
         }
      }
      for (long b : this.stone) {
         if (!held.contains(b)) {
            this.p.set(BlockPos.getX(b), BlockPos.getY(b), BlockPos.getZ(b), WastePiece.AIR);
         }
      }
      this.stone.retainAll(held);
   }

   // ---- what fell ----

   /** A fallen piece in its own frame: 0 nothing, 1 face, 2 broken. */
   private interface Shape {
      int at(double a, double b, double c);
   }

   /** A stretch of arch, its middle on the origin: b outwards from the arch's centre, a along it, c through the wall. */
   private static Shape arc(double inner, double outer, double half, double deep) {
      double mid = (inner + outer) / 2;
      return (a, b, c) -> {
         double r = Math.hypot(a, b + mid), t = Math.toDegrees(Math.atan2(a, b + mid));
         double end = half + 4 * Math.signum(r - mid) * Math.signum(t);
         double in = Math.abs(c) > deep - 1.6 ? inner + 1 : inner;
         if (r < in || r >= outer || Math.abs(c) > deep || Math.abs(t) > end) {
            return 0;
         }
         return Math.abs(t) > end - 5 && r > in + 1 && r < outer - 1 && Math.abs(c) < deep - 1 ? 2 : Math.floorMod((int) Math.floor((t + 90) / 11.3), 2) == 0 ? 1 : 3;
      };
   }

   private static Shape block(double a0, double b0, double c0) {
      return (a, b, c) -> Math.abs(a) > a0 || Math.abs(b) > b0 || Math.abs(c) > c0 ? 0 : a > a0 - 1.1 && Math.abs(b) < b0 - 0.9 && Math.abs(c) < c0 - 0.9 ? 2 : Math.abs(c) > c0 - 1 ? 3 : 1;
   }

   /** Lays a piece on the ground at x, z, `up` over it, turned by yaw, then pitch, then roll (degrees). */
   private void lay(Shape s, int size, int x0, int z0, double up, double yaw, double pitch, double roll) {
      double cy = Math.cos(Math.toRadians(yaw)), sy = Math.sin(Math.toRadians(yaw)), cp = Math.cos(Math.toRadians(pitch)), sp = Math.sin(Math.toRadians(pitch));
      double cr = Math.cos(Math.toRadians(roll)), sr = Math.sin(Math.toRadians(roll)), y0 = this.top(x0, z0) + up;
      for (int x = Math.max(-46, x0 - size); x <= Math.min(46, x0 + size); x++) {
         for (int z = Math.max(-46, z0 - size); z <= Math.min(46, z0 + size); z++) {
            int low = this.p.ground(x, z) - 2;
            for (int y = Math.max(low, (int) y0 - size); y <= y0 + size; y++) {
               double dx = x - x0, dy = y - y0, dz = z - z0;
               double a = dx * cy + dz * sy, c = -dx * sy + dz * cy; // yaw
               double b = dy * cp - c * sp;
               c = dy * sp + c * cp; // pitch
               double q = a * cr + b * sr;
               b = -a * sr + b * cr; // roll
               int part = s.at(q, b, c);
               if (part > 0 && !this.stone.contains(BlockPos.asLong(x, y, z))) {
                  this.stone(x, y, z, part == 2 ? core(x, y, z) : part == 3 ? DRESSED : CALCITE);
               }
            }
         }
      }
   }

   private void fallen() {
      // the missing span came down in three stretches, the crown furthest out towards the road
      this.lay(arc(8.4, 13, 40, 4.4), 15, 29, 31, 2.6, 24, 16, 18);
      this.lay(arc(8.4, 13, 24, 4.4), 12, 31, 14, 1.0, -14, 68, 8);
      this.lay(arc(8.4, 12, 13, 3.4), 9, 24, 8, 1.0, 40, 20, -34);
      this.lay(block(5.5, 1.6, 3), 10, 37, 2, 0.7, 62, 6, 9);
      this.lay(block(2.4, 1.7, 2.6), 6, 23, 21, 0.8, 20, 14, 12);
      this.lay(block(1.8, 1.8, 2.4), 6, 36, 23, 0.6, -35, -18, 20);
      // the north pier of the third bay lies as it toppled, drum by drum
      this.lay(block(2.9, 3.2, 2.9), 8, 15, -25, 1.8, 6, 8, 4);
      this.lay(block(2.9, 3.0, 2.6), 8, 14, -32, 1.4, 12, 16, 7);
      this.lay(block(3.0, 2.8, 2.3), 8, 11, -39, 1.0, 22, 24, 12);
      // cornice and vault stones in the hall
      this.lay(block(4.6, 1.3, 2.2), 9, -2, -4, 0.6, -28, 5, -6);
      this.lay(arc(8.6, 11.8, 20, 1.6), 9, 8, -10, 1.6, 48, 12, 10);
   }

   // ---- the way up ----

   /** The stair well's ring, 3 by 7, from the door's cell onwards, as dx, dz from the pier's middle, and the way on. */
   private static final int[][] RING = {{0, -3}, {-1, -3}, {-1, -2}, {-1, -1}, {-1, 0}, {-1, 1}, {-1, 2}, {-1, 3}, {0, 3}, {1, 3}, {1, 2}, {1, 1}, {1, 0}, {1, -1}, {1, -2}, {1, -3}};

   private static BlockState step(Block block, Direction up, Half half) {
      return block.defaultBlockState().setValue(StairBlock.FACING, up).setValue(StairBlock.HALF, half);
   }

   private void stair() {
      // the last step comes out on the walk at the ring's end; the steps are spread evenly over three to five turns
      int door = this.top(STAIR, SOUTH - 9), rise = this.base + WALK - door, turns = 3;
      while (turns * 12 - 1 < rise) {
         turns++;
      }
      int cells = turns * 16, can = turns * 12 - 1;
      for (int[] c : RING) {
         for (int y = door + 1; y <= this.base + WALK; y++) {
            // the roof of the well stays, but for the last steps' headroom
            if (y < this.base + WALK || c[0] == 1 && c[1] <= 1) {
               this.p.set(STAIR + c[0], y, SOUTH + c[1], WastePiece.AIR);
            }
         }
      }
      for (int z = -2; z <= 2; z++) {
         for (int y = door - 1; y < this.base + WALK; y++) {
            this.p.set(STAIR, y, SOUTH + z, Math.floorMod(y, 6) == 0 ? DRESSED : CALCITE);
         }
      }
      int y = door, done = 0;
      for (int i = 0; i < cells; i++) {
         int[] c = RING[i % 16], n = RING[(i + 1) % 16], b = RING[(i + 15) % 16];
         int x = STAIR + c[0], z = SOUTH + c[1];
         boolean straight = c[0] - b[0] == n[0] - c[0] && c[1] - b[1] == n[1] - c[1];
         boolean up = i > 0 && straight && ++done * rise / can > (done - 1) * rise / can;
         if (up) {
            y++;
            this.p.set(x, y, z, step(Blocks.DIORITE_STAIRS, Direction.getNearest(c[0] - b[0], 0, c[1] - b[1]), Half.BOTTOM));
         } else {
            this.p.set(x, y, z, i == cells - 1 ? SMOOTH : DRESSED);
         }
         if (y > door + 1) {
            this.p.set(x, y - 1, z, STAINED);
         } else {
            this.p.set(x, door - 1, z, CORE);
            this.p.set(x, y - 1, z, CORE);
         }
         // a slit to the south wherever the way passes that wall, a lamp now and then
         if (i % 16 == 8) {
            for (int w = 4; w <= 8; w++) {
               for (int s = 2; s <= 4; s++) {
                  this.p.set(STAIR, y + s, SOUTH + w, WastePiece.AIR);
               }
            }
         }
      }
      // the door, in the hall's side, under a small arch
      for (int z = SOUTH - 9; z <= SOUTH - 4; z++) {
         for (int x = -1; x <= 1; x++) {
            for (int s = 1; s <= 3; s++) {
               boolean open = x == 0 || z <= SOUTH - 6;
               if (open) {
                  this.p.set(STAIR + x, door + s, z, s == 3 && x != 0 ? step(Blocks.SMOOTH_QUARTZ_STAIRS, x < 0 ? Direction.WEST : Direction.EAST, Half.TOP) : WastePiece.AIR);
               }
            }
            this.p.set(STAIR + x, door, z, DRESSED);
         }
      }
   }

   /** On the walk's broken west end: the chest, a cold lamp, and nothing between you and the fog. */
   private void ledge() {
      int y = this.base + WALK + 1;
      this.p.chest(-20, y, SOUTH, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.WEST), "vault");
      this.p.set(-19, y, SOUTH - 1, Blocks.SOUL_LANTERN.defaultBlockState());
      // the smaller find: under the crown of the fallen arch
      int fx = 27, fz = 25;
      this.p.chest(fx, this.top(fx, fz) + 1, fz, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.SOUTH), "ruin");
   }

   /** Ash on every ledge the wind reaches, deeper towards the west of it. */
   private void lieAsh() {
      for (long b : this.stone) {
         int x = BlockPos.getX(b), y = BlockPos.getY(b), z = BlockPos.getZ(b);
         BlockState here = this.p.get(x, y, z), over = this.p.get(x, y + 1, z);
         if (here == null || !here.isSolidRender(net.minecraft.world.level.EmptyBlockGetter.INSTANCE, BlockPos.ZERO) || over != null || y < this.top(x, z)) {
            continue;
         }
         int n = (int) Math.round(2.2 + 3 * Terrain.noise(x / 5.0, z / 4.0, 7140) - (y - this.base > WALK - 1 ? 1 : 0));
         if (n > 0) {
            this.p.set(x, y + 1, z, Fill.state(Mat.of(Mat.ASH_LAYERS, Math.min(n, 5))));
         }
      }
   }
}
