package com.sololeveling;

import com.mojang.math.Transformation;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/** The block a thrower has in its hands: only a picture (the game's own block display). Never saved, and gone when its bearer is. */
final class JobPickHands extends Display.BlockDisplay {
   private final Mob bearer;
   final BlockState what;
   final float size;

   JobPickHands(ServerLevel level, Mob bearer, BlockState what, float size, Vec3 at) {
      super(EntityType.BLOCK_DISPLAY, level);
      this.bearer = bearer;
      this.what = what;
      this.size = size;
      CompoundTag tag = new CompoundTag();
      tag.put("block_state", NbtUtils.writeBlockState(what));
      // its own point is the middle of the block
      tag.put("transformation", Transformation.EXTENDED_CODEC.encodeStart(NbtOps.INSTANCE,
         new Transformation(new Vector3f(-size / 2, -size / 2, -size / 2), null, new Vector3f(size, size, size), null)).getOrThrow());
      tag.putInt("teleport_duration", 3);
      this.readAdditionalSaveData(tag);
      this.setPos(at);
      this.setYRot(bearer.getYRot());
      level.addFreshEntity(this);
   }

   void carry(Vec3 at, float yaw) {
      this.setPos(at);
      this.setYRot(yaw);
   }

   @Override
   public void tick() {
      super.tick();
      if (!this.level().isClientSide && (!this.bearer.isAlive() || this.bearer.isRemoved() || this.tickCount > 100)) {
         this.discard();
      }
   }

   @Override
   public boolean shouldBeSaved() {
      return false;
   }
}
