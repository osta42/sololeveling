package com.huntercampaign.client;

import com.huntercampaign.Talk;
import com.huntercampaign.Tess;
import com.sololeveling.client.Ui;
import net.minecraft.Util;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

/** What somebody says in passing, above the hotbar, and the word that Tess can be helped up. */
final class TalkHud {
   private static Talk.Passing line;
   private static long since;

   private TalkHud() {
   }

   static void say(Talk.Passing said) {
      line = said;
      since = Util.getMillis();
   }

   static void draw(GuiGraphics g, DeltaTracker delta) {
      Minecraft mc = Minecraft.getInstance();
      if (mc.options.hideGui || mc.player == null) {
         return;
      }
      Font font = mc.font;
      int middle = g.guiWidth() / 2, y = g.guiHeight() - 78;
      if (line != null && !(mc.screen instanceof TalkScreen)) {
         long age = Util.getMillis() - since, lasts = 2200L + line.line().length() * 45L;
         if (age < lasts) {
            int seen = (int)(255 * Math.min(1.0F, Math.min(age / 150.0F, (lasts - age) / 400.0F)));
            if (seen > 8) {
               Component who = Component.literal(line.who() + "  ");
               var rows = font.split(Component.literal(line.line()), Math.min(300, g.guiWidth() - 40));
               int wide = rows.stream().mapToInt(font::width).max().orElse(0) + font.width(who), x = middle - wide / 2;
               int top = y - (rows.size() - 1) * 10;
               g.fillGradient(x - 8, top - 5, x + wide + 8, y + 13, Ui.alpha(0xFF0A1C36, seen * 3 / 5), Ui.alpha(0xFF030A16, seen * 3 / 5));
               g.fill(x - 8, top - 5, x - 7, y + 13, Ui.alpha(Ui.GOLD, seen));
               g.drawString(font, who, x, top, Ui.alpha(Ui.GOLD, seen), true);
               for (FormattedCharSequence row : rows) {
                  g.drawString(font, row, x + font.width(who), top, Ui.alpha(Ui.TEXT, seen), true);
                  top += 10;
               }
            }
         } else {
            line = null;
         }
      }
      if (mc.crosshairPickEntity instanceof Tess tess && tess.down()) {
         Component help = Component.translatable("campaign.tess.down");
         g.drawString(font, help, middle - font.width(help) / 2, g.guiHeight() / 2 + 14, Ui.TEXT, true);
      }
   }
}
