package com.sololeveling.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.sololeveling.FloorMob;
import com.sololeveling.FloorProp;
import com.sololeveling.GateC4;
import com.sololeveling.GateC4Creature;
import com.sololeveling.GateC4Drover;
import com.sololeveling.GateC4Folk;
import com.sololeveling.GateLord;
import com.sololeveling.GateRoll;
import org.joml.Vector3f;

/** How the herd runs, those who drive it, and the storm that cannot pass. */
final class GateC4Art extends FloorArt {
   private static final String[] SIDES = {"L", "R"}, LEGS = {"foreL", "foreR", "hindL", "hindR"};
   /** Beasts in the ring, in one lot; steps in a row of prints: as in GateC4Shapes. */
   private static final int RING = 26, LOT = 7, STEPS = 54;
   private static final float TURN = 6.2832F;

   @Override
   void pose(FloorMob mob, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int act, float t, float walk, float step, float dying) {
      switch (shape) {
         case "heeler" -> heeler(p, stack, age, act, t, walk, step, dying);
         case "rodbearer" -> rodbearer(p, stack, age, act, t, walk, step, dying);
         case "thunderhead" -> thunderhead(p, stack, age, act, t, walk, step, dying);
         case "drover", "rider" -> drover(mob, shape.equals("rider"), p, stack, age, act, t, walk, step, dying);
         default -> {
         }
      }
   }

   // ---------------------------------------------------------------- his dogs and his hands

   private static void heeler(DeepArt.Pose p, PoseStack stack, float age, int act, float t, float walk, float step, float dying) {
      float s = sin(step * TURN), low = 3 * walk, neck = 10 * walk, head = -6 * walk + 3 * sin(age * 0.05F), jaw = 4 + 3 * sin(age * 0.3F), ears = 0, tail = 6 * sin(age * 0.16F), fore = 34 * walk * s, hind = -34 * walk * s, crouch = 0;
      switch (act) {
         case FloorMob.SLEEP -> {
            stack.translate(0, -0.36F + 0.012F * sin(age * 0.06F), 0);
            p.turn("neck", 24, 0, 0).turn("head", -4, 20, 0).turn("tail", -26, 24, 0);
            for (String leg : LEGS) {
               p.turn(leg, leg.startsWith("fore") ? -78 : 62, 0, 0).turn("shin" + leg, leg.startsWith("fore") ? 0 : -20, 0, 0);
            }
            return;
         }
         case FloorMob.WAKE -> {
            crouch = 1 - ramp(t, 4, 14);
            head = -24 * hold(t, 6, 12, 15, 20);
            jaw = 26 * hold(t, 6, 12, 15, 20);
         }
         case GateC4Folk.Heeler.NIP -> {
            float back = hold(t, 0, 8, 10, 13), on = hold(t, 10, 13, 16, 26);
            crouch = 0.6F * back;
            neck = 10 * back + 4 * on;
            head = -24 * back + 12 * on;
            jaw = 38 * back - 4 * on;
            ears = 30 * back;
            stack.translate(0, 0, 0.3F * on);
            fore = -30 * on;
            hind = 26 * on;
         }
         case GateC4Folk.Heeler.DRIVE -> {
            float back = hold(t, 0, 8, 11, 14), on = hold(t, 12, 14, 22, 34);
            crouch = back;
            neck = 14 * back - 22 * on;
            head = 6 * back + 6 * on;
            jaw = 40 * on + 4 * sin(t * 2.2F) * on;
            ears = 34 * back - 14 * on;
            tail = 20 * back + 34 * on;
            fore = 16 * on;
            hind = -14 * on;
         }
         case FloorMob.REEL, GateC4Creature.OPEN -> {
            neck = 26;
            head = 16 + 8 * sin(age * 0.5F);
            tail = -34;
            crouch = 0.5F;
            jaw = 14;
         }
         default -> {
         }
      }
      stack.translate(0, -0.24F * crouch - 0.05F * low * walk - 0.7F * dying, 0);
      p.turn("mid", 6 * crouch + 5 * walk * sin(step * TURN + 1.4F) + 30 * dying, 0, 70 * dying).turn("neck", neck, 0, 0).turn("head", head, 0, 0).turn("jaw", jaw, 0, 0).turn("bell", 14 * sin(age * 0.2F) * (0.2F + walk), 0, 0);
      p.turn("earL", ears * 0.5F, 0, -ears).turn("earR", ears * 0.5F, 0, ears).turn("tail", tail, 8 * sin(age * 0.11F), 0).size("tail", 1, 1, 1 + 0.12F * sin(age * 0.23F));
      p.turn("foreL", fore - 30 * crouch, 0, 0).turn("foreR", -fore * 0.7F - 30 * crouch, 0, 0).turn("hindL", hind + 24 * crouch, 0, 0).turn("hindR", -hind * 0.7F + 24 * crouch, 0, 0);
      p.turn("shinforeL", Math.max(0, fore) * 0.8F + 44 * crouch, 0, 0).turn("shinforeR", Math.max(0, -fore) * 0.8F + 44 * crouch, 0, 0).turn("shinhindL", Math.max(0, -hind) * 0.6F - 40 * crouch, 0, 0).turn("shinhindR", Math.max(0, hind) * 0.6F - 40 * crouch, 0, 0);
   }

   private static void rodbearer(DeepArt.Pose p, PoseStack stack, float age, int act, float t, float walk, float step, float dying) {
      float swing = 24 * walk * sin(step * TURN), bow = 5 + 2 * sin(age * 0.05F), turn = 0, armR = -6, armL = 6 + swing * 0.5F, goad = 0, head = 0, rods = 0;
      switch (act) {
         case FloorMob.SLEEP -> {
            bow = 20;
            head = 18;
            armL = 20;
         }
         case FloorMob.WAKE -> {
            bow = 20 - 15 * ramp(t, 4, 14);
            head = 18 * (1 - ramp(t, 4, 12));
            armL = 20 * (1 - ramp(t, 4, 14));
         }
         case GateC4Folk.Rodbearer.PLANT -> {
            // over the shoulder, one from the bundle, and out
            float back = hold(t, 0, 7, 9, 12), on = hold(t, 9, 12, 16, 28);
            armL = 6 - 168 * back - 74 * on;
            turn = 30 * back - 34 * on;
            bow = 5 - 12 * back + 22 * on;
            rods = 10 * back - 6 * on;
         }
         case GateC4Folk.Rodbearer.GOAD -> {
            float back = hold(t, 0, 10, 13, 16), on = hold(t, 13, 16, 22, 36);
            turn = -36 * back + 40 * on;
            armR = -6 + 30 * back - 46 * on;
            goad = Math.max(72 * back, 108 * on);
            bow = 5 - 4 * back + 16 * on;
         }
         case FloorMob.REEL, GateC4Creature.OPEN -> {
            bow = 34 + 3 * sin(age * 0.5F);
            head = -14;
            armR = -40;
            armL = -46;
            goad = 40;
            rods = -14;
         }
         default -> {
         }
      }
      stack.translate(0, -1.6F * dying, 0);
      if (dying > 0) {
         // the cape settles over nothing
         p.size("chest", 1 + 0.4F * dying, Math.max(0.05F, 1 - 0.8F * dying), 1 + 0.4F * dying).turn("head", 40 * dying, 30 * dying, 0).turn("rods", -70 * dying, 0, 24 * dying);
      }
      p.turn("hips", 0, turn, 0).turn("chest", bow, 0, 2 * walk * sin(step * TURN)).turn("head", head - bow * 0.6F, -turn * 0.6F, 0).turn("rods", rods, 0, 2 * walk * sin(step * TURN + 0.8F));
      p.turn("armR", armR, 0, 0).turn("armL", armL, 0, 0).turn("goad", goad, 0, 0).turn("legR", swing, 0, 0).turn("legL", -swing, 0, 0);
   }

   private static void thunderhead(DeepArt.Pose p, PoseStack stack, float age, int act, float t, float walk, float step, float dying) {
      float s = sin(step * TURN), pitch = 0, up = 0, head = 4 + 3 * sin(age * 0.05F), tail = 8 * sin(age * 0.09F), run = 0, scrape = 0, rear = 0, roll = 0;
      switch (act) {
         case FloorMob.SLEEP -> {
            head = 26;
            up = -0.03F;
            p.mode("veins", 1);
         }
         case FloorMob.WAKE -> {
            head = 26 - 50 * hold(t, 2, 10, 14, 20);
            if (t < 6) {
               p.mode("veins", 1);
            }
         }
         case GateC4Folk.Thunderhead.CHARGE -> {
            float low = hold(t, 0, 10, 22, 26);
            run = hold(t, 22, 25, 37, 44);
            head = 26 * low + 20 * run;
            pitch = 6 * low;
            scrape = low * Math.max(0, sin(t * 0.8F));
            tail = 20 * low + 40 * run;
         }
         case GateC4Folk.Thunderhead.REAR -> {
            rear = hold(t, 2, 14, 19, 24);
            float down = hold(t, 22, 24, 30, 42);
            pitch = -38 * rear + 8 * down;
            head = 22 * rear + 14 * down;
         }
         case FloorMob.REEL, GateC4Creature.OPEN -> {
            head = 30 + 5 * sin(age * 0.4F);
            pitch = 5;
            roll = 5 * sin(age * 0.23F);
            if ((int)(age / 3) % 3 != 0) {
               p.mode("veins", 1);
            }
         }
         default -> {
         }
      }
      stack.translate(0, up - 2.2F * dying, 0);
      if (rear > 0 || pitch != 0) {
         stack.translate(0, 0.9F, -1.0F);
         stack.mulPose(Axis.XP.rotationDegrees(pitch));
         stack.translate(0, -0.9F, 1.0F);
      }
      float g = Math.max(walk, run), beat = run > 0 ? age * 0.16F : step, w = run > 0 ? sin(beat * TURN) : s;
      p.turn("trunk", 5 * run * sin(beat * TURN + 1), 0, roll + 40 * dying).turn("head", head, 5 * sin(age * 0.033F) * (1 - g), 0).turn("tail", -tail, 8 * sin(age * 0.07F), 0).turn("mane", 2 * sin(age * 0.11F), 0, 0);
      if (dying > 0) {
         p.size("trunk", 1 + 0.5F * dying, Math.max(0.1F, 1 - 0.6F * dying), 1 + 0.4F * dying).mode("veins", 1);
      }
      float reach = 24 * walk + 44 * run;
      p.turn("foreL", reach * w - 40 * scrape - 50 * rear, 0, 0).turn("foreR", (run > 0 ? 0.8F : -1) * reach * w - 34 * rear, 0, 0).turn("hindL", -reach * w * (run > 0 ? 1 : 1) + 32 * rear, 0, 0).turn("hindR", (run > 0 ? -0.8F : 1) * reach * w + 32 * rear, 0, 0);
      p.turn("shinforeL", 30 * g * Math.max(0, w) + 60 * scrape + 80 * rear, 0, 0).turn("shinforeR", 30 * g * Math.max(0, run > 0 ? w : -w) + 60 * rear, 0, 0).turn("shinhindL", 26 * g * Math.max(0, -w), 0, 0).turn("shinhindR", 26 * g * Math.max(0, run > 0 ? -w : w), 0, 0);
   }

   // ---------------------------------------------------------------- the Drover

   private static final class Stance {
      float bow, turn, lean, head, look, armR = -4, wideR = 4, foreR, pole = -2, armL = -8, wideL = 6, foreL, open, sink, legR, legL, shinR, shinL, loop, cloak, storm = 1;
      /** The whip, 0 rolled up to 1 out; how it lies: pitch and side turn of each length. */
      float whip, lay, curl;
   }

   private static void drover(FloorMob mob, boolean rides, DeepArt.Pose p, PoseStack stack, float age, int act, float t, float walk, float step, float dying) {
      Stance s = new Stance();
      int form = mob.form();
      float swing = 16 * walk * sin(step * TURN);
      s.legR = swing;
      s.legL = -swing;
      s.shinR = 18 * walk * Math.max(0, -sin(step * TURN + 1.2F));
      s.shinL = 18 * walk * Math.max(0, sin(step * TURN + 1.2F));
      s.bow = 4 + 1.5F * sin(age * 0.045F);
      s.lean = 2.4F * walk * sin(step * TURN);
      s.look = 6 * sin(age * 0.02F) * (1 - walk);
      s.armL = -8 - swing * 0.5F;
      s.open = form >= 2 ? 1 : 0;
      s.cloak = 5 + 6 * walk + 3 * sin(age * 0.06F);
      s.loop = 5 * sin(age * 0.05F);
      switch (act) {
         case FloorMob.SLEEP -> s.head = 22;
         case FloorMob.WAKE -> {
            float k = ramp(t, 10, 34);
            s.head = 24 * (1 - k);
            s.bow = 4 + 16 * (1 - k);
            s.cloak += 14 * hold(t, 26, 34, 38, 50);
         }
         case FloorMob.REEL -> {
            s.bow = -10;
            s.head = -8;
            s.armL = -40;
            s.wideL = 34;
            s.wideR = 26;
         }
         case GateLord.TURN -> {
            float k = hold(t, 2, 18, 34, 50);
            s.bow = 14 * hold(t, 0, 10, 14, 20) - 14 * hold(t, 16, 20, 36, 50);
            s.head = -14 * k;
            s.wideL = 6 + 70 * k;
            s.wideR = 4 + 54 * k;
            s.open = form == 2 ? ramp(t, 14, 21) : 1;
            s.cloak = 5 + 30 * hold(t, 16, 21, 36, 50);
            s.storm = 1 + 0.5F * hold(t, 18, 24, 30, 48);
         }
         case GateC4Drover.LASH -> {
            float b1 = hold(t, 0, 12, 14, 16), on1 = hold(t, 13, 16, 19, 26), b2 = hold(t, 20, 30, 35, 38), on2 = hold(t, 35, 38, 44, 60);
            s.whip = Math.max(hold(t, 5, 14, 22, 30), hold(t, 24, 32, 48, 60));
            s.turn = 62 * b1 - 70 * on1 + 10 * b2;
            s.armL = -8 - 70 * Math.max(b1, on1) - 152 * b2 - 72 * on2;
            s.wideL = 6 + 50 * b1 - 20 * on1;
            s.lay = 62 * Math.max(b1, on1) + 60 * b2 + 62 * on2;
            s.curl = 30 * b1 - 14 * on1 - 34 * b2;
            s.bow = 4 - 6 * b2 + 24 * on2 + 8 * on1;
            s.shinR += 18 * on2;
            s.legR -= 22 * on2;
            s.cloak += 18 * Math.max(on1, on2);
         }
         case GateC4Drover.NOOSE -> {
            float back = hold(t, 0, 14, 17, 20), on = hold(t, 17, 20, 24, 34), hauls = mob.flag(GateC4Drover.HELD) ? hold(t, 24, 34, 52, 57) : 0, out = mob.flag(GateC4Drover.HELD) || t > 40 ? hold(t, 54, 58, 62, 76) : 0;
            s.armR = -4 - 44 * back - 58 * on - 50 * hauls - 66 * out;
            s.pole = -2 - 34 * back + 72 * on + 10 * hauls + 46 * out;
            s.turn = -18 * back + 14 * on - 24 * hauls + 44 * out;
            s.bow = 4 - 8 * back + 20 * on - 8 * hauls + 16 * out;
            s.loop = 30 * sin(t * 0.9F) * back;
            s.armL = -8 - 50 * Math.max(on, hauls);
            s.legL -= 20 * on;
         }
         case GateC4Drover.CALL -> {
            float up = hold(t, 0, 8, 19, 23), on = hold(t, 19, 22, 28, 40);
            s.whip = hold(t, 4, 10, 30, 38);
            s.armL = -8 - 152 * up - 80 * on;
            s.lay = 40 * up + 40 * on;
            s.curl = 44 * up - 10 * on;
            s.turn = 8 * sin(t * 0.7F) * up;
            s.head = -16 * up;
            s.bow = 4 - 8 * up + 12 * on;
            s.cloak += 12 * on;
         }
         case GateC4Drover.STRIKES -> {
            float k = 0;
            for (int i = 0; i < 3; i++) {
               k += hold(t, 14 * i, 14 * i + 5, 14 * i + 6, 14 * i + 7) - 0.5F * hold(t, 14 * i + 6, 14 * i + 7, 14 * i + 9, 14 * i + 13);
            }
            s.armR = -4 - 34 * k;
            s.pole = -2 + 32 * k;
            p.move("pole", 0, 0.9F * Math.max(0, k), 0);
            s.head = -12 * hold(t, 0, 8, 46, 62);
            s.wideL = 6 + 50 * hold(t, 0, 8, 46, 62);
            s.storm = 1 + 0.3F * hold(t, 0, 8, 46, 62);
         }
         case GateC4Drover.RIDE -> {
            if (!rides) {
               float up = ramp(t, 8, 16);
               s.whip = 0.6F * hold(t, 2, 8, 14, 22);
               s.armL = -8 - 130 * hold(t, 0, 6, 12, 20);
               s.lay = 40;
               s.cloak += 26 * up;
               s.bow = 4 + 10 * up;
            }
         }
         case GateC4Drover.DOWN -> {
            float k = hold(t, 0, 6, 54, 70);
            s.sink = 1.35F * k;
            s.legR = -74 * k;
            s.shinR = 78 * k;
            s.legL = 8 * k;
            s.shinL = 74 * k;
            s.bow = 4 + 26 * k + 3 * sin(age * 0.2F) * k;
            s.head = 20 * k + 4 * sin(age * 0.33F) * k;
            s.armR = -4 - 30 * k;
            s.pole = -2 - 4 * k;
            s.armL = -8 - 46 * k;
            s.lean = 6 * k;
            s.open = Math.max(s.open, 0.7F * k);
         }
         case GateC4Drover.OPEN -> {
            float k = Math.min(1, t / 5);
            s.bow = 24 * k + 3 * sin(age * 0.4F);
            s.armR = -76 * k;
            s.pole = 40 * k;
            s.wideL = 44 * k;
            s.head = -10 * k;
            s.lean = 5 * sin(age * 0.3F);
            s.legR = -22 * k;
            s.legL = 18 * k;
            s.cloak += 12 * k;
         }
         default -> {
         }
      }
      if (rides) {
         ride(s, p, stack, age, t);
      }
      if (dying > 0) {
         float k = ramp(dying, 0, 0.35F), gone = ramp(dying, 0.45F, 1);
         s.sink = 1.35F * k;
         s.legR = -74 * k;
         s.shinR = 78 * k;
         s.legL = 8 * k;
         s.shinL = 74 * k;
         s.bow = 4 + 18 * k;
         s.head = 26 * k;
         s.open = 1 - gone;
         s.whip = 0;
         s.storm = 1 - gone;
         // nothing holds the cloak up any more
         float high = Math.max(0.06F, 1 - 0.94F * gone);
         p.size("chest", 1 + 0.25F * gone, high, 1 + 0.35F * gone).move("chest", 0, -1.3F * gone, 0);
         p.turn("pole", 0, 0, 80 * gone);
         float legs = Math.max(0.02F, 1 - gone);
         p.size("legR", legs, legs, legs).size("legL", legs, legs, legs);
         if (gone > 0.96F) {
            p.hide("hips");
         }
      }
      if (mob.flag(GateC4Drover.AWAY)) {
         stack.scale(0.001F, 0.001F, 0.001F);
      }
      if (!rides) {
         stack.translate(0, -s.sink, 0);
      }
      p.turn("hips", 0, s.turn, 0).turn("chest", s.bow, 0, s.lean).turn("head", s.head - s.bow * 0.6F, s.look - s.turn * 0.5F, -s.lean).turn("beard", -s.bow * 0.5F + 3 * sin(age * 0.08F), 0, 2 * sin(age * 0.05F)).turn("bells", -s.bow * 0.6F, 0, 3 * sin(age * 0.09F));
      p.turn("legR", s.legR, -s.turn * 0.7F, 0).turn("legL", s.legL, -s.turn * 0.7F, 0).turn("shinR", s.shinR, 0, 0).turn("shinL", s.shinL, 0, 0);
      p.turn("armR", s.armR, 0, -s.wideR).turn("foreR", s.foreR, 0, 0).turn("pole", s.pole - s.armR * 0.7F - s.bow * 0.5F, 0, s.wideR).turn("loop", s.loop, 0, s.loop * 0.6F);
      p.turn("armL", s.armL, 0, s.wideL).turn("foreL", s.foreL, 0, 0);
      p.turn("cloak", s.cloak, 0, 1.5F * sin(age * 0.05F)).turn("flapL", -3 * s.open - 2, 62 * s.open, 5 * s.open + sin(age * 0.07F)).turn("flapR", -3 * s.open - 2, -62 * s.open, -5 * s.open - sin(age * 0.07F));
      float beat = s.storm * (1 + 0.05F * sin(age * 0.3F));
      p.size("storm", Math.max(0.02F, beat), Math.max(0.02F, beat), Math.max(0.02F, beat)).turn("storm", 0, 5 * sin(age * 0.04F), 0);
      if (s.open < 0.05F) {
         p.hide("storm").hide("bolt");
      } else if ((int)(age / 2) % 7 > 2 && s.storm < 1.2F) {
         p.hide("bolt");
      }
      if (mob.flag(GateC4Drover.HELD)) {
         p.hide("loop");
      } else {
         p.hide("caught");
      }
      if (s.whip > 0.05F) {
         p.hide("coil");
         float size = Math.max(0.1F, s.whip);
         p.turn("whip", s.lay - s.bow, 0, 0);
         for (int i = 0; i < 5; i++) {
            p.turn("lash" + i, s.lay * 0.05F + 5 * sin(age * 0.8F + i), s.curl * 0.55F, 0);
         }
         p.size("whip", 1, 1, size);
      } else {
         p.hide("whip").turn("coil", 8 * sin(age * 0.06F), 0, 0);
      }
   }

   /** Legs along its flanks, the pole laid out to one side and the loop going round. */
   private static void ride(Stance s, DeepArt.Pose p, PoseStack stack, float age, float t) {
      gallop(p, "M", age * 0.15F, 1);
      stack.translate(0, 0.18F * Math.abs(sin(age * 0.15F * TURN)), 0);
      s.legR = -34;
      s.legL = -34;
      s.shinR = 52;
      s.shinL = 52;
      s.turn = 0;
      s.bow = 16;
      s.cloak = 40 + 8 * sin(age * 0.4F);
      s.open = 1;
      s.armR = -62;
      s.wideR = 34;
      s.pole = -2 + 12 * sin(age * 0.5F);
      s.loop = 40 * sin(age * 0.5F);
      s.armL = -40;
      p.move("hips", 0, -0.35F, 0);
   }

   // ---------------------------------------------------------------- the herd

   /** One of them at a run. {@code beat} in turns. */
   private static void gallop(DeepArt.Pose p, String n, float beat, float k) {
      float w = sin(beat * TURN), v = sin(beat * TURN + 0.8F);
      p.turn("trunk" + n, 6 * k * sin(beat * TURN + 1.6F), 0, 0).turn("head" + n, 12 * k - 8 * k * sin(beat * TURN + 1.2F), 0, 0);
      p.turn("foreL" + n, 48 * k * w, 0, 0).turn("foreR" + n, 48 * k * v, 0, 0).turn("hindL" + n, -46 * k * w, 0, 0).turn("hindR" + n, -46 * k * v, 0, 0);
   }

   private static void herd(DeepArt.Pose p, PoseStack stack, float age, int state, float since) {
      float far = (float)(since * GateC4.SPEED), up = 0;
      if (state == 2 && far > 98) {
         // over the last hill and on
         float k = far - 98;
         up = 0.010F * k * k;
      }
      stack.translate(0, up, far);
      for (int i = 0; i < LOT; i++) {
         float beat = age * 0.115F + i * 0.37F;
         gallop(p, "" + i, beat, 1);
         p.move("trunk" + i, 0.22F * sin(age * 0.09F + i * 1.7F), 0.24F * Math.abs(sin(beat * TURN)), 0.5F * sin(age * 0.06F + i * 2.1F));
      }
      for (int i = 0; i < 6; i++) {
         float k = (age * 0.09F + i * 0.31F) % 1, g = 0.6F + 1.5F * k;
         if (up > 0.5F || far < 6) {
            p.hide("dust" + i);
         } else {
            p.move("dust" + i, 0, 1.1F * k, -3.4F * k).size("dust" + i, g, g * (1 - 0.6F * k), g);
         }
      }
      if (state == 2) {
         float gone = 1 - ramp(since, 92, 117);
         if (gone < 1) {
            for (int i = 0; i < LOT; i++) {
               p.size("trunk" + i, Math.max(0.02F, gone), Math.max(0.02F, gone), Math.max(0.02F, gone));
            }
         }
      }
   }

   /** They light one after another the way the herd will run, and go out behind the last of them. {@code state}: ticks until it comes. */
   private static void prints(DeepArt.Pose p, float age, int state, float since) {
      float lit = STEPS * Math.min(1, since / Math.max(1, state * 0.72F));
      for (int i = 0; i < STEPS; i++) {
         float mine = lit - i, out = (float)(state + (i * 113 / 54.0 + 38) / GateC4.SPEED);
         if (mine <= 0 || since > out + 5) {
            p.hide("p" + i);
            continue;
         }
         // a bright place runs along what is lit: which way is never in doubt
         float run = (since * 1.7F - i) % 18;
         float fresh = Math.max(0, 1 - mine / 5), wave = run >= 0 && run < 4 ? 1 - run / 4 : 0, k = Math.max(0.02F, 1 - ramp(since, out - 2, out + 5));
         p.size("p" + i, k, 1 + 6 * fresh + 5 * wave, k);
      }
   }

   private static void hall(DeepArt.Pose p, float age) {
      float open = mood() >= GateC4.OPENS ? moodSince() + (mood() == GateC4.EVENING ? 96 : 0) : 0, late = mood() == GateC4.LATE ? 1 : 0;
      p.turn("wall0", 0, 2.5F * sin(age * 0.006F), 0).turn("wall1", 0, -3 * sin(age * 0.005F + 1), 0);
      float sink = ramp(open, 34, 150);
      if (sink >= 1) {
         p.hide("wall0").hide("wall1");
      } else if (sink > 0) {
         float g = Math.max(0.03F, 1 - sink);
         p.size("wall0", 1 + 0.12F * sink, g, 1 + 0.12F * sink).size("wall1", 1 + 0.25F * sink, g, 1 + 0.25F * sink).move("wall0", 0, -2 * sink, 0).move("wall1", 0, -3 * sink, 0);
      }
      // they run with the sun behind them, for ever
      float round = age * (0.62F + 0.12F * late);
      p.turn("ring", 0, -round, 0);
      for (int i = 0; i < RING; i++) {
         float beat = age * 0.10F + i * 0.43F;
         p.move("r" + i, 0, 0.9F * Math.abs(sin(beat * TURN * 0.5F)), 0).turn("r" + i, 7 * sin(beat * TURN * 0.5F + 0.8F), 0, 0);
         if (open > 0) {
            // whoever comes to the north leaves the ring there
            float gone = ramp(open, 12 + i * 3.4F, 30 + i * 3.4F), g = Math.max(0.02F, 1 - gone);
            if (gone >= 1) {
               p.hide("r" + i);
            } else {
               p.size("r" + i, g, g, g).move("r" + i, 0, 6 * gone, 0);
            }
         }
      }
      // the first of them, in the sky
      float beat = age * 0.012F, w = sin(beat * TURN), v = sin(beat * TURN + 1.2F);
      p.move("trunk", 0, 1.4F * sin(beat * TURN * 2), 0).turn("trunk", 0, 0, 1.6F * sin(beat * TURN + 0.6F)).turn("head", 0, 0, -3 + 4 * sin(beat * TURN + 1)).turn("tail", 0, 4 * sin(age * 0.02F), 5 * sin(age * 0.017F));
      p.turn("leg0", 0, 0, 13 * w).turn("leg1", 0, 0, 13 * v).turn("leg2", 0, 0, -13 * w).turn("leg3", 0, 0, -13 * v);
      int flick = (int)(age / 3) * 7919 % 101;
      if (flick > (phase() >= 2 ? 34 : 18)) {
         p.mode("veins", 1);
      }
      if (open > 0) {
         float k = ramp(open, 30, 190), g = Math.max(0.03F, 1 - 0.94F * k);
         p.size("trunk", g, g, g).move("trunk", 70 * k * k, 26 * k, -130 * k).turn("trunk", 0, 60 * ramp(open, 24, 80), 0).size("rain", 1, Math.max(0.02F, 1 - ramp(open, 20, 80)), 1);
         if (open > 188) {
            p.hide("trunk");
         }
         if (open > 78) {
            p.hide("rain");
         }
      }
   }

   // ---------------------------------------------------------------- things

   @Override
   void pose(FloorProp prop, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int state, float since) {
      switch (shape) {
         case "hall" -> hall(p, age);
         case "herd" -> herd(p, stack, age, state, since);
         case "prints", "prints_gold" -> prints(p, age, state, since);
         case "bell" -> {
            float wind = mood() >= GateC4.EVENING ? 0.4F : phase() >= 2 ? 1.5F : 1, ring = state == 1 ? 1 - ramp(since, 0, 60) : 0, s = 46 * ring * sin(since * 0.45F) + 2.5F * wind * sin(age * 0.07F + (float)prop.getX());
            p.turn("bell", s, 0, 0).turn("tongue", -s * 1.3F, 0, 0).turn("post", 1.4F * ring * sin(since * 0.45F), 0, 0);
            for (int i = 0; i < 3; i++) {
               p.turn("rag" + i, 5 * wind * sin(age * 0.13F + i * 2), 9 * wind * sin(age * 0.09F + i), 0);
            }
            if (state == 1) {
               p.hide("glow");
            } else {
               float g = 1 + 0.06F * sin(age * 0.12F);
               p.size("glow", g, 1, g);
            }
         }
         case "wagon" -> {
            if (state == 1) {
               // on its side, one wheel still in the wind
               stack.translate(0.5F, 0.72F, 0);
               stack.mulPose(Axis.ZP.rotationDegrees(84));
               stack.translate(0.2F, -0.5F, 0);
               p.turn("wheel3", age * 1.1F, 0, 0).turn("wheel1", 20 * sin(age * 0.02F), 0, 0);
            }
         }
         case "lead" -> {
            // the rope pays out as the drovers win
            float k = state / 20.0F, low = 1.05F * (1 - k), hurt = Math.max(0, 1 - since / 14);
            p.move("bell", 0, -low, 0).size("rope", 1, 1 + low * 16 / 9.0F, 1).turn("bell", (3 + 9 * hurt) * sin(age * 0.09F), 0, 2 * sin(age * 0.06F)).turn("tongue", -4 * sin(age * 0.09F), 0, 0).turn("frame", 0, 0, 1.4F * hurt * sin(age));
         }
         case "rod" -> {
            if (state == 1) {
               p.turn("rod", 84 * ramp(since, 0, 7), 0, 0).hide("hum");
            } else {
               float fall = 1 - ramp(since, 0, 4);
               p.move("rod", 0, 9 * fall, 0).turn("rod", 0, 0, 5 * sin(age * 1.9F) * hold(since, 4, 6, 60, 90) * 0.4F);
               if (fall > 0 || (int)(age / 2) % 3 == 0) {
                  p.hide("hum");
               }
            }
         }
         case "bolt" -> {
            float k = 1 - ramp(since, 3, 9);
            if (since > 2 && since < 3.4F) {
               p.hide("bolt");
            }
            k = Math.max(0.02F, k);
            p.size("bolt", Math.max(0.05F, k), 1, Math.max(0.05F, k)).size("foot", 0.6F + 0.12F * Math.min(8, since), k, 0.6F + 0.12F * Math.min(8, since));
         }
         case "calf" -> calf(p, stack, age, state, since);
         default -> {
         }
      }
   }

   private static void calf(DeepArt.Pose p, PoseStack stack, float age, int state, float since) {
      if (state == 0) {
         stack.translate(0, -0.33F, 0);
         p.turn("head", 34, 44, 0).turn("tail", 0, 40, 0).size("trunk", 1 + 0.02F * sin(age * 0.07F), 1 + 0.03F * sin(age * 0.07F), 1);
         p.turn("foreL", -84, 0, 0).turn("foreR", -84, 0, 0).turn("hindL", 80, 0, 0).turn("hindR", 80, 0, 0);
         return;
      }
      if (state == 1) {
         float k = ramp(since, 0, 14), shake = hold(since, 14, 18, 28, 36);
         stack.translate(0, -0.33F * (1 - k), 0);
         p.turn("trunk", 0, 0, 12 * shake * sin(since * 1.6F)).turn("head", 34 * (1 - k) - 6 * k + 3 * sin(age * 0.05F), 44 * (1 - k) + 20 * k * sin(age * 0.03F), 0).turn("tail", 0, 26 * sin(age * 0.3F) * k, 0);
         for (String leg : LEGS) {
            p.turn(leg, (leg.startsWith("fore") ? -84 : 80) * (1 - k), 0, 0);
         }
         return;
      }
      double[] at = GateC4.calf(since, state == 3 ? 1 : -1);
      stack.translate(at[0], at[1], at[2]);
      stack.mulPose(Axis.YP.rotationDegrees((float)-at[3]));
      float run = (float)at[4], beat = age * 0.17F, w = sin(beat * TURN);
      stack.translate(0, 0.22F * run * Math.abs(w), 0);
      p.turn("trunk", 9 * run * sin(beat * TURN + 1), 0, 0).turn("head", -10, 0, 6 * (1 - run) * sin(age * 0.1F)).turn("tail", 30 * run, 18 * sin(age * 0.4F), 0);
      p.turn("foreL", 50 * run * w, 0, 0).turn("foreR", 44 * run * w, 0, 0).turn("hindL", -50 * run * w, 0, 0).turn("hindR", -44 * run * w, 0, 0);
      float g = 1 - 0.7F * ramp(since, 96, 130);
      stack.scale(g, g, g);
   }

   // ---------------------------------------------------------------- its air

   private static boolean red() {
      GateRoll.Roll roll = roll();
      return roll != null && roll.red();
   }

   private static float dark() {
      GateRoll.Roll roll = roll();
      return roll != null && roll.twist() == GateRoll.Twist.DARKNESS ? 0.55F : 1;
   }

   /** How far the storm has gone. */
   private static float evening() {
      return mood() == GateC4.EVENING ? ramp(moodSince(), 0, 90) : 0;
   }

   /** The second phase brings the rain. */
   private static float heavy() {
      return phase() >= 2 && mood() < GateC4.OPENS ? 1 : 0;
   }

   private static int blend(int a, int b, float k) {
      int out = 0;
      for (int s = 0; s <= 16; s += 8) {
         out |= Math.round((a >>> s & 255) + ((b >>> s & 255) - (a >>> s & 255)) * k) << s;
      }
      return out;
   }

   private static int shade(int c, float by) {
      return (int)((c >> 16 & 255) * by) << 16 | (int)((c >> 8 & 255) * by) << 8 | (int)((c & 255) * by);
   }

   @Override
   int fog() {
      return shade(blend(red() ? 0x7A3038 : 0x9A7F78, 0xE8C088, evening()), dark() * (1 - 0.22F * heavy()));
   }

   @Override
   float fogNear() {
      return 34 - 14 * heavy() + 60 * evening();
   }

   @Override
   float fogFar() {
      return 260 - 70 * heavy() + 160 * evening();
   }

   @Override
   void sky(GateSky sky) {
      float d = dark() * (1 - 0.2F * heavy()), e = evening(), late = mood() == GateC4.LATE ? ramp(moodSince(), 0, 400) : 0;
      boolean red = red();
      int top = shade(blend(red ? 0x241018 : 0x2A2C40, 0x2E4478, e), d), high = shade(blend(red ? 0x40182A : 0x43425A, 0x5C7CA8, e), d), mid = shade(blend(red ? 0x7A2A34 : 0x6E6274, 0xB8C49C, e), d);
      int strip = shade(blend(red ? 0xE0503A : blend(0xF2B65A, 0xA06848, 0.7F * late), 0xFFD28A, e), dark());
      // from the storm's lid down: slate, mauve, and a strip of evening that it never reaches
      int under = shade(red ? 0x3A141C : 0x5A4A48, d), warm = shade(blend(strip, mid, 0.55F), 1);
      sky.dome(under, under, under, under, under, strip, strip, warm, mid, high, top, top, top);
      int a = 255 * (int)(100 * (1 - e)) / 100;
      if (e > 0.1F) {
         sky.stars((int)(260 * e), (int)(200 * e) << 24 | 0xE6F0FF, 0.34);
      }
      if (e < 1) {
         // ragged cloud over it, one thin sheet on another, each lower than the last
         for (int i = 0; i < 9; i++) {
            float k = i / 8.0F;
            sky.bank(90, 46 - 35 * k, 5 - 2.4 * k, (int)(a * 0.2F) << 24 | blend(shade(top, 0.8F), shade(blend(mid, high, 0.5F), 0.94F), k), (i % 2 == 0 ? 1 : -1) * (0.5 + 0.4 * k), 3 + i * 5);
         }
         // and streaks of lit cloud under the lid
         for (int i = 0; i < 4; i++) {
            double low = 9 + i * 3.1;
            sky.bank(low, low + 0.5, 1.3, (int)(a * 0.22F) << 24 | shade(blend(strip, mid, 0.35F + 0.15F * i), 0.95F), 0.7 - 0.3 * i, 60 + i * 7);
         }
         // rain far off
         for (int i = 0; i < 5; i++) {
            sky.curtain(20 + i * 74, 48 + i * 74, 1, 19, (int)(70 * (1 - e)) << 24 | shade(mid, 0.8F), 2, 0.6, 20 + i);
         }
         // lightning behind the clouds
         int flash = (int)(sky.time / 4) * 7919 % 97;
         if (flash < 5 + 6 * heavy()) {
            double yaw = (int)(sky.time / 40) * 137.5 % 360;
            sky.disc(yaw, 22, 7, (int)(90 * (1 - e)) << 24 | (red ? 0xFFB0A0 : 0xDCE6FF), 22, (int)(120 * (1 - e)) << 24 | (red ? 0xFF8070 : 0xB8C8FF));
         }
      }
      // the last light, in the west
      int sun = red ? 0xFF6A48 : 0xFFE2A0;
      sky.disc(285, 1.6 + 2 * e, 2.6, 0xFF000000 | sun, 12 + 8 * e, 0xA0000000 | sun);
   }

   @Override
   void light(float lit, float sky, Vector3f c) {
      float d = dark() * (1 - 0.12F * heavy()), e = evening();
      if (red()) {
         c.set((0.78F + 0.28F * lit) * d, (0.50F + 0.34F * lit) * d, (0.50F + 0.28F * lit) * d);
      } else {
         c.set((0.84F + 0.06F * e + 0.24F * lit) * d, (0.76F + 0.08F * e + 0.24F * lit) * d, (0.70F + 0.04F * e + 0.16F * lit) * d);
      }
   }
}
