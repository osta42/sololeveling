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
import com.huntercampaign.scenes.Stage;
import com.mojang.authlib.GameProfile;
import com.sololeveling.Sys;
import java.util.ArrayDeque;
import java.util.ArrayList;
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
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Chapter 5 on a field: the place, the fight blow by blow, and three times from its first step to its last. "[field chapter5]" in the log. */
@EventBusSubscriber(modid = Campaign.MODID)
@GameTestHolder("hunter_chapter5")
public final class Chapter5Test {
   private static final boolean ON = Fields.on("chapter5");

   private interface Step {
      boolean tick(int age);
   }

   private static final class Hunter extends FakePlayer {
      Hunter(ServerLevel level, String name) {
         super(level, new GameProfile(UUID.nameUUIDFromBytes(name.getBytes()), name));
      }

      @Override
      public void teleportTo(double x, double y, double z) {
         this.setPos(x, y, z);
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

   private static final List<Step> STEPS = new ArrayList<>();
   private static ServerLevel level;
   private static Hunter hunter;
   private static int at, age, passed, failed;
   private static boolean started, finished;
   private static float before;
   private static boolean flag;
   private static int count;

   private Chapter5Test() {
   }

   @GameTest(templateNamespace = "solo_leveling", template = "selftest", timeoutTicks = 400000)
   @PrefixGameTestTemplate(false)
   public static void chapter5(GameTestHelper helper) {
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
      Campaign.LOG.info("[field chapter5] {} {}", good ? "ok  " : "FAIL", what);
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
         BlockPos zero = Fields.origin("chapter5");
         for (int x = -176; x <= 160; x += 16) {
            for (int z = -80; z <= 80; z += 16) {
               level.setChunkForced(zero.getX() + x >> 4, zero.getZ() + z >> 4, true);
            }
         }
         plan();
         return;
      }
      if (event.getServer().getTickCount() < 120) {
         return;
      }
      if (at >= STEPS.size()) {
         Campaign.LOG.info("[field chapter5] {}: {} passed, {} failed", failed == 0 ? "PASSED" : "FAILED", passed, failed);
         finished = true;
         return;
      }
      boolean over;
      try {
         over = STEPS.get(at).tick(age++);
      } catch (RuntimeException e) {
         Campaign.LOG.error("[field chapter5] broke at {}", at, e);
         check("nothing breaks (" + at + ")", false);
         over = true;
      }
      if (over) {
         at++;
         age = 0;
      }
   }

   private static void once(Runnable what) {
      STEPS.add(age -> {
         what.run();
         return true;
      });
   }

   private static Vec3 spot(String name) {
      Spots.Spot one = Spots.get(level, name);
      return one == null ? Vec3.ZERO : one.at();
   }

   private static void come(String name) {
      hunter = new Hunter(level, name);
      try {
         var spare = ServerPlayer.class.getDeclaredField("spawnInvulnerableTime");
         spare.setAccessible(true);
         spare.setInt(hunter, 0);
         var tested = Stage.class.getDeclaredField("TESTED");
         tested.setAccessible(true);
         @SuppressWarnings("unchecked")
         Set<UUID> all = (Set<UUID>)tested.get(null);
         all.add(hunter.getUUID());
      } catch (ReflectiveOperationException e) {
         throw new IllegalStateException(e);
      }
      hunter.setPos(spot("c5.start"));
      level.addNewPlayer(hunter);
      hunter.setGameMode(GameType.SURVIVAL);
      Sys.applyAttributes(hunter);
      hunter.setHealth(hunter.getMaxHealth());
   }

   private static void gone() {
      var he = Chapter5Bird.of(hunter);
      if (he != null) {
         he.discard();
      }
      var tess = Company.tess(hunter);
      if (tess != null) {
         tess.discard();
      }
      hunter.discard();
      level.removePlayerImmediately(hunter, Entity.RemovalReason.DISCARDED);
      hunter = null;
      Chapter5Camp.forget();
   }

   private static void plan() {
      once(() -> {
         long began = System.nanoTime();
         com.huntercampaign.places.Places.ALL.get("camp").build(level);
         Campaign.LOG.info("[field chapter5] built in {} ms", (System.nanoTime() - began) / 1000000);
      });
      once(Chapter5Test::place);
      once(() -> {
         List<String> faults = Talk.faults().stream().filter(f -> f.startsWith("c5_")).toList();
         faults.forEach(f -> Campaign.LOG.info("[field chapter5] talk: {}", f));
         check("the talks are whole", faults.isEmpty());
      });
      fight();
      run("home", "ivo.end=home", Map.of("one", 1, "ivo", 0), false, 64);
      run("stays", "ivo.end=stays", Map.of("one", 0, "two", 0, "three", 0, "four", 0, "ivo", 1), true, 64);
      run("leads", "ivo.end=leads", Map.of("one", 0, "two", 0, "three", 0, "four", 0, "ivo", 2), false, 58);
   }

   // ---------------------------------------------------------------- the place

   /** A ladder is a thin thing on a wall: one fits beside it. */
   private static boolean free(BlockPos p) {
      BlockState s = level.getBlockState(p);
      return s.getCollisionShape(level, p).isEmpty() || s.is(Blocks.LADDER) || s.getBlock() instanceof net.minecraft.world.level.block.CarpetBlock;
   }

   /** Something one can stand in or on with the feet at this block. */
   private static boolean stands(BlockPos p) {
      if (!free(p.above())) {
         return false;
      }
      BlockState s = level.getBlockState(p);
      var shape = s.getCollisionShape(level, p);
      if (s.is(Blocks.LADDER) || !s.getFluidState().isEmpty() && shape.isEmpty()) {
         return true;
      }
      if (!shape.isEmpty()) {
         return shape.max(Direction.Axis.Y) <= 0.5625 || s.getBlock() instanceof net.minecraft.world.level.block.StairBlock;
      }
      var under = level.getBlockState(p.below()).getCollisionShape(level, p.below());
      return !under.isEmpty() && under.max(Direction.Axis.Y) <= 1.0;
   }

   private static void place() {
      var all = Spots.under(level, "c5.");
      check("the spots are set (" + all.size() + ")", all.size() > 90);
      Set<BlockPos> been = new HashSet<>();
      ArrayDeque<BlockPos> next = new ArrayDeque<>();
      BlockPos from = BlockPos.containing(spot("c5.start"));
      next.add(from);
      been.add(from);
      while (!next.isEmpty() && been.size() < 200000) {
         BlockPos p = next.poll();
         List<BlockPos> to = new ArrayList<>();
         boolean climbs = level.getBlockState(p).is(Blocks.LADDER) || !level.getFluidState(p).isEmpty();
         if (climbs) {
            to.add(p.above());
            to.add(p.below());
         }
         for (Direction d : Direction.Plane.HORIZONTAL) {
            BlockPos q = p.relative(d);
            to.add(q);
            if (free(p.above(2))) {
               to.add(q.above());
            }
            for (int down = 1; down <= 3 && free(q.above(2 - down)) && free(q.above(1)); down++) {
               to.add(q.below(down));
            }
         }
         for (BlockPos q : to) {
            if (!been.contains(q) && stands(q) && Math.abs(q.getX() - from.getX() - 150) < 250) {
               been.add(q);
               next.add(q);
            }
         }
      }
      List<String> out = new ArrayList<>();
      all.forEach((name, spot) -> {
         BlockPos p = BlockPos.containing(spot.at());
         boolean there = BlockPos.betweenClosedStream(p.offset(-1, -1, -1), p.offset(1, 1, 1)).anyMatch(been::contains);
         if (!there && !name.startsWith("c5.lamp") && !name.equals("c5.in")) {
            out.add(name);
         }
      });
      check("one gets to every spot on foot " + out, out.isEmpty());
      var cow = net.minecraft.world.entity.EntityType.COW.create(level);
      cow.setPos(spot("c5.cause.mid"));
      level.addFreshEntity(cow);
      var mine = net.minecraft.world.entity.EntityType.COW.create(level);
      mine.setPos(spot("c5.cause.mid"));
      mine.setCustomName(net.minecraft.network.chat.Component.literal("Mine"));
      level.addFreshEntity(mine);
      var piglin = net.minecraft.world.entity.EntityType.ZOMBIFIED_PIGLIN.create(level);
      piglin.setPos(spot("c5.cause.mid"));
      level.addFreshEntity(piglin);
      Chapter5Camp.wild(level);
      check("a wild cow and a monster leave the causeway, a cow with a name stays", cow.isRemoved() && piglin.isRemoved() && !mine.isRemoved());
      mine.discard();
      List<String> ours = new ArrayList<>();
      int kinds = 0;
      for (var type : net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE) {
         String of = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(type).getNamespace();
         if ((of.equals("hunter_campaign") || of.equals("solo_leveling")) && type.create(level) instanceof net.minecraft.world.entity.Mob mob) {
            kinds++;
            if (Chapter5Camp.nobodys(mob)) {
               ours.add(type.toString());
            }
         }
      }
      check("no body of our own is ever cleared away (" + kinds + " kinds) " + ours, kinds > 3 && ours.isEmpty());
      check("nineteen tents", Spots.under(level, "c5.tent.").size() == 19);
      check("the top of the tower is " + (int)(spot("c5.tower.top").y - spot("c5.tower").y) + " up and can be climbed", spot("c5.tower.top").y - spot("c5.tower").y > 15 && been.contains(BlockPos.containing(spot("c5.tower.top"))));
      int trapped = 0;
      for (int x = 4; x < 78; x += 3) {
         for (int z : new int[] {-6, 6, -14, 14}) {
            BlockPos o = Chapter5Place.middle(level).offset(x, -1, z);
            if (level.getFluidState(o).isEmpty() != been.contains(o)) {
               continue;
            }
            trapped += been.contains(o) ? 0 : 1;
         }
      }
      check("one can get into the water (" + trapped + ")", trapped < 10);
   }

   // ---------------------------------------------------------------- the fight

   private static Chapter5Bird he;
   private static Vec3 stand;

   private static Vec3 on(double x, double z) {
      return spot("c5.cause.in").add(x - 1.0, 0.0, z);
   }


   /** Stands where they stand, and takes it. */
   private static void takes(String name, String blow, float share) {
      STEPS.add(age -> {
         hunter.setPos(stand);
         hunter.setDeltaMovement(Vec3.ZERO);
         if (hunter.getHealth() < before || age > 400) {
            float lost = (before - hunter.getHealth()) / hunter.getMaxHealth();
            check(name + ": whoever stays is hit for " + Math.round(lost * 100) + "% by " + he.lastBlow() + " after " + age, he.lastBlow().equals(blow) && Math.abs(lost - share) < 0.03);
            return true;
         }
         return false;
      });
   }

   /** Steps to there as soon as this act has begun, and is not hit; then it stands open. */
   private static void avoids(String name, int act, int in, Vec3 by, int... open) {
      STEPS.add(age -> {
         if (he.act() == act && he.since(0.0F) >= in) {
            flag = true;
         }
         hunter.setPos(flag ? stand.add(by) : stand);
         hunter.setDeltaMovement(Vec3.ZERO);
         for (int one : open) {
            if (he.act() == one && flag) {
               check(name + ": whoever steps aside is not hit, and it is open (" + age + ")", hunter.getHealth() == before);
               before = he.getHealth();
               for (int i = 0; i < 14; i++) {
                  he.invulnerableTime = 0;
                  he.hurt(level.damageSources().playerAttack(hunter), 100000.0F);
               }
               float took = (before - he.getHealth()) / he.getMaxHealth();
               check(name + ": fourteen great blows take " + Math.round(took * 100) + "%", took > 0.1F && took < 0.27F);
               return true;
            }
         }
         if (age > 400 || hunter.getHealth() < before) {
            check(name + ": whoever steps aside is not hit, and it is open (act " + he.act() + ", lost " + (before - hunter.getHealth()) + ")", false);
            return true;
         }
         return false;
      });
   }

   private static void fight() {
      once(() -> {
         come("Chapter5Fight");
         Chapter5.from(hunter, "c5_boss", "");
         var p = Stage.of(hunter);
         check("the fight's step begins", Steps.now(hunter).equals("c5_boss"));
      });
      later(Chapter5Acts.CIRCLE, 1, 28, 0);
      takes("bells", "kick", Chapter5Bird.KICK_SHARE);
      later(Chapter5Acts.CIRCLE, 1, 28, 0);
      avoids("bells", Chapter5Acts.KICK, 9, new Vec3(4.0, 0.0, 0.0), Chapter5Acts.STAND);
      later(Chapter5Acts.SPEAK, 1, 28, 0);
      takes("a voice", "beak", Chapter5Bird.BEAK_SHARE);
      later(Chapter5Acts.SPEAK, 1, 28, 0);
      avoids("a voice", Chapter5Acts.DRAW, 8, new Vec3(2.6, 0.0, 0.0), Chapter5Acts.STUCK);
      later(Chapter5Acts.CALL, 2, 28, 0);
      takes("the horn", "run", Chapter5Bird.RUN_SHARE);
      later(Chapter5Acts.CALL, 2, 33, 0);
      avoids("the horn", Chapter5Acts.CALL, 30, new Vec3(0.5, 0.0, 5.0), Chapter5Acts.STAND);
      later(Chapter5Acts.ABOVE, 2, 28, 0);
      takes("silence", "stamp", Chapter5Bird.STAMP_SHARE);
      later(Chapter5Acts.ABOVE, 2, 28, 0);
      avoids("silence", Chapter5Acts.ABOVE, Chapter5Bird.FOLLOWS + 2, new Vec3(4.0, 0.0, 0.0), Chapter5Acts.STAND);
      // it does not heal, whatever Solo Leveling would give a creature by chance
      later(Chapter5Acts.SPEAK, 2, 28, 0);
      STEPS.add(age -> {
         if (age == 0) {
            com.sololeveling.Affixes.apply(he, com.sololeveling.Affixes.Affix.REGENERATING.bit());
            before = he.getHealth();
         }
         hunter.setPos(on(-12.0, 0.0));
         hunter.setDeltaMovement(Vec3.ZERO);
         if (age == 60) {
            check("it does not heal in a fight, even when it is told to", he.getHealth() <= before && he.mode() == Chapter5Bird.FIGHT);
         }
         if (age < 200) {
            return false;
         }
         check("whoever goes ashore is let go, and it waits", he.mode() == Chapter5Bird.WAITING);
         com.sololeveling.Affixes.apply(he, 0);
         return true;
      });
      // a fall
      later(Chapter5Acts.SPEAK, 2, 28, 0);
      STEPS.add(age -> {
         if (!Story.of(hunter).get("c5.falls").isEmpty()) {
            check("whoever falls wakes at the causeway's head, whole", hunter.position().distanceTo(spot("c5.wake")) < 2.0 && hunter.getHealth() == hunter.getMaxHealth() && hunter.isAlive());
            check("and it waits, in the part it was in", he.mode() == Chapter5Bird.WAITING && he.part() == 2 && Math.abs(he.getHealth() / he.getMaxHealth() - 0.66F) < 0.02F);
            return true;
         }
         hunter.setPos(stand);
         hunter.setHealth(1.0F);
         if (age > 300) {
            check("whoever falls wakes at the causeway's head", false);
            return true;
         }
         return false;
      });
      once(Chapter5Test::gone);
   }

   private static void later(int what, int part, double x, double z) {
      once(() -> {
         he = Chapter5Bird.of(hunter);
         if (he == null) {
            he = Chapter5Bird.make(hunter);
         }
         hunter.setHealth(hunter.getMaxHealth());
         hunter.setDeltaMovement(Vec3.ZERO);
         stand = on(x, z);
         hunter.setPos(stand);
         before = hunter.getHealth();
         he.now(hunter, what, part);
         flag = false;
      });
   }

   // ---------------------------------------------------------------- from the first step to the last

   private static final Set<String> SAID = new HashSet<>();
   private static String step = "";
   private static int inStep, whole, hits;

   private static void run(String name, String end, Map<String, Integer> answers, boolean skips, int from) {
      once(() -> {
         come("Chapter5" + name);
         Sys.setLevel(hunter, from);
         SAID.clear();
         step = "";
         inStep = whole = hits = 0;
         level.getEntitiesOfClass(Folk.class, hunter.getBoundingBox().inflate(300.0)).forEach(Entity::discard);
         Chapter5.from(hunter, "c5_road", "");
         for (Map.Entry<String, String> side : Map.of("c5_hob", "bag", "c5_sella", "sella").entrySet()) {
            Story.of(hunter).set("c2.wat", "town");
         }
      });
      STEPS.add(age -> {
         String now = Steps.now(hunter);
         if (!now.equals(step)) {
            if (!step.isEmpty()) {
               Campaign.LOG.info("[field chapter5] {}: {} took {} s, level {}", name, step, inStep / 20, Sys.data(hunter).level);
            }
            step = now;
            inStep = 0;
         }
         whole++;
         if (!now.startsWith("c5_") || whole > 60000 || ++inStep > 9000) {
            check(name + ": played from the road to the wall (ends at " + now + " after " + whole / 20 + " s, " + hits + " blows)", !now.startsWith("c5_"));
            check(name + ": the choice is " + Story.of(hunter).get("ivo.end"), Story.of(hunter).holds(end));
            check(name + ": level " + Sys.data(hunter).level + " at the end", Sys.data(hunter).level >= 85);
            return true;
         }
         play(answers, skips);
         return false;
      });
      STEPS.add(age -> {
         if (age == 0) {
            hunter.setPos(spot("c5.gate"));
            return false;
         }
         if (age < 60) {
            return false;
         }
         if (name.equals("home")) {
            check("home: the side stories had their marks", marked);
         }
         long here = Chapter5Looks.EVERY.stream().map(who -> People.get(level, who)).filter(one -> one != null && one.position().distanceTo(spot("c5.kitchen")) < 160.0).count();
         int want = name.equals("home") ? 24 : name.equals("stays") ? 25 : 0;
         check(name + ": " + here + " are at the camp afterwards, " + want + " wanted", here == want);
         gone();
         return true;
      });
   }

   @SuppressWarnings("unchecked")
   private static List<String> way(Play p) {
      try {
         var way = Play.class.getDeclaredField("way");
         way.setAccessible(true);
         return (List<String>)way.get(p);
      } catch (ReflectiveOperationException e) {
         throw new IllegalStateException(e);
      }
   }

   private static boolean marked;

   private static void play(Map<String, Integer> answers, boolean skips) {
      Play p = Stage.of(hunter);
      if (p == null) {
         return;
      }
      if (Talk.talking(hunter)) {
         if (whole % 5 == 0) {
            String node = Talk.node(hunter);
            Talk.pick(hunter, Talk.serial(hunter), node.equals("count") ? 1 : node.equals("hello") ? 0 : answers.getOrDefault(node, 0));
            if (Talk.talking(hunter) && Talk.node(hunter).equals(node) && ++count > 6) {
               Talk.close(hunter);
               count = 0;
            }
         }
         return;
      }
      if (step.equals("c5_day") && !marked && Chapter5Camp.marks(hunter).size() == 3) {
         marked = true;
         Story story = Story.of(hunter);
         check("side stories: three marks by day, and no line yet", Chapter5Camp.lines(hunter).isEmpty());
         story.set("c5.seven", "ask");
         check("side stories: then Fenn and Oda have one each, and there is a line", Chapter5Camp.marks(hunter).size() == 4 && Chapter5Camp.lines(hunter).size() == 1);
         story.set("c5.seven", "");
      }
      if (skips && whole % 20 == 0) {
         Stage.skip(hunter);
      }
      if (step.equals("c5_boss") && !Story.of(hunter).holds("c5.beaten")) {
         box();
         return;
      }
      if (whole % 10 != 0) {
         return;
      }
      List<String> way = way(p);
      if (step.equals("c5_day") && !way.isEmpty()) {
         String to = way.getFirst();
         String who = to.startsWith("c5.tower") ? "c5_jory" : to.equals("c5.end.4") ? "c5_knitter" : "c5_maud", talk = to.startsWith("c5.tower") ? "c5_jory" : to.equals("c5.end.4") ? "c5_three" : "c5_maud";
         hunter.setPos(spot(to.equals("c5.tower") ? "c5.tower.top" : to));
         Folk one = People.get(level, who);
         if (one != null && hunter.distanceTo(one) < 8.0F) {
            Talk.open(hunter, one, talk);
         } else if (whole % 200 == 0) {
            Campaign.LOG.info("[field chapter5] {} is not at {}", who, to);
         }
      } else if (!way.isEmpty() && !way.getFirst().startsWith("@")) {
         hunter.setPos(spot(way.getFirst()));
         hunter.setDeltaMovement(Vec3.ZERO);
      } else if (!way.isEmpty() && whole % 40 == 0) {
         Folk one = People.get(level, way.getFirst().substring(1));
         if (one != null) {
            hunter.setPos(one.position().add(2.0, 0.0, 0.0));
         }
      }
   }

   /** A plain boxer: steps aside when it is time, and strikes whenever it is open. */
   private static void box() {
      Chapter5Bird he = Chapter5Bird.of(hunter);
      if (he == null || he.mode() == Chapter5Bird.WAITING) {
         hunter.setPos(on(28.0, 0.0));
         return;
      }
      float t = he.since(0.0F);
      Vec3 place = on(33.0, 0.0);
      switch (he.act()) {
         case Chapter5Acts.KICK -> place = t >= 9 ? place.add(4.0, 0.0, 0.0) : place;
         case Chapter5Acts.DRAW, Chapter5Acts.STAB -> place = t >= 8 || he.act() == Chapter5Acts.STAB ? place.add(2.6, 0.0, 0.0) : place;
         case Chapter5Acts.CALL, Chapter5Acts.RUN -> place = place.add(0.5, 0.0, 5.0);
         case Chapter5Acts.ABOVE, Chapter5Acts.STAMP -> place = t >= Chapter5Bird.FOLLOWS + 2 || he.act() == Chapter5Acts.STAMP ? place.add(4.0, 0.0, 0.0) : place;
         default -> {
         }
      }
      hunter.setPos(place);
      hunter.setDeltaMovement(Vec3.ZERO);
      if (he.open() && whole % 11 == 0) {
         hits++;
         he.invulnerableTime = 0;
         he.hurt(level.damageSources().playerAttack(hunter), 100000.0F);
      }
   }
}
