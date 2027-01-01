package com.huntercampaign.client;

import com.huntercampaign.Campaign;
import com.huntercampaign.chapters.Chapter5Looks;
import com.huntercampaign.people.Folk;
import com.huntercampaign.people.Look;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.model.ArmedModel;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.HumanoidArm;

/** Draws the camp's people with pictures of this chapter's own, and Ivo with a body of his own. Called instead of the people's renderer (Chapter5Client). */
final class Chapter5People extends MobRenderer<Folk, Chapter5People.Body> {
   static final class Body extends HierarchicalModel<Folk> implements ArmedModel {
      private final Look look;
      private final Chapter5Body body;
      private float partial;

      Body(Look look, ModelPart root, List<TessParts.Part> parts) {
         this.look = look;
         this.body = new Chapter5Body(root, parts);
      }

      @Override
      public ModelPart root() {
         return this.body.root;
      }

      @Override
      public void prepareMobModel(Folk one, float walk, float pace, float partial) {
         this.partial = partial;
      }

      @Override
      public void setupAnim(Folk one, float walk, float pace, float age, float headYaw, float headPitch) {
         this.body.reset();
         float rad = (float)(Math.PI / 180.0);
         FolkPose.pose(this.look, one.stance(), one.was(), one.since(this.partial), age, walk, pace, headYaw * rad, headPitch * rad, this.body);
         if (this.look.who.equals("ivo")) {
            this.body.turn("bag", 0.05F + (float)Math.sin(walk * 0.66F) * 0.12F * Math.min(1.0F, pace), 0.0F, 0.08F);
            this.body.turn("towel", -0.05F + (float)Math.sin(walk * 0.66F + 1.0F) * 0.18F * Math.min(1.0F, pace), 0.0F, 0.0F);
            this.body.turn("spoon", 0.08F, 0.06F, 0.0F);
         }
      }

      @Override
      public void translateToHand(HumanoidArm side, PoseStack stack) {
         String s = side == HumanoidArm.RIGHT ? "right" : "left";
         this.body.root.translateAndRotate(stack);
         for (String part : new String[] {"hip", "torso", s + "_arm", s + "_fore"}) {
            this.body.part(part).translateAndRotate(stack);
         }
         stack.translate(0.0F, -0.27F, 0.0F);
      }
   }

   private final Map<String, Body> bodies = new HashMap<>();

   static List<TessParts.Part> parts(String who) {
      return who.equals("ivo") ? Chapter5Parts.ivo().parts() : FolkParts.of(Look.of(who)).parts();
   }

   Chapter5People(EntityRendererProvider.Context context) {
      super(context, new Body(Look.of("ivo"), context.bakeLayer(Chapter5Body.layer("ivo")), parts("ivo")), 0.45F);
      for (String who : Chapter5Looks.EVERY) {
         this.bodies.put(who, new Body(Look.of(who), context.bakeLayer(Chapter5Body.layer(who)), parts(who)));
      }
      this.addLayer(new ItemInHandLayer<>(this, context.getItemInHandRenderer()));
   }

   boolean has(String who) {
      return this.bodies.containsKey(who);
   }

   @Override
   public void render(Folk one, float yaw, float partial, PoseStack stack, MultiBufferSource buffer, int light) {
      this.model = this.bodies.get(one.who());
      this.shadowRadius = 0.45F * (float)one.look().tall;
      super.render(one, yaw, partial, stack, buffer, light);
   }

   @Override
   public ResourceLocation getTextureLocation(Folk one) {
      return Campaign.id("textures/entity/c5/" + one.who().replace("c5_", "") + ".png");
   }

   @Override
   protected void scale(Folk one, PoseStack stack, float partial) {
      float tall = 0.9375F * (float)one.look().tall;
      stack.scale(tall, tall, tall);
   }
}
