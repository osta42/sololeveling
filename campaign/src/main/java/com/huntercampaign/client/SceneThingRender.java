package com.huntercampaign.client;

import com.huntercampaign.scenes.Thing;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.sololeveling.client.Ui;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ShieldItem;
import org.joml.Matrix4f;

/** A thing of a scene: it lies as such a thing lies, and its name stands over it while the hunter looks at it. */
final class SceneThingRender extends EntityRenderer<Thing> {
   SceneThingRender(EntityRendererProvider.Context context) {
      super(context);
   }

   @Override
   public ResourceLocation getTextureLocation(Thing thing) {
      return TextureAtlas.LOCATION_BLOCKS;
   }

   @Override
   public void render(Thing thing, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
      boolean aimed = Minecraft.getInstance().crosshairPickEntity == thing;
      if (thing.how() == Thing.SACK) {
         pose.pushPose();
         pose.mulPose(Axis.YP.rotationDegrees(-yaw));
         pose.scale(1.35F, 1.35F, 1.35F);
         boolean lies = thing.getId() % 3 != 0;
         SceneWagonRender.sack(Minecraft.getInstance().getBlockRenderer(), pose, buffers, aimed ? 0xF000F0 : light, lies ? 0.25 : 0.0, lies ? 0.17 : 0.0, 0.0, 0.0F, lies ? 84.0F : 5.0F);
         pose.popPose();
      } else if (thing.how() != Thing.HIDDEN && !thing.item().isEmpty()) {
         pose.pushPose();
         pose.mulPose(Axis.YP.rotationDegrees(-yaw));
         ItemDisplayContext how = ItemDisplayContext.FIXED;
         switch (thing.how()) {
            case Thing.FLAT -> {
               pose.translate(0.0F, 0.045F, 0.0F);
               pose.mulPose(Axis.XP.rotationDegrees(90.0F));
               if (thing.item().getItem() instanceof ShieldItem) {
                  pose.translate(0.0F, 0.0F, -0.08F);
               }
               pose.scale(1.05F, 1.05F, 1.05F);
            }
            case Thing.LEANS -> {
               pose.translate(0.0F, 0.32F, 0.0F);
               pose.mulPose(Axis.XP.rotationDegrees(-18.0F));
               pose.scale(0.75F, 0.75F, 0.75F);
            }
            default -> {
               // a block lying as it fell, sunk a little where the ground is soft
               pose.translate(0.0F, 0.26F, 0.0F);
               pose.mulPose(Axis.ZP.rotationDegrees(7.0F));
               pose.scale(1.15F, 0.95F, 1.5F);
            }
         }
         Minecraft.getInstance().getItemRenderer().renderStatic(thing.item(), how, aimed ? 0xF000F0 : light, OverlayTexture.NO_OVERLAY, pose, buffers, thing.level(), thing.getId());
         pose.popPose();
      }
      if (aimed && !thing.label().isEmpty() && Minecraft.getInstance().screen == null) {
         pose.pushPose();
         pose.translate(0.0F, 0.85F, 0.0F);
         pose.mulPose(this.entityRenderDispatcher.cameraOrientation());
         pose.scale(0.02F, -0.02F, 0.02F);
         Matrix4f at = pose.last().pose();
         Component name = Component.literal(thing.label());
         float x = -this.getFont().width(name) / 2.0F;
         this.getFont().drawInBatch(name, x, 0.0F, Ui.TEXT, false, at, buffers, net.minecraft.client.gui.Font.DisplayMode.NORMAL, 0xB0061226, 0xF000F0);
         pose.popPose();
      }
   }
}
