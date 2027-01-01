package com.huntercampaign.chapters;

import static com.huntercampaign.chapters.Chapter3Kit.chance;
import static com.huntercampaign.chapters.Chapter3Kit.flap;
import static com.huntercampaign.chapters.Chapter3Kit.log;
import static com.huntercampaign.chapters.Chapter3Kit.mix;
import static com.huntercampaign.chapters.Chapter3Kit.noise;
import static com.huntercampaign.chapters.Chapter3Kit.slab;
import static com.huntercampaign.chapters.Chapter3Kit.smooth;
import static com.huntercampaign.chapters.Chapter3Kit.stair;
import static com.huntercampaign.chapters.Chapter3Kit.under;

import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.StandingSignBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

/**
 * Madder: the line on the road where the green stops, the white town of the dyers, and under it the one cellar that still has
 * its colours (docs/campaign/CHAPTER-3.md). The town is drawn pale; {@link Chapter3Colour} knows what each block was before.
 * x runs inwards (east), the square lies round 0, 0.
 */
public final class Chapter3Place {
   /** Where the square goes; a test moves it. */
   static BlockPos origin = new BlockPos(-19275, 66, -1500);
   static final double WIDE = 56, DEEP = 48;
   static final int LINE = -88;
   /** The cellar: its middle, half its length and width, the floor's top block. */
   static final int CX = 51, CL = 18, CW = 11, CF = -20;
   static final int[] RED = {42, -6}, BLUE = {42, 6}, YELLOW = {60, -6};
   private static final Block ROOF = Blocks.POLISHED_DIORITE_STAIRS, ROOF2 = Blocks.DIORITE_STAIRS, TIMBER = Blocks.BONE_BLOCK, PLANK = Blocks.BIRCH_PLANKS;
   private static final Chapter3Kit.Stuff WALL = mix(Blocks.CALCITE, Blocks.CALCITE, Blocks.SMOOTH_QUARTZ, Blocks.CALCITE, Blocks.WHITE_CONCRETE);
   private static final Chapter3Kit.Stuff FOOT = mix(Blocks.ANDESITE, Blocks.POLISHED_ANDESITE, Blocks.ANDESITE, Blocks.STONE);
   private static final Chapter3Kit.Stuff PAVING = mix(Blocks.POLISHED_ANDESITE, Blocks.ANDESITE, Blocks.DIORITE, Blocks.DIORITE, Blocks.ANDESITE);
   private static final Chapter3Kit.Stuff PATH = mix(Blocks.GRAVEL, Blocks.DIORITE, Blocks.GRAVEL, Blocks.ANDESITE);
   private static final Chapter3Kit.Stuff PALE = mix(Blocks.LIGHT_GRAY_CONCRETE_POWDER, Blocks.WHITE_CONCRETE_POWDER, Blocks.WHITE_CONCRETE_POWDER, Blocks.LIGHT_GRAY_CONCRETE_POWDER, Blocks.CLAY);

   private final Chapter3Kit k;
   private final Long2IntOpenHashMap graded = new Long2IntOpenHashMap();
   private int homes, walks;

   private Chapter3Place(Chapter3Kit k) {
      this.k = k;
   }

   // ---------------------------------------------------------------- building

   static BlockPos middle(ServerLevel level) {
      Chapter3Ground land = Chapter3Ground.of(level);
      if (land.middle == Long.MIN_VALUE) {
         // the height most of the town's ground lies at
         java.util.List<Integer> all = new java.util.ArrayList<>();
         for (int x = -48; x <= 48; x += 8) {
            for (int z = -40; z <= 40; z += 8) {
               all.add(land.height(level, origin.getX() + x, origin.getZ() + z));
            }
         }
         all.sort(null);
         land.middle = new BlockPos(origin.getX(), Math.max(level.getSeaLevel(), all.get(all.size() / 2)), origin.getZ()).asLong();
         land.setDirty();
      }
      return BlockPos.of(land.middle);
   }

   public static void build(ServerLevel level) {
      Chapter3Kit kit = draw(level);
      kit.place();
      Chapter3Colour.again(level);
   }

   private static Chapter3Kit drawn;

   static Chapter3Kit draw(ServerLevel level) {
      BlockPos o = middle(level);
      if (drawn == null || drawn.level != level || !drawn.o.equals(o)) {
         Chapter3Kit k = new Chapter3Kit(level, o);
         new Chapter3Place(k).all();
         drawn = k;
      }
      return drawn;
   }

   static void forget() {
      drawn = null;
   }

   private void all() {
      this.ground();
      this.stream();
      this.streets();
      this.line();
      this.square();
      this.sickhouse();
      this.dyehouse();
      this.loft(1, -20, -29, Direction.SOUTH);
      this.loft(2, -13, 29, Direction.NORTH);
      this.loft(3, 18, 30, Direction.NORTH);
      this.houses();
      this.washing();
      this.trees();
      this.cellar();
      this.walksAbout();
   }

   // ---------------------------------------------------------------- the land

   static double far(double x, double z) {
      return Math.hypot(x / WIDE, z / DEEP);
   }

   private int g(int x, int z) {
      if (far(x, z) < 1) {
         return 0;
      }
      long key = Chapter3Kit.key(x, 0, z);
      int known = this.graded.getOrDefault(key, Integer.MIN_VALUE);
      if (known == Integer.MIN_VALUE) {
         double sum = 0;
         for (int i = -1; i <= 1; i++) {
            for (int j = -1; j <= 1; j++) {
               sum += this.k.raw(x + i * 3, z + j * 3);
            }
         }
         known = (int)Math.round(sum / 9 * smooth((far(x, z) - 1) / 0.42));
         this.graded.put(key, known);
      }
      return known;
   }

   /** The pale land the builders lay: the town, its rim, and the strip along the road up to the line. */
   private static boolean pale(int x, int z) {
      return far(x, z) < 1.3 + 0.1 * (noise(x, 2, z, 9) - 0.5) || x >= LINE && x < 0 && Math.abs(z) < 19 + 6 * (noise(x, 3, z, 7) - 0.5);
   }

   private static double road(double z) {
      return Math.abs(z);
   }

   private void ground() {
      for (int x = LINE - 16; x <= 78; x++) {
         for (int z = -66; z <= 66; z++) {
            boolean pale = pale(x, z), way = x < LINE && Math.abs(z) < 4;
            if (!pale && !way) {
               continue;
            }
            int g = this.g(x, z), raw = this.k.raw(x, z);
            if (far(x, z) > 1.02 && Math.abs(raw - g) > 9) {
               continue; // a steep bank of its own: it stays
            }
            for (int y = Math.min(raw, g - 2) - 1; y < g; y++) {
               this.k.set(x, y, z, pale ? y > g - 3 ? Blocks.LIGHT_GRAY_CONCRETE_POWDER : Blocks.ANDESITE : Blocks.DIRT);
            }
            this.k.set(x, g, z, pale ? PALE.at(x, 0, z) : Blocks.GRASS_BLOCK.defaultBlockState());
            this.k.clear(x, z, g + 1);
            if (!pale && chance(x, 4, z) < 0.35 && Math.abs(z) > 2) {
               this.k.set(x, g + 1, z, chance(x, 5, z) < 0.2 ? Blocks.POPPY : chance(x, 5, z) < 0.35 ? Blocks.CORNFLOWER : chance(x, 5, z) < 0.5 ? Blocks.DANDELION : Blocks.SHORT_GRASS);
            }
         }
      }
   }

   private static double brook(double z) {
      return -33 + 3.2 * Math.sin(z / 9.5);
   }

   private void stream() {
      for (int z = -46; z <= 46; z++) {
         for (int x = -42; x <= -22; x++) {
            double off = Math.abs(x - brook(z));
            if (far(x, z) > 0.96 || off > 4.2) {
               continue;
            }
            if (off < 2.6) {
               this.k.set(x, -3, z, Blocks.ANDESITE);
               this.k.set(x, -2, z, chance(x, 6, z) < 0.5 ? Blocks.CLAY : Blocks.DIORITE);
               this.k.set(x, -1, z, Blocks.WATER);
               this.k.set(x, 0, z, Chapter3Kit.AIR);
               this.k.set(x, 1, z, Chapter3Kit.AIR);
            } else if (off < 3.7) {
               this.k.set(x, -1, z, Blocks.ANDESITE);
               this.k.set(x, 0, z, chance(x, 7, z) < 0.5 ? Blocks.POLISHED_ANDESITE : Blocks.ANDESITE);
            }
         }
      }
      for (int z : new int[] {-20, 19}) {
         this.wheel((int)Math.round(brook(z)), z);
      }
   }

   /** A mill wheel standing in the brook, its axle on two posts. */
   private void wheel(int x, int z) {
      int y = 3;
      for (int a = -5; a <= 5; a++) {
         for (int b = -5; b <= 5; b++) {
            double r = Math.hypot(a, b);
            if (r < 5.2 && r > 4.2) {
               this.k.set(x, y + b, z + a, PLANK);
            } else if (r >= 1 && r <= 4.3 && (a == 0 || b == 0)) {
               this.k.set(x, y + b, z + a, log(TIMBER, a == 0 ? Direction.Axis.Y : Direction.Axis.Z));
            }
            if (r < 5.2 && r > 4.2 && (Math.abs(a) * 7 + Math.abs(b) * 3) % 4 == 0) {
               this.k.soft(x - 1, y + b, z + a, slab(Blocks.BIRCH_SLAB, a % 2 == 0));
               this.k.soft(x + 1, y + b, z + a, slab(Blocks.BIRCH_SLAB, a % 2 == 0));
            }
         }
      }
      for (int i = -3; i <= 3; i++) {
         this.k.set(x + i, y, z, log(TIMBER, Direction.Axis.X));
      }
      for (int side = -1; side <= 1; side += 2) {
         for (int h = -2; h < y; h++) {
            this.k.set(x + side * 3, h, z, log(TIMBER, Direction.Axis.Y));
         }
         this.k.set(x + side * 3, y + 1, z, slab(Blocks.BIRCH_SLAB, false));
      }
   }

   private static final double[][] STREETS = {{2.6, -50, 0, 22, 0}, {1.7, 0, -11, 0, -21}, {1.7, 2, 11, 2, 40}, {1.5, 12, -9, 34, -26}, {1.5, 13, 9, 37, 20}, {1.5, -24, -31, -24, 31}, {1.5, -24, -20, -1, -16}, {1.5, -24, 18, 2, 18}, {1.5, 2, 18, 26, 21}, {1.4, 34, -26, 44, -12}};

   private static double street(double x, double z) {
      double best = (1 - Math.hypot(x / 19.0, z / 13.5)) * 14;
      for (double[] s : STREETS) {
         double bx = s[3] - s[1], bz = s[4] - s[2], t = Math.clamp(((x - s[1]) * bx + (z - s[2]) * bz) / (bx * bx + bz * bz), 0.0, 1.0);
         best = Math.max(best, s[0] + 0.7 * (noise(x, 5, z, 4) - 0.5) - Math.hypot(x - s[1] - t * bx, z - s[2] - t * bz));
      }
      return best;
   }

   private void streets() {
      for (int x = LINE - 16; x <= 52; x++) {
         for (int z = -44; z <= 44; z++) {
            double in = x < -50 ? 2.6 + 0.9 * (noise(x, 5, z, 4) - 0.5) - road(z) : street(x, z);
            if (in <= 0 || in < 0.6 && chance(x, 1, z) < 0.35 || x >= -50 && Math.abs(x - brook(z)) < 3.7) {
               continue;
            }
            int g = this.g(x, z);
            if (x < LINE) {
               this.k.set(x, g, z, chance(x, 8, z) < 0.7 ? Blocks.DIRT_PATH : Blocks.COARSE_DIRT);
               this.k.plan.remove(Chapter3Kit.key(x, g + 1, z));
            } else {
               this.k.set(x, g, z, (Math.hypot(x / 19.0, z / 13.5) < 1 ? PAVING : PATH).at(x, g, z));
            }
         }
      }
      // the bridge
      for (int x = -38; x <= -28; x++) {
         int up = Math.abs(x + 33) < 4 ? 1 : 0;
         for (int z = -2; z <= 2; z++) {
            this.k.set(x, 0, z, up == 1 ? PLANK.defaultBlockState() : Math.abs(x + 33) == 4 ? PLANK.defaultBlockState() : this.k.get(x, 0, z) == null ? PLANK.defaultBlockState() : this.k.get(x, 0, z));
            if (up == 1) {
               this.k.set(x, 1, z, slab(Blocks.BIRCH_SLAB, false));
            }
         }
         for (int z = -3; z <= 3; z += 6) {
            this.k.set(x, 0, z, log(TIMBER, Direction.Axis.X));
            this.k.set(x, 1, z, Blocks.BIRCH_FENCE);
            if (Math.abs(x + 33) == 5 || x == -33) {
               this.k.set(x, 2, z, Blocks.BIRCH_FENCE);
            }
            if (x == -33) {
               this.k.set(x, 3, z, Blocks.LANTERN);
            }
         }
      }
   }

   // ---------------------------------------------------------------- the line

   private void line() {
      int x = LINE - 3, g = this.g(x, 4);
      this.k.set(x, g, 4, Blocks.GRASS_BLOCK);
      for (int y = 1; y <= 3; y++) {
         this.k.set(x, g + y, 4, Blocks.SPRUCE_FENCE);
      }
      this.k.set(x, g + 2, 5, Blocks.RED_WOOL);
      this.k.set(x, g + 1, 5, Blocks.RED_WALL_BANNER.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, Direction.WEST));
      this.k.set(x - 1, g + 2, 4, Blocks.RED_WALL_BANNER.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, Direction.WEST));
      this.k.set(x, g + 1, 5, Chapter3Kit.AIR);
      this.k.set(x, g + 2, 5, Blocks.RED_CARPET.defaultBlockState());
      this.k.plan.remove(Chapter3Kit.key(x, g + 2, 5));
      this.k.plan.remove(Chapter3Kit.key(x, g + 1, 5));
      // the milestone, right on the line: one half of it mossy
      int s = this.g(LINE, -5);
      this.k.set(LINE, s, -5, Blocks.ANDESITE);
      this.k.set(LINE - 1, s, -5, Blocks.GRASS_BLOCK);
      this.k.set(LINE - 1, s + 1, -5, Blocks.MOSSY_COBBLESTONE);
      this.k.set(LINE, s + 1, -5, Blocks.POLISHED_DIORITE);
      this.k.sign(LINE - 2, s + 1, -3, Blocks.SPRUCE_SIGN.defaultBlockState().setValue(StandingSignBlock.ROTATION, 4), "MADDER", "", "Dyers to", "everybody");
      this.k.set(LINE - 2, s, -3, Blocks.GRASS_BLOCK);
      this.k.spot("line", LINE - 2.5, this.g(LINE - 3, 0) + 1, 0.5, -90);
      this.k.spot("line.start", LINE - 11.5, this.g(LINE - 12, 0) + 1, 0.5, -90);
      this.k.spot("line.tess", LINE + 1.5, this.g(LINE + 1, 1) + 1, 1.5, 90);
      this.k.spot("line.post", LINE - 2.5, this.g(LINE - 3, 2) + 1, 2.5, 0);
      this.k.spot("line.stone", LINE - 0.5, s + 1, -3.5, 20);
      this.k.spot("gate", -47.5, 1, 0.5, -90);
   }

   // ---------------------------------------------------------------- the square

   private void square() {
      int n = 0;
      for (int row = -1; row <= 1; row += 2) {
         for (int i = 0; i < 6; i++) {
            int x = -13 + i * 5 + (i > 2 ? 1 : 0), z = row * 7;
            this.vat(x, z, 1, n++ % 3 == 2 ? 2 : 1, Blocks.WHITE_STAINED_GLASS.defaultBlockState());
         }
      }
      // the pump, in the middle
      for (int a = -2; a <= 2; a++) {
         for (int b = -2; b <= 2; b++) {
            if (Math.abs(a) + Math.abs(b) < 4) {
               this.k.set(a, 0, b, Blocks.POLISHED_ANDESITE);
            }
         }
      }
      this.k.set(0, 1, 0, Blocks.POLISHED_DIORITE);
      this.k.set(0, 2, 0, Blocks.QUARTZ_PILLAR);
      this.k.set(0, 3, 0, Blocks.SMOOTH_STONE_SLAB);
      this.k.set(-1, 1, 0, Blocks.WATER_CAULDRON.defaultBlockState().setValue(BlockStateProperties.LEVEL_CAULDRON, 3));
      this.k.set(-1, 2, 0, Blocks.TRIPWIRE_HOOK.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, Direction.WEST));
      this.k.set(0, 1, 1, stair(Blocks.POLISHED_DIORITE_STAIRS, Direction.NORTH));
      this.k.set(0, 1, -1, stair(Blocks.POLISHED_DIORITE_STAIRS, Direction.SOUTH));
      for (int[] at : new int[][] {{-17, -9}, {17, -9}, {-17, 9}, {16, 9}}) {
         this.lamp(at[0], at[1]);
      }
      this.k.spot("square", -5.5, 1, 0.5, -90);
      this.k.spot("vats", -7.5, 1, -3.5, 180);
      this.k.spot("vats.by", -10.0, 1, -3.5, -45);
      this.k.spot("bastian.from", 15.5, 1, 2.5, 90);
      this.k.spot("bastian", -5.5, 1, 1.9, 120);
      this.k.spot("pia", -3.5, 1, -3.4, 110);
      this.k.spot("pump", -2.5, 1, 2.5, -135);
      this.k.spot("pump.hesper", 1.5, 1, 2.5, 120);
      this.k.spot("greer", 3.5, 2, -4.5, 40);
      this.k.spot("phial.orla", 2.5, 1, 4.5, 130);
      this.k.spot("phial.pia", 0.5, 1, 4.9, 150);
      this.k.spot("phial.tess", -4.5, 1, 4.0, -110);
      this.k.spot("phial", -2.0, 1, -2.0, -90);
   }

   private void lamp(int x, int z) {
      this.k.set(x, 0, z, Blocks.POLISHED_ANDESITE);
      for (int y = 1; y <= 3; y++) {
         this.k.set(x, y, z, Blocks.BIRCH_FENCE);
      }
      this.k.set(x, 4, z, Blocks.LANTERN);
   }

   /** A round vat: a ring of staves, and what is in it. */
   private void vat(int x, int z, int r, int high, BlockState in) {
      for (int a = -r - 1; a <= r + 1; a++) {
         for (int b = -r - 1; b <= r + 1; b++) {
            double d = Math.hypot(a, b);
            if (d < r + 0.5) {
               this.k.set(x + a, 0, z + b, Blocks.WHITE_CONCRETE);
               for (int y = 1; y < high; y++) {
                  this.k.set(x + a, y, z + b, Blocks.WHITE_CONCRETE);
               }
               this.k.set(x + a, high, z + b, in);
            } else if (d < r + 1.45) {
               for (int y = 1; y <= high; y++) {
                  this.k.set(x + a, y, z + b, log(Math.floorMod(a + b, 2) == 0 && y == high ? Blocks.BONE_BLOCK : Blocks.STRIPPED_BIRCH_LOG, Direction.Axis.Y));
               }
            }
         }
      }
   }

   // ---------------------------------------------------------------- houses

   /** A house's own directions: u along its front, v out of the door. */
   private record Turn(int x, int z, Direction front) {
      Direction side() {
         return this.front.getClockWise();
      }

      int x(int u, int v) {
         return this.x + this.side().getStepX() * u + this.front.getStepX() * v;
      }

      int z(int u, int v) {
         return this.z + this.side().getStepZ() * u + this.front.getStepZ() * v;
      }
   }

   private void at(Turn t, int u, int y, int v, BlockState s) {
      this.k.set(t.x(u, v), y, t.z(u, v), s);
   }

   /** Walls, windows, a door, a roof with its ridge along the front; empty inside. high: wall height. */
   private void shell(Turn t, int w, int d, int high, boolean steep) {
      Direction front = t.front, back = front.getOpposite(), side = t.side();
      for (int u = -w; u <= w; u++) {
         for (int v = -d; v <= d; v++) {
            this.at(t, u, -1, v, FOOT.at(u, 0, v));
            this.at(t, u, 0, v, Math.abs(u) == w || Math.abs(v) == d ? FOOT.at(t.x(u, v), 0, t.z(u, v)) : PLANK.defaultBlockState());
            boolean edge = Math.abs(u) == w || Math.abs(v) == d, corner = Math.abs(u) == w && Math.abs(v) == d;
            for (int y = 1; y <= high; y++) {
               if (!edge) {
                  this.at(t, u, y, v, Chapter3Kit.AIR);
                  continue;
               }
               boolean post = corner || Math.abs(v) == d && Math.floorMod(u, 4) == 0 && w > 4 && Math.abs(u) > 1;
               BlockState s = y == high ? log(TIMBER, corner ? Direction.Axis.Y : Math.abs(v) == d ? side.getAxis() : front.getAxis()) : post ? log(TIMBER, Direction.Axis.Y) : y == 1 ? FOOT.at(t.x(u, v), y, t.z(u, v)) : WALL.at(t.x(u, v), y, t.z(u, v));
               this.at(t, u, y, v, s);
            }
         }
      }
      // windows
      for (int u = -w + 2; u <= w - 2; u++) {
         for (int s = -1; s <= 1; s += 2) {
            boolean here = Math.floorMod(u, 4) == 2 && Math.abs(u) > 1;
            if (here && high >= 4) {
               this.window(t, u, s * d, s > 0 ? front : back, side);
            }
         }
      }
      for (int s = -1; s <= 1; s += 2) {
         if (d >= 3) {
            this.window(t, s * w, 0, s > 0 ? side : side.getOpposite(), front);
         }
      }
      // the door, with a step and a small roof
      BlockState door = Blocks.BIRCH_DOOR.defaultBlockState().setValue(DoorBlock.FACING, back);
      this.at(t, 0, 1, d, door);
      this.at(t, 0, 2, d, door.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER));
      this.at(t, 0, 0, d + 1, Blocks.POLISHED_ANDESITE.defaultBlockState());
      for (int u = -1; u <= 1; u++) {
         this.at(t, u, 3, d + 1, slab(Blocks.POLISHED_DIORITE_SLAB, true));
      }
      for (int u = -1; u <= 1; u += 2) {
         this.at(t, u, 1, d, log(TIMBER, Direction.Axis.Y));
         this.at(t, u, 2, d, log(TIMBER, Direction.Axis.Y));
         this.at(t, u, 2, d + 1, flap(Blocks.BIRCH_TRAPDOOR, u < 0 ? side.getOpposite() : side));
      }
      // the roof: up from front and back to the ridge
      int y = high;
      for (int v = d + 1; v >= 0; v--) {
         y = high + (d + 1 - v) * (steep && v < d ? 1 : 1);
         for (int u = -w - 1; u <= w + 1; u++) {
            Block tile = noise(t.x(u, v), y, t.z(u, v), 3) > 0.62 ? ROOF2 : ROOF;
            if (v == 0) {
               this.at(t, u, y, 0, slab(Blocks.POLISHED_DIORITE_SLAB, false));
               if (Math.abs(u) <= w) {
                  this.at(t, u, y - 1, 0, Math.abs(u) == w ? log(TIMBER, Direction.Axis.Y) : PLANK.defaultBlockState());
               }
               continue;
            }
            this.at(t, u, y, v, stair(tile, back));
            this.at(t, u, y, -v, stair(tile, front));
            if (Math.abs(u) == w + 1) {
               this.at(t, u, y - 1, v, under(Blocks.BIRCH_STAIRS, front));
               this.at(t, u, y - 1, -v, under(Blocks.BIRCH_STAIRS, back));
            }
         }
         // the gables, and air under the slope
         for (int s = -1; s <= 1; s += 2) {
            for (int a = -v + 1; a <= v - 1; a++) {
               if (y > high) {
                  this.at(t, s * w, y, a, a == 0 ? log(TIMBER, Direction.Axis.Y) : WALL.at(t.x(s * w, a), y, t.z(s * w, a)));
               }
            }
         }
         for (int u = -w + 1; u <= w - 1; u++) {
            for (int a = -v + 1; a <= v - 1; a++) {
               if (y > high) {
                  this.at(t, u, y, a, Chapter3Kit.AIR);
               }
            }
         }
      }
      if (d >= 4) {
         for (int s = -1; s <= 1; s += 2) {
            this.at(t, s * w, high + 2, 0, Blocks.GLASS_PANE.defaultBlockState());
         }
      }
      // ties across, and a lantern on a chain
      for (int u = -w + 2; u <= w - 2; u += 4) {
         for (int v = -d + 1; v <= d - 1; v++) {
            this.at(t, u, high, v, log(TIMBER, front.getAxis()));
         }
      }
   }

   private void window(Turn t, int u, int v, Direction out, Direction along) {
      int ou = Math.abs(v) == 0 ? Integer.signum(u) : 0, ov = Math.abs(v) == 0 ? 0 : Integer.signum(v);
      for (int y = 2; y <= 3; y++) {
         this.at(t, u, y, v, Blocks.GLASS_PANE.defaultBlockState());
      }
      this.at(t, u + ou, 1, v + ov, flap(Blocks.BIRCH_TRAPDOOR, out).setValue(net.minecraft.world.level.block.TrapDoorBlock.OPEN, true));
      for (int s = -1; s <= 1; s += 2) {
         int a = ou != 0 ? u + ou : u + s, b = ou != 0 ? v + s : v + ov;
         for (int y = 2; y <= 3; y++) {
            this.at(t, a, y, b, flap(Blocks.BIRCH_TRAPDOOR, out));
         }
      }
   }

   private void chimney(Turn t, int u, int v, int top) {
      for (int y = 1; y <= top; y++) {
         this.at(t, u, y, v, y == top ? Blocks.POLISHED_ANDESITE_SLAB.defaultBlockState() : FOOT.at(t.x(u, v), y, t.z(u, v)));
      }
   }

   private void hanging(Turn t, int u, int y, int v) {
      this.at(t, u, y, v, Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
   }

   private void bed(Turn t, int u, int v, Direction head) {
      int dx = head.getStepX(), dz = head.getStepZ(), x = t.x(u, v), z = t.z(u, v);
      BlockState bed = Blocks.WHITE_BED.defaultBlockState().setValue(BedBlock.FACING, head);
      this.k.set(x, 1, z, bed.setValue(BedBlock.PART, BedPart.FOOT));
      this.k.set(x + dx, 1, z + dz, bed.setValue(BedBlock.PART, BedPart.HEAD));
   }

   /** Somebody's small house. */
   private void home(int x, int z, int w, int d, Direction front, String who) {
      Turn t = new Turn(x, z, front);
      int high = 4;
      this.shell(t, w, d, high, true);
      this.chimney(t, w - 1, -d + 1, high + d + 2);
      this.at(t, w - 2, 1, -d + 1, Blocks.FURNACE.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, front));
      this.hanging(t, 0, high - 1 + 1, 1);
      this.at(t, 0, high, 1, Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
      this.at(t, 0, high + 1, 1, log(TIMBER, t.side().getAxis()));
      this.bed(t, -w + 1, -d + 2, front.getOpposite());
      this.at(t, -w + 1, 1, d - 1, Blocks.BARREL.defaultBlockState());
      this.at(t, 1, 1, -d + 1, Blocks.BIRCH_FENCE.defaultBlockState());
      this.at(t, 1, 2, -d + 1, Blocks.WHITE_CARPET.defaultBlockState());
      this.at(t, 0, 1, -d + 1, stair(Blocks.BIRCH_STAIRS, t.side().getOpposite()));
      this.at(t, 0, 1, 0, Blocks.WHITE_CARPET.defaultBlockState());
      if (who.equals("corwen")) {
         this.at(t, w - 1, 1, 0, Blocks.LOOM.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, t.side().getOpposite()));
         this.at(t, w - 1, 1, 1, Blocks.WHITE_WOOL.defaultBlockState());
         this.at(t, w - 1, 2, 1, Blocks.WHITE_CARPET.defaultBlockState());
         this.k.spot("corwen", t.x(w - 2, 0) + 0.5, 1, t.z(w - 2, 0) + 0.5, t.side().toYRot());
      }
      if (who.equals("nobody")) {
         this.at(t, 1, 2, -d + 1, Blocks.FLOWER_POT.defaultBlockState());
         this.k.spot("nobody.in", t.x(0, 1) + 0.5, 1, t.z(0, 1) + 0.5, front.getOpposite().toYRot());
         this.k.spot("nobody", t.x(0, d + 2) + 0.5, 1, t.z(0, d + 2) + 0.5, front.getOpposite().toYRot());
      } else {
         this.k.spot("home." + ++this.homes, t.x(0, d + 1) + 0.5, 1, t.z(0, d + 1) + 0.5, front.toYRot());
         this.k.spot("door." + who, t.x(0, d + 2) + 0.5, 1, t.z(0, d + 2) + 0.5, front.getOpposite().toYRot());
         this.k.spot("in." + who, t.x(0, 1) + 0.5, 1.0625, t.z(0, 1) + 0.5, front.getOpposite().toYRot());
         this.k.spot("bed." + who, t.x(-w + 2, 0) + 0.5, 1, t.z(-w + 2, 0) + 0.5, t.side().getOpposite().toYRot());
      }
      // what stands about outside
      this.at(t, w - 1, 1, d + 1, Blocks.BARREL.defaultBlockState());
      if (chance(x, 31, z) < 0.5) {
         this.at(t, -w + 1, 1, d + 1, Blocks.COMPOSTER.defaultBlockState());
      }
   }

   private void houses() {
      this.home(33, -15, 4, 4, Direction.WEST, "orla");
      this.home(-20, -9, 4, 3, Direction.EAST, "corwen");
      this.home(-20, 10, 4, 3, Direction.EAST, "bastian");
      this.home(-41, -9, 4, 3, Direction.SOUTH, "fuller");
      this.home(-42, 9, 4, 4, Direction.NORTH, "winder");
      this.home(33, 24, 4, 4, Direction.NORTH, "boiler");
      this.home(20, -25, 4, 3, Direction.SOUTH, "nobody");
   }

   private void sickhouse() {
      Turn t = new Turn(0, -28, Direction.SOUTH);
      int w = 10, d = 6, high = 5;
      this.shell(t, w, d, high, false);
      this.chimney(t, w - 1, -d + 1, high + d + 2);
      // eight beds, a lamp to each
      for (int i = 0; i < 8; i++) {
         int u = new int[] {-9, -6, -3, 3}[i % 4] + (i % 4 == 3 ? 3 : 0), row = i < 4 ? -1 : 1;
         this.bed(t, u, row * (d - 2), row < 0 ? Direction.NORTH : Direction.SOUTH);
         this.at(t, u + 1, 1, row * (d - 1), Blocks.BIRCH_FENCE.defaultBlockState());
         this.at(t, u + 1, 2, row * (d - 1), Blocks.LANTERN.defaultBlockState());
         this.k.spot("lamp." + (i + 1), t.x(u + 1, row * (d - 1)) + 0.5, 2, t.z(u + 1, row * (d - 1)) + 0.5, 0);
         this.k.spot("bed." + (i + 1), t.x(u, row * (d - 3)) + 0.5, 1, t.z(u, row * (d - 3)) + 0.5, row < 0 ? 180 : 0);
      }
      // her table, with the book on it
      for (int u = 3; u <= 4; u++) {
         this.at(t, u, 1, 0, slab(Blocks.BIRCH_SLAB, true));
      }
      this.at(t, 3, 2, 0, Blocks.WHITE_CANDLE.defaultBlockState().setValue(BlockStateProperties.CANDLES, 3).setValue(BlockStateProperties.LIT, true));
      this.at(t, 2, 1, 0, stair(Blocks.BIRCH_STAIRS, t.side().getOpposite()));
      this.at(t, w - 1, 1, 1, Blocks.BREWING_STAND.defaultBlockState());
      this.at(t, w - 1, 1, 0, Blocks.BOOKSHELF.defaultBlockState());
      this.at(t, w - 1, 2, 0, Blocks.BOOKSHELF.defaultBlockState());
      this.at(t, w - 1, 1, -1, Blocks.BOOKSHELF.defaultBlockState());
      this.at(t, w - 1, 2, -1, Blocks.POTTED_WHITE_TULIP.defaultBlockState());
      for (int u : new int[] {-6, 2}) {
         this.at(t, u, high - 1, 0, Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
         this.at(t, u, high, 0, log(TIMBER, Direction.Axis.Z));
      }
      for (int u = -3; u <= 3; u += 6) {
         this.at(t, u, 1, d + 2, Blocks.BIRCH_FENCE.defaultBlockState());
         this.at(t, u, 2, d + 2, Blocks.LANTERN.defaultBlockState());
      }
      this.k.sign(-1, 3, -21, Blocks.BIRCH_WALL_SIGN.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, Direction.SOUTH), "", "SICK HOUSE", "wipe your feet", "");
      this.k.set(-1, 3, -21, Chapter3Kit.AIR);
      this.k.sign(2, 2, -21, Blocks.BIRCH_WALL_SIGN.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, Direction.SOUTH), "", "SICK HOUSE", "wipe your feet", "");
      this.k.set(2, 2, -22, log(TIMBER, Direction.Axis.Y));
      this.k.spot("home.7", 0.5, 1, -20.5, 0);
      this.k.spot("sick.door", 0.5, 1, -19.5, 0);
      this.k.spot("sick.yard", 0.5, 1, -14.5, 180);
      this.k.spot("sick.tess", -3.5, 1, -18.5, 0);
      this.k.spot("sick.in", 0.5, 1, -26.5, 180);
      this.k.spot("sick.table", 2.5, 1, -25.5, 180);
      this.k.spot("sick.hesper", -2.5, 1, -28.5, -90);
      this.k.spot("sick.book", -3.5, 2.05, -27.5, 20);
      this.k.spot("sick.by", -3.5, 1, -25.5, 180);
      for (int i = 0; i < 6; i++) {
         double a = Math.toRadians(20 + i * 28);
         this.k.spot("sky." + (i + 1), Math.cos(a) * 26, 13 + i % 3 * 2, -14 + Math.sin(a) * 22, 0);
      }
   }

   // ---------------------------------------------------------------- the lofts

   /** Three storeys of beams and no walls: here the cloths dried. A stair goes up at one end. */
   private void loft(int n, int x, int z, Direction front) {
      Turn t = new Turn(x, z, front);
      int w = 7, d = 4, step = 5;
      for (int u = -w; u <= w; u++) {
         for (int v = -d; v <= d; v++) {
            this.at(t, u, 0, v, PLANK.defaultBlockState());
            boolean post = (Math.abs(u) == w || u == 0) && Math.abs(v) == d;
            for (int y = 1; y <= 2 * step + 4; y++) {
               this.at(t, u, y, v, post && y <= 2 * step + 1 ? log(TIMBER, Direction.Axis.Y) : Chapter3Kit.AIR);
            }
            for (int floor = 1; floor <= 2; floor++) {
               boolean well = floor == 1 ? v < -d + 3 && v > -d && u > -w + 1 && u < -w + 7 : v > d - 3 && v < d && u > -w + 1 && u < -w + 7;
               if (!well) {
                  this.at(t, u, floor * step, v, Math.abs(v) == d || Math.abs(u) == w ? log(TIMBER, Math.abs(v) == d ? t.side().getAxis() : front.getAxis()) : slab(Blocks.BIRCH_SLAB, true));
               }
               if ((Math.abs(v) == d || Math.abs(u) == w) && !post) {
                  this.at(t, u, floor * step + 1, v, Blocks.BIRCH_FENCE.defaultBlockState());
               }
            }
         }
      }
      // two flights
      for (int i = 0; i < step; i++) {
         for (int a = 1; a <= 2; a++) {
            this.at(t, -w + 2 + i, 1 + i, -d + a, stair(Blocks.BIRCH_STAIRS, t.side()));
            this.at(t, -w + 2 + i, step + 1 + i, d - a, stair(Blocks.BIRCH_STAIRS, t.side()));
         }
      }
      // the roof
      int high = 2 * step + 2;
      for (int v = d + 1; v >= 0; v--) {
         int y = high + (d + 1 - v);
         for (int u = -w - 1; u <= w + 1; u++) {
            Block tile = noise(t.x(u, v), y, t.z(u, v), 3) > 0.62 ? ROOF2 : ROOF;
            if (v == 0) {
               this.at(t, u, y, 0, slab(Blocks.POLISHED_DIORITE_SLAB, false));
               this.at(t, u, y - 1, 0, log(TIMBER, t.side().getAxis()));
            } else {
               this.at(t, u, y, v, stair(tile, front.getOpposite()));
               this.at(t, u, y, -v, stair(tile, front));
            }
         }
      }
      for (int u = -w; u <= w; u += w) {
         int tie = u == 0 ? high + 2 : high; // the middle one high enough to walk under
         for (int v = tie - high - d; v <= d + high - tie; v++) {
            this.at(t, u, tie, v, log(TIMBER, front.getAxis()));
         }
         if (u == 0) {
            this.at(t, 0, high, -d, log(TIMBER, Direction.Axis.Y));
            this.at(t, 0, high, d, log(TIMBER, Direction.Axis.Y));
         }
         for (int y = tie + 1; y < high + d; y++) {
            this.at(t, u, y, 0, log(TIMBER, Direction.Axis.Y));
         }
      }
      // the cloths: from every beam, along the long sides and through the middle
      for (int floor = 0; floor <= 2; floor++) {
         int top = floor == 2 ? high : (floor + 1) * step;
         for (int u = -w + 1; u <= w - 1; u++) {
            if (u == 0 || Math.floorMod(u, 4) == 3) {
               continue;
            }
            for (int v : new int[] {-d, d}) {
               int cell = Math.floorDiv(u, 4), long_ = 1 + (int)(chance(x + cell, floor * 3 + 40, z + v) * 3.4);
               boolean up = floor > 0 || v < 0;
               for (int y = top - 1; up && y >= top - long_; y--) {
                  this.cloth(t, u, y, v);
               }
            }
            if (floor == 2 && Math.floorMod(u, 4) != 2) {
               for (int y = top; y >= top - 2; y--) {
                  this.cloth(t, u, y, 0);
               }
            }
         }
         // through the room, from beam to beam, in folds to walk between
         for (int u : new int[] {3, 5}) {
            for (int v = -d + 2; v <= d - 2; v++) {
               for (int y = top - 1; floor < 2 && y >= top - 2 - (u == 5 ? 1 : 0); y--) {
                  if (Math.floorMod(v + u, 4) != 0) {
                     this.cloth(t, u, y, v);
                  }
               }
            }
         }
      }
      for (int floor = 0; floor <= 1; floor++) {
         this.at(t, 1, (floor + 1) * step - 1, 0, Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
         this.at(t, 1, (floor + 1) * step, 0, log(TIMBER, front.getAxis()));
      }
      this.k.spot("loft." + n, t.x(1, d + 2) + 0.5, 1, t.z(1, d + 2) + 0.5, front.getOpposite().toYRot());
      int i = 0;
      for (int[] m : new int[][] {{4, 0, -2}, {-3, 0, 1}, {2, 1, 2}, {4, 1, -2}, {-5, 1, 2}, {1, 1, -1}, {2, 2, -1}, {5, 2, 2}, {-4, 2, -2}}) {
         this.k.spot("loft." + n + ".moth." + ++i, t.x(m[0], m[2]) + 0.5, m[1] * step + 2.2, t.z(m[0], m[2]) + 0.5, 0);
      }
      this.k.spot("loft." + n + ".big", t.x(3, 0) + 0.5, 2 * step + 1.6, t.z(3, 0) + 0.5, 0);
      this.k.spot("loft." + n + ".up", t.x(1, 1) + 0.5, 2 * step + 1, t.z(1, 1) + 0.5, front.toYRot());
   }

   private void cloth(Turn t, int u, int y, int v) {
      BlockState old = this.k.get(t.x(u, v), y, t.z(u, v));
      if (old == null || old.isAir()) {
         this.at(t, u, y, v, Blocks.WHITE_WOOL.defaultBlockState());
      }
   }

   // ---------------------------------------------------------------- washing over the lanes, and what grows

   private void washing() {
      for (int[] l : new int[][] {{-22, -14, -6, -14, 5}, {-9, 16, 8, 16, 5}, {5, 33, 14, 33, 4}, {-19, 3, -19, -4, 6}, {12, -13, 12, -20, 5}, {19, 4, 19, 12, 6}, {20, -12, 27, -18, 5}, {-46, -5, -46, 5, 6}, {-29, 23, -22, 23, 5}, {-5, 40, 9, 40, 5}, {38, 6, 46, 6, 4}}) {
         int n = Math.max(Math.abs(l[2] - l[0]), Math.abs(l[3] - l[1]));
         for (int i = 0; i <= n; i++) {
            int x = Math.round(l[0] + (l[2] - l[0]) * i / (float)n), z = Math.round(l[1] + (l[3] - l[1]) * i / (float)n);
            if (i == 0 || i == n) {
               for (int y = 1; y <= l[4]; y++) {
                  this.k.soft(x, y, z, Blocks.BIRCH_FENCE.defaultBlockState());
               }
               continue;
            }
            this.k.soft(x, l[4], z, Blocks.BIRCH_FENCE.defaultBlockState());
            int long_ = l[4] - 3 + (chance(x / 3, 20, z / 3) < 0.4 ? 0 : 1);
            boolean lane = street(x, z) > 0;
            for (int y = l[4] - 1; i % 4 != 0 && y >= Math.max(lane ? 3 : 2, l[4] - long_); y--) {
               this.k.soft(x, y, z, Blocks.WHITE_WOOL.defaultBlockState());
            }
         }
      }
   }

   private boolean bare(int x, int z, int r) {
      for (int a = -r; a <= r; a++) {
         for (int b = -r; b <= r; b++) {
            int g = this.g(x + a, z + b);
            BlockState s = this.k.get(x + a, g, z + b);
            if (s == null || !(s.is(Blocks.WHITE_CONCRETE_POWDER) || s.is(Blocks.LIGHT_GRAY_CONCRETE_POWDER) || s.is(Blocks.CLAY)) || !this.k.free(x + a, g + 1, z + b) || !this.k.free(x + a, g + 3, z + b) || Math.abs(g - this.g(x, z)) > 1) {
               return false;
            }
         }
      }
      return true;
   }

   private void trees() {
      for (int i = -18; i <= 15; i++) {
         for (int j = -12; j <= 12; j++) {
            int x = i * 5 + (int)(chance(i, 60, j) * 5), z = j * 5 + (int)(chance(i, 61, j) * 5);
            double r = far(x, z);
            if (x > LINE + 1 && (r > 0.9 || chance(i, 62, j) < 0.28) && Math.abs(z) > 4 && this.bare(x, z, 1)) {
               this.tree(x, this.g(x, z) + 1, z, 6 + (int)(chance(i, 63, j) * 4));
            }
         }
      }
      // small dead things and white tufts
      for (int x = LINE + 1; x <= 76; x++) {
         for (int z = -64; z <= 64; z++) {
            double c = chance(x, 70, z);
            if (c < 0.035 && this.bare(x, z, 0) && Math.abs(z) > 3) {
               int g = this.g(x, z);
               this.k.set(x, g, z, Blocks.WHITE_CONCRETE);
               this.k.set(x, g + 1, z, (c < 0.018 ? Blocks.DEAD_TUBE_CORAL : Blocks.DEAD_FIRE_CORAL).defaultBlockState().setValue(BlockStateProperties.WATERLOGGED, false));
            }
         }
      }
   }

   /** Every branch of it bare and white. In colour its boughs are leaves ({@link Chapter3Colour}). */
   private void tree(int x, int y, int z, int high) {
      for (int i = 0; i < high; i++) {
         this.k.set(x, y + i, z, log(Blocks.BONE_BLOCK, Direction.Axis.Y));
      }
      int boughs = 5 + (int)(chance(x, 64, z) * 3);
      for (int b = 0; b < boughs; b++) {
         double a = b * 2.4 + chance(x, 65, z) * 6, up = high * 0.45 + b * 0.55 * high / boughs;
         int long_ = 2 + (int)(chance(x + b, 66, z) * 3) - (b > boughs - 3 ? 1 : 0);
         int px = x, pz = z, py = y + (int)up;
         for (int i = 1; i <= long_; i++) {
            int nx = x + (int)Math.round(Math.cos(a) * i), nz = z + (int)Math.round(Math.sin(a) * i), ny = y + (int)(up + i * 0.55);
            // joined by edges, so that the walls reach each other
            this.k.soft(nx, py, pz, Blocks.BIRCH_FENCE.defaultBlockState());
            this.k.soft(nx, py, nz, Blocks.BIRCH_FENCE.defaultBlockState());
            this.k.soft(nx, ny, nz, Blocks.BIRCH_FENCE.defaultBlockState());
            px = nx;
            pz = nz;
            py = ny;
         }
         this.web(px, py + 1, pz, 1.7);
      }
      this.k.set(x, y + high, z, Blocks.BIRCH_FENCE);
      this.web(x, y + high + 1, z, 2.3);
   }

   /** What was leaves: a pale tangle as if something had spun there. */
   private void web(int x, int y, int z, double wide) {
      int r = (int)Math.ceil(wide);
      for (int a = -r; a <= r; a++) {
         for (int b = -r; b <= r; b++) {
            for (int h = -1; h <= 1; h++) {
               if (Math.sqrt(a * a + b * b + h * h * 2.2) < wide * (0.75 + 0.4 * chance(x + a, y + h, z + b)) && this.k.free(x + a, y + h, z + b)) {
                  this.k.soft(x + a, y + h, z + b, Blocks.COBWEB.defaultBlockState());
               }
            }
         }
      }
   }

   private void walksAbout() {
      for (int[] w : new int[][] {{-26, 2}, {-16, 0}, {10, 2}, {0, -15}, {-14, -17}, {2, 24}, {16, -12}, {27, -20}, {24, 15}, {-24, 14}, {8, 20}, {-10, 18}}) {
         if (this.k.free(w[0], 1, w[1]) && this.k.free(w[0], 2, w[1])) {
            this.k.spot("walk." + ++this.walks, w[0] + 0.5, 1, w[1] + 0.5, (float)(chance(w[0], 80, w[1]) * 360 - 180));
         }
      }
   }

   // ---------------------------------------------------------------- the dye house, and what lies under it

   private void dyehouse() {
      Turn t = new Turn(28, 0, Direction.WEST);
      int w = 7, d = 6, high = 5;
      this.shell(t, w, d, high, false);
      this.chimney(t, -w + 1, -d + 1, high + d + 3);
      this.chimney(t, -w + 2, -d + 1, high + d + 2);
      // two kettles over cold fires, racks, shelves
      for (int i = 0; i < 2; i++) {
         int z = -4 - i * 0, x = 25 + i * 3;
         this.k.set(x, 1, z - 1, Blocks.CAMPFIRE.defaultBlockState().setValue(BlockStateProperties.LIT, false));
         this.k.set(x, 2, z - 1, Blocks.CAULDRON);
      }
      for (int x = 24; x <= 32; x += 2) {
         this.k.set(x, 4, 5, Blocks.WHITE_WOOL);
         this.k.set(x, 3, 5, Blocks.WHITE_WOOL);
      }
      this.k.set(23, 1, 5, Blocks.BARREL);
      this.k.set(23, 1, 4, Blocks.BARREL);
      this.k.set(23, 2, 5, Blocks.BARREL);
      this.k.set(24, 4, 0, Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
      this.k.set(24, 5, 0, log(TIMBER, Direction.Axis.Z));
      this.k.spot("dye.door", 19.5, 1, 0.5, -90);
      this.k.spot("dye.in", 24.5, 1, -2.5, -60);
      this.k.spot("dye.orla", 25.5, 1, -1.5, 45);
      // the first flight goes back west, the second turns east again
      Chapter3Kit.Stuff side = (x, y, z) -> (y > -5 ? FOOT : mix(Blocks.STONE_BRICKS, Blocks.BRICKS, Blocks.STONE_BRICKS, Blocks.MUD_BRICKS)).at(x, y, z);
      for (int i = 0; i <= 10; i++) {
         this.flight(30 - i, -i, 1, 2, Direction.EAST, side, i);
      }
      // the landing
      for (int x = 16; x <= 19; x++) {
         for (int z = 0; z <= 6; z++) {
            boolean in = x > 16 && z > 0 && z < 6;
            for (int y = -11; y <= -6; y++) {
               this.k.set(x, y, z, in && y > -11 && y < -6 ? Chapter3Kit.AIR : y == -11 && in ? Blocks.DARK_OAK_PLANKS.defaultBlockState() : side.at(x, y, z));
            }
         }
      }
      this.k.set(17, -7, 3, Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
      for (int i = 0; i <= 8; i++) {
         this.flight(20 + i, -11 - i, 4, 5, Direction.WEST, side, 11 + i);
      }
      for (int x = 29; x <= 32; x++) {
         for (int z = 3; z <= 6; z++) {
            for (int y = CF; y <= CF + 5; y++) {
               boolean in = (z == 4 || z == 5) && y > CF && y < CF + 4;
               this.k.set(x, y, z, in ? Chapter3Kit.AIR : y == CF && in ? Blocks.BRICKS.defaultBlockState() : x == 32 && y > CF ? Blocks.BLUE_TERRACOTTA.defaultBlockState() : y == CF ? Blocks.RED_TERRACOTTA.defaultBlockState() : side.at(x, y, z));
            }
         }
      }
      this.k.set(30, CF + 3, 4, Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
      this.k.spot("cellar.door", 30.5, CF + 1, 5.0, -90);
      this.k.spot("cellar.stair", 18.5, -10, 3.5, 0);
   }

   /** One step of a stair shaft, four blocks of room over it; in colour from halfway down. */
   private void flight(int x, int y, int z0, int z1, Direction up, Chapter3Kit.Stuff side, int n) {
      for (int z = z0 - 1; z <= z1 + 1; z++) {
         boolean in = z >= z0 && z <= z1;
         for (int h = -1; h <= 4; h++) {
            boolean house = y + h > 0;
            if (in && h > 0 && (h < 4 || house)) {
               if (y + h < 1 || h < 4) {
                  this.k.set(x, y + h, z, Chapter3Kit.AIR);
               }
            } else if (!house && !(in && h == 0)) {
               this.k.set(x, y + h, z, side.at(x, y + h, z));
            }
         }
      }
      Block b = n < 7 ? Blocks.ANDESITE_STAIRS : n == 7 ? Blocks.SPRUCE_STAIRS : n < 11 ? Blocks.DARK_OAK_STAIRS : n == 12 ? Blocks.BRICK_STAIRS : n % 3 == 0 ? Blocks.CRIMSON_STAIRS : n % 3 == 1 ? Blocks.BRICK_STAIRS : Blocks.RED_NETHER_BRICK_STAIRS;
      for (int z = z0; z <= z1; z++) {
         this.k.set(x, y, z, stair(b, up));
      }
      if (n == 0) { // a rail round the hole in the floor
         for (int i = 0; i < 5; i++) {
            this.k.set(x - i, 1, z0 - 1, Blocks.BIRCH_FENCE);
            this.k.set(x - i, 1, z1 + 1, Blocks.BIRCH_FENCE);
         }
         for (int z = z0; z <= z1; z++) {
            this.k.set(x - 4, 1, z, Blocks.BIRCH_FENCE);
         }
      }
   }

   static double roof(int z) {
      return CF + 6 + 6.4 * Math.sqrt(Math.max(0, 1 - z * z / ((CW + 0.6) * (CW + 0.6))));
   }

   /** Whose colour a place in the cellar is: 0 red, 1 blue, 2 yellow. */
   static int zone(int x, int z) {
      double r = Math.hypot(x - RED[0], z - RED[1]), b = Math.hypot(x - BLUE[0], z - BLUE[1]), y = Math.hypot(x - YELLOW[0], (z - YELLOW[1]) * 0.6);
      return r <= b && r <= y ? 0 : b <= y ? 1 : 2;
   }

   private static final Block[][] CLOTHS = {{Blocks.RED_WOOL, Blocks.ORANGE_WOOL, Blocks.PINK_WOOL, Blocks.RED_WOOL, Blocks.MAGENTA_WOOL}, {Blocks.BLUE_WOOL, Blocks.LIGHT_BLUE_WOOL, Blocks.CYAN_WOOL, Blocks.PURPLE_WOOL, Blocks.BLUE_WOOL}, {Blocks.YELLOW_WOOL, Blocks.LIME_WOOL, Blocks.ORANGE_WOOL, Blocks.GREEN_WOOL, Blocks.YELLOW_WOOL}};

   private static BlockState dyed(int x, int z, int n) {
      return CLOTHS[zone(x, z)][(int)(chance(n, 90, zone(x, z)) * 5)].defaultBlockState();
   }

   private void cellar() {
      int x0 = CX - CL, x1 = CX + CL;
      Chapter3Kit.Stuff stone = mix(Blocks.STONE_BRICKS, Blocks.BRICKS, Blocks.STONE_BRICKS, Blocks.STONE_BRICKS, Blocks.MUD_BRICKS), white = mix(Blocks.CALCITE, Blocks.WHITE_TERRACOTTA, Blocks.CALCITE, Blocks.SMOOTH_QUARTZ);
      for (int x = x0 - 2; x <= x1 + 2; x++) {
         for (int z = -CW - 2; z <= CW + 2; z++) {
            double top = roof(z);
            boolean in = x >= x0 && x <= x1 && Math.abs(z) <= CW;
            for (int y = CF - 2; y <= -6; y++) {
               if (in && y > CF && y < top) {
                  this.k.set(x, y, z, Chapter3Kit.AIR);
               } else if (y < CF || y > top + 2.5) {
                  this.k.set(x, y, z, Blocks.STONE);
               } else if (y == CF) {
                  // tiles, in a pattern
                  boolean line = Math.floorMod(x - CX, 6) == 0 || Math.abs(z) == 4 || Math.abs(z) == CW;
                  this.k.set(x, y, z, line ? Blocks.DARK_OAK_PLANKS.defaultBlockState() : Math.floorMod(x + z, 2) == 0 ? Blocks.BRICKS.defaultBlockState() : Blocks.TERRACOTTA.defaultBlockState());
               } else {
                  this.k.set(x, y, z, y > CF + 6 ? white.at(x, y, z) : stone.at(x, y, z));
               }
            }
         }
      }
      // ribs
      for (int x = x0 + 3; x <= x1 - 3; x += 6) {
         for (int z = -CW; z <= CW; z++) {
            int top = (int)Math.ceil(roof(z)) - 1;
            this.k.set(x, top, z, log(Blocks.DARK_OAK_LOG, Direction.Axis.Z));
            if (Math.abs(z) == CW) {
               for (int y = CF + 1; y <= top; y++) {
                  this.k.set(x, y, z, log(Blocks.DARK_OAK_LOG, Direction.Axis.Y));
               }
            }
         }
         for (int z = -CW + 1; z <= CW - 1; z++) { // the beam the cloths hang from
            this.k.set(x, CF + 9, z, this.k.free(x, CF + 9, z) ? log(Blocks.STRIPPED_DARK_OAK_LOG, Direction.Axis.Z) : this.k.get(x, CF + 9, z));
         }
         for (int z : new int[] {-8, -3, 3, 8}) {
            this.k.set(x, CF + 8, z, Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
         }
      }
      // cloths from the beams, high enough to fight under
      int n = 0;
      for (int x = x0 + 3; x <= x1 - 3; x += 6) {
         for (int[] span : new int[][] {{-9, -5}, {-1, 1}, {5, 9}}) {
            n++;
            int long_ = 2 + (int)(chance(n, 91, 0) * 2.4);
            for (int z = span[0]; z <= span[1]; z++) {
               for (int y = CF + 8; y >= CF + 9 - long_; y--) {
                  this.k.soft(x, y, z, dyed(x, z, n));
               }
            }
         }
      }
      // drapes down the long walls, between the ribs
      for (int x = x0 + 4; x <= x1 - 4; x++) {
         int cell = Math.floorDiv(x - x0 - 3, 6), at = Math.floorMod(x - x0 - 3, 6);
         if (at == 0) {
            continue;
         }
         for (int s = -1; s <= 1; s += 2) {
            int i = 100 + cell * 2 + (s > 0 ? 1 : 0);
            for (int y = CF + 2 + (at == 1 || at == 5 ? 1 : 0); y <= CF + 6; y++) {
               boolean band = y == CF + 3;
               this.k.set(x, y, s * (CW + 1), dyed(x, s * CW, band ? i + 40 : i));
            }
         }
      }
      this.great(RED, Blocks.RED_CONCRETE, Blocks.RED_STAINED_GLASS);
      this.great(BLUE, Blocks.BLUE_CONCRETE, Blocks.BLUE_STAINED_GLASS);
      this.great(YELLOW, Blocks.YELLOW_CONCRETE, Blocks.YELLOW_STAINED_GLASS);
      // the white vat, let into the floor in the middle
      for (int a = -4; a <= 4; a++) {
         for (int b = -4; b <= 4; b++) {
            double r = Math.hypot(a, b);
            if (r < 3.3) {
               this.k.set(CX + a, CF, b, Blocks.WHITE_CONCRETE);
            } else if (r < 4.3) {
               this.k.set(CX + a, CF, b, Blocks.POLISHED_BLACKSTONE);
            }
         }
      }
      // shelves along the walls, with room for a jar on each
      int jar = 0;
      for (int s = -1; s <= 1; s += 2) {
         for (int x : new int[] {36, 48, 54, 66}) {
            int z = s * (CW - 1);
            if (Math.hypot(x - (s < 0 ? YELLOW : BLUE)[0], 4) < 5) {
               continue;
            }
            for (int a = -1; a <= 1; a++) {
               this.k.set(x + a, CF + 1, z + s, Blocks.BARREL.defaultBlockState().setValue(BlockStateProperties.FACING, Direction.UP));
               this.k.set(x + a, CF + 2, z + s, slab(Blocks.DARK_OAK_SLAB, false));
            }
            this.k.spot("cellar.jar." + ++jar, x + 0.5, CF + 2.5, z + s + 0.5, s < 0 ? 0 : 180);
         }
      }
      // light to fight by, from nowhere
      for (int x = x0 + 1; x <= x1; x += 4) {
         for (int z = -9; z <= 9; z += 3) {
            this.k.soft(x, CF + 4, z, Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL, 15));
         }
      }
      // the way in: the blue door
      for (int z = 3; z <= 6; z++) {
         for (int y = CF + 1; y <= CF + 4; y++) {
            boolean in = (z == 4 || z == 5) && y < CF + 4;
            for (int x = x0 - 2; x < x0; x++) {
               this.k.set(x, y, z, in ? Chapter3Kit.AIR : Blocks.BLUE_TERRACOTTA.defaultBlockState());
            }
         }
      }
      for (int z = 4; z <= 5; z++) {
         this.k.set(x0 - 2, CF, z, Blocks.BRICKS);
         this.k.set(x0 - 1, CF, z, Blocks.BRICKS);
         this.k.set(x0 - 1, CF + 3, z, Blocks.BLUE_WOOL);
         BlockState door = Blocks.WARPED_DOOR.defaultBlockState().setValue(DoorBlock.FACING, Direction.EAST).setValue(DoorBlock.HINGE, z == 4 ? net.minecraft.world.level.block.state.properties.DoorHingeSide.LEFT : net.minecraft.world.level.block.state.properties.DoorHingeSide.RIGHT);
         this.k.set(x0 - 1, CF + 1, z, door);
         this.k.set(x0 - 1, CF + 2, z, door.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER));
      }
      this.drain(x1);
      this.k.spot("cellar.in", x0 + 2.5, CF + 1, 4.5, -90);
      this.k.spot("cellar.middle", CX + 0.5, CF + 1, 0.5, -90);
      this.k.spot("cellar.hang", x1 + 0.35, CF + 4.2, 0.5, -90);
      this.k.spot("cellar.vat.red", RED[0] + 0.5, CF + 2, RED[1] + 0.5, 0);
      this.k.spot("cellar.vat.blue", BLUE[0] + 0.5, CF + 2, BLUE[1] + 0.5, 0);
      this.k.spot("cellar.vat.yellow", YELLOW[0] + 0.5, CF + 2, YELLOW[1] + 0.5, 0);
      this.k.spot("cellar.orla", x0 + 4.5, CF + 1, 0.5, -90);
      this.k.spot("cellar.still", RED[0] - 2.5, CF + 1, RED[1] + 5.5, 180);
      this.k.spot("cellar.hesper", x0 + 2.5, CF + 1, 1.5, -90);
      this.k.spot("cellar.look", x0 + 9.5, CF + 1, 0.5, -90);
      // her still, on the red vat's rim
      this.k.set(RED[0] - 2, CF + 1, RED[1] + 5, slab(Blocks.DARK_OAK_SLAB, true));
      this.k.set(RED[0] - 2, CF + 2, RED[1] + 5, Blocks.BREWING_STAND);
      this.k.set(RED[0] - 2, CF + 1, RED[1] + 4, log(Blocks.DARK_OAK_LOG, Direction.Axis.Y));
   }

   private void great(int[] at, Block deep, Block top) {
      for (int a = -5; a <= 5; a++) {
         for (int b = -5; b <= 5; b++) {
            double r = Math.hypot(a, b);
            int x = at[0] + a, z = at[1] + b;
            if (Math.abs(z) > CW) {
               continue;
            }
            if (r < 3.4) {
               this.k.set(x, CF, z, deep);
               this.k.set(x, CF + 1, z, top);
            } else if (r < 4.35) {
               boolean hoop = Math.floorMod((int)Math.round(Math.toDegrees(Math.atan2(b, a)) / 30.0), 3) == 0;
               this.k.set(x, CF + 1, z, hoop ? log(Blocks.STRIPPED_DARK_OAK_LOG, Direction.Axis.Y) : log(Blocks.STRIPPED_SPRUCE_LOG, Direction.Axis.Y));
               this.k.set(x, CF + 2, z, slab(Blocks.DARK_OAK_SLAB, false));
            }
         }
      }
   }

   /** What lies under the cloth at the far end: a square hole, and a gutter that runs out under the wall, inwards. */
   private void drain(int x1) {
      int x0 = x1 - 5;
      for (int x = x0 - 1; x <= x1 + 12; x++) {
         boolean out = x > x1;
         for (int z = -3; z <= 3; z++) {
            boolean in = Math.abs(z) <= 1;
            if (!out) {
               this.k.set(x, CF, z, in && x >= x0 ? Blocks.WHITE_WOOL.defaultBlockState() : Math.abs(z) == 2 || x == x0 - 1 && in ? Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState() : this.k.get(x, CF, z));
               for (int y = CF - 4; y < CF; y++) {
                  this.k.set(x, y, z, in && x >= x0 && y > CF - 3 ? Chapter3Kit.AIR : Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState());
               }
            } else {
               for (int y = CF - 4; y <= CF + 1; y++) {
                  this.k.set(x, y, z, in && y > CF - 3 && y < CF && x < x1 + 12 ? Chapter3Kit.AIR : Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState());
               }
            }
         }
      }
      this.k.spot("cellar.drain", x0 - 1.5, CF + 1, 0.5, -90);
      this.k.spot("cellar.drain.tess", x0 + 0.5, CF + 1, 3.5, 180);
      this.k.spot("cellar.drain.hesper", x0 + 0.5, CF + 1, -2.5, 0);
      this.k.spot("cellar.drain.orla", x0 - 3.5, CF + 1, 2.5, -60);
      this.k.spot("cellar.plug", x0 + 1.5, CF + 1, 4.5, 90);
   }

   /** 0 under its cloth, 1 open and running, 2 plugged. */
   static void drain(ServerLevel level, int state) {
      Chapter3Ground land = Chapter3Ground.of(level);
      land.drain = state;
      land.setDirty();
      BlockPos o = middle(level);
      int x1 = CX + CL;
      Block[] lines = {Blocks.RED_CARPET, Blocks.YELLOW_CARPET, Blocks.BLUE_CARPET};
      for (int z = -1; z <= 1; z++) {
         for (int x = x1 - 5; x <= x1 + 11; x++) {
            boolean in = x <= x1, plug = state == 2 && x == x1;
            if (in) {
               level.setBlock(o.offset(x, CF, z), state == 0 ? Blocks.WHITE_WOOL.defaultBlockState() : Chapter3Kit.AIR, Chapter3Kit.QUIET);
            }
            level.setBlock(o.offset(x, CF - 1, z), plug ? log(Blocks.STRIPPED_OAK_LOG, Direction.Axis.X) : Chapter3Kit.AIR, Chapter3Kit.QUIET);
            level.setBlock(o.offset(x, CF - 2, z), plug ? log(Blocks.STRIPPED_OAK_LOG, Direction.Axis.X) : state == 1 ? lines[z + 1].defaultBlockState() : Chapter3Kit.AIR, Chapter3Kit.QUIET);
         }
      }
   }
}
