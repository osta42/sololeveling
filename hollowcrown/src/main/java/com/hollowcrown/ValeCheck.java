package com.hollowcrown;

import com.hollowcrown.ValeRules.Fight;
import com.hollowcrown.ValeRules.Foe;
import com.hollowcrown.ValeRules.Kind;
import com.mojang.authlib.GameProfile;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.GameTestServer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.world.Difficulty;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * A check of the valley's fights ({@link ValeRules}) in a running world, in the log as "[vale check]": the plan by
 * arithmetic, what is saved, every road fight met, won and come back, two hunters and one who joins late, giving up,
 * quiet places, how often something is met, what it costs. Only with -Dhollowcrown.valecheck=true:
 * JAVA_TOOL_OPTIONS=-Dhollowcrown.valecheck=true bash hollowcrown/tools/test-game.sh :hollowcrown:runProofServer -Psites=none
 * With the creatures' own mods, a hunter in an ordinary world, the strength table and a picture of each kind of fight
 * (their jars in hollowcrown/run/monsters/mods): the same with =pictures and :hollowcrown:runValeShotsClient.
 */
@EventBusSubscriber(modid = HollowCrown.MODID)
public final class ValeCheck {
   private static final String MODE = System.getProperty("hollowcrown.valecheck", "");
   private static final boolean ON = !MODE.isEmpty(), PICTURES = MODE.equals("pictures");
   private static volatile boolean done;
   private static boolean real;
   private static int settled, failed, t, step;
   private static ServerPlayer hunter, second;
   private static final Deque<Step> STEPS = new ArrayDeque<>();
   private static final Map<UUID, Integer> PAID = new HashMap<>();
   private static long waited;
   /** Somebody who was never here, left in the save for the next run to find. */
   private static final UUID MARK = new UUID(4, 2);

   /** One thing to check, called each tick with the ticks since it began; true when it is over. */
   private interface Step {
      boolean run(ServerLevel level, int t);
   }

   private ValeCheck() {
   }

   @EventBusSubscriber(modid = HollowCrown.MODID, bus = EventBusSubscriber.Bus.MOD)
   static final class Register {
      private Register() {
      }

      @SubscribeEvent
      static void onRegister(RegisterGameTestsEvent event) {
         if (ON) {
            event.register(ValeCheck.class);
         }
      }
   }

   @GameTest(templateNamespace = HollowCrown.MODID, template = "proof", timeoutTicks = 20000000)
   @PrefixGameTestTemplate(false)
   public static void valeCheck(GameTestHelper helper) {
      MinecraftServer server = helper.getLevel().getServer();
      server.getPlayerList().setViewDistance(6);
      server.getPlayerList().setSimulationDistance(6);
      hunter = join(server.overworld(), "Rowan");
      helper.succeedWhen(() -> {
         if (!done) {
            throw new GameTestAssertException("the vale check has not finished");
         }
      });
   }

   /** A hunter the game knows, with nobody behind it. */
   private static ServerPlayer join(ServerLevel level, String name) {
      CommonListenerCookie cookie = CommonListenerCookie.createInitial(new GameProfile(UUID.nameUUIDFromBytes(name.getBytes()), name), false);
      ServerPlayer p = new ServerPlayer(level.getServer(), level, cookie.gameProfile(), cookie.clientInformation());
      Connection to = new Connection(PacketFlow.SERVERBOUND);
      new io.netty.channel.embedded.EmbeddedChannel(to);
      net.neoforged.neoforge.network.registration.NetworkRegistry.configureMockConnection(to);
      level.getServer().getPlayerList().placeNewPlayer(to, p, cookie);
      p.setGameMode(GameType.CREATIVE);
      return p;
   }

   private static void say(String line) {
      HollowCrown.LOG.info("[vale check] {}", line);
   }

   private static void check(boolean ok, String what) {
      failed += ok ? 0 : 1;
      say((ok ? "PASS " : "FAIL ") + what);
   }

   @SubscribeEvent
   static void onTick(ServerTickEvent.Post event) {
      if (!ON || done || hunter == null && !found(event.getServer())) {
         return;
      }
      ServerLevel level = event.getServer().overworld();
      try {
         if (step == 0) {
            step = 1;
            begin(level);
         }
         Step now = STEPS.peek();
         if (now == null) {
            done = true;
            say(failed == 0 ? "ended, all passed" : "ended, failed: " + failed);
            if (real && net.neoforged.fml.loading.FMLEnvironment.dist.isClient()) {
               com.hollowcrown.client.QuitGame.now();
            }
         } else if (now.run(level, t++)) {
            STEPS.poll();
            t = 0;
         }
      } catch (Throwable e) {
         HollowCrown.LOG.error("[vale check] FAIL crashed", e);
         failed++;
         STEPS.poll();
         t = 0;
      }
   }

   private static boolean found(MinecraftServer server) {
      List<ServerPlayer> players = server.getPlayerList().getPlayers();
      if (server instanceof GameTestServer || players.isEmpty() || !WasteHostiles.ours(server.overworld()) || ++settled < 200) {
         return false;
      }
      real = true;
      hunter = players.get(0);
      hunter.setGameMode(GameType.CREATIVE);
      return true;
   }

   private static void begin(ServerLevel level) {
      level.getServer().setDifficulty(Difficulty.NORMAL, true);
      level.getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING).set(false, level.getServer());
      level.getGameRules().getRule(GameRules.RULE_DAYLIGHT).set(false, level.getServer());
      level.getGameRules().getRule(GameRules.RULE_WEATHER_CYCLE).set(false, level.getServer());
      level.setDayTime(3000);
      level.setWeatherParameters(1000000, 0, false, false);
      Clears.of(level).rest = false;
      ValeHostiles.State before = ValeHostiles.State.of(level);
      long down = Arrays.stream(before.down).filter(d -> d != 0).count(), marked = before.by.stream().filter(b -> b.contains(MARK)).count();
      if (marked > 0) {
         check(down > 0 && before.owed.getOrDefault(MARK, 0) == 4, "a world that was closed remembers: " + down + " fights down, " + marked + " with those who won them, and who is still owed");
      } else {
         say("a new world, or one from before the road fights: " + down + " fights down");
      }
      Arrays.fill(before.down, 0);
      Arrays.fill(before.won, 0);
      Arrays.fill(before.paid, 0);
      before.by.forEach(Set::clear);
      before.owed.clear();
      var pays = Vale.roadCleared;
      Vale.roadCleared = (p, road) -> {
         PAID.merge(p.getUUID(), 1 << 8 * road, Integer::sum);
         if (pays != null) {
            pays.accept(p, road);
         }
      };
      STEPS.add((l, at) -> {
         missing();
         plan();
         saved(l);
         quiet(l);
         strength(l);
         return true;
      });
      if (PICTURES) {
         pictures();
         return;
      }
      STEPS.add((l, at) -> {
         second = join(l, "Tamsin");
         return true;
      });
      // the King's Road by both, the second hunter only for its last four; the Bearers' Road with the second for only three; then one alone
      for (Fight f : ValeRules.FIGHTS) {
         int place = f.id() % 8;
         fight(f, f.road() == 0 && place >= 4 || f.road() == 1 && place >= 5);
      }
      STEPS.add((l, at) -> {
         if (at < 30) {
            return false;
         }
         int one = PAID.getOrDefault(hunter.getUUID(), 0), two = PAID.getOrDefault(second.getUUID(), 0);
         check(one == 0x01010101, "a hunter in all thirty-two is paid once for each road (" + Integer.toHexString(one) + ")");
         check(two == 1, "a hunter who joined for the last four of the first road is paid for it, and not for three of the second (" + Integer.toHexString(two) + ")");
         check(met == 32 && stood == 32 && near == 32, met + " of 32 fights stood up whole when a hunter came, " + stood + " free on standable ground, " + near + " by the road");
         check(fell == 32, fell + " of 32 were won once and stayed away");
         return true;
      });
      back();
      givesUp();
      life(level);
      walked();
      cost();
   }

   private static String id(Entity e) {
      return BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).toString();
   }

   private static Set<Foe> foes() {
      Set<Foe> all = new java.util.LinkedHashSet<>();
      ValeRules.FIGHTS.forEach(f -> all.addAll(f.foes()));
      ValeRules.LIFE.forEach(l -> l.forEach(p -> all.add(p.foe())));
      all.addAll(ValeRules.ELITES);
      return all;
   }

   private static void missing() {
      Set<String> all = new java.util.TreeSet<>(), none = new java.util.TreeSet<>();
      foes().forEach(f -> all.add(f.who().id()));
      ValeRules.CALM.forEach(c -> all.add(c.who().id()));
      all.stream().filter(s -> BuiltInRegistries.ENTITY_TYPE.getOptional(ResourceLocation.parse(s)).isEmpty()).forEach(none::add);
      say(all.size() - none.size() + " of " + all.size() + " kinds of creature are installed" + (none.isEmpty() ? "" : "; stand-ins for " + String.join(", ", none)));
   }

   // ---- by arithmetic

   private static void plan() {
      check(ValeRules.FIGHTS.size() == 32 && java.util.stream.IntStream.range(0, 32).allMatch(i -> ValeRules.FIGHTS.get(i).id() == i), "thirty-two fights, numbered in order");
      double camp = 1e9, look = 1e9, least = 1e9, most = 0, sum = 0;
      int alike = 0, elites = 0, small = 0, pairs = 0;
      double camps = 0;
      for (Fight f : ValeRules.FIGHTS) {
         Vec3 at = ValeRoads.at(f);
         camp = Math.min(camp, ValeHostiles.toCamp(at.x, at.z));
         if (f.kind() == Kind.PATROL) {
            for (int i = 0; i <= 10; i++) {
               camp = Math.min(camp, ValeHostiles.toCamp(ValeRoads.point(f, i).x, ValeRoads.point(f, i).z));
            }
         }
         for (int[] l : ValleyPaths.LOOKOUTS) {
            look = Math.min(look, Math.hypot(at.x - l[0], at.z - l[1]));
         }
         long big = f.foes().stream().filter(x -> x.rank() == ValeRules.Rank.ELITE).count();
         elites += big;
         small += f.foes().size() < 3 || f.foes().size() > 6 ? 1 : 0;
         if (f.id() % 8 > 0) {
            Fight before = ValeRules.FIGHTS.get(f.id() - 1);
            alike += before.kind() == f.kind() || f.foes().size() < before.foes().size() - 1 ? 1 : 0;
            double way = 0;
            for (double r = before.r(); r > f.r(); r -= 5) {
               way += ValeRoads.on(f.road(), r, 0).multiply(1, 0, 1).distanceTo(ValeRoads.on(f.road(), Math.max(f.r(), r - 5), 0).multiply(1, 0, 1));
            }
            if (f.id() % 8 == 4) {
               camps = Math.max(camps, way); // the camp at the valley's mouth lies between these two
            } else {
               least = Math.min(least, way);
               most = Math.max(most, way);
            }
            sum += way;
            pairs++;
         }
      }
      check(camp >= 60, String.format("no fight and no patrol comes within %.0f blocks of a camp's middle", camp));
      check(look >= 60, String.format("nor a fight within %.0f of a lookout", look));
      check(most < 560 && least > 90 && sum / pairs > 200 && sum / pairs < 330, String.format("on foot %.0f to %.0f blocks from one to the next (up to %.0f where a camp lies between), %.0f on average", least, most, camps, sum / pairs));
      check(alike == 0 && small == 0, "no two neighbours of the same kind, 3 to 6 creatures each, more inwards");
      check(elites == 4 && ValeRules.FIGHTS.stream().filter(f -> f.foes().stream().anyMatch(x -> x.rank() == ValeRules.Rank.ELITE)).map(Fight::road).distinct().count() == 4, "one elite on each road");
      check(ValeRules.FIGHTS.stream().map(Fight::kind).distinct().count() == 6 && java.util.stream.IntStream.range(0, 4).allMatch(r -> ValeRules.FIGHTS.stream().filter(f -> f.road() == r).map(Fight::kind).distinct().count() == 6), "all six kinds on every road");
   }

   /** What is written with the world comes back the same, and a world without it begins with every fight standing. */
   private static void saved(ServerLevel level) {
      ValeHostiles.State s = new ValeHostiles.State();
      UUID a = UUID.randomUUID(), b = UUID.randomUUID();
      s.eliteBack[3] = 77;
      s.down[31] = 1234;
      s.won[31] = 1234;
      s.paid[2] = 99;
      s.by.get(31).add(a);
      s.by.get(31).add(b);
      s.owed.put(a, 5);
      ValeHostiles.State r = ValeHostiles.State.read(s.save(new CompoundTag(), level.registryAccess()), level.registryAccess()), old = ValeHostiles.State.read(new CompoundTag(), level.registryAccess());
      check(r.eliteBack[3] == 77 && r.down[31] == 1234 && r.won[31] == 1234 && r.paid[2] == 99 && r.by.get(31).equals(Set.of(a, b)) && r.owed.equals(Map.of(a, 5)), "fights won, by whom, rests and debts survive a save");
      check(Arrays.stream(old.down).allMatch(d -> d == 0) && old.owed.isEmpty(), "a world from before begins with all thirty-two standing");
   }

   private static void quiet(ServerLevel level) {
      int in = 0, wrong = 0;
      for (int x = -1600; x <= 1600; x += 20) {
         for (int z = -1600; z <= 1600; z += 20) {
            int c = ValeHostiles.country(x, z);
            double r = Math.hypot(x, z);
            in += c >= 0 ? 1 : 0;
            wrong += c >= 0 && (r < ValeRules.INNER || Land.biome(x, z) == Land.B_GREYWASTE) || c < 0 && r > 300 && r < 1400 ? 1 : 0;
         }
      }
      check(in > 15000 && wrong == 0, "the everyday life is all over the valley and the Wakewood, and neither in the castle's ground nor in the ash (" + in + " of the squares looked at)");
   }

   /** Each creature's own strength, and what is made of it: read against the ash's and the Citadel's. */
   private static void strength(ServerLevel level) {
      Map<String, double[]> seen = new LinkedHashMap<>();
      for (Foe f : foes()) {
         double[] own = own(level, f.who());
         say(String.format("strength valley %-9s %-36s own %.0f/%.1f, here %.0f/%.1f", f.rank(), f.who().id(), own[0], own[1], Math.max(own[0], f.rank().health), Math.max(own[1], f.rank().attack)));
      }
      WasteHostiles.LIFE.values().forEach(l -> l.forEach(p -> seen.putIfAbsent("ash everyday " + p.who().id(), own(level, p.who()))));
      WasteHostiles.COMPANIES.forEach(c -> List.of(c.mobs()).forEach(w -> seen.putIfAbsent("ash company " + w.id(), own(level, w))));
      List.of(WasteHostiles.ELITES).forEach(w -> seen.putIfAbsent("ash elite " + w.id(), own(level, w)));
      CitadelHostiles.SECTIONS.forEach(s -> List.of(s.mobs()).forEach(m -> seen.putIfAbsent("citadel " + m, own(level, new WasteHostiles.Who(m, net.minecraft.world.entity.EntityType.WITHER_SKELETON, "")))));
      seen.forEach((name, own) -> say(String.format("strength %-52s own %.0f/%.1f", name, own[0], own[1])));
   }

   private static double[] own(ServerLevel level, WasteHostiles.Who who) {
      if (!(WasteHostiles.create(level, who) instanceof LivingEntity e)) {
         return new double[2];
      }
      var attack = e.getAttribute(Attributes.ATTACK_DAMAGE);
      return new double[] {e.getAttributeBaseValue(Attributes.MAX_HEALTH), attack == null ? 0 : attack.getBaseValue()};
   }

   // ---- in the world

   private static void go(ServerLevel level, ServerPlayer p, double x, double z) {
      p.teleportTo(level, x, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (int) Math.floor(x), (int) Math.floor(z)) + 0.1, z, p.getYRot(), 0);
      level.getChunkSource().move(p);
   }

   private static void go(ServerLevel level, ServerPlayer p, Vec3 to) {
      level.getChunk((int) Math.floor(to.x) >> 4, (int) Math.floor(to.z) >> 4);
      go(level, p, to.x, to.z);
   }

   /** The first point of the road, going outwards, that lies so far from a fight as the crow flies. */
   private static Vec3 away(Fight f, double blocks) {
      double d = blocks;
      while (ValeRoads.flat(ValeRoads.along(f, d, 0), ValeRoads.at(f)) < blocks) {
         d += 1;
      }
      return ValeRoads.along(f, d, 0);
   }

   /** The land round a point is awake; false after a minute of waiting. */
   private static boolean awake(ServerLevel level, Vec3 at, int round) {
      if (waited == 0 && !real) {
         // with no client behind the hunter the test server makes its land only when asked
         int c = (round >> 4) + 2;
         for (int i = -c; i <= c; i++) {
            for (int j = -c; j <= c; j++) {
               level.getChunk(((int) Math.floor(at.x) >> 4) + i, ((int) Math.floor(at.z) >> 4) + j);
            }
         }
      }
      boolean ready = true;
      for (int dx = -round; dx <= round; dx += 16) {
         for (int dz = -round; dz <= round; dz += 16) {
            ready &= level.isPositionEntityTicking(BlockPos.containing(at.x + dx, 64, at.z + dz));
         }
      }
      waited = waited == 0 ? System.currentTimeMillis() : waited;
      if (ready || System.currentTimeMillis() - waited > 60000) {
         if (!ready) {
            StringBuilder map = new StringBuilder("hunter " + hunter.blockPosition().toShortString() + " in chunk " + hunter.chunkPosition() + " last section " + hunter.getLastSectionPos() + ", view " + level.getServer().getPlayerList().getViewDistance() + "/" + level.getServer().getPlayerList().getSimulationDistance() + ", players " + level.players().size() + "\n");
            for (int j = -9; j <= 9; j++) {
               for (int i = -9; i <= 9; i++) {
                  BlockPos p = hunter.blockPosition().offset(i * 16, 0, j * 16);
                  map.append(level.isPositionEntityTicking(p) ? 'E' : level.shouldTickBlocksAt(p) ? 'B' : level.getChunkSource().getChunkNow(p.getX() >> 4, p.getZ() >> 4) != null ? 'F' : '.');
               }
               map.append("\n");
            }
            say(map.toString());
            check(false, "the land at " + BlockPos.containing(at).toShortString() + " did not come awake");
         }
         waited = 0;
         return true;
      }
      return false;
   }

   private static int met, stood, near, fell, phase, since;

   private static void kill(ServerLevel level, LivingEntity e, ServerPlayer by) {
      e.invulnerableTime = 0;
      e.hurt(level.damageSources().playerAttack(by), 1e9F);
      if (e.isAlive()) {
         e.setHealth(0);
         e.die(level.damageSources().playerAttack(by));
      }
   }

   /** One fight met by a hunter who walks up, looked at, and won. */
   private static void fight(Fight f, boolean both) {
      STEPS.add((level, at) -> {
         Vec3 spot = ValeRoads.at(f);
         if (at == 0) {
            phase = 0;
            go(level, hunter, away(f, 52));
            go(level, second, both ? away(f, 54) : new Vec3(0, 0, -f.r() - 700));
            return false;
         }
         ValeRoads.Up up = ValeRoads.UP.get(f.id());
         if (phase == 0) {
            if (awake(level, spot, 32)) {
               phase = 1;
               since = at;
            }
         } else if (phase == 1) {
            if (at == since + 45 && f.kind() == Kind.AMBUSH) {
               check(up == null, f.id() + " " + f.kind() + ": the road looks empty from " + 52);
               go(level, hunter, ValeRoads.along(f, 4, 0));
               if (both) {
                  go(level, second, ValeRoads.along(f, 5, 1));
               }
            }
            int wait = f.kind() == Kind.AMBUSH ? 100 : 45;
            if (up != null && at >= since + wait || at > since + 260) {
               int want = f.kind() == Kind.DEN ? f.foes().size() - 1 : f.foes().size();
               int n = up == null ? 0 : up.ones.size();
               met += n == want ? 1 : 0;
               int bad = 0, off = 0;
               for (ValeRoads.One o : up == null ? List.<ValeRoads.One>of() : up.ones) {
                  Mob m = o.mob;
                  boolean wall = m.isInWall(), fire = m.isOnFire();
                  if (!m.isAlive() || wall || fire) {
                     bad++;
                     say("   not free: " + id(m) + " at " + m.blockPosition().toShortString() + (m.isAlive() ? "" : " dead") + (wall ? " in a wall" : "") + (fire ? " burning" : ""));
                  }
                  double way = ValeRoads.from(f, m);
                  off += way > (f.kind() == Kind.WATCHERS ? 30 : 22) ? 1 : 0;
               }
               stood += bad == 0 && n > 0 ? 1 : 0;
               near += off == 0 && n > 0 ? 1 : 0;
               StringBuilder who = new StringBuilder();
               if (up != null) {
                  up.ones.forEach(o -> who.append(String.format(" %s(%.0f off, %+.0f high)", id(o.mob).replaceAll(".*:", ""), ValeHostiles.flat(o.post == null ? null : o.mob, spot.x, spot.z), o.mob.getY() - spot.y)));
               }
               say((n == want && bad == 0 && off == 0 ? "" : "SHORT ") + f.id() + " " + ValeRules.ROADS[f.road()] + " " + f.r() + " " + f.kind() + ":" + who);
               phase = 2;
               since = at;
               if (up != null) {
                  for (ValeRoads.One o : List.copyOf(up.ones)) {
                     kill(level, o.mob, hunter);
                  }
                  // the second hunter strikes nobody: being there is enough
                  if (both) {
                     go(level, second, away(f, 20));
                  }
                  go(level, hunter, away(f, 20));
               }
            }
         } else if (phase == 2) {
            if (up != null && at > since + 25) {
               if (f.kind() == Kind.DEN && up.out && up.ones.size() == f.foes().size()) {
                  phase = 3;
               }
               if (at % 40 == 0 || phase == 3) {
                  up.ones.stream().filter(o -> !o.fallen && o.mob.isAlive()).forEach(o -> kill(level, o.mob, hunter));
               }
            }
            if (up == null || at > since + 900) {
               phase = up == null && f.kind() == Kind.DEN ? 5 : 4;
               since = at;
            }
         } else if (phase == 3) {
            phase = 2;
         } else if (at > since + 45) {
            ValeHostiles.State s = ValeHostiles.State.of(level);
            boolean ok = up == null && s.down[f.id()] != 0 && s.by.get(f.id()).contains(hunter.getUUID()) && s.by.get(f.id()).contains(second.getUUID()) == both;
            fell += ok ? 1 : 0;
            if (!ok) {
               say("   " + f.id() + ": standing " + (up != null) + ", down " + s.down[f.id()] + ", by " + s.by.get(f.id()).size());
            }
            return true;
         }
         return false;
      });
   }

   /** Once a day for each road, and back only after a day with nobody near. */
   private static void back() {
      STEPS.add((level, at) -> {
         ValeHostiles.State s = ValeHostiles.State.of(level);
         Fight f = ValeRules.FIGHTS.get(0);
         long now = level.getGameTime();
         if (at == 0) {
            // the same eight at once again: the road has paid today
            Set<UUID> me = Set.of(hunter.getUUID());
            for (int i = 0; i < 8; i++) {
               ValeRoads.won(level, ValeRules.FIGHTS.get(i), me);
            }
            check(s.owed.isEmpty(), "a road pays once a day");
            s.paid[0] = now - ValeRules.DAY;
            for (int i = 0; i < 8; i++) {
               s.won[i] = now - ValeRules.DAY + 100;
            }
            s.won[3] = now - ValeRules.DAY - 1;
            ValeRoads.won(level, f, me);
            check(s.owed.isEmpty(), "nor for eight that took longer than a day");
            ValeRoads.won(level, ValeRules.FIGHTS.get(3), me);
            check(s.owed.equals(Map.of(hunter.getUUID(), 1)), "the next day it pays again");
            s.owed.clear();
            s.owed.put(UUID.randomUUID(), 2);
            go(level, hunter, away(f, 88));
            go(level, second, new Vec3(0, 0, -2000));
            s.down[0] = now - ValeRules.DAY + 60;
         } else if (at == 30) {
            check(s.down[0] != 0, "a fight does not come back before its day is over");
         } else if (at == 120) {
            check(s.down[0] != 0 && !ValeRoads.UP.containsKey(0), "nor while a hunter is within a hundred blocks");
            check(s.owed.size() == 1, "who is not in the world is paid when next there");
            s.owed.clear();
            go(level, hunter, away(f, 118));
         } else if (at == 160) {
            check(s.down[0] == 0, "then it does");
            go(level, hunter, away(f, 60));
         } else if (at > 160 && (ValeRoads.UP.containsKey(0) || at > 1500)) {
            check(ValeRoads.UP.containsKey(0), "and stands for the next hunter");
            return true;
         }
         return false;
      });
   }

   private static int turned;

   private static void givesUp() {
      Fight f = ValeRules.FIGHTS.get(7); // the line across the King's Road
      STEPS.add((level, at) -> {
         if (at == 0) {
            ValeHostiles.State.of(level).down[7] = 0;
            go(level, hunter, away(f, 60));
            phase = 0;
            return false;
         }
         ValeRoads.Up up = ValeRoads.UP.get(7);
         if (phase == 0 && (up != null || at > 1500)) {
            check(up != null, "the line stands again");
            hunter.setGameMode(GameType.SURVIVAL);
            hunter.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 1000000, 4));
            go(level, hunter, away(f, 18));
            phase = 1;
            since = at;
         } else if (phase == 1 && at == since + 60) {
            long after = up.ones.stream().filter(o -> o.mob.getTarget() == hunter).count();
            check(after == up.ones.size(), after + " of " + up.ones.size() + " go for a hunter eighteen blocks off");
            go(level, hunter, away(f, 58));
         } else if (phase == 1 && at == since + 100) {
            long after = up.ones.stream().filter(o -> o.mob.getTarget() == hunter).count();
            check(after == 0, "none goes on after one who is " + (int) ValeRoads.from(f, hunter) + " blocks away");
         } else if (phase == 1 && at > since + 100 && at % 20 == 0) {
            boolean home = up.ones.stream().allMatch(o -> ValeHostiles.flat(o.mob, o.post.x, o.post.z) < 7);
            if (home || at > since + 1500) {
               check(home, "all are back in their places after " + (at - since - 100) / 20 + " s");
               hunter.setGameMode(GameType.CREATIVE);
               return true;
            }
         }
         return false;
      });
      // a quarrel
      Fight q = ValeRules.FIGHTS.stream().filter(x -> x.kind() == Kind.QUARREL).findFirst().get();
      STEPS.add((level, at) -> {
         ValeRoads.Up up = ValeRoads.UP.get(q.id());
         if (at == 0) {
            ValeHostiles.State.of(level).down[q.id()] = 0;
            go(level, hunter, away(q, 60));
            phase = 0;
            return false;
         }
         if (phase == 0 && (up != null || at > 1500)) {
            check(up != null, "the quarrel stands again");
            hunter.setGameMode(GameType.SURVIVAL);
            go(level, hunter, away(q, 34));
            phase = 1;
            since = at;
         } else if (phase == 1 && at == since + 100) {
            float lost = 0;
            for (ValeRoads.One o : up.ones) {
               lost += 1 - o.mob.getHealth() / o.mob.getMaxHealth();
            }
            long mine = up.ones.stream().filter(o -> o.mob.getTarget() == hunter).count();
            check(lost > 0 && mine == 0, String.format("two kinds fight each other and leave the hunter be: %.0f in 100 of one life lost in 5 s", lost * 100));
            kill(level, up.ones.get(0).mob, hunter);
         } else if (phase == 1 && at == since + 460) {
            long mine = up.ones.stream().filter(o -> !o.fallen && o.mob.getTarget() == hunter).count(), left = up.ones.stream().filter(o -> !o.fallen).count();
            check(up.turned && mine == left, "struck, they turn on the hunter: " + mine + " of " + left);
            ValeRoads.send(up);
            hunter.setGameMode(GameType.CREATIVE);
            return true;
         }
         return false;
      });
      // a patrol walks its way
      Fight p = ValeRules.FIGHTS.stream().filter(x -> x.kind() == Kind.PATROL).findFirst().get();
      double[] range = {1e9, -1e9};
      STEPS.add((level, at) -> {
         ValeRoads.Up up = ValeRoads.UP.get(p.id());
         if (at == 0) {
            ValeHostiles.State.of(level).down[p.id()] = 0;
            go(level, hunter, away(p, 62));
            phase = 0;
            return false;
         }
         if (phase == 0 && (up != null || at > 1500)) {
            check(up != null, "the patrol stands again");
            phase = 1;
            since = at;
         } else if (phase == 1) {
            Mob m = up.ones.get(0).mob;
            double r = Math.hypot(m.getX(), m.getZ());
            range[0] = Math.min(range[0], r);
            range[1] = Math.max(range[1], r);
            if (at > since + 3000) {
               check(range[1] - range[0] > 40, String.format("in 150 s a patrol has walked between %.0f and %.0f of its road, %d turns on", range[0], range[1], up.way));
               ValeRoads.send(up);
               return true;
            }
         }
         return false;
      });
   }

   // ---- the everyday life

   private static final List<double[]> RATES = new ArrayList<>();

   private static void life(ServerLevel level) {
      double[][] places = {{0, 1250}, {1, 760}, {2, 660}, {3, 1120}, {0, 545}};
      for (int i = 0; i < places.length; i++) {
         Vec3 at = ValeRoads.on((int) places[i][0], places[i][1], 14);
         meets(at, false, i == 0 ? 24000 : 12000);
      }
      meets(ValeRoads.on(1, 760, 14), true, 12000);
      STEPS.add((l, t0) -> {
         double day = 0, n = 0;
         for (int i = 0; i < places.length; i++) {
            day += RATES.get(i)[0] / 20;
            n += RATES.get(i)[1];
         }
         double night = RATES.getLast()[0] / 20 / Math.max(1, RATES.getLast()[1]);
         check(n > 0 && day / n > 26 && day / n < 62, String.format("by day a meeting every %.0f s, by night every %.0f s, over %.0f minutes", day / n, night, (day + RATES.getLast()[0] / 20) / 60));
         l.setDayTime(3000);
         l.updateSkyBrightness();
         return true;
      });
      // two together: one meeting for both, and more of them at once
      STEPS.add((l, t0) -> {
         Vec3 at = ValeRoads.on(1, 760, 14);
         if (t0 == 0) {
            go(l, hunter, at);
            go(l, second, at.add(6, 0, 0));
            return false;
         }
         if (t0 == 40) {
            List<ServerPlayer> all = ValeHostiles.hunters(l);
            int a = ValeHostiles.party(all, all.get(0)), b = ValeHostiles.party(all, all.get(1));
            check(a == 2 && b == 0, "two who keep together are one party for the meetings (" + a + ", " + b + ")");
            go(l, second, at.add(400, 0, 0));
            all = ValeHostiles.hunters(l);
            check(ValeHostiles.party(all, all.get(0)) == 1 && ValeHostiles.party(all, all.get(1)) == 1, "and two once they part");
            go(l, second, new Vec3(0, 0, -2000));
            return true;
         }
         return false;
      });
      // quiet
      int[] look = ValleyPaths.LOOKOUTS[2];
      STEPS.add((l, t0) -> {
         if (t0 == 0) {
            go(l, hunter, new Vec3(look[0], 0, look[1]));
            phase = 0;
            return false;
         }
         if (phase == 0 && awake(l, hunter.position(), 48)) {
            phase = 1;
            since = t0;
         }
         if (phase != 1 || t0 < since + 260) {
            return false;
         }
         check(ValeHostiles.looking(hunter), "who stands still at a lookout is looking");
         int n = 0;
         for (int i = 0; i < 400; i++) {
            n += ValeHostiles.cover(l, hunter, l.random) == null ? 0 : 1;
         }
         check(n == 0, "nothing comes there: " + n + " of 400 tries");
         go(l, hunter, new Vec3(look[0] + 6, 0, look[1]));
         return true;
      });
      STEPS.add((l, t0) -> {
         if (t0 < 25) {
            return false;
         }
         int n = 0;
         for (int i = 0; i < 400; i++) {
            n += ValeHostiles.cover(l, hunter, l.random) == null ? 0 : 1;
         }
         check(!ValeHostiles.looking(hunter) && n > 0, "one step on it is over: " + n + " of 400 tries find cover");
         return true;
      });
      for (Vec3 at : List.of(new Vec3(ValleyPaths.FOOT_X, 0, ValleyPaths.FOOT_Z), new Vec3(Camps.ALL.stream().filter(c -> c.name().equals("frost-mouth")).findFirst().get().x(), 0, Camps.ALL.stream().filter(c -> c.name().equals("frost-mouth")).findFirst().get().z()))) {
         STEPS.add((l, t0) -> {
            if (t0 == 0) {
               go(l, hunter, at);
            }
            if (t0 < 5 || !awake(l, hunter.position(), 48)) {
               return false;
            }
            int n = 0;
            for (int i = 0; i < 400; i++) {
               BlockPos p = ValeHostiles.cover(l, hunter, l.random);
               n += p != null && (ValeHostiles.toCamp(p.getX(), p.getZ()) < ValeRules.QUIET_CAMP || ValeHostiles.toFoot(p.getX(), p.getZ()) < ValeRules.QUIET_FOOT) ? 1 : 0;
            }
            check(n == 0, "none of 400 tries at " + BlockPos.containing(at).toShortString() + " comes near the causeway's foot or a camp");
            return true;
         });
      }
      // the places have guards of their own: nothing of the everyday comes out in them, and what strays in turns back or is gone
      for (WasteSite place : Places.INNER) {
         double edge = place.reach + place.clearing();
         Vec3 middle = new Vec3(place.x, 0, place.z), road = new Vec3(place.x + edge + 24, 0, place.z);
         Mob[] strays = new Mob[2];
         STEPS.add((l, t0) -> {
            if (t0 == 0) {
               go(l, hunter, road);
               phase = 0;
            }
            if (t0 < 5 || phase == 0 && !awake(l, hunter.position(), 64)) {
               return false;
            }
            if (phase == 0) {
               int in = 0, out = 0, asked = 0;
               for (int i = 0; i < 400; i++) {
                  BlockPos p = ValeHostiles.cover(l, hunter, l.random);
                  in += p != null && ValeHostiles.toPlace(p.getX(), p.getZ()) < ValeRules.QUIET_PLACE ? 1 : 0;
                  out += p != null ? 1 : 0;
               }
               for (int i = 0; i < 40; i++) {
                  double a = l.random.nextDouble() * Math.PI * 2, d = l.random.nextDouble() * (edge - 6);
                  int x = (int) (place.x + d * Math.cos(a)), z = (int) (place.z + d * Math.sin(a));
                  asked += ValeHostiles.life(l, new BlockPos(x, l.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), z), hunter, 4);
               }
               check(in == 0 && out > 0, place.name + ": of 400 tries beside it " + out + " find cover, " + in + " of them in it or at its edge");
               check(asked == 0, place.name + ": asked for in its midst, " + asked + " of the everyday stand up in 40 tries");
               ValeHostiles.OUT.forEach(Entity::discard);
               ValeHostiles.OUT.clear();
               for (int i = 0; i < 2; i++) {
                  Foe foe = ValeRules.LIFE.get(0).get(0).foe();
                  strays[i] = (Mob) WasteHostiles.create(l, foe.who());
                  double x = place.x + edge - (i == 0 ? 3 : ValeRules.QUIET_DEEP + 5);
                  strays[i].setPos(x, l.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (int) Math.floor(x), place.z) + 0.1, place.z + 0.5);
                  ValeHostiles.enter(l, strays[i], foe, ValeHostiles.LIFE, false);
                  ValeHostiles.OUT.add(strays[i]);
                  strays[i].setTarget(hunter);
               }
               phase = 1;
               since = t0;
               return false;
            }
            if (t0 < since + 200) {
               return false;
            }
            check(strays[1].isRemoved(), place.name + ": one that got deep into it is gone");
            check(strays[0].isRemoved() || ValeHostiles.toPlace(strays[0].getX(), strays[0].getZ()) >= 0,
                  place.name + ": one that strayed over its edge has turned back" + (strays[0].isRemoved() ? " (gone)" : String.format(", %.0f blocks off", ValeHostiles.toPlace(strays[0].getX(), strays[0].getZ()))));
            strays[0].discard();
            go(l, hunter, middle);
            int before = ValeHostiles.OUT.size();
            for (int i = 0; i < 100; i++) {
               ValeHostiles.meet(l, hunter, 1);
            }
            check(ValeHostiles.OUT.size() == before, place.name + ": a hunter in it meets nothing of the everyday in 100 turns");
            return true;
         });
      }
      // after the ending
      STEPS.add((l, t0) -> {
         if (t0 == 0) {
            go(l, hunter, ValeRoads.on(1, 760, 14));
            Clears.of(l).rest = true;
            return false;
         }
         if (t0 < 5 || !awake(l, hunter.position(), 48)) {
            return false;
         }
         Set<String> kinds = new HashSet<>();
         int calm = 0, fierce = 0;
         for (int i = 0; i < 300; i++) {
            ValeHostiles.OUT.forEach(Entity::discard);
            ValeHostiles.meet(l, hunter, 1);
            fierce += (int) ValeHostiles.OUT.stream().filter(m -> !m.isRemoved()).count();
            List<Entity> all = new ArrayList<>();
            l.getAllEntities().forEach(all::add);
            for (Entity e : all) {
               if (e != null && e.getTags().contains(ValeHostiles.CALM)) {
                  calm++;
                  kinds.add(id(e));
                  e.discard();
               }
            }
         }
         check(calm > 0 && fierce == 0, "after the ending nothing fights by day: " + fierce + " monsters, " + calm + " others (" + String.join(", ", kinds) + ")");
         l.setDayTime(18000);
         l.updateSkyBrightness();
         for (int i = 0; i < 100; i++) {
            ValeHostiles.meet(l, hunter, 1);
         }
         long n = ValeHostiles.OUT.stream().filter(Entity::isAlive).count();
         check(n > 0 && n <= ValeRules.LIFE_ONE, "the nights stay as they are: " + n + " at once, no more than " + ValeRules.LIFE_ONE);
         Clears.of(l).rest = false;
         l.setDayTime(3000);
         l.updateSkyBrightness();
         ValeHostiles.meet(l, hunter, 2);
         for (int i = 0; i < 200; i++) {
            ValeHostiles.meet(l, hunter, 2);
         }
         n = ValeHostiles.OUT.stream().filter(Entity::isAlive).count();
         check(n > ValeRules.LIFE_ONE && n <= ValeRules.LIFE_PARTY, n + " at once round a party, no more than " + ValeRules.LIFE_PARTY);
         return true;
      });
   }

   /** A hunter walks up and down for a while; what comes is counted, looked at and sent away. */
   private static void meets(Vec3 at, boolean night, int ticks) {
      Set<Mob> seen = new HashSet<>();
      double[] n = new double[4]; // meetings, creatures, seen at once, too near
      STEPS.add((level, t0) -> {
         if (t0 == 0) {
            level.setDayTime(night ? 18000 : 3000);
            ValeRoads.UP.values().stream().toList().forEach(ValeRoads::send);
            Arrays.fill(ValeHostiles.State.of(level).down, level.getGameTime());
            go(level, hunter, at);
            phase = 0;
            return false;
         }
         if (phase == 0) {
            if (awake(level, at, 48)) {
               phase = 1;
               since = t0;
            }
            return false;
         }
         if (t0 % 40 == 0) {
            hunter.setYRot(level.random.nextFloat() * 360);
            hunter.setYHeadRot(hunter.getYRot());
         }
         List<Mob> fresh = ValeHostiles.OUT.stream().filter(seen::add).toList();
         if (!fresh.isEmpty()) {
            n[0]++;
            n[1] += fresh.size();
            for (Mob m : fresh) {
               n[3] += ValeHostiles.flat(m, hunter.getX(), hunter.getZ()) < ValeRules.FROM - 5 ? 1 : 0;
            }
         }
         if (t0 % 20 == 0) {
            seen.stream().filter(m -> !m.isRemoved() && m.tickCount > 200).forEach(Entity::discard);
         }
         if (t0 >= since + ticks) {
            RATES.add(new double[] {ticks, n[0]});
            say(String.format("%s at %s: %.0f meetings in %d s, %.1f creatures each", night ? "night" : "day", BlockPos.containing(at).toShortString(), n[0], ticks / 20, n[1] / Math.max(1, n[0])));
            if (n[3] > 0) {
               check(false, n[3] + " came out too near");
            }
            seen.forEach(Entity::discard);
            return true;
         }
         return false;
      });
   }

   /** Each road walked from the forest's foot to the castle's meadow by day, whatever comes brought down after a few seconds: how long one walks with nothing happening. */
   private static void walked() {
      for (int road = 0; road < 4; road++) {
         int way = road;
         double[] w = {1550, 0, 0, 0, 0, 0}; // where, ticks, since something happened, the longest of that, meetings, fights
         Set<Object> seen = new HashSet<>();
         STEPS.add((level, t0) -> {
            if (t0 == 0) {
               level.setDayTime(3000);
               Arrays.fill(ValeHostiles.State.of(level).down, 0);
               ValeRoads.UP.values().stream().toList().forEach(ValeRoads::send);
               phase = -1;
            }
            Vec3 here = ValeRoads.on(way, w[0], 0);
            if (t0 % 40 == 0) {
               for (int i = -4; i <= 4; i++) {
                  for (int j = -4; j <= 4; j++) {
                     level.getChunk(((int) Math.floor(here.x) >> 4) + i, ((int) Math.floor(here.z) >> 4) + j);
                  }
               }
            }
            Vec3 next = ValeRoads.on(way, w[0] - 0.5, 0);
            double each = ValeRoads.flat(here, next) * 2;
            w[0] -= 5.0 / 20 / Math.max(1, each); // between walking (4.3 a second) and running (5.6)
            hunter.teleportTo(level, next.x, next.y, next.z, (float) Math.toDegrees(Math.atan2(here.x - next.x, next.z - here.z)), 0);
            level.getChunkSource().move(hunter);
            w[1]++;
            boolean fresh = false;
            for (Mob m : ValeHostiles.OUT) {
               if (seen.add(m)) {
                  fresh = true;
               } else if (m.tickCount > 120) {
                  m.discard();
               }
            }
            w[4] += fresh ? 1 : 0;
            for (ValeRoads.Up up : List.copyOf(ValeRoads.UP.values())) {
               if (ValeHostiles.flat(hunter, ValeRoads.at(up.fight).x, ValeRoads.at(up.fight).z) < 30 && seen.add(up)) {
                  fresh = true;
                  w[5]++;
               }
               if (seen.contains(up) && t0 % 40 == 0) {
                  up.ones.stream().filter(o -> !o.fallen && o.mob.isAlive()).forEach(o -> kill(level, o.mob, hunter));
               }
            }
            w[2] = fresh ? 0 : w[2] + 1;
            w[3] = Math.max(w[3], w[2]);
            if (w[0] > 380) {
               return false;
            }
            check(w[5] == 8, String.format("%s Road walked in %.1f minutes without the fighting: %.0f of 8 fights and %.0f meetings, at most %.0f s with nothing", ValeRules.ROADS[way], w[1] / 1200, w[5], w[4], w[3] / 20));
            return true;
         });
      }
   }

   /** What a second of it costs with a fight standing and the wood full. */
   private static void cost() {
      STEPS.add((level, at) -> {
         List<ServerPlayer> hunters = ValeHostiles.hunters(level);
         for (int i = 0; i < 2000; i++) {
            ValeRoads.second(level, hunters);
         }
         long from = System.nanoTime();
         for (int i = 0; i < 5000; i++) {
            ValeRoads.second(level, hunters);
         }
         double fights = (System.nanoTime() - from) / 5000e3;
         from = System.nanoTime();
         for (int i = 0; i < 500; i++) {
            ValeHostiles.cover(level, hunter, level.random);
         }
         double cover = (System.nanoTime() - from) / 500e3;
         check(fights < 500, String.format("our own work: %.0f microseconds a second for the fights, %.0f for a look for cover (at most 16 in ten seconds); a tick has 50,000", fights, cover));
         ValeHostiles.State s = ValeHostiles.State.of(level);
         s.by.get(9).add(MARK);
         s.down[9] = level.getGameTime();
         s.owed.put(MARK, 4);
         s.setDirty();
         return true;
      });
   }

   // ---- pictures

   private static double tick(MinecraftServer server) {
      return Arrays.stream(server.getTickTimesNanos()).average().orElse(0) / 1e6;
   }

   /** Each kind of fight once: as one comes up to it, and in the middle of it. */
   private static void pictures() {
      int[] fights = Arrays.stream(System.getProperty("hollowcrown.vale.fights", "7,5,8,4,6,14,21,31,29,13").split(",")).mapToInt(Integer::parseInt).toArray();
      for (int id : fights) {
         Fight f = ValeRules.FIGHTS.get(id);
         String name = "vale-" + f.id() + "-" + ValeRules.ROADS[f.road()] + "-" + f.kind().name().toLowerCase(java.util.Locale.ROOT);
         STEPS.add((level, at) -> {
            Vec3 spot = ValeRoads.at(f);
            if (at == 0) {
               hunter.setGameMode(GameType.CREATIVE);
               hunter.getAbilities().flying = false;
               go(level, hunter, away(f, 60));
               face(level, spot);
               phase = 0;
               return false;
            }
            if (phase == 0) {
               if (at > 200 && awake(level, spot, 32) && (f.kind() == Kind.AMBUSH || ValeRoads.UP.containsKey(id) || at > 1500)) {
                  say(String.format("picture %s: before, %.1f ms a tick, %d frames a second", name, tick(level.getServer()), com.hollowcrown.client.ValePictures.fps()));
                  go(level, hunter, f.kind() == Kind.AMBUSH ? ValeRoads.along(f, 3, 0) : away(f, 25));
                  face(level, spot);
                  phase = 1;
                  since = at;
               }
            } else if (phase == 1 && at == since + (f.kind() == Kind.AMBUSH ? 50 : 160)) {
               ValeRoads.Up up = ValeRoads.UP.get(id);
               if (up != null) {
                  camera(level, up, name + "-1");
                  up.ones.forEach(o -> say(String.format("   %s level %d health %.0f attack %.0f at %s, %+.0f high", id(o.mob), level(o.mob), o.mob.getMaxHealth(), o.mob.getAttribute(Attributes.ATTACK_DAMAGE) == null ? 0 : o.mob.getAttributeValue(Attributes.ATTACK_DAMAGE), o.mob.blockPosition().toShortString(), o.mob.getY() - spot.y)));
               }
            } else if (phase == 1 && at == since + (f.kind() == Kind.AMBUSH ? 62 : 180)) {
               hunter.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 100000, 4, false, false));
               hunter.setGameMode(GameType.SURVIVAL);
               if (f.kind() == Kind.DEN && ValeRoads.UP.containsKey(id)) {
                  kill(level, ValeRoads.UP.get(id).ones.get(0).mob, hunter);
               }
               go(level, hunter, f.kind() == Kind.AMBUSH ? ValeRoads.along(f, 3, 0) : away(f, 13));
               face(level, spot);
               since = at;
               phase = 2;
            } else if (phase == 2 && at < since + 100 && at % 20 == 0 && ValeRoads.UP.containsKey(id)) {
               ValeRoads.UP.get(id).ones.stream().filter(o -> !o.fallen).map(o -> o.mob).min(java.util.Comparator.comparingDouble(m -> m.distanceToSqr(hunter))).ifPresent(m -> face(level, m.getEyePosition()));
            } else if (phase == 2 && at == since + 105) {
               say(String.format("picture %s: in the fight, %.1f ms a tick, %d frames a second, %d of ours within %d, %d after the hunter", name, tick(level.getServer()), com.hollowcrown.client.ValePictures.fps(),
                     ValeHostiles.about(hunter.getX(), hunter.getZ()), ValeRules.MOST_REACH, ValeRoads.UP.containsKey(id) ? ValeRoads.UP.get(id).ones.stream().filter(o -> !o.fallen && o.mob.getTarget() == hunter).count() : 0));
               if (ValeRoads.UP.containsKey(id)) {
                  camera(level, ValeRoads.UP.get(id), name + "-2");
               }
            } else if (phase == 2 && at > since + 125) {
               hunter.setGameMode(GameType.CREATIVE);
               if (ValeRoads.UP.containsKey(id)) {
                  ValeRoads.send(ValeRoads.UP.get(id));
               }
               ValeHostiles.OUT.forEach(Entity::discard);
               return true;
            }
            return false;
         });
      }
      sun();
   }

   /** The level Solo Leveling has given it. */
   private static int level(Entity e) {
      try {
         return (int) Class.forName("com.sololeveling.Mobs").getMethod("level", Entity.class).invoke(null, e);
      } catch (ReflectiveOperationException none) {
         return 0;
      }
   }

   /** A picture from the air, where the most of a fight can be seen, not in the tall grass nor behind a tree. */
   private static void camera(ServerLevel level, ValeRoads.Up up, String name) {
      List<Mob> mobs = up.ones.stream().filter(o -> !o.fallen && o.mob.isAlive()).map(o -> o.mob).toList();
      if (mobs.isEmpty()) {
         return;
      }
      Vec3 middle = mobs.stream().map(Entity::getEyePosition).reduce(Vec3.ZERO, Vec3::add).scale(1.0 / mobs.size()), best = null;
      double most = -1e9;
      for (int i = 0; i < 24 * 4 * 3; i++) {
         double turn = Math.toRadians(i % 24 * 15), far = 5 + i / 24 % 4 * 3, high = 1.5 + i / 96 * 2;
         Vec3 at = middle.add(Math.cos(turn) * far, high, Math.sin(turn) * far);
         if (!level.noCollision(new net.minecraft.world.phys.AABB(at, at).inflate(0.4)) || !level.getBlockState(BlockPos.containing(at)).isAir()) {
            continue;
         }
         double seen = -far * 0.05 - high * 0.05;
         for (Mob m : mobs) {
            for (double part : new double[] {0.3, 0.9}) {
               seen += level.clip(new net.minecraft.world.level.ClipContext(at, m.position().add(0, m.getBbHeight() * part, 0), net.minecraft.world.level.ClipContext.Block.OUTLINE, net.minecraft.world.level.ClipContext.Fluid.NONE, hunter)).getType() == net.minecraft.world.phys.HitResult.Type.MISS ? 1 : 0;
            }
         }
         if (seen > most) {
            most = seen;
            best = at;
         }
      }
      if (best != null) {
         com.hollowcrown.client.ValePictures.take(name, best, middle);
      }
   }

   private static void face(ServerLevel level, Vec3 to) {
      Vec3 d = to.subtract(hunter.getEyePosition());
      hunter.teleportTo(level, hunter.getX(), hunter.getY(), hunter.getZ(), (float) Math.toDegrees(Math.atan2(-d.x, d.z)), (float) -Math.toDegrees(Math.atan2(d.y, Math.hypot(d.x, d.z))));
   }

   /** Every kind under the noon sky: none burns, none vanishes, and what its level makes of it. */
   private static void sun() {
      Map<Foe, Mob> up = new LinkedHashMap<>();
      STEPS.add((level, at) -> {
         Vec3 spot = ValeRoads.on(0, 545, 40);
         if (at == 0) {
            level.setDayTime(6000);
            go(level, hunter, spot);
            return false;
         }
         if (at == 1) {
            waited = 0;
         }
         if (up.isEmpty()) {
            if (awake(level, spot, 32)) {
               int i = 0;
               for (Foe foe : foes()) {
                  if (WasteHostiles.create(level, foe.who()) instanceof Mob m) {
                     int x = (int) spot.x + (i % 6 - 3) * 7, z = (int) spot.z + (i / 6 - 3) * 7;
                     m.moveTo(x + 0.5, level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z) + 0.1, z + 0.5);
                     m.setNoAi(true);
                     if (ValeHostiles.enter(level, m, foe, ValeHostiles.LIFE, true)) {
                        up.put(foe, m);
                     }
                  }
                  i++;
               }
               since = at;
            }
            return false;
         }
         if (at < since + 80) {
            return false;
         }
         int bad = 0;
         for (var e : up.entrySet()) {
            Mob m = e.getValue();
            say(String.format("   in the world: %-9s %-36s level %3d health %.0f attack %.0f", e.getKey().rank(), id(m), level(m), m.getMaxHealth(), m.getAttribute(Attributes.ATTACK_DAMAGE) == null ? 0 : m.getAttributeValue(Attributes.ATTACK_DAMAGE)));
            if (m.isRemoved() || !m.isAlive() || m.isOnFire()) {
               bad++;
               say("   " + id(m) + (m.isRemoved() ? " is gone" : m.isAlive() ? " burns" : " is dead"));
            }
            m.discard();
         }
         check(up.size() == foes().size() && bad == 0, bad + " of " + up.size() + " kinds burn or vanish under the noon sky");
         return true;
      });
   }
}
