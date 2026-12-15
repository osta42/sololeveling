package com.sololeveling;

/** Jobs (phase 4). A hunter has none until the job change at level 40. */
public final class Jobs {
   public enum Job {
      NONE, BLADE_DANCER, BERSERKER, MAGE, RANGER, GUARDIAN, SUMMONER;

      public String key() {
         return "job.solo_leveling." + this.name().toLowerCase(java.util.Locale.ROOT);
      }
   }

   private Jobs() {
   }

   public static Job of(PlayerData data) {
      Job[] jobs = Job.values();
      return jobs[Math.clamp(data.num("job"), 0, jobs.length - 1)];
   }

   /** What the job does to a skill's mana cost. */
   public static float manaCostFactor(PlayerData data) {
      return of(data) == Job.MAGE ? 0.8F : 1.0F;
   }

   /** Extra combo hits the job allows. */
   public static int comboBonus(PlayerData data) {
      return of(data) == Job.BLADE_DANCER ? 2 : 0;
   }
}
