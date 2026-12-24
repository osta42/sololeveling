package com.sololeveling;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Clearable;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.phys.AABB;

/**
 * The pocket space the Spire's floors are fought in: the dimension {@code solo_leveling:spire}, empty but for the
 * floors in use. Every floor has its own place there, {@link #SPACING} blocks from the next, built when someone enters
 * and wiped when it has stood empty for a while ({@link Floors} decides when).
 *
 * <p>What is built at a floor's place, first match wins:
 * <ul>
 * <li>a boss floor: its boss's own arena structure, if that mod is installed and the structure can be placed; else
 * the template {@code solo_leveling:spire/arena_<floor>}; else a placeholder box;</li>
 * <li>any other floor: the template {@code solo_leveling:spire/landscape_<1 to 8>} of its landscape; else a
 * placeholder box.</li>
 * </ul>
 * The templates are the slots the handmade landscapes will fill: none ships yet, so every floor is a placeholder box
 * today. In a template, a structure block in data mode named {@code entry} marks where hunters arrive and ones named
 * {@code spawn} where monsters appear; both are removed when the template is placed.
 */
public final class Pocket {
   private static final org.slf4j.Logger LOG = com.mojang.logging.LogUtils.getLogger();
   public static final ResourceKey<Level> DIMENSION = ResourceKey.create(Registries.DIMENSION, ResourceLocation.fromNamespaceAndPath(SoloLeveling.MODID, "spire"));
   /** Blocks from one floor's place to the next. */
   static final int SPACING = 1024;
   /** The y of a placeholder's floor blocks; hunters stand one above. Templates are placed with their lowest layer here. */
   static final int Y = 64;
   /** Half the inner width of a placeholder landscape box and of a placeholder arena, and their inner height. */
   static final int LANDSCAPE_HALF = 32;
   static final int ARENA_HALF = 40;
   static final int HEIGHT = 24;
   /** A boss floor that falls back from its structure is built this far to the side, clear of anything half placed. */
   static final int FALLBACK_Z = 512;
   /** Chunks of a wipe done in one tick. */
   static final int WIPE_CHUNKS = 3;
   /** The game-test server has no dimensions but the flat overworld: there the floors stand far out in it. */
   private static final boolean TEST = Boolean.getBoolean("sololeveling.selftest");
   private static final int TEST_X = 200_000;
   private static final int SET = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;

   public enum Kind {
      /** A placeholder: a slab in a box of barriers. */
      BOX,
      /** One of the mod's own templates (a handmade landscape or arena). */
      TEMPLATE,
      /** Another mod's arena structure. */
      STRUCTURE,
      /** One of the descent's great halls: nothing in it can be broken or built on. */
      HALL
   }

   /** A floor's place as built: what it is, the space it takes, where hunters arrive and where monsters gather. */
   public record Slot(int floor, Kind kind, BoundingBox box, BlockPos entry, BlockPos centre, List<BlockPos> spawns) {
      /** True for a block that is part of the floor's edge: it cannot be broken, and nothing is placed beyond it. */
      public boolean edge(BlockPos pos) {
         if (!this.box.isInside(pos)) {
            return true;
         }
         if (this.kind == Kind.HALL) {
            return true;
         }
         if (this.kind == Kind.STRUCTURE) {
            return false;
         }
         boolean shell = pos.getX() == this.box.minX() || pos.getX() == this.box.maxX() || pos.getZ() == this.box.minZ() || pos.getZ() == this.box.maxZ()
            || pos.getY() == this.box.minY() || pos.getY() == this.box.maxY();
         return shell || this.kind == Kind.BOX && pos.getY() <= this.box.minY() + 1;
      }
   }

   private Pocket() {
   }

   /** The level the floors are in, or null when this world has no pocket space. */
   public static ServerLevel level(MinecraftServer server) {
      ServerLevel pocket = server.getLevel(DIMENSION);
      return pocket != null ? pocket : TEST ? server.overworld() : null;
   }

   /** True for the level the floors are in. */
   public static boolean is(Level level) {
      return level.dimension() == DIMENSION || TEST && level.dimension() == Level.OVERWORLD;
   }

   static int centreX(ServerLevel level, int floor) {
      return (level.dimension() == DIMENSION ? 0 : TEST_X) + floor * SPACING;
   }

   /** The floor whose place this x lies in, or 0. */
   public static int floorAt(Level level, int x) {
      int floor = Math.floorDiv(x - (level.dimension() == DIMENSION ? 0 : TEST_X) + SPACING / 2, SPACING);
      return floor >= 1 && floor <= Floors.FLOORS ? floor : 0;
   }

   public static ResourceLocation landscapeFile(int landscape) {
      return ResourceLocation.fromNamespaceAndPath(SoloLeveling.MODID, "spire/landscape_" + landscape);
   }

   public static ResourceLocation arenaFile(int floor) {
      return ResourceLocation.fromNamespaceAndPath(SoloLeveling.MODID, "spire/arena_" + floor);
   }

   /** Builds the floor's place and says what was built. */
   static Slot build(ServerLevel level, int floor) {
      int cx = centreX(level, floor);
      if (Halls.of(floor) != 0) {
         return Halls.slot(level, floor);
      }
      Floors.Boss boss = Floors.boss(floor);
      Slot slot;
      if (boss != null) {
         slot = structure(level, floor, boss.arena(), boss.altar(), cx, 0);
         if (slot == null) {
            slot = template(level, floor, arenaFile(floor), cx, FALLBACK_Z);
         }
         if (slot == null) {
            slot = box(level, floor, cx, FALLBACK_Z, ARENA_HALF, floor >= Floors.FLOORS ? Blocks.RED_CONCRETE : Blocks.PURPLE_CONCRETE);
         }
      } else {
         slot = template(level, floor, landscapeFile(Floors.landscape(floor)), cx, 0);
         if (slot == null) {
            slot = box(level, floor, cx, 0, LANDSCAPE_HALF, accent(Floors.family(floor)));
         }
      }
      return slot;
   }

   private static Block accent(Families.Family family) {
      if (family == null) {
         return Blocks.CYAN_CONCRETE;
      }
      return switch (family) {
         case UNDEAD -> Blocks.LIGHT_GRAY_CONCRETE;
         case BEASTS -> Blocks.BROWN_CONCRETE;
         case CONSTRUCTS -> Blocks.CYAN_CONCRETE;
         case DRAKES -> Blocks.RED_CONCRETE;
         case FROST -> Blocks.LIGHT_BLUE_CONCRETE;
         case FLAME -> Blocks.ORANGE_CONCRETE;
         case FOREST -> Blocks.GREEN_CONCRETE;
         case VOID -> Blocks.PURPLE_CONCRETE;
      };
   }

   /**
    * The placeholder: a paved slab, edged in the colour of the family that holds it, inside walls and a roof of
    * barriers. It stands for a landscape or an arena that has not been made yet.
    */
   static Slot box(ServerLevel level, int floor, int cx, int cz, int half, Block accent) {
      int out = half + 1;
      int top = Y + HEIGHT + 1;
      BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
      BlockState barrier = Blocks.BARRIER.defaultBlockState();
      for (int dx = -out; dx <= out; dx++) {
         for (int dz = -out; dz <= out; dz++) {
            int ax = Math.abs(dx);
            int az = Math.abs(dz);
            if (ax == out || az == out) {
               for (int y = Y - 1; y <= top; y++) {
                  level.setBlock(pos.set(cx + dx, y, cz + dz), barrier, SET);
               }
               continue;
            }
            Block paving = dx == 0 && dz == 0 ? Blocks.SEA_LANTERN : ax >= half - 1 || az >= half - 1 ? accent
               : ax % 8 == 0 || az % 8 == 0 ? Blocks.POLISHED_ANDESITE : Blocks.SMOOTH_STONE;
            level.setBlock(pos.set(cx + dx, Y - 1, cz + dz), Blocks.POLISHED_DEEPSLATE.defaultBlockState(), SET);
            level.setBlock(pos.set(cx + dx, Y, cz + dz), paving.defaultBlockState(), SET);
            level.setBlock(pos.set(cx + dx, top, cz + dz), barrier, SET);
         }
      }
      return new Slot(floor, Kind.BOX, new BoundingBox(cx - out, Y - 1, cz - out, cx + out, top, cz + out), new BlockPos(cx, Y + 1, cz + half - 6),
         new BlockPos(cx, Y + 1, cz), List.of());
   }

   /** Places one of the mod's templates, centred here. Null when there is no such template. */
   static Slot template(ServerLevel level, int floor, ResourceLocation id, int cx, int cz) {
      Optional<StructureTemplate> found = level.getStructureManager().get(id);
      if (found.isEmpty()) {
         return null;
      }
      StructureTemplate template = found.get();
      Vec3i size = template.getSize();
      if (size.getX() <= 0 || size.getY() <= 0 || size.getZ() <= 0) {
         return null;
      }
      BlockPos origin = new BlockPos(cx - size.getX() / 2, Y, cz - size.getZ() / 2);
      StructurePlaceSettings settings = new StructurePlaceSettings();
      template.placeInWorld(level, origin, origin, settings, level.getRandom(), Block.UPDATE_CLIENTS);
      BoundingBox box = template.getBoundingBox(settings, origin);
      BlockPos entry = null;
      List<BlockPos> spawns = new ArrayList<>();
      for (StructureTemplate.StructureBlockInfo info : template.filterBlocks(origin, settings, Blocks.STRUCTURE_BLOCK)) {
         if (info.nbt() == null || !"DATA".equals(info.nbt().getString("mode"))) {
            continue;
         }
         String name = info.nbt().getString("metadata");
         if (name.equals("entry")) {
            entry = info.pos();
         } else if (name.equals("spawn")) {
            spawns.add(info.pos());
         } else {
            continue;
         }
         level.setBlock(info.pos(), Blocks.AIR.defaultBlockState(), SET);
      }
      BlockPos centre = middle(level, box, false);
      return new Slot(floor, Kind.TEMPLATE, box, entry != null ? entry : centre, centre, List.copyOf(spawns));
   }

   /**
    * Places another mod's structure here, the way the place command does. Null when the structure is not in this game
    * or cannot be placed whole.
    */
   static Slot structure(ServerLevel level, int floor, ResourceLocation id, ResourceLocation altar, int cx, int cz) {
      Structure structure = level.registryAccess().registryOrThrow(Registries.STRUCTURE).get(id);
      if (structure == null) {
         return null;
      }
      try {
         ChunkGenerator generator = level.getChunkSource().getGenerator();
         StructureStart made = structure.generate(level.registryAccess(), generator, generator.getBiomeSource(), level.getChunkSource().randomState(),
            level.getStructureManager(), level.getSeed(), new ChunkPos(new BlockPos(cx, Y, cz)), 0, level, biome -> true);
         if (!made.isValid()) {
            LOG.warn("[solo_leveling] The Spire could not place {} for floor {}: the structure did not start", id, floor);
            return null;
         }
         // a structure that starts below the world's floor or above its roof but is no taller than the world is moved to fit
         // (QC 2026-12-21: Cataclysm's Frosted Prison started one block too low, so floor 20 was fought on a bare slab)
         BoundingBox first = made.getBoundingBox();
         int low = level.getMinBuildHeight() + 4, high = level.getMaxBuildHeight() - 4;
         int lift = first.minY() < low ? low - first.minY() : first.maxY() > high ? high - first.maxY() : 0;
         StructureStart start = made;
         if (lift != 0 && first.getYSpan() <= high - low) {
            for (net.minecraft.world.level.levelgen.structure.StructurePiece piece : made.getPieces()) {
               piece.move(0, lift, 0);
            }
            start = new StructureStart(structure, made.getChunkPos(), 0, new net.minecraft.world.level.levelgen.structure.pieces.PiecesContainer(made.getPieces()));
         }
         StructureStart placed = start;
         BoundingBox box = start.getBoundingBox();
         if (box.minY() < level.getMinBuildHeight() || box.maxY() >= level.getMaxBuildHeight() || box.getXSpan() > SPACING - 64 || box.getZSpan() > SPACING - 64) {
            LOG.warn("[solo_leveling] The Spire could not place {} for floor {}: it does not fit ({})", id, floor, box);
            return null;
         }
         ChunkPos from = new ChunkPos(SectionPos.blockToSectionCoord(box.minX()), SectionPos.blockToSectionCoord(box.minZ()));
         ChunkPos to = new ChunkPos(SectionPos.blockToSectionCoord(box.maxX()), SectionPos.blockToSectionCoord(box.maxZ()));
         ChunkPos.rangeClosed(from, to).forEach(chunk -> {
            level.getChunk(chunk.x, chunk.z);
            placed.placeInChunk(level, level.structureManager(), generator, level.getRandom(), new BoundingBox(chunk.getMinBlockX(), level.getMinBuildHeight(),
               chunk.getMinBlockZ(), chunk.getMaxBlockX(), level.getMaxBuildHeight(), chunk.getMaxBlockZ()), chunk);
         });
         BlockPos centre = altar == null ? null : beside(level, box, altar);
         if (centre == null) {
            centre = middle(level, box, true);
         }
         BlockPos entry = centre;
         for (int[] step : new int[][] {{0, 8}, {8, 0}, {0, -8}, {-8, 0}, {0, 4}, {4, 0}}) {
            int y = stand(level, centre.getX() + step[0], centre.getZ() + step[1], Math.min(box.maxY(), centre.getY() + 6), Math.max(box.minY(), centre.getY() - 6), false);
            if (y != Integer.MIN_VALUE) {
               entry = new BlockPos(centre.getX() + step[0], y, centre.getZ() + step[1]);
               break;
            }
         }
         return new Slot(floor, Kind.STRUCTURE, box, entry, centre, List.of());
      } catch (RuntimeException e) {
         LOG.error("[solo_leveling] The Spire could not place {} for floor {}", id, floor, e);
         return null;
      }
   }

   /** A place to stand at the middle of the box: the lowest there is, or the highest. The box's own middle if none. */
   private static BlockPos middle(ServerLevel level, BoundingBox box, boolean lowest) {
      BlockPos centre = box.getCenter();
      int y = stand(level, centre.getX(), centre.getZ(), box.maxY(), box.minY(), lowest);
      return y == Integer.MIN_VALUE ? centre : new BlockPos(centre.getX(), y, centre.getZ());
   }

   /** A place to stand next to the first block of this kind in the box (a boss's altar). Null if there is none. */
   private static BlockPos beside(ServerLevel level, BoundingBox box, ResourceLocation blockId) {
      Block block = BuiltInRegistries.BLOCK.getOptional(blockId).orElse(null);
      if (block == null) {
         return null;
      }
      BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
      for (int cx = SectionPos.blockToSectionCoord(box.minX()); cx <= SectionPos.blockToSectionCoord(box.maxX()); cx++) {
         for (int cz = SectionPos.blockToSectionCoord(box.minZ()); cz <= SectionPos.blockToSectionCoord(box.maxZ()); cz++) {
            LevelChunk chunk = level.getChunk(cx, cz);
            for (int index = 0; index < chunk.getSectionsCount(); index++) {
               LevelChunkSection section = chunk.getSection(index);
               if (section.hasOnlyAir() || !section.maybeHas(state -> state.is(block))) {
                  continue;
               }
               int baseY = SectionPos.sectionToBlockCoord(chunk.getSectionYFromSectionIndex(index));
               for (int y = 0; y < 16; y++) {
                  for (int x = 0; x < 16; x++) {
                     for (int z = 0; z < 16; z++) {
                        if (!section.getBlockState(x, y, z).is(block)) {
                           continue;
                        }
                        pos.set(chunk.getPos().getMinBlockX() + x, baseY + y, chunk.getPos().getMinBlockZ() + z);
                        if (!box.isInside(pos)) {
                           continue;
                        }
                        for (int[] step : new int[][] {{0, 2}, {2, 0}, {0, -2}, {-2, 0}, {0, 3}, {3, 0}, {0, -3}, {-3, 0}}) {
                           int at = stand(level, pos.getX() + step[0], pos.getZ() + step[1], pos.getY() + 3, pos.getY() - 3, false);
                           if (at != Integer.MIN_VALUE) {
                              return new BlockPos(pos.getX() + step[0], at, pos.getZ() + step[1]);
                           }
                        }
                        return pos.above().immutable();
                     }
                  }
               }
            }
         }
      }
      return null;
   }

   /**
    * The y a creature can stand at in this column between two heights: solid under its feet, room for its body, no
    * liquid. Searches upwards for the lowest such place or downwards for the highest. Integer.MIN_VALUE if none.
    */
   static int stand(ServerLevel level, int x, int z, int high, int low, boolean lowest) {
      BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
      for (int i = 0; i <= high - low; i++) {
         int y = lowest ? low + i : high - i;
         BlockState under = level.getBlockState(pos.set(x, y - 1, z));
         if (!under.blocksMotion() || !under.getFluidState().isEmpty()) {
            continue;
         }
         BlockState feet = level.getBlockState(pos.set(x, y, z));
         BlockState head = level.getBlockState(pos.set(x, y + 1, z));
         if (feet.getCollisionShape(level, pos).isEmpty() && head.getCollisionShape(level, pos).isEmpty() && feet.getFluidState().isEmpty() && head.getFluidState().isEmpty()) {
            return y;
         }
      }
      return Integer.MIN_VALUE;
   }

   /** Where the index-th of this many creatures appears on the floor. */
   static BlockPos spawnPoint(ServerLevel level, Slot slot, int index, int size, double spread) {
      if (!slot.spawns().isEmpty()) {
         return slot.spawns().get(Math.floorMod(index, slot.spawns().size()));
      }
      double angle = Math.PI * 2.0 * index / Math.max(1, size) + level.getRandom().nextDouble() * 0.4;
      double reach = slot.kind() == Kind.BOX ? Math.max(4.0, spread + level.getRandom().nextDouble() * 3.0) : 5.0 + level.getRandom().nextDouble() * 2.0;
      int x = slot.centre().getX() + (int)Math.round(Math.cos(angle) * reach);
      int z = slot.centre().getZ() + (int)Math.round(Math.sin(angle) * reach);
      if (slot.kind() == Kind.BOX) {
         return new BlockPos(x, slot.centre().getY(), z);
      }
      int y = stand(level, x, z, Math.min(slot.box().maxY(), slot.centre().getY() + 5), Math.max(slot.box().minY(), slot.centre().getY() - 5), false);
      return y == Integer.MIN_VALUE ? slot.centre() : new BlockPos(x, y, z);
   }

   // ---------------------------------------------------------------- wiping

   private static final class Job {
      final ServerLevel level;
      final BoundingBox box;
      final Deque<ChunkPos> chunks = new ArrayDeque<>();
      final Runnable done;

      Job(ServerLevel level, BoundingBox box, Runnable done) {
         this.level = level;
         this.box = box;
         this.done = done;
         ChunkPos.rangeClosed(new ChunkPos(SectionPos.blockToSectionCoord(box.minX()), SectionPos.blockToSectionCoord(box.minZ())),
            new ChunkPos(SectionPos.blockToSectionCoord(box.maxX()), SectionPos.blockToSectionCoord(box.maxZ()))).forEach(this.chunks::add);
      }
   }

   private static final Map<Integer, Job> JOBS = new LinkedHashMap<>();

   /** Starts emptying a floor's place, a few chunks a tick. {@code done} runs when nothing is left. */
   static void wipe(ServerLevel level, int floor, BoundingBox box, Runnable done) {
      JOBS.put(floor, new Job(level, box, done));
   }

   static boolean wiping(int floor) {
      return JOBS.containsKey(floor);
   }

   /** Finishes the floor's wipe right now (someone wants in, or a test). */
   static void finish(int floor) {
      Job job = JOBS.remove(floor);
      if (job != null) {
         while (!job.chunks.isEmpty()) {
            clear(job, job.chunks.poll());
         }
         end(job);
      }
   }

   /** Forgets every wipe (the server is stopping; what is left is wiped when it next starts). */
   static void reset() {
      JOBS.clear();
   }

   static void tick() {
      if (JOBS.isEmpty()) {
         return;
      }
      Map.Entry<Integer, Job> first = JOBS.entrySet().iterator().next();
      Job job = first.getValue();
      for (int i = 0; i < WIPE_CHUNKS && !job.chunks.isEmpty(); i++) {
         clear(job, job.chunks.poll());
      }
      if (job.chunks.isEmpty()) {
         JOBS.remove(first.getKey());
         end(job);
      }
   }

   private static void clear(Job job, ChunkPos at) {
      ServerLevel level = job.level;
      BoundingBox box = job.box;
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

   private static void end(Job job) {
      AABB space = AABB.of(job.box).inflate(4.0);
      for (Entity entity : job.level.getEntities((Entity)null, space, entity -> !(entity instanceof Player))) {
         entity.discard();
      }
      job.done.run();
   }
}
