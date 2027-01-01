package com.huntercampaign.chapters;

import com.huntercampaign.Campaign;
import com.huntercampaign.Fields;
import com.huntercampaign.places.Places;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.levelgen.FlatLevelSource;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;

/** Chapter 2: registers its places, people, foes and scenes. Owned by its builder; more files of it begin with the same word. */
public final class Chapter2 {
   public static final DeferredHolder<EntityType<?>, EntityType<Chapter2Straw>> STRAW = Campaign.TYPES.register("c2_straw",
      () -> EntityType.Builder.<Chapter2Straw>of(Chapter2Straw::new, MobCategory.MISC).sized(0.6F, 1.85F).eyeHeight(1.6F).clientTrackingRange(8).updateInterval(2).fireImmune().build("c2_straw"));
   public static final DeferredHolder<EntityType<?>, EntityType<Chapter2Lodger>> LODGER = Campaign.TYPES.register("c2_lodger",
      () -> EntityType.Builder.<Chapter2Lodger>of(Chapter2Lodger::new, MobCategory.MISC).sized(0.75F, 2.8F).eyeHeight(2.4F).clientTrackingRange(10).updateInterval(1).fireImmune().build("c2_lodger"));
   public static final DeferredHolder<EntityType<?>, EntityType<Chapter2Plate>> PLATE = Campaign.TYPES.register("c2_plate",
      () -> EntityType.Builder.<Chapter2Plate>of(Chapter2Plate::new, MobCategory.MISC).sized(0.6F, 0.35F).clientTrackingRange(8).updateInterval(1).noSave().build("c2_plate"));

   private Chapter2() {
   }

   public static void init(IEventBus bus) {
      Chapter2Looks.init();
      bus.addListener((EntityAttributeCreationEvent event) -> {
         event.put(STRAW.get(), Chapter2Straw.attributes().build());
         event.put(LODGER.get(), Chapter2Lodger.attributes().build());
      });
      Places.ALL.put("emptyfold", level -> Chapter2Emptyfold.build(level, middle(level)));
      Chapter2Scenes.init();
      Chapter2Sides.init();
      NeoForge.EVENT_BUS.addListener(Chapter2Commands::register);
   }

   /** The middle of the green: in the land of the story, or on the flat field of the tests. */
   static BlockPos middle(ServerLevel level) {
      return level.getChunkSource().getGenerator() instanceof FlatLevelSource ? Fields.origin("chapter2") : Chapter2Emptyfold.MIDDLE;
   }
}
