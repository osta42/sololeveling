import com.hollowcrown.Terrain;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

/**
 * Writes the region's ground as a 16-bit greyscale height image, one pixel a block, north up: the file a
 * sculpting tool (WorldPainter) imports and the mod could stamp back. Pixel value = y + 64, so 0 is the bottom
 * of the world and 800 the build limit. After `gradle :hollowcrown:compileJava`:
 *   java -cp hollowcrown/build/classes/java/main hollowcrown/tools/ExportHeight.java <out.png> [half-size, default 3072]
 */
public class ExportHeight {
   public static void main(String[] args) throws Exception {
      int half = args.length > 1 ? Integer.parseInt(args[1]) : 3072, size = half * 2;
      BufferedImage image = new BufferedImage(size, size, BufferedImage.TYPE_USHORT_GRAY);
      var raster = image.getRaster();
      int lowest = Integer.MAX_VALUE, highest = Integer.MIN_VALUE;
      for (int pz = 0; pz < size; pz++) {
         for (int px = 0; px < size; px++) {
            int h = Terrain.height(px - half, pz - half);
            lowest = Math.min(lowest, h);
            highest = Math.max(highest, h);
            raster.setSample(px, pz, 0, h + 64);
         }
      }
      File out = new File(args[0]);
      ImageIO.write(image, "png", out);
      System.out.println(size + " x " + size + " pixels, y " + lowest + " to " + highest + ", " + out.length() / 1024 + " KB");
   }
}
