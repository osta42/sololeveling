package com.hollowcrown;

import java.util.function.BiConsumer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

/** What others may ask of, or do for, the fights in the valley and the Wakewood ({@link ValeRules}). */
public final class Vale {
   /**
    * Pays a hunter for a road all of whose eight fights were won within a day: the hunter and the road, 0 to 3. Set by Solo
    * Leveling when it is installed (by reflection: neither mod needs the other to compile). Null: nothing is paid.
    */
   public static volatile BiConsumer<ServerPlayer, Integer> roadCleared;
   /** Every creature of ours here has a tag that begins with this. */
   static final String TAGS = "hc_vale_";

   private Vale() {
   }

   /** Asked by the mixins, as {@link WasteDaylight}: one of ours, which the daylight must not burn or send away. */
   public static boolean proof(Entity e) {
      return e != null && !e.getTags().isEmpty() && e.getTags().stream().anyMatch(t -> t.startsWith(TAGS));
   }
}
