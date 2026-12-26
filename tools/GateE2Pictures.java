import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.Files;
import java.util.Random;
import javax.imageio.ImageIO;

/**
 * The pictures and models of the wheat of gate e2 (docs/gates/e2-unreaped-field.md, section 4), all drawn here.
 * Run from the root of the project: java tools/GateE2Pictures.java
 */
public class GateE2Pictures {
   static final int[] STALK = {0x7e5a22, 0x9a7130, 0xb5883c, 0xcfa24e, 0xe2bb66}, EAR = {0x8a5c1e, 0xb07a28, 0xd09a38, 0xe8b84e, 0xf8d880}, FOOT = {0x5c4420, 0x745628, 0x8c6a32, 0xa58040, 0xb8924c};
   static final File ROOT = new File("src/main/resources/assets/gatee2");

   static class Pic {
      final BufferedImage i = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);

      void dot(int x, int y, int rgb) {
         if (x >= 0 && x < 16 && y >= 0 && y < 16) {
            this.i.setRGB(x, y, 0xFF000000 | rgb);
         }
      }

      void save(String name) throws Exception {
         File f = new File(ROOT, "textures/block/" + name + ".png");
         f.getParentFile().mkdirs();
         ImageIO.write(this.i, "png", f);
      }
   }

   /** Stalks from the bottom to this row, each with its own light; now and then a joint or a blade that hangs off. */
   static void stalks(Pic p, Random r, int[] at, int top, int[] c, double blades) {
      for (int k = 0; k < at.length; k++) {
         int x = at[k], tone = 1 + (k * 7 + at[k]) % 3, joint = 3 + r.nextInt(10);
         for (int y = 15; y >= top; y--) {
            p.dot(x, y, y == joint ? c[4] : y == joint + 1 ? c[0] : c[Math.min(4, tone + (r.nextInt(5) == 0 ? 1 : 0))]);
         }
         if (r.nextDouble() < blades) {
            int way = r.nextBoolean() ? 1 : -1, y = joint, len = 3 + r.nextInt(3);
            for (int j = 1; j <= len; j++) {
               p.dot(x + way * j, y - (j < 3 ? j : 4 - j / 2) + (j > 3 ? j - 3 : 0), c[Math.max(0, 3 - j / 2)]);
            }
         }
      }
   }

   /** A ripe ear: grains in two rows, heavy, its beard standing out of it; {@code lean} is how it hangs. */
   static void ear(Pic p, int x, int y, int lean, int tall) {
      for (int j = 0; j < tall; j++) {
         int dx = x + (j * lean) / tall, dy = y - j;
         p.dot(dx, dy, EAR[j % 2 == 0 ? 3 : 2]);
         p.dot(dx + 1, dy, EAR[j % 2 == 0 ? 2 : 1]);
         if (j > 0 && j < tall - 1) {
            p.dot(dx - 1, dy, EAR[j % 2 == 0 ? 1 : 4]);
         }
      }
      int tip = x + lean, end = y - tall;
      p.dot(tip, end, EAR[4]);
      p.dot(tip + 1, end - 1, EAR[3]);
      p.dot(tip - 1, end - 1, EAR[2]);
      p.dot(x - 2, y - tall / 2 - 2, EAR[2]);
      p.dot(x + 2 + lean / 2, y - tall / 2 - 1, EAR[1]);
   }

   static void write(String name, String text) throws Exception {
      File f = new File(name);
      f.getParentFile().mkdirs();
      Files.writeString(f.toPath(), text);
   }

   static String plane(double z, double y0, double y1, String turn, String t) {
      return "{ \"from\": [0, " + y0 + ", " + z + "], \"to\": [16, " + y1 + ", " + z + "], \"shade\": false, \"rotation\": " + turn + ", \"faces\": { \"north\": { \"uv\": [0, 0, 16, 16], \"texture\": \"" + t + "\" }, \"south\": { \"uv\": [0, 0, 16, 16], \"texture\": \"" + t + "\" } } }";
   }

   static String side(double x, double y0, double y1, String turn, String t) {
      return "{ \"from\": [" + x + ", " + y0 + ", 0], \"to\": [" + x + ", " + y1 + ", 16], \"shade\": false, \"rotation\": " + turn + ", \"faces\": { \"west\": { \"uv\": [0, 0, 16, 16], \"texture\": \"" + t + "\" }, \"east\": { \"uv\": [0, 0, 16, 16], \"texture\": \"" + t + "\" } } }";
   }

   static String turn(double x, double y, double z, String axis, double by) {
      return "{ \"origin\": [" + x + ", " + y + ", " + z + "], \"axis\": \"" + axis + "\", \"angle\": " + by + " }";
   }

   static void model(String name, String picture, String... parts) throws Exception {
      write(ROOT + "/models/block/" + name + ".json", "{\n  \"ambientocclusion\": false,\n  \"render_type\": \"minecraft:cutout\",\n  \"textures\": { \"particle\": \"gatee2:block/" + picture + "\", \"t\": \"gatee2:block/" + picture + "\" },\n  \"elements\": [\n    "
         + String.join(",\n    ", parts) + "\n  ]\n}\n");
   }

   public static void main(String[] args) throws Exception {
      for (int v = 0; v < 2; v++) {
         String n = v == 0 ? "a" : "b";
         Random r = new Random(41 + v);
         int[] at = v == 0 ? new int[] {1, 4, 6, 9, 12, 14} : new int[] {0, 3, 5, 8, 11, 13, 15};
         Pic foot = new Pic(), stem = new Pic(), ear = new Pic();
         stalks(foot, r, at, 0, FOOT, .8);
         stalks(stem, r, at, 0, STALK, .7);
         int[][] ears = v == 0 ? new int[][] {{1, 10, 1, 6}, {5, 7, 1, 6}, {9, 11, -1, 7}, {13, 8, 1, 6}} : new int[][] {{2, 8, 1, 6}, {6, 11, -1, 6}, {10, 7, 1, 6}, {14, 11, 0, 7}};
         stalks(ear, r, new int[] {ears[0][0], ears[1][0], ears[2][0], ears[3][0], v == 0 ? 7 : 12}, 12, STALK, .3);
         for (int[] e : ears) {
            for (int y = 15; y > e[1]; y--) {
               ear.dot(e[0], y, STALK[2]);
            }
            ear(ear, e[0], e[1], e[2], e[3]);
         }
         foot.save("foot_" + n);
         stem.save("stem_" + n);
         ear.save("ear_" + n);
         String one = turn(8, 8, 8, "y", 45), two = turn(8, 8, 8, "y", -45);
         model("foot_" + n, "foot_" + n, plane(8, 0, 16, one, "#t"), plane(8, 0, 16, two, "#t"));
         model("stem_" + n, "stem_" + n, plane(8, 0, 16, one, "#t"), plane(8, 0, 16, two, "#t"));
         // the ears lean out over their stalks on all four sides
         model("ear_" + n, "ear_" + n, plane(8, 0, 16, one, "#t"), plane(8, 0, 16, two, "#t"), plane(5, -1, 14, turn(8, 0, 5, "x", v == 0 ? 22.5 : -22.5), "#t"), side(11, -1, 14, turn(11, 0, 8, "z", v == 0 ? -22.5 : 22.5), "#t"));
         model("bent_" + n, "ear_" + n, plane(8, 0, 13, turn(8, 0, 8, "x", 45), "#t"), side(8, 0, 13, turn(8, 0, 8, "z", 45), "#t"), plane(6, 0, 14, turn(8, 0, 6, "x", 22.5), "#t"), side(10, 0, 14, turn(10, 0, 8, "z", 22.5), "#t"));
      }
      Random r = new Random(7);
      Pic young = new Pic(), stubble = new Pic();
      for (int x : new int[] {1, 3, 4, 6, 8, 9, 11, 13, 14}) {
         int top = 5 + r.nextInt(6);
         for (int y = 15; y >= top; y--) {
            young.dot(x + (y < top + 3 ? 1 : 0), y, y < top + 2 ? 0xc8b858 : y < 11 ? 0x98a044 : 0x6e7a34);
         }
      }
      for (int x : new int[] {0, 2, 3, 5, 7, 8, 10, 12, 13, 15}) {
         int top = 11 + r.nextInt(3);
         for (int y = 15; y >= top; y--) {
            stubble.dot(x, y, y == top ? 0xf0d890 : STALK[1 + r.nextInt(3)]);
         }
      }
      young.save("young");
      stubble.save("stubble");
      String[] rows = {plane(3, 0, 16, turn(8, 8, 3, "y", 0), "#t"), plane(12, 0, 16, turn(8, 8, 12, "y", 0), "#t"), side(4, 0, 16, turn(4, 8, 8, "y", 0), "#t"), side(13, 0, 16, turn(13, 8, 8, "y", 0), "#t")};
      model("young", "young", rows);
      model("stubble", "stubble", rows);
      StringBuilder s = new StringBuilder("{\n  \"variants\": {\n");
      for (String part : new String[] {"foot", "stem", "ear", "bent"}) {
         s.append("    \"part=").append(part).append("\": [ ");
         for (int k = 0; k < 8; k++) {
            s.append(k == 0 ? "" : ", ").append("{ \"model\": \"gatee2:block/").append(part).append(k % 2 == 0 ? "_a" : "_b").append("\", \"y\": ").append(k / 2 * 90).append(" }");
         }
         s.append(" ],\n");
      }
      s.append("    \"part=young\": { \"model\": \"gatee2:block/young\" },\n    \"part=stubble\": [ { \"model\": \"gatee2:block/stubble\" }, { \"model\": \"gatee2:block/stubble\", \"y\": 90 } ]\n  }\n}\n");
      write("src/main/resources/assets/solo_leveling/blockstates/e2_wheat.json", s.toString());
      if (args.length > 0) {
         // all of them on one sheet, to look at
         String[] all = {"foot_a", "stem_a", "ear_a", "foot_b", "stem_b", "ear_b", "young", "stubble"};
         BufferedImage sheet = new BufferedImage(8 * 200, 620, BufferedImage.TYPE_INT_RGB);
         var g = sheet.createGraphics();
         g.setColor(new java.awt.Color(0x6a5a4a));
         g.fillRect(0, 0, 1600, 620);
         for (int i = 0; i < all.length; i++) {
            BufferedImage p = ImageIO.read(new File(ROOT, "textures/block/" + all[i] + ".png"));
            int col = i < 3 ? 0 : i < 6 ? 1 : i - 4, row = i < 6 ? 2 - i % 3 : 2;
            for (int k = 0; k < (i < 6 ? 2 : 1); k++) {
               g.drawImage(p, 20 + (col * 2 + k) * 200, 5 + row * 200, 200, 200, null);
            }
         }
         ImageIO.write(sheet, "png", new File(args[0]));
      }
   }
}
