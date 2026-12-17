package com.sololeveling;

import java.util.List;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;

/** The five stats. Each rank adds every bonus in the list; attributes of absent mods are skipped. */
public enum Stat {
   STRENGTH(0xFFFF5555, List.of(
      new Bonus("minecraft:generic.attack_damage", 0.008, Operation.ADD_MULTIPLIED_BASE),
      new Bonus("critical_strike:damage", 0.005, Operation.ADD_MULTIPLIED_BASE))),
   VITALITY(0xFF55FF55, List.of(
      new Bonus("minecraft:generic.max_health", 0.5, Operation.ADD_VALUE),
      new Bonus("minecraft:generic.armor_toughness", 0.05, Operation.ADD_VALUE),
      new Bonus("minecraft:generic.knockback_resistance", 0.002, Operation.ADD_VALUE))),
   AGILITY(0xFFFFFF55, List.of(
      new Bonus("minecraft:generic.movement_speed", 0.0025, Operation.ADD_MULTIPLIED_BASE),
      new Bonus("minecraft:generic.attack_speed", 0.004, Operation.ADD_MULTIPLIED_BASE),
      new Bonus("spell_engine:evasion_chance", 0.2, Operation.ADD_VALUE))),
   INTELLIGENCE(0xFF55AAFF, List.of(
      new Bonus("spell_power:arcane", 0.008, Operation.ADD_MULTIPLIED_BASE),
      new Bonus("spell_power:fire", 0.008, Operation.ADD_MULTIPLIED_BASE),
      new Bonus("spell_power:frost", 0.008, Operation.ADD_MULTIPLIED_BASE),
      new Bonus("spell_power:healing", 0.008, Operation.ADD_MULTIPLIED_BASE),
      new Bonus("spell_power:lightning", 0.008, Operation.ADD_MULTIPLIED_BASE),
      new Bonus("spell_power:soul", 0.008, Operation.ADD_MULTIPLIED_BASE),
      new Bonus("spell_power:haste", 0.003, Operation.ADD_MULTIPLIED_BASE))),
   PERCEPTION(0xFFFFAA55, List.of(
      new Bonus("ranged_weapon:damage", 0.008, Operation.ADD_MULTIPLIED_BASE),
      new Bonus("ranged_weapon:haste", 0.003, Operation.ADD_MULTIPLIED_BASE),
      new Bonus("ranged_weapon:velocity", 0.5, Operation.ADD_VALUE),
      new Bonus("critical_strike:chance", 0.0015, Operation.ADD_MULTIPLIED_BASE)));

   public static final int MAX_RANK = 60;
   /** Mana each Intelligence rank adds. */
   public static final int MANA_PER_INT = 5;

   public final int color;
   public final List<Bonus> bonuses;

   Stat(int color, List<Bonus> bonuses) {
      this.color = color;
      this.bonuses = bonuses;
   }

   public String key() {
      return "stat.solo_leveling." + this.name().toLowerCase(java.util.Locale.ROOT);
   }

   /** Points the next rank costs when the stat is at {@code rank}: 1, 2, 3 then 4 for each block of 15 ranks. */
   public static int cost(int rank) {
      return rank / 15 + 1;
   }

   public record Bonus(String attribute, double perRank, Operation operation) {
   }
}
