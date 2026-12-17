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
      if (Boolean.getBoolean("hollowcrown.proof")) {
         NeoForge.EVENT_BUS.register(new Proof());
         modBus.addListener(net.neoforged.neoforge.event.RegisterGameTestsEvent.class, event -> event.register(Proof.class));
      }
   }

   private static void onAboutToStart(ServerAboutToStartEvent event) {
      var registries = event.getServer().registryAccess();
      // placeholder biomes until the region has its own (ash and autumn ground are a later step)
      Registry<Biome> biomes = registries.registryOrThrow(Registries.BIOME);
      greywaste = biomes.getHolderOrThrow(Biomes.PLAINS);
      range = biomes.getHolderOrThrow(Biomes.STONY_PEAKS);
      valley = biomes.getHolderOrThrow(Biomes.FOREST);
      LevelStem stem = registries.registryOrThrow(Registries.LEVEL_STEM).get(LevelStem.OVERWORLD);
      overworld = stem == null ? null : stem.generator();
      LOG.info("Hollow Crown holds the centre of the overworld ({})", overworld == null ? "no overworld found" : overworld.getClass().getSimpleName());
   }

   public static boolean owns(Object generator) {
      return generator == overworld;
   }

   /** The biome at a block position inside the region. */
   public static Holder<Biome> biome(int x, int z) {
      long d = (long) x * x + (long) z * z;
      if (d < (long) Region.RANGE_INNER * Region.RANGE_INNER) {
         return valley;
      }
      return Terrain.mountain(x, z) > 6 ? range : greywaste;
   }
}
