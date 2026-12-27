package com.sololeveling.partymaptrial;

import com.sololeveling.Party;
import java.lang.reflect.Method;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;

/** TESTS ONLY, never in the jar: the server's own check, and two real games (tools/party-map-trial.sh). */
@Mod("party_map_trial")
public final class Trial {
   static final Logger LOG = com.mojang.logging.LogUtils.getLogger();
   static int passed, failed;

   public Trial(net.neoforged.bus.api.IEventBus bus) {
      if (Boolean.getBoolean("partymap.check")) {
         NeoForge.EVENT_BUS.register(ServerCheck.class);
         bus.addListener((net.neoforged.neoforge.event.RegisterGameTestsEvent e) -> e.register(ServerCheck.class));
      }
      String who = System.getProperty("partymap.trial", "");
      if (who.equals("host") || who.equals("alone")) {
         NeoForge.EVENT_BUS.register(Director.class);
      }
      if (!who.isEmpty() && FMLEnvironment.dist == Dist.CLIENT) {
         NeoForge.EVENT_BUS.register(Eyes.class);
      }
   }

   static void check(boolean ok, String what, Object... with) {
      if (ok) {
         passed++;
      } else {
         failed++;
      }
      LOG.info("[party map trial] {} {}", ok ? "ok  " : "FAIL", String.format(what, with));
   }

   static void result() {
      LOG.info("[party map trial] RESULT {}: {} passed, {} went wrong", failed == 0 && passed > 0 ? "PASSED" : "NOT PASSED", passed, failed);
   }

   static Object call(Class<?> in, String name, Object... with) {
      for (Method m : in.getDeclaredMethods()) {
         if (m.getName().equals(name) && m.getParameterCount() == with.length) {
            try {
               m.setAccessible(true);
               return m.invoke(null, with);
            } catch (IllegalArgumentException e) {
               continue; // another one of that name
            } catch (ReflectiveOperationException e) {
               throw new RuntimeException(name, e);
            }
         }
      }
      throw new IllegalStateException(name);
   }

   @SuppressWarnings("unchecked")
   static <T> T field(Class<?> in, String name) {
      try {
         var f = in.getDeclaredField(name);
         f.setAccessible(true);
         return (T)f.get(null);
      } catch (ReflectiveOperationException e) {
         throw new RuntimeException(name, e);
      }
   }

   /** The new member may stand anywhere: walking up to each other is Solo Leveling's own matter. */
   static void join(ServerPlayer player, ServerPlayer leader) {
      if (Party.of(leader) == null) {
         Party.create(leader);
      }
      Object result = call(Party.class, "join", player, Party.of(leader), Double.POSITIVE_INFINITY);
      if (result != Party.Result.OK) {
         throw new IllegalStateException("cannot join: " + result);
      }
   }
}
