package com.hollowcrown;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Where each garrison monster rises in every built camp (Solo Leveling's Camps.spot and Camps.stand; "old" for
 * the rule before 2.36.1), and whether its
 * eyes would be inside a full block there, without starting the game. Started by hollowcrown/tools/stand-check.sh.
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
      int all = 0, bodies = 0, touching = 0, high = 0;
      double farthest = 0;
      for (Camps.Camp c : Camps.ALL) {
         if (!CampBuild.built(c)) {
            continue;
         }
         Map<Long, BlockState> blocks = CampBuild.plan(c).blocks();
         int count = c.name().endsWith("-edge") ? 8 : c.name().endsWith("-waste") ? 10 : c.name().endsWith("-foot") ? 12 : c.name().endsWith("-mid") ? 15 : c.name().endsWith("-mouth") ? 18 : 20;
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
   }

   private static int longest;

   private static double[] stand(Camps.Camp c, Map<Long, BlockState> blocks, int i, double[] body, boolean old) {
      double[] plain = null;
      for (int k = 0; k < 64; k++) {
         int n = i + k * 7;
         double angle = n * 2.39996, r = n == 0 ? 3.0 : 6.0 + n % 4 * 2.0;
         double x = c.x() + 0.5 + Math.cos(angle) * r, z = c.z() + 0.5 + Math.sin(angle) * r;
         int y = c.y() + 20;
         while (y > c.y() - 4 && !stops(blocks.get(BlockPos.asLong((int) Math.floor(x), y - 1, (int) Math.floor(z))))) {
            y--;
         }
         double[] at = {x, y, z};
         boolean open = y <= c.y() + 2;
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
            BlockState s = blocks.get(BlockPos.asLong(bx, ey, bz));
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
         BlockState s = blocks.get(p.asLong());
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
