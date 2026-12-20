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
   };

   private SystemRecolour() {
   }

   /** GUI textures drawn whole (not atlas sprites), from any mod, except ours, titles and books. */
   public static boolean wantsTexture(ResourceLocation id) {
      String path = id.getPath();
      return path.startsWith("textures/gui/") && !path.startsWith("textures/gui/sprites/") && !path.startsWith("textures/gui/title/")
         && !path.contains("book") && !id.getNamespace().equals("solo_leveling");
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
