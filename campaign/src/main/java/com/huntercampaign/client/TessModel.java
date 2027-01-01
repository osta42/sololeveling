package com.huntercampaign.client;

import com.huntercampaign.Campaign;
import com.huntercampaign.Tess;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.Items;

/** Tess: a person's body, so she walks, swims, climbs, rides and draws a crossbow as the game's people do, with a coat, braid and scarf that swing. */
final class TessModel extends HumanoidModel<Tess> {
   static final ModelLayerLocation LAYER = new ModelLayerLocation(Campaign.id("tess"), "main");
   private final ModelPart braid, scarfTail, skirtRight, skirtLeft, skirtBack, sideRight, sideLeft;

   TessModel(ModelPart root) {
      super(root);
      this.braid = this.head.getChild("braid");
      this.scarfTail = this.body.getChild("scarf_tail");
      this.skirtRight = this.body.getChild("skirt_right");
      this.skirtLeft = this.body.getChild("skirt_left");
      this.skirtBack = this.body.getChild("skirt_back");
      this.sideRight = this.body.getChild("side_right");
      this.sideLeft = this.body.getChild("side_left");
   }

   static LayerDefinition layer() {
      return layer(TessParts.ALL);
   }

   static LayerDefinition layer(java.util.List<TessParts.Part> parts) {
      MeshDefinition mesh = new MeshDefinition();
      Map<String, PartDefinition> made = new HashMap<>();
      made.put("", mesh.getRoot());
      for (TessParts.Part part : parts) {
         TessParts.Box b = part.box();
         made.put(part.name(), made.get(part.parent()).addOrReplaceChild(part.name(),
            CubeListBuilder.create().texOffs(b.u(), b.v()).addBox(b.x(), b.y(), b.z(), b.w(), b.h(), b.d(), new CubeDeformation(b.grow())), PartPose.offset(part.x(), part.y(), part.z())));
      }
      return LayerDefinition.create(mesh, TessParts.W, TessParts.H);
   }

   @Override
   public void setupAnim(Tess tess, float walk, float pace, float age, float headYaw, float headPitch) {
      boolean bow = tess.getMainHandItem().is(Items.CROSSBOW);
      this.rightArmPose = !bow ? ArmPose.ITEM : tess.isUsingItem() ? ArmPose.CROSSBOW_CHARGE : tess.fights() && CrossbowItem.isCharged(tess.getMainHandItem()) ? ArmPose.CROSSBOW_HOLD : ArmPose.ITEM;
      this.leftArmPose = ArmPose.EMPTY;
      super.setupAnim(tess, walk, pace, age, headYaw, headPitch);
      if (this.rightArmPose == ArmPose.ITEM && bow) {
         // carried low, across her
         this.rightArm.xRot = this.rightArm.xRot * 0.4F - 0.25F;
         this.rightArm.zRot += 0.06F;
      }
      if (tess.down()) {
         float breath = Mth.sin(age * 0.12F) * 0.04F;
         this.body.xRot = 0.35F + breath;
         this.head.xRot = 0.55F + breath;
         this.hat.copyFrom(this.head);
         this.rightLeg.xRot = 1.35F;
         this.rightLeg.z = 4.0F;
         this.leftLeg.xRot = -0.95F;
         this.leftLeg.z = 3.0F;
         this.rightArm.xRot = -0.55F;
         this.leftArm.xRot = -1.05F + breath;
         this.leftArm.yRot = 0.55F;
      } else {
         this.rightLeg.z = 0.1F;
         this.leftLeg.z = 0.1F;
      }
      float right = this.rightLeg.xRot, left = this.leftLeg.xRot, sway = Mth.sin(age * 0.07F) * 0.03F, run = Math.min(1.0F, pace);
      this.skirtRight.xRot = Math.min(0.0F, right) - 0.04F - this.body.xRot;
      this.skirtLeft.xRot = Math.min(0.0F, left) - 0.04F - this.body.xRot;
      this.skirtBack.xRot = Math.max(0.0F, Math.max(right, left)) * 0.85F + 0.06F + run * 0.12F + sway;
      this.sideRight.zRot = 0.07F + run * 0.05F;
      this.sideLeft.zRot = -0.07F - run * 0.05F;
      this.sideRight.xRot = right * 0.4F;
      this.sideLeft.xRot = left * 0.4F;
      // the braid hangs down whichever way she looks, and flies a little when she runs
      this.braid.xRot = Math.max(-0.1F, -this.head.xRot * 0.8F) + 0.12F + run * 0.35F + sway;
      this.braid.zRot = Mth.sin(walk * 0.66F) * 0.12F * run + sway;
      this.scarfTail.xRot = -0.05F - run * 0.25F - sway * 2.0F;
      this.scarfTail.zRot = -0.08F + Mth.sin(walk * 0.66F) * 0.1F * run;
   }

   @Override
   public void translateToHand(HumanoidArm side, com.mojang.blaze3d.vertex.PoseStack stack) {
      super.translateToHand(side, stack);
      stack.translate(side == HumanoidArm.RIGHT ? 0.03F : -0.03F, 0.0F, 0.0F); // her arms are three wide, not four
   }
}
