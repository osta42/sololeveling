package com.sololeveling;

import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.AbortableIterationConsumer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ColorResolver;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.level.entity.LevelEntityGetter;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Stands in for the server's world: it holds a gate's blocks, and keeps what the gate's own {@code begin} puts into it.
 * Its constructor never runs ({@link Headless#bare}); nothing ticks, nobody is in it, sounds and particles go nowhere.
 */
public final class StageLevel extends ServerLevel {
   private Long2ObjectOpenHashMap<BlockState> blocks;
   public List<Entity> entities;
   public long time;
   private StageChunks chunks;
   private net.minecraft.server.ServerScoreboard board;

   private StageLevel() {
      super(null, null, null, null, null, null, null, false, 0L, null, false, null);
   }

   static StageLevel of(Halls.Plan laid) {
      StageLevel level = Headless.bare(StageLevel.class);
      Class<?> up = net.minecraft.world.level.Level.class;
      level.blocks = new Long2ObjectOpenHashMap<>(laid.at().length * 2);
      for (int i = 0; i < laid.at().length; i++) {
         level.blocks.put(laid.at()[i], laid.states()[i]);
      }
      level.entities = new ArrayList<>();
      level.time = 24000L;
      level.chunks = Headless.bare(StageChunks.class);
      var known = Headless.registries();
      Headless.set(up, level, "random", net.minecraft.util.RandomSource.create(7L));
      Headless.set(up, level, "thread", Thread.currentThread());
      Headless.set(up, level, "threadSafeRandom", net.minecraft.util.RandomSource.create(8L));
      level.board = new net.minecraft.server.ServerScoreboard(null);
      Headless.set(up, level, "registryAccess", known);
      Headless.set(up, level, "damageSources", new net.minecraft.world.damagesource.DamageSources(known));
      Headless.set(up, level, "dimension", net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.DIMENSION,
         net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(SoloLeveling.MODID, "gates")));
      Headless.set(up, level, "dimensionTypeRegistration",
         known.registryOrThrow(net.minecraft.core.registries.Registries.DIMENSION_TYPE).getHolderOrThrow(net.minecraft.world.level.dimension.BuiltinDimensionTypes.OVERWORLD));
      Headless.set(up, level, "worldBorder", new net.minecraft.world.level.border.WorldBorder());
      java.util.function.Supplier<net.minecraft.util.profiling.ProfilerFiller> none = () -> net.minecraft.util.profiling.InactiveProfiler.INSTANCE;
      Headless.set(up, level, "profiler", none);
      Headless.set(ServerLevel.class, level, "players", new ArrayList<ServerPlayer>());
      return level;
   }

   public Iterable<it.unimi.dsi.fastutil.longs.Long2ObjectMap.Entry<BlockState>> laid() {
      return this.blocks.long2ObjectEntrySet();
   }

   public int count() {
      return this.blocks.size();
   }

   // ---------------------------------------------------------------- blocks

   @Override
   public BlockState getBlockState(BlockPos pos) {
      BlockState state = this.blocks.get(pos.asLong());
      return state == null ? Blocks.AIR.defaultBlockState() : state;
   }

   @Override
   public FluidState getFluidState(BlockPos pos) {
      return this.getBlockState(pos).getFluidState();
   }

   @Override
   public boolean setBlock(BlockPos pos, BlockState state, int flags, int left) {
      if (state.isAir()) {
         this.blocks.remove(pos.asLong());
      } else {
         this.blocks.put(pos.asLong(), state);
      }
      return true;
   }

   @Override
   public boolean removeBlock(BlockPos pos, boolean moving) {
      return this.setBlock(pos, this.getFluidState(pos).createLegacyBlock(), 3, 0);
   }

   @Override
   public boolean destroyBlock(BlockPos pos, boolean drop, Entity by, int left) {
      return this.removeBlock(pos, false);
   }

   @Override
   public BlockEntity getBlockEntity(BlockPos pos) {
      return null;
   }

   @Override
   public boolean isLoaded(BlockPos pos) {
      return true;
   }

   @Override
   public boolean hasChunk(int x, int z) {
      return true;
   }

   @Override
   public int getHeight(net.minecraft.world.level.levelgen.Heightmap.Types type, int x, int z) {
      BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos(x, 250, z);
      while (at.getY() > -64 && !this.getBlockState(at).blocksMotion()) {
         at.move(0, -1, 0);
      }
      return at.getY() + 1;
   }

   @Override
   public Iterable<VoxelShape> getBlockCollisions(Entity one, AABB box) {
      List<VoxelShape> all = new ArrayList<>();
      for (BlockPos pos : BlockPos.betweenClosed(BlockPos.containing(box.minX, box.minY - 1, box.minZ), BlockPos.containing(box.maxX, box.maxY, box.maxZ))) {
         VoxelShape shape = this.getBlockState(pos).getCollisionShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO);
         if (!shape.isEmpty()) {
            VoxelShape there = shape.move(pos.getX(), pos.getY(), pos.getZ());
            if (there.toAabbs().stream().anyMatch(box::intersects)) {
               all.add(there);
            }
         }
      }
      return all;
   }

   @Override
   public List<VoxelShape> getEntityCollisions(Entity one, AABB box) {
      return List.of();
   }

   @Override
   public int getBlockTint(BlockPos pos, ColorResolver what) {
      return what == net.minecraft.client.renderer.BiomeColors.WATER_COLOR_RESOLVER ? 0x3F76E4 : what == net.minecraft.client.renderer.BiomeColors.FOLIAGE_COLOR_RESOLVER ? 0x6A7039 : 0x90814D;
   }

   // ---------------------------------------------------------------- creatures and things

   @Override
   public boolean addFreshEntity(Entity one) {
      if (!this.entities.contains(one)) {
         this.entities.add(one);
      }
      return true;
   }

   @Override
   public boolean addWithUUID(Entity one) {
      return this.addFreshEntity(one);
   }

   private Iterable<Entity> living() {
      return this.entities.stream().filter(e -> !e.isRemoved()).toList();
   }

   @Override
   public Entity getEntity(int id) {
      for (Entity one : this.living()) {
         if (one.getId() == id) {
            return one;
         }
      }
      return null;
   }

   @Override
   public Entity getEntity(UUID id) {
      return this.getEntities().get(id);
   }

   @Override
   public Iterable<Entity> getAllEntities() {
      return this.living();
   }

   @Override
   public java.util.Collection<net.neoforged.neoforge.entity.PartEntity<?>> getPartEntities() {
      return List.of();
   }

   @Override
   public LevelEntityGetter<Entity> getEntities() {
      StageLevel level = this;
      return new LevelEntityGetter<>() {
         @Override
         public Entity get(int id) {
            return level.getEntity(id);
         }

         @Override
         public Entity get(UUID id) {
            for (Entity one : level.living()) {
               if (one.getUUID().equals(id)) {
                  return one;
               }
            }
            return null;
         }

         @Override
         public Iterable<Entity> getAll() {
            return level.living();
         }

         @Override
         public <U extends Entity> void get(EntityTypeTest<Entity, U> test, AbortableIterationConsumer<U> out) {
            for (Entity one : level.living()) {
               U as = test.tryCast(one);
               if (as != null && out.accept(as).shouldAbort()) {
                  return;
               }
            }
         }

         @Override
         public void get(AABB box, Consumer<Entity> out) {
            for (Entity one : level.living()) {
               if (one.getBoundingBox().intersects(box)) {
                  out.accept(one);
               }
            }
         }

         @Override
         public <U extends Entity> void get(EntityTypeTest<Entity, U> test, AABB box, AbortableIterationConsumer<U> out) {
            for (Entity one : level.living()) {
               U as = one.getBoundingBox().intersects(box) ? test.tryCast(one) : null;
               if (as != null && out.accept(as).shouldAbort()) {
                  return;
               }
            }
         }
      };
   }

   @Override
   public List<ServerPlayer> players() {
      return List.of();
   }

   @Override
   public List<ServerPlayer> getPlayers(Predicate<? super ServerPlayer> which, int most) {
      return List.of();
   }

   // ---------------------------------------------------------------- the rest of a world

   @Override
   public long getGameTime() {
      return this.time;
   }

   @Override
   public long getDayTime() {
      return 18000L;
   }

   @Override
   public net.minecraft.server.level.ServerChunkCache getChunkSource() {
      return this.chunks;
   }

   @Override
   public net.minecraft.server.ServerScoreboard getScoreboard() {
      return this.board;
   }

   @Override
   public MinecraftServer getServer() {
      return null;
   }

   @Override
   public Difficulty getDifficulty() {
      return Difficulty.NORMAL;
   }

   @Override
   public DifficultyInstance getCurrentDifficultyAt(BlockPos pos) {
      return new DifficultyInstance(Difficulty.NORMAL, 0L, 0L, 0.0F);
   }

   @Override
   public GameRules getGameRules() {
      return new GameRules();
   }

   @Override
   public net.minecraft.world.flag.FeatureFlagSet enabledFeatures() {
      return net.minecraft.world.flag.FeatureFlags.DEFAULT_FLAGS;
   }

   @Override
   public <T extends ParticleOptions> int sendParticles(T what, double x, double y, double z, int count, double dx, double dy, double dz, double speed) {
      return 0;
   }

   @Override
   public <T extends ParticleOptions> boolean sendParticles(ServerPlayer to, T what, boolean far, double x, double y, double z, int count, double dx, double dy, double dz, double speed) {
      return false;
   }

   @Override
   public void playSeededSound(Player not, double x, double y, double z, Holder<SoundEvent> sound, SoundSource source, float volume, float pitch, long seed) {
   }

   @Override
   public void playSeededSound(Player not, Entity at, Holder<SoundEvent> sound, SoundSource source, float volume, float pitch, long seed) {
   }

   @Override
   public void gameEvent(Holder<GameEvent> what, Vec3 at, GameEvent.Context context) {
   }

   @Override
   public void levelEvent(Player not, int what, BlockPos at, int data) {
   }

   @Override
   public void globalLevelEvent(int what, BlockPos at, int data) {
   }

   @Override
   public void broadcastEntityEvent(Entity one, byte what) {
   }

   @Override
   public void sendBlockUpdated(BlockPos pos, BlockState from, BlockState to, int flags) {
   }

   @Override
   public void updateNeighborsAt(BlockPos pos, Block block) {
   }

   @Override
   public void scheduleTick(BlockPos pos, Block block, int delay) {
   }

   @Override
   public void scheduleTick(BlockPos pos, Fluid fluid, int delay) {
   }

   @Override
   public String toString() {
      return "gate preview";
   }
}
