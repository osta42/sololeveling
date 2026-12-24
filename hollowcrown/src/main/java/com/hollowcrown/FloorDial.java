package com.hollowcrown;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** The floor dial at the back of the car. Used, it opens the floor menu: Solo Leveling answers the click. */
final class FloorDial extends Block {
   private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(Registries.BLOCK, HollowCrown.MODID);
   private static final DeferredHolder<Block, FloorDial> BLOCK = BLOCKS.register("floor_dial", () -> new FloorDial(
         BlockBehaviour.Properties.of().strength(-1.0F, 3600000.0F).noLootTable().noOcclusion().sound(SoundType.COPPER).lightLevel(state -> 9)));
   private static final VoxelShape SHAPE = Block.box(2, 0, 3, 14, 16, 13);

   private FloorDial(Properties properties) {
      super(properties);
   }

   static void init(IEventBus modBus) {
      BLOCKS.register(modBus);
   }

   /** The dial, or a lectern where no game is running (the drawing tools). */
   static BlockState state() {
      return BLOCK.isBound() ? BLOCK.get().defaultBlockState() : Blocks.LECTERN.defaultBlockState();
   }

   @Override
   protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      return SHAPE;
   }

   @Override
   protected boolean isPathfindable(BlockState state, PathComputationType type) {
      return false;
   }

   @Override
   protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
      return InteractionResult.sidedSuccess(level.isClientSide);
   }
}
