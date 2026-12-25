package com.sololeveling.client;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The pack's key list, as text (config/hunter-pack-keys.txt). No game classes here, so it can be checked without the game.
 *
 * <pre>
 * layout = 1
 * key.saintsdragons.ability_primary = key.keyboard.r | was key.keyboard.r:CONTROL, key.keyboard.home
 * </pre>
 *
 * "was" names values the pack itself once shipped: a player who still has one of them never chose it.
 */
public final class KeyLayout {
   public record Line(String key, List<String> was) {
   }

   /** Raised when players who already have the pack should be moved to the list again. */
   public final int version;
   public final Map<String, Line> lines;

   private KeyLayout(int version, Map<String, Line> lines) {
      this.version = version;
      this.lines = lines;
   }

   public static KeyLayout parse(List<String> text) {
      int version = 0;
      Map<String, Line> lines = new LinkedHashMap<>();
      for (String raw : text) {
         String line = raw.strip();
         int eq = line.indexOf('=');
         if (line.isEmpty() || line.startsWith("#") || eq < 1) {
            continue;
         }
         String name = line.substring(0, eq).strip();
         String value = line.substring(eq + 1).strip();
         if (name.equals("layout")) {
            version = number(value);
            continue;
         }
         List<String> was = new ArrayList<>();
         int bar = value.indexOf('|');
         if (bar >= 0) {
            String old = value.substring(bar + 1).strip();
            for (String one : (old.startsWith("was ") ? old.substring(4) : old).split(",")) {
               if (!one.isBlank()) {
                  was.add(one.strip());
               }
            }
            value = value.substring(0, bar).strip();
         }
         if (value.startsWith("key.")) {
            lines.put(name, new Line(value, List.copyOf(was)));
         }
      }
      return new KeyLayout(version, lines);
   }

   static int number(String text) {
      try {
         return Integer.parseInt(text.strip());
      } catch (NumberFormatException e) {
         return 0;
      }
   }

   /** Does a player's saved key move to the list's? Only if it is the mod's own default or one the pack once shipped. */
   public static boolean moves(Line line, String saved, String modDefault) {
      return !saved.equals(line.key()) && (saved.equals(modDefault) || line.was().contains(saved));
   }
}
