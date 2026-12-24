package com.hollowcrown;

import static com.hollowcrown.Crag.*;
import static com.hollowcrown.CastleMeadow.*;
import static com.hollowcrown.CitadelTowers.*;
import static com.hollowcrown.CitadelKeep.*;
import static com.hollowcrown.Chapel.*;
import static com.hollowcrown.CitadelWings.*;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.chunk.ChunkAccess;

/**
 * The Citadel: a dark Gothic medical castle on a rocky crag at the centre of the meadow (owner 2026-12-22, from the
 * owner's own brief and two concept sheets; third schematic in docs/shots/hollow-crown/citadel-brief). It replaces
 * everything that stood in the middle: the curtain wall, the old palace and the square keep (their files are kept,
 * switched off, in case the wall is wanted again).
 *
 * The keep is eight-sided and steps in three times (27, 19 and 12 blocks from its centre) under a lantern and the
 * great spire; four arms push out of it (an apse north, a transept each side, the grand stair south). Two wings of
 * staggered blocks reach south round a courtyard to a gatehouse. The floor-menu dais (Solo Leveling) is in the
 * middle of the keep's grand hall, at 0, 0.
 *
 * Everything is one function of a column. Heights are counted from the ground floor, which stands RISE above the
 * meadow on the crag. This file holds the plan and hands each column to
 * its part: {@link Crag}, {@link CastleMeadow}, {@link Courtyard}, {@link CitadelKeep}, {@link Chapel},
 * {@link CitadelTowers}, {@link CitadelWings}, {@link GlassHouse}. What is in the rooms is {@link CitadelRooms}.
 */
final class Citadel {
   static final boolean ENABLED = true;
   static final int REACH = 300, RISE = 20;
   /** The y of the ground floor's own blocks. */
   static final int F = Palace.Y0 + RISE;

   static final BlockState AIR = Blocks.AIR.defaultBlockState();
   static final BlockState TRIM = Blocks.POLISHED_TUFF.defaultBlockState(), CARVED = Blocks.CHISELED_DEEPSLATE.defaultBlockState();
   static final BlockState PILLAR = Blocks.POLISHED_BASALT.defaultBlockState(), AMETHYST = Blocks.AMETHYST_BLOCK.defaultBlockState();
   static final BlockState TILE = Blocks.DEEPSLATE_TILES.defaultBlockState(), POLISHED = Blocks.POLISHED_DEEPSLATE.defaultBlockState();
   static final BlockState ROOF = Blocks.DEEPSLATE_TILES.defaultBlockState(), ROOF_SLAB = Blocks.DEEPSLATE_TILE_SLAB.defaultBlockState();
   static final BlockState CONE = Blocks.DEEPSLATE_TILES.defaultBlockState(), ROD = Blocks.LIGHTNING_ROD.defaultBlockState();
   static final BlockState PLANKS = Blocks.SPRUCE_PLANKS.defaultBlockState(), DARK_PLANKS = Blocks.DARK_OAK_PLANKS.defaultBlockState();
   static final BlockState INNER = Blocks.STONE_BRICKS.defaultBlockState(), INNER_DARK = Blocks.DEEPSLATE_BRICKS.defaultBlockState();
   static final BlockState STEP = Blocks.POLISHED_DEEPSLATE_STAIRS.defaultBlockState(), WOOD_STEP = Blocks.DARK_OAK_STAIRS.defaultBlockState();
   static final BlockState SLAB = Blocks.POLISHED_DEEPSLATE_SLAB.defaultBlockState();
   static final BlockState SLAB_TOP = SLAB.setValue(SlabBlock.TYPE, SlabType.TOP);
   static final BlockState SHAFT = Blocks.POLISHED_DEEPSLATE_WALL.defaultBlockState();
   static final BlockState LANTERN = Blocks.LANTERN.defaultBlockState(), HANGING = LANTERN.setValue(LanternBlock.HANGING, true);
   static final BlockState CHAIN = Blocks.CHAIN.defaultBlockState(), WATER = Blocks.WATER.defaultBlockState();
   static final BlockState GRASS = Blocks.GRASS_BLOCK.defaultBlockState(), MOSS = Blocks.MOSS_BLOCK.defaultBlockState();
   static final BlockState CLEAR = Blocks.GLASS.defaultBlockState(), MARKER = Blocks.LODESTONE.defaultBlockState();
   static final BlockState CALCITE = Blocks.CALCITE.defaultBlockState(), DOOR = Blocks.DARK_OAK_DOOR.defaultBlockState();
   static final BlockState BARS = Blocks.IRON_BARS.defaultBlockState().setValue(net.minecraft.world.level.block.IronBarsBlock.EAST, true)
         .setValue(net.minecraft.world.level.block.IronBarsBlock.WEST, true);
   static final BlockState[] STAINED = {Blocks.PURPLE_STAINED_GLASS.defaultBlockState(), Blocks.BLUE_STAINED_GLASS.defaultBlockState(),
         Blocks.CYAN_STAINED_GLASS.defaultBlockState(), Blocks.PURPLE_STAINED_GLASS.defaultBlockState(), Blocks.MAGENTA_STAINED_GLASS.defaultBlockState(),
         Blocks.BLUE_STAINED_GLASS.defaultBlockState()};
   static final BlockState[] ROCK = {Blocks.DEEPSLATE.defaultBlockState(), Blocks.COBBLED_DEEPSLATE.defaultBlockState(), Blocks.STONE.defaultBlockState(),
         Blocks.TUFF.defaultBlockState(), Blocks.COBBLESTONE.defaultBlockState(), Blocks.DEEPSLATE.defaultBlockState(), Blocks.TUFF.defaultBlockState(),
         Blocks.COBBLED_DEEPSLATE.defaultBlockState()};
   static final BlockState BRICK = Blocks.DEEPSLATE_BRICKS.defaultBlockState(), CRACKED = Blocks.CRACKED_DEEPSLATE_BRICKS.defaultBlockState();
   static final BlockState COBBLED = Blocks.COBBLED_DEEPSLATE.defaultBlockState(), BLACK = Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState();
   static final BlockState BLACK_CRACKED = Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS.defaultBlockState(), PALE = Blocks.TUFF_BRICKS.defaultBlockState();
   static final BlockState[] HERBS = {Blocks.ALLIUM.defaultBlockState(), Blocks.LILY_OF_THE_VALLEY.defaultBlockState(),
         Blocks.CORNFLOWER.defaultBlockState(), Blocks.AZURE_BLUET.defaultBlockState(), Blocks.FERN.defaultBlockState(),
         Blocks.OXEYE_DAISY.defaultBlockState(), Blocks.AZALEA.defaultBlockState(), Blocks.FLOWERING_AZALEA.defaultBlockState()};
   static final BlockState[] WILD = {Blocks.SHORT_GRASS.defaultBlockState(), Blocks.SHORT_GRASS.defaultBlockState(), Blocks.SHORT_GRASS.defaultBlockState(),
         Blocks.FERN.defaultBlockState(), Blocks.DANDELION.defaultBlockState(), Blocks.POPPY.defaultBlockState(), Blocks.CORNFLOWER.defaultBlockState(),
         Blocks.OXEYE_DAISY.defaultBlockState()};
   static final BlockState HEDGE = Blocks.AZALEA_LEAVES.defaultBlockState().setValue(net.minecraft.world.level.block.LeavesBlock.PERSISTENT, true);

   // ---- the plan ----

   /** A straight-sided part: its corners, the floors in it (heights above the ground floor), its eaves, which way its ridge runs. */
   record Block(int id, int x1, int z1, int x2, int z2, int[] levels, int eave, boolean ridgeZ) {
      boolean holds(int x, int z) {
         return x >= this.x1 && x <= this.x2 && z >= this.z1 && z <= this.z2;
      }

      boolean inside(int x, int z) {
         return x >= this.x1 + 2 && x <= this.x2 - 2 && z >= this.z1 + 2 && z <= this.z2 - 2;
      }
   }

   static final int A = 0, B = 1, C = 2, D = 3, E = 4, FF = 5, RANGE = 6, GATE = 7, NW = 8, NE = 9, BAY_W = 10, BAY_E = 11, NARTHEX = 12, TRANS_E = 13, TRANS_W = 14;
   static final int[] L4 = {10, 20, 30, 40}, L3 = {10, 20, 30}, L2 = {10, 20}, L5 = {10, 20, 30, 40, 50};
   /** The keep's floors: grand hall, library, physician's quarters (two), chapel, throne room, bell chamber, observation room. */
   static final int[] KEEP = {24, 48, 56, 64, 96, 120, 136};
   static final int TIER1 = 80, TIER2 = 120, TIER3 = 152;
   // first match wins
   static final Block[] BLOCKS = {
         new Block(GATE, -10, 104, 10, 124, L3, 30, true),
         new Block(NARTHEX, -13, 22, 13, 44, new int[] {24}, 48, true),
         new Block(TRANS_E, 22, -11, 42, 11, new int[] {24, 48, 56, 64}, 72, false),
         new Block(TRANS_W, -42, -11, -22, 11, new int[] {24, 48, 56, 64}, 72, false),
         new Block(A, -62, 12, -28, 44, L4, 40, true), new Block(B, -74, 45, -28, 80, L3, 30, true), new Block(C, -64, 81, -28, 106, L2, 20, true),
         new Block(D, 28, 12, 62, 44, L4, 40, true), new Block(E, 28, 45, 74, 78, L3, 30, true), new Block(FF, 28, 79, 60, 102, L2, 20, true),
         new Block(RANGE, -27, 98, 27, 110, L2, 20, false),
         new Block(NW, -50, -40, -28, -12, L5, 50, true), new Block(NE, 28, -38, 50, -12, L4, 40, true),
         new Block(BAY_W, -80, 54, -75, 68, L2, 20, true), new Block(BAY_E, 75, 52, 80, 66, L2, 20, true)};

   static final int STAIR = 1, ROOMS = 0, SLIM = 2;

   /** A tower: where, how wide, how high its wall stands, round or eight-sided, what is in it, and the point its door faces. */
   record Tower(int x, int z, int r, int top, boolean round, int kind, int pitch, int tx, int tz, double slope) {
      double dist(int px, int pz) {
         return this.round ? Math.hypot(px - this.x, pz - this.z) : rho(px - this.x, pz - this.z);
      }
   }

   static final Tower[] TOWERS = {
         // the keep's four stair turrets, in its diagonal corners
         new Tower(-17, -17, 7, 116, false, STAIR, 8, 0, 0, 3.4), new Tower(17, -17, 7, 112, false, STAIR, 8, 0, 0, 3.4),
         new Tower(-17, 17, 7, 110, false, STAIR, 8, 0, 0, 3.4), new Tower(17, 17, 7, 108, false, STAIR, 8, 0, 0, 3.4),
         // the transepts' slim turrets
         new Tower(42, -11, 3, 80, false, SLIM, 0, 0, 0, 4.0), new Tower(42, 11, 3, 80, false, SLIM, 0, 0, 0, 4.0),
         new Tower(-42, -11, 3, 80, false, SLIM, 0, 0, 0, 4.0), new Tower(-42, 11, 3, 80, false, SLIM, 0, 0, 0, 4.0),
         // behind the keep
         new Tower(-46, -44, 10, 112, true, STAIR, 10, -39, -24, 2.9), new Tower(44, -38, 8, 92, false, STAIR, 10, 39, -24, 3.0),
         // the wings
         new Tower(-58, 108, 12, 72, true, STAIR, 10, -46, 95, 2.8), new Tower(64, 80, 8, 56, true, ROOMS, 0, 50, 70, 3.0),
         new Tower(-62, 12, 4, 64, false, SLIM, 0, 0, 0, 4.0), new Tower(62, 12, 4, 60, false, SLIM, 0, 0, 0, 4.0),
         new Tower(-74, 45, 4, 44, false, SLIM, 0, 0, 0, 4.0), new Tower(74, 45, 4, 42, false, SLIM, 0, 0, 0, 4.0),
         new Tower(-70, 84, 4, 34, false, SLIM, 0, 0, 0, 4.0),
         // the gatehouse
         new Tower(-14, 120, 8, 42, false, STAIR, 10, -4, 116, 2.8), new Tower(14, 120, 8, 42, false, STAIR, 10, 4, 116, 2.8)};

   private Citadel() {
   }

   /** How far a column is from the centre of an eight-sided shape, measured so the shape's edge is one distance all round. */
   static double rho(int dx, int dz) {
      int ax = Math.abs(dx), az = Math.abs(dz);
      return Math.max(Math.max(ax, az), (ax + az) / 1.4143);
   }

   /** How far outside the crag's flat top a column lies, in blocks (roughly); 0 or less on top. */
   static double rim(int x, int z) {
      double e = Math.pow(Math.abs(x) / 96.0, 4) + Math.pow(Math.abs(z - 31) / 100.0, 4);
      return (Math.pow(e, 0.25) - 1) * 98;
   }

   static Block blockAt(int x, int z) {
      for (Block b : BLOCKS) {
         if (b.holds(x, z)) {
            return b;
         }
      }
      return null;
   }

   static Tower towerAt(int x, int z) {
      for (Tower t : TOWERS) {
         if (Math.abs(x - t.x) <= t.r && Math.abs(z - t.z) <= t.r && t.dist(x, z) <= t.r) {
            return t;
         }
      }
      return null;
   }

   /** True where any part of the building stands. */
   static boolean built(int x, int z) {
      return rho(x, z) <= 27 || rho(x, z + 34) <= 14 || blockAt(x, z) != null || towerAt(x, z) != null || rho(x - 70, z - 104) <= 12;
   }

   /** The castle's stone: black at the foot, dark brick through the body, weathered tuff only high up. */
   static BlockState stone(int x, int y, int z, double wet) {
      int p = Palace.hash(x, y, z) % 100, up = y - F;
      double patch = Terrain.noise(x / 7.0 + y / 13.0, z / 7.0 - y / 13.0, 420);
      if (up < 5 + patch * 4) {
         return p < 70 ? BLACK : p < 88 ? BLACK_CRACKED : COBBLED;
      }
      if (wet > 0.5 && p < 30) {
         return PALE;
      }
      return p < 72 + (int) (patch * 10) ? BRICK : p < 84 ? CRACKED : p < 95 ? TILE : COBBLED;
   }

   static BlockState stained(int x, int y, int z) {
      return STAINED[Math.floorMod(y / 2 + (x + z) / 2, STAINED.length)];
   }

   /** True on the crag, the castle and the causeway. */
   static boolean covers(int x, int z) {
      return ENABLED && (rim(x, z) <= 13 || Math.abs(x) <= 7 && z >= 120 && z <= 216);
   }

   /**
    * Owner 2026-12-22: the Citadel is a dungeon of the pack's biggest monsters, some of which blow things up (the
    * Mutant Creeper). Explosions here still hurt, but break no block of the castle, its crag or its causeway.
    */
   static void onExplosion(net.neoforged.neoforge.event.level.ExplosionEvent.Detonate event) {
      if (event.getLevel().dimension() == net.minecraft.world.level.Level.OVERWORLD) {
         event.getAffectedBlocks().removeIf(pos -> covers(pos.getX(), pos.getZ()));
      }
   }

   /** Sets a block; one that needs a block entity (a bed, a banner, a barrel) gets it when the chunk is finished, as the game's own worldgen does it. */
   static void set(ChunkAccess chunk, int x, int y, int z, BlockState state) {
      Marks.put(chunk, x, y, z, state);
      if (state.hasBlockEntity() && x >> 4 == chunk.getPos().x && z >> 4 == chunk.getPos().z) {
         net.minecraft.nbt.CompoundTag tag = new net.minecraft.nbt.CompoundTag();
         tag.putInt("x", x);
         tag.putInt("y", y);
         tag.putInt("z", z);
         if (state.is(Blocks.CHEST)) {
            // every chest in the Citadel is a loot chest (owner 2026-12-22: "add the loot chests")
            tag.putString("id", "minecraft:chest");
            tag.putString("LootTable", CitadelLoot.table(x, y, z)); // by the kind of room
         } else {
            tag.putString("id", "DUMMY");
         }
         chunk.setBlockEntityNbt(tag);
      }
   }

   static void place(ChunkAccess chunk) {
      int x0 = chunk.getPos().getMinBlockX(), z0 = chunk.getPos().getMinBlockZ();
      long nearX = x0 <= 0 && x0 + 15 >= 0 ? 0 : Math.min(Math.abs(x0), Math.abs(x0 + 15));
      long nearZ = z0 <= 0 && z0 + 15 >= 0 ? 0 : Math.min(Math.abs(z0), Math.abs(z0 + 15));
      if (nearX * nearX + nearZ * nearZ > (long) REACH * REACH) {
         return;
      }
      for (int x = x0; x < x0 + 16; x++) {
         for (int z = z0; z < z0 + 16; z++) {
            if ((long) x * x + (long) z * z <= (long) REACH * REACH) {
               column(chunk, x, z);
            }
         }
      }
      if (CitadelFlora.ENABLED) {
         CitadelFlora.trees(chunk);
      }
   }

   static void column(ChunkAccess chunk, int x, int z) {
      castle(chunk, x, z);
      CitadelLoot.column(chunk, x, z);
      // last, so that no turret's foot stands in it
      Basement.column(chunk, x, z);
   }

   private static void castle(ChunkAccess chunk, int x, int z) {
      double t = rim(x, z);
      if (t > 0) {
         outside(chunk, x, z, t);
         return;
      }
      for (int y = Palace.Y0 + 1; y < F; y++) {
         set(chunk, x, y, z, t > -3 ? rock(x, y, z) : ROCK[0]);
      }
      boolean owned = false;
      Tower near = null;
      for (Tower tower : TOWERS) {
         if (Math.abs(x - tower.x) > tower.r + 3 || Math.abs(z - tower.z) > tower.r + 3) {
            continue;
         }
         double d = tower.dist(x, z);
         boolean big = tower.kind != SLIM;
         // a keep turret's inner side stands inside the keep: nothing is hung on it there
         boolean inKeep = tower.pitch == 8 && rho(x, z) <= 19.5;
         double reach = tower.r + (big ? 2.6 : 1.6);
         if (d <= reach && !(inKeep && d > tower.r + 1.6)) {
            cone(chunk, x, z, tower, d, reach, inKeep);
         }
         if (d <= tower.r) {
            tower(chunk, x, z, tower, d);
            owned = true;
            if (tower.pitch == 8) {
               overTurret(chunk, x, z, tower.top);
            }
         } else if (d <= tower.r + 3 && !inKeep) {
            near = tower;
         }
      }
      if (owned) {
         return;
      }
      double rho = rho(x, z);
      if (rho <= 27) {
         keep(chunk, x, z, rho);
      } else {
         beside(chunk, x, z, t);
         if (rho <= 30) {
            outwork(chunk, x, z, rho); // the keep's own masonry standing out over its neighbours
         }
      }
      // last, what stands out from a tower or from the chapel over the ground and the roofs beside it
      if (near != null) {
         CitadelTowers.against(chunk, x, z, near);
      }
      if (rho > 27 && rho(x, z + 34) > 14 && rho(x, z + 34) <= 17) {
         Chapel.against(chunk, x, z);
      }
   }

   /** The parts round the keep: the apse, the wings, the glass garden, the open ground. */
   private static void beside(ChunkAccess chunk, int x, int z, double t) {
      double apse = rho(x, z + 34);
      if (apse <= 14) {
         apse(chunk, x, z, apse);
         return;
      }
      Block b = blockAt(x, z);
      if (b != null) {
         block(chunk, x, z, b);
         return;
      }
      double glass = rho(x - 70, z - 104);
      if (glass <= 12) {
         GlassHouse.conservatory(chunk, x, z, glass);
         return;
      }
      grounds(chunk, x, z, t);
   }

}
