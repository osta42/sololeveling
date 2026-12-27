package com.sololeveling.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.sololeveling.FloorMob;
import com.sololeveling.FloorProp;
import com.sololeveling.GateB8;
import com.sololeveling.GateB8Bee;
import com.sololeveling.GateB8Bloom;
import com.sololeveling.GateB8Folk;
import com.sololeveling.GateLord;
import com.sololeveling.GateRoll;
import org.joml.Vector3f;

/** How the Obsidian Flower moves, and its air: a night of ash lit from inside the flower, and at last an ordinary morning. */
final class GateB8Art extends FloorArt {

   // ---------------------------------------------------------------- creatures

   @Override
   void pose(FloorMob mob, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int act, float t, float walk, float step, float dying) {
      switch (shape) {
         case "pruner" -> pruner(p, stack, age, act, t, walk, step, dying);
         case "waterer" -> waterer(p, stack, age, act, t, walk, step, dying);
         case "bulb" -> bulb(p, stack, age, act, t, walk, step, dying);
         case "gardener" -> gardener(p, stack, age, act, t, walk, step, dying);
         case "bee" -> bee(mob, p, stack, age, act, t, walk, step, dying);
         default -> {
         }
      }
   }

   private static float asleep(int act, float t, float from, float to) {
      return act == FloorMob.SLEEP ? 1 : act == FloorMob.WAKE ? 1 - ramp(t, from, to) : 0;
   }

   private static void body(DeepArt.Pose p, PoseStack stack, float age, float walk, float step, float tall, float bow, float turn, float head, float armL, float armR, float foreL, float foreR, float low, float stride, float dying) {
      float swing = sin(step * 6.2832F) * 30 * walk;
      if (dying > 0) {
         // glass: it goes at the knees and comes down all in one
         float a = ramp(dying, 0, 0.35F), b = ramp(dying, 0.3F, 0.75F);
         low = 0.5F * a;
         bow = 12 * a + 68 * b;
         head = 24 * a;
         armL = armR = -30 * b;
         swing = 0;
         stride = 0;
         if (dying > 0.6F) {
            p.mode("eyes", 3);
         }
      }
      stack.translate(0, (0.04F * walk * Math.abs(sin(step * 6.2832F)) - low) * tall, 0);
      float knee = low * 105;
      p.turn("body", bow, turn, 0).turn("head", head - bow * 0.4F, -turn * 0.5F, 0);
      p.turn("armL", armL - swing * 0.3F, 0, 0).turn("armR", armR + swing * 0.3F, 0, 0).turn("foreL", foreL, 0, 0).turn("foreR", foreR, 0, 0);
      p.turn("legL", swing - knee - stride, 0, 0).turn("legR", -swing - knee + stride * 0.7F, 0, 0).turn("shinL", Math.max(0, -swing) * 0.9F + knee * 1.95F + stride, 0, 0).turn("shinR", Math.max(0, swing) * 0.9F + knee * 1.95F, 0, 0);
   }

   private static void pruner(DeepArt.Pose p, PoseStack stack, float age, int act, float t, float walk, float step, float dying) {
      float s = asleep(act, t, 4, 18), bow = 10 + 1.5F * sin(age * 0.05F) + 12 * s, turn = 0, head = -4 + 22 * s, arms = -14, open = 7 + 3 * sin(age * 0.07F), pitch = 10 + 16 * s, low = 0, stride = 0, side = 0;
      if (act == FloorMob.REST && walk < 0.1F) {
         // it snips at nothing
         open = 4 + 11 * Math.abs(sin(age * 0.11F));
      }
      switch (act) {
         case GateB8Folk.Pruner.SNIP -> {
            float back = hold(t, 0, 10, 14, 16), on = hold(t, 14, 17, 22, 34);
            open = 7 + 34 * back - 8 * on;
            bow = 10 - 8 * back + 18 * on;
            pitch = 4 * back - 8 * on;
            arms = -14 + 16 * back - 26 * on;
            stride = 24 * on;
         }
         case GateB8Folk.Pruner.LOP -> {
            float back = hold(t, 0, 11, 15, 18), on = hold(t, 16, 21, 26, 40);
            low = 0.3F * back;
            bow = 10 + 22 * back - 12 * on;
            turn = -38 * back + 34 * on;
            pitch = 24 * back - 58 * on;
            open = 7 + 26 * back - 8 * on;
            arms = -14 + 10 * back - 40 * on;
            stride = 30 * on;
            side = 40 * back - 30 * on;
         }
         case FloorMob.REEL, GateB8Folk.Pruner.OPEN -> {
            bow = -14 + 3 * sin(age * 0.4F);
            head = -12;
            arms = -40;
            pitch = 50;
            open = 26;
         }
         default -> {
         }
      }
      p.turn("shears", pitch - bow * 0.6F, 0, side).turn("bladeA", 0, open * 0.5F, 0).turn("bladeB", 0, -open * 0.5F, 0);
      if (dying > 0) {
         p.turn("hat", 30 * dying, 0, 24 * dying);
      }
      body(p, stack, age, walk, step, 1.1F, bow, turn, head, arms, arms, -10, -10, low, stride, dying);
   }

   private static void waterer(DeepArt.Pose p, PoseStack stack, float age, int act, float t, float walk, float step, float dying) {
      float s = asleep(act, t, 4, 20), bow = 6 + 1.4F * sin(age * 0.05F) + 12 * s, head = 6 + 16 * s, turn = 0, arms = 0, tip = 2 * sin(step * 6.2832F) * walk, low = 0, stride = 0, drip = 0;
      if (act == FloorMob.REST && walk < 0.1F) {
         float k = Math.max(0, sin(age * 0.045F));
         tip = 26 * k;
         drip = k > 0.7F ? (k - 0.7F) * 3 : 0;
      }
      switch (act) {
         case GateB8Folk.Waterer.POUR -> {
            float back = hold(t, 0, 10, 13, 15), on = hold(t, 13, 16, 20, 36);
            arms = 24 * back - 78 * on;
            tip = -26 * back + 44 * on;
            bow = 6 - 14 * back + 20 * on;
            turn = -18 * back + 10 * on;
            stride = 20 * on;
         }
         case GateB8Folk.Waterer.SPRAY -> {
            float back = hold(t, 0, 10, 14, 17), on = hold(t, 15, 18, 26, 38);
            arms = -10 * back - 36 * on;
            tip = -18 * back + 40 * on;
            bow = 6 - 8 * back + 16 * on;
            low = 0.12F * back;
            drip = 1.5F * on;
         }
         case FloorMob.REEL, GateB8Folk.Waterer.OPEN -> {
            bow = -10 + 3 * sin(age * 0.4F);
            tip = 40 + 8 * sin(age * 0.3F);
            arms = 14;
            head = -10;
         }
         default -> {
         }
      }
      if (dying > 0) {
         tip = 90 * ramp(dying, 0.1F, 0.5F);
         drip = dying < 0.6F ? 1.4F : 0;
         p.mode("ember", dying > 0.6F ? 3 : 1);
      }
      p.turn("can", tip - bow + arms, 0, 0).move("can", 0, Math.max(0, -arms) * 0.007F, Math.max(0, -arms) * 0.002F);
      if (drip <= 0.02F) {
         p.hide("drip");
      } else {
         p.size("drip", 1, drip, 1);
      }
      body(p, stack, age, walk, step, 0.95F, bow, turn, head, arms, arms, -14, -14, low, stride, dying);
   }

   private static void bulb(DeepArt.Pose p, PoseStack stack, float age, int act, float t, float walk, float step, float dying) {
      float s = asleep(act, t, 2, 16), open = 3 + 3 * sin(age * 0.06F), low = 0.12F * s, roll = 0, core = 1, up = 0, legs = 0;
      open *= 1 - s;
      switch (act) {
         case GateB8Folk.Bulb.ROLL -> {
            float set = hold(t, 0, 10, 40, 48);
            open = -4 * set + 78 * ramp(t, 42, 48);
            legs = 100 * set;
            low = 0.16F * hold(t, 0, 10, 18, 22);
            roll = 26 * -hold(t, 4, 14, 18, 22) + 1080 * ramp(t, 22, 42);
         }
         case GateB8Folk.Bulb.SPIT -> {
            float out = hold(t, 2, 14, 34, 50), kick = hold(t, 18, 20, 21, 30);
            open = 60 * out + 14 * kick;
            core = 1 + 0.22F * hold(t, 10, 18, 19, 22) - 0.1F * kick;
            up = 0.08F * out - 0.1F * kick;
         }
         case FloorMob.REEL, GateB8Folk.Bulb.OPEN -> {
            open = 82 + 3 * sin(age * 0.3F);
            low = 0.1F;
            core = 0.92F + 0.06F * sin(age * 0.5F);
         }
         default -> {
         }
      }
      if (dying > 0) {
         // it opens too far, and is a flower for a moment
         open = 110 * ramp(dying, 0, 0.4F);
         core = 1 - 0.9F * ramp(dying, 0.3F, 0.8F);
         low = 0.24F * dying;
         p.mode("eye", 3);
         if (dying > 0.7F) {
            p.mode("core", 3);
         }
      }
      if (s > 0.6F) {
         p.mode("eye", 3);
      }
      stack.translate(0, up - low + 0.03F * walk * Math.abs(sin(step * 12.566F)), 0);
      p.turn("body", roll, 0, 2.5F * walk * sin(step * 6.2832F)).size("core", core, core, core);
      for (int i = 0; i < 6; i++) {
         float a = 6.2832F * i / 6 + 1.5708F, c = (float)Math.cos(a), q = (float)Math.sin(a);
         p.turn("q" + i, open * q, 0, -open * c);
         float b = 6.2832F * (i + 0.5F) / 6, lift = (12 * walk * Math.max(0, sin(step * 6.2832F + i * 2.1F)) + legs) * 0.9F;
         p.turn("f" + i, -lift * (float)Math.sin(b), 10 * walk * sin(step * 6.2832F + i * 2.1F), lift * (float)Math.cos(b));
      }
   }

   private static void gardener(DeepArt.Pose p, PoseStack stack, float age, int act, float t, float walk, float step, float dying) {
      float s = asleep(act, t, 6, 26), bow = 14 + 1.2F * sin(age * 0.05F) + 8 * s, turn = 0, head = -4 + 24 * s, armL = -4, armR = 0, foreR = 0, rake = 0, spin = 0, low = 0.04F + 0.18F * s, stride = 0;
      switch (act) {
         case GateB8Folk.Gardener.RAKE -> {
            float back = hold(t, 0, 14, 19, 22), on = hold(t, 19, 25, 31, 50), level = Math.max(back, on);
            turn = -66 * back + 66 * on;
            rake = 82 * level;
            armR = -34 * level;
            bow = 14 + 8 * level;
            armL = -30 * level;
            stride = 22 * on;
            low = 0.04F + 0.14F * level;
         }
         case GateB8Folk.Gardener.DIBBLE -> {
            float up = hold(t, 0, 7, 9, 12), on = hold(t, 9, 13, 44, 58);
            armR = -76 * up - 8 * on;
            rake = 50 * up + 8 * on;
            bow = 14 - 18 * up + 24 * on;
            low = 0.04F + 0.24F * on;
            head = -4 + 8 * on;
            armL = -24 * up + 12 * on;
         }
         case GateB8Folk.Gardener.HARROW -> {
            float set = hold(t, 0, 14, 42, 56);
            rake = 126 * set;
            armR = -30 * set;
            armL = -34 * set;
            bow = 14 + 28 * set;
            head = -4 - 20 * set;
            low = 0.04F + 0.16F * set;
            spin = 180 * ramp(t, 4, 14) * (1 - ramp(t, 44, 56));
         }
         case FloorMob.REEL, GateB8Folk.Gardener.OPEN -> {
            bow = -8 + 4 * sin(age * 0.3F);
            head = -14;
            armL = -46;
            low = 0.2F;
            rake = 20;
         }
         default -> {
         }
      }
      p.turn("rake", rake - bow - armR - foreR + (dying > 0 ? bow + 74 * ramp(dying, 0.3F, 0.8F) : 0), spin, 0);
      p.turn("frame", 1.5F * sin(step * 12.566F) * walk, 0, 2 * sin(step * 6.2832F) * walk).turn("shoot", 8 * sin(age * 0.05F), 0, 6 * sin(age * 0.041F));
      if (dying > 0) {
         p.turn("hat", 26 * dying, 0, 18 * dying);
      }
      body(p, stack, age, walk, step, 1.6F, bow, turn, head, armL, armR, 0, foreR, low, stride, dying);
   }

   private static void bee(FloorMob mob, DeepArt.Pose p, PoseStack stack, float age, int act, float t, float walk, float step, float dying) {
      float s = asleep(act, t, 14, 44), pitch = 2 * sin(age * 0.05F), turn = 0, head = 3 * sin(age * 0.06F), curl = 0, beat = 0.16F, fold = 34, up = 0, armL = 0, armR = 0, claw = 0, jaw = 6 + 4 * sin(age * 0.2F), grip = 0;
      pitch += 26 * s;
      head += 20 * s;
      up -= 0.5F * s;
      fold += 30 * s;
      switch (act) {
         case GateB8Bee.STING -> {
            float back = hold(t, 0, 12, 16, 20), on = hold(t, 17, 21, 28, 46);
            pitch = 14 * back - 34 * on;
            curl = 10 * back - 30 * on;
            up = -0.2F * back + 0.7F * on;
            head = 16 * back + 26 * on;
            beat = 1;
            fold = 8;
            armL = armR = -20 * on;
         }
         case GateB8Bee.SWIPE -> {
            float a0 = hold(t, 0, 12, 15, 18), a1 = hold(t, 15, 19, 21, 27), b0 = hold(t, 19, 25, 27, 30), b1 = hold(t, 27, 31, 34, 50);
            turn = -26 * a0 + 28 * a1 + 14 * b0 - 28 * b1;
            armR = -70 * a0 + 34 * a1;
            armL = -70 * b0 + 34 * b1;
            pitch = -8 * a0 + 14 * a1 - 4 * b0 + 16 * b1;
            claw = 30 * Math.max(a0, b0);
         }
         case GateB8Bee.DROP -> {
            float rise = ramp(t, 4, 20) * (1 - ramp(t, 29, 34)), hit = hold(t, 33, 35, 58, 74);
            up = 7 * rise - 1.1F * hit;
            pitch = -14 * rise + 12 * hit;
            curl = -14 * rise + 10 * hit;
            beat = t < 34 ? 1 : 0.1F;
            fold = t < 34 ? 0 : 30 * hit;
            grip = 30 * rise + 16 * hit;
            head = 10 * rise + 10 * hit;
         }
         case GateB8Bee.FAN -> {
            float set = hold(t, 0, 16, 52, 66);
            pitch = -10 * set;
            beat = 0.3F + 0.7F * set;
            fold = 34 - 46 * set;
            head = 14 * set;
            grip = 8 * set;
            up = -0.3F * set;
            jaw = 26 * set;
         }
         case GateB8Bee.POLLEN -> {
            float shake = hold(t, 0, 8, 20, 32);
            pitch = -12 * shake + 3 * shake * sin(t * 2.4F);
            turn = 5 * shake * sin(t * 1.9F);
            beat = 0.3F + 0.7F * shake;
            fold = 34 - 26 * shake;
            curl = -10 * shake;
         }
         case GateB8Bee.CHARGE -> {
            float set = hold(t, 0, 18, 24, 28), on = hold(t, 24, 29, 44, 60);
            pitch = -8 * set + 42 * on;
            curl = 16 * on;
            head = 12 * set - 26 * on;
            up = -0.3F * set + 0.5F * on;
            beat = 1;
            fold = 20 * set - 6 * on;
            armL = armR = -26 * on;
            grip = 34 * on;
            jaw = 34 * on;
         }
         case FloorMob.REEL, GateB8Bee.OPEN -> {
            float k = act == FloorMob.REEL ? 1 : ramp(t, 0, 6);
            pitch = 22 * k + 3 * sin(age * 0.3F);
            head = 26 * k;
            up = -1.0F * k;
            fold = 56 * k;
            grip = 14 * k;
            beat = 0.05F;
            jaw = 26;
         }
         case GateLord.TURN -> {
            float down = hold(t, 0, 12, 18, 24), top = hold(t, 20, 30, 46, 58);
            pitch = 20 * down - 18 * top;
            up = -0.8F * down + 1.6F * top;
            head = 20 * down - 10 * top;
            curl = -12 * top;
            beat = top;
            fold = 34 - 34 * top + 20 * down;
            armL = armR = -46 * top;
            jaw = 40 * top;
         }
         default -> {
         }
      }
      if (dying > 0) {
         // it lies down on its flower, folds its legs, and its lights go out from behind
         float a = ramp(dying, 0, 0.4F), b = ramp(dying, 0.35F, 0.8F);
         up = -1.2F * a - 0.9F * b;
         pitch = 18 * a + 30 * b;
         head = 20 * a + 16 * b;
         curl = 14 * b;
         fold = 34 + 40 * b;
         grip = 26 * a + 34 * b;
         beat = 0.6F * (1 - a);
         jaw = 6;
         if (dying > 0.7F) {
            p.mode("eyeL", 3).mode("eyeR", 3);
         }
      }
      float flap = beat < 0.12F ? 0 : sin(age * (1.2F + 1.6F * beat)) * 26 * beat;
      stack.translate(0, up + 0.06F * sin(age * 0.06F) + 0.06F * walk * Math.abs(sin(step * 6.2832F)), 0);
      p.turn("thorax", pitch, turn, 2 * walk * sin(step * 6.2832F)).turn("head", head - pitch * 0.5F, -turn * 0.6F + 3 * sin(age * 0.04F), 0);
      for (int i = 0; i < 4; i++) {
         p.turn("abd" + i, curl - pitch * 0.12F + (1.5F + 0.6F * i) * sin(age * 0.07F - i * 0.7F), 0, 2 * walk * sin(step * 6.2832F - i));
      }
      p.turn("sting", curl * 0.8F, 0, 0);
      for (int d = -1; d <= 1; d += 2) {
         String n = d < 0 ? "R" : "L";
         float arm = d < 0 ? armR : armL;
         p.turn("wing" + n + "F", 0, d * (fold + flap * 0.25F), d * (flap + (fold > 40 ? -16 : 4))).turn("wing" + n + "B", 0, d * (fold * 0.8F - flap * 0.2F), d * (-flap * 0.8F + (fold > 40 ? -12 : 0)));
         p.turn("feeler" + n, 8 * sin(age * 0.09F + d), 6 * sin(age * 0.07F + d * 2), 0).turn("jaw" + n, 0, d * jaw * 0.6F, d * jaw * 0.4F);
         p.turn("g" + n + "0", arm - pitch * 0.5F + 3 * sin(age * 0.08F + d), 0, d * claw).turn("h" + n + "0", -arm * 0.4F, 0, -d * claw * 0.6F);
         for (int i = 1; i < 3; i++) {
            float swing = 15 * walk * sin(step * 6.2832F + (d > 0 ? 0 : 3.14F) + (i == 1 ? 0 : 3.14F));
            // feet stay about where they are while the body goes up and down over them
            p.turn("g" + n + i, swing - pitch, 0, d * (grip * -0.4F - up * 9)).turn("h" + n + i, 0, 0, d * (-grip * 1.2F + up * 9));
         }
      }
      if (dying <= 0 && mob.form() > 1) {
         int m = (int)(age / 2) % 9 == 0 ? 1 : 0;
         p.mode("eyeL", m).mode("eyeR", m);
      }
   }

   // ---------------------------------------------------------------- things

   @Override
   void pose(FloorProp prop, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int state, float since) {
      switch (shape) {
         case "leaf0", "leaf1" -> {
            if (state == 0) {
               float w = 0.5F * sin(age * 0.021F + (float)(prop.getX() + prop.getZ()) * 0.3F);
               p.turn("leaf", w, 0, 0);
               return;
            }
            // it leans out, slowly and then not, and goes to pieces on the hill
            float k = Math.clamp(since / GateB8.LEANS, 0.0F, 1.0F), after = since - GateB8.LEANS;
            p.turn("leaf", 74 * k * k * k, 0, 0).move("leaf", 0, -6 * k * k * k, 1.5F * k * k);
            if (after > 0) {
               for (int i = 0; i < 7; i++) {
                  float f = after / 20;
                  p.move("p" + i, (i % 3 - 1) * 4 * f, (3 - i % 2) * f - 7 * f * f, (1 + i * 0.6F) * 2 * f).turn("p" + i, after * (3 + i), after * (i % 2 == 0 ? 4 : -5), after * 2);
                  float left = 1 - ramp(after, 4 + i * 2, 26 + i * 2);
                  p.size("p" + i, left, left, left);
                  if (left < 0.03F) {
                     p.hide("p" + i);
                  }
               }
               float foot = 1 - ramp(after, 20, 60);
               p.size("foot", 1, foot, 1);
               if (foot < 0.03F) {
                  p.hide("foot");
               }
            }
         }
         case "petal" -> petal(p, age, state, since);
         case "bud" -> {
            float open = state == 0 ? 0 : state == 1 ? ramp(since, 0, 34) : 1, gone = state == 2 ? ramp(since, 0, 40) : 0;
            for (int i = 0; i < 5; i++) {
               float k = Math.clamp(open * 1.5F - Math.abs(i - 2) * 0.12F, 0.0F, 1.0F);
               // to both sides, and the middle one down into the floor
               p.turn("b" + i, 0, 0, (i - 2) * -40 * k + sin(age * 0.04F + i) * (1 - k)).move("b" + i, (i - 2) * 0.9F * k, i == 2 ? -10.5F * k : -1.5F * k - 12 * gone, 0);
            }
         }
         case "core" -> {
            float draw = state == GateB8Bloom.DRAWS ? ramp(since, 0, GateB8Bloom.DRAW) : state == GateB8Bloom.FLARES ? 1 - ramp(since, 18, 30) : 0, blow = state == GateB8Bloom.FLARES ? hold(since, 0, 3, 18, 28) : 0, out = state == GateB8Bloom.OUT ? ramp(since, 0, 40) : 0;
            float beat = 1 + 0.04F * sin(age * 0.08F) + 0.12F * draw * sin(since * (0.2F + 0.01F * since));
            p.size("glow", beat + 0.3F * draw + 0.5F * blow, 1 + 5 * blow, beat + 0.3F * draw + 0.5F * blow);
            for (int i = 0; i < 9; i++) {
               p.size("s" + i, 1, (1 + 0.5F * draw + 0.7F * blow) * (1 - 0.7F * out), 1).turn("s" + i, 5 * sin(age * 0.05F + i) + 9 * blow * sin(since * 1.7F + i), 0, 5 * sin(age * 0.06F + i * 2));
               if (out > 0.5F) {
                  p.mode("s" + i, 3);
               }
            }
            if (out > 0.4F) {
               p.mode("glow", 3);
            } else if (draw > 0.5F || blow > 0) {
               p.mode("glow", 1);
            }
         }
         case "flower" -> {
            float white = state == 1 ? ramp(since, 0, 24) : 0;
            p.turn("stalk", 3 * sin(age * 0.04F + (float)prop.getX()), 0, 3 * sin(age * 0.033F + (float)prop.getZ()));
            for (int i = 0; i < 7; i++) {
               float a = 6.2832F * i / 7, w = 6 * sin(age * 0.03F + i) + 90 * white;
               p.turn("q" + i, w * (float)Math.sin(a), 0, -w * (float)Math.cos(a)).size("q" + i, 1 - white, 1 - white, 1 - white);
               if (white > 0.97F) {
                  p.hide("q" + i);
               }
            }
            if (white < 0.03F) {
               p.hide("white");
            } else {
               p.size("white", white, white, white).hide("head");
            }
         }
         case "daisy" -> {
            float nod = state == 1 ? hold(since, 14, 22, 26, 60) : 0;
            p.turn("dome", 0, 0, state == 1 ? 62 * ramp(since, 0, 14) : 0).turn("daisy", 3 * sin(age * 0.05F) + 9 * nod, 0, 3 * sin(age * 0.04F)).turn("face", 26 * nod, 10 * sin(age * 0.03F), 0);
         }
         case "tree" -> {
            for (int i = 0; i < 20; i++) {
               if (i < state) {
                  p.turn("l" + i, 4 * sin(age * 0.06F + i), 0, 4 * sin(age * 0.05F + i * 1.7F));
               } else {
                  p.hide("l" + i);
               }
            }
         }
         default -> {
         }
      }
   }

   private static void petal(DeepArt.Pose p, float age, int state, float since) {
      float split = 0, up = 1;
      boolean shards = false;
      switch (state) {
         case GateB8Bloom.CRACKED -> split = 0.7F + 0.3F * sin(age * 0.12F) + 2.5F * hold(since, 0, 1, 2, 12) * sin(since * 1.8F);
         case GateB8Bloom.SHATTERED -> {
            shards = true;
            up = 0;
         }
         case GateB8Bloom.GROWS -> up = ramp(since, 0, GateB8Bloom.GROW);
         default -> {
         }
      }
      if (up <= 0.01F) {
         p.hide("body").hide("half0").hide("half1").hide("vein").hide("cracks");
      } else {
         p.size("body", 0.5F + 0.5F * up, up, 0.5F + 0.5F * up).turn("half0", 0, 0, 2.4F * split).turn("half1", 0, 0, -2.4F * split).move("half0", -0.05F * split, 0, 0).move("half1", 0.05F * split, 0, 0);
         if (state == GateB8Bloom.CRACKED) {
            p.mode("cracks", (int)(age / 6) % 4 == 0 ? 1 : 0);
         } else {
            p.hide("cracks");
         }
      }
      for (int i = 0; i < 8; i++) {
         float f = since / 20;
         if (!shards || since > 34) {
            p.hide("d" + i);
            continue;
         }
         float a = i * 2.4F, left = 1 - ramp(since, 16, 34);
         p.move("d" + i, (float)Math.cos(a) * 4.6F * f, (3 + i % 3 * 1.4F) * f - 5.6F * f * f, (float)Math.sin(a) * 4.6F * f).turn("d" + i, since * (11 + i * 2), since * 9, since * (i % 2 == 0 ? 13 : -12)).size("d" + i, 1.5F * left, 1.5F * left, 1.5F * left);
      }
   }

   // ---------------------------------------------------------------- its air

   private static boolean red() {
      GateRoll.Roll roll = roll();
      return roll != null && roll.red();
   }

   private static float day() {
      return mood() == GateB8.MORNING ? ramp(moodSince(), 10, 160) : 0;
   }

   private static float awake() {
      return mood() == GateB8.AWAKE ? ramp(moodSince(), 0, 60) : mood() == GateB8.MORNING ? 1 - day() : 0;
   }

   private static int blend(int a, int b, float k) {
      int out = 0;
      for (int s = 0; s <= 24; s += 8) {
         out |= Math.round((a >>> s & 255) + ((b >>> s & 255) - (a >>> s & 255)) * k) << s;
      }
      return out;
   }

   @Override
   void sky(GateSky sky) {
      boolean red = red();
      float day = day(), hot = awake();
      sky.dome(blend(0x1A1012, 0x9CB48C, day), blend(red ? 0x5A1410 : blend(0x3A1E1C, 0x5A2618, hot), 0xD8E4C8, day), blend(red ? 0x8A2414 : blend(0x7A3A26, 0xA84C24, hot), 0xF4ECD0, day), blend(red ? 0x3A1018 : 0x3C2A3C, 0xA4D0EC, day), blend(0x120E1C, 0x4E94D4, day));
      if (day < 0.6F) {
         sky.stars(Math.round(320 * (1 - day)), blend(0x90FFD8C0, 0x00FFFFFF, Math.min(1, day * 1.8F)), 0.3);
         // a moon the ash has turned to copper
         sky.disc(152, 27, 4.4, blend(0xFFE8A070, 0x00FFE0C0, Math.min(1, day * 1.8F)), 14, blend(0x70E07840, 0x00FFE0C0, Math.min(1, day * 1.8F)));
      }
      if (day > 0.1F) {
         sky.disc(108, 4 + 16 * day, 4.6, 0xFFFFF8DC, 20, blend(0x00FFE8A8, 0x90FFF0B8, day));
      }
      sky.bank(22, 62, 2.6, blend(red ? 0xC0401018 : 0xB82A1E26, 0x00FFFFFF, day), 0.35, 5);
      sky.bank(6, 30, 3.4, blend(red ? 0xA0602018 : 0x9A4A2C2C, 0x50FFFFFF, day), -0.25, 9);
      sky.bank(-55, -8, 3, blend(red ? 0xF0401412 : 0xF02C1C20, 0xD0E8F0E4, day), 0.15, 12);
   }

   @Override
   int fog() {
      return blend(red() ? 0x4A1814 : blend(0x3E2628, 0x5A2C20, awake()), 0xD4E4DC, day()) & 0xFFFFFF;
   }

   @Override
   float fogNear() {
      return 60 + 40 * day();
   }

   @Override
   float fogFar() {
      return 230 + 90 * day();
   }

   @Override
   void light(float lit, float sky, Vector3f colours) {
      GateRoll.Roll roll = roll();
      float dim = roll != null && roll.twist() == GateRoll.Twist.DARKNESS && mood() != GateB8.MORNING ? 0.68F : 1, day = day(), hot = awake();
      float r = 0.50F + 0.06F * hot + 0.80F * lit, g = 0.41F + 0.54F * lit, b = 0.50F - 0.05F * hot + 0.22F * lit;
      colours.set((r + (1.04F - r) * day) * dim, (g + (1.03F - g) * day) * dim, (b + (0.95F - b) * day) * dim);
   }
}
