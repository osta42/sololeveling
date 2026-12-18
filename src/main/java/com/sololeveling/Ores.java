package com.sololeveling;

import com.mojang.serialization.Codec;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.piston.PistonStructureResolver;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.event.level.BlockDropsEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.PistonEvent;
import net.neoforged.neoforge.registries.DeferredHolder;

/**
 * Ores by ring: the nearer the centre an ore is mined, the more it yields, so walking inwards pays a miner too. The
 * bonus follows the land's level (see {@link Rings#zoneLevel}): none where the land is level 1, one extra of every drop
 * at level 100. An ore a player (or anything else) placed is remembered by its chunk and pays nothing when broken: no
 * bonus and no Mining, so silk-touching ores and placing them again earns nothing.
 */
public final class Ores {
   /** The share added to an ore's drops at land level 100; it grows evenly from 0 at level 1. */
   public static final double MAX_BONUS = 1.0;

   /** Ores placed in this chunk, as packed block positions. */
   public static final DeferredHolder<AttachmentType<?>, AttachmentType<Set<Long>>> PLACED = SoloLeveling.ATTACHMENTS.register("placed_ores",
      () -> AttachmentType.<Set<Long>>builder(() -> new HashSet<>())
         .serialize(Codec.LONG.listOf().xmap(list -> (Set<Long>)new HashSet<>(list), set -> List.copyOf(set)))
         .build());

   private Ores() {
   }

   static void init() {
      // loads the class so the attachment registers
   }

   /** The share added to an ore's drops where the land is this level. */
   public static double bonus(int landLevel) {
      return landLevel <= 1 ? 0.0 : MAX_BONUS * Math.min(landLevel - 1, Rings.CENTRE_LEVEL - 1) / (Rings.CENTRE_LEVEL - 1);
   }

   /** How many extra items a drop of {@code count} gets: the whole part of count times bonus, and a chance at one more. */
   public static int extra(int count, double bonus, float roll) {
      double more = count * bonus;
      int whole = (int)more;
      return whole + (roll < more - whole ? 1 : 0);
   }

   /** The land's level for ore here; 1 where the rings are off and in the End. */
   static int landLevel(Level level, BlockPos pos) {
      if (!Rings.ENABLED || level.dimension() == Level.END) {
         return 1;
      }
      return Rings.zoneLevel(Rings.distance(level, pos.getX() + 0.5, pos.getZ() + 0.5));
   }

   public static boolean placed(LevelAccessor level, BlockPos pos) {
      ChunkAccess chunk = level.getChunk(pos);
      return chunk.hasData(PLACED) && chunk.getData(PLACED).contains(pos.asLong());
   }

   static void mark(LevelAccessor level, BlockPos pos, boolean placed) {
      ChunkAccess chunk = level.getChunk(pos);
      if (!placed && !chunk.hasData(PLACED)) {
         return;
      }
      Set<Long> set = chunk.getData(PLACED);
      if (placed ? set.add(pos.asLong()) : set.remove(pos.asLong())) {
         chunk.setUnsaved(true);
      }
   }

   /** Blocks remembered when placed: ores (no bonus, no Mining) and logs (no Logging) pay only when found. */
   public static boolean tracked(BlockState state) {
      return state.is(Tags.Blocks.ORES) || state.is(BlockTags.LOGS);
   }

   /** Remembers an ore or log that was placed rather than found. */
   @SubscribeEvent(priority = EventPriority.LOWEST)
   public static void onPlace(BlockEvent.EntityPlaceEvent event) {
      if (!event.isCanceled() && !event.getLevel().isClientSide() && tracked(event.getPlacedBlock())) {
         mark(event.getLevel(), event.getPos(), true);
      }
   }

   /**
    * Runs before {@link Work#onDrops} (normal priority before low): a placed ore drops as normal, with no bonus (Work
    * skips it too); a found one gets the ring's bonus.
    */
   @SubscribeEvent
   public static void onDrops(BlockDropsEvent event) {
      if (event.isCanceled() || !event.getState().is(Tags.Blocks.ORES)) {
         return;
      }
      ServerLevel level = event.getLevel();
      BlockPos pos = event.getPos();
      if (placed(level, pos)) {
         return;
      }
      if (!(event.getBreaker() instanceof ServerPlayer player) || Work.tradeOf(event.getState(), event.getDrops().stream().map(ItemEntity::getItem).toList()) == null) {
         return;
      }
      double bonus = bonus(landLevel(level, pos));
      if (bonus <= 0.0) {
         return;
      }
      RandomSource random = player.getRandom();
      for (ItemEntity drop : List.copyOf(event.getDrops())) {
         ItemStack stack = drop.getItem();
         int more = extra(stack.getCount(), bonus, random.nextFloat());
         if (more > 0) {
            event.getDrops().add(new ItemEntity(level, drop.getX(), drop.getY(), drop.getZ(), stack.copyWithCount(more)));
         }
      }
   }

   /** After Work has looked at it, a broken placed ore or log is forgotten. */
   @SubscribeEvent(priority = EventPriority.LOWEST)
   public static void onDropsDone(BlockDropsEvent event) {
      if (tracked(event.getState())) {
         mark(event.getLevel(), event.getPos(), false);
      }
   }

   /** A placed ore that a piston moves is still a placed ore where it lands. */
   @SubscribeEvent(priority = EventPriority.LOWEST)
   public static void onPiston(PistonEvent.Pre event) {
      if (event.isCanceled() || !(event.getLevel() instanceof ServerLevel level)) {
         return;
      }
      PistonStructureResolver helper = event.getStructureHelper();
      if (helper == null || !helper.resolve()) {
         return;
      }
      Direction push = helper.getPushDirection();
      List<BlockPos> moved = new ArrayList<>();
      for (BlockPos pos : helper.getToPush()) {
         if (placed(level, pos)) {
            mark(level, pos, false);
            moved.add(pos.relative(push));
         }
      }
      for (BlockPos pos : helper.getToDestroy()) {
         mark(level, pos, false);
      }
      for (BlockPos pos : moved) {
         mark(level, pos, true);
      }
   }
}
