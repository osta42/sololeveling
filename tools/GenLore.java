import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Everything a player can read, out of the one place it is written down (docs/story/BUILDING.md, section 2).
 * Run from the repo root: java tools/GenLore.java
 *
 * <p>Reads docs/story/PIECES.md, the tables of the eleven questions in docs/story/QUESTBOOK.md and, by hand, where each piece lies
 * ({@code data/solo_leveling/lore/places.json}). Writes {@code lore/pieces.json}, {@code lore/questions.json} (the porter's nudges and
 * answers: server only, they stand in no language file) and the words into {@code assets/solo_leveling_lore/lang/en_us.json}.
 * Stops with a list of faults and writes nothing when an id is there twice, a sign does not fit, a piece has no place, or a name slipped in
 * that players never see. java tools/GenLore.java check: only looks.
 */
public class GenLore {
   static final Path PIECES = Path.of("docs/story/PIECES.md"), BOOK = Path.of("docs/story/QUESTBOOK.md"), DATA = Path.of("src/main/resources/data/solo_leveling/lore"),
      LANG = Path.of("src/main/resources/assets/solo_leveling_lore/lang/en_us.json");
   static final int SIGN_LINES = 4, SIGN_LETTERS = 15, QUESTIONS = 11;
   /** The seven sets by the letter of their ids; the order is for ever, a piece's number comes from it (Lore.number). */
   static final String SETS = "lcvhfze";
   static final String[] HIDDEN = {"Hollow Crown", "Greywaste", "Dreadmere", "solo_leveling"};

   record Piece(String id, String title, String by, String form, String place, String text) {
   }

   static final List<String> FAULTS = new ArrayList<>();

   static void fault(String what) {
      FAULTS.add(what);
   }

   /** The piece's number for ever: 64 for each set, so that a new piece never moves an old one. */
   static int number(String id) {
      return SETS.indexOf(id.charAt(0)) * 64 + Integer.parseInt(id.substring(1)) - 1;
   }

   static List<Piece> pieces(List<String> lines) {
      List<Piece> all = new ArrayList<>();
      for (int i = 0; i < lines.size(); i++) {
         Matcher head = Pattern.compile("### ([a-z]\\d\\d?) \\| (.*)").matcher(lines.get(i));
         if (!head.matches()) {
            continue;
         }
         String line = lines.get(++i).strip();
         // the king's stone has no writer: its line begins with the bar
         String[] about = (line.startsWith("|") ? " " + line : line).split("\\|", 3);
         if (about.length < 3) {
            fault(head.group(1) + ": no line with writer, form and place");
            continue;
         }
         List<String> text = new ArrayList<>();
         while (i + 1 < lines.size() && lines.get(i + 1).startsWith(">")) {
            text.add(lines.get(++i).substring(1).strip());
         }
         all.add(new Piece(head.group(1), head.group(2).replaceAll("\\s*\\*$", "").strip(), about[0].strip(), about[1].strip(), about[2].strip(), String.join("\n", text)));
      }
      return all;
   }

   /** Asterisks must close within their paragraph. */
   static void balanced(String id, String text) {
      for (String paragraph : text.split("\n\n")) {
         if ((paragraph.length() - paragraph.replace("*", "").length()) % 2 != 0) {
            fault(id + ": an asterisk is left open in \"" + paragraph.substring(0, Math.min(30, paragraph.length())) + "\"");
         }
      }
   }

   /** places.json is one line for each piece: "id": { "at": "floor", ... }. */
   static Map<String, String> places(String json) {
      Map<String, String> places = new LinkedHashMap<>();
      Matcher m = Pattern.compile("\"([a-z]\\d\\d?)\"\\s*:\\s*\\{([^}]*)}").matcher(json);
      while (m.find()) {
         if (places.put(m.group(1), m.group(2).strip()) != null) {
            fault(m.group(1) + ": two places");
         }
      }
      return places;
   }

   static String q(String s) {
      return "\"" + s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n") + "\"";
   }

   /** The cells of a table's row. */
   static String[] cells(String row) {
      String[] cells = row.strip().replaceAll("^\\||\\|$", "").split("\\|");
      for (int i = 0; i < cells.length; i++) {
         cells[i] = cells[i].strip();
      }
      return cells;
   }

   public static void main(String[] args) throws IOException {
      List<Piece> pieces = pieces(Files.readAllLines(PIECES, StandardCharsets.UTF_8));
      Map<String, String> places = places(Files.readString(DATA.resolve("places.json"), StandardCharsets.UTF_8));
      Map<String, String> lang = new LinkedHashMap<>();
      Map<String, Piece> byId = new LinkedHashMap<>();
      StringBuilder out = new StringBuilder("{\n  \"pieces\": [\n");
      int[] count = new int[SETS.length()], built = new int[SETS.length()];
      for (Piece p : pieces) {
         if (byId.put(p.id, p) != null) {
            fault(p.id + " is there twice");
         }
         if (SETS.indexOf(p.id.charAt(0)) < 0) {
            fault(p.id + ": no such set");
            continue;
         }
         if (!List.of("book", "sign", "thing").contains(p.form)) {
            fault(p.id + ": the form is \"" + p.form + "\"");
         }
         if (p.text.isBlank()) {
            fault(p.id + ": no text");
         }
         if (p.form.equals("sign")) {
            String[] rows = p.text.split("\n");
            if (rows.length > SIGN_LINES) {
               fault(p.id + ": a sign of " + rows.length + " lines");
            }
            for (String row : rows) {
               if (row.replace("*", "").length() > SIGN_LETTERS) {
                  fault(p.id + ": the sign's line \"" + row + "\" has " + row.length() + " letters");
               }
            }
         }
         balanced(p.id, p.text);
         for (String hidden : HIDDEN) {
            if ((p.title + p.by + p.text).contains(hidden)) {
               fault(p.id + ": says \"" + hidden + "\"");
            }
         }
         String place = places.remove(p.id);
         if (place == null) {
            fault(p.id + ": no place in places.json");
            continue;
         }
         int set = SETS.indexOf(p.id.charAt(0));
         count[set]++;
         built[set] += place.contains("\"built\": true") ? 1 : 0;
         out.append("    {\"id\": ").append(q(p.id)).append(", \"form\": ").append(q(p.form)).append(", ").append(place).append("},\n");
         String key = "lore.solo_leveling." + p.id;
         lang.put(key + ".title", p.title);
         lang.put(key + ".by", p.by);
         lang.put(key + ".text", p.text);
         if (p.form.equals("sign")) {
            String[] rows = p.text.split("\n");
            for (int i = 0; i < rows.length; i++) {
               lang.put(key + ".line" + (i + 1), rows[i].replace("*", ""));   // as it stands on the sign itself
            }
         }
      }
      places.keySet().forEach(id -> fault(id + " has a place and no text"));
      out.setLength(Math.max(0, out.length() - 2));
      out.append("\n  ]\n}\n");

      // the eleven questions: | `qu_1` | **Title** · asked. "text" | pieces | answer |, and the nudges | 1 | *text* |
      Map<Integer, String> nudges = new TreeMap<>();
      List<String[]> asked = new ArrayList<>();
      for (String line : Files.readAllLines(BOOK, StandardCharsets.UTF_8)) {
         if (line.matches("\\| `qu_\\d+` \\|.*")) {
            asked.add(cells(line));
         } else if (line.matches("\\| \\d+ \\| \\*.*\\* \\|")) {
            nudges.put(Integer.parseInt(cells(line)[0]), cells(line)[1]);
         }
      }
      if (asked.size() != QUESTIONS || nudges.size() != QUESTIONS) {
         fault(asked.size() + " questions and " + nudges.size() + " nudges, not " + QUESTIONS);
      }
      Matcher stone = Pattern.compile("`lo_seventh`: task `king_named`.*porter's line \\*(.+?)\\*").matcher(Files.readString(BOOK, StandardCharsets.UTF_8));
      if (!stone.find()) {
         fault("no porter's line for the king's stone");
      }
      StringBuilder questions = new StringBuilder("{\n  \"stone\": " + q(FAULTS.isEmpty() ? stone.group(1) : "") + ",\n  \"questions\": [\n");
      for (String[] row : asked) {
         int n = Integer.parseInt(row[0].replaceAll("\\D", ""));
         Matcher m = Pattern.compile("\\*\\*(.+?)\\*\\* · (.+?) \"(.+)\"").matcher(row[1]);
         if (!m.matches()) {
            fault("question " + n + " cannot be read: " + row[1]);
            continue;
         }
         lang.put("lore.solo_leveling.q" + n + ".title", m.group(1));
         lang.put("lore.solo_leveling.q" + n + ".ask", m.group(2));
         lang.put("lore.solo_leveling.q" + n + ".text", m.group(3));
         List<String> needs = new ArrayList<>();
         Matcher id = Pattern.compile("\\b[lcvhfe]\\d\\d\\b").matcher(row[2]);
         while (id.find()) {
            if (!byId.containsKey(id.group())) {
               fault("question " + n + " asks for " + id.group() + ", which is not there");
            }
            if (!byId.get(id.group()).place.contains("?" + n)) {
               fault("question " + n + " asks for " + id.group() + ", whose place line does not say ?" + n);
            }
            needs.add(q(id.group()));
         }
         balanced("answer " + n, row[3]);
         questions.append("    {\"n\": ").append(n).append(", \"pieces\": ").append(needs).append(",\n     \"nudge\": ").append(q(nudges.getOrDefault(n, "")))
            .append(",\n     \"answer\": ").append(q(row[3])).append("},\n");
      }
      questions.setLength(Math.max(0, questions.length() - 2));
      questions.append("\n  ]\n}\n");

      // the programme: | e1 | line | d1 | line |, two gates to a row
      int gates = 0;
      for (String line : Files.readAllLines(BOOK, StandardCharsets.UTF_8)) {
         if (line.matches("\\| [edcbas][1-8] \\| .+ \\| [edcbas][1-8] \\| .+ \\|")) {
            String[] row = cells(line);
            for (int i = 0; i < 4; i += 2) {
               gates += lang.put("lore.solo_leveling.season." + row[i], row[i + 1]) == null ? 1 : 0;
            }
         }
      }
      if (gates != 48) {
         fault(gates + " gates have their line, not 48");
      }

      if (!FAULTS.isEmpty()) {
         FAULTS.forEach(f -> System.out.println("FAULT " + f));
         System.out.println(FAULTS.size() + " faults: nothing written");
         System.exit(1);
      }
      StringBuilder words = new StringBuilder("{\n");
      lang.forEach((k, v) -> words.append("  ").append(q(k)).append(": ").append(q(v)).append(",\n"));
      words.setLength(words.length() - 2);
      words.append("\n}\n");
      if (args.length == 0) {
         Files.writeString(DATA.resolve("pieces.json"), out, StandardCharsets.UTF_8);
         Files.writeString(DATA.resolve("questions.json"), questions, StandardCharsets.UTF_8);
         Files.createDirectories(LANG.getParent());
         Files.writeString(LANG, words, StandardCharsets.UTF_8);
      }
      int all = 0, stands = 0;
      for (int i = 0; i < count.length; i++) {
         System.out.println("set " + SETS.charAt(i) + ": " + built[i] + " of " + count[i] + " have a place in this build");
         all += count[i];
         stands += built[i];
      }
      System.out.println(stands + " of " + all + " pieces, " + asked.size() + " questions, 0 faults");
   }
}
