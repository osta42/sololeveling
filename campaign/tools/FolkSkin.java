import com.huntercampaign.client.FolkParts;
import com.huntercampaign.client.TessParts.Box;
import com.huntercampaign.client.TessParts.Part;
import com.huntercampaign.people.Look;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

/**
 * Paints everybody of Threescore out of their {@link Look}, with Tess's brushes: bash campaign/tools/folk.sh
 * (one picture each into textures/entity/folk, and a sheet to look at without a game).
 */
public final class FolkSkin {
   static final int K = 4, TOP = 0, BOTTOM = 1, RIGHT = 2, FRONT = 3, LEFT = 4, BACK = 5;
   static final int LINEN = 0xddd5c2, IRON = 0x8b9197, WOOD = 0x8a6540, STRAW = 0xcdaa58, MUD = 0x5f4f3c, SLATE = 0x9b9fa1;
   private final Look l;
   private final int id;

   private FolkSkin(Look l) {
      this.l = l;
      this.id = Math.floorMod(l.who.hashCode(), 9973);
   }

   public static void main(String[] args) throws Exception {
      for (Look l : Look.ALL.values()) {
         if (args.length < 2 || args[1].equals(l.who)) {
            ImageIO.write(new FolkSkin(l).sheet(), "png", new File(args[0], l.who + ".png"));
         }
      }
   }

   static BufferedImage paint(Look l) {
      return new FolkSkin(l).sheet();
   }

   private BufferedImage sheet() {
      FolkParts.Sheet sheet = FolkParts.of(this.l);
      BufferedImage img = new BufferedImage(FolkParts.W * K, sheet.h() * K, BufferedImage.TYPE_INT_ARGB);
      for (Part part : sheet.parts()) {
         Box b = part.box();
         if (b == null) {
            continue;
         }
         int w = b.w(), h = b.h(), d = b.d(), u = b.u(), v = b.v();
         this.face(img, part.name(), TOP, u + d, v, w, d, b);
         this.face(img, part.name(), BOTTOM, u + d + w, v, w, d, b);
         this.face(img, part.name(), RIGHT, u, v + d, d, h, b);
         this.face(img, part.name(), FRONT, u + d, v + d, w, h, b);
         this.face(img, part.name(), LEFT, u + d + w, v + d, d, h, b);
         this.face(img, part.name(), BACK, u + d + w + d, v + d, w, h, b);
      }
      return img;
   }

   private void face(BufferedImage img, String part, int side, int u, int v, int w, int h, Box b) {
      for (int py = 0; py < h * K; py++) {
         for (int px = 0; px < w * K; px++) {
            double x = (px + 0.5) / K, y = (py + 0.5) / K;
            int c = this.color(part, side, x, y, w, h, px, py);
            if (c == 0) {
               continue;
            }
            double lit = side == TOP ? 1.07 : side == BOTTOM ? 0.68 : side == FRONT ? 1.0 : side == BACK ? 0.95 : 0.9;
            boolean limb = part.endsWith("_arm") || part.endsWith("_fore") || part.endsWith("_leg") || part.endsWith("_shin");
            if (side > BOTTOM && !part.equals("head") && !limb) {
               lit *= 1.04 - 0.13 * y / h;
            }
            if (limb && side > BOTTOM) { // one light down the whole limb, over the joint
               double down = part.endsWith("_arm") || part.endsWith("_leg") ? y : y + 4;
               lit *= 1.05 - 0.14 * down / 12;
            }
            if (side > BOTTOM && !part.equals("head") && Math.min(x, w - x) < 0.3 && w > 2) {
               lit *= 0.88;
            }
            img.setRGB(u * K + px, v * K + py, 0xFF000000 | TessSkin.shade(c & 0xFFFFFF, lit));
         }
      }
   }

   // ---------------------------------------------------------------- stuffs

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

   static int cloth(int c, Look.Weave weave, double x, double y, int px, int py, int seed) {
      int base = TessSkin.cloth(c, px, py, seed);
      boolean light = (c >> 8 & 255) > 120;
      return switch (weave) {
         case PLAIN -> base;
         case STRIPE -> Math.floorMod((int)Math.floor(x * 1.34), 2) == 0 ? base : shade(base, light ? 0.74 : 1.45);
         case CHECK -> {
            boolean a = Math.floorMod((int)Math.floor(x), 2) == 0, b = Math.floorMod((int)Math.floor(y), 2) == 0;
            yield a && b ? shade(base, light ? 0.68 : 1.5) : a || b ? shade(base, light ? 0.85 : 1.22) : base;
         }
         case KNIT -> {
            int row = Math.floorMod(py, 3), v = Math.floorMod(px + (row == 1 ? 1 : 0), 4);
            yield shade(base, row == 2 ? 0.86 : v < 2 ? 1.06 : 0.94);
         }
         case TWEED -> noise(px, py, seed + 2) > 0.8 ? shade(base, 1.35) : (px + py * 2) % 5 == 0 ? shade(base, 0.82) : base;
      };
   }

   static int plain(int c, int px, int py, int seed) {
      return TessSkin.cloth(c, px, py, seed);
   }

   static int leather(int c, int px, int py, int seed) {
      return TessSkin.leather(c, px, py, seed);
   }

   private int hair(int px, int py, int seed, boolean across) {
      boolean curly = this.l.cut == Look.Hair.CURLS, rough = this.l.cut == Look.Hair.TUFTS || this.l.cut == Look.Hair.CROPPED;
      if (curly) {
         double ring = Math.sin(px * 1.25 + 2.2 * soft(px, py, 4, seed)) * Math.sin(py * 1.25 + 2.2 * soft(py, px, 4, seed + 3));
         return shade(this.l.hair, 0.95 + 0.34 * ring + 0.12 * noise(px, py, seed));
      }
      if (rough) {
         return shade(this.l.hair, 0.76 + 0.26 * noise(px, py / 2, seed) + 0.16 * soft(px, py, 5, seed));
      }
      double strand = noise(across ? py : px, 0, seed), wave = soft(px, py, 6, seed + 1);
      return shade(this.l.hair, 0.74 + 0.34 * strand + 0.22 * wave);
   }

   private int beard(int px, int py, int seed) {
      int c = this.l.age >= 2 && this.l.beard != Look.Beard.WHISKERS ? mix(this.l.hair, 0xa09a92, 0.25 * noise(px, 1, seed)) : this.l.hair;
      return shade(c, 0.72 + 0.4 * noise(px, py / 3, seed) + 0.15 * soft(px, py, 4, seed));
   }

   private int skin(int px, int py, int seed, double lit) {
      int c = shade(this.l.skin, lit * (0.97 + 0.05 * soft(px, py, 6, seed)));
      return this.l.dust ? mix(c, SLATE, 0.22 * soft(px, py, 5, seed + 4) * soft(px, py, 11, seed + 6)) : c;
   }

   private int dust(int c, double how, int px, int py, int seed) {
      return this.l.dust ? mix(c, SLATE, how * (0.15 + 0.85 * soft(px, py, 5, seed + 21))) : c;
   }

   // ---------------------------------------------------------------- what is where

   private int color(String part, int side, double x, double y, int w, int h, int px, int py) {
      Look l = this.l;
      int seed = part.hashCode() * 31 + side + this.id;
      boolean front = side == FRONT, back = side == BACK, wall = side > BOTTOM;
      switch (part) {
         case "head":
            return this.head(side, x, y, w, h, px, py, seed);
         case "hair":
            return this.hairOver(side, x, y, w, px, py, seed);
         case "curls": {
            if (side == BOTTOM) {
               return 0;
            }
            if (l.cut == Look.Hair.MESSY) { // tufts, standing up
               return wall && y < 1.4 * noise(px / 2, 1, seed) + 0.2 ? 0 : this.hair(px, py, seed, false);
            }
            double low = front ? 1.6 + 1.0 * noise(px / 2, 2, seed) + (Math.abs(x - w / 2.0) > 3.3 ? 2.5 : 0) : 4.9 + noise(px / 2, 2, seed);
            return wall && y > low ? 0 : this.hair(px, py, seed, false);
         }
         case "bob": {
            if (side == FRONT || side == TOP || side == BOTTOM) {
               return side == TOP ? this.hair(px, py, seed, false) : 0;
            }
            return y > h - 0.5 * noise(px, 1, seed) ? 0 : shade(this.hair(px, py, seed, false), y > h - 1.0 ? 0.85 : 1.0);
         }
         case "bun", "tuft_right", "tuft_left", "tuft_back": {
            if (part.startsWith("tuft") && wall && y > h - 0.9 * noise(px, 3, seed)) {
               return 0;
            }
            double turn = Math.hypot(x - w / 2.0, y - h / 2.0);
            return shade(this.hair(px, py, seed, true), part.equals("bun") ? 0.86 + 0.2 * Math.sin(turn * 4) : 1.03);
         }
         case "tail": {
            if (l.cut == Look.Hair.LONG) {
               return wall && y > h - 1.3 * noise(px / 2, 3, seed) ? 0 : this.hair(px, py, seed, false);
            }
            if (wall && (l.cut == Look.Hair.TAIL ? in(y, 0.6, 1.5) : in(y, 7.2, 7.9))) {
               return leather(l.cut == Look.Hair.TAIL ? 0x3b3f45 : 0x7a3b2a, px, py, seed);
            }
            if (l.cut == Look.Hair.TAIL) {
               return wall && y > h - 1.6 * noise(px, 3, seed) ? 0 : this.grey(this.hair(px, py, seed, false), x, w, px);
            }
            double twist = ((y * 1.1 + (x < w / 2.0 ? x : w - x) * 0.8) % 1.0 + 1.0) % 1.0;
            return shade(this.hair(px, py, seed, false), twist < 0.22 ? 0.66 : 1.06);
         }
         case "braid_right", "braid_left": {
            if (wall && in(y, 4.3, 5.1)) {
               return plain(0x3f7f86, px, py, seed); // ribbons, once the same length
            }
            double twist = ((y * 1.2 + (x < w / 2.0 ? x : w - x)) % 1.0 + 1.0) % 1.0;
            return wall && y > h - 0.5 && px % 2 == 0 ? 0 : shade(this.hair(px, py, seed, false), twist < 0.25 ? 0.66 : 1.08);
         }
         case "hat", "hat_cuff", "brim", "peak", "poof", "knot", "knot_tail", "feather":
            return this.hat(part, side, x, y, w, h, px, py, seed);
         case "beard", "beard_low": {
            if (part.equals("beard")) {
               if (side == TOP || side == BACK) {
                  return 0;
               }
               // a mouth in it, and a ragged end
               if (front && in(y, 0.35, 0.7) && Math.abs(x - w / 2.0) < 1.0) {
                  return shade(l.skin, 0.45);
               }
               if (front && y < 0.35 && Math.abs(x - w / 2.0) < 0.35) {
                  return 0;
               }
               if (wall && l.beard == Look.Beard.FULL && y > h - 1.1 * noise(px / 2, 3, seed) - Math.pow(Math.abs(x - w / 2.0) / (w / 2.0), 3) * (front ? 1.6 : 0)) {
                  return 0;
               }
            } else if (wall && y > h - 0.4 - 1.6 * noise(px / 2, 3, seed) - (front || back ? Math.abs(x - w / 2.0) * 0.7 : 0)) {
               return 0;
            }
            return this.beard(px, py, seed);
         }
         case "moustache": {
            if (wall && l.belly > 1) { // the cook's: thick in the middle, up at the ends
               double m = Math.abs(x - w / 2.0);
               if (front || back) {
                  double upper = m > 2.3 ? 0.0 : 0.35, lower = m > 2.6 ? 0.9 : m < 0.25 ? 0.9 : 1.75 - m * 0.2;
                  return y < upper || y > lower ? 0 : this.beard(px, py, seed);
               }
            }
            return front && y > 0.7 && Math.abs(x - w / 2.0) < 0.4 ? 0 : this.beard(px, py, seed);
         }
         case "whisker_right", "whisker_left":
            return wall && y > h - 1.2 * noise(px, 3, seed) ? 0 : shade(this.hair(px, py, seed, false), 1.02);
         case "nose":
            return mix(this.skin(px, py, seed, side == BOTTOM ? 0.86 : side == TOP ? 1.0 : front ? 1.06 : 0.96), 0xc8604c, wall && y > h - 1.2 ? (l.age >= 2 ? 0.28 : 0.1) : 0);
         case "ear_right", "ear_left":
            return Math.hypot(x - w / 2.0, (y - h / 2.0) * 0.7) < 0.5 && (side == RIGHT || side == LEFT) ? mix(this.skin(px, py, seed, 0.85), 0x9a5a48, 0.4) : mix(this.skin(px, py, seed, 1.0), 0xc8705a, 0.14);
         case "glasses": {
            if (!front) {
               return wall && !back && in(y, 0.6, 0.95) ? 0x4a4038 : 0;
            }
            double m = Math.abs(x - 4), r = Math.hypot(m - 1.95, y - 1.05);
            return in(r, 0.82, 1.03) ? 0x7a6238 : m < 1.0 && in(y, 0.75, 1.0) ? 0x5a4a30 : 0;
         }
         default:
            break;
      }
      int c = this.clothes(part, side, x, y, w, h, px, py, seed);
      return c != -1 ? c : this.things(part, side, x, y, w, h, px, py, seed);
   }

   /** Greer: one white lock. */
   private int grey(int c, double x, int w, int px) {
      return this.l.who.equals("greer") && x > w * 0.62 && px % 3 != 0 ? mix(c, 0xd8d6d2, 0.8) : c;
   }

   private int head(int side, double x, double y, int w, int h, int px, int py, int seed) {
      Look l = this.l;
      if (side == FRONT) {
         return this.face(x, y, px, py, seed);
      }
      boolean bald = l.cut == Look.Hair.BALD || l.cut == Look.Hair.TUFTS;
      if (side == BOTTOM) {
         return this.skin(px, py, seed, 0.86);
      }
      if (side == TOP) {
         return bald ? mix(this.skin(px, py, seed, 1.04), 0xffffff, Math.max(0, 0.2 - 0.09 * Math.hypot(x - 3.2, y - 4.5))) : this.hair(px, py, seed, true);
      }
      if (side == BACK) {
         return !bald && y < 6.6 ? this.hair(px, py, seed, false) : this.skin(px, py, seed, 0.94);
      }
      double toFace = side == RIGHT ? w - x : x;
      if (!l.ears && Math.hypot(toFace - 4.3, (y - 4.6) * 0.8) < 0.85) {
         return Math.hypot(toFace - 4.3, y - 4.6) < 0.4 ? mix(this.skin(px, py, seed, 0.95), 0x8a5a48, 0.5) : this.skin(px, py, seed, 1.02);
      }
      if (!bald && toFace > 3.4 && y < 4.0) {
         return this.hair(px, py, seed, false);
      }
      double jaw = this.cover(4 - 0.01 * toFace, y, toFace);
      int c = this.skin(px, py, seed, 0.95 - Math.clamp((toFace - 5) * 0.03, 0, 0.1));
      if (bald && l.cut == Look.Hair.BALD && toFace > 3.2 && y < 5.4 && y > 2.6) {
         c = mix(c, l.hair, 0.3 * noise(px, py, seed)); // shaven
      }
      return jaw > 0 && toFace < 3.9 ? mix(c, this.beard(px, py, seed), jaw) : c;
   }

   /** How much beard lies there: m from the middle of the face, or 4 and on round its side. */
   private double cover(double m, double y, double toFace) {
      boolean side = toFace >= 0;
      return switch (this.l.beard) {
         case STUBBLE -> y > 5.9 && (side || m > 1.2 || y > 7.0 || y < 6.35) ? 0.36 : 0;
         case SHORT -> side ? (y > 4.6 + toFace * 0.1 ? 0.85 : 0) : y > 6.0 && y < 6.42 && m < 1.7 ? 0.8 : y > 6.95 ? 0.9 : m > 1.45 && y > 5.7 + (4 - m) * 0.3 ? 0.85 : 0;
         case FULL, LONG -> side ? (y > 4.3 ? 0.95 : 0) : y > 5.9 ? 0.95 : m > 2.3 && y > 4.9 + (4 - m) * 0.4 ? 0.9 : 0;
         case WHISKERS -> !side && m > 3.1 && y > 3.8 ? 0.8 : 0;
         default -> 0;
      };
   }

   private int hairOver(int side, double x, double y, int w, int px, int py, int seed) {
      Look l = this.l;
      if (side == BOTTOM) {
         return 0;
      }
      double rag = 0.9 * noise(px / 2, 3, seed) + 0.5 * soft(px, 0, 5, seed), low;
      boolean front = side == FRONT, back = side == BACK;
      double toFace = side == RIGHT ? w - x : x;
      switch (l.cut) {
         case TUFTS:
            if (side == TOP || front) {
               return 0;
            }
            low = back ? 5.6 : toFace < 3.2 ? 0 : 4.6;
            return y > 2.4 && y < low + rag * 0.5 ? this.hair(px, py, seed, false) : 0;
         case CROPPED:
            if (side == TOP) {
               return this.hair(px, py, seed, false);
            }
            low = front ? 0.95 + 0.3 * Math.cos((x - 4) * 1.5) : back ? 5.6 : toFace < 1.2 ? 1.8 : toFace < 3.2 ? 3.2 : 4.6;
            return y < low + rag * 0.35 ? this.hair(px, py, seed, false) : 0;
         case SHORT, CURLS:
            if (side == TOP) {
               return this.hair(px, py, seed, false);
            }
            low = front ? (x < 5.2 ? 1.0 + x * 0.16 : 1.9 - (x - 5.2) * 0.1) : back ? 6.2 : toFace < 1.4 ? 3.9 : toFace < 3.3 ? 3.3 : 5.6;
            return y < low + rag * 0.5 ? this.hair(px, py, seed, false) : 0;
         case MESSY:
            if (side == TOP) {
               return this.hair(px, py, seed, false);
            }
            low = front ? 1.5 + 1.5 * noise(px / 3, 9, seed) : back ? 6.6 : toFace < 1.4 ? 4.2 : toFace < 3.3 ? 3.6 : 6.2;
            return y < low + rag ? this.hair(px, py, seed, false) : 0;
         case BOB:
            if (side == TOP) {
               return this.hair(px, py, seed, false);
            }
            low = front ? (x < 0.9 || x > 7.1 ? 6.4 : 2.2) : back ? 7.4 : 7.2;
            return y < low + rag * 0.25 ? this.hair(px, py, seed, false) : 0;
         case BUN, KNOT, TAIL: { // drawn back from the face
            if (side == TOP) {
               return this.grey(Math.abs(x - 3.4) < 0.13 && l.cut != Look.Hair.TAIL ? shade(l.hair, 0.58) : this.hair(px, py, seed, false), x, w, px);
            }
            low = front ? 0.8 + Math.pow(Math.abs(x - 3.6) / 4.0, 2) * 2.0 : back ? 6.4 : toFace < 1.0 ? 3.4 : toFace < 3.4 ? 3.9 : 5.6;
            if (front && l.who.equals("ansel") && Math.abs(x - 0.9 - y * 0.05) < 0.13 && y < 5.2) {
               return this.hair(px, py, seed, false); // one strand that will not stay
            }
            return y < low + rag * 0.3 ? this.grey(shade(this.hair(px, py, seed, false), 0.95 + 0.1 * Math.sin((back ? x : y) * 3)), front ? x : 0, w, px) : 0;
         }
         default: { // LONG, BRAID, BRAIDS: parted, falling to both sides
            if (side == TOP) {
               return Math.abs(x - 4.3) < 0.13 ? shade(l.hair, 0.55) : this.hair(px, py, seed, false);
            }
            if (front) {
               low = l.child ? 1.9 + 0.5 * noise(px / 2, 5, seed) : 1.0 + Math.abs(x - 4.3) * 0.75;
               if ((x < 0.8 || x > 7.2) && l.cut == Look.Hair.LONG) {
                  low = 7.4;
               }
            } else {
               low = back ? 7.2 : toFace < 1.3 ? (l.cut == Look.Hair.LONG ? 7.4 : 4.8) : toFace < 3.5 ? 4.2 : 6.8;
            }
            return y < low + rag * 0.4 ? this.hair(px, py, seed, false) : 0;
         }
      }
   }

   private int hat(String part, int side, double x, double y, int w, int h, int px, int py, int seed) {
      Look l = this.l;
      boolean front = side == FRONT, back = side == BACK, wall = side > BOTTOM;
      double toFace = side == RIGHT ? w - x : x;
      switch (l.on) {
         case STRAW: {
            double far = side <= BOTTOM ? Math.hypot(x - w / 2.0, y - h / 2.0) : y;
            int c = shade(l.hat, 0.84 + 0.26 * noise(px, py, seed) + (Math.floorMod((int)(far * 2.4), 2) == 0 ? 0.08 : -0.1));
            if (part.equals("brim") && side <= BOTTOM) {
               double edge = Math.max(Math.abs(x - w / 2.0), Math.abs(y - h / 2.0));
               return edge > w / 2.0 - 0.9 * noise(px / 2, py / 2, seed) * (edge > 6.6 ? 1 : 0) || Math.hypot(x - w / 2.0, y - h / 2.0) > 8.7 ? 0 : side == BOTTOM ? shade(c, 0.7) : c;
            }
            return part.equals("hat") && wall && y > h - 1.0 ? plain(0x6e3c2c, px, py, seed) : c;
         }
         case BRIM, RIDING: {
            if (part.equals("feather")) {
               // a heron's, pale with a dark tip
               if (!wall || front || back) {
                  return 0;
               }
               double along = side == LEFT ? x : w - x, mid = 1.5 - 0.5 * Math.sin(along * 0.35), wide = along < 1.5 ? 0.25 : 1.05 * Math.sin(Math.PI * (along - 0.8) / (w - 0.4));
               double off = y - mid;
               return Math.abs(off) < 0.13 ? 0xe9e6dc : Math.abs(off) < wide && noise(px / 2, py / 3, seed) > 0.12 ? shade(along > w - 3.0 ? 0x474b52 : 0xc4c9cc, 0.9 + 0.2 * noise(px, py, seed)) : 0;
            }
            int c = plain(l.hat, px, py, seed);
            c = shade(c, 0.95 + 0.1 * soft(px, py, 9, seed));
            if (part.equals("brim")) {
               if (side <= BOTTOM) {
                  double r = Math.hypot(x - w / 2.0, y - h / 2.0);
                  return r > w / 2.0 + 1.1 ? 0 : side == BOTTOM ? shade(c, 0.66) : r > w / 2.0 + 0.6 ? shade(c, 1.2) : c;
               }
               return shade(c, 1.1);
            }
            if (side == TOP) {
               return Math.abs(x - w / 2.0) < 0.6 && in(y, 1.0, 7.0) ? shade(c, 0.72) : c; // pinched
            }
            if (wall && y > h - 1.25) {
               return l.on == Look.Hat.RIDING ? (in(y, h - 1.2, h - 1.0) ? shade(l.trim, 0.9) : shade(0x2c2f34, 0.9 + 0.2 * noise(px, py, seed))) : leather(0x2a2f2c, px, py, seed);
            }
            return c;
         }
         case FLATCAP: {
            int c = cloth(l.hat, Look.Weave.TWEED, x, y, px, py, seed);
            if (part.equals("peak")) {
               return shade(c, side == BOTTOM ? 0.6 : 0.85);
            }
            return side == TOP && (Math.abs(x - w / 2.0) < 0.12 || Math.abs(y - h / 2.0) < 0.12) ? shade(c, 0.7) : side == TOP && Math.hypot(x - w / 2.0, y - h / 2.0) < 0.5 ? shade(c, 1.3) : c;
         }
         case KERCHIEF: {
            int c = plain(l.hat, px, py, seed);
            if (part.equals("knot_tail") && wall && y > h - 0.6 - Math.abs(x - w / 2.0) * 0.5) {
               return 0;
            }
            if (part.startsWith("knot")) {
               return shade(c, 0.82 + 0.2 * Math.sin(x * 3));
            }
            if (side == BOTTOM) {
               return 0;
            }
            if (front) {
               double line = 1.9 + 0.35 * Math.cos((x - 4) * 0.9);
               return y > line ? 0 : y > line - 0.3 ? shade(c, 0.72) : dots(c, px, py);
            }
            double line = back ? 4.4 : 2.2 + toFace * 0.28;
            return wall && y > line ? 0 : wall && y > line - 0.3 ? shade(c, 0.72) : dots(shade(c, 0.95 + 0.09 * Math.sin(x * 2.5 + y)), px, py);
         }
         case HEADSCARF: {
            int c = plain(l.hat, px, py, seed);
            if (part.equals("knot")) {
               return shade(c, 0.85 + 0.2 * Math.sin(x * 4));
            }
            if (side == BOTTOM) {
               return 0;
            }
            if (front) {
               // open for the face, tied under the chin
               double open = Math.pow(Math.abs(x - 4) / 3.25, 4) + Math.pow(Math.abs(y - 4.9) / 3.5, 4);
               return open < 1 && y < 8.1 ? 0 : open < 1.45 ? shade(c, 0.72) : flowers(c, px, py, seed);
            }
            return flowers(shade(c, 0.94 + 0.09 * Math.sin(x * 2 + y * 1.5)), px, py, seed);
         }
         case COIF: {
            int c = plain(l.hat, px, py, seed);
            if (side == BOTTOM && part.equals("hat")) {
               return 0;
            }
            if (part.equals("poof")) {
               return shade(c, 0.93 + 0.1 * Math.sin(x * 3.1) + (wall && y > h - 0.7 ? -0.12 : 0));
            }
            if (front) {
               double line = 1.5 + Math.pow(Math.abs(x - 4) / 4, 3) * 3.2;
               return y > line ? 0 : y > line - 0.7 ? shade(c, px % 3 == 0 ? 0.78 : 1.06) : c; // a frill
            }
            return wall && y > (back ? 5.6 : 4.6) ? 0 : c;
         }
         case KNIT: {
            int c = cloth(part.equals("hat_cuff") ? shade(l.hat, 0.82) : part.equals("knot") ? 0xd9c48c : l.hat, Look.Weave.KNIT, x, y, px, py, seed);
            return part.equals("hat") && wall && in(y, 1.6, 2.4) && px % 4 < 2 ? shade(0xd9c48c, 0.95) : part.equals("hat") && side == BOTTOM ? 0 : c;
         }
         case COOK: {
            int c = plain(l.hat, px, py, seed);
            return side == BOTTOM && part.equals("hat_cuff") ? 0 : part.equals("hat") && wall ? shade(c, 0.94 + 0.09 * Math.sin(x * 3.4) - (y > h - 0.6 ? 0.12 : 0)) : part.equals("hat") && side == TOP ? shade(c, 0.95 + 0.08 * soft(px, py, 7, seed)) : c;
         }
         case WRAP: {
            int c = plain(l.hat, px, py, seed);
            if (part.equals("hat_cuff") && side == BOTTOM) {
               return 0;
            }
            double fold = Math.sin((y * 1.9 + (front || back ? Math.abs(x - w / 2.0) * 0.7 : x * 0.25)) * 2.2);
            c = shade(c, 0.9 + 0.14 * fold);
            return in(Math.floorMod((int)((y * 2 + x) * 2), 9), 0, 1) ? mix(c, 0x2f6f73, 0.75) : c;
         }
         default:
            return plain(l.hat, px, py, seed);
      }
   }

   private static int dots(int c, int px, int py) {
      return px % 7 == 2 && py % 6 == 1 || px % 7 == 5 && py % 6 == 4 ? shade(c, 1.55) : c;
   }

   private static int flowers(int c, int px, int py, int seed) {
      int gx = Math.floorDiv(px, 6), gy = Math.floorDiv(py, 6), ox = Math.floorMod(px, 6) - 2 - (gy & 1), oy = Math.floorMod(py, 6) - 2;
      int r = Math.abs(ox) + Math.abs(oy);
      return r == 0 ? 0xe9d06a : r == 1 && noise(gx, gy, 5) > 0.25 ? 0xeadfd0 : c;
   }

   private int sleeve(double x, double down, int w, int side, int px, int py, int seed) {
      Look l = this.l;
      boolean jacket = l.worn == Look.Over.JACKET;
      if (l.bareArms && down > 3.3) {
         int c = this.skin(px, py, seed, 0.98);
         if (l.who.equals("marrit")) { // sparks leave marks
            c = noise(px, py, 41) > 0.965 ? mix(c, 0xe0b090, 0.55) : mix(c, 0x2c211c, 0.35 * soft(px, py, 6, seed) * Math.clamp((down - 5) / 5, 0, 1));
         }
         if (l.bandage && in(down, 6.4, 9.6)) {
            return shade(LINEN, (Math.floorMod((int)((down + x * 0.35) * 3), 3) == 0 ? 0.74 : 0.95) * (0.95 + 0.08 * noise(px, py, seed)));
         }
         // the muscle under the skin
         return side == FRONT || side == BACK ? shade(c, 1.0 + 0.07 * Math.sin(Math.PI * x / w) - (in(down, 5.6, 6.1) ? 0.08 : 0)) : c;
      }
      if (down > 9.7 || down > 7.6 && l.child) {
         int c = this.skin(px, py, seed, 0.97);
         if (l.who.equals("posy") && noise(px / 2, py / 2, 7) > 0.72) {
            return mix(c, 0x2a3550, 0.6); // ink
         }
         return down > 10.7 && (side == FRONT || side == BACK) && px % 4 == 3 ? shade(c, 0.86) : c; // fingers
      }
      if (l.bandage && in(down, 8.0, 9.7)) {
         return shade(LINEN, Math.floorMod((int)((down + x * 0.35) * 3), 3) == 0 ? 0.74 : 0.95);
      }
      int c = jacket ? this.coat(x, down, px, py, seed) : cloth(l.shirt, l.shirtWeave, x, down, px, py, seed);
      if (!jacket && in(down, 9.2, 9.7)) {
         return shade(c, 0.78); // cuff
      }
      if (l.who.equals("folk21") && down > 5.4) {
         return this.skin(px, py, seed, 0.97);
      }
      // a patch on one elbow of most
      if (this.id % 3 != 0 && side == BACK && in(down, 4.6, 6.8) && in(x, 0.6, w - 0.6) && !l.who.equals("greer")) {
         boolean rim = down < 4.9 || down > 6.5 || x < 0.9 || x > w - 0.9;
         return rim ? shade(c, px % 2 == 0 ? 0.6 : 1.1) : shade(mix(c, 0x7a5a3c, 0.7), 0.95 + 0.1 * noise(px, py, seed));
      }
      c = in(down, 4.4, 6.2) && Math.sin(down * 7 + x * 1.6) > 0.7 ? shade(c, 0.82) : c;
      return l.who.equals("folk5") ? mix(c, 0xffffff, 0.25 * soft(px, py, 4, seed)) : this.dust(c, 0.35, px, py, seed);
   }

   private int coat(double x, double y, int px, int py, int seed) {
      Look l = this.l;
      int c = cloth(l.over, l.overWeave, x, y, px, py, seed);
      return switch (l.who) {
         case "greer" -> (px + 2 * py) % 11 == 0 ? shade(c, 0.93) : c;
         case "osbert" -> mix(c, 0x7d6a72, 0.3 * soft(px, py, 9, seed)); // worn thin and faded
         case "folk9" -> shade(c, 0.94 + 0.14 * soft(px, py, 4, seed)); // oiled
         default -> c;
      };
   }

   /** Cloth, leather and what is under them; -1: not one of these. */
   private int clothes(String part, int side, double x, double y, int w, int h, int px, int py, int seed) {
      Look l = this.l;
      boolean front = side == FRONT, back = side == BACK, wall = side > BOTTOM;
      double m = Math.abs(x - w / 2.0);
      switch (part) {
         case "torso":
            return this.torso(side, x, y, w, px, py, seed);
         case "belly": {
            if (l.longApron) {
               return this.apron(x, y + 4, w, px, py, seed);
            }
            return y > h - 1.6 && l.skirt != 0 ? cloth(l.skirt, l.skirtWeave, x, y, px, py, seed) : l.skirt != 0 ? cloth(l.skirt, l.skirtWeave, x, y, px, py, seed) : cloth(l.shirt, l.shirtWeave, x, y, px, py, seed);
         }
         case "coat":
            return this.over(side, x, y, w, px, py, seed);
         case "collar": {
            int c = this.coat(x, y, px, py, seed);
            if (!wall) {
               return side == TOP && in(y, 0.9, 5.0) && in(x, 1, 8) ? shade(c, 0.45) : c;
            }
            if (front) {
               return m < 1.7 - y * 0.25 ? 0 : shade(c, 1.12);
            }
            return y < 0.35 ? l.who.equals("osbert") ? l.trim : shade(c, 1.3) : y > h - 0.4 ? shade(c, 0.66) : c;
         }
         case "stock": {
            int c = plain(l.who.equals("ansel") ? 0xd9d4ca : LINEN, px, py, seed);
            return shade(c, (wall ? 0.95 : 0.8) + 0.07 * Math.sin(y * 5 + x));
         }
         case "scarf":
            return shade(plain(l.scarf, px, py, seed), 0.92 + 0.14 * Math.sin(y * 4.2 + Math.sin(x * 1.1 + side) * 0.9));
         case "scarf_tail":
            return wall && y > h - 0.9 && px % 3 == 2 ? 0 : shade(plain(l.scarf, px, py, seed), 0.95 + 0.08 * Math.sin(x * 4));
         case "shawl", "shawl_back", "shawl_knot": {
            if (part.equals("shawl") && side == BOTTOM) {
               return 0;
            }
            double low = part.equals("shawl") ? front ? 3.0 + m * 0.18 : 4.5 : part.equals("shawl_back") ? h - 0.6 - m * 1.25 : h - 0.4 - m;
            if (wall && y > low + 0.3 + (px % 3 == 0 ? 0.35 : 0)) {
               return 0;
            }
            int c = cloth(l.shawl, l.shawlWeave, x, y, px, py, seed);
            if (wall && y > low - 0.15) {
               return px % 3 == 2 ? 0 : shade(c, 1.15); // fringe
            }
            return shade(c, part.equals("shawl") && front && m < 0.25 ? 0.6 : 0.96 + 0.07 * Math.sin(x * 1.3 + y * 2.0));
         }
         case "cape", "cape_back": {
            if (side == BOTTOM) {
               return 0;
            }
            int c = this.coat(x, y, px, py, seed);
            if (front && part.equals("cape")) {
               if (m < 0.25 + y * 0.28) {
                  return 0; // falls open
               }
               return m < 0.6 + y * 0.28 ? shade(l.trim, 0.85) : y > h - 0.5 ? shade(c, 1.22) : c;
            }
            return wall && in(y, h - 0.7, h - 0.45) ? shade(l.trim, 0.85) : shade(c, 0.97 + 0.06 * Math.sin(x * 2.1));
         }
         case "belt": {
            int c = leather(l.who.equals("folk10") || l.who.equals("greer") ? 0x2e2420 : 0x4a3222, px, py, seed);
            if (front && m < 0.95) {
               return m > 0.6 || y < 0.35 || y > 1.65 ? shade(l.trim, 0.85 + 0.3 * noise(px, py, 1)) : shade(c, 0.65);
            }
            return wall && (y < 0.25 || y > 1.75) ? shade(c, 1.35) : c;
         }
         case "pouch": {
            int c = leather(0x6a4428, px, py, seed);
            return front && in(x, 1.25, 1.75) && in(y, 1.0, 1.6) ? l.trim : wall && in(y, 1.1, 1.35) ? shade(c, 0.6) : c;
         }
         case "right_arm", "left_arm": {
            if (l.oneArm && part.startsWith("left") && (side == BOTTOM || y > 4.9)) { // sewn up, with care
               return side == BOTTOM || y > 5.3 ? shade(l.over, px % 2 == 0 ? 0.62 : 1.15) : shade(l.over, 0.85);
            }
            return this.sleeve(x, y, w, side, px, py, seed);
         }
         case "right_fore", "left_fore":
            return !wall ? side == TOP ? this.sleeve(x, 5, w, side, px, py, seed) : this.skin(px, py, seed, 0.9) : this.sleeve(x, y + 4, w, side, px, py, seed);
         case "right_roll", "left_roll": {
            int c = cloth(l.shirt, l.shirtWeave, x, y, px, py, seed);
            return shade(c, side == BOTTOM ? 0.6 : Math.floorMod((int)(y * 2), 2) == 0 ? 1.05 : 0.84);
         }
         case "right_cuff", "left_cuff": {
            int c = this.coat(x, y, px, py, seed);
            if (!wall) {
               return shade(c, 0.66);
            }
            boolean outer = part.startsWith("right") ? side == RIGHT : side == LEFT;
            if (outer && in(y, 0.7, 1.15) && (Math.abs(x - 1.1) < 0.25 || Math.abs(x - 2.0) < 0.25 || Math.abs(x - 2.9) < 0.25)) {
               return l.trim;
            }
            return y < 0.35 ? (l.who.equals("osbert") || l.who.equals("greer") ? shade(l.trim, 0.9) : shade(c, 1.3)) : y > h - 0.3 ? shade(c, 0.7) : shade(c, 0.88);
         }
         case "right_glove", "left_glove": {
            int c = leather(l.who.equals("greer") ? 0x3a3532 : 0x5a3c26, px, py, seed);
            return wall && y < 0.5 ? shade(c, 1.4) : wall && y > 1.7 && px % 4 == 3 ? shade(c, 0.66) : c;
         }
         case "right_leg", "left_leg", "right_shin", "left_shin": {
            double down = part.endsWith("leg") ? y : y + 4;
            if (l.skirt != 0 || this.stockings() && down > 5.6) {
               int c = cloth(l.skirt != 0 ? l.legs : 0xdcd4c4, Look.Weave.KNIT, x, down, px, py, seed);
               return this.stockings() && down < 6.1 ? shade(l.legs, 0.7) : c;
            }
            int c = cloth(l.legs, Look.Weave.PLAIN, x, down, px, py, seed);
            if (this.id % 2 == 0 && part.startsWith("left") && front && in(x, 0.6, w - 0.6) && in(down, 4.6, 7.0) && !l.who.equals("greer")) {
               boolean rim = down < 4.9 || down > 6.7 || x < 0.9 || x > w - 0.9;
               return rim ? shade(c, px % 2 == 0 ? 1.4 : 0.75) : shade(cloth(mix(l.legs, 0x8a6a48, 0.65), Look.Weave.PLAIN, x, down, px, py, seed + 1), 1.05);
            }
            if (wall && !front && !back && Math.abs(x - w / 2.0) < 0.13) {
               return shade(c, 0.76);
            }
            c = wall && Math.sin(down * 6 + x * 1.3) > 0.82 && in(down, 4.5, 7.5) ? shade(c, 0.85) : c;
            return this.dust(mix(c, MUD, Math.clamp((down - 7) / 5, 0, 1) * 0.35 * soft(px, py, 5, seed + 9)), 0.55 * Math.clamp(down / 9, 0, 1), px, py, seed);
         }
         case "right_boot", "left_boot", "right_toe", "left_toe", "right_shoe", "left_shoe": {
            int c = leather(l.shoes, px, py, seed);
            if (!wall) {
               return part.endsWith("shoe") && side == TOP && y > 1.2 ? shade(c, 0.5) : c;
            }
            if (part.endsWith("boot")) {
               c = y < 0.8 ? shade(c, l.who.equals("greer") ? 1.9 : 1.4) : in(y, 2.6, 3.0) ? shade(c, 1.3) : c;
            } else if (y > h - 0.5) {
               return shade(c, 0.5);
            }
            if (part.endsWith("shoe") && front && this.stockings() && m < 0.7 && in(y, 0.3, 1.1)) {
               return m < 0.35 && in(y, 0.5, 0.9) ? shade(c, 0.6) : 0xb9b4a6; // a buckle
            }
            return l.who.equals("greer") ? shade(c, 1.05 + 0.25 * Math.max(0, Math.sin(x * 2.2 + 0.5)) * 0.5) : this.dust(mix(c, 0x6b5842, soft(px, py, 4, seed + 3) * 0.5), 0.6, px, py, seed);
         }
         case "skirt_top", "skirt_low": {
            if (side == BOTTOM) {
               return part.equals("skirt_low") ? shade(l.skirt, 0.62) : 0;
            }
            double down = part.equals("skirt_top") ? y : y + 5.5;
            int c = cloth(l.skirt, l.skirtWeave, x + (part.equals("skirt_low") ? 0 : 1), down, px, py, seed);
            // folds that fall from the waist
            c = shade(c, 0.95 + 0.11 * Math.sin((x - w / 2.0) * (2.3 - down * 0.06) + this.id % 5) * Math.clamp(down / 4, 0.25, 1));
            if (wall && part.equals("skirt_low")) {
               if (in(y, h - 0.9, h - 0.65)) {
                  return l.who.equals("folk19") || l.who.equals("folk11") ? shade(0xe0b048, 0.95) : shade(c, 0.74);
               }
               if (y > h - 0.3 * soft(px, 0, 4, seed)) {
                  return shade(c, 0.6);
               }
               c = mix(c, MUD, Math.clamp((y - h * 0.5) / (h * 0.5), 0, 1) * 0.42 * soft(px, py, 5, seed + 9));
            }
            return part.equals("skirt_low") && side == TOP ? shade(c, 0.8) : c;
         }
         case "tail_right", "tail_left", "tail_back", "side_right", "side_left": {
            if (side == TOP) {
               return this.coat(x, y, px, py, seed);
            }
            if (wall && y > h - 0.4 * soft(px, 0, 4, seed)) {
               return 0;
            }
            boolean inside = front && part.equals("tail_back") || back && (part.equals("tail_right") || part.equals("tail_left"));
            if (inside) {
               return shade(plain(l.who.equals("greer") ? 0xcfa85a : l.who.equals("osbert") ? 0x8d7b5e : shade(l.over, 1.3), px, py, seed), 0.6);
            }
            int c = this.coat(x, y, px, py, seed);
            if (part.equals("tail_back") && m < 0.14 && y > 1.5) {
               return shade(c, 0.5);
            }
            boolean opening = part.equals("tail_right") && front && x > w - 0.35 || part.equals("tail_left") && front && x < 0.35;
            if (opening && (l.who.equals("greer") || l.who.equals("osbert"))) {
               return shade(l.trim, 0.85);
            }
            if (part.startsWith("side") && !front && !back && in(y, 1.5, 1.8) && l.who.equals("osbert")) {
               return shade(l.trim, 0.85); // pocket flaps
            }
            return mix(c, MUD, Math.clamp((y - h * 0.55) / (h * 0.45), 0, 1) * (l.who.equals("greer") ? 0.45 : 0.35) * (0.3 + 0.7 * soft(px, py, 5, seed + 9)));
         }
         case "apron", "bib": {
            if (wall && part.equals("apron") && y > h - 0.35 * soft(px, 0, 4, seed)) {
               return 0;
            }
            if (back) {
               return shade(l.apron, 0.6);
            }
            return this.apron(x, part.equals("apron") ? y + 9 : y, w, px, py, seed);
         }
         case "apron_string": {
            int c = shade(plain(l.apron, px, py, seed), 0.84);
            return back && m < 0.5 ? shade(c, 1.2) : c;
         }
         default:
            return -1;
      }
   }

   private boolean stockings() {
      return !this.l.boots && this.l.skirt == 0 && !this.l.child && (this.l.who.equals("osbert") || this.l.who.equals("folk18") || this.l.who.equals("folk22"));
   }

   private int apron(double x, double y, int w, int px, int py, int seed) {
      Look l = this.l;
      if (l.who.equals("marrit") || l.who.equals("folk15")) {
         int c = leather(l.apron, px, py, seed);
         if (Math.min(x, w - x) < 0.3) {
            return shade(c, 0.66);
         }
         if (in(Math.min(x, w - x), 0.45, 0.65) && py % 3 != 0) {
            return shade(c, 1.35); // stitched
         }
         if (l.who.equals("marrit")) {
            // burns, soot, and a worn bright place where the work rests
            double burn = soft(px, py, 3, 5) * soft(px, py, 9, 6);
            c = burn > 0.55 ? mix(c, 0x1c1410, Math.min(0.85, (burn - 0.55) * 6)) : c;
            c = mix(c, 0x211a16, 0.4 * Math.clamp((y - 11) / 7, 0, 1) * soft(px, py, 6, 8));
         } else if (in(y, 10.6, 13) && Math.abs(x - w / 2.0) < 2.2 && (Math.abs(x - w / 2.0) > 2.0 || y > 12.8)) {
            return shade(c, 0.6); // a pocket for nails
         }
         return c;
      }
      int c = plain(l.apron, px, py, seed);
      c = shade(c, 0.97 + 0.06 * Math.sin(x * 2.2 + 1));
      if (l.who.equals("cook")) {
         double spot = soft(px, py, 4, 12) * soft(px, py, 7, 13);
         c = spot > 0.5 ? mix(c, 0x9a5a34, Math.min(0.7, (spot - 0.5) * 5)) : c;
         return Math.min(x, w - x) < 0.3 ? shade(c, 0.8) : c;
      }
      if (l.who.equals("folk5")) {
         c = mix(c, 0xffffff, 0.5 * soft(px, py, 5, 14));
      }
      return in(y, 15.6, 15.9) ? shade(c, 0.8) : c;
   }

   private int torso(int side, double x, double y, int w, int px, int py, int seed) {
      Look l = this.l;
      boolean front = side == FRONT, back = side == BACK;
      double m = Math.abs(x - w / 2.0);
      if (side == TOP) {
         return this.skin(px, py, seed, 0.85);
      }
      int shirt = cloth(l.shirt, l.shirtWeave, x, y, px, py, seed);
      if (l.skirt != 0) {
         int dress = cloth(l.skirt, l.skirtWeave, x, y, px, py, seed);
         if (l.stock || l.who.equals("folk19")) { // a dress up to the neck, a row of small buttons
            if (front && m < 0.2 && y % 1.2 < 0.42) {
               return shade(l.trim, l.who.equals("ansel") ? 0.5 : 0.95);
            }
            return front && in(m, 0.55, 0.7) || back && m < 0.1 ? shade(dress, 0.72) : dress;
         }
         double neck = 2.2 - m * m * 0.5;
         if (front && y < neck - 0.35 && m < 1.9) {
            return this.skin(px, py, seed, 0.95);
         }
         if (front && y < neck && m < 2.2) {
            return shade(shirt, 0.8);
         }
         // a bodice over the shirt, laced in front
         double top = front ? 3.3 - (m > 2.4 ? 3.3 : 0) : m > 1.6 ? 0 : 2.0;
         if (y > top) {
            if (front && m < 0.75 && y > 3.3) {
               double lace = (y * 1.1) % 1.0;
               return Math.abs(m - lace * 0.75) < 0.14 ? shade(0xd8cfb8, 0.95) : shade(shirt, 0.86);
            }
            return front && in(m, 0.75, 0.95) || y - top < 0.25 ? shade(dress, 0.68) : dress;
         }
         return shirt;
      }
      // a shirt, open at the neck
      if (front && y < 2.6 && m < (2.6 - y) * 0.42) {
         return this.skin(px, py, seed, 0.95);
      }
      if (front && y < 2.9 && m < (2.9 - y) * 0.42 + 0.25) {
         return shade(shirt, 0.72);
      }
      if (front && m < 0.12 && y < 7) {
         return shade(shirt, 0.76);
      }
      if (front && m < 0.27 && (in(y, 3.6, 4.0) || in(y, 5.6, 6.0))) {
         return shade(l.trim, 0.7);
      }
      if (l.longApron) {
         // the straps
         if (back && Math.abs(m - (3.2 - y * 0.27)) < 0.42 && y < 10.8 || front && Math.abs(m - (w / 2.0 - 1.6)) < 0.42 && y < 3) {
            return l.who.equals("marrit") ? leather(l.apron, px, py, seed) : shade(plain(l.apron, px, py, seed), 0.88);
         }
      } else if (this.id % 3 == 1 && Math.abs(m - (back ? Math.abs(y - 6) * 0.3 + 0.6 : 2.2)) < 0.3 && !l.who.startsWith("folk16") && !l.child) {
         return leather(0x4a3222, px, py, seed); // braces
      }
      if (y > 11.2) {
         return cloth(l.legs, Look.Weave.PLAIN, x, y, px, py, seed);
      }
      shirt = Math.sin(y * 3.1 + x * 1.1 + this.id) > 0.9 ? shade(shirt, 0.88) : shirt;
      return this.dust(shirt, 0.4 * Math.clamp(y / 8, 0, 1), px, py, seed);
   }

   private int over(int side, double x, double y, int w, int px, int py, int seed) {
      Look l = this.l;
      boolean front = side == FRONT, back = side == BACK, wall = side > BOTTOM;
      double m = Math.abs(x - w / 2.0);
      int c = this.coat(x, y, px, py, seed);
      if (l.worn == Look.Over.FUR) {
         // a fleece turned inside out
         double lump = soft(px, py, 3, seed) + 0.5 * soft(px, py, 2, seed + 1);
         c = shade(l.over, 0.66 + 0.42 * lump);
         boolean edge = front && m < 1.5 + y * 0.03;
         return side == BOTTOM ? 0 : edge ? (m < 1.05 + y * 0.03 ? 0 : shade(c, 1.12)) : wall && y > 10.4 + 0.6 * noise(px / 2, 2, seed) ? 0 : c;
      }
      if (l.worn == Look.Over.VEST) {
         if (side == BOTTOM) {
            return 0;
         }
         if (front) {
            double open = l.who.equals("folk15") || l.who.equals("folk14") ? 0.9 + y * 0.03 : Math.max(0, 1.9 - y * 0.42);
            if (m < open) {
               return 0;
            }
            if (m < open + 0.25) {
               return shade(c, 0.68);
            }
            if (l.tape && Math.abs(m - 2.1) < 0.36) {
               return py % 4 == 0 ? 0x3a3020 : shade(0xe6d178, 0.95); // a measuring tape round his neck
            }
            if (open < 0.3 && m < 0.3 && y % 1.5 < 0.5) {
               return shade(l.trim, 1.0);
            }
            if (in(m, 1.3, 3.0) && in(y, 7.4, 7.65)) {
               return shade(c, 0.6);
            }
            if (l.who.equals("folk22") && Math.abs(y - 7.9 - Math.sin(m) * 0.5) < 0.13 && x > w / 2.0 && m < 2.6) {
               return 0xc9b26a; // a watch chain; there is no watch
            }
            return c;
         }
         if (back && in(y, 8.2, 8.5)) {
            return shade(c, 0.66);
         }
         return y < 0.3 && wall ? shade(c, 0.75) : !front && !back && wall && y < 2.5 ? 0 : c;
      }
      // coats
      if (side == BOTTOM) {
         return shade(c, 0.6);
      }
      if (back) {
         return m < 0.12 ? shade(c, 0.68) : l.who.equals("osbert") && in(y, 9.0, 9.35) ? shade(l.trim, 0.8) : Math.abs(m - 1.9 - Math.abs(y - 5) * 0.12) < 0.1 ? shade(c, 0.84) : c;
      }
      if (!front) {
         return wall && Math.abs(x - 2) < 0.12 ? shade(c, 0.76) : c;
      }
      switch (l.who) {
         case "osbert" -> {
            // livery: two rows of brass, kept bright, and braid
            if (m < 0.13) {
               return shade(c, 0.6);
            }
            double row = (y - 0.9) % 1.9;
            if (y > 0.9 && Math.hypot(m - 1.55, row - 0.5) < 0.36) {
               return Math.hypot(m - 1.45, row - 0.4) < 0.16 ? 0xf6e2a4 : l.trim;
            }
            if (Math.abs(row - 0.5) < 0.12 && m < 1.3 && y > 0.9) {
               return shade(l.trim, 0.78);
            }
            return y < 0.8 && m > 1.4 ? shade(c, 1.15) : c;
         }
         case "greer" -> {
            double open = y < 3.2 ? 1.35 - y * 0.35 : 0;
            if (m < open) {
               return shade(LINEN, 0.96 + 0.08 * Math.sin(y * 6)); // a white cravat
            }
            double flap = x - (w / 2.0 + 1.0); // buttoned over, to one side
            if (y >= 3.2 && Math.abs(flap) < 0.13) {
               return shade(c, 0.62);
            }
            if (y > 3.4 && Math.abs(flap - 0.5) < 0.24 && (y - 3.4) % 1.7 < 0.48) {
               return l.trim;
            }
            return y < 3.2 && m < open + 0.7 ? shade(c, m > open + 0.52 ? 0.66 : 1.15) : c;
         }
         case "folk10" -> {
            double cross = x - (1.0 + y * 0.62);
            if (Math.abs(cross) < 0.62) {
               return Math.abs(cross) > 0.48 ? 0x9a9078 : shade(plain(0xd9cfb6, px, py, seed), 1.0);
            }
            return m < 0.13 ? shade(c, 0.6) : in(m, 0.35, 0.8) && x > w / 2.0 && y % 1.7 < 0.45 ? l.trim : m < 1.9 && Math.abs(y % 1.7 - 0.2) < 0.13 ? shade(0xd9cfb6, 0.85) : c;
         }
         case "folk9" -> {
            double open = 1.3 + y * 0.06;
            return m < open ? 0 : m < open + 0.3 ? shade(c, 0.66) : in(m, open + 0.5, open + 0.95) && y % 3.2 < 0.8 ? shade(WOOD, 0.9) : c;
         }
         default -> {
            double open = Math.max(0.0, 1.2 - y * 0.5);
            return m < open ? 0 : m < 0.13 ? shade(c, 0.6) : in(m, 0.2, 0.6) && x > w / 2.0 && y % 1.9 < 0.42 && y > 1 ? 0x4a4642 : m < open + 0.6 && y < 2.8 ? shade(c, 1.3) : c;
         }
      }
   }

   private int things(String part, int side, double x, double y, int w, int h, int px, int py, int seed) {
      boolean front = side == FRONT, back = side == BACK, wall = side > BOTTOM;
      switch (part) {
         case "thing_shaft", "thing_hook", "thing_hook2":
            return shade(this.l.thing == Look.Thing.LADLE ? IRON : this.l.thing == Look.Thing.ROD ? 0xa98a4c : this.l.thing == Look.Thing.CROOK ? 0x9a7648 : WOOD, 0.78 + 0.3 * noise(w > h ? py : px, (w > h ? px : py) / 3, seed) + (this.l.thing == Look.Thing.ROD && wall && py % 14 < 2 ? -0.25 : 0));
         case "thing_iron", "thing_iron2":
            return shade(IRON, (this.l.thing == Look.Thing.HAMMER ? 0.62 : 0.85) + 0.18 * soft(px, py, 3, seed) + (wall && (x < 0.3 || x > w - 0.3 || y < 0.3 || y > h - 0.3) ? 0.3 : 0));
         case "thing_straw":
            return wall && y > h - 1.2 * noise(px, 1, seed) ? 0 : wall && in(y, 1.0, 1.5) ? 0x6b3a2a : shade(STRAW, 0.7 + 0.4 * noise(px, 0, seed));
         case "thing_rag": {
            int c = plain(0xe2d9a8, px, py, seed);
            return wall && y > h - 0.7 * noise(px / 2, 1, seed) ? 0 : wall && y > 2.2 ? mix(c, 0x6b6248, 0.5 * soft(px, py, 3, seed)) : c;
         }
         case "thing_reel":
            return shade(WOOD, 0.6 + 0.3 * noise(px, py, seed));
         case "thing_coal":
            return shade(0x2a2829, 0.8 + 0.4 * noise(px, py, seed));
         case "thing_book":
            return side == TOP ? (Math.abs(x - w / 2.0) < 0.15 ? 0x8d8068 : Math.min(Math.min(x, w - x), Math.min(y, h - y)) < 0.3 ? 0x5a2f2a : py % 3 == 1 && in(x, 0.6, w - 0.6) && noise(px / 2, py, seed) > 0.25 ? 0x9a8f7a : 0xe9e1cc) : side == BOTTOM ? leather(0x6a322c, px, py, seed) : 0xd9d0b8;
         case "thing_grip":
            return (px + py) % 3 == 0 ? 0x6b6258 : 0x2f2a28;
         case "thing_guard", "scabbard_guard":
            return shade(this.l.trim, 0.8 + 0.3 * noise(px, py, seed));
         case "scabbard_hilt":
            return y < 0.9 ? shade(this.l.trim, 1.05) : (px + py) % 3 == 0 ? 0x6b6258 : 0x2f2a28;
         case "thing_blade":
            if (side == RIGHT || side == LEFT) {
               double tip = side == RIGHT ? w - x : x;
               return tip < 1.8 && y < 1.5 - tip * 0.8 ? 0 : shade(0xb9c0c6, y > 1.5 ? 1.3 : in(y, 0.5, 0.8) ? 0.66 : 0.95 + 0.1 * soft(px * 0.5, py, 3, seed));
            }
            return shade(0xb9c0c6, side == BOTTOM ? 1.3 : 0.8);
         case "scabbard":
            return y < 0.8 || y > h - 1.3 ? shade(this.l.trim, 0.9 + 0.2 * noise(px, py, seed)) : in(y, 4.4, 4.9) ? shade(this.l.trim, 0.8) : leather(0x2b2524, px, py, seed);
         case "basket_arch": {
            if (!front && !back) {
               return shade(WOOD, 0.85 + 0.2 * noise(px, py, seed));
            }
            double r = Math.hypot((x - w / 2.0) / (w / 2.0), (y - h) / (double)h);
            return in(r, 0.82, 1.02) ? shade(WOOD, 0.8 + 0.3 * noise(px, py, seed)) : 0;
         }
         case "basket_body": {
            if (!wall) {
               return shade(WOOD, 0.55);
            }
            int cell = Math.floorDiv(px, 3) + Math.floorDiv(py, 2);
            return y < 0.5 ? shade(0xa9824e, 1.1) : shade(0xa9824e, (cell % 2 == 0 ? 0.98 : 0.68) + 0.12 * noise(px, py, seed));
         }
         case "basket_top": {
            if (this.l.who.equals("ansel")) { // thyme, and something that flowers
               double n = noise(px / 2, py / 2, seed);
               return wall && y < 1.1 * noise(px, 2, seed) ? 0 : n > 0.9 ? 0xb48ad0 : n > 0.8 ? 0xe6e0c0 : shade(0x4f7a3c, 0.7 + 0.6 * n);
            }
            return shade(plain(0xe8e4da, px, py, seed), 0.85 + 0.15 * Math.sin(x * 2 + y * 1.3)); // washing
         }
         case "doll":
            return y < 2.4 ? plain(0xb04a4a, px, py, seed) : wall && (x < 0.25 || x > w - 0.25) ? 0 : plain(0xb04a4a, px, py, seed + 1);
         case "doll_head":
            return front ? in(y, 0.9, 1.2) && (Math.abs(x - 0.6) < 0.14 || Math.abs(x - 1.4) < 0.14) ? 0x2a2220 : y < 0.5 ? 0x7a4a22 : 0xe6d3b4 : side == BOTTOM ? 0xe6d3b4 : shade(0x7a4a22, 0.8 + 0.4 * noise(px, py, seed));
         case "roll": {
            if (front || back) { // the ends: a spiral
               return Math.sin(Math.hypot(x - 1, y - 1) * 11) > 0.2 ? 0xe4d6b0 : 0x9a8660;
            }
            double along = side <= BOTTOM ? y : x;
            return in(along, 5.9, 6.8) ? 0x3f7f86 : shade(0xe0d1a8, 0.85 + 0.2 * soft(px, py, 5, seed) - (noise(px / 2, py / 2, seed) > 0.93 ? 0.25 : 0));
         }
         case "baby": {
            int c = cloth(this.l.shawl, this.l.shawlWeave, x, y, px, py, seed);
            return shade(c, 0.88 + 0.12 * Math.sin(x * 1.5 - y * 2.2));
         }
         case "baby_head": {
            if (front) {
               return y < 0.7 ? plain(0xe9e2d2, px, py, seed) : in(y, 1.5, 1.72) && in(Math.abs(x - 1.5), 0.45, 0.95) ? 0x8a5a44 : in(y, 2.15, 2.35) && Math.abs(x - 1.5) < 0.25 ? 0xb0604e : Math.hypot(Math.abs(x - 1.5) - 0.9, y - 2.0) < 0.3 ? mix(this.l.skin, 0xd87a66, 0.4) : shade(this.l.skin, 1.08);
            }
            return plain(0xe9e2d2, px, py, seed);
         }
         case "keys": {
            // a ring of keys to a tower that was sold for its stones
            if (!wall || front || back) {
               return 0;
            }
            double r = Math.hypot(x - 1.5, y - 1.0);
            if (in(r, 0.55, 0.85)) {
               return shade(this.l.trim, 1.0);
            }
            return y > 1.7 && y < 3.0 + noise(px / 3, 0, seed) && px % 4 < 2 ? shade(px / 4 % 2 == 0 ? IRON : this.l.trim, y > 3.0 ? 1.1 : 0.85) : 0;
         }
         default:
            return 0xff00ff;
      }
   }

   // ---------------------------------------------------------------- the face

   private int face(double x, double y, int px, int py, int seed) {
      Look l = this.l;
      double m = Math.abs(x - 4), old = l.age / 3.0;
      int c = this.skin(px, py, seed, 1.02), dark = mix(shade(l.skin, 0.62), 0x7a3a28, 0.25), deep = shade(l.skin, 0.5);
      // the bones
      c = mix(c, dark, Math.clamp((m - 2.7) / 1.5, 0, 1) * (l.child ? 0.15 : 0.42) + Math.clamp((y - 6.9) / 1.6, 0, 1) * 0.28);
      c = mix(c, dark, Math.clamp((1.9 - y) / 1.4, 0, 1) * (l.cut == Look.Hair.BALD || l.cut == Look.Hair.TUFTS ? 0.08 : 0.45));
      boolean thin = l.width == 7 && !l.child && l.age >= 2 || l.who.equals("folk12");
      if (thin) { // hollow under the cheekbones
         c = mix(c, dark, Math.max(0, 0.5 - Math.hypot((m - 2.7) * 0.8, y - 6.0) * 0.45));
      }
      double rosy = l.child ? 0.42 : l.who.equals("cook") || l.who.equals("folk2") ? 0.55 : 0.28;
      c = mix(c, 0xcc6450, Math.max(0, rosy - Math.hypot((m - 2.4) * 0.8, y - 5.6) * rosy));
      if (l.who.equals("marrit")) { // soot, wiped with the back of a hand
         c = mix(c, 0x241c1a, 0.5 * Math.clamp(1.2 - Math.hypot((x - 2.2) * 0.45 + (y - 5.6) * 0.3, (y - 5.5) * 1.1), 0, 1) * soft(px, py, 3, 9));
      }
      c = this.dust(c, 0.18, px, py, seed + 2);

      // lines that have been earned
      if (l.age >= 2) {
         if ((in(y, 1.95, 2.15) || l.age >= 3 && in(y, 2.55, 2.75)) && m < 2.2 && noise(px / 3, (int)(y * 2), 7 + this.id) > 0.28) {
            c = shade(c, 0.86);
         }
         if (Math.abs(m - 1.15 - (y - 5.4) * 0.45) < 0.13 && in(y, 5.5, 6.9)) {
            c = mix(c, deep, l.age >= 3 ? 0.36 : l.woman ? 0.14 : 0.26);
         }
         if (in(m, 2.9, 3.7) && (Math.abs(y - 4.25 - (m - 2.9) * 0.3) < 0.1 || Math.abs(y - 4.6) < 0.1 && l.age >= 3)) {
            c = mix(c, deep, 0.35); // crow's feet
         }
      }

      // eyes: children's are larger and lower
      double eyeY = l.child ? 4.75 : 4.35, wide = l.child ? 0.95 : 0.86, high = l.child ? 0.62 : l.age >= 3 ? 0.36 : l.woman ? 0.5 : 0.42;
      if (l.who.equals("greer")) {
         high = 0.44;
      }
      double ex = m - 1.95, ey = y - eyeY;
      if (Math.abs(ex) < wide && ey > -high && ey < high) {
         if (ey < -high + 0.25) {
            return l.woman || l.child ? 0x241612 : mix(shade(l.hair, 0.45), 0x2a1c18, 0.6);
         }
         double iris = x < 4 ? x - 2.12 : x - 5.88;
         double r = l.child ? 0.45 : 0.37;
         if (Math.abs(iris) < r) {
            return Math.abs(iris) < 0.14 && ey < high - 0.2 ? 0x100e0d : Math.abs(iris + 0.25) < 0.13 && ey < 0 ? mix(l.eyes, 0xffffff, 0.75) : ey < 0.0 ? shade(l.eyes, 0.78) : shade(l.eyes, 1.2);
         }
         return ex > wide - 0.25 ? 0xcbc2b6 : 0xeee7dc;
      }
      if (l.woman && !l.child && Math.abs(ex - wide - 0.1) < 0.14 && in(ey, -high - 0.05, -high + 0.25)) {
         return 0x2a1a16; // lashes
      }
      if (Math.abs(ex) < wide + 0.05 && in(ey, -high - 0.27, -high)) {
         c = mix(c, dark, 0.4);
      }
      if (Math.abs(ex) < wide && in(ey, high, high + 0.27) && l.age >= 1) {
         c = mix(c, 0x7a4a48, 0.12 + 0.35 * old); // tired
      }

      // brows tell most of it
      double tilt, lift, thick;
      switch (l.who) {
         case "osbert" -> { tilt = -0.18; lift = 1.45; thick = 0.42; }
         case "marrit" -> { tilt = 0.24; lift = 0.98; thick = 0.27; }
         case "greer" -> { tilt = -0.1; lift = 1.22; thick = 0.18; }
         case "ansel" -> { tilt = -0.3; lift = 1.12; thick = 0.14; }
         case "posy" -> { tilt = -0.12; lift = 1.5; thick = 0.15; }
         case "cook" -> { tilt = -0.22; lift = 1.35; thick = 0.33; }
         default -> {
            tilt = (this.id % 7 - 3) * 0.08;
            lift = 1.05 + this.id % 5 * 0.08 + (l.child ? 0.25 : 0);
            thick = l.child || l.woman ? 0.15 : 0.2 + this.id % 3 * 0.06;
         }
      }
      double by = ey + lift + (x > 4 && l.who.equals("marrit") ? 0.16 : 0) - (1.95 - m) * -tilt;
      by = ey + lift - (m - 1.95) * -tilt * -1;
      if (in(m, 1.0, 2.95) && Math.abs(by) < thick * (1.1 - 0.25 * Math.abs(m - 1.7)) && (thick < 0.4 || noise(px, py, 3) > 0.12)) {
         return l.cut == Look.Hair.TUFTS && l.who.equals("osbert") ? shade(l.hair, 0.9 + 0.1 * noise(px, py, 2)) : shade(l.hair, l.age >= 3 ? 0.78 : 0.66);
      }

      // the nose, where none stands out
      if (l.nose == 0) {
         if (in(y, 4.4, 5.6) && in(x, 3.45, 3.7) && !l.child) {
            return mix(c, dark, 0.3);
         }
         if (in(y, 5.5, 5.8) && m < 0.48) {
            return mix(c, deep, m > 0.24 ? 0.55 : 0.2);
         }
      } else if (m < 1.1 && in(y, 5.7, 6.05)) {
         c = mix(c, deep, 0.35); // its shadow
      }

      // the mouth
      double up, half, at = l.child ? 6.75 : 6.66;
      switch (l.who) {
         case "osbert" -> { up = 0.02; half = 0.95; }
         case "marrit" -> { up = x > 4 ? 0.28 : -0.05; half = 1.05; }
         case "greer" -> { up = 0.24; half = 1.05; }
         case "ansel" -> { up = -0.14; half = 0.8; }
         case "posy" -> { up = 0.3; half = 0.75; }
         case "cook" -> { up = 0.25; half = 1.1; }
         case "folk12" -> { up = -0.2; half = 1.0; }
         case "folk7" -> { up = x > 4 ? 0.5 : 0.1; half = 1.0; }
         default -> { up = (this.id % 5 - 1) * 0.1; half = 0.8 + this.id % 4 * 0.08; }
      }
      double my = y - at + Math.max(0, m - 0.35) * up;
      boolean mouth = m < half && Math.abs(my) < 0.14, lip = m < half - 0.25 && in(my, 0.14, 0.42);
      if (mouth && l.beard != Look.Beard.FULL && l.beard != Look.Beard.LONG) {
         return l.who.equals("folk7") && m < 0.3 ? 0xece4d8 : mix(shade(l.skin, 0.45), 0x7c2a24, 0.45); // a tooth short
      }
      double beard = this.cover(m, y, -1);
      if (beard > 0) {
         return mix(c, this.beard(px, py, seed), beard * (0.72 + 0.28 * noise(px, py, 8)));
      }
      if (lip) {
         return mix(c, 0xb0483e, l.woman && !l.child ? 0.55 : 0.25);
      }
      if (l.beard == Look.Beard.MOUSTACHE && in(y, 6.0, 6.3) && m < 1.4) {
         c = mix(c, deep, 0.3);
      }
      if (l.freckles && in(y, 4.9, 6.0) && in(m, 0.5, 3.0) && noise(px, py, 11) > 0.86) {
         return mix(c, 0x96563a, 0.5);
      }
      if (l.scar && Math.abs(x - 2.0 + (y - 4.5) * 0.3) < 0.14 && in(y, 2.6, 6.4)) {
         return mix(c, 0xf0cdb8, 0.7);
      }
      return c;
   }
}
