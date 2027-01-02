package com.sololeveling;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.TickTask;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.ExplosionEvent;

/** Exploders (docs/MOB-OVERHAUL.md, section 6; docs/jobs/burst.md): round behind a hunter, a warned leap onto them, and a blast that throws far. */
@EventBusSubscriber(modid = SoloLeveling.MODID)
final class JobBurst implements MobJobs.Job {
   private static final int WARN = 16, COLOUR = 0x7CFF6A;

   /** Walks to where the hunter is not looking. */
   @Override
   public void roam(Mob mob, ServerPlayer target, ServerLevel level) {
      double far = mob.distanceTo(target);
      if (far < 5.0 || far > 18.0 || !mob.onGround()) {
         return;
      }
      Vec3 look = flat(target.getLookAngle()), from = flat(mob.position().subtract(target.position()));
      if (from.dot(look) > 0.2) {
         // still before their eyes: round the side it is on already
         double side = look.x * from.z - look.z * from.x >= 0.0 ? 1.0 : -1.0;
         Vec3 to = target.position().add(new Vec3(-look.z * side, 0.0, look.x * side).scale(7.0)).subtract(look.scale(3.0));
         mob.getNavigation().moveTo(to.x, to.y, to.z, 1.15);
      }
   }

   private static Vec3 flat(Vec3 v) {
      Vec3 f = new Vec3(v.x, 0.0, v.z);
      return f.lengthSqr() < 1.0E-4 ? new Vec3(1.0, 0.0, 0.0) : f.normalize();
   }

   @Override
   public MobJobs.Act begin(Mob mob, ServerPlayer target, ServerLevel level) {
      double far = mob.distanceTo(target);
      if (far < 5.0 || far > 13.0 || !mob.onGround() || mob.isInWater() || target.getY() > mob.getY() + 4.0 || !mob.hasLineOfSight(target)
         || !level.getBlockState(BlockPos.containing(mob.getX(), mob.getY() + mob.getBbHeight() + 1.0, mob.getZ())).getCollisionShape(level, mob.blockPosition()).isEmpty()) {
         return null;
      }
      Vec3 back = flat(target.getLookAngle());
      Vec3 to = target.position().subtract(back.scale(1.5));
      return new MobJobs.Act() {
         @Override
         public boolean tick(int age) {
            mob.getNavigation().stop();
            mob.getLookControl().setLookAt(to.x, to.y + 1.0, to.z, 40.0F, 40.0F);
            if (age == 0) {
               level.playSound(null, mob.getX(), mob.getY(), mob.getZ(), SoundEvents.CREEPER_PRIMED, SoundSource.HOSTILE, 1.4F, 1.4F);
            }
            if (age < WARN) {
               if (age % 3 == 0) {
                  DeepBoss.circle(level, to.x, to.y + 0.1, to.z, 2.2, COLOUR, 14);
                  Fx.motes(level, mob.getX(), mob.getY() + 0.3, mob.getZ(), 4, 0.3, 0.05, COLOUR);
               }
               return true;
            }
            if (age == WARN) {
               level.playSound(null, mob.getX(), mob.getY(), mob.getZ(), SoundEvents.SLIME_JUMP, SoundSource.HOSTILE, 1.4F, 0.7F);
               Fight.fling(mob, to, 0.7);
               return true;
            }
            mob.fallDistance = 0.0F;
            return age < WARN + 40 && (age < WARN + 4 || !mob.onGround());
         }
      };
   }

   /** The blast: the game's own hurt, then everyone near is thrown out from the middle, and a splash where it does not reach. */
   @SubscribeEvent
   public static void onBlast(ExplosionEvent.Detonate event) {
      if (!(event.getLevel() instanceof ServerLevel level) || !(event.getExplosion().getDirectSourceEntity() instanceof Mob mob) || !MobRules.jobs()
         || MobJobs.of(mob) != MobJobs.Kind.BURST || Mobs.level(mob) < Fight.FROM) {
         return;
      }
      Vec3 at = event.getExplosion().center();
      double full = event.getExplosion().radius() * 1.33;
      float splash = MobJobs.power(mob, 0.5F);
      // after the game has done its own
      level.getServer().tell(new TickTask(level.getServer().getTickCount(), () -> {
         DeepBoss.circle(level, at.x, at.y + 0.2, at.z, full + Fight.SPLASH, COLOUR, 36);
         level.sendParticles(ParticleTypes.EXPLOSION, at.x, at.y + 0.5, at.z, 6, full * 0.4, 0.4, full * 0.4, 0.0);
         for (ServerPlayer player : java.util.List.copyOf(level.players())) {
            double d = player.position().distanceTo(at);
            if (!Fight.fair(player) || d > full + Fight.SPLASH) {
               continue;
            }
            Fight.hurt(player, Fight.area(mob), splash);
            if (player.isAlive()) {
               Fight.throwBack(player, at.x, at.z, d <= full * 0.5 ? 7.0 : d <= full ? 5.0 : 2.5, 0.45);
            }
         }
      }));
   }
}
