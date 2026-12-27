package com.sololeveling;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.level.block.StandingSignBlock;
import net.minecraft.world.level.block.WallSignBlock;
import net.minecraft.world.level.block.entity.LecternBlockEntity;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SignText;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.RotationSegment;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * The pieces that lie somewhere in the world (docs/story/BUILDING.md, "Putting down"): a book on a lectern, a thing in a
 * frame on the wall, a sign as a sign. Each is put down when a hunter comes near a loaded place, so they also reach a castle that stands
 * already; what a player built or laid down stays, and a piece that finds no room beside it comes to hunters with the
 * loose leaves instead. Every hunter reads the same one; nobody but an operator in creative can take it.
 *
 * <p>A place is written in {@code places.json} as {@code "spot": "x y z facing"}, for a guarded room of the Citadel with
 * its number behind it: such a piece can be read by a hunter who has cleared the room. At a camp or in the ash it is
 * {@code "spot": "name x y z facing"}, x and z from the middle of the place of that name; the ground there may lie a little
 * higher or lower than y.
 */
public final class LoreKeep {
   /** How near a hunter must come, and how often one is looked at. */
   static final double NEAR = 64;
   private static final int EVERY = 20;

   /** Where a piece lies: the cell, the way it faces, the Citadel's room that guards it (-1: none), and how far up and down to look for the ground. */
   record Spot(Lore.Piece piece, BlockPos pos, Direction face, int room, int hills) {
   }

   static final List<Spot> SPOTS = spots();

   private LoreKeep() {
   }

   private static List<Spot> spots() {
      List<Spot> spots = new ArrayList<>();
      for (Lore.Piece piece : Lore.PIECES.values()) {
         if (piece.built() && piece.at().equals("house")) {
            String[] s = piece.spot().split(" ");
            spots.add(new Spot(piece, new BlockPos(Integer.parseInt(s[0]), Integer.parseInt(s[1]), Integer.parseInt(s[2])), Direction.byName(s[3]), s.length > 4 ? Integer.parseInt(s[4]) : -1, 0));
         } else if (piece.built() && !piece.spot().isEmpty()) {
            String[] s = piece.spot().split(" ");
            int[] mid = middle(s[0]);
            if (mid != null) {
               spots.add(new Spot(piece, new BlockPos(mid[0] + Integer.parseInt(s[1]), Integer.parseInt(s[2]), mid[1] + Integer.parseInt(s[3])), Direction.byName(s[4]), -1, 8));
            }
         }
      }
      return List.copyOf(spots);
   }

   /** What this world remembers: where each piece was put, which found no room, and which an operator took away. */
   static final class Kept extends SavedData {
      private static final SavedData.Factory<Kept> TYPE = new SavedData.Factory<>(Kept::new, (tag, registries) -> {
         Kept kept = new Kept();
         kept.flowers = tag.getInt("flowers");
         CompoundTag at = tag.getCompound("at");
         at.getAllKeys().forEach(id -> kept.at.put(id, BlockPos.of(at.getLong(id))));
         tag.getCompound("carried").getAllKeys().forEach(kept.carried::add);
         tag.getCompound("gone").getAllKeys().forEach(kept.gone::add);
         return kept;
      });
      final Map<String, BlockPos> at = new HashMap<>();
      final Set<String> carried = new HashSet<>(), gone = new HashSet<>();
      /** How many have come up before the king's stone (LoreEnd). */
      int flowers;

      static Kept of(ServerLevel level) {
         return level.getServer().overworld().getDataStorage().computeIfAbsent(TYPE, "solo_leveling_lore");
      }

      @Override
      public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
         CompoundTag at = new CompoundTag(), carried = new CompoundTag(), gone = new CompoundTag();
         this.at.forEach((id, pos) -> at.putLong(id, pos.asLong()));
         this.carried.forEach(id -> carried.putBoolean(id, true));
         this.gone.forEach(id -> gone.putBoolean(id, true));
         tag.put("at", at);
         tag.put("carried", carried);
         tag.put("gone", gone);
         tag.putInt("flowers", this.flowers);
         return tag;
      }
   }

   // ---------------------------------------------------------------- the Citadel, asked by reflection: Hollow Crown may be missing

   private static Method stands, cleared;
   private static boolean none;

   private static boolean ask() {
      if (stands == null && !none) {
         try {
            Class<?> state = Class.forName("com.hollowcrown.CitadelState");
            cleared = state.getMethod("roomCleared", Player.class, int.class);
            stands = state.getMethod("stands", ServerLevel.class);
         } catch (ReflectiveOperationException | LinkageError e) {
            none = true;   // without it, or with one from before the pieces
         }
      }
      return !none;
   }

   static int[] middle(String place) {
      try {
         return (int[])Class.forName("com.hollowcrown.CitadelState").getMethod("place", String.class).invoke(null, place);
      } catch (ReflectiveOperationException | LinkageError e) {
         return null;
      }
   }

   /** The Citadel stands in this level, and the land round it is ours. */
   static boolean house(ServerLevel level) {
      try {
         return level.dimension() == Level.OVERWORLD && ask() && (Boolean)stands.invoke(null, level);
      } catch (ReflectiveOperationException e) {
         return false;
      }
   }

   /** The room's guards are dead, for this hunter; in a peaceful world there are none. */
   static boolean quiet(Player player, int room) {
      try {
         return room < 0 || player.level().getDifficulty() == Difficulty.PEACEFUL || ask() && (Boolean)cleared.invoke(null, player, room);
      } catch (ReflectiveOperationException e) {
         return true;
      }
   }

   // ---------------------------------------------------------------- putting down

   @SubscribeEvent
   static void onTick(PlayerTickEvent.Post event) {
      if (!SPOTS.isEmpty() && event.getEntity() instanceof ServerPlayer player && player.tickCount % EVERY == 13
         && Math.abs(player.getX()) < 3200 && Math.abs(player.getZ()) < 3200 && house(player.serverLevel())) {
         near(player.serverLevel(), player.blockPosition());
      }
   }

   /** Looks at every place near here; returns how many pieces were put down. */
   static int near(ServerLevel level, BlockPos here) {
      Kept kept = Kept.of(level);
      int put = 0;
      for (Spot planned : SPOTS) {
         Spot spot = planned.piece.id().equals("z2") ? desk(level, planned) : planned;
         if (spot == null) {
            continue;
         }
         String id = spot.piece.id();
         if (spot.pos.distSqr(here) > NEAR * NEAR || kept.gone.contains(id) || kept.carried.contains(id) || !level.isLoaded(spot.pos) || !level.areEntitiesLoaded(ChunkPos.asLong(spot.pos))) {
            continue;
         }
         BlockPos was = kept.at.get(id);
         if (was != null && lies(level, was, spot)) {
            continue;
         }
         BlockPos now = put(level, spot, was);
         if (now == null) {
            kept.at.remove(id);
            kept.carried.add(id);
            com.mojang.logging.LogUtils.getLogger().info("[lore] no room for {} at {}: it comes with the loose leaves", id, spot.pos.toShortString());
         } else {
            kept.at.put(id, now);
            put++;
         }
         kept.setDirty();
      }
      return put;
   }

   /** The last letter waits for the king's rest and for the lectern that Hollow Crown sets up there only then, wherever that found room; null until it stands. */
   private static Spot desk(ServerLevel level, Spot planned) {
      try {
         BlockPos desk = Floors.cleared(level.getServer()) < Floors.FLOORS ? null : (BlockPos)Class.forName("com.hollowcrown.Explored").getMethod("kneelDesk", ServerLevel.class).invoke(null, level);
         return desk == null ? null : new Spot(planned.piece, desk, planned.face, -1, 0);
      } catch (ReflectiveOperationException | LinkageError e) {
         return null;
      }
   }

   private static boolean thing(Spot spot) {
      return spot.piece.form().equals("thing");
   }

   /** The frame that holds this piece at a cell, or null. */
   private static ItemFrame frame(Level level, BlockPos pos, Lore.Piece piece) {
      return level.getEntitiesOfClass(ItemFrame.class, new AABB(pos).inflate(0.5), f -> Lore.of(f.getItem()) == piece).stream().findFirst().orElse(null);
   }

   private static boolean sign(Spot spot) {
      return spot.piece.form().equals("sign");
   }

   static boolean lies(Level level, BlockPos pos, Spot spot) {
      return thing(spot) ? frame(level, pos, spot.piece) != null : at(level, pos) == spot.piece;
   }

   /** The piece on the lectern or sign at this place, or null. */
   static Lore.Piece at(Level level, BlockPos pos) {
      if (level.getBlockEntity(pos) instanceof SignBlockEntity sign) {
         return Lore.PIECES.get(sign.getPersistentData().getString(Lore.MARK));
      }
      return level.getBlockState(pos).is(Blocks.LECTERN) && level.getBlockEntity(pos) instanceof LecternBlockEntity desk ? Lore.of(desk.getBook()) : null;
   }

   /** Where it was, else its own place, else one of the four cells beside that; null if nothing there is free. */
   static BlockPos put(ServerLevel level, Spot spot, BlockPos was) {
      List<BlockPos> tries = new ArrayList<>();
      if (was != null) {
         tries.add(was);
      }
      tries.add(spot.pos);
      if (thing(spot)) {
         Direction side = spot.face.getClockWise();
         tries.addAll(List.of(spot.pos.relative(side), spot.pos.relative(side.getOpposite()), spot.pos.above(), spot.pos.below()));
      } else {
         Direction.Plane.HORIZONTAL.forEach(side -> tries.add(spot.pos.relative(side)));
      }
      for (int step = 1; step <= spot.hills; step++) {
         tries.add(spot.pos.above(step));
         tries.add(spot.pos.below(step));
      }
      for (BlockPos pos : tries) {
         if (level.isLoaded(pos) && (thing(spot) ? hang(level, pos, spot) : sign(spot) ? write(level, pos, spot) : lay(level, pos, spot))) {
            return pos;
         }
      }
      return null;
   }

   private static boolean lay(ServerLevel level, BlockPos pos, Spot spot) {
      BlockState state = level.getBlockState(pos);
      if (state.isAir()) {
         if (!level.getBlockState(pos.above()).isAir() || !level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), Direction.UP)) {
            return false;
         }
         state = Blocks.LECTERN.defaultBlockState().setValue(LecternBlock.FACING, spot.face);
         level.setBlock(pos, state, Block.UPDATE_ALL);
      }
      // a lectern that holds somebody's own book stays as it is
      return state.is(Blocks.LECTERN) && !state.getValue(LecternBlock.HAS_BOOK) && LecternBlock.tryPlaceBook(null, level, pos, state, Lore.stack(spot.piece));
   }

   /** The sign itself, on the wall behind it or on its own post, waxed. */
   private static boolean write(ServerLevel level, BlockPos pos, Spot spot) {
      BlockPos back = pos.relative(spot.face.getOpposite());
      boolean wall = level.getBlockState(back).isFaceSturdy(level, back, spot.face);
      if (!level.getBlockState(pos).isAir() || !wall && !level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), Direction.UP)) {
         return false;
      }
      BlockState state = wall ? Blocks.SPRUCE_WALL_SIGN.defaultBlockState().setValue(WallSignBlock.FACING, spot.face)
         : Blocks.SPRUCE_SIGN.defaultBlockState().setValue(StandingSignBlock.ROTATION, RotationSegment.convertToSegment(spot.face));
      level.setBlock(pos, state, Block.UPDATE_ALL);
      if (!(level.getBlockEntity(pos) instanceof SignBlockEntity sign)) {
         return false;
      }
      SignText text = sign.getFrontText().setColor(net.minecraft.world.item.DyeColor.WHITE).setHasGlowingText(true);   // without the glow white letters are dark grey
      for (int i = 0; i < 4; i++) {
         text = text.setMessage(i, Component.translatableWithFallback(spot.piece.key() + ".line" + (i + 1), ""));
      }
      sign.setText(text, true);
      sign.setWaxed(true);
      sign.getPersistentData().putString(Lore.MARK, spot.piece.id());
      sign.setChanged();
      level.sendBlockUpdated(pos, state, state, Block.UPDATE_CLIENTS);
      return true;
   }

   private static boolean hang(ServerLevel level, BlockPos pos, Spot spot) {
      BlockPos wall = pos.relative(spot.face.getOpposite());
      if (!level.getBlockState(pos).isAir() || !level.getBlockState(wall).isFaceSturdy(level, wall, spot.face)) {
         return false;
      }
      ItemFrame frame = new ItemFrame(level, pos, spot.face);
      if (!frame.survives()) {
         return false;
      }
      frame.setItem(Lore.stack(spot.piece), false);
      CompoundTag tag = new CompoundTag();
      frame.addAdditionalSaveData(tag);
      tag.putBoolean("Fixed", true);
      frame.readAdditionalSaveData(tag);
      frame.setInvulnerable(true);
      return level.addFreshEntity(frame);
   }

   // ---------------------------------------------------------------- reading, and keeping it there

   private static Spot spot(Lore.Piece piece) {
      return SPOTS.stream().filter(s -> s.piece == piece).findFirst().orElse(null);
   }

   /** A hunter touches a piece that lies somewhere: they read it, or are told that the room is not quiet yet. */
   static boolean touch(Player player, Lore.Piece piece) {
      if (!(player instanceof ServerPlayer hunter) || hunter.isSpectator()) {
         return false;
      }
      Spot spot = spot(piece);
      if (spot != null && !quiet(player, spot.room)) {
         Sys.overlay(hunter, Component.translatable("lore.solo_leveling.guarded").withColor(0x9FD8FF));
         return false;
      }
      Lore.open(hunter, piece);
      return true;
   }

   @SubscribeEvent(priority = EventPriority.HIGHEST)
   static void onBlock(PlayerInteractEvent.RightClickBlock event) {
      Lore.Piece piece = event.getLevel().isClientSide ? null : at(event.getLevel(), event.getPos());
      if (piece != null) {
         event.setCanceled(true);
         event.setCancellationResult(InteractionResult.SUCCESS);
         if (event.getHand() == InteractionHand.MAIN_HAND) {
            touch(event.getEntity(), piece);
         }
      }
   }

   private static Lore.Piece held(Entity entity) {
      return entity instanceof ItemFrame frame && !entity.level().isClientSide ? Lore.of(frame.getItem()) : null;
   }

   /** Only what was hung here: a page that a hunter framed at home is their own. */
   private static boolean hung(Entity entity) {
      Lore.Piece piece = held(entity);
      return piece != null && entity.isInvulnerable() && spot(piece) != null;
   }

   @SubscribeEvent(priority = EventPriority.HIGHEST)
   static void onFrame(PlayerInteractEvent.EntityInteract event) {
      if (hung(event.getTarget())) {
         event.setCanceled(true);
         event.setCancellationResult(InteractionResult.SUCCESS);
         if (event.getHand() == InteractionHand.MAIN_HAND) {
            touch(event.getEntity(), held(event.getTarget()));
         }
      }
   }

   private static boolean operator(Player player) {
      return player.isCreative() && player.hasPermissions(2);
   }

   private static void took(ServerLevel level, Lore.Piece piece) {
      Kept kept = Kept.of(level);
      kept.at.remove(piece.id());
      kept.gone.add(piece.id());
      kept.setDirty();
   }

   @SubscribeEvent(priority = EventPriority.HIGHEST)
   static void onHit(AttackEntityEvent event) {
      if (hung(event.getTarget())) {
         if (operator(event.getEntity())) {
            took((ServerLevel)event.getTarget().level(), held(event.getTarget()));
         } else {
            event.setCanceled(true);
         }
      }
   }

   @SubscribeEvent(priority = EventPriority.HIGHEST)
   static void onBreak(BlockEvent.BreakEvent event) {
      if (event.getLevel() instanceof ServerLevel level) {
         Lore.Piece piece = at(level, event.getPos());
         if (piece != null && spot(piece) != null) {
            if (operator(event.getPlayer())) {
               took(level, piece);
            } else {
               event.setCanceled(true);
            }
         }
      }
   }

   @SubscribeEvent
   static void onExplosion(ExplosionEvent.Detonate event) {
      event.getAffectedBlocks().removeIf(pos -> at(event.getLevel(), pos) != null);
      event.getAffectedEntities().removeIf(LoreKeep::hung);
   }
}
