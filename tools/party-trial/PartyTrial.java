package com.sololeveling;

import java.lang.reflect.Method;
import java.net.InetAddress;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.slf4j.Logger;

/**
 * TRIAL ONLY (tools/party-trial.sh copies it in for the run). Two connected players go through everything a party does
 * together. It runs in the game that hosts; both games write down what their own player sees (PartyTrialClient), and the
 * checks compare those two screens with the server.
 */
@EventBusSubscriber(modid = SoloLeveling.MODID)
public final class PartyTrial {
   public static final int PORT = 25599;
   private static final Logger LOG = com.mojang.logging.LogUtils.getLogger();
   private static final boolean ON = System.getProperty("sololeveling.partytrial", "").equals("host");
   private static final Path BUS = Path.of(System.getProperty("sololeveling.partytrial.bus", "."));
   private static final String ONLY = System.getProperty("sololeveling.partytrial.only", "");
   private static final int ENTER = 257, RIGHT = 262, LEFT = 263;
   private static MinecraftServer server;
   private static Thread director;
   private static int passed, failed;
   private static final Map<String, Integer> SENT = new HashMap<>();
   /** Nobody of the two can die while this is set; the creatures don't know. */
   private static volatile boolean kept = true;
   private static volatile boolean watching;
   private static final Map<UUID, Set<UUID>> TARGETS = new HashMap<>();
   private static final Map<UUID, Integer> STRUCK = new HashMap<>();
   /** In which tick each player came onto which floor, and out of the lift. */
   private static final Map<UUID, int[]> CAME = new HashMap<>();

   private PartyTrial() {
   }

   @SubscribeEvent(priority = EventPriority.LOWEST)
   public static void onHurt(LivingIncomingDamageEvent event) {
      if (ON && kept && event.getEntity() instanceof ServerPlayer p) {
         if (event.getSource().getEntity() instanceof Mob) {
            STRUCK.merge(p.getUUID(), 1, Integer::sum);
         }
         event.setCanceled(true);
      }
   }

   @SubscribeEvent
   public static void onTick(ServerTickEvent.Post event) {
      if (!ON) {
         return;
      }
      server = event.getServer();
      for (ServerPlayer p : server.getPlayerList().getPlayers()) {
         int floor = Floors.floor(p);
         int[] old = CAME.get(p.getUUID());
         if (old == null || old[0] != floor) {
            CAME.put(p.getUUID(), new int[] {floor, server.getTickCount()});
         }
         if (watching) {
            for (Mob mob : mobs(p)) {
               if (prey(mob) instanceof ServerPlayer at) {
                  TARGETS.computeIfAbsent(mob.getUUID(), id -> new HashSet<>()).add(at.getUUID());
               }
            }
         }
      }
      if (director == null && !server.getPlayerList().getPlayers().isEmpty()) {
         director = new Thread(PartyTrial::run, "party trial");
         director.setDaemon(true);
         director.start();
      }
   }

   // ---------------------------------------------------------------- tools

   private static <T> T on(Supplier<T> what) {
      return server.submit(what).join();
   }

   private static void go(Runnable what) {
      server.submit(what).join();
   }

   private static void check(boolean ok, String what, Object... with) {
      if (ok) {
         passed++;
      } else {
         failed++;
      }
      LOG.info("[party trial] {} {}", ok ? "ok  " : "FAIL", String.format(what, with));
      if (!ok) {
         LOG.info("[party trial]      host sees {}", all("host"));
         LOG.info("[party trial]      guest sees {}", all("guest"));
      }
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
         sleep(0.05);
      }
      return what.getAsBoolean();
   }

   private static Map<String, String> all(String who) {
      for (int i = 0; i < 40; i++) {
         try {
            Map<String, String> map = new java.util.LinkedHashMap<>();
            for (String line : Files.readAllLines(BUS.resolve(who + ".state"))) {
               int at = line.indexOf('=');
               if (at > 0) {
                  map.put(line.substring(0, at), line.substring(at + 1));
               }
            }
            if (!map.isEmpty()) {
               return map;
            }
         } catch (Exception e) {
            // it is being written
         }
         sleep(0.02);
      }
      return Map.of();
   }

   private static String see(String who, String what) {
      return all(who).getOrDefault(what, "");
   }

   private static boolean is(String who, String what, Object value) {
      return see(who, what).equals("" + value);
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
      if (!until(30, () -> is(who, "done", n))) {
         check(false, "%s did not do: %s", who, what);
      }
   }

   private static void shot(String name) {
      tell("host", "shot " + name);
      tell("guest", "shot " + name);
   }

   private static ServerPlayer player(String who) {
      return server.getPlayerList().getPlayerByName(who.equals("host") ? "Rowan" : "Tamsin");
   }

   private static String said(Component line) {
      return line.getString();
   }

   private static boolean heard(String who, Party.Result result) {
      return until(5, () -> see(who, "chat").contains(said(Component.translatable(result.key()))));
   }

   private static boolean heard(String who, String key, Object... with) {
      return until(5, () -> see(who, "chat").contains(said(Component.translatable(key, with))));
   }

   private static void put(String who, double x, double y, double z) {
      go(() -> {
         ServerPlayer p = player(who);
         p.stopRiding();
         p.teleportTo(server.overworld(), x, y, z, Set.of(), 180.0F, 5.0F);
      });
   }

   private static Object call(Class<?> in, String name, Object... with) {
      for (Method m : in.getDeclaredMethods()) {
         if (m.getName().equals(name) && m.getParameterCount() == with.length) {
            try {
               m.setAccessible(true);
               return m.invoke(null, with);
            } catch (ReflectiveOperationException | IllegalArgumentException e) {
               throw new RuntimeException(name, e);
            }
         }
      }
      throw new IllegalStateException(name);
   }

   @SuppressWarnings("unchecked")
   private static <T> T field(Class<?> in, String name) {
      try {
         var f = in.getDeclaredField(name);
         f.setAccessible(true);
         return (T)f.get(null);
      } catch (ReflectiveOperationException e) {
         throw new RuntimeException(name, e);
      }
   }

   /** Whom it fights: the descent's own creatures keep that to themselves. */
   private static ServerPlayer prey(Mob mob) {
      if (mob instanceof DeepBoss) {
         if (mob instanceof FloorMob floor && floor.asleep()) {
            return null;
         }
         try {
            var f = DeepBoss.class.getDeclaredField("prey");
            f.setAccessible(true);
            return (ServerPlayer)f.get(mob);
         } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
         }
      }
      return mob.getTarget() instanceof ServerPlayer at ? at : null;
   }

   private static boolean won(int floor) {
      return on(() -> {
         Object instance = ((Map<?, ?>)field(Floors.class, "INSTANCES")).get(floor);
         try {
            var f = instance == null ? null : instance.getClass().getDeclaredField("state");
            if (f != null) {
               f.setAccessible(true);
            }
            return f != null && f.getInt(instance) == 2;
         } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
         }
      });
   }

   private static List<Mob> mobs(ServerPlayer p) {
      return p.serverLevel().getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(120.0), m -> m instanceof Enemy && m.isAlive());
   }

   private static int floor(String who) {
      return on(() -> Floors.floor(player(who)));
   }

   /** Both off every floor, alive, asked nothing, standing in the car, in one party that Rowan leads. */
   private static void home(boolean party) {
      go(() -> {
         for (String who : List.of("host", "guest")) {
            ServerPlayer p = player(who);
            Floors.withdraw(p);
            if (Raids.state(Sys.data(p)) == Raids.INSIDE) {
               Raids.finish(p, false);
            }
            Raids.withdraw(p);
            p.setGameMode(GameType.SURVIVAL);
            p.setHealth(p.getMaxHealth());
            p.getFoodData().setFoodLevel(20);
            p.setLastHurtByMob(null);
            p.setLastHurtMob(null);
         }
      });
      if (party) {
         go(() -> {
            ServerPlayer host = player("host"), guest = player("guest");
            Party.Group group = Party.of(host);
            if (group == null || Party.of(guest) != group || !group.leader.equals(host.getUUID())) {
               Party.leave(guest);
               Party.leave(host);
               Party.create(host);
               guest.teleportTo(host.serverLevel(), host.getX(), host.getY(), host.getZ(), Set.of(), 0, 0);
               Party.join(guest, Party.of(host));
            }
         });
      }
      put("host", -0.6, 101, 2.0);
      put("guest", 1.6, 101, 2.0);
      until(10, () -> on(Ride::free));
      go(() -> {
         for (String who : List.of("host", "guest")) {
            Sys.data(player(who)).time("spire.rest", 0L);
         }
      });
      for (String who : List.of("host", "guest")) {
         if (!see(who, "screen").isEmpty()) {
            tell(who, "close");
         }
         tell(who, "clear");
      }
      sleep(1);
   }

   /** The leader works the dial and asks for the floor picked out; both screens show the menu before that. */
   private static void ask(int floor, String shot) {
      go(() -> Floors.showMenu(player("host")));
      check(until(8, () -> is("host", "screen", "SpireScreen") && is("guest", "screen", "SpireScreen")), "the leader works the dial: the menu opens on both screens");
      for (int i = 0; i < 24 && !is("host", "floor", floor); i++) {
         tell("host", "press " + (Integer.parseInt("0" + see("host", "floor")) < floor ? RIGHT : LEFT));
         sleep(0.3);
      }
      check(until(4, () -> is("host", "floor", floor) && is("guest", "floor", floor)), "the member's menu follows the leader's choice to floor %d", floor);
      if (shot != null) {
         shot(shot + "-menu");
      }
      tell("host", "press " + ENTER);
      check(until(5, () -> is("guest", "prompt", Party.PROMPT_READY)), "the member is asked whether they are ready");
      check(until(5, () -> is("host", "checking", true) && is("guest", "checking", true)), "both screens show the ready check");
      check(until(5, () -> is("guest", "screen", "")), "the member's menu closes for the question");
      if (shot != null) {
         sleep(0.6);
         shot(shot + "-ready");
      }
      check(on(() -> Floors.floor(player("host")) == 0 && Ride.free()), "nothing moves before the answer");
   }

   /** Both have come onto this floor together, in its car, and both screens say so. */
   private static void arrived(int floor, double seconds) {
      check(until(seconds, () -> floor("host") == floor && floor("guest") == floor), "both arrive on floor %d (host %d, guest %d)", floor, floor("host"), floor("guest"));
      int[] ticks = on(() -> new int[] {CAME.get(player("host").getUUID())[1], CAME.get(player("guest").getUUID())[1]});
      check(Math.abs(ticks[0] - ticks[1]) <= 1, "they arrive in the same moment (ticks %d and %d)", ticks[0], ticks[1]);
      for (String who : List.of("host", "guest")) {
         String[] at = {""};
         // the land round them is there a moment after they are
         until(10, () -> (at[0] = on(() -> {
            ServerPlayer p = player(who);
            HallProp car = HallProp.near(p.serverLevel(), HallProp.CAR, p.blockPosition(), 8.0);
            return car == null ? "no car" : Math.sqrt(p.distanceToSqr(car.getX(), p.getY(), car.getZ() - 2.4)) < 3.4 && Math.abs(p.getY() - car.getY()) < 1.5 ? "" : p.position() + " car " + car.position();
         })).isEmpty());
         check(at[0].isEmpty(), "%s stands in the floor's car %s", who, at[0]);
      }
      double apart = on(() -> (double)player("host").distanceTo(player("guest")));
      check(apart > 0.6, "side by side, not in each other (%.2f apart)", apart);
      check(until(15, () -> !see("host", "dim").equals("overworld") && see("host", "dim").equals(see("guest", "dim")) && is("host", "screen", "") && is("guest", "screen", "")),
         "both screens show the floor (%s, %s)", see("host", "dim"), see("guest", "dim"));
      check(until(10, () -> is("host", "sees", 2) && is("guest", "sees", 2)), "they see each other there");
   }

   private static void win(int floor) {
      for (int i = 0; i < 90 && !won(floor); i++) {
         go(() -> {
            for (Mob mob : mobs(player("guest").serverLevel().players().isEmpty() ? player("host") : Floors.floor(player("guest")) == floor ? player("guest") : player("host"))) {
               mob.invulnerableTime = 0;
               mob.hurt(mob.damageSources().genericKill(), 1.0E9F);
            }
         });
         sleep(1);
      }
      check(won(floor), "floor %d is won", floor);
   }

   // ---------------------------------------------------------------- the parts

   private static void joining() {
      go(() -> {
         Party.leave(player("guest"));
         Party.leave(player("host"));
      });
      home(false);
      tell("host", "act " + Actions.PARTY_CREATE + " 0 0");
      check(until(5, () -> !is("host", "party", 0)), "the leader makes a party");
      tell("guest", "act " + Actions.PARTY_LOOK + " 0 0");
      check(until(5, () -> !is("guest", "near", 0)), "the other sees it in their list");
      String id = see("guest", "near");
      put("guest", 300, -60, 0);
      sleep(1);
      tell("guest", "act " + Actions.PARTY_JOIN + " " + id + " 0");
      check(heard("guest", Party.Result.TOO_FAR) && is("host", "prompt", 0), "from too far away it is refused, and the leader is not bothered");
      put("guest", 1.6, 101, 2.0);
      sleep(1);
      tell("guest", "act " + Actions.PARTY_JOIN + " " + id + " 0");
      check(until(5, () -> is("host", "prompt", Party.PROMPT_JOIN) && see("host", "who").contains("Tamsin")), "the request to join is on the leader's screen, with the name");
      sleep(3);
      check(is("host", "size", 1) && is("guest", "party", 0) && on(() -> Party.of(player("guest"))) == null, "nobody has joined before the yes");
      shot("1-join-asked");
      tell("host", "no");
      sleep(1);
      check(is("guest", "party", 0) && heard("guest", "party.solo_leveling.join.no"), "a no keeps them out, and they are told");
      go(() -> ((Map<?, ?>)field(Party.class, "REFUSED")).clear());
      tell("guest", "act " + Actions.PARTY_JOIN + " " + id + " 0");
      check(until(5, () -> is("host", "prompt", Party.PROMPT_JOIN)), "asked again, the leader sees it again");
      tell("host", "yes");
      check(until(5, () -> is("host", "size", 2) && is("guest", "size", 2) && is("host", "leader", "Rowan") && is("guest", "leader", "Rowan")), "a yes lets them in; both screens show both, and who leads");
      sleep(1);
      shot("1-joined");
      tell("guest", "party");
      sleep(1);
      shot("1-party-page");
      tell("guest", "close");
   }

   private static void lift() {
      home(true);
      // a member at the dial while the leader is somewhere else
      put("host", 40, -60, 0);
      sleep(1);
      go(() -> Floors.showMenu(player("guest")));
      check(until(5, () -> see("host", "chat").contains(said(Component.translatable("spire.solo_leveling.menu.wanted", "Tamsin")))), "a member at the dial: the leader is told that they are wanted");
      check(is("guest", "screen", ""), "the member gets no menu without the leader");
      put("host", -0.6, 101, 2.0);
      sleep(1);
      go(() -> Floors.showMenu(player("guest")));
      check(until(8, () -> is("host", "screen", "SpireScreen") && is("guest", "screen", "SpireScreen")), "with the leader there the member's hand opens it for both");
      tell("guest", "press " + ENTER);
      tell("guest", "act " + Actions.SPIRE_ENTER + " 1 0");
      sleep(2);
      check(is("host", "checking", false) && is("host", "prompt", 0) && on(Ride::free), "the member cannot start the lift, by the menu or behind its back");
      tell("host", "close");
      check(until(5, () -> is("guest", "screen", "")), "the leader closes the menu: it closes for both");
      sleep(1);
      // one says no
      ask(1, "2-lift");
      tell("guest", "no");
      check(until(5, () -> is("host", "checking", false)), "one no ends the ready check");
      check(heard("host", "party.solo_leveling.ready.no", "Tamsin"), "the leader reads who was not ready");
      sleep(6);
      check(floor("host") == 0 && floor("guest") == 0 && on(Ride::free), "after a no nobody goes anywhere");
      if (!is("host", "screen", "")) {
         tell("host", "close");
      }
      sleep(1);
      // everyone ready
      ask(1, null);
      tell("guest", "yes");
      check(until(12, () -> is("host", "lift", 2) && is("guest", "lift", 2) && is("host", "rider", true) && is("guest", "rider", true)), "both screens show the car sinking (host %s, guest %s)",
         see("host", "lift"), see("guest", "lift"));
      sleep(2);
      shot("2-lift-riding");
      arrived(1, 40);
      sleep(1);
      shot("2-lift-floor-1");
   }

   private static void creatures() {
      if (floor("host") != 1) {
         home(true);
         ask(1, null);
         tell("guest", "yes");
         arrived(1, 40);
      }
      check(until(10, () -> on(() -> mobs(player("host")).size()) > 0), "the floor has creatures");
      sleep(2);
      String health = on(() -> {
         int right = 0, all = 0;
         for (Mob mob : mobs(player("host"))) {
            all++;
            AttributeModifier more = mob.getAttribute(Attributes.MAX_HEALTH).getModifier(ResourceLocation.fromNamespaceAndPath(SoloLeveling.MODID, "company"));
            right += more != null && Math.abs(more.amount() - 0.4) < 1.0E-6 ? 1 : 0;
         }
         return right + "/" + all;
      });
      check(health.split("/")[0].equals(health.split("/")[1]), "creatures have 40%% more health for two hunters (%s)", health);
      // the two stand on either side of one, and it and those near it wake
      go(() -> {
         TARGETS.clear();
         STRUCK.clear();
         Mob mob = mobs(player("host")).stream().max(java.util.Comparator.comparingLong(m -> mobs(player("host")).stream().filter(o -> o.distanceToSqr(m) < 400).count())).orElseThrow();
         for (Mob other : mobs(player("host"))) {
            if (other instanceof FloorMob floor && other.distanceToSqr(mob) < 400) {
               floor.rouse();
            }
         }
         for (String who : List.of("host", "guest")) {
            double side = who.equals("host") ? -3 : 3;
            BlockPos at = BlockPos.containing(mob.getX() + side, mob.getY(), mob.getZ());
            boolean open = mob.level().getBlockState(at).getCollisionShape(mob.level(), at).isEmpty() && mob.level().getBlockState(at.above()).getCollisionShape(mob.level(), at.above()).isEmpty();
            player(who).teleportTo(player(who).serverLevel(), mob.getX() + (open ? side : 0), mob.getY(), mob.getZ(), Set.of(), who.equals("host") ? -90 : 90, 5);
         }
         watching = true;
      });
      sleep(12);
      shot("3-creatures");
      sleep(33);
      watching = false;
      String turned = on(() -> TARGETS.values().stream().filter(s -> s.size() > 1).count() + "/" + TARGETS.size());
      check(!turned.startsWith("0/"), "creatures turn from one hunter to the other (%s of those that attacked did, in 45 s)", turned);
      String hits = on(() -> STRUCK.getOrDefault(player("host").getUUID(), 0) + " and " + STRUCK.getOrDefault(player("guest").getUUID(), 0));
      check(on(() -> STRUCK.size()) == 2, "both are struck (%s blows)", hits);
      // one kill, by the leader alone
      long[] xp = on(() -> {
         ServerPlayer host = player("host"), guest = player("guest");
         Sys.setLevel(host, 60);
         Sys.setLevel(guest, 60);
         List<Mob> mobs = mobs(host);
         LOG.info("[party trial] {} creatures left for the kill", mobs.size());
         Mob mob = mobs.getFirst();
         for (int i = 0; i < 20 && mob.isAlive(); i++) {
            mob.invulnerableTime = 0;
            mob.hurt(host.damageSources().playerAttack(host), 1.0E6F);
         }
         return new long[] {Sys.data(host).xp, Sys.data(guest).xp, Sys.data(host).level, Sys.data(guest).level, mob.isAlive() ? 1 : 0};
      });
      check(xp[4] == 0 && xp[2] == xp[3] && xp[0] == xp[1] && xp[0] > 0, "the leader's kill pays both the same (%d and %d XP)", xp[0], xp[1]);
   }

   private static void deeper() {
      if (floor("host") != 1) {
         home(true);
         ask(1, null);
         tell("guest", "yes");
         arrived(1, 40);
      }
      win(1);
      check(until(10, () -> is("host", "prompt", Party.PROMPT_FLOOR)), "the floor is won: the leader is asked whether to go on");
      check(until(5, () -> is("guest", "prompt", Party.PROMPT_WAIT) && is("guest", "who", "Rowan")), "the member's screen says whom it waits for");
      shot("4-floor-won");
      tell("host", "yes");
      check(until(5, () -> is("guest", "prompt", Party.PROMPT_READY)), "the leader's yes asks the member whether they are ready");
      sleep(1);
      check(floor("host") == 1 && floor("guest") == 1, "nobody goes before the member's yes");
      tell("guest", "yes");
      check(until(8, () -> is("host", "rider", true) && is("guest", "rider", true)), "both ride on in the car");
      arrived(2, 40);
      shot("4-floor-2");
      // on floor 1 again the leader goes up early; the member wins the floor and asks for the next one
      home(true);
      ask(1, null);
      tell("guest", "yes");
      arrived(1, 40);
      go(() -> Floors.withdraw(player("host")));
      sleep(2);
      win(1);
      check(until(10, () -> is("guest", "prompt", Party.PROMPT_FLOOR)), "with the leader gone up, the member on the floor is asked");
      tell("guest", "yes");
      check(until(5, () -> is("host", "prompt", Party.PROMPT_APPROVE) && is("host", "purpose", Party.FLOOR)), "their yes goes to the leader as a request");
      sleep(2);
      check(floor("guest") == 1 && floor("host") == 0, "nobody goes before the leader's yes");
      shot("4-floor-approve");
      tell("host", "yes");
      arrived(2, 60);
      // and back up together
      go(() -> {
         ServerPlayer host = player("host");
         HallProp car = HallProp.near(host.serverLevel(), HallProp.CAR, host.blockPosition(), 8.0);
         Ride.up(host, car);
      });
      check(until(15, () -> floor("host") == 0 && floor("guest") == 0), "the leader works the floor's dial: both come back up");
      check(until(10, () -> is("host", "dim", "overworld") && is("guest", "dim", "overworld")), "both screens are back in the hall");
   }

   private static void troubles() {
      // somebody far away says yes
      home(true);
      put("guest", 260, -60, 40);
      sleep(2);
      ask(1, null);
      tell("guest", "yes");
      arrived(1, 40);
      // somebody dies while the gate shuts
      home(true);
      ask(1, null);
      tell("guest", "yes");
      sleep(1);
      kept = false;
      go(() -> player("guest").hurt(player("guest").damageSources().genericKill(), 1.0E9F));
      check(until(5, () -> is("guest", "screen", "DeathScreen")), "a member dies before the car leaves");
      check(until(40, () -> floor("host") == 1), "the car goes with the leader");
      check(floor("guest") == 0, "the dead one is not taken along");
      check(heard("host", "spire.solo_leveling.party.left", "Tamsin"), "the leader reads who was left behind");
      shot("5-left-behind");
      kept = true;
      tell("guest", "respawn");
      check(until(8, () -> on(() -> player("guest").isAlive()) && is("guest", "screen", "")), "they stand up again");
      // somebody leaves the game while the party is asked
      home(true);
      ask(1, null);
      tell("guest", "leave");
      check(until(10, () -> on(() -> player("guest")) == null), "a member's game goes off during the ready check");
      check(until(5, () -> is("host", "checking", false)), "nobody waits for them");
      check(until(40, () -> floor("host") == 1), "the leader goes down");
      check(until(10, () -> is("host", "size", 2) && is("host", "online", 1)), "the leader's screen shows them as away");
      shot("5-away");
      tell("guest", "join");
      check(until(40, () -> is("guest", "in", true) && on(() -> player("guest")) != null && is("guest", "size", 2) && is("host", "online", 2)), "back in the game they are still in the party");
      sleep(2);
      // the leader leaves the party while it is asked
      home(true);
      ask(1, null);
      tell("host", "act " + Actions.PARTY_LEAVE + " 0 0");
      check(until(5, () -> is("host", "party", 0) && is("guest", "size", 1) && is("guest", "leader", "Tamsin")), "the leader leaves during the ready check: the member leads what is left");
      sleep(2);
      LOG.info("[party trial] after the leader left, the member's screen: prompt {}, checking {}", see("guest", "prompt"), see("guest", "checking"));
      shot("5-leader-left");
      check(is("guest", "prompt", 0), "the member is not asked any more to go with someone who has left");
      sleep(8);
      check(floor("host") == 0 && floor("guest") == 0 && on(Ride::free), "nobody is taken anywhere, and the lift is free");
      check(is("host", "screen", "") || is("host", "screen", "SpireScreen"), "the leader's screen is not stuck");
      // the leader's game goes off while the party is asked: the member leads. The host's own game holds the world, so the member's leads here
      home(true);
      go(() -> {
         Party.Group group = Party.of(player("host"));
         group.leader = player("guest").getUUID();
         Party.push(group);
         Floors.showMenu(player("guest"));
      });
      check(until(8, () -> is("guest", "screen", "SpireScreen") && is("host", "screen", "SpireScreen")), "with the other leading, both see the menu");
      tell("guest", "press " + ENTER);
      check(until(5, () -> is("host", "prompt", Party.PROMPT_READY)), "the other one is asked");
      tell("guest", "leave");
      check(until(10, () -> on(() -> player("guest")) == null), "the leader's game goes off during the ready check");
      check(until(8, () -> is("host", "leader", "Rowan")), "the one who stays leads");
      check(until(5, () -> is("host", "prompt", 0)), "and is not asked any more to go with someone who has gone");
      sleep(8);
      check(floor("host") == 0 && on(Ride::free), "nobody is taken anywhere, and the lift is free");
      shot("5-leader-gone");
      tell("guest", "join");
      check(until(40, () -> is("guest", "in", true) && on(() -> player("guest")) != null), "they come back into the game");
      sleep(2);
   }

   private static void boss() {
      home(true);
      go(() -> Floors.setCleared(server, 9));
      ask(10, "6-boss");
      tell("guest", "yes");
      arrived(10, 90);
      check(until(60, () -> on(() -> mobs(player("host")).stream().anyMatch(m -> CitadelSpoils.boss(m) || m instanceof DeepBoss))), "the boss of floor 10 stands");
      sleep(3);
      String more = on(() -> {
         StringBuilder out = new StringBuilder();
         for (Mob mob : mobs(player("host"))) {
            if (CitadelSpoils.boss(mob) || mob instanceof DeepBoss) {
               AttributeModifier plus = mob.getAttribute(Attributes.MAX_HEALTH).getModifier(ResourceLocation.fromNamespaceAndPath(SoloLeveling.MODID, "company"));
               out.append(mob.getType().toShortString()).append(' ').append(plus == null ? 0 : plus.amount()).append(' ');
            }
         }
         return out.toString();
      });
      check(more.contains(" 0.6 "), "the boss has 60%% more health for two hunters (%s)", more);
      go(() -> {
         TARGETS.clear();
         STRUCK.clear();
         Mob mob = mobs(player("host")).stream().filter(m -> CitadelSpoils.boss(m) || m instanceof DeepBoss).findFirst().orElseThrow();
         for (String who : List.of("host", "guest")) {
            player(who).teleportTo(player(who).serverLevel(), mob.getX() + (who.equals("host") ? -5 : 5), mob.getY() + 0.5, mob.getZ(), Set.of(), who.equals("host") ? -90 : 90, 0);
         }
         watching = true;
      });
      sleep(15);
      shot("6-boss-fight");
      sleep(60);
      watching = false;
      String turned = on(() -> TARGETS.values().stream().filter(s -> s.size() > 1).count() + "/" + TARGETS.size());
      check(!turned.startsWith("0/"), "the boss turns from one hunter to the other (%s, in 75 s)", turned);
      check(on(() -> STRUCK.size()) == 2, "both are struck (%s)", on(() -> STRUCK.values().toString()));
   }

   private static void raids() {
      home(true);
      Raids.Info info = new Raids.Info("cataclysm:burning_arena", Rank.A.ordinal(), 2, 0, true);
      go(() -> {
         Raids.offer(player("host"), info);
         Raids.offer(player("guest"), info);
      });
      check(until(5, () -> is("host", "raid", Raids.ENTRANCE) && is("guest", "raid", Raids.ENTRANCE)), "both stand at a raid's entrance");
      sleep(1);
      shot("7-raid-entrance");
      tell("guest", "act " + Actions.RAID_ENTER + " 0 0");
      check(until(5, () -> is("host", "prompt", Party.PROMPT_APPROVE) && is("host", "purpose", Party.RAID)), "a member's Enter goes to the leader as a request");
      sleep(2);
      check(is("host", "raid", Raids.ENTRANCE) && is("guest", "raid", Raids.ENTRANCE), "nobody is in before the leader's yes");
      shot("7-raid-approve");
      tell("host", "no");
      sleep(2);
      check(is("host", "raid", Raids.ENTRANCE) && is("guest", "raid", Raids.ENTRANCE), "after the leader's no nobody is in");
      tell("guest", "act " + Actions.RAID_ENTER + " 0 0");
      check(until(5, () -> is("host", "prompt", Party.PROMPT_APPROVE)), "asked again, the leader sees it again");
      tell("host", "yes");
      check(until(5, () -> is("host", "raid", Raids.INSIDE) && is("guest", "raid", Raids.INSIDE)), "the leader's yes takes both in");
      sleep(1);
      shot("7-raid-inside");
      home(true);
      go(() -> {
         Raids.offer(player("host"), info);
         Raids.offer(player("guest"), info);
      });
      sleep(1);
      tell("host", "act " + Actions.RAID_ENTER + " 0 0");
      check(until(5, () -> is("guest", "prompt", Party.PROMPT_READY) && is("guest", "purpose", Party.RAID)), "the leader's Enter asks the member whether they are ready");
      check(is("host", "raid", Raids.ENTRANCE), "nobody is in before the member's yes");
      shot("7-raid-ready");
      tell("guest", "yes");
      check(until(5, () -> is("host", "raid", Raids.INSIDE) && is("guest", "raid", Raids.INSIDE)), "ready: both are in");
   }

   /** The bar over whoever is looked at: a party member's own level and rank, nothing for a stranger. For the eye, in pictures. */
   private static void names() {
      home(true);
      go(() -> {
         Sys.setLevel(player("host"), 45);
         Sys.setLevel(player("guest"), 85);
         player("host").teleportTo(server.overworld(), 0.5, 101, 2.0, Set.of(), 180.0F, 5.0F);
         player("guest").teleportTo(server.overworld(), 0.5, 101, -0.6, Set.of(), 0.0F, 5.0F);
      });
      sleep(3);
      LOG.info("[party trial] Rowan is level 45, rank {}; Tamsin level 85, rank {}", on(() -> Sys.rank(Sys.data(player("host"))).name()), on(() -> Sys.rank(Sys.data(player("guest"))).name()));
      shot("9-name-party");
      go(() -> Party.leave(player("guest")));
      sleep(2);
      check(is("guest", "party", 0), "out of the party they are strangers");
      shot("9-name-stranger");
      go(() -> {
         Sys.setLevel(player("host"), 60);
         Sys.setLevel(player("guest"), 60);
      });
   }

   private static void closeGates() {
      go(() -> {
         for (Object run : List.copyOf((List<?>)field(SealedGates.class, "RUNS"))) {
            call(SealedGates.class, "end", run, true);
         }
         call(SealedGates.class, "unpublish", player("host"));
         call(SealedGates.class, "unpublish", player("guest"));
      });
   }

   private static void gates() {
      for (boolean leader : new boolean[] {false, true}) {
         home(true);
         String first = leader ? "host" : "guest", other = leader ? "guest" : "host";
         put(first, leader ? 400 : 200, -60, 12);
         put(other, leader ? 406 : 206, -60, 12);
         sleep(3);
         SealedGates.Site site = on(() -> SealedGates.placeAt(server.overworld(), new BlockPos(leader ? 400 : 200, -60, 0), Rank.D,
            new GateRoll.Roll(GateRoll.Environment.BARROW, GateRoll.Clear.PURGE, GateRoll.Twist.DOUBLE_ELITES, false)));
         put(first, site.x + 1.0, site.y, site.z + 0.5);
         check(until(8, () -> is(first, "prompt", SealedGates.PROMPT_GATE)), "%s steps into a gate's ring: the System shows the gate and asks", first);
         sleep(1);
         shot("8-gate-" + first + "-asks");
         tell(first, "yes");
         if (leader) {
            check(until(5, () -> is(other, "prompt", Party.PROMPT_READY) && is(other, "purpose", Party.GATE)), "the leader's yes asks the member whether they are ready");
            sleep(2);
            check(on(() -> !SealedGates.inside(player("host")) && !SealedGates.inside(player("guest"))), "nobody is in before the member's answer");
         } else {
            check(until(5, () -> is(other, "prompt", Party.PROMPT_APPROVE) && is(other, "purpose", Party.GATE)), "the member's yes goes to the leader as a request");
            sleep(2);
            check(on(() -> !SealedGates.inside(player("host")) && !SealedGates.inside(player("guest")) && !site.busy), "the gate stays shut until the leader answers");
         }
         shot("8-gate-" + first + "-party");
         tell(other, "yes");
         check(until(60, () -> on(() -> SealedGates.inside(player("host")) && SealedGates.inside(player("guest")))), "both are taken into the gate");
         check(until(15, () -> see("host", "dim").equals(see("guest", "dim")) && !is("host", "dim", "overworld") && is("host", "sees", 2) && is("guest", "sees", 2)), "both screens show it, and each other");
         sleep(3);
         shot("8-gate-" + first + "-inside");
         closeGates();
         sleep(1);
      }
      home(true);
   }

   // ---------------------------------------------------------------- the run

   private static void part(String name, Runnable what) {
      if (!ONLY.isEmpty() && !List.of(ONLY.split(",")).contains(name)) {
         return;
      }
      LOG.info("[party trial] ---- {}", name);
      try {
         what.run();
      } catch (Throwable e) {
         check(false, "%s broke off: %s", name, e);
         LOG.error("[party trial] broke off", e);
         watching = false;
         kept = true;
      }
   }

   private static void run() {
      try {
         go(() -> {
            GameRules rules = server.getGameRules();
            rules.getRule(GameRules.RULE_DOMOBSPAWNING).set(false, server);
            rules.getRule(GameRules.RULE_DAYLIGHT).set(false, server);
            server.overworld().setDayTime(6000);
            Spire.test(server.overworld());
            server.overworld().setDefaultSpawnPos(new BlockPos(1, 101, 2), 180.0F);
            // only this computer can come in, and nobody's account is asked for
            server.setUsesAuthentication(false);
            try {
               server.getConnection().startTcpServerListener(InetAddress.getLoopbackAddress(), PORT);
            } catch (java.io.IOException e) {
               throw new RuntimeException(e);
            }
         });
         Files.writeString(BUS.resolve("open"), "yes");
         boolean here = until(400, () -> server.getPlayerList().getPlayers().size() == 2 && is("host", "in", true) && is("guest", "in", true));
         check(here, "two games are connected");
         if (here) {
            go(() -> {
               for (String who : List.of("host", "guest")) {
                  Sys.setLevel(player(who), 60);
               }
            });
            sleep(6);
            part("join", PartyTrial::joining);
            part("lift", PartyTrial::lift);
            part("creatures", PartyTrial::creatures);
            part("deeper", PartyTrial::deeper);
            part("troubles", PartyTrial::troubles);
            part("raids", PartyTrial::raids);
            part("gates", PartyTrial::gates);
            part("names", PartyTrial::names);
            part("boss", PartyTrial::boss);
         }
      } catch (Throwable e) {
         check(false, "the trial broke off: %s", e);
         LOG.error("[party trial] broke off", e);
      }
      LOG.info("[party trial] RESULT {}: {} passed, {} went wrong", failed == 0 ? "PASSED" : "NOT PASSED", passed, failed);
      sleep(2);
      tell("guest", "quit");
      sleep(3);
      tell("host", "quit");
   }
}
