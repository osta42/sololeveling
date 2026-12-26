package com.sololeveling;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Clearable;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.level.block.AnvilBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.MultifaceBlock;
import net.minecraft.world.level.block.SkullBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.AABB;

/**
 * The sealed gates' own space: the dimension {@code solo_leveling:gates}, empty and dark but for the gates being
 * fought. Every run gets its own place there, {@link #SPACING} blocks from the next, built by code from vanilla blocks
 * when the gate opens and wiped when it ends.
 *
 * <p>A gate is a chain of carved spaces along +x: an antechamber with the way out, two to four rooms (by rank), and
 * the Lord's hall, joined by winding tunnels. Each environment has its own room shape, palette and dressing:
 * <ul>
 * <li>Barrow: vaulted burial halls of mossy brick and deepslate, burial niches with candles and skulls, coffins,
 * soul-fire braziers and lanterns on chains, a throne on a dais;</li>
 * <li>Forge deep: octagonal blackstone halls with basalt ribs, lava glowing behind iron bars, anvils, blast furnaces,
 * lit copper bulbs, a great forge platform ringed by lavafalls;</li>
 * <li>Frozen reach: wide ice caverns of packed and blue ice and snow, icicles, ice spires, broken calcite pillars,
 * sea lanterns under the ice, a frozen dais ringed by spires;</li>
 * <li>Hive: clustered round cells of honeycomb, mud and dripstone, cobwebs, glow berries and lichen, clutches of
 * froglight eggs, organic stalk columns, a brood mound under a web canopy.</li>
 * </ul>
 * The walls are {@link #SHELL} blocks thick. Nothing can be broken inside (see {@link SealedGates}).
 */
public final class GateSpace {
   private static final org.slf4j.Logger LOG = com.mojang.logging.LogUtils.getLogger();
   public static final ResourceKey<Level> DIMENSION = ResourceKey.create(Registries.DIMENSION, ResourceLocation.fromNamespaceAndPath(SoloLeveling.MODID, "gates"));
   static final int SPACING = 1024;
   /** The floor of every gate's spaces; the floor blocks are one below. */
   static final int Y = 64;
   /** Slot numbers wrap after this many runs (a slot is wiped when its run ends, so a wrap only matters after a crash). */
   static final int SLOTS = 20_000;
   /** Cells set per tick while a gate is built. */
   static final int PER_TICK = 30_000;
   static final int SHELL = 2;
   private static final boolean TEST = Boolean.getBoolean("sololeveling.selftest");
   /** The game-test server has only the overworld: there the gates stand far out in it. */
   private static final int TEST_X = 400_000;
   private static final int SET = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;
   private static final byte AIR = 1;
   private static final byte WALL = 2;

   private GateSpace() {
   }

   /** The level the gates are in, or null when this world has no gate space. */
   public static ServerLevel level(MinecraftServer server) {
      ServerLevel level = server.getLevel(DIMENSION);
      return level != null ? level : TEST ? server.overworld() : null;
   }

   public static boolean is(Level level) {
      return level.dimension() == DIMENSION;
   }

   static int originX(ServerLevel level, int slot) {
      return (level.dimension() == DIMENSION ? 0 : TEST_X) + Math.floorMod(slot, SLOTS) * SPACING;
   }

   /** A room of the gate: its middle (on the floor), its reach and where its creatures appear. */
   public record Room(BlockPos centre, int radius, List<BlockPos> spawns) {
   }

   /** What was built for a gate: every place the fight needs. */
   public static final class Layout {
      public final GateRoll.Environment env;
      public BoundingBox box;
      /** Where hunters arrive, and the way out standing behind them. */
      public BlockPos entry;
      public BlockPos rift;
      public final List<Room> rooms = new ArrayList<>();
      public Room hall;
      /** The rift anchor of a hold, in the first room. */
      public BlockPos anchor;
      /** Where the Lord rises, and where its chest is set down. */
      public BlockPos lordSpot;
      public BlockPos chest;
      /** The seal across the way into the hall (a purge), and what it is made of. */
      public final List<BlockPos> seal = new ArrayList<>();
      public BlockState sealState;

      Layout(GateRoll.Environment env) {
         this.env = env;
      }

      public boolean inside(BlockPos pos) {
         return this.box != null && this.box.isInside(pos);
      }
   }

   // ---------------------------------------------------------------- noise

   private static long mix(long seed, int x, int y, int z) {
      long h = seed ^ x * 0x9E3779B97F4A7C15L ^ y * 0xC2B2AE3D27D4EB4FL ^ z * 0x165667B19E3779F9L;
      h = (h ^ h >>> 33) * 0xFF51AFD7ED558CCDL;
      h = (h ^ h >>> 33) * 0xC4CEB9FE1A85EC53L;
      return h ^ h >>> 33;
   }

   /** 0 to 1, fixed for a cell. */
   static double hash(long seed, int x, int y, int z) {
      return (mix(seed, x, y, z) >>> 11) * 0x1.0p-53;
   }

   /** Smooth value noise, -1 to 1. */
   static double noise(long seed, double x, double y, double z) {
      int x0 = (int)Math.floor(x);
      int y0 = (int)Math.floor(y);
      int z0 = (int)Math.floor(z);
      double fx = smooth(x - x0);
      double fy = smooth(y - y0);
      double fz = smooth(z - z0);
      double v = 0.0;
      for (int i = 0; i < 8; i++) {
         int dx = i & 1;
         int dy = i >> 1 & 1;
         int dz = i >> 2 & 1;
         double w = (dx == 1 ? fx : 1 - fx) * (dy == 1 ? fy : 1 - fy) * (dz == 1 ? fz : 1 - fz);
         v += w * hash(seed, x0 + dx, y0 + dy, z0 + dz);
      }
      return v * 2.0 - 1.0;
   }

   private static double smooth(double t) {
      return t * t * (3.0 - 2.0 * t);
   }

   // ---------------------------------------------------------------- the grid

   /** Which cells are open space and which are wall, over the gate's whole box. */
   static final class Grid {
      final int x0;
      final int y0;
      final int z0;
      final int sx;
      final int sy;
      final int sz;
      final byte[] cells;

      Grid(int x0, int y0, int z0, int x1, int y1, int z1) {
         this.x0 = x0;
         this.y0 = y0;
         this.z0 = z0;
         this.sx = x1 - x0 + 1;
         this.sy = y1 - y0 + 1;
         this.sz = z1 - z0 + 1;
         this.cells = new byte[this.sx * this.sy * this.sz];
      }

      int index(int x, int y, int z) {
         return ((x - this.x0) * this.sy + (y - this.y0)) * this.sz + (z - this.z0);
      }

      boolean in(int x, int y, int z) {
         return x >= this.x0 && y >= this.y0 && z >= this.z0 && x < this.x0 + this.sx && y < this.y0 + this.sy && z < this.z0 + this.sz;
      }

      byte get(int x, int y, int z) {
         return this.in(x, y, z) ? this.cells[this.index(x, y, z)] : 0;
      }

      boolean air(int x, int y, int z) {
         return this.get(x, y, z) == AIR;
      }

      boolean wall(int x, int y, int z) {
         return this.get(x, y, z) == WALL;
      }

      void open(int x, int y, int z) {
         if (this.in(x, y, z)) {
            this.cells[this.index(x, y, z)] = AIR;
         }
      }

      /** Walls: every empty cell within this many blocks of open space (a box reach, done one axis at a time). */
      void shell(int reach) {
         byte[] mark = new byte[this.cells.length];
         for (int i = 0; i < this.cells.length; i++) {
            mark[i] = this.cells[i] == AIR ? (byte)1 : 0;
         }
         int[] steps = {this.sy * this.sz, this.sz, 1};
         int[] sizes = {this.sx, this.sy, this.sz};
         for (int axis = 0; axis < 3; axis++) {
            byte[] next = mark.clone();
            for (int x = 0; x < this.sx; x++) {
               for (int y = 0; y < this.sy; y++) {
                  for (int z = 0; z < this.sz; z++) {
                     int i = (x * this.sy + y) * this.sz + z;
                     if (mark[i] == 0) {
                        continue;
                     }
                     int at = axis == 0 ? x : axis == 1 ? y : z;
                     for (int d = -reach; d <= reach; d++) {
                        int to = at + d;
                        if (to >= 0 && to < sizes[axis]) {
                           next[i + d * steps[axis]] = 1;
                        }
                     }
                  }
               }
            }
            mark = next;
         }
         for (int i = 0; i < this.cells.length; i++) {
            if (mark[i] == 1 && this.cells[i] == 0) {
               this.cells[i] = WALL;
            }
         }
      }
   }

   // ---------------------------------------------------------------- planning

   private enum Size {
      ENTRY, ROOM, HALL
   }

   /** How many rooms a gate of this rank has before its hall. */
   public static int rooms(Rank rank) {
      return rank.ordinal() <= Rank.D.ordinal() ? 2 : rank.ordinal() <= Rank.B.ordinal() ? 3 : 4;
   }

   /** A gate being built: the plan, and how far the placing has got. */
   public static class Work {
      final ServerLevel level;
      final Layout layout;
      final Grid grid;
      final long seed;
      final Map<Long, BlockState> deco = new HashMap<>();
      /** Blocks that look at their neighbours (bars, walls): their shapes are worked out once everything stands. */
      final List<BlockPos> shaped = new ArrayList<>();
      final boolean dark;
      int cursor;
      boolean done;

      Work(ServerLevel level, Layout layout, Grid grid, long seed, boolean dark) {
         this.level = level;
         this.layout = layout;
         this.grid = grid;
         this.seed = seed;
         this.dark = dark;
      }

      public Layout layout() {
         return this.layout;
      }

      public boolean done() {
         return this.done;
      }

      /** Places up to this many cells. True when the whole gate stands. */
      public boolean step(int budget) {
         if (this.done) {
            return true;
         }
         Grid g = this.grid;
         BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
         int total = g.cells.length;
         int end = Math.min(total, this.cursor + budget);
         for (int i = this.cursor; i < end; i++) {
            byte cell = g.cells[i];
            if (cell == 0) {
               continue;
            }
            int x = g.x0 + i / (g.sy * g.sz);
            int y = g.y0 + i / g.sz % g.sy;
            int z = g.z0 + i % g.sz;
            pos.set(x, y, z);
            BlockState placed = this.deco.remove(pos.asLong());
            if (placed == null) {
               placed = cell == AIR ? Blocks.AIR.defaultBlockState() : surface(this, x, y, z);
            }
            if (this.level.getBlockState(pos) != placed) {
               this.level.setBlock(pos, placed, SET);
            }
         }
         this.cursor = end;
         if (this.cursor < total) {
            return false;
         }
         // what is left of the dressing lies outside the grid (lava backs, caps)
         for (Map.Entry<Long, BlockState> entry : this.deco.entrySet()) {
            this.level.setBlock(pos.set(entry.getKey()), entry.getValue(), SET);
         }
         this.deco.clear();
         for (BlockPos at : this.shaped) {
            BlockState state = this.level.getBlockState(at);
            this.level.setBlock(at, Block.updateFromNeighbourShapes(state, this.level, at), SET);
         }
         this.done = true;
         return true;
      }

      void put(int x, int y, int z, BlockState state) {
         this.deco.put(BlockPos.asLong(x, y, z), state);
      }

      void put(BlockPos pos, BlockState state) {
         this.deco.put(pos.asLong(), state);
      }

      void shapedPut(int x, int y, int z, BlockState state) {
         this.put(x, y, z, state);
         this.shaped.add(new BlockPos(x, y, z));
      }

      boolean free(int x, int y, int z) {
         return this.grid.air(x, y, z) && !this.deco.containsKey(BlockPos.asLong(x, y, z));
      }
   }

   /** Plans a gate at this slot: carves it, dresses it and returns the work of placing it. */
   public static Work plan(ServerLevel level, int slot, GateRoll.Roll roll, Rank rank, long seed) {
      if (roll.plan() != null) {
         return new GateLaying(level, roll.plan(), new BlockPos(originX(level, slot), Y, 0), roll);
      }
      GateRoll.Environment env = roll.environment();
      RandomSource random = RandomSource.create(seed);
      Layout layout = new Layout(env);
      int ox = originX(level, slot);
      int oz = 0;
      int count = rooms(rank);
      // the path: antechamber, rooms that wander a little to either side, then the hall
      List<BlockPos> centres = new ArrayList<>();
      BlockPos entry = new BlockPos(ox, Y, oz);
      centres.add(entry);
      int x = ox;
      for (int i = 0; i < count; i++) {
         x += 30 + random.nextInt(6);
         centres.add(new BlockPos(x, Y, oz + (random.nextInt(19) - 9)));
      }
      x += 44;
      BlockPos hall = new BlockPos(x, Y, oz);
      centres.add(hall);
      Grid grid = new Grid(ox - 16, Y - 4, oz - 40, x + 30, Y + 34, oz + 40);
      List<BlockPos> niches = new ArrayList<>();
      for (int i = 0; i < centres.size(); i++) {
         Size size = i == 0 ? Size.ENTRY : i == centres.size() - 1 ? Size.HALL : Size.ROOM;
         carveRoom(grid, env, centres.get(i), size, seed + i, niches);
      }
      BlockPos[] sealAt = new BlockPos[1];
      Direction.Axis[] sealAxis = new Direction.Axis[1];
      for (int i = 0; i + 1 < centres.size(); i++) {
         carveTunnel(grid, env, centres.get(i), centres.get(i + 1), random, seed + 100 + i, i + 2 == centres.size() ? sealAt : null);
      }
      grid.shell(SHELL);
      layout.box = new BoundingBox(grid.x0, grid.y0, grid.z0, grid.x0 + grid.sx - 1, grid.y0 + grid.sy - 1, grid.z0 + grid.sz - 1);
      layout.entry = entry.offset(2, 0, 0);
      layout.rift = entry.offset(env == GateRoll.Environment.FORGE_DEEP ? -5 : -4, 0, 0);
      for (int i = 1; i < centres.size(); i++) {
         Size size = i == centres.size() - 1 ? Size.HALL : Size.ROOM;
         BlockPos c = centres.get(i);
         int radius = reach(env, size);
         Room room = new Room(c, radius, spawns(grid, c, radius, random));
         if (size == Size.HALL) {
            layout.hall = room;
         } else {
            layout.rooms.add(room);
         }
      }
      layout.lordSpot = hall.offset(Math.max(4, reach(env, Size.HALL) / 2), 0, 0);
      layout.chest = hall.offset(env == GateRoll.Environment.BARROW ? reach(env, Size.HALL) - 9 : -6, 0, 0);
      if (roll.clear() == GateRoll.Clear.HOLD) {
         layout.anchor = layout.rooms.getFirst().centre();
      }
      boolean dark = roll.twist() == GateRoll.Twist.DARKNESS;
      Work work = new Work(level, layout, grid, seed, dark);
      dress(work, centres, niches, random);
      if (sealAt[0] != null && roll.clear() == GateRoll.Clear.PURGE) {
         seal(work, sealAt[0]);
      }
      if (layout.anchor != null) {
         anchor(work, layout.anchor);
      }
      rift(work, layout.rift);
      return work;
   }

   /** How far a room of this size reaches from its middle, for waking it and spreading its creatures. */
   static int reach(GateRoll.Environment env, Size size) {
      return switch (size) {
         case ENTRY -> 6;
         case ROOM -> env == GateRoll.Environment.HIVE ? 9 : 11;
         case HALL -> env == GateRoll.Environment.HIVE ? 16 : 18;
      };
   }

   // ---------------------------------------------------------------- carving

   private static void carveRoom(Grid g, GateRoll.Environment env, BlockPos c, Size size, long seed, List<BlockPos> niches) {
      int cx = c.getX();
      int cz = c.getZ();
      switch (env) {
         case BARROW -> {
            int hx = size == Size.HALL ? 19 : size == Size.ROOM ? 11 : 6;
            int hz = size == Size.HALL ? 12 : size == Size.ROOM ? 7 : 5;
            int wall = size == Size.HALL ? 7 : size == Size.ROOM ? 5 : 4;
            int vault = size == Size.HALL ? 6 : size == Size.ROOM ? 3 : 2;
            for (int dx = -hx; dx <= hx; dx++) {
               for (int dz = -hz; dz <= hz; dz++) {
                  double across = dz / (hz + 0.5);
                  int top = wall + (int)Math.round(vault * Math.sqrt(Math.max(0.0, 1.0 - across * across)));
                  // the corners are cut back, so a hall is not a box
                  if (Math.abs(dx) + Math.abs(dz) > hx + hz - 3) {
                     top -= 2;
                     if (Math.abs(dx) + Math.abs(dz) > hx + hz - 1) {
                        continue;
                     }
                  }
                  for (int dy = 0; dy <= top; dy++) {
                     g.open(cx + dx, Y + dy, cz + dz);
                  }
               }
            }
            if (size != Size.ENTRY) {
               // burial niches along the long walls, two wide and three high, raised one block
               for (int dx = -hx + 3; dx <= hx - 4; dx++) {
                  if (Math.floorMod(dx, 5) > 1) {
                     continue;
                  }
                  for (int side = -1; side <= 1; side += 2) {
                     for (int depth = 1; depth <= 2; depth++) {
                        for (int dy = 1; dy <= 3; dy++) {
                           g.open(cx + dx, Y + dy, cz + side * (hz + depth));
                        }
                     }
                     niches.add(new BlockPos(cx + dx, Y + 1, cz + side * (hz + 2)));
                  }
               }
            }
         }
         case FORGE_DEEP -> {
            int r = size == Size.HALL ? 19 : size == Size.ROOM ? 12 : 7;
            int h = size == Size.HALL ? 14 : size == Size.ROOM ? 9 : 6;
            for (int dx = -r; dx <= r; dx++) {
               for (int dz = -r; dz <= r; dz++) {
                  if (Math.abs(dx) + Math.abs(dz) > r * 1.45) {
                     continue;
                  }
                  // a coffered ceiling: deeper bays between the ribs
                  int top = h + (Math.floorMod(dx, 5) != 0 && Math.floorMod(dz, 5) != 0 ? 1 : 0);
                  for (int dy = 0; dy < top; dy++) {
                     g.open(cx + dx, Y + dy, cz + dz);
                  }
               }
            }
         }
         case FROZEN_REACH -> {
            double rx = size == Size.HALL ? 21 : size == Size.ROOM ? 13 : 8;
            double ry = size == Size.HALL ? 14 : size == Size.ROOM ? 9 : 6;
            double rz = size == Size.HALL ? 18 : size == Size.ROOM ? 10 : 7;
            int ex = (int)rx + 4;
            int ez = (int)rz + 4;
            for (int dx = -ex; dx <= ex; dx++) {
               for (int dz = -ez; dz <= ez; dz++) {
                  for (int dy = 0; dy <= ry + 4; dy++) {
                     double n = noise(seed, (cx + dx) * 0.12, (Y + dy) * 0.16, (cz + dz) * 0.12) * 0.28;
                     double v = dx * dx / (rx * rx) + dy * dy / (ry * ry) + dz * dz / (rz * rz);
                     if (v <= 1.0 + n) {
                        g.open(cx + dx, Y + dy, cz + dz);
                     }
                  }
               }
            }
         }
         case HIVE -> {
            double big = size == Size.HALL ? 16.5 : size == Size.ROOM ? 8.5 : 6.0;
            double lift = size == Size.HALL ? 6.0 : size == Size.ROOM ? 2.5 : 1.5;
            sphere(g, cx, Y + lift, cz, big, seed);
            int cells = size == Size.HALL ? 8 : size == Size.ROOM ? 4 : 0;
            RandomSource random = RandomSource.create(seed);
            for (int k = 0; k < cells; k++) {
               double angle = Math.PI * 2.0 * k / cells + random.nextDouble() * 0.5;
               double sub = (size == Size.HALL ? 6.0 : 4.5) + random.nextDouble() * 1.5;
               double reach = big * 0.92;
               sphere(g, cx + Math.cos(angle) * reach, Y + sub * 0.55, cz + Math.sin(angle) * reach, sub, seed + k);
            }
         }
      }
   }

   private static void sphere(Grid g, double cx, double cy, double cz, double r, long seed) {
      int e = (int)Math.ceil(r) + 2;
      for (int dx = -e; dx <= e; dx++) {
         for (int dz = -e; dz <= e; dz++) {
            for (int dy = -e; dy <= e; dy++) {
               int x = (int)Math.floor(cx) + dx;
               int y = (int)Math.floor(cy) + dy;
               int z = (int)Math.floor(cz) + dz;
               if (y < Y) {
                  continue;
               }
               double ddx = x + 0.5 - cx;
               double ddy = y + 0.5 - cy;
               double ddz = z + 0.5 - cz;
               double wobble = noise(seed, x * 0.2, y * 0.2, z * 0.2) * 0.12;
               if (ddx * ddx + ddy * ddy * 1.15 + ddz * ddz <= r * r * (1.0 + wobble)) {
                  g.open(x, y, z);
               }
            }
         }
      }
   }

   /**
    * A winding tunnel from one room's middle to the next. {@code sealAt}, when given, receives a point a little way
    * back from where the tunnel meets the second room (the hall), for the seal.
    */
   private static void carveTunnel(Grid g, GateRoll.Environment env, BlockPos from, BlockPos to, RandomSource random, long seed, BlockPos[] sealAt) {
      double ax = from.getX();
      double az = from.getZ();
      double bx = to.getX();
      double bz = to.getZ();
      double length = Math.hypot(bx - ax, bz - az);
      double nx = -(bz - az) / length;
      double nz = (bx - ax) / length;
      double bend = (random.nextDouble() - 0.5) * 12.0;
      double mx = (ax + bx) / 2.0 + nx * bend;
      double mz = (az + bz) / 2.0 + nz * bend;
      double width = switch (env) {
         case BARROW -> 1.6;
         case FORGE_DEEP -> 2.6;
         case FROZEN_REACH -> 2.4;
         case HIVE -> 2.8;
      };
      int steps = (int)(length * 2.0);
      List<double[]> points = new ArrayList<>();
      for (int s = 0; s <= steps; s++) {
         double t = s / (double)steps;
         double px = (1 - t) * (1 - t) * ax + 2 * (1 - t) * t * mx + t * t * bx;
         double pz = (1 - t) * (1 - t) * az + 2 * (1 - t) * t * mz + t * t * bz;
         points.add(new double[]{px, pz});
      }
      if (sealAt != null) {
         // from the hall's side: the first point that the hall did not already open, then three blocks further back
         for (int s = points.size() - 1; s >= 0; s--) {
            double[] p = points.get(s);
            if (!g.air((int)Math.floor(p[0]), Y + 1, (int)Math.floor(p[1]))) {
               double[] back = points.get(Math.max(0, s - 6));
               sealAt[0] = new BlockPos((int)Math.floor(back[0]), Y, (int)Math.floor(back[1]));
               break;
            }
         }
      }
      for (double[] p : points) {
         double w = width + (env == GateRoll.Environment.FROZEN_REACH || env == GateRoll.Environment.HIVE ? noise(seed, p[0] * 0.15, 0, p[1] * 0.15) * 0.6 : 0.0);
         int e = (int)Math.ceil(w) + 1;
         for (int dx = -e; dx <= e; dx++) {
            for (int dz = -e; dz <= e; dz++) {
               int x = (int)Math.floor(p[0]) + dx;
               int z = (int)Math.floor(p[1]) + dz;
               double d = Math.hypot(x + 0.5 - p[0], z + 0.5 - p[1]);
               if (d > w) {
                  continue;
               }
               int top = switch (env) {
                  case BARROW -> d <= w - 1.0 ? 4 : 3;
                  case FORGE_DEEP -> d <= w - 1.0 ? 5 : 4;
                  case FROZEN_REACH, HIVE -> 2 + (int)Math.round(Math.sqrt(Math.max(0.0, w * w - d * d)) * 1.2);
               };
               for (int dy = 0; dy < top; dy++) {
                  g.open(x, Y + dy, z);
               }
            }
         }
      }
   }

   private static List<BlockPos> spawns(Grid g, BlockPos c, int radius, RandomSource random) {
      List<BlockPos> out = new ArrayList<>();
      for (int k = 0; k < 16 && out.size() < 8; k++) {
         double angle = Math.PI * 2.0 * k / 16.0 + random.nextDouble() * 0.3;
         double reach = radius * (0.45 + random.nextDouble() * 0.2);
         int x = c.getX() + (int)Math.round(Math.cos(angle) * reach);
         int z = c.getZ() + (int)Math.round(Math.sin(angle) * reach);
         if (g.air(x, Y, z) && g.air(x, Y + 1, z) && g.air(x, Y + 2, z) && g.wall(x, Y - 1, z)) {
            out.add(new BlockPos(x, Y, z));
         }
      }
      if (out.isEmpty()) {
         out.add(c);
      }
      return out;
   }

   // ---------------------------------------------------------------- surfaces

   /** What a wall cell is made of: floor, ceiling or wall face, by the environment's palette. */
   static BlockState surface(Work work, int x, int y, int z) {
      Grid g = work.grid;
      long seed = work.seed;
      boolean floor = g.air(x, y + 1, z);
      boolean ceiling = !floor && g.air(x, y - 1, z);
      double patch = noise(seed + 7, x * 0.16, y * 0.16, z * 0.16) * 0.5 + 0.5;
      double grain = hash(seed, x, y, z);
      double pick = patch * 0.55 + grain * 0.45;
      return switch (work.layout.env) {
         case BARROW -> floor ? pick(pick, Blocks.STONE_BRICKS, 0.30, Blocks.MOSSY_COBBLESTONE, 0.42, Blocks.COARSE_DIRT, 0.58, Blocks.ROOTED_DIRT, 0.66,
               Blocks.PACKED_MUD, 0.76, Blocks.CRACKED_STONE_BRICKS, 0.88, Blocks.GRAVEL)
            : ceiling ? pick(pick, Blocks.DEEPSLATE_TILES, 0.35, Blocks.CRACKED_DEEPSLATE_TILES, 0.55, Blocks.COBBLED_DEEPSLATE, 0.8, Blocks.MOSSY_STONE_BRICKS)
            : pick(pick, Blocks.MOSSY_STONE_BRICKS, 0.28, Blocks.STONE_BRICKS, 0.52, Blocks.CRACKED_STONE_BRICKS, 0.64, Blocks.COBBLED_DEEPSLATE, 0.78,
               Blocks.TUFF_BRICKS, 0.92, Blocks.MOSSY_COBBLESTONE);
         case FORGE_DEEP -> floor ? (Math.floorMod(x, 6) == 0 || Math.floorMod(z, 6) == 0 ? Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState()
               : pick(pick, Blocks.POLISHED_BLACKSTONE, 0.45, Blocks.SMOOTH_BASALT, 0.7, Blocks.DEEPSLATE_TILES, 0.9, Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS))
            : ceiling ? pick(pick, Blocks.BASALT, 0.4, Blocks.BLACKSTONE, 0.75, Blocks.POLISHED_BASALT, 0.93, Blocks.MAGMA_BLOCK)
            : pick(pick, Blocks.POLISHED_BLACKSTONE_BRICKS, 0.34, Blocks.BLACKSTONE, 0.56, Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS, 0.7, Blocks.POLISHED_BASALT, 0.86,
               Blocks.MAGMA_BLOCK, 0.92, Blocks.GILDED_BLACKSTONE, 0.95, Blocks.BASALT);
         case FROZEN_REACH -> floor ? pick(pick, Blocks.SNOW_BLOCK, 0.42, Blocks.PACKED_ICE, 0.68, Blocks.CALCITE, 0.8, Blocks.BLUE_ICE, 0.9, Blocks.SNOW_BLOCK)
            : ceiling ? pick(pick, Blocks.PACKED_ICE, 0.45, Blocks.BLUE_ICE, 0.75, Blocks.SNOW_BLOCK)
            : pick(pick, Blocks.PACKED_ICE, 0.38, Blocks.SNOW_BLOCK, 0.6, Blocks.BLUE_ICE, 0.78, Blocks.CALCITE, 0.9, Blocks.POLISHED_DIORITE);
         case HIVE -> floor ? pick(pick, Blocks.PACKED_MUD, 0.3, Blocks.COARSE_DIRT, 0.46, Blocks.HONEYCOMB_BLOCK, 0.64, Blocks.MOSS_BLOCK, 0.78, Blocks.ROOTED_DIRT, 0.9,
               Blocks.MUD_BRICKS)
            : ceiling ? pick(pick, Blocks.HONEYCOMB_BLOCK, 0.45, Blocks.PACKED_MUD, 0.7, Blocks.DRIPSTONE_BLOCK, 0.88, Blocks.SHROOMLIGHT)
            : pick(pick, Blocks.PACKED_MUD, 0.24, Blocks.HONEYCOMB_BLOCK, 0.48, Blocks.MUD_BRICKS, 0.62, Blocks.DRIPSTONE_BLOCK, 0.74, Blocks.MUSHROOM_STEM, 0.84,
               Blocks.TERRACOTTA, 0.95, Blocks.OCHRE_FROGLIGHT);
      };
   }

   /** Picks a block by thresholds: block, upper bound, block, upper bound, ..., last block. */
   private static BlockState pick(double v, Object... table) {
      for (int i = 0; i + 1 < table.length; i += 2) {
         if (v < (Double)table[i + 1]) {
            return ((Block)table[i]).defaultBlockState();
         }
      }
      return ((Block)table[table.length - 1]).defaultBlockState();
   }

   // ---------------------------------------------------------------- dressing

   private static void dress(Work work, List<BlockPos> centres, List<BlockPos> niches, RandomSource random) {
      Grid g = work.grid;
      List<BlockPos> floors = new ArrayList<>();
      List<BlockPos> ceilings = new ArrayList<>();
      for (int x = g.x0; x < g.x0 + g.sx; x++) {
         for (int z = g.z0; z < g.z0 + g.sz; z++) {
            for (int y = g.y0; y < g.y0 + g.sy; y++) {
               if (!g.air(x, y, z)) {
                  continue;
               }
               if (g.wall(x, y - 1, z)) {
                  floors.add(new BlockPos(x, y, z));
               }
               if (g.wall(x, y + 1, z)) {
                  ceilings.add(new BlockPos(x, y, z));
               }
            }
         }
      }
      BlockPos hall = centres.getLast();
      switch (work.layout.env) {
         case BARROW -> barrow(work, centres, hall, niches, floors, ceilings, random);
         case FORGE_DEEP -> forge(work, centres, hall, floors, ceilings, random);
         case FROZEN_REACH -> frozen(work, centres, hall, floors, ceilings, random);
         case HIVE -> hive(work, centres, hall, floors, ceilings, random);
      }
   }

   private static boolean byWall(Grid g, BlockPos p) {
      for (Direction d : Direction.Plane.HORIZONTAL) {
         if (g.wall(p.getX() + d.getStepX(), p.getY(), p.getZ() + d.getStepZ())) {
            return true;
         }
      }
      return false;
   }

   /** Open space straight down from here, counting this cell. */
   private static int headroom(Grid g, BlockPos ceiling) {
      int n = 0;
      while (g.air(ceiling.getX(), ceiling.getY() - n, ceiling.getZ()) && n < 40) {
         n++;
      }
      return n;
   }

   /** A lantern hanging from the ceiling on a chain of this length. */
   private static void hang(Work work, BlockPos ceiling, int chain, Block lantern) {
      for (int i = 0; i < chain; i++) {
         work.put(ceiling.getX(), ceiling.getY() - i, ceiling.getZ(), Blocks.CHAIN.defaultBlockState());
      }
      work.put(ceiling.getX(), ceiling.getY() - chain, ceiling.getZ(), lantern.defaultBlockState().setValue(LanternBlock.HANGING, true));
   }

   /** The highest open cell above a floor point (the ceiling over it), or null. */
   private static BlockPos ceilingOver(Grid g, int x, int z) {
      if (!g.air(x, Y, z)) {
         return null;
      }
      int y = Y;
      while (g.air(x, y + 1, z) && y < Y + 40) {
         y++;
      }
      return new BlockPos(x, y, z);
   }

   /** A column from the floor to the ceiling, its foot and head in another block. */
   private static void column(Work work, int x, int z, BlockState body, BlockState ends) {
      BlockPos top = ceilingOver(work.grid, x, z);
      if (top == null) {
         return;
      }
      for (int y = Y; y <= top.getY(); y++) {
         work.put(x, y, z, y == Y || y == top.getY() ? ends : body);
      }
   }

   private static void barrow(Work work, List<BlockPos> centres, BlockPos hall, List<BlockPos> niches, List<BlockPos> floors, List<BlockPos> ceilings,
      RandomSource random) {
      Grid g = work.grid;
      for (BlockPos p : ceilings) {
         double roll = random.nextDouble();
         if (roll < 0.06) {
            work.put(p, Blocks.HANGING_ROOTS.defaultBlockState());
         } else if (roll < 0.09 && byWall(g, p)) {
            work.put(p, Blocks.COBWEB.defaultBlockState());
         } else if (roll < 0.1 && !work.dark && headroom(g, p) >= 6) {
            hang(work, p, 1 + random.nextInt(3), Blocks.SOUL_LANTERN);
         }
      }
      for (BlockPos n : niches) {
         if (!work.free(n.getX(), n.getY(), n.getZ())) {
            continue;
         }
         double roll = random.nextDouble();
         if (roll < 0.45) {
            work.put(n, Blocks.CANDLE.defaultBlockState().setValue(CandleBlock.CANDLES, 1 + random.nextInt(4)).setValue(CandleBlock.LIT, !work.dark || roll < 0.15));
         } else if (roll < 0.75) {
            work.put(n, Blocks.SKELETON_SKULL.defaultBlockState().setValue(SkullBlock.ROTATION, random.nextInt(16)));
         } else {
            work.put(n, Blocks.STONE_BRICK_SLAB.defaultBlockState());
         }
      }
      for (BlockPos p : floors) {
         if (p.getY() == Y && byWall(g, p) && random.nextDouble() < 0.012) {
            work.put(p, Blocks.BONE_BLOCK.defaultBlockState());
         }
      }
      for (int i = 1; i < centres.size(); i++) {
         BlockPos c = centres.get(i);
         boolean big = c == hall;
         int hx = big ? 19 : 11;
         int hz = big ? 12 : 7;
         // pillars: four in a room, two rows in the hall
         List<int[]> at = new ArrayList<>();
         if (big) {
            for (int dx = -hx + 4; dx <= hx - 8; dx += 6) {
               at.add(new int[]{dx, hz - 4});
               at.add(new int[]{dx, -hz + 4});
            }
         } else {
            at.add(new int[]{-hx + 3, hz - 3});
            at.add(new int[]{-hx + 3, -hz + 3});
            at.add(new int[]{hx - 3, hz - 3});
            at.add(new int[]{hx - 3, -hz + 3});
         }
         for (int[] a : at) {
            column(work, c.getX() + a[0], c.getZ() + a[1], Blocks.POLISHED_DEEPSLATE.defaultBlockState(), Blocks.CHISELED_DEEPSLATE.defaultBlockState());
         }
         // braziers down the middle
         for (int dx = -hx + 5; dx <= hx - 5; dx += big ? 9 : 8) {
            for (int side = -1; side <= 1; side += 2) {
               int bx = c.getX() + dx;
               int bz = c.getZ() + side * (big ? 6 : 3);
               if (work.free(bx, Y, bz) && work.free(bx, Y + 1, bz)) {
                  work.shapedPut(bx, Y, bz, Blocks.MOSSY_STONE_BRICK_WALL.defaultBlockState());
                  work.put(bx, Y + 1, bz, work.dark ? Blocks.SOUL_CAMPFIRE.defaultBlockState().setValue(BlockStateProperties.LIT, false)
                     : Blocks.SOUL_CAMPFIRE.defaultBlockState());
               }
            }
         }
         // a chandelier over the middle
         BlockPos top = ceilingOver(g, c.getX(), c.getZ());
         if (top != null && !work.dark) {
            hang(work, top, big ? 4 : 2, Blocks.SOUL_LANTERN);
         }
         if (big) {
            // coffins in rows
            for (int dx = -hx + 6; dx <= hx - 12; dx += 7) {
               for (int side = -1; side <= 1; side += 2) {
                  coffin(work, c.getX() + dx, c.getZ() + side * 9, random);
               }
            }
            throne(work, c.offset(hx - 4, 0, 0));
         } else if (random.nextBoolean()) {
            coffin(work, c.getX(), c.getZ() + (random.nextBoolean() ? 4 : -4), random);
         }
      }
   }

   private static void coffin(Work work, int x, int z, RandomSource random) {
      for (int i = 0; i < 3; i++) {
         if (!work.free(x + i, Y, z) || !work.free(x + i, Y + 1, z)) {
            return;
         }
      }
      for (int i = 0; i < 3; i++) {
         work.put(x + i, Y, z, (i == 0 ? Blocks.CHISELED_STONE_BRICKS : Blocks.STONE_BRICKS).defaultBlockState());
         work.put(x + i, Y + 1, z, Blocks.DEEPSLATE_TILE_SLAB.defaultBlockState());
      }
      if (random.nextBoolean()) {
         work.put(x, Y + 1, z, Blocks.SKELETON_SKULL.defaultBlockState().setValue(SkullBlock.ROTATION, 4));
      }
   }

   /** The Mound King's seat: a stepped dais, a throne of blackstone, skulls and soul fire. Faces -x. */
   private static void throne(Work work, BlockPos back) {
      int bx = back.getX();
      int bz = back.getZ();
      for (int dx = -5; dx <= 0; dx++) {
         for (int dz = -4; dz <= 4; dz++) {
            boolean upper = dx >= -3 && Math.abs(dz) <= 2;
            work.put(bx + dx, Y, bz + dz, (dx == -5 ? Blocks.POLISHED_DEEPSLATE_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.EAST)
               : Blocks.POLISHED_DEEPSLATE.defaultBlockState()));
            if (upper) {
               work.put(bx + dx, Y + 1, bz + dz, dx == -3 ? Blocks.DEEPSLATE_TILE_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.EAST)
                  : Blocks.DEEPSLATE_TILES.defaultBlockState());
            }
         }
      }
      work.put(bx - 1, Y + 2, bz, Blocks.BLACKSTONE_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.EAST));
      work.shapedPut(bx - 1, Y + 2, bz - 1, Blocks.POLISHED_BLACKSTONE_WALL.defaultBlockState());
      work.shapedPut(bx - 1, Y + 2, bz + 1, Blocks.POLISHED_BLACKSTONE_WALL.defaultBlockState());
      for (int dy = 2; dy <= 5; dy++) {
         work.put(bx, Y + dy, bz, (dy == 5 ? Blocks.CHISELED_POLISHED_BLACKSTONE : Blocks.POLISHED_BLACKSTONE_BRICKS).defaultBlockState());
      }
      work.put(bx, Y + 6, bz, Blocks.WITHER_SKELETON_SKULL.defaultBlockState().setValue(SkullBlock.ROTATION, 4));
      for (int side = -1; side <= 1; side += 2) {
         work.put(bx - 1, Y + 2, bz + side * 2, Blocks.SOUL_CAMPFIRE.defaultBlockState().setValue(BlockStateProperties.LIT, !work.dark));
         work.put(bx, Y + 2, bz + side * 2, Blocks.SKELETON_SKULL.defaultBlockState().setValue(SkullBlock.ROTATION, 4));
      }
   }

   private static void forge(Work work, List<BlockPos> centres, BlockPos hall, List<BlockPos> floors, List<BlockPos> ceilings, RandomSource random) {
      Grid g = work.grid;
      for (BlockPos p : ceilings) {
         double roll = random.nextDouble();
         if (roll < 0.012 && headroom(g, p) >= 6) {
            if (work.dark) {
               for (int i = 0; i < 3; i++) {
                  work.put(p.getX(), p.getY() - i, p.getZ(), Blocks.CHAIN.defaultBlockState());
               }
            } else {
               hang(work, p, 1 + random.nextInt(4), Blocks.LANTERN);
            }
         } else if (roll < 0.03 && headroom(g, p) >= 5) {
            int length = 2 + random.nextInt(4);
            for (int i = 0; i < length; i++) {
               work.put(p.getX(), p.getY() - i, p.getZ(), Blocks.CHAIN.defaultBlockState());
            }
         }
      }
      // lava behind iron bars, in the walls at the floor
      for (BlockPos p : floors) {
         if (p.getY() != Y || random.nextDouble() > 0.12) {
            continue;
         }
         for (Direction d : Direction.Plane.HORIZONTAL) {
            int fx = p.getX() + d.getStepX();
            int fz = p.getZ() + d.getStepZ();
            int bx = fx + d.getStepX();
            int bz = fz + d.getStepZ();
            boolean ok = true;
            for (int dy = 0; dy <= 2 && ok; dy++) {
               ok = g.wall(fx, Y + dy, fz) && !work.deco.containsKey(BlockPos.asLong(fx, Y + dy, fz)) && !g.air(bx, Y + dy, bz);
            }
            if (!ok || Math.floorMod(fx + fz, 3) != 0) {
               continue;
            }
            Direction left = d.getClockWise();
            for (int dy = 0; dy <= 2; dy++) {
               work.shapedPut(fx, Y + dy, fz, Blocks.IRON_BARS.defaultBlockState());
               work.put(bx, Y + dy, bz, work.dark && dy > 0 ? Blocks.MAGMA_BLOCK.defaultBlockState() : Blocks.LAVA.defaultBlockState());
               // keep the lava in: walls around it where the shell is thin
               cap(work, bx + d.getStepX(), Y + dy, bz + d.getStepZ());
               cap(work, bx + left.getStepX(), Y + dy, bz + left.getStepZ());
               cap(work, bx - left.getStepX(), Y + dy, bz - left.getStepZ());
            }
            cap(work, bx, Y - 1, bz);
            cap(work, bx, Y + 3, bz);
            break;
         }
      }
      for (BlockPos p : floors) {
         if (p.getY() != Y || !byWall(g, p) || !work.free(p.getX(), p.getY(), p.getZ())) {
            continue;
         }
         double roll = random.nextDouble();
         if (roll < 0.012) {
            work.put(p, Blocks.ANVIL.defaultBlockState().setValue(AnvilBlock.FACING, Direction.Plane.HORIZONTAL.getRandomDirection(random)));
         } else if (roll < 0.022) {
            work.put(p, Blocks.BLAST_FURNACE.defaultBlockState().setValue(AbstractFurnaceBlock.LIT, !work.dark));
         } else if (roll < 0.03) {
            work.put(p, Blocks.LAVA_CAULDRON.defaultBlockState());
         } else if (roll < 0.036) {
            work.put(p, Blocks.SMITHING_TABLE.defaultBlockState());
         } else if (roll < 0.042) {
            work.put(p, Blocks.IRON_BLOCK.defaultBlockState());
            work.put(p.above(), Blocks.CHAIN.defaultBlockState());
         }
      }
      // lit copper bulbs set into the walls, head high
      for (BlockPos p : floors) {
         if (p.getY() != Y || work.dark || random.nextDouble() > 0.03) {
            continue;
         }
         for (Direction d : Direction.Plane.HORIZONTAL) {
            int fx = p.getX() + d.getStepX();
            int fz = p.getZ() + d.getStepZ();
            if (g.wall(fx, Y + 3, fz) && g.air(p.getX(), Y + 3, p.getZ()) && !work.deco.containsKey(BlockPos.asLong(fx, Y + 3, fz))) {
               work.put(fx, Y + 3, fz, Blocks.WAXED_COPPER_BULB.defaultBlockState().setValue(BlockStateProperties.LIT, true));
               break;
            }
         }
      }
      for (int i = 1; i < centres.size(); i++) {
         BlockPos c = centres.get(i);
         boolean big = c == hall;
         int r = big ? 19 : 12;
         // basalt ribs across the ceiling
         for (int dx = -r; dx <= r; dx++) {
            for (int dz = -r; dz <= r; dz++) {
               if (Math.floorMod(c.getX() + dx, 5) != 0 && Math.floorMod(c.getZ() + dz, 5) != 0) {
                  continue;
               }
               BlockPos top = ceilingOver(g, c.getX() + dx, c.getZ() + dz);
               if (top != null && top.getY() > Y + 6 && work.free(top.getX(), top.getY(), top.getZ())) {
                  work.put(top, Blocks.POLISHED_BASALT.defaultBlockState());
               }
            }
         }
         // four corner columns
         int k = big ? 12 : 7;
         for (int[] a : new int[][]{{k, k}, {k, -k}, {-k, k}, {-k, -k}}) {
            column(work, c.getX() + a[0], c.getZ() + a[1], Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState(), Blocks.CHISELED_POLISHED_BLACKSTONE.defaultBlockState());
         }
         if (big) {
            greatForge(work, c);
         } else {
            // a work station in the middle
            work.put(c.getX(), Y, c.getZ(), Blocks.ANVIL.defaultBlockState());
            work.put(c.getX() + 1, Y, c.getZ(), Blocks.BLAST_FURNACE.defaultBlockState().setValue(AbstractFurnaceBlock.LIT, !work.dark));
            work.put(c.getX() - 1, Y, c.getZ(), Blocks.LAVA_CAULDRON.defaultBlockState());
         }
      }
   }

   private static void cap(Work work, int x, int y, int z) {
      if (!work.grid.air(x, y, z) && !work.deco.containsKey(BlockPos.asLong(x, y, z))) {
         work.put(x, y, z, Blocks.BASALT.defaultBlockState());
      }
   }

   /** The hall's forge: a raised round platform with anvils and furnaces, and four lavafalls caged in iron. */
   private static void greatForge(Work work, BlockPos c) {
      Grid g = work.grid;
      for (int dx = -5; dx <= 5; dx++) {
         for (int dz = -5; dz <= 5; dz++) {
            double d = Math.hypot(dx, dz);
            if (d > 5.2) {
               continue;
            }
            int x = c.getX() + dx;
            int z = c.getZ() + dz;
            if (d > 4.2) {
               Direction out = Math.abs(dx) > Math.abs(dz) ? (dx > 0 ? Direction.WEST : Direction.EAST) : (dz > 0 ? Direction.NORTH : Direction.SOUTH);
               work.put(x, Y, z, Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS.defaultBlockState().setValue(StairBlock.FACING, out));
            } else {
               work.put(x, Y, z, (d < 1.5 ? Blocks.CHISELED_POLISHED_BLACKSTONE : Blocks.POLISHED_BLACKSTONE_BRICKS).defaultBlockState());
            }
         }
      }
      work.put(c.getX(), Y + 1, c.getZ(), Blocks.ANVIL.defaultBlockState().setValue(AnvilBlock.FACING, Direction.EAST));
      work.put(c.getX() + 1, Y + 1, c.getZ(), Blocks.CHIPPED_ANVIL.defaultBlockState().setValue(AnvilBlock.FACING, Direction.EAST));
      for (int[] a : new int[][]{{3, 0}, {-3, 0}, {0, 3}, {0, -3}}) {
         work.put(c.getX() + a[0], Y + 1, c.getZ() + a[1], Blocks.BLAST_FURNACE.defaultBlockState().setValue(AbstractFurnaceBlock.LIT, !work.dark));
         work.put(c.getX() + a[0], Y + 2, c.getZ() + a[1], Blocks.LAVA_CAULDRON.defaultBlockState());
      }
      for (int[] a : new int[][]{{9, 9}, {9, -9}, {-9, 9}, {-9, -9}}) {
         int x = c.getX() + a[0];
         int z = c.getZ() + a[1];
         BlockPos top = ceilingOver(g, x, z);
         if (top == null) {
            continue;
         }
         for (int y = Y; y <= top.getY(); y++) {
            for (int ox = -1; ox <= 1; ox++) {
               for (int oz = -1; oz <= 1; oz++) {
                  if (ox == 0 && oz == 0) {
                     continue;
                  }
                  if (g.air(x + ox, y, z + oz)) {
                     work.shapedPut(x + ox, y, z + oz, Blocks.IRON_BARS.defaultBlockState());
                  }
               }
            }
            work.put(x, y, z, Blocks.AIR.defaultBlockState());
         }
         work.put(x, top.getY(), z, work.dark ? Blocks.MAGMA_BLOCK.defaultBlockState() : Blocks.LAVA.defaultBlockState());
         work.put(x, Y - 1, z, Blocks.MAGMA_BLOCK.defaultBlockState());
      }
   }

   private static void frozen(Work work, List<BlockPos> centres, BlockPos hall, List<BlockPos> floors, List<BlockPos> ceilings, RandomSource random) {
      Grid g = work.grid;
      for (BlockPos p : ceilings) {
         double roll = random.nextDouble();
         int room = headroom(g, p);
         if (roll < 0.07 && room >= 5) {
            // icicles: ice, then a thin tip
            int length = 1 + random.nextInt(Math.min(4, room - 3));
            for (int i = 0; i < length; i++) {
               work.put(p.getX(), p.getY() - i, p.getZ(), (i == 0 ? Blocks.BLUE_ICE : Blocks.PACKED_ICE).defaultBlockState());
            }
            work.shapedPut(p.getX(), p.getY() - length, p.getZ(), Blocks.LIGHT_BLUE_STAINED_GLASS_PANE.defaultBlockState());
         } else if (roll < 0.085 && !work.dark) {
            work.put(p.getX(), p.getY() + 1, p.getZ(), Blocks.PEARLESCENT_FROGLIGHT.defaultBlockState());
         } else if (roll < 0.092 && !work.dark && room >= 6) {
            hang(work, p, 1 + random.nextInt(3), Blocks.SOUL_LANTERN);
         }
      }
      for (BlockPos p : floors) {
         if (p.getY() != Y || !work.free(p.getX(), p.getY(), p.getZ())) {
            continue;
         }
         double roll = random.nextDouble();
         if (roll < 0.012 && !work.dark) {
            work.put(p.getX(), Y - 1, p.getZ(), Blocks.SEA_LANTERN.defaultBlockState());
         } else if (roll < 0.02 && byWall(g, p)) {
            spire(work, p.getX(), p.getZ(), 2 + random.nextInt(4));
         } else if (roll < 0.026) {
            work.put(p, Blocks.SNOW.defaultBlockState().setValue(BlockStateProperties.LAYERS, 1 + random.nextInt(2)));
         }
      }
      for (int i = 1; i < centres.size(); i++) {
         BlockPos c = centres.get(i);
         boolean big = c == hall;
         if (big) {
            // a frozen dais with a seat of ice and quartz, ringed by tall spires
            for (int dx = -5; dx <= 5; dx++) {
               for (int dz = -5; dz <= 5; dz++) {
                  double d = Math.hypot(dx, dz);
                  if (d <= 5.2) {
                     work.put(c.getX() + 6 + dx, Y, c.getZ() + dz, (d > 4.2 ? Blocks.PACKED_ICE : d < 1.5 ? Blocks.CHISELED_QUARTZ_BLOCK : Blocks.BLUE_ICE).defaultBlockState());
                  }
               }
            }
            work.put(c.getX() + 9, Y + 1, c.getZ(), Blocks.QUARTZ_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.EAST));
            for (int dy = 1; dy <= 4; dy++) {
               work.put(c.getX() + 10, Y + dy, c.getZ(), (dy == 4 ? Blocks.CHISELED_QUARTZ_BLOCK : Blocks.QUARTZ_PILLAR).defaultBlockState());
            }
            for (int k = 0; k < 10; k++) {
               double a = Math.PI * 2.0 * k / 10.0;
               spire(work, c.getX() + (int)Math.round(Math.cos(a) * 14), c.getZ() + (int)Math.round(Math.sin(a) * 12), 7 + random.nextInt(5));
            }
         } else {
            // broken calcite pillars, one fallen
            for (int k = 0; k < 3; k++) {
               double a = random.nextDouble() * Math.PI * 2.0;
               int px = c.getX() + (int)Math.round(Math.cos(a) * 7);
               int pz = c.getZ() + (int)Math.round(Math.sin(a) * 5);
               int h = 2 + random.nextInt(4);
               for (int dy = 0; dy < h && work.free(px, Y + dy, pz); dy++) {
                  work.put(px, Y + dy, pz, (dy == 0 ? Blocks.CHISELED_QUARTZ_BLOCK : random.nextBoolean() ? Blocks.CALCITE : Blocks.POLISHED_DIORITE).defaultBlockState());
               }
            }
            int fx = c.getX() - 3;
            int fz = c.getZ() + (random.nextBoolean() ? 4 : -4);
            for (int dx = 0; dx < 4; dx++) {
               if (work.free(fx + dx, Y, fz)) {
                  work.put(fx + dx, Y, fz, Blocks.QUARTZ_PILLAR.defaultBlockState().setValue(BlockStateProperties.AXIS, Direction.Axis.X));
               }
            }
            spire(work, c.getX() + 2, c.getZ() - 2, 3 + random.nextInt(3));
         }
      }
   }

   /** An ice spire: a broad foot of packed ice tapering to a blue-ice needle. */
   private static void spire(Work work, int x, int z, int height) {
      Grid g = work.grid;
      for (int dy = 0; dy < height; dy++) {
         if (!g.air(x, Y + dy, z)) {
            return;
         }
         work.put(x, Y + dy, z, (dy >= height - 2 ? Blocks.BLUE_ICE : Blocks.PACKED_ICE).defaultBlockState());
         if (dy < height / 3) {
            for (Direction d : Direction.Plane.HORIZONTAL) {
               if (work.free(x + d.getStepX(), Y + dy, z + d.getStepZ())) {
                  work.put(x + d.getStepX(), Y + dy, z + d.getStepZ(), Blocks.PACKED_ICE.defaultBlockState());
               }
            }
         }
      }
   }

   private static void hive(Work work, List<BlockPos> centres, BlockPos hall, List<BlockPos> floors, List<BlockPos> ceilings, RandomSource random) {
      Grid g = work.grid;
      for (BlockPos p : ceilings) {
         double roll = random.nextDouble();
         int room = headroom(g, p);
         if (roll < 0.07) {
            work.put(p, Blocks.COBWEB.defaultBlockState());
         } else if (roll < 0.11 && room >= 5) {
            int length = 1 + random.nextInt(Math.min(4, room - 3));
            for (int i = 0; i < length; i++) {
               boolean end = i == length - 1;
               work.put(p.getX(), p.getY() - i, p.getZ(), (end ? Blocks.CAVE_VINES : Blocks.CAVE_VINES_PLANT).defaultBlockState()
                  .setValue(BlockStateProperties.BERRIES, !work.dark && random.nextInt(3) > 0));
            }
         }
      }
      // glow lichen creeping on the walls
      for (BlockPos p : floors) {
         for (int dy = 0; dy <= 3; dy++) {
            int y = p.getY() + dy;
            if (!work.free(p.getX(), y, p.getZ()) || random.nextDouble() > 0.012) {
               continue;
            }
            for (Direction d : Direction.Plane.HORIZONTAL) {
               if (g.wall(p.getX() + d.getStepX(), y, p.getZ() + d.getStepZ())) {
                  work.put(p.getX(), y, p.getZ(), Blocks.GLOW_LICHEN.defaultBlockState().setValue(MultifaceBlock.getFaceProperty(d), true));
                  break;
               }
            }
         }
      }
      for (BlockPos p : floors) {
         if (!work.free(p.getX(), p.getY(), p.getZ())) {
            continue;
         }
         double roll = random.nextDouble();
         if (roll < 0.014 && byWall(g, p)) {
            // a clutch of eggs: froglights on a bed of honeycomb
            work.put(p.getX(), p.getY() - 1, p.getZ(), Blocks.HONEYCOMB_BLOCK.defaultBlockState());
            work.put(p, (work.dark ? Blocks.MUSHROOM_STEM : random.nextInt(4) == 0 ? Blocks.VERDANT_FROGLIGHT : Blocks.OCHRE_FROGLIGHT).defaultBlockState());
         } else if (roll < 0.03 && byWall(g, p)) {
            work.put(p, Blocks.COBWEB.defaultBlockState());
         } else if (roll < 0.04) {
            work.put(p, (random.nextBoolean() ? Blocks.BROWN_MUSHROOM : Blocks.MOSS_CARPET).defaultBlockState());
         }
      }
      for (int i = 1; i < centres.size(); i++) {
         BlockPos c = centres.get(i);
         boolean big = c == hall;
         // organic stalks from floor to roof
         int stalks = big ? 6 : 2;
         for (int k = 0; k < stalks; k++) {
            double a = Math.PI * 2.0 * k / stalks + random.nextDouble();
            double reach = big ? 10.0 : 4.5;
            stalk(work, c.getX() + (int)Math.round(Math.cos(a) * reach), c.getZ() + (int)Math.round(Math.sin(a) * reach));
         }
         if (big) {
            // the brood mound under a web canopy
            for (int dx = -5; dx <= 5; dx++) {
               for (int dz = -5; dz <= 5; dz++) {
                  double d = Math.hypot(dx, dz);
                  int h = (int)Math.round(Math.sqrt(Math.max(0.0, 25.0 - d * d)) * 0.5);
                  for (int dy = 0; dy < h; dy++) {
                     work.put(c.getX() + dx, Y + dy, c.getZ() + dz, (dy == h - 1 && random.nextBoolean() ? Blocks.HONEYCOMB_BLOCK : Blocks.PACKED_MUD).defaultBlockState());
                  }
                  if (d > 2.5 && d < 3.6 && h > 0 && !work.dark) {
                     work.put(c.getX() + dx, Y + h, c.getZ() + dz, (random.nextBoolean() ? Blocks.OCHRE_FROGLIGHT : Blocks.PEARLESCENT_FROGLIGHT).defaultBlockState());
                  }
               }
            }
            for (int dx = -8; dx <= 8; dx++) {
               for (int dz = -8; dz <= 8; dz++) {
                  BlockPos top = ceilingOver(g, c.getX() + dx, c.getZ() + dz);
                  if (top != null && random.nextDouble() < 0.35 && work.free(top.getX(), top.getY() - 1, top.getZ())) {
                     work.put(top.getX(), top.getY() - 1, top.getZ(), Blocks.COBWEB.defaultBlockState());
                  }
               }
            }
         }
      }
   }

   /** A stalk of mushroom stem, thick at the foot, with a cap of shroomlight under the roof. */
   private static void stalk(Work work, int x, int z) {
      BlockPos top = ceilingOver(work.grid, x, z);
      if (top == null) {
         return;
      }
      for (int y = Y; y <= top.getY(); y++) {
         boolean foot = y - Y < 2 || top.getY() - y < 1;
         work.put(x, y, z, (y == top.getY() && !work.dark ? Blocks.SHROOMLIGHT : Blocks.MUSHROOM_STEM).defaultBlockState());
         if (foot) {
            for (Direction d : Direction.Plane.HORIZONTAL) {
               if (work.free(x + d.getStepX(), y, z + d.getStepZ())) {
                  work.put(x + d.getStepX(), y, z + d.getStepZ(), Blocks.MUSHROOM_STEM.defaultBlockState());
               }
            }
         }
      }
   }

   // ---------------------------------------------------------------- the seal, the anchor, the way out

   /** The seal across the tunnel into the hall: every open cell of the tunnel's section there. */
   private static void seal(Work work, BlockPos at) {
      Grid g = work.grid;
      Layout layout = work.layout;
      layout.sealState = switch (layout.env) {
         case BARROW, FORGE_DEEP -> Blocks.IRON_BARS.defaultBlockState();
         case FROZEN_REACH -> Blocks.BLUE_ICE.defaultBlockState();
         case HIVE -> Blocks.HONEYCOMB_BLOCK.defaultBlockState();
      };
      // across the tunnel, which runs mostly along x: a slab one block thick in x
      for (int dz = -5; dz <= 5; dz++) {
         for (int dy = 0; dy <= 8; dy++) {
            int x = at.getX();
            int y = Y + dy;
            int z = at.getZ() + dz;
            if (g.air(x, y, z)) {
               layout.seal.add(new BlockPos(x, y, z));
               if (layout.sealState.is(Blocks.IRON_BARS)) {
                  work.shapedPut(x, y, z, layout.sealState);
               } else {
                  work.put(x, y, z, layout.sealState);
               }
            }
         }
      }
   }

   /** The rift anchor of a hold: a lodestone on crying obsidian, on a round plinth, crowned with an end rod. */
   private static void anchor(Work work, BlockPos at) {
      for (int dx = -2; dx <= 2; dx++) {
         for (int dz = -2; dz <= 2; dz++) {
            if (Math.abs(dx) + Math.abs(dz) <= 3) {
               work.put(at.getX() + dx, Y - 1, at.getZ() + dz, (Math.abs(dx) + Math.abs(dz) <= 1 ? Blocks.CRYING_OBSIDIAN : Blocks.POLISHED_BLACKSTONE_BRICKS).defaultBlockState());
               work.put(at.getX() + dx, Y, at.getZ() + dz, Blocks.AIR.defaultBlockState());
            }
         }
      }
      work.put(at.getX(), Y, at.getZ(), Blocks.CRYING_OBSIDIAN.defaultBlockState());
      work.put(at.getX(), Y + 1, at.getZ(), Blocks.LODESTONE.defaultBlockState());
      work.put(at.getX(), Y + 2, at.getZ(), Blocks.END_ROD.defaultBlockState());
   }

   /** The way out behind the arrivals: a standing ring of crying obsidian and the environment's stone (lit when cleared). */
   private static void rift(Work work, BlockPos at) {
      Block stone = switch (work.layout.env) {
         case BARROW -> Blocks.CHISELED_STONE_BRICKS;
         case FORGE_DEEP -> Blocks.CHISELED_POLISHED_BLACKSTONE;
         case FROZEN_REACH -> Blocks.CHISELED_QUARTZ_BLOCK;
         case HIVE -> Blocks.CHISELED_TUFF_BRICKS;
      };
      for (int k = 0; k < 20; k++) {
         double a = Math.PI * 2.0 * k / 20.0;
         int y = Y + 2 + (int)Math.round(Math.sin(a) * 2.6);
         int z = at.getZ() + (int)Math.round(Math.cos(a) * 2.6);
         if (y >= Y) {
            work.put(at.getX(), y, z, (k % 5 == 0 ? Blocks.CRYING_OBSIDIAN : stone).defaultBlockState());
         }
      }
   }

   // ---------------------------------------------------------------- wiping

   private static final class Wipe {
      final ServerLevel level;
      final BoundingBox box;
      final Deque<ChunkPos> chunks = new ArrayDeque<>();

      Wipe(ServerLevel level, BoundingBox box) {
         this.level = level;
         this.box = box;
         ChunkPos.rangeClosed(new ChunkPos(SectionPos.blockToSectionCoord(box.minX()), SectionPos.blockToSectionCoord(box.minZ())),
            new ChunkPos(SectionPos.blockToSectionCoord(box.maxX()), SectionPos.blockToSectionCoord(box.maxZ()))).forEach(this.chunks::add);
      }
   }

   private static final Deque<Wipe> WIPES = new ArrayDeque<>();

   /** Starts emptying a gate's place, a few chunks a tick. */
   static void wipe(ServerLevel level, BoundingBox box) {
      if (box != null) {
         WIPES.add(new Wipe(level, box));
      }
   }

   /** Empties it now (tests). */
   static void wipeNow(ServerLevel level, BoundingBox box) {
      if (box == null) {
         return;
      }
      Wipe wipe = new Wipe(level, box);
      while (!wipe.chunks.isEmpty()) {
         clear(wipe, wipe.chunks.poll());
      }
      end(wipe);
   }

   static void tick() {
      Wipe wipe = WIPES.peek();
      if (wipe == null) {
         return;
      }
      for (int i = 0; i < 4 && !wipe.chunks.isEmpty(); i++) {
         clear(wipe, wipe.chunks.poll());
      }
      if (wipe.chunks.isEmpty()) {
         WIPES.poll();
         end(wipe);
      }
   }

   static void reset() {
      WIPES.clear();
   }

   private static void clear(Wipe wipe, ChunkPos at) {
      ServerLevel level = wipe.level;
      BoundingBox box = wipe.box;
      LevelChunk chunk = level.getChunk(at.x, at.z);
      BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
      BlockState air = Blocks.AIR.defaultBlockState();
      int x0 = Math.max(box.minX(), at.getMinBlockX());
      int x1 = Math.min(box.maxX(), at.getMaxBlockX());
      int z0 = Math.max(box.minZ(), at.getMinBlockZ());
      int z1 = Math.min(box.maxZ(), at.getMaxBlockZ());
      for (int index = 0; index < chunk.getSectionsCount(); index++) {
         LevelChunkSection section = chunk.getSection(index);
         int baseY = SectionPos.sectionToBlockCoord(chunk.getSectionYFromSectionIndex(index));
         if (section.hasOnlyAir() || baseY > box.maxY() || baseY + 15 < box.minY()) {
            continue;
         }
         for (int y = Math.max(baseY, box.minY()); y <= Math.min(baseY + 15, box.maxY()); y++) {
            for (int x = x0; x <= x1; x++) {
               for (int z = z0; z <= z1; z++) {
                  if (section.getBlockState(x & 15, y & 15, z & 15).isAir()) {
                     continue;
                  }
                  pos.set(x, y, z);
                  Clearable.tryClear(chunk.getBlockEntity(pos));
                  level.setBlock(pos, air, SET | Block.UPDATE_SUPPRESS_DROPS);
               }
            }
         }
      }
   }

   private static void end(Wipe wipe) {
      AABB space = AABB.of(wipe.box).inflate(4.0);
      for (Entity entity : wipe.level.getEntities((Entity)null, space, entity -> !(entity instanceof Player))) {
         entity.discard();
      }
   }

   static void log(String what, Object... args) {
      LOG.info("[solo_leveling] gates: " + what, args);
   }
}
