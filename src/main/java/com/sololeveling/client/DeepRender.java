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
import org.joml.Vector3f;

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

      /** The blade, the hook and the rail go far past him. */
      @Override
      public boolean shouldRender(HeadSurgeon boss, net.minecraft.client.renderer.culling.Frustum frustum, double x, double y, double z) {
         return boss.act() >= HeadSurgeon.ROLL || boss.act() == HeadSurgeon.HOOK || super.shouldRender(boss, frustum, x, y, z);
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
         p.hide("chain").hide("claw").hide("roller").hide("rail").hide("trolley");
         for (int i = 0; i < LINKS; i++) {
            p.hide("k" + i);
         }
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
               float up = hold(t, 0, 10, 10, 14), one = hold(t, 10, 14, 16, 21), two = hold(t, 21, 25, 28, 34);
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
               float back = hold(t, 0, 15, 18, 20), out = hold(t, 18, 21, 24, 33);
               p.turn("body", -6 * back + 14 * out, -28 * back + 16 * out, 0).turn("m2", -30 * back + 10 * out, 26 * back + 40 * out, 0).turn("m2b", 0, 40 * out, 0);
            }
            case HeadSurgeon.HAUL -> {
               // both hands on the chain, and leaning back on it
               float d = ramp(t, 0, 4), tug = Math.max(0, sin(t * 0.8F)) * d;
               p.turn("body", 10 * (1 - d) - 16 * d - 7 * tug, 12 * (1 - d), 0).turn("m2", 8 * (1 - d) - 14 * tug, 30 + 6 * tug, 0).turn("m2b", 0, 30, 0);
               p.turn("armL", (-70 + 22 * tug) * d, 14 * d, 0).turn("foreL", -24 * tug, 0, 0).turn("armR", (-70 - 22 * tug) * d, -14 * d, 0).turn("foreR", -24 * (d - tug), 0, 0);
               p.turn("legL", -16 * d, 0, 0).turn("legR", 18 * d, 0, 0).turn("head", 8 * d, 0, 0);
            }
            case HeadSurgeon.HOLD -> {
               // up on the hook, looked over, and drawn back
               float up = ramp(t, 0, 7), back = ramp(t, 13, HeadSurgeon.HELD_FOR - 1);
               p.turn("body", -16 + 12 * up - 12 * back, -34 * back, 0).turn("m2", -34 * up - 12 * back, 30 - 34 * back, 0).turn("m2b", -10 * up, 30, 0);
               p.turn("head", -14 * up, 20 * back, 9 * up).turn("armL", -34 * up, 0, -12 * up).turn("armR", -20 * up - 24 * back, 0, 16 * up);
               p.turn("legL", -16 * back, 0, 0).turn("legR", 18 * back, 0, 0);
            }
            case HeadSurgeon.THROW -> {
               float left = 1 - ramp(t, 0, 3), out = hold(t, 0, 3, 7, 16);
               p.turn("body", -16 * left + 32 * out, -34 * left + 30 * out, 0).turn("m2", -46 * left + 44 * out, -4 * left + 52 * out, 0).turn("m2b", -10 * left + 12 * out, 30, 0);
               p.turn("head", 0, 16 * left - 14 * out, 0).turn("armL", 30 * out, 0, -22 * out).turn("armR", -44 * left - 30 * out, 0, 0).turn("legL", -22 * out, 0, 0).turn("legR", 26 * out, 0, 0);
            }
            case HeadSurgeon.ROLL -> {
               // the blade drawn back low, spinning up; let go along the floor; the empty arm held out until it is home
               float back = hold(t, 0, 16, 21, 25), go = ramp(t, 21, 25), rest = ramp(t, 27, 36);
               p.turn("body", 10 * back + 26 * go * (1 - 0.7F * rest), -52 * back + 40 * go * (1 - rest), 0);
               p.turn("m1", 14 * back + 52 * go - 14 * rest, -34 * back + 26 * go, -26 * back - 14 * go).turn("m1b", 34 * back + 16 * go, -20 * back + 20 * go, 0).turn("m1c", 16 * go + 5 * sin(age * 0.5F) * rest, 0, 0);
               p.turn("armL", 24 * back - 30 * go, 0, -14 * back).turn("legL", -20 * go * (1 - rest), 0, 0).turn("legR", 22 * go * (1 - rest), 0, 0).turn("blade", 0, 0, t * (14 + 2 * Math.min(t, 24)));
            }
            case HeadSurgeon.RAIL -> {
               // two arms up to the carriage, the rest of him hanging
               float reach = ramp(t, 6, 16), off = ramp(t, 17, 24), land = b.under() ? b.when(partial) : -99, down = ramp(land, -5, 0), up = off * (1 - down);
               float squat = hold(land, -3, 1, 5, 15), sway = 7 * sin(age * 0.28F) * up;
               p.turn("body", 16 * up + sway + 34 * squat, 0, 5 * sin(age * 0.19F) * up).turn("skirt", 20 * up + sway, 0, 0).turn("head", -26 * reach * (1 - down) + 14 * squat, 0, 0);
               p.turn("legL", 24 * up + sway - 44 * squat, 0, 0).turn("legR", 12 * up - sway + 26 * squat, 0, 0);
               p.turn("armL", 20 * up - 60 * squat, 0, -26 * up).turn("armR", 26 * up - 50 * squat, 0, 26 * up);
               for (int i = 0; i < 2; i++) {
                  float s = i == 0 ? 1 : -1, d = reach * (1 - down);
                  p.turn("m" + i, 12 * d, 0, -s * 24 * d).turn("m" + i + "b", 0, 0, -s * 46 * d);
               }
               for (int i = 2; i < 4; i++) {
                  p.turn("m" + i, 26 * up - 20 * squat, 0, (i == 2 ? 1 : -1) * (14 * up - 26 * squat));
               }
            }
            case HeadSurgeon.NEEDLE -> {
               float back = hold(t, 0, 16, 19, 21), out = hold(t, 19, 22, 27, 37);
               p.turn("body", -10 * back + 30 * out, 14 * back - 14 * out, 0).turn("m3", -26 * back + 40 * out, 12 * back - 26 * out, 10 * back).turn("m3b", -20 * back + 10 * out, -30 * out, 0);
               p.move("m3c", -0.4F * out, 0.2F * back - 0.7F * out, -0.5F * back + 1.6F * out).turn("m3c", 30 * back - 20 * out, 0, 0);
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
         if (b.deathTime <= 0 && act != DeepBoss.SLEEP && act != DeepBoss.WAKE && act != HeadSurgeon.RAIL) {
            // the kick for whoever stays behind him: knee up, then the heel straight back
            float k = b.kicking(partial);
            if (k >= 0 && k < 26) {
               float knee = hold(k, 0, 10, 12, 14), heel = hold(k, 12, 14, 16, 25);
               p.turn("legR", -46 * knee + 82 * heel, 0, 0).turn("body", -6 * knee + 20 * heel, 0, 5 * heel).turn("head", 0, 34 * knee, 0).turn("skirt", 24 * heel, 0, 0);
            }
         }
         if (b.deathTime <= 0) {
            this.loose(b, p, act, t, partial, age);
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

      private static final int LINKS = 24;
      /** A link's length, in the shape's blocks. */
      private static final float LINK = 0.58F;

      /** What leaves him: the flying hook and its chain, the rolling blade, the rail and its carriage. */
      private void loose(HeadSurgeon b, DeepArt.Pose p, int act, float t, float partial, float age) {
         DeepArt.Shape shape = DeepArt.shape("surgeon");
         if (shape == null) {
            return;
         }
         float s = this.scale(b);
         switch (act) {
            case HeadSurgeon.HOOK -> {
               float out = hold(t, 18, 20, 24, 33);
               if (out > 0.02F && !b.flag(2)) {
                  Vector3f hand = joint(p, shape.skin, "m2c"), end = new Vector3f(0, 1.1F / s, 21.0F / s);
                  this.hook(p, hand, new Vector3f(hand).lerp(end, out), true);
               }
            }
            case HeadSurgeon.HAUL, HeadSurgeon.HOLD -> {
               net.minecraft.world.entity.Entity who = b.hooked();
               if (who != null && !b.flag(2)) {
                  Vector3f hand = joint(p, shape.skin, "m2c"), at = this.local(b, partial, who.getPosition(partial).add(0, who.getBbHeight() * 0.72, 0));
                  this.hook(p, hand, at, act == HeadSurgeon.HAUL);
               }
            }
            case HeadSurgeon.THROW -> {
               // the hook comes free at the end of the swing and falls back to the arm
               float out = hold(t, 0, 3, 6, 15);
               if (!b.flag(2)) {
                  Vector3f hand = joint(p, shape.skin, "m2c");
                  this.hook(p, hand, new Vector3f(hand).lerp(new Vector3f(0, 3.2F / s, 5.5F / s), out), false);
               }
            }
            case HeadSurgeon.ROLL -> {
               if (b.under() && !b.flag(1)) {
                  net.minecraft.world.phys.Vec3 from = b.from(), way = b.to().subtract(from);
                  double far = way.horizontalDistance();
                  float f = Math.clamp(b.when(partial) / HeadSurgeon.rolls(far), 0.0F, 1.0F);
                  Vector3f at = this.local(b, partial, from.add(way.scale(f)).add(0, 1.5, 0)), end = this.local(b, partial, b.to().add(0, 1.5, 0)), begun = this.local(b, partial, from.add(0, 1.5, 0));
                  p.hide("blade").mode("roller", 0).move("roller", at.x, at.y, at.z);
                  // it leans a little, and rolls as far as it goes
                  p.turn("roller", (float)Math.toDegrees(far * f / 1.45) % 360, (float)Math.toDegrees(Mth.atan2(end.x - begun.x, end.z - begun.z)), 0);
               }
            }
            case HeadSurgeon.RAIL -> {
               net.minecraft.world.phys.Vec3 from = b.from(), to = b.to();
               if (from.distanceToSqr(to) < 1) {
                  return;
               }
               float land = b.under() ? b.when(partial) : -99, high = 46 * (1 - ramp(t, 0, 13)) + 46 * ramp(land, 3, 17);
               net.minecraft.world.phys.Vec3 up = new net.minecraft.world.phys.Vec3(0, HeadSurgeon.RAIL_UP + high, 0);
               Vector3f a = this.local(b, partial, from.add(up)), z = this.local(b, partial, to.add(up)), mid = new Vector3f(a).lerp(z, 0.5F);
               float yaw = (float)Math.toDegrees(Mth.atan2(z.x - a.x, z.z - a.z));
               p.mode("rail", 0).move("rail", mid.x, mid.y, mid.z).turn("rail", 0, yaw, 0);
               // the carriage runs right over him
               p.mode("trolley", 0).move("trolley", 0, a.y, 0).turn("trolley", 0, yaw, 0);
               float down = ramp(t, 10, 16) * (1 - ramp(land, -5, 2));
               if (down > 0.02F) {
                  Vector3f eye = new Vector3f(0, a.y - 0.45F, 0), back = joint(p, shape.skin, "m0");
                  back.x = 0;
                  this.chain(p, eye, eye.lerp(back, down, new Vector3f()));
               }
            }
            default -> {
            }
         }
      }

      /** A place in the world as the bones count: from his feet, the way he faces, in the shape's blocks. */
      private Vector3f local(HeadSurgeon b, float partial, net.minecraft.world.phys.Vec3 at) {
         double x = at.x - Mth.lerp(partial, b.xOld, b.getX()), y = at.y - Mth.lerp(partial, b.yOld, b.getY()), z = at.z - Mth.lerp(partial, b.zOld, b.getZ());
         double yaw = Math.toRadians(Mth.rotLerp(partial, b.yBodyRotO, b.yBodyRot)), c = Math.cos(yaw), n = Math.sin(yaw);
         float s = this.scale(b);
         return new Vector3f((float)(x * c + z * n) / s, (float)y / s, (float)(z * c - x * n) / s);
      }

      /** Where a bone's joint is as he stands now: the same turns {@link DeepArt} makes. */
      private static Vector3f joint(DeepArt.Pose p, com.sololeveling.SculptSkin skin, String bone) {
         int i = skin.index(bone);
         com.sololeveling.SculptSkin.Part part = skin.parts.get(i);
         Vector3f at = new Vector3f(part.x() + p.v[i * 9 + 3], part.y() + p.v[i * 9 + 4], part.z() + p.v[i * 9 + 5]);
         float rad = (float)(Math.PI / 180.0);
         for (int k = part.parent(); k >= 0; k = skin.parts.get(k).parent()) {
            com.sololeveling.SculptSkin.Part q = skin.parts.get(k);
            int v = k * 9;
            at.sub(q.x(), q.y(), q.z()).rotateZ(p.v[v + 2] * rad).rotateX(p.v[v] * rad).rotateY(p.v[v + 1] * rad).add(q.x() + p.v[v + 3], q.y() + p.v[v + 4], q.z() + p.v[v + 5]);
         }
         return at;
      }

      /** The hook at the end of its chain, instead of the one on the arm. */
      private void hook(DeepArt.Pose p, Vector3f hand, Vector3f at, boolean straight) {
         Vector3f way = new Vector3f(at).sub(hand);
         float flat = (float)Math.hypot(way.x, way.z), yaw = (float)Math.toDegrees(Mth.atan2(way.x, way.z)), pitch = (float)Math.toDegrees(-Mth.atan2(way.y, flat));
         // its bow is a little over a block long: the chain ends behind it
         Vector3f ring = way.length() < 1.2F ? new Vector3f(hand) : new Vector3f(way).normalize().mul(-1.1F).add(at);
         p.hide("m2c").mode("claw", 0).move("claw", ring.x, ring.y, ring.z).turn("claw", straight ? pitch : pitch + 14, yaw, 0);
         this.chain(p, hand, ring);
      }

      /** Links from here to there; those not needed are kept out of sight, too small to see. */
      private void chain(DeepArt.Pose p, Vector3f a, Vector3f b) {
         Vector3f way = new Vector3f(b).sub(a);
         float far = way.length(), step = Math.max(LINK, far / LINKS), yaw = (float)Math.toDegrees(Mth.atan2(way.x, way.z)), pitch = (float)Math.toDegrees(-Mth.atan2(way.y, Math.hypot(way.x, way.z)));
         for (int i = 0; i < LINKS; i++) {
            float at = (i + 0.5F) * step;
            String k = "k" + i;
            p.mode(k, 0);
            if (far < 0.05F || at > far) {
               p.move(k, a.x, a.y, a.z).size(k, 0.01F, 0.01F, 0.01F);
            } else {
               float f = at / far;
               p.move(k, a.x + way.x * f, a.y + way.y * f, a.z + way.z * f).turn(k, pitch, yaw, 0).size(k, 1, 1, step / LINK);
            }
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
               if (prop.state() == HallProp.LOWERING) {
                  // out of the dark, slower and slower, swaying a little on its chain
                  float left = 1 - Math.min(1, since / com.sololeveling.Ride.LOWERS);
                  stack.translate(0.25 * left * sin(age * 0.05F), 110 * left * left, 0.2 * left * sin(age * 0.037F));
                  since = 0;
               }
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
         if (prop.sent()) {
            DeepArt.Shape cable = DeepArt.shape("cable");
            if (cable != null) {
               DeepArt.drawKept(cable, new DeepArt.Pose(cable.skin), stack, buffers, light, OverlayTexture.NO_OVERLAY);
            }
         }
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
