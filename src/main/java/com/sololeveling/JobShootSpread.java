package com.sololeveling;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.AbstractHurtingProjectile;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/** Counts the shots shooters make of their own accord, and gives every fourth two twins, left and right. */
@EventBusSubscriber(modid = SoloLeveling.MODID)
public final class JobShootSpread {
   private record Fan(Projectile shot, Mob mob) {
   }

   private static final org.slf4j.Logger LOG = com.mojang.logging.LogUtils.getLogger();
   private static final double TURN = 11.0 * Mth.DEG_TO_RAD;
   private static final List<Fan> FANS = new ArrayList<>();
   /** Kinds that could not be copied once: left alone from then on. */
   private static final Set<EntityType<?>> BAD = new HashSet<>();
   private static boolean copying;

   private JobShootSpread() {
   }

   private static boolean ours(Mob mob) {
      return MobJobs.of(mob) == MobJobs.Kind.SHOOT && MobRules.jobs() && Mobs.level(mob) >= Fight.FROM && !(MobRules.citadel() && CitadelSpoils.ours(mob) && CitadelMoves.of(mob) != null);
   }

   /** Only what flies straight or in a plain arc: seeking things would all go the same way. */
   private static boolean plain(Projectile shot) {
      return (shot instanceof AbstractArrow || shot instanceof ThrowableProjectile && !(shot instanceof Hurled) || shot instanceof AbstractHurtingProjectile) && !BAD.contains(shot.getType());
   }

   @SubscribeEvent
   public static void onJoin(EntityJoinLevelEvent event) {
      if (copying || event.loadedFromDisk() || !(event.getLevel() instanceof ServerLevel level) || !(event.getEntity() instanceof Projectile shot) || !plain(shot)
         || !(shot.getOwner() instanceof Mob mob) || !ours(mob) || !(mob.getTarget() instanceof ServerPlayer)) {
         return;
      }
      JobShoot.Quiver quiver = JobShoot.quiver(mob);
      long now = level.getGameTime();
      if (quiver.lastShot == now && quiver.shots > 0) {
         // several at once are one shot
         return;
      }
      quiver.lastShot = now;
      quiver.shots++;
      if (quiver.ready) {
         // the warning must have been there for long enough: rapid fire goes on singly until then
         if (now - quiver.readyAt >= 12L) {
            quiver.ready = false;
            quiver.shots = 0;
            quiver.leave = true;
            FANS.add(new Fan(shot, mob));
         }
      } else if (quiver.shots >= 3) {
         quiver.ready = true;
         quiver.readyAt = now;
         JobShoot.glint(mob, level, true);
      }
   }

   /** At the end of the tick, when even those that are aimed only after they enter the world have their speed. */
   @SubscribeEvent
   public static void onServerTick(ServerTickEvent.Post event) {
      if (FANS.isEmpty()) {
         return;
      }
      List<Fan> now = List.copyOf(FANS);
      FANS.clear();
      for (Fan fan : now) {
         if (fan.shot.isRemoved() || !fan.shot.isAddedToLevel() || !fan.mob.isAlive() || fan.shot.getOwner() != fan.mob || fan.shot.getDeltaMovement().horizontalDistanceSqr() < 0.01 || !(fan.shot.level() instanceof ServerLevel level)) {
            continue;
         }
         copying = true;
         try {
            twin(fan, level, TURN);
            twin(fan, level, -TURN);
            level.playSound(null, fan.shot.getX(), fan.shot.getY(), fan.shot.getZ(), SoundEvents.CROSSBOW_SHOOT, SoundSource.HOSTILE, 1.2F, 0.7F);
         } catch (RuntimeException e) {
            BAD.add(fan.shot.getType());
            LOG.error("Could not copy the shot {}: it stays single", EntityType.getKey(fan.shot.getType()), e);
         } finally {
            copying = false;
         }
      }
   }

   private static void twin(Fan fan, ServerLevel level, double turn) {
      CompoundTag tag = new CompoundTag();
      fan.shot.saveWithoutId(tag);
      tag.remove("UUID");
      tag.remove("Passengers");
      if (!(fan.shot.getType().create(level) instanceof Projectile twin)) {
         return;
      }
      twin.load(tag);
      twin.setOwner(fan.mob);
      Vec3 way = fan.shot.getDeltaMovement().yRot((float)turn);
      twin.setDeltaMovement(way);
      // arrows look along their way, fireballs and the like turn by themselves
      twin.setYRot((float)(Mth.atan2(way.x, way.z) * Mth.RAD_TO_DEG));
      twin.yRotO = twin.getYRot();
      twin.hasImpulse = true;
      if (twin instanceof AbstractArrow arrow) {
         arrow.pickup = AbstractArrow.Pickup.DISALLOWED;
      }
      level.addFreshEntity(twin);
   }

   @SubscribeEvent
   public static void onStopped(ServerStoppedEvent event) {
      FANS.clear();
   }
}
