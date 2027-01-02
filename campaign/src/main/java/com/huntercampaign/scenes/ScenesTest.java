package com.huntercampaign.scenes;

import com.huntercampaign.Campaign;
import com.huntercampaign.Company;
import com.huntercampaign.Fields;
import com.huntercampaign.Ruddock;
import com.huntercampaign.Steps;
import com.huntercampaign.Story;
import com.huntercampaign.Talk;
import com.huntercampaign.Tess;
import com.huntercampaign.foes.Foe;
import com.huntercampaign.foes.Foes;
import com.huntercampaign.people.Folk;
import com.huntercampaign.people.People;
import com.huntercampaign.places.Spots;
import com.mojang.authlib.GameProfile;
import com.sololeveling.Sys;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * Chapter 1 from its first step to its last with a hunter moved by hand, three times: once for each answer of scene 10, each with
 * other ways, other falls and other side stories. :campaign:runFieldServer -Pfield=scenes, "[field scenes]" in the log.
 */
@EventBusSubscriber(modid = Campaign.MODID)
@GameTestHolder("hunter_scenes")
public final class ScenesTest {
   /** In the real places: on a flat field (-Pfield=scenesreal), or in the land of seed 3220 (:campaign:runViewsClient -Pviews=scenesland -Pdir=land, which opens the world). */
   private static final boolean LAND = System.getProperty("huntercampaign.views", "").equals("scenesland"), WATCH = System.getProperty("huntercampaign.field", "").equals("sceneswatch"),
      SEQUENCE = System.getProperty("huntercampaign.field", "").startsWith("sequence"), REAL = LAND || WATCH || SEQUENCE || System.getProperty("huntercampaign.field", "").equals("scenesreal");
   private static final boolean ON = !SEQUENCE && (REAL || Fields.on("scenes")); // the sequence (chapters/SequenceTest) moves this hunter itself
   private static final String NAME = LAND ? "scenes land" : WATCH ? "scenes watch" : REAL ? "scenes real" : "scenes";
   /** Only these runs, by name; empty: all. */
   private static final String ONLY = System.getProperty("huntercampaign.runs", "");

   private static final class Hunter extends FakePlayer {
      Hunter(ServerLevel level, String name) {
         super(level, new GameProfile(UUID.nameUUIDFromBytes(name.getBytes()), name));
      }

      @Override
      public void teleportTo(double x, double y, double z) {
         this.setPos(x, y, z);
      }

      @Override
      public void teleportTo(ServerLevel to, double x, double y, double z, float yaw, float pitch) { // chapter 2 takes them along so
         this.setPos(x, y, z);
         this.setYRot(yaw);
         this.setXRot(pitch);
      }

      @Override
      public void die(DamageSource source) {
         net.neoforged.neoforge.common.CommonHooks.onLivingDeath(this, source);
      }

      @Override
      public boolean isInvulnerableTo(DamageSource source) {
         return false;
      }
   }

   /** One time through: what is answered (talk node to answer), which way in, and what goes wrong on the way. */
   private record Run(String name, String end, String cold, String weapon, boolean skips, boolean leaves, Map<String, Integer> answers) {
   }

   private static final List<Run> RUNS = List.of(
      new Run("work", "work", "friend", "sword", false, true, Map.of("you", 0, "halt", 0, "asked", 1, "back", 0, "where", 0)),
      new Run("town", "town", "sneaked", "bow", true, false, Map.of("you", 1, "stands", 2, "asked", 0, "back", 0, "where", 0)),
      new Run("walk", "walk", "beaten", "shield", false, false, Map.of("you", 2, "halt", 1, "week", 1, "asked", 1, "back", 1, "where", 0)));
   private static ServerLevel level;
   private static Hunter hunter;
   private static Run run;
   private static int at = -1, passed, failed, inStep, tick, talked, leftAt, fell;
   private static String step = "";
   private static boolean started;
   public static boolean finished;
   private static final Set<String> SEEN = new HashSet<>();
   private static final Map<String, Object> KEPT = new HashMap<>();
   private static final List<String> TIMES = new ArrayList<>();

   private ScenesTest() {
   }

   @GameTest(templateNamespace = "solo_leveling", template = "selftest", timeoutTicks = 400000)
   @PrefixGameTestTemplate(false)
   public static void scenes(GameTestHelper helper) {
      helper.succeedWhen(() -> {
         if (ON && !finished) {
            throw new GameTestAssertException("the test has not finished");
         }
      });
   }

   private static void check(String what, boolean good) {
      if (good) {
         passed++;
      } else {
         failed++;
      }
      Campaign.LOG.info("[field " + NAME + "] {} {}: {}", good ? "ok  " : "FAIL", run == null ? "before" : run.name, what);
   }

   @SubscribeEvent
   public static void onTick(ServerTickEvent.Post event) {
      if (!ON || finished) {
         return;
      }
      if (!started) {
         if (event.getServer().getTickCount() < 40) {
            return;
         }
         started = true;
         level = event.getServer().overworld();
         level.getServer().setDifficulty(net.minecraft.world.Difficulty.NORMAL, true);
         if (REAL) {
            return;
         }
         BlockPos zero = Fields.origin("scenes");
         for (int x = -280; x <= 64; x += 16) {
            for (int z = -48; z <= 208; z += 16) {
               if (x >= -32 || z >= -16 && z <= 16) {
                  level.setChunkForced(zero.getX() + x >> 4, zero.getZ() + z >> 4, true);
               }
            }
         }
         return;
      }
      if (event.getServer().getTickCount() < 120) {
         return;
      }
      try {
         if (REAL && !ready) {
            lay();
            return;
         }
         if (REAL && !LAND && !watched) { // first the guards alone, who walk their rounds whether anybody looks or not
            guards();
            return;
         }
         if (hunter == null) {
            next();
         } else {
            one();
         }
      } catch (RuntimeException e) {
         Campaign.LOG.error("[field " + NAME + "] broke at {} / {}", step, beat(), e);
         check("nothing breaks (" + step + " / " + beat() + ")", false);
         end();
      }
   }

   // ---------------------------------------------------------------- a run

   private static void next() {
      if (++at == 0) {
         List<String> faults = new ArrayList<>(Talk.faults());
         faults.addAll(Lines.faults());
         faults.forEach(fault -> Campaign.LOG.info("[field " + NAME + "] talk: {}", fault));
         check("the talks are whole", faults.isEmpty());
         for (Scene scene : Scene.ALL.values()) {
            check(scene.step + " has its marks (" + scene.marks() + ", " + scene.beats.size() + " beats)", scene.marks().stream().distinct().count() == scene.marks().size());
         }
      }
      while (at < RUNS.size() && !ONLY.isEmpty() && !ONLY.contains(RUNS.get(at).name)) {
         at++;
      }
      if (at >= RUNS.size()) {
         Campaign.LOG.info("[field " + NAME + "] {}: {} passed, {} failed", failed == 0 ? "PASSED" : "FAILED", passed, failed);
         finished = true;
         return;
      }
      run = RUNS.get(at);
      if (REAL) {
         again();
      } else {
         Ground.build(level, Fields.origin("scenes"));
      }
      level.getEntitiesOfClass(Folk.class, all()).forEach(Entity::discard);
      hunter = new Hunter(level, "Scenes" + run.name);
      try {
         var spare = ServerPlayer.class.getDeclaredField("spawnInvulnerableTime");
         spare.setAccessible(true);
         spare.setInt(hunter, 0);
      } catch (ReflectiveOperationException e) {
         throw new IllegalStateException(e);
      }
      hunter.setPos(Spots.get(level, "road.cart").at());
      for (int i = 0; i < 6; i++) { // as the whole pack gives them
         hunter.getInventory().setItem(i, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.BOOK));
      }
      level.addNewPlayer(hunter);
      hunter.setGameMode(GameType.SURVIVAL);
      Sys.applyAttributes(hunter);
      hunter.setHealth(hunter.getMaxHealth());
      way = null;
      no.clear();
      Cast.SET_DOWN.clear();
      Stage.TESTED.add(hunter.getUUID());
      tick = inStep = talked = fell = 0;
      leftAt = 0;
      step = "";
      SEEN.clear();
      KEPT.clear();
      TEN.clear();
      GONE.clear();
      TIMES.clear();
      Steps.begin(hunter);
      check("the story begins with the cart", Steps.now(hunter).equals("cart"));
   }

   private static PitWatch watch;
   private static boolean watched;

   /** The System's hunts and gates wait near the story and come in the open land. */
   private static void calls() {
      var data = Sys.data(hunter);
      long now = level.getGameTime(), hunt = data.time("hunt.next"), gate = data.time("gate.next");
      Vec3 was = hunter.position();
      int ticks = hunter.tickCount;
      hunter.tickCount = 50;
      data.time("hunt.next", now);
      data.time("gate.next", now);
      com.huntercampaign.places.Calls.onTick(new net.neoforged.neoforge.event.tick.PlayerTickEvent.Post(hunter));
      check("no hunt and no gate is called where the story is", data.time("hunt.next") > now + 100 && data.time("gate.next") > now + 100);
      data.time("hunt.next", now);
      hunter.setPos(was.add(4000.0, 0.0, 4000.0));
      if (!Talk.talking(hunter) && (Stage.of(hunter) == null || !Stage.of(hunter).bare())) {
         com.huntercampaign.places.Calls.onTick(new net.neoforged.neoforge.event.tick.PlayerTickEvent.Post(hunter));
         KEPT.put("calls far", null);
         check("but far from it the System calls as ever", data.time("hunt.next") == now);
      }
      hunter.setPos(was);
      hunter.tickCount = ticks;
      data.time("hunt.next", hunt);
      data.time("gate.next", gate);
   }

   private static void guards() {
      if (watch == null) {
         hunter = new Hunter(level, "Sceneswatch");
         hunter.setPos(Spots.get(level, "pit.cage").at().add(-30.0, 70.0, -12.0));
         level.addNewPlayer(hunter);
         hunter.setGameMode(GameType.SURVIVAL);
         watch = new PitWatch(level, hunter, WATCH ? 4 : 1);
      }
      level.getChunkSource().move(hunter);
      if (watch.tick()) {
         check("the guards are at their next posts before the next whistle (" + watch.ended + " of " + watch.ways + ")", watch.ways > 0 && watch.ended == watch.ways);
         check("and they walk there, nobody jumps (" + watch.jumped + " jumps)", watch.jumped == 0);
         watched = true;
         hunter.discard();
         level.removePlayerImmediately(hunter, Entity.RemovalReason.DISCARDED);
         hunter = null;
         finished = WATCH;
      }
   }

   private static boolean ready;
   private static int laid;
   private static final Map<BlockPos, net.minecraft.world.level.block.state.BlockState> HOUSE = new HashMap<>();

   /** The real places, one a tick: town, road, Pit. */
   private static void lay() {
      BlockPos town = LAND ? com.huntercampaign.places.Town.origin : Fields.origin("scenes");
      long began = System.nanoTime();
      switch (laid++) {
         case 0 -> {
            for (int x = town.getX() - 224 >> 4; x <= town.getX() + 208 >> 4; x++) {
               for (int z = town.getZ() - 432 >> 4; z <= town.getZ() + 208 >> 4; z++) {
                  level.setChunkForced(x, z, true);
                  level.getChunk(x, z);
               }
            }
         }
         case 1 -> {
            if (!LAND) {
               com.huntercampaign.places.Town.origin = town;
               BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
               for (int x = -210; x <= 196; x++) {
                  for (int z = -262; z <= 184; z++) {
                     for (int y = 244; y <= 249; y++) {
                        level.setBlock(p.set(town.getX() + x, y, town.getZ() + z), (y == 249 ? Blocks.GRASS_BLOCK : Blocks.DIRT).defaultBlockState(), 2 | 16);
                     }
                  }
               }
            }
         }
         case 2 -> com.huntercampaign.places.Places.ALL.get("town").build(level);
         case 3 -> com.huntercampaign.places.Places.ALL.get("road").build(level);
         case 4 -> pit();
         default -> {
            BlockPos bed = BlockPos.containing(Spots.get(level, "town.posthouse.bed").at());
            for (BlockPos q : BlockPos.betweenClosed(bed.offset(-14, -2, -14), bed.offset(14, 10, 14))) {
               HOUSE.put(q.immutable(), level.getBlockState(q));
            }
            List<String> want = List.of("road.cart", "road.ditch", "road.load", "road.tess", "road.hill", "road.pitbend", "town.gate", "town.square", "town.founders", "town.sign", "town.smithy", "town.bellpost", "town.posthouse.door", "town.posthouse.bed", "town.posthouse.board", "town.inn", "town.toll",
               "town.streetend", "town.table.1", "town.table.14", "pit.road", "pit.rim", "pit.gate", "pit.drain", "pit.crane", "pit.shed", "pit.cage", "pit.cage.door", "pit.weigher", "pit.ledger", "pit.ruddock", "pit.wake");
            List<String> missing = want.stream().filter(one -> Spots.get(level, one) == null).toList();
            check("every spot the scenes ask for is set by the real places " + missing, missing.isEmpty());
            ScenesFeet feet = new ScenesFeet(level);
            Vec3 ledger = Spots.get(level, "pit.ledger").at();
            for (String by : List.of("pit.gate", "pit.drain", "pit.crane")) {
               check("a way on foot from " + by + " to the ledger", feet.way(Spots.get(level, by).at(), ledger, 2.0, null, 0.0) != null);
            }
            ready = true;
            if (LAND) {
               level.getServer().tickRateManager().setTickRate(60.0F);
            }
         }
      }
      Campaign.LOG.info("[field " + NAME + "] laying {} took {} ms", laid - 1, (System.nanoTime() - began) / 1000000);
   }

   private static void pit() {
      if (LAND) {
         com.huntercampaign.places.Places.ALL.get("pit").build(level);
         return;
      }
      try { // its own way to be built elsewhere is not for everybody
         Class<?> field = Class.forName("com.huntercampaign.places.TollPit$Field");
         var build = com.huntercampaign.places.TollPit.class.getDeclaredMethod("build", ServerLevel.class, BlockPos.class, field);
         build.setAccessible(true);
         build.invoke(null, level, Fields.origin("scenes").offset(-109, 0, -331).atY(214), field.getEnumConstants()[1]);
      } catch (ReflectiveOperationException e) {
         throw new IllegalStateException(e);
      }
   }

   /** As the hunter finds it, for the next run. */
   private static void again() {
      HOUSE.forEach((q, state) -> level.setBlock(q, state, 2 | 16));
      Others.grown(level, false);
      pit();
      com.huntercampaign.places.Road.wreck(level, true);
      com.huntercampaign.places.Road.cart(level, true);
      level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, all()).forEach(Entity::discard);
   }

   private static AABB all() {
      if (REAL) {
         return new AABB(Spots.get(level, "town.square").at(), Spots.get(level, "pit.ruddock").at()).inflate(260.0, 120.0, 260.0);
      }
      BlockPos zero = Fields.origin("scenes");
      return new AABB(zero).inflate(400.0, 60.0, 400.0);
   }

   private static String beat() {
      Play p = hunter == null ? null : Stage.of(hunter);
      return p == null ? "nothing" : p.at < p.scene.beats.size() ? p.scene.beats.get(p.at).name : "the end";
   }

   private static void end() {
      if (hunter != null) {
         Stage.leftGame(hunter);
         Foes.clear(hunter, "road");
         Foes.clear(hunter, "cold");
         Foes.clear(hunter, "weigher");
         Foes.clear(hunter, "pit");
         Tess tess = Company.tess(hunter);
         if (tess != null) {
            tess.discard();
         }
         level.getEntitiesOfClass(Mob.class, all()).forEach(Entity::discard);
         hunter.discard();
         level.removePlayerImmediately(hunter, Entity.RemovalReason.DISCARDED);
      }
      hunter = null;
   }

   private static Story story() {
      return Story.of(hunter);
   }

   private static boolean once(String what) {
      return SEEN.add(what);
   }

   private static String tessDue = "";
   private static int tessSince;

   private static void one() {
      tick++;
      inStep++;
      level.getChunkSource().move(hunter);
      Foes.onPlayerTick(new PlayerTickEvent.Post(hunter));
      Company.onTick(new PlayerTickEvent.Post(hunter));
      String now = Steps.now(hunter);
      if (!now.equals(step)) {
         if (!step.isEmpty()) {
            TIMES.add(step + " " + inStep / 20 + " s");
            after(step);
            if (!step.equals("cart") && tessDue.isEmpty()) {
               tessDue = step;
               tessSince = 0;
            }
         }
         step = now;
         inStep = 0;
         leftAt = 60;
         if (Steps.past(hunter, "home")) {
            check("at the end Tess is there", Company.tess(hunter) != null);
            tessDue = "";
            over();
            return;
         }
      }
      tess();
      if (inStep > (REAL ? 16000 : 9000)) {
         check(step + " comes to its end (it stands at " + beat() + ", the hunter at " + near() + state() + ")", false);
         end();
         return;
      }
      if (step.equals("toll") && hunter.getHealth() <= 1.5F) {
         KEPT.put("down", 1);
      }
      Play p = Stage.of(hunter);
      if (p == null) {
         return;
      }
      if (run.leaves && inStep == leftAt && !List.of("toll").contains(step)) {
         leave();
         return;
      }
      if (step.equals("scales") && beat().equals("talk scene_scales") && once("crowd")) {
         List<String> hang = new ArrayList<>();
         p.cast.forEach((who, one) -> {
            if (level.noCollision(one, one.getBoundingBox().move(0.0, -0.6, 0.0))) {
               hang.add(who + " " + one.blockPosition().toShortString());
            }
         });
         check("everybody at the rim stands on firm ground " + hang, hang.isEmpty() && p.cast.size() >= 13);
      }
      if (Talk.talking(hunter)) {
         if (++talked % 14 == 0) {
            answer();
         }
         return;
      }
      talked = 0;
      if (run.skips && inStep % 7 == 0) {
         Stage.skip(hunter);
      }
      act(p, beat());
   }

   /** For whoever goes along with a camera: the hunter, or null. */
   public static Entity hunter() {
      return hunter;
   }

   /** What a camera beside the hunter had best look at: whoever of the scene is near and in sight; else straight ahead. */
   public static Vec3 sight() {
      Play p = Stage.of(hunter);
      Vec3 eyes = hunter.getEyePosition();
      if (hunter.getRootVehicle() != hunter) {
         return eyes.add(Vec3.directionFromRotation(6.0F, hunter.getRootVehicle().getYRot()).scale(8.0));
      }
      if (step.equals("tollmen") && inStep < 150) {
         return eyes.add(hunter.getLookAngle().scale(8.0)); // as they wake, so it is seen
      }
      if (p != null) {
         for (Mob one : p.cast.values().stream().filter(one -> !one.isRemoved() && one.distanceTo(hunter) > 1.5 && one.distanceTo(hunter) < 24.0).sorted(java.util.Comparator.comparingDouble(one -> one.distanceTo(hunter))).toList()) {
            if (one.hasLineOfSight(hunter)) {
               return one.getEyePosition().add(0.0, -0.3, 0.0);
            }
         }
      }
      return eyes.add(Vec3.directionFromRotation(4.0F, hunter.getYRot()).scale(8.0));
   }

   /** Run, step and beat, as one word for a picture. */
   public static String where() {
      Run now = run;
      return now == null || hunter == null ? "" : now.name + " " + step + " " + beat();
   }

   private static String state() {
      Play p = Stage.of(hunter);
      Story s = story();
      Mob marrit = People.get(level, "marrit");
      return "; shed " + s.get("foes.shed") + ", marrit " + s.get("pit.marrit") + (marrit == null ? " not there" : " at " + marrit.blockPosition().toShortString()) + ", mended " + s.get("pit.mended") + ", weigher " + s.get("foes.weigher") + ", ledger " + s.get("pit.ledger")
         + ", talk " + (Talk.talking(hunter) ? Talk.node(hunter) : "none") + ", notes " + (p == null ? "" : p.notes.keySet()) + ", captives " + level.getEntitiesOfClass(Mob.class, all(), it -> it.getPersistentData().contains("foes_captive") && it.isAlive()).stream().map(one -> one.blockPosition().toShortString()).toList();
   }

   private static String near() {
      return Spots.under(level, "").entrySet().stream().min(java.util.Comparator.comparingDouble(e -> e.getValue().at().distanceToSqr(hunter.position()))).map(e -> e.getKey()).orElse("?") + " " + hunter.blockPosition().subtract(REAL ? BlockPos.ZERO : Fields.origin("scenes")).toShortString();
   }

   /** After every step Tess is there: at once, or within ten seconds where the game was just left and she has to come back. */
   private static void tess() {
      if (tessDue.isEmpty()) {
         return;
      }
      boolean there = Company.tess(hunter) != null;
      if (there || ++tessSince > 200) {
         check("after " + tessDue + " Tess is there, " + tessSince + " ticks later", there);
         tessDue = "";
      }
   }

   /** In the middle of everything the game is left, and comes back: the scene goes on, and is not further than it was. */
   private static void leave() {
      Play p = Stage.of(hunter);
      String mark = story().get("scene.mark"), beat = beat();
      Stage.leftGame(hunter);
      Talk.close(hunter);
      hunter.stopRiding();
      Tess tess = Company.tess(hunter);
      if (tess != null) {
         tess.discard();
      }
      check("left in the middle of " + step + " / " + beat + ": nothing of it stays", level.getEntitiesOfClass(Entity.class, all(), one -> one instanceof Thing || one instanceof Wagon).isEmpty() && Stage.of(hunter) == null);
      KEPT.put("back", mark);
      // once more, later on, where the scene is long
      leftAt = once("left " + step) ? leftAt + 420 : -1;
   }

   private static void answer() {
      String node = Talk.node(hunter);
      int pick = run.answers.getOrDefault(node, 0);
      Talk.pick(hunter, Talk.serial(hunter), pick);
   }

   // ---------------------------------------------------------------- what a hunter does

   /** A stride towards a place, over whatever step is in the way. */
   private static boolean go(Vec3 to, double near) {
      if (hunter.isPassenger()) {
         return false;
      }
      Vec3 way = to.subtract(hunter.position()).multiply(1.0, 0.0, 1.0);
      if (REAL) {
         return walk(to, near, null, 0.0);
      }
      if (way.length() > near) {
         Vec3 on = hunter.position().add(way.normalize().scale(Math.min(0.27, way.length())));
         hunter.setPos(Chapter1.low(level, new Vec3(on.x, Fields.origin("scenes").getY(), on.z)));
         hunter.setYRot((float)Math.toDegrees(Math.atan2(way.z, way.x)) - 90.0F);
         hunter.setOnGround(true);
         return false;
      }
      return true;
   }

   private static final java.util.Set<String> no = new HashSet<>();
   private static List<Vec3> way;
   private static Vec3 wayTo;
   private static int wayAt, wayAge;

   /** One tick of a real way, block by block. A place without one is a fault, said once; then the hunter is set there so that the rest can be seen. */
   private static boolean walk(Vec3 to, double near, Vec3 avoid, double off) {
      if (hunter.isPassenger()) {
         return false;
      }
      if (Stage.flat(hunter.position(), to) <= near && Math.abs(hunter.getY() - to.y) < 3.5) {
         way = null;
         return true;
      }
      wayAge++;
      boolean lost = way == null || wayAt >= way.size() || way.get(Math.max(0, wayAt - 1)).distanceTo(hunter.position()) > 4.5;
      if (lost || wayTo.distanceTo(to) > 1.5 && wayAge > 15) {
         way = new ScenesFeet(level).way(hunter.position(), to, near, avoid, off);
         wayTo = to;
         wayAt = wayAge = 0;
         if (way == null) {
            if (no.add(step + beat())) {
               check("there is a way on foot in " + step + " / " + beat() + " from " + hunter.blockPosition().toShortString() + " to " + BlockPos.containing(to).toShortString(), false);
            }
            hunter.setPos(to);
            return true;
         }
      }
      double left = 0.27;
      while (wayAt < way.size() && left > 0.0) {
         Vec3 by = way.get(wayAt).subtract(hunter.position());
         double far = by.length();
         if (by.horizontalDistance() > 0.01) {
            hunter.setYRot((float)Math.toDegrees(Math.atan2(by.z, by.x)) - 90.0F);
            hunter.setYHeadRot(hunter.getYRot());
         }
         hunter.setPos(far <= left ? way.get(wayAt) : hunter.position().add(by.scale(left / far)));
         left -= far;
         if (left >= 0.0) {
            wayAt++;
         }
      }
      hunter.setOnGround(true);
      hunter.fallDistance = 0.0F;
      return false;
   }

   private static void look(Entity at) {
      hunter.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, at.getEyePosition());
   }

   private static void hit(Foe foe) {
      hunter.setHealth(hunter.getMaxHealth());
      Vec3 back = foe.position().subtract(Vec3.directionFromRotation(0.0F, foe.yBodyRot).scale(1.6));
      hunter.setPos(back.x, foe.getY(), back.z);
      look(foe);
      foe.invulnerableTime = 0;
      foe.hurt(level.damageSources().playerAttack(hunter), foe.getMaxHealth() * 0.1F);
   }

   private static Thing thing(String what) {
      return level.getEntitiesOfClass(Thing.class, all(), one -> one.what().equals(what)).stream().findFirst().orElse(null);
   }

   private static boolean use(String what) {
      Thing thing = thing(what);
      return thing != null && go(thing.position(), 2.0) && Stage.used(hunter, thing);
   }

   private static void act(Play p, String beat) {
      if (beat.startsWith("lead ")) {
         String spot = beat.substring(beat.lastIndexOf(' ') + 1);
         Mob tess = p.actor("tess");
         // behind her, as one goes after somebody; now and then far behind
         if (Stage.flat(tess.position(), p.spot(spot).at()) < 6.0 || hunter.distanceTo(tess) > (inStep % 900 > 750 ? 20.0 : 4.0)) {
            go(p.spot(spot).at(), 2.0);
         }
      } else if (beat.startsWith("near ") && Spots.get(level, beat.substring(5)) != null) {
         go(p.spot(beat.substring(5)).at(), 1.5);
      } else {
         switch (beat) {
            case "use weapon" -> use(run.weapon);
            case "the three" -> fight("road", run.name.equals("walk"));
            case "use sack" -> use("sack");
            case "the blow" -> {
               if (!p.at("town.square", 4.0)) {
                  go(p.spot("town.square").at(), 2.0);
               }
            }
            case "near the house", "the house" -> {
               if (go(p.spot("town.posthouse.door").at(), 1.5)) {
                  build(p);
               }
            }
            case "use board" -> use("board");
            case "at the post" -> {
               if (run.name.equals("work") ? map() : true) {
                  go(p.spot("town.bellpost").at(), 2.0);
               }
            }
            case "near the bend" -> {
               if (pot() && letters()) {
                  go(p.spot("road.pitbend").at(), 30.0);
               }
            }
            case "past him" -> cold(p);
            case "in" -> {
               hunter.setShiftKeyDown(false);
               hunter.setPose(net.minecraft.world.entity.Pose.STANDING);
               String way = run.cold.equals("friend") ? "pit.drain" : run.cold.equals("sneaked") ? "pit.crane" : "pit.gate";
               go(p.spot(way).at(), 2.0);
            }
            case "the Pit" -> pit(p);
            case "down there" -> down(p);
            case "the rim", "there" -> go(p.spot("pit.rim").at(), 1.0);
            case "the hill" -> go(p.spot("road.hill").at(), 3.0);
            case "near the table", "the table" -> go(p.spot("town.table.1").at().add(-1.0, 0.0, -1.5), REAL ? 2.5 : 1.0);
            case "the woman in grey" -> look(p.actor("greer"));
            default -> {
            }
         }
      }
   }

   private static void fight(String group, boolean falls) {
      if (falls && once("fall " + group)) {
         int falls0 = story().number("foes.falls");
         fell(group);
         check("a fall in the fight of " + group + " is none for good", story().number("foes.falls") == falls0 + 1);
         return;
      }
      foe(group);
   }

   private static void fell(String where) {
      String now = Steps.now(hunter);
      hunter.invulnerableTime = 0;
      hunter.setHealth(0.0F);
      hunter.die(level.damageSources().generic());
      check("fallen at " + where + ", the hunter wakes whole at " + near() + " and the step is the same", hunter.getHealth() == hunter.getMaxHealth() && Steps.now(hunter).equals(now));
      fell++;
   }

   private static boolean foe(String group) {
      Foe foe = level.getEntitiesOfClass(Foe.class, all(), one -> one.isAlive() && !one.beaten() && (group.equals("road") || one.getType() == Foes.WEIGHER.get())).stream()
         .filter(one -> Cast.who(one).isEmpty()).min(java.util.Comparator.comparingDouble(one -> one.fights() ? 0.0 : 100.0 + one.distanceTo(hunter))).orElse(null);
      if (foe == null) {
         return true;
      }
      if (foe.fights()) {
         hit(foe);
      } else {
         go(foe.position(), 3.0);
         if (foe.distanceTo(hunter) < 4.0 && inStep % 20 == 0) {
            hit(foe);
         }
      }
      return false;
   }

   private static void build(Play p) {
      if (REAL) {
         mend(p);
         return;
      }
      BlockPos bed = BlockPos.containing(p.spot("town.posthouse.bed").at()), door = BlockPos.containing(p.spot("town.posthouse.door").at()).south(2);
      int n = inStep / 30 % 6;
      int ticked = Integer.bitCount(p.hud.ticked());
      if (!once("build " + inStep / 30)) {
         return;
      }
      int part = (int)KEPT.merge("built", 1, (a, b) -> (int)a + 1);
      switch (part) {
         case 2 -> {
            level.setBlockAndUpdate(door, Blocks.OAK_DOOR.defaultBlockState().setValue(DoorBlock.FACING, Direction.NORTH));
            level.setBlockAndUpdate(door.above(), Blocks.OAK_DOOR.defaultBlockState().setValue(DoorBlock.FACING, Direction.NORTH).setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER));
         }
         case 3 -> check("the door is seen (" + ticked + ")", (p.hud.ticked() & 1) == 1 && ticked == 1);
         case 4 -> {
            for (BlockPos q : BlockPos.betweenClosed(bed.offset(-2, 3, -3), bed.offset(0, 3, 1))) {
               level.setBlockAndUpdate(q, Blocks.SPRUCE_SLAB.defaultBlockState());
            }
         }
         case 5 -> check("a roof over half the bed is no roof", (p.hud.ticked() & 2) == 0 || KEPT.containsKey("whole"));
         case 6 -> {
            for (BlockPos q : BlockPos.betweenClosed(bed.offset(-3, 3, -3), bed.offset(3, 3, 3))) {
               level.setBlockAndUpdate(q, Blocks.SPRUCE_SLAB.defaultBlockState());
            }
         }
         case 7 -> level.setBlockAndUpdate(bed.offset(-1, 0, 1), Blocks.TORCH.defaultBlockState());
         case 8 -> {
            check("roof and light are seen", (p.hud.ticked() & 7) == 7);
            level.setBlockAndUpdate(bed.offset(-4, 0, 0), Blocks.CAMPFIRE.defaultBlockState());
         }
         default -> {
         }
      }
   }

   /** In the real post house: first nothing is right, then one thing after the other. */
   private static void mend(Play p) {
      if (!once("mend " + inStep / 30)) {
         return;
      }
      BlockPos bed = BlockPos.containing(p.spot("town.posthouse.bed").at());
      Spots.Spot at = p.spot("town.posthouse.door");
      Direction in = Direction.fromYRot(at.yaw()), head = Direction.fromYRot(p.spot("town.posthouse.bed").yaw());
      BlockPos door = BlockPos.containing(at.at()).relative(in, 5).atY(bed.getY());
      int ticked = p.hud.ticked();
      switch ((int)KEPT.merge("built", 1, (a, b) -> (int)a + 1)) {
         case 2 -> {
            check("as it is found nothing is right, and a bed is missing (" + ticked + ", " + p.hud.lines() + ")", ticked == 0 && p.hud.lines().size() == 5);
            check("the doorway is where the door belongs (" + level.getBlockState(door) + ")", level.getBlockState(door).getCollisionShape(level, door).isEmpty());
            check("Tess has brought a bed", hunter.getInventory().items.stream().anyMatch(one -> one.is(net.minecraft.world.item.Items.RED_BED)));
            level.setBlockAndUpdate(door, Blocks.OAK_DOOR.defaultBlockState().setValue(DoorBlock.FACING, in));
            level.setBlockAndUpdate(door.above(), Blocks.OAK_DOOR.defaultBlockState().setValue(DoorBlock.FACING, in).setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER));
         }
         case 4 -> {
            check("only the door is seen (" + ticked + ")", ticked == 1);
            level.setBlockAndUpdate(bed, Blocks.RED_BED.defaultBlockState().setValue(net.minecraft.world.level.block.BedBlock.FACING, head));
            level.setBlockAndUpdate(bed.relative(head), Blocks.RED_BED.defaultBlockState().setValue(net.minecraft.world.level.block.BedBlock.FACING, head).setValue(net.minecraft.world.level.block.BedBlock.PART, net.minecraft.world.level.block.state.properties.BedPart.HEAD));
         }
         case 6 -> {
            check("and the bed, with the sky still over it (" + ticked + ")", ticked == 17);
            for (BlockPos q : BlockPos.betweenClosed(bed.offset(-3, 3, -3), bed.offset(3, 3, 3))) {
               if (level.getBlockState(q).canBeReplaced()) {
                  level.setBlockAndUpdate(q, Blocks.SPRUCE_SLAB.defaultBlockState());
               }
            }
         }
         case 8 -> {
            check("and the roof (" + ticked + ")", ticked == 19);
            for (BlockPos q : BlockPos.betweenClosed(bed.offset(-3, 0, -3), bed.offset(3, 0, 3))) {
               if (level.getBlockState(q).isAir() && level.getBlockState(q.below()).isFaceSturdy(level, q.below(), Direction.UP)) {
                  level.setBlockAndUpdate(q, Blocks.TORCH.defaultBlockState());
                  break;
               }
            }
         }
         case 10 -> {
            check("and the light (" + ticked + ")", ticked == 23);
            for (BlockPos q : BlockPos.betweenClosed(bed.offset(-9, -1, -9), bed.offset(9, 1, 9))) {
               if (level.getBlockState(q).is(Blocks.CAMPFIRE)) {
                  level.setBlockAndUpdate(q, level.getBlockState(q).setValue(net.minecraft.world.level.block.CampfireBlock.LIT, true));
                  KEPT.put("hearth", 1);
                  break;
               }
            }
            check("the cold hearth can be lit", KEPT.containsKey("hearth"));
         }
         default -> {
         }
      }
   }

   private static void cold(Play p) {
      Foe he = level.getEntitiesOfClass(Foe.class, all(), one -> one.getType() == Foes.COLD.get() && one.isAlive()).stream().findFirst().orElse(null);
      if (he == null) {
         return;
      }
      if (once("the cold")) {
         check("the man with the cold is there", true);
      }
      switch (run.cold) {
         case "sneaked" -> { // wide round him
            if (REAL) {
               hunter.setShiftKeyDown(true);
               hunter.setPose(net.minecraft.world.entity.Pose.CROUCHING);
               walk(he.position().subtract(Vec3.directionFromRotation(0.0F, p.spot("road.pitbend").yaw()).scale(12.0)), 2.0, he.position(), 13.0);
               return;
            }
            Vec3 by = p.spot("road.pitbend").at().add(18.0, 0.0, 0.0);
            if (KEPT.containsKey("round") || go(by, 1.5)) {
               KEPT.put("round", 1);
               go(p.spot("pit.road").at().add(4.0, 0.0, 0.0), 1.0);
            }
         }
         case "beaten" -> {
            if (he.fights() || story().get("foes.cold").isEmpty() && he.distanceTo(hunter) < 3.5) {
               hit(he);
            } else {
               go(he.position(), 3.0);
            }
         }
         default -> {
            if (once("soup")) {
               hunter.getInventory().add(new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.MUSHROOM_STEW));
            }
            go(he.position().add(Vec3.directionFromRotation(0.0F, he.yBodyRot).scale(2.5)), REAL ? 1.5 : 0.5);
         }
      }
   }

   private static void pit(Play p) {
      Story story = story();
      shed();
      hunter.setHealth(hunter.getMaxHealth());
      if (run.name.equals("walk") && inStep > 200 && once("fall pit")) {
         fell("the Pit");
      }
      if (!List.of("going", "gone").contains(story.get("foes.shed"))) {
         Mob one = level.getEntitiesOfClass(Mob.class, all(), it -> it.getPersistentData().contains("foes_captive") && it.isAlive()).stream().findFirst().orElse(null);
         if (one != null && go(one.position(), 1.8) && inStep % 4 == 0) {
            net.neoforged.neoforge.common.CommonHooks.onInteractEntity(hunter, one, net.minecraft.world.InteractionHand.MAIN_HAND);
         }
      } else if (!story.get("pit.marrit").equals("free")) {
         go(p.spot(REAL ? "pit.cage.door" : "pit.cage").at().add(0.0, 0.0, REAL ? 0.0 : 1.0), REAL ? 1.0 : 2.0);
      } else if (!story.get("foes.weigher").equals("beaten")) {
         foe("weigher");
      } else {
         if (REAL && story.get("pit.mended").equals("yes") && GONE.size() + TEN.size() >= 10 && TEN.isEmpty() && once("cage")) {
            cage();
         }
         use("ledger");
      }
   }

   private static final Map<Mob, Vec3> TEN = new HashMap<>();
   private static final List<String> GONE = new ArrayList<>();

   /** The ten on their way: where each of them was last seen, and after how long. */
   private static void shed() {
      TEN.entrySet().removeIf(e -> {
         int took = e.getKey().getPersistentData().getInt("foes_gone");
         if (e.getKey().isRemoved() && took > 0) {
            // where they stood when they went, not where the test last saw them: it does not look at every tick
            double far = e.getKey().position().distanceTo(Spots.get(level, "pit.drain").at());
            boolean carried = e.getKey().getPersistentData().getInt("set_down") > 0;
            GONE.add((carried ? "SET DOWN" : far < 3.0 ? "drain" : "NOT THERE, " + (int)far + " blocks off at " + e.getKey().blockPosition().toShortString()) + " after " + took);
         }
         return e.getKey().isRemoved();
      });
      level.getEntitiesOfClass(Mob.class, all(), it -> it.getPersistentData().contains("foes_captive") && it.isAlive()).forEach(one -> TEN.put(one, one.position()));
   }

   /** The bars are out, and she has come out between them on her own feet. */
   private static void cage() {
      BlockPos in = BlockPos.containing(Spots.get(level, "pit.cage").at());
      int bars = 0;
      for (int v = 0; v <= 1; v++) {
         for (int h = 0; h <= 2; h++) {
            bars += level.getBlockState(in.offset(-2, h, v)).is(Blocks.IRON_BARS) ? 1 : 0;
         }
      }
      Mob marrit = People.get(level, "marrit");
      Vec3 door = Spots.get(level, "pit.cage.door").at();
      check("the bars of the cage are out (" + bars + " left), and Marrit stands outside (" + (marrit == null ? "nowhere" : marrit.blockPosition().toShortString()) + ", the door " + BlockPos.containing(door).toShortString() + ")", bars == 0 && marrit != null && marrit.position().distanceTo(door) < 3.5);
      check("from in there is a way on foot to the ledger", new ScenesFeet(level).way(Spots.get(level, "pit.cage").at(), Spots.get(level, "pit.ledger").at(), 2.0, null, 0.0) != null);
      check("the ten came to the drain on their feet: " + GONE, GONE.size() == 10 && GONE.stream().allMatch(one -> one.startsWith("drain")));
   }

   private static void down(Play p) {
      Ruddock he = level.getEntitiesOfClass(Ruddock.class, all(), Entity::isAlive).stream().findFirst().orElse(null);
      if (he == null || !he.fights()) {
         go(p.spot("pit.ruddock").at(), he == null ? 2.0 : 6.0);
         return;
      }
      if (run.name.equals("walk") && once("fall ruddock")) {
         fell("Ruddock");
         check("and that is at the crane", p.at("pit.wake", 2.0));
         return;
      }
      hunter.setHealth(hunter.getMaxHealth());
      he.invulnerableTime = 0;
      he.hurt(level.damageSources().playerAttack(hunter), he.getMaxHealth() * 0.02F);
   }

   // ---------------------------------------------------------------- the side stories

   private static Mob person(String who) {
      return People.get(level, who);
   }

   private static boolean ask(String who) {
      Mob one = person(who);
      if (one == null && SEQUENCE && !go(Spots.get(level, "town.square").at(), 6.0)) {
         return false; // on the finished map only the land round the hunter is in the game: back to the town first
      }
      if (one == null) {
         if (once("no " + who)) {
            check(who + " is in the town", false);
         }
         return true;
      }
      return go(one.position(), 2.0) && Stage.used(hunter, one);
   }

   private static boolean map() {
      switch (story().get("side.map")) {
         case "", "back" -> ask("posy");
         case "1" -> {
            if (once("marks")) {
               check("three gold marks show the places", Sides.marks(hunter).stream().filter(m -> m.on() < 0).count() == 3);
            }
            for (int n = 1; n <= 3; n++) {
               if (!story().get("side.maps").contains(String.valueOf(n))) {
                  Spots.Spot by = Spots.get(level, n == 1 ? "road.hill" : n == 2 ? "town.streetend" : "road.pitbend");
                  Thing there = thing("map" + n);
                  if (there == null) {
                     go(REAL ? Sides.place(level, n) : by.at(), REAL ? 20.0 : 1.0);
                     if (Stage.flat(hunter.position(), by.at()) < 2.0 && once("nothing at " + n)) {
                        KEPT.put("wait" + n, inStep);
                     }
                  } else if (go(there.position(), 2.0)) {
                     Stage.used(hunter, there);
                  }
                  return false;
               }
            }
         }
         case "done" -> {
            if (once("map done")) {
               check("the wrong map is at its end", true);
            }
            return true;
         }
         default -> {
         }
      }
      return false;
   }

   private static boolean pot() {
      String pot = story().get("side.pot");
      if (pot.isEmpty() || pot.equals("badger") || pot.equals("tell")) {
         ask("cook");
         return false;
      }
      if (pot.equals("asked")) {
         Mob sexton = level.getEntitiesOfClass(Folk.class, all(), one -> one.who().equals("folk12")).stream().findFirst().orElse(null);
         Thing there = thing("pot");
         if (there == null || sexton == null) {
            Vec3 inn = Spots.get(level, "town.inn").at();
            go(REAL ? Sides.den(level) : inn.add(0.0, 0.0, -16.0), REAL ? 20.0 : 1.0);
         } else if (go(sexton.position(), 2.0)) {
            Stage.used(hunter, sexton);
         }
         return false;
      }
      if (once("pot done")) {
         check("the pot is back: " + pot, pot.startsWith("done."));
      }
      return true;
   }

   private static boolean letters() {
      if (!story().get("side.letters").equals("open")) {
         if (once("letters done")) {
            check("the letters are dealt with: " + Sides.LETTERS.stream().map(one -> story().get("side.letter." + one)).toList(), story().get("side.letters").equals("done"));
         }
         return true;
      }
      for (String one : Sides.LETTERS) {
         if (story().get("side.letter." + one).isEmpty()) {
            ask(one);
            return false;
         }
      }
      return true;
   }

   // ---------------------------------------------------------------- what must be true

   private static void after(String done) {
      Story story = story();
      switch (done) {
         case "cart" -> {
            check("other mods' six books are in the bag, the bar is free of them", hunter.getInventory().countItem(net.minecraft.world.item.Items.BOOK) == 6 && java.util.stream.IntStream.range(0, 9).noneMatch(i -> hunter.getInventory().getItem(i).is(net.minecraft.world.item.Items.BOOK)));
            calls();
            check("the cart is gone, its light too, and the hunter stands in the ditch (" + near() + ")", !hunter.isPassenger() && hunter.position().distanceTo(Spots.get(level, "road.ditch").at()) < 3.0
            && level.getEntitiesOfClass(net.minecraft.world.entity.animal.horse.Horse.class, new AABB(hunter.blockPosition()).inflate(30.0)).isEmpty() && !story.get("past").isEmpty());
            Vec3 eyes = hunter.getEyePosition(), to = eyes.add(hunter.getLookAngle().scale(20.0));
            double free = level.clip(new net.minecraft.world.level.ClipContext(eyes, to, net.minecraft.world.level.ClipContext.Block.VISUAL, net.minecraft.world.level.ClipContext.Fluid.NONE, hunter)).getLocation().distanceTo(eyes);
            check("they wake looking out of the ditch, not at its wall (" + (int)free + " blocks free)", free > 6.0);
         }
         case "tollmen" -> check("armed with the " + run.weapon + ", level " + Sys.data(hunter).level, story.get("weapon").equals(run.weapon) && !hunter.getMainHandItem().isEmpty() && thing("axe") == null);
         case "town" -> {
            calls();
            check("the whole town is about (" + People.loaded(level).size() + ")", People.loaded(level).size() >= 12);
         }
         case "toll" -> {
            calls();
            List<String> who = com.huntercampaign.Who.of(hunter);
            check("the journal knows who has been met, and nobody else " + java.util.stream.IntStream.range(0, who.size() / 2).mapToObj(i -> who.get(i * 2)).toList(), who.size() == 4 && who.get(0).startsWith("Tess") && who.get(2).equals("Ruddock"));
            check("one blow, and the hunter lies there", KEPT.containsKey("down"));
         }
         case "roof" -> check("the bag was found", thing("bag") == null);
         case "post" -> check("the bell, and five letters", !story.get("bell.like").isEmpty() && !story.get("ivo.said").isEmpty() && !story.get("side.letters").isEmpty());
         case "way" -> {
            calls();
            check("the System was asked far from the story as well", KEPT.containsKey("calls far"));
            check("in by " + story.get("pit.way") + ", past him as " + story.get("foes.cold"), story.get("foes.cold").equals(run.cold));
         }
         case "pit" -> {
            check("the Pit is empty: " + story.number("pit.freed") + " freed so far, weapon " + hunter.getMainHandItem().getEnchantments().size(), story.get("pit.ledger").equals("read") && story.get("pit.marrit").equals("free"));
            if (REAL && once("cage")) {
               cage();
            }
         }
         case "ruddock" -> check("Ruddock is on his knees", level.getEntitiesOfClass(Ruddock.class, all(), one -> one.isAlive() && !one.fights()).size() == 1);
         case "scales" -> check("decided: " + story.get("ruddock.end"), story.get("ruddock.end").equals(run.end));
         default -> {
         }
      }
   }

   private static void over() {
      Story story = story();
      Campaign.LOG.info("[field " + NAME + "] {}: {}; {} falls; level {}", run.name, String.join(", ", TIMES), fell, Sys.data(hunter).level);
      check("all twenty-two are free (" + story.number("pit.freed") + ")", story.number("pit.freed") == 22);
      check("twelve chimneys, and something was said", story.get("town.chimneys").equals("12") && !story.get("home.said").isEmpty());
      var left = level.getEntitiesOfClass(Entity.class, all(), one -> one instanceof Wagon || one instanceof Thing it && !it.what().startsWith("map")).stream().map(one -> one instanceof Thing thing ? thing.what() : "a wagon at " + one.blockPosition()).toList();
      check("nothing of the scenes is left standing about " + left, left.isEmpty());
      check("she is gone", People.get(level, "greer") == null);
      if (run.end.equals("work")) {
         check("the widow has left", People.get(level, "ansel") == null);
         People.home(level, "ansel");
      } else {
         check("the widow has stayed", People.get(level, "ansel") != null);
      }
      if (run.end.equals("walk")) {
         check("his map is in the bag", hunter.getInventory().items.stream().anyMatch(one -> one.is(net.minecraft.world.item.Items.FILLED_MAP)));
      }
      check("nobody had to be set down because there was no way: " + Cast.SET_DOWN, Cast.SET_DOWN.isEmpty());
      end();
   }
}
