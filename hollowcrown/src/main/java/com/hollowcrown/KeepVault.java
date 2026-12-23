package com.hollowcrown;

import static com.hollowcrown.Citadel.*;
import static com.hollowcrown.Crag.*;
import static com.hollowcrown.CastleMeadow.*;
import static com.hollowcrown.CitadelTowers.*;
import static com.hollowcrown.Chapel.*;
import static com.hollowcrown.CitadelWings.*;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.chunk.ChunkAccess;

/** The hidden vault under the grand hall, reached by the lift. The floor-menu dais in it is laid by Solo Leveling. */
final class KeepVault {
   /**
    * The vault under the grand hall, cut into the crag and reached only by the hidden lift (owner 2026-12-22: "a hidden
    * basement elevator" with the Spire's floor menu). Solo Leveling finds the marker under its floor and lays its dais there.
    */
   static void vault(ChunkAccess chunk, int x, int z, double rho) {
      int floor = Lift.VAULT_FLOOR;
      boolean corner = hip(x, z, rho);
      if (rho > 10) {
         for (int y = floor; y <= floor + 6; y++) {
            set(chunk, x, y, z, corner ? (y == floor + 6 ? CARVED : PILLAR) : y == floor + 4 ? TRIM : INNER_DARK);
         }
         return;
      }
      set(chunk, x, floor, z, x == 0 && z == Lift.VAULT_Z ? CARVED : (int) rho % 5 == 4 ? TRIM : (x + z & 1) == 0 ? POLISHED : TILE);
      if (x == 0 && z == 0) {
         set(chunk, 0, floor - 1, 0, MARKER);
      }
      int crown = floor + 5 + (int) Math.round(Math.sqrt(100 - rho * rho) * 0.35);
      for (int y = floor + 1; y <= crown; y++) {
         set(chunk, x, y, z, AIR);
      }
      set(chunk, x, crown + 1, z, x == 0 || z == 0 || Math.abs(x) == Math.abs(z) ? TRIM : INNER_DARK);
      if (rho > 8 && rho <= 9 && corner) {
         set(chunk, x, floor + 1, z, PILLAR);
         set(chunk, x, floor + 2, z, PILLAR);
         set(chunk, x, floor + 3, z, LANTERN);
      } else if (rho > 9 && Math.floorMod(x + z, 4) == 0 && !corner) {
         set(chunk, x, crown, z, HANGING);
      }
   }
}
