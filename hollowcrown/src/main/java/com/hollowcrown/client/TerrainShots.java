package com.hollowcrown.client;

import com.hollowcrown.Flora;
import com.hollowcrown.HollowCrown;
import com.hollowcrown.Terrain;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.LevelLoadingScreen;
import net.minecraft.client.gui.screens.TitleScreen;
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
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/**
 * The mountains and meadow screenshot run (gradle --offline :hollowcrown:runTerrainShotsClient): a fresh normal
 * world, fixed views of the four ranges from the Greywaste and from the valley, and of the valley's meadows, saved
 * as hollowcrown/run/shots/screenshots/hc-mm-*.png. Its own class so it shares no lines with Shots.
 * Only with -Dhollowcrown.terrainshots=true. -Ponly=mm-frost keeps the views whose names start with that.
 */
public final class TerrainShots {
   private static final String WORLD = "hollowcrown-terrain-shots";
   private static final int WAIT = Integer.getInteger("hollowcrown.shots.wait", 600);

   private record View(String name, double x, double y, double z, float yaw, float pitch) {
      /** Ticks at this view: the tall mountain chunks take far longer to make than the valley's. */
      int ticks() {
         return this.name.matches(".*(meadow|valley-above|ring|pond|open|path|r-ruin|r-camp|mm-s-|mm-c-|mm-z-|mm-k-).*") ? WAIT : WAIT * 5 / 2;
      }
   }

   /** From x, z (`up` blocks above the ground there) towards the point tx, ty, tz. */
   private static View look(String name, double x, double up, double z, double tx, double ty, double tz) {
      double eye = Terrain.height((int) x, (int) z) + up, dx = tx - x, dz = tz - z;
      float yaw = (float) Math.toDegrees(Math.atan2(-dx, dz));
      float pitch = (float) -Math.toDegrees(Math.atan2(ty - eye, Math.sqrt(dx * dx + dz * dz)));
      return new View(name, x, eye, z, yaw, pitch);
   }

   /** From a point on a route, `up` above it, looking along the route to where it is at distance `to`. */
   private static View along(String name, int route, double from, double up, double to) {
      double a = Terrain.routeAngle(route, from), b = Terrain.routeAngle(route, to);
      double tx = to * Math.cos(b), tz = to * Math.sin(b);
      return look(name, from * Math.cos(a), up, from * Math.sin(a), tx, Terrain.height((int) tx, (int) tz) + 1, tz);
   }

   /** The ruin of a kind and shape, seen from (dx, dz) off its middle. */
   private static View ruin(String name, int kind, int variant, int dx, int up, int dz) {
      for (com.hollowcrown.Ruins.Site site : com.hollowcrown.Ruins.SITES) {
         if (site.kind() == kind && site.variant() == variant) {
            return look(name, site.x() + dx, up, site.z() + dz, site.x(), site.y() + (kind == 5 ? 6 : 4), site.z());
         }
      }
      throw new IllegalArgumentException(name);
   }

   /** The index-th wayside piece of a kind. */
   private static View piece(String name, String kind, int index, int dx, int up, int dz) {
      int n = 0;
      for (com.hollowcrown.Wayside.Piece piece : com.hollowcrown.Wayside.PIECES) {
         if (piece.kind().equals(kind) && n++ == index) {
            return look(name, piece.x() + dx, up, piece.z() + dz, piece.x(), piece.y() + 3, piece.z());
         }
      }
      throw new IllegalArgumentException(name);
   }

   /** A camp by name, seen from (dx, dz) off its middle and `up` above its ground. */
   private static View camp(String name, String camp, int dx, int up, int dz) {
      for (com.hollowcrown.Camps.Camp c : com.hollowcrown.Camps.ALL) {
         if (c.name().equals(camp)) {
            return look(name, c.x() + dx, up, c.z() + dz, c.x(), c.y() + 3, c.z());
         }
      }
      throw new IllegalArgumentException(camp);
   }

   /**
    * The valley's most open spots, found from the land itself so the run shows a meadow whatever the layout is:
    * the points furthest inside open ground, well apart, away from water, trails and the palace.
    */
   private static List<int[]> meadows(int count) {
      List<double[]> found = new ArrayList<>();
      for (int x = -720; x <= 720; x += 24) {
         for (int z = -720; z <= 720; z += 24) {
            double r = Math.hypot(x, z);
            if (r < 400 || r > 700 || Terrain.shore(x, z) < 30 || Terrain.trail(x, z) < 30) {
               continue;
            }
            double open = 0;
            for (int i = 0; i < 8; i++) {
               open = Math.max(open, Flora.woods(x + (int) Math.round(40 * Math.cos(i * Math.PI / 4)), z + (int) Math.round(40 * Math.sin(i * Math.PI / 4))));
            }
            open = Math.max(open, Flora.woods(x, z));
            found.add(new double[] {x, z, open});
         }
      }
      found.sort(Comparator.comparingDouble(p -> p[2]));
      List<int[]> picked = new ArrayList<>();
      for (double[] p : found) {
         boolean apart = true;
         for (int[] q : picked) {
            apart &= Math.hypot(p[0] - q[0], p[1] - q[1]) > 300;
         }
         if (apart) {
            picked.add(new int[] {(int) p[0], (int) p[1]});
            if (picked.size() == count) {
               break;
            }
         }
      }
      return picked;
   }

   private static View[] views() {
      List<View> v = new ArrayList<>(List.of(
            // each range from outside and from the valley. The game draws 512 blocks, so every view stands within
            // that of the peak it looks at; the whole skyline is judged in the offline renders (tools/RenderView)
            look("mm-frost-from-waste", 520, 60, -1550, 367, 270, -1134),
            look("mm-k-gate-front", -400, 14, 0, -300, 130, 0),
            look("mm-k-gate-close", -335, 5, 12, -304, 122, 0),
            look("mm-k-wall", -385, 20, -130, -290, 125, -60),
            look("mm-k-corner", -300, 30, -300, -209, 135, -209),
            look("mm-k-above", -430, 110, -160, -150, 110, 0),
            look("mm-k-overview", -265, 120, 265, -20, 125, 20),
            look("mm-k-ward-town", 262, 12, 52, 222, 104, 112),
            look("mm-k-ward-walk", 286, 50, 96, 200, 100, 170),
            look("mm-k-ward-north", 60, 14, -262, 120, 104, -222),
            look("mm-k-pit", 194, 16, 192, 171, 96, 171),
            look("mm-k-pit-in", 171, -2, 160, 171, 98, 190),
            look("mm-k-inner-gate", -240, 6, 8, -185, 120, 0),
            look("mm-k-inner-wall", 228, 10, -70, 186, 114, -100),
            look("mm-k-hill", -176, 10, 22, -60, 150, 0),
            look("mm-k-hall", 22, 47, -78, 50, 148, -64),
            look("mm-k-from-meadow", -560, 20, 90, -300, 130, 0),
            camp("mm-k-camp-pass", "pass-gate", 30, 16, 30),
            camp("mm-k-camp-frost", "frost-gate", 30, 16, 30),
            camp("mm-k-camp-ember", "ember-gate", 30, 16, 30),
            camp("mm-k-camp-verdant", "verdant-gate", 30, 16, 30),
            look("mm-frost-from-valley", 270, 50, -760, 367, 270, -1134),
            look("mm-frost-high", 65, 80, -1240, 367, 285, -1134),
            look("mm-west-from-waste", -1560, 60, -600, -1123, 260, -518),
            look("mm-west-from-valley", -760, 50, -300, -1123, 260, -518),
            look("mm-verdant-from-waste", 750, 60, 1500, 648, 230, 1069),
            look("mm-verdant-from-valley", -270, 50, 700, -369, 170, 1012),
            look("mm-ember-from-waste", 1600, 60, -320, 1177, 250, -454),
            look("mm-ember-from-valley", 760, 50, -380, 1177, 260, -454),
            look("mm-ember-cauldron", 1290, 60, -560, 1177, 275, -454),
            // the mountain streams in their own small valleys
            look("mm-stream-frost", -269, 16, -975, -289, 175, -1085),
            look("mm-stream-west", -905, 16, -316, -1060, 150, -355),
            look("mm-stream-verdant", 672, 16, 710, 770, 160, 820),
            look("mm-stream-frost-east", 678, 16, -679, 770, 175, -784),
            // the old kingdom's ruins
            look("mm-r-ruin-tower", 822, 9, 38, 800, 112, 16),
            look("mm-r-ruin-tower-far", 850, 14, 70, 800, 110, 16),
            look("mm-r-ruin-farm", 142, 9, -376, 120, 103, -400),
            look("mm-r-ruin-farm-2", 30, 8, 678, 48, 102, 656),
            look("mm-r-ruin-shrine", 6, 6, 496, -8, 103, 480),
            look("mm-r-ruin-statue", -545, 5, 23, -555, 107, 9),
            look("mm-r-ruin-statue-headless", -34, 5, -469, -45, 109, -483),
            look("mm-r-ruin-statue-broken", 566, 5, 5, 555, 106, -9),
            look("mm-r-ruin-bridge", 528, 7, 183, 528, 101, 161),
            look("mm-r-ruin-bridge-2", 740, 8, 318, 722, 101, 299),
            // the camps after the 2026-12-22 overhaul: each from above and from its side
            camp("mm-r-camp-pass-mouth-above", "pass-mouth", 30, 26, 30),
            camp("mm-r-camp-pass-mouth-side", "pass-mouth", -34, 9, 8),
            camp("mm-r-camp-frost-mouth-above", "frost-mouth", 30, 26, 30),
            camp("mm-r-camp-frost-mouth-side", "frost-mouth", -34, 9, 8),
            camp("mm-r-camp-ember-mouth-above", "ember-mouth", 30, 26, 30),
            camp("mm-r-camp-ember-mouth-side", "ember-mouth", -34, 9, 8),
            camp("mm-r-camp-verdant-mouth-above", "verdant-mouth", 30, 26, 30),
            camp("mm-r-camp-verdant-mouth-side", "verdant-mouth", -34, 9, 8),
            camp("mm-r-camp-pass-foot-above", "pass-foot", 30, 26, 30),
            camp("mm-r-camp-pass-foot-side", "pass-foot", -34, 9, 8),
            camp("mm-r-camp-frost-foot-above", "frost-foot", 30, 26, 30),
            camp("mm-r-camp-frost-foot-side", "frost-foot", -34, 9, 8),
            camp("mm-r-camp-ember-foot-above", "ember-foot", 30, 26, 30),
            camp("mm-r-camp-ember-foot-side", "ember-foot", -34, 9, 8),
            camp("mm-r-camp-verdant-foot-above", "verdant-foot", 30, 26, 30),
            camp("mm-r-camp-verdant-foot-side", "verdant-foot", -34, 9, 8),
            camp("mm-r-camp-pass-edge-above", "pass-edge", 30, 26, 30),
            camp("mm-r-camp-pass-edge-side", "pass-edge", -34, 9, 8),
            camp("mm-r-camp-ember-edge-above", "ember-edge", 30, 26, 30),
            camp("mm-r-camp-ember-edge-side", "ember-edge", -34, 9, 8),
            camp("mm-c-pass-mouth-a", "pass-mouth", 32, 26, 32),
            camp("mm-c-pass-mouth-b", "pass-mouth", -32, 22, -30),
            camp("mm-c-frost-mouth-a", "frost-mouth", 32, 26, 32),
            camp("mm-c-frost-mouth-b", "frost-mouth", -32, 22, -30),
            camp("mm-c-ember-mouth-a", "ember-mouth", 32, 26, 32),
            camp("mm-c-ember-mouth-b", "ember-mouth", -32, 22, -30),
            camp("mm-c-verdant-mouth-a", "verdant-mouth", 32, 26, 32),
            camp("mm-c-verdant-mouth-b", "verdant-mouth", -32, 22, -30),
            camp("mm-c-pass-foot-a", "pass-foot", 32, 26, 32),
            camp("mm-c-pass-foot-b", "pass-foot", -32, 22, -30),
            camp("mm-c-frost-foot-a", "frost-foot", 32, 26, 32),
            camp("mm-c-frost-foot-b", "frost-foot", -32, 22, -30),
            camp("mm-c-ember-foot-a", "ember-foot", 32, 26, 32),
            camp("mm-c-ember-foot-b", "ember-foot", -32, 22, -30),
            camp("mm-c-verdant-foot-a", "verdant-foot", 32, 26, 32),
            camp("mm-c-verdant-foot-b", "verdant-foot", -32, 22, -30),
            camp("mm-c-pass-gate-a", "pass-gate", 32, 26, 32),
            camp("mm-c-pass-gate-b", "pass-gate", -32, 22, -30),
            camp("mm-c-frost-gate-a", "frost-gate", 32, 26, 32),
            camp("mm-c-frost-gate-b", "frost-gate", -32, 22, -30),
            camp("mm-c-ember-gate-a", "ember-gate", 32, 26, 32),
            camp("mm-c-ember-gate-b", "ember-gate", -32, 22, -30),
            camp("mm-c-verdant-gate-a", "verdant-gate", 32, 26, 32),
            camp("mm-c-verdant-gate-b", "verdant-gate", -32, 22, -30),
            camp("mm-z-pass-mouth-a", "pass-mouth", 17, 13, 18),
            camp("mm-z-pass-mouth-b", "pass-mouth", -18, 13, -16),
            camp("mm-z-ember-mouth-a", "ember-mouth", 17, 13, 18),
            camp("mm-z-ember-mouth-b", "ember-mouth", -18, 13, -16),
            camp("mm-z-frost-foot-a", "frost-foot", 17, 13, 18),
            camp("mm-z-frost-foot-b", "frost-foot", -18, 13, -16),
            camp("mm-z-verdant-foot-a", "verdant-foot", 17, 13, 18),
            camp("mm-z-verdant-foot-b", "verdant-foot", -18, 13, -16),
            camp("mm-z-ember-foot-a", "ember-foot", 17, 13, 18),
            camp("mm-z-ember-foot-b", "ember-foot", -18, 13, -16),
            camp("mm-z-pass-foot-a", "pass-foot", 17, 13, 18),
            camp("mm-z-pass-foot-b", "pass-foot", -18, 13, -16),
            camp("mm-z-pass-gate-a", "pass-gate", 17, 13, 18),
            camp("mm-z-pass-gate-b", "pass-gate", -18, 13, -16),
            camp("mm-z-ember-gate-a", "ember-gate", 17, 13, 18),
            camp("mm-z-ember-gate-b", "ember-gate", -18, 13, -16),
            camp("mm-z-verdant-gate-a", "verdant-gate", 17, 13, 18),
            camp("mm-z-verdant-gate-b", "verdant-gate", -18, 13, -16),
            ruin("mm-z-chapel-a", 5, 0, 32, 18, 28),
            ruin("mm-z-chapel-b", 5, 0, -30, 14, -30),
            ruin("mm-z-colossus-a", 5, 1, 34, 18, 20),
            ruin("mm-z-colossus-c", 5, 1, -10, 8, 36),
            ruin("mm-z-farm-0", 1, 0, -20, 11, 18),
            ruin("mm-z-farm-2", 1, 2, 18, 10, -20),
            ruin("mm-z-shrine-0", 2, 0, 11, 6, 10),
            // structures after the 2026-12-22 rework: landmarks, ruins, and what stands by the routes
            ruin("mm-s-chapel-a", 5, 0, 32, 18, 28),
            ruin("mm-s-chapel-b", 5, 0, -30, 14, -30),
            ruin("mm-s-chapel-c", 5, 0, -8, 5, 30),
            ruin("mm-s-colossus-a", 5, 1, 34, 18, 20),
            ruin("mm-s-colossus-b", 5, 1, -24, 9, -26),
            ruin("mm-s-colossus-c", 5, 1, -10, 8, 36),
            ruin("mm-s-aqueduct-a", 5, 2, 26, 13, 24),
            ruin("mm-s-aqueduct-b", 5, 2, -24, 9, -26),
            ruin("mm-s-aqueduct-c", 5, 2, -8, 5, 30),
            ruin("mm-s-gate-a", 5, 3, 26, 13, 24),
            ruin("mm-s-gate-b", 5, 3, -24, 9, -26),
            ruin("mm-s-gate-c", 5, 3, -8, 5, 30),
            ruin("mm-s-tower-0", 0, 0, 17, 9, 15),
            ruin("mm-s-farm-0", 1, 0, -20, 11, 18),
            ruin("mm-s-shrine-0", 2, 0, 11, 6, 10),
            ruin("mm-s-tower-1", 0, 1, 17, 9, 15),
            ruin("mm-s-farm-1", 1, 1, -20, 11, 18),
            ruin("mm-s-shrine-1", 2, 1, 11, 6, 10),
            ruin("mm-s-tower-2", 0, 2, 17, 9, 15),
            ruin("mm-s-farm-2", 1, 2, -20, 11, 18),
            ruin("mm-s-shrine-2", 2, 2, 11, 6, 10),
            ruin("mm-s-statue-0", 3, 0, 9, 7, -11),
            ruin("mm-s-statue-1", 3, 1, -10, 6, 10),
            ruin("mm-s-bridge-0", 4, 0, 14, 8, 15),
            piece("mm-s-way-lookout-0", "lookout", 0, 13, 7, 12),
            piece("mm-s-way-lookout-0", "lookout", 0, -40, 14, -30),
            piece("mm-s-way-lookout-1", "lookout", 1, -12, 6, 13),
            piece("mm-s-way-lamp-2", "lamp", 2, 7, 4, 6),
            piece("mm-s-way-lamp-9", "lamp", 9, -9, 5, 7),
            piece("mm-s-way-brazier-0", "brazier", 0, 12, 6, 3),
            piece("mm-s-way-brazier-8", "brazier", 8, 3, 5, 13),
            piece("mm-s-way-waste-brazier-3", "waste brazier", 3, 8, 5, 7),
            piece("mm-s-way-milestone-1", "milestone", 1, 5, 3, 4),
            piece("mm-s-way-cairn-2", "cairn", 2, 7, 5, 6),
            piece("mm-s-way-signpost-1", "signpost", 1, 7, 4, 6),
            piece("mm-s-way-signpost-6", "signpost", 6, -8, 5, 7),
            piece("mm-s-way-signpost-12", "signpost", 12, 10, 12, -9),
            piece("mm-s-way-signpost-30", "signpost", 30, 6, 4, 6),
            // the routes: the meadow trail, a bridge, the old road near the palace and in the Greywaste
            along("mm-path-meadow-ground", Terrain.EMBER_TRAIL, 600, 3, 660),
            along("mm-path-meadow-above", Terrain.EMBER_TRAIL, 430, 28, 560),
            along("mm-path-bridge", Terrain.EMBER_TRAIL, 500, 7, 528),
            along("mm-path-meadow-frost", Terrain.FROST_TRAIL, 560, 24, 700),
            along("mm-path-road-palace", Terrain.PASS, 325, 6, 400),
            along("mm-path-road-waste-ground", Terrain.EMBER_TRAIL, 2100, 4, 2170),
            along("mm-path-road-waste-above", Terrain.PASS, 2000, 30, 2150),
            look("mm-valley-above-west", -430, 70, 330, -560, 100, 60),
            look("mm-valley-above-north", 120, 70, -380, 330, 100, -600),
            // the redesign's landmarks
            look("mm-ring-north", 262, 14, -590, 208, Terrain.height(208, -624) + 3, -624),
            look("mm-ring-east", 650, 12, 190, 600, Terrain.height(600, 150) + 3, 150),
            look("mm-pond-west", -592, 26, 76, -544, 98, 112),
            look("mm-pond-west-2", -488, 26, 84, -544, 98, 112),
            look("mm-pillars", -290, 40, 880, Terrain.PILLARS_X, Terrain.height(Terrain.PILLARS_X, Terrain.PILLARS_Z) + 20, Terrain.PILLARS_Z)));
      int n = 0;
      // the same three spots as the pictures taken before the redesign (then the most open ground of the valley)
      for (int[] m : new int[][] {{-552, -144}, {-48, -648}, {192, 432}}) {
         n++;
         v.add(look("mm-meadow-" + n + "-ground", m[0], 3, m[1], m[0] - 60, Terrain.height(m[0] - 60, m[1] + 20) + 4, m[1] + 20));
         v.add(look("mm-meadow-" + n + "-above", m[0] + 46, 26, m[1] + 30, m[0], Terrain.height(m[0], m[1]), m[1]));
      }
      // and the most open ground as the land is now
      n = 0;
      for (int[] m : meadows(2)) {
         n++;
         v.add(look("mm-open-" + n + "-ground", m[0], 3, m[1], m[0] - 60, Terrain.height(m[0] - 60, m[1] + 20) + 4, m[1] + 20));
         v.add(look("mm-open-" + n + "-above", m[0] + 46, 26, m[1] + 30, m[0], Terrain.height(m[0], m[1]), m[1]));
      }
      String[] only = System.getProperty("hollowcrown.shots.only", "").split(",", -1);
      return v.stream().filter(view -> Arrays.stream(only).anyMatch(view.name::startsWith)).toArray(View[]::new);
   }

   private static final View[] VIEWS = views();

   private boolean worldStarted, done;
   private int titleTicks, waitTicks, worldTicks, t, view;

   @SubscribeEvent
   public void onTick(ClientTickEvent.Post event) {
      Minecraft mc = Minecraft.getInstance();
      if (!this.worldStarted) {
         if (mc.getOverlay() == null && mc.level == null && ++this.titleTicks == 100) {
            this.worldStarted = true;
            mc.options.pauseOnLostFocus = false;
            mc.getWindow().setWindowed(1600, 900);
            this.startWorld(mc);
         }
         return;
      }
      if (this.done) {
         return;
      }
      if (mc.level == null || mc.player == null || mc.getSingleplayerServer() == null || mc.screen instanceof LevelLoadingScreen) {
         if (++this.waitTicks > 20 * 400) {
            HollowCrown.LOG.error("[terrain shots] the world did not load");
            this.done = true;
            mc.stop();
         }
         return;
      }
      if (++this.worldTicks < 60) {
         return;
      }
      var server = mc.getSingleplayerServer();
      if (this.view >= VIEWS.length) {
         this.done = true;
         HollowCrown.LOG.info("[terrain shots] done");
         mc.stop();
         return;
      }
      View view = VIEWS[this.view];
      int phase = this.t++, wait = view.ticks();
      // the owner may be at the computer: a click or a key must not pause the run, turn the camera or hold the cursor
      if (mc.screen != null) {
         mc.setScreen(null);
      }
      mc.mouseHandler.releaseMouse();
      if (phase > 0) {
         mc.player.setYRot(view.yaw);
         mc.player.setXRot(view.pitch);
         mc.player.yRotO = view.yaw;
         mc.player.xRotO = view.pitch;
         mc.player.setDeltaMovement(0, 0, 0);
      }
      if (phase == 0) {
         mc.options.hideGui = true;
         mc.options.renderDistance().set(32);
         server.execute(() -> {
            ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
            ServerLevel level = server.overworld();
            level.setDayTime(view.name.contains("meadow") ? 3000 : 5000);
            level.setWeatherParameters(100000, 0, false, false);
            server.getGameRules().getRule(GameRules.RULE_DAYLIGHT).set(false, server);
            player.getAbilities().flying = true;
            player.onUpdateAbilities();
            player.teleportTo(level, view.x, view.y, view.z, Set.of(), view.yaw, view.pitch);
         });
      } else if (phase == wait - 5) {
         String name = "hc-" + view.name + ".png";
         Screenshot.grab(mc.gameDirectory, name, mc.getMainRenderTarget(), msg -> HollowCrown.LOG.info("[terrain shots] {} at {} {} {}", name, (int) view.x, (int) view.y, (int) view.z));
      } else if (phase >= wait - 1) {
         this.view++;
         this.t = 0;
      }
   }

   private void startWorld(Minecraft mc) {
      Path saves = mc.gameDirectory.toPath().resolve("saves").resolve(WORLD);
      if (Files.exists(saves)) {
         try (Stream<Path> walk = Files.walk(saves)) {
            walk.sorted(Comparator.reverseOrder()).forEach(p -> p.toFile().delete());
         } catch (IOException e) {
            HollowCrown.LOG.warn("[terrain shots] could not clear the old world", e);
         }
      }
      LevelSettings settings = new LevelSettings(WORLD, GameType.CREATIVE, false, Difficulty.PEACEFUL, true, new GameRules(), WorldDataConfiguration.DEFAULT);
      mc.createWorldOpenFlows().createFreshLevel(WORLD, settings, new WorldOptions(Long.getLong("hollowcrown.seed", 1L), false, false),
            registries -> registries.lookupOrThrow(Registries.WORLD_PRESET).getOrThrow(WorldPresets.NORMAL).value().createWorldDimensions(), new TitleScreen());
   }
}
