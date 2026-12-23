import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

/** Lays pictures side by side: java Sheet.java <out.png> <columns> <width of each> <picture>... */
public class Sheet {
   public static void main(String[] a) throws Exception {
      int cols = Integer.parseInt(a[1]), w = Integer.parseInt(a[2]), n = a.length - 3;
      BufferedImage first = ImageIO.read(new File(a[3]));
      int h = w * first.getHeight() / first.getWidth(), rows = (n + cols - 1) / cols;
      BufferedImage out = new BufferedImage(cols * w, rows * h, BufferedImage.TYPE_INT_RGB);
      Graphics2D g = out.createGraphics();
      g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
      for (int i = 0; i < n; i++) {
         g.drawImage(ImageIO.read(new File(a[3 + i])), i % cols * w, i / cols * h, w, h, null);
      }
      ImageIO.write(out, "png", new File(a[0]));
   }
}
