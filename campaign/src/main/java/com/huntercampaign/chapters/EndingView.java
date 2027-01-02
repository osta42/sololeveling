package com.huntercampaign.chapters;

import com.huntercampaign.Campaign;
import com.huntercampaign.Company;
import com.huntercampaign.Story;
import com.huntercampaign.Talk;
import com.huntercampaign.places.Spots;
import com.huntercampaign.scenes.Stage;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** For the pictures of chapters 6 to 8 at their real places (client/EndingShots): plays a scene there, and looks whether spots and people stand well. */
public final class EndingView {
   private static final Set<String> MAPPED = Set.of();

   private EndingView() {
   }

   /** Floors and bosses count as won as far as these names say, so that nothing but the scene is there. */
   public static void begin(ServerPlayer hunter, Map<String, String> words) {
      EndingWatch.pretend = new HashSet<>(Set.of("mist"));
      words.forEach(Story.of(hunter)::set);
      com.sololeveling.Sys.data(hunter).level = 50; // the mist lifts at 85, and would not be in its own picture
      com.sololeveling.Sys.data(hunter).num("mistward", 0);
      EndingBridge.call("com.hollowcrown.FogWall", "lift", null, new Class<?>[] {ServerPlayer.class, boolean.class}, hunter, false);
      EndingSpots.all(hunter.serverLevel());
      EndingWords.read(hunter);
      Set<java.util.UUID> tested = EndingBridge.tested();
      if (tested != null) {
         tested.add(hunter.getUUID());
      }
      Company.join(hunter);
   }

   public static void won(List<String> what) {
      EndingWatch.pretend.addAll(what);
   }

   public static List<String> spots() {
      return EndingSpots.names();
   }

   /** The ground about a spot is there, and some way further. */
   public static boolean there(ServerPlayer hunter, String spot) {
      Spots.Spot at = Spots.get(hunter.serverLevel(), spot);
      if (at == null) {
         return true;
      }
      for (int x = -64; x <= 64; x += 32) {
         for (int z = -64; z <= 64; z += 32) {
            if (!hunter.serverLevel().isLoaded(BlockPos.containing(at.at().add(x, 0.0, z)))) {
               return false;
            }
         }
      }
      return true;
   }

   /** Puts the hunter by a spot, which is then set exactly as soon as the land is there. */
   public static boolean go(ServerPlayer hunter, String spot, double ahead, double side, double up) {
      Spots.Spot at = Spots.get(hunter.serverLevel(), spot);
      if (at == null) {
         return false;
      }
      Vec3 to = at.at().add(Vec3.directionFromRotation(0.0F, at.yaw()).scale(ahead)).add(Vec3.directionFromRotation(0.0F, at.yaw() + 90.0F).scale(side)).add(0.0, up, 0.0);
      if (up >= 100.0) { // so far above the ground of that very place
         to = new Vec3(to.x, hunter.serverLevel().getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (int)Math.floor(to.x), (int)Math.floor(to.z)) + up - 100.0, to.z);
      }
      if (!spot.equals("ash.wall")) {
         com.sololeveling.Sys.data(hunter).level = 99;
      }
      hunter.stopRiding();
      hunter.teleportTo(to.x, to.y, to.z);
      EndingSpots.near(hunter);
      return true;
   }

   public static void play(ServerPlayer hunter, String step, String mark) {
      Talk.close(hunter);
      EndingBridge.call(Stage.class.getName(), "jump", null, new Class<?>[] {ServerPlayer.class, String.class, String.class}, hunter, step, mark);
   }

   public static Vec3 look(ServerPlayer hunter, String spot, double ahead, double side) {
      Spots.Spot at = Spots.get(hunter.serverLevel(), spot);
      return at == null ? null : at.at().add(Vec3.directionFromRotation(0.0F, at.yaw()).scale(ahead)).add(Vec3.directionFromRotation(0.0F, at.yaw() + 90.0F).scale(side));
   }

   /** The wins as the two mods write them down themselves, and whether each is noticed: nothing is pretended here. For a world of the pictures only. */
   public static void listens(ServerPlayer hunter) {
      Set<String> before = EndingWatch.pretend;
      EndingWatch.pretend = null;
      ServerLevel level = hunter.serverLevel();
      Object clears = EndingBridge.call("com.hollowcrown.Clears", "of", null, new Class<?>[] {ServerLevel.class}, level);
      for (int i = 0; i < 6; i++) {
         boolean was = EndingWatch.won(hunter, "boss." + i);
         try {
            var bits = clears.getClass().getDeclaredField("bits");
            bits.setAccessible(true);
            bits.setInt(clears, bits.getInt(clears) | 1 << i);
         } catch (ReflectiveOperationException e) {
            Campaign.LOG.warn("[ending land] no bits", e);
         }
         said("boss " + i, was, EndingWatch.won(hunter, "boss." + i));
      }
      boolean was = EndingWatch.won(hunter, "vael");
      try {
         Class<?> area = Class.forName("com.hollowcrown.Places$Area");
         EndingBridge.call("com.hollowcrown.Explored", "add", null, new Class<?>[] {ServerPlayer.class, area, String.class, String.class}, hunter, EndingBridge.field("com.hollowcrown.Places$Area", "ASH", null), "beaten", "vael");
      } catch (ReflectiveOperationException e) {
         Campaign.LOG.warn("[ending land] no area", e);
      }
      said("vael", was, EndingWatch.won(hunter, "vael"));
      var data = com.sololeveling.Sys.data(hunter);
      for (int floor : EndingWatch.ROAD) {
         was = EndingWatch.won(hunter, "floor." + floor);
         EndingWatch.open(hunter, floor);
         boolean open = com.sololeveling.Floors.cleared(level.getServer()) >= floor - 1;
         data.time("descent.mine", data.time("descent.mine") | 1L << floor - 1);
         said("floor " + floor + (open ? ", open" : ", SHUT"), was || !open, EndingWatch.won(hunter, "floor." + floor));
      }
      EndingWatch.pretend = before;
   }

   private static void said(String what, boolean before, boolean after) {
      Campaign.LOG.info("[ending land] {} a win of {} is noticed", after ? "ok  " : "FAIL", what + (before ? " (from an earlier run)" : ""));
   }

   private static boolean way(Mob one, Vec3 to) {
      var path = one.getNavigation().createPath(BlockPos.containing(to), 1);
      return path != null && path.canReach();
   }

   /** Said in the log: where the plan had a spot and where it lies, and whether everybody about it stands on ground and in no wall. */
   public static void judge(ServerPlayer hunter, String spot) {
      ServerLevel level = hunter.serverLevel();
      Spots.Spot at = Spots.get(level, spot);
      BlockPos p = BlockPos.containing(at.at());
      boolean good = EndingSpots.free(level, at.at(), 0) != null;
      Campaign.LOG.info("[ending land] step {}", com.huntercampaign.Steps.now(hunter));
      Campaign.LOG.info("[ending land] {} {} at {} on {}, in {}, roof {}", good ? "ok  " : "FAIL", spot, p.toShortString(), level.getBlockState(p.below()).getBlock().getName().getString(), level.getBlockState(p).getBlock().getName().getString(),
         level.canSeeSky(p.above()) ? "none" : "yes");
      for (BlockPos q : BlockPos.withinManhattan(p, 24, 8, 24)) {
         if (level.getBlockState(q).is(net.minecraft.tags.BlockTags.CAMPFIRES)) {
            Campaign.LOG.info("[ending land] fire {} from {}: {}", level.getBlockState(q).getValue(net.minecraft.world.level.block.CampfireBlock.LIT) ? "lit" : "out", spot, q.subtract(p).toShortString());
            break;
         }
      }
      if (MAPPED.contains(spot)) {
         for (int z = -14; z <= 14; z++) {
            StringBuilder row = new StringBuilder();
            for (int x = -18; x <= 18; x++) {
               int h = level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, p.getX() + x, p.getZ() + z) - p.getY();
               row.append(x == 0 && z == 0 ? " @@" : String.format("%3d", Math.max(-9, Math.min(99, h))));
            }
            Campaign.LOG.info("[ending land] map {} {}", String.format("%3d", z), row);
         }
      }
      for (Mob one : level.getEntitiesOfClass(Mob.class, new AABB(p).inflate(20.0, 8.0, 20.0))) {
         AABB box = one.getBoundingBox();
         boolean in = !level.noCollision(one, box.deflate(0.05)), hangs = level.noCollision(one, box.move(0.0, -0.6, 0.0));
         boolean sees = EndingSpots.sees(level, at.at(), one.position()) || way(one, at.at());
         Campaign.LOG.info("[ending land] {} {} by {} at {}{}{}{}", in || hangs || !sees ? "FAIL" : "ok  ", one.getName().getString(), spot, one.blockPosition().toShortString(), in ? " in a wall" : "", hangs ? " in the air" : "", (sees ? "" : ", hidden from the spot") + (one instanceof com.huntercampaign.people.Folk folk ? " [" + folk.stance() + (folk.told() ? " as told" : "") + ", " + folk.place() + "]" : ""));
      }
   }

}
