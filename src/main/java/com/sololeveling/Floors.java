package com.sololeveling;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * The Spire's hundred floors. Ten are fought in each tier of the tower; every tenth is a guardian, and the hundredth is
 * the Sovereign. A hunter starts from the floor after the last one they cleared by standing on the dais in the first
 * tier. Nobody dies in the Spire: a hunter who falls is thrown out onto the plaza alive, with everything they carry,
 * and the floor they fell on is theirs to fight again from the start.
 */
public final class Floors {
   public static final int FLOORS = 100;
   /** Ticks between one floor and the next. */
   public static final long REST = 160L;
   private static final String TAG = "sl_spire";
   private static final int FIGHT = 1;
   private static final int RESTING = 2;

   private static final class Run {
      final ServerPlayer player;
      final List<Mob> mobs = new ArrayList<>();
      int floor;
      int state = FIGHT;
      long until;

      Run(ServerPlayer player, int floor) {
         this.player = player;
         this.floor = floor;
      }
   }

   private static final Map<UUID, Run> RUNS = new HashMap<>();

   private Floors() {
   }

   /** The tier of the tower a floor (1 to 100) is fought in. */
   public static int tierOf(int floor) {
      return Math.clamp((floor - 1) / 10, 0, Spire.TIERS - 1);
   }

   public static boolean guardian(int floor) {
      return floor % 10 == 0;
   }

   /** Floor 1 is level 101; the Sovereign on floor 100 is level 200. */
   public static int mobLevel(int floor) {
      return Rings.CENTRE_LEVEL + floor;
   }

   /** How many creatures hold an ordinary floor (a guardian floor has its guardian and two of these fewer). */
   public static int count(int floor) {
      return 3 + tierOf(floor) / 2 + (floor - 1) % 10 / 3;
   }

   /** XP for a floor: a quarter of a level, a whole one for a guardian, five for the Sovereign. */
   public static long reward(int hunterLevel, int floor) {
      double share = floor >= FLOORS ? 5.0 : guardian(floor) ? 1.0 : 0.25;
      return Math.round(Sys.rewardBasis(hunterLevel) * share);
   }

   /** Skill Runes for a floor: one per guardian, one more from the sixth, ten for the Sovereign. */
   public static int runes(int floor) {
      return floor >= FLOORS ? 10 : guardian(floor) ? floor >= 60 ? 2 : 1 : 0;
   }

   public static int cleared(ServerPlayer player) {
      return Sys.data(player).num("spire.floor");
   }

   /** The floor the player is on right now, or 0. */
   public static int floor(ServerPlayer player) {
      Run run = RUNS.get(player.getUUID());
      return run == null ? 0 : run.floor;
   }

   private static double roomY(Spire.State spire, int floor) {
      return spire.base() + spire.form().floorOf(tierOf(floor)) + 1.0;
   }

   private static boolean inRoom(ServerPlayer player, Spire.State spire, int floor) {
      double y = roomY(spire, floor);
      int r = spire.form().radius(tierOf(floor)) - 1;
      return player.level().dimension() == Level.OVERWORLD && player.getY() >= y - 1.5 && player.getY() < y + spire.form().tierHeight() - 1.0
         && player.getX() * player.getX() + player.getZ() * player.getZ() <= r * r;
   }

   private static boolean onDais(ServerPlayer player, Spire.State spire, int floor) {
      return Math.abs(player.getY() - roomY(spire, floor)) < 1.5 && player.getX() * player.getX() + player.getZ() * player.getZ() <= 2.5 * 2.5
         && player.level().dimension() == Level.OVERWORLD;
   }

   private static void publish(Run run) {
      PlayerData data = Sys.data(run.player);
      data.num("spire.now", run.floor);
      data.num("spire.left", run.mobs.size());
      data.num("spire.rest", run.state == RESTING ? 1 : 0);
      data.time("spire.until", run.until);
      run.player.syncData(SoloLeveling.DATA);
   }

   private static void unpublish(ServerPlayer player) {
      PlayerData data = Sys.data(player);
      if (data.num("spire.now") != 0) {
         data.num("spire.now", 0);
         player.syncData(SoloLeveling.DATA);
      }
   }

   private static Mob spawn(Run run, Spire.State spire, EntityType<?> type, int index, int size, int mobLevel) {
      ServerLevel level = (net.minecraft.server.level.ServerLevel) run.player.level();
      if (!(type.create(level) instanceof Mob mob)) {
         return null;
      }
      int r = spire.form().radius(tierOf(run.floor));
      double angle = Math.PI * 2.0 * index / Math.max(1, size) + level.getRandom().nextDouble() * 0.4;
      double radius = Math.max(4.0, r - 10.0 + level.getRandom().nextDouble() * 3.0);
      mob.moveTo(0.5 + Math.cos(angle) * radius, roomY(spire, run.floor), 0.5 + Math.sin(angle) * radius, level.getRandom().nextFloat() * 360.0F, 0.0F);
      mob.finalizeSpawn(level, level.getCurrentDifficultyAt(mob.blockPosition()), MobSpawnType.EVENT, null);
      mob.getPersistentData().putBoolean(TAG, true);
      mob.setPersistenceRequired();
      mob.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, MobEffectInstance.INFINITE_DURATION, 0, false, false));
      level.addFreshEntity(mob);
      Mobs.setLevel(mob, mobLevel);
      mob.setTarget(run.player.isCreative() || run.player.isSpectator() ? null : run.player);
      level.sendParticles(ParticleTypes.REVERSE_PORTAL, mob.getX(), mob.getY() + 1.0, mob.getZ(), 30, 0.3, 0.8, 0.3, 0.05);
      return mob;
   }

   /** Puts the floor's creatures in its room, moving the hunter up if the floor is in a higher tier than they stand in. */
   private static void begin(Run run, Spire.State spire) {
      ServerPlayer player = run.player;
      ServerLevel level = (net.minecraft.server.level.ServerLevel) player.level();
      int floor = run.floor;
      int tier = tierOf(floor);
      if (!inRoom(player, spire, floor)) {
         move(player, level, 0.5, roomY(spire, floor), 0.5, player.getYRot());
         level.playSound(null, 0.5, roomY(spire, floor), 0.5, SoundEvents.PLAYER_TELEPORT, SoundSource.PLAYERS, 1.0F, 0.7F);
      }
      run.state = FIGHT;
      run.mobs.clear();
      Rank rank = Rank.values()[Math.min(Rank.values().length - 1, tier / 2 + 1)];
      List<EntityType<? extends Mob>> pool = Gates.pool(rank);
      boolean guardian = guardian(floor);
      int size = Math.max(guardian ? 2 : 3, count(floor) - (guardian ? 2 : 0));
      for (int i = 0; i < size; i++) {
         Mob mob = spawn(run, spire, pool.get(level.getRandom().nextInt(pool.size())), i, size, mobLevel(floor));
         if (mob != null) {
            run.mobs.add(mob);
         }
      }
      if (guardian) {
         boolean sovereign = floor >= FLOORS;
         EntityType<?> type = Gates.lordType(level, tier >= 5 ? Rank.S : Rank.C);
         Mob boss = spawn(run, spire, type, 0, 1, mobLevel(floor));
         if (boss != null) {
            AttributeInstance health = boss.getAttribute(Attributes.MAX_HEALTH);
            if (health != null) {
               health.setBaseValue(health.getBaseValue() * (sovereign ? 5.0 : 2.0 + tier * 0.2));
               boss.setHealth(boss.getMaxHealth());
            }
            Affixes.apply(boss, Affixes.pick(sovereign ? 4 : tier >= 5 ? 3 : 2, level.getRandom()));
            boss.setCustomName((sovereign ? Component.translatable("spire.solo_leveling.sovereign")
               : Component.translatable("spire.solo_leveling.guardian", floor, type.getDescription())).withColor(sovereign ? 0xFF4040 : 0xAA55FF));
            boss.setCustomNameVisible(true);
            boss.setGlowingTag(true);
            run.mobs.add(boss);
         }
         level.playSound(null, 0.5, roomY(spire, floor), 0.5, SoundEvents.WITHER_SPAWN, SoundSource.HOSTILE, 0.7F, sovereign ? 0.5F : 0.9F);
      } else {
         level.playSound(null, 0.5, roomY(spire, floor), 0.5, SoundEvents.RAID_HORN.value(), SoundSource.HOSTILE, 16.0F, 0.9F);
      }
      Sys.overlay(player, Component.translatable(guardian ? "spire.solo_leveling.floor.guardian" : "spire.solo_leveling.floor", floor, FLOORS));
      publish(run);
   }

   /** Starts the player on the floor after the last one they cleared. False if they have none left or are already on one. */
   public static boolean start(ServerPlayer player) {
      return start(player, cleared(player) + 1);
   }

   /** Starts the player on a floor: any they have cleared, or the one after. False if it is not theirs to enter or they are already on one. */
   public static boolean start(ServerPlayer player, int next) {
      Spire.State spire = Spire.state(player.level().getServer().overworld());
      if (!spire.complete() || next < 1 || next > FLOORS || next > cleared(player) + 1 || RUNS.containsKey(player.getUUID()) || player.level().dimension() != Level.OVERWORLD) {
         return false;
      }
      Run run = new Run(player, next);
      RUNS.put(player.getUUID(), run);
      player.sendSystemMessage(Component.translatable("spire.solo_leveling.enter", next).withColor(0xAA55FF));
      begin(run, spire);
      return true;
   }

   /** Hunters who have been shown the menu and have not stepped off the dais since. */
   private static final java.util.Set<UUID> AT_MENU = new java.util.HashSet<>();

   /** Shows the player the floor menu. */
   public static void showMenu(ServerPlayer player) {
      net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(player, new Net.SpireMenu(cleared(player)));
   }

   /** The menu's answer: the hunter at the dais asks for a floor. Everything is checked again here. */
   public static void enter(ServerPlayer player, int floor) {
      Spire.State spire = Spire.state(player.level().getServer().overworld());
      if (!spire.complete() || player.isSpectator() || !player.isAlive() || player.level().dimension() != Level.OVERWORLD
         || Math.abs(player.getY() - roomY(spire, 1)) > 2.5 || player.getX() * player.getX() + player.getZ() * player.getZ() > 8.0 * 8.0
         || player.level().getGameTime() < Sys.data(player).time("spire.rest")) {
         return;
      }
      start(player, floor);
   }

   private static void end(ServerPlayer player) {
      Run run = RUNS.remove(player.getUUID());
      if (run != null) {
         for (Mob mob : run.mobs) {
            mob.discard();
         }
      }
      unpublish(player);
   }

   private static void move(ServerPlayer player, ServerLevel level, double x, double y, double z, float yaw) {
      if (player instanceof net.neoforged.neoforge.common.util.FakePlayer) {
         // a fake player has no connection to be teleported through
         player.setPos(x, y, z);
      } else {
         player.teleportTo(level, x, y, z, java.util.Set.of(), yaw, 0.0F);
      }
   }

   /** Out onto the plaza in front of the gate. */
   private static void toPlaza(ServerPlayer player, Spire.State spire) {
      ServerLevel overworld = player.level().getServer().overworld();
      move(player, overworld, 0.5, spire.base() - spire.form().podium() + 0.1, spire.form().stairFoot() + 3.5, 180.0F);
      Sys.data(player).time("spire.rest", overworld.getGameTime() + 100L);
   }

   /** Throws the player out of the Spire alive. Their floor is lost; the floors under it stay cleared. */
   public static void eject(ServerPlayer player, String reason) {
      Run run = RUNS.get(player.getUUID());
      if (run == null) {
         return;
      }
      int floor = run.floor;
      Spire.State spire = Spire.state(player.level().getServer().overworld());
      end(player);
      player.setHealth(Math.max(1.0F, player.getMaxHealth() * 0.5F));
      player.clearFire();
      player.removeAllEffects();
      player.fallDistance = 0.0F;
      player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 100, 4, false, false));
      toPlaza(player, spire);
      player.sendSystemMessage(Component.translatable("spire.solo_leveling." + reason, floor).withColor(0xFF5555));
      player.level().playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.TOTEM_USE, SoundSource.PLAYERS, 0.6F, 0.6F);
   }

   private static void clear(Run run, Spire.State spire) {
      ServerPlayer player = run.player;
      PlayerData data = Sys.data(player);
      int floor = run.floor;
      data.num("spire.floor", Math.max(data.num("spire.floor"), floor));
      long xp = reward(data.level, floor);
      Sys.addXp(player, xp);
      int runes = runes(floor);
      if (runes > 0) {
         ItemStack stack = new ItemStack(ModItems.SKILL_RUNE.get(), runes);
         if (!player.getInventory().add(stack)) {
            player.drop(stack, false);
         }
      }
      ServerLevel level = (net.minecraft.server.level.ServerLevel) player.level();
      level.sendParticles(ParticleTypes.END_ROD, 0.5, roomY(spire, floor) + 1.5, 0.5, 50, 0.6, 1.2, 0.6, 0.08);
      if (floor >= FLOORS) {
         for (ServerPlayer other : level.getServer().getPlayerList().getPlayers()) {
            other.sendSystemMessage(Component.translatable("spire.solo_leveling.conquered", player.getDisplayName()).withColor(0xFFD700));
         }
         level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.PLAYERS, 1.0F, 0.6F);
         end(player);
         toPlaza(player, spire);
         return;
      }
      player.sendSystemMessage(Component.translatable(runes > 0 ? "spire.solo_leveling.cleared.runes" : "spire.solo_leveling.cleared", floor, xp, runes)
         .withColor(guardian(floor) ? 0xAA55FF : 0x9FD8FF));
      level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.7F, 1.3F);
      run.state = RESTING;
      run.until = level.getGameTime() + REST;
      publish(run);
   }

   /** Moves one run along. */
   private static void step(Run run) {
      ServerPlayer player = run.player;
      Spire.State spire = Spire.state(player.level().getServer().overworld());
      if (player.hasDisconnected() || !spire.complete()) {
         end(player);
         return;
      }
      if (!player.isAlive()) {
         return;
      }
      if (!inRoom(player, spire, run.floor)) {
         eject(player, "left");
         return;
      }
      if (run.state == RESTING) {
         if (player.isShiftKeyDown() && onDais(player, spire, run.floor)) {
            end(player);
            toPlaza(player, spire);
            player.sendSystemMessage(Component.translatable("spire.solo_leveling.rest", cleared(player)));
         } else if (player.level().getGameTime() >= run.until) {
            run.floor++;
            begin(run, spire);
         }
         return;
      }
      run.mobs.removeIf(mob -> !mob.isAlive());
      for (Mob mob : run.mobs) {
         if (mob.getTarget() == null && !player.isCreative()) {
            mob.setTarget(player);
         }
      }
      PlayerData data = Sys.data(player);
      if (data.num("spire.left") != run.mobs.size()) {
         data.num("spire.left", run.mobs.size());
         player.syncData(SoloLeveling.DATA);
      }
      if (run.mobs.isEmpty()) {
         clear(run, spire);
      }
   }

   /** Runs the player's floor one step right now (tests). */
   static void stepNow(ServerPlayer player) {
      Run run = RUNS.get(player.getUUID());
      if (run != null) {
         step(run);
      }
   }

   /** Ends the rest between floors now (tests). */
   static void skipRest(ServerPlayer player) {
      Run run = RUNS.get(player.getUUID());
      if (run != null && run.state == RESTING) {
         run.until = 0L;
      }
   }

   /** The creatures on the player's floor right now (tests). */
   static List<Mob> mobs(ServerPlayer player) {
      Run run = RUNS.get(player.getUUID());
      return run == null ? List.of() : List.copyOf(run.mobs);
   }

   @SubscribeEvent
   public static void onServerTick(ServerTickEvent.Post event) {
      if (RUNS.isEmpty() || event.getServer().getTickCount() % 10 != 0) {
         return;
      }
      for (Run run : List.copyOf(RUNS.values())) {
         step(run);
      }
   }

   /** Standing on the dais of the first tier starts the climb. */
   @SubscribeEvent
   public static void onPlayerTick(PlayerTickEvent.Post event) {
      if (!(event.getEntity() instanceof ServerPlayer player) || player.tickCount % 10 != 5 || player instanceof net.neoforged.neoforge.common.util.FakePlayer) {
         return;
      }
      if (RUNS.containsKey(player.getUUID())) {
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
      Spire.State spire = Spire.state(player.level().getServer().overworld());
      if (!spire.complete() || !onDais(player, spire, 1) || player.level().getGameTime() < Sys.data(player).time("spire.rest")) {
         return;
      }
      // the dais shows the menu once each time a hunter steps onto it
      if (AT_MENU.add(player.getUUID())) {
         showMenu(player);
      }
   }

   /** Nobody dies in the Spire: the blow that would kill throws the hunter out instead. */
   @SubscribeEvent(priority = EventPriority.HIGHEST)
   public static void onDeath(LivingDeathEvent event) {
      if (event.getEntity() instanceof ServerPlayer player && RUNS.containsKey(player.getUUID())) {
         event.setCanceled(true);
         eject(player, "fell");
      }
   }

   @SubscribeEvent
   public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
      if (event.getEntity() instanceof ServerPlayer player) {
         end(player);
         AT_MENU.remove(player.getUUID());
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
}
