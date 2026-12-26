package com.sololeveling;

import com.sololeveling.Skills.Skill;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * What the Guardian, the Berserker and the Blade Dancer share: the gauge each of them fills in a fight (Resolve, Fury,
 * Flow), what it does to their blows, and a few helpers. Numbers: {@link ClassNumbers}. Plan: docs/CLASSES.md.
 *
 * <p>The gauge is kept in tenths under "gauge" in the player's data, so the hunter's own client can draw it.
 */
public final class ClassKit {
   private static final String GAUGE = "gauge", BUSY = "gauge.busy";
   /** The tick of the last thing that filled each hunter's gauge, and of the last blow that did. */
   private static final Map<UUID, Long> FED = new HashMap<>(), BLOWS = new HashMap<>();
   /** Gauges changed since they were last sent. */
   private static final Set<UUID> CHANGED = new HashSet<>();

   private ClassKit() {
   }

   // ---------------------------------------------------------------- the gauge

   /** Whether this job has a gauge. */
   public static boolean gauged(Jobs.Job job) {
      return job == Jobs.Job.GUARDIAN || job == Jobs.Job.BERSERKER || job == Jobs.Job.BLADE_DANCER;
   }

   /** The passive's name: Resolve, Fury or Flow. */
   public static String key(Jobs.Job job) {
      return "skill.solo_leveling." + (job == Jobs.Job.GUARDIAN ? "resolve" : job == Jobs.Job.BERSERKER ? "fury" : "flow");
   }

   /** 0 to 100. */
   public static float gauge(PlayerData data) {
      return gauged(Jobs.of(data)) ? data.num(GAUGE) / 10.0F : 0.0F;
   }

   static float share(PlayerData data) {
      return gauge(data) / 100.0F;
   }

   static void set(ServerPlayer player, float value) {
      PlayerData data = Sys.data(player);
      int now = Math.clamp(Math.round(value * 10.0F), 0, 1000);
      if (now != data.num(GAUGE)) {
         data.num(GAUGE, now);
         CHANGED.add(player.getUUID());
      }
   }

   /** Fills the gauge, and keeps it from draining for a while. */
   static void feed(ServerPlayer player, float amount) {
      PlayerData data = Sys.data(player);
      if (gauged(Jobs.of(data)) && amount > 0.0F) {
         FED.put(player.getUUID(), player.level().getGameTime());
         set(player, gauge(data) + amount);
      }
   }

   /** Ticks left of what the hunter's class is doing (Unbowed, the Oathwall, the Slipstream...), for the gauge on the screen. */
   public static long busy(PlayerData data, long time) {
      return Math.max(0L, data.time(BUSY) - time);
   }

   static void busy(ServerPlayer player, int ticks) {
      Sys.data(player).time(BUSY, player.level().getGameTime() + ticks);
      CHANGED.add(player.getUUID());
   }

   // ---------------------------------------------------------------- blows

   /** Slow weapons, a Berserker's own. */
   static boolean heavy(Player player) {
      Mastery.Weapon weapon = Mastery.of(player.getMainHandItem());
      if (weapon == Mastery.Weapon.AXE || weapon == Mastery.Weapon.BLUNT) {
         return true;
      }
      String path = BuiltInRegistries.ITEM.getKey(player.getMainHandItem().getItem()).getPath();
      return weapon != null && weapon.melee() && (path.contains("greatsword") || path.contains("great_sword") || path.contains("claymore") || path.contains("double_axe"));
   }

   /** What the hunter's own body and weapon add to the class's multiplier. */
   static float hand(ServerPlayer player, Jobs.Job job) {
      return switch (job) {
         case BERSERKER -> heavy(player) ? ClassNumbers.HEAVY : 1.0F;
         case GUARDIAN -> weight(player.getMaxHealth(), (float)player.getAttributeValue(Attributes.ATTACK_DAMAGE));
         default -> 1.0F;
      };
   }

   static float weight(float health, float attack) {
      return 1.0F + Math.min(ClassNumbers.WEIGHT_MOST, ClassNumbers.WEIGHT * health / Math.max(1.0F, attack));
   }

   /** What Flow, Fury and wounds make of everything the hunter strikes with, skills too. */
   static float dealt(ServerPlayer player, PlayerData data, Jobs.Job job) {
      return switch (job) {
         case BLADE_DANCER -> 1.0F + ClassNumbers.FLOW_DAMAGE * share(data);
         case BERSERKER -> (1.0F + ClassNumbers.FURY_DAMAGE * share(data)) * (1.0F + ClassNumbers.BRINK * missing(player));
         default -> 1.0F;
      };
   }

   static float missing(LivingEntity entity) {
      return 1.0F - Math.clamp(entity.getHealth() / entity.getMaxHealth(), 0.0F, 1.0F);
   }

   @SubscribeEvent
   public static void onDamaged(LivingDamageEvent.Post event) {
      if (event.getNewDamage() <= 0.0F) {
         return;
      }
      if (event.getEntity() instanceof ServerPlayer hurt && event.getSource().getEntity() instanceof Mob) {
         Jobs.Job job = Jobs.of(Sys.data(hurt));
         float share = event.getNewDamage() / hurt.getMaxHealth();
         feed(hurt, job == Jobs.Job.GUARDIAN ? share * ClassNumbers.RESOLVE_HURT : job == Jobs.Job.BERSERKER ? share * ClassNumbers.FURY_HURT : 0.0F);
      }
      if (!(event.getSource().getEntity() instanceof ServerPlayer player) || event.getSource().getDirectEntity() != player || Mastery.skillDamage
         || event.getEntity() instanceof Player || Spells.now() != null) {
         return;
      }
      Jobs.Job job = Jobs.of(Sys.data(player));
      if (!gauged(job)) {
         return;
      }
      if (job == Jobs.Job.GUARDIAN) {
         Guardian.turn(player, event.getEntity());
      }
      // a swing through a crowd is one blow
      long now = player.level().getGameTime();
      Long last = BLOWS.put(player.getUUID(), now);
      if (last != null && last == now) {
         return;
      }
      if (job == Jobs.Job.BERSERKER) {
         player.heal(player.getMaxHealth() * ClassNumbers.FURY_HEAL * share(Sys.data(player)));
      }
      feed(player, job == Jobs.Job.GUARDIAN ? ClassNumbers.RESOLVE_BLOW : job == Jobs.Job.BERSERKER ? ClassNumbers.FURY_BLOW : ClassNumbers.FLOW_BLOW);
   }

   /** A parry, from {@link Combat}. */
   static void parried(ServerPlayer player) {
      Jobs.Job job = Jobs.of(Sys.data(player));
      if (job == Jobs.Job.GUARDIAN) {
         feed(player, ClassNumbers.RESOLVE_PARRY);
      } else if (job == Jobs.Job.BLADE_DANCER) {
         BladeDancer.slipped(player);
      }
   }

   // ---------------------------------------------------------------- casting

   static boolean cast(ServerPlayer player, Skill skill, int level) {
      return switch (skill) {
         case GATEBREAKER -> Guardian.gatebreaker(player, level);
         case SANCTUM -> Guardian.sanctum(player, level);
         case OATHWALL -> Guardian.oathwall(player, level);
         case WARPATH -> Berserker.warpath(player, level);
         case RED_HARVEST -> Berserker.redHarvest(player, level);
         case UNBOWED -> Berserker.unbowed(player, level);
         case SLIPSTREAM -> BladeDancer.slipstream(player, level);
         case RAZOR_WALTZ -> BladeDancer.razorWaltz(player, level);
         case LAST_DANCE -> BladeDancer.lastDance(player, level);
         default -> false;
      };
   }

   // ---------------------------------------------------------------- helpers

   static ServerLevel world(ServerPlayer player) {
      return (ServerLevel)player.level();
   }

   static Vec3 middle(LivingEntity entity) {
      return entity.position().add(0.0, entity.getBbHeight() * 0.5, 0.0);
   }

   static boolean boss(LivingEntity entity) {
      return Events.category(entity) == Events.Category.BOSS;
   }

   static void play(ServerLevel world, Vec3 at, SoundEvent sound, float volume, float pitch) {
      world.playSound(null, at.x, at.y, at.z, sound, SoundSource.PLAYERS, volume, pitch);
   }

   static void strike(ServerPlayer player, LivingEntity target, float amount, Skill skill) {
      target.invulnerableTime = 0;
      Skills.hurt(player, target, amount, skill);
   }

   /** What a skill may strike without aim: monsters, bosses, and whatever has picked a fight. Not a villager or a cow standing by. */
   static boolean hostile(ServerPlayer owner, LivingEntity entity) {
      return entity instanceof Enemy || entity instanceof Mob mob && mob.getTarget() instanceof Player || boss(entity);
   }

   /** Hostile creatures whose edge is within {@code radius} on the flat, and not far above or below. */
   static List<LivingEntity> around(ServerPlayer owner, Vec3 at, double radius) {
      List<LivingEntity> found = MoreSkills.foes(owner, new AABB(at, at).inflate(radius + 2.0, 3.0, radius + 2.0));
      found.removeIf(e -> e.position().subtract(at).horizontalDistance() > radius + e.getBbWidth() * 0.5 || !hostile(owner, e));
      return found;
   }

   /** The hunter and those of the party in the same world within {@code radius}. */
   static List<ServerPlayer> friends(ServerPlayer player, Vec3 at, double radius) {
      List<ServerPlayer> found = new java.util.ArrayList<>();
      if (player.position().distanceTo(at) <= radius) {
         found.add(player);
      }
      Party.Group group = Party.of(player);
      if (group != null) {
         for (UUID id : group.members) {
            ServerPlayer member = id.equals(player.getUUID()) ? null : Party.lookup.apply(id);
            if (member != null && member.isAlive() && member.level() == player.level() && member.position().distanceTo(at) <= radius) {
               found.add(member);
            }
         }
      }
      return found;
   }

   static boolean together(ServerPlayer a, ServerPlayer b) {
      Party.Group group = Party.of(a);
      return group != null && group.members.contains(b.getUUID());
   }

   /** A circle of light on the ground. */
   static void circle(ServerLevel world, Vec3 at, double radius, int points, double turn, int colour) {
      for (int i = 0; i < points; i++) {
         double angle = Math.PI * 2.0 * i / points + turn;
         Fx.motes(world, at.x + Math.cos(angle) * radius, at.y + 0.12, at.z + Math.sin(angle) * radius, 1, 0.0, 0.0, colour);
      }
   }

   // ---------------------------------------------------------------- over time

   /** One tick for every class. {@code now} is the overworld's game time, which all worlds share. */
   static void advance(long now) {
      Guardian.advance(now);
      Berserker.advance(now);
      BladeDancer.advance(now);
   }

   @SubscribeEvent
   public static void onServerTick(ServerTickEvent.Post event) {
      long now = event.getServer().overworld().getGameTime();
      advance(now);
      if (now % 5 != 0) {
         return;
      }
      for (ServerPlayer player : event.getServer().getPlayerList().getPlayers()) {
         drain(player, now);
         if (CHANGED.remove(player.getUUID())) {
            player.syncData(SoloLeveling.DATA);
         }
      }
   }

   /** Out of a fight the gauge runs down. */
   static void drain(ServerPlayer player, long now) {
      PlayerData data = Sys.data(player);
      float value = gauge(data);
      if (value > 0.0F && now - FED.getOrDefault(player.getUUID(), 0L) > (Jobs.of(data) == Jobs.Job.GUARDIAN ? ClassNumbers.REST_RESOLVE : ClassNumbers.REST)) {
         set(player, value - ClassNumbers.DRAIN);
      }
   }

   private static void forget(ServerPlayer player) {
      UUID id = player.getUUID();
      FED.remove(id);
      BLOWS.remove(id);
      Sys.data(player).num(GAUGE, 0);
      Sys.data(player).time(BUSY, 0L);
      Guardian.forget(id);
      Berserker.forget(id);
      BladeDancer.forget(id);
   }

   /** A new job starts empty, and nothing of the old one goes on. */
   static void jobChanged(ServerPlayer player) {
      forget(player);
   }

   @SubscribeEvent
   public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
      if (event.getEntity() instanceof ServerPlayer player) {
         forget(player);
      }
   }

   @SubscribeEvent
   public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
      if (event.getEntity() instanceof ServerPlayer player) {
         forget(player);
         CHANGED.remove(player.getUUID());
      }
   }

   @SubscribeEvent
   public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
      if (event.getEntity() instanceof ServerPlayer player) {
         forget(player);
      }
   }
}
