package com.sololeveling;

import net.minecraft.server.level.ServerPlayer;

/** What the picture runs of the story set up on the server. */
public final class LoreStage {
   private LoreStage() {
   }

   /** The four ways a piece lies in the world, before a wall: on a lectern, on a wall sign, on a sign of its own, in a frame. */
   public static void placed(ServerPlayer player) {
      var level = player.serverLevel();
      var feet = player.blockPosition();
      for (var p : net.minecraft.core.BlockPos.betweenClosed(feet.offset(-4, 0, -4), feet.offset(4, 3, -4))) {
         level.setBlock(p, net.minecraft.world.level.block.Blocks.STONE_BRICKS.defaultBlockState(), 2);
      }
      String[] ids = {"h01", "v08", "v18", Lore.PIECES.values().stream().filter(p -> p.built() && p.form().equals("thing") && p.at().equals("house")).findFirst().orElseThrow().id()};
      int[][] at = {{-3, 0, -3}, {-1, 1, -3}, {1, 0, -2}, {3, 1, -3}};
      for (int i = 0; i < 4; i++) {
         LoreKeep.put(level, new LoreKeep.Spot(Lore.PIECES.get(ids[i]), feet.offset(at[i][0], at[i][1], at[i][2]), net.minecraft.core.Direction.SOUTH, -1, 0), null);
      }
      player.connection.teleport(feet.getX() + 0.5, feet.getY(), feet.getZ() + 0.5, 180, 8);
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
