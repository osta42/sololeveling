import com.huntercampaign.chapters.Chapter5Looks;
import com.huntercampaign.client.Chapter5Parts;
import com.huntercampaign.client.TessParts.Box;
import com.huntercampaign.client.TessParts.Part;
import com.huntercampaign.people.Look;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

/** Paints everybody of chapter 5 into textures/entity/c5: bash campaign/tools/Chapter5.sh */
public final class Chapter5Skin {
   static final int K = 4, TOP = 0, BOTTOM = 1, RIGHT = 2, FRONT = 3, LEFT = 4, BACK = 5;
   static final int WOOD = 0x9a744a, BRASS = 0xc39a46, LEATHER = 0x6a4428;

   interface Brush {
      /** ARGB; 0: nothing there. */
      int at(String part, int side, double x, double y, int w, int h, int px, int py);
   }

   public static void main(String[] a) throws Exception {
      Chapter5Looks.init();
      File to = new File(a[0]);
      to.mkdirs();
      for (String who : Chapter5Looks.EVERY) {
         ImageIO.write(who.equals("ivo") ? ivo() : FolkSkin.paint(Look.of(who)), "png", new File(to, who.replace("c5_", "") + ".png"));
      }
      ImageIO.write(bird(), "png", new File(to, "answers.png"));
      ImageIO.write(glow(), "png", new File(to, "answers_glow.png"));
   }

   // ---------------------------------------------------------------- brushes

   static void sheet(BufferedImage img, Chapter5Parts.Sheet sheet, boolean light, Brush brush) {
      for (Part part : sheet.parts()) {
         Box b = part.box();
         if (b == null) {
            continue;
         }
         int w = b.w(), h = b.h(), d = b.d(), u = b.u(), v = b.v();
         face(img, part.name(), TOP, u + d, v, w, d, light, brush);
         face(img, part.name(), BOTTOM, u + d + w, v, w, d, light, brush);
         face(img, part.name(), RIGHT, u, v + d, d, h, light, brush);
         face(img, part.name(), FRONT, u + d, v + d, w, h, light, brush);
         face(img, part.name(), LEFT, u + d + w, v + d, d, h, light, brush);
         face(img, part.name(), BACK, u + d + w + d, v + d, w, h, light, brush);
      }
   }

   static void face(BufferedImage img, String part, int side, int u, int v, int w, int h, boolean light, Brush brush) {
      for (int py = 0; py < h * K; py++) {
         for (int px = 0; px < w * K; px++) {
            double x = (px + 0.5) / K, y = (py + 0.5) / K;
            int c = brush.at(part, side, x, y, w, h, px, py);
            if (c == 0) {
               continue;
            }
            if (light) {
               double lit = side == TOP ? 1.07 : side == BOTTOM ? 0.66 : side == FRONT ? 1.0 : side == BACK ? 0.94 : 0.9;
               if (side > BOTTOM && w > 2 && Math.min(x, w - x) < 0.3) {
                  lit *= 0.9;
               }
               c = TessSkin.shade(c & 0xFFFFFF, lit);
            }
            img.setRGB(u * K + px, v * K + py, (c >>> 24 == 0 ? 0xFF000000 : c & 0xFF000000) | c & 0xFFFFFF);
         }
      }
   }

   static int shade(int c, double f) {
      return TessSkin.shade(c, f);
   }

   static int mix(int a, int b, double f) {
      return TessSkin.mix(a, b, Math.clamp(f, 0, 1));
   }

   static double soft(double x, double y, double cell, int seed) {
      return TessSkin.soft(x, y, cell, seed);
   }

   static double noise(int x, int y, int seed) {
      return TessSkin.noise(x, y, seed);
   }

   static boolean in(double v, double a, double b) {
      return v >= a && v < b;
   }

   // ---------------------------------------------------------------- Ivo

   static BufferedImage ivo() {
      Chapter5Parts.Sheet sheet = Chapter5Parts.ivo();
      Look l = Look.of("ivo");
      BufferedImage base = FolkSkin.paint(l), img = new BufferedImage(sheet.w() * K, sheet.h() * K, BufferedImage.TYPE_INT_ARGB);
      img.getGraphics().drawImage(base, 0, 0, null);
      sheet(img, sheet, true, (part, side, x, y, w, h, px, py) -> {
         int seed = part.hashCode() * 31 + side;
         boolean wall = side > BOTTOM;
         switch (part) {
            case "head":
               return side == FRONT ? ivoFace(x, y, px, py) : 0;
            case "fringe", "tuft": {
               if (side == BOTTOM) {
                  return 0;
               }
               double rag = soft(px, 0, 3, seed);
               return wall && (part.equals("fringe") ? y > 0.7 + 1.3 * rag * (1 - 0.1 * x) : y < 1.5 * rag) ? 0 : TessSkin.hair(px, py, seed, false);
            }
            case "nose":
               return shade(TessSkin.skin(px, py, seed, 1.0), side == BOTTOM ? 0.9 : y > h - 0.6 ? 0.93 : 1.04);
            case "spoon", "spoon_bowl": {
               int c = shade(WOOD, 0.9 + 0.2 * soft(px, py * 5, 4, seed));
               return part.equals("spoon_bowl") && wall && in(x, 0.5, w - 0.5) && in(y, 0.5, h - 0.5) ? shade(c, 0.72) : c;
            }
            case "lapel_right", "lapel_left": {
               boolean outer = part.endsWith("right") ? x < (y - 1.2) * 0.34 : x > w - (y - 1.2) * 0.34;
               return wall && outer && y > 1.2 ? 0 : shade(TessSkin.cloth(l.over, px, py, seed), y > h - 0.4 ? 0.8 : 1.12);
            }
            case "badge": {
               // the post's horn, rubbed bright by a thumb
               double r = Math.hypot(x - 1, y - 1);
               return side != FRONT ? shade(BRASS, 0.7) : r > 1.0 ? 0 : r > 0.72 ? shade(BRASS, 0.7) : Math.abs(r - 0.42) < 0.14 ? shade(BRASS, 1.35) : BRASS;
            }
            case "strap": {
               if (!wall) {
                  return side == TOP && x < 2.2 ? 0 : side == TOP && in(x, 5.1, 6.3) ? TessSkin.leather(LEATHER, px, py, seed) : 0;
               }
               double off = side == FRONT ? x - (6.1 - y * 0.56) : side == BACK ? x - (2.0 + y * 0.56) : 9;
               if (Math.abs(off) > 0.55) {
                  return 0;
               }
               return Math.abs(off) > 0.4 ? shade(TessSkin.leather(LEATHER, px, py, seed), 0.6) : side == FRONT && in(y, 3.1, 4.0) ? shade(BRASS, 0.95) : TessSkin.leather(LEATHER, px, py, seed);
            }
            case "bag", "flap": {
               int c = TessSkin.leather(part.equals("flap") ? 0x7a5230 : 0x6e4a2c, px, py, seed);
               boolean out = part.equals("flap") && side == RIGHT;
               if (out && Math.hypot(x - w / 2.0, y - h + 0.7) < 0.42) {
                  return BRASS;
               }
               return wall && (y > h - 0.3 || y < 0.25) ? shade(c, 0.66) : wall && in(y, h - 0.75, h - 0.55) && px % 3 != 0 ? shade(c, 1.3) : c;
            }
            case "towel": {
               int c = TessSkin.cloth(0xb7b09c, px, py, seed);
               return wall && y > h - 0.5 * soft(px, 0, 3, seed) ? 0 : wall && in(y, 4.2, 4.7) ? mix(c, 0x7c4a42, 0.7) : mix(c, 0x6a5a3c, 0.4 * soft(px, py, 4, seed));
            }
            default:
               return 0;
         }
      });
      return img;
   }

   /** Tess's face, two years older and thinner: hollow cheeks, stubble, tired eyes, and the lines of somebody who laughs for others. */
   static int ivoFace(double x, double y, int px, int py) {
      double m = Math.abs(x - 4);
      // her own, but the eyes, the brows and the mouth are his
      double ex = m - 1.95, ey = y - 4.4;
      int c = TessSkin.face(x, 2.9 - Math.max(0, 2.9 - y), px, py); // the forehead's tone
      c = TessSkin.skin(px, py, 78, 1.0);
      c = mix(c, 0xa8694c, Math.clamp((m - 2.6) / 1.5, 0, 1) * 0.4);
      c = mix(c, 0x8a5238, Math.clamp((1.9 - y) / 1.4, 0, 1) * 0.5);
      c = mix(c, 0x98583f, Math.max(0, 0.42 - Math.hypot((m - 2.9) * 0.9, (y - 6.0) * 0.55) * 0.42)); // hollow under the cheekbone
      c = mix(c, 0xc8705a, Math.max(0, 0.26 - Math.hypot((m - 2.2) * 0.8, y - 5.2) * 0.34));
      if (Math.abs(ex) < 0.88 && ey > -0.42 && ey < 0.45) {
         if (ey < -0.16) {
            return 0x2c1812;
         }
         double iris = x < 4 ? x - 2.1 : x - 5.9;
         if (Math.abs(iris) < 0.38) {
            return Math.abs(iris) < 0.13 && ey < 0.25 ? 0x14120f : ey < 0.05 ? 0x4e6a58 : 0x7d9a78;
         }
         return ey > 0.22 ? mix(c, 0x8a5238, 0.45) : ex > 0.6 ? 0xc4bab0 : 0xe2d9ce;
      }
      if (Math.abs(ex) < 1.0 && in(ey, -0.72, -0.42)) {
         return mix(c, 0x8a5238, 0.45); // heavy lids
      }
      if (Math.abs(ex + 0.1) < 0.85 && in(ey, 0.55, 0.95)) {
         return mix(c, 0x7c5566, 0.34); // two years of short nights
      }
      if (ex > 0.95 && ex < 1.5 && Math.abs(Math.abs(ey + 0.05) - (ex - 0.9) * 0.55) < 0.12) {
         return mix(c, 0x94553c, 0.5); // crow's feet
      }
      // the right brow is the one that goes up: her mirror
      double by = ey + (x < 4 ? 1.34 : 1.02) - (m - 1.1) * 0.06;
      if (in(m, 0.95, 3.0) && Math.abs(by) < 0.24) {
         return shade(0x6e3520, 0.68);
      }
      if (in(y, 4.1, 5.7) && in(x, 3.4, 3.65)) {
         return mix(c, 0xa8694c, 0.35);
      }
      // the mouth, the other corner up, and the line beside it
      double my = y - 6.72 + (x < 3.5 ? (3.5 - x) * 0.34 : 0);
      if (m < 1.1 && Math.abs(my) < 0.14) {
         return 0x74382e;
      }
      if (m < 0.75 && in(my, 0.14, 0.4)) {
         return mix(c, 0xb25a4c, 0.5);
      }
      if (Math.abs(m - 1.55 - (y - 5.9) * 0.22) < 0.1 && in(y, 5.6, 6.9)) {
         return mix(c, 0x94553c, 0.4);
      }
      // stubble, redder than the hair
      double beard = Math.max(Math.clamp((y - 6.3) / 0.9, 0, 1), Math.clamp((m - 2.9) / 0.6, 0, 1) * Math.clamp((y - 4.9) / 0.8, 0, 1));
      if (in(y, 6.05, 6.5) && m < 1.3) {
         beard = Math.max(beard, 0.7);
      }
      c = mix(c, 0x7d4630, beard * (0.3 + 0.34 * noise(px, py, 21)));
      if (in(y, 4.95, 5.65) && in(m, 0.7, 2.9) && noise(px, py, 12) > 0.9) {
         return mix(c, 0x96563a, 0.5);
      }
      return c;
   }

   // ---------------------------------------------------------------- what answers

   static final int DOWN = 0x6d7368, BACKS = 0x474e45, PALE = 0xa7a592, LEG = 0x454d40, BEAK = 0x94896a, REED = 0x97925f, SKIN = 0xa98a7c;

   /** Rows of feathers that lie over each other like slates, each with its shaft; long: how much longer than wide. */
   static int feather(int c, double x, double y, double size, double tall, int seed) {
      int row = (int)Math.floor(y / tall);
      double fx = x / size + (row % 2 == 0 ? 0 : 0.5) + 0.25 * soft(row * 3.0, 0, 1, seed), fy = y / tall - row;
      int col = (int)Math.floor(fx);
      double u = fx - col - 0.5, tip = 1.0 - 2.1 * u * u;
      double own = 0.84 + 0.32 * noise(col, row, seed);
      int out = shade(c, own * (0.8 + 0.36 * fy));
      if (fy > tip) {
         out = shade(c, 0.58); // the shade of the one above on the row below
      } else if (fy > tip - 0.16) {
         out = shade(out, 1.2); // a worn, pale edge
      } else if (Math.abs(u) < 0.05) {
         out = shade(out, 1.26); // the shaft
      } else if (((int)Math.floor((fy * 9 + Math.abs(u) * 9))) % 3 == 0) {
         out = shade(out, 0.92); // barbs
      }
      return out;
   }

   /** Long rags that end in points, each at its own length. */
   static boolean ragged(double x, double y, double h, double wide, double deep, int seed) {
      int i = (int)Math.floor(x / wide);
      double u = Math.abs(x / wide - i - 0.5) * 2, end = h - deep * noise(i, 7, seed) - wide * 1.6 * u;
      return y > end;
   }

   static int wet(int c, double amount, int px, int py, int seed) {
      c = mix(c, 0x2b3129, amount);
      return noise(px, py, seed + 40) > 0.965 && amount > 0.3 ? mix(c, 0x8fa39a, 0.5) : c;
   }

   static BufferedImage bird() {
      Chapter5Parts.Sheet s = Chapter5Parts.bird();
      BufferedImage img = new BufferedImage(s.w() * K, s.h() * K, BufferedImage.TYPE_INT_ARGB);
      sheet(img, s, true, Chapter5Skin::birdAt);
      return img;
   }

   static int birdAt(String part, int side, double x, double y, int w, int h, int px, int py) {
      int seed = part.hashCode() * 31 + side;
      boolean wall = side > BOTTOM;
      String p = part.startsWith("right_") ? part.substring(6) : part.startsWith("left_") ? part.substring(5) : part;
      switch (p) {
         case "body", "rump", "hump": {
            int c = side == TOP || p.equals("hump") ? BACKS : side == BOTTOM ? PALE : mix(BACKS, DOWN, Math.clamp(y / h * 1.3, 0, 1));
            c = feather(c, x, y, 2.6, 2.3, seed);
            return wall && !p.equals("rump") ? moss(c, x, h - y, 0.0, px, py, seed) : moss(c, x, 2, 0.35, px, py, seed);
         }
         case "belly":
            return feather(mix(DOWN, PALE, 0.75), x, y, 2.0, 1.8, seed);
         case "breast":
            return feather(mix(DOWN, PALE, side == FRONT ? 0.55 : 0.2), x, y, 2.0, 2.0, seed);
         case "breast_rag", "breast_rag2", "neck_rag": {
            if (!wall || ragged(x, y, h, 1.5, h * 0.45, seed % 97)) {
               return 0;
            }
            return wet(feather(mix(DOWN, PALE, p.equals("neck_rag") ? 0.35 : 0.6), x, y, 1.5, 3.4, seed % 97), 0.45 * Math.clamp((y - h * 0.5) / h, 0, 1), px, py, seed);
         }
         case "thigh":
            return feather(mix(BACKS, DOWN, 0.6), x, y, 1.9, 2.0, seed);
         case "thigh_rag":
            return !wall || ragged(x, y, h, 1.3, 4.5, seed) ? 0 : feather(mix(BACKS, DOWN, 0.45), x, y, 1.3, 2.6, seed);
         case "tail_mid", "tail_right", "tail_left": {
            if (wall && side != FRONT && side != BACK) {
               return shade(BACKS, 0.7);
            }
            // long plumes, seen from above: the tip is at the far end
            double far = side == TOP ? h - y : y;
            if (!wall && ragged(x, far, h, 2.0, 5, seed % 31)) {
               return 0;
            }
            double u = x / 2.0 - Math.floor(x / 2.0) - 0.5;
            int c = shade(BACKS, 0.85 + 0.3 * noise((int)Math.floor(x / 2.0), 1, 5));
            c = Math.abs(u) < 0.08 ? shade(c, 1.4) : Math.abs(u) > 0.42 ? shade(c, 0.6) : ((int)(far * 3 + Math.abs(u) * 6)) % 3 == 0 ? shade(c, 0.88) : c;
            return Math.floor(far / 3.4) % 2 == 0 ? shade(c, 1.16) : c;
         }
         case "wing": {
            int c = feather(mix(BACKS, DOWN, 0.2 + 0.3 * y / h), x, y, 3.0, 3.4, seed);
            return moss(c, x, y, -0.05, px, py, seed);
         }
         case "wing_rag": {
            if (!wall || ragged(x, y, h, 2.2, 6, seed % 53)) {
               return 0;
            }
            double u = x / 2.2 - Math.floor(x / 2.2) - 0.5;
            int c = shade(mix(BACKS, DOWN, 0.25), 0.8 + 0.34 * noise((int)Math.floor(x / 2.2), 3, seed % 53));
            c = Math.abs(u) < 0.07 ? shade(c, 1.45) : Math.abs(u) > 0.43 ? shade(c, 0.58) : ((int)(y * 3 + Math.abs(u) * 7)) % 3 == 0 ? shade(c, 0.86) : c;
            return Math.floor(y / 2.7) % 2 == 0 ? shade(c, 1.13) : c;
         }
         case "wing_tip": {
            double far = side == RIGHT ? x : w - x; // which end is behind
            far = side == LEFT ? x : w - x;
            if (wall && far > w - 1.0 - 7.0 * Math.abs(y / h - 0.5) - 2.5 * noise((int)(y * 1.4), 2, 9)) {
               return 0;
            }
            return shade(feather(BACKS, x, y, 2.6, 2.4, seed), 0.9);
         }
         case "shank", "foot": {
            // rings of horn, and what the water leaves
            double ring = y * 1.15 % 1.0;
            int c = shade(LEG, 0.85 + 0.25 * soft(px, py, 4, seed));
            c = ring < 0.2 ? shade(c, 0.66) : ring < 0.4 ? shade(c, 1.18) : c;
            if (p.equals("foot")) {
               double water = y - 10 - 3 * soft(px, 0, 3, seed);
               c = mix(c, 0x394a2e, Math.clamp(water / 6, 0, 1) * (0.35 + 0.5 * soft(px, py, 3, seed + 2)));
               c = wet(c, Math.clamp(water / 14, 0, 0.55), px, py, seed);
            }
            return c;
         }
         case "knee":
            return shade(mix(LEG, 0x8a8468, 0.3), 0.8 + 0.35 * soft(px, py, 3, seed) - (Math.hypot(x - 2.5, y - 2.5) > 2.6 ? 0.2 : 0));
         case "toe_a", "toe_b", "toe_c", "toe_d": {
            double far = side == TOP ? y : side == BOTTOM ? h - y : 5;
            return !wall && far < 2.2 ? 0x23221d : shade(mix(LEG, 0x394a2e, 0.35), 0.8 + 0.3 * soft(px, py, 3, seed) - (!wall && (y * 0.9) % 1.0 < 0.22 ? 0.25 : 0));
         }
         case "neck1":
            return feather(mix(DOWN, PALE, side == FRONT ? 0.4 : 0.05), x, y, 1.7, 1.9, seed);
         case "neck2":
            return feather(mix(DOWN, PALE, side == FRONT ? 0.35 : 0.0), x, y, 1.5, 1.6, seed);
         case "neck3": {
            // it thins out upwards: bare, folded skin between the last feathers
            int skin = folds(x, y, px, py, seed);
            return noise((int)(x * 1.3), (int)(y * 0.9), seed) < (y / h) * 0.9 + 0.1 ? feather(shade(DOWN, 0.95), x, y, 1.4, 1.5, seed) : skin;
         }
         case "neck4":
            return folds(x, y, px, py, seed);
         case "head": {
            int c = folds(x, y * 1.3, px, py, seed);
            if (side == TOP || wall && y < 1.6 + 0.8 * soft(px, 0, 4, seed) && side != FRONT) {
               return feather(BACKS, x, y, 1.2, 1.4, seed);
            }
            if (side == RIGHT || side == LEFT) {
               // where eyes were, long ago: the lids have grown together
               double ex = (side == RIGHT ? w - x : x) - 3.2, ey = y - 3.1;
               double r = Math.hypot(ex * 0.8, ey);
               if (r < 1.55) {
                  double seam = ey - 0.16 * Math.sin(ex * 2.2) - 0.12 * ex * ex;
                  return Math.abs(seam) < 0.16 ? 0x3a2622 : r > 1.3 ? shade(c, 0.7) : mix(shade(c, 1.15), 0xc9b9ab, 0.35);
               }
            }
            return c;
         }
         case "crest", "crest_right", "crest_left": {
            if (!wall || side == FRONT || side == BACK) {
               return 0;
            }
            double far = side == LEFT ? x : w - x, up = p.equals("crest") ? h - y : Math.abs(y - h / 2.0) * 2;
            double end = w - 3.5 * noise((int)(up * 1.6), 4, 3) - up * (p.equals("crest") ? 0.5 : 0.9);
            if (far > end || p.equals("crest") && up > 2.5 + far * 0.55) {
               return 0;
            }
            return shade(mix(BACKS, 0x2d2f2b, 0.4), 0.8 + 0.4 * noise(px / 2, py / 2 + (int)(up * 2), 4));
         }
         case "beak", "beak_tip", "jaw", "jaw_tip": {
            double along = side == TOP ? h - y : side == BOTTOM ? y : side == RIGHT ? x : side == LEFT ? w - x : 0; // 0 at the face? tip at far end
            double far = (side == TOP ? 1 - y / h : side == BOTTOM ? y / h : side == RIGHT ? 1 - x / w : side == LEFT ? x / w : 0.5);
            far = 1 - far;
            boolean tip = p.endsWith("tip");
            int c = mix(BEAK, 0x35322a, tip ? 0.45 + 0.5 * (1 - far) : 0.45 * (1 - far));
            c = shade(c, 0.84 + 0.28 * soft(along * 1.2, y * 9, 2, seed) + 0.08 * (noise(px, py, seed) - 0.5));
            if (wall && (p.equals("beak") || p.equals("beak_tip")) && y > h - 0.45) {
               return shade(c, 0.5); // the slit
            }
            if (p.equals("beak") && (side == RIGHT || side == LEFT) && in(far * w, w - 3.6, w - 1.6) && in(y, 0.8, 1.25)) {
               return 0x1d1a16; // a nostril
            }
            // old scratches from stone
            return noise(px / 5, py, seed + 9) > 0.93 ? shade(c, 1.25) : c;
         }
         case "pouch": {
            double vein = Math.abs(Math.sin(x * 1.5 + 2.5 * soft(px, py, 7, seed)) * Math.cos(y * 0.9 + 2 * soft(py, px, 6, seed)));
            int c = mix(SKIN, 0xc9a08c, soft(px, py, 8, seed));
            return shade(vein < 0.13 ? mix(c, 0x7b3f44, 0.6) : c, 0.9 + 0.1 * soft(px, py, 3, seed));
         }
         case "rope": {
            double tw = ((x + y * 1.6) * 0.9) % 1.0;
            return !wall ? 0 : ragged(x, y, h, 0.8, 0.5, seed) ? 0 : shade(0x9c8558, tw < 0.25 ? 0.6 : 0.85 + 0.3 * tw);
         }
         case "bell_a1", "bell_a2", "bell_b1", "bell_b2", "bell_c1", "bell_c2": {
            int metal = p.startsWith("bell_b") ? 0xa9803a : 0x8a7a5c;
            double rust = soft(px, py, 4, seed);
            int c = shade(mix(metal, 0x7a4526, rust > 0.6 ? 0.7 : 0.15), 0.85 + 0.3 * (1 - Math.abs(x / w - 0.35)));
            return side == BOTTOM ? (Math.hypot(x - w / 2.0, y - h / 2.0) < 0.6 ? 0x6b6257 : 0x17130f) : wall && p.endsWith("2") && y > h - 0.5 ? shade(c, 1.3) : p.endsWith("1") && in(y, 0.9, 1.2) ? shade(c, 0.6) : c;
         }
         case "horn": {
            // a post horn: one turn of brass tube
            if (side != RIGHT && side != LEFT) {
               return 0;
            }
            double r = Math.hypot(x - w / 2.0, y - h / 2.0 - 0.0);
            return in(r, 2.7, 4.2) ? shade(mix(BRASS, 0x4f7a62, 0.55 * soft(px, py, 4, seed)), 1.25 - Math.abs(r - 3.3) * 0.6) : 0;
         }
         case "horn_bell":
            return side == BACK ? (Math.hypot(x - 2, y - 2) < 1.3 ? 0x1d150c : shade(BRASS, 1.2)) : shade(mix(BRASS, 0x4f7a62, 0.4 * soft(px, py, 4, seed)), 1.05);
         case "horn_cord", "lace", "lamp_cord":
            return shade(0x6d5a3c, 0.8 + 0.4 * ((y * 1.7) % 1.0));
         case "boot1", "boot1_toe", "boot2", "boot2_toe": {
            int c = TessSkin.leather(p.startsWith("boot1") ? 0x5d3f2a : 0x4c3a30, px, py, seed);
            return side == TOP && !p.endsWith("toe") ? 0x17110c : wall && y > h - 0.5 ? shade(c, 0.5) : wall && y < 0.6 && !p.endsWith("toe") ? shade(c, 1.35) : mix(c, 0x6d7a5c, 0.35 * soft(px, py, 4, seed + 1));
         }
         case "lamp": {
            boolean bar = x < 0.55 || x > w - 0.55 || y < 0.6 || y > h - 0.6;
            return !wall || bar ? shade(0x3b3d3c, 0.9 + 0.3 * noise(px, py, seed)) : mix(0xd9a25a, 0x5e5138, soft(px, py, 5, seed));
         }
         case "lamp_lid":
            return shade(0x3b3d3c, 0.8 + 0.3 * noise(px, py, seed));
         case "ribbon": {
            if (!wall || ragged(x, y, h, 1.5, 3, seed % 13)) {
               return 0;
            }
            return wet(shade(TessSkin.cloth(0x9a5148, px, py, 3), 0.92 + 0.1 * Math.sin(y * 1.4)), 0.3 * y / h, px, py, seed);
         }
         default:
            if (p.startsWith("reed")) {
               return reeds(side, x, y, w, h, px, py, seed % 71);
            }
            return 0xff00ff;
      }
   }

   static int moss(int c, double x, double down, double more, int px, int py, int seed) {
      double m = soft(px, py, 9, seed + 77) + more - Math.max(0, down) * 0.0;
      return m > 0.72 ? mix(c, 0x5d6f38, 0.6 * Math.clamp((m - 0.72) * 6, 0, 1) * (0.6 + 0.6 * noise(px, py, seed))) : c;
   }

   static int folds(double x, double y, int px, int py, int seed) {
      double f = Math.sin(y * 3.4 + Math.sin(x * 1.3 + seed) * 0.9 + 1.5 * soft(px, py, 7, seed));
      int c = mix(SKIN, 0x6f6a5e, 0.45 + 0.25 * soft(px, py, 8, seed + 3));
      return shade(c, 0.9 + 0.13 * f + 0.05 * (noise(px, py, seed) - 0.5));
   }

   /** It has stood so long in the reeds that they grow on it. */
   static int reeds(int side, double x, double y, int w, int h, int px, int py, int seed) {
      if (side != FRONT && side != BACK) {
         return 0;
      }
      double best = 9;
      int which = 0;
      for (int i = 0; i < w * 2; i++) {
         double root = (i + 0.5) / 2.0 + 0.3 * (noise(i, 1, seed) - 0.5), tall = h * (0.45 + 0.55 * noise(i, 2, seed)), bend = (noise(i, 3, seed) - 0.5) * 3.2;
         double up = h - y;
         if (up > tall) {
            continue;
         }
         double at = root + bend * (up / h) * (up / h), thick = 0.28 * (1 - 0.7 * up / tall);
         if (noise(i, 5, seed) > 0.8 && up > tall - 3.0) {
            thick = up > tall - 0.8 ? 0.1 : 0.5; // a bulrush
         }
         double off = Math.abs(x - at);
         if (off < thick && off < best) {
            best = off;
            which = i + (thick == 0.5 ? 1000 : 0);
         }
      }
      return best > 8 ? 0 : which >= 1000 ? shade(0x5b3f28, 0.9 + 0.3 * noise(px, py, seed)) : shade(mix(REED, 0x5f6b3c, noise(which, 8, seed)), 0.75 + 0.35 * noise(which, 9, seed) + 0.1 * (h - y) / h);
   }

   /** What shines by itself: the throat when it speaks, and the lamp it carries. Drawn over the rest, as light. */
   static BufferedImage glow() {
      Chapter5Parts.Sheet s = Chapter5Parts.bird();
      BufferedImage img = new BufferedImage(s.w() * K, s.h() * K, BufferedImage.TYPE_INT_ARGB);
      sheet(img, s, false, (part, side, x, y, w, h, px, py) -> {
         int seed = part.hashCode() * 31 + side;
         if (part.equals("pouch")) {
            double vein = Math.abs(Math.sin(x * 1.5 + 2.5 * soft(px, py, 7, seed)) * Math.cos(y * 0.9 + 2 * soft(py, px, 6, seed)));
            double mid = 1 - Math.hypot((x - w / 2.0) / w, (y - h / 2.0) / h) * 1.1;
            return 0xFF000000 | shade(vein < 0.13 ? 0xc0392f : 0xffb46a, Math.clamp(0.35 + 0.75 * mid, 0, 1));
         }
         if (part.equals("neck4") && side == FRONT && y > 3) {
            return 0xFF000000 | shade(0xc96a3a, 0.45 * (1 - Math.abs(x - 2.5) / 3.0));
         }
         if (part.equals("lamp") && side > BOTTOM && in(x, 0.6, w - 0.6) && in(y, 0.7, h - 0.7)) {
            return 0xFF000000 | shade(0xffd08a, 0.55 + 0.45 * (1 - Math.hypot(x - 2, y - 3) / 3));
         }
         return 0;
      });
      return img;
   }
}
