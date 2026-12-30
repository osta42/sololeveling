package com.sololeveling;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundMoveVehiclePacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.TicketType;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.PlayerRideable;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.portal.DimensionTransition;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.neoforged.neoforge.event.entity.EntityMountEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * {@code /mount}: brings a hunter's own dragon or horse to them, from any distance and any dimension (owner, 2026-12-29:
 * "can we also make a command to teleport mounts thru waystones i have a pet dragon"). The world remembers where every
 * tamed mount was last seen; the place is loaded, and the animal itself is moved. Nothing is ever made from a saved copy,
 * so there can be no second one. The Waystones mod already carries a mount that is being ridden; what is added to that is
 * room to stand for a big one ({@link #settle}). docs/MOUNTS.md has the choices.
 */
public final class Mounts {
   /** Seconds between two calls that worked. */
   public static final int COOLDOWN = 30;
   /** How much air there may be between a called mount and its hunter, and how far up or down from them it may stand, in blocks. */
   public static final double GAP = 3.0, STEP = 3.0;
   /** How far from a waystone or a wall free ground is looked for, in blocks, sideways and up or down. */
   public static final int REACH = 24, RISE = 6;
   /** Ticks a far-away place may take to load before the call is given up. */
   private static final int PATIENCE = 200;
   /** A mount that moved this far in one tick was teleported. */
   private static final double JUMP = 24.0;
   private static final int EVERY = 40;
   /** Lets go by itself, so a call that is never finished keeps nothing loaded. */
   private static final TicketType<ChunkPos> TICKET = TicketType.create("solo_leveling_mount", Comparator.comparingLong(ChunkPos::toLong), PATIENCE + 100);

   enum Result { OK, WAITING, NONE, UNKNOWN_NAME, NOT_YOURS, RIDING, TAKEN, NO_ROOM, LOST, HERE_NOT, COOLING, DEAD }

   /** A mount as the world remembers it. */
   static final class Entry {
      final UUID id;
      UUID owner;
      ResourceLocation type;
      /** Its given name, or empty. */
      String name = "";
      ResourceKey<Level> world;
      BlockPos at;
      /** The world's time when its owner last got on, 0 for never. */
      long ridden;

      Entry(UUID id) {
         this.id = id;
      }

      Component title() {
         return this.name.isEmpty() ? BuiltInRegistries.ENTITY_TYPE.get(this.type).getDescription() : Component.literal(this.name);
      }
   }

   static final class Store extends SavedData {
      static final SavedData.Factory<Store> TYPE = new SavedData.Factory<>(Store::new, (tag, registries) -> load(tag));
      final Map<UUID, Entry> mounts = new LinkedHashMap<>();

      @Override
      public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
         ListTag list = new ListTag();
         for (Entry e : this.mounts.values()) {
            CompoundTag c = new CompoundTag();
            c.putUUID("id", e.id);
            c.putUUID("owner", e.owner);
            c.putString("type", e.type.toString());
            c.putString("name", e.name);
            c.putString("world", e.world.location().toString());
            c.putLong("at", e.at.asLong());
            c.putLong("ridden", e.ridden);
            list.add(c);
         }
         tag.put("mounts", list);
         return tag;
      }

      static Store load(CompoundTag tag) {
         Store store = new Store();
         for (Tag one : tag.getList("mounts", Tag.TAG_COMPOUND)) {
            CompoundTag c = (CompoundTag)one;
            Entry e = new Entry(c.getUUID("id"));
            e.owner = c.getUUID("owner");
            e.type = ResourceLocation.parse(c.getString("type"));
            e.name = c.getString("name");
            e.world = ResourceKey.create(Registries.DIMENSION, ResourceLocation.parse(c.getString("world")));
            e.at = BlockPos.of(c.getLong("at"));
            e.ridden = c.getLong("ridden");
            store.mounts.put(e.id, e);
         }
         return store;
      }
   }

   /** A call that waits for a far-away place to load. */
   private record Call(UUID mount, int until) {
   }

   private static final Map<UUID, Call> CALLS = new HashMap<>();
   /** The server tick from which each hunter may call again. */
   private static final Map<UUID, Integer> READY = new HashMap<>();
   private static final Map<Entity, Vec3> LAST = new WeakHashMap<>();
   private static final Set<Entity> ARRIVED = Collections.newSetFromMap(new WeakHashMap<>());

   private Mounts() {
   }

   static Store store(MinecraftServer server) {
      return server.overworld().getDataStorage().computeIfAbsent(Store.TYPE, "solo_leveling_mounts");
   }

   // ---------------------------------------------------------------- whose, and where

   /** Whose tamed animal this is, or null. */
   static UUID owner(Entity entity) {
      if (!(entity instanceof Mob) || !(entity instanceof OwnableEntity pet)) {
         return null;
      }
      boolean tame = entity instanceof TamableAnimal animal ? animal.isTame() : !(entity instanceof AbstractHorse horse) || horse.isTamed();
      return tame ? pet.getOwnerUUID() : null;
   }

   /** Dragons, horses and everything else made to be ridden. Anything its owner has got on counts as well. */
   private static boolean mountable(Entity entity) {
      return entity instanceof AbstractHorse || entity instanceof PlayerRideable || Mobs.spared(entity);
   }

   private static Entry note(Entity entity, boolean ridden) {
      UUID owner = owner(entity);
      if (owner == null || !(entity.level() instanceof ServerLevel level)) {
         return null;
      }
      Store store = store(level.getServer());
      Entry entry = store.mounts.get(entity.getUUID());
      if (entry == null) {
         if (!ridden && !mountable(entity)) {
            return null;
         }
         store.mounts.put(entity.getUUID(), entry = new Entry(entity.getUUID()));
      }
      if (!owner.equals(entry.owner)) {
         entry.owner = owner;
         entry.ridden = 0L;
      }
      entry.type = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
      entry.name = entity.hasCustomName() ? entity.getCustomName().getString() : "";
      entry.world = level.dimension();
      entry.at = entity.blockPosition();
      if (ridden) {
         entry.ridden = Math.max(1L, level.getServer().overworld().getGameTime());
      }
      store.setDirty();
      return entry;
   }

   @SubscribeEvent
   public static void onJoin(EntityJoinLevelEvent event) {
      if (!event.getLevel().isClientSide() && owner(event.getEntity()) != null && note(event.getEntity(), false) != null && !event.loadedFromDisk()) {
         ARRIVED.add(event.getEntity());
      }
   }

   @SubscribeEvent
   public static void onLeave(EntityLeaveLevelEvent event) {
      Entity entity = event.getEntity();
      if (!(event.getLevel() instanceof ServerLevel level) || owner(entity) == null) {
         return;
      }
      Entity.RemovalReason why = entity.getRemovalReason();
      if (why == Entity.RemovalReason.KILLED || why == Entity.RemovalReason.DISCARDED) {
         // dead, or put into the dragon mod's binder: out of that it is noted again
         if (store(level.getServer()).mounts.remove(entity.getUUID()) != null) {
            store(level.getServer()).setDirty();
         }
      } else if (why != Entity.RemovalReason.CHANGED_DIMENSION) {
         note(entity, false);
      }
   }

   @SubscribeEvent
   public static void onMount(EntityMountEvent event) {
      if (event.isMounting() && event.getEntityMounting() instanceof ServerPlayer player && player.getUUID().equals(owner(event.getEntityBeingMounted()))) {
         note(event.getEntityBeingMounted(), true);
      }
   }

   @SubscribeEvent
   public static void onEntityTick(EntityTickEvent.Post event) {
      Entity entity = event.getEntity();
      if (entity.level().isClientSide() || owner(entity) == null) {
         return;
      }
      if ((entity.tickCount + entity.getId()) % EVERY == 0) {
         note(entity, false);
      }
      Vec3 now = entity.position(), last = LAST.put(entity, now);
      if (ARRIVED.remove(entity) || last != null && last.distanceToSqr(now) > JUMP * JUMP) {
         settle(entity);
      }
   }

   // ---------------------------------------------------------------- room to stand

   /**
    * A mount that was just teleported (ridden through a waystone, or as a pet beside its owner) and stands in the
    * waystone or a wall is put on the nearest free ground, riders and all. One that has room is left alone.
    */
   static boolean settle(Entity mount) {
      if (!(mount.level() instanceof ServerLevel level) || mount.isPassenger() || !mountable(mount) || level.noCollision(mount, mount.getBoundingBox().deflate(0.05))) {
         return false;
      }
      Vec3 room = room(level, mount, mount.position(), null);
      if (room == null) {
         return false;
      }
      mount.teleportTo(room.x, room.y, room.z);
      LAST.put(mount, room);
      for (Entity rider : mount.getPassengers()) {
         if (rider instanceof ServerPlayer player && mount.getControllingPassenger() == player) {
            player.connection.send(new ClientboundMoveVehiclePacket(mount));
         }
      }
      return true;
   }

   /**
    * The nearest place around here where all of this creature fits: first dry ground in sight, then dry ground under the
    * open sky, then water. Never in lava, over a drop, outside the border or in land that is not loaded.
    *
    * @param keep space that must stay free (the hunter), or null
    */
   static Vec3 room(ServerLevel level, Entity mount, Vec3 around, AABB keep) {
      double width = mount.getBbWidth(), height = mount.getBbHeight();
      Vec3 eye = around.add(0.0, 1.5, 0.0);
      Vec3 open = null, wet = null;
      int feet = Mth.floor(around.y + 0.01);
      for (double far = keep == null ? 1.0 : width / 2.0 + 1.5; far <= REACH; far += 1.0) {
         int steps = Math.min(32, Math.max(8, (int)(far * 3.0)));
         for (int i = 0; i < steps; i++) {
            double angle = Math.PI * 2.0 * i / steps;
            double x = Mth.floor(around.x + Math.cos(angle) * far) + 0.5, z = Mth.floor(around.z + Math.sin(angle) * far) + 0.5;
            for (int k = 0; k <= RISE * 2; k++) {
               double y = feet + ((k & 1) == 0 ? -k / 2 : (k + 1) / 2);
               AABB box = new AABB(x - width / 2.0, y, z - width / 2.0, x + width / 2.0, y + height, z + width / 2.0);
               if (keep != null && box.intersects(keep) || !level.hasChunksAt(Mth.floor(box.minX), Mth.floor(box.minZ), Mth.floor(box.maxX), Mth.floor(box.maxZ))
                  || !level.getWorldBorder().isWithinBounds(box)) {
                  continue;
               }
               boolean ground = stands(level, mount, x, y, z, width / 3.0);
               boolean water = level.getFluidState(BlockPos.containing(x, y, z)).is(FluidTags.WATER);
               if (!ground && !water || (water || !ground) && wet != null || !level.noCollision(mount, box)) {
                  continue;
               }
               boolean lava = BlockPos.betweenClosedStream(box.inflate(0.0, 1.0, 0.0)).anyMatch(p -> level.getFluidState(p).is(FluidTags.LAVA));
               if (lava) {
                  continue;
               }
               Vec3 spot = new Vec3(x, y, z);
               boolean sky = level.canSeeSky(BlockPos.containing(x, y + height, z));
               boolean seen = level.clip(new ClipContext(eye, new Vec3(x, y + Math.min(height, 1.5), z), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, mount))
                  .getType() == HitResult.Type.MISS;
               if (!water && ground && seen) {
                  return spot;
               }
               if (!water && ground && sky && open == null) {
                  open = spot;
               } else if (water && (seen || sky)) {
                  wet = spot;
               }
            }
         }
      }
      return open != null ? open : wet;
   }

   /**
    * Where a called mount lands: right at its hunter (owner, 2026-12-30: "it should teleport directly to the player").
    * Beside them and touching, in front if it can: first on level ground, then on a slope or among leaves; and where there
    * is no such place, on the very spot the hunter stands on. Null in a space too small for it, or high in the air.
    */
   static Vec3 beside(ServerLevel level, Entity mount, ServerPlayer player) {
      double near = (mount.getBbWidth() + player.getBbWidth()) / 2.0 + 0.1;
      double feet = Mth.floor(player.getY() * 2.0 + 0.01) / 2.0;
      for (boolean rough : new boolean[] {false, true}) {
         for (double gap = 0.0; gap <= GAP; gap += 0.5) {
            for (int i = 0; i < 16; i++) {
               // straight ahead first, then further and further round to both sides
               double angle = (player.getYRot() + 90.0F) * Mth.DEG_TO_RAD + Math.PI / 8.0 * ((i & 1) == 0 ? -i / 2 : (i + 1) / 2);
               double cos = Math.cos(angle), sin = Math.sin(angle), out = (near + gap) / Math.max(Math.abs(cos), Math.abs(sin));
               double x = player.getX() + cos * out, z = player.getZ() + sin * out;
               for (int k = 0; k <= STEP * 4.0; k++) {
                  double y = feet + 0.5 * ((k & 1) == 0 ? -k / 2 : (k + 1) / 2);
                  if (lands(level, mount, x, y, z, rough)) {
                     return new Vec3(x, y, z);
                  }
               }
            }
         }
      }
      for (double up = 0.0; up <= STEP; up += 0.5) {
         if (lands(level, mount, player.getX(), feet + up, player.getZ(), true)) {
            return new Vec3(player.getX(), feet + up, player.getZ());
         }
      }
      return null;
   }

   /** Whether all of it fits here with something to stand on. Rough: any ground at all or water will do, and leaves do not hinder it. */
   private static boolean lands(ServerLevel level, Entity mount, double x, double y, double z, boolean rough) {
      AABB box = mount.getDimensions(mount.getPose()).makeBoundingBox(x, y, z).deflate(0.01);
      if (!level.hasChunksAt(Mth.floor(box.minX), Mth.floor(box.minZ), Mth.floor(box.maxX), Mth.floor(box.maxZ)) || !level.getWorldBorder().isWithinBounds(box)) {
         return false;
      }
      boolean ground = rough ? level.getFluidState(BlockPos.containing(x, y, z)).is(FluidTags.WATER) || !open(level, box.move(0.0, -0.6, 0.0), false)
         : stands(level, mount, x, y, z, mount.getBbWidth() / 3.0);
      return ground && (rough ? open(level, box, true) : level.noCollision(mount, box))
         && BlockPos.betweenClosedStream(box.inflate(0.0, 1.0, 0.0)).noneMatch(p -> level.getFluidState(p).is(FluidTags.LAVA));
   }

   private static boolean open(ServerLevel level, AABB box, boolean throughLeaves) {
      VoxelShape body = Shapes.create(box);
      return BlockPos.betweenClosedStream(box.expandTowards(0.0, -0.5, 0.0)).noneMatch(p -> { // a fence reaches into the block above it
         BlockState state = level.getBlockState(p);
         return !(throughLeaves && state.is(BlockTags.LEAVES))
            && Shapes.joinIsNotEmpty(state.getCollisionShape(level, p).move(p.getX(), p.getY(), p.getZ()), body, BooleanOp.AND);
      });
   }

   /** Most of it has ground beneath: the middle and four places round it are asked, so that nothing big perches on a waystone or a wall. */
   private static boolean stands(ServerLevel level, Entity mount, double x, double y, double z, double out) {
      int held = 0;
      for (int i = 0; i < 5; i++) {
         double px = x + (i == 1 ? out : i == 2 ? -out : 0.0), pz = z + (i == 3 ? out : i == 4 ? -out : 0.0);
         held += level.noBlockCollision(mount, new AABB(px - 0.1, y - 0.6, pz - 0.1, px + 0.1, y - 0.01, pz + 0.1)) ? 0 : 1;
      }
      return held >= 3;
   }

   // ---------------------------------------------------------------- the call

   /** This hunter's mounts, the one ridden last first. */
   static List<Entry> of(ServerPlayer player) {
      List<Entry> mine = new ArrayList<>();
      for (Entry e : store(player.server).mounts.values()) {
         if (e.owner.equals(player.getUUID())) {
            mine.add(e);
         }
      }
      mine.sort(Comparator.comparingLong((Entry e) -> -e.ridden));
      return mine;
   }

   /** The one ridden last; if none was ever ridden, the nearest in this dimension; else any. */
   private static Entry favourite(ServerPlayer player, List<Entry> mine) {
      if (mine.get(0).ridden > 0L) {
         return mine.get(0);
      }
      return mine.stream().min(Comparator.comparingDouble(e -> e.world == player.level().dimension() ? e.at.distSqr(player.blockPosition()) : Double.MAX_VALUE)).orElseThrow();
   }

   /** By its number in the list, its name, its kind, or the id behind a click. */
   private static Entry named(List<Entry> mine, String word) {
      for (int i = 0; i < mine.size(); i++) {
         Entry e = mine.get(i);
         if (e.title().getString().equalsIgnoreCase(word) || e.id.toString().equals(word)) {
            return e;
         }
      }
      return word.matches("[0-9]{1,4}") && Integer.parseInt(word) >= 1 && Integer.parseInt(word) <= mine.size() ? mine.get(Integer.parseInt(word) - 1) : null;
   }

   private static Entity loaded(MinecraftServer server, UUID id) {
      for (ServerLevel level : server.getAllLevels()) {
         Entity entity = level.getEntity(id);
         if (entity != null && !entity.isRemoved()) {
            return entity;
         }
      }
      return null;
   }

   /** Gates and the Spire's floors are fought on foot. */
   private static boolean closed(Level level) {
      return level.dimension().location().getNamespace().equals(SoloLeveling.MODID);
   }

   /** @param word which one, or null for the one ridden last */
   static Result call(ServerPlayer player, String word) {
      if (!player.isAlive() || player.isSpectator()) {
         return Result.DEAD;
      }
      if (closed(player.level())) {
         return Result.HERE_NOT;
      }
      List<Entry> mine = of(player);
      if (mine.isEmpty()) {
         return Result.NONE;
      }
      Entry entry = word == null ? favourite(player, mine) : named(mine, word);
      if (entry == null) {
         return Result.UNKNOWN_NAME;
      }
      if (READY.getOrDefault(player.getUUID(), 0) > player.server.getTickCount()) {
         return Result.COOLING;
      }
      Entity mount = loaded(player.server, entry.id);
      if (mount != null) {
         return bring(player, mount);
      }
      ServerLevel level = player.server.getLevel(entry.world);
      if (level == null) {
         return Result.LOST;
      }
      ChunkPos chunk = new ChunkPos(entry.at);
      level.getChunkSource().addRegionTicket(TICKET, chunk, 3, chunk);
      CALLS.put(player.getUUID(), new Call(entry.id, player.server.getTickCount() + PATIENCE));
      return Result.WAITING;
   }

   private static boolean hasPlayer(Entity mount) {
      for (Entity rider : mount.getIndirectPassengers()) {
         if (rider instanceof ServerPlayer) {
            return true;
         }
      }
      return false;
   }

   /** Moves the animal itself to its owner. Everything that could be in the way is asked before anything is touched. */
   static Result bring(ServerPlayer player, Entity mount) {
      if (!mount.isAlive() || mount instanceof Mob mob && mob.isDeadOrDying()) {
         return Result.LOST;
      }
      if (!player.getUUID().equals(owner(mount))) {
         return Result.NOT_YOURS;
      }
      if (player.getRootVehicle() == mount) {
         return Result.RIDING;
      }
      if (hasPlayer(mount)) {
         return Result.TAKEN;
      }
      ServerLevel to = player.serverLevel();
      Vec3 room = beside(to, mount, player);
      if (room == null) {
         return Result.NO_ROOM;
      }
      if (mount.isPassenger()) {
         mount.stopRiding();
      }
      float turn = (float)(Mth.atan2(player.getZ() - room.z, player.getX() - room.x) * Mth.RAD_TO_DEG) - 90.0F;
      Entity came = mount;
      if (mount.level() == to) {
         mount.setDeltaMovement(Vec3.ZERO);
         mount.teleportTo(to, room.x, room.y, room.z, Set.of(), turn, mount.getXRot());
      } else {
         came = mount.changeDimension(new DimensionTransition(to, room, Vec3.ZERO, turn, mount.getXRot(), DimensionTransition.DO_NOTHING));
         if (came == null) {
            return Result.LOST; // another mod forbids it; it is still where it was
         }
      }
      came.fallDistance = 0.0F;
      if (came instanceof Mob mob) {
         mob.getNavigation().stop();
         mob.setTarget(null);
      }
      LAST.put(came, came.position());
      ARRIVED.remove(came);
      note(came, false);
      READY.put(player.getUUID(), player.server.getTickCount() + COOLDOWN * 20);
      return Result.OK;
   }

   @SubscribeEvent
   public static void onServerTick(ServerTickEvent.Post event) {
      if (CALLS.isEmpty()) {
         return;
      }
      MinecraftServer server = event.getServer();
      for (Map.Entry<UUID, Call> one : List.copyOf(CALLS.entrySet())) {
         ServerPlayer player = online(server, one.getKey());
         if (player == null) {
            CALLS.remove(one.getKey());
            continue;
         }
         Result result = answer(player, one.getValue());
         if (result != Result.WAITING) {
            CALLS.remove(one.getKey());
            say(player, one.getValue().mount(), result);
         }
      }
   }

   private static Result answer(ServerPlayer player, Call call) {
      if (!player.isAlive()) {
         return Result.DEAD;
      }
      if (closed(player.level())) {
         return Result.HERE_NOT; // walked into a gate meanwhile
      }
      Entity mount = loaded(player.server, call.mount());
      return mount != null ? bring(player, mount) : player.server.getTickCount() >= call.until() ? Result.LOST : Result.WAITING;
   }

   private static ServerPlayer online(MinecraftServer server, UUID id) {
      for (ServerLevel level : server.getAllLevels()) {
         if (level.getPlayerByUUID(id) instanceof ServerPlayer player) {
            return player;
         }
      }
      return null;
   }

   /** For the checks: no wait before the next call. */
   static void rested(ServerPlayer player) {
      READY.remove(player.getUUID());
   }

   @SubscribeEvent
   public static void onStopped(ServerStoppedEvent event) {
      CALLS.clear();
      READY.clear();
      LAST.clear();
      ARRIVED.clear();
   }

   // ---------------------------------------------------------------- the command

   /** /mount | /mount list | /mount &lt;name or number&gt;, for every hunter. */
   static void commands(RegisterCommandsEvent event) {
      event.getDispatcher().register(Commands.literal("mount")
         .executes(c -> run(c, null))
         .then(Commands.literal("list").executes(Mounts::list))
         .then(Commands.argument("which", StringArgumentType.greedyString())
            .suggests((c, builder) -> SharedSuggestionProvider.suggest(
               c.getSource().getEntity() instanceof ServerPlayer player ? of(player).stream().map(e -> e.title().getString()).distinct().toList() : List.<String>of(), builder))
            .executes(c -> run(c, StringArgumentType.getString(c, "which").trim()))));
   }

   private static int run(CommandContext<CommandSourceStack> c, String word) throws CommandSyntaxException {
      ServerPlayer player = c.getSource().getPlayerOrException();
      List<Entry> mine = of(player);
      Entry entry = mine.isEmpty() ? null : word == null ? favourite(player, mine) : named(mine, word);
      Result result = call(player, word);
      say(player, entry == null ? null : entry.id, result);
      return result == Result.OK || result == Result.WAITING ? 1 : 0;
   }

   private static void say(ServerPlayer player, UUID mount, Result result) {
      Entry entry = mount == null ? null : store(player.server).mounts.get(mount);
      Component title = entry == null ? Component.translatable("command.solo_leveling.mount.it") : entry.title();
      String key = "command.solo_leveling.mount." + result.name().toLowerCase(java.util.Locale.ROOT);
      player.sendSystemMessage(switch (result) {
         case COOLING -> Component.translatable(key, Math.max(1, (READY.getOrDefault(player.getUUID(), 0) - player.server.getTickCount() + 19) / 20));
         case LOST -> Component.translatable(key, title, entry == null ? "?" : place(entry));
         default -> Component.translatable(key, title);
      });
   }

   private static Component place(Entry entry) {
      return Component.translatable("command.solo_leveling.mount.place", entry.at.getX(), entry.at.getY(), entry.at.getZ(), entry.world.location().getPath().replace('_', ' '));
   }

   private static int list(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
      ServerPlayer player = c.getSource().getPlayerOrException();
      List<Entry> mine = of(player);
      player.sendSystemMessage(Component.translatable(mine.isEmpty() ? "command.solo_leveling.mount.none" : "command.solo_leveling.mount.list"));
      for (int i = 0; i < mine.size(); i++) {
         Entry e = mine.get(i);
         player.sendSystemMessage(Component.translatable("command.solo_leveling.mount.line", i + 1, e.title().copy().withStyle(ChatFormatting.AQUA), place(e))
            .withStyle(style -> style.withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/mount " + e.id))));
      }
      return mine.size();
   }
}
