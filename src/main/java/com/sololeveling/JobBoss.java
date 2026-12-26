package com.sololeveling;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;

/** Bosses of other mods: an answer to whoever stays behind them (docs/MOB-OVERHAUL.md, section 6). */
final class JobBoss implements MobJobs.Job {
   @Override
   public MobJobs.Act begin(Mob mob, ServerPlayer target, ServerLevel level) {
      return null;
   }
}
