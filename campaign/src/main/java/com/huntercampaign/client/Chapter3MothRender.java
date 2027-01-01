package com.huntercampaign.client;

import com.huntercampaign.Campaign;
import com.huntercampaign.chapters.Chapter3Moth;
import com.huntercampaign.chapters.Chapter3Motley;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.stream.Stream;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;

/** A moth in its size, with the wings its hue says. Motley without a hue is hardly there at all. */
final class Chapter3MothRender<T extends Chapter3Moth> extends MobRenderer<T, Chapter3MothModel<T>> {
   private final ResourceLocation[] skins;
   private final float size;

   Chapter3MothRender(EntityRendererProvider.Context context, float size, String... skins) {
      super(context, new Chapter3MothModel<>(context.bakeLayer(Chapter3MothModel.LAYER)), 0.7F * size);
      this.size = size;
      this.skins = Stream.of(skins).map(name -> Campaign.id("textures/entity/c3/" + name + ".png")).toArray(ResourceLocation[]::new);
   }

   private boolean clear(T one) {
      return this.skins.length > 1 && one.hue() == Chapter3Motley.CLEAR && one.act() != Chapter3Parts.DYING && one.act() != Chapter3Parts.FALLEN;
   }

   @Override
   public void render(T one, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
      if (!this.clear(one)) {
         super.render(one, yaw, partial, pose, buffers, light);
         return;
      }
      // the same body, drawn thin as breath on glass
      MultiBufferSource thin = type -> new Thin(buffers.getBuffer(RenderType.entityTranslucent(this.getTextureLocation(one))), one.act() == Chapter3Parts.SWOOP ? 70 : 26);
      super.render(one, yaw, partial, pose, thin, light);
   }

   @Override
   public ResourceLocation getTextureLocation(T one) {
      return this.skins[Math.min(one.hue(), this.skins.length - 1)];
   }

   @Override
   protected void scale(T one, PoseStack pose, float partial) {
      pose.scale(this.size, this.size, this.size);
   }

   @Override
   protected float getShadowRadius(T one) {
      return super.getShadowRadius(one) * (one.act() == Chapter3Parts.PERCH || one.act() == Chapter3Parts.CLOTH ? 0.3F : 1.0F);
   }

   /** Everything that goes through gets this little of a presence. */
   private record Thin(VertexConsumer in, int alpha) implements VertexConsumer {
      @Override
      public VertexConsumer addVertex(float x, float y, float z) {
         this.in.addVertex(x, y, z);
         return this;
      }

      @Override
      public VertexConsumer setColor(int r, int g, int b, int a) {
         this.in.setColor(r, g, b, this.alpha);
         return this;
      }

      @Override
      public VertexConsumer setUv(float u, float v) {
         this.in.setUv(u, v);
         return this;
      }

      @Override
      public VertexConsumer setUv1(int u, int v) {
         this.in.setUv1(u, v);
         return this;
      }

      @Override
      public VertexConsumer setUv2(int u, int v) {
         this.in.setUv2(u, v);
         return this;
      }

      @Override
      public VertexConsumer setNormal(float x, float y, float z) {
         this.in.setNormal(x, y, z);
         return this;
      }
   }
}
