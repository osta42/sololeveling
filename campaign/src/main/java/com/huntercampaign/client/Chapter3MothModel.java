package com.huntercampaign.client;

import com.huntercampaign.Campaign;
import com.huntercampaign.chapters.Chapter3Moth;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.Mth;

/** The body of every moth, as {@link Chapter3Parts} has it. */
final class Chapter3MothModel<T extends Chapter3Moth> extends HierarchicalModel<T> implements FolkPose.Body {
   static final ModelLayerLocation LAYER = new ModelLayerLocation(Campaign.id("chapter3_moth"), "main");
   private final ModelPart root;
   private final Map<String, ModelPart> parts = new HashMap<>();
   private float partial;

   Chapter3MothModel(ModelPart root) {
      super(RenderType::entityCutoutNoCull);
      this.root = root;
      for (TessParts.Part part : Chapter3Parts.MOTH) {
         this.parts.put(part.name(), (part.parent().isEmpty() ? root : this.parts.get(part.parent())).getChild(part.name()));
      }
   }

   static LayerDefinition build() {
      MeshDefinition mesh = new MeshDefinition();
      Map<String, PartDefinition> made = new HashMap<>();
      made.put("", mesh.getRoot());
      for (TessParts.Part part : Chapter3Parts.MOTH) {
         TessParts.Box b = part.box();
         made.put(part.name(), made.get(part.parent()).addOrReplaceChild(part.name(),
            CubeListBuilder.create().texOffs(b.u(), b.v()).addBox(b.x(), b.y(), b.z(), b.w(), b.h(), b.d(), new CubeDeformation(b.grow())), PartPose.offset(part.x(), part.y(), part.z())));
      }
      return LayerDefinition.create(mesh, Chapter3Parts.W, Chapter3Parts.H);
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
      float down = one.act() == Chapter3Parts.SWOOP ? (float)Mth.clamp((one.yo - one.getY()) * 1.4, -0.7, 0.7) : 0.0F;
      Chapter3Parts.pose(this, one.act(), one.since(this.partial), age, one.big(), down);
   }

   @Override
   public void turn(String part, float x, float y, float z) {
      this.parts.get(part).setRotation(x, y, z);
   }

   @Override
   public void move(String part, float x, float y, float z) {
      ModelPart p = this.parts.get(part);
      p.x += x;
      p.y += y;
      p.z += z;
   }

   @Override
   public void size(String part, float x, float y, float z) {
      ModelPart p = this.parts.get(part);
      p.xScale = x;
      p.yScale = y;
      p.zScale = z;
   }

   @Override
   public void show(String part, boolean seen) {
      this.parts.get(part).visible = seen;
   }
}
