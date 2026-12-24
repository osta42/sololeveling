package com.hollowcrown;

import net.minecraft.world.entity.Entity;

/** Asked by the mixins: whether a creature is one the Greywaste has set in its place, which the daylight must not burn or send away. */
public final class WasteDaylight {
   private WasteDaylight() {
   }

   public static boolean proof(Entity e) {
      return e != null && !e.getTags().isEmpty() && e.getTags().stream().anyMatch(t -> t.startsWith("hc_waste_"));
   }
}
