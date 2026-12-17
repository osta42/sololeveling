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

   /** The overworld's generator. A generator does not know which dimension it serves, so it is noted at start. */
   private static volatile ChunkGenerator overworld;
   private static volatile Holder<Biome> greywaste, range, valley;

   public HollowCrown(IEventBus modBus) {
      NeoForge.EVENT_BUS.addListener(HollowCrown::onAboutToStart);
      NeoForge.EVENT_BUS.addListener((ServerStoppedEvent event) -> overworld = null);
      FogWall.init(modBus);
      if (net.neoforged.fml.loading.FMLEnvironment.dist.isClient()) {
         com.hollowcrown.client.FogRender.init(modBus);
         if (Boolean.getBoolean("hollowcrown.fogshots")) {
            NeoForge.EVENT_BUS.register(new com.hollowcrown.client.FogShots());
         }
      }
      if (Boolean.getBoolean("hollowcrown.shots") && net.neoforged.fml.loading.FMLEnvironment.dist.isClient()) {
         NeoForge.EVENT_BUS.register(new com.hollowcrown.client.Shots());
      }
      if (Boolean.getBoolean("hollowcrown.proof")) {
         NeoForge.EVENT_BUS.register(new Proof());
         modBus.addListener(net.neoforged.neoforge.event.RegisterGameTestsEvent.class, event -> event.register(Proof.class));
      }
   }

   private static void onAboutToStart(ServerAboutToStartEvent event) {
      var registries = event.getServer().registryAccess();
      // the region's own biomes carry its colours (grey ash, golden turf); features and structures are ours, not theirs
      Registry<Biome> biomes = registries.registryOrThrow(Registries.BIOME);
      greywaste = own(biomes, "greywaste", Biomes.PLAINS);
      range = own(biomes, "range", Biomes.STONY_PEAKS);
      valley = own(biomes, "valley", Biomes.FOREST);
      LevelStem stem = registries.registryOrThrow(Registries.LEVEL_STEM).get(LevelStem.OVERWORLD);
      overworld = stem == null ? null : stem.generator();
      LOG.info("Hollow Crown holds the centre of the overworld ({}); biomes {}, {}, {}", overworld == null ? "no overworld found" : overworld.getClass().getSimpleName(),
            greywaste.getRegisteredName(), range.getRegisteredName(), valley.getRegisteredName());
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
      if (Terrain.mountain(x, z) > Fill.ROCK) {
         return range;
      }
      return (long) x * x + (long) z * z < (long) Fill.VALLEY_GROUND * Fill.VALLEY_GROUND ? valley : greywaste;
   }
}
