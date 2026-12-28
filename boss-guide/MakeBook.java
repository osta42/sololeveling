import java.nio.file.*;
import java.util.*;

/** Makes the boss guide's Minecraft book (a data pack) from facts.txt and groups.txt. Run: java MakeBook.java <this folder> */
public class MakeBook {
   static final int WIDTH = 112, LINES = 14;
   record Boss(String name, String id, Map<String, String> f) {}
   record Run(String text, String style) {}

   static int width(String s, boolean bold) {
      int w = 0;
      for (char c : s.toCharArray()) {
         w += ("i.,:;!|'".indexOf(c) >= 0 ? (c == '\'' ? 3 : 2) : c == 'l' || c == '`' ? 3 : " It[]".indexOf(c) >= 0 ? 4 : "fk()*\"<>{}".indexOf(c) >= 0 ? 5 : "@~".indexOf(c) >= 0 ? 7 : 6) + (bold ? 1 : 0);
      }
      return w;
   }
   static String esc(String s) { return s.replace("\\", "\\\\").replace("\"", "\\\""); }
   /** A piece of text and its style, for page() to join: neighbours of one style become one part, which keeps the book small. */
   static String part(String text, String style) { return text + "\u0001" + style + "\u0002"; }
   static String link(String text, String page, String hover) {
      return part(text, "\"color\":\"dark_blue\",\"underlined\":true,\"clickEvent\":{\"action\":\"change_page\",\"value\":\"" + page + "\"}");
   }
   static String cut(String s, int max) {
      if (width(s, false) <= max) return s;
      while (width(s + "..", false) > max) s = s.substring(0, s.length() - 1);
      return s.trim() + "..";
   }

   /** Lines of finished component parts. */
   static List<String> wrap(List<Run> runs) {
      List<String> lines = new ArrayList<>();
      StringBuilder line = new StringBuilder();
      int at = 0;
      for (Run r : runs) {
         boolean bold = r.style.contains("bold");
         StringBuilder same = new StringBuilder();
         for (String word : r.text.split(" ")) {
            if (word.isEmpty()) continue;
            int w = width(word, bold), gap = at == 0 ? 0 : width(" ", bold);
            if (w > WIDTH) throw new IllegalStateException("too long a word: " + word);
            if (at + gap + w > WIDTH) {
               if (same.length() > 0) line.append(part(same.toString(), r.style));
               lines.add(line.toString());
               line = new StringBuilder();
               same = new StringBuilder();
               at = gap = 0;
            }
            same.append(gap > 0 ? " " : "").append(word);
            at += gap + w;
         }
         if (same.length() > 0) line.append(part(same.toString(), r.style));
      }
      if (line.length() > 0) lines.add(line.toString());
      return lines;
   }
   static String page(List<String> lines) {
      if (lines.size() > LINES) throw new IllegalStateException("page too full: " + lines.size());
      List<String[]> runs = new ArrayList<>();
      for (int i = 0; i < lines.size(); i++) {
         if (i > 0) { if (runs.isEmpty()) runs.add(new String[]{"", ""}); runs.getLast()[0] += "\n"; }
         for (String s : lines.get(i).split("\u0002")) {
            if (s.isEmpty()) continue;
            String[] r = s.split("\u0001", 2);
            if (!runs.isEmpty() && runs.getLast()[1].equals(r[1])) runs.getLast()[0] += r[0]; else runs.add(r);
         }
      }
      StringBuilder b = new StringBuilder("[\"\"");
      for (String[] r : runs) {
         String t = "\"" + esc(r[0]).replace("\n", "\\n") + "\"";
         b.append(",").append(r[1].isEmpty() ? t : "{\"text\":" + t + "," + r[1] + "}");
      }
      return b.append("]").toString();
   }

   public static void main(String[] a) throws Exception {
      Path dir = Path.of(a[0]);
      Map<String, Boss> bosses = new LinkedHashMap<>();
      for (String block : Files.readString(dir.resolve("facts.txt")).replace("\r", "").split("\n\\s*\n")) {
         Map<String, String> f = new HashMap<>();
         for (String l : block.split("\n")) {
            int c = l.indexOf(':');
            if (c > 0) f.put(l.substring(0, c).trim(), l.substring(c + 1).trim());
         }
         if (f.containsKey("NAME") && bosses.put(f.get("ID"), new Boss(f.get("NAME"), f.get("ID"), f)) != null) throw new IllegalStateException("twice: " + f.get("ID"));
      }
      Map<String, List<Boss>> groups = new LinkedHashMap<>();
      Set<String> listed = new HashSet<>();
      for (String l : Files.readAllLines(dir.resolve("groups.txt"))) {
         if (l.isBlank()) continue;
         String[] p = l.split("=", 2);
         List<Boss> g = new ArrayList<>();
         for (String id : p[1].trim().split("\\s+")) {
            if (!bosses.containsKey(id)) throw new IllegalStateException("no facts for " + id);
            g.add(bosses.get(id));
            listed.add(id);
         }
         groups.put(p[0].trim(), g);
      }
      for (String id : bosses.keySet()) if (!listed.contains(id)) throw new IllegalStateException("in no group: " + id);
      List<Boss> abc = new ArrayList<>(bosses.values());
      abc.sort(Comparator.comparing(b -> b.name.replaceFirst("^The ", "").toLowerCase(Locale.ROOT)));

      // two passes: the first finds the page numbers
      Map<String, Integer> at = new HashMap<>();
      List<String> pages = List.of();
      for (int pass = 0; pass < 2; pass++) {
         List<String> out = new ArrayList<>();
         List<String> front = new ArrayList<>();
         front.add(part("Boss Killing Guide", "\"bold\":true,\"color\":\"dark_red\""));
         front.addAll(wrap(List.of(new Run(bosses.size() + " bosses. Click a name to turn to its page.", "\"color\":\"dark_gray\""))));
         front.add("");
         front.add(link("All bosses, A to Z", "" + at.getOrDefault("abc", 1), "Every boss by name"));
         for (String g : groups.keySet()) {
            if (front.size() == LINES) { out.add(page(front)); front.clear(); }
            front.add(link(cut(g, 106), "" + at.getOrDefault("g:" + g, 1), g));
         }
         out.add(page(front));
         at.put("rules", out.size() + 1);
         List<String> rules = new ArrayList<>();
         for (String l : Files.readAllLines(dir.resolve("rules.txt"))) {
            if (l.isBlank()) continue;
            List<String> w = wrap(l.startsWith("#") ? List.of(new Run(l.substring(1).trim(), "\"bold\":true,\"color\":\"dark_red\"")) : List.of(new Run(l, "")));
            if (rules.size() + w.size() > LINES) { out.add(page(rules)); rules.clear(); }
            rules.addAll(w);
            if (rules.size() < LINES) rules.add("");
         }
         if (!rules.isEmpty()) out.add(page(rules));
         Map<String, List<Boss>> lists = new LinkedHashMap<>();
         lists.put("abc", abc);
         groups.forEach((g, b) -> lists.put("g:" + g, b));
         for (var e : lists.entrySet()) {
            at.put(e.getKey(), out.size() + 1);
            String title = e.getKey().equals("abc") ? "A to Z" : e.getKey().substring(2);
            List<Boss> l = e.getValue();
            for (int i = 0; i < l.size(); i += LINES - 3) {
               List<String> p = new ArrayList<>();
               p.add(part(cut(title, 108), (width(title, true) <= WIDTH ? "\"bold\":true," : "") + "\"color\":\"dark_red\""));
               for (Boss b : l.subList(i, Math.min(l.size(), i + LINES - 3))) p.add(link(cut(b.name, 108), "" + at.getOrDefault(b.id, 1), b.name));
               while (p.size() < LINES - 1) p.add("");
               p.add(link("< Index", "1", "Back to the index"));
               out.add(page(p));
            }
         }
         Set<String> done = new HashSet<>();
         for (var g : groups.entrySet()) for (Boss b : g.getValue()) {
            if (!done.add(b.id)) continue;
            at.put(b.id, out.size() + 1);
            List<List<String>> parts = new ArrayList<>();
            List<String> head = new ArrayList<>(wrap(List.of(new Run(b.name, "\"bold\":true,\"color\":\"dark_red\""))));
            String where = b.f.getOrDefault("WHERE", "");
            if (!where.isBlank() && !where.equals("-") && !where.toLowerCase().startsWith("not confirmed")) head.addAll(wrap(List.of(new Run(where, "\"italic\":true,\"color\":\"dark_gray\""))));
            parts.add(head);
            String[][] s = {{"NOHIT", "Can't be hurt:", "dark_red"}, {"OPEN", "Hit:", "dark_green"}, {"WATCH", "Dodge:", "gold"}, {"TIP", "Trick:", "dark_purple"}};
            for (String[] k : s) {
               String t = b.f.getOrDefault(k[0], "-");
               if (!t.isBlank() && !t.equals("-") && !t.equalsIgnoreCase("not confirmed")) parts.add(wrap(List.of(new Run(k[1], "\"bold\":true,\"color\":\"" + k[2] + "\""), new Run(t, ""))));
            }
            List<String> p = new ArrayList<>();
            String nav = link("< Index", "1", "Back to the index") + part("   ", "") + link("A to Z", "" + at.getOrDefault("abc", 1), "Every boss by name");
            for (List<String> q : parts) for (int i = 0; i < q.size(); i++) {
               if (p.size() == LINES - 1 || i == 0 && q.size() <= LINES - 1 && p.size() + q.size() > LINES - 1) {
                  while (p.size() < LINES - 1) p.add("");
                  p.add(nav);
                  out.add(page(p));
                  p = new ArrayList<>();
               }
               p.add(q.get(i));
            }
            while (p.size() < LINES - 1) p.add("");
            p.add(nav);
            out.add(page(p));
         }
         pages = out;
      }
      StringBuilder content = new StringBuilder("{\"title\":{\"raw\":\"Boss Killing Guide\"},\"author\":\"The System\",\"generation\":0,\"resolved\":true,\"pages\":[");
      for (int i = 0; i < pages.size(); i++) content.append(i > 0 ? ",\n" : "\n").append("{\"raw\":\"").append(esc(pages.get(i))).append("\"}");
      content.append("\n]}");
      Path pack = dir.resolve("boss-guide-datapack"), data = pack.resolve("data/boss_guide");
      Files.createDirectories(data.resolve("recipe"));
      Files.createDirectories(data.resolve("loot_table"));
      Files.createDirectories(data.resolve("function"));
      Files.writeString(pack.resolve("pack.mcmeta"), "{\"pack\":{\"pack_format\":48,\"description\":\"Boss Killing Guide: yours from the start, or crafted from a book and an iron sword\"}}\n");
      Files.writeString(data.resolve("recipe/boss_killing_guide.json"), "{\"type\":\"minecraft:crafting_shapeless\",\"category\":\"misc\",\"ingredients\":[{\"item\":\"minecraft:book\"},{\"item\":\"minecraft:iron_sword\"}],\n\"result\":{\"id\":\"minecraft:written_book\",\"count\":1,\"components\":{\"minecraft:written_book_content\":" + content + "}}}\n");
      Files.writeString(data.resolve("loot_table/book.json"), "{\"type\":\"minecraft:generic\",\"pools\":[{\"rolls\":1,\"entries\":[{\"type\":\"minecraft:item\",\"name\":\"minecraft:written_book\",\"functions\":[{\"function\":\"minecraft:set_components\",\"components\":{\"minecraft:written_book_content\":" + content + "}}]}]}]}\n");
      Files.writeString(data.resolve("function/give.mcfunction"), "loot give @s loot boss_guide:book\n");
      // every hunter has it from the start: given once, on the first tick in a world, and never again
      Files.createDirectories(data.resolve("advancement"));
      Files.writeString(data.resolve("advancement/spawn_loot.json"), "{\"criteria\":{\"joined\":{\"trigger\":\"minecraft:tick\"}},\"rewards\":{\"loot\":[\"boss_guide:book\"]}}\n");
      System.out.println(bosses.size() + " bosses, " + pages.size() + " pages, " + content.length() / 1024 + " KB");
   }
}
