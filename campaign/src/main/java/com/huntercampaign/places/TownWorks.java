package com.huntercampaign.places;

import com.huntercampaign.places.TownHouse.Extra;
import com.huntercampaign.places.TownHouse.Plan;
import com.huntercampaign.places.TownHouse.State;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.FaceAttachedHorizontalDirectionalBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.WallHangingSignBlock;
import net.minecraft.world.level.block.WallSignBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** The three houses the story needs: the inn, the smithy, and the post house that becomes the player's. */
final class TownWorks {
   static final int INN_X = -16, INN_Z = -21;
   private static final int FORGE_X = 22, FORGE_Z = -18, POST_X = 21, POST_Z = 14;
   /** Ground no other house may take: from x, z to x, z. */
   static final List<int[]> PLOTS = List.of(new int[]{-30, -32, -6, -12}, new int[]{13, -28, 32, -9}, new int[]{12, 4, 30, 24});

   private final TownKit k;
   private final Set<String> parts;

   TownWorks(TownKit k, Set<String> parts) {
      this.k = k;
      this.parts = parts;
   }

   /** The post house and its yard: built once, then it is the player's. */
   static boolean posthouse(long key) {
      int x = BlockPos.getX(key), z = BlockPos.getZ(key);
      return x >= POST_X - 7 && x <= POST_X + 8 && z >= POST_Z - 8 && z <= POST_Z + 9;
   }

   void build() {
      this.inn();
      this.smithy();
      this.post();
   }

   // ---------------------------------------------------------------- the inn

   private void inn() {
      TownHouse house = new TownHouse(this.k, new Plan(90, INN_X, INN_Z, Direction.SOUTH, 6, 5, 2, 0, State.LIVED, "inn", EnumSet.of(Extra.ALONG, Extra.JETTY, Extra.DORMERS, Extra.WING)));
      house.build();
      house.path();
      house.door("town.inn");
      TownTurn t = new TownTurn(this.k, INN_X, INN_Z, Direction.SOUTH);
      // the sign hangs out over the street from the corner
      int y = house.f + 3, v = 7;
      BlockState sign = Blocks.SPRUCE_WALL_HANGING_SIGN.defaultBlockState().setValue(WallHangingSignBlock.FACING, t.to(1, 0));
      t.set(-4, y + 2, v, TownKit.log(Blocks.STRIPPED_DARK_OAK_LOG, Direction.Axis.Z));
      this.k.sign(t.x(-4, v), y + 1, t.z(-4, v), sign, "", "The Patient", "Kettle", "");
      // benches under the overhang, barrels by the wing
      for (int u = 2; u <= 3; u++) {
         t.set(u, t.g(u, 6) + 1, 6, TownKit.stair(Blocks.SPRUCE_STAIRS, t.to(0, -1)));
      }
      t.set(5, t.g(5, 6) + 1, 6, Blocks.BARREL);
      t.set(6, t.g(6, 6) + 1, 6, Blocks.BARREL);
      t.set(6, t.g(6, 6) + 2, 6, Blocks.BARREL);
   }

   // ---------------------------------------------------------------- the smithy

   /** Open to the street, the forge at the back under a brick hood. Cold since the smith went to the Pit. */
   private void smithy() {
      TownTurn t = new TownTurn(this.k, FORGE_X, FORGE_Z, Direction.SOUTH);
      boolean works = this.parts.contains(Town.SMITHY);
      int w = 5, d = 4, f = 0;
      for (int u = -w; u <= w; u++) {
         f = Math.max(f == 0 ? -999 : f, t.g(u, d + 1));
      }
      int high = f + 5;
      TownKit.Stuff wall = TownHouse.RUBBLE, floor = TownKit.mix(Blocks.ANDESITE, Blocks.STONE_BRICKS, Blocks.COBBLESTONE, Blocks.GRAVEL);
      TownRoof roof = new TownRoof(t, TownRoof.DARK);
      roof.gable(-w - 1, w + 1, -d - 1, d + 1, true, high, 1);
      for (int u = -w - 1; u <= w + 1; u++) {
         for (int v = -d - 1; v <= d + 2; v++) {
            this.k.clear(t.x(u, v), t.z(u, v), f + 1);
            t.keep(u, v);
            if (Math.abs(u) <= w && v >= -d && v <= d) {
               t.foot(u, v, f - 1, wall);
               t.set(u, f, v, floor);
               boolean back = v == -d, side = Math.abs(u) == w, front = v == d;
               Integer top = roof.top(u, v);
               for (int y = f + 1; y < top; y++) {
                  boolean post = (front || side && v == 0) && (Math.abs(u) == w || Math.abs(u) == 2);
                  if (y == high && (back || side || front)) {
                     t.set(u, y, v, t.log(Blocks.STRIPPED_SPRUCE_LOG, !side));
                  } else if (post && y < high) {
                     t.set(u, y, v, TownKit.log(Blocks.SPRUCE_LOG, Direction.Axis.Y));
                  } else if (back || side && y < high && (v < 1 || y == f + 1)) {
                     t.set(u, y, v, y < high ? wall : TownHouse.RUBBLE);
                  } else if (side && y > high) {
                     t.set(u, y, v, TownKit.mix(Blocks.SPRUCE_PLANKS, Blocks.SPRUCE_PLANKS, Blocks.DARK_OAK_PLANKS));
                  } else {
                     t.set(u, y, v, TownKit.AIR);
                  }
               }
            }
         }
      }
      // braces under the front beam
      for (int u : new int[]{-2, 2}) {
         for (int a = -1; a <= 1; a += 2) {
            t.set(u + a, high - 1, d, TownKit.under(Blocks.SPRUCE_STAIRS, t.to(-a, 0)));
         }
      }
      roof.build(0.13, 0.15);
      // forge: brick, as wide as two men, with a hood that runs up through the roof
      TownKit.Stuff brick = TownKit.mix(Blocks.BRICKS, Blocks.BRICKS, Blocks.GRANITE);
      int top = roof.top(0, 0) + 3;
      for (int u = -2; u <= 2; u++) {
         for (int v = -d; v <= -d + 1; v++) {
            t.set(u, f + 1, v, brick);
            t.set(u, f + 4, v, brick);
            if (Math.abs(u) == 2 || v == -d) {
               t.set(u, f + 2, v, brick);
               t.set(u, f + 3, v, brick);
            } else {
               t.set(u, f + 1, v, Blocks.CAMPFIRE.defaultBlockState().setValue(CampfireBlock.LIT, works));
               t.set(u, f + 2, v, TownKit.AIR);
               t.set(u, f + 3, v, TownKit.AIR);
            }
         }
         if (Math.abs(u) < 2) {
            t.set(u, f + 4, -d + 2, TownKit.under(Blocks.BRICK_STAIRS, t.to(0, -1)));
            t.set(u, f + 5, -d + 1, TownKit.stair(Blocks.BRICK_STAIRS, t.to(0, -1)));
         }
      }
      for (int u = -1; u <= 1; u++) {
         for (int y = f + 5; y <= top; y++) {
            if (u == 0 || y < high + 2) {
               t.set(u, y, -d, brick);
               if (u == 0) {
                  t.set(u, y, -d - 1, brick);
               }
            }
         }
      }
      for (int[] q : new int[][]{{1, -d}, {-1, -d}, {0, -d + 1}, {1, -d - 1}, {-1, -d - 1}, {0, -d - 2}}) {
         t.set(q[0], top, q[1], TownKit.under(Blocks.BRICK_STAIRS, q[0] != 0 ? t.to(-q[0], 0) : t.to(0, q[1] > -d ? -1 : 1)));
      }
      for (int v = -d - 1; v <= -d; v++) {
         t.foot(0, v, v < -d ? f + 5 : f - 1, brick);
         if (works) {
            if (v == -d) {
               TownHouse.smoke(t, 0, top + 1, v);
            }
         }
      }
      // the tools, where Marrit left them
      t.set(0, f + 1, 0, TownKit.log(Blocks.STRIPPED_DARK_OAK_LOG, Direction.Axis.Y));
      t.set(0, f + 2, 0, Blocks.CHIPPED_ANVIL.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, t.to(1, 0)));
      t.set(2, f + 1, 1, Blocks.CAULDRON);
      t.set(-3, f + 1, 0, Blocks.GRINDSTONE.defaultBlockState().setValue(FaceAttachedHorizontalDirectionalBlock.FACE, AttachFace.FLOOR).setValue(BlockStateProperties.HORIZONTAL_FACING, t.to(1, 0)));
      t.set(-4, f + 1, -3, Blocks.BLAST_FURNACE.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, t.to(0, 1)));
      t.set(-3, f + 1, -3, Blocks.SMITHING_TABLE);
      t.set(3, f + 1, -3, Blocks.COAL_BLOCK);
      t.set(4, f + 1, -3, Blocks.COAL_BLOCK);
      t.set(4, f + 2, -3, TownKit.slab(Blocks.COBBLED_DEEPSLATE_SLAB, false));
      t.set(4, f + 1, -2, Blocks.BARREL);
      t.set(4, f + 1, -1, Blocks.CHEST.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, t.to(-1, 0)));
      t.set(-4, f + 3, -3, TownKit.lid(Blocks.SPRUCE_TRAPDOOR, t.to(0, 1), false));
      t.set(-4, f + 1, 1, Blocks.STONECUTTER.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, t.to(1, 0)));
      for (int y = high - 1; y >= high - 2; y--) {
         t.set(-3, y, 0, Blocks.CHAIN);
         t.set(3, y, 1, Blocks.CHAIN);
      }
      for (int u : new int[]{-3, 3}) {
         t.set(u, high, u < 0 ? 0 : 1, t.log(Blocks.STRIPPED_SPRUCE_LOG, false));
         for (int v = -d + 1; v < d; v++) {
            t.set(u, high, v, t.log(Blocks.STRIPPED_SPRUCE_LOG, false));
         }
      }
      if (works) {
         t.set(-3, high - 3, 0, Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
         t.set(2, f + 1, 1, Blocks.WATER_CAULDRON.defaultBlockState().setValue(BlockStateProperties.LEVEL_CAULDRON, 3));
      } else {
         t.set(4, f + 3, 2, Blocks.COBWEB);
         t.set(-1, f + 2, -3, Blocks.COBWEB);
      }
      // the yard in front: iron waiting, a wheel, a grind of slag
      t.set(-5, t.g(-5, 6) + 1, 6, Blocks.BARREL);
      t.set(4, t.g(4, 6) + 1, 6, Blocks.IRON_BARS);
      t.set(5, t.g(5, 6) + 1, 6, Blocks.IRON_BARS);
      for (int u = -4; u <= 4; u++) {
         for (int v = d + 1; v <= d + 4; v++) {
            if (!Town.street(t.x(u, v), t.z(u, v), 0) && t.free(u, t.g(u, v) + 1, v) && t.chance(u, 4, v) < 0.75) {
               t.keep(u, v);
               t.set(u, t.g(u, v), v, TownKit.mix(Blocks.GRAVEL, Blocks.COARSE_DIRT, Blocks.ANDESITE, Blocks.GRAVEL));
            }
         }
      }
      BlockState sign = Blocks.SPRUCE_WALL_SIGN.defaultBlockState().setValue(WallSignBlock.FACING, Direction.SOUTH);
      this.k.sign(t.x(-2, d + 1), f + 3, t.z(-2, d + 1), sign, "", "M. COBB", "Iron and edges", "");
      Town.spot(this.k, "town.smithy", FORGE_X, FORGE_Z + 7, 180);
   }

   // ---------------------------------------------------------------- the post house

   /** Shut for two years: a hole in the roof over the bed, boards before the door, and one of them in the wall that is loose. */
   private void post() {
      TownTurn t = new TownTurn(this.k, POST_X, POST_Z, Direction.WEST);
      int w = 5, d = 4, f = -999;
      for (int u = -w; u <= w; u++) {
         for (int v = -d; v <= d; v++) {
            f = Math.max(f, t.g(u, v));
         }
      }
      f = Math.min(f, t.g(1, d + 2) + 2);
      int high = f + 4;
      TownKit.Stuff stone = TownKit.mix(Blocks.STONE_BRICKS, Blocks.COBBLESTONE, Blocks.MOSSY_COBBLESTONE, Blocks.STONE_BRICKS, Blocks.ANDESITE);
      TownKit.Stuff plaster = TownKit.mix(Blocks.WHITE_TERRACOTTA, Blocks.SMOOTH_SANDSTONE, Blocks.WHITE_TERRACOTTA, Blocks.PACKED_MUD);
      TownKit.Stuff floor = TownKit.mix(Blocks.SPRUCE_PLANKS, Blocks.SPRUCE_PLANKS, Blocks.SPRUCE_PLANKS, Blocks.DARK_OAK_PLANKS);
      TownRoof roof = new TownRoof(t, TownRoof.DARK);
      roof.gable(-w - 1, w + 1, -d - 1, d + 1, true, high, 1);
      roof.gable(-1, 3, 0, d + 3, false, high, 1); // the gable over the door, where the post was handed in
      for (int u = -w - 1; u <= w + 1; u++) {
         for (int v = -d - 2; v <= d + 3; v++) {
            this.k.clear(t.x(u, v), t.z(u, v), t.g(u, v) + 1);
            t.keep(u, v);
         }
      }
      for (int u = -w; u <= w; u++) {
         for (int v = -d; v <= d; v++) {
            boolean side = Math.abs(u) == w, end = Math.abs(v) == d, corner = side && end;
            t.foot(u, v, f - 1, stone);
            t.set(u, f, v, side || end ? stone : floor);
            for (int y = f + 1; y < roof.top(u, v); y++) {
               boolean stud = corner || end && (Math.abs(u) == 2) || side && y > high && v == 0;
               if (!side && !(end && y <= high)) {
                  t.set(u, y, v, TownKit.AIR);
               } else if (y == high) {
                  t.set(u, y, v, t.log(Blocks.STRIPPED_DARK_OAK_LOG, end));
               } else if (stud) {
                  t.set(u, y, v, TownKit.log(Blocks.DARK_OAK_LOG, Direction.Axis.Y));
               } else {
                  t.set(u, y, v, y <= f + 1 ? stone : plaster);
               }
            }
         }
      }
      for (int u = -3; u <= 3; u += 3) {
         for (int v = -d + 1; v < d; v++) {
            t.set(u, high, v, t.log(Blocks.STRIPPED_DARK_OAK_LOG, false));
         }
      }
      // windows: boards outside, some of the glass still in
      for (int u : new int[]{-4, 4}) {
         for (int end = -1; end <= 1; end += 2) {
            if (end < 0 && u < 0) {
               continue; // the bed's corner has none
            }
            for (int y = f + 2; y <= f + 3; y++) {
               t.set(u, y, end * d, end > 0 && y == f + 3 ? Blocks.GLASS_PANE.defaultBlockState() : TownKit.AIR);
               t.set(u, y, end * (d + 1), TownKit.flap(y == f + 2 ? Blocks.SPRUCE_TRAPDOOR : Blocks.OAK_TRAPDOOR, t.to(0, end)));
            }
         }
      }
      for (int y = f + 2; y <= f + 3; y++) {
         t.set(-w, y, 2, TownKit.AIR);
         t.set(-w - 1, y, 2, TownKit.flap(Blocks.SPRUCE_TRAPDOOR, t.to(-1, 0)));
      }
      roof.build(0.1, 0.12);
      // the hole over the bed: the rafters are left
      for (int u = -w - 1; u <= -1; u++) {
         for (int v = -d - 1; v <= 1; v++) {
            double out = Math.hypot((u + 3.4) / 2.9, (v + 2.0) / 2.9) + 0.25 * (t.chance(u, 6, v) - 0.5);
            if (out > 1 || roof.top(u, v) == null) {
               continue;
            }
            int top = roof.top(u, v);
            boolean rafter = u == -3 || u == -5;
            for (int y = Math.max(high, top - 1); y <= top; y++) {
               if (y == high && (Math.abs(u) == w || v == -d)) {
                  continue;
               }
               t.set(u, y, v, rafter && y == top && out > 0.45 ? TownKit.stair(Blocks.SPRUCE_STAIRS, t.to(0, 1)) : TownKit.AIR);
            }
         }
      }
      // doorway: two boards across it, both can be swung aside or broken
      for (int y = f + 1; y <= f + 2; y++) {
         t.set(1, y, d, TownKit.AIR);
         t.set(1, y, d + 1, TownKit.flap(y == f + 1 ? Blocks.OAK_TRAPDOOR : Blocks.SPRUCE_TRAPDOOR, t.to(0, 1)));
      }
      t.set(1, f + 3, d, t.log(Blocks.STRIPPED_DARK_OAK_LOG, true));
      for (int u = 0; u <= 2; u += 2) {
         for (int y = f + 1; y <= f + 3; y++) {
            t.set(u, y, d, TownKit.log(Blocks.DARK_OAK_LOG, Direction.Axis.Y));
         }
      }
      // the porch
      for (int u = -1; u <= 3; u++) {
         for (int v = d + 1; v <= d + 3; v++) {
            int g = Math.max(t.g(u, v), f);
            if (v == d + 1 || Math.abs(u - 1) < 2) {
               t.foot(u, v, v <= d + 2 ? f : Math.min(f, t.g(u, v)), stone);
            }
         }
      }
      for (int u = -1; u <= 3; u += 4) {
         int g = t.g(u, d + 3);
         t.foot(u, d + 3, g, stone);
         for (int y = g + 1; y < high; y++) {
            t.set(u, y, d + 3, y == g + 1 ? Blocks.COBBLESTONE_WALL : Blocks.DARK_OAK_FENCE);
         }
      }
      for (int u = 0; u <= 2; u++) {
         int h = f;
         for (int v = d + 3; v < d + 7 && h > t.g(u, v); v++, h--) {
            t.foot(u, v, h - 1, stone);
            t.set(u, h, v, TownKit.stair(Blocks.COBBLESTONE_STAIRS, t.to(0, -1)));
            t.keep(u, v);
         }
      }
      // the nail beside the door, in the post on its right; what hangs there is not a block
      t.spot("nail.posthouse", 2, f + 2.55, d + 1, t.to(0, 1));
      // hearth and stack at the left gable, cold
      for (int a = -1; a <= 1; a++) {
         t.foot(w + 1, a, f + 3, TownHouse.RUBBLE);
         t.set(w + 1, f + 4, a, a == 0 ? Blocks.COBBLESTONE.defaultBlockState() : TownKit.stair(Blocks.COBBLESTONE_STAIRS, t.to(0, -a)));
         for (int y = f + 1; y <= f + 3; y++) {
            t.set(w, y, a, TownHouse.RUBBLE);
         }
      }
      for (int y = f + 4; y <= roof.top(0, 0) + 2; y++) {
         t.set(w + 1, y, 0, TownHouse.RUBBLE);
      }
      t.set(w, f, 0, Blocks.BRICKS);
      t.set(w, f + 1, 0, Blocks.CAMPFIRE.defaultBlockState().setValue(CampfireBlock.LIT, false).setValue(CampfireBlock.FACING, t.to(-1, 0)));
      t.set(w, f + 2, 0, TownKit.AIR);
      // inside: the counter with its pigeonholes, a table, what the rain has done under the hole
      for (int v = -2; v <= 1; v++) {
         t.set(-1, f + 1, v, v == -2 ? TownKit.AIR : TownKit.slab(Blocks.DARK_OAK_SLAB, true));
      }
      t.set(-1, f + 2, 1, Blocks.CANDLE);
      for (int u = 1; u <= 3; u++) {
         t.set(u, f + 1, -d + 1, Blocks.CHISELED_BOOKSHELF.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, t.to(0, 1)));
         if (u < 3) {
            t.set(u, f + 2, -d + 1, Blocks.CHISELED_BOOKSHELF.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, t.to(0, 1)));
         }
      }
      t.set(4, f + 1, -d + 1, Blocks.BARREL);
      t.set(4, f + 1, d - 1, Blocks.CHEST.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, t.to(-1, 0)));
      t.set(3, f + 1, d - 1, Blocks.CRAFTING_TABLE);
      t.set(4, f + 3, -d + 1, Blocks.COBWEB);
      t.set(-4, f + 3, d - 1, Blocks.COBWEB);
      t.set(-4, f + 1, d - 1, TownKit.stair(Blocks.SPRUCE_STAIRS, t.to(-1, 0)));
      // the bed is gone, its frame is not: head against the back wall, two cells free between the boards
      t.set(-4, f, -3, Blocks.COARSE_DIRT);
      t.set(-4, f, -2, Blocks.MOSS_BLOCK);
      t.set(-4, f + 1, -2, Blocks.FERN);
      t.set(-2, f, 0, Blocks.MOSS_BLOCK);
      t.set(-4, f + 1, 0, TownKit.slab(Blocks.DEEPSLATE_TILE_SLAB, false));
      t.set(-4, f + 1, 1, Blocks.MOSS_CARPET);
      t.set(-2, f + 1, -3, TownKit.flap(Blocks.SPRUCE_TRAPDOOR, t.to(1, 0)));
      // the loose board, in the wall over where the head lies; behind it a barrel
      t.set(-3, f + 2, -d, TownKit.flap(Blocks.SPRUCE_TRAPDOOR, t.to(0, -1)));
      for (int u = -4; u <= -2; u++) {
         t.foot(u, -d - 1, f + 3, stone);
      }
      t.set(-3, f + 2, -d - 1, Blocks.BARREL.defaultBlockState().setValue(BlockStateProperties.FACING, t.to(0, 1)));
      t.foot(-3, -d - 2, f + 2, stone);
      for (int u = -4; u <= -2; u += 2) {
         t.set(u, f + 2, -d, Blocks.SPRUCE_PLANKS);
         t.set(u, f + 3, -d, Blocks.SPRUCE_PLANKS);
      }
      t.set(-3, f + 3, -d, Blocks.SPRUCE_PLANKS);
      t.spot("town.posthouse.bed", -3, f + 1, -2, t.to(0, -1));
      t.spot("town.posthouse.board", -3, f + 1, -3, t.to(0, -1));
      // outside: a rail for the horses, a trough, the post's own board
      for (int v = d + 4; v <= d + 4; v++) {
         for (int u = -5; u <= -2; u++) {
            int g = t.g(u, v);
            t.keep(u, v);
            t.set(u, g + 1, v, u == -5 || u == -2 ? Blocks.DARK_OAK_FENCE.defaultBlockState() : TownKit.AIR);
            t.set(u, g + 2, v, Blocks.DARK_OAK_FENCE);
         }
      }
      t.set(-4, t.g(-4, d + 2) + 1, d + 2, Blocks.CAULDRON);
      int g = t.g(5, d + 3);
      t.set(5, g + 1, d + 3, Blocks.DARK_OAK_FENCE);
      t.set(5, g + 2, d + 3, Blocks.DARK_OAK_FENCE);
      t.set(5, g + 3, d + 3, Blocks.DARK_OAK_FENCE);
      t.set(4, g + 3, d + 3, t.log(Blocks.STRIPPED_DARK_OAK_LOG, true));
      BlockState sign = Blocks.DARK_OAK_HANGING_SIGN.defaultBlockState().setValue(BlockStateProperties.ROTATION_16, 4).setValue(BlockStateProperties.ATTACHED, false);
      this.k.sign(t.x(4, d + 3), g + 2, t.z(4, d + 3), sign, "", "POST", "", "");
      Town.spot(this.k, "town.posthouse.door", t.x(1, d + 5), t.z(1, d + 5), t.to(0, -1).toYRot());
   }
}
