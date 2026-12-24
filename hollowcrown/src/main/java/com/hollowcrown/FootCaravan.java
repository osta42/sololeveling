package com.hollowcrown;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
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
 * The stranded caravan at the western foot: five wagons of different makes and a handcart drawn into a rough ring
 * round the waygate, the gaps stopped with their own cargo. The boarded wagon at the back carries the lookout's mast.
 * docs/overhaul/outer/camp-foot-a.md.
 */
final class FootCaravan extends FootFrame {
   private static final BlockState WHITE = Blocks.WHITE_WOOL.defaultBlockState(), GRAY = Blocks.LIGHT_GRAY_WOOL.defaultBlockState(), BROWN = Blocks.BROWN_WOOL.defaultBlockState();

   /** A wagon's canvas: whole cloth and weathered cloth. */
   private record Canvas(BlockState block, BlockState worn, BlockState stairs, BlockState wornStairs, BlockState slab, BlockState wornSlab) {
      Canvas(Block block, Block worn, Block stairs, Block wornStairs, Block slab, Block wornSlab) {
         this(block.defaultBlockState(), worn.defaultBlockState(), stairs.defaultBlockState(), wornStairs.defaultBlockState(), slab.defaultBlockState(), wornSlab.defaultBlockState());
      }
   }

   private static final Canvas BONE = new Canvas(Blocks.SMOOTH_SANDSTONE, Blocks.SANDSTONE, Blocks.SMOOTH_SANDSTONE_STAIRS, Blocks.SANDSTONE_STAIRS, Blocks.SMOOTH_SANDSTONE_SLAB, Blocks.SANDSTONE_SLAB);
   private static final Canvas PALE = new Canvas(Blocks.POLISHED_DIORITE, Blocks.DIORITE, Blocks.POLISHED_DIORITE_STAIRS, Blocks.DIORITE_STAIRS, Blocks.POLISHED_DIORITE_SLAB, Blocks.DIORITE_SLAB);

   FootCaravan(Camps.Camp camp) {
      super(camp);
   }

   @Override
   void draw() {
      this.trod(9.6, 0, 2);
      this.path(2.2, -16, 1, -14, 11, -7, 13);
      this.path(2.0, 15, -7, 13, 4, 14, 12);
      this.path(1.6, 0, 23, 0, 8);
      this.path(1.4, 0, -4, 5, -11, 6, -23);
      this.path(1.4, -4, 5, -10, 8, -22, 9);
      this.feather();
      this.waygate();
      this.hearth(6);

      // the ring, from the left of the way in, clockwise as seen from above
      this.tilt(-12, 15, Rotation.CLOCKWISE_180, BONE, 0);
      this.tilt(-16, -4, Rotation.CLOCKWISE_90, PALE, 1);
      this.boarded(-2, -16);
      this.tilt(15, -14, Rotation.NONE, PALE, 2);
      this.dray(17, 1, Rotation.CLOCKWISE_90);
      this.overturned(10, 16, Rotation.NONE);
      this.handcart(13, -7);

      this.breastwork(-14, -11, -9, -14);
      this.breastwork(-18, 4, -18, 6);
      this.breastwork(20, -11, 19, -6);
      this.breastwork(17, 8, 16, 13);

      // two tents to each cluster, close under the wagons that shelter them
      this.pitch(-10, -7, true, true, false, 1);
      this.pitch(-10, 2, true, true, true, 2);
      this.pitch(12, 8, true, false, false, 3);
      this.leanTo(12, 0);

      // the way in: two posts of odd height, a chain's end on one, trophies further out
      for (int side = -1; side <= 1; side += 2) {
         int top = side < 0 ? 4 : 5, u = 4 * side;
         this.on(u, 15, () -> {
            for (int dy = 0; dy <= top; dy++) {
               this.set(u, dy, 15, dy == 0 ? this.s.hearthA : this.s.logOld);
            }
            this.poleBanners.add(this.at(u, top + 1, 15));
            if (top == 5) {
               this.set(3, 5, 15, this.s.fence);
               this.set(3, 4, 15, HANGING);
            }
         });
         this.on(u, 19, () -> {
            for (int dy = 0; dy <= 2; dy++) {
               this.set(u, dy, 19, this.s.fence);
            }
            this.stakes.add(this.at(u, 3, 19));
         });
      }

      this.cargo();
      this.dead(-20, 20, 4);
      this.dead(21, 15, 6);
      this.dead(-21, -13, 5);
      this.trunk(-15, 21, 6);

      this.guard(0, 3);
      this.guard(0, 11);      // watch: the way in
      this.guard(4, -11);     // watch: the back gap
      this.guard(-8, 8);      // watch: the left gap
      this.guard(6, 3);
      this.guard(-5, 2);
      this.guard(8, -8);      // cover: behind the bare wagon
      this.guard(-4, -10);    // cover: under the boarded wagon
      this.guard(6, 10);      // ambush: behind the overturned one
      this.guard(-6, 10);
      this.guard(5, -5);
      this.guard(-5, -5);
      this.guard(9, -4);
      this.join();
   }

   /** A long covered wagon, the bed three wide under a tilt of five. ragged: 0 torn on one side, 1 open at the front half, 2 bare bows with rags. */
   private void tilt(int cu, int cv, Rotation turn, Canvas c, int ragged) {
      this.stand(cu, cv, turn, -4, 4, -2, 2);
      this.bed(-4, 4);
      this.wheel(-2, -2, 1);
      if (ragged < 2) {
         this.wheel(-2, 2, 1);
      } else {
         this.chock(-2, 2);
      }
      this.smallWheel(2, -2, 1);
      this.smallWheel(2, 2, 1);
      BlockState panel = this.s.trapdoor.setValue(TrapDoorBlock.OPEN, true);
      for (int side = -1; side <= 1; side += 2) {
         Direction out = side < 0 ? Direction.NORTH : Direction.SOUTH;
         for (int l = -4; l <= 4; l++) {
            if (l == -4 || l >= 0) {
               this.p(l, 3, 2 * side, panel.setValue(TrapDoorBlock.FACING, out));
               if (l != 2 && l != 3) {
                  this.p(l, 2, 2 * side, this.s.slab.setValue(SlabBlock.TYPE, SlabType.TOP)); // the sill it stands on
               }
            }
         }
      }
      for (int l = -4; l <= 3; l++) {
         boolean bow = l == -4 || l == -1 || l == 3;
         for (int w = -2; w <= 2; w++) {
            int aw = Math.abs(w);
            boolean gone = switch (ragged) {
               case 0 -> w > 0 && (l == 1 || l == 2 || l == 0 && aw == 2) || w == 0 && l == 1;
               case 1 -> l >= 1 || l == 0 && w > 0;
               default -> !(w < 0 && (l == -3 || l == -2) || l == 0 && w <= 0 || w == -2 && l == 1);
            };
            boolean wood = gone && bow;
            if (gone && !bow) {
               continue;
            }
            boolean worn = aw == 2 && (l + w & 3) == 0 || this.patch(cu + l, cv + w, 2.5, 331 + cu) > 0.25;
            if (aw == 2) {
               this.p(l, 4, w, wood ? this.s.fence : worn ? c.worn : c.block);
               this.p(l, 5, w, (wood ? this.s.stairs : worn ? c.wornStairs : c.stairs).setValue(StairBlock.FACING, inward(true, w)));
            } else {
               this.p(l, 6, w, wood ? this.s.slab : worn ? c.wornSlab : c.slab);
               if (wood && aw == 1) {
                  this.p(l, 5, w, this.s.slab.setValue(SlabBlock.TYPE, SlabType.TOP));
               }
            }
         }
      }
      if (ragged == 0) {
         // the torn side's cloth hangs down over the wheel
         this.p(1, 4, 2, c.worn);
         this.p(2, 4, 2, c.wornSlab);
      }
      if (ragged < 2) {
         // the closed back end, laced down the middle
         this.p(-4, 5, -1, c.block);
         this.p(-4, 5, 0, c.worn);
         this.p(-4, 5, 1, c.block);
         this.p(-4, 4, -1, c.worn);
         this.p(-4, 4, 1, c.block);
         int[][] load = {{-3, -1, 2}, {-3, 0, 1}, {-3, 1, 2}, {-2, -1, 1}, {-2, 1, 1}, {0, -1, 2}, {1, -1, 1}, {-1, 1, 1}};
         for (int[] b : load) {
            for (int k = 0; k < b[2]; k++) {
               this.p(b[0], 3 + k, b[1], BARREL_UP);
            }
         }
         this.p(1, 3, 1, HAY);
      } else {
         this.p(-3, 3, -1, BARREL_UP);
         this.p(-2, 3, 1, axis(COPPER, Direction.Axis.X));
         this.p(0, 3, 0, COPPER);
         this.p(0, 3, -1, COPPER);
         this.p(-1, 3, -1, BARREL);
      }
      // the driver's board, the pole and yoke let down on the ground
      this.p(4, 3, -1, this.s.slab);
      this.p(4, 3, 0, this.s.slab);
      this.p(4, 3, 1, this.s.slab);
      this.pole(5, 7);
   }

   /** The boarded wagon: a flared house on wheels with a slate roof, a lookout and its mast on top. Along u, its side to the camp. */
   private void boarded(int cu, int cv) {
      this.stand(cu, cv, Rotation.NONE, -4, 4, -2, 2);
      this.bed(-4, 4);
      for (int side = -1; side <= 1; side += 2) {
         this.wheel(-2, 2 * side, 1);
         this.wheel(3, 2 * side, 1);
      }
      BlockState boards = Blocks.SPRUCE_PLANKS.defaultBlockState(), slate = Blocks.DEEPSLATE_TILE_STAIRS.defaultBlockState(), slateSlab = Blocks.DEEPSLATE_TILE_SLAB.defaultBlockState();
      for (int l = -4; l <= 4; l++) {
         for (int w = -2; w <= 2; w++) {
            int aw = Math.abs(w);
            boolean end = Math.abs(l) == 4, door = l == 4 && w == 0;
            if (aw <= 1) {
               for (int dy = 3; dy <= 5; dy++) {
                  this.p(l, dy, w, door && dy <= 4 ? AIR : end || aw == 1 && dy == 3 ? boards : AIR);
               }
               this.p(l, 6, w, this.s.planks);
               this.p(l, 7, w, slateSlab);
            } else {
               boolean post = end || l == 0;
               for (int dy = 4; dy <= 5; dy++) {
                  this.p(l, dy, w, post ? this.s.beam : dy == 4 && (l == -2 || l == 2) ? IRON_BARS : boards);
               }
               this.p(l, 6, w, slate.setValue(StairBlock.FACING, inward(true, w)));
               if (this.free(cu + l, this.base + 3, cv + w)) {
                  this.p(l, 3, w, this.s.stairs.setValue(StairBlock.FACING, inward(true, w)).setValue(StairBlock.HALF, Half.TOP));
               }
            }
         }
      }
      this.p(-3, 3, 0, BARREL_UP);
      this.p(-3, 4, 0, BARREL);
      this.p(-2, 3, 0, this.s.slab);
      this.p(-1, 3, 0, this.s.slab);
      this.p(2, 3, 0, BARREL);
      // steps at the door, a lantern gone cold beside it
      this.p(5, 2, 0, this.s.stairs.setValue(StairBlock.FACING, Direction.WEST));
      this.p(5, 1, 0, this.s.planks);
      this.p(6, 1, 0, this.s.stairs.setValue(StairBlock.FACING, Direction.WEST));
      // the lookout: a railed floor on the roof, a ladder behind, the mast and its two rags
      for (int l = -4; l <= -1; l++) {
         for (int w = -2; w <= 2; w++) {
            this.p(l, 7, w, this.s.planks);
            if (l == -4 || Math.abs(w) == 2 || l == -1 && w != 0) {
               this.p(l, 8, w, this.s.fence);
            }
         }
      }
      for (int dy = 1; dy <= 7; dy++) {
         this.p(-5, dy, 0, dy <= 7 ? LADDER.setValue(LadderBlock.FACING, Direction.WEST) : AIR);
      }
      this.p(-4, 8, 0, AIR);
      this.p(-4, 3, 0, boards);
      for (int dy = 8; dy <= 15; dy++) {
         this.p(-2, dy, 0, dy <= 11 ? this.s.logOld : this.s.fence);
      }
      for (int l = -1; l <= 1; l++) {
         this.p(l, 14, 0, l == 1 ? GRAY : WHITE);
      }
      this.p(-1, 13, 0, WHITE);
      this.p(0, 13, 0, GRAY);
      this.p(-1, 11, 0, this.s.fence);
      this.p(0, 11, 0, this.s.fence);
      this.p(0, 10, 0, HANGING);
      // the garrison's colours on the side that looks at the fire
      for (int l = -1; l <= 1; l += 2) {
         this.wallBanners.add(this.at(cu + l, this.base + 5, cv + 3));
      }
   }

   /** An open freight wagon that broke its front axle: the bed slopes to the ground, its timber and dressed stone slid off the end. */
   private void dray(int cu, int cv, Rotation turn) {
      this.stand(cu, cv, turn, -4, 4, -2, 2);
      this.wheel(-2, -2, 1);
      this.wheel(-2, 2, 1);
      BlockState plank = this.s.planks, slab = this.s.slab;
      for (int w = -1; w <= 1; w++) {
         for (int l = -4; l <= 0; l++) {
            this.p(l, 2, w, plank);
         }
         this.p(-2, 1, w, axis(this.s.logAlt, Direction.Axis.Z));
         this.p(1, 2, w, slab);
         this.p(2, 1, w, plank);
         this.p(3, 1, w, slab);
         this.p(1, 1, w, axis(this.s.beam, Direction.Axis.Z));
      }
      for (int side = -1; side <= 1; side += 2) {
         for (int l = -4; l <= 0; l += 2) {
            if (l != -2) {
               this.p(l, 2, 2 * side, this.s.fence);
               this.p(l, 3, 2 * side, this.s.fence);
            }
         }
      }
      BlockState log = axis(this.s.logAlt, Direction.Axis.X), peeled = axis(Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState(), Direction.Axis.X);
      for (int l = -4; l <= 0; l++) {
         this.p(l, 3, -1, log);
         this.p(l, 3, 0, l == 0 ? AIR : peeled);
         if (l <= -2) {
            this.p(l, 4, -1, peeled);
         }
      }
      this.p(-4, 3, 1, Blocks.STONE_BRICKS.defaultBlockState());
      this.p(-3, 3, 1, Blocks.STONE_BRICKS.defaultBlockState());
      this.p(-4, 4, 1, Blocks.STONE_BRICK_SLAB.defaultBlockState());
      this.ground(4, -1, Blocks.STONE_BRICKS.defaultBlockState());
      this.ground(5, 0, Blocks.STONE_BRICK_SLAB.defaultBlockState());
      this.ground(4, 1, Blocks.CRACKED_STONE_BRICKS.defaultBlockState());
      for (int l = 2; l <= 5; l++) {
         this.ground(l, 3, l == 2 ? peeled : log);
      }
      // the wheel that came off
      this.flatWheel(2, -4);
   }

   /** A wagon on its back, wheels in the air; the cloth it carried has spilled towards the camp. */
   private void overturned(int cu, int cv, Rotation turn) {
      this.stand(cu, cv, turn, -4, 4, -2, 2);
      for (int l = -4; l <= 4; l++) {
         for (int w = -1; w <= 1; w++) {
            this.p(l, 2, w, l == 4 && w == 1 || l == -4 && w == -1 ? AIR : this.s.planks);
            this.down(l, 1, w, w == 0 ? (l & 1) == 0 ? GRAY : BROWN : Math.abs(l) == 4 ? AIR : Blocks.SPRUCE_PLANKS.defaultBlockState());
         }
      }
      this.wheel(-2, -2, 2);
      this.wheel(-2, 2, 2);
      this.smallWheel(2, 2, 2);
      for (int w = -1; w <= 1; w++) {
         this.p(-2, 3, w, axis(this.s.beam, Direction.Axis.Z));
         this.p(2, 3, w, axis(this.s.beam, Direction.Axis.Z));
      }
      this.p(2, 3, -2, this.s.fence);
      // under the front end the pole points at the sky
      this.p(4, 3, 0, this.s.fence);
      this.p(5, 3, 0, this.s.fence);
      this.p(5, 4, 0, this.s.fence);
      this.p(5, 2, 0, this.s.logAlt);
      this.ground(5, 0, this.s.logAlt);
      // the tilt crushed flat underneath
      int[][] rag = {{-4, -2}, {-3, -2}, {-1, -2}, {0, -2}, {1, -2}, {3, -2}, {-3, -3}, {0, -3}, {1, -3}, {-4, 2}, {-1, 2}, {0, 2}, {1, 2}};
      for (int[] r : rag) {
         this.ground(r[0], r[1], (r[0] & 1) == 0 ? BONE.slab : BONE.wornSlab);
      }
      this.ground(-2, -4, axis(HAY, Direction.Axis.X));
      this.ground(-3, -5, BROWN);
      this.ground(-1, -4, WHITE);
      this.ground(3, -4, GRAY);
      this.flatWheel(6, -4);
   }

   /** A two-wheeled handcart tipped on its shafts. */
   private void handcart(int cu, int cv) {
      this.stand(cu, cv, Rotation.CLOCKWISE_180, -2, 1, -2, 2);
      this.wheel(0, -2, 1);
      this.wheel(0, 2, 1);
      for (int w = -1; w <= 1; w++) {
         this.p(-1, 2, w, this.s.planks);
         this.p(0, 2, w, w == 0 ? axis(this.s.beam, Direction.Axis.Z) : this.s.planks);
         this.p(1, 2, w, this.s.slab);
         this.p(-2, 3, w, this.s.trapdoor.setValue(TrapDoorBlock.OPEN, true).setValue(TrapDoorBlock.FACING, Direction.WEST));
         this.p(-2, 2, w, this.s.slab.setValue(SlabBlock.TYPE, SlabType.TOP));
      }
      this.p(-1, 3, -1, BARREL_UP);
      this.p(-1, 3, 0, HAY);
      for (int side = -1; side <= 1; side += 2) {
         this.ground(2, side, this.s.logAlt.setValue(net.minecraft.world.level.block.RotatedPillarBlock.AXIS, Direction.Axis.X));
         this.ground(3, side, this.s.slab);
      }
   }

   /** The pole a team was hitched to, and its yoke. */
   private void pole(int from, int to) {
      for (int l = from; l <= to; l++) {
         this.ground(l, 0, axis(this.s.beam, Direction.Axis.X));
      }
      this.ground(to, -1, axis(this.s.logAlt, Direction.Axis.Z));
      this.ground(to, 1, axis(this.s.logAlt, Direction.Axis.Z));
   }

   private void bed(int from, int to) {
      for (int l = from; l <= to; l++) {
         for (int w = -1; w <= 1; w++) {
            this.p(l, 2, w, this.s.planks);
         }
      }
      for (int w = -1; w <= 1; w++) {
         this.p(-2, 1, w, axis(this.s.beam, Direction.Axis.Z));
         this.p(3, 1, w, axis(this.s.beam, Direction.Axis.Z));
      }
   }

   /** Three high, a thin rim rounded off by stairs round an open middle and the hub. dy: its lowest row. */
   private void wheel(int l, int w, int dy) {
      BlockState rim = Blocks.SPRUCE_STAIRS.defaultBlockState(), tread = Blocks.SPRUCE_TRAPDOOR.defaultBlockState().setValue(TrapDoorBlock.OPEN, true);
      for (int side = -1; side <= 1; side += 2) {
         Direction in = side < 0 ? Direction.EAST : Direction.WEST;
         this.p(l + side, dy, w, rim.setValue(StairBlock.FACING, in).setValue(StairBlock.HALF, Half.TOP));
         this.p(l + side, dy + 1, w, tread.setValue(TrapDoorBlock.FACING, in));
         this.p(l + side, dy + 2, w, rim.setValue(StairBlock.FACING, in));
      }
      this.p(l, dy, w, Blocks.SPRUCE_SLAB.defaultBlockState());
      this.p(l, dy + 2, w, Blocks.SPRUCE_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.TOP));
      this.p(l, dy + 1, w, axis(this.s.logOld, Direction.Axis.Z));
      if (dy == 1) {
         for (int k = -1; k <= 1; k++) {
            this.footing(l + k, w);
         }
      }
   }

   private void smallWheel(int l, int w, int dy) {
      for (int k = 0; k <= 1; k++) {
         Direction in = k == 0 ? Direction.EAST : Direction.WEST;
         this.p(l + k, dy, w, Blocks.SPRUCE_STAIRS.defaultBlockState().setValue(StairBlock.FACING, in).setValue(StairBlock.HALF, Half.TOP));
         this.p(l + k, dy + 1, w, Blocks.SPRUCE_STAIRS.defaultBlockState().setValue(StairBlock.FACING, in));
         if (dy == 1) {
            this.footing(l + k, w);
         }
      }
   }

   /** Where a wheel is gone the axle rests on a block of stone. */
   private void chock(int l, int w) {
      this.down(l, 1, w, this.s.hearthA);
      this.p(l, 2, w, axis(this.s.logOld, Direction.Axis.Z));
   }

   private void flatWheel(int l, int w) {
      this.ground(l, w, this.s.logOld);
      for (int k = -1; k <= 1; k += 2) {
         this.ground(l + k, w, Blocks.SPRUCE_SLAB.defaultBlockState());
         this.ground(l, w + k, Blocks.SPRUCE_SLAB.defaultBlockState());
      }
   }

   /** Canvas slung from the freight wagon's side to two poles, bedding and boxes in its shade. */
   private void leanTo(int cu, int cv) {
      this.stand(cu, cv, Rotation.NONE, -1, 2, -2, 2);
      for (int w = -2; w <= 2; w++) {
         boolean worn = (w & 1) == 0;
         this.p(2, 4, w, worn ? this.s.clothWornSlab : this.s.clothSlab);
         this.p(1, 3, w, (worn ? this.s.clothWornSlab : this.s.clothSlab).setValue(SlabBlock.TYPE, SlabType.TOP));
         if (w != 1) {
            this.p(0, 3, w, worn ? this.s.clothWornSlab : this.s.clothSlab);
         }
      }
      for (int w = -2; w <= 2; w += 4) {
         this.p(0, 1, w, this.s.fence);
         this.p(0, 2, w, this.s.fence);
         for (int dy = 1; dy <= 3; dy++) {
            this.p(2, dy, w, this.s.fence);
         }
      }
      this.ground(2, 0, BROWN_C);
      this.ground(1, 0, BROWN_C);
      this.ground(2, 1, BARREL_UP);
      this.ground(2, -1, BARREL_UP);
   }

   /** Cargo dragged between the wagons: stone and barrels below, boards and sharpened stakes on the outer side. */
   private void breastwork(int u0, int v0, int u1, int v1) {
      for (int[] c : this.line(u0, v0, u1, v1)) {
         int u = c[0], v = c[1], h = this.hash(u, 0, v);
         this.on(u, v, () -> {
            this.set(u, 0, v, this.s.hearthA);
            this.set(u, 1, v, h % 5 == 0 ? BARREL : h % 5 == 1 ? this.s.planks : h % 5 == 2 ? this.s.hearthB : this.s.hearthA);
            this.set(u, 2, v, h % 4 == 0 ? this.s.fence : h % 4 == 1 ? BARREL_UP : h % 4 == 2 ? this.s.slab : this.s.planks);
         });
         double d = dist(u, v);
         int ou = (int) Math.round(u + u / d * 1.6), ov = (int) Math.round(v + v / d * 1.6);
         if ((h & 1) == 0 && Math.max(Math.abs(ou), Math.abs(ov)) <= 22) {
            this.on(ou, ov, () -> {
               if (this.free(ou, 1, ov)) {
                  this.set(ou, 0, ov, this.s.logAlt);
                  this.set(ou, 1, ov, this.s.logAlt);
                  this.set(ou, 2, ov, this.s.fence);
               }
            });
         }
      }
   }

   private void cargo() {
      // provisions by the great tilt wagon, copper and boxes by the bare one, a rack and an anvil by the boarded one
      this.on(-12, -3, () -> this.crates(new int[][] {{-12, -3, 1}, {-13, -2, 2}, {-13, -3, 1}}));
      this.on(-12, 6, () -> {
         this.set(-12, 1, 6, HAY);
         this.set(-13, 1, 6, HAY);
         this.set(-13, 2, 6, axis(HAY, Direction.Axis.X));
      });
      this.on(12, -10, () -> {
         this.set(12, 1, -10, COPPER);
         this.set(13, 1, -10, COPPER);
         this.set(13, 2, -10, COPPER);
         this.set(15, 1, -10, BARREL);
      });
      this.on(-7, -12, () -> {
         this.set(-7, 1, -12, this.s.fence);
         this.set(-7, 2, -12, this.s.fence);
         this.set(-8, 2, -12, axis(this.s.logAlt, Direction.Axis.X));
         this.set(-9, 1, -12, this.s.fence);
         this.set(-9, 2, -12, this.s.fence);
      });
      this.on(1, -12, () -> this.set(1, 1, -12, Blocks.DAMAGED_ANVIL.defaultBlockState()));
   }
}
