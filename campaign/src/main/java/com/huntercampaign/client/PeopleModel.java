package com.huntercampaign.client;

import com.huntercampaign.Campaign;
import com.huntercampaign.people.Look;
import com.huntercampaign.people.Posed;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.model.ArmedModel;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;

/** One person's body, as {@link FolkParts} builds it from their {@link Look}, moved by {@link FolkPose}. For {@link com.huntercampaign.people.Folk} and for any fighter who is {@link Posed}. */
final class PeopleModel<T extends LivingEntity & Posed> extends HierarchicalModel<T> implements ArmedModel, FolkPose.Body {
   private final Look look;
   private final ModelPart root;
   private final Map<String, ModelPart> parts = new HashMap<>();
   private float partial;

   PeopleModel(Look look, ModelPart root) {
      this.look = look;
      this.root = root;
      for (TessParts.Part part : FolkParts.of(look).parts()) {
         this.parts.put(part.name(), (part.parent().isEmpty() ? root : this.parts.get(part.parent())).getChild(part.name()));
      }
   }

   static ModelLayerLocation layer(String who) {
      return new ModelLayerLocation(Campaign.id("folk/" + who), "main");
   }

   static LayerDefinition build(Look look) {
      FolkParts.Sheet sheet = FolkParts.of(look);
      MeshDefinition mesh = new MeshDefinition();
      Map<String, PartDefinition> made = new HashMap<>();
      made.put("", mesh.getRoot());
      for (TessParts.Part part : sheet.parts()) {
         TessParts.Box b = part.box();
         CubeListBuilder cubes = CubeListBuilder.create();
         if (b != null) {
            cubes.texOffs(b.u(), b.v()).addBox(b.x(), b.y(), b.z(), b.w(), b.h(), b.d(), new CubeDeformation(b.grow()));
         }
         made.put(part.name(), made.get(part.parent()).addOrReplaceChild(part.name(), cubes, PartPose.offset(part.x(), part.y(), part.z())));
      }
      return LayerDefinition.create(mesh, FolkParts.W, sheet.h());
   }

   @Override
   public ModelPart root() {
      return this.root;
   }

   @Override
   public void prepareMobModel(T one, float walk, float pace, float partial) {
      this.partial = partial;
   }

   @Override
   public void setupAnim(T one, float walk, float pace, float age, float headYaw, float headPitch) {
      this.parts.values().forEach(ModelPart::resetPose);
      float rad = (float)(Math.PI / 180.0);
      FolkPose.pose(this.look, one.stance(), one.was(), one.since(this.partial), age, walk, pace, headYaw * rad, headPitch * rad, this);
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

   /** Something of the game's own in the hand (a lantern, a loaf): down the arm, round the elbow. */
   @Override
   public void translateToHand(HumanoidArm side, PoseStack stack) {
      String s = side == HumanoidArm.RIGHT ? "right" : "left";
      this.root.translateAndRotate(stack);
      for (String part : new String[] {"hip", "torso", s + "_arm", s + "_fore"}) {
         this.parts.get(part).translateAndRotate(stack);
      }
      stack.translate(0.0F, -0.27F, 0.0F); // the game counts from the shoulder
   }
}
