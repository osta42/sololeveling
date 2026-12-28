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
   /** Hollow Crown is there too and the world is its own: only the part "lord" goes there. */
   public static final boolean CROWN = Boolean.getBoolean("sololeveling.partytrial.crown");
   private static final int ENTER = 257, RIGHT = 262, LEFT = 263;
   private static MinecraftServer server;
   private static Thread director;
   private static int passed, failed;
   /** The world of the run before, opened again. */
   public static final boolean AGAIN = ONLY.equals("again");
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

   // ---------------------------------------------------------------- the story (docs/story/BUILT.md); with the quest book: -PwithQuests

   private static void as(String who, String command) {
      go(() -> server.getCommands().performPrefixedCommand(player(who).createCommandSourceStack().withPermission(4), command));
   }

   private static boolean done(String who, String page) {
      return List.of(see(who, "quests").split(" ")).contains(page);
   }

   /** How much the hunter got for a page: its reward clicked in their own game. */
   private static long pay(String who, String page) {
      long before = on(() -> Sys.data(player(who)).xp);
      tell(who, "claim " + page);
      until(4, () -> on(() -> Sys.data(player(who)).xp) != before);
      return on(() -> Sys.data(player(who)).xp) - before;
   }

   private static void story() {
      home(true);
      Lore.Question question = Lore.QUESTIONS.stream().filter(Lore.Question::live).findFirst().orElseThrow();
      Lore.Piece piece = question.pieces().getFirst(), shown = Lore.PIECES.values().stream().filter(p -> p.shareable() && p != piece && !question.pieces().contains(p)).findFirst().orElseThrow();
      go(() -> {
         for (String who : List.of("host", "guest")) {
            Lore.by(player(who), "forget", "all");
         }
      });
      // both read the same piece, one after the other
      go(() -> Lore.open(player("host"), piece));
      check(until(5, () -> is("host", "page", piece.id())) && is("guest", "page", ""), "one reads a piece: it opens on that screen only");
      check(on(() -> Lore.read(Sys.data(player("host")), piece) && !Lore.has(Sys.data(player("guest")), piece)), "and only that hunter has it in the Records");
      boolean book = !is("host", "quests", "none");
      if (book) {
         check(until(15, () -> done("host", "re_first")) && !done("guest", "re_first"), "two hunters without a team: the page about reading is done for the reader alone");
      }
      go(() -> Lore.open(player("guest"), piece));
      check(until(5, () -> is("guest", "page", piece.id())), "the other reads the same piece");
      check(on(() -> Lore.read(Sys.data(player("host")), piece) && Lore.read(Sys.data(player("guest")), piece)), "now both have it");
      tell("host", "close");
      tell("guest", "close");

      // a page held up
      go(() -> Lore.open(player("host"), shown));
      until(5, () -> is("host", "page", shown.id()));
      tell("host", "act " + Actions.LORE_SHOW + " " + shown.number() + " 0");
      check(until(4, () -> is("guest", "held", "Rowan " + shown.id())) && is("host", "held", ""), "a page held up shows on the other's screen, not on the own");
      sleep(0.6);
      shot("20-held-up");
      check(on(() -> !Lore.has(Sys.data(player("guest")), shown)), "who only saw the line has not read it");
      tell("guest", "look");
      check(until(4, () -> is("guest", "page", shown.id())) && on(() -> Lore.read(Sys.data(player("guest")), shown)), "a look, and the page is open and in the Records");
      tell("guest", "close");
      tell("host", "close");
      go(() -> {
         Party.leave(player("guest"));
         Lore.by(player("guest"), "forget", shown.id());
      });
      sleep(12);
      tell("host", "act " + Actions.LORE_SHOW + " " + shown.number() + " 0");
      sleep(2);
      check(is("guest", "held", ""), "out of the party nobody sees a page held up, standing beside or not");

      // a question
      home(true);
      go(() -> question.pieces().forEach(p -> Lore.by(player("host"), "read", p.id())));
      sleep(1);
      for (String who : List.of("host", "guest")) {
         tell(who, "act " + Actions.LORE_ENVELOPE + " " + question.n() + " 0");
      }
      check(until(4, () -> is("host", "letters", 100 + question.n())), "who has read every piece of a question opens its envelope");
      sleep(1);
      check(is("guest", "letters", "") && on(() -> !Lore.opened(Sys.data(player("guest")), question.n())), "the other's stays shut, asked for or not: the answer never reaches that game");
      for (String who : List.of("host", "guest")) {
         tell(who, "records");
      }
      sleep(1);
      shot("20-records");
      tell("host", "close");
      tell("guest", "close");
      if (!book) {
         LOG.info("[party trial] note: without the quest book (-PwithQuests) its pages were not tried");
         return;
      }

      // one FTB team
      check(until(15, () -> done("guest", "re_first")), "the other's own book has the page about reading too");
      as("host", "ftbteams party create Trial");
      sleep(1);
      as("host", "ftbteams party invite Tamsin");
      sleep(1);
      as("guest", "ftbteams party join " + on(() -> team("host")));
      check(until(8, () -> on(() -> team("host").equals(team("guest")))), "both are in one FTB team");
      sleep(2);
      go(() -> Sys.setLevel(player("guest"), 40));
      check(on(() -> Milestones.award(player("host"), "gates_10")), "one of the team does a deed whose page follows another one");
      sleep(4);
      check(!done("host", "ga_gates10") && !done("guest", "ga_gates10"), "its page waits for the page before it");
      check(on(() -> Milestones.award(player("guest"), "gate_cleared")), "the other does the one before");
      check(until(10, () -> done("host", "ga_gates10") && done("guest", "ga_gates10") && done("host", "ga_gate") && done("guest", "ga_gate")), "both pages are done in both books: a team is as far as its members together");
      for (String who : List.of("host", "guest")) {
         long due = on(() -> Sys.rewardBasis(Sys.data(player(who)).level) * 25 / 100), other = on(() -> Sys.data(player(who.equals("host") ? "guest" : "host")).xp);
         long got = pay(who, "ga_gates10");
         check(got == due, "%s takes the page's reward: %s of %s, by the own level", who, got, due);
         check(on(() -> Sys.data(player(who.equals("host") ? "guest" : "host")).xp) == other, "and nobody else is paid by it");
         check(pay(who, "ga_gates10") == 0, "a second click pays nothing");
      }
      check(is("guest", "letters", "") && on(() -> !Lore.solved(Sys.data(player("guest")), question)), "in one team the envelope still stays shut for who has not read");
      as("guest", "ftbteams party leave");
   }

   // ---------------------------------------------------------------- a Lord of the ash, on its own ground, won by both

   private static boolean has(String who, String milestone) {
      return on(() -> {
         ServerPlayer p = player(who);
         var is = server.getAdvancements().get(ResourceLocation.fromNamespaceAndPath(SoloLeveling.MODID, "milestone/" + milestone));
         return is != null && p.getAdvancements().getOrStartProgress(is).isDone();
      });
   }

   private static void ground(String who, BlockPos middle, int dx, int dz) {
      int[] y = {0};
      go(() -> {
         ServerLevel level = server.overworld();
         level.getChunk(middle.getX() + dx >> 4, middle.getZ() + dz >> 4);
         y[0] = level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, middle.getX() + dx, middle.getZ() + dz);
      });
      put(who, middle.getX() + dx + 0.5, y[0], middle.getZ() + dz + 0.5);
   }

   private static AshLord standing(BlockPos middle) {
      return on(() -> server.overworld().getEntitiesOfClass(AshLord.class, new net.minecraft.world.phys.AABB(middle).inflate(90.0)).stream().filter(l -> l.isAlive()).findFirst().orElse(null));
   }

   /** The fourth question asks for one piece more than in the build before: who had finished it keeps page and envelope, who had not needs the new piece. */
   private static void fourth() {
      Lore.Question four = Lore.question(4);
      Lore.Piece last = Lore.PIECES.get("v24");
      boolean book = !is("host", "quests", "none");
      for (String who : List.of("host", "guest")) {
         go(() -> four.pieces().stream().filter(p -> p != last).forEach(p -> Lore.by(player(who), "read", p.id())));
      }
      sleep(12); // two rounds of the milestones
      check(!has("host", "lore_q4") && !has("guest", "lore_q4"), "the three old pieces are not enough any more");
      go(() -> Milestones.award(player("host"), "lore_q4")); // what a save of the build before brings along
      check(until(15, () -> Lore.solved(Sys.data(player("host")), four)), "host had finished it: it stays solved");
      check(!book || until(15, () -> done("host", "qu_4")), "host: its page is done (%s)", see("host", "quests"));
      go(() -> { Lore.envelope(player("host"), 4); Lore.envelope(player("guest"), 4); });
      check(on(() -> Lore.opened(Sys.data(player("host")), 4) && !Lore.read(Sys.data(player("host")), last)), "host: the envelope opens without the new piece");
      check(on(() -> !Lore.opened(Sys.data(player("guest")), 4) && !Lore.solved(Sys.data(player("guest")), four)) && !has("guest", "lore_q4") && !done("guest", "qu_4"), "guest had not: envelope and page stay shut");
      go(() -> Lore.by(player("guest"), "read", "v24"));
      check(until(15, () -> has("guest", "lore_q4")) && (!book || until(15, () -> done("guest", "qu_4"))), "guest reads the new piece: the page is done (%s)", see("guest", "quests"));
      go(() -> Lore.envelope(player("guest"), 4));
      check(on(() -> Lore.opened(Sys.data(player("guest")), 4)), "and the envelope opens");
   }

   /** Both ride to the last floor and win it; its page comes to each a minute later, to one of them at the next login. */
   private static void last() {
      home(true);
      Lore.Piece page = Lore.PIECES.get("z1");
      go(() -> Floors.setCleared(server, 19));
      ask(20, null);
      tell("guest", "yes");
      arrived(20, 60);
      win(20);
      long won = System.currentTimeMillis();
      check(on(() -> !Lore.has(Sys.data(player("host")), page) && !Lore.has(Sys.data(player("guest")), page)), "the last floor is won and nobody has a page yet");
      sleep(8);
      tell("guest", "leave");
      check(until(20, () -> on(() -> server.getPlayerList().getPlayers().size() == 1)), "one of them goes home early");
      check(until(75, () -> on(() -> Lore.has(Sys.data(player("host")), page))), "the other has it after a while");
      long came = (System.currentTimeMillis() - won) / 1000;
      check(came > 50 && came < 75, "a minute after the win (%d s)", came);
      tell("guest", "join");
      check(until(60, () -> on(() -> server.getPlayerList().getPlayers().size() == 2) && is("guest", "in", true)), "the first one comes back");
      check(until(20, () -> on(() -> Lore.has(Sys.data(player("guest")), page))), "and has theirs at the login");
      for (String who : List.of("host", "guest")) {
         if (!see(who, "screen").isEmpty()) {
            tell(who, "close");
         }
         check(on(() -> player(who).getInventory().items.stream().filter(i -> Lore.of(i) == page).count()) == 1, "%s: one in the bag", who);
         go(() -> Lore.open(player(who), page));
         check(until(8, () -> is(who, "page", "z1")) && see(who, "text").contains("Visitors: two."), "%s: it opens, and counts them both", who);
         tell(who, "close");
      }
      sleep(5);
      check(on(() -> List.of("host", "guest").stream().allMatch(w -> player(w).getInventory().items.stream().filter(i -> Lore.of(i) == page).count() == 1)), "nobody gets a second one");
   }

   // ---------------------------------------------------------------- the way home from floor 20

   private static final BlockPos ISLE = new BlockPos(0, 0, 13);

   private static BlockPos isle() {
      return Halls.middle(player("host").serverLevel(), Halls.VOID);
   }

   /** The numbers of a floor that is open, by name: until, slot, state. */
   private static java.lang.reflect.Field of(String name) throws ReflectiveOperationException {
      var f = ((Map<?, ?>)field(Floors.class, "INSTANCES")).get(20).getClass().getDeclaredField(name);
      f.setAccessible(true);
      return f;
   }

   private static long left() {
      return on(() -> {
         try {
            return of("until").getLong(((Map<?, ?>)field(Floors.class, "INSTANCES")).get(20)) - Pocket.level(server).getGameTime();
         } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
         }
      });
   }

   /** Down to floor 20, through the cathedral onto the island, its edge worn away, and he falls: the car comes down. */
   private static void island(String round) {
      home(true);
      go(() -> Floors.setCleared(server, 19));
      ask(20, null);
      tell("guest", "yes");
      arrived(20, 60);
      check(on(() -> Ride.sent() == null && HallProp.near(player("host").serverLevel(), HallProp.CAR, isle().offset(ISLE), 40.0) == null), "%s: no car stands at the island before the fight", round);
      go(() -> DeepTrial.pose(player("host"), Halls.CATHEDRAL, 0, 0, -20, 0.0F, FirstPatient.KNIGHT, FirstPatient.TEAR));
      check(until(20, () -> on(() -> player("host").distanceToSqr(isle().getCenter()) < 900 && player("guest").distanceToSqr(isle().getCenter()) < 900)), "%s: both are taken to the island", round);
      sleep(8);
      go(() -> DeepTrial.thin(player("host")));
      sleep(28);
      check(on(() -> player("host").serverLevel().getBlockState(isle().offset(21, -1, 0)).isAir()), "%s: the island's edge has worn away", round);
      go(() -> DeepTrial.fell(player("host")));
      check(until(8, () -> won(20)), "%s: he has fallen", round);
      check(until(5, () -> on(() -> Ride.sent() != null && Ride.sent().state() == HallProp.LOWERING)), "%s: the car hangs in the air", round);
      sleep(3.5);
      if (round.equals("alone")) {
         shot("40-home-coming");
      }
      check(until(10, () -> on(() -> Ride.sent().state() == HallProp.LOWERED)), "%s: it stands", round);
      check(heard("host", "spire.solo_leveling.lowered") && heard("guest", "spire.solo_leveling.lowered"), "%s: both are told", round);
      String gap = on(() -> {
         for (int x = -3; x <= 3; x++) {
            for (int z = -3; z <= 3; z++) {
               BlockPos at = isle().offset(ISLE).offset(x, 0, z);
               if (x * x + z * z < 12 && (player("host").serverLevel().getBlockState(at.below()).isAir() || !player("host").serverLevel().getBlockState(at).isAir())) {
                  return at.toShortString();
               }
            }
         }
         return "";
      });
      check(gap.isEmpty(), "%s: firm ground under all of it and nothing in it %s", round, gap);
   }

   private static void dial(String who) {
      tell(who, "dial");
   }

   private static void intoCar(String who, double x) {
      as(who, "tp @s " + (isle().getX() + 0.5 + x) + " " + isle().getY() + " " + (isle().getZ() + 12.6) + " 0 10");
      sleep(1);
   }

   private static boolean whole(String who) {
      return on(() -> {
         ServerPlayer p = player(who);
         return p.isAlive() && p.getHealth() == p.getMaxHealth() && p.gameMode.getGameModeForPlayer() == GameType.SURVIVAL && p.onGround() && p.level() == server.overworld()
            && Math.hypot(p.getX(), p.getZ()) < 16;
      });
   }

   private static void back(String who, double seconds, String round) {
      check(until(seconds, () -> floor(who) == 0), "%s: %s comes back up", round, who);
      check(until(10, () -> is(who, "dim", "overworld")), "%s: %s sees the basement", round, who);
      sleep(1);
      check(whole(who), "%s: %s stands there whole (%s)", round, who, on(() -> player(who).position() + " " + player(who).getHealth()));
   }

   private static void wayHome() {
      island("alone");
      long left = left();
      check(left > 11000 && left <= 12020, "the ten minutes stay (%d ticks left)", left);
      // the edge is still no death
      as("guest", "tp @s " + (isle().getX() + 26) + " " + isle().getY() + " " + isle().getZ());
      sleep(1);
      check(until(15, () -> on(() -> player("guest").distanceToSqr(isle().getCenter()) < 400 && player("guest").isAlive() && player("guest").getY() >= isle().getY() - 0.1)), "whoever falls off is put back");
      shot("41-home-standing");
      intoCar("host", -1);
      intoCar("guest", 1);
      shot("42-home-inside");
      dial("guest");
      sleep(2);
      shot("43-home-riding");
      back("guest", 12, "alone");
      check(floor("host") == 20 && on(() -> !Ride.travelling(player("host"))), "alone: the leader is not taken along");
      check(heard("guest", "spire.solo_leveling.chest.brought"), "alone: the chest's loot came along");
      check(on(() -> Ride.sent() != null && !Ride.sent().isRemoved()), "alone: the car stays for the other");
      dial("host");
      back("host", 12, "alone");
      check(on(() -> Ride.sent() == null), "alone: with nobody left the car is gone");

      island("together");
      intoCar("host", -1);
      intoCar("guest", 1);
      dial("host");
      back("host", 12, "together");
      back("guest", 2, "together");
      int[] ticks = on(() -> new int[] {CAME.get(player("host").getUUID())[1], CAME.get(player("guest").getUUID())[1]});
      check(ticks[0] == ticks[1], "together: in the same moment (%d, %d)", ticks[0], ticks[1]);

      island("by the clock");
      sleep(3);
      check(floor("host") == 20 && floor("guest") == 20, "by the clock: nobody is moved who does not ask");
      go(() -> {
         try {
            of("until").setLong(((Map<?, ?>)field(Floors.class, "INSTANCES")).get(20), Pocket.level(server).getGameTime() + 60L);
         } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
         }
      });
      back("host", 10, "by the clock");
      back("guest", 3, "by the clock");
      check(on(() -> Ride.sent() == null), "by the clock: the car is gone");

      // the next fight
      home(true);
      ask(20, null);
      tell("guest", "yes");
      arrived(20, 60);
      check(on(() -> Ride.sent() == null && HallProp.near(player("host").serverLevel(), HallProp.CAR, isle().offset(ISLE), 40.0) == null), "again: no car at the island");
      check(on(() -> !Floors.mobs(player("host")).isEmpty()), "again: he lies there");
      home(true);
   }

   private static String word() {
      try (var in = Lore.class.getResourceAsStream("/assets/solo_leveling_lore/lang/en_us.json")) {
         return java.util.Arrays.stream(new String(in.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8).split("\\P{L}+")).filter(LoreEnd::right).findFirst().orElseThrow();
      } catch (java.io.IOException e) {
         throw new RuntimeException(e);
      }
   }

   private static void hand(String who, String name) {
      go(() -> {
         var stack = new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.GRAVEL, 3); // a block without an advancement of its own
         stack.set(net.minecraft.core.component.DataComponents.CUSTOM_NAME, Component.literal(name));
         player(who).getInventory().setItem(4, stack);
      });
      tell(who, "hold 4");
      sleep(1);
   }

   private static BlockPos quarry() {
      BlockPos middle = on(() -> Explored.where(LoreEnd.SITE));
      for (String who : List.of("host", "guest")) {
         go(() -> server.overworld().getChunk(middle.getX() + 20 >> 4, middle.getZ() >> 4));
         as(who, "tp @s " + (middle.getX() + 20.5) + " 59.1 " + (middle.getZ() + (who.equals("host") ? -0.2 : 1.2)) + " -90 -15");
      }
      until(60, () -> is("host", "sees", 2) && is("guest", "sees", 2));
      sleep(4);
      return middle;
   }

   /** The king's stone: one names it, the other sees a flower and nothing else, and can still do it. Never prints the name. */
   private static void stone() {
      boolean book = !is("host", "quests", "none");
      // every page before it done, so that the riddle's own can be
      go(() -> {
         for (String who : List.of("host", "guest")) {
            Milestones.ALL.stream().map(Milestones.Milestone::id).filter(m -> !m.equals("king_named") && !m.equals("veda_after") && !m.startsWith("lore_q")).forEach(m -> Milestones.award(player(who), m));
         }
      });
      BlockPos middle = quarry(), low = new BlockPos(middle.getX() + 23, 60, middle.getZ() + 1);
      check(on(() -> LoreEnd.stone(server.overworld(), low)), "the stone stands");
      check(until(30, () -> on(() -> LoreKeep.at(server.overworld(), new BlockPos(middle.getX() + 22, 61, middle.getZ())) != null)), "its sign is there");
      shot("30-stone-before");
      String use = "use " + low.getX() + " " + low.getY() + " " + low.getZ();
      sleep(15);
      for (String who : List.of("host", "guest")) {
         tell(who, "close");
         tell(who, "clear");
      }
      hand("host", "Nobody");
      tell("host", use);
      sleep(2);
      check(is("host", "page", "") && !has("host", "king_named") && is("host", "lilies", 0) && is("host", "held.count", 3) && see("host", "chat").isEmpty() && see("guest", "chat").isEmpty(), "a wrong name: nothing to be seen, nothing used up, nothing in the chat");
      hand("host", " " + word().toUpperCase(java.util.Locale.ROOT) + "!");
      tell("host", use);
      check(until(6, () -> is("host", "page", "z3")) && see("host", "text").contains(word().toUpperCase(java.util.Locale.ROOT)) && see("host", "text").contains("Rowan") && !see("host", "text").contains("("), "the right name: the page is on the finder's screen, with name and finder");
      check(is("host", "letters", "100") && see("host", "text").endsWith(Lore.STONE + "*"), "and the porter's line under it");
      sleep(2);
      check(is("guest", "page", "") && is("guest", "letters", "") && is("guest", "held", "") && on(() -> !Lore.has(Sys.data(player("guest")), Lore.PIECES.get("z3"))), "the other's game was sent nothing of it");
      check(is("host", "lilies", 1) && is("guest", "lilies", 1), "both see one flower (%s, %s)", see("host", "lilies"), see("guest", "lilies"));
      check(is("host", "held.count", 3), "what bore the name is not used up");
      check(until(20, () -> has("host", "king_named")) && !has("guest", "king_named"), "it counts for the finder alone");
      if (book) {
         check(until(30, () -> done("host", "lo_seventh")) && !done("guest", "lo_seventh"), "so does the page (%s / %s)", see("host", "quests"), see("guest", "quests"));
      }
      check(!see("host", "chat").toLowerCase(java.util.Locale.ROOT).contains(word()) && !see("guest", "chat").toLowerCase(java.util.Locale.ROOT).contains(word()) && !see("guest", "chat").contains("Rowan"), "no word of it in either chat");
      tell("host", "close");
      sleep(1);
      shot("31-stone-after");
      hand("guest", "  " + word() + " ");
      tell("guest", use);
      check(until(6, () -> is("guest", "page", "z3")) && see("guest", "text").contains("Tamsin") && !see("guest", "text").contains("Rowan") && is("host", "page", ""), "the other can still find it out, and stands on their own page");
      check(until(5, () -> is("host", "lilies", 2) && is("guest", "lilies", 2)), "a second flower");
      tell("guest", "close");
      // somebody who comes to the place for the first time reads its sign, with the gap
      go(() -> Lore.forget(player("guest"), Lore.PIECES.get("v22")));
      tell("guest", "hold 5");
      sleep(1);
      tell("guest", "use " + (middle.getX() + 22) + " 61 " + middle.getZ());
      check(until(6, () -> is("guest", "page", "v22")) && !see("guest", "text").toLowerCase(java.util.Locale.ROOT).contains(word()), "the sign keeps its gap for whoever reads it now");
      tell("guest", "close");
   }

      /** The white flats: the lectern is there only after the king's rest, once nobody was near; each reads the letter for themselves. */
   private static void kneel() {
      BlockPos middle = on(() -> Explored.where("pale-kneel"));
      Lore.Piece piece = Lore.PIECES.get("z2");
      for (String who : List.of("host", "guest")) {
         ground(who, middle, who.equals("host") ? -28 : -31, 24);
      }
      until(60, () -> is("host", "sees", 2) && is("guest", "sees", 2));
      sleep(5);
      shot("32-flats-before");
      check(on(() -> desk() == null && !LoreKeep.Kept.of(server.overworld()).at.containsKey("z2")), "before the king's rest there is nothing to read");
      go(() -> {
         Floors.setCleared(server, 20);
         rest();
      });
      sleep(6);
      check(on(() -> desk() == null), "while hunters look, nothing changes");
      check(!has("host", "veda_after") && !has("guest", "veda_after"), "and nobody has the page for standing there");
      for (String who : List.of("host", "guest")) {
         ground(who, middle, who.equals("host") ? 900 : 903, 300);
      }
      check(until(90, () -> on(() -> desk() != null)), "once they are far away it does");
      for (String who : List.of("host", "guest")) {
         ground(who, middle, who.equals("host") ? -28 : -31, 24);
      }
      check(until(60, () -> on(() -> LoreKeep.at(server.overworld(), desk()) == piece)), "the letter lies on the lectern when they come back");
      sleep(4);
      shot("33-flats-after");
      BlockPos desk = on(PartyTrial::desk);
      for (String who : List.of("host", "guest")) {
         String other = who.equals("host") ? "guest" : "host";
         as(who, "tp @s " + (desk.getX() + 0.5) + " " + desk.getY() + " " + (desk.getZ() + 2.0) + " 180 30");
         sleep(3);
         tell(who, "close");
         boolean before = has(who, "veda_after");
         tell(who, "use " + desk.getX() + " " + desk.getY() + " " + desk.getZ());
         check(until(8, () -> is(who, "page", "z2")) && !see(who, "text").contains("**") && !see(who, "text").contains("---") && !is(other, "page", "z2"), "%s reads it, one half of it, on their own screen", who);
         check(!before && until(20, () -> has(who, "veda_after")) && (who.equals("guest") || !has(other, "veda_after")), "%s: it counts for the reader", who);
         check(is(who, "quests", "none") || until(20, () -> done(who, "st_kneel")), "%s: so does the page (%s)", who, see(who, "quests"));
         tell(who, "close");
         if (who.equals("host")) {
            check(!on(() -> player("host").gameMode.destroyBlock(desk)) && on(() -> LoreKeep.at(server.overworld(), desk) == piece), "host cannot break it");
            go(() -> {
               server.overworld().removeBlockEntity(desk);
               server.overworld().removeBlock(desk, false);
            });
            check(until(8, () -> on(() -> LoreKeep.at(server.overworld(), desk) == piece)), "gone all the same, it stands again for the one who comes later");
         }
      }
   }

   private static BlockPos desk() {
      try {
         return (BlockPos)Class.forName("com.hollowcrown.Explored").getMethod("kneelDesk", ServerLevel.class).invoke(null, server.overworld());
      } catch (ReflectiveOperationException e) {
         throw new RuntimeException(e);
      }
   }

   /** What Hollow Crown notes when the last floor is won. */
   private static void rest() {
      try {
         Class<?> clears = Class.forName("com.hollowcrown.Clears");
         var of = clears.getDeclaredMethod("of", ServerLevel.class);
         of.setAccessible(true);
         Object notes = of.invoke(null, server.overworld());
         var rest = clears.getDeclaredField("rest");
         rest.setAccessible(true);
         rest.setBoolean(notes, true);
         ((net.minecraft.world.level.saveddata.SavedData)notes).setDirty();
      } catch (ReflectiveOperationException e) {
         throw new RuntimeException(e);
      }
   }

   /** The same world after both games were shut: bash tools/party-trial.sh again, after "stone". */
   private static void again() {
      check(on(() -> List.of("host", "guest").stream().allMatch(w -> Lore.read(Sys.data(player(w)), Lore.PIECES.get("z3")))), "after a restart both still have their page");
      check(on(() -> desk() != null && Lore.read(Sys.data(player("guest")), Lore.PIECES.get("z2"))), "the letter is read, its lectern noted");
      check(is("host", "letters", "") && has("host", "king_named") && has("guest", "king_named"), "and their milestone");
      BlockPos middle = quarry();
      check(until(10, () -> is("host", "lilies", 2) && is("guest", "lilies", 2)), "the flowers stand (%s)", see("host", "lilies"));
      go(() -> Lore.again(player("host"), Lore.number("z3")));
      check(until(6, () -> is("host", "page", "z3")) && see("host", "text").contains(word().toUpperCase(java.util.Locale.ROOT)) && see("host", "text").endsWith(Lore.STONE + "*"), "the page is read again, whole");
      tell("host", "close");
      hand("host", word());
      tell("host", "use " + (middle.getX() + 23) + " 60 " + (middle.getZ() + 1));
      sleep(3);
      check(is("host", "lilies", 2), "naming it again brings no third flower");
      tell("host", "close");
   }

   private static void lord() {
      go(() -> AshLordTest.limit(1000000.0)); // vanilla stops at 1,024 health, the pack does not
      BlockPos middle = on(() -> Explored.where("open-graves"));
      check(middle != null, "the Lord's ground is on the map");
      // on its ground, but not so near that it wakes by itself (24 blocks)
      ground("host", middle, -30, -4);
      ground("guest", middle, -30, 4);
      check(until(180, () -> standing(middle) != null), "it rises for two hunters who come");
      AshLord lord = standing(middle);
      check(until(60, () -> is("host", "sees", 2) && is("guest", "sees", 2)), "they see each other on its ground");
      check(!has("host", "lord_any") && !has("guest", "lord_any"), "neither has beaten one");
      float alone = on(lord::getMaxHealth);
      // nobody but a hunter wakes it, and either of them does
      check(on(() -> {
         var stray = net.minecraft.world.entity.EntityType.HUSK.create(server.overworld());
         stray.moveTo(lord.getX() + 2, lord.getY(), lord.getZ());
         stray.addTag("hc_waste_life");
         return lord.asleep() && !lord.hurt(lord.damageSources().mobAttack(stray), 50.0F) && lord.asleep();
      }), "a stray creature's blow leaves it asleep");
      // whoever is named strikes first (-Pfirst=host); never both in one fight: it must not be put back to sleep
      String who1 = System.getProperty("sololeveling.partytrial.first", "guest");
      check(on(() -> {
         lord.invulnerableTime = 0;
         boolean slept = lord.asleep();
         lord.hurt(lord.damageSources().playerAttack(player(who1)), 300.0F);
         return slept && !lord.asleep();
      }), "%s's blow wakes it", who1);
      ground("host", middle, -16, -4);
      ground("guest", middle, -16, 4);
      sleep(4);
      shot("20-lord-before");
      long began = System.currentTimeMillis();
      String[] all = {"host", "guest"};
      int[] blows = {0, 0};
      float most = 0;
      for (int i = 0; System.currentTimeMillis() - began < 400000 && on(lord::isAlive); i++) {
         int who = i % 2;
         boolean out = on(() -> Math.hypot(player(all[who]).getX() - middle.getX(), player(all[who]).getZ() - middle.getZ()) > 30);
         if (out) {
            ground(all[who], middle, -10, who == 0 ? -4 : 4);
         }
         // small blows for the first minute, so that it fights both; then a phase at a time
         float blow = System.currentTimeMillis() - began < 45000 ? 300.0F : 1.0E7F;
         boolean hit = on(() -> {
            lord.invulnerableTime = 0;
            return lord.hurt(lord.damageSources().playerAttack(player(all[who])), blow);
         });
         blows[who] += hit ? 1 : 0;
         most = Math.max(most, on(lord::getMaxHealth));
         if (i % 50 == 0) {
            LOG.info("[party trial] lord: {} s, act {}, phase {} of {}, health {} of {}", (System.currentTimeMillis() - began) / 1000, on(lord::act), on(lord::phase), lord.phases(), on(lord::getHealth), on(lord::getMaxHealth));
         }
         if (i == 30) {
            shot("21-lord-fight");
         }
         sleep(0.4);
      }
      check(on(() -> !lord.isAlive()), "it falls to the two of them after %d s (%d and %d blows that counted)", (System.currentTimeMillis() - began) / 1000, blows[0], blows[1]);
      check(most > alone * 1.5F && most < alone * 1.7F, "it had six tenths more health for the second hunter (%.0f, %.0f)", alone, most);
      check(STRUCK.size() == 2, "it struck at both of them (%s)", STRUCK.values());
      for (String who : all) {
         check(until(15, () -> has(who, "lord_any") && has(who, "lord_crake")), "%s has beaten a Lord, and this one", who);
         if (!is(who, "quests", "none")) {
            check(until(15, () -> done(who, "lo_crake")), "%s: his page is done in their own book (%s)", who, see(who, "quests"));
            // Act III asks for a watch lamp first: a Lord beaten before that must not be lost for its page
            check(!done(who, "lo_start"), "%s: the page of Act III waits for the one before it", who);
            go(() -> Milestones.award(player(who), "beacon_1"));
            check(until(20, () -> done(who, "lo_start")), "%s: once a lamp is lit it is done too (%s)", who, see(who, "quests"));
         }
      }
      AshChest chest = on(() -> server.overworld().getEntitiesOfClass(AshChest.class, new net.minecraft.world.phys.AABB(middle).inflate(90.0)).stream().findFirst().orElse(null));
      check(chest != null, "it leaves a chest");
      String keepsake = on(() -> lord.plan().keepsake().getHoverName().getString());
      for (String who : all) {
         double side = who.equals("host") ? -1.6 : 1.6;
         put(who, chest.getX() + side, chest.getY() + 0.1, chest.getZ());
      }
      sleep(2);
      shot("22-lord-chest");
      for (String who : all) {
         go(() -> chest.interact(player(who), net.minecraft.world.InteractionHand.MAIN_HAND));
         check(until(10, () -> is(who, "screen", "ContainerScreen")), "%s opens the chest: it opens on their screen (%s)", who, see(who, "screen"));
      }
      sleep(1);
      shot("23-lord-open");
      check(on(() -> chest.own(player("host")) != chest.own(player("guest"))), "each looks into a chest of their own");
      for (String who : all) {
         String other = who.equals("host") ? "guest" : "host";
         int before = on(() -> count(chest.own(player(other))));
         go(() -> {
            var menu = player(who).containerMenu;
            for (int i = 0; i < 27; i++) {
               menu.quickMoveStack(player(who), i);
            }
            menu.broadcastChanges();
         });
         check(until(8, () -> see(who, "bag").contains(keepsake)), "%s has the keepsake in their own bag", who);
         check(on(() -> count(chest.own(player(other)))) == before, "and took nothing of the other's");
         tell(who, "close");
      }
      check(until(15, () -> on(chest::isRemoved)), "the chest goes when both have emptied theirs");
   }

   private static int count(net.minecraft.world.Container chest) {
      int n = 0;
      for (int i = 0; chest != null && i < chest.getContainerSize(); i++) {
         n += chest.getItem(i).getCount();
      }
      return n;
   }

   private static String team(String who) {
      try {
         Object manager = Class.forName("dev.ftb.mods.ftbteams.api.FTBTeamsAPI").getMethod("api").invoke(null);
         manager = Class.forName("dev.ftb.mods.ftbteams.api.FTBTeamsAPI$API").getMethod("getManager").invoke(manager);
         java.util.Optional<?> team = (java.util.Optional<?>)Class.forName("dev.ftb.mods.ftbteams.api.TeamManager").getMethod("getTeamForPlayer", ServerPlayer.class).invoke(manager, player(who));
         return "" + Class.forName("dev.ftb.mods.ftbteams.api.Team").getMethod("getShortName").invoke(team.orElseThrow());
      } catch (ReflectiveOperationException e) {
         throw new RuntimeException(e);
      }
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
      check(until(5, () -> see("guest", "near").equals(on(() -> "" + Party.of(player("host")).id))), "the other sees it in their list"); // this one, not a party of the part before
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
         // an elite pays whoever kills it a share of its own on top (Affixes.killBonus), and only them
         Mob mob = mobs.stream().filter(m -> Affixes.mask(m) == 0).findFirst().orElse(mobs.getFirst());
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

   // ---------------------------------------------------------------- the Support Mage

   private static final ResourceLocation SPEED = ResourceLocation.fromNamespaceAndPath(SoloLeveling.MODID, "hymn_haste");
   private static Mob foe;

   /** Through the skill bar, as a player does it: into slot 1 by the skills page, then the key. True once it has been cast. */
   private static boolean cast(String who, Skills.Skill skill) {
      go(() -> {
         PlayerData data = Sys.data(player(who));
         data.time("cd." + skill.id(), 0L);
         data.mana = Sys.maxMana(data);
         player(who).syncData(SoloLeveling.DATA);
      });
      tell(who, "act " + Actions.ASSIGN + " 0 " + skill.ordinal());
      tell(who, "act " + Actions.CAST + " 0 0");
      return until(4, () -> on(() -> Sys.data(player(who)).time("cd." + skill.id()) > 0L));
   }

   private static void path(String who, int path) {
      tell(who, "act " + Actions.MAGE_PATH + " " + path + " 0");
      sleep(0.6);
   }

   /** One real blow by the creature; what it took of health and shield together. */
   private static float struck(String who, float amount) {
      return on(() -> {
         ServerPlayer p = player(who);
         float before = p.getHealth() + p.getAbsorptionAmount();
         p.invulnerableTime = 0;
         kept = false;
         p.hurt(p.damageSources().mobAttack(foe), amount);
         kept = true;
         return before - p.getHealth() - p.getAbsorptionAmount();
      });
   }

   /** The least of twelve blows on the creature: a critical one is left out that way. */
   private static float strikes(String who) {
      return on(() -> {
         float least = Float.MAX_VALUE;
         for (int i = 0; i < 12; i++) {
            foe.setHealth(foe.getMaxHealth());
            foe.invulnerableTime = 0;
            foe.hurt(foe.damageSources().playerAttack(player(who)), 20.0F);
            least = Math.min(least, foe.getMaxHealth() - foe.getHealth());
         }
         return least;
      });
   }

   private static void health(String who, float share) {
      go(() -> {
         ServerPlayer p = player(who);
         p.setHealth(p.getMaxHealth() * share);
      });
   }

   private static float share(String who) {
      return on(() -> player(who).getHealth() / player(who).getMaxHealth());
   }

   private static double shown(String who, String what) {
      String value = see(who, what);
      return value.isEmpty() ? -1.0 : Double.parseDouble(value);
   }

   /** What a skill gives of the target's full health, by the same numbers the game uses. */
   private static float due(float share) {
      return on(() -> share * Support.strength(StaffPower.of(player("host"))));
   }

   private static boolean near(double a, double b, double by) {
      return Math.abs(a - b) <= by;
   }

   private static void silence() {
      go(() -> {
         for (String who : List.of("host", "guest")) {
            Sys.data(player(who)).extra.remove("mage.hymn");
         }
      });
      sleep(1.2);
   }

   /** The Support Mage's six skills between two real players: who is helped, how much, what both screens show, and that it all ends. */
   private static void support() {
      home(true);
      boolean regen = on(() -> server.getGameRules().getBoolean(GameRules.RULE_NATURAL_REGENERATION));
      try {
         go(() -> {
            server.getGameRules().getRule(GameRules.RULE_NATURAL_REGENERATION).set(false, server);
            Support.reset();
            for (String who : List.of("host", "guest")) {
               ServerPlayer p = player(who);
               Sys.setLevel(p, 100);
               PlayerData data = Sys.data(p);
               data.stats[Stat.INTELLIGENCE.ordinal()] = 60;
               data.stats[Stat.VITALITY.ordinal()] = 60;
               data.points = 0;
               Jobs.grant(p, Jobs.Job.MAGE);
               Sys.applyAttributes(p);
               p.setHealth(p.getMaxHealth());
               p.syncData(SoloLeveling.DATA);
            }
         });
         put("host", 60, -60, 0);
         put("guest", 60, -60, -6);
         sleep(2);
         go(() -> {
            foe = net.minecraft.world.entity.EntityType.HUSK.create(server.overworld());
            foe.moveTo(66, -60, -3, 90, 0);
            foe.setNoAi(true);
            server.overworld().addFreshEntity(foe);
            Mobs.setLevel(foe, 1);
            foe.getAttribute(Attributes.MAX_HEALTH).setBaseValue(1000.0);
            foe.setHealth(foe.getMaxHealth());
         });

         // the paths, and the slots of each
         check(is("host", "path", 0) && on(() -> !Support.is(Sys.data(player("host")))), "a new Mage walks the attacker's path");
         tell("host", "act " + Actions.ASSIGN + " 2 " + Skills.Skill.LAST_WORD.ordinal());
         tell("host", "act " + Actions.ASSIGN + " 0 " + Skills.Skill.ARCANE_LANCE.ordinal());
         sleep(0.6);
         String attack = see("host", "slots");
         path("host", 1);
         check(until(4, () -> is("host", "path", 1)), "the Job page's choice makes them a Support Mage, on their own screen too");
         check(!see("host", "slots").contains("LAST_WORD") && see("host", "slots").contains("MENDING_LIGHT"), "the support's skills are on the bar (%s)", see("host", "slots"));
         tell("host", "act " + Actions.ASSIGN + " 5 " + Skills.Skill.MENDING_LIGHT.ordinal());
         tell("host", "act " + Actions.ASSIGN + " 1 " + Skills.Skill.NONE_SHALL_FALL.ordinal());
         sleep(0.6);
         String helps = see("host", "slots");
         path("host", 0);
         check(until(4, () -> see("host", "slots").equals(attack)), "back on the attacker's path its slots are as they were (%s; now %s)", attack, see("host", "slots"));
         path("host", 1);
         check(until(4, () -> see("host", "slots").equals(helps)), "and so are the support's (%s; now %s)", helps, see("host", "slots"));
         struck("host", 1.0F);
         path("host", 0);
         check(is("host", "path", 1), "struck a moment ago, the path cannot be changed");
         sleep(11);
         path("host", 0);
         check(until(4, () -> is("host", "path", 0)), "ten quiet seconds later it can");
         path("host", 1);

         // Mending Light: whom it goes to
         put("host", 60, -60, 0);
         sleep(1);
         health("host", 0.2F);
         health("guest", 0.5F);
         int level = on(() -> Skills.level(Sys.data(player("host")), Skills.Skill.MENDING_LIGHT));
         float mends = due(MageNumbers.mending(level));
         boolean done = cast("host", Skills.Skill.MENDING_LIGHT);
         check(done && near(share("guest"), 0.5 + mends, 0.02) && near(share("host"), 0.2, 0.02), "Mending Light goes to the friend looked at, though the Mage is hurt worse (friend %.3f, should be %.3f; Mage %.3f)",
            share("guest"), 0.5 + mends, share("host"));
         check(until(3, () -> near(shown("guest", "health"), share("guest") * on(() -> player("guest").getMaxHealth()), 0.6)), "the friend's own screen shows the health");
         shot("10-support-mending");
         go(() -> {
            player("guest").teleportTo(server.overworld(), 60, -60, -2.5, Set.of(), 0, 0);
            player("host").teleportTo(server.overworld(), 60, -60, 0, Set.of(), 180, 0);
         });
         sleep(1);
         health("host", 0.2F);
         health("guest", 0.5F);
         check(cast("host", Skills.Skill.MENDING_LIGHT) && near(share("guest"), 0.5 + mends, 0.02), "a friend two steps away, looked in the eye, is the one meant (%.3f)", share("guest"));
         put("host", 60, -60, 0);
         put("guest", 60, -60, 6);
         sleep(1);
         health("host", 0.9F);
         health("guest", 0.3F);
         check(cast("host", Skills.Skill.MENDING_LIGHT) && near(share("guest"), 0.3 + mends, 0.02) && near(share("host"), 0.9, 0.02), "looking at nobody, it finds the most hurt of the party (%.3f)", share("guest"));
         put("guest", 60, -60, -6);
         sleep(1);
         health("host", 0.4F);
         health("guest", 0.4F);
         go(() -> player("host").setShiftKeyDown(true));
         done = cast("host", Skills.Skill.MENDING_LIGHT);
         go(() -> player("host").setShiftKeyDown(false));
         check(done && near(share("host"), 0.4 + mends * MageNumbers.HEAL_SELF, 0.02) && near(share("guest"), 0.4, 0.02), "sneaking, it is for oneself, by half (%.3f)", share("host"));
         put("guest", 60, -60, -40);
         sleep(1);
         health("guest", 0.4F);
         cast("host", Skills.Skill.MENDING_LIGHT);
         check(near(share("guest"), 0.4, 0.01), "a friend 40 blocks away is out of reach");
         put("guest", 60, -60, -6);
         sleep(1);

         // Warding Shell
         health("host", 1.0F);
         health("guest", 1.0F);
         float full = on(() -> player("guest").getMaxHealth());
         level = on(() -> Skills.level(Sys.data(player("host")), Skills.Skill.WARDING_SHELL));
         float ward = due(MageNumbers.warding(level)) * full;
         done = cast("host", Skills.Skill.WARDING_SHELL);
         long since = System.currentTimeMillis();
         check(done && near(on(() -> player("guest").getAbsorptionAmount()), ward, 0.5), "Warding Shell is on the friend (%.1f, should be %.1f)", on(() -> player("guest").getAbsorptionAmount()), ward);
         check(until(3, () -> near(shown("guest", "absorb"), ward, 0.6)), "and in their own hearts on their screen (%s)", see("guest", "absorb"));
         sleep(0.5);
         shot("10-support-shell");
         check(!cast("host", Skills.Skill.WARDING_SHELL) || near(on(() -> player("guest").getAbsorptionAmount()), ward, 0.5), "a second shell does not add to the first (%.1f)",
            on(() -> player("guest").getAbsorptionAmount()));
         float took = struck("guest", 6.0F);
         check(took > 0.0F && near(share("guest"), 1.0, 0.001), "a blow eats the shield before the health (%.1f taken)", took);
         check(until(20, () -> on(() -> player("guest").getAbsorptionAmount()) == 0.0F && Support.shielded(player("guest")) == 0.0F) && until(3, () -> shown("guest", "absorb") == 0.0),
            "its time over, the shell is gone, on the screen too (after %.1f s)", (System.currentTimeMillis() - since) / 1000.0);

         // the hymns: one, then the same from both
         check(until(12, () -> {
            path("guest", 1);
            return is("guest", "path", 1);
         }), "the friend becomes a support as well, once their fight is ten seconds over");
         silence();
         float plain = strikes("guest"), hurts = struck("guest", 10.0F);
         health("guest", 1.0F);
         double hands = on(() -> player("guest").getAttributeValue(Attributes.ATTACK_SPEED));
         String[] names = {"might", "guard", "haste"};
         for (int hymn = 0; hymn < 3; hymn++) {
            int bit = 1 << hymn;
            check(cast("host", Skills.Skill.BATTLE_HYMN) && until(3, () -> is("guest", "hymns", bit) && is("host", "hymns", bit)), "the hymn of %s: both screens show it", names[hymn]);
            float[] by = new float[2];
            for (int singers = 1; singers <= 2; singers++) {
               if (singers == 2) {
                  int place = hymn;
                  go(() -> Sys.data(player("guest")).num("mage.hymn", place));
                  check(cast("guest", Skills.Skill.BATTLE_HYMN), "the other support sings it as well");
                  sleep(1.2);
               }
               by[singers - 1] = hymn == 0 ? strikes("guest") / plain - 1.0F : hymn == 1 ? 1.0F - struck("guest", 10.0F) / hurts
                  : (float)(on(() -> player("guest").getAttribute(Attributes.ATTACK_SPEED).getModifier(SPEED)) instanceof AttributeModifier quick ? quick.amount() : 0.0);
               health("guest", 1.0F);
            }
            float bonus = on(() -> MageNumbers.hymn(Skills.level(Sys.data(player("host")), Skills.Skill.BATTLE_HYMN)));
            check(near(by[0], bonus, 0.015), "it gives %.3f (should be %.3f)", by[0], bonus);
            check(near(by[1], bonus, 0.025), "sung by two supports it does not add up (%.3f)", by[1]);
            if (hymn == 0) {
               shot("10-support-hymn");
            }
            int next = hymn + 1;
            go(() -> {
               Sys.data(player("guest")).extra.remove("mage.hymn");
               Sys.data(player("host")).num("mage.hymn", next);
            });
         }
         put("guest", 60, -60, -60);
         check(until(4, () -> is("guest", "hymns", 0)) && near(on(() -> player("guest").getAttributeValue(Attributes.ATTACK_SPEED)), hands, 1.0E-6), "out of hearing it stops, and the hands are as before");
         put("guest", 60, -60, -6);
         check(until(4, () -> !is("guest", "hymns", 0)), "back within hearing it is there again");
         check(until(12, () -> {
            path("host", 0);
            return is("host", "path", 0);
         }) && until(4, () -> is("guest", "hymns", 0) && is("host", "hymns", 0)), "a singer who takes the attacker's path sings no more");
         path("host", 1);
         silence();

         // Clear Waters
         go(() -> {
            ServerPlayer p = player("guest");
            p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.WEAKNESS, 1200));
            p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.POISON, 1200));
            p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.DAMAGE_BOOST, 1200));
            p.setRemainingFireTicks(400);
         });
         sleep(0.5);
         health("guest", 0.5F);
         done = cast("host", Skills.Skill.CLEAR_WATERS);
         check(done && on(() -> !player("guest").hasEffect(net.minecraft.world.effect.MobEffects.WEAKNESS) && !player("guest").hasEffect(net.minecraft.world.effect.MobEffects.POISON)
            && player("guest").hasEffect(net.minecraft.world.effect.MobEffects.DAMAGE_BOOST) && !player("guest").isOnFire()) && share("guest") > 0.51F, "Clear Waters takes the bad off, leaves the good and heals a little (%.3f)", share("guest"));
         shot("10-support-waters");
         go(() -> player("guest").removeAllEffects());

         // Aureole
         health("host", 1.0F);
         health("guest", 1.0F);
         level = on(() -> Skills.level(Sys.data(player("host")), Skills.Skill.AUREOLE));
         float round = due(MageNumbers.aureole(level));
         done = cast("host", Skills.Skill.AUREOLE);
         check(done && near(on(() -> player("guest").getAbsorptionAmount() / player("guest").getMaxHealth()), round, 0.01)
            && near(on(() -> player("host").getAbsorptionAmount() / player("host").getMaxHealth()), round * MageNumbers.HEAL_SELF, 0.01), "Aureole shields both, the Mage by half");
         sleep(0.4);
         shot("10-support-aureole");
         tell("guest", "leave");
         check(until(10, () -> on(() -> player("guest")) == null), "the friend leaves the game under a shield");
         tell("guest", "join");
         check(until(40, () -> is("guest", "in", true) && on(() -> player("guest")) != null) && on(() -> player("guest").getAbsorptionAmount()) == 0.0F && until(5, () -> shown("guest", "absorb") == 0.0),
            "and comes back without it");
         check(until(15, () -> on(() -> player("host").getAbsorptionAmount()) == 0.0F), "the Mage's own runs out");
         put("guest", 60, -60, -6);
         sleep(2);

         // None Shall Fall
         health("host", 0.5F);
         health("guest", 0.5F);
         check(cast("host", Skills.Skill.NONE_SHALL_FALL) && until(3, () -> shown("guest", "unbroken") > 0.0 && shown("host", "unbroken") > 0.0), "None Shall Fall is on both screens");
         since = System.currentTimeMillis();
         float[] left = new float[6];
         for (int i = 0; i < 6; i++) {
            String who = i % 2 == 0 ? "guest" : "host";
            struck(who, 1.0E6F);
            left[i] = on(() -> player(who).isAlive() ? player(who).getHealth() : 0.0F);
         }
         boolean stood = true;
         for (float one : left) {
            stood &= one == 1.0F;
         }
         check(stood, "six blows of a million, three on each: both stand with 1 health (%s)", java.util.Arrays.toString(left));
         shot("10-support-none-shall-fall");
         check(until(12, () -> on(() -> !Support.unbroken(player("guest")) && !Support.unbroken(player("host")))) && until(3, () -> shown("guest", "unbroken") == 0.0), "it passes (after %.1f s)",
            (System.currentTimeMillis() - since) / 1000.0);
         struck("guest", 1.0E6F);
         check(until(5, () -> is("guest", "screen", "DeathScreen")), "and the next such blow kills");
         tell("guest", "respawn");
         check(until(8, () -> on(() -> player("guest").isAlive()) && is("guest", "screen", "")), "they stand up again");
         check(on(() -> player("guest").getAbsorptionAmount()) == 0.0F && is("guest", "hymns", 0) && shown("guest", "unbroken") == 0.0, "with nothing left on them");

         // somebody who is not in the party
         go(() -> Party.leave(player("guest")));
         put("guest", 60, -60, -6);
         put("host", 60, -60, 0);
         sleep(2);
         health("host", 1.0F);
         health("guest", 0.4F);
         check(cast("host", Skills.Skill.MENDING_LIGHT) && share("guest") > 0.45F, "a stranger who is looked at is healed (%.3f)", share("guest"));
         check(cast("host", Skills.Skill.AUREOLE) && on(() -> player("guest").getAbsorptionAmount()) == 0.0F, "the party's shield is not for strangers");
         check(cast("host", Skills.Skill.BATTLE_HYMN) && !until(2, () -> !is("guest", "hymns", 0)), "nor is the hymn");
      } finally {
         go(() -> {
            kept = true;
            Support.reset();
            if (foe != null) {
               foe.discard();
            }
            server.getGameRules().getRule(GameRules.RULE_NATURAL_REGENERATION).set(regen, server);
         });
      }
   }

   // ---------------------------------------------------------------- the run

   // ---------------------------------------------------------------- pings, friend markers, the head bar (docs/PARTY-PING.md)

   private static void face(String who, double x, double z, float yaw, float pitch) {
      go(() -> {
         ServerPlayer p = player(who);
         p.stopRiding();
         p.teleportTo(server.overworld(), x, -60, z, Set.of(), yaw, pitch);
      });
   }

   /** What stands on this player's own screen now: "bar:Tamsin", "friend:Tamsin", "down:Tamsin", "ping:Tamsin", with "@edge" when out of view. */
   private static boolean marked(String who, String mark) {
      return List.of(see(who, "marks").split(";")).contains(mark);
   }

   private static void marks() {
      home(true);
      go(() -> server.overworld().setDayTime(6000));
      double x = 500.5;
      face("host", x, 0.5, 180, 0);
      face("guest", x, -3.5, 0, 0);
      tell("host", "marks bar off");
      until(15, () -> is("host", "sees", 2));
      sleep(2);
      shot("11-close-without-ours"); // what stands over a party member today
      check(see("host", "marks").isEmpty(), "the head bar switched off: nothing of ours over a friend close by (%s)", see("host", "marks"));
      tell("host", "marks bar on");
      check(until(5, () -> marked("host", "bar:Tamsin") && marked("guest", "bar:Rowan")), "close by and in sight each has the head bar over the other (%s / %s)", see("host", "marks"), see("guest", "marks"));
      check(!marked("host", "friend:Tamsin"), "and no marker beside it");
      sleep(1);
      shot("11-head-bar");

      // a wall between them
      go(() -> {
         for (int dx = -8; dx <= 8; dx++) {
            for (int dy = 0; dy < 8; dy++) {
               server.overworld().setBlockAndUpdate(new BlockPos(500 + dx, -60 + dy, -10), net.minecraft.world.level.block.Blocks.STONE_BRICKS.defaultBlockState());
            }
         }
      });
      face("guest", x, -14.5, 180, 25);
      check(until(6, () -> marked("host", "friend:Tamsin") && !marked("host", "bar:Tamsin")), "behind a wall the marker takes the head bar's place (%s)", see("host", "marks"));
      face("guest", x + 6, -34.5, 180, 25);
      sleep(1.5);
      tell("host", "clear");
      tell("guest", "ping");
      check(until(3, () -> marked("host", "ping:Tamsin") && marked("guest", "ping:Tamsin")), "one pings: the mark is on both screens, through the wall (%s / %s)", see("host", "marks"), see("guest", "marks"));
      check(until(2, () -> see("host", "log").contains("ping")), "the other gets a line in chat");
      sleep(0.6);
      shot("11-ping-through-wall");
      if (see("host", "minimap").equals("none")) {
         LOG.info("[party trial] note: Xaero's Minimap is not in libs/, so its mark was not looked at");
      } else {
         check(is("host", "minimap", "on") && until(2, () -> is("host", "mapdrawn", true)), "Xaero's minimap draws the ping by itself (%s)", see("host", "minimap"));
      }
      tell("host", "marks scale 3");
      sleep(1);
      shot("11-ping-through-wall-scale3");
      tell("host", "marks scale 2");
      check(until(10, () -> !marked("host", "ping:Tamsin") && !marked("guest", "ping:Tamsin")), "after eight seconds it is gone");

      // on a creature
      go(() -> {
         foe = net.minecraft.world.entity.EntityType.HUSK.create(server.overworld());
         foe.moveTo(x + 6, -60, -44.5, 0, 0);
         foe.setNoAi(true);
         server.overworld().addFreshEntity(foe);
      });
      face("guest", x + 6, -34.5, 180, 4);
      sleep(1);
      tell("guest", "ping");
      check(until(3, () -> is("host", "kinds", PartyMarks.DANGER)), "a creature is marked as danger (%s)", see("host", "kinds"));
      go(() -> {
         foe.teleportTo(x - 4, -60, -44.5);
      });
      sleep(1);
      shot("11-ping-danger");
      go(() -> foe.kill());
      check(until(2, () -> !marked("host", "ping:Tamsin")), "its death ends the mark");

      // by night, then one falls
      go(() -> server.overworld().setDayTime(18000));
      sleep(1.5);
      shot("11-marker-night");
      go(() -> server.overworld().setDayTime(6000));
      kept = false;
      go(() -> player("guest").hurt(player("guest").damageSources().genericKill(), 1.0E9F));
      check(until(4, () -> marked("host", "down:Tamsin")), "one falls: the other sees it, through the wall (%s)", see("host", "marks"));
      sleep(0.8);
      shot("11-down");
      face("host", x, 0.5, 0, 0);
      check(until(4, () -> marked("host", "down:Tamsin@edge")), "with the back turned an arrow at the edge points to them (%s)", see("host", "marks"));
      shot("11-down-behind");
      kept = true;
      tell("guest", "respawn");
      check(until(8, () -> !see("host", "marks").contains("down")), "back on their feet the red mark is gone (%s)", see("host", "marks"));

      // out of the party
      face("host", x, 0.5, 180, 0);
      face("guest", x + 6, -34.5, 180, 25);
      check(until(8, () -> marked("host", "friend:Tamsin")), "the marker is back");
      tell("guest", "ping");
      until(3, () -> marked("host", "ping:Tamsin"));
      go(() -> Party.leave(player("guest")));
      check(until(1, () -> see("host", "marks").isEmpty() && !see("guest", "marks").contains("Rowan")), "leaving the party takes all marks away at once (%s / %s)", see("host", "marks"), see("guest", "marks"));
      sleep(1.5);
      tell("guest", "ping");
      check(until(3, () -> marked("guest", "ping:Tamsin")), "alone they see their own ping");
      sleep(1);
      check(see("host", "marks").isEmpty(), "and nobody else does (%s)", see("host", "marks"));
      home(true);
   }

   // ---------------------------------------------------------------- health bars over creatures (docs/HEALTH-BARS.md)

   /** This player's own bar over a creature: "full" or "small", its health and most health as this game knows them; empty without one. */
   private static String barOver(String who, net.minecraft.world.entity.LivingEntity mob) {
      for (String bar : see(who, "bars").split(";")) {
         if (bar.startsWith(mob.getId() + ":")) {
            return bar.substring(bar.indexOf(':') + 1);
         }
      }
      return "";
   }

   private static boolean right(String who, net.minecraft.world.entity.LivingEntity mob, String kind) {
      return barOver(who, mob).equals(kind + " " + Math.round(mob.getHealth()) + "/" + Math.round(mob.getMaxHealth()));
   }

   private static void bars() {
      home(true);
      double x = 700.5;
      List<net.minecraft.world.entity.Mob> foes = new ArrayList<>();
      go(() -> {
         server.overworld().setDayTime(6000);
         for (int i = 0; i < 3; i++) {
            net.minecraft.world.entity.Mob mob = net.minecraft.world.entity.EntityType.HUSK.create(server.overworld());
            mob.setNoAi(true);
            mob.setPersistenceRequired();
            mob.moveTo(x + (i - 1) * 9, -60, -55.5, 0, 0);
            Mobs.setLevel(mob, 40 + i * 10);
            server.overworld().addFreshEntity(mob);
            foes.add(mob);
         }
      });
      // one looks at the first of them, 56 blocks away; the other stands beside and looks at the last
      face("host", x - 9, 0.5, 180, 1.0F);
      face("guest", x + 9, 0.5, 180, 1.0F);
      check(until(10, () -> right("host", foes.get(0), "full") && right("guest", foes.get(2), "full")), "each has a bar over the creature they aim at (%s / %s)", see("host", "bars"), see("guest", "bars"));
      check(barOver("host", foes.get(2)).isEmpty() && barOver("guest", foes.get(0)).isEmpty(), "and none over the one the other aims at");
      go(() -> foes.get(1).hurt(player("guest").damageSources().playerAttack(player("guest")), 9.0F));
      check(until(3, () -> right("host", foes.get(1), "small") && right("guest", foes.get(1), "small")), "one wounds the third: both see its bar, with the server's health (%s / %s, server %s)", barOver("host", foes.get(1)), barOver("guest", foes.get(1)), foes.get(1).getHealth());
      go(() -> foes.get(0).hurt(player("host").damageSources().playerAttack(player("host")), 7.0F));
      check(until(3, () -> right("host", foes.get(0), "full") && right("guest", foes.get(0), "small")), "the whole bar for the one who aims, a small one for the other (%s / %s)", barOver("host", foes.get(0)), barOver("guest", foes.get(0)));
      shot("12-bars-far");
      // one who comes later is told of the health as well
      face("guest", x + 9, 400.5, 180, 1.0F);
      sleep(2);
      go(() -> foes.get(2).setHealth(foes.get(2).getMaxHealth() * 0.4F));
      sleep(1);
      face("guest", x + 9, 0.5, 180, 1.0F);
      check(until(10, () -> right("guest", foes.get(2), "full")), "who was away when it was wounded reads the right health on coming back (%s, server %s)", barOver("guest", foes.get(2)), foes.get(2).getHealth());
      go(() -> foes.forEach(net.minecraft.world.entity.Entity::discard));
      check(until(3, () -> see("host", "bars").isEmpty() && see("guest", "bars").isEmpty()), "with the creatures gone the bars are too");
      home(true);
   }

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
            if (!CROWN) {
               Spire.test(server.overworld());
               server.overworld().setDefaultSpawnPos(new BlockPos(1, 101, 2), 180.0F);
            }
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
            if (CROWN) {
               part("lord", PartyTrial::lord);
               part("stone", PartyTrial::stone);
               part("stone", PartyTrial::kneel);
               part("again", PartyTrial::again);
            } else {
            part("story", PartyTrial::story);
            part("fourth", PartyTrial::fourth);
            part("join", PartyTrial::joining);
            part("lift", PartyTrial::lift);
            part("creatures", PartyTrial::creatures);
            part("deeper", PartyTrial::deeper);
            part("troubles", PartyTrial::troubles);
            part("raids", PartyTrial::raids);
            part("gates", PartyTrial::gates);
            part("names", PartyTrial::names);
            part("boss", PartyTrial::boss);
            part("support", PartyTrial::support);
            part("marks", PartyTrial::marks);
            part("bars", PartyTrial::bars);
            part("last", PartyTrial::last);
            part("home", PartyTrial::wayHome);
            }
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
