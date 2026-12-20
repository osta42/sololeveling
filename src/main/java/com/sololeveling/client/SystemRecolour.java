package com.sololeveling.client;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.resources.ResourceLocation;

/**
 * Containers in the System's colours (owner, 2026-12-20): as a GUI texture loads, the exact greys of Minecraft's
 * container art (panel, bevels, slots) become the System's navy and blue. Any mod that copies vanilla's grey style
 * follows; art in other colours is left alone. A texture is changed only when vanilla's greys make up at least
 * {@link #PANEL_SHARE} of its solid pixels, so an icon that merely has some white in it stays as drawn.
 */
public final class SystemRecolour {
   static final int PANEL_SHARE = 30;
   /** How many textures and sprites were recoloured since the game started (read by the client self-test). */
   public static volatile int recoloured;
   /** Vanilla grey (RGB) and the System colour (RGB) it becomes. */
   private static final int[][] MAP = {
      {0xC6C6C6, 0x0D1A2E}, // panel
      {0xFFFFFF, 0x3A86BE}, // lit bevel, slot's lit edge
      {0x555555, 0x1C4468}, // shaded bevel
      {0x8B8B8B, 0x060E1C}, // slot well
      {0x373737, 0x02060C}, // slot's shaded edge
      {0x000000, 0x02060C}, // outline
      {0x919191, 0x3A86BE}, // lit edge under an inner view (advancement window)
      {0x212121, 0x02060C}, // shaded edge over an inner view
   };

   private SystemRecolour() {
   }

   /** GUI textures drawn whole (not atlas sprites), from any mod, except ours, titles and books. */
   public static boolean wantsTexture(ResourceLocation id) {
      String path = id.getPath();
      return path.startsWith("textures/gui/") && !path.startsWith("textures/gui/sprites/") && !path.startsWith("textures/gui/title/")
         && !path.contains("book") && !id.getNamespace().equals("solo_leveling");
   }

   /**
    * Mod screens drawn in light greys of their own (owner's quiz, 2026-12-20): flat panels and buttons, recoloured by
    * role against the texture's own panel grey (see {@link #recolourFlat}).
    */
   private static final java.util.Map<String, Integer> FLAT = java.util.Map.of(
      // texture (or folder) -> its panel grey where slots outnumber the panel; -1 takes the commonest grey
      "quark:textures/gui/crate.png", 0xE4, "quark:textures/gui/container/feeding_trough.png", 0xE4,
      "supplementaries:textures/gui/pulley_block_gui.png", 0xE4,
      "inventoryprofilesnext:textures/gui/gui_buttons.png", -1, "inventoryprofilesnext:textures/gui/gui_buttons_new.png", -1,
      "curios:textures/gui/curios/", -1);
   /** Mod screen art drawn as grey stone or wood: tinted blue so its texture stays (see {@link #recolourTint}). */
   private static final java.util.List<String> TINT = java.util.List.of(
      "sophisticatedstorage:textures/gui/limited_barrels.png", "sophisticatedstorage:textures/gui/decoration_table_elements.png",
      "alexscaves:textures/gui/spelunkery_table_tablet.png");

   /** Recolours a whole GUI texture by the way its screen is drawn: named mod art first, else vanilla's exact greys. */
   public static boolean recolour(ResourceLocation id, NativeImage img) {
      String key = id.toString();
      if (img != null && img.format() == NativeImage.Format.RGBA) {
         var flat = FLAT.entrySet().stream().filter(e -> key.startsWith(e.getKey())).findFirst();
         if (flat.isPresent()) {
            recolourFlat(img, flat.get().getValue());
            recoloured++;
            return true;
         }
         if (TINT.stream().anyMatch(key::startsWith)) {
            recolourTint(img);
            recoloured++;
            return true;
         }
      }
      return recolour(img);
   }

   /**
    * The most common solid grey is the panel; lighter greys are lit edges and marks, darker ones slot wells, shaded edges
    * or outlines. A lavender hover (Inventory Profiles Next) goes the same way into brighter blues. Other colours (a
    * green tick, a red cross) are left as drawn. {@code panelGrey} is the panel's grey, or -1 to take the commonest.
    */
   static void recolourFlat(NativeImage img, int panelGrey) {
      int[] count = new int[256];
      int[] hoverCount = new int[256];
      for (int y = 0; y < img.getHeight(); y++) {
         for (int x = 0; x < img.getWidth(); x++) {
            int abgr = img.getPixelRGBA(x, y);
            if ((abgr >>> 24) < 200) {
               continue;
            }
            int g = grey(abgr);
            int l = lavender(abgr);
            if (g >= 0) {
               count[g]++;
            } else if (l >= 0) {
               hoverCount[l]++;
            }
         }
      }
      int panel = panelGrey < 0 ? commonest(count) : panelGrey;
      int hover = commonest(hoverCount);
      for (int y = 0; y < img.getHeight(); y++) {
         for (int x = 0; x < img.getWidth(); x++) {
            int abgr = img.getPixelRGBA(x, y);
            int g = grey(abgr);
            int l = lavender(abgr);
            if ((abgr >>> 24) == 0 || g < 0 && l < 0) {
               continue;
            }
            if (g < 0) {
               int to = Math.abs(l - hover) <= 6 ? 0x16406A : l > hover ? 0x4FD8FF : l >= 0x45 ? 0x0F2440 : 0x02060C;
               img.setPixelRGBA(x, y, abgr & 0xFF000000 | abgr(to));
               continue;
            }
            int to = Math.abs(g - panel) <= 6 ? 0x0D1A2E : g > panel ? 0x3A86BE : g >= 0x70 ? 0x060E1C : g >= 0x45 ? 0x1C4468 : 0x02060C;
            img.setPixelRGBA(x, y, abgr & 0xFF000000 | abgr(to));
         }
      }
   }

   /** Every grey along a ramp from the System's near-black to a mid blue, keeping the texture's light and shade. */
   static void recolourTint(NativeImage img) {
      for (int y = 0; y < img.getHeight(); y++) {
         for (int x = 0; x < img.getWidth(); x++) {
            int abgr = img.getPixelRGBA(x, y);
            int g = grey(abgr);
            if ((abgr >>> 24) == 0 || g < 0) {
               continue;
            }
            int r = 0x05 + (0x3E - 0x05) * g / 255;
            int gr = 0x0C + (0x7C - 0x0C) * g / 255;
            int b = 0x18 + (0xB4 - 0x18) * g / 255;
            img.setPixelRGBA(x, y, abgr & 0xFF000000 | abgr(r << 16 | gr << 8 | b));
         }
      }
   }

   /** The grey level of an ABGR pixel whose channels are within 6 of each other, or -1. */
   private static int grey(int abgr) {
      int r = abgr & 0xFF;
      int g = abgr >> 8 & 0xFF;
      int b = abgr >> 16 & 0xFF;
      return Math.abs(r - g) <= 6 && Math.abs(g - b) <= 6 ? g : -1;
   }

   private static int commonest(int[] count) {
      int best = 0;
      for (int g = 1; g < count.length; g++) {
         if (count[g] > count[best]) {
            best = g;
         }
      }
      return best;
   }

   /** The brightness of a lavender ABGR pixel (blue well above red and green, which sit close), or -1. */
   private static int lavender(int abgr) {
      int r = abgr & 0xFF;
      int g = abgr >> 8 & 0xFF;
      int b = abgr >> 16 & 0xFF;
      return b - r >= 40 && b - g >= 30 && Math.abs(r - g) <= 16 ? (r + g + b) / 3 : -1;
   }

   /** RGB to the low three bytes of ABGR. */
   private static int abgr(int rgb) {
      return (rgb & 0xFF) << 16 | rgb & 0xFF00 | rgb >> 16 & 0xFF;
   }

   /** Sprites on the GUI atlas that belong to containers: creative tabs, effect boxes, the creative scroller. */
   public static boolean wantsSprite(ResourceLocation id) {
      return id.getPath().startsWith("container/");
   }

   /** Recolours {@code img} in place if it is container art; returns whether it did. */
   public static boolean recolour(NativeImage img) {
      if (img == null || img.format() != NativeImage.Format.RGBA) {
         return false;
      }
      int w = img.getWidth();
      int h = img.getHeight();
      long solid = 0;
      long grey = 0;
      for (int y = 0; y < h; y++) {
         for (int x = 0; x < w; x++) {
            int abgr = img.getPixelRGBA(x, y);
            if ((abgr >>> 24) >= 200) {
               solid++;
               if (target(abgr & 0xFFFFFF) >= 0) {
                  grey++;
               }
            }
         }
      }
      if (solid == 0 || grey * 100 < solid * PANEL_SHARE) {
         return false;
      }
      for (int y = 0; y < h; y++) {
         for (int x = 0; x < w; x++) {
            int abgr = img.getPixelRGBA(x, y);
            if ((abgr >>> 24) == 0) {
               continue;
            }
            int to = target(abgr & 0xFFFFFF);
            if (to >= 0) {
               // RGB to the image's ABGR order
               img.setPixelRGBA(x, y, abgr & 0xFF000000 | (to & 0xFF) << 16 | to & 0xFF00 | to >> 16 & 0xFF);
            }
         }
      }
      recoloured++;
      return true;
   }

   /** The System colour (RGB) for a vanilla grey within 2 of one of the map's greys, or -1. Greys read the same in ABGR. */
   private static int target(int bgr) {
      int r = bgr & 0xFF;
      int g = bgr >> 8 & 0xFF;
      int b = bgr >> 16 & 0xFF;
      if (Math.abs(r - g) > 2 || Math.abs(g - b) > 2) {
         return -1;
      }
      for (int[] m : MAP) {
         if (Math.abs((m[0] & 0xFF) - g) <= 2) {
            return m[1];
         }
      }
      return -1;
   }

   /** Container screens print their titles in dark grey made for grey panels; on the System's navy they print light. */
   public static boolean inContainer;

   public static int labelColour(int argb) {
      int rgb = argb & 0xFFFFFF;
      if (rgb == 0x80FF20) {
         // the XP level number (and the enchanting table's and anvil's costs, drawn in the same green) print System cyan
         return argb & 0xFF000000 | 0x4FD8FF;
      }
      if (inContainer && (rgb == 0x404040 || rgb == 0x3F3F3F || rgb == 0x373737)) {
         return argb & 0xFF000000 | 0xB8D2EA;
      }
      return argb;
   }
}
