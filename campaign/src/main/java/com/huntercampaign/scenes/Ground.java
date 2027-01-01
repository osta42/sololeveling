package com.huntercampaign.scenes;

import com.huntercampaign.places.Spots;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.phys.Vec3;

/** A bare field with every spot of chapter 1 on it, for trying scenes without the land: the road from the west, the town, the Pit to the south. */
final class Ground {
   private static ServerLevel level;
   private static BlockPos zero;

   private Ground() {
   }

   static void build(ServerLevel in, BlockPos at) {
      level = in;
      zero = at;
      floor(-270, -14, -26, 14);
      floor(-26, -34, 62, 40);
      floor(-72, 14, -48, 30);
      floor(-16, 40, 46, 190);
      road();
      town();
      pit();
   }

   private static void floor(int x0, int z0, int x1, int z1) {
      for (int x = x0; x <= x1; x++) {
         for (int z = z0; z <= z1; z++) {
            set(x, -1, z, Blocks.GRASS_BLOCK.defaultBlockState());
            set(x, -2, z, Blocks.DIRT.defaultBlockState());
            set(x, -3, z, Blocks.STONE.defaultBlockState());
         }
      }
   }

   private static void set(int x, int y, int z, BlockState state) {
      level.setBlock(zero.offset(x, y, z), state, 2 | 16);
   }

   /** facing: 0 south, 90 west, 180 north, -90 east. */
   private static void spot(String name, double x, double y, double z, float yaw) {
      Spots.set(level, name, new Vec3(zero.getX() + x + 0.5, zero.getY() + y, zero.getZ() + z + 0.5), yaw);
   }

   private static void road() {
      for (int x = -268; x <= 0; x++) {
         int bend = (int)Math.round(Math.sin(x * 0.04) * 3.0);
         for (int z = -2; z <= 2; z++) {
            set(x, -1, bend + z, (Math.abs(z) == 2 && x % 3 == 0 ? Blocks.COARSE_DIRT : x % 7 == z + 2 ? Blocks.GRAVEL : Blocks.DIRT_PATH).defaultBlockState());
         }
         if (x % 13 == 0 && x < -130) { // trees and hedges by the road
            tree(x, bend + (x % 2 == 0 ? 8 : -8));
         } else if (x % 3 == 0) {
            set(x, 0, bend + 6, Blocks.OAK_LEAVES.defaultBlockState().setValue(net.minecraft.world.level.block.LeavesBlock.PERSISTENT, true));
         }
      }
      spot("road.cart", -262, 0, road(-262), -90.0F);
      for (int i = 1; i <= 10; i++) {
         int x = -262 + i * 13;
         spot("road.way." + i, x, 0, road(x), -90.0F);
      }
      spot("road.start", -262, 0, 0, -90.0F);
      spot("road.ditch", -124, 0, 4, -60.0F);
      spot("road.wreck", -122, 0, -1, -70.0F);
      spot("road.tess", -119, 0, 3, 90.0F);
      spot("road.load", -118, 0, 7, 120.0F);
      for (int i = 1; i <= 3; i++) {
         spot("road.tollmen." + i, -106 + i, 0, -3 + i * 2, 90.0F);
      }
      spot("road.hill", -60, 0, 0, -90.0F);
      spot("road.pitbend", 14, 0, 62, 180.0F);
   }

   private static double road(int x) {
      return Math.round(Math.sin(x * 0.04) * 3.0);
   }

   private static void tree(int x, int z) {
      for (int y = 0; y < 5; y++) {
         set(x, y, z, Blocks.OAK_LOG.defaultBlockState());
      }
      for (int dx = -2; dx <= 2; dx++) {
         for (int dz = -2; dz <= 2; dz++) {
            for (int y = 3; y < 7; y++) {
               if (Math.abs(dx) + Math.abs(dz) + Math.max(0, y - 4) < 4 && (dx != 0 || dz != 0 || y > 4)) {
                  set(x + dx, y, z + dz, Blocks.OAK_LEAVES.defaultBlockState().setValue(net.minecraft.world.level.block.LeavesBlock.PERSISTENT, true));
               }
            }
         }
      }
   }

   private static void house(int x, int z, int wide, int deep, boolean roof) {
      for (int dx = 0; dx <= wide; dx++) {
         for (int dz = 0; dz <= deep; dz++) {
            boolean edge = dx == 0 || dz == 0 || dx == wide || dz == deep, corner = (dx == 0 || dx == wide) && (dz == 0 || dz == deep);
            set(x + dx, -1, z + dz, Blocks.SPRUCE_PLANKS.defaultBlockState());
            for (int y = 0; y < 3 && edge; y++) {
               set(x + dx, y, z + dz, corner ? Blocks.SPRUCE_LOG.defaultBlockState() : y == 1 && (dx + dz) % 3 == 0 ? Blocks.GLASS_PANE.defaultBlockState() : y == 0 ? Blocks.COBBLESTONE.defaultBlockState() : Blocks.WHITE_TERRACOTTA.defaultBlockState());
            }
         }
      }
      if (roof) {
         for (int dx = -1; dx <= wide + 1; dx++) {
            for (int dz = -1; dz <= deep + 1; dz++) {
               int up = Math.min(dz + 1, deep + 1 - dz);
               set(x + dx, 3 + up / 2, z + dz, Blocks.SPRUCE_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, up % 2 == 0 ? SlabType.BOTTOM : SlabType.TOP));
            }
         }
      }
      for (int y = 0; y < 2; y++) {
         set(x + wide / 2, y, z, Blocks.AIR.defaultBlockState());
      }
   }

   private static void town() {
      spot("town.gate", -24, 0, 0, -90.0F);
      spot("town.square", 0, 0, 0, 90.0F);
      spot("town.founders", -12, 0, -4, 180.0F);
      set(-12, 0, -6, Blocks.CHISELED_STONE_BRICKS.defaultBlockState());
      set(-12, 1, -6, Blocks.STONE_BRICK_WALL.defaultBlockState());
      spot("town.sign", -8, 0, 4, 0.0F);
      set(-8, 0, 6, Blocks.OAK_FENCE.defaultBlockState());
      set(-8, 1, 6, Blocks.OAK_PLANKS.defaultBlockState());
      spot("town.smithy", -3, 0, -8, 180.0F);
      house(-6, -18, 7, 7, true);
      set(-1, 0, -10, Blocks.ANVIL.defaultBlockState());
      // the post: trodden ground and a worn log
      spot("town.bellpost", 9, 0, -3, 180.0F);
      set(9, 0, -5, Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState());
      set(9, 1, -5, Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState());
      set(9, 2, -5, Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState());
      house(12, 12, 8, 7, false);
      spot("town.posthouse.door", 16, 0, 10, 0.0F);
      spot("town.posthouse.bed", 18, 0, 16, 180.0F);
      set(18, 0, 16, Blocks.RED_BED.defaultBlockState().setValue(BedBlock.FACING, Direction.SOUTH).setValue(BedBlock.PART, BedPart.FOOT));
      set(18, 0, 17, Blocks.RED_BED.defaultBlockState().setValue(BedBlock.FACING, Direction.SOUTH).setValue(BedBlock.PART, BedPart.HEAD));
      spot("town.posthouse.board", 14, 0, 18, 180.0F);
      spot("town.inn", 22, 0, -8, 0.0F);
      house(18, -18, 9, 8, true);
      spot("town.toll", 2, 0, 26, 180.0F);
      spot("town.streetend", 30, 0, 2, 90.0F);
      // the long table, set
      for (int i = 0; i < 7; i++) {
         int x = 2 + i;
         set(x, 0, 6, Blocks.SPRUCE_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.TOP));
         set(x, 1, 6, i % 3 == 1 ? Blocks.LANTERN.defaultBlockState() : i % 3 == 0 ? Blocks.CANDLE.defaultBlockState().setValue(net.minecraft.world.level.block.CandleBlock.LIT, true) : Blocks.AIR.defaultBlockState());
         set(x, 0, 5, Blocks.SPRUCE_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.NORTH));
         set(x, 0, 7, Blocks.SPRUCE_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.SOUTH));
         spot("town.table." + (i + 1), x, 0.5, 5, 0.0F);
         spot("town.table." + (i + 8), x, 0.5, 7, 180.0F);
      }
   }

   private static void pit() {
      for (int x = -16; x <= 46; x++) {
         for (int z = 84; z <= 190; z++) {
            set(x, -1, z, ((x * 7 + z * 13) % 5 == 0 ? Blocks.COBBLED_DEEPSLATE : Blocks.DEEPSLATE_TILES).defaultBlockState());
         }
      }
      spot("pit.road", 14, 0, 74, 0.0F);
      spot("pit.rim", 14, 0, 82, 0.0F);
      spot("pit.gate", 14, 0, 96, 0.0F);
      spot("pit.drain", -6, 0, 104, 0.0F);
      spot("pit.crane", 38, 0, 104, 0.0F);
      spot("pit.terrace.1", 14, 0, 110, 0.0F);
      for (int i = 1; i <= 4; i++) {
         spot("pit.guard." + i, -10 + i * 9, 0, 112 + i % 2 * 8, 180.0F);
      }
      spot("pit.overseer", 30, 0, 116, 180.0F);
      spot("pit.shed", -8, 0, 128, 90.0F);
      spot("pit.cage", 8, 0, 134, 0.0F);
      spot("pit.weigher", 26, 0, 136, 180.0F);
      spot("pit.counting", 30, 0, 142, 0.0F);
      spot("pit.ledger", 32, 1, 144, 0.0F);
      set(32, 0, 144, Blocks.SPRUCE_PLANKS.defaultBlockState());
      spot("pit.ruddock", 14, 0, 172, 180.0F);
      spot("pit.wake", 14, 0, 152, 0.0F);
      for (int z = 168; z <= 176; z += 4) {
         spot("pit.slate." + (z - 164) / 4, 14, 8, z, 0.0F);
      }
      for (int i = 0; i < 4; i++) {
         set(i * 16 - 8, 0, 158, Blocks.DEEPSLATE_TILE_WALL.defaultBlockState());
         set(i * 16 - 8, 1, 158, Blocks.LANTERN.defaultBlockState());
      }
      set(0, 0, 150, Blocks.OAK_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.X));
   }
}
