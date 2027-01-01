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
   private static volatile boolean ready, up, busy;
   private static int walkShot, walkTick;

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
      view("-", -42, 4, 14, -60, 8, 13300, one -> Chapter4Crew.go(one, Chapter4Crew.Do.TABLE));
      for (int i = 0; i < 4; i++) {
         view("-", -42, 4, 14, -60, 8, 13300, null);
      }
      view("7-table", -41.5, 3.4, 13.5, -52, 14, 13300, one -> greer(one, -22.5, 0.5, 20, 90, Stance.STAND, false, false));
      view("35-supper", -27, 2.9, 24.5, 128, 14, 13600, null);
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
      view("23-tents", -33, 4.5, 22, -35, 12, 11500, one -> Chapter4Crew.go(one, Chapter4Crew.Do.WORK));
      view("24-bell", -36, 3.5, 12, 50, 6, 11500, null);
      view("25-hut", -38, 3.0, 1, 125, 4, 11500, null);
      view("26-awning", -24, 3.6, -3, 135, 6, 11500, null);
      view("27-sail", -18, 3.2, 17, -25, 6, 11500, null);
      view("28-inside", -20, 1.9, 37, 180, 8, 12500, null);
      view("29-look", 0, 0, 0, 0, 0, 12600, one -> beside(one, "look", -0.5, 0.05, 0, -82, 14));
      view("30-stage", 0, 0, 0, 0, 0, 11500, one -> beside(one, "look", -12, 1, 14, -130, 4));
      if (land) {
         view("31-bend1", 0, 0, 0, 0, 0, 11000, one -> bend(one, 1, 9));
         view("32-bend2", 0, 0, 0, 0, 0, 11000, one -> bend(one, 2, 9));
         view("33-slope", 0, 0, 0, 0, 0, 11000, one -> beside(one, "way.end", -22, 26, 0, -88, 12));
         view("34-cart", 0, 0, 0, 0, 0, 11000, one -> {
            Spots.Spot at = Spots.get(one.serverLevel(), "yard.cart");
            if (at != null) {
               double out = at.yaw() < 0.0F ? 1 : -1;
               one.teleportTo(one.serverLevel(), at.at().x - out * 3.5, at.at().y + 2.0, at.at().z + 4, Set.of(), (float)(at.yaw() - out * 42), 18);
            }
         });
      }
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
      view("36-night", -3, 3.4, -11, -12, 10, 18000, one -> {
         cast(one, Chapter4Works.BARE, 3, 7);
         Chapter4Slag.clear(one, "");
         double[][] at = {{-6, -4.5, 150}, {-1, -4, 200}, {1.5, -7, 120}, {-9, -8, -100}};
         for (int i = 0; i < at.length; i++) {
            Chapter4Clinker c = Chapter4Slag.make(Chapter4.CLINKER.get(), one, Vec3.atBottomCenterOf(Chapter4Yard.zero(one.serverLevel())).add(at[i][0], 1, at[i][1]), "shot", 54, false);
            c.setNoAi(true);
            c.pose(new int[] {Chapter4Slag.GLOW, Chapter4Slag.WALK, Chapter4Slag.SOFT, Chapter4Slag.WALK}[i]);
            c.setYRot((float)at[i][2]);
            c.setYBodyRot((float)at[i][2]);
            c.setYHeadRot((float)at[i][2]);
         }
         greer(one, -4, 1, -6.5, -25, Stance.LUNGE, false, true);
      });
      view("37-night-high", -22, 9, -14, -65, 22, 18000, null);
      view("17-pour", -24, 6, 16, -125, 4, 18000, one -> {
         Chapter4Slag.clear(one, "");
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
      if (!land) {
         home();
      }
   }

   private static void bend(ServerPlayer one, int i, double far) {
      Spots.Spot at = Spots.get(one.serverLevel(), "yard.bend." + i);
      if (at != null) {
         double out = at.yaw() == 0.0F ? 1 : -1;
         one.teleportTo(one.serverLevel(), at.at().x - 2, at.at().y + 2.6, at.at().z - out * 5, Set.of(), (float)(at.yaw() - out * 12), 10);
      }
   }

   /** The homecoming: the town stands on a field of its own, as TownShots has it. */
   private static void home() {
      view("-", 0, 40, 0, 0, 60, 12300, one -> {
         Chapter4Greer.away(one);
         com.huntercampaign.places.Town.origin = new BlockPos(3000, 0, 3000);
         com.huntercampaign.places.Places.ALL.get("town").build(one.serverLevel());
         com.huntercampaign.places.Places.ALL.get("road").build(one.serverLevel());
         com.huntercampaign.Story.of(one).set("c4.trophy", "");
         com.huntercampaign.Story.of(one).set("c4.end", "broken");
         com.huntercampaign.Steps.jump(one, "c4_home");
      });
      waits("road.hill", 0.1, 4);
      view("38-hill", 0, 0, 0, 0, 0, 12300, one -> from(one, "road.hill", 0.1));
      waits("town.smithy", 6.0, 4);
      view("39-smithy", 0, 0, 0, 0, 0, 12900, one -> from(one, "town.smithy", 3.0));
      view("40-trophy", 0, 0, 0, 0, 0, 12900, one -> {
         String[] p = com.huntercampaign.Story.of(one).get("c4.trophy").split(",");
         if (p.length == 3) {
            one.teleportTo(one.serverLevel(), Integer.parseInt(p[0]) + 4, Integer.parseInt(p[1]) + 1.4, Integer.parseInt(p[2]) + 4, Set.of(), 135, 24);
         }
      });
      waits("town.smithy", 5.0, 3);
      waits("town.bellpost", 4.5, 2);
      view("42-osbert", 0, 0, 0, 0, 0, 13100, one -> from(one, "town.bellpost",  3.0));
      waits("town.square", 5.0, 3);
      view("41-square", 0, 0, 0, 0, 0, 13700, one -> from(one, "town.square", 4.0));
   }

   private static void waits(String spot, double far, int times) {
      for (int i = 0; i < times; i++) {
         view("-", 0, 0, 0, 0, 0, 12500, one -> from(one, spot, far));
      }
   }

   /** From so far before who stands at this place, looking at them; from nought: as they look themselves. */
   private static void from(ServerPlayer one, String spot, double far) {
      Spots.Spot at = Spots.get(one.serverLevel(), spot);
      Vec3 to = at.at().add(Vec3.directionFromRotation(0.0F, at.yaw()).scale(far));
      one.teleportTo(one.serverLevel(), to.x, to.y + 0.3, to.z, Set.of(), far < 1.0 ? at.yaw() : at.yaw() + 180.0F, 4.0F);
   }

   // ---------------------------------------------------------------- the walk up, on the real land

   private static int walked, late;
   private static double most, mean;
   private static List<Vec3> road;
   private static double gone;

   /** The hunter of this run is carried, so the real steps are measured: nobody can jump more than a block and a quarter. */
   private static void steps(ServerLevel level) {
      double before = Double.NaN, worst = 0;
      for (int i = 0; i + 1 < road.size(); i++) {
         for (int k = 0; k < 10; k++) {
            Vec3 p = road.get(i).lerp(road.get(i + 1), k / 10.0);
            double top = level.clip(new net.minecraft.world.level.ClipContext(p.add(0, 2.4, 0), p.add(0, -4, 0), net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, net.minecraft.world.phys.shapes.CollisionContext.empty())).getLocation().y;
            if (top - before > 0.6) {
               Campaign.LOG.info("[chapter4 shots] a high step: {} up at step {}, {}", top - before, i, p);
            }
            worst = Double.isNaN(before) ? 0 : Math.max(worst, top - before);
            before = top;
         }
      }
      Campaign.LOG.info("[chapter4 shots] the highest step of the road is {}", worst);
   }

   /** The third scene is begun at the cutting, and the hunter runs up the road as fast as legs go: where is she meanwhile? */
   private static boolean walk(ServerLevel level, ServerPlayer one) {
      if (walked++ == 0) {
         one.getAbilities().flying = false;
         one.onUpdateAbilities();
         level.setDayTime(11500L);
         road = Chapter4Road.up(level);
         steps(level);
         Vec3 at = Spots.get(level, "yard.way.end").at();
         one.teleportTo(level, at.x, at.y, at.z, Set.of(), -90, 0);
         Chapter4Greer.away(one);
         Chapter4Body.setDown = 0;
         com.huntercampaign.Steps.jump(one, "c4_clinkers"); // a world used again stands in the third scene already
         return false;
      }
      if (walked == 6) {
         Chapter4Slag.clear(one, "");
         Chapter4Greer.away(one);
         com.huntercampaign.Steps.jump(one, "c4_yard");
      }
      Chapter4Greer she = Chapter4Greer.of(one);
      if (walked == 7 && she != null) {
         Campaign.LOG.info("[chapter4 shots] walk begins: greer {} from the hunter", (int)she.distanceTo(one));
      }
      if (walked < 60 || she == null) {
         return walked > 400;
      }
      gone += walked < 260 || walked > 520 ? 0.28 : 0.215; // runs, walks for a while, runs again
      int i = Math.min((int)gone, road.size() - 1);
      Vec3 p = road.get(i), q = road.get(Math.min(i + 1, road.size() - 1)), here = p.add(q.subtract(p).scale(gone - (int)gone > 1 ? 1 : gone % 1.0));
      Vec3 to = she.position().subtract(here);
      one.connection.teleport(here.x, here.y + 0.02, here.z, (float)Math.toDegrees(Math.atan2(to.z, to.x)) - 90.0F, 6.0F);
      double far = she.distanceTo(one);
      most = Math.max(most, far);
      mean += far;
      late += i < road.size() - 1 && she.position().distanceTo(road.getLast()) > here.distanceTo(road.getLast()) + 1.5 ? 1 : 0;
      if (walked % 20 == 0) {
         Campaign.LOG.info("[chapter4 shots] walk {}: hunter at step {} of {}, greer {} away, {} to go, set down {}; {}", walked, i, road.size(), (int)far, (int)she.position().distanceTo(road.getLast()), Chapter4Body.setDown, she.where());
      }
      if (gone > road.size() + 12 && she.there() || walked > 2400) {
         Campaign.LOG.info("[chapter4 shots] the walk is over after {} ticks: {} away at most, {} on the middle, behind the hunter for {} ticks, set down {} times, helped {} times, she stands {} from the stage", walked, (int)most, Math.round(mean / walked * 10) / 10.0, late, Chapter4Body.setDown, Chapter4Body.nudged, Math.round(she.position().distanceTo(road.getLast()) * 10) / 10.0);
         return true;
      }
      return false;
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
               land = mc.gameDirectory.toPath().toAbsolutePath().normalize().getFileName().toString().equals("land");
               views();
               if (Files.exists(mc.gameDirectory.toPath().resolve("only-walk"))) {
                  VIEWS.clear();
               }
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
      if (busy && (t - WAIT) / EACH < VIEWS.size()) { // the server is still at the last picture: building a town takes a while
         return;
      }
      t++;
      int i = (t - WAIT) / EACH, phase = (t - WAIT) % EACH;
      if (t < WAIT) {
         return;
      }
      if (i >= VIEWS.size() && land && !up) {
         if (!busy) {
            busy = true;
            server.execute(() -> {
               if (server.getTickCount() != walkTick) {
                  walkTick = server.getTickCount();
                  up = up || walk(level, server.getPlayerList().getPlayers().getFirst());
               }
               busy = false;
            });
         }
         if (t % 100 == 0) {
            String name = "chapter4-land-walk-" + walkShot++ + ".png";
            Screenshot.grab(mc.gameDirectory, name, mc.getMainRenderTarget(), said -> Campaign.LOG.info("[chapter4 shots] {}", name));
         }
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
         busy = true;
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
            busy = false;
         });
      }
      if (phase == 75 && !view.name.equals("-")) {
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
