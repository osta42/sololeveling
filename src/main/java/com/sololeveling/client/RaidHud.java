package com.sololeveling.client;

import com.sololeveling.PlayerData;
import com.sololeveling.Raids;
import com.sololeveling.Rank;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

/** The raid on the HUD: a tracker box in the stack under the level label, and the short results box when it ends. */
final class RaidHud {
   static final int H = 38;
   static final int RESULT_W = 168;
   static final int RESULT_H = 74;

   private RaidHud() {
   }

   /** Draws the box at y and returns its height, or 0 when the hunter is neither in a raid nor at an entrance. */
   static int render(GuiGraphics g, Minecraft mc, PlayerData data, long time, int y) {
      int state = Raids.state(data);
      if (state == Raids.NONE || mc.gui.getDebugOverlay().showDebugScreen()) {
         return 0;
      }
      Font font = mc.font;
      Raids.Info info = Raids.info(data);
      Rank rank = PartyClient.rank(info.rank());
      int color = rank.color;
      Component name = Raids.title(info.id());
      int x = 6;
      if (state == Raids.ENTRANCE) {
         Component title = Component.translatable("hud.solo_leveling.raid.entrance", rank.name());
         int back = Raids.backIn(data);
         Component line = back > 0 ? Component.translatable("hud.solo_leveling.raid.back", back)
            : Component.translatable("hud.solo_leveling.raid.open", SoloLevelingClient.BOARD.getTranslatedKeyMessage());
         int w = Math.max(Math.max(font.width(title), font.width(name)), font.width(line)) + 14;
         g.fillGradient(x, y, x + w, y + H, 0xB00A1C36, 0xB0030A16);
         g.renderOutline(x, y, w, H, Ui.alpha(color, 0xA0));
         g.fill(x, y, x + 2, y + H, color);
         g.drawString(font, title, x + 7, y + 4, color, true);
         g.drawString(font, name, x + 7, y + 15, Ui.TEXT, true);
         g.drawString(font, line, x + 7, y + 26, back > 0 ? Ui.GOLD : Ui.DIM, true);
         return H;
      }
      Component title = Component.translatable("hud.solo_leveling.raid", rank.name());
      Component clock = Component.literal(Raids.clock(time - data.time("raid.since")));
      int boss = data.num("raid.boss");
      Component line = boss == Raids.BOSS_DEAD ? Component.translatable("hud.solo_leveling.raid.boss.dead")
         : Component.translatable("hud.solo_leveling.raid.mobs", data.num("raid.mobs"));
      int pipsW = Raids.MAX_DEATHS * 7 - 2;
      int w = Math.max(Math.max(font.width(title) + 12 + font.width(clock), font.width(name)), font.width(line) + 10 + pipsW) + 14;
      w = Math.max(w, 110);
      g.fillGradient(x, y, x + w, y + H, 0xB00A1C36, 0xB0030A16);
      g.renderOutline(x, y, w, H, Ui.alpha(color, 0xA0));
      g.fill(x, y, x + 2, y + H, color);
      g.drawString(font, title, x + 7, y + 4, color, true);
      g.drawString(font, clock, x + w - 6 - font.width(clock), y + 4, Ui.TEXT, true);
      g.drawString(font, name, x + 7, y + 15, Ui.TEXT, true);
      if (boss == Raids.BOSS_ALIVE) {
         // the boss's health in place of the count line once it has been hurt
         int hp = data.num("raid.boss.hp");
         if (hp < 100) {
            Ui.bar(g, x + 7, y + 27, w - 20 - pipsW, 6, hp / 100.0F, 0xFFFF6B6B, 0xFFA02030);
         } else {
            g.drawString(font, line, x + 7, y + 26, Ui.DIM, true);
         }
      } else {
         g.drawString(font, line, x + 7, y + 26, boss == Raids.BOSS_DEAD ? Ui.GOLD : Ui.DIM, true);
      }
      deaths(g, x + w - 6 - pipsW, y + 27, data.num("raid.deaths"));
      return H;
   }

   /** Three small squares: one fills red for each death, and the third moves the hunter's gear to the entrance. */
   static void deaths(GuiGraphics g, int x, int y, int deaths) {
      for (int i = 0; i < Raids.MAX_DEATHS; i++) {
         boolean spent = i < deaths;
         g.fill(x + i * 7, y, x + i * 7 + 5, y + 5, spent ? PartyClient.RED : 0x60102030);
         g.renderOutline(x + i * 7, y, 5, 5, spent ? 0xFFFFB0B0 : 0xFF3A566E);
      }
   }

   /** The results box at the right edge, for a few seconds after a raid ends. */
   static void renderResult(GuiGraphics g, Minecraft mc, PlayerData data, long time) {
      long left = data.time("raid.result.until") - time;
      if (left <= 0L || left > Raids.RESULT_TICKS) {
         return;
      }
      List<Raids.Entry> log = Raids.log(data);
      if (log.isEmpty()) {
         return;
      }
      Raids.Entry entry = log.getFirst();
      float in = Math.clamp((Raids.RESULT_TICKS - left) / 5.0F, 0.0F, 1.0F) * Math.clamp(left / 8.0F, 0.0F, 1.0F);
      in = 1.0F - (1.0F - in) * (1.0F - in);
      int x = g.guiWidth() - Math.round((RESULT_W + 8) * in);
      int y = g.guiHeight() / 2 - 6;
      result(g, mc.font, entry, x, y, RESULT_W);
   }

   /** The summary of one finished raid: the same box on the HUD and on the Raids page. */
   static void result(GuiGraphics g, Font font, Raids.Entry entry, int x, int y, int w) {
      Rank rank = PartyClient.rank(entry.rank());
      int color = entry.cleared() ? Ui.GOLD : Ui.DIM;
      Ui.panel(g, x, y, w, RESULT_H);
      g.fill(x, y, x + 2, y + RESULT_H, color);
      Ui.text(g, font, Component.translatable(entry.cleared() ? "hud.solo_leveling.raid.cleared" : "hud.solo_leveling.raid.left"), x + 9, y + 6, color);
      Component letter = Component.literal(rank.name());
      int badge = font.width(letter) + 6;
      g.fill(x + w - 8 - badge, y + 4, x + w - 8, y + 15, Ui.alpha(rank.color, 0x30));
      g.renderOutline(x + w - 8 - badge, y + 4, badge, 11, Ui.alpha(rank.color, 0xC0));
      Ui.text(g, font, letter, x + w - 8 - badge + 3, y + 6, rank.color);
      Ui.text(g, font, Component.literal(font.plainSubstrByWidth(Raids.title(entry.id()).getString(), w - 17)), x + 9, y + 18, Ui.TEXT);
      Ui.divider(g, x + 9, x + w - 8, y + 30);
      int half = (w - 17) / 2;
      stat(g, font, "hud.solo_leveling.raid.time", Component.literal(Raids.clock(entry.ticks())), x + 9, y + 36, half - 6, Ui.TEXT);
      stat(g, font, "hud.solo_leveling.raid.kills", Component.literal(Integer.toString(entry.kills())), x + 9 + half + 6, y + 36, half - 6, Ui.TEXT);
      stat(g, font, "hud.solo_leveling.raid.deaths", Component.literal(Integer.toString(entry.deaths())), x + 9, y + 47, half - 6, entry.deaths() > 0 ? PartyClient.RED : Ui.TEXT);
      stat(g, font, "hud.solo_leveling.raid.xp", Component.literal(Long.toString(entry.xp())), x + 9 + half + 6, y + 47, half - 6, Ui.CYAN);
      Ui.text(g, font, Component.translatable(entry.boss() == Raids.BOSS_DEAD ? "hud.solo_leveling.raid.boss.dead" : entry.boss() == Raids.BOSS_ALIVE ? "hud.solo_leveling.raid.boss.alive" : "hud.solo_leveling.raid.boss.none"), x + 9, y + 60,
         entry.boss() == Raids.BOSS_DEAD ? Ui.GOLD : entry.boss() == Raids.BOSS_ALIVE ? Ui.DIM : Ui.FAINT);
   }

   private static void stat(GuiGraphics g, Font font, String key, Component value, int x, int y, int w, int color) {
      Ui.text(g, font, Component.translatable(key), x, y, Ui.DIM);
      Ui.textRight(g, font, value, x + w, y, color);
   }
}
