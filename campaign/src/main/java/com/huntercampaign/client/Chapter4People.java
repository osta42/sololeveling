package com.huntercampaign.client;

import com.huntercampaign.Campaign;
import com.huntercampaign.chapters.Chapter4Greer;
import com.huntercampaign.chapters.Chapter4Hand;
import com.huntercampaign.people.Look;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** The people of the yard: the bodies of the people, in clothes of their own; and Greer, who can also lose her hat and her breath. */
final class Chapter4People {
   private Chapter4People() {
   }

   static final class Hands extends MobRenderer<Chapter4Hand, PeopleModel<Chapter4Hand>> {
      private final Map<String, PeopleModel<Chapter4Hand>> bodies = new HashMap<>();
      private final Map<String, ResourceLocation> skins = new HashMap<>();

      Hands(EntityRendererProvider.Context context) {
         super(context, new PeopleModel<>(Look.of("folk1"), context.bakeLayer(PeopleModel.layer("folk1"))), 0.45F);
         Chapter4Hand.BODIES.forEach((who, body) -> {
            this.bodies.put(who, new PeopleModel<>(Look.of(body), context.bakeLayer(PeopleModel.layer(body))));
            this.skins.put(who, Campaign.id("textures/entity/c4/" + who + ".png"));
         });
      }

      private String who(Chapter4Hand one) {
         return this.bodies.containsKey(one.who()) ? one.who() : "hand1";
      }

      @Override
      public void render(Chapter4Hand one, float yaw, float partial, PoseStack stack, MultiBufferSource buffer, int light) {
         if (!one.gone()) {
            this.model = this.bodies.get(this.who(one));
            super.render(one, yaw, partial, stack, buffer, light);
         }
      }

      @Override
      protected float getShadowRadius(Chapter4Hand one) {
         return one.gone() ? 0.0F : super.getShadowRadius(one);
      }

      @Override
      public ResourceLocation getTextureLocation(Chapter4Hand one) {
         return this.skins.get(this.who(one));
      }

      @Override
      protected void scale(Chapter4Hand one, PoseStack stack, float partial) {
         float tall = 0.9375F * (float)Look.of(Chapter4Hand.BODIES.get(this.who(one))).tall;
         stack.scale(tall, tall, tall);
      }
   }

   private static final class GreerModel extends HierarchicalModel<Chapter4Greer> implements FolkPose.Body {
      private static final String[] HAT = {"hat", "brim", "poof", "feather", "hat_cuff", "peak"};
      private final Look look = Look.of("greer");
      private final ModelPart root;
      private final Map<String, ModelPart> parts = new HashMap<>();
      private float partial, spent;

      GreerModel(ModelPart root) {
         this.root = root;
         for (TessParts.Part part : FolkParts.of(this.look).parts()) {
            this.parts.put(part.name(), (part.parent().isEmpty() ? root : this.parts.get(part.parent())).getChild(part.name()));
         }
      }

      @Override
      public ModelPart root() {
         return this.root;
      }

      @Override
      public void prepareMobModel(Chapter4Greer one, float walk, float pace, float partial) {
         this.partial = partial;
      }

      @Override
      public void setupAnim(Chapter4Greer one, float walk, float pace, float age, float headYaw, float headPitch) {
         this.parts.values().forEach(ModelPart::resetPose);
         FolkPose.pose(this.look, one.stance(), one.was(), one.since(this.partial), age, walk, pace, headYaw * Mth.DEG_TO_RAD, headPitch * Mth.DEG_TO_RAD, this);
         for (String part : HAT) {
            if (this.parts.containsKey(part)) {
               this.parts.get(part).visible = this.parts.get(part).visible && !one.hatless();
            }
         }
         if (one.spent()) { // bent over, a hand on her knee, the point of the blade on the floor
            float breath = Mth.sin(age * 0.42F) * 0.07F, a = Mth.clamp(one.since(this.partial) / 6.0F, 0.0F, 1.0F);
            this.show("thing", true);
            this.turn("torso", (0.62F + breath) * a, 0.0F, 0.0F);
            this.turn("head", (-0.12F - breath) * a, 0.0F, 0.0F);
            this.turn("left_arm", -1.05F * a, 0.0F, -0.12F);
            this.turn("left_fore", -0.3F * a, 0.0F, 0.0F);
            this.turn("right_arm", (-0.75F - breath) * a, 0.0F, 0.2F);
            this.turn("right_fore", -0.15F * a, 0.0F, 0.0F);
         }
      }

      @Override
      public void turn(String part, float x, float y, float z) {
         ModelPart p = this.parts.get(part);
         if (p != null) {
            p.setRotation(x, y, z);
         }
      }

      @Override
      public void move(String part, float x, float y, float z) {
         ModelPart p = this.parts.get(part);
         if (p != null) {
            p.x += x;
            p.y += y;
            p.z += z;
         }
      }

      @Override
      public void size(String part, float x, float y, float z) {
         ModelPart p = this.parts.get(part);
         if (p != null) {
            p.xScale = x;
            p.yScale = y;
            p.zScale = z;
         }
      }

      @Override
      public void show(String part, boolean seen) {
         ModelPart p = this.parts.get(part);
         if (p != null) {
            p.visible = seen;
         }
      }
   }

   static final class Greer extends MobRenderer<Chapter4Greer, GreerModel> {
      private static final ResourceLocation SKIN = Campaign.id("textures/entity/folk/greer.png");

      Greer(EntityRendererProvider.Context context) {
         super(context, new GreerModel(context.bakeLayer(PeopleModel.layer("greer"))), 0.45F);
      }

      @Override
      public void render(Chapter4Greer one, float yaw, float partial, PoseStack stack, MultiBufferSource buffer, int light) {
         if (!one.gone()) {
            super.render(one, yaw, partial, stack, buffer, light);
         }
      }

      @Override
      protected float getShadowRadius(Chapter4Greer one) {
         return one.gone() ? 0.0F : super.getShadowRadius(one);
      }

      @Override
      public ResourceLocation getTextureLocation(Chapter4Greer one) {
         return SKIN;
      }

      @Override
      protected void scale(Chapter4Greer one, PoseStack stack, float partial) {
         float tall = 0.9375F * (float)Look.of("greer").tall;
         stack.scale(tall, tall, tall);
      }
   }
}
