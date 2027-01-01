package com.huntercampaign.chapters;

import static com.huntercampaign.chapters.Chapter4Kit.*;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.phys.Vec3;

/**
 * Where the people of the yard sleep, five of a kind each: over a ridge, round on one pole, over hoops like a wagon, one sail on two
 * poles, and a hut under old copper sheet. Drawn in its own directions: a runs out of the open end, s to the right of who looks out
 * of it, h as everywhere. Walls that are only cloth are held by barriers, so that nobody walks through them.
 */
final class Chapter4Tents {
   private final Chapter4Works k;
   private final int u, v;
   private final Direction front, right;
   private final Block one, two;

   Chapter4Tents(Chapter4Works k, int u, int v, Direction front, Block one, Block two) {
      this.k = k;
      this.u = u;
      this.v = v;
      this.front = front;
      this.right = front.getClockWise();
      this.one = one;
      this.two = two;
      for (int a = -4; a <= 4; a++) { // level ground, and nothing of the cliff inside
         for (int s = -4; s <= 4; s++) {
            int x = this.x(a, s), z = this.z(a, s);
            for (int h = 1; h <= 5; h++) {
               this.k.set(x, h, z, AIR);
            }
            double c = chance(x, 0, z, 121);
            this.k.set(x, 0, z, pick(c, Blocks.COARSE_DIRT, Blocks.PACKED_MUD, Blocks.COARSE_DIRT, Blocks.GRAVEL));
         }
      }
   }

   private int x(int a, int s) {
      return this.u + this.front.getStepX() * a + this.right.getStepX() * s;
   }

   private int z(int a, int s) {
      return this.v + this.front.getStepZ() * a + this.right.getStepZ() * s;
   }

   private void put(int a, int h, int s, BlockState b) {
      this.k.set(this.x(a, s), h, this.z(a, s), b);
   }

   private void put(int a, int h, int s, Block b) {
      this.put(a, h, s, b.defaultBlockState());
   }

   /** high: over the ground. */
   private Vec3 at(double a, double high, double s) {
      return new Vec3(this.u + 0.5 + this.front.getStepX() * a + this.right.getStepX() * s, high + 1.0, this.v + 0.5 + this.front.getStepZ() * a + this.right.getStepZ() * s);
   }

   private Vec3 way(double a, double high, double s) {
      return this.at(a, high, s).subtract(this.at(0, 0, 0));
   }

   private void wall(int a, int h, int s) {
      this.put(a, h, s, Blocks.BARRIER);
   }

   // ---------------------------------------------------------------- what is inside

   private void bed(int a, int s, Block bed) { // its head to the back
      BlockState b = facing(bed, this.front.getOpposite());
      this.put(a, 1, s, b.setValue(BedBlock.PART, BedPart.FOOT));
      this.put(a - 1, 1, s, b.setValue(BedBlock.PART, BedPart.HEAD));
   }

   private void rugs(int from, int to, Block... of) {
      for (int a = from; a <= to; a++) {
         for (int s = -1; s <= 1; s++) {
            if (chance(this.x(a, s), 1, this.z(a, s), 122) < 0.85) {
               this.put(a, 1, s, of[Math.floorMod(a + s, of.length)]);
            }
         }
      }
   }

   private void lamp(int a, int h, double top) {
      this.put(a, h, 0, hanging(Blocks.LANTERN));
      this.k.cloth.rope(this.at(a, h - 0.02, 0), this.at(a, top, 0), 0.0);
   }

   private void barrel(int a, int s) {
      this.put(a, 1, s, of(Blocks.BARREL).setValue(BarrelBlock.FACING, Direction.UP));
   }

   /** A back of hanging cloth, as high as the roof is at each place. */
   private void back(double a, double half, java.util.function.DoubleUnaryOperator roof) {
      int n = (int)Math.round(half * 4.0);
      double wide = 2.0 * half / n;
      for (int i = 0; i < n; i++) {
         double s = -half + wide * i;
         this.k.cloth.sheet(this.at(a, 0.0, s), this.way(0, 0, wide), this.way(0, roof.applyAsDouble(s + wide / 2.0), 0), i / 2 % 2 == 0 ? this.two : this.one);
      }
   }

   // ---------------------------------------------------------------- the kinds

   /** Two sheets over a ridge, a wall a yard high, the doors tied back. */
   Chapter4Tents ridge(Block bed, Block rug) {
      Chapter4Cloth c = this.k.cloth;
      double high = 3.7, end = 3.15;
      for (int side : new int[] {-1, 1}) {
         c.cloth(new Vec3[] {this.at(-end, high, 0), this.at(-end, 2.72, side * 0.95), this.at(-end, 1.85, side * 1.85), this.at(-end, 1.1, side * 2.75)}, this.way(2 * end, 0, 0), 7, 0.22, this.one, this.two);
         c.cloth(new Vec3[] {this.at(-end, 1.16, side * 2.62), this.at(-end, 0.0, side * 2.66)}, this.way(2 * end, 0, 0), 7, 0.0, this.two);
         for (int i = 0; i < 7; i++) { // the edge hangs over the wall in scallops
            c.sheet(this.at(-end + 0.9 * i + 0.1, 1.12, side * 2.78), this.way(0.7, 0, 0), this.way(0, -0.24, side * 0.05), i % 2 == 0 ? this.two : this.one);
         }
         // a door, gathered to its side
         c.sheet(this.at(end, 0.05, side * 2.6), this.way(0.28, 0, side * -0.75), this.way(-0.05, 1.25, 0), this.two);
         c.sheet(this.at(end, 1.2, side * 2.45), this.way(0.2, 0, side * -0.55), this.way(-0.1, 1.1, side * -1.15), this.two);
         for (double a : new double[] {-end - 0.12, end + 0.12}) {
            c.pole(this.at(a, 0, side * 0.9), this.at(a, high + 0.55, side * -0.16));
         }
         for (double a : new double[] {-2.9, 0.0, 2.9}) {
            c.stay(this.at(a, 1.15, side * 2.75), this.at(a * 1.1, 0.0, side * 4.1));
         }
         for (int a = -3; a <= 3; a++) {
            this.wall(a, 1, side * 3);
            this.wall(a, 2, side * 2);
         }
      }
      c.pole(this.at(-end - 0.35, high + 0.02, 0), this.at(end + 0.35, high + 0.02, 0));
      this.back(-end + 0.05, 2.5, s -> Math.abs(s) < 0.95 ? high - Math.abs(s) * 1.03 : 2.72 - (Math.abs(s) - 0.95) * 0.95);
      for (int s = -2; s <= 2; s++) {
         this.wall(-3, 1, s);
         this.wall(-3, 2, s);
      }
      this.rugs(-2, 2, rug, Blocks.LIGHT_GRAY_CARPET);
      this.bed(-1, -2, bed);
      this.bed(-1, 2, Blocks.WHITE_BED);
      this.barrel(1, 2);
      this.put(1, 2, 2, Blocks.CANDLE);
      this.put(1, 1, -2, Blocks.CRAFTING_TABLE);
      this.lamp(0, 3, 3.5);
      return this;
   }

   /** Round, on one pole, with a cap and a pennant: sixteen gores. */
   Chapter4Tents bell(Block bed, Block rug) {
      Chapter4Cloth c = this.k.cloth;
      double[] r = {3.55, 2.75, 2.0, 1.35, 0.75, 0.16}, y = {1.25, 1.85, 2.55, 3.3, 4.15, 5.1};
      int n = 16;
      for (int i = 0; i < n; i++) {
         double w = Math.PI * 2.0 * (i + 0.5) / n, half = Math.sin(Math.PI / n);
         Vec3 side = this.way(-Math.sin(w), 0, Math.cos(w));
         Block of = i % 2 == 0 ? this.one : this.two;
         for (int j = 0; j + 1 < r.length; j++) {
            double wide = 2.0 * half * (r[j] * 0.62 + r[j + 1] * 0.38);
            Vec3 foot = this.at(Math.cos(w) * r[j], y[j], Math.sin(w) * r[j]), head = this.at(Math.cos(w) * r[j + 1], y[j + 1], Math.sin(w) * r[j + 1]);
            c.sheet(foot.subtract(side.scale(wide / 2.0)), side.scale(wide), head.subtract(foot), of);
         }
         boolean door = i == 0 || i == n - 1;
         double wide = 2.0 * half * 3.42;
         Vec3 eave = this.at(Math.cos(w) * 3.58, 1.3, Math.sin(w) * 3.58).subtract(side.scale(wide / 2.0));
         c.sheet(eave, side.scale(wide), this.way(0, -0.3, 0), i % 2 == 0 ? this.two : this.one);
         if (!door) {
            Vec3 foot = this.at(Math.cos(w) * 3.4, 0, Math.sin(w) * 3.4).subtract(side.scale(wide / 2.0));
            c.sheet(foot, side.scale(wide), this.way(0, 1.35, 0), this.two);
         }
         if (i % 2 == 0) {
            double b = Math.PI * 2.0 * (i + 1) / n;
            if (i != n - 2 && i != 0 || Math.cos(b) < 0.9) {
               c.stay(this.at(Math.cos(b) * 3.5, 1.3, Math.sin(b) * 3.5), this.at(Math.cos(b) * 4.5, 0, Math.sin(b) * 4.5));
            }
         }
      }
      for (int a = -4; a <= 4; a++) {
         for (int s = -4; s <= 4; s++) {
            double far = Math.hypot(a, s);
            if (far > 2.9 && far < 3.9 && !(a > 2 && Math.abs(s) < 2)) {
               this.wall(a, 1, s);
            }
         }
      }
      c.pole(this.at(0, 0, 0), this.at(0, 6.3, 0), 0.17, Blocks.STRIPPED_SPRUCE_LOG);
      c.sheet(this.at(0, 5.75, 0.08), this.way(0, -0.12, 1.25), this.way(0, 0.45, 0), this.one);
      this.rugs(-1, 2, rug, Blocks.WHITE_CARPET);
      this.put(0, 1, 0, Blocks.SPRUCE_FENCE);
      this.bed(-1, -2, bed);
      this.bed(-1, 2, Blocks.LIGHT_GRAY_BED);
      this.barrel(-2, 0);
      this.put(-2, 2, 0, Blocks.LANTERN);
      return this;
   }

   /** Cloth over three hoops, as on a wagon. */
   Chapter4Tents hoops(Block bed, Block rug) {
      Chapter4Cloth c = this.k.cloth;
      double end = 3.2;
      int n = 9;
      Vec3[] line = new Vec3[n + 1];
      for (int i = 0; i <= n; i++) {
         line[i] = this.hoop(-end, 1.0, i / (double)n);
      }
      c.cloth(line, this.way(2 * end, 0, 0), 7, 0.0, this.one, this.two);
      for (double a : new double[] {-end, 0.0, end}) {
         for (int i = 0; i < n; i++) {
            c.pole(this.hoop(a, a == 0.0 ? 0.97 : 1.02, i / (double)n), this.hoop(a, a == 0.0 ? 0.97 : 1.02, (i + 1.0) / n), 0.13, Blocks.STRIPPED_DARK_OAK_LOG);
         }
      }
      this.back(-end + 0.06, 2.6, s -> 3.25 * Math.sqrt(Math.max(0.05, 1.0 - s * s / 7.5)));
      for (int side : new int[] {-1, 1}) {
         c.sheet(this.at(end, 0.05, side * 2.65), this.way(0.35, 0, side * -0.7), this.way(0, 2.0, side * -0.25), this.two);
         c.stay(this.at(end, 1.9, side * 2.3), this.at(end + 1.0, 0, side * 4.0));
         c.stay(this.at(-end, 1.9, side * 2.3), this.at(-end - 0.7, 0, side * 4.0));
         for (int a = -3; a <= 3; a++) {
            this.wall(a, 1, side * 3);
            this.wall(a, 2, side * 3);
         }
      }
      for (int s = -2; s <= 2; s++) {
         this.wall(-3, 1, s);
         this.wall(-3, 2, s);
      }
      this.rugs(-2, 2, rug, Blocks.LIGHT_GRAY_CARPET);
      this.bed(-1, -2, bed);
      this.bed(-1, 2, Blocks.WHITE_BED);
      this.bed(2, -2, Blocks.LIGHT_GRAY_BED);
      this.barrel(1, 2);
      this.put(2, 1, 2, facing(Blocks.LOOM, this.right.getOpposite()));
      this.lamp(0, 3, 3.2);
      return this;
   }

   private Vec3 hoop(double a, double size, double t) {
      double w = Math.PI * t;
      return this.at(a, 3.3 * size * Math.pow(Math.sin(w), 0.8), -2.74 * size * Math.cos(w));
   }

   /** One sail: its back pegged to the ground, its front on two poles. Somebody sleeps in a hammock under it. */
   Chapter4Tents sail(Block rug) {
      Chapter4Cloth c = this.k.cloth;
      Vec3[] line = {this.at(3.1, 3.35, -3.0), this.at(1.4, 2.75, -3.0), this.at(-0.3, 2.2, -3.0), this.at(-1.9, 1.45, -3.0), this.at(-3.3, 0.35, -3.0)};
      c.cloth(line, this.way(0, 0, 6), 6, 0.35, this.one, this.two);
      for (int i = 0; i < 6; i++) {
         c.sheet(this.at(3.12, 3.33 - 0.35 * Math.sin(Math.PI * (i + 0.5) / 6.0), -3.0 + i + 0.06), this.way(0, 0, 0.88), this.way(0.04, -0.34, 0), i % 2 == 0 ? this.two : this.one);
      }
      for (int side : new int[] {-1, 1}) {
         c.pole(this.at(3.1, 0, side * 3.05), this.at(3.05, 3.9, side * 2.95));
         c.stay(this.at(3.05, 3.5, side * 2.95), this.at(4.7, 0, side * 3.9));
         c.stay(this.at(-3.3, 0.35, side * 2.9), this.at(-4.0, 0, side * 3.3));
         c.pole(this.at(0.2, 0, side * 2.3), this.at(0.2, 2.1, side * 2.3));
      }
      for (int s = -3; s <= 3; s++) {
         this.wall(-3, 1, s);
      }
      for (int i = 0; i < 8; i++) { // the hammock
         Vec3 from = this.at(-0.15, 1.5, -2.3), to = this.at(-0.15, 1.5, 2.3), p = Chapter4Cloth.on(from, to, 0.85, i / 8.0), q = Chapter4Cloth.on(from, to, 0.85, (i + 1) / 8.0);
         c.sheet(p, this.way(0.7 * Math.sin(Math.PI * (i + 0.5) / 8.0) + 0.08, 0, 0), q.subtract(p), i == 1 || i == 6 ? this.two : Blocks.BROWN_WOOL);
      }
      this.rugs(1, 2, rug, Blocks.BROWN_CARPET);
      this.barrel(-2, -2);
      this.put(-2, 1, 2, facing(Blocks.CHEST, this.front));
      this.put(-2, 1, 1, Blocks.LANTERN);
      this.put(2, 1, -2, stair(Blocks.SPRUCE_STAIRS, this.right.getOpposite()));
      return this;
   }

   /** Planks, doors nobody needed any more, and a roof of old copper sheet; a stove inside. */
   Chapter4Tents hut(Block bed) {
      Block[] sheet = {Blocks.WAXED_EXPOSED_CUT_COPPER_SLAB, Blocks.WAXED_WEATHERED_CUT_COPPER_SLAB, Blocks.WAXED_OXIDIZED_CUT_COPPER_SLAB, Blocks.WAXED_EXPOSED_CUT_COPPER_SLAB, Blocks.WAXED_CUT_COPPER_SLAB};
      for (int a = -3; a <= 2; a++) {
         for (int s = -3; s <= 3; s++) {
            boolean post = (a == -3 || a == 2) && Math.abs(s) == 3, wall = a == -3 || Math.abs(s) == 3, face = a == 2;
            int twice = 11 - (4 - a) / 2, high = twice / 2 - 1;
            for (int h = 1; h < high; h++) {
               if (post) {
                  this.put(a, h, s, along(Blocks.STRIPPED_SPRUCE_LOG, Direction.Axis.Y));
               } else if (wall) {
                  boolean window = h == 2 && a == -1;
                  this.put(a, h, s, window ? of(Blocks.IRON_BARS) : pick(chance(this.x(a, s), h, this.z(a, s), 123), Blocks.SPRUCE_PLANKS, Blocks.DARK_OAK_PLANKS, Blocks.SPRUCE_PLANKS, Blocks.STRIPPED_OAK_WOOD, Blocks.SPRUCE_PLANKS));
               } else if (face && Math.abs(s) == 2) {
                  this.put(a, h, s, Blocks.SPRUCE_PLANKS);
               } else if (face && h == 3) {
                  this.put(a, h, s, along(Blocks.STRIPPED_SPRUCE_LOG, this.right.getAxis()));
               }
            }
         }
      }
      for (int a = -4; a <= 4; a++) { // it falls to the back, and stands out over the door
         for (int s = -4; s <= 4; s++) {
            int twice = 11 - (4 - a) / 2;
            Block of = sheet[(int)(chance(this.x(a - Math.floorMod(a, 2), s), 9, this.z(a, s - Math.floorMod(s, 2)), 124) * sheet.length)];
            this.put(a, twice / 2 - 1, s, twice % 2 == 0 ? of(of) : Math.abs(s) == 3 && a > -3 && a < 3 ? of(of).setValue(net.minecraft.world.level.block.SlabBlock.TYPE, net.minecraft.world.level.block.state.properties.SlabType.DOUBLE) : top(of));
         }
      }
      for (int side : new int[] {-1, 1}) {
         this.k.cloth.pole(this.at(3.9, 0, side * 3.7), this.at(3.9, 4.45, side * 3.7), 0.17, Blocks.STRIPPED_SPRUCE_LOG);
         this.put(2, 1, side * 2, Blocks.SPRUCE_PLANKS);
      }
      this.k.cloth.sheet(this.at(2.56, 2.0, -1.45), this.way(0, 0, 0.95), this.way(0.12, -1.8, 0), this.one); // a curtain for a door, half drawn
      for (int h = 4; h <= 7; h++) { // the stove's pipe
         this.put(-2, h, 2, h == 7 ? of(Blocks.CAMPFIRE) : of(Blocks.DEEPSLATE_TILE_WALL));
      }
      this.put(-2, 1, 2, facing(Blocks.BLAST_FURNACE, this.right.getOpposite()));
      this.put(-2, 2, 2, Blocks.DEEPSLATE_TILE_WALL);
      this.put(-2, 3, 2, Blocks.DEEPSLATE_TILE_WALL);
      this.bed(-1, -2, bed);
      this.barrel(1, 2);
      this.put(1, 2, 2, Blocks.LANTERN);
      this.put(3, 1, 3, log());
      this.put(3, 1, -3, Blocks.BARREL);
      this.put(3, 2, -3, Blocks.POTTED_AZURE_BLUET);
      return this;
   }

   private BlockState log() {
      return along(Blocks.SPRUCE_LOG, this.right.getAxis());
   }

   /** Something of their own before the door. */
   void theirs(int a, int s, BlockState b) {
      this.put(a, 1, s, b);
   }

   static BlockState board(Direction way) {
      return of(Blocks.SPRUCE_TRAPDOOR).setValue(TrapDoorBlock.OPEN, true).setValue(TrapDoorBlock.FACING, way);
   }
}
