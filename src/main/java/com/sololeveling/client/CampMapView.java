package com.sololeveling.client;

import com.sololeveling.Camps;
import com.sololeveling.Net;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

/**
 * The camp map, drawn the same for travel (at a camp's post) and for rising after death. Left: the region from above,
 * north up, with the fog wall, the mountain range, the palace and every camp as a dot (cyan secured, red open but
 * held, faint held). Right: the camps that may be chosen, nearest first, and the button. Fills and text only, in
 * the System's look.
 */
final class CampMapView {
   static final int W = 344;
   static final int H = 212;
   static final int PAD = 12;
   static final int MAP = 150;
   static final int ROW = 15;
   static final int ROWS = 7;
   static final int RED = 0xFFFF6B6B;
   static final int SAFE = 0xFF6BE5C8;

   private record Hit(int x0, int y0, int x1, int y1, Runnable action) {
      boolean contains(double x, double y) {
         return x >= this.x0 && x < this.x1 && y >= this.y0 && y < this.y1;
      }
   }

   final Net.CampMap map;
   final boolean respawn;
   /** What may be chosen, nearest first; in the respawn view a null at the end stands for the hunter's own spawn point. */
   final List<Net.CampMap.Entry> choices = new ArrayList<>();
   private final Consumer<Net.CampMap.Entry> confirm;
   private final List<Hit> hits = new ArrayList<>();
   private final long openedAt = System.currentTimeMillis();
   int selected;
   private int scroll;
   int x;
   int y;

   CampMapView(Net.CampMap map, Consumer<Net.CampMap.Entry> confirm) {
      this.map = map;
      this.respawn = map.mode() == Camps.MAP_RESPAWN;
      this.confirm = confirm;
      for (Net.CampMap.Entry entry : map.entries()) {
         if (entry.is(Camps.F_CHOOSE)) {
            this.choices.add(entry);
         }
      }
      this.choices.sort(Comparator.comparingDouble(this::distance));
      if (this.respawn) {
         this.choices.add(null);
      }
   }

   double distance(Net.CampMap.Entry entry) {
      double dx = entry.x() - this.map.x();
      double dz = entry.z() - this.map.z();
      return Math.sqrt(dx * dx + dz * dz);
   }

   void layout(int width, int height) {
      this.x = (width - W) / 2;
      this.y = (height - H) / 2;
   }

   Net.CampMap.Entry chosen() {
      return this.choices.isEmpty() ? null : this.choices.get(Math.clamp(this.selected, 0, this.choices.size() - 1));
   }

   boolean hasChoice() {
      return !this.choices.isEmpty();
   }

   void select(int index) {
      if (this.choices.isEmpty()) {
         return;
      }
      this.selected = Math.floorMod(index, this.choices.size());
      if (this.selected < this.scroll) {
         this.scroll = this.selected;
      } else if (this.selected >= this.scroll + ROWS) {
         this.scroll = this.selected - ROWS + 1;
      }
   }

   void scroll(double amount) {
      int most = Math.max(0, this.choices.size() - ROWS);
      this.scroll = Math.clamp(this.scroll - (int)Math.signum(amount), 0, most);
   }

   void go() {
      if (!this.choices.isEmpty()) {
         this.confirm.accept(this.chosen());
      }
   }

   boolean click(double mx, double my) {
      for (Hit hit : List.copyOf(this.hits)) {
         if (hit.contains(mx, my)) {
            hit.action().run();
            return true;
         }
      }
      return false;
   }

   static Component name(Net.CampMap.Entry entry) {
      return Camps.title(entry.name());
   }

   private static String blocks(double d) {
      return d >= 1000.0 ? String.format(java.util.Locale.ROOT, "%.1fk", d / 1000.0) : Integer.toString((int)Math.round(d));
   }

   private static int pulse(int color) {
      float p = 0.5F + 0.5F * (float)Math.sin(System.currentTimeMillis() / 240.0);
      return Ui.alpha(color, 0x70 + Math.round(0x8F * p));
   }

   /** A ring of single pixels. */
   private static void ring(GuiGraphics g, float cx, float cy, float r, int color) {
      int steps = Math.max(24, Math.round(r * 7.0F));
      int lastX = Integer.MIN_VALUE;
      int lastY = Integer.MIN_VALUE;
      for (int i = 0; i < steps; i++) {
         double a = Math.PI * 2.0 * i / steps;
         int px = Math.round(cx + (float)Math.cos(a) * r);
         int py = Math.round(cy + (float)Math.sin(a) * r);
         if (px != lastX || py != lastY) {
            g.fill(px, py, px + 1, py + 1, color);
            lastX = px;
            lastY = py;
         }
      }
   }

   void render(GuiGraphics g, Font font, int mouseX, int mouseY, Component heading, Component sub, int headColor) {
      this.hits.clear();
      float open = Math.clamp((System.currentTimeMillis() - this.openedAt) / 180.0F, 0.0F, 1.0F);
      open = 1.0F - (1.0F - open) * (1.0F - open);
      g.pose().pushPose();
      g.pose().translate(0.0F, (1.0F - open) * 10.0F, 0.0F);
      int x = this.x;
      int y = this.y;
      Ui.panel(g, x, y, W, H);
      g.fill(x, y, x + 2, y + H, headColor);
      Ui.text(g, font, heading, x + PAD, y + 8, headColor);
      Ui.text(g, font, Component.literal(font.plainSubstrByWidth(sub.getString(), W - 2 * PAD)), x + PAD, y + 21, Ui.DIM);
      Ui.divider(g, x + PAD, x + W - PAD, y + 33);
      this.drawMap(g, font, mouseX, mouseY);
      this.drawList(g, font, mouseX, mouseY);
      g.pose().popPose();
   }

   private void drawMap(GuiGraphics g, Font font, int mouseX, int mouseY) {
      int mx = this.x + PAD;
      int my = this.y + 40;
      g.fill(mx, my, mx + MAP, my + MAP, 0xC0030A16);
      g.renderOutline(mx, my, MAP, MAP, 0xFF1F5578);
      float cx = mx + MAP / 2.0F;
      float cy = my + MAP / 2.0F;
      float scale = (MAP / 2.0F - 5.0F) / 3000.0F;
      // the land, from outside in: fog wall, the range, the palace, the Spire
      ring(g, cx, cy, 3000 * scale, Ui.alpha(Ui.CYAN, 0x90));
      ring(g, cx, cy, 3000 * scale - 1.0F, Ui.alpha(Ui.CYAN, 0x30));
      ring(g, cx, cy, 1500 * scale, Ui.alpha(Ui.DIM, 0x70));
      ring(g, cx, cy, 800 * scale, Ui.alpha(Ui.DIM, 0x70));
      ring(g, cx, cy, 300 * scale, Ui.alpha(Ui.GOLD, 0x90));
      g.fill(Math.round(cx) - 1, Math.round(cy) - 1, Math.round(cx) + 1, Math.round(cy) + 1, Ui.GOLD);
      Net.CampMap.Entry chosen = this.chosen();
      for (Net.CampMap.Entry entry : this.map.entries()) {
         int px = Math.round(cx + entry.x() * scale);
         int py = Math.round(cy + entry.z() * scale);
         boolean choose = entry.is(Camps.F_CHOOSE);
         int color = entry.is(Camps.F_HERE) ? Ui.GOLD : entry.is(Camps.F_SECURED) ? (choose || !this.respawn ? SAFE : Ui.alpha(SAFE, 0x80))
            : choose ? RED : Ui.FAINT;
         int s = entry.is(Camps.F_EDGE) ? 2 : 1;
         g.fill(px - s, py - s, px + s + 1, py + s + 1, color);
         if (entry.is(Camps.F_HERE)) {
            g.renderOutline(px - s - 2, py - s - 2, 2 * s + 5, 2 * s + 5, Ui.alpha(Ui.GOLD, 0xA0));
         }
         if (entry == chosen) {
            g.renderOutline(px - s - 3, py - s - 3, 2 * s + 7, 2 * s + 7, pulse(Ui.BRIGHT));
         }
         if (choose) {
            int index = this.choices.indexOf(entry);
            this.hits.add(new Hit(px - 4, py - 4, px + 5, py + 5, () -> this.select(index)));
         }
      }
      if (this.respawn) {
         // where the hunter fell
         int fx = Math.round(cx + this.map.x() * scale);
         int fz = Math.round(cy + this.map.z() * scale);
         if (fx >= mx + 2 && fx < mx + MAP - 2 && fz >= my + 2 && fz < my + MAP - 2) {
            for (int i = -2; i <= 2; i++) {
               g.fill(fx + i, fz + i, fx + i + 1, fz + i + 1, RED);
               g.fill(fx + i, fz - i, fx + i + 1, fz - i + 1, RED);
            }
         }
      }
      // north mark on a small dark plate, so the outer ring and a camp marker no longer strike through it
      g.fill(mx + MAP / 2 - 5, my + 1, mx + MAP / 2 + 6, my + 12, 0xE0081420);
      Ui.text(g, font, Component.literal("N"), mx + MAP / 2 - 2, my + 3, Ui.DIM);
      // the key
      int ky = my + MAP + 5;
      int kx = mx;
      kx = this.key(g, font, kx, ky, SAFE, Component.translatable("gui.solo_leveling.camp.key.secured"));
      kx = this.key(g, font, kx, ky, RED, Component.translatable("gui.solo_leveling.camp.key.hostile"));
      this.key(g, font, kx, ky, Ui.FAINT, Component.translatable("gui.solo_leveling.camp.key.held"));
   }

   private int key(GuiGraphics g, Font font, int x, int y, int color, Component label) {
      g.fill(x, y + 2, x + 4, y + 6, color);
      Ui.text(g, font, label, x + 7, y, Ui.DIM);
      return x + 7 + font.width(label) + 8;
   }

   private void drawList(GuiGraphics g, Font font, int mouseX, int mouseY) {
      int lx = this.x + PAD + MAP + 12;
      int lw = this.x + W - PAD - lx;
      int ly = this.y + 40;
      Ui.text(g, font, Component.translatable(this.respawn ? "gui.solo_leveling.camp.rise_at" : "gui.solo_leveling.camp.travel_to"), lx, ly, Ui.FAINT);
      ly += 12;
      if (this.choices.isEmpty()) {
         Ui.text(g, font, Component.translatable("gui.solo_leveling.camp.none"), lx, ly + 4, Ui.DIM);
      }
      for (int row = 0; row < ROWS && this.scroll + row < this.choices.size(); row++) {
         int i = this.scroll + row;
         Net.CampMap.Entry entry = this.choices.get(i);
         int ry = ly + row * ROW;
         boolean sel = i == this.selected;
         boolean hover = mouseX >= lx && mouseX < lx + lw && mouseY >= ry && mouseY < ry + ROW - 1;
         boolean hostile = entry != null && entry.is(Camps.F_HOSTILE);
         int color = entry == null ? Ui.GOLD : hostile ? RED : SAFE;
         if (sel) {
            g.fill(lx, ry, lx + lw, ry + ROW - 1, Ui.alpha(color, 0x2C));
            g.renderOutline(lx, ry, lw, ROW - 1, Ui.alpha(color, 0xB0));
         } else if (hover) {
            g.fill(lx, ry, lx + lw, ry + ROW - 1, 0x204FD8FF);
         }
         g.fill(lx, ry, lx + 2, ry + ROW - 1, color);
         Component right;
         if (entry == null) {
            right = Component.empty();
         } else if (this.respawn && i == 0) {
            right = Component.translatable("gui.solo_leveling.camp.nearest");
         } else {
            right = Component.literal(blocks(this.distance(entry)));
         }
         int rw = font.width(right);
         Component label = entry == null ? Component.translatable("gui.solo_leveling.camp.own_spawn") : name(entry);
         String text = font.plainSubstrByWidth(label.getString(), lw - 10 - rw - 4);
         Ui.text(g, font, Component.literal(text), lx + 6, ry + 3, sel ? Ui.TEXT : Ui.DIM);
         Ui.textRight(g, font, right, lx + lw - 4, ry + 3, this.respawn && i == 0 && entry != null ? Ui.GOLD : Ui.FAINT);
         this.hits.add(new Hit(lx, ry, lx + lw, ry + ROW - 1, () -> this.select(i)));
      }
      if (this.choices.size() > ROWS) {
         // a thin scroll bar at the list's right edge
         int track = ROWS * ROW - 1;
         int thumb = Math.max(8, track * ROWS / this.choices.size());
         int at = (track - thumb) * this.scroll / Math.max(1, this.choices.size() - ROWS);
         g.fill(lx + lw + 2, ly, lx + lw + 3, ly + track, 0xFF12304A);
         g.fill(lx + lw + 2, ly + at, lx + lw + 3, ly + at + thumb, Ui.CYAN);
      }
      // what the choice means, and the button
      Net.CampMap.Entry chosen = this.chosen();
      int by = this.y + H - PAD - 18;
      if (!this.choices.isEmpty()) {
         boolean hostile = chosen != null && chosen.is(Camps.F_HOSTILE);
         String key = chosen == null ? "gui.solo_leveling.camp.what.own" : hostile ? "gui.solo_leveling.camp.what.hostile" : "gui.solo_leveling.camp.what.safe";
         List<net.minecraft.util.FormattedCharSequence> lines = font.split(Component.translatable(key), lw);
         for (int i = 0; i < lines.size() && i < 2; i++) {
            g.drawString(font, lines.get(i), lx, by - 22 + i * 10, hostile ? RED : Ui.DIM, false);
         }
         boolean over = mouseX >= lx && mouseX < lx + lw && mouseY >= by && mouseY < by + 18;
         int color = hostile ? RED : chosen == null ? Ui.GOLD : Ui.CYAN;
         g.fill(lx, by, lx + lw, by + 18, Ui.alpha(color, over ? 0x50 : 0x28));
         g.renderOutline(lx, by, lw, 18, over ? color : Ui.alpha(color, 0xC0));
         Component label = Component.translatable(this.respawn ? "gui.solo_leveling.camp.rise" : hostile ? "gui.solo_leveling.camp.go.hostile" : "gui.solo_leveling.camp.go");
         Ui.textCentered(g, font, label, lx + lw / 2, by + 5, over ? Ui.BRIGHT : Ui.TEXT);
         this.hits.add(new Hit(lx, by, lx + lw, by + 18, this::go));
      }
   }
}
