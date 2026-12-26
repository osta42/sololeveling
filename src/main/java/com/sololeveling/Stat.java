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
      new Bonus("critical_strike:chance", 0.0025, Operation.ADD_MULTIPLIED_BASE),
      new Bonus("critical_strike:damage", 0.0075, Operation.ADD_MULTIPLIED_BASE)));

   /** Where a stat is full. Past it a rank gives half as much (owner, 2026-12-24: "should we just uncap it like the anime does it"), and only damage, health and mana. */
   public static final int MAX_RANK = 100;

   /** The highest rank points can buy: no end but the points, save for Agility, whose speed and dodging stop at 100 and leave nothing to pay for. */
   public int limit() {
      return this == AGILITY ? MAX_RANK : 9999;
   }

   /** This many ranks with those past 100 counted half. */
   static double counted(int rank) {
      return rank <= MAX_RANK ? rank : MAX_RANK + (rank - MAX_RANK) * 0.5;
   }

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
    * Points the next rank costs when the stat is at {@code rank}: 3, 4, 5 then 6 for each quarter of the way, 450 to max one
    * stat (270 for 60 ranks until 2.52.0). With {@link Sys#pointsAt} all five are full by level 120 (owner, 2026-12-24: "make
    * the stats scale beyond the 60 and push to 100 and make it possible to have all maxed stats by 120 player level"),
    * and level 9 still fills less than a quarter of one (the owner found half a stat by then too much, 2026-12-21).
    */
   public static int cost(int rank) {
      return rank / 25 + 3;
   }

   /** Health from this many bought ranks of Vitality: 1 each for the first 15, then 2, 3, and 4 from the 46th on: 150 at 60, 310 at 100, and 2 a rank past it. */
   public static double health(int rank) {
      double health = 0.0;
      for (int i = 0; i < rank; i++) {
         health += i >= MAX_RANK ? 2 : Math.min(i / 15 + 1, 4);
      }
      return health;
   }

   /**
    * What a bought rank adds to the damage its stat stands for: 300% at 60 ranks (owner, 2026-12-24: "60 ranks should
    * give 300 percent at max"), and on at the same pace to 500% at 100. A rank that comes from gear gives the bonus's own, smaller share, so that stays the top.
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
      return might(bonus) ? counted(rank) * MIGHT : Math.min(rank, MAX_RANK) * bonus.perRank();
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
