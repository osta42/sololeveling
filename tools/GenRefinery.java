import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

/**
 * Draws the System Refinery's textures (owner's quiz, 2026-12-21; docs/GEAR.md). Run from the repo root:
 * java tools/GenRefinery.java [preview.png]
 * A pedestal of dark System stone: blue-black slabs with a faint grain and bevelled edges, cyan rune inlays cut into
 * them, and on top a glowing rune pool (a circle and four glyph ticks) in a stone rim. Drawn pixel by pixel in the
 * System's palette; no texture is copied.
 */
public class GenRefinery {
   // stone: lightest to darkest
   static final int S0 = 0xFF3A4A66, S1 = 0xFF2C3A54, S2 = 0xFF222E45, S3 = 0xFF1A2438, S4 = 0xFF121A2A, S5 = 0xFF0B111D;
   // rune light: core to edge
   static final int R0 = 0xFFE6FBFF, R1 = 0xFF8FEFFF, R2 = 0xFF4FD8FF, R3 = 0xFF2B8FC0, R4 = 0xFF1C5A80;

   static final String DIR = "src/main/resources/assets/solo_leveling/textures/block/";

   public static void main(String[] args) throws Exception {
      BufferedImage side = side(), column = column(), top = top(), bottom = bottom();
      new File(DIR).mkdirs();
      ImageIO.write(side, "png", new File(DIR + "refinery_side.png"));
      ImageIO.write(column, "png", new File(DIR + "refinery_column.png"));
      ImageIO.write(top, "png", new File(DIR + "refinery_top.png"));
      ImageIO.write(bottom, "png", new File(DIR + "refinery_bottom.png"));
      if (args.length > 0) {
         BufferedImage[] all = {side, column, top, bottom};
         BufferedImage big = new BufferedImage(4 * 16 * 12 + 5 * 8, 16 * 12 + 16, BufferedImage.TYPE_INT_ARGB);
         for (int y = 0; y < big.getHeight(); y++) {
            for (int x = 0; x < big.getWidth(); x++) {
               big.setRGB(x, y, 0xFF070B14);
            }
         }
         for (int i = 0; i < all.length; i++) {
            for (int y = 0; y < 16 * 12; y++) {
               for (int x = 0; x < 16 * 12; x++) {
                  big.setRGB(8 + i * (16 * 12 + 8) + x, 8 + y, all[i].getRGB(x / 12, y / 12));
               }
            }
         }
         ImageIO.write(big, "png", new File(args[0]));
      }
   }

   /** A small stable noise so the grain is the same every run. */
   static int noise(int x, int y, int seed) {
      int h = x * 374761393 + y * 668265263 + seed * 982451653;
      h = (h ^ (h >>> 13)) * 1274126177;
      return (h ^ (h >>> 16)) & 0xFF;
   }

   static BufferedImage blank() {
      return new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
   }

   /** Stone grain: mostly S2 and S3 with a few S1 flecks and S4 pits. */
   static int grain(int x, int y, int seed) {
      int n = noise(x, y, seed);
      return n < 22 ? S1 : n < 120 ? S2 : n < 232 ? S3 : S4;
   }

   /** The side of the base and basin: two courses of slabs, the top course carrying a cyan rune band. */
   static BufferedImage side() {
      BufferedImage img = blank();
      for (int y = 0; y < 16; y++) {
         for (int x = 0; x < 16; x++) {
            img.setRGB(x, y, grain(x, y, 1));
         }
      }
      // course joints: a dark line with a lit lip above it (light from the top)
      for (int x = 0; x < 16; x++) {
         img.setRGB(x, 0, S1);
         img.setRGB(x, 7, S5);
         img.setRGB(x, 8, S1);
         img.setRGB(x, 15, S5);
      }
      // vertical joints, staggered between courses
      for (int y = 1; y < 7; y++) {
         img.setRGB(5, y, S5);
         img.setRGB(6, y, S4);
      }
      for (int y = 9; y < 15; y++) {
         img.setRGB(11, y, S5);
         img.setRGB(12, y, S4);
      }
      // rune band in the lower course: a cut channel with a glowing line and glyph notches
      for (int x = 1; x < 15; x++) {
         img.setRGB(x, 11, S5);
         img.setRGB(x, 12, x % 4 == 2 ? R2 : R3);
         img.setRGB(x, 13, S4);
      }
      int[] glyphs = {2, 7, 13};
      for (int gx : glyphs) {
         img.setRGB(gx, 10, R3);
         img.setRGB(gx, 12, R1);
         img.setRGB(gx, 14, R4);
      }
      // bevel shading: left edge a touch lighter, right edge darker
      for (int y = 1; y < 15; y++) {
         if (y != 7 && y != 8) {
            img.setRGB(0, y, shade(img.getRGB(0, y), 1));
            img.setRGB(15, y, shade(img.getRGB(15, y), -1));
         }
      }
      return img;
   }

   /** The column: a single dark shaft with a vertical glyph seam that glows brighter toward the pool above. */
   static BufferedImage column() {
      BufferedImage img = blank();
      for (int y = 0; y < 16; y++) {
         for (int x = 0; x < 16; x++) {
            int c = grain(x, y, 2);
            img.setRGB(x, y, x < 2 ? shade(c, 1) : x > 13 ? shade(c, -1) : c);
         }
      }
      for (int y = 0; y < 16; y++) {
         img.setRGB(7, y, S5);
         img.setRGB(9, y, S5);
         int glow = y < 4 ? R1 : y < 9 ? R2 : y < 13 ? R3 : R4;
         img.setRGB(8, y, glow);
      }
      // glyph ticks off the seam
      int[][] ticks = {{3, 6}, {6, 10}, {10, 6}, {13, 10}};
      for (int[] t : ticks) {
         img.setRGB(t[1], t[0], R3);
         img.setRGB(t[1] + (t[1] < 8 ? 1 : -1), t[0], R4);
      }
      // a band where the shaft meets basin and base
      for (int x = 0; x < 16; x++) {
         img.setRGB(x, 0, S1);
         img.setRGB(x, 15, S5);
      }
      return img;
   }

   /** The top: a bevelled stone rim and a sunken pool of rune light with a ring and four glyph ticks. */
   static BufferedImage top() {
      BufferedImage img = blank();
      for (int y = 0; y < 16; y++) {
         for (int x = 0; x < 16; x++) {
            int edge = Math.min(Math.min(x, y), Math.min(15 - x, 15 - y));
            int c;
            if (edge == 0) {
               c = x == 0 || y == 0 ? S1 : S4;
            } else if (edge == 1) {
               c = grain(x, y, 3);
            } else if (edge == 2) {
               c = S5;
            } else {
               double dx = x - 7.5, dy = y - 7.5, r = Math.sqrt(dx * dx + dy * dy);
               c = r < 1.2 ? R0 : r < 2.2 ? R2 : r < 3.5 ? (noise(x, y, 4) < 50 ? R3 : R4) : r < 4.6 ? R1 : (noise(x, y, 6) < 70 ? R3 : R4);
            }
            img.setRGB(x, y, c);
         }
      }
      // four glyph ticks pointing in, on the ring
      int[][] ticks = {{7, 3}, {8, 3}, {7, 12}, {8, 12}, {3, 7}, {3, 8}, {12, 7}, {12, 8}};
      for (int[] t : ticks) {
         img.setRGB(t[0], t[1], R0);
      }
      return img;
   }

   static BufferedImage bottom() {
      BufferedImage img = blank();
      for (int y = 0; y < 16; y++) {
         for (int x = 0; x < 16; x++) {
            img.setRGB(x, y, shade(grain(x, y, 5), -1));
         }
      }
      return img;
   }

   static final int[] RAMP = {S0, S1, S2, S3, S4, S5};

   /** One step lighter (1) or darker (-1) along the stone ramp; colours off the ramp are kept. */
   static int shade(int c, int step) {
      for (int i = 0; i < RAMP.length; i++) {
         if (RAMP[i] == c) {
            return RAMP[Math.max(0, Math.min(RAMP.length - 1, i - step))];
         }
      }
      return c;
   }
}
