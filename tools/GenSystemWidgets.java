import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

/**
 * Draws the System's look for Minecraft's own menus (owner, 2026-12-20): buttons, sliders, text boxes, check boxes, tabs,
 * scroll bars, menu backgrounds and the lines under a menu's header. Each sprite keeps vanilla's size, so vanilla's own
 * nine-slice settings still fit. Everything is drawn here; nothing is copied from Minecraft.
 * Run from the repo root: java tools/GenSystemWidgets.java
 * They go into the always-on client pack, resourcepacks/names/assets/minecraft/textures/gui.
 */
public class GenSystemWidgets {
   static final int OUTLINE = 0xFF02060C;
   static final int EDGE = 0xFF2F6E9E;
   static final int QUIET = 0xFF24486E;
   static final int CYAN = 0xFF4FD8FF;
   static final int BRIGHT = 0xFFC8F4FF;
   static final int FILL = 0xFF0F2440;
   static final int LIT = 0xFF16406A;
   static final int WELL = 0xFF060E1C;
   static final File GUI = new File("src/main/resources/resourcepacks/names/assets/minecraft/textures/gui");
   static final File WIDGET = new File(GUI, "sprites/widget");

   public static void main(String[] args) throws Exception {
      WIDGET.mkdirs();
      write(WIDGET, "button", button(200, 20, FILL, EDGE, 0x1C, false));
      write(WIDGET, "button_highlighted", button(200, 20, LIT, CYAN, 0x30, true));
      write(WIDGET, "button_disabled", flat(200, 20, 0xFF080F1A, 0xFF1A2A40));
      write(WIDGET, "text_field", flat(200, 20, WELL, EDGE));
      write(WIDGET, "text_field_highlighted", flat(200, 20, WELL, CYAN));
      write(WIDGET, "slider", flat(200, 20, 0xFF081426, QUIET));
      write(WIDGET, "slider_highlighted", flat(200, 20, 0xFF081426, CYAN));
      write(WIDGET, "slider_handle", handle(0xFF1F5E8A, EDGE));
      write(WIDGET, "slider_handle_highlighted", handle(0xFF2A7AB0, BRIGHT));
      write(WIDGET, "scroller", flat(6, 32, 0xFF1F5E8A, CYAN));
      write(WIDGET, "scroller_background", flat(6, 32, WELL, QUIET));
      write(WIDGET, "checkbox", button(20, 20, FILL, EDGE, 0x1C, false));
      write(WIDGET, "checkbox_highlighted", button(20, 20, LIT, CYAN, 0x30, true));
      write(WIDGET, "checkbox_selected", check(button(20, 20, FILL, EDGE, 0x1C, false), CYAN));
      write(WIDGET, "checkbox_selected_highlighted", check(button(20, 20, LIT, CYAN, 0x30, true), BRIGHT));
      write(WIDGET, "locked_button", lock(button(20, 20, FILL, EDGE, 0x1C, false), true, 0xFF9FD8F5));
      write(WIDGET, "locked_button_highlighted", lock(button(20, 20, LIT, CYAN, 0x30, true), true, BRIGHT));
      write(WIDGET, "locked_button_disabled", lock(flat(20, 20, 0xFF080F1A, 0xFF1A2A40), true, 0xFF3A5470));
      write(WIDGET, "unlocked_button", lock(button(20, 20, FILL, EDGE, 0x1C, false), false, 0xFF9FD8F5));
      write(WIDGET, "unlocked_button_highlighted", lock(button(20, 20, LIT, CYAN, 0x30, true), false, BRIGHT));
      write(WIDGET, "unlocked_button_disabled", lock(flat(20, 20, 0xFF080F1A, 0xFF1A2A40), false, 0xFF3A5470));
      write(WIDGET, "cross_button", cross(button(14, 14, FILL, EDGE, 0x1C, false), 0xFF9FD8F5));
      write(WIDGET, "cross_button_highlighted", cross(button(14, 14, LIT, CYAN, 0x30, true), BRIGHT));
      write(WIDGET, "tab", tab(false, false));
      write(WIDGET, "tab_highlighted", tab(false, true));
      write(WIDGET, "tab_selected", tab(true, false));
      write(WIDGET, "tab_selected_highlighted", tab(true, true));
      // menu backgrounds: see-through System blue over the blurred world or panorama, on a faint 16-pixel grid
      write(GUI, "menu_background", grid(0x900A1222, 0x0E4FD8FF));
      write(GUI, "inworld_menu_background", grid(0x900A1222, 0x0E4FD8FF));
      write(GUI, "menu_list_background", grid(0xA8050B16, 0x0A4FD8FF));
      write(GUI, "inworld_menu_list_background", grid(0xA8050B16, 0x0A4FD8FF));
      write(GUI, "header_separator", separator(true));
      write(GUI, "inworld_header_separator", separator(true));
      write(GUI, "footer_separator", separator(false));
      write(GUI, "inworld_footer_separator", separator(false));
      // the HUD: hotbar, its selection, offhand box, XP and jump bars, effect boxes (hearts, hunger, armour and air stay vanilla)
      File hud = new File(GUI, "sprites/hud");
      hud.mkdirs();
      write(hud, "hotbar", hotbar());
      write(hud, "hotbar_selection", selection());
      write(hud, "hotbar_offhand_left", offhand(0));
      write(hud, "hotbar_offhand_right", offhand(7));
      write(hud, "experience_bar_background", barBack());
      write(hud, "jump_bar_background", barBack());
      write(hud, "experience_bar_progress", barFill(0xFF9FECFF, CYAN, 0xFF2F9FCC));
      write(hud, "jump_bar_progress", barFill(0xFFFFF0B0, 0xFFFFD866, 0xFFC89A30));
      write(hud, "jump_bar_cooldown", barFill(0xFF3A4C64, 0xFF2A3A50, 0xFF1C2838));
      write(hud, "effect_background", effectBox(EDGE));
      write(hud, "effect_background_ambient", effectBox(CYAN));
   }

   /** 182 x 22: nine slots on a 20-pixel pitch, each a see-through well (16 x 16 at 3 + 20i) in a quiet blue edge. */
   static BufferedImage hotbar() {
      BufferedImage img = new BufferedImage(182, 22, BufferedImage.TYPE_INT_ARGB);
      fill(img, 0, 0, 182, 22, OUTLINE);
      fill(img, 1, 1, 181, 21, 0xF00A1628);
      fill(img, 1, 1, 181, 2, EDGE);
      for (int i = 0; i < 9; i++) {
         well(img, 2 + 20 * i, 2);
      }
      return img;
   }

   /** One slot of the hotbar: an 18 x 18 quiet edge around a see-through 16 x 16 well. */
   static void well(BufferedImage img, int x, int y) {
      fill(img, x, y, x + 18, y + 18, QUIET);
      fill(img, x + 1, y + 1, x + 17, y + 17, 0x9A050C18);
   }

   /** 24 x 23 around the chosen slot: a cyan frame two pixels wide, lit corners, open in the middle. */
   static BufferedImage selection() {
      BufferedImage img = new BufferedImage(24, 23, BufferedImage.TYPE_INT_ARGB);
      fill(img, 0, 0, 24, 23, OUTLINE);
      fill(img, 1, 1, 23, 22, CYAN);
      fill(img, 3, 3, 21, 20, 0x804FD8FF);
      fill(img, 4, 4, 20, 19, 0);
      for (int[] c : new int[][] {{1, 1}, {22, 1}, {1, 21}, {22, 21}}) {
         img.setRGB(c[0], c[1], BRIGHT);
      }
      return img;
   }

   /** 29 x 24 with the offhand box (22 x 22) at {@code x}, one row down. */
   static BufferedImage offhand(int x) {
      BufferedImage img = new BufferedImage(29, 24, BufferedImage.TYPE_INT_ARGB);
      fill(img, x, 1, x + 22, 23, OUTLINE);
      fill(img, x + 1, 2, x + 21, 22, 0xF00A1628);
      fill(img, x + 1, 2, x + 21, 3, EDGE);
      well(img, x + 2, 3);
      return img;
   }

   /** 182 x 5: the empty bar, with a faint notch every 20 pixels. */
   static BufferedImage barBack() {
      BufferedImage img = new BufferedImage(182, 5, BufferedImage.TYPE_INT_ARGB);
      fill(img, 0, 0, 182, 5, OUTLINE);
      fill(img, 1, 1, 181, 4, 0xE0060E1C);
      for (int x = 20; x < 181; x += 20) {
         fill(img, x, 1, x + 1, 4, 0xFF1A3350);
      }
      return img;
   }

   /** 182 x 5: the filled bar, lit on top; drawn cut to the fill, so it has no end cap. */
   static BufferedImage barFill(int light, int mid, int dark) {
      BufferedImage img = new BufferedImage(182, 5, BufferedImage.TYPE_INT_ARGB);
      fill(img, 0, 0, 182, 5, OUTLINE);
      fill(img, 1, 1, 181, 2, light);
      fill(img, 1, 2, 181, 3, mid);
      fill(img, 1, 3, 181, 4, dark);
      return img;
   }

   /** 24 x 24 behind an effect icon in the top-right corner; beacon effects take a cyan edge. */
   static BufferedImage effectBox(int edge) {
      BufferedImage img = new BufferedImage(24, 24, BufferedImage.TYPE_INT_ARGB);
      fill(img, 0, 0, 24, 24, OUTLINE);
      fill(img, 1, 1, 23, 23, edge);
      fill(img, 2, 2, 22, 22, 0xE80A1628);
      img.setRGB(1, 1, BRIGHT);
      img.setRGB(22, 22, BRIGHT);
      return img;
   }

   /** Outline, a coloured edge, a shine under the top edge and a shade over the bottom one (border 3). */
   static BufferedImage button(int w, int h, int fill, int edge, int shine, boolean lit) {
      BufferedImage img = flat(w, h, fill, edge);
      for (int x = 2; x < w - 2; x++) {
         img.setRGB(x, 2, blend(fill, 0xFFFFFFFF, shine));
         img.setRGB(x, h - 3, blend(fill, 0xFF000000, 0x40));
      }
      if (lit) {
         for (int[] c : new int[][] {{1, 1}, {w - 2, 1}, {1, h - 2}, {w - 2, h - 2}}) {
            img.setRGB(c[0], c[1], BRIGHT);
         }
      }
      return img;
   }

   /** Outline, a one-pixel edge and a flat fill (border 1). */
   static BufferedImage flat(int w, int h, int fill, int edge) {
      BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
      fill(img, 0, 0, w, h, OUTLINE);
      fill(img, 1, 1, w - 1, h - 1, edge);
      fill(img, 2, 2, w - 2, h - 2, fill);
      if (w <= 8) {
         fill(img, 0, 0, w, h, edge);
         fill(img, 1, 1, w - 1, h - 1, fill);
      }
      return img;
   }

   /** The slider's handle: 8 x 20, borders 2 / 2 / 2 / 3, with three grip lines. */
   static BufferedImage handle(int fill, int edge) {
      BufferedImage img = new BufferedImage(8, 20, BufferedImage.TYPE_INT_ARGB);
      fill(img, 0, 0, 8, 20, OUTLINE);
      fill(img, 1, 1, 7, 19, edge);
      fill(img, 2, 2, 6, 17, fill);
      fill(img, 2, 17, 6, 18, blend(fill, 0xFF000000, 0x50));
      return img;
   }

   static BufferedImage check(BufferedImage img, int color) {
      int[][] path = {{5, 10}, {6, 11}, {7, 12}, {8, 13}, {9, 12}, {10, 11}, {11, 10}, {12, 9}, {13, 8}, {14, 7}, {15, 6}};
      for (int[] p : path) {
         img.setRGB(p[0], p[1], color);
         img.setRGB(p[0], p[1] - 1, color);
      }
      return img;
   }

   /** A padlock: body 8 x 6, shackle closed over it or swung open to the right. */
   static BufferedImage lock(BufferedImage img, boolean closed, int color) {
      int dark = blend(color, 0xFF000000, 0x70);
      fill(img, 6, 9, 14, 15, color);
      fill(img, 6, 14, 14, 15, dark);
      fill(img, 9, 11, 11, 13, OUTLINE);
      int sx = closed ? 7 : 11;
      fill(img, sx, 5, sx + 1, 9, color);
      fill(img, sx + 5, closed ? 5 : 4, sx + 6, closed ? 9 : 7, color);
      fill(img, sx + 1, 4, sx + 5, 5, color);
      return img;
   }

   static BufferedImage cross(BufferedImage img, int color) {
      for (int k = 0; k < 6; k++) {
         img.setRGB(4 + k, 4 + k, color);
         img.setRGB(9 - k, 4 + k, color);
      }
      return img;
   }

   /** A tab over a page (border 2 / 2 / 2 / 0): the chosen one opens into the page; the rest sit behind a line. */
   static BufferedImage tab(boolean selected, boolean hover) {
      BufferedImage img = new BufferedImage(130, 24, BufferedImage.TYPE_INT_ARGB);
      int edge = selected ? CYAN : hover ? EDGE : QUIET;
      int fill = selected ? (hover ? 0xFF123254 : 0xFF0C1E36) : hover ? 0xFF0C1C32 : 0xFF07101E;
      fill(img, 0, 0, 130, 24, OUTLINE);
      fill(img, 1, 1, 129, 24, edge);
      fill(img, 2, 2, 128, 24, fill);
      if (selected) {
         for (int x = 2; x < 128; x++) {
            img.setRGB(x, 2, blend(fill, CYAN, 0x40));
         }
         img.setRGB(1, 1, BRIGHT);
         img.setRGB(128, 1, BRIGHT);
      } else {
         fill(img, 0, 23, 130, 24, QUIET);
      }
      return img;
   }

   /** A 16 x 16 tile of see-through blue with a faint line on its top and left edges, so tiles make a grid. */
   static BufferedImage grid(int fill, int line) {
      BufferedImage img = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
      fill(img, 0, 0, 16, 16, fill);
      int lit = over(fill, line);
      fill(img, 0, 0, 16, 1, lit);
      fill(img, 0, 0, 1, 16, lit);
      return img;
   }

   /** 32 x 2: a cyan line with a dark one on the side away from the header or footer. */
   static BufferedImage separator(boolean header) {
      BufferedImage img = new BufferedImage(32, 2, BufferedImage.TYPE_INT_ARGB);
      fill(img, 0, header ? 0 : 1, 32, header ? 1 : 2, 0xB04FD8FF);
      fill(img, 0, header ? 1 : 0, 32, header ? 2 : 1, 0xBF02060C);
      return img;
   }

   static void fill(BufferedImage img, int x0, int y0, int x1, int y1, int argb) {
      for (int y = y0; y < y1; y++) {
         for (int x = x0; x < x1; x++) {
            img.setRGB(x, y, argb);
         }
      }
   }

   /** Opaque mix of two colours, {@code alpha} of the way to {@code over}. */
   static int blend(int base, int over, int alpha) {
      int r = ((base >> 16 & 0xFF) * (255 - alpha) + (over >> 16 & 0xFF) * alpha) / 255;
      int g = ((base >> 8 & 0xFF) * (255 - alpha) + (over >> 8 & 0xFF) * alpha) / 255;
      int b = ((base & 0xFF) * (255 - alpha) + (over & 0xFF) * alpha) / 255;
      return 0xFF000000 | r << 16 | g << 8 | b;
   }

   /** A see-through colour with a second see-through colour laid over it. */
   static int over(int base, int top) {
      int ta = top >>> 24;
      int ba = base >>> 24;
      int a = ta + ba * (255 - ta) / 255;
      int rgb = blend(base, top, ta * 255 / Math.max(1, a)) & 0xFFFFFF;
      return a << 24 | rgb;
   }

   static void write(File dir, String name, BufferedImage img) throws Exception {
      ImageIO.write(img, "png", new File(dir, name + ".png"));
   }
}
