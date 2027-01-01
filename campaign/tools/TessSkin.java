import com.huntercampaign.client.TessParts;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.Random;
import javax.imageio.ImageIO;

/**
 * Paints Tess. From the repo's root:
 *   javac -d campaign/build/skin campaign/src/main/java/com/huntercampaign/client/TessParts.java campaign/tools/TessSkin.java
 *   java -cp campaign/build/skin TessSkin campaign/src/main/resources/assets/hunter_campaign/textures/entity/tess.png
 */
public final class TessSkin {
   static final int K = TessParts.DENSE;
   static final int SKIN = 0xd9a882, HAIR = 0x6e3520, COAT = 0x4d5a3b, LINEN = 0xcdbf9f, SCARF = 0xa03a2c, LEATHER = 0x6a4428, DARK = 0x3d2a1e, TROUSERS = 0x4a4440, IRON = 0x9aa0a6, BRASS = 0xc09a4a;
   static final int TOP = 0, BOTTOM = 1, RIGHT = 2, FRONT = 3, LEFT = 4, BACK = 5;
   interface Painter {
      int color(String part, int side, double x, double y, int w, int h, int px, int py);
   }

   static Painter painter = TessSkin::color;
   static BufferedImage img = new BufferedImage(TessParts.W * K, TessParts.H * K, BufferedImage.TYPE_INT_ARGB);

   public static void main(String[] args) throws Exception {
      sheet(TessParts.ALL, args[0]);
   }

   static void sheet(java.util.List<TessParts.Part> parts, String out) throws Exception {
      for (TessParts.Part part : parts) {
         TessParts.Box b = part.box();
         int w = b.w(), h = b.h(), d = b.d(), u = b.u(), v = b.v();
         face(part.name(), TOP, u + d, v, w, d);
         face(part.name(), BOTTOM, u + d + w, v, w, d);
         face(part.name(), RIGHT, u, v + d, d, h);
         face(part.name(), FRONT, u + d, v + d, w, h);
         face(part.name(), LEFT, u + d + w, v + d, d, h);
         face(part.name(), BACK, u + d + w + d, v + d, w, h);
      }
      ImageIO.write(img, "png", new File(out));
   }

   static void face(String part, int side, int u, int v, int w, int h) {
      for (int py = 0; py < h * K; py++) {
         for (int px = 0; px < w * K; px++) {
            double x = (px + 0.5) / K, y = (py + 0.5) / K;
            int c = painter.color(part, side, x, y, w, h, px, py);
            if (c == 0) {
               continue;
            }
            // lit from above, a little darker towards the foot of each part and along its edges
            double lit = side == TOP ? 1.08 : side == BOTTOM ? 0.72 : side == FRONT ? 1.0 : side == BACK ? 0.95 : 0.9;
            if (side > BOTTOM && !part.equals("head")) {
               lit *= 1.04 - 0.12 * y / h;
               double edge = Math.min(x, w - x);
               lit *= edge < 0.3 ? 0.88 : 1.0;
            }
            img.setRGB(u * K + px, v * K + py, 0xFF000000 | shade(c & 0xFFFFFF, lit));
         }
      }
   }

   static int shade(int c, double f) {
      int r = (int)Math.clamp((c >> 16 & 255) * f, 0, 255), g = (int)Math.clamp((c >> 8 & 255) * f, 0, 255), b = (int)Math.clamp((c & 255) * f, 0, 255);
      return r << 16 | g << 8 | b;
   }

   static double noise(int x, int y, int seed) {
      return new Random((x * 73856093L ^ y * 19349663L ^ seed * 83492791L) * 2654435761L).nextDouble();
   }

   /** Soft noise over cells of this many dots. */
   static double soft(double x, double y, double cell, int seed) {
      double gx = x / cell, gy = y / cell;
      int ix = (int)Math.floor(gx), iy = (int)Math.floor(gy);
      double fx = gx - ix, fy = gy - iy;
      fx = fx * fx * (3 - 2 * fx);
      fy = fy * fy * (3 - 2 * fy);
      return (noise(ix, iy, seed) * (1 - fx) + noise(ix + 1, iy, seed) * fx) * (1 - fy) + (noise(ix, iy + 1, seed) * (1 - fx) + noise(ix + 1, iy + 1, seed) * fx) * fy;
   }

   static int cloth(int c, int px, int py, int seed) {
      double weave = (px + py) % 2 == 0 ? 0.025 : -0.025;
      return shade(c, 0.9 + 0.2 * soft(px, py, 7, seed) + weave + 0.04 * (noise(px, py, seed) - 0.5));
   }

   static int leather(int c, int px, int py, int seed) {
      double crack = soft(px, py, 3, seed + 5) > 0.78 ? -0.12 : 0;
      return shade(c, 0.88 + 0.24 * soft(px, py, 9, seed) + crack + 0.05 * (noise(px, py, seed) - 0.5));
   }

   static int hair(int px, int py, int seed, boolean across) {
      double strand = noise(across ? py / 1 : px, 0, seed), wave = soft(px, py, 6, seed + 1);
      return shade(HAIR, 0.72 + 0.38 * strand + 0.24 * wave);
   }

   static boolean in(double v, double a, double b) {
      return v >= a && v < b;
   }

   static int color(String part, int side, double x, double y, int w, int h, int px, int py) {
      int seed = part.hashCode() * 31 + side;
      boolean front = side == FRONT, back = side == BACK;
      switch (part) {
         case "head":
            return side == FRONT ? face(x, y, px, py) : side == BOTTOM || side != TOP && y > 5.5 && side != BACK ? skin(px, py, seed, 0.92) : hair(px, py, seed, side == TOP);
         case "hat": {
            if (side == BOTTOM) {
               return 0;
            }
            if (side == TOP) {
               double part0 = Math.abs(x - 3.1);
               return part0 < 0.13 ? shade(HAIR, 0.55) : hair(px, py, seed, false);
            }
            double rag = 0.9 * noise(px / 2, 3, seed) + 0.5 * soft(px, 0, 5, seed);
            if (front) {
               // parted off the middle, swept to both sides
               double fringe = x < 3.1 ? 1.2 + (3.1 - x) * 0.95 : 1.1 + (x - 3.1) * 0.62;
               if (x < 0.8 || x > 7.25) {
                  fringe = 5.0;
               }
               return y < fringe + rag * 0.5 ? hair(px, py, seed, false) : 0;
            }
            if (back) {
               return y < 7.1 + rag * 0.5 ? hair(px, py, seed, false) : 0;
            }
            // the sides: to the ear, longer in front of it
            double toFace = side == RIGHT ? w - x : x;
            double low = toFace < 1.3 ? 6.0 : toFace < 3.6 ? 3.7 : 6.6;
            return y < low + rag * 0.5 ? hair(px, py, seed, false) : 0;
         }
         case "braid": {
            if (y > 7.0 && y < 7.7 && side > BOTTOM) {
               return leather(SCARF, px, py, seed);
            }
            double twist = ((y * 1.1 + (x < w / 2.0 ? x : w - x) * 0.8) % 1.0 + 1.0) % 1.0;
            return shade(hair(px, py, seed, false), twist < 0.22 ? 0.66 : 1.06);
         }
         case "body":
            if (front && in(x, 2.8, 5.2) && y < 3.2) {
               return Math.abs(x - 4) < (1.6 - y * 0.7) * 0.6 ? skin(px, py, seed, 0.94) : cloth(LINEN, px, py, seed);
            }
            return cloth(y > 9 ? TROUSERS : LINEN, px, py, seed);
         case "coat":
            return coat(side, x, y, w, px, py, seed);
         case "skirt_right", "skirt_left", "skirt_back", "side_right", "side_left": {
            if (side == TOP) {
               return cloth(COAT, px, py, seed);
            }
            double hem = h - 0.35 * soft(px, 0, 4, seed) - (side == BOTTOM ? 9 : 0);
            if (side > BOTTOM && y > hem) {
               return 0;
            }
            boolean inside = front && part.equals("skirt_back") || back && (part.equals("skirt_right") || part.equals("skirt_left"));
            if (inside) {
               return shade(cloth(LINEN, px, py, seed), 0.62);
            }
            int c = cloth(COAT, px, py, seed);
            if (part.equals("skirt_back") && Math.abs(x - 4) < 0.14 && y > 1.5) {
               return shade(c, 0.55);
            }
            // mud and rain from below, a stitched hem
            double mud = Math.clamp((y - h * 0.55) / (h * 0.45), 0, 1) * (0.35 + 0.65 * soft(px, py, 5, seed + 9));
            c = mix(c, 0x5a4a38, mud * 0.65);
            return side > BOTTOM && in(y, h - 1.15, h - 0.95) && px % 3 != 0 ? shade(c, 1.28) : c;
         }
         case "scarf": {
            double fold = Math.sin(y * 4.2 + Math.sin(x * 1.1 + side) * 0.9);
            return shade(cloth(SCARF, px, py, seed), 0.92 + 0.14 * fold);
         }
         case "scarf_tail": {
            if (side > BOTTOM && y > h - 0.9 && px % 3 == 2) {
               return 0; // a fringe
            }
            int c = cloth(SCARF, px, py, seed);
            return side > BOTTOM && (in(y, 4.6, 4.95) || in(y, 5.3, 5.5)) ? mix(c, LINEN, 0.75) : shade(c, 0.95 + 0.08 * Math.sin(x * 4));
         }
         case "right_arm", "left_arm":
            return side == BOTTOM || y > 9.6 && side != TOP ? skin(px, py, seed, 0.95) : sleeve(x, y, px, py, seed);
         case "right_cuff", "left_cuff": {
            if (side <= BOTTOM) {
               return leather(DARK, px, py, seed);
            }
            // a bracer, laced on the inside
            int c = leather(LEATHER, px, py, seed);
            if (y < 0.4 || y > h - 0.4) {
               return shade(c, 0.68);
            }
            boolean inner = part.startsWith("right") ? side == LEFT : side == RIGHT;
            return inner && Math.abs(Math.abs(x - w / 2.0) - ((y * 1.25) % 1.0)) < 0.14 ? LINEN : c;
         }
         case "shoulder": {
            int c = leather(LEATHER, px, py, seed);
            if (side > BOTTOM) {
               if (y > h - 0.45) {
                  return shade(c, 0.66);
               }
               if (in(y, h - 0.95, h - 0.7) && px % 4 == 1) {
                  return BRASS;
               }
               return in(y, 1.0, 1.2) ? shade(c, 0.7) : c;
            }
            return c;
         }
         case "right_leg", "left_leg": {
            int c = cloth(TROUSERS, px, py, seed);
            // a patch on the one knee
            return part.startsWith("left") && front && in(x, 0.9, 3.1) && in(y, 3.4, 5.4) ? shade(cloth(LEATHER, px, py, seed), x < 1.1 || x > 2.9 || y < 3.6 || y > 5.2 ? px % 2 == 0 ? 1.35 : 0.8 : 1.05) : c;
         }
         case "right_boot", "left_boot": {
            int c = leather(DARK, px, py, seed);
            if (side > BOTTOM) {
               if (y < 0.9) {
                  return shade(leather(LEATHER, px, py, seed), y > 0.7 ? 0.7 : 1.0);
               }
               if (in(y, 2.5, 3.0)) {
                  return front && in(x, 1.5, 2.3) ? IRON : leather(LEATHER, px, py, seed);
               }
               if (y > h - 0.55) {
                  return shade(c, 0.55);
               }
               c = mix(c, 0x6b5842, Math.clamp((y - 3.2) / 2.4, 0, 1) * soft(px, py, 4, seed + 3) * 0.7);
            }
            return c;
         }
         case "belt": {
            int c = leather(DARK, px, py, seed);
            if (front && in(x, 3.1, 4.9)) {
               boolean rim = x < 3.4 || x > 4.6 || y < 0.35 || y > 1.65;
               return rim ? shade(BRASS, 0.9 + 0.3 * noise(px, py, 1)) : Math.abs(x - 4) < 0.14 ? shade(BRASS, 0.8) : shade(c, 0.7);
            }
            return side > BOTTOM && (y < 0.25 || y > 1.75) ? shade(c, 1.35) : c;
         }
         case "pouch": {
            int c = leather(LEATHER, px, py, seed);
            if (front && in(x, 1.25, 1.75) && in(y, 1.0, 1.6)) {
               return BRASS;
            }
            return side > BOTTOM && in(y, 1.1, 1.35) ? shade(c, 0.6) : side > BOTTOM && y < 1.1 ? shade(c, 1.12) : c;
         }
         case "quiver": {
            int c = leather(LEATHER, px, py, seed);
            return side == TOP ? 0x1c130d : side > BOTTOM && (y < 0.7 || in(y, 5.6, 6.1) || y > h - 0.5) ? shade(leather(DARK, px, py, seed), 1.1) : c;
         }
         case "bolts":
            return side == BOTTOM ? 0 : side == TOP ? cloth(LINEN, px, py, seed) : px % 3 == 0 ? 0 : shade(px % 3 == 1 ? 0xb8453a : 0xd8ccb0, 0.9 + 0.2 * noise(px, py, seed));
         default:
            return 0xff00ff;
      }
   }

   static int sleeve(double x, double y, int px, int py, int seed) {
      int c = cloth(COAT, px, py, seed);
      // creases at the elbow
      return in(y, 4.6, 6.2) && Math.sin(y * 7 + x * 1.6) > 0.72 ? shade(c, 0.8) : c;
   }

   static int coat(int side, double x, double y, int w, int px, int py, int seed) {
      int c = cloth(COAT, px, py, seed);
      if (side == FRONT) {
         double open = y < 4.2 ? 1.25 - y * 0.27 : 0.12; // open at the neck, buttoned below
         double off = Math.abs(x - 4);
         if (off < open) {
            return 0;
         }
         if (y < 4.6 && off < open + 0.75) {
            return shade(c, off > open + 0.6 ? 0.66 : 1.16); // lapels
         }
         // the quiver's strap from the left shoulder to the right hip
         double strap = x - (6.6 - y * 0.55);
         if (Math.abs(strap) < 0.55) {
            return Math.abs(strap) > 0.42 ? shade(leather(LEATHER, px, py, seed), 0.6) : Math.hypot(strap, y - 3.0) < 0.42 ? BRASS : leather(LEATHER, px, py, seed);
         }
         if (in(x, 4.35, 4.75) && (in(y, 5.2, 5.6) || in(y, 7.0, 7.4) || in(y, 8.8, 9.2))) {
            return BRASS;
         }
         if (in(x, 0.9, 2.9) && in(y, 6.4, 6.65)) {
            return shade(c, 0.62); // a pocket
         }
      } else if (side == BACK) {
         double strap = x - (1.4 + y * 0.55);
         if (Math.abs(strap) < 0.55) {
            return Math.abs(strap) > 0.42 ? shade(leather(LEATHER, px, py, seed), 0.6) : leather(LEATHER, px, py, seed);
         }
         if (Math.abs(x - 4) < 0.12) {
            return shade(c, 0.72);
         }
      } else if (side > BOTTOM && Math.abs(x - w / 2.0) < 0.12) {
         return shade(c, 0.76);
      }
      return c;
   }

   static int mix(int a, int b, double f) {
      int r = 0;
      for (int s = 0; s <= 16; s += 8) {
         r |= (int)Math.round((a >> s & 255) * (1 - f) + (b >> s & 255) * f) << s;
      }
      return r;
   }

   static int skin(int px, int py, int seed, double lit) {
      return shade(SKIN, lit * (0.97 + 0.05 * soft(px, py, 6, seed)));
   }

   static int face(double x, double y, int px, int py) {
      int c = skin(px, py, 77, 1.02);
      double m = Math.abs(x - 4), off = m;
      // cheekbones, jaw, the shade under the hair
      c = mix(c, 0xa8694c, Math.clamp((m - 2.7) / 1.5, 0, 1) * 0.45 + Math.clamp((y - 6.9) / 1.6, 0, 1) * 0.3);
      c = mix(c, 0x8a5238, Math.clamp((1.9 - y) / 1.4, 0, 1) * 0.5);
      c = mix(c, 0xc8705a, Math.max(0, 0.34 - Math.hypot((m - 2.35) * 0.8, y - 5.55) * 0.34)); // wind-burnt cheeks
      // eyes
      double ex = m - 1.95, ey = y - 4.35;
      if (Math.abs(ex) < 0.88 && ey > -0.5 && ey < 0.5) {
         if (ey < -0.25) {
            return 0x2c1812;
         }
         double iris = x < 4 ? x - 2.15 : x - 5.85;
         if (Math.abs(iris) < 0.38) {
            return Math.abs(iris) < 0.13 && ey < 0.25 ? 0x14120f : ey < 0.0 ? 0x4e6a58 : 0x7d9a78;
         }
         return ey > 0.25 ? mix(c, 0x8a5238, 0.4) : ex > 0.62 ? 0xc9c0b4 : 0xece5da;
      }
      if (Math.abs(ex) < 0.95 && in(ey, -0.75, -0.5)) {
         return mix(c, 0x8a5238, 0.35); // lid
      }
      // brows, the left one a touch higher: she doubts you
      double by = ey + (x > 4 ? 1.3 : 1.08) - (m - 1.1) * 0.1;
      if (in(m, 1.0, 2.95) && Math.abs(by) < 0.2) {
         return shade(HAIR, 0.72);
      }
      // nose
      if (in(y, 4.0, 5.6) && in(x, 3.4, 3.7)) {
         return mix(c, 0xa8694c, 0.35);
      }
      if (in(y, 5.5, 5.8) && off < 0.52) {
         return mix(c, 0x94553c, off > 0.25 ? 0.75 : 0.35);
      }
      // mouth, one corner up
      double my = y - 6.62 + (x > 4.5 ? (x - 4.5) * 0.3 : 0);
      if (off < 1.05 && Math.abs(my) < 0.14) {
         return 0x7c3a30;
      }
      if (off < 0.75 && in(my, 0.14, 0.42)) {
         return mix(c, 0xb25a4c, 0.6);
      }
      // freckles, and an old cut through the chin
      if (in(y, 4.95, 5.65) && in(m, 0.7, 2.9) && noise(px, py, 11) > 0.9) {
         return mix(c, 0x96563a, 0.5);
      }
      return Math.abs(x - 5.05 - (y - 7.2) * 0.4) < 0.13 && in(y, 6.95, 7.7) ? mix(c, 0xf0c8ae, 0.75) : c;
   }
}
