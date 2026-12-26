package com.sololeveling;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;

/** Flankers: round and in from behind (docs/MOB-OVERHAUL.md, section 6). */
final class JobFlank implements MobJobs.Job {
   @Override
   public MobJobs.Act begin(Mob mob, ServerPlayer target, ServerLevel level) {
      return null;
   }
}
