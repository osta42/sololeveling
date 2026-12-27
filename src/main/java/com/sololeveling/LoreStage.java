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

   /** Puts the hunter three steps before a piece's place in the world, looking at it. */
   public static void at(ServerPlayer player, String id) {
      LoreKeep.Spot spot = LoreKeep.SPOTS.stream().filter(s -> s.piece().id().equals(id)).findFirst().orElseThrow();
      var stand = spot.pos().relative(spot.face(), 3);
      player.serverLevel().getChunkAt(stand);
      player.setGameMode(net.minecraft.world.level.GameType.SPECTATOR);
      player.serverLevel().setDayTime(3000);
      player.connection.teleport(stand.getX() + 0.5, stand.getY() + 0.3, stand.getZ() + 0.5, spot.face().getOpposite().toYRot(), 18);
   }

   public static boolean lies(net.minecraft.server.level.ServerLevel level, String id) {
      LoreKeep.Spot spot = LoreKeep.SPOTS.stream().filter(s -> s.piece().id().equals(id)).findFirst().orElseThrow();
      return net.minecraft.core.BlockPos.betweenClosedStream(spot.pos().offset(-3, -3, -3), spot.pos().offset(3, 3, 3)).anyMatch(p -> LoreKeep.at(level, p) == spot.piece());
   }

   public static void none(ServerPlayer player) {
      Lore.by(player, "forget", "all");
      season(player, 0L);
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
      season(player, 0x5AA5_3C96_5A5AL);
   }

   public static void full(ServerPlayer player) {
      none(player);
      Lore.by(player, "read", "all");
      season(player, (1L << 48) - 1);
   }

   private static void season(ServerPlayer player, long kinds) {
      Sys.data(player).time("sgate.kinds", kinds);
      player.syncData(SoloLeveling.DATA);
   }
}
