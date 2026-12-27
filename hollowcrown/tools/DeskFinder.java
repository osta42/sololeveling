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
 * As ChestFinder, for the lecterns the Citadel's pieces lie on (docs/story/BUILDING.md, piece 3): the lecterns that stand in each
 * of their rooms already, then the free spots by a wall that the room sees best. Copied into the mod for a run (tools/find-desks.sh).
 */
@EventBusSubscriber(modid = HollowCrown.MODID)
public final class DeskFinder {
   private static boolean done = !Boolean.getBoolean("hollowcrown.finddesks");
   private static ServerLevel level;
   private static final Map<BlockPos, Integer> WALK = new HashMap<>();
   private static final Map<BlockPos, Boolean> FREE = new HashMap<>();

   record Spot(BlockPos pos, int walls, double seen, int way) {
   }

   private static void say(String s) {
      HollowCrown.LOG.info("[desk finder] {}", s);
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
            if (Math.abs(q.getX()) <= 100 && q.getZ() >= -62 && q.getZ() <= 126 && q.getY() >= Citadel.F - 2 && WALK.putIfAbsent(q, d) == null) {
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

   private static final String[] ROOMS = {"h01 -8 -17 8 -10 48", "h02 -60 14 -36 22 0", "h03 -53 69 -36 78 10", "h04 -8 106 8 122 10", "h05 36 14 60 22 0", "h06 36 34 60 42 0",
         "h07 -72 47 -55 56 10", "h08 -20 -45 20 -19 56", "h09 36 24 60 32 10", "h10 -48 -38 -30 -14 0", "h11 -48 -38 -30 -14 20", "h12 30 -36 48 -14 0", "h13 -60 24 -36 32 30",
         "h14 -25 -25 25 25 32", "h14b -25 -25 25 25 40", "h15 28 -9 40 9 0", "h16 -25 100 -11 108 0", "h17 58 92 82 116 0", "h18 -60 34 -36 42 20", "h19 -8 -8 8 8 56", "h20 -48 -38 -30 -14 40",
         "h21 -62 83 -36 92 10", "h22 -60 14 -36 32 20", "h23 -10 -10 10 10 120", "h24 -53 47 -36 56 20", "h25 -60 34 -36 42 30", "h26 36 34 60 42 30"};

   @SubscribeEvent
   public static void onTick(ServerTickEvent.Post event) {
      if (done) {
         return;
      }
      done = true;
      try {
         level = event.getServer().overworld();
         for (int cx = -7; cx <= 6; cx++) {
            for (int cz = -4; cz <= 8; cz++) {
               level.getChunk(cx, cz);
            }
         }
         BlockPos start = null;
         for (int z = 60; z < 96 && start == null; z++) {
            for (int y = Citadel.F - 1; y < Citadel.F + 4 && start == null; y++) {
               start = stand(new BlockPos(0, y, z)) ? new BlockPos(0, y, z) : null;
            }
         }
         walk(start);
         List<BlockPos> chests = new ArrayList<>();
         List<String> all = new ArrayList<>(List.of(CitadelCheck.CHESTS));
         all.addAll(List.of(CitadelLoot.PLACED));
         int near = 0;
         for (String s : all) {
            String[] n = s.split(" ");
            BlockPos c = new BlockPos(Integer.parseInt(n[1]), Integer.parseInt(n[2]), Integer.parseInt(n[3]));
            chests.add(c);
            boolean met = BlockPos.betweenClosedStream(c.offset(-2, -2, -2), c.offset(2, 1, 2)).anyMatch(WALK::containsKey);
            near += met ? 1 : 0;
            if (!met) {
               say("not reached on foot: " + s + " " + level.getBlockState(c));
            }
         }
         say("walked " + WALK.size() + " cells from " + start.toShortString() + "; " + near + " of " + chests.size() + " chests within reach");
         List<Spot> spots = new ArrayList<>();
         for (BlockPos p : List.copyOf(WALK.keySet())) {
            Spot s = spot(p, chests);
            if (s != null) {
               spots.add(s);
            }
         }
         say(spots.size() + " spots");
         for (String room : ROOMS) {
            String[] n = room.split(" ");
            int y = Citadel.F + 1 + Integer.parseInt(n[5]);
            List<Spot> in = new ArrayList<>(spots.stream().filter(s -> s.pos.getY() >= y && s.pos.getY() <= y + 1 && s.pos.getX() >= Integer.parseInt(n[1]) && s.pos.getX() <= Integer.parseInt(n[3])
                  && s.pos.getZ() >= Integer.parseInt(n[2]) && s.pos.getZ() <= Integer.parseInt(n[4])).toList());
            StringBuilder desks = new StringBuilder();
            for (BlockPos p : BlockPos.betweenClosed(Integer.parseInt(n[1]), y - 1, Integer.parseInt(n[2]), Integer.parseInt(n[3]), y + 5, Integer.parseInt(n[4]))) {
               BlockState state = level.getBlockState(p);
               if (state.is(net.minecraft.world.level.block.Blocks.LECTERN)) {
                  Direction face = state.getValue(net.minecraft.world.level.block.LecternBlock.FACING);
                  boolean met = BlockPos.betweenClosedStream(p.offset(-2, -2, -2), p.offset(2, 1, 2)).anyMatch(WALK::containsKey);
                  desks.append(" | ").append(p.toShortString()).append(' ').append(face).append(met ? "" : " NOT REACHED").append(WALK.containsKey(p.relative(face)) ? " front free" : " front shut");
               }
            }
            say("ROOM " + n[0] + " desks:" + desks);
            say("ROOM " + n[0] + " " + in.size() + ":" + best(in, 6, 9));
         }
      } catch (Throwable t) {
         HollowCrown.LOG.error("[desk finder] crashed", t);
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
            out.append(String.format(" | %d %d %d %s seen%.2f way%d", s.pos.getX(), s.pos.getY(), s.pos.getZ(), walls, s.seen, s.way));
         }
      }
      return out.toString();
   }
}
