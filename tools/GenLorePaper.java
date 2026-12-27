import java.awt.image.BufferedImage;
import java.io.File;
import java.util.Random;
import javax.imageio.ImageIO;

/**
 * Draws what the story is read on (docs/story/BUILDING.md): a sheet of old paper, a card for a thing found, a stone slab for what is cut or
 * chalked, a plain sheet for easy reading, and the porter's envelope with its strip of paper. Pixel art at the game's own size; nothing is
 * copied. Run from the repo root: java tools/GenLorePaper.java
 */
public class GenLorePaper {
   static final int W = 208, H = 216;
   static final File OUT = new File("src/main/resources/assets/solo_leveling/textures/gui/lore");

   public static void main(String[] args) throws Exception {
      OUT.mkdirs();
      write("paper", paper(7L, 0xE9DDBE, 0xC9B287, 0x8A6A3E, 1.0));
      write("card", paper(21L, 0xDCCBA2, 0xB9995F, 0x6E4E2A, 1.25));
      write("plain", plain());
      write("stone", stone(5L));
      write("envelope", envelope());
      write("strip", strip());
   }

   static void write(String name, BufferedImage img) throws Exception {
      ImageIO.write(img, "png", new File(OUT, name + ".png"));
      System.out.println(name + " " + img.getWidth() + " x " + img.getHeight());
   }

   // ---------------------------------------------------------------- noise and colour

   /** Smooth noise in 0..1, one value for each `cell` pixels. */
   static double[][] noise(long seed, int w, int h, double cell) {
      Random random = new Random(seed);
      int gw = (int)(w / cell) + 3, gh = (int)(h / cell) + 3;
      double[][] grid = new double[gh][gw];
      for (double[] row : grid) {
         for (int i = 0; i < gw; i++) {
            row[i] = random.nextDouble();
         }
      }
      double[][] out = new double[h][w];
      for (int y = 0; y < h; y++) {
         for (int x = 0; x < w; x++) {
            double fx = x / cell, fy = y / cell;
            int ix = (int)fx, iy = (int)fy;
            double tx = ease(fx - ix), ty = ease(fy - iy);
            out[y][x] = mix(mix(grid[iy][ix], grid[iy][ix + 1], tx), mix(grid[iy + 1][ix], grid[iy + 1][ix + 1], tx), ty);
         }
      }
      return out;
   }

   static double ease(double t) {
      return t * t * (3 - 2 * t);
   }

   static double mix(double a, double b, double t) {
      return a + (b - a) * t;
   }

   static int blend(int a, int b, double t) {
      t = Math.clamp(t, 0.0, 1.0);
      int r = (int)Math.round(mix(a >> 16 & 255, b >> 16 & 255, t)), g = (int)Math.round(mix(a >> 8 & 255, b >> 8 & 255, t)), u = (int)Math.round(mix(a & 255, b & 255, t));
      return r << 16 | g << 8 | u;
   }

   static int light(int c, double by) {
      return by >= 0 ? blend(c, 0xFFFFFF, by) : blend(c, 0x000000, -by);
   }

   /** Few steps of tone, as pixel art has them, with the border between two steps broken up. */
   static double steps(double v, int n, int x, int y) {
      double dither = ((x + y) % 2 == 0 ? 0.18 : -0.18) / n;
      return Math.round((v + dither) * n) / (double)n;
   }

   // ---------------------------------------------------------------- the sheets

   static BufferedImage paper(long seed, int base, int shade, int edge, double worn) {
      BufferedImage img = new BufferedImage(W, H, BufferedImage.TYPE_INT_ARGB);
      double[][] broad = noise(seed, W, H, 46), mid = noise(seed + 1, W, H, 13), fine = noise(seed + 2, W, H, 2.2), rim = noise(seed + 3, W, H, 7), rim2 = noise(seed + 4, W, H, 2.6);
      Random random = new Random(seed + 9);
      for (int y = 0; y < H; y++) {
         for (int x = 0; x < W; x++) {
            // how far inside a torn edge this is
            double in = Math.min(Math.min(x, W - 1 - x), Math.min(y, H - 1 - y)) - worn * (rim[y][x] * 3.4 + rim2[y][x] * 1.8);
            if (in < 0) {
               continue;
            }
            double tone = broad[y][x] * 0.5 + mid[y][x] * 0.32 + fine[y][x] * 0.18;
            int c = blend(base, shade, steps(Math.clamp((tone - 0.34) * 1.15, 0.0, 1.0), 7, x, y) * 0.62);
            double old = Math.exp(-in / 9.0) * (0.55 + 0.6 * mid[y][x]);
            c = blend(c, edge, steps(old, 8, x, y) * 0.62);
            // the fold across the middle and the one down it
            int fy = Math.abs(y - H / 2), fx = Math.abs(x - W / 2);
            if (fy == 0 || fx == 0) {
               c = light(c, -0.055);
            } else if (y == H / 2 + 1 || x == W / 2 + 1) {
               c = light(c, 0.10);
            }
            if (in < 1.0) {
               c = blend(c, edge, 0.75);
            } else if (in < 2.0) {
               c = blend(c, edge, 0.35);
            }
            img.setRGB(x, y, 0xFF000000 | c);
         }
      }
      // fibres and foxing
      for (int i = 0; i < 150; i++) {
         int x = 8 + random.nextInt(W - 16), y = 8 + random.nextInt(H - 16), len = 2 + random.nextInt(4);
         boolean dark = random.nextInt(3) > 0;
         for (int k = 0; k < len; k++) {
            touch(img, x + k, y + (k * (i % 3 - 1)) / 3, dark ? -0.05 : 0.09);
         }
      }
      for (int i = 0; i < 16; i++) {
         int x = 8 + random.nextInt(W - 16), y = 8 + random.nextInt(H - 16), r = 1 + random.nextInt(3);
         for (int dy = -r; dy <= r; dy++) {
            for (int dx = -r; dx <= r; dx++) {
               if (dx * dx + dy * dy <= r * r) {
                  tint(img, x + dx, y + dy, edge, 0.10 + 0.08 * random.nextDouble());
               }
            }
         }
      }
      return img;
   }

   static BufferedImage plain() {
      BufferedImage img = new BufferedImage(W, H, BufferedImage.TYPE_INT_ARGB);
      for (int y = 0; y < H; y++) {
         for (int x = 0; x < W; x++) {
            int in = Math.min(Math.min(x, W - 1 - x), Math.min(y, H - 1 - y));
            boolean corner = Math.min(x, W - 1 - x) + Math.min(y, H - 1 - y) < 2;
            if (!corner) {
               img.setRGB(x, y, 0xFF000000 | (in == 0 ? 0xB9B2A2 : in == 1 ? 0xDAD4C6 : 0xF4F0E6));
            }
         }
      }
      return img;
   }

   static BufferedImage stone(long seed) {
      BufferedImage img = new BufferedImage(W, H, BufferedImage.TYPE_INT_ARGB);
      double[][] broad = noise(seed, W, H, 34), mid = noise(seed + 1, W, H, 9), fine = noise(seed + 2, W, H, 1.6), rim = noise(seed + 3, W, H, 8), chip = noise(seed + 4, W, H, 3);
      Random random = new Random(seed + 9);
      double[][] height = new double[H][W];
      for (int y = 0; y < H; y++) {
         for (int x = 0; x < W; x++) {
            double in = Math.min(Math.min(x, W - 1 - x), Math.min(y, H - 1 - y)) - rim[y][x] * 2.6 - (chip[y][x] > 0.72 ? 2.5 : 0);
            height[y][x] = in < 0 ? -1 : Math.min(in, 6) + mid[y][x] * 1.1 + fine[y][x] * 0.7;
         }
      }
      // two hairline cracks
      for (int c = 0; c < 2; c++) {
         double x = c == 0 ? W - 26 : 18, y = c == 0 ? 0 : H - 1, a = c == 0 ? 1.9 : -1.2;
         for (int i = 0; i < 58; i++) {
            a += (random.nextDouble() - 0.5) * 0.7;
            x += Math.cos(a);
            y += Math.sin(a);
            if (x > 1 && y > 1 && x < W - 2 && y < H - 2) {
               height[(int)y][(int)x] -= 1.7;
            }
         }
      }
      for (int y = 0; y < H; y++) {
         for (int x = 0; x < W; x++) {
            if (height[y][x] < 0) {
               continue;
            }
            double left = x > 0 ? height[y][x - 1] : 0, up = y > 0 ? height[y - 1][x] : 0;
            double lit = Math.clamp((height[y][x] - Math.max(0, left)) * 0.09 + (height[y][x] - Math.max(0, up)) * 0.11, -0.26, 0.26);
            int c = blend(0x6B7078, 0x8E9298, steps(broad[y][x] * 0.65 + mid[y][x] * 0.35, 7, x, y));
            c = light(c, lit);
            // the light falls from above on the left: the far edges lie in shadow
            int far = Math.min(W - 1 - x, H - 1 - y);
            if (far < 6) {
               c = light(c, -0.05 * (6 - far));
            }
            if (fine[y][x] > 0.86) {
               c = light(c, 0.12);
            }
            img.setRGB(x, y, 0xFF000000 | c);
         }
      }
      return img;
   }

   // ---------------------------------------------------------------- the porter's envelope

   static BufferedImage envelope() {
      int w = 104, h = 64;
      BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
      double[][] n = noise(3L, w, h, 11), f = noise(4L, w, h, 2);
      for (int y = 0; y < h; y++) {
         for (int x = 0; x < w; x++) {
            int in = Math.min(Math.min(x, w - 1 - x), Math.min(y, h - 1 - y));
            if (Math.min(x, w - 1 - x) + Math.min(y, h - 1 - y) < 1) {
               continue;
            }
            int c = blend(0xE4D5B0, 0xCDB585, steps(n[y][x] * 0.7 + f[y][x] * 0.3, 6, x, y));
            // the flap: a flat triangle from the upper corners to the middle
            double flap = (w / 2.0 - Math.abs(x + 0.5 - w / 2.0)) * 0.66;
            if (y < flap) {
               c = light(c, 0.10);
            }
            if (Math.abs(y - flap) < 0.8 && y < 36) {
               c = blend(c, 0x7A5C34, 0.55);
            } else if (y - flap >= 0.8 && y - flap < 3.2 && y < 38) {
               c = light(c, -0.13);
            }
            // the two lower folds
            double low = h - 1 - (w / 2.0 - Math.abs(x + 0.5 - w / 2.0)) * 0.55;
            if (Math.abs(y - low) < 0.6 && y > 36) {
               c = blend(c, 0x7A5C34, 0.28);
            }
            c = in == 0 ? blend(c, 0x6E4E2A, 0.8) : in == 1 ? light(c, 0.15) : c;
            img.setRGB(x, y, 0xFF000000 | c);
         }
      }
      // the seal: dark red wax with a small bell in it
      int cx = w / 2, cy = 35;
      for (int y = -10; y <= 10; y++) {
         for (int x = -10; x <= 10; x++) {
            double a = Math.atan2(y, x), r = Math.hypot(x, y), edge = 8.6 + 0.9 * Math.sin(a * 5 + 1) + 0.5 * Math.sin(a * 9);
            if (r <= edge) {
               int c = 0x8E1F22;
               double lit = -(x + y) / 22.0;
               c = light(c, r > edge - 1.4 ? lit * 0.9 - 0.12 : r > 6 && r < 7 ? -lit * 0.5 - 0.14 : lit * 0.35);
               img.setRGB(cx + x, cy + y, 0xFF000000 | c);
            }
         }
      }
      String[] bell = {"...#...", "..###..", "..###..", ".#####.", ".#####.", "#######", "...#..."};
      for (int y = 0; y < 7; y++) {
         for (int x = 0; x < 7; x++) {
            if (bell[y].charAt(x) == '#') {
               img.setRGB(cx - 3 + x, cy - 3 + y, 0xFFD98A72);
            }
         }
      }
      return img;
   }

   /** The strip of paper an answer or a hint is written on; drawn in three parts, so it can be any height. */
   static BufferedImage strip() {
      int w = 176, h = 96;
      BufferedImage sheet = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
      double[][] broad = noise(31L, w, h, 30), mid = noise(32L, w, h, 8), rim = noise(33L, w, h, 5);
      for (int y = 0; y < h; y++) {
         for (int x = 0; x < w; x++) {
            double in = Math.min(Math.min(x, w - 1 - x), Math.min(y, h - 1 - y)) - rim[y][x] * 2.2;
            if (in < 0) {
               continue;
            }
            int c = blend(0xEBE0C4, 0xD2BE95, steps(broad[y][x] * 0.6 + mid[y][x] * 0.4, 6, x, y) * 0.8);
            c = blend(c, 0x8A6A3E, in < 1 ? 0.6 : 0.4 * Math.exp(-in / 4));
            sheet.setRGB(x, y, 0xFF000000 | c);
         }
      }
      return sheet;
   }

   static void touch(BufferedImage img, int x, int y, double by) {
      if (x >= 0 && y >= 0 && x < W && y < H && img.getRGB(x, y) >>> 24 != 0) {
         img.setRGB(x, y, 0xFF000000 | light(img.getRGB(x, y) & 0xFFFFFF, by));
      }
   }

   static void tint(BufferedImage img, int x, int y, int to, double by) {
      if (x >= 0 && y >= 0 && x < W && y < H && img.getRGB(x, y) >>> 24 != 0) {
         img.setRGB(x, y, 0xFF000000 | blend(img.getRGB(x, y) & 0xFFFFFF, to, by));
      }
   }
}
