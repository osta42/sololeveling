package com.sololeveling;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;

/** The ground of the Moth Observatory: four crags over the clouds, the ways between them, and the dome. One for each arrangement. */
final class GateC1Place {
   /** The dome's middle, its floor, and how far out hunters can stand. */
   static final int CZ = -22, FLOOR = 4;
   static final double INSIDE = 23.0;
   /** Where the dome springs from its wall, and its round. */
   static final int SPRING = 11;
   static final double ROUND = 24.0;
   /** The slit is open this far to each side of the middle. */
   static final int SLIT = 6;

   /** A round piece of ground. */
   record Crag(double x, double z, double r, int y) {
      double far(double px, double pz) {
         return Math.hypot(px - this.x, pz - this.z);
      }
   }

   /** A way from rim to rim, 5 wide, rising by half steps. */
   record Way(double x0, double z0, double y0, double x1, double z1, double y1) {
      static Way of(Crag a, Crag b, double over) {
         double l = Math.hypot(b.x - a.x, b.z - a.z), dx = (b.x - a.x) / l, dz = (b.z - a.z) / l;
         return new Way(a.x + dx * (a.r - 1), a.z + dz * (a.r - 1), a.y, b.x - dx * (b.r - over), b.z - dz * (b.r - over), b.y);
      }

      double length() {
         return Math.hypot(this.x1 - this.x0, this.z1 - this.z0);
      }

      /** How far along, from 0 to 1, and how far to the side. */
      double[] at(double x, double z) {
         double l = this.length(), dx = (this.x1 - this.x0) / l, dz = (this.z1 - this.z0) / l, px = x - this.x0, pz = z - this.z0;
         return new double[] {(px * dx + pz * dz) / l, Math.abs(px * dz - pz * dx)};
      }

      double height(double t) {
         return this.y0 + Math.round((this.y1 - this.y0) * 2 * Math.clamp((t - 0.12) / 0.76, 0.0, 1.0)) / 2.0;
      }
   }

   static final double HALF = 2.6;
   private static final GateC1Place[] BOTH = {new GateC1Place(0), new GateC1Place(1)};
   final int arrangement;
   /** 1 when the ways lead round by the west, -1 by the east. */
   final int side;
   final Crag landing = new Crag(0, 42, 7, 0), dome = new Crag(0, CZ, INSIDE, FLOOR), first, second, bench, court, house;
   final Way up, over, in, aside;
   final Way[] ways;

   private GateC1Place(int arrangement) {
      this.arrangement = arrangement;
      this.side = arrangement == 0 ? 1 : -1;
      this.first = new Crag(-33 * this.side, 24, 12.5, 1);
      this.second = new Crag(-38 * this.side, -10, 12.5, 3);
      this.bench = new Crag(21 * this.side, 38, 4.2, 0);
      this.court = arrangement == 0 ? this.first : this.second;
      this.house = arrangement == 0 ? this.second : this.first;
      this.up = Way.of(this.landing, this.first, 1);
      this.over = Way.of(this.first, this.second, 1);
      this.in = Way.of(this.second, this.dome, 1);
      this.aside = Way.of(this.landing, this.bench, 1);
      this.ways = new Way[] {this.up, this.over, this.in, this.aside};
   }

   static GateC1Place of(int arrangement) {
      return BOTH[arrangement & 1];
   }

   private Crag[] crags() {
      return new Crag[] {this.landing, this.first, this.second, this.bench, this.dome};
   }

   /** The height of the floor here, in halves, or NaN where there is none to stand on. */
   double ground(double x, double z) {
      for (Crag c : this.crags()) {
         if (c.far(x, z) <= c.r) {
            return c.y;
         }
      }
      for (Way w : this.ways) {
         double[] at = w.at(x, z);
         if (at[0] >= -0.01 && at[0] <= 1.01 && at[1] <= HALF) {
            return w.height(at[0]);
         }
      }
      return Double.NaN;
   }

   /** The middle of the door in the dome's wall, and the way through it (pointing in). */
   double[] door() {
      double l = Math.hypot(this.second.x, this.second.z - CZ), dx = this.second.x / l, dz = (this.second.z - CZ) / l;
      return new double[] {dx * (INSIDE + 1.3), CZ + dz * (INSIDE + 1.3), -dx, -dz};
   }

   /** What bars the door until both areas are quiet. */
   java.util.List<BlockPos> curtain() {
      java.util.List<BlockPos> all = new java.util.ArrayList<>();
      double[] d = this.door();
      for (int x = (int)d[0] - 6; x <= d[0] + 6; x++) {
         for (int z = (int)d[1] - 6; z <= d[1] + 6; z++) {
            double along = (x - d[0]) * d[2] + (z - d[1]) * d[3], across = Math.abs((x - d[0]) * d[3] - (z - d[1]) * d[2]);
            if (Math.abs(along) < 0.9 && across < 3.9) {
               for (int y = FLOOR - 1; y < FLOOR + 6; y++) {
                  all.add(new BlockPos(x, y, z));
               }
            }
         }
      }
      return all;
   }

   // ---------------------------------------------------------------- building

   private static double n(int x, int y, int z) {
      return Sculpt.hash(x, y, z);
   }

   /** Soft noise, 0 to 1. */
   private static double soft(double x, double z, double s, int seed) {
      x /= s;
      z /= s;
      int i = (int)Math.floor(x), j = (int)Math.floor(z);
      double u = x - i, w = z - j;
      u = u * u * (3 - 2 * u);
      w = w * w * (3 - 2 * w);
      return (n(i, seed, j) * (1 - u) + n(i + 1, seed, j) * u) * (1 - w) + (n(i, seed, j + 1) * (1 - u) + n(i + 1, seed, j + 1) * u) * w;
   }

   private static Block pick(int x, int y, int z, Block... from) {
      return from[(int)(n(x, y, z) * from.length)];
   }

   void build(FloorCanvas c) {
      for (Crag crag : this.crags()) {
         rock(c, crag, crag == this.dome ? 27 : crag == this.bench ? 10 : crag == this.landing ? 17 : 21, crag == this.dome ? 28.0 : crag.r + 3.0);
      }
      for (Way w : this.ways) {
         this.lay(c, w);
      }
      this.landing(c);
      this.bench(c);
      this.court(c);
      this.house(c);
      this.dome(c);
      this.openings(c);
   }

   /** A crag: flat above, hanging down in teeth. */
   private static void rock(FloorCanvas c, Crag crag, int deep, double wide) {
      for (int x = (int)(crag.x - wide - 2); x <= crag.x + wide + 2; x++) {
         for (int z = (int)(crag.z - wide - 2); z <= crag.z + wide + 2; z++) {
            double d = crag.far(x, z), rough = soft(x, z, 5, 3), edge = wide * (0.90 + 0.16 * soft(x, z, 7, 8));
            if (d > edge) {
               continue;
            }
            double k = 1 - Math.pow(d / edge, 1.7);
            int low = crag.y - 2 - (int)(deep * k * (0.62 + 0.55 * rough) + 2 * n(x, 5, z));
            for (int y = Math.max(low, -32); y <= crag.y - 2; y++) {
               double band = soft(x + y * 0.7, z - y * 0.4, 6, 21);
               c.set(x, y, z, band > 0.66 ? pick(x, y, z, Blocks.TUFF, Blocks.TUFF, Blocks.ANDESITE) : band > 0.33 ? pick(x, y, z, Blocks.STONE, Blocks.STONE, Blocks.ANDESITE) : pick(x, y, z, Blocks.DEEPSLATE, Blocks.COBBLED_DEEPSLATE, Blocks.STONE));
            }
            boolean rim = d > crag.r + 0.9;
            if (rim) {
               // outside the floor: a broken shoulder, white on top
               int top = crag.y - 2 + (soft(x, z, 4, 31) > 0.62 && d < edge - 1.5 ? 1 : 0);
               c.set(x, top, z, soft(x, z, 5, 17) > 0.42 ? Blocks.SNOW_BLOCK : Blocks.STONE);
            }
         }
      }
   }

   /** The top of the ground: a full block or, for half a step, a slab on one. */
   private static void step(FloorCanvas c, int x, int z, double h, Block full, Block half) {
      int y = (int)Math.floor(h);
      c.set(x, y - 1, z, full);
      if (h > y) {
         c.set(x, y, z, half);
      }
   }

   private void lay(FloorCanvas c, Way w) {
      int x0 = (int)Math.floor(Math.min(w.x0, w.x1)) - 5, x1 = (int)Math.ceil(Math.max(w.x0, w.x1)) + 5, z0 = (int)Math.floor(Math.min(w.z0, w.z1)) - 5, z1 = (int)Math.ceil(Math.max(w.z0, w.z1)) + 5;
      double l = w.length();
      for (int x = x0; x <= x1; x++) {
         for (int z = z0; z <= z1; z++) {
            double[] at = w.at(x, z);
            if (at[0] < -0.02 || at[0] > 1.02 || at[1] > 3.7) {
               continue;
            }
            double h = w.height(at[0]), t = at[0] * l;
            int y = (int)Math.floor(h);
            boolean inside = false;
            for (Crag crag : this.crags()) {
               inside |= crag.far(x, z) <= crag.r + (crag == this.dome ? 3 : 0.9);
            }
            // an arch under it, thickest at its ends
            double bow = Math.pow(Math.abs(2 * at[0] - 1), 2.2);
            int thick = 1 + (int)(bow * 7 + 1.5 * n(x, 2, z));
            for (int d = 2; d <= 1 + thick; d++) {
               if (c.empty(x, y - d, z)) {
                  c.set(x, y - d, z, at[1] > 2.6 ? pick(x, d, z, Blocks.STONE_BRICKS, Blocks.ANDESITE) : Blocks.STONE_BRICKS);
               }
            }
            if (at[1] <= HALF) {
               boolean line = at[1] < 0.6;
               step(c, x, z, h, line ? Blocks.CALCITE : pick(x, 1, z, Blocks.SMOOTH_STONE, Blocks.STONE_BRICKS, Blocks.POLISHED_ANDESITE), line ? Blocks.DIORITE_SLAB : pick(x, 1, z, Blocks.SMOOTH_STONE_SLAB, Blocks.STONE_BRICK_SLAB));
            } else if (!inside) {
               c.set(x, y - 1, z, Blocks.STONE_BRICKS);
               if (h > y) {
                  c.set(x, y, z, Blocks.STONE_BRICKS);
               }
               int top = h > y ? y + 1 : y;
               c.set(x, top, z, Blocks.DIORITE_WALL);
            }
         }
      }
      // posts with a lamp, few
      for (double t = 4.5; t < l - 3; t += 8) {
         double dx = (w.x1 - w.x0) / l, dz = (w.z1 - w.z0) / l, s = ((int)(t / 8) & 1) == 0 ? 1 : -1;
         int x = (int)Math.round(w.x0 + dx * t - dz * 3.1 * s), z = (int)Math.round(w.z0 + dz * t + dx * 3.1 * s), y = (int)Math.ceil(w.height(t / l));
         if (Double.isNaN(this.ground(x, z)) && !c.empty(x, y - 1, z) && w != this.in) {
            c.set(x, y, z, Blocks.POLISHED_DIORITE);
            c.set(x, y + 1, z, Blocks.DIORITE_WALL);
            c.set(x, y + 2, z, Blocks.LANTERN);
         }
      }
   }

   /** True where a way comes in over a rim. */
   private boolean mouth(double x, double z, double wide) {
      for (Way w : this.ways) {
         double[] at = w.at(x, z);
         if (at[0] > -0.35 && at[0] < 1.35 && at[1] <= wide) {
            return true;
         }
      }
      return false;
   }

   /** A round floor and a low wall about it. */
   private void round(FloorCanvas c, Crag crag, java.util.function.BiFunction<Integer, Integer, Block> floor, Block rail) {
      for (int x = (int)(crag.x - crag.r - 2); x <= crag.x + crag.r + 2; x++) {
         for (int z = (int)(crag.z - crag.r - 2); z <= crag.z + crag.r + 2; z++) {
            double d = crag.far(x, z);
            if (d <= crag.r) {
               c.set(x, crag.y - 1, z, floor.apply(x, z));
               c.clear(x, crag.y, z, x, crag.y + 1, z);
            } else if (d <= crag.r + 1.0) {
               c.set(x, crag.y - 1, z, Blocks.STONE_BRICKS);
               if (rail != null && !this.mouth(x, z, HALF)) {
                  c.set(x, crag.y, z, rail);
               }
            }
         }
      }
   }

   /** A column on a foot; whole, it bears a capital, and broken, a worn top. */
   private static void column(FloorCanvas c, int x, int y, int z, int high, boolean whole) {
      c.set(x, y, z, Blocks.CHISELED_QUARTZ_BLOCK);
      c.fill(x, y + 1, z, x, y + high, z, Blocks.QUARTZ_PILLAR);
      c.set(x, y + high + 1, z, whole ? Blocks.CHISELED_QUARTZ_BLOCK : Blocks.QUARTZ_SLAB);
      for (int i = 0; i < 4; i++) {
         Direction d = Direction.from2DDataValue(i);
         int px = x + d.getStepX(), pz = z + d.getStepZ();
         BlockState foot = Blocks.QUARTZ_STAIRS.defaultBlockState().setValue(StairBlock.FACING, d.getOpposite());
         if (c.empty(px, y, pz) && !c.empty(px, y - 1, pz)) {
            c.set(px, y, pz, foot);
         }
         if (whole && c.empty(px, y + high + 1, pz)) {
            c.set(px, y + high + 1, pz, foot.setValue(StairBlock.HALF, net.minecraft.world.level.block.state.properties.Half.TOP));
         }
      }
   }

   private void landing(FloorCanvas c) {
      Crag l = this.landing;
      this.round(c, l, (x, z) -> {
         double d = l.far(x, z);
         return d < 1.5 ? Blocks.WAXED_CUT_COPPER : d > 3 && d < 4.2 ? Blocks.CALCITE : d > 6 ? Blocks.POLISHED_DIORITE : pick(x, 0, z, Blocks.SMOOTH_STONE, Blocks.SMOOTH_STONE, Blocks.POLISHED_ANDESITE);
      }, Blocks.DIORITE_WALL);
      // two posts that frame the dome, one broken
      for (int s = -1; s <= 1; s += 2) {
         int x = 6 * s, z = 37;
         if (this.mouth(x, z, HALF + 1)) {
            continue;
         }
         column(c, x, 0, z, s * this.side > 0 ? 6 : 3, s * this.side > 0);
         if (s * this.side > 0) {
            c.set(x, 8, z, Blocks.LANTERN);
         }
      }
      // the porter's wall behind, with a bench along it
      for (int x = -4; x <= 4; x++) {
         int z = 49;
         int high = 4 - (Math.abs(x) > 2 ? 1 : 0) - (int)(1.6 * n(x, 3, 9));
         c.fill(x, 0, z, x, high, z, Blocks.STONE_BRICKS);
         c.set(x, high + 1, z, n(x, 1, 4) > 0.5 ? Blocks.STONE_BRICK_SLAB : Blocks.SNOW);
      }
      c.set(-3, 3, 48, Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, false));
      c.set(-3, 2, 48, Blocks.STONE_BRICK_WALL);
      c.set(-3, 1, 48, Blocks.STONE_BRICK_WALL);
      c.set(-3, 0, 48, Blocks.STONE_BRICK_WALL);
   }

   private void bench(FloorCanvas c) {
      Crag b = this.bench;
      this.round(c, b, (x, z) -> soft(x, z, 3, 2) > 0.55 ? Blocks.MOSS_BLOCK : Blocks.COBBLESTONE, Blocks.COBBLESTONE_WALL);
      int x = (int)b.x, z = (int)b.z;
      for (int i = -1; i <= 1; i++) {
         c.set(x + i, 0, z + 3, Blocks.SPRUCE_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.SOUTH));
      }
      c.set(x + 2 * this.side, 0, z + 2, Blocks.LANTERN);
   }

   /** The Orrery Court: open paving, a colonnade half fallen. */
   private void court(FloorCanvas c) {
      Crag k = this.court;
      this.round(c, k, (x, z) -> {
         double d = k.far(x, z), a = Math.atan2(x - k.x, z - k.z) / Math.PI * 12;
         boolean ray = Math.abs(a - Math.round(a)) * Math.PI / 12 * d < 0.5 && Math.round(a) % 3 == 0;
         return d < 2 ? Blocks.CHISELED_STONE_BRICKS : Math.abs(d - 5) < 0.6 || Math.abs(d - 9) < 0.6 ? Blocks.WAXED_CUT_COPPER : ray ? Blocks.CALCITE : d > 11.4 ? Blocks.POLISHED_DIORITE
            : (Math.floorDiv(x, 2) + Math.floorDiv(z, 2) & 1) == 0 ? pick(x, 0, z, Blocks.SMOOTH_STONE, Blocks.STONE_BRICKS) : pick(x, 0, z, Blocks.POLISHED_ANDESITE, Blocks.POLISHED_ANDESITE, Blocks.CRACKED_STONE_BRICKS);
      }, Blocks.DIORITE_WALL);
      int parts = 14;
      int[] tops = new int[parts];
      for (int i = 0; i < parts; i++) {
         double a = Math.PI * 2 * (i + 0.5) / parts;
         int x = (int)Math.round(k.x + Math.sin(a) * 12.8), z = (int)Math.round(k.z + Math.cos(a) * 12.8);
         tops[i] = 0;
         if (this.mouth(x, z, 4.2)) {
            continue;
         }
         int high = n(i, 7, 3) > 0.42 ? 8 : 2 + (int)(5 * n(i, 8, 3));
         tops[i] = high;
         c.set(x, k.y - 1, z, Blocks.STONE_BRICKS);
         column(c, x, k.y, z, high, high == 8);
      }
      // the beam that still lies over neighbours that both stand
      for (int i = 0; i < parts; i++) {
         if (tops[i] == 8 && tops[(i + 1) % parts] == 8) {
            double a0 = Math.PI * 2 * (i + 0.5) / parts, a1 = Math.PI * 2 * (i + 1.5) / parts;
            for (int j = 0; j <= 14; j++) {
               double a = a0 + (a1 - a0) * j / 14.0;
               int x = (int)Math.round(k.x + Math.sin(a) * 12.8), z = (int)Math.round(k.z + Math.cos(a) * 12.8);
               c.set(x, k.y + 10, z, Blocks.SMOOTH_QUARTZ);
               c.put(x, k.y + 11, z, n(x, 1, z) > 0.4 ? Blocks.SNOW : Blocks.QUARTZ_SLAB);
            }
         }
      }
      this.foot(c, k);
   }

   /** What the small glass stands on: too broad to walk through. */
   private void foot(FloorCanvas c, Crag k) {
      c.set((int)k.x, k.y, (int)k.z, Sculpt.WALL);
      c.set((int)k.x, k.y + 1, (int)k.z, Sculpt.WALL);
   }

   /** The Silk House: a round glasshouse, its iron still up, mulberries and silk in it. */
   private void house(FloorCanvas c) {
      Crag k = this.house;
      this.round(c, k, (x, z) -> {
         double d = k.far(x, z);
         return d < 2.5 || Math.abs(d - 6) < 0.8 || this.mouth(x, z, 1.6) ? pick(x, 0, z, Blocks.CALCITE, Blocks.SMOOTH_STONE) : soft(x, z, 3, 12) > 0.6 ? Blocks.PODZOL : Blocks.MOSS_BLOCK;
      }, null);
      int posts = 20;
      for (int i = 0; i < posts * 8; i++) {
         double a = Math.PI * 2 * i / (posts * 8);
         int x = (int)Math.round(k.x + Math.sin(a) * 13.0), z = (int)Math.round(k.z + Math.cos(a) * 13.0);
         c.set(x, k.y - 1, z, Blocks.STONE_BRICKS);
         if (this.mouth(x, z, 3.1)) {
            continue;
         }
         boolean post = i % 8 < 2;
         c.set(x, k.y, z, Blocks.STONE_BRICKS);
         for (int y = 1; y <= 6; y++) {
            if (post) {
               c.set(x, k.y + y, z, Blocks.WAXED_WEATHERED_CUT_COPPER);
            } else if (c.empty(x, k.y + y, z) && y < 6 && n(i / 8, y / 2, 40 + i / 3) > 0.34) {
               c.set(x, k.y + y, z, Blocks.LIGHT_BLUE_STAINED_GLASS_PANE);
            }
         }
         if (c.empty(x, k.y + 6, z)) {
            c.set(x, k.y + 6, z, Blocks.WAXED_OXIDIZED_CUT_COPPER);
         }
      }
      // the ribs of the roof, up to a ring that is open to the sky
      for (int i = 0; i < 10; i++) {
         double a = Math.PI * 2 * (i * 2 + 0.06) / posts;
         for (int j = 0; j <= 30; j++) {
            double t = j / 30.0 * 1.25, r = 13.0 * Math.cos(t), y = 6 + 8 * Math.sin(t);
            int x = (int)Math.round(k.x + Math.sin(a) * r), z = (int)Math.round(k.z + Math.cos(a) * r), py = k.y + (int)Math.round(y);
            c.put(x, py, z, Blocks.WAXED_WEATHERED_CUT_COPPER);
         }
      }
      for (double[] ring : new double[][] {{4.1, 14}, {9.9, 11}}) {
         for (int i = 0; i < 90; i++) {
            double a = Math.PI * 2 * i / 90;
            c.put((int)Math.round(k.x + Math.sin(a) * ring[0]), k.y + (int)ring[1], (int)Math.round(k.z + Math.cos(a) * ring[0]), Blocks.WAXED_OXIDIZED_CUT_COPPER);
         }
      }
      for (double[] tree : this.trees()) {
         this.mulberry(c, (int)Math.round(tree[0]), k.y, (int)Math.round(tree[1]), (int)tree[2]);
      }
      this.foot(c, k);
   }

   /** Where the mulberries stand: clear of the ways. */
   double[][] trees() {
      Crag k = this.house;
      java.util.List<double[]> all = new java.util.ArrayList<>();
      for (int i = 0; i < 9; i++) {
         double a = Math.PI * 2 * (i + 0.2) / 9, x = k.x + Math.sin(a) * 9.4, z = k.z + Math.cos(a) * 9.4;
         if (!this.mouth(x, z, 4.6) && i % 2 == 0) {
            all.add(new double[] {x, z, i});
         }
      }
      return all.toArray(double[][]::new);
   }

   private void mulberry(FloorCanvas c, int x, int y, int z, int seed) {
      int high = 5 + seed % 3;
      BlockState leaf = Blocks.AZALEA_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true);
      c.fill(x, y, z, x, y + high, z, Blocks.DARK_OAK_LOG);
      for (int i = 0; i < 4; i++) {
         Direction d = Direction.from2DDataValue(i);
         c.put(x + d.getStepX(), y, z + d.getStepZ(), n(x + i, 2, z) > 0.5 ? Blocks.MOSS_CARPET : Blocks.AIR);
         c.set(x + d.getStepX(), y + high - 1, z + d.getStepZ(), Blocks.DARK_OAK_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, d.getAxis()));
      }
      for (int dx = -3; dx <= 3; dx++) {
         for (int dz = -3; dz <= 3; dz++) {
            for (int dy = -1; dy <= 2; dy++) {
               double r = Math.sqrt(dx * dx + dz * dz + dy * dy * 2.2);
               if (r < 3.3 - 0.9 * n(x + dx, dy, z + dz) && c.empty(x + dx, y + high + dy, z + dz)) {
                  boolean silk = dy <= 0 && n(x + dx, 9 + dy, z + dz) > 0.72;
                  if (silk) {
                     c.set(x + dx, y + high + dy, z + dz, Blocks.WHITE_WOOL);
                  } else {
                     c.set(x + dx, y + high + dy, z + dz, leaf);
                  }
               }
            }
         }
      }
   }

   private void dome(FloorCanvas c) {
      for (int x = -27; x <= 27; x++) {
         for (int z = CZ - 27; z <= CZ + 27; z++) {
            double d = this.dome.far(x, z), a = Math.atan2(x, z - CZ);
            boolean slit = Math.abs(x) <= SLIT;
            if (d < 25.6) {
               c.set(x, FLOOR - 1, z, this.tile(x, z, d, a));
               c.set(x, FLOOR - 2, z, Blocks.STONE);
            }
            if (d >= INSIDE && d < 25.6) {
               if (slit) {
                  // the sills: low to the south, where the light goes out, and one higher to the north
                  if (d < 25.0) {
                     c.set(x, FLOOR, z, Blocks.POLISHED_DEEPSLATE);
                     if (z < CZ) {
                        c.set(x, FLOOR + 1, z, Blocks.POLISHED_DEEPSLATE);
                     }
                     if (d < 24.0) {
                        c.set(x, z < CZ ? FLOOR + 2 : FLOOR + 1, z, Blocks.POLISHED_DEEPSLATE_WALL);
                     }
                  }
                  continue;
               }
               int k = (int)Math.floor(a / Math.PI * 24 + 48);
               boolean pillar = Math.floorMod(k, 4) == 0;
               for (int y = FLOOR; y < SPRING; y++) {
                  Block b;
                  if (d >= 24.4) {
                     b = pillar ? Blocks.POLISHED_DIORITE : y == FLOOR || y == SPRING - 1 ? Blocks.POLISHED_DIORITE : y == FLOOR + 3 ? Blocks.STONE_BRICKS : pick(x, y, z, Blocks.CALCITE, Blocks.CALCITE, Blocks.DIORITE);
                  } else if (y == SPRING - 1) {
                     b = Blocks.WAXED_CUT_COPPER;
                  } else {
                     b = pillar || y == FLOOR ? Blocks.DARK_OAK_PLANKS : y == FLOOR + 3 ? Blocks.STRIPPED_DARK_OAK_LOG : Blocks.BOOKSHELF;
                  }
                  c.set(x, y, z, b);
               }
            }
         }
      }
      // the shell: old copper without, night within
      for (int x = -27; x <= 27; x++) {
         for (int z = CZ - 27; z <= CZ + 27; z++) {
            for (int y = SPRING; y <= SPRING + 27; y++) {
               double dx = x, dz = z - CZ, dy = y - SPRING + 0.5, flat = Math.hypot(dx, dz), r = Math.sqrt(flat * flat + dy * dy);
               if (r < ROUND - 0.9 || r >= ROUND + 2.0 || Math.abs(x) <= SLIT) {
                  continue;
               }
               double a = Math.atan2(dx, dz) / Math.PI * 9, up = Math.toDegrees(Math.atan2(dy, flat));
               boolean lip = Math.abs(x) == SLIT + 1, rib = Math.abs(a - Math.round(a)) * Math.PI / 9 * flat < 0.62 && up < 80, belt = Math.abs(up - 33) < 1.3 || Math.abs(up - 60) < 1.4;
               if (r < ROUND) {
                  if (rib || lip || belt) {
                     c.set(x, y, z, lip ? Blocks.WAXED_EXPOSED_CUT_COPPER : Blocks.WAXED_CUT_COPPER);
                  }
               } else if (r < ROUND + 1.0) {
                  c.set(x, y, z, lip ? Blocks.WAXED_EXPOSED_CUT_COPPER : n(x, y, z) * 0.5 + 0.5 * soft(x + y, z - y, 5, 44) < 0.25 + up / 130 ? Blocks.BLACK_CONCRETE : Blocks.BLUE_CONCRETE);
               } else {
                  c.set(x, y, z, lip || rib ? Blocks.WAXED_WEATHERED_CUT_COPPER : pick(x, y, z, Blocks.WAXED_OXIDIZED_COPPER, Blocks.WAXED_OXIDIZED_COPPER, Blocks.WAXED_OXIDIZED_CUT_COPPER, Blocks.WAXED_WEATHERED_COPPER));
               }
            }
         }
      }
      // the pier
      for (int x = -3; x <= 3; x++) {
         for (int z = -3; z <= 3; z++) {
            double d = Math.hypot(x, z);
            if (d < 2.5) {
               for (int y = 0; y < 6; y++) {
                  if (y != 1 && y != 2 || d < 2.3) {
                     c.set(x, FLOOR + y, CZ + z, y == 5 ? Blocks.CHISELED_DEEPSLATE : y == 0 ? Blocks.POLISHED_DEEPSLATE : Blocks.DEEPSLATE_BRICKS);
                  }
               }
            }
         }
      }
      // lamps in the wall, and a little light nobody sees the lamp of
      for (int i = 0; i < 12; i++) {
         double a = Math.PI * 2 * (i + 0.5) / 12;
         int x = (int)Math.round(Math.sin(a) * 22.3), z = CZ + (int)Math.round(Math.cos(a) * 22.3);
         if (Math.abs(x) > SLIT + 2) {
            c.set(x, FLOOR + 5, z, Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
            c.set(x, FLOOR + 6, z, Blocks.DARK_OAK_FENCE);
         }
         c.set((int)Math.round(Math.sin(a) * 13), FLOOR + 9, CZ + (int)Math.round(Math.cos(a) * 13), Sculpt.UNSEEN);
      }
   }

   private Block tile(int x, int z, double d, double a) {
      if (Math.abs(d - 12) < 0.55 || Math.abs(d - 21.6) < 0.6) {
         return Blocks.WAXED_CUT_COPPER;
      }
      double hour = a / Math.PI * 12;
      if (d > 12 && d < 21 && Math.abs(hour - Math.round(hour)) * Math.PI / 12 * d < 0.5 && Math.round(hour) % 2 == 0) {
         return Blocks.POLISHED_BLACKSTONE;
      }
      return (Math.floorDiv(x, 2) + Math.floorDiv(z, 2) & 1) == 0 ? Blocks.DEEPSLATE_TILES : Blocks.POLISHED_DEEPSLATE;
   }

   /** Cuts the ways through what was built over them, and lays the door of the dome. */
   private void openings(FloorCanvas c) {
      for (Way w : this.ways) {
         double l = w.length();
         for (int x = (int)Math.min(w.x0, w.x1) - 5; x <= Math.max(w.x0, w.x1) + 5; x++) {
            for (int z = (int)Math.min(w.z0, w.z1) - 5; z <= Math.max(w.z0, w.z1) + 5; z++) {
               double[] at = w.at(x, z);
               if (at[0] < 0 || at[0] > 1 || at[1] > HALF) {
                  continue;
               }
               double h = w.height(at[0]);
               int y = (int)Math.floor(h);
               boolean flat = false;
               for (Crag crag : this.crags()) {
                  flat |= crag.far(x, z) <= crag.r;
               }
               if (!flat && c.empty(x, y - 1, z)) {
                  step(c, x, z, h, Blocks.SMOOTH_STONE, Blocks.SMOOTH_STONE_SLAB);
               }
               if (!flat && this.dome.far(x, z) < 25.7) {
                  // in the thickness of the wall the way lies at the dome's own height or a step below
                  c.clear(x, y, z, x, FLOOR + 5, z);
                  step(c, x, z, h, Blocks.POLISHED_DEEPSLATE, Blocks.POLISHED_DEEPSLATE_SLAB);
               }
               c.clear(x, h > y ? y + 1 : y, z, x, y + (w == this.in ? 5 : 4), z);
            }
         }
      }
      double[] d = this.door();
      for (int s = -1; s <= 1; s += 2) {
         for (int t = -2; t <= 2; t++) {
            int x = (int)Math.round(d[0] - d[3] * 3.4 * s + d[2] * t * 0.7), z = (int)Math.round(d[1] + d[2] * 3.4 * s + d[3] * t * 0.7);
            for (int y = FLOOR; y < FLOOR + 6; y++) {
               if (!c.empty(x, y, z)) {
                  c.set(x, y, z, Blocks.WAXED_EXPOSED_CUT_COPPER);
               }
            }
         }
      }
   }

}
