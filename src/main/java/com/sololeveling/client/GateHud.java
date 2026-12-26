package com.sololeveling.client;

import com.sololeveling.GateLords;
import com.sololeveling.GateRoll;
import com.sololeveling.GateSpace;
import com.sololeveling.Net;
import com.sololeveling.PlayerData;
import com.sololeveling.Rank;
import com.sololeveling.SealedGates;
import com.sololeveling.Sys;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

/**
 * Sealed gates on the client: the System's entrance panel (the gate's rank, environment, clear, twist, Lord and
 * level, shown before anyone goes in), the exit question after a clear, and the tracker in the HUD's left stack.
 */
final class GateHud {
   static final int PANEL_W = 236;
   static final int PANEL_H = 186; // 24 taller (QC 2026-12-21): the clear rule sat on top of the Party row and ran off the panel
   static final int EXIT_H = 66;

   private GateHud() {
   }

   private static Component env(GateRoll.Environment env) {
      return Component.translatable("sgate.solo_leveling.env." + env.key);
   }

   private static Component clear(GateRoll.Clear clear) {
      return Component.translatable("sgate.solo_leveling.clear." + clear.name().toLowerCase(Locale.ROOT));
   }

   private static Component twist(GateRoll.Twist twist) {
      return Component.translatable("sgate.solo_leveling.twist." + twist.name().toLowerCase(Locale.ROOT));
   }

   /** The gate's question: the entrance panel, or (with no site) the exit question. */
   static void prompt(GuiGraphics g, Minecraft mc, Net.Prompt open, long at, long until) {
      if (open.a() == 0) {
         exit(g, mc, open, at, until);
         return;
      }
      Font font = mc.font;
      long now = System.currentTimeMillis();
      float in = Math.clamp((now - at) / 180.0F, 0.0F, 1.0F);
      in = 1.0F - (1.0F - in) * (1.0F - in);
      int b = open.b();
      Rank rank = SealedGates.packedRank(b);
      GateRoll.Roll roll = SealedGates.packedRoll(b);
      int land = SealedGates.packedLand(b);
      Component lord = roll.lord();
      int color = roll.red() ? PartyClient.RED : rank.color;
      int w = Math.max(PANEL_W, font.width(lord) + 120);
      int h = PANEL_H;
      int x = g.guiWidth() - Math.round((w + 8) * in);
      int y = g.guiHeight() / 2 - h / 2 + 3; // the top edge stays where it was before the panel grew, clear of a System box
      Ui.panel(g, x, y, w, h);
      g.fill(x, y, x + 2, y + h, color);
      long seconds = Math.max(0L, (until - now + 999L) / 1000L);
      Ui.text(g, font, Component.translatable("prompt.solo_leveling.gate"), x + 9, y + 6, Ui.CYAN);
      Ui.textRight(g, font, Component.translatable("prompt.solo_leveling.seconds", seconds), x + w - 8, y + 6, seconds <= 5L ? PartyClient.RED : Ui.DIM);
      // the rank as a big letter in its colour, the environment beside it
      int badge = 26;
      int bx = x + 9;
      int by = y + 19;
      g.fill(bx, by, bx + badge, by + badge, Ui.alpha(color, 0x30));
      g.renderOutline(bx, by, badge, badge, color);
      Ui.textScaled(g, font, Component.literal(rank.name()), bx + badge / 2.0F, by + 5.0F, 2.0F, color);
      Ui.text(g, font, roll.place().copy().withStyle(s -> s.withBold(true)), bx + badge + 8, by + 3, Ui.TEXT);
      Component sub = roll.red() ? Component.translatable("prompt.solo_leveling.gate.red") : Component.translatable("prompt.solo_leveling.gate.title", rank.name(), "");
      Ui.text(g, font, sub, bx + badge + 8, by + 15, roll.red() ? PartyClient.RED : Ui.DIM);
      Ui.divider(g, x + 9, x + w - 8, y + 50);
      int size = PartyClient.state.id() == 0 ? 1 : PartyClient.state.members().size();
      int row = y + 55;
      row(g, font, x, w, row, "prompt.solo_leveling.gate.clear", clear(roll.clear()), Ui.TEXT);
      row(g, font, x, w, row + 10, "prompt.solo_leveling.gate.twist", twist(roll.twist()), roll.twist() == GateRoll.Twist.NONE ? Ui.DIM : Ui.GOLD);
      row(g, font, x, w, row + 20, "prompt.solo_leveling.gate.lord", lord, roll.lordColor());
      row(g, font, x, w, row + 30, "prompt.solo_leveling.gate.phases.label", Component.translatable("prompt.solo_leveling.gate.phases", roll.phases(rank)),
         Ui.TEXT);
      Component level = Component.translatable("hud.solo_leveling.level", Math.max(land, rank.level));
      row(g, font, x, w, row + 40, "prompt.solo_leveling.gate.level", level, Ui.TEXT);
      row(g, font, x, w, row + 50, "prompt.solo_leveling.gate.party",
         Component.translatable(size > 1 ? "prompt.solo_leveling.camp.party.ready" : "prompt.solo_leveling.camp.party.alone", size), Ui.TEXT);
      PlayerData data = Sys.data(mc.player);
      boolean above = rank.ordinal() > Rank.of(data.level).ordinal();
      if (above) {
         Ui.textRight(g, font, Component.translatable("prompt.solo_leveling.gate.above"), x + w - 8, by + 15, PartyClient.RED);
      }
      // the clear rule under the rows, wrapped to the panel (two lines at most)
      var rule = font.split(Component.translatable("sgate.solo_leveling.clear." + roll.clear().name().toLowerCase(Locale.ROOT) + ".desc"), w - 17);
      for (int i = 0; i < Math.min(2, rule.size()); i++) {
         g.drawString(font, rule.get(i), x + 9, y + 119 + i * 10, Ui.DIM, false);
      }
      // the wipe rule, in a warning tone (QC 2026-12-21: written in the lang file, never drawn)
      var warning = font.split(Component.translatable("prompt.solo_leveling.gate.warning"), w - 17);
      for (int i = 0; i < Math.min(2, warning.size()); i++) {
         g.drawString(font, warning.get(i), x + 9, y + 141 + i * 10, 0xFFD89090, false);
      }
      float left = Math.clamp((until - now) / (float)Math.max(1L, until - at), 0.0F, 1.0F);
      g.fill(x + 9, y + 164, x + w - 8, y + 165, 0xFF12304A);
      g.fill(x + 9, y + 164, x + 9 + Math.round((w - 17) * left), y + 165, color);
      int kx = PartyClient.keycap(g, font, x + 9, y + 170, SoloLevelingClient.ACCEPT.getTranslatedKeyMessage(), Component.translatable("prompt.solo_leveling.gate.accept"),
         PartyClient.GREEN);
      PartyClient.keycap(g, font, kx + 12, y + 170, SoloLevelingClient.DECLINE.getTranslatedKeyMessage(), Component.translatable("prompt.solo_leveling.gate.decline"),
         PartyClient.RED);
   }

   private static void exit(GuiGraphics g, Minecraft mc, Net.Prompt open, long at, long until) {
      Font font = mc.font;
      long now = System.currentTimeMillis();
      float in = Math.clamp((now - at) / 180.0F, 0.0F, 1.0F);
      in = 1.0F - (1.0F - in) * (1.0F - in);
      Component question = Component.translatable("prompt.solo_leveling.gate.exit.question");
      Component note = Component.translatable("prompt.solo_leveling.gate.exit.note");
      int w = Math.max(PartyClient.PROMPT_W, Math.max(font.width(question), font.width(note)) + 18);
      int x = g.guiWidth() - Math.round((w + 8) * in);
      int y = g.guiHeight() / 2 - EXIT_H - 16;
      Ui.panel(g, x, y, w, EXIT_H);
      g.fill(x, y, x + 2, y + EXIT_H, Ui.GOLD);
      long seconds = Math.max(0L, (until - now + 999L) / 1000L);
      Ui.text(g, font, Component.translatable("prompt.solo_leveling.gate.exit"), x + 9, y + 6, Ui.GOLD);
      Ui.textRight(g, font, Component.literal(seconds / 60L + ":" + String.format(Locale.ROOT, "%02d", seconds % 60L)), x + w - 8, y + 6, Ui.DIM);
      Ui.text(g, font, question, x + 9, y + 19, Ui.TEXT);
      Ui.text(g, font, note, x + 9, y + 30, Ui.DIM);
      float left = Math.clamp((until - now) / (float)Math.max(1L, until - at), 0.0F, 1.0F);
      g.fill(x + 9, y + 42, x + w - 8, y + 43, 0xFF12304A);
      g.fill(x + 9, y + 42, x + 9 + Math.round((w - 17) * left), y + 43, Ui.GOLD);
      int kx = PartyClient.keycap(g, font, x + 9, y + 49, SoloLevelingClient.ACCEPT.getTranslatedKeyMessage(), Component.translatable("prompt.solo_leveling.gate.exit.yes"),
         PartyClient.GREEN);
      PartyClient.keycap(g, font, kx + 12, y + 49, SoloLevelingClient.DECLINE.getTranslatedKeyMessage(), Component.translatable("prompt.solo_leveling.gate.exit.no"),
         PartyClient.RED);
   }

   private static void row(GuiGraphics g, Font font, int x, int w, int y, String key, Component value, int color) {
      Ui.text(g, font, Component.translatable(key), x + 9, y, Ui.DIM);
      Ui.textRight(g, font, value, x + w - 8, y, color);
   }

   /** The tracker: the gate's rank and clear, what is left to do, the time limit, the fallen. Returns its height. */
   static int render(GuiGraphics g, Minecraft mc, PlayerData data, long time, int y) {
      int state = data.num("sgate.state");
      if (state == 0 || mc.gui.getDebugOverlay().showDebugScreen()) {
         return 0;
      }
      Font font = mc.font;
      Rank rank = PartyClient.rank(data.num("sgate.rank"));
      GateRoll.Roll roll = GateRoll.Roll.unpack(data.num("sgate.roll"));
      Component lord = roll.lord();
      int color = roll.red() ? PartyClient.RED : rank.color;
      Component title = Component.translatable("hud.solo_leveling.sgate", rank.name());
      Component sub = roll.place().copy().append("  ").append(clear(roll.clear()));
      long until = data.time("sgate.until");
      Component clock = null;
      if (until > 0L && state == SealedGates.ACTIVE) {
         long left = Math.max(0L, (until - time) / 20L);
         clock = Component.literal(left / 60L + ":" + String.format(Locale.ROOT, "%02d", left % 60L));
      }
      Component line;
      int lineColor = Ui.TEXT;
      float bar = -1.0F;
      if (state == SealedGates.OPENING) {
         line = Component.translatable("hud.solo_leveling.sgate.opening");
         lineColor = Ui.DIM;
      } else if (state == SealedGates.EXITING) {
         line = Component.translatable("hud.solo_leveling.sgate.cleared");
         lineColor = Ui.GOLD;
      } else if (data.num("sgate.lord") == 1) {
         line = roll.clear() == GateRoll.Clear.HUNT ? Component.translatable("hud.solo_leveling.sgate.hunted", lord)
            : Component.translatable("hud.solo_leveling.sgate.lord", lord);
         lineColor = roll.lordColor();
      } else if (data.num("sgate.lord") == 2) {
         line = Component.translatable("hud.solo_leveling.sgate.down", lord);
         lineColor = Ui.GOLD;
      } else if (roll.clear() == GateRoll.Clear.HOLD) {
         line = Component.translatable("hud.solo_leveling.sgate.wave", data.num("sgate.wave"), data.num("sgate.waves")).copy().append("  ")
            .append(Component.translatable("hud.solo_leveling.sgate.left", data.num("sgate.left")));
         bar = data.num("sgate.anchor") / (float)SealedGates.ANCHOR_MAX;
      } else if (data.num("sgate.seal") == 1) {
         line = Component.translatable("hud.solo_leveling.sgate.seal");
         lineColor = Ui.GOLD;
      } else {
         line = Component.translatable("hud.solo_leveling.sgate.rooms", data.num("sgate.done"), data.num("sgate.rooms"));
      }
      Component twist = roll.twist() == GateRoll.Twist.NONE ? null : twist(roll.twist());
      int fallen = data.num("sgate.fallen");
      Component down = fallen > 0 ? Component.translatable("hud.solo_leveling.sgate.fallen", fallen, data.num("sgate.hunters")) : null;
      int w = Math.max(font.width(title) + (clock == null ? 0 : 12 + font.width(clock)), Math.max(font.width(sub), font.width(line))) + 14;
      if (twist != null) {
         w = Math.max(w, font.width(twist) + 14);
      }
      w = Math.max(w, 124);
      int h = 38 + 10 * ((twist != null ? 1 : 0) + (bar >= 0.0F ? 1 : 0) + (down != null ? 1 : 0));
      int x = 6;
      g.fillGradient(x, y, x + w, y + h, 0xB00A1C36, 0xB0030A16);
      g.renderOutline(x, y, w, h, Ui.alpha(color, 0xA0));
      g.fill(x, y, x + 2, y + h, color);
      g.drawString(font, title, x + 7, y + 4, color, true);
      if (clock != null) {
         g.drawString(font, clock, x + w - 6 - font.width(clock), y + 4, until - time < 20L * 60L ? PartyClient.RED : Ui.TEXT, true);
      }
      g.drawString(font, sub, x + 7, y + 15, Ui.DIM, true);
      g.drawString(font, line, x + 7, y + 26, lineColor, true);
      int ry = y + 37;
      if (bar >= 0.0F) {
         g.drawString(font, Component.translatable("hud.solo_leveling.sgate.anchor"), x + 7, ry, Ui.DIM, false);
         int bx = x + 7 + font.width(Component.translatable("hud.solo_leveling.sgate.anchor")) + 4;
         Ui.bar(g, bx, ry + 2, x + w - 7 - bx, 4, bar, bar < 0.3F ? PartyClient.RED : Ui.CYAN, 0xFF12304A);
         ry += 10;
      }
      if (twist != null) {
         g.drawString(font, twist, x + 7, ry, Ui.GOLD, true);
         ry += 10;
      }
      if (down != null) {
         g.drawString(font, down, x + 7, ry, PartyClient.RED, true);
      }
      return h;
   }

   /** For tests: the dimension key the gates live in. */
   static String dimension() {
      return GateSpace.DIMENSION.location().toString();
   }
}
