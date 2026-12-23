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

/** The rooms at the top of the winding stairs. */
final class TowerRooms {
   /** For each kind of room: what stands round the wall, what may stand on that, what stands out on the floor, what crowns the newel. */
   static final BlockState[][][] LOFTS = {
         // 0 a relic shrine
         {{Citadel.POLISHED, Citadel.CARVED, Citadel.POLISHED, Citadel.AMETHYST}, {up(Blocks.DECORATED_POT), CLUSTER, null, up(Blocks.SKELETON_SKULL)}, {Citadel.CARVED}, {Citadel.AMETHYST}},
         // 1 an alchemist's eyrie
         {{DESK, CAULDRON, DESK, CRYING, EMPTY_CAULDRON}, {up(Blocks.BREWING_STAND), null, CLUSTER, null, null}, {CAULDRON}, {up(Blocks.BREWING_STAND)}},
         // 2 an armoury
         {{up(Blocks.SMITHING_TABLE), BARREL, up(Blocks.ANVIL), up(Blocks.BLAST_FURNACE), up(Blocks.TARGET)}, {null, Citadel.LANTERN, null, null, null}, {up(Blocks.ANVIL)}, {Citadel.LANTERN}},
         // 3 a map room
         {{up(Blocks.CARTOGRAPHY_TABLE), DESK, up(Blocks.CARTOGRAPHY_TABLE), BARREL}, {null, up(Blocks.DECORATED_POT), null, Citadel.LANTERN}, {up(Blocks.LOOM)}, {Citadel.LANTERN}},
         // 4 an observatory
         {{Citadel.POLISHED, up(Blocks.CARTOGRAPHY_TABLE), Citadel.CALCITE, DESK}, {Citadel.ROD, null, CLUSTER, null}, {up(Blocks.TINTED_GLASS)}, {Citadel.AMETHYST}},
         // 5 a rookery
         {{up(Blocks.HAY_BLOCK), up(Blocks.BONE_BLOCK), up(Blocks.HAY_BLOCK), BARREL}, {null, null, COBWEB, null}, {up(Blocks.HAY_BLOCK)}, {Citadel.LANTERN}},
         // 6 a herb loft
         {{COMPOSTER, up(Blocks.HAY_BLOCK), DESK, BARREL, up(Blocks.MOSS_BLOCK)}, {null, null, POTTED[0], null, up(Blocks.AZALEA)}, {COMPOSTER}, {Citadel.LANTERN}},
         // 7 a guard room
         {{BARREL, up(Blocks.TARGET), DESK, up(Blocks.SMITHING_TABLE)}, {null, null, Citadel.LANTERN, null}, {up(Blocks.CAMPFIRE)}, {Citadel.LANTERN}}};
   static final int[] LOFT_OF = {0, 1, 2, 3, 0, 0, 0, 0, 4, 5, 6, 0, 0, 0, 0, 0, 0, 7, 7};

   /** One block of the room at the top of a winding stair: `hh` above its floor, `d` from the newel, `wall` where its wall begins. */
   static BlockState loft(int tower, int dx, int dz, double d, double wall, int hh, int pick) {
      BlockState[][] kind = LOFTS[LOFT_OF[tower]];
      if (d < 1.3) {
         return hh <= 2 ? Citadel.PILLAR : hh == 3 ? (dx == 0 && dz == 0 ? kind[3][0] : Citadel.SLAB) : null;
      }
      int slot = Math.floorMod(dx * 3 + dz * 5, kind[0].length);
      if (d > wall - 1.3) {
         // a gap in the ring now and then, so it reads as furniture and not as a second wall
         return Math.floorMod(dx + 2 * dz, 5) == 0 ? (hh == 1 ? Citadel.LANTERN : null) : hh == 1 ? kind[0][slot] : hh == 2 ? kind[1][slot] : null;
      }
      if (hh == 1 && wall > 6 && d > wall - 4.2 && d <= wall - 3 && CitadelTowers.hip(dx, dz, d)) {
         return kind[2][0];
      }
      if (hh == 1 && d <= 2.8) {
         return RUNNER;
      }
      return null;
   }

}
