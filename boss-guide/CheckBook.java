import com.google.gson.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.nio.file.*;
import java.util.*;
import java.util.List;
import javax.imageio.ImageIO;

/** Checks the finished book with the game's own font: page and line sizes, and where every link goes. Draws pages. Args: recipe json, folder with ascii.png and book.png, out.png, pages... */
public class CheckBook {
   static BufferedImage font;
   static int[] w = new int[256];
   static final Map<String, Color> COL = Map.of("dark_red", new Color(0xAA0000), "dark_blue", new Color(0x0000AA), "dark_gray", new Color(0x555555), "dark_green", new Color(0x00AA00), "gold", new Color(0xFFAA00), "dark_purple", new Color(0xAA00AA));

   public static void main(String[] a) throws Exception {
      font = ImageIO.read(Path.of(a[1], "ascii.png").toFile());
      int cell = font.getWidth() / 16;
      for (int c = 0; c < 256; c++) {
         int last = -1;
         for (int x = 0; x < cell; x++) for (int y = 0; y < cell; y++) if ((font.getRGB(c % 16 * cell + x, c / 16 * cell + y) >>> 24) != 0) last = x;
         w[c] = last + 2;
      }
      w[' '] = 4;
      JsonObject root = JsonParser.parseString(Files.readString(Path.of(a[0]))).getAsJsonObject();
      JsonArray pages = root.getAsJsonObject("result").getAsJsonObject("components").getAsJsonObject("minecraft:written_book_content").getAsJsonArray("pages");
      List<JsonArray> all = new ArrayList<>();
      for (JsonElement p : pages) all.add(JsonParser.parseString(p.getAsJsonObject().get("raw").getAsString()).getAsJsonArray());
      int bad = 0, links = 0, widest = 0, most = 0, longest = 0;
      Map<String, Set<Integer>> reached = new HashMap<>();
      Set<Integer> targets = new HashSet<>();
      for (int n = 0; n < all.size(); n++) {
         int x = 0, lines = 1;
         longest = Math.max(longest, pages.get(n).getAsJsonObject().get("raw").getAsString().length());
         for (JsonElement e : all.get(n)) {
            JsonObject o = e.isJsonObject() ? e.getAsJsonObject() : null;
            String t = o == null ? e.getAsString() : o.get("text").getAsString();
            for (char c : t.toCharArray()) {
               if (c == '\n') { lines++; x = 0; } else { x += w[c] + (o != null && o.has("bold") ? 1 : 0); widest = Math.max(widest, x); }
            }
            if (o != null && o.has("clickEvent")) {
               links++;
               int to = Integer.parseInt(o.getAsJsonObject("clickEvent").get("value").getAsString());
               String name = t.strip().replaceAll("\\.\\.$", ""), there = to < 1 || to > all.size() ? "" : text(all.get(to - 1)).replace("\n", " ");
               targets.add(to);
               boolean ok = name.equals("< Index") ? to == 1 : there.startsWith(name) || name.startsWith("All bosses") && there.startsWith("A to Z");
               if (!ok) { bad++; System.out.println("page " + (n + 1) + ": \"" + name + "\" goes to page " + to + ": " + there.substring(0, Math.min(40, there.length()))); }
            }
         }
         most = Math.max(most, lines);
         if (lines > 14) { bad++; System.out.println("page " + (n + 1) + " has " + lines + " lines"); }
      }
      System.out.println(all.size() + " pages, " + links + " links to " + targets.size() + " pages, widest line " + widest + " of 114, most lines " + most + " of 14, longest page " + longest + " of 32767, " + bad + " wrong");
      BufferedImage book = ImageIO.read(Path.of(a[1], "book.png").toFile());
      int s = 3, per = 4, count = a.length - 3;
      BufferedImage out = new BufferedImage(per * 150 * s, (count + per - 1) / per * 185 * s, BufferedImage.TYPE_INT_RGB);
      Graphics2D g = out.createGraphics();
      for (int i = 0; i < count; i++) {
         int n = Integer.parseInt(a[i + 3]) - 1, ox = i % per * 150 * s, oy = i / per * 185 * s;
         g.drawImage(book, ox, oy, ox + 150 * s, oy + 185 * s, 18, 0, 168, 185, null);
         int x = 0, y = 0;
         for (JsonElement e : all.get(n)) {
            JsonObject o = e.isJsonObject() ? e.getAsJsonObject() : null;
            boolean bold = o != null && o.has("bold"), under = o != null && o.has("underlined");
            Color c = o != null && o.has("color") ? COL.get(o.get("color").getAsString()) : Color.BLACK;
            for (char ch : (o == null ? e.getAsString() : o.get("text").getAsString()).toCharArray()) {
               if (ch == '\n') { x = 0; y += 9; continue; }
               g.setColor(c);
               for (int k = 0; k <= (bold ? 1 : 0); k++) for (int u = 0; u < 8; u++) for (int v = 0; v < 8; v++) if ((font.getRGB(ch % 16 * cell + u * cell / 8, ch / 16 * cell + v * cell / 8) >>> 24) != 0) g.fillRect(ox + (18 + x + u + k) * s, oy + (30 + y + v) * s, s, s);
               if (under) g.fillRect(ox + (18 + x) * s, oy + (38 + y) * s, (w[ch] + 1) * s, s);
               x += w[ch] + (bold ? 1 : 0);
            }
         }
         String num = "Page " + (n + 1) + " of " + all.size();
         int nx = 18 + 114 - num.chars().map(q -> w[q]).sum();
         g.setColor(Color.BLACK);
         for (char ch : num.toCharArray()) { for (int u = 0; u < 8; u++) for (int v = 0; v < 8; v++) if ((font.getRGB(ch % 16 * cell + u, ch / 16 * cell + v) >>> 24) != 0) g.fillRect(ox + (nx + u) * s, oy + (18 + v) * s, s, s); nx += w[ch]; }
      }
      ImageIO.write(out, "png", Path.of(a[2]).toFile());
   }
   static String text(JsonArray p) {
      StringBuilder b = new StringBuilder();
      for (JsonElement e : p) b.append(e.isJsonObject() ? e.getAsJsonObject().get("text").getAsString() : e.getAsString());
      return b.toString();
   }
}
