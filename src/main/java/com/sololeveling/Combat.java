package com.sololeveling;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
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
 * and the next hit on it lands much harder, which also ends the stagger. Posture drains when the enemy is left alone.
 *
 * <p>A dodge is a short dash that nothing can hit, paid for with stamina. A parry, timed just before a blow lands,
 * turns the blow away and breaks a large part of the attacker's posture.
 */
public final class Combat {
   /** The posture attachment's value while a creature is staggered. */
   public static final int STAGGERED = 200;
   /** The one hit a stagger pays for (owner, 2026-12-23: "the stagger needs to only be applied to the single next hit"; was 1.5 on every hit). */
   public static final float STAGGER_DAMAGE = 1.75F;
   /** From {@link Mobs#HARD_FROM} on, a monster's posture is at least this share of its health, so endgame blows don't break it every swing. */
   public static final float HARD_POSTURE = 0.3F;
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
   /** The colours of a parry and a stagger, in the world and on screen. */
   public static final int PARRY_CYAN = 0x4FD8FF;
   public static final int STAGGER_GOLD = 0xFFD866;
   private static final ResourceLocation STAGGER = ResourceLocation.fromNamespaceAndPath(SoloLeveling.MODID, "staggered");

   private static final class Posture {
      final LivingEntity entity;
      float value;
      long lastHit;
      long staggerUntil;
      /** When the hit that used the stagger up landed. */
      long struckAt = -1L;

      Posture(LivingEntity entity) {
         this.entity = entity;
      }
   }

   static final Map<UUID, Posture> POSTURE = new HashMap<>();

   private Combat() {
   }

   // ---------------------------------------------------------------- posture

   /** How much posture a creature has before it staggers. */
   public static float maxPosture(LivingEntity entity) {
      float max = Math.clamp(15.0F + entity.getMaxHealth() * 0.6F, 20.0F, 400.0F);
      BossCombat.Tuning tuning = BossCombat.of(entity);
      if (entity instanceof AshLord || entity.getPersistentData().contains(AshLord.GROUND)) {
         // counts as a boss for what it pays, but stands as firm as a gate's Lord: else every fourth swing would stagger it
         // (and so does any other creature that Hollow Crown raised as the Lord of a place)
         return Math.max(max, entity.getMaxHealth() * HARD_POSTURE);
      }
      if (tuning == null && Mobs.level(entity) >= Mobs.HARD_FROM) {
         max = Math.max(max, entity.getMaxHealth() * HARD_POSTURE);
      }
      return tuning == null ? max : max * tuning.posture();
   }

   /** Whether the blow landing on this creature right now is the one that used up its stagger. */
   public static boolean struckNow(LivingEntity entity) {
      Posture posture = POSTURE.get(entity.getUUID());
      return posture != null && posture.struckAt == entity.level().getGameTime();
   }

   /** The one heavy hit has landed: the creature is free again, its posture empty. */
   private static void spend(LivingEntity entity) {
      Posture posture = POSTURE.get(entity.getUUID());
      posture.value = 0.0F;
      posture.staggerUntil = 0L;
      posture.lastHit = posture.struckAt = entity.level().getGameTime();
      recover(entity);
   }

   /** How long a stagger holds this creature, in ticks. */
   static int staggerTicks(LivingEntity entity) {
      BossCombat.Tuning tuning = BossCombat.of(entity);
      return tuning == null ? STAGGER_TICKS : tuning.staggerTicks();
   }

   /** The last hit of a Better Combat combo is this much harder on posture. */
   public static final float FINISHER_POSTURE = 1.5F;
   /** The most of a creature's posture one full draw takes (any other arrow half of it), so a strong bow does not keep a boss staggered. */
   public static final float ARROW_POSTURE = 0.2F;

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
      if (amount <= 0.0F || !(target instanceof Mob) || !target.isAlive() || !(target.level() instanceof ServerLevel level)) {
         return;
      }
      long now = level.getGameTime();
      Posture posture = POSTURE.computeIfAbsent(target.getUUID(), id -> new Posture(target));
      if (posture.staggerUntil > now) {
         return;
      }
      BossCombat.Tuning tuning = BossCombat.of(target);
      if (tuning != null && !tuning.staggerable()) {
         POSTURE.remove(target.getUUID());
         return;
      }
      posture.value += amount;
      posture.lastHit = now;
      float max = maxPosture(target);
      if (posture.value >= max) {
         posture.value = max;
         posture.staggerUntil = now + staggerTicks(target);
         AttributeInstance speed = target.getAttribute(Attributes.MOVEMENT_SPEED);
         if (speed != null) {
            speed.addOrUpdateTransientModifier(new AttributeModifier(STAGGER, -1.0, Operation.ADD_MULTIPLIED_TOTAL));
         }
         ((Mob)target).getNavigation().stop();
         target.setData(Mobs.POSTURE, STAGGERED);
         // the break: a gold burst over the enemy
         double breakY = target.getY() + target.getBbHeight() * 0.7;
         Fx.ring(level, target.getX(), breakY, target.getZ(), STAGGER_GOLD);
         Fx.shards(level, target.getX(), breakY, target.getZ(), 28, 0.35, 0.35, STAGGER_GOLD);
         Fx.glyphs(level, target.getX(), breakY, target.getZ(), 8, 0.4, 0.03, STAGGER_GOLD);
         level.playSound(null, target.getX(), target.getY(), target.getZ(), SoundEvents.SHIELD_BREAK, SoundSource.PLAYERS, 0.9F, 0.8F);
         if (source != null) {
            PacketDistributor.sendToPlayer(source, new Net.SystemMessage(Net.SystemMessage.STAGGER, 0, 0));
         }
      } else {
         target.setData(Mobs.POSTURE, Math.round(posture.value * 100.0F / max));
      }
   }

   /** A hunter's hit builds posture by the damage it did; a hit on a staggered creature uses the stagger up instead. */
   @SubscribeEvent
   public static void onDamaged(LivingDamageEvent.Post event) {
      if (event.getNewDamage() > 0.0F && event.getSource().getEntity() != null && staggered(event.getEntity())) {
         spend(event.getEntity());
         return;
      }
      if (event.getSource().getEntity() instanceof ServerPlayer player && event.getEntity() != player && event.getNewDamage() > 0.0F) {
         boolean melee = event.getSource().getDirectEntity() == player;
         if (Spells.now() != null) {
            if (Mage.is(player)) {
               // a cast, however many blows it is, takes a fifth of the posture at most
               Posture held = POSTURE.get(event.getEntity().getUUID());
               if (held != null) {
                  // blows past that share take no more, but it does not drain away under a beam either
                  held.lastHit = event.getEntity().level().getGameTime();
               }
               addPosture(event.getEntity(), Spells.posture(event.getEntity(), event.getNewDamage() * GearGrades.postureFactor(player)), player);
               return;
            }
            // a spell seems a blow by hand to the game: it is no combo's last one and throws nothing up
            addPosture(event.getEntity(), event.getNewDamage() * weaponFactor(Mastery.of(player.getMainHandItem())) * GearGrades.postureFactor(player), player);
            return;
         }
         float factor = melee ? weaponFactor(Mastery.of(player.getMainHandItem())) : Archery.fullDraw(event.getSource().getDirectEntity()) ? 1.0F : 0.5F;
         float most = event.getSource().getDirectEntity() instanceof net.minecraft.world.entity.projectile.AbstractArrow
            ? maxPosture(event.getEntity()) * ARROW_POSTURE * factor : Float.MAX_VALUE;
         if (melee && BetterCombatLink.finisher(player)) {
            factor *= FINISHER_POSTURE;
         }
         factor *= GearGrades.postureFactor(player);
         addPosture(event.getEntity(), Math.min(most, event.getNewDamage() * factor), player);
         if (melee && player.isShiftKeyDown() && player.onGround()) {
            launcher(player, event.getEntity());
         }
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
      if (event.getSource().getEntity() != null && staggered(victim)) {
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
      ServerLevel level = (net.minecraft.server.level.ServerLevel) player.level();
      // a clean parry can be followed by another straight away
      data.time("parry.cd", now + 5L);
      data.time("parry.until", 0L);
      addPosture(attacker, maxPosture(attacker) * PARRY_POSTURE, player);
      ClassKit.parried(player);
      if (attacker instanceof DeepBoss deep) {
         deep.parried(player);
      }
      Vec3 away = attacker.position().subtract(player.position());
      if (away.horizontalDistanceSqr() > 1.0E-4) {
         attacker.knockback(0.5, -away.x, -away.z);
      }
      Vec3 mid = player.getEyePosition().add(player.getLookAngle().scale(0.8));
      // where the blades meet: a cyan ring and shards
      Fx.ring(level, mid.x, mid.y - 0.2, mid.z, PARRY_CYAN);
      Fx.shards(level, mid.x, mid.y - 0.2, mid.z, 18, 0.2, 0.35, PARRY_CYAN);
      level.sendParticles(ParticleTypes.ELECTRIC_SPARK, mid.x, mid.y - 0.2, mid.z, 8, 0.15, 0.15, 0.15, 0.3);
      level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ANVIL_PLACE, SoundSource.PLAYERS, 0.45F, 1.9F);
      level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.SHIELD_BLOCK, SoundSource.PLAYERS, 0.8F, 1.3F);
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
      int cost = BladeDancer.streaming(player) ? 0 : dodgeCost(data) * (Wounds.stacks(player, Wounds.Kind.UNMOORED) > 0 ? 2 : 1);
      if (!player.onGround() || player.isPassenger() || stamina < cost || now - data.time("stamina.t") < DODGE_GAP && data.time("stamina.t") > 0L) {
         return false;
      }
      data.num("stamina.used", Math.round(STAMINA_MAX - (stamina - cost)));
      data.time("stamina.t", now);
      double yaw = Math.toRadians(player.getYRot() + angle);
      if (slides(player, angle)) {
         // a sprinting dodge forwards is a slide: faster, lower, and it bowls into what is in the way
         Skills.launch(player, new Vec3(-Math.sin(yaw) * SLIDE_SPEED, 0.08, Math.cos(yaw) * SLIDE_SPEED));
         bowl(player, yaw);
      } else {
         Skills.launch(player, new Vec3(-Math.sin(yaw) * 0.95, 0.14, Math.cos(yaw) * 0.95));
      }
      Skills.IFRAMES.put(player.getUUID(), now + DODGE_IFRAMES);
      BladeDancer.dodged(player, yaw);
      ((net.minecraft.server.level.ServerLevel) player.level()).sendParticles(ParticleTypes.POOF, player.getX(), player.getY() + 0.2, player.getZ(), 6, 0.2, 0.05, 0.2, 0.01);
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

   // ---------------------------------------------------------------- air step, plunge

   public static final int AIR_STEP_COST = 15;
   public static final int PLUNGE_COST = 20;
   /** The drop a plunge needs under the hunter, in blocks. */
   public static final double PLUNGE_HEIGHT = 3.0;
   public static final double PLUNGE_RADIUS = 3.5;
   /** Hunters who have used their air step and not landed since. */
   private static final java.util.Set<UUID> AIR_STEPPED = new java.util.HashSet<>();
   /** Hunters in the air after the jump of the Air Jump enchantment (Enchantments Expansion), which tags them. */
   private static final java.util.Set<UUID> AIR_JUMPED = new java.util.HashSet<>();
   private static final String AIR_JUMP_TAG = "air_jump_enchantment.player.air_jumped";
   /** Plunging hunters: the height they began at, and the tick it began. */
   private static final Map<UUID, double[]> PLUNGING = new HashMap<>();

   private static boolean spend(ServerPlayer player, PlayerData data, int cost) {
      long now = player.level().getGameTime();
      float stamina = stamina(data, now);
      if (stamina < cost) {
         return false;
      }
      data.num("stamina.used", Math.round(STAMINA_MAX - (stamina - cost)));
      data.time("stamina.t", now);
      return true;
   }

   private static boolean airborne(ServerPlayer player) {
      return !player.onGround() && !player.isPassenger() && !player.getAbilities().flying && !player.isFallFlying() && !player.isInWater() && !player.onClimbable();
   }

   /**
    * A second jump in mid-air, once per leap. {@code angle} is the way to go, in degrees clockwise from the facing;
    * anything outside 0 to 359 is straight up.
    */
   public static boolean airStep(ServerPlayer player, int angle) {
      PlayerData data = Sys.data(player);
      if (!airborne(player) || AIR_STEPPED.contains(player.getUUID()) || PLUNGING.containsKey(player.getUUID()) || !spend(player, data, AIR_STEP_COST)) {
         return false;
      }
      AIR_STEPPED.add(player.getUUID());
      double push = angle >= 0 && angle < 360 ? 0.5 : 0.0;
      double yaw = Math.toRadians(player.getYRot() + angle);
      Skills.launch(player, new Vec3(-Math.sin(yaw) * push, 0.62, Math.cos(yaw) * push));
      player.resetFallDistance();
      ((net.minecraft.server.level.ServerLevel) player.level()).sendParticles(ParticleTypes.CLOUD, player.getX(), player.getY(), player.getZ(), 8, 0.25, 0.02, 0.25, 0.01);
      player.level().playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 0.4F, 1.6F);
      player.syncData(SoloLeveling.DATA);
      return true;
   }

   /** How far the nearest floor is under the hunter, up to 24 blocks. */
   static double heightAbove(ServerPlayer player) {
      Vec3 from = player.position();
      var hit = player.level().clip(new net.minecraft.world.level.ClipContext(from, from.add(0.0, -24.0, 0.0),
         net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.ANY, player));
      return hit.getType() == net.minecraft.world.phys.HitResult.Type.MISS ? 24.0 : from.y - hit.getLocation().y;
   }

   /** Drops straight down, hard. The landing hits everything around it and costs no fall damage. */
   public static boolean plunge(ServerPlayer player) {
      PlayerData data = Sys.data(player);
      if (!airborne(player) || PLUNGING.containsKey(player.getUUID()) || heightAbove(player) < PLUNGE_HEIGHT || !spend(player, data, PLUNGE_COST)) {
         return false;
      }
      PLUNGING.put(player.getUUID(), new double[]{player.getY(), player.level().getGameTime()});
      Skills.launch(player, new Vec3(0.0, -1.8, 0.0));
      player.level().playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.TRIDENT_RIPTIDE_1.value(), SoundSource.PLAYERS, 0.5F, 0.8F);
      player.syncData(SoloLeveling.DATA);
      return true;
   }

   public static boolean plunging(Player player) {
      return PLUNGING.containsKey(player.getUUID());
   }

   /** What a landing does to each creature in reach: 60% of a hit, plus 10% per block fallen, to twice a hit. */
   public static float plungeDamage(float hit, double fallen) {
      return hit * (float)Math.clamp(0.6 + 0.1 * fallen, 0.6, 2.0);
   }

   /** The landing: damage and posture to everything in reach, thrown back a little. Returns how many it hit. */
   static int land(ServerPlayer player, double fallen) {
      PLUNGING.remove(player.getUUID());
      ServerLevel level = (net.minecraft.server.level.ServerLevel) player.level();
      float damage = plungeDamage(Skills.handDamage(player, InteractionHand.MAIN_HAND), fallen);
      int hit = 0;
      for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(PLUNGE_RADIUS, 1.5, PLUNGE_RADIUS),
         e -> e != player && e.isAlive() && !(e instanceof Player) && !(e instanceof net.minecraft.world.entity.decoration.ArmorStand) && !FriendlyFire.pet(player, e))) {
         if (target.hurt(level.damageSources().playerAttack(player), damage)) {
            hit++;
            addPosture(target, damage * 1.5F, player);
            Vec3 away = target.position().subtract(player.position()).multiply(1.0, 0.0, 1.0);
            away = away.lengthSqr() < 1.0E-4 ? Vec3.ZERO : away.normalize().scale(0.5);
            target.push(away.x, 0.35, away.z);
         }
      }
      level.sendParticles(ParticleTypes.EXPLOSION, player.getX(), player.getY() + 0.2, player.getZ(), 3, 0.8, 0.1, 0.8, 0.0);
      level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, player.getX(), player.getY() + 0.1, player.getZ(), 18, 1.4, 0.05, 1.4, 0.02);
      level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.MACE_SMASH_GROUND_HEAVY, SoundSource.PLAYERS, 0.8F, 0.9F);
      return hit;
   }

   /** Landings: the air step comes back, and a plunge lands. */
   @SubscribeEvent
   public static void onPlayerTick(net.neoforged.neoforge.event.tick.PlayerTickEvent.Post event) {
      if (!(event.getEntity() instanceof ServerPlayer player)) {
         return;
      }
      if (!player.onGround() && player.getTags().contains(AIR_JUMP_TAG)) {
         AIR_JUMPED.add(player.getUUID());
      }
      if (AIR_STEPPED.isEmpty() && AIR_JUMPED.isEmpty() && PLUNGING.isEmpty()) {
         return;
      }
      double[] plunge = PLUNGING.get(player.getUUID());
      if (plunge != null) {
         player.resetFallDistance();
         if (player.onGround() || player.isInWater()) {
            land(player, Math.max(0.0, plunge[0] - player.getY()));
         } else if (player.level().getGameTime() - (long)plunge[1] > 100L) {
            PLUNGING.remove(player.getUUID());
         }
      }
      if (player.onGround() || player.isInWater() || player.onClimbable()) {
         AIR_STEPPED.remove(player.getUUID());
         AIR_JUMPED.remove(player.getUUID());
      }
   }

   /** A plunge costs no fall damage, nor does the landing after a second jump: the air step or the Air Jump enchantment. */
   @SubscribeEvent
   public static void onFall(net.neoforged.neoforge.event.entity.living.LivingFallEvent event) {
      if (event.getEntity() instanceof ServerPlayer player && PLUNGING.containsKey(player.getUUID())) {
         event.setCanceled(true);
      } else if (event.getEntity() instanceof ServerPlayer player && (AIR_STEPPED.contains(player.getUUID()) || AIR_JUMPED.contains(player.getUUID()))) {
         event.setDamageMultiplier(0.0F);
      }
   }

   @SubscribeEvent
   public static void onLogout(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent event) {
      AIR_STEPPED.remove(event.getEntity().getUUID());
      AIR_JUMPED.remove(event.getEntity().getUUID());
      PLUNGING.remove(event.getEntity().getUUID());
   }

   // ---------------------------------------------------------------- slide, launcher

   public static final double SLIDE_SPEED = 1.3;
   /** The share of its posture a creature in the way of a slide loses. */
   public static final float SLIDE_POSTURE = 0.3F;
   public static final int LAUNCH_COST = 20;
   public static final long LAUNCH_COOLDOWN = 100L;
   public static final long JUGGLE_TICKS = 50L;
   public static final float JUGGLE_FACTOR = 1.25F;
   /** Creatures a launcher threw, and the tick the bonus on them ends. */
   private static final Map<UUID, Long> JUGGLED = new HashMap<>();

   /** Whether a dodge at this angle by this hunter is a slide: sprinting, and going forwards. */
   public static boolean slides(ServerPlayer player, int angle) {
      return player.isSprinting() && (angle <= 20 || angle >= 340);
   }

   /** A slide bowls into what is in its way: posture off each creature within four blocks ahead, and a shove aside. */
   static int bowl(ServerPlayer player, double yaw) {
      Vec3 ahead = new Vec3(-Math.sin(yaw), 0.0, Math.cos(yaw));
      Vec3 middle = player.position().add(ahead.scale(2.2));
      int hit = 0;
      for (LivingEntity target : player.level().getEntitiesOfClass(LivingEntity.class,
         new net.minecraft.world.phys.AABB(middle, middle).inflate(2.4, 1.2, 2.4),
         e -> e instanceof Mob && e.isAlive() && !FriendlyFire.pet(player, e))) {
         Vec3 to = target.position().subtract(player.position());
         double along = to.x * ahead.x + to.z * ahead.z;
         double across = to.x * ahead.z - to.z * ahead.x;
         if (along < -0.5 || along > 4.5 || Math.abs(across) > 1.4) {
            continue;
         }
         addPosture(target, maxPosture(target) * SLIDE_POSTURE, player);
         double side = across >= 0.0 ? 1.0 : -1.0;
         target.push(ahead.z * side * 0.45, 0.2, -ahead.x * side * 0.45);
         hit++;
      }
      return hit;
   }

   /**
    * A launcher: a melee hit landed while sneaking on the ground throws the creature into the air. Bosses are too heavy.
    * Returns true if it went up.
    */
   public static boolean launcher(ServerPlayer player, LivingEntity target) {
      PlayerData data = Sys.data(player);
      long now = player.level().getGameTime();
      long ready = data.time("launch.cd");
      if (!(target instanceof Mob) || !target.isAlive() || Events.category(target) == Events.Category.BOSS
         || now < ready && ready - now <= LAUNCH_COOLDOWN || !spend(player, data, LAUNCH_COST)) {
         return false;
      }
      data.time("launch.cd", now + LAUNCH_COOLDOWN);
      Vec3 away = target.position().subtract(player.position()).multiply(1.0, 0.0, 1.0);
      away = away.lengthSqr() < 1.0E-4 ? Vec3.ZERO : away.normalize().scale(0.15);
      target.setDeltaMovement(away.x, 0.85, away.z);
      target.hurtMarked = true;
      target.setOnGround(false);
      JUGGLED.put(target.getUUID(), now + JUGGLE_TICKS);
      ((net.minecraft.server.level.ServerLevel) player.level()).sendParticles(ParticleTypes.SWEEP_ATTACK, target.getX(), target.getY() + target.getBbHeight() * 0.5, target.getZ(), 2, 0.2, 0.3, 0.2, 0.0);
      player.level().playSound(null, target.getX(), target.getY(), target.getZ(), SoundEvents.PLAYER_ATTACK_KNOCKBACK, SoundSource.PLAYERS, 0.8F, 0.7F);
      player.syncData(SoloLeveling.DATA);
      return true;
   }

   public static boolean juggled(LivingEntity target) {
      Long until = JUGGLED.get(target.getUUID());
      return until != null && target.level().getGameTime() < until && !target.onGround();
   }

   /** A creature a launcher threw takes a quarter more from the hunter while it is still in the air. */
   @SubscribeEvent
   public static void onJuggle(LivingIncomingDamageEvent event) {
      if (JUGGLED.isEmpty() || !(event.getSource().getEntity() instanceof ServerPlayer)) {
         return;
      }
      LivingEntity target = event.getEntity();
      if (juggled(target)) {
         event.setAmount(event.getAmount() * JUGGLE_FACTOR);
      } else if (JUGGLED.containsKey(target.getUUID()) && target.level().getGameTime() >= JUGGLED.get(target.getUUID())) {
         JUGGLED.remove(target.getUUID());
      }
      if (JUGGLED.size() > 64) {
         JUGGLED.clear();
      }
   }
}
