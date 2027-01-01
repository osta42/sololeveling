package com.huntercampaign.chapters;

import com.huntercampaign.Campaign;
import java.util.UUID;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;

/** Chapter 4, the Casting Yard (docs/campaign/CHAPTER-4.md): registers its place, people, foes and scenes. */
public final class Chapter4 {
   public static final DeferredHolder<EntityType<?>, EntityType<Chapter4Greer>> GREER = Campaign.TYPES.register("c4_greer",
      () -> EntityType.Builder.<Chapter4Greer>of(Chapter4Greer::new, MobCategory.MISC).sized(0.6F, 1.88F).eyeHeight(1.68F).clientTrackingRange(10).updateInterval(1).fireImmune().build("c4_greer"));
   public static final DeferredHolder<EntityType<?>, EntityType<Chapter4Hand>> HAND = Campaign.TYPES.register("c4_hand",
      () -> EntityType.Builder.<Chapter4Hand>of(Chapter4Hand::new, MobCategory.MISC).sized(0.6F, 1.8F).eyeHeight(1.6F).clientTrackingRange(10).updateInterval(2).fireImmune().build("c4_hand"));
   public static final DeferredHolder<EntityType<?>, EntityType<Chapter4Clinker>> CLINKER = Campaign.TYPES.register("c4_clinker",
      () -> EntityType.Builder.<Chapter4Clinker>of(Chapter4Clinker::new, MobCategory.MISC).sized(1.0F, 0.95F).eyeHeight(0.6F).clientTrackingRange(8).updateInterval(1).fireImmune().build("c4_clinker"));
   public static final DeferredHolder<EntityType<?>, EntityType<Chapter4Slagback>> SLAGBACK = Campaign.TYPES.register("c4_slagback",
      () -> EntityType.Builder.<Chapter4Slagback>of(Chapter4Slagback::new, MobCategory.MISC).sized(2.9F, 2.7F).eyeHeight(1.4F).clientTrackingRange(10).updateInterval(1).fireImmune().build("c4_slagback"));

   private Chapter4() {
   }

   public static void init(IEventBus bus) {
      bus.addListener((EntityAttributeCreationEvent event) -> {
         event.put(GREER.get(), Chapter4Body.attributes(130.0).build());
         event.put(HAND.get(), Chapter4Body.attributes(20.0).build());
         event.put(CLINKER.get(), Chapter4Clinker.attributes().build());
         event.put(SLAGBACK.get(), Chapter4Slagback.attributes().build());
      });
      Chapter4Yard.init();
      Chapter4Scenes.init();
      com.huntercampaign.Talk.ACTS.put("c4.", Chapter4Crew::act);
   }

   static ServerPlayer player(ServerLevel level, UUID id) {
      ServerPlayer one = level.getServer().getPlayerList().getPlayer(id);
      one = one == null && level.getPlayerByUUID(id) instanceof ServerPlayer here ? here : one;
      return one != null && one.level() == level && one.isAlive() && !one.isSpectator() ? one : null;
   }

   static String kind(EntityType<?> type) {
      return BuiltInRegistries.ENTITY_TYPE.getKey(type).getPath();
   }
}
