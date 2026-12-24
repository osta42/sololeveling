package com.sololeveling.client;

import com.sololeveling.Combat;
import com.sololeveling.Events;
import com.sololeveling.Mobs;
import com.sololeveling.Rank;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.LerpingBossEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.client.event.CustomizeGuiOverlayEvent;

/**
 * Every boss bar in the System's look (owner, 2026-12-19, polish: pack-wide fit). The bar is claimed first and
 * cancelled, so the boss mods' own bars (Cataclysm, Legendary Monsters, Mowzie's, BOMD, Threateningly Mobs) and the
 * vanilla bar are not drawn. A bar only carries a name and a fill, so the creature behind it is found by name: the
 * nearest boss with that name, else the nearest creature. Found, the bar shows its level, rank and posture.
 */
public final class BossBars {
   static final int W = 220;
   static final int H = 30;
   static final int GAP = 4;
   /** Height of a nameless second gauge. */
   static final int GAUGE_H = 11;
   /** How far the System looks for the creature behind a bar, in blocks. */
   static final double REACH = 160.0;
   private static final Map<UUID, Found> FOUND = new HashMap<>();

   private record Found(LivingEntity entity, long at) {
   }

   private BossBars() {
   }

   static void clear() {
      FOUND.clear();
      shownAt.clear();
   }

   static void onBar(CustomizeGuiOverlayEvent.BossEventProgress event) {
      Minecraft mc = Minecraft.getInstance();
      if (mc.player == null || mc.level == null) {
         return;
      }
      event.setCanceled(true);
      event.setIncrement(H + GAP);
      LerpingBossEvent bar = event.getBossEvent();
      int x = (event.getGuiGraphics().guiWidth() - W) / 2;
      int y = event.getY() - 9;
      if (bar.getName().getString().isBlank()) {
         // a bar with no name is a second gauge of the boss above it (Cataclysm's Maledictus has one): a slim strip in the
         // bar's own colour, not an empty frame reading "0%" (QC 2026-12-21)
         GuiGraphics g = event.getGuiGraphics();
         Integer tint = bar.getColor().getFormatting().getColor();
         int color = 0xFF000000 | (tint == null ? 0xFFFFFF : tint);
         event.setIncrement(GAUGE_H + GAP);
         y -= 2;
         g.fillGradient(x, y, x + W, y + GAUGE_H, 0xD00A1C36, 0xD0030A16);
         g.renderOutline(x, y, W, GAUGE_H, Ui.FRAME);
         Ui.bar(g, x + 7, y + 3, W - 13, GAUGE_H - 6, bar.getProgress(), color, Ui.alpha(color, 0xA0));
         CombatHud.onBossBar(y, GAUGE_H + GAP);
         return;
      }
      LivingEntity entity = creature(mc, bar);
      if (entity != null) {
         shownAt.put(entity.getId(), System.currentTimeMillis());
      }
      draw(event.getGuiGraphics(), mc, bar.getName(), bar.getProgress(), entity, x, y);
      CombatHud.onBossBar(y, H + GAP);
   }

   /** When each creature last had a boss bar drawn, so the target frame doesn't show it a second time. */
   private static final Map<Integer, Long> shownAt = new HashMap<>();

   /** Whether this creature has a boss bar on screen now. */
   static boolean hasBar(LivingEntity entity) {
      Long at = shownAt.get(entity.getId());
      return at != null && System.currentTimeMillis() - at < 250L;
   }

   /** The creature behind a bar, looked up again every second or when the last one is gone. */
   static LivingEntity creature(Minecraft mc, LerpingBossEvent bar) {
      long now = mc.level.getGameTime();
      Found found = FOUND.get(bar.getId());
      if (found != null && now - found.at() < 20L && (found.entity() == null || found.entity().isAlive() && !found.entity().isRemoved())) {
         return found.entity();
      }
      LivingEntity entity = byName(mc, bar.getName().getString());
      FOUND.put(bar.getId(), new Found(entity, now));
      return entity;
   }

   /** The nearest boss named so, else the nearest creature named so, within reach; null when there is none. */
   static LivingEntity byName(Minecraft mc, String name) {
      LivingEntity best = null;
      boolean bestBoss = false;
      double bestDistance = REACH * REACH;
      for (Entity entity : mc.level.entitiesForRendering()) {
         if (!(entity instanceof LivingEntity living) || entity == mc.player || !living.isAlive()) {
            continue;
         }
         double distance = entity.distanceToSqr(mc.player);
         if (distance > REACH * REACH || !name.equals(living.getDisplayName().getString())) {
            continue;
         }
         boolean boss = Events.category(living) == Events.Category.BOSS;
         if (best == null || boss && !bestBoss || boss == bestBoss && distance < bestDistance) {
            best = living;
            bestBoss = boss;
            bestDistance = distance;
         }
      }
      return best;
   }

   /** One bar: name, level and rank badge, health, and the posture strip, staggered in gold. */
   static void draw(GuiGraphics g, Minecraft mc, Component name, float progress, LivingEntity entity, int x, int y) {
      Font font = mc.font;
      int posture = entity != null && entity.hasData(Mobs.POSTURE) ? entity.getData(Mobs.POSTURE) : 0;
      boolean staggered = posture >= Combat.STAGGERED;
      int level = entity == null ? 0 : Mobs.shownLevel(entity);
      int accent = level > 0 ? Rank.of(level).color : Ui.CYAN;
      // panel: dark gradient, a soft glow, the frame in gold while staggered, and a rank-coloured edge on the left
      g.renderOutline(x - 1, y - 1, W + 2, H + 2, 0x304FD8FF);
      g.fillGradient(x, y, x + W, y + H, 0xD00A1C36, 0xD0030A16);
      g.fillGradient(x + 1, y + 1, x + W - 1, y + 12, 0x284FD8FF, 0x004FD8FF);
      g.renderOutline(x, y, W, H, staggered ? Ui.GOLD : Ui.FRAME);
      g.fill(x, y, x + 2, y + H, accent);
      int right = x + W - 6;
      if (level > 0) {
         Rank rank = Rank.of(level);
         Component letter = Component.literal(rank.name());
         int badgeW = font.width(letter) + 6;
         g.fill(right - badgeW, y + 3, right, y + 14, Ui.alpha(rank.color, 0x30));
         g.renderOutline(right - badgeW, y + 3, badgeW, 11, Ui.alpha(rank.color, 0xC0));
         g.drawString(font, letter, right - badgeW + 3, y + 5, rank.color, false);
         Component lv = Component.translatable("hud.solo_leveling.level", level);
         right -= badgeW + 4 + font.width(lv);
         g.drawString(font, lv, right, y + 5, Ui.TEXT, true);
         right -= 6;
      }
      String shown = font.plainSubstrByWidth(name.getString(), right - x - 8);
      g.drawString(font, shown, x + 7, y + 5, staggered ? Ui.GOLD : Ui.BRIGHT, true);
      // health, with the numbers on it when the creature is known, else the share left
      int bx = x + 7;
      int bw = W - 13;
      Ui.bar(g, bx, y + 16, bw, 9, progress, 0xFFFF6A6A, 0xFFA01E2C);
      String numbers = entity != null ? CombatHud.amount(entity.getHealth()) + " / " + CombatHud.amount(entity.getMaxHealth())
         : Math.round(Math.clamp(progress, 0.0F, 1.0F) * 100.0F) + "%";
      g.drawString(font, numbers, bx + (bw - font.width(numbers)) / 2, y + 17, 0xFFFFFFFF, true);
      if (entity != null && !(entity instanceof net.minecraft.world.entity.player.Player)) {
         CombatHud.defence(g, Minecraft.getInstance(), level, bx + 2, y + 18);
      }
      // posture: a thin gold strip under the health, pulsing while staggered
      g.fill(bx, y + 26, bx + bw, y + 28, 0xFF06101E);
      if (staggered) {
         int pulse = 0xA0 + (int)(Math.sin(System.currentTimeMillis() / 90.0) * 0x5F);
         g.fill(bx, y + 26, bx + bw, y + 28, Ui.alpha(Ui.GOLD, pulse));
      } else if (posture > 0) {
         g.fill(bx, y + 26, bx + Math.round(bw * Math.min(100, posture) / 100.0F), y + 28, Ui.GOLD);
      }
   }
}
