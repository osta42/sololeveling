package com.huntercampaign.chapters;

import net.neoforged.bus.api.IEventBus;

/** Chapter 4, the Casting Yard (docs/campaign/CHAPTER-4.md): registers its place, people, foes and scenes. */
public final class Chapter4 {
   private Chapter4() {
   }

   public static void init(IEventBus bus) {
      Chapter4Yard.init();
   }
}
