package com.huntercampaign.chapters;

import com.huntercampaign.Campaign;
import com.huntercampaign.Company;
import com.huntercampaign.Steps;
import com.huntercampaign.Story;
import com.huntercampaign.Talk;
import com.huntercampaign.places.Places;
import com.huntercampaign.places.Spots;
import com.huntercampaign.scenes.Play;
import com.huntercampaign.scenes.Stage;
import com.sololeveling.Floors;
import com.sololeveling.PlayerData;
import com.sololeveling.Sys;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * The end of chapter 5 to the end of the story with the real hunter of a game, in the real land, against the real bosses and
 * floors: nothing is said to be won that has not fallen here. client/PackTrial opens the world and looks where this says.
 * Between the places the hunter is set down; in the fights they strike with what a hunter of that level holds, in the
 * time their arm needs, and they cannot die: a blow that would have felled them is counted instead.
 */
@EventBusSubscriber(modid = Campaign.MODID)
public final class PackRoad {
   /** For the client: where to look, whether the legs go, and a picture that is wanted. */
   public static volatile Vec3 look;
   public static volatile boolean walks, over;
   public static volatile String step = "", picture = "", result = "";

   private static final List<String> ROAD = List.of("c5_wall", "c6_mist", "c6_inn", "c6_night", "c6_town", "c6_ray", "c6_foot", "c7_pass", "c7_west", "c7_bridge", "c7_doors", "c7_up", "c7_throne", "c7_who",
      "c8_down", "c8_5", "c8_10", "c8_12", "c8_15", "c8_18", "c8_19", "c8_20", "c8_up", "c8_home", "c8_ring", "end");
   private static final Map<String, List<String>> GOES = Map.ofEntries(Map.entry("c5_wall", List.of("c5.cause.out", "c5.wall")), Map.entry("c6_mist", List.of("ash.edge")), Map.entry("c6_inn", List.of("ash.edge", "ash.inn")), Map.entry("c6_night", List.of("ash.inn", "ash.fire")),
      Map.entry("c6_town", List.of("ash.street", "ash.tents", "ash.crooked")), Map.entry("c6_ray", List.of("ash.shoal")), Map.entry("c6_foot", List.of("ash.foot")), Map.entry("c7_pass", List.of("vale.mouth")),
      Map.entry("c7_west", List.of("vale.gate")), Map.entry("c7_bridge", List.of("keep.front")), Map.entry("c7_doors", List.of("keep.court", "keep.hall", "keep.door")),
      Map.entry("c7_up", List.of("keep.chapel", "keep.upper", "keep.throne")), Map.entry("c7_throne", List.of("keep.throne")), Map.entry("c7_who", List.of("keep.hall", "keep.stone")), Map.entry("c8_up", List.of("keep.front")),
      Map.entry("c8_home", List.of("keep.front")), Map.entry("c8_ring", List.of("town.bellpost", "town.table.1")));
   private static final Map<String, int[]> BOSSES = Map.of("c7_bridge", new int[] {0}, "c7_doors", new int[] {1, 2}, "c7_up", new int[] {3, 4, 5});
   private static final String[] BOSS_SPOTS = {"keep.warden", "keep.court", "keep.hall", "keep.chapel", "keep.upper", "keep.throne"};

   private static ServerPlayer hunter;
   private static String until = "end";
   private static boolean on;
   private static int inStep, talked, used, passed, failed, rest;
   private static final Map<String, Integer> SAID = new HashMap<>();
   private static final List<String> TIMES = new ArrayList<>();
   private static final Set<String> ONCE = new HashSet<>();

   private PackRoad() {
   }

   private static void log(String what, Object... with) {
      Campaign.LOG.info("[pack road] " + what, with);
   }

   private static void check(String what, boolean good) {
      if (good) {
         passed++;
      } else {
         failed++;
      }
      log("{} {}: {}", good ? "ok  " : "FAIL", step, what);
   }

   private static String word(String opt, String name, String otherwise) {
      for (String one : opt.split(",")) {
         if (one.startsWith(name + "=")) {
            return one.substring(name.length() + 1);
         }
      }
      return otherwise;
   }

   /** opt: from=STEP, to=STEP (stops when that one begins), words=work|town|walk: which earlier choices. */
   public static void begin(ServerPlayer player, String opt) {
      hunter = player;
      until = word(opt, "to", "end");
      String from = word(opt, "from", "c5_wall");
      Map<String, String> words = switch (word(opt, "words", "work")) {
         case "town" -> Map.of("ruddock.end", "town", "foes.cold", "beaten", "c2.wat", "greer", "c3.phial", "town", "c4.end", "broken", "ivo.end", "home", "past", "quiet", "c7.with", "marrit");
         case "walk" -> Map.of("ruddock.end", "walk", "foes.cold", "sneaked", "c2.wat", "town", "c3.phial", "town", "c4.end", "rung", "ivo.end", "stays", "past", "soldier", "c7.with", "ruddock");
         default -> Map.of("ruddock.end", "work", "foes.cold", "friend", "c2.wat", "town", "c3.phial", "greer", "c4.end", "broken", "ivo.end", "leads", "past", "mender", "c7.with", "tess");
      };
      words.forEach(Story.of(hunter)::set);
      ServerLevel level = hunter.serverLevel();
      long began = System.nanoTime();
      if (from.equals("c5_wall")) {
         Places.ALL.get("camp").build(level);
         log("the camp was built in {} s", (System.nanoTime() - began) / 1000000000L);
      }
      EndingSpots.all(level);
      level.setDayTime(3000L);
      gear(from.equals("c5_wall") ? 80 : from.startsWith("c8") ? 100 : from.startsWith("c7") ? 90 : 85);
      if (until.equals("end")) { // the last evening is in the town
         for (String place : List.of("town", "road")) {
            Places.ALL.get(place).build(level);
         }
         log("the town and its road were built in {} s", (System.nanoTime() - began) / 1000000000L);
      }
      hunter.setGameMode(GameType.SURVIVAL);
      if (from.matches("c8_[0-9]+")) { // the floors before it count as won when the road begins here
         Floors.setCleared(hunter.server, Integer.parseInt(from.substring(3)) - 1);
      }
      check("the story can begin at " + from, Stage.jump(hunter, from, ""));
      Company.join(hunter);
      on = true;
   }

   /** What a hunter of this level wears and can do, the way Solo Leveling's own duels have it: plain gear of that rank, half the points in strength. */
   private static void gear(int level) {
      Sys.setLevel(hunter, level);
      try {
         PlayerData data = Sys.data(hunter);
         int points = Sys.pointsAt(level);
         for (int i = 0; i < 3; i++) {
            Object ranks = EndingBridge.call("com.sololeveling.BalanceSim", "ranksFor", null, new Class<?>[] {int.class}, i == 0 ? points / 2 : points / 4);
            Object stat = Class.forName("com.sololeveling.Stat").getField(new String[] {"STRENGTH", "VITALITY", "INTELLIGENCE"}[i]).get(null);
            data.stats[((Enum<?>)stat).ordinal()] = (Integer)ranks;
         }
         Object rank = Class.forName("com.sololeveling.Rank").getField(level < 95 ? "A" : "S").get(null);
         if (EndingBridge.call("com.sololeveling.GearBalance", "ordinary", null, new Class<?>[] {ServerLevel.class, rank.getClass()}, hunter.serverLevel(), rank) instanceof ItemStack[] set) {
            EquipmentSlot[] slots = {EquipmentSlot.MAINHAND, EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
            for (int i = 0; i < slots.length && i < set.length; i++) {
               hunter.setItemSlot(slots[i], set[i]);
            }
         }
      } catch (ReflectiveOperationException e) {
         Campaign.LOG.warn("[pack road] no gear of that rank", e);
      }
      Sys.applyAttributes(hunter);
      hunter.setHealth(hunter.getMaxHealth());
      log("the hunter is level {} with {} and {} health", level, hunter.getMainHandItem().getHoverName().getString(), hunter.getMaxHealth());
   }

   // ---------------------------------------------------------------- each tick

   @SubscribeEvent
   public static void onTick(ServerTickEvent.Post event) {
      if (!on || over) {
         return;
      }
      hunter = event.getServer().getPlayerList().getPlayers().stream().findFirst().orElse(null);
      if (hunter == null || !hunter.isAlive()) {
         return;
      }
      try {
         one();
      } catch (RuntimeException e) {
         Campaign.LOG.error("[pack road] broke at {}", step, e);
         check("nothing breaks", false);
         finish();
      }
   }

   private static void finish() {
      on = false;
      look = null;
      walks = false;
      log("times: {}", TIMES);
      log("fights: {}", FOUGHT);
      result = (failed == 0 ? "PASSED" : "FAILED") + " road: " + passed + " passed, " + failed + " failed";
      log(result);
      over = true;
   }

   private static String beat() {
      Play p = Stage.of(hunter);
      if (p == null || !(EndingBridge.field(Play.class.getName(), "at", p) instanceof Integer i) || !(EndingBridge.field(com.huntercampaign.scenes.Scene.class.getName(), "beats", p.scene) instanceof List<?> beats) || i >= beats.size()) {
         return "nothing";
      }
      return String.valueOf(EndingBridge.field(com.huntercampaign.scenes.Scene.Beat.class.getName(), "name", beats.get(i)));
   }

   private static void one() {
      inStep++;
      hunter.getFoodData().eat(20, 1.0F);
      String now = Steps.now(hunter);
      if (!now.equals(step)) {
         if (!step.isEmpty()) {
            TIMES.add(step + " " + inStep / 20 + " s");
            int i = ROAD.indexOf(step);
            log("{} done after {} s", step, inStep / 20);
            check("leads on to " + now, i >= 0 && i + 1 < ROAD.size() && ROAD.get(i + 1).equals(now));
         }
         step = now;
         inStep = 0;
         if (foe != null) { // the step went on in the same moment
            log("{} is down after {} s, {} blows; hit {} times, hardest {}, would have fallen {} times", foeName, fought / 20, blows, taken, most, downs);
            FOUGHT.put(foeName, fought / 20 + " s, " + blows + " blows, would have fallen " + downs + " times");
         }
         foe = null;
         walks = false;
         if (now.equals(until) || now.equals("end")) {
            if (rest == 0) {
               picture = "road-" + now;
            }
            finish();
            return;
         }
      }
      if (inStep > LONGEST) {
         check("comes to its end (it stands at " + beat() + ", talk " + Talk.node(hunter) + ", the hunter at " + hunter.blockPosition().toShortString() + ")", false);
         finish();
         return;
      }
      Play p = Stage.of(hunter);
      if (p == null) {
         return;
      }
      if (EndingBridge.field(Play.class.getName(), "broken", p) instanceof Integer broken && broken > 0 && ONCE.add("broken " + step)) {
         check("no beat breaks (" + beat() + ")", false);
      }
      if (inStep == 110 || inStep == 500) {
         picture = "road-" + step + "-" + inStep;
      }
      if (Talk.talking(hunter)) {
         walks = false;
         if (Talk.node(hunter).isEmpty()) {
            return;
         }
         people();
         if (++talked % 40 == 20 && ONCE.add("talk " + step + Talk.node(hunter)) && ONCE.add("talk picture " + step)) {
            picture = "road-" + step + "-talk";
         } else if (talked % 40 == 0) {
            answer();
         }
         return;
      }
      talked = 0;
      if (step.equals("c5_wall") && wall(p)) {
         return;
      }
      if (fights()) {
         return;
      }
      walk();
      hands();
      if (inStep % 4 == 0) {
         people();
      }
   }

   private static final int LONGEST = 20 * 60 * 14;

   private static void people() {
      hunter.serverLevel().getEntitiesOfClass(Mob.class, hunter.getBoundingBox().inflate(14.0, 6.0, 14.0), one -> one.getType().builtInRegistryHolder().key().location().getNamespace().equals(Campaign.MODID) && hunter.hasLineOfSight(one)).stream()
         .min(java.util.Comparator.comparingDouble(hunter::distanceToSqr)).ifPresent(one -> look = one.getEyePosition());
   }

   private static void answer() {
      String node = Talk.node(hunter);
      int pick = SAID.merge(step + node, 1, Integer::sum) - 1, serial = Talk.serial(hunter);
      if (step.equals("c7_who") && node.equals("start") || step.equals("c7_throne") && node.equals("now") || node.equals("know")) {
         pick = 0;
      }
      int answers = EndingBridge.field(Talk.class.getName(), "OPEN", null) instanceof Map<?, ?> open && open.get(hunter.getUUID()) instanceof Record one
         && EndingBridge.call(one.getClass().getName(), "answers", one, new Class<?>[0]) instanceof List<?> list ? list.size() : 0;
      Talk.pick(hunter, serial, answers == 0 ? -1 : Math.min(pick % 6, answers - 1));
   }

   private static void walk() {
      List<String> to = step.startsWith("c8_") && !GOES.containsKey(step) ? List.of("lift.hall") : GOES.getOrDefault(step, List.of());
      if (inStep % 100 != 20 || to.isEmpty()) {
         return;
      }
      String spot = to.get(inStep / 100 % to.size());
      if (beat().equals("at the table")) {
         spot = "town.table.1";
      } else if (step.equals("c8_home") && EndingScenes.home(hunter)) {
         spot = "town.square";
      }
      Spots.Spot at = Spots.get(hunter.serverLevel(), spot);
      if (at == null) {
         if (ONCE.add("spot " + spot)) {
            check("there is a spot " + spot, false);
         }
         return;
      }
      put(at.at().add(0.6, 0.0, 0.6));
   }

   private static void put(Vec3 at) {
      hunter.fallDistance = 0.0F;
      hunter.teleportTo(hunter.serverLevel(), at.x, at.y + 0.1, at.z, Set.of(), hunter.getYRot(), hunter.getXRot());
   }

   /** Uses whatever and whoever is near, one after the other. */
   private static void hands() {
      if (inStep % 15 != 0) {
         return;
      }
      if (beat().equals("the bell")) {
         BlockPos post = BlockPos.containing(Spots.get(hunter.serverLevel(), "town.bellpost").at());
         for (BlockPos q : BlockPos.betweenClosed(post.offset(-4, 0, -4), post.offset(4, 6, 4))) {
            if (hunter.serverLevel().getBlockState(q).is(Blocks.BELL)) {
               look = q.getCenter();
               hunter.gameMode.useItemOn(hunter, hunter.level(), ItemStack.EMPTY, InteractionHand.MAIN_HAND, new net.minecraft.world.phys.BlockHitResult(q.getCenter(), net.minecraft.core.Direction.SOUTH, q.immutable(), false));
               return;
            }
         }
      }
      // as the game itself does it, so that every other mod's say is heard as well
      List<Entity> near = hunter.serverLevel().getEntitiesOfClass(Entity.class, hunter.getBoundingBox().inflate(12.0, 5.0, 12.0), one -> one != hunter && one.getType().builtInRegistryHolder().key().location().getNamespace().equals(Campaign.MODID));
      if (!near.isEmpty()) {
         Entity one = near.get(used++ % near.size());
         look = one.getBoundingBox().getCenter();
         hunter.interactOn(one, InteractionHand.MAIN_HAND);
      }
   }

   // ---------------------------------------------------------------- the wall of fog

   private static int wallAt;
   private static Vec3 deepest;

   /** First with level 80 (the quests done on the way give some levels), who is thrown back; then with 85, who walks through. True while this is going on. */
   private static boolean wall(Play p) {
      Spots.Spot in = Spots.get(hunter.serverLevel(), "c5.in"), before = Spots.get(hunter.serverLevel(), "c5.wall");
      if (!beat().equals("through the wall") || in == null || before == null) {
         return false;
      }
      wallAt++;
      look = in.at().add(40.0, 1.6, 0.0);
      if (wallAt == 1) {
         put(before.at());
         log("before the wall at {}, the other side is {}", before.at(), in.at());
         deepest = hunter.position();
      } else if (wallAt < 360) {
         walks = true;
         if (hunter.getX() > deepest.x) {
            deepest = hunter.position();
         }
         if (wallAt == 200) {
            picture = "road-wall-80";
         }
      } else if (wallAt == 360) {
         walks = false;
         check("a hunter of level " + Sys.data(hunter).level + " does not get through (got to " + Math.round(deepest.x) + ", is at " + Math.round(hunter.getX()) + ")", Steps.now(hunter).equals("c5_wall") && hunter.position().horizontalDistance() > 2960.0);
         gear(85);
         put(before.at());
      } else if (wallAt == 440) {
         check("level 85 gives the skill that opens it", com.sololeveling.Mistward.earned(Sys.data(hunter)) && lifted());
      } else if (wallAt > 440) {
         walks = true;
         if (wallAt % 200 == 100) {
            picture = "road-wall-85-" + wallAt;
         }
         if (wallAt > 1400 && wallAt % 10 == 0) { // the ground is in the way: on, a little at a time
            if (ONCE.add("pushed")) {
               log("the legs alone do not get through: at {}", hunter.blockPosition().toShortString());
            }
            int x = hunter.getBlockX() + 2, z = hunter.getBlockZ();
            put(new Vec3(x + 0.5, hunter.serverLevel().getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), z + 0.5));
         }
      }
      return true;
   }

   private static boolean lifted() {
      return Boolean.TRUE.equals(EndingBridge.call("com.hollowcrown.FogWall", "lifted", null, new Class<?>[] {net.minecraft.world.entity.player.Player.class}, hunter));
   }

   // ---------------------------------------------------------------- the fights

   private static final Map<String, String> FOUGHT = new TreeMap<>();
   private static LivingEntity foe;
   private static String foeName = "";
   private static int fought, blows, downs, taken, waited, still;
   private static float most, last;
   private static int floor;

   /** True while there is something to fight. */
   private static boolean fights() {
      if (foe != null) {
         fight();
         return true;
      }
      if (step.equals("c6_ray") && !EndingWatch.won(hunter, "vael") && beat().equals("bring him down")) {
         return stands("vael", "ash.shoal", one -> one.getType().builtInRegistryHolder().key().location().toString().equals("solo_leveling:ava_lord"), 180.0);
      }
      int[] bosses = BOSSES.get(step);
      if (bosses != null && (!step.equals("c7_bridge") || beat().equals("the causeway"))) {
         for (int boss : bosses) {
            if (!EndingWatch.won(hunter, "boss." + boss)) {
               if (boss == 0 && !fallen()) {
                  return true;
               }
               return stands("boss." + boss, BOSS_SPOTS[boss], one -> one.getTags().contains("hc_citadel_boss_" + boss), 60.0);
            }
         }
      }
      if (step.startsWith("c8_") && !GOES.containsKey(step)) {
         return descent();
      }
      return false;
   }

   private static int fell;

   /** Once, before the castle: a real fall, and where one wakes. True when that is behind us. */
   private static boolean fallen() {
      if (fell == 0) {
         fell = 1;
         put(Spots.get(hunter.serverLevel(), "keep.front").at());
         return false;
      }
      if (fell < 80) {
         if (++fell == 80) {
            log("a fall on purpose; the place to wake is {}", Story.of(hunter).get("c6.wake"));
            hunter.hurt(hunter.damageSources().genericKill(), 1.0E9F);
         }
         return false;
      }
      if (fell == 80) {
         fell = 81;
         Vec3 at = Spots.get(hunter.serverLevel(), "keep.front").at();
         double far = hunter.position().distanceTo(at);
         check("after a fall the hunter wakes before the castle (" + Math.round(far) + " blocks from it, in " + hunter.level().dimension().location() + ")", far < 24.0);
         check("the step is still the same", Steps.now(hunter).equals("c7_bridge"));
         gear(95);
      }
      return ++fell > 160;
   }

   /** Goes to its ground until it stands there. */
   private static boolean stands(String name, String spot, java.util.function.Predicate<Entity> is, double near) {
      for (Entity one : hunter.serverLevel().getEntities(hunter, hunter.getBoundingBox().inflate(near), is)) {
         if (one instanceof LivingEntity living && living.isAlive()) {
            foe = living;
            foeName = name;
            fought = blows = downs = taken = still = waited = 0;
            most = 0.0F;
            last = living.getHealth();
            log("{} stands: {} with {} health at {}", name, one.getType().getDescription().getString(), living.getHealth(), one.blockPosition().toShortString());
            return true;
         }
      }
      if (waited++ % 200 == 0) {
         Spots.Spot at = Spots.get(hunter.serverLevel(), spot);
         Vec3 to = at.at();
         if (name.equals("vael")) { // on the sand, not on the pier
            to = to.add(0.0, 0.0, -14.0);
         }
         put(to);
      }
      if (waited > 2400 && ONCE.add("no " + name)) {
         check(name + " comes when a hunter does", false);
      }
      return true;
   }

   private static void fight() {
      fought++;
      look = foe.getBoundingBox().getCenter();
      if (foe.isRemoved() || !foe.isAlive()) {
         if (waited++ == 0) {
            log("{} is down after {} s, {} blows; hit {} times, hardest {}, would have fallen {} times", foeName, fought / 20, blows, taken, most, downs);
            FOUGHT.put(foeName, fought / 20 + " s, " + blows + " blows, would have fallen " + downs + " times");
         }
         if (EndingWatch.won(hunter, foeName)) {
            check("the real fall of " + foeName + " is noticed", true);
            foe = null;
            waited = 0;
         } else if (waited > 400) {
            check("the real fall of " + foeName + " is noticed (gone because " + foe.getRemovalReason() + ")", false);
            foe = null;
            waited = 0;
         }
         return;
      }
      if (fought == 200 || fought == 1200) {
         picture = "road-" + foeName + "-" + fought;
      }
      float health = foe.getHealth();
      if (health < last) {
         still = 0;
      } else if (++still % 1200 == 0) {
         log("{} has taken nothing for {} s (health {} of {}, {} away, sees {})", foeName, still / 20, health, foe.getMaxHealth(), Math.round(foe.distanceTo(hunter)), hunter.hasLineOfSight(foe));
      }
      last = health;
      if (fought % 600 == 0) {
         log("{} after {} s: {} of {} health", foeName, fought / 20, Math.round(health), Math.round(foe.getMaxHealth()));
      }
      double reach = foe.getBbWidth() * 0.5 + 2.2;
      Vec3 by = hunter.position().subtract(foe.position());
      if (by.horizontalDistance() > reach + 0.8 || Math.abs(by.y) > 3.0) {
         if (fought % 10 == 0) { // runs after it, and is there half a second later
            Vec3 way = by.horizontalDistance() < 0.1 ? new Vec3(0.0, 0.0, 1.0) : by.multiply(1.0, 0.0, 1.0).normalize();
            Vec3 to = EndingSpots.free(hunter.serverLevel(), foe.position().add(way.scale(reach)), 3);
            put(to != null ? to : foe.position().add(way.scale(reach)));
         }
      }
      if (hunter.getAttackStrengthScale(0.5F) >= 1.0F && hunter.distanceTo(foe) < foe.getBbWidth() * 0.5 + 4.5 && fought > 40) {
         hunter.lookAt(EntityAnchorArgument.Anchor.EYES, foe.getBoundingBox().getCenter());
         hunter.attack(foe);
         hunter.swing(InteractionHand.MAIN_HAND, true);
         blows++;
      }
   }

   /** The floors: whether the way is open is the campaign's work; who is on them is fought by Solo Leveling's own trial, with real blows. */
   private static boolean descent() {
      int want = Integer.parseInt(step.equals("c8_down") ? "1" : step.substring(3));
      if (EndingWatch.won(hunter, "floor." + want)) {
         if (floor != 0) {
            floor = 0;
            waited = 0;
            check("the real win of floor " + want + " is noticed", true);
         }
         if (Floors.floor(hunter) != 0 && ++waited == 200) {
            log("up again from floor {}: {}", want, Floors.withdraw(hunter));
         }
         return Floors.floor(hunter) != 0;
      }
      if (floor == 0) {
         String beat = beat();
         if (!beat.equals("floor " + want)) {
            return false; // somebody still has something to say
         }
         if (++waited < 160) { // and whoever waits is there
            if (waited == 20) {
               put(Spots.get(hunter.serverLevel(), "lift.hall").at());
            } else if (waited == 120) {
               picture = "road-lift-" + want;
            }
            return waited > 20;
         }
         waited = 0;
         check("the way to floor " + want + " is open (" + Floors.cleared(hunter.server) + " cleared)", Floors.cleared(hunter.server) >= want - 1);
         floor = want;
         fought = 0;
         com.sololeveling.DeepTrial.fight(hunter, want);
         check("floor " + want + " takes the hunter in", Floors.floor(hunter) == want);
         return true;
      }
      fought++;
      look = null;
      if (fought == 300) {
         picture = "road-floor-" + want;
      }
      if (com.sololeveling.DeepTrial.step(hunter)) {
         FOUGHT.put("floor." + want, fought / 20 + " s");
         if (!EndingWatch.won(hunter, "floor." + want)) {
            check("floor " + want + " is won by blows", false);
            finish();
         }
      }
      return true;
   }

   @SubscribeEvent(priority = EventPriority.LOWEST)
   public static void onBlow(LivingDamageEvent.Pre event) {
      if (!on || event.getEntity() != hunter || event.getSource().is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) {
         return;
      }
      taken++;
      most = Math.max(most, event.getNewDamage());
      if (event.getNewDamage() >= hunter.getHealth()) {
         downs++;
         event.setNewDamage(0.0F);
         hunter.setHealth(hunter.getMaxHealth());
      }
   }
}
