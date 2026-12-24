package com.hollowcrown;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Where each garrison monster rises in every camp (Solo Leveling's Camps.spot and Camps.stand; "old" for the rule before
 * 2.36.1), and whether its eyes would be inside a full block there, without starting the game. For a camp that names its
 * guards' places (CampBuild.spots) also which of them will not take which monster: that one goes to the rings instead.
 * Knows the camp's own blocks and the land under them, not loose ash, plants or finds. Started by hollowcrown/tools/stand-check.sh.
 */
public final class StandCheck {
   public static void main(String[] a) {
      java.io.PrintStream out = System.out;
      net.neoforged.fml.loading.LoadingModList.of(List.of(), List.of(), List.of(), List.of(), Map.of());
      net.minecraft.SharedConstants.tryDetectVersion();
      net.minecraft.server.Bootstrap.bootStrap();
      // eye height, width and height: what stands in the garrisons, small to large
      Map<String, double[]> sizes = new LinkedHashMap<>();
      for (EntityType<?> type : List.of(EntityType.PHANTOM, EntityType.SPIDER, EntityType.ZOMBIE, EntityType.WITHER_SKELETON, EntityType.ZOGLIN, EntityType.RAVAGER, EntityType.IRON_GOLEM, EntityType.ENDERMAN)) {
         sizes.put(type.toShortString(), new double[] {type.getDimensions().eyeHeight(), type.getWidth(), type.getHeight()});
      }
      boolean old = a.length > 0 && a[0].equals("old");
      int named = 0, refused = 0, small = 0;
      int all = 0, bodies = 0, touching = 0, high = 0;
      double farthest = 0;
      for (Camps.Camp c : Camps.ALL) {
         Map<Long, BlockState> blocks = CampBuild.plan(c).blocks();
         LAND.clear();
         // Solo Leveling's Camps.garrison, the elite not counted
         int count = switch (c.size()) {
            case EDGE -> 8;
            case FOOT -> 12;
            case LARGE -> 18;
            case GATE -> 20;
         };
         double[][] spots = old ? null : CampBuild.spots(Camps.ALL.indexOf(c));
         places = spots == null ? new double[0][] : spots;
         named += places.length > 0 ? 1 : 0;
         if (places.length > 0 && places.length != count + 1) {
            out.printf("%s names %d places for %d%n", c.name(), places.length, count + 1);
         }
         for (int i = 0; i < places.length; i++) {
            StringBuilder no = new StringBuilder();
            for (Map.Entry<String, double[]> size : sizes.entrySet()) {
               double[] at = surface(c, blocks, places[i][0], places[i][1]);
               boolean raised = at[1] > c.y() + 2;
               if (raised || !clear(blocks, at, size.getValue())) {
                  no.append(' ').append(size.getKey()).append(raised ? String.format(" (%.0f up)", at[1] - c.y() - 1) : "");
                  refused++;
                  small += size.getKey().equals("zombie") ? 1 : 0;
               }
            }
            if (!no.isEmpty()) {
               out.printf("%s place %d at %+.0f %+.0f does not take:%s%n", c.name(), i, places[i][0] - c.x() - 0.5, places[i][1] - c.z() - 0.5, no);
            }
            for (int j = 0; j < i; j++) {
               if (Math.hypot(places[i][0] - places[j][0], places[i][1] - places[j][1]) < 1) {
                  out.printf("%s places %d and %d are the same%n", c.name(), j, i);
               }
            }
         }
         for (int i = 0; i <= count; i++) {
            StringBuilder in = new StringBuilder();
            for (Map.Entry<String, double[]> size : sizes.entrySet()) {
               double[] body = size.getValue(), at = stand(c, blocks, i, body, old);
               BlockState wall = eyes(blocks, at, body);
               if (wall != null) {
                  in.append(String.format(" %s at %+.1f %+.1f in %s;", size.getKey(), at[0] - c.x() - 0.5, at[2] - c.z() - 0.5, BuiltInRegistries.BLOCK.getKey(wall.getBlock()).getPath()));
               }
               touching += clear(blocks, at, body) ? 0 : 1;
               high += at[1] > c.y() + 2 ? 1 : 0;
               farthest = Math.max(farthest, Math.hypot(at[0] - c.x() - 0.5, at[2] - c.z() - 0.5));
               bodies++;
            }
            if (!in.isEmpty()) {
               all++;
               out.printf("%s monster %d:%s%n", c.name(), i, in);
            }
         }
      }
      out.printf("%d bodies placed, %d touch a block, %d stand higher than open ground, farthest %.1f from the waygate, longest search %d spots%n", bodies, touching, high, farthest, longest);
      out.println(all + " places");
      out.printf("%d camps name their guards' places; %d times a body does not fit its place, %d of them a zombie%n", named, refused, small);
   }

   /** The camp's own places for its guards, the elite's first. */
   private static double[][] places = new double[0][];
   /** The land's top block in each column of the camp looked at. */
   private static final Map<Long, Integer> LAND = new HashMap<>();

   /** What is at this place: the camp's own block, or the land. */
   private static BlockState block(Map<Long, BlockState> blocks, int x, int y, int z) {
      BlockState s = blocks.get(BlockPos.asLong(x, y, z));
      return s != null ? s : y <= LAND.computeIfAbsent((long) x << 32 | z & 0xFFFFFFFFL, k -> Terrain.height(x, z)) ? Blocks.STONE.defaultBlockState() : null;
   }

   /** The first free height over the topmost block here. */
   private static double[] surface(Camps.Camp c, Map<Long, BlockState> blocks, double x, double z) {
      int y = c.y() + 40;
      while (y > c.y() - 24 && !stops(block(blocks, (int) Math.floor(x), y - 1, (int) Math.floor(z)))) {
         y--;
      }
      return new double[] {x, y, z};
   }

   private static int longest;

   private static double[] stand(Camps.Camp c, Map<Long, BlockState> blocks, int i, double[] body, boolean old) {
      double[] plain = null;
      int own = i < places.length ? 1 : 0;
      for (int k = 0; k < 64 + own; k++) {
         int n = i + (k - own) * 7;
         double angle = n * 2.39996, r = n == 0 ? 3.0 : 6.0 + n % 4 * 2.0;
         double[] at = k < own ? surface(c, blocks, places[i][0], places[i][1]) : surface(c, blocks, c.x() + 0.5 + Math.cos(angle) * r, c.z() + 0.5 + Math.sin(angle) * r);
         boolean open = at[1] <= c.y() + 2;
         if (plain == null && (open || k == 7)) {
            plain = at;
            if (old) {
               return plain;
            }
         }
         longest = Math.max(longest, k + 1);
         if (open && clear(blocks, at, body)) {
            return at;
         }
      }
      return plain;
   }

   /** The full block this body's eyes would be in, or null. */
   private static BlockState eyes(Map<Long, BlockState> blocks, double[] at, double[] body) {
      double half = body[1] * 0.4;
      int ey = (int) Math.floor(at[1] + body[0]);
      for (int bx = (int) Math.floor(at[0] - half); bx <= Math.floor(at[0] + half); bx++) {
         for (int bz = (int) Math.floor(at[2] - half); bz <= Math.floor(at[2] + half); bz++) {
            BlockState s = block(blocks, bx, ey, bz);
            if (s != null && !s.isAir() && s.isSuffocating(EmptyBlockGetter.INSTANCE, BlockPos.ZERO)) {
               return s;
            }
         }
      }
      return null;
   }

   /** True if no block touches this body. */
   private static boolean clear(Map<Long, BlockState> blocks, double[] at, double[] body) {
      var box = new net.minecraft.world.phys.AABB(at[0] - body[1] / 2, at[1], at[2] - body[1] / 2, at[0] + body[1] / 2, at[1] + body[2], at[2] + body[1] / 2).deflate(1.0E-6);
      for (BlockPos p : BlockPos.betweenClosed(BlockPos.containing(box.minX, box.minY - 1, box.minZ), BlockPos.containing(box.maxX, box.maxY, box.maxZ))) {
         BlockState s = block(blocks, p.getX(), p.getY(), p.getZ());
         if (s != null && s.getCollisionShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO).toAabbs().stream().anyMatch(b -> b.move(p).intersects(box))) {
            return false;
         }
      }
      return true;
   }

   private static boolean stops(BlockState s) {
      return s != null && (s.blocksMotion() || !s.getFluidState().isEmpty()) && !(s.getBlock() instanceof LeavesBlock);
   }
}
