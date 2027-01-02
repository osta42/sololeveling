package com.huntercampaign.chapters;

import com.huntercampaign.Campaign;
import com.huntercampaign.Company;
import com.huntercampaign.Fields;
import com.huntercampaign.Steps;
import com.huntercampaign.Story;
import com.huntercampaign.Talk;
import com.huntercampaign.people.Folk;
import com.huntercampaign.people.People;
import com.huntercampaign.places.Spots;
import com.huntercampaign.scenes.Play;
import com.huntercampaign.scenes.Scene;
import com.huntercampaign.scenes.Stage;
import com.mojang.authlib.GameProfile;
import com.sololeveling.Floors;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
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
 * Chapters 6 to 8 from the mist to the last evening, three times, each with other earlier choices: on a flat field, with the
 * bosses and floors only said to be won (neither castle nor floors stand on it). :campaign:runFieldServer -Pfield=ending.
 */
@EventBusSubscriber(modid = Campaign.MODID)
@GameTestHolder("hunter_ending")
public final class EndingTest {
   private static final boolean ON = Fields.on("ending");

   private static final class Hunter extends FakePlayer {
      Hunter(ServerLevel level, String name) {
         super(level, new GameProfile(UUID.nameUUIDFromBytes(name.getBytes()), name));
      }

      @Override
      public void teleportTo(double x, double y, double z) {
         this.setPos(x, y, z);
      }
   }

   private record Run(String name, Map<String, String> before, String with, boolean trust, String corin) {
   }

   private static final List<Run> RUNS = List.of(
      new Run("work", Map.of("ruddock.end", "work", "foes.cold", "friend", "c2.wat", "town", "c3.phial", "greer", "c4.end", "broken", "ivo.end", "leads", "past", "mender", "e.cistern", "yes"), "greer", true, "better"),
      new Run("town", Map.of("ruddock.end", "town", "foes.cold", "beaten", "c2.wat", "greer", "c3.phial", "town", "c4.end", "broken", "ivo.end", "home", "past", "quiet"), "marrit", false, "gone"),
      new Run("walk", Map.of("ruddock.end", "walk", "foes.cold", "sneaked", "c2.wat", "town", "c3.phial", "town", "c4.end", "rung", "ivo.end", "stays", "past", "soldier"), "ruddock", true, "gone"));
   private static final List<String> ROAD = List.of("c6_mist", "c6_inn", "c6_night", "c6_town", "c6_ray", "c6_foot", "c7_pass", "c7_west", "c7_bridge", "c7_doors", "c7_up", "c7_throne", "c7_who",
      "c8_down", "c8_5", "c8_10", "c8_12", "c8_15", "c8_18", "c8_19", "c8_20", "c8_up", "c8_home", "c8_ring");
   /** Where the hunter goes at a step, one after the other, again and again. */
   private static final Map<String, List<String>> GOES = Map.ofEntries(Map.entry("c6_mist", List.of("ash.wall", "ash.edge")), Map.entry("c6_inn", List.of("ash.edge", "ash.inn")), Map.entry("c6_night", List.of("ash.inn", "ash.fire")),
      Map.entry("c6_town", List.of("ash.street", "ash.tents", "ash.crooked")), Map.entry("c6_ray", List.of("ash.shoal")), Map.entry("c6_foot", List.of("ash.foot")), Map.entry("c7_pass", List.of("vale.mouth")),
      Map.entry("c7_west", List.of("vale.gate")), Map.entry("c7_bridge", List.of("keep.front", "keep.warden")), Map.entry("c7_doors", List.of("keep.court", "keep.hall", "keep.door")),
      Map.entry("c7_up", List.of("keep.chapel", "keep.upper", "keep.throne")), Map.entry("c7_throne", List.of("keep.throne")), Map.entry("c7_who", List.of("keep.hall", "keep.stone")), Map.entry("c8_up", List.of("keep.front")),
      Map.entry("c8_home", List.of("town.square")), Map.entry("c8_ring", List.of("town.bellpost", "town.table.1")));
   private static final Map<String, List<String>> WINS = Map.of("c6_mist", List.of("mist"), "c6_ray", List.of("vael"), "c7_bridge", List.of("boss.0"), "c7_doors", List.of("boss.1", "boss.2"), "c7_up", List.of("boss.3", "boss.4", "boss.5"));

   private static ServerLevel level;
   private static Hunter hunter;
   private static Run run;
   private static int at = -1, passed, failed, inStep, talked, used, left;
   private static String step = "";
   private static boolean started, finished;
   private static final Map<String, Integer> SAID = new HashMap<>();
   private static final Set<String> MET = new HashSet<>(), NODES = new HashSet<>();

   private EndingTest() {
   }

   @GameTest(templateNamespace = "solo_leveling", template = "selftest", timeoutTicks = 400000)
   @PrefixGameTestTemplate(false)
   public static void ending(GameTestHelper helper) {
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
      Campaign.LOG.info("[field ending] {} {}: {}", good ? "ok  " : "FAIL", run == null ? "before" : run.name, what);
   }

   @SubscribeEvent
   public static void onTick(ServerTickEvent.Post event) {
      if (!ON || finished || event.getServer().getTickCount() < 60) {
         return;
      }
      try {
         if (!started) {
            started = true;
            level = event.getServer().overworld();
            level.getServer().setDifficulty(net.minecraft.world.Difficulty.NORMAL, true);
            lay();
         } else if (event.getServer().getTickCount() > 140) {
            if (hunter == null) {
               next();
            } else {
               one();
            }
         }
      } catch (RuntimeException e) {
         Campaign.LOG.error("[field ending] broke at {} / {}", step, beat(), e);
         check("nothing breaks (" + step + " / " + beat() + ")", false);
         over();
      }
   }

   // ---------------------------------------------------------------- the field

   private static void lay() {
      BlockPos zero = Fields.origin("ending");
      for (int x = -48; x <= 224; x += 16) {
         for (int z = -336; z <= 240; z += 16) {
            level.setChunkForced(zero.getX() + x >> 4, zero.getZ() + z >> 4, true);
         }
      }
      BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
      for (int x = -40; x <= 216; x++) {
         for (int z = -330; z <= 236; z++) {
            if (z >= -24 || z <= -250) {
               level.setBlock(p.set(zero.getX() + x, zero.getY() - 1, zero.getZ() + z), Blocks.GRASS_BLOCK.defaultBlockState(), 2 | 16);
            }
         }
      }
      EndingSpots.field = zero;
      EndingSpots.all(level);
      // a wall on two sides of where the side stories of the castle want one
      for (String by : List.of("keep.court", "keep.hall", "keep.chapel", "keep.door")) {
         BlockPos at = BlockPos.containing(Spots.get(level, by).at());
         for (BlockPos q : BlockPos.betweenClosed(at.offset(-9, 0, -4), at.offset(-9, 3, 4))) {
            level.setBlock(q, Blocks.STONE_BRICKS.defaultBlockState(), 2 | 16);
            level.setBlock(q.offset(18, 0, 0), Blocks.STONE_BRICKS.defaultBlockState(), 2 | 16);
         }
      }
      BlockPos town = zero.offset(20, 0, -290);
      spot("town.square", town, 0, 0, 0);
      spot("town.bellpost", town, 8, 0, 180);
      level.setBlock(BlockPos.containing(Spots.get(level, "town.bellpost").at()).offset(-1, 4, -2), Blocks.TRIPWIRE_HOOK.defaultBlockState(), 2 | 16);
      spot("town.posthouse.door", town, 20, 10, 0);
      spot("town.posthouse.bed", town, 22, 14, 0);
      spot("road.hill", town, 120, -10, 90);
      for (int i = 1; i <= 14; i++) {
         spot("town.table." + i, town, -12 + i % 7 * 2, i <= 7 ? 12 : 15, i <= 7 ? 0 : 180);
      }
      for (int i = 1; i <= 12; i++) {
         spot("town.home." + i, town, -30 + i * 5, -22, 0);
         spot("town.walk." + i, town, -24 + i * 4, -8, 0);
      }
   }

   private static void spot(String name, BlockPos town, int x, int z, float yaw) {
      Spots.set(level, name, Vec3.atBottomCenterOf(town.offset(x, 0, z)), yaw);
   }

   private static AABB all() {
      return new AABB(Fields.origin("ending")).inflate(390.0, 60.0, 390.0);
   }

   // ---------------------------------------------------------------- a run

   private static void next() {
      if (++at == 0) {
         List<String> faults = Talk.faults().stream().filter(one -> one.startsWith("c6_") || one.startsWith("c7_") || one.startsWith("c8_")).toList();
         faults.forEach(one -> Campaign.LOG.info("[field ending] talk: {}", one));
         check("the talks are whole", faults.isEmpty());
         check("every spot of the ending is set", EndingSpots.names().stream().allMatch(one -> Spots.get(level, one) != null));
         check("every step has its scene", scenes().keySet().containsAll(ROAD));
         Map<String, List<String>> lift = lines(EndingLift.TALK);
         List<String> silent = EndingLift.all().stream().filter(one -> lift.getOrDefault(one, List.of()).isEmpty()).toList(), idle = lift.keySet().stream().filter(one -> !EndingLift.all().contains(one)).toList();
         check("whoever waits by the lift has a word after every floor (none for " + silent + ", never said " + idle + ")", silent.isEmpty() && idle.isEmpty());
         Campaign.LOG.info("[field ending] stand-ins for {}; words {}", EndingFolk.missing(), EndingWords.expected());
      }
      if (at >= RUNS.size()) {
         Campaign.LOG.info("[field ending] {}: {} passed, {} failed", failed == 0 ? "PASSED" : "FAILED", passed, failed);
         finished = true;
         EndingWatch.pretend = null;
         return;
      }
      run = RUNS.get(at);
      EndingWatch.pretend = new HashSet<>();
      Floors.setCleared(level.getServer(), 0);
      hunter = new Hunter(level, "Ending" + run.name);
      hunter.setPos(Spots.get(level, "ash.wall").at());
      level.addNewPlayer(hunter);
      hunter.setGameMode(GameType.SURVIVAL);
      Set<UUID> tested = EndingBridge.tested();
      if (tested != null) {
         tested.add(hunter.getUUID());
      }
      run.before.forEach(Story.of(hunter)::set);
      com.sololeveling.Sys.data(hunter).level = 85;
      SAID.clear();
      MET.clear();
      step = "";
      inStep = talked = 0;
      left = 50;
      check("the story can begin at the mist", Steps.jump(hunter, "c6_mist"));
      Company.join(hunter);
   }

   @SuppressWarnings("unchecked")
   private static Map<String, Scene> scenes() {
      return (Map<String, Scene>)EndingBridge.field(Scene.class.getName(), "ALL", null);
   }

   @SuppressWarnings("unchecked")
   private static Map<String, List<String>> lines(String talk) {
      Map<String, List<String>> all = new HashMap<>();
      if (EndingBridge.field("com.huntercampaign.scenes.Lines", "all", null) instanceof Map<?, ?> read) {
         ((Map<String, List<String>>)read).forEach((name, lines) -> {
            if (name.startsWith(talk + "/")) {
               all.put(name.substring(talk.length() + 1), lines);
            }
         });
      }
      return all;
   }

   private static String beat() {
      Play p = hunter == null ? null : Stage.of(hunter);
      if (p == null || !(EndingBridge.field(Play.class.getName(), "at", p) instanceof Integer i) || !(EndingBridge.field(Scene.class.getName(), "beats", p.scene) instanceof List<?> beats) || i >= beats.size()) {
         return "nothing";
      }
      return String.valueOf(EndingBridge.field(Scene.Beat.class.getName(), "name", beats.get(i)));
   }

   private static void one() {
      inStep++;
      hunter.tickCount++;
      level.getChunkSource().move(hunter);
      Company.onTick(new PlayerTickEvent.Post(hunter));
      if (inStep % 20 == 0) {
         EndingScenes.tick(hunter);
      }
      String now = Steps.now(hunter);
      if (now.equals("end") && Stage.of(hunter) != null && inStep < 6000) {
         return; // the last scene closes first
      }
      if (!now.equals(step)) {
         if (!step.isEmpty()) {
            Campaign.LOG.info("[field ending] {} {} done after {} s", run.name, step, inStep / 20);
            int i = ROAD.indexOf(step);
            check(step + " leads on", now.equals(i + 1 < ROAD.size() ? ROAD.get(i + 1) : "end"));
            after(step);
         }
         step = now;
         inStep = 0;
         if (now.equals("end")) {
            last();
            over();
            return;
         }
      }
      if (inStep > 6000) {
         check(step + " comes to its end (it stands at " + beat() + ", talk " + Talk.node(hunter) + ")", false);
         over();
         return;
      }
      Play p = Stage.of(hunter);
      if (p == null) {
         return;
      }
      if (EndingBridge.field(Play.class.getName(), "broken", p) instanceof Integer broken && broken > 0 && MET.add("broken " + step)) {
         check("no beat of " + step + " breaks (" + beat() + ")", false);
      }
      if (run.name.equals("work") && inStep == left) { // the game is left in the middle, and comes back
         left = 50 + ROAD.indexOf(step) % 4 * 45;
         EndingBridge.call(Stage.class.getName(), "leftGame", null, new Class<?>[] {net.minecraft.server.level.ServerPlayer.class}, hunter);
         Talk.close(hunter);
         return;
      }
      if (inStep % 12 == 0) {
         // the spots of the field lie 44 blocks from each other, and the town far from all of them
         for (Mob one : level.getEntitiesOfClass(Mob.class, hunter.getBoundingBox().inflate(130.0, 40.0, 130.0))) {
            MET.add(step + " " + (one instanceof Folk folk ? folk.who() : one instanceof Chapter4Hand hand ? "hand." + hand.who() : one instanceof com.huntercampaign.Ruddock ? "ruddock" : one instanceof com.huntercampaign.Tess ? "tess" : ""));
         }
      }
      if (Talk.talking(hunter)) {
         NODES.add(Talk.node(hunter));
         if (++talked % 8 == 0) {
            answer();
         }
         return;
      }
      walk();
      hands();
   }

   /** The answer after the one given here last time; who shall come along is settled by the run. */
   private static void answer() {
      String node = Talk.node(hunter);
      int pick = SAID.merge(step + node, 1, Integer::sum) - 1;
      int serial = Talk.serial(hunter);
      if (step.equals("c7_who") && node.equals("start")) {
         // tess 0, marrit 1, then ruddock and greer, where they can be chosen
         pick = run.with.equals("marrit") ? 1 : run.with.equals("ruddock") ? 2 : 3;
      } else if (step.equals("c7_throne") && node.equals("now") || node.equals("know")) {
         pick = 0;
      }
      for (int i = pick % 6; i >= 0 && Talk.serial(hunter) == serial; i--) {
         if (i < answers()) {
            Talk.pick(hunter, serial, i);
         }
      }
   }

   private static int answers() {
      return EndingBridge.field(Talk.class.getName(), "OPEN", null) instanceof Map<?, ?> open && open.get(hunter.getUUID()) instanceof Record one
         && EndingBridge.call(one.getClass().getName(), "answers", one, new Class<?>[0]) instanceof List<?> list ? list.size() : 0;
   }

   private static void walk() {
      List<String> to = step.startsWith("c8_") && !GOES.containsKey(step) ? List.of("lift.hall") : GOES.get(step);
      if (inStep % 50 == 20) {
         String spot = to.get(inStep / 50 % to.size());
         if (beat().equals("at the table")) {
            spot = "town.table.1";
         }
         // not home before the cart has gone there
         hunter.setPos(Spots.get(level, spot).at().add(0.6, 0.0, 0.6));
      }
      if (inStep == 65 && EndingWatch.pretend != null && step.startsWith("c8_") && !GOES.containsKey(step)) { // and what lies between, in two of the three runs
   int next = step.equals("c8_down") ? 1 : Integer.parseInt(step.substring(3));
   if (!run.name.equals("walk")) {
      for (int one = 1; one < next; one++) {
         EndingWatch.pretend.add("floor." + one);
      }
   }
   int here = level.getEntitiesOfClass(com.huntercampaign.scenes.Thing.class, hunter.getBoundingBox().inflate(90.0), one -> EndingLift.used(hunter, one)).size();
   check("what they pass the time with lies by the lift before floor " + next + " (" + here + ")", here == 1);
}
      if (inStep % 60 == 59 && inStep > 100 && EndingWatch.pretend != null) { // null: what is won there is really won (SequenceTest)
         List<String> wins = WINS.getOrDefault(step, step.startsWith("c8_") && !GOES.containsKey(step) ? List.of(step.equals("c8_down") ? "floor.1" : "floor." + step.substring(3)) : List.of());
         wins.stream().filter(one -> !EndingWatch.pretend.contains(one)).findFirst().ifPresent(one -> {
            if (one.startsWith("floor.")) {
               int floor = Integer.parseInt(one.substring(6));
               check("floor " + floor + " can be entered (" + Floors.cleared(level.getServer()) + " cleared) and the last one is not given away", Floors.cleared(level.getServer()) >= floor - 1 && Floors.cleared(level.getServer()) < 20);
            }
            EndingWatch.pretend.add(one);
         });
      }
   }

   /** Uses whatever and whoever is near, one after the other. */
   private static void hands() {
      if (inStep % 12 != 0) {
         return;
      }
      if (beat().equals("the bell")) {
         BlockPos post = BlockPos.containing(Spots.get(level, "town.bellpost").at());
         for (BlockPos q : BlockPos.betweenClosed(post.offset(-4, 0, -4), post.offset(4, 6, 4))) {
            if (level.getBlockState(q).is(Blocks.BELL)) {
               MET.add("bell");
               Ending8.rings(hunter, q.immutable());
               return;
            }
         }
      }
      List<Entity> near = level.getEntitiesOfClass(Entity.class, hunter.getBoundingBox().inflate(14.0), one -> one != hunter);
      if (!near.isEmpty()) {
         // whoever has a side story's mark over the head comes first, as for somebody who looks at the screen
         Entity one = near.stream().filter(it -> !EndingSides.talk(hunter, it).isEmpty()).findFirst().filter(it -> used % 2 == 0).orElse(near.get(used % near.size()));
         used++;
         if (one instanceof com.huntercampaign.scenes.Thing thing && thing.label().startsWith("A bare")) {
            return; // each run does something else with the letter: see sides
         }
         if (EndingSides.used(hunter, one)) {
            return;
         }
         EndingBridge.call(Stage.class.getName(), "used", null, new Class<?>[] {net.minecraft.server.level.ServerPlayer.class, Entity.class}, hunter, one);
      }
   }

   // ---------------------------------------------------------------- what must be true

   private static boolean met(String who) {
      return MET.contains(step + " " + EndingFolk.of(who));
   }

   private static void after(String done) {
      Story story = Story.of(hunter);
      switch (done) {
         case "c6_mist" -> check("trust and the end of it follow from the earlier choices", story.get("e.trust").equals(run.trust ? "yes" : "no") && story.get("e.corin").equals(run.corin));
         case "c6_night" -> {
            check("whoever keeps the fire is the one that was chosen", run.name.equals("work") ? met("ansel") : run.name.equals("walk") ? met("ruddock") : !met("ansel") && !met("ruddock"));
            check("what was said by the fire is kept (" + story.get("c6.host") + ", " + story.get("c6.after") + ", " + story.get("c6.bill") + ")", !story.get("c6.host").isEmpty() && !story.get("c6.after").isEmpty() && !story.get("c6.bill").isEmpty());
         }
         case "c6_foot" -> check("the answer is kept", !story.get("c6.said").isEmpty());
         case "c7_pass" -> {
            check("Marrit and Hesper are in the pass", met("marrit") && met("hesper"));
            check("and who else was chosen, and nobody else", met("ruddock") == !run.name.equals("town") && met("ansel") == run.name.equals("town") && met("wat") == !run.name.equals("town") && met("ivo") == run.name.equals("work"));
         }
         case "c7_doors" -> check("the letter is read where there is one", story.get("c7.letter").isEmpty() == !run.name.equals("town"));
         case "c7_up" -> sides(story);
         case "c7_throne" -> check("Greer's story is over (" + story.get("c7.greer") + ")", met("greer") && !story.get("c7.greer").isEmpty() && story.get("c7.drew").isEmpty() == run.trust && hunter.getHealth() > 0.0F);
         case "c7_who" -> check("who waits is kept (" + story.get("c7.with") + ")", story.get("c7.with").equals(run.with));
         case "c8_5" -> check("whoever was chosen waits by the lift", met(run.with));
         case "c8_18" -> check("the floors between are spoken of where they were won (" + story.get("c8.heard") + ")", story.get("c8.heard").equals(run.name.equals("walk") ? "" : "2 3 4 6 7 8 9 11 13 14 16 17"));
case "c8_up" -> check("they stand outside", met("marrit") && !story.get("c8.stopped").isEmpty());
         case "c8_home" -> check("the cart has brought the hunter home", EndingScenes.home(hunter));
         default -> {
         }
      }
   }

   /** The numbers in the walls and the letter for the castle: what the hunter has not come upon by now is looked for here. */
   private static void sides(Story story) {
      check("the letter was given in the pass (" + story.get("c7.post") + ")", !story.get("c7.post").isEmpty());
      for (String by : List.of("keep.court", "keep.hall", "keep.chapel", "keep.door")) {
         hunter.setPos(Spots.get(level, by).at());
         EndingSides.tick(hunter);
         for (com.huntercampaign.scenes.Thing one : level.getEntitiesOfClass(com.huntercampaign.scenes.Thing.class, hunter.getBoundingBox().inflate(44.0))) {
            check("a mark stands by " + one.label(), !EndingSides.marks(hunter).isEmpty());
            Talk.close(hunter);
            if (!EndingSides.used(hunter, one) || !Talk.talking(hunter)) {
               continue;
            }
            if (run.name.equals("town")) { // opened first, then taken down
               Talk.pick(hunter, Talk.serial(hunter), 1);
               Talk.pick(hunter, Talk.serial(hunter), 1);
            } else {
               Talk.pick(hunter, Talk.serial(hunter), run.name.equals("work") ? 0 : 2);
            }
         }
      }
      check("three house numbers are found and paid (" + story.get("c7.house.seen") + ")", story.holds("c7.houses=done") && story.holds("c7.paid.houses=yes"));
      check("the letter is delivered and paid (" + story.get("c7.post") + ")", (story.holds("c7.post=nail") || story.holds("c7.post=take")) && story.holds("c7.paid.post=yes"));
      check("a nailed letter hangs there", story.holds("c7.post=nail") == !level.getEntitiesOfClass(net.minecraft.world.entity.decoration.ItemFrame.class, hunter.getBoundingBox().inflate(44.0)).isEmpty());
      level.getEntitiesOfClass(net.minecraft.world.entity.decoration.ItemFrame.class, hunter.getBoundingBox().inflate(44.0)).forEach(Entity::discard);
      check("no mark and no line is left of them", EndingSides.marks(hunter).isEmpty() && EndingSides.lines(hunter).isEmpty());
   }

   private static void last() {
      Story story = Story.of(hunter);
      step = "c8_ring";
      check("the bell was rung by the hunter's hand", MET.contains("bell") && story.get("c8.rung").equals("yes"));
      check("the strokes are spoken of only if they were found", story.get("c8.strokes").isEmpty() == !run.name.equals("work"));
      check("everybody who is left sits at the table", met("osbert") && met("marrit") && met("posy") && met("ivo") && met("hesper") && met("greer") == run.trust && met("ruddock") == !run.name.equals("town"));
      check("Wat's mother stands behind his chair if he sits there", met("c5_sella") == met("wat"));
      boolean rung = story.holds("e.work=used");
      check("who came after Greer's bell, or from her yard, sits there as the choice at the pin was", met("plough") == rung && met("lace") == rung && met("hand.sorter") != rung && met("hand.bellows") != rung);
      check("the cook and both who speak of the cloth and of her boy are there", met("cook") && met("folk2") && met("folk4"));
      // the supper goes on after the last word, and is over once the hunter leaves the table
      List<Folk> eating = level.getEntitiesOfClass(Folk.class, hunter.getBoundingBox().inflate(60.0, 20.0, 60.0), one -> one.told() && one.stance() == com.huntercampaign.people.Stance.EAT);
      check("they sit on when the card is over (" + eating.size() + ")", eating.size() >= 5);
      check("whoever only stands behind a chair is not told to eat", eating.stream().noneMatch(one -> one.who().equals("c5_sella")));
      EndingScenes.tick(hunter);
      check("nobody gets up while the hunter sits there", eating.stream().allMatch(one -> one.isAlive() && one.told()));
      if (run.name.equals("town")) { // this one stays: after three minutes they get up all the same, and not before
         for (int second = 2; second <= 179; second++) {
            EndingScenes.tick(hunter);
         }
         check("a second before three minutes they still sit there", eating.stream().allMatch(one -> one.isAlive() && one.told()));
         for (int second = 180; second <= 182; second++) {
            EndingScenes.tick(hunter);
         }
         check("after three minutes they have got up", eating.stream().noneMatch(one -> one.isAlive() && one.told()));
      } else {
         net.minecraft.world.phys.Vec3 was = hunter.position();
         hunter.setPos(was.add(run.name.equals("work") ? 90.0 : 40.0, 0.0, 0.0));
         EndingScenes.tick(hunter);
         hunter.setPos(was);
      }
      List<String> held = level.getEntitiesOfClass(Folk.class, hunter.getBoundingBox().inflate(60.0, 20.0, 60.0), Folk::told).stream().map(Folk::who).toList();
      List<String> bench = level.getEntitiesOfClass(Folk.class, hunter.getBoundingBox().inflate(60.0, 20.0, 60.0), one -> !one.gone() && java.util.stream.IntStream.rangeClosed(1, 14).mapToObj(i -> Spots.get(level, "town.table." + i)).anyMatch(s -> s != null && s.at().distanceTo(one.position()) < 0.8)).stream().map(Folk::who).toList();
      check("nobody is left standing on a bench " + bench, bench.isEmpty());
      check("nobody is left sitting for ever " + held, held.isEmpty());
      check("the last answers are kept", !story.get("c8.after").isEmpty() && !story.get("c8.door").isEmpty() && !story.get("c8.greer").isEmpty());
      check("the last floor was never given away", Floors.cleared(level.getServer()) == 19);
   }

   private static void over() {
      if (hunter != null) {
         EndingBridge.call(Stage.class.getName(), "leftGame", null, new Class<?>[] {net.minecraft.server.level.ServerPlayer.class}, hunter);
         Talk.close(hunter);
         level.getEntitiesOfClass(Mob.class, all()).forEach(Entity::discard);
         hunter.discard();
         level.removePlayerImmediately(hunter, Entity.RemovalReason.DISCARDED);
      }
      People.home(level, "ansel");
      hunter = null;
   }
}
