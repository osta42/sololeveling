package com.hollowcrown;

import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CrossCollisionBlock;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.VineBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.block.state.properties.WallSide;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.levelgen.Heightmap;

/**
 * Writes the region's blocks into a chunk. What the land is made of is decided in Land, Flora and Trees, which
 * know no game classes; this turns their materials into blocks, then lets Marks add the placeholders.
 */
public final class Fill {
   private static final BlockState BEDROCK = Blocks.BEDROCK.defaultBlockState(), DEEPSLATE = Blocks.DEEPSLATE.defaultBlockState();
   private static final BlockState STONE = Blocks.STONE.defaultBlockState(), TUFF = Blocks.TUFF.defaultBlockState();
   private static final BlockState AIR = Blocks.AIR.defaultBlockState(), WATER = Blocks.WATER.defaultBlockState();

   /** Mountain rock starts where the land stands this far above the plain. */
   public static final double ROCK = 6;
   /** Inside this distance low ground is the valley's; outside it, the Greywaste's. */
   public static final int VALLEY_GROUND = 1150;
   /** Beyond the fog wall the ash thins out over this many blocks. */
   public static final int EDGE_FADE = 70;

   private Fill() {
   }

   // ---- materials to blocks ----

   private static final Direction[] FACINGS = {Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST};
   private static final BlockState[][] STATES = new BlockState[Mat.COUNT][];

   static {
      for (int id = 1; id < Mat.COUNT; id++) {
         if (Mat.BLOCK[id] == null) {
            continue;
         }
         Block block = BuiltInRegistries.BLOCK.get(ResourceLocation.withDefaultNamespace(Mat.BLOCK[id]));
         if (block == Blocks.AIR) {
            throw new IllegalStateException("Hollow Crown: no block called " + Mat.BLOCK[id]);
         }
         BlockState base = block.defaultBlockState();
         int kind = Mat.KIND[id], n = kind == Mat.PILLAR ? 3 : kind == Mat.SNOW_LAYER || kind == Mat.LIQUID ? 9 : kind == Mat.VINE || kind == Mat.WALL ? 32 : kind == Mat.FENCE || kind == Mat.TRAP ? 16 : kind == Mat.STAIR ? 8 : kind == Mat.SLAB || kind == Mat.HANG ? 2 : 1;
         STATES[id] = new BlockState[n];
         for (int v = 0; v < n; v++) {
            BlockState state = base;
            switch (kind) {
               case Mat.PILLAR -> state = base.hasProperty(RotatedPillarBlock.AXIS)
                     ? base.setValue(RotatedPillarBlock.AXIS, v == Mat.AXIS_X ? Direction.Axis.X : v == Mat.AXIS_Z ? Direction.Axis.Z : Direction.Axis.Y) : base;
               case Mat.LEAVES -> state = base.setValue(LeavesBlock.PERSISTENT, true);
               case Mat.SNOW_LAYER -> state = base.setValue(SnowLayerBlock.LAYERS, Math.max(1, Math.min(8, v)));
               case Mat.LIQUID -> state = base.setValue(LiquidBlock.LEVEL, v);
               case Mat.VINE -> state = base.setValue(VineBlock.NORTH, (v & Mat.NORTH) != 0).setValue(VineBlock.EAST, (v & Mat.EAST) != 0)
                     .setValue(VineBlock.SOUTH, (v & Mat.SOUTH) != 0).setValue(VineBlock.WEST, (v & Mat.WEST) != 0).setValue(VineBlock.UP, (v & Mat.UP) != 0);
               case Mat.FENCE -> state = base.setValue(CrossCollisionBlock.NORTH, (v & Mat.NORTH) != 0).setValue(CrossCollisionBlock.EAST, (v & Mat.EAST) != 0)
                     .setValue(CrossCollisionBlock.SOUTH, (v & Mat.SOUTH) != 0).setValue(CrossCollisionBlock.WEST, (v & Mat.WEST) != 0);
               case Mat.LOWER -> state = base.setValue(DoublePlantBlock.HALF, DoubleBlockHalf.LOWER);
               case Mat.UPPER -> state = base.setValue(DoublePlantBlock.HALF, DoubleBlockHalf.UPPER);
               case Mat.STAIR -> state = base.setValue(StairBlock.FACING, FACINGS[v & 3]).setValue(StairBlock.HALF, (v & 4) != 0 ? Half.TOP : Half.BOTTOM);
               case Mat.SLAB -> state = base.setValue(SlabBlock.TYPE, v == 1 ? SlabType.TOP : SlabType.BOTTOM);
               case Mat.WALL -> state = base.setValue(WallBlock.NORTH_WALL, (v & Mat.NORTH) != 0 ? WallSide.LOW : WallSide.NONE)
                     .setValue(WallBlock.EAST_WALL, (v & Mat.EAST) != 0 ? WallSide.LOW : WallSide.NONE)
                     .setValue(WallBlock.SOUTH_WALL, (v & Mat.SOUTH) != 0 ? WallSide.LOW : WallSide.NONE)
                     .setValue(WallBlock.WEST_WALL, (v & Mat.WEST) != 0 ? WallSide.LOW : WallSide.NONE).setValue(WallBlock.UP, (v & Mat.UP) != 0);
               case Mat.HANG -> state = base.setValue(LanternBlock.HANGING, v == 1);
               case Mat.TRAP -> state = base.setValue(TrapDoorBlock.FACING, FACINGS[v & 3]).setValue(TrapDoorBlock.OPEN, (v & 4) != 0)
                     .setValue(TrapDoorBlock.HALF, (v & 8) != 0 ? Half.TOP : Half.BOTTOM);
               default -> {
               }
            }
            STATES[id][v] = state;
         }
      }
   }

   static BlockState state(int mat) {
      if (Mat.id(mat) == Mat.AIR) {
         return Blocks.AIR.defaultBlockState(); // a steam vent's hole: STATES has no entry for id 0
      }
      BlockState[] states = STATES[Mat.id(mat)];
      int v = Mat.variant(mat);
      return states[v < states.length ? v : 0];
   }

   /** A chunk wholly inside the fog wall: nothing of the seed's terrain is made, every block is ours. */
   public static void inside(ChunkAccess chunk) {
      int minY = chunk.getMinBuildHeight(), maxY = chunk.getMaxBuildHeight() - 1;
      int x0 = chunk.getPos().getMinBlockX(), z0 = chunk.getPos().getMinBlockZ();
      LevelChunkSection[] sections = chunk.getSections();
      Land.build(x0, z0, new Land.Sink() {
         @Override
         public void fill(int x, int z, int top, int interior) {
            boolean roofed = (long) x * x + (long) z * z < (long) Region.RANGE_INNER * Region.RANGE_INNER;
            BlockState rock = state(interior);
            int lx = x & 15, lz = z & 15;
            for (int y = minY; y <= Math.min(top, maxY); y++) {
               BlockState state = y == minY || roofed && y == Terrain.CAVERN_ROOF_Y ? BEDROCK : y < 0 ? DEEPSLATE : rock;
               sections[(y - minY) >> 4].setBlockState(lx, y & 15, lz, state, false);
            }
         }

         @Override
         public void set(int x, int y, int z, int mat) {
            if (y > minY && y <= maxY && !(y == Terrain.CAVERN_ROOF_Y && (long) x * x + (long) z * z < (long) Region.RANGE_INNER * Region.RANGE_INNER)) {
               if (mat == Mat.VENT) {
                  // through the chunk, so the fire gets the block entity that makes its smoke
                  chunk.setBlockState(new net.minecraft.core.BlockPos(x, y, z), state(mat), false);
                  return;
               }
               sections[(y - minY) >> 4].setBlockState(x & 15, y & 15, z & 15, state(mat), false);
            }
         }

         @Override
         public void add(int x, int y, int z, int mat) {
            if (y <= minY || y > maxY) {
               return;
            }
            LevelChunkSection section = sections[(y - minY) >> 4];
            BlockState old = section.getBlockState(x & 15, y & 15, z & 15);
            if (old.isAir() || !Mat.soft(mat) && (old.canBeReplaced() || old.getBlock() instanceof LeavesBlock)) {
               section.setBlockState(x & 15, y & 15, z & 15, state(mat), false);
            }
         }
      });
      Marks.place(chunk);
      Heightmap.primeHeightmaps(chunk, EnumSet.of(Heightmap.Types.OCEAN_FLOOR_WG, Heightmap.Types.WORLD_SURFACE_WG));
   }

   private static BlockState ash(int x, int z) {
      return state(Land.ash(x, z));
   }

   /**
    * Chunks that straddle the fog wall get the seed's surface (grass, sand, snow) from the game after `blend`.
    * This lays our ash over it inside the wall, thinning out over EDGE_FADE blocks beyond, so the Greywaste
    * does not end in chunk-shaped steps.
    */
   public static void ashEdge(ChunkAccess chunk) {
      int x0 = chunk.getPos().getMinBlockX(), z0 = chunk.getPos().getMinBlockZ();
      BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
      for (int lx = 0; lx < 16; lx++) {
         for (int lz = 0; lz < 16; lz++) {
            int x = x0 + lx, z = z0 + lz;
            double r = Math.sqrt((double) x * x + (double) z * z);
            double keep = 1 - Terrain.smooth(Region.FOG_WALL - 6, Region.FOG_WALL + EDGE_FADE, r + 14 * Terrain.noise(x / 31.0, z / 31.0, 85));
            if (keep <= 0 || keep < 1 && (Terrain.noise(x / 2.3, z / 2.3, 86) + 1) / 2 > keep) {
               continue;
            }
            int top = chunk.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, lx, lz);
            if (top <= chunk.getMinBuildHeight() || !chunk.getBlockState(pos.set(x, top + 1, z)).getFluidState().isEmpty()) {
               continue; // under the seed's water
            }
            chunk.setBlockState(pos.set(x, top, z), ash(x, z), false);
            for (int y = top - 1; y >= top - 3; y--) {
               chunk.setBlockState(pos.set(x, y, z), TUFF, false);
            }
         }
      }
   }

   /**
    * A chunk on the fog wall or just outside it: the seed's terrain, already made, is bent towards ours. At the
    * fog wall the ground is ours; BLEND blocks further out it is the seed's. Seas are lifted to land on the way in.
    */
   public static void blend(ChunkAccess chunk) {
      int minY = chunk.getMinBuildHeight();
      int x0 = chunk.getPos().getMinBlockX(), z0 = chunk.getPos().getMinBlockZ();
      BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
      for (int lx = 0; lx < 16; lx++) {
         for (int lz = 0; lz < 16; lz++) {
            int x = x0 + lx, z = z0 + lz;
            double r = Math.sqrt((double) x * x + (double) z * z);
            double t = 1 - Terrain.smooth(Region.FOG_WALL, Region.FOG_WALL + Region.BLEND, r);
            if (t <= 0) {
               continue;
            }
            int seed = chunk.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, lx, lz);
            int ours = Terrain.height(x, z);
            int top = (int) Math.round(seed + (ours - seed) * t);
            for (int y = seed + 1; y <= top; y++) {
               chunk.setBlockState(pos.set(x, y, z), STONE, false);
            }
            int clearTo = Math.max(seed, chunk.getHeight(Heightmap.Types.WORLD_SURFACE_WG, lx, lz));
            for (int y = Math.max(top + 1, minY + 1); y <= clearTo; y++) {
               // above the new ground: the seed's rock and overhangs go; its sea stays, and fills what was dug below it
               BlockState old = chunk.getBlockState(pos.set(x, y, z));
               if (!old.isAir() && old.getFluidState().isEmpty()) {
                  chunk.setBlockState(pos, y <= Terrain.SEA - 1 ? WATER : AIR, false);
               }
            }
         }
      }
   }
}
