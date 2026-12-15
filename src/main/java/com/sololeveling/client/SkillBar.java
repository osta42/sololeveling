package com.sololeveling.client;

import com.sololeveling.Actions;
import com.sololeveling.Net;
import com.sololeveling.PlayerData;
import com.sololeveling.Skills;
import com.sololeveling.Sys;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

/** The four skill slots in the bottom-right corner, with the mana bar over them. Hidden until the first skill unlocks. */
final class SkillBar {
   static final int SLOT = 22;
   private static final int GAP = 3;
   private static final long[] DENIED = new long[Skills.SLOTS];

   private SkillBar() {
   }

   /** A skill key went down: cast if it can be cast, otherwise flash the slot. */
   static void press(Minecraft mc, int slot) {
      PlayerData data = Sys.data(mc.player);
      Skills.Skill skill = Skills.slot(data, slot);
      if (skill == null) {
         return;
      }
      if (Skills.cooldownLeft(data, skill, mc.level.getGameTime()) > 0L || data.mana < Skills.manaCost(data, skill)) {
         DENIED[slot] = System.currentTimeMillis();
         mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.NOTE_BLOCK_BASS, 0.6F));
         return;
      }
      ClientPacketDistributor.sendToServer(new Net.Action(Actions.CAST, slot, 0));
   }

   static int width() {
      return Skills.SLOTS * SLOT + (Skills.SLOTS - 1) * GAP;
   }

   static void render(GuiGraphicsExtractor g, Minecraft mc) {
      PlayerData data = Sys.data(mc.player);
      if (!Skills.unlocked(data, Skills.Skill.values()[0])) {
         return;
      }
      Font font = mc.font;
      int w = width();
      int x0 = g.guiWidth() - 8 - w;
      int y0 = g.guiHeight() - 8 - 10 - SLOT;
      float maxMana = Sys.maxMana(data);
      Ui.bar(g, x0, y0 - 8, w, 5, data.mana / maxMana, 0xFF6BA8FF, 0xFF2040B0);
      long time = mc.level.getGameTime();
      long now = System.currentTimeMillis();
      for (int i = 0; i < Skills.SLOTS; i++) {
         int x = x0 + i * (SLOT + GAP);
         Skills.Skill skill = Skills.slot(data, i);
         slot(g, font, x, y0, skill, data, time, now - DENIED[i] < 250L);
         Component key = SoloLevelingClient.SKILLS[i].getTranslatedKeyMessage();
         String label = key.getString().toUpperCase(java.util.Locale.ROOT);
         if (font.width(label) > SLOT + 2) {
            label = label.substring(0, Math.min(3, label.length()));
         }
         g.text(font, label, x + (SLOT - font.width(label)) / 2 + 1, y0 + SLOT + 2, skill == null ? Ui.FAINT : Ui.DIM, true);
      }
   }

   /** One slot: frame in the skill's colour, its icon, and the cooldown sweeping down over it. */
   static void slot(GuiGraphicsExtractor g, Font font, int x, int y, Skills.Skill skill, PlayerData data, long time, boolean denied) {
      g.fillGradient(x, y, x + SLOT, y + SLOT, 0xC00A1C36, 0xC0030A16);
      if (skill == null) {
         g.outline(x, y, SLOT, SLOT, 0x602FA8E0);
         return;
      }
      long left = Skills.cooldownLeft(data, skill, time);
      boolean ready = left <= 0L && data.mana >= Skills.manaCost(data, skill);
      g.fill(x + 1, y + 1, x + SLOT - 1, y + SLOT - 1, Ui.alpha(skill.color, ready ? 0x30 : 0x12));
      Icons.draw(g, Icons.of(skill), x + 5, y + 5, ready ? skill.color : Ui.alpha(skill.color, 0x70));
      if (left > 0L) {
         int cover = Math.round((SLOT - 2) * Math.min(1.0F, (float)left / skill.cooldown));
         g.fill(x + 1, y + 1, x + SLOT - 1, y + 1 + cover, 0xB0040A14);
         String seconds = Long.toString((left + 19L) / 20L);
         g.text(font, seconds, x + (SLOT - font.width(seconds)) / 2 + 1, y + 7, Ui.TEXT, true);
      }
      g.outline(x, y, SLOT, SLOT, denied ? 0xFFFF5C5C : ready ? skill.color : Ui.alpha(skill.color, 0x80));
   }
}
