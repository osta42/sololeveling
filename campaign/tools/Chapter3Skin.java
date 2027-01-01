import com.huntercampaign.chapters.Chapter3Looks;
import com.huntercampaign.client.FolkParts;
import com.huntercampaign.client.TessParts.Box;
import com.huntercampaign.client.TessParts.Part;
import com.huntercampaign.people.Look;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

/**
 * Paints Madder's people with the town's brushes, and then what is theirs alone: Orla's hands, Hesper's red lining, her strap
 * and her phials. bash campaign/tools/Chapter3.sh paints all, "view" looks at them without a game.
 */
public final class Chapter3Skin {
   public static void main(String[] args) throws Exception {
      Chapter3Looks.add();
      if (args[0].equals("view")) {
         for (String who : Chapter3Looks.ALL) {
            paint(who);
         }
         FolkView.main(java.util.Arrays.copyOfRange(args, 1, args.length));
         return;
      }
      for (String who : Chapter3Looks.ALL) {
         ImageIO.write(paint(who), "png", new File(args[0], who + ".png"));
      }
      for (String who : DYED) {
         dye(Look.of(who));
         bright = true;
         ImageIO.write(paint(who), "png", new File(args[1], who + "_dyed.png"));
         bright = false;
      }
   }

   private static final java.util.List<String> DYED = java.util.List.of("orla", "bastian", "corwen", "madder1", "madder2", "madder3", "pia", "pia_red");
   private static boolean bright;

   /** What they wear once the dyes hold again: everybody in what they made themselves. */
   private static void dye(Look l) {
      switch (l.who) {
         case "orla" -> {
            l.skin = 0xe0ad90;
            l.shirt = 0x9c3b2e;
            l.skirt = 0x31507c;
            l.apron = 0xe3c98e;
            l.legs = 0x5a4632;
            l.shoes = 0x4a3324;
            l.hat = 0xd6a02e;
         }
         case "bastian" -> {
            l.skin = 0xd99a78;
            l.hair = 0x8a5a34;
            l.shirt = 0xd9a93c;
            l.over = 0x2f5590;
            l.legs = 0x5d4631;
            l.shoes = 0x3f2c1e;
         }
         case "corwen" -> {
            l.skin = 0xdcae92;
            l.hair = 0x7d5a3c;
            l.shirt = 0xe2d3ae;
            l.over = 0x3f7350;
            l.legs = 0x54423a;
            l.shoes = 0x3f2e24;
         }
         case "madder1" -> {
            l.skin = 0xb9805c;
            l.hair = 0x3c2a20;
            l.shirt = 0x2f7f86;
            l.apron = 0xc9a46a;
            l.legs = 0x5b3b2c;
            l.shoes = 0x35251b;
         }
         case "madder2" -> {
            l.skin = 0xe8bda2;
            l.hair = 0xb4562a;
            l.shirt = 0xe7d9b2;
            l.skirt = 0x8a3a78;
            l.legs = 0x6a4a3a;
            l.shoes = 0x46301f;
            l.shawl = 0xe08a2c;
         }
         case "madder3" -> {
            l.skin = 0xcb9878;
            l.shirt = 0xc9a23a;
            l.over = 0x7c2c30;
            l.legs = 0x4b4a40;
            l.shoes = 0x35271c;
         }
         default -> {
            l.skin = 0xecc3a8;
            l.hair = 0xb98a4e;
            l.shirt = 0xe9c65a;
            l.skirt = 0x3f8f8a;
            l.legs = 0xb04a38;
            l.shoes = 0x5a3c28;
         }
      }
   }

   static BufferedImage paint(String who) {
      Look l = Look.of(who);
      BufferedImage img = FolkSkin.paint(l);
      for (Part part : FolkParts.of(l).parts()) {
         Box b = part.box();
         if (b == null) {
            continue;
         }
         int w = b.w(), h = b.h(), d = b.d(), u = b.u(), v = b.v();
         face(img, who, part.name(), FolkSkin.TOP, u + d, v, w, d);
         face(img, who, part.name(), FolkSkin.BOTTOM, u + d + w, v, w, d);
         face(img, who, part.name(), FolkSkin.RIGHT, u, v + d, d, h);
         face(img, who, part.name(), FolkSkin.FRONT, u + d, v + d, w, h);
         face(img, who, part.name(), FolkSkin.LEFT, u + d + w, v + d, d, h);
         face(img, who, part.name(), FolkSkin.BACK, u + d + w + d, v + d, w, h);
      }
      return img;
   }

   private static void face(BufferedImage img, String who, String part, int side, int u, int v, int w, int h) {
      for (int py = 0; py < h * 4; py++) {
         for (int px = 0; px < w * 4; px++) {
            int old = img.getRGB(u * 4 + px, v * 4 + py);
            if (old >>> 24 == 0) {
               continue;
            }
            old = pale(old, bright ? 0.0 : FADED.getOrDefault(who, 0.0));
            double x = (px + 0.5) / 4, y = (py + 0.5) / 4;
            int c = who.equals("hesper") ? hesper(old & 0xFFFFFF, part, side, x, y, w, h, px, py) : who.equals("orla") ? orla(old & 0xFFFFFF, part, side, x, y, h, px, py) : who.equals("bastian") ? bastian(old & 0xFFFFFF, part, y, px, py) : old & 0xFFFFFF;
            img.setRGB(u * 4 + px, v * 4 + py, 0xFF000000 | c);
         }
      }
   }

   /** How much of the colour has gone out of whom. */
   private static final java.util.Map<String, Double> FADED = java.util.Map.of("pia", 0.72, "corwen", 0.62, "madder1", 0.5, "madder2", 0.5, "madder3", 0.5, "orla", 0.35, "bastian", 0.35);

   private static int pale(int c, double much) {
      int r = c >> 16 & 255, g = c >> 8 & 255, b = c & 255, grey = (int)(0.3 * r + 0.55 * g + 0.15 * b);
      return 0xFF000000 | (int)(r + (grey - r) * much) << 16 | (int)(g + (grey - g) * much) << 8 | (int)(b + (grey - b) * much);
   }

   private static final int LINING = 0x8e1a26, BRASS = 0xc09a4a, STRAP = 0x5a3a28;

   private static int hesper(int c, String part, int side, double x, double y, int w, int h, int px, int py) {
      int lining = FolkSkin.shade(LINING, 0.85 + 0.22 * FolkSkin.soft(px, py, 6, 3) + ((px + py) % 2 == 0 ? 0.03 : -0.03));
      switch (part) {
         case "tail_right", "tail_left" -> {
            // the inner side, and a turned back edge in front
            boolean edge = side == FolkSkin.FRONT && (part.equals("tail_right") ? x > w - 0.9 - y * 0.12 : x < 0.9 + y * 0.12);
            return side == FolkSkin.BACK || side == FolkSkin.BOTTOM || edge ? lining : c;
         }
         case "tail_back" -> {
            return side == FolkSkin.FRONT || side == FolkSkin.BOTTOM || side == FolkSkin.BACK && Math.abs(x - w / 2.0) < 0.3 + Math.max(0, y - 3) * 0.13 ? lining : c;
         }
         case "side_right" -> {
            return side == FolkSkin.LEFT ? lining : c;
         }
         case "side_left" -> {
            return side == FolkSkin.RIGHT ? lining : c;
         }
         case "collar" -> {
            return side == FolkSkin.TOP || side == FolkSkin.FRONT && (x > 2.6 && x < 3.4 || x > w - 3.4 && x < w - 2.6) ? lining : c;
         }
         case "right_cuff", "left_cuff" -> {
            return y > h - 0.6 && side > FolkSkin.BOTTOM ? lining : c;
         }
         case "coat" -> {
            // a strap over the breast with five phials in loops, and another over the back
            if (side == FolkSkin.FRONT || side == FolkSkin.BACK) {
               double on = side == FolkSkin.FRONT ? x * 1.25 + 0.6 - y : (w - x) * 1.25 + 0.6 - y;
               if (Math.abs(on) < 0.95) {
                  double along = x * 2.0 % 2.6;
                  if (side == FolkSkin.FRONT && along > 0.5 && along < 1.7 && Math.abs(on) < 0.85) {
                     return on < -0.35 ? FolkSkin.shade(0xd9d3c4, 0.9) : along < 0.9 ? 0xf4f1e8 : FolkSkin.shade(x < 2 ? 0x8fb7a5 : x < 4 ? 0xb9c9d2 : 0xc9bd8e, 0.8 + along * 0.2);
                  }
                  return FolkSkin.leather(Math.abs(on) > 0.75 ? 0x42291b : STRAP, px, py, 11);
               }
            }
            if (side == FolkSkin.FRONT && Math.abs(x - w / 2.0) < 0.14 && y > 8) {
               return FolkSkin.shade(c, 0.6);
            }
            return c;
         }
         case "glasses" -> {
            return c;
         }
         default -> {
            return c;
         }
      }
   }

   /** Yellow to the elbows, redder at the nails; nothing takes it off. */
   private static int orla(int c, String part, int side, double x, double y, int h, int px, int py) {
      if (part.endsWith("_fore")) {
         double up = y / h + 0.18 * (FolkSkin.soft(px, py, 5, 7) - 0.5);
         int dye = y > h - 1.1 ? 0x9c4a22 : y > h - 3 ? 0xc98a1e : 0xd9ab35;
         return FolkSkin.mix(c, FolkSkin.shade(dye, 0.86 + 0.25 * FolkSkin.noise(px, py / 2, 5)), (up - 0.02) * 4);
      }
      if ((part.equals("apron") || part.equals("bib")) && side == FolkSkin.FRONT) {
         // four years of washing: one sees where the stains were
         double s = FolkSkin.soft(px, py, 9, 21);
         return s > 0.62 ? FolkSkin.mix(c, 0xcfc3ac, (s - 0.62) * 2.4) : c;
      }
      return c;
   }

   private static int bastian(int c, String part, double y, int px, int py) {
      return part.endsWith("_fore") && y > 4.2 + FolkSkin.soft(px, py, 4, 9) ? FolkSkin.mix(c, 0x4a688e, 0.55) : c;
   }
}
