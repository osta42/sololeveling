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
import net.minecraft.server.level.TicketType;
import net.minecraft.world.level.ChunkPos;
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
   private static final Block ROOF = Blocks.POLISHED_DIORITE_STAIRS, ROOF2 = Blocks.DIORITE_STAIRS, TIMBER = Blocks.QUARTZ_PILLAR, FENCE = Blocks.IRON_BARS;
   /** Boards. No birch and no bone anywhere: both have yellow in them, and the town has none left. */
   private static final BlockState PLANK = Blocks.SMOOTH_STONE.defaultBlockState();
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
      long began = System.nanoTime();
      if (drawn == null || drawn.level != level) {
         // all of the land at once, so that the threads that make it work side by side and not one piece after the other
         ChunkPos middle = new ChunkPos(origin);
         level.getChunkSource().addRegionTicket(LAND, middle, 7, 0);
         for (int x = (LINE - 20) >> 4; x <= 5; x++) {
            for (int z = -5; z <= 5; z++) {
               level.getChunk(middle.x + x, middle.z + z);
            }
         }
      }
      long land = System.nanoTime();
      Chapter3Kit kit = draw(level);
      long paper = System.nanoTime();
      kit.place();
      Chapter3Colour.again(level);
      com.huntercampaign.Campaign.LOG.info("[campaign] Madder: the land {} ms, the drawing {} ms, the building {} ms, {} blocks, {} cloths", (land - began) / 1000000, (paper - land) / 1000000, (System.nanoTime() - paper) / 1000000, kit.plan.size(), kit.cloths.size());

   }

   private static final TicketType<Integer> LAND = TicketType.create("hunter_campaign_madder", Integer::compare, 600);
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
            if (far(x, z) > 1.02 && Math.abs(raw - g) > 9 && this.steep(x, z)) {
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

   /** A bank, and not one rock standing about by itself. */
   private boolean steep(int x, int z) {
      int many = 0;
      for (int i = 0; i < 8; i++) {
         int a = x + (int)Math.round(Math.cos(i * Math.PI / 4) * 7), b = z + (int)Math.round(Math.sin(i * Math.PI / 4) * 7);
         many += Math.abs(this.k.raw(a, b) - this.g(a, b)) > 7 ? 1 : 0;
      }
      return many >= 3;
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
               this.k.soft(x - 1, y + b, z + a, slab(Blocks.QUARTZ_SLAB, a % 2 == 0));
               this.k.soft(x + 1, y + b, z + a, slab(Blocks.QUARTZ_SLAB, a % 2 == 0));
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
         this.k.set(x + side * 3, y + 1, z, slab(Blocks.QUARTZ_SLAB, false));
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
               if (x < -50 && Math.abs(z) < 3) { // the road goes up and down by steps
                  int west = this.g(x - 1, z), east = this.g(x + 1, z);
                  if (west == g - 1 && east >= g) {
                     this.k.set(x, g, z, stair(Blocks.ANDESITE_STAIRS, Direction.EAST));
                  } else if (east == g - 1 && west >= g) {
                     this.k.set(x, g, z, stair(Blocks.ANDESITE_STAIRS, Direction.WEST));
                  }
               }
            }
         }
      }
      // the bridge
      for (int x = -38; x <= -28; x++) {
         int up = Math.abs(x + 33) < 4 ? 1 : 0;
         for (int z = -2; z <= 2; z++) {
            this.k.set(x, 0, z, up == 1 ? PLANK : Math.abs(x + 33) == 4 ? PLANK : this.k.get(x, 0, z) == null ? PLANK : this.k.get(x, 0, z));
            if (up == 1) {
               this.k.set(x, 1, z, slab(Blocks.QUARTZ_SLAB, false));
            }
         }
         for (int z = -3; z <= 3; z += 6) {
            this.k.set(x, 0, z, log(TIMBER, Direction.Axis.X));
            this.k.set(x, 1, z, FENCE);
            if (Math.abs(x + 33) == 5 || x == -33) {
               this.k.set(x, 2, z, FENCE);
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
      // his scarf, tied to the post
      this.cloth(Chapter3Cloth.HANG, x + 0.5, g + 3.3, 4.5, 90.0F, 0.7, 1.6, 0.0, 0.16, Chapter3Cloth.RED, Chapter3Cloth.FIXED, 0);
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
            this.vat(x, z, 1, n % 3 == 2 ? 2 : 1, n++);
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
      this.k.set(0, 2, 0, Blocks.CHISELED_QUARTZ_BLOCK);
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
         this.k.set(x, y, z, FENCE);
      }
      this.k.set(x, 4, z, Blocks.LANTERN);
   }

   private static final int[] DYES = {Chapter3Cloth.RED, Chapter3Cloth.BLUE, Chapter3Cloth.YELLOW, Chapter3Cloth.GREEN, Chapter3Cloth.PURPLE, Chapter3Cloth.ORANGE};

   void cloth(int style, double x, double y, double z, float yaw, double wide, double long_, double drop, double thick, int dye, int zone, int glow) {
      this.k.cloths.add(new Chapter3Cloth.Spec(style, x, y, z, yaw, wide, long_, drop, thick, dye, zone, glow));
   }

   /** A round vat: a ring of staves and a floor; the dye, the hoops and the ladle are {@link Chapter3Cloth}'s. A step behind it, some with half a lid. */
   private void vat(int x, int z, int r, int high, int n) {
      int out = z > 0 ? 1 : -1, dye = DYES[n % DYES.length];
      for (int a = -r - 1; a <= r + 1; a++) {
         for (int b = -r - 1; b <= r + 1; b++) {
            double d = Math.hypot(a, b);
            if (d < r + 0.5) {
               for (int y = 0; y < high; y++) {
                  this.k.set(x + a, y, z + b, Blocks.WHITE_CONCRETE);
               }
               this.k.set(x + a, high, z + b, Chapter3Kit.AIR);
               if (n % 4 == 1 && a < 1) {
                  this.k.set(x + a, high + 1, z + b, slab(Blocks.QUARTZ_SLAB, false));
               }
            } else if (d < r + 1.45) {
               for (int y = 1; y <= high; y++) {
                  this.k.set(x + a, y, z + b, log(Blocks.BIRCH_WOOD, Direction.Axis.Y));
               }
            }
         }
      }
      if (n % 4 == 1) { // the lid's grip
         this.k.set(x, high + 2, z, Blocks.STONE_BUTTON.defaultBlockState().setValue(net.minecraft.world.level.block.ButtonBlock.FACE, net.minecraft.world.level.block.state.properties.AttachFace.FLOOR));
      }
      Direction to = out > 0 ? Direction.NORTH : Direction.SOUTH;
      for (int y = 1; y <= high; y++) { // steps, from outside the square
         for (int a = 0; a <= 1; a++) {
            this.k.set(x + a, y, z + out * (r + 1 + high - y + 1), stair(Blocks.QUARTZ_STAIRS, to));
            for (int h = 1; h < y; h++) {
               this.k.set(x + a, h, z + out * (r + 1 + high - y + 1), PLANK);
            }
         }
      }
      if (n % 3 == 1) { // jars of what goes in
         this.k.soft(x - 2, 1, z + out * 2, Blocks.DECORATED_POT.defaultBlockState());
      } else if (n % 3 == 0) {
         this.k.soft(x + 2, 1, z + out * 2, Blocks.BARREL.defaultBlockState().setValue(BlockStateProperties.FACING, Direction.UP));
      }
      this.cloth(Chapter3Cloth.VAT, x + 0.5, 1.0, z + 0.5, 0.0F, r + 0.5, r + 1.45, high, 0.0, dye, Chapter3Cloth.TOWN, 0);
      for (int i = 0; i < 2; i++) {
         double a = chance(n, 33, i) * 5 - 2.5;
         this.cloth(Chapter3Cloth.SPILL, x + 0.5 + a, 1.0, z + 0.5 - out * (2.9 + 0.5 * chance(n, 34, i)), 0.0F, 0.5 + 0.7 * chance(n, 35, i), 0.35 + 0.4 * chance(n, 36, i), 0.0, 0.0, dye, Chapter3Cloth.TOWN, 0);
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
            this.at(t, u, 0, v, Math.abs(u) == w || Math.abs(v) == d ? FOOT.at(t.x(u, v), 0, t.z(u, v)) : PLANK);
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
         this.at(t, u, 2, d + 1, flap(Blocks.IRON_TRAPDOOR, u < 0 ? side.getOpposite() : side));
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
                  this.at(t, u, y - 1, 0, Math.abs(u) == w ? log(TIMBER, Direction.Axis.Y) : PLANK);
               }
               continue;
            }
            this.at(t, u, y, v, stair(tile, back));
            this.at(t, u, y, -v, stair(tile, front));
            if (Math.abs(u) == w + 1) {
               this.at(t, u, y - 1, v, under(Blocks.QUARTZ_STAIRS, front));
               this.at(t, u, y - 1, -v, under(Blocks.QUARTZ_STAIRS, back));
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
      this.at(t, u + ou, 1, v + ov, flap(Blocks.IRON_TRAPDOOR, out).setValue(net.minecraft.world.level.block.TrapDoorBlock.OPEN, true));
      for (int s = -1; s <= 1; s += 2) {
         int a = ou != 0 ? u + ou : u + s, b = ou != 0 ? v + s : v + ov;
         for (int y = 2; y <= 3; y++) {
            this.at(t, a, y, b, flap(Blocks.IRON_TRAPDOOR, out));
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
      this.at(t, 1, 1, -d + 1, FENCE.defaultBlockState());
      this.at(t, 1, 2, -d + 1, Blocks.WHITE_CARPET.defaultBlockState());
      this.at(t, 0, 1, -d + 1, stair(Blocks.QUARTZ_STAIRS, t.side().getOpposite()));
      this.at(t, 0, 1, 0, Blocks.WHITE_CARPET.defaultBlockState());
      if (who.equals("corwen")) {
         this.at(t, w - 1, 1, 0, Blocks.LOOM.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, t.side().getOpposite()));
         this.at(t, w - 1, 1, 1, Blocks.LOOM.defaultBlockState());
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
         this.at(t, u + 1, 1, row * (d - 1), FENCE.defaultBlockState());
         this.at(t, u + 1, 2, row * (d - 1), Blocks.LANTERN.defaultBlockState());
         this.k.spot("lamp." + (i + 1), t.x(u + 1, row * (d - 1)) + 0.5, 2, t.z(u + 1, row * (d - 1)) + 0.5, 0);
         this.k.spot("bed." + (i + 1), t.x(u, row * (d - 3)) + 0.5, 1, t.z(u, row * (d - 3)) + 0.5, row < 0 ? 180 : 0);
      }
      // her table, with the book on it
      for (int u = 3; u <= 4; u++) {
         this.at(t, u, 1, 0, slab(Blocks.QUARTZ_SLAB, true));
      }
      this.at(t, 3, 2, 0, Blocks.WHITE_CANDLE.defaultBlockState().setValue(BlockStateProperties.CANDLES, 3).setValue(BlockStateProperties.LIT, true));
      this.at(t, 2, 1, 0, stair(Blocks.QUARTZ_STAIRS, t.side().getOpposite()));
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
         this.at(t, u, 1, d + 2, FENCE.defaultBlockState());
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

   /** Three storeys of beams and no walls: here the cloths dried. A stair goes up at one end. Each of the three has work of its own: lamps, sheets, bolts. */
   private void loft(int n, int x, int z, Direction front) {
      Turn t = new Turn(x, z, front);
      int w = 7, d = 4, step = 5;
      for (int u = -w; u <= w; u++) {
         for (int v = -d; v <= d; v++) {
            this.at(t, u, 0, v, PLANK);
            boolean post = (Math.abs(u) == w || u == 0) && Math.abs(v) == d;
            for (int y = 1; y <= 2 * step + 4; y++) {
               this.at(t, u, y, v, post && y <= 2 * step + 1 ? log(TIMBER, Direction.Axis.Y) : Chapter3Kit.AIR);
            }
            for (int floor = 1; floor <= 2; floor++) {
               boolean well = floor == 1 ? v < -d + 3 && v > -d && u > -w + 1 && u < -w + 7 : v > d - 3 && v < d && u > -w + 1 && u < -w + 7;
               if (!well) {
                  this.at(t, u, floor * step, v, Math.abs(v) == d || Math.abs(u) == w ? log(TIMBER, Math.abs(v) == d ? t.side().getAxis() : front.getAxis()) : slab(Blocks.QUARTZ_SLAB, true));
               }
               if ((Math.abs(v) == d || Math.abs(u) == w) && !post) {
                  this.at(t, u, floor * step + 1, v, FENCE.defaultBlockState());
               }
            }
         }
      }
      // two flights
      for (int i = 0; i < step; i++) {
         for (int a = 1; a <= 2; a++) {
            this.at(t, -w + 2 + i, 1 + i, -d + a, stair(Blocks.QUARTZ_STAIRS, t.side()));
            this.at(t, -w + 2 + i, step + 1 + i, d - a, stair(Blocks.QUARTZ_STAIRS, t.side()));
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
      switch (n) {
         case 1 -> this.lamps(t, w, d, step, high);
         case 2 -> this.sheets(t, w, d, step, high);
         default -> this.bolts(t, w, d, step, high);
      }
      this.k.spot("loft." + n, t.x(1, d + 2) + 0.5, 1, t.z(1, d + 2) + 0.5, front.getOpposite().toYRot());
      int i = 0;
      for (int[] m : new int[][] {{4, 0, -2}, {-3, 0, 1}, {2, 1, 2}, {4, 1, -2}, {-5, 1, 2}, {1, 1, -1}, {2, 2, -1}, {5, 2, 2}, {-4, 2, -2}}) {
         this.k.spot("loft." + n + ".moth." + ++i, t.x(m[0], m[2]) + 0.5, m[1] * step + 2.2, t.z(m[0], m[2]) + 0.5, 0);
      }
      this.k.spot("loft." + n + ".big", t.x(3, 0) + 0.5, 2 * step + 1.6, t.z(3, 0) + 0.5, 0);
      this.k.spot("loft." + n + ".up", t.x(1, 1) + 0.5, 2 * step + 1, t.z(1, 1) + 0.5, front.toYRot());
   }

   private BlockState hanging() {
      return Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true);
   }

   /** The first loft worked at night: lamps at every height between short cloths. What sits here drinks them. */
   private void lamps(Turn t, int w, int d, int step, int high) {
      int lamp = 0;
      int[][] at = {{4, 0, 0, 1}, {1, 0, -1, 0}, {5, 0, 2, 0}, {-3, 0, 1, 1}, {3, 1, 0, 1}, {5, 1, -2, 0}, {1, 1, 1, 0}, {-3, 1, -1, 1}, {-5, 1, 1, 0}, {3, 2, -1, 1}, {5, 2, 1, 2}, {-3, 2, -1, 2}, {1, 2, -2, 0}, {6, 0, -2, 1}, {2, 0, 3, 1}, {-5, 0, 2, 0}, {6, 1, 2, 1}, {2, 1, -3, 1}, {-1, 1, 1, 0}, {5, 2, -2, 0}, {-5, 2, 0, 1}};
      for (int[] l : at) {
         int top = l[1] == 2 ? high : (l[1] + 1) * step - 1;
         if (l[1] == 2) { // from the roof, wherever that is over it
            top = high + (d + 1 - Math.abs(l[2])) - 1;
         } else {
            this.at(t, l[0], top + 1, l[2], log(TIMBER, t.front.getAxis()));
         }
         int y = l[1] == 2 ? high - l[3] : top - l[3];
         for (int c = top; c > y; c--) {
            this.at(t, l[0], c, l[2], Blocks.CHAIN.defaultBlockState());
         }
         this.at(t, l[0], y, l[2], this.hanging());
         this.k.spot("loft.1.lamp." + ++lamp, t.x(l[0], l[2]) + 0.5, y, t.z(l[0], l[2]) + 0.5, 0);
      }
      for (int floor = 0; floor <= 2; floor++) {
         int top = floor == 2 ? high : (floor + 1) * step;
         for (int c = -2; c <= 1; c++) {
            int a = Math.max(c * 4, -w + 1) + (c == 0 ? 1 : 0), b = Math.min(c * 4 + 2, w - 1);
            for (int v : new int[] {-d, d}) {
               if (floor > 0 || v < 0) {
                  this.drape(t, (a + b) / 2.0, v, top, true, b - a + 0.8, 1.2 + 1.3 * chance(t.x + c, floor * 3 + 40, t.z + v), floor == 0 ? top - 1 : 0, 0.05, t.x + c * 3 + floor + v);
               }
            }
         }
      }
      // where they sat and ate, half way through the night
      this.at(t, 6, 2 * step + 1, -2, Blocks.SMOOTH_STONE_SLAB.defaultBlockState());
      this.at(t, 6, 2 * step + 1, -1, stair(Blocks.QUARTZ_STAIRS, t.front));
      this.k.spot("loft.1.find", t.x(6, -2) + 0.5, 2 * step + 1.5, t.z(6, -2) + 0.5, t.front.toYRot());
   }

   private static final int SHEET = 0xF4F1EA;

   /** The second loft hung the sheets of the whole town: long, white, row behind row, and shutters down both sides. What sits here is white too. */
   private void sheets(Turn t, int w, int d, int step, int high) {
      float across = (float)Math.toDegrees(Math.atan2(t.front.getStepZ(), t.front.getStepX()));
      for (int floor = 0; floor <= 1; floor++) {
         int top = (floor + 1) * step, under = top - (floor == 0 ? 1 : step + 1);
         for (int u : new int[] {1, 3, 5}) {
            this.at(t, u, top, 0, log(TIMBER, t.front.getAxis()));
            for (int c = -1; c <= 1; c++) {
               if ((u + c + floor) % 4 == 1) {
                  continue; // a way through
               }
               double v = c * 2.2, x = t.x + 0.5 + t.side().getStepX() * u + t.front.getStepX() * v, z = t.z + 0.5 + t.side().getStepZ() * u + t.front.getStepZ() * v;
               this.cloth(Chapter3Cloth.HANG, x, top - 0.02, z, across, 2.1, under - 0.35 - 0.3 * chance(t.x + u, floor + 50, t.z + c), 0.0, 0.05, SHEET, Chapter3Cloth.FIXED, 0);
            }
         }
      }
      float along = (float)Math.toDegrees(Math.atan2(t.side().getStepZ(), t.side().getStepX()));
      for (int c = -2; c <= 1; c++) {
         double u = c * 3.1 + 1.6;
         this.cloth(Chapter3Cloth.HANG, t.x + 0.5 + t.side().getStepX() * u, high + 0.95, t.z + 0.5 + t.side().getStepZ() * u, along, 2.6, 2.5 + 0.4 * chance(t.x + c, 48, t.z), 0.0, 0.05, SHEET, Chapter3Cloth.FIXED, 0);
      }
      this.cloth(Chapter3Cloth.ROPE, t.x + 0.5, high + 0.97, t.z + 0.5, along, 2 * w - 1, 1.0, 0.0, 0.0, 0, Chapter3Cloth.FIXED, 0);
      // and down both long sides, over the rails: one sees from the square which loft this is
      for (int v : new int[] {-d, d}) {
         for (int c = -2; c <= 1; c++) {
            double u = c < 0 ? c * 3.3 + 1.0 + 0.0 : c * 3.3 + 2.3;
            this.cloth(Chapter3Cloth.HANG, t.x + 0.5 + t.side().getStepX() * u + t.front.getStepX() * v, high, t.z + 0.5 + t.side().getStepZ() * u + t.front.getStepZ() * v, along, 2.9, 5.6 + 1.5 * chance(t.x + c, 52, t.z + v), 0.0, 0.53, SHEET, Chapter3Cloth.FIXED, 0);
         }
      }
      // ashes for the lye, in pots, on every storey
      int[][] pots = {{6, 0, -3}, {6, 0, 3}, {6, 1, 0}, {-1, 1, 0}, {6, 2, -2}, {0, 2, -3}};
      int n = 0;
      for (int[] p : pots) {
         this.at(t, p[0], p[1] * step + 1, p[2], slab(Blocks.POLISHED_ANDESITE_SLAB, false));
         this.k.spot("loft.2.ash." + ++n, t.x(p[0], p[2]) + 0.5, p[1] * step + 1.5, t.z(p[0], p[2]) + 0.5, 0);
      }
      this.k.spot("loft.2.find", t.x(3, 2) + 0.5, 2 * step + 1, t.z(3, 2) + 0.5, t.front.toYRot());
   }

   /** The third loft kept what was finished: bolts on racks, a long table to cut on, a hoist at the front. Three of them have a pattern left. */
   private void bolts(Turn t, int w, int d, int step, int high) {
      float along = (float)Math.toDegrees(Math.atan2(t.side().getStepZ(), t.side().getStepX()));
      for (int floor = 0; floor <= 1; floor++) {
         int y = floor * step;
         this.at(t, 1, y + step - 1, 0, this.hanging());
         this.at(t, 1, y + step, 0, log(TIMBER, t.front.getAxis()));
         for (int u : new int[] {1, 4}) { // racks along the back, two boards high
            for (int a = 0; a <= 2; a++) {
               this.at(t, u + a, y + 1, -3, slab(Blocks.QUARTZ_SLAB, false));
               this.at(t, u + a, y + 2, -3, slab(Blocks.QUARTZ_SLAB, true));
            }
            for (int row = 0; row < 2; row++) {
               for (int i = 0; i < 3; i++) {
                  this.bolt(t, u + 1, -3 + (i - 1) * 0.31, y + (row == 0 ? 1.66 : 3.16) + (i == 1 && row == 1 ? 0.26 : 0), along, 2.3 + 0.4 * chance(u + i, row + 9, floor), 0.15, 0, CLOTHES[Math.floorMod(u * 3 + i + row * 5 + floor, CLOTHES.length)], Chapter3Cloth.TOWN);
               }
            }
         }
      }
      // the table, with what was being cut
      for (int u = 3; u <= 5; u++) {
         this.at(t, u, 1, 1, slab(Blocks.QUARTZ_SLAB, true));
      }
      this.bolt(t, 3.2, 1.0, 2.2, along + 90, 0.9, 0.2, 0, CLOTHES[4], Chapter3Cloth.TOWN);
      this.cloth(Chapter3Cloth.HANG, t.x + 0.5 + t.side().getStepX() * 4.3 + t.front.getStepX() * 1.0, 2.04, t.z + 0.5 + t.side().getStepZ() * 4.3 + t.front.getStepZ() * 1.0, along, 1.6, 0.75, 0.0, 0.53, CLOTHES[4], Chapter3Cloth.TOWN, 0);
      // upstairs the three it sits by
      int i = 0;
      for (int u : new int[] {-3, 2, 5}) {
         this.at(t, u - 1, 2 * step + 1, -2, FENCE.defaultBlockState());
         this.at(t, u + 1, 2 * step + 1, -2, FENCE.defaultBlockState());
         this.bolt(t, u, -2.0, 2 * step + 2.24, along, 2.5, 0.36, ++i, 0xD9D6D8, Chapter3Cloth.FIXED);
      }
      for (int c = -2; c <= 1; c++) { // and short ends of cloth along the eaves
         this.drape(t, c * 3.4 + 1.7, -d, high, true, 2.2, 1.0 + 0.7 * chance(t.x + c, 47, t.z), 0, 0.05, t.x + c * 3);
         this.drape(t, c * 3.4 + 1.7, d, 2 * step, true, 2.2, 1.0 + 0.8 * chance(t.x + c, 46, t.z), 0, 0.05, t.x + c * 5);
      }
      // the hoist: a beam out of the front, a chain, and the last bolt nobody took in
      for (int v = d; v <= d + 3; v++) {
         this.at(t, 4, high, v, log(TIMBER, t.front.getAxis()));
      }
      for (int y = high - 1; y > high - 6; y--) {
         this.at(t, 4, y, d + 3, Blocks.CHAIN.defaultBlockState());
      }
      this.bolt(t, 4, d + 3, high - 5.3, along, 1.9, 0.34, 0, CLOTHES[0], Chapter3Cloth.TOWN);
      this.k.spot("loft.3.find", t.x(-5, -2) + 0.5, 2 * step + 1, t.z(-5, -2) + 0.5, t.front.toYRot());
   }

   private void bolt(Turn t, double u, double v, double y, float yaw, double wide, double thick, int pattern, int dye, int zone) {
      this.cloth(Chapter3Cloth.BOLT, t.x + 0.5 + t.side().getStepX() * u + t.front.getStepX() * v, y, t.z + 0.5 + t.side().getStepZ() * u + t.front.getStepZ() * v, yaw, wide, thick, pattern, thick, dye, zone, 0);
   }

   private static final int[] CLOTHES = {Chapter3Cloth.RED, Chapter3Cloth.BLUE, Chapter3Cloth.YELLOW, Chapter3Cloth.PURPLE, Chapter3Cloth.GREEN, Chapter3Cloth.ORANGE, Chapter3Cloth.SKY, Chapter3Cloth.PINK, Chapter3Cloth.TEAL, Chapter3Cloth.CRIMSON, Chapter3Cloth.LIME, Chapter3Cloth.MAGENTA};

   /** One cloth of the town from there down, along a house's front or across it. */
   private void drape(Turn t, double u, double v, double y, boolean along, double wide, double long_, double drop, double thick, int n) {
      Direction to = along ? t.side() : t.front;
      double x = t.x + 0.5 + t.side().getStepX() * u + t.front.getStepX() * v, z = t.z + 0.5 + t.side().getStepZ() * u + t.front.getStepZ() * v;
      this.cloth(Chapter3Cloth.HANG, x, y, z, (float)Math.toDegrees(Math.atan2(to.getStepZ(), to.getStepX())), wide, Math.min(long_, drop > 0 ? drop - 0.3 : 9), drop, thick, CLOTHES[Math.floorMod(n, CLOTHES.length)], Chapter3Cloth.TOWN, 0);
   }

   // ---------------------------------------------------------------- washing over the lanes, and what grows

   private void washing() {
      for (int[] l : new int[][] {{-22, -14, -6, -14, 5}, {-9, 16, 8, 16, 5}, {5, 33, 14, 33, 4}, {-19, 3, -19, -4, 6}, {12, -13, 12, -20, 5}, {19, 4, 19, 12, 6}, {20, -12, 27, -18, 5}, {-46, -5, -46, 5, 6}, {-29, 23, -22, 23, 5}, {-5, 40, 9, 40, 5}, {38, 6, 46, 6, 4}}) {
         int n = Math.max(Math.abs(l[2] - l[0]), Math.abs(l[3] - l[1])), parts = n > 11 ? 2 : 1;
         for (int i = 0; i <= n; i++) {
            this.k.under.add(Chapter3Kit.key(Math.round(l[0] + (l[2] - l[0]) * i / (float)n), 0, Math.round(l[1] + (l[3] - l[1]) * i / (float)n)));
         }
         for (int i = 0; i <= parts; i++) {
            for (int y = 1; y <= l[4]; y++) {
               this.k.soft(l[0] + (l[2] - l[0]) * i / parts, y, l[1] + (l[3] - l[1]) * i / parts, FENCE.defaultBlockState());
            }
         }
         for (int i = 0; i < parts; i++) {
            double x0 = l[0] + (l[2] - l[0]) * i / parts + 0.5, z0 = l[1] + (l[3] - l[1]) * i / parts + 0.5, x1 = l[0] + (l[2] - l[0]) * (i + 1) / parts + 0.5, z1 = l[1] + (l[3] - l[1]) * (i + 1) / parts + 0.5;
            double long_ = Math.hypot(x1 - x0, z1 - z0), high = l[4] + 0.82, sag = long_ * 0.035;
            float yaw = (float)Math.toDegrees(Math.atan2(z1 - z0, x1 - x0));
            this.cloth(Chapter3Cloth.ROPE, (x0 + x1) / 2, high, (z0 + z1) / 2, yaw, long_, 1.0, sag, 0.0, 0, Chapter3Cloth.FIXED, 0);
            int many = (int)(long_ / 2.1);
            for (int c = 0; c < many; c++) {
               int at = l[0] * 7 + l[1] * 3 + i * 5 + c;
               double s = (c + 0.5) / many, x = x0 + (x1 - x0) * s, z = z0 + (z1 - z0) * s, y = high - 4 * sag * s * (1 - s), over = y - 1;
               boolean lane = street(x, z) > 0;
               this.cloth(Chapter3Cloth.HANG, x, y, z, yaw, 1.15 + 0.6 * chance(at, 21, c), Math.min(1.5 + 1.9 * chance(at, 20, c), over - (lane ? 2.1 : 0.6)), over, 0.045, CLOTHES[Math.floorMod(at, CLOTHES.length)], Chapter3Cloth.TOWN, 0);
            }
         }
      }
   }

   private boolean bare(int x, int z, int r) {
      for (int a = -r; a <= r; a++) {
         for (int b = -r; b <= r; b++) {
            if (this.k.under.contains(Chapter3Kit.key(x + a, 0, z + b))) {
               return false;
            }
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
            if (x > LINE + 1 && (r > 0.9 || chance(i, 62, j) < 0.28) && Math.abs(z) > 4 && this.bare(x, z, r > 0.9 ? 1 : 4)) { // inside the town no tree hides a house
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
         this.k.set(x, y + i, z, log(TIMBER, Direction.Axis.Y));
      }
      int boughs = 5 + (int)(chance(x, 64, z) * 3);
      for (int b = 0; b < boughs; b++) {
         double a = b * 2.4 + chance(x, 65, z) * 6, up = high * 0.45 + b * 0.55 * high / boughs;
         int long_ = 2 + (int)(chance(x + b, 66, z) * 3) - (b > boughs - 3 ? 1 : 0);
         int px = x, pz = z, py = y + (int)up;
         for (int i = 1; i <= long_; i++) {
            int nx = x + (int)Math.round(Math.cos(a) * i), nz = z + (int)Math.round(Math.sin(a) * i), ny = y + (int)(up + i * 0.55);
            // joined by edges, so that the walls reach each other
            this.k.soft(nx, py, pz, FENCE.defaultBlockState());
            this.k.soft(nx, py, nz, FENCE.defaultBlockState());
            this.k.soft(nx, ny, nz, FENCE.defaultBlockState());
            px = nx;
            pz = nz;
            py = ny;
         }
         this.web(px, py + 1, pz, 1.7);
      }
      this.k.set(x, y + high, z, FENCE);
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
         this.cloth(Chapter3Cloth.HANG, x + 0.5, 4.9, 5.5, 0.0F, 1.5, 1.8 + 0.4 * (x % 4), 3.9, 0.05, CLOTHES[x % CLOTHES.length], Chapter3Cloth.TOWN, 0);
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
            this.k.set(x - i, 1, z0 - 1, FENCE);
            this.k.set(x - i, 1, z1 + 1, FENCE);
         }
         for (int z = z0; z <= z1; z++) {
            this.k.set(x - 4, 1, z, FENCE);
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

   private static final int[][] CLOTHS = {{Chapter3Cloth.RED, Chapter3Cloth.ORANGE, Chapter3Cloth.PINK, Chapter3Cloth.CRIMSON, Chapter3Cloth.MAGENTA}, {Chapter3Cloth.BLUE, Chapter3Cloth.SKY, Chapter3Cloth.TEAL, Chapter3Cloth.PURPLE, Chapter3Cloth.BLUE}, {Chapter3Cloth.YELLOW, Chapter3Cloth.LIME, Chapter3Cloth.ORANGE, Chapter3Cloth.GREEN, Chapter3Cloth.YELLOW}};

   /** One of the cellar's, dyed in the vat nearest to it; no two neighbours alike. */
   private void hung(int style, double x, double y, double z, float yaw, double wide, double long_, double drop, double thick, int n) {
      int zone = zone((int)Math.floor(x), (int)Math.floor(z));
      this.cloth(style, x, y, z, yaw, wide, long_, drop, thick, CLOTHS[zone][Math.floorMod(n, 5)], zone, 14);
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
         for (int z : new int[] {-10, -6, -2, 2, 6, 10}) {
            this.k.set(x, CF + 8, z, Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
         }
      }
      // over the beams, short in the middle and long to the sides, so that one looks down the room as through curtains
      int n = 0;
      for (int x = x0 + 3; x <= x1 - 3; x += 6) {
         for (int i = -2; i <= 2; i++) {
            double long_ = new double[] {2.0, 3.0, 4.6}[Math.abs(i)] + 0.5 * chance(x, 91, i), at = Math.signum(i) * (Math.abs(i) == 2 ? 7.9 : 4.1);
            this.hung(Chapter3Cloth.HANG, x + 0.5, CF + 10, 0.5 + at, 90.0F, i == 0 ? 2.9 : Math.abs(i) == 1 ? 2.5 : 3.1, long_, i == 0 && x >= x1 - 6 ? 0.0 : 9.0, 0.54, n++);
         }
         n++;
      }
      // and slung from beam to beam, close under the vault
      for (int x = x0 + 6; x <= x1 - 6; x += 6) {
         for (int i = -1; i <= 1; i++) {
            this.hung(Chapter3Cloth.SWAG, x + 0.5, CF + (i == 0 ? 11.1 : 10.7), 0.5 + i * 3.9, 90.0F, 3.4, 5.4, i == 0 ? 1.3 : 1.0, 0.0, x / 6 + i * 2 + 3);
         }
      }
      // down the long walls between the ribs, and beside the one on the end wall that is none
      for (int x = x0 + 4; x <= x1 - 4; x += 6) {
         for (int s = -1; s <= 1; s += 2) {
            for (int i = 0; i < 2; i++) {
               this.hung(Chapter3Cloth.HANG, x + 1.25 + i * 2.5, CF + 7.6, s < 0 ? -10.84 : 11.84, s < 0 ? 0.0F : 180.0F, 2.3, 4.5 + 0.9 * chance(x, 92, s + i), 0.0, 0.0, x / 6 * 2 + i + (s > 0 ? 3 : 0));
            }
         }
      }
      for (int i : new int[] {-8, -5, 5, 8}) {
         this.hung(Chapter3Cloth.HANG, x1 + 0.84, CF + (Math.abs(i) == 8 ? 8.4 : 9.6), 0.5 + i, 90.0F, 2.5, Math.abs(i) == 8 ? 5.2 : 6.4, 0.0, 0.0, i + 9);
      }
      this.great(RED, Blocks.RED_CONCRETE, 0, Chapter3Cloth.RED);
      this.great(BLUE, Blocks.BLUE_CONCRETE, 1, Chapter3Cloth.BLUE);
      this.great(YELLOW, Blocks.YELLOW_CONCRETE, 2, Chapter3Cloth.YELLOW);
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
            this.k.soft(x + 2, CF + 7, z, Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL, 15));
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
         this.k.set(x0 - 1, CF + 3, z, Blocks.BLUE_CONCRETE);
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

   private void great(int[] at, Block deep, int zone, int dye) {
      this.cloth(Chapter3Cloth.VAT, at[0] + 0.5, CF + 1, at[1] + 0.5, 0.0F, 3.4, 4.35, 1.5, 0.0, dye, zone, 15);
      for (int i = 0; i < 5; i++) {
         double a = chance(zone, 37, i) * 6.3, r = 4.9 + 1.2 * chance(zone, 38, i);
         if (Math.abs(at[1] + Math.sin(a) * r) < CW - 0.6) {
            this.cloth(Chapter3Cloth.SPILL, at[0] + 0.5 + Math.cos(a) * r, CF + 1, at[1] + 0.5 + Math.sin(a) * r, 0.0F, 0.6 + 0.8 * chance(zone, 39, i), 0.5 + 0.5 * chance(zone, 40, i), 0.0, 0.0, dye, zone, 10);
         }
      }
      for (int a = -5; a <= 5; a++) {
         for (int b = -5; b <= 5; b++) {
            double r = Math.hypot(a, b);
            int x = at[0] + a, z = at[1] + b;
            if (Math.abs(z) > CW) {
               continue;
            }
            if (r < 3.4) {
               this.k.set(x, CF, z, deep);
               this.k.set(x, CF + 1, z, deep);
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
