package com.sololeveling.client;

import com.sololeveling.Camps;
import com.sololeveling.Families;
import com.sololeveling.Net;
import com.sololeveling.PlayerData;
import java.lang.reflect.Field;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.DeathScreen;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.client.event.ScreenEvent;

/**
 * Camps on the client: the clear's tracker in the HUD's left stack, the System's camp-clear quest (a question
 * answered with the same two keys as a ready check), and the camp map and respawn screens when the server sends them.
 */
final class CampHud {
   static final int H = 38;
   static final int QUEST_W = 214;
   static final int QUEST_H = 112;
   /** The respawn choices sent at the last death, waiting for the death screen. */
   static Net.CampMap pendingRespawn;
   private static int clockCamp;
   private static long clockStart;

   private CampHud() {
   }

   // ---------------------------------------------------------------- screens

   static void onMap(Net.CampMap map) {
      Minecraft mc = Minecraft.getInstance();
      if (map.mode() == Camps.MAP_RESPAWN) {
         pendingRespawn = map;
         if (mc.screen instanceof DeathScreen death && !(death instanceof CampRespawnScreen)) {
            mc.setScreen(respawnScreen(death));
         }
         return;
      }
      if (mc.player != null && (mc.screen == null || mc.screen instanceof CampScreen)) {
         mc.setScreen(new CampScreen(map));
      }
   }

   /** The game's death screen is swapped for the System's when the server has offered camps. Never in hardcore. */
   static void onOpening(ScreenEvent.Opening event) {
      Minecraft mc = Minecraft.getInstance();
      if (event.getNewScreen() instanceof DeathScreen death && !(death instanceof CampRespawnScreen) && pendingRespawn != null && mc.level != null
         && !mc.level.getLevelData().isHardcore()) {
         event.setNewScreen(respawnScreen(death));
      }
   }

   private static CampRespawnScreen respawnScreen(DeathScreen death) {
      Net.CampMap map = pendingRespawn;
      pendingRespawn = null;
      return new CampRespawnScreen(cause(death), map);
   }

   /** What killed the hunter, as the game's own screen would say it. */
   private static Component cause(DeathScreen death) {
      try {
         Field field = DeathScreen.class.getDeclaredField("causeOfDeath");
         field.setAccessible(true);
         return (Component)field.get(death);
      } catch (ReflectiveOperationException | RuntimeException e) {
         return null;
      }
   }

   static void clear() {
      pendingRespawn = null;
      clockCamp = 0;
   }

   // ---------------------------------------------------------------- the tracker

   /** Draws the box at y and returns its height, or 0 when the hunter is not in a camp being cleared. */
   static int render(GuiGraphics g, Minecraft mc, PlayerData data, int y) {
      int camp = data.num("camp.hud");
      if (camp == 0 || mc.gui.getDebugOverlay().showDebugScreen()) {
         clockCamp = 0;
         return 0;
      }
      // the server sends the seconds now and then; the clock runs here between
      long now = System.currentTimeMillis();
      long seconds = data.num("camp.time");
      if (clockCamp != camp || Math.abs((now - clockStart) / 1000L - seconds) > 6L) {
         clockCamp = camp;
         clockStart = now - seconds * 1000L;
      }
      long elapsed = (now - clockStart) / 1000L;
      Font font = mc.font;
      int x = 6;
      int color = CampMapView.RED;
      Component title = Component.translatable("hud.solo_leveling.camp");
      Component clock = Component.literal(elapsed / 60L + ":" + String.format(java.util.Locale.ROOT, "%02d", elapsed % 60L));
      Component name = Camps.title(data.extra.getString("camp.name"));
      int left = data.num("camp.left");
      int total = Math.max(1, data.num("camp.total"));
      boolean elite = data.num("camp.elite") == 1;
      Component line = Component.translatable("hud.solo_leveling.camp.left", left, total);
      Component eliteMark = Component.translatable(elite ? "hud.solo_leveling.camp.elite" : "hud.solo_leveling.camp.elite.down");
      int w = Math.max(Math.max(font.width(title) + 12 + font.width(clock), font.width(name)), font.width(line) + 8 + font.width(eliteMark)) + 14;
      w = Math.max(w, 120);
      g.fillGradient(x, y, x + w, y + H, 0xB00A1C36, 0xB0030A16);
      g.renderOutline(x, y, w, H, Ui.alpha(color, 0xA0));
      g.fill(x, y, x + 2, y + H, color);
      g.drawString(font, title, x + 7, y + 4, color, true);
      g.drawString(font, clock, x + w - 6 - font.width(clock), y + 4, Ui.TEXT, true);
      g.drawString(font, name, x + 7, y + 15, Ui.TEXT, true);
      int barW = w - 14 - font.width(eliteMark) - 6;
      Ui.bar(g, x + 7, y + 27, barW, 6, left / (float)total, 0xFFFF6B6B, 0xFFA02030);
      g.drawString(font, eliteMark, x + w - 6 - font.width(eliteMark), y + 26, elite ? Ui.GOLD : Ui.FAINT, true);
      return H;
   }

   // ---------------------------------------------------------------- the quest

   /** The System's camp-clear quest, at the right edge: the camp, its land, its garrison, the party, what it unlocks. */
   static void quest(GuiGraphics g, Minecraft mc, Net.Prompt open, long at, long until) {
      Font font = mc.font;
      long now = System.currentTimeMillis();
      float in = Math.clamp((now - at) / 180.0F, 0.0F, 1.0F);
      in = 1.0F - (1.0F - in) * (1.0F - in);
      int w = Math.max(QUEST_W, font.width(Camps.title(open.who())) + 60);
      int x = g.guiWidth() - Math.round((w + 8) * in);
      int y = g.guiHeight() / 2 - QUEST_H / 2 - 20;
      Ui.panel(g, x, y, w, QUEST_H);
      g.fill(x, y, x + 2, y + QUEST_H, Ui.GOLD);
      long seconds = Math.max(0L, (until - now + 999L) / 1000L);
      Ui.text(g, font, Component.translatable("prompt.solo_leveling.camp"), x + 9, y + 6, Ui.CYAN);
      Ui.textRight(g, font, Component.translatable("prompt.solo_leveling.seconds", seconds), x + w - 8, y + 6, seconds <= 5L ? PartyClient.RED : Ui.DIM);
      Ui.text(g, font, Component.translatable("prompt.solo_leveling.camp.clear", Camps.title(open.who())), x + 9, y + 18, Ui.TEXT);
      Ui.divider(g, x + 9, x + w - 8, y + 30);
      int b = open.b();
      Families.Family family = Families.Family.at(Camps.packedFamily(b));
      int size = PartyClient.state.id() == 0 ? 1 : PartyClient.state.members().size();
      row(g, font, x, w, y + 35, "prompt.solo_leveling.camp.land", Component.translatable("hud.solo_leveling.level", Camps.packedLand(b)), Ui.TEXT);
      row(g, font, x, w, y + 45, "prompt.solo_leveling.camp.family",
         family == null ? Component.translatable("prompt.solo_leveling.camp.family.none") : Component.translatable(family.key()), family == null ? Ui.DIM : family.color);
      row(g, font, x, w, y + 55, "prompt.solo_leveling.camp.garrison", Component.translatable("prompt.solo_leveling.camp.garrison.size", Camps.packedGarrison(b)), Ui.TEXT);
      row(g, font, x, w, y + 65, "prompt.solo_leveling.camp.party",
         Component.translatable(size > 1 ? "prompt.solo_leveling.camp.party.ready" : "prompt.solo_leveling.camp.party.alone", size), Ui.TEXT);
      Ui.text(g, font, Component.translatable("prompt.solo_leveling.camp.reward"), x + 9, y + 77, Ui.GOLD);
      float left = Math.clamp((until - now) / (float)Math.max(1L, until - at), 0.0F, 1.0F);
      g.fill(x + 9, y + 89, x + w - 8, y + 90, 0xFF12304A);
      g.fill(x + 9, y + 89, x + 9 + Math.round((w - 17) * left), y + 90, Ui.GOLD);
      int kx = PartyClient.keycap(g, font, x + 9, y + 95, SoloLevelingClient.ACCEPT.getTranslatedKeyMessage(), Component.translatable("prompt.solo_leveling.camp.accept"),
         PartyClient.GREEN);
      PartyClient.keycap(g, font, kx + 12, y + 95, SoloLevelingClient.DECLINE.getTranslatedKeyMessage(), Component.translatable("prompt.solo_leveling.camp.decline"),
         PartyClient.RED);
   }

   private static void row(GuiGraphics g, Font font, int x, int w, int y, String key, Component value, int color) {
      Ui.text(g, font, Component.translatable(key), x + 9, y, Ui.DIM);
      Ui.textRight(g, font, value, x + w - 8, y, color);
   }
}
