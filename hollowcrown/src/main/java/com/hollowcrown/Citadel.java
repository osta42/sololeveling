package com.hollowcrown;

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
 * meadow on the crag. What is in the rooms is {@link CitadelRooms}.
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
   private static final BlockState[] STAINED = {Blocks.PURPLE_STAINED_GLASS.defaultBlockState(), Blocks.BLUE_STAINED_GLASS.defaultBlockState(),
         Blocks.CYAN_STAINED_GLASS.defaultBlockState(), Blocks.PURPLE_STAINED_GLASS.defaultBlockState(), Blocks.MAGENTA_STAINED_GLASS.defaultBlockState(),
         Blocks.BLUE_STAINED_GLASS.defaultBlockState()};
   private static final BlockState[] ROCK = {Blocks.DEEPSLATE.defaultBlockState(), Blocks.COBBLED_DEEPSLATE.defaultBlockState(), Blocks.STONE.defaultBlockState(),
         Blocks.TUFF.defaultBlockState(), Blocks.COBBLESTONE.defaultBlockState(), Blocks.DEEPSLATE.defaultBlockState(), Blocks.TUFF.defaultBlockState(),
         Blocks.COBBLED_DEEPSLATE.defaultBlockState()};
   private static final BlockState BRICK = Blocks.DEEPSLATE_BRICKS.defaultBlockState(), CRACKED = Blocks.CRACKED_DEEPSLATE_BRICKS.defaultBlockState();
   private static final BlockState COBBLED = Blocks.COBBLED_DEEPSLATE.defaultBlockState(), BLACK = Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState();
   private static final BlockState BLACK_CRACKED = Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS.defaultBlockState(), PALE = Blocks.TUFF_BRICKS.defaultBlockState();
   private static final BlockState[] HERBS = {Blocks.ALLIUM.defaultBlockState(), Blocks.LILY_OF_THE_VALLEY.defaultBlockState(),
         Blocks.CORNFLOWER.defaultBlockState(), Blocks.AZURE_BLUET.defaultBlockState(), Blocks.FERN.defaultBlockState(),
         Blocks.OXEYE_DAISY.defaultBlockState(), Blocks.AZALEA.defaultBlockState(), Blocks.FLOWERING_AZALEA.defaultBlockState()};
   private static final BlockState[] WILD = {Blocks.SHORT_GRASS.defaultBlockState(), Blocks.SHORT_GRASS.defaultBlockState(), Blocks.SHORT_GRASS.defaultBlockState(),
         Blocks.FERN.defaultBlockState(), Blocks.DANDELION.defaultBlockState(), Blocks.POPPY.defaultBlockState(), Blocks.CORNFLOWER.defaultBlockState(),
         Blocks.OXEYE_DAISY.defaultBlockState()};
   private static final BlockState HEDGE = Blocks.AZALEA_LEAVES.defaultBlockState().setValue(net.minecraft.world.level.block.LeavesBlock.PERSISTENT, true);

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
   private static final int[] L4 = {10, 20, 30, 40}, L3 = {10, 20, 30}, L2 = {10, 20}, L5 = {10, 20, 30, 40, 50};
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
      return ENABLED && (rim(x, z) <= 10 || Math.abs(x) <= 7 && z >= 120 && z <= 216);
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
   private static void set(ChunkAccess chunk, int x, int y, int z, BlockState state) {
      Marks.put(chunk, x, y, z, state);
      if (state.hasBlockEntity() && x >> 4 == chunk.getPos().x && z >> 4 == chunk.getPos().z) {
         net.minecraft.nbt.CompoundTag tag = new net.minecraft.nbt.CompoundTag();
         tag.putInt("x", x);
         tag.putInt("y", y);
         tag.putInt("z", z);
         if (state.is(Blocks.CHEST)) {
            // every chest in the Citadel is a loot chest (owner 2026-12-22: "add the loot chests")
            tag.putString("id", "minecraft:chest");
            tag.putString("LootTable", HollowCrown.MODID + ":citadel/chest");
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

   private static void column(ChunkAccess chunk, int x, int z) {
      double t = rim(x, z);
      if (t > 0) {
         outside(chunk, x, z, t);
         return;
      }
      for (int y = Palace.Y0 + 1; y < F; y++) {
         set(chunk, x, y, z, t > -3 ? rock(x, y, z) : ROCK[0]);
      }
      boolean owned = false;
      Tower skirt = null;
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
         if (big && d > tower.r && d <= tower.r + 1.2 && !inKeep) {
            gallery(chunk, x, z, tower);
            skirt = tower;
         }
         if (d <= tower.r) {
            tower(chunk, x, z, tower, d);
            owned = true;
         }
      }
      if (owned) {
         return;
      }
      double rho = rho(x, z);
      if (rho <= 27) {
         keep(chunk, x, z, rho);
         return;
      }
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
         conservatory(chunk, x, z, glass);
         return;
      }
      grounds(chunk, x, z, t);
      if (skirt != null) {
         skirt(chunk, x, z, skirt);
      }
   }

   // ---- the crag, the causeway and the meadow ----

   private static BlockState rock(int x, int y, int z) {
      double n = Terrain.noise(x / 6.0 + y / 9.0, z / 6.0 - y / 9.0, 411);
      return ROCK[Math.floorMod((int) Math.floor((n + 1) * 4) + (Palace.hash(x, y, z) & 1), ROCK.length)];
   }

   /** The causeway's deck above the meadow at a column, or -1 where there is none: level from the gate, then a long ramp down south. */
   private static int deck(int x, int z) {
      if (Math.abs(x) > 5 || z < 125 || z > 214) {
         return -1;
      }
      return z <= 134 ? RISE : RISE - (z - 134) / 4;
   }

   /** How high the crag's rock stands above the meadow at a column outside its flat top: sheer faces broken by ledges, an outline that wanders. */
   private static int cragTop(int x, int z, double t) {
      double n = Terrain.noise(x / 30.0, z / 30.0, 401), mid = Terrain.noise(x / 11.0, z / 11.0, 404), fine = Terrain.noise(x / 4.0, z / 4.0, 402);
      double raw = RISE - 7.0 * Math.max(0, t + 7 * n + 4 * mid - 1);
      double ledge = Math.floor(raw / 5.0) * 5.0;
      raw = ledge + Math.min(5.0, (raw - ledge) * 4.0) + 1.2 * fine;
      return (int) Math.round(Math.max(0, Math.min(RISE - 1, raw)));
   }

   private static final BlockState TRUNK = Blocks.SPRUCE_LOG.defaultBlockState();
   private static final BlockState NEEDLES = Blocks.SPRUCE_LEAVES.defaultBlockState().setValue(net.minecraft.world.level.block.LeavesBlock.PERSISTENT, true);

   /** Dark spruces on the crag's ledges and round its foot. Writes this column's share of any tree near it; true if a trunk stands here. */
   private static boolean tree(ChunkAccess chunk, int x, int z) {
      boolean trunk = false;
      for (int cx = Math.floorDiv(x - 2, 6); cx <= Math.floorDiv(x + 2, 6); cx++) {
         for (int cz = Math.floorDiv(z - 2, 6); cz <= Math.floorDiv(z + 2, 6); cz++) {
            int seed = Palace.hash(cx, 77, cz);
            int px = cx * 6 + 1 + seed % 4, pz = cz * 6 + 1 + (seed / 4) % 4;
            double tp = rim(px, pz);
            boolean foot = !(tp < 2 || tp > 24 + 10 * Terrain.noise(px / 40.0, pz / 40.0, 409) || (seed / 16) % 100 >= (tp < 12 ? 50 : 28))
                  && cragTop(px, pz, tp) >= 5; // owner 2026-12-22: "remove the trees at the base"; those on the crag's ledges stay
            // groves out on the meadow, thinning to single trees at their edges
            double wood = Terrain.noise(px / 52.0, pz / 52.0, 430);
            boolean grove = !CitadelFlora.ENABLED && !foot && tp > 30 && Math.hypot(px, pz) < 284 && wood > 0.3 && (seed / 16) % 100 < (wood > 0.48 ? 55 : 18) && !road(px, pz, 6) && stream(px, pz) > 5;
            if (!foot && !grove || Math.abs(px) <= 9 && pz > 100 || px > 86 && Math.abs(pz - 19) <= 12) {
               continue;
            }
            int ground = Palace.Y0 + (grove ? lift(px, pz) : cragTop(px, pz, tp)), tall = 6 + (seed / 1600) % 6, dx = Math.abs(x - px), dz = Math.abs(z - pz);
            if (dx == 0 && dz == 0) {
               for (int dy = 1; dy <= tall; dy++) {
                  set(chunk, x, ground + dy, z, TRUNK);
               }
               Marks.putInAir(chunk, x, ground + tall + 1, z, NEEDLES);
               Marks.putInAir(chunk, x, ground + tall + 2, z, NEEDLES);
               trunk = true;
               continue;
            }
            for (int dy = 3; dy <= tall; dy++) {
               int reach = dy == tall ? 1 : (tall - dy) % 2 == 1 ? 2 : 1;
               if (dx <= reach && dz <= reach && dx + dz <= reach + (reach == 2 ? 1 : 0)) {
                  Marks.putInAir(chunk, x, ground + dy, z, NEEDLES);
               }
            }
         }
      }
      return trunk;
   }

   private static void outside(ChunkAccess chunk, int x, int z, double t) {
      int y0 = Palace.Y0;
      double fine = Terrain.noise(x / 4.0, z / 4.0, 402);
      int high = cragTop(x, z, t);
      // the waterfall on the east face and its pool
      boolean band = x > 90 && Math.abs(z - 19) <= 2, fall = false;
      if (band) {
         boolean lip = t <= 1;
         fall = !lip && t <= 3 && Math.abs(z - 19) <= 1;
         high = lip ? RISE - 1 : Math.abs(z - 19) <= 1 ? 0 : high;
         if (lip && Math.abs(z - 19) <= 1) {
            set(chunk, x, y0 + RISE, z, WATER);
         }
      }
      double pool = Math.hypot(x - 108, z - 19);
      for (int h = 1; h <= high; h++) {
         set(chunk, x, y0 + h, z, h == high && (fine > 0.25 || high < 4) ? (fine > 0.55 ? MOSS : GRASS) : rock(x, y0 + h, z));
      }
      if (fall) {
         for (int h = 1; h <= RISE; h++) {
            set(chunk, x, y0 + h, z, WATER);
         }
         return;
      } else if (pool <= 7.5 && high <= 2) {
         set(chunk, x, y0, z, pool > 6.2 ? ROCK[4] : WATER);
         set(chunk, x, y0 - 1, z, pool > 6.2 ? ROCK[0] : WATER);
         for (int h = 1; h <= high; h++) {
            set(chunk, x, y0 + h, z, AIR);
         }
         return;
      }
      int deck = deck(x, z);
      double brook = stream(x, z);
      if (deck < 0 && brook < 3 && high <= 1 && pool > 6.2) {
         // the brook from the waterfall's pool, cut one block into the meadow; the ring road crosses it on a stone bridge
         boolean wet = brook < 1.7, bridge = road(x, z, 2.2);
         for (int h = 1; h <= high; h++) {
            set(chunk, x, y0 + h, z, AIR);
         }
         if (wet) {
            set(chunk, x, y0, z, bridge ? Palace.paving(x, z) : AIR);
            set(chunk, x, y0 - 1, z, WATER);
            set(chunk, x, y0 - 2, z, Blocks.GRAVEL.defaultBlockState());
         } else {
            int pick = Palace.hash(x, 8, z) % 10;
            set(chunk, x, y0, z, bridge ? Palace.paving(x, z) : pick < 3 ? Blocks.GRAVEL.defaultBlockState() : pick < 5 ? MOSS : pick < 6 ? ROCK[4] : GRASS);
            if (!bridge && pick >= 6 && pick < 9) {
               set(chunk, x, y0 + 1, z, Blocks.FERN.defaultBlockState());
            }
         }
         return;
      }
      if (deck >= 0) {
         int a = Math.floorMod(z, 14), ax = Math.abs(x);
         int depth = a < 3 ? 99 : 2 + (a - 8) * (a - 8) / 5;
         for (int h = Math.max(1, Math.min(high + 1, deck - depth + 1)); h <= deck; h++) {
            set(chunk, x, y0 + h, z, h == deck ? (ax == 0 || ax == 4 ? TRIM : Palace.paving(x, z)) : stone(x, y0 + h, z, 0));
         }
         for (int h = deck + 1; h <= deck + 6; h++) {
            set(chunk, x, y0 + h, z, AIR);
         }
         if (ax == 5) {
            set(chunk, x, y0 + deck + 1, z, stone(x, y0 + deck + 1, z, 0.5));
            if (a == 1) {
               set(chunk, x, y0 + deck + 2, z, TRIM);
               set(chunk, x, y0 + deck + 3, z, LANTERN);
            }
         }
         return;
      }
      // the meadow rolls in low swells; it lies flat at the crag's foot, the causeway, the brook and its outer edge
      int lift = high > 0 ? 0 : lift(x, z);
      for (int h = 1; h <= lift; h++) {
         set(chunk, x, y0 + h, z, h == lift ? GRASS : Blocks.DIRT.defaultBlockState());
      }
      if (tree(chunk, x, z) || high > 0 || t < 6) {
         return;
      }
      y0 += lift;
      boolean way = road(x, z, 2.2);
      // boulders lie about the meadow, and scree at the crag's foot thins away from it
      int stone = way ? 0 : boulder(x, z);
      if (stone > 0) {
         for (int h = 0; h <= stone; h++) {
            set(chunk, x, y0 + h, z, h == stone && Palace.hash(x, 9, z) % 3 == 0 ? MOSS : rock(x, y0 + h, z));
         }
         return;
      }
      double away = t + 7 * Terrain.noise(x / 30.0, z / 30.0, 401) + 4 * Terrain.noise(x / 11.0, z / 11.0, 404) - 3.9;
      if (!way && away < 18) {
         double p = (18 - Math.max(0, away)) / 18, v = 0.5 + 0.5 * Terrain.noise(x / 5.0, z / 5.0, 433);
         if (v < p * 0.7) {
            set(chunk, x, y0, z, v < p * 0.2 ? Blocks.GRAVEL.defaultBlockState() : rock(x, y0, z));
            if (v < p * 0.3 && Palace.hash(x, 10, z) % 3 > 0) {
               set(chunk, x, y0 + 1, z, rock(x, y0 + 1, z));
            }
            return;
         }
      }
      // the roads are abandoned: lantern posts still stand along them, and stretches of a low broken wall
      if (!way && road(x, z, 4.2) && !road(x, z, 3.2) && brook > 4) {
         double r4 = Math.hypot(x, z);
         long step = r4 < 240 ? Math.round(Math.atan2(z, x) * 232) : Math.abs(x) > Math.abs(z) ? x : z;
         boolean outer = r4 > 233 || Math.abs(r4 - 232) > 3;
         if (outer && Math.floorMod(step, 22) == 0) {
            set(chunk, x, y0 + 1, z, stone(x, y0 + 1, z, 0));
            set(chunk, x, y0 + 2, z, stone(x, y0 + 2, z, 0.5));
            set(chunk, x, y0 + 3, z, TRIM);
            set(chunk, x, y0 + 4, z, LANTERN);
            return;
         }
         double wall = Terrain.noise(x / 13.0, z / 13.0, 434);
         if (outer && wall > 0.5 && Palace.hash(x, 11, z) % 5 > 0) {
            set(chunk, x, y0 + 1, z, stone(x, y0 + 1, z, 0.8));
            if (wall > 0.65 && Palace.hash(x, 12, z) % 3 == 0) {
               set(chunk, x, y0 + 2, z, stone(x, y0 + 2, z, 1));
            }
            return;
         }
      }
      // the meadow: a road from each route to a ring road, the ring road to the causeway's foot, wild grass and flowers between
      double r = Math.sqrt((double) x * x + (double) z * z);
      if (way) {
         int pick = Palace.hash(x, 3, z) % 10;
         set(chunk, x, y0, z, pick < 5 ? Blocks.GRAVEL.defaultBlockState() : pick < 8 ? Blocks.COARSE_DIRT.defaultBlockState() : ROCK[4]);
         return;
      }
      if (CitadelFlora.ENABLED) {
         CitadelFlora.ground(chunk, x, y0, z, t); // the foliage pass (2026-12-23): the valley meadow's planting, flower borders, a wood's floor
         return;
      }
      int pick = Palace.hash(x, 5, z) % 100;
      double patch = Terrain.noise(x / 19.0, z / 19.0, 403);
      // under the groves the ground is needles and fern, not flowers
      double wood = Terrain.noise(x / 52.0, z / 52.0, 430);
      if (wood > 0.4 && t > 30) {
         if (pick < 30) {
            set(chunk, x, y0, z, pick < 18 ? Blocks.PODZOL.defaultBlockState() : Blocks.COARSE_DIRT.defaultBlockState());
         } else if (pick < 55) {
            set(chunk, x, y0 + 1, z, Blocks.FERN.defaultBlockState());
         }
         return;
      }
      if (pick < 34 + (int) (patch * 22)) {
         set(chunk, x, y0 + 1, z, WILD[pick % (patch > 0.2 ? WILD.length : 4)]);
      }
   }

   private static double clamp(double v) {
      return Math.max(0, Math.min(1, v));
   }

   /** True on a meadow road, with half its width: the ring road, the road from each route, the stub to the causeway's foot. */
   static boolean road(int x, int z, double w) {
      double r = Math.sqrt((double) x * x + (double) z * z);
      return Math.abs(r - 232) <= w && !(z > 0 && Math.abs(x) < 3) || r > 232 && (Math.abs(x) <= w || Math.abs(z) <= w) || z >= 214 && z < 234 && Math.abs(x) <= w + 1;
   }

   private static double brookZ(int x) {
      return 19 + 20 * Terrain.noise(x / 45.0, 3.3, 421) * clamp((x - 112) / 40.0);
   }

   /** Blocks from the middle of the brook that runs east from the waterfall's pool to a pond, or from the pond's shore (below 0 inside it). */
   static double stream(int x, int z) {
      if (x < 108) {
         return 99;
      }
      double line = x <= 272 ? Math.abs(z - brookZ(x)) : 99;
      return Math.min(line, Math.hypot(x - 272, z - brookZ(272)) - 5.5);
   }

   /** How many blocks the meadow swells above its level at a column. */
   static int lift(int x, int z) {
      double t = rim(x, z), r = Math.sqrt((double) x * x + (double) z * z);
      double f = clamp((t - 40) / 25) * clamp((288 - r) / 30) * clamp((stream(x, z) - 4) / 10);
      if (z > 100) {
         f *= clamp((Math.abs(x) - 7) / 12.0);
      }
      if (f <= 0) {
         return 0;
      }
      double n = 0.5 + 0.5 * Terrain.noise(x / 48.0, z / 48.0, 431);
      return (int) Math.max(0, Math.round((4.6 * n * n + 0.8 * Terrain.noise(x / 15.0, z / 15.0, 432)) * f));
   }

   /** How high a boulder stands at a column (0: none). They lie in loose groups, more of them toward the crag. */
   static int boulder(int x, int z) {
      int best = 0;
      for (int cx = Math.floorDiv(x - 4, 22); cx <= Math.floorDiv(x + 4, 22); cx++) {
         for (int cz = Math.floorDiv(z - 4, 22); cz <= Math.floorDiv(z + 4, 22); cz++) {
            int seed = Palace.hash(cx, 78, cz);
            int px = cx * 22 + 4 + seed % 14, pz = cz * 22 + 4 + (seed / 14) % 14;
            double tp = rim(px, pz), pr = Math.hypot(px, pz);
            if (tp < 14 || pr > 286 || (seed / 196) % 100 >= (tp < 70 ? 46 : 20) || road(px, pz, 7) || stream(px, pz) < 6 || Math.abs(px) < 14 && pz > 100) {
               continue;
            }
            double size = 1.6 + (seed / 19600) % 20 / 10.0, d = Math.hypot(x - px, (z - pz) * 1.25);
            if (d < size) {
               best = Math.max(best, 1 + (int) Math.floor((size - d) * 0.9));
            }
         }
      }
      return best;
   }

   /** The top of the crag where nothing stands: the courtyard, its cloister, paving and the low wall on the rim. */
   private static void grounds(ChunkAccess chunk, int x, int z, double t) {
      int ax = Math.abs(x);
      if (t > -2.2 && !(ax <= 5 && z > 100) && !(x > 90 && Math.abs(z - 19) <= 2)) {
         // the rim wall
         set(chunk, x, F, z, stone(x, F, z, 0));
         set(chunk, x, F + 1, z, stone(x, F + 1, z, 0));
         set(chunk, x, F + 2, z, stone(x, F + 2, z, 0.6));
         if (Math.floorMod(x + z, 4) < 2) {
            set(chunk, x, F + 3, z, stone(x, F + 3, z, 1));
         }
         return;
      }
      if (x > 84 && Math.abs(z - 19) <= 1) {
         set(chunk, x, F, z, WATER);
         return;
      }
      boolean court = ax <= 27 && z >= 12 && z <= 97;
      if ((z == 125 || z == 126) && ax <= 5) {
         // the gate's porch: piers and a deep arch standing out from the gatehouse, a corbelled parapet over it
         set(chunk, x, F, z, Palace.paving(x, z));
         BlockState under = STEP.setValue(StairBlock.FACING, Direction.NORTH).setValue(StairBlock.HALF, net.minecraft.world.level.block.state.properties.Half.TOP);
         if (z == 126) {
            if (ax >= 4) {
               for (int h = 1; h <= 6; h++) {
                  set(chunk, x, F + h, z, h == 6 ? STEP.setValue(StairBlock.FACING, Direction.NORTH) : stone(x, F + h, z, 0));
               }
            }
            return;
         }
         for (int h = ax >= 4 ? 1 : ax == 3 ? 8 : 10; h <= 12; h++) {
            set(chunk, x, F + h, z, h == 12 ? SLAB : ax == 3 && h == 8 || ax < 3 && h == 10 ? (ax == 0 ? AMETHYST : under) : h == 11 ? TRIM : ax == 5 ? PILLAR : stone(x, F + h, z, 0));
         }
         for (int h = 25; h <= 29; h++) {
            if (h < 29 || ax % 2 == 1) {
               set(chunk, x, F + h, z, h == 25 ? under : h == 28 ? TRIM : stone(x, F + h, z, 0.6));
            }
         }
         return;
      }
      double ap = rho(x, z + 34);
      if (ap > 14 && ap <= 16.2 && z + 34 < 4 && hip(x, z + 34, ap) && blockAt(x, z) == null) {
         // the apse's buttresses: one at each corner, stepped back half way up and ending in a pinnacle
         int top = ap <= 15.2 ? 84 : 44;
         for (int h = 0; h <= top + (ap <= 15.2 ? 9 : 1); h++) {
            set(chunk, x, F + h, z, h <= top ? stone(x, F + h, z, h > top - 4 ? 0.7 : 0) : ap > 15.2 ? SLAB : h == top + 9 ? AMETHYST : h == top + 1 ? CARVED : PILLAR);
         }
         return;
      }
      if (!court) {
         // buttresses stand against every outer wall, between the windows
         // every outer wall has depth (owner 2026-12-22: "the outer walls seem lacking in detail in depth"): stepped
         // buttresses between the windows, a sloped plinth, a sill and a hood standing out at each window, a cornice
         int[] face = face(x, z);
         if (face != null) {
            int eave = face[0], ox = face[3], oz = face[4];
            Direction in = ox < 0 ? Direction.EAST : ox > 0 ? Direction.WEST : oz < 0 ? Direction.SOUTH : Direction.NORTH;
            BlockState slope = STEP.setValue(StairBlock.FACING, in), under = slope.setValue(StairBlock.HALF, net.minecraft.world.level.block.state.properties.Half.TOP);
            boolean pier = Math.floorMod(face[2], 6) == 0;
            if (face[1] == 2) {
               // the lower stage of a buttress, weathered back to the upper one
               int top = Math.max(5, eave / 3);
               for (int h = 0; h < top; h++) {
                  set(chunk, x, F + h, z, stone(x, F + h, z, 0));
               }
               set(chunk, x, F + top, z, slope);
            } else if (pier) {
               int foot = eave - 2;
               for (int h = 0; h <= foot + 5; h++) {
                  set(chunk, x, F + h, z, h > foot ? (h == foot + 5 ? AMETHYST : PILLAR) : h == foot ? CARVED : stone(x, F + h, z, h > foot - 4 ? 0.7 : 0));
               }
            } else {
               set(chunk, x, F, z, stone(x, F, z, 0));
               set(chunk, x, F + 1, z, stone(x, F + 1, z, 0));
               set(chunk, x, F + 2, z, slope);
               set(chunk, x, F + eave, z, under);
               int bay = Math.floorMod(face[2], 6);
               if ((bay == 2 || bay == 5) && !built(x + 2 * ox, z + 2 * oz) && !built(x + 4 * ox, z + 4 * oz)) {
                  // a slim shaft each side of every window, from the plinth to the cornice
                  for (int h = 3; h < eave; h++) {
                     set(chunk, x, F + h, z, SHAFT);
                  }
               }
               if ((bay == 3 || bay == 4) && !built(x + 2 * ox, z + 2 * oz) && !built(x + 4 * ox, z + 4 * oz)) {
                  for (int l = 0; l < eave; l += 10) {
                     if (l > 0) {
                        set(chunk, x, F + l + 2, z, under);
                     }
                     set(chunk, x, F + l + 8, z, slope);
                  }
               }
            }
            return;
         }
         boolean path = ax <= 4 && z > 110 || Math.abs(t + 6) < 1.5;
         int pick = Palace.hash(x, 6, z) % 100;
         set(chunk, x, F, z, path ? Palace.paving(x, z) : pick < 15 ? MOSS : GRASS);
         if (!path && pick >= 70 && !built(x + 1, z) && !built(x - 1, z) && !built(x, z + 1) && !built(x, z - 1)) {
            set(chunk, x, F + 1, z, WILD[pick % 4]);
         }
         return;
      }
      // the courtyard
      double fountain = Math.hypot(x, z - 71);
      boolean cloister = z >= 45 && (ax >= 23 || z >= 93 || z <= 48);
      if (cloister) {
         set(chunk, x, F, z, (x + z & 1) == 0 ? POLISHED : TILE);
         boolean post = (ax == 23 && z % 4 == 1 && z > 48 && z < 93) || ((z == 48 || z == 93) && ax <= 23 && ax % 4 == 3);
         if (post) {
            for (int h = 1; h <= 5; h++) {
               set(chunk, x, F + h, z, h == 5 ? CARVED : PILLAR);
            }
         }
         int out = Math.min(Math.min(27 - ax, z - 45), 97 - z);
         set(chunk, x, F + 6 + (3 - Math.min(3, out)) / 2, z, ROOF);
         if (out == 2 && (x + z) % 8 == 0) {
            set(chunk, x, F + 5, z, HANGING);
         }
         return;
      }
      if (fountain <= 6.5) {
         set(chunk, x, F, z, POLISHED);
         if (fountain > 5.3) {
            set(chunk, x, F + 1, z, TRIM);
         } else if (fountain < 1.2) {
            for (int h = 1; h <= 5; h++) {
               set(chunk, x, F + h, z, h == 5 ? AMETHYST : h == 4 ? CARVED : PILLAR);
            }
         } else if (fountain < 2.6) {
            set(chunk, x, F + 1, z, TRIM);
            set(chunk, x, F + 2, z, WATER);
         } else {
            set(chunk, x, F + 1, z, WATER);
         }
         return;
      }
      boolean path = ax <= 2 || Math.abs(z - 71) <= 2 || fountain <= 9.5 || z < 45;
      if (path) {
         set(chunk, x, F, z, ax == 0 || z == 71 ? TRIM : Palace.paving(x, z));
         return;
      }
      int pick = Palace.hash(x, 7, z) % 100;
      set(chunk, x, F, z, pick < 12 ? MOSS : GRASS);
      if (ax == 3 || Math.abs(z - 71) == 3 || ax == 22 || z == 49 || z == 92) {
         set(chunk, x, F + 1, z, HEDGE);
      } else if (pick >= 45) {
         set(chunk, x, F + 1, z, HERBS[pick % HERBS.length]);
      }
   }

   /**
    * If this open column lies against a block's outer wall: {the block's eave, steps out (1 or 2), blocks along the wall,
    * the way out in x, the way out in z}. Two steps out counts only where a buttress stands (every six blocks).
    */
   private static int[] face(int x, int z) {
      if (Math.abs(x) <= 28 && z >= 12 && z <= 97) {
         return null;
      }
      for (int out = 1; out <= 2; out++) {
         for (Block b : BLOCKS) {
            if (b.id == GATE || b.id == NARTHEX || b.id == BAY_W || b.id == BAY_E) {
               continue;
            }
            boolean inZ = z > b.z1 && z < b.z2, inX = x > b.x1 && x < b.x2;
            int ox = inZ && x == b.x1 - out ? -1 : inZ && x == b.x2 + out ? 1 : 0, oz = inX && z == b.z1 - out ? -1 : inX && z == b.z2 + out ? 1 : 0;
            if (ox == 0 && oz == 0) {
               continue;
            }
            int along = ox != 0 ? z - b.z1 : x - b.x1;
            if (out == 1 || Math.floorMod(along, 6) == 0 && !built(x - ox, z - oz)) {
               return new int[] {b.eave, out, along, ox, oz};
            }
         }
      }
      return null;
   }

   // ---- towers ----

   /** A steep cone: a tiled shell with overhanging eaves, an amethyst finial and a rod. */
   private static void cone(ChunkAccess chunk, int x, int z, Tower t, double d, double reach, boolean plain) {
      int dx = x - t.x, dz = z - t.z, base = F + t.top;
      boolean big = t.kind != SLIM;
      double u = reach - d;
      // a big tower's spire flares out at the foot (a bell-cast eave) over its gallery
      double rise = big ? (u <= 2.6 ? u * 1.2 : 3.1 + (u - 2.6) * t.slope) : u * t.slope;
      int top = base + (int) Math.round(rise);
      int from = !big ? (d > t.r ? -1 : 1) : d > t.r + 1.2 ? 0 : 1;
      for (int y = Math.max(base + from, top - (int) Math.ceil(t.slope) - 1); y <= top; y++) {
         set(chunk, x, y, z, CONE);
      }
      if (big && d > 2 && hip(dx, dz, d)) {
         // a raised rib up each of the spire's eight edges
         set(chunk, x, top + 1, z, POLISHED);
      }
      if (d < 0.8) {
         set(chunk, x, top + 1, z, AMETHYST);
         set(chunk, x, top + 2, z, AMETHYST);
         set(chunk, x, top + 3, z, ROD);
      }
      if (big && !plain) {
         lucarne(chunk, x, z, Math.min(Math.abs(dx), Math.abs(dz)), t.r + 2 - Math.max(Math.abs(dx), Math.abs(dz)), base, top);
      }
   }

   /** True on the eight lines that run out from a centre between the straight and the diagonal directions (an eight-sided shape's corners). */
   static boolean hip(int dx, int dz, double d) {
      double a = Math.atan2(dz, dx) / (Math.PI / 4) - 0.5;
      double off = Math.abs(a - Math.round(a)) * (Math.PI / 4);
      return d * Math.sin(off) < 0.55;
   }

   /**
    * One column of a small gabled window standing out of a steep roof (a lucarne), on each of the four straight sides:
    * `cross` blocks off its middle, `depth` blocks behind its front; only what stands above the roof is laid.
    */
   private static void lucarne(ChunkAccess chunk, int x, int z, int cross, int depth, int base, int roofTop) {
      if (cross > 2 || depth < 0 || depth > 3) {
         return;
      }
      if (cross == 2) {
         if (depth <= 2 && base + 4 > roofTop) {
            set(chunk, x, base + 4, z, ROOF_SLAB.setValue(SlabBlock.TYPE, SlabType.TOP));
         }
         return;
      }
      if (cross == 1) {
         for (int y = roofTop + 1; y <= base + 4; y++) {
            set(chunk, x, y, z, stone(x, y, z, 0.3));
         }
         if (base + 5 > roofTop) {
            set(chunk, x, base + 5, z, ROOF);
         }
         return;
      }
      if (depth == 0) {
         for (int y = roofTop + 1; y <= base + 7; y++) {
            int up = y - base;
            set(chunk, x, y, z, up <= 1 || up == 5 ? TRIM : up <= 4 ? STAINED[0] : up == 6 ? ROOF : AMETHYST);
         }
      } else if (base + 6 > roofTop) {
         set(chunk, x, base + 6, z, ROOF);
      }
   }

   /** The gallery under a big tower's spire: a ring standing one block out from the wall, carried on corbels. */
   private static void gallery(ChunkAccess chunk, int x, int z, Tower t) {
      for (int h = t.top - 6; h <= t.top; h++) {
         BlockState state = h == t.top - 6 ? ((x + z & 1) == 0 ? CARVED : null) : h == t.top - 5 || h == t.top ? TRIM : h == t.top - 2 ? AMETHYST : stone(x, F + h, z, 0.7);
         if (state != null) {
            set(chunk, x, F + h, z, state);
         }
      }
   }

   /** What stands against a big tower's foot in the open: a battered plinth, eight ribs up to the gallery, a band every twenty blocks. */
   private static void skirt(ChunkAccess chunk, int x, int z, Tower t) {
      if (built(x, z)) {
         return;
      }
      boolean rib = hip(x - t.x, z - t.z, Math.hypot(x - t.x, z - t.z));
      for (int h = 0; h <= t.top - 7; h++) {
         boolean band = h >= 20 && h % 20 == 0 && h < t.top - 10;
         if (rib || h <= 3 || band) {
            set(chunk, x, F + h, z, band ? TRIM : stone(x, F + h, z, h > t.top - 12 ? 0.7 : 0));
         } else if (h == 4 || h >= 21 && h % 20 == 1 && h < t.top - 10) {
            set(chunk, x, F + h, z, SLAB);
         }
      }
   }

   /** The height (above the ground floor) up to which a tower's wall opens into the rooms beside it at a column; 0 if it does not. */
   private static int opensInto(int x, int z, int h) {
      double rho = rho(x, z);
      if (rho <= 25 || rho <= 19.5 && h > TIER1) {
         return h <= TIER1 ? TIER1 : TIER2;
      }
      for (Block b : BLOCKS) {
         if (b.inside(x, z)) {
            return b.eave;
         }
      }
      return 0;
   }

   private static void tower(ChunkAccess chunk, int x, int z, Tower t, double d) {
      int dx = x - t.x, dz = z - t.z;
      double wall = t.kind == SLIM ? 99 : t.r - 1.6;
      if (t.kind == SLIM) {
         for (int h = 0; h <= t.top; h++) {
            boolean edge = d > t.r - 1;
            set(chunk, x, F + h, z, edge && h == t.top - 5 ? AMETHYST : edge && (h == t.top - 2 || h % 20 == 0) ? TRIM : stone(x, F + h, z, h > t.top - 4 ? 0.7 : 0));
         }
         return;
      }
      // the door faces the point (tx, tz): `along` runs toward it, `cross` across it
      double len = Math.max(1, Math.hypot(t.tx - t.x, t.tz - t.z)), ux = (t.tx - t.x) / len, uz = (t.tz - t.z) / len;
      double along = dx * ux + dz * uz, cross = Math.abs(-dx * uz + dz * ux);
      int step = t.kind == STAIR ? t.pitch : 10;
      if (d > wall) {
         boolean edge = d > t.r - 0.8;
         boolean slitColumn = (dx == 0 || dz == 0 || Math.abs(dx) == Math.abs(dz)) && opensInto(x, z, 1) == 0 && opensInto(x, z, 100) == 0;
         for (int h = 0; h <= t.top; h++) {
            int hh = Math.floorMod(h, step), opens = opensInto(x, z, h);
            boolean door = opens > 0 && h < opens && along > 0 && cross <= 1.3 && hh >= 1 && hh <= 3 && (t.kind == STAIR || h < opens);
            boolean keepDoor = door && (t.pitch != 8 || isKeepLevel(h - hh));
            boolean merge = t.kind == ROOMS && opens > 0 && h < opens && hh != 0;
            boolean slit = slitColumn && h > 6 && hh >= 3 && hh <= 6 && h < t.top - 8;
            // a slit's glass sits one block back in the wall where the wall is two thick there
            boolean deep = t.dist(x - Integer.signum(dx), z - Integer.signum(dz)) > wall;
            boolean frame = slitColumn && deep && h > 6 && (hh == 2 || hh == 7) && h < t.top - 8;
            BlockState state = keepDoor || merge ? AIR : slit ? (deep ? AIR : stained(x, F + h, z)) : frame ? TRIM : edge && h == t.top - 6 ? AMETHYST
                  : edge && (h == t.top - 3 || h == t.top - 9) ? TRIM : stone(x, F + h, z, h > t.top - 4 ? 0.7 : 0);
            set(chunk, x, F + h, z, state);
         }
         return;
      }
      set(chunk, x, F, z, POLISHED);
      if (t.kind == ROOMS) {
         for (int h = 10; h <= t.top - 8; h += 10) {
            set(chunk, x, F + h, z, PLANKS);
            if (d < 0.8) {
               set(chunk, x, F + h - 1, z, HANGING);
            }
         }
         return;
      }
      int to = t.top - 12;
      spiral(chunk, x, z, dx, dz, d, Math.atan2(uz, ux), t.pitch, 0, to, wall);
      // every winding stair ends in a room of its own under the spire (owner 2026-12-22: the stairs "lead nowhere");
      // its floor is left open over the last steps
      double turn = (Math.atan2(dz, dx) - Math.atan2(uz, ux)) / (Math.PI * 2), end = to / (double) t.pitch;
      double before = end - turn - Math.floor(end - turn);
      if (d < 1.3 || before >= 0.4) {
         set(chunk, x, F + to + 1, z, d < 1.3 ? PILLAR : DARK_PLANKS);
         int theme = java.util.Arrays.asList(TOWERS).indexOf(t);
         for (int hh = 1; hh <= 4; hh++) {
            BlockState state = CitadelRooms.loft(theme, dx, dz, d, wall, hh, Palace.hash(x, 77 + hh, z) % 100);
            if (state != null) {
               set(chunk, x, F + to + 1 + hh, z, state);
            }
         }
         // a loot chest against the wall, away from the stair head
         double at = Math.atan2(uz, ux) + Math.PI * 2 * (end + 0.3);
         int cx = (int) Math.round(Math.cos(at) * (wall - 0.7)), cz = (int) Math.round(Math.sin(at) * (wall - 0.7));
         if (dx == cx && dz == cz) {
            Direction face = Math.abs(cx) > Math.abs(cz) ? (cx > 0 ? Direction.WEST : Direction.EAST) : cz > 0 ? Direction.NORTH : Direction.SOUTH;
            set(chunk, x, F + to + 2, z, Blocks.CHEST.defaultBlockState().setValue(net.minecraft.world.level.block.ChestBlock.FACING, face));
            set(chunk, x, F + to + 3, z, AIR);
         }
      }
   }

   private static boolean isKeepLevel(int h) {
      if (h == 0) {
         return true;
      }
      for (int level : KEEP) {
         if (level == h) {
            return true;
         }
      }
      // the library's gallery
      return h == 32 || h == 40;
   }

   /**
    * One column of a winding stair round a newel: half-block steps that climb `pitch` blocks each turn and stand level
    * with every floor at the door's side.
    */
   private static void spiral(ChunkAccess chunk, int x, int z, int dx, int dz, double d, double doorAngle, int pitch, int from, int to, double reach) {
      if (d < 1.3) {
         for (int h = from + 1; h <= to; h++) {
            set(chunk, x, F + h, z, h % pitch == 4 ? CARVED : PILLAR);
         }
         return;
      }
      if (d > reach) {
         return;
      }
      double turn = (Math.atan2(dz, dx) - doorAngle) / (Math.PI * 2);
      turn -= Math.floor(turn);
      for (int n = 0; from + n * pitch + turn * pitch <= to; n++) {
         int q = (int) Math.floor(2 * (n * pitch + turn * pitch));
         int y = F + from + 1 + q / 2;
         set(chunk, x, y, z, q % 2 == 0 ? SLAB : SLAB_TOP);
         if (d > reach - 1.2 && n > 0 && Math.floorMod(q, 2 * pitch) == pitch) {
            set(chunk, x, y + 4, z, HANGING);
            set(chunk, x, y + 5, z, TRIM);
         }
      }
   }

   // ---- the keep ----

   /** The step of the grand stair at a column (1 at its foot to 24 at the library's floor), or 0 where it is not. */
   static int grandStair(int x, int z) {
      int ax = Math.abs(x);
      return ax >= 6 && ax <= 11 && z >= 19 && z <= 42 ? 43 - z : 0;
   }

   /** The height up to which the keep's wall is open at a column, because one of its arms joins it there. */
   private static int armOpen(int x, int z) {
      int ax = Math.abs(x), az = Math.abs(z);
      if (ax <= 11 && z >= 20) {
         return 46;
      }
      if (ax >= 20 && az <= 9) {
         return 70;
      }
      return rho(x, z + 34) <= 12 ? 86 : 0;
   }

   private static boolean keepPillar(int x, int z) {
      int ax = Math.abs(x), az = Math.abs(z);
      return Math.hypot(ax - 18, az - 7) <= 1.5 || Math.hypot(ax - 7, az - 18) <= 1.5;
   }

   /** How far along its face a column of an eight-sided wall is from the face's middle; the diagonal faces count from their own middle. */
   private static int lateral(int x, int z) {
      int ax = Math.abs(x), az = Math.abs(z);
      return ax + az > 1.4143 * Math.max(ax, az) - 0.5 && Math.abs(ax - az) < Math.min(ax, az) ? 100 + Math.abs(ax - az) : Math.min(ax, az);
   }

   private static void keep(ChunkAccess chunk, int x, int z, double rho) {
      int stair = grandStair(x, z), open = armOpen(x, z), lat = lateral(x, z);
      boolean pillar = keepPillar(x, z);
      double hole = Math.hypot(x, z + 6);
      boolean southFace = z > 0 && lat < 100 && Math.abs(z) > Math.abs(x) && Math.abs(x) <= 7;
      set(chunk, x, F, z, rho < 6 ? ((x + z & 1) == 0 ? POLISHED : TILE) : (int) rho % 6 == 5 ? TRIM : ((int) rho / 2 + lat) % 2 == 0 ? POLISHED : TILE);
      if (x == 0 && z == Lift.HALL_Z) {
         // the hidden lift: one carved stone in the hall's floor (see Lift)
         set(chunk, x, F, z, CARVED);
      }
      if (rho <= 11) {
         vault(chunk, x, z, rho);
      }
      for (int h = 1; h <= TIER3; h++) {
         int radius = h <= TIER1 ? 27 : h <= TIER2 ? 19 : 12;
         if (rho > radius) {
            break;
         }
         int level = 0, next = TIER3;
         for (int k : KEEP) {
            if (k < h) {
               level = k;
            } else {
               next = k;
               break;
            }
         }
         int hh = h - level;
         boolean outer = rho > radius - 1;
         BlockState state = null;
         if (stair > 0 && h < 48) {
            // the grand stair runs on through the keep's own wall
            state = h < stair ? stone(x, F + h, z, 0) : h == stair ? STEP.setValue(StairBlock.FACING, Direction.NORTH) : AIR;
         } else if (rho > radius - 2) {
            boolean diagonal = lat >= 100;
            int off = diagonal ? lat - 100 : lat;
            boolean bay = h <= TIER1 ? (diagonal ? off == 11 || off == 12 : off <= 1 || off == 6 || off == 7)
                  : h <= TIER2 ? (diagonal ? off == 6 || off == 7 : off <= 1 || off == 5 || off == 6) : off <= 1;
            int sill = level + 3, head = Math.min(next - 3, level + 16);
            double dial = Math.hypot(x, h - 108);
            boolean clock = southFace && h > TIER1 && h <= TIER2;
            bay &= !clock;
            boolean turretDoor = diagonal && off <= 1 && level == 96 && hh >= 1 && hh <= 3;
            if (h < open) {
               state = h == next ? POLISHED : AIR;
            } else if (turretDoor) {
               state = AIR;
            } else if (clock && outer && dial <= 5.6) {
               // the clock: a pale face in an amethyst ring, its hands at a quarter past twelve
               state = dial > 4.5 ? AMETHYST : x == 0 && h >= 108 && h <= 112 || h == 108 && x >= 0 && x <= 3 ? POLISHED : CALCITE;
            } else if (bay && h >= sill && h <= head && h != level) {
               boolean belfry = level == 120;
               state = outer || belfry ? AIR : stained(x, F + h, z); // the glass sits one block back
            } else {
               state = outer && (h == TIER1 || h == TIER2 || h == TIER3) ? TRIM : outer && (h == TIER3 - 3 || h == TIER1 - 4) ? AMETHYST : stone(x, F + h, z, 0);
            }
         } else if (stair > 0 && h < 48) {
            state = h < stair ? stone(x, F + h, z, 0) : h == stair ? STEP.setValue(StairBlock.FACING, Direction.NORTH) : null;
         } else if (pillar && h <= TIER1) {
            state = h == level + 1 || h == next - 1 ? CARVED : PILLAR;
         } else if (h <= TIER1 && h >= 77 && rho > 17) {
            state = stone(x, F + h, z, 0);
         } else if (h == next) {
            boolean stairWell = next == 24 && Math.abs(x) >= 6 && Math.abs(x) <= 11 && z >= 19;
            boolean spiralWell = (next == 120 || next == 136) && hole <= 3.6 && rho <= 10;
            state = stairWell || spiralWell ? null : next == 96 || next == 64 ? ((int) rho % 5 == 4 ? TRIM : (x + z & 1) == 0 ? POLISHED : TILE) : DARK_PLANKS;
         } else if (level >= 96 && level < 136 && hole <= 3.6 && rho <= 10) {
            state = null;
         } else if (level == 96 && hole <= 4.7) {
            // the stair to the bell chamber climbs inside a drum behind the throne; its door is on the far side
            state = z + 6 < -3 && Math.abs(x) <= 1 && hh <= 3 ? null : hh % 8 == 0 ? AMETHYST : stone(x, F + h, z, 0);
         } else {
            state = CitadelRooms.keep(x, z, rho, level, next, hh);
         }
         if (state != null) {
            set(chunk, x, F + h, z, state);
         }
      }
      // the stair behind the throne, up to the bell chamber and the observation room
      if (hole <= 3.6 && rho <= 10) {
         spiral(chunk, x, z, x, z + 6, hole, -Math.PI / 2, 8, 96, 136, 3.6);
      }
      // the roofs over each step in, and the great spire
      boolean diag = lat >= 100, corner = hip(x, z, rho);
      int across = diag ? lat - 100 : lat;
      if (rho > 19 && rho <= 27) {
         shoulder(chunk, x, z, TIER1 + (27 - rho) * 1.5);
         if (rho <= 20.2) {
            boolean bay = !southFace && (diag ? across == 6 || across == 7 : across <= 1 || across == 5 || across == 6);
            skin(chunk, x, z, (int) Math.floor(TIER1 + (27 - rho) * 1.5) + 2, TIER2, corner || !diag && across == 3 && !southFace, bay, 99, 112);
            if (corner) {
               for (int h = 1; h <= 7; h++) {
                  set(chunk, x, F + TIER2 + h, z, h == 7 ? AMETHYST : h == 1 ? CARVED : PILLAR);
               }
            }
         }
      } else if (rho > 12 && rho <= 19) {
         shoulder(chunk, x, z, TIER2 + (19 - rho) * 1.5);
         if (rho <= 13.2) {
            skin(chunk, x, z, (int) Math.floor(TIER2 + (19 - rho) * 1.5) + 2, TIER3, corner, across <= 1, 139, 149);
         }
         if (Math.abs(rho - 18.5) < 0.6 && lat == 0) {
            for (int h = 1; h <= 9; h++) {
               set(chunk, x, F + TIER2 + h, z, h == 9 ? AMETHYST : PILLAR);
            }
         }
      }
      if (rho <= 14.5) {
         // the great spire flares out at its foot, has a raised rib up each edge and a gabled window on four sides
         double u = 14.5 - rho;
         double rise = u <= 2.5 ? u * 1.2 : 3 + (12 - rho) * 3.8 + Math.pow((12 - rho) / 12, 2) * 14;
         int top = F + TIER3 + (int) Math.round(rise);
         if (corner && rho > 2) {
            set(chunk, x, top + 1, z, POLISHED);
         }
         lucarne(chunk, x, z, Math.min(Math.abs(x), Math.abs(z)), 14 - Math.max(Math.abs(x), Math.abs(z)), F + TIER3, top);
         for (int y = Math.max(F + TIER3 + 1, top - 5); y <= top; y++) {
            set(chunk, x, y, z, rho > 12 && y == F + TIER3 + 1 ? AMETHYST : CONE);
         }
         // a pinnacle on each of the lantern's eight corners
         if (rho > 12 && rho <= 13.2 && corner) {
            for (int h = 1; h <= 12; h++) {
               set(chunk, x, F + TIER3 + h, z, h == 12 ? AMETHYST : PILLAR);
            }
         }
         if (rho < 0.8) {
            for (int h = 1; h <= 5; h++) {
               set(chunk, x, top + h, z, h == 5 ? ROD : AMETHYST);
            }
         }
      }
   }

   /**
    * The vault under the grand hall, cut into the crag and reached only by the hidden lift (owner 2026-12-22: "a hidden
    * basement elevator" with the Spire's floor menu). Solo Leveling finds the marker under its floor and lays its dais there.
    */
   private static void vault(ChunkAccess chunk, int x, int z, double rho) {
      int floor = Lift.VAULT_FLOOR;
      boolean corner = hip(x, z, rho);
      if (rho > 10) {
         for (int y = floor; y <= floor + 6; y++) {
            set(chunk, x, y, z, corner ? (y == floor + 6 ? CARVED : PILLAR) : y == floor + 4 ? TRIM : INNER_DARK);
         }
         return;
      }
      set(chunk, x, floor, z, x == 0 && z == Lift.VAULT_Z ? CARVED : (int) rho % 5 == 4 ? TRIM : (x + z & 1) == 0 ? POLISHED : TILE);
      if (x == 0 && z == 0) {
         set(chunk, 0, floor - 1, 0, MARKER);
      }
      int crown = floor + 5 + (int) Math.round(Math.sqrt(100 - rho * rho) * 0.35);
      for (int y = floor + 1; y <= crown; y++) {
         set(chunk, x, y, z, AIR);
      }
      set(chunk, x, crown + 1, z, x == 0 || z == 0 || Math.abs(x) == Math.abs(z) ? TRIM : INNER_DARK);
      if (rho > 8 && rho <= 9 && corner) {
         set(chunk, x, floor + 1, z, PILLAR);
         set(chunk, x, floor + 2, z, PILLAR);
         set(chunk, x, floor + 3, z, LANTERN);
      } else if (rho > 9 && Math.floorMod(x + z, 4) == 0 && !corner) {
         set(chunk, x, crown, z, HANGING);
      }
   }

   /** One column of the skin outside an upper tier's wall: piers, a sill and a hood at each window, a cornice on corbels. */
   private static void skin(ChunkAccess chunk, int x, int z, int from, int to, boolean pier, boolean bay, int sill, int head) {
      for (int h = from; h <= to; h++) {
         BlockState state = h == to ? TRIM : h == to - 1 && (x + z & 1) == 0 ? CARVED : pier ? stone(x, F + h, z, h > to - 6 ? 0.7 : 0)
               : bay && h == sill - 1 ? SLAB_TOP : bay && h == head + 1 ? SLAB : null;
         if (state != null) {
            set(chunk, x, F + h, z, state);
         }
      }
   }

   private static void shoulder(ChunkAccess chunk, int x, int z, double height) {
      int top = F + (int) Math.floor(height);
      set(chunk, x, top, z, ROOF);
      set(chunk, x, top + 1, z, height - Math.floor(height) >= 0.5 ? ROOF : ROOF_SLAB);
   }

   /** The apse: the chapel's eight-sided end behind the keep, with a tall window in each outer face. */
   private static void apse(ChunkAccess chunk, int x, int z, double rho) {
      int dz = z + 34, lat = lateral(x, dz);
      set(chunk, x, F, z, (x + z & 1) == 0 ? POLISHED : TILE);
      int eave = 88;
      for (int h = 1; h <= eave; h++) {
         int level = 0, next = eave;
         for (int k : KEEP) {
            if (k < h && k <= 64) {
               level = k;
            } else if (k >= h && k <= 64) {
               next = k;
               break;
            }
         }
         BlockState state = null;
         if (rho > 12) {
            int off = lat >= 100 ? lat - 100 : lat;
            boolean window = off <= 1 && h >= level + 3 && h <= Math.min(next - 3, level + 20) && dz < 6;
            state = window ? (rho > 13 ? AIR : stained(x, F + h, z)) : rho > 13 && h == eave ? TRIM : rho > 13 && h == eave - 4 ? AMETHYST : stone(x, F + h, z, 0);
         } else if (h == next) {
            state = next == 64 ? ((x + z & 1) == 0 ? POLISHED : TILE) : DARK_PLANKS;
         } else {
            state = CitadelRooms.apse(x, dz, rho, level, h - level);
         }
         if (state != null) {
            set(chunk, x, F + h, z, state);
         }
      }
      double rise = (15.5 - rho) * 1.7;
      int top = F + eave + (int) Math.round(rise);
      for (int y = Math.max(F + eave + 1, top - 2); y <= top; y++) {
         set(chunk, x, y, z, CONE);
      }
      if (rho > 2 && hip(x, dz, rho)) {
         set(chunk, x, top + 1, z, POLISHED);
      }
      if (rho < 0.8) {
         set(chunk, x, top + 1, z, AMETHYST);
         set(chunk, x, top + 2, z, ROD);
      }
   }

   // ---- the wings and other straight-sided parts ----

   private static boolean wing(int id) {
      return id <= FF;
   }

   /** The z of the doors of a wing's rooms (each door is two wide, at this z and the next). */
   private static int[] doors(int id) {
      return switch (id) {
         case A, D -> new int[] {18, 28, 38};
         case B, E -> new int[] {51, 62, 73};
         case C -> new int[] {87, 99};
         default -> new int[] {85, 95};
      };
   }

   private static final int[] CROSS_AD = {23, 33}, CROSS_BE = {57, 68}, CROSS_C = {93}, CROSS_F = {90};

   /** The z of the walls between a wing's rooms. */
   static int[] crosses(int id) {
      return switch (id) {
         case A, D -> CROSS_AD;
         case B, E -> CROSS_BE;
         case C -> CROSS_C;
         default -> CROSS_F;
      };
   }

   private static boolean crossWall(int id, int z) {
      for (int c : crosses(id)) {
         if (c == z) {
            return true;
         }
      }
      return false;
   }

   /** True if a wing's corridor runs on through this end wall at this storey: only where the next block has that storey too. */
   private static boolean through(Block b, int z, int k) {
      boolean north = z <= b.z1 + 1;
      return switch (b.id) {
         case A, D -> north ? k == 0 : k < 3;
         case B, E -> north || k < 2;
         default -> north;
      };
   }

   /** The step of a wing's stair at a column and storey (1 to 10), or 0. The stairs are in blocks A and D, in the corridor. */
   static int flight(int id, int ax, int z, int k) {
      if (id != A && id != D) {
         return 0;
      }
      if (ax == 30 || ax == 31) {
         int i = k == 0 ? z - 14 : k == 1 ? z - 26 : 0;
         return i >= 1 && i <= 10 ? i : 0;
      }
      if ((ax == 33 || ax == 34) && k == 2) {
         int i = 37 - z;
         return i >= 1 && i <= 10 ? i : 0;
      }
      return 0;
   }

   private static void block(ChunkAccess chunk, int x, int z, Block b) {
      int ax = Math.abs(x);
      boolean xWall = x <= b.x1 + 1 || x >= b.x2 - 1, zWall = z <= b.z1 + 1 || z >= b.z2 - 1;
      boolean wall = xWall || zWall, outer = x == b.x1 || x == b.x2 || z == b.z1 || z == b.z2;
      // which way is out, and whether open air lies there (for windows)
      int ox = x <= b.x1 + 1 ? -1 : x >= b.x2 - 1 ? 1 : 0, oz = z <= b.z1 + 1 ? -1 : z >= b.z2 - 1 ? 1 : 0;
      boolean corner = xWall && zWall;
      boolean airy = wall && !corner && !built(x + 3 * ox, z + 3 * oz) && !built(x + 5 * ox, z + 5 * oz);
      int along = xWall ? z - b.z1 : x - b.x1;
      boolean bay = Math.floorMod(along, 6) == 3 || Math.floorMod(along, 6) == 4;
      boolean corridor = wing(b.id) && ax >= 30 && ax <= 34;
      int stair = b.id == NARTHEX ? grandStair(x, z) : 0;
      set(chunk, x, F, z, wall ? stone(x, F, z, 0) : corridor || b.id == NARTHEX || b.id >= TRANS_E || b.id == GATE ? ((x + z & 1) == 0 ? POLISHED : TILE) : PLANKS);
      for (int h = 1; h <= b.eave; h++) {
         int level = 0, next = b.eave, k = 0;
         for (int l : b.levels) {
            if (l < h) {
               level = l;
               k++;
            } else {
               next = l;
               break;
            }
         }
         int hh = h - level, tall = next - level;
         BlockState state = null;
         if (wall) {
            int head = Math.max(7, tall - 4);
            if (opening(b, x, z, ax, k, hh, h, xWall, zWall)) {
               // the gate's portcullis hangs raised in the outer arch
               state = b.id == GATE && z == b.z2 && ax <= 3 && h >= 6 ? BARS : h == level ? PLANKS : AIR;
            } else if (airy && bay && outer && (hh == 2 || hh == head + 1) && hh < tall) {
               state = TRIM;
            } else if (airy && bay && hh >= 3 && hh <= Math.max(7, tall - 4) && hh < tall) {
               state = outer ? AIR : tall > 12 ? stained(x, F + h, z) : STAINED[0]; // set back one block: a deep reveal
            } else {
               state = outer && h == next ? TRIM : stone(x, F + h, z, 0);
            }
         } else if (stair > 0) {
            state = h < stair ? stone(x, F + h, z, 0) : h == stair ? STEP.setValue(StairBlock.FACING, Direction.NORTH) : null;
         } else if (wing(b.id)) {
            int step = flight(b.id, ax, z, k);
            boolean well = hh == tall && flight(b.id, ax, z, k) > 0;
            if (step > 0) {
               boolean north = k == 2;
               state = hh < step ? INNER : hh == step ? WOOD_STEP.setValue(StairBlock.FACING, north ? Direction.NORTH : Direction.SOUTH) : null;
            } else if (well) {
               state = null;
            } else if (h == next) {
               state = corridor ? ((x + z & 1) == 0 ? POLISHED : TILE) : PLANKS;
            } else if (ax == 35 || crossWall(b.id, z) && ax > 35 || ax == 54 && (b.id == B || b.id == E)) {
               state = CitadelRooms.partition(b, x, ax, z, k, hh, tall);
               if ((ax == 35 || ax == 54) && hh <= 2) {
                  for (int c : doors(b.id)) {
                     if (z == c || z == c + 1) {
                        // double doors, their backs to the corridor
                        boolean east = x < 0;
                        state = DOOR.setValue(DoorBlock.FACING, east ? Direction.EAST : Direction.WEST)
                              .setValue(DoorBlock.HALF, hh == 1 ? DoubleBlockHalf.LOWER : DoubleBlockHalf.UPPER)
                              .setValue(DoorBlock.HINGE, (z == c) == east ? DoorHingeSide.LEFT : DoorHingeSide.RIGHT);
                     }
                  }
               }
            } else {
               state = CitadelRooms.wing(b, x, z, ax, k, hh, tall);
            }
         } else if (h == next && h < b.eave || h == b.eave && b.levels[b.levels.length - 1] == b.eave) {
            boolean stairWell = b.id == NARTHEX && Math.abs(x) >= 6;
            state = stairWell ? null : b.id == NARTHEX || b.id >= TRANS_E ? DARK_PLANKS : PLANKS;
         } else {
            state = CitadelRooms.hall(b, x, z, k, level, hh, tall);
         }
         if (state != null) {
            set(chunk, x, F + h, z, state);
         }
      }
      roof(chunk, x, z, b);
   }

   /** True where a wall is left open: doors, the gate passage, corridors running on from one block to the next, arms joining the keep. */
   private static boolean opening(Block b, int x, int z, int ax, int k, int hh, int h, boolean xWall, boolean zWall) {
      switch (b.id) {
         case GATE, RANGE -> {
            if (ax <= 3 && h <= (ax == 3 ? 7 : 9)) {
               return true;
            }
            if (b.id == RANGE) {
               // doors to the courtyard and through to the wings
               return zWall && z < 104 && (ax == 18 || ax == 19) && k == 0 && hh <= 3 || xWall && (z == 103 || z == 104) && hh <= 3;
            }
            return xWall && (z == 107 || z == 108) && k == 0 && hh <= 3 && !zWall;
         }
         case NARTHEX -> {
            return z >= 43 && ax <= 3 && h <= (ax == 3 ? 8 : 10) || z <= 23;
         }
         case TRANS_E, TRANS_W -> {
            // open to the keep; a door each side to the wing and the rooms behind
            return ax <= 23 || zWall && ax >= 31 && ax <= 33 && k == 0 && hh <= 4;
         }
         case NW, NE -> {
            return z >= b.z2 - 1 && ax >= 31 && ax <= 33 && k == 0 && hh <= 4;
         }
         case BAY_W, BAY_E -> {
            return ax <= 76 && z >= b.z1 + 2 && z <= b.z2 - 2 && hh < 9;
         }
         default -> {
            if (zWall && ax >= 30 && ax <= 34 && hh <= 4) {
               return through(b, z, k);
            }
            if ((b.id == B || b.id == E) && ax >= 73 && k < 2 && hh < 9) {
               Block bay = BLOCKS[b.id == B ? 13 : 14];
               return z >= bay.z1 + 2 && z <= bay.z2 - 2;
            }
            if ((b.id == C || b.id == FF) && xWall && ax <= 29 && (z == 103 || z == 104 || b.id == FF && (z == 99 || z == 100)) && hh <= 3) {
               return true;
            }
            if (b.id == FF && x >= 59 && (z == 99 || z == 100) && k == 0 && hh <= 3) {
               return true;
            }
            // doors from the corridor to the courtyard
            return xWall && ax <= 29 && k == 0 && hh <= 3 && (b.id == B || b.id == E) && (z == 62 || z == 63);
         }
      }
   }

   /** A steep gable roof with its end walls, an amethyst-studded ridge and a small window in each gable. */
   private static void roof(ChunkAccess chunk, int x, int z, Block b) {
      double mid = b.ridgeZ ? (b.x1 + b.x2) / 2.0 : (b.z1 + b.z2) / 2.0, half = b.ridgeZ ? (b.x2 - b.x1) / 2.0 : (b.z2 - b.z1) / 2.0;
      double off = Math.abs((b.ridgeZ ? x : z) - mid);
      double rise = (half + 1 - off) * 1.3;
      int top = F + b.eave + (int) Math.floor(rise);
      int end = b.ridgeZ ? Math.min(z - b.z1, b.z2 - z) : Math.min(x - b.x1, b.x2 - x);
      boolean ridge = off < 0.6;
      if (end <= 1) {
         for (int y = F + b.eave + 1; y <= top - 2; y++) {
            int up = y - F - b.eave;
            boolean window = off <= 1 && up >= 3 && up <= Math.min(10, (int) (half * 1.3) - 5);
            set(chunk, x, y, z, window ? (end == 0 ? AIR : stained(x, y, z)) : end == 0 && off <= 2 && up == Math.min(11, (int) (half * 1.3) - 4) ? AMETHYST : stone(x, y, z, 0.3));
         }
      }
      for (int y = Math.max(F + b.eave + 1, top - 1); y <= top; y++) {
         set(chunk, x, y, z, ridge ? TRIM : ROOF);
      }
      if (rise - Math.floor(rise) >= 0.5 && !ridge) {
         set(chunk, x, top + 1, z, ROOF_SLAB);
      }
      if (end == 0) {
         // a raised coping up each gable
         set(chunk, x, top + 1, z, TRIM);
         set(chunk, x, top + 2, z, SLAB);
      }
      dormer(chunk, x, z, b, mid, half, off, top);
      if ((x == b.x1 || x == b.x2) && (z == b.z1 || z == b.z2) && towerAt(x, z) == null) {
         for (int h = 1; h <= 8; h++) {
            set(chunk, x, F + b.eave + h, z, h == 8 ? AMETHYST : h == 1 ? CARVED : PILLAR);
         }
      }
      if (ridge && (end == 0 || Math.floorMod(b.ridgeZ ? z : x, 8) == 0)) {
         set(chunk, x, top + 1, z, AMETHYST);
         set(chunk, x, top + 2, z, end == 0 ? AMETHYST : ROD);
         if (end == 0) {
            set(chunk, x, top + 3, z, ROD);
         }
      }
   }

   /** One column of the gabled dormers that stand along a roof's eaves, one over every other window bay. */
   private static void dormer(ChunkAccess chunk, int x, int z, Block b, double mid, double half, double off, int roofTop) {
      int q = (int) Math.round(half - off), along = b.ridgeZ ? z - b.z1 : x - b.x1, len = b.ridgeZ ? b.z2 - b.z1 : b.x2 - b.x1;
      int m = Math.floorMod(along, 12), start = along - m;
      if (b.id == GATE || b.id == BAY_W || b.id == BAY_E || q > 3 || m < 1 || m > 6 || start + 1 < 4 || start + 6 > len - 4) {
         return;
      }
      int side = (b.ridgeZ ? x : z) < mid ? -1 : 1;
      int wx = b.ridgeZ ? (side < 0 ? b.x1 : b.x2) + 2 * side : x, wz = b.ridgeZ ? z : (side < 0 ? b.z1 : b.z2) + 2 * side;
      if (built(wx, wz)) {
         return;
      }
      int e = F + b.eave;
      if (m == 1 || m == 6) {
         if (q <= 2 && e + 4 > roofTop) {
            set(chunk, x, e + 4, z, ROOF_SLAB.setValue(SlabBlock.TYPE, SlabType.TOP));
         }
      } else if (m == 2 || m == 5) {
         for (int y = roofTop + 1; y <= e + 4; y++) {
            set(chunk, x, y, z, stone(x, y, z, 0.3));
         }
         if (e + 5 > roofTop) {
            set(chunk, x, e + 5, z, ROOF);
         }
      } else if (q == 0) {
         for (int y = roofTop + 1; y <= e + 6; y++) {
            set(chunk, x, y, z, y <= e + 4 ? STAINED[0] : y == e + 5 ? TRIM : ROOF);
         }
      } else if (e + 6 > roofTop) {
         set(chunk, x, e + 6, z, ROOF);
      }
   }

   /** The healing conservatory: an eight-sided glass house with a dome, at the end of the east wing. */
   private static void conservatory(ChunkAccess chunk, int x, int z, double rho) {
      int dx = x - 70, dz = z - 104, lat = lateral(dx, dz);
      boolean rib = lat == 0 || lat == 100 || lat == 5 || lat == 105;
      if (rho > 11) {
         boolean door = dz >= 9 && Math.abs(dx) <= 1;
         for (int h = 0; h <= 12; h++) {
            set(chunk, x, F + h, z, door && h >= 1 && h <= 3 ? AIR : h == 0 || h == 12 || rib ? TILE : h == 1 ? POLISHED : CLEAR);
         }
      } else {
         set(chunk, x, F, z, CitadelRooms.gardenFloor(dx, dz, rho));
         BlockState plant = CitadelRooms.gardenPlant(x, z, dx, dz, rho);
         if (plant != null) {
            set(chunk, x, F + 1, z, plant);
         }
      }
      double rise = Math.sqrt(Math.max(0, 13.2 * 13.2 - rho * rho)) * 0.75;
      int top = F + 12 + (int) Math.round(rise);
      set(chunk, x, top, z, rib || rho < 1.2 ? TILE : CLEAR);
      if (rho < 0.8) {
         set(chunk, x, top + 1, z, AMETHYST);
         set(chunk, x, top + 2, z, ROD);
         set(chunk, x, top - 1, z, CHAIN);
         set(chunk, x, top - 2, z, CHAIN);
         set(chunk, x, top - 3, z, HANGING);
      }
   }
}
