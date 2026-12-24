package com.sololeveling;

import java.util.List;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;

/**
 * The five stats, half as strong again and Vitality far more since 2.49.0 (owner, 2026-12-24: "improve the effectiveness of
 * the stat upgrades so players can get tons of HP too"). Each rank adds every bonus in the list; attributes of absent mods are skipped.
 */
public enum Stat {
   STRENGTH(0xFFFF5555, List.of(
      new Bonus("minecraft:generic.attack_damage", 0.012, Operation.ADD_MULTIPLIED_BASE),
      new Bonus("critical_strike:damage", 0.0075, Operation.ADD_MULTIPLIED_BASE))),
   VITALITY(0xFF55FF55, List.of(
      // bought ranks give more the higher they are, see health(); this is what a rank from gear gives
      new Bonus("minecraft:generic.max_health", 1.0, Operation.ADD_VALUE),
      new Bonus("minecraft:generic.armor_toughness", 0.05, Operation.ADD_VALUE),
      new Bonus("minecraft:generic.knockback_resistance", 0.004, Operation.ADD_VALUE))),
   AGILITY(0xFFFFFF55, List.of(
      // no walking speed (owner, 2026-12-24: "lets remove the player swiftness")
      new Bonus("minecraft:generic.attack_speed", 0.006, Operation.ADD_MULTIPLIED_BASE),
      new Bonus("spell_engine:evasion_chance", 0.25, Operation.ADD_VALUE))),
   // Intelligence multiplies the spell power a hunter already has from gear and enchantments, in every school, so it
   // counts at every stage (owner, 2026-12-19: tie the spell mods to System stats). Spell Power's base is only 1.0, so a
   // share of the base, as before, came to half a point at rank 60.
   INTELLIGENCE(0xFF55AAFF, schools(0.012, List.of(
      new Bonus("spell_power:haste", 0.0045, Operation.ADD_MULTIPLIED_BASE)))),
   PERCEPTION(0xFFFFAA55, List.of(
      new Bonus("ranged_weapon:damage", 0.012, Operation.ADD_MULTIPLIED_BASE),
      new Bonus("ranged_weapon:haste", 0.0045, Operation.ADD_MULTIPLIED_BASE),
      new Bonus("ranged_weapon:velocity", 0.5, Operation.ADD_VALUE),
      new Bonus("critical_strike:chance", 0.0025, Operation.ADD_MULTIPLIED_BASE)));

   public static final int MAX_RANK = 60;
   /** Mana each Intelligence rank adds. */
   public static final int MANA_PER_INT = 8;

   public final int color;
   public final List<Bonus> bonuses;

   Stat(int color, List<Bonus> bonuses) {
      this.color = color;
      this.bonuses = bonuses;
   }

   public String key() {
      return "stat.solo_leveling." + this.name().toLowerCase(java.util.Locale.ROOT);
   }

      /**
       * Points the next rank costs when the stat is at {@code rank}: 3, 4, 5 then 6 for each block of 15 ranks, 270 to max
       * one stat. Was 1 to 4 (150) until 2.34.0: the owner found half a stat filled by level 9 (2026-12-21). Now level 9
       * fills a quarter, and a level 100 hunter with half the points in one stat still nears its top (rank 57).
       */
   public static int cost(int rank) {
            return rank / 15 + 3;
   }

   /** Health from this many bought ranks of Vitality: 1 each for the first 15, then 2, 3 and 4, as the ranks cost more: 150 in all. */
   public static double health(int rank) {
      double health = 0.0;
      for (int i = 0; i < rank; i++) {
         health += i / 15 + 1;
      }
      return health;
   }

   /**
    * What a bought rank adds to the damage its stat stands for: 300% at {@link #MAX_RANK} (owner, 2026-12-24: "60 ranks should
    * give 300 percent at max"). A rank that comes from gear gives the bonus's own, smaller share, so that stays the top.
    */
   public static final double MIGHT = 0.05;

   /** Melee damage, ranged damage and the power of every spell school. */
   private static boolean might(Bonus bonus) {
      String id = bonus.attribute();
      return id.equals("minecraft:generic.attack_damage") || id.equals("ranged_weapon:damage") || id.startsWith("spell_power:") && !id.endsWith("haste");
   }

   /** What this many bought ranks give of one of this stat's bonuses. */
   double given(Bonus bonus, int rank) {
      if (this == VITALITY && bonus.attribute().equals("minecraft:generic.max_health")) {
         return health(rank);
      }
      return rank * (might(bonus) ? MIGHT : bonus.perRank());
   }

   public record Bonus(String attribute, double perRank, Operation operation) {
   }

   /** Spell Power's schools (1.6.0). Absent ones are skipped like any other attribute. */
   private static final class Schools {
      static final String[] ALL = {"arcane", "fire", "frost", "healing", "lightning", "soul",
         "air", "blood", "earth", "holy", "nature", "shadow", "unholy", "water"};
   }

   /** A bonus to every spell school, multiplying the total, followed by {@code others}. */
   static List<Bonus> schools(double perRank, List<Bonus> others) {
      List<Bonus> list = new java.util.ArrayList<>();
      for (String school : Schools.ALL) {
         list.add(new Bonus("spell_power:" + school, perRank, Operation.ADD_MULTIPLIED_TOTAL));
      }
      list.addAll(others);
      return List.copyOf(list);
   }
}
