package com.sololeveling;

import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;

/**
 * Clear blocks for the floors of the descent that show no frame, so a wide sheet reads as one pane where the game's
 * glass would show a grid. Laid by the floors only: no item, no recipe. Each hides its sides against its own kind.
 */
public final class FloorBlocks {
   /** Black, clear ice: dark, does not slide or melt. */
   public static final DeferredBlock<TransparentBlock> BLACK_ICE = clear("black_ice", MapColor.COLOR_BLACK);
   /** The same, milky: what lies behind is only a glow. */
   public static final DeferredBlock<TransparentBlock> PALE_ICE = clear("pale_ice", MapColor.ICE);

   /** Clear, pale blue: what is kept in it can be seen. */
   public static final DeferredBlock<TransparentBlock> CLEAR_ICE = clear("clear_ice", MapColor.ICE);

   /** Sand that stays where it is laid, whole and as a slab: for dunes with nothing under them. */
   public static final DeferredBlock<net.minecraft.world.level.block.Block> STILL_SAND = Refinery.BLOCKS.register("still_sand",
      () -> new net.minecraft.world.level.block.Block(BlockBehaviour.Properties.of().mapColor(MapColor.SAND).strength(0.6F).sound(SoundType.SAND).noLootTable()));
   public static final DeferredBlock<net.minecraft.world.level.block.SlabBlock> STILL_SAND_SLAB = Refinery.BLOCKS.register("still_sand_slab",
      () -> new net.minecraft.world.level.block.SlabBlock(BlockBehaviour.Properties.of().mapColor(MapColor.SAND).strength(0.6F).sound(SoundType.SAND).noLootTable()));

   private FloorBlocks() {
   }

   private static DeferredBlock<TransparentBlock> clear(String name, MapColor colour) {
      return Refinery.BLOCKS.register(name, () -> new TransparentBlock(BlockBehaviour.Properties.of().mapColor(colour).strength(0.6F).sound(SoundType.GLASS)
         .noOcclusion().noLootTable().isValidSpawn((s, l, p, t) -> false).isRedstoneConductor((s, l, p) -> false).isSuffocating((s, l, p) -> false)
         .isViewBlocking((s, l, p) -> false)) {
      });
   }

   /** Loads this class before the blocks are registered. */
   static void load() {
   }
}
