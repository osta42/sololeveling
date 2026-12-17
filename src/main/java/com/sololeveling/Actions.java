package com.sololeveling;

import net.minecraft.server.level.ServerPlayer;

/** What the client can ask for through {@link Net.Action}. Every request is checked again here. */
public final class Actions {
   /** a = slot. */
   public static final int CAST = 0;
   /** a = slot, b = skill ordinal, or -1 to empty the slot. */
   public static final int ASSIGN = 1;
   /** a = skill ordinal: spend a Skill Rune on it. */
   public static final int UPGRADE = 2;

   /** Claim the finished daily quest. */
   public static final int QUEST_CLAIM = 3;
   /** a = job ordinal: begin its trial. */
   public static final int JOB_TRIAL = 4;
   /** Try to bind the remnant of the last kill. */
   public static final int SHADE_BIND = 5;
   /** Call the shades, or send them away. */
   public static final int SHADE_CALL = 6;
   /** a = roster index: let a shade go. */
   public static final int SHADE_RELEASE = 7;

   /** a = direction in degrees, clockwise from the facing. */
   public static final int DODGE = 8;
   public static final int PARRY = 9;
   /** Begin the trial for the next rank. */
   public static final int RANK_TRIAL = 10;
   /** a = direction in degrees clockwise from the facing, or 360 for straight up. */
   public static final int AIR_STEP = 11;
   public static final int PLUNGE = 12;
   /** a = floor of the Spire to go to, chosen in the menu at the dais. */
   public static final int SPIRE_ENTER = 13;

   private Actions() {
   }

   static void handle(ServerPlayer player, int op, int a, int b) {
      switch (op) {
         case CAST -> Skills.cast(player, a);
         case ASSIGN -> Skills.assign(player, a, b);
         case UPGRADE -> {
            Skills.Skill[] skills = Skills.Skill.values();
            if (a >= 0 && a < skills.length) {
               Skills.upgrade(player, skills[a]);
            }
         }
         case QUEST_CLAIM -> Quests.claim(player);
         case JOB_TRIAL -> {
            Jobs.Job[] jobs = Jobs.Job.values();
            if (a > 0 && a < jobs.length) {
               Jobs.beginTrial(player, jobs[a]);
            }
         }
         case SHADE_BIND -> Shades.bind(player, player.getRandom().nextFloat());
         case SHADE_CALL -> Shades.toggle(player);
         case SHADE_RELEASE -> Shades.release(player, a);
         case DODGE -> Combat.dodge(player, Math.floorMod(a, 360));
         case PARRY -> Combat.parry(player);
         case RANK_TRIAL -> Trials.begin(player);
         case AIR_STEP -> Combat.airStep(player, a);
         case PLUNGE -> Combat.plunge(player);
         case SPIRE_ENTER -> Floors.enter(player, a);
         default -> {
         }
      }
   }
}
