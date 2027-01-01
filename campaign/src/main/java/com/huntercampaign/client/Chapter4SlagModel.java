package com.huntercampaign.client;

import com.huntercampaign.Campaign;
import com.huntercampaign.chapters.Chapter4Slag;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** Walking slag: plates on a hot core. Cold they are shut; hot they stand open and one sees in. */
final class Chapter4SlagModel<T extends Chapter4Slag> extends HierarchicalModel<T> {
   private final ModelPart root;
   private final Map<String, ModelPart> parts = new HashMap<>();
   private final boolean big;
   private float partial;

   Chapter4SlagModel(ModelPart root, Chapter4Parts.Sheet sheet) {
      this.root = root;
      this.big = sheet == Chapter4Parts.SLAGBACK;
      for (TessParts.Part part : sheet.parts) {
         this.parts.put(part.name(), (part.parent().isEmpty() ? root : this.parts.get(part.parent())).getChild(part.name()));
      }
   }

   static ModelLayerLocation at(String name) {
      return new ModelLayerLocation(Campaign.id("c4_" + name), "main");
   }

   static LayerDefinition layer(Chapter4Parts.Sheet sheet) {
      MeshDefinition mesh = new MeshDefinition();
      Map<String, PartDefinition> made = new HashMap<>();
      made.put("", mesh.getRoot());
      for (TessParts.Part part : sheet.parts) {
         TessParts.Box b = part.box();
         made.put(part.name(), made.get(part.parent()).addOrReplaceChild(part.name(), CubeListBuilder.create().texOffs(b.u(), b.v()).addBox(b.x(), b.y(), b.z(), b.w(), b.h(), b.d()), PartPose.offset(part.x(), part.y(), part.z())));
      }
      return LayerDefinition.create(mesh, sheet.w, sheet.h);
   }

   @Override
   public ModelPart root() {
      return this.root;
   }

   @Override
   public void prepareMobModel(T one, float walk, float pace, float partial) {
      this.partial = partial;
   }

   private ModelPart p(String name) {
      return this.parts.get(name);
   }

   private static float ease(float t) {
      t = Mth.clamp(t, 0.0F, 1.0F);
      return t * t * (3.0F - 2.0F * t);
   }

   @Override
   public void setupAnim(T one, float walk, float pace, float age, float headYaw, float headPitch) {
      this.parts.values().forEach(ModelPart::resetPose);
      float t = one.since(this.partial);
      if (this.big) {
         this.big(one.act(), t, walk, pace, age, headYaw);
      } else {
         this.small(one.act(), t, walk, pace, age);
      }
   }

   private void small(int act, float t, float walk, float pace, float age) {
      float open = 0.0F, sink = 0.0F, tuck = 0.0F, tip = 0.0F;
      switch (act) {
         case Chapter4Slag.SLEEP -> {
            sink = 5.0F;
            tuck = 1.0F;
         }
         case Chapter4Slag.RISE -> {
            sink = 5.0F * (1.0F - ease(t / 14.0F));
            tuck = 1.0F - ease(t / 14.0F);
         }
         case Chapter4Slag.GLOW -> {
            float a = ease(t / 14.0F);
            sink = 3.0F * a;
            open = 0.35F * a;
            tip = 0.25F * a;
            p("core").x += Mth.sin(age * 2.6F) * 0.35F * a;
         }
         case Chapter4Slag.LEAP -> {
            open = 0.5F;
            tip = -0.35F;
            sink = -1.0F;
         }
         case Chapter4Slag.SOFT -> {
            float in = ease(t / 4.0F), out = 1.0F - ease((t - 30.0F) / 12.0F);
            open = in * out;
            sink = 3.5F * in * out;
         }
         case Chapter4Slag.CRACKED -> {
            open = 1.9F * ease(t / 3.0F);
            sink = 4.0F * ease(t / 4.0F);
            p("core").zRot = 0.18F * ease(t / 4.0F);
         }
         default -> {
         }
      }
      p("core").y += sink + Math.abs(Mth.sin(walk * 0.9F)) * -1.2F * Math.min(1.0F, pace * 2.0F);
      p("core").xRot = tip + Mth.cos(walk * 0.9F) * 0.1F * pace;
      p("plate_top").y -= open * 1.6F;
      p("plate_top").xRot = -0.05F - open * 0.3F;
      p("plate_top").zRot = 0.07F;
      p("lump_top").yRot = 0.5F;
      p("plate_left").x += open * 1.4F;
      p("plate_left").zRot = -0.12F - open * 0.3F;
      p("plate_left").yRot = 0.08F;
      p("plate_right").x -= open * 1.4F;
      p("plate_right").zRot = 0.14F + open * 0.3F;
      p("plate_right").yRot = -0.1F;
      p("plate_back").z += open * 1.2F;
      p("plate_back").xRot = 0.1F + open * 0.25F;
      p("head").xRot = -tip * 0.8F + Mth.sin(age * 0.11F) * 0.05F;
      p("head").yRot = Mth.sin(age * 0.07F) * 0.1F;
      p("brow").xRot = 0.12F;
      p("jaw").xRot = 0.08F + open * 0.3F;
      for (int i = 0; i < 4; i++) {
         int side = i % 2 == 0 ? -1 : 1, end = i < 2 ? -1 : 1;
         ModelPart leg = p("leg" + i), foot = p("foot" + i);
         float step = Mth.cos(walk * 0.9F + (i == 0 || i == 3 ? 0.0F : Mth.PI)) * 0.9F * Math.min(1.0F, pace * 1.4F);
         // as far as the body sinks the legs spread, so that the feet stay on the ground
         float spread = Mth.clamp(sink / 5.0F, 0.0F, 1.0F);
         leg.xRot = step + end * 0.25F * spread + (act == Chapter4Slag.LEAP ? end * 0.9F : 0.0F);
         leg.zRot = -side * (0.18F + 1.0F * spread);
         leg.y -= sink * 0.55F;
         leg.x -= side * tuck * 1.5F;
         foot.zRot = side * (0.1F + 0.9F * spread);
         foot.xRot = -step * 0.6F;
      }
   }

   private void big(int act, float t, float walk, float pace, float age, float headYaw) {
      float sink = 0.0F, rear = 0.0F, open = 0.25F + 0.1F * Mth.sin(age * 0.08F), head = 0.0F, jaw = 0.1F, lift = 0.0F;
      switch (act) {
         case Chapter4Slag.SLEEP -> {
            sink = 9.0F;
            head = 0.35F;
            open = 0.0F;
         }
         case Chapter4Slag.RISE -> {
            float a = ease(t / 34.0F);
            sink = 9.0F * (1.0F - a);
            head = 0.35F - 0.6F * a * (1.0F - ease((t - 28.0F) / 12.0F));
            jaw = 0.1F + 0.6F * a * (1.0F - ease((t - 30.0F) / 10.0F));
         }
         case Chapter4Slag.STAMP -> {
            float up = ease(t / 15.0F), down = ease((t - 17.0F) / 3.0F);
            rear = -0.3F * (up - down);
            lift = up - down;
            sink = 2.0F * down * (1.0F - ease((t - 24.0F) / 8.0F));
            open = 0.3F + 0.6F * up;
         }
         case Chapter4Slag.GLOW -> {
            float a = ease(t / 18.0F);
            sink = 4.0F * a;
            head = 0.3F * a;
            open = 0.3F + 0.7F * a;
            p("core").x += Mth.sin(age * 2.2F) * 0.5F * a;
            p("core").z += 4.0F * a;
         }
         case Chapter4Slag.CHARGE -> {
            float a = ease(t / 3.0F), tired = ease((t - 12.0F) / 6.0F);
            sink = 2.0F + 4.0F * tired;
            head = -0.25F * a + 0.55F * tired;
            jaw = 0.5F * a;
            open = 1.0F + 0.5F * tired;
            p("core").z -= 3.0F * a * (1.0F - tired);
         }
         case Chapter4Slag.REAR -> {
            float a = ease(t / 16.0F) * (1.0F - ease((t - 32.0F) / 8.0F));
            rear = -0.75F * a;
            lift = a * 1.3F;
            jaw = 0.8F * a;
            open = 1.2F * a + 0.3F;
         }
         default -> {
         }
      }
      float go = Math.min(1.0F, pace * 2.2F), swing = Mth.sin(walk * 0.5F);
      p("core").y += sink - Math.abs(Mth.cos(walk * 0.5F)) * 1.2F * go - rear * 12.0F;
      p("core").xRot = rear + swing * 0.03F * go;
      p("core").zRot = Mth.cos(walk * 0.5F) * 0.05F * go;
      p("plate_left").x += open * 1.8F;
      p("plate_right").x -= open * 1.8F;
      p("plate_left").zRot = -0.06F - open * 0.1F;
      p("plate_right").zRot = 0.08F + open * 0.1F;
      p("hip_left").x += open;
      p("hip_right").x -= open;
      p("hip_left").zRot = -0.1F;
      p("hip_right").zRot = 0.07F;
      p("back").y -= open * 1.4F;
      p("back").xRot = 0.12F;
      p("back_lump").yRot = 0.35F;
      p("rump").xRot = 0.15F + open * 0.06F;
      p("rim_front").xRot = 0.25F + open * 0.1F;
      p("rim_left").zRot = 0.22F + open * 0.14F;
      p("rim_right").zRot = -0.2F - open * 0.14F;
      p("spike_left").zRot = 0.3F;
      p("spike_right").zRot = -0.35F;
      p("spike_right").xRot = 0.25F;
      p("vent").y += Mth.sin(age * 0.1F) * 0.4F;
      p("neck").xRot = head * 0.5F - rear * 0.4F;
      p("neck").yRot = Mth.clamp(headYaw, -30.0F, 30.0F) * Mth.DEG_TO_RAD * 0.4F;
      p("head").xRot = head * 0.6F - rear * 0.3F + Mth.sin(age * 0.06F) * 0.03F;
      p("brow").xRot = 0.1F;
      p("jaw").xRot = jaw;
      p("tusk_left").zRot = 0.2F;
      p("tusk_right").zRot = -0.2F;
      for (int i = 0; i < 4; i++) {
         int side = i % 2 == 0 ? -1 : 1, end = i < 2 ? -1 : 1;
         ModelPart leg = p("leg" + i);
         float step = Mth.cos(walk * 0.5F + (i == 0 || i == 3 ? 0.0F : Mth.PI)) * 0.5F * go;
         leg.xRot = step - rear + (end < 0 ? -lift * 0.8F : 0.0F);
         leg.zRot = -side * 0.08F;
         leg.y -= sink * 0.95F + (end < 0 ? 0.0F : rear * 9.0F);
         p("foot" + i).xRot = -step * 0.5F + (end < 0 ? lift * 0.3F : 0.0F);
      }
   }

   /** Draws either, and over it what glows, as bright as it is hot. */
   static final class Render<T extends Chapter4Slag> extends MobRenderer<T, Chapter4SlagModel<T>> {
      private final ResourceLocation skin;

      Render(EntityRendererProvider.Context context, String name, Chapter4Parts.Sheet sheet, float shadow) {
         super(context, new Chapter4SlagModel<>(context.bakeLayer(at(name)), sheet), shadow);
         this.skin = Campaign.id("textures/entity/c4/" + name + ".png");
         this.addLayer(new Glow<>(this, Campaign.id("textures/entity/c4/" + name + "_glow.png")));
      }

      @Override
      public ResourceLocation getTextureLocation(T one) {
         return this.skin;
      }

      @Override
      protected float getFlipDegrees(T one) {
         return 0.0F;
      }
   }

   private static final class Glow<T extends Chapter4Slag> extends RenderLayer<T, Chapter4SlagModel<T>> {
      private final RenderType type;

      Glow(RenderLayerParent<T, Chapter4SlagModel<T>> parent, ResourceLocation skin) {
         super(parent);
         this.type = RenderType.eyes(skin);
      }

      @Override
      public void render(PoseStack stack, MultiBufferSource buffer, int light, T one, float walk, float pace, float partial, float age, float headYaw, float headPitch) {
         float heat = one.heat(partial) * (0.92F + 0.08F * Mth.sin(age * 0.5F));
         int r = (int)(255 * Math.min(1.0F, heat * 1.15F)), g = (int)(255 * Math.min(1.0F, heat)), b = (int)(255 * Math.min(1.0F, heat * heat));
         this.getParentModel().renderToBuffer(stack, buffer.getBuffer(this.type), 15728880, OverlayTexture.NO_OVERLAY, 0xFF000000 | r << 16 | g << 8 | b);
      }
   }
}
