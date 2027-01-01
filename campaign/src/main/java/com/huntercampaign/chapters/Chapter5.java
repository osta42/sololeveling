package com.huntercampaign.chapters;

import com.huntercampaign.places.Places;
import net.neoforged.bus.api.IEventBus;

/** Chapter 5: the End of the Tracks (docs/campaign/CHAPTER-5.md). Owned by its builder. */
public final class Chapter5 {
   private Chapter5() {
   }

   public static void init(IEventBus bus) {
      Chapter5Looks.init();
      Places.ALL.put("c5", Chapter5Place::build);
   }
}
