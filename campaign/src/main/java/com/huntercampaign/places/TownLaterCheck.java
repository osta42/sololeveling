package com.huntercampaign.places;

import com.huntercampaign.Fields;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** What the test of the later town (chapters/TownLaterTest) needs of this package. */
public final class TownLaterCheck {
   private TownLaterCheck() {
   }

   public static void ground(ServerLevel level) {
      BlockPos o = Fields.origin("townlater");
      Town.origin = o;
      BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
      for (int x = -122; x <= 194; x++) {
         for (int z = -270; z <= 194; z++) {
            if (Town.edge(x, z) < 1.25 || Road.far(x, z) < 22 || TownKit.lift(x, z) > 0) {
               for (int y = 246; y <= 249; y++) {
                  level.setBlock(p.set(o.getX() + x, y, o.getZ() + z), (y == 249 ? Blocks.GRASS_BLOCK : Blocks.DIRT).defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
               }
            }
         }
      }
   }

   public static int smoke(ServerLevel level) {
      return TownCheck.smoke(level);
   }

   public static List<String> faults(ServerLevel level) {
      return TownCheck.run(level);
   }

   public static void remember(ServerLevel level) {
      TownCheck.sum(level);
   }

   public static List<String> differ(ServerLevel level) {
      return TownCheck.differ(level);
   }

   public static void bare(ServerLevel level) {
      Town.become(level, Set.of());
   }

   public static void table(ServerLevel level) {
      Town.table(level);
   }

   public static Map<String, Integer> opened(ServerLevel level) {
      return Town.opened(TownGround.of(level).parts);
   }

   /** The floor's middle of the house that would be taken next, for the player to move into. */
   public static BlockPos next(ServerLevel level) {
      TownKit k = Town.draw(level, TownGround.of(level).parts);
      TownHouse.Plan p = k.spare.stream().filter(one -> !k.claimed(one)).findFirst().orElseThrow();
      for (int y = k.g(p.x(), p.z()) + 1; ; y++) {
         if (k.free(p.x(), y, p.z()) && k.free(p.x(), y + 1, p.z()) && !k.free(p.x(), y - 1, p.z())) {
            return k.o.offset(p.x(), y, p.z());
         }
      }
   }

   public static int free(ServerLevel level) {
      TownKit k = Town.draw(level, TownGround.of(level).parts);
      return (int) k.spare.stream().filter(one -> !k.claimed(one)).count();
   }

   /** What the town keeps, written down and read again: does the same town come out of it? */
   public static boolean saved(ServerLevel level) {
      TownGround land = TownGround.of(level);
      CompoundTag tag = land.save(new CompoundTag(), level.registryAccess());
      TownGround again = TownGround.read(tag);
      return again.parts.equals(land.parts) && again.middle == land.middle && java.util.Arrays.equals(again.smoke, land.smoke) && Town.opened(again.parts).equals(Town.opened(land.parts));
   }
}
