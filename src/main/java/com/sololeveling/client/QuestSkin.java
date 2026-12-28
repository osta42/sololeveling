package com.sololeveling.client;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;

/**
 * The quest book in the System's look (docs/QUESTS.md, "The System look"). Everything here is only drawing: the hooks in
 * com.sololeveling.questmixin call it in place of FTB Quests' own. It knows nothing of FTB's classes, so it loads without them.
 */
public final class QuestSkin {
   /** What a page is to this hunter right now. */
   public enum State {
      LOCKED(0xFF4A6C88), OPEN(Ui.CYAN), STARTED(Ui.CYAN), CLAIM(Ui.GOLD), DONE(0xFFA58BFF);

      public final int color;

      State(int color) {
         this.color = color;
      }

      public Component label() {
         return Component.translatable("gui.solo_leveling.book." + this.name().toLowerCase(Locale.ROOT));
      }
   }

   /** The strip of buttons on the right, FTB's own width. */
   public static final int STRIP = 20;
   /** The band with the chapter's name over the pages. */
   public static final int HEADER = 24;
   private static final Set<String> SHAPES = Set.of("circle", "hexagon", "pentagon", "octagon", "diamond", "square", "rsquare", "gear", "heart");
   private static final Map<String, ResourceLocation> ART = new HashMap<>();
   /** The chapter list was put away with its button; it comes out again at the left edge, as in FTB's own book. */
   public static boolean tucked;

   private QuestSkin() {
   }

   private static ResourceLocation art(String name) {
      return ART.computeIfAbsent(name, n -> ResourceLocation.fromNamespaceAndPath("solo_leveling", "textures/gui/quest/" + n + ".png"));
   }

   private static Font font() {
      return Minecraft.getInstance().font;
   }

   /** The chapter list stands beside the pages whenever there is room for both. */
   public static boolean docked() {
      return !tucked && roomy();
   }

   public static boolean roomy() {
      return Minecraft.getInstance().getWindow().getGuiScaledWidth() >= 400;
   }

   /** The widest the chapter list may grow: a long title is cut, the pages keep most of the screen. */
   public static int listCap(int screenWidth) {
      return Math.max(100, screenWidth * (screenWidth >= 500 ? 38 : 34) / 100);
   }

   private static float pulse() {
      return 0.5F + 0.5F * (float)Math.sin(System.currentTimeMillis() * 0.0035);
   }

   private static void image(GuiGraphics g, String name, int x, int y, int w, int h, int color, float alpha) {
      RenderSystem.enableBlend();
      RenderSystem.defaultBlendFunc();
      g.setColor((color >> 16 & 255) / 255.0F, (color >> 8 & 255) / 255.0F, (color & 255) / 255.0F, alpha);
      g.blit(art(name), x, y, w, h, 0.0F, 0.0F, 1, 1, 1, 1);
      g.setColor(1.0F, 1.0F, 1.0F, 1.0F);
      RenderSystem.enableBlend();
   }

   public static void glyph(GuiGraphics g, String name, int x, int y, int size, int color) {
      image(g, "glyph_" + name, x, y, size, size, color, (color >>> 24) / 255.0F);
   }

   // ---------------------------------------------------------------- windows

   /** The whole-screen sheet behind the pages, or a System panel for FTB's smaller windows. */
   public static void window(GuiGraphics g, int x, int y, int w, int h) {
      if (w < g.guiWidth() - 2 || h < g.guiHeight() - 2) {
         Ui.panel(g, x, y, w, h);
         return;
      }
      g.fillGradient(x, y, x + w, y + h, 0xF20A1A34, 0xF6030813);
      // a quiet grid, every fourth line a little clearer
      for (int i = 0, gx = x + w / 2 % 24; gx < x + w; gx += 24, i++) {
         g.fill(gx, y, gx + 1, y + h, i % 4 == 0 ? 0x124FD8FF : 0x084FD8FF);
      }
      for (int i = 0, gy = y + h / 2 % 24; gy < y + h; gy += 24, i++) {
         g.fill(x, gy, x + w, gy + 1, i % 4 == 0 ? 0x124FD8FF : 0x084FD8FF);
      }
      // violet light rising from below, the night over the top
      g.fillGradient(x, y + h - h / 3, x + w, y + h, 0x006A4FFF, 0x266A4FFF);
   }

   /** The bar of buttons down the right side. */
   public static void strip(GuiGraphics g, int x, int y, int w, int h) {
      g.fillGradient(x, y, x + w, y + h, 0xC00A1C36, 0xC0030A16);
      g.fill(x, y, x + 1, y + h, 0xA02FA8E0);
      g.fill(x - 1, y, x, y + h, 0x204FD8FF);
   }

   public static void button(GuiGraphics g, int x, int y, int w, int h, boolean hovered, boolean enabled) {
      g.fillGradient(x, y, x + w, y + h, !enabled ? 0x60081428 : hovered ? 0xC01C4A78 : 0xA0102644, !enabled ? 0x60040A14 : hovered ? 0xC0102C4C : 0xA0081630);
      g.renderOutline(x, y, w, h, !enabled ? 0xFF1A2A40 : hovered ? Ui.CYAN : 0xFF24557E);
   }

   public static void scrollBar(GuiGraphics g, int x, int y, int w, int h, boolean vertical) {
      if (vertical) {
         g.fill(x + w / 2 - 1, y, x + w / 2 + 1, y + h, Ui.CYAN);
      } else {
         g.fill(x, y + h / 2 - 1, x + w, y + h / 2 + 1, Ui.CYAN);
      }
   }

   public static void menu(GuiGraphics g, int x, int y, int w, int h) {
      g.fill(x, y, x + w, y + h, 0xFF050D1C);
      Ui.panel(g, x, y, w, h);
   }

   public static void present(GuiGraphics g, int x, int y, int size, boolean waiting) {
      glyph(g, "gift", x, y, size, waiting ? Ui.alpha(Ui.GOLD, 170 + (int)(85 * pulse())) : Ui.FAINT);
   }

   /** The left edge while the chapter list is put away. */
   public static void leftStrip(GuiGraphics g, int x, int y, int w, int h, boolean hovered) {
      g.fillGradient(x, y, x + w, y + h, 0xC00A1C36, 0xC0030A16);
      g.fill(x + w - 1, y, x + w, y + h, 0xA02FA8E0);
      g.fill(x + w, y, x + w + 1, y + h, 0x204FD8FF);
      glyph(g, "right", x + (w - 12) / 2, y + (h - 12) / 2, 12, hovered ? 0xFFFFFFFF : Ui.CYAN);
   }

   /** An arrow beside an open page; a gold dot says something before it is still undone. */
   public static void arrow(GuiGraphics g, int x, int y, int w, int h, boolean left, boolean empty, boolean open) {
      glyph(g, left ? "left" : "right", x, y, Math.min(w, h), empty ? 0xFF2A4258 : Ui.BRIGHT);
      if (open) {
         g.fill(x + w - 3, y, x + w, y + 3, Ui.GOLD);
      }
   }

   /** One button of the strip on the right: a small lit square and its glyph. */
   public static void tab(GuiGraphics g, int x, int y, int w, int h, boolean hovered) {
      if (hovered) {
         g.fill(x + 2, y, x + w - 1, y + h, 0x284FD8FF);
         g.fill(x, y + 1, x + 2, y + h - 1, Ui.CYAN);
      }
   }

   // ---------------------------------------------------------------- the chapter list

   public static void list(GuiGraphics g, int x, int y, int w, int h, int content, double scroll) {
      g.fillGradient(x, y, x + w, y + h, 0xFA0B1D38, 0xFA040B18);
      g.fill(x + w - 1, y, x + w, y + h, Ui.FRAME);
      g.fill(x + w, y, x + w + 1, y + h, 0x404FD8FF);
      g.fill(x + w + 1, y, x + w + 2, y + h, 0x184FD8FF);
      if (content > h) {
         int bar = Math.max(12, h * h / content);
         int at = y + (int)Math.round((h - bar) * Math.clamp(scroll / (content - h), 0.0, 1.0));
         g.fill(x + w - 3, at, x + w - 1, at + bar, 0xC04FD8FF);
      }
   }

   /** The list while a page is open: still there, but in the dark. */
   public static void listShade(GuiGraphics g, int x, int y, int w, int h) {
      g.pose().pushPose();
      g.pose().translate(0.0F, 0.0F, 250.0F);
      g.fill(x, y, x + w, y + h, 0xA0020812);
      g.pose().popPose();
   }

   /** The book's own name, how much of it is done, and the button that puts the list away. */
   public static void bookRow(GuiGraphics g, Component title, int x, int y, int w, int h, int percent, boolean hovered, boolean overPin) {
      g.fillGradient(x, y, x + w - 1, y + h - 1, 0x304FD8FF, 0x084FD8FF);
      String done = percent + "%";
      int right = x + w - 18;
      Ui.text(g, font(), cut(title, w - 18 - 6 - font().width(done) - 4), x + 6, y + 4, hovered ? 0xFFFFFFFF : Ui.BRIGHT);
      Ui.text(g, font(), Component.literal(done), right - font().width(done), y + 4, Ui.CYAN);
      g.fill(x, y + h - 2, x + w - 1, y + h, 0xFF071220);
      g.fill(x, y + h - 2, x + Math.round((w - 1) * percent / 100.0F), y + h, Ui.CYAN);
      glyph(g, docked() ? "left" : "list", x + w - 15, y + 2, 12, overPin ? 0xFFFFFFFF : Ui.DIM);
   }

   public static void groupRow(GuiGraphics g, Component title, int x, int y, int w, int h, boolean collapsed, boolean hovered) {
      glyph(g, collapsed ? "right" : "down", x + 3, y + 5, 9, hovered ? Ui.BRIGHT : Ui.CYAN);
      Component name = cut(title, w - 22);
      Ui.text(g, font(), name, x + 14, y + 6, hovered ? Ui.BRIGHT : Ui.CYAN);
      int from = x + 18 + font().width(name);
      if (from < x + w - 12) {
         for (int i = 0; i < 6; i++) {
            int a = from + (x + w - 6 - from) * i / 6, b = from + (x + w - 6 - from) * (i + 1) / 6;
            g.fill(a, y + 10, b, y + 11, Ui.alpha(Ui.CYAN, 0x70 - i * 0x12));
         }
      }
   }

   /** The room a chapter's row needs besides its title. */
   public static int rowExtra() {
      return 8 + font().width("100%");
   }

   public static void chapterRow(GuiGraphics g, Component title, int x, int y, int w, int h, int indent, int percent, boolean selected, boolean hovered, boolean closed, boolean claim) {
      if (selected) {
         g.fillGradient(x, y, x + w - 1, y + h, 0x704FD8FF, 0x383A6CFF);
         g.fill(x, y, x + 2, y + h, Ui.BRIGHT);
         g.fill(x, y, x + w - 1, y + 1, 0x604FD8FF);
         g.fill(x, y + h - 1, x + w - 1, y + h, 0x604FD8FF);
      } else if (hovered) {
         g.fill(x, y, x + w - 1, y + h, 0x284FD8FF);
      }
      int right = x + w - 5;
      int room = w - 18 - indent - rowExtra();
      int color = closed ? Ui.FAINT : selected ? 0xFFFFFFFF : hovered ? Ui.BRIGHT : percent >= 100 ? 0xFFBBA6FF : Ui.TEXT;
      Ui.text(g, font(), cut(title, room), x + 18 + indent, y + 3, color);
      if (closed) {
         glyph(g, "lock", right - 9, y + 2, 9, Ui.FAINT);
      } else if (claim) {
         glyph(g, "gift", right - 10, y + 2, 10, Ui.alpha(Ui.GOLD, 170 + (int)(85 * pulse())));
      } else if (percent >= 100) {
         glyph(g, "check", right - 9, y + 2, 9, State.DONE.color);
      } else if (percent > 0) {
         Ui.textRight(g, font(), Component.literal(percent + "%"), right, y + 3, selected ? Ui.BRIGHT : Ui.DIM);
      }
   }

   /** A title that is too long ends in dots. Its look (bold, colour) is kept. */
   public static Component cut(Component text, int room) {
      if (font().width(text) <= room) {
         return text;
      }
      String s = font().plainSubstrByWidth(text.getString(), Math.max(0, room - font().width("...")));
      Style style = text.getStyle();
      return Component.literal(s.stripTrailing() + "...").withStyle(style);
   }

   // ---------------------------------------------------------------- the pages

   /** Over the pages: the open chapter, how far it is, and what the colours mean. */
   public static void header(GuiGraphics g, Component title, int percent, int x, int y, int w, int h, boolean editing) {
      g.pose().pushPose();
      g.pose().translate(0.0F, 0.0F, 420.0F);
      g.fillGradient(x, y, x + w, y + HEADER, 0xF0081630, 0xC0081630);
      g.fillGradient(x, y + HEADER, x + w, y + HEADER + 6, 0x60081630, 0x00081630);
      Ui.divider(g, x + 6, x + w - 6, y + HEADER - 1);
      String done = percent + "%";
      int barW = Math.min(90, w / 4);
      int dw = font().width("100%");
      int right = x + w - 8;
      Ui.textRight(g, font(), Component.literal(done), right, y + 8, percent >= 100 ? State.DONE.color : Ui.CYAN);
      Ui.bar(g, right - dw - 6 - barW, y + 8, barW, 7, percent / 100.0F, percent >= 100 ? 0xFFC9B8FF : 0xFF7FE8FF, percent >= 100 ? 0xFF6A4FD0 : 0xFF1890C0);
      float scale = 1.25F;
      int room = (int)((right - dw - 6 - barW - 10 - x - 10) / scale);
      Component name = cut(title, room);
      Ui.textScaled(g, font(), name, x + 10 + font().width(name) * scale / 2.0F, y + 7, scale, Ui.BRIGHT);

      // the key at the foot, if it fits
      State[] states = {State.OPEN, State.CLAIM, State.DONE, State.LOCKED};
      int need = 0;
      for (State s : states) {
         need += 9 + font().width(s.label()) + 10;
      }
      if (need + 6 <= w && !editing) {
         int kx = x + (w - need + 10) / 2, ky = y + h - 13;
         g.fillGradient(x, y + h - 20, x + w, y + h, 0x00081630, 0xD0050E1E);
         for (State s : states) {
            g.fill(kx, ky + 1, kx + 6, ky + 7, Ui.alpha(s.color, 0x50));
            g.renderOutline(kx, ky + 1, 6, 6, s.color);
            Ui.text(g, font(), s.label(), kx + 9, ky, Ui.DIM);
            kx += 9 + font().width(s.label()) + 10;
         }
      }
      g.pose().popPose();
   }

   private static String shape(String id) {
      return SHAPES.contains(id) ? id : "circle";
   }

   private static void layer(GuiGraphics g, String shape, String layer, int x, int y, int w, int h, int color, float alpha) {
      // the shape itself takes the middle two thirds of its picture
      int px = Math.round(w * 0.285F), py = Math.round(h * 0.285F);
      image(g, "node_" + shape + "_" + layer, x - px, y - py, w + 2 * px, h + 2 * py, color, alpha);
   }

   /** A page's own plate, under its icon. */
   public static void node(GuiGraphics g, String id, int x, int y, int w, int h, State state, boolean hovered, boolean selected) {
      if (id.equals("none")) {
         return;
      }
      String shape = shape(id);
      float glow = hovered || selected ? 1.0F : switch (state) {
         case LOCKED -> 0.0F;
         case OPEN, STARTED -> 0.34F + 0.12F * pulse();
         case CLAIM -> 0.55F + 0.45F * pulse();
         case DONE -> 0.26F;
      };
      if (glow > 0.0F) {
         layer(g, shape, "glow", x, y, w, h, state.color, glow);
      }
      layer(g, shape, "fill", x, y, w, h, 0xFFFFFF, state == State.LOCKED ? 0.80F : 1.0F);
      if (state != State.LOCKED) {
         layer(g, shape, "glow", x, y, w, h, state.color, hovered ? 0.35F : 0.10F);
      }
      layer(g, shape, "edge", x, y, w, h, hovered || selected ? 0xFFFFFF : state.color, state == State.LOCKED ? 0.85F : 1.0F);
   }

   /** What lies over the icon: the dark of a locked page, how far a begun one is, the small sign in the corner. */
   public static void nodeOver(GuiGraphics g, String id, int x, int y, int w, int h, State state, int percent, boolean hovered, boolean pinned, boolean lock) {
      g.pose().pushPose();
      g.pose().translate(0.0F, 0.0F, 200.0F);
      if (state == State.LOCKED && !hovered && !id.equals("none")) {
         layer(g, shape(id), "fill", x, y, w, h, 0xFFFFFF, 0.52F);
      }
      if (state == State.STARTED && percent > 0 && w >= 14) {
         int bw = Math.round(w * 0.7F), bx = x + (w - bw) / 2;
         Ui.bar(g, bx, y + h - 2, bw, 4, percent / 100.0F, 0xFF7FE8FF, 0xFF1890C0);
      }
      int s = Math.max(6, Math.round(w * 0.42F));
      if (state == State.CLAIM) {
         badge(g, "gift", x + w - s + 2, y - 2, s, Ui.GOLD);
      } else if (state == State.DONE) {
         badge(g, "check", x + w - s + 2, y - 2, s, 0xFFC9B8FF);
      } else if (state == State.LOCKED && lock) {
         badge(g, "lock", x + w - s + 2, y + h - s + 2, s, 0xFF8FB4D0);
      }
      if (pinned) {
         badge(g, "pin", x - 2, y - 2, s, Ui.GOLD);
      }
      g.pose().popPose();
   }

   private static void badge(GuiGraphics g, String glyph, int x, int y, int s, int color) {
      image(g, "node_circle_fill", x - s / 3, y - s / 3, s + 2 * (s / 3), s + 2 * (s / 3), 0xFFFFFF, 1.0F);
      image(g, "node_circle_edge", x - s / 3, y - s / 3, s + 2 * (s / 3), s + 2 * (s / 3), color, 0.9F);
      int in = Math.max(1, Math.round(s * 0.18F));
      glyph(g, glyph, x + in, y + in, s - 2 * in, color);
   }

   // ---------------------------------------------------------------- an open page

   /** The open page's own window: a System panel, its name on a lit band, and what it is to the hunter on the upper edge. */
   public static void page(GuiGraphics g, int x, int y, int w, int h, int band, State state) {
      g.fill(x, y, x + w, y + h, 0xFF050D1C); // nothing of the map shines through the text
      Ui.panel(g, x, y, w, h);
      g.fillGradient(x + 1, y + 1, x + w - 1, y + band, 0x503A8CFF, 0x184FD8FF);
      Ui.divider(g, x + 4, x + w - 4, y + band);
      Component label = state.label();
      float scale = 0.75F;
      int tw = Math.round(font().width(label) * scale), cw = tw + 14;
      int cx = x + (w - cw) / 2, cy = Math.max(0, y - 8);
      g.fill(cx, cy, cx + cw, cy + 9, 0xFF071326);
      g.fill(cx, cy, cx + cw, cy + 9, Ui.alpha(state.color, state == State.CLAIM ? 0x30 + (int)(0x30 * pulse()) : 0x30));
      g.renderOutline(cx, cy, cw, 9, state.color);
      Ui.textScaled(g, font(), label, x + w / 2.0F, cy + 2, scale, state == State.LOCKED ? Ui.DIM : state.color);
   }

   /** The well one task or reward sits in. */
   public static void slot(GuiGraphics g, int x, int y, int w, int h, boolean done, boolean claim, boolean hovered) {
      int edge = hovered ? Ui.BRIGHT : claim ? Ui.GOLD : done ? State.DONE.color : 0xFF2A5F8A;
      g.fillGradient(x, y, x + w, y + h, 0xFF0D2240, 0xFF060F1E);
      if (claim || done) {
         g.fill(x + 1, y + 1, x + w - 1, y + h - 1, Ui.alpha(edge, claim ? 0x18 + (int)(0x28 * pulse()) : 0x18));
      }
      if (claim) {
         g.renderOutline(x - 1, y - 1, w + 2, h + 2, Ui.alpha(Ui.GOLD, 0x30 + (int)(0x50 * pulse())));
      }
      g.renderOutline(x, y, w, h, edge);
   }
}
