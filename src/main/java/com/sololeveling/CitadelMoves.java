package com.sololeveling;

import net.minecraft.world.entity.Mob;

/** The Citadel's creatures' own moves (docs/MOB-OVERHAUL.md, section 5). */
final class CitadelMoves {
   private CitadelMoves() {
   }

   /** This creature's own, or null: then its job's. */
   static MobJobs.Job of(Mob mob) {
      return null;
   }
}
