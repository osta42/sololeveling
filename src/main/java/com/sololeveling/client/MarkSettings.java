package com.sololeveling.client;

import net.neoforged.neoforge.common.ModConfigSpec;

/** The party's marks and the creatures' health bars on this player's own screen (config/solo_leveling-marks.toml): set on the Hunter Board's Settings page. */
final class MarkSettings {
   static final ModConfigSpec SPEC;
   static final ModConfigSpec.BooleanValue PINGS, FRIENDS, HEAD_BAR, ENEMY_BARS;
   static final ModConfigSpec.IntValue SIZE, ENEMY_SIZE;

   static {
      ModConfigSpec.Builder b = new ModConfigSpec.Builder();
      PINGS = b.comment("Show the party's pings, on the screen and on Xaero's minimap").define("marks.pings", true);
      FRIENDS = b.comment("Mark party members who are far off or behind a wall").define("marks.friends", true);
      HEAD_BAR = b.comment("Show name, level, rank, class, health and mana over a party member who is near and in sight").define("marks.head_bar", true);
      SIZE = b.comment("How large all of these are: 0 small, 1 normal, 2 large").defineInRange("marks.size", 1, 0, 2);
      ENEMY_BARS = b.comment("Show level and health over a creature that is aimed at or was just hurt, up to 128 blocks away").define("enemies.bars", true);
      ENEMY_SIZE = b.comment("How large those bars are: 0 small, 1 normal, 2 large").defineInRange("enemies.size", 1, 0, 2);
      SPEC = b.build();
   }

   private MarkSettings() {
   }

   static boolean on(ModConfigSpec.BooleanValue value) {
      return !SPEC.isLoaded() || value.get();
   }

   static int size() {
      return SPEC.isLoaded() ? SIZE.get() : 1;
   }

   static int enemySize() {
      return SPEC.isLoaded() ? ENEMY_SIZE.get() : 1;
   }

   static <T> void set(ModConfigSpec.ConfigValue<T> value, T to) {
      if (SPEC.isLoaded()) {
         value.set(to);
         SPEC.save();
      }
   }
}
