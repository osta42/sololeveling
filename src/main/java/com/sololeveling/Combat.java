package com.sololeveling;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Posture, dodge and parry (phase 5).
 *
 * <p>A hunter's hits build an enemy's posture; when it fills, the enemy is staggered: it stands still, cannot strike
 * and takes half again as much damage. Posture drains when the enemy is left alone.
 *
 * <p>A dodge is a short dash that nothing can hit, paid for with stamina. A parry, timed just before a blow lands,
 * turns the blow away and breaks a large part of the attacker's posture.
 */
public final class Combat {
   /** The posture attachment's value while a creature is staggered. */
   public static final int STAGGERED = 200;
   public static final float STAGGER_DAMAGE = 1.5F;
   public static final int STAGGER_TICKS = 70;
   public static final int BOSS_STAGGER_TICKS = 40;
   public static final int STAMINA_MAX = 100;
   public static final int REGEN_DELAY = 30;
   public static final float REGEN_PER_TICK = 0.6F;
   public static final int DODGE_GAP = 10;
   public static final int DODGE_IFRAMES = 7;
   public static final int PARRY_WINDOW = 7;
   public static final int PARRY_COOLDOWN = 25;
   public static final float PARRY_POSTURE = 0.4F;
   private static final Identifier STAGGER = Identifier.fromNamespaceAndPath(SoloLeveling.MODID, "staggered");

   private static final class Posture {
      final LivingEntity entity;
      float value;
      long lastHit;
      long staggerUntil;

      Posture(LivingEntity entity) {
         this.entity = entity;
      }
   }

   private static final Map<UUID, Posture> POSTURE = new HashMap<>();

   private Combat() {
   }

   // ---------------------------------------------------------------- posture

   /** How much posture a creature has before it staggers. */
   public static float maxPosture(LivingEntity entity) {
      float max = Math.clamp(15.0F + entity.getMaxHealth() * 0.6F, 20.0F, 400.0F);
      return Events.category(entity) == Events.Category.BOSS ? max * 1.5F : max;
   }

   public static boolean staggered(LivingEntity entity) {
      Posture posture = POSTURE.get(entity.getUUID());
      return posture != null && posture.staggerUntil > entity.level().getGameTime();
   }

   public static float posture(LivingEntity entity) {
      Posture posture = POSTURE.get(entity.getUUID());
      return posture == null ? 0.0F : posture.value;
   }

   /** How hard a weapon is on posture. */
   static float weaponFactor(Mastery.Weapon weapon) {
      if (weapon == null) {
         return 1.0F;
      }
      return switch (weapon) {
         case BLUNT -> 1.6F;
         case AXE -> 1.3F;
         case POLEARM -> 1.1F;
         case BOW, CROSSBOW -> 0.5F;
         default -> 1.0F;
      };
   }

   public static void addPosture(LivingEntity target, float amount, ServerPlayer source) {
      if (amount <= 0.0F || !(target instanceof Mob) || !target.isAlive() || Shades.isShade(target) || !(target.level() instanceof ServerLevel level)) {
         return;
      }
      long now = level.getGameTime();
      Posture posture = POSTURE.computeIfAbsent(target.getUUID(), id -> new Posture(target));
      if (posture.staggerUntil > now) {
         return;
      }
      posture.value += amount;
      posture.lastHit = now;
      float max = maxPosture(target);
      if (posture.value >= max) {
         posture.value = max;
         posture.staggerUntil = now + (Events.category(target) == Events.Category.BOSS ? BOSS_STAGGER_TICKS : STAGGER_TICKS);
         AttributeInstance speed = target.getAttribute(Attributes.MOVEMENT_SPEED);
         if (speed != null) {
            speed.addOrUpdateTransientModifier(new AttributeModifier(STAGGER, -1.0, Operation.ADD_MULTIPLIED_TOTAL));
         }
         ((Mob)target).getNavigation().stop();
         target.setData(Mobs.POSTURE, STAGGERED);
         level.sendParticles(ParticleTypes.ENCHANTED_HIT, target.getX(), target.getY() + target.getBbHeight() * 0.7, target.getZ(), 24, 0.35, 0.35, 0.35, 0.3);
         level.playSound(null, target.getX(), target.getY(), target.getZ(), SoundEvents.SHIELD_BREAK, SoundSource.PLAYERS, 0.9F, 0.8F);
         if (source != null) {
            PacketDistributor.sendToPlayer(source, new Net.SystemMessage(Net.SystemMessage.STAGGER, 0, 0));
         }
      } else {
         target.setData(Mobs.POSTURE, Math.round(posture.value * 100.0F / max));
      }
   }

   /** A hunter's hit builds posture by the damage it did. */
   @SubscribeEvent
   public static void onDamaged(LivingDamageEvent.Post event) {
      if (event.getSource().getEntity() instanceof ServerPlayer player && event.getEntity() != player && event.getHealthDamage() > 0.0F) {
         boolean melee = event.getSource().getDirectEntity() == player;
         float factor = melee ? weaponFactor(Mastery.of(player.getMainHandItem())) : 0.5F;
         addPosture(event.getEntity(), event.getHealthDamage() * factor, player);
      }
   }

   @SubscribeEvent(priority = EventPriority.HIGH)
   public static void onIncoming(LivingIncomingDamageEvent event) {
      LivingEntity victim = event.getEntity();
      // a staggered creature can't strike, and is hit harder
      if (event.getSource().getEntity() instanceof LivingEntity attacker && attacker != victim && staggered(attacker) && !(attacker instanceof Player)) {
         event.setCanceled(true);
         return;
      }
      if (staggered(victim)) {
         event.setAmount(event.getAmount() * STAGGER_DAMAGE);
      }
      if (victim instanceof ServerPlayer player && event.getSource().getEntity() instanceof LivingEntity attacker && attacker != player
         && event.getSource().getDirectEntity() != null && !event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)
         && !event.getSource().is(DamageTypeTags.IS_EXPLOSION)) {
         PlayerData data = Sys.data(player);
         long now = player.level().getGameTime();
         if (data.time("parry.until") >= now && data.time("parry.until") - now <= PARRY_WINDOW) {
            event.setCanceled(true);
            parried(player, data, attacker, now);
         }
      }
   }

   private static void parried(ServerPlayer player, PlayerData data, LivingEntity attacker, long now) {
      ServerLevel level = player.level();
      // a clean parry can be followed by another straight away
      data.time("parry.cd", now + 5L);
      data.time("parry.until", 0L);
      addPosture(attacker, maxPosture(attacker) * PARRY_POSTURE, player);
      Vec3 away = attacker.position().subtract(player.position());
      if (away.horizontalDistanceSqr() > 1.0E-4) {
         attacker.knockback(0.5, -away.x, -away.z, player.damageSources().playerAttack(player), 0.0F);
      }
      Vec3 mid = player.getEyePosition().add(player.getLookAngle().scale(0.8));
      level.sendParticles(ParticleTypes.CRIT, mid.x, mid.y - 0.2, mid.z, 14, 0.2, 0.2, 0.2, 0.4);
      level.sendParticles(ParticleTypes.ELECTRIC_SPARK, mid.x, mid.y - 0.2, mid.z, 8, 0.15, 0.15, 0.15, 0.3);
      level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ANVIL_PLACE, SoundSource.PLAYERS, 0.45F, 1.9F);
      level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.SHIELD_BLOCK.value(), SoundSource.PLAYERS, 0.8F, 1.3F);
      PacketDistributor.sendToPlayer(player, new Net.SystemMessage(Net.SystemMessage.PARRY, 0, 0));
   }

   /** Posture drains, staggers end, and creatures that are gone are forgotten. */
   @SubscribeEvent
   public static void onServerTick(ServerTickEvent.Post event) {
      if (POSTURE.isEmpty() || event.getServer().getTickCount() % 5 != 0) {
         return;
      }
      for (Iterator<Posture> it = POSTURE.values().iterator(); it.hasNext();) {
         Posture posture = it.next();
         LivingEntity entity = posture.entity;
         if (!entity.isAlive() || entity.isRemoved()) {
            it.remove();
            continue;
         }
         long now = entity.level().getGameTime();
         if (posture.staggerUntil > 0L) {
            if (now >= posture.staggerUntil) {
               recover(entity);
               it.remove();
            }
         } else if (now - posture.lastHit > 60L) {
            float max = maxPosture(entity);
            posture.value -= max * 0.05F;
            if (posture.value <= 0.0F) {
               entity.setData(Mobs.POSTURE, 0);
               it.remove();
            } else {
               entity.setData(Mobs.POSTURE, Math.round(posture.value * 100.0F / max));
            }
         }
      }
   }

   private static void recover(LivingEntity entity) {
      AttributeInstance speed = entity.getAttribute(Attributes.MOVEMENT_SPEED);
      if (speed != null) {
         speed.removeModifier(STAGGER);
      }
      entity.setData(Mobs.POSTURE, 0);
   }

   /** Ends a stagger now (tests). */
   static void endStagger(LivingEntity entity) {
      if (POSTURE.remove(entity.getUUID()) != null) {
         recover(entity);
      }
   }

   // ---------------------------------------------------------------- stamina, dodge, parry

   /** Stamina now. It is never ticked: it is worked out from what was last spent and when. */
   public static float stamina(PlayerData data, long now) {
      float after = STAMINA_MAX - data.num("stamina.used");
      long rest = now - data.time("stamina.t") - REGEN_DELAY;
      return Math.clamp(after + Math.max(0L, rest) * REGEN_PER_TICK, 0.0F, STAMINA_MAX);
   }

   /** What a dodge costs: 25, less with Agility, never under 15. */
   public static int dodgeCost(PlayerData data) {
      return Math.max(15, 25 - data.rank(Stat.AGILITY) / 6);
   }

   /** A dash on the ground. {@code angle} is in degrees, clockwise from where the player faces (180 = backwards). */
   public static boolean dodge(ServerPlayer player, int angle) {
      PlayerData data = Sys.data(player);
      long now = player.level().getGameTime();
      float stamina = stamina(data, now);
      int cost = dodgeCost(data);
      if (!player.onGround() || player.isPassenger() || stamina < cost || now - data.time("stamina.t") < DODGE_GAP && data.time("stamina.t") > 0L) {
         return false;
      }
      data.num("stamina.used", Math.round(STAMINA_MAX - (stamina - cost)));
      data.time("stamina.t", now);
      double yaw = Math.toRadians(player.getYRot() + angle);
      Skills.launch(player, new Vec3(-Math.sin(yaw) * 0.95, 0.14, Math.cos(yaw) * 0.95));
      Skills.IFRAMES.put(player.getUUID(), now + DODGE_IFRAMES);
      player.level().sendParticles(ParticleTypes.POOF, player.getX(), player.getY() + 0.2, player.getZ(), 6, 0.2, 0.05, 0.2, 0.01);
      player.level().playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 0.5F, 1.9F);
      player.syncData(SoloLeveling.DATA);
      return true;
   }

   /** Raises the guard for a few ticks. A blow that lands in them is turned away. */
   public static boolean parry(ServerPlayer player) {
      PlayerData data = Sys.data(player);
      long now = player.level().getGameTime();
      if (now < data.time("parry.cd") && data.time("parry.cd") - now <= PARRY_COOLDOWN) {
         return false;
      }
      data.time("parry.until", now + PARRY_WINDOW);
      data.time("parry.cd", now + PARRY_COOLDOWN);
      player.swing(InteractionHand.MAIN_HAND, true);
      player.level().playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.PLAYER_ATTACK_WEAK, SoundSource.PLAYERS, 0.5F, 1.5F);
      player.syncData(SoloLeveling.DATA);
      return true;
   }
}
