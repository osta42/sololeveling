import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

/**
 * Draws the System's skin for JEI (owner, 2026-12-20): JEI's window, buttons, tabs, slots and scrollbar sprites, each at
 * its original size so JEI's own nine-slice settings still fit. Run from the repo root: java tools/GenJeiSkin.java
 * They go into the always-on client pack, resourcepacks/names/assets/jei/textures/gui/sprites. JEI's icons are kept.
 * Nine-slice middles are tiled, so fills are flat; any shading sits in the borders.
 */
public class GenJeiSkin {
   static final int OUTLINE = 0xFF02060C;
   static final int FILL = 0xFF0A1628;
   static final int CARD = 0xFF0F2038;
   static final int EDGE = 0xFF24486E;
   static final int FRAME = 0xFF2FA8E0;
   static final int CYAN = 0xFF4FD8FF;
   static final int BRIGHT = 0xFFC8F4FF;
   static final int WELL = 0xFF050D1A;
   static final File OUT = new File("src/main/resources/resourcepacks/names/assets/jei/textures/gui/sprites");

   public static void main(String[] args) throws Exception {
      OUT.mkdirs();
      for (String name : new String[] {"gui_background_v2", "recipe_preview_background_v2", "interactive_ingredient_tooltip_background",
         "ingredient_list_background_v2", "bookmark_list_background_v2"}) {
         write(name, window(64, 64));
      }
      write("single_recipe_background_v2", card(64, 64));
      write("button_enabled_v2", button(0xFF102A48, 0xFF2F6E9E, 0x18FFFFFF));
      write("button_highlight_v2", button(0xFF16406A, CYAN, 0x30FFFFFF));
      write("button_pressed_v2", button(0xFF081A30, 0xFF2F6E9E, 0));
      write("button_pressed_highlight_v2", button(0xFF0C2440, CYAN, 0));
      write("button_disabled_v2", button(0xFF0A1424, 0xFF1E3450, 0));
      write("search_background_v2", box(20, 20, WELL, 0xFF2F6E9E));
      write("completion_overlay_background", box(20, 20, 0xFF081426, FRAME));
      write("scrollbar_background_v2", box(14, 50, WELL, EDGE));
      write("scrollbar_marker_v2", marker());
      write("tab_selected", tab(true));
      write("tab_unselected", tab(false));
      write("catalyst_tab_v2", sideTab(true));
      write("recipe_options_tab_v2", sideTab(false));
      for (String name : new String[] {"slot", "recipe_catalyst_slot_background_v2", "ingredient_list_slot_background_v2", "bookmark_list_slot_background_v2"}) {
         write(name, slot(18, EDGE));
      }
      write("output_slot", slot(26, FRAME));
   }

   /** A System window: dark outline, cyan frame, flat fill, a glow under the top edge and lit corner brackets. */
   static BufferedImage window(int w, int h) {
      BufferedImage img = box(w, h, FILL, FRAME);
      for (int y = 2; y < 10; y++) {
         int a = 0x38 - (y - 2) * 7;
         for (int x = 2; x < w - 2; x++) {
            img.setRGB(x, y, blend(FILL, CYAN, a));
         }
      }
      bracket(img, 1, 1, 1, 1, 6);
      bracket(img, w - 2, 1, -1, 1, 6);
      bracket(img, 1, h - 2, 1, -1, 6);
      bracket(img, w - 2, h - 2, -1, -1, 6);
      return img;
   }

   /** A recipe's own card inside the window: a shade lighter, a quiet edge. */
   static BufferedImage card(int w, int h) {
      BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
      fill(img, 0, 0, w, h, EDGE);
      fill(img, 1, 1, w - 1, h - 1, CARD);
      return img;
   }

   static BufferedImage button(int fill, int edge, int shine) {
      BufferedImage img = box(20, 20, fill, edge);
      if (shine != 0) {
         for (int x = 2; x < 18; x++) {
            img.setRGB(x, 2, blend(fill, 0xFFFFFFFF, shine >>> 24));
         }
      }
      return img;
   }

   /** Outline, a one-pixel edge, and a fill. */
   static BufferedImage box(int w, int h, int fill, int edge) {
      BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
      fill(img, 0, 0, w, h, OUTLINE);
      fill(img, 1, 1, w - 1, h - 1, edge);
      fill(img, 2, 2, w - 2, h - 2, fill);
      return img;
   }

   static BufferedImage marker() {
      BufferedImage img = box(12, 15, 0xFF1F5E8A, CYAN);
      for (int y = 5; y <= 9; y += 2) {
         fill(img, 4, y, 8, y + 1, BRIGHT);
      }
      return img;
   }

   /** The recipe-type tabs over the window: the chosen one opens into the window below it. */
   static BufferedImage tab(boolean selected) {
      BufferedImage img = new BufferedImage(24, 24, BufferedImage.TYPE_INT_ARGB);
      if (selected) {
         fill(img, 0, 0, 24, 24, OUTLINE);
         fill(img, 1, 1, 23, 24, FRAME);
         fill(img, 2, 2, 22, 24, FILL);
         bracket(img, 1, 1, 1, 1, 5);
         bracket(img, 22, 1, -1, 1, 5);
      } else {
         fill(img, 0, 0, 24, 24, OUTLINE);
         fill(img, 1, 1, 23, 23, EDGE);
         fill(img, 2, 2, 22, 22, 0xFF071020);
      }
      return img;
   }

   /** The tabs on the window's side: the catalyst tab opens into the window on its right. */
   static BufferedImage sideTab(boolean openRight) {
      BufferedImage img = new BufferedImage(28, 28, BufferedImage.TYPE_INT_ARGB);
      fill(img, 0, 0, 28, 28, OUTLINE);
      fill(img, 1, 1, openRight ? 28 : 27, 27, FRAME);
      fill(img, 2, 2, openRight ? 28 : 26, 26, FILL);
      bracket(img, 1, 1, 1, 1, 5);
      bracket(img, 1, 26, 1, -1, 5);
      return img;
   }

   /** A sunken slot: darker above and left, lit below and right. */
   static BufferedImage slot(int size, int light) {
      BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
      fill(img, 0, 0, size, size, WELL);
      fill(img, 0, 0, size - 1, 1, OUTLINE);
      fill(img, 0, 0, 1, size - 1, OUTLINE);
      fill(img, 1, size - 1, size, size, light);
      fill(img, size - 1, 1, size, size, light);
      return img;
   }

   /** An L of {@code len} pixels from (x, y), along x by dx and along y by dy, lit at its tip. */
   static void bracket(BufferedImage img, int x, int y, int dx, int dy, int len) {
      for (int k = 0; k < len; k++) {
         img.setRGB(x + dx * k, y, k == 0 ? BRIGHT : CYAN);
         img.setRGB(x, y + dy * k, k == 0 ? BRIGHT : CYAN);
      }
   }

   static void fill(BufferedImage img, int x0, int y0, int x1, int y1, int argb) {
      for (int y = y0; y < y1; y++) {
         for (int x = x0; x < x1; x++) {
            img.setRGB(x, y, argb);
         }
      }
   }

   static int blend(int base, int over, int alpha) {
      int r = ((base >> 16 & 0xFF) * (255 - alpha) + (over >> 16 & 0xFF) * alpha) / 255;
      int g = ((base >> 8 & 0xFF) * (255 - alpha) + (over >> 8 & 0xFF) * alpha) / 255;
      int b = ((base & 0xFF) * (255 - alpha) + (over & 0xFF) * alpha) / 255;
      return 0xFF000000 | r << 16 | g << 8 | b;
   }

   static void write(String name, BufferedImage img) throws Exception {
      ImageIO.write(img, "png", new File(OUT, name + ".png"));
   }
}
