package com.huntercampaign.chapters;

import com.huntercampaign.Campaign;
import com.huntercampaign.Company;
import com.huntercampaign.Steps;
import com.huntercampaign.Story;
import com.huntercampaign.Talk;
import com.huntercampaign.places.MapMaker;
import com.huntercampaign.places.Places;
import com.huntercampaign.places.Spots;
import com.huntercampaign.scenes.Play;
import com.huntercampaign.scenes.Scene;
import com.huntercampaign.scenes.ScenesTest;
import com.huntercampaign.scenes.Stage;
import com.sololeveling.Sys;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.level.ChunkEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * The chapters one after the other on a copy of the finished map (docs/campaign/MAP.md): bash campaign/tools/sequence.sh. Part 0
 * looks at the map itself and at every arrival; part n plays chapter n with that chapter's own test hunter, and goes on over the
 * seam with a hunter who only follows the marks on the screen. The parts can hand their hunter and their world on to the next.
 * Every line of the log says "played" or "jumped". "[field sequence]" in the log.
 */
@EventBusSubscriber(modid = Campaign.MODID)
@GameTestHolder("hunter_sequence")
public final class SequenceTest {
   private static final String FIELD = System.getProperty("huntercampaign.field", "");
   private static final boolean ON = FIELD.matches("sequence[0-8]");
   private static final int PART = ON ? FIELD.charAt(8) - '0' : -1;
   private static final Path HANDED = Path.of("hunter.nbt");

   /** What a part begins with if nothing was handed to it: what the chapters before it would have left. */
   private record Part(String begins, int level, String words, List<String> seam, String ends) {
   }

   private static final String ONE = "past=mender,ruddock.end=work,foes.cold=friend,town.chimneys=12,tess.met=yes", TWO = ONE + ",c2.wat=town", THREE = TWO + ",c3.phial=greer,hesper.with=yes", FOUR = THREE + ",c4.end=broken",
      FIVE = FOUR + ",ivo.end=leads", ENDING = FIVE + ",e.cistern=yes";
   private static final Map<Integer, Part> PARTS = Map.of(
      1, new Part("cart", 1, "", List.of("c2_plan", "c2_bar"), "c2_road"),
      2, new Part("c2_plan", 10, ONE, List.of("line"), "washing"),
      3, new Part("line", 22, TWO, List.of("c4_road"), "c4_clinkers"),
      4, new Part("c4_road", 43, THREE, List.of("c5_road", "c5_camp"), "c5_ivo"),
      5, new Part("c5_road", 64, FOUR, List.of("c6_mist", "c6_inn"), "c6_night"),
      6, new Part("c6_mist", 85, ENDING, List.of("c7_pass", "c7_west"), "c7_bridge"),
      7, new Part("c7_pass", 86, ENDING, List.of("c8_down"), "c8_5"),
      8, new Part("c8_down", 88, ENDING + ",c7.with=greer", List.of(), "end"));
   private static final Map<String, Integer> WHOSE = new HashMap<>();
   private static final Class<?>[] TESTS = {null, ScenesTest.class, Chapter2Test.class, Chapter3Test.class, Chapter4Test.class, Chapter5Test.class, EndingTest.class, EndingTest.class, EndingTest.class};

   private static ServerLevel level;
   private static FakePlayer hunter;
   private static boolean started, finished;
   private static int passed, failed, inStep, whole, stood, died, warm;
   private static String step = "", beatWas = "";
   private static final Map<String, Integer> ASKED = new HashMap<>();
   private static final Set<String> SAID = new HashSet<>();

   private SequenceTest() {
   }

   @GameTest(templateNamespace = "solo_leveling", template = "selftest", timeoutTicks = 4000000)
   @PrefixGameTestTemplate(false)
   public static void sequence(GameTestHelper helper) {
      helper.succeedWhen(() -> {
         if (ON && !finished) {
            throw new GameTestAssertException("the sequence has not finished");
         }
      });
   }

   private static void log(String what, Object... with) {
      Campaign.LOG.info("[field sequence] " + what, with);
   }

   private static void check(String what, boolean good) {
      if (good) {
         passed++;
      } else {
         failed++;
      }
      log("{} part {}: {}", good ? "ok  " : "FAIL", PART, what);
   }

   // ---------------------------------------------------------------- what the tests keep to themselves

   private static Object get(Class<?> in, Object of, String name) {
      try {
         Field field = in.getDeclaredField(name);
         field.setAccessible(true);
         return field.get(of);
      } catch (ReflectiveOperationException e) {
         throw new IllegalStateException(e);
      }
   }

   private static void set(Class<?> in, String name, Object to) {
      try {
         Field field = in.getDeclaredField(name);
         field.setAccessible(true);
         field.set(null, to);
      } catch (ReflectiveOperationException e) {
         throw new IllegalStateException(e);
      }
   }

   private static Object call(Class<?> in, String name, Object... with) {
      try {
         for (Method one : in.getDeclaredMethods()) {
            if (one.getName().equals(name) && one.getParameterCount() == with.length) {
               one.setAccessible(true);
               return one.invoke(null, with);
            }
         }
         throw new IllegalStateException("no " + name + " in " + in);
      } catch (java.lang.reflect.InvocationTargetException e) {
         throw e.getCause() instanceof RuntimeException one ? one : new IllegalStateException(e.getCause());
      } catch (ReflectiveOperationException e) {
         throw new IllegalStateException(e);
      }
   }

   // ---------------------------------------------------------------- the clock

   private static long tickBegan, longest, sum;
   private static int counted, made, builds;
   private static String arrived = "";
   private static Vec3 last;
   private static final List<String> ARRIVALS = new ArrayList<>();

   @SubscribeEvent
   public static void before(ServerTickEvent.Pre event) {
      tickBegan = System.nanoTime();
   }

   @SubscribeEvent
   public static void onChunk(ChunkEvent.Load event) {
      if (ON && started && event.isNewChunk() && event.getLevel() == level && hunter != null) {
         Vec3 at = hunter.position();
         if (Math.abs((event.getChunk().getPos().x << 4) - at.x) < 400 && Math.abs((event.getChunk().getPos().z << 4) - at.z) < 400) {
            made++;
         }
      }
   }

   /** How long the longest tick was in the ten seconds after the hunter came from far off. */
   private static void arrivals() {
      long took = System.nanoTime() - tickBegan;
      if (hunter == null) {
         return;
      }
      if (last != null && last.subtract(hunter.position()).horizontalDistance() > 150.0) {
         told();
         arrived = near();
         longest = sum = counted = made = 0;
      }
      last = hunter.position();
      if (!arrived.isEmpty()) {
         longest = Math.max(longest, took);
         sum += took;
         if (++counted == 200) {
            told();
         }
      }
   }

   private static void told() {
      if (!arrived.isEmpty()) {
         String line = String.format(java.util.Locale.ROOT, "%s (%s): longest tick %d ms, middle %.1f ms over %d ticks, %d chunks newly made", arrived, step, longest / 1000000L, sum / 1e6 / Math.max(1, counted), counted, made);
         ARRIVALS.add(line);
         log("arrival at {}", line);
      }
      arrived = "";
   }

   private static String near() {
      return Spots.under(level, "").entrySet().stream().min(java.util.Comparator.comparingDouble(e -> e.getValue().at().distanceToSqr(hunter.position()))).map(e -> e.getKey() + ", " + (int)Math.sqrt(e.getValue().at().distanceToSqr(hunter.position())) + " off").orElse("nowhere");
   }

   // ---------------------------------------------------------------- each tick

   @SubscribeEvent
   public static void onTick(ServerTickEvent.Post event) {
      if (!ON || finished) {
         return;
      }
      int now = event.getServer().getTickCount();
      try {
         if (!started) {
            if (now > 60) {
               begin(event.getServer().overworld());
            }
            return;
         }
         if (PART == 0) {
            look();
         } else {
            one();
         }
         arrivals();
      } catch (RuntimeException e) {
         Campaign.LOG.error("[field sequence] broke at {} / {}", step, beat(), e);
         check("nothing breaks (" + step + " / " + beat() + ")", false);
         end();
      }
   }

   private static void begin(ServerLevel in) {
      started = true;
      level = in;
      level.getServer().setDifficulty(net.minecraft.world.Difficulty.NORMAL, true);
      level.getServer().getPlayerList().setViewDistance(10); // as in a game of one's own; the test server begins with two
      level.getServer().getPlayerList().setSimulationDistance(8);
      Map<String, Places.Place> real = new HashMap<>(Places.ALL);
      real.forEach((name, place) -> {
         if (!name.equals("ending")) {
            Places.ALL.put(name, l -> {
               builds++;
               log("somebody builds {} again", name);
               place.build(l);
            });
         }
      });
      int i = 1;
      for (String[] ids : new String[][] {{"cart", "tollmen", "town", "toll", "roof", "post", "way", "pit", "ruddock", "scales", "home"}, {"c2_"}, {"line", "washing", "round", "book", "lamps", "trade", "cellar", "motley", "drain", "phial", "red"}, {"c4_"}, {"c5_"}, {"c6_"}, {"c7_"}, {"c8_"}}) {
         for (String id : ids) {
            WHOSE.put(id, i);
         }
         i++;
      }
      for (String spot : List.of("town.square", "road.cart", "pit.gate", "c2.gate", "madder.square", "yard.floor", "c5.start", "ash.edge", "keep.hall")) {
         check("the map knows " + spot, Spots.get(level, spot) != null);
      }
      check("no land of chapter 2 is asked for again", Chapter2Ahead.ready(level));
      if (PART == 0) {
         fresh("SequenceLook", ScenesTest.class);
      } else {
         come();
      }
   }

   private static int chapter() {
      return step.length() > 3 && step.charAt(2) == '_' ? WHOSE.getOrDefault(step.substring(0, 3), 0) : WHOSE.getOrDefault(step, 0);
   }

   private static void fresh(String name, Class<?> test) {
      try {
         Class<?> type = Class.forName(test.getName() + "$Hunter");
         var make = type.getDeclaredConstructor(ServerLevel.class, String.class);
         make.setAccessible(true);
         hunter = (FakePlayer)make.newInstance(level, name);
         Field spare = ServerPlayer.class.getDeclaredField("spawnInvulnerableTime");
         spare.setAccessible(true);
         spare.setInt(hunter, 0);
      } catch (ReflectiveOperationException e) {
         throw new IllegalStateException(e);
      }
      hunter.setPos(Spots.get(level, "road.cart").at());
   }

   private static void enter() {
      level.addNewPlayer(hunter);
      hunter.setGameMode(GameType.SURVIVAL);
      Sys.applyAttributes(hunter);
      hunter.setHealth(hunter.getMaxHealth());
      Stage.TESTED.add(hunter.getUUID());
   }

   /** The hunter of this part: the one the part before has handed over, or one who is set at the chapter's first step. */
   private static void come() {
      Part part = PARTS.get(PART);
      Class<?> test = TESTS[PART];
      fresh("Sequence", test);
      boolean handed = Files.exists(HANDED);
      if (handed) {
         try {
            hunter.load(NbtIo.readCompressed(HANDED, NbtAccounter.unlimitedHeap()));
            Files.delete(HANDED);
         } catch (java.io.IOException e) {
            throw new IllegalStateException(e);
         }
         enter();
         log("the hunter comes over from the part before: {}, level {}, at {}", Steps.now(hunter), Sys.data(hunter).level, near());
         check("handed over at this part's own chapter (" + Steps.now(hunter) + ")", !Steps.now(hunter).isEmpty());
      } else {
         enter();
         if (PART == 1) {
            for (int i = 0; i < 6; i++) { // other mods' guide books, as the whole pack gives them
               hunter.getInventory().setItem(i, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.BOOK));
            }
            check("a fresh hunter has no step yet, and the road is there", Steps.now(hunter).isEmpty());
            Steps.begin(hunter);
            check("the story begins with the cart", Steps.now(hunter).equals("cart"));
         } else {
            for (String one : part.words.split(",")) {
               Story.of(hunter).set(one.split("=")[0], one.split("=")[1]);
            }
            Sys.setLevel(hunter, part.level);
            hunter.setHealth(hunter.getMaxHealth());
            hunter.setPos(Spots.get(level, PART <= 5 ? "town.square" : PART == 6 ? "ash.wall" : PART == 7 ? "ash.foot" : "keep.hall").at()); // where the chapter before has ended
            Company.join(hunter);
            Steps.jump(hunter, part.begins);
            log("jumped: all before {}, level {}", part.begins, part.level);
         }
      }
      // the chapter's own test takes this hunter for its own
      set(test, "level", level);
      set(test, "hunter", hunter);
      if (PART != 5 && PART != 3) {
         set(test, "at", 0);
      }
      switch (PART) {
         case 1, 2, 6, 7, 8 -> set(test, "run", ((List<?>)get(test, null, "RUNS")).get(0));
         case 3 -> set(test, "run", 0);
         default -> {
         }
      }
      try {
         Class<?> type = Class.forName("com.huntercampaign.scenes.ScenesFeet");
         var make = type.getDeclaredConstructor(ServerLevel.class);
         make.setAccessible(true);
         feet = make.newInstance(level);
         wayOf = type.getDeclaredMethod("way", Vec3.class, Vec3.class, double.class, Vec3.class, double.class);
         wayOf.setAccessible(true);
      } catch (ReflectiveOperationException e) {
         throw new IllegalStateException(e);
      }
      if (PART == 2) {
         set(test, "walker", feet);
         set(test, "feet", wayOf);
      } else if (PART == 4) {
         set(test, "feet", feet);
         set(test, "wayOf", wayOf);
      }
   }

   /** The names of the spots each chapter's steps end among. */
   private static final Map<String, List<String>> LAND = Map.of("c2_plan", List.of("town.", "road.", "c2."), "c2_bar", List.of("c2."), "line", List.of("madder."), "c4_road", List.of("yard."), "c5_road", List.of("c5."), "c5_camp", List.of("c5."),
      "c6_mist", List.of("ash.", "c5."), "c6_inn", List.of("ash."), "c7_pass", List.of("vale.", "ash."), "c7_west", List.of("vale."));

   /** A step over the seam is only played if the hunter stands where it plays. */
   private static void there() {
      List<String> names = LAND.get(step);
      if (names != null) {
         double far = Spots.under(level, "").entrySet().stream().filter(e -> names.stream().anyMatch(e.getKey()::startsWith)).mapToDouble(e -> e.getValue().at().distanceTo(hunter.position())).min().orElse(1.0E9);
         check("the hunter really stands in the land of " + step + " (" + (int)far + " blocks from its nearest spot)", far < 120.0);
      }
   }

   private static long since;

   /** Whoever was saved with the land round the hunter is there. That is read beside the game, which runs far faster here than in play. */
   private static boolean peopled() {
      since = since == 0 ? System.nanoTime() : since;
      if (System.nanoTime() - since > 30_000_000_000L) {
         return true;
      }
      for (int x = -4; x <= 4; x++) {
         for (int z = -4; z <= 4; z++) {
            if (!level.areEntitiesLoaded(net.minecraft.world.level.ChunkPos.asLong(hunter.chunkPosition().x + x, hunter.chunkPosition().z + z))) {
               return false;
            }
         }
      }
      return true;
   }

   private static void one() {
      whole++;
      inStep++;
      level.getChunkSource().move(hunter); // the chapters' own fields are always awake; here only the land round the hunter is
      if (whole == 1 && (warm++ < 200 || !peopled())) { // the land round somebody who has just come in is still being read
         whole = inStep = 0;
         return;
      }
      if (whole % 20 == 7 && Sys.data(hunter).level >= com.sololeveling.Mistward.LEVEL) { // Mistward's own tick leaves test hunters out
         com.sololeveling.Mistward.check(hunter);
         try {
            Class.forName("com.hollowcrown.FogWall").getMethod("lift", ServerPlayer.class, boolean.class).invoke(null, hunter, true);
         } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
         }
      }
      if (!hunter.isAlive()) { // a test hunter has no screen to wake from; whoever plays would begin again at the last mark
         died++;
         var by = hunter.getLastDamageSource();
         log("the hunter died in {} / {} at {} ({}) by {}", step, beat(), hunter.blockPosition().toShortString(), near(), by == null ? "nobody knows what" : by.getMsgId() + (by.getEntity() == null ? "" : " of " + by.getEntity().getType().toShortString()));
         if (died > 12) {
            check("the hunter stays alive (" + died + " deaths)", false);
            over();
            return;
         }
         hunter.deathTime = 0;
         hunter.setHealth(hunter.getMaxHealth());
      }
      String now = Steps.now(hunter);
      if (!now.equals(step)) {
         if (!step.isEmpty()) {
            log("played {} by {} in {} s, level {}, and ends at {}", step, PART < 6 && chapter() != PART || step.equals("c5_wall") || step.equals("c6_mist") ? "the marks alone" : PART >= 6 ? "the ending's own test, which sets the hunter from spot to spot, the long ways by the marks" : "the chapter's own test", inStep / 20, Sys.data(hunter).level, near());
            there();
         }
         step = now;
         inStep = stood = 0;
         com.sololeveling.Wounds.heal(hunter); // the chapters' own tests never let a wound of the main mod run: all that is left over would fall due at the seam
         way = null;
         if (now.equals(PARTS.get(PART).ends)) {
            check("the part is played to its end, " + now, true);
            over();
            return;
         }
      }
      boolean seam = PARTS.get(PART).seam.contains(step);
      if (!seam && chapter() != PART) {
         check("the road leads from step to step (it is at " + step + ")", false);
         over();
         return;
      }
      if (seam && PART < 6 || PART >= 6 && walked()) { // over the seams of the ending its own test goes on
         follow();
         return;
      }
      Class<?> test = TESTS[PART];
      if (PART == 5) {
         five(test);
      } else {
         call(test, "one");
      }
      if (get(test, null, "hunter") == null) {
         check("the chapter's own test goes on to the next step (it gave up at " + step + ")", false);
         hunter = null;
         over();
      }
   }

   /** The fifth chapter's test has no step of its own for this. */
   private static void five(Class<?> test) {
      if (step.equals("c5_day") && inStep % 1000 == 999) {
         var she = com.huntercampaign.people.People.get(level, "c5_knitter");
         log("the knitter: {}; marks {}; the camp: {}", she == null ? "not in the game" : she.blockPosition().toShortString() + (she.gone() ? " hidden" : "") + (she.told() ? "" : " untold"), Stage.of(hunter) == null ? "none" : get(Play.class, Stage.of(hunter), "way"), Chapter5Looks.ALL.stream().filter(one -> com.huntercampaign.people.People.get(level, one) != null).count());
      }
      if (!step.equals(get(test, null, "step"))) {
         set(test, "step", step);
         set(test, "inStep", 0);
      }
      set(test, "inStep", inStep);
      set(test, "whole", whole);
      if (step.equals("c5_wall")) { // the real wall stands here
         follow();
         return;
      }
      if (inStep > 9000) {
         check(step + " comes to its end (it stands at " + beat() + ")", false);
         over();
         return;
      }
      call(test, "play", Map.of("one", 0, "two", 0, "three", 0, "four", 0, "ivo", 2), false);
   }

   // ---------------------------------------------------------------- the ending: what is real here and what is only said to be won

   private static final Set<String> PRETEND = new HashSet<>();

   /** True: this beat is walked or fought by the hunter of this test, and the ending's own test waits. */
   private static boolean walked() {
      String beat = beat();
      if (step.equals("c6_mist")) {
         EndingWatch.pretend = null;
         return true;
      }
      if (step.equals("c6_ray")) {
         if (EndingWatch.pretend == null && beat.equals("bring him down") && vael()) {
            return true;
         }
         if (beat.equals("by the dunes")) {
            return true;
         }
      } else {
         if (EndingWatch.pretend == null && chapter() >= 7) {
            EndingWatch.pretend = PRETEND;
            PRETEND.addAll(List.of("mist", "vael"));
            if (chapter() == 8 && !step.equals("c8_down")) { // what the part before has only said to be won is not stored with the hunter
               PRETEND.addAll(List.of("boss.0", "boss.1", "boss.2", "boss.3", "boss.4", "boss.5", "floor.1"));
            }
            log("jumped from here on: the six of the castle and the floors are only said to be won");
         }
      }
      return Set.of("on the road", "the last camp", "near the camp", "in the camp", "through the gate", "before the causeway", "in the court").contains(beat);
   }

   private static int fought;
   private static float least = 1.0F;

   /** The Lord on the shoal, really there: false once he has fallen or does not come. */
   private static boolean vael() {
      fought++;
      tick();
      LivingEntity he = level.getEntitiesOfClass(LivingEntity.class, hunter.getBoundingBox().inflate(190.0, 120.0, 190.0), one -> !(one instanceof ServerPlayer) && one.getType().toShortString().equals("ava_lord")).stream().findFirst().orElse(null);
      if (he == null || !he.isAlive()) {
         if (fought < 400 || he != null) {
            go(Spots.get(level, "ash.ray").at(), 6.0);
            return true;
         }
      } else {
         if (SAID.add("vael")) {
            check("he rises when a hunter comes", true);
            log("the shoal: " + EndingShoal.built(level) + " of " + EndingShoal.pieces() + " pieces stand");
         }
         hunter.setHealth(hunter.getMaxHealth());
         least = Math.min(least, he.getHealth() / he.getMaxHealth());
         Vec3 by = he.position().add(2.0, 0.0, 0.0);
         hunter.setPos(by.x, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (int)Math.floor(by.x), (int)Math.floor(by.z)), by.z);
         hunter.setOnGround(true);
         if (fought % 12 == 0) {
            hunter.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, he.getEyePosition());
            he.invulnerableTime = 0;
            he.hurt(level.damageSources().playerAttack(hunter), he.getMaxHealth() * 0.04F);
         }
         if (fought < 4000) {
            return true;
         }
      }
      check("the Lord on the shoal is really beaten (least health " + least + ")", false);
      log("jumped: he is only said to be won");
      EndingWatch.pretend = PRETEND;
      PRETEND.add("mist");
      PRETEND.add("vael");
      return false;
   }

   private static int blows;

   /** Who strikes the hunter outside a chapter's own fights. */
   @SubscribeEvent
   public static void onBlow(net.neoforged.neoforge.event.entity.living.LivingDamageEvent.Post event) {
      if (ON && hunter != null && event.getEntity() == hunter && Set.of("c4_choice", "c4_home", "c5_road", "c5_camp", "c2_plan", "line", "c4_road", "c6_mist", "c6_inn").contains(Steps.now(hunter)) && blows++ < 40) {
         Entity by = event.getSource().getEntity();
         log("a blow in {} / {}: {} of {} by {}{}", Steps.now(hunter), beat(), (int)event.getNewDamage(), (int)hunter.getMaxHealth(), event.getSource().getMsgId(),
            by == null ? "" : " of " + by.getType().toShortString() + " at " + by.blockPosition().toShortString() + (by instanceof Chapter4Greer she ? " in mode " + she.mode() + (Chapter4Greer.of(hunter) == she ? "" : ", not the hunter's own") : ""));
         if (by != null && by.distanceTo(hunter) > 64.0F) { // nobody strikes from that far: where does it come from?
            Campaign.LOG.info("[field sequence] from here:", new Throwable());
         }
      }
   }

   // ---------------------------------------------------------------- a hunter who only follows the marks

   private static Object feet;
   private static Method wayOf;
   private static List<Vec3> way;
   private static Vec3 wayTo;
   private static int wayAt, wayAge;

   private static void tick() {
      hunter.tickCount++;
      level.getChunkSource().move(hunter);
      NeoForge.EVENT_BUS.post(new PlayerTickEvent.Post(hunter));
      hunter.invulnerableTime = Math.max(0, hunter.invulnerableTime - 1);
   }

   @SuppressWarnings("unchecked")
   private static void follow() {
      tick();
      Play p = Stage.of(hunter);
      String beat = beat();
      if (p == null) {
         if (inStep > 300) {
            check("the scene of " + step + " begins", false);
            over();
         }
         return;
      }
      if (!beat.equals(beatWas)) {
         beatWas = beat;
         stood = 0;
      }
      if (++stood > 14000) { // the longest way between two marks is two thousand blocks
         check(step + " goes on at \"" + beat + "\" (the hunter at " + hunter.blockPosition().toShortString() + ", " + near() + ", marks " + get(Play.class, p, "way") + ", talk " + (Talk.talking(hunter) ? Talk.node(hunter) : "none") + ")", false);
         over();
         return;
      }
      if (Talk.talking(hunter)) {
         if (whole % 9 == 0) {
            String node = Talk.node(hunter);
            int serial = Talk.serial(hunter), pick = (ASKED.merge(step + beat + node, 1, Integer::sum) - 1) % 4;
            Talk.pick(hunter, serial, pick);
            if (Talk.talking(hunter) && Talk.serial(hunter) == serial) {
               Talk.pick(hunter, serial, 0);
            }
         }
         return;
      }
      List<String> marks = (List<String>)get(Play.class, p, "way");
      if (beat.startsWith("lead ")) {
         String spot = beat.substring(beat.lastIndexOf(' ') + 1);
         Entity who = p.actor(beat.split(" ")[1]);
         if (who.position().distanceTo(p.spot(spot).at()) < 6.0 || hunter.distanceTo(who) > 4.0) {
            go(p.spot(spot).at(), 2.0);
         }
      } else if (beat.startsWith("near ") && p.has(beat.substring(5))) {
         go(p.spot(beat.substring(5)).at(), 1.5);
      } else if (!marks.isEmpty()) {
         String to = marks.get(0);
         if (to.startsWith("@")) {
            Entity who = p.actor(to.substring(1));
            if (go(who.position(), 2.5) && stood % 20 == 0) {
               NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.EntityInteract(hunter, net.minecraft.world.InteractionHand.MAIN_HAND, who));
            }
         } else if (p.has(to)) {
            go(p.spot(to).at(), 1.5);
         }
      } else if (stood == 1200) {
         log("no mark on the screen in {} / {} for a minute", step, beat);
      }
   }

   /** On foot, block by block where there is a way; far goals in pieces. Where there is none it is said, and the hunter goes over it. */
   private static boolean go(Vec3 to, double near) {
      if (hunter.position().subtract(to).horizontalDistance() <= near && Math.abs(hunter.getY() - to.y) < 3.0) {
         way = null;
         return true;
      }
      if (hunter.isPassenger()) {
         hunter.stopRiding();
      }
      wayAge++;
      if (way == null || wayAt >= way.size() || wayTo.distanceTo(to) > 1.5 && wayAge > 20) {
         Vec3 from = hunter.position(), by = to.subtract(from).multiply(1.0, 0.0, 1.0);
         wayTo = to;
         wayAt = wayAge = 0;
         boolean piece = by.length() > 90.0;
         if (by.length() < 2.5 && Math.abs(from.y - to.y) < 1.5) { // one step across a corner: too short to be a way
            way = null;
            hunter.setPos(to);
            return true;
         }
         Vec3 goal = to;
         Vec3 ahead = piece ? from.add(by.normalize().scale(72.0)) : to;
         if (!level.hasChunkAt(BlockPos.containing(ahead)) || !level.hasChunkAt(BlockPos.containing(from))) {
            way = null; // the game runs far faster here than the land is read
            return false;
         }
         if (piece) { // the next dry piece of it, straight ahead or a little to the side
            for (int i = 0; i < 9; i++) {
               Vec3 at = from.add(by.normalize().yRot((float)Math.toRadians((i % 2 == 0 ? 1 : -1) * (i + 1) / 2 * 12)).scale(56.0));
               int x = (int)Math.floor(at.x), z = (int)Math.floor(at.z);
               goal = new Vec3(x + 0.5, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), z + 0.5);
               if (level.getFluidState(BlockPos.containing(goal).below()).isEmpty()) {
                  break;
               }
            }
         }
         way = way(from, goal, piece ? 6.0 : near);
         if (way == null || way.size() < 2) {
            if (SAID.add("way " + step + beat())) {
               if (piece) {
                  log("no way on foot in {} / {} from {} straight on to {}: the hunter goes over it", step, beat(), hunter.blockPosition().toShortString(), BlockPos.containing(goal).toShortString());
               } else {
                  check("there is a way on foot in " + step + " / " + beat() + " from " + hunter.blockPosition().toShortString() + " to " + BlockPos.containing(goal).toShortString(), false);
               }
            }
            way = null;
            hunter.setPos(goal);
            return !piece;
         }
      }
      double left = 0.4;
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

   @SuppressWarnings("unchecked")
   private static List<Vec3> way(Vec3 from, Vec3 to, double near) {
      try {
         return (List<Vec3>)wayOf.invoke(feet, from, to, near, null, 0.0);
      } catch (ReflectiveOperationException e) {
         throw new IllegalStateException(e);
      }
   }

   private static String beat() {
      Play p = hunter == null ? null : Stage.of(hunter);
      if (p == null) {
         return "nothing";
      }
      int i = (int)get(Play.class, p, "at");
      List<?> beats = (List<?>)get(Scene.class, p.scene, "beats");
      return i >= beats.size() ? "the end" : (String)get(beats.get(i).getClass(), beats.get(i), "name");
   }

   // ---------------------------------------------------------------- the map itself, and every arrival

   private static final List<String> STOPS = List.of("road.cart", "town.square", "pit.gate", "c2.bar.from", "c2.gate", "madder.line.start", "madder.square", "yard.way.start", "yard.gate", "c5.start", "c5.gate", "ash.edge", "ash.inn", "ash.street", "ash.shoal", "ash.foot", "vale.mouth", "keep.front", "keep.hall", "road.hill");
   private static int stop = -1, waited;

   private static void look() {
      if (stop < 0) {
         int people = ((Map<?, ?>)get(roll(), call(roll(), "of", level), "ids")).size();
         log("people already on the roll of the map: {}", get(roll(), call(roll(), "of", level), "ids"));
         check("nobody of a test is on the roll (" + people + ")", people == 0);
         enter();
         check("a fresh hunter has no step", Steps.now(hunter).isEmpty());
         stop = 0;
         waited = 0;
      }
      level.getChunkSource().move(hunter);
      if (++waited < 260) {
         return;
      }
      waited = 0;
      if (stop > 0) {
         String spot = STOPS.get(stop - 1), fault = MapMaker.fault(level, Spots.get(level, spot).at());
         if (!fault.isEmpty()) {
            log("{}:{}", spot, fault);
         }
         Map<String, String> who = new java.util.TreeMap<>();
         level.getEntitiesOfClass(Entity.class, hunter.getBoundingBox().inflate(120.0), one -> one != hunter && !(one instanceof net.minecraft.world.entity.animal.Animal)).forEach(one -> who.merge(one.getType().toShortString(), "1 first at " + one.blockPosition().toShortString(), (a, b) -> (Integer.parseInt(a.split(" ")[0]) + 1) + a.substring(a.indexOf(' '))));
         log("who is at {} besides animals: {}", spot, who);
         // what the land itself has put there, above the ground
         net.minecraft.world.level.ChunkPos mid = new net.minecraft.world.level.ChunkPos(hunter.blockPosition());
         for (int x = -9; x <= 9; x++) {
            for (int z = -9; z <= 9; z++) {
               var chunk = level.getChunkSource().getChunkNow(mid.x + x, mid.z + z);
               if (chunk == null) {
                  continue;
               }
               chunk.getAllStarts().forEach((structure, start) -> {
                  String name = String.valueOf(level.registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.STRUCTURE).getKey(structure));
                  if (start.isValid() && start.getBoundingBox().maxY() > hunter.getY() - 12.0 && SAID.add(name + start.getBoundingBox())) {
                     log("near {} the land has a {} of {} pieces: {}", spot, name, start.getPieces().size(), start.getBoundingBox());
                     if (name.contains("village")) {
                        start.getPieces().forEach(one -> log("   {}", one.getBoundingBox()));
                     }
                  }
               });
            }
         }
      }
      if (stop >= STOPS.size()) {
         over();
         return;
      }
      last = new Vec3(0.0, -9999.0, 1.0E7);
      step = "looked at";
      tickBegan = System.nanoTime();
      Vec3 to = Spots.get(level, STOPS.get(stop++)).at();
      hunter.setPos(to);
      level.getChunkSource().move(hunter);
      level.getChunkAt(BlockPos.containing(to)); // the game itself stands still for the chunk a player is in
   }

   private static Class<?> roll() {
      try {
         return Class.forName("com.huntercampaign.people.People$Roll");
      } catch (ClassNotFoundException e) {
         throw new IllegalStateException(e);
      }
   }

   // ---------------------------------------------------------------- the end

   private static void over() {
      told();
      check("no place was built again (" + builds + ")", builds == 0);
      if (PART > 0) {
         int good = (int)get(TESTS[PART], null, "passed"), bad = (int)get(TESTS[PART], null, "failed");
         log("the chapter's own test says: {} passed, {} failed", good, bad);
         passed += good;
         failed += bad;
         log("nobody had a way: {}", get(cast(), null, "SET_DOWN"));
         if (hunter != null) {
            call(Stage.class, "leftGame", hunter); // as somebody who leaves the game here
            Talk.close(hunter);
            hunter.stopRiding();
            try {
               NbtIo.writeCompressed(hunter.saveWithoutId(new CompoundTag()), HANDED);
            } catch (java.io.IOException e) {
               throw new IllegalStateException(e);
            }
         }
      }
      end();
   }

   private static Class<?> cast() {
      try {
         return Class.forName("com.huntercampaign.scenes.Cast");
      } catch (ClassNotFoundException e) {
         throw new IllegalStateException(e);
      }
   }

   private static void end() {
      if (hunter != null) {
         hunter.discard();
         level.removePlayerImmediately(hunter, Entity.RemovalReason.DISCARDED);
         hunter = null;
      }
      log("{}: {} passed, {} failed", failed == 0 ? "PASSED" : "FAILED", passed, failed);
      finished = true;
   }
}
