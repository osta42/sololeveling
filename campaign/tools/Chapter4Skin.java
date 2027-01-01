import com.huntercampaign.client.Chapter4Parts;
import com.huntercampaign.client.TessParts;
import com.huntercampaign.people.Look;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Random;
import javax.imageio.ImageIO;

/** Paints chapter 4: the people of the yard (known bodies, other clothes, soot on them) and the walking slag with what glows in it. bash campaign/tools/chapter4-skin.sh */
public final class Chapter4Skin {
   private static final int K = 4;
   private static File out;

   public static void main(String[] args) throws Exception {
      out = new File(args[0]);
      out.mkdirs();
      people();
      slag("clinker", Chapter4Parts.CLINKER, 11);
      slag("slagback", Chapter4Parts.SLAGBACK, 23);
   }

   // ---------------------------------------------------------------- people

   private static void people() throws Exception {
      Map<String, String> bodies = new LinkedHashMap<>();
      bodies.put("sorter", "folk2");
      bodies.put("bellows", "folk7");
      bodies.put("rigger", "folk14");
      bodies.put("carter", "folk20");
      bodies.put("yardcook", "folk5");
      bodies.put("spoonman", "folk22");
      String[] of = {"folk13", "folk15", "folk9", "folk16", "folk1", "folk19", "folk3", "folk17", "folk11", "folk5", "folk12", "folk20", "folk18", "folk14"};
      for (int i = 0; i < of.length; i++) {
         bodies.put("hand" + (i + 1), of[i]);
      }
      int[] skins = {0xd9a882, 0x8a5a3c, 0xe2b697, 0x6b4630, 0xc08a62, 0xb5794f, 0xe6bd9f}, hairs = {0x2b211c, 0x6e4a2c, 0x9a7a4a, 0xb7b0a4, 0x7a3420, 0x3c2a1e, 0x1a1512}, cloths = {0xa4552f, 0x6a7a84, 0xb89a62, 0x54606a, 0x8a6a4a, 0x3f5f66, 0x9a4338, 0x7b7a52, 0xc4b18a, 0x5d4a5c},
         legs = {0x4a4640, 0x5c4a36, 0x3f444c, 0x66604c}, aprons = {0x6e4a30, 0x8a5f3a, 0x54402f, 0x7b6a52};
      int n = 0;
      for (Map.Entry<String, String> one : bodies.entrySet()) {
         Look l = Look.ALL.get(one.getValue());
         int[] kept = {l.skin, l.hair, l.eyes, l.shirt, l.over, l.legs, l.shoes, l.skirt, l.apron, l.shawl, l.scarf, l.hat, l.trim};
         boolean dust = l.dust, scar = l.scar, freckles = l.freckles;
         Random r = new Random(n * 7919L + 17);
         l.skin = skins[(n * 3 + 1) % skins.length];
         l.hair = l.age >= 3 ? 0xcfcabf : hairs[(n * 5 + 2) % hairs.length];
         l.shirt = cloths[(n * 3) % cloths.length];
         l.over = cloths[(n * 7 + 4) % cloths.length];
         l.legs = legs[n % legs.length];
         l.skirt = l.skirt == 0 ? 0 : cloths[(n * 3 + 5) % cloths.length];
         l.apron = l.apron == 0 ? 0 : aprons[n % aprons.length];
         l.shawl = l.shawl == 0 ? 0 : cloths[(n + 6) % cloths.length];
         l.scarf = l.scarf == 0 ? 0 : cloths[(n + 2) % cloths.length];
         l.hat = l.hat == 0 ? 0 : cloths[(n * 9 + 3) % cloths.length];
         l.freckles = r.nextInt(4) == 0;
         l.dust = false;
         BufferedImage img = FolkSkin.paint(l);
         soot(img, n);
         ImageIO.write(img, "png", new File(out, one.getKey() + ".png"));
         l.skin = kept[0];
         l.hair = kept[1];
         l.eyes = kept[2];
         l.shirt = kept[3];
         l.over = kept[4];
         l.legs = kept[5];
         l.shoes = kept[6];
         l.skirt = kept[7];
         l.apron = kept[8];
         l.shawl = kept[9];
         l.scarf = kept[10];
         l.hat = kept[11];
         l.trim = kept[12];
         l.dust = dust;
         l.scar = scar;
         l.freckles = freckles;
         n++;
      }
   }

   /** Smears and a few singed spots, the same on everybody who works at a furnace. */
   private static void soot(BufferedImage img, int seed) {
      for (int y = 0; y < img.getHeight(); y++) {
         for (int x = 0; x < img.getWidth(); x++) {
            int c = img.getRGB(x, y);
            if (c >>> 24 == 0) {
               continue;
            }
            double s = soft(x, y, 11, seed + 300) * 0.65 + soft(x, y, 4, seed + 301) * 0.35, dark = Math.clamp((s - 0.56) * 1.9, 0.0, 0.42);
            img.setRGB(x, y, 0xFF000000 | mix(c & 0xFFFFFF, 0x2a2422, dark));
         }
      }
   }

   // ---------------------------------------------------------------- slag

   private static void slag(String name, Chapter4Parts.Sheet sheet, int seed) throws Exception {
      BufferedImage skin = new BufferedImage(sheet.w * K, sheet.h * K, BufferedImage.TYPE_INT_ARGB), glow = new BufferedImage(sheet.w * K, sheet.h * K, BufferedImage.TYPE_INT_ARGB);
      int n = 0;
      for (TessParts.Part part : sheet.parts) {
         TessParts.Box b = part.box();
         int w = b.w(), h = b.h(), d = b.d(), u = b.u(), v = b.v();
         n++;
         face(skin, glow, part.name(), 0, u + d, v, w, d, seed + n * 10);
         face(skin, glow, part.name(), 1, u + d + w, v, w, d, seed + n * 10 + 1);
         face(skin, glow, part.name(), 2, u, v + d, d, h, seed + n * 10 + 2);
         face(skin, glow, part.name(), 3, u + d, v + d, w, h, seed + n * 10 + 3);
         face(skin, glow, part.name(), 4, u + d + w, v + d, d, h, seed + n * 10 + 4);
         face(skin, glow, part.name(), 5, u + d + w + d, v + d, w, h, seed + n * 10 + 5);
      }
      ImageIO.write(skin, "png", new File(out, name + ".png"));
      ImageIO.write(glow, "png", new File(out, name + "_glow.png"));
   }

   private static void face(BufferedImage skin, BufferedImage glow, String part, int side, int u, int v, int w, int h, int seed) {
      boolean core = part.equals("core") || part.equals("vent"), head = part.equals("head");
      boolean big = w * h > 200;
      for (int py = 0; py < h * K; py++) {
         for (int px = 0; px < w * K; px++) {
            double x = (px + 0.5) / K, y = (py + 0.5) / K, edge = Math.min(Math.min(x, w - x), Math.min(y, h - y));
            int color, light = 0;
            if (core) { // melt under a skin that is always tearing
               double s = soft(px, py, big ? 22 : 12, seed) * 0.6 + soft(px, py, 6, seed + 1) * 0.4, crust = Math.clamp((s - 0.45) * 5.0, 0.0, 1.0);
               color = mix(0x8c2410, 0x2a1512, crust);
               light = mix(mix(0xffb640, 0xff5a10, Math.clamp(s * 1.9, 0, 1)), 0x35080a, crust * 0.86);
               if (part.equals("vent") && side == 0) {
                  double mid = Math.hypot(x - w / 2.0, y - h / 2.0) / (Math.min(w, h) / 2.0);
                  light = mix(0xfff0a0, light, Math.clamp(mid * 1.1, 0, 1));
                  color = mix(0xffa030, color, Math.clamp(mid, 0, 1));
               }
            } else {
               // broken stone: facets, each with a light of its own, bubbles, a glassy sheen on some
               double[] cell = cell(x, y, big ? 4.2 : 2.3, seed);
               double tone = 0.72 + 0.5 * cell[2] + 0.22 * (soft(px, py, 9, seed + 2) - 0.5) + 0.16 * (noise(px, py, seed + 3) - 0.5);
               color = shade(cell[2] > 0.72 ? 0x4b4650 : cell[2] < 0.2 ? 0x3a3330 : 0x3f3c42, tone);
               double seam = cell[1] - cell[0];
               if (seam < 0.2) {
                  color = shade(color, 0.5);
               } else if (seam < 0.42 && cell[3] > 0.0) {
                  color = mix(color, 0x8d8a92, 0.3); // the lit side of a break
               }
               if (noise(px / 2, py / 2, seed + 4) > 0.972) {
                  color = shade(color, 0.42);
               }
               if (edge < 0.35) {
                  color = shade(color, 1.22);
               }
               double vein = Math.abs(soft(px, py, big ? 26 : 15, seed + 5) - 0.5) + 0.35 * Math.abs(soft(px, py, 7, seed + 6) - 0.5);
               boolean under = side > 1 && y > h - 1.4;
               if (seam < 0.24 && vein < 0.17 || under && seam < 0.3) {
                  double hot = 1.0 - Math.clamp(vein / 0.17, 0.0, 1.0);
                  light = mix(0xc23a08, 0xffa838, hot);
                  color = mix(color, 0x8a2c10, 0.55);
               } else if (vein < 0.2 && seam < 0.5) {
                  light = 0x38100a;
               }
               if (head && side == 3) { // two slits, a little uneven
                  double ex = Math.abs(x - w / 2.0) - w * 0.27, ey = y - h * 0.46 + ex * 0.28 * (x > w / 2.0 ? 1.0 : 1.25);
                  if (Math.abs(ex) < w * 0.15 && Math.abs(ey) < h * 0.075) {
                     light = mix(0xfff3b0, 0xff8a1c, Math.clamp(Math.abs(ey) / (h * 0.075), 0, 1));
                     color = 0xffb040;
                  } else if (Math.abs(ex) < w * 0.19 && Math.abs(ey) < h * 0.13) {
                     color = 0x18100e;
                     light = 0x200804;
                  }
               }
            }
            double lit = side == 0 ? 1.1 : side == 1 ? 0.7 : side == 3 ? 1.0 : 0.9;
            skin.setRGB(u * K + px, v * K + py, 0xFF000000 | shade(color, lit));
            glow.setRGB(u * K + px, v * K + py, 0xFF000000 | light);
         }
      }
   }

   /** Nearest and next nearest point of a broken grid, a number for the piece, and which side of it one is on. */
   private static double[] cell(double x, double y, double wide, int seed) {
      double gx = x / wide, gy = y / wide, one = 9, two = 9, tone = 0, side = 0;
      int ix = (int)Math.floor(gx), iy = (int)Math.floor(gy);
      for (int a = -1; a <= 1; a++) {
         for (int b = -1; b <= 1; b++) {
            double px = ix + a + noise(ix + a, iy + b, seed + 50), py = iy + b + noise(ix + a, iy + b, seed + 51), far = Math.hypot(gx - px, gy - py);
            if (far < one) {
               two = one;
               one = far;
               tone = noise(ix + a, iy + b, seed + 52);
               side = px - gx + (py - gy);
            } else if (far < two) {
               two = far;
            }
         }
      }
      return new double[] {one * wide, two * wide, tone, side};
   }

   private static int shade(int c, double f) {
      int r = (int)Math.clamp((c >> 16 & 255) * f, 0, 255), g = (int)Math.clamp((c >> 8 & 255) * f, 0, 255), b = (int)Math.clamp((c & 255) * f, 0, 255);
      return r << 16 | g << 8 | b;
   }

   private static int mix(int a, int b, double f) {
      f = Math.clamp(f, 0, 1);
      int r = (int)((a >> 16 & 255) * (1 - f) + (b >> 16 & 255) * f), g = (int)((a >> 8 & 255) * (1 - f) + (b >> 8 & 255) * f), l = (int)((a & 255) * (1 - f) + (b & 255) * f);
      return r << 16 | g << 8 | l;
   }

   private static double noise(int x, int y, int seed) {
      return FolkSkin.noise(x, y, seed);
   }

   private static double soft(double x, double y, double cell, int seed) {
      return FolkSkin.soft(x, y, cell, seed);
   }
}
