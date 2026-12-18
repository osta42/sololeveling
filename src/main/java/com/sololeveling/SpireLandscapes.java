package com.sololeveling;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StructureBlock;
import net.minecraft.world.level.block.entity.StructureBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.block.state.properties.StructureMode;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

/**
 * The builder of the Spire's eight landscapes (a dev tool: {@code gradle --offline runLandscapesServer}). Each one is
 * drawn by code on a 65 x 26 x 65 canvas, built in the test world, and saved as
 * {@code data/solo_leveling/structure/spire/landscape_<n>.nbt}, the template {@link Pocket} places for its floors.
 * Landscape n belongs to family n: undead crypt, beast jungle, construct forge, drake roost, frost cave, flame hall,
 * overgrown forest ruin, void rift. Vanilla blocks only, and nothing worth mining out (no ore blocks, no anvils), since a
 * floor is built again for every climb.
 *
 * <p>Canvas: x and z 0 to 64 (north is low z), y 0 to 25. The outer faces are the floor's unbreakable edge: rock or
 * barriers. Hunters arrive at the {@code entry} marker in the south, looking north; monsters gather at the
 * {@code spawn} markers.
 */
public final class SpireLandscapes {
   private static final org.slf4j.Logger LOG = com.mojang.logging.LogUtils.getLogger();
   public static final int SIZE = 65;
   public static final int HEIGHT = 26;
   static final int MAX = SIZE - 1;
   static final int TOP = HEIGHT - 1;
   static final int MID = 32;
   /** Where the hunters arrive, x and z. */
   static final int ENTRY_Z = 53;

   private SpireLandscapes() {
   }

   // ================================================================ the canvas

   static final class Canvas {
      final BlockState[] cells = new BlockState[SIZE * HEIGHT * SIZE];
      /** The top solid y of each column a creature walks on. */
      final int[][] ground = new int[SIZE][SIZE];
      final long seed;
      final java.util.Random rand;
      BlockPos entry;
      final List<BlockPos> spawns = new ArrayList<>();
      /** Places kept clear of big features: x, z, radius. */
      final List<int[]> keep = new ArrayList<>();

      Canvas(long seed) {
         this.seed = seed;
         this.rand = new java.util.Random(seed);
         Arrays.fill(this.cells, AIR);
      }

      static boolean in(int x, int y, int z) {
         return x >= 0 && x <= MAX && z >= 0 && z <= MAX && y >= 0 && y <= TOP;
      }

      BlockState get(int x, int y, int z) {
         return in(x, y, z) ? this.cells[(y * SIZE + z) * SIZE + x] : AIR;
      }

      void set(int x, int y, int z, BlockState state) {
         if (in(x, y, z)) {
            this.cells[(y * SIZE + z) * SIZE + x] = state;
         }
      }

      void set(int x, int y, int z, Block block) {
         this.set(x, y, z, block.defaultBlockState());
      }

      void soft(int x, int y, int z, BlockState state) {
         if (this.get(x, y, z).isAir()) {
            this.set(x, y, z, state);
         }
      }

      void fill(int x0, int y0, int z0, int x1, int y1, int z1, BlockState state) {
         for (int x = Math.min(x0, x1); x <= Math.max(x0, x1); x++) {
            for (int y = Math.min(y0, y1); y <= Math.max(y0, y1); y++) {
               for (int z = Math.min(z0, z1); z <= Math.max(z0, z1); z++) {
                  this.set(x, y, z, state);
               }
            }
         }
      }

      void fill(int x0, int y0, int z0, int x1, int y1, int z1, Block block) {
         this.fill(x0, y0, z0, x1, y1, z1, block.defaultBlockState());
      }

      boolean air(int x, int y, int z) {
         return in(x, y, z) && this.get(x, y, z).isAir();
      }

      int r(int n) {
         return n <= 0 ? 0 : this.rand.nextInt(n);
      }

      double d() {
         return this.rand.nextDouble();
      }

      boolean chance(double p) {
         return this.rand.nextDouble() < p;
      }

      <T> T pick(T[] from) {
         return from[this.rand.nextInt(from.length)];
      }

      // ---------------------------------------------------------------- noise

      double hash(int x, int z, int salt) {
         long h = this.seed * 0x9E3779B97F4A7C15L + x * 0x632BE59BD9B4E019L + z * 0x85157AF5L + salt * 0x2545F4914F6CDD1DL;
         h ^= h >>> 33;
         h *= 0xFF51AFD7ED558CCDL;
         h ^= h >>> 33;
         h *= 0xC4CEB9FE1A85EC53L;
         h ^= h >>> 33;
         return (h >>> 11) * 0x1.0p-53;
      }

      /** Smooth value noise, 0 to 1. */
      double noise(double x, double z, double scale, int salt) {
         double fx = x / scale;
         double fz = z / scale;
         int x0 = (int)Math.floor(fx);
         int z0 = (int)Math.floor(fz);
         double tx = fx - x0;
         double tz = fz - z0;
         tx = tx * tx * (3 - 2 * tx);
         tz = tz * tz * (3 - 2 * tz);
         double a = this.hash(x0, z0, salt);
         double b = this.hash(x0 + 1, z0, salt);
         double c = this.hash(x0, z0 + 1, salt);
         double e = this.hash(x0 + 1, z0 + 1, salt);
         return (a + (b - a) * tx) + ((c + (e - c) * tx) - (a + (b - a) * tx)) * tz;
      }

      /** Three octaves of {@link #noise}, 0 to 1. */
      double fbm(double x, double z, double scale, int salt) {
         return this.noise(x, z, scale, salt) * 0.57 + this.noise(x, z, scale / 2.0, salt + 101) * 0.29 + this.noise(x, z, scale / 4.0, salt + 202) * 0.14;
      }

      // ---------------------------------------------------------------- placement rules

      void keep(int x, int z, int radius) {
         this.keep.add(new int[] {x, z, radius});
      }

      /** True when a feature of this radius at x, z stays clear of the kept places and inside the walls. */
      boolean free(int x, int z, int radius) {
         if (x - radius < 5 || z - radius < 5 || x + radius > MAX - 5 || z + radius > MAX - 5) {
            return false;
         }
         for (int[] k : this.keep) {
            int dx = x - k[0];
            int dz = z - k[1];
            int reach = radius + k[2];
            if (dx * dx + dz * dz < reach * reach) {
               return false;
            }
         }
         return true;
      }

      static boolean passable(BlockState state) {
         return state.isAir() || !state.blocksMotion() && state.getFluidState().isEmpty();
      }

      /** The lowest y near the column's ground a creature can stand at, or -1. */
      int stand(int x, int z) {
         if (x < 1 || z < 1 || x > MAX - 1 || z > MAX - 1) {
            return -1;
         }
         int g = this.ground[x][z];
         for (int y = Math.max(1, g - 1); y <= Math.min(TOP - 2, g + 4); y++) {
            BlockState under = this.get(x, y - 1, z);
            if (under.blocksMotion() && under.getFluidState().isEmpty() && !under.is(Blocks.MAGMA_BLOCK) && passable(this.get(x, y, z))
               && passable(this.get(x, y + 1, z)) && this.get(x, y, z).getFluidState().isEmpty() && !this.get(x, y, z).is(Blocks.FIRE)
               && !this.get(x, y, z).is(Blocks.SOUL_FIRE)) {
               return y;
            }
         }
         return -1;
      }

      private BlockPos marker(int x, int z) {
         for (int ring = 0; ring <= 4; ring++) {
            for (int dx = -ring; dx <= ring; dx++) {
               for (int dz = -ring; dz <= ring; dz++) {
                  if (Math.max(Math.abs(dx), Math.abs(dz)) != ring) {
                     continue;
                  }
                  int y = this.stand(x + dx, z + dz);
                  if (y > 0) {
                     return new BlockPos(x + dx, y, z + dz);
                  }
               }
            }
         }
         return null;
      }

      void entry(int x, int z) {
         this.entry = this.marker(x, z);
      }

      void spawn(int x, int z) {
         BlockPos at = this.marker(x, z);
         if (at != null && !this.spawns.contains(at)) {
            this.spawns.add(at);
         }
      }

      // ---------------------------------------------------------------- landforms

      /** Fills each column from y 1 to its ground: deep stone, a few blocks of under-layer, the top block. */
      void solidGround(BlockState deep, BlockState under, BlockState top) {
         for (int x = 0; x <= MAX; x++) {
            for (int z = 0; z <= MAX; z++) {
               int g = this.ground[x][z];
               for (int y = 1; y <= g; y++) {
                  this.set(x, y, z, y == g ? top : y >= g - 2 ? under : deep);
               }
            }
         }
      }

      /** The floor of the canvas, under everything. */
      void bed(BlockState state) {
         this.fill(0, 0, 0, MAX, 0, MAX, state);
      }

      /**
       * Rock walls round the edge, rising from the ground to the roof: a valley, not a box. Bands of the palette run
       * through them like strata.
       */
      void cliffs(int width, BlockState[] strata, int salt) {
         for (int x = 0; x <= MAX; x++) {
            for (int z = 0; z <= MAX; z++) {
               int d = Math.min(Math.min(x, z), Math.min(MAX - x, MAX - z));
               double wobble = this.fbm(x, z, 9.0, salt) * 4.0;
               if (d >= width + wobble - 2) {
                  continue;
               }
               int g = this.ground[x][z];
               int top = (int)Math.min(TOP - 1, g + 2 + (width + wobble - d) * 3.2 + this.noise(x, z, 3.0, salt + 1) * 3.0);
               if (d <= 1) {
                  top = TOP - 1;
               }
               for (int y = 1; y <= top; y++) {
                  double band = (y + this.noise(x, z, 6.0, salt + 2) * 5.0 + this.noise(x * 0.5 + y, z, 11.0, salt + 3) * 2.0) / 3.0;
                  this.set(x, y, z, strata[Math.floorMod((int)band, strata.length)]);
               }
               this.ground[x][z] = Math.max(g, top);
            }
         }
      }

      /** Fills empty edge cells with barriers (and the roof with this), and the bottom with the bed. */
      void seal(BlockState roof) {
         for (int x = 0; x <= MAX; x++) {
            for (int z = 0; z <= MAX; z++) {
               boolean side = x == 0 || z == 0 || x == MAX || z == MAX;
               for (int y = 0; y <= TOP; y++) {
                  if (y == 0 && this.get(x, y, z).isAir()) {
                     this.set(x, y, z, Blocks.BEDROCK);
                  } else if (y == TOP && (this.get(x, y, z).isAir() || !this.get(x, y, z).canOcclude())) {
                     this.set(x, y, z, roof);
                  } else if (side && passable(this.get(x, y, z))) {
                     this.set(x, y, z, Blocks.BARRIER);
                  }
               }
            }
         }
      }

      /** An irregular blob of blocks, radius r (ry tall), each cell from the palette. */
      void blob(int cx, int cy, int cz, double r, double ry, BlockState[] palette, boolean onlyAir) {
         int ir = (int)Math.ceil(r);
         int iy = (int)Math.ceil(ry);
         for (int dx = -ir; dx <= ir; dx++) {
            for (int dy = -iy; dy <= iy; dy++) {
               for (int dz = -ir; dz <= ir; dz++) {
                  double d = (dx * dx + dz * dz) / (r * r) + dy * dy / (ry * ry);
                  if (d <= 1.0 - this.hash(cx + dx, cz + dz * 7 + dy * 31, 77) * 0.35) {
                     if (!onlyAir || this.air(cx + dx, cy + dy, cz + dz)) {
                        this.set(cx + dx, cy + dy, cz + dz, palette[this.r(palette.length)]);
                     }
                  }
               }
            }
         }
      }

      /** A cone standing up (or hanging down, dir -1) from base y, radius r at the base. */
      void cone(int cx, int baseY, int cz, double r, int height, int dir, BlockState[] palette, BlockState tip) {
         for (int i = 0; i < height; i++) {
            double rr = r * (1.0 - (double)i / height);
            int ir = (int)Math.ceil(rr);
            int y = baseY + i * dir;
            for (int dx = -ir; dx <= ir; dx++) {
               for (int dz = -ir; dz <= ir; dz++) {
                  if (dx * dx + dz * dz <= rr * rr + 0.3) {
                     this.set(cx + dx, y, cz + dz, i >= height - 2 && tip != null ? tip : palette[this.r(palette.length)]);
                  }
               }
            }
            if (rr < 0.5) {
               this.set(cx, y, cz, tip != null ? tip : palette[0]);
            }
         }
      }

      /** A vine hanging from y down to the ground or len blocks, clinging to the block on that side. */
      void vine(int x, int y, int z, Direction toward, int len) {
         BlockState vine = Blocks.VINE.defaultBlockState().setValue(net.minecraft.world.level.block.VineBlock.getPropertyForFace(toward), true);
         for (int i = 0; i < len && this.air(x, y - i, z); i++) {
            this.set(x, y - i, z, vine);
         }
      }

      /** Plants a plant on the column's ground if the top is soil and the spot is empty. */
      void plant(int x, int z, BlockState plant) {
         int g = this.ground[x][z];
         if (this.air(x, g + 1, z) && isSoil(this.get(x, g, z))) {
            this.set(x, g + 1, z, plant);
         }
      }

      void tall(int x, int z, Block block) {
         int g = this.ground[x][z];
         if (this.air(x, g + 1, z) && this.air(x, g + 2, z) && isSoil(this.get(x, g, z))) {
            this.set(x, g + 1, z, block.defaultBlockState().setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.LOWER));
            this.set(x, g + 2, z, block.defaultBlockState().setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.UPPER));
         }
      }

      static boolean isSoil(BlockState state) {
         return state.is(Blocks.GRASS_BLOCK) || state.is(Blocks.MOSS_BLOCK) || state.is(Blocks.PODZOL) || state.is(Blocks.COARSE_DIRT) || state.is(Blocks.DIRT)
            || state.is(Blocks.ROOTED_DIRT) || state.is(Blocks.MUD);
      }

      /** A leafy crown: an ellipsoid of leaves with a ragged edge. */
      void crown(int cx, int cy, int cz, double r, double ry, BlockState leaves) {
         int ir = (int)Math.ceil(r);
         int iy = (int)Math.ceil(ry);
         for (int dx = -ir; dx <= ir; dx++) {
            for (int dy = -iy; dy <= iy; dy++) {
               for (int dz = -ir; dz <= ir; dz++) {
                  double d = (dx * dx + dz * dz) / (r * r) + dy * dy / (ry * ry);
                  if (d <= 1.0 && (d < 0.6 || this.hash(cx + dx, cz + dz + dy * 13, 55) > 0.3) && cy + dy < TOP - 1) {
                     this.soft(cx + dx, cy + dy, cz + dz, leaves);
                  }
               }
            }
         }
      }

      /** A tree with a trunk (two wide if thick), roots, a few branches and crowns. */
      void tree(int x, int z, int height, BlockState log, BlockState leaves, boolean thick, double crownR, boolean vines) {
         int y0 = this.ground[x][z] + 1;
         if (thick) {
            y0 = Math.min(Math.min(this.ground[x][z], this.ground[x + 1][z]), Math.min(this.ground[x][z + 1], this.ground[x + 1][z + 1])) + 1;
         }
         height = Math.min(height, TOP - 4 - y0);
         int w = thick ? 1 : 0;
         for (int i = -1; i < height; i++) {
            for (int dx = 0; dx <= w; dx++) {
               for (int dz = 0; dz <= w; dz++) {
                  this.set(x + dx, y0 + i, z + dz, log);
               }
            }
         }
         if (thick) {
            // buttress roots
            int[][] roots = {{-1, 0}, {2, 1}, {0, 2}, {1, -1}, {-1, 1}, {2, 0}, {1, 2}, {0, -1}};
            for (int[] root : roots) {
               if (this.chance(0.75)) {
                  int rh = 1 + this.r(3);
                  for (int i = -1; i < rh; i++) {
                     this.set(x + root[0], y0 + i, z + root[1], log);
                  }
               }
            }
         }
         int top = y0 + height;
         int branches = thick ? 3 + this.r(2) : 1 + this.r(2);
         for (int b = 0; b < branches; b++) {
            double angle = this.d() * Math.PI * 2;
            int len = thick ? 3 + this.r(3) : 2 + this.r(2);
            int by = y0 + (int)(height * (0.55 + this.d() * 0.3));
            double bx = x + w * 0.5;
            double bz = z + w * 0.5;
            int ex = x;
            int ez = z;
            int ey = by;
            Direction.Axis axis = Math.abs(Math.cos(angle)) > Math.abs(Math.sin(angle)) ? Direction.Axis.X : Direction.Axis.Z;
            for (int i = 1; i <= len; i++) {
               ex = (int)Math.round(bx + Math.cos(angle) * i);
               ez = (int)Math.round(bz + Math.sin(angle) * i);
               ey = by + i / 2;
               this.set(ex, ey, ez, log.hasProperty(BlockStateProperties.AXIS) ? log.setValue(BlockStateProperties.AXIS, axis) : log);
            }
            this.crown(ex, ey + 1, ez, crownR * 0.6, crownR * 0.4, leaves);
         }
         this.crown(x + w, top, z + w, crownR, crownR * 0.55, leaves);
         this.crown(x + w, top + 2, z + w, crownR * 0.6, crownR * 0.35, leaves);
         if (vines) {
            for (int i = 0; i < (int)(crownR * 6); i++) {
               double angle = this.d() * Math.PI * 2;
               int vx = (int)Math.round(x + w * 0.5 + Math.cos(angle) * (crownR + 0.5));
               int vz = (int)Math.round(z + w * 0.5 + Math.sin(angle) * (crownR + 0.5));
               for (int vy = top + 2; vy > y0; vy--) {
                  if (!this.air(vx, vy, vz)) {
                     break;
                  }
                  Direction toward = null;
                  for (Direction dir : Direction.Plane.HORIZONTAL) {
                     if (this.get(vx + dir.getStepX(), vy, vz + dir.getStepZ()).is(leaves.getBlock())) {
                        toward = dir;
                        break;
                     }
                  }
                  if (toward != null) {
                     this.vine(vx, vy, vz, toward, 2 + this.r(6));
                     break;
                  }
               }
            }
         }
         this.keep(x, z, 2);
      }

      /** An arc of blocks from a to b in a vertical plane, rising to this height above the ends. */
      void arc(double ax, double ay, double az, double bx, double by, double bz, double rise, BlockState state, int thick) {
         int steps = (int)Math.ceil(Math.sqrt((bx - ax) * (bx - ax) + (bz - az) * (bz - az) + (by - ay) * (by - ay)) * 2.0) + 2;
         for (int i = 0; i <= steps; i++) {
            double t = (double)i / steps;
            double x = ax + (bx - ax) * t;
            double z = az + (bz - az) * t;
            double y = ay + (by - ay) * t + Math.sin(t * Math.PI) * rise;
            for (int k = 0; k < thick; k++) {
               this.set((int)Math.round(x), (int)Math.round(y) - k, (int)Math.round(z), state);
            }
         }
      }
   }

   static final BlockState AIR = Blocks.AIR.defaultBlockState();

   static BlockState s(Block block) {
      return block.defaultBlockState();
   }

   static BlockState[] all(Block... blocks) {
      BlockState[] states = new BlockState[blocks.length];
      for (int i = 0; i < blocks.length; i++) {
         states[i] = blocks[i].defaultBlockState();
      }
      return states;
   }

   static BlockState stairs(Block block, Direction facing, boolean top) {
      return block.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, facing).setValue(BlockStateProperties.HALF, top ? Half.TOP : Half.BOTTOM);
   }

   static BlockState slab(Block block, boolean top) {
      return block.defaultBlockState().setValue(BlockStateProperties.SLAB_TYPE, top ? SlabType.TOP : SlabType.BOTTOM);
   }

   static BlockState axis(Block block, Direction.Axis axis) {
      return block.defaultBlockState().setValue(BlockStateProperties.AXIS, axis);
   }

   static BlockState lit(Block block) {
      return block.defaultBlockState().setValue(BlockStateProperties.LIT, true);
   }

   static BlockState leaves(Block block) {
      return block.defaultBlockState().setValue(BlockStateProperties.PERSISTENT, true);
   }

   static BlockState candles(int n) {
      return Blocks.CANDLE.defaultBlockState().setValue(BlockStateProperties.CANDLES, n).setValue(BlockStateProperties.LIT, true);
   }

   static BlockState light(int level) {
      return Blocks.LIGHT.defaultBlockState().setValue(BlockStateProperties.LEVEL, level);
   }

   static BlockState hanging(Block lantern) {
      return lantern.defaultBlockState().setValue(BlockStateProperties.HANGING, true);
   }

   static BlockState facing(Block block, Direction dir) {
      return block.defaultBlockState().setValue(BlockStateProperties.FACING, dir);
   }

   /** A chain from the ceiling down to y, with a lantern hanging under it. */
   static void chandelier(Canvas c, int x, int z, int bottom, Block lantern) {
      int y = bottom + 1;
      while (y < TOP && c.air(x, y, z)) {
         c.set(x, y, z, axis(Blocks.CHAIN, Direction.Axis.Y));
         y++;
      }
      if (y < TOP) {
         c.set(x, bottom, z, hanging(lantern));
      }
   }

   // ================================================================ 1: the undead crypt

   /** A vaulted crypt: a nave of columns and ribbed arches, side aisles of tombs, burial niches, an altar in the north. */
   static void crypt(Canvas c) {
      BlockState bricks = s(Blocks.DEEPSLATE_BRICKS);
      c.bed(s(Blocks.DEEPSLATE));
      int floor = 3;
      for (int x = 0; x <= MAX; x++) {
         for (int z = 0; z <= MAX; z++) {
            c.ground[x][z] = floor;
            c.set(x, 1, z, Blocks.DEEPSLATE);
            c.set(x, 2, z, Blocks.COBBLED_DEEPSLATE);
            double n = c.fbm(x, z, 7, 1);
            BlockState tile = n < 0.32 ? s(Blocks.CRACKED_DEEPSLATE_TILES) : n > 0.7 ? s(Blocks.POLISHED_DEEPSLATE) : s(Blocks.DEEPSLATE_TILES);
            if (Math.abs(x - MID) <= 2) {
               tile = Math.floorMod(z - 2, 7) == 0 ? s(Blocks.CHISELED_DEEPSLATE) : Math.abs(x - MID) == 2 ? s(Blocks.DEEPSLATE_BRICKS) : s(Blocks.POLISHED_DEEPSLATE);
            }
            if (c.fbm(x, z, 5, 2) > 0.72) {
               tile = c.chance(0.5) ? s(Blocks.SOUL_SOIL) : s(Blocks.MOSSY_COBBLESTONE);
            }
            c.set(x, floor, z, tile);
         }
      }
      // the vault: a tall nave and two lower aisles, everything above solid
      for (int x = 0; x <= MAX; x++) {
         int dx = Math.abs(x - MID);
         int ceil;
         if (dx <= 10) {
            ceil = 13 + (int)Math.round(6 * Math.sqrt(Math.max(0, 1 - (dx / 11.0) * (dx / 11.0))));
         } else {
            double t = Math.abs(x - (x < MID ? 11.5 : 52.5));
            ceil = 10 + (int)Math.round(3 * Math.sqrt(Math.max(0, 1 - (t / 10.0) * (t / 10.0))));
         }
         for (int z = 0; z <= MAX; z++) {
            int ribs = Math.floorMod(z - 9, 7) == 0 && z >= 9 && z <= 51 ? 1 : 0;
            for (int y = ceil - ribs; y <= TOP; y++) {
               BlockState vault = y == ceil - ribs ? (ribs == 1 ? s(Blocks.POLISHED_DEEPSLATE) : c.hash(x, z + y, 3) < 0.25 ? s(Blocks.CRACKED_DEEPSLATE_BRICKS) : bricks)
                  : s(Blocks.DEEPSLATE);
               c.set(x, y, z, vault);
            }
         }
      }
      // outer walls, three thick, with burial niches
      for (int x = 0; x <= MAX; x++) {
         for (int z = 0; z <= MAX; z++) {
            if (x <= 2 || z <= 2 || x >= MAX - 2 || z >= MAX - 2) {
               for (int y = 1; y <= TOP; y++) {
                  c.set(x, y, z, y <= floor ? s(Blocks.DEEPSLATE) : c.hash(x, z * 3 + y, 4) < 0.2 ? s(Blocks.CRACKED_DEEPSLATE_BRICKS) : bricks);
               }
            }
         }
      }
      for (int z = 6; z <= 58; z += 4) {
         for (int side : new int[] {0, 1}) {
            int wx = side == 0 ? 2 : MAX - 2;
            int inner = side == 0 ? 1 : MAX - 1;
            for (int level : new int[] {5, 8}) {
               for (int dz = 0; dz <= 1; dz++) {
                  c.set(wx, level, z + dz, AIR);
                  c.set(inner, level, z + dz, AIR);
               }
               BlockState lid = slab(Blocks.DEEPSLATE_TILE_SLAB, true);
               c.set(wx, level + 1, z, lid);
               c.set(wx, level + 1, z + 1, lid);
               double roll = c.d();
               c.set(inner, level, z, roll < 0.4 ? axis(Blocks.BONE_BLOCK, Direction.Axis.Z) : roll < 0.6 ? candles(1 + c.r(3)) : roll < 0.8
                  ? Blocks.SKELETON_SKULL.defaultBlockState().setValue(BlockStateProperties.ROTATION_16, side == 0 ? 12 : 4) : s(Blocks.COBWEB));
               if (c.chance(0.5)) {
                  c.set(inner, level, z + 1, axis(Blocks.BONE_BLOCK, Direction.Axis.Z));
               }
            }
         }
      }
      // columns between the nave and the aisles, with plinths and capitals
      for (int z = 9; z <= 51; z += 7) {
         for (int cx : new int[] {21, 43}) {
            c.fill(cx - 2, floor + 1, z - 2, cx + 2, floor + 1, z + 2, s(Blocks.POLISHED_DEEPSLATE));
            for (int y = floor + 2; y < TOP; y++) {
               if (!c.air(cx, y, z) && y > floor + 4) {
                  break;
               }
               c.fill(cx - 1, y, z - 1, cx + 1, y, z + 1, y % 4 == 0 ? s(Blocks.DEEPSLATE_TILES) : bricks);
            }
            for (Direction dir : Direction.Plane.HORIZONTAL) {
               c.set(cx + dir.getStepX() * 2, floor + 2, z + dir.getStepZ() * 2, stairs(Blocks.POLISHED_DEEPSLATE_STAIRS, dir.getOpposite(), false));
            }
            c.set(cx, 9, z + 2, Blocks.SOUL_LANTERN.defaultBlockState());
            c.set(cx, 8, z + 2, s(Blocks.CHISELED_DEEPSLATE));
            c.set(cx, 9, z - 2, Blocks.SOUL_LANTERN.defaultBlockState());
            c.set(cx, 8, z - 2, s(Blocks.CHISELED_DEEPSLATE));
         }
      }
      // chandeliers down the nave and the aisles
      for (int z = 12; z <= 50; z += 7) {
         chandelier(c, MID, z + 1, 11, Blocks.SOUL_LANTERN);
         chandelier(c, 11, z + 1, 8, Blocks.SOUL_LANTERN);
         chandelier(c, 53, z + 1, 8, Blocks.SOUL_LANTERN);
      }
      c.keep(MID, ENTRY_Z, 5);
      // tombs in the aisles, some broken open
      for (int z = 12; z <= 48; z += 7) {
         for (int tx : new int[] {8, 51}) {
            if (c.chance(0.15)) {
               continue;
            }
            boolean open = c.chance(0.35);
            c.fill(tx, floor + 1, z, tx + 5, floor + 1, z + 2, s(Blocks.POLISHED_DEEPSLATE));
            c.set(tx, floor + 1, z + 1, s(Blocks.CHISELED_DEEPSLATE));
            c.set(tx + 5, floor + 1, z + 1, s(Blocks.CHISELED_DEEPSLATE));
            if (open) {
               c.fill(tx + 1, floor + 1, z + 1, tx + 4, floor + 1, z + 1, axis(Blocks.BONE_BLOCK, Direction.Axis.X));
               c.set(tx + 1 + c.r(4), floor + 2, z + 1, Blocks.SKELETON_SKULL.defaultBlockState().setValue(BlockStateProperties.ROTATION_16, c.r(16)));
               c.set(tx + 2, floor + 1, z - 1, slab(Blocks.DEEPSLATE_TILE_SLAB, false));
               c.set(tx + 3, floor + 1, z - 1, slab(Blocks.DEEPSLATE_TILE_SLAB, false));
            } else {
               c.fill(tx, floor + 2, z, tx + 5, floor + 2, z + 2, slab(Blocks.DEEPSLATE_TILE_SLAB, false));
               c.set(tx + 1, floor + 2, z + 1, slab(Blocks.POLISHED_DEEPSLATE_SLAB, false));
               if (c.chance(0.7)) {
                  c.set(tx + 5, floor + 3, z, candles(1 + c.r(4)));
               }
            }
         }
      }
      // the altar in the north
      c.fill(22, floor + 1, 4, 42, floor + 1, 14, s(Blocks.POLISHED_DEEPSLATE));
      for (int x = 22; x <= 42; x++) {
         c.set(x, floor + 1, 15, stairs(Blocks.POLISHED_DEEPSLATE_STAIRS, Direction.NORTH, false));
      }
      c.fill(25, floor + 2, 4, 39, floor + 2, 11, s(Blocks.DEEPSLATE_TILES));
      for (int x = 25; x <= 39; x++) {
         c.set(x, floor + 2, 12, stairs(Blocks.DEEPSLATE_TILE_STAIRS, Direction.NORTH, false));
      }
      c.fill(28, floor + 3, 4, 36, floor + 3, 8, s(Blocks.POLISHED_BLACKSTONE_BRICKS));
      for (int x = 28; x <= 36; x++) {
         c.set(x, floor + 3, 9, stairs(Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS, Direction.NORTH, false));
      }
      c.fill(30, floor + 4, 5, 34, floor + 4, 6, s(Blocks.CHISELED_POLISHED_BLACKSTONE));
      c.fill(30, floor + 5, 5, 34, floor + 5, 6, slab(Blocks.POLISHED_BLACKSTONE_SLAB, false));
      c.set(32, floor + 6, 5, Blocks.SKELETON_SKULL.defaultBlockState().setValue(BlockStateProperties.ROTATION_16, 0));
      for (int[] p : new int[][] {{26, 5}, {38, 5}, {26, 10}, {38, 10}}) {
         c.set(p[0], floor + 3, p[1], s(Blocks.POLISHED_BLACKSTONE_BRICKS));
         c.set(p[0], floor + 4, p[1], lit(Blocks.SOUL_CAMPFIRE));
      }
      for (int x = 27; x <= 37; x += 2) {
         c.soft(x, floor + 4, 4, candles(1 + c.r(4)));
      }
      // ossuary pits in the nave, open to soul fire below
      for (int[] pit : new int[][] {{MID, 26}, {MID, 40}}) {
         for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
               int x = pit[0] + dx;
               int z = pit[1] + dz;
               c.set(x, floor, z, AIR);
               c.set(x, 2, z, AIR);
               c.set(x, 1, z, s(Blocks.SOUL_SOIL));
               if (c.chance(0.5)) {
                  c.set(x, 2, z, axis(Blocks.BONE_BLOCK, c.chance(0.5) ? Direction.Axis.X : Direction.Axis.Z));
               } else {
                  c.set(x, 2, z, s(Blocks.SOUL_FIRE));
               }
               c.ground[x][z] = 2;
            }
         }
         for (int dx = -3; dx <= 3; dx++) {
            for (int dz : new int[] {-2, 2}) {
               c.set(pit[0] + dx, floor + 1, pit[1] + dz, s(Blocks.DEEPSLATE_BRICK_WALL));
            }
         }
         for (int dz = -1; dz <= 1; dz++) {
            c.set(pit[0] - 3, floor + 1, pit[1] + dz, s(Blocks.DEEPSLATE_BRICK_WALL));
            c.set(pit[0] + 3, floor + 1, pit[1] + dz, s(Blocks.DEEPSLATE_BRICK_WALL));
         }
         c.set(pit[0] - 3, floor + 2, pit[1] - 2, candles(3));
         c.set(pit[0] + 3, floor + 2, pit[1] + 2, candles(2));
      }
      // rubble, webs and bones
      for (int i = 0; i < 90; i++) {
         int x = 4 + c.r(57);
         int z = 4 + c.r(57);
         if (!c.free(x, z, 0) && c.r(3) > 0) {
            continue;
         }
         if (c.air(x, floor + 1, z) && c.get(x, floor, z).canOcclude()) {
            double roll = c.d();
            c.set(x, floor + 1, z, roll < 0.35 ? slab(Blocks.COBBLED_DEEPSLATE_SLAB, false) : roll < 0.55 ? s(Blocks.COBBLED_DEEPSLATE)
               : roll < 0.7 ? axis(Blocks.BONE_BLOCK, c.chance(0.5) ? Direction.Axis.X : Direction.Axis.Z) : roll < 0.85 ? candles(1 + c.r(2))
               : stairs(Blocks.COBBLED_DEEPSLATE_STAIRS, Direction.Plane.HORIZONTAL.getRandomDirection(net.minecraft.util.RandomSource.create(c.rand.nextLong())), false));
         }
      }
      for (int i = 0; i < 160; i++) {
         int x = 3 + c.r(59);
         int z = 3 + c.r(59);
         for (int y = TOP - 1; y > floor + 3; y--) {
            if (c.air(x, y, z) && !c.air(x, y + 1, z)) {
               if (c.chance(0.35) || x < 21 || x > 43) {
                  c.set(x, y, z, s(Blocks.COBWEB));
               }
               break;
            }
         }
      }
      // a faint light everywhere, so the vault reads in the dark
      for (int x = 6; x <= 58; x += 9) {
         for (int z = 6; z <= 58; z += 9) {
            c.soft(x, floor + 3, z, light(11));
         }
      }
      c.entry(MID, ENTRY_Z);
      for (int[] p : new int[][] {{MID, 20}, {MID, 33}, {MID, 46}, {27, 14}, {37, 14}, {12, 18}, {12, 32}, {12, 46}, {52, 18}, {52, 32}, {52, 46}, {26, 30}, {38, 36}}) {
         c.spawn(p[0], p[1]);
      }
      c.seal(s(Blocks.DEEPSLATE));
   }

   // ================================================================ 2: the beast jungle

   /** A sunken jungle: hills of moss and grass, a stream with a giant ribcage over it, great trees hung with vines. */
   static void jungle(Canvas c) {
      c.bed(s(Blocks.STONE));
      for (int x = 0; x <= MAX; x++) {
         for (int z = 0; z <= MAX; z++) {
            c.ground[x][z] = 5 + (int)Math.round(c.fbm(x, z, 18, 1) * 5.0);
         }
      }
      // the stream, west to east
      int[] streamZ = new int[SIZE];
      for (int x = 0; x <= MAX; x++) {
         streamZ[x] = (int)Math.round(30 + 7 * Math.sin(x / 9.0) + 3 * Math.sin(x / 4.3 + 1));
         for (int z = 0; z <= MAX; z++) {
            int d = Math.abs(z - streamZ[x]);
            if (d <= 2) {
               c.ground[x][z] = 2;
            } else if (d <= 5) {
               c.ground[x][z] = Math.min(c.ground[x][z], 4 + (d - 3));
            }
         }
      }
      c.solidGround(s(Blocks.STONE), s(Blocks.DIRT), s(Blocks.GRASS_BLOCK));
      for (int x = 0; x <= MAX; x++) {
         for (int z = 0; z <= MAX; z++) {
            int g = c.ground[x][z];
            int d = Math.abs(z - streamZ[x]);
            double n = c.fbm(x, z, 8, 2);
            if (d <= 2) {
               c.set(x, g, z, c.chance(0.5) ? s(Blocks.GRAVEL) : s(Blocks.MUD));
               c.set(x, 3, z, s(Blocks.WATER));
               c.set(x, 4, z, s(Blocks.WATER));
               c.ground[x][z] = 4;
            } else if (d <= 4) {
               c.set(x, g, z, n > 0.5 ? s(Blocks.MUD) : s(Blocks.MOSS_BLOCK));
            } else if (n > 0.62) {
               c.set(x, g, z, s(Blocks.MOSS_BLOCK));
            } else if (n < 0.3) {
               c.set(x, g, z, c.chance(0.6) ? s(Blocks.PODZOL) : s(Blocks.COARSE_DIRT));
            }
         }
      }
      // water stays in its bed: banks of mud where the ground would drop below it
      for (int x = 0; x <= MAX; x++) {
         for (int z = 0; z <= MAX; z++) {
            if (c.get(x, 4, z).is(Blocks.WATER)) {
               for (Direction dir : Direction.Plane.HORIZONTAL) {
                  int nx = x + dir.getStepX();
                  int nz = z + dir.getStepZ();
                  if (Canvas.in(nx, 4, nz) && c.air(nx, 4, nz) && c.ground[nx][nz] < 4) {
                     c.set(nx, 4, nz, s(Blocks.MUD));
                     c.ground[nx][nz] = 4;
                  }
               }
            }
         }
      }
      c.keep(MID, ENTRY_Z, 6);
      c.cliffs(7, all(Blocks.STONE, Blocks.MOSSY_COBBLESTONE, Blocks.ANDESITE, Blocks.STONE, Blocks.TUFF, Blocks.MOSSY_COBBLESTONE, Blocks.COBBLESTONE), 40);
      // moss and grass over the cliff tops, vines down their faces
      for (int x = 0; x <= MAX; x++) {
         for (int z = 0; z <= MAX; z++) {
            int g = c.ground[x][z];
            if (g > 10 && g < TOP - 1 && c.air(x, g + 1, z)) {
               c.set(x, g, z, c.chance(0.6) ? s(Blocks.MOSS_BLOCK) : s(Blocks.GRASS_BLOCK));
            }
         }
      }
      for (int i = 0; i < 260; i++) {
         int x = 2 + c.r(61);
         int z = 2 + c.r(61);
         int y = 6 + c.r(16);
         if (!c.air(x, y, z)) {
            continue;
         }
         for (Direction dir : Direction.Plane.HORIZONTAL) {
            BlockState next = c.get(x + dir.getStepX(), y, z + dir.getStepZ());
            if (next.canOcclude() && !next.is(Blocks.BARRIER)) {
               c.vine(x, y, z, dir, 3 + c.r(9));
               break;
            }
         }
      }
      // the ribcage of something huge, arching over the stream
      int rx = 40;
      for (int k = -3; k <= 3; k++) {
         int x = rx + k * 3;
         int sz = streamZ[Math.clamp(x, 0, MAX)];
         int g1 = c.ground[x][sz - 7];
         int g2 = c.ground[x][sz + 7];
         int rise = 9 - Math.abs(k);
         c.arc(x, g1, sz - 7, x, g1 + rise, sz, 1.5, axis(Blocks.BONE_BLOCK, Direction.Axis.Y), 1);
         c.arc(x, g2, sz + 7, x, g1 + rise, sz, 1.5, axis(Blocks.BONE_BLOCK, Direction.Axis.Y), 1);
      }
      int spineY = c.ground[rx][streamZ[rx]] + 10;
      for (int x = rx - 11; x <= rx + 11; x++) {
         c.set(x, spineY - Math.abs(x - rx) / 4, streamZ[Math.clamp(x, 0, MAX)], axis(Blocks.BONE_BLOCK, Direction.Axis.X));
      }
      c.keep(rx, streamZ[rx], 9);
      // the great trees
      int[][] giants = {{12, 12}, {50, 10}, {10, 48}, {52, 50}, {24, 40}, {22, 16}};
      for (int[] t : giants) {
         if (c.free(t[0], t[1], 3) || t[0] < 15 || t[0] > 48) {
            c.tree(t[0], t[1], 13 + c.r(5), axis(Blocks.JUNGLE_LOG, Direction.Axis.Y), leaves(Blocks.JUNGLE_LEAVES), true, 5.0 + c.d(), true);
         }
      }
      for (int i = 0; i < 26; i++) {
         int x = 6 + c.r(53);
         int z = 6 + c.r(53);
         if (c.free(x, z, 3) && Math.abs(z - streamZ[x]) > 4 && c.get(x, c.ground[x][z], z).blocksMotion()) {
            boolean oak = c.chance(0.3);
            c.tree(x, z, 5 + c.r(4), axis(oak ? Blocks.OAK_LOG : Blocks.JUNGLE_LOG, Direction.Axis.Y), leaves(oak ? Blocks.OAK_LEAVES : Blocks.JUNGLE_LEAVES), false,
               2.5 + c.d(), c.chance(0.6));
         }
      }
      // mossy boulders
      for (int i = 0; i < 10; i++) {
         int x = 8 + c.r(49);
         int z = 8 + c.r(49);
         if (c.free(x, z, 2)) {
            c.blob(x, c.ground[x][z] + 1, z, 1.6 + c.d(), 1.3, all(Blocks.MOSSY_COBBLESTONE, Blocks.STONE, Blocks.MOSSY_COBBLESTONE, Blocks.ANDESITE), false);
            c.keep(x, z, 2);
         }
      }
      // undergrowth: bushes, ferns, grass, bamboo
      for (int x = 3; x <= MAX - 3; x++) {
         for (int z = 3; z <= MAX - 3; z++) {
            if (Math.abs(x - MID) <= 2 && z >= ENTRY_Z - 2) {
               continue;
            }
            double roll = c.d();
            double lush = c.fbm(x, z, 6, 9);
            if (roll < 0.06 + lush * 0.06) {
               c.plant(x, z, s(Blocks.FERN));
            } else if (roll < 0.2 + lush * 0.15) {
               c.plant(x, z, s(Blocks.SHORT_GRASS));
            } else if (roll < 0.24 + lush * 0.06) {
               c.tall(x, z, Blocks.LARGE_FERN);
            } else if (roll < 0.27) {
               c.tall(x, z, Blocks.TALL_GRASS);
            } else if (roll < 0.285 && c.free(x, z, 1)) {
               int g = c.ground[x][z];
               if (Canvas.isSoil(c.get(x, g, z))) {
                  c.crown(x, g + 1, z, 1.6, 1.1, leaves(c.chance(0.5) ? Blocks.JUNGLE_LEAVES : Blocks.OAK_LEAVES));
               }
            }
         }
      }
      for (int i = 0; i < 6; i++) {
         int bx = 8 + c.r(49);
         int bz = 8 + c.r(49);
         if (!c.free(bx, bz, 2)) {
            continue;
         }
         for (int k = 0; k < 9; k++) {
            int x = bx + c.r(5) - 2;
            int z = bz + c.r(5) - 2;
            int g = c.ground[x][z];
            if (!Canvas.isSoil(c.get(x, g, z)) && !c.get(x, g, z).is(Blocks.GRASS_BLOCK)) {
               continue;
            }
            int hgt = 4 + c.r(7);
            for (int y = 1; y <= hgt && c.air(x, g + y, z); y++) {
               c.set(x, g + y, z, Blocks.BAMBOO.defaultBlockState().setValue(BlockStateProperties.BAMBOO_LEAVES,
                  y >= hgt - 1 ? net.minecraft.world.level.block.state.properties.BambooLeaves.LARGE
                     : y == hgt - 2 ? net.minecraft.world.level.block.state.properties.BambooLeaves.SMALL : net.minecraft.world.level.block.state.properties.BambooLeaves.NONE)
                  .setValue(BlockStateProperties.AGE_1, 1));
            }
         }
      }
      // lily pads on the stream
      for (int x = 0; x <= MAX; x++) {
         int z = streamZ[x] + c.r(5) - 2;
         if (Canvas.in(x, 5, z) && c.get(x, 4, z).is(Blocks.WATER) && c.air(x, 5, z) && c.chance(0.25)) {
            c.set(x, 5, z, s(Blocks.LILY_PAD));
         }
      }
      c.entry(MID, ENTRY_Z);
      for (int[] p : new int[][] {{MID, 14}, {20, 22}, {44, 20}, {14, 34}, {50, 36}, {28, 46}, {40, 46}, {MID, 22}, {18, 12}, {46, 14}}) {
         c.spawn(p[0], p[1]);
      }
      c.seal(s(Blocks.BARRIER));
   }

   // ================================================================ 3: the construct forge

   /** A forge hall: a crucible of lava at its heart, glowing channels under grates, gears, catwalks and copper lamps. */
   static void forge(Canvas c) {
      int floor = 3;
      c.bed(s(Blocks.POLISHED_BLACKSTONE));
      int ceiling = 20;
      for (int x = 0; x <= MAX; x++) {
         for (int z = 0; z <= MAX; z++) {
            c.ground[x][z] = floor;
            c.set(x, 1, z, Blocks.BLACKSTONE);
            c.set(x, 2, z, Blocks.BLACKSTONE);
            boolean lane = Math.floorMod(x - MID, 8) == 0 || Math.floorMod(z - 30, 8) == 0;
            BlockState tile = lane ? s(Blocks.WAXED_OXIDIZED_CUT_COPPER) : (x + z) % 2 == 0 ? s(Blocks.POLISHED_TUFF) : s(Blocks.TUFF_BRICKS);
            if (!lane && c.fbm(x, z, 6, 3) > 0.7) {
               tile = s(Blocks.CHISELED_TUFF);
            }
            c.set(x, floor, z, tile);
            for (int y = ceiling; y <= TOP; y++) {
               c.set(x, y, z, y == ceiling ? s(Blocks.POLISHED_BLACKSTONE_BRICKS) : s(Blocks.BLACKSTONE));
            }
         }
      }
      // walls: tuff below, blackstone above, copper pilasters and lit windows
      for (int x = 0; x <= MAX; x++) {
         for (int z = 0; z <= MAX; z++) {
            int d = Math.min(Math.min(x, z), Math.min(MAX - x, MAX - z));
            if (d > 2) {
               continue;
            }
            for (int y = 1; y <= TOP; y++) {
               boolean pilaster = Math.floorMod(x + z, 8) == 0;
               c.set(x, y, z, d == 2 && pilaster ? s(Blocks.CHISELED_TUFF_BRICKS) : y <= 9 ? s(Blocks.TUFF_BRICKS) : y == 10 ? s(Blocks.WAXED_EXPOSED_CUT_COPPER)
                  : s(Blocks.POLISHED_BLACKSTONE_BRICKS));
            }
         }
      }
      for (int k = 6; k <= 58; k += 8) {
         for (int y = 13; y <= 16; y++) {
            for (int dk = 0; dk <= 1; dk++) {
               c.set(2, y, k + dk, s(Blocks.WAXED_OXIDIZED_COPPER_GRATE));
               c.set(1, y, k + dk, lit(Blocks.WAXED_EXPOSED_COPPER_BULB));
               c.set(MAX - 2, y, k + dk, s(Blocks.WAXED_OXIDIZED_COPPER_GRATE));
               c.set(MAX - 1, y, k + dk, lit(Blocks.WAXED_EXPOSED_COPPER_BULB));
               c.set(k + dk, y, 2, s(Blocks.WAXED_OXIDIZED_COPPER_GRATE));
               c.set(k + dk, y, 1, lit(Blocks.WAXED_EXPOSED_COPPER_BULB));
            }
         }
      }
      // roof beams, chains and lamps
      for (int z = 6; z <= 58; z += 8) {
         for (int x = 3; x <= MAX - 3; x++) {
            c.set(x, ceiling - 1, z, axis(Blocks.STRIPPED_DARK_OAK_LOG, Direction.Axis.X));
         }
      }
      for (int x = 8; x <= 56; x += 8) {
         for (int z = 10; z <= 54; z += 8) {
            if (Math.abs(x - MID) <= 8 && Math.abs(z - 30) <= 8) {
               continue;
            }
            chandelier(c, x, z, 13 + c.r(3), Blocks.LANTERN);
         }
      }
      // pillars with copper bands and lamps
      for (int px : new int[] {14, 50}) {
         for (int pz : new int[] {12, 26, 40, 52}) {
            for (int y = floor + 1; y < ceiling - 1; y++) {
               c.fill(px - 1, y, pz - 1, px + 1, y, pz + 1, y % 5 == 0 ? s(Blocks.WAXED_WEATHERED_CUT_COPPER) : s(Blocks.TUFF_BRICKS));
            }
            for (Direction dir : Direction.Plane.HORIZONTAL) {
               c.set(px + dir.getStepX() * 2, floor + 1, pz + dir.getStepZ() * 2, stairs(Blocks.TUFF_BRICK_STAIRS, dir.getOpposite(), false));
               c.set(px + dir.getStepX() * 1, 9, pz + dir.getStepZ() * 1, lit(Blocks.WAXED_COPPER_BULB));
            }
            c.keep(px, pz, 2);
         }
      }
      // the crucible at the heart: a lava pool under grates, a copper cauldron of lava and a hood above
      int cx = MID;
      int cz = 30;
      for (int dx = -7; dx <= 7; dx++) {
         for (int dz = -7; dz <= 7; dz++) {
            double r = Math.sqrt(dx * dx + dz * dz);
            int x = cx + dx;
            int z = cz + dz;
            if (r <= 5.2) {
               c.set(x, 1, z, s(Blocks.MAGMA_BLOCK));
               c.set(x, 2, z, s(Blocks.LAVA));
               c.set(x, floor, z, s(Blocks.WAXED_COPPER_GRATE));
            } else if (r <= 6.6) {
               c.set(x, floor + 1, z, s(Blocks.POLISHED_BLACKSTONE_BRICKS));
               c.set(x, floor + 2, z, slab(Blocks.POLISHED_BLACKSTONE_BRICK_SLAB, false));
            }
         }
      }
      for (Direction dir : Direction.Plane.HORIZONTAL) {
         for (int k = -1; k <= 1; k++) {
            int x = cx + dir.getStepX() * 6 + (dir.getAxis() == Direction.Axis.Z ? k : 0);
            int z = cz + dir.getStepZ() * 6 + (dir.getAxis() == Direction.Axis.X ? k : 0);
            int x2 = cx + dir.getStepX() * 7 + (dir.getAxis() == Direction.Axis.Z ? k : 0);
            int z2 = cz + dir.getStepZ() * 7 + (dir.getAxis() == Direction.Axis.X ? k : 0);
            c.set(x, floor + 1, z, stairs(Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS, dir.getOpposite(), false));
            c.set(x, floor + 2, z, AIR);
            c.set(x2, floor + 1, z2, AIR);
            c.set(x2, floor + 2, z2, AIR);
            c.set(x2, floor + 1, z2, AIR);
         }
      }
      for (int dx = -3; dx <= 3; dx++) {
         for (int dz = -3; dz <= 3; dz++) {
            double r = Math.sqrt(dx * dx + dz * dz);
            for (int y = floor + 1; y <= floor + 4; y++) {
               if (r <= 3.3 && r > 2.2) {
                  c.set(cx + dx, y, cz + dz, y == floor + 4 ? s(Blocks.WAXED_CUT_COPPER) : s(Blocks.WAXED_WEATHERED_COPPER));
               } else if (r <= 2.2) {
                  c.set(cx + dx, y, cz + dz, y == floor + 4 ? s(Blocks.LAVA) : s(Blocks.POLISHED_BLACKSTONE));
               }
            }
         }
      }
      // the hood: a funnel from the ceiling down over the crucible
      for (int y = 11; y < ceiling; y++) {
         double r = 2.5 + (y - 11) * 0.55;
         for (int dx = -7; dx <= 7; dx++) {
            for (int dz = -7; dz <= 7; dz++) {
               double d = Math.sqrt(dx * dx + dz * dz);
               if (d <= r && d > r - 1.2) {
                  c.set(cx + dx, y, cz + dz, y == 11 ? s(Blocks.WAXED_EXPOSED_CUT_COPPER) : s(Blocks.POLISHED_BLACKSTONE_BRICKS));
               }
            }
         }
      }
      for (int[] p : new int[][] {{-3, 0}, {3, 0}, {0, -3}, {0, 3}}) {
         for (int y = 9; y <= 10; y++) {
            c.set(cx + p[0], y, cz + p[1], axis(Blocks.CHAIN, Direction.Axis.Y));
         }
      }
      c.keep(cx, cz, 8);
      // glowing channels from the crucible to the walls, under grates
      for (int x = 3; x <= MAX - 3; x++) {
         if (Math.abs(x - cx) <= 7) {
            continue;
         }
         for (int dz = -1; dz <= 1; dz += 2) {
            c.set(x, 1, cz + dz, s(Blocks.MAGMA_BLOCK));
            c.set(x, 2, cz + dz, s(Blocks.LAVA));
            c.set(x, floor, cz + dz, s(Blocks.WAXED_COPPER_GRATE));
         }
      }
      for (int z = 3; z <= MAX - 3; z++) {
         if (Math.abs(z - cz) <= 7) {
            continue;
         }
         c.set(cx, 1, z, s(Blocks.MAGMA_BLOCK));
         c.set(cx, 2, z, s(Blocks.LAVA));
         c.set(cx, floor, z, s(Blocks.WAXED_COPPER_GRATE));
      }
      // gears on the east and west walls
      for (int side : new int[] {3, MAX - 3}) {
         for (int[] g : new int[][] {{16, 14, 5}, {44, 13, 4}}) {
            int gz = g[0];
            int gy = g[1];
            int r = g[2];
            for (int dy = -r - 1; dy <= r + 1; dy++) {
               for (int dz = -r - 1; dz <= r + 1; dz++) {
                  double d = Math.sqrt(dy * dy + dz * dz);
                  double angle = Math.atan2(dy, dz);
                  boolean tooth = d > r && d <= r + 1.1 && Math.floorMod((int)Math.round(angle / (Math.PI / 6)), 2) == 0;
                  if (d <= r && d > r - 1.3 || tooth) {
                     c.set(side, gy + dy, gz + dz, s(Blocks.WAXED_EXPOSED_CUT_COPPER));
                  } else if (d <= 1.0) {
                     c.set(side, gy + dy, gz + dz, lit(Blocks.WAXED_COPPER_BULB));
                  } else if (d < r - 1.3 && (Math.abs(dy) == 0 || Math.abs(dz) == 0)) {
                     c.set(side, gy + dy, gz + dz, s(Blocks.WAXED_CUT_COPPER));
                  }
               }
            }
         }
      }
      // a catwalk round the hall at y 10, rails at its inner edge, stairs up in two corners
      for (int x = 3; x <= MAX - 3; x++) {
         for (int z = 3; z <= MAX - 3; z++) {
            int d = Math.min(Math.min(x, z), Math.min(MAX - x, MAX - z));
            if (d == 3 || d == 4 || d == 5) {
               if (c.air(x, 10, z) || d == 3) {
                  c.set(x, 10, z, slab(Blocks.WAXED_CUT_COPPER_SLAB, true));
               }
               if (d == 5) {
                  c.set(x, 11, z, s(Blocks.IRON_BARS));
               }
            }
         }
      }
      for (int i = 0; i < 7; i++) {
         c.set(6, floor + 1 + i, 50 - i, stairs(Blocks.WAXED_CUT_COPPER_STAIRS, Direction.NORTH, false));
         c.set(7, floor + 1 + i, 50 - i, stairs(Blocks.WAXED_CUT_COPPER_STAIRS, Direction.NORTH, false));
         c.set(MAX - 6, floor + 1 + i, 14 + i, stairs(Blocks.WAXED_CUT_COPPER_STAIRS, Direction.SOUTH, false));
         c.set(MAX - 7, floor + 1 + i, 14 + i, stairs(Blocks.WAXED_CUT_COPPER_STAIRS, Direction.SOUTH, false));
      }
      for (int z = 43; z <= 50; z++) {
         c.set(5, 11, z, AIR);
      }
      for (int z = 14; z <= 21; z++) {
         c.set(MAX - 5, 11, z, AIR);
      }
      // presses: copper heads on chains over smithing benches, along the north wall
      for (int x = 10; x <= 54; x += 11) {
         if (Math.abs(x - MID) < 4) {
            continue;
         }
         c.fill(x - 1, floor + 1, 6, x + 1, floor + 1, 8, s(Blocks.POLISHED_BLACKSTONE));
         c.set(x, floor + 2, 7, s(Blocks.SMITHING_TABLE));
         c.set(x - 1, floor + 2, 7, Blocks.GRINDSTONE.defaultBlockState().setValue(BlockStateProperties.ATTACH_FACE,
            net.minecraft.world.level.block.state.properties.AttachFace.FLOOR));
         c.fill(x - 2, floor + 1, 5, x - 2, floor + 8, 5, s(Blocks.POLISHED_BLACKSTONE_BRICK_WALL));
         c.fill(x + 2, floor + 1, 5, x + 2, floor + 8, 5, s(Blocks.POLISHED_BLACKSTONE_BRICK_WALL));
         c.fill(x - 2, floor + 9, 5, x + 2, floor + 9, 5, s(Blocks.POLISHED_BLACKSTONE_BRICKS));
         c.fill(x, floor + 6, 7, x, floor + 8, 7, axis(Blocks.CHAIN, Direction.Axis.Y));
         c.set(x, floor + 9, 7, s(Blocks.POLISHED_BLACKSTONE_BRICKS));
         c.fill(x, floor + 9, 6, x, floor + 9, 6, s(Blocks.POLISHED_BLACKSTONE_BRICKS));
         c.fill(x - 1, floor + 4, 6, x + 1, floor + 5, 8, s(Blocks.WAXED_WEATHERED_COPPER));
      }
      // stores: barrels, blast furnaces, cauldrons of lava along the south wall and in the corners
      for (int i = 0; i < 40; i++) {
         int x = 5 + c.r(55);
         int z = 5 + c.r(55);
         if (!c.free(x, z, 1) || !c.air(x, floor + 1, z) || Math.abs(z - 30) <= 1 || x == MID) {
            continue;
         }
         double roll = c.d();
         if (roll < 0.45) {
            c.set(x, floor + 1, z, facing(Blocks.BARREL, Direction.UP));
            if (c.chance(0.5)) {
               c.set(x, floor + 2, z, facing(Blocks.BARREL, Direction.Plane.HORIZONTAL.getRandomDirection(net.minecraft.util.RandomSource.create(c.rand.nextLong()))));
            }
         } else if (roll < 0.6) {
            c.set(x, floor + 1, z, s(Blocks.LAVA_CAULDRON));
         } else if (roll < 0.75) {
            c.set(x, floor + 1, z, Blocks.BLAST_FURNACE.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH));
         } else if (roll < 0.85) {
            c.set(x, floor + 1, z, s(Blocks.WAXED_COPPER_BLOCK));
         } else {
            c.set(x, floor + 1, z, s(Blocks.CHAIN));
            c.set(x, floor + 1, z, axis(Blocks.CHAIN, Direction.Axis.X));
         }
         c.keep(x, z, 1);
      }
      c.entry(MID, ENTRY_Z);
      for (int[] p : new int[][] {{MID, 14}, {20, 18}, {44, 18}, {22, 40}, {42, 40}, {10, 30}, {54, 30}, {MID, 44}, {24, 30}, {40, 30}, {20, 50}, {44, 50}}) {
         c.spawn(p[0], p[1]);
      }
      c.seal(s(Blocks.BLACKSTONE));
   }

   // ================================================================ 4: the drake roost

   /** High rock country: terraced mesas with nests, needles of stone, a wind-cut arch, scorch and old bones. */
   static void roost(Canvas c) {
      c.bed(s(Blocks.DEEPSLATE));
      int[][] mesas = {{18, 20, 15, 9}, {46, 16, 12, 8}, {44, 42, 17, 7}, {16, 44, 11, 6}};
      for (int x = 0; x <= MAX; x++) {
         for (int z = 0; z <= MAX; z++) {
            double h = 5 + c.fbm(x, z, 14, 1) * 3.0;
            for (int[] m : mesas) {
               double d = Math.sqrt((x - m[0]) * (x - m[0]) + (z - m[1]) * (z - m[1])) - m[3] * (0.8 + c.noise(x, z, 5, 5) * 0.4);
               // gentle terraces on the south and east, steep faces on the north and west
               boolean steep = (z < m[1] && x < m[0] + 2);
               double slope = steep ? 1.4 : 0.5;
               h = Math.max(h, m[2] - Math.max(0, d) * slope);
            }
            c.ground[x][z] = (int)Math.round(h);
         }
      }
      c.keep(MID, ENTRY_Z, 6);
      for (int x = 0; x <= MAX; x++) {
         for (int z = 0; z <= MAX; z++) {
            int g = c.ground[x][z];
            for (int y = 1; y <= g; y++) {
               double band = (y + c.noise(x, z, 9, 2) * 3) / 2.0;
               BlockState rock = switch (Math.floorMod((int)band, 7)) {
                  case 0 -> s(Blocks.STONE);
                  case 1 -> s(Blocks.ANDESITE);
                  case 2 -> s(Blocks.TUFF);
                  case 3 -> s(Blocks.STONE);
                  case 4 -> s(Blocks.GRANITE);
                  case 5 -> s(Blocks.CALCITE);
                  default -> s(Blocks.ANDESITE);
               };
               c.set(x, y, z, rock);
            }
            double n = c.fbm(x, z, 13, 3);
            BlockState top = n < 0.3 ? s(Blocks.GRAVEL) : n < 0.5 ? s(Blocks.COARSE_DIRT) : n < 0.75 ? s(Blocks.STONE) : s(Blocks.GRASS_BLOCK);
            if (c.fbm(x, z, 4, 4) > 0.74) {
               top = c.chance(0.6) ? s(Blocks.BLACKSTONE) : s(Blocks.BASALT);
            }
            c.set(x, g, z, top);
         }
      }
      c.cliffs(7, all(Blocks.STONE, Blocks.GRANITE, Blocks.ANDESITE, Blocks.TUFF, Blocks.CALCITE, Blocks.STONE, Blocks.DRIPSTONE_BLOCK, Blocks.GRANITE), 50);
      // needles of rock
      int[][] needles = {{31, 30, 20}, {8, 30, 22}, {56, 28, 21}, {30, 8, 23}};
      for (int[] n : needles) {
         int g = c.ground[n[0]][n[1]];
         c.cone(n[0], g, n[1], 2.8, TOP - 1 - g, 1, all(Blocks.STONE, Blocks.GRANITE, Blocks.ANDESITE, Blocks.TUFF, Blocks.DRIPSTONE_BLOCK), s(Blocks.CALCITE));
         c.keep(n[0], n[1], 4);
      }
      // a wind-cut arch from the central needle to the first mesa
      c.arc(31, 13, 30, 18, 15, 20, 3.0, s(Blocks.STONE), 2);
      c.arc(30, 13, 30, 17, 15, 21, 3.0, s(Blocks.ANDESITE), 2);
      // nests on the mesas: rings of laid logs round hay and bone
      for (int[] m : mesas) {
         int nx = m[0];
         int nz = m[1];
         int g = c.ground[nx][nz];
         for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
               double d = Math.sqrt(dx * dx + dz * dz);
               int x = nx + dx;
               int z = nz + dz;
               if (d > 2.4 && d <= 3.5) {
                  c.set(x, c.ground[x][z] + 1, z, axis(c.chance(0.5) ? Blocks.STRIPPED_SPRUCE_LOG : Blocks.SPRUCE_LOG, Math.abs(dx) > Math.abs(dz) ? Direction.Axis.Z : Direction.Axis.X));
                  if (c.chance(0.4)) {
                     c.set(x, c.ground[x][z] + 2, z, axis(Blocks.STRIPPED_DARK_OAK_LOG, Math.abs(dx) > Math.abs(dz) ? Direction.Axis.Z : Direction.Axis.X));
                  }
               } else if (d <= 2.4) {
                  c.set(x, c.ground[x][z], z, c.chance(0.6) ? s(Blocks.HAY_BLOCK) : s(Blocks.COARSE_DIRT));
                  if (c.chance(0.2)) {
                     c.set(x, c.ground[x][z] + 1, z, axis(Blocks.BONE_BLOCK, c.chance(0.5) ? Direction.Axis.X : Direction.Axis.Z));
                  }
               }
            }
         }
         c.set(nx, g + 1, nz, axis(Blocks.BONE_BLOCK, Direction.Axis.Y));
         c.keep(nx, nz, 4);
      }
      // the bones of a great drake on the open ground
      int bx = 30;
      int bz = 46;
      for (int i = -9; i <= 9; i++) {
         int x = bx + i;
         int z = bz + (int)Math.round(Math.sin(i / 4.0) * 2);
         int g = c.ground[x][z];
         c.set(x, g + 1, z, axis(Blocks.BONE_BLOCK, Direction.Axis.X));
         if (i > -6 && i < 4 && Math.floorMod(i, 2) == 0) {
            int rise = 4 - Math.abs(i + 1) / 3;
            c.arc(x, g + 1, z - 4, x, g + 1 + rise, z, 0.6, axis(Blocks.BONE_BLOCK, Direction.Axis.Y), 1);
            c.arc(x, g + 1, z + 4, x, g + 1 + rise, z, 0.6, axis(Blocks.BONE_BLOCK, Direction.Axis.Y), 1);
         }
      }
      c.blob(bx + 11, c.ground[bx + 11][bz] + 2, bz, 1.8, 1.4, all(Blocks.BONE_BLOCK), false);
      c.set(bx + 13, c.ground[bx + 13][bz] + 2, bz - 1, axis(Blocks.BONE_BLOCK, Direction.Axis.X));
      c.set(bx + 13, c.ground[bx + 13][bz] + 2, bz + 1, axis(Blocks.BONE_BLOCK, Direction.Axis.X));
      // scorch: fire-blackened ground with embers
      for (int i = 0; i < 14; i++) {
         int x = 8 + c.r(49);
         int z = 8 + c.r(49);
         if (!c.free(x, z, 2)) {
            continue;
         }
         for (int k = 0; k < 12; k++) {
            int sx = x + c.r(5) - 2;
            int sz = z + c.r(5) - 2;
            c.set(sx, c.ground[sx][sz], sz, c.chance(0.5) ? s(Blocks.BLACKSTONE) : c.chance(0.5) ? s(Blocks.COAL_BLOCK) : s(Blocks.SMOOTH_BASALT));
         }

      }
      // boulders, dry grass, dead bushes
      for (int i = 0; i < 16; i++) {
         int x = 7 + c.r(51);
         int z = 7 + c.r(51);
         if (c.free(x, z, 2)) {
            c.blob(x, c.ground[x][z] + 1, z, 1.3 + c.d() * 1.2, 1.2, all(Blocks.STONE, Blocks.ANDESITE, Blocks.COBBLESTONE, Blocks.TUFF), false);
            c.keep(x, z, 2);
         }
      }
      for (int x = 3; x <= MAX - 3; x++) {
         for (int z = 3; z <= MAX - 3; z++) {
            double roll = c.d();
            int g = c.ground[x][z];
            if (!c.air(x, g + 1, z)) {
               continue;
            }
            BlockState top = c.get(x, g, z);
            if (top.is(Blocks.GRASS_BLOCK) && roll < 0.35) {
               c.set(x, g + 1, z, s(Blocks.SHORT_GRASS));
            } else if ((top.is(Blocks.COARSE_DIRT) || top.is(Blocks.GRASS_BLOCK)) && roll > 0.94) {
               c.set(x, g + 1, z, s(Blocks.DEAD_BUSH));
            }
         }
      }
      c.entry(MID, ENTRY_Z);
      for (int[] p : new int[][] {{MID, 40}, {22, 32}, {40, 30}, {18, 20}, {46, 16}, {44, 42}, {16, 44}, {MID, 18}, {52, 32}, {12, 30}}) {
         c.spawn(p[0], p[1]);
      }
      c.seal(s(Blocks.BARRIER));
   }

   // ================================================================ 5: the frost cave

   /** An ice cave: a frozen lake, ice spires and icicles, crystal clusters lit from within, a low ragged roof. */
   static void frost(Canvas c) {
      c.bed(s(Blocks.STONE));
      for (int x = 0; x <= MAX; x++) {
         for (int z = 0; z <= MAX; z++) {
            c.ground[x][z] = 4 + (int)Math.round(c.fbm(x, z, 15, 1) * 4.0);
         }
      }
      // the frozen lake
      for (int x = 0; x <= MAX; x++) {
         for (int z = 0; z <= MAX; z++) {
            double d = Math.sqrt((x - 30) * (x - 30) / 1.6 + (z - 24) * (z - 24)) + c.noise(x, z, 4, 3) * 3;
            if (d < 10) {
               c.ground[x][z] = 3;
            } else if (d < 13) {
               c.ground[x][z] = Math.min(c.ground[x][z], 4);
            }
         }
      }
      for (int x = 0; x <= MAX; x++) {
         for (int z = 0; z <= MAX; z++) {
            int g = c.ground[x][z];
            double d = Math.sqrt((x - 30) * (x - 30) / 1.6 + (z - 24) * (z - 24)) + c.noise(x, z, 4, 3) * 3;
            for (int y = 1; y <= g; y++) {
               c.set(x, y, z, y < g - 2 ? s(Blocks.STONE) : s(Blocks.PACKED_ICE));
            }
            double n = c.fbm(x, z, 7, 2);
            if (d < 10) {
               c.set(x, 2, z, s(Blocks.WATER));
               c.set(x, 3, z, n > 0.6 ? s(Blocks.BLUE_ICE) : s(Blocks.ICE));
            } else {
               c.set(x, g, z, n < 0.55 ? s(Blocks.SNOW_BLOCK) : n < 0.7 ? s(Blocks.PACKED_ICE) : n < 0.8 ? s(Blocks.SNOW_BLOCK) : s(Blocks.CALCITE));
               if (n < 0.5 && c.chance(0.8)) {
                  c.set(x, g + 1, z, Blocks.SNOW.defaultBlockState().setValue(BlockStateProperties.LAYERS, 1 + (c.noise(x, z, 3, 9) > 0.6 ? 1 : 0)));
               }
            }
         }
      }
      // the roof: a ragged ceiling of ice and stone
      int[][] roof = new int[SIZE][SIZE];
      for (int x = 0; x <= MAX; x++) {
         for (int z = 0; z <= MAX; z++) {
            roof[x][z] = 17 + (int)Math.round(c.fbm(x, z, 12, 4) * 6.0);
            if (c.fbm(x, z, 9, 12) > 0.64) {
               // a crack in the roof lets the daylight in
               roof[x][z] = TOP;
               continue;
            }
            for (int y = roof[x][z]; y <= TOP; y++) {
               double band = c.noise(x + y * 3, z, 5, 5);
               c.set(x, y, z, band < 0.4 ? s(Blocks.PACKED_ICE) : band < 0.6 ? s(Blocks.STONE) : band < 0.8 ? s(Blocks.SNOW_BLOCK) : s(Blocks.BLUE_ICE));
            }
         }
      }
      c.keep(MID, ENTRY_Z, 6);
      c.cliffs(6, all(Blocks.PACKED_ICE, Blocks.STONE, Blocks.SNOW_BLOCK, Blocks.PACKED_ICE, Blocks.BLUE_ICE, Blocks.CALCITE, Blocks.STONE), 60);
      // lamps buried in the ceiling and the walls glow through the ice
      for (int i = 0; i < 70; i++) {
         int x = 2 + c.r(61);
         int z = 2 + c.r(61);
         int y = roof[x][z];
         if (Canvas.in(x, y, z) && !c.air(x, y, z)) {
            c.set(x, y, z, c.chance(0.6) ? s(Blocks.SEA_LANTERN) : s(Blocks.PEARLESCENT_FROGLIGHT));
         }
      }
      for (int i = 0; i < 80; i++) {
         int x = 1 + c.r(63);
         int z = 1 + c.r(63);
         int y = 6 + c.r(12);
         if (!c.air(x, y, z) && c.get(x, y, z).is(Blocks.PACKED_ICE)) {
            boolean open = false;
            for (Direction dir : Direction.values()) {
               open |= c.air(x + dir.getStepX(), y + dir.getStepY(), z + dir.getStepZ());
            }
            if (open) {
               c.set(x, y, z, s(Blocks.SEA_LANTERN));
            }
         }
      }
      // icicles from the roof
      for (int i = 0; i < 40; i++) {
         int x = 4 + c.r(57);
         int z = 4 + c.r(57);
         int y = roof[x][z] - 1;
         if (y < TOP - 2 && c.air(x, y, z)) {
            int len = 2 + c.r(Math.max(1, Math.min(7, y - c.ground[x][z] - 4)));
            c.cone(x, y, z, 0.6 + c.d() * 0.9, len, -1, all(Blocks.PACKED_ICE, Blocks.ICE, Blocks.PACKED_ICE), s(Blocks.ICE));
         }
      }
      // ice spires from the floor
      for (int i = 0; i < 10; i++) {
         int x = 6 + c.r(53);
         int z = 6 + c.r(53);
         if (!c.free(x, z, 2)) {
            continue;
         }
         int g = c.ground[x][z];
         int height = 4 + c.r(Math.max(1, roof[x][z] - g - 4));
         c.cone(x, g + 1, z, 1.0 + c.d() * 0.9, height, 1, all(Blocks.PACKED_ICE, Blocks.BLUE_ICE, Blocks.PACKED_ICE), s(Blocks.ICE));
         c.keep(x, z, 2);
      }
      // crystal clusters lit from within
      int[][] crystals = {{12, 14}, {50, 12}, {54, 40}, {10, 42}, {42, 28}, {20, 30}};
      for (int[] p : crystals) {
         if (!c.free(p[0], p[1], 2) && c.r(2) == 0) {
            continue;
         }
         int g = c.ground[p[0]][p[1]];
         c.set(p[0], g + 1, p[1], s(Blocks.SEA_LANTERN));
         for (int k = 0; k < 6; k++) {
            double ax = c.d() * 2 - 1;
            double az = c.d() * 2 - 1;
            int len = 3 + c.r(4);
            BlockState glass = c.chance(0.5) ? s(Blocks.LIGHT_BLUE_STAINED_GLASS) : c.chance(0.5) ? s(Blocks.WHITE_STAINED_GLASS) : s(Blocks.BLUE_ICE);
            for (int t = 0; t < len; t++) {
               c.set((int)Math.round(p[0] + ax * t * 0.6), g + 1 + t, (int)Math.round(p[1] + az * t * 0.6), glass);
            }
         }
         c.keep(p[0], p[1], 3);
      }
      // a frozen dead tree, and drifts
      int tx = 46;
      int tz = 48;
      int tg = c.ground[tx][tz];
      for (int y = 1; y <= 7; y++) {
         c.set(tx, tg + y, tz, axis(Blocks.STRIPPED_SPRUCE_LOG, Direction.Axis.Y));
      }
      c.set(tx + 1, tg + 5, tz, axis(Blocks.STRIPPED_SPRUCE_LOG, Direction.Axis.X));
      c.set(tx + 2, tg + 6, tz, axis(Blocks.STRIPPED_SPRUCE_LOG, Direction.Axis.X));
      c.set(tx, tg + 4, tz - 1, axis(Blocks.STRIPPED_SPRUCE_LOG, Direction.Axis.Z));
      c.set(tx, tg + 5, tz - 2, axis(Blocks.STRIPPED_SPRUCE_LOG, Direction.Axis.Z));
      c.set(tx, tg + 8, tz, Blocks.SNOW.defaultBlockState().setValue(BlockStateProperties.LAYERS, 2));
      c.keep(tx, tz, 3);
      for (int i = 0; i < 12; i++) {
         int x = 6 + c.r(53);
         int z = 6 + c.r(53);
         if (c.free(x, z, 2)) {
            c.blob(x, c.ground[x][z] + 1, z, 1.5 + c.d(), 1.0, all(Blocks.SNOW_BLOCK, Blocks.SNOW_BLOCK, Blocks.PACKED_ICE), false);
            c.keep(x, z, 2);
         }
      }
      // light everywhere the lamps miss
      for (int x = 6; x <= 58; x += 8) {
         for (int z = 6; z <= 58; z += 8) {
            c.soft(x, c.ground[x][z] + 4, z, light(12));
         }
      }
      c.entry(MID, ENTRY_Z);
      for (int[] p : new int[][] {{MID, 12}, {16, 20}, {46, 18}, {30, 24}, {14, 36}, {50, 34}, {26, 42}, {40, 42}, {22, 12}, {MID, 34}}) {
         c.spawn(p[0], p[1]);
      }
      c.seal(s(Blocks.BARRIER));
   }

   // ================================================================ 6: the flame hall

   /** A burnt-out hall: basalt colonnades, lava moats in the side galleries, a brazier throne, a broken roof. */
   static void flame(Canvas c) {
      int floor = 3;
      c.bed(s(Blocks.BLACKSTONE));
      for (int x = 0; x <= MAX; x++) {
         for (int z = 0; z <= MAX; z++) {
            c.ground[x][z] = floor;
            c.set(x, 1, z, Blocks.BLACKSTONE);
            c.set(x, 2, z, Blocks.BASALT);
            double n = c.fbm(x, z, 6, 1);
            BlockState tile = n < 0.3 ? s(Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS) : n < 0.65 ? s(Blocks.POLISHED_BLACKSTONE_BRICKS) : n < 0.8 ? s(Blocks.POLISHED_BLACKSTONE)
               : s(Blocks.SMOOTH_BASALT);
            if (Math.abs(x - MID) <= 3) {
               tile = Math.abs(x - MID) == 3 ? s(Blocks.RED_NETHER_BRICKS) : Math.floorMod(z, 6) == 0 ? s(Blocks.CHISELED_POLISHED_BLACKSTONE) : s(Blocks.NETHER_BRICKS);
            }
            c.set(x, floor, z, tile);
         }
      }
      // walls of nether brick with red trim
      for (int x = 0; x <= MAX; x++) {
         for (int z = 0; z <= MAX; z++) {
            int d = Math.min(Math.min(x, z), Math.min(MAX - x, MAX - z));
            if (d > 2) {
               continue;
            }
            for (int y = 1; y <= TOP; y++) {
               c.set(x, y, z, y <= 4 ? s(Blocks.POLISHED_BLACKSTONE_BRICKS) : y % 6 == 0 ? s(Blocks.RED_NETHER_BRICKS)
                  : c.hash(x * 3 + z, y, 6) < 0.15 ? s(Blocks.CRACKED_NETHER_BRICKS) : s(Blocks.NETHER_BRICKS));
            }
         }
      }
      // the roof: a heavy vault, broken open in the middle
      for (int x = 0; x <= MAX; x++) {
         for (int z = 0; z <= MAX; z++) {
            int dx = Math.abs(x - MID);
            int ceil = 18 + (int)Math.round(4 * Math.sqrt(Math.max(0, 1 - (dx / 30.0) * (dx / 30.0))));
            double hole = c.fbm(x, z, 9, 2) + (1 - Math.min(1, Math.sqrt((x - MID) * (x - MID) + (z - 30) * (z - 30)) / 24.0)) * 0.45;
            if (hole > 0.66) {
               continue;
            }
            for (int y = ceil; y <= TOP; y++) {
               c.set(x, y, z, y == ceil ? (Math.floorMod(z - 6, 8) == 0 ? s(Blocks.RED_NETHER_BRICKS) : s(Blocks.NETHER_BRICKS)) : s(Blocks.BLACKSTONE));
            }
            if (hole > 0.6) {
               // ragged edges: a few blocks hang lower
               c.set(x, ceil - 1, z, s(Blocks.CRACKED_NETHER_BRICKS));
            }
         }
      }
      // lava moats in the side galleries
      for (int x = 4; x <= MAX - 4; x++) {
         for (int z = 6; z <= 54; z++) {
            boolean moat = x >= 7 && x <= 11 || x >= 53 && x <= 57;
            if (!moat) {
               continue;
            }
            boolean bridge = Math.floorMod(z - 10, 14) <= 1;
            if (bridge) {
               c.set(x, floor, z, s(Blocks.POLISHED_BLACKSTONE_BRICKS));
               continue;
            }
            boolean rim = x == 7 || x == 11 || x == 53 || x == 57 || z == 6 || z == 54;
            if (rim) {
               c.set(x, floor, z, s(Blocks.MAGMA_BLOCK));
               c.set(x, floor + 1, z, s(Blocks.POLISHED_BLACKSTONE_BRICK_WALL));
            } else {
               c.set(x, 1, z, s(Blocks.MAGMA_BLOCK));
               c.set(x, 2, z, s(Blocks.LAVA));
               c.set(x, floor, z, s(Blocks.LAVA));
               c.ground[x][z] = 2;
            }
         }
      }
      for (int x = 4; x <= MAX - 4; x++) {
         for (int z = 6; z <= 54; z++) {
            if ((x >= 7 && x <= 11 || x >= 53 && x <= 57) && Math.floorMod(z - 10, 14) <= 1) {
               // the rails come off where the bridges cross
               c.set(x, floor + 1, z, AIR);
               int ex = x <= 11 ? 6 : 58;
               c.set(x <= 11 ? 12 : 52, floor + 1, z, AIR);
               c.set(ex, floor + 1, z, AIR);
            }
         }
      }
      // the colonnade: basalt columns with braziers on top
      for (int z = 8; z <= 52; z += 8) {
         for (int px : new int[] {17, 47}) {
            c.fill(px - 2, floor + 1, z - 2, px + 2, floor + 1, z + 2, s(Blocks.POLISHED_BLACKSTONE_BRICKS));
            for (int y = floor + 2; y < TOP; y++) {
               if (!c.air(px, y, z) && y > floor + 4) {
                  break;
               }
               c.fill(px - 1, y, z - 1, px + 1, y, z + 1, axis(Blocks.POLISHED_BASALT, Direction.Axis.Y));
               if (y == 11) {
                  c.fill(px - 1, y, z - 1, px + 1, y, z + 1, s(Blocks.CHISELED_POLISHED_BLACKSTONE));
                  for (Direction dir : Direction.Plane.HORIZONTAL) {
                     c.set(px + dir.getStepX() * 2, y, z + dir.getStepZ() * 2, s(Blocks.SHROOMLIGHT));
                  }
               }
            }
            for (Direction dir : Direction.Plane.HORIZONTAL) {
               c.set(px + dir.getStepX() * 2, floor + 2, z + dir.getStepZ() * 2, stairs(Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS, dir.getOpposite(), false));
            }
            c.keep(px, z, 3);
         }
      }
      // lanterns on chains over the nave
      for (int z = 12; z <= 48; z += 8) {
         if (c.air(MID - 6, 17, z)) {
            chandelier(c, MID - 6, z, 12, Blocks.LANTERN);
         }
         if (c.air(MID + 6, 17, z)) {
            chandelier(c, MID + 6, z, 12, Blocks.LANTERN);
         }
      }
      // the brazier throne in the north
      c.fill(20, floor + 1, 3, 44, floor + 1, 13, s(Blocks.POLISHED_BLACKSTONE_BRICKS));
      for (int x = 20; x <= 44; x++) {
         c.set(x, floor + 1, 14, stairs(Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS, Direction.NORTH, false));
      }
      c.fill(24, floor + 2, 3, 40, floor + 2, 10, s(Blocks.RED_NETHER_BRICKS));
      for (int x = 24; x <= 40; x++) {
         c.set(x, floor + 2, 11, stairs(Blocks.RED_NETHER_BRICK_STAIRS, Direction.NORTH, false));
      }
      for (int dx = -3; dx <= 3; dx++) {
         for (int dz = -3; dz <= 3; dz++) {
            double d = Math.sqrt(dx * dx + dz * dz);
            int x = MID + dx;
            int z = 6 + dz;
            if (d <= 1.5) {
               c.fill(x, floor + 3, z, x, floor + 4, z, s(Blocks.POLISHED_BLACKSTONE));
            }
            if (d <= 3.2) {
               c.set(x, floor + 5, z, d > 2.2 ? s(Blocks.NETHER_BRICKS) : s(Blocks.NETHERRACK));
               if (d > 2.2) {
                  c.set(x, floor + 6, z, s(Blocks.NETHER_BRICK_FENCE));
               } else {
                  c.set(x, floor + 6, z, s(Blocks.FIRE));
               }
            }
         }
      }
      // lava falls behind bars in the north wall
      for (int x : new int[] {22, 28, 36, 42}) {
         for (int y = floor + 3; y <= 17; y++) {
            c.set(x, y, 1, s(Blocks.LAVA));
            c.set(x, y, 2, s(Blocks.IRON_BARS));
         }
         c.set(x, 18, 1, s(Blocks.NETHER_BRICKS));
      }
      // obelisks of crying obsidian in the side galleries
      for (int[] p : new int[][] {{5, 4}, {59, 4}, {5, 58}, {59, 58}}) {
         for (int y = floor + 1; y <= floor + 9; y++) {
            c.set(p[0], y, p[1], c.chance(0.35) ? s(Blocks.CRYING_OBSIDIAN) : s(Blocks.OBSIDIAN));
         }
      }
      // rubble from the roof, ash, embers
      for (int i = 0; i < 70; i++) {
         int x = 13 + c.r(39);
         int z = 16 + c.r(44);
         if (!c.free(x, z, 0) || !c.air(x, floor + 1, z) || Math.abs(x - MID) <= 3 && z > 40) {
            continue;
         }
         double roll = c.d();
         c.set(x, floor + 1, z, roll < 0.3 ? s(Blocks.CRACKED_NETHER_BRICKS) : roll < 0.5 ? slab(Blocks.NETHER_BRICK_SLAB, false) : roll < 0.7 ? s(Blocks.BLACKSTONE)
            : roll < 0.8 ? slab(Blocks.BLACKSTONE_SLAB, false) : roll < 0.9 ? axis(Blocks.BASALT, c.chance(0.5) ? Direction.Axis.X : Direction.Axis.Z) : lit(Blocks.CAMPFIRE));
      }
      // fire bowls along the nave
      for (int z = 20; z <= 44; z += 12) {
         for (int x : new int[] {MID - 9, MID + 9}) {
            c.set(x, floor + 1, z, s(Blocks.POLISHED_BLACKSTONE_BRICKS));
            c.set(x, floor + 2, z, s(Blocks.NETHERRACK));
            c.set(x, floor + 3, z, s(Blocks.FIRE));
            c.keep(x, z, 1);
         }
      }
      for (int x = 6; x <= 58; x += 10) {
         for (int z = 6; z <= 58; z += 10) {
            c.soft(x, floor + 5, z, light(7));
         }
      }
      c.entry(MID, ENTRY_Z);
      for (int[] p : new int[][] {{MID, 18}, {26, 24}, {38, 24}, {MID, 32}, {24, 40}, {40, 40}, {14, 20}, {50, 20}, {14, 44}, {50, 44}, {MID, 44}}) {
         c.spawn(p[0], p[1]);
      }
      c.seal(s(Blocks.BARRIER));
   }

   // ================================================================ 7: the overgrown forest ruin

   /** An old temple in a forest: a ring of broken columns round a sunken pool, fallen walls, great trees and moss. */
   static void ruin(Canvas c) {
      c.bed(s(Blocks.STONE));
      for (int x = 0; x <= MAX; x++) {
         for (int z = 0; z <= MAX; z++) {
            c.ground[x][z] = 5 + (int)Math.round(c.fbm(x, z, 16, 1) * 4.0);
         }
      }
      int tx = MID;
      int tz = 28;
      // the temple's platform levels the middle
      for (int x = 0; x <= MAX; x++) {
         for (int z = 0; z <= MAX; z++) {
            double d = Math.max(Math.abs(x - tx), Math.abs(z - tz));
            if (d <= 11) {
               c.ground[x][z] = 7;
            } else if (d <= 14) {
               c.ground[x][z] = (int)Math.round(7 + (c.ground[x][z] - 7) * (d - 11) / 3.0);
            }
         }
      }
      c.solidGround(s(Blocks.STONE), s(Blocks.DIRT), s(Blocks.GRASS_BLOCK));
      for (int x = 0; x <= MAX; x++) {
         for (int z = 0; z <= MAX; z++) {
            double n = c.fbm(x, z, 7, 2);
            int g = c.ground[x][z];
            if (n > 0.62) {
               c.set(x, g, z, s(Blocks.MOSS_BLOCK));
            } else if (n < 0.28) {
               c.set(x, g, z, s(Blocks.PODZOL));
            } else if (n < 0.33) {
               c.set(x, g, z, s(Blocks.ROOTED_DIRT));
            }
         }
      }
      c.keep(MID, ENTRY_Z, 6);
      c.cliffs(7, all(Blocks.STONE, Blocks.MOSSY_COBBLESTONE, Blocks.ANDESITE, Blocks.MOSSY_STONE_BRICKS, Blocks.STONE, Blocks.TUFF), 70);
      for (int x = 0; x <= MAX; x++) {
         for (int z = 0; z <= MAX; z++) {
            int g = c.ground[x][z];
            if (g > 9 && g < TOP - 1) {
               c.set(x, g, z, c.chance(0.7) ? s(Blocks.MOSS_BLOCK) : s(Blocks.GRASS_BLOCK));
            }
         }
      }
      // the platform: paving of old stone bricks, moss creeping in
      for (int x = tx - 11; x <= tx + 11; x++) {
         for (int z = tz - 11; z <= tz + 11; z++) {
            double n = c.fbm(x, z, 5, 3);
            c.set(x, 7, z, n > 0.66 ? s(Blocks.MOSS_BLOCK) : n > 0.5 ? s(Blocks.MOSSY_STONE_BRICKS) : n > 0.35 ? s(Blocks.STONE_BRICKS) : s(Blocks.CRACKED_STONE_BRICKS));
         }
      }
      for (int k = -11; k <= 11; k++) {
         c.set(tx + k, 7, tz + 12, stairs(Blocks.STONE_BRICK_STAIRS, Direction.NORTH, false));
         c.set(tx + k, 6, tz + 13, stairs(Blocks.MOSSY_STONE_BRICK_STAIRS, Direction.NORTH, false));
         c.set(tx + k, 6, tz + 12, s(Blocks.STONE_BRICKS));
      }
      // the sunken pool
      for (int dx = -4; dx <= 4; dx++) {
         for (int dz = -4; dz <= 4; dz++) {
            int x = tx + dx;
            int z = tz + dz;
            if (Math.abs(dx) == 4 || Math.abs(dz) == 4) {
               c.set(x, 7, z, s(Blocks.CHISELED_STONE_BRICKS));
               continue;
            }
            c.set(x, 4, z, s(Blocks.MOSSY_STONE_BRICKS));
            c.set(x, 5, z, s(Blocks.WATER));
            c.set(x, 6, z, s(Blocks.WATER));
            c.set(x, 7, z, AIR);
            c.ground[x][z] = 7;
            if (c.chance(0.18)) {
               c.set(x, 7, z, s(Blocks.LILY_PAD));
            }
         }
      }
      c.ground[tx][tz] = 7;
      // the ring of columns, most broken, two still joined by an arch
      int columns = 10;
      int[] heights = new int[columns];
      for (int i = 0; i < columns; i++) {
         double angle = Math.PI * 2 * i / columns + 0.3;
         int x = (int)Math.round(tx + Math.cos(angle) * 8.5);
         int z = (int)Math.round(tz + Math.sin(angle) * 8.5);
         int height = i == 2 || i == 3 ? 10 : 2 + c.r(8);
         heights[i] = height;
         for (int y = 8; y < 8 + height; y++) {
            BlockState stone = y == 8 ? s(Blocks.CHISELED_STONE_BRICKS) : c.chance(0.3) ? s(Blocks.MOSSY_STONE_BRICKS) : c.chance(0.2) ? s(Blocks.CRACKED_STONE_BRICKS)
               : s(Blocks.STONE_BRICKS);
            c.set(x, y, z, stone);
            c.set(x + 1, y, z, stone);
            c.set(x, y, z + 1, stone);
            c.set(x + 1, y, z + 1, stone);
         }
         if (height < 6 && c.chance(0.6)) {
            // the fallen top lies beside it
            double fall = angle + (c.chance(0.5) ? 1 : -1) * Math.PI / 2;
            for (int k = 2; k < 2 + 6 - height; k++) {
               int fx = (int)Math.round(x + Math.cos(fall) * k);
               int fz = (int)Math.round(z + Math.sin(fall) * k);
               if (Canvas.in(fx, 8, fz) && c.air(fx, c.ground[fx][fz] + 1, fz)) {
                  c.set(fx, c.ground[fx][fz] + 1, fz, c.chance(0.5) ? s(Blocks.MOSSY_STONE_BRICKS) : s(Blocks.STONE_BRICKS));
               }
            }
         }
         c.set(x, 8 + height, z, s(Blocks.MOSS_CARPET));
         c.keep(x, z, 2);
      }
      {
         double a2 = Math.PI * 2 * 2 / columns + 0.3;
         double a3 = Math.PI * 2 * 3 / columns + 0.3;
         double ax = tx + Math.cos(a2) * 8.5 + 0.5;
         double az = tz + Math.sin(a2) * 8.5 + 0.5;
         double bx = tx + Math.cos(a3) * 8.5 + 0.5;
         double bz = tz + Math.sin(a3) * 8.5 + 0.5;
         c.arc(ax, 17, az, bx, 17, bz, 2.0, s(Blocks.MOSSY_STONE_BRICKS), 2);
         int mx = (int)Math.round((ax + bx) / 2);
         int mz = (int)Math.round((az + bz) / 2);
         c.set(mx, 16, mz, s(Blocks.SPORE_BLOSSOM));
      }
      // broken walls around the forest
      int[][] walls = {{12, 12, 1, 9}, {48, 14, 0, 8}, {14, 46, 0, 7}, {50, 44, 1, 9}, {22, 52, 0, 5}};
      for (int[] w : walls) {
         int len = w[3];
         int wallTop = 4 + c.r(4);
         for (int k = 0; k < len; k++) {
            int x = w[0] + (w[2] == 0 ? k : 0);
            int z = w[1] + (w[2] == 1 ? k : 0);
            int g = c.ground[x][z];
            int hgt = Math.max(1, (int)(wallTop - Math.abs(k - len / 2.0) * 0.6 + c.r(2)));
            for (int y = g + 1; y <= g + hgt; y++) {
               boolean window = k == len / 2 && y >= g + 2 && y <= g + 3;
               c.set(x, y, z, window ? AIR : c.chance(0.4) ? s(Blocks.MOSSY_STONE_BRICKS) : c.chance(0.25) ? s(Blocks.CRACKED_STONE_BRICKS) : s(Blocks.STONE_BRICKS));
            }
            c.set(x, g + hgt + 1, z, c.chance(0.6) ? s(Blocks.MOSS_CARPET) : s(Blocks.MOSSY_STONE_BRICK_WALL));
         }
         c.keep(w[0] + (w[2] == 0 ? len / 2 : 0), w[1] + (w[2] == 1 ? len / 2 : 0), len / 2 + 1);
      }
      // trees: great dark oaks, oaks and flowering azaleas
      int[][] giants = {{10, 22}, {53, 26}, {11, 36}, {46, 50}, {20, 9}};
      for (int[] t : giants) {
         c.tree(t[0], t[1], 11 + c.r(4), axis(Blocks.DARK_OAK_LOG, Direction.Axis.Y), leaves(Blocks.DARK_OAK_LEAVES), true, 5.0, true);
      }
      for (int i = 0; i < 30; i++) {
         int x = 6 + c.r(53);
         int z = 6 + c.r(53);
         if (!c.free(x, z, 3) || Math.max(Math.abs(x - tx), Math.abs(z - tz)) <= 13) {
            continue;
         }
         if (c.chance(0.5)) {
            c.tree(x, z, 4 + c.r(3), axis(Blocks.OAK_LOG, Direction.Axis.Y), leaves(c.chance(0.5) ? Blocks.FLOWERING_AZALEA_LEAVES : Blocks.AZALEA_LEAVES), false, 2.6, false);
         } else {
            c.tree(x, z, 6 + c.r(4), axis(Blocks.OAK_LOG, Direction.Axis.Y), leaves(Blocks.OAK_LEAVES), false, 3.2, c.chance(0.5));
         }
      }
      // vines over the ruins and cliffs
      for (int i = 0; i < 360; i++) {
         int x = 2 + c.r(61);
         int z = 2 + c.r(61);
         int y = 8 + c.r(14);
         if (!c.air(x, y, z)) {
            continue;
         }
         for (Direction dir : Direction.Plane.HORIZONTAL) {
            BlockState next = c.get(x + dir.getStepX(), y, z + dir.getStepZ());
            if (next.canOcclude() && !next.is(Blocks.BARRIER)) {
               c.vine(x, y, z, dir, 2 + c.r(7));
               break;
            }
         }
      }
      // glow berries hang from the arch and the column tops
      for (int x = 0; x <= MAX; x++) {
         for (int z = 0; z <= MAX; z++) {
            for (int y = 12; y <= 19; y++) {
               if (c.get(x, y, z).is(Blocks.MOSSY_STONE_BRICKS) && c.air(x, y - 1, z) && c.chance(0.5)) {
                  int len = 2 + c.r(4);
                  for (int k = 1; k <= len && c.air(x, y - k, z); k++) {
                     c.set(x, y - k, z, (k == len ? Blocks.CAVE_VINES : Blocks.CAVE_VINES_PLANT).defaultBlockState().setValue(BlockStateProperties.BERRIES, c.chance(0.5)));
                  }
               }
            }
         }
      }
      // undergrowth and flowers
      Block[] flowers = {Blocks.LILY_OF_THE_VALLEY, Blocks.OXEYE_DAISY, Blocks.ALLIUM, Blocks.AZURE_BLUET, Blocks.CORNFLOWER};
      for (int x = 3; x <= MAX - 3; x++) {
         for (int z = 3; z <= MAX - 3; z++) {
            if (Math.abs(x - MID) <= 2 && z >= ENTRY_Z - 2) {
               continue;
            }
            double roll = c.d();
            if (roll < 0.22) {
               c.plant(x, z, s(Blocks.SHORT_GRASS));
            } else if (roll < 0.29) {
               c.plant(x, z, s(Blocks.FERN));
            } else if (roll < 0.31) {
               c.tall(x, z, Blocks.LARGE_FERN);
            } else if (roll < 0.33) {
               c.plant(x, z, s(c.pick(flowers)));
            } else if (roll < 0.34) {
               c.plant(x, z, s(c.chance(0.5) ? Blocks.BROWN_MUSHROOM : Blocks.RED_MUSHROOM));
            } else if (roll < 0.38 && c.get(x, c.ground[x][z], z).is(Blocks.MOSS_BLOCK)) {
               c.plant(x, z, s(Blocks.MOSS_CARPET));
            } else if (roll < 0.385) {
               c.plant(x, z, s(c.chance(0.5) ? Blocks.AZALEA : Blocks.FLOWERING_AZALEA));
            }
         }
      }
      c.entry(MID, ENTRY_Z);
      for (int[] p : new int[][] {{MID, 20}, {24, 28}, {40, 28}, {MID, 36}, {14, 16}, {50, 18}, {16, 40}, {48, 40}, {MID, 10}, {40, 48}}) {
         c.spawn(p[0], p[1]);
      }
      c.seal(s(Blocks.BARRIER));
   }

   // ================================================================ 8: the void rift

   /** A world torn open: banks of end stone either side of a rift, bridges over it, obsidian spikes and floating isles. */
   static void rift(Canvas c) {
      c.bed(s(Blocks.OBSIDIAN));
      int[] riftZ = new int[SIZE];
      int[] riftW = new int[SIZE];
      for (int x = 0; x <= MAX; x++) {
         riftZ[x] = (int)Math.round(30 + 5 * Math.sin(x / 9.0) + 2 * Math.sin(x / 3.7 + 2));
         riftW[x] = 4 + (int)Math.round(c.noise(x, 0, 6, 1) * 3);
         for (int z = 0; z <= MAX; z++) {
            int d = Math.abs(z - riftZ[x]);
            int bank = 9 + (int)Math.round(c.fbm(x, z, 12, 2) * 4);
            c.ground[x][z] = d <= riftW[x] ? 1 : d <= riftW[x] + 2 ? Math.max(3, bank - 2 * (riftW[x] + 3 - d)) : bank;
         }
      }
      for (int x = 0; x <= MAX; x++) {
         for (int z = 0; z <= MAX; z++) {
            int g = c.ground[x][z];
            for (int y = 1; y <= g; y++) {
               double band = c.noise(x + y * 5, z, 4, 3);
               c.set(x, y, z, y >= g - 1 ? s(Blocks.END_STONE) : band < 0.3 ? s(Blocks.OBSIDIAN) : band < 0.4 ? s(Blocks.CRYING_OBSIDIAN) : s(Blocks.END_STONE));
            }
            if (g == 1) {
               c.set(x, 1, z, c.chance(0.15) ? s(Blocks.CRYING_OBSIDIAN) : c.chance(0.5) ? s(Blocks.OBSIDIAN) : s(Blocks.BLACK_CONCRETE));
               if (c.chance(0.06)) {
                  c.set(x, 2, z, facing(Blocks.END_ROD, Direction.UP));
               } else if (c.chance(0.05)) {
                  c.set(x, 2, z, facing(Blocks.AMETHYST_CLUSTER, Direction.UP));
               }
            } else if (c.fbm(x, z, 5, 4) > 0.72) {
               c.set(x, g, z, s(Blocks.END_STONE_BRICKS));
            }
         }
      }
      // the rift's walls glitter with amethyst and purple glass
      for (int x = 0; x <= MAX; x++) {
         for (int z = 0; z <= MAX; z++) {
            int d = Math.abs(z - riftZ[x]);
            if (d == riftW[x] + 1 || d == riftW[x] + 2) {
               for (int y = 2; y <= c.ground[x][z]; y++) {
                  if (c.hash(x, z * 5 + y, 8) < 0.12) {
                     c.set(x, y, z, c.chance(0.5) ? s(Blocks.AMETHYST_BLOCK) : s(Blocks.PURPLE_STAINED_GLASS));
                  }
               }
            }
         }
      }
      c.keep(MID, ENTRY_Z, 6);
      c.cliffs(6, all(Blocks.OBSIDIAN, Blocks.BLACKSTONE, Blocks.OBSIDIAN, Blocks.CRYING_OBSIDIAN, Blocks.BLACKSTONE, Blocks.OBSIDIAN, Blocks.END_STONE), 80);
      // bridges over the rift
      for (int bx : new int[] {14, MID, 50}) {
         int z0 = riftZ[bx] - riftW[bx] - 3;
         int z1 = riftZ[bx] + riftW[bx] + 3;
         int y0 = c.ground[bx][z0];
         int y1 = c.ground[bx][z1];
         for (int z = z0; z <= z1; z++) {
            double t = (double)(z - z0) / (z1 - z0);
            int y = (int)Math.round(y0 + (y1 - y0) * t);
            for (int dx = -1; dx <= 1; dx++) {
               c.set(bx + dx, y, z, dx == 0 ? s(Blocks.PURPUR_BLOCK) : s(Blocks.END_STONE_BRICKS));
               if (c.ground[bx + dx][z] < y) {
                  c.ground[bx + dx][z] = y;
               }
               for (int k = 1; k <= 3; k++) {
                  c.set(bx + dx, y + k, z, AIR);
               }
            }
            if (Math.floorMod(z - z0, 4) == 0) {
               c.set(bx - 2, y + 1, z, facing(Blocks.END_ROD, Direction.UP));
               c.set(bx + 2, y + 1, z, facing(Blocks.END_ROD, Direction.UP));
               c.set(bx - 2, y, z, s(Blocks.PURPUR_PILLAR));
               c.set(bx + 2, y, z, s(Blocks.PURPUR_PILLAR));
            }
         }
         c.keep(bx, riftZ[bx], 3);
      }
      // obsidian spikes
      int[][] spikes = {{8, 10, 21}, {56, 12, 23}, {22, 52, 19}, {48, 52, 22}, {40, 14, 17}};
      for (int[] sp : spikes) {
         if (!c.free(sp[0], sp[1], 2)) {
            continue;
         }
         int g = c.ground[sp[0]][sp[1]];
         c.cone(sp[0], g, sp[1], 2.4, sp[2] - g, 1, all(Blocks.OBSIDIAN, Blocks.OBSIDIAN, Blocks.CRYING_OBSIDIAN), s(Blocks.AMETHYST_BLOCK));
         c.set(sp[0], sp[2], sp[1], facing(Blocks.END_ROD, Direction.UP));
         c.keep(sp[0], sp[1], 3);
      }
      // floating isles over the rift
      int[][] isles = {{24, 17, 3}, {42, 15, 4}, {6, 19, 2}, {58, 18, 2}};
      for (int[] isle : isles) {
         int x = isle[0];
         int z = riftZ[Math.clamp(x, 0, MAX)];
         int y = isle[1];
         c.cone(x, y, z, isle[2] + 0.8, isle[2] * 2 + 1, -1, all(Blocks.END_STONE, Blocks.END_STONE, Blocks.OBSIDIAN), s(Blocks.OBSIDIAN));
         for (int dx = -isle[2]; dx <= isle[2]; dx++) {
            for (int dz = -isle[2]; dz <= isle[2]; dz++) {
               if (dx * dx + dz * dz <= isle[2] * isle[2] + 1 && c.chance(0.2)) {
                  c.soft(x + dx, y + 1, z + dz, facing(Blocks.AMETHYST_CLUSTER, Direction.UP));
               }
            }
         }
         c.set(x, y + 1, z, s(Blocks.CHORUS_PLANT));
         c.set(x, y + 2, z, s(Blocks.CHORUS_PLANT));
         c.set(x, y + 3, z, s(Blocks.CHORUS_FLOWER));
      }
      // broken purpur pillars and an arch on the banks
      int[][] pillars = {{18, 46}, {24, 44}, {44, 44}, {14, 16}, {20, 12}, {46, 20}};
      for (int[] p : pillars) {
         if (!c.free(p[0], p[1], 1)) {
            continue;
         }
         int g = c.ground[p[0]][p[1]];
         int hgt = 2 + c.r(6);
         for (int y = 1; y <= hgt; y++) {
            c.set(p[0], g + y, p[1], s(Blocks.PURPUR_PILLAR));
         }
         c.set(p[0], g + hgt + 1, p[1], c.chance(0.5) ? slab(Blocks.PURPUR_SLAB, false) : facing(Blocks.END_ROD, Direction.UP));
         c.keep(p[0], p[1], 2);
      }
      c.arc(18, c.ground[18][46] + 7, 46, 24, c.ground[24][44] + 7, 44, 1.5, s(Blocks.PURPUR_BLOCK), 1);
      // chorus groves
      for (int i = 0; i < 14; i++) {
         int x = 6 + c.r(53);
         int z = 6 + c.r(53);
         if (!c.free(x, z, 1) || !c.get(x, c.ground[x][z], z).is(Blocks.END_STONE)) {
            continue;
         }
         int g = c.ground[x][z];
         int hgt = 2 + c.r(4);
         for (int y = 1; y <= hgt; y++) {
            c.set(x, g + y, z, s(Blocks.CHORUS_PLANT));
         }
         Direction side = Direction.Plane.HORIZONTAL.getRandomDirection(net.minecraft.util.RandomSource.create(c.rand.nextLong()));
         c.set(x + side.getStepX(), g + hgt - 1, z + side.getStepZ(), s(Blocks.CHORUS_PLANT));
         c.set(x + side.getStepX(), g + hgt, z + side.getStepZ(), s(Blocks.CHORUS_FLOWER));
         c.set(x, g + hgt + 1, z, s(Blocks.CHORUS_FLOWER));
         c.keep(x, z, 1);
      }
      // shards of glass and crystal hang in the air
      for (int i = 0; i < 26; i++) {
         int x = 6 + c.r(53);
         int z = 6 + c.r(53);
         int y = c.ground[x][z] + 5 + c.r(8);
         if (y < TOP - 2 && c.air(x, y, z)) {
            c.set(x, y, z, c.chance(0.5) ? s(Blocks.PURPLE_STAINED_GLASS) : c.chance(0.5) ? s(Blocks.MAGENTA_STAINED_GLASS) : s(Blocks.AMETHYST_BLOCK));
            if (c.chance(0.5)) {
               c.soft(x, y + 1, z, s(Blocks.PURPLE_STAINED_GLASS));
            }
         }
      }
      c.entry(MID, ENTRY_Z);
      for (int[] p : new int[][] {{MID, 46}, {20, 48}, {46, 48}, {MID, 14}, {18, 16}, {46, 12}, {10, 44}, {54, 42}, {26, 12}, {40, 46}}) {
         c.spawn(p[0], p[1]);
      }
      c.seal(s(Blocks.BARRIER));
   }

   // ================================================================ drawing and saving

   /** Draws landscape n (1 to 8) on a fresh canvas. */
   static Canvas draw(int n) {
      Canvas c = new Canvas(0x5EED_0000L + n * 7919L);
      switch (n) {
         case 1 -> crypt(c);
         case 2 -> jungle(c);
         case 3 -> forge(c);
         case 4 -> roost(c);
         case 5 -> frost(c);
         case 6 -> flame(c);
         case 7 -> ruin(c);
         case 8 -> rift(c);
         default -> throw new IllegalArgumentException("no landscape " + n);
      }
      return c;
   }

   /** Builds the canvas in the world with its corner at origin, then lets every block settle against its neighbours. */
   static void build(ServerLevel level, Canvas c, BlockPos origin) {
      int flags = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;
      BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
      for (int y = 0; y <= TOP + 2; y++) {
         for (int z = 0; z <= MAX; z++) {
            for (int x = 0; x <= MAX; x++) {
               level.setBlock(pos.set(origin.getX() + x, origin.getY() + y, origin.getZ() + z), y <= TOP ? c.get(x, y, z) : AIR, flags);
            }
         }
      }
      int dropped = 0;
      for (int pass = 0; pass < 2; pass++) {
         for (int y = 0; y <= TOP; y++) {
            for (int z = 0; z <= MAX; z++) {
               for (int x = 0; x <= MAX; x++) {
                  pos.set(origin.getX() + x, origin.getY() + y, origin.getZ() + z);
                  BlockState now = level.getBlockState(pos);
                  if (now.isAir() || now.getBlock() instanceof net.minecraft.world.level.block.LiquidBlock) {
                     continue;
                  }
                  BlockState settled = Block.updateFromNeighbourShapes(now, level, pos);
                  if (settled != now) {
                     if (settled.isAir()) {
                        dropped++;
                     }
                     level.setBlock(pos, settled, flags);
                  }
               }
            }
         }
      }
      if (dropped > 0) {
         LOG.info("[solo_leveling landscapes] {} unsupported blocks fell away", dropped);
      }
      List<BlockPos> markers = new ArrayList<>(c.spawns);
      if (c.entry != null) {
         markers.add(0, c.entry);
      }
      for (int i = 0; i < markers.size(); i++) {
         BlockPos at = origin.offset(markers.get(i));
         level.setBlock(at, Blocks.STRUCTURE_BLOCK.defaultBlockState().setValue(StructureBlock.MODE, StructureMode.DATA), flags);
         if (level.getBlockEntity(at) instanceof StructureBlockEntity marker) {
            marker.setMode(StructureMode.DATA);
            marker.setMetaData(i == 0 && c.entry != null ? "entry" : "spawn");
            marker.setChanged();
         }
      }
   }

   /**
    * The screenshot run's views of a floor the player has entered: 1 above and behind the entry looking north, 2 from
    * the north half looking back south. Does nothing if the floor is not built.
    */
   public static void shotView(net.minecraft.server.level.ServerPlayer player, int floor, int kind) {
      Pocket.Slot slot = Floors.slot(floor);
      ServerLevel level = Pocket.level(player.getServer());
      if (slot == null || level == null) {
         return;
      }
      BlockPos entry = slot.entry();
      double x = entry.getX() + 0.5;
      double z = entry.getZ() + 0.5;
      int y = entry.getY() + 7;
      float yaw = 180.0F;
      float pitch = 24.0F;
      if (kind == 2) {
         z = slot.box().minZ() + 14.5;
         y = slot.box().minY() + 19;
         yaw = 0.0F;
         pitch = 22.0F;
      }
      BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
      while (y > slot.box().minY() + 2 && !(level.getBlockState(pos.set(x, y, z)).isAir() && level.getBlockState(pos.set(x, y + 1, z)).isAir())) {
         y--;
      }
      player.getAbilities().flying = true;
      player.onUpdateAbilities();
      player.teleportTo(level, x, y, z, java.util.Set.of(), yaw, pitch);
   }

   /** Builds all eight in the world far from anything and saves them as templates into this folder. */
   public static void saveAll(ServerLevel level, Path folder) throws IOException {
      Files.createDirectories(folder);
      for (int n = 1; n <= 8; n++) {
         Canvas c = draw(n);
         BlockPos origin = new BlockPos(-100_000 + n * 128, 64, 0);
         build(level, c, origin);
         StructureTemplate template = new StructureTemplate();
         template.fillFromWorld(level, origin, new Vec3i(SIZE, HEIGHT, SIZE), false, Blocks.AIR);
         template.setAuthor("solo_leveling");
         CompoundTag tag = template.save(new CompoundTag());
         Path file = folder.resolve("landscape_" + n + ".nbt");
         NbtIo.writeCompressed(tag, file);
         LOG.info("[solo_leveling landscapes] landscape {}: entry {}, {} spawns, saved to {}", n, c.entry, c.spawns.size(), file);
      }
   }
}
