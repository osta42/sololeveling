package com.sololeveling.client;

import com.sololeveling.Actions;
import com.sololeveling.Net;
import com.sololeveling.PlayerData;
import com.sololeveling.Skills;
import com.sololeveling.Sys;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * The skill bar in the bottom-right corner, with the mana bar over it. There are two sets of four slots; the four
 * skill keys cast from the active one, and the set key swaps them. A narrow tag on the left says which set is live.
 * Hidden until the first skill unlocks.
 */
final class SkillBar {
   static final int SLOT = 22;
   private static final int GAP = 3;
   /** The set tag to the left of the slots. */
   private static final int TAG = 15;
   /** Space between the Weapon Art slot ({@link ArtSlot}) and the set tag. */
   private static final int ART_GAP = 6;
   private static final long SWAP_MS = 220L;
   private static final long[] DENIED = new long[Skills.SLOTS];
   private static long swappedAt;
   /** The set last drawn, so a swap made by the server (a respawn, a sync) flashes too. */
   private static int shownSet = -1;

   private SkillBar() {
   }

   /** A skill key (0 to 3) went down: cast from the active set if it can be cast, otherwise flash the slot. */
   static void press(Minecraft mc, int key) {
      PlayerData data = Sys.data(mc.player);
      int slot = Skills.barSlot(data, key);
      Skills.Skill skill = Skills.slot(data, slot);
      if (skill == null) {
         return;
      }
      if (Skills.cooldownLeft(data, skill, mc.level.getGameTime()) > 0L || !Skills.affords(data, skill)) {
         DENIED[slot] = System.currentTimeMillis();
         mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.NOTE_BLOCK_BASS, 0.6F));
         return;
      }
      PacketDistributor.sendToServer(new Net.Action(Actions.CAST, slot, 0));
   }

   /** The set key went down: ask the server for the other set. */
   static void swap(Minecraft mc) {
      if (!Skills.unlocked(Sys.data(mc.player), Skills.Skill.values()[0])) {
         return;
      }
      PacketDistributor.sendToServer(new Net.Action(Actions.SKILL_SET, 0, 0));
      mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK.value(), 1.6F, 0.35F));
   }

   static int width() {
      return Skills.BAR * SLOT + (Skills.BAR - 1) * GAP;
   }

   static void render(GuiGraphics g, Minecraft mc) {
      PlayerData data = Sys.data(mc.player);
      int w = width();
      int x0 = g.guiWidth() - 8 - w;
      int y0 = g.guiHeight() - 8 - 10 - SLOT;
      if (!Skills.unlocked(data, Skills.Skill.values()[0])) {
         // no skills yet: the weapon's Art alone, where the bar will start
         ArtSlot.render(g, mc, g.guiWidth() - 8 - SLOT, y0);
         return;
      }
      // the weapon's Art left of the set tag, a little apart from the skills
      ArtSlot.render(g, mc, x0 - TAG - GAP - ART_GAP - SLOT, y0);
      Font font = mc.font;
      int set = Skills.activeSet(data);
      long now = System.currentTimeMillis();
      if (set != shownSet) {
         swappedAt = shownSet < 0 ? 0L : now;
         shownSet = set;
      }
      float swap = 1.0F - Math.clamp((now - swappedAt) / (float)SWAP_MS, 0.0F, 1.0F);
      float maxMana = Sys.maxMana(data);
      Ui.bar(g, x0 - TAG - GAP, y0 - 8, w + TAG + GAP, 5, data.mana / maxMana, 0xFF6BA8FF, 0xFF2040B0);
      tag(g, font, x0 - TAG - GAP, y0, set, swap);
      blessings(g, font, data, mc.level.getGameTime(), g.guiWidth() - 8, y0 - 8 - 14);
      long time = mc.level.getGameTime();
      if (com.sololeveling.ClassKit.gauged(com.sololeveling.Jobs.of(data))) {
         gauge(g, font, x0 - TAG - GAP, y0 - 22, data, time, now);
      }
      for (int i = 0; i < Skills.BAR; i++) {
         int x = x0 + i * (SLOT + GAP);
         int slot = set * Skills.BAR + i;
         Skills.Skill skill = Skills.slot(data, slot);
         // the new set rises into place as it comes in
         int lift = Math.round(swap * swap * 4.0F);
         slot(g, font, x, y0 + lift, skill, data, time, now - DENIED[slot] < 250L);
         if (swap > 0.0F) {
            g.fill(x + 1, y0 + lift + 1, x + SLOT - 1, y0 + lift + SLOT - 1, Ui.alpha(Ui.BRIGHT, Math.round(0x70 * swap)));
         }
         Component key = SoloLevelingClient.SKILLS[i].getTranslatedKeyMessage();
         String label = key.getString().toUpperCase(java.util.Locale.ROOT);
         if (font.width(label) > SLOT + 2) {
            label = label.substring(0, Math.min(3, label.length()));
         }
         g.drawString(font, label, x + (SLOT - font.width(label)) / 2 + 1, y0 + SLOT + 2, skill == null ? Ui.FAINT : Ui.DIM, true);
      }
   }

   /** What a Support Mage has put on the hunter, right to left above the mana: the hymns heard, and the seconds in which none shall fall. */
   private static void blessings(GuiGraphics g, Font font, PlayerData data, long time, int right, int y) {
      long left = com.sololeveling.Support.unbrokenLeft(data, time);
      if (left > 0L) {
         String seconds = Long.toString((left + 19L) / 20L);
         int w = font.width(seconds) + 7;
         int color = Skills.Skill.NONE_SHALL_FALL.color;
         g.fillGradient(right - w, y, right, y + 11, Ui.alpha(color, 0x60), Ui.alpha(color, 0x20));
         g.renderOutline(right - w, y, w, 11, color);
         g.drawString(font, seconds, right - w + 4, y + 2, Ui.TEXT, true);
         right -= w + 3;
      }
      com.sololeveling.Support.Hymn[] all = com.sololeveling.Support.Hymn.values();
      for (int i = all.length - 1; i >= 0; i--) {
         if (!com.sololeveling.Support.hears(data, all[i])) {
            continue;
         }
         int color = all[i].color;
         g.fillGradient(right - 11, y, right, y + 11, 0xC00A1C36, 0xC0030A16);
         g.fill(right - 10, y + 1, right - 1, y + 10, Ui.alpha(color, 0x30));
         g.renderOutline(right - 11, y, 11, 11, color);
         Icons.draw(g, i == 0 ? Icons.HYMN_MIGHT : i == 1 ? Icons.HYMN_GUARD : Icons.HYMN_HASTE, right - 9, y + 2, color);
         right -= 14;
      }
   }

   /** The gauge's bar, in pixels: with its icon it ends where the blessings of a Support Mage may begin. */
   private static final int GAUGE = 34;
   /** The gauge as drawn: it glides to where the server says it is. */
   private static float shownGauge;
   private static long gaugeDrawn;

   /** Resolve, Fury or Flow: its sign, filling from the bottom, and a notched bar; both shine when it is full. */
   private static void gauge(GuiGraphics g, Font font, int x, int y, PlayerData data, long time, long now) {
      com.sololeveling.Jobs.Job job = com.sololeveling.Jobs.of(data);
      float share = com.sololeveling.ClassKit.gauge(data) / 100.0F;
      float step = Math.clamp((now - gaugeDrawn) / 120.0F, 0.0F, 1.0F);
      gaugeDrawn = now;
      shownGauge += (share - shownGauge) * step;
      boolean full = share >= 0.999F;
      float beat = full ? 0.5F + 0.5F * (float)Math.sin(now / 160.0) : 0.0F;
      String[] icon = StatusScreen.gaugeIcon(job);
      Icons.draw(g, icon, x, y, Ui.alpha(job.color, 0x48));
      int lit = Math.round(icon.length * shownGauge);
      if (lit > 0) {
         g.enableScissor(x, y + icon.length - lit, x + 12, y + icon.length);
         Icons.draw(g, icon, x, y, full ? mix(job.color, Ui.BRIGHT, beat * 0.6F) : job.color);
         g.disableScissor();
      }
      int bx = x + 14, by = y + 4;
      Ui.bar(g, bx, by, GAUGE, 5, shownGauge, mix(job.color, 0xFFFFFFFF, full ? 0.25F + beat * 0.3F : 0.15F), mix(job.color, 0xFF000000, 0.45F));
      for (int i = 1; i < 4; i++) {
         g.fill(bx + GAUGE * i / 4, by + 1, bx + GAUGE * i / 4 + 1, by + 4, 0x90040A14);
      }
      if (full) {
         g.renderOutline(bx - 1, by - 1, GAUGE + 2, 7, Ui.alpha(job.color, 0x50 + Math.round(0x80 * beat)));
      }
      // what the class is doing right now, in seconds
      long left = com.sololeveling.ClassKit.busy(data, time);
      if (left > 0L) {
         String seconds = Long.toString((left + 19L) / 20L);
         g.drawString(font, seconds, x - 3 - font.width(seconds), y + 2, mix(job.color, 0xFFFFFFFF, 0.35F), true);
      }
   }

   /** One colour on its way to another. */
   private static int mix(int a, int b, float t) {
      int r = 0xFF;
      for (int shift = 16; shift >= 0; shift -= 8) {
         int from = a >> shift & 0xFF, to = b >> shift & 0xFF;
         r = r << 8 | Math.round(from + (to - from) * t);
      }
      return r;
   }

   /** The set tag: I over II, the live one lit, with the set key's name under it. */
   private static void tag(GuiGraphics g, Font font, int x, int y, int set, float swap) {
      int half = (SLOT - 1) / 2;
      for (int s = 0; s < Skills.SETS; s++) {
         int ty = y + s * (half + 1);
         boolean live = s == set;
         g.fillGradient(x, ty, x + TAG, ty + half, live ? 0xC0123A5C : 0xC00A1C36, live ? 0xC00A2440 : 0xC0030A16);
         if (live) {
            g.fill(x + 1, ty + 1, x + TAG - 1, ty + half - 1, Ui.alpha(Ui.CYAN, 0x28 + Math.round(0x50 * swap)));
         }
         g.renderOutline(x, ty, TAG, half, live ? Ui.CYAN : 0x602FA8E0);
         String numeral = s == 0 ? "I" : "II";
         g.drawString(font, numeral, x + (TAG - font.width(numeral)) / 2 + 1, ty + 1, live ? Ui.BRIGHT : Ui.FAINT, false);
      }
      // a notch pointing from the live half at the slots
      int ny = y + set * (half + 1) + half / 2;
      g.fill(x + TAG, ny - 1, x + TAG + 1, ny + 2, Ui.CYAN);
      g.fill(x + TAG + 1, ny, x + TAG + 2, ny + 1, Ui.CYAN);
      String key = SoloLevelingClient.SKILL_SET.getTranslatedKeyMessage().getString().toUpperCase(java.util.Locale.ROOT);
      key = shortKey(key);
      g.drawString(font, key, x + (TAG - font.width(key)) / 2 + 1, y + SLOT + 2, Ui.FAINT, true);
   }

   /** Key names that do not fit under the tag, cut down: "BUTTON 5" (a mouse button) is "M5". */
   static String shortKey(String key) {
      for (String mouse : new String[] {"MOUSE BUTTON ", "BUTTON "}) {
         if (key.startsWith(mouse)) {
            return "M" + key.substring(mouse.length());
         }
      }
      return key.length() > 2 ? key.substring(0, 2) : key;
   }

   /** One slot: frame in the skill's colour, its icon, and the cooldown sweeping down over it. */
   static void slot(GuiGraphics g, Font font, int x, int y, Skills.Skill skill, PlayerData data, long time, boolean denied) {
      g.fillGradient(x, y, x + SLOT, y + SLOT, 0xC00A1C36, 0xC0030A16);
      if (skill == null) {
         g.renderOutline(x, y, SLOT, SLOT, 0x602FA8E0);
         return;
      }
      long left = Skills.cooldownLeft(data, skill, time);
      boolean ready = left <= 0L && Skills.affords(data, skill);
      g.fill(x + 1, y + 1, x + SLOT - 1, y + SLOT - 1, Ui.alpha(skill.color, ready ? 0x30 : 0x12));
      Icons.draw(g, Icons.of(skill), x + 5, y + 5, ready ? skill.color : Ui.alpha(skill.color, 0x70));
      if (left > 0L) {
         int cover = Math.round((SLOT - 2) * Math.min(1.0F, (float)left / skill.cooldown));
         g.fill(x + 1, y + 1, x + SLOT - 1, y + 1 + cover, 0xB0040A14);
         String seconds = Long.toString((left + 19L) / 20L);
         g.drawString(font, seconds, x + (SLOT - font.width(seconds)) / 2 + 1, y + 7, Ui.TEXT, true);
      }
      g.renderOutline(x, y, SLOT, SLOT, denied ? 0xFFFF5C5C : ready ? skill.color : Ui.alpha(skill.color, 0x80));
   }
}
