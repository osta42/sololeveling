package com.sololeveling;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.TraceableEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.EntityInvulnerabilityCheckEvent;
import net.neoforged.neoforge.event.entity.EntityStruckByLightningEvent;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingKnockBackEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.level.ExplosionKnockbackEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;

/**
 * Members of one party cannot hurt each other (owner, 2026-12-27; docs/PARTY-FRIENDLY-FIRE.md). One question for every blow in
 * the game, whichever mod it comes from: which hunter is really behind it, and is the one it lands on another of their party?
 * It is asked before anything else about the blow, so nothing that hangs on a hit (knockback, fire, enchantments) follows.
 * Hurting oneself, monsters, and hunters outside the party is untouched.
 */
public final class FriendlyFire {
   /** Owners of owners (a cloud from a potion from a hunter) are followed this far. */
   private static final int DEEP = 8;
   /** When a member's blow on this hunter was last refused, until another blow lands: a push in the same tick belongs to it. */
   private static final Map<UUID, Long> REFUSED = new HashMap<>();

   private FriendlyFire() {
   }

   /** The hunter behind an entity: themselves, the rider of a mount, the owner of a pet or summon, whoever shot, threw or lit it. Null if none. */
   static UUID hunter(Entity entity) {
      Entity at = entity;
      for (int i = 0; i < DEEP && at != null; i++) {
         if (at instanceof Player player) {
            return player.getUUID();
         }
         if (at.getControllingPassenger() instanceof Player rider) {
            return rider.getUUID();
         }
         Entity next = null;
         if (at instanceof OwnableEntity owned) {
            next = owned.getOwner();
            if (next == null) {
               return owned.getOwnerUUID(); // the owner is out of the game or in another world: their party still counts
            }
         } else if (at instanceof TraceableEntity traced) {
            next = traced.getOwner();
         } else if (at instanceof LightningBolt bolt) {
            next = bolt.getCause();
         }
         at = next == at ? null : next;
      }
      return null;
   }

   /** True if {@code by}, or the hunter behind it, is another member of this hunter's party. */
   public static boolean friendly(Entity by, Entity target) {
      if (by == null || !(target instanceof ServerPlayer friend)) {
         return false;
      }
      Party.Group group = Party.of(friend);
      if (group == null) {
         return false;
      }
      UUID hunter = hunter(by);
      return hunter != null && !hunter.equals(friend.getUUID()) && Party.of(hunter) == group;
   }

   /** The same for a blow. Whoever caused it decides; what struck is only asked when the blow names nobody. */
   public static boolean friendly(DamageSource source, Entity target) {
      return friendly(source.getEntity() != null ? source.getEntity() : source.getDirectEntity(), target);
   }

   @SubscribeEvent(priority = EventPriority.LOWEST)
   public static void onBlow(EntityInvulnerabilityCheckEvent event) {
      if (friendly(event.getSource(), event.getEntity())) {
         event.setInvulnerable(true);
         REFUSED.put(event.getEntity().getUUID(), event.getEntity().level().getGameTime());
      }
   }

   /** Another blow gets through: a push after it is that blow's own. */
   @SubscribeEvent(priority = EventPriority.LOWEST)
   public static void onOther(LivingIncomingDamageEvent event) {
      REFUSED.remove(event.getEntity().getUUID());
   }

   /** Some weapons push without asking whether their blow landed. */
   @SubscribeEvent
   public static void onKnockback(LivingKnockBackEvent event) {
      Long at = event.getEntity() instanceof ServerPlayer ? REFUSED.get(event.getEntity().getUUID()) : null;
      if (at != null && at == event.getEntity().level().getGameTime()) {
         event.setCanceled(true);
      }
   }

   /** Explosions push by themselves, whatever became of their damage. */
   @SubscribeEvent
   public static void onExplosion(ExplosionKnockbackEvent event) {
      Explosion explosion = event.getExplosion();
      Entity by = explosion.getIndirectSourceEntity() != null ? explosion.getIndirectSourceEntity() : explosion.getDirectSourceEntity();
      if (friendly(by, event.getAffectedEntity())) {
         event.setKnockbackVelocity(Vec3.ZERO);
      }
   }

   /** Poison, wither, slowness and their like: their damage later names nobody, so they are refused when they are given. Helpful ones pass. */
   @SubscribeEvent(priority = EventPriority.LOWEST)
   public static void onEffect(MobEffectEvent.Applicable event) {
      if (event.getEffectInstance() != null && event.getEffectInstance().getEffect().value().getCategory() == MobEffectCategory.HARMFUL
         && friendly(event.getEffectSource(), event.getEntity())) {
         event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
      }
   }

   /** A bolt called by a member (a channelling trident): its damage names nobody. */
   @SubscribeEvent
   public static void onLightning(EntityStruckByLightningEvent event) {
      if (friendly(event.getLightning(), event.getEntity())) {
         event.setCanceled(true);
      }
   }

   /** Pets and summons do not turn on their owner's party. */
   @SubscribeEvent
   public static void onTarget(LivingChangeTargetEvent event) {
      if (friendly(event.getEntity(), event.getNewAboutToBeSetTarget())) {
         event.setCanceled(true);
      }
   }

   @SubscribeEvent
   public static void onStop(ServerStoppedEvent event) {
      REFUSED.clear();
   }
}
