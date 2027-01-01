package com.huntercampaign;

import com.mojang.serialization.Codec;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.server.level.ServerPlayer;

/**
 * The story's memory: names with a word each ("past" = "soldier", "ruddock" = "work"). Saved with the hunter at every
 * save of the game, so nothing hangs on a file of our own.
 */
public final class Story {
   public static final Codec<Story> CODEC = Codec.unboundedMap(Codec.STRING, Codec.STRING).xmap(Story::new, story -> Map.copyOf(story.kept));
   private final Map<String, String> kept;

   public Story() {
      this(Map.of());
   }

   private Story(Map<String, String> kept) {
      this.kept = new HashMap<>(kept);
   }

   public static Story of(ServerPlayer hunter) {
      return hunter.getData(Campaign.STORY);
   }

   public String get(String name) {
      return this.kept.getOrDefault(name, "");
   }

   public int number(String name) {
      try {
         return Integer.parseInt(this.get(name));
      } catch (NumberFormatException none) {
         return 0;
      }
   }

   public void set(String name, String word) {
      if (word.isEmpty()) {
         this.kept.remove(name);
      } else {
         this.kept.put(name, word);
      }
   }

   /** "past=soldier", "past" (anything), "!past" (nothing), several with a comma: all must hold. */
   public boolean holds(String conditions) {
      if (conditions.isEmpty()) {
         return true;
      }
      for (String one : conditions.split(",")) {
         boolean not = one.startsWith("!");
         String[] parts = (not ? one.substring(1) : one).split("=", 2);
         boolean is = parts.length == 2 ? this.get(parts[0]).equals(parts[1]) : !this.get(parts[0]).isEmpty();
         if (is == not) {
            return false;
         }
      }
      return true;
   }
}
