package com.huntercampaign.chapters;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.Vec3;

/** What stands in the Casting Yard: the cradle and what hangs in it, four furnaces and their runs, the round floor, the camp, the heap, the house on the ledge, and the old foundry in the hill. */
final class Chapter4Works extends Chapter4Shape {
   /** What stands in the cradle: under sailcloth; the bare mould; knocked out; broken; silent for good. */
   static final int VEILED = 0, BARE = 1, OPEN = 2, BROKEN = 3, SILENT = 4;
   /** The radius of the thing at each height over its foot. */
   private static final double[] PROFILE = {9.3, 9.0, 8.4, 7.8, 7.3, 6.9, 6.6, 6.35, 6.15, 6.0, 5.85, 5.7, 5.5, 5.1, 4.3, 3.0};
   static final int FOOT = 5, BEAM = 31;
   final int stage, glow;
   final Chapter4Cloth cloth = new Chapter4Cloth();
   /** Which furnaces have run: bits 0 to 3. */
   final int runs;

   Chapter4Works(BlockPos zero, int[] land, int stage, int glow, int runs) {
      super(zero, land);
      this.stage = stage;
      this.glow = glow;
      this.runs = runs;
   }

   void all() {
      this.dig();
      this.floor();
      for (int i = 0; i < 4; i++) {
         this.fire(i);
      }
      this.channels();
      this.cradle();
      this.cast();
      this.heap();
      this.camp();
      this.house();
      this.timber();
      this.gate();
      this.lookout();
      this.foundry();
      this.lamps();
      this.glows();
   }

   // ---------------------------------------------------------------- the round floor

   static double ring(int u, int v) {
      return Math.hypot(u - FU, v - FV);
   }

   /** 1: the ring of the runs, 2: the spokes, 0: neither. */
   static int groove(double u, double v) {
      double x = u - FU, z = v - FV, far = Math.hypot(x, z);
      if (far >= 7.6 && far < 8.7) {
         return 1;
      }
      return far > 2.4 && far < 12.3 && Math.min(Math.abs(x - z), Math.abs(x + z)) < 0.8 ? 2 : 0;
   }

   private void floor() {
      for (int u = FU - 15; u <= FU + 15; u++) {
         for (int v = FV - 15; v <= FV + 15; v++) {
            double far = ring(u, v);
            if (far > 13.6) {
               continue;
            }
            double c = chance(u, 0, v, 61);
            this.set(u, 0, v, far > 12.4 ? of(c > 0.2 ? Blocks.POLISHED_BLACKSTONE_BRICKS : Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS) : groove(u, v) != 0 ? of(Blocks.DEEPSLATE_TILES)
               : far < 1.5 ? of(Blocks.CHISELED_TUFF_BRICKS) : far < 7.6 ? of(c > 0.15 ? Blocks.MUD_BRICKS : Blocks.PACKED_MUD) : of(c > 0.85 ? Blocks.PACKED_MUD : c > 0.12 ? Blocks.BRICKS : Blocks.MUD_BRICKS));
            this.set(u, -1, v, Blocks.STONE);
         }
      }
      for (int i = 0; i < 8; i++) { // fire baskets about it, where nobody walks
         double a = Math.PI * 2 * (i + 0.5) / 8;
         int u = FU + (int)Math.round(Math.cos(a) * 15), v = FV + (int)Math.round(Math.sin(a) * 15);
         if (u < -3) {
            this.basket(u, 1, v);
         }
      }
   }

   private void basket(int u, int h, int v) {
      this.set(u, h, v, Blocks.POLISHED_BLACKSTONE_WALL);
      this.set(u, h + 1, v, of(Blocks.CAMPFIRE));
   }

   // ---------------------------------------------------------------- the furnaces

   private static final Block[][] SKIN = {
      {Blocks.BRICKS, Blocks.BRICKS, Blocks.BRICKS, Blocks.MUD_BRICKS, Blocks.GRANITE}, {Blocks.TUFF_BRICKS, Blocks.TUFF_BRICKS, Blocks.POLISHED_TUFF, Blocks.STONE_BRICKS, Blocks.TUFF},
      {Blocks.POLISHED_BLACKSTONE_BRICKS, Blocks.POLISHED_BLACKSTONE_BRICKS, Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS, Blocks.BLACKSTONE, Blocks.DEEPSLATE_BRICKS},
      {Blocks.BRICKS, Blocks.DEEPSLATE_BRICKS, Blocks.WAXED_WEATHERED_CUT_COPPER, Blocks.MUD_BRICKS, Blocks.COBBLESTONE}};
   private static final Block[] BAND = {Blocks.POLISHED_DEEPSLATE, Blocks.POLISHED_DEEPSLATE, Blocks.WAXED_EXPOSED_CUT_COPPER, Blocks.DEEPSLATE_TILES};
   private static final double[][] BODY = {{6.2, 0.085, 27}, {4.9, 0.05, 32}, {6.4, 0.11, 24}, {5.2, 0.06, 28}};

   private void fire(int i) {
      int cu = FIRES[i][0], cv = FIRES[i][1], to = FIRES[i][2], tall = (int)BODY[i][2];
      Direction out = to > 0 ? S : N;
      for (int h = 0; h <= tall; h++) {
         double lean = i == 3 ? 0.9 * Math.sin(h / 9.0) : 0, wide = BODY[i][0] - h * BODY[i][1] + (h < 2 ? 0.8 : 0) + (h == tall || h == tall - 1 ? 0.8 : 0);
         boolean band = h % 7 == 5;
         for (int a = -9; a <= 9; a++) {
            for (int b = -9; b <= 9; b++) {
               double far = Math.hypot(a - lean, b);
               if (far > wide + (band ? 0.35 : 0)) {
                  continue;
               }
               boolean shaft = far < wide - 1.8 && h > 8;
               this.set(cu + a, h, cv + b, shaft ? h < tall - 3 ? of(Blocks.STONE) : AIR : band ? of(BAND[i]) : pick(chance(cu + a, h, cv + b, 71 + i), SKIN[i]));
            }
         }
      }
      // smoke, and the fire under it
      int at = tall - 4, mid = i == 3 ? 0 : 0;
      for (int a = -1; a <= 1; a++) {
         for (int b = -1; b <= 1; b++) {
            this.set(cu + mid + a, at, cv + b, Blocks.MAGMA_BLOCK);
            this.set(cu + mid + a, at + 1, cv + b, a == 0 || b == 0 ? of(Blocks.CAMPFIRE).setValue(CampfireBlock.SIGNAL_FIRE, true) : of(Blocks.SHROOMLIGHT));
         }
      }
      // the mouth: a vault with the fire behind bars, and the tap under it
      int face = (int)Math.round(BODY[i][0] + 0.5), deep = 4, side = i == 2 ? 2 : 1;
      for (int a = -side - 1; a <= side + 1; a++) {
         for (int h = 3; h <= 8; h++) {
            for (int b = face - deep; b <= face + 1; b++) {
               boolean arch = Math.hypot(a, Math.max(0, h - 5.5)) < side + 0.6;
               int v = cv + to * b;
               if (arch && h < 8) {
                  this.set(cu + a, h, v, b <= face - deep + 1 ? of(chance(a, h, v, 77) > 0.45 ? Blocks.SHROOMLIGHT : Blocks.MAGMA_BLOCK) : h == 3 ? of(Blocks.MAGMA_BLOCK) : b == face - 1 && a % 2 == 0 ? of(Blocks.IRON_BARS) : AIR);
               } else if (b < face) {
                  this.set(cu + a, h, v, of(BAND[i]));
               }
            }
         }
      }
      // the tap: a stone with a plug of clay in it
      for (int a = -2; a <= 2; a++) {
         for (int h = 1; h <= 2; h++) {
            for (int b = face - 2; b <= face; b++) {
               this.set(cu + a, h, cv + to * b, Blocks.POLISHED_BLACKSTONE_BRICKS);
            }
         }
      }
      boolean ran = (this.runs >> i & 1) != 0;
      this.set(cu, 1, cv + to * face, ran ? Blocks.SHROOMLIGHT : Blocks.ORANGE_TERRACOTTA);
      this.set(cu, 2, cv + to * face, Blocks.CHISELED_POLISHED_BLACKSTONE);
      // the bellows on its west side: two boards, a leather bag, a pole to lean on
      int bu = cu - 10, bv = cv + to * 2;
      for (int a = 0; a <= 4; a++) {
         int fat = (4 - a) / 2;
         for (int b = -1; b <= 1; b++) {
            this.set(bu + a, 1, bv + b, Blocks.DARK_OAK_PLANKS);
            for (int h = 2; h <= 2 + fat; h++) {
               this.set(bu + a, h, bv + b, h % 2 == 0 ? Blocks.BROWN_WOOL : Blocks.BROWN_TERRACOTTA);
            }
            this.set(bu + a, 3 + fat, bv + b, Blocks.DARK_OAK_SLAB);
         }
      }
      this.set(bu + 5, 1, bv, along(Blocks.POLISHED_BASALT, Direction.Axis.X));
      this.box(bu - 1, 1, bv - 2, bu - 1, 5, bv - 2, along(Blocks.STRIPPED_SPRUCE_LOG, Direction.Axis.Y));
      this.box(bu - 1, 1, bv + 2, bu - 1, 5, bv + 2, along(Blocks.STRIPPED_SPRUCE_LOG, Direction.Axis.Y));
      this.box(bu - 1, 5, bv - 1, bu - 1, 5, bv + 1, along(Blocks.STRIPPED_SPRUCE_LOG, Direction.Axis.Z));
      this.set(bu - 1, 4, bv, Blocks.CHAIN);
      this.set(bu - 1, 3, bv, Blocks.SPRUCE_FENCE);
      this.set(bu - 1, 2, bv, Blocks.SPRUCE_FENCE);
      // coal and a barrow on the other
      for (int a = 0; a < 4; a++) {
         for (int b = 0; b < 3; b++) {
            double c = chance(cu + a, 1, cv + b, 78);
            if (c > 0.25) {
               this.put(cu + 8 + a, 1, cv + to * (1 + b), of(Blocks.COAL_BLOCK));
               if (c > 0.7 && a > 0 && a < 3) {
                  this.put(cu + 8 + a, 2, cv + to * (1 + b), of(Blocks.COAL_BLOCK));
               }
            }
         }
      }
   }

   /** Where the metal runs: a straight trough from each tap to the ring about the foot of the mould. */
   static boolean channel(int i, int u, int v) {
      int face = (int)Math.round(BODY[i][0] + 0.5) + 1, end = 8;
      int from = FIRES[i][1] + FIRES[i][2] * face, to = -FIRES[i][2] * end;
      return u == FIRES[i][0] && v >= Math.min(from, to) && v <= Math.max(from, to);
   }

   static boolean gutter(int u, int v) {
      double far = Math.hypot(u - CU, v - CV);
      return far >= 13.5 && far < 14.5;
   }

   private void channels() {
      BlockState lava = of(Blocks.LAVA);
      for (int u = -4; u <= 28; u++) {
         for (int v = -30; v <= 30; v++) {
            int run = -1;
            for (int i = 0; i < 4; i++) {
               run = channel(i, u, v) && Math.hypot(u - CU, v) > 13.4 ? i : run;
            }
            boolean ring = gutter(u, v);
            if (run < 0 && !ring) {
               if (Math.hypot(u - CU, v) >= 13.0 && ring(u, v) > 13.6 && (gutter(u + 1, v) || gutter(u - 1, v) || gutter(u, v + 1) || gutter(u, v - 1) || near(u, v))) {
                  this.set(u, 0, v, Blocks.POLISHED_BLACKSTONE_BRICKS);
               }
               continue;
            }
            this.set(u, -1, v, Blocks.POLISHED_BLACKSTONE);
            this.set(u, -2, v, Blocks.STONE);
            boolean hot = run >= 0 && (this.runs >> run & 1) != 0 || ring && this.runs != 0;
            this.set(u, 0, v, hot ? lava : AIR);
            this.set(u, 1, v, AIR);
         }
      }
      for (int i = 0; i < 4; i++) { // a plank over each run
         int v = FIRES[i][2] * -18;
         for (int b = 0; b <= 1; b++) {
            for (int a = -1; a <= 1; a++) {
               this.set(FIRES[i][0] + a, 1, v + b, Blocks.SPRUCE_SLAB);
            }
         }
      }
   }

   private static boolean near(int u, int v) {
      for (int i = 0; i < 4; i++) {
         if (channel(i, u - 1, v) || channel(i, u + 1, v)) {
            return true;
         }
      }
      return false;
   }

   // ---------------------------------------------------------------- the cradle

   private void cradle() {
      BlockState mast = along(Blocks.STRIPPED_DARK_OAK_LOG, Direction.Axis.Y);
      // the plinth
      for (int u = CU - 13; u <= CU + 13; u++) {
         for (int v = -13; v <= 13; v++) {
            double far = Math.hypot(u - CU, v);
            if (far < 13.5) {
               this.set(u, 0, v, Blocks.DEEPSLATE_BRICKS);
               this.set(u, -1, v, Blocks.STONE);
               if (far < 11.6) {
                  this.set(u, 1, v, far > 10.5 ? of(Blocks.POLISHED_DEEPSLATE) : pick(chance(u, 1, v, 81), Blocks.DEEPSLATE_BRICKS, Blocks.DEEPSLATE_BRICKS, Blocks.CRACKED_DEEPSLATE_BRICKS, Blocks.MUD_BRICKS));
               } else if (far < 12.6) {
                  this.set(u, 1, v, Blocks.DEEPSLATE_BRICK_SLAB);
               }
            }
         }
      }
      for (int a : new int[] {-1, 1}) {
         for (int b : new int[] {-1, 1}) {
            int u = CU + a * 15, v = b * 15;
            for (int du = 0; du <= 1; du++) {
               for (int dv = 0; dv <= 1; dv++) {
                  this.box(u + du * -a, -2, v + dv * -b, u + du * -a, BEAM, v + dv * -b, mast);
                  this.set(u + du * -a, 1, v + dv * -b, Blocks.POLISHED_DEEPSLATE);
                  for (int h = 8; h < BEAM; h += 8) { // iron about it
                     this.set(u + du * -a, h, v + dv * -b, Blocks.POLISHED_DEEPSLATE);
                  }
               }
            }
            // struts to the beams above
            this.line(u - a * 2, BEAM - 7, v - b, u - a * 8, BEAM - 1, v - b, along(Blocks.STRIPPED_SPRUCE_LOG, Direction.Axis.X));
            this.line(u - a, BEAM - 7, v - b * 2, u - a, BEAM - 1, v - b * 8, along(Blocks.STRIPPED_SPRUCE_LOG, Direction.Axis.Z));
         }
      }
      // the top: a square of beams with a walk on it, and two that carry
      for (int i = -16; i <= 16; i++) {
         for (int k : new int[] {-15, -14, 14, 15}) {
            this.set(CU + i, BEAM, k, along(Blocks.STRIPPED_DARK_OAK_LOG, Direction.Axis.X));
            this.set(CU + k, BEAM, i, along(Blocks.STRIPPED_DARK_OAK_LOG, Direction.Axis.Z));
            this.put(CU + i, BEAM + 1, k, of(Blocks.SPRUCE_SLAB));
            this.put(CU + k, BEAM + 1, i, of(Blocks.SPRUCE_SLAB));
         }
         if (Math.abs(i) <= 14) {
            for (int k : new int[] {-2, 2}) {
               this.set(CU + i, BEAM, k, along(Blocks.STRIPPED_DARK_OAK_LOG, Direction.Axis.X));
               this.set(CU + i, BEAM + 1, k, along(Blocks.STRIPPED_DARK_OAK_LOG, Direction.Axis.X));
            }
            for (int k = -1; k <= 1; k++) {
               this.put(CU + i, BEAM + 1, k, of(Blocks.SPRUCE_SLAB));
            }
         }
         for (int k : new int[] {-17, 17}) { // a rail
            this.put(CU + i, BEAM + 1, k, i % 4 == 0 ? of(Blocks.SPRUCE_FENCE) : AIR);
         }
      }
      // the way up, on the south-eastern mast
      for (int h = 1; h <= BEAM + 1; h++) {
         this.set(CU + 15, h, 16, of(Blocks.LADDER).setValue(LadderBlock.FACING, S));
      }
      for (int h : new int[] {10, 20}) { // landings about the thing
         for (int i = -13; i <= 13; i++) {
            for (int k : new int[] {-14, 14}) {
               this.put(CU + i, h, k, top(Blocks.SPRUCE_SLAB));
               this.put(CU + k, h, i, top(Blocks.SPRUCE_SLAB));
            }
         }
      }
      // the great crane on top of it, and its jib over the yard
      int cu = CU + 9;
      this.box(cu, BEAM + 1, -1, cu + 1, 54, 0, mast);
      for (int i = -30; i <= 11; i++) {
         int h = 50 + (i < 0 ? -i / 8 : 0);
         this.set(cu + i, h, 0, along(Blocks.STRIPPED_SPRUCE_LOG, Direction.Axis.X));
         this.set(cu + i, h, -1, along(Blocks.STRIPPED_SPRUCE_LOG, Direction.Axis.X));
         if (i % 3 == 0 && i < -2) {
            this.set(cu + i, h + 1, 0, Blocks.SPRUCE_FENCE);
         }
      }
      this.line(cu, 54, 0, cu - 28, 55, 0, of(Blocks.SPRUCE_FENCE));
      this.line(cu + 1, 54, 0, cu + 11, 51, 0, of(Blocks.SPRUCE_FENCE));
      this.box(cu + 9, 46, -1, cu + 11, 49, 1, Blocks.COBBLED_DEEPSLATE);
      for (int h = 34; h <= 52; h++) {
         this.set(cu - 29, h, 0, Blocks.CHAIN);
      }
      this.set(cu - 29, 33, 0, Blocks.POLISHED_DEEPSLATE);
      this.set(cu - 29, 32, 0, hanging(Blocks.LANTERN));
      // the wheel the riggers walk in
      for (int a = -5; a <= 5; a++) {
         for (int b = -5; b <= 5; b++) {
            double far = Math.hypot(a, b);
            if (far < 5.5 && far >= 4.4 || far < 4.4 && (a == 0 || b == 0) && far > 0.5) {
               this.set(cu + 3, BEAM + 7 + a, b, far >= 4.4 ? of(Blocks.DARK_OAK_PLANKS) : of(Blocks.SPRUCE_FENCE));
               if (far >= 4.4) {
                  this.set(cu + 4, BEAM + 7 + a, b, Blocks.DARK_OAK_PLANKS);
               }
            }
         }
      }
   }

   // ---------------------------------------------------------------- what hangs in it

   private static double wide(double h) {
      return h < 0 || h >= PROFILE.length - 1 ? h < 0 ? PROFILE[0] : 0 : PROFILE[(int)h] + (PROFILE[(int)h + 1] - PROFILE[(int)h]) * (h - (int)h);
   }

   private void cast() {
      int top = FOOT + PROFILE.length - 1;
      for (int h = 2; h <= BEAM - 1; h++) {
         for (int u = CU - 13; u <= CU + 13; u++) {
            for (int v = -13; v <= 13; v++) {
               if (Math.hypot(u - CU, v) < 13.4 && this.open(u, h, v)) {
                  this.set(u, h, v, AIR);
               }
            }
         }
      }
      if (this.stage >= OPEN) {
         this.hangs();
      } else {
         this.mould(top);
      }
      // four chains to the beams, whatever it is
      int from = this.stage >= OPEN ? top + 3 : this.stage == BARE ? top + 3 : top + 5;
      for (int a : new int[] {-2, 2}) {
         for (int b : new int[] {-2, 2}) {
            for (int h = from; h < BEAM; h++) {
               this.set(CU + a, h, b, Blocks.CHAIN);
            }
         }
      }
   }

   private void mould(int top) {
      for (int h = 2; h <= top + 2; h++) {
         double wide = (h < FOOT ? PROFILE[0] : h > top - 1 ? 3.6 - (h - top) * 0.9 : wide(h - FOOT)) + 1.7;
         boolean band = (h - 2) % 5 == 3;
         for (int u = CU - 12; u <= CU + 12; u++) {
            for (int v = -12; v <= 12; v++) {
               double far = Math.hypot(u - CU, v);
               if (far > wide + (band ? 0.45 : 0)) {
                  continue;
               }
               double c = chance(u, h, v, 91);
               // the metal climbs from the foot: its glow shows through the vents
               boolean lit = this.glow * 5 >= h - 1 && far > wide - 1.4 && (band ? Math.floorMod((int)Math.round(Math.atan2(v, u - CU) * 12 / Math.PI), 3) == 0 : c > 0.93);
               this.set(u, h, v, lit ? of(Blocks.SHROOMLIGHT) : band ? of(Blocks.POLISHED_DEEPSLATE) : of(c > 0.7 ? Blocks.PACKED_MUD : c > 0.2 ? Blocks.BROWN_TERRACOTTA : Blocks.MUD_BRICKS));
            }
         }
      }
      if (this.stage != VEILED) {
         for (int i = 0; i < 48; i++) { // the sails, rolled up under the beams
            double a = Math.PI * 2 * i / 48;
            this.set(CU + (int)Math.round(Math.cos(a) * 11.5), BEAM - 2, (int)Math.round(Math.sin(a) * 11.5), i % 6 == 0 ? Blocks.BROWN_WOOL : Blocks.WHITE_WOOL);
            this.set(CU + (int)Math.round(Math.cos(a) * 11.5), BEAM - 1, (int)Math.round(Math.sin(a) * 11.5), Blocks.LIGHT_GRAY_WOOL);
         }
         return;
      }
      // sailcloth over all of it, roped twice
      for (int h = 4; h <= top + 5; h++) {
         boolean rope = h == 9 || h == 15;
         for (int u = CU - 15; u <= CU + 15; u++) {
            for (int v = -15; v <= 15; v++) {
               double far = Math.hypot(u - CU, v), turn = Math.atan2(v, u - CU), fold = 0.55 * Math.sin(turn * 11 + h * 0.06) + 0.25 * patch(u, v, 4, 92);
               double wide = (h > top - 2 ? 6.2 - Math.pow(h - top + 2, 1.35) * 0.75 : wide(h - FOOT)) + 3.1 + (rope ? -0.75 : fold) + Math.max(0, 6 - h) * 0.35;
               double in = h > top - 2 ? 2.2 : 1.15;
               if (far <= wide && far > wide - in && (h > 5 || fold > -0.2)) {
                  int panel = Math.floorMod((int)Math.floor(turn * 9 / Math.PI), 18);
                  double c = chance(panel, h / 5, 0, 93);
                  this.set(u, h, v, rope ? of(Blocks.BROWN_WOOL) : of(c > 0.9 ? Blocks.YELLOW_TERRACOTTA : c > 0.82 ? Blocks.BROWN_WOOL : c > 0.45 ? Blocks.WHITE_WOOL : c > 0.18 ? Blocks.LIGHT_GRAY_WOOL : Blocks.WHITE_TERRACOTTA));
               }
            }
         }
      }
   }

   private void hangs() {
      boolean broken = this.stage == BROKEN;
      for (int h = 0; h < PROFILE.length; h++) {
         double wide = PROFILE[h], next = h + 1 < PROFILE.length ? PROFILE[h + 1] : 0;
         for (int u = CU - 11; u <= CU + 11; u++) {
            for (int v = -11; v <= 11; v++) {
               double far = Math.hypot(u - CU, v);
               if (far > wide + (h == 0 || h == 4 || h == 12 ? 0.35 : 0) || far < Math.min(wide - 1.05, next - 0.3) && h < PROFILE.length - 1) {
                  continue;
               }
               double c = patch(u * 1.3, v * 1.3 + h, 4, 95) + 0.6 * chance(u, h, v, 96) - 0.3;
               BlockState state = h == 0 || h == 4 || h == 12 ? of(Blocks.WAXED_CUT_COPPER) : h == 5 || h == 11 ? of(Blocks.GOLD_BLOCK) : of(c > 0.35 ? Blocks.WAXED_EXPOSED_COPPER : Blocks.WAXED_COPPER_BLOCK);
               if (h > 6 && h < 10 && Math.floorMod((int)Math.round(Math.atan2(v, u - CU) * 10 / Math.PI), 4) == 0) {
                  state = of(Blocks.WAXED_CHISELED_COPPER); // pans and candlesticks, pressed into the clay
               }
               if (broken) {
                  // a crack from the rim to the shoulder, and a whole piece out of it
                  double turn = Math.atan2(v, u - CU), crack = Math.abs(turn - 2.75 - 0.12 * Math.sin(h * 1.9));
                  if (u < CU && (crack < 0.34 - h * 0.022 || crack < 0.13 && h < 13)) {
                     continue;
                  }
                  if (crack < 0.5 && c > 0.1) {
                     state = of(Blocks.WAXED_OXIDIZED_CUT_COPPER);
                  }
               }
               this.set(u, FOOT + h, v, state);
            }
         }
      }
      int top = FOOT + PROFILE.length;
      for (int a = -2; a <= 2; a++) { // the crown it hangs by
         for (int b = -2; b <= 2; b++) {
            if (Math.abs(a) == 2 || Math.abs(b) == 2) {
               this.set(CU + a, top + 1, b, Blocks.WAXED_CUT_COPPER);
            }
            if (Math.abs(a) == 2 && Math.abs(b) == 2 || a == 0 && b == 0) {
               this.set(CU + a, top, b, Blocks.WAXED_COPPER_BLOCK);
            }
         }
      }
      if (this.stage == OPEN) { // the tongue
         this.box(CU, FOOT + 5, 0, CU, top - 2, 0, along(Blocks.POLISHED_BASALT, Direction.Axis.Y));
         this.box(CU - 1, FOOT + 1, -1, CU + 1, FOOT + 3, 1, Blocks.POLISHED_DEEPSLATE);
         this.set(CU, FOOT, 0, Blocks.POLISHED_DEEPSLATE);
         this.set(CU, FOOT + 4, 0, Blocks.POLISHED_DEEPSLATE);
      }
      if (broken) { // what fell out lies on the plinth
         int[][] lie = {{2, 2, 0}, {2, 2, 1}, {3, 2, 1}, {3, 2, 2}, {2, 3, 1}, {4, 2, -1}, {5, 2, 3}, {1, 2, -2}, {1, 2, -3}, {3, 2, 5}};
         for (int[] p : lie) {
            this.set(p[0], p[1], p[2], chance(p[0], p[1], p[2], 97) > 0.5 ? Blocks.WAXED_COPPER_BLOCK : Blocks.WAXED_CUT_COPPER);
         }
      }
      if (this.stage == SILENT) { // the tongue is out; a rope goes round the lip
         for (int i = 0; i < 64; i++) {
            double a = Math.PI * 2 * i / 64;
            this.set(CU + (int)Math.round(Math.cos(a) * 10), FOOT + 1, (int)Math.round(Math.sin(a) * 10), Blocks.WHITE_WOOL);
         }
      }
   }

   // ---------------------------------------------------------------- the heap and the book

   private void heap() {
      Block[] metal = {Blocks.RAW_IRON_BLOCK, Blocks.WAXED_EXPOSED_CUT_COPPER, Blocks.IRON_BLOCK, Blocks.WAXED_COPPER_BLOCK, Blocks.RAW_COPPER_BLOCK, Blocks.WAXED_WEATHERED_CUT_COPPER, Blocks.POLISHED_DEEPSLATE, Blocks.RAW_IRON_BLOCK};
      for (int u = -50; u <= -28; u++) {
         for (int v = -28; v <= -8; v++) {
            double far = Math.hypot((u + 37) / 7.0, (v + 19) / 5.5) + 0.12 * patch(u, v, 3, 101), tall = 5.2 * (1 - far);
            for (int h = 1; h <= tall; h++) {
               this.put(u, h, v, pick(chance(u, h, v, 102), metal));
            }
            double c = chance(u, 9, v, 103);
            if (far < 1.25 && c > 0.55 && off(u, v) < -2) {
               BlockState bit = c > 0.95 ? of(Blocks.CAULDRON) : c > 0.9 ? of(Blocks.ANVIL) : c > 0.84 ? of(Blocks.LANTERN) : c > 0.77 ? of(Blocks.IRON_TRAPDOOR) : c > 0.7 ? of(Blocks.HEAVY_WEIGHTED_PRESSURE_PLATE) : c > 0.64 ? of(Blocks.CANDLE)
                  : of(Blocks.IRON_BARS);
               int at = (int)Math.max(0, Math.floor(tall)) + 1;
               if (this.open(u, at, v) && !this.open(u, at - 1, v)) {
                  this.set(u, at, v, bit);
               }
            }
         }
      }
      // the sorter's bench under an awning
      this.box(-32, 1, -11, -28, 1, -11, top(Blocks.SPRUCE_SLAB));
      this.set(-32, 2, -11, Blocks.CAULDRON);
      this.set(-30, 2, -11, Blocks.LANTERN);
      this.awning(-33.0, -14.0, -26.0, -8.2, S, 4.7, 3.9, Blocks.RED_WOOL, Blocks.WHITE_WOOL);
      // the book, by the foot of the road, under a small roof of its own
      this.set(-42, 1, 7, facing(Blocks.LECTERN, N));
      this.awning(-44.0, 4.6, -39.0, 9.6, N, 4.6, 3.8, Blocks.BLUE_WOOL, Blocks.WHITE_WOOL);
   }

   /** A striped cloth on four poles, higher at the back, with a scalloped edge in front. */
   private void awning(double u0, double v0, double u1, double v1, Direction front, double high, double low, Block one, Block two) {
      boolean north = front.getAxis() == Direction.Axis.Z;
      boolean plus = front.getAxisDirection() == Direction.AxisDirection.POSITIVE;
      double long_ = north ? v1 - v0 : u1 - u0, wide = north ? u1 - u0 : v1 - v0;
      int n = (int)Math.round(long_ / 1.15), stripes = (int)Math.round(wide);
      Vec3 along = north ? new Vec3(wide, 0, 0) : new Vec3(0, 0, wide), out = new Vec3(front.getStepX(), 0, front.getStepZ());
      Vec3 back = north ? new Vec3(u0, high, plus ? v0 : v1) : new Vec3(plus ? u0 : u1, high, v0);
      Vec3[] line = new Vec3[n + 1];
      for (int i = 0; i <= n; i++) {
         double t = i / (double)n;
         line[i] = back.add(out.scale(long_ * t)).add(0.0, (low - high) * t - 0.28 * Math.sin(Math.PI * t), 0.0);
      }
      this.cloth.cloth(line, along, stripes, 0.0, one, two);
      Vec3 half = along.scale(0.5 / stripes);
      for (int i = 0; i < stripes * 2; i++) { // the edge
         this.cloth.sheet(line[n].add(half.scale(i + 0.06)), half.scale(0.88), new Vec3(0, i % 2 == 0 ? -0.42 : -0.3, 0).add(out.scale(0.05)), i / 2 % 2 == 0 ? one : two);
      }
      for (double side : new double[] {0.02, 0.98}) {
         Vec3 b = line[0].add(along.scale(side)), f = line[n].add(along.scale(side));
         this.cloth.pole(new Vec3(b.x, 1.0, b.z), b.add(0, 0.35, 0), 0.17, Blocks.STRIPPED_SPRUCE_LOG);
         this.cloth.pole(new Vec3(f.x, 1.0, f.z), f.add(0, 0.35, 0), 0.17, Blocks.STRIPPED_SPRUCE_LOG);
         Vec3 off = along.normalize().scale(side < 0.5 ? -0.9 : 0.9);
         this.cloth.stay(f, new Vec3(f.x, 1.0, f.z).add(off).add(out.scale(0.7)));
      }
   }

   // ---------------------------------------------------------------- where they live

   private void camp() {
      // the long table: u -38 to -24, at v 20
      for (int u = -38; u <= -24; u++) {
         this.set(u, 1, 20, top(Blocks.SPRUCE_SLAB));
         this.set(u, 1, 18, Blocks.SPRUCE_SLAB);
         this.set(u, 1, 22, Blocks.SPRUCE_SLAB);
         if (u % 5 == 0) {
            this.set(u, 2, 20, Blocks.LANTERN);
         } else if (chance(u, 2, 20, 111) > 0.55) {
            this.set(u, 2, 20, chance(u, 2, 21, 111) > 0.5 ? of(Blocks.FLOWER_POT) : of(Blocks.CANDLE).setValue(net.minecraft.world.level.block.CandleBlock.LIT, true));
         }
      }
      // the kitchen: three pots over one long fire, and a roof that no longer leaks
      for (int u : new int[] {-44, -38}) {
         for (int v : new int[] {24, 29}) {
            this.box(u, 1, v, u, 4, v, along(Blocks.STRIPPED_SPRUCE_LOG, Direction.Axis.Y));
         }
      }
      for (int u = -45; u <= -37; u++) {
         for (int v = 23; v <= 30; v++) {
            this.set(u, v < 25 || v > 28 ? 5 : 6, v, chance(u, 5, v, 112) > 0.9 ? of(Blocks.STRIPPED_OAK_WOOD) : of(Blocks.SPRUCE_PLANKS));
         }
      }
      for (int u = -43; u <= -39; u++) {
         this.set(u, 1, 27, u % 2 == 0 ? of(Blocks.CAMPFIRE) : of(Blocks.COBBLED_DEEPSLATE));
         this.set(u, 2, 27, u % 2 == 0 ? of(Blocks.CAULDRON) : AIR);
      }
      this.set(-43, 1, 25, Blocks.BARREL);
      this.set(-42, 1, 25, Blocks.CRAFTING_TABLE);
      // five places to sleep, along the southern and western foot of the cliffs
      new Chapter4Tents(this, -20, 34, N, Blocks.ORANGE_WOOL, Blocks.WHITE_WOOL).ridge(Blocks.ORANGE_BED, Blocks.RED_CARPET).theirs(4, 2, stair(Blocks.SPRUCE_STAIRS, S));
      new Chapter4Tents(this, -29, 33, N, Blocks.LIGHT_BLUE_WOOL, Blocks.WHITE_WOOL).hoops(Blocks.LIGHT_BLUE_BED, Blocks.CYAN_CARPET).theirs(4, -2, of(Blocks.POTTED_DANDELION));
      new Chapter4Tents(this, -45, 17, E, Blocks.YELLOW_WOOL, Blocks.WHITE_WOOL).bell(Blocks.YELLOW_BED, Blocks.BROWN_CARPET);
      new Chapter4Tents(this, -47, -6, E, Blocks.GREEN_WOOL, Blocks.WHITE_WOOL).hut(Blocks.GREEN_BED);
      new Chapter4Tents(this, -15, 24, N, Blocks.PINK_WOOL, Blocks.WHITE_WOOL).sail(Blocks.PINK_CARPET);
      // washing between two of them
      for (double u : new double[] {-25.9, -23.0}) {
         this.cloth.pole(new Vec3(u, 1, 30.5), new Vec3(u, 3.4, 30.5));
      }
      this.cloth.washing(new Vec3(-25.9, 3.2, 30.5), new Vec3(-23.0, 3.2, 30.5), Blocks.WHITE_WOOL, Blocks.LIGHT_BLUE_WOOL, Blocks.RED_WOOL, Blocks.WHITE_WOOL);
      // little cloths over the table
      Block[] gay = {Blocks.RED_WOOL, Blocks.YELLOW_WOOL, Blocks.WHITE_WOOL, Blocks.LIGHT_BLUE_WOOL, Blocks.ORANGE_WOOL};
      Vec3[] mast = {new Vec3(-39.5, 5.2, 16.5), new Vec3(-31, 5.2, 24.5), new Vec3(-22.5, 5.2, 16.5)};
      for (Vec3 p : mast) {
         this.cloth.pole(new Vec3(p.x, 1, p.z), p.add(0, 0.3, 0), 0.17, Blocks.STRIPPED_SPRUCE_LOG);
      }
      this.cloth.bunting(mast[0], mast[1], 0.5, gay);
      this.cloth.bunting(mast[1], mast[2], 0.5, gay);
      this.cloth.bunting(mast[0], mast[2], 0.9, gay);
   }

   /** The house on the ledge: small, well kept, one window that is always lit. */
   private void house() {
      // the ledge is held by a wall, with steps up its eastern side
      for (int i = 0; i < 7; i++) {
         for (int v = -36; v <= -34; v++) {
            this.box(-21 + i, 1, v, -21 + i, 7 - i, v, Blocks.TUFF_BRICKS);
            this.set(-21 + i, 7 - i, v, stair(Blocks.TUFF_BRICK_STAIRS, O));
         }
         this.put(-21 + i, 8 - i, -33, of(Blocks.TUFF_BRICK_WALL));
         this.box(-21 + i, 1, -33, -21 + i, 7 - i, -33, Blocks.TUFF_BRICKS);
      }
      for (int u = -39; u <= -22; u++) {
         for (int h = 1; h <= 7; h++) {
            this.set(u, h, -31, pick(chance(u, h, -31, 121), Blocks.TUFF_BRICKS, Blocks.TUFF_BRICKS, Blocks.STONE_BRICKS, Blocks.MOSSY_STONE_BRICKS));
         }
         this.set(u, 8, -31, u % 4 == 0 ? of(Blocks.TUFF_BRICK_WALL) : of(Blocks.SPRUCE_FENCE));
      }
      for (int u = -38; u <= -22; u++) {
         for (int v = -43; v <= -32; v++) {
            this.set(u, 7, v, chance(u, 7, v, 122) > 0.35 ? Blocks.COARSE_DIRT : Blocks.PODZOL);
         }
      }
      int u0 = -35, u1 = -28, v0 = -42, v1 = -36;
      for (int u = u0; u <= u1; u++) {
         for (int v = v0; v <= v1; v++) {
            boolean wall = u == u0 || u == u1 || v == v0 || v == v1, corner = (u == u0 || u == u1) && (v == v0 || v == v1);
            this.set(u, 7, v, Blocks.SPRUCE_PLANKS);
            for (int h = 8; h <= 11; h++) {
               this.set(u, h, v, corner ? along(Blocks.STRIPPED_SPRUCE_LOG, Direction.Axis.Y) : wall ? of(h == 8 ? Blocks.STONE_BRICKS : Blocks.WHITE_TERRACOTTA) : AIR);
            }
         }
      }
      for (int i = 0; i <= 4; i++) { // the roof, ridge along the cliff
         for (int u = u0 - 1; u <= u1 + 1; u++) {
            this.set(u, 11 + i, v1 + 1 - i, stair(Blocks.DEEPSLATE_TILE_STAIRS, N));
            this.set(u, 11 + i, v0 - 1 + i, stair(Blocks.DEEPSLATE_TILE_STAIRS, S));
            if (i == 4) {
               this.set(u, 15, v0 + 3, Blocks.DEEPSLATE_TILES);
               this.set(u, 16, v0 + 3, Blocks.DEEPSLATE_TILE_SLAB);
            }
            if (i > 0 && (u == u0 || u == u1)) {
               for (int v = v0 + i; v <= v1 - i; v++) {
                  this.set(u, 11 + i, v, Blocks.WHITE_TERRACOTTA);
               }
            }
         }
      }
      BlockState door = facing(Blocks.SPRUCE_DOOR, N);
      this.set(-30, 8, v1, door.setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER));
      this.set(-30, 9, v1, door.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER));
      this.set(-33, 9, v1, Blocks.YELLOW_STAINED_GLASS_PANE);
      this.set(-32, 9, v1, Blocks.YELLOW_STAINED_GLASS_PANE);
      for (int u = -34; u <= -31; u += 3) {
         this.set(u, 9, v1 + 1, of(Blocks.SPRUCE_TRAPDOOR).setValue(TrapDoorBlock.OPEN, true).setValue(TrapDoorBlock.FACING, S));
      }
      this.set(-33, 8, v1 + 1, Blocks.POTTED_AZURE_BLUET);
      this.set(-32, 8, v1 + 1, Blocks.POTTED_ALLIUM);
      this.set(-33, 8, -38, Blocks.CRAFTING_TABLE);
      this.set(-33, 9, -38, Blocks.LANTERN);
      this.set(-34, 8, -41, facing(Blocks.RED_BED, O).setValue(net.minecraft.world.level.block.BedBlock.PART, net.minecraft.world.level.block.state.properties.BedPart.HEAD));
      this.set(-33, 8, -41, facing(Blocks.RED_BED, O).setValue(net.minecraft.world.level.block.BedBlock.PART, net.minecraft.world.level.block.state.properties.BedPart.FOOT));
      this.set(-32, 8, -41, stair(Blocks.SPRUCE_STAIRS, E));
      this.set(-29, 8, -41, Blocks.BOOKSHELF);
      this.set(-29, 9, -41, Blocks.BOOKSHELF);
      this.set(-29, 8, -38, facing(Blocks.FURNACE, O));
      this.set(-28, 12, -40, Blocks.BRICK_WALL);
      for (int h = 12; h <= 17; h++) {
         this.set(-29, h, -41, Blocks.BRICKS);
      }
      this.set(-29, 18, -41, Blocks.CAMPFIRE);
      // a bench outside, where one sees the whole yard
      this.set(-26, 8, -33, stair(Blocks.SPRUCE_STAIRS, N));
      this.set(-25, 8, -33, stair(Blocks.SPRUCE_STAIRS, N));
   }

   /** Beams for the cradle, and a saw pit, in the south-east. */
   private void timber() {
      for (int i = 0; i < 5; i++) {
         for (int h = 1; h <= 3; h++) {
            if (i + h < 7) {
               this.box(34, h, 22 + i, 41, h, 22 + i, along(h == 2 ? Blocks.STRIPPED_SPRUCE_LOG : Blocks.SPRUCE_LOG, Direction.Axis.X));
            }
         }
      }
      this.box(33, 1, 30, 39, 1, 30, along(Blocks.STRIPPED_DARK_OAK_LOG, Direction.Axis.X));
      this.set(35, 2, 30, along(Blocks.STRIPPED_DARK_OAK_LOG, Direction.Axis.X));
      // patterns: wooden rounds the founders turned the clay with
      for (int a = -3; a <= 3; a++) {
         for (int b = 0; b <= 6; b++) {
            double far = Math.hypot(a, b - 3);
            if (far < 3.4 && far > 1.9) {
               this.set(44, 1 + b, -1 + a, Blocks.OAK_PLANKS);
            }
         }
      }
   }

   /** Two posts and a beam where the road comes over the rim: what hangs from it is a frying pan. */
   private void gate() {
      for (int a = -R; a < -46; a++) { // no jumping on the last rise, nor on the way down
         for (int b = road(a) - 2; b <= road(a) + 2; b++) {
            int here = this.high(a, b), up = this.high(a + 1, b) - here, back = this.high(a - 1, b) - here;
            if (a > -R && a != -62 && (up == 1 || back == 1) && this.open(a, here + 1, b)) {
               this.set(a, here + 1, b, stair(Blocks.MUD_BRICK_STAIRS, up == 1 ? E : O));
            }
         }
      }
      int u = -64, v = road(u), h = this.high(u, v);
      for (int side : new int[] {-4, 4}) {
         this.box(u, h - 1, v + side, u, h + 6, v + side, along(Blocks.STRIPPED_SPRUCE_LOG, Direction.Axis.Y));
      }
      this.box(u, h + 6, v - 5, u, h + 6, v + 5, along(Blocks.STRIPPED_SPRUCE_LOG, Direction.Axis.Z));
      this.set(u, h + 5, v, Blocks.CHAIN);
      this.set(u, h + 4, v, facing(Blocks.IRON_TRAPDOOR, E));
      this.set(u, h + 5, v - 2, hanging(Blocks.LANTERN));
      this.set(u, h + 5, v + 2, hanging(Blocks.LANTERN));
      // the view: a flat stone beside the road, with a rail
      for (int a = -61; a <= -57; a++) {
         for (int b = 6; b <= 10; b++) {
            int top = this.high(-60, 8);
            this.box(a, top - 4, b, a, top, b, Blocks.POLISHED_ANDESITE);
            for (int at = top + 1; at < top + 8; at++) {
               this.set(a, at, b, AIR);
            }
         }
      }
   }


   static final int LOOK_U = -71, LOOK_H = 12;

   static int lookV() {
      return road(-69) - 12;
   }

   /** Before the gate: steps of planks up to a stage over the rim, from where the whole yard lies under one. */
   private void lookout() {
      int v1 = lookV() + 4, foot = road(-69), low = this.high(-69, foot - 2);
      BlockState post = along(Blocks.STRIPPED_SPRUCE_LOG, Direction.Axis.Y);
      for (int u = LOOK_U; u <= LOOK_U + 5; u++) {
         for (int v = v1 - 4; v <= v1; v++) {
            for (int h = LOOK_H + 1; h <= LOOK_H + 7; h++) {
               this.set(u, h, v, AIR);
            }
            boolean edge = u == LOOK_U || u == LOOK_U + 5 || v == v1 - 4 || v == v1, corner = (u == LOOK_U || u == LOOK_U + 5) && (v == v1 - 4 || v == v1);
            this.set(u, LOOK_H, v, chance(u, 1, v, 131) > 0.85 ? Blocks.STRIPPED_OAK_WOOD : Blocks.SPRUCE_PLANKS);
            for (int h = this.high(u, v) + 1; h < LOOK_H; h++) {
               this.set(u, h, v, corner ? post : AIR);
            }
            if (edge && !(v == v1 && (u == -69 || u == -68))) {
               this.set(u, LOOK_H + 1, v, corner ? of(Blocks.STRIPPED_SPRUCE_WOOD) : u == LOOK_U + 5 ? of(Blocks.SPRUCE_SLAB) : of(Blocks.SPRUCE_FENCE)); // low on the side of the view
            }
         }
      }
      this.set(LOOK_U, LOOK_H + 2, v1, Blocks.LANTERN);
      this.set(LOOK_U + 5, LOOK_H + 2, v1 - 4, Blocks.LANTERN);
      this.set(LOOK_U + 1, LOOK_H + 1, v1 - 3, stair(Blocks.SPRUCE_STAIRS, O));
      this.set(LOOK_U + 1, LOOK_H + 1, v1 - 2, stair(Blocks.SPRUCE_STAIRS, O));
      for (int h = low + 1, v = v1 + LOOK_H - low; h <= LOOK_H; h++, v--) { // one tread a block
         for (int u : new int[] {-69, -68}) {
            this.set(u, h, v, stair(Blocks.SPRUCE_STAIRS, N));
            for (int d = Math.min(this.high(u, v), h - 1); d < h; d++) {
               this.set(u, d, v, rock(u, d, v));
            }
            for (int up = h + 1; up <= h + 5; up++) {
               this.set(u, up, v, AIR);
            }
         }
         this.steps++;
      }
      // a small cloth against the sun, and the cloths of everybody who came up here before
      Vec3 a = new Vec3(LOOK_U + 0.5, LOOK_H + 4.6, v1 + 0.5), b = new Vec3(LOOK_U + 0.5, LOOK_H + 4.6, v1 - 3.5), c = new Vec3(LOOK_U + 5.5, LOOK_H + 5.0, v1 - 3.5), d = new Vec3(LOOK_U + 5.5, LOOK_H + 5.0, v1 + 0.5);
      for (Vec3 p : new Vec3[] {a, b, c, d}) {
         this.cloth.pole(new Vec3(p.x, LOOK_H + 1, p.z), p, 0.15, Blocks.STRIPPED_SPRUCE_LOG);
      }
      this.cloth.cloth(new Vec3[] {a, a.add(0.85, -0.25, 0), a.add(1.7, -0.3, 0), a.add(2.5, -0.1, 0)}, new Vec3(0, 0, -4), 4, 0.15, Blocks.ORANGE_WOOL, Blocks.WHITE_WOOL);
      this.cloth.bunting(b, c, 0.5, Blocks.RED_WOOL, Blocks.WHITE_WOOL, Blocks.YELLOW_WOOL, Blocks.LIGHT_BLUE_WOOL);
   }

   /** How many steps lead up to it. */
   int steps;

   /** Light without a lamp: what the fires throw on the yard. */
   private void glow(int u, int h, int v, int level) {
      BlockState there = this.get(u, h, v);
      if (there == null || there.isAir()) {
         this.set(u, h, v, of(Blocks.LIGHT).setValue(net.minecraft.world.level.block.LightBlock.LEVEL, level));
      }
   }

   private void glows() {
      for (int i = 0; i < 8; i++) {
         double a = Math.PI * 2 * i / 8;
         this.glow(FU + (int)Math.round(Math.cos(a) * 9), 4, FV + (int)Math.round(Math.sin(a) * 9), 10);
      }
      for (int i = 0; i < 4; i++) {
         int u = FIRES[i][0], v = FIRES[i][1], to = FIRES[i][2];
         this.glow(u, 4, v + to * 10, 15);
         this.glow(u - 5, 3, v + to * 10, 13);
         this.glow(u + 5, 3, v + to * 10, 13);
         this.glow(u, 14, v + to * 9, 12);
         this.glow(u - 8, 20, v, 12);
         this.glow(u, (int)BODY[i][2] + 2, v, 15);
      }
      int[][] more = {{-35, 4, 20, 11}, {-29, 4, 20, 11}, {-42, 3, 24, 11}, {-33, 4, -13, 11}, {-38, 4, -10, 10}, {-40, 4, 4, 10}, {-26, 9, -32, 10}, {-32, 9, -33, 10}, {38, 4, -19, 9}, {36, 4, 14, 9},
         {55, 4, 7, 14}, {58, 4, 14, 14}, {55, 4, 21, 14}, {57, 2, 2, 8}, {72, 0, -12, 13}, {64, 1, -12, 10}, {56, 1, -12, 9}, {64, 1, -4, 9}, {64, 1, -20, 9}, {71, 1, -4, 10}};
      for (int[] m : more) {
         this.glow(m[0], m[1], m[2], m[3]);
      }
   }

   private void lamps() {
      int[][] posts = {{-44, -1}, {-36, 5}, {-34, -6}, {-22, 15}, {-14, -18}, {-10, 18}, {8, -22}, {14, 22}, {32, -4}, {34, 8}, {40, 18}, {-30, 10}, {-40, 12}};
      for (int[] p : posts) {
         if (this.open(p[0], 1, p[1]) && off(p[0], p[1]) < -1) {
            this.box(p[0], 1, p[1], p[0], 3, p[1], Blocks.SPRUCE_FENCE);
            this.set(p[0], 4, p[1], Blocks.LANTERN);
         }
      }
      for (int u = -84; u <= -48; u += 9) { // along the road
         int v = road(u) + (u / 9 % 2 == 0 ? 4 : -4), h = this.high(u, v);
         this.box(u, h + 1, v, u, h + 2, v, Blocks.SPRUCE_FENCE);
         this.set(u, h + 3, v, Blocks.LANTERN);
      }
   }

   // ---------------------------------------------------------------- the old foundry

   static final int DEEP = -3;

   private void foundry() {
      Block[] wall = {Blocks.DEEPSLATE_BRICKS, Blocks.DEEPSLATE_BRICKS, Blocks.CRACKED_DEEPSLATE_BRICKS, Blocks.COBBLED_DEEPSLATE, Blocks.TUFF_BRICKS};
      // the mouth in the cliff
      this.fill(43, 1, 9, 51, 7, 19, 131, wall);
      this.box(40, 1, 12, 52, 4, 16, AIR);
      this.box(40, 5, 13, 52, 5, 15, AIR);
      for (int u = 46; u <= 52; u++) {
         for (int v = 12; v <= 16; v++) {
            this.set(u, 0, v, pick(chance(u, 0, v, 132), Blocks.DEEPSLATE_TILES, Blocks.GRAVEL, Blocks.DEEPSLATE_BRICKS));
         }
      }
      this.set(43, 6, 12, Blocks.CHISELED_DEEPSLATE);
      this.set(43, 6, 16, Blocks.CHISELED_DEEPSLATE);
      this.set(44, 5, 14, hanging(Blocks.SOUL_LANTERN));
      // the hall of moulds
      this.hall(51, 4, 62, 24, 0, 7, wall);
      for (int i = 0; i < 6; i++) { // moulds in the floor, like open graves
         int u = i < 3 ? 53 : 59, v = 6 + i % 3 * 6;
         this.box(u, 0, v, u + 1, 0, v + 2, AIR);
         this.box(u, -1, v, u + 1, -1, v + 2, Blocks.BLACKSTONE);
         this.box(u, -2, v, u + 1, -2, v + 2, Blocks.STONE);
      }
      this.box(56, 1, 8, 57, 2, 8, Blocks.COBBLED_DEEPSLATE);
      this.set(56, 1, 20, Blocks.ANVIL);
      this.set(61, 1, 23, Blocks.CAULDRON);
      this.set(52, 6, 10, hanging(Blocks.SOUL_LANTERN));
      this.set(61, 6, 17, hanging(Blocks.SOUL_LANTERN));
      // the great hearth, three steps lower
      this.hall(51, -23, 75, 0, DEEP, 10, wall);
      this.box(55, DEEP, 1, 59, 5, 3, AIR);
      for (int i = 0; i < 3; i++) {
         for (int u = 55; u <= 59; u++) {
            this.box(u, DEEP - 1, 3 - i, u, -1 - i, 3 - i, Blocks.DEEPSLATE_BRICKS);
            this.set(u, -1 - i + 1, 3 - i, stair(Blocks.DEEPSLATE_BRICK_STAIRS, S));
         }
      }
      for (int u : new int[] {57, 68}) {
         for (int v : new int[] {-18, -7}) {
            this.box(u, DEEP, v, u + 1, 10, v + 1, Blocks.POLISHED_DEEPSLATE);
            this.set(u, 2, v + 2, facing(Blocks.WALL_TORCH, S));
            this.box(u - 1, DEEP + 1, v - 1, u + 2, DEEP + 1, v - 1, Blocks.DEEPSLATE_BRICK_SLAB);
         }
      }
      // the hearth in the eastern wall still has its embers
      for (int v = -17; v <= -6; v++) {
         for (int h = DEEP + 1; h <= 5; h++) {
            double far = Math.hypot((v + 11.5) / 5.6, Math.max(0, h - 1) / 4.6);
            if (far < 1) {
               this.set(76, h, v, AIR);
               this.set(75, h, v, AIR);
               this.set(77, h, v, chance(77, h, v, 133) > 0.5 ? Blocks.MAGMA_BLOCK : Blocks.SHROOMLIGHT);
               this.set(78, h, v, Blocks.BLACKSTONE);
            } else if (far < 1.25) {
               this.set(75, h, v, Blocks.POLISHED_BLACKSTONE_BRICKS);
               this.set(74, h, v, Blocks.POLISHED_BLACKSTONE_BRICKS);
            }
         }
         this.set(76, DEEP, v, chance(76, 0, v, 134) > 0.4 ? Blocks.MAGMA_BLOCK : Blocks.BLACKSTONE);
         this.set(75, DEEP, v, chance(75, 0, v, 134) > 0.7 ? Blocks.MAGMA_BLOCK : Blocks.GRAVEL);
      }
      for (int u = 52; u <= 73; u += 5) {
         for (int v = -21; v <= -2; v += 7) {
            if (chance(u, 10, v, 135) > 0.4) {
               for (int h = 9; h >= 10 - (int)(chance(u, 11, v, 135) * 6); h--) {
                  this.put(u, h, v, of(Blocks.CHAIN));
               }
            }
         }
      }
      // embers in the floor, so that one can see where one stands
      int[][] embers = {{54, -20}, {62, -12}, {72, -21}, {64, -2}, {53, -11}, {71, -3}, {63, -20}};
      for (int[] e : embers) {
         this.set(e[0], DEEP, e[1], Blocks.SHROOMLIGHT);
         this.set(e[0] + 1, DEEP, e[1], Blocks.MAGMA_BLOCK);
         this.set(e[0], DEEP, e[1] + 1, Blocks.BLACKSTONE);
      }
      // the tin, stacked by somebody orderly a hundred years ago
      for (int a = 0; a < 4; a++) {
         for (int b = 0; b < 2; b++) {
            this.set(70 + a, DEEP + 1, -1 - b, Blocks.IRON_BLOCK);
            if (a < 3) {
               this.set(70 + a, DEEP + 2, -1 - b, b == 0 ? of(Blocks.IRON_BLOCK) : of(Blocks.SMOOTH_STONE_SLAB));
            }
         }
      }
   }

   private void hall(int u0, int v0, int u1, int v1, int floor, int roof, Block... wall) {
      for (int u = u0 - 1; u <= u1 + 1; u++) {
         for (int v = v0 - 1; v <= v1 + 1; v++) {
            boolean side = u < u0 || u > u1 || v < v0 || v > v1;
            for (int h = floor - 1; h <= roof + 1; h++) {
               boolean edge = side || h <= floor || h > roof;
               if (edge && this.get(u, h, v) != null && this.get(u, h, v).isAir() && h > floor && h <= roof) {
                  continue; // a way in that is there already
               }
               this.set(u, h, v, !edge ? AIR : h == floor ? pick(chance(u, h, v, 136), Blocks.DEEPSLATE_TILES, Blocks.DEEPSLATE_TILES, Blocks.CRACKED_DEEPSLATE_TILES, Blocks.GRAVEL, Blocks.TUFF) : pick(chance(u, h, v, 137), wall));
            }
         }
      }
      for (int u = u0; u <= u1; u += 5) { // ribs
         this.box(u, roof, v0, u, roof, v1, Blocks.POLISHED_DEEPSLATE);
      }
   }
}
