package com.huntercampaign.client;

import com.huntercampaign.Campaign;
import com.huntercampaign.chapters.Chapter2Lodger;
import com.huntercampaign.chapters.Chapter2Plate;
import com.huntercampaign.chapters.Chapter2Straw;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** The bodies of chapter 2 that are made of straw, and the plate. */
final class Chapter2Models {
   static final ModelLayerLocation STRAW = new ModelLayerLocation(Campaign.id("c2_straw"), "main"), LODGER = new ModelLayerLocation(Campaign.id("c2_lodger"), "main");

   private Chapter2Models() {
   }

   private static float ease(float t) {
      t = Mth.clamp(t, 0.0F, 1.0F);
      return t * t * (3.0F - 2.0F * t);
   }

   // ---------------------------------------------------------------- a straw person

   static final class Straw extends HierarchicalModel<Chapter2Straw> {
      private final ModelPart root, body, head, hat, top, rightArm, leftArm, plate, rightLeg, leftLeg, skirt, scarf, tail;

      Straw(ModelPart root) {
         this.root = root;
         this.body = root.getChild("body");
         this.head = this.body.getChild("head");
         this.hat = this.head.getChild("brim");
         this.top = this.head.getChild("crown");
         this.rightArm = this.body.getChild("right_arm");
         this.leftArm = this.body.getChild("left_arm");
         this.plate = this.rightArm.getChild("right_hand").getChild("plate");
         this.rightLeg = root.getChild("right_leg");
         this.leftLeg = root.getChild("left_leg");
         this.skirt = this.body.getChild("skirt");
         this.scarf = this.body.getChild("scarf");
         this.tail = this.scarf.getChild("scarf_tail");
      }

      @Override
      public ModelPart root() {
         return this.root;
      }

      @Override
      public void setupAnim(Chapter2Straw one, float walk, float pace, float age, float headYaw, float headPitch) {
         this.root.getAllParts().forEach(ModelPart::resetPose);
         int how = one.how(), n = one.getId();
         boolean frock = one.wear() % 2 == 1 && one.wear() != 5;
         // each hangs a little differently; nothing breathes
         float odd = (n * 37 % 100) / 100.0F - 0.5F, other = (n * 61 % 100) / 100.0F - 0.5F;
         this.skirt.visible = frock;
         this.plate.visible = how == Chapter2Straw.PLATE;
         this.scarf.visible = one.scarf();
         this.hat.visible = this.top.visible = one.wear() != 1 || n % 3 != 0;
         this.head.zRot = odd * 0.34F;
         this.head.xRot = 0.10F + other * 0.16F;
         this.head.yRot = other * 0.2F;
         this.body.zRot = odd * 0.07F;
         this.tail.xRot = -0.12F;
         switch (how) {
            case Chapter2Straw.FIELD, Chapter2Straw.FIELD_OTHER -> {
               float up = how == Chapter2Straw.FIELD ? 1.0F : -1.0F;
               this.leftArm.zRot = up > 0.0F ? -2.2F : -1.25F;
               this.rightArm.zRot = up > 0.0F ? 1.25F : 2.2F;
               this.head.zRot = 0.18F * up;
            }
            case Chapter2Straw.SIT -> {
               this.rightLeg.xRot = this.leftLeg.xRot = -1.5F;
               this.rightLeg.yRot = 0.12F;
               this.leftLeg.yRot = -0.12F;
               this.skirt.xRot = -1.05F;
               this.skirt.z = -1.5F;
               this.rightArm.xRot = -1.02F + other * 0.12F;
               this.leftArm.xRot = -1.02F - other * 0.12F;
               this.rightArm.yRot = -0.14F;
               this.leftArm.yRot = 0.14F;
            }
            case Chapter2Straw.PLATE -> {
               this.rightArm.xRot = -2.02F;
               this.rightArm.yRot = -0.52F;
               this.plate.xRot = 2.02F;
               this.plate.zRot = 0.4F;
               this.leftArm.zRot = -0.18F + odd * 0.1F;
               this.head.xRot = 0.0F;
               this.head.zRot = odd * 0.1F;
            }
            default -> {
               this.rightArm.zRot = 0.2F;
               this.leftArm.zRot = -0.2F;
            }
         }
      }
   }

   static final class StrawRender extends MobRenderer<Chapter2Straw, Straw> {
      private static final ResourceLocation[] SKINS = new ResourceLocation[6];

      static {
         for (int i = 0; i < SKINS.length; i++) {
            SKINS[i] = Campaign.id("textures/entity/c2/straw" + i + ".png");
         }
      }

      StrawRender(EntityRendererProvider.Context context) {
         super(context, new Straw(context.bakeLayer(STRAW)), 0.4F);
      }

      @Override
      public ResourceLocation getTextureLocation(Chapter2Straw one) {
         return SKINS[Math.floorMod(one.wear(), 6)];
      }

      @Override
      protected void scale(Chapter2Straw one, PoseStack stack, float partial) {
         float tall = 0.9375F * (0.96F + (one.getId() * 29 % 100) / 1400.0F);
         stack.scale(tall, tall, tall);
         if (one.how() == Chapter2Straw.SIT) {
            stack.translate(0.0F, 0.24F, 0.08F);
         }
      }

      @Override
      protected boolean shouldShowName(Chapter2Straw one) {
         return false;
      }
   }

   // ---------------------------------------------------------------- the Lodger

   static final class Lodger extends HierarchicalModel<Chapter2Lodger> {
      private final ModelPart root, body, coat, skirt, sleeve, tail, head, plate, rightArm, rightFore, dish, leftArm, leftFore, leftHand, rightLeg, rightShin, leftLeg, leftShin;
      private float partial;

      Lodger(ModelPart root) {
         this.root = root;
         this.body = root.getChild("body");
         this.coat = this.body.getChild("coat");
         this.skirt = this.body.getChild("skirt");
         this.sleeve = this.body.getChild("sleeve");
         this.tail = this.body.getChild("scarf").getChild("scarf_tail");
         this.head = this.body.getChild("head");
         this.plate = this.head.getChild("plate");
         this.rightArm = this.body.getChild("right_arm");
         this.rightFore = this.rightArm.getChild("right_fore");
         this.dish = this.rightFore.getChild("right_hand").getChild("dish");
         this.leftArm = this.body.getChild("left_arm");
         this.leftFore = this.leftArm.getChild("left_fore");
         this.leftHand = this.leftFore.getChild("left_hand");
         this.rightLeg = root.getChild("right_leg");
         this.rightShin = this.rightLeg.getChild("right_shin");
         this.leftLeg = root.getChild("left_leg");
         this.leftShin = this.leftLeg.getChild("left_shin");
      }

      @Override
      public ModelPart root() {
         return this.root;
      }

      @Override
      public void prepareMobModel(Chapter2Lodger it, float walk, float pace, float partial) {
         this.partial = partial;
      }

      @Override
      public void setupAnim(Chapter2Lodger it, float walk, float pace, float age, float headYaw, float headPitch) {
         this.root.getAllParts().forEach(ModelPart::resetPose);
         float t = it.since(this.partial);
         int act = it.act();
         this.plate.visible = act != Chapter2Lodger.BREAK && act != Chapter2Lodger.WALK;
         this.dish.visible = act == Chapter2Lodger.PLATE || act == Chapter2Lodger.BOW;
         // how it stands when it only stands: far too upright, the head a little to one side
         this.head.zRot = 0.14F;
         this.rightArm.zRot = 0.1F;
         this.leftArm.zRot = -0.1F;
         this.rightFore.xRot = -0.18F;
         this.leftFore.xRot = -0.18F;
         this.tail.xRot = -0.1F;
         switch (act) {
            case Chapter2Lodger.PLATE -> {
               // would you like some
               this.rightArm.xRot = -0.75F;
               this.rightFore.xRot = -0.95F;
               this.dish.xRot = 1.7F;
               this.body.xRot = 0.08F;
               this.leftArm.xRot = 0.15F;
               this.leftFore.xRot = -0.9F;
               this.leftFore.zRot = 0.9F;
            }
            case Chapter2Lodger.WAVE -> {
               this.leftArm.zRot = -2.35F;
               this.leftFore.xRot = 0.0F;
               this.leftFore.zRot = -0.45F;
               this.head.zRot = 0.3F;
               this.body.zRot = -0.05F;
            }
            case Chapter2Lodger.SWEEP -> {
               this.body.xRot = 0.32F;
               this.head.xRot = -0.25F;
               this.rightArm.xRot = -0.85F;
               this.leftArm.xRot = -0.55F;
               this.rightArm.yRot = -0.5F;
               this.leftArm.yRot = 0.45F;
               this.rightFore.xRot = -0.5F;
               this.leftFore.xRot = -0.6F;
            }
            case Chapter2Lodger.COME -> {
               float a = age * 0.62F;
               this.body.xRot = 0.5F;
               this.head.xRot = -0.45F;
               this.rightLeg.xRot = Mth.sin(a) * 0.95F;
               this.leftLeg.xRot = -Mth.sin(a) * 0.95F;
               this.rightShin.xRot = Math.max(0.0F, -Mth.cos(a)) * 1.1F;
               this.leftShin.xRot = Math.max(0.0F, Mth.cos(a)) * 1.1F;
               this.rightArm.xRot = -0.9F - Mth.sin(a) * 0.3F;
               this.leftArm.xRot = -1.2F + Mth.sin(a) * 0.3F;
               this.tail.xRot = 0.9F;
            }
            case Chapter2Lodger.RAISE -> {
               float a = ease(t / 6.0F), shake = Mth.sin(age * 2.6F) * 0.05F * a;
               this.leftArm.xRot = -2.9F * a + shake;
               this.leftArm.zRot = -0.25F * a;
               this.leftFore.xRot = -0.35F * a;
               this.leftHand.xRot = -0.4F * a;
               this.body.xRot = -0.16F * a;
               this.body.yRot = 0.35F * a;
               this.head.yRot = -0.35F * a;
               this.head.zRot = 0.35F * a;
               this.rightArm.xRot = -1.0F * a;
               this.rightArm.zRot = 0.55F * a;
               this.leftLeg.xRot = 0.3F * a;
               this.rightLeg.xRot = -0.3F * a;
            }
            case Chapter2Lodger.STRIKE -> {
               float a = ease(t / 3.0F), back = ease((t - 8.0F) / 5.0F);
               this.leftArm.xRot = Mth.lerp(back, Mth.lerp(a, -2.9F, -0.5F), 0.0F);
               this.leftArm.zRot = 0.3F * a * (1.0F - back);
               this.body.xRot = 0.6F * a * (1.0F - back);
               this.body.yRot = -0.4F * a * (1.0F - back);
               this.leftLeg.xRot = -0.5F * a * (1.0F - back);
               this.rightLeg.xRot = 0.5F * a * (1.0F - back);
            }
            case Chapter2Lodger.OPEN -> {
               // the plate rings, and what holds it up forgets how
               float a = ease(t / 3.0F), ring = Mth.sin(age * 1.9F) * 0.09F * Math.max(0.0F, 1.0F - t / 50.0F);
               this.body.xRot = -0.42F * a + ring * 0.4F;
               this.head.zRot = 0.14F + ring * 2.2F;
               this.head.xRot = -0.35F * a;
               this.rightArm.zRot = 1.5F * a + ring;
               this.leftArm.zRot = -1.5F * a + ring;
               this.rightFore.zRot = 0.5F * a;
               this.leftFore.zRot = -0.5F * a;
               this.rightLeg.xRot = -0.3F * a;
               this.leftLeg.xRot = 0.25F * a;
               this.leftShin.xRot = 0.4F * a;
               this.coat.zRot = ring * 0.3F;
            }
            case Chapter2Lodger.THROW -> {
               float a = ease(t / 8.0F), off = ease((t - 15.0F) / 3.0F);
               this.dish.visible = t < 16.0F;
               this.dish.xRot = 0.6F;
               this.rightArm.xRot = Mth.lerp(off, 0.9F * a, -1.7F);
               this.rightArm.yRot = Mth.lerp(off, 0.5F * a, -0.5F);
               this.rightFore.xRot = Mth.lerp(off, -1.5F * a, -0.1F);
               this.body.yRot = Mth.lerp(off, 0.65F * a, -0.45F);
               this.leftArm.xRot = -0.7F * a;
            }
            case Chapter2Lodger.BOW -> {
               float a = ease(t / 10.0F) * (1.0F - ease((t - 30.0F) / 8.0F));
               this.body.xRot = 0.85F * a;
               this.head.xRot = -0.2F * a;
               this.rightArm.xRot = -0.4F - 0.5F * a;
               this.rightFore.xRot = -0.9F;
               this.dish.xRot = 1.3F - 0.3F * a;
               this.leftArm.xRot = 0.5F * a;
               this.leftArm.zRot = -0.1F - 0.9F * a;
            }
            case Chapter2Lodger.BREAK, Chapter2Lodger.WALK -> {
               float a = act == Chapter2Lodger.WALK ? 1.0F : ease((t - 4.0F) / 20.0F);
               this.body.xRot = 0.3F * a;
               this.head.xRot = 0.5F * a;
               this.head.zRot = 0.1F;
               this.leftArm.xRot = -0.1F * a;
               if (act == Chapter2Lodger.WALK) {
                  float w = age * 0.2F;
                  this.rightLeg.xRot = Mth.sin(w) * 0.34F;
                  this.leftLeg.xRot = -Mth.sin(w) * 0.34F;
                  this.rightShin.xRot = Math.max(0.0F, -Mth.cos(w)) * 0.35F;
                  this.leftShin.xRot = Math.max(0.0F, Mth.cos(w)) * 0.35F;
                  this.rightArm.xRot = -Mth.sin(w) * 0.15F;
               }
            }
            case Chapter2Lodger.FLY -> {
               // folds up in the air like washing
               float a = ease(t / 7.0F);
               this.body.xRot = 1.5F * a;
               this.head.xRot = 0.6F * a;
               this.rightArm.xRot = -1.6F * a;
               this.leftArm.xRot = -1.9F * a;
               this.rightLeg.xRot = -1.3F * a;
               this.leftLeg.xRot = -1.0F * a;
            }
            default -> {
            }
         }
         this.skirt.xRot = Math.min(0.0F, Math.min(this.rightLeg.xRot, this.leftLeg.xRot) * 0.5F) - this.body.xRot * 0.6F;
         this.sleeve.zRot = -0.1F - this.body.zRot;
         this.sleeve.xRot = -this.body.xRot;
      }
   }

   static final class LodgerRender extends MobRenderer<Chapter2Lodger, Lodger> {
      static final ResourceLocation SKIN = Campaign.id("textures/entity/c2/lodger.png");

      LodgerRender(EntityRendererProvider.Context context) {
         super(context, new Lodger(context.bakeLayer(LODGER)), 0.55F);
      }

      @Override
      public ResourceLocation getTextureLocation(Chapter2Lodger it) {
         return SKIN;
      }

      @Override
      public void render(Chapter2Lodger it, float yaw, float partial, PoseStack stack, MultiBufferSource buffers, int light) {
         if (it.act() != Chapter2Lodger.HIDE) {
            super.render(it, yaw, partial, stack, buffers, light);
         }
      }

      @Override
      protected boolean shouldShowName(Chapter2Lodger it) {
         return false;
      }
   }

   // ---------------------------------------------------------------- a plate on its way

   static final class PlateRender extends EntityRenderer<Chapter2Plate> {
      private final ModelPart dish;

      PlateRender(EntityRendererProvider.Context context) {
         super(context);
         this.dish = context.bakeLayer(LODGER).getChild("body").getChild("right_arm").getChild("right_fore").getChild("right_hand").getChild("dish");
      }

      @Override
      public ResourceLocation getTextureLocation(Chapter2Plate one) {
         return LodgerRender.SKIN;
      }

      @Override
      public void render(Chapter2Plate one, float yaw, float partial, PoseStack stack, MultiBufferSource buffers, int light) {
         stack.pushPose();
         stack.translate(0.0F, 0.1F, 0.0F);
         stack.mulPose(Axis.ZP.rotationDegrees(14.0F));
         stack.mulPose(Axis.YP.rotationDegrees((one.tickCount + partial) * 47.0F));
         this.dish.setPos(0.0F, 0.0F, 0.0F);
         this.dish.render(stack, buffers.getBuffer(RenderType.entityCutoutNoCull(LodgerRender.SKIN)), light, OverlayTexture.NO_OVERLAY);
         stack.popPose();
         super.render(one, yaw, partial, stack, buffers, light);
      }
   }
}
