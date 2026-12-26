package com.sololeveling.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.sololeveling.FloorMob;
import com.sololeveling.FloorProp;
import com.sololeveling.GateD1;
import com.sololeveling.GateD1Folk;
import com.sololeveling.GateD1Potter;
import com.sololeveling.GateLord;
import com.sololeveling.GateRoll;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/** How the clay of the Kiln Village moves, and its grey day that ends in rain (docs/gates/d1-kiln-village.md). */
final class GateD1Art extends FloorArt {
   @Override
   void pose(FloorMob mob, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int act, float t, float walk, float step, float dying) {
      int cut = shape.indexOf('_');
      String body = cut < 0 ? shape : shape.substring(0, cut);
      boolean fired = shape.endsWith("_fired");
      float swing = sin(step * 6.2832F) * walk;
      switch (body) {
         case "neighbour" -> neighbour(p, stack, mob.getId(), age, act, t, swing, dying, fired, mob.flag(GateD1Folk.RISES), mob.flag(GateD1Folk.PUDDLE));
         case "crock" -> crock(p, stack, age, act, t, swing, dying, fired);
         case "carrier" -> carrier(p, stack, age, act, t, swing, dying, fired);
         case "likeness" -> likeness(p, stack, age, act, t, swing, walk, dying, fired);
         case "potter" -> potter(p, age, act, t, walk, dying, fired, mob.flag(GateD1Potter.GIDDY), mob.flag(GateD1Potter.HOLDS));
         default -> {
         }
      }
   }

   private static float wave(float t, float speed, float shift) {
      return sin(t * speed + shift);
   }

   /** Goes to pieces: each part its own way, down in the end. {@code k} from 0 to 1. */
   private static void pieces(DeepArt.Pose p, float k, String... bones) {
      for (int i = 0; i < bones.length; i++) {
         float a = i * 2.4F + 0.5F, far = 1.5F * k;
         p.move(bones[i], sin(a) * far, 0.7F * k * (1 - k) * 2 - k * k * 0.9F, sin(a + 1.57F) * far).turn(bones[i], 200 * k * sin(a), 90 * k, 160 * k * sin(a * 2));
         float s = 1 - 0.55F * k;
         p.size(bones[i], s, s, s);
      }
   }

   // ---------------------------------------------------------------- the neighbour

   private static void neighbour(DeepArt.Pose p, PoseStack stack, int id, float age, int act, float t, float swing, float dying, boolean fired, boolean rises, boolean puddle) {
      p.hide((id & 1) == 0 ? "shawl" : "apron");
      float bend = fired ? 0 : 7, armL = fired ? 0 : 6 * wave(age, 0.06F, id), armR = fired ? 0 : -6 * wave(age, 0.06F, id), openL = 0, openR = 0, elbow = 0, head = 4 * wave(age, 0.05F, id), turn = 0, sink = 0, long_ = 1;
      float tilt = fired ? 0 : 3 * wave(age, 0.05F, id * 2);
      p.turn("legL", swing * 32, 0, 0).turn("legR", -swing * 32, 0, 0);
      armL += -swing * 26;
      armR += swing * 26;
      switch (act) {
         case FloorMob.SLEEP -> {
            bend = 12;
            head = 10;
            tilt = 4 * wave(id, 1.7F, 0);
         }
         case FloorMob.WAKE -> {
            if (rises) {
               sink = 1 - ramp(t, 0, 24);
               armL = armR = -150 * (1 - ramp(t, 12, 26));
            } else {
               bend = 12 - 24 * hold(t, 0, 8, 10, 20);
               head = 10 - 34 * hold(t, 2, 8, 11, 20) + (t < 14 ? 9 * wave(t, 1.9F, 0) : 0);
            }
         }
         case FloorMob.REEL -> {
            bend = -22;
            head = -16;
            openL = -24;
            openR = 24;
         }
         case GateD1Folk.OPEN -> {
            bend = 26 + 5 * wave(age, 0.35F, 0);
            tilt = 8 * wave(age, 0.28F, 1);
            head = 20;
            armL = armR = -18;
         }
         case GateD1Folk.SET -> {
            // it hisses, jerks upright and is hard
            float k = hold(t, 0, 5, 12, 18);
            bend = -14 * k;
            tilt = k * 5 * wave(t, 2.6F, 0);
            head = -24 * k;
            openL = -46 * k;
            openR = 46 * k;
            elbow = -60 * k;
         }
         case GateD1Folk.Neighbour.SLAP -> {
            float back = hold(t, 0, 10, 12, 14), hit = hold(t, 12, 14.5F, 18, 30);
            armR = 74 * back - 104 * hit;
            openR = 30 * back - 34 * hit;
            turn = -32 * back + 40 * hit;
            bend += -10 * back + 24 * hit;
            long_ = 1 + 0.35F * back + 0.55F * hold(t, 12, 14.5F, 24, 30);
         }
         case GateD1Folk.Neighbour.CLING -> {
            float wide = hold(t, 0, 12, 15, 18), shut = hold(t, 15, 19, 44, 52);
            armL = armR = -78 * Math.max(wide, shut);
            openL = 58 * wide - 26 * shut;
            openR = -openL;
            bend += -12 * wide + 14 * shut;
            head = -14 * wide;
         }
         case GateD1Folk.Neighbour.SINK -> sink = ramp(t, 0, 14);
         case GateD1Folk.Neighbour.RISE -> {
            sink = 1 - ramp(t, 0, 14);
            armL = armR = -140 * (1 - ramp(t, 8, 14));
         }
         case GateD1Folk.Neighbour.CUT -> {
            float one = hold(t, 2, 9, 11, 13), hit = hold(t, 11, 13, 14, 18), two = hold(t, 14, 19, 21, 23), last = hold(t, 21, 23, 26, 36);
            armR = -128 * one - 30 * hit - 80 * two - 76 * last;
            openR = 26 * one - 30 * hit + 70 * two - 60 * last;
            turn = -34 * one + 30 * hit - 50 * two + 52 * last;
            bend = -8 * one + 20 * hit + 18 * last;
            elbow = -20 * one;
         }
         case GateD1Folk.Neighbour.RUSH -> {
            float lean = hold(t, 0, 12, 23, 40), arm = hold(t, 0, 10, 14, 16), hit = hold(t, 14, 16, 24, 36);
            bend = 30 * lean;
            armR = 66 * arm - 88 * hit;
            armL = 40 * lean;
            head = -20 * lean;
            tilt = t > 24 ? 14 * wave(t, 0.55F, 0) * (1 - ramp(t, 30, 42)) : 0;
         }
         default -> {
         }
      }
      if (puddle && act != GateD1Folk.Neighbour.RISE) {
         sink = 1;
      }
      if (dying > 0) {
         if (fired) {
            pieces(p, dying, "legL", "legR", "body", "head", "armL", "armR");
         } else {
            sink = ramp(dying, 0, 1);
            bend = 30 * sink;
            head = 24 * sink;
         }
      }
      sunk(p, sink, dying, 2.15F, "legL", "legR", "body");
      p.turn("body", bend, turn, tilt).turn("head", head - bend * 0.5F, -turn * 0.6F, tilt * 0.6F);
      p.turn("armL", armL - bend * 0.5F, openL, 0).turn("armR", armR - bend * 0.5F, openR, 0).turn("foreR", elbow, 0, 0).turn("foreL", elbow, 0, 0);
      p.size("armR", 1, long_, 1);
      p.turn("apron", Math.max(0, swing * 10) - bend * 0.4F, 0, 0);
   }

   /** Down through the ground, and a pool of slip where it was: {@code k} 1 is only the pool. */
   private static void sunk(DeepArt.Pose p, float k, float dying, float high, String... bones) {
      if (k <= 0.001F) {
         p.hide("pool");
         return;
      }
      for (String bone : bones) {
         p.move(bone, 0, -high * k, 0);
         if (k > 0.98F) {
            p.hide(bone);
         }
      }
      float wide = Math.min(1, k * 1.8F) * (1.1F + 0.3F * dying);
      p.size("pool", wide, dying > 0 ? 1 - 0.6F * dying : 1, wide);
   }

   // ---------------------------------------------------------------- the crock

   private static void crock(DeepArt.Pose p, PoseStack stack, float age, int act, float t, float swing, float dying, boolean fired) {
      p.turn("legL", swing * 34, 0, 0).turn("legR", -swing * 34, 0, 0);
      float lid = fired ? 0 : 2 + 2 * wave(age, 0.09F, 0), rock = swing * 5, swell = 1, lean = 0, tip = 0, spin = 0, arms = 0, eyes = 0;
      switch (act) {
         case FloorMob.SLEEP -> eyes = -0.28F;
         case FloorMob.WAKE -> {
            eyes = -0.28F * (1 - ramp(t, 8, 12));
            lid = 34 * hold(t, 4, 9, 14, 19);
         }
         case FloorMob.REEL -> {
            lean = -16;
            lid = 30;
         }
         case GateD1Folk.OPEN -> {
            lean = 14 + 5 * wave(age, 0.4F, 0);
            rock = 9 * wave(age, 0.3F, 0);
            lid = 26 + 8 * wave(age, 0.5F, 0);
            arms = 30;
         }
         case GateD1Folk.SET -> {
            rock = 7 * wave(t, 2.8F, 0) * (1 - ramp(t, 10, 18));
            lid = 40 * hold(t, 0, 3, 6, 9);
         }
         case GateD1Folk.Crock.SLIP, GateD1Folk.Crock.COALS -> {
            float wind = hold(t, 0, 13, 15, 17), out = hold(t, 15, 17, 21, 34);
            lid = 78 * hold(t, 2, 10, 24, 32);
            swell = 1 + 0.13F * wind - 0.12F * out;
            lean = -16 * wind + 26 * out;
            arms = 40 * wind - 30 * out;
            eyes = -0.3F * wind;
         }
         case GateD1Folk.Crock.ROLL -> {
            tip = ramp(t, 2, 10);
            spin = t < 20 ? 36 * Math.max(0, t - 6) : 504 + (t - 20) * 56;
            lid = -2;
            arms = -10;
         }
         default -> {
         }
      }
      if (dying > 0) {
         if (fired) {
            pieces(p, dying, "legL", "legR", "roll", "lid", "eyes", "armL", "armR");
         } else {
            float k = ramp(dying, 0, 1);
            p.size("roll", 1 + 0.45F * k, 1 - 0.8F * k, 1 + 0.45F * k).move("roll", 0, -0.8F * k, 0).size("legL", 1, 1 - 0.8F * k, 1).size("legR", 1, 1 - 0.8F * k, 1).move("legL", 0, -0.3F * k, 0).move("legR", 0, -0.3F * k, 0);
         }
      }
      if (tip > 0) {
         p.turn("roll", spin * (tip > 0.6F ? 1 : 0), 0, 90 * tip).move("roll", 0, -0.24F * tip, 0);
         if (tip > 0.5F) {
            p.hide("legL").hide("legR");
         }
         p.size("armL", 1 - 0.5F * tip, 1 - 0.4F * tip, 1 - 0.5F * tip).size("armR", 1 - 0.5F * tip, 1 - 0.4F * tip, 1 - 0.5F * tip);
      } else {
         p.turn("roll", lean, 0, rock).size("roll", swell, 2 - swell, swell);
         p.turn("armL", -arms - swing * 22, 0, 0).turn("armR", -arms + swing * 22, 0, 0);
      }
      p.turn("lid", -lid, 0, 0).move("eyes", 0, eyes, 0);
   }

   // ---------------------------------------------------------------- the Water Carrier

   private static void carrier(DeepArt.Pose p, PoseStack stack, float age, int act, float t, float swing, float dying, boolean fired) {
      p.turn("legL", swing * 26, 0, 0).turn("legR", -swing * 26, 0, 0);
      float bend = 5, turn = 0, tilt = swing * 4, out = 0, sway = 6 * wave(age, 0.08F, 0) + swing * 16, head = 0, pour = 0;
      switch (act) {
         case FloorMob.SLEEP -> {
            bend = 14;
            head = 16;
         }
         case FloorMob.WAKE -> {
            bend = 14 * (1 - ramp(t, 4, 14));
            head = 16 - 34 * hold(t, 3, 9, 12, 20);
         }
         case FloorMob.REEL -> bend = -16;
         case GateD1Folk.OPEN -> {
            bend = 24 + 4 * wave(age, 0.3F, 0);
            head = 18;
            tilt = 7 * wave(age, 0.25F, 0);
            sway = 24 * wave(age, 0.25F, 1);
         }
         case GateD1Folk.SET -> {
            bend = -10 * hold(t, 0, 5, 12, 18);
            tilt = 4 * wave(t, 2.7F, 0) * (1 - ramp(t, 10, 18));
         }
         case GateD1Folk.Carrier.YOKE -> {
            turn = -70 * hold(t, 0, 14, 15, 15.1F);
            if (t >= 15) {
               turn = -70 + 430 * ramp(t, 15, 27);
            }
            out = 74 * hold(t, 13, 18, 22, 36);
            bend = 5 + 9 * hold(t, 0, 12, 24, 40);
         }
         case GateD1Folk.Carrier.SLOSH -> {
            float back = hold(t, 0, 14, 16, 18), hit = hold(t, 16, 19, 24, 38);
            bend = -16 * back + 40 * hit;
            sway = 46 * back - 82 * hit;
            pour = hit;
         }
         default -> {
         }
      }
      if (dying > 0) {
         if (fired) {
            pieces(p, dying, "legL", "legR", "body", "head", "yoke", "armL", "armR", "jarL", "jarR");
         } else {
            float k = ramp(dying, 0, 1);
            p.move("body", 0, -2.4F * k, 0).move("legL", 0, -1.2F * k, 0).move("legR", 0, -1.2F * k, 0);
            bend = 26 * k;
         }
      }
      p.turn("body", bend, turn, tilt).turn("head", head - bend * 0.6F, 0, 0);
      p.turn("jarL", sway - bend, 0, -out).turn("jarR", sway - bend, 0, out).size("waterL", 1, 1 + pour * 3, 1).size("waterR", 1, 1 + pour * 3, 1);
      p.turn("armL", 5 * wave(age, 0.08F, 0), 0, 0).turn("armR", -5 * wave(age, 0.08F, 0), 0, 0);
   }

   // ---------------------------------------------------------------- the Likeness

   private static void likeness(DeepArt.Pose p, PoseStack stack, float age, int act, float t, float swing, float walk, float dying, boolean fired) {
      p.turn("legL", swing * 44, 0, 0).turn("legR", -swing * 44, 0, 0).turn("shinL", Math.max(0, swing) * 40, 0, 0).turn("shinR", Math.max(0, -swing) * 40, 0, 0);
      float bend = 4 + 8 * walk, turn = -14, armR = -22, openR = 0, elbow = -38, armL = swing * 30, head = 0, blade = 6, drop = 0;
      switch (act) {
         case FloorMob.WAKE -> {
            // thrown on the wheel: it grows out of the ground, turning, and stops
            float k = ramp(t, 0, 22);
            p.size("root", 1.2F - 0.2F * k, 0.15F + 0.85F * k, 1.2F - 0.2F * k).turn("root", 0, 720 * (1 - k) * (1 - k), 0);
            armR = -10;
         }
         case FloorMob.REEL -> bend = -20;
         case GateD1Folk.OPEN -> {
            bend = 24 + 4 * wave(age, 0.4F, 0);
            armR = 6;
            elbow = -10;
            head = 16;
         }
         case GateD1Folk.SET -> {
            float k = hold(t, 0, 5, 12, 18);
            bend = -10 * k + 4 * k * wave(t, 2.6F, 0);
            armL = -60 * k;
            head = -18 * k;
         }
         case GateD1Folk.Likeness.CUT, GateD1Folk.Likeness.THREE -> {
            int[] at = act == GateD1Folk.Likeness.CUT ? new int[] {12} : new int[] {12, 22, 36};
            for (int i = 0; i < at.length; i++) {
               float side = (i & 1) == 0 ? 1 : -1, from = i == 0 ? 0 : at[i - 1] + 2, back = hold(t, from, at[i] - 3, at[i] - 2, at[i]), hit = hold(t, at[i] - 2, at[i] + 1, at[i] + 3, i + 1 < at.length ? at[i + 1] - 4 : at[i] + 16);
               armR += -88 * back - 62 * hit;
               openR += side * (-62 * back + 58 * hit);
               turn += side * (-34 * back + 46 * hit);
               elbow += 20 * hit;
               blade += -40 * back + 14 * hit;
               bend += 14 * hit - 6 * back;
            }
         }
         case GateD1Folk.Likeness.DODGE -> {
            p.turn("root", 0, 0, 0);
            float k = ramp(t, 0, 12);
            stack.translate(0, 0.6F * hold(t, 0, 3, 8, 13), 0);
            stack.mulPose(com.mojang.math.Axis.XP.rotationDegrees(-360 * k));
            stack.translate(0, -0.35F * hold(t, 0, 3, 8, 13), 0);
            bend = 40 * hold(t, 0, 3, 8, 13);
         }
         default -> {
         }
      }
      if (dying > 0) {
         if (fired) {
            pieces(p, dying, "legL", "legR", "body", "head", "armL", "armR", "cape");
         } else {
            float k = ramp(dying, 0, 1);
            p.size("root", 1 + 0.4F * k, 1 - 0.9F * k, 1 + 0.4F * k);
            bend = 20 * k;
         }
      }
      p.turn("body", bend, turn, 0).turn("head", head - bend * 0.6F, -turn, 0).turn("armL", armL - 12, 0, 0).turn("foreL", -24, 0, 0).turn("armR", armR, openR, 0).turn("foreR", elbow, 0, 0).turn("sword", blade, 0, 0);
      float fly = 10 + 34 * walk + 4 * wave(age, 0.12F, 0);
      p.turn("cape", fly - bend * 0.5F, 0, 0).turn("cape2", fly * 0.5F + 5 * wave(age, 0.15F, 1), 0, 0);
   }

   // ---------------------------------------------------------------- the Potter

   /** How the Potter stands without doing anything: the wheel runs, the body sways on it, the thin arms work on. */
   private static void idle(DeepArt.Pose p, float age, float pace, float work) {
      p.turn("wheel", 0, age * 17 * pace % 360, 0);
      for (int i = 0; i < 3; i++) {
         p.turn("skirt" + i, 1.2F * wave(age, 0.07F, i), 0, 1.2F * wave(age, 0.09F, i * 2));
      }
      p.turn("thinL", 3 * wave(age, 0.11F, 0) * work, 6 * wave(age, 0.05F, 0) * work, 0).turn("thinR", 3 * wave(age, 0.11F, 2) * work, 6 * wave(age, 0.05F, 2) * work, 0);
      p.turn("jug", 0, age * 9 * work % 360, 0).turn("bowl", 0, -age * 9 * work % 360, 0);
      float puff = 1 + 0.12F * wave(age, 0.6F, 0);
      p.size("flue", puff, 1, puff);
   }

   private static void potter(DeepArt.Pose p, float age, int act, float t, float walk, float dying, boolean fired, boolean giddy, boolean holds) {
      float work = act == GateD1Potter.LIKENESS || act == GateLord.TURN || dying > 0 ? 0 : 1, pace = act == GateD1Potter.TOP ? 3 : fired ? 0.6F : 1 - 0.8F * dying;
      idle(p, age, pace, work);
      float leanX = 9 * walk, leanZ = 0, spin = 0, bend = 0, turn = 0, head = 0, look = 0, up = 0, inL = 0, elbow = 0, up2 = 0, fingers = 0, wide = 0;
      float both = 1;
      boolean wire = true;
      switch (act) {
         case FloorMob.WAKE -> {
            // the head comes round first, then the body under it; then the wire is drawn tight
            float back = 180 * (1 - ramp(t, 24, 42));
            spin = back;
            look = -back * ramp(t, 4, 20);
            wire = t > 51;
            up = -24 * hold(t, 40, 48, 52, 60);
            inL = 40 * hold(t, 34, 44, 46, 51);
            p.turn("thinL", 0, 0, -14 * hold(t, 24, 34, 48, 58));
            head = -8 * hold(t, 44, 50, 54, 60);
         }
         case FloorMob.REEL -> {
            leanX = -10;
            bend = -14;
         }
         case GateD1Potter.OPEN -> {
            bend = 26 + 3 * wave(age, 0.2F, 0);
            head = 20;
            up = 18;
            wire = false;
            fingers = 20;
            if (giddy) {
               spin = 200 * (1 - ramp(t, 0, 30));
               leanX = 9 * wave(t, 0.3F, 0) * (1 - ramp(t, 24, 44));
               leanZ = 9 * wave(t, 0.3F, 1.57F) * (1 - ramp(t, 24, 44));
               look = 24 * wave(t, 0.35F, 0);
            }
         }
         case GateD1Potter.WIRE -> {
            float back = hold(t, 0, 12, 14, 16), hit = hold(t, 14, 17, 20, 36);
            turn = 62 * back - 72 * hit;
            up = -26 * back - 34 * hit;
            leanX = -6 * back + 12 * hit;
            look = -turn * 0.5F;
         }
         case GateD1Potter.THUMBS -> {
            wire = false;
            float down = 0;
            for (int i = 0; i < 3; i++) {
               down += hold(t, 4 + i * GateD1Potter_APART + 14, 4 + i * GateD1Potter_APART + 20, 4 + i * GateD1Potter_APART + 22, 4 + i * GateD1Potter_APART + 27);
            }
            float raised = hold(t, 0, 10, 50, 66);
            up = -78 * raised + 66 * Math.min(1, down);
            bend = 16 * Math.min(1, down) - 6 * raised;
            fingers = 40 * raised;
            bend += 14 * hold(t, 50, 54, 62, 74);
         }
         case GateD1Potter.TOP -> {
            wire = false;
            float in = ramp(t, 0, 12);
            inL = 62 * in;
            elbow = -26 * in;
            spin = t < 6 ? 0 : (t - 6) * (t - 6) * 1.6F;
            if (t > 24) {
               spin = 518 + (t - 24) * 58;
            }
            leanX = 10 * in;
            p.turn("thinL", 0, 0, 22 * in).turn("thinR", 0, 0, -22 * in);
         }
         case GateD1Potter.RAISE -> {
            wire = false;
            float in = hold(t, 0, 12, 36, 48);
            leanX = 13 * in;
            bend = 34 * in + 2 * wave(t, 0.5F, 0) * in;
            up = 20 * in - 46 * hold(t, 36, 42, 46, 54);
            fingers = -20 * in;
            head = -14 * in;
         }
         case GateD1Potter.SHED -> {
            wire = false;
            float k = ramp(t, 0, 24) * (1 - ramp(t, 25, 27)), out = hold(t, 24, 27, 34, 54);
            bend = 16 * k - 20 * out;
            inL = 46 * k - 40 * out;
            wide = 34 * out;
            leanZ = 2.4F * wave(t, 3, 0) * k;
            head = 16 * k - 24 * out;
         }
         case GateD1Potter.KNEAD -> {
            wire = false;
            float open = hold(t, 0, 12, 15, 18), shut = holds ? 1 : hold(t, 15, 19, 44, 54);
            inL = -34 * open + 44 * shut;
            up = -30 * open + 10 * shut + (holds ? 12 * wave(t, 0.7F, 0) : 0);
            up2 = holds ? -24 * wave(t, 0.7F, 0) : 0;
            bend = -8 * open + 22 * shut;
            fingers = 30 * open - 20 * shut;
         }
         case GateD1Potter.LIKENESS -> {
            // it is thrown between the hands, before the Potter, and grows
            wire = false;
            float k = hold(t, 4, 14, 58, 72);
            inL = 46 * k;
            up = (22 - 40 * ramp(t, 14, 58)) * k + 3 * wave(t, 0.8F, 0) * k;
            bend = 24 * k;
            head = 6 * k;
            p.turn("wheel", 0, t * 14 % 360, 0);
         }
         case GateD1Potter.CHIME -> {
            wire = false;
            float k = hold(t, 0, 18, 22, 24), hit = hold(t, 22, 24.5F, 28, 50);
            both = 0;
            up = -34 * k - 6 * hit;
            inL = 70 * k + 84 * hit;
            fingers = 40 * k - 30 * hit;
            leanX = -5 * hit;
         }
         case GateLord.TURN -> {
            wire = false;
            float k = hold(t, 0, 20, 58, 78);
            wide = 42 * k;
            bend = -16 * k;
            head = -18 * k;
            leanZ = 1.8F * wave(t, 2.6F, 0) * k;
         }
         default -> up = 2.4F * wave(age, 0.09F, 0);
      }
      if (dying > 0) {
         // a top that runs down: wider and wider, and the hands try to hold it together
         wire = false;
         float k = ramp(dying, 0, 0.8F);
         leanX = 13 * k * wave(t, 0.24F, 0);
         leanZ = 13 * k * wave(t, 0.24F, 1.57F);
         inL = 66 * k;
         up = 10 * k;
         bend = 14 * k;
         head = 22 * k;
      }
      if (wire) {
         p.turn("wire", up, 0, 0);
      } else {
         p.hide("wire");
      }
      p.turn("lean", leanX, spin % 360, leanZ).turn("body", bend, turn, 0).turn("head", head - bend * 0.5F, look, 0);
      p.turn("armL", up * both, inL * both, -wide).turn("armR", up + up2, -inL, wide).turn("foreL", elbow, 0, 0).turn("foreR", elbow, 0, 0).turn("fingL", -fingers, 0, 0).turn("fingR", -fingers, 0, 0);
      p.turn("apron", -Math.max(0, leanX) * 0.6F - bend * 0.8F, 0, 0);
   }

   /** Ticks between one thumb and the next ({@code GateD1Potter.APART}). */
   private static final int GateD1Potter_APART = 12;

   // ---------------------------------------------------------------- things

   private final double[][][] crowds = new double[2][][];

   @Override
   void pose(FloorProp prop, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int state, float since) {
      switch (shape) {
         case "hall" -> {
            for (var part : DeepArt.shape(prop.shape()).skin.parts) {
               if (part.name().startsWith(state == 0 ? "a1" : "a0")) {
                  p.hide(part.name());
               }
            }
         }
         case "crowd0", "crowd1" -> crowd(prop, p, shape.charAt(5) - '0', partial, age, state, since);
         case "sitter" -> sitter(p, age, state, since);
         case "damper" -> {
            float pull = state == 1 ? 86 * ramp(since, 0, 5) : state == 2 ? 86 * (1 - ramp(since, 0, 158)) : state == 3 ? 86 : 0;
            p.turn("lever", 0, 0, -38 + pull);
            if (state != 0) {
               p.mode("glow", 1);
            }
         }
         case "flame", "greatflame" -> flame(p, age, state, since);
         case "thumb" -> {
            float down = Math.min(1, since / GateD1Potter.THUMB), up = ramp(since, GateD1Potter.THUMB + 10, GateD1Potter.THUMB + 25), y = 8.5F * (1 - down * down * down) + 9 * up, squash = hold(since, 21, 23, 25, 31);
            stack.translate(0, y, 0);
            p.size("thumb", (1 + 0.16F * squash) * (0.55F + 0.45F * ramp(since, 0, 12)) * (1 - 0.6F * up), (1 - 0.13F * squash) * (0.55F + 0.45F * ramp(since, 0, 12)), (1 + 0.16F * squash) * (0.55F + 0.45F * ramp(since, 0, 12)) * (1 - 0.6F * up));
         }
         case "plug" -> {
            float still = state == 0 ? 1 : 1 - ramp(since, 0, 40);
            for (int i = 0; i < 8; i++) {
               p.turn("h" + i, 16 * wave(age, 0.05F, i * 1.3F) * still, 12 * wave(age, 0.04F, i * 2.1F) * still, 14 * wave(age, 0.06F, i) * still);
            }
            if (state == 1) {
               p.size("skin", 1, 1 - 0.05F * ramp(since, 0, 60), 1);
            }
         }
         case "rain" -> rain(prop, p, stack, partial, age, since);
         case "wetbowl" -> p.move("water", 0, 0.5F * ramp(since, 10, 56), 0).size("water", 0.45F + 0.55F * ramp(since, 10, 56), 1, 0.45F + 0.55F * ramp(since, 10, 56));
         case "potter", "potter_china" -> lastPotter(p, age, state, since);
         default -> {
         }
      }
   }

   private static void flame(DeepArt.Pose p, float age, int state, float since) {
      float high = state == 1 ? 1 + 0.9F * hold(since, 0, 4, 34, 40) : state == 2 ? 0.3F + 0.7F * ramp(since, 60, 160) : state == 3 ? 1 - ramp(since, 0, 26) : 1, out = state == 1 ? 1.2F * hold(since, 0, 4, 34, 40) : 0;
      for (int i = 0; i < 11; i++) {
         String bone = "t" + i;
         if (high < 0.02F) {
            p.hide(bone);
            continue;
         }
         p.size(bone, 0.85F + 0.15F * high, high * (0.86F + 0.2F * wave(age, 0.33F + i * 0.021F, i * 2.3F)), 0.85F + 0.15F * high).turn(bone, 5 * wave(age, 0.21F, i), 24 * wave(age, 0.13F, i * 1.7F), 7 * wave(age, 0.27F, i * 1.1F)).move(bone, 0, 0, out * (0.4F + 0.1F * (i % 4)));
      }
      if (state == 3) {
         p.mode("bed", since > 30 ? 1 : 0);
      }
   }

   /** Seated with its back to the gate, and at the very end. */
   private static void lastPotter(DeepArt.Pose p, float age, int state, float since) {
      p.hide("wire");
      if (state != 2) {
         idle(p, age, 1, 1);
         p.turn("body", 12, 0, 0).turn("head", 10, 0, 0).turn("armL", 8 + 5 * wave(age, 0.09F, 0), 42, 0).turn("armR", 8 + 5 * wave(age, 0.09F, 1), -42, 0);
         return;
      }
      // ring by ring into the wheel, until only the two thin hands stand out of it, with the bowl
      float slow = Math.min(since, 130);
      p.turn("wheel", 0, (slow * 9 - slow * slow * 0.0346F) % 360, 0);
      float k = ramp(since, 40, 118), last = ramp(since, 128, 150);
      p.move("lean", 0, -4.15F * k - 1.3F * last, 0).turn("lean", 6 * (1 - k) * wave(since, 0.16F, 0), 0, 6 * (1 - k) * wave(since, 0.16F, 1.57F));
      for (int i = 0; i < 3; i++) {
         float r = ramp(since, 40 + i * 14, 80 + i * 14);
         p.turn("skirt" + i, 3 * r * wave(since, 0.2F, i), 0, 0);
      }
      p.turn("body", 14 * (1 - k), 0, 0).turn("head", 24, 0, 0).turn("armL", 10, 66 * (1 - k), -30 * k).turn("armR", 10, -66 * (1 - k), 30 * k);
      p.mode("flue", 1);
      if (since > 128) {
         p.hide("bowl").hide("jug");
      }
      if (last >= 1) {
         p.hide("lean");
      }
   }

   /** Each head turns after whoever looks; the hands come up when the Potter burns; in the rain they go back to earth. */
   private void crowd(FloorProp prop, DeepArt.Pose p, int arrangement, float partial, float age, int state, float since) {
      if (this.crowds[arrangement] == null) {
         this.crowds[arrangement] = GateD1.crowd(arrangement);
      }
      double[][] all = this.crowds[arrangement];
      Minecraft mc = Minecraft.getInstance();
      Vec3 eye = mc.gameRenderer.getMainCamera().getPosition().subtract(prop.getPosition(partial));
      for (int i = 0; i < all.length; i++) {
         double[] w = all[i];
         String body = "p" + i, head = "h" + i;
         // the shape is drawn about the middle of the Yard
         double dx = eye.x - w[0], dz = eye.z - (w[2] + 18), dy = eye.y - (w[1] + 1.8);
         float seed = (i * 37 % 100) / 100.0F, to = net.minecraft.util.Mth.wrapDegrees((float)(Math.toDegrees(Math.atan2(dx, dz)) - w[3]));
         float turn = Math.clamp(to, -78, 78), nod = (float)Math.clamp(-Math.toDegrees(Math.atan2(dy, Math.hypot(dx, dz))), -24, 40);
         // each a little late and a little wrong, so that they are people
         turn += 5 * wave(age, 0.03F, i) + (seed - 0.5F) * 10;
         float lean = 0, a = (float)Math.toRadians(w[3]);
         if (state == 1) {
            float k = ramp(since, seed * 16, seed * 16 + 12);
            turn *= 1 - k;
            nod = nod * (1 - k) + 46 * k;
            lean = 11 * k;
         } else if (state == 2) {
            float lift = ramp(since, seed * 14, 16 + seed * 14), from = 18 + (float)(12 - w[1]) * 4 + seed * 26, k = ramp(since, from, from + 34);
            turn *= 1 - lift;
            nod = nod * (1 - lift) - 42 * lift + 50 * k;
            lean = 9 * k;
            p.move(body, 0, -2.5F * k, 0).size(body, 1 + 0.3F * k, 1, 1 + 0.3F * k);
            if (k >= 1) {
               p.hide(body);
            }
         }
         float c = net.minecraft.util.Mth.cos(a), s = sin(a);
         p.turn(head, nod * c, turn, -nod * s);
         if (lean != 0) {
            p.turn(body, lean * c, 0, -lean * s);
         }
      }
   }

   private static void sitter(DeepArt.Pose p, float age, int state, float since) {
      float down = state == 0 ? 0 : state == 1 ? ramp(since, 0, 14) : 1, rest = state == 2 ? ramp(since, 0, 40) : state > 2 ? 1 : 0, gone = state == 3 ? ramp(since, 10, 50) : 0;
      p.hide("shawl");
      for (String bone : new String[] {"legL", "legR", "body"}) {
         p.move(bone, 0, -0.31F - 1.6F * gone, -0.62F);
      }
      p.turn("legL", -74, 5, 0).turn("legR", -74, -5, 0);
      p.turn("body", 5 + 40 * rest, 0, 0).turn("head", 8 + 2 * wave(age, 0.04F, 0) + 18 * rest, 0, 30 * rest);
      p.turn("armL", -52 - 20 * rest + 10 * down, 14, 0).turn("armR", -52 - 20 * rest + 10 * down, -14, 0).turn("foreL", -24, 20, 0).turn("foreR", -24, -20, 0);
      p.move("bowl", 0, 0.24F * (1 - down) - 0.0F, -0.34F + 0.2F * down);
      p.hide("apron");
   }

   /** The sheets hang round whoever looks and fall past them, each on its own clock. */
   private static void rain(FloorProp prop, DeepArt.Pose p, PoseStack stack, float partial, float age, float since) {
      Vec3 eye = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition().subtract(prop.getPosition(partial));
      stack.translate(eye.x, eye.y, eye.z);
      float thick = Math.min(6 * ramp(since, 0, 14), 6 - 5.5F * ramp(since, 116, 165));
      for (int k = 0; k < 6; k++) {
         String sheet = "r" + k;
         if (k >= thick) {
            p.hide(sheet);
            continue;
         }
         p.move(sheet, 0, 9 - (age * 1.05F + k * 4.33F) % 26, 0).turn(sheet, 0, k * 60, 0);
      }
   }

   // ---------------------------------------------------------------- its air

   private static int blend(int a, int b, float k) {
      int out = 0;
      for (int s = 0; s <= 24; s += 8) {
         out |= Math.round((a >>> s & 255) + ((b >>> s & 255) - (a >>> s & 255)) * k) << s;
      }
      return out;
   }

   /** 0 to 1: the fires are out; it rains; the cloud opens. */
   private static float grey() {
      return mood() == 0 ? 0 : mood() == 1 ? ramp(moodSince(), 0, 66) : 1;
   }

   private static float wet() {
      return mood() < 2 ? 0 : mood() == 2 ? ramp(moodSince(), 0, 20) : 1 - 0.7F * ramp(moodSince(), 10, 58);
   }

   private static float clear() {
      return mood() < 3 ? 0 : ramp(moodSince(), 0, 50);
   }

   private static boolean red() {
      GateRoll.Roll roll = roll();
      return roll != null && roll.red();
   }

   @Override
   void sky(GateSky sky) {
      float g = grey(), c = clear();
      int low = blend(blend(red() ? 0xA85A44 : 0xB08A70, 0x7C868C, g), 0xE8D8B8, c), mid = blend(blend(0x6E6A70, 0x68747E, g), 0xA8B4BC, c), high = blend(blend(0x3E4854, 0x46525E, g), 0x8296A6, c);
      sky.dome(blend(0x4A3E3A, 0x50565A, g), blend(low, 0x5A5450, 0.4F), low, mid, blend(mid, high, 0.6F), high, blend(high, 0x20262E, 0.35F));
      // the slit under the cloud, behind the Mother Kiln
      int slit = blend(blend(0xFFD9A0, 0xB8C0C4, g), 0xFFF2D0, c);
      for (int i = -3; i <= 3; i++) {
         sky.disc(180 + i * 15, 12 + 1.2 * c, 1.5 + 2.5 * c, 0x00FFFFFF, 8 + 5 * c, (int)((0.5F - 0.1F * Math.abs(i) + 0.35F * c) * 200) << 24 | slit & 0xFFFFFF);
      }
      int cloud = blend(0x3C3E48, 0x4E565E, g);
      sky.bank(16 + 4 * c, 27 + 6 * c, 6, (int)(0xE0 * (1 - 0.35F * c)) << 24 | cloud, 0.05, 3);
      sky.bank(28, 44, 9, (int)(0xC8 * (1 - 0.45F * c)) << 24 | blend(cloud, 0x23272F, 0.35F), 0.035, 8);
      sky.bank(46, 72, 12, (int)(0xB0 * (1 - 0.5F * c)) << 24 | blend(cloud, 0x1C2028, 0.45F), 0.02, 14);
      sky.bank(-8, 5, 3, 0xFF000000 | blend(blend(0x6A4A3E, 0x5C5650, g), 0x8A7A68, c), 0, 21);
   }

   @Override
   int fog() {
      return blend(blend(red() ? 0x8C5A48 : 0x8C7E78, 0x79838A, Math.max(grey(), wet())), 0xB4B8B4, clear());
   }

   @Override
   float fogNear() {
      return 34 - 18 * wet();
   }

   @Override
   float fogFar() {
      return 170 - 60 * wet();
   }

   @Override
   void light(float lit, float sky, Vector3f colours) {
      GateRoll.Roll roll = roll();
      float dim = roll != null && roll.twist() == GateRoll.Twist.DARKNESS && mood() == 0 ? 0.62F : 1, g = grey(), c = clear();
      float r = (0.50F + 0.12F * g + 0.12F * c) * dim, gr = (0.52F + 0.14F * g + 0.10F * c) * dim, b = (0.60F + 0.14F * g + 0.02F * c) * dim;
      colours.set(r + (0.72F - 0.45F * g) * lit, gr + (0.46F - 0.22F * g) * lit, b + (0.16F - 0.02F * g) * lit);
   }
}
