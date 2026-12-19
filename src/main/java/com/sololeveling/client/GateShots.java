package com.sololeveling.client;

import com.mojang.logging.LogUtils;
import com.sololeveling.GateRoll;
import com.sololeveling.GateSpace;
import com.sololeveling.Rank;
import com.sololeveling.SealedGates;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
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
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import org.slf4j.Logger;

/**
 * The sealed gates' screenshot run (gradle --offline runGateShotsClient): opens a normal world, raises a gate stone,
 * asks the hunter in (the entrance panel), builds each of the four environments with its Lord, then walks into a real
 * gate for the tracker, saving run/gates/screenshots/gate-*.png. Only with -Dsololeveling.gateshots=true.
 * The window opens on the primary display.
 */
public final class GateShots {
   private static final Logger LOG = LogUtils.getLogger();
   private static final String P = "[solo_leveling gateshots] ";
   private static final String WORLD = "sl-gateshots";
   private static final int WAIT = Integer.getInteger("sololeveling.gateshots.wait", 160);

   /** One picture: what to set up on the server, whether the HUD shows, and how long to wait before taking it. */
   private record View(String name, boolean gui, int ticks, Consumer<MinecraftServer> setUp) {
   }

   private final List<View> views = new ArrayList<>();
   private boolean worldStarted, done;
   private int titleTicks, waitTicks, worldTicks, index, tick;
   /** Set on the server thread once a view's set-up has run; the count to the picture starts only then. */
   private final java.util.concurrent.atomic.AtomicBoolean ready = new java.util.concurrent.atomic.AtomicBoolean();
   private SealedGates.Site stone;

   public GateShots() {
      this.views.add(new View("stone", false, WAIT, this::stone));
      this.views.add(new View("prompt", true, 60, server -> SealedGates.ask(player(server), this.stone)));
      int slot = 1;
      for (GateRoll.Environment env : GateRoll.Environment.values()) {
         int at = slot++;
         GateSpace.Layout[] layout = new GateSpace.Layout[1];
         String key = env.name().toLowerCase(java.util.Locale.ROOT).replace('_', '-');
         this.views.add(new View(key + "-entry", false, WAIT, server -> {
            layout[0] = SealedGates.preview(server, env, GateRoll.Clear.PURGE, Rank.A, at);
            SealedGates.previewLord(server, layout[0], Rank.A);
            BlockPos entry = layout[0].entry;
            look(server, entry.getX() - 1.5, entry.getY() + 1.6, entry.getZ() + 0.5, -90.0F, 6.0F);
         }));
         this.views.add(new View(key + "-room", false, WAIT, server -> {
            GateSpace.Room room = layout[0].rooms.get(Math.min(1, layout[0].rooms.size() - 1));
            BlockPos c = room.centre();
            look(server, c.getX() - room.radius() + 2.5, c.getY() + 2.2, c.getZ() + 0.5, -90.0F, 10.0F);
         }));
         this.views.add(new View(key + "-hall", false, WAIT, server -> {
            BlockPos c = layout[0].hall.centre();
            look(server, c.getX() - layout[0].hall.radius() + 3.5, c.getY() + 6.0, c.getZ() + 2.5, -90.0F, 20.0F);
         }));
      }
      // a real C gate, entered alone: the opening count, then the tracker inside
      SealedGates.Site[] real = new SealedGates.Site[1];
      this.views.add(new View("opening", true, 100, server -> {
         ServerPlayer player = player(server);
         ServerLevel level = server.overworld();
         player.teleportTo(level, this.stone.x + 0.5, this.stone.y + 1, this.stone.z + 12.5, Set.of(), 180.0F, 5.0F);
         player.setGameMode(GameType.SURVIVAL);
         BlockPos at = new BlockPos(this.stone.x + 40, 0, this.stone.z);
         level.getChunk(at.getX() >> 4, at.getZ() >> 4);
         at = at.atY(level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, at.getX(), at.getZ()));
         real[0] = SealedGates.placeAt(level, at, Rank.C,
            new GateRoll.Roll(GateRoll.Environment.FROZEN_REACH, GateRoll.Clear.PURGE, GateRoll.Twist.TIME_LIMIT, false));
         SealedGates.open(player, real[0]);
      }));
      this.views.add(new View("tracker", true, 460, server -> {
      }));
   }

   private static ServerPlayer player(MinecraftServer server) {
      return server.getPlayerList().getPlayers().getFirst();
   }

   private static void look(MinecraftServer server, double x, double y, double z, float yaw, float pitch) {
      ServerPlayer player = player(server);
      ServerLevel space = GateSpace.level(server);
      player.setGameMode(GameType.SPECTATOR);
      player.teleportTo(space, x, y, z, Set.of(), yaw, pitch);
   }

   private void stone(MinecraftServer server) {
      ServerPlayer player = player(server);
      ServerLevel level = server.overworld();
      level.setDayTime(13200);
      level.setWeatherParameters(100000, 0, false, false);
      server.getGameRules().getRule(GameRules.RULE_DAYLIGHT).set(false, server);
      BlockPos at = player.blockPosition().offset(24, 0, 0);
      level.getChunk(at.getX() >> 4, at.getZ() >> 4);
      at = at.atY(level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, at.getX(), at.getZ()));
      this.stone = SealedGates.placeAt(level, at, Rank.B,
         new GateRoll.Roll(GateRoll.Environment.BARROW, GateRoll.Clear.PURGE, GateRoll.Twist.DOUBLE_ELITES, true));
      player.setGameMode(GameType.CREATIVE);
      player.getAbilities().flying = true;
      player.onUpdateAbilities();
      player.teleportTo(level, this.stone.x - 9.5, this.stone.y + 3.5, this.stone.z + 9.5, Set.of(), -135.0F, 12.0F);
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
      if (this.index >= this.views.size()) {
         this.done = true;
         LOG.info(P + "done");
         mc.stop();
         return;
      }
      View view = this.views.get(this.index);
      if (this.tick < 0) {
         // waiting for the server to finish this view's set-up: world generation can hold it for seconds
         if (this.ready.get()) {
            this.tick = 1;
         }
         return;
      }
      if (this.tick == 0) {
         this.ready.set(false);
         mc.setScreen(null);
         mc.options.hideGui = !view.gui;
         mc.options.renderDistance().set(12);
         mc.options.guiScale().set(view.gui ? 3 : 0);
         mc.resizeDisplay();
         server.execute(() -> {
            try {
               view.setUp.accept(server);
               LOG.info(P + "view {}", view.name);
            } catch (RuntimeException e) {
               LOG.error(P + "view " + view.name + " failed", e);
            }
            this.ready.set(true);
         });
         this.tick = -1;
         return;
      } else if (this.tick == view.ticks - 5) {
         String name = "gate-" + view.name + ".png";
         Screenshot.grab(mc.gameDirectory, name, mc.getMainRenderTarget(), msg -> LOG.info(P + "screenshot {}", name));
      }
      if (++this.tick >= view.ticks) {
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
      LevelSettings settings = new LevelSettings(WORLD, GameType.CREATIVE, false, Difficulty.NORMAL, true, new GameRules(), WorldDataConfiguration.DEFAULT);
      mc.createWorldOpenFlows().createFreshLevel(WORLD, settings, new WorldOptions(Long.getLong("sololeveling.seed", 1L), false, false),
         registries -> registries.lookupOrThrow(Registries.WORLD_PRESET).getOrThrow(WorldPresets.NORMAL).value().createWorldDimensions(), new TitleScreen());
   }
}
