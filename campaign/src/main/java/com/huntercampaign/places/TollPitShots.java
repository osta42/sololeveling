package com.huntercampaign.places;

import com.huntercampaign.Campaign;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.BackupConfirmScreen;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.LevelLoadingScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/**
 * Pictures of the Toll Pit. On a flat field: :campaign:runViewsClient -Pviews=pit. On the land of seed 3220: the same with
 * -Pdir=land, twice: the first run only makes the land and keeps it (saves/pit-base, pit-ground.txt), each later one builds into
 * a copy of it. Cameras: pit-views.txt in the game's folder when there is one, a line each: name x y z yaw pitch time, where x
 * and z count from the middle of the pit and y is the height in the world less that of the pit's floor.
 */
@EventBusSubscriber(modid = Campaign.MODID, value = Dist.CLIENT)
public final class TollPitShots {
   private static final boolean ON = System.getProperty("huntercampaign.views", "").equals("pit");
   private static final int REACH = 9, WAIT = Integer.getInteger("huntercampaign.pitwait", 700);

   private record View(String name, double x, double y, double z, float yaw, float pitch, int time) {
   }

   private static final List<View> VIEWS = new ArrayList<>();
   private static int titled, t, stood;
   private static boolean begun, done, land, fresh;
   private static volatile boolean ready;

   private TollPitShots() {
   }

   @SubscribeEvent
   public static void onTick(ClientTickEvent.Post event) {
      Minecraft mc = Minecraft.getInstance();
      if (!ON || done) {
         return;
      }
      try {
         if (!begun) {
            if (mc.getOverlay() == null && mc.level == null && ++titled == 60) {
               begun = true;
               mc.options.pauseOnLostFocus = false;
               mc.options.renderDistance().set(12);
               mc.getWindow().setWindowed(1600, 900);
               open(mc);
            }
            return;
         }
         if (mc.level == null || mc.player == null || mc.getSingleplayerServer() == null) {
            if (mc.screen != null && ++stood % 60 == 0) {
               int skip = mc.screen instanceof BackupConfirmScreen ? 1 : mc.screen instanceof ConfirmScreen ? 0 : -1;
               if (skip >= 0) {
                  ((Button)mc.screen.children().stream().filter(c -> c instanceof Button).skip(skip).findFirst().orElseThrow()).onPress();
               }
            }
            return;
         }
         if (mc.screen != null && !(mc.screen instanceof LevelLoadingScreen)) {
            mc.setScreen(null);
         }
         run(mc);
      } catch (IOException e) {
         throw new IllegalStateException(e);
      }
   }

   private static void run(Minecraft mc) throws IOException {
      var server = mc.getSingleplayerServer();
      ServerLevel level = server.overworld();
      mc.mouseHandler.releaseMouse();
      BlockPos middle = land ? TollPit.LAND : new BlockPos(0, 0, 0);
      if (t == 0) {
         mc.options.hideGui = true;
         server.execute(() -> {
            ServerPlayer hunter = server.getPlayerList().getPlayers().getFirst();
            hunter.getAbilities().flying = true;
            hunter.onUpdateAbilities();
            level.setWeatherParameters(1000000, 0, false, false);
            hunter.teleportTo(level, middle.getX() + 0.5, 150, middle.getZ() + 0.5, Set.of(), 0, 60);
            ChunkPos c = new ChunkPos(middle);
            long start = System.currentTimeMillis();
            for (int x = -REACH; x <= REACH; x++) {
               for (int z = -REACH; z <= REACH; z++) {
                  level.getChunk(c.x + x, c.z + z);
               }
            }
            Campaign.LOG.info("[pit shots] the land is there after {} s", (System.currentTimeMillis() - start) / 1000);
            try {
               if (fresh) {
                  survey(level, middle, mc.gameDirectory.toPath().resolve("pit-ground.txt"));
               } else {
                  start = System.nanoTime();
                  if (land) {
                     // the command itself, as a hunter would give it
                     server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), "campaign build pit");
                  } else {
                     TollPit.build(level, middle.atY(-46), java.nio.file.Files.exists(mc.gameDirectory.toPath().resolve("hill")) ? TollPit.Field.HILL : TollPit.Field.FLAT);
                  }
                  Campaign.LOG.info("[pit shots] built in {} ms", (System.nanoTime() - start) / 1000000);
               }
            } catch (IOException e) {
               throw new IllegalStateException(e);
            }
            ready = true;
         });
         views(mc);
      }
      if (!ready) {
         t = 1;
         return;
      }
      t++;
      int i = Math.max(0, t - WAIT) / 50, phase = (t - WAIT) % 50;
      if (t < WAIT && t != WAIT - 200) {
         return;
      }
      if (i >= VIEWS.size()) {
         done = true;
         if (land && !fresh) {
            server.submit(() -> TollPitTest.ask(level, middle, "land")).exceptionally(e -> {
               Campaign.LOG.error("[field pit] broke on the land", e);
               return null;
            }).join();
         }
         Campaign.LOG.info("[pit shots] done");
         mc.stop();
         return;
      }
      View view = VIEWS.get(i);
      if (phase == 0 || t == WAIT - 200) {
         server.execute(() -> {
            int floor = fresh ? 50 : TollPit.floor(level);
            level.setDayTime(view.time);
            // a name with @ in it: x y z are counted from that spot, not from the middle of the floor
            int mark = view.name.indexOf('@');
            var spot = mark < 0 ? null : Spots.get(level, view.name.substring(mark + 1));
            double x = spot == null ? middle.getX() : spot.at().x, y = spot == null ? floor : spot.at().y, z = spot == null ? middle.getZ() : spot.at().z;
            server.getPlayerList().getPlayers().getFirst().teleportTo(level, x + view.x, y + view.y - 1.62, z + view.z, Set.of(), view.yaw, view.pitch);
         });
      }
      if (phase == 45) {
         String name = "pit-" + (land ? "land-" : "flat-") + (fresh ? "before-" : "") + view.name + ".png";
         Screenshot.grab(mc.gameDirectory, name, mc.getMainRenderTarget(), said -> Campaign.LOG.info("[pit shots] {}", name));
      }
   }

   private static void views(Minecraft mc) throws IOException {
      Path own = mc.gameDirectory.toPath().resolve("pit-views.txt");
      List<String> lines = Files.exists(own) ? Files.readAllLines(own) : List.of(
         "1-south 0 60 95 180 25 3500", "2-north 0 60 -95 0 25 3500", "3-east 95 60 0 90 25 3500", "4-west -95 60 0 -90 25 3500", "5-above 0 130 1 180 90 6000");
      for (String line : lines) {
         String[] w = line.trim().split("\\s+");
         if (w.length == 7 && !line.startsWith("#")) {
            VIEWS.add(new View(w[0], Double.parseDouble(w[1]), Double.parseDouble(w[2]), Double.parseDouble(w[3]), Float.parseFloat(w[4]), Float.parseFloat(w[5]), Integer.parseInt(w[6])));
         }
      }
   }

   private static void survey(ServerLevel level, BlockPos middle, Path to) throws IOException {
      StringBuilder out = new StringBuilder();
      for (int x = -130; x <= 130; x++) {
         for (int z = -130; z <= 130; z++) {
            int y = TollPit.ground(level, middle.getX() + x, middle.getZ() + z);
            BlockPos p = new BlockPos(middle.getX() + x, y, middle.getZ() + z);
            out.append(x).append(' ').append(z).append(' ').append(y).append(' ').append(level.getFluidState(p.above()).isEmpty() ? '-' : '~').append(' ')
               .append(net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(level.getBlockState(p).getBlock())).append(' ')
               .append(level.getBiome(p).unwrapKey().orElseThrow().location()).append('\n');
         }
      }
      Files.writeString(to, out);
   }

   private static void open(Minecraft mc) throws IOException {
      Path saves = mc.gameDirectory.toPath().resolve("saves"), base = saves.resolve("pit-base"), copy = saves.resolve("pit-shots");
      land = mc.gameDirectory.toPath().toAbsolutePath().normalize().getFileName().toString().equals("land");
      fresh = land && !Files.exists(mc.gameDirectory.toPath().resolve("pit-ground.txt"));
      wipe(copy);
      if (land && !fresh) {
         try (Stream<Path> walk = Files.walk(base)) {
            for (Path p : walk.toList()) {
               if (!p.endsWith("session.lock")) {
                  Files.createDirectories(copy.resolve(base.relativize(p)).getParent());
                  Files.copy(p, copy.resolve(base.relativize(p)));
               }
            }
         }
         mc.createWorldOpenFlows().openWorld("pit-shots", () -> mc.setScreen(new TitleScreen()));
         return;
      }
      if (land) {
         wipe(base);
      }
      GameRules rules = new GameRules();
      rules.getRule(GameRules.RULE_DAYLIGHT).set(false, null);
      rules.getRule(GameRules.RULE_DOMOBSPAWNING).set(false, null);
      String name = land ? "pit-base" : "pit-shots";
      mc.createWorldOpenFlows().createFreshLevel(name, new LevelSettings(name, GameType.CREATIVE, false, Difficulty.PEACEFUL, true, rules, WorldDataConfiguration.DEFAULT), new WorldOptions(land ? 3220L : 1L, land, false),
         registries -> registries.lookupOrThrow(Registries.WORLD_PRESET).getOrThrow(land ? WorldPresets.NORMAL : WorldPresets.FLAT).value().createWorldDimensions(), new TitleScreen());
   }

   private static void wipe(Path world) throws IOException {
      if (Files.exists(world)) {
         try (Stream<Path> walk = Files.walk(world)) {
            walk.sorted(Comparator.reverseOrder()).forEach(p -> p.toFile().delete());
         }
      }
   }
}
