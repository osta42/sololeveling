package com.huntercampaign.client;

import com.huntercampaign.Campaign;
import com.huntercampaign.Story;
import com.huntercampaign.Talk;
import com.huntercampaign.places.Spots;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.client.CameraType;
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
 * Pictures of chapter 2 (:campaign:runViewsClient -Pviews=chapter2, with -Pdir=land in the real land): run/views/screenshots/c2-*.png.
 * Which ones stands in campaign/tools/chapter2-shots.txt, one a line: name | commands; set WORD=VALUE | from | to | ticks | talk or
 * third or gui. from and to are spots, or x,y,z beside one ("c2.gate+0,8,0"); empty from: where the scene has put the hunter.
 */
final class Chapter2Shots {
   private record Shot(String name, List<String> does, String from, String to, int ticks, String how) {
   }

   private final List<Shot> shots = new ArrayList<>();
   private int waited, titled, in, at, t, answered, stood;
   private boolean begun, done, land;
   private volatile boolean stands;

   @SubscribeEvent
   public void onTick(ClientTickEvent.Post event) {
      Minecraft mc = Minecraft.getInstance();
      if (this.done) {
         return;
      }
      if (!this.begun) {
         if (mc.getOverlay() == null && mc.level == null && ++this.titled == 60) {
            this.begun = true;
            this.land = mc.gameDirectory.getName().equals("land") || mc.gameDirectory.toPath().toAbsolutePath().normalize().getFileName().toString().equals("land");
            this.read(mc);
            mc.options.pauseOnLostFocus = false;
            mc.options.renderDistance().set(this.land ? 14 : 12);
            mc.getWindow().setWindowed(1600, 900);
            this.world(mc);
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
            run(hunter, "time set 3000");
            run(hunter, "gamerule doDaylightCycle false");
            if (this.shots.getFirst().name.equals("ahead")) { // as the story does it: through the dark to the plank
               com.huntercampaign.Steps.jump(hunter, "c2_bar");
               return;
            }
            long began = System.nanoTime();
            run(hunter, this.shots.getFirst().name.equals("map") ? "campaign chapter2 map 8" : "campaign build emptyfold");
            Campaign.LOG.info("[chapter2 shots] built in {} ms", (System.nanoTime() - began) / 1000000);
            this.stands = true;
         });
      }
      if (!this.stands && this.in > 130 && this.in % 20 == 0 && this.shots.getFirst().name.equals("ahead")) {
         server.execute(() -> {
            ServerPlayer hunter = server.getPlayerList().getPlayers().getFirst();
            Spots.Spot at = Spots.get(hunter.serverLevel(), "c2.bar.from");
            this.stands |= at != null && hunter.position().distanceTo(at.at()) < 20.0;
         });
      }
      if (this.in < 130 || !this.stands) {
         if (this.in > 130 && this.in % 400 == 0 && this.in <= 4000) { // what the hunter sees while the land is made
            String wait = "c2-land-wait-" + this.in / 400 + ".png";
            Screenshot.grab(mc.gameDirectory, wait, mc.getMainRenderTarget(), said -> Campaign.LOG.info("[chapter2 shots] {}", wait));
         }
         return;
      }
      if (this.at >= this.shots.size()) {
         this.done = true;
         Campaign.LOG.info("[chapter2 shots] done");
         mc.stop();
         return;
      }
      Shot shot = this.shots.get(this.at);
      boolean talk = shot.how.contains("talk"), third = shot.how.contains("third");
      if (this.t++ == 0) {
         this.answered = 0;
         mc.options.hideGui = !talk && !shot.how.contains("gui");
         mc.options.setCameraType(shot.how.contains("front") ? CameraType.THIRD_PERSON_FRONT : third ? CameraType.THIRD_PERSON_BACK : CameraType.FIRST_PERSON);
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
      if (!shot.to.isEmpty() && this.t > 2) {
         boolean put = this.t == 4 || this.t == shot.ticks + (this.land ? this.at == 0 ? 490 : 50 : 0);
         server.execute(() -> {
            ServerPlayer hunter = server.getPlayerList().getPlayers().getFirst();
            Vec3 to = spot(hunter, shot.to), from = shot.from.isEmpty() ? null : spot(hunter, shot.from);
            if (put && from != null) {
               hunter.getAbilities().flying = true;
               hunter.onUpdateAbilities();
               hunter.teleportTo(from.x, from.y, from.z);
            }
            if (to != null) {
               mc.execute(() -> look(mc, to.add(0.0, 1.1, 0.0)));
            }
         });
      }
      if (mc.screen instanceof TalkScreen && !talk && ++this.answered % 50 == 0) {
         server.execute(() -> {
            ServerPlayer hunter = server.getPlayerList().getPlayers().getFirst();
            Talk.pick(hunter, Talk.serial(hunter), 0);
         });
      }
      if (this.land && this.t > 6 && this.waited < 2400 && !this.drawn(mc)) {
         this.waited++;
         this.t--; // the land is still coming
         return;
      }
      if (this.t < shot.ticks + 8 + (this.land ? this.at == 0 ? 500 : 60 : 0) || talk && !(mc.screen instanceof TalkScreen) && this.t < 1200) {
         return;
      }
      if (mc.screen instanceof TalkScreen screen) {
         screen.finish(0);
      }
      if (talk && ++this.answered < 4) {
         return;
      }
      String name = (this.land ? "c2-land-" : "c2-") + shot.name + ".png";
      Screenshot.grab(mc.gameDirectory, name, mc.getMainRenderTarget(), said -> Campaign.LOG.info("[chapter2 shots] {}", name));
      this.at++;
      this.t = this.waited = 0;
   }

   private void read(Minecraft mc) {
      Path list = mc.gameDirectory.toPath().toAbsolutePath().normalize().getParent().getParent().resolve("tools").resolve("chapter2-shots.txt");
      try {
         for (String line : Files.readAllLines(list)) {
            if (line.isBlank() || line.startsWith("#")) {
               continue;
            }
            String[] p = line.split("\\|", -1);
            String does = p[1].trim();
            this.shots.add(new Shot(p[0].trim(), does.isEmpty() ? List.of() : List.of(does.split("; *")), p[2].trim(), p[3].trim(), Integer.parseInt(p[4].trim()), p.length > 5 ? p[5].trim() : ""));
         }
      } catch (IOException | RuntimeException e) {
         Campaign.LOG.warn("[chapter2 shots] cannot read {}", list, e);
      }
   }

   private boolean drawn(Minecraft mc) {
      var at = mc.player.chunkPosition();
      for (int x = -9; x <= 9; x++) {
         for (int z = -9; z <= 9; z++) {
            if (!mc.level.getChunkSource().hasChunk(at.x + x, at.z + z)) {
               return false;
            }
         }
      }
      return mc.levelRenderer.hasRenderedAllSections();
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

   private void world(Minecraft mc) {
      String name = "chapter2-shots";
      Path saves = mc.gameDirectory.toPath().resolve("saves").resolve(name);
      if (Files.exists(saves) && Files.exists(mc.gameDirectory.toPath().resolve("keep-world"))) { // made once, used again
         mc.createWorldOpenFlows().openWorld(name, () -> mc.setScreen(new TitleScreen()));
         return;
      }
      if (Files.exists(saves)) {
         try (Stream<Path> walk = Files.walk(saves)) {
            walk.sorted(Comparator.reverseOrder()).forEach(p -> p.toFile().delete());
         } catch (IOException e) {
            Campaign.LOG.warn("[chapter2 shots] could not clear the old world", e);
         }
      }
      GameRules rules = new GameRules();
      rules.getRule(GameRules.RULE_DOMOBSPAWNING).set(false, null);
      mc.createWorldOpenFlows().createFreshLevel(name, new LevelSettings(name, GameType.SURVIVAL, false, Difficulty.EASY, true, rules, WorldDataConfiguration.DEFAULT),
         this.land ? new WorldOptions(3220L, true, false) : new WorldOptions(1L, false, false),
         registries -> registries.lookupOrThrow(Registries.WORLD_PRESET).getOrThrow(this.land ? WorldPresets.NORMAL : WorldPresets.FLAT).value().createWorldDimensions(), new TitleScreen());
   }
}
