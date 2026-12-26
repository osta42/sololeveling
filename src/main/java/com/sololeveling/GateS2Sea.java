package com.sololeveling;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** The blocks of gate s2: laying the frozen sea ({@link GateS2Ground}), thawing its leads, and taking it away behind the surge. */
final class GateS2Sea {
   private static final int SET = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SUPPRESS_DROPS;
   /** Everything the ending takes away, for each arrangement: packed places, counted from the middle. Kept from the last building. */
   private static final long[][] GOES = new long[2][];

   private GateS2Sea() {
   }

   private static void lay(FloorCanvas c, int x, int y, int z, int kind) {
      switch (kind) {
         case GateS2Ground.CLEAR -> c.set(x, y, z, FloorBlocks.CLEAR_ICE.get());
         case GateS2Ground.PALE -> c.set(x, y, z, FloorBlocks.PALE_ICE.get());
         case GateS2Ground.SNOW -> c.set(x, y, z, Blocks.SNOW_BLOCK);
         case GateS2Ground.BLUE -> c.set(x, y, z, Blocks.BLUE_ICE);
         case GateS2Ground.PACKED -> c.set(x, y, z, Blocks.PACKED_ICE);
         case GateS2Ground.BLACK -> c.set(x, y, z, FloorBlocks.BLACK_ICE.get());
         case GateS2Ground.DEEP -> c.set(x, y, z, Blocks.BLUE_CONCRETE);
         case GateS2Ground.OAK -> c.set(x, y, z, Blocks.DARK_OAK_PLANKS);
         case GateS2Ground.SPRUCE -> c.set(x, y, z, Blocks.SPRUCE_PLANKS);
         case GateS2Ground.LOG -> c.set(x, y, z, Blocks.STRIPPED_DARK_OAK_LOG);
         case GateS2Ground.BARK -> c.set(x, y, z, Blocks.DARK_OAK_LOG);
         case GateS2Ground.BEAM -> c.set(x, y, z, Blocks.DARK_OAK_LOG.defaultBlockState().setValue(net.minecraft.world.level.block.RotatedPillarBlock.AXIS, net.minecraft.core.Direction.Axis.X));
         case GateS2Ground.FENCE -> c.set(x, y, z, Blocks.DARK_OAK_FENCE);
         case GateS2Ground.FALLEN -> c.set(x, y, z, Blocks.SNOW);
         case GateS2Ground.LIGHT -> c.set(x, y, z, Sculpt.UNSEEN);
         default -> c.set(x, y, z, Sculpt.WALL);
      }
   }

   private static boolean goes(int x, int y, int z, int kind) {
      return kind != GateS2Ground.LIGHT && y >= -1 && Math.hypot(x, z - GateS2Ground.LEE_Z) > 31.0;
   }

   static void build(FloorCanvas c, int arrangement) {
      Map<Long, Integer> gone = new HashMap<>();
      GateS2Ground.build(new GateS2Ground.Lay() {
         @Override
         public void set(int x, int y, int z, int kind) {
            lay(c, x, y, z, kind);
            if (goes(x, y, z, kind)) {
               gone.put(BlockPos.asLong(x, y, z), kind);
            }
         }

         @Override
         public boolean empty(int x, int y, int z) {
            return c.empty(x, y, z);
         }
      }, arrangement);
      GOES[arrangement] = gone.keySet().stream().mapToLong(Long::longValue).toArray();
   }

   private static long[] going(int arrangement) {
      if (GOES[arrangement] == null) {
         build(new FloorCanvas(), arrangement);
      }
      return GOES[arrangement];
   }

   private static Set<Block> own() {
      return Set.of(FloorBlocks.CLEAR_ICE.get(), FloorBlocks.PALE_ICE.get(), FloorBlocks.BLACK_ICE.get(), Blocks.SNOW_BLOCK, Blocks.BLUE_ICE, Blocks.PACKED_ICE, Blocks.BLUE_CONCRETE,
         Blocks.DARK_OAK_PLANKS, Blocks.SPRUCE_PLANKS, Blocks.STRIPPED_DARK_OAK_LOG, Blocks.DARK_OAK_LOG, Blocks.DARK_OAK_FENCE, Blocks.BARRIER, Blocks.WATER, Blocks.SNOW);
   }

   // ---------------------------------------------------------------- the end of the sea

   /** One chunk section's share of the frozen sea: when the surge has passed {@code z}, it goes in one tick. */
   record Share(double z, long[] places) {
   }

   /** The frozen sea in shares, from the north to the south. */
   static List<Share> shares(GateStage stage) {
      Map<Long, List<Long>> by = new HashMap<>();
      BlockPos m = stage.middle;
      for (long at : going(stage.arrangement)) {
         int x = BlockPos.getX(at) + m.getX(), y = BlockPos.getY(at) + m.getY(), z = BlockPos.getZ(at) + m.getZ();
         by.computeIfAbsent(BlockPos.asLong(x >> 4, y >> 4, z >> 4), k -> new ArrayList<>()).add(at);
      }
      List<Share> all = new ArrayList<>();
      by.values().forEach(list -> {
         double south = -999;
         long[] places = new long[list.size()];
         for (int i = 0; i < places.length; i++) {
            places[i] = list.get(i);
            south = Math.max(south, BlockPos.getZ(places[i]));
         }
         all.add(new Share(south, places));
      });
      all.sort(Comparator.comparingDouble(Share::z));
      return all;
   }

   static void take(GateStage stage, Share share) {
      Set<Block> own = own();
      BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
      BlockState air = Blocks.AIR.defaultBlockState();
      // from the top, so that nothing is lit twice
      long[] places = share.places;
      for (long place : places) {
         at.set(stage.middle.getX() + BlockPos.getX(place), stage.middle.getY() + BlockPos.getY(place), stage.middle.getZ() + BlockPos.getZ(place));
         if (own.contains(stage.level.getBlockState(at).getBlock())) {
            stage.level.setBlock(at, air, SET);
         }
      }
   }

   // ---------------------------------------------------------------- the Lee

   private static BlockPos at(GateStage stage, int x, int y, int z) {
      return stage.middle.offset(x, y, z);
   }

   /** The blocks of these leads, from the heart outwards. */
   static List<BlockPos> lead(int lead) {
      List<BlockPos> all = new ArrayList<>();
      for (int x = -30; x <= 30; x++) {
         for (int z = -64; z <= -4; z++) {
            if (GateS2Ground.lead(x, z) == lead) {
               all.add(new BlockPos(x, -1, z));
            }
         }
      }
      all.sort(Comparator.comparingDouble(p -> Math.hypot(p.getX(), p.getZ() - GateS2Ground.LEE_Z)));
      return all;
   }

   static void thaw(GateStage stage, BlockPos place) {
      BlockPos at = at(stage, place.getX(), -1, place.getZ());
      BlockState now = stage.level.getBlockState(at);
      if (now.is(FloorBlocks.CLEAR_ICE.get())) {
         stage.level.setBlock(at, Blocks.WATER.defaultBlockState(), SET);
      }
   }

   static void freeze(GateStage stage, BlockPos place) {
      BlockPos at = at(stage, place.getX(), -1, place.getZ());
      if (!stage.level.getFluidState(at).isEmpty()) {
         stage.level.setBlock(at, FloorBlocks.CLEAR_ICE.get().defaultBlockState(), SET);
      }
   }

   /** Every lead is ice again. */
   static void mend(GateStage stage) {
      for (int lead = 0; lead <= GateS2Ground.RING; lead++) {
         for (BlockPos place : lead(lead)) {
            BlockPos at = at(stage, place.getX(), -1, place.getZ());
            stage.level.setBlock(at, FloorBlocks.CLEAR_ICE.get().defaultBlockState(), SET);
         }
      }
   }

   /** Closes the mouth in use ({@code row} -1), or melts one row of its wall. */
   static void mouth(GateStage stage, int row) {
      int side = stage.arrangement == 0 ? 1 : -1;
      for (int dx = 18; dx <= 36; dx++) {
         for (int z = -40; z <= -10; z++) {
            for (int y = 0; y < 7; y++) {
               if (row >= 0 && y != row || !GateS2Ground.mouth(side * dx, y, z, stage.arrangement)) {
                  continue;
               }
               BlockPos at = at(stage, side * dx, y, z);
               BlockState now = stage.level.getBlockState(at);
               if (row < 0 && now.isAir()) {
                  stage.level.setBlock(at, (GateS2Ground.hash(dx, y, z) > .8 ? Blocks.SNOW_BLOCK : FloorBlocks.PALE_ICE.get()).defaultBlockState(), SET);
               } else if (row >= 0 && (now.is(FloorBlocks.PALE_ICE.get()) || now.is(Blocks.SNOW_BLOCK)) && y >= GateS2Ground.height(side * dx, z, stage.arrangement)) {
                  stage.level.setBlock(at, Blocks.AIR.defaultBlockState(), SET);
               }
            }
         }
      }
   }

   /** Feet stand here: the top of what is underfoot near this height, in the place's own numbers. */
   static double ground(GateStage stage, double x, double z) {
      return GateS2Ground.height((int)Math.round(x), (int)Math.round(z), stage.arrangement);
   }

   static void drop(ServerLevel level, BlockPos at) {
      level.setBlock(at, Blocks.AIR.defaultBlockState(), SET);
   }
}
