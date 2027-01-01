package com.huntercampaign.scenes;

import com.huntercampaign.Campaign;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredHolder;

/** What scenes put on the stage besides people. None of it is saved with the world. */
public final class Props {
   public static final DeferredHolder<EntityType<?>, EntityType<Thing>> THING = Campaign.TYPES.register("scene_thing",
      () -> EntityType.Builder.<Thing>of(Thing::new, MobCategory.MISC).sized(0.8F, 0.5F).clientTrackingRange(6).updateInterval(20).noSave().fireImmune().build("scene_thing"));
   public static final DeferredHolder<EntityType<?>, EntityType<Wagon>> WAGON = Campaign.TYPES.register("scene_wagon",
      () -> EntityType.Builder.<Wagon>of(Wagon::new, MobCategory.MISC).sized(2.2F, 2.4F).clientTrackingRange(10).updateInterval(1).noSave().fireImmune().build("scene_wagon"));

   private Props() {
   }

   static void init() {
   }
}
