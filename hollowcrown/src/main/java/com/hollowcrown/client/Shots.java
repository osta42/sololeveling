package com.hollowcrown.client;

import com.hollowcrown.HollowCrown;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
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
 * The screenshot run (gradle --offline :hollowcrown:runShotsClient): opens a normal world, flies to fixed views of
 * the region, saves hollowcrown/run/shots/screenshots/hc-*.png and quits. Only with -Dhollowcrown.shots=true.
 */
public final class Shots {
   private static final String WORLD = "hollowcrown-shots";
   /** -Dhollowcrown.shots.saved=<folder>: a world already in the game's saves to open instead of a new one. Use a copy: the run changes it. */
   private static final String SAVED = System.getProperty("hollowcrown.shots.saved", "");
   /** Ticks at each view before its picture: time for the chunks to be made and drawn. */
   private static final int WAIT = Integer.getInteger("hollowcrown.shots.wait", 700);
   /** -Dhollowcrown.shots.land=true: each view waits for its land before the clock goes on (-Pland). */
   private static final boolean LAND = Boolean.getBoolean("hollowcrown.shots.land");
      /** -Dhollowcrown.shots.fps=true: log the frame rate over the second half of each view (the pack run). */
      private static final boolean FPS = Boolean.getBoolean("hollowcrown.shots.fps");
      private long fpsSum;
      private int fpsCount, fpsMin = Integer.MAX_VALUE;

   /** `y` is blocks above the ground at x, z when `above` is set, otherwise the y itself. */
   private record View(String name, double x, double y, double z, boolean above, float yaw, float pitch) {
      double eyeY() {
         return this.above ? com.hollowcrown.Terrain.height((int) this.x, (int) this.z) + this.y : this.y;
      }
   }

   /** The pitch a view is taken at, where the camera had to rise out of a tree. */
   private static final java.util.Map<String, Float> PITCH = new java.util.concurrent.ConcurrentHashMap<>();

   private static float pitchOf(View view) {
      return PITCH.getOrDefault(view.name, view.pitch);
   }

   /** A view from a point on one of the four routes, `r` blocks from the centre. */
   private static View onRoute(String name, int route, double r, double up, float yaw, float pitch) {
      double a = com.hollowcrown.Terrain.routeAngle(route, r);
      return new View(name, r * Math.cos(a), up, r * Math.sin(a), true, yaw, pitch);
   }

   /** A view from x, up, z (up is blocks above the ground there) towards the point tx, ty, tz. */
   private static View look(String name, double x, double up, double z, double tx, double ty, double tz) {
      double eye = com.hollowcrown.Terrain.height((int) x, (int) z) + up, dx = tx - x, dz = tz - z;
      float yaw = (float) Math.toDegrees(Math.atan2(-dx, dz));
      float pitch = (float) -Math.toDegrees(Math.atan2(ty - eye, Math.sqrt(dx * dx + dz * dz)));
      return new View(name, x, up, z, true, yaw, pitch);
   }

   // yaw: 0 looks south (+z), 90 west, 180 north, -90 east
   // pitch: below 0 looks UP, above 0 looks down
   private static final View[] ALL_VIEWS = {
         new View("valley-from-south", 0, 300, 700, false, 180, 30),
         new View("valley-forest", -430, 4, 40, true, -90, -4),
         new View("palace-west-gate", -352, 12, 6, true, -90, 4),
         // the palace
         look("castle-gate-far", -400, 30, 40, -300, 140, 0),
         look("castle-wall-far", -420, 40, -160, -290, 135, -120),
         look("castle-corner-far", -335, 45, -335, -209, 145, -209),
         look("castle-from-inside", -200, 10, 40, -296, 135, 0),
         look("castle-above", -470, 130, -130, -296, 130, -10),
         look("castle-spire", -175, 40, 95, 0, 180, 0),
         look("citadel-meadow-south", 40, 10, 250, 0, 130, 60), look("citadel-meadow-brook", 215, 14, 50, 100, 112, 19), look("citadel-meadow-sw", -170, 35, 190, 0, 135, 30), look("citadel-meadow-ne", 180, 40, -170, 0, 135, 0), look("citadel-meadow-foot", 125, 8, 125, 60, 112, 60), look("citadel-meadow-road", 228, 6, -40, 232, 102, 60),
         look("citadel-wall-west", -102, 30, 40, -70, 136, 62), look("citadel-wall-east", 98, 28, 46, 70, 136, 62), look("citadel-wall-close", -82, 25, 82, -75, 128, 62), look("citadel-wall-north", -40, 34, -75, -40, 140, -40),
         look("citadel-chest-chapel", 0, 87, -30, 0, 185, -44), look("citadel-chest-library", 0, 64, -17, 6, 161, -23), look("citadel-loft-gate", 17, 54, 122, 10, 152, 118), look("citadel-loft-herb", -52, 84, 112, -64, 182, 104), look("citadel-loft-map", 19, 119, 19, 14, 218, 14), look("citadel-vault", 0, 10, 8, 0, 108, -4), look("citadel-liftpad", 0, 24, -8, 0, 121, -16), look("citadel-library-aisle", 0, 55, -17, 12, 153, -21),
         look("citadel-depth-tower", 44, 52, 152, 14, 158, 120), look("citadel-depth-roof", -104, 62, 20, -62, 162, 34), look("citadel-depth-spire", 62, 150, 72, 0, 258, 0), look("citadel-depth-apse", 10, 50, -92, 0, 175, -40),
         look("citadel-library-low", 0, 46, 13, 0, 158, -18), look("citadel-library-high", 11, 63, 11, -14, 150, -14),
         look("citadel-front", 0, 45, 255, 0, 195, 30),
         look("citadel-far", -230, 60, 265, 0, 190, 20),
         look("citadel-day", 205, 115, 225, 0, 170, 35),
         look("citadel-east", 235, 40, 45, 0, 175, 30),
         look("citadel-north", -70, 55, -225, 0, 185, 0),
         look("citadel-gate", 0, 24, 168, 0, 150, 110),
         look("citadel-court", 0, 23, 92, 0, 185, 20),
         look("citadel-above", 0, 320, 150, 0, 130, 45),
         look("citadel-hall", 0, 24, 20, 0, 127, -12),
         look("citadel-library", 0, 48, 14, 0, 150, -20),
         look("citadel-chapel", 0, 90, 16, 0, 200, -34),
         look("citadel-throne", 0, 121, 13, 0, 222, -10),
         look("citadel-corridor", -32, 23, 42, -32, 123, 14),
         look("citadel-room", -37, 23, 29, -60, 123, 26),
         look("citadel-conservatory", 70, 23, 112, 70, 124, 96),
         look("citadel-stair", 0, 26, 40, 8, 136, 22),
         look("citadel-lab", 38, 33, 28, 60, 132, 28),
         look("citadel-dining", -38, 23, 88, -62, 122, 87),
         look("citadel-bell", 7, 143, 9, 0, 247, 2),
         look("citadel-quarters", 0, 71, 6, 0, 171, -8),
         look("citadel-reception", 38, 23, 18, 60, 122, 18),
         look("citadel-gallery", 20, 58, 0, -10, 150, 0),
         look("citadel-flight", -32, 23, 13, -31, 124, 24),
         look("citadel-grandstair", 3, 24, 41, 8, 132, 28),
         look("citadel-crag", 150, 12, 150, 60, 125, 60),
         look("citadel-doors", -31, 23, 68, -36, 122, 62), look("citadel-doors-in", -50, 23, 64, -35, 122, 62),
         look("keep-far", -235, 34, 70, 0, 140, 0),
         look("keep-gate", -152, 16, 22, -100, 128, 0),
         look("keep-corner", -172, 44, -172, -96, 140, -96),
         look("keep-above", -190, 125, -125, 0, 125, 0),
         look("keep-court", -34, 12, 34, 0, 165, 0),
         look("keep-court-range", 30, 14, 30, -42, 125, -10),
         look("keep-entrance-hall", -93, 11, 3, -52, 111, -3),
         look("keep-corridor", -48, 11, 30, -48, 111, -40),
         look("keep-stair", -49, 11, 3, -45, 113, -14),
         look("keep-room", -93, 12, 21, -56, 110, 50),
         look("keep-corner-room", -57, 12, -57, -94, 113, -94),
         look("keep-great-room", -93, 24, -13, -56, 130, 14),
         look("keep-upper-corridor", -48, 23, 30, -48, 122, -40),
         look("keep-top-room", -93, 35, -48, -58, 134, -22),
         look("keep-roofs", -60, 62, -60, 40, 140, 40),
         look("palace-gate-front", -336, 12, 0, -300, 120, 0),
         look("palace-gate-side", -345, 16, 52, -302, 118, 0),
         look("palace-gate-close", -324, 4, 10, -304, 116, 0),
         look("palace-wall", -338, 14, -40, -270, 112, -140),
         look("palace-corner-tower", -262, 22, -262, -209, 122, -209),
         look("palace-from-above", -390, 75, -70, -296, 112, -10),
         look("palace-inside-wall", -248, 8, 30, -296, 112, -10),
         look("palace-avenue", -272, 6, 0, -185, 110, 0),
         look("palace-inner-arch", -222, 5, 9, -185, 111, 0),
         look("palace-re-colonnade", -212, 7, -58, -176, 105, -52),
         look("palace-hill-from-arch", -172, 8, 0, -60, 150, 0),
         look("palace-hill-stair", -160, 20, 34, -90, 140, 0),
         look("palace-hill-walls", -196, 30, 70, -70, 140, 30),
         look("palace-tier-garden", -100, 17, -104, -60, 114, -131),
         look("palace-re-hall-front", 22, 47, -78, 50, 148, -64),
         look("palace-hall-inside", 54, 39, -64, 93, 143, -64),
         look("palace-hall-side", 80, 50, -22, 72, 146, -64),
         look("palace-hall-ruined", -112, 60, -108, -72, 140, -64),
         look("palace-summit-view", -56, 76, 6, -300, 112, 0),
         look("palace-garden-water", 136, 16, 136, 171, 101, 171),
         look("palace-garden-dry", -132, 12, -160, -171, 102, -171),
         look("palace-ruin", 212, 12, -72, 245, 103, -95),
         look("palace-re-overview", -255, 88, 255, -20, 118, 20),
         look("palace-re-overview-south", 0, 86, 345, 0, 125, 0),
         new View("great-lake", 520, 60, 40, true, 180, 22),
         new View("river", -330, 30, 560, true, 150, 25),
         new View("greywaste-camp", -2228, 9, 10, true, -90, 6),
         new View("greywaste-signpost", -2462, 6, 5, true, -90, 0),
         new View("edge-ash-meets-seed", 2940, 60, 0, true, -90, 30),
         new View("mtn-north-from-waste", 0, 30, -1680, true, 0, -14),
         new View("mtn-north-from-valley", 0, 40, -520, true, 180, -16),
         onRoute("mtn-north-switchbacks", com.hollowcrown.Terrain.FROST_TRAIL, 1010, 30, 180, 4),
         new View("mtn-east-from-waste", 1680, 30, 0, true, 90, -14),
         new View("mtn-east-from-valley", 520, 40, 60, true, -90, -14),
         onRoute("mtn-east-ravine", com.hollowcrown.Terrain.EMBER_TRAIL, 1250, 8, 90, -12),
         new View("mtn-south-from-waste", 0, 30, 1680, true, 180, -12),
         new View("mtn-south-from-valley", 0, 40, 520, true, 0, -12),
         onRoute("mtn-south-trail", com.hollowcrown.Terrain.VERDANT_TRAIL, 1250, 30, 180, 0),
         new View("mtn-west-from-waste", -1700, 30, 0, true, -90, -12),
         new View("mtn-west-from-valley", -520, 40, 0, true, 90, -14),
         onRoute("mtn-royal-pass-inside", com.hollowcrown.Terrain.PASS, 1250, 14, -90, -6),
         // far views, for a run with Distant Horizons in run/shots/mods (-Ponly=far -Pwait=1600): the range from the
         // palace gates and from above the palace, and from out in the Greywaste
         new View("far-crown-from-above", 0, 420, 0, false, 180, 12),
         new View("far-north-gate", 0, 30, -330, true, 180, -8),
         new View("far-east-gate", 330, 30, 0, true, -90, -8),
         new View("far-south-gate", 0, 30, 330, true, 0, -8),
         new View("far-west-gate", -330, 30, 0, true, 90, -8),
         new View("far-crown-again", 0, 420, 0, false, 180, 12),
         new View("far-from-west-waste", -2300, 40, 0, true, -90, -5),
         // the environment (-Ponly=env): each region close up and from a little above
         new View("env-valley-forest", -480, 5, 120, true, -90, 2),
         new View("env-valley-above", -480, 42, 210, true, 180, 24),
         new View("env-valley-lake", 420, 22, -40, true, -145, 14),
         new View("env-valley-frost-edge", 0, 18, -690, true, 180, 0),
         new View("env-valley-ember-edge", 690, 18, 60, true, -90, 0),
         new View("env-north-foot", 60, 12, -1570, true, 0, -12),
         new View("env-north-slope", 150, 40, -1180, true, 170, 14),
         new View("env-east-from-waste", 1700, 30, 100, true, 90, -10),
         onRoute("env-east-ravine", com.hollowcrown.Terrain.EMBER_TRAIL, 1200, 6, 90, -14),
         new View("env-south-slope", 60, 36, 1450, true, 180, -4),
         new View("env-south-falls", 185, 45, 740, true, -21, -22),
         new View("env-south-falls-pools", 300, 30, 880, true, 105, 8),
         new View("env-south-forest", 140, 9, 1290, true, 20, -8),
         new View("env-west-foot", -1570, 22, 260, true, -90, -8),
         new View("env-waste", 1900, 7, 500, true, -60, 2),
         new View("env-waste-above", 1900, 40, 430, true, 0, 26),
         // the first built camp (-Ponly=camp): as generated, then held by an undead garrison, then secured
         camp("camp-1-approach", 7, 14, 46, 0, 4, 0),
         camp("camp-1-above", 34, 40, 38, 0, 0, -2),
         camp("camp-1-gate", 3, 3, 25, 0, 5, 12),
         camp("camp-1-inside", -4, 3, 12, 0, 4, 0),
         camp("camp-1-waygate", 3, 2, 8, 0, 4, 0),
         camp("camp-1-tents", 4, 3, 2, -9, 2, 3),
         camp("camp-1-command-tent", 2, 3, -2, 0, 3, -10),
         camp("camp-1-breach", -20, 6, -22, -11, 3, -11),
         camp("camp-2-dressed-approach", 7, 14, 46, 0, 4, 0),
         camp("camp-2-dressed-gate", 3, 3, 25, 0, 5, 12),
         camp("camp-2-dressed-inside", -4, 3, 12, 0, 4, 0),
         camp("camp-3-secured-waygate", 3, 2, 8, 0, 4, 0),
         camp("camp-3-secured-inside", -4, 3, 12, 0, 4, 0),
         camp("camp-3-secured-dusk", 7, 14, 46, 0, 4, 0),
         camp("camp-3-secured-waygate-dusk", 3, 2, 8, 0, 4, 0),
         // enchanted gear for item effect mods: a sword in hand, drops and an armour stand on the camp's avenue
         camp("enchant-settle", 2, 2, 15, 0, 1.2, 10), // a fresh pack world teleports the hunter on first join
         camp("enchant-day", 2, 2, 15, 0, 1.2, 10),
         camp("enchant-dusk", 2, 2, 15, 0, 1.2, 10),
         // the six grade frames on graded Silent Gear materials (needs Silent Gear Expansion: whole-pack run only)
         camp("tooltips-grades", 2, 2, 15, 0, 1.2, 10),
         // whole-pack checks of Solo Leveling's Spire and raids, driven by its commands (see SCRIPTS): -Ponly=spire,raid
         new View("spire-arrive", 0, 0, 0, false, 0, 0),
         new View("spire-floor-01", 0, 0, 0, false, 0, 0), new View("spire-floor-10", 0, 0, 0, false, 0, 0),
         new View("spire-floor-20", 0, 0, 0, false, 0, 0), new View("spire-floor-30", 0, 0, 0, false, 0, 0), new View("spire-hall", 0, 0, 0, false, 0, 0), new View("gear-balance", 0, 0, 0, false, 0, 0),
         // a real found dungeon, start to finish: -Ponly=raid-real (the nearest mineshaft, entered, its monsters killed in the hunter's name)
         new View("raid-real-0-out", 0, 0, 0, false, 0, 0), new View("raid-real-1-find", 0, 0, 0, false, 0, 0), new View("raid-real-2-enter", 0, 0, 0, false, 0, 0), new View("raid-real-3-kill", 0, 0, 0, false, 0, 0),
         new View("raid-real-4-kill", 0, 0, 0, false, 0, 0), new View("raid-real-5-kill", 0, 0, 0, false, 0, 0), new View("raid-real-6-end", 0, 0, 0, false, 0, 0),
         // camps for real: -Ponly=camp-real (go to a camp, travel by the map's rule, die and rise at a camp, travel mounted)
         new View("camp-real-1-go", 0, 0, 0, false, 0, 0), new View("camp-real-2-travel", 0, 0, 0, false, 0, 0), new View("camp-real-3-die", 0, 0, 0, false, 0, 0),
         new View("camp-real-4-rise", 0, 0, 0, false, 0, 0), new View("camp-real-5-ride", 0, 0, 0, false, 0, 0), new View("camp-real-6-rode", 0, 0, 0, false, 0, 0),
         // our other mods in the whole pack: -Ponly=mods-real (Saint's Dragons summoned and ridden, Arcane Glow at night)
         new View("mods-real-1-dragons", 0, 0, 0, false, 0, 0), new View("mods-real-2-ride", 0, 0, 0, false, 0, 0), new View("mods-real-3-glow", 0, 0, 0, false, 0, 0),
         new View("every-00", 0, 0, 0, false, 0, 0),
         new View("every-01", 0, 0, 0, false, 0, 0),
         new View("every-02", 0, 0, 0, false, 0, 0),
         new View("every-03", 0, 0, 0, false, 0, 0),
         new View("every-04", 0, 0, 0, false, 0, 0),
         new View("every-05", 0, 0, 0, false, 0, 0),
         new View("every-06", 0, 0, 0, false, 0, 0),
         new View("every-07", 0, 0, 0, false, 0, 0),
         new View("every-08", 0, 0, 0, false, 0, 0),
         new View("every-09", 0, 0, 0, false, 0, 0),
         new View("every-10", 0, 0, 0, false, 0, 0),
         new View("every-11", 0, 0, 0, false, 0, 0),
         new View("every-12", 0, 0, 0, false, 0, 0),
         new View("every-13", 0, 0, 0, false, 0, 0),
         new View("every-14", 0, 0, 0, false, 0, 0),
         new View("every-15", 0, 0, 0, false, 0, 0),
         new View("every-16", 0, 0, 0, false, 0, 0),
         new View("every-17", 0, 0, 0, false, 0, 0),
         new View("every-18", 0, 0, 0, false, 0, 0),
         new View("every-19", 0, 0, 0, false, 0, 0),
         new View("every-20", 0, 0, 0, false, 0, 0),
         new View("every-21", 0, 0, 0, false, 0, 0),
         new View("every-22", 0, 0, 0, false, 0, 0),
         new View("every-23", 0, 0, 0, false, 0, 0),
         new View("every-24", 0, 0, 0, false, 0, 0),
         new View("every-25", 0, 0, 0, false, 0, 0),
         new View("every-26", 0, 0, 0, false, 0, 0),
         new View("every-27", 0, 0, 0, false, 0, 0),
         new View("every-28", 0, 0, 0, false, 0, 0),
         new View("every-29", 0, 0, 0, false, 0, 0),
         new View("every-30", 0, 0, 0, false, 0, 0),
         new View("every-31", 0, 0, 0, false, 0, 0),
         new View("every-32", 0, 0, 0, false, 0, 0),
         new View("rooms-1-ward", 0, 0, 0, false, 0, 0), new View("rooms-2-kill", 0, 0, 0, false, 0, 0), new View("rooms-3-again", 0, 0, 0, false, 0, 0), new View("rooms-4-lab", 0, 0, 0, false, 0, 0), new View("rooms-5-range", 0, 0, 0, false, 0, 0),
         new View("clear-1-chest", 0, 0, 0, false, 0, 0), new View("clear-2-boss", 0, 0, 0, false, 0, 0), new View("clear-3-kill", 0, 0, 0, false, 0, 0), new View("clear-4-again", 0, 0, 0, false, 0, 0),
         new View("fight-1-causeway", 0, 0, 0, false, 0, 0), new View("fight-2-courtyard", 0, 0, 0, false, 0, 0), new View("fight-3-hall", 0, 0, 0, false, 0, 0), new View("fight-4-library", 0, 0, 0, false, 0, 0), new View("fight-5-chapel", 0, 0, 0, false, 0, 0), new View("fight-6-throne", 0, 0, 0, false, 0, 0), new View("fight-7-kill", 0, 0, 0, false, 0, 0), new View("fight-8-again", 0, 0, 0, false, 0, 0),
         new View("boss-1-causeway-a", 0, 0, 0, false, 0, 0), new View("boss-1-causeway-b", 0, 0, 0, false, 0, 0),
         new View("boss-2-courtyard-a", 0, 0, 0, false, 0, 0), new View("boss-2-courtyard-b", 0, 0, 0, false, 0, 0),
         new View("boss-3-hall-a", 0, 0, 0, false, 0, 0), new View("boss-3-hall-b", 0, 0, 0, false, 0, 0),
         new View("boss-4-library-a", 0, 0, 0, false, 0, 0), new View("boss-4-library-b", 0, 0, 0, false, 0, 0),
         new View("boss-5-chapel-a", 0, 0, 0, false, 0, 0), new View("boss-5-chapel-b", 0, 0, 0, false, 0, 0),
         new View("boss-6-throne-a", 0, 0, 0, false, 0, 0), new View("boss-6-throne-b", 0, 0, 0, false, 0, 0),
         new View("spire-fallen", 0, 0, 0, false, 0, 0), new View("raid-entered", 0, 0, 0, false, 0, 0),
         new View("raid-cleared", 0, 0, 0, false, 0, 0)};

   /** Read from the client thread, since the server thread may be stuck: how far the overworld chunks round 0, 0 have got. */
   private static void chunkStates(net.minecraft.server.MinecraftServer server, String view, int phase) {
      try {
         net.minecraft.server.level.ChunkMap map = server.overworld().getChunkSource().chunkMap;
         java.lang.reflect.Method visible = net.minecraft.server.level.ChunkMap.class.getDeclaredMethod("getVisibleChunkIfPresent", long.class);
         visible.setAccessible(true);
         StringBuilder out = new StringBuilder();
         for (int cz = -2; cz <= 2; cz++) {
            for (int cx = -2; cx <= 2; cx++) {
               net.minecraft.server.level.ChunkHolder holder = (net.minecraft.server.level.ChunkHolder) visible.invoke(map, net.minecraft.world.level.ChunkPos.asLong(cx, cz));
               if (holder == null) {
                  out.append("- ");
               } else {
                  net.minecraft.world.level.chunk.status.ChunkStatus status = holder.getLatestStatus();
                  out.append(status == null ? "none" : status.getName().replace("minecraft:", "")).append('/').append(holder.getTicketLevel()).append(' ');
               }
            }
            out.append("| ");
         }
         HollowCrown.LOG.info("[hollowcrown shots] {} t{} overworld chunks -2..2 (status/ticket): {} loaded={}", view, phase, out, map.size());
      } catch (ReflectiveOperationException | RuntimeException e) {
         HollowCrown.LOG.info("[hollowcrown shots] chunk states not readable: {}", e.toString());
      }
   }

   /** Commands run at the start of a scripted view; such a view leaves the hunter where the commands put them. */
   private static final java.util.Map<String, String[]> SCRIPTS = scripts(
      // the Choirmaster waiting, his voices by day and by night, and one of them from near by (tools/choir-fight-views.txt)
      "ch-fight-1-waits", new String[]{"difficulty normal", "time set 5000", "gamemode creative @p", "tp @p -113.5 112 750.5 105 14"},
      "ch-fight-2-sings", new String[]{"damage @e[tag=hc_lord_choir-steps,limit=1] 5 minecraft:player_attack by @p"},
      "ch-fight-3-night", new String[]{"time set midnight"},
      "ch-fight-4-near", new String[]{"tp @p -130.5 104 748.5 90 0"},
      "ch-fight-5-voice", new String[]{"time set 5000", "tp @p -131.5 107 758.5 45 0"},
      "spire-floor-01", new String[]{"difficulty normal", "system spire", "system spire floor @p 0", "system spire enter @p 1"},
      "spire-floor-10", new String[]{"system spire leave @p", "system spire floor @p 9", "system spire enter @p 10"},
      "spire-floor-20", new String[]{"system spire leave @p", "system spire floor @p 19", "system spire enter @p 20"},
      "spire-floor-30", new String[]{"system spire leave @p", "system spire floor @p 29", "system spire enter @p 30"},
      "spire-arrive", new String[]{"system spire", "execute in minecraft:overworld run tp @p 0.5 176 6.5"},
      "spire-hall", new String[]{"system spire leave @p"},
      "gear-balance", new String[]{"system balance gear"},
      // out to the start band first: no other mod's structure stands inside the Crown's region
      "raid-real-0-out", new String[]{"difficulty normal", "gamemode creative @p", "system spire leave @p", "system raid @p leave", "execute in minecraft:overworld run tp @p -9769.5 140 -11416.5"}, // over the mineshaft the outward scan found from the start band (seed 1, -Pstructures)
      "raid-real-1-find", new String[]{"system raid @p near"},
      "raid-real-2-enter", new String[]{"system raid @p status", "system raid @p enter", "system raid @p status"},
      "raid-real-3-kill", new String[]{"system raid @p status", Shots.KILL},
      "raid-real-4-kill", new String[]{"system raid @p status", Shots.KILL},
      "raid-real-5-kill", new String[]{"system raid @p status", Shots.KILL},
      "raid-real-6-end", new String[]{"system raid @p status"},
      "mods-real-1-dragons", new String[]{"gamemode creative @p", "system spire leave @p", "system raid @p leave", "camp secure all", "camp go @p 0", "time set noon", "weather clear",
         "execute at @p run summon saintsdragons:raevyx ^-9 ^1 ^9", "execute at @p run summon saintsdragons:stegonaut ^-5 ^1 ^10", "execute at @p run summon saintsdragons:cindervane ^-1 ^1 ^11",
         "execute at @p run summon saintsdragons:varasuchus ^3 ^1 ^10", "execute at @p run summon saintsdragons:ignivorus ^7 ^1 ^9", "execute at @p run summon saintsdragons:volitans ^11 ^1 ^8",
         "execute at @p run summon saintsdragons:atroxiia ^-13 ^1 ^8", "execute as @e[distance=..40] if entity @s[type=!minecraft:player] run data merge entity @s {NoAI:1b}"},
      "mods-real-2-ride", new String[]{"execute as @e[distance=..40] if entity @s[type=!minecraft:player] run data merge entity @s {NoAI:0b}",
         "execute at @p run ride @p mount @e[type=saintsdragons:raevyx,limit=1,sort=nearest]", "camp where @p 0"},
      "mods-real-3-glow", new String[]{"camp where @p 0", "ride @p dismount", "time set midnight", "item replace entity @p weapon.mainhand with minecraft:diamond_sword[minecraft:enchantments={levels:{\"minecraft:sharpness\":5}}]"},
      "camp-real-1-go", new String[]{"difficulty normal", "gamemode creative @p", "system spire leave @p", "system raid @p leave", "camp secure all", "camp go @p 0", "camp where @p 0"},
      "camp-real-2-travel", new String[]{"camp where @p 0", "camp travel @p 1", "camp where @p 0"},
      "camp-real-3-die", new String[]{"camp where @p 0", "gamemode survival @p", "kill @p", "camp choose @p 0"},
      "camp-real-4-rise", new String[]{"camp where @p 0"},
      "camp-real-5-ride", new String[]{"gamemode creative @p", "execute at @p run summon minecraft:horse ~1 ~ ~ {Tame:1b,SaddleItem:{id:\"minecraft:saddle\",count:1}}",
         "execute at @p run ride @p mount @e[type=minecraft:horse,limit=1,sort=nearest]", "camp where @p 0", "camp travel @p 1"},
      "camp-real-6-rode", new String[]{"camp where @p 0"},
      // the real fights (-Ponly=fight): the hunter walks up, the boss appears by itself; the last is killed and its chest and the cleared mark are seen
      // -Ponly=clear: a worldgen chest holds its loot table; a boss appears, is killed, leaves its chest and the cleared mark, and does not come back
      // -Ponly=rooms: a section's company appears when the hunter walks in, is killed, and does not come back; two more sections
      // -Ponly=every: into each room section in turn; the log says how many of its company found a place
      "every-00", new String[]{"gamerule doMobSpawning false", "time set 6000", "gamemode creative @p", "execute in minecraft:overworld run tp @p -45.5 121 28.5 180 5"},
      "every-01", new String[]{"execute in minecraft:overworld run tp @p -45.5 131 28.5 180 5"},
      "every-02", new String[]{"execute in minecraft:overworld run tp @p -45.5 141 28.5 180 5"},
      "every-03", new String[]{"execute in minecraft:overworld run tp @p -45.5 151 28.5 180 5"},
      "every-04", new String[]{"execute in minecraft:overworld run tp @p -51.5 121 62.5 180 5"},
      "every-05", new String[]{"execute in minecraft:overworld run tp @p -51.5 131 62.5 180 5"},
      "every-06", new String[]{"execute in minecraft:overworld run tp @p -51.5 141 62.5 180 5"},
      "every-07", new String[]{"execute in minecraft:overworld run tp @p -46.5 121 93.5 180 5"},
      "every-08", new String[]{"execute in minecraft:overworld run tp @p -46.5 131 93.5 180 5"},
      "every-09", new String[]{"execute in minecraft:overworld run tp @p 45.5 121 28.5 180 5"},
      "every-10", new String[]{"execute in minecraft:overworld run tp @p 45.5 131 28.5 180 5"},
      "every-11", new String[]{"execute in minecraft:overworld run tp @p 45.5 141 28.5 180 5"},
      "every-12", new String[]{"execute in minecraft:overworld run tp @p 45.5 151 28.5 180 5"},
      "every-13", new String[]{"execute in minecraft:overworld run tp @p 51.5 121 61.5 180 5"},
      "every-14", new String[]{"execute in minecraft:overworld run tp @p 51.5 131 61.5 180 5"},
      "every-15", new String[]{"execute in minecraft:overworld run tp @p 51.5 141 61.5 180 5"},
      "every-16", new String[]{"execute in minecraft:overworld run tp @p 44.5 121 90.5 180 5"},
      "every-17", new String[]{"execute in minecraft:overworld run tp @p 44.5 131 90.5 180 5"},
      "every-18", new String[]{"execute in minecraft:overworld run tp @p 0.5 121 104.5 180 5"},
      "every-19", new String[]{"execute in minecraft:overworld run tp @p 0.5 131 104.5 180 5"},
      "every-20", new String[]{"execute in minecraft:overworld run tp @p 0.5 121 114.5 180 5"},
      "every-21", new String[]{"execute in minecraft:overworld run tp @p -39.5 121 -26.5 180 5"},
      "every-22", new String[]{"execute in minecraft:overworld run tp @p -39.5 131 -26.5 180 5"},
      "every-23", new String[]{"execute in minecraft:overworld run tp @p -39.5 141 -26.5 180 5"},
      "every-24", new String[]{"execute in minecraft:overworld run tp @p -39.5 151 -26.5 180 5"},
      "every-25", new String[]{"execute in minecraft:overworld run tp @p -39.5 161 -26.5 180 5"},
      "every-26", new String[]{"execute in minecraft:overworld run tp @p 39.5 121 -25.5 180 5"},
      "every-27", new String[]{"execute in minecraft:overworld run tp @p 39.5 131 -25.5 180 5"},
      "every-28", new String[]{"execute in minecraft:overworld run tp @p 39.5 141 -25.5 180 5"},
      "every-29", new String[]{"execute in minecraft:overworld run tp @p 39.5 151 -25.5 180 5"},
      "every-30", new String[]{"execute in minecraft:overworld run tp @p 10.5 169 0.5 180 5"},
      "every-31", new String[]{"execute in minecraft:overworld run tp @p 10.5 177 0.5 180 5"},
      "every-32", new String[]{"execute in minecraft:overworld run tp @p 5.5 241 3.5 180 5"},
      "rooms-1-ward", new String[]{"gamerule doMobSpawning false", "time set 6000", "gamemode creative @p", "execute in minecraft:overworld run tp @p -32.5 121 40.5 180 5"},
      "rooms-2-kill", new String[]{"kill @e[tag=hc_citadel_room_0]", "execute in minecraft:overworld run tp @p -32.5 121 40.5 180 5"},
      "rooms-3-again", new String[]{"execute in minecraft:overworld run tp @p -32.5 121 39.5 180 5"},
      "rooms-4-lab", new String[]{"execute in minecraft:overworld run tp @p 32.5 131 40.5 180 5"},
      "rooms-5-range", new String[]{"execute in minecraft:overworld run tp @p -20.5 121 104.5 -90 5"},
      "clear-1-chest", new String[]{"gamerule doMobSpawning false", "time set 6000", "gamemode creative @p", "execute in minecraft:overworld run tp @p 2.5 185 -41.5 140 30", "data get block 0 185 -44 LootTable"},
      "clear-2-boss", new String[]{"execute in minecraft:overworld run tp @p 0.5 217 16.5 180 -8"},
      "clear-3-kill", new String[]{"kill @e[tag=hc_citadel_boss_5]", "execute in minecraft:overworld run tp @p 0.5 217 15.5 180 25"},
      "clear-4-again", new String[]{"execute in minecraft:overworld run tp @p 0.5 217 16.5 180 0", "data get block 0 217 10 LootTable"},
      "fight-1-causeway", new String[]{"difficulty normal", "gamerule doMobSpawning false", "weather clear", "time set 6000", "gamemode survival @p", "effect give @p minecraft:resistance infinite 4 true", "execute in minecraft:overworld run tp @p 0.5 111 184.5 180 -8"},
      "fight-2-courtyard", new String[]{"execute in minecraft:overworld run tp @p 0.5 121 46.5 0 -5"},
      "fight-3-hall", new String[]{"execute in minecraft:overworld run tp @p 0.5 121 8.5 180 -8"},
      "fight-4-library", new String[]{"execute in minecraft:overworld run tp @p 0.5 145 13.5 180 -8"},
      "fight-5-chapel", new String[]{"execute in minecraft:overworld run tp @p 0.5 185 -3.5 180 -8"},
      "fight-6-throne", new String[]{"execute in minecraft:overworld run tp @p 0.5 217 16.5 180 -8"},
      "fight-7-kill", new String[]{"kill @e[tag=hc_citadel_boss_5]", "execute in minecraft:overworld run tp @p 0.5 217 15.5 180 20"},
      "fight-8-again", new String[]{"execute in minecraft:overworld run tp @p 0.5 217 16.5 180 0"},
      "boss-1-causeway-a", new String[]{"difficulty normal", "gamerule doMobSpawning false", "weather clear", "time set 11400", "gamemode survival @p", "effect give @p minecraft:resistance infinite 4 true", "execute at @p run tp @e[type=!minecraft:player,distance=..300] ~ -500 ~", "execute in minecraft:overworld run tp @p 0.5 107 194.5 180 -12"},
      "boss-1-causeway-b", new String[]{"execute in minecraft:overworld run tp @p 0.5 107 194.5 180 -12", "execute in minecraft:overworld run summon cataclysm:ignis 0.5 113 170.5 {NoAI:1b,PersistenceRequired:1b,Rotation:[0f,0f]}"},
      "boss-2-courtyard-a", new String[]{"difficulty normal", "gamerule doMobSpawning false", "weather clear", "time set 11400", "gamemode survival @p", "effect give @p minecraft:resistance infinite 4 true", "execute at @p run tp @e[type=!minecraft:player,distance=..300] ~ -500 ~", "execute in minecraft:overworld run tp @p 6.5 121 88.5 166 -8"},
      "boss-2-courtyard-b", new String[]{"execute in minecraft:overworld run tp @p 6.5 121 88.5 166 -8", "execute in minecraft:overworld run summon legendary_monsters:posessed_paladin 0.5 121 58.5 {NoAI:1b,PersistenceRequired:1b,Rotation:[0f,0f]}"},
      "boss-3-hall-a", new String[]{"difficulty normal", "gamerule doMobSpawning false", "weather clear", "time set 11400", "gamemode survival @p", "effect give @p minecraft:resistance infinite 4 true", "execute at @p run tp @e[type=!minecraft:player,distance=..300] ~ -500 ~", "execute in minecraft:overworld run tp @p 0.5 121 17.5 180 -8"},
      "boss-3-hall-b", new String[]{"execute in minecraft:overworld run tp @p 0.5 121 17.5 180 -8", "execute in minecraft:overworld run summon cataclysm:aptrgangr 0.5 121 -7.5 {NoAI:1b,PersistenceRequired:1b,Rotation:[0f,0f]}"},
      "boss-4-library-a", new String[]{"difficulty normal", "gamerule doMobSpawning false", "weather clear", "time set 11400", "gamemode survival @p", "effect give @p minecraft:resistance infinite 4 true", "execute at @p run tp @e[type=!minecraft:player,distance=..300] ~ -500 ~", "execute in minecraft:overworld run tp @p 0.5 145 13.5 180 -8"},
      "boss-4-library-b", new String[]{"execute in minecraft:overworld run tp @p 0.5 145 13.5 180 -8", "execute in minecraft:overworld run summon legendary_monsters:fractured_apostle 0.5 145 -10.5 {NoAI:1b,PersistenceRequired:1b,Rotation:[0f,0f]}"},
      "boss-5-chapel-a", new String[]{"difficulty normal", "gamerule doMobSpawning false", "weather clear", "time set 11400", "gamemode survival @p", "effect give @p minecraft:resistance infinite 4 true", "execute at @p run tp @e[type=!minecraft:player,distance=..300] ~ -500 ~", "execute in minecraft:overworld run tp @p 0.5 185 16.5 180 -8"},
      "boss-5-chapel-b", new String[]{"execute in minecraft:overworld run tp @p 0.5 185 16.5 180 -8", "execute in minecraft:overworld run summon legendary_monsters:withered_abomination 0.5 185 -14.5 {NoAI:1b,PersistenceRequired:1b,Rotation:[0f,0f]}"},
      "boss-6-throne-a", new String[]{"difficulty normal", "gamerule doMobSpawning false", "weather clear", "time set 11400", "gamemode survival @p", "effect give @p minecraft:resistance infinite 4 true", "execute at @p run tp @e[type=!minecraft:player,distance=..300] ~ -500 ~", "execute in minecraft:overworld run tp @p 0.5 217 16.5 180 -6"},
      "boss-6-throne-b", new String[]{"execute in minecraft:overworld run tp @p 0.5 217 16.5 180 -6", "execute in minecraft:overworld run summon cataclysm:maledictus 0.5 217 7.5 {NoAI:1b,PersistenceRequired:1b,Rotation:[0f,0f]}"},
      "spire-fallen", new String[]{"give @p minecraft:diamond 5", "gamemode survival @p", "kill @p"},
      "raid-entered", new String[]{"gamemode creative @p", "system spire leave @p", "system raid @p entrance dungeons_arise:shiraz_palace 3 4 1 true", "system raid @p enter"},
      "raid-cleared", new String[]{"system raid @p progress 10 100", "system raid @p clear"});

   private static final String KILL = "execute at @p as @e[type=!minecraft:player,distance=..96] run damage @s 100000 minecraft:player_attack by @p";

   /** The scripts as a map; the arguments are a name, then its commands, in turn (Map.of stops at ten). */
   private static java.util.Map<String, String[]> scripts(Object... pairs) {
      java.util.Map<String, String[]> map = new java.util.HashMap<>();
      for (int i = 0; i < pairs.length; i += 2) {
         map.put((String)pairs[i], (String[])pairs[i + 1]);
      }
      return map;
   }

   /** The camp the camp views are of. */
   private static final int CAMP = indexOf("verdant-mouth");

      private static boolean enchantPlaced;

      private static net.minecraft.world.item.ItemStack enchanted(ServerLevel level, net.minecraft.world.item.Item item,
            net.minecraft.resources.ResourceKey<net.minecraft.world.item.enchantment.Enchantment> key, int lvl) {
         var stack = new net.minecraft.world.item.ItemStack(item);
         stack.enchant(level.registryAccess().registryOrThrow(Registries.ENCHANTMENT).getHolderOrThrow(key), lvl);
         return stack;
      }

      /** An enchanted sword in hand; once, enchanted drops and an armour stand in enchanted armour on Verdant Mouth's avenue. */
      private static void enchantScene(ServerLevel level, ServerPlayer player) {
         player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND,
               enchanted(level, net.minecraft.world.item.Items.NETHERITE_SWORD, net.minecraft.world.item.enchantment.Enchantments.SHARPNESS, 5));
         if (enchantPlaced) {
            return;
         }
         enchantPlaced = true;
         com.hollowcrown.Camps.Camp c = com.hollowcrown.Camps.ALL.get(CAMP);
         double y = c.y() + 1.05;
         net.minecraft.world.item.ItemStack[] drops = {
               enchanted(level, net.minecraft.world.item.Items.DIAMOND_PICKAXE, net.minecraft.world.item.enchantment.Enchantments.EFFICIENCY, 5),
               enchanted(level, net.minecraft.world.item.Items.BOW, net.minecraft.world.item.enchantment.Enchantments.POWER, 4),
               enchanted(level, net.minecraft.world.item.Items.TRIDENT, net.minecraft.world.item.enchantment.Enchantments.LOYALTY, 3),
               enchanted(level, net.minecraft.world.item.Items.GOLDEN_APPLE, net.minecraft.world.item.enchantment.Enchantments.MENDING, 1)};
         for (int i = 0; i < drops.length; i++) {
            var item = new net.minecraft.world.entity.item.ItemEntity(level, c.x() + 0.5 + (i - 1.5) * 1.1, y, c.z() + 11.5, drops[i], 0, 0, 0);
            item.setNeverPickUp();
            item.setUnlimitedLifetime();
            level.addFreshEntity(item);
         }
         var stand = new net.minecraft.world.entity.decoration.ArmorStand(level, c.x() - 1.5, c.y() + 1, c.z() + 9.5);
         stand.setYRot(20);
         stand.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD,
               enchanted(level, net.minecraft.world.item.Items.NETHERITE_HELMET, net.minecraft.world.item.enchantment.Enchantments.PROTECTION, 4));
         stand.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST,
               enchanted(level, net.minecraft.world.item.Items.NETHERITE_CHESTPLATE, net.minecraft.world.item.enchantment.Enchantments.PROTECTION, 4));
         stand.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND,
               enchanted(level, net.minecraft.world.item.Items.DIAMOND_AXE, net.minecraft.world.item.enchantment.Enchantments.SHARPNESS, 3));
         level.addFreshEntity(stand);
      }

   private static int indexOf(String name) {
      for (int i = 0; i < com.hollowcrown.Camps.ALL.size(); i++) {
         if (com.hollowcrown.Camps.ALL.get(i).name().equals(name)) {
            return i;
         }
      }
      return -1;
   }

   /** A view of the built camp from (u, up, v) towards (tu, ty, tv), in blocks from its centre; v points out along its route (south for Verdant). */
   private static View camp(String name, double u, double up, double v, double tu, double ty, double tv) {
      com.hollowcrown.Camps.Camp c = com.hollowcrown.Camps.ALL.get(indexOf("verdant-mouth"));
      return look(name, c.x() + u, up, c.z() + v, c.x() + tu, c.y() + ty, c.z() + tv);
         }

         /** One view of every camp ("camps-<name>"): from out in front and a little to one side, looking in over the wall. */
         private static View[] campViews() {
            java.util.List<View> views = new java.util.ArrayList<>();
            for (int i = 0; i < com.hollowcrown.Camps.ALL.size(); i++) {
               com.hollowcrown.Camps.Camp c = com.hollowcrown.Camps.ALL.get(i);
               int[] f = com.hollowcrown.CampBuild.front(i);
                        // in a gorge the land in front may stand high: come closer until the camera is over open ground
                        double out = c.size().reach + 22, side = c.size().reach * 0.6;
                        while (out > c.size().reach + 4 && com.hollowcrown.Terrain.height((int) (c.x() + f[0] * out - f[1] * side),
                              (int) (c.z() + f[1] * out + f[0] * side)) > c.y() + 12) {
                           out -= 2;
                           side *= 0.9;
                        }
               double x = c.x() + f[0] * out - f[1] * side, z = c.z() + f[1] * out + f[0] * side;
               views.add(look("camps-" + c.name(), x, 15 + c.size().reach * 0.4, z, c.x(), c.y() + 2, c.z()));
            }
            return views.toArray(View[]::new);
   }
   /**
    * -Pviews=<file>: the views of a text file instead of the list above, so each session keeps its own. A line is
    * `name x y z yaw pitch`; y is the camera's own height, or blocks above the ground if written with a + (`+12`).
    */
   private static View[] fileViews() {
      String file = System.getProperty("hollowcrown.shots.views", "");
      if (file.isEmpty()) {
         return new View[0];
      }
      try {
         return java.nio.file.Files.readAllLines(java.nio.file.Path.of(file)).stream().map(String::trim).filter(line -> !line.isEmpty() && !line.startsWith("#")).map(line -> {
            String[] p = line.split("\\s+");
            return new View(p[0], Double.parseDouble(p[1]), Double.parseDouble(p[2]), Double.parseDouble(p[3]), p[2].startsWith("+"), Float.parseFloat(p[4]), Float.parseFloat(p[5]));
         }).toArray(View[]::new);
      } catch (java.io.IOException e) {
         throw new java.io.UncheckedIOException(e);
      }
   }

   /** -Dhollowcrown.shots.only=mtn keeps the views whose names start with that; a comma separates several prefixes. */
      private static final View[] VIEWS = fileViews().length > 0 ? fileViews() : java.util.stream.Stream.concat(java.util.Arrays.stream(ALL_VIEWS), java.util.Arrays.stream(campViews()))
         .filter(view -> java.util.Arrays.stream(System.getProperty("hollowcrown.shots.only", "").split(",", -1)).anyMatch(view.name::startsWith)).toArray(View[]::new);

   private boolean worldStarted, done;
   private int titleTicks, waitTicks, worldTicks, t, held, land, steady;

   /** In a scripted view: what hurts the hunter and whatever they ride, for the log. */
   @SubscribeEvent
   public void onHurt(net.neoforged.neoforge.event.entity.living.LivingDamageEvent.Post event) {
      var hurt = event.getEntity();
      if (!hurt.level().isClientSide() && (hurt instanceof net.minecraft.world.entity.player.Player || hurt instanceof net.minecraft.world.entity.animal.horse.AbstractHorse || hurt.getControllingPassenger() instanceof net.minecraft.world.entity.player.Player
         || hurt.getFirstPassenger() instanceof net.minecraft.world.entity.player.Player)) {
         HollowCrown.LOG.info("[hollowcrown shots] {} took {} from {} at {} (health {})", hurt.getType().toShortString(), event.getNewDamage(), event.getSource().getMsgId(),
            hurt.blockPosition().toShortString(), hurt.getHealth());
      }
   }

   @SubscribeEvent
   public void onTick(ClientTickEvent.Post event) {
      Minecraft mc = Minecraft.getInstance();
      if (!this.worldStarted) {
         // counts once loading is over, whatever screen another mod may have put in front of the title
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
         // a question before a saved world opens: its first button goes on
         if (!SAVED.isEmpty() && this.waitTicks % 200 == 199 && mc.level == null && mc.screen != null && mc.getSingleplayerServer() == null) {
            HollowCrown.LOG.info("[hollowcrown shots] waits at {}", mc.screen.getClass().getSimpleName());
            mc.screen.children().stream().filter(net.minecraft.client.gui.components.Button.class::isInstance)
               .map(net.minecraft.client.gui.components.Button.class::cast).findFirst().ifPresent(net.minecraft.client.gui.components.Button::onPress);
         }
         if (++this.waitTicks > 20 * 400) {
            HollowCrown.LOG.error("[hollowcrown shots] the world did not load");
            this.done = true;
            mc.stop();
         }
         return;
      }
      if (++this.worldTicks < 60) {
         return;
      }
      var server = mc.getSingleplayerServer();
      int i = this.t / WAIT, phase = this.t % WAIT;
      this.t++;
      if (i >= VIEWS.length) {
         this.done = true;
         HollowCrown.LOG.info("[hollowcrown shots] done");
         mc.stop();
         return;
      }
      // -Pland: far from the spawn the land can take minutes to come (Streams Reflowing plans its rivers first), so the
      // view's clock stands until the land around the camera is there; six minutes at most
      if (LAND && phase == 60) {
         View here = VIEWS[i];
         int rd = mc.options.renderDistance().get() - 3, cx = (int) Math.floor(here.x) >> 4, cz = (int) Math.floor(here.z) >> 4, there = 0, all = 0;
         for (int dx = -rd; dx <= rd; dx++) {
            for (int dz = -rd; dz <= rd; dz++) {
               if (dx * dx + dz * dz <= rd * rd) {
                  all++;
                  there += mc.level.getChunkSource().hasChunk(cx + dx, cz + dz) ? 1 : 0;
               }
            }
         }
         this.steady = there == this.land ? this.steady + 1 : 0; // the game sends fewer than the circle holds: it is all there when no more comes
         this.land = there;
         boolean ready = there > all * 0.5 && this.steady > 160 && Math.abs(mc.player.getX() - here.x) < 16 && Math.abs(mc.player.getZ() - here.z) < 16;
         boolean late = ++this.held >= 20 * 360;
         if (ready || late || this.held % 600 == 0) {
            HollowCrown.LOG.info("[hollowcrown shots] {} land {}: {} of {} chunks after {} s", here.name, ready ? "READY" : late ? "LATE, picture taken anyway" : "waits", there, all, this.held / 20);
         }
         if (ready || late) {
            this.held = this.steady = this.land = 0;
         } else {
            this.t--; // the same moment again next tick
         }
      }
      View view = VIEWS[i];
      String[] script = SCRIPTS.get(view.name);
      if (script != null) {
         if (mc.screen != null && !(mc.screen instanceof net.minecraft.client.gui.screens.DeathScreen) && !mc.player.isDeadOrDying()) { // a dead hunter's screen (the camp choice) stays up for the picture
            mc.setScreen(null);
         }
         mc.mouseHandler.releaseMouse();
         if (phase == 0) {
            mc.options.hideGui = false;
            if (mc.player.isDeadOrDying()) {
               mc.player.respawn();
            }
         }
         if (phase == 20) { // after a respawn has landed
            server.execute(() -> {
               for (String command : script) {
                  HollowCrown.LOG.info("[hollowcrown shots] {} runs /{}", view.name, command);
                  server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), command);
               }
            });
         } else if (phase > 100 && phase < WAIT - 5 && phase % 100 == 0 || phase == 30) {
            chunkStates(server, view.name, phase);
            if (phase == 200) { // where the server thread is, read from here
               StringBuilder where = new StringBuilder();
               StackTraceElement[] frames = server.getRunningThread().getStackTrace();
               for (int f = 0; f < Math.min(34, frames.length); f++) {
                  where.append("\n      ").append(frames[f]);
               }
               HollowCrown.LOG.info("[hollowcrown shots] {} t200 server thread is at:{}", view.name, where);
            }
         } else if (phase == 100 || phase == WAIT - 5) {
            chunkStates(server, view.name, phase);
            { // read from this thread too: the server thread may be stuck
               ServerPlayer seen = server.getPlayerList().getPlayers().getFirst();
               HollowCrown.LOG.info("[hollowcrown shots] {} direct: server has the hunter in {} at {} {} {}", view.name, seen.level().dimension().location(), seen.getX(), seen.getY(), seen.getZ());
               try { // what waits in the server's own task queue (a stuck server thread never runs these)
                  java.lang.reflect.Field queue = net.minecraft.util.thread.BlockableEventLoop.class.getDeclaredField("pendingRunnables");
                  queue.setAccessible(true);
                  StringBuilder waiting = new StringBuilder();
                  for (Object task : ((java.util.Queue<?>) queue.get(server)).toArray()) {
                     Object inner = task;
                     try {
                        java.lang.reflect.Field run = task.getClass().getDeclaredField("runnable");
                        run.setAccessible(true);
                        inner = run.get(task);
                     } catch (ReflectiveOperationException ignored) {
                     }
                     waiting.append(inner.getClass().getName()).append("; ");
                  }
                  HollowCrown.LOG.info("[hollowcrown shots] {} direct: server tasks waiting: {}", view.name, waiting);
               } catch (ReflectiveOperationException | RuntimeException e) {
                  HollowCrown.LOG.info("[hollowcrown shots] task queue not readable: {}", e.toString());
               }
            }
            String clientAt = mc.player.blockPosition().toShortString();
            server.execute(() -> {
               ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
               StringBuilder seen = new StringBuilder();
               for (net.minecraft.world.entity.LivingEntity e : player.serverLevel().getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class, player.getBoundingBox().inflate(96))) {
                  if (e != player) {
                     seen.append(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(e.getType())).append(' ').append((int) e.getHealth()).append('/')
                        .append((int) e.getMaxHealth()).append(" \"").append(e.getName().getString()).append("\"; ");
                  }
               }
               HollowCrown.LOG.info("[hollowcrown shots] {} (client at {}) in {} at {} alive={} items={}: {}", view.name, clientAt, player.level().dimension().location(), player.blockPosition().toShortString(),
                  player.isAlive(), player.getInventory().items.stream().filter(s -> !s.isEmpty()).count(), seen);
            });
            if (phase == WAIT - 5) {
            String name = "hc-" + view.name + ".png";
            Screenshot.grab(mc.gameDirectory, name, mc.getMainRenderTarget(), msg -> HollowCrown.LOG.info("[hollowcrown shots] {}", name));
            }
         }
         return;
      }
      // the owner may be at the computer: a click or a key must not pause the run, turn the camera or hold the cursor
      boolean tips = view.name.startsWith("tooltips") && phase >= 40;
      if (mc.screen != null && !(tips && mc.screen instanceof GradeTips)) {
         mc.setScreen(null);
      }
      if (tips && mc.screen == null) {
         mc.setScreen(new GradeTips());
      }
      mc.mouseHandler.releaseMouse();
      if (phase > 0) {
         mc.player.setYRot(view.yaw);
         mc.player.setXRot(pitchOf(view));
         mc.player.yRotO = view.yaw;
         mc.player.xRotO = pitchOf(view);
         mc.player.setDeltaMovement(0, 0, 0);
      }
      if (phase == 0) {
         mc.options.hideGui = !view.name.startsWith("enchant"); // the enchant views show the hand
         // -Prd=12 measures at the owner's own render distance instead of the picture distance
         mc.options.renderDistance().set(Integer.getInteger("hollowcrown.shots.rd", view.name.startsWith("far") ? 12 : 32));
         server.execute(() -> {
            ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
            ServerLevel level = server.overworld();
            level.setDayTime(view.name.contains("dusk") ? 12900 : view.name.contains("night") ? 18000 : 5000);
            if (view.name.contains("dressed")) {
               com.hollowcrown.CampBuild.dress(level, CAMP, "undead");
            } else if (view.name.contains("secured")) {
               com.hollowcrown.CampBuild.secure(level, CAMP);
            }
            level.setWeatherParameters(100000, 0, false, false);
            server.getGameRules().getRule(GameRules.RULE_DAYLIGHT).set(false, server);
            player.getAbilities().flying = true;
            player.onUpdateAbilities();
            // a camp view whose camera would sit inside a tree or a wall rises until it is in clear air, still looking at the camp
            double lift = 0;
            float pitch = view.pitch;
            if (view.name.startsWith("camps-")) {
               for (; lift < 40; lift += 4) {
                  boolean clear = true;
                  for (net.minecraft.core.BlockPos q : net.minecraft.core.BlockPos.betweenClosed(net.minecraft.core.BlockPos.containing(view.x - 3, view.eyeY() + lift - 2, view.z - 3),
                        net.minecraft.core.BlockPos.containing(view.x + 3, view.eyeY() + lift + 2, view.z + 3))) {
                     if (!level.getBlockState(q).isAir()) {
                        clear = false;
                        break;
                     }
                  }
                  if (clear) {
                     break;
                  }
               }
               if (lift > 0) {
                  for (com.hollowcrown.Camps.Camp c : com.hollowcrown.Camps.ALL) {
                     if (view.name.equals("camps-" + c.name())) {
                        double dx = c.x() - view.x, dz = c.z() - view.z;
                        pitch = (float) -Math.toDegrees(Math.atan2(c.y() + 2 - view.eyeY() - lift, Math.sqrt(dx * dx + dz * dz)));
                     }
                  }
                  HollowCrown.LOG.info("[hollowcrown shots] {} camera raised {} blocks to clear air", view.name, lift);
               }
            }
            PITCH.put(view.name, pitch);
            player.teleportTo(level, view.x, view.eyeY() + lift, view.z, Set.of(), view.yaw, pitch);
            if (view.name.startsWith("enchant")) {
               enchantScene(level, player);
            }
         });
      } else if (view.name.startsWith("enchant") && phase % 5 == 0 && phase < WAIT - 6) {
         // a fresh pack world: Solo Leveling's first-join welcome moves the hunter to the world spawn; bring them back
         server.execute(() -> {
            ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
            if (player.distanceToSqr(view.x, view.eyeY(), view.z) > 4) {
               HollowCrown.LOG.info("[hollowcrown shots] {} moved back to the view at phase {}", view.name, phase);
               player.teleportTo(server.overworld(), view.x, view.eyeY(), view.z, Set.of(), view.yaw, view.pitch);
               enchantScene(server.overworld(), player);
            }
         });
      } else if (FPS && phase >= WAIT / 2 && phase < WAIT - 5) {
               int fps = mc.getFps();
               this.fpsSum += fps;
               this.fpsCount++;
               this.fpsMin = Math.min(this.fpsMin, fps);
            } else if (phase == WAIT - 5) {
               if (FPS && this.fpsCount > 0) {
                  HollowCrown.LOG.info("[hollowcrown shots] fps {} avg {} min {} server-mspt {}", view.name, this.fpsSum / this.fpsCount, this.fpsMin,
                     mc.getSingleplayerServer() == null ? "-" : String.format(java.util.Locale.ROOT, "%.1f", mc.getSingleplayerServer().getCurrentSmoothedTickTime()));
                  this.fpsSum = 0;
                  this.fpsCount = 0;
                  this.fpsMin = Integer.MAX_VALUE;
               }
         String name = "hc-" + view.name + ".png";
         Screenshot.grab(mc.gameDirectory, name, mc.getMainRenderTarget(), msg -> HollowCrown.LOG.info("[hollowcrown shots] {}", name));
      }
   }

   /** Six graded materials' tooltips, E to S, to see the grade frames Legendary Tooltips draws. */
   static final class GradeTips extends net.minecraft.client.gui.screens.Screen {
      private final java.util.List<net.minecraft.world.item.ItemStack> stacks = new java.util.ArrayList<>();

      GradeTips() {
         super(net.minecraft.network.chat.Component.literal("grades"));
         for (String letter : new String[]{"E", "D", "C", "B", "A", "S"}) {
            net.minecraft.world.item.ItemStack stack = new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.DIAMOND);
            try {
               stack = (net.minecraft.world.item.ItemStack)Class.forName("com.sgexpansion.api.GearGrade").getMethod("roll", net.minecraft.world.item.ItemStack.class,
                  String.class, net.minecraft.util.RandomSource.class).invoke(null, stack, letter, net.minecraft.util.RandomSource.create(7));
            } catch (ReflectiveOperationException e) {
               HollowCrown.LOG.warn("[hollowcrown shots] no Silent Gear Expansion: plain tooltips", e);
            }
            this.stacks.add(stack);
         }
      }

      @Override
      public void render(net.minecraft.client.gui.GuiGraphics g, int mouseX, int mouseY, float partial) {
         g.fill(0, 0, this.width, this.height, 0xFF10141C);
         for (int i = 0; i < this.stacks.size(); i++) {
            g.renderTooltip(this.font, this.stacks.get(i), 4 + i % 3 * (this.width / 3), 24 + i / 3 * (this.height / 2));
         }
      }

      @Override
      public void renderBackground(net.minecraft.client.gui.GuiGraphics g, int mouseX, int mouseY, float partial) {
      }
   }

   private void startWorld(Minecraft mc) {
      if (!SAVED.isEmpty()) {
         mc.createWorldOpenFlows().openWorld(SAVED, () -> mc.setScreen(new TitleScreen()));
         return;
      }
      Path saves = mc.gameDirectory.toPath().resolve("saves").resolve(WORLD);
      if (Files.exists(saves)) {
         try (Stream<Path> walk = Files.walk(saves)) {
            walk.sorted(Comparator.reverseOrder()).forEach(p -> p.toFile().delete());
         } catch (IOException e) {
            HollowCrown.LOG.warn("[hollowcrown shots] could not clear the old world", e);
         }
      }
      LevelSettings settings = new LevelSettings(WORLD, GameType.CREATIVE, false, Difficulty.PEACEFUL, true, new GameRules(), WorldDataConfiguration.DEFAULT);
      mc.createWorldOpenFlows().createFreshLevel(WORLD, settings, new WorldOptions(Long.getLong("hollowcrown.seed", 1L), Boolean.getBoolean("hollowcrown.shots.structures"), false),
            registries -> registries.lookupOrThrow(Registries.WORLD_PRESET).getOrThrow(WorldPresets.NORMAL).value().createWorldDimensions(), new TitleScreen());
   }
}
