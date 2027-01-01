package com.huntercampaign.client;

import com.huntercampaign.Campaign;
import com.huntercampaign.Tess;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;

final class TessRender extends HumanoidMobRenderer<Tess, TessModel> {
   private static final ResourceLocation SKIN = Campaign.id("textures/entity/tess.png");

   TessRender(EntityRendererProvider.Context context) {
      super(context, new TessModel(context.bakeLayer(TessModel.LAYER)), 0.45F);
   }

   @Override
   public ResourceLocation getTextureLocation(Tess tess) {
      return SKIN;
   }

   @Override
   protected void scale(Tess tess, PoseStack stack, float partial) {
      stack.scale(0.9375F, 0.9375F, 0.9375F); // as the game's own players
      if (tess.down()) {
         stack.translate(0.0F, 0.42F, 0.0F);
      }
   }
}
