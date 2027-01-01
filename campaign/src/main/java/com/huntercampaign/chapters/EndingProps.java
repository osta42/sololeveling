package com.huntercampaign.chapters;

import com.huntercampaign.places.Spots;
import com.huntercampaign.scenes.Play;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.FloatTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** What people have put down beside them in the scenes of the ending: a lamp that gives light, a blanket, a kettle. The game's own blocks, shown, not set; gone with the scene. */
final class EndingProps {
   private EndingProps() {
   }

   /** A lamp on the floor there, and its light. */
   static void lamp(Play p, Spots.Spot by, double ahead, double side) {
      Vec3 at = show(p, Blocks.LANTERN.defaultBlockState(), by, ahead, side, 1.0F, 1.0F);
      if (at != null) {
         light(p, at, 14);
      }
   }

   /** One's place for a long wait: a blanket, and a kettle on it. */
   static void wait(Play p, Spots.Spot by, double ahead, double side) {
      show(p, Blocks.BROWN_CARPET.defaultBlockState(), by, ahead, side, 1.3F, 0.8F);
      show(p, Blocks.CAULDRON.defaultBlockState(), by, ahead + 0.9, side + 0.1, 0.38F, 0.38F);
      lamp(p, by, ahead + 0.2, side + 1.1);
   }

   /** The same by the lift, where it takes days: 1 to 4, and every time a little more of a home. */
   static void camp(Play p, Spots.Spot by, double ahead, double side, int stage) {
      wait(p, by, ahead, side);
      show(p, Blocks.GRAY_CARPET.defaultBlockState(), by, ahead - 0.45, side - 0.1, 0.75F, 1.6F); // folded, for the one who comes up cold
      show(p, Blocks.BARREL.defaultBlockState(), by, ahead - 0.3, side + 1.9, 0.62F, 0.62F);
      show(p, Blocks.SPRUCE_LOG.defaultBlockState().setValue(net.minecraft.world.level.block.RotatedPillarBlock.AXIS, net.minecraft.core.Direction.Axis.X), by, ahead + 1.25, side + 0.75, 0.55F, 0.16F);
      show(p, Blocks.SPRUCE_LOG.defaultBlockState().setValue(net.minecraft.world.level.block.RotatedPillarBlock.AXIS, net.minecraft.core.Direction.Axis.X), by, ahead + 1.45, side + 0.8, 0.5F, 0.16F);
      if (stage >= 2) {
         show(p, Blocks.CANDLE.defaultBlockState().setValue(net.minecraft.world.level.block.CandleBlock.CANDLES, 2).setValue(net.minecraft.world.level.block.CandleBlock.LIT, true), by, ahead - 0.3, side + 1.9, 0.62, 0.8F, 0.8F);
         show(p, Blocks.FLOWER_POT.defaultBlockState(), by, ahead + 0.75, side - 0.5, 0.5F, 0.5F); // the second cup
      }
      if (stage >= 3) {
         show(p, Blocks.RED_CARPET.defaultBlockState(), by, ahead - 1.2, side + 0.4, 1.1F, 0.8F);
         show(p, Blocks.SPRUCE_TRAPDOOR.defaultBlockState(), by, ahead - 1.0, side + 1.7, 0.8F, 0.8F);
      }
      if (stage >= 4) { // the basket stands ready: they are going home
         show(p, Blocks.COMPOSTER.defaultBlockState(), by, ahead - 1.35, side + 1.2, 0.5F, 0.42F);
         show(p, Blocks.WHITE_CARPET.defaultBlockState(), by, ahead - 1.35, side + 1.2, 0.42, 0.44F, 0.5F);
      }
   }

   /** Where it stands; null if there is no free ground. */
   private static Vec3 show(Play p, BlockState what, Spots.Spot by, double ahead, double side, float wide, float tall) {
      return show(p, what, by, ahead, side, 0.0, wide, tall);
   }

   /** The very place on the floor there; null if it is not free. */
   static Vec3 on(Play p, Spots.Spot by, double ahead, double side) {
      Vec3 about = by.at().add(Vec3.directionFromRotation(0.0F, by.yaw()).scale(ahead)).add(Vec3.directionFromRotation(0.0F, by.yaw() + 90.0F).scale(side));
      Vec3 floor = EndingSpots.free(p.level(), about, 1);
      if (floor == null) {
         return null;
      }
      return BlockPos.containing(floor).equals(BlockPos.containing(about.x, floor.y, about.z)) ? new Vec3(about.x, floor.y, about.z) : floor;
   }

   private static Vec3 show(Play p, BlockState what, Spots.Spot by, double ahead, double side, double up, float wide, float tall) {
      Vec3 at = on(p, by, ahead, side);
      if (at == null) {
         return null;
      }
      at = at.add(0.0, up, 0.0);
      Display.BlockDisplay one = EntityType.BLOCK_DISPLAY.create(p.level());
      CompoundTag tag = new CompoundTag();
      one.saveWithoutId(tag);
      tag.put("block_state", NbtUtils.writeBlockState(what));
      CompoundTag form = new CompoundTag();
      form.put("translation", floats(-wide / 2.0F, 0.0F, -wide / 2.0F));
      form.put("scale", floats(wide, tall, wide));
      form.put("left_rotation", floats(0.0F, 0.0F, 0.0F, 1.0F));
      form.put("right_rotation", floats(0.0F, 0.0F, 0.0F, 1.0F));
      tag.put("transformation", form);
      one.load(tag);
      p.prop(one, at, by.yaw() + 12.0F);
      return at;
   }

   private static ListTag floats(float... all) {
      ListTag list = new ListTag();
      for (float one : all) {
         list.add(FloatTag.valueOf(one));
      }
      return list;
   }

   /** Light without a source, where it is dark and people are to be seen. */
   static void light(Play p, Vec3 at, int strong) {
      ServerLevel level = p.level();
      for (int up = 1; up >= 0; up--) {
         BlockPos on = BlockPos.containing(at).above(up);
         if (level.getBlockState(on).isAir()) {
            level.setBlock(on, Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL, strong), 2);
            EndingBridge.after(p, () -> {
               if (level.getBlockState(on).is(Blocks.LIGHT)) {
                  level.setBlock(on, Blocks.AIR.defaultBlockState(), 2);
               }
            });
            return;
         }
      }
   }

   /** Trodden down where so many stand: grass and ferns, no flowers. */
   static void tread(Play p, String spot, int wide) {
      ServerLevel level = p.level();
      BlockPos mid = BlockPos.containing(p.spot(spot).at());
      for (BlockPos q : BlockPos.betweenClosed(mid.offset(-wide, -3, -wide), mid.offset(wide, 4, wide))) {
         BlockState on = level.getBlockState(q);
         if (q.distSqr(mid) <= wide * wide + 9 && List.of(Blocks.SHORT_GRASS, Blocks.TALL_GRASS, Blocks.FERN, Blocks.LARGE_FERN).contains(on.getBlock())) {
            level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16);
         }
      }
   }
}
