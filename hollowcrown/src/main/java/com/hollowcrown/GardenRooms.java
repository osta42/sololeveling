package com.hollowcrown;

import static com.hollowcrown.RoomKit.*;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.AmethystClusterBlock;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBannerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.SlabType;

/** What grows in the glass garden. */
final class GardenRooms {
   static BlockState gardenFloor(int dx, int dz, double rho) {
      boolean path = Math.abs(dx) <= 1 || Math.abs(dz) <= 1 || rho > 9.5 || rho < 3.5;
      return rho < 2.2 ? Citadel.WATER : path ? Palace.paving(dx, dz) : Math.floorMod(dx + dz, 5) == 0 ? Citadel.MOSS : Citadel.GRASS;
   }

   static BlockState gardenPlant(int x, int z, int dx, int dz, double rho) {
      boolean path = Math.abs(dx) <= 1 || Math.abs(dz) <= 1 || rho > 9.5 || rho < 3.5;
      if (path) {
         return rho >= 2.2 && rho < 3.5 ? Citadel.TRIM : null;
      }
      int pick = Palace.hash(x, 13, z) % 100;
      return pick < 78 ? HERBS[pick % HERBS.length] : null;
   }
}
