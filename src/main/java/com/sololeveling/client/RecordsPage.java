package com.sololeveling.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.sololeveling.Actions;
import com.sololeveling.GatePlan;
import com.sololeveling.GateRecord;
import com.sololeveling.Lore;
import com.sololeveling.Net;
import com.sololeveling.PlayerData;
import com.sololeveling.Rank;
import com.sololeveling.SoloLeveling;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * The Records page of the System window (docs/story/QUESTBOOK.md, section 5): on the left the sets and the questions, on the right what has been
 * found, by title; what is missing is only a thin empty line. A question opens to its dots, the porter's hint and his closed envelope.
 */
final class RecordsPage {
   private static final int LIST = 124, ROW = 12, ASK = '?', SEASON = 'g';
   /** The set that is open, by its letter; '?' the questions, 'g' the gates. */
   static char open = 'f';
   /** The question that is open, or 0 for their list. */
   static int question;
   static int scroll;
   private static int max, asked;

   private RecordsPage() {
   }

   /** Another world, another hunter: start at the front again. */
   static void clear() {
      question = 0;
      scroll = 0;
      asked = 0;
   }

   static void scroll(double by) {
      scroll = Math.clamp(scroll - (int)Math.round(by * ROW * 2), 0, max);
   }

   private static List<Character> sets(PlayerData data) {
      List<Character> sets = new ArrayList<>();
      // what lies on the way first; the last pages only once there is one
      for (char set : "lcvhefz".toCharArray()) {
         if (Lore.count(set) > 0 && (set != 'z' || Lore.have(data, 'z') > 0)) {
            sets.add(set);
         }
      }
      return sets;
   }

   static List<Lore.Question> questions() {
      return Lore.QUESTIONS.stream().filter(Lore.Question::live).toList();
   }

   static void render(StatusScreen s, GuiGraphics g, PlayerData data, int x, int y) {
      Font font = Minecraft.getInstance().font;
      int left = x + StatusScreen.PAD, right = x + StatusScreen.W - StatusScreen.PAD, cy = y + StatusScreen.TOP;
      Ui.text(g, font, Component.translatable("lore.solo_leveling.desk").withStyle(st -> st.withItalic(true)), left, cy - 1, Ui.DIM);
      Ui.textRight(g, font, Component.translatable("lore.solo_leveling.records", Lore.have(data, (char)0), Lore.count((char)0)), right, cy - 1, Ui.CYAN);
      // where the window is taller than the screen, the last line stays on it
      int foot = Math.min(y + StatusScreen.H, s.height + 4), top = cy + 15, bottom = foot - 25;
      List<Character> sets = sets(data);
      if (open != ASK && open != SEASON && !sets.contains(open) && !sets.isEmpty()) {
         open = sets.getFirst();
      }

      // the index
      int iy = top, pitch = Math.clamp((bottom - top - 24) / (sets.size() + 1), 14, 18);
      for (char set : sets) {
         int have = Lore.have(data, set), count = Lore.count(set);
         index(s, g, font, left, iy, set, Component.translatable("lore.solo_leveling.set." + set), Component.literal(have + "/" + count), have / (float)count, have >= count);
         iy += pitch;
      }
      int kinds = GateRecord.kinds(data), gates = Rank.values().length * GatePlan.EACH;
      index(s, g, font, left, iy, (char)SEASON, Component.translatable("lore.solo_leveling.season"), Component.literal(kinds + "/" + gates), kinds / (float)gates, kinds >= gates);
      iy += pitch;
      List<Lore.Question> questions = questions();
      if (!questions.isEmpty()) {
         int done = (int)questions.stream().filter(q -> Lore.solved(data, q)).count();
         Ui.divider(g, left, left + LIST, iy + 1);
         index(s, g, font, left, iy + 6, (char)ASK, Component.translatable("lore.solo_leveling.questions"), Component.literal(done + "/" + questions.size()),
            done / (float)questions.size(), done >= questions.size());
      }
      g.fill(left + LIST + 5, top, left + LIST + 6, bottom, Ui.alpha(Ui.FRAME, 0x50));

      int px = left + LIST + 12;
      if (open == ASK && question > 0 && Lore.question(question) != null) {
         question(s, g, font, data, Lore.question(question), px, right, top, bottom);
      } else if (open == ASK) {
         questions(s, g, font, data, questions, px, right, top, bottom);
      } else if (open == SEASON) {
         season(s, g, font, data, px, right, top, bottom);
      } else {
         titles(s, g, font, data, px, right, top, bottom);
      }
      if (open != SEASON) {
         Ui.text(g, font, Component.translatable("lore.solo_leveling.hint"), left, foot - 18, Ui.FAINT);
      }
      Component notes = Component.translatable(Reading.notes() ? "lore.solo_leveling.notes.on" : "lore.solo_leveling.notes.off");
      int nw = font.width(notes) + 8;
      s.chip(g, right - nw, foot - 20, nw, notes, Reading.notes(), true, Ui.CYAN, () -> {
         Reading.set(Reading.NOTES, !Reading.notes());
         s.click(1.2F);
      });
   }

   private static void index(StatusScreen s, GuiGraphics g, Font font, int x, int y, char set, Component label, Component count, float part, boolean full) {
      boolean here = open == set, hovered = s.over(x - 3, y - 2, x + LIST + 2, y + 15);
      if (here || hovered) {
         g.fill(x - 3, y - 2, x + LIST + 2, y + 15, here ? 0x344FD8FF : 0x184FD8FF);
      }
      if (here) {
         g.fill(x - 3, y - 2, x - 2, y + 15, Ui.CYAN);
      }
      Ui.text(g, font, Component.literal(font.plainSubstrByWidth(label.getString(), LIST - font.width(count) - 5)), x + 1, y, here ? Ui.BRIGHT : hovered ? Ui.TEXT : Ui.DIM);
      Ui.textRight(g, font, count, x + LIST - 1, y, full ? Ui.GOLD : here ? Ui.TEXT : Ui.DIM);
      g.fill(x + 1, y + 11, x + LIST - 1, y + 12, 0xFF12304A);
      g.fill(x + 1, y + 11, x + 1 + Math.round((LIST - 2) * Math.clamp(part, 0.0F, 1.0F)), y + 12, full ? Ui.GOLD : Ui.FRAME);
      if (!here || question > 0) {
         s.hit(x - 3, y - 2, x + LIST + 2, y + 15, shift -> {
            open = set;
            question = 0;
            scroll = 0;
            s.click(1.2F);
         });
      }
   }

   /** The titles of one set: what is there can be opened again, what is not is a thin empty line. */
   private static void titles(StatusScreen s, GuiGraphics g, Font font, PlayerData data, int x, int right, int top, int bottom) {
      List<Lore.Piece> pieces = Lore.PIECES.values().stream().filter(p -> p.built() && p.set() == open).toList();
      int view = bottom - top, content = pieces.size() * ROW;
      max = Math.max(0, content - view);
      scroll = Math.clamp(scroll, 0, max);
      int edge = max > 0 ? right - 6 : right;
      g.enableScissor(x - 3, top - 1, right + 3, bottom);
      for (int i = 0; i < pieces.size(); i++) {
         Lore.Piece piece = pieces.get(i);
         int ry = top + i * ROW - scroll;
         if (ry + ROW < top || ry > bottom) {
            continue;
         }
         if (!Lore.has(data, piece)) {
            // the lengths differ a little, as titles do, and say nothing
            g.fill(x + 8, ry + 6, x + 60 + piece.number() * 37 % 50, ry + 7, Ui.alpha(Ui.FAINT, 0x68));
            continue;
         }
         boolean fresh = !Lore.read(data, piece), hovered = s.over(x - 3, Math.max(top, ry), edge, Math.min(bottom, ry + ROW));
         if (hovered) {
            g.fill(x - 3, ry, edge, ry + ROW, 0x244FD8FF);
         }
         g.fill(x + 1, ry + 5, x + 4, ry + 8, fresh ? Ui.GOLD : Ui.alpha(Ui.FRAME, 0xA0));
         String title = LoreText.words(piece.key() + ".title");
         int room = edge - x - 9;
         if (font.width(title) > room) {
            title = font.plainSubstrByWidth(title, room - font.width("...")) + "...";
         }
         Ui.text(g, font, Component.literal(title), x + 8, ry + 2, hovered ? Ui.BRIGHT : fresh ? Ui.GOLD : Ui.TEXT);
         if (ry >= top - ROW / 2 && ry + ROW / 2 <= bottom) {
            s.hit(x - 3, Math.max(top, ry), edge, Math.min(bottom, ry + ROW), shift -> send(Actions.LORE_READ, piece.number()));
         }
      }
      g.disableScissor();
      if (max > 0) {
         int thumb = Math.max(12, view * view / content), ty = top + (view - thumb) * scroll / max;
         g.fill(right - 2, top, right, bottom, 0x30FFFFFF);
         g.fill(right - 2, ty, right, ty + thumb, Ui.CYAN);
      }
   }

   /** The gates this hunter has ended, rank by rank: its name in its own colour and what became of it. The others are thin empty lines. */
   private static void season(StatusScreen s, GuiGraphics g, Font font, PlayerData data, int x, int right, int top, int bottom) {
      int view = bottom - top, edge = right - 6, y = top - scroll;
      g.enableScissor(x - 3, top - 1, right + 3, bottom);
      for (Rank rank : Rank.values()) {
         Ui.text(g, font, Component.translatable("lore.solo_leveling.season.rank", rank.name()), x + 1, y + 1, 0xFF000000 | rank.color);
         Ui.textRight(g, font, Component.literal(GateRecord.kinds(data, rank) + "/" + GatePlan.EACH), edge, y + 1, Ui.DIM);
         y += ROW + 1;
         for (int n = 0; n < GatePlan.EACH; n++) {
            int index = rank.ordinal() * GatePlan.EACH + n + 1;
            GatePlan gate = GatePlan.at(index);
            if (gate == null || !GateRecord.has(data, index)) {
               g.fill(x + 8, y + 6, x + 60 + index * 37 % 50, y + 7, Ui.alpha(Ui.FAINT, 0x68));
               y += ROW;
               continue;
            }
            g.fill(x + 1, y + 4, x + 4, y + 7, gate.color);
            for (FormattedCharSequence line : font.split(gate.title(), edge - x - 8)) {
               g.drawString(font, line, x + 8, y + 1, Ui.TEXT, false);
               y += 10;
            }
            for (FormattedCharSequence line : font.split(Component.translatable("lore.solo_leveling.season." + gate.id), edge - x - 8)) {
               g.drawString(font, line, x + 8, y + 1, Ui.DIM, false);
               y += 10;
            }
            y += 4;
         }
         y += 5;
      }
      g.disableScissor();
      int content = y + scroll - top;
      max = Math.max(0, content - view);
      scroll = Math.clamp(scroll, 0, max);
      if (max > 0) {
         int thumb = Math.max(12, view * view / content), ty = top + (view - thumb) * scroll / max;
         g.fill(right - 2, top, right, bottom, 0x30FFFFFF);
         g.fill(right - 2, ty, right, ty + thumb, Ui.CYAN);
      }
   }

   private static void questions(StatusScreen s, GuiGraphics g, Font font, PlayerData data, List<Lore.Question> questions, int x, int right, int top, int bottom) {
      max = 0;
      int pitch = Math.min(17, (bottom - top) / Math.max(1, questions.size()));
      for (int i = 0; i < questions.size(); i++) {
         Lore.Question q = questions.get(i);
         int ry = top + i * pitch;
         boolean hovered = s.over(x - 3, ry, right, ry + pitch - 1), solved = Lore.solved(data, q);
         if (hovered) {
            g.fill(x - 3, ry, right, ry + pitch - 1, 0x244FD8FF);
         }
         Ui.text(g, font, Component.translatable("lore.solo_leveling.q" + q.n() + ".title"), x + 1, ry + 3, hovered ? Ui.BRIGHT : solved ? Ui.GOLD : Ui.TEXT);
         if (solved) {
            small(g, right - 16, ry + 3, Lore.opened(data, q.n()));
         } else {
            dots(g, data, q, right - 2 - q.pieces().size() * 8, ry + 4);
         }
         s.hit(x - 3, ry, right, ry + pitch - 1, shift -> {
            question = q.n();
            s.click(1.2F);
         });
      }
   }

   /** One small diamond for each piece a question asks for, filled once it is read. */
   private static void dots(GuiGraphics g, PlayerData data, Lore.Question q, int x, int y) {
      int lit = (int)q.pieces().stream().filter(p -> Lore.read(data, p)).count();
      for (int i = 0; i < q.pieces().size(); i++) {
         int c = i < lit ? Ui.GOLD : Ui.FAINT, dx = x + i * 8 + 3;
         for (int k = 0; k < 7; k++) {
            int half = 3 - Math.abs(3 - k);
            if (i < lit) {
               g.fill(dx - half, y + k, dx + half + 1, y + k + 1, c);
            } else {
               g.fill(dx - half, y + k, dx - half + 1, y + k + 1, c);
               g.fill(dx + half, y + k, dx + half + 1, y + k + 1, c);
            }
         }
      }
   }

   /** A small envelope: closed with its seal, or open. */
   private static void small(GuiGraphics g, int x, int y, boolean opened) {
      g.fill(x, y, x + 14, y + 9, 0xFFDCCBA2);
      g.renderOutline(x, y, 14, 9, 0xFF8A6A3E);
      for (int i = 0; i < 6; i++) {
         int fy = opened ? y - i / 2 : y + 1 + i / 2;
         g.fill(x + 1 + i, fy, x + 2 + i, fy + 1, 0xFF8A6A3E);
         g.fill(x + 12 - i, fy, x + 13 - i, fy + 1, 0xFF8A6A3E);
      }
      if (!opened) {
         g.fill(x + 6, y + 3, x + 8, y + 5, 0xFF9E2A2A);
      }
   }

   private static void question(StatusScreen s, GuiGraphics g, Font font, PlayerData data, Lore.Question q, int x, int right, int top, int bottom) {
      max = 0;
      int wide = right - x;
      Component back = Component.translatable("lore.solo_leveling.questions.back");
      boolean hovered = s.over(x - 2, top - 2, x + font.width(back) + 3, top + 10);
      Ui.text(g, font, back, x, top, hovered ? Ui.BRIGHT : Ui.FRAME);
      s.hit(x - 2, top - 2, x + font.width(back) + 3, top + 10, shift -> {
         question = 0;
         s.click(1.0F);
      });
      String key = "lore.solo_leveling.q" + q.n();
      dots(g, data, q, right - q.pieces().size() * 8, top);
      int y = top + 15;
      Ui.text(g, font, Component.translatable(key + ".title").withStyle(st -> st.withBold(true)), x, y, Ui.BRIGHT);
      y += 11;
      y = wrapped(g, font, Component.translatable(key + ".ask"), x, y, wide, Ui.CYAN) + 3;
      y = wrapped(g, font, Component.literal(LoreText.words(key + ".text")).withStyle(st -> st.withItalic(true)), x, y, wide, Ui.DIM) + 3;
      boolean solved = Lore.solved(data, q);
      String answer = LoreHud.LETTERS.get(q.n() + 100), nudge = LoreHud.LETTERS.get(q.n());
      if (solved) {
         if (Lore.opened(data, q.n()) && answer == null && asked != q.n()) {
            // opened before: the porter's lines are fetched again
            asked = q.n();
            PacketDistributor.sendToServer(new Net.Action(Actions.LORE_ENVELOPE, q.n(), 0));
         }
         if (answer != null) {
            strip(g, font, answer, x - 2, y, wide + 4, bottom);
         } else if (!Lore.opened(data, q.n())) {
            envelope(s, g, font, q, x, y, wide, bottom);
         }
         return;
      }
      y = wrapped(g, font, missing(data, q), x, y, wide, Ui.FAINT) + 4;
      if (q.pieces().stream().noneMatch(p -> Lore.read(data, p))) {
         return;
      }
      if (nudge != null) {
         strip(g, font, nudge, x - 2, y, wide + 4, bottom);
      } else {
         Component ask = Component.translatable("lore.solo_leveling.nudge");
         s.chip(g, x, y, font.width(ask) + 12, ask, false, true, Ui.GOLD, () -> send(Actions.LORE_NUDGE, q.n()));
      }
   }

   private static void envelope(StatusScreen s, GuiGraphics g, Font font, Lore.Question q, int x, int y, int wide, int bottom) {
      List<FormattedCharSequence> lines = font.split(Component.translatable("lore.solo_leveling.envelope"), wide);
      int h = 64 + 4 + lines.size() * 10, ex = x + (wide - 104) / 2, ey = y + Math.max(0, (bottom - y - h) / 2);
      boolean hovered = s.over(ex, ey, ex + 104, ey + h);
      if (hovered) {
         for (int i = 1; i <= 3; i++) {
            g.renderOutline(ex - i, ey - i, 104 + 2 * i, 64 + 2 * i, Ui.alpha(Ui.GOLD, 0x90 / i));
         }
      }
      RenderSystem.enableBlend();
      g.blit(art("envelope"), ex, ey, 0.0F, 0.0F, 104, 64, 104, 64);
      int ty = ey + 69;
      for (FormattedCharSequence line : lines) {
         g.drawString(font, line, x + (wide - font.width(line)) / 2, ty, hovered ? Ui.BRIGHT : Ui.GOLD, false);
         ty += 10;
      }
      s.hit(ex, ey, ex + 104, ey + h, shift -> send(Actions.LORE_ENVELOPE, q.n()));
   }

   /** What the porter wrote, on a strip of his paper; smaller letters rather than a line that does not fit. */
   private static void strip(GuiGraphics g, Font font, String text, int x, int y, int w, int bottom) {
      boolean plain = Reading.plain();
      List<Component> source = LoreText.parse(text, plain ? 0x101010 : 0x3A2413, plain ? 0x101010 : 0x5B2A1C, plain);
      float scale = 1.0F;
      List<FormattedCharSequence> lines = new ArrayList<>();
      for (; ; scale -= 0.125F) {
         lines.clear();
         for (Component c : source) {
            lines.addAll(font.split(c, (int)((w - 16) / scale)));
         }
         if (scale <= 0.5F || y + lines.size() * 10 * scale + 14 <= bottom) {
            break;
         }
      }
      int h = Math.round(lines.size() * 10 * scale) + 14;
      if (plain) {
         g.fill(x, y, x + w, y + h, 0xFFF4F0E6);
      } else {
         // the strip's upper and lower edge, and its middle as often as needed
         RenderSystem.enableBlend();
         int cap = Math.min(20, h / 2);
         g.blit(art("strip"), x, y, w, cap, 0.0F, 0.0F, 176, cap, 176, 96);
         for (int my = y + cap; my < y + h - cap; my += 40) {
            int part = Math.min(40, y + h - cap - my);
            g.blit(art("strip"), x, my, w, part, 0.0F, 28.0F, 176, part, 176, 96);
         }
         g.blit(art("strip"), x, y + h - cap, w, cap, 0.0F, 96.0F - cap, 176, cap, 176, 96);
      }
      g.pose().pushPose();
      g.pose().translate(x + 8, y + 8, 0.0F);
      g.pose().scale(scale, scale, 1.0F);
      for (int i = 0; i < lines.size(); i++) {
         g.drawString(font, lines.get(i), 0, i * 10, 0xFF3A2413, false);
      }
      g.pose().popPose();
   }

   /** Where the missing pieces are, never which: "one in the Citadel, one in the descent". */
   static Component missing(PlayerData data, Lore.Question q) {
      MutableComponent line = Component.empty();
      boolean any = false;
      for (char set : Lore.SETS.toCharArray()) {
         int n = (int)q.pieces().stream().filter(p -> p.set() == set && !Lore.read(data, p)).count();
         if (n > 0) {
            line.append(any ? ", " : "").append(Component.translatable("lore.solo_leveling.where." + set, Component.translatable("lore.solo_leveling.number." + n)));
            any = true;
         }
      }
      return Component.translatable("lore.solo_leveling.missing", line);
   }

   private static int wrapped(GuiGraphics g, Font font, Component text, int x, int y, int wide, int color) {
      for (FormattedCharSequence line : font.split(text, wide)) {
         g.drawString(font, line, x, y, color, false);
         y += 10;
      }
      return y;
   }

   private static void send(int op, int a) {
      PacketDistributor.sendToServer(new Net.Action(op, a, 0));
   }

   private static ResourceLocation art(String name) {
      return ResourceLocation.fromNamespaceAndPath(SoloLeveling.MODID, "textures/gui/lore/" + name + ".png");
   }
}
