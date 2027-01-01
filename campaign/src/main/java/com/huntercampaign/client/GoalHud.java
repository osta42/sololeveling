package com.huntercampaign.client;

import com.huntercampaign.Steps;
import com.sololeveling.client.Ui;
import java.util.List;
import net.minecraft.Util;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;

/** The goal now, always on the left of the screen, large for a moment when it changes; and the cards between chapters. */
final class GoalHud {
   static Steps.Goal goal = new Steps.Goal("", "", "", List.of(), false);
   private static long changed = -100000L;
   private static Steps.Card card;
   private static long carded;
   private static final long CARD = 4200L;

   private GoalHud() {
   }

   static void take(Steps.Goal next) {
      boolean other = next.fresh() && !next.goal().isEmpty() && !next.goal().equals(goal.goal());
      goal = next;
      if (other) {
         changed = Util.getMillis();
         Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.AMETHYST_BLOCK_CHIME, 0.8F, 0.6F));
      }
   }

   static void take(Steps.Card next) {
      card = next;
      carded = Util.getMillis();
   }

   static void draw(GuiGraphics g, DeltaTracker delta) {
      Minecraft mc = Minecraft.getInstance();
      if (mc.player == null) {
         return;
      }
      if (!mc.options.hideGui && !(mc.screen instanceof JournalScreen) && !goal.goal().isEmpty() && !mc.getDebugOverlay().showDebugScreen()) {
         line(g, mc.font);
      }
      card(g, mc.font);
   }

   private static java.lang.reflect.Field column;
   private static boolean asked;

   /** Where the goal begins: a third down the screen, or under Solo Leveling's own boxes on the left (a hunt, a gate, party and pets) when they reach further. */
   static int top(GuiGraphics g) {
      int third = g.guiHeight() / 3;
      try {
         if (!asked) {
            asked = true;
            column = Class.forName("com.sololeveling.client.CombatHud").getDeclaredField("leftBottom");
            column.setAccessible(true);
         }
         return column == null ? third : Math.min(Math.max(third, column.getInt(null) + 6), g.guiHeight() * 2 / 3);
      } catch (ReflectiveOperationException e) {
         column = null;
         return third;
      }
   }

   private static void line(GuiGraphics g, Font font) {
      float since = Util.getMillis() - changed, glow = Math.clamp(1.0F - since / 4000.0F, 0.0F, 1.0F), in = Math.clamp(since / 350.0F, 0.0F, 1.0F);
      List<FormattedCharSequence> rows = font.split(Component.literal(goal.goal()), 130);
      int wide = Math.max(rows.stream().mapToInt(font::width).max().orElse(0), goal.lasting().isEmpty() ? 0 : font.width(goal.lasting()) + 8);
      int x = 10 - Math.round((1.0F - in) * 30.0F), y = top(g), tall = rows.size() * 10 + (goal.lasting().isEmpty() ? 0 : 11);
      g.fillGradient(x - 5, y - 4, x + wide + 7, y + tall + 2, Ui.alpha(0xFF0A1C36, 110 + (int)(90 * glow)), Ui.alpha(0xFF030A16, 90 + (int)(90 * glow)));
      g.fill(x - 6, y - 4, x - 5, y + tall + 2, Ui.GOLD);
      if (glow > 0.0F) {
         g.renderOutline(x - 6, y - 5, wide + 14, tall + 8, Ui.alpha(Ui.CYAN, (int)(200 * glow)));
      }
      for (FormattedCharSequence row : rows) {
         g.drawString(font, row, x, y, Ui.TEXT, true);
         y += 10;
      }
      if (!goal.lasting().isEmpty()) {
         g.drawString(font, goal.lasting(), x, y + 1, Ui.DIM, true);
      }
   }

   /**
    * Over everything else on the screen, and still on it: the game puts each layer 200 further to the front and sees no further
    * than the last of them, so that a fixed step forward was out of sight among the many layers of the whole pack.
    */
   static void above(GuiGraphics g, float below) {
      float front = net.neoforged.neoforge.client.ClientHooks.getGuiFarPlane() - 11000.0F - below;
      g.pose().translate(0.0F, 0.0F, front - g.pose().last().pose().m32());
   }

   private static void card(GuiGraphics g, Font font) {
      if (card == null) {
         return;
      }
      long age = Util.getMillis() - carded;
      if (age > CARD) {
         card = null;
         return;
      }
      int black = (int)(255 * Math.clamp((CARD - age) / 900.0F, 0.0F, 1.0F)), white = (int)(255 * Math.clamp(Math.min((age - 500) / 600.0F, (CARD - 700 - age) / 600.0F), 0.0F, 1.0F));
      g.pose().pushPose();
      above(g, 100.0F);
      g.fill(0, 0, g.guiWidth(), g.guiHeight(), black << 24);
      if (white > 8) {
         int y = g.guiHeight() / 2;
         Ui.textScaled(g, font, Component.literal(card.small()), g.guiWidth() / 2.0F, y - 26, 1.0F, Ui.alpha(0xFFB8C4CE, white));
         Ui.textScaled(g, font, Component.literal(card.large()), g.guiWidth() / 2.0F, y - 10, 3.0F, Ui.alpha(0xFFFFFFFF, white));
      }
      g.pose().popPose();
   }
}
