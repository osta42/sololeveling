package com.huntercampaign.scenes;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.huntercampaign.Campaign;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.AddReloadListenerEvent;

/** The "passing" lines of the talk files, read once more here: a scene has to know how long a line is to wait for its reader. */
@EventBusSubscriber(modid = Campaign.MODID)
final class Lines {
   private static volatile Map<String, List<String>> all = Map.of();
   private static final Map<String, Integer> SAID = new HashMap<>();

   private Lines() {
   }

   @SubscribeEvent
   public static void onReload(AddReloadListenerEvent event) {
      event.addListener(new SimpleJsonResourceReloadListener(new Gson(), "talk") {
         @Override
         protected void apply(Map<ResourceLocation, JsonElement> files, ResourceManager manager, ProfilerFiller profiler) {
            Map<String, List<String>> read = new HashMap<>();
            files.forEach((id, file) -> {
               if (id.getNamespace().equals(Campaign.MODID) && file.getAsJsonObject().has("passing")) {
                  file.getAsJsonObject().getAsJsonObject("passing").entrySet()
                     .forEach(e -> read.put(id.getPath() + "/" + e.getKey(), e.getValue().getAsJsonArray().asList().stream().map(JsonElement::getAsString).toList()));
               }
            });
            all = Map.copyOf(read);
         }
      });
   }

   /** The next of the lines for this occasion; empty if there is none. */
   static String pick(String talk, String occasion) {
      List<String> lines = all.getOrDefault(talk + "/" + occasion, List.of());
      if (lines.isEmpty()) {
         Stage.missing("line " + talk + "/" + occasion);
         return "";
      }
      return lines.get((SAID.merge(talk + "/" + occasion, 1, Integer::sum) - 1) % lines.size());
   }

   static List<String> faults() {
      return all.entrySet().stream().filter(e -> e.getKey().startsWith("scene_")).flatMap(e -> e.getValue().stream().filter(line -> line.length() > 150).map(line -> e.getKey() + ": a line of " + line.length())).toList();
   }
}
