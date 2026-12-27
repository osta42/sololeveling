package com.hollowcrown;

import java.util.List;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.ChainBlock;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.VineBlock;
import net.minecraft.world.level.block.WallSignBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

/**
 * The Stone Yard, beside the King's Road (docs/overhaul/VALLEY-JOURNEY.md, section 5): houses taken down to numbered stacks and
 * never sent for. Two gateposts to the road, a treadwheel crane that still holds its load, a second one whose jib came down, one
 * front door propped up on its own, and the counting hut. Behind the hut, out of the way, the doorsteps, set down with care.
 * Story piece e02 belongs on the lectern in the hut ({@link #LECTERN}); it stands empty until the story's code puts it there.
 */
final class ValeSiteStoneYard extends WasteSite {
   private static final Direction N = Direction.NORTH, E = Direction.EAST, S = Direction.SOUTH, W = Direction.WEST;
   private static final Direction.Axis X = Direction.Axis.X, Y = Direction.Axis.Y, Z = Direction.Axis.Z;
   /** dx, blocks over the ground at the middle, dz. The reader stands east of it. */
   static final int[] LECTERN = {-12, 1, 5};
   /** The blocks, in a class of their own: the land asks for its places before the game has any blocks, and in tools that never have them. */
   private static final class Of {
      static final Block TIMBER = Blocks.STRIPPED_DARK_OAK_LOG, POST = Blocks.STRIPPED_SPRUCE_LOG;
      /** One house's stone each: what was cut together stays together, so a stack is of one kind and only its worn stones differ. */
      static final Block[][] HOUSES = {
            {Blocks.STONE_BRICKS, Blocks.STONE_BRICKS, Blocks.POLISHED_ANDESITE, Blocks.CRACKED_STONE_BRICKS, Blocks.MOSSY_STONE_BRICKS},
            {Blocks.POLISHED_DIORITE, Blocks.CALCITE, Blocks.SMOOTH_STONE, Blocks.DIORITE, Blocks.STONE_BRICKS},
            {Blocks.SMOOTH_STONE, Blocks.POLISHED_ANDESITE, Blocks.STONE, Blocks.STONE_BRICKS},
            {Blocks.POLISHED_ANDESITE, Blocks.ANDESITE, Blocks.POLISHED_ANDESITE, Blocks.MOSSY_COBBLESTONE},
            {Blocks.TUFF_BRICKS, Blocks.POLISHED_TUFF, Blocks.TUFF_BRICKS, Blocks.MOSSY_STONE_BRICKS}};
   }

   ValeSiteStoneYard() {
      super("stone-yard");
   }

   @Override
   int clearing() {
      return 2;
   }

   @Override
   List<Guards> companies() {
      WasteHostiles.Who guard = WasteHostiles.who(WasteHostiles.LM + "haunted_guard", EntityType.VINDICATOR);
      return List.of(new Guards(false, WasteHostiles.who(WasteHostiles.LM + "haunted_knight", EntityType.WITHER_SKELETON), guard, guard, WasteHostiles.THRASHER, guard));
   }

   @Override
   void build(WasteKit k) {
      this.floor(k);
      this.gate(k);
      this.stacks(k);
      this.wheelCrane(k);
      this.fallenCrane(k);
      this.doorway(k);
      this.hut(k);
      this.doorsteps(k);
      this.green(k);
      k.guard(0, -4, k.y0 + 1, 4); // the overseer, before the hut
      k.guard(0, 9, k.y0 + 1, -9);
      k.guard(0, -5, k.y0 + 1, -6);
      k.guard(0, 7, k.y0 + 1, -1);
      k.guard(0, -1, k.y0 + 1, 10);
   }

   // ---- the ground

   /** 1 in the middle of the ways that were worn through the yard, 0 beside them. */
   private static double trodden(double x, double z) {
      double[][] ways = {{17, -17, 13, -13}, {13, -13, 5, -6},
 {5, -6, 1, 0}, {1, 0, -6, 5}, {1, 0, 10, 0}, {10, 0, 10, 12}, {-5, 3, -5, 11}, {-5, 11, 9, 10}, {5, -6, -9, -8}, {-9, -8, -10, 1}, {-6, 5, -9, 11}, {-9, 11, -14, 10}};
      double best = 99;
      for (double[] w : ways) {
         double dx = w[2] - w[0], dz = w[3] - w[1], t = Terrain.clamp(((x - w[0]) * dx + (z - w[1]) * dz) / (dx * dx + dz * dz));
         best = Math.min(best, Math.hypot(x - w[0] - t * dx, z - w[1] - t * dz));
      }
      return 1 - Terrain.smooth(1.2, 3.4, best);
   }

   /** A small dip in the middle was filled level when the yard was laid; elsewhere the paving lies on the land as it is. */
   private static int top(WasteKit k, int x, int z) {
      int g = k.g(x, z);
      return g == k.y0 - 1 && z <= 5 && z >= -8 && Math.abs(x) <= 13 ? k.y0 : g;
   }

   /** Setts, gravel and bare earth where people worked, going over into the meadow. Heights stay the land's own. */
   private void floor(WasteKit k) {
      WasteKit.Stuff setts = k.worn(Blocks.STONE_BRICKS, Blocks.ANDESITE, Blocks.COBBLESTONE, Blocks.MOSSY_COBBLESTONE, Blocks.MOSS_BLOCK);
      for (int x = -this.reach; x <= this.reach; x++) {
         for (int z = -this.reach; z <= this.reach; z++) {
            double r = Math.hypot(x, z), way = trodden(x, z), wild = k.noise(x, z, 6, 2), fine = k.noise(x, z, 2.7, 3);
            if (r > 19.4) {
               continue;
            }
            double worn = Math.max(way, 0.72 * (1 - Terrain.smooth(9, 17.5, r))) + 0.34 * wild;
            if (worn < 0.36) {
               continue; // meadow, with what grows on it
            }
            int g = top(k, x, z);
            k.clear(x, z, g + 1, g + 3);
            if (g > k.g(x, z)) {
               k.foot(x, z, g - 1, WasteKit.of(Blocks.COBBLESTONE));
            }
            if (way > 0.55 && worn > 0.62 && fine < 0.62) {
               k.set(x, g, z, setts);
            } else {
               k.set(x, g, z, worn < 0.5 ? fine > 0 ? Blocks.MOSS_BLOCK : Blocks.GRASS_BLOCK : fine > 0.25 ? Blocks.GRAVEL : fine > -0.3 ? Blocks.COARSE_DIRT : wild > 0 ? Blocks.ROOTED_DIRT : Blocks.DIRT_PATH);
            }
         }
      }
   }

   /** Two posts towards the road and what is left of the low wall beside them. */
   private void gate(WasteKit k) {
      int[][] posts = {{11, -15, 4}, {15, -10, 2}};
      for (int[] p : posts) {
         int g = k.g(p[0], p[1]);
         k.foot(p[0], p[1], g + 1, WasteKit.of(Blocks.CHISELED_STONE_BRICKS));
         for (int h = 2; h <= p[2]; h++) {
            k.set(p[0], g + h, p[1], h == p[2] && p[2] < 4 ? Blocks.CRACKED_STONE_BRICKS : Blocks.STONE_BRICKS);
         }
         if (p[2] == 4) {
            k.set(p[0], g + 5, p[1], WasteKit.slab(Blocks.SMOOTH_STONE_SLAB, false));
         } else {
            k.set(p[0], g + p[2] + 1, p[1], Blocks.MOSS_CARPET);
            // its head lies in the grass
            k.foot(17, -8, k.g(17, -8) + 1, WasteKit.of(Blocks.CHISELED_STONE_BRICKS));
            k.set(16, k.g(16, -8) + 1, -8, WasteKit.slab(Blocks.SMOOTH_STONE_SLAB, false));
         }
      }
      // a lamp on an iron arm, on the post that still stands
      int g = k.g(11, -15);
      k.set(11, g + 4, -14, WasteKit.log(Of.TIMBER, Z));
      k.set(11, g + 3, -14, Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
      WasteKit.Stuff wall = k.worn(Blocks.COBBLESTONE, Blocks.STONE_BRICKS, Blocks.MOSSY_COBBLESTONE);
      for (double a = 0; a < 360; a += 1.5) {
         int x = (int) Math.round(18.4 * Math.cos(Math.toRadians(a))), z = (int) Math.round(18.4 * Math.sin(Math.toRadians(a)));
         double left = k.noise(x, z, 7, 5) + 0.25 * Math.cos(Math.toRadians(a + 45)); // more of it towards the road
         if (left < 0.12 || x > 10 && z < -8 && Math.abs(x + z) < 5) {
            continue;
         }
         int b = k.g(x, z);
         k.foot(x, z, b + (left > 0.42 ? 1 : 0), wall);
         k.set(x, b + (left > 0.42 ? 2 : 1), z, left > 0.3 && k.chance(x, b, z) < 0.6 ? WasteKit.slab(Blocks.MOSSY_COBBLESTONE_SLAB, false) : Blocks.MOSS_CARPET.defaultBlockState());
      }
   }

   // ---- the stacks

   private void stacks(WasteKit k) {
      this.stack(k, 13, -6, 17, -2, 5, 1, 3, "1");
      this.stack(k, 13, 0, 17, 3, 4, 0, 1, "2");
      this.stack(k, 13, 6, 16, 9, 3, 3, 0, "4");
      this.stack(k, 1, 13, 6, 17, 5, 2, 2, "7");
      this.stack(k, -7, 13, -2, 16, 4, 1, 1, "9");
      this.stack(k, -17, -9, -14, -5, 4, 4, 1, "12");
      this.stack(k, -3, -18, 2, -14, 4, 0, 0, "3");
      this.stack(k, 4, -15, 7, -12, 3, 3, 3, "5");
      this.stack(k, -3, 1, 0, 3, 2, 2, 2, null);
      this.slates(k);
      this.timbers(k);
      // between the two stacks in the east, at the far end, under a lintel: somebody's own box
      for (int x = 13; x <= 17; x++) {
         k.clear(x, -1, k.g(x, -1) + 1, k.g(x, -1) + 3);
      }
      k.foot(18, -1, k.g(18, -1) + 2, WasteKit.of(Blocks.CALCITE));
      k.chest(17, k.g(17, -1) + 1, -1, W, "cache");
      k.set(17, k.g(17, -1) + 3, -1, WasteKit.log(Of.TIMBER, Z));

      k.set(-3, top(k, -3, 2) + 3, 2, Blocks.LANTERN);
      // stones put down one by one and never picked up again
      for (int[] b : new int[][] {{9, -12, 1}, {10, -12, 1}, {4, -9, 3}, {11, 4, 0}, {-10, -3, 4}, {-11, -3, 4}, {10, 13, 2}, {9, 14, 2}, {-12, 13, 1}, {8, 9, 1}, {-13, -12, 0}, {-12, -12, 0}}) {
         k.foot(b[0], b[1], k.g(b[0], b[1]) + 1, WasteKit.of(Of.HOUSES[b[2]][0]));
         if (k.chance(b[0], 1, b[1]) < 0.4) {
            k.set(b[0], k.g(b[0], b[1]) + 2, b[1], Blocks.MOSS_CARPET);
         }
      }
   }

   /**
    * One house, course on course, each stone two blocks long and every other course laid across. It is lower towards one corner
    * (0 north-west, 1 north-east, 2 south-east, 3 south-west), a block at a time: that is the way up. Its number hangs on the side towards the yard.
    */
   private void stack(WasteKit k, int x0, int z0, int x1, int z1, int high, int house, int corner, String number) {
      Block[] stones = Of.HOUSES[house];
      int base = -999;
      for (int x = x0; x <= x1; x++) {
         for (int z = z0; z <= z1; z++) {
            base = Math.max(base, k.g(x, z));
         }
      }
      int cx = corner == 0 || corner == 3 ? x0 : x1, cz = corner == 0 || corner == 1 ? z0 : z1;
      for (int x = x0; x <= x1; x++) {
         for (int z = z0; z <= z1; z++) {
            k.foot(x, z, base, k.worn(Blocks.COBBLESTONE, Blocks.MOSSY_COBBLESTONE));
            int most = Math.min(high, Math.max(Math.abs(x - cx), Math.abs(z - cz)) + 1), top = 0;
            for (int h = 1; h <= most; h++) {
               boolean across = h % 2 == 0;
               int along = across ? z - z0 : x - x0, row = across ? x : z, stone = Math.floorDiv(along + (h / 2 & 1), 2);
               double luck = (Terrain.hash(stone * 31 + row, h * 17 + x0 * 7 + z0, 7301) & 0xFFFF) / 65536.0;
               if (h == most && h > 1 && most == high && luck < 0.38) {
                  break; // the top course is not full
               }
               if (high >= 4 && h == high - 1 && most > h) {
                  // battens under the upper courses, dark gaps between them
                  if ((x - x0) % 2 == 0) {
                     k.set(x, base + h, z, WasteKit.log((x + z & 4) == 0 ? Blocks.DARK_OAK_LOG : Of.TIMBER, Z));
                     top = h;
                  } else {
                     k.set(x, base + h, z, WasteKit.AIR);
                  }
                  continue;
               }
               k.set(x, base + h, z, stones[(int) (luck * 7919 % 1 * stones.length)]);
               top = h;
            }
            double moss = k.noise(x, z, 3, 6);
            k.set(x, base + top + 1, z, moss > 0.25 ? Blocks.MOSS_CARPET.defaultBlockState() : WasteKit.AIR);
         }
      }
      // creeper down one side
      for (int x = x0; x <= x1; x++) {
         if (k.noise(x, z1, 2.6, 7) > 0) {
            this.vine(k, x, base + 2 + (x & 1), z1 + 1, N);
         }
      }
      if (number != null) {
         Direction to = Math.abs(x0 + x1) > Math.abs(z0 + z1) ? x0 + x1 > 0 ? W : E : z0 + z1 > 0 ? N : S;
         // the board hangs clear of the ground, on a stone that is there
         int x = to == W
 ? x0 - 1 : to == E ? x1 + 1 : (x0 + x1) / 2, z = to == N ? z0 - 1 : to == S ? z1 + 1 : (z0 + z1) / 2;
         if (k.solid(x - to.getStepX(), base + 2, z - to.getStepZ())) {
            this.number(k, x, base + 2, z, to, number);
         }
      }
   }

   private void vine(WasteKit k, int x, int top, int z, Direction on) {
      for (int y = top; y > k.g(x, z) && k.solid(x + on.getStepX(), y, z + on.getStepZ()) && !k.solid(x, y, z); y--) {
         k.set(x, y, z, Blocks.VINE.defaultBlockState().setValue(VineBlock.getPropertyForFace(on), true));
      }
   }

   /** A small pale board with nothing but a number. */
   private void number(WasteKit k, int x, int y, int z, Direction face, String text) {
      CompoundTag tag = new CompoundTag();
      tag.putString("id", "minecraft:sign");
      tag.put("front_text", text(text));
      tag.put("back_text", text(""));
      tag.putBoolean("is_waxed", true);
      k.p.set(x, y, z, Blocks.BIRCH_WALL_SIGN.defaultBlockState().setValue(WallSignBlock.FACING, face), tag);
   }

   private static CompoundTag text(String line) {
      CompoundTag tag = new CompoundTag();
      ListTag list = new ListTag();
      for (String s : new String[] {"", line, "", ""}) {
         list.add(StringTag.valueOf("\"" + s + "\""));
      }
      tag.put("messages", list);
      tag.putString("color", "black");
      tag.putBoolean("has_glowing_text", false);
      return tag;
   }

   /** The roofs: slates on edge, in low rows. */
   private void slates(WasteKit k) {
      for (int x = -9; x <= -6; x++) {
         for (int z = -4; z <= -2; z++) {
            int g = k.g(x, z), h = 1 + (z == -3 ? 1 : 0) - (x == -9 && z != -3 ? 1 : 0);
            if (h > 0) {
               k.foot(x, z, g + h, WasteKit.of(Blocks.DEEPSLATE_TILES));
               k.set(x, g + h + 1, z, k.chance(x, h, z) < 0.55 ? WasteKit.slab(Blocks.DEEPSLATE_TILE_SLAB, false) : WasteKit.AIR);
            }
         }
      }
   }

   /** The roof beams of a street, dark with rain, held by four pegs. */
   private void timbers(WasteKit k) {
      for (int x = 8; x <= 12; x++) {
         for (int row = 0; row < 3; row++) {
            for (int z = 15 + (row > 1 ? 1 : 0); z <= 17 - (row > 0 ? 1 : 0); z++) {
               if (Math.hypot(x, z) > 19.6 || row == 2 && x < 10) {
                  continue;
               }
               int base = k.g(10, 16);
               k.foot(x, z, base, WasteKit.of(Blocks.COARSE_DIRT));
               k.set(x, base + 1 + row, z, WasteKit.log(k.chance(0, row, z) < 0.5 ? Blocks.DARK_OAK_LOG : Of.TIMBER, X));
            }
         }
      }
   }

   // ---- the cranes

   /** The great wheel men walked in, its mast and its jib, and three stones still on the chain. */
   private void wheelCrane(WasteKit k) {
      int g = k.y0;
      // a stone bed under it
      for (int x = 3; x <= 11; x++) {
         for (int z = 3; z <= 9; z++) {
            if (Math.abs(x - 7) == 4 && (z == 3 || z == 9)) {
               continue;
            }
            k.foot(x, z, Math.max(g, k.g(x, z)), k.worn(Blocks.STONE_BRICKS, Blocks.COBBLESTONE, Blocks.MOSSY_COBBLESTONE));
            k.clear(x, z, Math.max(g, k.g(x, z)) + 1, g + 3);
         }
      }
      // mast and jib
      for (int h = 1; h <= 12; h++) {
         k.set(7, g + h, 4, WasteKit.log(Of.TIMBER, Y));
      }
      k.beam(4, g + 1, 4, 6, g + 4, 4, Blocks.DARK_OAK_LOG);
      k.beam(10, g + 1, 4, 8, g + 4, 4, Blocks.DARK_OAK_LOG);
      k.beam(-1, g + 11, 4, 11, g + 11, 4, Of.TIMBER);
      k.beam(6, g + 7, 4, 3, g + 10, 4, Blocks.DARK_OAK_LOG);
      k.beam(8, g + 8, 4, 10, g + 10, 4, Blocks.DARK_OAK_LOG);
      k.set(7, g + 13, 4, WasteKit.slab(Blocks.DARK_OAK_SLAB, false));
      k.set(-2, g + 11, 4, WasteKit.stair(Blocks.DARK_OAK_STAIRS, E));
      // what balances it: a box of rubble
      k.set(11, g + 10, 4, chain(Y));
      for (int x = 10; x <= 12; x++) {
         k.set(x, g + 9, 4, x == 11 ? Blocks.COBBLESTONE.defaultBlockState() : WasteKit.under(Blocks.DARK_OAK_STAIRS, x < 11 ? E : W));
      }
      k.set(11, g + 8, 4, WasteKit.slab(Blocks.DARK_OAK_SLAB, true));
      // the load
      for (int h = 6; h <= 10; h++) {
         k.set(-1, g + h, 4, chain(Y));
      }
      k.set(-1, g + 5, 4, Blocks.CHISELED_STONE_BRICKS);
      for (int x = -2; x <= 0; x++) {
         k.set(x, g + 4, 4, Blocks.POLISHED_DIORITE);
      }
      // the wheel: two rims, treads between them, spokes, an axle on two trestles
      for (int x = -4; x <= 4; x++) {
         for (int h = -4; h <= 4; h++) {
            double d = Math.hypot(x, h);
            boolean rim = d > 2.55 && d < 3.65, spoke = d < 3 && (x == 0 || h == 0);
            if (rim) {
               k.set(7 + x, g + 5 + h, 6, Blocks.DARK_OAK_PLANKS);
               k.set(7 + x, g + 5 + h, 7, k.chance(x, h, 7) < 0.12 && h > 0 ? WasteKit.AIR : Blocks.SPRUCE_PLANKS.defaultBlockState());
               k.set(7 + x, g + 5 + h, 8, Blocks.DARK_OAK_PLANKS);
            } else if (spoke && d > 0) {
               BlockState s = WasteKit.log(Of.POST, x == 0 ? Y : X);
               k.set(7 + x, g + 5 + h, 6, s);
               k.set(7 + x, g + 5 + h, 8, s);
            }
         }
      }
      k.beam(7, g + 5, 5, 7, g + 5, 9, Blocks.DARK_OAK_LOG);
      for (int h = 1; h <= 4; h++) {
         k.set(7, g + h, 9, WasteKit.log(Of.TIMBER, Y));
      }
      k.set(6, g + 1, 9, WasteKit.stair(Blocks.DARK_OAK_STAIRS, E));
      k.set(8, g + 1, 9, WasteKit.stair(Blocks.DARK_OAK_STAIRS, W));
      // the chain from the axle's drum up to the jib
      for (int h = 6; h <= 10; h++) {
         k.set(7, g + h, 5, chain(Y));
      }
      k.set(7, g + 11, 5, WasteKit.log(Of.TIMBER, Z));
      // a lamp for late work
      k.set(3, g + 9, 4, Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
   }

   private static BlockState chain(Direction.Axis axis) {
      return Blocks.CHAIN.defaultBlockState().setValue(ChainBlock.AXIS, axis);
   }

   /** The second crane: its jib has come down across a stack, and nobody has set it up again. */
   private void fallenCrane(WasteKit k) {
      int g = k.y0, x = -8, z = -14;
      for (int dx = -1; dx <= 1; dx++) {
         for (int dz = -1; dz <= 1; dz++) {
            k.foot(x + dx, z + dz, Math.max(g, k.g(x + dx, z + dz)), k.worn(Blocks.COBBLESTONE, Blocks.MOSSY_COBBLESTONE));
            k.clear(x + dx, z + dz, Math.max(g, k.g(x + dx, z + dz)) + 1, g + 3);
         }
      }
      for (int h = 1; h <= 9; h++) {
         k.set(x, g + h, z, WasteKit.log(h == 9 ? Blocks.DARK_OAK_LOG : Of.TIMBER, Y));
      }
      k.beam(x, g + 1, z + 3, x, g + 3, z + 1, Blocks.DARK_OAK_LOG);
      k.beam(x, g + 1, z - 3, x, g + 3, z - 1, Blocks.DARK_OAK_LOG);
      k.beam(x - 3, g + 2, z, x - 1, g + 4, z, Blocks.DARK_OAK_LOG);
      k.foot(x - 3, z, g + 1, WasteKit.of(Blocks.MOSSY_COBBLESTONE));
      // the jib, from the mast's foot over the stack
      k.beam(x + 1, g + 2, z, x + 5, g + 5, z, Of.TIMBER);
      k.beam(x + 5, g + 5, z, x + 11, g + 6, z, Of.TIMBER);
      k.set(x + 12, g + 6, z, WasteKit.stair(Blocks.DARK_OAK_STAIRS, W));
      for (int h = 5; k.g(x + 11, z) + 1 <= g + h && !k.solid(x + 11, g + h, z); h--) {
         k.set(x + 11, g + h, z, chain(Y));
      }
      // the broken stay hangs from the mast
      k.set(x + 1, g + 8, z, WasteKit.log(Blocks.DARK_OAK_LOG, X));
      k.set(x + 1, g + 7, z, chain(Y));
      k.set(x + 1, g + 6, z, chain(Y));
      this.vine(k, x, g + 8, z + 1, N);
   }

   // ---- the front door

   /** Number 9's front door, set up on its own between two props. There is no step under it. */
   private void doorway(WasteKit k) {
      int g = k.y0, z = -4;
      for (int x = -1; x <= 3; x++) {
         k.foot(x, z, x == 1 ? k.g(x, z) : g + 1, WasteKit.of(x == 1 ? Blocks.COARSE_DIRT : Blocks.POLISHED_DIORITE));
         k.clear(x, z, g + (x == 1 ? 1 : 2), g + 6);
         if (x == 1) {
            continue;
         }
         boolean jamb = Math.abs(x - 1) == 1;
         for (int h = 2; h <= 4; h++) {
            k.set(x, g + h, z, jamb ? h == 4 ? Blocks.CHISELED_STONE_BRICKS : Blocks.POLISHED_DIORITE : x == 3 && h == 4 ? Blocks.CRACKED_STONE_BRICKS : Blocks.STONE_BRICKS);
         }
      }
      k.set(1, g + 3, z, WasteKit.slab(Blocks.POLISHED_DIORITE_SLAB, true));
      k.set(1, g + 4, z, Blocks.CHISELED_STONE_BRICKS);
      for (int x = 0; x <= 2; x++) {
         k.set(x, g + 5, z, x == 1 ? Blocks.POLISHED_DIORITE.defaultBlockState() : WasteKit.stair(Blocks.POLISHED_DIORITE_STAIRS, x == 0 ? E : W));
      }
      k.set(-1, g + 5, z, WasteKit.slab(Blocks.STONE_BRICK_SLAB, false));
      this.number(k, 1, g + 4, z - 1, N, "9");
      // two props at its back
      for (int x = -1; x <= 3; x += 4) {
         k.foot(x, z + 3, k.g(x, z + 3), WasteKit.of(Blocks.COBBLESTONE));
         k.beam(x, g + 3, z + 1, x, g + 1, z + 3, Of.POST);
      }
      k.foot(4, z, k.g(4, z) + 1, WasteKit.of(Blocks.CRACKED_STONE_BRICKS)); // broken from its edge
   }

   // ---- the counting hut

   private void hut(WasteKit k) {
      int g = k.y0, x0 = -13, x1 = -7, z0 = 3, z1 = 8;
      WasteKit.Stuff low = k.worn(Blocks.COBBLESTONE, Blocks.STONE_BRICKS, Blocks.MOSSY_COBBLESTONE), pale = k.worn(Blocks.CALCITE, Blocks.CALCITE, Blocks.DIORITE, Blocks.STONE_BRICKS);
      for (int x = x0 - 1; x <= x1 + 1; x++) {
         for (int z = z0 - 1; z <= z1 + 1; z++) {
            boolean in = x > x0 && x < x1 && z > z0 && z < z1, out = x < x0 || x > x1 || z < z0 || z > z1;
            if (out) {
               k.clear(x, z, k.g(x, z) + 1, g + 7);
               continue;
            }
            k.foot(x, z, g, in ? k.worn(Blocks.SPRUCE_PLANKS, Blocks.SPRUCE_PLANKS, Blocks.COARSE_DIRT) : low);
            k.clear(x, z, g + 1, g + 7);
            if (in) {
               continue;
            }
            boolean post = (x == x0 || x == x1 || x == -10) && (z == z0 || z == z1);
            for (int h = 1; h <= 3; h++) {
               k.set(x, g + h, z, post ? WasteKit.log(Blocks.DARK_OAK_LOG, Y) : h == 1 ? low.at(x, g + h, z) : pale.at(x, g + h, z));
            }
         }
      }
      // the gables
      for (int x : new int[] {x0, x1}) {
         for (int z = z0 + 1; z < z1; z++) {
            k.set(x, g + 4, z, pale);
            if (z > z0 + 1 && z < z1 - 1) {
               k.set(x, g + 5, z, pale);
            }
         }
      }
      // the roof: whole towards the back, open at the front corner, where only two rafters are left
      for (int x = x0 - 1; x <= x1 + 1; x++) {
         for (int i = 0; i <= 3; i++) {
            for (int side = 0; side < 2; side++) {
               int z = side == 0 ? z0 - 1 + i : z1 + 1 - i;
               boolean open = side == 1 && x >= -10 + (i + (x & 1)) % 2;
               Direction up = side == 0 ? S : N;
               if (!open) {
                  k.set(x, g + 3 + i, z, WasteKit.stair(k.noise(x, z, 2.5, 8) > 0.35 ? Blocks.COBBLED_DEEPSLATE_STAIRS : Blocks.DEEPSLATE_TILE_STAIRS, up));
               } else if (x == -7 || x == -9) {
                  k.set(x, g + 3 + i, z, WasteKit.stair(Blocks.DARK_OAK_STAIRS, up));
               }
            }
         }
         if (x < -8 || (x & 1) != 0) {
            k.set(x, g + 7, 5, WasteKit.slab(Blocks.DEEPSLATE_TILE_SLAB, false));
            k.set(x, g + 7, 6, x < -9 ? WasteKit.slab(Blocks.DEEPSLATE_TILE_SLAB, false) : WasteKit.AIR);
         }
      }
      k.beam(x0, g + 3, 6, x1, g + 3, 6, Of.TIMBER);
      // the south wall gave way under the hole
      k.clear(-8, z1, g + 2, g + 3);
      k.clear(-9, z1, g + 3, g + 3);
      k.foot(-8, z1 + 1, k.g(-8, z1 + 1) + 1, pale);
      k.set(-9, k.g(-9, z1 + 1) + 1, z1 + 1, WasteKit.slab(Blocks.COBBLESTONE_SLAB, false));
      k.set(-8, g + 1, 7, Blocks.MOSS_CARPET);
      k.set(-8, g, 7, Blocks.MOSS_BLOCK);
      k.set(-9, g, 7, Blocks.MOSS_BLOCK);
      k.set(-9, g + 1, 7, Blocks.FERN);
      // the way in, from the yard; no door hangs in it
      k.clear(x1, 5, g + 1, g + 2);
      k.set(x1, g + 3, 5, WasteKit.log(Of.TIMBER, Z));
      k.set(x1 + 1, top(k, x1 + 1, 5), 5, Blocks.STONE_BRICKS);
      k.set(x1 + 1, g + 2, 7, Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
      k.set(x1 + 1, g + 3, 7, WasteKit.log(Of.TIMBER, X));
      // windows: one to the yard, one to the back, before the desk
      k.set(-11, g + 2, z0, Blocks.GLASS_PANE);
      k.set(-9, g + 2, z0, WasteKit.AIR);
      k.clear(x0, 5, g + 2, g + 2);
      k.clear(x0, 6, g + 2, g + 2);
      k.set(x0 - 1, g + 2, 4, shutter(E, S));
      // what he left: the ledger's stand, the box, his tally
      k.set(LECTERN[0], g + LECTERN[1], LECTERN[2], Blocks.LECTERN.defaultBlockState().setValue(LecternBlock.FACING, E));
      k.set(-12, g + 1, 6, Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.UP));
      k.set(-12, g + 2, 6, Blocks.CANDLE.defaultBlockState().setValue(net.minecraft.world.level.block.CandleBlock.CANDLES, 2));
      k.set(-12, g + 1, 7, Blocks.CHISELED_BOOKSHELF.defaultBlockState().setValue(net.minecraft.world.level.block.HorizontalDirectionalBlock.FACING, E));
      k.set(-12, g + 2, 7, WasteKit.slab(Blocks.SPRUCE_SLAB, false));
      k.chest(-12, g + 1, 4, E, "ruin");
      k.set(-10, g + 1, 7, WasteKit.stair(Blocks.SPRUCE_STAIRS, S));
      k.set(-10, g + 2, 6, Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
      this.vine(k, -12, g + 3, z0 - 1, S);
      this.vine(k, -8, g + 2, z0 - 1, S);
   }

   private static BlockState shutter(Direction fixed, Direction unused) {
      return Blocks.SPRUCE_TRAPDOOR.defaultBlockState().setValue(TrapDoorBlock.FACING, fixed.getOpposite()).setValue(TrapDoorBlock.OPEN, true);
   }

   // ---- behind the hut

   /** One step from each house, in a row, level, each worn hollow in the middle. The only things here that nobody numbered. */
   private void doorsteps(WasteKit k) {
      Block[][] kinds = {{Blocks.STONE_STAIRS, Blocks.STONE_SLAB}, {Blocks.POLISHED_ANDESITE_STAIRS, Blocks.POLISHED_ANDESITE_SLAB}, {Blocks.DIORITE_STAIRS, Blocks.DIORITE_SLAB},
            {Blocks.STONE_BRICK_STAIRS, Blocks.STONE_BRICK_SLAB}, {Blocks.ANDESITE_STAIRS, Blocks.ANDESITE_SLAB}, {Blocks.POLISHED_DIORITE_STAIRS, Blocks.POLISHED_DIORITE_SLAB},
            {Blocks.MOSSY_STONE_BRICK_STAIRS, Blocks.MOSSY_STONE_BRICK_SLAB}};
      for (int z = -4; z <= 11; z++) {
         for (int x = -19; x <= -14; x++) {
            if (Math.hypot(x, z) < 19.6) {
               int g = k.g(x, z);
               k.clear(x, z, g + 1, g + 3);
               k.set(x, g, z, k.chance(x, 0, z) < 0.25 ? Blocks.MOSS_BLOCK : Blocks.GRASS_BLOCK);
            }
         }
      }
      for (int i = 0; i < 7; i++) {
         int z = -2 + 2 * i, g = Math.max(k.g(-18, z), Math.max(k.g(-17, z), k.g(-16, z)));
         if (Math.hypot(-18, z) > 20) {
            continue;
         }
         for (int x = -18; x <= -16; x++) {
            k.foot(x, z, g, WasteKit.of(Blocks.GRAVEL));
         }
         k.set(-18, g + 1, z, WasteKit.stair(kinds[i][0], W));
         k.set(-17, g + 1, z, WasteKit.slab(kinds[i][1], false));
         k.set(-16, g + 1, z, WasteKit.stair(kinds[i][0], E));
      }
   }

   // ---- what has grown since

   private void green(WasteKit k) {
      this.birch(k, 15, 7);
      for (int[] b : new int[][] {{12, -8}, {-4, -15}, {-13, 10}, {8, 12}, {-13, -4}, {17, 4}, {0, 12}}) {
         this.bush(k, b[0], b[1]);
      }
      for (int x = -this.reach; x <= this.reach; x++) {
         for (int z = -this.reach; z <= this.reach; z++) {
            int y = top(k, x, z) + 1;
            BlockState on = k.p.get(x, y - 1, z), here = k.p.get(x, y, z);
            if (Math.hypot(x, z) > 19.4 || on == null || here == null || !here.isAir()) {
               continue;
            }
            double u = k.chance(x, 41, z), lush = k.noise(x, z, 5, 11);
            if (x <= -15 && z >= -3 && z <= 11) {
               // nothing tall between the doorsteps: somebody kept this corner clear for as long as he could
               if (u < 0.3) {
                  k.set(x, y, z, Blocks.MOSS_CARPET);
               }
               continue;
            }
            boolean soil = on.is(Blocks.MOSS_BLOCK)
 || on.is(Blocks.GRASS_BLOCK), poor = on.is(Blocks.COARSE_DIRT) || on.is(Blocks.ROOTED_DIRT);
            if (soil && u < 0.62) {
               if (u < 0.09 && lush > 0 && k.p.get(x, y + 1, z) != null) {
                  k.set(x, y, z, Blocks.LARGE_FERN);
                  k.set(x, y + 1, z, Blocks.LARGE_FERN.defaultBlockState().setValue(DoublePlantBlock.HALF, DoubleBlockHalf.UPPER));
               } else {
                  k.set(x, y, z, u < 0.32 ? Blocks.SHORT_GRASS : u < 0.46 ? Blocks.FERN : u < 0.5 ? Blocks.OXEYE_DAISY : u < 0.54 ? Blocks.CORNFLOWER : u < 0.56 ? Blocks.AZALEA : Blocks.MOSS_CARPET);
               }
            } else if (poor && u < 0.13 || on.is(Blocks.MOSSY_COBBLESTONE) && u < 0.25) {
               k.set(x, y, z, poor && u < 0.09 ? Blocks.SHORT_GRASS : Blocks.MOSS_CARPET);
            }
         }
      }
   }

   private static BlockState leaves(Block b) {
      return b.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true);
   }

   /** A birch that came up through a stack and has begun to push it apart. */
   private void birch(WasteKit k, int x, int z) {
      int g = k.g(x, z);
      for (int h = 0; h <= 8; h++) {
         k.set(x, g + h, z, h == 0 ? Blocks.ROOTED_DIRT.defaultBlockState() : WasteKit.log(Blocks.BIRCH_LOG, Y));
      }
      for (int dx = -2; dx <= 2; dx++) {
         for (int dz = -2; dz <= 2; dz++) {
            for (int h = 6; h <= 10; h++) {
               double d = Math.sqrt(dx * dx + dz * dz + 0.8 * (h - 7.8) * (h - 7.8));
               if (d < 2.5 - 0.7 * k.chance(x + dx, h, z + dz) && !k.solid(x + dx, g + h, z + dz) && Math.hypot(x + dx, z + dz) < 19.8) {
                  k.set(x + dx, g + h, z + dz, leaves(Blocks.BIRCH_LEAVES));
               }
            }
         }
      }
   }

   private void bush(WasteKit k, int x, int z) {
      for (int dx = -1; dx <= 1; dx++) {
         for (int dz = -1; dz <= 1; dz++) {
            int g = k.g(x + dx, z + dz);
            if (Math.abs(dx) + Math.abs(dz) < 2 && !k.solid(x + dx, g + 1, z + dz) && k.p.get(x + dx, g + 2, z + dz) != null) {
               k.set(x + dx, g + 1, z + dz, leaves(k.chance(x + dx, 5, z + dz) < 0.3 ? Blocks.FLOWERING_AZALEA_LEAVES : Blocks.AZALEA_LEAVES));
            }
         }
      }
      if (k.p.get(x, k.g(x, z) + 1, z) != null) {
         k.set(x, k.g(x, z) + 2, z, leaves(Blocks.AZALEA_LEAVES));
      }
   }
}
