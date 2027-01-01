import com.huntercampaign.client.FoeParts;
import java.awt.image.BufferedImage;
import java.io.File;

/**
 * Paints Ruddock's people with Tess's brushes, each on a sheet of their own. From the repo's root:
 *   javac -d campaign/build/skin campaign/src/main/java/com/huntercampaign/client/{Tess,Foe}Parts.java campaign/tools/{Tess,Foe}Skin.java
 *   java -cp campaign/build/skin FoeSkin campaign/src/main/resources/assets/hunter_campaign/textures/entity/foes
 * What holds them together: the brass weight each wears on the breast, the slate dust up to the knee, and nothing matching.
 */
public final class FoeSkin {
   static final int TOP = 0, BOTTOM = 1, RIGHT = 2, FRONT = 3, LEFT = 4, BACK = 5;
   static final int BRASS = 0xb08d45, IRON = 0x8d949b, DUST = 0x9a9c9a, LEATHER = 0x5c4029, DARK = 0x30261f, LINEN = 0xb9ad92, WOOD = 0x7a5636, BONE = 0xcfc3a4;

   interface Person {
      int color(String part, int side, double x, double y, int w, int h, int px, int py, int seed);
   }

   public static void main(String[] args) throws Exception {
      new File(args[0]).mkdirs();
      paint(FoeParts.SWORD, FoeSkin::sword, args[0] + "/toll_sword.png");
      paint(FoeParts.SHIELD, FoeSkin::shield, args[0] + "/toll_shield.png");
      paint(FoeParts.WAITER, FoeSkin::waiter, args[0] + "/toll_waiter.png");
      paint(FoeParts.COLD, FoeSkin::cold, args[0] + "/toll_cold.png");
      paint(FoeParts.OVERSEER, FoeSkin::overseer, args[0] + "/toll_overseer.png");
      paint(FoeParts.WEIGHER, FoeSkin::weigher, args[0] + "/weigher.png");
      for (int i = 0; i < 4; i++) {
         int look = i;
         paint(FoeParts.CAPTIVE, (p, s, x, y, w, h, px, py, seed) -> captive(look, p, s, x, y, w, h, px, py, seed), args[0] + "/captive" + i + ".png");
      }
   }

   static void paint(java.util.List<com.huntercampaign.client.TessParts.Part> parts, Person who, String out) throws Exception {
      TessSkin.img = new BufferedImage(FoeParts.W * TessSkin.K, FoeParts.H * TessSkin.K, BufferedImage.TYPE_INT_ARGB);
      TessSkin.painter = (p, s, x, y, w, h, px, py) -> who.color(p, s, x, y, w, h, px, py, p.hashCode() * 31 + s);
      TessSkin.sheet(parts, out);
   }

   // ---------------------------------------------------------------- shared brushes

   static int shade(int c, double f) {
      return TessSkin.shade(c, f);
   }

   static int mix(int a, int b, double f) {
      return TessSkin.mix(a, b, Math.clamp(f, 0, 1));
   }

   static double noise(int x, int y, int seed) {
      return TessSkin.noise(x, y, seed);
   }

   static double soft(double x, double y, double cell, int seed) {
      return TessSkin.soft(x, y, cell, seed);
   }

   static int cloth(int c, int px, int py, int seed) {
      return TessSkin.cloth(c, px, py, seed);
   }

   static int leather(int c, int px, int py, int seed) {
      return TessSkin.leather(c, px, py, seed);
   }

   static int skin(int c, int px, int py, double lit) {
      return shade(c, lit * (0.95 + 0.08 * soft(px, py, 6, 5)));
   }

   static int bristle(int c, int px, int py, int seed) {
      return shade(c, 0.66 + 0.45 * noise(px, py / 2, seed) + 0.2 * soft(px, py, 5, seed));
   }

   static int iron(int c, int px, int py, int seed) {
      int i = shade(c, 0.72 + 0.35 * soft(px, py, 7, seed) + 0.06 * noise(px, py, seed));
      return soft(px, py, 4, seed + 3) > 0.74 ? mix(i, 0x6b4328, 0.55) : i;
   }

   /** Boards side by side, {@code wide} each, with their grain running down. */
   static int boards(int c, double x, double y, double wide, int px, int py, int seed) {
      int board = (int)Math.floor(x / wide);
      double in = x / wide - board;
      int b = shade(c, 0.82 + 0.3 * noise(board, 3, seed) + 0.14 * (soft(px * 2.0, py * 0.35, 4, seed + board) - 0.5) + (noise(px, py / 5, seed + board) > 0.86 ? -0.12 : 0));
      return in < 0.09 ? shade(b, 0.5) : in > 0.91 ? shade(b, 0.78) : b;
   }

   static int dusty(int c, double y, double h, int px, int py, int seed) {
      return mix(c, DUST, Math.clamp((y - h * 0.45) / (h * 0.55), 0, 1) * (0.2 + 0.7 * soft(px, py, 4, seed + 9)) * 0.6);
   }

   static int boot(int c, int side, double x, double y, int h, int px, int py, int seed) {
      int b = leather(c, px, py, seed);
      if (side <= BOTTOM) {
         return b;
      }
      b = y < 0.7 ? shade(b, 1.5) : y > h - 0.5 ? shade(b, 0.5) : mix(b, DUST, Math.clamp((y - 2.2) / 2.5, 0, 1) * soft(px, py, 4, seed) * 0.6);
      return y > 2.2 && y < 2.7 ? side == FRONT && x > 1.5 && x < 2.4 ? IRON : shade(b, 1.35) : b;
   }

   static int belt(int c, int side, double x, double y, int px, int py, int seed) {
      int b = leather(c, px, py, seed);
      if (side == FRONT && x > 3.0 && x < 5.0) {
         return x < 3.35 || x > 4.65 || y < 0.35 || y > 1.65 ? shade(BRASS, 0.85 + 0.3 * noise(px, py, 1)) : shade(b, 0.6);
      }
      return side > BOTTOM && (y < 0.25 || y > 1.75) ? shade(b, 1.35) : b;
   }

   /** The badge: a little brass weight on a pin. 0 where there is none. */
   static int badge(double x, double y) {
      double r = Math.hypot(x, y);
      return r < 0.28 ? shade(BRASS, 0.6) : r < 0.72 ? shade(BRASS, 1.05 - 0.35 * (x + y)) : r < 0.88 ? shade(BRASS, 0.5) : Math.abs(x) < 0.2 && y < -0.7 && y > -1.15 ? shade(IRON, 0.8) : 0;
   }

   /** How a face is made. */
   record Face(int skin, int shadow, int hair, int iris, double brow, double eyes, int mouth, double heavy, boolean shut) {
   }

   /** A whole face; beards, noses and hats are the business of whoever wears them. */
   static int face(Face f, double x, double y, int px, int py) {
      int c = skin(f.skin, px, py, 1.0);
      double m = Math.abs(x - 4);
      c = mix(c, f.shadow, Math.clamp((m - 2.5) / 1.5, 0, 1) * 0.5 + Math.clamp((1.7 - y) / 1.5, 0, 1) * 0.35 + Math.clamp((y - 7.1) / 1.2, 0, 1) * 0.35);
      c = mix(c, f.shadow, Math.max(0, 0.38 - Math.hypot(m - 2.5, (y - 5.9) * 0.8) * 0.35) * f.heavy);
      double ex = m - 1.95, ey = y - 4.3;
      if (Math.abs(ex) < 0.84 && ey > -f.eyes && ey < f.eyes) {
         if (ey < -f.eyes + 0.24) {
            return shade(f.hair, 0.4);
         }
         double iris = x < 4 ? x - 2.15 : x - 5.85;
         return Math.abs(iris) < 0.37 ? Math.abs(iris) < 0.14 ? 0x12100f : f.iris : 0xd9d2c8;
      }
      if (Math.abs(ex) < 0.92 && ey >= f.eyes && ey < f.eyes + 0.45) {
         return mix(c, f.shadow, 0.5 * f.heavy); // tired under the eyes
      }
      double by = ey + 0.9 + f.eyes - 0.3 - (m - 1.9) * f.brow * 1.8; // below nought: the outer end hangs, above: the inner
      if (m > 0.8 && m < 3.0 && Math.abs(by) < 0.24) {
         return shade(f.hair, 0.6 + 0.3 * noise(px, py, 2));
      }
      if (y > 3.9 && y < 5.7 && x > 3.35 && x < 3.65) {
         return mix(c, f.shadow, 0.5);
      }
      if (y > 5.45 && y < 5.8 && m < 0.66) {
         return mix(c, f.shadow, m > 0.25 ? 0.85 : 0.5);
      }
      if (m < 1.1 && Math.abs(y - 6.7) < 0.14) {
         return f.mouth;
      }
      return m < 0.8 && y > 6.84 && y < 7.1 ? mix(c, f.mouth, 0.35) : c;
   }

   /** The sides of a head below the hair: an ear, and the jaw. */
   static int cheek(int c, int shadow, int side, double x, double y, int w, int px, int py) {
      double toFace = side == RIGHT ? w - x : x, ear = Math.hypot(toFace - 4.3, (y - 4.5) * 0.8);
      int s = skin(c, px, py, 0.92);
      return ear < 0.85 ? mix(s, shadow, ear < 0.4 ? 0.7 : 0.15) : ear < 1.0 ? mix(s, shadow, 0.55) : s;
   }

   static int fallback(String part) {
      throw new IllegalStateException("nobody paints " + part);
   }

   // ---------------------------------------------------------------- the one who swings: bald, bare-armed, in a slaughterman's apron

   static int sword(String part, int side, double x, double y, int w, int h, int px, int py, int seed) {
      int skin = 0xc89072, shadow = 0x8a5140, hair = 0x7a3f22, shirt = 0x8d8168, jerkin = 0x74402a;
      boolean front = side == FRONT, back = side == BACK, wall = side > BOTTOM;
      switch (part) {
         case "head": {
            if (front) {
               int c = face(new Face(skin, shadow, hair, 0x6d7f86, 0.3, 0.46, 0x6b352c, 0.8, false), x, y, px, py);
               // stubble, and a cut across the scalp
               return y > 5.9 && noise(px, py, 21) > 0.45 ? mix(c, hair, 0.28) : Math.abs(y - 0.9 - (x - 2) * 0.25) < 0.14 && x > 1.2 && x < 3.6 ? mix(c, 0xe7c3b2, 0.8) : c;
            }
            if (side == TOP) {
               return Math.hypot(x - 2.6, y - 3.0) < 1.0 ? skin(skin, px, py, 1.14) : skin(skin, px, py, 1.03);
            }
            if (back) {
               return y > 5.8 && y < 6.1 || y > 6.9 && y < 7.1 ? mix(skin(skin, px, py, 0.9), shadow, 0.5) : skin(skin, px, py, 0.93); // folds
            }
            return wall ? cheek(skin, shadow, side, x, y, w, px, py) : skin(skin, px, py, 0.8);
         }
         case "hat":
            return 0;
         case "moustache": {
            double m = Math.abs(x - 2.5);
            return side == BOTTOM || wall && y > 0.55 + m * 0.62 + 0.3 * noise(px, 1, seed) ? side == BOTTOM ? 0 : 0 : bristle(hair, px, py, seed);
         }
         case "body":
            return y > 9.5 ? cloth(0x4a4038, px, py, seed) : cloth(shirt, px, py, seed);
         case "coat": {
            // a leather jerkin without sleeves, laced in front over the shirt
            int c = leather(jerkin, px, py, seed);
            if (front) {
               double off = Math.abs(x - 4), open = 1.5 - y * 0.1;
               if (off < open) {
                  return Math.abs(Math.abs((y * 1.1 + 0.5) % 2.0 - 1.0) * open * 2 - open - (x - 4)) < 0.16 ? BONE : 0;
               }
               int b = badge(x - 6.3, y - 2.6);
               return b != 0 ? b : off < open + 0.3 ? shade(c, 0.6) : off < open + 0.6 ? shade(c, 1.35) : c;
            }
            return wall && y > 11.5 ? shade(c, 0.6) : back && Math.abs(x - 4) < 0.14 ? shade(c, 0.6) : wall && !back && Math.abs(x - w / 2.0) < 0.14 ? shade(c, 0.6) : c;
         }
         case "paunch": {
            int c = cloth(shirt, px, py, seed);
            if (!front) {
               return shade(leather(jerkin, px, py, seed), 0.9);
            }
            double off = Math.abs(x - 3.5);
            return off > 1.6 + 0.1 * y ? leather(jerkin, px, py, seed) : off < 0.13 ? shade(c, 0.6) : off < 0.42 && y % 1.5 < 0.4 ? shade(BONE, 0.95) : shade(c, 1.06 - 0.12 * off);
         }
         case "apron": {
            if (wall && y > h - 0.6 * soft(px, 0, 4, seed)) {
               return 0;
            }
            int c = leather(0x6b5138, px, py, seed);
            double stain = soft(px, py, 9, 41);
            return mix(y < 0.3 || Math.abs(x - 3.5) > 3.1 ? shade(c, 0.66) : c, 0x3a201a, stain > 0.6 ? (stain - 0.6) * 1.6 : 0);
         }
         case "pad": {
            int c = leather(0x4b3323, px, py, seed);
            return wall && y > h - 0.5 ? shade(c, 0.55) : wall && y > h - 1.1 && y < h - 0.75 && px % 4 == 1 ? BRASS : wall && y > 1.5 && y < 1.75 ? shade(c, 0.6) : c;
         }
         case "right_arm", "left_arm": {
            if (y < 3.8 && side != BOTTOM || side == TOP) {
               int c = cloth(shirt, px, py, seed);
               return y > 3.1 && wall ? shade(c, 0.75 + 0.25 * noise(px / 2, 0, seed)) : c; // rolled up
            }
            int s = skin(skin, px, py, 0.97 - (side == BOTTOM ? 0.1 : 0));
            return noise(px, py / 3, seed + 8) > 0.86 ? mix(s, hair, 0.22) : y > 9.9 && wall && px % 4 == 0 ? mix(s, shadow, 0.6) : s;
         }
         case "right_cuff", "left_cuff": {
            if (y < 1.2 || !wall || y > h - 0.1) {
               return 0;
            }
            int c = leather(LEATHER, px, py, seed);
            return y < 1.5 || y > h - 0.4 ? shade(c, 0.6) : Math.abs(x - 2) < 0.3 ? BRASS : c;
         }
         case "right_leg", "left_leg":
            return cloth(0x4a4038, px, py, seed);
         case "right_boot", "left_boot":
            return boot(0x3a2a1e, side, x, y, h, px, py, seed);
         case "belt":
            return belt(0x33251b, side, x, y, px, py, seed);
         case "handle":
            return (px + py) % 3 == 0 ? shade(LEATHER, 0.55) : shade(LEATHER, 1.0);
         case "guard":
            return iron(0x6f7378, px, py, seed);
         case "blade", "blade_tip":
            return cleaver(part, side, x, y, w, h, px, py, seed);
         default:
            return fallback(part);
      }
   }

   /** A broad, heavy, much sharpened blade: the edge below, notches in it. */
   static int cleaver(String part, int side, double x, double y, int w, int h, int px, int py, int seed) {
      if (part.equals("blade_tip") && (side == TOP || side == FRONT && y < 2.25)) {
         return 0; // cut away aslant
      }
      if (side == RIGHT || side == LEFT) {
         double tip = side == RIGHT ? w - x : x;
         if (part.equals("blade_tip") && y < (3 - tip) * 0.75) {
            return 0;
         }
         int c = iron(0x858c93, px, py, 77);
         if (y > h - 0.35 && noise((int)(tip * 2), 5, 5) > 0.82) {
            return 0; // a notch
         }
         return y > h - 0.8 ? shade(0xc9d0d6, 0.9 + 0.15 * noise(px, py, seed)) : y < 0.3 ? shade(c, 0.6) : y > 0.9 && y < 1.15 ? shade(c, 0.75) : c;
      }
      return side == BOTTOM ? 0xc3cad0 : shade(0x858c93, 0.7);
   }

   // ---------------------------------------------------------------- the one behind the door: an iron hat, a quilted coat, somebody's front door

   static int shield(String part, int side, double x, double y, int w, int h, int px, int py, int seed) {
      int skin = 0xd0a07e, shadow = 0x8d5f46, hair = 0x4d3a28, quilt = 0x9a7a3e;
      boolean front = side == FRONT, back = side == BACK, wall = side > BOTTOM;
      switch (part) {
         case "head": {
            if (front) {
               int c = face(new Face(skin, shadow, hair, 0x5d7040, 0.12, 0.46, 0x70402f, 0.5, false), x, y, px, py);
               double m = Math.abs(x - 4);
               return y > 6.0 && (m > 1.25 || y > 7.05) || m > 2.9 && y > 4.9 ? mix(c, bristle(hair, px, py, 3), 0.8) : c;
            }
            return !wall ? skin(skin, px, py, 0.75) : back || y > 5.4 || y < 3.2 ? bristle(hair, px, py, seed) : cheek(skin, shadow, side, x, y, w, px, py);
         }
         case "hat":
            // the strap of the iron hat
            return wall && !front && !back && Math.abs((side == RIGHT ? w - x : x) - 2.4) < 0.32 && y > 2.0 ? leather(DARK, px, py, seed) : 0;
         case "brim": {
            double r = Math.hypot(x - 6, y - 6);
            if (!wall) {
               return side == TOP ? shade(iron(IRON, px, py, 5), r > 5.5 ? 1.2 : r < 4.6 ? 0.6 : 0.95) : shade(iron(IRON, px, py, 5), 0.5);
            }
            return shade(iron(IRON, px, py, seed), 1.1);
         }
         case "crown": {
            int c = iron(IRON, px, py, seed);
            if (side == TOP) {
               return Math.abs(x - 4) < 0.35 || Math.abs(y - 4) < 0.35 ? shade(c, 1.25) : c;
            }
            return wall && y > h - 0.9 ? px % 5 == 2 && y < h - 0.35 ? shade(c, 1.45) : shade(c, 0.72) : wall && Math.abs(x - 4) < 0.35 ? shade(c, 1.25) : c;
         }
         case "body":
            return cloth(y > 9 ? 0x3f3a36 : LINEN, px, py, seed);
         case "coat", "right_arm", "left_arm", "skirt_right", "skirt_left", "skirt_back", "side_right", "side_left": {
            boolean tail = part.startsWith("s");
            if (part.endsWith("arm") && (side == BOTTOM || y > 9.7 && side != TOP)) {
               return skin(skin, px, py, 0.92);
            }
            if (tail && wall && y > h - 0.45 * soft(px, 0, 4, seed)) {
               return 0;
            }
            // quilted in lozenges, the stuffing coming out in two places
            int c = cloth(quilt, px, py, seed);
            double a = (x + y * 0.8 + 100) % 2.0, b = (x - y * 0.8 + 100) % 2.0;
            c = shade(c, 0.86 + 0.3 * Math.min(Math.min(a, 2 - a), Math.min(b, 2 - b)));
            if (Math.min(Math.min(a, 2 - a), Math.min(b, 2 - b)) < 0.13) {
               c = shade(c, 0.68);
            }
            if (part.equals("coat") && front) {
               int badge = badge(x - 1.9, y - 2.7);
               if (badge != 0) {
                  return badge;
               }
               return Math.abs(x - 4) < 0.14 ? shade(c, 0.45) : Math.abs(x - 4.5) < 0.24 && y % 2.0 < 0.5 ? shade(DARK, 1.2) : c;
            }
            if (Math.hypot(x - 2.1, (y - 7.1) * 1.4) < 0.75 && (part.equals("right_arm") && side == RIGHT || back && part.equals("coat"))) {
               return shade(0xe2dccb, 0.8 + 0.3 * noise(px, py, seed));
            }
            return tail ? dusty(c, y, h, px, py, seed) : c;
         }
         case "right_cuff", "left_cuff": {
            int c = leather(LEATHER, px, py, seed);
            return wall && (y < 0.4 || y > h - 0.4) ? shade(c, 0.6) : wall && px % 5 == 2 && y > 1.4 && y < 1.9 ? IRON : c;
         }
         case "right_leg", "left_leg":
            return dusty(cloth(0x3f3a36, px, py, seed), y, 12, px, py, seed);
         case "right_boot", "left_boot":
            return boot(0x33281f, side, x, y, h, px, py, seed);
         case "belt":
            return belt(0x2c211a, side, x, y, px, py, seed);
         case "door":
            return door(side, x, y, w, h, px, py);
         case "knob":
            return shade(BRASS, 0.9 + 0.35 * noise(px, py, seed));
         case "handle":
            return shade(WOOD, 0.7 + 0.2 * noise(px / 3, py, seed));
         case "club": {
            int c = shade(0x5d422b, 0.8 + 0.35 * noise(px / 4, py, seed));
            double along = side == TOP || side == BOTTOM ? h - y : side == RIGHT ? w - x : x;
            return (side == FRONT || side == BACK) ? shade(c, 1.15) : along < 2.2 ? iron(0x6f7378, px, py, seed) : along < 2.45 ? shade(c, 0.5) : c;
         }
         default:
            return fallback(part);
      }
   }

   /** Green paint going, two hinges, the house's number: sixteen. And what has happened to it since. */
   static int door(int side, double x, double y, int w, int h, int px, int py) {
      int green = 0x4d6b52;
      if (side != FRONT && side != BACK) {
         return shade(boards(WOOD, side <= BOTTOM ? x : 0.5, y, 2.75, px, py, 9), 0.9);
      }
      if (side == BACK) {
         int c = boards(0x8a6340, x, y, 2.75, px, py, 9);
         // two ledges and the strap his arm goes through
         boolean ledge = y > 2.5 && y < 4.5 || y > 14.5 && y < 16.5;
         return Math.abs(x - 6.5) < 1.0 && y > 7.5 && y < 10.5 ? leather(DARK, px, py, 4) : ledge ? shade(boards(0x8a6340, y, x, 30, py, px, 6), y % 2 < 0.2 ? 0.6 : 1.1) : c;
      }
      int wood = boards(WOOD, x, y, 2.75, px, py, 9);
      double flake = soft(px, py * 0.6, 5, 31) + 0.35 * soft(px, py, 2, 32);
      double low = Math.clamp((y - 13) / 6.0, 0, 1) * 0.35;
      double in = (x / 2.75) % 1.0;
      int c = flake > 0.92 - low ? wood : shade(mix(green, wood, 0.12), (0.88 + 0.24 * soft(px, py, 8, 33)) * (in < 0.09 ? 0.5 : in > 0.9 ? 0.8 : 1.0));
      if (x < 0.5 || x > w - 0.5 || y < 0.5 || y > h - 0.5) {
         c = shade(c, 0.72);
      }
      // the hinges on the left
      for (double at : new double[] {3.4, 15.4}) {
         double long_ = 6.6 - Math.abs(y - at) * 2.2;
         if (Math.abs(y - at) < 0.55 && x < long_) {
            return Math.abs(x - 1.2) < 0.25 || Math.abs(x - 4.2) < 0.25 ? shade(IRON, 1.15) : iron(0x53575b, px, py, 12);
         }
      }
      // the keyhole under the knob
      if (Math.hypot(x - 9.4, y - 11.8) < 0.3 || Math.abs(x - 9.4) < 0.15 && y > 11.8 && y < 12.6) {
         return 0x15110e;
      }
      // the number on its enamel plate, white on blue
      if (x > 3.6 && x < 7.6 && y > 5.6 && y < 8.7) {
         boolean rim = x < 3.85 || x > 7.35 || y < 5.85 || y > 8.45;
         int dx = (int)((x - 4.1) / 0.5), dy = (int)((y - 6.05) / 0.45);
         String[] rows = {"1.666", "1.6..", "1.666", "1.6.6", "1.666"};
         boolean ink = x > 4.1 && y > 6.05 && dx < 5 && dy < 5 && rows[dy].charAt(dx) != '.';
         return rim ? 0xd9dcd6 : ink ? 0xf0efe6 : Math.hypot(x - 7.2, y - 8.4) < 0.7 ? 0x4b3a30 : shade(0x2f4f80, 0.95 + 0.15 * soft(px, py, 5, 2));
      }
      // blows it has had: bright gashes
      for (double[] cut : new double[][] {{2.2, 9.8, 0.55}, {7.9, 13.4, -0.7}, {5.1, 11.0, 0.9}, {8.6, 3.0, 0.4}}) {
         double u = x - cut[0], v = y - cut[1];
         if (Math.abs(u) < 1.1 && Math.abs(v - u * cut[2]) < 0.22 - 0.12 * Math.abs(u)) {
            return shade(0xc79b68, 0.9 + 0.2 * noise(px, py, 3));
         }
      }
      return c;
   }

   // ---------------------------------------------------------------- the one who waits: thin, hooded, a cloth over his mouth

   static int waiter(String part, int side, double x, double y, int w, int h, int px, int py, int seed) {
      int skin = 0xbf9a86, shadow = 0x735247, hair = 0x2a2320, coat = 0x35403c, hood = 0x54322f;
      boolean front = side == FRONT, back = side == BACK, wall = side > BOTTOM;
      switch (part) {
         case "head": {
            if (front) {
               int c = face(new Face(skin, shadow, hair, 0xb7a05a, 0.28, 0.36, 0x5d3028, 1.0, false), x, y, px, py);
               if (y > 5.0 + 0.12 * Math.abs(x - 4)) {
                  double fold = Math.sin(y * 4.5 + Math.abs(x - 4) * 1.4);
                  return shade(cloth(0x6e6a5c, px, py, seed), 0.9 + 0.14 * fold); // the cloth
               }
               return mix(c, 0x1c1614, Math.clamp((3.4 - y) / 3.0, 0, 1) * 0.75); // the hood's shadow
            }
            return wall && y > 5.0 ? shade(cloth(0x6e6a5c, px, py, seed), 0.8) : shade(skin(skin, px, py, 0.8), 0.7);
         }
         case "hat":
            return 0;
         case "hood": {
            if (side == BOTTOM) {
               return 0;
            }
            int c = cloth(hood, px, py, seed);
            if (front) {
               double off = Math.hypot((x - 4) / 3.35, (y - 5.2) / 4.0);
               return off < 1.0 || y > 7.4 && Math.abs(x - 4) < 3 ? 0 : off < 1.12 ? shade(c, 1.35) : c;
            }
            return wall && !back && (side == RIGHT ? w - x : x) < 0.5 ? shade(c, 1.3) : back && Math.abs(x - 4) < 0.14 ? shade(c, 0.6) : shade(c, 0.95 + 0.1 * Math.sin(y * 1.9 + x * 0.6));
         }
         case "hood_tip":
            return shade(cloth(hood, px, py, seed), 0.9);
         case "cape": {
            if (!wall) {
               return cloth(hood, px, py, seed);
            }
            if (y > h - 0.9 * Math.abs(Math.sin(x * 1.55 + side))) {
               return 0; // a dagged hem
            }
            int c = cloth(hood, px, py, seed);
            return front && Math.abs(x - 5) < 0.5 && y > 0.4 && y < 1.6 ? shade(BRASS, 0.9 + 0.3 * noise(px, py, 1)) : shade(c, 0.9 + 0.12 * Math.sin(x * 2.2));
         }
         case "body":
            return cloth(0x3a3532, px, py, seed);
         case "coat": {
            int c = cloth(coat, px, py, seed);
            if (front) {
               double off = Math.abs(x - 4);
               int b = badge(x - 6.2, y - 5.2);
               // two belts crossed over the breast, small knives in the one
               double strap = x - (6.8 - y * 0.5);
               if (Math.abs(strap) < 0.6) {
                  return Math.abs(strap) > 0.45 ? shade(LEATHER, 0.45) : y % 2.2 < 0.5 ? shade(IRON, 1.05) : leather(LEATHER, px, py, seed);
               }
               return b != 0 ? b : off < 0.13 ? shade(c, 0.5) : Math.abs(off - 0.8) < 0.2 && y % 1.5 < 0.42 ? shade(IRON, 0.85) : c;
            }
            double strap = x - (1.2 + y * 0.5);
            return back && Math.abs(strap) < 0.6 ? Math.abs(strap) > 0.45 ? shade(LEATHER, 0.45) : leather(LEATHER, px, py, seed) : wall && !back && Math.abs(x - w / 2.0) < 0.12 ? shade(c, 0.7) : c;
         }
         case "right_arm", "left_arm":
            return side == BOTTOM || y > 9.8 && side != TOP ? skin(skin, px, py, 0.85) : y > 4.6 && y < 6.2 && Math.sin(y * 7 + x * 1.6) > 0.72 ? shade(cloth(coat, px, py, seed), 0.8) : cloth(coat, px, py, seed);
         case "right_cuff", "left_cuff": {
            // wound about with a strip of the hood's cloth
            int c = cloth(0x6e6a5c, px, py, seed);
            return wall && (y * 1.4 + x * 0.25) % 1.0 < 0.2 ? shade(c, 0.6) : c;
         }
         case "skirt_right", "skirt_left", "skirt_back", "side_right", "side_left": {
            if (wall && y > h - 1.4 * soft(px, 0, 3, seed) - 0.1) {
               return 0;
            }
            int c = front && part.equals("skirt_back") || back && !part.equals("skirt_back") && part.startsWith("skirt") ? shade(cloth(hood, px, py, seed), 0.7) : cloth(coat, px, py, seed);
            return dusty(part.equals("skirt_back") && Math.abs(x - 4) < 0.15 && y > 1.5 ? shade(c, 0.5) : c, y, h, px, py, seed);
         }
         case "right_leg", "left_leg":
            return cloth(0x2e2a28, px, py, seed);
         case "right_boot", "left_boot":
            return boot(0x2a221d, side, x, y, h, px, py, seed);
         case "belt":
            return belt(0x3b2a1e, side, x, y, px, py, seed);
         case "handle":
            return (px + py) % 3 == 0 ? shade(0x2a2320, 1.7) : 0x2a2320;
         case "guard":
            return shade(BRASS, 0.8 + 0.3 * noise(px, py, seed));
         case "blade": {
            if (side == RIGHT || side == LEFT) {
               double tip = side == RIGHT ? w - x : x;
               return tip < 2.2 && y < (2.2 - tip) * 0.7 ? 0 : shade(0xa9b2ba, y > h - 0.55 ? 1.3 : y < 0.35 ? 0.6 : 0.85 + 0.1 * soft(px * 0.5, py, 3, seed));
            }
            return side == TOP && h - y < 2.2 || side == FRONT && y < 1.5 ? 0 : shade(0xa9b2ba, side == BOTTOM ? 1.25 : 0.7);
         }
         default:
            return fallback(part);
      }
   }

   // ---------------------------------------------------------------- the one with the cold: everything he owns, worn at once

   static int cold(String part, int side, double x, double y, int w, int h, int px, int py, int seed) {
      int skin = 0xd6ab92, shadow = 0x9a5f52, hair = 0x9a7440, coat = 0x6b5642, wool = 0xb5892f, cap = 0x3f6169;
      boolean front = side == FRONT, back = side == BACK, wall = side > BOTTOM;
      switch (part) {
         case "head": {
            if (front) {
               int c = face(new Face(skin, shadow, hair, 0x6f95a5, -0.3, 0.36, 0x8d4a42, 1.3, false), x, y, px, py);
               double m = Math.abs(x - 4);
               // red about the nose and eyes, wet under both
               c = mix(c, 0xc9473a, Math.max(0, 0.75 - Math.hypot(x - 4, (y - 5.0) * 0.8) * 0.4) * (y > 4.75 || m < 0.9 ? 1 : 0.0));
               return y > 6.2 && noise(px, py, 4) > 0.6 ? mix(c, hair, 0.3) : c;
            }
            return !wall ? skin(skin, px, py, 0.8) : back || y < 3.6 ? bristle(hair, px, py, seed) : mix(cheek(skin, shadow, side, x, y, w, px, py), 0xc9473a, 0.18);
         }
         case "hat":
            // wisps under the cap
            return wall && y > 2.0 && y < 3.2 + 1.3 * noise(px / 2, 0, seed) && (!front || Math.abs(x - 4) > 2.7) ? bristle(hair, px, py, seed) : 0;
         case "nose":
            return shade(0xd2503f, side == TOP ? 1.15 : front && x < 0.9 && y < 0.9 ? 1.25 : 0.95);
         case "cap": {
            if (side == TOP || side == BOTTOM) {
               return knit(cap, x, y, px, py, seed);
            }
            // a turned-up brim in ribs, a band of bone-white stitches above it
            return y > 2.5 ? shade(cloth(cap, px, py, seed), px % 4 < 2 ? 1.25 : 0.85) : y > 1.3 && y < 1.9 && (px / 2 + py / 2) % 2 == 0 ? BONE : knit(cap, x, y, px, py, seed);
         }
         case "bobble":
            return shade(0xd8cdb4, 0.7 + 0.45 * noise(px, py, seed));
         case "scarf": {
            double fold = Math.sin(y * 3.6 + Math.sin(x * 0.9 + side) * 1.1);
            int c = knit(wool, x, y, px, py, seed);
            return shade(y > 1.5 && y < 2.1 ? mix(c, 0x6d2f26, 0.75) : c, 0.94 + 0.13 * fold);
         }
         case "scarf_tail":
            return wall && y > h - 1.0 && px % 3 == 2 ? 0 : y > 5.8 && y < 6.5 || y > 7.1 && y < 7.4 ? mix(wool, 0x6d2f26, 0.8) : knit(wool, x, y, px, py, seed);
         case "body":
            return cloth(LINEN, px, py, seed);
         case "coat", "right_arm", "left_arm", "skirt_right", "skirt_left", "skirt_back", "side_right", "side_left": {
            boolean tail = part.startsWith("s");
            if (part.endsWith("arm") && (side == BOTTOM || y > 9.7 && side != TOP)) {
               return knit(0x6d2f26, x, y, px, py, seed); // mittens
            }
            if (tail && wall && y > h - 0.3 * soft(px, 0, 4, seed)) {
               return 0;
            }
            int c = cloth(coat, px, py, seed);
            if (part.equals("coat") && front) {
               double off = Math.abs(x - 4);
               if (off < 0.13) {
                  return shade(c, 0.45);
               }
               if (x > 4.3 && x < 5.0 && (y + 0.3) % 2.3 < 0.65) {
                  return (y + 0.3) % 2.3 < 0.2 ? shade(WOOD, 1.4) : shade(WOOD, 0.95); // toggles
               }
               if (x > 0.7 && x < 3.1 && y > 6.6 && y < 9.3) {
                  return y < 7.0 ? shade(c, 0.6) : x < 0.95 || x > 2.85 || y > 9.05 ? shade(c, 0.7) : Math.abs(x - 1.8) < 0.55 && y < 7.5 ? 0xd8d4c6 : shade(c, 1.1); // a pocket full of handkerchiefs
               }
               int b = badge(x - 6.6, y - 5.0);
               if (b != 0) {
                  return b;
               }
            }
            // patches, each in another cloth, sewn by himself
            if (part.equals("left_arm") && side == LEFT && x > 0.8 && x < 3.3 && y > 4.2 && y < 6.9 || part.equals("skirt_right") && front && x > 0.9 && x < 3.2 && y > 2 && y < 4.8 || part.equals("coat") && back && x > 4.6 && x < 7 && y > 6 && y < 9) {
               return noise(px / 2, py / 2, 3) > 0.7 && (px % 2 == 0) ? BONE : cloth(part.equals("coat") ? 0x5f6a4a : 0x7d3d31, px, py, seed);
            }
            return tail ? dusty(c, y, h, px, py, seed) : c;
         }
         case "right_cuff", "left_cuff":
            return shade(bristle(0xb6a78c, px, py, seed), 0.95); // fleece
         case "right_leg", "left_leg":
            return dusty(cloth(0x4b4a40, px, py, seed), y, 12, px, py, seed);
         case "right_boot", "left_boot":
            return wall && y < 1.3 ? bristle(0xb6a78c, px, py, seed) : boot(0x46331f, side, x, y, h, px, py, seed);
         case "belt": {
            int c = shade(0x9c8a63, px % 4 < 2 ? 1.05 : 0.8); // a rope
            return front && Math.hypot(x - 4.2, y - 1) < 0.9 ? shade(c, 1.15) : wall && y > 0.4 && y < 1.6 ? c : 0;
         }
         case "rag":
            return shade(0xe0dccf, 0.86 + 0.14 * Math.sin(x * 3 + y * 2) + 0.05 * noise(px, py, seed));
         case "handle":
            return 0;
         case "staff":
            return shade(0x6b4a2e, 0.75 + 0.3 * noise(px / 5, py / 5, seed) + 0.1 * soft(px, py, 3, seed));
         case "arm_iron":
            return iron(0x53575b, px, py, seed);
         case "lantern": {
            // it lies along the staff: its height runs along z
            double along = side == TOP || side == BOTTOM ? y : side == FRONT || side == BACK ? 2.5 : side == RIGHT ? x : w - x, across = side == TOP || side == BOTTOM ? x : side == FRONT || side == BACK ? x : y;
            if (side == FRONT || side == BACK) {
               return shade(0x3c3a38, 0.8 + 0.4 * noise(px, py, seed));
            }
            return along < 0.7 || along > 4.3 || across < 0.5 || across > 3.5 ? shade(0x3c3a38, 0.9 + 0.3 * noise(px, py, seed)) : mix(0xffc65a, 0xfff0b8, 1.0 - Math.hypot(across - 2, along - 2.5) * 0.6);
         }
         default:
            return fallback(part);
      }
   }

   static int knit(int c, double x, double y, int px, int py, int seed) {
      // little v's, two dots wide
      boolean v = (py + (px % 4 < 2 ? px % 2 : 1 - px % 2)) % 3 == 0;
      return shade(c, (v ? 0.76 : 1.02) + 0.1 * (soft(px, py, 6, seed) - 0.5));
   }

   // ---------------------------------------------------------------- the overseer: a tall hat, a good coat that was not his

   static int overseer(String part, int side, double x, double y, int w, int h, int px, int py, int seed) {
      int skin = 0xd3a58c, shadow = 0x8f5a4c, hair = 0xa8a198, coat = 0x5d2b33, trim = 0x2b2326;
      boolean front = side == FRONT, back = side == BACK, wall = side > BOTTOM;
      switch (part) {
         case "head": {
            if (front) {
               int c = face(new Face(skin, shadow, hair, 0x4f5f6e, 0.25, 0.42, 0x6b352c, 0.9, false), x, y, px, py);
               // one glass in the left eye, on a cord
               double glass = Math.hypot(x - 5.95, y - 4.3);
               return glass < 1.15 && glass > 0.95 ? shade(BRASS, 1.2) : glass <= 0.95 && y < 4.1 && x > 6.1 ? mix(c, 0xffffff, 0.45) : Math.abs(x - 7.0 - (y - 5.3) * 0.2) < 0.12 && y > 5.2 ? shade(BRASS, 0.8) : c;
            }
            return !wall ? skin(skin, px, py, 0.8) : back || y < 4 ? bristle(hair, px, py, seed) : cheek(skin, shadow, side, x, y, w, px, py);
         }
         case "hat":
            return 0;
         case "whiskers": {
            if (front) {
               double m = Math.abs(x - 4);
               return m > 2.35 || m > 0.5 && m < 2.0 && y > 0.35 && y < 0.85 ? m > 2.35 && y > 3.3 - (m - 2.35) ? 0 : bristle(hair, px, py, seed) : 0;
            }
            return wall && !back && y < 3.4 ? bristle(hair, px, py, seed) : 0;
         }
         case "brim": {
            double r = Math.hypot(x - 5, (y - 5) * 0.96);
            return !wall ? side == TOP ? shade(cloth(trim, px, py, 6), r > 4.6 ? 1.7 : 1.25) : shade(cloth(trim, px, py, 6), 0.8) : shade(trim, 1.5);
         }
         case "crown": {
            int c = shade(cloth(trim, px, py, seed), 1.3 + 0.35 * Math.max(0, Math.sin(x * 1.1 + side)));
            return wall && y > 5.4 && y < 7.0 ? y < 5.65 || y > 6.75 ? shade(coat, 0.8) : shade(cloth(coat, px, py, seed), 1.25) : wall && Math.hypot(x - 5.5, y - 2.3) < 1.0 && front ? shade(c, 0.7) : c;
         }
         case "body":
            return front && y < 2.2 && Math.abs(x - 4) < 1.3 ? shade(0xddd6c5, 1.0 - 0.2 * ((py + px) % 3 == 0 ? 1 : 0)) : cloth(0x8c7a4a, px, py, seed);
         case "coat": {
            int c = cloth(coat, px, py, seed);
            if (front) {
               double off = Math.abs(x - 4), open = 1.9 - y * 0.05;
               if (off < open) {
                  // neckcloth and a mustard waistcoat; the whistle's cord over it
                  double cord = Math.abs(off - (1.7 - y * 0.34));
                  return y < 2.2 && off < 1.0 ? 0 : cord < 0.14 && y < 4.6 ? 0x1c1817 : off < 0.1 ? shade(0x8c7a4a, 0.55) : Math.abs(x - 4.45) < 0.22 && y % 1.5 < 0.45 ? BRASS : shade(cloth(0x8c7a4a, px, py, seed), (px + py) % 6 == 0 ? 0.8 : 1.0);
               }
               int b = badge(x - 6.9, y - 3.0);
               return b != 0 ? b : off < open + 0.9 && y < 5.5 - off ? shade(trim, 1.5) : off < open + 0.2 ? shade(c, 0.55) : off > open + 0.5 && off < open + 0.85 && (y + 0.4) % 2.2 < 0.5 ? BRASS : c;
            }
            return back && Math.abs(x - 4) < 0.13 ? shade(c, 0.6) : back && y > 10 && Math.abs(Math.abs(x - 4) - 1.2) < 0.25 && y < 10.6 ? BRASS : c;
         }
         case "collar":
            return front && Math.abs(x - 4.5) < 2.3 - y * 0.2 || side == BOTTOM ? 0 : side == TOP ? y > 0.9 && y < 5.0 && x > 1 && x < 8 ? 0 : shade(trim, 1.5) : shade(cloth(trim, px, py, seed), y < 0.35 ? 2.0 : 1.4);
         case "right_arm", "left_arm":
            return side == BOTTOM || y > 9.7 && side != TOP ? shade(0xcfc8b8, 0.9 + 0.1 * noise(px, py, seed)) : side == TOP || y < 0.5 && wall ? shade(cloth(coat, px, py, seed), 1.1) : cloth(coat, px, py, seed);
         case "right_cuff", "left_cuff": {
            int c = cloth(trim, px, py, seed);
            return wall && (y < 0.35 || y > h - 0.35) ? shade(BRASS, 0.85) : wall && Math.hypot(x - 2, y - 2) < 0.4 ? BRASS : shade(c, 1.45);
         }
         case "skirt_right", "skirt_left", "skirt_back", "side_right", "side_left": {
            if (wall && y > h - 0.25 * soft(px, 0, 4, seed)) {
               return 0;
            }
            boolean in = front && part.equals("skirt_back") || back && !part.equals("skirt_back") && part.startsWith("skirt");
            int c = in ? shade(cloth(0x8c7a4a, px, py, seed), 0.6) : cloth(coat, px, py, seed);
            return dusty(wall && !in && y > h - 1.0 && y < h - 0.75 ? shade(BRASS, 0.75) : c, y, h, px, py, seed);
         }
         case "right_leg", "left_leg":
            return shade(cloth(0x57534d, px, py, seed), px % 5 == 0 ? 0.75 : 1.0);
         case "right_boot", "left_boot":
            return boot(0x211b19, side, x, y, h, px, py, seed);
         case "belt":
            return wall && Math.abs(x - w / 2.0) > 1.9 && front ? 0 : belt(0x211b19, side, x, y, px, py, seed);
         case "whistle":
            return shade(0xd8dee2, side == TOP ? 1.1 : side == BOTTOM ? 0.55 : px < 2 ? 1.1 : 0.8);
         case "ledger": {
            // pages at the edges, the binding outside
            boolean pages = side == BOTTOM || front && x > 0.3 && x < 1.7;
            return pages ? shade(0xd9cfb4, py % 2 == 0 ? 0.85 : 1.0) : wall && (y < 0.5 || y > h - 0.5) && (x < 0.6 || x > w - 0.6) ? BRASS : leather(0x2f4038, px, py, seed);
         }
         case "handle", "cane":
            return shade(0x2b1d16, 1.0 + 0.3 * noise(px / 4, py, seed));
         case "knob":
            return shade(0xc9ccd0, 0.8 + 0.4 * noise(px, py, seed));
         default:
            return fallback(part);
      }
   }

   // ---------------------------------------------------------------- the people on the chain

   static int captive(int look, String part, int side, double x, double y, int w, int h, int px, int py, int seed) {
      int[] skins = {0xd0a07e, 0xa8775a, 0xd9b294, 0x7d553f}, hairs = {0x5a3c26, 0x1f1a18, 0xa39a8e, 0x2b201c}, shirts = {0xa3987f, 0x7f8a86, 0x93775f, 0xb0a790}, legs = {0x4d463e, 0x5a4b3a, 0x42464a, 0x54503f};
      int skin = skins[look], shadow = shade(mix(skin, 0x8a4a38, 0.35), 0.72), hair = hairs[look], shirt = shirts[look];
      boolean front = side == FRONT, back = side == BACK, wall = side > BOTTOM;
      switch (part) {
         case "head": {
            int c = front ? face(new Face(skin, shadow, hair, 0x5f5243, -0.22, 0.46, mix(skin, 0x6b352c, 0.7), 1.2, false), x, y, px, py)
               : side == TOP || back && y < 6.5 || wall && y < 3.6 ? bristle(hair, px, py, seed) : wall && !back ? cheek(skin, shadow, side, x, y, w, px, py) : skin(skin, px, py, 0.8);
            if (front && look % 2 == 0 && y > 6.0 && (Math.abs(x - 4) > 1.3 || y > 7.0)) {
               c = mix(c, bristle(hair, px, py, 3), 0.55);
            }
            return mix(c, DUST, 0.75 * Math.max(0, soft(px, py, 7, seed + look) - 0.45)); // slate dust
         }
         case "hat": {
            double rag = 0.9 * noise(px / 2, look, seed) + 0.4;
            return side == BOTTOM ? 0 : side == TOP ? bristle(hair, px, py, seed) : front ? y < 1.0 + rag * 0.6 + (look == 1 ? 0.4 * Math.abs(x - 3) : 0) ? bristle(hair, px, py, seed) : 0 : y < (back ? look == 3 ? 8 : 6.2 : 3.2) + rag ? bristle(hair, px, py, seed) : 0;
         }
         case "body":
            return front && Math.abs(x - 4) < 1.5 - y * 0.5 ? skin(skin, px, py, 0.9) : cloth(shirt, px, py, seed);
         case "coat": {
            // a shirt with a hole or two, braces over it
            if (front && Math.abs(x - 4) < 1.4 - y * 0.5) {
               return 0;
            }
            int c = cloth(shirt, px, py, seed);
            if (wall && (front || back) && Math.abs(Math.abs(x - 4) - 2.3) < 0.35) {
               return leather(LEATHER, px, py, seed);
            }
            c = mix(c, DUST, 1.1 * Math.max(0, soft(px, py, 9, seed + look * 5) - 0.45));
            return shade(c, 1.0 - 0.6 * Math.max(0, 0.4 - soft(px, py, 8, seed + 40 + look)));
         }
         case "right_arm", "left_arm": {
            if (side == TOP || y < 4.6 && side != BOTTOM) {
               return y > 4.0 && wall ? shade(cloth(shirt, px, py, seed), 0.72) : cloth(shirt, px, py, seed);
            }
            return mix(skin(skin, px, py, 0.95), DUST, 0.45 * soft(px, py, 4, seed));
         }
         case "right_cuff", "left_cuff":
            return wall && y > 2.0 && y < 3.4 && look < 2 ? shade(cloth(LINEN, px, py, seed), py % 3 == 0 ? 0.75 : 1.0) : 0; // a rag about the wrist
         case "right_leg", "left_leg":
            return wall && part.equals("left_leg") && front && x > 0.8 && x < 3 && y > 3.2 && y < 5.4 ? cloth(LEATHER, px, py, seed) : dusty(cloth(legs[look], px, py, seed), y, 12, px, py, seed);
         case "right_boot", "left_boot":
            return boot(0x4a3a2a, side, x, y, h, px, py, seed);
         case "belt":
            return wall && y > 0.5 && y < 1.5 ? shade(0x9c8a63, px % 4 < 2 ? 1.05 : 0.8) : 0;
         case "shackle":
            return wall && y > 1.7 ? 0 : wall && Math.abs(x - 2) < 0.4 && front ? shade(IRON, 0.5) : iron(0x6a6f74, px, py, seed);
         default:
            return fallback(part);
      }
   }

   // ---------------------------------------------------------------- the Weigher

   static int weigher(String part, int side, double x, double y, int w, int h, int px, int py, int seed) {
      int skin = 0xb98468, shadow = 0x74432f, hair = 0x2c2420, hide = 0x4a3a30, slate = 0x3a4450;
      boolean front = side == FRONT, back = side == BACK, wall = side > BOTTOM;
      switch (part) {
         case "head": {
            if (front) {
               int c = face(new Face(skin, shadow, hair, 0x8b9a8a, 0.34, 0.36, 0x5d2c24, 1.3, false), x, y, px, py);
               c = mix(c, shadow, Math.clamp((3.5 - y) / 1.2, 0, 1) * 0.35);
               return y > 6.0 ? mix(c, hair, 0.4) : Math.abs(y - 2.2 - (x - 5) * 0.5) < 0.13 && x > 4.6 && x < 7 ? mix(c, 0xe0b8a4, 0.8) : c;
            }
            return !wall ? skin(skin, px, py, side == TOP ? 1.05 : 0.7) : back ? y > 5 && (y % 1.3) < 0.25 ? mix(skin(skin, px, py, 0.85), shadow, 0.6) : skin(skin, px, py, 0.9) : cheek(skin, shadow, side, x, y, w, px, py);
         }
         case "hat": {
            // a leather cap with a neck flap, a brass weight sewn on over the brow
            if (side == BOTTOM) {
               return 0;
            }
            int c = leather(hide, px, py, seed);
            double low = front ? 2.3 : back ? 7.0 : (side == RIGHT ? w - x : x) < 3.0 ? 2.6 : 6.4;
            if (side == TOP) {
               return Math.abs(x - 4) < 0.15 || Math.abs(y - 4) < 0.15 ? shade(c, 0.55) : c;
            }
            if (front && Math.hypot(x - 4, y - 1.2) < 0.95) {
               return shade(BRASS, Math.hypot(x - 4, y - 1.2) < 0.35 ? 0.55 : 1.1);
            }
            return y > low ? 0 : y > low - 0.4 ? shade(c, 1.45) : c;
         }
         case "jaw": {
            // a beard in three plaits, each with a bead
            double plait = (x + 0.67) % 2.67;
            if (wall && (front || back) && y > 1.8 && Math.abs(plait - 1.33) > 1.02) {
               return 0;
            }
            if (front && y < 0.75 && Math.abs(x - 4) < 1.4) {
               return shade(0x5d2c24, 1.0);
            }
            return front && y > 2.8 && y < 3.35 && Math.abs(plait - 1.33) < 0.75 ? BRASS : shade(bristle(hair, px, py, seed), (y * 1.6 + Math.abs(plait - 1.33)) % 1.0 < 0.25 ? 0.7 : 1.35);
         }
         case "body": {
            int c = cloth(0x8a7d68, px, py, seed);
            if (front || back) {
               // a harness of broad straps, an iron ring where they cross
               double a = Math.abs(x - 7) - (5.0 - y * 0.55);
               double ring = Math.hypot(x - 7, y - 5.2);
               if (front && y < 1.9 - Math.abs(x - 7) * 0.4) {
                  return skin(skin, px, py, 0.9);
               }
               if (ring < 1.5 && ring > 0.9) {
                  return iron(IRON, px, py, seed);
               }
               if (Math.abs(a) < 0.95 && ring >= 1.5) {
                  return Math.abs(a) > 0.75 ? shade(LEATHER, 0.45) : (y + 0.3) % 2.0 < 0.45 && Math.abs(a) < 0.25 ? BRASS : leather(LEATHER, px, py, seed);
               }
               return shade(c, 1.0 - 0.7 * Math.max(0, soft(px, py, 11, seed) - 0.45)); // sweat
            }
            return side == TOP ? cloth(0x8a7d68, px, py, seed) : Math.abs(x - w / 2.0) < 0.15 ? shade(c, 0.7) : c;
         }
         case "hump": {
            // a yoke of hide over the neck
            int c = bristle(0x5d4a38, px, py, seed);
            return wall && y > h - 0.9 * soft(px, 0, 3, seed) ? 0 : c;
         }
         case "belly": {
            int c = cloth(0x8a7d68, px, py, seed);
            if (front) {
               double off = Math.abs(x - 6.5), a = off - (2.6 + y * 0.5);
               if (Math.abs(a) < 0.9) {
                  return Math.abs(a) > 0.7 ? shade(LEATHER, 0.45) : leather(LEATHER, px, py, seed);
               }
               return off < 0.14 ? shade(c, 0.55) : off < 0.5 && y % 2.0 < 0.55 ? BONE : shade(c, 1.1 - off * 0.04 - Math.abs(y - 3.5) * 0.03);
            }
            return side == TOP ? shade(c, 0.78 + 0.07 * y) : shade(c, 0.9);
         }
         case "belt": {
            int c = leather(DARK, px, py, seed);
            if (front && Math.abs(x - 7) < 2.0) {
               return Math.abs(x - 7) > 1.5 || y < 0.5 || y > 2.5 ? shade(BRASS, 0.85 + 0.3 * noise(px, py, 1)) : Math.abs(x - 7) < 0.25 ? shade(BRASS, 0.9) : shade(c, 0.6);
            }
            // a little weight on every second hole
            double on = (x + 0.4) % 2.4;
            return wall && y > 0.9 && y < 2.4 && on < 0.9 ? shade(on < 0.2 || on > 0.7 ? IRON : BRASS, 0.9 + 0.2 * noise(px, py, 2)) : wall && (y < 0.3 || y > 2.7) ? shade(c, 1.5) : c;
         }
         case "apron", "apron_back": {
            if (wall && y > h - 0.7 * soft(px, 0, 4, seed)) {
               return 0;
            }
            int c = leather(hide, px, py, seed);
            return dusty(Math.abs(x - w / 2.0) > w / 2.0 - 0.45 && (front || back) ? shade(c, 1.4) : (x + 0.1) % 3.7 < 0.2 ? shade(c, 0.5) : c, y, h, px, py, seed);
         }
         case "right_arm", "left_arm": {
            if (side == TOP || y < 2.4 && side != BOTTOM) {
               return wall && y > 1.8 ? shade(0x8a7d68, 0.55) : cloth(0x8a7d68, px, py, seed); // the sleeves have been torn off
            }
            int s = skin(skin, px, py, 1.0);
            // muscle and hair, and on the left a tally pricked into the skin
            s = mix(s, shadow, 0.35 * Math.max(0, Math.sin(y * 0.9 + x * 0.5 - 1.0)) + (y > 13.2 && px % 5 == 0 ? 0.35 : 0));
            if (part.equals("left_arm") && side == LEFT && y > 3.4 && y < 5.8 && x > 0.8 && x < 4.2) {
               boolean stroke = px % 3 == 0 || Math.abs(y - 4.6 - (x - 2.5) * 0.5) < 0.16;
               return stroke ? mix(s, slate, 0.75) : s;
            }
            return noise(px, py / 3, seed + 5) > 0.86 ? mix(s, hair, 0.2) : s;
         }
         case "right_pad": {
            int c = iron(0x5d646b, px, py, seed);
            return wall && y > h - 0.8 ? shade(c, 0.6) : wall && y > 2.1 && y < 2.4 ? shade(c, 0.5) : wall && y > 2.5 && y < 3.1 && px % 6 < 2 ? shade(BRASS, 1.0) : side == TOP && Math.hypot(x - 3.5, y - 3.5) < 1.2 ? shade(c, 1.4) : c;
         }
         case "left_cuff", "right_cuff": {
            int c = leather(LEATHER, px, py, seed);
            return wall && (y < 0.5 || y > h - 0.5) ? iron(0x5d646b, px, py, seed) : wall && px % 6 == 2 && y > 1.6 && y < 2.3 ? BRASS : c;
         }
         case "right_leg", "left_leg":
            return dusty(cloth(slate, px, py, seed), y, h, px, py, seed);
         case "right_boot", "left_boot": {
            int c = leather(0x2f261f, px, py, seed);
            return front && y > 1.0 || side == TOP && y < 2.2 ? iron(0x6a6f74, px, py, seed) : wall && y > h - 0.5 ? shade(c, 0.5) : wall && y < 0.6 ? shade(c, 1.5) : mix(c, DUST, 0.4 * soft(px, py, 4, seed));
         }
         case "handle": {
            // the beam: iron, squared, a notch for every pound
            int c = iron(0x6d747b, px, py, seed);
            double along = side == TOP || side == BOTTOM ? y : x;
            return side == FRONT || side == BACK ? c : (side == TOP || side == BOTTOM ? Math.abs(x - 1) : Math.abs(y - 1)) > 0.7 ? shade(c, 1.35) : along % 1.0 < 0.26 && along > 1 && along < 23 ? along % 5.0 < 0.3 ? shade(BRASS, 1.15) : shade(c, 0.4) : c;
         }
         case "weight": {
            int c = shade(0x8f7238, 0.7 + 0.4 * soft(px, py, 7, seed));
            double edge = Math.min(Math.min(x, w - x), Math.min(y, h - y));
            if (edge < 0.45) {
               return shade(c, 1.4);
            }
            // a stamp on either flat side: a pair of scales
            if ((side == RIGHT || side == LEFT) && Math.abs(x - 3) < 1.9 && y > 1.8 && y < 5.4) {
               boolean line = Math.abs(x - 3) < 0.16 || Math.abs(y - 2.4) < 0.16 || Math.abs(Math.hypot(Math.abs(x - 3) - 1.4, y - 3.4) - 0.55) < 0.15 && y > 3.3;
               return line ? shade(c, 0.4) : c;
            }
            return soft(px, py, 4, seed + 2) > 0.75 ? mix(c, 0x4f6a58, 0.5) : c;
         }
         case "end":
            return shade(iron(0x6d747b, px, py, seed), px % 6 == 0 ? 0.6 : 1.1);
         case "hook": {
            if (side == RIGHT || side == LEFT) {
               double r = Math.hypot(x - 1.5, y - 3.4);
               return y < 2.2 && Math.abs(x - 1.5) < 0.35 || r < 1.5 && r > 0.8 && !(x < 1.3 && y < 3.6) ? iron(IRON, px, py, seed) : 0;
            }
            return 0;
         }
         case "pan_chain":
            return (side == RIGHT || side == LEFT) && (py / 3 % 2 == 0 ? Math.abs(x - 1.5) < 0.55 && Math.abs(x - 1.5) > 0.2 : Math.abs(x - 1.5) < 0.2) ? iron(IRON, px, py, seed) : 0;
         default:
            return fallback(part);
      }
   }
}
