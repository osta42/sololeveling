package com.huntercampaign.chapters;

import com.huntercampaign.Campaign;
import com.huntercampaign.Company;
import com.huntercampaign.Fields;
import com.huntercampaign.Steps;
import com.huntercampaign.Story;
import com.huntercampaign.Talk;
import com.huntercampaign.foes.Foes;
import com.huntercampaign.places.Spots;
import com.huntercampaign.scenes.Play;
import com.huntercampaign.scenes.Scene;
import com.huntercampaign.scenes.Stage;
import com.mojang.authlib.GameProfile;
import com.sololeveling.Sys;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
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
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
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

/** Chapter 4 from its first step to its last, twice, once for each end. :campaign:runFieldServer -Pfield=chapter4, "[field chapter4]" in the log. */
@EventBusSubscriber(modid = Campaign.MODID)
@GameTestHolder("hunter_chapter4")
public final class Chapter4Test {
   private static final boolean ON = Fields.on("chapter4");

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

   private static final String[] ENDS = {"broken", "rung"};
   private static ServerLevel level;
   private static Hunter hunter;
   private static int at = -1, passed, failed, inStep, tick, talked, smokes;
   private static String step = "", said = "";
   private static boolean started, built, finished;
   private static final Map<String, Integer> ASKED = new HashMap<>();
   private static final Set<String> SEEN = new HashSet<>();
   private static Object feet;
   private static Method wayOf;
   private static List<Vec3> way;
   private static Vec3 wayTo;
   private static int wayAt, wayAge, duel, doneFor, guards, turned;
   private static String did = "";

   private Chapter4Test() {
   }

   @GameTest(templateNamespace = "solo_leveling", template = "selftest", timeoutTicks = 400000)
   @PrefixGameTestTemplate(false)
   public static void chapter4(GameTestHelper helper) {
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
      Campaign.LOG.info("[field chapter4] {} {}: {}", good ? "ok  " : "FAIL", at < 0 ? "before" : ENDS[Math.min(at, 1)], what);
   }

   private static Object peek(Object of, Class<?> type, String field) {
      try {
         Field f = type.getDeclaredField(field);
         f.setAccessible(true);
         return f.get(of);
      } catch (ReflectiveOperationException e) {
         throw new IllegalStateException(e);
      }
   }

   private static String beat(Play p) {
      int i = (int)peek(p, Play.class, "at");
      List<?> beats = (List<?>)peek(p.scene, Scene.class, "beats");
      if (i >= beats.size()) {
         return "the end";
      }
      Object one = beats.get(i);
      return (String)peek(one, one.getClass(), "name");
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
         BlockPos zero = Fields.origin("chapter4");
         for (int x = -208; x <= 400; x += 16) {
            for (int z = -112; z <= 112; z += 16) {
               level.setChunkForced(zero.getX() + x >> 4, zero.getZ() + z >> 4, true);
            }
         }
         return;
      }
      if (event.getServer().getTickCount() < 120) {
         return;
      }
      try {
         if (!built) {
            lay();
         } else if (hunter == null) {
            next();
         } else {
            one();
         }
      } catch (RuntimeException e) {
         Campaign.LOG.error("[field chapter4] broke at {}", step, e);
         check("nothing breaks (" + step + " " + said + ")", false);
         end();
      }
   }

   private static void lay() {
      built = true;
      BlockPos zero = Fields.origin("chapter4");
      check("the yard is built", Chapter4Yard.build(level, zero, true) > 10000);
      int again = Chapter4Yard.build(level, zero, true);
      check("built again it is the same (" + again + " changed)", again < 21);
      for (BlockPos p : BlockPos.betweenClosed(zero.offset(320, 0, -30), zero.offset(390, 0, 30))) {
         level.setBlock(p, Blocks.GRASS_BLOCK.defaultBlockState(), 2);
      }
      town("town.gate", 325, 0);
      town("town.square", 350, 0);
      town("town.smithy", 360, 14);
      town("town.bellpost", 350, -12);
      town("road.hill", 378, 0);
      try {
         Class<?> type = Class.forName("com.huntercampaign.scenes.ScenesFeet");
         Constructor<?> make = type.getDeclaredConstructor(ServerLevel.class);
         make.setAccessible(true);
         feet = make.newInstance(level);
         wayOf = type.getDeclaredMethod("way", Vec3.class, Vec3.class, double.class, Vec3.class, double.class);
         wayOf.setAccessible(true);
      } catch (ReflectiveOperationException e) {
         throw new IllegalStateException(e);
      }
      List<String> faults = Talk.faults();
      faults.forEach(one -> Campaign.LOG.info("[field chapter4] talk: {}", one));
      check("the talks are whole", faults.stream().noneMatch(one -> one.contains("c4_")));
      for (String to : List.of("yard.look", "yard.gate", "yard.sorting", "yard.book", "yard.floor", "yard.under", "yard.tap.1", "yard.tap.2", "yard.tap.3", "yard.tap.4", "yard.bellows.2", "yard.bellows.4", "yard.boy.2", "yard.table", "yard.pot", "yard.house.door", "yard.tips", "yard.tips.rest", "yard.cold",
         "yard.cold.in", "yard.cold.arch", "yard.cold.middle", "yard.cold.tin", "yard.crane.rope", "yard.pin.tess", "yard.edge", "yard.wake")) {
         check("a way on foot from the road to " + to, way(Spots.get(level, "yard.way.start").at(), Spots.get(level, to).at(), 2.0) != null);
      }
      for (int i = 1; i <= 24; i++) {
         for (String one : new String[] {"yard.hand." + i, "yard.round." + i}) {
            Vec3 p = Spots.get(level, one).at();
            AABB box = new AABB(p.x - 0.28, p.y + 0.02, p.z - 0.28, p.x + 0.28, p.y + 1.78, p.z + 0.28);
            if (!level.noCollision(box) || level.noCollision(box.move(0.0, -0.6, 0.0))) {
               check(one + " is a place to stand", false);
            }
         }
      }
   }

   private static void town(String name, int u, int v) {
      BlockPos zero = Fields.origin("chapter4");
      Spots.set(level, name, new Vec3(zero.getX() + u + 0.5, zero.getY() + 1, zero.getZ() + v + 0.5), 90.0F);
   }

   @SuppressWarnings("unchecked")
   private static List<Vec3> way(Vec3 from, Vec3 to, double near) {
      try {
         return (List<Vec3>)wayOf.invoke(feet, from, to, near, null, 0.0);
      } catch (ReflectiveOperationException e) {
         throw new IllegalStateException(e);
      }
   }

   private static AABB all() {
      return new AABB(Fields.origin("chapter4")).inflate(420.0, 60.0, 420.0);
   }

   private static void next() {
      if (++at >= ENDS.length) {
         Campaign.LOG.info("[field chapter4] {}: {} passed, {} failed", failed == 0 ? "PASSED" : "FAILED", passed, failed);
         finished = true;
         return;
      }
      Chapter4Yard.stage(level, Chapter4Works.VEILED, 0, 0);
      hunter = new Hunter(level, "Chapter4" + ENDS[at]);
      try {
         Field spare = ServerPlayer.class.getDeclaredField("spawnInvulnerableTime");
         spare.setAccessible(true);
         spare.setInt(hunter, 0);
      } catch (ReflectiveOperationException e) {
         throw new IllegalStateException(e);
      }
      hunter.setPos(Spots.get(level, "town.square").at());
      level.addNewPlayer(hunter);
      hunter.setGameMode(GameType.SURVIVAL);
      Sys.data(hunter).level = 43;
      Sys.applyAttributes(hunter);
      hunter.setHealth(hunter.getMaxHealth());
      @SuppressWarnings("unchecked")
      Set<UUID> tested = (Set<UUID>)peek(null, Stage.class, "TESTED");
      tested.add(hunter.getUUID());
      tick = inStep = talked = duel = guards = turned = 0;
      step = "";
      way = null;
      SEEN.clear();
      ASKED.clear();
      Story.of(hunter).set("town.chimneys", "12");
      Steps.jump(hunter, "c4_road");
   }

   private static void end() {
      if (hunter != null) {
         Chapter4Greer.away(hunter);
         Chapter4Slag.clear(hunter, "");
         Chapter4Crew.clear();
         level.getEntitiesOfClass(Mob.class, all()).forEach(Entity::discard);
         hunter.discard();
         level.removePlayerImmediately(hunter, Entity.RemovalReason.DISCARDED);
      }
      hunter = null;
   }

   private static void one() {
      tick++;
      inStep++;
      level.getChunkSource().move(hunter);
      Foes.onPlayerTick(new PlayerTickEvent.Post(hunter));
      Company.onTick(new PlayerTickEvent.Post(hunter));
      Chapter4Crew.tick(hunter);
      hunter.invulnerableTime = Math.max(0, hunter.invulnerableTime - 1);
      String now = Steps.now(hunter);
      if (!now.equals(step)) {
         if (!step.isEmpty()) {
            check(step + " is played to its end in " + inStep / 20 + " s", true);
         }
         step = now;
         inStep = 0;
         way = null;
         if (!now.startsWith("c4_")) {
            over();
            return;
         }
      }
      Play p = Stage.of(hunter);
      if (p == null) {
         if (inStep > 200) {
            check(step + " begins", false);
            end();
         }
         return;
      }
      said = beat(p);
      if (inStep > (step.equals("c4_greer") ? 16000 : 7000)) {
         Chapter4Greer she = Chapter4Greer.of(hunter);
         check(step + " comes to its end (it stands at " + said + ", hunter at " + hunter.blockPosition().subtract(Fields.origin("chapter4")).toShortString() + ", health " + hunter.getHealth() + "/" + hunter.getMaxHealth() + ", greer " + (she == null ? "none" : she.mode() + " " + she.doing() + " "
            + she.blockPosition().subtract(Fields.origin("chapter4")).toShortString() + " " + she.getHealth() + " learned " + she.learned) + ", slag " + Chapter4Slag.of(hunter, "").size() + ", talk " + (Talk.talking(hunter) ? Talk.node(hunter) : "none") + ")", false);
         Chapter4Slag.clear(hunter, ""); // on with the rest all the same
         Talk.close(hunter);
         inStep = 0;
         Steps.done(hunter, step);
         return;
      }
      if (Talk.talking(hunter)) {
         if (++talked % 8 == 0) {
            String node = Talk.node(hunter);
            int n = ASKED.merge(step + said + node, 1, Integer::sum) - 1;
            int pick = said.equals("talk c4_wall") && node.equals("start") && at == 0 ? 3 : said.equals("talk c4_choice") && node.equals("start") ? at : node.equals("start") && said.equals("talk c4_ask_bowl") ? at : n % 4;
            int serial = Talk.serial(hunter);
            Talk.pick(hunter, serial, pick);
            if (Talk.talking(hunter) && Talk.serial(hunter) == serial) {
               Talk.pick(hunter, serial, 0);
            }
         }
         return;
      }
      if (at == 1 && inStep % 9 == 0) {
         Stage.skip(hunter);
      }
      act(p, said);
   }

   private static boolean go(Vec3 to, double near) {
      if (hunter.position().subtract(to).horizontalDistance() <= near && Math.abs(hunter.getY() - to.y) < 3.0) {
         way = null;
         return true;
      }
      wayAge++;
      if (way == null || wayAt >= way.size() || way.get(Math.max(0, wayAt - 1)).distanceTo(hunter.position()) > 4.5 || wayTo.distanceTo(to) > 1.5 && wayAge > 15) {
         way = way(hunter.position(), to, near);
         wayTo = to;
         wayAt = wayAge = 0;
         if (way == null) {
            if (SEEN.add("way " + step + said)) {
               check("there is a way in " + step + " / " + said + " from " + hunter.blockPosition().subtract(Fields.origin("chapter4")).toShortString() + " to " + BlockPos.containing(to).subtract(Fields.origin("chapter4")).toShortString(), false);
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

   private static boolean go(String spot, double near) {
      return go(Spots.get(level, spot).at(), near);
   }

   private static void look(Entity at) {
      hunter.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, at.getEyePosition());
   }

   private static void hit(Mob one, float share) {
      look(one);
      one.invulnerableTime = 0;
      one.hurt(level.damageSources().playerAttack(hunter), one.getMaxHealth() * share);
   }

   private static void fight() {
      Chapter4Greer she = Chapter4Greer.of(hunter);
      if (she != null && she.pinned()) {
         if (go(she.position(), 2.5) && inStep % 4 == 0) {
            Chapter4Use.used(hunter, "greer");
         }
         return;
      }
      Chapter4Slag foe = Chapter4Slag.of(hunter, "").stream().filter(one -> !one.asleep()).min(java.util.Comparator.comparingDouble(one -> one.distanceTo(hunter))).orElse(null);
      if (foe == null) {
         return;
      }
      if (hunter.getHealth() < hunter.getMaxHealth() * 0.3F) {
         hunter.setHealth(hunter.getMaxHealth());
      }
      if (foe instanceof Chapter4Slagback beast) {
         Vec3 back = beast.position().subtract(Vec3.directionFromRotation(0.0F, beast.yBodyRot).scale(2.6));
         if (!beast.mindsHunter() && beast.distanceTo(hunter) < 9.0) {
            hunter.setPos(back.x, beast.getY(), back.z);
            if (inStep % 12 == 0) {
               hit(beast, 0.06F);
            }
         } else if (beast.distanceTo(hunter) > 8.0) {
            go(beast.position(), 7.0);
         }
         return;
      }
      Chapter4Clinker one = (Chapter4Clinker)foe;
      if (one.soft()) {
         Vec3 by = hunter.position().subtract(one.position()).multiply(1.0, 0.0, 1.0);
         Vec3 to = one.position().add(by.lengthSqr() < 0.01 ? new Vec3(1.0, 0.0, 0.0) : by.normalize().scale(1.6));
         hunter.setPos(to.x, one.getY(), to.z);
         if (inStep % 10 == 0) {
            hit(one, 0.35F);
         }
      } else if (one.distanceTo(hunter) > 4.0) {
         go(one.position(), 3.5);
      } else {
         look(one);
      }
   }

   private static boolean hot(BlockPos p) {
      return level.getBlockState(p).is(Blocks.MAGMA_BLOCK) || level.getBlockState(p).is(Blocks.SHROOMLIGHT);
   }

   private static void duel(Chapter4Greer she) {
      duel++;
      Story story = Story.of(hunter);
      if (story.holds("c4.spared=yes") && SEEN.add("spared")) {
         check("the first fall is none: she stops her blade (health " + hunter.getHealth() + ")", hunter.getHealth() > 1.0F && she.mode() == Chapter4Greer.DUEL && story.number("c4.falls") == 0);
      }
      if (story.number("c4.falls") == 1 && SEEN.add("fell")) {
         check("after a fall one wakes whole at the edge, in the same step", hunter.getHealth() == hunter.getMaxHealth() && Steps.now(hunter).equals("c4_greer") && hunter.position().distanceTo(Spots.get(level, "yard.wake").at()) < 2.0);
      }
      if (she.mode() == Chapter4Greer.WAITS) {
         go("yard.floor", 3.0);
         return;
      }
      if (she.mode() != Chapter4Greer.DUEL) {
         return;
      }
      Vec3 mid = Spots.get(level, "yard.floor").at();
      look(she);
      if (at == 1) {
         parries(she, mid);
         return;
      }
      if (story.number("c4.falls") == 0) { // stands and takes it: how long does that last?
         if (she.distanceTo(hunter) > 6.0) {
            go(she.position(), 4.0);
         }
         return;
      }
      String doing = she.doing();
      Vec3 from = hunter.position().subtract(she.position()).multiply(1.0, 0.0, 1.0);
      from = from.lengthSqr() < 0.01 ? new Vec3(1.0, 0.0, 0.0) : from.normalize();
      BlockPos foot = BlockPos.containing(hunter.position()).below();
      if (hot(foot)) { // off the runs while they glow
         for (int i = 0; i < 8; i++) {
            Vec3 by = Vec3.directionFromRotation(0.0F, i * 45).scale(1.3);
            if (!hot(BlockPos.containing(hunter.position().add(by)).below()) && hunter.position().add(by).distanceTo(mid) < 12.0) {
               Vec3 then = hunter.position().add(by.scale(0.25));
               hunter.setPos(then.x, mid.y, then.z);
               break;
            }
         }
      }
      if (duel % 600 == 0) {
         Campaign.LOG.info("[field chapter4] the duel after {} s: part {}, {} of {}, falls {}, last blow {}, {}", duel / 20, story.get("c4.part"), (int)she.getHealth(), (int)she.getMaxHealth(), story.number("c4.falls"), story.get("c4.by"), doing);
      }
      Vec3 to = null;
      switch (doing) {
         case "REEL", "OPEN", "TIRED" -> {
            to = she.position().add(from.scale(1.7));
            if (inStep % 12 == 0 && she.distanceTo(hunter) < 2.6) {
               hit(she, 0.05F);
            }
         }
         case "LUNGE", "ANSWER" -> to = hunter.position().add(from.yRot(1.57F).scale(1.0));
         case "CUT", "BACKCUT", "LATE", "THIRD" -> to = she.position().add(from.scale(4.2));
         default -> to = she.distanceTo(hunter) > 6.0 ? she.position().add(from.scale(5.0)) : null;
      }
      if (to != null) {
         Vec3 by = to.subtract(hunter.position());
         Vec3 then = hunter.position().add(by.length() > 0.3 ? by.normalize().scale(doing.equals("LUNGE") || doing.equals("ANSWER") ? 0.45 : 0.3) : by);
         Vec3 off = then.subtract(mid).multiply(1.0, 0.0, 1.0);
         then = off.length() > 12.0 ? mid.add(off.normalize().scale(12.0)) : then;
         hunter.setPos(then.x, mid.y, then.z);
      }
   }

   /** The other way to fight her: stands close, and turns her blows aside; three of four, as a hand does that is not a machine. */
   private static void parries(Chapter4Greer she, Vec3 mid) {
      String doing = she.doing();
      doneFor = doing.equals(did) ? doneFor + 1 : 0;
      did = doing;
      BlockPos foot = BlockPos.containing(hunter.position()).below();
      Vec3 from = hunter.position().subtract(she.position()).multiply(1.0, 0.0, 1.0);
      from = from.lengthSqr() < 0.01 ? new Vec3(1.0, 0.0, 0.0) : from.normalize();
      Vec3 to = null;
      if (hot(foot)) {
         to = hunter.position().add(from.yRot(1.57F));
      } else if (Set.of("REEL", "OPEN", "TIRED").contains(doing)) {
         to = she.position().add(from.scale(1.7));
         if (inStep % 12 == 0 && she.distanceTo(hunter) < 2.6) {
            hit(she, 0.05F);
         }
      } else if (she.distanceTo(hunter) > 5.0) {
         to = she.position().add(from.scale(3.0));
      }
      if (doing.equals("LUNGE") && doneFor == 0 || Set.of("CUT", "BACKCUT", "THIRD").contains(doing) && doneFor == 5) {
         if (++guards % 4 != 0 && com.sololeveling.Combat.parry(hunter)) {
            turned++;
         }
      }
      if (to != null) {
         Vec3 by = to.subtract(hunter.position()), then = hunter.position().add(by.length() > 0.28 ? by.normalize().scale(0.28) : by), off = then.subtract(mid).multiply(1.0, 0.0, 1.0);
         then = off.length() > 12.0 ? mid.add(off.normalize().scale(12.0)) : then;
         hunter.setPos(then.x, mid.y, then.z);
      }
      if (duel % 600 == 0) {
         Campaign.LOG.info("[field chapter4] parrying, after {} s: part {}, {} of {}, falls {}, {} blows met of {}", duel / 20, Story.of(hunter).get("c4.part"), (int)she.getHealth(), (int)she.getMaxHealth(), Story.of(hunter).number("c4.falls"), turned, guards);
      }
   }

   private static void act(Play p, String beat) {
      Chapter4Greer she = Chapter4Greer.of(hunter);
      if (beat.startsWith("lead greer ")) {
         String spot = beat.substring(11);
         if (she == null || she.position().distanceTo(Spots.get(level, spot).at()) < 6.0 || hunter.distanceTo(she) > 4.0) {
            go(spot, 2.0);
         }
      } else if (beat.startsWith("near ") && Spots.get(level, beat.substring(5)) != null) {
         go(beat.substring(5), 1.5);
      } else if (beat.startsWith("talk ") && she != null && inStep % 40 == 0) {
         Chapter4Use.used(hunter, "greer");
      } else if (beat.startsWith("lesson ")) {
         lesson(she, beat.substring(7));
      } else if (beat.startsWith("tap ")) {
         String spot = "yard.tap." + beat.substring(4);
         if (go(spot, 2.0)) {
            Chapter4Use.used(hunter, spot);
         }
      } else if (beat.startsWith("wave ")) {
         fight();
      } else {
         switch (beat) {
            case "the first", "the four", "the guests", "the slagback" -> {
               if (beat.equals("the slagback") && Chapter4Slag.of(hunter, "beast").stream().anyMatch(one -> one.asleep())) {
                  go("yard.cold.middle", 1.5);
               } else {
                  fight();
               }
            }
            case "the three" -> hands(p);
            case "the tin" -> {
               if (go("yard.cold.tin", 2.0)) {
                  Chapter4Use.used(hunter, "yard.cold.tin");
               }
            }
            case "thursday draws" -> blow(p, 4);
            case "the duel" -> duel(she);
            default -> {
            }
         }
      }
   }

   private static void blow(Play p, int fire) {
      String spot = "yard.bellows." + fire;
      int beat = (int)p.notes.getOrDefault("c4.beat", 0);
      if (go(spot, 1.5) && beat > 46 && beat % 46 == 8) {
         Chapter4Use.used(hunter, spot);
      }
   }

   /** A talk answered straight through. */
   private static void said(String talk, int... picks) {
      Talk.open(hunter, null, talk);
      for (int pick : picks) {
         Talk.pick(hunter, Talk.serial(hunter), pick);
      }
      check(talk + " ends", !Talk.talking(hunter));
   }

   private static void hands(Play p) {
      Story story = Story.of(hunter);
      if (SEEN.add("sides")) {
         said("c4_bellows", 0, 0);
         said("c4_sorter", 0, 0, 0);
         said("c4_rigger", 1, 0);
         said("c4_yardcook", 0, 0);
         said("c4_bellows", 0, 0);
         check("the wager: three asked, the hat is told", story.holds("c4.wager=on,c4.guess1,c4.guess2,c4.guess3,c4.guessed"));
         said("c4_spoonman", 0, at, 0);
         check("the spoon: " + story.get("c4.spoon") + ", paid once", story.holds(at == 0 ? "c4.spoon=told,c4.paid.spoon" : "c4.spoon=sung,c4.paid.spoon"));
      }
      if (!story.holds("c4.sorted=yes")) {
         if (go("yard.sorting", 2.0) && inStep % 20 == 0) {
            Chapter4Use.used(hunter, "sorter");
         }
      } else if (!story.holds("c4.blown=yes")) {
         if (story.holds("c4.blow=on")) {
            blow(p, 2);
         } else if (go("yard.boy.2", 2.5) && inStep % 20 == 0) {
            Chapter4Use.used(hunter, "bellows");
         }
      } else if (go("yard.crane.rope", 2.0)) {
         Chapter4Use.used(hunter, "yard.crane.rope");
      }
   }

   private static void lesson(Chapter4Greer she, String which) {
      if (she == null) {
         return;
      }
      if (hunter.distanceTo(she) > 7.0) {
         go(she.position(), 5.0);
         return;
      }
      look(she);
      Vec3 from = hunter.position().subtract(she.position()).multiply(1.0, 0.0, 1.0).normalize();
      if (which.equals("foot") && she.doing().equals("LUNGE")) {
         Vec3 to = hunter.position().add(from.yRot(1.57F).scale(0.45));
         hunter.setPos(to.x, hunter.getY(), to.z);
      } else if (which.equals("late") && Set.of("CUT", "BACKCUT", "LATE", "THIRD").contains(she.doing()) && she.distanceTo(hunter) < 4.0) {
         Vec3 to = hunter.position().add(from.scale(0.3));
         hunter.setPos(to.x, hunter.getY(), to.z);
      } else if (which.equals("door") && she.doing().equals("OPEN")) {
         Vec3 to = she.position().add(from.scale(1.7));
         hunter.setPos(to.x, hunter.getY(), to.z);
         hit(she, 0.05F);
      }
   }

   private static void over() {
      Story story = Story.of(hunter);
      check("the chapter is played to its end, level " + Sys.data(hunter).level + ", duel " + duel / 20 + " s with " + story.number("c4.falls") + " falls, all in " + tick / 1200 + " min", true);
      check("the road alone leads from level 43 to about 62: " + Sys.data(hunter).level, Sys.data(hunter).level >= 60 && Sys.data(hunter).level <= 66);
      check(at == 0 ? "she walked everywhere she led to, set down " + Chapter4Body.setDown + " times" : "parried blows: " + turned + " tries of " + guards + ", her lunge turned aside: " + story.get("c4.parried"), at == 0 ? Chapter4Body.setDown == 0 : story.holds("c4.parried=yes"));
      said("c4_bellows", at, 0);
      check("Emptyfold: " + (at == 0 ? "asked, and she says it" : "not asked, which is allowed") + " (" + story.get("c4.village") + ")", story.get("c4.village").equals(at == 0 ? "asked" : ""));
      check("the hat goes to " + story.get("c4.hat"), story.holds("c4.hat,c4.paid.wager"));
      check("its end is " + story.get("c4.end"), story.get("c4.end").equals(ENDS[at]));
      check("the yard shows it", Chapter4Yard.stage(level) == (at == 0 ? Chapter4Works.BROKEN : Chapter4Works.SILENT));
      check("there is more smoke over the town: " + story.get("town.chimneys"), story.number("town.chimneys") == (at == 0 ? 17 : 14));
      check("something was brought home: " + story.get("c4.trophy"), !story.get("c4.trophy").isEmpty());
      check("the door: " + story.get("c4.supperdoor"), !story.get("c4.supperdoor").isEmpty() && !story.holds("c4.supperdoor=on") && !story.holds("c4.supperdoor=heard"));
      check("nobody of the yard is left behind", Chapter4Greer.of(hunter) == null && Chapter4Slag.of(hunter, "").isEmpty());
      end();
   }
}
