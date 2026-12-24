package com.hollowcrown;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Loose ash and cinders that lie in thin layers like snow, so the Greywaste's slopes are smooth, and the whole block
 * of pale ash under the palest of them (docs/overhaul/outer/ash-ground.md). They never melt. A layer goes when the
 * block under it goes, as snow does; any block set into loose ash takes its place, so builders stand on firm ground.
 */
public final class AshLayers extends SnowLayerBlock {
   private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(HollowCrown.MODID);
   private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(HollowCrown.MODID);
   public static final DeferredBlock<AshLayers> ASH = layer("ash_layer", MapColor.COLOR_LIGHT_GRAY), CINDER = layer("cinder_layer", MapColor.COLOR_GRAY);
   public static final DeferredBlock<AshLayers> PALE = layer("pale_ash_layer", MapColor.CLAY);
   public static final DeferredBlock<Block> PALE_ASH = BLOCKS.registerSimpleBlock("pale_ash", BlockBehaviour.Properties.of().mapColor(MapColor.CLAY).strength(0.5F).sound(SoundType.SAND));

   static {
      ITEMS.registerSimpleBlockItem(PALE_ASH);
   }

   private AshLayers(Properties properties) {
      super(properties);
   }

   private static DeferredBlock<AshLayers> layer(String name, MapColor colour) {
      // from two layers up a monster stands on the ash itself, not inside it, so the waste's own spawns work on every slope
      DeferredBlock<AshLayers> block = BLOCKS.register(name, () -> new AshLayers(BlockBehaviour.Properties.of().mapColor(colour).replaceable().strength(0.1F)
            .sound(SoundType.SAND).isViewBlocking((s, l, p) -> s.getValue(LAYERS) >= 8).isValidSpawn((s, l, p, type) -> s.getValue(LAYERS) >= 2).pushReaction(PushReaction.DESTROY)));
      ITEMS.registerSimpleBlockItem(block);
      return block;
   }

   static void init(IEventBus modBus) {
      BLOCKS.register(modBus);
      ITEMS.register(modBus);
      modBus.addListener((BuildCreativeModeTabContentsEvent event) -> {
         if (event.getTabKey() == CreativeModeTabs.NATURAL_BLOCKS) {
            event.accept(PALE_ASH);
            event.accept(PALE);
            event.accept(ASH);
            event.accept(CINDER);
         }
      });
   }

   @Override
   protected boolean canBeReplaced(BlockState state, BlockPlaceContext context) {
      // its own kind piles up on it, as snow does; anything else is set down through it
      return context.getItemInHand().is(this.asItem()) ? super.canBeReplaced(state, context) : state.getValue(LAYERS) < 8;
   }

   @Override
   protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
   }
}
