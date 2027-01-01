package com.huntercampaign.client;

import com.huntercampaign.Campaign;
import com.huntercampaign.Story;
import com.huntercampaign.Talk;
import com.huntercampaign.places.Spots;
import com.huntercampaign.scenes.Wagon;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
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
 * Pictures of the scenes on the bare field (:campaign:runViewsClient -Pviews=scenes): run/views/screenshots/scene-*.png. The
 * hunter stands where a picture needs them, the scene plays as it plays for anybody, and talks are answered by themselves.
 */
final class SceneShots {
   /**
    * One picture. does: commands first ("campaign play toll"), or "set WORD=VALUE". from and to: spots, or x,y,z beside a spot
    * ("town.square+0,0,4"); empty from: where the scene has put the hunter. wait: ticks after the commands; "lean" and "talk": for that.
    */
   private record Shot(String name, List<String> does, String from, String to, int ticks, String until, CameraType seen, boolean gui) {
   }

   private static Shot shot(String name, String does, String from, String to, int wait, String until) {
      return new Shot(name, does.isEmpty() ? List.of() : List.of(does.split("; ")), from, to, wait, until, CameraType.FIRST_PERSON, true);
   }

   private static Shot seen(String name, String does, int wait, String until, CameraType type) {
      return new Shot(name, does.isEmpty() ? List.of() : List.of(does.split("; ")), "", "", wait, until, type, false);
   }

   private static final List<Shot> SHOTS = List.of(
      shot("01-cart-rain", "campaign play cart", "", "", 175, ""), seen("02-cart-front", "", 5, "", CameraType.THIRD_PERSON_FRONT), seen("03-cart-back", "", 5, "", CameraType.THIRD_PERSON_BACK), shot("04-cart-talk", "", "", "", 5, "talk"),
      shot("05-cart-lean", "", "", "", 0, "lean"), shot("06-cart-bolt", "", "", "", 100, ""), shot("07-card", "", "", "", 0, "card"),
      shot("08-ditch", "set weapon=; campaign play tollmen take", "road.ditch", "road.load", 90, ""), shot("09-weapons", "", "road.load+-2,0,-3", "road.load", 20, ""), shot("10-wreck", "", "road.ditch+-3,0,4", "road.wreck", 20, ""),
      shot("11-tollmen", "set weapon=sword; campaign play tollmen fight", "road.ditch", "road.tollmen.2", 60, ""), shot("12-flour", "campaign play town", "road.load+-3,0,-3", "road.load", 90, ""),
      shot("12b-greeting", "set weapon=; campaign play tollmen", "", "road.tess", 165, ""), shot("13-road", "campaign play town road", "", "road.hill", 150, ""), shot("13b-hill", "", "road.hill", "town.gate", 120, ""), shot("14-osbert", "campaign play town walk", "town.bellpost+-3,0,3", "town.bellpost", 120, ""),
      shot("15-toll", "campaign play toll", "town.square", "town.toll", 260, ""), shot("16-toll-talk", "", "", "town.toll", 10, "talk"), shot("17-roof", "campaign play roof build", "town.posthouse.door+0,0,-4", "town.posthouse.bed", 150, ""),
      shot("18-board", "campaign play roof board", "town.posthouse.board+2,0,-4", "town.posthouse.board", 60, ""), shot("19-post", "campaign play post midnight", "town.bellpost+1,0,1", "town.bellpost", 100, "talk"),
      shot("20-posy", "campaign play post", "town.square", "town.sign", 80, ""), shot("21-cold", "set foes.cold=; campaign play way", "road.pitbend+-2,0,-11", "road.pitbend", 100, ""),
      shot("22-pit", "campaign play pit", "pit.shed+5,0,-7", "pit.shed", 120, ""), shot("23-cage", "", "pit.cage+1,0,4", "pit.cage", 40, ""), shot("24-rim", "set ruddock.end=; campaign play scales rim", "pit.rim+0,0,-7", "pit.rim+0,1,4", 120, ""),
      shot("25-rim-talk", "", "pit.rim+0,0,1", "pit.rim+0,1,5", 110, "talk"), shot("26-hill", "set ruddock.end=work; campaign play home", "road.hill+-4,0,0", "road.hill", 90, ""),
      shot("27-table", "campaign play home table", "town.table.1+-4,1,-4", "town.table.4", 420, ""), shot("28-table-seat", "", "town.table.1+-1,0,-1", "town.table.11", 30, ""), shot("29-greer", "", "town.table.1+-1,0,-1", "town.streetend", 0, "greer"),
      shot("30-greer-near", "", "town.streetend+-4,0,0", "town.streetend", 8, ""));
   private int titled, in, at, t, answered;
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
            mc.options.renderDistance().set(10);
            mc.getWindow().setWindowed(1600, 900);
            world(mc);
         }
         return;
      }
      if (mc.level == null || mc.player == null || mc.getSingleplayerServer() == null) {
         return;
      }
      var server = mc.getSingleplayerServer();
      mc.mouseHandler.releaseMouse();
      if (++this.in == 40) {
         server.execute(() -> {
            ServerPlayer hunter = server.getPlayerList().getPlayers().getFirst();
            hunter.getAbilities().invulnerable = true;
            hunter.onUpdateAbilities();
            run(hunter, "campaign field");
            run(hunter, "campaign start");
         });
      }
      if (this.in < 130) {
         return;
      }
      if (this.at >= SHOTS.size()) {
         this.done = true;
         Campaign.LOG.info("[scene shots] done");
         mc.stop();
         return;
      }
      Shot shot = SHOTS.get(this.at);
      if (this.t++ == 0) {
         this.answered = 0;
         mc.options.hideGui = !shot.gui;
         mc.options.setCameraType(shot.seen);
         server.execute(() -> {
            ServerPlayer hunter = server.getPlayerList().getPlayers().getFirst();
            if (!shot.does.isEmpty()) {
               Talk.close(hunter);
            }
            for (String what : shot.does) {
               if (what.startsWith("set ")) {
                  Story.of(hunter).set(what.substring(4, what.indexOf('=')), what.substring(what.indexOf('=') + 1));
               } else {
                  run(hunter, what);
               }
            }
         });
      }
      // stands and looks as the picture wants it
      if (!shot.to.isEmpty() && this.t > 2) {
         boolean put = this.t == 4;
         server.execute(() -> {
            ServerPlayer hunter = server.getPlayerList().getPlayers().getFirst();
            Vec3 to = spot(hunter, shot.to), from = shot.from.isEmpty() ? null : spot(hunter, shot.from);
            if (put && from != null) {
               hunter.teleportTo(from.x, from.y, from.z);
            }
            if (to != null) {
               mc.execute(() -> look(mc, to.add(0.0, 1.1, 0.0)));
            }
         });
      }
      if (mc.screen instanceof TalkScreen && !shot.until.equals("talk") && ++this.answered % 50 == 0) {
         server.execute(() -> {
            ServerPlayer hunter = server.getPlayerList().getPlayers().getFirst();
            Talk.pick(hunter, Talk.serial(hunter), 0);
         });
      }
      if (this.t < shot.ticks + 8) {
         return;
      }
      boolean is = switch (shot.until) {
         case "talk" -> mc.screen instanceof TalkScreen;
         case "lean" -> mc.player.getVehicle() instanceof Wagon wagon && wagon.sinceLean(0.0F) > 12 && wagon.sinceLean(0.0F) < 40;
         case "card" -> ScenesClient.sinceCard() > 1600L && ScenesClient.sinceCard() < 3000L;
         case "greer" -> ScenesClient.greets();
         default -> true;
      };
      if (!is && this.t < 2400) {
         return;
      }
      if (mc.screen instanceof TalkScreen talk) {
         talk.finish(0);
      }
      if (shot.until.equals("talk") && ++this.answered < 4) {
         return;
      }
      String name = "scene-" + shot.name + ".png";
      Screenshot.grab(mc.gameDirectory, name, mc.getMainRenderTarget(), said -> Campaign.LOG.info("[scene shots] {}", name));
      if (!is) {
         Campaign.LOG.warn("[scene shots] {} waited in vain for {}", shot.name, shot.until);
      }
      this.at++;
      this.t = 0;
   }

   private static void run(ServerPlayer hunter, String what) {
      hunter.server.getCommands().performPrefixedCommand(hunter.createCommandSourceStack().withPermission(4), what);
   }

   private static Vec3 spot(ServerPlayer hunter, String what) {
      String[] parts = what.split("\\+");
      Spots.Spot spot = Spots.get(hunter.serverLevel(), parts[0]);
      if (spot == null || parts.length == 1) {
         return spot == null ? null : spot.at();
      }
      String[] by = parts[1].split(",");
      return spot.at().add(Double.parseDouble(by[0]), Double.parseDouble(by[1]), Double.parseDouble(by[2]));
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
      String name = "scene-shots";
      Path saves = mc.gameDirectory.toPath().resolve("saves").resolve(name);
      if (Files.exists(saves)) {
         try (Stream<Path> walk = Files.walk(saves)) {
            walk.sorted(Comparator.reverseOrder()).forEach(p -> p.toFile().delete());
         } catch (java.io.IOException e) {
            Campaign.LOG.warn("[scene shots] could not clear the old world", e);
         }
      }
      GameRules rules = new GameRules();
      rules.getRule(GameRules.RULE_DOMOBSPAWNING).set(false, null);
      mc.createWorldOpenFlows().createFreshLevel(name, new LevelSettings(name, GameType.SURVIVAL, false, Difficulty.EASY, true, rules, WorldDataConfiguration.DEFAULT), new WorldOptions(1L, false, false),
         registries -> registries.lookupOrThrow(Registries.WORLD_PRESET).getOrThrow(WorldPresets.FLAT).value().createWorldDimensions(), new TitleScreen());
   }
}
