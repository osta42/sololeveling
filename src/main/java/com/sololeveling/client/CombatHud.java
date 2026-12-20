package com.sololeveling.client;

import com.sololeveling.Combat;
import com.sololeveling.Mobs;
import com.sololeveling.PlayerData;
import com.sololeveling.Rank;
import com.sololeveling.Sys;
import com.sololeveling.Trials;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;

/** The fighting part of the HUD: the target frame, the stamina bar, the parry and stagger flashes and the trial tracker. */
final class CombatHud {
   private static final long KEEP_TARGET = 2500L;
   private static final long FLASH = 800L;
   static final int FRAME_W = 150;
   static final int FRAME_H = 36;

   private static LivingEntity target;
   private static long targetSeen;
   private static Component flash;
   private static int flashColor;
   private static long flashAt;
   /** Where the boss bars end this frame, and the value being gathered for the next. */
   private static int bossBottom;
   private static int bossBottomNext;
   /** Test hook: a target to show whatever the crosshair is on. */
   static LivingEntity forcedTarget;

   private CombatHud() {
   }

   static void clear() {
      target = null;
      forcedTarget = null;
      flash = null;
   }

   /** Called for every boss bar the game draws. */
   static void onBossBar(int y, int increment) {
      bossBottomNext = Math.max(bossBottomNext, y + increment);
   }

   /** How far the top-centre HUD must move down to clear the boss bars. */
   static int topOffset() {
      return bossBottom > 0 ? Math.max(0, bossBottom - 8) : 0;
   }

   static void flash(String key, int color) {
      flash = Component.translatable(key);
      flashColor = color;
      flashAt = System.currentTimeMillis();
   }

   static void render(GuiGraphics g, Minecraft mc, boolean messageShown) {
      bossBottom = bossBottomNext;
      bossBottomNext = 0;
      PlayerData data = Sys.data(mc.player);
      long time = mc.level.getGameTime();
      boolean trial = trial(g, mc, data, time);
      int boxY = trial ? 59 : 28;
      if (HuntHud.render(g, mc, data, time, boxY)) {
         boxY += HuntHud.H + 4;
      }
      if (HuntHud.renderGate(g, mc, data, time, boxY)) {
         boxY += 31;
      }
      if (HuntHud.renderSpire(g, mc, data, time, boxY)) {
         boxY += 31;
      }
      int sealed = GateHud.render(g, mc, data, time, boxY);
      if (sealed > 0) {
         boxY += sealed + 4;
      }
      int raid = RaidHud.render(g, mc, data, time, boxY);
      if (raid > 0) {
         boxY += raid + 4;
      }
      int camp = CampHud.render(g, mc, data, boxY);
      if (camp > 0) {
         boxY += camp + 4;
      }
      PartyClient.frames(g, mc, boxY);
      RaidHud.renderResult(g, mc, data, time);
      PartyClient.renderPrompt(g, mc);
      if (mc.screen != null) {
         return;
      }
      stamina(g, mc, data, time);
      flashText(g, mc);
      long now = System.currentTimeMillis();
      if (forcedTarget != null) {
         target = forcedTarget;
         targetSeen = now;
      } else if (mc.crosshairPickEntity instanceof LivingEntity living && living.isAlive() && !(living instanceof ArmorStand) && !living.isInvisibleTo(mc.player)) {
         target = living;
         targetSeen = now;
      }
      if (target != null && (now - targetSeen > KEEP_TARGET || !target.isAlive() || target.isRemoved())) {
         target = null;
      }
      // a boss with its own bar on screen already shows its level, health and posture there
      if (target != null && !BossBars.hasBar(target)) {
         frame(g, mc, target, (g.guiWidth() - FRAME_W) / 2, 8 + topOffset() + (messageShown ? 46 : 0));
      }
   }

   /** Name, level and rank, health, and posture under it. */
   private static void frame(GuiGraphics g, Minecraft mc, LivingEntity entity, int x, int y) {
      Font font = mc.font;
      int posture = entity.hasData(Mobs.POSTURE) ? entity.getData(Mobs.POSTURE) : 0;
      boolean staggered = posture >= Combat.STAGGERED;
      g.fillGradient(x, y, x + FRAME_W, y + FRAME_H, 0xC00A1C36, 0xC0030A16);
      g.renderOutline(x, y, FRAME_W, FRAME_H, staggered ? Ui.GOLD : 0x902FA8E0);
      int level = Mobs.shownLevel(entity);
      int right = x + FRAME_W - 6;
      if (level > 0) {
         Rank rank = Rank.of(level);
         Component letter = Component.literal(rank.name());
         int badgeW = font.width(letter) + 6;
         g.fill(right - badgeW, y + 4, right, y + 15, Ui.alpha(rank.color, 0x30));
         g.renderOutline(right - badgeW, y + 4, badgeW, 11, Ui.alpha(rank.color, 0xC0));
         g.drawString(font, letter, right - badgeW + 3, y + 6, rank.color, false);
         Component lv = Component.translatable("hud.solo_leveling.level", level);
         right -= badgeW + 4 + font.width(lv);
         g.drawString(font, lv, right, y + 6, Ui.TEXT, true);
         right -= 6;
      }
      String name = font.plainSubstrByWidth(entity.getDisplayName().getString(), right - x - 6);
      g.drawString(font, name, x + 6, y + 6, staggered ? Ui.GOLD : Ui.BRIGHT, true);
      float health = Math.clamp(entity.getHealth() / Math.max(1.0F, entity.getMaxHealth()), 0.0F, 1.0F);
      Ui.bar(g, x + 6, y + 18, FRAME_W - 12, 11, health, 0xFFFF6A6A, 0xFFA01E2C);
      // the numbers, on the bar
      String numbers = amount(entity.getHealth()) + " / " + amount(entity.getMaxHealth());
      g.drawString(font, numbers, x + (FRAME_W - font.width(numbers)) / 2, y + 20, 0xFFFFFFFF, true);
      // affixes, under the frame, each in its own colour
      java.util.List<com.sololeveling.Affixes.Affix> affixes = com.sololeveling.Affixes.of(entity);
      if (!affixes.isEmpty()) {
         int total = -8;
         for (com.sololeveling.Affixes.Affix affix : affixes) {
            total += font.width(Component.translatable(affix.key())) + 8;
         }
         int ax = x + (FRAME_W - total) / 2;
         for (com.sololeveling.Affixes.Affix affix : affixes) {
            Component label = Component.translatable(affix.key());
            g.drawString(font, label, ax, y + FRAME_H + 3, affix.color, true);
            ax += font.width(label) + 8;
         }
      }
      // posture: gold, pulsing while staggered
      int bx = x + 6;
      int bw = FRAME_W - 12;
      g.fill(bx, y + 30, bx + bw, y + 32, 0xFF06101E);
      if (staggered) {
         int pulse = 0xA0 + (int)(Math.sin(System.currentTimeMillis() / 90.0) * 0x5F);
         g.fill(bx, y + 30, bx + bw, y + 32, Ui.alpha(Ui.GOLD, pulse));
         Ui.textCentered(g, font, Component.translatable("hud.solo_leveling.staggered"), x + FRAME_W / 2, y + FRAME_H + 3 + (affixes.isEmpty() ? 0 : 11), Ui.GOLD);
      } else if (posture > 0) {
         g.fill(bx, y + 30, bx + Math.round(bw * Math.min(100, posture) / 100.0F), y + 32, Ui.GOLD);
      }
   }

   /** A health amount for the bar: whole numbers, and thousands as 12.3k once they would not fit. */
   static String amount(float value) {
      int whole = (int)Math.ceil(Math.max(0.0F, value));
      if (whole < 100000) {
         return Integer.toString(whole);
      }
      return whole < 1000000 ? String.format(java.util.Locale.ROOT, "%.1fk", whole / 1000.0F) : String.format(java.util.Locale.ROOT, "%.1fm", whole / 1000000.0F);
   }

   /** A thin bar under the crosshair, there only while stamina is short of full. */
   private static void stamina(GuiGraphics g, Minecraft mc, PlayerData data, long time) {
      float stamina = Combat.stamina(data, time);
      if (stamina >= Combat.STAMINA_MAX) {
         return;
      }
      int w = 44;
      int x = (g.guiWidth() - w) / 2;
      int y = g.guiHeight() / 2 + 20;
      boolean low = stamina < Combat.dodgeCost(data);
      g.fill(x - 1, y - 1, x + w + 1, y + 4, 0xA0030A16);
      g.fill(x, y, x + Math.round(w * stamina / Combat.STAMINA_MAX), y + 3, low ? 0xFFE0703C : 0xFF9CF27A);
   }

   private static void flashText(GuiGraphics g, Minecraft mc) {
      long t = System.currentTimeMillis() - flashAt;
      if (flash == null || t > FLASH) {
         return;
      }
      int alpha = (int)Math.clamp(255L - Math.max(0L, t - 400L) * 255L / (FLASH - 400L), 24L, 255L);
      // it lifts a little as it fades
      float y = g.guiHeight() / 2.0F - 30.0F - t / 100.0F;
      Ui.textScaled(g, mc.font, flash, g.guiWidth() / 2.0F, y, 1.5F, Ui.alpha(flashColor, alpha), true);
   }

   /** The running rank trial, under the level label. */
   private static boolean trial(GuiGraphics g, Minecraft mc, PlayerData data, long time) {
      int wave = data.num("trial.wave");
      if (wave <= 0 || mc.gui.getDebugOverlay().showDebugScreen()) {
         return false;
      }
      Font font = mc.font;
      Rank rank = Rank.values()[Math.clamp(data.num("trial.rank"), 0, Rank.values().length - 1)];
      long left = Math.max(0L, data.time("trial.end") - time) / 20L;
      Component title = Component.translatable("hud.solo_leveling.trial", rank.name());
      Component line = Component.translatable("hud.solo_leveling.trial.wave", wave, Trials.WAVES, data.num("trial.left"));
      Component clock = Component.literal(left / 60L + ":" + String.format(java.util.Locale.ROOT, "%02d", left % 60L));
      int w = Math.max(font.width(title) + 12 + font.width(clock), font.width(line)) + 14;
      int x = 6;
      int y = 28;
      g.fillGradient(x, y, x + w, y + 27, 0xB00A1C36, 0xB0030A16);
      g.renderOutline(x, y, w, 27, Ui.alpha(rank.color, 0xA0));
      g.fill(x, y, x + 2, y + 27, rank.color);
      g.drawString(font, title, x + 7, y + 4, rank.color, true);
      g.drawString(font, clock, x + w - 6 - font.width(clock), y + 4, left < 30L ? 0xFFFF6A6A : Ui.TEXT, true);
      g.drawString(font, line, x + 7, y + 15, Ui.TEXT, true);
      return true;
   }
}
