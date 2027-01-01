package com.huntercampaign.chapters;

import com.huntercampaign.places.Places;
import com.huntercampaign.scenes.Stage;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;

/** Chapter 5: the End of the Tracks (docs/campaign/CHAPTER-5.md). Owned by its builder. */
public final class Chapter5 {
   private Chapter5() {
   }

   public static void init(IEventBus bus) {
      Chapter5Looks.init();
      Chapter5Net.init(bus);
      Chapter5Bird.init(bus);
      Chapter5Camp.init();
      Chapter5Scenes.init();
      Places.ALL.put("camp", Chapter5Place::build);
   }

   /** From here, as if nothing of it had been played. For tests and pictures. */
   public static boolean from(ServerPlayer hunter, String step, String mark) {
      Chapter5Scenes.forget(hunter);
      return Stage.jump(hunter, step, mark);
   }

   /** For pictures. */
   public static net.minecraft.core.BlockPos middle(net.minecraft.server.level.ServerLevel level) {
      return Chapter5Place.middle(level);
   }
}
