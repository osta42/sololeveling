package com.sololeveling;

import net.minecraft.server.level.ServerPlayer;

/** What the picture runs of the story set up on the server. */
public final class LoreStage {
   private LoreStage() {
   }

   public static void none(ServerPlayer player) {
      Lore.by(player, "forget", "all");
   }

   /** Every second page of each set, and one more that is there and unread. */
   public static void half(ServerPlayer player) {
      none(player);
      for (Lore.Piece piece : Lore.PIECES.values()) {
         if (piece.built() && piece.number() % 2 == 1) {
            Lore.by(player, "read", piece.id());
         }
      }
      Lore.forget(player, Lore.PIECES.get("f04"));
      Lore.give(player, Lore.PIECES.get("f04"));
   }

   public static void full(ServerPlayer player) {
      none(player);
      Lore.by(player, "read", "all");
   }
}
