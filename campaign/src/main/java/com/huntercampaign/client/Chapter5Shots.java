package com.huntercampaign.client;

import com.huntercampaign.Campaign;
import com.huntercampaign.Story;
import com.huntercampaign.Talk;
import com.huntercampaign.chapters.Chapter5;
import com.huntercampaign.chapters.Chapter5Acts;
import com.huntercampaign.chapters.Chapter5Bird;
import com.huntercampaign.chapters.Chapter5Net;
import com.huntercampaign.places.Spots;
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
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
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
 * Pictures of chapter 5: :campaign:runViewsClient -Pviews=chapter5 (on a field), with -Pdir=land on the land of seed 3220.
 * campaign/tools/chapter5-shots.txt says what, a line each: name | commands | from | at | ticks [| gui]. from and at: a spot
 * ("rise", +x,y,z beside it) or x,y,z from the causeway's beginning. Commands, parted by ";": time N, play STEP [MARK], set W=V,
 * bird ACT x z yaw [lit] [bare], nobird, fog F, sign KIND x z, talk (answers), day, clear.
 */
final class Chapter5Shots {
   private record Shot(String name, String[] does, String from, String at, int ticks, boolean gui) {
   }

   private final List<Shot> shots = new ArrayList<>();
   private int titled, stood, in, at, t;
   private boolean begun, done, land;
   private volatile boolean ready;
   private Chapter5Bird bird;
   private String eye = "", to = "";
   private float fog = -1.0F;

   @SubscribeEvent
   public void onTick(ClientTickEvent.Post event) {
      Minecraft mc = Minecraft.getInstance();
      if (this.done) {
         return;
      }
      try {
         if (!this.begun) {
            if (mc.getOverlay() == null && mc.level == null && ++this.titled == 60) {
               this.begun = true;
               this.read(mc);
               mc.options.pauseOnLostFocus = false;
               mc.options.renderDistance().set(this.land ? 16 : 14);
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
         this.run(mc);
      } catch (IOException e) {
         throw new IllegalStateException(e);
      }
   }

   private void read(Minecraft mc) throws IOException {
      this.land = mc.gameDirectory.toPath().toAbsolutePath().normalize().getFileName().toString().equals("land");
      Path list = mc.gameDirectory.toPath().toAbsolutePath().normalize().resolve("../../tools/chapter5-shots.txt");
      for (String line : Files.readAllLines(list)) {
         String[] w = line.split("\\|");
         if (w.length >= 5 && !line.startsWith("#")) {
            String name = w[0].trim();
            boolean only = name.startsWith("land-");
            if (only && !this.land || name.startsWith("flat-") && this.land) {
               continue;
            }
            this.shots.add(new Shot(name, Stream.of(w[1].split(";")).map(String::trim).filter(s -> !s.isEmpty()).toArray(String[]::new), w[2].trim(), w[3].trim(), Integer.parseInt(w[4].trim()), w.length > 5));
         }
      }
   }

   private static ServerPlayer hunter(Minecraft mc) {
      return mc.getSingleplayerServer().getPlayerList().getPlayers().getFirst();
   }

   private void run(Minecraft mc) {
      var server = mc.getSingleplayerServer();
      ServerLevel level = server.overworld();
      mc.mouseHandler.releaseMouse();
      if (++this.in == 20) {
         server.execute(() -> {
            ServerPlayer hunter = hunter(mc);
            hunter.getAbilities().invulnerable = true;
            hunter.getAbilities().mayfly = true;
            hunter.getAbilities().flying = true;
            hunter.onUpdateAbilities();
            level.setWeatherParameters(1000000, 0, false, false);
            BlockPos o = Chapter5.middle(level);
            hunter.teleportTo(level, o.getX() - 30.5, o.getY() + 30, o.getZ() + 0.5, Set.of(), -90.0F, 20.0F);
            long start = System.nanoTime();
            com.huntercampaign.places.Places.ALL.get("camp").build(level);
            Campaign.LOG.info("[chapter5 shots] the ground is at {}, built in {} ms", o, (System.nanoTime() - start) / 1000000);
            this.ready = true;
         });
      }
      if (!this.ready || this.in < (this.land ? 700 : 260)) {
         return;
      }
      if (this.at >= this.shots.size()) {
         this.done = true;
         Campaign.LOG.info("[chapter5 shots] done");
         mc.stop();
         return;
      }
      Shot shot = this.shots.get(this.at);
      if (this.t++ == 0) {
         mc.options.hideGui = !shot.gui;
         this.eye = shot.from;
         this.to = shot.at;
         this.fog = -1.0F;
         server.execute(() -> {
            for (String what : shot.does) {
               this.does(mc, hunter(mc), what);
            }
         });
      }
      if (this.fog >= 0.0F) {
         Chapter5Air.put(this.fog, 20);
      }
      if (this.t > 2) {
         server.execute(() -> {
            ServerPlayer hunter = hunter(mc);
            hunter.setHealth(hunter.getMaxHealth());
            if (!this.eye.isEmpty() && (this.t < 6 || this.t % 40 == 0 || this.t > shot.ticks - 12)) {
               Vec3 from = this.point(level, this.eye, false);
               hunter.getAbilities().flying = true;
               hunter.onUpdateAbilities();
               hunter.teleportTo(from.x, from.y, from.z);
               hunter.setDeltaMovement(Vec3.ZERO);
            }
            if (!this.to.isEmpty()) {
               Vec3 to = this.point(level, this.to, true);
               mc.execute(() -> look(mc, to));
            }
         });
      }
      boolean talk = List.of(shot.does).contains("talk");
      if (mc.screen instanceof TalkScreen && !talk && this.t % 30 == 29) {
         server.execute(() -> Talk.pick(hunter(mc), Talk.serial(hunter(mc)), 0));
      }
      if (talk && !(mc.screen instanceof TalkScreen) && this.t < 1200 || this.t < shot.ticks) {
         return;
      }
      if (mc.screen instanceof TalkScreen screen) {
         screen.finish(0);
         if (this.t < shot.ticks + 4) {
            return;
         }
      }
      String name = "c5-" + (this.land ? "land-" : "") + shot.name.replace("land-", "") + ".png";
      Screenshot.grab(mc.gameDirectory, name, mc.getMainRenderTarget(), said -> Campaign.LOG.info("[chapter5 shots] {}", name));
      this.at++;
      this.t = 0;
   }

   private void does(Minecraft mc, ServerPlayer hunter, String what) {
      ServerLevel level = hunter.serverLevel();
      String[] w = what.split("\\s+");
      switch (w[0]) {
         case "time" -> level.setDayTime(Long.parseLong(w[1]));
         case "play" -> {
            Talk.close(hunter);
            Chapter5.from(hunter, w[1], w.length > 2 ? w[2] : "");
         }
         case "set" -> Story.of(hunter).set(w[1].substring(0, w[1].indexOf('=')), w[1].substring(w[1].indexOf('=') + 1));
         case "nobird" -> {
            if (this.bird != null) {
               this.bird.discard();
               this.bird = null;
            }
         }
         case "bird" -> {
            if (this.bird != null) {
               this.bird.discard();
            }
            BlockPos o = Chapter5.middle(level);
            this.bird = new Chapter5Bird(Chapter5Bird.TYPE.get(), level);
            int act = act(w[1]);
            double y = act == Chapter5Acts.WADE || act == Chapter5Acts.CIRCLE || act == Chapter5Acts.SPEAK || act == Chapter5Acts.LAST ? -1.6 : act == Chapter5Acts.STUCK || act == Chapter5Acts.DRAW || act == Chapter5Acts.STAB ? 0.0 : 1.0;
            this.bird.moveTo(o.getX() + Double.parseDouble(w[2]), o.getY() + y, o.getZ() + Double.parseDouble(w[3]), Float.parseFloat(w[4]), 0.0F);
            this.bird.setYBodyRot(Float.parseFloat(w[4]));
            this.bird.setYHeadRot(Float.parseFloat(w[4]));
            level.addFreshEntity(this.bird);
            this.bird.pose(act, what.contains(" lit"), !what.contains(" bare"));
         }
         case "alone" -> {
            var tess = com.huntercampaign.Company.tess(hunter);
            if (tess != null) {
               tess.discard();
            }
         }
         case "fog" -> this.fog = Float.parseFloat(w[1]);
         case "sign" -> {
            BlockPos o = Chapter5.middle(level);
            Chapter5Net.Sign sign = new Chapter5Net.Sign(Integer.parseInt(w[1]), (float)(o.getX() + Double.parseDouble(w[2])), o.getY() + 4.0F, (float)(o.getZ() + Double.parseDouble(w[3])), 70);
            mc.execute(() -> Chapter5Hud.take(sign));
         }
         default -> {
         }
      }
   }

   private static int act(String name) {
      try {
         return Chapter5Acts.class.getDeclaredField(name.toUpperCase(java.util.Locale.ROOT)).getInt(null);
      } catch (ReflectiveOperationException e) {
         throw new IllegalArgumentException(name, e);
      }
   }

   private Vec3 point(ServerLevel level, String what, boolean looks) {
      String[] parts = what.split("\\+", 2);
      Vec3 at;
      String by;
      if (Character.isLetter(what.charAt(0))) {
         Spots.Spot spot = Spots.get(level, "c5." + parts[0]);
         at = spot == null ? Vec3.ZERO : spot.at().add(0.0, looks ? 1.3 : 0.0, 0.0);
         by = parts.length > 1 ? parts[1] : "0,0,0";
      } else {
         BlockPos o = Chapter5.middle(level);
         at = new Vec3(o.getX(), o.getY(), o.getZ());
         by = what;
      }
      String[] n = by.split(",");
      return at.add(Double.parseDouble(n[0]), Double.parseDouble(n[1]), Double.parseDouble(n[2]));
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

   private void world(Minecraft mc) throws IOException {
      Path saves = mc.gameDirectory.toPath().resolve("saves"), base = saves.resolve("c5-base"), copy = saves.resolve("c5-shots");
      // the land is slow to make: the world of the first run stays, and the camp is built into it again each time
      if (this.land && Files.exists(copy.resolve("level.dat"))) {
         mc.createWorldOpenFlows().openWorld("c5-shots", () -> mc.setScreen(new TitleScreen()));
         return;
      }
      if (Files.exists(copy)) {
         try (Stream<Path> walk = Files.walk(copy)) {
            walk.sorted(Comparator.reverseOrder()).forEach(p -> p.toFile().delete());
         }
      }
      GameRules rules = new GameRules();
      rules.getRule(GameRules.RULE_DAYLIGHT).set(false, null);
      rules.getRule(GameRules.RULE_DOMOBSPAWNING).set(false, null);
      mc.createWorldOpenFlows().createFreshLevel("c5-shots", new LevelSettings("c5-shots", GameType.SURVIVAL, false, Difficulty.EASY, true, rules, WorldDataConfiguration.DEFAULT), new WorldOptions(this.land ? 3220L : 1L, this.land, false),
         registries -> registries.lookupOrThrow(Registries.WORLD_PRESET).getOrThrow(this.land ? WorldPresets.NORMAL : WorldPresets.FLAT).value().createWorldDimensions(), new TitleScreen());
   }
}
