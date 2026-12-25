import com.google.gson.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.zip.*;

/**
 * Writes pack/config/sparsestructures.json5: every structure set that is mostly dungeons (raids.json) made this much more
 * common, everything else left at the pack's factor. Read-only on the mods folder.
 * java -cp gson.jar tools/DungeonRate.java MODS_FOLDER raids.json OUT 1.15
 */
public class DungeonRate {
   static final double PACK = 2.0;
   record Set_(String from, JsonObject json) {}
   static final Map<String, List<Set_>> SETS = new TreeMap<>();

   static void read(String name, InputStream in) throws IOException {
      ZipInputStream zip = new ZipInputStream(in);
      for (ZipEntry e; (e = zip.getNextEntry()) != null; ) {
         String p = e.getName();
         if (p.endsWith(".jar")) {
            read(name + "!" + p, new ByteArrayInputStream(zip.readAllBytes()));
         } else if (p.contains("data/") && p.contains("/worldgen/structure_set/") && p.endsWith(".json")) {
            String[] q = p.substring(p.lastIndexOf("data/") + 5).split("/worldgen/structure_set/");
            try {
               SETS.computeIfAbsent(q[0] + ":" + q[1].replace(".json", ""), k -> new ArrayList<>())
                  .add(new Set_(name + (p.startsWith("data/") ? "" : " (" + p.substring(0, p.indexOf("data/")) + ")"),
                     JsonParser.parseString(new String(zip.readAllBytes(), StandardCharsets.UTF_8)).getAsJsonObject()));
            } catch (RuntimeException bad) {
               System.out.println("unreadable " + name + " " + p);
            }
         }
      }
   }

   public static void main(String[] a) throws Exception {
      double more = Double.parseDouble(a[3]);
      try (DirectoryStream<Path> d = Files.newDirectoryStream(Path.of(a[0]), "*.jar")) {
         for (Path p : d) {
            try (InputStream in = Files.newInputStream(p)) {
               read(p.getFileName().toString(), in);
            }
         }
      }
      Set<String> raids = JsonParser.parseString(Files.readString(Path.of(a[1]))).getAsJsonObject().getAsJsonObject("raids").keySet();
      Set<String> reached = new TreeSet<>();
      Map<String, Double> factors = new TreeMap<>();
      Map<String, List<String>> members = new TreeMap<>();
      double was = 0, now = 0;
      List<String> left = new ArrayList<>();
      for (var e : SETS.entrySet()) {
         for (Set_ s : e.getValue()) {
            if (!s.json.has("structures") || !s.json.has("placement")) {
               System.out.println("no structures or placement: " + e.getKey() + " [" + s.from + "]");
               continue;
            }
            JsonObject placement = s.json.getAsJsonObject("placement");
            double all = 0, ours = 0;
            List<String> names = new ArrayList<>();
            for (JsonElement x : s.json.getAsJsonArray("structures")) {
               JsonObject o = x.getAsJsonObject();
               String n = o.get("structure").getAsString();
               double w = o.has("weight") ? o.get("weight").getAsDouble() : 1;
               names.add(n);
               all += w;
               ours += raids.contains(n) ? w : 0;
            }
            members.computeIfAbsent(e.getKey(), k -> new ArrayList<>()).addAll(names);
            if (ours == 0) {
               continue;
            }
            String line = e.getKey() + " [" + s.from + "] dungeons " + Math.round(100 * ours / all) + "%";
            if (!placement.has("spacing") || placement.get("type").getAsString().contains("concentric")) {
               left.add(line + ": no spacing");
               continue;
            }
            double space = placement.get("spacing").getAsDouble();
            int old = (int)(space * PACK);
            int best = old;
            for (int n = 1; n <= old; n++) {
               if (Math.abs((double)old * old / (n * n) - more) < Math.abs((double)old * old / (best * best) - more)) {
                  best = n;
               }
            }
            if (ours / all < 0.5 || best == old) {
               left.add(line + ", spacing " + space + (best == old ? ": too close together for a step of 15%" : ": mostly not dungeons"));
               continue;
            }
            for (String n : names) {
               if (raids.contains(n)) {
                  reached.add(n);
               }
            }
            factors.put(e.getKey(), Math.ceil((best + 0.02) / space * 10000) / 10000);
            was += 1.0 / (old * old);
            now += 1.0 / (best * best);
            System.out.printf("%s spacing %.0f: %d -> %d, x%.3f%s%n", line, space, old, best, (double)old * old / (best * best), e.getValue().size() > 1 ? "  SEVERAL" : "");
         }
      }
      System.out.println("\nLEFT ALONE");
      left.forEach(System.out::println);
      System.out.println("\nCLASHES: a set named here that is also a structure in another set");
      for (String f : factors.keySet()) {
         members.forEach((set, m) -> {
            if (!set.equals(f) && m.contains(f)) {
               System.out.println(f + " in " + set + (factors.containsKey(set) ? " (also ours)" : ""));
            }
         });
      }
      Set<String> missed = new TreeSet<>(raids);
      missed.removeAll(reached);
      System.out.println("\n" + factors.size() + " sets, " + reached.size() + " of " + raids.size() + " dungeons; together x" + now / was);
      System.out.println("not reached: " + missed);
      // the game's own monuments, in no mod's jar: spacing 32, 64 -> 60
      factors.putIfAbsent("minecraft:ocean_monuments", 1.8757);
      StringBuilder out = new StringBuilder("// Made by tools/DungeonRate.java: dungeons " + Math.round((more - 1) * 100) + "% more common than the pack's factor of 2 (owner, 2026-12-24).\n"
         + "// Villages and everything else keep the factor of 2. Needs a restart; only new chunks change.\n{\n  \"spreadFactor\": 2,\n  \"idBasedSalt\": true,\n  \"customSpreadFactors\": [\n    { \"structure\": \"bloxysstructures:illager_castle_big\", \"factor\": 2 }");
      factors.forEach((k, v) -> out.append(",\n    { \"structure\": \"" + k + "\", \"factor\": " + v + " }"));
      Files.writeString(Path.of(a[2]), out + "\n  ]\n}\n");
      // read it back the way the mod does (the first entry that names the set or a structure in it) and see what changes
      JsonArray custom = JsonParser.parseString(Files.readString(Path.of(a[2]))).getAsJsonObject().getAsJsonArray("customSpreadFactors");
      int right = 0, wrong = 0;
      for (String set : SETS.keySet()) {
         double f = PACK;
         for (JsonElement x : custom) {
            String n = x.getAsJsonObject().get("structure").getAsString();
            if (n.equals(set) || members.getOrDefault(set, List.of()).contains(n)) {
               f = x.getAsJsonObject().get("factor").getAsDouble();
               break;
            }
         }
         if (f == factors.getOrDefault(set, PACK)) {
            right++;
         } else {
            wrong++;
            System.out.println("WRONG " + set + " " + f);
         }
      }
      System.out.println("read back: " + right + " sets as meant, " + wrong + " not");
   }
}
