package com.sololeveling.client;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;

/**
 * The words of a piece, as its writer set them: a new line is a new line, an empty one a new paragraph, a line of three dashes a new page,
 * *another hand* and **what matters**.
 */
final class LoreText {
   /** One line on a page; {@code gap}: the half-empty line between two paragraphs. */
   record Line(FormattedCharSequence text, boolean gap) {
   }

   private LoreText() {
   }

   static String words(String key) {
      return Language.getInstance().getOrDefault(key);
   }

   /** Without the marks, for the narrator. */
   static String spoken(String text) {
      return text.replace("*", "").replace("\n---\n", "\n").replace("\n---", "");
   }

   /** Each source line as styled text; the marks stay open to the end of their paragraph. {@code other}: the ink of another hand. */
   static List<Component> parse(String text, int ink, int other, boolean plain) {
      List<Component> lines = new ArrayList<>();
      boolean bold = false, slant = false;
      for (String source : text.split("\n", -1)) {
         if (source.isEmpty()) {
            bold = slant = false;
         }
         MutableComponent line = Component.empty();
         StringBuilder run = new StringBuilder();
         for (int i = 0; i <= source.length(); i++) {
            boolean end = i == source.length();
            if (end || source.charAt(i) == '*') {
               if (!run.isEmpty()) {
                  line.append(Component.literal(run.toString()).withStyle(Style.EMPTY.withColor(slant ? other : ink).withBold(bold).withItalic(slant && !plain)));
                  run.setLength(0);
               }
               if (!end && i + 1 < source.length() && source.charAt(i + 1) == '*') {
                  bold = !bold;
                  i++;
               } else if (!end) {
                  slant = !slant;
               }
            } else {
               run.append(source.charAt(i));
            }
         }
         lines.add(line);
      }
      return lines;
   }

   /** Breaks a text into pages of {@code tall} pixels; the first page has {@code first}. A paragraph's gap is never at the top of a page. */
   static List<List<Line>> pages(Font font, String text, int wide, int first, int tall, int row, int ink, int other, boolean plain) {
      List<List<Line>> pages = new ArrayList<>();
      for (String part : text.split("\n---\n")) {
         List<Line> page = new ArrayList<>();
         int left = pages.isEmpty() ? first : tall;
         for (Component source : parse(part.strip(), ink, other, plain)) {
            if (source.getString().isEmpty()) {
               if (!page.isEmpty()) {
                  page.add(new Line(FormattedCharSequence.EMPTY, true));
                  left -= row / 2;
               }
               continue;
            }
            for (FormattedCharSequence line : font.split(source, wide)) {
               if (left < row) {
                  close(pages, page);
                  page = new ArrayList<>();
                  left = tall;
               }
               page.add(new Line(line, false));
               left -= row;
            }
         }
         close(pages, page);
      }
      return pages;
   }

   private static void close(List<List<Line>> pages, List<Line> page) {
      while (!page.isEmpty() && page.getLast().gap()) {
         page.removeLast();
      }
      if (!page.isEmpty()) {
         pages.add(page);
      }
   }

   static int height(List<Line> page, int row) {
      int h = 0;
      for (Line line : page) {
         h += line.gap() ? row / 2 : row;
      }
      return h;
   }
}
