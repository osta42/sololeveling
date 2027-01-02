package com.huntercampaign.client;

import com.huntercampaign.Campaign;
import com.huntercampaign.Company;
import com.huntercampaign.Steps;
import com.huntercampaign.Talk;
import com.huntercampaign.Tess;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;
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
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/** Pictures of Tess and of a talk in a flat world (:campaign:runTessShotsClient): run/shots/screenshots/campaign-*.png. */
final class TessShots {
   private static final String WORLD = "campaign-shots";

   /** Her angle to the camera, how far it is, and what she does. */
   private record View(String name, float turn, double far, double up, String does) {
   }

   private static final List<View> VIEWS = List.of(new View("1-front", 20, 2.4, 0.0, ""), new View("2-side", 100, 2.4, 0.0, ""), new View("3-back", 200, 2.4, 0.0, ""), new View("4-face", 12, 1.15, 0.12, ""),
      new View("5-aim", 50, 2.6, 0.0, "aim"), new View("6-down", 35, 2.4, -0.3, "down"), new View("7-walk", 75, 3.2, 0.0, "walk"), new View("8-talk", 15, 2.6, -0.45, "talk"), new View("9-passing", 15, 3.0, 0.0, "says"),
      new View("10-goal", 15, 3.0, 0.0, "goal"), new View("11-journal", 15, 3.0, 0.0, "journal"), new View("11-people", 15, 3.0, 0.0, "journal"), new View("12-card", 15, 3.0, 0.0, "card"),
      new View("20-ruddock-front", 20, 2.5, 0.0, "r0"), new View("21-ruddock-side", 95, 2.5, 0.0, "r0"), new View("22-ruddock-back", 200, 2.5, 0.0, "r0"), new View("23-ruddock-face", 12, 1.2, 0.12, "r0"),
      new View("24-ruddock-wind", 40, 3.0, 0.0, "r1"), new View("25-ruddock-dash", 60, 3.0, 0.0, "r2"), new View("26-ruddock-cut", 30, 2.8, 0.0, "r4"), new View("27-ruddock-read", 15, 2.5, 0.0, "r10"),
      new View("28-ruddock-open", 35, 2.8, 0.0, "r7"), new View("29-ruddock-reel", 35, 2.8, 0.0, "r8"), new View("30-ruddock-kneel", 30, 2.6, -0.3, "r9"), new View("31-fell", 15, 2.4, 0.0, "fell"));
   private int titled, in, t;
   private boolean begun, done;
   private double x, y, z;
   private volatile com.huntercampaign.Ruddock he;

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
            mc.getWindow().setWindowed(1600, 900);
            this.world(mc);
         }
         return;
      }
      if (mc.level == null || mc.player == null || mc.getSingleplayerServer() == null || ++this.in < 80) {
         return;
      }
      int i = this.t / 60, phase = this.t++ % 60;
      if (i >= VIEWS.size()) {
         this.done = true;
         Campaign.LOG.info("[campaign shots] done");
         mc.stop();
         return;
      }
      View view = VIEWS.get(i);
      var server = mc.getSingleplayerServer();
      mc.mouseHandler.releaseMouse();
      if (phase == 0) {
         mc.setScreen(null);
         mc.options.hideGui = !List.of("talk", "says", "goal", "journal").contains(view.does);
         server.execute(() -> this.place(server.getPlayerList().getPlayers().getFirst(), view));
      }
      // looks at her from the side wanted
      if (phase > 0 && mc.screen == null) {
         mc.player.setYRot(0.0F);
         mc.player.yRotO = 0.0F;
         mc.player.setXRot(6.0F);
         mc.player.xRotO = 6.0F;
      }
      if (phase == 46 && view.does.matches("r[1-8]") && this.he != null) {
         // in the middle of the blow, not at its end
         int act = Integer.parseInt(view.does.substring(1));
         server.execute(() -> this.he.pose(act));
      }
      if (phase == 25 && view.does.equals("fell")) {
         FellHud.take(new Steps.Fell(70));
      }
      if (phase == 30 && view.does.equals("talk")) {
         server.execute(() -> {
            ServerPlayer hunter = server.getPlayerList().getPlayers().getFirst();
            Talk.open(hunter, Company.tess(hunter), "cart");
         });
      }
      if (phase == 34 && view.does.equals("says")) {
         TalkHud.say(new Talk.Passing("Tess", "I'm fine. I'm just going to kneel here a while."));
      }
      if (phase == 20 && view.does.equals("goal")) {
         GoalHud.take(new Steps.Goal("Chapter One: Threescore", "Find a way into the Toll Pit", "Find Ivo", List.of(), true));
      }
      if (phase == 10 && view.does.equals("card")) {
         GoalHud.take(new Steps.Card("CHAPTER ONE", "THREESCORE"));
      }
      if (phase == 20 && view.does.equals("journal")) {
         server.execute(() -> server.getCommands().performPrefixedCommand(server.getPlayerList().getPlayers().getFirst().createCommandSourceStack().withPermission(4), "campaign step scales"));
      }
      if (phase == 40 && view.does.equals("journal")) {
         JournalScreen.who = view.name.endsWith("people");
         mc.setScreen(new JournalScreen());
      }
      if (phase == 48 && mc.screen instanceof TalkScreen talk) {
         talk.finish(1);
      }
      if (phase == 55) {
         String name = "campaign-" + view.name + ".png";
         Screenshot.grab(mc.gameDirectory, name, mc.getMainRenderTarget(), said -> Campaign.LOG.info("[campaign shots] {}", name));
      }
   }

   private void place(ServerPlayer hunter, View view) {
      var level = hunter.serverLevel();
      level.setDayTime(3500);
      level.setWeatherParameters(100000, 0, false, false);
      if (this.y == 0.0) {
         this.x = hunter.getX();
         this.y = hunter.getY();
         this.z = hunter.getZ();
      }
      level.getEntitiesOfClass(com.huntercampaign.Ruddock.class, hunter.getBoundingBox().inflate(40.0)).forEach(net.minecraft.world.entity.Entity::discard);
      if (view.does.startsWith("r") || view.does.equals("fell")) {
         float yaw = 180.0F + view.turn;
         Company.join(hunter).setNoAi(true);
         Company.join(hunter).moveTo(this.x + 30.0, this.y, this.z, 0.0F, 0.0F);
         var he = new com.huntercampaign.Ruddock(Campaign.RUDDOCK.get(), level);
         he.moveTo(this.x, this.y, this.z, yaw, 0.0F);
         he.setYBodyRot(yaw);
         he.setYHeadRot(yaw);
         level.addFreshEntity(he);
         he.pose(view.does.equals("fell") ? 10 : Integer.parseInt(view.does.substring(1)));
         this.he = he;
         hunter.getAbilities().flying = !view.does.equals("fell");
         hunter.onUpdateAbilities();
         hunter.teleportTo(level, this.x, this.y + view.up, this.z - view.far, Set.of(), 0.0F, 6.0F);
         return;
      }
      Tess tess = Company.join(hunter);
      tess.setNoAi(!view.does.equals("walk"));
      tess.pose(view.does);
      float yaw = 180.0F + view.turn;
      tess.moveTo(this.x, this.y, this.z, yaw, 0.0F);
      tess.setYBodyRot(yaw);
      tess.setYHeadRot(view.does.isEmpty() ? yaw - view.turn * (view.turn > 90 ? 0.0F : 0.6F) : yaw);
      hunter.getAbilities().flying = true;
      hunter.onUpdateAbilities();
      hunter.teleportTo(level, this.x, this.y + view.up, this.z - view.far, Set.of(), 0.0F, 6.0F);
   }

   private void world(Minecraft mc) {
      Path saves = mc.gameDirectory.toPath().resolve("saves").resolve(WORLD);
      if (Files.exists(saves)) {
         try (Stream<Path> walk = Files.walk(saves)) {
            walk.sorted(Comparator.reverseOrder()).forEach(p -> p.toFile().delete());
         } catch (java.io.IOException e) {
            Campaign.LOG.warn("[campaign shots] could not clear the old world", e);
         }
      }
      GameRules rules = new GameRules();
      rules.getRule(GameRules.RULE_DAYLIGHT).set(false, null);
      rules.getRule(GameRules.RULE_DOMOBSPAWNING).set(false, null);
      mc.createWorldOpenFlows().createFreshLevel(WORLD, new LevelSettings(WORLD, GameType.CREATIVE, false, Difficulty.PEACEFUL, true, rules, WorldDataConfiguration.DEFAULT), new WorldOptions(1L, false, false),
         registries -> registries.lookupOrThrow(Registries.WORLD_PRESET).getOrThrow(WorldPresets.FLAT).value().createWorldDimensions(), new TitleScreen());
   }
}
