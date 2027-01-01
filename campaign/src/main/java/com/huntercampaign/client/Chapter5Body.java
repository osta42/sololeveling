package com.huntercampaign.client;

import com.huntercampaign.Campaign;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** A body made of a list of parts, moved by name: for what chapter 5 draws itself. */
final class Chapter5Body implements FolkPose.Body {
   final ModelPart root;
   private final Map<String, ModelPart> parts = new HashMap<>();

   Chapter5Body(ModelPart root, List<TessParts.Part> parts) {
      this.root = root;
      for (TessParts.Part part : parts) {
         this.parts.put(part.name(), (part.parent().isEmpty() ? root : this.parts.get(part.parent())).getChild(part.name()));
      }
   }

   static ModelLayerLocation layer(String who) {
      return new ModelLayerLocation(Campaign.id("c5/" + who), "main");
   }

   static LayerDefinition build(List<TessParts.Part> parts, int w, int h) {
      MeshDefinition mesh = new MeshDefinition();
      Map<String, PartDefinition> made = new HashMap<>();
      made.put("", mesh.getRoot());
      for (TessParts.Part part : parts) {
         TessParts.Box b = part.box();
         CubeListBuilder cubes = CubeListBuilder.create();
         if (b != null) {
            cubes.texOffs(b.u(), b.v()).addBox(b.x(), b.y(), b.z(), b.w(), b.h(), b.d(), new CubeDeformation(b.grow()));
         }
         made.put(part.name(), made.get(part.parent()).addOrReplaceChild(part.name(), cubes, PartPose.offset(part.x(), part.y(), part.z())));
      }
      return LayerDefinition.create(mesh, w, h);
   }

   void reset() {
      this.parts.values().forEach(part -> {
         part.resetPose();
         part.visible = true;
      });
   }

   void draw(PoseStack stack, VertexConsumer to, int light, int overlay, int color) {
      this.root.render(stack, to, light, overlay, color);
   }

   ModelPart part(String name) {
      return this.parts.get(name);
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
