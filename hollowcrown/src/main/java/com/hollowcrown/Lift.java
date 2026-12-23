package com.hollowcrown;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * The Citadel's hidden lift (owner 2026-12-22: "somewhere on the main floor add a hidden basement elevator and this
 * elevator will have the menu ... from the spire"). One carved stone in the grand hall's floor, behind where the dais
 * used to be, and one in the vault under the hall. A hunter who crouches on either is carried to the other. The vault
 * holds the Spire's dais, so the Spire's floor menu is reached only this way.
 */
final class Lift {
   /** The carved stone's place in the hall (x 0) and in the vault (x 0), and the vault's floor. */
   static final int HALL_Z = -16, VAULT_Z = -8, VAULT_FLOOR = Citadel.F - 13;
   private static final Map<UUID, Long> LAST = new HashMap<>();

   private Lift() {
   }

   static void onTick(PlayerTickEvent.Post event) {
      if (!Citadel.ENABLED || !(event.getEntity() instanceof ServerPlayer player) || player.level().dimension() != Level.OVERWORLD || !player.isShiftKeyDown()) {
         return;
      }
      boolean hall = on(player, Citadel.F + 1, HALL_Z), vault = on(player, VAULT_FLOOR + 1, VAULT_Z);
      if (!hall && !vault) {
         return;
      }
      long now = player.level().getGameTime();
      Long last = LAST.get(player.getUUID());
      if (last != null && now - last < 40 && now >= last) {
         return;
      }
      LAST.put(player.getUUID(), now);
      ServerLevel level = player.serverLevel();
      level.playSound(null, player.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 1.0F, 0.6F);
      player.teleportTo(level, 0.5, hall ? VAULT_FLOOR + 1 : Citadel.F + 1, (hall ? VAULT_Z : HALL_Z) + 0.5, player.getYRot(), player.getXRot());
      level.playSound(null, player.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 1.0F, 0.9F);
      player.displayClientMessage(Component.literal(hall ? "The stone sinks into the crag." : "The stone rises to the hall."), true);
   }

   private static boolean on(ServerPlayer player, int y, int z) {
      return player.getBlockX() == 0 && player.getBlockZ() == z && Math.abs(player.getY() - y) < 0.6;
   }
}
