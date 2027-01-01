package com.huntercampaign.chapters;

import com.huntercampaign.Talk;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;

/** Chapters 6 to 8: registers its places, people, foes and scenes. Owned by its builder; more files of it begin with the same word. */
public final class Ending {
   private Ending() {
   }

   public static void init(IEventBus bus) {
      EndingSpots.init();
      Talk.ACTS.put("ending.", Ending7::act);
      Ending6.init();
      Ending7.init();
      Ending8.init();
      EndingSides.init();
      NeoForge.EVENT_BUS.register(EndingScenes.class);
   }
}
