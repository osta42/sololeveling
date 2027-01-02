package com.sololeveling;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

/**
 * Whom a creature attacks (docs/MOB-OVERHAUL.md, section 3): mostly whoever hurt it most lately, never one hunter more than
 * twice running while another is in reach, whoever was left alone for eight seconds first, and at most half a group on one.
 */
@EventBusSubscriber(modid = SoloLeveling.MODID)
public final class Threat {
   private static final int ALONE = 160;

   private static final class Mind {
      final Map<UUID, Float> hurt = new HashMap<>();
      final Map<UUID, Long> seen = new HashMap<>();
      long drained;
      UUID last;
      int running;
   }

   private static final Map<Mob, Mind> MINDS = new WeakHashMap<>();

   private Threat() {
   }

   @SubscribeEvent
   public static void onHurt(LivingDamageEvent.Post event) {
      if (event.getEntity() instanceof Mob mob && event.getSource().getEntity() instanceof ServerPlayer hunter) {
         MINDS.computeIfAbsent(mob, m -> new Mind()).hurt.merge(hunter.getUUID(), event.getNewDamage(), Float::sum);
      }
   }

   /** The next one to attack out of these, and remembers it. Null if there is nobody. */
   public static ServerPlayer choose(Mob mob, List<ServerPlayer> all) {
      if (all.isEmpty()) {
         return null;
      }
      Mind mind = MINDS.computeIfAbsent(mob, m -> new Mind());
      long now = mob.level().getGameTime();
      if (now - mind.drained > 100L) {
         // what was done long ago counts less and less
         mind.drained = now;
         mind.hurt.replaceAll((id, much) -> much * 0.6F);
      }
      float most = 1.0F;
      for (ServerPlayer hunter : all) {
         most = Math.max(most, mind.hurt.getOrDefault(hunter.getUUID(), 0.0F));
         mind.seen.putIfAbsent(hunter.getUUID(), now);
      }
      Map<UUID, Integer> crowd = all.size() > 1 ? crowd(mob) : Map.of();
      int group = 1 + crowd.values().stream().mapToInt(Integer::intValue).sum();
      ServerPlayer best = null;
      double top = Double.NEGATIVE_INFINITY;
      for (ServerPlayer hunter : all) {
         UUID id = hunter.getUUID();
         double score = mind.hurt.getOrDefault(id, 0.0F) / most + 0.6 / (1.0 + hunter.distanceTo(mob) / 8.0) + mob.getRandom().nextDouble() * 0.5;
         long alone = now - mind.seen.get(id);
         if (alone > ALONE) {
            score += 2.0 + alone / 400.0;
         }
         if (id.equals(mind.last) && mind.running >= 2) {
            score -= 4.0;
         }
         if (crowd.getOrDefault(id, 0) + 1 > (group + 1) / 2) {
            score -= 1.5;
         }
         if (score > top) {
            top = score;
            best = hunter;
         }
      }
      mind.running = best.getUUID().equals(mind.last) ? mind.running + 1 : 1;
      mind.last = best.getUUID();
      mind.seen.put(mind.last, now);
      return best;
   }

   /** Whom this creature chose last, or null. */
   private static UUID on(Mob mob) {
      Mind mind = MINDS.get(mob);
      return mind == null ? null : mind.last;
   }

   private static Map<UUID, Integer> crowd(Mob mob) {
      Map<UUID, Integer> crowd = new HashMap<>();
      for (Mob other : mob.level().getEntitiesOfClass(Mob.class, mob.getBoundingBox().inflate(24.0, 8.0, 24.0), other -> other != mob && other.isAlive())) {
         UUID id = on(other);
         if (id != null) {
            crowd.merge(id, 1, Integer::sum);
         }
      }
      return crowd;
   }

   /** Creatures of other mods: they fight one of the party already, and look round every few seconds. Nobody outside the party is drawn in. */
   @SubscribeEvent
   public static void onTick(EntityTickEvent.Post event) {
      if (!(event.getEntity() instanceof Mob mob) || mob instanceof DeepBoss || Mobs.spared(mob) || Guards.is(mob) || !(mob.level() instanceof ServerLevel level) || (mob.tickCount + mob.getId()) % 60 != 0
         || !MobRules.targets() || !(mob.getTarget() instanceof ServerPlayer now)) {
         return;
      }
      List<ServerPlayer> all = new ArrayList<>();
      for (ServerPlayer hunter : java.util.List.copyOf(level.players())) {
         if ((hunter == now || Party.sameParty(hunter, now)) && hunter.isAlive() && !hunter.isSpectator() && !hunter.isCreative() && hunter.distanceToSqr(mob) < 28.0 * 28.0 && mob.canAttack(hunter)) {
            all.add(hunter);
         }
      }
      if (all.size() > 1) {
         ServerPlayer next = choose(mob, all);
         if (next != now) {
            mob.setTarget(next);
         }
      }
   }
}
