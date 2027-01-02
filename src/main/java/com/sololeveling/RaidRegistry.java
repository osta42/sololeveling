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
   /** Items a hunter dropped dying in a raid carry their owner's id under this key. */
   /** Whether a raid counts this creature as its own. */
   static boolean owns(Mob mob) {
      return mob.getPersistentData().contains(TAG);
   }

   static final String CORPSE_TAG = "solo_leveling.corpse";
   /** The Corpse mod's corpse, found by name so that no compile dependency is needed. */
   static final ResourceLocation CORPSE = ResourceLocation.fromNamespaceAndPath("corpse", "corpse");
   /** If nobody tries a raid again within a real day, every corpse goes to the entrance and the boss heals. */
   static final long DAY_MS = 24L * 60L * 60L * 1000L;
   /** A hunter back within this long after leaving the game inside a raid has crashed, not logged out: nothing is lost. */
   static final long GRACE_MS = 5L * 60L * 1000L;
   /** The table of bosses that are summoned (altars): structure to the creatures whose death clears it. */
   public static final ResourceLocation BOSS_FILE = ResourceLocation.fromNamespaceAndPath(SoloLeveling.MODID, "raid_bosses.json");
   /**
    * Distance banding: the lowest land level (Rings) at which a raid of each size grade may generate in the overworld.
    * Claude's placeholders, not chosen by the owner.
    */
   static final int[] BAND_LEVEL = {1, 1, 10, 25, 40};

   /**
    * A structure that is a raid. family: 1 to 8 as in {@link Families.Family#at}, 0 for mixed. bosses: the creatures whose
    * death clears it (from the catalogue and the table of summoned bosses); empty means any creature tagged as a boss.
    */
   public record Def(int grade, int family, boolean boss, Set<ResourceLocation> bosses) {
      public Def(int grade, int family, boolean boss) {
         this(grade, family, boss, Set.of());
      }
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
      final ChunkPos start;
      int mobs;
      int bossPercent = 100;
      /** Real time of the last one-day sweep, so that it runs at most once a minute. */
      long swept;

      Instance(String key, ResourceLocation id, Def def, net.minecraft.resources.ResourceKey<Level> dimension, BoundingBox box, ChunkPos start, Saved saved) {
         this.key = key;
         this.id = id;
         this.def = def;
         this.dimension = dimension;
         this.start = start;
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

      /** Whether this creature's death clears the raid. */
      public boolean isBoss(Entity entity) {
         if (!this.def.boss() || !(entity instanceof LivingEntity living)) {
            return false;
         }
         return this.def.bosses().isEmpty() ? Events.category(living) == Events.Category.BOSS
            : this.def.bosses().contains(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()));
      }

      /** Real time at which a cleared raid comes back: two days after it was cleared or after the last hunter stood in it, whichever is later. */
      public long backAt() {
         return Math.max(this.saved.clearedAt, this.saved.seenAt) + REFRESH_MS;
      }

      public BlockPos entrance() {
         return this.saved.entrance;
      }

      public int deaths(UUID hunter) {
         return this.saved.deaths.getOrDefault(hunter, 0);
      }
   }

   /** What is kept of a raid between visits. */
   static final class Saved {
      int level;
      int kills;
      boolean bossDead;
      long clearedAt;
      /** Real time a hunter last stood in the raid after it was cleared. */
      long seenAt;
      /** Real time a hunter last went in or was inside: the one-day rule counts from it. 0 when nobody has tried. */
      long lastTry;
      /** Where hunters went in; corpses are brought here. Null until someone has entered. */
      BlockPos entrance;
      /** The structure's bounds, so that cleared raids can be found by place (their spawners are paused). */
      BoundingBox box;
      /** The dimension, for the same. */
      String dimension = "";
      /** Deaths per hunter since their corpses were last moved out. */
      final Map<UUID, Integer> deaths = new HashMap<>();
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
         Set<ResourceLocation> bosses = ids(GsonHelper.getAsJsonArray(raid, "bosses", new com.google.gson.JsonArray()));
         next.put(id, new Def(Math.clamp(GsonHelper.getAsInt(raid, "grade", 1), 1, Raids.MAX_GRADE), family, GsonHelper.getAsBoolean(raid, "boss", false) || !bosses.isEmpty(),
            bosses));
      }
      defs = next;
   }

   private static Set<ResourceLocation> ids(com.google.gson.JsonArray array) {
      Set<ResourceLocation> ids = new HashSet<>();
      for (JsonElement element : array) {
         ResourceLocation id = element.isJsonPrimitive() ? ResourceLocation.tryParse(element.getAsString()) : null;
         if (id != null) {
            ids.add(id);
         }
      }
      return Set.copyOf(ids);
   }

   /**
    * The table of summoned bosses (raid_bosses.json): a raid whose boss comes from an altar is a boss raid, and the
    * summoned creature is one whose death clears it. Structures not in the raid list are ignored.
    */
   static void loadBosses(JsonObject file) {
      Map<ResourceLocation, Def> next = new HashMap<>(defs);
      for (Map.Entry<String, JsonElement> entry : GsonHelper.getAsJsonObject(file, "summoned", new JsonObject()).entrySet()) {
         ResourceLocation id = ResourceLocation.tryParse(entry.getKey());
         Def def = id == null ? null : next.get(id);
         if (def == null || !entry.getValue().isJsonArray()) {
            continue;
         }
         Set<ResourceLocation> bosses = new HashSet<>(def.bosses());
         bosses.addAll(ids(entry.getValue().getAsJsonArray()));
         next.put(id, new Def(def.grade(), def.family(), true, Set.copyOf(bosses)));
      }
      defs = next;
   }

   static void onReload(AddReloadListenerEvent event) {
      event.addListener(new SimplePreparableReloadListener<JsonObject>() {
         @Override
         protected JsonObject prepare(ResourceManager manager, ProfilerFiller profiler) {
            JsonObject both = new JsonObject();
            try (Reader reader = manager.openAsReader(FILE)) {
               both.add("raids", GsonHelper.parse(reader));
            } catch (Exception e) {
               LOG.error("Could not read {}: no structure is a raid", FILE, e);
            }
            try (Reader reader = manager.openAsReader(BOSS_FILE)) {
               both.add("bosses", GsonHelper.parse(reader));
            } catch (Exception e) {
               LOG.warn("Could not read {}: no summoned bosses", BOSS_FILE, e);
            }
            return both;
         }

         @Override
         protected void apply(JsonObject file, ResourceManager manager, ProfilerFiller profiler) {
            load(GsonHelper.getAsJsonObject(file, "raids", new JsonObject()));
            loadBosses(GsonHelper.getAsJsonObject(file, "bosses", new JsonObject()));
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

   // ---------------------------------------------------------------- distance banding

   /** Whether a raid of this size grade may stand on land of this level. */
   public static boolean bandAllows(int grade, int landLevel) {
      return landLevel >= BAND_LEVEL[Math.clamp(grade, 1, Raids.MAX_GRADE) - 1];
   }

   /**
    * Hollow Crown's structure hook asks this before a structure starts in an overworld chunk: true refuses it. Only
    * listed raids are banded; strongholds never are, so that the End stays findable. The land's level is read through
    * {@link Rings}, so a change to how levels fall with distance moves the bands with it.
    */
   public static boolean refuse(ResourceLocation structure, ChunkPos chunk) {
      Def def = defs.get(structure);
      if (def == null || !Rings.ENABLED || structure.getPath().contains("stronghold")) {
         return false;
      }
      double x = chunk.getMiddleBlockX();
      double z = chunk.getMiddleBlockZ();
      return !bandAllows(def.grade(), Rings.zoneLevel(Math.sqrt(x * x + z * z)));
   }

   /** Hands {@link #refuse} to Hollow Crown, if it is installed. Neither mod needs the other to compile. */
   static void hookBanding() {
      try {
         Class.forName("com.hollowcrown.HollowCrown").getField("structureBand")
            .set(null, (java.util.function.BiPredicate<ResourceLocation, ChunkPos>)RaidRegistry::refuse);
         LOG.info("Raid registry: distance banding hooked into Hollow Crown");
      } catch (ReflectiveOperationException | LinkageError e) {
         LOG.info("Raid registry: Hollow Crown is not installed, so raids are not banded by distance");
      }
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
      if (saved.box == null) {
         saved.box = box;
         saved.dimension = level.dimension().location().toString();
      }
      instance = new Instance(key, id, def, level.dimension(), box, start, saved);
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

   /**
    * A cleared raid whose two days are up comes back: the structure is placed again over itself (its monsters, boss or
    * altar, spawners and chests return), and its record starts afresh. Returns true when it did.
    */
   static boolean refresh(ServerLevel level, Instance instance) {
      if (!instance.cleared() || clock.getAsLong() < instance.backAt()) {
         return false;
      }
      rebuild(level, instance);
      Saved saved = instance.saved;
      saved.clearedAt = 0L;
      saved.seenAt = 0L;
      saved.kills = 0;
      saved.bossDead = false;
      saved.lastTry = 0L;
      saved.deaths.clear();
      instance.bossPercent = 100;
      dirty();
      return true;
   }

   /** Whole hours, at least one, until a cleared raid comes back. */
   static int hoursLeft(Instance instance, long now) {
      return (int)Math.max(1L, (instance.backAt() - now + 3_599_999L) / 3_600_000L);
   }

   static Raids.Info info(Instance instance) {
      return new Raids.Info(instance.id.toString(), Rank.of(instance.level()).ordinal(), instance.def.grade(), instance.def.family(), instance.def.boss());
   }

   /**
    * The hunter has walked into the raid's structure: its entrance panel comes up. A cleared raid shows when it comes
    * back instead of the way in. False only while the hunter is inside another raid.
    */
   static boolean arrive(ServerPlayer player, Instance instance) {
      ServerLevel level = player.serverLevel();
      refresh(level, instance);
      long now = clock.getAsLong();
      int back = 0;
      if (instance.cleared()) {
         instance.saved.seenAt = now;
         dirty();
         back = hoursLeft(instance, now);
      } else {
         overdue(level, instance, now);
      }
      boolean first = BY_PLAYER.get(player.getUUID()) != instance || Raids.state(Sys.data(player)) != Raids.ENTRANCE;
      if (!Raids.offer(player, info(instance), back)) {
         return false;
      }
      Sys.data(player).num("raid.registry", 1);
      BY_PLAYER.put(player.getUUID(), instance);
      if (first) {
         mark(player, instance);
      }
      if (first && back > 0) {
         Sys.overlay(player, net.minecraft.network.chat.Component.translatable("raid.solo_leveling.cleared.back", back).withColor(0xFFD27A));
      }
      return true;
   }

   /** How many raids a hunter's data remembers having put in chat (owner's form, 2026-12-18: a chat waypoint per raid). */
   static final int MARKS_KEPT = 64;

   /**
    * Where the raid is for the map: its entrance once someone has gone in, else where this hunter came upon it. Kept in
    * the hunter's data for the entrance panel's map button, and put in chat (with Xaero's waypoint click, on the client)
    * the first time this hunter finds this raid. Returns true when the chat line was sent now.
    */
   static boolean mark(ServerPlayer player, Instance instance) {
      BlockPos at = instance.saved.entrance != null ? instance.saved.entrance : player.blockPosition();
      PlayerData data = Sys.data(player);
      String dimension = instance.dimension.location().toString();
      data.num("raid.mark.x", at.getX());
      data.num("raid.mark.y", at.getY());
      data.num("raid.mark.z", at.getZ());
      data.extra.putString("raid.mark.dim", dimension);
      int hash = instance.key.hashCode();
      int[] seen = data.extra.getIntArray("raid.marked");
      for (int known : seen) {
         if (known == hash) {
            player.syncData(SoloLeveling.DATA);
            return false;
         }
      }
      int keep = Math.min(seen.length, MARKS_KEPT - 1);
      int[] now = new int[keep + 1];
      now[0] = hash;
      System.arraycopy(seen, 0, now, 1, keep);
      data.extra.putIntArray("raid.marked", now);
      player.syncData(SoloLeveling.DATA);
      net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(player,
         new Net.Mark(instance.id.toString(), dimension, at.getX(), at.getY(), at.getZ(), Rank.of(instance.level()).ordinal()));
      return true;
   }

   /** Called by {@link Raids#enter}: the hunter is now in the raid they stood at. The first to go in marks the entrance. */
   static void entered(ServerPlayer player) {
      Instance instance = BY_PLAYER.get(player.getUUID());
      if (instance == null) {
         return;
      }
      instance.inside.add(player.getUUID());
      instance.outsideSince.remove(player.getUUID());
      if (instance.saved.entrance == null) {
         instance.saved.entrance = player.blockPosition();
      }
      instance.saved.lastTry = clock.getAsLong();
      dirty();
      PlayerData data = Sys.data(player);
      data.extra.putString("raid.key", instance.key);
      data.num("raid.deaths", instance.deaths(player.getUUID()));
      scan(player.serverLevel(), instance);
   }

   // ---------------------------------------------------------------- corpses, the one-day rule, the refresh

   private static AABB area(BoundingBox b) {
      return new AABB(b.minX(), b.minY(), b.minZ(), b.maxX() + 1.0, b.maxY() + 1.0, b.maxZ() + 1.0);
   }

   private static ServerLevel levelOf(MinecraftServer server, Saved saved) {
      ResourceLocation dimension = ResourceLocation.tryParse(saved.dimension);
      return server == null || dimension == null ? null : server.getLevel(net.minecraft.resources.ResourceKey.create(Registries.DIMENSION, dimension));
   }

   private static java.lang.reflect.Method corpseOwner;

   /** Whose corpse this is, read from the Corpse mod by reflection; null when it cannot be read. */
   static UUID corpseOwner(Entity corpse) {
      try {
         if (corpseOwner == null || !corpseOwner.getDeclaringClass().isInstance(corpse)) {
            corpseOwner = corpse.getClass().getMethod("getCorpseUUID");
         }
         return corpseOwner.invoke(corpse) instanceof java.util.Optional<?> owner && owner.orElse(null) instanceof UUID id ? id : null;
      } catch (ReflectiveOperationException | RuntimeException e) {
         return null;
      }
   }

   /** A corpse or a dropped item that belongs to this hunter (any hunter when owner is null). */
   static boolean belongs(Entity entity, UUID owner) {
      if (entity instanceof net.minecraft.world.entity.item.ItemEntity item) {
         CompoundTag tag = item.getPersistentData();
         return tag.hasUUID(CORPSE_TAG) && (owner == null || owner.equals(tag.getUUID(CORPSE_TAG)));
      }
      if (!CORPSE.equals(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()))) {
         return false;
      }
      return owner == null || owner.equals(corpseOwner(entity));
   }

   /** What a hunter drops dying in a raid stays until it is picked up, and only its owner can pick it up. */
   static void mark(net.minecraft.world.entity.item.ItemEntity item, UUID owner) {
      item.setUnlimitedLifetime();
      item.setTarget(owner);
      item.getPersistentData().putUUID(CORPSE_TAG, owner);
   }

   /** Moves this hunter's corpses and dropped gear (everyone's when owner is null) in a raid to its entrance. Returns how many. */
   static int gather(ServerLevel level, Saved saved, UUID owner) {
      if (level == null || saved.entrance == null || saved.box == null) {
         return 0;
      }
      BlockPos to = saved.entrance;
      int moved = 0;
      for (Entity entity : level.getEntities((Entity)null, area(saved.box.inflatedBy(MARGIN)), e -> e.isAlive() && belongs(e, owner))) {
         entity.teleportTo(to.getX() + 0.5, to.getY() + 0.1, to.getZ() + 0.5);
         entity.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);
         moved++;
      }
      return moved;
   }

   /**
    * Nobody has tried the raid for a real day: every corpse goes to the entrance, the death counts start again and the
    * boss heals fully. Runs when a hunter stands at the raid, at most once a minute, because only then is its land loaded.
    */
   static boolean overdue(ServerLevel level, Instance instance, long now) {
      Saved saved = instance.saved;
      if (saved.lastTry == 0L || now - saved.lastTry < DAY_MS || !instance.inside.isEmpty() || now - instance.swept < 60_000L) {
         return false;
      }
      instance.swept = now;
      gather(level, saved, null);
      saved.deaths.clear();
      for (Mob mob : level.getEntitiesOfClass(Mob.class, area(instance.box), m -> m.isAlive() && instance.isBoss(m))) {
         mob.setHealth(mob.getMaxHealth());
      }
      instance.bossPercent = 100;
      dirty();
      return true;
   }

   /** Hunters whose third death has just happened: their corpses are moved next tick, once the Corpse mod has made them. */
   private static final Map<UUID, String> CARRY = new HashMap<>();

   /** A hunter died inside a raid. True on the third death, which sends their corpses and gear to the entrance. */
   static boolean died(ServerPlayer player, Instance instance) {
      Raids.death(player);
      UUID id = player.getUUID();
      int count = instance.saved.deaths.merge(id, 1, Integer::sum);
      boolean third = count >= Raids.MAX_DEATHS;
      if (third) {
         instance.saved.deaths.put(id, 0);
         CARRY.put(id, instance.key);
      }
      Sys.data(player).num("raid.deaths", third ? 0 : count);
      player.syncData(SoloLeveling.DATA);
      dirty();
      return third;
   }

   static void carry(MinecraftServer running) {
      for (Map.Entry<UUID, String> entry : Map.copyOf(CARRY).entrySet()) {
         Saved saved = SAVED.get(entry.getValue());
         int moved = saved == null ? 0 : gather(levelOf(running, saved), saved, entry.getKey());
         ServerPlayer player = running == null ? null : running.getPlayerList().getPlayer(entry.getKey());
         if (player != null && moved > 0) {
            player.sendSystemMessage(net.minecraft.network.chat.Component.translatable("raid.solo_leveling.carried").withColor(0xFFD27A));
         }
      }
      CARRY.clear();
   }

   /**
    * Places the raid's structure again over itself, chunk by chunk, as world generation did: blocks, spawners, altars,
    * chests (with fresh loot tables; Lootr turns them into its own chests the way it does after generation) and the
    * creatures its pieces hold. The raid's leftover monsters go first, and looted vanilla chests are taken away, so that
    * pieces which only place a chest where there is none put a full one back. Returns the chunks rebuilt.
    */
   static int rebuild(ServerLevel level, Instance instance) {
      BoundingBox b = instance.box;
      for (Mob mob : level.getEntitiesOfClass(Mob.class, area(b), m -> instance.key.equals(m.getPersistentData().getString(TAG)))) {
         mob.discard();
      }
      Structure structure = level.registryAccess().registryOrThrow(Registries.STRUCTURE).get(instance.id);
      StructureStart start = structure == null ? null : level.getChunk(instance.start.x, instance.start.z).getStartForStructure(structure);
      if (start == null || !start.isValid()) {
         return 0;
      }
      List<BlockPos> looted = new ArrayList<>();
      for (int cx = b.minX() >> 4; cx <= b.maxX() >> 4; cx++) {
         for (int cz = b.minZ() >> 4; cz <= b.maxZ() >> 4; cz++) {
            for (net.minecraft.world.level.block.entity.BlockEntity entity : level.getChunk(cx, cz).getBlockEntities().values()) {
               if (b.isInside(entity.getBlockPos()) && entity instanceof net.minecraft.world.level.block.entity.ChestBlockEntity chest
                  && entity.getBlockState().is(net.minecraft.world.level.block.Blocks.CHEST) && chest.getLootTable() == null && chest.isEmpty()) {
                  looted.add(entity.getBlockPos());
               }
            }
         }
      }
      for (BlockPos pos : looted) {
         level.setBlock(pos, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2);
      }
      var generator = level.getChunkSource().getGenerator();
      var random = net.minecraft.util.RandomSource.create(level.getSeed() ^ clock.getAsLong() ^ instance.key.hashCode());
      int chunks = 0;
      for (int cx = b.minX() >> 4; cx <= b.maxX() >> 4; cx++) {
         for (int cz = b.minZ() >> 4; cz <= b.maxZ() >> 4; cz++) {
            ChunkPos pos = new ChunkPos(cx, cz);
            BoundingBox column = new BoundingBox(pos.getMinBlockX(), level.getMinBuildHeight(), pos.getMinBlockZ(), pos.getMaxBlockX(), level.getMaxBuildHeight() - 1,
               pos.getMaxBlockZ());
            try {
               level.getChunk(cx, cz);
               start.placeInChunk(level, level.structureManager(), generator, random, column, pos);
               chunks++;
            } catch (RuntimeException e) {
               LOG.warn("Raid refresh: {} could not be placed again in chunk {}", instance.id, pos, e);
            }
         }
      }
      // a hunter caught in the new walls is set at the entrance
      for (ServerPlayer player : java.util.List.copyOf(level.players())) {
         if (instance.reach.isInside(player.blockPosition()) && !level.noCollision(player) && instance.saved.entrance != null) {
            BlockPos to = instance.saved.entrance;
            player.teleportTo(to.getX() + 0.5, to.getY() + 0.1, to.getZ() + 0.5);
         }
      }
      LOG.info("Raid refresh: {} placed again ({} chunks, {} looted chests replaced)", instance.id, chunks, looted.size());
      return chunks;
   }

   /** Whether a spawner here stands in a cleared raid: it waits for the refresh. */
   static boolean paused(Level level, BlockPos pos) {
      String dimension = level.dimension().location().toString();
      for (Saved saved : SAVED.values()) {
         if (saved.clearedAt != 0L && saved.box != null && saved.dimension.equals(dimension) && saved.box.inflatedBy(4).isInside(pos)) {
            return true;
         }
      }
      return false;
   }

   // ---------------------------------------------------------------- leaving the game inside a raid

   /**
    * Back in the game after leaving it inside a raid. Back within five minutes is a crash: nothing is lost and the raid
    * picks the hunter up again. Later is a logout: the hunter is set at the entrance with the loot they picked up but
    * without the XP and skill progress the raid gave them, and the run ends unfinished. True when the penalty was paid.
    */
   static boolean returned(ServerPlayer player) {
      PlayerData data = Sys.data(player);
      if (Raids.state(data) != Raids.INSIDE || !data.extra.contains("raid.logout")) {
         return false;
      }
      long away = clock.getAsLong() - data.extra.getLong("raid.logout");
      data.extra.remove("raid.logout");
      if (away < GRACE_MS) {
         return false;
      }
      Saved saved = SAVED.get(data.extra.getString("raid.key"));
      Raids.forfeit(player);
      ServerLevel level = saved == null ? null : levelOf(player.getServer(), saved);
      if (level != null && saved.entrance != null) {
         player.teleportTo(level, saved.entrance.getX() + 0.5, saved.entrance.getY() + 0.1, saved.entrance.getZ() + 0.5, java.util.Set.of(), player.getYRot(),
            player.getXRot());
      }
      player.sendSystemMessage(net.minecraft.network.chat.Component.translatable("raid.solo_leveling.logout").withColor(0xFF6B6B));
      return true;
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
         boolean boss = instance.isBoss(mob);
         if (!instance.key.equals(mob.getPersistentData().getString(TAG))) {
            mob.getPersistentData().putString(TAG, instance.key);
            Mobs.setLevel(mob, mobLevel(instance.level(), boss ? Events.Category.BOSS : category, mob.getRandom().nextFloat()));
         }
         alive++;
         if (boss || !instance.def.boss() && category == Events.Category.BOSS) {
            bossHealth = Math.max(bossHealth, mob.getHealth() / Math.max(1.0F, mob.getMaxHealth()));
         }
      }
      instance.mobs = alive;
      if (!instance.inside.isEmpty()) {
         instance.saved.lastTry = clock.getAsLong();
      }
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

   /** Testing (`/system raid <player> find <structure>`): puts the hunter in the middle of the nearest structure of this kind. */
   static boolean travel(ServerPlayer player, ResourceLocation id) {
      ServerLevel level = player.serverLevel();
      var holder = level.registryAccess().registryOrThrow(Registries.STRUCTURE).getHolder(net.minecraft.resources.ResourceKey.create(Registries.STRUCTURE, id));
      if (holder.isEmpty()) {
         return false;
      }
      var found = level.getChunkSource().getGenerator().findNearestMapStructure(level, net.minecraft.core.HolderSet.direct(holder.get()), player.blockPosition(), 100, false);
      if (found == null) {
         return false;
      }
      ChunkPos chunk = new ChunkPos(found.getFirst());
      StructureStart start = level.structureManager().getStartForStructure(net.minecraft.core.SectionPos.of(chunk, 0), holder.get().value(),
         level.getChunk(chunk.x, chunk.z, net.minecraft.world.level.chunk.status.ChunkStatus.STRUCTURE_STARTS));
      if (start == null || !start.isValid()) {
         return false;
      }
      BlockPos to = start.getBoundingBox().getCenter();
      // the first piece is where the builder began: a room or a corridor, so there is air to stand in
      if (!start.getPieces().isEmpty()) {
         to = start.getPieces().get(0).getBoundingBox().getCenter();
      }
      player.teleportTo(level, to.getX() + 0.5, to.getY(), to.getZ() + 0.5, java.util.Set.of(), player.getYRot(), player.getXRot());
      LOG.info("Raid test: {} taken to {} at {} (box {})", player.getGameProfile().getName(), id, to.toShortString(), start.getBoundingBox());
      return true;
   }

   /** Testing (`/system raid <player> near`): into the nearest listed dungeon that already stands in the loaded land round the hunter. */
   static boolean travelNear(ServerPlayer player) {
      ServerLevel level = player.serverLevel();
      Registry<Structure> structures = level.registryAccess().registryOrThrow(Registries.STRUCTURE);
      ChunkPos here = player.chunkPosition();
      StructureStart best = null;
      ResourceLocation bestId = null;
      double bestDistance = Double.MAX_VALUE;
      java.util.Set<String> kinds = new java.util.TreeSet<>();
      int seen = 0;
      // ring by ring, reading only where structures start (no land is built for it); stops at the first ring with a dungeon
      for (int r = 0; r <= 28 && best == null; r++) {
       for (int dx = -r; dx <= r; dx++) {
         for (int dz = -r; dz <= r; dz++) {
            if (Math.max(Math.abs(dx), Math.abs(dz)) != r) {
               continue;
            }
            var chunk = level.getChunk(here.x + dx, here.z + dz, net.minecraft.world.level.chunk.status.ChunkStatus.STRUCTURE_STARTS);
            for (Map.Entry<Structure, StructureStart> entry : chunk.getAllStarts().entrySet()) {
               ResourceLocation id = structures.getKey(entry.getKey());
               seen++;
               kinds.add(String.valueOf(id));
               if (id == null || !defs.containsKey(id) || !entry.getValue().isValid() || defs.get(id).boss()) {
                  continue;
               }
               double d = dx * dx + dz * dz;
               if (d < bestDistance) {
                  bestDistance = d;
                  best = entry.getValue();
                  bestId = id;
               }
            }
         }
      }
      }
      if (best == null) {
         LOG.info("Raid test: no listed dungeon within 28 chunks of {} ({} structure starts seen: {})", player.blockPosition().toShortString(), seen, kinds);
         return false;
      }
      BlockPos to = best.getPieces().isEmpty() ? best.getBoundingBox().getCenter() : best.getPieces().get(0).getBoundingBox().getCenter();
      player.teleportTo(level, to.getX() + 0.5, to.getY(), to.getZ() + 0.5, java.util.Set.of(), player.getYRot(), player.getXRot());
      LOG.info("Raid test: {} taken to {} at {} (box {}, grade {})", player.getGameProfile().getName(), bestId, to.toShortString(), best.getBoundingBox(), defs.get(bestId).grade());
      return true;
   }

   /** Testing (`/system raid <player> status`): where this hunter's raid stands, in the log. */
   static boolean status(ServerPlayer player) {
      PlayerData data = Sys.data(player);
      Instance mine = BY_PLAYER.get(player.getUUID());
      LOG.info("Raid test: {} state {} id {} | hunter kills {} mobs {} xp {} cleared so far {} | instance {}", player.getGameProfile().getName(), Raids.state(data),
         data.extra.getString("raid.id"), data.num("raid.kills"), data.num("raid.mobs"), data.extra.getLong("raid.xp"), data.num("raid.cleared"),
         mine == null ? "none" : mine.id + " level " + mine.level() + " kills " + mine.saved.kills + "/" + quota(mine.def.grade()) + " alive " + mine.mobs + " inside " + mine.inside.size());
      return true;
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
      if (!CARRY.isEmpty()) {
         carry(running);
      }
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
      // a summoned boss is never turned away by the monster limit
      if (instance != null && !instance.isBoss(mob)) {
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
         Instance instance = BY_PLAYER.get(player.getUUID());
         if (instance != null && instance.inside.contains(player.getUUID())) {
            died(player, instance);
         }
         return;
      }
      if (ACTIVE.isEmpty()) {
         return;
      }
      Instance instance = at(dead);
      if (instance != null && instance.isBoss(dead)) {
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
      if (instance != null && instance.inside.contains(player.getUUID()) && Events.category(attacker) != Events.Category.BOSS && !instance.isBoss(attacker)) {
         event.setNewDamage(cap(event.getNewDamage(), player.getMaxHealth()));
      }
   }

   /** Gear a hunter drops dying in a raid waits for them. Runs last, so that the Corpse mod, when installed, takes the drops first. */
   @SubscribeEvent(priority = net.neoforged.bus.api.EventPriority.LOWEST)
   public static void onDrops(net.neoforged.neoforge.event.entity.living.LivingDropsEvent event) {
      if (!(event.getEntity() instanceof ServerPlayer player)) {
         return;
      }
      Instance instance = BY_PLAYER.get(player.getUUID());
      if (instance != null && instance.inside.contains(player.getUUID())) {
         for (net.minecraft.world.entity.item.ItemEntity item : event.getDrops()) {
            mark(item, player.getUUID());
         }
      }
   }

   /** Spawners in a cleared raid wait for its refresh. */
   @SubscribeEvent
   public static void onSpawnCheck(net.neoforged.neoforge.event.entity.living.MobSpawnEvent.PositionCheck event) {
      var type = event.getSpawnType();
      if (SAVED.isEmpty() || event.getSpawner() == null && type != net.minecraft.world.entity.MobSpawnType.SPAWNER
         && type != net.minecraft.world.entity.MobSpawnType.TRIAL_SPAWNER) {
         return;
      }
      if (paused(event.getLevel().getLevel(), BlockPos.containing(event.getX(), event.getY(), event.getZ()))) {
         event.setResult(net.neoforged.neoforge.event.entity.living.MobSpawnEvent.PositionCheck.Result.FAIL);
      }
   }

   @SubscribeEvent
   public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
      if (event.getEntity() instanceof ServerPlayer player && !(player instanceof net.neoforged.neoforge.common.util.FakePlayer)) {
         returned(player);
      }
   }

   @SubscribeEvent
   public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
      // the hunter's own record stays as it is: back within five minutes, standing in the raid picks it up again (a crash);
      // later, the logout penalty is paid on the way back in (see returned)
      if (Raids.state(Sys.data(event.getEntity())) == Raids.INSIDE) {
         Sys.data(event.getEntity()).extra.putLong("raid.logout", clock.getAsLong());
      }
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
         Saved saved = entry.getValue();
         raid.putLong("seenAt", saved.seenAt);
         raid.putLong("lastTry", saved.lastTry);
         if (saved.entrance != null) {
            raid.putLong("entrance", saved.entrance.asLong());
         }
         if (saved.box != null) {
            BoundingBox b = saved.box;
            raid.putIntArray("box", new int[]{b.minX(), b.minY(), b.minZ(), b.maxX(), b.maxY(), b.maxZ()});
            raid.putString("dimension", saved.dimension);
         }
         ListTag deaths = new ListTag();
         for (Map.Entry<UUID, Integer> death : saved.deaths.entrySet()) {
            CompoundTag one = new CompoundTag();
            one.putUUID("hunter", death.getKey());
            one.putInt("count", death.getValue());
            deaths.add(one);
         }
         raid.put("deaths", deaths);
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
         saved.seenAt = raid.getLong("seenAt");
         saved.lastTry = raid.getLong("lastTry");
         saved.entrance = raid.contains("entrance") ? BlockPos.of(raid.getLong("entrance")) : null;
         int[] b = raid.getIntArray("box");
         if (b.length == 6) {
            saved.box = new BoundingBox(b[0], b[1], b[2], b[3], b[4], b[5]);
            saved.dimension = raid.getString("dimension");
         }
         ListTag deaths = raid.getList("deaths", 10);
         for (int d = 0; d < deaths.size(); d++) {
            CompoundTag one = deaths.getCompound(d);
            if (one.hasUUID("hunter")) {
               saved.deaths.put(one.getUUID("hunter"), one.getInt("count"));
            }
         }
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
      CARRY.clear();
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

   /** Before the world's first chunks generate, so that the spawn area is banded too. */
   @SubscribeEvent
   public static void onAboutToStart(net.neoforged.neoforge.event.server.ServerAboutToStartEvent event) {
      hookBanding();
   }

   @SubscribeEvent
   public static void onStopped(ServerStoppedEvent event) {
      reset();
      server = null;
   }

   /**
    * Drops raids nobody has cleared or touched, so the file does not grow with every structure a hunter walks through.
    * A raid someone went into in the last three days is kept: its entrance is where corpses and logged-out hunters go.
    */
   static void prune() {
      long now = clock.getAsLong();
      for (Iterator<Map.Entry<String, Saved>> it = SAVED.entrySet().iterator(); it.hasNext();) {
         Map.Entry<String, Saved> entry = it.next();
         Saved saved = entry.getValue();
         boolean tried = saved.lastTry != 0L && now - saved.lastTry < 3L * DAY_MS;
         if (saved.kills == 0 && saved.clearedAt == 0L && !saved.bossDead && !tried && saved.deaths.isEmpty() && !ACTIVE.containsKey(entry.getKey())) {
            it.remove();
         }
      }
   }
}
