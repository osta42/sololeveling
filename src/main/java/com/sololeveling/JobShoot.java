package com.sololeveling;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;

/** Shooters: keep away, change place, a spread of three (docs/MOB-OVERHAUL.md, section 6). */
final class JobShoot implements MobJobs.Job {
   @Override
   public MobJobs.Act begin(Mob mob, ServerPlayer target, ServerLevel level) {
      return null;
   }
}
