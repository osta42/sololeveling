package com.huntercampaign;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** The single player campaign, an add-on to Solo Leveling. Design: docs/campaign in the repo. */
@Mod(Campaign.MODID)
public final class Campaign {
   public static final String MODID = "hunter_campaign";
   public static final Logger LOG = LoggerFactory.getLogger("HunterCampaign");

   public static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registries.ENTITY_TYPE, MODID);
   public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, MODID);

   public static final DeferredHolder<EntityType<?>, EntityType<Tess>> TESS = TYPES.register("tess",
      () -> EntityType.Builder.of(Tess::new, MobCategory.MISC).sized(0.6F, 1.8F).eyeHeight(1.62F).clientTrackingRange(10).updateInterval(2).build("tess"));

   public static final DeferredHolder<EntityType<?>, EntityType<Ruddock>> RUDDOCK = TYPES.register("ruddock",
      () -> EntityType.Builder.of(Ruddock::new, MobCategory.MISC).sized(0.6F, 1.85F).eyeHeight(1.64F).clientTrackingRange(10).updateInterval(1).fireImmune().build("ruddock"));

   /** What the story remembers of its hunter. Kept through death. */
   public static final DeferredHolder<AttachmentType<?>, AttachmentType<Story>> STORY = ATTACHMENTS.register("story",
      () -> AttachmentType.builder(Story::new).serialize(Story.CODEC).copyOnDeath().build());

   public Campaign(IEventBus bus) {
      TYPES.register(bus);
      ATTACHMENTS.register(bus);
      bus.addListener((EntityAttributeCreationEvent event) -> {
         event.put(TESS.get(), Tess.attributes().build());
         event.put(RUDDOCK.get(), Ruddock.attributes().build());
      });
      bus.addListener(Talk::packets);
      Tunes.init(bus);
      com.huntercampaign.people.People.init(bus);
      com.huntercampaign.foes.Foes.init(bus);
      com.huntercampaign.places.Places.init(bus);
      com.huntercampaign.scenes.Scenes.init(bus);
      com.huntercampaign.chapters.Chapter2.init(bus);
      com.huntercampaign.chapters.Chapter3.init(bus);
      com.huntercampaign.chapters.Chapter4.init(bus);
      com.huntercampaign.chapters.Chapter5.init(bus);
      com.huntercampaign.chapters.Ending.init(bus);
      com.huntercampaign.chapters.TownLater.start();
   }

   public static ResourceLocation id(String path) {
      return ResourceLocation.fromNamespaceAndPath(MODID, path);
   }
}
