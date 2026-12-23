package com.hollowcrown;

import net.minecraft.world.level.block.state.BlockState;

/**
 * Sends each part of the Citadel to the class that furnishes it. Every method answers for one block inside a part of
 * the building and returns null to leave it empty. The pieces they share are in {@link RoomKit}.
 */
final class CitadelRooms {
   private CitadelRooms() {
   }

   /** The west wing heals, the east wing studies. */
   private static boolean west(Citadel.Block b) {
      return b.id() == Citadel.A || b.id() == Citadel.B || b.id() == Citadel.C;
   }

   static BlockState loft(int tower, int dx, int dz, double d, double wall, int hh, int pick) {
      return TowerRooms.loft(tower, dx, dz, d, wall, hh, pick);
   }

   static BlockState keep(int x, int z, double rho, int level, int next, int hh) {
      return KeepRooms.keep(x, z, rho, level, next, hh);
   }

   static BlockState apse(int x, int dz, double rho, int level, int hh) {
      return KeepRooms.apse(x, dz, rho, level, hh);
   }

   static BlockState partition(Citadel.Block b, int x, int ax, int z, int k, int hh, int tall) {
      return west(b) ? HealingRooms.partition(b, x, ax, z, k, hh, tall) : ResearchRooms.partition(b, x, ax, z, k, hh, tall);
   }

   static BlockState wing(Citadel.Block b, int x, int z, int ax, int k, int hh, int tall) {
      return west(b) ? HealingRooms.wing(b, x, z, ax, k, hh, tall) : ResearchRooms.wing(b, x, z, ax, k, hh, tall);
   }

   static BlockState hall(Citadel.Block b, int x, int z, int k, int level, int hh, int tall) {
      return b.id() == Citadel.GATE || b.id() == Citadel.RANGE ? GateRooms.hall(b, x, z, k, level, hh, tall) : RearRooms.hall(b, x, z, k, level, hh, tall);
   }

   static BlockState gardenFloor(int dx, int dz, double rho) {
      return GardenRooms.gardenFloor(dx, dz, rho);
   }

   static BlockState gardenPlant(int x, int z, int dx, int dz, double rho) {
      return GardenRooms.gardenPlant(x, z, dx, dz, rho);
   }
}
