package com.huntercampaign.places;

import com.huntercampaign.Campaign;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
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
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/**
 * Pictures of the town and the road: :campaign:runViewsClient -Pviews=town on a flat field, with -Pdir=land on the real land of seed
 * 3220. The land is made once and kept (saves/town-pristine); every run works on a copy. -Pviews=town-survey writes the ground down.
 * What is photographed stands in town-views.txt in the game folder, one a line: name, then eye and aim as x up z from the town's
 * middle (up: blocks over the ground there), then the time of day and the town's stage if wanted (2: as late as it gets, 3: on
 * the last evening, with the long table; these come after the others, there is no way back).
 */
@EventBusSubscriber(modid = Campaign.MODID, value = Dist.CLIENT)
final class TownShots {
   private static final String WANTED = System.getProperty("huntercampaign.views", "");
   private static final boolean ON = WANTED.equals("town") || WANTED.equals("town-survey");
   private static final String WORLD = "town-work", CLEAN = "town-pristine";

   private record View(String name, double x, double up, double z, double tx, double tup, double tz, long time, int stage) {
   }

   private static final List<View> VIEWS = new ArrayList<>();
   private static int titled, in, t, i;
   private static boolean begun, done;
   private static volatile boolean started;
   private static volatile boolean ready;
   private static volatile int chunks;

   private TownShots() {
   }

   private static boolean land() {
      return ModList.get().isLoaded("tectonic");
   }

   @SubscribeEvent
   public static void onTick(ClientTickEvent.Post event) {
      if (!ON || done) {
         return;
      }
      Minecraft mc = Minecraft.getInstance();
      if (!begun) {
         if (mc.getOverlay() == null && mc.level == null && ++titled == 60) {
            begun = true;
            mc.options.pauseOnLostFocus = false;
            mc.options.renderDistance().set(18);
            mc.options.simulationDistance().set(8);
            mc.getWindow().setWindowed(1600, 900);
            world(mc);
         }
         return;
      }
      if (mc.level == null) {
         // the game asks for a copy first, or warns of the land's pack; this is a copy already
         int skip = mc.screen instanceof net.minecraft.client.gui.screens.BackupConfirmScreen ? 1 : mc.screen instanceof net.minecraft.client.gui.screens.ConfirmScreen ? 0 : -1;
         if (skip >= 0 && ++titled % 20 == 0) {
            List<net.minecraft.client.gui.components.Button> buttons = new ArrayList<>();
            mc.screen.children().forEach(c -> {
               if (c instanceof net.minecraft.client.gui.components.Button b) {
                  buttons.add(b);
               }
            });
            Campaign.LOG.info("[town shots] past the screen: {}", mc.screen.getTitle().getString());
            buttons.get(skip).onPress();
         }
      }
      if (mc.level == null || mc.player == null || mc.getSingleplayerServer() == null || ++in < 60) {
         return;
      }
      MinecraftServer server = mc.getSingleplayerServer();
      mc.mouseHandler.releaseMouse();
      if (mc.screen instanceof net.minecraft.client.gui.screens.DeathScreen) {
         mc.player.respawn();
         mc.setScreen(null);
      }
      if (mc.screen instanceof net.minecraft.client.gui.screens.PauseScreen) {
         mc.setScreen(null);
      }
      if (!started) {
         started = true;
         server.execute(() -> prepare(server));
         return;
      }
      if (!ready) {
         return;
      }
      if (i >= VIEWS.size()) {
         done = true;
         Campaign.LOG.info("[town shots] done");
         mc.stop();
         return;
      }
      View v = VIEWS.get(i);
      if (t++ == 0) {
         mc.setScreen(null);
         mc.options.hideGui = true;
         server.execute(() -> place(server.getPlayerList().getPlayers().getFirst(), v));
      }
      if (t == 90 && mc.levelRenderer.countRenderedSections() < 10 || t > 90 && t < 1500 && !mc.levelRenderer.hasRenderedAllSections()) {
         t = Math.max(t, 91);
         if (t < 1400) {
            return;
         }
      }
      if (t >= 160 || t >= 1400) {
         String name = (land() ? "land-" : "flat-") + v.name + ".png";
         Screenshot.grab(mc.gameDirectory, name, mc.getMainRenderTarget(), said -> Campaign.LOG.info("[town shots] {}", name));
         t = 0;
         i++;
      }
   }

   private static void prepare(MinecraftServer server) {
      ServerLevel level = server.overworld();
      if (WANTED.equals("town-survey")) {
         ready = survey(level);
         if (!ready) {
            started = false;
         }
         return;
      }
      ServerPlayer first = server.getPlayerList().getPlayers().getFirst();
      first.setGameMode(GameType.CREATIVE);
      first.setInvulnerable(true);
      first.getAbilities().flying = true;
      first.onUpdateAbilities();
      long began = System.nanoTime();
      BlockPos at = land() ? null : new BlockPos(3000, 0, 3000); // away from the Spire, which stands at 0, 0
      if (at != null) {
         Town.origin = at;
      }
      Places.ALL.get("town").build(level);
      long town = System.nanoTime();
      Places.ALL.get("road").build(level);
      Campaign.LOG.info("[town shots] built: town {} ms, road {} ms", (town - began) / 1000000, (System.nanoTime() - town) / 1000000);
      List<String> faults = TownCheck.run(level);
      Campaign.LOG.info("[town shots] {} faults at the spots", faults.size());
      faults.forEach(line -> Campaign.LOG.info("[town shots] {}", line));
      TownCheck.sum(level);
      Places.ALL.get("town").build(level);
      Places.ALL.get("road").build(level);
      Campaign.LOG.info("[town shots] built again: {} blocks differ", TownCheck.differ(level).size());
      Town.stage(level, 1);
      Town.stage(level, 0);
      List<String> off = TownCheck.differ(level);
      Campaign.LOG.info("[town shots] to the evening and back: {} blocks differ", off.size());
      off.stream().limit(20).forEach(line -> Campaign.LOG.info("[town shots] {}", line));
      try {
         for (String line : Files.readAllLines(server.getServerDirectory().resolve("town-views.txt"))) {
            String[] w = line.trim().split("\\s+");
            if (w.length >= 7 && !line.startsWith("#")) {
               double[] n = new double[6];
               for (int k = 0; k < 6; k++) {
                  n[k] = Double.parseDouble(w[k + 1]);
               }
               VIEWS.add(new View(w[0], n[0], n[1], n[2], n[3], n[4], n[5], w.length > 7 ? Long.parseLong(w[7]) : 3000L, w.length > 8 ? Integer.parseInt(w[8]) : 0));
            }
         }
      } catch (IOException e) {
         Campaign.LOG.warn("[town shots] no views", e);
      }
      int room = 0;
      if (Files.exists(server.getServerDirectory().resolve("town-rooms.txt"))) {
         for (double[] r : Town.draw(level, Set.of()).rooms) {
            VIEWS.add(new View("room-" + room++, r[0], r[1] + 200, r[2], r[3], r[4] + 200, r[5], 3000L, 0));
         }
      }
      com.huntercampaign.Steps.jump(first, "c5_wall"); // not the first chapter, which would take the camera along on its cart
      ready = true;
   }

   private static void place(ServerPlayer hunter, View v) {
      ServerLevel level = hunter.serverLevel();
      level.setDayTime(v.time);
      level.setWeatherParameters(100000, 0, false, false);
      if (v.stage < 2) {
         Town.stage(level, v.stage);
      } else {
         com.huntercampaign.chapters.TownLater.show(level, hunter, v.stage == 3);
      }
      BlockPos o = Town.middle(level);
      double x = o.getX() + v.x, z = o.getZ() + v.z, tx = o.getX() + v.tx, tz = o.getZ() + v.tz;
      // up of 100 and more: a height of its own, over the town's middle (for rooms)
      double y = (v.up >= 100 ? o.getY() + v.up - 200 : Town.ground(level, (int) Math.floor(x), (int) Math.floor(z)) + 1 + v.up);
      double ty = (v.tup >= 100 ? o.getY() + v.tup - 200 : Town.ground(level, (int) Math.floor(tx), (int) Math.floor(tz)) + 1 + v.tup);
      Spots.Spot door = v.name.startsWith("door-") ? Spots.get(level, "town.home." + v.name.split("-")[1]) : null;
      if (door != null) {
         // "door-13-in": a house by its door's number, eye and aim as steps out of the door (x) and beside it (z); up from the doorstep
         net.minecraft.world.phys.Vec3 out = net.minecraft.world.phys.Vec3.directionFromRotation(0.0F, door.yaw()), by = new net.minecraft.world.phys.Vec3(-out.z, 0.0, out.x);
         net.minecraft.world.phys.Vec3 eye = door.at().add(out.scale(v.x)).add(by.scale(v.z)), aim = door.at().add(out.scale(v.tx)).add(by.scale(v.tz));
         x = eye.x;
         y = eye.y + v.up;
         z = eye.z;
         tx = aim.x;
         ty = aim.y + v.tup;
         tz = aim.z;
      }
      float yaw = (float) Math.toDegrees(Math.atan2(-(tx - x), tz - z));
      float pitch = (float) -Math.toDegrees(Math.atan2(ty - y, Math.hypot(tx - x, tz - z)));
      hunter.getAbilities().flying = true;
      hunter.onUpdateAbilities();
      hunter.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.NIGHT_VISION, 1, 0, false, false));
      hunter.setHealth(hunter.getMaxHealth());
      hunter.teleportTo(level, x, y - hunter.getEyeHeight(), z, Set.of(), yaw, pitch);
   }

   /** The land round the town as text: x z height water tree surface biome, every second column. The chunks are made many at a time. */
   private static final int X0 = -30330 >> 4, X1 = -29960 >> 4, Z0 = -3570 >> 4, Z1 = -2990 >> 4;
   private static boolean asked;

   private static boolean survey(ServerLevel level) {
      if (!asked) {
         asked = true;
         for (int cx = X0; cx <= X1; cx++) {
            for (int cz = Z0; cz <= Z1; cz++) {
               level.setChunkForced(cx, cz, true);
            }
         }
      }
      int there = 0;
      for (int cx = X0; cx <= X1; cx++) {
         for (int cz = Z0; cz <= Z1; cz++) {
            there += level.getChunkSource().getChunkNow(cx, cz) != null ? 1 : 0;
         }
      }
      if (there != chunks && there % 20 == 0) {
         Campaign.LOG.info("[town shots] {} of {} chunks", there, (X1 - X0 + 1) * (Z1 - Z0 + 1));
      }
      chunks = there;
      if (there < (X1 - X0 + 1) * (Z1 - Z0 + 1)) {
         return false;
      }
      StringBuilder out = new StringBuilder();
      for (int cx = X0; cx <= X1; cx++) {
         for (int cz = Z0; cz <= Z1; cz++) {
            for (int x = cx << 4; x < (cx << 4) + 16; x += 2) {
               for (int z = cz << 4; z < (cz << 4) + 16; z += 2) {
                  BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos(x, level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE, x, z) - 1, z);
                  int tree = 0, water = 0;
                  BlockState s = level.getBlockState(p);
                  while (p.getY() > 20 && (s.is(BlockTags.LEAVES) || s.is(BlockTags.LOGS) || !s.getFluidState().isEmpty() || !s.isCollisionShapeFullBlock(level, p))) {
                     if (s.is(BlockTags.LEAVES) || s.is(BlockTags.LOGS)) {
                        tree = Math.max(tree, p.getY());
                     }
                     if (!s.getFluidState().isEmpty()) {
                        water = Math.max(water, p.getY());
                     }
                     p.move(0, -1, 0);
                     s = level.getBlockState(p);
                  }
                  out.append(x).append(' ').append(z).append(' ').append(p.getY()).append(' ').append(water).append(' ').append(tree == 0 ? 0 : tree - p.getY()).append(' ')
                     .append(BuiltInRegistries.BLOCK.getKey(s.getBlock())).append(' ').append(level.getBiome(p).unwrapKey().map(k -> k.location().toString()).orElse("?")).append('\n');
               }
            }
         }
      }
      try {
         Files.writeString(level.getServer().getServerDirectory().resolve("town-survey.txt"), out);
      } catch (IOException e) {
         Campaign.LOG.warn("[town shots] survey", e);
      }
      return true;
   }

   private static void copy(Path from, Path to) throws IOException {
      clear(to);
      try (Stream<Path> walk = Files.walk(from)) {
         for (Path p : (Iterable<Path>) walk::iterator) {
            Path q = to.resolve(from.relativize(p).toString());
            if (Files.isDirectory(p)) {
               Files.createDirectories(q);
            } else if (!p.getFileName().toString().equals("session.lock")) {
               Files.copy(p, q, StandardCopyOption.REPLACE_EXISTING);
            }
         }
      }
   }

   private static void clear(Path saves) throws IOException {
      if (Files.exists(saves)) {
         try (Stream<Path> walk = Files.walk(saves)) {
            walk.sorted(Comparator.reverseOrder()).forEach(p -> p.toFile().delete());
         }
      }
   }

   private static void world(Minecraft mc) {
      Path saves = mc.gameDirectory.toPath().resolve("saves");
      boolean survey = WANTED.equals("town-survey");
      try {
         if (land() && !survey && Files.exists(saves.resolve(CLEAN).resolve("level.dat"))) {
            copy(saves.resolve(CLEAN), saves.resolve(WORLD));
            mc.createWorldOpenFlows().openWorld(WORLD, () -> mc.setScreen(new TitleScreen()));
            return;
         }
         if (survey && Files.exists(saves.resolve(CLEAN).resolve("level.dat"))) {
            mc.createWorldOpenFlows().openWorld(CLEAN, () -> mc.setScreen(new TitleScreen()));
            return;
         }
         clear(saves.resolve(WORLD));
      } catch (IOException e) {
         Campaign.LOG.warn("[town shots] the old world", e);
      }
      String name = survey ? CLEAN : WORLD;
      GameRules rules = new GameRules();
      rules.getRule(GameRules.RULE_DAYLIGHT).set(false, null);
      rules.getRule(GameRules.RULE_DOMOBSPAWNING).set(false, null);
      rules.getRule(GameRules.RULE_WEATHER_CYCLE).set(false, null);
      mc.createWorldOpenFlows().createFreshLevel(name, new LevelSettings(name, GameType.CREATIVE, false, Difficulty.PEACEFUL, true, rules, WorldDataConfiguration.DEFAULT), new WorldOptions(3220L, false, false),
         registries -> registries.lookupOrThrow(Registries.WORLD_PRESET).getOrThrow(land() ? WorldPresets.NORMAL : WorldPresets.FLAT).value().createWorldDimensions(), new TitleScreen());
   }
}
