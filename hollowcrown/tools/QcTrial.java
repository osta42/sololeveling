package com.hollowcrown;

import java.lang.management.ManagementFactory;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * The whole-pack quality check's measuring run. Not part of the mod: hollowcrown/tools/qc-trial.sh copies it in, runs it
 * and takes it out again. The steps are the lines that begin with "#!" in the views file:
 *   #! name | seconds to settle | seconds to measure | action ; action
 * Actions: cmd:<command>  floor:<n>  view:<n>,<which>  fight:<n>  leave  at:<x y z yaw pitch> (y may be +above the ground)
 *          crowd:<count> <id,id,...> (standing still before the hunter, in the same places every time)  clear (takes it away)
 *          rd:<chunks>  sim:<chunks>  shader:<file or off>   opt:<shader option=value,...>  gfx:<0 to 2>  go:<blocks a tick>  gui:<on|off>
 * Each step logs "[qc] ..." with frame times, server ticks and memory, and saves qc-<name>.png. Whenever the server
 * stands still for longer than 0.4 s its thread is sampled, and what it was doing is logged.
 */
@EventBusSubscriber(modid = HollowCrown.MODID, value = Dist.CLIENT)
public final class QcTrial {
   private record Step(String name, int settle, int measure, String[] actions) {
   }

   private static final List<Step> STEPS = steps();
   private static int at = -1, t;
   private static volatile boolean measuring, fighting;
   private static float[] look;
   private static double go;
   private static boolean gui = true;
   private static long lastFrame, measureFrom, tickFrom;
   private static final List<Long> FRAMES = new ArrayList<>();
   private static final List<Long> TICKS = java.util.Collections.synchronizedList(new ArrayList<>());
   private static volatile long lastTickEnd;
   private static volatile Thread serverThread;
   private static boolean watching;
   private static volatile Thread renderThread;
   private static final Map<String, Integer> DRAWN = new java.util.concurrent.ConcurrentHashMap<>();

   /** What the render thread was drawing: our own line, or the game's or a mod's renderer, and whether for the shadows. */
   private static String drawing(StackTraceElement[] frames) {
      String first = null;
      boolean shadows = false;
      for (StackTraceElement f : frames) {
         String c = f.getClassName(), s = c.substring(c.lastIndexOf('.') + 1);
         shadows |= s.equals("ShadowRenderer");
         if (first == null && (c.startsWith("com.sololeveling") && !s.startsWith("Deep") || s.startsWith("DeepRender") || s.contains("Renderer") && !s.startsWith("GameRenderer") && !s.startsWith("BlockRenderer")
            || s.equals("ParticleEngine") || s.equals("Gui") || f.getMethodName().contains("flipFrame") || f.getMethodName().contains("runTick"))) {
            first = s + "." + f.getMethodName().replaceAll("[$].*", "") + (c.startsWith("com.sololeveling") ? ":" + f.getLineNumber() : "");
         }
      }
      return (shadows ? "shadow " : "") + first;
   }

   private static void log(String s, Object... a) {
      HollowCrown.LOG.info("[qc] " + String.format(Locale.ROOT, s, a));
   }

   private static List<Step> steps() {
      List<Step> all = new ArrayList<>();
      try {
         for (String line : Files.readAllLines(Path.of(System.getProperty("hollowcrown.shots.views", "")))) {
            if (line.startsWith("#!")) {
               String[] p = line.substring(2).split("\\|");
               all.add(new Step(p[0].trim(), Integer.parseInt(p[1].trim()) * 20, Integer.parseInt(p[2].trim()) * 20,
                  p.length < 4 ? new String[0] : Arrays.stream(p[3].split(";")).map(String::trim).filter(s -> !s.isEmpty()).toArray(String[]::new)));
            }
         }
      } catch (java.io.IOException | RuntimeException e) {
         HollowCrown.LOG.error("[qc] no steps", e);
      }
      return all;
   }

   // ---------------------------------------------------------------- the server's stalls

   private static void watch() {
      watching = true;
      Thread thread = new Thread(() -> {
         Map<String, Integer> seen = new LinkedHashMap<>();
         long began = 0;
         int samples = 0, busy = 0;
         while (true) {
            try {
               Thread.sleep(50);
            } catch (InterruptedException e) {
               return;
            }
            Thread render = renderThread;
            if (measuring && render != null) {
               DRAWN.merge(drawing(render.getStackTrace()), 1, Integer::sum);
            }
            Thread server = serverThread;
            long since = lastTickEnd;
            if (server == null || since == 0) {
               continue;
            }
            boolean still = System.nanoTime() - since > 400_000_000L;
            if (still && (began == 0 || began == since)) {
               began = since;
               samples++;
               StackTraceElement[] frames = server.getStackTrace();
               String key = key(frames);
               if (key != null) {
                  busy++;
                  seen.merge(key, 1, Integer::sum);
               }
            } else if (began != 0) {
               if (busy > 4) {
                  log("STALL %.1f s (%d samples, %d busy) in step %s", (lastTickEnd - began) / 1e9, samples, busy, at < 0 ? "joining" : at < STEPS.size() ? STEPS.get(at).name : "end");
                  int all = busy;
                  seen.entrySet().stream().sorted((a, b) -> b.getValue() - a.getValue()).limit(6).forEach(e -> log("   %d%% %s", 100 * e.getValue() / all, e.getKey()));
               }
               seen.clear();
               began = 0;
               samples = busy = 0;
            }
         }
      }, "qc-watch");
      thread.setDaemon(true);
      thread.start();
   }

   /** The mod nearest the work and the game's method it was in; null when the thread only waits for its next tick. */
   private static String key(StackTraceElement[] frames) {
      List<String> mods = new ArrayList<>();
      String game = null;
      boolean parked = frames.length > 0 && (frames[0].getMethodName().contains("park") || frames[0].getMethodName().equals("yield0"));
      boolean chunk = false;
      for (StackTraceElement f : frames) {
         String c = f.getClassName();
         if (c.startsWith("java.") || c.startsWith("jdk.") || c.startsWith("it.unimi") || c.startsWith("com.google")) {
            continue;
         }
         if (parked && f.getMethodName().equals("waitUntilNextTick") && !chunk) {
            return null;
         }
         chunk |= f.getMethodName().startsWith("getChunk");
         String shortName = c.substring(c.lastIndexOf('.') + 1) + "." + f.getMethodName();
         if (c.startsWith("net.minecraft.") || c.startsWith("com.mojang.")) {
            game = game == null ? shortName : game;
         } else if (!c.startsWith("net.neoforged") && mods.size() < 3 && !mods.contains(shortName)) {
            mods.add(shortName);
         }
      }
      return (parked ? "waits in " : "") + game + (chunk ? " (getChunk)" : "") + " < " + mods;
   }

   @SubscribeEvent
   public static void tickStart(ServerTickEvent.Pre event) {
      tickFrom = System.nanoTime();
   }

   @SubscribeEvent(priority = EventPriority.LOWEST)
   public static void tickEnd(ServerTickEvent.Post event) {
      serverThread = Thread.currentThread();
      lastTickEnd = System.nanoTime();
      if (measuring) {
         TICKS.add(lastTickEnd - tickFrom);
      }
      MinecraftServer server = event.getServer();
      if (fighting && !server.getPlayerList().getPlayers().isEmpty()) {
         try {
            if ((boolean) trial().getMethod("step", ServerPlayer.class).invoke(null, server.getPlayerList().getPlayers().getFirst())) {
               fighting = false;
            }
         } catch (ReflectiveOperationException e) {
            HollowCrown.LOG.error("[qc] fight", e);
            fighting = false;
         }
      }
   }

   // ---------------------------------------------------------------- the frames

   @SubscribeEvent
   public static void frame(RenderFrameEvent.Post event) {
      long now = System.nanoTime();
      if (measuring && lastFrame != 0) {
         FRAMES.add(now - lastFrame);
      }
      lastFrame = now;
   }

   private static void report(Step step) {
      long[] f = FRAMES.stream().mapToLong(Long::longValue).sorted().toArray();
      long[] s;
      synchronized (TICKS) {
         s = TICKS.stream().mapToLong(Long::longValue).sorted().toArray();
      }
      if (f.length < 5) {
         log("%s: no frames", step.name);
         return;
      }
      double total = Arrays.stream(f).sum() / 1e9;
      int worst = Math.max(1, f.length / 100);
      double low = worst / (Arrays.stream(f, f.length - worst, f.length).sum() / 1e9);
      long over50 = Arrays.stream(f).filter(x -> x > 50_000_000L).count();
      Runtime r = Runtime.getRuntime();
      long gc = ManagementFactory.getGarbageCollectorMXBeans().stream().mapToLong(b -> Math.max(0, b.getCollectionTime())).sum();
      Minecraft mc = Minecraft.getInstance();
      int drawn = Math.max(1, DRAWN.values().stream().mapToInt(Integer::intValue).sum());
      StringBuilder most = new StringBuilder();
      DRAWN.entrySet().stream().sorted((a, b) -> b.getValue() - a.getValue()).limit(24).forEach(e -> most.append(String.format("%d%% %s, ", 100 * e.getValue() / drawn, e.getKey())));
      log("drawing (%d samples): %s", drawn, most);
      if (step.name.matches("f\\d.*")) {
         try {
            var told = Class.forName("com.sololeveling.client.DeepBake").getDeclaredMethod("told");
            told.setAccessible(true);
            log("halls kept: %s", told.invoke(null));
         } catch (ReflectiveOperationException e) {
            log("halls kept: cannot say (%s)", e);
         }
      }
      Map<String, Integer> near = new java.util.TreeMap<>();
      mc.level.entitiesForRendering().forEach(e -> near.merge(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).toString(), 1, Integer::sum));
      log("creatures the client has: %s; %s", near, mc.levelRenderer.getEntityStatistics());
      log("RESULT %s: fps %.0f, 1%% low %.0f, median %.1f ms, worst %.0f ms, over 50 ms %d of %d; server tick mean %.1f p95 %.1f max %.0f ms (%d ticks in %.1f s); heap %d of %d MB, gc total %d ms; rd %d sim %d; %s; at %s; %s",
         step.name, f.length / total, low, f[f.length / 2] / 1e6, f[f.length - 1] / 1e6, over50, f.length,
         s.length == 0 ? 0 : Arrays.stream(s).average().orElse(0) / 1e6, s.length == 0 ? 0 : s[(int) (s.length * 0.95)] / 1e6, s.length == 0 ? 0 : s[s.length - 1] / 1e6, s.length, total,
         (r.totalMemory() - r.freeMemory()) >> 20, r.maxMemory() >> 20, gc, mc.options.renderDistance().get(), mc.options.simulationDistance().get(),
         mc.getWindow().getWidth() + "x" + mc.getWindow().getHeight(), mc.player.blockPosition().toShortString(), mc.levelRenderer.getSectionStatistics());
   }

   // ---------------------------------------------------------------- the steps

   private static Class<?> trial() throws ClassNotFoundException {
      return Class.forName("com.sololeveling.DeepTrial");
   }

   private static void act(Minecraft mc, String action) throws Exception {
      String what = action.contains(":") ? action.substring(0, action.indexOf(':')) : action, with = action.contains(":") ? action.substring(action.indexOf(':') + 1).trim() : "";
      MinecraftServer server = mc.getSingleplayerServer();
      switch (what) {
         case "cmd" -> server.execute(() -> server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withEntity(server.getPlayerList().getPlayers().getFirst()), with));
         case "rd" -> { // the server sends as far as it has been told, so tell it, as the settings screen does on closing
            mc.options.renderDistance().set(Integer.parseInt(with));
            mc.options.broadcastOptions();
         }
         case "sim" -> mc.options.simulationDistance().set(Integer.parseInt(with));
         case "gui" -> gui = with.equals("on");
         case "go" -> go = Double.parseDouble(with);
         case "free" -> look = null;
         case "shader" -> {
            Class<?> iris = Class.forName("net.irisshaders.iris.Iris");
            Object config = iris.getMethod("getIrisConfig").invoke(null);
            config.getClass().getMethod("setShadersEnabled", boolean.class).invoke(config, !with.equals("off"));
            if (!with.equals("off")) {
               config.getClass().getMethod("setShaderPackName", String.class).invoke(config, with);
            }
            config.getClass().getMethod("save").invoke(config);
            iris.getMethod("reload").invoke(null);
            log("shader now %s", with);
         }
         case "opt" -> { // one option of the shader in use, as its own menu would write it; "opt:clear" puts the pack's own back
            Class<?> iris = Class.forName("net.irisshaders.iris.Iris");
            Object config = iris.getMethod("getIrisConfig").invoke(null);
            String pack = (String) ((java.util.Optional<?>) config.getClass().getMethod("getShaderPackName").invoke(config)).orElseThrow();
            Path file = mc.gameDirectory.toPath().resolve("shaderpacks").resolve(pack + ".txt");
            java.util.Properties all = new java.util.Properties();
            if (Files.exists(file) && !with.equals("clear")) {
               try (var in = Files.newInputStream(file)) {
                  all.load(in);
               }
            }
            for (String one : with.equals("clear") ? new String[0] : with.split(",")) {
               all.setProperty(one.substring(0, one.indexOf('=')).trim(), one.substring(one.indexOf('=') + 1).trim());
            }
            try (var out = Files.newOutputStream(file)) {
               all.store(out, null);
            }
            iris.getMethod("reload").invoke(null);
            log("shader options now %s", all);
         }
         case "occ" -> { // Sodium's fog culling (land past the fog's end is not drawn), and the game's own look through walls
            Object options = Class.forName("net.caffeinemc.mods.sodium.client.SodiumClientMod").getMethod("options").invoke(null);
            Object speed = options.getClass().getField("performance").get(options);
            if (with.startsWith("fog")) {
               speed.getClass().getField("useFogOcclusion").setBoolean(speed, with.endsWith("on"));
            } else {
               mc.smartCull = with.endsWith("on");
            }
            mc.levelRenderer.needsUpdate();
            log("culling now %s", with);
         }
         case "gfx" -> mc.options.graphicsMode().set(net.minecraft.client.GraphicsStatus.byId(Integer.parseInt(with)));
         case "at" -> {
            String[] p = with.split("\\s+");
            double x = Double.parseDouble(p[0]), z = Double.parseDouble(p[2]);
            double y = p[1].startsWith("+") ? Terrain.height((int) x, (int) z) + Double.parseDouble(p[1].substring(1)) : Double.parseDouble(p[1]);
            float yaw = Float.parseFloat(p[3]), pitch = Float.parseFloat(p[4]);
            look = new float[] {yaw, pitch};
            onServer(server, player -> {
               player.getAbilities().flying = true;
               player.onUpdateAbilities();
               player.teleportTo(server.overworld(), x, y, z, Set.of(), yaw, pitch);
            });
         }
         case "clear" -> onServer(server, player -> clear());
         case "crowd" -> onServer(server, player -> {
            clear();
            String[] p = with.split("\\s+"), ids = p[1].split(",");
            int count = Integer.parseInt(p[0]), wide = 8;
            double a = Math.toRadians(look == null ? player.getYRot() : look[0]), fx = -Math.sin(a), fz = Math.cos(a);
            net.minecraft.server.level.ServerLevel level = player.serverLevel();
            for (int i = 0; i < count; i++) {
               String id = ids[i % ids.length];
               var type = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getOptional(net.minecraft.resources.ResourceLocation.parse(id));
               net.minecraft.world.entity.Entity one = type.isEmpty() ? null : type.get().create(level);
               if (one == null) {
                  log("FAIL no such creature: %s", id);
                  continue;
               }
               double ahead = 10 + i / wide * 5, side = (i % wide - (wide - 1) / 2.0) * 4;
               one.moveTo(player.getX() + fx * ahead - fz * side, player.getY() - 4, player.getZ() + fz * ahead + fx * side, (float) Math.toDegrees(a) + 180, 0);
               one.setInvulnerable(true);
               one.setSilent(true);
               one.setNoGravity(true);
               if (one instanceof net.minecraft.world.entity.Mob mob) {
                  mob.setNoAi(true);
                  mob.setPersistenceRequired();
               }
               if (level.addFreshEntity(one)) {
                  CROWD.add(one);
               }
            }
            log("crowd of %d asked, %d stand", count, CROWD.size());
         });
         case "leave" -> onServer(server, player -> trial().getMethod("leave", ServerPlayer.class).invoke(null, player));
         case "floor" -> onServer(server, player -> trial().getMethod("enter", ServerPlayer.class, int.class).invoke(null, player, Integer.parseInt(with)));
         case "fight" -> {
            look = null;
            onServer(server, player -> {
               player.getAbilities().flying = false;
               player.onUpdateAbilities();
               trial().getMethod("fight", ServerPlayer.class, int.class).invoke(null, player, Integer.parseInt(with));
               fighting = true;
            });
         }
         case "view" -> onServer(server, player -> {
            String[] p = with.split(",");
            Class<?> plans = Class.forName("com.sololeveling.FloorPlan");
            var of = plans.getDeclaredMethod("of", int.class);
            of.setAccessible(true);
            Object plan = of.invoke(null, Integer.parseInt(p[0]));
            List<?> list = (List<?>) plans.getMethod("views").invoke(plan);
            Object view = list.get(Math.min(Integer.parseInt(p[1]), list.size() - 1));
            var show = trial().getMethod("view", ServerPlayer.class, plans, view.getClass());
            show.setAccessible(true);
            show.invoke(null, player, plan, view);
            var yaw = view.getClass().getDeclaredMethod("yaw");
            var pitch = view.getClass().getDeclaredMethod("pitch");
            yaw.setAccessible(true);
            pitch.setAccessible(true);
            look = new float[] {(float) yaw.invoke(view), (float) pitch.invoke(view)};
            log("view %s of %d: %s", with, list.size(), view);
         });
         default -> log("unknown action %s", action);
      }
   }

   private static volatile String fog = "";

   @SubscribeEvent(priority = EventPriority.LOWEST)
   public static void fog(net.neoforged.neoforge.client.event.RenderLevelStageEvent event) {
      if (event.getStage() == net.neoforged.neoforge.client.event.RenderLevelStageEvent.Stage.AFTER_SOLID_BLOCKS) {
         float[] c = com.mojang.blaze3d.systems.RenderSystem.getShaderFogColor();
         fog = String.format("fog %.0f to %.0f, alpha %.2f", com.mojang.blaze3d.systems.RenderSystem.getShaderFogStart(), com.mojang.blaze3d.systems.RenderSystem.getShaderFogEnd(), c[3]);
      }
   }

   private static final List<net.minecraft.world.entity.Entity> CROWD = new ArrayList<>();

   private static void clear() {
      CROWD.forEach(net.minecraft.world.entity.Entity::discard);
      CROWD.clear();
   }

   private interface Work {
      void run(ServerPlayer player) throws Exception;
   }

   private static void onServer(MinecraftServer server, Work work) {
      server.execute(() -> {
         try {
            work.run(server.getPlayerList().getPlayers().getFirst());
         } catch (Throwable e) {
            HollowCrown.LOG.error("[qc] FAIL in " + (at < STEPS.size() ? STEPS.get(at).name : "end"), e);
         }
      });
   }

   @SubscribeEvent(priority = EventPriority.LOWEST)
   public static void client(ClientTickEvent.Post event) {
      if (!Boolean.getBoolean("hollowcrown.shots") || STEPS.isEmpty()) {
         return;
      }
      if (!watching) {
         watch();
      }
      Minecraft mc = Minecraft.getInstance();
      if (mc.player == null || mc.level == null || mc.getSingleplayerServer() == null) {
         return;
      }
      t++;
      if (at < 0) {
         if (t == 1) {
            log("in the world after %.0f s of the game running", ManagementFactory.getRuntimeMXBean().getUptime() / 1000.0);
         }
         if (t == 100) { // the picture run sets its own window and view on its first tick
            mc.getWindow().setWindowed(1920, 1080);
         }
         if (t < 160) {
            return;
         }
         at = 0;
         t = 0;
      }
      if (at >= STEPS.size()) {
         return;
      }
      mc.options.hideGui = !gui;
      if (look != null) {
         mc.player.setYRot(look[0]);
         mc.player.setXRot(look[1]);
         mc.player.yRotO = look[0];
         mc.player.xRotO = look[1];
      }
      if (go > 0 && look != null) {
         double a = Math.toRadians(look[0]);
         mc.player.setDeltaMovement(-Math.sin(a) * go, 0, Math.cos(a) * go);
      }
      Step step = STEPS.get(at);
      if (t == 1) {
         go = 0;
         log("step %s", step.name);
         for (String action : step.actions) {
            try {
               act(mc, action);
            } catch (Exception e) {
               HollowCrown.LOG.error("[qc] FAIL " + action, e);
            }
         }
      }
      if (t == step.settle) {
         FRAMES.clear();
         TICKS.clear();
         lastFrame = 0;
         DRAWN.clear();
         renderThread = Thread.currentThread();
         measuring = true;
      }
      if (step.name.contains("tofinish") && t > step.settle && !fighting && t < step.settle + step.measure) {
         t = step.settle + step.measure; // the fight is over
      }
      if (t >= step.settle + step.measure) {
         measuring = false;
         report(step);
         log("%s: %s", step.name, fog + "; land held " + mc.level.getChunkSource().getLoadedChunksCount() + " chunks");
         String file = "qc-" + step.name + ".png";
         Screenshot.grab(mc.gameDirectory, file, mc.getMainRenderTarget(), msg -> {
         });
         at++;
         t = 0;
         if (at >= STEPS.size()) {
            log("done");
            mc.stop();
         }
      }
   }
}
