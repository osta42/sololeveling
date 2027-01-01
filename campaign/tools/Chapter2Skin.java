import com.huntercampaign.client.Chapter2Parts;
import com.huntercampaign.client.TessParts;
import java.awt.image.BufferedImage;

/**
 * Paints the straw people of chapter 2 and the Lodger with Tess's brushes: bash campaign/tools/chapter2-paint.sh
 */
public final class Chapter2Skin {
   static final int TOP = 0, BOTTOM = 1, RIGHT = 2, FRONT = 3, LEFT = 4, BACK = 5;
   static final int STRAW = 0xcfa64e, DEEP = 0x8a6426, SACK = 0xc2a878, CHINA = 0xe9ecec, RIM = 0x34609c, BLUE = 0x2f5f9e, IRON = 0x9ba3aa, TWINE = 0x5a4326;
   /** Shirt, over, trousers or skirt, hat: what the village wore on a Sunday. The sixth is the man in the field. */
   static final int[][] WEAR = {{0xe4dccb, 0x4a3b34, 0x3d3a40, 0x2f2b2a}, {0xd9c6a8, 0x7d2f3c, 0x7d2f3c, 0xd8c9a2}, {0xe8e4da, 0x2f4a60, 0x4c4a48, 0x54483c}, {0xe2d4be, 0x55703f, 0x55703f, 0xcfae62},
      {0xd6cdb8, 0x6c5840, 0x55493c, 0x6a5438}, {0xa8977a, 0x6b6250, 0x5b5346, 0xb8934a}};
   static int wear;

   public static void main(String[] args) throws Exception {
      for (wear = 0; wear < WEAR.length; wear++) {
         sheet(Chapter2Skin::straw, Chapter2Parts.STRAW, args[0] + "/straw" + wear + ".png");
      }
      sheet(Chapter2Skin::lodger, Chapter2Parts.LODGER, args[0] + "/lodger.png");
   }

   private static void sheet(TessSkin.Painter painter, java.util.List<TessParts.Part> parts, String out) throws Exception {
      TessSkin.img = new BufferedImage(TessParts.W * TessSkin.K, TessParts.H * TessSkin.K, BufferedImage.TYPE_INT_ARGB);
      TessSkin.painter = painter;
      TessSkin.sheet(parts, out);
   }

   /** Stalks: each its own gold, dark between them, now and then a green or a broken one. */
   static int stalks(int px, int py, int seed, boolean across) {
      int a = across ? py : px, b = across ? px : py;
      int lean = (int)(Math.floor(b / 9.0 + TessSkin.noise(a / 3, 7, seed) * 4)) % 2;
      double tone = TessSkin.noise(a + lean, b / 17, seed), gap = TessSkin.noise(a + lean, b / 23, seed + 3);
      if (gap < 0.2) {
         return TessSkin.shade(DEEP, 0.55 + 0.5 * tone);
      }
      int c = gap > 0.94 ? 0x9a9a4a : tone > 0.86 ? 0xefd486 : STRAW;
      return TessSkin.shade(c, 0.72 + 0.38 * tone + 0.12 * (TessSkin.soft(px, py, 9, seed) - 0.5));
   }

   /** Tied twice, and open below: stalks of different length. */
   static int bundle(int side, double y, int w, int h, int px, int py, int seed, double tie) {
      if (side <= 1) {
         return TessSkin.shade(stalks(px, py, seed, false), side == BOTTOM ? 0.55 : 0.9);
      }
      if (y > h - 1.3 * TessSkin.noise(px, 2, seed) && TessSkin.noise(px, 2, seed) > 0.25) {
         return 0;
      }
      return Math.abs(y - tie) < 0.3 ? TessSkin.shade(TWINE, (px + py) % 3 == 0 ? 1.4 : 0.9) : stalks(px, py, seed, false);
   }

   static int ragged(int c, double y, int h, int px, int seed, double deep) {
      return y > h - deep * (TessSkin.noise(px / 2, 5, seed) * 0.6 + TessSkin.soft(px, 0, 5, seed) * 0.5) ? 0 : c;
   }

   static int straw(String part, int side, double x, double y, int w, int h, int px, int py) {
      int seed = part.hashCode() * 31 + side + wear * 977, shirt = WEAR[wear][0], over = WEAR[wear][1], legs = WEAR[wear][2], hat = WEAR[wear][3];
      boolean front = side == FRONT, wall = side > BOTTOM, field = wear == 5;
      switch (part) {
         case "head": {
            // a flour sack, gathered at the neck; no face, only the folds where one might be
            double fold = Math.sin(x * 2.3 + Math.sin(y * 0.9 + side) * 1.3) * 0.5 + 0.5;
            int c = TessSkin.shade(SACK, 0.80 + 0.14 * fold + 0.16 * TessSkin.soft(px, py, 6, seed) + ((px ^ py) & 1) * 0.035);
            if (front) {
               double eyes = Math.min(Math.hypot(x - 2.5, (y - 3.9) * 1.25), Math.hypot(x - 5.5, (y - 3.9) * 1.25));
               c = TessSkin.shade(c, 1.0 - 0.30 * Math.max(0, 1 - eyes / 1.15) - 0.16 * Math.max(0, 1 - Math.hypot((x - 4) * 0.5, y - 6.0) / 0.6));
               if (Math.abs(x - 4.05 - 0.12 * Math.sin(y * 3)) < 0.11 && y > 1.1 && y < 7) {
                  c = TessSkin.shade(TWINE, 1.2); // the seam, sewn up with coarse thread
               } else if (Math.abs(x - 4) < 0.5 && py % 5 == 0 && y > 1.1 && y < 7) {
                  c = TessSkin.shade(TWINE, 1.0);
               }
            }
            return wall && y > 6.9 ? TessSkin.shade(TWINE, 0.9 + 0.3 * ((px + py) % 2)) : c;
         }
         case "ruff", "right_foot", "left_foot", "right_hand", "left_hand":
            return bundle(side, y, w, h, px, py, seed, part.equals("ruff") ? -1 : 0.7);
         case "brim":
         case "crown": {
            if (field || wear == 1 || wear == 3) { // plaited straw
               int c = TessSkin.shade(hat, 0.82 + 0.3 * (((px / 2 + py / 2) & 1) == 0 ? 0.3 : 0.75) + 0.1 * TessSkin.soft(px, py, 5, seed));
               return part.equals("crown") && wall && y > 2.6 ? TessSkin.cloth(over, px, py, seed) : part.equals("brim") && !wall && Math.hypot(x - 6, y - 6) > 6.4 - 0.5 * TessSkin.noise(px / 2, py / 2, 3) ? 0 : c;
            }
            int c = TessSkin.cloth(hat, px, py, seed);
            return part.equals("crown") && wall && y > 2.9 ? TessSkin.shade(c, 0.6) : part.equals("brim") && !wall && Math.hypot(x - 6, y - 6) > 6.0 ? 0 : c;
         }
         case "body":
            return front && Math.abs(x - 4) < 1.1 && y < 2.2 ? stalks(px, py, seed, false) : TessSkin.cloth(shirt, px, py, seed);
         case "coat": {
            int c = TessSkin.cloth(over, px, py, seed);
            if (front) {
               double off = Math.abs(x - 4), open = wear % 2 == 1 ? 1.3 - y * 0.3 : 1.7 - y * 0.06;
               if (off < open) {
                  return 0;
               }
               if (off < open + 0.35) {
                  return TessSkin.shade(c, 1.28);
               }
               if (wear % 2 == 0 && Math.abs(x - 6.2) < 0.9 && Math.abs(y - 8.3) < 0.14) {
                  return TessSkin.shade(c, 0.55);
               }
            }
            // straw that has worked its way out at the seams
            return wall && TessSkin.soft(px, py, 5, seed + 11) > 0.83 ? stalks(px, py, seed, false) : ragged(c, y, h, px, seed, 0.6);
         }
         case "right_arm", "left_arm":
            return ragged(TessSkin.cloth(wear % 2 == 1 ? shirt : over, px, py, seed), y, side == TOP || side == BOTTOM ? 99 : h, px, seed, 1.0);
         case "right_leg", "left_leg": {
            int c = TessSkin.cloth(wear % 2 == 1 ? 0xcdbfa4 : legs, px, py, seed);
            return front && part.startsWith("left") && TessSkin.in(x, 0.8, 3) && TessSkin.in(y, 3.2, 5.2) ? TessSkin.shade(TessSkin.cloth(0x8a7350, px, py, seed), x < 1.0 || x > 2.8 || y < 3.4 || y > 5 ? 0.7 : 1.0) : wall ? ragged(c, y, h, px, seed, 1.0) : c;
         }
         case "skirt": {
            int c = TessSkin.cloth(legs, px, py, seed);
            double pleat = Math.sin(x * 3.1 + side) * 0.5 + 0.5;
            c = TessSkin.shade(c, 0.82 + 0.26 * pleat);
            if (front && Math.abs(x - 4.5) < 2.7 && y < 8) { // an apron
               return Math.abs(x - 4.5) > 2.45 || y > 7.7 ? 0xcfc8b6 : TessSkin.cloth(0xe6e0d2, px, py, seed);
            }
            return side == BOTTOM ? 0 : wall && TessSkin.in(y, 8.7, 9.0) ? TessSkin.shade(c, 1.4) : c;
         }
         case "plate":
            return plate(side, x, y, w, h, px, py, 3.45);
         case "scarf", "scarf_tail":
            return lodger(part, side, x, y, w, h, px, py);
         default:
            return 0xff00ff;
      }
   }

   /** White, with a blue rim and a hair crack in the glaze. */
   static int plate(int side, double x, double y, int w, int h, int px, int py, double big) {
      if (side != FRONT && side != BACK) {
         return Math.abs((side <= 1 ? x : y) - (side <= 1 ? w : h) / 2.0) < big * 0.55 ? TessSkin.shade(CHINA, 0.9) : 0;
      }
      double dx = x - w / 2.0, dy = y - h / 2.0, r = Math.hypot(dx, dy) / big;
      if (r > 1.0) {
         return 0;
      }
      double lit = 0.94 + 0.05 * TessSkin.soft(px, py, 8, 3) + 0.05 * (-dx - dy) / big;
      if (r > 0.955) {
         return TessSkin.shade(CHINA, lit * 0.86);
      }
      if (r > 0.84) {
         return TessSkin.shade(RIM, lit * 1.05);
      }
      double turn = Math.atan2(dy, dx);
      if (side == FRONT && r > 0.70 && r < 0.82 && Math.sin(turn * (big > 4 ? 14 : 9)) > 0.45) {
         return TessSkin.shade(RIM, lit * 1.25); // little leaves all the way round
      }
      if (Math.abs(r - 0.64) < 0.03) {
         return TessSkin.shade(CHINA, lit * 0.82);
      }
      if (big > 4 && side == FRONT) {
         double crack = Math.abs(dx - 1.2 - 0.5 * Math.sin(dy * 1.7) - dy * 0.35);
         if (crack < 0.11 && dy < 1.5) {
            return TessSkin.shade(0x6f675c, 1.0);
         }
      }
      return TessSkin.shade(CHINA, lit * (r < 0.62 ? 0.97 : 1.03));
   }

   static int lodger(String part, int side, double x, double y, int w, int h, int px, int py) {
      int seed = part.hashCode() * 31 + side;
      boolean front = side == FRONT, back = side == BACK, wall = side > BOTTOM;
      switch (part) {
         case "body":
            return wall && y > 6.6 && y < 7.2 ? TessSkin.shade(TWINE, 0.9 + 0.4 * ((px + py) % 2)) : stalks(px, py, seed, false);
         case "coat": {
            // a man's black Sunday coat, too short, and torn open by what is in it
            int c = TessSkin.cloth(0x3b353c, px, py, seed);
            if (front) {
               double off = Math.abs(x - 5.5), open = 1.4 + 0.5 * Math.sin(y * 0.8) + 0.16 * y;
               if (off < open) {
                  return 0;
               }
               if (off < open + 0.4) {
                  return TessSkin.shade(c, 1.45);
               }
               if (x > 7.6 && TessSkin.in(y, 3.1, 3.4)) {
                  return 0xd8d2c4; // the corner of a handkerchief
               }
            }
            if (back && TessSkin.in(x, 2, 6.4) && TessSkin.in(y, 5, 9.6)) { // let out with a piece of somebody's frock
               boolean rim = x < 2.25 || x > 6.15 || y < 5.25 || y > 9.35;
               return rim ? TessSkin.shade(0xd8cfb8, px % 2 == 0 ? 1 : 0.5) : flowers(px, py, 0x9c4450);
            }
            if (wall && TessSkin.soft(px, py, 6, seed + 11) > 0.8) {
               return stalks(px, py, seed, false);
            }
            return wall ? ragged(c, y, h, px, seed, 2.2) : c;
         }
         case "skirt": {
            // five people's Sunday best, sewn side by side
            if (side == BOTTOM) {
               return 0;
            }
            int n = (int)Math.floor((x + side * 3.7 + 0.25 * Math.sin(y * 2)) / 3.1);
            int c = switch (Math.floorMod(n, 5)) {
               case 0 -> flowers(px, py, 0x46608a);
               case 1 -> (px / 3 + py / 3) % 2 == 0 ? TessSkin.cloth(0xb7a27c, px, py, seed) : TessSkin.cloth(0x8c6b4a, px, py, seed);
               case 2 -> TessSkin.cloth(0xe3dccb, px, py, seed);
               case 3 -> px % 6 < 2 ? TessSkin.cloth(0xd9cdb2, px, py, seed) : TessSkin.cloth(0x7a3340, px, py, seed);
               default -> TessSkin.cloth(0x566b45, px, py, seed);
            };
            double seam = Math.abs((x + side * 3.7 + 0.25 * Math.sin(y * 2)) / 3.1 - n);
            c = seam < 0.06 ? py % 3 == 0 ? 0xd8cfb8 : TessSkin.shade(c, 0.5) : TessSkin.shade(c, 0.9 + 0.12 * Math.sin(x * 2.1));
            return ragged(c, y, h, px + n * 7, seed + n, n % 2 == 0 ? 3.2 : 1.0);
         }
         case "sleeve":
            return ragged(TessSkin.in(y, 5.6, 6.0) ? 0xe9dfc8 : TessSkin.cloth(0xc49a3a, px, py, seed), y, h, px, seed, 0.9); // a child's, empty
         case "scarf": {
            double fold = Math.sin(y * 3.6 + Math.sin(x * 0.9 + side) * 1.1);
            int c = TessSkin.shade(TessSkin.cloth(BLUE, px, py, seed), 0.96 + 0.18 * fold);
            return wall && Math.sin(x * 5) > 0.93 && Math.sin(y * 5) > 0.5 ? 0xe8ecef : c;
         }
         case "scarf_tail": {
            if (wall && y > h - 1.1 && px % 3 == 2) {
               return 0;
            }
            int c = TessSkin.cloth(BLUE, px, py, seed);
            return wall && (TessSkin.in(y, h - 3.0, h - 2.5) || TessSkin.in(y, h - 2.0, h - 1.75)) ? 0xe8ecef : TessSkin.shade(c, 0.95 + 0.1 * Math.sin(x * 4));
         }
         case "head":
            return wall && y > 6.8 ? TessSkin.shade(TWINE, 0.9 + 0.4 * ((px + py) % 2)) : stalks(px, py, seed, false);
         case "straw_top": {
            double mid = Math.abs(x - w / 2.0), tall = 4.8 - mid * 0.55;
            return y > h - 1 || h - y < tall * (0.35 + 0.75 * TessSkin.noise(px, 1, 9)) && TessSkin.noise(px, 4, 9) > 0.3 ? stalks(px, py, seed, false) : 0;
         }
         case "plate":
            return plate(side, x, y, w, h, px, py, 5.45);
         case "dish": {
            if (wall) {
               return Math.abs(x - w / 2.0) < 2.2 ? CHINA : 0;
            }
            return plate(FRONT, x, y, w, h, px, py, 3.95);
         }
         case "right_arm", "left_arm": {
            int c = part.startsWith("right") ? TessSkin.cloth(0x3b353c, px, py, seed) : TessSkin.cloth(0xe3dccb, px, py, seed);
            return wall ? ragged(c, y, h, px, seed, 3.0) == 0 ? stalks(px, py, seed, false) : c : stalks(px, py, seed, false);
         }
         case "right_fore", "left_fore", "right_shin", "left_shin":
            return wall && (Math.abs(y - 1.5) < 0.25 || Math.abs(y - h + 1.6) < 0.25) ? TessSkin.shade(TWINE, 0.9 + 0.4 * ((px + py) % 2)) : stalks(px, py, seed, false);
         case "right_hand", "left_hand", "right_foot", "left_foot":
            return bundle(side, y, w, h, px, py, seed, 0.5);
         case "forks", "spoons": {
            // five to a hand: a fork, a spoon, a fork
            int n = (int)Math.floor(x / 1.67);
            double off = Math.abs(x - n * 1.67 - 0.83), end = h - 0.4 - (n == 1 ? 0 : 1.1);
            boolean spoon = part.equals("spoons") == (n != 1);
            int c = TessSkin.shade(IRON, 0.85 + 0.35 * TessSkin.noise(px, py / 4, seed));
            if (y > end) {
               return 0;
            }
            if (y < end - 2.6) {
               return off < 0.2 ? c : 0;
            }
            if (spoon) {
               double dy = (y - end + 1.3) / 1.35;
               return Math.hypot(off / 0.66, dy) < 1 ? Math.hypot(off / 0.4, dy / 0.66) < 1 ? TessSkin.shade(c, 0.72) : TessSkin.shade(c, 1.1) : 0;
            }
            return y < end - 1.8 ? off < 0.66 ? c : 0 : Math.abs(off - 0.52) < 0.15 || off < 0.13 ? c : 0;
         }
         case "right_leg", "left_leg": {
            int c = part.startsWith("right") ? TessSkin.cloth(0x5b5346, px, py, seed) : px % 6 < 1 ? TessSkin.cloth(0xa89a7c, px, py, seed) : TessSkin.cloth(0x46505c, px, py, seed);
            return wall ? ragged(c, y, h, px, seed, 2.0) : c;
         }
         default:
            return 0xff00ff;
      }
   }

   private static int flowers(int px, int py, int ground) {
      int cx = Math.floorMod(px + py / 7 * 3, 7), cy = Math.floorMod(py, 7), d = Math.abs(cx - 3) + Math.abs(cy - 3);
      return d == 0 ? 0xe6c35a : d == 1 ? 0xeee6d6 : TessSkin.cloth(ground, px, py, 5);
   }
}
