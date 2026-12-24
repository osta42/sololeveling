package com.hollowcrown;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Loose ash and cinders that lie in thin layers like snow, so the Greywaste's slopes are smooth. They never melt. */
public final class AshLayers extends SnowLayerBlock {
   private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(HollowCrown.MODID);
   private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(HollowCrown.MODID);
   public static final DeferredBlock<AshLayers> ASH = layer("ash_layer", MapColor.COLOR_LIGHT_GRAY), CINDER = layer("cinder_layer", MapColor.COLOR_GRAY);

   private AshLayers(Properties properties) {
      super(properties);
   }

   private static DeferredBlock<AshLayers> layer(String name, MapColor colour) {
      DeferredBlock<AshLayers> block = BLOCKS.register(name, () -> new AshLayers(BlockBehaviour.Properties.of().mapColor(colour).replaceable().strength(0.1F)
            .sound(SoundType.SAND).isViewBlocking((s, l, p) -> s.getValue(LAYERS) >= 8).pushReaction(PushReaction.DESTROY)));
      ITEMS.register(name, () -> new BlockItem(block.get(), new Item.Properties()));
      return block;
   }

   static void init(IEventBus modBus) {
      BLOCKS.register(modBus);
      ITEMS.register(modBus);
   }

   @Override
   protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
   }
}
