package com.huntercampaign.client;

import com.huntercampaign.Campaign;
import com.huntercampaign.Talk;
import com.huntercampaign.chapters.EndingView;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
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
   private record Shot(String name, String spot, double ahead, double side, double up, String to, double toAhead, double toSide, String step, String mark, String won, int ticks) {
   }

   private static final List<Shot> SHOTS = java.util.stream.Stream.of(
      new Shot("01-wall", "ash.wall", -14, 0, 0, "ash.wall", 10, 0, "", "", "", 40),
      new Shot("02-edge", "ash.edge", -3, 2, 0, "ash.edge", 20, 0, "c6_inn", "", "", 60),
      new Shot("03-inn", "ash.inn", -10, 0, 0, "ash.inn", 6, 0, "", "", "", 40),
      new Shot("04-fire", "ash.fire", -1, -2, 0, "ash.fire", 1, 1, "c6_night", "", "", 160),
      new Shot("05-street", "ash.street", -6, 0, 0, "ash.street", 10, 0, "c6_town", "", "", 60),
      new Shot("06-tents", "ash.tents", -5, 0, 0, "ash.tents", 4, 0, "", "", "", 40),
      new Shot("07-crooked", "ash.crooked", -4, 0, 0, "ash.crooked", 6, 0, "", "", "", 40),
      new Shot("08-shoal", "ash.shoal", -3, 0, 0, "ash.ray", 0, 0, "c6_ray", "", "", 80),
      new Shot("09-foot", "ash.foot", -5, 0, 0, "ash.foot", 3, 0, "c6_foot", "", "vael", 120),
      new Shot("10-pass", "vale.mouth", -3, 0, 0, "vale.mouth", 6, 0, "c7_pass", "", "", 140),
      new Shot("11-westgate", "vale.gate", -8, 0, 0, "vale.gate", 10, 0, "c7_west", "", "", 60),
      new Shot("12-front", "keep.front", -6, 0, 0, "keep.front", 4, 0, "c7_bridge", "", "", 120),
      new Shot("13-warden", "keep.warden", -6, 0, 0, "keep.warden", 20, 0, "", "", "", 40),
      new Shot("14-court", "keep.court", -4, 0, 0, "keep.door", 0, 0, "c7_doors", "", "boss.0", 120),
      new Shot("15-door", "keep.door", 6, 0, 0, "keep.door", 0, 0, "", "", "", 40),
      new Shot("16-hall", "keep.hall", -6, 0, 0, "keep.stone", 0, 0, "", "", "", 40),
      new Shot("17-chapel", "keep.chapel", -5, 0, 0, "keep.chapel", 4, 0, "c7_up", "", "boss.1 boss.2", 120),
      new Shot("18-upper", "keep.upper", -4, 0, 0, "keep.upper", 6, 0, "", "", "", 40),
      new Shot("19-throne", "keep.throne", -4, 0, 0, "keep.steps", 0, 0, "", "", "", 40),
      new Shot("20-greer", "keep.throne", 0, 0, 0, "keep.steps", 0, 2, "c7_throne", "greer", "boss.3 boss.4 boss.5", 150),
      new Shot("21-who", "keep.stone", 2, 0, 0, "keep.hall", 2, 0, "c7_who", "", "", 120),
      new Shot("22-lift", "lift.hall", -4, 0, 0, "lift.wait", 0, 0, "c8_down", "", "", 160),
      new Shot("23-wait", "lift.hall", 0, -2, 0, "lift.wait", 0, 0, "c8_5", "", "floor.1", 80),
      new Shot("24-out", "keep.front", -3, 0, 0, "keep.front", 6, 1, "c8_up", "outside", "floor.5 floor.10 floor.12 floor.15 floor.18 floor.19 floor.20", 160)).filter(one -> one.name.matches(System.getenv().getOrDefault("ENDING_SHOTS", ".*"))).toList();
   /** The last evening, on the bare field of chapter 1 with the town on it: -Pviews=endinghome, no -Pdir. */
   private static final boolean HOME = System.getProperty("huntercampaign.views", "").equals("endinghome");
   private static final List<Shot> EVENING = List.of(
      new Shot("30-hill", "road.hill", 0, 0, 0, "town.square", 0, 0, "c8_home", "the hill", "", 60),
      new Shot("31-bell", "town.bellpost", 4, 0, 0, "town.bellpost", 0, 0, "c8_ring", "", "", 90),
      new Shot("32-table", "town.table.1", -5, -2, 1, "town.table.4", 0, 0, "c8_ring", "supper", "", 260),
      new Shot("33-seats", "town.table.1", -1, 0, 0, "town.table.9", 0, 0, "", "", "", 260),
      new Shot("34-late", "town.table.1", -2, 3, 0, "town.table.4", 0, 0, "", "", "", 900));
   private int titled, stood, at, t, answered, in, waited;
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
            mc.options.renderDistance().set(7);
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
            server.overworld().setDayTime(6000L);
            if (HOME) {
               for (String what : List.of("campaign field", "campaign start")) {
                  server.getCommands().performPrefixedCommand(hunter.createCommandSourceStack().withPermission(4), what);
               }
            }
            EndingView.begin(hunter, Map.of("ruddock.end", "work", "foes.cold", "friend", "c2.wat", "town", "c3.phial", "greer", "c4.bell", "broken", "ivo.end", "leads", "c7.with", "marrit", "e.cistern", "yes"));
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
      if (this.t == 1 || this.t == 120 || this.t == 190 || this.t == play + 30) {
         server.execute(() -> {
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
               mc.execute(() -> look(mc, to.add(0.0, 1.2, 0.0)));
            }
         });
      }
      if (mc.screen instanceof TalkScreen && this.t < grab - 50 && ++this.answered % 30 == 0) {
         server.execute(() -> {
            ServerPlayer hunter = server.getPlayerList().getPlayers().getFirst();
            Talk.pick(hunter, Talk.serial(hunter), 0);
         });
      }
      if (this.t == grab) {
         String name = "ending-" + shot.name + ".png";
         Screenshot.grab(mc.gameDirectory, name, mc.getMainRenderTarget(), said -> Campaign.LOG.info("[ending land] {}", name));
         server.execute(() -> EndingView.judge(server.getPlayerList().getPlayers().getFirst(), shot.spot));
      } else if (this.t > grab + 5) {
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

   private static void world(Minecraft mc) {
      String name = "ending-land";
      Path saves = mc.gameDirectory.toPath().resolve("saves").resolve(name);
      if (Files.exists(saves)) {
         try (Stream<Path> walk = Files.walk(saves)) {
            walk.sorted(Comparator.reverseOrder()).forEach(p -> p.toFile().delete());
         } catch (java.io.IOException e) {
            Campaign.LOG.warn("[ending land] could not clear the old world", e);
         }
      }
      GameRules rules = new GameRules();
      rules.getRule(GameRules.RULE_DOMOBSPAWNING).set(false, null);
      rules.getRule(GameRules.RULE_DAYLIGHT).set(false, null);
      mc.createWorldOpenFlows().createFreshLevel(name, new LevelSettings(name, GameType.SURVIVAL, false, Difficulty.PEACEFUL, true, rules, WorldDataConfiguration.DEFAULT), new WorldOptions(3220L, !HOME, false),
         registries -> registries.lookupOrThrow(Registries.WORLD_PRESET).getOrThrow(HOME ? WorldPresets.FLAT : WorldPresets.NORMAL).value().createWorldDimensions(), new TitleScreen());
   }
}
