package com.huntercampaign.client;

import com.huntercampaign.Campaign;
import com.huntercampaign.people.Folk;
import com.huntercampaign.people.People;
import com.huntercampaign.people.Stance;
import com.huntercampaign.places.Spots;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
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
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/** Pictures of everybody in a flat world (:campaign:runViewsClient -Pviews=people): run/views/screenshots/people-*.png. */
final class PeopleShots {
   private static final String WORLD = "people-shots";

   /** who: one name, or "row:first:last", "table" or "walk"; turn: their angle to the camera. */
   private record View(String name, String who, Stance stance, float turn, double far, double up) {
   }

   private static final List<View> VIEWS = new ArrayList<>();

   static {
      for (String who : List.of("osbert", "marrit", "greer", "ansel", "posy", "cook")) {
         double small = who.equals("posy") ? 0.72 : 1.0;
         VIEWS.add(new View(who + "-1-front", who, Stance.STAND, 20, 2.5 * small, small < 1 ? -0.55 : 0));
         VIEWS.add(new View(who + "-2-back", who, Stance.STAND, 205, 2.5 * small, small < 1 ? -0.55 : 0));
         VIEWS.add(new View(who + "-3-face", who, Stance.STAND, 14, 1.2 * small, small < 1 ? -0.42 : 0.12));
      }
      VIEWS.add(new View("osbert-4-polish", "osbert", Stance.POLISH, 40, 2.6, 0));
      VIEWS.add(new View("osbert-5-palm", "osbert", Stance.PALM, 60, 2.6, 0));
      VIEWS.add(new View("marrit-4-hammer", "marrit", Stance.HAMMER, 45, 2.6, 0));
      VIEWS.add(new View("greer-4-hat", "greer", Stance.HAT, 20, 2.5, 0));
      VIEWS.add(new View("greer-5-listen", "greer", Stance.LISTEN, 20, 2.5, 0));
      VIEWS.add(new View("greer-6-ready", "greer", Stance.READY, 40, 2.8, 0));
      VIEWS.add(new View("greer-7-lunge", "greer", Stance.LUNGE, 75, 3.2, 0));
      VIEWS.add(new View("greer-8-yield", "greer", Stance.YIELD, 35, 2.6, -0.4));
      VIEWS.add(new View("ansel-4-garden", "ansel", Stance.GARDEN, 45, 2.5, -0.3));
      VIEWS.add(new View("posy-4-draw", "posy", Stance.DRAW, 40, 2.0, -0.5));
      VIEWS.add(new View("cook-4-stir", "cook", Stance.STIR, 25, 2.6, 0));
      VIEWS.add(new View("row-1", "row:1:11", Stance.STAND, 0, 7.5, 0.2));
      VIEWS.add(new View("row-2", "row:12:22", Stance.STAND, 0, 7.5, 0.2));
      VIEWS.add(new View("row-3-back", "row:1:11", Stance.STAND, 180, 7.5, 0.2));
      VIEWS.add(new View("row-4-far", "row:1:22", Stance.STAND, 0, 13, 0.6));
      VIEWS.add(new View("walk", "walk", Stance.STAND, 0, 5.5, 0.1));
      VIEWS.add(new View("table", "table", Stance.EAT, 0, 5.0, 1.4));
   }

   private int titled, in, t;
   private boolean begun, done;
   private double x, y, z;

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
      int i = this.t / 44, phase = this.t++ % 44;
      if (i >= VIEWS.size()) {
         this.done = true;
         Campaign.LOG.info("[people shots] done");
         mc.stop();
         return;
      }
      View view = VIEWS.get(i);
      var server = mc.getSingleplayerServer();
      mc.mouseHandler.releaseMouse();
      mc.options.hideGui = true;
      if (phase == 0) {
         mc.setScreen(null);
         server.execute(() -> this.place(server.getPlayerList().getPlayers().getFirst(), view));
      }
      float pitch = view.who.equals("table") ? 22.0F : 6.0F;
      mc.player.setYRot(0.0F);
      mc.player.yRotO = 0.0F;
      mc.player.setXRot(pitch);
      mc.player.xRotO = pitch;
      if (phase == 24 && view.stance == Stance.LUNGE || phase == 20 && view.stance == Stance.HAT) { // while it happens
         server.execute(() -> People.get(server.overworld(), view.who).hold(view.stance));
      }
      if (phase == 40) {
         String name = "people-" + view.name + ".png";
         Screenshot.grab(mc.gameDirectory, name, mc.getMainRenderTarget(), said -> Campaign.LOG.info("[people shots] {}", name));
      }
   }

   private Spots.Spot spot(double dx, double dz, float yaw) {
      return new Spots.Spot(new Vec3(this.x + dx, this.y, this.z + dz), yaw);
   }

   private void place(ServerPlayer hunter, View view) {
      ServerLevel level = hunter.serverLevel();
      level.setDayTime(3500);
      level.setWeatherParameters(100000, 0, false, false);
      if (this.y == 0.0) {
         this.x = hunter.getBlockX() + 0.5;
         this.y = hunter.getY();
         this.z = hunter.getBlockZ() + 0.5;
      }
      for (Folk one : People.loaded(level)) {
         one.place(this.spot(40, 40, 0));
      }
      float yaw = 180.0F + view.turn;
      if (view.who.startsWith("row")) {
         String[] q = view.who.split(":");
         int a = Integer.parseInt(q[1]), b = Integer.parseInt(q[2]);
         for (int n = a; n <= b; n++) {
            People.make(level, "folk" + n, this.spot(((a + b) / 2.0 - n) * 1.12, 0, yaw)).hold(view.stance).quiet(true);
         }
      } else if (view.who.equals("walk")) {
         int n = 0;
         for (String who : List.of("osbert", "greer", "ansel", "folk4", "folk1", "posy", "folk9")) {
            double side = (n++ - 3) * 1.4;
            People.make(level, who, this.spot(side - 2.5, 0, 0)).walk(new Vec3(this.x + side + 6, this.y, this.z - 1.5), 0, who.equals("posy") ? 1.0 : 1.0);
         }
      } else if (view.who.equals("table")) {
         BlockPos mid = BlockPos.containing(this.x, this.y, this.z);
         int n = 0;
         List<String> all = List.of("folk13", "folk2", "folk5", "marrit", "posy", "folk7", "osbert", "folk22", "folk11", "folk16", "folk19", "cook");
         for (int dx = -3; dx <= 2; dx++) {
            level.setBlock(mid.offset(dx, 0, 0), Blocks.SPRUCE_SLAB.defaultBlockState().setValue(net.minecraft.world.level.block.SlabBlock.TYPE, net.minecraft.world.level.block.state.properties.SlabType.TOP), 2);
            for (int side = -1; side <= 1; side += 2) {
               level.setBlock(mid.offset(dx, 0, side), Blocks.SPRUCE_STAIRS.defaultBlockState().setValue(net.minecraft.world.level.block.StairBlock.FACING, side < 0 ? net.minecraft.core.Direction.NORTH : net.minecraft.core.Direction.SOUTH), 2);
               String who = all.get(n++);
               People.make(level, who, this.spot(dx, side, side < 0 ? 0.0F : 180.0F)).hold(who.equals("marrit") ? Stance.ASLEEP : n % 3 == 0 ? Stance.SIT : Stance.EAT);
            }
         }
      } else {
         People.make(level, view.who, this.spot(0, 0, yaw)).hold(view.stance).quiet(true);
      }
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
            Campaign.LOG.warn("[people shots] could not clear the old world", e);
         }
      }
      GameRules rules = new GameRules();
      rules.getRule(GameRules.RULE_DAYLIGHT).set(false, null);
      rules.getRule(GameRules.RULE_DOMOBSPAWNING).set(false, null);
      mc.createWorldOpenFlows().createFreshLevel(WORLD, new LevelSettings(WORLD, GameType.CREATIVE, false, Difficulty.PEACEFUL, true, rules, WorldDataConfiguration.DEFAULT), new WorldOptions(1L, false, false),
         registries -> registries.lookupOrThrow(Registries.WORLD_PRESET).getOrThrow(WorldPresets.FLAT).value().createWorldDimensions(), new TitleScreen());
   }
}
