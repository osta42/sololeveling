package com.sololeveling.partymaptrial;

import com.sololeveling.Floors;
import com.sololeveling.GateRoll;
import com.sololeveling.Party;
import com.sololeveling.Pocket;
import com.sololeveling.Rank;
import com.sololeveling.SealedGates;
import com.sololeveling.Spire;
import com.sololeveling.Sys;
import java.net.InetAddress;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/** Runs in the game that hosts: moves the two hunters, and compares what their own maps show with what they should. */
public final class Director {
   static final int PORT = 25598;
   private static final Path BUS = Path.of(System.getProperty("partymap.bus", "."));
   private static final boolean ALONE = System.getProperty("partymap.trial", "").equals("alone");
   private static final int G = -60;
   private static final Map<String, Integer> SENT = new HashMap<>();
   private static MinecraftServer server;
   private static Thread director;
   private static int zoomed;

   @SubscribeEvent
   public static void onHurt(LivingIncomingDamageEvent event) {
      if (event.getEntity() instanceof ServerPlayer) {
         event.setCanceled(true);
      }
   }

   @SubscribeEvent
   public static void onTick(ServerTickEvent.Post event) {
      server = event.getServer();
      if (director == null && !server.getPlayerList().getPlayers().isEmpty()) {
         director = new Thread(Director::run, "party map trial");
         director.setDaemon(true);
         director.start();
      }
   }

   private static <T> T on(Supplier<T> what) {
      return server.submit(what).join();
   }

   private static void go(Runnable what) {
      server.submit(what).join();
   }

   private static void sleep(double seconds) {
      try {
         Thread.sleep((long)(seconds * 1000));
      } catch (InterruptedException e) {
         throw new RuntimeException(e);
      }
   }

   private static boolean until(double seconds, BooleanSupplier what) {
      long end = System.currentTimeMillis() + (long)(seconds * 1000);
      while (System.currentTimeMillis() < end) {
         if (what.getAsBoolean()) {
            return true;
         }
         sleep(0.02);
      }
      return what.getAsBoolean();
   }

   private static String see(String who, String what) {
      for (int i = 0; i < 40; i++) {
         try {
            Map<String, String> map = new LinkedHashMap<>();
            for (String line : Files.readAllLines(BUS.resolve(who + ".state"))) {
               int at = line.indexOf('=');
               if (at > 0) {
                  map.put(line.substring(0, at), line.substring(at + 1));
               }
            }
            if (!map.isEmpty()) {
               return map.getOrDefault(what, "");
            }
         } catch (Exception e) {
            // it is being written
         }
         sleep(0.01);
      }
      return "?"; // unreadable: neither "nobody" nor somebody
   }

   private static void tell(String who, String what) {
      int n = SENT.merge(who, 1, Integer::sum);
      try {
         Path tmp = BUS.resolve(who + ".next");
         Files.writeString(tmp, what);
         Files.move(tmp, BUS.resolve(who + ".cmd." + n));
      } catch (Exception e) {
         throw new RuntimeException(e);
      }
      if (!until(30, () -> see(who, "done").equals("" + n))) {
         Trial.check(false, "%s did not do: %s", who, what);
      }
   }

   private static void both(String what) {
      tell("host", what);
      tell("guest", what);
   }

   /** The game as it is, then the world map zoomed out so far that the next gate, 1024 blocks away, would fit. */
   private static void shots(String name) {
      sleep(1.5);
      both("shot " + name);
      both("map");
      sleep(1.5);
      for (; zoomed < 10; zoomed++) { // the map keeps it from one time to the next
         both("wheel -1");
         sleep(0.3);
      }
      sleep(2);
      both("shot " + name + "-world");
      both("close");
      sleep(0.5);
   }

   private static ServerPlayer player(String who) {
      return server.getPlayerList().getPlayerByName(who.equals("host") ? "Rowan" : "Tamsin");
   }

   private static void put(String who, ServerLevel level, double x, double y, double z) {
      go(() -> player(who).teleportTo(level, x, y, z, Set.of(), 180.0F, 5.0F));
   }

   /** Both maps of this player show the friend, within 3 blocks of where they stand. */
   private static boolean shows(String who, String friend, String dim) {
      double[] at = on(() -> new double[] {player(friend).getX(), player(friend).getZ()});
      for (String map : List.of("mini", "world")) {
         String[] a = see(who, map).split("[@,]");
         if (a.length != 4 || !a[0].equals(friend.equals("host") ? "Rowan" : "Tamsin") || !a[3].equals(dim) || Math.abs(Double.parseDouble(a[1]) - at[0]) > 3
            || Math.abs(Double.parseDouble(a[2]) - at[1]) > 3) {
            return false;
         }
      }
      return true;
   }

   private static void seen(String dim, String what) {
      long from = System.currentTimeMillis();
      boolean ok = until(12, () -> shows("host", "guest", dim) && shows("guest", "host", dim));
      Trial.check(ok, "%s: both maps of both players show the friend (after %d ms)", what, System.currentTimeMillis() - from);
      Trial.LOG.info("[party map trial]      host: mini {} world {} | guest: mini {} world {}", see("host", "mini"), see("host", "world"), see("guest", "mini"), see("guest", "world"));
   }

   private static boolean empty() {
      return see("host", "mini").isEmpty() && see("host", "world").isEmpty() && see("guest", "mini").isEmpty() && see("guest", "world").isEmpty();
   }

   /** Looks at every tick for that long: neither map of either player may show anybody even once. */
   private static void never(double seconds, String what) {
      sleep(1);
      both("forget");
      sleep(seconds);
      String a = see("host", "ever"), b = see("guest", "ever");
      Trial.check(a.isEmpty() && b.isEmpty() && empty(), "%s: not shown in any tick of %.0f seconds %s%s", what, seconds, a, b);
   }

   /** The host has the last word on who is shown; a game that is loading a new world hears it a moment later. */
   private static void gone(String what) {
      long from = System.currentTimeMillis();
      boolean host = until(10, () -> see("host", "mini").isEmpty() && see("host", "world").isEmpty());
      long first = System.currentTimeMillis() - from;
      Trial.check(host && until(10, Director::empty), "%s: gone from the host's maps after %d ms, from all after %d ms", what, first, System.currentTimeMillis() - from);
      Trial.LOG.info("[party map trial]      in: host {}, guest {}", see("host", "dim"), see("guest", "dim"));
   }

   private static void leave(String what) {
      long from = System.currentTimeMillis();
      go(() -> Party.leave(player("guest")));
      boolean ok = until(3, Director::empty);
      Trial.check(ok, "%s: gone from every map after %d ms", what, System.currentTimeMillis() - from);
   }

   private static void together() {
      go(() -> {
         Party.leave(player("guest"));
         Party.leave(player("host"));
         Trial.join(player("guest"), player("host"));
      });
   }

   private static boolean inGate(String who) {
      return on(() -> SealedGates.inside(player(who)));
   }

   private static SealedGates.Site gate(int x) {
      return on(() -> SealedGates.placeAt(server.overworld(), new BlockPos(x, G, 0), Rank.D,
         new GateRoll.Roll(GateRoll.Environment.BARROW, GateRoll.Clear.PURGE, GateRoll.Twist.DOUBLE_ELITES, false)));
   }

   private static void closeGates() {
      go(() -> {
         for (Object run : List.copyOf((List<?>)Trial.field(SealedGates.class, "RUNS"))) {
            Trial.call(SealedGates.class, "end", run, true);
         }
         Trial.call(SealedGates.class, "unpublish", player("host"));
         Trial.call(SealedGates.class, "unpublish", player("guest"));
      });
      sleep(1);
   }

   /** What a yes on the box does. */
   private static void yes(String who) {
      go(() -> {
         Map<Integer, ?> prompts = Trial.field(Party.class, "PROMPTS");
         for (Integer id : List.copyOf(prompts.keySet())) {
            Party.answer(player(who), id, true);
         }
      });
   }

   private static void run() {
      try {
         go(() -> {
            GameRules rules = server.getGameRules();
            rules.getRule(GameRules.RULE_DOMOBSPAWNING).set(false, server);
            rules.getRule(GameRules.RULE_DAYLIGHT).set(false, server);
            server.overworld().setDayTime(6000);
         });
         if (ALONE) {
            sleep(8);
            Trial.check(see("alone", "in").equals("true") && see("alone", "partymap").equals("true") && see("alone", "xaero").equals("false"),
               "a world is open with Party Map and without Xaero's maps");
            tell("alone", "shot 0-without-xaero");
         } else {
            two();
         }
      } catch (Throwable e) {
         Trial.LOG.error("[party map trial] broke off", e);
         Trial.check(false, "the trial broke off: %s", e);
      }
      Trial.result();
      sleep(2);
      if (!ALONE) {
         tell("guest", "quit");
         sleep(3);
      }
      tell(ALONE ? "alone" : "host", "quit");
   }

   private static void two() throws Exception {
      go(() -> {
         // only this computer can come in, and nobody's account is asked for
         server.setUsesAuthentication(false);
         try {
            server.getConnection().startTcpServerListener(InetAddress.getLoopbackAddress(), PORT);
         } catch (java.io.IOException e) {
            throw new RuntimeException(e);
         }
      });
      Files.writeString(BUS.resolve("open"), "yes");
      boolean here = until(400, () -> server.getPlayerList().getPlayers().size() == 2 && see("host", "in").equals("true") && see("guest", "in").equals("true"));
      Trial.check(here, "two games are connected");
      if (!here) {
         return;
      }
      ServerLevel over = server.overworld();
      Trial.LOG.info("[party map trial] the jar of Party Map: host {}, guest {}", see("host", "partymap"), see("guest", "partymap"));
      go(() -> {
         Sys.setLevel(player("host"), 60);
         Sys.setLevel(player("guest"), 60);
      });
      // the guest walks the land between first, so that the maps have some to show
      put("host", over, 0.5, G, 0.5);
      for (int x = 100; x <= 400; x += 100) {
         put("guest", over, x + 0.5, G, 0.5);
         sleep(3);
      }

      never(8, "400 blocks apart, no party");
      shots("1-no-party");
      go(() -> {
         Party.create(player("host"));
         Party.create(player("guest"));
      });
      never(8, "each in a party of their own");
      together();
      seen("overworld", "in one party, 400 blocks apart");
      shots("2-friend-400");
      put("guest", over, 330.5, G, 260.5);
      seen("overworld", "the friend has moved");
      put("guest", over, 12000.5, G, -9000.5);
      seen("overworld", "15,000 blocks apart");
      put("guest", over, 40.5, G, 0.5);
      seen("overworld", "40 blocks apart");
      sleep(3);
      shots("3-friend-40");
      put("guest", server.getLevel(Level.NETHER), 0.5, 120, 0.5);
      gone("one goes to the Nether");
      for (int i = 2; i <= 6; i++) {
         put("guest", over, 40.5, G, 0.5);
         seen("overworld", "back from the Nether");
         sleep(1);
         put("guest", server.getLevel(Level.NETHER), 0.5, 120, 0.5);
         gone("trip " + i + " to the Nether");
      }
      never(5, "one in the overworld, one in the Nether");
      put("guest", over, 400.5, G, 0.5);
      seen("overworld", "back in the same world");
      leave("the friend leaves the party");
      never(6, "after leaving");
      shots("4-after-leaving");
      together();
      seen("overworld", "joined again");
      go(() -> Party.leave(player("host")));
      Trial.check(until(3, Director::empty), "the other one leaves: gone as well");

      // a ping's mark on the map without a click
      tell("host", "mark 40 " + G + " -30");
      sleep(2);
      shots("5-mark");
      tell("host", "unmark");
      Trial.check(see("host", "trouble").isEmpty(), "a mark put there by a mod %s", see("host", "trouble"));

      floors(over);
      gates(over);
      Trial.check(see("host", "trouble").isEmpty() && see("guest", "trouble").isEmpty(), "no trouble in either game %s%s", see("host", "trouble"), see("guest", "trouble"));
   }

   private static void floors(ServerLevel over) {
      String spire = Pocket.DIMENSION.location().getPath();
      go(() -> {
         Spire.test(over);
         Floors.setCleared(server, 3);
      });
      together();
      seen("overworld", "in one party before the floors");
      go(() -> Floors.start(player("host"), 1));
      Trial.check(until(20, () -> see("host", "dim").equals(spire)), "the host is on floor 1");
      gone("one goes to a floor");
      never(5, "one on a floor, one outside");
      go(() -> Floors.start(player("guest"), 2));
      Trial.check(until(20, () -> see("guest", "dim").equals(spire)), "the guest is on floor 2");
      never(8, "in one party but on two floors of the same dimension");
      shots("6-two-floors");
      go(() -> {
         Floors.withdraw(player("guest"));
         Floors.start(player("guest"), 1);
      });
      seen(spire, "both on floor 1");
      shots("7-same-floor");
      leave("leaving the party on the floor");
      never(4, "on one floor, not in one party");
      go(() -> {
         Floors.withdraw(player("guest"));
         Floors.withdraw(player("host"));
         Party.leave(player("host"));
      });
      sleep(1);
   }

   private static void gates(ServerLevel over) {
      put("host", over, 3000.5, G, 12.5);
      put("guest", over, 3300.5, G, 12.5);
      sleep(4);
      SealedGates.Site one = gate(3000), two = gate(3300);
      Trial.check(one != null && two != null && one != two, "two gates stand");
      go(() -> {
         SealedGates.open(player("host"), one);
         SealedGates.open(player("guest"), two);
      });
      Trial.check(until(90, () -> inGate("host") && inGate("guest")), "each hunter is in a gate of their own");
      Trial.check(until(20, () -> see("host", "dim").equals("gates") && see("guest", "dim").equals("gates")), "both screens show the gates' dimension");
      go(() -> Trial.join(player("guest"), player("host")));
      never(8, "in one party but in two gates of the same dimension");
      shots("8-two-gates");
      closeGates();
      put("host", over, 3600.5, G, 12.5);
      put("guest", over, 3606.5, G, 12.5);
      seen("overworld", "in one party outside the gates");
      SealedGates.Site three = gate(3600);
      go(() -> SealedGates.open(player("host"), three));
      sleep(1);
      yes("guest");
      Trial.check(until(90, () -> inGate("host") && inGate("guest")), "both are in one gate");
      seen("gates", "in the same gate");
      shots("9-same-gate");
      go(() -> player("guest").teleportTo(over, 3606.5, G, 12.5, Set.of(), 0, 0));
      gone("one is out of the gate");
      never(4, "one in the gate, one outside");
      closeGates();
   }
}
