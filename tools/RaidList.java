import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Writes the mod's raid list (data/solo_leveling/raids.json) from the structure catalogue: every structure classed as
 * a raid, with its size grade, whether it has a boss, and the monster family most of its spawners belong to.
 *
 * Run from the repository's root: java tools/RaidList.java
 *
 * The list is generated, so correct the catalogue (docs/structure-catalogue.tsv) or the families file and run this
 * again rather than editing raids.json by hand.
 */
public final class RaidList {
   /** A raid has a family when at least this share of the monsters its spawners name belong to it. */
   static final double FAMILY_SHARE = 0.6;

   public static void main(String[] args) throws IOException {
      Path root = Path.of(args.length > 0 ? args[0] : ".");
      Map<String, String> families = families(Files.readString(root.resolve("src/main/resources/data/solo_leveling/families.json")));
      List<String> lines = Files.readAllLines(root.resolve("docs/structure-catalogue.tsv"));
      Map<String, String> raids = new TreeMap<>();
      int withFamily = 0;
      int withBoss = 0;
      for (String line : lines.subList(1, lines.size())) {
         String[] cell = line.split("\t", -1);
         if (cell.length < 15 || !cell[2].equals("raid")) {
            continue;
         }
         if (!cell[0].matches("[a-z0-9_.-]+:[a-z0-9_./-]+")) {
            // not a structure the game can look up (the vanilla monster room is a feature)
            System.out.println("left out: " + cell[0]);
            continue;
         }
         int grade = Integer.parseInt(cell[3].trim());
         // the boss column lists creatures, blocks and markers ("x3" is a count). A creature marked "(mini ...)" is a strong
         // monster, not a boss the raid ends with. A block (an altar) or a marker means the boss appears later:
         // raid_bosses.json names who comes, and without it any creature tagged as a boss counts.
         List<String> bosses = new ArrayList<>();
         boolean altar = false;
         for (String item : cell[14].split(",(?![^()]*\\))")) {
            String one = item.trim();
            if (one.isEmpty() || one.contains("(mini")) {
               continue;
            }
            if (one.startsWith("block ") || one.startsWith("marker ")) {
               altar = true;
               continue;
            }
            one = one.replaceAll("\\s*\\(.*\\)$", "").replaceAll("\\s+x\\d+$", "").trim();
            if (one.matches("[a-z0-9_.-]+:[a-z0-9_./-]+") && !bosses.contains("\"" + one + "\"")) {
               bosses.add("\"" + one + "\"");
            }
         }
         boolean boss = altar || !bosses.isEmpty();
         String family = family(cell[12], families);
         withFamily += family.isEmpty() ? 0 : 1;
         withBoss += boss ? 1 : 0;
         raids.put(cell[0], "{\"grade\": " + grade + (family.isEmpty() ? "" : ", \"family\": \"" + family + "\"") + (boss ? ", \"boss\": true" : "")
            + (bosses.isEmpty() ? "" : ", \"bosses\": [" + String.join(", ", bosses) + "]") + "}");
      }
      StringBuilder out = new StringBuilder("{\n  \"raids\": {\n");
      int i = 0;
      for (Map.Entry<String, String> raid : raids.entrySet()) {
         out.append("    \"").append(raid.getKey()).append("\": ").append(raid.getValue()).append(++i < raids.size() ? ",\n" : "\n");
      }
      out.append("  }\n}\n");
      Files.writeString(root.resolve("src/main/resources/data/solo_leveling/raids.json"), out.toString(), StandardCharsets.UTF_8);
      System.out.println(raids.size() + " raids written, " + withFamily + " with a family, " + withBoss + " with a boss");
   }

   /** Monster id to family name, from the families file. Its "bosses" list is not a family. */
   static Map<String, String> families(String json) {
      Map<String, String> byMob = new HashMap<>();
      Matcher list = Pattern.compile("\"(\\w+)\"\\s*:\\s*\\[([^\\]]*)\\]").matcher(json);
      while (list.find()) {
         if (list.group(1).equals("bosses")) {
            continue;
         }
         Matcher id = Pattern.compile("\"([a-z0-9_.-]+:[a-z0-9_./-]+)\"").matcher(list.group(2));
         while (id.find()) {
            byMob.put(id.group(1), list.group(1));
         }
      }
      return byMob;
   }

   static String family(String spawnerMobs, Map<String, String> families) {
      Map<String, Integer> count = new HashMap<>();
      int total = 0;
      for (String mob : spawnerMobs.split(",")) {
         mob = mob.trim();
         if (mob.isEmpty()) {
            continue;
         }
         total++;
         String family = families.get(mob);
         if (family != null) {
            count.merge(family, 1, Integer::sum);
         }
      }
      for (Map.Entry<String, Integer> entry : count.entrySet()) {
         if (entry.getValue() >= total * FAMILY_SHARE) {
            return entry.getKey();
         }
      }
      return "";
   }
}
