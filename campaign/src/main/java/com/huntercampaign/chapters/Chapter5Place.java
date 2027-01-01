package com.huntercampaign.chapters;

import static com.huntercampaign.chapters.Chapter5Kit.*;

import com.huntercampaign.chapters.Chapter5Kit.Stuff;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.StandingSignBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.Heightmap;

/** The camp at the foot of the wall of fog, the mere, and the causeway that goes into it (docs/campaign/CHAPTER-5.md). */
final class Chapter5Place {
   /** Where the causeway leaves the shore in the land of seed 3220: on the line of the old king's road, which goes on behind the fog. */
   static final BlockPos LAND = new BlockPos(-3108, 0, -52);


   /** The causeway: how long, how far to each side; where the water's floor lies at its deepest. */
   static final int LONG = 84, HALF = 3, DEEP = 4, MERE = 34;
   /** The bays: how far along, and to which side. */
   static final int[][] BAYS = {{11, 1}, {22, -1}, {33, 1}, {44, -1}, {55, 1}, {66, -1}};
   private static final int WEST = -156, EAST = 96, WIDE = 46;

   private final Chapter5Kit k;
   private final java.util.Map<Long, Integer> tops = new java.util.HashMap<>();
   private int tents;

   private Chapter5Place(ServerLevel level) {
      this.k = new Chapter5Kit(level, middle(level));
   }

   /** The ground's top block where the causeway begins. */
   static BlockPos middle(ServerLevel level) {
      BlockPos at = Chapter5Ground.flat(level) ? com.huntercampaign.Fields.origin("chapter5") : LAND;
      Chapter5Ground ground = Chapter5Ground.of(level);
      if (ground.zero == null) {
         List<Integer> all = new ArrayList<>();
         for (int x = -48; x <= 80; x += 8) {
            for (int z = -32; z <= 32; z += 8) {
               all.add(ground.height(level, at.getX() + x, at.getZ() + z));
            }
         }
         all.sort(null);
         ground.zero = all.get(all.size() / 2);
         ground.setDirty();
      }
      return new BlockPos(at.getX(), ground.zero, at.getZ());
   }

   static void build(ServerLevel level) {
      new Chapter5Place(level).draw();
   }

   // ---------------------------------------------------------------- the ground

   private static double roadZ(double x) {
      return x > -50 ? 0 : 7.0 * Math.sin((x + 50) / 27.0) * ramp(-50, -74, x);
   }

   /** 1 in the camp, 0 in the land as it was. */
   private static double ours(int x, int z) {
      double camp = (1 - ramp(WIDE - 8, WIDE + 8, Math.abs(z))) * ramp(-64, -46, x) * (1 - ramp(EAST - 14, EAST, x));
      double road = (1 - ramp(5, 15, Math.abs(z - roadZ(x)))) * ramp(WEST, WEST + 14, x) * (1 - ramp(-50, -40, x));
      double rise = (1 - ramp(20, 40, Math.hypot((x + 66) * 1.1, z * 0.8))) * 0.999;
      return Math.max(camp, Math.max(road, rise));
   }

   /** Top block of the ground, water's floor included. */
   private int top(int x, int z) {
      return this.tops.computeIfAbsent(column(x, z), key -> {
         double ours = ours(x, z);
         if (ours <= 0.0) {
            return this.k.raw(x, z);
         }
         // soft humps, and the rise one comes over
         double flat = 1.3 * (noise(x, z, 15) - 0.45) * ramp(-4, -16, x) + 6.4 * (1 - ramp(0, 24, Math.hypot(x + 66, z * 0.45)));
         if (x < -74) {
            double lean = 0.5 * ramp(-74, -100, x);
            flat = flat * (1 - lean) + this.natural(x, z) * lean;
         }
         double y = flat * ours + this.natural(x, z) * (1 - ours);
         double water = this.mere(x, z);
         if (water > 0.0) {
            y = Math.min(y, -1.0 - DEEP * smooth(water / 9.0));
         }
         return (int)Math.round(y);
      });
   }

   private double natural(int x, int z) {
      double sum = 0;
      for (int i = -4; i <= 4; i += 4) {
         for (int j = -4; j <= 4; j += 4) {
            sum += this.k.raw(x + i, z + j);
         }
      }
      return Math.clamp(sum / 9.0, -14.0, 14.0);
   }

   /** How far inside the mere, in blocks; below 0: on land. */
   private double mere(int x, int z) {
      double edge = 3.6 * (noise(x, z, 8) - 0.5) + 6.0 * (noise(x + 90, z, 21) - 0.5);
      double end = Math.min(x - 1.5, LONG - 2.5 - x), side = MERE - Math.abs(z) * (1 + 0.1 * Math.sin(x * 0.07));
      double in = end < 17 && side < 17 ? 17 - Math.hypot(17 - end, 17 - side) : Math.min(end, side); // round corners
      return in + edge * ramp(2, 9, Math.abs(z));
   }

   private void land() {
      Stuff grass = (x, y, z) -> (noise(x + 40, z, 9) * 0.8 + chance(x, 71, z) * 0.2 > 0.74 ? noise(x, z + 70, 5) > 0.5 ? Blocks.PODZOL : Blocks.COARSE_DIRT : Blocks.GRASS_BLOCK).defaultBlockState();
      Stuff trodden = Chapter5Place::trodden;
      Stuff road = (x, y, z) -> {
         double n = noise(x * 0.45, z + 20, 3.4) * 0.8 + chance(x, 72, z) * 0.2;
         return (n > 0.72 ? Blocks.GRAVEL : n < 0.24 ? Blocks.COARSE_DIRT : Blocks.DIRT_PATH).defaultBlockState();
      };
      Stuff mud = (x, y, z) -> {
         double n = noise(x + 7, z + 9, 5) * 0.88 + chance(x, 74, z) * 0.12;
         return (n > 0.66 ? Blocks.GRAVEL : n < 0.34 ? Blocks.PACKED_MUD : Blocks.MUD).defaultBlockState();
      };
      for (int x = WEST; x <= EAST; x++) {
         for (int z = -WIDE - 20; z <= WIDE + 20; z++) {
            double ours = ours(x, z);
            if (ours <= 0.02) {
               continue;
            }
            int y = this.top(x, z), raw = this.k.raw(x, z);
            double water = this.mere(x, z), onRoad = Math.abs(z - roadZ(x));
            boolean lane = x < -3 && onRoad < 2.6 + noise(x, z, 5) || x >= LONG - 2 && onRoad < 3.0 + noise(x, z, 5);
            double tread = x < -46 || x > -2 ? 0 : 1 - 0.55 * ramp(0, 30, Math.hypot(x + 20, z)) + 0.5 * (noise(x, z, 6) - 0.5) + (x > -7 && Math.abs(z) < 30 ? 0.5 : 0);
            boolean wood = this.k.level.getBlockState(new BlockPos(this.k.o.getX() + x, this.k.o.getY() + raw + 1, this.k.o.getZ() + z)).isAir();
            if (ours < 0.5 && Math.abs(y - raw) < 1 && !lane && water <= 0 && wood) {
               continue; // as it was
            }
            for (int d = Math.min(y, raw) - 3; d < y; d++) {
               this.k.set(x, d, z, water > 0 ? Blocks.MUD.defaultBlockState() : Blocks.DIRT.defaultBlockState());
            }
            this.k.set(x, y, z, water > 0 ? mud : lane ? road : tread > 0.72 ? trodden : grass);
            this.k.clear(x, z, y + 1);
            if (water > 0) {
               for (int d = y + 1; d <= -1; d++) {
                  this.k.set(x, d, z, Blocks.WATER);
               }
            }
         }
      }
   }

   /** Ground that forty people have walked on for two years: paths, with bare patches the size of a tent. */
   private static BlockState trodden(int x, int y, int z) {
      double n = noise(x, z + 33, 6) * 0.84 + chance(x, 73, z) * 0.16;
      return (n > 0.66 ? Blocks.COARSE_DIRT : n < 0.2 ? Blocks.GRASS_BLOCK : Blocks.DIRT_PATH).defaultBlockState();
   }

   /** Feet height on the ground here. */
   private int feet(int x, int z) {
      return this.top(x, z) + 1;
   }

   // ---------------------------------------------------------------- all of it

   private void draw() {
      this.land();
      this.causeway();
      this.drowned();
      this.putDown();
      this.tower(-21, -15);
      this.kitchen();
      this.fire();
      this.listTable();
      this.tents();
      this.beans();
      this.shore();
      this.growth();
      this.names();
      this.k.place();
      this.things();
   }

   // ---------------------------------------------------------------- the causeway and the mere

   private void causeway() {
      Stuff stone = mix(Blocks.STONE_BRICKS, Blocks.MOSSY_STONE_BRICKS, Blocks.STONE_BRICKS, Blocks.CRACKED_STONE_BRICKS, Blocks.ANDESITE, Blocks.STONE_BRICKS, Blocks.MOSSY_COBBLESTONE);
      for (int x = -2; x <= LONG; x++) {
         for (int z = -HALF - 1; z <= HALF + 1; z++) {
            int m = Math.abs(z);
            // it has lost stones at its edges, never in its middle
            boolean gone = m == HALF && chance(x, 3, z) < 0.24 || m == HALF + 1;
            if (!gone) {
               this.k.set(x, 0, z, m == HALF && chance(x, 4, z) < 0.3 ? slab(Blocks.MOSSY_STONE_BRICK_SLAB, true) : stone.at(x, 0, z));
               this.k.clear(x, z, 1);
            } else if (m == HALF && chance(x, 5, z) < 0.5) {
               this.k.set(x, -1, z, stone);
            }
            // arches: a pier every eight, and its shoulders
            int along = Math.floorMod(x, 8);
            if (m <= HALF && (along <= 1 || this.top(x, z) >= -1)) {
               for (int y = this.top(x, z); y < 0; y++) {
                  this.k.set(x, y, z, stone);
               }
            } else if (m <= HALF && (along == 2 || along == 7)) {
               this.k.set(x, -1, z, under(Blocks.STONE_BRICK_STAIRS, along == 2 ? Direction.WEST : Direction.EAST));
            }
            if (m == HALF && !gone && chance(x, 6, z) < 0.16 && x > 2 && !nearBay(x, z)) {
               this.k.set(x, 1, z, chance(x, 7, z) < 0.5 ? Blocks.STONE_BRICK_WALL.defaultBlockState() : slab(Blocks.STONE_BRICK_SLAB, false));
            }
         }
      }
      for (int i = 0; i < BAYS.length; i++) {
         int bx = BAYS[i][0], s = BAYS[i][1];
         for (int x = bx - 2; x <= bx + 2; x++) {
            for (int n = HALF; n <= HALF + 4; n++) {
               if (Math.abs(x - bx) == 2 && n == HALF + 4) {
                  continue;
               }
               this.k.set(x, 0, s * n, stone);
               this.k.clear(x, s * n, 1);
               for (int y = this.top(x, s * n); y < 0; y++) {
                  this.k.set(x, y, s * n, n < HALF + 4 && Math.abs(x - bx) < 2 && y > -3 ? Blocks.WATER.defaultBlockState() : stone.at(x, y, s * n));
               }
               boolean rim = Math.abs(x - bx) == 2 && n > HALF || n == HALF + 4;
               if (rim) {
                  this.k.set(x, 1, s * n, Blocks.STONE_BRICK_WALL);
               }
            }
         }
         // the lamp: a post with an arm towards the way
         int lz = s * (HALF + 3), lx = bx + 2;
         this.k.set(lx, 1, lz, Blocks.STONE_BRICK_WALL);
         this.k.set(lx, 2, lz, Blocks.STONE_BRICK_WALL);
         this.k.set(lx, 3, lz, Blocks.SPRUCE_FENCE);
         this.k.set(lx, 4, lz, Blocks.SPRUCE_FENCE);
         this.k.set(lx, 4, lz - s, Blocks.SPRUCE_FENCE);
         this.k.set(lx, 3, lz - s, hanging(i % 2 == 0 ? Blocks.LANTERN : Blocks.SOUL_LANTERN));
         this.k.spot("bay." + (i + 1), bx + 0.5, 1, s * (HALF + 1.5) + 0.5, s > 0 ? 180 : 0);
         this.k.spot("lamp." + (i + 1), lx + 0.5, 3, lz - s + 0.5, 0);
      }
      // broken steps down to the water, for whoever falls in
      for (int s = -1; s <= 1; s += 2) {
         for (int x : new int[] {5, 17, 28, 39, 50, 61, 72}) {
            for (int w = 0; w < 2; w++) {
               this.k.set(x + w, 0, s * HALF, slab(Blocks.STONE_BRICK_SLAB, false));
               this.k.set(x + w, 1, s * HALF, AIR);
               this.k.set(x + w, -1, s * HALF, Blocks.MOSSY_COBBLESTONE);
               this.k.set(x + w, -1, s * (HALF + 1), slab(Blocks.MOSSY_COBBLESTONE_SLAB, false).setValue(BlockStateProperties.WATERLOGGED, true));
               for (int y = this.top(x + w, s * (HALF + 1)); y < -1; y++) {
                  this.k.set(x + w, y, s * (HALF + 1), Blocks.COBBLESTONE);
               }
            }
         }
      }
   }

   private static boolean nearBay(int x, int z) {
      for (int[] bay : BAYS) {
         if (Math.abs(x - bay[0]) < 4 && z * bay[1] > 0) {
            return true;
         }
      }
      return false;
   }

   /** What stood here before the water: fence posts, trees, a roof's ridge. */
   private void drowned() {
      for (int i = 0; i < 46; i++) {
         int x = 4 + (int)(chance(i, 1, 1) * 74), z = (int)((chance(i, 2, 1) - 0.5) * 2 * (MERE - 2));
         if (Math.abs(z) < 11 || this.mere(x, z) < 1.5) {
            continue;
         }
         int y = this.top(x, z);
         if (i % 5 == 0) {
            // a dead tree, its bark gone
            int tall = 5 + (int)(chance(i, 3, 1) * 5);
            for (int d = y; d <= tall; d++) {
               this.k.set(x, d, z, log(d < 1 ? Blocks.SPRUCE_LOG : Blocks.STRIPPED_SPRUCE_LOG, Direction.Axis.Y));
            }
            this.k.set(x, tall + 1, z, Blocks.SPRUCE_FENCE);
            this.k.set(x, tall + 2, z, Blocks.SPRUCE_FENCE);
            for (int b = 0; b < 4; b++) {
               Direction to = Direction.from2DDataValue(b);
               int by = tall - 1 - b, far = 1 + (int)(chance(i, 4, b) * 3);
               for (int n = 1; n <= far && by > 1; n++) {
                  this.k.set(x + to.getStepX() * n, by, z + to.getStepZ() * n, n == 1 && b == 0 ? log(Blocks.STRIPPED_SPRUCE_WOOD, to.getAxis()) : Blocks.SPRUCE_FENCE.defaultBlockState());
                  if (n == far) {
                     this.k.set(x + to.getStepX() * n, by + 1, z + to.getStepZ() * n, Blocks.SPRUCE_FENCE);
                  }
               }
            }
         } else if (i % 5 < 3) {
            for (int d = y + 1; d <= (chance(i, 5, 1) < 0.5 ? 0 : 1); d++) {
               this.k.set(x, d, z, d < 0 ? Blocks.SPRUCE_FENCE.defaultBlockState().setValue(BlockStateProperties.WATERLOGGED, true) : Blocks.SPRUCE_FENCE.defaultBlockState());
            }
         }
      }
      // the ridge of a barn
      for (int x = 52; x <= 60; x++) {
         for (int z = 20; z <= 24; z++) {
            int up = 1 - Math.abs(z - 22);
            if (chance(x, 9, z) < 0.18) {
               continue;
            }
            BlockState s = z == 22 ? Blocks.DARK_OAK_PLANKS.defaultBlockState() : stair(Blocks.DARK_OAK_STAIRS, z < 22 ? Direction.SOUTH : Direction.NORTH);
            this.k.set(x, up, z, up < 0 && s.hasProperty(BlockStateProperties.WATERLOGGED) ? s.setValue(BlockStateProperties.WATERLOGGED, true) : s);
         }
      }
   }

   private void shore() {
      // flat stones where they stand in the evening
      for (int z = -26; z <= 26; z++) {
         for (int x = -5; x <= 1; x++) {
            if (Math.abs(z) > HALF && this.mere(x, z) <= 0 && noise(x, z + 50, 4) > 0.66) {
               this.k.set(x, this.top(x, z), z, chance(x, 12, z) < 0.3 ? Blocks.COBBLESTONE : Blocks.ANDESITE);
            }
         }
      }
      // two boats that were never needed
      for (int i = 0; i < 2; i++) {
         int bz = i == 0 ? 19 : -23;
         int y = this.feet(-3, bz);
         for (int x = -5; x <= -1; x++) {
            this.k.set(x, y, bz, x == -5 || x == -1 ? slab(Blocks.SPRUCE_SLAB, true) : slab(Blocks.SPRUCE_SLAB, false));
            this.k.set(x, y, bz - 1, flap(Blocks.SPRUCE_TRAPDOOR, Direction.SOUTH).setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.NORTH));
            this.k.set(x, y, bz + 1, flap(Blocks.SPRUCE_TRAPDOOR, Direction.SOUTH));
         }
      }
   }

   // ---------------------------------------------------------------- the road, and what lies beside it

   private void putDown() {
      // a chair
      int x = -140, z = (int)Math.round(roadZ(x)) + 5, y = this.feet(x, z);
      this.k.set(x, y, z, stair(Blocks.OAK_STAIRS, Direction.WEST));
      this.k.set(x, y, z - 1, flap(Blocks.OAK_TRAPDOOR, Direction.NORTH));
      this.k.set(x, y, z + 1, flap(Blocks.OAK_TRAPDOOR, Direction.SOUTH));
      this.k.spot("put.1", x + 2.5, this.feet(x + 2, z), z + 0.5, 90);
      // a cradle with firewood in it
      x = -125;
      z = (int)Math.round(roadZ(x)) + 5;
      y = this.feet(x, z);
      for (int i = 0; i < 2; i++) {
         this.k.set(x + i, y, z, log(Blocks.STRIPPED_OAK_LOG, Direction.Axis.X));
         this.k.set(x + i, y, z - 1, flap(Blocks.BIRCH_TRAPDOOR, Direction.NORTH));
         this.k.set(x + i, y, z + 1, flap(Blocks.BIRCH_TRAPDOOR, Direction.SOUTH));
      }
      this.k.set(x - 1, y, z, flap(Blocks.BIRCH_TRAPDOOR, Direction.WEST));
      this.k.set(x + 2, y, z, flap(Blocks.BIRCH_TRAPDOOR, Direction.EAST));
      this.k.set(x - 1, y + 1, z, flap(Blocks.BIRCH_TRAPDOOR, Direction.WEST));
      this.k.spot("put.2", x + 3.5, this.feet(x + 3, z), z + 0.5, 90);
      // a grandfather clock
      x = -111;
      z = (int)Math.round(roadZ(x)) + 5;
      y = this.feet(x, z);
      this.k.set(x, y, z, Blocks.DARK_OAK_PLANKS);
      this.k.set(x, y + 1, z, log(Blocks.STRIPPED_DARK_OAK_LOG, Direction.Axis.Y));
      this.k.set(x, y + 2, z, Blocks.DARK_OAK_PLANKS);
      this.k.set(x, y + 3, z, slab(Blocks.DARK_OAK_SLAB, false));
      this.k.set(x, y + 1, z - 1, flap(Blocks.DARK_OAK_TRAPDOOR, Direction.NORTH));
      this.k.spot("put.3", x + 0.5, this.feet(x, z - 2), z - 1.5, 0);
      // boots stand here (an armour stand of ours holds them), and a bird's cage further on
      x = -97;
      z = (int)Math.round(roadZ(x)) + 5;
      this.k.spot("put.4", x + 0.5, this.feet(x, z), z + 0.5, -90);
      x = -85;
      z = (int)Math.round(roadZ(x)) + 5;
      y = this.feet(x, z);
      this.k.set(x, y, z, Blocks.OAK_FENCE);
      this.k.set(x, y + 1, z, Blocks.OAK_FENCE);
      this.k.set(x, y + 2, z, Blocks.OAK_FENCE);
      this.k.set(x, y + 2, z - 1, Blocks.OAK_FENCE);
      this.k.set(x, y + 1, z - 1, Blocks.CHAIN);
      this.k.set(x, y, z - 1, Blocks.IRON_BARS);
      this.k.spot("put.5", x + 2.5, this.feet(x + 2, z - 1), z - 0.5, 90);
      // the milestone, and the word somebody painted under it
      x = -74;
      z = (int)Math.round(roadZ(x)) + 5;
      y = this.feet(x, z);
      this.k.set(x, y, z, Blocks.STONE_BRICKS);
      this.k.set(x, y + 1, z, Blocks.CHISELED_STONE_BRICKS);
      this.k.set(x, y + 2, z, slab(Blocks.STONE_BRICK_SLAB, false));
      this.k.sign(x - 1, y, z, Blocks.SPRUCE_WALL_SIGN.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.WEST), "", "TOMORROW", "-->", "");
      this.k.spot("stone", x - 2.0, this.feet(x - 3, z - 1), z - 0.5, -60);
   }

   // ---------------------------------------------------------------- the tower

   private static final Block[][] WOODS = {{Blocks.SPRUCE_LOG, Blocks.SPRUCE_PLANKS, Blocks.SPRUCE_TRAPDOOR, Blocks.SPRUCE_FENCE, Blocks.SPRUCE_SLAB},
      {Blocks.OAK_LOG, Blocks.OAK_PLANKS, Blocks.OAK_TRAPDOOR, Blocks.OAK_FENCE, Blocks.OAK_SLAB}, {Blocks.BIRCH_LOG, Blocks.BIRCH_PLANKS, Blocks.BIRCH_TRAPDOOR, Blocks.BIRCH_FENCE, Blocks.BIRCH_SLAB},
      {Blocks.DARK_OAK_LOG, Blocks.DARK_OAK_PLANKS, Blocks.DARK_OAK_TRAPDOOR, Blocks.DARK_OAK_FENCE, Blocks.DARK_OAK_SLAB}};
   private static final int[][] ASKEW = {{0, 0}, {1, 0}, {0, 1}, {1, 1}, {1, 0}};
   static final int STOREY = 5;

   /** Four storeys to look over the wall from, each of whatever wood there was, none quite over the one below. */
   private void tower(int cx, int cz) {
      int base = this.top(cx, cz);
      for (int x = cx - 5; x <= cx + 6; x++) {
         for (int z = cz - 5; z <= cz + 6; z++) {
            for (int y = this.top(x, z) + 1; y <= base; y++) {
               this.k.set(x, y, z, Blocks.COARSE_DIRT);
            }
         }
      }
      for (int n = 0; n < 4; n++) {
         Block[] w = WOODS[n];
         int ox = cx + ASKEW[n][0], oz = cz + ASKEW[n][1], f = base + n * STOREY;
         for (int x = -3; x <= 3; x++) {
            for (int z = -3; z <= 3; z++) {
               int mx = Math.abs(x), mz = Math.abs(z);
               boolean corner = mx == 3 && mz == 3, edge = mx == 3 || mz == 3;
               // the floor one stands on, patched
               Block plank = chance(ox + x, f, oz + z) < 0.16 ? WOODS[(n + 1 + (int)(chance(x, n, z) * 3)) % 4][1] : w[1];
               this.k.set(ox + x, f, oz + z, edge ? log(w[0], mx == 3 && mz < 3 ? Direction.Axis.Z : Direction.Axis.X) : plank.defaultBlockState());
               if (corner) {
                  for (int y = 1; y < STOREY; y++) {
                     this.k.set(ox + x, f + y, oz + z, log(w[0], Direction.Axis.Y));
                  }
               } else if (edge) {
                  boolean door = n == 0 && x == 0 && z == 3; // the way in, from the camp's middle
                  boolean towards = x == 3; // open to the wall, all of it: that is what it is for
                  double c = chance(ox + x, n + 20, oz + z);
                  Direction out = mx == 3 ? x > 0 ? Direction.EAST : Direction.WEST : z > 0 ? Direction.SOUTH : Direction.NORTH;
                  if (door) {
                     continue;
                  }
                  if (towards) {
                     this.k.set(ox + x, f + 1, oz + z, w[3]);
                  } else if (c < 0.42) {
                     this.k.set(ox + x, f + 1, oz + z, flap(w[2], out.getOpposite()));
                     this.k.set(ox + x, f + 2, oz + z, flap(w[2], out.getOpposite()));
                     if (c < 0.2) {
                        this.k.set(ox + x, f + 3, oz + z, flap(WOODS[(n + 2) % 4][2], out.getOpposite()));
                     }
                  } else if (c < 0.72) {
                     // planks nailed across
                     this.k.set(ox + x, f + 1, oz + z, w[1]);
                     this.k.set(ox + x, f + 2, oz + z, c < 0.55 ? w[3].defaultBlockState() : slab(w[4], false));
                  } else {
                     this.k.set(ox + x, f + 1, oz + z, w[3]);
                  }
               }
            }
         }
         // struts under the overhang
         this.k.set(ox + 4, f + STOREY - 1, oz - 3, log(w[0], Direction.Axis.X));
         this.k.set(ox - 4, f + STOREY - 1, oz + 3, log(w[0], Direction.Axis.X));
         // a lamp in each
         this.k.set(ox, f + STOREY - 1, oz + 2, hanging(Blocks.LANTERN));
         this.k.set(ox + (n % 2 == 0 ? -2 : 2), f + 1, oz - 2, n == 1 ? Blocks.BARREL : n == 2 ? Blocks.CRAFTING_TABLE : Blocks.HAY_BLOCK);
      }
      // the top: half a floor, and the first beams of a storey that is not there yet
      int ox = cx + ASKEW[4][0], oz = cz + ASKEW[4][1], f = base + 4 * STOREY;
      for (int x = -3; x <= 3; x++) {
         for (int z = -3; z <= 3; z++) {
            boolean edge = Math.abs(x) == 3 || Math.abs(z) == 3;
            if (edge || x < 1 || z > -1) { // two planks by two are still missing
               this.k.set(ox + x, f, oz + z, edge ? log(Blocks.STRIPPED_SPRUCE_LOG, Math.abs(x) == 3 && Math.abs(z) < 3 ? Direction.Axis.Z : Direction.Axis.X) : (chance(x, 31, z) < 0.3 ? Blocks.BIRCH_PLANKS : Blocks.SPRUCE_PLANKS).defaultBlockState());
            }
            if (edge && !(x == 3 && Math.abs(z) < 2)) {
               this.k.set(ox + x, f + 1, oz + z, Blocks.SPRUCE_FENCE);
            }
         }
      }
      for (int[] post : new int[][] {{-3, -3, 4}, {3, -3, 3}, {3, 3, 2}, {-3, 3, 1}}) {
         for (int y = 1; y <= post[2]; y++) {
            this.k.set(ox + post[0], f + y, oz + post[1], log(Blocks.STRIPPED_SPRUCE_LOG, Direction.Axis.Y));
         }
      }
      for (int x = -2; x <= 3; x++) {
         this.k.set(ox + x, f + 3, oz - 3, log(Blocks.STRIPPED_SPRUCE_LOG, Direction.Axis.X));
      }
      this.k.set(ox + 4, f + 3, oz - 3, log(Blocks.STRIPPED_SPRUCE_LOG, Direction.Axis.X));
      this.k.set(ox + 4, f + 2, oz - 3, Blocks.CHAIN);
      this.k.set(ox + 4, f + 1, oz - 3, hanging(Blocks.LANTERN));
      // a flag of somebody's shirt
      for (int y = 5; y <= 7; y++) {
         this.k.set(ox - 3, f + y, oz - 3, Blocks.SPRUCE_FENCE);
      }
      this.k.set(ox - 4, f + 7, oz - 3, Blocks.RED_WOOL);
      this.k.set(ox - 5, f + 7, oz - 3, Blocks.PINK_WOOL);
      this.k.set(ox - 4, f + 6, oz - 3, Blocks.PINK_WOOL);
      this.k.set(ox - 2, f + 1, oz - 2, Blocks.SPRUCE_PLANKS);
      this.k.set(ox - 1, f + 1, oz - 2, slab(Blocks.SPRUCE_SLAB, false));
      // ladders, one corner after the other, each through a hole in the floor above
      for (int n = 0; n < 4; n++) {
         int lx = cx + ASKEW[n][0] - 2, lz = cz + ASKEW[n][1] + (n % 2 == 0 ? -1 : 1), g = base + n * STOREY;
         for (int y = 1; y <= STOREY; y++) {
            this.k.set(lx - 1, g + y, lz, y == STOREY ? log(WOODS[Math.min(3, n + 1)][0], Direction.Axis.Z) : WOODS[n][1].defaultBlockState());
            this.k.set(lx, g + y, lz, ladder(Direction.EAST));
         }
         // two of them come up in the wall of the next storey: nothing nailed across at head height, and a rail outside
         for (int y = 1; y <= 3; y++) {
            this.k.set(lx, g + STOREY + y, lz, AIR);
         }
         if (n % 2 == 0) {
            this.k.set(lx - 1, g + STOREY + 1, lz, WOODS[n + 1][3]);
         }
      }
      this.k.set(cx, base + 1, cz + 4, AIR);
      this.k.spot("tower", cx + 0.5, this.feet(cx, cz + 5), cz + 5.5, 180);
      this.k.spot("tower.top", ox - 0.5, f + 1, oz - 0.5, -90);
      this.k.spot("tower.jory", ox + 1.5, f + 1, oz + 1.5, -90);
      this.k.spot("board", ox + 2.5, f + 1, oz + 0.5, -90);
   }

   private static BlockState ladder(Direction out) {
      return faced(Blocks.LADDER, out);
   }

   // ---------------------------------------------------------------- the camp's middle

   private void kitchen() {
      int y = this.top(-14, 11);
      for (int x = -24; x <= -5; x++) {
         for (int z = 6; z <= 17; z++) {
            this.k.set(x, y, z, trodden(x, y, z));
            for (int d = y + 1; d <= this.top(x, z); d++) {
               this.k.set(x, d, z, AIR);
            }
            for (int d = this.top(x, z) + 1; d < y; d++) {
               this.k.set(x, d, z, Blocks.DIRT);
            }
            this.tops.put(column(x, z), y);
         }
      }
      // the table: eleven long, benches on both sides
      for (int x = -16; x <= -6; x++) {
         this.k.set(x, y + 1, 11, slab(x % 4 == 0 ? Blocks.OAK_SLAB : Blocks.SPRUCE_SLAB, true));
         if (chance(x, 41, 1) < 0.8) {
            this.k.set(x, y + 1, 9, stair(Blocks.SPRUCE_STAIRS, Direction.NORTH));
         }
         if (chance(x, 42, 1) < 0.8) {
            this.k.set(x, y + 1, 13, stair(Blocks.SPRUCE_STAIRS, Direction.SOUTH));
         }
         double c = chance(x, 43, 1);
         if (c < 0.6) {
            this.k.set(x, y + 2, 11, c < 0.2 ? Blocks.CANDLE.defaultBlockState().setValue(BlockStateProperties.CANDLES, 2).setValue(BlockStateProperties.LIT, true) : c < 0.45 ? Blocks.FLOWER_POT.defaultBlockState() : Blocks.POTTED_FERN.defaultBlockState());
         }
      }
      // the awning: sailcloth on eight poles, mended
      for (int x = -17; x <= -5; x++) {
         for (int z = 8; z <= 14; z++) {
            int up = z == 11 ? 5 : Math.abs(z - 11) == 1 ? 5 : 4;
            boolean low = Math.abs(z - 11) == 3;
            Block cloth = chance(Math.floorDiv(x, 2), 44, Math.floorDiv(z, 3)) < 0.12 ? Blocks.BROWN_WOOL : Math.floorMod(x, 4) < 2 ? Blocks.WHITE_WOOL : Blocks.LIGHT_GRAY_WOOL;
            if (low && Math.floorMod(x, 2) == 0) {
               this.k.set(x, y + up - 1, z, cloth);
            }
            this.k.set(x, y + up, z, cloth);
         }
      }
      for (int x : new int[] {-17, -11, -5}) {
         for (int z : new int[] {8, 14}) {
            for (int d = 1; d <= 3; d++) {
               this.k.set(x, y + d, z, Blocks.SPRUCE_FENCE);
            }
         }
      }
      for (int x : new int[] {-14, -8}) {
         this.k.set(x, y + 4, 11, hanging(Blocks.LANTERN));
      }
      // the hearth, and the one pot
      for (int x = -22; x <= -20; x++) {
         for (int z = 10; z <= 12; z++) {
            boolean mid = x == -21 && z == 11;
            this.k.set(x, y, z, mid ? Blocks.HAY_BLOCK : Blocks.COBBLESTONE);
            if (!mid) {
               this.k.set(x, y + 1, z, x == -20 && z == 11 ? AIR : (x + z) % 2 == 0 ? Blocks.COBBLESTONE_WALL.defaultBlockState() : slab(Blocks.COBBLESTONE_SLAB, false));
            }
         }
      }
      this.k.set(-21, y + 1, 11, Blocks.CAMPFIRE.defaultBlockState().setValue(CampfireBlock.SIGNAL_FIRE, true));
      this.k.set(-19, y + 1, 11, Blocks.CAMPFIRE.defaultBlockState());
      this.k.set(-19, y + 2, 11, Blocks.WATER_CAULDRON.defaultBlockState().setValue(BlockStateProperties.LEVEL_CAULDRON, 3));
      for (int z : new int[] {10, 12}) {
         this.k.set(-19, y + 1, z, Blocks.COBBLESTONE_WALL);
         this.k.set(-19, y + 2, z, Blocks.COBBLESTONE_WALL);
         this.k.set(-19, y + 3, z, Blocks.SPRUCE_FENCE);
      }
      this.k.set(-19, y + 4, 10, log(Blocks.STRIPPED_SPRUCE_LOG, Direction.Axis.Z));
      this.k.set(-19, y + 4, 11, log(Blocks.STRIPPED_SPRUCE_LOG, Direction.Axis.Z));
      this.k.set(-19, y + 4, 12, log(Blocks.STRIPPED_SPRUCE_LOG, Direction.Axis.Z));
      this.k.set(-19, y + 3, 11, Blocks.CHAIN);
      // stores
      this.k.set(-23, y + 1, 15, Blocks.BARREL);
      this.k.set(-22, y + 1, 15, Blocks.BARREL);
      this.k.set(-23, y + 2, 15, Blocks.BARREL);
      this.k.set(-21, y + 1, 15, Blocks.COMPOSTER);
      this.k.set(-20, y + 1, 15, Blocks.PUMPKIN);
      this.k.set(-23, y + 1, 7, log(Blocks.SPRUCE_LOG, Direction.Axis.X));
      this.k.set(-22, y + 1, 7, log(Blocks.SPRUCE_LOG, Direction.Axis.X));
      this.k.set(-22, y + 2, 7, log(Blocks.BIRCH_LOG, Direction.Axis.X));
      this.k.spot("kitchen", -17.3, y + 1, 11.5, -90);
      this.k.spot("pot", -17.3, y + 1, 11.5, 90);
      this.k.spot("guest", -14.5, y + 1, 7.5, 65);
      this.k.spot("peel.1", -13.5, y + 1, 9.5, 0);
      this.k.spot("peel.2", -11.5, y + 1, 9.5, 0);
      this.k.spot("bench.1", -9.5, y + 1, 9.5, 0);
      this.k.spot("bench.2", -9.5, y + 1, 13.5, 180);
      this.k.spot("bench.3", -12.5, y + 1, 13.5, 180);
      this.k.spot("bench.4", -7.5, y + 1, 13.5, 180);
      for (int x : new int[] {-14, -12, -10}) {
         this.k.set(x, y + 1, 9, stair(Blocks.SPRUCE_STAIRS, Direction.NORTH));
      }
      for (int x : new int[] {-10, -13, -8}) {
         this.k.set(x, y + 1, 13, stair(Blocks.SPRUCE_STAIRS, Direction.SOUTH));
      }
   }

   /** Scene 5: three logs about a small fire, a little apart, with the wall behind it. */
   private void fire() {
      int cx = -30, cz = 9, y = this.top(cx, cz);
      for (int x = cx - 4; x <= cx + 4; x++) {
         for (int z = cz - 4; z <= cz + 4; z++) {
            if (Math.hypot(x - cx, z - cz) < 4.4) {
               for (int d = y + 1; d <= this.top(x, z); d++) {
                  this.k.set(x, d, z, AIR);
               }
               for (int d = this.top(x, z); d < y; d++) {
                  this.k.set(x, d, z, Blocks.DIRT);
               }
               this.k.set(x, y, z, trodden(x, y, z));
               this.tops.put(column(x, z), y);
            }
         }
      }
      this.k.set(cx, y + 1, cz, Blocks.CAMPFIRE);
      for (int i = -1; i <= 1; i++) {
         this.k.set(cx - 3, y + 1, cz + i, stairlog(Direction.WEST));
         this.k.set(cx + i, y + 1, cz - 3, stairlog(Direction.NORTH));
         this.k.set(cx + i, y + 1, cz + 3, stairlog(Direction.SOUTH));
      }
      this.k.spot("fire.1", cx - 2.5, y + 1, cz + 0.5, -90); // Ivo looks over the fire at the wall
      this.k.spot("fire.2", cx + 0.5, y + 1, cz - 2.5, 0);
      this.k.spot("fire.3", cx + 0.5, y + 1, cz + 1.9, 180);
      this.k.spot("fire", cx - 0.2, y + 1, cz - 1.4, 60);
   }

   private static BlockState stairlog(Direction back) {
      return stair(Blocks.SPRUCE_STAIRS, back);
   }

   /** Maud's: a door on two barrels, her book, and the board with the strokes. */
   private void listTable() {
      int x = -11, z = -6, y = this.feet(x, z);
      this.k.set(x, y, z - 1, Blocks.BARREL);
      this.k.set(x, y, z, slab(Blocks.OAK_SLAB, true));
      this.k.set(x, y, z + 1, Blocks.BARREL);
      this.k.set(x, y + 1, z + 1, Blocks.LANTERN);
      this.k.set(x, y + 1, z - 1, Blocks.CANDLE.defaultBlockState().setValue(BlockStateProperties.CANDLES, 1).setValue(BlockStateProperties.LIT, true));
      // one stroke for every day: two years of them on old doors
      for (int i = -3; i <= 3; i++) {
         int by = this.feet(x + 3, z + i);
         boolean post = Math.abs(i) == 3;
         for (int d = 0; d < 3; d++) {
            this.k.set(x + 3, by + d, z + i, post ? log(Blocks.STRIPPED_OAK_LOG, Direction.Axis.Y) : d == 0 ? Blocks.OAK_FENCE.defaultBlockState() : flap(d == 1 ? Blocks.BIRCH_TRAPDOOR : Blocks.OAK_TRAPDOOR, Direction.WEST).setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.WEST));
         }
      }
      this.k.sign(x + 2, this.feet(x + 2, z - 4), z - 4, Blocks.OAK_SIGN.defaultBlockState().setValue(StandingSignBlock.ROTATION, 4), "", "Opens", "TOMORROW", "");
      this.k.spot("maud", x + 1.5, this.feet(x + 1, z), z + 0.5, 90);
      this.k.spot("list", x - 1.5, this.feet(x - 2, z), z + 0.5, -90);
   }

   // ---------------------------------------------------------------- tents

   private static final Block[] CLOTH = {Blocks.WHITE_WOOL, Blocks.LIGHT_GRAY_WOOL, Blocks.WHITE_TERRACOTTA, Blocks.WHITE_WOOL, Blocks.BROWN_WOOL, Blocks.LIGHT_GRAY_WOOL, Blocks.GREEN_TERRACOTTA, Blocks.CYAN_TERRACOTTA};
   private static final Block[] PATCH = {Blocks.PINK_TERRACOTTA, Blocks.YELLOW_TERRACOTTA, Blocks.GRAY_WOOL, Blocks.LIGHT_BLUE_TERRACOTTA, Blocks.BROWN_WOOL, Blocks.WHITE_WOOL, Blocks.RED_TERRACOTTA};

   /** In half circles, every door towards the wall of fog. */
   private void tents() {
      int[][] at = {{-20, -28}, {-20, 25}, {-9, -19}, {-9, -29}, {-9, 23}, {-9, 32}, {-31, -19}, {-31, -30}, {-31, 20}, {-31, 30}, {-35, -9}, {-40, 2 + 16}, {-41, -20}, {-44, -8}, {-43, 9}, {-20, 35}, {-20, -37}, {-42, 28}, {-42, -31}};
      for (int i = 0; i < at.length; i++) {
         this.tent(at[i][0], at[i][1], i);
      }
   }

   /** x, z: the middle of its open end. Seven wide, six deep: walls that lean together, a ridge pole, two posts. */
   private void tent(int x0, int z0, int i) {
      this.tents++;
      boolean small = i % 3 == 2;
      int half = small ? 2 : 3, deep = small ? 5 : 6, y = this.top(x0 - 2, z0);
      Block cloth = CLOTH[i % CLOTH.length], patch = PATCH[(i * 5 + 2) % PATCH.length];
      for (int x = x0 - deep; x <= x0 + 1; x++) {
         for (int z = z0 - half - 1; z <= z0 + half + 1; z++) {
            for (int d = y + 1; d <= this.top(x, z); d++) {
               this.k.set(x, d, z, AIR);
            }
            for (int d = this.top(x, z); d < y; d++) {
               this.k.set(x, d, z, Blocks.DIRT);
            }
            this.k.set(x, y, z, trodden(x, y, z));
            this.tops.put(column(x, z), y);
         }
      }
      for (int d = 0; d < deep; d++) {
         int x = x0 - d;
         for (int z = -half; z <= half; z++) {
            int up = half + 1 - Math.abs(z);
            double c = chance(x0 + d / 2, i, z0 + (z + 9) / 2);
            Block b = c < 0.13 ? patch : cloth;
            this.k.set(x, y + up, z0 + z, b);
            if (d == deep - 1) { // the back wall
               for (int w = 1; w < up; w++) {
                  this.k.set(x, y + w, z0 + z, chance(x, w, z0 + z) < 0.15 ? patch : cloth);
               }
            }
         }
      }
      // poles that stand out at the front, and a rope's peg to each side
      for (int d = 1; d <= half; d++) {
         this.k.set(x0 + 1, y + d, z0 - half - (d == half ? 0 : 0), d == 1 ? Blocks.SPRUCE_FENCE.defaultBlockState() : AIR);
         this.k.set(x0 + 1, y + d, z0 + half, d == 1 ? Blocks.SPRUCE_FENCE.defaultBlockState() : AIR);
      }
      this.k.set(x0 + 1, y + half + 1, z0, log(Blocks.STRIPPED_SPRUCE_LOG, Direction.Axis.X));
      this.k.set(x0 - deep, y + half + 1, z0, log(Blocks.STRIPPED_SPRUCE_LOG, Direction.Axis.X));
      // inside: somewhere to sleep, light
      Block bed = new Block[] {Blocks.BROWN_CARPET, Blocks.GRAY_CARPET, Blocks.GREEN_CARPET, Blocks.LIGHT_GRAY_CARPET}[i % 4];
      int bx = x0 - deep + 2;
      this.k.set(bx, y + 1, z0 - half + 2 - (small ? 1 : 0) + (small ? 1 : 0), Blocks.HAY_BLOCK);
      this.k.set(bx, y + 2, z0 - half + 2, AIR);
      this.k.set(bx + 1, y + 1, z0 - half + 2, bed);
      if (!small) {
         this.k.set(bx, y + 1, z0 + 1, i % 2 == 0 ? Blocks.BARREL : Blocks.CRAFTING_TABLE);
         this.k.set(bx + 1, y + 1, z0 + 1, bed);
      }
      this.k.set(x0 - 2, y + half, z0, hanging(i % 5 == 3 ? Blocks.SOUL_LANTERN : Blocks.LANTERN));
      // something of their own before the door
      int fx = x0 + 2, fz = z0 + half, fy = this.feet(fx, fz);
      switch (i % 9) {
         case 0 -> {
            this.k.set(fx, fy, fz, stair(Blocks.OAK_STAIRS, Direction.WEST));
            this.k.set(fx, fy, fz - 1, Blocks.POTTED_DANDELION);
         }
         case 1 -> { // a line with washing
            for (int d = 0; d < 3; d++) {
               this.k.set(fx, fy + d, fz + 1, Blocks.SPRUCE_FENCE);
            }
            this.k.set(fx + 1, fy + 2, fz + 1, Blocks.SPRUCE_FENCE);
            this.k.set(fx + 2, fy + 2, fz + 1, Blocks.SPRUCE_FENCE);
            this.k.set(fx + 1, fy + 1, fz + 1, flap(Blocks.BIRCH_TRAPDOOR, Direction.NORTH));
            this.k.set(fx + 3, fy + 2, fz + 1, Blocks.SPRUCE_FENCE);
            this.k.set(fx + 3, fy + 1, fz + 1, Blocks.SPRUCE_FENCE);
            this.k.set(fx + 3, fy, fz + 1, Blocks.SPRUCE_FENCE);
         }
         case 2 -> this.k.set(fx, fy, fz, Blocks.LOOM.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.EAST));
         case 3 -> {
            this.k.set(fx, fy, fz, Blocks.BARREL);
            this.k.set(fx, fy + 1, fz, Blocks.CANDLE.defaultBlockState().setValue(BlockStateProperties.CANDLES, 3).setValue(BlockStateProperties.LIT, true));
         }
         case 4 -> {
            this.k.set(fx, fy, fz, stair(Blocks.BIRCH_STAIRS, Direction.WEST));
            this.k.set(fx, fy, fz - 1, slab(Blocks.BIRCH_SLAB, false));
         }
         case 5 -> this.k.set(fx, fy, fz, Blocks.BEE_NEST.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.EAST));
         case 6 -> {
            this.k.set(fx, fy, fz, Blocks.POTTED_CORNFLOWER);
            this.k.set(fx, fy, fz - 1, Blocks.POTTED_POPPY);
         }
         case 7 -> this.k.set(fx, fy, fz, Blocks.SMITHING_TABLE);
         default -> {
            this.k.set(fx, fy, fz, log(Blocks.BIRCH_LOG, Direction.Axis.Z));
            this.k.set(fx, fy, fz - 1, log(Blocks.BIRCH_LOG, Direction.Axis.Z));
         }
      }
      this.k.spot("tent." + (i + 1), x0 + 1.5, this.feet(x0 + 1, z0), z0 + 0.5, -90);
      this.k.spot("in." + (i + 1), x0 - 1.5, y + 1, z0 + 0.5, -90);
   }

   private void beans() {
      for (int x = -58; x <= -50; x++) {
         for (int z = -30; z <= -18; z++) {
            int y = this.top(x, z);
            if (Math.abs(z + 24) == 6 || x == -58 || x == -50) {
               this.k.set(x, y + 1, z, z == -24 && x == -50 ? AIR : Blocks.SPRUCE_FENCE.defaultBlockState());
            } else if (x % 3 == 0) {
               this.k.set(x, y, z, z == -24 ? Blocks.WATER.defaultBlockState() : Blocks.COARSE_DIRT.defaultBlockState());
               if (z == -24) {
                  this.k.set(x, y - 1, z, Blocks.CLAY);
               }
            } else {
               this.k.set(x, y, z, Blocks.FARMLAND.defaultBlockState().setValue(BlockStateProperties.MOISTURE, 7));
               this.k.set(x, y + 1, z, Blocks.POTATOES.defaultBlockState().setValue(CropBlock.AGE, 3 + (int)(chance(x, 51, z) * 5)));
            }
         }
      }
      this.k.spot("beans", -51.5, this.feet(-52, -22), -21.5, 90);
   }

   // ---------------------------------------------------------------- what grows, and names

   private void growth() {
      for (int x = WEST; x <= EAST; x++) {
         for (int z = -WIDE - 20; z <= WIDE + 20; z++) {
            if (ours(x, z) < 0.5) {
               continue;
            }
            int y = this.top(x, z);
            BlockState under = this.k.get(x, y, z);
            double water = this.mere(x, z), c = chance(x, 61, z), patch = noise(x + 300, z, 7);
            if (water > 0) {
               // reeds in the shallows, and lilies
               if (y == -2 && patch > 0.52 && c < 0.55 && Math.abs(z) > 6 && this.k.get(x, -1, z) != null && this.k.get(x, -1, z).is(Blocks.WATER)) {
                  this.k.set(x, y + 1, z, Blocks.TALL_SEAGRASS.defaultBlockState());
                  this.k.set(x, y + 1, z, Blocks.SEAGRASS);
               }
               if (this.k.get(x, -1, z) != null && this.k.get(x, -1, z).is(Blocks.WATER) && this.k.free(x, 0, z) && Math.abs(z) > 8 && patch > 0.6 && c > 0.9) {
                  this.k.set(x, 0, z, Blocks.LILY_PAD);
               }
               continue;
            }
            if (under == null || !this.k.free(x, y + 1, z) || this.k.get(x, y + 1, z) != null) {
               continue;
            }
            boolean bank = water > -2.6 && x > 2;
            if (bank && Math.abs(z) > 7 && c < 0.5 && (under.is(Blocks.GRASS_BLOCK) || under.is(Blocks.PODZOL) || under.is(Blocks.COARSE_DIRT))) {
               if (this.wetBeside(x, y, z) && c < 0.34) {
                  int tall = 1 + (int)(chance(x, 62, z) * 3);
                  for (int d = 1; d <= tall; d++) {
                     this.k.set(x, y + d, z, Blocks.SUGAR_CANE);
                  }
               } else if (!under.is(Blocks.COARSE_DIRT)) {
                  this.k.set(x, y + 1, z, Blocks.LARGE_FERN.defaultBlockState());
                  this.k.set(x, y + 2, z, Blocks.LARGE_FERN.defaultBlockState().setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, net.minecraft.world.level.block.state.properties.DoubleBlockHalf.UPPER));
               }
            } else if (under.is(Blocks.GRASS_BLOCK) && c < 0.3 * patch + 0.06) {
               this.k.set(x, y + 1, z, c < 0.02 ? Blocks.OXEYE_DAISY : c < 0.05 ? Blocks.FERN : Blocks.SHORT_GRASS);
            } else if (under.is(Blocks.COARSE_DIRT) && c < 0.03) {
               this.k.set(x, y + 1, z, Blocks.DEAD_BUSH);
            }
         }
      }
   }

   private boolean wetBeside(int x, int y, int z) {
      for (Direction to : Direction.Plane.HORIZONTAL) {
         BlockState s = this.k.get(x + to.getStepX(), y, z + to.getStepZ());
         if (s != null && s.is(Blocks.WATER)) {
            return true;
         }
      }
      return false;
   }

   private void names() {
      Chapter5Kit k = this.k;
      k.spot("start", -150, this.feet(-150, (int)Math.round(roadZ(-150))), Math.round(roadZ(-150)) + 0.5, -90);
      k.spot("rise", -65.5, this.feet(-66, 0), 0.5, -90);
      k.spot("rise.tess", -64.5, this.feet(-65, 2), 2.5, -90);
      k.spot("gate", -46.5, this.feet(-47, 0), 0.5, -90);
      k.spot("shore", -4.5, this.feet(-5, 0), 0.5, -90);
      k.spot("shore.tess", -4.5, this.feet(-5, 2), 2.5, -90);
      int[][] crowd = {{-3, -5}, {-2, -8}, {-4, -10}, {-2, -13}, {-4, -16}, {-3, 6}, {-2, 9}, {-4, 11}, {-2, 14}, {-4, 17}, {-5, -7}, {-5, 8}};
      for (int i = 0; i < crowd.length; i++) {
         k.spot("crowd." + (i + 1), crowd[i][0] + 0.5, this.feet(crowd[i][0], crowd[i][1]), crowd[i][1] + 0.5, -90);
      }
      k.spot("bed", -18.5 - 1.0, this.feet(-21, 25), 25.5, -90);
      // the three who sit over the water, and a place for a fourth; the end that the camp goes to, still in clear air
      for (int i = 0; i < 4; i++) {
         k.spot("end." + (i + 1), 15.5, 1, -1.5 + i * 1.3, -90);
      }
      k.spot("cause.in", 1.5, 1, 0.5, -90);
      k.spot("cause.mid", 40.5, 1, 0.5, -90);
      k.spot("cause.out", 76.5, 1, 0.5, -90);
      k.spot("wake", -1.5, 1, 1.5, -90);
      k.spot("wake.tess", -0.5, 1, 3.0, -90);
      k.spot("iron", -2.5, this.feet(-3, -5), -4.5, -90);
      for (int i = 0; i < 4; i++) {
         k.spot("dawn." + (i + 1), new double[] {2.5, 3.5, 0.5, 1.5}[i], 1, new double[] {-1.5, 1.5, 1.0, -2.0}[i], new double[] {20, 110, -90, -20}[i]);
      }
      k.spot("day.c5_hob", -33.5, this.feet(-34, -4), -3.5, -90);
      k.spot("day.c5_sella", -18.0, this.feet(-18, -26), -25.5, -90);
      k.spot("day.c5_girl", -49.0, this.feet(-49, -25), -24.5, 90);
      k.spot("day.c5_smith", -6.5, this.feet(-7, 21), 20.5, -90);
      k.spot("day.c5_mother", -28.5, this.feet(-29, -16), -15.5, -90);
      k.spot("day.c5_fenn", -14.5, this.feet(-15, -2), -2.0, -80);
      k.spot("day.c5_oda", -14.5, this.feet(-15, -9), -8.0, -80);
      k.spot("sella.in", -21.5, this.feet(-22, -28), -27.5, -90);
      k.spot("ruddock", -47.5, this.feet(-48, 20), 20.5, -90);
      k.spot("leave", -75.5, this.feet(-76, (int)Math.round(roadZ(-76))), roadZ(-76) + 0.5, 90);
      k.spot("wall", LONG + 1.5, this.feet(LONG + 1, 0), 0.5, -90);
   }

   /** What is no block: the clock's face and the boots. Ours carry a mark, so that a second building does not double them. */
   private void things() {
      ServerLevel level = this.k.level;
      BlockPos o = this.k.o;
      var box = new net.minecraft.world.phys.AABB(o.getX() + WEST, o.getY() - 20, o.getZ() - 80, o.getX() + EAST, o.getY() + 60, o.getZ() + 80);
      level.getEntities((net.minecraft.world.entity.Entity)null, box, e -> e.getTags().contains("c5.thing")).forEach(net.minecraft.world.entity.Entity::discard);
      int x = -111, z = (int)Math.round(roadZ(x)) + 5, y = this.feet(x, z);
      var clock = new net.minecraft.world.entity.decoration.ItemFrame(level, o.offset(x, y + 2, z - 1), Direction.NORTH);
      clock.setItem(new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.CLOCK), false);
      clock.setInvisible(true);
      clock.setInvulnerable(true);
      clock.addTag("c5.thing");
      level.addFreshEntity(clock);
      x = -97;
      z = (int)Math.round(roadZ(x)) + 5;
      var boots = new net.minecraft.world.entity.decoration.ArmorStand(level, o.getX() + x + 0.5, o.getY() + this.feet(x, z), o.getZ() + z + 0.5);
      boots.setItemSlot(net.minecraft.world.entity.EquipmentSlot.FEET, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.LEATHER_BOOTS));
      boots.setYRot(-90.0F);
      boots.setInvisible(true);
      boots.setInvulnerable(true);
      boots.setNoGravity(true);
      boots.addTag("c5.thing");
      level.addFreshEntity(boots);
      // behind the fog, for chapter 6: on whatever ground is there
      int ix = o.getX() + 136, iz = o.getZ();
      level.getChunk(ix >> 4, iz >> 4);
      com.huntercampaign.places.Spots.set(level, "c5.in", new net.minecraft.world.phys.Vec3(ix + 0.5, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, ix, iz), iz + 0.5), -90.0F);
   }
}
