package com.sololeveling;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * The descent's twenty floors (forty in the Spire's day). They are in a pocket space ({@link Pocket}) and are reached
 * from the floor menu, by the lift. Floors 10 and 20 are held by the descent's own bosses in their great halls
 * ({@link Halls}), the fifth of each ten by an elite and its garrison, the rest by monsters of one family. Eighteen
 * floors share eight landscapes.
 *
 * <p>Progress belongs to the world: a floor cleared by anyone is cleared for everyone, and anyone may enter a cleared
 * floor or the one after the last. Rewards belong to the hunter: their own first clear of a floor pays in full, a
 * replay a share of it. Nobody dies on a floor: a hunter who falls watches until it ends, and when nobody is left
 * standing everyone is returned to the hall alive, with everything they carry, and the floor is theirs to fight again.
 */
public final class Floors {
   private static final org.slf4j.Logger LOG = com.mojang.logging.LogUtils.getLogger();
   public static final int FLOORS = 20;
   /** The handmade landscapes the floors without a boss share. */
   public static final int LANDSCAPES = 8;
   /** Ticks a cleared floor stays open before its hunters are returned to the hall; a boss floor's chests get longer. */
   public static final int REST = 20 * 45;
   public static final int REST_BOSS = 20 * 120;
   public static final int REST_CAR = 20 * 600;
   /** Ticks a floor's place stands empty before it is wiped. */
   public static final long WIPE_AFTER = 20L * 180L;
   /** The share of a floor's reward a hunter gets for clearing it again. */
   public static final double REPLAY = 0.25;
   private static final String TAG = "sl_spire";
   private static final String LEVELLED = "sl_spire_level";
   private static final String OWNER = "sl_spire_owner";
   private static final int FIGHT = 1;
   private static final int CLEARED = 2;

   /**
    * A boss floor: the boss, the structure it is fought in and the block that wakes it there, all another mod's, by
    * id. Any of them may be missing from the game; the floor then falls back to a stand-in or a placeholder.
    */
   public record Boss(int floor, ResourceLocation entity, ResourceLocation arena, ResourceLocation altar) {
      /** The boss itself, if its mod is installed. */
      public EntityType<?> type() {
         return BuiltInRegistries.ENTITY_TYPE.getOptional(this.entity).orElse(null);
      }
   }

   /** The descent's own two (owner, 2026-12-23: "20. two custom bosses", "Yes, 10 and 20"). */
   private static final Boss[] BOSSES = {
      new Boss(10, ResourceLocation.fromNamespaceAndPath(SoloLeveling.MODID, "head_surgeon"), null, null),
      new Boss(20, ResourceLocation.fromNamespaceAndPath(SoloLeveling.MODID, "first_patient"), null, null)
   };
   /** Who holds each floor, 1 to 8 as {@link Families.Family#at} counts them; 0 is a boss (docs/HOLLOW_CROWN.md, step one, section 8). */
   private static final int[] HELD = {1, 1, 3, 2, 1, 3, 2, 7, 7, 0, 5, 5, 4, 6, 4, 6, 4, 8, 8, 0};

   /** One floor being fought, or just cleared and not yet left. */
   private static final class Instance {
      final int floor;
      Pocket.Slot slot;
      /** Where the lift comes down once it is won, on a floor whose fight ends far from the car; else null. */
      BlockPos lift;
      /** Hunters on their feet, in the order they came. */
      final Map<UUID, ServerPlayer> hunters = new LinkedHashMap<>();
      /** Hunters who fell and are watching. */
      final Map<UUID, ServerPlayer> fallen = new LinkedHashMap<>();
      final List<Mob> mobs = new ArrayList<>();
      /** The chests left for hunters who have not opened them yet. */
      final Map<UUID, BlockPos> unopened = new HashMap<>();
      /** The fight on a floor with a plan of its own, else null. */
      FloorStage stage;
      /** The level of everything on it, set when the fight begins. */
      int mobLevel;
      /** The strongest hunter's level then. */
      int hunterLevel;
      /** When the fight began, how many came, and whether anyone fell: for the quest book's trials. */
      long began;
      int came;
      boolean fell;
      int state = FIGHT;
      long until;
      /** Everyone is being sent back: nobody is asked any more. */
      boolean closing;

      Instance(int floor, Pocket.Slot slot) {
         this.floor = floor;
         this.slot = slot;
      }

      List<ServerPlayer> everyone() {
         List<ServerPlayer> all = new ArrayList<>(this.hunters.values());
         all.addAll(this.fallen.values());
         return all;
      }
   }

   private static final Map<Integer, Instance> INSTANCES = new HashMap<>();
   /** Which floor each hunter is on. */
   private static final Map<UUID, Integer> IN = new HashMap<>();
   /** The "go on?" on a hunter's screen: it goes when they leave the floor any other way. */
   private static final Map<UUID, Integer> ASKED = new HashMap<>();
   /** The boxes of those who wait while their party's decider is asked: the box, and whom it names. */
   private static final Map<UUID, Waiting> WAITING = new HashMap<>();

   private record Waiting(int prompt, UUID decider) {
   }
   /** Floors whose place is built. */
   private static final Map<Integer, Pocket.Slot> BUILT = new HashMap<>();
   /** Built floors with nobody on them, and the game time they emptied. */
   private static final Map<Integer, Long> EMPTY = new HashMap<>();
   private static boolean warned;

   private Floors() {
   }

   // ---------------------------------------------------------------- the twenty floors

   /** How deep a floor is: the five it belongs to, 0 to 3. */
   public static int stage(int floor) {
      return Math.clamp((floor - 1) / 5, 0, (FLOORS - 1) / 5);
   }

   /** A boss floor: 10 and 20. */
   public static boolean guardian(int floor) {
      return floor % 10 == 0;
   }

   /** An elite floor: the fifth of each ten. */
   public static boolean elite(int floor) {
      return floor % 10 == 5;
   }

   /** The boss floor's entry, or null for any other floor. */
   public static Boss boss(int floor) {
      for (Boss boss : BOSSES) {
         if (boss.floor == floor) {
            return boss;
         }
      }
      return null;
   }

   /**
    * The landscape a floor is fought in, 1 to 8, or 0 for a boss floor (its hall). Each family has its own.
    */
   public static int landscape(int floor) {
      return floor < 1 || floor > FLOORS ? 0 : HELD[floor - 1];
   }

   /** The family that holds a floor's landscape, or null for a boss floor. */
   public static Families.Family family(int floor) {
      int landscape = landscape(floor);
      return landscape == 0 ? null : Families.Family.at(landscape);
   }

   /** Floor 1 is level 101, floor {@value #HALF} level 200 and the last 250: eleven levels a floor down to the Surgeon, five after him
    * (owner, 2026-12-27: "increase the mob level ramp a bit too, i wanne be fighting level 200s half way thru the descent"). */
   public static int mobLevel(int floor) {
      int at = Math.clamp(floor, 1, FLOORS);
      return at <= HALF ? Rings.CENTRE_LEVEL + 1 + Math.round((at - 1) * (HALF_LEVEL - Rings.CENTRE_LEVEL - 1) / (float)(HALF - 1))
         : HALF_LEVEL + Math.round((at - HALF) * (LAST_LEVEL - HALF_LEVEL) / (float)(FLOORS - HALF));
   }

   /** The floor half way down, its level and the last floor's. */
   static final int HALF = 10, HALF_LEVEL = 200, LAST_LEVEL = 250;

   /**
    * The level of a floor's creatures for these hunters: its own, or the strongest hunter's if that is higher (owner,
    * 2026-12-24: the System levels up the monsters as a hunter progresses, "and thats intetional").
    */
   public static int mobLevel(int floor, int hunterLevel) {
      return Math.clamp(Math.max(mobLevel(floor), hunterLevel), 1, Mobs.MAX_LEVEL);
   }

   /** What the fight going on there was begun at, or the floor's own level. */
   private static int fightLevel(int floor) {
      Instance instance = INSTANCES.get(floor);
      return instance == null || instance.mobLevel == 0 ? mobLevel(floor) : instance.mobLevel;
   }

   /** How many creatures hold an ordinary floor; an elite floor has its elite besides. */
   public static int count(int floor) {
      return 3 + stage(floor) + (floor - 1) % 5 / 2;
   }

   /** Everything the System puts on a floor: the boss alone, the elite and its garrison, or the floor's creatures. */
   public static int enemies(int floor) {
      FloorPlan plan = FloorPlan.of(floor);
      return plan != null ? plan.enemies() : guardian(floor) ? 1 : elite(floor) ? count(floor) + 1 : count(floor);
   }

   /** XP for a hunter's first clear of a floor: half a level, a whole one for an elite, three for floor 10, five for the last. */
   public static long reward(int hunterLevel, int floor) {
      double share = floor >= FLOORS ? 5.0 : guardian(floor) ? 3.0 : elite(floor) ? 1.0 : 0.5;
      return Math.round(Sys.rewardBasis(hunterLevel) * share);
   }

   /** XP for a clear: in full the first time, {@link #REPLAY} of it after. */
   public static long reward(int hunterLevel, int floor, boolean first) {
      return first ? reward(hunterLevel, floor) : Math.round(reward(hunterLevel, floor) * REPLAY);
   }

   /** Skill Runes in a boss's chest on a hunter's first clear: three on floor 10, four on floor 20. */
   public static int runes(int floor) {
      return !guardian(floor) ? 0 : floor >= FLOORS ? 4 : 3;
   }

   /** The boss's name for a screen: its own if its mod is installed, else the name the System knows it by. */
   public static Component bossName(int floor) {
      Boss boss = boss(floor);
      EntityType<?> type = boss == null ? null : boss.type();
      return type != null ? type.getDescription() : Component.translatable("spire.solo_leveling.boss." + floor);
   }

   // ---------------------------------------------------------------- progress (the world's) and rewards (the hunter's)

   /** What the world has climbed, and which floors' places stand built (so a restart can wipe them). */
   static final class Progress extends SavedData {
      static final SavedData.Factory<Progress> TYPE = new SavedData.Factory<>(Progress::new, (tag, registries) -> {
         Progress progress = new Progress();
         progress.cleared = Math.clamp(tag.getInt("descent"), 0, FLOORS);
         CompoundTag built = tag.getCompound("built");
         for (String key : built.getAllKeys()) {
            int[] box = built.getIntArray(key);
            if (box.length == 6) {
               progress.built.put(Integer.parseInt(key), box);
            }
         }
         return progress;
      });

      int cleared;
      final Map<Integer, int[]> built = new HashMap<>();

      @Override
      public CompoundTag save(CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
         tag.putInt("descent", this.cleared);
         CompoundTag built = new CompoundTag();
         this.built.forEach((floor, box) -> built.putIntArray(Integer.toString(floor), box));
         tag.put("built", built);
         return tag;
      }
   }

   static Progress progress(MinecraftServer server) {
      return server.overworld().getDataStorage().computeIfAbsent(Progress.TYPE, "solo_leveling_floors");
   }

   /** The highest floor anyone in this world has cleared. */
   public static int cleared(MinecraftServer server) {
      return progress(server).cleared;
   }

   /** The world's progress: it is the same for every hunter. */
   public static int cleared(ServerPlayer player) {
      return cleared(player.getServer());
   }

   /** Sets the world's progress (operators and tests). */
   public static void setCleared(MinecraftServer server, int floors) {
      Progress progress = progress(server);
      progress.cleared = Math.clamp(floors, 0, FLOORS);
      progress.setDirty();
   }

   /** True once this hunter has had their own first clear of the floor. Works on either side. */
   public static boolean claimed(PlayerData data, int floor) {
      return floor >= 1 && floor <= FLOORS && (data.time("descent.mine") & 1L << floor - 1) != 0L;
   }

   /** A swift clear: under this many ticks. */
   static final long SWIFT = 20L * 60L * 4L;

   /** The quest book's optional trials of the descent: alone, swift, and a party of whom nobody fell. */
   static void trials(PlayerData data, int floor, int came, boolean fell, long ticks) {
      if (came == 1) {
         data.add("floor.solo", 1);
         if (guardian(floor)) {
            data.num("floor.solo." + floor, 1);
         }
      } else if (!fell) {
         data.add("floor.together", 1);
      }
      if (ticks < SWIFT) {
         data.add("floor.swift", 1);
      }
   }

   private static void claim(PlayerData data, int floor) {
      data.time("descent.mine", data.time("descent.mine") | 1L << floor - 1);
   }

   /** The floor the player is on right now, or 0. */
   public static int floor(ServerPlayer player) {
      return IN.getOrDefault(player.getUUID(), 0);
   }

   // ---------------------------------------------------------------- the hall

   private static double hallY(Spire.State spire) {
      return spire.base() + spire.form().floorOf(0) + 1.0;
   }

   private static boolean onDais(ServerPlayer player, Spire.State spire) {
      return Math.abs(player.getY() - hallY(spire)) < 1.5 && player.getX() * player.getX() + player.getZ() * player.getZ() <= 2.5 * 2.5
         && player.level().dimension() == Level.OVERWORLD;
   }

   /** In the hall, near enough the dais to be taken along by a party. */
   private static boolean inHall(ServerPlayer player, Spire.State spire) {
      return player.level().dimension() == Level.OVERWORLD && Math.abs(player.getY() - hallY(spire)) <= 2.5
         && player.getX() * player.getX() + player.getZ() * player.getZ() <= 12.0 * 12.0;
   }

   static void move(ServerPlayer player, ServerLevel level, double x, double y, double z, float yaw) {
      if (player instanceof net.neoforged.neoforge.common.util.FakePlayer) {
         // a fake player has no connection to be teleported through
         if (player.level() != level) {
            player.setServerLevel(level);
         }
         player.setPos(x, y, z);
      } else {
         player.teleportTo(level, x, y, z, java.util.Set.of(), yaw, 0.0F);
      }
      player.fallDistance = 0.0F;
   }

   /** Back to the hall, beside the dais and facing it. The menu waits a moment before it opens again. */
   private static void toHall(ServerPlayer player) {
      ServerLevel overworld = player.getServer().overworld();
      Spire.State spire = Spire.state(overworld);
      if (spire.complete()) {
         // by the lift the hunter comes back to the floor in front of the car, which may be on its way with others
         boolean car = Spire.car(overworld);
         move(player, overworld, 0.5, hallY(spire), car ? Ride.home(overworld) ? 1.5 : 11.5 : 6.5, car && Ride.home(overworld) ? 0.0F : 180.0F);
         if (car) {
            Ride.back(overworld);
         }
      } else {
         BlockPos spawn = overworld.getSharedSpawnPos();
         move(player, overworld, spawn.getX() + 0.5, spawn.getY(), spawn.getZ() + 0.5, player.getYRot());
      }
      Sys.data(player).time("spire.rest", overworld.getGameTime() + 100L);
   }

   // ---------------------------------------------------------------- what the HUD is told

   private static void publish(Instance instance) {
      for (ServerPlayer player : instance.everyone()) {
         PlayerData data = Sys.data(player);
         data.num("spire.now", instance.floor);
         data.num("spire.left", left(instance));
         data.num("spire.rest", instance.state == CLEARED ? 1 : 0);
         data.time("spire.until", instance.until);
         player.syncData(SoloLeveling.DATA);
      }
   }

   /** The fight going on on a floor with a plan of its own, or null. */
   static FloorStage fightOn(int floor) {
      Instance instance = INSTANCES.get(floor);
      return instance == null ? null : instance.stage;
   }

   private static int left(Instance instance) {
      return instance.mobs.size() + (instance.stage == null ? 0 : instance.stage.owed());
   }

   private static void unpublish(ServerPlayer player) {
      PlayerData data = Sys.data(player);
      if (data.num("spire.now") != 0) {
         data.num("spire.now", 0);
         player.syncData(SoloLeveling.DATA);
      }
   }

   // ---------------------------------------------------------------- filling a floor

   private static Mob spawn(Instance instance, ServerLevel level, EntityType<?> type, BlockPos at, int mobLevel) {
      if (type == null || !(type.create(level) instanceof Mob mob)) {
         return null;
      }
      mob.moveTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, level.getRandom().nextFloat() * 360.0F, 0.0F);
      mob.finalizeSpawn(level, level.getCurrentDifficultyAt(mob.blockPosition()), MobSpawnType.EVENT, null);
      mob.getPersistentData().putBoolean(TAG, true);
      mob.setPersistenceRequired();
      level.addFreshEntity(mob);
      Mobs.setLevel(mob, mobLevel);
      CitadelSpoils.deadly(mob, instance.floor, instance.hunterLevel);
      level.sendParticles(ParticleTypes.REVERSE_PORTAL, mob.getX(), mob.getY() + 1.0, mob.getZ(), 30, 0.3, 0.8, 0.3, 0.05);
      instance.mobs.add(mob);
      return mob;
   }

   /** Whether this creature fights on one of the descent's floors: its own, or one an arena brought with it. */
   static boolean isFloorMob(Entity entity) {
      return entity.getPersistentData().getBoolean(TAG) || entity.getPersistentData().getBoolean(LEVELLED);
   }

   /** Makes a creature one of the floor's, at its level, and lets it into the world where it stands. */
   static void settle(ServerLevel level, Mob mob, int floor) {
      mob.finalizeSpawn(level, level.getCurrentDifficultyAt(mob.blockPosition()), MobSpawnType.EVENT, null);
      mob.getPersistentData().putBoolean(TAG, true);
      mob.setPersistenceRequired();
      level.addFreshEntity(mob);
      Mobs.setLevel(mob, fightLevel(floor));
      CitadelSpoils.deadly(mob, floor, INSTANCES.containsKey(floor) ? INSTANCES.get(floor).hunterLevel : 1);
   }

   /** A creature of the floor's family, or of the old gate pools while the family has none in this game. */
   private static EntityType<?> pick(ServerLevel level, int floor) {
      Families.Family family = family(floor);
      EntityType<?> type = family == null ? null : Families.pick(family, level.getRandom());
      if (type == null) {
         List<EntityType<? extends Mob>> pool = Gates.pool(Rank.values()[Math.min(Rank.values().length - 1, stage(floor) + 2)]);
         type = pool.get(level.getRandom().nextInt(pool.size()));
      }
      return type;
   }

   private static void crown(Mob mob, double health, int affixes, Component name, int color) {
      AttributeInstance max = mob.getAttribute(Attributes.MAX_HEALTH);
      if (max != null && health != 1.0) {
         max.setBaseValue(max.getBaseValue() * health);
         mob.setHealth(mob.getMaxHealth());
      }
      Affixes.apply(mob, Affixes.pick(affixes, mob.getRandom()));
      mob.setCustomName(name.copy().withColor(color));
      mob.setCustomNameVisible(true);
      mob.setGlowingTag(true);
   }

   private static final net.minecraft.server.level.TicketType<net.minecraft.world.level.ChunkPos> HELD_LAND = net.minecraft.server.level.TicketType.create(
      "solo_leveling_floor", java.util.Comparator.comparingLong(net.minecraft.world.level.ChunkPos::toLong), 60);

   /** Keeps the land round here loaded and living for three seconds more, hunters near or not. */
   static void hold(ServerLevel level, BlockPos at) {
      net.minecraft.world.level.ChunkPos chunk = new net.minecraft.world.level.ChunkPos(at);
      level.getChunkSource().addRegionTicket(HELD_LAND, chunk, 7, chunk);
   }

   /** Puts the floor's creatures on it. */
   private static void begin(Instance instance, ServerLevel level) {
      int floor = instance.floor;
      Pocket.Slot slot = instance.slot;
      instance.hunterLevel = instance.hunters.values().stream().mapToInt(hunter -> Sys.data(hunter).level).max().orElse(1);
      int mobLevel = mobLevel(floor, instance.hunterLevel);
      instance.mobLevel = mobLevel;
      instance.state = FIGHT;
      instance.began = level.getGameTime();
      instance.came = instance.hunters.size();
      instance.fell = false;
      instance.mobs.clear();
      BlockPos centre = slot.centre();
      Boss boss = boss(floor);
      hold(level, centre);
      Halls.ready(level, floor);
      if (instance.stage != null) {
         instance.stage.end();
         instance.stage = null;
      }
      FloorPlan plan = FloorPlan.of(floor);
      if (plan != null) {
         instance.stage = new FloorStage(level, plan, Halls.middle(level, Halls.of(floor)), instance.mobs, () -> List.copyOf(instance.hunters.values()));
         plan.begin(instance.stage);
         publish(instance);
         return;
      }
      if (boss != null) {
         EntityType<?> type = boss.type();
         Mob lord = null;
         if (type != null) {
            // the arena may have brought its boss with it
            for (Entity entity : level.getEntities((Entity)null, AABB.of(slot.box()), entity -> entity.getType() == type && entity.isAlive())) {
               if (entity instanceof Mob mob) {
                  lord = mob;
                  mob.getPersistentData().putBoolean(TAG, true);
                  Mobs.setLevel(mob, mobLevel);
                  instance.mobs.add(mob);
                  break;
               }
            }
            if (lord == null) {
               lord = spawn(instance, level, type, centre, mobLevel);
            }
         }
         if (lord == null) {
            // the boss's mod is not in this game: a guardian from the hunt lists stands in
            EntityType<?> standIn = Gates.lordType(level, Rank.S);
            lord = spawn(instance, level, standIn, centre, mobLevel);
            if (lord != null) {
               crown(lord, 2.0 + stage(floor) * 0.5, 2 + stage(floor) / 2, Component.translatable("spire.solo_leveling.guardian", floor, standIn.getDescription()),
                  floor >= FLOORS ? 0xFF4040 : 0xAA55FF);
            }
         }
         level.playSound(null, centre, SoundEvents.AMBIENT_CAVE.value(), SoundSource.HOSTILE, 4.0F, floor >= FLOORS ? 0.5F : 0.9F);
      } else {
         int size = count(floor);
         for (int i = 0; i < size; i++) {
            spawn(instance, level, pick(level, floor), Pocket.spawnPoint(level, slot, i, size, 10.0), mobLevel);
         }
         if (elite(floor)) {
            EntityType<?> type = pick(level, floor);
            Mob elite = spawn(instance, level, type, Pocket.spawnPoint(level, slot, 0, 1, 4.0), mobLevel);
            if (elite != null) {
               crown(elite, 2.0, 2, Component.translatable("spire.solo_leveling.elite", floor, type.getDescription()), 0xFFAA33);
            }
         }
         level.playSound(null, centre, SoundEvents.RAID_HORN.value(), SoundSource.HOSTILE, 16.0F, 0.9F);
      }
      publish(instance);
   }

   // ---------------------------------------------------------------- going in

   private static String titleKey(int floor) {
      return guardian(floor) ? "spire.solo_leveling.floor.guardian" : elite(floor) ? "spire.solo_leveling.floor.elite" : "spire.solo_leveling.floor";
   }

   /** Starts the player on the floor after the last one the world has cleared. */
   public static boolean start(ServerPlayer player) {
      return start(player, Math.min(cleared(player) + 1, FLOORS));
   }

   /**
    * Takes the player to a floor: any the world has cleared, or the one after. They join the fight if one is going on
    * there. False if the floor is not open, they are already on one, or the world has no tower or no pocket space.
    */
   public static boolean start(ServerPlayer player, int floor) {
      MinecraftServer server = player.getServer();
      Spire.State spire = Spire.state(server.overworld());
      if (!spire.complete() || floor < 1 || floor > FLOORS || floor > cleared(server) + 1 || IN.containsKey(player.getUUID())) {
         return false;
      }
      ServerLevel pocket = Pocket.level(server);
      if (pocket == null) {
         if (!warned) {
            warned = true;
            LOG.error("[solo_leveling] This world has no {} dimension: the Spire's floors cannot be entered", Pocket.DIMENSION.location());
         }
         player.sendSystemMessage(Component.translatable("spire.solo_leveling.closed").withColor(0xFF5555));
         return false;
      }
      Instance instance = INSTANCES.get(floor);
      boolean fresh = instance == null;
      if (fresh) {
         Pocket.finish(floor);
         Pocket.Slot slot = BUILT.get(floor);
         if (slot == null) {
            slot = Pocket.build(pocket, floor);
            BUILT.put(floor, slot);
            BoundingBox box = slot.box();
            Progress progress = progress(server);
            progress.built.put(floor, new int[] {box.minX(), box.minY(), box.minZ(), box.maxX(), box.maxY(), box.maxZ()});
            progress.setDirty();
         }
         EMPTY.remove(floor);
         instance = new Instance(floor, slot);
         INSTANCES.put(floor, instance);
      }
      instance.hunters.put(player.getUUID(), player);
      IN.put(player.getUUID(), floor);
      BlockPos entry = instance.slot.entry();
      Ride.stand(pocket, floor, entry);
      // a party that arrives together stands side by side in the car, not in each other
      double[] at = instance.hunters.size() > 1 && Ride.waits(pocket, floor) ? Ride.place(instance.hunters.size() - 1) : new double[] {0.0, 0.0};
      move(player, pocket, entry.getX() + 0.5 + at[0], entry.getY(), entry.getZ() + 0.5 + at[1], 180.0F);
      pocket.playSound(null, entry, SoundEvents.PLAYER_TELEPORT, SoundSource.PLAYERS, 1.0F, 0.7F);
      player.sendSystemMessage(Component.translatable("spire.solo_leveling.enter", floor).withColor(0xAA55FF));
      Sys.overlay(player, Component.translatable(titleKey(floor), floor, FLOORS));
      if (fresh) {
         begin(instance, pocket);
      } else {
         publish(instance);
      }
      return true;
   }

   /** Hunters who have been shown the menu and have not stepped off the dais since. */
   private static final java.util.Set<UUID> AT_MENU = new java.util.HashSet<>();

   /** Shows the player the floor menu. */
   public static void showMenu(ServerPlayer player) {
      FloorMenu.open(player);
   }

   /** The menu for one hunter: {@code chooser} is empty when it is theirs to answer, {@code called} when somebody else opened it. */
   static void sendMenu(ServerPlayer player, String chooser, boolean called, int look) {
      player.syncData(SoloLeveling.DATA);
      Net.SpireMenu menu = menu(player);
      PacketDistributor.sendToPlayer(player, new Net.SpireMenu(menu.cleared(), menu.mine(), menu.mates(), chooser, called, look));
   }

   /** In the hall, at the dais or in the car standing there. */
   static boolean atDais(ServerPlayer player) {
      return player.level().dimension() == Level.OVERWORLD && Math.abs(player.getY() - hallY(Spire.state(player.getServer().overworld()))) <= 2.5
         && player.getX() * player.getX() + player.getZ() * player.getZ() <= 8.0 * 8.0;
   }

   /**
    * What the floor menu shows that only the server knows: the world's climb, which first-clear rewards this hunter has
    * had, and their party with who stands in the hall (those go along after the ready check).
    */
   public static Net.SpireMenu menu(ServerPlayer player) {
      Spire.State spire = Spire.state(player.getServer().overworld());
      List<Net.SpireMenu.Mate> mates = new ArrayList<>();
      Party.Group group = Party.of(player);
      if (group != null) {
         for (UUID id : group.members) {
            ServerPlayer member = id.equals(player.getUUID()) ? player : Party.lookup.apply(id);
            boolean here = member != null && !member.hasDisconnected();
            int flags = (id.equals(group.leader) ? Net.SpireMenu.LEADER : 0) | (here ? Net.SpireMenu.ONLINE : 0)
               | (here && spire.complete() && inHall(member, spire) ? Net.SpireMenu.HALL : 0) | (id.equals(player.getUUID()) ? Net.SpireMenu.SELF : 0);
            mates.add(new Net.SpireMenu.Mate(id, group.names.getOrDefault(id, "?"), flags));
         }
      }
      return new Net.SpireMenu(cleared(player), Sys.data(player).time("descent.mine"), mates);
   }

   /**
    * The menu's answer: the hunter at the dais asks for a floor. Everything is checked again here. In a party that is its
    * leader; the others are asked whether they are ready, and then everyone who can come goes together.
    */
   public static void enter(ServerPlayer player, int floor) {
      MinecraftServer server = player.getServer();
      Spire.State spire = Spire.state(server.overworld());
      FloorMenu.Session menu = FloorMenu.answering(player);
      if (!spire.complete() || player.isSpectator() || !player.isAlive() || !atDais(player)
         || player.level().getGameTime() < Sys.data(player).time("spire.rest") || floor < 1 || floor > FLOORS || floor > cleared(server) + 1
         || IN.containsKey(player.getUUID())) {
         return;
      }
      Party.Group group = Party.of(player);
      boolean car = Spire.car(server.overworld());
      if (group == null || Party.online(group).size() <= 1) {
         if (car) {
            Ride.call(server, player, floor);
         } else {
            start(player, floor);
         }
         return;
      }
      if (Party.head(group) != player) {
         // the leader chooses for the party (owner, 2026-12-25)
         player.sendSystemMessage(Component.translatable(Party.Result.NOT_LEADER.key()));
         return;
      }
      boolean asked = Party.readyCheck(player, Party.FLOOR, floor, 0, () -> {
         FloorMenu.end(menu);
         if (car && !Ride.free()) {
            Ride.call(server, player, floor); // says that it is on its way
            return;
         }
         List<ServerPlayer> going = new ArrayList<>();
         for (ServerPlayer member : Party.online(group)) {
            if (canCome(member)) {
               going.add(member);
            } else {
               leftBehind(group, member);
            }
         }
         for (int i = 0; i < going.size(); i++) {
            ServerPlayer member = going.get(i);
            leave(member);
            if (car) {
               Ride.seat(server.overworld(), member, i);
            }
         }
         if (car) {
            Ride.call(server, player, floor, going);
         } else {
            for (ServerPlayer member : going) {
               member.stopRiding();
               start(member, floor);
            }
         }
      }, () -> FloorMenu.refused(menu));
      if (asked) {
         FloorMenu.asked(menu);
      }
   }

   /** Whether a party member who said yes can be taken along from where they are. */
   static boolean canCome(ServerPlayer member) {
      return member.isAlive() && !member.isSpectator() && !Party.spectating(member) && !SealedGates.inside(member);
   }

   static void leftBehind(Party.Group group, ServerPlayer member) {
      for (ServerPlayer other : Party.online(group)) {
         other.sendSystemMessage(Component.translatable("spire.solo_leveling.party.left", member.getDisplayName()).withColor(0xFFD866));
      }
   }

   /** Counts a hunter among those on a floor, without moving them. */
   private static void admit(Instance instance, ServerPlayer player) {
      instance.hunters.put(player.getUUID(), player);
      IN.put(player.getUUID(), instance.floor);
   }

   /**
    * Who answers "go on?" for this hunter: whoever leads their party now if they are on the floor, else the first of the party
    * there, whose yes the leader must approve; a hunter without a party answers alone.
    */
   private static ServerPlayer decider(Instance instance, ServerPlayer player) {
      Party.Group group = Party.of(player);
      if (group == null) {
         return player;
      }
      ServerPlayer head = Party.head(group);
      if (head != null && instance.hunters.get(head.getUUID()) == head) {
         return head;
      }
      for (ServerPlayer hunter : instance.hunters.values()) {
         if (Party.of(hunter) == group) {
            return hunter;
         }
      }
      return player;
   }

   /** Asks everyone who has a say, and is not being asked already, whether to go on. */
   private static void ask(Instance instance, long now) {
      int floor = instance.floor;
      if (instance.state != CLEARED || instance.closing || floor >= FLOORS || INSTANCES.get(floor) != instance) {
         return;
      }
      if (instance.until - now < 60L) {
         return; // the floor is about to close
      }
      int rest = (int)(instance.until - 20L - now), next = floor + 1;
      for (ServerPlayer player : List.copyOf(instance.hunters.values())) {
         Party.Group group = Party.of(player);
         if (ASKED.containsKey(player.getUUID()) || Ride.travelling(player) || decider(instance, player) != player
            || group != null && (group.check != null || group.request != 0 && player.getUUID().equals(group.asker))) {
            continue;
         }
         ASKED.put(player.getUUID(), Party.prompt(player, Party.PROMPT_FLOOR, Party.FLOOR, next, 0, rest, Integer.toString(next), (asked, yes) -> answer(asked, floor, yes)));
      }
      // the rest of the party sees that the question is asked, and to whom (owner, 2026-12-26)
      for (ServerPlayer player : List.copyOf(instance.hunters.values())) {
         ServerPlayer decider = decider(instance, player);
         Waiting old = WAITING.get(player.getUUID());
         if (decider == player || !ASKED.containsKey(decider.getUUID()) || Ride.travelling(player) || old != null && old.decider().equals(decider.getUUID())) {
            continue;
         }
         unwait(player.getUUID());
         UUID id = player.getUUID();
         WAITING.put(id, new Waiting(Party.prompt(player, Party.PROMPT_WAIT, Party.FLOOR, next, 0, rest, decider.getGameProfile().getName(), (asked, yes) -> WAITING.remove(id)), decider.getUUID()));
      }
   }

   private static void unwait(UUID player) {
      Waiting old = WAITING.remove(player);
      if (old != null) {
         Party.cancel(old.prompt());
      }
   }

   /** Whom this hunter's box says they wait for, or null. */
   static UUID waitsFor(UUID player) {
      Waiting waiting = WAITING.get(player);
      return waiting == null ? null : waiting.decider();
   }

   /** The decider has answered, or is gone: nobody waits for them any more. */
   private static void answered(UUID decider) {
      for (Map.Entry<UUID, Waiting> entry : List.copyOf(WAITING.entrySet())) {
         if (entry.getValue().decider().equals(decider)) {
            unwait(entry.getKey());
         }
      }
   }

   /** The whole party is ready: all of it goes into the car on this floor, wherever they were, and down. */
   private static void together(ServerPlayer leader, int floor) {
      Instance instance = INSTANCES.get(floor);
      Party.Group group = Party.of(leader);
      ServerLevel level = Pocket.level(leader.getServer());
      if (instance == null || instance.state != CLEARED || floor(leader) != floor || group == null || level == null) {
         return;
      }
      BlockPos entry = instance.slot.entry();
      List<ServerPlayer> going = new ArrayList<>();
      for (ServerPlayer member : Party.online(group)) {
         if (floor(member) != floor) {
            if (!canCome(member)) {
               leftBehind(group, member);
               continue;
            }
            leave(member);
            member.stopRiding();
            admit(instance, member);
            move(member, level, entry.getX() + 0.5, entry.getY(), entry.getZ() + 0.5, 180.0F);
         }
         going.add(member);
      }
      if (!Ride.deeper(going, floor + 1, entry)) {
         for (ServerPlayer member : going) {
            onward(member, floor + 1);
         }
      }
   }

   // ---------------------------------------------------------------- coming out

   /** For /system spire leave (testing): takes the hunter off their floor and back to the hall. False if they were on none. */
   public static boolean withdraw(ServerPlayer player) {
      if (!IN.containsKey(player.getUUID())) {
         return false;
      }
      leave(player);
      toHall(player);
      return true;
   }

   /** Takes a hunter off their floor without moving them. The floor closes when its last hunter has gone. */
   private static void leave(ServerPlayer player) {
      Integer floor = IN.remove(player.getUUID());
      if (floor == null) {
         return;
      }
      unwait(player.getUUID());
      answered(player.getUUID());
      Integer asked = ASKED.remove(player.getUUID());
      if (asked != null) {
         Party.cancel(asked);
      }
      restore(player);
      unpublish(player);
      Instance instance = INSTANCES.get(floor);
      if (instance == null) {
         return;
      }
      bring(instance, player);
      instance.hunters.remove(player.getUUID());
      instance.fallen.remove(player.getUUID());
      if (instance.hunters.isEmpty()) {
         if (instance.fallen.isEmpty()) {
            close(instance, player.getServer());
         } else if (instance.state == FIGHT) {
            // the last hunter standing has gone: the floor is lost for those who were watching
            fail(instance, player.getServer());
         }
      } else if (Pocket.level(player.getServer()) != null) {
         // the one who had the say may have gone: the next of the party is asked
         ask(instance, Pocket.level(player.getServer()).getGameTime());
      }
   }

   /** Ends a floor nobody is on: its creatures go, and its place waits to be wiped. */
   private static void close(Instance instance, MinecraftServer server) {
      INSTANCES.remove(instance.floor);
      if (instance.lift != null) {
         Ride.recall();
      }
      for (Mob mob : instance.mobs) {
         mob.discard();
      }
      instance.mobs.clear();
      if (instance.stage != null) {
         instance.stage.end();
         instance.stage = null;
      }
      EMPTY.put(instance.floor, server.overworld().getGameTime());
   }

   /** A hunter who fell watches as a spectator; this gives them their own game mode back. */
   private static void restore(ServerPlayer player) {
      PlayerData data = Sys.data(player);
      int mode = data.num("spire.mode");
      if (mode != 0) {
         data.num("spire.mode", 0);
         player.setGameMode(GameType.byId(mode - 1));
      }
   }

   private static void revive(ServerPlayer player) {
      player.setHealth(Math.max(1.0F, player.getMaxHealth() * 0.5F));
      player.clearFire();
      player.removeAllEffects();
      player.fallDistance = 0.0F;
      player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 100, 4, false, false));
   }

   /** Returns the player to the hall. Their floor goes on without them, or closes if they were the last on it. */
   public static void eject(ServerPlayer player, String reason) {
      int floor = floor(player);
      if (floor == 0) {
         return;
      }
      leave(player);
      toHall(player);
      player.sendSystemMessage(Component.translatable("spire.solo_leveling." + reason, floor, cleared(player), FLOORS).withColor(reason.equals("hall") ? 0x9FD8FF : 0xFF5555));
   }

   /** Nobody is left standing: everyone is returned to the hall alive and the floor is to be fought again. */
   private static void fail(Instance instance, MinecraftServer server) {
      List<ServerPlayer> all = instance.everyone();
      instance.hunters.clear();
      instance.fallen.clear();
      close(instance, server);
      for (ServerPlayer player : all) {
         IN.remove(player.getUUID());
         restore(player);
         unpublish(player);
         revive(player);
         toHall(player);
         player.sendSystemMessage(Component.translatable("spire.solo_leveling.fell", instance.floor).withColor(0xFF5555));
         player.level().playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.TOTEM_USE, SoundSource.PLAYERS, 0.6F, 0.6F);
      }
   }

   // ---------------------------------------------------------------- clearing

   private static ResourceKey<LootTable> table(String path) {
      return ResourceKey.create(Registries.LOOT_TABLE, ResourceLocation.fromNamespaceAndPath(SoloLeveling.MODID, path));
   }

   /** Round the place a boss fell. */
   private static final int[][] CHEST_SPOTS = {{2, 0}, {-2, 0}, {0, 2}, {0, -2}, {3, 3}, {-3, 3}, {3, -3}, {-3, -3}};
   /** To both sides of the way out of the lift, which stays open: on a floor without a boss the fight can end anywhere. */
   private static final int[][] LIFT_SPOTS = {{2, -2}, {-2, -2}, {3, -2}, {-3, -2}, {3, -1}, {-3, -1}, {3, 0}, {-3, 0}};

   /** Where a hunter's chest goes: a spot with firm ground that holds no other hunter's things. */
   private static BlockPos chestSpot(Instance instance, ServerLevel level, ServerPlayer player, int index) {
      boolean guardian = guardian(instance.floor);
      BlockPos middle = guardian ? instance.slot.centre() : instance.slot.entry();
      int[][] spots = guardian ? CHEST_SPOTS : LIFT_SPOTS;
      int reach = guardian ? 4 : 2;
      for (int i = 0; i < spots.length; i++) {
         int[] spot = spots[(index + i) % spots.length];
         int x = middle.getX() + spot[0];
         int z = middle.getZ() + spot[1];
         // a chest from an earlier fight here that was this hunter's own, or is empty, is used again
         for (int y = middle.getY() + reach; y >= middle.getY() - reach; y--) {
            BlockPos pos = new BlockPos(x, y, z);
            if (level.getBlockEntity(pos) instanceof ChestBlockEntity old && old.getPersistentData().hasUUID(OWNER) && !instance.unopened.containsValue(pos)
               && (old.isEmpty() || !lockedFor(level, pos, player))) {
               return pos;
            }
         }
         int y = Pocket.stand(level, x, z, middle.getY() + reach, middle.getY() - reach, false);
         if (y != Integer.MIN_VALUE && !(level.getBlockEntity(new BlockPos(x, y - 1, z)) instanceof ChestBlockEntity)) {
            return new BlockPos(x, y, z);
         }
      }
      return middle.offset(spots[index % spots.length][0], 0, spots[index % spots.length][1]);
   }

   /**
    * A cleared floor's chest for one hunter: theirs alone to open. It holds what the floor pays at its depth
    * ({@link CitadelSpoils#floor}) and the floor's own loot table; on the first clear of a boss also its Skill Runes and
    * its own materials. A replay pays about a quarter.
    */
   private static BlockPos chest(Instance instance, ServerLevel level, ServerPlayer player, int index, boolean first) {
      BlockPos pos = chestSpot(instance, level, player, index);
      if (level.getBlockEntity(pos) instanceof ChestBlockEntity old) {
         old.clearContent();
      }
      level.setBlock(pos, Blocks.CHEST.defaultBlockState(), Block.UPDATE_CLIENTS);
      if (!(level.getBlockEntity(pos) instanceof ChestBlockEntity chest)) {
         return null;
      }
      chest.getPersistentData().putUUID(OWNER, player.getUUID());
      LootParams params = new LootParams.Builder(level).withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(pos)).withParameter(LootContextParams.THIS_ENTITY, player)
         .withLuck(player.getLuck()).create(LootContextParamSets.CHEST);
      var tables = level.getServer().reloadableRegistries();
      boolean guardian = guardian(instance.floor);
      List<ItemStack> loot = new ArrayList<>(CitadelSpoils.roll(level, level.getRandom(), CitadelSpoils.floor(instance.floor, first), player));
      loot.addAll(tables.getLootTable(table((guardian ? "spire/boss_" + instance.floor * 2 : "spire/floor") + (first ? "" : "_replay"))).getRandomItems(params));
      if (first && guardian) {
         // four bosses' own materials between two bosses: the other of each pair is added here
         tables.getLootTable(table("spire/sgexpansion/boss_" + (instance.floor * 2 - 10))).getRandomItems(params, loot::add);
      }
      int runes = first ? runes(instance.floor) : 0;
      if (runes > 0) {
         loot.add(new ItemStack(ModItems.SKILL_RUNE.get(), runes));
      }
      if (first && guardian) {
         loot.add(new ItemStack(ModItems.JOB_CHANGE_RUNE.get()));
      }
      ItemStack page = Lore.floorPiece(player, instance.floor); // something to read, if they have not got this floor's yet
      if (!page.isEmpty()) {
         loot.add(page);
      }
      // what is the same lies together, spread over the chest; what does not fit lies on top of it
      List<ItemStack> packed = new ArrayList<>();
      for (ItemStack stack : loot) {
         if (stack.is(ModItems.SKILL_SCROLL.get()) && ModItems.SkillScroll.skill(stack) == null) {
            // a blank Skill Scroll from the table is written with a Spire guardian's skill this hunter does not know yet
            Skills.Skill skill = MoreSkills.scrollFor(false, true, Sys.data(player), level.getRandom());
            stack = skill == null ? ItemStack.EMPTY : ModItems.SkillScroll.of(skill);
         }
         for (ItemStack other : packed) {
            if (!stack.isEmpty() && ItemStack.isSameItemSameComponents(stack, other)) {
               int moved = Math.min(stack.getCount(), other.getMaxStackSize() - other.getCount());
               other.grow(moved);
               stack.shrink(moved);
            }
         }
         if (!stack.isEmpty()) {
            packed.add(stack);
         }
      }
      List<Integer> slots = new ArrayList<>();
      for (int slot = 0; slot < chest.getContainerSize(); slot++) {
         slots.add(slot);
      }
      net.minecraft.Util.shuffle(slots, level.getRandom());
      for (int i = 0; i < packed.size(); i++) {
         if (i < slots.size()) {
            chest.setItem(slots.get(i), packed.get(i));
         } else {
            net.minecraft.world.Containers.dropItemStack(level, pos.getX(), pos.getY() + 1, pos.getZ(), packed.get(i));
         }
      }
      chest.setChanged();
      instance.unopened.put(player.getUUID(), pos);
      LOG.info("[solo_leveling] Floor {} ({}) left {} finds at {}: {}", instance.floor, first ? "first clear" : "replay", packed.size(), pos.toShortString(),
         packed.stream().filter(s -> Lore.of(s) == null).map(s -> s.getCount() + " " + s.getHoverName().getString()).toList());
      level.sendParticles(ParticleTypes.END_ROD, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, 20, 0.3, 0.5, 0.3, 0.03);
      return pos;
   }

   /** A hunter who leaves without having opened their chest takes what is in it along: a first clear pays only once. */
   private static void bring(Instance instance, ServerPlayer player) {
      BlockPos pos = instance.unopened.remove(player.getUUID());
      ServerLevel level = pos == null ? null : Pocket.level(player.getServer());
      if (level == null || !(level.getBlockEntity(pos) instanceof ChestBlockEntity chest) || lockedFor(level, pos, player) || chest.isEmpty()) {
         return;
      }
      for (int slot = 0; slot < chest.getContainerSize(); slot++) {
         ItemStack stack = chest.removeItemNoUpdate(slot);
         if (!stack.isEmpty()) {
            player.getInventory().add(stack);
         }
         // a full bag: the rest waits in the hunter's ender chest
         ItemStack rest = stack.isEmpty() ? stack : player.getEnderChestInventory().addItem(stack);
         if (!rest.isEmpty()) {
            player.drop(rest, false);
         }
      }
      chest.setChanged();
      if (!player.hasDisconnected()) {
         player.sendSystemMessage(Component.translatable("spire.solo_leveling.chest.brought").withColor(0xFFD866));
      }
   }

   /** True if the chest here is a boss's chest that belongs to another hunter. */
   static boolean lockedFor(Level level, BlockPos pos, Player player) {
      BlockEntity entity = level.getBlockEntity(pos);
      return entity != null && entity.getPersistentData().hasUUID(OWNER) && !entity.getPersistentData().getUUID(OWNER).equals(player.getUUID());
   }

   private static void clear(Instance instance, ServerLevel level) {
      int floor = instance.floor;
      MinecraftServer server = level.getServer();
      Progress progress = progress(server);
      boolean worldFirst = floor > progress.cleared;
      if (worldFirst) {
         progress.cleared = floor;
         progress.setDirty();
      }
      instance.state = CLEARED;
      if (instance.stage != null) {
         instance.stage.won = true;
         instance.stage.plan.won(instance.stage);
      }
      int rest = guardian(floor) ? REST_BOSS : REST;
      if (Ride.waits(level, floor)) {
         // the car stands there: nobody is thrown out before they have looked round
         rest = REST_CAR;
      }
      instance.until = level.getGameTime() + rest + 20L;
      // those who fell stand up again where they are
      for (ServerPlayer player : List.copyOf(instance.fallen.values())) {
         instance.fallen.remove(player.getUUID());
         instance.hunters.put(player.getUUID(), player);
         restore(player);
         revive(player);
         BlockPos entry = instance.slot.entry();
         move(player, level, entry.getX() + 0.5, entry.getY(), entry.getZ() + 0.5, player.getYRot());
      }
      int index = 0;
      for (ServerPlayer player : List.copyOf(instance.hunters.values())) {
         PlayerData data = Sys.data(player);
         boolean first = !claimed(data, floor);
         long xp = reward(data.level, floor, first);
         claim(data, floor);
         if (floor >= FLOORS) {
            LoreEnd.won(player, instance.hunters.size());
         }
         trials(data, floor, instance.came, instance.fell, level.getGameTime() - instance.began);
         Sys.addXp(player, xp);
         boolean chest = chest(instance, level, player, index++, first) != null;
         if (guardian(floor)) {
            GearGrades.bossDrop(player, GearGrades.spireRank(floor));
         }
         player.sendSystemMessage(Component.translatable(chest ? guardian(floor) ? "spire.solo_leveling.cleared.chest" : "spire.solo_leveling.cleared.lift" : first ? "spire.solo_leveling.cleared" : "spire.solo_leveling.cleared.again",
            floor, xp).withColor(guardian(floor) ? 0xAA55FF : 0x9FD8FF));
         level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.7F, 1.3F);
         if (floor >= FLOORS) {
            if (first) {
               data.num("spire.done", 1);
               // the ending: a plain message in the System's box
               PacketDistributor.sendToPlayer(player, new Net.SystemMessage(Net.SystemMessage.SPIRE_DONE, FLOORS, 0));
            }
         } else if (decider(instance, player) != player) {
            player.sendSystemMessage(Component.translatable("spire.solo_leveling.party.wait", decider(instance, player).getDisplayName()).withColor(0x9FD8FF));
         }
      }
      ask(instance, level.getGameTime());
      if (instance.lift != null) {
         Ride.lower(level, floor, instance.lift);
      }
      BlockPos centre = instance.slot.centre();
      level.sendParticles(ParticleTypes.END_ROD, centre.getX() + 0.5, centre.getY() + 1.5, centre.getZ() + 0.5, 50, 0.6, 1.2, 0.6, 0.08);
      if (floor >= FLOORS && worldFirst) {
         KingsBell.last(server);
         Component names = net.minecraft.network.chat.ComponentUtils.formatList(instance.hunters.values(), ServerPlayer::getDisplayName);
         for (ServerPlayer other : server.getPlayerList().getPlayers()) {
            other.sendSystemMessage(Component.translatable("spire.solo_leveling.conquered", names).withColor(0xFFD700));
         }
         level.playSound(null, centre, SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.PLAYERS, 1.0F, 0.6F);
      }
      publish(instance);
   }

   /** The hunter's answer after a clear: on to the next floor, or back to the hall. No answer in time is the hall. */
   private static void answer(ServerPlayer player, int floor, boolean yes) {
      Instance instance = INSTANCES.get(floor);
      if (instance == null || instance.state != CLEARED || floor(player) != floor) {
         return;
      }
      ASKED.remove(player.getUUID());
      answered(player.getUUID());
      Party.Group group = Party.of(player);
      if (yes && group != null && Party.online(group).size() > 1) {
         Runnable again = () -> {
            ServerLevel level = Pocket.level(player.getServer());
            if (level != null) {
               ask(instance, level.getGameTime());
            }
         };
         // the floor stays open while the party answers and the car goes down
         ServerLevel pocket = Pocket.level(player.getServer());
         if (pocket != null) {
            instance.until = Math.max(instance.until, pocket.getGameTime() + 2L * Party.READY_TICKS + 400L);
            publish(instance);
         }
         // a leader who is not on this floor says yes first (owner, 2026-12-26)
         boolean asked = Party.approve(player, Party.FLOOR, floor + 1, "", () -> INSTANCES.get(floor) == instance && instance.state == CLEARED && !instance.closing && floor(player) == floor,
            by -> {
               if (!Party.readyCheck(player, by == null ? null : by.getUUID(), Party.FLOOR, floor + 1, 0, () -> together(player, floor), again)) {
                  player.getServer().execute(again);
               }
            }, again);
         if (!asked) {
            player.getServer().execute(again);
         }
         return;
      }
      if (yes && Ride.deeper(List.of(player), floor + 1, instance.slot.entry())) {
         return;
      }
      leave(player);
      if (!yes || !start(player, floor + 1)) {
         toHall(player);
         player.sendSystemMessage(Component.translatable("spire.solo_leveling.hall", floor, cleared(player), FLOORS).withColor(0x9FD8FF));
      }
   }

   // ---------------------------------------------------------------- the clock

   /** Moves one floor along. */
   private static void step(Instance instance, MinecraftServer server) {
      ServerLevel level = Pocket.level(server);
      if (level == null || !Spire.state(server.overworld()).complete()) {
         for (ServerPlayer player : instance.everyone()) {
            leave(player);
         }
         return;
      }
      BoundingBox box = instance.slot.box();
      BlockPos entry = instance.slot.entry();
      for (ServerPlayer player : instance.everyone()) {
         if (player.hasDisconnected() || player.isRemoved() || !Pocket.is(player.level())) {
            // gone from the game or from the pocket space: off the floor, wherever they are now
            leave(player);
            continue;
         }
         boolean watching = instance.fallen.containsKey(player.getUUID());
         double slack = watching ? 24.0 : 3.0;
         if (player.getX() < box.minX() - slack || player.getX() > box.maxX() + 1 + slack || player.getZ() < box.minZ() - slack || player.getZ() > box.maxZ() + 1 + slack
            || player.getY() < box.minY() - (watching ? 24.0 : 6.0) || player.getY() > box.maxY() + 1 + 24.0) {
            // nobody walks, falls or drifts off a floor
            move(player, level, entry.getX() + 0.5, entry.getY(), entry.getZ() + 0.5, player.getYRot());
         }
      }
      if (INSTANCES.get(instance.floor) != instance) {
         return;
      }
      if (!instance.closing) {
         // a party member who came by a command or a teleport is on the floor like everyone else
         for (ServerPlayer player : List.copyOf(level.players())) {
            if (!IN.containsKey(player.getUUID()) && player.isAlive() && !player.isSpectator() && box.isInside(player.blockPosition())
               && instance.hunters.values().stream().anyMatch(hunter -> Party.sameParty(hunter, player))) {
               admit(instance, player);
               player.sendSystemMessage(Component.translatable("spire.solo_leveling.enter", instance.floor).withColor(0xAA55FF));
               publish(instance);
            }
         }
      }
      if (instance.state == CLEARED) {
         if (level.getGameTime() >= instance.until) {
            instance.closing = true;
            for (ServerPlayer player : instance.everyone()) {
               eject(player, "hall");
            }
         }
         return;
      }
      if (instance.slot.kind() == Pocket.Kind.STRUCTURE) {
         // what the arena brought with it fights at the floor's level too
         for (Entity entity : level.getEntities((Entity)null, AABB.of(box), entity -> entity instanceof Mob && entity instanceof Enemy)) {
            if (!entity.getPersistentData().getBoolean(LEVELLED) && !entity.getPersistentData().getBoolean(TAG)) {
               entity.getPersistentData().putBoolean(LEVELLED, true);
               Mobs.setLevel((Mob)entity, fightLevel(instance.floor));
               CitadelSpoils.deadly((Mob)entity, instance.floor, instance.hunterLevel);
            }
         }
      }
      hold(level, instance.slot.centre());
      boolean lost = false;
      for (Mob mob : List.copyOf(instance.mobs)) {
         if (mob.isAlive()) {
            hold(level, mob.blockPosition());
         } else {
            // one whose land was put away has not been beaten
            lost |= mob.getRemovalReason() != null && mob.getRemovalReason().shouldSave();
            instance.mobs.remove(mob);
         }
      }
      if (lost && instance.mobs.isEmpty()) {
         LOG.warn("[solo_leveling] Floor {}: its creatures were unloaded, not beaten; they are put back", instance.floor);
         begin(instance, level);
         return;
      }
      for (Mob mob : instance.mobs) {
         Fight.company(mob, instance.hunters.size() + instance.fallen.size());
         if (mob.getTarget() == null || !mob.getTarget().isAlive() || mob.getTarget().isSpectator()) {
            ServerPlayer nearest = null;
            for (ServerPlayer player : instance.hunters.values()) {
               if (!player.isCreative() && !player.isSpectator() && (nearest == null || player.distanceToSqr(mob) < nearest.distanceToSqr(mob))) {
                  nearest = player;
               }
            }
            if (nearest != null) {
               mob.setTarget(nearest);
            }
         }
      }
      for (ServerPlayer player : instance.everyone()) {
         PlayerData data = Sys.data(player);
         if (data.num("spire.left") != left(instance) || data.num("spire.now") != instance.floor) {
            publish(instance);
            break;
         }
      }
      if (left(instance) == 0) {
         clear(instance, level);
      }
   }

   /** The fight has moved on to another part of its floor: hunters come in, and the chests are left, there; once it is won, the lift comes down at {@code lift}. */
   static void deepen(int floor, BlockPos entry, BlockPos centre, BlockPos lift) {
      Instance instance = INSTANCES.get(floor);
      if (instance != null) {
         instance.lift = lift;
         instance.slot = new Pocket.Slot(floor, instance.slot.kind(), instance.slot.box(), entry, centre, instance.slot.spawns());
      }
   }

   /** The car has come down to the next floor with this hunter. */
   static void onward(ServerPlayer player, int floor) {
      leave(player);
      if (!start(player, floor)) {
         toHall(player);
      }
   }

   /** The hunters who are fighting on or have cleared this floor, without the fallen. */
   static List<ServerPlayer> hunters(int floor) {
      Instance instance = INSTANCES.get(floor);
      return instance == null ? List.of() : List.copyOf(instance.hunters.values());
   }

   static boolean built(int floor) {
      return BUILT.containsKey(floor);
   }

   /** Runs the player's floor one step right now (tests). */
   static void stepNow(ServerPlayer player) {
      Instance instance = INSTANCES.get(floor(player));
      if (instance != null) {
         step(instance, player.getServer());
      }
   }

   /** Ends the wait after a clear now (tests). */
   static void skipRest(ServerPlayer player) {
      Instance instance = INSTANCES.get(floor(player));
      if (instance != null && instance.state == CLEARED) {
         instance.until = 0L;
      }
   }

   /** The creatures on the player's floor right now (tests). */
   static List<Mob> mobs(ServerPlayer player) {
      Instance instance = INSTANCES.get(floor(player));
      return instance == null ? List.of() : List.copyOf(instance.mobs);
   }

   /**
    * For /system spire stats (play tests): what holds the player's floor, one line for each kind of creature. Attack is
    * its plain blow with its level counted in, before the hunter's armour; single attacks multiply it.
    */
   static List<String> stats(ServerPlayer player) {
      java.util.Map<String, Integer> count = new java.util.LinkedHashMap<>();
      java.util.Map<String, Mob> one = new HashMap<>();
      for (Mob mob : mobs(player)) {
         if (mob.isAlive()) {
            String key = mob.getName().getString();
            count.merge(key, 1, Integer::sum);
            one.putIfAbsent(key, mob);
         }
      }
      List<String> lines = new ArrayList<>();
      count.forEach((name, n) -> {
         Mob mob = one.get(name);
         var blow = mob.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE);
         int level = Mobs.level(mob);
         lines.add(String.format(java.util.Locale.ROOT, "%d x %s: level %d, health %,.0f of %,.0f, attack %.1f, defence %.0f%%, armour %.0f", n, name, level,
            mob.getHealth(), mob.getMaxHealth(), blow == null ? 0.0 : blow.getValue(), Mobs.defence(level) * 100.0, (double)mob.getArmorValue()));
      });
      return lines;
   }

   /** The place built for a floor, or null (tests). */
   static Pocket.Slot slot(int floor) {
      return BUILT.get(floor);
   }

   /** Wipes every empty floor's place: after {@link #WIPE_AFTER}, or right now. */
   static void wipeEmpty(MinecraftServer server, boolean now) {
      ServerLevel level = Pocket.level(server);
      if (level == null) {
         return;
      }
      long time = server.overworld().getGameTime();
      for (Map.Entry<Integer, Long> entry : List.copyOf(EMPTY.entrySet())) {
         int floor = entry.getKey();
         if (!now && time - entry.getValue() < WIPE_AFTER) {
            continue;
         }
         EMPTY.remove(floor);
         Pocket.Slot slot = BUILT.remove(floor);
         if (slot != null) {
            Pocket.wipe(level, floor, slot.box(), () -> forget(server, floor));
            if (now) {
               Pocket.finish(floor);
            }
         }
      }
   }

   private static void forget(MinecraftServer server, int floor) {
      Halls.gone(floor);
      Progress progress = progress(server);
      if (progress.built.remove(floor) != null) {
         progress.setDirty();
      }
   }

   // ---------------------------------------------------------------- events

   @SubscribeEvent
   public static void onServerTick(ServerTickEvent.Post event) {
      MinecraftServer server = event.getServer();
      Pocket.tick();
      Halls.tick();
      for (Instance instance : List.copyOf(INSTANCES.values())) {
         if (instance.stage != null) {
            instance.stage.tick();
         }
      }
      if (server.getTickCount() % 10 == 0) {
         for (Instance instance : List.copyOf(INSTANCES.values())) {
            if (INSTANCES.get(instance.floor) == instance) {
               step(instance, server);
            }
         }
      }
      if (server.getTickCount() % 20 == 0) {
         strays(server);
      }
      if (server.getTickCount() % 100 == 0 && !EMPTY.isEmpty()) {
         wipeEmpty(server, false);
      }
   }

   /** Whoever is left in the pocket space with no floor being fought or rested on round them goes back to the hall, before the void has them. */
   private static void strays(MinecraftServer server) {
      ServerLevel level = Pocket.level(server);
      if (level == null) {
         return;
      }
      for (ServerPlayer player : List.copyOf(level.players())) {
         if (player instanceof net.neoforged.neoforge.common.util.FakePlayer || player.isCreative() || player.isSpectator() || !player.isAlive()
            || IN.containsKey(player.getUUID()) || INSTANCES.containsKey(Pocket.floorAt(level, player.getBlockX())) && player.getY() > level.getMinBuildHeight()) {
            continue;
         }
         player.removeEffect(net.minecraft.world.effect.MobEffects.LEVITATION);
         toHall(player);
      }
   }

   /** Floors left standing by the last run of the server are wiped: nothing of a floor outlasts a restart. */
   @SubscribeEvent
   public static void onServerStarted(net.neoforged.neoforge.event.server.ServerStartedEvent event) {
      MinecraftServer server = event.getServer();
      INSTANCES.clear();
      IN.clear();
      BUILT.clear();
      EMPTY.clear();
      AT_MENU.clear();
      FloorMenu.reset();
      WAITING.clear();
      Pocket.reset();
      Halls.reset();
      ServerLevel level = Pocket.level(server);
      if (level == null) {
         return;
      }
      for (Map.Entry<Integer, int[]> entry : Map.copyOf(progress(server).built).entrySet()) {
         int[] box = entry.getValue();
         int floor = entry.getKey();
         Pocket.wipe(level, floor, new BoundingBox(box[0], box[1], box[2], box[3], box[4], box[5]), () -> forget(server, floor));
      }
   }

   /** Standing on the dais in the hall opens the floor menu. */
   @SubscribeEvent
   public static void onPlayerTick(PlayerTickEvent.Post event) {
      if (!(event.getEntity() instanceof ServerPlayer player) || player.tickCount % 10 != 5 || player instanceof net.neoforged.neoforge.common.util.FakePlayer) {
         return;
      }
      if (IN.containsKey(player.getUUID())) {
         return;
      }
      unpublish(player);
      if (Math.abs(player.getX()) > 3.0 || Math.abs(player.getZ()) > 3.0) {
         AT_MENU.remove(player.getUUID());
      }
      if (Math.abs(player.getX()) > 3.0 || Math.abs(player.getZ()) > 3.0 || player.isSpectator() || player.isCreative() || !player.isAlive() || player.isShiftKeyDown()
         || player.level().dimension() != Level.OVERWORLD) {
         return;
      }
      Spire.State spire = Spire.state(player.getServer().overworld());
      if (!spire.complete() || !onDais(player, spire) || Spire.car(player.serverLevel()) || player.level().getGameTime() < Sys.data(player).time("spire.rest")) {
         return;
      }
      // the dais shows the menu once each time a hunter steps onto it
      if (AT_MENU.add(player.getUUID())) {
         showMenu(player);
      }
   }

   /**
    * Nobody dies on a floor: a hunter who falls watches until it ends, and when nobody is left standing everyone is
    * returned to the hall.
    */
   @SubscribeEvent(priority = EventPriority.HIGHEST)
   public static void onDeath(LivingDeathEvent event) {
      if (!(event.getEntity() instanceof ServerPlayer player)) {
         return;
      }
      Instance instance = INSTANCES.get(floor(player));
      if (instance == null) {
         return;
      }
      event.setCanceled(true);
      revive(player);
      if (instance.hunters.remove(player.getUUID()) == null) {
         return;
      }
      instance.fallen.put(player.getUUID(), player);
      instance.fell |= instance.state == FIGHT;
      if (instance.hunters.isEmpty() && instance.state == FIGHT) {
         fail(instance, player.getServer());
         return;
      }
      if (instance.state == FIGHT) {
         Sys.data(player).num("spire.mode", player.gameMode.getGameModeForPlayer().getId() + 1);
         player.setGameMode(GameType.SPECTATOR);
         player.sendSystemMessage(Component.translatable("spire.solo_leveling.down", instance.floor).withColor(0xFF5555));
      } else {
         // the fight was already won: nothing to watch
         instance.fallen.remove(player.getUUID());
         instance.hunters.put(player.getUUID(), player);
      }
   }

   @SubscribeEvent
   public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
      if (event.getEntity() instanceof ServerPlayer player) {
         leave(player);
         AT_MENU.remove(player.getUUID());
      }
   }

   /** A hunter who left the game on a floor wakes in the hall. */
   @SubscribeEvent
   public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
      if (!(event.getEntity() instanceof ServerPlayer player) || player instanceof net.neoforged.neoforge.common.util.FakePlayer) {
         return;
      }
      restore(player);
      unpublish(player);
      if (player.level().dimension() == Pocket.DIMENSION && !player.isCreative() && !IN.containsKey(player.getUUID())) {
         toHall(player);
      }
   }

   /** Spire creatures left in the world by a crash don't come back. */
   @SubscribeEvent
   public static void onJoin(EntityJoinLevelEvent event) {
      Entity entity = event.getEntity();
      if (event.loadedFromDisk() && entity instanceof Mob && entity.getPersistentData().getBoolean(TAG)) {
         event.setCanceled(true);
      }
   }

   /** True for a block a hunter may not break or place in the pocket space: a floor's edge, or anything off a floor. */
   static boolean guarded(Level level, BlockPos pos) {
      if (!(level instanceof ServerLevel server) || server.dimension() != Pocket.DIMENSION) {
         return false;
      }
      Pocket.Slot slot = BUILT.get(Pocket.floorAt(server, pos.getX()));
      return slot == null || slot.edge(pos);
   }

   @SubscribeEvent
   public static void onBreak(BlockEvent.BreakEvent event) {
      if (event.getPlayer().isCreative() || !(event.getLevel() instanceof Level level)) {
         return;
      }
      if (guarded(level, event.getPos()) || lockedFor(level, event.getPos(), event.getPlayer())) {
         event.setCanceled(true);
      }
   }

   @SubscribeEvent
   public static void onPlace(BlockEvent.EntityPlaceEvent event) {
      if (event.getEntity() instanceof Player player && player.isCreative()) {
         return;
      }
      if (event.getLevel() instanceof Level level && guarded(level, event.getPos())) {
         event.setCanceled(true);
      }
   }

   @SubscribeEvent
   public static void onExplosion(ExplosionEvent.Detonate event) {
      Level level = event.getLevel();
      if (level.dimension() == Pocket.DIMENSION) {
         event.getAffectedBlocks().removeIf(pos -> guarded(level, pos) || level.getBlockEntity(pos) != null && level.getBlockEntity(pos).getPersistentData().hasUUID(OWNER));
      }
   }

   /** A cleared floor's chest opens only for the hunter it was left for. */
   @SubscribeEvent
   public static void onOpen(PlayerInteractEvent.RightClickBlock event) {
      if (event.getLevel().isClientSide()) {
         return;
      }
      if (event.getEntity().isCreative() || !lockedFor(event.getLevel(), event.getPos(), event.getEntity())) {
         Instance instance = event.getLevel().dimension() == Pocket.DIMENSION && event.getEntity() instanceof ServerPlayer player ? INSTANCES.get(floor(player)) : null;
         if (instance != null) {
            // opened: what they leave in it now is left on purpose
            instance.unopened.remove(event.getEntity().getUUID(), event.getPos());
         }
         return;
      }
      event.setCanceled(true);
      Sys.overlay(event.getEntity(), Component.translatable("spire.solo_leveling.chest.other").withColor(0xFF5555));
   }
}
