package com.hollowcrown.client;

import com.hollowcrown.CitadelWalk;
import com.hollowcrown.HollowCrown;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.GenericMessageScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/** Opens the last screenshot run's world again for {@link CitadelWalk}'s reload run, and quits when that is over. */
@EventBusSubscriber(modid = HollowCrown.MODID, value = Dist.CLIENT)
public final class CitadelReload {
   private static final boolean ON = Boolean.getBoolean("hollowcrown.citadelreload");
   private static int ticks;
   private static boolean opened, closed;

   private CitadelReload() {
   }

   @SubscribeEvent
   public static void onTick(ClientTickEvent.Post event) {
      Minecraft mc = Minecraft.getInstance();
      if (CitadelWalk.reopen && !CitadelWalk.reopened) {
         if (mc.level != null && !closed) {
            closed = true;
            mc.level.disconnect();
            mc.disconnect(new GenericMessageScreen(Component.translatable("menu.savingLevel")));
            mc.setScreen(new TitleScreen());
            HollowCrown.LOG.info("[citadel walk] the world is closed");
         } else if (closed && mc.level == null && ++ticks == 60) {
            CitadelWalk.reopened = true;
            mc.createWorldOpenFlows().openWorld("hollowcrown-shots", () -> mc.setScreen(new TitleScreen()));
         }
         return;
      }
      if (CitadelWalk.reopened && mc.level == null && mc.screen != null && ++ticks % 100 == 0) {
         // a warning in the way of the world (an experimental world, a backup): go on
         HollowCrown.LOG.info("[citadel walk] waiting at {}", mc.screen.getClass().getSimpleName());
         int skip = mc.screen instanceof net.minecraft.client.gui.screens.BackupConfirmScreen ? 1 : mc.screen instanceof net.minecraft.client.gui.screens.ConfirmScreen ? 0 : -1;
         if (skip >= 0) {
            ((net.minecraft.client.gui.components.Button) mc.screen.children().stream().filter(c -> c instanceof net.minecraft.client.gui.components.Button).skip(skip).findFirst().orElseThrow()).onPress();
         }
      }
      if (!ON) {
         return;
      }
      if (!opened && mc.getOverlay() == null && mc.level == null && ++ticks == 100) {
         opened = true;
         mc.options.pauseOnLostFocus = false;
         mc.createWorldOpenFlows().openWorld("hollowcrown-shots", () -> mc.setScreen(new TitleScreen()));
      } else if (opened && mc.level != null && mc.screen != null && !(mc.screen instanceof net.minecraft.client.gui.screens.LevelLoadingScreen)) {
         mc.setScreen(null);
      }
      if (CitadelWalk.over || ++ticks > 20 * 300) {
         mc.stop();
      }
   }
}
