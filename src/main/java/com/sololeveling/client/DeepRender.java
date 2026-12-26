package com.sololeveling.client;

import static com.sololeveling.client.DeepArt.hold;
import static com.sololeveling.client.DeepArt.ramp;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.sololeveling.Deep;
import com.sololeveling.DeepBoss;
import com.sololeveling.FirstPatient;
import com.sololeveling.HallProp;
import com.sololeveling.HeadSurgeon;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.InventoryMenu;

/** How the descent's bosses and props move. Every attack's shape follows the moment the server says it began. */
final class DeepRender {
   private DeepRender() {
   }

   static void register(net.neoforged.neoforge.client.event.EntityRenderersEvent.RegisterRenderers event) {
      event.registerEntityRenderer(Deep.PROP.get(), Props::new);
      event.registerEntityRenderer(Deep.SURGEON.get(), Surgeon::new);
      event.registerEntityRenderer(Deep.PATIENT.get(), Patient::new);
      FloorRender.register(event);
   }

   private static float sin(float t) {
      return Mth.sin(t);
   }

   private abstract static class Boss<T extends DeepBoss> extends EntityRenderer<T> {
      Boss(EntityRendererProvider.Context context) {
         super(context);
      }

      @Override
      public ResourceLocation getTextureLocation(T entity) {
         return InventoryMenu.BLOCK_ATLAS;
      }

      /** The shape to draw now, or null. */
      abstract String shape(T boss);

      abstract float scale(T boss);

      /** Turns the bones; may move the whole. */
      abstract void pose(T boss, DeepArt.Pose p, PoseStack stack, float partial, float age);

      @Override
      public void render(T boss, float yaw, float partial, PoseStack stack, MultiBufferSource buffers, int light) {
         DeepArt.Shape shape = DeepArt.shape(this.shape(boss));
         if (shape != null) {
            stack.pushPose();
            stack.mulPose(Axis.YP.rotationDegrees(-Mth.rotLerp(partial, boss.yBodyRotO, boss.yBodyRot)));
            DeepArt.Pose p = new DeepArt.Pose(shape.skin);
            float age = boss.tickCount + partial;
            this.pose(boss, p, stack, partial, age);
            float s = this.scale(boss);
            stack.scale(s, s, s);
            // never quite black: his own lights are on him
            int seen = LightTexture.pack(Math.max(LightTexture.block(light), 7), LightTexture.sky(light));
            DeepArt.drawKept(shape, p, stack, buffers, seen, LivingEntityRenderer.getOverlayCoords(boss, 0.0F));
            stack.popPose();
         }
         super.render(boss, yaw, partial, stack, buffers, light);
      }
   }

   // ---------------------------------------------------------------- the Head Surgeon

   private static final class Surgeon extends Boss<HeadSurgeon> {
      Surgeon(EntityRendererProvider.Context context) {
         super(context);
         this.shadowRadius = 1.4F;
      }

      @Override
      String shape(HeadSurgeon boss) {
         return "surgeon";
      }

      @Override
      float scale(HeadSurgeon boss) {
         return 1.6F;
      }

      @Override
      void pose(HeadSurgeon b, DeepArt.Pose p, PoseStack stack, float partial, float age) {
         int act = b.act();
         float t = b.acting(partial);
         float walk = Math.min(1.0F, b.walkAnimation.speed(partial)), step = b.walkAnimation.position(partial) * 0.62F;
         // breath, and a gait that is a little too even
         p.turn("body", 1.5F * sin(age * 0.07F) + 5 * walk, 2.5F * walk * sin(step), 0);
         p.turn("skirt", -4 * walk + 2 * sin(age * 0.07F + 1), 0, 2 * sin(age * 0.05F));
         p.turn("legL", 26 * walk * sin(step), 0, 0).turn("legR", -26 * walk * sin(step), 0, 0);
         p.turn("armL", -16 * walk * sin(step) - 4, 0, -2).turn("armR", 16 * walk * sin(step) - 4, 0, 2);
         p.turn("head", 3 * sin(age * 0.05F) + b.getViewXRot(partial) * 0.5F, 7 * sin(age * 0.023F), 5 * sin(age * 0.031F));
         for (int i = 0; i < 4; i++) {
            // the arms are never still, and never in time with each other
            float o = i * 1.7F;
            p.turn("m" + i, 5 * sin(age * 0.06F + o), 6 * sin(age * 0.043F + o), 4 * sin(age * 0.05F + o * 2));
            p.turn("m" + i + "b", 7 * sin(age * 0.055F + o + 1), 5 * sin(age * 0.07F + o), 0);
            p.turn("m" + i + "c", 8 * sin(age * 0.08F + o), 0, 6 * sin(age * 0.06F + o));
         }
         p.turn("blade", 0, 0, age * 9);
         p.hide("chain");
         switch (act) {
            case DeepBoss.SLEEP, DeepBoss.WAKE -> {
               // bent over the table with his back turned, his arms folded like a dead spider's
               float d = act == DeepBoss.WAKE ? 1 - ramp(t, 8, 46) : 1;
               stack.mulPose(Axis.YP.rotationDegrees(180 * (act == DeepBoss.WAKE ? 1 - ramp(t, 14, 44) : 1)));
               p.turn("body", 26 * d, 0, 0).turn("head", 22 * d, 0, 0).turn("armL", -50 * d, 0, 0).turn("armR", -50 * d, 0, 0).turn("legL", 0, 0, 0);
               for (int i = 0; i < 4; i++) {
                  float s = i % 2 == 0 ? 1 : -1;
                  p.turn("m" + i, 20 * d, 0, s * (i < 2 ? 46 : 34) * d).turn("m" + i + "b", 40 * d, s * -50 * d, 0);
               }
               float flare = act == DeepBoss.WAKE ? hold(t, 30, 44, 50, 60) : 0;
               for (int i = 0; i < 4; i++) {
                  p.turn("m" + i, 0, 0, (i % 2 == 0 ? -1 : 1) * 22 * flare);
               }
            }
            case DeepBoss.REEL -> {
               float d = hold(Math.max(0, t), 0, 6, 26, 40);
               p.turn("body", -22 * d, 8 * d, 0).turn("head", -20 * d, 0, 14 * d).turn("armL", 30 * d, 0, -30 * d).turn("armR", 24 * d, 0, 34 * d);
               for (int i = 0; i < 4; i++) {
                  p.turn("m" + i, 24 * d, 0, (i % 2 == 0 ? 1 : -1) * 26 * d).turn("m" + i + "b", 30 * d, 0, 0);
               }
            }
            case HeadSurgeon.SCALPEL -> {
               float up = hold(t, 0, 8, 8, 12), one = hold(t, 8, 12, 14, 19), two = hold(t, 19, 23, 26, 32);
               p.turn("armL", -96 * up - 60 * one - 74 * two, 44 * up - 52 * one + 50 * two, 0).turn("foreL", -26 * up + 18 * one, 0, 0);
               p.turn("body", 6 * one + 10 * two, 22 * up - 30 * one + 24 * two, 0);
            }
            case HeadSurgeon.SAW -> {
               float back = hold(t, 0, 17, 19, 23), cut = hold(t, 19, 25, 29, 39);
               p.turn("body", 4 * back + 12 * cut, -70 * back + 95 * cut, 0);
               p.turn("m1", -20 * back + 58 * cut, -20 * back + 30 * cut, -12 * back - 22 * cut).turn("m1b", 26 * cut, -30 * back + 36 * cut, 0).turn("m1c", 20 * cut, 0, 0);
               p.turn("blade", 0, 0, t * 55);
            }
            case HeadSurgeon.HOOK -> {
               float back = hold(t, 0, 14, 16, 18), out = hold(t, 16, 19, 21, 31);
               p.turn("body", -6 * back + 14 * out, -28 * back + 16 * out, 0).turn("m2", -30 * back + 10 * out, 26 * back + 40 * out, 0).turn("m2b", 0, 40 * out, 0);
               if (out > 0.02F) {
                  p.move("m2c", 0, -0.4F * out, 12.5F * out);
                  p.mode("chain", 0).move("chain", 0, -0.2F * out, 0).size("chain", 1, 1, 12.5F * out);
               }
            }
            case HeadSurgeon.NEEDLE -> {
               float back = hold(t, 0, 11, 13, 15), out = hold(t, 13, 16, 20, 30);
               p.turn("body", -10 * back + 24 * out, 14 * back - 14 * out, 0).turn("m3", -26 * back + 24 * out, 12 * back - 26 * out, 10 * back).turn("m3b", -20 * back, -30 * out, 0);
               p.move("m3c", -0.4F * out, 0.2F * back - 0.5F * out, -0.5F * back + 2.4F * out).turn("m3c", 30 * back - 34 * out, 0, 0);
            }
            case HeadSurgeon.LANTERN -> {
               float up = hold(t, 0, 10, 11, 15), out = hold(t, 11, 15, 20, 34);
               p.turn("body", -8 * up + 12 * out, 0, 0).turn("m0", -44 * up + 56 * out, 0, 10 * up).turn("m0b", -30 * up + 30 * out, 0, 0).turn("m0c", 40 * up, 0, 0);
            }
            case HeadSurgeon.STITCH -> {
               float d = ramp(t, 0, 10);
               stack.mulPose(Axis.YP.rotationDegrees(180 * d));
               p.turn("body", 24 * d, 0, 3 * sin(age * 0.5F)).turn("head", 14 * d, 0, 0).turn("armL", (-50 + 9 * sin(age * 0.6F)) * d, 0, 0).turn("armR", (-50 + 9 * sin(age * 0.6F + 2)) * d, 0, 0);
               for (int i = 0; i < 4; i++) {
                  float s = i % 2 == 0 ? 1 : -1;
                  p.turn("m" + i, (30 + 6 * sin(age * 0.7F + i)) * d, 0, s * 20 * d).turn("m" + i + "b", 34 * d, s * -44 * d, 0).turn("m" + i + "c", 14 * sin(age * 0.9F + i * 2), 0, 0);
               }
            }
            case HeadSurgeon.DARK -> {
               float d = hold(t, 2, 16, 40, 50);
               p.turn("body", -14 * d, 0, 0).turn("head", -26 * d, 0, 0).turn("armL", -20 * d, 0, -40 * d).turn("armR", -20 * d, 0, 40 * d);
               for (int i = 0; i < 4; i++) {
                  p.turn("m" + i, -12 * d, 0, (i % 2 == 0 ? -1 : 1) * 24 * d);
               }
            }
            default -> {
            }
         }
         for (int i = 0; i < 4; i++) {
            if (b.flag(i)) {
               // broken off at the elbow; the stump twitches
               p.hide("m" + i + "b").turn("m" + i, 14 + 5 * sin(age * 0.9F + i), 0, (i % 2 == 0 ? 1 : -1) * 38);
               if (i == 2) {
                  p.hide("chain");
               }
            }
         }
         if (b.deathTime > 0) {
            float d = ramp(b.deathTime + partial, 0, 34);
            stack.translate(0, -0.9 * d, 0);
            stack.mulPose(Axis.XP.rotationDegrees(-10 * d));
            p.turn("body", 58 * d, 0, 10 * d).turn("head", 34 * d, 0, 0).turn("legL", -70 * d, 0, 0).turn("legR", -58 * d, 0, 0);
            for (int i = 0; i < 4; i++) {
               p.turn("m" + i, 40 * d, 0, (i % 2 == 0 ? 1 : -1) * 50 * d);
            }
            p.mode("head", 1).mode("m0c", 1);
         }
      }
   }

   // ---------------------------------------------------------------- the First Patient

   private static final class Patient extends Boss<FirstPatient> {
      Patient(EntityRendererProvider.Context context) {
         super(context);
         this.shadowRadius = 1.6F;
      }

      @Override
      public boolean shouldRender(FirstPatient boss, net.minecraft.client.renderer.culling.Frustum frustum, double x, double y, double z) {
         return true;
      }

      @Override
      String shape(FirstPatient boss) {
         return boss.form() == FirstPatient.RISEN ? "risen" : boss.form() == FirstPatient.KNIGHT ? "knight" : "bed";
      }

      @Override
      float scale(FirstPatient boss) {
         return boss.form() == FirstPatient.RISEN ? 3.3F : boss.form() == FirstPatient.KNIGHT ? 1.15F : 1.9F;
      }

      @Override
      void pose(FirstPatient b, DeepArt.Pose p, PoseStack stack, float partial, float age) {
         float t = b.acting(partial);
         if (b.form() == FirstPatient.BED) {
            this.king(b, p, stack, t, age);
         } else if (b.form() == FirstPatient.KNIGHT) {
            this.knight(b, p, stack, partial, t, age);
         } else {
            this.risen(b, p, stack, partial, t, age);
         }
      }

      private void king(FirstPatient b, DeepArt.Pose p, PoseStack stack, float t, float age) {
         int act = b.act();
         p.hide("poles");
         if (DeepMood.near(HallProp.CATHEDRAL) != null) {
            // the hall has the bed; he lies a little behind where he can be struck
            p.hide("bed");
            stack.translate(-0.5, 0, -3.5);
         }
         float breath = sin(age * 0.05F);
         p.turn("king", 0.8F * breath, 0, 0);
         p.turn("head", act == DeepBoss.SLEEP ? 24 + breath : 8 + 2 * breath, act == DeepBoss.SLEEP ? 0 : 8 * sin(age * 0.021F), act == DeepBoss.SLEEP ? 10 : 3 * breath);
         for (int i = 0; i < 4; i++) {
            if (act != FirstPatient.HEAVE || t >= 30 + i * 8) {
               p.hide("rubble" + i);
            } else {
               // up beside the bed, turning, and a jerk back before each goes
               float up = ramp(t, 2 + i * 3, 25 + i * 4), back = ramp(t, 25 + i * 8, 30 + i * 8);
               p.move("rubble" + i, 0, (i < 2 ? 4.3F : 5.3F) * up + 0.08F * sin(age * 0.2F + i * 2), -0.7F * back).turn("rubble" + i, 24 * up * sin(age * 0.05F + i), 80 * up + age * 1.6F, 14 * sin(age * 0.07F + i * 2) * up);
            }
         }
         if (act == FirstPatient.HEAVE) {
            float d = hold(t, 0, 22, 58, 75), flick = 0;
            for (int i = 0; i < 4; i++) {
               flick += hold(t, 27 + i * 8, 30 + i * 8, 31 + i * 8, 35 + i * 8);
            }
            p.turn("handL", (-86 + 34 * flick) * d, 0, -26 * d).turn("handR", (-86 + 34 * flick) * d, 0, 26 * d);
            p.turn("head", (-20 + 16 * flick) * d, 0, 0).turn("king", (-6 + 9 * flick) * d, 0, 1.4F * sin(age * 1.7F) * d);
         }
         if (act == FirstPatient.BURSTS || act == FirstPatient.CROSS) {
            float d = hold(t, 0, 8, 46, 66);
            p.turn("handL", -30 * d, 0, -8 * d).turn("handR", -30 * d, 0, 8 * d);
            p.turn("head", -26 * d, 0, 0).turn("king", -4 * d, 0, 1.2F * sin(age * 1.4F) * d);
         } else if (act == FirstPatient.SHELL) {
            float d = ramp(t, 0, 40);
            p.turn("king", -8 * d, 0, 3 * sin(age * 2) * d).turn("head", -34 * d, 0, 0).move("king", 0, 0.5F * d, 0);
         }
      }

      private void knight(FirstPatient b, DeepArt.Pose p, PoseStack stack, float partial, float t, float age) {
         int act = b.act();
         float walk = Math.min(1.0F, b.walkAnimation.speed(partial)), step = b.walkAnimation.position(partial) * 0.5F;
         p.turn("legL", 22 * walk * sin(step), 0, 0).turn("legR", -22 * walk * sin(step), 0, 0);
         p.turn("shinL", 14 * walk * Math.max(0, -sin(step)), 0, 0).turn("shinR", 14 * walk * Math.max(0, sin(step)), 0, 0);
         p.turn("body", 1.4F * sin(age * 0.06F) + 3 * walk, 3 * walk * sin(step), 0).turn("cape", 10 * walk + 3 * sin(age * 0.05F), 0, 2 * sin(age * 0.037F));
         p.turn("armL", -6 + 2 * sin(age * 0.06F), 0, -3).turn("armR", 12 * walk * sin(step), 0, 3).turn("head", 3 * sin(age * 0.04F), 5 * sin(age * 0.027F), 0);
         switch (act) {
            case DeepBoss.REEL -> {
               float d = hold(t, 0, 5, 26, 38);
               p.turn("body", -20 * d, 0, 8 * d).turn("head", -16 * d, 0, 0).turn("armL", 24 * d, 0, -34 * d).turn("armR", 14 * d, 0, 36 * d);
            }
            case FirstPatient.SHELL -> {
               // up out of a crouch, crystal still closing on him
               float d = 1 - ramp(t, 50, 74);
               stack.translate(0, -0.9 * d, 0);
               p.turn("legL", -58 * d, 0, 0).turn("shinL", 86 * d, 0, 0).turn("legR", 8 * d, 0, 0).turn("shinR", 74 * d, 0, 0).turn("body", 34 * d, 0, 0).turn("armL", -40 * d, 0, 0);
            }
            case FirstPatient.CLEAVE -> {
               float up = hold(t, 0, 16, 21, 25), down = hold(t, 21, 25, 32, 45);
               p.turn("body", -14 * up + 30 * down, 10 * up, 0).turn("armL", -168 * up - 62 * down, 0, 12 * up).turn("foreL", -26 * up - 14 * down, 0, 0).turn("armR", -50 * up, 0, 0);
               p.turn("legR", -24 * down, 0, 0).turn("cape", -14 * up + 26 * down, 0, 0);
            }
            case FirstPatient.SWEEP -> {
               float back = hold(t, 0, 14, 15, 19), cut = hold(t, 15, 21, 24, 35);
               p.turn("body", 8 * cut, 78 * back - 84 * cut, 0).turn("armL", -74 * back - 78 * cut, 0, -18 * back).turn("foreL", -12 * back - 16 * cut, 0, 0).turn("cape", 0, -30 * back + 30 * cut, 0);
            }
            case FirstPatient.LUNGE -> {
               float back = hold(t, 0, 16, 18, 21), out = hold(t, 18, 21, 28, 39);
               p.turn("body", 12 * back + 30 * out, 34 * back - 26 * out, 0).turn("armL", 20 * back - 88 * out, 0, 0).turn("foreL", -30 * back - 6 * out, 0, 0).turn("legL", 30 * out, 0, 0).turn("legR", -34 * out, 0, 0).turn("cape", 40 * out, 0, 0);
            }
            case FirstPatient.QUAKE -> {
               float up = hold(t, 0, 16, 19, 22), down = hold(t, 19, 22, 34, 47);
               stack.translate(0, 0.7 * up - 0.5 * down, 0);
               p.turn("body", -10 * up + 34 * down, 0, 0).turn("armL", -96 * up - 26 * down, 0, 0).turn("foreL", -40 * up, 0, 0).turn("armR", -90 * up - 30 * down, -20 * down, 0).turn("legL", -30 * down, 0, 0).turn("shinL", 46 * down, 0, 0).turn("shinR", 30 * down, 0, 0);
            }
            case FirstPatient.BEDS -> {
               float up = hold(t, 0, 9, 11, 16), down = hold(t, 11, 16, 34, 52);
               p.turn("body", -8 * up, -14 * up, 0).turn("armR", -160 * up - 40 * down, 0, 14 * up).turn("head", -22 * up, 0, 0);
            }
            case FirstPatient.HURL -> {
               for (int k = 0; k < 2; k++) {
                  float u = t - 26 * k, dig = hold(u, 0, 8, 11, 17), up = hold(u, 11, 19, 21, 24), out = hold(u, 21, 25, 28, k == 0 ? 35 : 41);
                  stack.translate(0, -0.85 * dig, 0);
                  p.turn("legL", -58 * dig - 26 * out, 0, 0).turn("shinL", 86 * dig + 20 * out, 0, 0).turn("legR", 10 * dig + 16 * out, 0, 0).turn("shinR", 70 * dig, 0, 0);
                  p.turn("body", 38 * dig - 16 * up + 30 * out, -16 * dig - 22 * up + 24 * out, 0).turn("cape", -14 * up + 28 * out, 0, 0);
                  p.turn("armR", -34 * dig - 162 * up - 64 * out, 0, 8 * up).turn("foreR", 10 * dig - 16 * up - 6 * out, 0, 0).turn("armL", 18 * dig - 34 * up + 30 * out, 0, -14 * up).turn("head", -20 * dig, 0, 0);
               }
            }
            case FirstPatient.GRASP -> {
               boolean one = b.flag(FirstPatient.ONE), two = b.flag(FirstPatient.TWO);
               float wide = hold(t, 0, 14, 18, 22), shut = hold(t, 18, 22, 46, 62), held = ramp(t, 22, 27) * (1 - ramp(t, 45, 47));
               // two are held out to either side, then brought together
               float apart = two ? ramp(t, 22, 27) * (1 - ramp(t, 40, 45)) : 0, clash = hold(t, 43, 46, 50, 62), up = one ? held : 0;
               p.turn("body", -12 * wide + 16 * shut + 10 * clash - 20 * up, -12 * up, 0).turn("legL", -20 * shut, 0, 0).turn("legR", 16 * shut, 0, 0).turn("cape", 16 * shut - 8 * wide, 0, 0).turn("head", -6 * wide + 6 * clash, 0, 0);
               p.turn("armR", -58 * wide - 82 * shut - 40 * up, 0, 56 * wide - 10 * shut + 40 * apart).turn("foreR", -24 * wide - 14 * shut + 10 * clash, 0, 0);
               p.turn("armL", -50 * wide - 74 * shut + 70 * up, 0, -52 * wide + 10 * shut - 40 * apart).turn("foreL", -14 * wide - 10 * shut, 0, 0);
            }
            case FirstPatient.LEAP -> {
               float low = hold(t, 0, 12, 14, 18), air = hold(t, 14, 19, 31, 36), land = hold(t, 32, 37, 45, 57);
               stack.translate(0, -0.95 * low - 0.8 * land, 0);
               p.turn("legL", -60 * low - 52 * air - 60 * land, 0, 0).turn("shinL", 88 * low + 64 * air + 84 * land, 0, 0).turn("legR", -8 * low + 24 * air + 10 * land, 0, 0).turn("shinR", 76 * low + 46 * air + 70 * land, 0, 0);
               p.turn("body", 34 * low - 10 * air + 36 * land, 0, 0).turn("head", -26 * low + 12 * air, 0, 0).turn("cape", 10 * low + 52 * air - 14 * land, 0, 4 * sin(age * 0.9F) * air);
               p.turn("armL", 34 * low - 166 * air - 58 * land, 0, 10 * air).turn("foreL", -22 * air - 8 * land, 0, 0).turn("armR", 34 * low - 40 * air + 20 * land, 0, 30 * air + 24 * land);
            }
            case FirstPatient.TEAR -> {
               float d = ramp(t, 0, 24), up = ramp(t, 84, 124);
               stack.translate(0, -0.85 * d + 2.6 * up, 0);
               p.turn("legL", -62 * d, 0, 0).turn("shinL", 88 * d, 0, 0).turn("shinR", 76 * d, 0, 0).turn("body", 30 * d - 60 * up, 0, 2 * sin(age * 2.3F) * d).turn("armL", -34 * d, 0, -60 * up).turn("armR", -20 * d, 0, 60 * up).turn("head", 20 * d - 50 * up, 0, 0);
            }
            default -> {
            }
         }
         for (int i = 0; i < 4; i++) {
            if (b.flag(i)) {
               p.hide("plate" + i);
            }
         }
         if (act != FirstPatient.HURL || !(t >= 9 && t < 24 || t >= 35 && t < 50)) {
            p.hide("slab");
         }
      }

      private void risen(FirstPatient b, DeepArt.Pose p, PoseStack stack, float partial, float t, float age) {
         int act = b.act();
         float open = act == FirstPatient.OPEN ? ramp(t, 0, 24) : act == DeepBoss.REST ? 1 - ramp(t, 0, 24) : 0, beat = Math.max(0, sin(age * 0.33F));
         // his heart is where the entity is: the body hangs round it, and falls forward over the rim when he is spent
         stack.translate(0, 3.0, 0);
         stack.mulPose(Axis.XP.rotationDegrees(6 + 30 * open));
         stack.translate(0, -65 / 16.0 * 3.3, -3.4 * open);
         for (int k = 0; k < 3; k++) {
            float flap = 11 * sin(age * 0.07F - k * 0.5F), droop = 26 * open;
            p.turn("wingL" + k, 0, 8 * sin(age * 0.05F + k), flap + droop).turn("wingR" + k, 0, -8 * sin(age * 0.05F + k), -flap - droop);
         }
         p.turn("tail", 9 * sin(age * 0.045F) - 26 * open, 0, 5 * sin(age * 0.033F)).turn("tubes", 12 * sin(age * 0.04F + 1) - 20 * open, 0, 0);
         p.turn("halo", 0, 0, age * 0.5F + open * 14).turn("head", 4 * sin(age * 0.04F) + 24 * open, 8 * sin(age * 0.02F), 10 * open);
         float swell = 1 + 0.05F * beat + open * (0.18F + 0.22F * beat);
         p.size("heart", swell, swell, swell);
         for (int i = 0; i < 4; i++) {
            float s = i % 2 == 0 ? -1 : 1;
            p.turn("arm" + i, 6 * sin(age * 0.05F + i * 1.3F) - 20 * open, 0, s * (6 * sin(age * 0.04F + i) - 16 * open)).turn("fore" + i, 8 * sin(age * 0.06F + i), 0, 0);
         }
         switch (act) {
            case FirstPatient.ARISE -> {
               float d = 1 - ramp(t, 10, 60);
               for (int k = 0; k < 3; k++) {
                  p.turn("wingL" + k, 0, -76 * d, 40 * d).turn("wingR" + k, 0, 76 * d, -40 * d);
               }
               p.turn("head", 40 * d, 0, 0);
            }
            case FirstPatient.VOLLEY -> {
               float d = 0;
               for (int i = 0; i < 3; i++) {
                  d += hold(t, 2 + i * 20, 10 + i * 20, 12 + i * 20, 16 + i * 20) - 0.8F * hold(t, 12 + i * 20, 16 + i * 20, 17 + i * 20, 22 + i * 20);
               }
               for (int k = 0; k < 3; k++) {
                  p.turn("wingL" + k, 0, 30 * d, -26 * d).turn("wingR" + k, 0, -30 * d, 26 * d);
               }
               p.turn("body", -8 * d, 0, 0);
            }
            case FirstPatient.HANDS -> {
               float d = hold(t, 0, 10, 80, 100);
               for (int i = 0; i < 4; i++) {
                  float strike = Math.max(0, sin((t - 8 - i * 4) * 0.39F));
                  p.turn("arm" + i, (-30 - 46 * strike) * d, 0, 0).turn("fore" + i, (-20 + 50 * strike) * d, 0, 0);
               }
               p.turn("body", 10 * d, 0, 0);
            }
            case FirstPatient.CROWN -> {
               float d = hold(t, 0, 22, 140, 162);
               p.turn("halo", 0, 0, t * t * 0.05F).size("halo", 1 + 0.35F * d, 1 + 0.35F * d, 1).move("halo", 0, 0.8F * d, 0.6F * d);
               p.turn("arm0", -50 * d, 0, -40 * d).turn("arm1", -50 * d, 0, 40 * d).turn("head", -18 * d, 0, 0);
            }
            case FirstPatient.ROCKS -> {
               float lean = hold(t, 0, 14, 16, 26);
               p.turn("body", 14 * lean, 0, 0).turn("head", 12 * lean, 0, 0);
               for (int i = 0; i < 4; i++) {
                  // down for a piece, up with it, and over the top, one hand after the other
                  float s = i % 2 == 0 ? -1 : 1, go = 34 + i * 10, up = hold(t, 16, 28, go - 3, go), out = hold(t, go - 3, go + 1, go + 4, go + 14);
                  p.turn("arm" + i, 46 * lean - 58 * up + 34 * out, s * -22 * out, s * 12 * up).turn("fore" + i, 20 * lean - 44 * up + 36 * out, 0, 0);
                  p.turn("body", 5 * out, s * -9 * out, 0);
               }
            }
            case FirstPatient.CLAP -> {
               // the hands on the island do as his own do: out, shut, together
               float wide = hold(t, 0, 24, 52, 62), shut = hold(t, 34, 38, 66, 80), clash = hold(t, 53, 66, 70, 79);
               p.turn("body", -8 * wide + 14 * clash, 0, 0).turn("head", 10 * wide, 0, 0);
               for (int i = 0; i < 2; i++) {
                  float s = i == 0 ? -1 : 1;
                  p.turn("arm" + i, -26 * wide - 34 * clash, s * 30 * wide - s * 62 * clash, s * 14 * wide).turn("fore" + i, 14 * wide - 34 * shut, 0, 0);
                  p.turn("arm" + (i + 2), 16 * wide, s * 12 * wide, 0);
               }
               for (int k = 0; k < 3; k++) {
                  p.turn("wingL" + k, 0, 24 * clash - 14 * wide, 0).turn("wingR" + k, 0, -24 * clash + 14 * wide, 0);
               }
            }
            default -> {
            }
         }
         for (int i = 0; i < 4; i++) {
            if (act != FirstPatient.ROCKS || t < 14 || t >= 34 + i * 10) {
               p.hide("rock" + i);
            }
         }
         if (b.deathTime > 0) {
            float d = ramp(b.deathTime + partial, 0, 60);
            stack.translate(0, -16 * d * d, -4 * d);
            p.turn("body", 30 * d, 0, 26 * d).turn("halo", 90 * d, 0, 0).move("halo", 0, 2 * d, 3 * d);
            for (int k = 0; k < 3; k++) {
               p.turn("wingL" + k, 0, 0, 60 * d).turn("wingR" + k, 0, 0, -60 * d);
            }
            p.mode("heart", 1).mode("head", 1);
         }
      }
   }

   // ---------------------------------------------------------------- halls and props

   private static final class Props extends EntityRenderer<HallProp> {
      /** When this client saw each hung bed let go. */
      private final Map<Integer, Float> falling = new HashMap<>();
      private int of = -1;
      private final int[][] seen = new int[8][];
      private final long[] looked = new long[8];

      Props(EntityRendererProvider.Context context) {
         super(context);
      }

      @Override
      public ResourceLocation getTextureLocation(HallProp entity) {
         return InventoryMenu.BLOCK_ATLAS;
      }

      private static String name(HallProp prop) {
         return switch (prop.kind()) {
            case HallProp.THEATRE -> "theatre";
            case HallProp.CATHEDRAL -> "cathedral";
            case HallProp.VOID -> "void";
            case HallProp.CAR -> "car";
            case HallProp.FEED -> "feed" + (prop.state() & 3);
            case HallProp.ANCHOR -> "anchor" + (prop.state() & 3);
            case HallProp.STRIKE -> "strike";
            case HallProp.HAND -> "hand";
            case HallProp.SPIKE -> prop.state() == 4 ? "lance" : "spike" + (prop.state() & 3);
            default -> null;
         };
      }

      @Override
      public void render(HallProp prop, float yaw, float partial, PoseStack stack, MultiBufferSource buffers, int light) {
         String name = name(prop);
         DeepArt.Shape shape = name == null ? null : DeepArt.shape(name);
         if (shape == null) {
            return;
         }
         DeepArt.Pose p = new DeepArt.Pose(shape.skin);
         float age = prop.tickCount + partial, since = Math.max(0, prop.since(partial));
         stack.pushPose();
         switch (prop.kind()) {
            case HallProp.THEATRE -> this.theatre(prop, p, age, since);
            case HallProp.CATHEDRAL -> this.cathedral(prop, p, age);
            case HallProp.VOID -> this.island(prop, p, age);
            case HallProp.CAR -> {
               // it lands, and the gate goes up
               p.move("gate", 0, 2.9F * ramp(since, 14, 34), 0);
               stack.translate(0.012 * sin(age * 0.9F) * (1 - ramp(since, 0, 20)), 0, 0);
            }
            case HallProp.FEED, HallProp.ANCHOR -> {
               // struck, it shakes
               float shake = age > 8 && since < 8 ? (8 - since) * 0.02F : 0;
               stack.translate(shake * sin(age * 9), 0, shake * sin(age * 7));
            }
            case HallProp.STRIKE -> {
               float hit = prop.state(), up = 1 - ramp(since, hit - 7, hit) + ramp(since, hit + 9, hit + 24);
               stack.translate(0, 44 * up, 0);
            }
            case HallProp.HAND -> {
               float hit = prop.state(), out = ramp(since, hit - 6, hit) * (1 - ramp(since, hit + 22, hit + 32)), shut = hold(since, hit, hit + 5, hit + 18, hit + 24);
               stack.translate(0, -5.5 + 5.5 * out, 0);
               for (int i = 0; i < 5; i++) {
                  p.turn("f" + i, (i == 4 ? -10 : -42) * shut + 16, 0, i == 4 ? 40 * shut : 0).turn("g" + i, -70 * shut, 0, 0);
               }
            }
            case HallProp.SPIKE -> {
               if (prop.state() == 4) {
                  float down = ramp(since, 0, 2);
                  stack.translate(0, 9 * (1 - down) - 5 * ramp(since, 16, 26), 0);
               } else {
                  float s = ramp(since, 0, 4) * (1 - ramp(since, 22, 34));
                  stack.scale(0.6F + 0.4F * s, Math.max(0.02F, s), 0.6F + 0.4F * s);
               }
            }
            default -> {
            }
         }
         boolean hall = prop.kind() <= HallProp.VOID;
         if (hall) {
            DeepArt.draw(shape, p, stack, buffers, this.lights(prop, shape), OverlayTexture.NO_OVERLAY, true);
         } else {
            DeepArt.drawKept(shape, p, stack, buffers, light, OverlayTexture.NO_OVERLAY);
         }
         stack.popPose();
      }

      /** Each part of a hall by the light at its own middle, looked up again now and then. */
      private DeepArt.Light lights(HallProp prop, DeepArt.Shape shape) {
         int k = prop.kind(), n = shape.skin.parts.size();
         long now = prop.level().getGameTime();
         boolean fresh = this.seen[k] == null || this.seen[k].length != n || now - this.looked[k] > 40 || now < this.looked[k];
         if (fresh) {
            this.looked[k] = now;
            this.seen[k] = new int[n];
            java.util.Arrays.fill(this.seen[k], -1);
         }
         int[] known = this.seen[k];
         return (x, y, z, part) -> {
            if (known[part] < 0) {
               int l = LevelRenderer.getLightColor(prop.level(), BlockPos.containing(prop.getX() + x, prop.getY() + y, prop.getZ() + z));
               known[part] = LightTexture.pack(Math.max(6, LightTexture.block(l)), LightTexture.sky(l));
            }
            return known[part];
         };
      }

      private void theatre(HallProp prop, DeepArt.Pose p, float age, float since) {
         HeadSurgeon boss = DeepMood.surgeon();
         boolean out = boss != null && boss.flag(HeadSurgeon.LAMP_OUT), second = boss != null && boss.flag(HeadSurgeon.SECOND);
         float[] speed = {0.5F, -0.8F, 0.55F, -0.9F, 1.1F};
         double[][] axis = {{34, -26, 33}, {15, -40, 40}, {-36, -28, 31}, {-18, -40, 41}, {0, -26, 48}};
         for (int i = 0; i < 5; i++) {
            // a wheel turns about its own axle, which leans: near enough by a turn in its plane
            this.spin(p, "gear" + i, axis[i], age * speed[i] * (second ? 2.4F : 1));
         }
         for (int i = 0; i < 4; i++) {
            float w = second ? 2.2F : 1;
            p.turn("arm" + i, 3 * w * sin(age * 0.021F * w + i), 0, 3 * w * sin(age * 0.017F * w + i * 2)).turn("arm" + i + "b", 5 * w * sin(age * 0.026F * w + i), 0, 4 * w * sin(age * 0.031F * w + i)).turn("arm" + i + "c", 6 * sin(age * 0.05F + i), 8 * sin(age * 0.03F + i), 0);
         }
         boolean swung = boss != null && (boss.act() == HeadSurgeon.DARK || out);
         float swing = 0.35F * sin(age * 0.02F);
         if (swung) {
            float d = boss.act() == HeadSurgeon.DARK ? ramp(boss.acting(0), 0, 24) : 1;
            swing += 9 * d * sin(age * 0.085F);
         }
         p.turn("lamp", swing * 0.4F, 0, swing);
         if (out) {
            p.mode("lamp", 1);
         } else if (swung && ((int)age * 7 % 5 == 0 || (int)(age * 1.7F) % 7 == 0)) {
            p.mode("lamp", 1);
         }
         if ((prop.state() & 1) != 0) {
            // the jar that gave way stands empty
            p.mode("bay0", 2);
         }
      }

      private void spin(DeepArt.Pose p, String bone, double[] n, float degrees) {
         // turning about an axis given as a vector, written as the three turns a bone knows
         org.joml.Quaternionf q = new org.joml.Quaternionf().fromAxisAngleDeg((float)n[0], (float)n[1], (float)n[2], degrees % 360);
         org.joml.Vector3f e = q.getEulerAnglesYXZ(new org.joml.Vector3f());
         p.turn(bone, (float)Math.toDegrees(e.x), (float)Math.toDegrees(e.y), (float)Math.toDegrees(e.z));
      }

      private void cathedral(HallProp prop, DeepArt.Pose p, float age) {
         if (this.of != prop.getId()) {
            this.of = prop.getId();
            this.falling.clear();
         }
         int waiting = 0;
         for (int i = 0; i < 22; i++) {
            String bone = "hung" + i;
            if ((prop.state() & 1 << i) == 0) {
               this.falling.remove(i);
               p.turn(bone, 0, 0, 0);
               continue;
            }
            int order = waiting++;
            float began = this.falling.computeIfAbsent(i, k -> age + 14 + order % 3 * 8), t = Math.max(0, age - began);
            double y = 13 + 22 * com.sololeveling.HallMath.hash(i, 3, 21);
            p.move(bone, 0, (float)-Math.min(y, 0.11 * t * t), 0);
         }
         p.turn("crystal", 0, 0, 0);
      }

      private void island(HallProp prop, DeepArt.Pose p, float age) {
         for (int i = 0; i < 6; i++) {
            p.move("drift" + i, 0, 2.2F * sin(age * 0.011F + i), 0).turn("drift" + i, 0, 1.6F * sin(age * 0.004F + i * 2), 0);
         }
         p.turn("belt", 0, age * 0.02F % 360, 0);
         if ((prop.state() & 1) != 0) {
            p.hide("ties").mode("moon", 1);
         }
      }

      @Override
      public boolean shouldRender(HallProp prop, net.minecraft.client.renderer.culling.Frustum frustum, double x, double y, double z) {
         return prop.kind() <= HallProp.VOID || super.shouldRender(prop, frustum, x, y, z);
      }
   }
}
