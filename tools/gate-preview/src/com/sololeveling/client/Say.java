package com.sololeveling.client;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** What a gate tells the preview about itself: tools/gate-preview/gates/&lt;id&gt;.txt (README.md). All of it may be left out. */
final class Say {
   record Act(String name, int[] ticks, Map<Integer, Boolean> flags, int form) {
   }

   record Prop(int[] states, int[] ticks) {
   }

   final Map<String, List<Act>> acts = new TreeMap<>();
   final Map<String, Prop> props = new TreeMap<>();
   final List<com.sololeveling.FloorPlan.View> views = new ArrayList<>();
   final Map<String, Integer> moods = new TreeMap<>();
   /** What the hall is told to do, by view; "" for all. */
   final Map<String, Integer> halls = new TreeMap<>();

   static Say read(Path file) throws java.io.IOException {
      Say say = new Say();
      if (!Files.exists(file)) {
         return say;
      }
      int n = 0;
      for (String line : Files.readAllLines(file)) {
         n++;
         line = line.replaceFirst("#.*", "").trim();
         if (line.isEmpty()) {
            continue;
         }
         String[] w = line.split("\\s+");
         try {
            switch (w[0]) {
               case "act" -> {
                  List<Integer> ticks = new ArrayList<>();
                  Map<Integer, Boolean> flags = new TreeMap<>();
                  int form = 0;
                  for (int i = 3; i < w.length; i++) {
                     if (w[i].startsWith("flag=")) {
                        flags.put(Integer.parseInt(w[i].substring(5)), true);
                     } else if (w[i].startsWith("form=")) {
                        form = Integer.parseInt(w[i].substring(5));
                     } else {
                        ticks.add(Integer.parseInt(w[i]));
                     }
                  }
                  say.acts.computeIfAbsent(w[1], k -> new ArrayList<>()).add(new Act(w[2], ticks.stream().mapToInt(i -> i).toArray(), flags, form));
               }
               case "prop" -> {
                  List<Integer> states = new ArrayList<>(), ticks = new ArrayList<>();
                  boolean at = false;
                  for (int i = 2; i < w.length; i++) {
                     if (w[i].equals("at")) {
                        at = true;
                     } else {
                        (at ? ticks : states).add(Integer.parseInt(w[i]));
                     }
                  }
                  say.props.put(w[1], new Prop(states.stream().mapToInt(i -> i).toArray(), ticks.stream().mapToInt(i -> i).toArray()));
               }
               case "view" -> {
                  for (int i = 7; i < w.length; i++) {
                     if (w[i].startsWith("mood=")) {
                        say.moods.put(w[1], Integer.parseInt(w[i].substring(5)));
                     } else if (w[i].startsWith("hall=")) {
                        say.halls.put(w[1], Integer.parseInt(w[i].substring(5)));
                     }
                  }
                  say.views.add(new com.sololeveling.FloorPlan.View(w[1], Double.parseDouble(w[2]), Double.parseDouble(w[3]), Double.parseDouble(w[4]), Float.parseFloat(w[5]), Float.parseFloat(w[6])));
               }
               default -> System.out.println(file + ":" + n + ": not understood: " + line);
            }
         } catch (RuntimeException e) {
            System.out.println(file + ":" + n + ": not understood: " + line + " (" + e.getMessage() + ")");
         }
      }
      return say;
   }
}
