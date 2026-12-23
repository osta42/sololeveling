package com.hollowcrown;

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

/** The palette and small pieces every room of the Citadel is furnished from. */
final class RoomKit {
   static final BlockState BOOKS = Blocks.BOOKSHELF.defaultBlockState(), COBWEB = Blocks.COBWEB.defaultBlockState();
   static final BlockState TABLE = Blocks.DARK_OAK_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.TOP);
   static final BlockState COUNTER = Blocks.SPRUCE_PLANKS.defaultBlockState(), DESK = Blocks.DARK_OAK_PLANKS.defaultBlockState();
   static final BlockState SEAT = Blocks.DARK_OAK_STAIRS.defaultBlockState(), LOG = Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState();
   static final BlockState CAULDRON = Blocks.WATER_CAULDRON.defaultBlockState().setValue(LayeredCauldronBlock.LEVEL, 3);
   static final BlockState EMPTY_CAULDRON = Blocks.CAULDRON.defaultBlockState(), COMPOSTER = Blocks.COMPOSTER.defaultBlockState();
   static final BlockState FROG = Blocks.PEARLESCENT_FROGLIGHT.defaultBlockState(), PURPLE = Blocks.PURPLE_STAINED_GLASS.defaultBlockState();
   static final BlockState CRYING = Blocks.CRYING_OBSIDIAN.defaultBlockState();
   static final BlockState CLUSTER = Blocks.AMETHYST_CLUSTER.defaultBlockState().setValue(AmethystClusterBlock.FACING, Direction.UP);
   static final BlockState RUNNER = Blocks.PURPLE_CARPET.defaultBlockState(), RED = Blocks.RED_CARPET.defaultBlockState(), GREY = Blocks.GRAY_CARPET.defaultBlockState();
   static final BlockState BLACK_RUG = Blocks.BLACK_CARPET.defaultBlockState(), WHITE_RUG = Blocks.WHITE_CARPET.defaultBlockState();
   static final BlockState POST = Blocks.POLISHED_DEEPSLATE_WALL.defaultBlockState(), BRONZE = Blocks.WAXED_EXPOSED_CUT_COPPER.defaultBlockState();
   static final BlockState ANVIL = Blocks.ANVIL.defaultBlockState(), GRINDSTONE = Blocks.GRINDSTONE.defaultBlockState();
   static final BlockState SMITHING = Blocks.SMITHING_TABLE.defaultBlockState(), CRAFTING = Blocks.CRAFTING_TABLE.defaultBlockState();
   static final BlockState CARTOGRAPHY = Blocks.CARTOGRAPHY_TABLE.defaultBlockState(), FLETCHING = Blocks.FLETCHING_TABLE.defaultBlockState();
   static final BlockState BRICKS = Blocks.BRICKS.defaultBlockState(), FIRE = Blocks.CAMPFIRE.defaultBlockState();
   static final BlockState MANTLE = Blocks.STONE_BRICK_SLAB.defaultBlockState(), BREWING = Blocks.BREWING_STAND.defaultBlockState();
   static final BlockState BARREL = Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.UP);
   static final BlockState ENCHANTING = Blocks.ENCHANTING_TABLE.defaultBlockState(), SMOKER = Blocks.SMOKER.defaultBlockState();
   static final BlockState ROOTS = Blocks.HANGING_ROOTS.defaultBlockState(), CAKE = Blocks.CAKE.defaultBlockState();
   static final BlockState PIPE = Blocks.LIGHTNING_ROD.defaultBlockState(), HAY = Blocks.HAY_BLOCK.defaultBlockState();
   static final BlockState BEAM_X = Blocks.DARK_OAK_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.X);
   static final BlockState BEAM_Z = Blocks.DARK_OAK_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Z);
   static final BlockState TIMBER = Blocks.STRIPPED_DARK_OAK_LOG.defaultBlockState(), PLASTER = Blocks.CALCITE.defaultBlockState();
   static final BlockState WORN = Blocks.CRACKED_STONE_BRICKS.defaultBlockState(), MOSSY = Blocks.MOSSY_STONE_BRICKS.defaultBlockState();
   static final BlockState[] POTTED = {Blocks.POTTED_ALLIUM.defaultBlockState(), Blocks.POTTED_AZURE_BLUET.defaultBlockState(), Blocks.POTTED_FERN.defaultBlockState(),
         Blocks.POTTED_LILY_OF_THE_VALLEY.defaultBlockState(), Blocks.POTTED_BLUE_ORCHID.defaultBlockState(), Blocks.POTTED_RED_MUSHROOM.defaultBlockState(),
         Blocks.POTTED_BROWN_MUSHROOM.defaultBlockState(), Blocks.POTTED_CORNFLOWER.defaultBlockState(), Blocks.POTTED_DEAD_BUSH.defaultBlockState()};
   static final BlockState[] HERBS = {Blocks.ALLIUM.defaultBlockState(), Blocks.LILY_OF_THE_VALLEY.defaultBlockState(), Blocks.CORNFLOWER.defaultBlockState(),
         Blocks.AZURE_BLUET.defaultBlockState(), Blocks.FERN.defaultBlockState(), Blocks.AZALEA.defaultBlockState(), Blocks.FLOWERING_AZALEA.defaultBlockState(),
         Blocks.PINK_TULIP.defaultBlockState(), Blocks.BLUE_ORCHID.defaultBlockState()};

   static BlockState candles(int pick, boolean purple) {
      return (purple ? Blocks.PURPLE_CANDLE : Blocks.CANDLE).defaultBlockState().setValue(CandleBlock.CANDLES, 1 + pick % 4).setValue(CandleBlock.LIT, true);
   }

   static BlockState seat(Direction back) {
      return SEAT.setValue(StairBlock.FACING, back);
   }

   /** One half of a bed whose head lies toward `head`. */
   static BlockState bed(int id, Direction head, boolean isHead) {
      BlockState bed = (id == Citadel.A ? Blocks.LIGHT_BLUE_BED : id == Citadel.B ? Blocks.PURPLE_BED : id == Citadel.C ? Blocks.RED_BED : Blocks.GRAY_BED).defaultBlockState();
      return bed.setValue(BedBlock.FACING, head).setValue(BedBlock.PART, isHead ? BedPart.HEAD : BedPart.FOOT);
   }

   /** A banner hanging on a wall, facing away from it. */
   static BlockState banner(Direction facing, boolean white) {
      return (white ? Blocks.WHITE_WALL_BANNER : Blocks.PURPLE_WALL_BANNER).defaultBlockState().setValue(WallBannerBlock.FACING, facing);
   }

   static BlockState lectern(Direction facing) {
      return Blocks.LECTERN.defaultBlockState().setValue(LecternBlock.FACING, facing);
   }

   /** A chandelier hangs on a chain at this column of a tall room: the lantern at `drop` above the floor. */
   static BlockState chandelier(int hh, int tall, int drop) {
      return hh == drop ? Citadel.HANGING : hh > drop && hh < tall ? Citadel.CHAIN : null;
   }

   /** A lantern on a post, standing on the floor. */
   static BlockState lamp(int hh) {
      return hh <= 2 ? POST : hh == 3 ? Citadel.LANTERN : null;
   }

   static Direction dir(int x, int z) {
      return Math.abs(x) > Math.abs(z) ? (x > 0 ? Direction.EAST : Direction.WEST) : (z > 0 ? Direction.SOUTH : Direction.NORTH);
   }

   static BlockState up(net.minecraft.world.level.block.Block block) {
      return block.defaultBlockState();
   }

}
