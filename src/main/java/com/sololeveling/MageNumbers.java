package com.sololeveling;

import java.util.Map;

/**
 * Every number of the Mage and of the spell mods' spells, in one place to tune (owner, 2026-12-26: "leave the numbers ra
 * for now ill tune them later"). The 5,000 to 10,000 of a cooldown spell was the owner's;
 * 10,000 to 20,000 since 2026-12-27 (owner: "maybe they need a buff, the system spells totally dominate the scroll"), and that
 * doubling, like the rest, is a builder's pick.
 * The sums behind them are in docs/SKILLS.md, "The Mage".
 *
 * <p>The bench: a level 100 Mage with every point spent, 100 Intelligence and a Skyforged staff, on a level 100 creature,
 * no robes, no critical hit, no combo. Robes, runes, mastery and combo come on top.
 */
public final class MageNumbers {
   private MageNumbers() {
   }

   /**
    * What all of a Mage's damage is multiplied by at the end: spells, a staff's bolts, skills, summons, either path (owner, 2026-12-27:
    * "nerf the mage damage stats by 10 percent"). The numbers of the bench below are before this. Healing is not touched.
    */
   public static final float DAMAGE = 0.9F;

   /**
    * What a System skill does in a Mage's hands, over its own formula (owner, 2026-12-27: "buff the system skills as they are far
    * outclassed, not the full mana bar skill tho"). On the bench, before {@link #DAMAGE}: Lance 14,000, Rimebind 15,000, Ember
    * Field 24,000 to the end; the general and boss skills 5,000 to 13,000. Last Word, blades and Severance's share stay.
    */
   public static float skill(Skills.Skill skill) {
      return skill == null ? 1.0F : switch (skill) {
         case ARCANE_LANCE -> 1.75F;
         case RIMEBIND -> 3.0F;
         case EMBER_FIELD -> 4.0F;
         case GRASP, REND, SUNDER, GRAVEWELL, BREAKING_ROAR, CINDERFALL -> 8.0F;
         default -> 1.0F;
      };
   }

   // ---------------------------------------------------------------- what a whole cast does on the bench

   /** Without a cooldown: this at a cast of one second or less, */
   public static final float QUICK = 2000.0F;
   /** and this at one and a half or more. */
   public static final float QUICK_SLOW = 2500.0F;
   /** With a cooldown: this from {@link #SHORT_FROM} to {@link #SHORT_TO} seconds, */
   public static final float SHORT = 10000.0F;
   public static final float SHORT_FROM = 8.0F, SHORT_TO = 10.0F;
   /** rising to this at {@link #LONG_FROM} seconds and more. The seconds of a held beam count with its cooldown. */
   public static final float LONG = 20000.0F;
   public static final float LONG_FROM = 20.0F;
   /** The least a Mage's spell is multiplied by, whatever the numbers above say: what every one had before. */
   public static final float FLOOR = Jobs.MAGE_SPELL;

   /** What one point of a spell's coefficient does on the bench before the Mage's own factor: 69.3 power x 2 x 3.88 x 0.8. */
   public static final float BENCH = 430.2F;

   /**
    * How many times its power a whole cast lands on one target, for the spells whose own file does not say it (how many
    * stars or summons land). Any other is worked out from its file, so a new spell needs no line here.
    */
   public static final Map<String, Float> LANDED = Map.of(
      "wizards:fire_meteor", 2.1F,
      "wizards:frost_blizzard", 6.3F,
      "wizards:arcane_barrage", 5.7F,
      // about 15.5 land, which would put it at its aim. The owner, 2026-12-27: "maybe let's nerf it a bit". 5.6 was 61,000 a cast in the
      // whole pack; 8.6 is about 40,000, still the strongest scroll
      "wizards:fire_hydra", 8.6F,
      "wizards:fire_wall", 12.0F,
      "wizards:frost_elemental", 17.9F,
      "wizards:frost_spikes", 0.5F,
      "paladins:immolation", 0.8F,
      "paladins:blessed_strikes", 2.5F);

   /** A Silent Gear staff's bolts in a Mage's hands, over what they were. */
   public static final float STAFF_BOLT = 2.5F;

   // ---------------------------------------------------------------- the Mage's skills (before level and defence: x3.1 on the bench)

   /** Arcane Lance: 8,000 on the bench at skill level 10. */
   public static float lance(int intelligence, int level, float staff) {
      return 10.0F + 2.0F * intelligence + 4.0F * level + 33.6F * staff;
   }

   /** Rimebind: 5,000. */
   public static float rime(int intelligence, int level, float staff) {
      return 2.0F + intelligence + 3.0F * level + 21.3F * staff;
   }

   /** One tick of Ember Field; 6,000 for a creature that stands in it to the end. */
   public static float ember(int intelligence, int level, float staff) {
      return 0.3F * intelligence + 0.5F * level + 1.24F * staff;
   }

   /** Last Word with full mana: 15,000. Less in proportion with less. */
   public static float lastWord(int intelligence, int level, float staff) {
      return 20.0F + 3.0F * intelligence + 10.0F * level + 63.7F * staff;
   }

   /** A melee weapon's move or a rogue's or warrior's skill: this at {@link #SKILL_FROM} seconds of cooldown, rising to the long one at {@link #SKILL_TO}. */
   public static final float SKILL_MANA = 25.0F, SKILL_MANA_LONG = 45.0F, SKILL_FROM = 8.0F, SKILL_TO = 30.0F;
   /** Mana, before the Mage's 20% discount: 40 for a quick spell, 100 for one of 8 to 10 seconds, 150 for one of 20 and more. */
   public static final float MANA_QUICK = 50.0F, MANA_SHORT = 125.0F, MANA_LONG = 187.5F;

   /**
    * With more mana than this in all, an Attack Mage's spells with a cooldown cost more in proportion (all above {@link #MANA_QUICK}), so that
    * a deep pool cannot repeat a string of them for ever (owner, 2026-12-27: "make scroll spells use mana i was able to string 8 spells").
    * With the 1,375 of 100 Intelligence: 193 for one of 8 to 10 seconds, 320 for one of 20 and more. Quick spells stay at 40.
    */
   public static final float MANA_POOL = 540.0F;

   public static final double EMBER_RANGE = 24.0;
   public static final double EMBER_RADIUS = 4.5;
   public static final int EMBER_TICKS = 160, EMBER_EVERY = 10;
   public static final double WORD_RANGE = 28.0;
   /** From the word to the blow, in ticks. */
   public static final int WORD_DELAY = 14;
   /** Last Word needs at least this share of full mana. */
   public static final float WORD_LEAST = 0.1F;

   /** Overchannel: 10 seconds at skill level 10. */
   public static int overchannelTicks(int level) {
      return 140 + 6 * level;
   }

   public static final float OVERCHANNEL_DAMAGE = 1.5F;
   public static final int OVERCHANNEL_MANA = 2;
   /** The least time between two instant spells, in ticks. */
   public static final int OVERCHANNEL_GAP = 8;
   /** A held beam cannot be instant: it runs this much faster and does the same in all. */
   public static final float OVERCHANNEL_HASTE = 2.0F;

   public static final int SHELL_LEVEL = 40;
   /** Mana Shell: this share of a blow is taken by mana, */
   public static final float SHELL_SHARE = 0.25F;
   /** at this much mana for a point of health. */
   public static final float SHELL_MANA = 1.0F;

   // ---------------------------------------------------------------- element marks

   public static final int MARK_TICKS = 160;
   /** Fire and frost: this share of the spell's damage to everything round the target. */
   public static final float BURST_SHARE = 0.5F;
   public static final double BURST_RADIUS = 4.0;
   /** Frost and arcane: this share, on the target alone. */
   public static final float SHATTER_SHARE = 0.75F;
   /** Arcane and fire: this share on the target, and its mark goes over to what is near. */
   public static final float SPREAD_SHARE = 0.25F;
   public static final double SPREAD_RADIUS = 7.0;
   public static final int SPREAD_MOST = 6;
   /** Lightning and frost: this share on the target and on each of so many others the charge runs on to. */
   public static final float CONDUCT_SHARE = 0.4F;
   public static final int CONDUCT_LEAPS = 3;
   public static final double CONDUCT_RADIUS = 6.0;
   /** Lightning and fire: this share, and the target is thrown. */
   public static final float OVERLOAD_SHARE = 0.6F;
   /** Lightning and arcane: this share, and this much of the spell's mana back. */
   public static final float SIPHON_SHARE = 0.25F, SIPHON_MANA = 0.5F;
   /** A spell of many hits sets a mark off with one of them, which counts as this many at most. */
   public static final int MARK_HITS = 5;
   /** Ember Field sets a creature's mark off this often at most, in ticks. */
   public static final int EMBER_MARK_GAP = 40;

   // ---------------------------------------------------------------- posture

   /** The most of a creature's posture one cast takes: a spell with a cooldown, and one without (or a staff's bolt). */
   public static final float POSTURE = 0.2F, POSTURE_QUICK = 0.1F;

   // ---------------------------------------------------------------- the support's path (owner, 2026-12-26: "an attack mage and support mage"; the numbers are a builder's picks)

   /** What a Support Mage's own damage is multiplied by, all of it. */
   public static final float SUPPORT_DAMAGE = 0.5F;
   /** Ticks without a blow given or taken before the path can be changed. */
   public static final int PATH_CALM = 200;
   /** How far one friend is helped, a hymn is heard and none shall fall; and how far the skills for the whole party reach. */
   public static final double HELP_RANGE = 24.0, PARTY_RANGE = 16.0;
   /** How near the crosshair a friend must be: the cosine of about 9 degrees. */
   public static final double HELP_AIM = 0.988;

   /** Healing or shielding oneself. */
   public static final float HEAL_SELF = 0.5F;
   /** What an Attack Mage's healing spells do of what they did. */
   public static final float ATTACK_HEALS = 0.5F;
   /** The healing power for which the shares below stand: a strong holy staff and 100 Intelligence. None gives half. */
   public static final float HEAL_POWER = 122.0F;
   /** The most power, runes and a critical heal make of a share. */
   public static final float HEAL_MOST = 1.75F;
   /** The share of the target's full health a support's spell gives back. One not named here: 0.3 times its coefficient. */
   public static final Map<String, Float> HEAL_SHARE = Map.of(
      "paladins:heal", 0.15F,
      "paladins:flash_heal", 0.35F,
      "paladins:holy_shock", 0.12F,
      "paladins:circle_of_healing", 0.20F,
      "paladins:lightwell_heal", 0.05F);
   /** This share of what was healed too much becomes a shield, up to this share of full health. */
   public static final float OVERHEAL = 0.5F, OVERHEAL_MOST = 0.1F;
   public static final int OVERHEAL_TICKS = 160;
   /** Staff mastery for a point healed or shielded, before the cap of a single lesson. */
   public static final float HEAL_TEACHES = 1.0F;

   // shares of the target's full health at skill level L
   public static float mending(int level) {
      return 0.18F + 0.012F * level;
   }

   public static float warding(int level) {
      return 0.25F + 0.015F * level;
   }

   public static float aureole(int level) {
      return 0.12F + 0.008F * level;
   }

   public static float clear(int level) {
      return 0.05F + 0.005F * level;
   }

   public static float unbrokenHeal(int level) {
      return 0.3F + 0.02F * level;
   }

   public static final int WARDING_TICKS = 240, AUREOLE_TICKS = 200;

   /** None Shall Fall: 8 seconds at skill level 10. */
   public static int unbrokenTicks(int level) {
      return 100 + 6 * level;
   }

   /** What a hymn gives: a fifth at skill level 10. */
   public static float hymn(int level) {
      return 0.1F + 0.01F * level;
   }
}
