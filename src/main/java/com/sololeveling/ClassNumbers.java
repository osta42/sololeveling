package com.sololeveling;

/**
 * Every number of the Blade Dancer, the Berserker and the Guardian, in one place to tune (owner, 2026-12-26: "the other
 * classes need to be mega buffed", "i want teh classes to all be up to standard"). All of them are a builder's picks; the
 * sums behind them, and the bench they are worked out on, are in docs/CLASSES.md.
 *
 * <p>POWER is {@link Jobs#power}: attack damage times the class's own multiplier. On the bench one point of it is 3.1 damage.
 */
public final class ClassNumbers {
   private ClassNumbers() {
   }

   // ---------------------------------------------------------------- blows

   /** What each class makes of a blow, a skill of blows and a Weapon Art. */
   public static float BLADE_DANCER = 1.5F, BERSERKER = 1.7F, GUARDIAN = 1.0F;
   /** A Berserker's slow weapons (axes, hammers, maces, great blades) on top of that: x2.1 in all. */
   public static float HEAVY = 1.235F;
   /** A Guardian's blows grow by this share of their full health over their attack damage, so Vitality hits too; */
   public static float WEIGHT = 0.08F;

   /** Blows as they were in 2.76.0, for the measuring run: the skills and gauges alone. */
   static void plainBlows() {
      BLADE_DANCER = BERSERKER = GUARDIAN = HEAVY = 1.0F;
      WEIGHT = 0.0F;
   }

   /** this much more at most, for someone with a bare hand and all the health in the world. */
   public static final float WEIGHT_MOST = 2.0F;
   /** A Berserker's extra damage with no health left. */
   public static final float BRINK = 0.5F;

   // ---------------------------------------------------------------- the gauges, 0 to 100

   /** Ticks after the last blow before Flow and Fury, and Resolve, drain; and how much goes every 5 ticks. */
   public static final int REST = 100, REST_RESOLVE = 200;
   public static final float DRAIN = 2.5F;

   /** Resolve for a blow dealt, a parry, and a whole bar of health lost. */
   public static final float RESOLVE_BLOW = 2.0F, RESOLVE_PARRY = 15.0F, RESOLVE_HURT = 200.0F;
   /** What full Resolve takes off a blow, and what it makes of the Aegis or the Gatebreaker that spends it. */
   public static final float RESOLVE_GUARD = 0.2F, RESOLVE_SPENT = 1.5F;

   /** Fury for a blow dealt and for a whole bar of health lost. */
   public static final float FURY_BLOW = 4.0F, FURY_HURT = 300.0F;
   /** Full Fury: this much more damage, and this share of full health back for each blow. */
   public static final float FURY_DAMAGE = 0.3F, FURY_HEAL = 0.02F;

   /** Flow for a blow dealt and for one slipped or parried. */
   public static final float FLOW_BLOW = 6.0F, FLOW_SLIP = 25.0F;
   /** Full Flow: this much more damage, and this chance that a creature's blow misses. */
   public static final float FLOW_DAMAGE = 0.2F, FLOW_MISS = 0.2F;
   /** What a slipped blow takes off the dancer's own cooldowns, in ticks. */
   public static final int SLIP_TICKS = 40;

   // ---------------------------------------------------------------- Guardian (L is the skill's level)

   /** The party close by takes this much less from creatures. */
   public static final float COVER = 0.15F;
   public static final double COVER_RADIUS = 10.0;
   /** Bulwark Cry strikes back for this much POWER, this often at most at one creature, in ticks. */
   public static final float BULWARK_ANSWER = 1.5F;
   public static final int BULWARK_GAP = 10;

   public static final double GATE_RANGE = 5.0;
   public static final float GATE_POSTURE = 0.4F, GATE_POSTURE_BOSS = 0.2F;

   public static float gate(int level) {
      return 7.0F + 0.4F * level;
   }

   public static final double SANCTUM_RADIUS = 7.0;
   public static final int SANCTUM_TICKS = 200, SANCTUM_EVERY = 20;

   public static float sanctum(int level) {
      return 1.0F + 0.04F * level;
   }

   /** Share of full health a second. */
   public static float sanctumHeal(int level) {
      return 0.02F + 0.001F * level;
   }

   public static final double WALL_RADIUS = 16.0, WALL_BURST = 8.0;
   /** What the wall holds off a friend's blow, how much of that reaches the Guardian, and what they take of everything. */
   public static final float WALL_HOLDS = 0.8F, WALL_SHARE = 1.0F / 3.0F, WALL_SELF = 0.5F;
   /** The burst is up to this many times as strong for what was held: all of it at one full bar of the Guardian's health. */
   public static final float WALL_MOST = 3.0F;

   public static int wallTicks(int level) {
      return 160 + 8 * level;
   }

   public static float wallBurst(int level) {
      return 10.0F + 0.5F * level;
   }

   // ---------------------------------------------------------------- Berserker

   /** Blood Oath gives back this share of full health a blow at most. */
   public static final float OATH_MOST = 0.08F;

   public static final double WARPATH_SPEED = 1.1;
   public static final float WARPATH_FURY = 10.0F;

   public static double warpathLength(int level) {
      return 10.0 + 0.4 * level;
   }

   public static float warpath(int level) {
      return 6.0F + 0.4F * level;
   }

   public static final double[] HARVEST = {3.0, 4.5, 6.0};
   public static final int HARVEST_EVERY = 8;
   /** Share of full health back for each creature struck, and for one sweep at most. */
   public static final float HARVEST_HEAL = 0.04F, HARVEST_MOST = 0.2F;

   public static float harvest(int level) {
      return 4.0F + 0.2F * level;
   }

   public static int unbowedTicks(int level) {
      return 160 + 8 * level;
   }

   public static final float UNBOWED_HEAL = 0.3F;

   // ---------------------------------------------------------------- Blade Dancer

   public static int slipstreamTicks(int level) {
      return 160 + 8 * level;
   }

   /** One dodge in the Slipstream, and how far it cuts. */
   public static float slipstream(int level) {
      return 2.0F + 0.1F * level;
   }

   public static final double SLIPSTREAM_LENGTH = 4.5;

   public static final double WALTZ_RADIUS = 4.5;
   public static final int WALTZ_CUTS = 16, WALTZ_EVERY = 5;

   public static float waltz(int level) {
      return 0.8F + 0.04F * level;
   }

   public static final double DANCE_RANGE = 8.0;
   public static final int DANCE_CUTS = 12, DANCE_EVERY = 3;
   /** Last Dance without any Flow. */
   public static final float DANCE_LEAST = 0.5F;

   public static float dance(int level) {
      return 1.0F + 0.05F * level;
   }

   public static float danceLast(int level) {
      return 10.0F + 0.8F * level;
   }
}
