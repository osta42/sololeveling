package com.sololeveling;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * A creature has hold of a hunter. A parry before it closes stops it (the caller strikes first and takes hold only if the
 * blow landed); a blow of another hunter on the creature, or its stagger, breaks it; nobody is seized twice within six seconds.
 */
@EventBusSubscriber(modid = SoloLeveling.MODID)
public final class Holds {
   private static final int AGAIN = 120;

   private static final class Hold {
      Mob by;
      ServerPlayer who;
      int left;
      double ahead, up;
      Consumer<ServerPlayer> then;
   }

   private static final class Flight {
      Mob by;
      ServerPlayer who;
      int left = 24;
      float amount;
   }

   private static final Map<UUID, Hold> HELD = new HashMap<>();
   private static final Map<UUID, Flight> FLYING = new HashMap<>();
   private static final Map<UUID, Long> FREE = new HashMap<>();

   private Holds() {
   }

   public static boolean can(ServerPlayer player) {
      return MobRules.grabs() && Fight.fair(player) && !player.isPassenger() && !HELD.containsKey(player.getUUID()) && FREE.getOrDefault(player.getUUID(), 0L) <= player.level().getGameTime();
   }

   public static boolean held(ServerPlayer player) {
      return HELD.containsKey(player.getUUID());
   }

   /** Whom this creature holds, or null. */
   public static ServerPlayer of(Mob mob) {
      for (Hold hold : HELD.values()) {
         if (hold.by == mob) {
            return hold.who;
         }
      }
      return null;
   }

   /**
    * Takes hold: the hunter hangs {@code ahead} blocks before the creature and {@code up} above its feet for this many ticks,
    * then {@code then} runs (usually {@link #toss}). Nothing of it runs if the hold is broken. False if they cannot be seized now.
    */
   public static boolean seize(Mob mob, ServerPlayer player, int ticks, double ahead, double up, Consumer<ServerPlayer> then) {
      if (!can(player) || of(mob) != null) {
         return false;
      }
      Hold hold = new Hold();
      hold.by = mob;
      hold.who = player;
      hold.left = ticks;
      hold.ahead = ahead;
      hold.up = up;
      hold.then = then;
      HELD.put(player.getUUID(), hold);
      return true;
   }

   /** Throws a hunter so far, at another hunter if one stands about that way, else straight ahead. Whoever they hit is hurt too, and so are they. */
   public static void toss(Mob mob, ServerPlayer player, double blocks, float amount) {
      double yaw = Math.toRadians(mob.getYRot());
      Vec3 ahead = new Vec3(-Math.sin(yaw), 0.0, Math.cos(yaw)), to = mob.position().add(ahead.scale(blocks));
      double best = blocks + 6.0;
      for (ServerPlayer other : java.util.List.copyOf(((ServerLevel)mob.level()).players())) {
         Vec3 way = other.position().subtract(mob.position());
         double far = way.horizontalDistance();
         if (other != player && Fight.fair(other) && far > 2.0 && far < best && way.normalize().dot(ahead) > 0.3 && mob.hasLineOfSight(other)) {
            best = far;
            to = other.position();
         }
      }
      Fight.fling(player, to, 0.9);
      Flight flight = new Flight();
      flight.by = mob;
      flight.who = player;
      flight.amount = amount;
      FLYING.put(player.getUUID(), flight);
   }

   private static void free(Hold hold) {
      HELD.remove(hold.who.getUUID());
      FREE.put(hold.who.getUUID(), hold.who.level().getGameTime() + AGAIN);
   }

   /** Lets go of whomever this creature holds. */
   public static void drop(Mob mob) {
      for (Hold hold : List.copyOf(HELD.values())) {
         if (hold.by == mob) {
            free(hold);
         }
      }
   }

   @SubscribeEvent
   public static void onTick(ServerTickEvent.Post event) {
      for (Hold hold : List.copyOf(HELD.values())) {
         ServerPlayer player = hold.who;
         if (!hold.by.isAlive() || hold.by.isRemoved() || Combat.staggered(hold.by) || !Fight.fair(player) || player.hasDisconnected() || player.level() != hold.by.level()) {
            free(hold);
            continue;
         }
         if (--hold.left <= 0) {
            free(hold);
            hold.then.accept(player);
            continue;
         }
         double yaw = Math.toRadians(hold.by.getYRot());
         Vec3 at = new Vec3(hold.by.getX() - Math.sin(yaw) * hold.ahead, hold.by.getY() + hold.up, hold.by.getZ() + Math.cos(yaw) * hold.ahead), way = at.subtract(player.position());
         if (way.lengthSqr() > 5.0 * 5.0) {
            // out of its hands: a skill or a command took them away
            free(hold);
            continue;
         }
         player.setDeltaMovement(way.scale(0.5));
         player.hurtMarked = true;
         player.fallDistance = 0.0F;
      }
      for (Flight flight : List.copyOf(FLYING.values())) {
         ServerPlayer player = flight.who;
         player.fallDistance = 0.0F;
         boolean over = --flight.left <= 0 || !Fight.fair(player) || !flight.by.isAlive() || flight.left < 18 && player.onGround();
         if (!over && flight.left < 22) {
            for (ServerPlayer other : java.util.List.copyOf(((ServerLevel)player.level()).players())) {
               if (other != player && Fight.fair(other) && other.distanceToSqr(player) < 1.8 * 1.8) {
                  if (Fight.hurt(other, Fight.area(flight.by), flight.amount)) {
                     Fight.throwBack(other, player.getX(), player.getZ(), 3.0, 0.35);
                  }
                  Fight.hurt(player, Fight.area(flight.by), flight.amount);
                  over = true;
                  break;
               }
            }
            if (!over && player.horizontalCollision) {
               Fight.hurt(player, Fight.area(flight.by), flight.amount * 0.5F);
               over = true;
            }
         }
         if (over) {
            FLYING.remove(player.getUUID());
         }
      }
   }

   /** A friend's blow frees whoever is held. */
   @SubscribeEvent
   public static void onHurt(LivingDamageEvent.Post event) {
      if (event.getEntity() instanceof Mob mob && event.getNewDamage() > 0.0F && event.getSource().getEntity() instanceof ServerPlayer friend) {
         for (Hold hold : List.copyOf(HELD.values())) {
            if (hold.by == mob && hold.who != friend) {
               free(hold);
            }
         }
      }
   }
}
