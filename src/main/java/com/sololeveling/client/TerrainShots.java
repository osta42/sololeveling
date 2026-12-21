package com.sololeveling.client;

import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Stream;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.LevelLoadingScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import org.slf4j.Logger;

/**
 * The terrain check for new world-generation mods (gradle --offline -PwithTerrain=all runTerrainShotsClient; -PwithTerrain=base for
 * Terralith + Tectonic alone, to compare): a fresh normal world, the Hollow Crown from above, then views on the hunters' start ring.
 * At each view it counts floating or stacked ground in 25 columns, and once it counts which mods' biomes fill the ring. Log lines
 * "[solo_leveling terrain]", pictures run/terrain/screenshots/terrain-*.png. Only with -Dsololeveling.terrainshots=true.
 */
public final class TerrainShots {
   private static final Logger LOG = LogUtils.getLogger();
   private static final String P = "[solo_leveling terrain] ";
   private static final String WORLD = "sl-terrain";
   private static final int WAIT = Integer.getInteger("sololeveling.terrainshots.wait", 400);

   /** A spot to look from: x, z, height above the ground, yaw and pitch; a crown view uses y as is. */
   private record View(String name, double x, double z, double up, boolean ground, float yaw, float pitch) {
   }

   private final List<View> views = new ArrayList<>();
   private final AtomicBoolean ready = new AtomicBoolean();
   private boolean worldStarted, done, counted;
   private int titleTicks, waitTicks, worldTicks, index, tick;
   private int floating, stacked, columns;

   public TerrainShots() {
      this.views.add(new View("crown-from-above", 0, 0, 420, false, 180.0F, 12.0F));
      this.views.add(new View("crown-valley", 0, 700, 300, false, 180.0F, 30.0F));
      double[] angles = {0, 45, 90, 135, 180, 225, 270, 315};
      for (double deg : angles) {
         double a = Math.toRadians(deg);
         double r = com.sololeveling.Rings.START_RADIUS + 100.0;
         // look along the ring, a little down
         this.views.add(new View("start-" + (int) deg, r * Math.cos(a), r * Math.sin(a), 28, true, (float) deg, 22.0F));
      }
      for (double deg : new double[]{30, 160, 250}) {
         double a = Math.toRadians(deg);
         this.views.add(new View("mid-" + (int) deg, 8000 * Math.cos(a), 8000 * Math.sin(a), 28, true, (float) deg + 90.0F, 20.0F));
      }
   }

   private static ServerPlayer player(MinecraftServer server) {
      return server.getPlayerList().getPlayers().getFirst();
   }

   private void setUp(MinecraftServer server, View view) {
      ServerPlayer player = player(server);
      ServerLevel level = server.overworld();
      int x = (int) Math.floor(view.x), z = (int) Math.floor(view.z);
      double y = view.up;
      if (view.ground) {
         for (int cx = -2; cx <= 2; cx++) {
            for (int cz = -2; cz <= 2; cz++) {
               level.getChunk((x >> 4) + cx, (z >> 4) + cz);
            }
         }
         y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z) + view.up;
         this.check(level, view.name, x, z);
      }
      player.setGameMode(GameType.SPECTATOR);
      player.teleportTo(level, view.x + 0.5, y, view.z + 0.5, Set.of(), view.yaw, view.pitch);
   }

   /** 25 columns 8 blocks apart: ground with a gap of air under it (floating), or a second grass surface buried below (stacked). */
   private void check(ServerLevel level, String name, int x0, int z0) {
      int floating = 0, stacked = 0;
      for (int i = -2; i <= 2; i++) {
         for (int j = -2; j <= 2; j++) {
            int x = x0 + i * 8, z = z0 + j * 8;
            int top = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z) - 1;
            BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos(x, top, z);
            BlockState surface = level.getBlockState(pos);
            while (top > level.getMinBuildHeight() && (surface.is(BlockTags.LOGS) || surface.is(BlockTags.LEAVES))) {
               surface = level.getBlockState(pos.setY(--top)); // trunks are not ground
            }
            if (!surface.getFluidState().isEmpty()) {
               continue; // water: nothing to float
            }
            boolean gap = false, grassBelow = false;
            int airRun = 0;
            for (int y = top - 1; y > top - 90 && y > level.getMinBuildHeight(); y--) {
               BlockState state = level.getBlockState(pos.setY(y));
               if (state.isAir()) {
                  airRun++;
               } else {
                  if (airRun >= 3 && y > top - 12) {
                     gap = true; // the ground at the top is a thin shelf over open air
                  }
                  if (airRun >= 1 && state.is(BlockTags.DIRT) && level.getBlockState(pos.setY(y + 1)).isAir() && state.getBlock() == net.minecraft.world.level.block.Blocks.GRASS_BLOCK) {
                     grassBelow = true; // a lit grass floor under the surface
                  }
                  airRun = 0;
               }
            }
            floating += gap ? 1 : 0;
            stacked += grassBelow ? 1 : 0;
         }
      }
      this.floating += floating;
      this.stacked += stacked;
      this.columns += 25; // water columns count as solid
      String biome = level.getBiome(new BlockPos(x0, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x0, z0), z0)).unwrapKey()
         .map(k -> k.location().toString()).orElse("?");
      LOG.info(P + "{} at {}, {}: biome {}, {} of 25 columns thin over air, {} with buried grass", name, x0, z0, biome, floating, stacked);
   }

   /** Which mods' biomes fill the start ring: 720 points between the start radius and 2000 blocks further out. */
   private static void countBiomes(ServerLevel level) {
      Map<String, Integer> byMod = new TreeMap<>();
      Map<String, Integer> byBiome = new TreeMap<>();
      var source = level.getChunkSource().getGenerator().getBiomeSource();
      var sampler = level.getChunkSource().randomState().sampler();
      for (int i = 0; i < 720; i++) {
         double a = Math.toRadians(i * 0.5);
         double r = com.sololeveling.Rings.START_RADIUS + (i % 8) * 250.0;
         int x = (int) (r * Math.cos(a)), z = (int) (r * Math.sin(a));
         String key = source.getNoiseBiome(x >> 2, 64 >> 2, z >> 2, sampler).unwrapKey().map(k -> k.location().toString()).orElse("?");
         byMod.merge(key.substring(0, key.indexOf(':')), 1, Integer::sum);
         byBiome.merge(key, 1, Integer::sum);
      }
      LOG.info(P + "start ring biomes by mod: {}", byMod);
      LOG.info(P + "start ring biomes: {} kinds: {}", byBiome.size(), byBiome);
   }

   @SubscribeEvent
   public void onTick(ClientTickEvent.Post event) {
      Minecraft mc = Minecraft.getInstance();
      if (!this.worldStarted) {
         if (mc.getOverlay() == null && mc.level == null && ++this.titleTicks == 100) {
            this.worldStarted = true;
            mc.options.pauseOnLostFocus = false;
            mc.getWindow().setWindowed(1600, 900);
            this.startWorld(mc);
         }
         return;
      }
      if (this.done) {
         return;
      }
      if (mc.level == null || mc.player == null || mc.getSingleplayerServer() == null || mc.screen instanceof LevelLoadingScreen) {
         if (++this.waitTicks > 20 * 600) {
            LOG.error(P + "the world did not load");
            this.done = true;
            mc.stop();
         }
         return;
      }
      if (++this.worldTicks < 60) {
         return;
      }
      MinecraftServer server = mc.getSingleplayerServer();
      if (!this.counted) {
         this.counted = true;
         server.execute(() -> countBiomes(server.overworld()));
      }
      if (this.index >= this.views.size()) {
         this.done = true;
         LOG.info(P + "done: {} of {} columns thin over air, {} with buried grass", this.floating, this.columns, this.stacked);
         mc.stop();
         return;
      }
      View view = this.views.get(this.index);
      if (this.tick < 0) {
         if (this.ready.get()) {
            this.tick = 1;
         }
         return;
      }
      if (this.tick == 0) {
         this.ready.set(false);
         mc.setScreen(null);
         mc.options.hideGui = true;
         mc.options.cloudStatus().set(net.minecraft.client.CloudStatus.OFF);
         mc.options.renderDistance().set(16);
         server.execute(() -> {
            try {
               this.setUp(server, view);
            } catch (RuntimeException e) {
               LOG.error(P + "view " + view.name + " failed", e);
            }
            this.ready.set(true);
         });
         this.tick = -1;
         return;
      } else if (this.tick == WAIT - 5) {
         String name = "terrain-" + view.name + ".png";
         Screenshot.grab(mc.gameDirectory, name, mc.getMainRenderTarget(), msg -> LOG.info(P + "screenshot {}", name));
      }
      if (++this.tick >= WAIT) {
         this.tick = 0;
         this.index++;
      }
   }

   private void startWorld(Minecraft mc) {
      Path saves = mc.gameDirectory.toPath().resolve("saves").resolve(WORLD);
      if (Files.exists(saves)) {
         try (Stream<Path> walk = Files.walk(saves)) {
            walk.sorted(Comparator.reverseOrder()).forEach(p -> p.toFile().delete());
         } catch (IOException e) {
            LOG.warn(P + "could not clear the old world", e);
         }
      }
      LevelSettings settings = new LevelSettings(WORLD, GameType.CREATIVE, false, Difficulty.PEACEFUL, true, new GameRules(), WorldDataConfiguration.DEFAULT);
      mc.createWorldOpenFlows().createFreshLevel(WORLD, settings, new WorldOptions(Long.getLong("sololeveling.seed", 1L), true, false),
         registries -> registries.lookupOrThrow(Registries.WORLD_PRESET).getOrThrow(WorldPresets.NORMAL).value().createWorldDimensions(), new TitleScreen());
   }
}
