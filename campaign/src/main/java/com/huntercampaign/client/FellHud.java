package com.huntercampaign.client;

import com.huntercampaign.Steps;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Pose;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/** On the ground: the eyes are low, the edges of the sight are dark, and it comes back slowly. */
final class FellHud {
   private static int left, all = 1;

   private FellHud() {
   }

   static void take(Steps.Fell fell) {
      left = all = Math.max(1, fell.ticks());
   }

   static void tick(ClientTickEvent.Post event) {
      var me = Minecraft.getInstance().player;
      if (left <= 0 || me == null) {
         left = 0;
         return;
      }
      me.setForcedPose(--left > 8 ? Pose.SWIMMING : null);
   }

   static void draw(GuiGraphics g, DeltaTracker delta) {
      if (left <= 0) {
         return;
      }
      float gone = (all - left + delta.getGameTimeDeltaPartialTick(false)) / all;
      float dark = Mth.clamp(1.0F - gone, 0.0F, 1.0F), beat = 0.85F + 0.15F * Mth.sin(gone * 28.0F);
      int w = g.guiWidth(), h = g.guiHeight();
      // the first moment is white, then black from the edges in
      if (all - left < 4) {
         g.fill(0, 0, w, h, (int)(150 * (1.0F - (all - left) / 4.0F)) << 24 | 0xFFFFFF);
      }
      int edge = (int)(235 * dark * beat) << 24, mid = (int)(95 * dark) << 24;
      g.fill(0, 0, w, h, mid);
      g.fillGradient(0, 0, w, h / 2, edge, 0);
      g.fillGradient(0, h / 2, w, h, 0, edge);
   }
}
