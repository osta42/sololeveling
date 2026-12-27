package com.sololeveling.client;

import com.sololeveling.ClassPack;
import java.nio.file.Path;
import java.util.function.Consumer;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.LevelLoadingScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/** TRIAL ONLY: the screen's half of {@link ClassPack}. Opens the copied old world, fights on floor 10, takes pictures, quits. */
@EventBusSubscriber(modid = "solo_leveling", value = Dist.CLIENT)
public final class ClassPackClient {
   private static final String WORLD = "sl-class-old";
   private static int title, wait, stuck, step, t;
   private static boolean opened, over;
   private static volatile boolean broke;

   private ClassPackClient() {
   }

   private static void server(Consumer<ServerPlayer> what) {
      var server = Minecraft.getInstance().getSingleplayerServer();
      server.submit(() -> {
         try {
            what.accept(server.getPlayerList().getPlayers().getFirst());
         } catch (RuntimeException e) {
            ClassPack.check(false, "step %d broke off: %s", step, e);
            com.mojang.logging.LogUtils.getLogger().error(ClassPack.P + "broke off", e);
            broke = true;
         }
      }).join();
   }

   private static void quit(Minecraft mc) {
      over = true;
      ClassPack.result();
      mc.stop();
   }

   private static void shoot(Minecraft mc, String name) {
      Screenshot.grab(mc.gameDirectory, "class-old-" + name + ".png", mc.getMainRenderTarget(), msg -> {
      });
   }

   @SubscribeEvent
   public static void onTick(ClientTickEvent.Pre event) {
      if (!ClassPack.ON || over) {
         return;
      }
      Minecraft mc = Minecraft.getInstance();
      if (!opened) {
         if (mc.getOverlay() == null && mc.level == null && ++title == 60) {
            opened = true;
            mc.options.pauseOnLostFocus = false;
            mc.getWindow().setWindowed(1600, 900);
            try {
               ClassPack.remember(Path.of(mc.gameDirectory.getPath(), "saves", WORLD));
            } catch (java.io.IOException e) {
               ClassPack.check(false, "the old save cannot be read: %s", e);
               quit(mc);
               return;
            }
            mc.createWorldOpenFlows().openWorld(WORLD, () -> mc.setScreen(new TitleScreen()));
         }
         return;
      }
      if (mc.level == null || mc.player == null || mc.getSingleplayerServer() == null || mc.screen instanceof LevelLoadingScreen) {
         if (++stuck % 200 == 0) {
            ClassPack.log("waits at %s", mc.screen == null ? "no screen" : mc.screen.getClass().getSimpleName());
            // a question before the world opens (experimental settings, a backup): its first button goes on
            if (mc.level == null && mc.screen != null && mc.getSingleplayerServer() == null) {
               mc.screen.children().stream().filter(Button.class::isInstance).map(Button.class::cast).findFirst().ifPresent(Button::onPress);
            }
         }
         if (stuck > 20 * 420) {
            ClassPack.check(false, "the world did not open");
            quit(mc);
         }
         return;
      }
      if (broke) {
         quit(mc);
         return;
      }
      if (++wait < 200) {
         mc.options.renderDistance().set(8);
         mc.options.guiScale().set(3);
         return;
      }
      t++;
      switch (step) {
         case 0 -> {
            if (t == 1) {
               mc.resizeDisplay();
               mc.setScreen(new StatusScreen(StatusScreen.Page.SKILLS));
               server(ClassPack::old);
            } else if (t == 25) {
               shoot(mc, "skills");
            } else if (t == 30) {
               mc.setScreen(null);
            } else if (t == 50) {
               shoot(mc, "bar");
               next();
            }
         }
         case 1 -> {
            if (t == 1) {
               server(ClassPack::go);
            } else if (t == 240) {
               mc.resizeDisplay();
               server(ClassPack::begin);
               next();
            }
         }
         case 2 -> {
            Vec3 to = ClassPack.aim().subtract(mc.player.getEyePosition());
            mc.player.setYRot((float)Math.toDegrees(Math.atan2(to.z, to.x)) - 90.0F);
            mc.player.setXRot((float)-Math.toDegrees(Math.atan2(to.y, Math.sqrt(to.x * to.x + to.z * to.z))));
            mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
            if (mc.screen != null) {
               mc.setScreen(null);
            }
            boolean[] won = new boolean[1];
            server(p -> won[0] = ClassPack.fight(p));
            if (t % 100 == 70) {
               shoot(mc, String.format("boss-%02d", t / 100));
            }
            if (won[0]) {
               next();
            }
         }
         default -> {
            if (t == 1) {
               server(ClassPack::leave);
            } else if (t == 60) {
               quit(mc);
            }
         }
      }
   }

   private static void next() {
      step++;
      t = 0;
   }
}
