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
 * Walks the real Citadel on foot from the courtyard and names the free spots where a chest could stand: on firm ground,
 * at a wall, in nobody's way, and how much of the room can see it. Copied into the mod for a run (tools/find-chests.sh).
 */
@EventBusSubscriber(modid = HollowCrown.MODID)
public final class ChestFinder {
   private static boolean done = !Boolean.getBoolean("hollowcrown.findchests");
   private static ServerLevel level;
   private static final Map<BlockPos, Integer> WALK = new HashMap<>();
   private static final Map<BlockPos, Boolean> FREE = new HashMap<>();

   record Spot(BlockPos pos, int walls, double seen, int way) {
   }

   private static void say(String s) {
      HollowCrown.LOG.info("[chest finder] {}", s);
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

   private static final String[] ROOMS = {"recovery -20 19 20 25 48", "assistant 10 1 24 8 48", "visiting -24 -8 -10 -1 48", "administrator -24 1 -10 8 48", "queen -8 -17 8 -10 56",
         "attendants -20 19 20 25 56", "official 10 -8 24 -1 56", "gaming 10 1 24 8 56", "noble -24 -8 -10 -1 56", "library_low -25 -25 25 25 24", "library_mid -25 -25 25 25 32", "library_top -25 -25 25 25 40",
         "hall -25 -25 25 25 0", "chapel -25 -25 25 25 64", "throne -17 -17 17 17 96", "ringers -10 -10 10 10 128", "chapelapse -11 -45 11 -23 64",
         "infirmary -60 14 -36 22 0", "triage -60 24 -36 32 0", "treatment -60 14 -36 22 10", "examination -53 47 -36 56 0", "consulting -72 58 -55 67 0", "midwife -72 69 -55 78 0",
         "painter -72 47 -55 56 10", "scholar -72 58 -55 67 10", "vigil -53 47 -36 56 20", "bound -53 69 -36 78 20",
         "waiting 36 24 60 32 0", "stillhouse 36 14 60 22 10", "ingredients 36 47 53 56 0", "equipment 36 58 53 67 0", "loading 55 58 72 67 0", "brokenstore 55 69 72 76 0", "minerals 36 58 53 67 10",
         "enchantment 55 58 72 67 10", "optics 55 69 72 76 10", "circle 55 58 72 67 20",
         "gatepassage -8 106 8 122 0", "entrybay -10 98 10 110 0", "toll 11 100 25 108 0", "watchwalk -10 98 10 110 10", "petitions -48 -38 -30 -14 0", "personnel -48 -38 -30 -14 10",
         "registry 30 -36 48 -14 0", "offices 30 -36 48 -14 10", "balance 28 -9 40 9 0", "shrine -40 -9 -28 9 0", "globe -40 -9 -28 9 24", "readingbay 28 -9 40 9 24", "solar -40 -9 -28 9 48",
         "bathhouse 28 -9 40 9 48", "parlour -40 -9 -28 9 56", "vestry 28 -9 40 9 64"};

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
         String file = System.getProperty("hollowcrown.newchests", "");
         if (!file.isEmpty()) {
            List<BlockPos> mine = new ArrayList<>();
            for (String line : java.nio.file.Files.readAllLines(java.nio.file.Path.of(file))) {
               String[] n = line.split(" ", 5);
               BlockPos p = new BlockPos(Integer.parseInt(n[1]), Integer.parseInt(n[2]), Integer.parseInt(n[3]));
               Direction face = null;
               for (Direction dir : Direction.Plane.HORIZONTAL) {
                  boolean open = WALK.containsKey(p.relative(dir)), wall = level.getBlockState(p.relative(dir.getOpposite())).isCollisionShapeFullBlock(level, p.relative(dir.getOpposite()));
                  face = open && (wall || face == null) ? dir : face;
               }
               boolean good = spots.stream().anyMatch(s -> s.pos.equals(p)) && mine.stream().allMatch(m -> m.distSqr(p) > 36);
               mine.add(p);
               say((good ? "NEW " : "BAD ") + n[0] + " " + n[1] + " " + n[2] + " " + n[3] + " " + face + " " + n[4]);
            }
         }
         for (String room : ROOMS) {
            String[] n = room.split(" ");
            int y = Citadel.F + 1 + Integer.parseInt(n[5]);
            List<Spot> in = new ArrayList<>(spots.stream().filter(s -> s.pos.getY() >= y && s.pos.getY() <= y + 1 && s.pos.getX() >= Integer.parseInt(n[1]) && s.pos.getX() <= Integer.parseInt(n[3])
                  && s.pos.getZ() >= Integer.parseInt(n[2]) && s.pos.getZ() <= Integer.parseInt(n[4])).toList());
            say("ROOM " + n[0] + " " + in.size() + ":" + best(in, 5, 16));
         }
         say("HIDDEN:" + best(new ArrayList<>(spots.stream().filter(s -> s.walls >= 2).toList()), 110, 100));
      } catch (Throwable t) {
         HollowCrown.LOG.error("[chest finder] crashed", t);
      }
      say("done");
   }

   private static String best(List<Spot> spots, int many, int apart) {
      spots.sort(Comparator.comparingDouble((Spot s) -> s.seen - 0.05 * s.walls).thenComparing(s -> s.pos));
      List<Spot> took = new ArrayList<>();
      StringBuilder out = new StringBuilder();
      for (Spot s : spots) {
         if (took.size() < many && took.stream().allMatch(t -> t.pos.distSqr(s.pos) >= apart)) {
            took.add(s);
            out.append(String.format(" | %d %d %d w%d seen%.2f way%d", s.pos.getX(), s.pos.getY(), s.pos.getZ(), s.walls, s.seen, s.way));
         }
      }
      return out.toString();
   }
}
