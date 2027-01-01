package com.huntercampaign.places;

import com.huntercampaign.Campaign;
import com.huntercampaign.Fields;
import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** The Toll Pit on a flat field and on a copy of the real rise: :campaign:runFieldServer -Pfield=pit, "[field pit]" in the log. */
@EventBusSubscriber(modid = Campaign.MODID)
@GameTestHolder("hunter_pit")
public final class TollPitTest {
   private static final int R = TollPitKit.R;
   /** Waypoints for the game's own path finding, u, height of the block underfoot, v. */
   private static final int[][] FRONT = {{26, -1, 77}, {10, -1, 74}, {0, -1, 66}, {-4, 35, 57}, {-9, 35, 47}, {-25, 28, 47}, {-29, 28, 40}, {-37, 28, 26}, {-37, 28, 9}, {-35, 21, -2}, {-34, 21, -12}, {-25, 21, -25}, {-11, 21, -32}, {7, 14, -31},
      {20, 14, -25}, {29, 14, -14}, {26, 14, -7}, {26, 7, 11}, {18, 7, 22}, {-3, 7, 24}, {-15, 7, 22}, {-26, 7, 13}, {-26, 0, -5}, {-15, 0, -1}, {6, 0, -4}, {6, 4, -11}, {6, 4, -15}};
   /** What the freed walk: from the shed up and out through the drain. */
   private static final int[][] OUT = {{33, 14, -8}, {33, 14, -5}, {33, 8, -12}, {45, 18, -12}, {45, 18, -5}, {51, 18, -5}, {51, 18, 8}, {53, 18, 13}};
   private static ServerLevel level;
   private static int passed, failed, age;
   private static boolean finished;

   private TollPitTest() {
   }

   @GameTest(templateNamespace = "solo_leveling", template = "selftest", timeoutTicks = 100000)
   @PrefixGameTestTemplate(false)
   public static void pit(GameTestHelper helper) {
      helper.succeedWhen(() -> {
         if (Fields.on("pit") && !finished) {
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
      Campaign.LOG.info("[field pit] {} {}", good ? "ok  " : "FAIL", what);
   }

   @SubscribeEvent
   public static void onTick(ServerTickEvent.Post event) {
      if (!Fields.on("pit") || finished || event.getServer().getTickCount() < 40) {
         return;
      }
      level = event.getServer().overworld();
      BlockPos one = Fields.origin("pit").offset(-200, -35, 0), two = Fields.origin("pit").offset(150, -35, 0);
      try {
         if (age == 0) {
            force(one);
            force(two);
         } else if (age == 20) {
            build(one, TollPit.Field.FLAT, "flat");
         } else if (age == 140 && dark(one) || age == 260 && dark(two)) {
            return; // this server does not wait between ticks, the light is made beside it in its own time
         } else if (age == 140) {
            settled(one, "flat");
            build(two, TollPit.Field.HILL, "hill");
         } else if (age == 260) {
            settled(two, "hill");
            finished = true;
            Campaign.LOG.info("[field pit] {}: {} passed, {} failed", failed == 0 ? "PASSED" : "FAILED", passed, failed);
         }
      } catch (RuntimeException e) {
         Campaign.LOG.error("[field pit] broke", e);
         failed++;
         finished = true;
         Campaign.LOG.info("[field pit] FAILED: {} passed, {} failed", passed, failed);
      }
      age++;
   }

   private static long since;

   private static boolean dark(BlockPos middle) {
      if (level.getBrightness(net.minecraft.world.level.LightLayer.BLOCK, middle.offset(6, 5, -16)) >= 11) {
         since = 0;
         return false;
      }
      since = since == 0 ? System.currentTimeMillis() : since;
      return System.currentTimeMillis() - since < 40000;
   }

   private static void force(BlockPos middle) {
      for (int x = middle.getX() - R - 8 >> 4; x <= middle.getX() + R + 8 >> 4; x++) {
         for (int z = middle.getZ() - R - 8 >> 4; z <= middle.getZ() + R + 8 >> 4; z++) {
            level.setChunkForced(x, z, true);
         }
      }
   }

   private static long sum(BlockPos middle) {
      long sum = 7;
      for (BlockPos p : BlockPos.betweenClosed(middle.offset(-R, TollPitKit.DOWN, -R), middle.offset(R, 60, R))) {
         sum = sum * 31 + Block.getId(level.getBlockState(p));
      }
      return sum;
   }

   private static long first;

   private static void build(BlockPos middle, TollPit.Field field, String name) {
      TollPit.build(level, middle, field);
      first = sum(middle);
      int again = TollPit.build(level, middle, field);
      check(name + ": a second build changes nothing (" + again + " blocks)", again == 0 && sum(middle) == first);
   }

   /** The same questions asked of a pit that stands on real land (TollPitShots asks them when its pictures are done). */
   static void ask(ServerLevel of, BlockPos middle, String name) {
      level = of;
      passed = failed = 0;
      first = sum(middle);
      settled(middle, name);
      Campaign.LOG.info("[field pit] {} {}: {} passed, {} failed", name, failed == 0 ? "PASSED" : "FAILED", passed, failed);
   }

   /** Six seconds later: water has had the time to run and sand to fall. */
   private static void settled(BlockPos middle, String name) {
      int moved = TollPit.build(level, middle, TollPit.Field.NONE);
      check(name + ": nothing ran, fell or grew in six seconds (" + moved + " blocks)", moved == 0 && sum(middle) == first);
      Map<String, Spots.Spot> spots = Spots.under(level, "pit.");
      for (String want : List.of("road", "gate", "drain", "crane", "terrace.1", "terrace.5", "guard.1", "guard.16", "shed", "cage", "weigher", "counting", "ledger", "overseer", "ruddock", "wake", "rim", "slate.1", "slate.6", "hand.22")) {
         if (!spots.containsKey("pit." + want)) {
            check(name + ": pit." + want + " is set", false);
         }
      }
      int bad = 0;
      for (var spot : spots.entrySet()) {
         Vec3 at = spot.getValue().at();
         BlockPos p = BlockPos.containing(at);
         boolean free = level.noCollision(new AABB(at.x - 0.3, at.y + 0.01, at.z - 0.3, at.x + 0.3, at.y + 1.85, at.z + 0.3)) && level.getFluidState(p).isEmpty();
         boolean ground = !level.noCollision(new AABB(at.x - 0.3, at.y - 0.55, at.z - 0.3, at.x + 0.3, at.y, at.z + 0.3));
         if (!free || !ground) {
            bad++;
            Campaign.LOG.info("[field pit] {}: {} at {} is {}", name, spot.getKey(), local(middle, p), free ? "over nothing" : "not free: " + level.getBlockState(p) + ", " + level.getBlockState(p.above()));
         }
      }
      check(name + ": all " + spots.size() + " spots stand on free ground", bad == 0);

      int held = 0;
      for (int u = -8; u <= 8; u++) {
         for (int v = -3; v <= 13; v++) {
            boolean floor = level.getBlockState(middle.offset(u, 0, v)).isCollisionShapeFullBlock(level, middle.offset(u, 0, v));
            for (int h = 1; h <= 10; h++) {
               floor &= level.getBlockState(middle.offset(u, h, v)).isAir();
            }
            held += floor ? 0 : 1;
         }
      }
      check(name + ": Ruddock's floor is 17 by 17, level, with 10 blocks free over it (" + held + " columns are not)", held == 0);

      walk(middle, name + ": the front road, by the game's path finding", FRONT);
      walk(middle, name + ": from the shed out through the drain, by the game's path finding", OUT);

      BlockPos counting = BlockPos.containing(spots.get("pit.counting").at());
      Set<BlockPos> fromGate = reach(List.of(feet(spots, "pit.gate")), middle, 3);
      check(name + ": block by block, gate to counting house with no fall over 3", fromGate.contains(counting));
      check(name + ": drain to counting house", reach(List.of(feet(spots, "pit.drain")), middle, 3).contains(counting));
      check(name + ": crane to counting house", reach(List.of(feet(spots, "pit.crane")), middle, 3).contains(counting));
      Set<BlockPos> land = reach(List.of(feet(spots, "pit.road")), middle, 3);
      check(name + ": one can walk from the road to the crane's foot and to the drain (" + land.contains(feet(spots, "pit.crane")) + ", " + land.contains(feet(spots, "pit.drain")) + ")",
         land.contains(feet(spots, "pit.crane")) && land.contains(feet(spots, "pit.drain")));

      // everywhere one can get to, falling as far as one likes, has a way back to the road
      Map<BlockPos, List<BlockPos>> back = new HashMap<>();
      Set<BlockPos> all = flood(List.of(feet(spots, "pit.road"), feet(spots, "pit.crane"), feet(spots, "pit.gate"), feet(spots, "pit.cage")), middle, 99, back);
      Set<BlockPos> out = new HashSet<>();
      ArrayDeque<BlockPos> next = new ArrayDeque<>();
      next.add(feet(spots, "pit.road"));
      out.add(next.peek());
      while (!next.isEmpty()) {
         for (BlockPos p : back.getOrDefault(next.poll(), List.of())) {
            if (out.add(p)) {
               next.add(p);
            }
         }
      }
      int stuck = 0;
      for (BlockPos p : all) {
         if (!out.contains(p) && !inCage(middle, p) && stuck++ < 12) {
            Campaign.LOG.info("[field pit] {}: no way out from {} {}", name, local(middle, p), around(p));
         }
      }
      check(name + ": nobody can get stuck (" + all.size() + " places, " + stuck + " without a way out)", stuck == 0 && all.size() > 8000);

      check(name + ": the hollow behind the falling water can be reached and left", all.contains(middle.offset(-28, 2, -15)) && out.contains(middle.offset(-28, 2, -15)));
      cover(middle, name, spots);
      foes(middle, name, spots);
      TollPit.openCage(level);
      check(name + ": Marrit's cage opens", reach(List.of(feet(spots, "pit.cage")), middle, 3).contains(feet(spots, "pit.cage.door")));
      int sky = level.getBrightness(net.minecraft.world.level.LightLayer.SKY, middle.offset(0, 1, 7)), lamp = level.getBrightness(net.minecraft.world.level.LightLayer.BLOCK, middle.offset(6, 5, -16));
      check(name + ": daylight falls to the floor (" + sky + ") and lamps shine (" + lamp + ")", sky >= 12 && lamp >= 11);
   }

   private static String around(BlockPos p) {
      StringBuilder said = new StringBuilder();
      for (Direction way : Direction.values()) {
         said.append(way.getName()).append(' ').append(net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(level.getBlockState(p.relative(way)).getBlock()).getPath()).append(", ");
      }
      return said.append("in ").append(level.getBlockState(p).getBlock()).toString();
   }

   private static boolean inCage(BlockPos middle, BlockPos p) {
      BlockPos l = p.subtract(middle);
      return l.getX() >= 28 && l.getX() <= 33 && l.getZ() >= 10 && l.getZ() <= 15 && l.getY() >= 7 && l.getY() <= 11;
   }

   /**
    * Each hiding place is out of every guard's sight at one watch at least, for a hunter who crouches: 9 blocks, 65 degrees
    * to each side and the 38 he sways (foes/Watch, TollMan). At a watch every second pair stands.
    */
   private static void cover(BlockPos middle, String name, Map<String, Spots.Spot> spots) {
      int open = 0, always = 0;
      for (int i = 1; i <= TollPitWorks.HIDES.length; i++) {
         Vec3 hide = spots.get("pit.hide." + i).at().add(0, 1.0, 0);
         boolean[] seen = new boolean[2];
         for (int g = 1; g <= TollPit.GUARDS.length; g++) {
            Spots.Spot guard = spots.get("pit.guard." + g);
            Vec3 eye = guard.at().add(0, 1.62, 0), to = hide.subtract(eye);
            if (to.length() < 9.5 && new Vec3(to.x, 0, to.z).normalize().dot(Vec3.directionFromRotation(0, guard.yaw())) > -0.23
               && level.clip(new net.minecraft.world.level.ClipContext(eye, hide, net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, net.minecraft.world.phys.shapes.CollisionContext.empty())).getType() == net.minecraft.world.phys.HitResult.Type.MISS) {
               seen[(g - 1) / 2 % 2] = true;
            }
         }
         always += seen[0] || seen[1] ? 0 : 1;
         if (seen[0] && seen[1]) {
            open++;
            Campaign.LOG.info("[field pit] {}: hide.{} is seen at both watches", name, i);
         }
      }
      check(name + ": each of the " + TollPitWorks.HIDES.length + " hiding places is out of sight at one watch or both (" + always + " at both)", open == 0);
      int bare = 0;
      for (int g = 1; g <= TollPit.GUARDS.length; g++) {
         Vec3 at = spots.get("pit.guard." + g).at();
         double near = 99;
         for (int i = 1; i <= TollPitWorks.HIDES.length; i++) {
            Vec3 hide = spots.get("pit.hide." + i).at();
            near = Math.min(near, Math.abs(hide.y - at.y) > 1.5 ? 99 : hide.distanceTo(at));
         }
         if (near > 24) {
            bare++;
            Campaign.LOG.info("[field pit] {}: no cover on the bench of guard {}", name, g);
         }
      }
      check(name + ": cover within 24 blocks on the bench of every post (" + bare + " without)", bare == 0);
   }

   /** What the foes ask of the ground (docs/campaign/FOES.md), with their own bodies and the way they look for a way. */
   private static void foes(BlockPos middle, String name, Map<String, Spots.Spot> spots) {
      int posts = TollPit.GUARDS.length;
      check(name + ": " + posts + " posts, an even number of pairs", posts >= 8 && posts % 4 == 0);
      net.minecraft.world.entity.Mob guard = (net.minecraft.world.entity.Mob)com.huntercampaign.foes.Foes.CAPTIVE.get().create(level);
      double own = guard.getAttributeValue(Attributes.FOLLOW_RANGE); // a captive's; a toll man's is 64
      StringBuilder broken = new StringBuilder();
      int longest = 0;
      for (int i = 0; i < posts; i++) {
         for (int to : new int[] {i ^ 1, (i + 2) % posts}) {
            int far = hike(guard, spots.get("pit.guard." + (i + 1)).at(), spots.get("pit.guard." + (to + 1)).at(), 64);
            longest = Math.max(longest, far);
            if (far < 0) {
               broken.append(' ').append(i + 1).append(" to ").append(to + 1).append(" ends at ").append(local(middle, guard.blockPosition())).append(',');
            }
         }
      }
      check(name + ": guards walk from post to post of a pair and on to the next pair, the longest " + longest + " blocks" + (broken.isEmpty() ? "" : "; not" + broken), broken.isEmpty());
      // the ten, where foes/Shed puts them
      Spots.Spot shed = spots.get("pit.shed");
      Vec3 along = Vec3.directionFromRotation(0, shed.yaw() + 90), ahead = Vec3.directionFromRotation(0, shed.yaw()), drain = spots.get("pit.drain").at();
      int there = 0, room = 0;
      longest = 0;
      for (int i = 0; i < 10; i++) {
         Vec3 stand = shed.at().add(along.scale((i % 5 - 2) * 1.15)).add(ahead.scale(i < 5 ? 0.7 : -0.7));
         room += stands(BlockPos.containing(stand)) ? 1 : 0;
         int far = hike(guard, stand, drain, own);
         there += far < 0 ? 0 : 1;
         longest = Math.max(longest, far);
         if (far < 0) {
            Campaign.LOG.info("[field pit] {}: freed hunter {} ends at {}", name, i + 1, local(middle, guard.blockPosition()));
         }
      }
      check(name + ": " + there + " of 10 freed find the way from the shed to the drain, " + longest + " blocks; " + room + " have a place of their own there", there == 10 && room == 10);
      guard.discard();
      // the Weigher: level ground he and the hunter can move on, with four blocks of air
      Vec3 at = spots.get("pit.weigher").at();
      BlockPos from = BlockPos.containing(at);
      Set<BlockPos> flat = new HashSet<>(Set.of(from));
      ArrayDeque<BlockPos> next = new ArrayDeque<>(flat);
      int w = 0, e = 0, n = 0, s = 0;
      while (!next.isEmpty()) {
         BlockPos p = next.poll();
         w = Math.min(w, p.getX() - from.getX());
         e = Math.max(e, p.getX() - from.getX());
         n = Math.min(n, p.getZ() - from.getZ());
         s = Math.max(s, p.getZ() - from.getZ());
         for (Direction way : Direction.Plane.HORIZONTAL) {
            BlockPos q = p.relative(way);
            if (!flat.contains(q) && q.distSqr(from) < 15 * 15 && stands(q) && level.noCollision(new AABB(q).expandTowards(0, 2, 0))) {
               flat.add(q);
               next.add(q);
            }
         }
      }
      check(name + ": the Weigher's ground: " + flat.size() + " level blocks, " + (e - w + 1) + " from west to east, " + (s - n + 1) + " from north to south", e - w + 1 >= 20 && flat.size() >= 200);
   }

   /** The length of the way he walks, looking for it again every three blocks as the foes do; -1 if he does not get there. */
   private static int hike(net.minecraft.world.entity.Mob one, Vec3 from, Vec3 to, double reach) {
      one.getAttribute(Attributes.FOLLOW_RANGE).setBaseValue(reach);
      one.setNoAi(true);
      one.moveTo(from.x, from.y, from.z, 0, 0);
      Map<BlockPos, Integer> been = new HashMap<>();
      for (int far = 0; far < 400;) {
         if (one.position().distanceToSqr(to) < 1.6) {
            return far;
         }
         if (been.merge(one.blockPosition(), 1, Integer::sum) > 2) {
            return -1;
         }
         one.setOnGround(true);
         one.getNavigation().stop();
         Path path = one.getNavigation().createPath(BlockPos.containing(to), 0);
         if (path == null || path.getNodeCount() < 2) {
            return -1;
         }
         int step = Math.min(3, path.getNodeCount() - 1);
         BlockPos end = path.getNodePos(step);
         far += step;
         one.moveTo(end.getX() + 0.5, end.getY(), end.getZ() + 0.5, 0, 0);
      }
      return -1;
   }

   private static BlockPos feet(Map<String, Spots.Spot> spots, String name) {
      return BlockPos.containing(spots.get(name).at());
   }

   private static String local(BlockPos middle, BlockPos p) {
      BlockPos l = p.subtract(middle);
      return "(" + l.getX() + ", " + l.getY() + ", " + l.getZ() + ")";
   }

   // ---------------------------------------------------------------- the game's path finding

   private static void walk(BlockPos middle, String what, int[][] way) {
      Zombie one = EntityType.ZOMBIE.create(level);
      one.getAttribute(Attributes.FOLLOW_RANGE).setBaseValue(64);
      one.setNoAi(true);
      String broken = "";
      for (int i = 0; i + 1 < way.length; i++) {
         BlockPos from = at(middle, way[i]), to = at(middle, way[i + 1]);
         one.moveTo(from.getX() + 0.5, from.getY(), from.getZ() + 0.5, 0, 0);
         one.setOnGround(true);
         Path path = one.getNavigation().createPath(to, 0);
         if (path == null || !path.canReach()) {
            broken += " " + local(middle, from) + " to " + local(middle, to) + (path == null || path.getEndNode() == null ? " none" : " ends at " + local(middle, path.getEndNode().asBlockPos()));
         }
      }
      one.discard();
      check(what + (broken.isEmpty() ? "" : ": broken" + broken), broken.isEmpty());
   }

   /** -1 as the height: whatever the ground is there. */
   private static BlockPos at(BlockPos middle, int[] way) {
      if (way[1] >= 0) {
         return middle.offset(way[0], way[1] + 1, way[2]);
      }
      BlockPos p = middle.offset(way[0], 60, way[2]);
      while (!stands(p)) {
         p = p.below();
      }
      return p;
   }

   // ---------------------------------------------------------------- block by block

   private static boolean open(BlockPos p) {
      BlockState state = level.getBlockState(p);
      return state.getCollisionShape(level, p).isEmpty() || state.is(BlockTags.CLIMBABLE) || state.is(Blocks.LANTERN);
   }

   private static double height(BlockPos p) {
      var shape = level.getBlockState(p).getCollisionShape(level, p);
      return shape.isEmpty() ? 0 : shape.max(Direction.Axis.Y);
   }

   private static boolean wet(BlockPos p) {
      return level.getFluidState(p).is(FluidTags.WATER) && level.getBlockState(p).getCollisionShape(level, p).isEmpty();
   }

   private static boolean climbs(BlockPos p) {
      return level.getBlockState(p).is(BlockTags.CLIMBABLE);
   }

   /** Feet in this cell: on something, or on a slab or stair of half a block in it. */
   private static boolean stands(BlockPos p) {
      double low = height(p);
      if (low > 0.5 && !level.getBlockState(p).is(BlockTags.STAIRS) || low > 1) {
         return false;
      }
      if (!open(p.above()) || low >= 0.5 && !open(p.above(2)) && height(p.above(2)) > 0) {
         return false;
      }
      return low > 0 || height(p.below()) > 0 && height(p.below()) <= 1.0 || climbs(p) || wet(p);
   }

   private static Set<BlockPos> reach(List<BlockPos> from, BlockPos middle, int fall) {
      return flood(from, middle, fall, new HashMap<>());
   }

   private static Set<BlockPos> flood(List<BlockPos> from, BlockPos middle, int fall, Map<BlockPos, List<BlockPos>> back) {
      Set<BlockPos> seen = new HashSet<>(from);
      ArrayDeque<BlockPos> next = new ArrayDeque<>(from);
      while (!next.isEmpty()) {
         BlockPos p = next.poll();
         for (BlockPos q : moves(p, fall)) {
            BlockPos l = q.subtract(middle);
            if (Math.abs(l.getX()) > R || Math.abs(l.getZ()) > R) {
               continue;
            }
            back.computeIfAbsent(q, k -> new java.util.ArrayList<>()).add(p);
            if (seen.add(q)) {
               next.add(q);
            }
         }
      }
      return seen;
   }

   private static List<BlockPos> moves(BlockPos p, int fall) {
      List<BlockPos> to = new java.util.ArrayList<>();
      boolean hangs = climbs(p) || wet(p);
      if (hangs) {
         for (BlockPos q : List.of(p.above(), p.below())) {
            if (stands(q) || climbs(q) && open(q) || wet(q)) {
               to.add(q);
            }
         }
         // out at the top of a ladder
         if (climbs(p) && open(p.above()) && open(p.above(2))) {
            for (Direction way : Direction.Plane.HORIZONTAL) {
               if (stands(p.above().relative(way))) {
                  to.add(p.above().relative(way));
               }
            }
         }
      }
      boolean high = height(p) >= 0.5;
      for (Direction way : Direction.Plane.HORIZONTAL) {
         BlockPos q = p.relative(way);
         if (stands(q) || wet(q)) {
            to.add(q);
            continue;
         }
         if (stands(q.above()) && open(p.above(2)) && height(q) <= (high ? 1.5 : 1.0)) {
            to.add(q.above()); // a step or a jump up
         }
         if (open(q) && open(q.above())) {
            for (int i = 1; i <= fall || i <= 99 && wet(q.below(i)); i++) {
               BlockPos d = q.below(i);
               if (stands(d) || wet(d)) {
                  to.add(d);
                  break;
               }
               if (!open(d)) {
                  break;
               }
            }
         }
      }
      return to;
   }
}
