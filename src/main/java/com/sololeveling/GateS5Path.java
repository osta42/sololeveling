package com.sololeveling;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Where a world of gate s5 may pass: a block nobody sees, with just as much body as that world has here at this moment
 * ({@link GateS5Orbit.Sky#shape}). A hunter's own game alone judges what stops them; to the server it is air for hunters,
 * so a slow line never pulls anyone back.
 */
public final class GateS5Path extends Block {
   /** The layer of the worlds' ground: outside a level (in the checks) it counts as whole, the others as empty. */
   static final BooleanProperty GROUND = BooleanProperty.create("ground");
   private static final MapCodec<GateS5Path> CODEC = simpleCodec(GateS5Path::new);

   GateS5Path(BlockBehaviour.Properties properties) {
      super(properties);
      this.registerDefaultState(this.stateDefinition.any().setValue(GROUND, false));
   }

   static BlockBehaviour.Properties like() {
      return BlockBehaviour.Properties.of().strength(-1.0F, 3600000.0F).sound(SoundType.STONE).noLootTable().noOcclusion().dynamicShape().noTerrainParticles().pushReaction(PushReaction.BLOCK)
         .isValidSpawn((s, l, p, t) -> false).isRedstoneConductor((s, l, p) -> false).isSuffocating((s, l, p) -> false).isViewBlocking((s, l, p) -> false);
   }

   @Override
   protected MapCodec<GateS5Path> codec() {
      return CODEC;
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
      builder.add(GROUND);
   }

   @Override
   protected RenderShape getRenderShape(BlockState state) {
      return RenderShape.INVISIBLE;
   }

   /** Nothing to aim at: hunters look and strike through it. */
   @Override
   protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      return Shapes.empty();
   }

   @Override
   protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      Entity who = context instanceof EntityCollisionContext of ? of.getEntity() : null;
      if (who instanceof ServerPlayer) {
         return Shapes.empty();
      }
      Level in = who != null ? who.level() : level instanceof Level one ? one : null;
      if (in == null) {
         return state.getValue(GROUND) ? Shapes.block() : Shapes.empty();
      }
      GateS5Orbit.Sky sky = GateS5Orbit.at(in.isClientSide, pos);
      return sky == null || sky.arrangement < 0 ? Shapes.empty() : sky.shape(pos);
   }

   @Override
   protected VoxelShape getOcclusionShape(BlockState state, BlockGetter level, BlockPos pos) {
      return Shapes.empty();
   }

   @Override
   protected boolean propagatesSkylightDown(BlockState state, BlockGetter level, BlockPos pos) {
      return true;
   }

   @Override
   protected float getShadeBrightness(BlockState state, BlockGetter level, BlockPos pos) {
      return 1.0F;
   }

   @Override
   protected boolean isPathfindable(BlockState state, PathComputationType type) {
      return false;
   }
}
