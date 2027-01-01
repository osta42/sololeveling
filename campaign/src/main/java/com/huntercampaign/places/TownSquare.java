package com.huntercampaign.places;

import java.util.Set;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.WallSignBlock;
import net.minecraft.world.level.block.state.BlockState;

/** The square with the founders' post, the bell post, the well and what is left of the market; the town's sign; the lamps. */
final class TownSquare {
   private final TownKit k;
   private final Set<String> parts;

   TownSquare(TownKit k, Set<String> parts) {
      this.k = k;
      this.parts = parts;
   }

   void build() {
      this.founders(0, -1);
      this.bell(9, -6);
      this.well(-10, -4);
      this.stall(-9, 6, Blocks.RED_CARPET, Blocks.WHITE_CARPET, true);
      this.stall(11, 4, Blocks.LIGHT_GRAY_CARPET, Blocks.GRAY_CARPET, false);
      if (this.parts.contains(Town.DOCTOR)) {
         this.doctor(11, 4);
      }
      this.table();
      this.sign();
      this.lamps();
   }

   private void stone(int x, int z, int top) {
      this.k.foot(x, z, top, TownHouse.RUBBLE);
      this.k.keep(x, z);
   }

   /** An old beam on a step of stone, a stroke for each of the sixty who came first: fifteen on every side. */
   private void founders(int x, int z) {
      int g = this.k.g(x, z);
      for (int a = -1; a <= 1; a++) {
         for (int b = -1; b <= 1; b++) {
            this.stone(x + a, z + b, g);
            this.k.set(x + a, g + 1, z + b, a == 0 && b == 0 ? Blocks.STONE_BRICKS.defaultBlockState() : a != 0 && b != 0 ? TownKit.slab(Blocks.STONE_BRICK_SLAB, false)
               : TownKit.stair(Blocks.STONE_BRICK_STAIRS, a < 0 ? Direction.EAST : a > 0 ? Direction.WEST : b < 0 ? Direction.SOUTH : Direction.NORTH));
         }
      }
      for (int y = g + 2; y <= g + 6; y++) {
         this.k.set(x, y, z, TownKit.log(y == g + 6 ? Blocks.DARK_OAK_LOG : Blocks.STRIPPED_DARK_OAK_LOG, Direction.Axis.Y));
      }
      this.k.set(x, g + 7, z, TownKit.slab(Blocks.DEEPSLATE_TILE_SLAB, false));
      for (Direction side : Direction.Plane.HORIZONTAL) {
         BlockState s = Blocks.DARK_OAK_WALL_SIGN.defaultBlockState().setValue(WallSignBlock.FACING, side);
         this.k.sign(x + side.getStepX(), g + 3, z + side.getStepZ(), s, "", "I I I I I", "I I I I I", "I I I I I");
      }
      Town.spot(this.k, "town.founders", x + 1, z + 3, 180);
   }

   /** Two uprights and a beam that held a bell for a hundred winters; the hook is polished every day. */
   private void bell(int x, int z) {
      int g = this.k.g(x, z);
      for (int a = -1; a <= 1; a++) {
         for (int b = -1; b <= 1; b++) {
            this.stone(x + a, z + b, g);
            if (a != 0 || b != 0) {
               this.k.set(x + a, g, z + b, Blocks.STONE_BRICKS);
            }
         }
      }
      for (int y = g + 1; y <= g + 6; y++) {
         this.k.set(x, y, z, TownKit.log(y == g + 1 ? Blocks.DARK_OAK_LOG : Blocks.STRIPPED_SPRUCE_LOG, Direction.Axis.Y));
      }
      for (int a = -2; a <= 1; a++) {
         this.k.set(x + a, g + 7, z, TownKit.log(Blocks.DARK_OAK_LOG, Direction.Axis.X));
      }
      this.k.set(x - 1, g + 6, z, TownKit.under(Blocks.DARK_OAK_STAIRS, Direction.EAST));
      this.k.set(x - 2, g + 6, z, Blocks.CHAIN);
      this.k.set(x - 2, g + 5, z, Blocks.TRIPWIRE_HOOK.defaultBlockState().setValue(net.minecraft.world.level.block.TripWireHookBlock.FACING, Direction.WEST));
      // its little roof
      for (int a = -2; a <= 1; a++) {
         this.k.set(x + a, g + 8, z - 1, TownKit.stair(Blocks.DEEPSLATE_TILE_STAIRS, Direction.SOUTH));
         this.k.set(x + a, g + 8, z + 1, TownKit.stair(Blocks.DEEPSLATE_TILE_STAIRS, Direction.NORTH));
         this.k.set(x + a, g + 8, z, Blocks.DARK_OAK_PLANKS);
         this.k.set(x + a, g + 9, z, TownKit.slab(Blocks.DEEPSLATE_TILE_SLAB, false));
      }
      Town.spot(this.k, "town.bellpost", x - 1, z + 2, 180);
   }

   private void well(int x, int z) {
      int g = this.k.g(x, z);
      for (int a = -1; a <= 1; a++) {
         for (int b = -1; b <= 1; b++) {
            this.stone(x + a, z + b, g);
            boolean in = a == 0 && b == 0;
            this.k.set(x + a, g + 1, z + b, in ? Blocks.WATER : a != 0 && b != 0 ? Blocks.STONE_BRICKS : Blocks.COBBLESTONE);
            if (in) {
               this.k.set(x, g, z, Blocks.WATER);
               this.k.set(x, g - 1, z, Blocks.STONE);
            }
         }
      }
      for (int a = -1; a <= 1; a += 2) {
         for (int y = g + 2; y <= g + 3; y++) {
            this.k.set(x + a, y, z, Blocks.SPRUCE_FENCE);
         }
      }
      for (int a = -1; a <= 1; a++) {
         this.k.set(x + a, g + 4, z - 1, TownKit.stair(Blocks.SPRUCE_STAIRS, Direction.SOUTH));
         this.k.set(x + a, g + 4, z + 1, TownKit.stair(Blocks.SPRUCE_STAIRS, Direction.NORTH));
         this.k.set(x + a, g + 4, z, TownKit.log(Blocks.STRIPPED_SPRUCE_LOG, Direction.Axis.X));
         this.k.set(x + a, g + 5, z, TownKit.slab(Blocks.SPRUCE_SLAB, false));
      }
      this.k.set(x, g + 3, z, Blocks.CHAIN);
   }

   private void stall(int x, int z, Block one, Block two, boolean used) {
      int g = this.k.g(x, z);
      for (int a = -2; a <= 2; a++) {
         for (int b = -1; b <= 1; b++) {
            this.stone(x + a, z + b, g);
            this.k.set(x + a, g + 1, z + b, TownKit.AIR);
            boolean post = Math.abs(a) == 2 && b != 0;
            for (int h = 1; post && h <= (b > 0 ? 3 : 2); h++) {
               this.k.set(x + a, g + h, z + b, Blocks.SPRUCE_FENCE);
            }
            // a light frame, and cloth on it in stripes, or what is left of it
            if (used || post || TownKit.chance(x + a, 9, z + b) > 0.35) {
               int top = g + (b > 0 ? 4 : 3);
               this.k.set(x + a, top, z + b, TownKit.slab(Blocks.SPRUCE_SLAB, true));
               if (used || TownKit.chance(x + a, 10, z + b) > 0.5) {
                  this.k.set(x + a, top + 1, z + b, (a & 1) == 0 ? one : two);
               }
            }
         }
         if (Math.abs(a) < 2 && (used || a == 0)) {
            this.k.set(x + a, g + 1, z - 1, a == 0 ? Blocks.BARREL.defaultBlockState() : TownKit.slab(Blocks.SPRUCE_SLAB, true));
         }
      }
      if (used) {
         this.k.set(x + 1, g + 2, z - 1, Blocks.POTTED_DANDELION);
         this.k.set(x - 1, g + 2, z - 1, Blocks.CAKE);
         this.k.set(x - 1, g + 1, z + 1, Blocks.COMPOSTER);
      }
   }

   /** Bottles, herbs and something to sit on while one says where it hurts; yellow and white over it, the first colour that came from Madder. */
   private void doctor(int x, int z) {
      int g = this.k.g(x, z);
      for (int a = -2; a <= 2; a++) {
         for (int b = -1; b <= 1; b++) {
            int top = g + (b > 0 ? 4 : 3);
            this.k.set(x + a, top, z + b, TownKit.slab(Blocks.SPRUCE_SLAB, true));
            this.k.set(x + a, top + 1, z + b, (a & 1) == 0 ? Blocks.YELLOW_CARPET : Blocks.WHITE_CARPET);
         }
      }
      this.k.set(x - 1, g + 1, z - 1, TownKit.slab(Blocks.SPRUCE_SLAB, true));
      this.k.set(x, g + 1, z - 1, TownKit.slab(Blocks.SPRUCE_SLAB, true));
      this.k.set(x + 1, g + 1, z - 1, Blocks.BARREL);
      this.k.set(x - 1, g + 2, z - 1, Blocks.BREWING_STAND);
      this.k.set(x, g + 2, z - 1, Blocks.POTTED_AZURE_BLUET);
      this.k.set(x + 1, g + 2, z - 1, Blocks.POTTED_FERN);
      this.k.set(x - 1, g + 1, z + 1, TownKit.stair(Blocks.SPRUCE_STAIRS, Direction.WEST));
      Town.spot(this.k, "town.doctor", x, z + 3, 0);
   }

   /**
    * Two posts for a line of fourteen steps, as near as can be to the gap between the inn and the well, where nobody's way goes through a post. The
    * cloths themselves are Madder's. Once it stands its place is kept among the parts ("line=-17,-10"): what comes later must not move it.
    */
   void line() {
      if (!this.parts.contains(Town.LINE)) {
         return;
      }
      for (String part : this.parts) {
         if (part.startsWith("line=")) {
            String[] n = part.substring(5).split(",");
            this.posts(Integer.parseInt(n[0]), Integer.parseInt(n[1]));
            return;
         }
      }
      java.util.List<int[]> places = new java.util.ArrayList<>();
      for (int z = -20; z <= 20; z++) {
         for (int x = -32; x <= 18; x++) {
            // the long table, the founders' post and the bell stay clear
            if (z < -4 || z > 12 || x > 8 || x + 13 < -8) {
               places.add(new int[]{x, z});
            }
         }
      }
      places.sort(java.util.Comparator.comparingInt(at -> (at[0] + 18) * (at[0] + 18) + (at[1] + 10) * (at[1] + 10)));
      for (int[] at : places) {
         if (this.roomForLine(at[0], at[1])) {
            this.posts(at[0], at[1]);
            return;
         }
      }
      com.huntercampaign.Campaign.LOG.warn("[campaign town] no room for the line");
   }

   private boolean roomForLine(int x, int z) {
      int top = Math.max(this.k.g(x, z), this.k.g(x + 13, z));
      if (Math.abs(this.k.g(x, z) - this.k.g(x + 13, z)) > 3) {
         return false;
      }
      for (int a = 0; a <= 13; a++) {
         boolean post = a == 0 || a == 13;
         if (this.k.g(x + a, z) > top) {
            return false;
         }
         for (int b = -1; b <= 1; b++) {
            for (int y = post && b == 0 ? this.k.g(x + a, z) + 1 : top + 2; y <= top + 6; y++) {
               if (!this.k.free(x + a, y, z + b)) {
                  return false;
               }
            }
         }
      }
      for (Spots.Spot s : this.k.spots.values()) {
         if (Math.hypot(s.at().x - x - 0.5, s.at().z - z - 0.5) < 1.6 || Math.hypot(s.at().x - x - 13.5, s.at().z - z - 0.5) < 1.6) {
            return false;
         }
      }
      return true;
   }

   private void posts(int x, int z) {
      int top = Math.max(this.k.g(x, z), this.k.g(x + 13, z));
      for (int a = 0; a <= 13; a += 13) {
         int g = this.k.g(x + a, z);
         this.stone(x + a, z, g);
         this.k.set(x + a, g + 1, z, Blocks.COBBLESTONE_WALL);
         for (int y = g + 2; y <= top + 5; y++) {
            this.k.set(x + a, y, z, Blocks.SPRUCE_FENCE);
         }
      }
      this.k.spot("line.town", x, top + 1, z, 0);
   }

   /** Room for fourteen, south of the founders' post; the table itself stands there only on the evening it is needed. */
   private void table() {
      int x0 = -3, z = 6, g = -999;
      for (int x = x0; x < x0 + 7; x++) {
         for (int b = -1; b <= 1; b++) {
            g = Math.max(g, this.k.g(x, z + b));
         }
      }
      boolean laid = this.parts.contains(Town.TABLE);
      for (int x = x0 - 1; x <= x0 + 7; x++) {
         for (int b = -2; b <= 2; b++) {
            this.stone(x, z + b, g);
            this.k.set(x, g + 1, z + b, TownKit.AIR);
         }
      }
      for (int i = 0; i < 7; i++) {
         int x = x0 + i;
         if (laid) {
            this.k.set(x, g + 1, z, TownKit.slab(Blocks.SPRUCE_SLAB, true));
            this.k.set(x, g + 1, z - 1, TownKit.slab(Blocks.OAK_SLAB, false));
            this.k.set(x, g + 1, z + 1, TownKit.slab(Blocks.OAK_SLAB, false));
            this.k.set(x, g + 2, z, i == 1 || i == 5 ? Blocks.CANDLE.defaultBlockState().setValue(CandleBlock.CANDLES, 3).setValue(CandleBlock.LIT, true) : i == 3 ? Blocks.CAKE.defaultBlockState() : i == 2 ? Blocks.POTTED_CORNFLOWER.defaultBlockState() : Blocks.BROWN_CARPET.defaultBlockState());
         }
         // on the bench when it is there, on the stones when not
         double y = g + (laid ? 1.5 : 1.0);
         this.k.spot("town.table." + (i + 1), x + 0.5, y, z - 0.5, 0);
         this.k.spot("town.table." + (i + 8), x + 0.5, y, z + 1.5, 180);
      }
      if (laid) {
         // lamps on poles at both ends
         for (int x = x0 - 1; x <= x0 + 7; x += 8) {
            for (int y = g + 1; y <= g + 3; y++) {
               this.k.set(x, y, z, Blocks.SPRUCE_FENCE);
            }
            this.k.set(x, g + 4, z, Blocks.LANTERN);
         }
      }
   }

   /** By the south gate, where one comes in: the name, and after it boards the paint has left. */
   private void sign() {
      int x = 15, z = 66, g = this.k.g(x, z);
      for (int a = -2; a <= 2; a++) {
         boolean post = Math.abs(a) == 2;
         for (int y = g + 1; y <= g + 4; y++) {
            if (post) {
               this.stone(x + a, z, this.k.g(x + a, z));
               this.k.set(x + a, y, z, TownKit.log(Blocks.STRIPPED_DARK_OAK_LOG, Direction.Axis.Y));
            } else if (y == g + 2 || y == g + 3) {
               this.k.set(x + a, y, z, y == g + 2 && a == 1 ? Blocks.STRIPPED_SPRUCE_WOOD : Blocks.SPRUCE_PLANKS);
            }
         }
         this.k.set(x + a, g + 5, z, TownKit.slab(Blocks.DEEPSLATE_TILE_SLAB, false));
         this.k.set(x + a, g + 4, z, TownKit.log(Blocks.STRIPPED_DARK_OAK_LOG, post ? Direction.Axis.Y : Direction.Axis.X));
         this.k.keep(x + a, z);
         this.k.keep(x + a, z + 1);
      }
      BlockState s = Blocks.SPRUCE_WALL_SIGN.defaultBlockState().setValue(WallSignBlock.FACING, Direction.SOUTH);
      this.k.sign(x - 1, g + 3, z + 1, s, "", "THREE", "", "");
      this.k.sign(x, g + 3, z + 1, s, "", "SCORE", "", "");
      this.k.sign(x + 1, g + 3, z + 1, s, "", ".  ,   .", "", "");
      Town.spot(this.k, "town.sign", x + 1, z + 4, 180);
   }

   /** Along the streets; most have been dark for years. */
   private void lamps() {
      int n = 0;
      for (Town.Street s : Town.STREETS) {
         if (s.kind() == 2) {
            continue;
         }
         double[] line = s.line();
         double gone = 6;
         for (int i = 0; i + 3 < line.length; i += 2) {
            double dx = line[i + 2] - line[i], dz = line[i + 3] - line[i + 1], len = Math.hypot(dx, dz);
            for (double at = 0; at < len; at++) {
               if (++gone < 13) {
                  continue;
               }
               int side = n % 2 == 0 ? 1 : -1;
               int x = (int) Math.floor(line[i] + dx * at / len - dz / len * side * (s.half() + 0.9)), z = (int) Math.floor(line[i + 1] + dz * at / len + dx / len * side * (s.half() + 0.9));
               int g = this.k.g(x, z);
               if (Town.street(x, z, -0.2) || !this.k.free(x, g + 1, z) || !this.k.free(x, g + 4, z)) {
                  continue;
               }
               Direction arm = Math.abs(dz) > Math.abs(dx) ? (dz * side > 0 ? Direction.EAST : Direction.WEST) : dx * side > 0 ? Direction.NORTH : Direction.SOUTH;
               this.lamp(x, z, arm, Math.hypot(x, z) < 26 || s == Town.EAST && x < 46 || TownKit.chance(x, 3, z) < 0.25);
               gone = 0;
               n++;
            }
         }
      }
   }

   void lamp(int x, int z, Direction arm, boolean lit) {
      int g = this.k.g(x, z), ax = x + arm.getStepX(), az = z + arm.getStepZ();
      this.stone(x, z, g);
      this.k.set(x, g + 1, z, Blocks.COBBLESTONE_WALL);
      for (int y = g + 2; y <= g + 4; y++) {
         this.k.set(x, y, z, Blocks.DARK_OAK_FENCE);
      }
      this.k.soft(ax, g + 4, az, Blocks.DARK_OAK_FENCE.defaultBlockState());
      if (lit) {
         this.k.soft(ax, g + 3, az, Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
      }
   }
}
