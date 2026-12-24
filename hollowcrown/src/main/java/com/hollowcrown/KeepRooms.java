package com.hollowcrown;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Inside the keep and the chapel's end behind it: sends each floor to the file that furnishes it.
 * `level` is the floor below, `next` the one above, `hh` the height above the floor.
 */
final class KeepRooms {
   /** The floor of a level of the keep at a column, or null for the shell's own. Level 0 is the hall's. */
   static BlockState floor(int x, int z, double rho, int level) {
      return switch (level) {
         case 0 -> KeepHall.floor(x, z, rho);
         case 24 -> KeepLibrary.floor(x, z, rho);
         case 48, 56 -> KeepQuarters.floor(x, z, rho, level == 56);
         case 64 -> KeepChapel.floor(x, z, rho);
         case 120 -> KeepTop.bellFloor(x, z, rho);
         case 136 -> KeepTop.observationFloor(x, z, rho);
         case 96 -> KeepThrone.floor(x, z, rho);
         default -> null;
      };
   }

   /** The same behind the keep; `dz` counts from the apse's own centre. Each carries on the pattern of the room it opens from. */
   static BlockState apseFloor(int x, int dz, double rho, int level) {
      int ax = Math.abs(x);
      boolean check = (Math.floorDiv(x, 2) + dz & 1) == 0, ring = Math.abs(rho - 8.5) < 0.6;
      return switch (level) {
         case 0 -> ring ? Citadel.TRIM : rho > 9 ? Citadel.TILE : RoomKit.spoke(x, dz, 8) ? RoomKit.ONYX : Citadel.POLISHED;
         case 24 -> ring || RoomKit.spoke(x, dz, 8) ? RoomKit.TIMBER : rho > 9 ? Citadel.DARK_PLANKS : Blocks.SPRUCE_PLANKS.defaultBlockState();
         case 48 -> (x + dz & 1) == 0 ? Blocks.MOSSY_STONE_BRICKS.defaultBlockState() : Citadel.INNER;
         case 56 -> check ? Citadel.DARK_PLANKS : RoomKit.TIMBER;
         case 64 -> dz > 2 && ax <= 1 ? Blocks.POLISHED_DIORITE.defaultBlockState() : ax == 2 && dz > 2 ? Citadel.TILE : ring ? Citadel.TRIM : (x + dz & 1) == 0 ? Citadel.POLISHED : Citadel.TILE;
         default -> null;
      };
   }

   static BlockState keep(int x, int z, double rho, int level, int next, int hh) {
      int ax = Math.abs(x), az = Math.abs(z), tall = next - level;
      int pick = Palace.hash(x, level + 31 + hh, z) % 100;
      return switch (level) {
         case 0 -> KeepHall.room(x, z, ax, az, rho, hh, tall, pick);
         case 24 -> KeepLibrary.room(x, z, ax, az, rho, hh, tall, pick);
         case 48, 56 -> KeepQuarters.room(x, z, ax, az, rho, hh, tall, pick, level == 56);
         case 64 -> KeepChapel.room(x, z, ax, az, rho, hh, tall, pick);
         case 120 -> KeepTop.bells(x, z, ax, az, rho, hh, tall, pick);
         case 136 -> KeepTop.observation(x, z, ax, az, rho, hh, tall, pick);
         case 96 -> KeepThrone.room(x, z, ax, az, rho, hh, tall, pick);
         default -> null;
      };
   }

   /** Inside the apse: `dz` counts from its own centre. */
   static BlockState apse(int x, int dz, double rho, int level, int hh) {
      return switch (level) {
         case 0 -> KeepHall.apse(x, dz, rho, hh);
         case 24 -> KeepLibrary.apse(x, dz, rho, hh);
         case 48, 56 -> KeepQuarters.apse(x, dz, rho, hh, level == 56);
         case 64 -> KeepChapel.apse(x, dz, rho, hh);
         default -> null;
      };
   }
}
