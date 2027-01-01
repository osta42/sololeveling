package com.huntercampaign.places;

import java.util.Map;
import java.util.TreeMap;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.bus.api.IEventBus;

/** The made places, each under its name: /campaign build &lt;name&gt; puts it into the land of seed 3220. */
public final class Places {
   public interface Place {
      /** Builds all of it, the same every time. Sets its {@link Spots} as well. */
      void build(ServerLevel level);
   }

   public static final Map<String, Place> ALL = new TreeMap<>();

   private Places() {
   }

   /** One line for each place, so that builders do not meet in this file: each place adds itself in its own init. */
   public static void init(IEventBus bus) {
      Town.init();
      TollPit.init();
      Road.init();
   }
}
