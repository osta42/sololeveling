import com.huntercampaign.client.RuddockParts;

/**
 * Paints Ruddock with Tess's brushes. From the repo's root:
 *   javac -d campaign/build/skin campaign/src/main/java/com/huntercampaign/client/{Tess,Ruddock}Parts.java campaign/tools/{Tess,Ruddock}Skin.java
 *   java -cp campaign/build/skin RuddockSkin campaign/src/main/resources/assets/hunter_campaign/textures/entity/ruddock.png
 */
public final class RuddockSkin {
   static final int TOP = 0, BOTTOM = 1, RIGHT = 2, FRONT = 3, LEFT = 4, BACK = 5;
   static final int PALE = 0xc9a58c, GREY = 0x5f5a57, SLATE = 0x3a4450, LINING = 0x5a2f2b, SHIRT = 0x8f8674, BLACK = 0x26221f, BONE = 0xcfc3a4, BRASS = 0xb08d45, IRON = 0x8d949b;

   public static void main(String[] args) throws Exception {
      TessSkin.painter = RuddockSkin::color;
      TessSkin.sheet(RuddockParts.ALL, args[0]);
   }

   static int skin(int px, int py, double lit) {
      return TessSkin.shade(PALE, lit * (0.95 + 0.08 * TessSkin.soft(px, py, 6, 5)));
   }

   static int bristle(int px, int py, int seed) {
      return TessSkin.shade(GREY, 0.62 + 0.5 * TessSkin.noise(px, py / 2, seed) + 0.2 * TessSkin.soft(px, py, 5, seed));
   }

   static int color(String part, int side, double x, double y, int w, int h, int px, int py) {
      int seed = part.hashCode() * 31 + side;
      boolean front = side == FRONT, back = side == BACK, wall = side > BOTTOM;
      switch (part) {
         case "head":
            if (front) {
               return face(x, y, px, py);
            }
            if (side == TOP || back && y < 6.4 || wall && !back && y < 3.4) {
               return TessSkin.shade(bristle(px, py, seed), 0.9);
            }
            if (wall && !back) {
               double toFace = side == RIGHT ? w - x : x;
               // ears, and the beard along the jaw
               if (Math.hypot(toFace - 4.3, (y - 4.5) * 0.8) < 0.85) {
                  return TessSkin.mix(skin(px, py, 0.95), 0x8a5a48, Math.hypot(toFace - 4.3, y - 4.5) < 0.4 ? 0.5 : 0.1);
               }
               if (toFace < 4.0 && y > 5.4 + toFace * 0.1) {
                  return TessSkin.mix(skin(px, py, 0.9), bristle(px, py, seed), 0.75);
               }
            }
            return skin(px, py, side == BOTTOM ? 0.75 : 0.92);
         case "hat": {
            // cropped hair, thinning at the temples
            double rag = 0.5 * TessSkin.noise(px, 1, seed);
            if (side == BOTTOM) {
               return 0;
            }
            if (side == TOP) {
               return bristle(px, py, seed);
            }
            if (front) {
               double line = 1.0 + 0.55 * Math.cos((x - 4) * 1.5);
               return y < line - rag * 0.5 ? bristle(px, py, seed) : 0;
            }
            return y < (back ? 6.0 : 3.0) + rag ? bristle(px, py, seed) : 0;
         }
         case "body":
            if (front && Math.abs(x - 4) < 1.9 - y * 0.55 && y < 1.6) {
               return skin(px, py, 0.9);
            }
            return y > 9 ? TessSkin.cloth(BLACK, px, py, seed) : TessSkin.cloth(SHIRT, px, py, seed);
         case "coat": {
            int c = coat(px, py, seed);
            if (front) {
               double off = Math.abs(x - 4), open = 1.9 - y * 0.14;
               if (off < open) {
                  // a waistcoat with bone buttons
                  return y < 1.8 ? 0 : off < 0.24 && y % 1.6 < 0.5 ? BONE : off < 0.1 ? TessSkin.shade(BLACK, 0.7) : TessSkin.shade(TessSkin.cloth(0x4a3a30, px, py, seed), 1.0 - 0.2 * off / open);
               }
               return off < open + 0.7 ? TessSkin.shade(c, off > open + 0.55 ? 0.6 : 1.25) : y > 6.2 && y < 6.5 && off > 2.1 ? TessSkin.shade(c, 0.6) : c;
            }
            return back && Math.abs(x - 4) < 0.13 ? TessSkin.shade(c, 0.66) : wall && !back && Math.abs(x - w / 2.0) < 0.12 ? TessSkin.shade(c, 0.72) : c;
         }
         case "collar": {
            int c = coat(px, py, seed);
            if (side == TOP || side == BOTTOM) {
               return side == TOP && y > 0.9 && y < 5.0 && x > 1 && x < 8 ? TessSkin.shade(LINING, 0.55) : c;
            }
            if (front) {
               return Math.abs(x - 4.5) < 2.3 - y * 0.2 ? 0 : TessSkin.shade(c, 1.2);
            }
            return y < 0.35 ? TessSkin.shade(c, 1.35) : y > h - 0.4 ? TessSkin.shade(c, 0.65) : c;
         }
         case "right_arm", "left_arm":
            return side == BOTTOM || y > 9.7 && side != TOP ? skin(px, py, 0.92) : y > 4.6 && y < 6.2 && Math.sin(y * 7 + x * 1.6) > 0.72 ? TessSkin.shade(coat(px, py, seed), 0.8) : coat(px, py, seed);
         case "right_cuff": {
            int c = TessSkin.shade(coat(px, py, seed), 0.85);
            return !wall ? TessSkin.shade(c, 0.7) : y < 0.35 || y > h - 0.35 ? TessSkin.shade(c, 1.5) : front && Math.hypot(x - 2, y - 2) < 0.4 ? BRASS : c;
         }
         case "glove": {
            int c = TessSkin.leather(BLACK, px, py, seed);
            return wall && y < 0.6 ? TessSkin.shade(c, 1.6) : wall && y > 2.2 && px % 4 == 0 ? TessSkin.shade(c, 0.6) : c;
         }
         case "skirt_right", "skirt_left", "skirt_back", "side_right", "side_left": {
            if (side == TOP) {
               return coat(px, py, seed);
            }
            if (wall && y > h - 0.5 * TessSkin.soft(px, 0, 4, seed)) {
               return 0;
            }
            if (front && part.equals("skirt_back") || back && !part.equals("skirt_back") && part.startsWith("skirt")) {
               return TessSkin.shade(TessSkin.cloth(LINING, px, py, seed), 0.75);
            }
            int c = coat(px, py, seed);
            if (part.equals("skirt_back") && Math.abs(x - 4) < 0.15 && y > 1.5) {
               return TessSkin.shade(c, 0.5);
            }
            // stone dust from the pit up to the knee
            return TessSkin.mix(c, 0x9a9c9a, Math.clamp((y - h * 0.5) / (h * 0.5), 0, 1) * (0.2 + 0.7 * TessSkin.soft(px, py, 4, seed + 9)) * 0.55);
         }
         case "right_leg", "left_leg":
            return TessSkin.cloth(BLACK, px, py, seed);
         case "right_boot", "left_boot": {
            int c = TessSkin.leather(0x30261f, px, py, seed);
            if (!wall) {
               return c;
            }
            c = y < 0.7 ? TessSkin.shade(c, 1.45) : y > h - 0.5 ? TessSkin.shade(c, 0.5) : TessSkin.mix(c, 0x8f918f, Math.clamp((y - 3) / 2.5, 0, 1) * TessSkin.soft(px, py, 4, seed) * 0.6);
            return y > 2.2 && y < 2.7 ? front && x > 1.5 && x < 2.4 ? IRON : TessSkin.shade(c, 1.35) : c;
         }
         case "belt": {
            int c = TessSkin.leather(0x3a2c20, px, py, seed);
            if (front && x > 3.0 && x < 5.0) {
               return x < 3.35 || x > 4.65 || y < 0.35 || y > 1.65 ? TessSkin.shade(IRON, 0.85 + 0.3 * TessSkin.noise(px, py, 1)) : TessSkin.shade(c, 0.6);
            }
            return wall && (y < 0.25 || y > 1.75) ? TessSkin.shade(c, 1.35) : c;
         }
         case "tallies": {
            // notched sticks of bone and wood on a cord, one for each house
            int stick = px / 3;
            if (!wall) {
               return TessSkin.shade(BONE, 0.7);
            }
            if (px % 3 == 2 && (front || back)) {
               return 0;
            }
            if (y > 3.2 + 1.8 * TessSkin.noise(stick, 0, 9)) {
               return 0;
            }
            int c = TessSkin.noise(stick, 1, 4) > 0.45 ? TessSkin.shade(BONE, 0.9 + 0.2 * TessSkin.noise(px, py, seed)) : TessSkin.leather(0x7a5636, px, py, seed);
            return y < 0.5 ? TessSkin.shade(0x4a3424, 1.0) : py % 3 == 0 ? TessSkin.shade(c, 0.45) : c;
         }
         case "weight": {
            // the steelyard's weight: brass, rubbed bright along its edge
            int c = TessSkin.shade(BRASS, 0.72 + 0.35 * TessSkin.soft(px, py, 5, seed));
            return wall && y < 1.1 ? (Math.abs(x - 1.5) < 0.5 ? TessSkin.shade(IRON, 0.7) : 0) : wall && (x < 0.3 || x > w - 0.3) ? TessSkin.shade(c, 1.35) : wall && y > 2.3 && y < 2.55 ? TessSkin.shade(c, 0.55) : c;
         }
         case "handle":
            return (px + py) % 3 == 0 ? TessSkin.shade(BLACK, 1.5) : TessSkin.shade(BLACK, 0.95);
         case "guard":
            return TessSkin.shade(IRON, (wall && (x < 0.3 || y < 0.3) ? 0.95 : 0.6) + 0.15 * TessSkin.noise(px, py, seed));
         case "blade": {
            // on its sides the length runs along x, the edge lies at the bottom
            if (side == RIGHT || side == LEFT) {
               double tip = side == RIGHT ? w - x : x;
               if (tip < 1.3 && y < 1.3 - tip) {
                  return 0;
               }
               double wear = TessSkin.noise(px, 0, 3) > 0.9 ? -0.25 : 0;
               return TessSkin.shade(IRON, y > 1.55 ? 1.5 + wear : y < 0.3 ? 0.55 : 0.78 + 0.12 * TessSkin.soft(px * 0.5, py, 3, seed) + (y > 1.4 ? -0.15 : 0));
            }
            return TessSkin.shade(IRON, side == BOTTOM ? 1.45 : 0.7);
         }
         default:
            return 0xff00ff;
      }
   }

   static int coat(int px, int py, int seed) {
      int c = TessSkin.cloth(SLATE, px, py, seed);
      return (px + 2 * py) % 9 == 0 ? TessSkin.shade(c, 0.88) : c; // a twill
   }

   static int face(double x, double y, int px, int py) {
      int c = skin(px, py, 1.0);
      double m = Math.abs(x - 4);
      // hollow cheeks, a heavy brow, tired under the eyes
      c = TessSkin.mix(c, 0x86604e, Math.clamp((m - 2.3) / 1.6, 0, 1) * 0.55 + Math.clamp(0.45 - Math.hypot(m - 2.6, (y - 5.7) * 0.8) * 0.45, 0, 1));
      c = TessSkin.mix(c, 0x7a5546, Math.clamp((1.6 - y) / 1.5, 0, 1) * 0.35);
      if (y > 1.9 && y < 2.15 && m < 2.0 && TessSkin.noise(px / 3, 7, 7) > 0.25) {
         c = TessSkin.shade(c, 0.86); // lines on his forehead
      }
      double ex = m - 1.95, ey = y - 4.3;
      if (Math.abs(ex) < 0.86 && ey > -0.38 && ey < 0.4) {
         if (ey < -0.14) {
            return 0x2a1e1a;
         }
         double iris = x < 4 ? x - 2.15 : x - 5.85;
         // pale eyes
         return Math.abs(iris) < 0.36 ? Math.abs(iris) < 0.13 ? 0x10100f : 0xa9bcc4 : 0xd9d2c8;
      }
      if (Math.abs(ex) < 0.9 && ey >= 0.4 && ey < 0.85) {
         return TessSkin.mix(c, 0x6d4a4c, 0.55);
      }
      double by = ey + 0.78 + (m - 1.1) * 0.12;
      if (m > 0.75 && m < 3.05 && Math.abs(by) < 0.25) {
         return TessSkin.shade(GREY, 0.55 + 0.3 * TessSkin.noise(px, py, 2));
      }
      // a nose broken once
      double ridge = 4.0 + (y > 4.5 ? 0.22 : -0.05);
      if (y > 3.8 && y < 5.7 && x > ridge - 0.55 && x < ridge - 0.25) {
         return TessSkin.mix(c, 0x86604e, 0.55);
      }
      if (y > 5.5 && y < 5.82 && Math.abs(x - 4.1) < 0.62) {
         return TessSkin.mix(c, 0x6b4638, 0.65);
      }
      // the mouth, straight, in a short grey beard
      if (m < 1.15 && Math.abs(y - 6.72) < 0.13) {
         return 0x5d3028;
      }
      double beard = y > 6.1 && m < 1.7 && y < 6.5 ? 0.7 : y > 6.95 ? 0.85 : m > 1.35 && y > 5.9 + (4 - m) * 0.25 ? 0.72 : 0;
      if (beard > 0) {
         return TessSkin.mix(c, bristle(px, py, 3), beard * (0.7 + 0.3 * TessSkin.noise(px, py, 8)));
      }
      // a scar through the left brow
      return Math.abs(x - 6.3 - (y - 3.6) * 0.2) < 0.13 && y > 2.5 && y < 5.5 ? TessSkin.mix(c, 0xe8cdbf, 0.8) : c;
   }
}
