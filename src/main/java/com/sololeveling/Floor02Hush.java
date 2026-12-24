package com.sololeveling;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingHealEvent;

/**
 * Grave Hush on floor 2 is tied to its lamps: under a lit one healing is whole. The family's general
 * twist stays away ({@link Floor02#ownTwist}); this halves healing out of the light by the same share. Whoever the Sister's
 * wave reached is not healed at all. Healing can only be changed as it happens, so this listens for it ({@link Floor02#register}).
 */
public final class Floor02Hush {
   private static final Map<UUID, Long> HUSHED = new HashMap<>();

   private Floor02Hush() {
   }

   static void hush(ServerPlayer player, int ticks) {
      HUSHED.put(player.getUUID(), player.level().getGameTime() + ticks);
   }

   @SubscribeEvent(priority = EventPriority.LOWEST)
   public static void onHeal(LivingHealEvent event) {
      if (!(event.getEntity() instanceof ServerPlayer player)) {
         return;
      }
      Floor02Fight fight = Floor02Fight.with(player);
      if (fight == null) {
         HUSHED.remove(player.getUUID());
         return;
      }
      Long until = HUSHED.get(player.getUUID());
      if (until != null) {
         if (player.level().getGameTime() < until) {
            event.setCanceled(true);
            return;
         }
         HUSHED.remove(player.getUUID());
      }
      if (!fight.safe(fight.stage.x(player.getX()), fight.stage.z(player.getZ()))) {
         event.setAmount(event.getAmount() * SpireTwists.HEAL_FACTOR);
      }
   }
}
