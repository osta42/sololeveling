package com.huntercampaign.chapters;

import com.huntercampaign.Fields;
import com.huntercampaign.places.Places;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.levelgen.FlatLevelSource;
import net.neoforged.bus.api.IEventBus;

/** Chapter 2: registers its places, people, foes and scenes. Owned by its builder; more files of it begin with the same word. */
public final class Chapter2 {
   private Chapter2() {
   }

   public static void init(IEventBus bus) {
      Places.ALL.put("emptyfold", level -> Chapter2Emptyfold.build(level, middle(level)));
   }

   /** The middle of the green: in the land of the story, or on the flat field of the tests. */
   static BlockPos middle(ServerLevel level) {
      return level.getChunkSource().getGenerator() instanceof FlatLevelSource ? Fields.origin("chapter2") : Chapter2Emptyfold.MIDDLE;
   }
}
