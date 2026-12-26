package com.sololeveling.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.sololeveling.Hurled;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;

/** A thrown block, tumbling. */
final class HurledRender extends EntityRenderer<Hurled> {
   private final BlockRenderDispatcher blocks;

   HurledRender(EntityRendererProvider.Context context) {
      super(context);
      this.blocks = context.getBlockRenderDispatcher();
      this.shadowRadius = 0.4F;
   }

   @Override
   public void render(Hurled thing, float yaw, float partial, PoseStack stack, MultiBufferSource buffers, int light) {
      float turn = (thing.tickCount + partial) * 17.0F, size = thing.size();
      stack.pushPose();
      stack.translate(0.0F, 0.4F, 0.0F);
      stack.mulPose(Axis.YP.rotationDegrees(turn * 0.6F));
      stack.mulPose(Axis.XP.rotationDegrees(turn));
      stack.scale(size, size, size);
      stack.translate(-0.5F, -0.5F, -0.5F);
      this.blocks.renderSingleBlock(thing.what(), stack, buffers, light, OverlayTexture.NO_OVERLAY);
      stack.popPose();
      super.render(thing, yaw, partial, stack, buffers, light);
   }

   @Override
   public ResourceLocation getTextureLocation(Hurled thing) {
      return InventoryMenu.BLOCK_ATLAS;
   }
}
