package com.sololeveling;

import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.phys.Vec3;

/** Bosses of other mods keep their own fights; whoever stays behind one for two seconds is struck back (docs/MOB-OVERHAUL.md, section 6; docs/jobs/boss.md). */
final class JobBoss implements MobJobs.Job {
   private static final int WARN = 16, COLOUR = 0xFF7A2A;
   /** Half seconds a hunter has been behind it. */
   private static final Map<Mob, Integer> BEHIND = new WeakHashMap<>();

   private static double reach(Mob mob) {
      return Math.min(mob.getBbWidth(), 8.0F) * 0.5 + 2.8;
   }

   private static boolean behind(Mob mob, ServerPlayer player, double reach) {
      Vec3 way = player.position().subtract(mob.position());
      double yaw = Math.toRadians(mob.yBodyRot), l = way.horizontalDistance();
      return Fight.fair(player) && l <= reach && l > 0.05 && player.getY() < mob.getY() + mob.getBbHeight() && player.getY() > mob.getY() - 2.0
         && (way.x * -Math.sin(yaw) + way.z * Math.cos(yaw)) / l < -0.35;
   }

   private static boolean anyone(Mob mob, ServerLevel level, double reach) {
      for (ServerPlayer player : java.util.List.copyOf(level.players())) {
         if (behind(mob, player, reach)) {
            return true;
         }
      }
      return false;
   }

   @Override
   public void roam(Mob mob, ServerPlayer target, ServerLevel level) {
      // a dragon is drawn the other way round, and what is unseen or unhurtable is in the middle of something of its own
      boolean there = !(mob instanceof EnderDragon) && !mob.isInvisible() && !mob.isInvulnerable() && anyone(mob, level, reach(mob));
      int now = BEHIND.getOrDefault(mob, 0);
      BEHIND.put(mob, there ? now + 1 : Math.max(0, now - 1));
   }

   @Override
   public MobJobs.Act begin(Mob mob, ServerPlayer target, ServerLevel level) {
      if (BEHIND.getOrDefault(mob, 0) < 4) {
         return null;
      }
      BEHIND.put(mob, 0);
      double reach = reach(mob);
      return age -> {
         double yaw = Math.toRadians(mob.yBodyRot);
         Vec3 at = mob.position().add(Math.sin(yaw) * reach * 0.55, 0.0, -Math.cos(yaw) * reach * 0.55);
         if (age == 0) {
            level.playSound(null, mob.getX(), mob.getY(), mob.getZ(), SoundEvents.RAVAGER_STEP, SoundSource.HOSTILE, 1.8F, 0.6F);
         }
         if (age < WARN) {
            if (age % 3 == 0) {
               DeepBoss.circle(level, at.x, at.y + 0.15, at.z, reach * 0.6, COLOUR, 18);
            }
            return true;
         }
         level.playSound(null, mob.getX(), mob.getY(), mob.getZ(), SoundEvents.PLAYER_ATTACK_KNOCKBACK, SoundSource.HOSTILE, 1.8F, 0.6F);
         Fx.shards(level, at.x, at.y + 0.6, at.z, 20, reach * 0.35, 0.35, COLOUR);
         for (ServerPlayer player : java.util.List.copyOf(level.players())) {
            if (behind(mob, player, reach + 0.4) && Fight.hurt(player, mob.damageSources().mobAttack(mob), MobJobs.power(mob, 0.7F))) {
               Fight.throwBack(player, mob.getX(), mob.getZ(), Fight.blocks(mob), 0.42);
            }
         }
         return false;
      };
   }

   @Override
   public int rest(Mob mob) {
      return 70;
   }
}
