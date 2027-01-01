package com.huntercampaign.places;

import com.huntercampaign.places.TownHouse.Extra;
import com.huntercampaign.places.TownHouse.Plan;
import com.huntercampaign.places.TownHouse.State;
import java.util.List;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

/** What grows and what lies about: gardens that are kept and gardens that are not, field walls, trees, woodpiles, washing, grass. */
final class TownGreen {
   private final TownKit k;
   private final List<Plan> houses;

   TownGreen(TownKit k, List<Plan> houses) {
      this.k = k;
      this.houses = houses;
   }

   void build() {
      for (Plan p : this.houses) {
         this.garden(p);
         this.clutter(p);
      }
      this.landing();
      this.fields();
      this.trees();
      this.edge();
      for (int x = -92; x <= 110; x++) {
         for (int z = -84; z <= 76; z++) {
            if (Town.mine(x, z)) {
               grass(this.k, x, z);
            }
         }
      }
   }

   private boolean bare(int x, int z) {
      int g = this.k.g(x, z);
      BlockState s = this.k.get(x, g, z);
      return s != null && s.is(Blocks.GRASS_BLOCK) && !this.k.kept(x, z) && this.k.free(x, g + 1, z) && this.k.free(x, g + 2, z) && !Town.street(x, z, 0.6);
   }

   // ---------------------------------------------------------------- behind the houses

   private void garden(Plan p) {
      TownTurn t = new TownTurn(this.k, p.x(), p.z(), p.front());
      boolean lived = p.state() == State.LIVED;
      int near = -p.d() - (p.has(Extra.BACKLEAN) ? 5 : 2);
      // as deep and wide as there is room
      int w = Math.min(4, p.w()), deep = 0;
      for (int v = near; v > near - 9; v--) {
         boolean all = true;
         for (int u = -w; u <= w; u++) {
            all &= this.bare(t.x(u, v), t.z(u, v)) && Math.abs(t.g(u, v) - t.g(0, near)) < 2;
         }
         if (!all) {
            break;
         }
         deep++;
      }
      if (deep < 4) {
         return;
      }
      int far = near - deep + 1;
      boolean stone = p.look() % 3 == 1;
      for (int u = -w; u <= w; u++) {
         for (int v = near; v >= far; v--) {
            int g = t.g(u, v);
            boolean edge = Math.abs(u) == w || v == far;
            double c = t.chance(u, 15, v);
            t.keep(u, v);
            if (edge) {
               if (!lived && c < 0.3) {
                  continue;
               }
               Block fence = stone ? c < 0.5 ? Blocks.COBBLESTONE_WALL : Blocks.MOSSY_COBBLESTONE_WALL : p.look() % 2 == 0 ? Blocks.SPRUCE_FENCE : Blocks.OAK_FENCE;
               if (v == near && u == w && !stone) {
                  t.set(u, g + 1, v, Blocks.SPRUCE_FENCE_GATE.defaultBlockState().setValue(FenceGateBlock.FACING, t.to(0, 1)).setValue(FenceGateBlock.OPEN, !lived));
               } else {
                  t.set(u, g + 1, v, fence);
               }
            } else if (lived) {
               boolean water = u == 0 && v == (near + far) / 2, row = Math.floorMod(u, 2) == 1 || p.trade().equals("widow");
               if (v == near) {
                  t.set(u, g, v, c < 0.5 ? Blocks.DIRT_PATH : Blocks.GRASS_BLOCK);
               } else if (p.trade().equals("widow")) {
                  // flowers and herbs, in beds
                  Block[] herbs = {Blocks.LILY_OF_THE_VALLEY, Blocks.ALLIUM, Blocks.OXEYE_DAISY, Blocks.CORNFLOWER, Blocks.AZURE_BLUET, Blocks.POPPY};
                  if (u == 0) {
                     t.set(u, g, v, Blocks.GRAVEL);
                  } else {
                     t.set(u, g + 1, v, herbs[Math.floorMod(v * 2 + (u < 0 ? 1 : 0) + (c < 0.2 ? 1 : 0), herbs.length)]);
                  }
               } else if (water) {
                  t.set(u, g, v, Blocks.WATER);
                  t.set(u, g - 1, v, Blocks.CLAY);
               } else if (row) {
                  t.set(u, g, v, Blocks.FARMLAND.defaultBlockState().setValue(FarmBlock.MOISTURE, 7));
                  Block crop = new Block[]{Blocks.WHEAT, Blocks.CARROTS, Blocks.POTATOES}[Math.floorMod(u + p.n(), 3)];
                  t.set(u, g + 1, v, crop.defaultBlockState().setValue(CropBlock.AGE, 4 + (int) (c * 4)));
               } else {
                  t.set(u, g, v, c < 0.7 ? Blocks.COARSE_DIRT : Blocks.DIRT_PATH);
               }
            } else if (c < 0.62) {
               this.wild(t.x(u, v), t.z(u, v), c / 0.62);
            }
         }
      }
      if (lived && !p.trade().equals("widow")) {
         // someone to keep the birds off
         int v = far + 1, g = t.g(-w + 1, v);
         t.set(-w + 1, g + 1, v, Blocks.COMPOSTER);
         if (p.n() % 2 == 0) {
            t.set(w - 1, g + 1, v, Blocks.OAK_FENCE);
            t.set(w - 1, g + 2, v, Blocks.HAY_BLOCK);
            t.set(w - 1, g + 3, v, Blocks.CARVED_PUMPKIN.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, t.to(0, 1)));
         }
      }
   }

   /** High grass, ferns, bushes where nobody weeds. */
   private void wild(int x, int z, double c) {
      int g = this.k.g(x, z);
      if (!this.k.free(x, g + 1, z) || !this.k.free(x, g + 2, z)) {
         return;
      }
      if (c < 0.3) {
         Block two = c < 0.18 ? Blocks.TALL_GRASS : Blocks.LARGE_FERN;
         this.k.set(x, g + 1, z, two.defaultBlockState().setValue(DoublePlantBlock.HALF, DoubleBlockHalf.LOWER));
         this.k.set(x, g + 2, z, two.defaultBlockState().setValue(DoublePlantBlock.HALF, DoubleBlockHalf.UPPER));
      } else if (c < 0.94) {
         this.k.set(x, g + 1, z, c < 0.75 ? Blocks.SHORT_GRASS : Blocks.FERN);
      } else {
         this.k.set(x, g + 1, z, leaves(Blocks.OAK_LEAVES));
      }
   }

   static BlockState leaves(Block b) {
      return b.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true).setValue(LeavesBlock.DISTANCE, 1);
   }

   // ---------------------------------------------------------------- against the walls and in the yards

   private void clutter(Plan p) {
      TownTurn t = new TownTurn(this.k, p.x(), p.z(), p.front());
      boolean lived = p.state() == State.LIVED;
      for (int u = -p.w() - 1; u <= p.w() + 1; u++) {
         for (int side = -1; side <= 1; side += 2) {
            int v = side * (p.d() + 1), g = t.g(u, v);
            double c = t.chance(u, 16, v);
            BlockState below = t.get(u, g, v);
            if (c > (lived ? 0.34 : 0.12) || !t.free(u, g + 1, v) || !t.free(u, g + 2, v) || below == null || !below.canOcclude() || Town.street(t.x(u, v), t.z(u, v), 0)) {
               continue;
            }
            // nothing before the door
            BlockState wall = t.get(u, g + 2, v - side);
            if (wall == null || wall.is(net.minecraft.tags.BlockTags.DOORS) || wall.isAir() || nearDoor(t, u, g, v - side)) {
               continue;
            }
            if (c < 0.06) {
               t.set(u, g + 1, v, Blocks.BARREL);
            } else if (c < 0.1) {
               t.set(u, g + 1, v, lived ? Blocks.HAY_BLOCK : Blocks.MOSSY_COBBLESTONE);
            } else if (c < 0.16) {
               t.set(u, g + 1, v, t.log(Blocks.SPRUCE_LOG, false));
               if (c < 0.14) {
                  t.set(u, g + 2, v, t.log(Blocks.OAK_LOG, false));
               }
            } else if (c < 0.22) {
               t.set(u, g + 1, v, Blocks.DECORATED_POT);
            } else if (c < 0.28) {
               t.set(u, g + 1, v, TownKit.stair(Blocks.SPRUCE_STAIRS, t.to(0, -side)));
            } else {
               t.set(u, g + 1, v, leaves(c < 0.31 ? Blocks.AZALEA_LEAVES : Blocks.FLOWERING_AZALEA_LEAVES));
            }
         }
      }
      if (lived && p.n() % 2 == 0) {
         this.washing(t, p);
      }
   }

   private static boolean nearDoor(TownTurn t, int u, int g, int v) {
      for (int a = -1; a <= 1; a++) {
         for (int y = g; y <= g + 3; y++) {
            BlockState s = t.get(u + a, y, v);
            if (s != null && s.is(net.minecraft.tags.BlockTags.DOORS)) {
               return true;
            }
         }
      }
      return false;
   }

   /** A line between two poles beside the house, with what was washed. */
   private void washing(TownTurn t, Plan p) {
      for (int side = -1; side <= 1; side += 2) {
         int u = side * (p.w() + 4);
         boolean room = true;
         for (int v = -2; v <= 2; v++) {
            room &= this.bare(t.x(u, v), t.z(u, v));
         }
         if (!room) {
            continue;
         }
         int g = Math.max(t.g(u, -2), t.g(u, 2));
         for (int v = -2; v <= 2; v++) {
            t.keep(u, v);
            if (Math.abs(v) == 2) {
               for (int y = t.g(u, v) + 1; y <= g + 3; y++) {
                  t.set(u, y, v, Blocks.SPRUCE_FENCE);
               }
            } else {
               t.set(u, g + 3, v, Blocks.SPRUCE_FENCE);
               Block[] cloth = {Blocks.WHITE_BANNER, Blocks.LIGHT_GRAY_BANNER, Blocks.BLUE_BANNER, Blocks.BROWN_BANNER};
               if (v != 0) {
                  // hung like a sheet: a banner on the wall of air would fall, so wool in thin panes
                  t.set(u, g + 2, v, v < 0 ? Blocks.WHITE_STAINED_GLASS_PANE : Blocks.LIGHT_GRAY_STAINED_GLASS_PANE);
               }
            }
         }
         return;
      }
   }

   // ---------------------------------------------------------------- the edges of the town

   /** At the lake: boards out over the water, a boat drawn up, nets. */
   private void landing() {
      int z0 = 13, last = Integer.MIN_VALUE;
      int level = Integer.MIN_VALUE;
      for (int x = -72; x >= -104 && level == Integer.MIN_VALUE; x--) {
         Integer water = this.k.water(x, z0);
         if (water != null) {
            level = water;
         }
      }
      if (level == Integer.MIN_VALUE) {
         level = this.k.g(-82, z0) - 1; // no lake on a bare field: the boards lie on the grass
      }
      for (int x = -76; x >= -98; x--) {
         for (int z = z0 - 1; z <= z0 + 1; z++) {
            if (this.k.water(x, z) == null && this.k.g(x, z) > level) {
               continue;
            }
            this.k.keep(x, z);
            if (TownKit.chance(x, 1, z) > 0.06 || z == z0) {
               this.k.set(x, level + 1, z, TownKit.slab(TownKit.chance(x, 2, z) < 0.75 ? Blocks.SPRUCE_SLAB : Blocks.OAK_SLAB, false));
            }
            if (z != z0 && Math.floorMod(x, 5) == 0) {
               for (int y = Math.max(this.k.raw(x, z), level - 8); y <= level + 2; y++) {
                  this.k.set(x, y, z, y == level + 2 ? Blocks.SPRUCE_FENCE.defaultBlockState() : TownKit.log(Blocks.STRIPPED_SPRUCE_LOG, Direction.Axis.Y));
               }
            }
         }
      }
      this.k.set(-97, level + 2, z0 + 1, Blocks.BARREL);
      this.k.set(-95, level + 2, z0 - 1, Blocks.LANTERN);
   }

   /** What is left of sixty families' fields: one still ploughed, the rest gone to grass behind broken walls. */
   private void fields() {
      int[][] tries = {{-50, 40}, {-30, 46}, {-62, 28}, {-62, -14}, {-60, -30}, {-44, -52}, {20, -52}, {36, -44}, {4, 52}, {44, 40}, {-22, -52}, {56, 12}, {-8, 50}, {10, -66}};
      int n = 0;
      for (int[] at : tries) {
         int w = 7, d = 5, good = 0;
         for (int x = -w; x <= w; x++) {
            for (int z = -d; z <= d; z++) {
               good += this.bare(at[0] + x, at[1] + z) && Town.mine(at[0] + x, at[1] + z) ? 1 : 0;
            }
         }
         if (good < (2 * w + 1) * (2 * d + 1) * 0.94) {
            continue;
         }
         boolean kept = n++ % 3 == 0;
         for (int x = -w; x <= w; x++) {
            for (int z = -d; z <= d; z++) {
               int ax = at[0] + x, az = at[1] + z;
               if (!this.bare(ax, az)) {
                  continue;
               }
               int g = this.k.g(ax, az);
               double c = TownKit.chance(ax, 18, az);
               this.k.keep(ax, az);
               if (Math.abs(x) == w || Math.abs(z) == d) {
                  if (c < (kept ? 0.96 : 0.66) && Math.abs(x) != 1) {
                     this.k.set(ax, g + 1, az, c < 0.4 ? Blocks.MOSSY_COBBLESTONE_WALL : Blocks.COBBLESTONE_WALL);
                  }
               } else if (kept) {
                  if (z == 0 && Math.floorMod(x, 4) == 0) {
                     this.k.set(ax, g, az, Blocks.WATER);
                  } else if (this.level(ax, az)) {
                     this.k.set(ax, g, az, Blocks.FARMLAND.defaultBlockState().setValue(FarmBlock.MOISTURE, 7));
                     this.k.set(ax, g + 1, az, (z < 0 ? Blocks.WHEAT : Blocks.POTATOES).defaultBlockState().setValue(CropBlock.AGE, 5 + (int) (c * 3)));
                  }
               } else if (c < 0.5) {
                  this.wild(ax, az, c * 2);
               } else if (c > 0.94) {
                  this.k.set(ax, g + 1, az, Blocks.DEAD_BUSH);
                  this.k.set(ax, g, az, Blocks.COARSE_DIRT);
               }
            }
         }
      }
   }

   private boolean level(int x, int z) {
      int g = this.k.g(x, z);
      return this.k.g(x + 1, z) >= g && this.k.g(x - 1, z) >= g && this.k.g(x, z + 1) >= g && this.k.g(x, z - 1) >= g;
   }

   private void trees() {
      int n = 0;
      for (int x = -72; x <= 64; x += 4) {
         for (int z = -72; z <= 62; z += 4) {
            int ax = x + (int) (TownKit.chance(x, 19, z) * 4), az = z + (int) (TownKit.chance(x, 20, z) * 4);
            double e = Town.edge(ax, az);
            if (!Town.mine(ax, az) || TownKit.chance(x, 21, z) > 0.1 + 0.3 * Math.max(0, e - 0.5)) {
               continue;
            }
            boolean room = true;
            for (int a = -2; a <= 2; a++) {
               for (int b = -2; b <= 2; b++) {
                  room &= this.bare(ax + a, az + b) || Math.abs(a) == 2 && Math.abs(b) == 2;
               }
            }
            // no tree may stand before the view from the hill
            if (room && !(ax > -12 && ax < 44 && az > 34)) {
               tree(this.k, ax, az, n++ % 4, TownKit.chance(ax, 22, az));
            }
         }
      }
   }

   /** Grown, not stamped: a bent stem, a crown out of two or three balls. kind: 0 apple, 1 oak, 2 birch, 3 apple in flower. */
   static void tree(TownKit k, int x, int z, int kind, double big) {
      Block wood = kind == 2 ? Blocks.BIRCH_LOG : Blocks.OAK_LOG;
      int g = k.g(x, z), high = kind == 2 ? 6 + (int) (big * 3) : 3 + (int) (big * 3);
      int lx = TownKit.chance(x, 23, z) < 0.5 ? 1 : -1, lz = TownKit.chance(x, 24, z) < 0.5 ? 1 : -1;
      k.set(x, g, z, Blocks.DIRT);
      int tx = x, tz = z;
      for (int y = 1; y <= high; y++) {
         if (kind != 2 && y == high / 2 + 1) {
            tx += lx;
         }
         k.set(tx, g + y, tz, TownKit.log(wood, Direction.Axis.Y));
      }
      double r = kind == 2 ? 2.1 : 2.3 + big * 0.9;
      ball(k, tx, g + high + 1, tz, r, kind);
      ball(k, tx + lx * 1.6, g + high, tz + lz * 1.4, r * 0.75, kind);
      if (kind == 2) {
         ball(k, tx, g + high - 2, tz, 1.9, kind);
         ball(k, tx, g + high + 2.6, tz, 1.3, kind);
      } else {
         ball(k, tx - lx * 1.5, g + high + 0.4, tz + lz * 1.2, r * 0.7, kind);
         k.soft(x + lx, g + 1, z, Blocks.SHORT_GRASS.defaultBlockState());
      }
   }

   private static void ball(TownKit k, double x, double y, double z, double r, int kind) {
      for (int a = (int) Math.floor(x - r); a <= x + r; a++) {
         for (int b = (int) Math.floor(y - r); b <= y + r; b++) {
            for (int c = (int) Math.floor(z - r); c <= z + r; c++) {
               double d = Math.sqrt((a - x) * (a - x) + (b - y) * (b - y) * 1.5 + (c - z) * (c - z)) / r;
               if (d < 0.78 + 0.3 * TownKit.chance(a, b, c)) {
                  Block leaf = kind == 2 ? Blocks.BIRCH_LEAVES : kind == 3 && TownKit.chance(a, b + 5, c) < 0.35 ? Blocks.FLOWERING_AZALEA_LEAVES : kind == 0 && TownKit.chance(a, b + 5, c) < 0.3 ? Blocks.AZALEA_LEAVES : Blocks.OAK_LEAVES;
                  k.soft(a, b, c, leaves(leaf));
               }
            }
         }
      }
   }

   /** Where the town's own land ends: lengths of an old wall, a gate without a gate at the south. */
   private void edge() {
      for (int x = -84; x <= 66; x++) {
         for (int z = -78; z <= 76; z++) {
            double e = Town.edge(x, z);
            if (e > 0.955 && e < 0.972 && this.bare(x, z) && this.k.water(x, z) == null && TownKit.noise(x, 30, z, 9) > 0.42) {
               int g = this.k.g(x, z);
               this.k.keep(x, z);
               boolean high = TownKit.noise(x, 31, z, 5) > 0.5;
               this.k.set(x, g + 1, z, high ? TownHouse.MOSSY.at(x, g + 1, z) : Blocks.MOSSY_COBBLESTONE_WALL.defaultBlockState());
               if (high && TownKit.chance(x, 32, z) < 0.6) {
                  this.k.set(x, g + 2, z, Blocks.COBBLESTONE_WALL);
               }
            }
         }
      }
      for (int side = -1; side <= 1; side += 2) {
         int x = 28 + side * 4, z = 63 - side, g = this.k.g(x, z);
         for (int y = g + 1; y <= g + (side < 0 ? 4 : 3); y++) {
            this.k.set(x, y, z, TownHouse.RUBBLE);
            this.k.set(x + side, y, z, y > g + 2 ? TownKit.AIR : TownHouse.MOSSY.at(x, y, z));
         }
         this.k.foot(x, z, g, TownHouse.RUBBLE);
         this.k.foot(x + side, z, g, TownHouse.RUBBLE);
         this.k.set(x, g + (side < 0 ? 5 : 4), z, side < 0 ? Blocks.LANTERN.defaultBlockState() : TownKit.slab(Blocks.COBBLESTONE_SLAB, false));
      }
   }

   /** One column of meadow. */
   static void grass(TownKit k, int x, int z) {
      int g = k.g(x, z);
      BlockState s = k.get(x, g, z);
      if (s == null || !s.is(Blocks.GRASS_BLOCK) || k.kept(x, z) || !k.free(x, g + 1, z)) {
         return;
      }
      double c = TownKit.chance(x, 33, z), n = TownKit.noise(x, 34, z, 7), flowers = TownKit.noise(x, 35, z, 5);
      if (flowers > 0.68 && c < 0.3) {
         Block[] all = {Blocks.DANDELION, Blocks.OXEYE_DAISY, Blocks.CORNFLOWER, Blocks.POPPY, Blocks.AZURE_BLUET};
         k.set(x, g + 1, z, all[(int) (TownKit.noise(x, 36, z, 11) * 0.999 * all.length)]);
      } else if (c < 0.1 + 0.5 * n) {
         boolean high = n > 0.66 && c < 0.12 && k.free(x, g + 2, z);
         if (high) {
            k.set(x, g + 1, z, Blocks.TALL_GRASS.defaultBlockState().setValue(DoublePlantBlock.HALF, DoubleBlockHalf.LOWER));
            k.set(x, g + 2, z, Blocks.TALL_GRASS.defaultBlockState().setValue(DoublePlantBlock.HALF, DoubleBlockHalf.UPPER));
         } else {
            k.set(x, g + 1, z, c < 0.04 ? Blocks.FERN : Blocks.SHORT_GRASS);
         }
      }
   }
}
