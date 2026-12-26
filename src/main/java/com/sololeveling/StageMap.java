package com.sololeveling;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/**
 * What a floor or a gate keeps for each fight. A {@code WeakHashMap} never lets go of a fight whose own notes point back at it, so
 * every fight ever fought stayed in memory. Here a finished one is forgotten when the next begins: not at once, since its last things may still ask.
 */
final class StageMap<K extends FloorStage, V> extends HashMap<K, V> {
   private static final List<StageMap<?, ?>> ALL = new ArrayList<>();
   private static final List<FloorStage> OVER = new ArrayList<>();

   StageMap() {
      synchronized (ALL) {
         ALL.add(this);
      }
   }

   /** This fight has ended. */
   static void over(FloorStage stage) {
      OVER.add(stage);
   }

   /** A new fight begins: the finished ones go, and all of a world that was closed meanwhile. */
   static void sweep(net.minecraft.server.level.ServerLevel level) {
      synchronized (ALL) {
         for (StageMap<?, ?> map : ALL) {
            map.keySet().removeIf(stage -> OVER.contains(stage) || stage.level.getServer() != level.getServer());
         }
      }
      OVER.clear();
   }

   /** How many fights are kept in all maps together, for the self-test. */
   static int kept() {
      synchronized (ALL) {
         return ALL.stream().mapToInt(HashMap::size).sum();
      }
   }

   @Override
   public boolean equals(Object other) {
      return this == other;
   }

   @Override
   public int hashCode() {
      return System.identityHashCode(this);
   }
}
