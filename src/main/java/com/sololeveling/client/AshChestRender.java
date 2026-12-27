package com.sololeveling.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.sololeveling.AshChest;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.block.Blocks;

/** The game's own chest, drawn where a Lord fell: {@link AshChest} is no block. */
final class AshChestRender extends EntityRenderer<AshChest> {
   AshChestRender(EntityRendererProvider.Context context) {
      super(context);
      this.shadowRadius = 0.5F;
   }

   @Override
   public ResourceLocation getTextureLocation(AshChest chest) {
      return InventoryMenu.BLOCK_ATLAS;
   }

   @Override
   public void render(AshChest chest, float yaw, float partial, PoseStack stack, MultiBufferSource buffers, int light) {
      stack.pushPose();
      stack.mulPose(Axis.YP.rotationDegrees(-chest.getYRot()));
      stack.translate(-0.5, 0.0, -0.5);
      Minecraft.getInstance().getBlockRenderer().renderSingleBlock(Blocks.CHEST.defaultBlockState(), stack, buffers, light, OverlayTexture.NO_OVERLAY);
      stack.popPose();
      super.render(chest, yaw, partial, stack, buffers, light);
   }
}
