package com.sololeveling;

import net.minecraft.server.level.ServerPlayer;

/** What the client can ask for through {@link Net.Action}. Every request is checked again here. */
public final class Actions {
   /** a = slot. */
   public static final int CAST = 0;
   /** a = slot, b = skill ordinal, or -1 to empty the slot. */
   public static final int ASSIGN = 1;
   /** a = skill ordinal: spend a Skill Rune on it. */
   public static final int UPGRADE = 2;

   private Actions() {
   }

   static void handle(ServerPlayer player, int op, int a, int b) {
      switch (op) {
         case CAST -> Skills.cast(player, a);
         case ASSIGN -> Skills.assign(player, a, b);
         case UPGRADE -> {
            Skills.Skill[] skills = Skills.Skill.values();
            if (a >= 0 && a < skills.length) {
               Skills.upgrade(player, skills[a]);
            }
         }
         default -> {
         }
      }
   }
}
