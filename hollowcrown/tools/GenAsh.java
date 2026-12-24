import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.*;
import java.util.Random;
import javax.imageio.ImageIO;

/**
 * Draws the pale ash (two 16 by 16 tiles that join on every side) and writes the block states, models and drops of the
 * three loose ashes (AshLayers).   java hollowcrown/tools/GenAsh.java      from the repository's root
 */
public class GenAsh {
   static final Path RES = Path.of("hollowcrown/src/main/resources");
   /** Warm bone greys, dark to light: near each other, so no grain shouts and no tile shows. */
   static final int[] PALE = {0xACA79A, 0xB6B1A4, 0xBFBAAD, 0xC5C1B4, 0xCCC8BC, 0xD5D1C6};

   public static void main(String[] a) throws Exception {
      tile("pale_ash_0", 40127);
      tile("pale_ash_1", 90533);
      String[] grey = {"minecraft:block/light_gray_concrete_powder"}, dark = {"minecraft:block/gray_concrete_powder"}, pale = {"hollow_crown:block/pale_ash_0", "hollow_crown:block/pale_ash_1"};
      layers("ash_layer", grey);
      layers("cinder_layer", dark);
      layers("pale_ash_layer", pale);
      StringBuilder s = new StringBuilder("{ \"variants\": { \"\": [\n");
      for (int t = 0; t < 2; t++) {
         write("assets/hollow_crown/models/block/pale_ash_" + t + ".json", "{ \"parent\": \"minecraft:block/cube_all\", \"textures\": { \"all\": \"" + pale[t] + "\" } }\n");
         s.append(turns("hollow_crown:block/pale_ash_" + t)).append(t == 0 ? ",\n" : "\n");
      }
      write("assets/hollow_crown/blockstates/pale_ash.json", s + "] } }\n");
      write("assets/hollow_crown/models/item/pale_ash.json", "{ \"parent\": \"hollow_crown:block/pale_ash_0\" }\n");
      write("data/hollow_crown/loot_table/blocks/pale_ash.json", "{ \"type\": \"minecraft:block\", \"pools\": [ { \"rolls\": 1, \"entries\": [ { \"type\": \"minecraft:item\", \"name\": \"hollow_crown:pale_ash\" } ], \"conditions\": [ { \"condition\": \"minecraft:survives_explosion\" } ] } ] }\n");
   }

   /** Every model in its four turns, as the game does with its own powders, so no pattern repeats. */
   static String turns(String model) {
      String s = "";
      for (int y = 0; y < 360; y += 90) {
         s += (y == 0 ? "    " : ", ") + "{ \"model\": \"" + model + "\"" + (y == 0 ? "" : ", \"y\": " + y) + " }";
      }
      return s;
   }

   static void layers(String name, String[] skins) throws Exception {
      StringBuilder states = new StringBuilder("{ \"variants\": {\n"), drops = new StringBuilder();
      for (int n = 1; n <= 8; n++) {
         states.append("  \"layers=").append(n).append("\": [\n");
         for (int t = 0; t < skins.length; t++) {
            String model = name + "_" + n + (skins.length > 1 ? "_" + t : ""), skin = skins[t];
            write("assets/hollow_crown/models/block/" + model + ".json", n == 8 ? "{ \"parent\": \"minecraft:block/cube_all\", \"textures\": { \"all\": \"" + skin + "\" } }\n"
                  : "{ \"parent\": \"minecraft:block/snow_height" + 2 * n + "\", \"textures\": { \"particle\": \"" + skin + "\", \"texture\": \"" + skin + "\" } }\n");
            states.append(turns("hollow_crown:block/" + model)).append(t + 1 < skins.length ? ",\n" : "\n");
         }
         states.append(n < 8 ? "  ],\n" : "  ]\n");
         if (n > 1) {
            drops.append(n > 2 ? ",\n" : "").append("    { \"function\": \"minecraft:set_count\", \"count\": ").append(n)
                  .append(", \"conditions\": [ { \"condition\": \"minecraft:block_state_property\", \"block\": \"hollow_crown:").append(name).append("\", \"properties\": { \"layers\": \"").append(n).append("\" } } ] }");
         }
      }
      write("assets/hollow_crown/blockstates/" + name + ".json", states + "} }\n");
      write("assets/hollow_crown/models/item/" + name + ".json", "{ \"parent\": \"hollow_crown:block/" + name + "_1" + (skins.length > 1 ? "_0" : "") + "\" }\n");
      write("data/hollow_crown/loot_table/blocks/" + name + ".json", "{ \"type\": \"minecraft:block\", \"pools\": [ { \"rolls\": 1, \"entries\": [ { \"type\": \"minecraft:item\", \"name\": \"hollow_crown:" + name
            + "\", \"functions\": [\n" + drops + ",\n    { \"function\": \"minecraft:explosion_decay\" }\n  ] } ] } ] }\n");
   }

   static void write(String to, String text) throws Exception {
      Path p = RES.resolve(to);
      Files.createDirectories(p.getParent());
      Files.writeString(p, text);
   }

   /** Fine grains over faint soft drifts; both wrap round the tile's edges. */
   static void tile(String name, int seed) throws Exception {
      Random r = new Random(seed);
      double[][] grain = new double[16][16], soft = new double[4][4], v = new double[16][16];
      for (double[] row : grain) {
         for (int i = 0; i < 16; i++) {
            row[i] = r.nextGaussian();
         }
      }
      for (double[] row : soft) {
         for (int i = 0; i < 4; i++) {
            row[i] = r.nextGaussian();
         }
      }
      double[] all = new double[256];
      for (int y = 0; y < 16; y++) {
         for (int x = 0; x < 16; x++) {
            // each grain leans a little on the one to its left and above, so they lie in short drifts, not as static
            double g = grain[y][x] + 0.55 * grain[y][x + 15 & 15] + 0.25 * grain[y + 15 & 15][x];
            int cx = x / 4, cy = y / 4;
            double fx = x % 4 / 4.0, fy = y % 4 / 4.0;
            double top = soft[cy][cx] * (1 - fx) + soft[cy][cx + 1 & 3] * fx, low = soft[cy + 1 & 3][cx] * (1 - fx) + soft[cy + 1 & 3][cx + 1 & 3] * fx;
            v[y][x] = g + 0.35 * (top * (1 - fy) + low * fy);
            all[y * 16 + x] = v[y][x];
         }
      }
      java.util.Arrays.sort(all);
      double[] share = {0.05, 0.2, 0.47, 0.76, 0.94, 1.01};
      BufferedImage img = new BufferedImage(16, 16, BufferedImage.TYPE_INT_RGB);
      for (int y = 0; y < 16; y++) {
         for (int x = 0; x < 16; x++) {
            double rank = java.util.Arrays.binarySearch(all, v[y][x]) / 256.0;
            int k = 0;
            while (rank >= share[k]) {
               k++;
            }
            img.setRGB(x, y, PALE[k]);
         }
      }
      File f = RES.resolve("assets/hollow_crown/textures/block/" + name + ".png").toFile();
      f.getParentFile().mkdirs();
      ImageIO.write(img, "png", f);
   }
}
