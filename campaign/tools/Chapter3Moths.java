import com.huntercampaign.client.Chapter3Parts;
import com.huntercampaign.client.FolkPose;
import com.huntercampaign.client.TessParts.Box;
import com.huntercampaign.client.TessParts.Part;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.imageio.ImageIO;

/**
 * Paints the moths of Madder (see Chapter3.sh). Motley's wings are a quilt: patches of every cloth it ever ate, each with a
 * weave of its own, sewn together with dark thread; after a vat they are all of that vat's colour, and in the end of none.
 */
public final class Chapter3Moths {
   static final int K = 4, TOP = 0, BOTTOM = 1, RIGHT = 2, FRONT = 3, LEFT = 4, BACK = 5;
   private static final int THREAD = 0x3b2a26;
   private static final int[] QUILT = {0xa82733, 0x2f5f95, 0xd9a52c, 0x4f7d3f, 0x8a3f6d, 0xcf6a2c, 0x2f8a86, 0xe3d6b4, 0x5b3a63, 0xb5472f, 0x7f9fc2, 0x86722f};
   private static final int[] RED = {0xa31d2b, 0xc5332f, 0x7c1524, 0xd8583a, 0xb02a48, 0x8f2a1c, 0xe07a5a}, YELLOW = {0xe0aa22, 0xf0c73e, 0xc4871c, 0xf3da7a, 0xd99c38, 0xb97a14, 0xe9bd55},
      BLUE = {0x28508f, 0x3b6fb3, 0x1d3a6e, 0x5f93c9, 0x2a6a94, 0x324a9c, 0x8ab4da}, CLEAR = {0xefece6, 0xe7e4de, 0xf5f3ee, 0xdfdcd6, 0xece8e1};

   public static void main(String[] a) throws Exception {
      if (a[0].equals("view")) {
         view(a[1]);
         return;
      }
      for (String who : new String[] {"vat_moth", "vat_moth_fed", "vat_moth_ash", "bolt_eater", "bolt_eater_stripes", "bolt_eater_rings", "bolt_eater_waves", "motley", "motley_red", "motley_yellow", "motley_blue", "motley_clear"}) {
         ImageIO.write(paint(who), "png", new File(a[0], who + ".png"));
      }
   }

   /** The same moth after what happened to it in the lofts: fed on lamplight, under ashes, or with a bolt's pattern on its wings. */
   private static int changed(int c, String how, String part, int px, int py, int w, int h) {
      boolean wing = part.startsWith("fore") || part.startsWith("hind");
      double out = (part.endsWith("right") ? w * K - px : px) / (double)K, back = (h * K - py) / (double)K;
      double lum = ((c >> 16 & 255) + (c >> 8 & 255) + (c & 255)) / 765.0;
      return switch (how) {
         case "fed" -> TessSkin.mix(c, TessSkin.shade(0xffc23a, 0.45 + 0.7 * lum), wing ? 0.35 + 0.5 * Math.min(1, out / 14) : 0.4);
         case "ash" -> TessSkin.mix(c, TessSkin.shade(0x3a3734, 0.6 + 0.7 * TessSkin.noise(px / 2, py / 2, 7)), 0.55 + 0.4 * TessSkin.soft(px, py, 9, 21));
         default -> {
            if (!wing) {
               yield c;
            }
            int pale = TessSkin.cloth(0xe9e5e4, px, py, 12), dark = TessSkin.cloth(0x3f3a42, px, py, 13);
            boolean on = switch (how) {
               case "stripes" -> Math.floorMod((int)Math.floor(out / 2.3), 2) == 0;
               case "rings" -> {
                  double r = Math.hypot(out - (part.startsWith("fore") ? 15 : 10.5), back - (part.startsWith("fore") ? 7.5 : 9.5));
                  yield r < 1.3 || r > 2.9 && r < 4.5 || r > 6.2 && r < 7.6;
               }
               default -> Math.floorMod((int)Math.floor((back + 1.1 * Math.sin(out * 0.95)) / 1.9), 2) == 0;
            };
            yield TessSkin.shade(on ? dark : pale, 0.72 + 0.34 * Math.min(1, out / 8));
         }
      };
   }

   static BufferedImage paint(String name) {
      int cut = name.startsWith("vat_moth_") ? 9 : name.startsWith("bolt_eater_") ? 11 : 0;
      String who = cut == 0 ? name : name.substring(0, cut - 1);
      if (cut > 0) {
         BufferedImage img = paint(who);
         for (Part part : Chapter3Parts.MOTH) {
            Box b = part.box();
            for (int py = b.v() * K; py < (b.v() + b.d() + b.h()) * K; py++) {
               for (int px = b.u() * K; px < (b.u() + 2 * (b.w() + b.d())) * K; px++) {
                  int c = px < 0 || px >= img.getWidth() || py >= img.getHeight() ? 0 : img.getRGB(px, py);
                  if (c >>> 24 != 0) {
                     // a wing is one flat sheet: where on it, whichever side
                     int x = Math.floorMod(px - (b.u() + b.d()) * K, Math.max(1, b.w() * K)), y = py - b.v() * K;
                     img.setRGB(px, py, 0xFF000000 | changed(c & 0xFFFFFF, name.substring(cut), part.name(), x, y, b.w(), b.h() == 0 ? b.d() : b.h()));
                  }
               }
            }
         }
         return img;
      }
      BufferedImage img = new BufferedImage(Chapter3Parts.W * K, Chapter3Parts.H * K, BufferedImage.TYPE_INT_ARGB);
      for (Part part : Chapter3Parts.MOTH) {
         Box b = part.box();
         int w = b.w(), h = b.h(), d = b.d(), u = b.u(), v = b.v();
         face(img, who, part.name(), TOP, u + d, v, w, d);
         face(img, who, part.name(), BOTTOM, u + d + w, v, w, d);
         face(img, who, part.name(), RIGHT, u, v + d, d, h);
         face(img, who, part.name(), FRONT, u + d, v + d, w, h);
         face(img, who, part.name(), LEFT, u + d + w, v + d, d, h);
         face(img, who, part.name(), BACK, u + d + w + d, v + d, w, h);
      }
      return img;
   }

   private static void face(BufferedImage img, String who, String part, int side, int u, int v, int w, int h) {
      for (int py = 0; py < h * K; py++) {
         for (int px = 0; px < w * K; px++) {
            int c = color(who, part, side, (px + 0.5) / K, (py + 0.5) / K, w, h, px, py);
            if (c != 0) {
               double lit = part.startsWith("fore") || part.startsWith("hind") ? side == TOP ? 1.0 : 0.86 : side == TOP ? 1.06 : side == BOTTOM ? 0.74 : side == FRONT ? 1.0 : 0.92;
               img.setRGB(u * K + px, v * K + py, 0xFF000000 | TessSkin.shade(c & 0xFFFFFF, lit));
            }
         }
      }
   }

   private static boolean motley(String who) {
      return who.startsWith("motley");
   }

   private static int color(String who, String part, int side, double x, double y, int w, int h, int px, int py) {
      int seed = part.hashCode() * 31 + side;
      int fur = switch (who) {
         case "vat_moth" -> 0xe9e5dc;
         case "bolt_eater" -> 0xd8cdb8;
         case "motley" -> 0x6d5347;
         case "motley_red" -> 0x5e2a26;
         case "motley_yellow" -> 0x8a6a34;
         case "motley_blue" -> 0x33405c;
         default -> 0xe2ded7;
      };
      if (part.startsWith("fore") || part.startsWith("hind")) {
         // v runs from the back edge (0) to the front; out from the body whichever wing it is
         double out = part.endsWith("right") ? w - x : x, back = h - y;
         return part.startsWith("fore") ? wing(who, true, out / w, back / h, out, back, px, py) : wing(who, false, out / w, back / h, out, back, px, py);
      }
      if (part.startsWith("eye")) {
         double gx = x - w * 0.5 + 0.3, gy = y - h * 0.5 + 0.5, glint = gx * gx + gy * gy;
         boolean net = (px + py) % 3 == 0;
         int e = who.equals("vat_moth") ? 0x2c2a30 : who.equals("motley_clear") ? 0xb9b4c0 : 0x1d1620;
         return glint < 0.14 ? 0xf3f0ff : TessSkin.shade(e, net ? 1.5 : 0.95 + 0.4 * (1 - y / h));
      }
      if (part.startsWith("feeler")) {
         // a comb: one rib and teeth to both sides, shorter towards the tip
         double mid = part.endsWith("right") ? 5.0 - (12 - y) * 0.16 : 1.0 + (12 - y) * 0.16, off = Math.abs(x - mid), up = (12 - y) / 12;
         double tooth = (0.6 + 2.6 * Math.sin(Math.PI * Math.min(1, up * 0.9 + 0.12)));
         int c = motley(who) ? 0x8a6a45 : 0xc9bea6;
         if (who.equals("motley_clear")) {
            c = 0xe3dfd8;
         }
         return off < 0.2 ? TessSkin.shade(c, 0.7) : off < tooth && Math.floorMod((int)Math.floor(y * 4 + off * 1.4), 3) == 0 ? TessSkin.shade(c, 0.9 + 0.25 * up) : 0;
      }
      if (part.equals("tongue") || part.equals("coil")) {
         return TessSkin.shade(motley(who) && !who.equals("motley_clear") ? 0x3c2a2c : 0x8a8078, 0.85 + 0.25 * (py % 3 == 0 ? 0 : 1));
      }
      if (part.startsWith("leg")) {
         return TessSkin.shade(FoeMix(fur, 0x4a3c34, motley(who) ? 0.35 : 0.2), 0.8 + 0.35 * TessSkin.noise(px, py / 2, seed));
      }
      // fur: strands that run back along the body, in tufts
      double strand = TessSkin.noise(side == TOP || side == BOTTOM ? px : px / 1, (side == TOP || side == BOTTOM ? py : py) / 5, seed), tuft = TessSkin.soft(px, py, 5, seed);
      int c = TessSkin.shade(fur, 0.74 + 0.28 * strand + 0.26 * tuft);
      if (part.equals("ruff")) {
         int light = switch (who) {
            case "motley" -> 0xd8c39a;
            case "motley_red" -> 0xc65a44;
            case "motley_yellow" -> 0xf0d489;
            case "motley_blue" -> 0x8fb0d8;
            default -> 0xfaf8f2;
         };
         return TessSkin.shade(FoeMix(c, light, 0.55 + 0.4 * tuft), 0.82 + 0.3 * strand);
      }
      if (part.equals("belly") || part.equals("tail") || part.equals("tuft")) {
         // rings of a darker fur
         boolean ring = side == TOP || side == BOTTOM ? Math.floorMod((int)(y * 1.1 + 0.4 * tuft), 2) == 0 : side == RIGHT || side == LEFT ? Math.floorMod((int)(x * 1.1 + 0.4 * tuft), 2) == 0 : false;
         return ring ? TessSkin.shade(c, who.equals("vat_moth") ? 0.9 : 0.72) : c;
      }
      if (part.equals("back") && who.equals("motley")) {
         return FoeMix(c, 0xd8c39a, 0.35 * tuft);
      }
      return c;
   }

   private static int FoeMix(int a, int b, double f) {
      return TessSkin.mix(a, b, Math.clamp(f, 0, 1));
   }

   /** One wing: its outline cut out of the sheet, then what is on it. a, b: 0 to 1 out from the body and back from the front edge. */
   private static int wing(String who, boolean fore, double a, double b, double out, double back, int px, int py) {
      // the outline
      double front, rear;
      if (fore) {
         front = 0.30 * Math.pow(1 - a, 1.6) + 0.06 * Math.pow(a, 6) * 3;
         rear = 0.52 + 0.42 * Math.pow(a, 0.8) - (a > 0.86 ? (a - 0.86) * (a - 0.86) * 20 : 0);
      } else {
         front = 0.02 + (a > 0.75 ? (a - 0.75) * (a - 0.75) * 5 : 0);
         rear = 0.55 + 0.45 * Math.sin(Math.PI * Math.min(1, a * 0.75 + 0.18)) - (a > 0.82 ? (a - 0.82) * (a - 0.82) * 14 : 0);
      }
      double scallop = 0.018 * Math.sin(out * 2.4);
      // moth-eaten: a worn hem, and a few holes near it
      double worn = who.equals("vat_moth") ? 0 : 0.035 * TessSkin.soft(px, py, 3, 91);
      rear += scallop - worn;
      if (b < front || b > rear || a > 0.995) {
         return 0;
      }
      if (motley(who) && b > rear - 0.25 && TessSkin.soft(px, py, 5, fore ? 77 : 78) > 0.86) {
         return 0;
      }
      double edge = Math.min(b - front, rear - b) * (fore ? 16 : 18);
      // veins fan out from the root
      double ang = Math.atan2(back - (fore ? 5 : 2), out + 2), vein = Math.abs(ang * (fore ? 9 : 7) - Math.round(ang * (fore ? 9 : 7)));
      boolean vein1 = vein < 0.045 * (fore ? 3 : 2.4) / Math.max(1, out * 0.22);
      int c;
      if (who.equals("vat_moth")) {
         c = TessSkin.shade(0xf0ede5, 0.9 + 0.12 * TessSkin.soft(px, py, 7, 3) + 0.03 * TessSkin.noise(px, py, 4));
         double band = b * 3.2 + 0.25 * Math.sin(out * 0.7);
         if (Math.abs(band - 1.9) < 0.1 || Math.abs(band - 2.5) < 0.06) {
            c = TessSkin.shade(c, 0.86);
         }
         double dx = out - (fore ? 16 : 11), dy = back - (fore ? 7 : 9), r = Math.hypot(dx, dy);
         c = r < 0.9 ? 0x8f8a86 : r < 1.5 ? 0xffffff : r < 1.9 ? 0xbdb8b0 : c;
         c = vein1 ? TessSkin.shade(c, 0.9) : c;
      } else if (who.equals("bolt_eater")) {
         // broad bands like rolled up cloth, with a last trace of what it was
         int band = (int)Math.floor(out / 4.2 + 0.25 * Math.sin(back * 0.6));
         int[] trace = {0xe2d9c6, 0xc9a98f, 0xe7e0d0, 0xb9b39a, 0xddd2ba, 0xa9a8ad, 0xe4dccb};
         c = TessSkin.cloth(trace[Math.floorMod(band, trace.length)], px, py, 8 + band);
         double in = out / 4.2 + 0.25 * Math.sin(back * 0.6) - band;
         c = in < 0.07 || in > 0.95 ? TessSkin.shade(c, 0.66) : c;
         double dx = out - (fore ? 17 : 11), dy = back - (fore ? 8 : 9), r = Math.hypot(dx, dy * 1.1);
         c = r < 1.1 ? 0x2b2424 : r < 1.9 ? 0xd9b98a : r < 2.4 ? 0x54443a : c;
         c = vein1 ? TessSkin.shade(c, 0.82) : c;
      } else {
         int[] set = switch (who) {
            case "motley_red" -> RED;
            case "motley_yellow" -> YELLOW;
            case "motley_blue" -> BLUE;
            case "motley_clear" -> CLEAR;
            default -> QUILT;
         };
         c = quilt(set, fore, out, back, px, py, who.equals("motley_clear"));
         // one great eye on each wing, sewn on
         double dx = out - (fore ? 18.5 : 11.5), dy = back - (fore ? 7.5 : 10), r = Math.hypot(dx, dy) * (fore ? 1.0 : 1.05);
         boolean pale = who.equals("motley_clear");
         if (r < 3.6) {
            int ring = pale ? 0xf7f5f1 : set == QUILT ? 0xe9d9a8 : TessSkin.mix(set[0], 0xffffff, 0.62), iris = pale ? 0xe0ddd8 : set == QUILT ? 0x23385e : TessSkin.shade(set[2 % set.length], 0.6);
            c = r < 0.5 && dx < 0.2 ? 0xffffff : r < 1.5 ? TessSkin.shade(pale ? 0xc4c0bd : 0x17121a, 1) : r < 2.5 ? TessSkin.shade(iris, 0.9 + 0.3 * TessSkin.noise((int)(Math.atan2(dy, dx) * 9), 1, 3)) : r < 3.3 ? TessSkin.cloth(ring, px, py, 44)
               : Math.floorMod((int)(Math.atan2(dy, dx) * 7), 2) == 0 ? pale ? 0xcfcbc6 : THREAD : c;
         }
         c = vein1 ? TessSkin.shade(c, pale ? 0.94 : 0.74) : c;
      }
      // the hem
      if (edge < 0.45) {
         c = motley(who) && !who.equals("motley_clear") ? TessSkin.mix(c, THREAD, 0.62) : TessSkin.shade(c, 0.84);
      }
      // dust lies thicker at the root
      return TessSkin.shade(c, 0.82 + 0.2 * Math.min(1, out / 7));
   }

   /** Crooked patches, each with its own colour, weave and turn. */
   private static int quilt(int[] set, boolean fore, double out, double back, int px, int py, boolean pale) {
      double cell = 4.6, best = 99, second = 99;
      int bi = 0, bj = 0;
      int ci = (int)Math.floor(out / cell), cj = (int)Math.floor(back / cell);
      for (int i = ci - 1; i <= ci + 1; i++) {
         for (int j = cj - 1; j <= cj + 1; j++) {
            double qx = (i + 0.2 + 0.6 * TessSkin.noise(i, j, fore ? 5 : 6)) * cell, qy = (j + 0.2 + 0.6 * TessSkin.noise(i, j, fore ? 15 : 16)) * cell;
            double d = Math.max(Math.abs(out - qx), Math.abs(back - qy)) * 0.55 + Math.hypot(out - qx, back - qy) * 0.45;
            if (d < best) {
               second = best;
               best = d;
               bi = i;
               bj = j;
            } else if (d < second) {
               second = d;
            }
         }
      }
      int n = (int)(TessSkin.noise(bi, bj, fore ? 25 : 26) * 997);
      int c = TessSkin.cloth(set[n % set.length], px, py, n);
      double turn = (n % 4) * 0.4, s = out * Math.cos(turn) + back * Math.sin(turn), t = back * Math.cos(turn) - out * Math.sin(turn);
      double light = pale ? 0.5 : 1;
      switch (n % 6) {
         case 0 -> c = Math.floorMod((int)Math.floor(s * 1.6), 2) == 0 ? c : TessSkin.shade(c, 1 - 0.28 * light);
         case 1 -> c = TessSkin.shade(c, Math.floorMod((int)Math.floor(s), 2) == 0 ^ Math.floorMod((int)Math.floor(t), 2) == 0 ? 1 + 0.16 * light : 1 - 0.12 * light);
         case 2 -> c = Math.hypot(s - Math.floor(s / 1.6) * 1.6 - 0.8, t - Math.floor(t / 1.6) * 1.6 - 0.8) < 0.36 ? TessSkin.mix(c, pale ? 0xd8d4ce : 0xf1e6c8, 0.75) : c;
         case 3 -> c = Math.floorMod(py + (px % 4 < 2 ? 0 : 1), 3) == 0 ? TessSkin.shade(c, 1 - 0.2 * light) : c;
         default -> {
         }
      }
      double seam = second - best;
      if (seam < 0.22) {
         return pale ? TessSkin.shade(c, 0.86) : TessSkin.shade(c, 0.42);
      }
      // stitches across the seam
      if (seam < 0.75 && Math.floorMod(px + py * 2, 6) == 0) {
         return pale ? 0xd2cec8 : TessSkin.mix(THREAD, 0xe8dcc0, 0.8);
      }
      return c;
   }

   // ---------------------------------------------------------------- looking at them without a game

   private static final class Node implements Cloneable {
      double x, y, z, rx, ry, rz, sx = 1, sy = 1, sz = 1;
      boolean seen = true;
      Part part;
      double[] m;
   }

   private static BufferedImage out;
   private static double[] deep;

   private record Shot(String who, int act, float t, float age, double turn, double down, double zoom) {
   }

   private static void view(String to) throws Exception {
      Shot[] shots = {new Shot("motley", Chapter3Parts.FLY, 0, 4, 35, 35, 6), new Shot("motley", Chapter3Parts.CLOTH, 0, 4, 180, 5, 6), new Shot("motley_red", Chapter3Parts.BEAT, 16, 20, 25, 20, 6), new Shot("motley_yellow", Chapter3Parts.SHAKE, 20, 21, 25, 20, 6),
         new Shot("motley_blue", Chapter3Parts.DROP, 22, 20, 30, 25, 6), new Shot("motley", Chapter3Parts.DRINK, 20, 22, 70, 15, 6), new Shot("motley_red", Chapter3Parts.SWOOP, 25, 22, 30, 25, 6), new Shot("motley_clear", Chapter3Parts.FALLEN, 20, 22, 30, 30, 6),
         new Shot("vat_moth", Chapter3Parts.FLY, 0, 1, 35, 30, 6), new Shot("vat_moth", Chapter3Parts.PERCH, 9, 5, 35, 35, 6), new Shot("bolt_eater", Chapter3Parts.FLY, 0, 11, 35, 40, 6), new Shot("motley", Chapter3Parts.FLY, 0, 11, 0, 80, 6)};
      int cw = 400, ch = 330, cols = 4;
      out = new BufferedImage(cw * cols, ch * (shots.length / cols), BufferedImage.TYPE_INT_RGB);
      deep = new double[out.getWidth() * out.getHeight()];
      java.util.Arrays.fill(deep, 1e9);
      for (int y = 0; y < out.getHeight(); y++) {
         for (int x = 0; x < out.getWidth(); x++) {
            out.setRGB(x, y, 0x7f8790);
         }
      }
      for (int i = 0; i < shots.length; i++) {
         draw(shots[i], i % cols * cw, i / cols * ch, cw, ch);
      }
      ImageIO.write(out, "png", new File(to));
   }

   private static double[] mul(double[] a, double[] b) {
      double[] r = new double[12];
      for (int i = 0; i < 3; i++) {
         for (int j = 0; j < 4; j++) {
            r[i * 4 + j] = a[i * 4] * b[j] + a[i * 4 + 1] * b[4 + j] + a[i * 4 + 2] * b[8 + j] + (j == 3 ? a[i * 4 + 3] : 0);
         }
      }
      return r;
   }

   private static double[] local(Node n) {
      double cx = Math.cos(n.rx), sx = Math.sin(n.rx), cy = Math.cos(n.ry), sy = Math.sin(n.ry), cz = Math.cos(n.rz), sz = Math.sin(n.rz);
      double[] x = {1, 0, 0, 0, 0, cx, -sx, 0, 0, sx, cx, 0}, y = {cy, 0, sy, 0, 0, 1, 0, 0, -sy, 0, cy, 0}, z = {cz, -sz, 0, 0, sz, cz, 0, 0, 0, 0, 1, 0};
      double[] r = mul(z, mul(y, x));
      for (int i = 0; i < 3; i++) {
         r[i * 4] *= n.sx;
         r[i * 4 + 1] *= n.sy;
         r[i * 4 + 2] *= n.sz;
      }
      r[3] = n.x;
      r[7] = n.y;
      r[11] = n.z;
      return r;
   }

   private static void draw(Shot s, int ox, int oy, int cw, int ch) {
      BufferedImage skin = paint(s.who);
      Map<String, Node> all = new LinkedHashMap<>();
      for (Part p : Chapter3Parts.MOTH) {
         Node n = new Node();
         n.part = p;
         n.x = p.x();
         n.y = p.y();
         n.z = p.z();
         all.put(p.name(), n);
      }
      Chapter3Parts.pose(new FolkPose.Body() {
         public void turn(String part, float x, float y, float z) {
            Node n = all.get(part);
            n.rx = x;
            n.ry = y;
            n.rz = z;
         }

         public void move(String part, float x, float y, float z) {
            Node n = all.get(part);
            n.x += x;
            n.y += y;
            n.z += z;
         }

         public void size(String part, float x, float y, float z) {
            Node n = all.get(part);
            n.sx = x;
            n.sy = y;
            n.sz = z;
         }

         public void show(String part, boolean seen) {
            all.get(part).seen = seen;
         }
      }, s.act, s.t, s.age, s.who.startsWith("motley") || s.who.startsWith("bolt"), 0);
      double t = Math.toRadians(s.turn), q = Math.toRadians(s.down);
      double[] cam = mul(new double[] {1, 0, 0, 0, 0, Math.cos(q), -Math.sin(q), 0, 0, Math.sin(q), Math.cos(q), 0}, new double[] {Math.cos(t), 0, Math.sin(t), 0, 0, 1, 0, 0, -Math.sin(t), 0, Math.cos(t), 0});
      for (Node n : all.values()) {
         Node up = all.get(n.part.parent());
         n.m = up == null ? local(n) : mul(up.m, local(n));
         n.seen &= up == null || up.seen;
         if (!n.seen) {
            continue;
         }
         Box b = n.part.box();
         double g = b.grow(), x0 = b.x() - g, y0 = b.y() - g, z0 = b.z() - g, x1 = b.x() + b.w() + g, y1 = b.y() + b.h() + g, z1 = b.z() + b.d() + g;
         int w = b.w(), h = b.h(), d = b.d(), u = b.u(), v = b.v();
         double[][][] faces = {{{x0, y0, z1}, {x1, y0, z1}, {x0, y0, z0}, {u + d, v, w, d}, {0, -1, 0}}, {{x0, y1, z1}, {x1, y1, z1}, {x0, y1, z0}, {u + d + w, v, w, d}, {0, 1, 0}}, {{x0, y0, z1}, {x0, y0, z0}, {x0, y1, z1}, {u, v + d, d, h}, {-1, 0, 0}},
            {{x0, y0, z0}, {x1, y0, z0}, {x0, y1, z0}, {u + d, v + d, w, h}, {0, 0, -1}}, {{x1, y0, z0}, {x1, y0, z1}, {x1, y1, z0}, {u + d + w, v + d, d, h}, {1, 0, 0}}, {{x1, y0, z1}, {x0, y0, z1}, {x1, y1, z1}, {u + d + w + d, v + d, w, h}, {0, 0, 1}}};
         for (double[][] f : faces) {
            if (f[3][2] == 0 || f[3][3] == 0) {
               continue;
            }
            double[] m = n.m, nn = f[4];
            double ny = m[4] * nn[0] + m[5] * nn[1] + m[6] * nn[2], nz = m[8] * nn[0] + m[9] * nn[1] + m[10] * nn[2];
            quad(skin, place(m, f[0], cam), place(m, f[1], cam), place(m, f[2], cam), f[3], 0.66 + 0.34 * Math.clamp(-ny * 0.7 + Math.abs(nz) * 0.4, 0, 1), ox, oy, cw, ch, s.zoom);
         }
      }
   }

   private static double[] place(double[] m, double[] p, double[] cam) {
      double x = m[0] * p[0] + m[1] * p[1] + m[2] * p[2] + m[3], y = m[4] * p[0] + m[5] * p[1] + m[6] * p[2] + m[7] - 12, z = m[8] * p[0] + m[9] * p[1] + m[10] * p[2] + m[11];
      return new double[] {cam[0] * x + cam[1] * y + cam[2] * z, cam[4] * x + cam[5] * y + cam[6] * z, cam[8] * x + cam[9] * y + cam[10] * z};
   }

   private static void quad(BufferedImage skin, double[] a, double[] q, double[] r, double[] uv, double lit, int ox, int oy, int cw, int ch, double zoom) {
      double mx = ox + cw / 2.0, my = oy + ch / 2.0, ax = mx + a[0] * zoom, ay = my + a[1] * zoom, ux = (q[0] - a[0]) * zoom, uy = (q[1] - a[1]) * zoom, vx = (r[0] - a[0]) * zoom, vy = (r[1] - a[1]) * zoom, det = ux * vy - uy * vx;
      if (Math.abs(det) < 1e-6) {
         return;
      }
      for (int y = oy; y < oy + ch; y++) {
         for (int x = ox; x < ox + cw; x++) {
            double dx = x + 0.5 - ax, dy = y + 0.5 - ay, s = (dx * vy - dy * vx) / det, t = (ux * dy - uy * dx) / det;
            if (s < 0 || t < 0 || s >= 1 || t >= 1) {
               continue;
            }
            double z = a[2] + s * (q[2] - a[2]) + t * (r[2] - a[2]);
            int i = y * out.getWidth() + x;
            int c = z < deep[i] ? skin.getRGB((int)((uv[0] + s * uv[2]) * K), (int)((uv[1] + t * uv[3]) * K)) : 0;
            if (c >>> 24 != 0) {
               deep[i] = z;
               out.setRGB(x, y, TessSkin.shade(c & 0xFFFFFF, lit));
            }
         }
      }
   }
}
