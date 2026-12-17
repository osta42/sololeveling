package com.sololeveling.client;

import com.sololeveling.Bosses;
import com.sololeveling.Net;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.neoforged.fml.ModList;

/** The boss ladder as the client shows it: the server's list, grouped by the mod each boss comes from. */
public final class BossLadder {
   /** A line of the ladder: a mod's heading (id is null), or a boss. */
   public record Row(Component name, String id, int health) {
      boolean heading() {
         return this.id == null;
      }
   }

   private static List<Row> rows = List.of();
   private static int count;

   private BossLadder() {
   }

   static List<Row> rows() {
      return rows;
   }

   /** How many bosses the ladder has. */
   static int count() {
      return count;
   }

   static void clear() {
      rows = List.of();
      count = 0;
   }

   private static String modName(String namespace) {
      return ModList.get().getModContainerById(namespace).map(mod -> mod.getModInfo().getDisplayName()).orElse(namespace);
   }

   static void onList(Net.BossList list) {
      Map<String, List<Bosses.Entry>> byMod = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
      for (Bosses.Entry entry : list.entries()) {
         ResourceLocation id = ResourceLocation.tryParse(entry.id());
         if (id != null) {
            byMod.computeIfAbsent(modName(id.getNamespace()), name -> new ArrayList<>()).add(entry);
         }
      }
      List<Row> next = new ArrayList<>();
      int bosses = 0;
      for (Map.Entry<String, List<Bosses.Entry>> mod : byMod.entrySet()) {
         next.add(new Row(Component.literal(mod.getKey()), null, 0));
         // the server sends them weakest first, and that order is kept inside each mod
         for (Bosses.Entry entry : mod.getValue()) {
            Component name = BuiltInRegistries.ENTITY_TYPE.getOptional(ResourceLocation.parse(entry.id())).map(EntityType::getDescription)
               .orElse(Component.literal(entry.id()));
            next.add(new Row(name, entry.id(), entry.health()));
            bosses++;
         }
      }
      rows = List.copyOf(next);
      count = bosses;
   }
}
