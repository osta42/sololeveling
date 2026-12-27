import java.nio.file.*;

/** Teaches the class render-valley.sh makes about Hollow Crown's own blocks: registers them and reads their textures. Used by render-waste.sh. */
public class RenderOwn {
   static String text;

   static void swap(String old, String with) {
      if (!text.contains(old)) {
         throw new IllegalStateException("not found: " + old);
      }
      text = text.replace(old, with);
   }

   public static void main(String[] a) throws Exception {
      text = Files.readString(Path.of(a[0])).replace("\r", "");
      swap("      if (Block.getId(Blocks.STONE.defaultBlockState()) <= 0) {\n         // the game numbers", """
      var blocks = (net.minecraft.core.MappedRegistry<Block>) BuiltInRegistries.BLOCK;
      blocks.unfreeze();
      for (String own : new String[] {"ash_layer", "cinder_layer", "pale_ash_layer", "pale_ash"}) {
         net.minecraft.core.Registry.register(blocks, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("hollow_crown", own),
               own.equals("pale_ash") ? new Block(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of())
                     : new SnowLayerBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of()));
      }
      blocks.freeze();
      if (Block.getId(Blocks.STONE.defaultBlockState()) <= 0) {
         // the game numbers""".indent(0).stripTrailing());
      swap("String id = b == Blocks.SNOW ? \"light_gray_concrete_powder\" : BuiltInRegistries.BLOCK.getKey(b).getPath();",
            "String id = BuiltInRegistries.BLOCK.getKey(b).toString().replace(\"minecraft:\", \"\");");
      swap("read(\"blockstates/\" + id + \".json\")", "read(id.indexOf(':') > 0 ? id.replace(\":\", \":blockstates/\") + \".json\" : \"blockstates/\" + id + \".json\")");
      swap("read(\"models/\" + model.replace(\"minecraft:\", \"\") + \".json\")",
            "read(model.startsWith(\"hollow_crown:\") ? model.replace(\":\", \":models/\") + \".json\" : \"models/\" + model.replace(\"minecraft:\", \"\") + \".json\")");
      swap("Blocks.class.getResourceAsStream(\"/assets/minecraft/\" + path)",
            "(path.indexOf(':') > 0 ? RenderPlace.class.getResourceAsStream(\"/assets/\" + path.replace(':', '/')) : Blocks.class.getResourceAsStream(\"/assets/minecraft/\" + path))");
      swap("Blocks.class.getResourceAsStream(\"/assets/minecraft/textures/\" + name.replace(\"minecraft:\", \"\") + \".png\")",
            "(name.startsWith(\"hollow_crown:\") ? RenderPlace.class.getResourceAsStream(\"/assets/\" + name.replace(\":\", \"/textures/\") + \".png\") : Blocks.class.getResourceAsStream(\"/assets/minecraft/textures/\" + name.replace(\"minecraft:\", \"\") + \".png\"))");
      // less light than the castle tool gives: its sun burns pale ash out to white
      swap("Math.pow(Math.max(0, v), 1 / 2.2)", "Math.pow(Math.max(0, 0.55 * v), 1 / 2.2)");
      // grey-only pictures (stone) come out too bright through getRGB
      swap("px[y][x] = img.getRGB(x, y);", "px[y][x] = img.getRaster().getNumBands() == 1 && img.getType() == BufferedImage.TYPE_BYTE_GRAY ? 0xFF000000 | img.getRaster().getSample(x, y, 0) * 0x10101 : img.getRGB(x, y);");
      // plants as the game draws them, two crossed pictures with holes, green where the game tints them; leaves with dark gaps
      swap("         double[][] s = shape[at(x, y, z)];", """
         double[][] s = shape[at(x, y, z)];
         if (s != null && vox[at(x, y, z)].getBlock() instanceof BushBlock && !(vox[at(x, y, z)].getBlock() instanceof AzaleaBlock)) {
            if (hit != null && plant(vox[at(x, y, z)], ox - x, oy - y, oz - z, dx, dy, dz, max, hit)) {
               return true;
            }
            s = null;
         }""".indent(0).stripTrailing().replaceFirst("^ *", "         "));
      swap("   static double[] shade(", """
         static final Map<BlockState, int[][]> PLANTS = new java.util.concurrent.ConcurrentHashMap<>();
         static boolean night;
         static final List<double[]> LAMPS = new ArrayList<>();

         static boolean plant(BlockState s, double ox, double oy, double oz, double dx, double dy, double dz, double max, Hit hit) {
            int[][] px = PLANTS.computeIfAbsent(s, k -> {
               String id = BuiltInRegistries.BLOCK.getKey(k.getBlock()).getPath();
               try {
                  return texture("block/" + id + (k.getBlock() instanceof DoublePlantBlock ? k.getValue(DoublePlantBlock.HALF).getSerializedName().equals("upper") ? "_top" : "_bottom" : ""));
               } catch (Exception e) {
                  return new int[][] {{0}};
               }
            });
            double[] t = {(oz - ox) / (dx - dz), (1 - ox - oz) / (dx + dz)};
            for (int i = 0; i < 2; i++) {
               double q = i == 0 ? Math.min(t[0], t[1]) : Math.max(t[0], t[1]), hx = ox + dx * q, hy = oy + dy * q, hz = oz + dz * q;
               if (!(q > 1e-6 && q < max) || hx < 0 || hx >= 1 || hy < 0 || hy >= 1 || hz < 0 || hz >= 1) {
                  continue;
               }
               int c = px[(int) ((1 - hy) * 0.9999 * px.length)][(int) (hx * px.length)];
               if (c >>> 24 < 128) {
                  continue;
               }
               hit.t = q;
               hit.state = s;
               hit.nx = 0;
               hit.ny = 1;
               hit.nz = 0;
               hit.plant = c;
               return true;
            }
            return false;
         }

         static double[] shade(""".stripTrailing().replaceFirst("^ *", "   "));
      swap("      BlockState state;\n   }", "      BlockState state;\n      int plant;\n   }");
      swap("      int c = tex[", """
            Block what = hit.state.getBlock();
            boolean leaf = what instanceof BushBlock && !(what instanceof AzaleaBlock);
            int c = leaf ? hit.plant : tex[""".stripTrailing().replaceFirst("^ *", "      "));
      swap("      double r = lin(c >> 16), g = lin(c >> 8), b = lin(c);", """
            if (!leaf && c >>> 24 < 100 && what instanceof LeavesBlock) {
               c = 0xFF303828;
            }
            double r = lin(c >> 16), g = lin(c >> 8), b = lin(c);
            if (leaf && (what == Blocks.SHORT_GRASS || what == Blocks.TALL_GRASS || what == Blocks.FERN || what == Blocks.LARGE_FERN)) {
               r *= 0.28; g *= 0.5; b *= 0.12;
            }""".stripTrailing().replaceFirst("^ *", "      "));
      // a seventh word with "k" in it: by night, with the light of the lamps that stand there
      swap("         if (p.length > 6 && p[6].contains(\"n\")) lz = -lz;", """
               night = p.length > 6 && p[6].contains("k");
               LAMPS.clear();
               for (int i = 0; night && i < vox.length; i++) {
                  if (vox[i].getLightEmission() > 5) {
                     LAMPS.add(where(i));

                  }
               }
               if (p.length > 6 && p[6].contains("n")) lz = -lz;""".stripTrailing().replaceFirst("^ *", "         "));
      swap("   static int b8(double v) {", """
         static double[] where(int i) {
            return new double[] {i % NX + X0 + 0.5, i / NX / NZ + Y0 + 0.4, i / NX % NZ + Z0 + 0.5, vox[i].getLightEmission()};
         }

         static int b8(double v) {""".stripTrailing().replaceFirst("^ *", "   "));
      swap("      double k = Math.max(0, dy);\n", "      if (night) return new double[] {0.012, 0.016, 0.03};\n         double k = Math.max(0, dy);\n");
      swap("      double fog = 1 - Math.exp(-dist / 1500);", """
            double fog = 1 - Math.exp(-dist / 1500);
            if (night) {
               double lamp = 0.045 * amb + li;
               for (double[] w : LAMPS) {
                  double vx = w[0] - px, vy = w[1] - py, vz = w[2] - pz, d = Math.sqrt(vx * vx + vy * vy + vz * vz);
                  if (d < w[3] && (d < 0.9 || !cast(px, py, pz, vx / d, vy / d, vz / d, d - 0.75, null))) {
                     lamp += 1.5 * Math.pow(1 - d / w[3], 1.6) * (0.35 + 0.65 * Math.max(0, (vx * nx + vy * ny + vz * nz) / d));
                  }
               }
               return new double[] {r * lamp * 1.15 + 0.002, g * lamp * 0.92 + 0.003, b * lamp * 0.65 + 0.006};
            }""".stripTrailing().replaceFirst("^ *", "      "));
      Files.writeString(Path.of(a[0]), text);
   }
}
