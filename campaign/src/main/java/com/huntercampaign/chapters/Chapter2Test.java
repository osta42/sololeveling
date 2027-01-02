package com.huntercampaign.chapters;

import com.huntercampaign.Campaign;
import com.huntercampaign.Company;
import com.huntercampaign.Fields;
import com.huntercampaign.Steps;
import com.huntercampaign.Story;
import com.huntercampaign.Talk;
import com.huntercampaign.Tess;
import com.huntercampaign.people.People;
import com.huntercampaign.places.Places;
import com.huntercampaign.places.Spots;
import com.huntercampaign.scenes.Play;
import com.huntercampaign.scenes.Stage;
import com.mojang.authlib.GameProfile;
import com.sololeveling.Sys;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Chapter 2 from its first step to its last, twice, with both answers of scene 10: tests.sh chapter2, "[field chapter2]" in the log. */
@EventBusSubscriber(modid = Campaign.MODID)
@GameTestHolder("hunter_chapter2")
public final class Chapter2Test {
   /** In the land of seed 3220, with the real Threescore: :campaign:runViewsClient -Pviews=chapter2land -Pdir=land (client/Chapter2Land opens the world). */
   static final boolean LAND = System.getProperty("huntercampaign.views", "").equals("chapter2land");
   private static final boolean ON = LAND || Fields.on("chapter2");
   private static boolean there;

   private static final class Hunter extends FakePlayer {
      Hunter(ServerLevel level, String name) {
         super(level, new GameProfile(UUID.nameUUIDFromBytes(name.getBytes()), name));
      }

      @Override
      public void teleportTo(double x, double y, double z) {
         this.setPos(x, y, z);
      }

      @Override
      public void teleportTo(ServerLevel to, double x, double y, double z, float yaw, float pitch) {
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

   private record Run(String name, boolean skips, boolean falls, Map<String, Integer> answers) {
   }

   private static final List<Run> RUNS = List.of(
      new Run("town", false, true, Map.of("halt", 1, "where", 1, "back", 2, "ball", 0, "wrote", 0)),
      new Run("greer", true, false, Map.of("halt", 2, "where", 0, "back", 0, "what", 1, "ball", 1)));
   private static ServerLevel level;
   private static Hunter hunter;
   private static Run run;
   private static int at = -1, passed, failed, inStep, talked, longest;
   private static String step = "";
   private static boolean started;
   public static boolean finished;
   private static final Set<String> SEEN = new HashSet<>();
   private static Method feet;
   private static Object walker;
   private static List<Vec3> way;
   private static Vec3 wayTo;
   private static int wayAt;

   private Chapter2Test() {
   }

   @GameTest(templateNamespace = "solo_leveling", template = "selftest", timeoutTicks = 400000)
   @PrefixGameTestTemplate(false)
   public static void chapter2(GameTestHelper helper) {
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
      Campaign.LOG.info("[field chapter2] {} {}: {}", good ? "ok  " : "FAIL", run == null ? "before" : run.name, what);
   }

   private static void once(String what, boolean good) {
      if (SEEN.add(what)) {
         check(what, good);
      }
   }

   @SubscribeEvent
   public static void onTick(ServerTickEvent.Post event) {
      if (!ON || finished) {
         return;
      }
      try {
         if (!started) {
            if (event.getServer().getTickCount() > 40) {
               started = true;
               level = event.getServer().overworld();
               level.getServer().setDifficulty(net.minecraft.world.Difficulty.NORMAL, true);
               if (LAND) {
                  town();
               } else {
                  place();
               }
            }
         } else if (event.getServer().getTickCount() > 120) {
            if (hunter == null) {
               next();
            } else {
               one();
            }
         }
      } catch (RuntimeException | ReflectiveOperationException e) {
         Campaign.LOG.error("[field chapter2] broke at {} / {}", step, beat(), e);
         check("nothing breaks (" + step + " / " + beat() + ")", false);
         over();
      }
   }

   // ---------------------------------------------------------------- the place

   private static void place() throws ReflectiveOperationException {
      BlockPos zero = Chapter2.middle(level);
      if (!LAND) {
      for (net.minecraft.world.level.ChunkPos chunk : Chapter2Ahead.chunks(zero)) {
         level.setChunkForced(chunk.x, chunk.z, true);
      }
      for (int x = 48; x <= 160; x += 16) { // for the small Threescore
         for (int z = -240; z <= -160; z += 16) {
            level.setChunkForced(zero.getX() + x >> 4, zero.getZ() + z >> 4, true);
         }
      }
      Places.ALL.get("emptyfold").build(level);
      Map<BlockPos, BlockState> first = copy(zero);
      long began = System.nanoTime();
      Places.ALL.get("emptyfold").build(level);
      Campaign.LOG.info("[field chapter2] built again in {} ms", (System.nanoTime() - began) / 1000000);
      Map<BlockPos, BlockState> second = copy(zero);
      long other = first.entrySet().stream().filter(e -> second.get(e.getKey()) != e.getValue()).count();
      check("built twice it is the same (" + other + " blocks differ)", other == 0);
      }
      List<String> want = new ArrayList<>(List.of("c2.hill", "c2.gate", "c2.table", "c2.smoke", "c2.smoke.door", "c2.well", "c2.barn", "c2.barn.in", "c2.barn.tess", "c2.ladder", "c2.loft", "c2.wat", "c2.lodger", "c2.green", "c2.wake", "c2.camp", "c2.camp.1", "c2.camp.2", "c2.camp.3", "c2.camp.4", "c2.camp.5", "c2.dog",
         "c2.ball", "c2.shut", "c2.shut.in", "c2.bar", "c2.bar.from", "c2.bar.man", "c2.bar.horse", "c2.field", "c2.stone", "c2.table.end", "c2.east"));
      for (int n = 1; n <= 42; n++) {
         want.add("c2.seat." + n);
      }
      want.removeIf(one -> Spots.get(level, one) != null);
      check("every spot is there " + want, want.isEmpty());
      for (Map.Entry<String, Spots.Spot> e : Spots.under(level, "c2.").entrySet()) {
         if (!e.getKey().startsWith("c2.seat.")) {
            BlockPos p = BlockPos.containing(e.getValue().at());
            boolean free = level.getBlockState(p).getCollisionShape(level, p).isEmpty() && level.getBlockState(p.above()).getCollisionShape(level, p.above()).isEmpty();
            if (!free) {
               check("one can stand at " + e.getKey() + " (" + level.getBlockState(p) + ", " + level.getBlockState(p.above()) + ")", false);
            }
         }
      }
      feet();
      for (String[] w : new String[][]{{"c2.bar.from", "c2.field"}, {"c2.field", "c2.stone"}, {"c2.stone", "c2.gate"}, {"c2.gate", "c2.table"}, {"c2.table", "c2.smoke"}, {"c2.table", "c2.well"}, {"c2.seat.42", "c2.barn"}, {"c2.barn", "c2.barn.in"},
         {"c2.barn.in", "c2.loft"}, {"c2.barn", "c2.camp"}, {"c2.table", "c2.shut.in"}, {"c2.table", "c2.dog"}, {"c2.table", "c2.ball"}, {"c2.table", "c2.east"}}) {
         check("a way on foot from " + w[0] + " to " + w[1], way(Spots.get(level, w[0]).at(), Spots.get(level, w[1]).at(), 1.2) != null);
      }
      if (LAND) {
         return;
      }
      // a small Threescore beside it: only its spots
      int y = zero.getY();
      Vec3 town = new Vec3(zero.getX() + 110.5, Chapter2Scenes.ground(level, new Vec3(zero.getX() + 110.5, top(zero.getX() + 110, zero.getZ() - 200), zero.getZ() - 199.5)).y, zero.getZ() - 199.5);
      String[] names = {"town.square", "town.streetend", "town.bellpost", "town.founders", "town.inn", "road.hill"};
      for (int i = 0; i < names.length; i++) {
         Spots.set(level, names[i], town.add(i == 5 ? -30.0 : i * 6.0, 0.0, i % 2 * 5.0), 90.0F);
      }
   }

   private static void feet() throws ReflectiveOperationException {
      if (feet != null) {
         return;
      }
      Class<?> type = Class.forName("com.huntercampaign.scenes.ScenesFeet");
      Constructor<?> made = type.getDeclaredConstructor(ServerLevel.class);
      made.setAccessible(true);
      walker = made.newInstance(level);
      feet = type.getDeclaredMethod("way", Vec3.class, Vec3.class, double.class, Vec3.class, double.class);
      feet.setAccessible(true);
   }

   /** The real Threescore and its road; Emptyfold comes by itself, as it does for a hunter. */
   private static void town() throws ReflectiveOperationException {
      BlockPos town = com.huntercampaign.places.Town.origin;
      for (int x = town.getX() - 160 >> 4; x <= town.getX() + 160 >> 4; x++) {
         for (int z = town.getZ() - 160 >> 4; z <= town.getZ() + 160 >> 4; z++) {
            level.setChunkForced(x, z, true);
            level.getChunk(x, z);
         }
      }
      Places.ALL.get("town").build(level);
      Places.ALL.get("road").build(level);
      BlockPos hill = BlockPos.containing(Spots.get(level, "road.hill").at());
      for (int x = -4; x <= 4; x++) {
         for (int z = -4; z <= 4; z++) {
            level.setChunkForced((hill.getX() >> 4) + x, (hill.getZ() >> 4) + z, true);
         }
      }
      feet();
      Campaign.LOG.info("[field chapter2] the real Threescore stands");
   }

   private static int top(int x, int z) {
      return level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
   }

   private static Map<BlockPos, BlockState> copy(BlockPos zero) {
      Map<BlockPos, BlockState> all = new java.util.HashMap<>();
      int y = Spots.get(level, "c2.table") == null ? 64 : (int)Spots.get(level, "c2.table").at().y;
      for (BlockPos p : BlockPos.betweenClosed(zero.getX() - 64, y - 5, zero.getZ() - 50, zero.getX() + 64, y + 22, zero.getZ() + 50)) {
         all.put(p.immutable(), level.getBlockState(p));
      }
      return all;
   }

   @SuppressWarnings("unchecked")
   private static List<Vec3> way(Vec3 from, Vec3 to, double near) throws ReflectiveOperationException {
      return (List<Vec3>)feet.invoke(walker, from, to, near, null, 0.0);
   }

   // ---------------------------------------------------------------- a run

   private static void next() throws ReflectiveOperationException {
      if (++at == 0) {
         Chapter2Watch.worst = 0L;
         Chapter2Watch.slow = 0;
         List<String> faults = Talk.faults().stream().filter(f -> f.contains("c2_")).toList();
         faults.forEach(f -> Campaign.LOG.info("[field chapter2] talk: {}", f));
         check("the talks are whole", faults.isEmpty());
      }
      if (at >= RUNS.size()) {
         Campaign.LOG.info("[field chapter2] {}: {} passed, {} failed", failed == 0 ? "PASSED" : "FAILED", passed, failed);
         finished = true;
         return;
      }
      run = RUNS.get(at);
      SEEN.clear();
      hunter = new Hunter(level, "Chapter2" + run.name);
      Field spare = ServerPlayer.class.getDeclaredField("spawnInvulnerableTime");
      spare.setAccessible(true);
      spare.setInt(hunter, 0);
      hunter.setPos(Spots.get(level, "town.square").at());
      level.addNewPlayer(hunter);
      hunter.setGameMode(GameType.SURVIVAL);
      Sys.data(hunter).level = 10;
      Sys.applyAttributes(hunter);
      hunter.setHealth(hunter.getMaxHealth());
      Stage.TESTED.add(hunter.getUUID());
      Story.of(hunter).set("foes.cold", run.name.equals("town") ? "beaten" : "");
      Story.of(hunter).set("ruddock.end", run.name.equals("town") ? "town" : "walk");
      inStep = talked = longest = 0;
      step = "";
      way = null;
      check("the chapter begins", Steps.jump(hunter, "c2_plan"));
   }

   public static Entity hunter() {
      return hunter;
   }

   /** Step and beat, for the one who goes along and takes pictures. */
   public static String where() {
      return hunter == null || !started ? "" : run.name + " " + step + " " + beat();
   }

   private static String beat() {
      try {
         Play p = hunter == null ? null : Stage.of(hunter);
         if (p == null) {
            return "nothing";
         }
         Field f = Play.class.getDeclaredField("at"), b = com.huntercampaign.scenes.Scene.class.getDeclaredField("beats");
         f.setAccessible(true);
         b.setAccessible(true);
         List<?> beats = (List<?>)b.get(p.scene);
         int i = f.getInt(p);
         if (i >= beats.size()) {
            return "the end";
         }
         Field n = beats.get(i).getClass().getDeclaredField("name");
         n.setAccessible(true);
         return (String)n.get(beats.get(i));
      } catch (ReflectiveOperationException e) {
         throw new IllegalStateException(e);
      }
   }

   private static void over() {
      if (hunter != null) {
         try {
            Method left = Stage.class.getDeclaredMethod("leftGame", ServerPlayer.class);
            left.setAccessible(true);
            left.invoke(null, hunter);
         } catch (ReflectiveOperationException e) {
            Campaign.LOG.warn("[field chapter2] cannot leave", e);
         }
         Tess tess = Company.tess(hunter);
         if (tess != null) {
            tess.discard();
         }
         BlockPos zero = Chapter2.middle(level);
         level.getEntitiesOfClass(Mob.class, new net.minecraft.world.phys.AABB(zero).inflate(LAND ? 9000.0 : 420.0, 400.0, LAND ? 9000.0 : 420.0), one -> !(one instanceof Chapter2Straw straw && (straw.group().equals("field") || straw.group().equals("road")))).forEach(Entity::discard);
         hunter.discard();
         level.removePlayerImmediately(hunter, Entity.RemovalReason.DISCARDED);
      }
      hunter = null;
      run = at + 1 < RUNS.size() ? run : null;
   }

   private static void one() throws ReflectiveOperationException {
      String now = Steps.now(hunter);
      if (!now.equals(step)) {
         if (!step.isEmpty()) {
            check(step + " is done (" + inStep / 20 + " s), level " + Sys.data(hunter).level, true);
         }
         left(step);
         step = now;
         inStep = 0;
         way = null;
         if (!Chapter2Scenes.STEPS.contains(now)) {
            done();
            over();
            return;
         }
      }
      if (LAND && !there) {
         if (!Chapter2Ahead.ready(level)) {
            inStep = Math.min(inStep, 4000); // however long the land takes
         } else {
            there = true;
            for (net.minecraft.world.level.ChunkPos chunk : Chapter2Ahead.chunks(Chapter2.middle(level))) {
               level.setChunkForced(chunk.x, chunk.z, true);
            }
            Campaign.LOG.info("[field chapter2] the longest tick while the land was made: {} ms, {} over 100 ms", Chapter2Watch.worst, Chapter2Watch.slow);
            place();
         }
      }
      if (++inStep > 9000) {
         Play p = Stage.of(hunter);
         check(step + " goes on at \"" + beat() + "\" (hunter at " + hunter.blockPosition().toShortString() + ", talking " + Talk.talking(hunter) + ", story " + Story.of(hunter).get("c2.falls") + ")", false);
         over();
         return;
      }
      if (hunter.tickCount++ % 10 == 0 && !step.equals("c2_plan") && !step.equals("c2_home") && !step.equals("c2_bar")) {
         Chapter2Sides.tick(hunter);
      }
      if (hunter.tickCount % 20 == 0 && !step.equals("c2_lodger")) {
         hunter.setHealth(hunter.getMaxHealth());
      }
      if (Talk.talking(hunter)) {
         if (++talked % 9 == 0) {
            String node = Talk.node(hunter);
            Talk.pick(hunter, Talk.serial(hunter), run.answers.getOrDefault(node, 0));
         }
         return;
      }
      if (run.skips && inStep % 40 == 0 && !step.equals("c2_lodger")) {
         Stage.skip(hunter);
      }
      act(beat());
   }

   private static Vec3 at(String spot) {
      return Spots.get(level, spot).at();
   }

   private static Entity actor(String who) {
      return Stage.of(hunter).actor(who);
   }

   private static void act(String beat) throws ReflectiveOperationException {
      if (beat.startsWith("near ")) {
         go(at(beat.substring(5)), 1.5);
      } else if (beat.startsWith("lead ")) {
         go(at(beat.substring(beat.lastIndexOf(' ') + 1)), 2.0);
      } else if (beat.startsWith("talk ")) {
         String talk = beat.substring(5);
         String who = talk.equals("c2_bar") ? "bar_man" : talk.equals("c2_osbert") ? "osbert" : talk.equals("c2_greer") || talk.equals("c2_camp") || talk.equals("c2_choice") ? "greer" : talk.equals("c2_wat") || talk.equals("c2_loft") || talk.equals("c2_supper") ? "wat" : "tess";
         if (!talk.equals("c2_wat")) {
            go(actor(who).position(), 2.5);
         }
      }
      switch (beat) {
         case "meet Tess" -> go(actor("tess").position(), 2.5);
         case "the plank", "nearer" -> go(actor("bar_man").position(), 3.0);
         case "the field" -> {
            List<Chapter2Straw> men = Chapter2Straw.of(level, "road");
            once("there is one man in the field (" + men.size() + ")", men.size() == 1);
            if (go(at("c2.field"), 2.0) && !men.isEmpty()) {
               int t = inStep % 200;
               if (t < 60 || t > 120) {
                  look(men.getFirst().getEyePosition());
               } else {
                  away(men.getFirst().getEyePosition());
               }
            }
         }
         case "look about" -> {
            Story s = Story.of(hunter);
            go(at(s.get("c2.saw.table").isEmpty() ? "c2.table" : s.get("c2.saw.smoke").isEmpty() ? "c2.smoke" : "c2.well"), 1.5);
         }
         case "nobody looks" -> away(at("c2.table"));
         case "the free chair", "at the chair" -> {
            once("the chairs are taken (" + Chapter2Straw.of(level, "seat").size() + ")", Chapter2Straw.of(level, "seat").size() == 41);
            go(at("c2.seat.42").add(0.0, 0.0, 2.0), 2.0);
         }
         case "to the barn" -> {
            Chapter2Lodger it = it();
            if (it != null) {
               once("it keeps its distance at first", it.distanceTo(hunter) > 4.0);
               if (inStep == 60) {
                  KEPT[0] = it.distanceTo(hunter);
                  away(it.position());
               } else if (inStep > 60 && inStep < 130) {
                  away(it.position());
               } else if (inStep == 130) {
                  check("unseen it comes nearer (" + KEPT[0] + " to " + it.distanceTo(hunter) + ")", it.distanceTo(hunter) < KEPT[0] - 4.0);
                  look(it.getEyePosition());
                  KEPT[1] = it.getX();
                  KEPT[2] = it.getZ();
               } else if (inStep > 130 && inStep < 190) {
                  look(it.getEyePosition());
               } else if (inStep == 190) {
                  check("seen it stands still", Math.hypot(it.getX() - KEPT[1], it.getZ() - KEPT[2]) < 0.6);
               }
            }
            if (inStep > 190) {
               go(at("c2.barn"), 2.0);
            }
         }
         case "the evening" -> {
            if (Story.of(hunter).get("c2.nan").isEmpty()) {
               Talk.open(hunter, null, "c2_plough");
            }
         }
         case "back at the fire" -> go(at("c2.camp"), 4.0);
         case "up the ladder" -> go(at("c2.loft"), 1.5);
         case "out on the green" -> go(at("c2.green"), 3.0);
         case "the fight", "lights out" -> fight();
         case "by him" -> go(at("c2.seat.3").add(0.0, 0.0, -2.0), 1.5);
         case "to Osbert" -> go(actor("osbert").position(), 2.5);
         default -> {
         }
      }
   }

   private static final double[] KEPT = new double[3];

   private static Chapter2Lodger it() {
      return level.getEntities(Chapter2.LODGER.get(), one -> !one.isRemoved()).stream().map(one -> (Chapter2Lodger)one).findFirst().orElse(null);
   }

   private static void fight() {
      Chapter2Lodger it = it();
      if (it == null || it.mode() != Chapter2Lodger.FIGHT) {
         if (it != null && it.mode() == Chapter2Lodger.WAITING && hunter.position().distanceTo(at("c2.green")) > 8.0) {
            if (!Story.of(hunter).get("c2.falls").isEmpty()) {
               once("one wakes in the barn after a fall", hunter.position().distanceTo(at("c2.wake")) < 3.0);
               float left = it.getHealth() / it.getMaxHealth();
               once("and it is as whole as when its part began (" + left + ")", List.of(1.0F, 0.66F, 0.33F).stream().anyMatch(one -> Math.abs(one - left) < 0.005F));
               if (!SEEN.contains("whoever leaves the game comes back to that part too")) {
                  Chapter2Lodger again = Chapter2Lodger.make(hunter, it.position(), Chapter2Lodger.WAITING);
                  once("whoever leaves the game comes back to that part too", Math.abs(again.getHealth() / again.getMaxHealth() - left) < 0.005F);
                  again.discard();
               }

            }
            hunter.setPos(at("c2.green"));
         }
         return;
      }
      int act = it.act(), since = (int)it.since(0.0F);
      if (run.falls && Story.of(hunter).get("c2.falls").isEmpty()) {
         away(it.position()); // never turns round
         if (act == Chapter2Lodger.RAISE) {
            hunter.setHealth(2.0F);
         }
         return;
      }
      once("part 1 begins whole", true);
      if (act == Chapter2Lodger.OPEN) {
         look(it.getEyePosition());
         once("turned round in time, it stands open", true);
         if (inStep % 12 == 0) {
            float before = it.getHealth();
            strike(it, it.getMaxHealth() * 0.05F);
            if (!it.beaten() && it.act() == Chapter2Lodger.OPEN) once("open, a blow counts one and a half times (" + (before - it.getHealth()) / it.getMaxHealth() + ")", before - it.getHealth() > it.getMaxHealth() * 0.07F);
         }
         return;
      }
      switch (it.part()) {
         case 1 -> {
            if (act == Chapter2Lodger.RAISE && since > 8) {
               look(it.getEyePosition());
            } else if (act == Chapter2Lodger.PLATE || act == Chapter2Lodger.WAVE || act == Chapter2Lodger.SWEEP) {
               if (!SEEN.contains("seen, a blow goes into straw")) {
                  look(it.getEyePosition());
                  float before = it.getHealth();
                  strike(it, it.getMaxHealth() * 0.05F);
                  once("seen, a blow goes into straw", before - it.getHealth() < it.getMaxHealth() * 0.02F);
               }
               away(it.position());
            } else {
               away(it.position());
            }
         }
         case 2 -> {
            List<Chapter2Straw> guests = it.guests();
            if (act == Chapter2Lodger.HIDE && guests.size() > 1) {
               once("seven stand about, one of them in the scarf", guests.size() == 7 && guests.stream().filter(Chapter2Straw::scarf).count() == 1);
               Chapter2Straw wrong = guests.stream().filter(g -> !g.scarf()).findFirst().orElse(null), right = guests.stream().filter(Chapter2Straw::scarf).findFirst().orElse(null);
               if (inStep % 30 == 0) {
                  if (!SEEN.contains("a wrong one falls apart") && wrong != null) {
                     strike(wrong, 5.0F);
                     once("a wrong one falls apart", wrong.isRemoved());
                  } else if (right != null) {
                     strike(right, 5.0F);
                     once("the right one is the Lodger", it.act() == Chapter2Lodger.OPEN);
                  }
               }
            }
         }
         default -> {
            once("the last part comes", true);
            look(it.getEyePosition());
            if (act == Chapter2Lodger.RAISE && since > 14) {
               strike(it, it.getMaxHealth() * 0.02F);
               once("struck with its arm up, it stands open", it.act() == Chapter2Lodger.OPEN || it.beaten());
            }
         }
      }
      if (hunter.getHealth() < hunter.getMaxHealth() * 0.3F) {
         hunter.setHealth(hunter.getMaxHealth());
      }
   }

   private static void strike(net.minecraft.world.entity.LivingEntity who, float much) {
      who.invulnerableTime = 0;
      who.hurt(level.damageSources().playerAttack(hunter), much);
   }

   private static void look(Vec3 to) {
      hunter.lookAt(EntityAnchorArgument.Anchor.EYES, to);
   }

   private static void away(Vec3 from) {
      Vec3 by = hunter.getEyePosition().subtract(from).multiply(1.0, 0.0, 1.0).normalize();
      look(hunter.getEyePosition().add(by.scale(8.0)));
   }

   /** What must be true once a step is over. */
   private static void left(String done) {
      Story s = Story.of(hunter);
      switch (done) {
         case "c2_bar" -> {
            var horse = Chapter2Scenes.receipt(hunter);
            check("the horse is the hunter's and saddled", horse != null && horse.isTamed() && horse.isSaddled());
         }
         case "c2_road" -> check("the man in the field has moved (" + s.get("c2.moved") + ")", run.skips || !s.get("c2.moved").isEmpty());
         case "c2_cross" -> check("Greer has sent it flying", it() == null && !s.get("c2.met").isEmpty());
         case "c2_wat" -> {
            // on the way out: the shut door
            hunter.setPos(at("c2.shut.in"));
            Talk.close(hunter);
            Chapter2Sides.tick(hunter); // the door itself first
            Chapter2Sides.tick(hunter);
            check("behind the shut door something is to be read", Talk.talking(hunter));
            int before = total();
            read();
            check("and it is told once (" + s.get("c2.shut") + ", " + (total() - before) + " XP)", !s.get("c2.shut").isEmpty() && total() - before == Chapter2Sides.SHUT_XP);
         }
         case "c2_lodger" -> {
            check("it sits in its chair", Chapter2Straw.of(level, "last").size() == 1);
            check("falling is dying again", s.get("foes.wake").isEmpty());
            if (run.falls) {
               check("one fell once", s.number("c2.falls") == 1);
            }
         }
         case "c2_choice" -> check("Wat goes where he was sent (" + s.get("c2.wat") + ")", s.get("c2.wat").equals(run.name));
         default -> {
         }
      }
   }

   private static void done() {
      Story s = Story.of(hunter);
      check("the chapter ends; level " + Sys.data(hunter).level, Sys.data(hunter).level >= 21 && Sys.data(hunter).level <= 23);
      check("chimneys: " + s.get("town.chimneys"), s.get("town.chimneys").equals(run.name.equals("town") ? "15" : "13"));
      check("Wat is in Threescore or not", (People.get(level, "wat") != null) == run.name.equals("town"));
      if (!s.get("c2.nan").isEmpty()) {
         check("old Nan has something to ask", "c2_nan".equals(People.TALKS.get("folk4").apply(hunter)));
      }
      // the dog, and old Nan
      hunter.setPos(at("c2.dog"));
      Chapter2Sides.tick(hunter);
      check("the dog is at the gate", Chapter2Sides.dog(level) != null);
      hunter.setPos(at("c2.ball"));
      Chapter2Sides.tick(hunter);
      var ball = level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, hunter.getBoundingBox().inflate(4.0)).stream().findFirst().orElse(null);
      check("the ball lies there", ball != null);
      if (ball != null) {
         hunter.getInventory().add(ball.getItem().copy());
         ball.discard();
      }
      Chapter2Sides.tick(hunter);
      int before = total();
      Talk.open(hunter, null, "c2_dog");
      read();
      check("the dog is settled (" + s.get("c2.dog") + ", " + (total() - before) + " XP)", !s.get("c2.dog").isEmpty() && total() - before == Chapter2Sides.DOG_XP);
      if (!s.get("c2.nan").isEmpty()) {
         before = total();
         Talk.open(hunter, null, "c2_nan");
         read();
         check("old Nan is told (" + s.get("c2.nan.end") + ", " + (total() - before) + " XP)", !s.get("c2.nan.end").isEmpty() && total() - before == Chapter2Sides.NAN_XP && People.TALKS.get("folk4").apply(hunter) == null);
      }
      check("with the side stories it is level " + Sys.data(hunter).level, Sys.data(hunter).level >= 21);
   }

   private static int total() {
      long all = Sys.data(hunter).xp;
      for (int l = 1; l < Sys.data(hunter).level; l++) {
         all += Sys.xpForLevel(l);
      }
      return (int)all;
   }

   private static void read() {
      for (int i = 0; i < 40 && Talk.talking(hunter); i++) {
         Talk.pick(hunter, Talk.serial(hunter), run.answers.getOrDefault(Talk.node(hunter), 0));
      }
   }

   private static boolean go(Vec3 to, double near) throws ReflectiveOperationException {
      hunter.stopRiding();
      if (hunter.position().subtract(to).horizontalDistance() <= near && Math.abs(hunter.getY() - to.y) < 2.5) {
         return true;
      }
      if (way == null || wayAt >= way.size() || wayTo.distanceTo(to) > 2.0) {
         way = way(hunter.position(), to, near);
         wayTo = to;
         wayAt = 0;
         if (way == null) {
            once("there is a way in " + step + " / " + beat() + " from " + hunter.blockPosition().toShortString() + " to " + BlockPos.containing(to).toShortString(), false);
            hunter.setPos(to);
            return true;
         }
      }
      double left = 0.45;
      while (wayAt < way.size() && left > 0.0) {
         Vec3 by = way.get(wayAt).subtract(hunter.position());
         double far = by.length();
         if (by.horizontalDistance() > 0.01) {
            hunter.setYRot((float)Math.toDegrees(Math.atan2(by.z, by.x)) - 90.0F);
            hunter.setYHeadRot(hunter.getYRot());
            hunter.setXRot(0.0F);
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
}
