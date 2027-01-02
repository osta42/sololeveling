package com.huntercampaign.client;

import com.huntercampaign.Campaign;
import com.huntercampaign.Ruddock;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** Ruddock: he walks as people do, and every blow of his is a pose that can be read before it lands. */
final class RuddockModel extends HumanoidModel<Ruddock> {
   static final ModelLayerLocation LAYER = new ModelLayerLocation(Campaign.id("ruddock"), "main");
   private final ModelPart handle, tallies, skirtRight, skirtLeft, skirtBack, sideRight, sideLeft;
   private float partial;

   RuddockModel(ModelPart root) {
      super(root);
      this.handle = this.rightArm.getChild("handle");
      this.tallies = this.body.getChild("tallies");
      this.skirtRight = this.body.getChild("skirt_right");
      this.skirtLeft = this.body.getChild("skirt_left");
      this.skirtBack = this.body.getChild("skirt_back");
      this.sideRight = this.body.getChild("side_right");
      this.sideLeft = this.body.getChild("side_left");
   }

   @Override
   public void prepareMobModel(Ruddock he, float walk, float pace, float partial) {
      super.prepareMobModel(he, walk, pace, partial);
      this.partial = partial;
   }

   private static float ease(float t) {
      t = Mth.clamp(t, 0.0F, 1.0F);
      return t * t * (3.0F - 2.0F * t);
   }

   @Override
   public void setupAnim(Ruddock he, float walk, float pace, float age, float headYaw, float headPitch) {
      this.rightArmPose = ArmPose.EMPTY;
      this.leftArmPose = ArmPose.EMPTY;
      super.setupAnim(he, walk, pace, age, headYaw, headPitch);
      float t = he.since(this.partial), breath = Mth.sin(age * 0.08F) * 0.03F;
      this.body.xRot = 0.05F;
      this.body.yRot = 0.0F;
      this.rightLeg.z = 0.1F;
      this.leftLeg.z = 0.1F;
      this.rightArm.xRot = this.rightArm.xRot * 0.5F - 0.1F;
      this.rightArm.zRot += 0.08F;
      this.leftArm.xRot = this.leftArm.xRot * 0.7F;
      this.handle.xRot = 0.55F;
      float cape = 0.0F;
      switch (he.act()) {
         case Ruddock.WIND -> {
            // sinks, turns away, the blade drawn back behind the hip
            float a = ease(t / 8.0F);
            this.body.xRot = 0.05F + 0.4F * a;
            this.body.yRot = -0.55F * a;
            this.rightArm.xRot = Mth.lerp(a, this.rightArm.xRot, 1.05F);
            this.rightArm.zRot = 0.35F * a;
            this.leftArm.xRot = Mth.lerp(a, this.leftArm.xRot, -1.2F);
            this.leftArm.yRot = 0.35F * a;
            this.rightLeg.xRot = 0.65F * a;
            this.leftLeg.xRot = -0.6F * a;
            this.handle.xRot = Mth.lerp(a, 0.55F, -0.3F);
         }
         case Ruddock.DASH -> {
            float a = ease(t / 3.0F);
            this.body.xRot = 0.55F;
            this.body.yRot = Mth.lerp(a, -0.55F, 0.5F);
            this.rightArm.xRot = Mth.lerp(a, 1.05F, -1.5F);
            this.rightArm.yRot = Mth.lerp(a, 0.0F, -0.35F);
            this.leftArm.xRot = 0.9F;
            this.leftLeg.xRot = 0.95F;
            this.rightLeg.xRot = -0.85F;
            this.handle.xRot = Mth.lerp(a, -0.3F, 1.35F);
            cape = 1.0F;
         }
         case Ruddock.CUT, Ruddock.BACKCUT -> {
            boolean first = he.act() == Ruddock.CUT;
            float up = ease(t / 7.0F), down = ease((t - Ruddock.CUT_AT + 2.0F) / 3.0F), side = first ? 1.0F : -1.0F;
            this.rightArm.xRot = Mth.lerp(down, Mth.lerp(up, this.rightArm.xRot, first ? -2.3F : -1.2F), first ? -0.7F : -1.7F);
            this.rightArm.yRot = Mth.lerp(down, 0.55F * up * side, -0.75F * side);
            this.body.yRot = Mth.lerp(down, 0.35F * up * side, -0.4F * side);
            this.body.xRot = 0.05F + 0.25F * down;
            this.leftLeg.xRot = Mth.lerp(down, this.leftLeg.xRot, -0.45F);
            this.rightLeg.xRot = Mth.lerp(down, this.rightLeg.xRot, 0.4F);
            this.handle.xRot = 1.2F;
         }
         case Ruddock.BLOW -> {
            // no sign at all: one tick he stands, the next it has happened
            float hit = ease((t - 4.0F) / 2.0F), rest = ease((t - 20.0F) / 14.0F);
            this.rightArm.xRot = Mth.lerp(rest, -1.55F * hit, this.rightArm.xRot);
            this.body.yRot = 0.5F * hit * (1.0F - rest);
            this.body.xRot = 0.05F + 0.3F * hit * (1.0F - rest);
            this.handle.xRot = Mth.lerp(rest, 1.35F, 0.55F);
         }
         case Ruddock.ROPE -> {
            float up = ease(t / 9.0F), cut = ease((t - 12.0F) / 3.0F);
            this.rightArm.xRot = Mth.lerp(cut, -2.9F * up, -1.6F);
            this.rightArm.zRot = 0.5F * up * (1.0F - cut);
            this.head.xRot = -0.5F * up * (1.0F - cut);
            this.handle.xRot = 1.3F;
         }
         case Ruddock.READ -> {
            // beside his left shoulder, where nothing is
            float a = ease(t / 6.0F) * (1.0F - ease((t - 30.0F) / 6.0F));
            this.head.yRot = Mth.lerp(a, this.head.yRot, 0.85F);
            this.head.xRot = Mth.lerp(a, this.head.xRot, 0.12F);
            this.leftArm.xRot = Mth.lerp(a, this.leftArm.xRot, -0.95F);
            this.leftArm.yRot = -0.5F * a;
         }
         case Ruddock.OPEN -> {
            float a = ease(t / 6.0F), heave = Mth.sin(age * 0.45F) * 0.08F;
            this.body.xRot = 0.05F + 0.5F * a + heave;
            this.head.yRot = Mth.lerp(a, this.head.yRot, 0.8F + Mth.sin(age * 0.3F) * 0.15F);
            this.rightArm.xRot = -0.35F + heave;
            this.rightArm.zRot = 0.25F;
            this.leftArm.xRot = -0.75F * a + heave;
            this.leftArm.yRot = 0.3F;
            this.handle.xRot = 0.1F;
         }
         case Ruddock.REEL -> {
            float a = ease(t / 3.0F);
            this.body.xRot = 0.05F - 0.35F * a;
            this.head.xRot = -0.35F * a;
            this.rightArm.xRot = -0.6F * a;
            this.rightArm.zRot = 1.35F * a;
            this.leftArm.zRot = -0.9F * a;
            this.rightLeg.xRot = 0.45F * a;
            this.leftLeg.xRot = -0.3F * a;
            this.handle.xRot = 0.0F;
         }
         case Ruddock.KNEEL -> {
            float a = ease(t / 14.0F);
            this.body.xRot = 0.3F * a + breath;
            this.head.xRot = 0.6F * a + breath;
            this.head.yRot *= 1.0F - a;
            this.rightLeg.xRot = 1.5F * a;
            this.leftLeg.xRot = 1.5F * a;
            this.rightLeg.z = this.leftLeg.z = 0.1F + 2.6F * a;
            this.rightArm.xRot = -0.35F * a;
            this.leftArm.xRot = -0.35F * a;
            this.handle.visible = a < 0.6F; // he has let it fall
         }
         default -> {
         }
      }
      if (he.act() != Ruddock.KNEEL) {
         this.handle.visible = true;
      }
      this.hat.copyFrom(this.head);
      // he bends at the hips, not at the neck: the back leans out over legs that stay where they are
      float lean = Mth.sin(this.body.xRot), twist = this.body.yRot, down = 12.0F * (1.0F - Mth.cos(this.body.xRot)), out = -12.0F * lean;
      this.body.y = down;
      this.body.z = out;
      this.head.y = this.hat.y = down;
      this.head.z = this.hat.z = out;
      this.rightArm.y = this.leftArm.y = 2.0F + down;
      this.rightArm.x = -5.0F * Mth.cos(twist);
      this.leftArm.x = 5.0F * Mth.cos(twist);
      this.rightArm.z = out + 5.0F * Mth.sin(twist);
      this.leftArm.z = out - 5.0F * Mth.sin(twist);
      float right = this.rightLeg.xRot, left = this.leftLeg.xRot, sway = Mth.sin(age * 0.06F) * 0.03F, run = Math.min(1.0F, pace);
      this.skirtRight.xRot = Math.min(0.0F, right) - 0.04F - this.body.xRot;
      this.skirtLeft.xRot = Math.min(0.0F, left) - 0.04F - this.body.xRot;
      this.skirtBack.xRot = Math.max(0.0F, Math.max(right, left)) * 0.8F + 0.05F + run * 0.15F + sway + cape * 0.5F - Math.max(0.0F, lean) * 0.4F;
      this.sideRight.xRot = right * 0.4F - this.body.xRot * 0.5F;
      this.sideLeft.xRot = left * 0.4F - this.body.xRot * 0.5F;
      this.sideRight.zRot = 0.06F + run * 0.05F;
      this.sideLeft.zRot = -0.06F - run * 0.05F;
      this.tallies.xRot = -0.05F - this.body.xRot + Math.min(0.0F, right) * 0.9F + sway;
      this.tallies.zRot = Mth.sin(walk * 0.66F) * 0.15F * run;
   }

   /** Draws him. */
   static final class Render extends HumanoidMobRenderer<Ruddock, RuddockModel> {
      private static final ResourceLocation SKIN = Campaign.id("textures/entity/ruddock.png");

      Render(EntityRendererProvider.Context context) {
         super(context, new RuddockModel(context.bakeLayer(LAYER)), 0.48F);
      }

      @Override
      public ResourceLocation getTextureLocation(Ruddock he) {
         return SKIN;
      }

      @Override
      protected void scale(Ruddock he, com.mojang.blaze3d.vertex.PoseStack stack, float partial) {
         stack.scale(0.9375F, 0.9375F, 0.9375F);
         if (he.act() == Ruddock.KNEEL) {
            stack.translate(0.0F, 0.55F * ease(he.since(partial) / 14.0F), 0.0F);
         }
      }
   }
}
