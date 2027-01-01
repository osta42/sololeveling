package com.huntercampaign.client;

import com.huntercampaign.Campaign;
import com.huntercampaign.chapters.Chapter5Acts;
import com.huntercampaign.chapters.Chapter5Bird;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/**
 * What answers. In the fog it is not drawn farther than one can see, whatever draws the game's fog (a shader pack may leave it
 * out): it fades out between ten and sixteen blocks. Its throat shines through, and so does all of it for a moment when iron is struck.
 */
final class Chapter5BirdRender extends EntityRenderer<Chapter5Bird> {
   private static final ResourceLocation SKIN = Campaign.id("textures/entity/c5/answers.png"), GLOW = Campaign.id("textures/entity/c5/answers_glow.png");
   private final Chapter5Body body;

   Chapter5BirdRender(EntityRendererProvider.Context context) {
      super(context);
      this.body = new Chapter5Body(context.bakeLayer(Chapter5Body.layer("bird")), Chapter5Parts.bird().parts());
   }

   /** 0 to 1: how lit its throat is now. */
   static float lit(Chapter5Bird he, float partial) {
      float t = Mth.clamp((he.tickCount + partial - he.litSince) / 10.0F, 0.0F, 1.0F);
      return he.lit() ? t : he.litSince < 0 ? 0.0F : 1.0F - t;
   }

   @Override
   public void render(Chapter5Bird he, float yaw, float partial, PoseStack stack, MultiBufferSource buffer, int light) {
      float fog = Chapter5Air.fog(partial);
      double far = Math.sqrt(he.distanceToSqr(Minecraft.getInstance().gameRenderer.getMainCamera().getPosition().subtract(0.0, 3.0, 0.0)));
      float seen = fog < 0.05F ? 1.0F : Mth.lerp(Mth.clamp(fog * 1.4F, 0.0F, 1.0F), 1.0F, Mth.clamp((float)(17.0 - far) / 5.0F, 0.0F, 1.0F));
      float shown = Mth.clamp(1.0F - (he.tickCount + partial - he.shownAt - 8.0F) / 18.0F, 0.0F, 1.0F), lit = lit(he, partial);
      if (he.act() == Chapter5Acts.ABOVE) {
         seen = Math.min(seen, Mth.clamp(he.since(partial) / 14.0F, 0.0F, 0.85F));
      }
      this.shadowRadius = seen > 0.4F ? 2.2F : 0.0F;
      if (seen < 0.02F && shown < 0.02F && lit < 0.02F) {
         return;
      }
      float age = he.tickCount + partial, pace = Math.min(1.0F, he.walkAnimation.speed(partial)), walk = he.walkAnimation.position(partial) * 0.35F;
      stack.pushPose();
      stack.mulPose(Axis.YP.rotationDegrees(180.0F - Mth.rotLerp(partial, he.yBodyRotO, he.yBodyRot)));
      float scale = Chapter5Bird.SCALE;
      stack.scale(-scale, -scale, scale);
      stack.translate(0.0F, -1.5F, 0.0F);
      this.body.reset();
      Chapter5Pose.pose(he.act(), he.since(partial), age, walk, pace, lit, he.belled(), this.body);
      if (seen > 0.02F) {
         int hurt = OverlayTexture.pack(0.0F, he.hurtTime > 0);
         RenderType type = seen > 0.98F ? RenderType.entityCutoutNoCull(SKIN) : RenderType.entityTranslucent(SKIN);
         this.body.draw(stack, buffer.getBuffer(type), light, hurt, (int)(seen * 255) << 24 | 0xFFFFFF);
      }
      if (shown > 0.02F) {
         // struck iron: its whole shape stands in the fog as light
         int s = (int)(200 * shown);
         this.body.draw(stack, buffer.getBuffer(RenderType.eyes(SKIN)), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0xFF000000 | s << 16 | (int)(s * 0.95F) << 8 | (int)(s * 0.75F));
      }
      if (lit > 0.02F || seen > 0.5F) {
         int s = (int)(255 * Math.max(lit, seen > 0.5F ? 0.12F : 0.0F));
         this.body.draw(stack, buffer.getBuffer(RenderType.eyes(GLOW)), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0xFF000000 | s << 16 | s << 8 | s);
      }
      stack.popPose();
   }

   @Override
   public ResourceLocation getTextureLocation(Chapter5Bird he) {
      return SKIN;
   }
}
