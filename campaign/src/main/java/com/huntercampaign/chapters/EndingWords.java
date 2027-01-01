package com.huntercampaign.chapters;

import com.huntercampaign.Story;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.server.level.ServerPlayer;

/**
 * The one table of earlier choices. Chapters 2 to 5 set their own words; here each is read, under whatever name it has, and put
 * into a word of the ending's own ("e.ivo"). Talks and scenes of chapters 6 to 8 ask only for those. Should a chapter name its
 * word or its answers otherwise: change the line here, nothing else.
 */
final class EndingWords {
   /** Ours; the names it may have, first found counts; their answers to ours; what it is if nobody has said. */
   private record Word(String ours, List<String> theirs, Map<String, String> means, String else_) {
   }

   private static final List<Word> TABLE = List.of(
      // 1: work, town, walk
      new Word("e.ruddock", List.of("ruddock.end"), Map.of(), "work"),
      new Word("e.cold", List.of("foes.cold"), Map.of(), "sneaked"),
      // 2: where Wat lives: town or greer
      new Word("e.wat", List.of("c2.wat", "wat.home", "c2.choice", "wat"), Map.of("threescore", "town", "home", "town", "tess", "town"), "town"),
      // 3: who got the medicine: greer or town
      new Word("e.medicine", List.of("c3.medicine", "c3.choice", "medicine"), Map.of("madder", "town", "hesper", "town"), "town"),
      // 4: Greer's own work: broken or used
      new Word("e.work", List.of("c4.bell", "c4.choice", "c4.end"), Map.of("break", "broken", "use", "used", "once", "used"), "broken"),
      // 5: home, stays or asked
      new Word("e.ivo", List.of("c5.ivo", "c5.choice", "ivo.end"), Map.of("bring", "home", "stay", "stays", "ask", "asked", "leads", "asked"), "asked"));

   private EndingWords() {
   }

   /** Reads them anew; each step of the ending begins with it. */
   static void read(ServerPlayer hunter) {
      Story story = Story.of(hunter);
      Map<String, String> now = new LinkedHashMap<>();
      for (Word word : TABLE) {
         String said = word.theirs.stream().map(story::get).filter(one -> !one.isEmpty()).findFirst().orElse(word.else_);
         now.put(word.ours, word.means.getOrDefault(said, said));
      }
      boolean gave = now.get("e.medicine").equals("greer"), used = now.get("e.work").equals("used");
      now.put("e.trust", gave || used ? "yes" : "no");
      now.put("e.corin", gave ? "better" : "gone");
      now.forEach((name, what) -> {
         if (!story.get(name).equals(what)) {
            story.set(name, what);
         }
      });
   }

   /** What the report and the test name. */
   static List<String> expected() {
      return TABLE.stream().map(word -> word.ours + " from " + word.theirs).toList();
   }
}
