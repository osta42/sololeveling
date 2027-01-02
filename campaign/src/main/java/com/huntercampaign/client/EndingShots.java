package com.huntercampaign.client;

import com.huntercampaign.Campaign;
import com.huntercampaign.Talk;
import com.huntercampaign.chapters.EndingView;
import java.nio.file.Files;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.BackupConfirmScreen;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/**
 * Chapters 6 to 8 at their real places on seed 3220: :campaign:runViewsClient -Pviews=ending -Pdir=land.
 * Pictures ending-*.png; what stands badly is in the log as "[ending land] FAIL".
 */
final class EndingShots {
   /** At a spot, so far ahead and to its right and up; looks at another place by a spot; step and mark to play first; what is won. */
   private record Shot(String name, String spot, double ahead, double side, double up, String to, double toAhead, double toSide, double toUp, String step, String mark, String won, int ticks) {
   }

   private static final double STAYS = -99;
   private static final List<Shot> SHOTS = java.util.stream.Stream.of(
      new Shot("01-wall", "ash.wall", -40, 0, 103, "ash.wall", 20, 0, 8, "", "", "", 80),
      new Shot("01b-wall", "ash.wall", 0, 0, 101, "ash.wall", 30, 0, 6, "", "", "", 60),
      new Shot("02-edge", "ash.edge", -3, 2, 0, "ash.edge", 20, 0, 0, "c6_inn", "", "", 60),
      new Shot("02b-edge", "ash.edge", -6, -7, 101, "ash.edge", 12, 3, 0, "", "", "", 40),
      new Shot("02c-edge", "ash.edge", -24, 0, 112, "ash.edge", -4, 0, 0, "", "", "", 40),
      new Shot("03-inn", "ash.inn", -10, 0, 0, "ash.inn", 6, 0, 0, "", "", "", 40),
      new Shot("03b-court", "ash.inn", 0, 0, 0.5, "ash.inn", 4, 7, 0, "", "", "", 40),
      new Shot("04-fire", "ash.fire", -1, -2, 0, "ash.fire", 1, 1, 0, "c6_night", "", "", 160),
      new Shot("05-street", "ash.street", -6, 0, 0, "ash.street", 10, 0, 0, "c6_town", "", "", 60),
      new Shot("06-tents", "ash.tents", 0, 0, 0, "ash.tents", 4, 0, 0, "", "", "", 40),
      new Shot("06b-tents", "ash.tents", 8, 7, 0, "ash.tents", -1, -6, 0, "", "", "", 40),
      new Shot("06c-tents", "ash.tents", 9, -4, 0, "ash.tents", 0, -1, 0, "", "", "", 40),
      new Shot("06d-inside", "ash.tents", -3, -1, 100.1, "ash.tents", -7, -1, 0, "", "", "", 40),
      new Shot("06e-inside", "ash.tents", -3, -1, 100.1, "ash.tents", -3, -5, 0, "", "", "", 40),
      new Shot("06f-inside", "ash.tents", 4, -8, 100.1, "ash.tents", 0, -8, 0, "", "", "", 40),
      new Shot("06g-inside", "ash.tents", 4, -8, 100.1, "ash.tents", 4, -4, 0, "", "", "", 40),
      new Shot("07-crooked", "ash.crooked", -4, 0, 0, "ash.crooked", 6, 0, 0, "", "", "", 40),
      new Shot("08-shoal", "ash.shoal", -3, 0, 0, "ash.ray", 0, 0, 0, "c6_ray", "", "", 80),
      new Shot("08a-far", "ash.shoal", -75, 10, 102, "ash.ray", 0, 0, 6, "", "", "", 200),
      new Shot("08b-lines", "ash.shoal", -18, -6, 101, "ash.shoal", 2, -18, 4, "", "", "", 60),
      new Shot("08c-pool", "ash.shoal", 46, 3, 101, "ash.shoal", 104, 0, 10, "", "", "", 60),
      new Shot("08d-frame", "ash.shoal", 84, 9, 101, "ash.shoal", 104, 0, 13, "", "", "", 60),
      new Shot("08e-bones", "ash.shoal", 50, -62, 103, "ash.shoal", 68, -50, 1, "", "", "", 60),
      new Shot("08f-above", "ash.shoal", -30, 0, 140, "ash.shoal", 60, 0, 0, "", "", "", 60),
      new Shot("08g-west", "ash.shoal", 30, 150, 104, "ash.ray", 0, 0, 8, "", "", "", 200),
      new Shot("09-foot", "ash.foot", 0, 0, 0, "ash.foot", -3, 0.6, 0, "c6_foot", "", "vael", 120),
      new Shot("09b-foot", "ash.foot", 4, 3, 105, "ash.foot", -6, -1, 0, "", "", "", 400),
      new Shot("10-pass", "vale.mouth", -3, 0, 0, "vale.mouth", 6, 0, 0, "c7_pass", "", "", 140),
      new Shot("10b-smithy", "vale.mouth", 2.5, 5.5, 0, "vale.mouth", 1, 9, 0.3, "", "", "", 60),
      new Shot("10c-pass", "vale.mouth", -8, 0, 109, "vale.mouth", 6, 0, 0, "", "", "", 40),
      new Shot("10d-pass", "vale.mouth", 2, 0, 101, "vale.mouth", 16, 0, 1, "", "", "", 40),
      new Shot("11-westgate", "vale.gate", -30, 0, 3, "vale.gate", 10, 0, 0, "c7_west", "", "", 60),
      new Shot("12-front", "keep.front", -6, 0, 0, "keep.front", 4, 0, 0, "c7_bridge", "", "", 120),
      new Shot("13-warden", "keep.warden", -6, 0, 0, "keep.warden", 20, 0, 0, "", "", "", 40),
      new Shot("14-court", "keep.court", -4, 0, 0, "keep.door", 0, 0, 0, "c7_doors", "", "boss.0", 120),
      new Shot("15-door", "keep.door", 6, 0, 0, "keep.door", 0, 0, 0, "", "", "", 40),
      new Shot("16-hall", "keep.hall", -6, 0, 0, "keep.stone", 0, 0, 0, "", "", "", 40),
      new Shot("17-chapel", "keep.chapel", -5, 0, 0, "keep.chapel", 4, 0, 0, "c7_up", "", "boss.1 boss.2", 120),
      new Shot("18-upper", "keep.upper", -4, 0, 0, "keep.upper", 6, 0, 0, "", "", "", 40),
      new Shot("19-throne", "keep.throne", -4, 0, 0, "keep.steps", 0, 0, 0, "", "", "", 40),
      new Shot("20-greer", "keep.throne", 0, 0, 0, "keep.steps", 0, 2, 0, "c7_throne", "greer", "boss.3 boss.4 boss.5", 150),
      new Shot("21-who", "keep.stone", 2, 0, 0, "keep.hall", 2, 0, 0, "c7_who", "", "", 120),
      new Shot("22-lift", "lift.hall", -4, 0, 0, "lift.wait", 0, 0, 0, "c8_down", "", "", 160),
      new Shot("23-wait", "lift.hall", 1, 1.2, 0.4, "lift.wait", 1, 0.8, -1, "c8_5", "", "floor.1", 80),
      new Shot("23b-wait", "lift.hall", 1, 1.2, 0.4, "lift.wait", 1, 0.8, -1, "c8_10", "", "floor.5", 80),
      new Shot("23c-wait", "lift.hall", 1, 1.2, 0.4, "lift.wait", 1, 0.8, -1, "c8_15", "", "floor.10 floor.12", 80),
      new Shot("23d-wait", "lift.hall", 1, 1.2, 0.4, "lift.wait", 1, 0.8, -1, "c8_19", "", "floor.15 floor.18", 80),
      new Shot("24-out", "keep.front", -3, 0, 0, "keep.front", 6, 1, 0, "c8_up", "outside", "floor.5 floor.10 floor.12 floor.15 floor.18 floor.19 floor.20", 160),
      // from above, to see how a place lies: only when asked for
      new Shot("x04-fire", "ash.fire", -6, 0, 7, "ash.fire", 0, 0, -1, "", "", "", 20),
      new Shot("x09-foot", "ash.foot", -18, 0, 16, "ash.foot", 4, 0, 0, "", "", "", 20),
      new Shot("x10-pass", "vale.mouth", -16, 0, 14, "vale.mouth", 2, 0, 0, "", "", "", 20),
      new Shot("x06-tents", "ash.tents", -16, 0, 14, "ash.tents", 2, 0, 0, "", "", "", 20),
      new Shot("x12-front", "keep.front", -18, 0, 16, "keep.front", 4, 0, 0, "", "", "", 20)).filter(one -> one.name.matches(System.getenv().getOrDefault("ENDING_SHOTS", "\\d.*"))).toList();
   /** The last evening in Threescore itself: -Pviews=endinghome -Pdir=land, in the world saves/ending-home, where the land is made already. */
   private static final boolean HOME = System.getProperty("huntercampaign.views", "").equals("endinghome");
   private static final List<Shot> EVENING = java.util.stream.Stream.of(
      new Shot("30-hill", "road.hill", 0, 0, 0, "town.square", 0, 0, 2, "c8_home", "the hill", "", 60),
      new Shot("30b-hill", "road.hill", -5, -3, 1.5, "town.square", 0, 0, 2, "", "", "", 60),
      new Shot("31-bell", "town.bellpost", -1.5, 0, 0, "town.bellpost", 2, -0.5, 1, "c8_ring", "", "", 120),
      new Shot("31b-bell", "town.bellpost", -4.5, -5, 0, "town.bellpost", 1, 0, 0.8, "", "", "", 60),
      // from the hunter's own seat: height STAYS
      new Shot("32-table", "town.table.1", 0, 0, 0, "town.table.8", -0.5, 1, 0, "c8_ring", "supper", "", 300),
      new Shot("32b-along", "town.table.1", 0, 0, STAYS, "town.table.12", -1, 0, 0, "", "", "", 40),
      new Shot("35-mother", "town.table.1", 0, 0, STAYS, "town.table.9", 0, 0, 0.4, "", "", "", 1),
      new Shot("33-seats", "town.table.1", -3, 3.5, 0, "town.table.5", 1, 0, 0, "", "", "", 60),
      new Shot("33b-high", "town.table.1", -5, 4, 4, "town.table.4", 1, 0, 0, "", "", "", 60),
      new Shot("34-late", "town.table.14", -4, 2, 0, "town.table.4", 1, 0, 0, "", "", "", 1500),
      new Shot("36-night", "town.table.14", -6, -2, 4, "town.table.4", 1, 0, 0, "", "", "", 60),
      // the hunter leaves the table, and comes back to it
      new Shot("37-away", "road.hill", 0, 0, 0, "town.square", 0, 0, 2, "", "", "", 100),
      new Shot("38-over", "town.table.14", -4, 2, 0, "town.table.4", 1, 0, 0, "", "", "", 60),
      new Shot("39-over", "town.table.1", -5, 4, 4, "town.table.4", 1, 0, 0, "", "", "", 200)).filter(one -> one.name.matches(System.getenv().getOrDefault("ENDING_SHOTS", ".*"))).toList();
   private int titled, stood, at, t, answered, in, waited, unseen;
   private net.minecraft.client.gui.screens.Screen screen;
   private static volatile int asked, answeredBy;
   private static volatile boolean there;
   private boolean begun, done;

   @SubscribeEvent
   public void onTick(ClientTickEvent.Post event) {
      Minecraft mc = Minecraft.getInstance();
      if (this.done) {
         return;
      }
      if (!this.begun) {
         if (mc.getOverlay() == null && mc.level == null && ++this.titled == 60) {
            this.begun = true;
            mc.options.pauseOnLostFocus = false;
            mc.options.renderDistance().set(Integer.parseInt(System.getenv().getOrDefault("ENDING_FAR", HOME ? "16" : "10")));
            mc.getWindow().setWindowed(1600, 900);
            world(mc);
         }
         return;
      }
      if (mc.level == null || mc.player == null || mc.getSingleplayerServer() == null) {
         if (mc.screen != null && ++this.stood % 60 == 0) {
            int skip = mc.screen instanceof BackupConfirmScreen ? 1 : mc.screen instanceof ConfirmScreen ? 0 : -1;
            if (skip >= 0) {
               ((Button)mc.screen.children().stream().filter(c -> c instanceof Button).skip(skip).findFirst().orElseThrow()).onPress();
            }
         }
         return;
      }
      var server = mc.getSingleplayerServer();
      mc.mouseHandler.releaseMouse();
      if (++this.in == 40) {
         server.execute(() -> {
            ServerPlayer hunter = server.getPlayerList().getPlayers().getFirst();
            hunter.getAbilities().invulnerable = true;
            hunter.getAbilities().mayfly = true;
            hunter.getAbilities().flying = true;
            hunter.onUpdateAbilities();
            hunter.getInventory().clearContent();
            server.overworld().setDayTime(6000L);
            server.overworld().setWeatherParameters(100000, 0, false, false);
            server.getGameRules().getRule(GameRules.RULE_DAYLIGHT).set(false, server);
            server.getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING).set(false, server);
            if (HOME) {
               com.huntercampaign.places.Places.ALL.get("town").build(server.overworld());
               com.huntercampaign.places.Places.ALL.get("road").build(server.overworld());
               com.huntercampaign.places.Town.stage(server.overworld(), 0);
            }
            Map<String, String> words = new java.util.HashMap<>(Map.of("ruddock.end", "work", "foes.cold", "friend", "c2.wat", "town", "c3.phial", "greer", "c4.end", "broken", "ivo.end", "leads", "c7.with", "marrit", "e.cistern", "yes"));
            for (String one : System.getenv().getOrDefault("ENDING_WORDS", "").split(",")) { // other choices: a=b,c=d
               if (one.contains("=")) {
                  words.put(one.split("=")[0], one.split("=")[1]);
               }
            }
            EndingView.begin(hunter, words);
         });
      }
      if (this.in < 80) {
         return;
      }
      if (this.at >= shots().size()) {
         this.done = true;
         server.execute(() -> {
            if (!HOME) {
               EndingView.listens(server.getPlayerList().getPlayers().getFirst());
            }
            Campaign.LOG.info("[ending land] done");
            mc.execute(mc::stop);
         });
         return;
      }
      Shot shot = shots().get(this.at);
      int play = 200, grab = play + 40 + shot.ticks;
      // the land is made slowly: nothing goes on while the server is behind, nor before the ground is there
      if (asked - answeredBy > 3) {
         return;
      }
      asked++;
      server.execute(() -> {
         there = EndingView.there(server.getPlayerList().getPlayers().getFirst(), shot.spot);
         answeredBy++;
      });
      if (this.t == 100 && !there && ++this.waited < 6000) {
         return;
      }
      this.waited = 0;
      this.t++;
      // there at once, and again when the land has come; then the scene; then there once more
      if (shot.up != STAYS && (this.t == 1 || this.t == 120 || this.t == 190 || this.t == play + 30)) {
         server.execute(() -> {
            if (shot.name.matches(".*(06|09|x).*")) {
               server.overworld().setDayTime(shot.name.contains("09") ? 12500L : 8000L);
            }
            ServerPlayer hunter = server.getPlayerList().getPlayers().getFirst();
            if (!EndingView.go(hunter, shot.spot, shot.ahead, shot.side, shot.up)) {
               Campaign.LOG.info("[ending land] FAIL no spot {}", shot.spot);
            }
         });
      } else if (this.t == play) {
         server.execute(() -> {
            EndingView.won(List.of(shot.won.split(" ")));
            if (!shot.step.isEmpty()) {
               EndingView.play(server.getPlayerList().getPlayers().getFirst(), shot.step, shot.mark);
            }
         });
      }
      if (this.t > play + 30 && this.t % 3 == 0) {
         server.execute(() -> {
            Vec3 to = EndingView.look(server.getPlayerList().getPlayers().getFirst(), shot.to, shot.toAhead, shot.toSide);
            if (to != null) {
               mc.execute(() -> look(mc, to.add(0.0, 1.2 + shot.toUp, 0.0)));
            }
         });
      }
      if (mc.screen instanceof TalkScreen && this.t < grab - 50 && ++this.answered % 30 == 0) {
         server.execute(() -> {
            ServerPlayer hunter = server.getPlayerList().getPlayers().getFirst();
            Talk.pick(hunter, Talk.serial(hunter), 0);
         });
      }
      if (this.t == grab && !mc.levelRenderer.hasRenderedAllSections() && ++this.unseen < 900) {
         this.t--;
         return;
      }
      if (this.t == grab) {
         this.unseen = 0;
         String name = "ending-" + shot.name + ".png";
         Screenshot.grab(mc.gameDirectory, name, mc.getMainRenderTarget(), said -> Campaign.LOG.info("[ending land] {}", name));
         server.execute(() -> EndingView.judge(server.getPlayerList().getPlayers().getFirst(), shot.spot));
      } else if (this.t == grab + 2) { // and once without windows and words
         this.screen = mc.screen;
         mc.screen = null;
         mc.options.hideGui = true;
      } else if (this.t == grab + 5) {
         Screenshot.grab(mc.gameDirectory, "ending-" + shot.name + "-clean.png", mc.getMainRenderTarget(), said -> {
         });
      } else if (this.t > grab + 7) {
         mc.screen = this.screen;
         mc.options.hideGui = false;
         this.at++;
         this.t = 0;
      }
   }

   private static List<Shot> shots() {
      return HOME ? EVENING : SHOTS;
   }

   private static void look(Minecraft mc, Vec3 to) {
      if (mc.player != null) {
         Vec3 by = to.subtract(mc.player.getEyePosition());
         float yaw = (float)Math.toDegrees(Math.atan2(by.z, by.x)) - 90.0F, pitch = (float)-Math.toDegrees(Math.atan2(by.y, by.horizontalDistance()));
         mc.player.setYRot(yaw);
         mc.player.yRotO = yaw;
         mc.player.setXRot(pitch);
         mc.player.xRotO = pitch;
      }
   }

   /** The world of the last time if there is one: its land is made already. */
   private static void world(Minecraft mc) {
      String name = HOME ? "ending-home" : "ending-land";
      if (Files.exists(mc.gameDirectory.toPath().resolve("saves").resolve(name).resolve("level.dat"))) {
         mc.createWorldOpenFlows().openWorld(name, () -> Campaign.LOG.info("[ending land] the world would not open"));
         return;
      }
      GameRules rules = new GameRules();
      rules.getRule(GameRules.RULE_DOMOBSPAWNING).set(false, null);
      rules.getRule(GameRules.RULE_DAYLIGHT).set(false, null);
      mc.createWorldOpenFlows().createFreshLevel(name, new LevelSettings(name, GameType.SURVIVAL, false, Difficulty.PEACEFUL, true, rules, WorldDataConfiguration.DEFAULT), new WorldOptions(3220L, true, false),
         registries -> registries.lookupOrThrow(Registries.WORLD_PRESET).getOrThrow(WorldPresets.NORMAL).value().createWorldDimensions(), new TitleScreen());
   }
}
