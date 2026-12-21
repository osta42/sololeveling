import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

/**
 * Draws the System's tooltip frames for Legendary Tooltips (owner, 2026-12-20). Run from the repo root:
 * java tools/GenTooltipFrames.java
 * Legendary's frame image is 128x128 with 16 frames of 64x16, frame i at u = (i / 8) * 64, v = (i % 8) * 16. In a frame,
 * the four 8x8 corners sit at the cell corners with the tooltip's border corner at pixel (3, 3) (mirrored for the others);
 * the 48x8 middles hold the top and bottom ornaments. Frames 0 to 3: common, uncommon, rare, epic; 4 to 9: material grades E to S.
 */
public class GenTooltipFrames {
   /** base, bright, dim for each rarity, matching the colour of the item's name: white, yellow, aqua, light purple */
   static final int[][] COLORS = {
      {0xFF8FA8C8, 0xFFDCE8F5, 0xFF4E6A8C},
      {0xFFFFD866, 0xFFFFF4C8, 0xFFB8862B},
      {0xFF4FD8FF, 0xFFD8FBFF, 0xFF2F86B0},
      {0xFFC77CFF, 0xFFF0D8FF, 0xFF7A3FB8},
      // frames 4 to 9: graded Silent Gear, by grade E, D, C, B, A, S (docs/GEAR.md), above the rarity frames
      {0xFF9AA3AE, 0xFFE2E6EB, 0xFF5A626C},
      {0xFF5FD98A, 0xFFD6FFE4, 0xFF2E8A52},
      {0xFF4FD8FF, 0xFFD8FBFF, 0xFF2F86B0},
      {0xFF5C8CFF, 0xFFD8E4FF, 0xFF2E4FB0},
      {0xFFC77CFF, 0xFFF0D8FF, 0xFF7A3FB8},
      {0xFFFFC23D, 0xFFFFF1C2, 0xFFB07A12}};

   public static void main(String[] args) throws Exception {
      BufferedImage image = new BufferedImage(128, 128, BufferedImage.TYPE_INT_ARGB);
      for (int i = 0; i < COLORS.length; i++) {
         frame(image, (i / 8) * 64, (i % 8) * 16, COLORS[i][0], COLORS[i][1], COLORS[i][2]);
      }
      File out = new File("src/main/resources/resourcepacks/names/assets/solo_leveling/textures/gui/tooltip_frames.png");
      out.getParentFile().mkdirs();
      ImageIO.write(image, "png", out);
      if (args.length > 0) {
         BufferedImage big = new BufferedImage(512, 512, BufferedImage.TYPE_INT_ARGB);
         for (int y = 0; y < 512; y++) {
            for (int x = 0; x < 512; x++) {
               int argb = image.getRGB(x / 4, y / 4);
               big.setRGB(x, y, argb >>> 24 == 0 ? 0xFF0A1220 : argb);
            }
         }
         ImageIO.write(big, "png", new File(args[0]));
      }
   }

   static void frame(BufferedImage img, int u, int v, int c, int bright, int dim) {
      // corners: an L bracket one pixel outside the border's corner, lit at its tip
      bracket(img, u + 2, v + 2, 1, 1, c, bright);
      bracket(img, u + 61, v + 2, -1, 1, c, bright);
      bracket(img, u + 2, v + 13, 1, -1, c, bright);
      bracket(img, u + 61, v + 13, -1, -1, c, bright);
      // top: a raised System tab over the border, a lit core and a spark in the middle
      for (int x = 22; x <= 41; x++) {
         set(img, u + x, v + 3, x < 24 || x > 39 ? dim : c);
      }
      for (int x = 26; x <= 37; x++) {
         set(img, u + x, v + 2, x >= 30 && x <= 33 ? bright : c);
      }
      set(img, u + 31, v + 1, bright);
      set(img, u + 32, v + 1, bright);
      // bottom: a short lit bar under the border
      for (int x = 26; x <= 37; x++) {
         set(img, u + x, v + 12, x < 28 || x > 35 ? dim : c);
      }
      for (int x = 30; x <= 33; x++) {
         set(img, u + x, v + 13, c);
      }
   }

   /** An L from (x, y): five pixels along x in direction dx, five along y in direction dy. */
   static void bracket(BufferedImage img, int x, int y, int dx, int dy, int c, int bright) {
      for (int k = 0; k < 5; k++) {
         set(img, x + dx * k, y, k == 0 ? bright : c);
         set(img, x, y + dy * k, k == 0 ? bright : c);
      }
   }

   static void set(BufferedImage img, int x, int y, int argb) {
      img.setRGB(x, y, argb);
   }
}
