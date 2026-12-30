import java.awt.*; import java.awt.image.BufferedImage; import java.io.File; import javax.imageio.*; import javax.imageio.stream.*;
/** Pictures in a labelled grid: java Sheet.java out.jpg columns cellWidth picture[=label]... (missing pictures are left black) */
public class Sheet {
   public static void main(String[] a) throws Exception {
      int cols = Integer.parseInt(a[1]), w = Integer.parseInt(a[2]), h = w * 9 / 16, n = a.length - 3, rows = (n + cols - 1) / cols;
      BufferedImage out = new BufferedImage(cols * w + (cols - 1) * 4, rows * h + (rows - 1) * 4, BufferedImage.TYPE_INT_RGB);
      Graphics2D g = out.createGraphics();
      g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
      g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
      g.setFont(new Font("Segoe UI", Font.BOLD, Math.max(13, w / 38)));
      for (int i = 0; i < n; i++) {
         String[] p = a[i + 3].split("=", 2); File f = new File(p[0]); int x = i % cols * (w + 4), y = i / cols * (h + 4);
         if (f.exists()) { Image s = ImageIO.read(f).getScaledInstance(w, h, Image.SCALE_AREA_AVERAGING); g.drawImage(new javax.swing.ImageIcon(s).getImage(), x, y, null); }
         String label = p.length > 1 ? p[1] : f.getName().replace(".png", "");
         if (label.isEmpty()) continue;
         FontMetrics m = g.getFontMetrics(); g.setColor(new Color(0, 0, 0, 170)); g.fillRect(x, y, m.stringWidth(label) + 14, m.getHeight() + 4);
         g.setColor(Color.WHITE); g.drawString(label, x + 7, y + m.getAscent() + 2);
      }
      ImageWriter jw = ImageIO.getImageWritersByFormatName("jpg").next(); ImageWriteParam q = jw.getDefaultWriteParam();
      q.setCompressionMode(ImageWriteParam.MODE_EXPLICIT); q.setCompressionQuality(0.93f);
      new File(a[0]).delete(); try (ImageOutputStream o = ImageIO.createImageOutputStream(new File(a[0]))) { jw.setOutput(o); jw.write(null, new IIOImage(out, null, null), q); }
   }
}
