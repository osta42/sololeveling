package com.huntercampaign.chapters;

import com.huntercampaign.Campaign;
import java.util.LinkedHashMap;
import java.util.Map;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/** Only in picture runs of chapter 2: whenever the server takes longer than half a second from one tick to the next, the log says how long, and where it stood meanwhile. */
@EventBusSubscriber(modid = Campaign.MODID)
final class Chapter2Watch {
   private static final boolean ON = System.getProperty("huntercampaign.views", "").startsWith("chapter2");
   private static volatile long last;
   private static volatile Thread server;
   private static final Map<String, Integer> SEEN = new LinkedHashMap<>();
   private static int samples;
   /** The longest tick since somebody last asked, in ms, and how many were over 100 ms. */
   static long worst;
   static int slow;
   /** What is being done just now, for the log. */
   static volatile String what = "";

   private Chapter2Watch() {
   }

   @SubscribeEvent
   public static void onStart(ServerStartedEvent event) {
      if (!ON) {
         return;
      }
      server = event.getServer().getRunningThread();
      last = System.nanoTime();
      Thread eye = new Thread(() -> {
         while (server != null && server.isAlive()) {
            try {
               Thread.sleep(100L);
            } catch (InterruptedException e) {
               return;
            }
            if (System.nanoTime() - last > 400_000_000L) {
               StringBuilder s = new StringBuilder();
               StackTraceElement[] all = server.getStackTrace();
               int told = 0;
               for (int i = 0; i < all.length && told < 26; i++) {
                  String one = all[i].getClassName();
                  if (i < 3 || !one.startsWith("java.") && !one.startsWith("jdk.") && !one.startsWith("it.unimi")) {
                     s.append("\n      ").append(one.substring(one.lastIndexOf('.') + 1)).append('.').append(all[i].getMethodName()).append(':').append(all[i].getLineNumber());
                     told++;
                  }
               }
               synchronized (SEEN) {
                  SEEN.merge(s.toString(), 1, Integer::sum);
                  samples++;
               }
            }
         }
      }, "chapter2-watch");
      eye.setDaemon(true);
      eye.start();
   }

   @SubscribeEvent(priority = EventPriority.LOWEST)
   public static void onTick(ServerTickEvent.Post event) {
      if (!ON) {
         return;
      }
      long now = System.nanoTime(), took = (now - last) / 1_000_000L;
      last = now;
      worst = Math.max(worst, took);
      slow += took > 100L ? 1 : 0;
      synchronized (SEEN) {
         if (took > 500L) {
            Campaign.LOG.info("[chapter2 watch] {} ms without a tick ({}); {} samples", took, what, samples);
            SEEN.entrySet().stream().sorted((a, b) -> b.getValue() - a.getValue()).limit(took > 3000L ? 4 : 2).forEach(e -> Campaign.LOG.info("[chapter2 watch]   {}x{}", e.getValue(), e.getKey()));
         }
         SEEN.clear();
         samples = 0;
      }
   }
}
