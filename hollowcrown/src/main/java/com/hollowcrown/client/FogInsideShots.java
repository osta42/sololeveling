package com.hollowcrown.client;

import com.hollowcrown.HollowCrown;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;

/**
 * The storm's own test run. It rides on runShotsClient (which opens the world and then waits at one view), only when the
 * environment names a file of steps: see hollowcrown/tools/fog-inside-shots.sh. A step is a line
 *   name r z up yaw pitch daytime ticks [option ...]
 * with options: pack=<file>|off (Iris), off (no storm, to compare frame rates), plain (without the storm's shader),
 * cmd=<command with _ for blanks>, walk=<blocks a second, forward>. The picture is taken at the last tick; the log gives
 * the frame rate over the second half of the step. A name of - takes no picture.
 */
final class FogInsideShots {
   private final List<String[]> steps = new ArrayList<>();
   private int step, t, warm;
   private long frames, from;
   private double walk;

   FogInsideShots(String file) {
      try {
         for (String line : Files.readAllLines(Path.of(file))) {
            if (!line.isBlank() && !line.startsWith("#")) {
               this.steps.add(line.trim().split("\\s+"));
            }
         }
      } catch (IOException e) {
         throw new IllegalStateException("no steps in " + file, e);
      }
   }

   @SubscribeEvent
   public void onFrame(RenderFrameEvent.Post event) {
      this.frames++;
   }

   @SubscribeEvent
   public void onTick(ClientTickEvent.Post event) {
      Minecraft mc = Minecraft.getInstance();
      var server = mc.getSingleplayerServer();
      if (mc.level == null || mc.player == null || server == null || ++this.warm < 200) {
         return;
      }
      if (this.step >= this.steps.size()) {
         HollowCrown.LOG.info("[fog inside] done");
         mc.stop();
         return;
      }
      mc.options.pauseOnLostFocus = false;
      if (mc.screen instanceof net.minecraft.client.gui.screens.PauseScreen) {
         mc.setScreen(null);
      }
      String[] s = this.steps.get(this.step);
      int ticks = Integer.parseInt(s[7]), now = this.t++;
      if (now == 0) {
         ears(mc);
         mc.options.hideGui = true;
         mc.options.enableVsync().set(false);
         mc.options.framerateLimit().set(260);
         FogInside.off = FogInside.plain = false;
         this.walk = 0;
         String command = null;
         for (int i = 8; i < s.length; i++) {
            if (s[i].equals("off")) {
               FogInside.off = true;
            } else if (s[i].equals("plain")) {
               FogInside.plain = true;
            } else if (s[i].startsWith("pack=")) {
               pack(s[i].substring(5));
            } else if (s[i].startsWith("walk=")) {
               this.walk = Double.parseDouble(s[i].substring(5));
            } else if (s[i].startsWith("cmd=")) {
               command = s[i].substring(4).replace('_', ' ');
            }
         }
         double r = Double.parseDouble(s[1]), z = Double.parseDouble(s[2]), up = Double.parseDouble(s[3]);
         float yaw = Float.parseFloat(s[4]), pitch = Float.parseFloat(s[5]);
         long time = Long.parseLong(s[6]);
         String run = command;
         server.execute(() -> {
            ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
            ServerLevel level = server.overworld();
            if (run != null) {
               server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withSuppressedOutput(), run);
            }
            level.setDayTime(time);
            level.setWeatherParameters(100000, 0, false, false);
            level.getChunk((int) r >> 4, (int) z >> 4);
            player.getAbilities().flying = player.isCreative();
            player.onUpdateAbilities();
            player.teleportTo(level, r + 0.5, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (int) r, (int) z) + up, z + 0.5, Set.of(), yaw, pitch);
         });
      }
      if (this.walk != 0 && now > 2) {
         double yaw = Math.toRadians(mc.player.getYRot());
         mc.player.setPos(mc.player.getX() - Math.sin(yaw) * this.walk / 20, mc.player.getY(), mc.player.getZ() + Math.cos(yaw) * this.walk / 20);
      }
      if (now == ticks / 2) {
         this.frames = 0;
         this.from = System.nanoTime();
      } else if (now >= ticks) {
         double fps = this.frames / ((System.nanoTime() - this.from) * 1.0E-9);
         double r = Math.hypot(mc.player.getX(), mc.player.getZ());
         HollowCrown.LOG.info("[fog inside] {} fps={} r={} within={} strength={} surge/flare={} sound={} options={}", s[0], String.format("%.1f", fps), String.format("%.1f", r), FogInside.within(), FogInside.strength(),
               FogInside.state(), FogSound.state(), String.join(" ", java.util.Arrays.copyOfRange(s, 8, s.length)));
         if (!s[0].equals("-")) {
            String file = "hc-fogin-" + s[0] + ".png";
            Screenshot.grab(mc.gameDirectory, file, mc.getMainRenderTarget(), msg -> HollowCrown.LOG.info("[fog inside] {}", file));
         }
         this.step++;
         this.t = 0;
      }
   }

   /**
    * Test clients are mute (master volume 0), and the game then starts no sound at all. This only tells the engine that
    * its ears are open; the sound card's own volume stays at 0, so the streams run and nobody hears them.
    */
   private static void ears(Minecraft mc) {
      try {
         var engineField = net.minecraft.client.sounds.SoundManager.class.getDeclaredField("soundEngine");
         engineField.setAccessible(true);
         Object engine = engineField.get(mc.getSoundManager());
         var listenerField = net.minecraft.client.sounds.SoundEngine.class.getDeclaredField("listener");
         listenerField.setAccessible(true);
         Object listener = listenerField.get(engine);
         var gain = com.mojang.blaze3d.audio.Listener.class.getDeclaredField("gain");
         gain.setAccessible(true);
         gain.setFloat(listener, 1.0F);
      } catch (ReflectiveOperationException e) {
         HollowCrown.LOG.warn("[fog inside] the sounds cannot be tried while mute: {}", e.toString());
      }
   }

   private static void pack(String name) {
      try {
         Class<?> iris = Class.forName("net.irisshaders.iris.Iris");
         Object config = iris.getMethod("getIrisConfig").invoke(null);
         boolean on = !name.equals("off");
         if (on) {
            config.getClass().getMethod("setShaderPackName", String.class).invoke(config, name);
         }
         config.getClass().getMethod("setShadersEnabled", boolean.class).invoke(config, on);
         // the reload reads the settings file again: what is not saved is lost
         config.getClass().getMethod("save").invoke(config);
         iris.getMethod("reload").invoke(null);
         HollowCrown.LOG.info("[fog inside] shader pack {}", name);
      } catch (ReflectiveOperationException e) {
         HollowCrown.LOG.error("[fog inside] could not set the shader pack", e);
      }
   }
}
