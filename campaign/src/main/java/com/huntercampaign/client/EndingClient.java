package com.huntercampaign.client;

import net.neoforged.bus.api.IEventBus;

/** Chapters 6 to 8: its models and what it shows. Owned by its builder. */
final class EndingClient {
   private EndingClient() {
   }

   static void init(IEventBus bus) {
      if (System.getProperty("huntercampaign.views", "").matches("ending|endinghome")) {
         net.neoforged.neoforge.common.NeoForge.EVENT_BUS.register(new EndingShots());
      }
   }
}
