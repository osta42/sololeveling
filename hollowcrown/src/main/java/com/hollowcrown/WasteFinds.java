package com.hollowcrown;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CrossCollisionBlock;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.block.state.properties.WallSide;
import net.minecraft.world.level.chunk.ChunkAccess;

/**
 * The Greywaste's small finds between its places: caches, ore, wrecks and bones. The land is cut into cells of CELL
 * blocks; each cell decides by its own number whether it holds a find, which, and where, so chunks agree and every world
 * has the same ones. A find is built whole, once, on the real height of every column it stands on.
 */
final class WasteFinds {
   /** With the shares below about one find to 130 by 130 blocks. */
   private static final int CELL = 110, REACH = 13;
   /** How many cells of each land hold a find: dunes, ridges, channels, craters, flats, buried. */
   private static final double[] SHARE = {0.6, 0.62, 0.95, 0.95, 0.5, 0.85};

   /** A kind of find: how often it comes in each land, how uneven its ground may be, and its builder. */
   private record Kind(String name, int[] often, int uneven, Consumer<Find> build) {
   }

   private static final Kind[] KINDS = {
         //                       dunes ridges channels craters flats buried
         new Kind("lost-pack", new int[] {4, 4, 4, 3, 5, 2}, 3, WasteFinds::pack),
         new Kind("cold-camp", new int[] {2, 5, 5, 2, 3, 4}, 2, WasteFinds::camp),
         new Kind("wagon", new int[] {6, 0, 4, 0, 5, 2}, 2, WasteFinds::wagon),
         new Kind("graves", new int[] {3, 3, 2, 1, 3, 6}, 2, WasteFinds::graves),
         new Kind("giant-bones", new int[] {6, 2, 5, 3, 5, 1}, 3, WasteFinds::bones),
         new Kind("ore-outcrop", new int[] {1, 8, 5, 7, 1, 1}, 4, WasteFinds::ore),
         new Kind("cellar", new int[] {0, 0, 0, 0, 2, 9}, 2, WasteFinds::cellar),
         new Kind("fallen-standard", new int[] {4, 3, 2, 3, 4, 2}, 2, WasteFinds::standard),
         new Kind("dry-well", new int[] {1, 0, 3, 0, 3, 6}, 2, WasteFinds::well),
         new Kind("strongbox", new int[] {4, 1, 4, 2, 4, 1}, 2, WasteFinds::strongbox),
         new Kind("shrine-niche", new int[] {1, 5, 3, 2, 1, 4}, 2, WasteFinds::niche),
         new Kind("hollow-trunk", new int[] {4, 2, 3, 2, 1, 3}, 3, WasteFinds::trunk),
         new Kind("stone-head", new int[] {3, 1, 1, 2, 4, 3}, 3, WasteFinds::head),
         new Kind("last-stand", new int[] {2, 4, 2, 5, 3, 2}, 2, WasteFinds::stand),
         new Kind("sky-iron", new int[] {2, 1, 0, 6, 4, 0}, 3, WasteFinds::skyIron),
         new Kind("stranded-boat", new int[] {0, 0, 7, 0, 1, 0}, 3, WasteFinds::boat),
         new Kind("prospect", new int[] {0, 5, 4, 5, 1, 0}, 2, WasteFinds::prospect)};

   private static final Map<Long, Optional<Find>> CELLS = new ConcurrentHashMap<>();

   private WasteFinds() {
   }

   static void place(ChunkAccess chunk) {
      int x0 = chunk.getPos().getMinBlockX(), z0 = chunk.getPos().getMinBlockZ();
      for (int cx = Math.floorDiv(x0 - REACH, CELL); cx <= Math.floorDiv(x0 + 15 + REACH, CELL); cx++) {
         for (int cz = Math.floorDiv(z0 - REACH, CELL); cz <= Math.floorDiv(z0 + 15 + REACH, CELL); cz++) {
            Find f = at(cx, cz);
            if (f != null && f.x + REACH >= x0 && f.x - REACH <= x0 + 15 && f.z + REACH >= z0 && f.z - REACH <= z0 + 15) {
               f.write(chunk);
            }
         }
      }
   }

   /** True within `reach` blocks of a find's middle: for whatever else wants to stand on the ash (Flora's trees). */
   static boolean near(int x, int z, int reach) {
      for (int cx = Math.floorDiv(x - reach, CELL); cx <= Math.floorDiv(x + reach, CELL); cx++) {
         for (int cz = Math.floorDiv(z - reach, CELL); cz <= Math.floorDiv(z + reach, CELL); cz++) {
            Find f = at(cx, cz);
            if (f != null && Math.hypot(f.x - x, f.z - z) <= reach) {
               return true;
            }
         }
      }
      return false;
   }

   /** Every find: name, x, z. For maps and pictures. */
   static List<String> all() {
      List<String> out = new ArrayList<>();
      int n = Region.FOG_WALL / CELL + 1;
      for (int cx = -n; cx <= n; cx++) {
         for (int cz = -n; cz <= n; cz++) {
            Find f = at(cx, cz);
            if (f != null) {
               out.add(f.kind.name + " " + f.x + " " + f.z + " " + Waste.land(f.x, f.z) + " " + f.turn.ordinal() + (f.chest ? " chest" : ""));
            }
         }
      }
      return out;
   }

   private static Find at(int cx, int cz) {
      long key = (long) cx << 32 | cz & 0xFFFFFFFFL;
      Optional<Find> known = CELLS.get(key);
      if (known == null) {
         known = Optional.ofNullable(choose(cx, cz));
         CELLS.put(key, known);
      }
      return known.orElse(null);
   }

   private static double unit(int a, int b, int salt) {
      return (Terrain.hash(a, b, salt) & 0xFFFF) / 65536.0;
   }

   /** What a cell holds: a few spots are tried, the first that suits is built. */
   private static Find choose(int cx, int cz) {
      double mx = Math.hypot(cx * CELL + CELL / 2.0, cz * CELL + CELL / 2.0);
      if (mx < Region.RANGE_OUTER - 100 || mx > Region.FOG_WALL + CELL) {
         return null;
      }
      double keep = unit(cx, cz, 8001);
      for (int attempt = 0; attempt < 14; attempt++) {
         int x = cx * CELL + (int) (CELL * unit(cx, cz, 8010 + attempt)), z = cz * CELL + (int) (CELL * unit(cx, cz, 8030 + attempt));
         double r = Math.hypot(x, z);
         if (r < Region.RANGE_OUTER + 30 || r > Region.FOG_WALL - 45 || !Range.ash(x, z, r) || Terrain.trail(x, z) < REACH + 7 || RingLine.way(x, z) < REACH + 7
               || Waste.near(x, z, REACH + 8) || Camps.near(x, z, REACH + 12) || Flora.stands(x, z, REACH - 5)) {
            continue;
         }
         int land = Waste.land(x, z);
         if (keep >= SHARE[land]) {
            return null;
         }
         int lo = Integer.MAX_VALUE, hi = Integer.MIN_VALUE;
         for (int dx = -5; dx <= 5; dx += 5) {
            for (int dz = -5; dz <= 5; dz += 5) {
               int g = Terrain.height(x + dx, z + dz);
               lo = Math.min(lo, g);
               hi = Math.max(hi, g);
            }
         }
         int sum = 0;
         for (Kind k : KINDS) {
            sum += hi - lo <= k.uneven ? k.often[land] : 0;
         }
         if (sum == 0) {
            continue;
         }
         int pick = (int) (sum * unit(x, z, 8050));
         for (Kind k : KINDS) {
            pick -= hi - lo <= k.uneven ? k.often[land] : 0;
            if (pick < 0) {
               Find f = new Find(k, x, z, land);
               k.build.accept(f);
               f.finish();
               return f;
            }
         }
      }
      return null;
   }

   // ---- one find ----

   private static BlockState b(Block block) {
      return block.defaultBlockState();
   }

   private static BlockState axis(Block log, Direction.Axis axis) {
      return b(log).setValue(BlockStateProperties.AXIS, axis);
   }

   private static BlockState slab(Block slab, boolean top) {
      return b(slab).setValue(BlockStateProperties.SLAB_TYPE, top ? SlabType.TOP : SlabType.BOTTOM);
   }

   private static BlockState stair(Block stair, Direction facing, boolean upside) {
      return b(stair).setValue(BlockStateProperties.HORIZONTAL_FACING, facing).setValue(BlockStateProperties.HALF, upside ? Half.TOP : Half.BOTTOM);
   }

   /** A trapdoor standing upright, its back to `facing`. */
   private static BlockState flap(Block trapdoor, Direction facing) {
      return b(trapdoor).setValue(BlockStateProperties.HORIZONTAL_FACING, facing).setValue(BlockStateProperties.OPEN, true);
   }

   private static BlockState flat(Block trapdoor, boolean top) {
      return b(trapdoor).setValue(BlockStateProperties.HALF, top ? Half.TOP : Half.BOTTOM);
   }

   private static BlockState facing(Block block, Direction d) {
      return b(block).setValue(BlockStateProperties.HORIZONTAL_FACING, d);
   }

   /** Blocks at dx, dz round the find's middle, turned as a whole by quarter turns. Heights are blocks above y0, the middle's ground. */
   private static final class Find {
      private record Spot(int x, int y, int z, BlockState state, CompoundTag tag) {
      }

      final Kind kind;
      final int x, z, y0, land;
      private final Rotation turn;
      private final Map<Long, Spot> blocks = new HashMap<>();
      private Map<Long, List<Spot>> byChunk;
      boolean chest;

      Find(Kind kind, int x, int z, int land) {
         this.kind = kind;
         this.x = x;
         this.z = z;
         this.land = land;
         this.y0 = Terrain.height(x, z);
         this.turn = Rotation.values()[Terrain.hash(x, z, 8100) >>> 5 & 3];
      }

      /** 0 to n-1, this find's own, different for each `salt`. */
      int roll(int salt, int n) {
         return (Terrain.hash(this.x, this.z, 8200 + salt) >>> 4) % n;
      }

      boolean chance(int salt, double p) {
         return unit(this.x, this.z, 8300 + salt) < p;
      }

      private int wx(int dx, int dz) {
         return this.x + switch (this.turn) {
            case CLOCKWISE_90 -> -dz;
            case CLOCKWISE_180 -> -dx;
            case COUNTERCLOCKWISE_90 -> dz;
            default -> dx;
         };
      }

      private int wz(int dx, int dz) {
         return this.z + switch (this.turn) {
            case CLOCKWISE_90 -> dx;
            case CLOCKWISE_180 -> -dz;
            case COUNTERCLOCKWISE_90 -> -dx;
            default -> dz;
         };
      }

      /** The ground of a column, over y0. */
      int g(int dx, int dz) {
         return Terrain.height(this.wx(dx, dz), this.wz(dx, dz)) - this.y0;
      }

      /** A steady number from 0 to 1 for one block. */
      double u(int dx, int up, int dz) {
         return unit(this.wx(dx, dz), this.wz(dx, dz), 8400 + up);
      }

      double noise(double dx, double dz, double size, int salt) {
         return Terrain.noise((this.x + dx) / size, (this.z + dz) / size, salt);
      }

      void put(int dx, int up, int dz, BlockState state) {
         this.put(dx, up, dz, state, null);
      }

      private void put(int dx, int up, int dz, BlockState state, CompoundTag tag) {
         if (Math.abs(dx) > REACH || Math.abs(dz) > REACH) {
            throw new IllegalStateException(this.kind.name + " builds beyond its reach: " + dx + " " + dz);
         }
         int x = this.wx(dx, dz), y = this.y0 + up, z = this.wz(dx, dz);
         if (tag == null && state.getBlock() instanceof EntityBlock) {
            tag = new CompoundTag();
            tag.putString("id", "DUMMY"); // the game makes the block's own entity when the chunk is ready: skulls and pots need it to show
         }
         if (tag != null) {
            tag.putInt("x", x);
            tag.putInt("y", y);
            tag.putInt("z", z);
         }
         this.blocks.put(BlockPos.asLong(x, y, z), new Spot(x, y, z, state.rotate(this.turn), tag));
      }

      void put(int dx, int up, int dz, Block block) {
         this.put(dx, up, dz, b(block));
      }

      /** `up` blocks over the column's own ground: 0 is the ground itself. */
      void on(int dx, int up, int dz, BlockState state) {
         this.put(dx, this.g(dx, dz) + up, dz, state);
      }

      void on(int dx, int up, int dz, Block block) {
         this.on(dx, up, dz, b(block));
      }

      BlockState get(int dx, int up, int dz) {
         Spot s = this.blocks.get(BlockPos.asLong(this.wx(dx, dz), this.y0 + up, this.wz(dx, dz)));
         return s == null ? null : s.state;
      }

      /** Fills from the ground up to `up`, so nothing hangs over a dip. */
      void foot(int dx, int up, int dz, BlockState state) {
         for (int y = Math.min(this.g(dx, dz), up); y <= up; y++) {
            this.put(dx, y, dz, state);
         }
      }

      /** A chest with the small table. Its lid is kept free. */
      void chest(int dx, int up, int dz, Direction face) {
         CompoundTag tag = new CompoundTag();
         tag.putString("id", "minecraft:chest");
         tag.putString("LootTable", HollowCrown.MODID + ":waste/chests/cache");
         this.put(dx, up, dz, facing(Blocks.CHEST, face), tag);
         BlockState lid = this.get(dx, up + 1, dz);
         if (lid == null || lid.canOcclude()) {
            this.put(dx, up + 1, dz, Blocks.AIR);
         }
         this.chest = true;
      }

      /** Loose ash heaped in a smooth low mound round dx, dz, only where nothing stands yet. Build first, drift last. */
      void drift(double cx, double cz, double rx, double rz, double high) {
         for (int dx = (int) Math.floor(cx - rx); dx <= Math.ceil(cx + rx); dx++) {
            for (int dz = (int) Math.floor(cz - rz); dz <= Math.ceil(cz + rz); dz++) {
               double q = Math.hypot((dx - cx) / rx, (dz - cz) / rz) + 0.18 * this.noise(dx, dz, 3, 8501);
               double rise = high * (1 - Terrain.smooth(0, 1, q));
               if (rise < 0.1 || Math.max(Math.abs(dx), Math.abs(dz)) > REACH) {
                  continue;
               }
               int x = this.wx(dx, dz), z = this.wz(dx, dz), ground = Terrain.height(x, z);
               Spot floor = this.blocks.get(BlockPos.asLong(x, ground, z));
               if (floor != null && floor.state.isAir()) {
                  continue; // the find is hollow here: loose ash would fall in
               }
               double s = Terrain.exact(x, z) + 0.5 + rise;
               int full = (int) Math.floor(s), y = ground + 1;
               for (; y <= full && this.free(x, y, z); y++) {
                  this.blocks.put(BlockPos.asLong(x, y, z), new Spot(x, y, z, b(Blocks.LIGHT_GRAY_CONCRETE_POWDER), null));
               }
               int thin = (int) ((s - full) * 8);
               if (y == full + 1 && thin > 0 && this.free(x, y, z)) {
                  this.blocks.put(BlockPos.asLong(x, y, z), new Spot(x, y, z, Fill.state(Mat.of(Mat.ASH_LAYERS, thin)), null));
               }
            }
         }
      }

      private boolean free(int x, int y, int z) {
         return !this.blocks.containsKey(BlockPos.asLong(x, y, z));
      }

      /** A drift from the windward side, the world's west; behind the find instead where that would bury its open front. */
      void windDrift(double off, double r, double high) {
         double[] west = switch (this.turn) {
            case CLOCKWISE_90 -> new double[] {0, off};
            case CLOCKWISE_180 -> new double[] {off, 0};
            case COUNTERCLOCKWISE_90 -> new double[] {0, -off};
            default -> new double[] {-off, 0};
         };
         boolean alongX = this.kind.name.equals("hollow-trunk") || this.kind.name.equals("stone-head");
         double side = alongX ? (west[0] < 0 ? -1 : 1) : (west[1] > 0 ? -1 : 1);
         this.drift(side * west[0], side * west[1], r, r, high);
      }

      /** The hard rock of the land this stands in. */
      BlockState rock(int dx, int up, int dz) {
         double n = this.noise(dx + up * 0.7, dz - up * 0.5, 3.1, 8502) + 0.5 * (this.u(dx, up, dz) - 0.5);
         Block[] kinds = switch (this.land) {
            case Waste.RIDGES -> new Block[] {Blocks.BLACKSTONE, Blocks.DEEPSLATE, Blocks.SMOOTH_BASALT};
            case Waste.CRATERS -> new Block[] {Blocks.SMOOTH_BASALT, Blocks.COBBLED_DEEPSLATE, Blocks.BLACKSTONE};
            case Waste.CHANNELS -> new Block[] {Blocks.TUFF, Blocks.STONE, Blocks.ANDESITE};
            default -> new Block[] {Blocks.TUFF, Blocks.ANDESITE, Blocks.COBBLED_DEEPSLATE};
         };
         return b(kinds[n > 0.22 ? 0 : n > -0.25 ? 1 : 2]);
      }

      BlockState brick(int dx, int up, int dz) {
         double n = this.u(dx, up, dz);
         return b(n < 0.45 ? Blocks.STONE_BRICKS : n < 0.75 ? Blocks.CRACKED_STONE_BRICKS : n < 0.9 ? Blocks.COBBLESTONE : Blocks.ANDESITE);
      }

      /** A rounded rock, sunk a third into the ground. */
      void boulder(double cx, double cz, double r, double high) {
         int base = this.g((int) Math.round(cx), (int) Math.round(cz));
         for (int dx = (int) Math.floor(cx - r - 1); dx <= cx + r + 1; dx++) {
            for (int dz = (int) Math.floor(cz - r - 1); dz <= cz + r + 1; dz++) {
               double q = Math.hypot(dx - cx, dz - cz) / r + 0.3 * this.noise(dx, dz, 2.6, 8503);
               int top = base + (int) Math.round(high * Math.sqrt(Math.max(0, 1 - q * q)) - 0.3);
               if (q < 1) {
                  for (int up = Math.min(top, this.g(dx, dz)); up <= top; up++) {
                     this.put(dx, up, dz, this.rock(dx, up, dz));
                  }
               }
            }
         }
      }

      /** Joins fences, bars and walls to their neighbours and sorts the blocks by chunk. */
      void finish() {
         for (Map.Entry<Long, Spot> e : this.blocks.entrySet()) {
            Spot s = e.getValue();
            BlockState state = s.state;
            boolean wall = state.getBlock() instanceof WallBlock;
            if (!wall && !(state.getBlock() instanceof CrossCollisionBlock)) {
               continue;
            }
            int sides = 0;
            boolean[] joined = new boolean[4];
            for (Direction d : Direction.Plane.HORIZONTAL) {
               Spot n = this.blocks.get(BlockPos.asLong(s.x + d.getStepX(), s.y, s.z + d.getStepZ()));
               boolean join = n != null && (n.state.canOcclude() && n.state.isCollisionShapeFullBlock(net.minecraft.world.level.EmptyBlockGetter.INSTANCE, BlockPos.ZERO)
                     || (wall ? n.state.getBlock() instanceof WallBlock : n.state.getBlock().getClass() == state.getBlock().getClass()));
               joined[d.get2DDataValue()] = join;
               sides += join ? 1 : 0;
               if (wall) {
                  state = state.setValue(d == Direction.NORTH ? WallBlock.NORTH_WALL : d == Direction.SOUTH ? WallBlock.SOUTH_WALL : d == Direction.EAST ? WallBlock.EAST_WALL : WallBlock.WEST_WALL,
                        join ? WallSide.LOW : WallSide.NONE);
               } else {
                  state = state.setValue(d == Direction.NORTH ? CrossCollisionBlock.NORTH : d == Direction.SOUTH ? CrossCollisionBlock.SOUTH : d == Direction.EAST ? CrossCollisionBlock.EAST : CrossCollisionBlock.WEST, join);
               }
            }
            if (wall) {
               state = state.setValue(WallBlock.UP, !(sides == 2 && joined[0] == joined[2]) || this.blocks.containsKey(BlockPos.asLong(s.x, s.y + 1, s.z)));
            }
            e.setValue(new Spot(s.x, s.y, s.z, state, s.tag));
         }
         this.byChunk = this.blocks.values().stream().collect(java.util.stream.Collectors.groupingBy(s -> (long) (s.x >> 4) << 32 | s.z >> 4 & 0xFFFFFFFFL));
      }

      void write(ChunkAccess chunk) {
         for (Spot s : this.byChunk.getOrDefault((long) chunk.getPos().x << 32 | chunk.getPos().z & 0xFFFFFFFFL, List.of())) {
            Marks.put(chunk, s.x, s.y, s.z, s.state);
            if (s.tag != null) {
               chunk.setBlockEntityNbt(s.tag.copy());
            }
         }
      }
   }

   // ---- the kinds. x runs along a find, z across it. ----

   private static final Direction N = Direction.NORTH, E = Direction.EAST, S = Direction.SOUTH, W = Direction.WEST;
   private static final Direction.Axis X = Direction.Axis.X, Y = Direction.Axis.Y, Z = Direction.Axis.Z;

   private static BlockState skull(int turn) {
      return b(Blocks.SKELETON_SKULL).setValue(BlockStateProperties.ROTATION_16, turn & 15);
   }

   /** What one hunter left: a chest for a pack, a bedroll, and mostly the hunter. */
   private static void pack(Find f) {
      int v = f.roll(1, 3);
      Block roll = f.chance(2, 0.5) ? Blocks.BROWN_CARPET : Blocks.GREEN_CARPET;
      if (v == 0) {
         // against a rock, a torn sheet pegged from it
         f.boulder(0, -2, 2.4, 3.4);
         for (int x = -1; x <= 1; x++) {
            int up = f.g(x, 0);
            f.put(x, up + 3, 0, slab(Blocks.SPRUCE_SLAB, false));
            if (x != 1) {
               f.put(x, up + 2, 1, slab(Blocks.SPRUCE_SLAB, true));
            }
         }
         f.on(-1, 1, 1, Blocks.SPRUCE_FENCE);
         f.on(2, 1, 1, Blocks.SPRUCE_FENCE);
         f.on(2, 2, 1, Blocks.SPRUCE_FENCE);
         f.on(0, 1, 1, roll);
         f.on(0, 1, 2, roll);
         f.chest(1, f.g(1, 0) + 1, 0, S);
         f.on(-1, 1, 3, skull(f.roll(3, 16)));
      } else if (v == 1) {
         // in the open, a staff with a rag still upright to find it by
         f.chest(0, f.g(0, 0) + 1, 0, S);
         for (int up = 1; up <= 3; up++) {
            f.on(-1, up, -1, Blocks.SPRUCE_FENCE);
         }
         f.on(-1, 3, 0, facing(f.chance(4, 0.5) ? Blocks.BROWN_WALL_BANNER : Blocks.GRAY_WALL_BANNER, S));
         f.on(-1, 3, -1, Blocks.STRIPPED_SPRUCE_WOOD);
         f.on(2, 1, 1, roll);
         f.on(3, 1, 1, roll);
         f.on(1, 1, 2, skull(f.roll(3, 16)));
         f.on(3, 1, -1, Blocks.DECORATED_POT);
      } else {
         // sat down with their back to a dead stump
         for (int up = 1; up <= 2; up++) {
            f.on(0, up, -1, axis(Blocks.SPRUCE_LOG, Y));
         }
         f.on(-1, 1, -1, axis(Blocks.SPRUCE_WOOD, X));
         f.on(1, 1, -2, axis(Blocks.SPRUCE_WOOD, Z));
         f.on(0, 1, 0, axis(Blocks.BONE_BLOCK, Y));
         f.on(0, 2, 0, skull(0));
         f.on(0, 1, 1, slab(Blocks.SMOOTH_QUARTZ_SLAB, false));
         f.chest(2, f.g(2, 0) + 1, 0, S);
         f.on(-2, 1, 1, flat(Blocks.SPRUCE_TRAPDOOR, false));
      }
      f.windDrift(3, 3.5, 1.1);
   }

   /** A camp nobody came back to: a dead fire, seats, a tent coming down. */
   private static void camp(Find f) {
      f.on(0, 0, 0, Blocks.COARSE_DIRT);
      f.on(0, 1, 0, b(Blocks.CAMPFIRE).setValue(BlockStateProperties.LIT, false));
      for (int[] s : new int[][] {{1, 1}, {-1, 1}, {1, -1}, {-1, -1}}) {
         f.on(s[0], 0, s[1], f.u(s[0], 0, s[1]) < 0.5 ? Blocks.BLACK_CONCRETE_POWDER : Blocks.GRAVEL);
      }
      f.on(3, 1, -1, axis(Blocks.STRIPPED_SPRUCE_LOG, Z));
      f.on(3, 1, 0, axis(Blocks.STRIPPED_SPRUCE_LOG, Z));
      f.on(-3, 1, 1, axis(Blocks.SPRUCE_LOG, Z));
      f.on(0, 1, 3, stair(Blocks.SPRUCE_STAIRS, S, false));
      Block cloth = new Block[] {Blocks.LIGHT_GRAY_WOOL, Blocks.BROWN_WOOL, Blocks.GRAY_WOOL}[f.roll(1, 3)];
      Block other = cloth == Blocks.GRAY_WOOL ? Blocks.LIGHT_GRAY_WOOL : Blocks.GRAY_WOOL;
      int base = f.g(0, -6), half = f.chance(2, 0.5) ? 3 : 2;
      // the ridge runs along x at z -6; one end has dropped
      for (int x = -half; x <= half; x++) {
         int sag = x == half ? 1 : 0;
         for (int side = -1; side <= 1; side += 2) {
            for (int k = 1; k <= 2; k++) {
               int up = base + 3 - k - (k == 1 ? sag : 0), z = -6 + side * k;
               boolean torn = f.u(x, k, z) < 0.24 || side == 1 && k == 2 && Math.abs(x) <= 1;
               if (!torn) {
                  f.foot(x, Math.max(up, f.g(x, z) + 1), z, k == 2 ? b(cloth) : b(f.u(x, 5, z) < 0.3 ? other : cloth));
                  for (int y = f.g(x, z) + 1; k == 1 && y < up; y++) {
                     f.put(x, y, z, Blocks.AIR);
                  }
                  if (k == 1) {
                     for (int y = Math.min(up - 1, f.g(x, z)); y > base; y--) {
                        f.put(x, y, z, Blocks.AIR);
                     }
                  }
               }
            }
         }
         f.put(x, base + 3 - sag, -6, f.u(x, 9, -6) < 0.75 ? b(cloth) : axis(Blocks.STRIPPED_SPRUCE_LOG, X));
      }
      for (int end = -1; end <= 1; end += 2) {
         for (int up = f.g(end * half, -6) + 1; up <= base + 2 - (end > 0 ? 1 : 0); up++) {
            f.put(end * half, up, -6, Blocks.SPRUCE_FENCE);
         }
      }
      f.on(-1, 1, -6, Blocks.BROWN_CARPET);
      f.on(0, 1, -6, Blocks.BROWN_CARPET);
      if (f.chance(3, 0.55)) {
         f.chest(1, f.g(1, -6) + 1, -6, S);
      } else {
         f.on(1, 1, -6, Blocks.BARREL);
      }
      f.on(4, 1, 3, f.chance(4, 0.5) ? b(Blocks.CAULDRON) : b(Blocks.DECORATED_POT));
      if (f.chance(5, 0.5)) {
         f.on(-3, 1, 3, skull(f.roll(6, 16)));
      }
      f.windDrift(6, 4.5, 1.2);
   }

   /** A wheel standing in the plane z, its hub at `up`. */
   private static void wheel(Find f, int x, int up, int z, Direction outside) {
      f.put(x, up, z, axis(Blocks.STRIPPED_DARK_OAK_LOG, Z));
      for (int[] s : new int[][] {{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
         if (up + s[1] > f.g(x + s[0], z)) {
            f.put(x + s[0], up + s[1], z, flap(Blocks.DARK_OAK_TRAPDOOR, outside));
         }
      }
   }

   /** A wheel lying flat. */
   private static void lostWheel(Find f, int x, int z) {
      f.on(x, 1, z, slab(Blocks.DARK_OAK_SLAB, false));
      for (Direction d : Direction.Plane.HORIZONTAL) {
         f.on(x + d.getStepX(), 1, z + d.getStepZ(), flat(Blocks.DARK_OAK_TRAPDOOR, false));
      }
   }

   private static void wagon(Find f) {
      int base = Math.max(f.g(-2, 0), Math.max(f.g(2, 0), f.g(0, 0)));
      if (f.chance(1, 0.55)) {
         // its fore axle gone, nose in the ash, the hoops of the cover still up behind
         for (int x = -4; x <= 3; x++) {
            int halves = x <= -2 ? 5 : x <= 0 ? 4 : x <= 1 ? 3 : 2; // the floor's upper side, in half blocks
            for (int z = -1; z <= 1; z++) {
               if (f.u(x, 1, z) > 0.1) {
                  f.put(x, base + (halves + 1) / 2, z, slab(f.u(x, 2, z) < 0.3 ? Blocks.DARK_OAK_SLAB : Blocks.SPRUCE_SLAB, halves % 2 == 0));
               }
            }
            for (int side = -1; side <= 1; side += 2) {
               if (f.u(x, 3, side) > 0.22) {
                  f.put(x, base + (halves + 1) / 2, side * 2, flap(Blocks.SPRUCE_TRAPDOOR, side < 0 ? N : S));
               }
            }
         }
         f.put(-3, base + 2, -1, axis(Blocks.STRIPPED_SPRUCE_LOG, Z));
         f.put(-3, base + 2, 0, axis(Blocks.STRIPPED_SPRUCE_LOG, Z));
         f.put(-3, base + 2, 1, axis(Blocks.STRIPPED_SPRUCE_LOG, Z));
         wheel(f, -3, base + 2, 3, S);
         f.put(-3, base + 2, 2, axis(Blocks.STRIPPED_SPRUCE_LOG, Z));
         f.put(-3, base + 2, -2, axis(Blocks.STRIPPED_SPRUCE_LOG, Z));
         wheel(f, -3, base + 2, -3, N);
         lostWheel(f, 3, 5);
         Block cloth = f.chance(2, 0.5) ? Blocks.LIGHT_GRAY_WOOL : Blocks.WHITE_WOOL;
         for (int x = -4; x <= 0; x += 2) {
            int floor = base + 3;
            boolean broken = x == 0;
            for (int side = -1; side <= 1; side += 2) {
               for (int up = 1; up <= (broken && side > 0 ? 1 : 2); up++) {
                  f.put(x, floor + up, side, Blocks.SPRUCE_FENCE);
               }
            }
            if (!broken) {
               f.put(x, floor + 3, 0, Blocks.SPRUCE_FENCE);
               f.put(x, floor + 3, -1, Blocks.SPRUCE_FENCE);
               f.put(x, floor + 3, 1, Blocks.SPRUCE_FENCE);
            }
         }
         f.put(-3, base + 6, 0, cloth);
         f.put(-3, base + 6, -1, cloth);
         f.put(-3, base + 5, -1, cloth);
         f.put(-3, base + 4, -1, cloth);
         f.put(-1, base + 4, -1, f.u(-1, 4, -1) < 0.5 ? b(cloth) : b(Blocks.AIR));
         // the shafts
         f.on(4, 1, -1, axis(Blocks.STRIPPED_SPRUCE_LOG, X));
         f.on(5, 1, -1, axis(Blocks.STRIPPED_SPRUCE_LOG, X));
         f.on(4, 1, 1, axis(Blocks.STRIPPED_SPRUCE_LOG, X));
         if (f.chance(3, 0.5)) {
            f.chest(-4, base + 4, 0, E);
            f.put(-4, base + 3, 0, slab(Blocks.SPRUCE_SLAB, true));
         } else {
            f.put(-4, base + 4, 0, Blocks.BARREL);
         }
         f.on(1, 1, -4, Blocks.BARREL);
         f.on(2, 1, -4, Blocks.SPRUCE_PLANKS);
      } else {
         // on its side, the load poured out
         for (int x = -4; x <= 3; x++) {
            for (int up = 1; up <= 3; up++) {
               if (f.u(x, up, 0) > 0.12 && !(up == 3 && (x == -4 || x == 3))) {
                  f.foot(x, base + up, 0, b(f.u(x, up, 5) < 0.3 ? Blocks.DARK_OAK_PLANKS : Blocks.SPRUCE_PLANKS));
               }
            }
         }
         for (int x : new int[] {-3, 2}) {
            // the axles stand out from the bed; the upper wheels lie in the air on them
            f.put(x, base + 1, 1, axis(Blocks.STRIPPED_DARK_OAK_LOG, Y));
            f.put(x, base + 2, 1, axis(Blocks.STRIPPED_DARK_OAK_LOG, Y));
            f.put(x, base + 3, 1, axis(Blocks.STRIPPED_DARK_OAK_LOG, Y));
            if (x < 0) {
               f.put(x, base + 4, 1, slab(Blocks.DARK_OAK_SLAB, false));
               for (Direction d : Direction.Plane.HORIZONTAL) {
                  f.put(x + d.getStepX(), base + 4, 1 + d.getStepZ(), flat(Blocks.DARK_OAK_TRAPDOOR, false));
               }
            }
         }
         lostWheel(f, 6, 3);
         for (int x : new int[] {-3, -1, 1}) {
            f.put(x, base + 3, -1, Blocks.SPRUCE_FENCE);
            f.put(x, base + 3, -2, Blocks.SPRUCE_FENCE);
            if (x < 1) {
               f.on(x, 1, -3, Blocks.SPRUCE_FENCE);
               f.on(x, 2, -3, Blocks.SPRUCE_FENCE);
               f.put(x, base + 3, -3, Blocks.SPRUCE_FENCE);
            }
         }
         f.put(-2, base + 3, -1, Blocks.LIGHT_GRAY_WOOL);
         f.put(-2, base + 3, -2, Blocks.LIGHT_GRAY_WOOL);
         f.on(3, 1, -2, Blocks.BARREL);
         f.on(4, 1, -3, b(Blocks.BARREL).setValue(BlockStateProperties.FACING, W));
         f.on(3, 1, -4, Blocks.HAY_BLOCK);
         f.on(1, 1, -5, Blocks.SPRUCE_PLANKS);
         f.on(5, 1, -1, Blocks.DECORATED_POT);
         if (f.chance(3, 0.5)) {
            f.chest(0, f.g(0, -2) + 1, -2, N);
         }
      }
      f.windDrift(5, 5.5, 2.1);
   }

   /** A few graves in a row, or one that was dug and never closed. */
   private static void graves(Find f) {
      int n = 2 + f.roll(1, 4);
      boolean open = f.chance(2, 0.4);
      for (int i = 0; i < n; i++) {
         int x = 3 * i - 3 * (n - 1) / 2, z = f.roll(10 + i, 2);
         if (open && i == n - 1) {
            for (int k = 0; k < 3; k++) {
               int g = f.g(x, z + k);
               f.put(x, g + 1, z + k, Blocks.AIR);
               f.put(x, g, z + k, Blocks.AIR);
               f.put(x, g - 1, z + k, Blocks.AIR);
               f.put(x, g - 2, z + k, Blocks.COARSE_DIRT);
            }
            f.put(x, f.g(x, z) - 1, z, skull(8));
            f.on(x + 2, 1, z + 1, Blocks.COARSE_DIRT);
            f.on(x + 2, 1, z + 2, Blocks.COARSE_DIRT);
            f.on(x + 2, 2, z + 1, Fill.state(Mat.of(Mat.CINDER_LAYERS, 4)));
            f.on(x + 3, 1, z + 1, Fill.state(Mat.of(Mat.CINDER_LAYERS, 5)));
            continue;
         }
         for (int k = 1; k <= 2; k++) {
            f.on(x, 0, z + k, Blocks.COARSE_DIRT);
            f.on(x, 1, z + k, f.u(x, 1, z + k) < 0.45 ? slab(Blocks.COBBLED_DEEPSLATE_SLAB, false) : slab(Blocks.COBBLESTONE_SLAB, false));
         }
         f.on(x, 0, z, Blocks.COARSE_DIRT);
         switch (f.roll(20 + i, 4)) {
            case 0 -> {
               f.on(x, 1, z, Blocks.STONE_BRICK_WALL);
               f.on(x, 2, z, slab(Blocks.STONE_BRICK_SLAB, false));
            }
            case 1 -> {
               f.on(x, 1, z, Blocks.CHISELED_STONE_BRICKS);
               f.on(x, 2, z, slab(Blocks.STONE_BRICK_SLAB, false));
            }
            case 2 -> f.on(x, 1, z, Blocks.COBBLED_DEEPSLATE_WALL); // the stone broken off
            default -> {
               f.on(x, 1, z, Blocks.SPRUCE_FENCE);
               f.on(x, 2, z, Blocks.SPRUCE_FENCE);
               f.on(x, 3, z, Blocks.SPRUCE_FENCE);
               f.put(x - 1, f.g(x, z) + 2, z, Blocks.SPRUCE_FENCE);
               f.put(x + 1, f.g(x, z) + 2, z, Blocks.SPRUCE_FENCE);
            }
         }
      }
      int out = 3 * n / 2 + 1;
      if (n >= 4) {
         // a low kerb, half gone
         for (int x = -out; x <= out; x++) {
            for (int z : new int[] {-2, 6}) {
               if (f.u(x, 7, z) < 0.55) {
                  f.on(x, 1, z, f.u(x, 8, z) < 0.5 ? b(Blocks.COBBLESTONE_WALL) : slab(Blocks.COBBLESTONE_SLAB, false));
               }
            }
         }
      }
      f.windDrift(out, 3.5, 0.9);
   }

   private static BlockState bone(Direction.Axis axis) {
      return axis(Blocks.BONE_BLOCK, axis);
   }

   /** Something very large died here: a rib cage, a skull, or a hand reaching out of the ash. */
   private static void bones(Find f) {
      int v = f.roll(1, 3), base = f.g(0, 0);
      if (v == 0) {
         int len = 5 + f.roll(2, 3);
         for (int x = -len; x <= len; x++) {
            double t = (double) x / len;
            int high = (int) Math.round(4.6 - 3.2 * t * t - (t > 0 ? 1.5 * t : 0));
            int spine = base + high;
            if (spine > f.g(x, 0)) {
               f.put(x, spine, 0, bone(X));
            }
            if (Math.floorMod(x, 2) == 0 && high > 1) {
               if (x < len - 1) {
                  f.put(x, spine + 1, 0, slab(Blocks.SMOOTH_QUARTZ_SLAB, false));
               }
               int wide = (int) Math.round(1.2 + 2.3 * (1 - t * t));
               for (int side = -1; side <= 1; side += 2) {
                  int stop = f.u(x, 1, side) < 0.3 ? 1 + f.roll(30 + x + side, 2) : 9; // some are broken short
                  for (int k = 1; k <= wide; k++) {
                     f.put(x, spine - (k == wide ? 1 : 0), side * k, bone(Z));
                  }
                  for (int up = spine - 2, cut = 0; up > f.g(x, side * wide) && cut < stop; up--, cut++) {
                     f.put(x, up, side * (up < base + 2 ? Math.max(1, wide - 1) : wide), bone(Y));
                  }
               }
            }
         }
         skullOf(f, -len - 3, 1.7);
      } else if (v == 1) {
         skullOf(f, 0, 3.1);
         f.on(5, 1, 3, bone(X));
         f.on(6, 1, 3, bone(X));
         f.on(4, 1, -4, bone(Z));
      } else {
         // a hand reaching out: four fingers curling over the palm, the thumb apart
         int[][] bend = {{0, 0}, {0, 1}, {0, 2}, {0, 3}, {1, 4}, {1, 5}, {2, 6}, {3, 6}, {4, 5}};
         int[] cut = {7, 9, 9, 6};
         for (int i = 0; i < 4; i++) {
            int x = 2 * i - 3, z = i == 0 || i == 3 ? -2 : -3, g = f.g(x, z);
            for (int k = 0; k < cut[i]; k++) {
               boolean tip = k == 8;
               f.put(x, g + bend[k][1], z + bend[k][0], tip ? b(Blocks.POLISHED_BLACKSTONE_WALL) : bone(k == 7 ? Z : Y));
               if (k > 0 && k < 8 && bend[k][0] > bend[k - 1][0] && bend[k][1] > bend[k - 1][1]) {
                  f.put(x, g + bend[k][1], z + bend[k - 1][0], bone(Y)); // the knuckle
               }
            }
         }
         for (int k = 0; k < 4; k++) {
            f.put(5 - (k == 3 ? 1 : 0), f.g(5, 1) + k, 1, bone(Y));
         }
         for (int x = -3; x <= 4; x++) {
            for (int z = -2; z <= 2; z++) {
               if (f.u(x, 2, z) > 0.2 && Math.abs(x) + Math.abs(z) < 6) {
                  f.on(x, 0, z, f.u(x, 3, z) < 0.6 ? bone(Z) : b(Blocks.CALCITE));
               }
            }
         }
      }
      f.windDrift(4, 6, 1.3);
   }

   /** A beast's skull lying with its jaw in the ground, looking along -x. */
   private static void skullOf(Find f, int cx, double s) {
      int base = f.g(cx, 0), r = (int) Math.ceil(s * 1.6);
      for (int x = -r; x <= r; x++) {
         for (int z = -r; z <= r; z++) {
            for (int up = 0; up <= Math.ceil(s * 1.3); up++) {
               // brain case behind, long muzzle before it
               double caseQ = Math.pow((x - 0.45 * s) / s, 2) + Math.pow(z / (0.95 * s), 2) + Math.pow((up - 0.25 * s) / (1.05 * s), 2);
               double nose = Math.pow((x + 0.75 * s) / (0.95 * s), 2) + Math.pow(z / (0.6 * s), 2) + Math.pow(up / (0.62 * s), 2);
               if (Math.min(caseQ, nose) > 1 || base + up < f.g(cx + x, z)) {
                  continue;
               }
               double socket = Math.hypot(x + 0.15 * s, up - 0.75 * s);
               boolean eye = socket < 0.36 * s && Math.abs(z) > 0.45 * s, nostril = s > 2 && x < -1.25 * s && up == 1 && Math.abs(z) == 1;
               if (eye || nostril) {
                  f.put(cx + x, base + up, z, Math.abs(z) > 0.72 * s || nostril ? Blocks.AIR : Blocks.BLACK_CONCRETE);
               } else {
                  f.put(cx + x, base + up, z, f.u(cx + x, up, z) < 0.14 ? b(Blocks.CALCITE) : bone(up > s ? X : Y));
               }
            }
         }
      }
      if (s > 2) {
         for (int side = -1; side <= 1; side += 2) {
            // horns swept back
            int[][] horn = {{1, 3, 3}, {2, 4, 4}, {3, 5, 4}, {4, 6, 5}, {5, 6, 5}};
            for (int i = 0; i < (side > 0 ? 5 : 3); i++) {
               f.put(cx + horn[i][0], base + horn[i][1], side * horn[i][2], i < 2 ? bone(X) : axis(Blocks.BASALT, X));
            }
            for (int x = -4; x <= -2; x++) {
               f.on(cx + x, 1, side * 2, x % 2 == 0 ? b(Blocks.DIORITE_WALL) : b(Blocks.AIR));
            }
         }
      }
   }

   /** Ore showing in weathered rock. */
   private static void ore(Find f) {
      double r = 2.4 + 0.5 * f.roll(1, 4);
      f.boulder(0, 0, r, r * 1.35);
      f.boulder(r + 1, -1.5, 1.5, 1.6);
      f.boulder(-r, 2.2, 1.3, 1.2);
      int k = f.roll(2, f.land == Waste.RIDGES || f.land == Waste.CRATERS ? 6 : 4);
      Block pale = new Block[] {Blocks.IRON_ORE, Blocks.COPPER_ORE, Blocks.COAL_ORE, Blocks.IRON_ORE, Blocks.GOLD_ORE, Blocks.LAPIS_ORE}[k];
      Block dark = new Block[] {Blocks.DEEPSLATE_IRON_ORE, Blocks.DEEPSLATE_COPPER_ORE, Blocks.DEEPSLATE_COAL_ORE, Blocks.DEEPSLATE_IRON_ORE, Blocks.DEEPSLATE_GOLD_ORE, Blocks.DEEPSLATE_LAPIS_ORE}[k];
      boolean black = f.land == Waste.RIDGES || f.land == Waste.CRATERS;
      int found = 0;
      for (int dx = -7; dx <= 7; dx++) {
         for (int dz = -7; dz <= 7; dz++) {
            for (int up = -1; up <= 6; up++) {
               BlockState s = f.get(dx, up, dz);
               // veins: thin sheets through the rock
               if (s != null && s.canOcclude() && Math.abs(f.noise(dx + 0.6 * up, dz + 0.8 * up, 2.7, 8504)) < 0.13 && f.u(dx, up, dz) < 0.7 && found < 16) {
                  f.put(dx, up, dz, black ? dark : pale);
                  found++;
               }
            }
         }
      }
      for (int i = 0; i < 14; i++) {
         double a = i * 2.4, d = r + 0.8 + 0.18 * i;
         int dx = (int) Math.round(d * Math.cos(a)), dz = (int) Math.round(d * Math.sin(a));
         if (f.get(dx, f.g(dx, dz) + 1, dz) == null) {
            f.on(dx, 0, dz, i % 3 == 0 ? Blocks.COBBLED_DEEPSLATE : Blocks.GRAVEL);
         }
      }
   }

   /** Two broken courses of a house's corner; in its floor a hatch, under it a cellar somebody kept. */
   private static void cellar(Find f) {
      for (int i = -4; i <= 4; i++) {
         int left = (int) Math.round(3.6 * f.u(i, 1, -4) + (i < -1 ? 0.8 : -0.6)), front = (int) Math.round(3.6 * f.u(-4, 1, i) + (i < -1 ? 0.8 : -0.6));
         f.on(i, 0, -4, f.brick(i, 0, -4));
         f.on(-4, 0, i, f.brick(-4, 0, i));
         for (int up = 1; up <= left; up++) {
            f.on(i, up, -4, f.brick(i, up, -4));
         }
         for (int up = 1; up <= front; up++) {
            f.on(-4, up, i, f.brick(-4, up, i));
         }
      }
      int floor = f.g(0, 0);
      for (int x = -3; x <= 2; x++) {
         for (int z = -3; z <= 2; z++) {
            if (f.u(x, 2, z) < 0.55 - 0.06 * (x + z)) {
               f.on(x, 0, z, f.u(x, 3, z) < 0.5 ? Blocks.SPRUCE_PLANKS : Blocks.COBBLESTONE);
            }
         }
      }
      // the room: 5 by 5 inside, 3 high, its ceiling two blocks under the floor
      int low = floor - 6;
      for (int x = -3; x <= 3; x++) {
         for (int z = -3; z <= 3; z++) {
            boolean wall = Math.abs(x) == 3 || Math.abs(z) == 3;
            for (int up = low; up <= low + 4; up++) {
               f.put(x, up, z, up == low ? b(f.u(x, 4, z) < 0.6 ? Blocks.COBBLESTONE : Blocks.GRAVEL) : wall ? f.brick(x, up, z)
                     : up == low + 4 ? (z % 2 == 0 ? axis(Blocks.STRIPPED_SPRUCE_LOG, X) : b(Blocks.SPRUCE_PLANKS)) : b(Blocks.AIR));
            }
         }
      }
      for (int up = low + 1; up < floor; up++) {
         f.put(-2, up, -3, f.brick(-2, up, -3));
         f.put(-2, up, -2, facing(Blocks.LADDER, S));
      }
      f.put(-2, floor, -3, f.brick(-2, floor, -3));
      f.put(-2, floor, -2, facing(Blocks.SPRUCE_TRAPDOOR, S).setValue(BlockStateProperties.HALF, Half.TOP));
      f.put(-2, floor + 1, -2, Blocks.AIR);
      f.chest(2, low + 1, 0, W);
      f.put(2, low + 1, 2, Blocks.BARREL);
      f.put(2, low + 2, 2, Blocks.BARREL);
      f.put(1, low + 1, 2, b(Blocks.BARREL).setValue(BlockStateProperties.FACING, N));
      f.put(2, low + 1, -2, Blocks.DECORATED_POT);
      for (int x = -2; x <= 0; x++) {
         f.put(x, low + 2, 2, slab(Blocks.SPRUCE_SLAB, true));
      }
      f.put(-1, low + 3, 2, b(Blocks.CANDLE));
      f.put(2, low + 3, -2, Blocks.COBWEB);
      f.put(-2, low + 3, 1, Blocks.COBWEB);
      f.on(4, 1, -1, f.brick(4, 1, -1));
      f.on(1, 1, 4, slab(Blocks.STONE_BRICK_SLAB, false));
      f.windDrift(6, 4.5, 1.4);
   }

   /** A company's standard, down where its bearer fell. */
   private static void standard(Find f) {
      boolean leans = f.chance(1, 0.5);
      Block cloth = new Block[] {Blocks.GRAY_WOOL, Blocks.BROWN_WOOL, Blocks.BLUE_TERRACOTTA, Blocks.RED_TERRACOTTA}[f.roll(2, 4)];
      f.on(0, 0, 0, Blocks.COBBLED_DEEPSLATE);
      if (leans) {
         // still up, leaning, the cloth in strips from the yard
         int g = f.g(0, 0);
         int[] lean = {0, 0, 0, 1, 1, 1, 2, 2};
         for (int up = 1; up <= 8; up++) {
            f.put(lean[up - 1], g + up, 0, axis(Blocks.STRIPPED_SPRUCE_LOG, Y));
         }
         for (int z = -2; z <= 2; z++) {
            f.put(2, g + 7, z, axis(Blocks.STRIPPED_SPRUCE_LOG, Z));
            int hang = z == 0 ? 0 : 1 + f.roll(10 + z, 4);
            for (int k = 1; k <= hang; k++) {
               f.put(2, g + 7 - k, z, cloth);
            }
         }
         f.put(2, g + 9, 0, Blocks.POLISHED_BLACKSTONE_WALL);
         f.boulder(-1, 1, 1.6, 1.2);
         f.boulder(1, -1, 1.4, 1.1);
         for (int up = 1; up <= 2; up++) {
            f.put(0, g + up, 0, axis(Blocks.STRIPPED_SPRUCE_LOG, Y));
         }
      } else {
         f.on(0, 1, 0, axis(Blocks.STRIPPED_SPRUCE_LOG, Y));
         f.on(0, 2, 0, Blocks.SPRUCE_FENCE);
         for (int x = 2; x <= 9; x++) {
            f.on(x, 1, 1, axis(Blocks.STRIPPED_SPRUCE_LOG, X));
         }
         for (int z = -1; z <= 4; z++) {
            f.on(8, 1, z, axis(Blocks.STRIPPED_SPRUCE_LOG, Z));
         }
         f.on(10, 1, 1, Blocks.POLISHED_BLACKSTONE_WALL);
         for (int x = 3; x <= 7; x++) {
            for (int z = -1; z <= 4; z++) {
               if (z != 1 && f.u(x, 1, z) < 0.28 + 0.13 * (x - 2)) {
                  f.on(x, 0, z, cloth); // trodden level with the ash
                  f.on(x, 1, z, Blocks.AIR);
               }
            }
         }
      }
      f.on(-2, 1, 3, skull(f.roll(4, 16)));
      f.on(3, 1, -3, skull(f.roll(5, 16)));
      f.on(-3, 1, -1, Blocks.SPRUCE_FENCE); // spears left standing
      f.on(-3, 2, -1, Blocks.SPRUCE_FENCE);
      f.on(-4, 1, 2, Blocks.SPRUCE_FENCE);
      f.windDrift(4, 4, 1);
   }

   /** A village well with nothing in it but what was hidden there. */
   private static void well(Find f) {
      int g = f.g(0, 0), deep = 7 + f.roll(1, 3);
      for (int x = -2; x <= 2; x++) {
         for (int z = -2; z <= 2; z++) {
            boolean ring = Math.max(Math.abs(x), Math.abs(z)) == 2, corner = Math.abs(x) == 2 && Math.abs(z) == 2;
            if (corner) {
               continue;
            }
            for (int up = -deep; up <= 0; up++) {
               f.put(x, g + up, z, ring || up == -deep ? up == -deep ? b(Blocks.GRAVEL) : f.brick(x, up + 20, z) : b(Blocks.AIR));
            }
            if (ring && f.u(x, 1, z) > 0.16) {
               f.foot(x, g + 1, z, f.u(x, 2, z) < 0.5 ? b(Blocks.STONE_BRICKS) : b(Blocks.COBBLESTONE));
            } else if (!ring) {
               f.put(x, g + 1, z, Blocks.AIR);
            }
         }
      }
      // the way down, rungs to the lip
      for (int up = -deep + 1; up <= 1; up++) {
         f.put(0, g + up, -1, facing(Blocks.LADDER, S));
      }
      f.foot(0, g + 1, -2, b(Blocks.STONE_BRICKS));
      f.put(0, g + 2, -1, Blocks.AIR);
      // the winding frame: one post stands, the beam has come down on it
      for (int up = 1; up <= 4; up++) {
         f.put(-3, g + up, 0, axis(Blocks.STRIPPED_SPRUCE_LOG, Y));
      }
      f.foot(-3, g, 0, b(Blocks.COBBLESTONE));
      f.put(-2, g + 4, 0, axis(Blocks.SPRUCE_LOG, X));
      f.put(-1, g + 4, 0, axis(Blocks.SPRUCE_LOG, X));
      f.put(-1, g + 3, 0, b(Blocks.CHAIN));
      f.foot(3, g + 1, 0, axis(Blocks.STRIPPED_SPRUCE_LOG, Y));
      f.on(4, 1, 1, axis(Blocks.SPRUCE_LOG, Z));
      f.on(4, 1, 2, axis(Blocks.SPRUCE_LOG, Z));
      f.on(4, 1, -2, b(Blocks.CAULDRON));
      // a niche at the bottom, east
      for (int x = 2; x <= 4; x++) {
         for (int up = -deep; up <= -deep + 3; up++) {
            for (int z = -1; z <= 1; z++) {
               boolean room = z == 0 && x < 4 && (up == -deep + 1 || up == -deep + 2);
               f.put(x, g + up, z, room ? b(Blocks.AIR) : f.brick(x, up + 30, z));
            }
         }
      }
      f.chest(3, g - deep + 1, 0, W);
      f.put(-1, g - deep + 1, 1, skull(f.roll(3, 16)));
      f.put(1, g - deep + 1, 1, bone(X));
      f.windDrift(5, 4.5, 1.2);
   }

   /** The one heavy box of a caravan, dragged off and not opened. */
   private static void strongbox(Find f) {
      int g = f.g(0, 0);
      for (int x = -1; x <= 1; x++) {
         for (int z = -1; z <= 1; z++) {
            f.on(x, 0, z, Blocks.COARSE_DIRT);
         }
      }
      f.chest(0, g + 1, 0, S);
      f.on(-1, 1, 0, Blocks.POLISHED_DEEPSLATE);
      f.on(1, 1, 0, Blocks.POLISHED_DEEPSLATE);
      f.on(0, 1, -1, Blocks.POLISHED_DEEPSLATE);
      f.on(-1, 1, -1, slab(Blocks.POLISHED_DEEPSLATE_SLAB, false));
      f.on(1, 1, -1, Blocks.POLISHED_DEEPSLATE_WALL);
      f.on(-1, 2, 0, b(Blocks.CHAIN).setValue(BlockStateProperties.AXIS, X));
      f.on(1, 1, 1, b(Blocks.CHAIN).setValue(BlockStateProperties.AXIS, Z));
      f.on(1, 1, 2, b(Blocks.CHAIN).setValue(BlockStateProperties.AXIS, Z));
      f.on(1, 1, 3, b(Blocks.CHAIN).setValue(BlockStateProperties.AXIS, Z));
      // the furrow it was dragged along
      for (int z = 2; z <= 9; z++) {
         int x = (int) Math.round(1.6 * f.noise(0, z, 5, 8505) + 0.15 * z);
         for (int k = 0; k <= 1; k++) {
            f.on(x + k, 1, z, Blocks.AIR);
            f.on(x + k, 0, z, f.u(x + k, 0, z) < 0.6 ? Blocks.COARSE_DIRT : Blocks.GRAVEL);
         }
      }
      f.on(1, 1, 2, b(Blocks.CHAIN).setValue(BlockStateProperties.AXIS, Z));
      f.on(1, 1, 3, b(Blocks.CHAIN).setValue(BlockStateProperties.AXIS, Z));
      f.on(-3, 1, 2, axis(Blocks.BONE_BLOCK, X));
      f.on(-4, 1, 2, skull(4));
      f.on(-3, 1, 4, slab(Blocks.SMOOTH_QUARTZ_SLAB, false));
      if (f.chance(1, 0.6)) {
         lostWheel(f, 5, -2);
      } else {
         f.on(4, 1, -2, Blocks.BARREL);
         f.on(4, 1, -3, Blocks.SPRUCE_PLANKS);
         f.on(5, 1, -2, flat(Blocks.SPRUCE_TRAPDOOR, false));
      }
      f.windDrift(4, 3.5, 1);
   }

   /** The back wall of a small wayside shrine, its arch fallen, its offerings still there. */
   private static void niche(Find f) {
      int g = f.g(0, 0);
      int[] tops = {1, 3, 5, 5, 5, 4, 2};
      for (int x = -3; x <= 3; x++) {
         int top = tops[x + 3] - (f.u(x, 1, -1) < 0.3 ? 1 : 0);
         for (int up = Math.min(g, f.g(x, -2)); up <= g + top; up++) {
            f.put(x, up, -2, f.brick(x, up, -2));
         }
         if (Math.abs(x) == 2) {
            for (int up = Math.min(g, f.g(x, -1)); up <= g + Math.min(top, 3); up++) {
               f.put(x, up, -1, up == g + 1 || up == g + 3 ? b(Blocks.CHISELED_STONE_BRICKS) : f.brick(x, up, -1));
            }
         } else if (Math.abs(x) < 2) {
            f.foot(x, g, -1, b(Blocks.STONE_BRICKS));
         }
      }
      // what is left of the arch
      f.put(-2, g + 4, -1, f.brick(-2, 4, -1));
      f.put(-1, g + 4, -1, stair(Blocks.STONE_BRICK_STAIRS, W, true));
      f.put(-1, g + 5, -1, slab(Blocks.STONE_BRICK_SLAB, false));
      f.put(0, g + 3, -2, Blocks.CHISELED_STONE_BRICKS);
      f.put(0, g + 1, -1, slab(Blocks.POLISHED_ANDESITE_SLAB, true));
      f.put(0, g + 2, -1, b(Blocks.CANDLE).setValue(BlockStateProperties.CANDLES, 3));
      f.put(-1, g + 1, -1, b(Blocks.CANDLE).setValue(BlockStateProperties.CANDLES, 2));
      if (f.chance(2, 0.7)) {
         f.chest(1, g + 1, -1, S);
      } else {
         f.put(1, g + 1, -1, Blocks.DECORATED_POT);
      }
      for (int x = -2; x <= 2; x++) {
         for (int z = 0; z <= 3; z++) {
            if (f.u(x, 3, z) < 0.75 - 0.14 * z) {
               f.on(x, 0, z, f.brick(x, 0, z));
            }
         }
      }
      // fallen stones
      f.on(2, 1, 1, stair(Blocks.STONE_BRICK_STAIRS, E, false));
      f.on(3, 1, 2, f.brick(3, 1, 2));
      f.on(-3, 1, 1, slab(Blocks.STONE_BRICK_SLAB, false));
      f.on(1, 1, 4, slab(Blocks.COBBLESTONE_SLAB, false));
      f.on(4, 1, 0, Blocks.STONE_BRICK_WALL);
      f.windDrift(5, 3.5, 1.2);
   }

   /** A great trunk lying hollow, open at one end. */
   private static void trunk(Find f) {
      int g = f.g(0, 0), len = 5 + f.roll(1, 2);
      for (int x = -len; x <= len; x++) {
         for (int z = -2; z <= 2; z++) {
            for (int up = -1; up <= 4; up++) {
               double q = Math.hypot(z, up - 1.5) + 0.35 * f.noise(x, z + up * 3, 2.5, 8506);
               boolean bark = q <= 2.55 && q > 1.45;
               if (q <= 1.45) {
                  f.put(x, g + up, z, x == len ? axis(Blocks.STRIPPED_DARK_OAK_LOG, X) : b(Blocks.AIR));
               } else if (bark && !(up >= 3 && f.u(x, up, z) < 0.25 + (x < -len + 2 ? 0.4 : 0))) {
                  f.put(x, g + up, z, axis(f.u(x, up, z) < 0.2 ? Blocks.STRIPPED_DARK_OAK_WOOD : Blocks.DARK_OAK_WOOD, X));
               }
            }
         }
         f.put(x, g, 0, f.u(x, 6, 0) < 0.6 ? b(Blocks.PODZOL) : b(Blocks.COARSE_DIRT));
      }
      // the roots torn up at its closed end, a limb broken off above
      for (int i = 0; i < 7; i++) {
         double a = Math.PI * i / 6.0;
         for (int k = 1; k <= 2 + f.roll(20 + i, 2); k++) {
            int z = (int) Math.round((1.3 + k) * Math.cos(a)), up = 1 + (int) Math.round((1.3 + k) * Math.sin(a));
            if (g + up > f.g(len + (k > 1 ? 1 : 0), z)) {
               f.put(len + (k > 1 ? 1 : 0), g + up, z, axis(Blocks.DARK_OAK_WOOD, a > 0.6 && a < 2.5 ? Y : Z));
            }
         }
      }
      f.put(1, g + 4, 1, axis(Blocks.DARK_OAK_WOOD, Y));
      f.put(1, g + 5, 2, axis(Blocks.DARK_OAK_WOOD, Z));
      f.put(1, g + 5, 1, axis(Blocks.DARK_OAK_WOOD, Y));
      if (f.chance(2, 0.6)) {
         f.chest(len - 1, g + 1, 0, W);
      } else {
         f.put(len - 1, g + 1, 0, skull(12));
      }
      // walk in from the open end over level ground
      for (int up = 1; up <= 2; up++) {
         if (f.g(-len - 1, 0) < g + up) {
            f.put(-len - 1, g + up, 0, Blocks.AIR);
         }
      }
      f.windDrift(4, 6, 1.7);
   }

   /** The head of a statue nobody has a name for, sunk to the chin and looking along -x. */
   private static void head(Find f) {
      int g = f.g(0, 0) - 1;
      boolean hood = f.chance(1, 0.5);
      for (int x = -4; x <= 4; x++) {
         for (int z = -4; z <= 4; z++) {
            for (int up = 0; up <= 9; up++) {
               int a = Math.abs(z);
               // the skull is a rounded block; the face is cut into its flat front
               double q = Math.pow(Math.abs(x) / 3.6, 3) + Math.pow(a / (up <= 2 ? 2.7 : 3.5), 3) + Math.pow(Math.abs(up - 4.2) / 4.9, 3);
               boolean brow = x == -4 && up == 6 && a <= 2 && a > 0, nose = x == -4 && z == 0 && up >= 4 && up <= 6, lip = x == -4 && up == 2 && a <= 1;
               boolean cloth = hood && (x >= 0 || up >= 8 || a >= 3) && Math.pow(Math.abs(x) / 4.4, 3) + Math.pow(a / 4.3, 3) + Math.pow(Math.abs(up - 4.2) / 5.4, 3) <= 1;
               boolean eye = x <= -3 && up == 5 && a >= 1 && a <= 2, mouth = x <= -3 && up == 3 && a <= 1;
               if (q > 1 && !brow && !nose && !lip && !cloth || g + up < f.g(x, z)) {
                  continue;
               }
               double u = f.u(x, up, z);
               if (eye || mouth) {
                  f.put(x, g + up, z, x == -3 ? b(Blocks.BLACKSTONE) : b(Blocks.AIR));
               } else if (up >= 7 && z >= 2 && u < 0.6) {
                  continue; // a corner of the crown is gone
               } else {
                  f.put(x, g + up, z, cloth && q > 0.8 && x > -3 ? b(u < 0.2 ? Blocks.CRACKED_DEEPSLATE_TILES : Blocks.DEEPSLATE_TILES) : b(u < 0.62 ? Blocks.POLISHED_ANDESITE : u < 0.86 ? Blocks.ANDESITE : Blocks.STONE));
               }
            }
         }
      }
      f.boulder(5.5, 3.5, 1.5, 1.4);
      if (!hood) {
         // its broken crown lies beside it
         for (int i = 0; i < 5; i++) {
            f.on(3 + i / 2, 1, -6 + i, i % 2 == 0 ? b(Blocks.STONE_BRICK_WALL) : slab(Blocks.POLISHED_ANDESITE_SLAB, false));
         }
      }
      f.windDrift(5, 4.5, 1.6);
   }

   /** Stakes round a shallow hollow, broken in on one side. */
   private static void stand(Find f) {
      for (int x = -3; x <= 3; x++) {
         for (int z = -3; z <= 3; z++) {
            double d = Math.hypot(x, z);
            if (d < 3.1) {
               f.on(x, 1, z, Blocks.AIR);
               f.on(x, 0, z, d < 2.2 ? b(Blocks.AIR) : b(Blocks.COARSE_DIRT));
               if (d < 2.2) {
                  f.on(x, -1, z, f.u(x, 1, z) < 0.4 ? Blocks.GRAVEL : f.u(x, 1, z) < 0.7 ? Blocks.COARSE_DIRT : Blocks.GRAY_CONCRETE_POWDER);
               }
            }
         }
      }
      for (int i = 0; i < 22; i++) {
         double a = Math.PI * 2 * i / 22;
         int x = (int) Math.round(4.4 * Math.cos(a)), z = (int) Math.round(4.4 * Math.sin(a));
         boolean breach = Math.abs(a - 1.2) < 0.55;
         if (breach || f.u(x, 2, z) < 0.12) {
            if (breach) {
               f.on(x, 1, z, i % 2 == 0 ? axis(Blocks.SPRUCE_LOG, X) : b(Blocks.AIR));
            }
            continue;
         }
         int high = f.u(x, 3, z) < 0.3 ? 1 : f.u(x, 3, z) < 0.75 ? 2 : 3;
         for (int up = 1; up <= high; up++) {
            f.on(x, up, z, axis(f.u(x, 4, z) < 0.5 ? Blocks.SPRUCE_LOG : Blocks.STRIPPED_SPRUCE_LOG, Y));
         }
         if (high > 1) {
            f.on(x, high + 1, z, Blocks.SPRUCE_FENCE);
         }
      }
      f.on(0, 0, -2, skull(f.roll(1, 16)));
      f.on(1, 0, 0, skull(f.roll(2, 16)));
      f.on(-1, 0, 1, bone(X));
      f.on(3, 1, 7, skull(f.roll(3, 16)));
      f.on(1, 1, 6, axis(Blocks.SPRUCE_LOG, Z));
      f.on(-2, 0, 0, b(Blocks.CAMPFIRE).setValue(BlockStateProperties.LIT, false));
      if (f.chance(4, 0.6)) {
         f.chest(0, f.g(0, 1), 1, N);
      } else {
         f.on(0, 0, 1, Blocks.BARREL);
      }
      f.windDrift(6, 4, 1.3);
   }

   /** Where a stone of iron fell: a small burnt bowl with it still in the middle. */
   private static void skyIron(Find f) {
      double r = 4.5 + f.roll(1, 3);
      for (int x = -9; x <= 9; x++) {
         for (int z = -9; z <= 9; z++) {
            double d = Math.hypot(x, z) + 0.9 * f.noise(x, z, 3, 8507);
            if (d > r + 2) {
               continue;
            }
            int g = f.g(x, z), top = g + (int) Math.round(d < r ? -2.6 * (1 - d * d / (r * r)) : 1.4 * (1 - Math.abs(d - r - 0.8) / 1.3));
            for (int up = Math.min(top, g); up <= Math.max(top, g + 1); up++) {
               f.put(x, up, z, up > top ? b(Blocks.AIR) : d < r * 0.5 ? b(f.u(x, 1, z) < 0.6 ? Blocks.BLACK_CONCRETE_POWDER : Blocks.SMOOTH_BASALT)
                     : b(f.u(x, 1, z) < 0.5 ? Blocks.GRAY_CONCRETE_POWDER : f.u(x, 1, z) < 0.8 ? Blocks.COBBLED_DEEPSLATE : Blocks.SMOOTH_BASALT));
            }
         }
      }
      int g = f.g(0, 0) - 2;
      for (int x = -1; x <= 1; x++) {
         for (int z = -1; z <= 1; z++) {
            for (int up = 0; up <= 2; up++) {
               if (Math.abs(x) + Math.abs(z) + Math.abs(up - 1) <= 2) {
                  double u = f.u(x, up, z);
                  f.put(x, g + up, z, x == 0 && z == 0 && up == 1 ? Blocks.RAW_IRON_BLOCK : u < 0.35 ? Blocks.DEEPSLATE_IRON_ORE : u < 0.7 ? Blocks.BASALT : Blocks.BLACKSTONE);
               }
            }
         }
      }
      for (int i = 0; i < 6; i++) {
         double a = i * 1.05 + f.roll(3, 6), d = r + 2.5 + i % 3;
         f.on((int) Math.round(d * Math.cos(a)), 1, (int) Math.round(d * Math.sin(a)), i % 2 == 0 ? slab(Blocks.COBBLED_DEEPSLATE_SLAB, false) : b(Blocks.BLACKSTONE));
      }
   }

   /** A river boat, where there has been no river for a very long time. */
   private static void boat(Find f) {
      int g = Math.max(f.g(0, 0), Math.max(f.g(-3, 0), f.g(3, 0)));
      boolean over = f.chance(1, 0.35);
      int[] half = {0, 1, 2, 2, 2, 2, 2, 1, 0};
      for (int i = 0; i < 9; i++) {
         int x = i - 4;
         for (int z = -half[i]; z <= half[i]; z++) {
            boolean side = Math.abs(z) == half[i];
            Block plank = f.u(x, 1, z) < 0.3 ? Blocks.DARK_OAK_PLANKS : Blocks.SPRUCE_PLANKS;
            if (over) {
               // keel up
               int up = side ? 1 : half[i] - Math.abs(z) + 1;
               if (f.u(x, 2, z) > 0.12) {
                  f.foot(x, g + Math.min(2, up), z, b(plank));
               }
               if (z == 0) {
                  f.put(x, g + 3, 0, half[i] > 0 ? slab(Blocks.DARK_OAK_SLAB, false) : b(Blocks.AIR));
               }
            } else {
               f.foot(x, g, z, b(Blocks.GRAVEL));
               if (side) {
                  if (f.u(x, 2, z) > 0.14) {
                     f.put(x, g + 1, z, plank);
                     f.put(x, g + 2, z, half[i] == 0 ? axis(Blocks.STRIPPED_DARK_OAK_LOG, Y) : slab(Blocks.SPRUCE_SLAB, false));
                  }
               } else {
                  f.put(x, g + 1, z, x == -1 ? slab(Blocks.DARK_OAK_SLAB, true) : slab(Blocks.SPRUCE_SLAB, false));
               }
            }
         }
      }
      if (!over) {
         f.put(-4, g + 3, 0, axis(Blocks.STRIPPED_DARK_OAK_LOG, Y));
         f.put(-4, g + 4, 0, Blocks.DARK_OAK_FENCE);
         f.put(4, g + 3, 0, Blocks.DARK_OAK_FENCE);
         for (int up = 1; up <= 5; up++) {
            f.put(1, g + up, 0, up < 5 ? axis(Blocks.STRIPPED_SPRUCE_LOG, Y) : b(Blocks.SPRUCE_FENCE)); // the mast's stump
         }
         f.on(3, 1, 4, axis(Blocks.STRIPPED_SPRUCE_LOG, X));
         f.on(4, 1, 4, axis(Blocks.STRIPPED_SPRUCE_LOG, X));
         f.on(5, 1, 4, axis(Blocks.STRIPPED_SPRUCE_LOG, X));
         if (f.chance(2, 0.5)) {
            f.chest(2, g + 1, 0, E);
            f.put(3, g + 1, 0, Blocks.AIR);
         } else {
            f.put(2, g + 1, 1, Blocks.BARREL);
         }
      }
      f.on(-3, 1, 4, axis(Blocks.SPRUCE_LOG, X)); // a mooring post, down
      f.windDrift(4, 4.5, 1.5);
   }

   /** One prospector's hole: a timbered shaft, a heap, and what they were after still in the wall. */
   private static void prospect(Find f) {
      int g = f.g(0, 0);
      for (int x = -2; x <= 2; x++) {
         for (int z = -2; z <= 2; z++) {
            boolean ring = Math.max(Math.abs(x), Math.abs(z)) == 2;
            for (int up = -5; up <= 1; up++) {
               if (!ring) {
                  f.put(x, g + up, z, up == -5 ? b(f.u(x, 0, z) < 0.5 ? Blocks.GRAVEL : Blocks.COBBLED_DEEPSLATE) : b(Blocks.AIR));
               } else if (up <= 0 && up > -5) {
                  double u = f.u(x, up + 9, z);
                  f.put(x, g + up, z, up == 0 ? axis(Blocks.STRIPPED_SPRUCE_LOG, Math.abs(z) == 2 ? X : Z) : u < 0.17 ? b(f.chance(1, 0.6) ? Blocks.IRON_ORE : Blocks.COPPER_ORE) : f.rock(x, up + 9, z));
               }
            }
         }
      }
      for (int up = -4; up <= 0; up++) {
         f.put(0, g + up, -1, facing(Blocks.LADDER, S));
      }
      // the hoist: two legs, a beam, a chain with nothing on it
      for (int side = -1; side <= 1; side += 2) {
         f.foot(side * 3, g + 4, 0, axis(Blocks.SPRUCE_LOG, Y));
      }
      for (int x = -3; x <= 3; x++) {
         f.put(x, g + 5, 0, axis(Blocks.STRIPPED_SPRUCE_LOG, X));
      }
      for (int up = 1; up <= 4; up++) {
         f.put(0, g + up, 0, Blocks.CHAIN);
      }
      f.boulder(5.5, 3.5, 2.6, 1.8); // the heap
      for (int x = 3; x <= 8; x++) {
         for (int z = 1; z <= 6; z++) {
            int up = f.g(x, z);
            for (int k = 3; k >= 1; k--) {
               if (f.get(x, up + k, z) != null) {
                  f.put(x, up + k, z, f.u(x, k, z) < 0.5 ? Blocks.GRAVEL : f.u(x, k, z) < 0.8 ? Blocks.COBBLED_DEEPSLATE : Blocks.TUFF);
               }
            }
         }
      }
      f.on(-4, 1, 3, Blocks.SPRUCE_PLANKS);
      f.on(-5, 1, 2, Blocks.BARREL);
      if (f.chance(2, 0.5)) {
         f.chest(1, g - 4, 1, W);
      } else {
         f.put(1, g - 4, 1, Blocks.COBBLESTONE);
      }
   }
}
