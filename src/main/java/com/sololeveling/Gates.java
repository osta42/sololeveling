package com.sololeveling;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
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
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * Gates (RAIDS.md, "Gates", locked 2026-12-17): sealed raids of our own, rarer the higher the rank. The finder walks up
 * to a gate and opens it; the party gets a ready prompt with a countdown; those who accept are taken in and the gate
 * seals until its Gate Lord is dead or every hunter inside has fallen. One party per gate, solo allowed, no entry cost.
 *
 * <p>Win: spectators are revived, everyone agrees to the exit prompt, XP is split between the participants and everyone
 * returns to where they accepted. Wipe: everyone is rewound to their entry state (inventory, XP, data), the gate is lost
 * and each participant is banned from its tier until two gates of the tier below are cleared (see {@link GateRecord}).
 *
 * <p>Built: the roll (environment, clear, twist, see {@link GateRoll}), the prompt and countdown, the seal, the rewind,
 * the ban and tally, the exit prompt, the XP split, the blocks inside (ender chests, teleport items, backpacks, breaking
 * and placing). Not built: gates generating with the world (the only way in now is {@code /system gate}), the arena as a
 * sealed pocket (the fight is on open ground beside the entrance), the clear conditions other than purge, twist effects,
 * spoils, rarity by rank, and the pause of Jobs+ and Puffish gains (use {@link #inside}).
 */
public final class Gates {
   /** How long a gate nobody steps into waits before it breaks. */
   public static final long WAIT = 20L * 60L * 8L;
   /** How long the exit prompt waits; a hunter who never answers counts as agreed when it runs out. */
   public static final int EXIT_TICKS = 20 * 60 * 5;
   public static final int WAVES = 4;
   public static final int RED_WAVES = 6;
   public static final double ENTER_RADIUS = 2.5;
   /** Past this from the entrance a hunter is taken back: the gate is sealed. */
   public static final double LEASH = 48.0;
   public static final float HIGHER_RANK_CHANCE = 0.15F;
   public static final float RED_CHANCE = 0.06F;
   public static final int WAITING = 1;
   public static final int ACTIVE = 2;
   public static final int PROMPTING = 3;
   public static final int EXITING = 4;
   private static final String TAG = "sl_gate";

   /** A hunter inside: what they had at entry and where they stand in it. */
   private static final class Hunter {
      final UUID id;
      final Rank rank;
      final CompoundTag snap;
      final GameType prior;
      boolean fallen;
      boolean agreed;
      /** Set when the gate was lost, so a hunter who settles later is rewound rather than sent home. */
      boolean wiped;
      long share;
      ListTag deathInv;
      int deathXpLevel;
      float deathXpProgress;
      int deathXpTotal;

      Hunter(UUID id, Rank rank, CompoundTag snap, GameType prior) {
         this.id = id;
         this.rank = rank;
         this.snap = snap;
         this.prior = prior;
      }
   }

   private static final class Gate {
      final ServerLevel level;
      final Vec3 at;
      final Rank rank;
      final boolean red;
      final boolean outranks;
      final GateRoll.Roll roll;
      final UUID finder;
      final int hunterLevel;
      final Map<UUID, Hunter> hunters = new LinkedHashMap<>();
      final List<UUID> asked = new ArrayList<>();
      final Map<UUID, Boolean> answers = new HashMap<>();
      final List<Mob> mobs = new ArrayList<>();
      Party.Group group;
      int state = WAITING;
      int wave;
      long until;
      int left = -1;
      boolean denied;

      Gate(ServerLevel level, Vec3 at, Rank rank, boolean red, boolean outranks, GateRoll.Roll roll, UUID finder, int hunterLevel) {
         this.level = level;
         this.at = at;
         this.rank = rank;
         this.red = red;
         this.outranks = outranks;
         this.roll = roll;
         this.finder = finder;
         this.hunterLevel = hunterLevel;
      }

      int waves() {
         return this.red ? RED_WAVES : WAVES;
      }
   }

   /** Open gates, waiting or running. */
   private static final List<Gate> GATES = new ArrayList<>();
   /** Hunters whose gate ended while they were offline; settled when they log back in. */
   private static final Map<UUID, Hunter> SETTLE = new HashMap<>();
   private static final String[] KEPT = {"gate.", "party.", "summon."};

   private Gates() {
   }

   /** The gate's rank: the hunter's own, or with a low enough roll the one above. */
   public static Rank rankFor(int hunterLevel, float roll) {
      Rank own = Rank.of(hunterLevel);
      Rank[] ranks = Rank.values();
      return roll < HIGHER_RANK_CHANCE && own.ordinal() < ranks.length - 1 ? ranks[own.ordinal() + 1] : own;
   }

   /** The level of the gate's creatures in a wave (from 1); its lord is six above the last wave. */
   public static int mobLevel(int hunterLevel, Rank rank, int wave, boolean lord) {
      return Math.clamp(Math.max(hunterLevel, rank.level) + wave + (lord ? 6 : 0), 1, Mobs.MAX_LEVEL);
   }

   public static int waveSize(Rank rank, int wave) {
      return 3 + rank.ordinal() / 2 + wave / 2;
   }

   /** XP for clearing it: 80% of a level, half again if it outranked the hunter, double if it was red. */
   public static long reward(int hunterLevel, boolean outranks, boolean red) {
      return Math.round(Sys.rewardBasis(hunterLevel) * 0.8 * (outranks ? 1.5 : 1.0) * (red ? 2.0 : 1.0));
   }

   /** The gate state the hunter's HUD shows: the gate they are inside, or the one they opened; 0 for neither. */
   public static int state(ServerPlayer player) {
      Gate gate = inGate(player.getUUID());
      if (gate != null) {
         return gate.state;
      }
      gate = ownGate(player.getUUID());
      return gate == null ? 0 : gate.state;
   }

   /** True while the hunter is inside a gate: the place where ender chests, teleport items and block changes are stopped. */
   public static boolean inside(ServerPlayer player) {
      return inGate(player.getUUID()) != null;
   }

   static List<EntityType<? extends Mob>> pool(Rank rank) {
      return switch (rank) {
         case E, D -> List.of(EntityType.ZOMBIE, EntityType.SKELETON, EntityType.SPIDER, EntityType.HUSK);
         case C -> List.of(EntityType.HUSK, EntityType.STRAY, EntityType.CAVE_SPIDER, EntityType.PILLAGER);
         case B -> List.of(EntityType.STRAY, EntityType.BOGGED, EntityType.VINDICATOR, EntityType.WITCH);
         case A -> List.of(EntityType.VINDICATOR, EntityType.WITHER_SKELETON, EntityType.BLAZE, EntityType.PIGLIN_BRUTE);
         case S -> List.of(EntityType.WITHER_SKELETON, EntityType.BLAZE, EntityType.PIGLIN_BRUTE, EntityType.EVOKER);
      };
   }

   /** A hunt target (or from rank A a calamity, when the pack has any), for code that still wants a random lord. */
   static EntityType<?> lordType(ServerLevel level, Rank rank) {
      List<EntityType<?>> types = new ArrayList<>();
      var tag = rank.ordinal() >= Rank.A.ordinal() ? Hunts.CALAMITIES : Hunts.TARGETS;
      for (Holder<EntityType<?>> holder : level.registryAccess().registryOrThrow(Registries.ENTITY_TYPE).getTagOrEmpty(tag)) {
         types.add(holder.value());
      }
      if (types.isEmpty()) {
         for (Holder<EntityType<?>> holder : level.registryAccess().registryOrThrow(Registries.ENTITY_TYPE).getTagOrEmpty(Hunts.TARGETS)) {
            types.add(holder.value());
         }
      }
      return types.isEmpty() ? EntityType.RAVAGER : types.get(level.getRandom().nextInt(types.size()));
   }

   /** Puts a gate down near the player (the {@code /system gate} path until gates generate with the world). False if there was no place. */
   public static boolean open(ServerPlayer player, boolean forceRed) {
      BlockPos spot = Hunts.findSpot(player.serverLevel(), player);
      if (spot == null) {
         return false;
      }
      var random = player.getRandom();
      int hunterLevel = Sys.data(player).level;
      Rank rank = rankFor(hunterLevel, random.nextFloat());
      openAt(player, Vec3.atBottomCenterOf(spot), rank, forceRed || random.nextFloat() < RED_CHANCE, rank != Rank.of(hunterLevel));
      return true;
   }

   public static void openAt(ServerPlayer player, Vec3 at, Rank rank, boolean red, boolean outranks) {
      close(player);
      ServerLevel level = player.serverLevel();
      Gate gate = new Gate(level, at, rank, red, outranks, GateRoll.roll(rank, level.getRandom()), player.getUUID(), Sys.data(player).level);
      gate.until = level.getGameTime() + WAIT;
      GATES.add(gate);
      track(player);
      publishTo(gate, player, WAITING);
      int blocks = (int)Math.round(Math.sqrt(player.distanceToSqr(at)));
      player.sendSystemMessage(Component.translatable(red ? "gate.solo_leveling.open.red" : "gate.solo_leveling.open", rank.name(), blocks,
         Component.translatable("hunt.solo_leveling.compass." + Hunts.compass(player.getX(), player.getZ(), at.x, at.z)), WAIT / 1200L)
         .withColor((red ? 0xFFFF4040 : rank.color) & 0xFFFFFF));
      level.playSound(null, at.x, at.y, at.z, SoundEvents.END_PORTAL_SPAWN, SoundSource.HOSTILE, 0.6F, red ? 0.6F : 1.0F);
   }

   /** Takes back the gate the player opened, if it has not been entered. Gates a hunter is inside are not touched. */
   public static void close(ServerPlayer player) {
      Gate gate = ownGate(player.getUUID());
      if (gate != null) {
         GATES.remove(gate);
         unpublish(player);
      }
   }

   // ---------------------------------------------------------------- lookups and the HUD

   private static Gate inGate(UUID id) {
      for (Gate gate : GATES) {
         if (gate.hunters.containsKey(id)) {
            return gate;
         }
      }
      return null;
   }

   /** A gate the player opened and nobody has entered yet (waiting or prompting). */
   private static Gate ownGate(UUID id) {
      for (Gate gate : GATES) {
         if (gate.finder.equals(id) && (gate.state == WAITING || gate.state == PROMPTING)) {
            return gate;
         }
      }
      return null;
   }

   /** The player object a gate last saw for each hunter, so a hunter is found even outside the server's player list. */
   private static final Map<UUID, ServerPlayer> REFS = new HashMap<>();

   private static ServerPlayer online(ServerLevel level, UUID id) {
      ServerPlayer known = REFS.get(id);
      if (known != null && !known.hasDisconnected()) {
         return known;
      }
      var server = level.getServer();
      return server == null ? null : server.getPlayerList().getPlayer(id);
   }

   private static void track(ServerPlayer player) {
      REFS.put(player.getUUID(), player);
   }

   private static void publishTo(Gate gate, ServerPlayer player, int state) {
      PlayerData data = Sys.data(player);
      data.num("gate.state", state);
      data.num("gate.rank", gate.rank.ordinal());
      data.num("gate.red", gate.red ? 1 : 0);
      data.num("gate.wave", gate.wave);
      data.num("gate.waves", gate.waves());
      data.num("gate.left", gate.mobs.size());
      data.num("gate.env", gate.roll.environment().ordinal());
      data.num("gate.twist", gate.roll.twist().ordinal());
      data.num("gate.x", (int)Math.floor(gate.at.x));
      data.num("gate.z", (int)Math.floor(gate.at.z));
      data.time("gate.until", gate.until);
      player.syncData(SoloLeveling.DATA);
   }

   private static void publishAll(Gate gate) {
      for (Hunter hunter : gate.hunters.values()) {
         ServerPlayer player = online(gate.level, hunter.id);
         if (player != null) {
            publishTo(gate, player, ACTIVE);
         }
      }
   }

   private static void unpublish(ServerPlayer player) {
      PlayerData data = Sys.data(player);
      if (data.num("gate.state") != 0) {
         data.num("gate.state", 0);
         player.syncData(SoloLeveling.DATA);
      }
   }

   // ---------------------------------------------------------------- snapshot and rewind

   private static boolean kept(String key) {
      for (String prefix : KEPT) {
         if (key.startsWith(prefix)) {
            return true;
         }
      }
      return false;
   }

   /** Everything a wipe puts back: inventory, vanilla XP, System level, XP, points, stats, mana and the rest of the data. */
   static CompoundTag snapshot(ServerPlayer player) {
      PlayerData data = Sys.data(player);
      CompoundTag tag = new CompoundTag();
      ListTag inventory = new ListTag();
      player.getInventory().save(inventory);
      tag.put("inv", inventory);
      tag.putInt("xpl", player.experienceLevel);
      tag.putFloat("xpp", player.experienceProgress);
      tag.putInt("xpt", player.totalExperience);
      tag.putInt("lvl", data.level);
      tag.putLong("xp", data.xp);
      tag.putInt("points", data.points);
      tag.putFloat("mana", data.mana);
      tag.putIntArray("stats", data.stats.clone());
      CompoundTag extra = new CompoundTag();
      for (String key : data.extra.getAllKeys()) {
         if (!kept(key)) {
            extra.put(key, data.extra.get(key).copy());
         }
      }
      tag.put("extra", extra);
      return tag;
   }

   /** Puts a snapshot back. Gate, party and summon records are kept as they are now. */
   static void restore(ServerPlayer player, CompoundTag tag) {
      PlayerData data = Sys.data(player);
      player.getInventory().clearContent();
      player.getInventory().load(tag.getList("inv", Tag.TAG_COMPOUND));
      player.experienceLevel = tag.getInt("xpl");
      player.experienceProgress = tag.getFloat("xpp");
      player.totalExperience = tag.getInt("xpt");
      data.level = tag.getInt("lvl");
      data.xp = tag.getLong("xp");
      data.points = tag.getInt("points");
      data.mana = tag.getFloat("mana");
      int[] stats = tag.getIntArray("stats");
      if (stats.length == data.stats.length) {
         System.arraycopy(stats, 0, data.stats, 0, stats.length);
      }
      for (String key : new ArrayList<>(data.extra.getAllKeys())) {
         if (!kept(key)) {
            data.extra.remove(key);
         }
      }
      CompoundTag extra = tag.getCompound("extra");
      for (String key : extra.getAllKeys()) {
         data.extra.put(key, extra.get(key).copy());
      }
      player.syncData(SoloLeveling.DATA);
   }

   private static void revive(ServerPlayer player, Hunter hunter) {
      if (player.gameMode.getGameModeForPlayer() == GameType.SPECTATOR) {
         player.setGameMode(hunter.prior);
      }
      player.setHealth(player.getMaxHealth());
      hunter.fallen = false;
   }

   /** The gate's record is cleared from the player's data and they go back where they accepted. */
   private static void returnHome(ServerPlayer player, Hunter hunter) {
      player.setGameMode(hunter.prior);
      Party.sendBack(player);
      PlayerData data = Sys.data(player);
      data.extra.remove("gate.snap");
      data.num("gate.in", 0);
      if (hunter.share > 0L) {
         Sys.addXp(player, hunter.share);
         hunter.share = 0L;
      }
      unpublish(player);
      player.syncData(SoloLeveling.DATA);
   }

   /** A wipe, applied to one hunter: rewound, banned from the tier, one more on the tally. */
   private static void applyWipe(ServerPlayer player, Hunter hunter) {
      restore(player, hunter.snap);
      PlayerData data = Sys.data(player);
      GateRecord.tally(data);
      GateRecord.ban(data, hunter.rank);
      player.setGameMode(hunter.prior);
      player.setHealth(player.getMaxHealth());
      Party.sendBack(player);
      data.extra.remove("gate.snap");
      data.num("gate.in", 0);
      unpublish(player);
      player.syncData(SoloLeveling.DATA);
      player.sendSystemMessage(Component.translatable("gate.solo_leveling.wiped", hunter.rank.name(), GateRecord.fails(data))
         .withColor(0xFF5555));
   }

   // ---------------------------------------------------------------- opening and the prompt

   private static void activate(Gate gate, ServerPlayer finder) {
      PlayerData data = Sys.data(finder);
      if (GateRecord.banned(data, gate.rank)) {
         if (!gate.denied) {
            gate.denied = true;
            finder.sendSystemMessage(Component.translatable("gate.solo_leveling.banned", gate.rank.name()).withColor(0xFF5555));
         }
         return;
      }
      if (inGate(finder.getUUID()) != null) {
         return;
      }
      gate.group = Party.of(finder);
      gate.asked.clear();
      gate.answers.clear();
      if (gate.group != null) {
         for (ServerPlayer member : Party.online(gate.group)) {
            if (member == finder || Party.spectating(member) || inGate(member.getUUID()) != null || GateRecord.banned(Sys.data(member), gate.rank)) {
               continue;
            }
            if (Party.inCrown(member.level(), member.getX(), member.getZ()) != Party.inCrown(finder.level(), finder.getX(), finder.getZ())) {
               continue;
            }
            gate.asked.add(member.getUUID());
         }
      }
      if (gate.asked.isEmpty()) {
         enter(gate, List.of(finder.getUUID()));
         return;
      }
      gate.state = PROMPTING;
      gate.until = gate.level.getGameTime() + Party.READY_TICKS;
      String who = finder.getGameProfile().getName();
      for (UUID id : gate.asked) {
         ServerPlayer member = online(gate.level, id);
         if (member != null) {
            Party.prompt(member, Party.PROMPT_READY, Party.GATE, 0, gate.rank.ordinal(), Party.READY_TICKS, who,
               (player, yes) -> answer(gate, id, Boolean.TRUE.equals(yes)));
         }
      }
      finder.sendSystemMessage(Component.translatable("gate.solo_leveling.asked", gate.asked.size()).withColor(gate.rank.color & 0xFFFFFF));
      publishTo(gate, finder, PROMPTING);
   }

   private static void answer(Gate gate, UUID id, boolean yes) {
      if (GATES.contains(gate) && gate.state == PROMPTING) {
         gate.answers.put(id, yes);
      }
   }

   /** Takes in the finder and whoever accepted: records where each stood, moves them to the gate and seals it. */
   private static void enter(Gate gate, List<UUID> accepted) {
      gate.state = ACTIVE;
      if (gate.group != null) {
         Party.engage(gate.group);
      }
      int index = 0;
      for (UUID id : accepted) {
         ServerPlayer player = online(gate.level, id);
         if (player == null) {
            continue;
         }
         Hunter hunter = new Hunter(id, gate.rank, snapshot(player), player.gameMode.getGameModeForPlayer());
         gate.hunters.put(id, hunter);
         track(player);
         PlayerData data = Sys.data(player);
         data.extra.put("gate.snap", hunter.snap);
         data.num("gate.in", 1);
         player.stopRiding();
         double angle = Math.PI * 2.0 * index / Math.max(1, accepted.size());
         Vec3 spot = ground(gate.level, gate.at.x + Math.cos(angle) * 2.5, gate.at.y, gate.at.z + Math.sin(angle) * 2.5, gate.at);
         Party.accept(player, gate.level, spot.x, spot.y, spot.z);
         player.sendSystemMessage(Component.translatable("gate.solo_leveling.entered", gate.rank.name()));
         index++;
      }
      nextWave(gate);
   }

   // ---------------------------------------------------------------- creatures

   private static Mob spawn(Gate gate, EntityType<?> type, int index, int size, int mobLevel) {
      ServerLevel level = gate.level;
      if (!(type.create(level) instanceof Mob mob)) {
         return null;
      }
      double angle = Math.PI * 2.0 * index / Math.max(1, size) + level.getRandom().nextDouble() * 0.5;
      double radius = 4.0 + level.getRandom().nextDouble() * 4.0;
      Vec3 spot = ground(level, gate.at.x + Math.cos(angle) * radius, gate.at.y, gate.at.z + Math.sin(angle) * radius, gate.at);
      mob.moveTo(spot.x, spot.y, spot.z, level.getRandom().nextFloat() * 360.0F, 0.0F);
      mob.finalizeSpawn(level, level.getCurrentDifficultyAt(mob.blockPosition()), MobSpawnType.EVENT, null);
      mob.getPersistentData().putBoolean(TAG, true);
      mob.setPersistenceRequired();
      mob.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, MobEffectInstance.INFINITE_DURATION, 0, false, false));
      level.addFreshEntity(mob);
      Mobs.setLevel(mob, mobLevel);
      ServerPlayer target = target(gate);
      mob.setTarget(target);
      level.sendParticles(ParticleTypes.REVERSE_PORTAL, spot.x, spot.y + 1.0, spot.z, 30, 0.3, 0.8, 0.3, 0.05);
      return mob;
   }

   /** Someone inside who can be fought: alive, not fallen, online. Null when there is nobody. */
   private static ServerPlayer target(Gate gate) {
      for (Hunter hunter : gate.hunters.values()) {
         ServerPlayer player = online(gate.level, hunter.id);
         if (player != null && player.isAlive() && !hunter.fallen && !player.isCreative()) {
            return player;
         }
      }
      return null;
   }

   private static Vec3 ground(ServerLevel level, double x, double y, double z, Vec3 fallback) {
      BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
      int bx = (int)Math.floor(x);
      int bz = (int)Math.floor(z);
      for (int dy = 4; dy >= -6; dy--) {
         int by = (int)Math.floor(y) + dy;
         if (level.getBlockState(pos.set(bx, by - 1, bz)).blocksMotion() && !level.getBlockState(pos.set(bx, by, bz)).blocksMotion()
            && !level.getBlockState(pos.set(bx, by + 1, bz)).blocksMotion()) {
            return new Vec3(bx + 0.5, by, bz + 0.5);
         }
      }
      return fallback;
   }

   private static void nextWave(Gate gate) {
      gate.wave++;
      gate.mobs.clear();
      GateRoll.Environment environment = gate.roll.environment();
      List<EntityType<? extends Mob>> pool = environment.pool;
      int size = waveSize(gate.rank, gate.wave);
      boolean last = gate.wave == gate.waves();
      for (int i = 0; i < size; i++) {
         Mob mob = spawn(gate, pool.get(gate.level.getRandom().nextInt(pool.size())), i, size, mobLevel(gate.hunterLevel, gate.rank, gate.wave, false));
         if (mob != null) {
            gate.mobs.add(mob);
         }
      }
      if (last) {
         Mob lord = spawn(gate, environment.lord, 0, 1, mobLevel(gate.hunterLevel, gate.rank, gate.wave, true));
         if (lord != null) {
            AttributeInstance health = lord.getAttribute(Attributes.MAX_HEALTH);
            if (health != null) {
               health.setBaseValue(health.getBaseValue() * 2.0);
               lord.setHealth(lord.getMaxHealth());
            }
            Affixes.apply(lord, Affixes.pick(gate.red ? 3 : 2, gate.level.getRandom()));
            lord.setCustomName(Component.translatable("gate.solo_leveling.lord", environment.lord.getDescription())
               .withColor((gate.red ? 0xFFFF4040 : gate.rank.color) & 0xFFFFFF));
            lord.setCustomNameVisible(true);
            lord.setGlowingTag(true);
            gate.mobs.add(lord);
         }
      }
      gate.level.playSound(null, gate.at.x, gate.at.y, gate.at.z, SoundEvents.RAID_HORN.value(), SoundSource.HOSTILE, 24.0F, 0.8F + 0.1F * gate.wave);
      for (Hunter hunter : gate.hunters.values()) {
         ServerPlayer player = online(gate.level, hunter.id);
         if (player != null) {
            Sys.overlay(player, Component.translatable(last ? "gate.solo_leveling.wave.last" : "gate.solo_leveling.wave", gate.wave, gate.waves()));
         }
      }
      publishAll(gate);
   }

   /** A gate nobody entered breaks: one wave comes out with no reward behind it, and the gate is gone. */
   private static void dungeonBreak(Gate gate) {
      gate.wave = 1;
      List<EntityType<? extends Mob>> pool = gate.roll.environment().pool;
      int size = waveSize(gate.rank, 2);
      for (int i = 0; i < size; i++) {
         Mob mob = spawn(gate, pool.get(gate.level.getRandom().nextInt(pool.size())), i, size, mobLevel(gate.hunterLevel, gate.rank, 2, false));
         if (mob != null) {
            // these are loose in the world now: no longer the gate's to take back
            mob.getPersistentData().remove(TAG);
         }
      }
      ServerPlayer finder = online(gate.level, gate.finder);
      if (finder != null) {
         finder.sendSystemMessage(Component.translatable("gate.solo_leveling.break", gate.rank.name()).withColor(0xFF5555));
      }
      gate.level.playSound(null, gate.at.x, gate.at.y, gate.at.z, SoundEvents.WITHER_SPAWN, SoundSource.HOSTILE, 0.5F, 1.4F);
   }

   // ---------------------------------------------------------------- inside the gate

   /** A hunter inside is taken back to the entrance if they wander past the leash. */
   private static void recall(ServerPlayer player, Gate gate) {
      player.teleportTo(gate.level, gate.at.x, gate.at.y, gate.at.z, player.getYRot(), player.getXRot());
   }

   /** Ends the fight one way or the other. True when the gate is over (wiped). */
   private static boolean fight(Gate gate, long now) {
      int alive = 0;
      for (Hunter hunter : gate.hunters.values()) {
         ServerPlayer player = online(gate.level, hunter.id);
         if (player == null) {
            hunter.fallen = true;
            continue;
         }
         if (player.isAlive() && !hunter.fallen) {
            alive++;
            if (player.distanceToSqr(gate.at) > LEASH * LEASH) {
               recall(player, gate);
            }
         }
      }
      if (alive == 0) {
         wipe(gate);
         return true;
      }
      gate.mobs.removeIf(mob -> !mob.isAlive());
      ServerPlayer target = target(gate);
      for (Mob mob : gate.mobs) {
         if ((mob.getTarget() == null || !mob.getTarget().isAlive()) && target != null) {
            mob.setTarget(target);
         }
      }
      if (gate.mobs.size() != gate.left) {
         gate.left = gate.mobs.size();
         publishAll(gate);
      }
      if (!gate.mobs.isEmpty()) {
         return false;
      }
      if (gate.wave < gate.waves()) {
         nextWave(gate);
         return false;
      }
      clear(gate);
      return false;
   }

   /** The gate's end in a wipe: everyone rewound, the gate lost. */
   private static void wipe(Gate gate) {
      for (Hunter hunter : gate.hunters.values()) {
         ServerPlayer player = online(gate.level, hunter.id);
         hunter.wiped = true;
         if (player == null) {
            SETTLE.put(hunter.id, hunter);
         } else {
            applyWipe(player, hunter);
         }
      }
      end(gate);
   }

   /** The Lord is dead: the gate is cleared, XP is split between the participants, and the exit prompt goes out. */
   private static void clear(Gate gate) {
      gate.state = EXITING;
      gate.until = gate.level.getGameTime() + EXIT_TICKS;
      long total = reward(gate.hunterLevel, gate.outranks, gate.red);
      long share = gate.hunters.isEmpty() ? 0L : total / gate.hunters.size();
      int runes = gate.red ? 2 : gate.outranks ? 1 : 0;
      for (Hunter hunter : gate.hunters.values()) {
         ServerPlayer player = online(gate.level, hunter.id);
         hunter.agreed = false;
         hunter.share = share;
         if (player == null) {
            continue;
         }
         revive(player, hunter);
         hunter.share = 0L;
         Sys.addXp(player, share);
         PlayerData data = Sys.data(player);
         data.add("gate.cleared", 1);
         GateRecord.cleared(data, gate.rank);
         if (runes > 0) {
            ItemStack stack = new ItemStack(ModItems.SKILL_RUNE.get(), runes);
            if (!player.getInventory().add(stack)) {
               player.drop(stack, false);
            }
         }
         player.sendSystemMessage(Component.translatable(runes > 0 ? "gate.solo_leveling.cleared.runes" : "gate.solo_leveling.cleared", gate.rank.name(), share, runes)
            .withColor(gate.rank.color & 0xFFFFFF));
         askExit(gate, hunter, player);
         publishTo(gate, player, ACTIVE);
      }
      gate.level.playSound(null, gate.at.x, gate.at.y + 1.0, gate.at.z, SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.PLAYERS, 1.0F, 0.9F);
      gate.level.sendParticles(ParticleTypes.END_ROD, gate.at.x, gate.at.y + 1.5, gate.at.z, 60, 0.6, 1.2, 0.6, 0.08);
   }

   private static void askExit(Gate gate, Hunter hunter, ServerPlayer player) {
      ServerPlayer finder = online(gate.level, gate.finder);
      String name = finder == null ? "" : finder.getGameProfile().getName();
      Party.prompt(player, Party.PROMPT_READY, Party.GATE, 1, gate.rank.ordinal(), EXIT_TICKS, name,
         (p, yes) -> exitAnswer(gate, hunter.id, Boolean.TRUE.equals(yes)));
   }

   private static void exitAnswer(Gate gate, UUID id, boolean yes) {
      Hunter hunter = gate.hunters.get(id);
      if (GATES.contains(gate) && gate.state == EXITING && hunter != null) {
         hunter.agreed = yes;
      }
   }

   /** The exit: everyone who is still inside agreed (or the timer ran out), so all go home. */
   private static boolean exit(Gate gate, long now) {
      boolean all = true;
      for (Hunter hunter : gate.hunters.values()) {
         if (online(gate.level, hunter.id) != null && !hunter.agreed) {
            all = false;
         }
      }
      if (all || now >= gate.until) {
         for (Hunter hunter : gate.hunters.values()) {
            ServerPlayer player = online(gate.level, hunter.id);
            if (player == null) {
               SETTLE.put(hunter.id, hunter);
            } else {
               returnHome(player, hunter);
            }
         }
         end(gate);
         return true;
      }
      return false;
   }

   /** Common end: the party's fight is released and the gate goes. */
   private static void end(Gate gate) {
      if (gate.group != null) {
         Party.release(gate.group);
      }
      for (Mob mob : gate.mobs) {
         mob.discard();
      }
      gate.mobs.clear();
      GATES.remove(gate);
      // Puffish points were held back while inside: set them now that the hunters are out
      for (Hunter hunter : gate.hunters.values()) {
         ServerPlayer player = online(gate.level, hunter.id);
         if (player != null) {
            PuffishLink.sync(player);
         }
      }
   }

   /** Moves one gate along. True when it is over. */
   private static boolean step(Gate gate) {
      ServerLevel level = gate.level;
      long now = level.getGameTime();
      if (gate.state == WAITING) {
         ServerPlayer finder = online(level, gate.finder);
         if (finder == null) {
            return true;
         }
         if (now >= gate.until) {
            if (finder.distanceToSqr(gate.at) < 64.0 * 64.0) {
               dungeonBreak(gate);
            } else {
               finder.sendSystemMessage(Component.translatable("gate.solo_leveling.closed"));
            }
            return true;
         }
         double reach = finder.distanceToSqr(gate.at);
         if (reach > ENTER_RADIUS * ENTER_RADIUS * 4.0) {
            gate.denied = false;
         }
         if (finder.isAlive() && !finder.isSpectator() && reach < ENTER_RADIUS * ENTER_RADIUS) {
            activate(gate, finder);
         }
         return false;
      }
      if (gate.state == PROMPTING) {
         boolean all = true;
         for (UUID id : gate.asked) {
            if (!gate.answers.containsKey(id)) {
               all = false;
               break;
            }
         }
         if (all || now >= gate.until) {
            List<UUID> accepted = new ArrayList<>();
            accepted.add(gate.finder);
            for (UUID id : gate.asked) {
               if (Boolean.TRUE.equals(gate.answers.get(id))) {
                  accepted.add(id);
               }
            }
            enter(gate, accepted);
         }
         return false;
      }
      if (gate.state == ACTIVE) {
         return fight(gate, now);
      }
      return exit(gate, now);
   }

   /** Runs the gates the player is part of one step right now (tests). */
   static void stepNow(ServerPlayer player) {
      for (Gate gate : List.copyOf(GATES)) {
         if (gate.finder.equals(player.getUUID()) || gate.hunters.containsKey(player.getUUID())) {
            if (step(gate)) {
               GATES.remove(gate);
            }
         }
      }
   }

   /** The creatures out of the player's gate right now (tests). */
   static List<Mob> wave(ServerPlayer player) {
      Gate gate = inGate(player.getUUID());
      if (gate == null) {
         gate = ownGate(player.getUUID());
      }
      return gate == null ? List.of() : List.copyOf(gate.mobs);
   }

   /** Tests: the hunter is down inside their gate, as if they had died. */
   static void fallNow(ServerPlayer player) {
      Gate gate = inGate(player.getUUID());
      if (gate != null) {
         gate.hunters.get(player.getUUID()).fallen = true;
      }
   }

   /** Tests: the hunter agrees to the exit prompt. */
   static void agreeNow(ServerPlayer player) {
      Gate gate = inGate(player.getUUID());
      if (gate != null) {
         gate.hunters.get(player.getUUID()).agreed = true;
      }
   }

   /** Gate rolls for tests: the environment the player's gate is in, or -1. */
   static int environment(ServerPlayer player) {
      Gate gate = inGate(player.getUUID());
      if (gate == null) {
         gate = ownGate(player.getUUID());
      }
      return gate == null ? -1 : gate.roll.environment().ordinal();
   }

   /** The rift itself: a standing ring in the gate's colour with a core of dark light, and a thin beam so it can be found. */
   private static void draw(Gate gate, long now) {
      ServerLevel level = gate.level;
      int color = (gate.red ? 0xFFFF3030 : gate.rank.color) & 0xFFFFFF;
      DustParticleOptions dust = new DustParticleOptions(Vec3.fromRGB24(color).toVector3f(), 1.4F);
      double spin = now * 0.08;
      for (int i = 0; i < 14; i++) {
         double a = spin + Math.PI * 2.0 * i / 14.0;
         level.sendParticles(dust, gate.at.x + Math.cos(a) * 1.3 * Math.cos(spin * 0.25), gate.at.y + 1.7 + Math.sin(a) * 1.5,
            gate.at.z + Math.cos(a) * 1.3 * Math.sin(spin * 0.25), 1, 0.0, 0.0, 0.0, 0.0);
      }
      level.sendParticles(ParticleTypes.REVERSE_PORTAL, gate.at.x, gate.at.y + 1.7, gate.at.z, 10, 0.35, 0.7, 0.35, 0.01);
      if (gate.state == WAITING) {
         for (int i = 0; i < 6; i++) {
            level.sendParticles(dust, gate.at.x, gate.at.y + 4.0 + i * 3.0 + (now % 20L) * 0.15, gate.at.z, 1, 0.0, 0.0, 0.0, 0.0);
         }
         if (now % 80L == 0L) {
            level.playSound(null, gate.at.x, gate.at.y, gate.at.z, SoundEvents.PORTAL_AMBIENT, SoundSource.HOSTILE, 0.5F, gate.red ? 0.5F : 0.8F);
         }
      }
   }

   // ---------------------------------------------------------------- events

   @SubscribeEvent
   public static void onServerTick(ServerTickEvent.Post event) {
      if (GATES.isEmpty()) {
         return;
      }
      int tick = event.getServer().getTickCount();
      for (Gate gate : List.copyOf(GATES)) {
         if (tick % 4 == 0 && gate.state == WAITING) {
            draw(gate, gate.level.getGameTime());
         }
         if (tick % 10 == 0 && step(gate)) {
            GATES.remove(gate);
         }
      }
   }

   @SubscribeEvent
   public static void onDeath(LivingDeathEvent event) {
      if (event.getEntity() instanceof ServerPlayer player) {
         Gate gate = inGate(player.getUUID());
         Hunter hunter = gate == null ? null : gate.hunters.get(player.getUUID());
         if (hunter != null && gate.state == ACTIVE) {
            hunter.fallen = true;
            hunter.deathInv = new ListTag();
            player.getInventory().save(hunter.deathInv);
            hunter.deathXpLevel = player.experienceLevel;
            hunter.deathXpProgress = player.experienceProgress;
            hunter.deathXpTotal = player.totalExperience;
         }
      }
   }

   /** Gear does not fall on the ground inside a gate: a fallen hunter keeps it for the rewind or the revival. */
   @SubscribeEvent
   public static void onDrops(LivingDropsEvent event) {
      if (event.getEntity() instanceof ServerPlayer player) {
         Gate gate = inGate(player.getUUID());
         if (gate != null && gate.state == ACTIVE) {
            event.getDrops().clear();
         }
      }
   }

   /** A fallen hunter comes back as a spectator at the gate with their gear. */
   @SubscribeEvent
   public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
      if (!(event.getEntity() instanceof ServerPlayer player)) {
         return;
      }
      Gate gate = inGate(player.getUUID());
      Hunter hunter = gate == null ? null : gate.hunters.get(player.getUUID());
      if (hunter == null || !hunter.fallen || gate.state != ACTIVE) {
         return;
      }
      if (hunter.deathInv != null) {
         player.getInventory().clearContent();
         player.getInventory().load(hunter.deathInv);
         player.experienceLevel = hunter.deathXpLevel;
         player.experienceProgress = hunter.deathXpProgress;
         player.totalExperience = hunter.deathXpTotal;
         hunter.deathInv = null;
      }
      player.setGameMode(GameType.SPECTATOR);
      player.teleportTo(gate.level, gate.at.x, gate.at.y + 1.0, gate.at.z, player.getYRot(), player.getXRot());
   }

   @SubscribeEvent
   public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
      if (!(event.getEntity() instanceof ServerPlayer player)) {
         return;
      }
      track(player);
      Hunter settle = SETTLE.remove(player.getUUID());
      if (settle != null) {
         applySettle(player, settle);
         return;
      }
      Gate gate = inGate(player.getUUID());
      if (gate != null) {
         Hunter hunter = gate.hunters.get(player.getUUID());
         if (gate.state == EXITING) {
            revive(player, hunter);
            if (hunter.share > 0L) {
               Sys.addXp(player, hunter.share);
               hunter.share = 0L;
            }
            askExit(gate, hunter, player);
         } else {
            player.setGameMode(GameType.SPECTATOR);
            player.teleportTo(gate.level, gate.at.x, gate.at.y + 1.0, gate.at.z, player.getYRot(), player.getXRot());
         }
         return;
      }
      // a crash inside a gate: the server lost the gate, so the hunter goes back to their entry state with nothing lost
      PlayerData data = Sys.data(player);
      if (data.num("gate.in") == 1 && data.extra.contains("gate.snap")) {
         restore(player, data.extra.getCompound("gate.snap"));
         Party.sendBack(player);
         data.extra.remove("gate.snap");
         data.num("gate.in", 0);
         player.syncData(SoloLeveling.DATA);
      }
   }

   private static void applySettle(ServerPlayer player, Hunter hunter) {
      if (hunter.wiped) {
         applyWipe(player, hunter);
      } else {
         returnHome(player, hunter);
      }
   }

   @SubscribeEvent
   public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
      if (event.getEntity() instanceof ServerPlayer player) {
         close(player);
         REFS.remove(player.getUUID());
      }
   }

   @SubscribeEvent
   public static void onBreak(BlockEvent.BreakEvent event) {
      if (event.getPlayer() instanceof ServerPlayer player && inGate(player.getUUID()) != null) {
         event.setCanceled(true);
      }
   }

   @SubscribeEvent
   public static void onPlace(BlockEvent.EntityPlaceEvent event) {
      if (event.getEntity() instanceof ServerPlayer player && inGate(player.getUUID()) != null) {
         event.setCanceled(true);
      }
   }

   @SubscribeEvent
   public static void onUseBlock(PlayerInteractEvent.RightClickBlock event) {
      if (event.getEntity() instanceof ServerPlayer player && inGate(player.getUUID()) != null
         && event.getLevel().getBlockState(event.getPos()).is(Blocks.ENDER_CHEST)) {
         event.setCanceled(true);
      }
   }

   @SubscribeEvent
   public static void onUseItem(PlayerInteractEvent.RightClickItem event) {
      if (event.getEntity() instanceof ServerPlayer player && inGate(player.getUUID()) != null && blockedInside(event.getItemStack())) {
         event.setCanceled(true);
      }
   }

   /** Teleport items and linked storage: anything that moves the hunter or their chests out of the gate's reach. */
   static boolean blockedInside(ItemStack stack) {
      String path = BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();
      return path.equals("ender_pearl") || path.equals("chorus_fruit") || path.equals("ender_chest")
         || path.contains("backpack") || path.contains("teleport") || path.contains("waystone");
   }

   /** Gate creatures left in the world by a crash don't come back. */
   @SubscribeEvent
   public static void onJoin(EntityJoinLevelEvent event) {
      Entity entity = event.getEntity();
      if (event.loadedFromDisk() && entity instanceof Mob && entity.getPersistentData().getBoolean(TAG)) {
         event.setCanceled(true);
      }
   }
}
