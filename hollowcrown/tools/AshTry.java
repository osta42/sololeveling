package com.hollowcrown;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

/**
 * How the Greywaste's loose ash behaves in the game: piling up, drops, the shovel, being built over, monsters appearing on
 * it, falling away. Runs once when a world starts and logs [ash try] lines, ok or WRONG. Not part of the mod: copy it to
 * hollowcrown/src/main/java/com/hollowcrown/, run, take it out again. The commands are in docs/overhaul/outer/ash-ground.md.
 */
@EventBusSubscriber(modid = HollowCrown.MODID)
public final class AshTry {
   @SubscribeEvent
   public static void run(ServerStartedEvent e) {
      try {
         go(e.getServer().overworld());
      } catch (Throwable t) {
         HollowCrown.LOG.error("[ash try] FAILED", t);
      }
   }

   static void say(String what, boolean ok, Object got) {
      HollowCrown.LOG.info("[ash try] {} {}: {}", ok ? "ok" : "WRONG", what, got);
   }

   static void go(ServerLevel l) {
      BlockPos p = l.getSharedSpawnPos().atY(250), up = p.above();
      var player = net.neoforged.neoforge.common.util.FakePlayerFactory.getMinecraft(l);
      for (var b : new Block[] {AshLayers.ASH.get(), AshLayers.CINDER.get(), AshLayers.PALE.get()}) {
         BlockState s = b.defaultBlockState();
         l.setBlockAndUpdate(p, Blocks.STONE.defaultBlockState());
         l.setBlockAndUpdate(up, Blocks.AIR.defaultBlockState());
         ItemStack hand = new ItemStack(b, 64);
         StringBuilder heights = new StringBuilder();
         for (int i = 0; i < 8; i++) {
            BlockPos on = i == 0 ? p : up;
            hand.useOn(new UseOnContext(l, player, InteractionHand.MAIN_HAND, hand, new BlockHitResult(Vec3.atCenterOf(on), Direction.UP, on, false)));
            BlockState now = l.getBlockState(up);
            heights.append(now.is(b) ? now.getValue(SnowLayerBlock.LAYERS).intValue() : -1).append(' ');
         }
         say(b + " piles up by hand", heights.toString().equals("1 2 3 4 5 6 7 8 "), heights);
         StringBuilder drops = new StringBuilder();
         for (int n = 1; n <= 8; n++) {
            for (ItemStack d : Block.getDrops(s.setValue(SnowLayerBlock.LAYERS, n), l, up, null)) {
               drops.append(d.is(b.asItem()) ? d.getCount() : -1).append(' ');
            }
         }
         say("drops one a layer", drops.toString().equals("1 2 3 4 5 6 7 8 "), drops);
         float hits = new ItemStack(Items.IRON_SHOVEL).getDestroySpeed(s);
         say("a shovel digs it fast", hits > 1, hits);
         l.setBlockAndUpdate(up, s.setValue(SnowLayerBlock.LAYERS, 5));
         ItemStack stone = new ItemStack(Items.COBBLESTONE, 4);
         stone.useOn(new UseOnContext(l, player, InteractionHand.MAIN_HAND, stone, new BlockHitResult(Vec3.atCenterOf(up), Direction.UP, up, false)));
         say("a block set on 5 layers takes their place", l.getBlockState(up).is(Blocks.COBBLESTONE), l.getBlockState(up));
         boolean stands = net.minecraft.world.entity.SpawnPlacementTypes.ON_GROUND.isSpawnPositionOk(l, up.above(), EntityType.ZOMBIE);
         l.setBlockAndUpdate(up, s.setValue(SnowLayerBlock.LAYERS, 5));
         say("a zombie may appear on 5 layers", net.minecraft.world.entity.SpawnPlacementTypes.ON_GROUND.isSpawnPositionOk(l, up.above(), EntityType.ZOMBIE), stands);
         l.setBlockAndUpdate(p, Blocks.AIR.defaultBlockState());
         say("goes when the block below goes", l.getBlockState(up).isAir(), l.getBlockState(up));
      }
      l.setBlockAndUpdate(up, Blocks.AIR.defaultBlockState());
      say("pale ash drops itself", Block.getDrops(AshLayers.PALE_ASH.get().defaultBlockState(), l, up, null).toString().contains("pale_ash"), Block.getDrops(AshLayers.PALE_ASH.get().defaultBlockState(), l, up, null));
   }
}
