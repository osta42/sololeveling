package com.huntercampaign.client;

import com.huntercampaign.Campaign;
import com.huntercampaign.Steps;
import com.huntercampaign.Talk;
import com.huntercampaign.chapters.PackRoad;
import com.huntercampaign.places.Spots;
import java.lang.management.ManagementFactory;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Stream;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.BackupConfirmScreen;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.DeathScreen;
import net.minecraft.client.gui.screens.LevelLoadingScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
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
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * The campaign in the whole pack (campaign/tools/pack-trial.sh, docs/campaign/PACK.md), "[pack trial]" in the log. One of:
 * look: a real hunter in the real land of chapter 1, with every other mod's HUD, pictures without and with shaders;
 * field: a chapter's own field test (-Pfield=...), in a flat world where the other mods may spawn what they like;
 * road: chapters 5 (its end) to 8 at the real places with the real bosses and floors ({@link PackRoad});
 * map: the finished map, and every place in it ({@link com.huntercampaign.places.PackMap});
 * watch: nothing but the measuring, while another picture run (-Pviews=...) does what it does.
 */
@EventBusSubscriber(modid = Campaign.MODID, value = Dist.CLIENT)
public final class PackTrial {
   private static final String PART = System.getProperty("huntercampaign.pack", ""), OPT = System.getProperty("huntercampaign.pack.opt", ""), FIELD = System.getProperty("huntercampaign.field", "");
   private static final boolean LOOK = PART.equals("look"), ROAD = PART.equals("road"), ON = !PART.isEmpty();
   private static int titled, stood, in, since, left;
   private static boolean begun, over;
   private static String step = "", screen = "";

   private PackTrial() {
   }

   private static void log(String what, Object... with) {
      Campaign.LOG.info("[pack trial] " + what, with);
   }

   // ---------------------------------------------------------------- what is measured

   private static long frameAt;
   private static final List<Long> FRAMES = new ArrayList<>();
   private static final Map<String, Integer> STRANGERS = new TreeMap<>();
   private static volatile long tickAt;
   private static long slowest, ticked;
   private static int ticks;

   @SubscribeEvent
   public static void onFrame(RenderFrameEvent.Post event) {
      if (ON) {
         long now = System.nanoTime();
         FRAMES.add(now - frameAt);
         frameAt = now;
      }
   }

   @SubscribeEvent
   public static void beforeTick(ServerTickEvent.Pre event) {
      tickAt = System.nanoTime();
      if (ON) {
         wired(hunter(event.getServer().getPlayerList().getPlayers().stream().findFirst().orElse(null)));
      }
   }

   @SubscribeEvent
   public static void afterTick(ServerTickEvent.Post event) {
      if (!ON) {
         return;
      }
      long took = System.nanoTime() - tickAt;
      slowest = Math.max(slowest, took);
      ticked += took;
      ticks++;
      if (event.getServer().getTickCount() % 40 == 0) {
         Entity hunter = hunter(event.getServer().getPlayerList().getPlayers().stream().findFirst().orElse(null));
         if (hunter != null && hunter.level() instanceof ServerLevel level) {
            strangers(level, hunter);
         }
      }
   }

   /** A test's hunter has no line to anybody, and other mods ask it what the other end understands: a line that leads nowhere. */
   private static void wired(Entity hunter) {
      if (hunter instanceof ServerPlayer one && one.connection != null && one.connection.getConnection().channel() == null) {
         try {
            Field channel = net.minecraft.network.Connection.class.getDeclaredField("channel");
            channel.setAccessible(true);
            channel.set(one.connection.getConnection(), new io.netty.channel.embedded.EmbeddedChannel());
         } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
         }
      }
   }

   /** A server that has fallen leaves the client standing: the run ends itself then. */
   private static void watch() {
      Thread one = new Thread(() -> {
         while (tickAt == 0L || System.nanoTime() - tickAt < 420L * 1000000000L) {
            try {
               Thread.sleep(5000L);
            } catch (InterruptedException e) {
               return;
            }
         }
         log("RESULT FAILED: the server has stood still for seven minutes, see crash-reports");
         Runtime.getRuntime().halt(1);
      }, "pack trial watch");
      one.setDaemon(true);
      one.start();
   }

   /** Monsters of the game or of another mod near the hunter of a scene, and whom they are after. */
   private static void strangers(ServerLevel level, Entity hunter) {
      for (Mob one : level.getEntitiesOfClass(Mob.class, hunter.getBoundingBox().inflate(40.0, 20.0, 40.0))) {
         var id = BuiltInRegistries.ENTITY_TYPE.getKey(one.getType());
         if (!(one instanceof Enemy) || id.getNamespace().equals(Campaign.MODID)) {
            continue;
         }
         Entity after = one.getTarget();
         String whom = after == null ? "" : after == hunter ? " after the hunter" : after.getType().builtInRegistryHolder().key().location().getNamespace().equals(Campaign.MODID) ? " after " + after.getName().getString() : "";
         String what = step + ": " + id + whom;
         if (STRANGERS.merge(what, 1, Integer::sum) == 1) {
            log("stranger at {}", what);
         }
      }
   }

   private static void measure(String where) {
      if (FRAMES.size() > 20) {
         List<Long> all = new ArrayList<>(FRAMES);
         all.sort(Comparator.naturalOrder());
         double sum = all.stream().mapToLong(Long::longValue).sum() / 1.0e9;
         long rare = all.get((int)(all.size() * 0.99));
         Runtime vm = Runtime.getRuntime();
         long committed = ManagementFactory.getOperatingSystemMXBean() instanceof com.sun.management.OperatingSystemMXBean os ? os.getCommittedVirtualMemorySize() : 0L;
         log("measured at {}: {} frames a second, the slowest hundredth {}; server tick {} ms, the slowest {} ms; heap {} of {} MB, the whole game {} MB", where, Math.round(all.size() / sum), Math.round(1.0e9 / rare),
            String.format(java.util.Locale.ROOT, "%.1f", ticked / 1.0e6 / Math.max(1, ticks)), slowest / 1000000L, vm.totalMemory() - vm.freeMemory() >> 20, vm.maxMemory() >> 20, committed >> 20);
      }
      FRAMES.clear();
      slowest = ticked = 0L;
      ticks = 0;
   }

   /** Our keys, and who else has the same one. */
   private static void keys(Minecraft mc) {
      for (KeyMapping ours : mc.options.keyMappings) {
         if (!ours.getCategory().equals("key.categories." + Campaign.MODID)) {
            continue;
         }
         List<String> others = Arrays.stream(mc.options.keyMappings).filter(one -> one != ours && !one.isUnbound() && one.getKey().equals(ours.getKey())).map(one -> one.getName() + " (" + one.getKeyConflictContext() + ")").toList();
         log("key {} is {}, shared with {}", ours.getName(), ours.getTranslatedKeyMessage().getString(), others.isEmpty() ? "nobody" : others);
      }
   }

   // ---------------------------------------------------------------- each tick

   @SubscribeEvent
   public static void onTick(ClientTickEvent.Post event) {
      if (!ON || over) {
         return;
      }
      Minecraft mc = Minecraft.getInstance();
      String now = mc.screen == null ? "" : mc.screen.getClass().getName();
      if (!now.equals(screen)) {
         screen = now;
         if (!now.isEmpty()) {
            log("screen {}", now);
         }
      }
      if (!begun) {
         if (mc.getOverlay() == null && mc.level == null && mc.screen != null && ++titled == 60) {
            begun = true;
            watch();
            log("the title after {} s, {} mods", ManagementFactory.getRuntimeMXBean().getUptime() / 1000L, net.neoforged.fml.ModList.get().size());
            keys(mc);
            measure("title");
            if (!PART.equals("watch")) {
               mc.options.pauseOnLostFocus = false;
               mc.options.renderDistance().set(number("rd", 8));
               mc.getWindow().setWindowed(1600, 900);
               world(mc);
            }
         }
         return;
      }
      if (mc.level == null || mc.player == null || mc.getSingleplayerServer() == null) {
         if (mc.screen != null && ++stood % 60 == 0 && !PART.equals("watch")) {
            int skip = mc.screen instanceof BackupConfirmScreen ? 1 : mc.screen instanceof ConfirmScreen ? 0 : -1;
            if (skip >= 0) {
               ((Button)mc.screen.children().stream().filter(c -> c instanceof Button).skip(skip).findFirst().orElseThrow()).onPress();
            }
         }
         return;
      }
      if (++in % 400 == 0) {
         measure(PART + " " + step);
      }
      if (PART.equals("watch")) {
         return;
      }
      mc.mouseHandler.releaseMouse();
      ServerPlayer[] self = {null};
      self[0] = mc.getSingleplayerServer().getPlayerList().getPlayers().stream().findFirst().orElse(null);
      if (self[0] == null) {
         return;
      }
      if (LOOK) {
         look(mc, self[0]);
      } else if (ROAD) {
         road(mc, self[0]);
      } else if (PART.equals("map")) {
         map(mc, self[0]);
      } else {
         field(mc, self[0]);
      }
   }

   private static void grab(Minecraft mc, String name) {
      String file = "pack-" + name.replaceAll("[^a-zA-Z0-9]+", "-") + ".png";
      Screenshot.grab(mc.gameDirectory, file, mc.getMainRenderTarget(), said -> log("picture {}", file));
   }

   private static void end(Minecraft mc, String result) {
      over = true;
      measure("the end");
      log("strangers: {}", STRANGERS);
      log("RESULT {}", result);
      mc.execute(mc::stop);
   }

   // ---------------------------------------------------------------- a field test of a chapter

   private static Class<?> test() {
      String name = FIELD.startsWith("scenes") ? "scenes.ScenesTest" : FIELD.equals("ending") ? "chapters.EndingTest" : FIELD.equals("foes") ? "foes.FoesTest" : FIELD.equals("people") ? "people.PeopleTest" : "chapters.C" + FIELD.substring(1) + "Test";
      try {
         return Class.forName("com.huntercampaign." + name);
      } catch (ClassNotFoundException e) {
         throw new IllegalStateException(e);
      }
   }

   private static Object of(Class<?> where, String what) {
      try {
         Field one = where.getDeclaredField(what);
         one.setAccessible(true);
         return one.get(null);
      } catch (ReflectiveOperationException e) {
         throw new IllegalStateException(e);
      }
   }

   /** Whose story is being played: a test's own hunter, or the real one. */
   private static Entity hunter(ServerPlayer self) {
      return LOOK || ROAD || FIELD.isEmpty() ? self : (Entity)of(test(), "hunter");
   }

   private static void field(Minecraft mc, ServerPlayer self) {
      if (mc.screen != null && !(mc.screen instanceof LevelLoadingScreen)) {
         mc.setScreen(null);
      }
      mc.options.hideGui = true;
      if (Boolean.TRUE.equals(of(test(), "finished"))) {
         if (++left == 40) {
            end(mc, "the test " + FIELD + " has ended: see its own last line");
         }
         return;
      }
      mc.getSingleplayerServer().execute(() -> {
         if (!self.isSpectator()) {
            self.setGameMode(GameType.SPECTATOR);
         }
         if (hunter(self) instanceof ServerPlayer hunter) {
            String now = Steps.now(hunter);
            if (!now.equals(step)) {
               step = now;
               since = 0;
            }
            // behind them and a little above, or at their eyes where a wall is in the way
            Vec3 eye = hunter.getEyePosition(), back = eye.add(Vec3.directionFromRotation(20.0F, hunter.getYRot()).scale(-4.5));
            var hit = hunter.level().clip(new net.minecraft.world.level.ClipContext(eye, back, net.minecraft.world.level.ClipContext.Block.VISUAL, net.minecraft.world.level.ClipContext.Fluid.NONE, hunter));
            Vec3 from = hit.getType() == net.minecraft.world.phys.HitResult.Type.MISS ? back : eye.add(hit.getLocation().subtract(eye).scale(0.85));
            self.teleportTo(hunter.serverLevel(), from.x, from.y - self.getEyeHeight(), from.z, Set.of(), hunter.getYRot(), 15.0F);
         }
      });
      since++;
      if (!step.isEmpty() && (since == 120 || since == 600)) {
         grab(mc, FIELD + "-" + step + "-" + since);
      }
   }

   // ---------------------------------------------------------------- the road of chapters 5 to 8

   private static void road(Minecraft mc, ServerPlayer self) {
      if (in == 60) {
         mc.getSingleplayerServer().execute(() -> PackRoad.begin(self, OPT));
      }
      step = PackRoad.step;
      if (PackRoad.over) {
         if (++left == 60) {
            end(mc, PackRoad.result);
         }
         return;
      }
      if (mc.player.isDeadOrDying() || mc.screen instanceof DeathScreen) {
         if (++stood % 120 == 60) {
            grab(mc, "road-fallen-" + step);
         } else if (stood % 120 == 100) {
            mc.player.respawn();
            mc.setScreen(null);
         }
         return;
      }
      if (mc.screen != null && !(mc.screen instanceof TalkScreen) && in % 60 == 0) {
         grab(mc, "screen-" + mc.screen.getClass().getSimpleName());
         mc.setScreen(null);
      }
      Vec3 to = PackRoad.look;
      if (to != null) {
         turn(mc, to);
      }
      boolean walks = PackRoad.walks;
      mc.options.keyUp.setDown(walks);
      mc.options.keySprint.setDown(walks);
      mc.options.keyJump.setDown(walks && in % 12 < 3);
      String want = PackRoad.picture;
      if (!want.isEmpty()) {
         PackRoad.picture = "";
         grab(mc, want);
      }
   }

   private static void map(Minecraft mc, ServerPlayer self) {
      if (in == 20) {
         mc.getSingleplayerServer().execute(() -> com.huntercampaign.places.PackMap.begin(self));
      }
      step = com.huntercampaign.places.PackMap.step;
      if (com.huntercampaign.places.PackMap.over) {
         if (++left == 60) {
            end(mc, com.huntercampaign.places.PackMap.result);
         }
         return;
      }
      if (mc.screen != null && !(mc.screen instanceof TalkScreen) && in % 60 == 0) {
         mc.setScreen(null);
      }
      Vec3 to = com.huntercampaign.places.PackMap.look;
      if (to != null) {
         turn(mc, to);
      }
      String want = com.huntercampaign.places.PackMap.picture;
      if (!want.isEmpty()) {
         com.huntercampaign.places.PackMap.picture = "";
         grab(mc, want);
      }
   }

   private static void turn(Minecraft mc, Vec3 to) {
      Vec3 by = to.subtract(mc.player.getEyePosition());
      float yaw = (float)Math.toDegrees(Math.atan2(by.z, by.x)) - 90.0F, pitch = (float)-Math.toDegrees(Math.atan2(by.y, by.horizontalDistance()));
      mc.player.setYRot(yaw);
      mc.player.yRotO = yaw;
      mc.player.setXRot(pitch);
      mc.player.xRotO = pitch;
   }

   // ---------------------------------------------------------------- the look of chapter 1 among the other mods

   /** To this step and mark; then pictures so many ticks after it. */
   private record Cue(String name, String command, int... pictures) {
   }

   private static final List<Cue> CUES = List.of(
      new Cue("cart", "campaign start", 60, 240),
      new Cue("fight", "campaign play tollmen fight", 60, 130),
      new Cue("town", "campaign play town", 90, 260),
      new Cue("toll", "campaign play toll", 120, 300),
      new Cue("roof", "campaign play roof build", 90, 200),
      new Cue("post", "campaign play post midnight", 100, 300),
      new Cue("pit", "campaign play pit inside", 90, 220),
      new Cue("ruddock", "campaign play ruddock", 100, 220),
      new Cue("scales", "campaign play scales", 100, 260),
      new Cue("home", "campaign play home table", 120, 400),
      new Cue("card", "card", 30),
      new Cue("journal", "journal", 10));
   private static int cue = -1, at, answered;
   private static boolean shaders;

   private static void look(Minecraft mc, ServerPlayer self) {
      var server = mc.getSingleplayerServer();
      if (in == 120) {
         grab(mc, "look-joined");
      }
      if (in == 140) {
         server.execute(() -> {
            self.setGameMode(GameType.CREATIVE);
            self.getAbilities().flying = true;
            self.onUpdateAbilities();
            long from = System.nanoTime();
            for (String place : List.of("town", "road", "pit")) {
               com.huntercampaign.places.Places.ALL.get(place).build(server.overworld());
               log("built {} by {} s", place, (System.nanoTime() - from) / 1000000000L);
            }
            Vec3 cart = Spots.get(server.overworld(), "road.cart").at();
            self.teleportTo(server.overworld(), cart.x, cart.y + 2.0, cart.z, Set.of(), 0.0F, 0.0F);
            ready = true;
         });
      }
      if (!ready || in < 600) {
         return;
      }
      if (cue < 0 || at > last(CUES.get(cue)) + 20) {
         if (cue >= 0) {
            measure("look " + step + (shaders ? " with shaders" : ""));
         }
         at = 0;
         answered = 0;
         if (++cue >= CUES.size()) {
            if (shaders || OPT.contains("plain")) {
               if (OPT.contains("music")) {
                  log("{} the music: heard {}", TunesClient.HEARD.containsAll(java.util.Set.of("title", "battle", "tense", "sad")) ? "PASS" : " FAIL", TunesClient.HEARD);
               }
               end(mc, "the look is done");
               return;
            }
            cue = -1;
            at = -1;
            shaders = true;
            try {
               Class.forName("net.irisshaders.iris.Iris").getMethod("toggleShaders", Minecraft.class, boolean.class).invoke(null, mc, true);
               log("shaders on");
            } catch (ReflectiveOperationException e) {
               Campaign.LOG.error("[pack trial] no shaders", e);
            }
            in = 300; // and some time for the land to be drawn anew
            return;
         }
         Cue next = CUES.get(cue);
         step = next.name;
         FRAMES.clear();
         if (next.command.equals("journal")) {
            mc.setScreen(new JournalScreen());
            return;
         }
         mc.setScreen(null);
         server.execute(() -> {
            self.setGameMode(GameType.SURVIVAL);
            self.setHealth(self.getMaxHealth());
            if (next.command.equals("card")) {
               Steps.card(self, "CHAPTER ONE", "THREESCORE");
            } else {
               server.getCommands().performPrefixedCommand(self.createCommandSourceStack().withPermission(4), next.command);
            }
         });
         return;
      }
      at++;
      if (mc.screen != null && !(mc.screen instanceof TalkScreen) && !(mc.screen instanceof JournalScreen)) {
         if (at % 40 == 39) {
            grab(mc, "screen-" + mc.screen.getClass().getSimpleName());
            mc.setScreen(null);
         }
      }
      if (at % 2 == 0) {
         server.execute(() -> {
            self.setHealth(self.getMaxHealth());
            Entity near = self.level().getEntitiesOfClass(Mob.class, self.getBoundingBox().inflate(24.0, 10.0, 24.0)).stream().filter(one -> one.getType().builtInRegistryHolder().key().location().getNamespace().equals(Campaign.MODID) && self.hasLineOfSight(one))
               .min(Comparator.comparingDouble(self::distanceToSqr)).orElse(null);
            Vec3 eyes = near == null ? null : near.getEyePosition();
            if (eyes != null) {
               mc.execute(() -> {
                  if (mc.player != null) {
                     turn(mc, eyes);
                  }
               });
            }
         });
      }
      for (int when : CUES.get(cue).pictures) {
         if (at == when) {
            grab(mc, "look-" + step + "-" + when + (shaders ? "-shaders" : ""));
         }
      }
      if (mc.screen instanceof TalkScreen && ++answered % 110 == 0) {
         server.execute(() -> Talk.pick(self, Talk.serial(self), 0));
      }
   }

   private static volatile boolean ready;

   private static int last(Cue one) {
      return one.pictures[one.pictures.length - 1];
   }

   // ---------------------------------------------------------------- the world

   private static int number(String name, int otherwise) {
      for (String one : OPT.split(",")) {
         if (one.startsWith(name + "=")) {
            return Integer.parseInt(one.substring(name.length() + 1));
         }
      }
      return otherwise;
   }

   /** look and road: the land of seed 3220, kept if "keep" is asked for. field: flat. Monsters spawn in all of them, unless "calm". */
   private static void world(Minecraft mc) {
      boolean flat = PART.equals("field");
      String name = "pack-trial-" + PART;
      Path folder = mc.gameDirectory.toPath().resolve("saves").resolve(name);
      if (Files.exists(folder)) {
         if (OPT.contains("keep") || PART.equals("map")) {
            mc.createWorldOpenFlows().openWorld(name, () -> mc.setScreen(new TitleScreen()));
            return;
         }
         try (Stream<Path> walk = Files.walk(folder)) {
            walk.sorted(Comparator.reverseOrder()).forEach(p -> p.toFile().delete());
         } catch (java.io.IOException e) {
            Campaign.LOG.warn("[pack trial] could not clear the old world", e);
         }
      }
      GameRules rules = new GameRules();
      rules.getRule(GameRules.RULE_DOMOBSPAWNING).set(!OPT.contains("calm"), null);
      mc.createWorldOpenFlows().createFreshLevel(name, new LevelSettings(name, GameType.SURVIVAL, false, Difficulty.NORMAL, true, rules, WorldDataConfiguration.DEFAULT), new WorldOptions(3220L, !flat, false),
         registries -> registries.lookupOrThrow(Registries.WORLD_PRESET).getOrThrow(flat ? WorldPresets.FLAT : WorldPresets.NORMAL).value().createWorldDimensions(), new TitleScreen());
   }
}
