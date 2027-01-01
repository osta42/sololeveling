package com.hollowcrown;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.dimension.LevelStem;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Hollow Crown: the land within 3,000 blocks of 0,0 is the same in every world, whatever the seed and whatever
 * terrain mods made the rest. Design: docs/HOLLOW_CROWN.md in the Solo Leveling repo.
 */
@Mod(HollowCrown.MODID)
public final class HollowCrown {
   public static final String MODID = "hollow_crown";
   public static final Logger LOG = LogManager.getLogger("HollowCrown");
   /**
    * Distance banding of raids, set by Solo Leveling when it is installed (by reflection: neither mod needs the other to
    * compile). Given a structure's id and the chunk it would start in, true refuses it. Null: nothing is banded.
    */
   public static volatile java.util.function.BiPredicate<net.minecraft.resources.ResourceLocation, net.minecraft.world.level.ChunkPos> structureBand;

   /** The overworld's generator. A generator does not know which dimension it serves, so it is noted at start. */
   private static volatile ChunkGenerator overworld;
   private static volatile Holder<Biome>[] biomes;

   public HollowCrown(IEventBus modBus, net.neoforged.fml.ModContainer mod) {
      NeoForge.EVENT_BUS.addListener(HollowCrown::onAboutToStart);
      NeoForge.EVENT_BUS.addListener(Citadel::onExplosion);
      NeoForge.EVENT_BUS.addListener(Lift::onTick);
      NeoForge.EVENT_BUS.addListener(CitadelFights::onPlayerTick);
      NeoForge.EVENT_BUS.addListener(CitadelFights::onLevelTick);
      NeoForge.EVENT_BUS.addListener(CitadelFights::onDeath);
      NeoForge.EVENT_BUS.addListener(CitadelFights::onJoin);
      NeoForge.EVENT_BUS.addListener(CitadelFights::onStopping);
      NeoForge.EVENT_BUS.addListener(CitadelFights::onBell);
      NeoForge.EVENT_BUS.addListener(Bloom::onLevelTick);
      NeoForge.EVENT_BUS.addListener(CitadelHostiles::onPlayerTick);
      NeoForge.EVENT_BUS.addListener(CitadelLoot::onPlayerTick);
      NeoForge.EVENT_BUS.addListener(CitadelHostiles::onLevelTick);
      NeoForge.EVENT_BUS.addListener(CitadelHostiles::onDeath);
      NeoForge.EVENT_BUS.addListener((ServerStoppedEvent event) -> overworld = null);
      FogWall.init(modBus);
      FloorDial.init(modBus);
      // The Spire needs the overworld 800 high. Other mods ship their own overworld height (Snowy Biomes: Enhanced 384 with
      // Tectonic, Infinity Cave 448), and a mod's own data loses to any mod sorted after it. So the height also rides in an
      // always-on pack placed on top of every mod's data.
      modBus.addListener((net.neoforged.neoforge.event.AddPackFindersEvent event) -> {
         if (event.getPackType() == net.minecraft.server.packs.PackType.SERVER_DATA) {
            event.addPackFinders(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(MODID, "resourcepacks/height"), net.minecraft.server.packs.PackType.SERVER_DATA,
                  net.minecraft.network.chat.Component.literal("Kingswake: world height"), net.minecraft.server.packs.repository.PackSource.BUILT_IN, true,
                  net.minecraft.server.packs.repository.Pack.Position.TOP);
         }
      });
      AshLayers.init(modBus);
      if (net.neoforged.fml.loading.FMLEnvironment.dist.isClient()) {
         com.hollowcrown.client.PointingLine.init(mod);
         com.hollowcrown.client.FogRender.init(modBus);
         com.hollowcrown.client.RiftGlow.init(modBus);
         com.hollowcrown.client.WasteAir.init(modBus);
         com.hollowcrown.client.FogInside.init(modBus);
         if (Boolean.getBoolean("hollowcrown.fogshots")) {
            NeoForge.EVENT_BUS.register(new com.hollowcrown.client.FogShots());
         }
      }
      if (Boolean.getBoolean("hollowcrown.shots") && net.neoforged.fml.loading.FMLEnvironment.dist.isClient()) {
         NeoForge.EVENT_BUS.register(new com.hollowcrown.client.Shots());
      }
      if (Boolean.getBoolean("hollowcrown.terrainshots") && net.neoforged.fml.loading.FMLEnvironment.dist.isClient()) {
         NeoForge.EVENT_BUS.register(new com.hollowcrown.client.TerrainShots());
      }
      if (Boolean.getBoolean("hollowcrown.proof")) {
         NeoForge.EVENT_BUS.register(new Proof());
         modBus.addListener(net.neoforged.neoforge.event.RegisterGameTestsEvent.class, event -> event.register(Proof.class));
      }
      if (Boolean.getBoolean("hollowcrown.seeds")) {
         NeoForge.EVENT_BUS.register(new SeedFinder());
         modBus.addListener(net.neoforged.neoforge.event.RegisterGameTestsEvent.class, event -> event.register(SeedFinder.class));
      }
   }

   private static void onAboutToStart(ServerAboutToStartEvent event) {
      var registries = event.getServer().registryAccess();
      // the region's own biomes carry its colours (grey ash, golden turf); features and structures are ours, not theirs
      Registry<Biome> biomes = registries.registryOrThrow(Registries.BIOME);
      @SuppressWarnings("unchecked")
      Holder<Biome>[] own = new Holder[Land.BIOMES.length];
      for (int i = 0; i < own.length; i++) {
         own[i] = own(biomes, Land.BIOMES[i], i == Land.B_GREYWASTE || i == Land.B_SPRING ? Biomes.PLAINS : i == Land.B_RANGE || i == Land.B_FOOT ? Biomes.DARK_FOREST : Biomes.FOREST);
      }
      HollowCrown.biomes = own;
      LevelStem stem = registries.registryOrThrow(Registries.LEVEL_STEM).get(LevelStem.OVERWORLD);
      overworld = stem == null ? null : stem.generator();
      LOG.info("Hollow Crown holds the centre of the overworld ({}); {} biomes, first {}", overworld == null ? "no overworld found" : overworld.getClass().getSimpleName(),
            own.length, own[0].getRegisteredName());
      var type = stem == null ? null : stem.type().value();
      if (type == null || type.height() < 800) {
         LOG.error("The overworld is {} blocks high (min y {}), not 800: another mod's height won and the Spire will not fit on the palace hill",
               type == null ? "?" : type.height(), type == null ? "?" : type.minY());
      } else {
         LOG.info("The overworld is {} blocks high (min y {})", type.height(), type.minY());
      }
   }

   private static Holder<Biome> own(Registry<Biome> biomes, String name, net.minecraft.resources.ResourceKey<Biome> fallback) {
      var key = net.minecraft.resources.ResourceKey.create(Registries.BIOME, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(MODID, name));
      return biomes.getHolder(key).map(holder -> (Holder<Biome>) holder).orElseGet(() -> biomes.getHolderOrThrow(fallback));
   }

   public static boolean owns(Object generator) {
      return generator == overworld;
   }

   /** The biome at a block position inside the region. */
   public static Holder<Biome> biome(int x, int z) {
      return biomes[Land.biome(x, z)];
   }
}
