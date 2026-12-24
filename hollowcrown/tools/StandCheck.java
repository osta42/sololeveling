package com.hollowcrown;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Where each garrison monster rises in every built camp (Solo Leveling's Camps.spot and Camps.stand), and whether its
 * eyes would be inside a full block there, without starting the game. Started by hollowcrown/tools/stand-check.sh.
 */
public final class StandCheck {
   public static void main(String[] a) {
      java.io.PrintStream out = System.out;
      net.neoforged.fml.loading.LoadingModList.of(List.of(), List.of(), List.of(), List.of(), Map.of());
      net.minecraft.SharedConstants.tryDetectVersion();
      net.minecraft.server.Bootstrap.bootStrap();
      // eye height and width: what stands in the garrisons, small to large
      Map<String, double[]> sizes = new LinkedHashMap<>();
      for (EntityType<?> type : List.of(EntityType.PHANTOM, EntityType.SPIDER, EntityType.ZOMBIE, EntityType.WITHER_SKELETON, EntityType.ZOGLIN, EntityType.RAVAGER, EntityType.IRON_GOLEM, EntityType.ENDERMAN)) {
         sizes.put(type.toShortString(), new double[] {type.getDimensions().eyeHeight(), type.getWidth()});
      }
      int all = 0;
      for (Camps.Camp c : Camps.ALL) {
         if (!CampBuild.built(c)) {
            continue;
         }
         Map<Long, BlockState> blocks = CampBuild.plan(c).blocks();
         int count = c.name().endsWith("-edge") ? 8 : c.name().endsWith("-waste") ? 10 : c.name().endsWith("-foot") ? 12 : c.name().endsWith("-mid") ? 15 : c.name().endsWith("-mouth") ? 18 : 20;
         for (int i = 0; i <= count; i++) {
            double x = 0, z = 0;
            int y = 0, tries = 0;
            for (int k = 0; k <= 7; k++) {
               int n = i + k * 7;
               double angle = n * 2.39996, r = n == 0 ? 3.0 : 6.0 + n % 4 * 2.0;
               x = c.x() + 0.5 + Math.cos(angle) * r;
               z = c.z() + 0.5 + Math.sin(angle) * r;
               y = c.y() + 20;
               while (y > c.y() - 4 && !stops(blocks.get(BlockPos.asLong((int) Math.floor(x), y - 1, (int) Math.floor(z))))) {
                  y--;
               }
               tries = k;
               if (y <= c.y() + 2) {
                  break;
               }
            }
            StringBuilder in = new StringBuilder();
            for (Map.Entry<String, double[]> size : sizes.entrySet()) {
               double half = size.getValue()[1] * 0.4;
               int ey = (int) Math.floor(y + size.getValue()[0]);
               BlockState wall = null;
               for (int bx = (int) Math.floor(x - half); bx <= Math.floor(x + half); bx++) {
                  for (int bz = (int) Math.floor(z - half); bz <= Math.floor(z + half); bz++) {
                     BlockState s = blocks.get(BlockPos.asLong(bx, ey, bz));
                     if (s != null && !s.isAir() && s.isSuffocating(EmptyBlockGetter.INSTANCE, BlockPos.ZERO)) {
                        wall = s;
                     }
                  }
               }
               if (wall != null) {
                  in.append(' ').append(size.getKey()).append(" in ").append(BuiltInRegistries.BLOCK.getKey(wall.getBlock()).getPath()).append(';');
               }
            }
            if (!in.isEmpty() || y > c.y() + 2) {
               all++;
               out.printf("%s monster %d, try %d, at %+.1f %+.1f, %d above the ground:%s%n", c.name(), i, tries, x - c.x() - 0.5, z - c.z() - 0.5, y - c.y() - 1, in);
            }
         }
      }
      out.println(all + " places");
   }

   private static boolean stops(BlockState s) {
      return s != null && (s.blocksMotion() || !s.getFluidState().isEmpty()) && !(s.getBlock() instanceof LeavesBlock);
   }
}
