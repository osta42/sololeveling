package com.huntercampaign.chapters;

import com.huntercampaign.Campaign;
import com.huntercampaign.people.Stance;
import com.huntercampaign.places.Spots;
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
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/** Pictures of the Casting Yard and its people: :campaign:runViewsClient -Pviews=chapter4, on the land of seed 3220 with -Pdir=land. */
@EventBusSubscriber(modid = Campaign.MODID, value = Dist.CLIENT)
public final class Chapter4Shots {
   private static final boolean ON = System.getProperty("huntercampaign.views", "").equals("chapter4");
   private static final int WAIT = 400, EACH = 80;

   /** x y z count from the middle of the yard. */
   private record View(String name, double x, double y, double z, float yaw, float pitch, int time, Consumer<ServerPlayer> first) {
   }

   private static final List<View> VIEWS = new ArrayList<>();
   private static int titled, t, stood;
   private static boolean begun, done, land;
   private static volatile boolean ready;

   private Chapter4Shots() {
   }

   private static void view(String name, double x, double y, double z, double yaw, double pitch, int time, Consumer<ServerPlayer> first) {
      VIEWS.add(new View(name, x, y, z, (float)yaw, (float)pitch, time, first));
   }

   private static void beside(ServerPlayer one, String spot, double x, double y, double z, float yaw, float pitch) {
      Vec3 at = Spots.get(one.serverLevel(), "yard." + spot).at();
      one.teleportTo(one.serverLevel(), at.x + x, at.y + y, at.z + z, Set.of(), yaw, pitch);
   }

   private static void cast(ServerPlayer one, int stage, int glow, int runs) {
      Chapter4Yard.stage(one.serverLevel(), stage, glow, runs);
   }

   private static Chapter4Greer greer(ServerPlayer one, double u, double h, double v, double yaw, Stance stance, boolean spent, boolean hatless) {
      Vec3 at = Vec3.atBottomCenterOf(Chapter4Yard.zero(one.serverLevel())).add(u, h, v);
      Chapter4Greer greer = Chapter4Greer.need(one, new Spots.Spot(at, (float)yaw));
      greer.told();
      greer.moveTo(at.x, at.y, at.z, (float)yaw, 0.0F);
      greer.setYBodyRot((float)yaw);
      greer.setYHeadRot((float)yaw);
      greer.pose(stance, spent, hatless);
      return greer;
   }

   private static void views() {
      view("1-west", -98, 34, 20, -100, 17, 12600, one -> Chapter4Crew.fill(one.serverLevel()));
      view("2-rim", -60, 15, 8, -98, 10, 13200, null);
      view("3-night", 62, 44, 66, 137, 26, 18000, null);
      view("4-above", 0, 72, 1, 180, 88, 6000, null);
      view("5-cradle", -24, 4, 12, -117, -14, 13000, null);
      view("6-fires", 12, 4, -14, 160, -4, 13500, null);
      view("7-table", -42, 3, 14, -60, 8, 13300, one -> Chapter4Crew.go(one, Chapter4Crew.Do.TABLE));
      view("8-heap", -24, 4, -4, 125, 8, 12000, null);
      view("9-house", -20, 9, -22, 145, 0, 14500, null);
      view("10-cold", 61, -1, -7, -112, 8, 18000, one -> {
         Chapter4Slagback beast = Chapter4Slag.make(Chapter4.SLAGBACK.get(), one, Spots.get(one.serverLevel(), "yard.cold.beast").at(), "shot", 58, true);
         beast.setNoAi(true);
         beast.pose(Chapter4Slag.WALK);
         beast.setYRot(75.0F);
         beast.setYBodyRot(75.0F);
         beast.setYHeadRot(75.0F);
      });
      view("11-moulds", 52, 2.5, 4, -35, 18, 18000, null);
      view("12-road", 0, 0, 0, 0, 0, 11000, one -> beside(one, "way.start", -8, 6, -3, -80, 14));
      view("22-climb", 0, 0, 0, 0, 0, 11000, one -> beside(one, "way.end", -14, 16, -10, -75, 4));
      view("13-clinkers", -18, 1.9, 5, -165, 14, 12800, one -> {
         Chapter4Slag.clear(one, "");
         for (int i = 0; i < 3; i++) {
            Chapter4Clinker c = Chapter4Slag.make(Chapter4.CLINKER.get(), one, Vec3.atBottomCenterOf(Chapter4Yard.zero(one.serverLevel())).add(-20 + i * 2.6, 1, 0.4), "shot", 45, false);
            c.setNoAi(true);
            c.pose(new int[] {Chapter4Slag.WALK, Chapter4Slag.GLOW, Chapter4Slag.SOFT}[i]);
            float yaw = new float[] {-20, 10, 35}[i];
            c.setYRot(yaw);
            c.setYBodyRot(yaw);
            c.setYHeadRot(yaw);
         }
      });
      view("14-greer", -19.4, 2.0, 1.6, -125, 2, 1500, one -> {
         Chapter4Slag.clear(one, "");
         greer(one, -16.5, 1, -0.3, 55, Stance.READY, false, false);
      });
      view("15-greer-lunge", -19.4, 2.0, 2.4, -135, 4, 1500, one -> greer(one, -16.5, 1, -0.3, 80, Stance.WIND, false, true));
      view("16-duel", -24, 3.4, 5, -118, 10, 2500, one -> {
         cast(one, Chapter4Works.OPEN, 0, 0);
         Chapter4Crew.go(one, Chapter4Crew.Do.ROUND);
         greer(one, -14.5, 1, 0, 75, Stance.READY, false, true);
      });
      view("17-pour", -24, 6, 16, -125, 4, 18000, one -> {
         Chapter4Greer.away(one);
         cast(one, Chapter4Works.BARE, 4, 15);
      });
      view("18-pour-high", -22, 34, 36, -140, 36, 18000, null);
      view("19-open", -28, 5, 10, -108, -6, 1500, one -> cast(one, Chapter4Works.OPEN, 0, 0));
      view("20-broken", -24, 6, 12, -115, 2, 2500, one -> {
         cast(one, Chapter4Works.BROKEN, 0, 0);
         Chapter4Crew.go(one, Chapter4Crew.Do.HUSHED);
      });
      view("21-silent", -24, 6, 12, -115, 0, 2500, one -> cast(one, Chapter4Works.SILENT, 0, 0));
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
               views();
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

   private static void run(Minecraft mc) {
      var server = mc.getSingleplayerServer();
      ServerLevel level = server.overworld();
      mc.mouseHandler.releaseMouse();
      BlockPos middle = land ? Chapter4Yard.LAND : new BlockPos(800, 0, 800);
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
            for (int x = -14; x <= 8; x++) {
               for (int z = -8; z <= 8; z++) {
                  level.getChunk(c.x + x, c.z + z);
               }
            }
            Campaign.LOG.info("[chapter4 shots] the land is there after {} s", (System.currentTimeMillis() - start) / 1000);
            Chapter4Yard.build(level, land ? middle : middle.atY(-46), !land);
            look(level);
            ready = true;
         });
         t = 1;
      }
      if (!ready) {
         return;
      }
      t++;
      int i = (t - WAIT) / EACH, phase = (t - WAIT) % EACH;
      if (t < WAIT) {
         return;
      }
      if (i >= VIEWS.size()) {
         done = true;
         Campaign.LOG.info("[chapter4 shots] done");
         mc.stop();
         return;
      }
      View view = VIEWS.get(i);
      if (phase == 0) {
         server.execute(() -> {
            BlockPos zero = Chapter4Yard.zero(level);
            ServerPlayer one = server.getPlayerList().getPlayers().getFirst();
            level.setDayTime(view.time);
            one.teleportTo(level, zero.getX() + 0.5 + view.x, zero.getY() + view.y - 0.62, zero.getZ() + 0.5 + view.z, Set.of(), view.yaw, view.pitch);
            try {
               if (Chapter4Crew.all().isEmpty()) {
                  Chapter4Crew.fill(level);
               }
               if (view.first != null) {
                  view.first.accept(one);
               }
            } catch (RuntimeException e) {
               Campaign.LOG.error("[chapter4 shots] {} broke", view.name, e);
            }
         });
      }
      if (phase == 75) {
         String name = "chapter4-" + (land ? "land-" : "flat-") + view.name + ".png";
         Screenshot.grab(mc.gameDirectory, name, mc.getMainRenderTarget(), said -> Campaign.LOG.info("[chapter4 shots] {}", name));
      }
   }

   private static void look(ServerLevel level) {
      BlockPos zero = Chapter4Yard.zero(level);
      StringBuilder road = new StringBuilder();
      for (int u = -190; u <= -40; u += 6) {
         road.append(u).append(':').append(Chapter4Kit.ground(level, zero.getX() + u, zero.getZ() + Chapter4Shape.road(Math.max(u, -88))) - zero.getY()).append(' ');
      }
      Campaign.LOG.info("[chapter4 shots] the road: {}", road);
      try {
         Class<?> type = Class.forName("com.huntercampaign.scenes.ScenesFeet");
         var make = type.getDeclaredConstructor(ServerLevel.class);
         make.setAccessible(true);
         var wayOf = type.getDeclaredMethod("way", Vec3.class, Vec3.class, double.class, Vec3.class, double.class);
         wayOf.setAccessible(true);
         String[] stops = {"way.start", "way.cut", "way.end", "gate", "rim", "floor", "house.door", "tips", "cold.in", "cold.middle", "crane.rope"};
         for (int i = 1; i < stops.length; i++) {
            List<?> way = (List<?>)wayOf.invoke(make.newInstance(level), Spots.get(level, "yard." + stops[i - 1]).at(), Spots.get(level, "yard." + stops[i]).at(), 2.0, null, 0.0);
            Campaign.LOG.info("[chapter4 shots] on foot from {} to {}: {}", stops[i - 1], stops[i], way == null ? "NO WAY" : way.size() + " steps");
         }
      } catch (ReflectiveOperationException e) {
         Campaign.LOG.error("[chapter4 shots] no feet", e);
      }
      for (int[] at : new int[][] {{-16, 0}, {0, 1}, {-34, 2}}) {
         StringBuilder out = new StringBuilder();
         for (int h = 1; zero.getY() + h < 319; h++) {
            BlockPos p = zero.offset(at[0], h, at[1]);
            if (!level.getBlockState(p).isAir()) {
               out.append(h).append(' ').append(level.getBlockState(p)).append("; ");
            }
         }
         Campaign.LOG.info("[chapter4 shots] over {} {}: {}", at[0], at[1], out);
      }
   }

   private static void open(Minecraft mc) throws IOException {
      land = mc.gameDirectory.toPath().toAbsolutePath().normalize().getFileName().toString().equals("land");
      Path world = mc.gameDirectory.toPath().resolve("saves").resolve("chapter4-shots");
      if (land && Files.exists(world.resolve("level.dat"))) { // the land takes five minutes to make: once is enough
         mc.createWorldOpenFlows().openWorld("chapter4-shots", () -> mc.setScreen(new TitleScreen()));
         return;
      }
      wipe(world);
      GameRules rules = new GameRules();
      rules.getRule(GameRules.RULE_DAYLIGHT).set(false, null);
      rules.getRule(GameRules.RULE_DOMOBSPAWNING).set(false, null);
      mc.createWorldOpenFlows().createFreshLevel("chapter4-shots", new LevelSettings("chapter4-shots", GameType.CREATIVE, false, Difficulty.EASY, true, rules, WorldDataConfiguration.DEFAULT), new WorldOptions(land ? 3220L : 1L, land, false),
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
