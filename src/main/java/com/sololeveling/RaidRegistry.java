package com.sololeveling;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import it.unimi.dsi.fastutil.longs.LongSet;
import java.io.Reader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * The raid registry: which structures are raids, and what happens at one. The list is
 * {@code data/solo_leveling/raids.json}, generated from the structure catalogue by tools/RaidList.java (a datapack can
 * replace it). A hunter who walks into a listed structure is shown its entrance panel; entering starts the tracker.
 * The structure's own monsters stay and are set to the raid's level. A raid with a boss is cleared when the boss dies;
 * one without, when enough of its monsters have been killed.
 *
 * A raid's lasting state (its level, its kills, a dead boss, when it was cleared) is saved with the world here, not in
 * its monsters, because the land unloads when nobody is near. Only raids with a hunter at them are tracked.
 */
public final class RaidRegistry {
   private static final org.slf4j.Logger LOG = com.mojang.logging.LogUtils.getLogger();
   public static final ResourceLocation FILE = ResourceLocation.fromNamespaceAndPath(SoloLeveling.MODID, "raids.json");
   /** The lowest level a raid of each size grade can have: a boss seat is never below rank A. */
   static final int[] GRADE_FLOOR = {1, 10, 25, 40, 60};
   /** Kills that clear a raid without a boss, by size grade. */
   static final int[] QUOTA = {8, 15, 25, 40, 60};
   /** At most this many monsters alive in a raid; nothing new spawns past it. */
   public static final int MAX_MOBS = 50;
   /** A hunter this far outside the structure is still in the raid. */
   static final int MARGIN = 24;
   /** How long a hunter may stay outside before the raid ends for them. */
   static final int LEAVE_TICKS = 20 * 60;
   /** A cleared raid can be raided again after two real days. */
   static final long REFRESH_MS = 2L * 24L * 60L * 60L * 1000L;
   /** No hit from a raid's ordinary monsters takes more than this share of a hunter's health. Bosses are not held to it. */
   public static final float MAX_HIT_SHARE = 0.6F;
   private static final String TAG = "solo_leveling.raid";

   /** A structure that is a raid. family: 1 to 8 as in {@link Families.Family#at}, 0 for mixed. */
   public record Def(int grade, int family, boolean boss) {
   }

   /** One raid in the world, while a hunter is at it. */
   public static final class Instance {
      public final String key;
      public final ResourceLocation id;
      public final Def def;
      final net.minecraft.resources.ResourceKey<Level> dimension;
      final BoundingBox box;
      final BoundingBox reach;
      final Saved saved;
      final Set<UUID> inside = new HashSet<>();
      final Map<UUID, Long> outsideSince = new HashMap<>();
      int mobs;
      int bossPercent = 100;

      Instance(String key, ResourceLocation id, Def def, net.minecraft.resources.ResourceKey<Level> dimension, BoundingBox box, Saved saved) {
         this.key = key;
         this.id = id;
         this.def = def;
         this.dimension = dimension;
         this.box = box;
         this.reach = box.inflatedBy(MARGIN);
         this.saved = saved;
      }

      public int level() {
         return this.saved.level;
      }

      public boolean cleared() {
         return this.saved.clearedAt != 0L;
      }

      public int kills() {
         return this.saved.kills;
      }

      public int mobs() {
         return this.mobs;
      }

      boolean holds(Entity entity) {
         return entity.level().dimension() == this.dimension && this.reach.isInside(entity.blockPosition());
      }
   }

   /** What is kept of a raid between visits. */
   static final class Saved {
      int level;
      int kills;
      boolean bossDead;
      long clearedAt;
   }

   private static Map<ResourceLocation, Def> defs = Map.of();
   private static final Map<String, Saved> SAVED = new HashMap<>();
   private static final Map<String, Instance> ACTIVE = new HashMap<>();
   private static final Map<UUID, Instance> BY_PLAYER = new HashMap<>();
   private static MinecraftServer server;
   /** The real time, as the refresh sees it. The self-test moves it. */
   static java.util.function.LongSupplier clock = System::currentTimeMillis;

   private RaidRegistry() {
   }

   // ---------------------------------------------------------------- the list

   public static Def def(ResourceLocation id) {
      return defs.get(id);
   }

   public static int listed() {
      return defs.size();
   }

   public static Map<ResourceLocation, Def> all() {
      return defs;
   }

   static void load(JsonObject file) {
      Map<ResourceLocation, Def> next = new HashMap<>();
      for (Map.Entry<String, JsonElement> entry : GsonHelper.getAsJsonObject(file, "raids", new JsonObject()).entrySet()) {
         ResourceLocation id = ResourceLocation.tryParse(entry.getKey());
         if (id == null || !entry.getValue().isJsonObject()) {
            continue;
         }
         JsonObject raid = entry.getValue().getAsJsonObject();
         int family = 0;
         String name = GsonHelper.getAsString(raid, "family", "");
         for (Families.Family f : Families.Family.values()) {
            if (f.id().equals(name)) {
               family = f.ordinal() + 1;
            }
         }
         next.put(id, new Def(Math.clamp(GsonHelper.getAsInt(raid, "grade", 1), 1, Raids.MAX_GRADE), family, GsonHelper.getAsBoolean(raid, "boss", false)));
      }
      defs = next;
   }

   static void onReload(AddReloadListenerEvent event) {
      event.addListener(new SimplePreparableReloadListener<JsonObject>() {
         @Override
         protected JsonObject prepare(ResourceManager manager, ProfilerFiller profiler) {
            try (Reader reader = manager.openAsReader(FILE)) {
               return GsonHelper.parse(reader);
            } catch (Exception e) {
               LOG.error("Could not read {}: no structure is a raid", FILE, e);
               return new JsonObject();
            }
         }

         @Override
         protected void apply(JsonObject file, ResourceManager manager, ProfilerFiller profiler) {
            load(file);
            LOG.info("Raid registry: {} structures are raids", listed());
         }
      });
   }

   // ---------------------------------------------------------------- level and rank

   /**
    * A raid's level: that of the land it stands on, never below its size grade's floor, higher in the other dimensions.
    * Its rank is the hunter rank of that level. {@code land} is 0 where the land has no level.
    */
   public static int raidLevel(int land, int grade, boolean nether, boolean end) {
      int floor = GRADE_FLOOR[Math.clamp(grade, 1, Raids.MAX_GRADE) - 1];
      return Math.clamp(Math.max(land, floor) + (end ? 15 : nether ? 8 : 0), 1, Mobs.MAX_LEVEL);
   }

   public static int quota(int grade) {
      return QUOTA[Math.clamp(grade, 1, Raids.MAX_GRADE) - 1];
   }

   /** A monster's level in a raid: close to the raid's own, a little higher for elites and bosses. roll is 0 to 1. */
   static int mobLevel(int raidLevel, Events.Category category, float roll) {
      int base = raidLevel + (category == Events.Category.BOSS ? 8 : category == Events.Category.ELITE ? 3 : 0);
      return Math.clamp(Math.round(base * (0.9F + 0.2F * roll)), 1, Mobs.MAX_LEVEL);
   }

   // ---------------------------------------------------------------- finding

   /** Makes the raid at this place known, or returns it if it already is. */
   static Instance open(ServerLevel level, ResourceLocation id, Def def, BoundingBox box, ChunkPos start) {
      String key = level.dimension().location() + "|" + id + "|" + start.x + "," + start.z;
      Instance instance = ACTIVE.get(key);
      if (instance != null) {
         return instance;
      }
      Saved saved = SAVED.get(key);
      if (saved == null) {
         saved = new Saved();
         BlockPos centre = box.getCenter();
         boolean end = level.dimension() == Level.END;
         int land = Rings.ENABLED && !end ? Rings.zoneLevel(Rings.distance(level, centre.getX(), centre.getZ())) : 0;
         saved.level = raidLevel(land, def.grade(), level.dimension() == Level.NETHER, end);
         SAVED.put(key, saved);
         dirty();
      }
      instance = new Instance(key, id, def, level.dimension(), box, saved);
      ACTIVE.put(key, instance);
      return instance;
   }

   /** The raid whose structure the hunter stands in: the largest, where structures overlap. Null when there is none. */
   static Instance find(ServerPlayer player) {
      ServerLevel level = player.serverLevel();
      BlockPos pos = player.blockPosition();
      Instance best = null;
      for (Instance instance : ACTIVE.values()) {
         if (instance.dimension == level.dimension() && instance.box.isInside(pos) && (best == null || instance.def.grade() > best.def.grade())) {
            best = instance;
         }
      }
      if (best != null || defs.isEmpty()) {
         return best;
      }
      Registry<Structure> structures = level.registryAccess().registryOrThrow(Registries.STRUCTURE);
      Structure found = null;
      Def foundDef = null;
      ResourceLocation foundId = null;
      for (Map.Entry<Structure, LongSet> entry : level.structureManager().getAllStructuresAt(pos).entrySet()) {
         ResourceLocation id = structures.getKey(entry.getKey());
         Def def = id == null ? null : defs.get(id);
         if (def != null && (foundDef == null || def.grade() > foundDef.grade()) && level.structureManager().getStructureAt(pos, entry.getKey()).isValid()) {
            found = entry.getKey();
            foundDef = def;
            foundId = id;
         }
      }
      if (found == null) {
         return null;
      }
      StructureStart start = level.structureManager().getStructureAt(pos, found);
      return open(level, foundId, foundDef, start.getBoundingBox(), start.getChunkPos());
   }

   /** The tracked raid this creature stands in, or null. */
   static Instance at(Entity entity) {
      for (Instance instance : ACTIVE.values()) {
         if (instance.dimension == entity.level().dimension() && instance.box.isInside(entity.blockPosition())) {
            return instance;
         }
      }
      return null;
   }

   public static Instance of(ServerPlayer player) {
      return BY_PLAYER.get(player.getUUID());
   }

   // ---------------------------------------------------------------- a hunter at a raid

   private static void refresh(Instance instance) {
      if (instance.cleared() && clock.getAsLong() - instance.saved.clearedAt >= REFRESH_MS) {
         instance.saved.clearedAt = 0L;
         instance.saved.kills = 0;
         instance.saved.bossDead = false;
         dirty();
      }
   }

   /** The hunter has walked into the raid's structure: its entrance panel comes up. False while the raid is cleared. */
   static boolean arrive(ServerPlayer player, Instance instance) {
      refresh(instance);
      if (instance.cleared()) {
         return false;
      }
      PlayerData data = Sys.data(player);
      if (Raids.state(data) == Raids.ENTRANCE && BY_PLAYER.get(player.getUUID()) == instance) {
         return true;
      }
      if (!Raids.offer(player, new Raids.Info(instance.id.toString(), Rank.of(instance.level()).ordinal(), instance.def.grade(), instance.def.family(), instance.def.boss()))) {
         return false;
      }
      data.num("raid.registry", 1);
      BY_PLAYER.put(player.getUUID(), instance);
      return true;
   }

   /** Called by {@link Raids#enter}: the hunter is now in the raid they stood at. */
   static void entered(ServerPlayer player) {
      Instance instance = BY_PLAYER.get(player.getUUID());
      if (instance == null) {
         return;
      }
      instance.inside.add(player.getUUID());
      instance.outsideSince.remove(player.getUUID());
      scan(player.serverLevel(), instance);
   }

   /** Whether this hunter is inside a raid now. A party with a member inside is in a shared fight. */
   static boolean inside(UUID id) {
      Instance instance = BY_PLAYER.get(id);
      return instance != null && instance.inside.contains(id);
   }

   /** Whether another member of the hunter's party is already in the raid the hunter stands at: then nobody is asked again. */
   static boolean partyInside(ServerPlayer player, Party.Group group) {
      Instance instance = BY_PLAYER.get(player.getUUID());
      if (instance == null) {
         return false;
      }
      for (UUID id : instance.inside) {
         if (!id.equals(player.getUUID()) && Party.of(id) == group) {
            return true;
         }
      }
      return false;
   }

   /** The raid ends for this hunter without a clear. The raid itself keeps its kills and its boss's fate. */
   static void leave(ServerPlayer player) {
      Instance instance = BY_PLAYER.remove(player.getUUID());
      if (instance != null) {
         instance.inside.remove(player.getUUID());
         instance.outsideSince.remove(player.getUUID());
      }
      if (Raids.state(Sys.data(player)) == Raids.INSIDE) {
         Raids.finish(player, false);
         Sys.overlay(player, net.minecraft.network.chat.Component.translatable("raid.solo_leveling.left"));
      } else {
         Raids.withdraw(player);
      }
      release(instance);
   }

   /** Stops tracking a raid nobody is at. */
   private static void release(Instance instance) {
      if (instance != null && instance.inside.isEmpty() && !BY_PLAYER.containsValue(instance)) {
         ACTIVE.remove(instance.key);
      }
   }

   /** Once a second for every hunter: where they stand decides what the System shows them. */
   static void look(ServerPlayer player) {
      PlayerData data = Sys.data(player);
      int state = Raids.state(data);
      Instance mine = BY_PLAYER.get(player.getUUID());
      if (state == Raids.INSIDE) {
         if (mine == null) {
            // back after a restart or a crash: still standing in the same raid picks it up again
            Instance here = find(player);
            if (here != null && !here.cleared() && here.id.toString().equals(data.extra.getString("raid.id"))) {
               BY_PLAYER.put(player.getUUID(), here);
               here.inside.add(player.getUUID());
            } else if (data.extra.contains("raid.registry")) {
               Raids.finish(player, false);
            }
            return;
         }
         if (mine.holds(player)) {
            mine.outsideSince.remove(player.getUUID());
         } else {
            long now = player.level().getGameTime();
            long since = mine.outsideSince.computeIfAbsent(player.getUUID(), id -> now);
            if (now - since >= LEAVE_TICKS) {
               leave(player);
            }
         }
         return;
      }
      Instance here = find(player);
      if (here != null && arrive(player, here)) {
         return;
      }
      if (mine != null) {
         leave(player);
      }
   }

   // ---------------------------------------------------------------- monsters

   /**
    * Looks over a raid's monsters: sets the ones not yet seen to the raid's level, counts them, reads the boss's
    * health, tells the hunters inside, and ends the raid when it is cleared.
    */
   static void scan(ServerLevel level, Instance instance) {
      BoundingBox b = instance.box;
      int alive = 0;
      float bossHealth = -1.0F;
      for (Mob mob : level.getEntitiesOfClass(Mob.class, new AABB(b.minX(), b.minY(), b.minZ(), b.maxX() + 1.0, b.maxY() + 1.0, b.maxZ() + 1.0), LivingEntity::isAlive)) {
         Events.Category category = Events.category(mob);
         if (category == Events.Category.NONE) {
            continue;
         }
         if (!instance.key.equals(mob.getPersistentData().getString(TAG))) {
            mob.getPersistentData().putString(TAG, instance.key);
            Mobs.setLevel(mob, mobLevel(instance.level(), category, mob.getRandom().nextFloat()));
         }
         alive++;
         if (category == Events.Category.BOSS) {
            bossHealth = Math.max(bossHealth, mob.getHealth() / Math.max(1.0F, mob.getMaxHealth()));
         }
      }
      instance.mobs = alive;
      if (instance.saved.bossDead) {
         instance.bossPercent = 0;
      } else if (bossHealth >= 0.0F) {
         instance.bossPercent = Math.clamp(Math.round(bossHealth * 100.0F), 1, 100);
      }
      for (ServerPlayer player : hunters(level.getServer(), instance)) {
         Raids.progress(player, alive, instance.bossPercent);
      }
      if (done(instance)) {
         clear(level.getServer(), instance);
      }
   }

   /** A boss raid is done when its boss is dead; another when its quota is met, or sooner if nothing is left alive. */
   static boolean done(Instance instance) {
      if (instance.inside.isEmpty()) {
         return false;
      }
      if (instance.def.boss()) {
         return instance.saved.bossDead;
      }
      int quota = quota(instance.def.grade());
      return instance.saved.kills >= quota || instance.mobs == 0 && instance.saved.kills >= Math.max(3, quota / 4);
   }

   private static List<ServerPlayer> hunters(MinecraftServer server, Instance instance) {
      List<ServerPlayer> hunters = new ArrayList<>();
      for (UUID id : instance.inside) {
         ServerPlayer player = Party.lookup.apply(id);
         if (player != null) {
            hunters.add(player);
         }
      }
      return hunters;
   }

   private static void clear(MinecraftServer server, Instance instance) {
      instance.saved.clearedAt = clock.getAsLong();
      dirty();
      for (ServerPlayer player : hunters(server, instance)) {
         BY_PLAYER.remove(player.getUUID());
         Raids.finish(player, true);
         // a hunter who was summoned in goes back to where they stood
         Party.sendBack(player);
      }
      instance.inside.clear();
      instance.outsideSince.clear();
      BY_PLAYER.values().removeIf(other -> other == instance);
      ACTIVE.remove(instance.key);
   }

   /** A hunter killed something: counted for them and for the raid when it happened in the raid they are in. */
   static void onKill(ServerPlayer killer, LivingEntity dead, long xp) {
      Instance instance = BY_PLAYER.get(killer.getUUID());
      if (instance == null || !instance.inside.contains(killer.getUUID()) || !instance.holds(dead)) {
         return;
      }
      instance.saved.kills++;
      instance.mobs = Math.max(0, instance.mobs - 1);
      dirty();
      Raids.kill(killer, xp);
   }

   /** Whether nothing more may spawn in the raid. */
   static boolean full(Instance instance) {
      return instance.mobs >= MAX_MOBS;
   }

   /** The most a raid's ordinary monster may take off a hunter in one hit. */
   public static float cap(float damage, float maxHealth) {
      return Math.min(damage, maxHealth * MAX_HIT_SHARE);
   }

   // ---------------------------------------------------------------- events

   @SubscribeEvent
   public static void onPlayerTick(PlayerTickEvent.Post event) {
      if (event.getEntity() instanceof ServerPlayer player && player.tickCount % 20 == 7 && !(player instanceof net.neoforged.neoforge.common.util.FakePlayer)) {
         look(player);
      }
   }

   @SubscribeEvent
   public static void onServerTick(ServerTickEvent.Post event) {
      MinecraftServer running = event.getServer();
      if (running.getTickCount() % 20 != 13 || ACTIVE.isEmpty()) {
         return;
      }
      for (Instance instance : List.copyOf(ACTIVE.values())) {
         ServerLevel level = running.getLevel(instance.dimension);
         if (level == null || instance.inside.isEmpty() && !BY_PLAYER.containsValue(instance)) {
            ACTIVE.remove(instance.key);
         } else {
            scan(level, instance);
         }
      }
   }

   /** Past the limit nothing new joins a raid. What the land had saved still loads. */
   @SubscribeEvent
   public static void onJoin(EntityJoinLevelEvent event) {
      if (ACTIVE.isEmpty() || event.loadedFromDisk() || event.getLevel().isClientSide() || !(event.getEntity() instanceof Mob mob)
         || Events.category(mob) != Events.Category.MONSTER) {
         return;
      }
      Instance instance = at(mob);
      if (instance != null) {
         if (full(instance)) {
            event.setCanceled(true);
         } else {
            instance.mobs++;
         }
      }
   }

   @SubscribeEvent
   public static void onDeath(LivingDeathEvent event) {
      LivingEntity dead = event.getEntity();
      if (dead.level().isClientSide()) {
         return;
      }
      if (dead instanceof ServerPlayer player) {
         if (BY_PLAYER.containsKey(player.getUUID())) {
            // the third death is to move the hunter's gear to the entrance: that part is not built yet
            Raids.death(player);
         }
         return;
      }
      if (ACTIVE.isEmpty() || Events.category(dead) != Events.Category.BOSS) {
         return;
      }
      Instance instance = at(dead);
      if (instance != null && instance.def.boss()) {
         instance.saved.bossDead = true;
         dirty();
         if (dead.level() instanceof ServerLevel level) {
            scan(level, instance);
         }
      }
   }

   @SubscribeEvent
   public static void onDamage(LivingDamageEvent.Pre event) {
      if (!(event.getEntity() instanceof ServerPlayer player) || !(event.getSource().getEntity() instanceof LivingEntity attacker)) {
         return;
      }
      Instance instance = BY_PLAYER.get(player.getUUID());
      if (instance != null && instance.inside.contains(player.getUUID()) && Events.category(attacker) != Events.Category.BOSS) {
         event.setNewDamage(cap(event.getNewDamage(), player.getMaxHealth()));
      }
   }

   @SubscribeEvent
   public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
      // the hunter's own record stays as it is: coming back inside the raid picks it up again
      Instance instance = BY_PLAYER.remove(event.getEntity().getUUID());
      if (instance != null) {
         instance.inside.remove(event.getEntity().getUUID());
         instance.outsideSince.remove(event.getEntity().getUUID());
         if (Raids.state(Sys.data(event.getEntity())) == Raids.ENTRANCE && event.getEntity() instanceof ServerPlayer player) {
            Raids.withdraw(player);
         }
         release(instance);
      }
   }

   // ---------------------------------------------------------------- saved with the world

   static final class Store extends SavedData {
      static final SavedData.Factory<Store> TYPE = new SavedData.Factory<>(Store::new, (tag, registries) -> {
         read(tag);
         return new Store();
      });

      @Override
      public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
         return write(tag);
      }
   }

   static CompoundTag write(CompoundTag tag) {
      prune();
      ListTag list = new ListTag();
      for (Map.Entry<String, Saved> entry : SAVED.entrySet()) {
         CompoundTag raid = new CompoundTag();
         raid.putString("key", entry.getKey());
         raid.putInt("level", entry.getValue().level);
         raid.putInt("kills", entry.getValue().kills);
         raid.putBoolean("bossDead", entry.getValue().bossDead);
         raid.putLong("clearedAt", entry.getValue().clearedAt);
         list.add(raid);
      }
      tag.put("raids", list);
      return tag;
   }

   static void read(CompoundTag tag) {
      reset();
      ListTag list = tag.getList("raids", 10);
      for (int i = 0; i < list.size(); i++) {
         CompoundTag raid = list.getCompound(i);
         Saved saved = new Saved();
         saved.level = Math.max(1, raid.getInt("level"));
         saved.kills = raid.getInt("kills");
         saved.bossDead = raid.getBoolean("bossDead");
         saved.clearedAt = raid.getLong("clearedAt");
         SAVED.put(raid.getString("key"), saved);
      }
   }

   private static void dirty() {
      if (server != null) {
         server.overworld().getDataStorage().computeIfAbsent(Store.TYPE, "solo_leveling_raids").setDirty();
      }
   }

   /** Forgets everything in memory. Between worlds, and in the self-test. */
   static void reset() {
      SAVED.clear();
      ACTIVE.clear();
      BY_PLAYER.clear();
   }

   /** How many raids the world remembers. */
   static int remembered() {
      return SAVED.size();
   }

   @SubscribeEvent
   public static void onStarted(ServerStartedEvent event) {
      reset();
      server = event.getServer();
      server.overworld().getDataStorage().computeIfAbsent(Store.TYPE, "solo_leveling_raids");
   }

   @SubscribeEvent
   public static void onStopped(ServerStoppedEvent event) {
      reset();
      server = null;
   }

   /** Drops raids nobody has cleared or touched, so the file does not grow with every structure a hunter walks through. */
   static void prune() {
      for (Iterator<Map.Entry<String, Saved>> it = SAVED.entrySet().iterator(); it.hasNext();) {
         Map.Entry<String, Saved> entry = it.next();
         if (entry.getValue().kills == 0 && entry.getValue().clearedAt == 0L && !entry.getValue().bossDead && !ACTIVE.containsKey(entry.getKey())) {
            it.remove();
         }
      }
   }
}
