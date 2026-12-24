package com.sololeveling;

import com.mojang.serialization.MapCodec;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * The System Refinery (owner's quiz, 2026-12-21; docs/GEAR.md): raises a plain Silent Gear material one grade at a
 * time, up to S. Use it with the material in hand. Each step costs XP levels and a Mana Vial, more for each grade, and
 * the higher steps can fail (the cost is spent, the material is kept). A is hard and S extremely hard (owner,
 * 2026-12-24: "Refining should also go S but it is EXTREMELY hard to do"): about five tries, each 100 levels, 8 Supreme
 * vials and an Awakening Catalyst.
 */
public final class Refinery extends Block {
   public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(SoloLeveling.MODID);
   public static final MapCodec<Refinery> CODEC = simpleCodec(Refinery::new);

   public static final DeferredBlock<Refinery> BLOCK = BLOCKS.register("refinery", () -> new Refinery(BlockBehaviour.Properties.of()
      .mapColor(MapColor.COLOR_BLUE).strength(3.5F, 9.0F).requiresCorrectToolForDrops().sound(SoundType.DEEPSLATE_TILES)
      .lightLevel(s -> 7).noOcclusion()));
   public static final DeferredItem<BlockItem> ITEM = ModItems.ITEMS.register("refinery",
      () -> new BlockItem(BLOCK.get(), new Item.Properties().rarity(Rarity.RARE)));

   /** One step: the grade it reaches, the XP levels and vials it costs, whether it takes an Awakening Catalyst, and its chance to fail. */
   public record Step(Rank to, int levels, Supplier<? extends Item> vial, int vials, boolean catalyst, float fail) {
   }

   public static final Step[] STEPS = {
      new Step(Rank.D, 5, ModItems.MANA_VIAL_MINOR, 1, false, 0.0F),
      new Step(Rank.C, 10, ModItems.MANA_VIAL_GREATER, 1, false, 0.20F),
      new Step(Rank.B, 20, ModItems.MANA_VIAL_SUPREME, 1, false, 0.35F),
      new Step(Rank.A, 40, ModItems.MANA_VIAL_SUPREME, 4, false, 0.50F),
      new Step(Rank.S, 100, ModItems.MANA_VIAL_SUPREME, 8, true, 0.80F)};

   /** Silent Gear Expansion's Awakening Catalyst; air without that mod. */
   private static Item catalyst() {
      return net.minecraft.core.registries.BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.parse("sgexpansion:awakening_catalyst"));
   }

   /** The step for a material now at this grade (null = plain); null when the Refinery can't raise it further. */
   public static Step next(Rank current) {
      for (Step step : STEPS) {
         if (current == null || current.ordinal() < step.to.ordinal()) {
            return step;
         }
      }
      return null;
   }

   private static final VoxelShape SHAPE = Shapes.or(box(0, 0, 0, 16, 4, 16), box(3, 4, 3, 13, 11, 13), box(1, 11, 1, 15, 15, 15));

   public Refinery(BlockBehaviour.Properties properties) {
      super(properties);
   }

   @Override
   protected MapCodec<? extends Block> codec() {
      return CODEC;
   }

   @Override
   protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      return SHAPE;
   }

   @Override
   protected ItemInteractionResult useItemOn(ItemStack held, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand,
      BlockHitResult hit) {
      if (!GearGrades.isGradeable(held)) {
         return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
      }
      if (level.isClientSide || !(player instanceof ServerPlayer sp)) {
         return ItemInteractionResult.SUCCESS;
      }
      Step step = next(GearGrades.gradeOf(held));
      if (step == null) {
         Sys.overlay(sp, Component.translatable("refinery.solo_leveling.cap").withColor(0xFFD866));
         return ItemInteractionResult.SUCCESS;
      }
      boolean free = sp.getAbilities().instabuild;
      Item vial = step.vial().get();
      if (!free && (sp.experienceLevel < step.levels() || sp.getInventory().countItem(vial) < step.vials()
         || step.catalyst() && sp.getInventory().countItem(catalyst()) < 1)) {
         Sys.overlay(sp, Component.translatable(step.catalyst() ? "refinery.solo_leveling.cost_catalyst" : "refinery.solo_leveling.cost", step.to().name(), step.levels(),
            step.vials(), vial.getDescription(), Math.round(step.fail() * 100.0F)).withColor(0xFF8A80));
         level.playSound(null, pos, SoundEvents.BEACON_DEACTIVATE, SoundSource.BLOCKS, 0.5F, 1.4F);
         return ItemInteractionResult.SUCCESS;
      }
      if (!free) {
         sp.giveExperienceLevels(-step.levels());
         take(sp, vial, step.vials());
         if (step.catalyst()) {
            take(sp, catalyst(), 1);
         }
      }
      ServerLevel server = (ServerLevel)level;
      double cx = pos.getX() + 0.5, cy = pos.getY() + 1.0, cz = pos.getZ() + 0.5;
      if (sp.getRandom().nextFloat() < step.fail()) {
         server.sendParticles(ParticleTypes.LARGE_SMOKE, cx, cy, cz, 12, 0.2, 0.1, 0.2, 0.02);
         level.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.7F, 0.8F);
         Sys.overlay(sp, Component.translatable("refinery.solo_leveling.failed", step.to().name()).withColor(0xFF8A80));
         return ItemInteractionResult.SUCCESS;
      }
      ItemStack one = held.split(1);
      ItemStack refined = GearGrades.roll(one, step.to(), sp.getRandom());
      Fx.ring(server, cx, cy + 0.02, cz, 0x4FD8FF);
      Fx.shards(server, cx, cy + 0.2, cz, 14, 0.25, 0.4, 0x8FEFFF);
      server.sendParticles(ParticleTypes.END_ROD, cx, cy + 0.3, cz, 10, 0.15, 0.3, 0.15, 0.02);
      level.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.BLOCKS, 1.0F, 1.3F);
      Sys.data(sp).add("refinery.used", 1);
      GearGrades.give(sp, refined);
      return ItemInteractionResult.SUCCESS;
   }

   /** An empty hand: the System says what the Refinery does. */
   @Override
   protected net.minecraft.world.InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
      if (!level.isClientSide && player instanceof ServerPlayer sp) {
         Sys.overlay(sp, Component.translatable("refinery.solo_leveling.hold").withColor(0x9FD8FF));
      }
      return net.minecraft.world.InteractionResult.sidedSuccess(level.isClientSide);
   }

   private static void take(ServerPlayer player, Item item, int count) {
      for (int i = 0; count > 0 && i < player.getInventory().getContainerSize(); i++) {
         ItemStack stack = player.getInventory().getItem(i);
         if (stack.is(item)) {
            int some = Math.min(count, stack.getCount());
            stack.shrink(some);
            count -= some;
         }
      }
   }

   @Override
   public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
      if (random.nextInt(3) == 0) {
         double x = pos.getX() + 0.3 + random.nextDouble() * 0.4, z = pos.getZ() + 0.3 + random.nextDouble() * 0.4;
         level.addParticle(ParticleTypes.END_ROD, x, pos.getY() + 0.97, z, 0.0, 0.015 + random.nextDouble() * 0.01, 0.0);
      }
   }
}
