package com.sololeveling.client;

import net.neoforged.neoforge.common.ModConfigSpec;

/** How this player likes to read, kept in config/solo_leveling-reading.toml; changed on the page itself and on the Records page. */
public final class Reading {
   static final int SIZES = 3;
   static final ModConfigSpec SPEC;
   static final ModConfigSpec.IntValue SIZE;
   static final ModConfigSpec.BooleanValue PLAIN, NOTES;

   static {
      ModConfigSpec.Builder b = new ModConfigSpec.Builder();
      SIZE = b.comment("Size of the text on a page: 0 small, 1 middle, 2 large").defineInRange("text_size", 0, 0, SIZES - 1);
      PLAIN = b.comment("A plain sheet: dark on light, no slanted letters").define("plain", false);
      NOTES = b.comment("A small note at the edge of the screen when something new is in the Records").define("notes", true);
      SPEC = b.build();
   }

   private Reading() {
   }

   static int size() {
      return SPEC.isLoaded() ? SIZE.get() : 0;
   }

   static boolean plain() {
      return SPEC.isLoaded() && PLAIN.get();
   }

   static boolean notes() {
      return !SPEC.isLoaded() || NOTES.get();
   }

   static <T> void set(ModConfigSpec.ConfigValue<T> value, T to) {
      if (SPEC.isLoaded()) {
         value.set(to);
         SPEC.save();
      }
   }
}
