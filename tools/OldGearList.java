import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/**
 * Writes the list of retired class gear (docs/MAGIC.md, "Old gear") to src/main/resources/data/solo_leveling/old_gear.json.
 * Reads every item of Wizards, Paladins, Archers, Rogues, Armory and Spell Engine from their jars, so nothing is missed, and
 * stops at an item it has no rule for. Run from the repo root: java tools/OldGearList.java <folder with the pack's jars>
 */
public class OldGearList {
   static final Path OUT = Path.of("src/main/resources/data/solo_leveling/old_gear.json");
   /** These stay: quivers, the Auto-Fire Hook, and spell scrolls (how spells are learned). */
   static final List<String> KEPT = List.of("archers:auto_fire_hook", "archers:small_quiver", "archers:medium_quiver", "archers:large_quiver",
      "spell_engine:scroll", "spell_engine:spell_scroll");
   /** Armory's sets, in the order the owner's brief gives them. */
   static final Map<String, String> SETS = map("astral", "arcane_beam", "tempest", "arcane_barrage", "scarlet", "fire_meteor", "smouldering", "fire_storm",
      "glacier", "frost_shield", "rimeweave", "frost_lance", "avatar", "holy_circle", "absolution", "holy_penance", "justicar", "holy_guard",
      "lightbringer", "holy_judgement", "strider", "archer_barrage", "riftstalker", "archer_wolf", "deathmantle", "rogue_step", "slayer", "rogue_trap",
      "destroyer", "warrior_charge", "onslaught", "warrior_shout");
   /** What to lay beside a piece that fits several runes, by the first part of the rune's name (holy_circle and holy_penance: the healers'). */
   static final Map<String, String> CHOOSER = map("arcane", "runes:arcane_stone", "fire", "runes:fire_stone", "frost", "runes:frost_stone",
      "holy_circle", "runes:healing_stone", "holy_penance", "runes:healing_stone", "holy", "minecraft:iron_ingot", "archer", "minecraft:arrow",
      "rogue", "minecraft:leather", "warrior", "minecraft:iron_ingot");

   static Map<String, String> map(String... kv) {
      Map<String, String> m = new LinkedHashMap<>();
      for (int i = 0; i < kv.length; i += 2) {
         m.put(kv[i], kv[i + 1]);
      }
      return m;
   }

   static String group(String version) {
      return version.startsWith("arcane") || version.startsWith("fire") || version.startsWith("frost") ? "wizard" : version.startsWith("holy") ? "holy"
         : version.substring(0, version.indexOf('_'));
   }

   static String chooser(String version) {
      return CHOOSER.getOrDefault(version, CHOOSER.get(version.substring(0, version.indexOf('_'))));
   }

   static String alone(String version, int tier) {
      return "{ \"group\": \"" + group(version) + "\", \"tier\": " + tier + ", \"rune\": \"" + version + "\" }";
   }

   static String choice(List<String> versions, int tier) {
      List<String> parts = new ArrayList<>();
      versions.forEach(v -> parts.add("\"" + chooser(v) + "\": \"" + v + "\""));
      return "{ \"group\": \"" + group(versions.get(0)) + "\", \"tier\": " + tier + ", \"with\": { " + String.join(", ", parts) + " } }";
   }

   static String rule(String id, Map<String, TreeSet<String>> crystals) {
      String mod = id.substring(0, id.indexOf(':')), name = id.substring(id.indexOf(':') + 1);
      if (name.endsWith("_workbench") || id.equals("spell_engine:spell_binding") || id.equals("spell_engine:spell_book")) {
         return "{ \"group\": \"" + (mod.equals("archers") ? "archer" : mod.equals("rogues") ? "rogue" : mod.equals("paladins") ? "holy" : "wizard") + "\", \"tier\": 1 }";
      }
      if (mod.equals("armory_rpgs")) {
         if (name.equals("epic_armor_upgrade")) {
            return "{ \"group\": \"wizard\", \"tier\": 2, \"gives\": \"minecraft:diamond\", \"count\": 8 }";
         }
         if (crystals.containsKey(id)) {
            return choice(crystals.get(id).stream().map(SETS::get).toList(), 3);
         }
         String version = SETS.get(name.substring(0, name.indexOf('_')));
         return version == null ? null : alone(version, 3);
      }
      boolean armour = name.matches(".*_(head|chest|legs|feet)");
      int tier = armour ? name.matches("(wizard|paladin|priest|archer|rogue|warrior)_.*") ? 1 : 2
         : name.matches("(aether|aeternium|ruby|crystal)_.*|staff_(ruby|crystal|smaragdant)_.*") ? 3
         : name.matches("(diamond|netherite|royal|mechanic)_.*|(staff|wand)_netherite_.*|(staff|wand)_(arcane|fire|frost)|holy_(staff|wand)|heavy_crossbow|rapid_crossbow") ? 2 : 1;
      switch (mod) {
         case "wizards":
            if (name.matches("wizard_robe_.*|staff_wizard|aether_wizard_staff|wand_novice")) {
               return choice(List.of("arcane_beam", "fire_meteor", "frost_shield"), tier);
            }
            return name.contains("arcane") ? alone("arcane_beam", tier) : name.contains("fire") ? alone("fire_meteor", tier) : name.contains("frost") ? alone("frost_shield", tier) : null;
         case "paladins":
            return name.matches(".*(priest_robe|prior_robe|_staff|_wand).*") ? alone("holy_circle", tier)
               : name.matches(".*(paladin_armor|crusader_armor|claymore|great_hammer|mace|kite_shield).*") ? alone("holy_guard", tier) : null;
         case "archers":
            return name.matches(".*(archer_armor|ranger_armor|bow|spear).*") ? alone("archer_barrage", tier) : null;
         case "rogues":
            return name.matches(".*(rogue_armor|assassin_armor|dagger|sickle).*") ? alone("rogue_step", tier)
               : name.matches(".*(warrior_armor|berserker_armor|double_axe|glaive).*") ? alone("warrior_charge", tier) : null;
         default:
            return null;
      }
   }

   public static void main(String[] args) throws Exception {
      TreeSet<String> ids = new TreeSet<>();
      Map<String, TreeSet<String>> crystals = new TreeMap<>();
      try (Stream<Path> jars = Files.list(Path.of(args[0]))) {
         for (Path jar : jars.filter(p -> p.getFileName().toString().matches("(wizards|paladins|archers|rogues|armory|spell_engine)-neoforge.*\\.jar")).toList()) {
            try (ZipFile zip = new ZipFile(jar.toFile())) {
               for (ZipEntry entry : (Iterable<ZipEntry>)zip.stream().map(e -> (ZipEntry)e)::iterator) {
                  if (entry.getName().matches("assets/(wizards|paladins|archers|rogues|armory_rpgs|spell_engine)/lang/en_us\\.json")) {
                     Matcher m = Pattern.compile("\"(?:item|block)\\.(wizards|paladins|archers|rogues|armory_rpgs|spell_engine)\\.([a-z0-9_]+)\"").matcher(read(zip, entry));
                     while (m.find()) {
                        ids.add(m.group(1) + ":" + m.group(2));
                     }
                  } else if (entry.getName().startsWith("data/armory_rpgs/recipe/smithing_")) {
                     String text = read(zip, entry);
                     Matcher crystal = Pattern.compile("armory_rpgs:[a-z_]+_upgrade_crystal").matcher(text), set = Pattern.compile("armory_rpgs:([a-z]+)_(?:robe|armor)_").matcher(text);
                     if (crystal.find() && set.find()) {
                        crystals.computeIfAbsent(crystal.group(), c -> new TreeSet<>()).add(set.group(1));
                     }
                  }
               }
            }
         }
      }
      List<String> lines = new ArrayList<>(), unknown = new ArrayList<>();
      for (String id : ids) {
         if (!KEPT.contains(id)) {
            String rule = rule(id, crystals);
            (rule == null ? unknown : lines).add(rule == null ? id : "    \"" + id + "\": " + rule);
         }
      }
      if (!unknown.isEmpty() || crystals.size() != 8) {
         throw new IllegalStateException("No rule for " + unknown + "; crystals " + crystals);
      }
      StringBuilder kept = new StringBuilder();
      KEPT.forEach(k -> kept.append(kept.isEmpty() ? "" : ", ").append('"').append(k).append('"'));
      Files.writeString(OUT, "{\n  \"kept\": [" + kept + "],\n  \"items\": {\n" + String.join(",\n", lines) + "\n  }\n}\n");
      System.out.println(lines.size() + " retired, " + KEPT.size() + " kept, crystals " + crystals);
   }

   static String read(ZipFile zip, ZipEntry entry) throws Exception {
      try (InputStream in = zip.getInputStream(entry)) {
         return new String(in.readAllBytes(), StandardCharsets.UTF_8);
      }
   }
}
