package com.huntercampaign.client;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;

/** Chapter 2: its models and what it shows. Owned by its builder. */
final class Chapter2Client {
   private Chapter2Client() {
   }

   static void init(IEventBus bus) {
      if (System.getProperty("huntercampaign.views", "").equals("chapter2")) {
         NeoForge.EVENT_BUS.register(new Chapter2Shots());
      }
   }
}
