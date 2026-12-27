package com.hollowcrown;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * As DeskFinder, for pieces at the camps and in the ash: walks each place from its edge and names free spots by a wall, best seen first,
 * by height, with their offset from the place's middle; "roof" where no sky is seen. Copied into the mod for a run (tools/find-desks.sh sites).
 */
@EventBusSubscriber(modid = HollowCrown.MODID)
public final class SiteFinder {
   private static boolean done = !Boolean.getBoolean("hollowcrown.findsites");
   private static ServerLevel level;
   private static final Map<BlockPos, Integer> WALK = new HashMap<>();
   private static final Map<BlockPos, Boolean> FREE = new HashMap<>();

   record Spot(BlockPos pos, int walls, double seen, int way) {
   }

   private static void say(String s) {
      HollowCrown.LOG.info("[site finder] {}", s);
   }

   private static boolean free(BlockPos p) {
      return FREE.computeIfAbsent(p, q -> {
         BlockState s = level.getBlockState(q);
         if (s.is(BlockTags.DOORS) || s.is(BlockTags.FENCE_GATES)) {
            return !s.is(net.minecraft.world.level.block.Blocks.IRON_DOOR);
         }
         var shape = s.getCollisionShape(level, q, CollisionContext.empty());
         return shape.isEmpty() || shape.max(Direction.Axis.Y) <= 0.5;
      });
   }

   private static boolean stand(BlockPos p) {
      if (!free(p) || !free(p.above()) || !level.getFluidState(p.above()).isEmpty()) {
         return false;
      }
      if (level.getBlockState(p).is(BlockTags.CLIMBABLE)) {
         return true;
      }
      var under = level.getBlockState(p.below()).getCollisionShape(level, p.below(), CollisionContext.empty());
      return !under.isEmpty() && under.max(Direction.Axis.Y) >= 0.5 && under.max(Direction.Axis.Y) <= 1.0 || !level.getBlockState(p).getCollisionShape(level, p, CollisionContext.empty()).isEmpty();
   }

   private static void walk(BlockPos start) {
      ArrayDeque<BlockPos> next = new ArrayDeque<>(List.of(start));
      WALK.put(start, 0);
      while (!next.isEmpty()) {
         BlockPos p = next.poll();
         int d = WALK.get(p) + 1;
         List<BlockPos> to = new ArrayList<>();
         for (Direction dir : Direction.Plane.HORIZONTAL) {
            BlockPos q = p.relative(dir);
            if (stand(q)) {
               to.add(q);
            } else if (free(p.above(2)) && stand(q.above())) {
               to.add(q.above());
            } else if (free(q) && free(q.above())) {
               for (int n = 1; n <= 3; n++) {
                  if (stand(q.below(n))) {
                     to.add(q.below(n));
                     break;
                  }
                  if (!free(q.below(n))) {
                     break;
                  }
               }
            }
         }
         for (BlockPos q : List.of(p.above(), p.below())) {
            if ((level.getBlockState(q).is(BlockTags.CLIMBABLE) || level.getBlockState(p).is(BlockTags.CLIMBABLE)) && stand(q)) {
               to.add(q);
            }
         }
         for (BlockPos q : to) {
            if (Math.abs(q.getX() - midX) <= reach + 4 && Math.abs(q.getZ() - midZ) <= reach + 4 && WALK.putIfAbsent(q, d) == null) {
               next.add(q);
            }
         }
      }
   }

   /** A chest here leaves every way open: the free cells round it still join each other without it. */
   private static boolean outOfTheWay(BlockPos p) {
      List<BlockPos> open = new ArrayList<>();
      for (Direction dir : Direction.Plane.HORIZONTAL) {
         BlockPos q = p.relative(dir);
         if (level.getBlockState(q).is(BlockTags.DOORS)) {
            return false;
         }
         if (WALK.containsKey(q)) {
            open.add(q);
         } else if (WALK.containsKey(q.above()) || WALK.containsKey(q.below())) {
            return false; // a step or a drop: leave stairs alone
         }
      }
      if (open.isEmpty()) {
         return false;
      }
      Set<BlockPos> met = new HashSet<>(Set.of(open.getFirst()));
      ArrayDeque<BlockPos> next = new ArrayDeque<>(met);
      while (!next.isEmpty()) {
         BlockPos q = next.poll();
         for (Direction dir : Direction.Plane.HORIZONTAL) {
            BlockPos r = q.relative(dir);
            if (!r.equals(p) && Math.abs(r.getX() - p.getX()) <= 2 && Math.abs(r.getZ() - p.getZ()) <= 2 && WALK.containsKey(r) && met.add(r)) {
               next.add(r);
            }
         }
      }
      return met.containsAll(open);
   }

   private static Spot spot(BlockPos p, List<BlockPos> chests) {
      if (!level.getBlockState(p).isAir() || !level.getBlockState(p.above()).isAir() || !level.getBlockState(p.below()).isFaceSturdy(level, p.below(), Direction.UP)) {
         return null;
      }
      int walls = 0;
      for (Direction dir : Direction.Plane.HORIZONTAL) {
         walls += level.getBlockState(p.relative(dir)).isCollisionShapeFullBlock(level, p.relative(dir)) ? 1 : 0;
      }
      if (walls == 0 || chests.stream().anyMatch(c -> Math.abs(c.getY() - p.getY()) <= 4 && c.distSqr(p) < 49)) {
         return null;
      }
      for (CitadelHostiles.Section s : CitadelHostiles.SECTIONS) {
         int[] o = s.open();
         if (s.up() + Citadel.F + 1 == p.getY() && p.getX() >= o[0] + 1 && p.getX() <= o[2] - 1 && p.getZ() >= o[1] + 1 && p.getZ() <= o[3] - 1) {
            return null;
         }
      }
      if (!outOfTheWay(p)) {
         return null;
      }
      int all = 0, sees = 0;
      Vec3 mark = Vec3.atCenterOf(p);
      for (int x = -14; x <= 14; x += 2) {
         for (int z = -14; z <= 14; z += 2) {
            for (int y = -1; y <= 1; y++) {
               BlockPos q = p.offset(x, y, z);
               if (x * x + z * z >= 6 && WALK.containsKey(q)) {
                  Vec3 eye = Vec3.atBottomCenterOf(q).add(0, 1.6, 0);
                  all++;
                  var hit = level.clip(new ClipContext(eye, mark, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, CollisionContext.empty()));
                  sees += hit.getType() == HitResult.Type.MISS ? 1 : 0;
               }
            }
         }
      }
      return new Spot(p, walls, all == 0 ? 0 : sees / (double) all, WALK.get(p));
   }

   private static final String[] PLACES = {"frost-edge 24", "pass-foot 24", "ember-foot 24", "verdant-foot 24", "ash-shrine 18", "old-crossroads 20", "broken-arch 46", "sunken-tower 40", "petrified-giants 52", "west-watchtower 16", "channel-bridge 34", "mining-works 26", "singing-stones 24", "wanderers-ring 34", "drowned-stair 24", "buried-arch 24"};
   private static int midX, midZ, reach;

   @SubscribeEvent
   public static void onTick(ServerTickEvent.Post event) {
      if (done) {
         return;
      }
      done = true;
      level = event.getServer().overworld();
      for (String place : PLACES) {
         try {
            String[] n = place.split(" ");
            reach = Integer.parseInt(n[1]);
            var camp = Camps.ALL.stream().filter(c -> c.name().equals(n[0])).findFirst().orElse(null);
            midX = camp != null ? camp.x() : Waste.site(n[0]).x();
            midZ = camp != null ? camp.z() : Waste.site(n[0]).z();
            for (int cx = (midX - reach - 8) >> 4; cx <= (midX + reach + 8) >> 4; cx++) {
               for (int cz = (midZ - reach - 8) >> 4; cz <= (midZ + reach + 8) >> 4; cz++) {
                  level.getChunk(cx, cz);
               }
            }
            WALK.clear();
            FREE.clear();
            for (int turn = 0; turn < 16; turn++) {
               int x = midX + (int) (Math.cos(turn * Math.PI / 8) * reach), z = midZ + (int) (Math.sin(turn * Math.PI / 8) * reach);
               BlockPos start = level.getHeightmapPos(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, new BlockPos(x, 0, z));
               if (stand(start) && !WALK.containsKey(start)) {
                  walk(start);
               }
            }
            List<Spot> spots = new ArrayList<>();
            for (BlockPos p : List.copyOf(WALK.keySet())) {
               if (Math.hypot(p.getX() - midX, p.getZ() - midZ) <= reach) {
                  Spot s = spot(p, List.of());
                  if (s != null) {
                     spots.add(s);
                  }
               }
            }
            var deep = WALK.keySet().stream().mapToInt(BlockPos::getY).summaryStatistics();
            say("PLACE " + n[0] + " at " + midX + " " + midZ + ", walked " + WALK.size() + ", y " + deep.getMin() + " to " + deep.getMax() + ", " + spots.size() + " spots");
            say("  open:" + best(new ArrayList<>(spots.stream().filter(s -> level.canSeeSky(s.pos)).toList()), 10, 25));
            say("  roof:" + best(new ArrayList<>(spots.stream().filter(s -> !level.canSeeSky(s.pos)).toList()), 14, 16));
            if (n.length > 4) {   // the thing it belongs to: what is free beside that
               BlockPos by = new BlockPos(midX + Integer.parseInt(n[2]), Integer.parseInt(n[3]), midZ + Integer.parseInt(n[4]));
               say("  beside " + n[2] + " " + n[3] + " " + n[4] + ":" + best(new ArrayList<>(spots.stream().filter(s -> s.pos.distSqr(by) <= 81).toList()), 14, 2));
               StringBuilder walked = new StringBuilder();
               WALK.keySet().stream().filter(w -> w.distSqr(by) <= 30).sorted(Comparator.comparingDouble(w -> w.distSqr(by))).limit(12)
                  .forEach(w -> walked.append(" | ").append(w.getX() - midX).append(' ').append(w.getY()).append(' ').append(w.getZ() - midZ));
               say("  walked there:" + walked);
            }
            StringBuilder things = new StringBuilder();
            for (BlockPos p : BlockPos.betweenClosed(midX - reach, deep.getMin(), midZ - reach, midX + reach, deep.getMax() + 2, midZ + reach)) {
               BlockState state = level.getBlockState(p);
               if (state.is(net.minecraft.world.level.block.Blocks.LECTERN) || state.is(net.minecraft.world.level.block.Blocks.CHEST) || state.is(net.minecraft.world.level.block.Blocks.BARREL) || state.is(BlockTags.CAMPFIRES) || state.is(BlockTags.BEDS) || state.is(net.minecraft.world.level.block.Blocks.BELL)) {
                  things.append(" | ").append(p.getX() - midX).append(' ').append(p.getY()).append(' ').append(p.getZ() - midZ).append(' ').append(state.getBlock().getDescriptionId().replace("block.minecraft.", ""));
               }
            }
            say("  things:" + things);
         } catch (Throwable t) {
            HollowCrown.LOG.error("[site finder] crashed", t);
         }
      }
      say("done");
   }

   private static String best(List<Spot> spots, int many, int apart) {
      spots.sort(Comparator.comparingDouble((Spot s) -> -s.seen).thenComparing(s -> s.pos));
      List<Spot> took = new ArrayList<>();
      StringBuilder out = new StringBuilder();
      for (Spot s : spots) {
         if (took.size() < many && took.stream().allMatch(t -> t.pos.distSqr(s.pos) >= apart)) {
            took.add(s);
            StringBuilder walls = new StringBuilder();
            for (Direction dir : Direction.Plane.HORIZONTAL) {
               walls.append(level.getBlockState(s.pos.relative(dir)).isCollisionShapeFullBlock(level, s.pos.relative(dir)) ? dir.getName().charAt(0) : "");
               walls.append(level.getBlockState(s.pos.relative(dir).above()).isFaceSturdy(level, s.pos.relative(dir).above(), dir.getOpposite()) ? Character.toUpperCase(dir.getName().charAt(0)) : "");
            }
            out.append(String.format(" | %d %d %d %s seen%.2f way%d", s.pos.getX() - midX, s.pos.getY(), s.pos.getZ() - midZ, walls, s.seen, s.way));
         }
      }
      return out.toString();
   }
}
