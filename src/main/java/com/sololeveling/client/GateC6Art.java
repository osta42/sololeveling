package com.sololeveling.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.sololeveling.FloorMob;
import com.sololeveling.FloorProp;
import com.sololeveling.GateC6;
import com.sololeveling.GateC6Creature;
import com.sololeveling.GateC6Drummer;
import com.sololeveling.GateC6Folk;
import com.sololeveling.GateLord;
import com.sololeveling.GateRoll;
import org.joml.Vector3f;

/** How everything on the mountain keeps time: skins, creatures, lamps, rings, and the hour before the sun. */
final class GateC6Art extends FloorArt {
   private static final String[] SIDES = {"L", "R"}, FEET = {"foreL", "foreR", "hindL", "hindR"};
   /** Parts of a ring, a wall, the answer: as in GateC6Shapes. */
   private static final int RING = 48, WALL = 40, ANSWER = 36;
   private static final float TURN = 6.2832F;
   /** What the hall was last seen to say: the beat's pace, how long it has gone on, and where the place's middle is. */
   private static volatile int tempo = -1;
   private static volatile float since;
   private static volatile double midX, midY, midZ;

   // ---------------------------------------------------------------- the beat

   private static int half() {
      return GateC6.HALF[Math.clamp(tempo < 0 ? phase() - 1 : tempo, 0, GateC6.HALF.length - 1)];
   }

   /** Beats since it began, with the part of the one going on; -1 when there is none. */
   private static float beats(float age) {
      return tempo == GateC6.HUSH ? -1 : (tempo < 0 ? age : since) / (2.0F * half());
   }

   /** 1 on the beat, gone a little later. */
   private static float struck(float age) {
      float b = beats(age);
      return b < 0 ? 0 : (float)Math.exp(-(b - Math.floor(b)) * 7);
   }

   /** 1 in the middle between two beats, 0 outside the time in which an answer counts. */
   private static float gold(float age) {
      float b = beats(age);
      return b < 0 ? 0 : Math.max(0, 1 - Math.abs((b - (float)Math.floor(b)) - 0.5F) * 2 * half() / (GateC6.WINDOW + 1.5F));
   }

   /** Something that is gold between two beats and else not there. */
   private static void shine(DeepArt.Pose p, String bone, float k) {
      if (k <= 0.02F) {
         p.hide(bone);
      } else {
         float g = 0.86F + 0.16F * k;
         p.size(bone, g, g, 1);
      }
   }

   @Override
   void pose(FloorMob mob, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int act, float t, float walk, float step, float dying) {
      switch (shape) {
         case "clapper" -> clapper(mob, p, stack, age, act, t, walk, step, dying);
         case "cymbalist" -> cymbalist(p, stack, age, act, t, walk, step, dying);
         case "thudder" -> thudder(p, stack, age, act, t, walk, step, dying);
         case "drummer" -> drummer(mob, p, stack, age, act, t, walk, step, dying);
         default -> {
         }
      }
   }

   // ---------------------------------------------------------------- those who serve it

   private static void clapper(FloorMob mob, DeepArt.Pose p, PoseStack stack, float age, int act, float t, float walk, float step, float dying) {
      int h = half();
      float open = 5 + 13 * gold(age) - 4 * struck(age), crouch = 0.35F * gold(age), pitch = 0, tail = 6 * sin(age * 0.14F), legs = 0, look = 7 * sin(age * 0.043F);
      boolean air = !mob.onGround() && act != FloorMob.SLEEP;
      switch (act) {
         case FloorMob.SLEEP -> {
            open = 1 + sin(age * 0.05F);
            crouch = 1;
            pitch = 14;
            look = 0;
         }
         case FloorMob.WAKE -> {
            crouch = 1 - ramp(t, 3, 10);
            open = 58 * hold(t, 4, 10, 13, 15);
            pitch = -16 * hold(t, 4, 10, 13, 16);
         }
         case GateC6Folk.Clapper.SNAP, GateC6Folk.Clapper.DOUBLE -> {
            float wide = hold(t, 2, h - 8, h - 2, h), shut = hold(t, h - 1, h, h + 3, h + 12);
            if (act == GateC6Folk.Clapper.DOUBLE) {
               wide = Math.max(wide, hold(t, h + 5, 2 * h - 6, 2 * h - 2, 2 * h));
               shut = Math.max(shut, hold(t, 2 * h - 1, 2 * h, 2 * h + 3, 2 * h + 12));
            }
            open = 74 * wide + 1;
            pitch = -16 * wide + 14 * shut;
            crouch = 0.8F * hold(t, 0, 4, h - 9, h - 7);
            tail = 30 * wide - 10 * shut;
         }
         case FloorMob.REEL, GateC6Creature.OPEN -> {
            open = 34 + 10 * sin(age * 0.7F);
            pitch = 20;
            crouch = 0.6F;
            look = 12 * sin(age * 0.3F);
            tail = -26;
         }
         default -> {
         }
      }
      if (air) {
         legs = 1;
         crouch = 0;
         pitch -= 10;
      }
      stack.translate(0, -0.2F * crouch - 0.42F * dying, 0);
      p.turn("body", pitch + 24 * dying, look, 80 * dying).turn("top", -open * 0.62F, 0, 0).turn("low", open * 0.38F, 0, 0).turn("tail", tail, 5 * sin(age * 0.09F), 0);
      for (int i = 0; i < 2; i++) {
         float s = i == 0 ? 1 : -1, w = 20 * walk * s * sin(step * TURN);
         p.turn("leg" + SIDES[i], w + 34 * crouch + 40 * legs, 0, 0).turn("shin" + SIDES[i], -46 * crouch - 34 * legs, 0, 0);
      }
   }

   private static void cymbalist(DeepArt.Pose p, PoseStack stack, float age, int act, float t, float walk, float step, float dying) {
      int h = half();
      float swing = 24 * walk * sin(step * TURN), nod = struck(age), up = gold(age), bow = 4 + 4 * nod, turn = 0, head = 0, armL = -8 + swing * 0.3F, armR = -8 - swing * 0.3F, foreL = -10 - 6 * up, foreR = -10 - 6 * up, wide = 6 + 8 * up, roll = 0;
      boolean gone = false;
      switch (act) {
         case FloorMob.SLEEP -> {
            bow = 16;
            head = 20;
            wide = 2;
            foreL = foreR = -30;
         }
         case FloorMob.WAKE -> {
            float k = hold(t, 3, 9, 12, 16);
            bow = 16 * (1 - ramp(t, 2, 10));
            head = 20 * (1 - ramp(t, 2, 8));
            armL = armR = -8 - 60 * k;
            wide = 50 * k;
         }
         case GateC6Folk.Cymbalist.PLATE -> {
            float back = hold(t, 0, h - 6, h - 3, h), on = hold(t, h - 2, h + 1, h + 6, h + 16), waits = hold(t, h + 10, h + 18, 3 * h + 8, 3 * h + 12), takes = hold(t, 3 * h + 8, 3 * h + GateC6.FLIES, 3 * h + 14, 3 * h + 20);
            turn = 52 * back - 46 * on - 20 * takes;
            armR = -8 - 60 * back - 84 * on - 80 * waits;
            foreR = -10 - 50 * back + 6 * on;
            wide = 6 + 20 * back;
            bow = 4 - 6 * back + 18 * on - 8 * takes;
            gone = t > h && t < 3 * h + GateC6.FLIES;
         }
         case GateC6Folk.Cymbalist.CLASH -> {
            float back = hold(t, 0, h - 6, h - 3, h), on = hold(t, h - 1, h, h + 5, h + 18);
            armL = armR = -8 - 62 * Math.max(back, on);
            foreL = foreR = -10 - 10 * back;
            wide = 6 + 66 * back - 26 * on;
            bow = 4 - 12 * back + 20 * on;
            roll = 4 * on * sin(age * 2.4F);
         }
         case FloorMob.REEL, GateC6Creature.OPEN -> {
            bow = -14;
            head = 12 + 6 * sin(age * 0.5F);
            wide = 60;
            armL = armR = -20;
         }
         default -> {
         }
      }
      stack.translate(0, 0.04F * up - 1.0F * dying, 0);
      if (dying > 0) {
         // paper and straw, and nobody in it
         p.size("chest", 1 + 0.5F * dying, Math.max(0.05F, 1 - 0.8F * dying), 1 + 0.5F * dying).turn("head", 50 * dying, 30 * dying, 0);
      }
      p.turn("hips", 0, turn, 0).turn("chest", bow, 0, 2 * walk * sin(step * TURN)).turn("head", head - bow * 0.6F + 5 * nod, -turn * 0.6F, 0).turn("coat0", 2 * sin(age * 0.08F) + 5 * up, 0, 1.5F * sin(age * 0.06F)).turn("coat1", 2 * sin(age * 0.07F + 1), 0, 1.5F * sin(age * 0.05F + 2));
      p.turn("armL", armL, 0, wide).turn("armR", armR, 0, -wide).turn("foreL", foreL, 0, roll).turn("foreR", foreR, 0, -roll).turn("legR", swing, 0, 0).turn("legL", -swing, 0, 0);
      p.turn("cymL", 0, 0, 3 * nod * sin(age * 2)).turn("cymR", 0, 0, 3 * nod * sin(age * 2 + 1));
      if (gone) {
         p.hide("cymR");
      }
   }

   private static void thudder(DeepArt.Pose p, PoseStack stack, float age, int act, float t, float walk, float step, float dying) {
      int h = half();
      float hit = struck(age), up = gold(age), jaw = 4 + 10 * hit, a = 6 * up, b = 0, c = 10 * up - 8 * hit, roll = 0, lie = 0, squat = 0.06F * hit, head = 0, lean = 0, side = 6 * sin(age * 0.05F);
      switch (act) {
         case FloorMob.SLEEP -> {
            a = -20;
            b = -30;
            c = -20;
            squat = 0.42F;
            jaw = 0;
            side = 0;
            up = 0;
         }
         case FloorMob.WAKE -> {
            squat = 0.42F * (1 - ramp(t, 3, 12));
            a = -20 * (1 - ramp(t, 3, 12)) + 30 * hold(t, 8, 13, 15, 17);
            jaw = 34 * hold(t, 8, 13, 17, 20);
         }
         case GateC6Folk.Thudder.STAMP -> {
            float back = hold(t, 0, h - 6, h - 3, h), on = hold(t, h - 1, h, h + 3, h + 16);
            a = -40 * back + 14 * on;
            b = -26 * back + 14 * on;
            c = -40 * back + 26 * on;
            squat = -0.10F * back + 0.3F * on;
            jaw = 34 * on;
            head = -10 * back;
         }
         case GateC6Folk.Thudder.ROLL -> {
            float down = ramp(t, 2, h - 5), end = ramp(t, h + GateC6Folk.Thudder.ROLLS, h + GateC6Folk.Thudder.ROLLS + 12);
            lie = down * (1 - end);
            roll = t < h ? -26 * hold(t, h - 9, h - 4, h - 3, h) : 360 * (float)((t - h) * GateC6Folk.Thudder.PACE / (TURN * 0.94F));
            if (t > h + GateC6Folk.Thudder.ROLLS) {
               roll = 0;
            }
            // the stick lies on its own skin, so nothing stands out as it turns
            a = 14 * lie;
            b = 14 * lie;
            c = 26 * lie;
            side = 0;
            up = 0;
         }
         case FloorMob.REEL, GateC6Creature.OPEN -> {
            head = 10 + 8 * sin(age * 0.4F);
            lean = 8 * sin(age * 0.23F);
            a = 30 + 10 * sin(age * 0.31F);
            jaw = 22;
            squat = 0.2F;
         }
         default -> {
         }
      }
      stack.translate(0, -squat - 1.2F * dying, 0);
      if (lie > 0) {
         // on its side, and round about itself
         stack.translate(0, 0.94F * lie + 0.0F, 0);
         stack.mulPose(Axis.XP.rotationDegrees(roll));
         stack.mulPose(Axis.ZP.rotationDegrees(90 * lie));
         stack.translate(0, -1.44F * lie, 0);
      }
      p.turn("trunk", lean * 0.5F + 70 * dying, 0, lean + 3 * walk * sin(step * TURN)).turn("head", head, 0, 0).turn("jaw", jaw, 0, 0).turn("tail", a, side, 0).turn("tail2", b, 0, 0).turn("tail3", c, 0, 0);
      p.move("skin", 0, act == GateC6Folk.Thudder.STAMP ? -0.16F * hold(t, h - 1, h, h + 1, h + 8) * (float)Math.cos((t - h) * 1.6F) : 0.03F * hit, 0);
      shine(p, "glow", up);
      for (String foot : FEET) {
         float w = (foot.equals("foreL") || foot.equals("hindR") ? 1 : -1) * 26 * walk * sin(step * TURN);
         p.turn(foot, w * (1 - lie) + (foot.startsWith("fore") ? -30 : 30) * lie, 0, 0).size(foot, 1, Math.max(0.3F, 1 - 1.1F * Math.max(0, squat) - 0.5F * lie), 1);
      }
   }

   // ---------------------------------------------------------------- the Drummer

   private static final class Stance {
      float bow, turn, lean, head, look, sink, legR, legL, shinR, shinL, hit;
      final float[] arm = {0, 0}, wide = {6, 6}, fore = {-14, -14}, stick = {0, 0}, in = {0, 0};
   }

   /** One beater up over the head and down before him: {@code up} and {@code on} as {@link #hold} gives them. */
   private static void blow(Stance s, int i, float up, float on) {
      s.arm[i] += -128 * up - 34 * on;
      s.fore[i] += -26 * up + 2 * on;
      s.stick[i] += -18 * up + 46 * on;
   }

   private static void drummer(FloorMob mob, DeepArt.Pose p, PoseStack stack, float age, int act, float t, float walk, float step, float dying) {
      Stance s = new Stance();
      int form = mob.form(), h = GateC6.HALF[Math.clamp(Math.max(form, 1) - 1, 0, GateC6.HALF.length - 1)];
      float swing = 18 * walk * sin(step * TURN), hit = struck(age), up = gold(age);
      s.legR = swing;
      s.legL = -swing;
      s.shinR = 18 * walk * Math.max(0, -sin(step * TURN + 1.2F));
      s.shinL = 18 * walk * Math.max(0, sin(step * TURN + 1.2F));
      s.lean = 3 * walk * sin(step * TURN);
      s.bow = 4 + 2 * hit;
      s.hit = hit;
      s.look = 6 * sin(age * 0.021F) * (1 - walk);
      s.arm[0] = -10 - 0.4F * swing;
      s.arm[1] = -10 + 0.4F * swing;
      // at rest too he keeps time: one beater, then the other
      int turn = (int)Math.max(0, beats(age)) & 1;
      s.arm[turn] -= 14 * up;
      s.fore[turn] -= 18 * up;
      switch (act) {
         case FloorMob.SLEEP -> s.head = 20;
         case FloorMob.WAKE -> {
            // three strokes on his own chest
            float rise = 1 - ramp(t, 0, 12);
            s.sink = 0.6F * rise;
            s.bow = 4 + 26 * rise;
            for (int k = 0; k < 3; k++) {
               float back = hold(t, 12 + k * 10, 17 + k * 10, 18 + k * 10, 20 + k * 10), on = hold(t, 18 + k * 10, 20 + k * 10, 21 + k * 10, 26 + k * 10);
               chest(s, k & 1, back, on);
               s.hit = Math.max(s.hit, on);
            }
            s.head = -14 * ramp(t, 10, 30);
         }
         case FloorMob.REEL -> {
            s.bow = -12;
            s.head = -10;
            s.wide[0] = s.wide[1] = 40;
         }
         case GateLord.TURN -> {
            float down = hold(t, 0, 10, 14, 18), roar = hold(t, 16, 20, 34, 48);
            chest(s, 0, down, hold(t, 14, 18, 20, 26));
            chest(s, 1, down, hold(t, 14, 18, 20, 26));
            s.bow = 4 + 14 * down - 16 * roar;
            s.head = -18 * roar;
            s.wide[0] = s.wide[1] = 6 + 62 * roar;
            s.arm[0] = s.arm[1] = Math.min(s.arm[0], -10 - 40 * roar);
         }
         case GateC6Drummer.DOWNBEAT -> {
            float back = hold(t, 0, h - 7, h - 4, h), on = hold(t, h - 2, h, h + 6, h + 22);
            blow(s, 0, back, on);
            s.turn = -20 * back + 16 * on;
            s.bow = 4 - 10 * back + 34 * on;
            s.legL -= 26 * on;
            s.shinL += 22 * on;
            s.sink = 0.34F * on;
            s.arm[1] -= 20 * back - 30 * on;
         }
         case GateC6Drummer.SWEEPS -> {
            for (int k = 0; k < 2; k++) {
               int at = h + k * 2 * h, i = k == 0 ? 1 : 0;
               float d = i == 0 ? 1 : -1, back = hold(t, k == 0 ? 0 : h + 8, at - 7, at - 3, at), on = hold(t, at - 2, at + 2, at + 6, at + 18);
               s.turn += d * (52 * back - 58 * on);
               s.arm[i] += -52 * Math.max(back, on);
               s.wide[i] += 62 * back - 26 * on;
               s.stick[i] += 18 * Math.max(back, on);
               s.bow += 12 * on;
            }
            s.sink = 0.1F;
         }
         case GateC6Drummer.LEAP -> {
            int lands = 3 * h, off = lands - GateC6Drummer.FLIES;
            float low = hold(t, 0, h, off - 2, off + 1), air = hold(t, off - 1, off + 4, lands - 4, lands), on = hold(t, lands - 2, lands, lands + 6, lands + 24);
            s.sink = 0.62F * Math.max(low, on);
            s.legR = s.legL = -44 * Math.max(low, on) - 30 * air;
            s.shinR = s.shinL = 66 * Math.max(low, on) + 50 * air;
            s.bow = 4 + 20 * low - 8 * air + 30 * on;
            for (int i = 0; i < 2; i++) {
               blow(s, i, air, on);
               s.arm[i] += 40 * low;
               s.wide[i] += 14 * air;
            }
         }
         case GateC6Drummer.STICKS -> {
            float squat = hold(t, 0, 9, 5 * h, 6 * h);
            s.sink = 0.5F * squat;
            s.legR = s.legL = -40 * squat;
            s.shinR = s.shinL = 58 * squat;
            s.bow = 4 + 26 * squat;
            for (int k = 1; k <= 5; k++) {
               int at = k * h, i = k & 1;
               float back = hold(t, at - h * 0.8F, at - 5, at - 3, at), on = hold(t, at - 2, at, at + 2, at + h * 0.6F);
               s.arm[i] += -74 * back - 20 * on;
               s.fore[i] += -24 * back;
               s.stick[i] += 40 * on;
               s.bow += 3 * on;
            }
         }
         case GateC6Drummer.ROLL -> {
            float all = hold(t, 0, 8, 7 * h, 7 * h + 12);
            for (int k = 0; k < GateC6Drummer.WALLS; k++) {
               int at = h + k * 2 * h;
               float back = hold(t, at - h * 0.7F, at - 5, at - 3, at), on = hold(t, at - 2, at, at + 3, at + h * 0.7F);
               chest(s, 0, back, on);
               chest(s, 1, back, on);
               s.hit = Math.max(s.hit, 1.6F * on);
               s.bow += 8 * on - 10 * back;
            }
            s.head = -10 * all;
            s.sink = 0.16F * all;
            s.legR = -14 * all;
            s.legL = 14 * all;
         }
         case GateC6Drummer.LOST -> {
            float k = hold(t, 0, 6, GateC6Drummer.LOSES - 14, GateC6Drummer.LOSES);
            s.bow = 4 + 22 * k + 2 * sin(age * 0.17F) * k;
            s.head = 16 * k + 5 * sin(age * 0.29F) * k;
            s.look = 24 * sin(age * 0.09F) * k;
            s.sink = 0.3F * k;
            s.legR = s.legL = -20 * k;
            s.shinR = s.shinL = 34 * k;
            for (int i = 0; i < 2; i++) {
               s.arm[i] = -10 - 6 * k + 5 * sin(age * 0.13F + i * 2) * k;
               s.fore[i] = -14 + 12 * k;
               s.stick[i] = 20 * k;
               s.wide[i] = 6 + 8 * k;
            }
            s.hit = 0;
         }
         case GateC6Drummer.OPEN -> {
            float k = Math.min(1, t / 6);
            s.bow = 4 + 16 * k + 5 * sin(age * 0.33F) * k;
            s.head = 12 * k;
            s.wide[0] = s.wide[1] = 6 + 14 * k;
            s.stick[0] = s.stick[1] = 30 * k;
            s.fore[0] = s.fore[1] = -4;
         }
         default -> {
         }
      }
      if (dying > 0) {
         // down on one knee, one hand flat on the skin; then he lifts his head
         float k = ramp(dying, 0, 0.3F), hears = ramp(dying, 0.42F, 0.62F), gone = ramp(dying, 0.72F, 1);
         s = new Stance();
         s.sink = 0.72F * k;
         s.legR = -78 * k;
         s.shinR = 84 * k;
         s.legL = 10 * k;
         s.shinL = 78 * k;
         s.bow = 4 + 26 * k - 8 * hears;
         s.arm[0] = -10 - 26 * k;
         s.fore[0] = -14 + 10 * k;
         s.stick[0] = 34 * k;
         s.arm[1] = -10 + 2 * k;
         s.stick[1] = 26 * k;
         s.head = 26 * k - 48 * hears;
         up = 0;
         if (gone > 0) {
            float g = Math.max(0.02F, 1 - gone);
            p.size("hips", g, g, g).size("legR", g, g, g).size("legL", g, g, g);
         }
      }
      stack.translate(0, -s.sink, 0);
      p.turn("hips", 0, s.turn, 0).turn("chest", s.bow, 0, s.lean).turn("apron", 6 * walk + 3 * sin(age * 0.06F) - s.legL * 0.2F, 0, 0);
      p.turn("head", s.head - s.bow * 0.5F, s.look - s.turn * 0.5F, -s.lean).turn("beard", -s.bow * 0.3F + 3 * sin(age * 0.07F), 0, 2 * sin(age * 0.05F)).turn("knot", 0, 0, 0).turn("mane", 4 * sin(age * 0.05F) + 10 * s.hit, 3 * sin(age * 0.04F), 0);
      p.turn("legR", s.legR, -s.turn * 0.7F, 0).turn("legL", s.legL, -s.turn * 0.7F, 0).turn("shinR", s.shinR, 0, 0).turn("shinL", s.shinL, 0, 0);
      for (int i = 0; i < 2; i++) {
         String q = SIDES[i];
         p.turn("arm" + q, s.arm[i], 0, i == 0 ? s.wide[i] : -s.wide[i]).turn("fore" + q, s.fore[i], 0, 0).turn("stick" + q, s.stick[i], i == 0 ? -s.in[i] : s.in[i], 0);
      }
      float throb = s.hit * (float)Math.cos(beats(age) < 0 ? 0 : (beats(age) - Math.floor(beats(age))) * 40);
      p.move("skin", 0, 0, 0.09F * throb).move("yoke", 0, 0.03F * s.hit, 0).turn("hoop", 2 * throb, 0, 1.5F * sin(age * 0.04F));
      shine(p, "glow", act == GateC6Drummer.LOST || act == GateC6Drummer.OPEN ? 0.7F + 0.3F * sin(age * 0.5F) : up);
      if (form < 2) {
         p.hide("tear");
      }
      for (int i = 0; i < 4; i++) {
         boolean lit = mob.flag(GateC6Drummer.PLATE + i);
         p.turn("pip" + i, (lit ? 20 : 5) * sin(age * (lit ? 0.7F : 0.11F) + i), 0, 0);
         if (!lit) {
            p.hide("lit" + i);
         }
      }
   }

   /** One beater out to the side, and onto the skin of his own chest. */
   private static void chest(Stance s, int i, float back, float on) {
      s.arm[i] += -34 * back - 30 * on;
      s.wide[i] += 44 * back - 12 * on;
      s.fore[i] += -30 * back - 34 * on;
      s.stick[i] += 62 * on;
      s.in[i] += 78 * on;
   }

   // ---------------------------------------------------------------- rings

   private static int arrangement() {
      GateRoll.Roll roll = roll();
      return roll == null ? 0 : roll.arrangement();
   }

   /** Its parts are put round it, as wide as they must be; those over other ground than its own are not there. */
   private static void ring(FloorProp prop, DeepArt.Pose p, float age, int state, float t, boolean wall) {
      double r = GateC6.wide(state, t, wall);
      int n = wall ? WALL : RING;
      boolean known = tempo >= 0;
      double x = prop.getX() - midX, z = prop.getZ() - midZ;
      int level = (int)Math.round(prop.getY() - midY), arrangement = arrangement();
      double most = state & 63;
      float fade = (state & GateC6.ECHO) == 0 ? 1 - 0.7F * ramp((float)r, (float)most - 3, (float)most) : 1, born = ramp(t, 0, 3);
      for (int i = 0; i < n; i++) {
         double a = TURN * i / n, dx = Math.sin(a), dz = Math.cos(a);
         if (r < 0 || wall && GateC6.gap(state, dx, dz, 99) || known && !GateC6.runs(arrangement, x + dx * r, z + dz * r, level)) {
            p.hide("s" + i);
            continue;
         }
         float wide = (float)(TURN * r / n) * 1.05F, high = fade * (0.4F + 0.6F * born) * (wall ? 1 + 0.06F * sin(age * 0.9F + i) : 1 + 0.16F * sin(age * 0.8F + i * 1.3F));
         p.move("s" + i, (float)(dx * r), 0.02F, (float)(dz * r)).turn("s" + i, 0, (float)Math.toDegrees(a), 0).size("s" + i, wide, high, wall ? 1 : 0.8F + 0.4F * fade);
      }
   }

   private static void answer(DeepArt.Pose p, float age, int state, float t) {
      double r = 6 + 2.9 * t;
      float k = (float)Math.pow(0.78, state) * ramp(t, 0, 6) * (1 - ramp(t, 66, 82));
      for (int i = 0; i < ANSWER; i++) {
         double a = Math.toRadians(-52 + 104 * (i + 0.5) / ANSWER);
         float wide = (float)(Math.toRadians(104) * r / ANSWER) * 1.04F, g = Math.max(0.02F, k * (1 + 0.2F * sin(age * 0.3F + i * 0.9F)));
         p.move("s" + i, (float)(Math.sin(a) * r), 0.5F * sin(age * 0.2F + i * 0.5F), (float)(Math.cos(a) * r)).turn("s" + i, 0, (float)Math.toDegrees(a), 0).size("s" + i, wide, 0.5F + g, Math.max(0.05F, g * 2));
      }
   }

   // ---------------------------------------------------------------- things

   private static void hall(DeepArt.Pose p, float age) {
      float sink = morning(), quiet = mood() >= GateC6.QUIET ? 1 : 0, late = mood() == GateC6.LATE ? ramp(moodSince(), 0, 900) : 0, heard = mood() == GateC6.ANSWERS ? moodSince() : -1;
      for (int i = 0; i < 3; i++) {
         float drift = quiet > 0 ? 0 : (i % 2 == 0 ? 1 : -1) * (1.6F + i) * sin(age * (0.004F - 0.0007F * i) + i);
         float low = heard >= 0 ? 0.018F * Math.min(150, heard) : sink > 0 ? 2.7F + 9 * sink : 0;
         p.turn("mist" + i, 0, drift, 0).move("mist" + i, 0, 0.25F * sin(age * 0.013F + i * 2) * (1 - quiet) + 2.6F * late - low, 0);
         if (sink > 0) {
            p.size("mist" + i, 1 + 0.1F * sink, Math.max(0.1F, 1 - 0.8F * sink), 1 + 0.1F * sink);
         }
      }
      float far = 0;
      if (heard >= 0) {
         float t = heard % 36;
         far = heard < 180 ? (float)Math.exp(-t * 0.12) * (float)Math.pow(0.8, (int)(heard / 36)) : 0;
      } else if (tempo < 0 && shown != null) {
         far = 0.6F;
      }
      p.move("farskin", 0, 0, 0.8F * far * sin(age * 1.6F));
      shine(p, "farglow", far);
      float lamp = heard >= 0 ? 1 + 1.2F * ramp(heard, 0, 30) : 1;
      p.size("lamp", lamp, lamp, lamp);
   }

   @Override
   void pose(FloorProp prop, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int state, float t) {
      switch (shape) {
         case "hall" -> {
            tempo = shown != null ? -1 : state;
            since = t;
            midX = prop.getX();
            midY = prop.getY();
            midZ = prop.getZ();
            hall(p, age);
         }
         case "ring", "ring_gold" -> ring(prop, p, age, state, t, false);
         case "wall" -> ring(prop, p, age, state, t, true);
         case "answer" -> answer(p, age, state, t);
         case "skin" -> {
            float b = beats(age), mine = b < 0 ? 0 : (float)Math.floorMod((long)Math.floor(b) - state / 4 % 4, 4L) == 0 && state % 4 != 2 ? struck(age) : 0;
            p.move("skin", 0, 0, 0.20F * mine * sin((b - (float)Math.floor(b)) * 60)).turn("rope", 0, 0, 0);
            shine(p, "lit", state % 4 == 1 ? 0.8F + 0.2F * sin(age * 0.8F) : state % 4 == 2 ? 0 : gold(age));
            for (int i = 0; i < 6; i++) {
               p.turn("paper" + i, 16 * mine + 4 * sin(age * 0.09F + i), 0, 3 * sin(age * 0.07F + i * 2));
            }
         }
         case "tassel" -> p.turn("cord", 4 * sin(age * 0.09F + (float)prop.getX()) + 12 * struck(age), 0, 3 * sin(age * 0.07F));
         case "drum" -> {
            float hit = state == 1 ? 1 - ramp(t, 0, 16) : 0.35F * struck(age);
            p.move("skin", 0, 0, 0.06F * hit * sin(age * 2.2F)).turn("drum", 2 * hit * sin(age * 1.1F), 0, 0);
            shine(p, "lit", state == 1 ? 1 - ramp(t, 10, 40) : gold(age));
         }
         case "old" -> {
            float hurt = Math.max(0, 1 - t / 14), hit = struck(age - 1.5F * half());
            p.turn("drum", (2 + 9 * hurt) * sin(age * 0.09F), 0, 5 * hurt * sin(age)).move("skin", 0, 0, 0.05F * hit * sin(age * 2));
            shine(p, "lit", gold(age));
            for (int i = 0; i < 4; i++) {
               if (state > 16 - i * 4) {
                  p.hide("tear" + i);
               }
               p.turn("paper" + i, 4 * sin(age * 0.09F + i), 0, 3 * sin(age * 0.07F + i * 2));
            }
         }
         case "rattle" -> {
            if (state == 1) {
               float k = 1 - ramp(t, 24, 60), s = (float)Math.sin(Math.min(t, 18) / 9 * TURN) * (t < 18 ? 1 : 0);
               stack.translate(0, 0.35F * ramp(t, 0, 4) * k, 0);
               p.turn("toy", -50 * ramp(t, 0, 4) * k, 0, 70 * s).turn("bead1", 0, 0, 60 * s).turn("bead-1", 0, 0, 60 * s);
            }
         }
         case "bulge" -> {
            float k = Math.max(0.03F, hold(t, 0, 1.5F, 4, 11));
            p.size("dome", 0.7F + 0.3F * k, k * 1.25F, 0.7F + 0.3F * k);
         }
         case "plate" -> {
            if (state == GateC6.FALLEN) {
               float fall = ramp(t, 0, 8);
               p.move("plate", 0, -0.95F * fall * fall, 0).turn("plate", 0, age * 9 * (1 - ramp(t, 8, 34)), 30 * (1 - fall) + 16 * (1 - ramp(t, 8, 34)) * sin(t * 1.7F));
            } else {
               p.move("plate", 0, 0.05F * sin(age * 0.6F), (float)GateC6.flight(t, state & 255, state >> 8)).turn("plate", 0, age * 47, 5 * sin(age * 0.9F));
            }
         }
         default -> {
         }
      }
   }

   // ---------------------------------------------------------------- its air

   private static boolean red() {
      GateRoll.Roll roll = roll();
      return roll != null && roll.red();
   }

   private static float dark() {
      GateRoll.Roll roll = roll();
      return roll != null && roll.twist() == GateRoll.Twist.DARKNESS ? 0.5F : 1;
   }

   private static float morning() {
      return mood() == GateC6.MORNING ? ramp(moodSince(), 0, 62) : 0;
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
      return shade(blend(red() ? 0xB07A6A : 0xBFC8B8, 0xF0DDB4, morning()), dark());
   }

   @Override
   float fogNear() {
      return mood() == GateC6.LATE ? 40 - 16 * ramp(moodSince(), 0, 900) : 40 + 40 * morning();
   }

   @Override
   float fogFar() {
      return mood() == GateC6.LATE ? 270 - 120 * ramp(moodSince(), 0, 900) : 270 + 120 * morning();
   }

   @Override
   void sky(GateSky sky) {
      float d = dark(), m = morning();
      boolean red = red();
      int strip = shade(blend(red ? 0xE88A5A : 0xF4D8AC, 0xFFE0A0, m), d), low = shade(blend(red ? 0xC08470 : 0xC9D2BC, 0xE8DCB4, m), d), mid = shade(blend(red ? 0x7E5058 : 0x86AEA8, 0xA6CCC4, m), d), high = shade(blend(red ? 0x4A2C40 : 0x4C7C88, 0x6CA4B8, m), d),
         top = shade(blend(red ? 0x2A1A30 : 0x2C5568, 0x3E7C9C, m), d);
      sky.dome(low, low, low, low, low, strip, strip, low, mid, high, high, top, top);
      if (m < 1) {
         sky.stars((int)(150 * (1 - m)), (int)(150 * (1 - m)) << 24 | 0xF4F8FF, 0.3);
      }
      // long clouds, lit from below
      for (int i = 0; i < 6; i++) {
         double at = 8 + i * 5.2;
         sky.bank(at, at + 0.9 + 0.3 * i, 1.7, (int)(64 - 6 * i) << 24 | shade(blend(strip, i % 2 == 0 ? 0xFFFFFF : mid, 0.35F), 0.98F), (i % 2 == 0 ? 0.5 : -0.4) * (1 - 0.1 * i), 40 + i * 9);
      }
      // the sun comes up between the two mountains, a little to the west of the other drum
      if (m > 0) {
         int sun = red ? 0xFFB088 : 0xFFF0C0;
         sky.disc(168, -3 + 10 * m, 3.4, 0xFF000000 | sun, 16 + 10 * m, (int)(180 * m) << 24 | sun);
      }
   }

   @Override
   void light(float lit, float sky, Vector3f c) {
      float d = dark(), m = morning();
      if (red()) {
         c.set((0.86F + 0.22F * lit) * d, (0.66F + 0.26F * lit) * d, (0.62F + 0.22F * lit) * d);
      } else {
         c.set((0.82F + 0.14F * m + 0.26F * lit) * d, (0.86F + 0.08F * m + 0.18F * lit) * d, (0.84F - 0.02F * m + 0.10F * lit) * d);
      }
   }
}
