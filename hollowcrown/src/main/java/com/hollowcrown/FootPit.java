package com.hollowcrown;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;

/**
 * The fighting pit at the southern foot: a rough hole 14 across and three deep to the right of the waygate, dug by hand
 * and shored with stone and posts, a covered stand behind it, a gallery on its far side and a derrick with a cage over
 * it. Tents and stores lie to the left. Two stairs lead out of the pit. docs/overhaul/outer/camp-foot-a.md.
 */
final class FootPit extends FootFrame {
   /** The pit's middle and size. Its floor's top is three below the land. */
   private static final int PU = 14, PV = -5, DEEP = 3;
   private static final double R = 7.0;
   private static final BlockState COBBLE = Blocks.COBBLED_DEEPSLATE.defaultBlockState(), DARK = Blocks.BLACKSTONE.defaultBlockState(), ROUGH = Blocks.COBBLESTONE.defaultBlockState();
   private static final BlockState SPRUCE = Blocks.SPRUCE_PLANKS.defaultBlockState(), SLATE = Blocks.DEEPSLATE_TILE_STAIRS.defaultBlockState(), SLATE_SLAB = Blocks.DEEPSLATE_TILE_SLAB.defaultBlockState();

   FootPit(Camps.Camp camp) {
      super(camp);
   }

   @Override
   void draw() {
      this.trod(8.5, -1, 3);
      this.trod(9.8, PU, PV);
      this.path(1.6, 0, 23, 0, 8);
      this.path(1.5, 0, 8, 9, 8, 14, 6);
      this.path(1.4, 0, -4, 4, -5);
      this.path(1.4, -4, 4, -12, 0, -23, 1);
      this.path(1.3, -2, -4, -7, -9, -11, -22);
      this.feather();
      this.pit();
      this.waygate();
      this.hearth(6);
      this.stands();
      this.gallery();
      this.derrick();
      this.seats();

      this.on(-3, -15, () -> this.commandTent(-3, -15, 3, 3, false));
      this.pitch(-11, 5, true, true, false, 1);
      this.pitch(-12, -5, true, true, true, 2);
      this.pitch(-11, 12, true, true, false, 3);

      this.palisade(-17, 14, -5, 19);
      this.palisade(5, 19, 17, 15);
      this.palisade(-20, -4, -15, -15);
      this.gate();
      this.stores();
      this.dead(-20, 9, 6);
      this.dead(20, 19, 4);
      this.dead(-20, -18, 5);

      this.guard(0, 3);
      this.guard(0, 11);     // watch: the way in
      this.guard(-11, 1);    // watch: the way in from the left
      this.guard(9, -6);     // in the pit, at the foot of the stair
      this.guard(11, -2);    // in the pit
      this.guard(8, 6);      // watch: over the pit's other stair
      this.guard(-5, 2);
      this.guard(-6, -4);
      this.guard(-6, 9);     // cover: behind the stores
      this.guard(4, -9);     // ambush: between the tent and the stand
      this.guard(6, 10);
      this.guard(-7, -8);
      this.guard(-1, -5);
      this.join();
   }

   /** How far inside the pit's edge a place is; the edge is not a true circle. */
   private double inside(int u, int v) {
      return R + 0.45 * this.patch(u, v, 5, 351) - dist(u - PU, v - PV);
   }

   private boolean stair(int u, int v) {
      return Math.abs(u - PU) <= 1 && v > PV && v <= PV + 10 || Math.abs(v - PV) <= 1 && u < PU && u >= PU - 10;
   }

   private BlockState stone(int u, int dy, int v) {
      double t = this.patch(u + 3 * dy, v - 2 * dy, 3, 353);
      return t > 0.25 ? ROUGH : t < -0.3 ? DARK : COBBLE;
   }

   private void pit() {
      for (int u = PU - 9; u <= PU + 9; u++) {
         for (int v = PV - 9; v <= PV + 9; v++) {
            double in = this.inside(u, v);
            int land = this.lie(u, v);
            if (in > 0) {
               for (int dy = 1 - DEEP; dy <= land + 1; dy++) {
                  this.set(u, dy, v, AIR);
               }
               double t = this.patch(u, v, 2.8, 355);
               this.set(u, -DEEP, v, in < 1.2 && t > 0 ? this.s.hearthA : t > 0.3 ? this.s.trodB : t < -0.35 ? Blocks.BROWN_TERRACOTTA.defaultBlockState() : this.s.trodA);
               this.set(u, -DEEP - 1, v, this.s.under);
            } else if (in > -1.45) {
               for (int dy = -DEEP - 1; dy <= land; dy++) {
                  this.set(u, dy, v, this.stone(u, dy, v));
               }
               this.set(u, land + 1, v, AIR);
               if (in > -1.0 && !this.stair(u, v)) {
                  // the lip: a course of stone broken in places, so most of the edge cannot be walked over blind
                  double t = this.patch(u, v, 2.2, 357);
                  this.set(u, land + 1, v, t > 0.35 ? Blocks.COBBLED_DEEPSLATE_SLAB.defaultBlockState() : t < -0.45 ? AIR : this.stone(u, 1, v));
               }
            }
         }
      }
      // shoring: posts set into the wall, proud of the rim, a rail between some of them
      for (int i = 0; i < 11; i++) {
         double a = Math.toRadians(i * 360.0 / 11 + 16);
         int u = PU + (int) Math.round(Math.cos(a) * 7.4), v = PV + (int) Math.round(Math.sin(a) * 7.4);
         if (this.stair(u, v)) {
            continue;
         }
         int top = this.lie(u, v) + (i % 3 == 0 ? 3 : 1);
         for (int dy = -DEEP; dy <= top; dy++) {
            this.set(u, dy, v, this.s.logOld);
         }
         this.set(u, top + 1, v, this.s.fence);
      }
      // the two ways out: stairs three wide cut back into the ground, walled with the same stone
      for (int k = 0; k < DEEP; k++) {
         for (int w = -2; w <= 2; w++) {
            this.step(PU + w, PV + 7 + k, k, Math.abs(w) == 2, Direction.SOUTH);
            this.step(PU - 7 - k, PV + w, k, Math.abs(w) == 2, Direction.WEST);
         }
      }
      // things to put between oneself and a beast: two stumps of stone and the chaining post
      int[][] stubs = {{17, -8, 2}, {18, -8, 1}, {15, -1, 1}};
      for (int[] t : stubs) {
         for (int dy = 1; dy <= t[2]; dy++) {
            this.set(t[0], dy - DEEP, t[1], dy == t[2] ? ROUGH : COBBLE);
         }
      }
      for (int dy = 1; dy <= 3; dy++) {
         this.set(14, dy - DEEP, -6, dy == 3 ? Blocks.POLISHED_BLACKSTONE.defaultBlockState() : this.s.beam);
      }
      this.set(15, 1 - DEEP, -6, axis(CHAIN, Direction.Axis.X));
      this.set(16, 1 - DEEP, -6, axis(CHAIN, Direction.Axis.X));
      // the beasts' cell under the stand, its grate half torn out
      for (int u = 13; u <= 15; u++) {
         for (int v = -15; v <= -12; v++) {
            for (int dy = -DEEP; dy <= 0; dy++) {
               this.set(u, dy, v, dy == -DEEP ? this.s.trodB : dy == 0 ? axis(this.s.beam, Direction.Axis.X) : v == -15 ? DARK : AIR);
            }
         }
         for (int dy = 1 - DEEP; dy < 0; dy++) {
            this.set(u, dy, -13, u == 14 || u == 15 && dy == 1 - DEEP ? AIR : IRON_BARS);
         }
      }
      for (int dy = 1 - DEEP; dy <= 0; dy++) {
         this.set(12, dy, -12, this.s.logOld);
         this.set(16, dy, -12, this.s.logOld);
      }
      this.set(13, 1 - DEEP, -14, Blocks.BONE_BLOCK.defaultBlockState());
   }

   /** One tread of a stair out of the pit, or its side wall. k counts from the pit's edge outward and up. */
   private void step(int u, int v, int k, boolean wall, Direction up) {
      int dy = k + 1 - DEEP, land = this.lie(u, v);
      if (wall) {
         for (int y = -DEEP; y <= land; y++) {
            this.set(u, y, v, this.stone(u, y, v));
         }
         this.set(u, land + 1, v, k == DEEP - 1 ? this.s.logOld : Blocks.COBBLED_DEEPSLATE_SLAB.defaultBlockState());
         return;
      }
      this.set(u, dy - 1, v, COBBLE);
      this.set(u, dy, v, Blocks.COBBLED_DEEPSLATE_STAIRS.defaultBlockState().setValue(StairBlock.FACING, up));
      for (int y = dy + 1; y <= land + 1; y++) {
         this.set(u, y, v, AIR);
      }
   }

   /** The covered stand behind the pit: three rows of benches on a stone foot, a slate roof on tall posts. */
   private void stands() {
      this.stand(14, -13, Rotation.NONE, -5, 5, -5, 0);
      for (int l = -5; l <= 5; l++) {
         boolean end = Math.abs(l) == 5;
         for (int row = 1; row <= 3; row++) {
            int w = -row - (row == 3 ? 1 : 0);
            for (int back = 0; back < (row == 3 ? 2 : 1); back++) {
               int ww = -row - back;
               for (int dy = 1; dy <= row; dy++) {
                  this.p(l, dy, ww, dy == row ? this.s.planks : end ? this.stone(14 + l, dy, -13 + ww) : SPRUCE);
               }
               this.p(l, 0, ww, COBBLE);
            }
         }
         this.p(l, 1, 0, end ? this.s.fence : AIR);
         // the boarded back, and the roof falling away from the pit
         for (int dy = 1; dy <= 6; dy++) {
            this.p(l, dy, -5, l % 5 == 0 ? this.s.logOld : dy == 1 ? this.stone(14 + l, dy, -18) : dy == 6 && Math.abs(l) == 2 ? AIR : dy == 3 ? this.s.planks : SPRUCE);
         }
         if (Math.abs(l) == 1 || Math.abs(l) == 4) {
            this.down(l, 1, -6, this.s.logOld); // raking shores behind it
            this.p(l, 2, -6, this.s.stairs.setValue(StairBlock.FACING, Direction.SOUTH));
         }
         boolean hole = l == 2 || l == 3;
         this.p(l, 7, -5, SLATE_SLAB);
         this.p(l, 7, -4, hole ? AIR : SLATE_SLAB.setValue(SlabBlock.TYPE, SlabType.TOP));
         this.p(l, 8, -3, hole && l == 2 ? AIR : SLATE_SLAB);
         this.p(l, 8, -2, SLATE_SLAB.setValue(SlabBlock.TYPE, SlabType.TOP));
         this.p(l, 9, -1, SLATE_SLAB);
         this.p(l, 8, -1, axis(this.s.beam, Direction.Axis.X));
      }
      for (int l = -5; l <= 5; l += 5) {
         for (int dy = 2; dy <= 7; dy++) {
            this.p(l, dy, -1, this.s.logOld);
         }
         this.p(l, 7, -2, axis(this.s.beam, Direction.Axis.Z));
         this.p(l, 7, -3, axis(this.s.beam, Direction.Axis.Z));
      }
      this.p(-6, 1, -1, this.s.stairs.setValue(StairBlock.FACING, Direction.EAST));
      this.p(2, 7, -1, HANGING);
      // the garrison's colours hang from the front beam
      for (int l = -3; l <= 3; l += 6) {
         this.wallBanners.add(this.at(14 + l, this.base + 8, -13));
      }
   }

   /** A plain gallery on the far side, high on its posts, its front edge out over the pit. */
   private void gallery() {
      this.stand(22, -7, Rotation.NONE, -1, 1, -3, 2);
      for (int w = -3; w <= 2; w++) {
         for (int l = -2; l <= 1; l++) {
            this.p(l, 4, w, l == -2 ? this.s.slab.setValue(SlabBlock.TYPE, SlabType.TOP) : w == 0 && l == 0 ? SPRUCE : this.s.planks);
            boolean edge = l == -2 || l == 1 || w == -3 || w == 2;
            if (edge && !(l == 1 && w == 0) && !(l == -2 && w == 1)) {
               this.p(l, 5, w, this.s.fence);
            }
         }
      }
      for (int l = -1; l <= 1; l += 2) {
         for (int w = -3; w <= 2; w += 5) {
            this.down(l, 3, w, this.s.logOld);
            this.p(l, 5, w, this.s.logOld);
            this.p(l, 6, w, this.s.fence);
            this.p(l, 7, w, this.s.fence);
         }
         this.p(l, 3, -2, this.s.stairs.setValue(StairBlock.FACING, Direction.NORTH).setValue(StairBlock.HALF, Half.TOP));
         this.p(l, 3, 1, this.s.stairs.setValue(StairBlock.FACING, Direction.SOUTH).setValue(StairBlock.HALF, Half.TOP));
      }
      // the ladder stands against its own post in the middle
      this.down(0, 3, 0, this.s.beam);
      for (int dy = 1; dy <= 4; dy++) {
         this.p(1, dy, 0, LADDER.setValue(LadderBlock.FACING, Direction.EAST));
      }
   }

   /** A mast and arm that swung cages over the pit; one still hangs there. */
   private void derrick() {
      int v = -1;
      this.stand(22, v, Rotation.NONE, -1, 1, -1, 1);
      for (int dy = 0; dy <= 10; dy++) {
         this.p(0, dy, 0, this.s.logOld);
      }
      this.p(0, 11, 0, this.s.fence);
      for (int l = -6; l <= 1; l++) {
         this.p(l, 9, 0, axis(this.s.beam, Direction.Axis.X));
      }
      this.p(-1, 8, 0, this.s.stairs.setValue(StairBlock.FACING, Direction.EAST).setValue(StairBlock.HALF, Half.TOP));
      this.p(-1, 10, 0, this.s.fence);
      this.p(-2, 10, 0, this.s.fence);
      for (int[] f : new int[][] {{-1, 0}, {1, 0}, {0, -1}, {0, 1}}) {
         this.p(f[0], 1, f[1], this.s.stairs.setValue(StairBlock.FACING, facingTowards(-f[0], -f[1])));
      }
      // the counterweight
      this.p(1, 8, 0, CHAIN);
      this.p(1, 7, 0, CHAIN);
      this.p(1, 6, 0, COBBLE);
      // the cage, one side burst open
      for (int dy = 5; dy <= 8; dy++) {
         this.p(-5, dy, 0, CHAIN);
      }
      for (int l = -6; l <= -4; l++) {
         for (int w = -1; w <= 1; w++) {
            this.p(l, 4, w, this.s.slab);
            this.p(l, 1, w, this.s.slab.setValue(SlabBlock.TYPE, SlabType.TOP));
            if ((l != -5 || w != 0) && !(l == -6 && w >= 0)) {
               this.p(l, 2, w, IRON_BARS);
               this.p(l, 3, w, IRON_BARS);
            }
         }
      }
      this.p(-6, 2, 1, IRON_BARS);
      this.p(-6, 3, 1, IRON_BARS);
   }

   /** Logs and stones to sit on along the near side. */
   private void seats() {
      int[][] logs = {{8, 3}, {9, 4}, {18, 4}, {19, 3}, {20, 3}};
      for (int[] g : logs) {
         this.on(g[0], g[1], () -> this.set(g[0], 1, g[1], axis(this.s.logAlt, Direction.Axis.X)));
      }
   }

   /** Rough logs with cut points on a footing of stone, uneven, braced from inside. */
   private void palisade(int u0, int v0, int u1, int v1) {
      int i = 0;
      for (int[] c : this.line(u0, v0, u1, v1)) {
         int u = c[0], v = c[1], h = this.hash(u, 0, v), n = i++;
         this.on(u, v, () -> {
            this.set(u, 0, v, COBBLE);
            if (n % 9 == 6) {
               this.set(u, 1, v, this.s.logAlt); // a log broken off
               return;
            }
            int top = 3 + (h % 3 == 0 ? 1 : 0);
            for (int dy = 1; dy <= top; dy++) {
               this.set(u, dy, v, dy == 1 ? this.stone(u, dy, v) : this.patch(u, v, 3, 359) > 0.2 ? this.s.logAlt : this.s.log);
            }
            this.set(u, top + 1, v, this.s.fence);
         });
         if (n % 5 == 2) {
            double d = dist(u, v);
            int iu = (int) Math.round(u - u / d * 1.5), iv = (int) Math.round(v - v / d * 1.5);
            this.on(iu, iv, () -> {
               if (this.free(iu, 1, iv)) {
                  this.set(iu, 1, iv, this.s.logOld);
                  this.set(iu, 2, iv, this.s.fence);
               }
            });
         }
      }
   }

   private void gate() {
      for (int side = -1; side <= 1; side += 2) {
         int u = 4 * side, in = -side;
         this.on(u, 19, () -> {
            for (int dy = 0; dy <= 6; dy++) {
               this.set(u, dy, 19, dy <= 1 ? COBBLE : this.s.logOld);
            }
            this.set(u, 7, 19, this.s.fence);
            this.poleBanners.add(this.at(u, 8, 19));
            this.set(u + in, 6, 19, this.s.stairs.setValue(StairBlock.FACING, facingTowards(-in, 0)).setValue(StairBlock.HALF, Half.TOP));
            this.set(u + in, 5, 19, HANGING);
         });
         this.on(u, 22, () -> {
            for (int dy = 0; dy <= 2; dy++) {
               this.set(u, dy, 22, this.s.fence);
            }
            this.stakes.add(this.at(u, 3, 22));
         });
      }
   }

   private void stores() {
      this.on(-7, 14, () -> this.crates(new int[][] {{-7, 14, 2}, {-6, 14, 1}, {-7, 15, 1}, {-6, 15, 2}}));
      this.on(-14, 1, () -> {
         this.set(-15, 1, 0, HAY);
         this.set(-15, 1, -1, HAY);
         this.set(-15, 2, 0, axis(HAY, Direction.Axis.X));
      });
      // racks of weapons beside the pit's path
      for (int u = 7; u <= 9; u++) {
         int at = u;
         this.on(u, 12, () -> {
            this.set(at, 1, 12, at == 8 ? AIR : this.s.fence);
            this.set(at, 2, 12, axis(this.s.logAlt, Direction.Axis.X));
         });
      }
      // an empty beast cage on the ground, its door open
      this.stand(17, 9, Rotation.NONE, -2, 2, -1, 1);
      for (int l = -2; l <= 2; l++) {
         for (int w = -1; w <= 1; w++) {
            this.down(l, 1, w, this.s.planks);
            boolean corner = Math.abs(l) == 2 && w != 0;
            if (corner || w != 0 || l == 2) {
               this.p(l, 2, w, corner ? this.s.beam : IRON_BARS);
               this.p(l, 3, w, corner ? this.s.beam : IRON_BARS);
            }
            this.p(l, 4, w, w == 0 ? this.s.planks : this.s.slab);
         }
      }
      this.p(-3, 2, 1, this.s.trapdoor.setValue(TrapDoorBlock.OPEN, true).setValue(TrapDoorBlock.FACING, Direction.SOUTH));
   }
}
