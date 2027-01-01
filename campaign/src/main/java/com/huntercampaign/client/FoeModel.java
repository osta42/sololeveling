package com.huntercampaign.client;

import com.huntercampaign.Campaign;
import com.huntercampaign.foes.Foe;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.gui.Font;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;

/** The toll men and the Weigher: they walk as people do, and each blow is a pose one can read before it lands. */
final class FoeModel<T extends LivingEntity> extends HumanoidModel<T> {
   private static final float PI = Mth.PI;
   private final Map<String, ModelPart> more = new HashMap<>();
   private final boolean huge, door;
   private final ModelPart handle;
   private float partial;

   FoeModel(ModelPart root, List<TessParts.Part> parts) {
      super(root);
      Map<String, ModelPart> made = new HashMap<>();
      made.put("", root);
      for (TessParts.Part part : parts) {
         made.put(part.name(), made.get(part.parent()).getChild(part.name()));
      }
      this.more.putAll(made);
      this.handle = made.get("handle");
      this.huge = made.containsKey("hump");
      this.door = made.containsKey("door");
   }

   static LayerDefinition layer(List<TessParts.Part> parts) {
      MeshDefinition mesh = new MeshDefinition();
      Map<String, PartDefinition> made = new HashMap<>();
      made.put("", mesh.getRoot());
      for (TessParts.Part part : parts) {
         TessParts.Box b = part.box();
         made.put(part.name(), made.get(part.parent()).addOrReplaceChild(part.name(),
            CubeListBuilder.create().texOffs(b.u(), b.v()).addBox(b.x(), b.y(), b.z(), b.w(), b.h(), b.d(), new CubeDeformation(b.grow())), PartPose.offset(part.x(), part.y(), part.z())));
      }
      return LayerDefinition.create(mesh, FoeParts.W, FoeParts.H);
   }

   static ModelLayerLocation at(String name) {
      return new ModelLayerLocation(Campaign.id(name), "main");
   }

   @Override
   public void prepareMobModel(T he, float walk, float pace, float partial) {
      super.prepareMobModel(he, walk, pace, partial);
      this.partial = partial;
   }

   static float ease(float t) {
      t = Mth.clamp(t, 0.0F, 1.0F);
      return t * t * (3.0F - 2.0F * t);
   }

   private static float to(float a, float from, float to) {
      return Mth.lerp(a, from, to);
   }

   @Override
   public void setupAnim(T one, float walk, float pace, float age, float headYaw, float headPitch) {
      this.rightArmPose = ArmPose.EMPTY;
      this.leftArmPose = ArmPose.EMPTY;
      super.setupAnim(one, walk, this.huge ? pace * 0.8F : pace, age, headYaw, headPitch);
      this.body.zRot = 0.0F;
      this.body.yRot = 0.0F;
      this.body.xRot = 0.04F;
      this.head.zRot = 0.0F;
      int act = one instanceof Foe foe ? foe.act() : Foe.STAND;
      float t = one instanceof Foe foe ? foe.since(this.partial) : 0.0F;
      if (this.handle != null) {
         this.handle.visible = act != Foe.DOWN && act != Foe.OUT && act != Foe.FLEE;
         this.handle.xRot = 0.55F;
         this.handle.yRot = this.handle.zRot = 0.0F;
         this.handle.y = this.huge ? 11.6F : 9.2F;
         this.handle.z = 0.0F;
      }
      if (this.huge) {
         this.weigh(act, t, age, pace);
      } else if (one instanceof Foe) {
         this.man(act, t, age, pace);
      }
      this.settle(walk, pace, age);
   }

   /** A man's poses. */
   private void man(int act, float t, float age, float pace) {
      float breath = Mth.sin(age * 0.08F) * 0.03F;
      boolean knife = this.more.containsKey("hood"), staff = this.more.containsKey("staff");
      this.rightArm.xRot = this.rightArm.xRot * 0.5F - 0.1F;
      this.rightArm.zRot += 0.06F;
      if (staff) {
         // the lantern stands upright beside him
         this.rightArm.xRot = -0.55F + breath;
         this.handle.xRot = 0.55F - PI / 2.0F;
      }
      ModelPart leaf = this.more.get("door");
      float doorTurn = 0.12F, doorTip = -0.04F;
      if (this.door) {
         // it hangs on his forearm and goes where that goes
         boolean rest = act == Foe.STAND || act == Foe.LOOK;
         this.leftArm.xRot = (rest ? -0.6F : -1.0F) + breath;
         this.leftArm.yRot = rest ? 0.45F : 0.55F;
         this.leftArm.zRot = 0.0F;
      }
      switch (act) {
         case Foe.READY -> {
            if (knife) {
               this.body.xRot = 0.22F;
               this.body.yRot = -0.35F;
               this.rightArm.xRot = -0.35F + breath;
               this.rightArm.zRot = 0.3F;
               this.leftArm.xRot = -1.15F + breath;
               this.leftArm.yRot = 0.35F;
               this.handle.xRot = 0.35F;
            } else if (!staff) {
               this.body.xRot = 0.12F;
               this.rightArm.xRot = -0.5F + breath;
               this.handle.xRot = 0.1F;
            }
         }
         case Foe.WIND -> {
            float a = ease(t / 15.0F), shake = t > 20.0F ? Mth.sin(t * 2.4F) * 0.03F : 0.0F;
            this.body.xRot = -0.2F * a;
            this.rightArm.xRot = to(a, this.rightArm.xRot, -2.85F) + shake;
            this.rightArm.zRot = -0.15F * a;
            this.rightArm.yRot = -0.25F * a;
            this.leftArm.xRot = to(a, this.leftArm.xRot, -2.7F) + shake;
            this.leftArm.yRot = 0.45F * a;
            this.rightLeg.xRot = 0.4F * a;
            this.leftLeg.xRot = -0.35F * a;
            this.handle.xRot = to(a, this.handle.xRot, 0.75F);
            this.head.xRot = 0.1F;
         }
         case Foe.STUCK -> {
            // down in two ticks; then he tugs at it
            float a = ease(t / 2.0F), up = ease((t - 30.0F) / 6.0F), tug = t > 6.0F && t < 30.0F ? Math.max(0.0F, Mth.sin(t * 0.75F)) * 0.12F : 0.0F;
            a *= 1.0F - up;
            this.body.xRot = to(a, 0.05F, 0.72F - tug);
            this.rightArm.xRot = to(a, -0.5F, -0.95F - tug * 0.5F);
            this.rightArm.yRot = -0.2F * a;
            this.leftArm.xRot = to(a, -0.2F, -0.95F - tug * 0.5F);
            this.leftArm.yRot = 0.5F * a;
            this.rightLeg.xRot = 0.45F * a;
            this.leftLeg.xRot = -0.5F * a;
            this.handle.xRot = to(a, 0.1F, 1.62F + tug);
            this.head.xRot = 0.35F * a;
         }
         case Foe.BASH_WIND -> {
            float a = ease(t / 9.0F);
            this.body.yRot = 0.45F * a;
            this.body.xRot = 0.3F * a;
            this.rightLeg.xRot = -0.3F * a;
            this.leftLeg.xRot = 0.45F * a;
            this.leftArm.xRot = to(a, -1.0F, -0.6F);
            doorTurn = -0.15F * a;
            doorTip = -0.2F * a;
         }
         case Foe.BASH -> {
            float a = ease(t / 2.0F) * (1.0F - ease((t - 7.0F) / 7.0F));
            this.body.yRot = to(a, 0.0F, -0.35F);
            this.body.xRot = 0.35F * a;
            this.leftArm.xRot = -1.55F * a - 1.0F * (1.0F - a);
            this.leftLeg.xRot = -0.7F * a;
            this.rightLeg.xRot = 0.6F * a;
            doorTurn = to(a, 0.12F, 0.3F);
            doorTip = -0.3F * a;
         }
         case Foe.RAISE, Foe.HIT -> {
            boolean up = act == Foe.RAISE;
            float a = up ? ease(t / 9.0F) : 1.0F - ease(t / 2.0F), back = up ? 0.0F : ease((t - 8.0F) / 7.0F);
            this.rightArm.xRot = to(back, to(a, up ? this.rightArm.xRot : -0.55F, -2.4F), -0.4F);
            this.rightArm.zRot = 0.35F * a;
            this.body.yRot = to(back, up ? -0.4F * a : to(1.0F - a, -0.4F, 0.4F), 0.0F);
            this.body.xRot = up ? -0.05F : 0.3F * (1.0F - back);
            this.rightLeg.xRot = up ? 0.3F * a : 0.0F;
            this.handle.xRot = to(back, to(a, 1.2F, 0.5F), 0.3F);
            float side = up ? a : 1.0F - back;
            if (this.door) {
               this.leftArm.xRot = to(side, -1.0F, -0.8F);
               this.leftArm.yRot = to(side, 0.55F, -0.7F);
            }
            doorTurn = to(side, 0.12F, -1.0F);
         }
         case Foe.SLIP -> {
            float a = ease(t / 3.0F);
            this.body.xRot = 0.5F * a;
            this.body.yRot = 0.8F * a;
            this.body.zRot = 0.2F * a;
            this.rightArm.xRot = 0.6F * a;
            this.leftArm.xRot = -0.8F * a;
            this.rightLeg.xRot = 0.5F * a;
            this.leftLeg.xRot = -0.6F * a;
            this.head.xRot = 0.2F;
         }
         case Foe.DRAW -> {
            float a = ease(t / 7.0F);
            this.body.xRot = to(a, 0.45F, 0.35F);
            this.body.yRot = to(a, 0.6F, -0.75F);
            this.rightArm.xRot = to(a, 0.4F, 0.85F);
            this.rightArm.zRot = 0.3F * a;
            this.leftArm.xRot = -1.45F * a;
            this.leftArm.yRot = 0.3F * a;
            this.rightLeg.xRot = 0.6F * a;
            this.leftLeg.xRot = -0.55F * a;
            this.handle.xRot = to(a, 0.3F, -0.85F); // the point looks at the hunter
         }
         case Foe.THRUST, Foe.SPENT -> {
            float a = act == Foe.THRUST ? ease(t / 2.0F) : 1.0F, back = act == Foe.SPENT ? ease((t - 11.0F) / 7.0F) : 0.0F, tired = act == Foe.SPENT ? ease(t / 5.0F) * (1.0F - back) : 0.0F;
            a *= 1.0F - back;
            this.body.xRot = 0.12F + 0.42F * a + 0.15F * tired;
            this.body.yRot = 0.75F * a;
            this.rightArm.xRot = to(a, -0.3F, -1.6F) + 0.5F * tired;
            this.leftArm.xRot = 0.8F * a;
            this.rightLeg.xRot = -0.95F * a;
            this.leftLeg.xRot = 0.85F * a;
            this.handle.xRot = to(a, 0.3F, 1.5F) - 0.1F * tired;
         }
         case Foe.REEL -> {
            float a = ease(t / 3.0F) * (1.0F - ease((t - 42.0F) / 10.0F)), sway = Mth.sin(age * 0.22F) * 0.08F * a;
            this.body.xRot = 0.04F - 0.32F * a;
            this.body.zRot = sway;
            this.head.xRot = -0.3F * a;
            this.head.zRot = sway * 2.0F;
            this.rightArm.xRot = -0.5F * a;
            this.rightArm.zRot = 1.25F * a + sway;
            this.leftArm.xRot = -0.3F * a;
            this.leftArm.zRot = -1.0F * a + sway;
            this.rightLeg.xRot = 0.4F * a;
            this.leftLeg.xRot = -0.3F * a;
            if (this.door) {
               this.leftArm.xRot = to(a, -1.0F, -0.35F);
               this.leftArm.yRot = to(a, 0.55F, -0.5F);
               this.leftArm.zRot = -0.75F * a + sway;
            }
            doorTurn = to(a, 0.12F, -0.9F);
            doorTip = 0.25F * a;
         }
         case Foe.SNEEZE -> {
            float in = ease(t / 18.0F) * (1.0F - ease((t - 18.0F) / 2.0F)), gasp = t < 18.0F ? Math.max(0.0F, Mth.sin(t * 0.7F)) * 0.12F : 0.0F;
            float out = ease((t - 18.0F) / 2.0F) * (1.0F - ease((t - 26.0F) / 6.0F)), wipe = ease((t - 28.0F) / 6.0F) * (1.0F - ease((t - 58.0F) / 8.0F));
            this.head.xRot = -0.65F * in - gasp + 0.75F * out + 0.25F * wipe;
            this.body.xRot = 0.04F - 0.2F * in + 0.65F * out + 0.12F * wipe;
            this.leftArm.xRot = -1.0F * in - 1.9F * Math.max(out, wipe) + Mth.sin(t * 1.3F) * 0.08F * wipe;
            this.leftArm.yRot = 0.3F * in + 0.55F * Math.max(out, wipe);
            this.leftLeg.xRot = -0.25F * out;
         }
         case Foe.WHISTLE -> {
            float a = ease(t / 4.0F) * (1.0F - ease((t - 20.0F) / 5.0F));
            this.leftArm.xRot = -2.05F * a;
            this.leftArm.yRot = 0.6F * a;
            this.head.xRot = -0.15F * a;
            this.body.xRot = -0.08F * a;
         }
         case Foe.LOOK -> {
            float a = ease(t / 6.0F);
            this.body.xRot = 0.2F * a;
            this.head.xRot = -0.12F * a;
            if (!this.door) {
               this.leftArm.xRot = -2.2F * a;
               this.leftArm.yRot = 0.5F * a;
            }
         }
         case Foe.DOWN -> {
            // he sits where he fell
            float a = ease(t / 6.0F);
            this.body.xRot = 0.15F + breath;
            this.head.xRot = 0.35F * a + breath;
            this.rightLeg.xRot = -1.45F * a;
            this.leftLeg.xRot = -1.35F * a;
            this.rightLeg.yRot = 0.25F * a;
            this.leftLeg.yRot = -0.3F * a;
            this.rightArm.xRot = -0.55F * a;
            this.rightArm.zRot = 0.1F;
            this.leftArm.xRot = -1.9F * a; // a hand to his jaw
            this.leftArm.yRot = 0.55F * a;
         }
         case Foe.OUT -> {
            this.body.xRot = 0.0F;
            this.head.xRot = 0.0F;
            this.head.yRot = 0.5F;
            this.rightArm.xRot = 0.0F;
            this.leftArm.xRot = 0.0F;
            this.rightArm.zRot = 1.1F;
            this.leftArm.zRot = -0.5F;
            this.rightLeg.xRot = 0.0F;
            this.leftLeg.xRot = 0.0F;
            this.rightLeg.zRot = 0.2F;
            this.leftLeg.zRot = -0.12F;
         }
         case Foe.FLEE -> {
            float flap = Mth.sin(age * 0.9F) * 0.25F;
            this.body.xRot = 0.2F;
            this.rightArm.xRot = -2.7F + flap;
            this.leftArm.xRot = -2.7F - flap;
            this.rightArm.zRot = 0.35F;
            this.leftArm.zRot = -0.35F;
         }
         default -> {
         }
      }
      if (leaf != null) {
         leaf.visible = act != Foe.FLEE && act != Foe.OUT && act != Foe.DOWN;
         // upright, whatever the arm does
         org.joml.Vector3f at = new org.joml.Quaternionf().rotationZYX(this.leftArm.zRot, this.leftArm.yRot, this.leftArm.xRot).invert()
            .mul(new org.joml.Quaternionf().rotationZYX(0.0F, doorTurn, doorTip)).getEulerAnglesZYX(new org.joml.Vector3f());
         leaf.setRotation(at.x, at.y, at.z);
      }
      ModelPart whistle = this.more.get("whistle");
      if (whistle != null) {
         // up to his mouth and back on its cord
         float a = act == Foe.WHISTLE ? ease(t / 4.0F) * (1.0F - ease((t - 20.0F) / 5.0F)) : 0.0F;
         whistle.y = to(a, 4.4F, -1.9F);
         whistle.z = to(a, -2.9F, -4.6F);
      }
   }

   /** The Weigher's: slower, from the whole back, both hands on the beam. */
   private void weigh(int act, float t, float age, float pace) {
      float breath = Mth.sin(age * 0.06F) * 0.03F;
      this.body.xRot = 0.1F + breath * 0.5F;
      // carried over the shoulder
      this.rightArm.xRot = -1.25F + breath;
      this.rightArm.yRot = -0.1F;
      this.rightArm.zRot = 0.05F;
      this.leftArm.xRot = this.leftArm.xRot * 0.6F;
      this.leftArm.zRot = -0.12F;
      this.handle.xRot = -1.1F;
      switch (act) {
         case Foe.READY -> {
            this.body.xRot = 0.16F + breath;
            this.rightArm.xRot = -0.75F + breath;
            this.leftArm.xRot = -0.95F + breath;
            this.leftArm.yRot = 0.65F;
            this.handle.xRot = 0.35F;
            this.handle.yRot = -0.5F;
         }
         case Foe.HEAVE -> {
            float a = ease(t / 15.0F), shake = t > 20.0F ? Mth.sin(t * 2.2F) * 0.025F : 0.0F;
            this.body.xRot = to(a, 0.16F, -0.28F);
            this.rightArm.xRot = to(a, -0.75F, -2.75F) + shake;
            this.leftArm.xRot = to(a, -0.95F, -2.75F) + shake;
            this.rightArm.yRot = -0.3F * a;
            this.leftArm.yRot = to(a, 0.65F, 0.35F);
            this.handle.xRot = to(a, 0.35F, 0.55F);
            this.rightLeg.xRot = 0.3F * a;
            this.leftLeg.xRot = -0.3F * a;
            this.head.xRot = 0.15F;
         }
         case Foe.SLAM -> {
            float a = ease(t / 2.0F), up = ease((t - 16.0F) / 8.0F);
            a *= 1.0F - up;
            this.body.xRot = to(a, 0.1F, 0.78F);
            this.rightArm.xRot = to(a, -0.75F, -1.15F);
            this.leftArm.xRot = to(a, -0.95F, -1.15F);
            this.rightArm.yRot = -0.3F * a;
            this.leftArm.yRot = 0.35F;
            this.handle.xRot = to(a, 0.35F, 1.55F);
            this.rightLeg.xRot = 0.35F * a;
            this.leftLeg.xRot = -0.45F * a;
            this.head.xRot = 0.3F * a;
         }
         case Foe.SWING, Foe.SWEEP -> {
            boolean back = act == Foe.SWING;
            float a = back ? ease(t / 12.0F) : 1.0F, hit = back ? 0.0F : ease(t / 4.0F), rest = back ? 0.0F : ease((t - 11.0F) / 9.0F);
            this.body.yRot = to(rest, to(hit, -0.95F * a, 1.0F), 0.0F);
            this.body.xRot = 0.25F;
            this.rightArm.xRot = -1.2F;
            this.rightArm.yRot = to(rest, to(hit, 0.95F * a, -0.9F), 0.0F);
            this.leftArm.xRot = -1.1F;
            this.leftArm.yRot = to(rest, to(hit, 0.9F, -0.1F), 0.6F);
            this.handle.xRot = to(rest, 1.2F, 0.35F);
            this.rightLeg.xRot = to(hit, 0.35F * a, -0.35F);
            this.leftLeg.xRot = to(hit, -0.35F * a, 0.35F);
         }
         case Foe.LEAN -> {
            // the beam on its end before him, both hands and half his weight on it
            float a = ease(t / 9.0F) * (1.0F - ease((t - 56.0F) / 8.0F)), heave = Mth.sin(age * 0.33F) * 0.08F * a;
            this.body.xRot = to(a, 0.12F, 0.5F + heave);
            this.head.xRot = 0.55F * a + heave;
            this.rightArm.xRot = to(a, -0.75F, -1.0F) + heave * 0.5F;
            this.leftArm.xRot = to(a, -0.75F, -1.0F) + heave * 0.5F;
            this.rightArm.yRot = -0.45F * a;
            this.leftArm.yRot = 0.45F * a;
            // upright on its weight, and his hands slide up it
            this.handle.xRot = to(a, 0.35F, 2.57F - heave * 0.5F);
            this.handle.y = 11.6F - 11.5F * a * Mth.sin(this.handle.xRot);
            this.handle.z = 11.5F * a * Mth.cos(this.handle.xRot);
         }
         case Foe.REEL -> {
            float a = ease(t / 4.0F) * (1.0F - ease((t - 42.0F) / 10.0F)), sway = Mth.sin(age * 0.18F) * 0.08F * a;
            this.body.xRot = 0.1F - 0.35F * a;
            this.body.zRot = sway;
            this.head.xRot = -0.35F * a;
            this.rightArm.xRot = -0.5F;
            this.rightArm.zRot = 1.1F * a + sway;
            this.leftArm.zRot = -1.1F * a + sway;
            this.rightLeg.xRot = 0.3F * a;
            this.leftLeg.xRot = -0.3F * a;
            this.handle.xRot = 0.4F;
         }
         case Foe.DOWN -> {
            float a = ease(t / 10.0F);
            this.body.xRot = 0.3F * a + breath;
            this.head.xRot = 0.5F * a + breath;
            this.rightLeg.xRot = -1.45F * a;
            this.leftLeg.xRot = -1.45F * a;
            this.rightLeg.yRot = 0.3F * a;
            this.leftLeg.yRot = -0.3F * a;
            this.rightArm.xRot = -0.6F * a;
            this.leftArm.xRot = -0.6F * a;
         }
         default -> {
         }
      }
   }

   /** He bends at the hips, not at the neck; what hangs on him hangs. */
   private void settle(float walk, float pace, float age) {
      float tall = this.huge ? 15.0F : 12.0F, wide = this.huge ? 8.5F : 5.0F, high = this.huge ? 2.6F : 2.0F;
      float lean = Mth.sin(this.body.xRot), twist = this.body.yRot, tip = this.body.zRot, down = tall * (1.0F - Mth.cos(this.body.xRot)), out = -tall * lean, side = tall * Mth.sin(tip);
      this.body.x = side;
      this.body.y = down;
      this.body.z = out;
      this.head.x = side;
      this.head.y = down;
      this.head.z = out;
      this.rightArm.y = this.leftArm.y = high + down;
      this.rightArm.x = side - wide * Mth.cos(twist);
      this.leftArm.x = side + wide * Mth.cos(twist);
      this.rightArm.z = out + wide * Mth.sin(twist);
      this.leftArm.z = out - wide * Mth.sin(twist);
      if (this.huge) {
         this.rightLeg.x = -3.4F;
         this.leftLeg.x = 3.4F;
         this.rightLeg.y = this.leftLeg.y = 15.0F;
      }
      this.rightLeg.z = this.leftLeg.z = 0.1F;
      this.hat.copyFrom(this.head);
      float right = this.rightLeg.xRot, left = this.leftLeg.xRot, sway = Mth.sin(age * 0.06F) * 0.03F, run = Math.min(1.0F, pace);
      this.hang("skirt_right", Math.min(0.0F, right) - 0.04F - this.body.xRot, 0.0F);
      this.hang("skirt_left", Math.min(0.0F, left) - 0.04F - this.body.xRot, 0.0F);
      this.hang("skirt_back", Math.max(0.0F, Math.max(right, left)) * 0.8F + 0.05F + run * 0.15F + sway - Math.max(0.0F, lean) * 0.4F, 0.0F);
      this.hang("side_right", right * 0.4F - this.body.xRot * 0.5F, 0.06F + run * 0.05F);
      this.hang("side_left", left * 0.4F - this.body.xRot * 0.5F, -0.06F - run * 0.05F);
      this.hang("apron", Math.min(0.0F, Math.min(right, left)) * 0.9F - 0.05F - this.body.xRot, 0.0F);
      this.hang("apron_back", Math.max(0.0F, Math.max(right, left)) * 0.8F + 0.05F - Math.max(0.0F, lean) * 0.4F, 0.0F);
      this.hang("scarf_tail", -0.08F - this.body.xRot * 0.8F - run * 0.2F - sway, 0.05F);
      this.hang("rag", -this.leftArm.xRot, 0.0F);
      if (this.handle != null) {
         float straight = -this.handle.xRot - this.rightArm.xRot;
         this.hang("hook", straight, 0.0F);
         this.hang("pan_chain", straight, 0.0F);
      }
   }

   private void hang(String part, float x, float z) {
      ModelPart one = this.more.get(part);
      if (one != null) {
         one.xRot = x;
         one.zRot = z;
      }
   }

   /** Draws one of them, and over a guard's head how sure he is of having seen somebody. */
   static class Render<T extends LivingEntity> extends HumanoidMobRendererOf<T> {
      private final ResourceLocation skin;
      private final float size;
      private final boolean huge;

      Render(EntityRendererProvider.Context context, String name, List<TessParts.Part> parts, float size) {
         super(context, new FoeModel<>(context.bakeLayer(at(name)), parts), 0.48F * size);
         this.skin = Campaign.id("textures/entity/foes/" + name + ".png");
         this.size = 0.9375F * size;
         this.huge = size > 1.3F;
      }

      @Override
      public ResourceLocation getTextureLocation(T he) {
         return this.skin;
      }

      @Override
      protected void scale(T he, PoseStack stack, float partial) {
         if (he instanceof Foe foe) {
            float t = foe.since(partial);
            if (foe.act() == Foe.OUT) {
               float a = ease(t / 8.0F);
               stack.translate(0.0F, -0.14F * a, -0.85F * a);
               stack.mulPose(Axis.XP.rotationDegrees(-90.0F * a));
            } else if (foe.act() == Foe.DOWN) {
               stack.translate(0.0F, (this.huge ? 0.72F : 0.6F) * ease(t / (this.huge ? 10.0F : 6.0F)), 0.0F);
            }
         }
         stack.scale(this.size, this.size, this.size);
      }

      @Override
      public void render(T he, float yaw, float partial, PoseStack stack, MultiBufferSource buffers, int light) {
         super.render(he, yaw, partial, stack, buffers, light);
         if (!(he instanceof Foe foe) || foe.notice() < 8 || foe.beaten()) {
            return;
         }
         // an eye that opens: grey, then gold, then red
         float sure = foe.notice() / 100.0F;
         boolean seen = foe.notice() >= 90 || foe.act() != Foe.STAND && foe.act() != Foe.LOOK;
         int rgb = seen ? 0xE8503A : sure > 0.35F ? 0xFFC24A : 0xD8DEE4;
         Font font = this.getFont();
         String mark = seen ? "!" : "?";
         stack.pushPose();
         stack.translate(0.0F, he.getBbHeight() + 0.75F, 0.0F);
         stack.mulPose(this.entityRenderDispatcher.cameraOrientation());
         float big = 0.045F + 0.02F * sure;
         stack.scale(big, -big, big);
         float x = -font.width(mark) / 2.0F;
         int alpha = (int)(120 + 135 * Math.min(1.0F, sure * 1.5F)) << 24;
         font.drawInBatch8xOutline(net.minecraft.network.chat.Component.literal(mark).getVisualOrderText(), x, -4.0F, alpha | rgb, alpha | 0x120C08, stack.last().pose(), buffers, LightTexture.FULL_BRIGHT);
         stack.popPose();
      }
   }

   /** The stand-ins on the chain: a few faces and shirts. */
   static final class People extends HumanoidMobRendererOf<com.huntercampaign.foes.Captive> {
      static final int LOOKS = 4;

      People(EntityRendererProvider.Context context) {
         super(context, new FoeModel<>(context.bakeLayer(at("captive")), FoeParts.CAPTIVE), 0.45F);
      }

      @Override
      public ResourceLocation getTextureLocation(com.huntercampaign.foes.Captive one) {
         return Campaign.id("textures/entity/foes/captive" + Math.floorMod(one.look(), LOOKS) + ".png");
      }

      @Override
      protected void scale(com.huntercampaign.foes.Captive one, PoseStack stack, float partial) {
         float tall = 0.9375F - 0.02F * (one.look() * 7 % 4);
         stack.scale(tall, tall, tall);
      }
   }

   /** The game's own renderer wants a Mob; this only says so once. */
   abstract static class HumanoidMobRendererOf<T extends LivingEntity> extends net.minecraft.client.renderer.entity.LivingEntityRenderer<T, FoeModel<T>> {
      HumanoidMobRendererOf(EntityRendererProvider.Context context, FoeModel<T> model, float shadow) {
         super(context, model, shadow);
      }

      @Override
      protected boolean shouldShowName(T one) {
         return super.shouldShowName(one) && one.hasCustomName();
      }
   }
}
