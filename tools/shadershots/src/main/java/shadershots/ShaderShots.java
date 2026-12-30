package shadershots;

import com.mojang.datafixers.util.Pair;
import com.mojang.logging.LogUtils;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Properties;
import net.irisshaders.iris.Iris;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.AccessibilityOnboardingScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;

/**
 * Opens one world and does what run/plan.txt says, line by line; when it is done it waits for the next plan.txt (the file is
 * taken away as it is read), so presets are tuned without restarting the game. Lines: config FILE | cmd COMMAND | biome ID |
 * structure ID | wait TICKS | settle TICKS (chunks built, then ticks) | shot NAME | slot N | fps LIMIT | quit
 */
@Mod("shadershots")
public class ShaderShots {
   private static final Logger LOG = LogUtils.getLogger();
   private static final String P = "[shots] ";
   private static final String WORLD = "shots";
   private final Deque<String> plan = new ArrayDeque<>();
   private boolean started;
   private int title;
   private int wait;
   private int settle = -1;
   private int patience;
   private volatile boolean busy;

   public ShaderShots() {
      NeoForge.EVENT_BUS.register(this);
   }

   @SubscribeEvent
   public void onTick(ClientTickEvent.Post event) {
      Minecraft mc = Minecraft.getInstance();
      if (mc.screen instanceof AccessibilityOnboardingScreen) {
         mc.options.onboardAccessibility = false;
         mc.setScreen(new TitleScreen());
      }
      if (!this.started) {
         if (mc.getOverlay() == null && mc.level == null && mc.screen != null && ++this.title == 20) {
            this.started = true;
            mc.options.pauseOnLostFocus = false;
            mc.getTutorial().setStep(net.minecraft.client.tutorial.TutorialSteps.NONE);
            startWorld(mc);
         }
         return;
      }
      if (mc.level == null || mc.player == null || mc.getSingleplayerServer() == null || this.busy) {
         return;
      }
      if (this.wait > 0) {
         this.wait--;
         return;
      }
      if (this.settle >= 0) {
         if (mc.levelRenderer.hasRenderedAllSections() || ++this.patience > 600) {
            this.wait = this.settle;
            this.settle = -1;
            this.patience = 0;
         }
         return;
      }
      try {
         if (this.plan.isEmpty()) {
            Path next = mc.gameDirectory.toPath().resolve("plan.txt");
            if (!Files.exists(next)) {
               this.wait = 10;
               return;
            }
            this.plan.addAll(Files.readAllLines(next));
            Files.delete(next);
         }
         step(mc, this.plan.poll().trim());
         if (this.plan.isEmpty()) {
            LOG.info(P + "PLAN DONE");
         }
      } catch (Exception e) {
         LOG.error(P + "FAILED", e);
      }
   }

   private void step(Minecraft mc, String line) throws Exception {
      if (line.isEmpty() || line.startsWith("#")) {
         return;
      }
      String[] parts = line.split(" ", 2);
      String arg = parts.length > 1 ? parts[1] : "";
      switch (parts[0]) {
         case "config" -> {
            // what Iris's own "Import settings from file" does
            Properties properties = new Properties();
            try (InputStream in = Files.newInputStream(mc.gameDirectory.toPath().resolve("shaderpacks").resolve(arg))) {
               properties.load(in);
            }
            Iris.queueShaderPackOptionsFromProperties(properties);
            long t = System.nanoTime();
            Iris.reload();
            LOG.info(P + "config {} loaded in {} ms, fallback={}", arg, (System.nanoTime() - t) / 1000000, Iris.isFallback());
            this.settle = 40;
            this.wait = 20;
         }
         case "cmd" -> server(mc, (level, player) ->
            level.getServer().getCommands().performPrefixedCommand(player.createCommandSourceStack().withPermission(4), arg));
         case "biome" -> server(mc, (level, player) -> {
            ResourceKey<Biome> key = ResourceKey.create(Registries.BIOME, ResourceLocation.parse(arg));
            Pair<BlockPos, Holder<Biome>> found = level.findClosestBiome3d(b -> b.is(key), player.blockPosition(), 6400, 32, 64);
            LOG.info(P + "biome {} at {}", arg, found == null ? "NONE" : found.getFirst());
            if (found != null) {
               BlockPos p = found.getFirst();
               level.getChunk(p);
               int y = level.dimensionType().hasCeiling() ? p.getY() : level.getHeight(Heightmap.Types.MOTION_BLOCKING, p.getX(), p.getZ()) + 6;
               player.teleportTo(level, p.getX() + 0.5, y, p.getZ() + 0.5, 0, 10);
            }
         });
         case "wait" -> this.wait = Integer.parseInt(arg);
         case "settle" -> {
            this.wait = 30;
            this.settle = Integer.parseInt(arg);
         }
         case "slot" -> mc.player.getInventory().selected = Integer.parseInt(arg);
         case "fps" -> mc.options.framerateLimit().set(Integer.parseInt(arg));
         case "gui" -> mc.options.hideGui = arg.equals("off");
         case "view" -> mc.options.renderDistance().set(Integer.parseInt(arg));
         case "shot" -> {
            LOG.info(P + "shot {} fps {} at {} yaw {} pitch {}", arg, mc.getFps(), mc.player.position(), mc.player.getYRot(), mc.player.getXRot());
            Screenshot.grab(mc.gameDirectory, arg + ".png", mc.getMainRenderTarget(), m -> { });
         }
         case "quit" -> mc.stop();
         default -> LOG.error(P + "unknown line {}", line);
      }
   }

   private interface OnServer {
      void run(ServerLevel level, ServerPlayer player);
   }

   private void server(Minecraft mc, OnServer job) {
      this.busy = true;
      var server = mc.getSingleplayerServer();
      server.execute(() -> {
         try {
            ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
            job.run(player.serverLevel(), player);
         } catch (Exception e) {
            LOG.error(P + "FAILED on the server", e);
         } finally {
            this.busy = false;
         }
      });
   }

   private static void startWorld(Minecraft mc) {
      if (mc.getLevelSource().levelExists(WORLD)) {
         mc.createWorldOpenFlows().openWorld(WORLD, () -> LOG.error(P + "FAILED to open the world"));
         return;
      }
      GameRules rules = new GameRules();
      rules.getRule(GameRules.RULE_DAYLIGHT).set(false, null);
      rules.getRule(GameRules.RULE_WEATHER_CYCLE).set(false, null);
      rules.getRule(GameRules.RULE_DOMOBSPAWNING).set(false, null);
      rules.getRule(GameRules.RULE_SENDCOMMANDFEEDBACK).set(false, null);
      LevelSettings settings = new LevelSettings(WORLD, GameType.SPECTATOR, false, Difficulty.PEACEFUL, true, rules, WorldDataConfiguration.DEFAULT);
      mc.createWorldOpenFlows().createFreshLevel(WORLD, settings, new WorldOptions(20261229L, true, false),
         registries -> registries.lookupOrThrow(Registries.WORLD_PRESET).getOrThrow(WorldPresets.NORMAL).value().createWorldDimensions(), new TitleScreen());
   }
}
