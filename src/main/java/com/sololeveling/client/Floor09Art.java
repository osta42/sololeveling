package com.sololeveling.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.sololeveling.Floor09Mobs;
import com.sololeveling.FloorMob;
import com.sololeveling.FloorProp;
import net.minecraft.client.Minecraft;
import org.joml.Vector3f;

/** How the Root Chapel moves (docs/floors/09-root-chapel.md): a tree that breathes in, and what kneels to it. */
final class Floor09Art extends FloorArt {
   private static final int BARS = 8;
   /** The height of the nave's floor in the world, known once its fittings have been drawn. */
   private static double nave = Double.NaN;

   private static final float U = 1 / 16.0F;

   private static float mix(float a, float b, float t) {
      return a + (b - a) * t;
   }

   // ---------------------------------------------------------------- creatures

   @Override
   void pose(FloorMob mob, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int act, float t, float walk, float step, float dying) {
      float own = mob.getId() * 1.7F;
      if (act == Floor09Mobs.Root.SINK) {
         p.move("root", 0, -mob.getBbHeight() * 1.15F * ramp(t, 4, 24), 0);
      } else if (act == Floor09Mobs.Root.RISE) {
         p.move("root", 0, -mob.getBbHeight() * 1.15F * (1 - ramp(t, 2, 22)), 0);
      }
      switch (shape) {
         case "kneeler" -> kneeler(p, age + own, act, t, walk, step, dying);
         case "censer" -> censer(mob.flag(Floor09Mobs.Censer.WALKS), p, age + own, act, t, walk, step, dying);
         case "verger" -> verger(p, stack, age + own, act, t, walk, step, dying);
         default -> {
            int arms = 0;
            for (int i = 0; i < 6; i++) {
               arms |= mob.flag(i) ? 1 << i : 0;
            }
            graft(mob.form(), arms, p, stack, age, act, t, walk, step, dying);
         }
      }
   }

   private static void kneeler(DeepArt.Pose p, float age, int act, float t, float walk, float step, float dying) {
      float slide = sin(step * 1.6F) * walk, breath = sin(age * .07F);
      float hipsX = 0, torso = 8 + 2 * breath + 12 * walk, hood = 6 - 2 * breath, arms = 2 * breath, up = 0, side = 5 * slide, twist = 6 * slide;
      switch (act) {
         case FloorMob.SLEEP, FloorMob.WAKE -> {
            // the end of a pew: curled in on itself, until it unrolls
            float k = act == FloorMob.SLEEP ? 1 : 1 - ramp(t, 4, 30), jerk = act == FloorMob.WAKE ? sin(t * 2.3F) * 3 * hold(t, 0, 6, 24, 32) : 0;
            torso = mix(torso, 74, k) + jerk;
            hood = mix(hood, 52, k);
            arms = mix(arms, 38, k);
            up = -4.5F * k;
            twist = mix(0, 14, k) + jerk;
            if (k > .9F) {
               p.mode("hood", 2).mode("torso", 2).mode("arms", 2);
            }
         }
         case Floor09Mobs.Kneeler.HANDS -> {
            float wind = ramp(t, 0, 11), hit = ramp(t, 14, 17), back = ramp(t, 20, 28);
            up = 7 * wind * (1 - hit);
            torso = mix(mix(torso, -16, wind), 38, hit) * (1 - back) + torso * back;
            hood = mix(hood, -12, wind) * (1 - hit) + 14 * hit * (1 - back);
            arms = mix(mix(arms, -76, wind), 22, hit) * (1 - back) + arms * back;
         }
         case Floor09Mobs.Kneeler.BOW -> {
            float down = ramp(t, 2, 18), rise = ramp(t, 48, 58), k = down * (1 - rise);
            torso = mix(torso, 96, k);
            hood = mix(hood, 26, k);
            arms = mix(arms, -78, k);
            up = -5 * k + (t > 20 && t < 48 ? .35F * sin(t * 1.4F) : 0);
         }
         case Floor09Mobs.Kneeler.LIFT -> {
            // down over its own hands, then up with all of its length behind them
            float wind = ramp(t, 0, 10), hit = ramp(t, 12, 16), back = ramp(t, 23, 34), k = 1 - back;
            up = (-3.6F * wind * (1 - hit) + 8 * hit) * k;
            torso = mix(mix(mix(torso, 60, wind), -24, hit), torso, back);
            hood = mix(mix(mix(hood, 24, wind), -26, hit), hood, back);
            arms = mix(mix(mix(arms, 36, wind), -118, hit), arms, back);
            twist = (18 * wind - 30 * hit) * k + twist * back;
            side = side * back + (t < 12 ? 1.4F * sin(t * 2.1F) * wind : 0);
         }
         case Floor09Mobs.Kneeler.SLIDE -> {
            // rocks back on its heels, then lies into it with its hands before it like a prow
            float wind = ramp(t, 0, 11), go = ramp(t, 13, 17), back = ramp(t, 24, 32), k = 1 - back;
            up = (1.6F * wind * (1 - go) - 3 * go) * k;
            torso = mix(mix(mix(torso, -26, wind), 58, go), torso, back);
            hood = mix(mix(mix(hood, 16, wind), -42, go), hood, back);
            arms = mix(mix(mix(arms, 40, wind), -58, go), arms, back) + (t > 16 && t < 25 ? 2 * sin(t * 2.6F) : 0);
            side = side * back + 3 * sin(t * 1.7F) * go * k;
            twist *= back;
         }
         case FloorMob.REEL -> {
            float k = hold(t, 0, 4, 30, 44);
            torso -= 30 * k;
            hood += 34 * k + 6 * sin(age * .3F);
            arms += 34 * k;
            side += 8 * sin(age * .25F);
         }
         case Floor09Mobs.Root.DRINK -> {
            float k = ramp(t, 0, 14);
            torso = mix(torso, 62, k) + 3 * sin(age * .3F);
            hood = mix(hood, 30, k) + 5 * sin(age * .3F + 1);
            arms = mix(arms, 26, k);
         }
         default -> {
         }
      }
      if (dying > 0) {
         // it unwinds from the hood down, and lies there as roots
         float a = ramp(dying, 0, .45F), b = ramp(dying, .2F, .75F), c = ramp(dying, .7F, 1);
         hood += 70 * a;
         torso = mix(torso, 100, b);
         arms += 60 * a;
         p.size("hood", 1 - .3F * a, 1 - .5F * a, 1).size("torso", 1 + .25F * b, 1 - .35F * b, 1 - .45F * b).size("hips", 1 + .2F * b, 1 - .55F * b, 1 + .1F * b);
         up -= 6 * b + 3 * c;
         p.mode("torso", 2).mode("hood", 2).mode("arms", 2);
      }
      p.move("hips", 0, up * U, 0).turn("hips", hipsX, twist, side * .5F).turn("torso", torso, 0, side).turn("hood", hood, -twist * .6F, 0).turn("arms", arms, 0, 0);
   }

   private static void censer(boolean fingers, DeepArt.Pose p, float age, int act, float t, float walk, float step, float dying) {
      float x = 6 * walk + 3 * sin(age * .06F), z = 4 * sin(age * .045F), up = fingers ? 0 : 6 + 1.4F * sin(age * .08F), back = 0, curl = fingers ? 0 : 1, shake = 0, spin = 0;
      if (fingers || dying > .1F) {
         p.hide("cord");
      }
      if (dying < .4F) {
         p.hide("husk");
      }
      switch (act) {
         case FloorMob.SLEEP -> {
            up = -4;
            curl = .4F;
            x = z = 0;
            p.hide("cord").mode("gall", 1);
         }
         case FloorMob.WAKE -> {
            up = mix(-4, up, ramp(t, 8, 28));
            shake = 5 * hold(t, 0, 6, 16, 26);
            curl = mix(.4F, curl, ramp(t, 8, 28));
            p.size("cord", 1, ramp(t, 4, 24), 1);
         }
         case Floor09Mobs.Censer.SWING -> {
            float draw = ramp(t, 0, 15), go = ramp(t, 18, 21), far = ramp(t, 29, 36), home = ramp(t, 43, 47), end = ramp(t, 53, 60);
            // back and up, then through: the cord always points at where it hangs from
            back = -20 * draw * (1 - go) + 10 * far * (1 - home);
            up += 13 * draw * (1 - go) + 9 * far * (1 - home);
            x = 36 * draw * (1 - go) - 26 * go * (1 - far) - 30 * far * (1 - home) + 24 * home * (1 - end);
            curl = mix(curl, 0, go * (1 - end));
         }
         case Floor09Mobs.Censer.WHEEL -> {
            // drawn up and out, then round: it always leans in to where its cord hangs
            float draw = ramp(t, 0, 18), go = ramp(t, 20, 25), end = ramp(t, 49, 61), k = 1 - end;
            up += (12 * draw * (1 - go) + 4 * go) * k;
            back = -14 * draw * (1 - go);
            x = mix(x, 24 * draw + 18 * go, k);
            z = z * end + 12 * go * k;
            shake = 3 * hold(t, 4, 12, 18, 22);
            spin = 300 * ramp(t, 19, 60);
            curl = mix(curl, -.25F, go * k);
         }
         case Floor09Mobs.Censer.SMOKE -> {
            shake = 9 * hold(t, 0, 5, 15, 18);
            float puff = hold(t, 14, 17, 18, 28);
            p.size("gall", 1 + .12F * puff, 1 - .1F * puff, 1 + .12F * puff);
         }
         case FloorMob.REEL -> {
            spin = 260 * ramp(t, 0, 40);
            up -= 5 * hold(t, 0, 6, 40, 56);
            x += 16 * sin(age * .22F);
            z += 12 * sin(age * .17F);
            curl = 1.4F;
         }
         case Floor09Mobs.Root.DRINK -> {
            up = mix(up, -5, ramp(t, 0, 14)) + sin(age * .3F);
            curl = -.3F;
         }
         default -> {
         }
      }
      if (dying > 0) {
         float fall = ramp(dying, 0, .3F), roll = ramp(dying, .3F, .45F);
         p.move("cord", 0, dying * 60, 0);
         up = mix(up, -9, fall * fall) + 3 * hold(dying, .28F, .33F, .34F, .42F);
         z += 70 * roll;
         if (dying >= .4F) {
            p.hide("gall").hide("all");
            float open = ramp(dying, .4F, .5F);
            p.size("husk", mix(.75F, 1, open), mix(1.3F, 1, open), mix(.85F, 1, open));
         }
      }
      p.move("all", sin(age * 2.6F) * shake * .1F * U, up * U, back * U).turn("all", x, 0, z);
      p.turn("gall", 0, spin + sin(age * 1.9F) * shake, sin(age * 2.9F) * shake);
      p.turn("cord", -x * .35F, 0, -z * .35F);
      for (int i = 0; i < 5; i++) {
         double a = Math.PI * 2 * i / 5 + .5;
         float c = (float)Math.cos(a), q = (float)Math.sin(a), lift = fingers ? 16 * walk * Math.max(0, sin(step * 2.4F + i * 2.5F)) : 5 * sin(age * .09F + i);
         float in = 26 * curl;
         p.turn("f" + i, -q * in + q * lift, 0, c * in - c * lift).turn("g" + i, -q * in * 1.3F, 0, c * in * 1.3F);
      }
   }

   private static void verger(DeepArt.Pose p, PoseStack stack, float age, int act, float t, float walk, float step, float dying) {
      float breath = sin(age * .05F), gait = sin(step * 1.3F) * walk;
      float bodyY = 0, bodyX = 3 * walk, bodyZ = 2.4F * gait, head = 3 + 2 * breath, armX = -4 * walk * Math.max(0, gait), fore = 0, armZ = 0, left = 6 * gait, rodY = 3 * Math.max(0, gait) * walk, up = Math.abs(gait) * .8F, chest = breath, armY = 0;
      float grip = 0, along = 0;
      boolean holds = false;
      switch (act) {
         case FloorMob.SLEEP, FloorMob.WAKE -> {
            float k = act == FloorMob.SLEEP ? 1 : 1 - ramp(t, 6, 34);
            chest += 26 * k;
            head += 40 * k;
            up -= 7 * k;
            left += -18 * k;
            if (k > .75F) {
               p.mode("head", 2).mode("body", 2);
               for (int i = 0; i < 3; i++) {
                  p.hide("flame" + i);
               }
            }
         }
         case Floor09Mobs.Verger.ROD -> {
            float wind = ramp(t, 0, 16), cut = ramp(t, 21, 27), end = ramp(t, 31, 40), k = 1 - end;
            bodyY = (-72 * wind + 150 * cut) * k;
            fore = 74 * wind * k;
            armX -= 18 * wind * k;
            armZ = 16 * wind * k;
            bodyX += 8 * cut * k;
            head -= 6 * wind * k;
            left += 40 * wind * k;
         }
         case Floor09Mobs.Verger.THRUST -> {
            float wind = ramp(t, 0, 13), go = ramp(t, 18, 21), end = ramp(t, 27, 36), k = 1 - end;
            fore = 84 * wind * k;
            armX = (32 * wind - 78 * go) * k;
            fore += 24 * go * k;
            bodyY = (-24 * wind + 40 * go) * k;
            bodyX += 14 * go * k;
            up -= 2 * wind * k;
         }
         case Floor09Mobs.Verger.RAIL -> {
            float lift = ramp(t, 0, 8) * (1 - ramp(t, 9, 11)), held = hold(t, 9, 11, 25, 32);
            rodY = 13 * lift;
            armX -= 26 * lift;
            chest += 10 * held;
            head += 12 * held;
            left -= 60 * hold(t, 4, 12, 25, 32);
            up -= 1.6F * held - .2F * sin(t * 1.7F) * held;
         }
         case Floor09Mobs.Verger.PACE -> {
            // round behind its rail with long steps, its free hand over the roots, the rod knocking as it goes
            float k = ramp(t, 0, 8), knock = Math.max(0, sin((t - 4) * (float)Math.PI * 2 / 13 + 1.6F));
            left -= 58 * k + 6 * sin(age * .35F) * k;
            armZ += 9 * k;
            rodY += 6 * knock * k;
            armX -= 10 * knock * k;
            bodyX += 7 * k;
            head += 9 * k;
            bodyZ += 3.4F * sin(t * (float)Math.PI / 13) * k;
         }
         case Floor09Mobs.Verger.PEW -> {
            // down to the boards, out with it, over its head, and away
            float reach = ramp(t, 0, 8), pull = ramp(t, 8, 15), lift = ramp(t, 14, 21), cast = ramp(t, 23, 28), end = ramp(t, 35, 46), k = 1 - end;
            left = mix(mix(mix(mix(left, -64, reach), -176, lift), -58, cast), left, end);
            chest += (34 * reach * (1 - lift) - 14 * lift * (1 - cast) + 30 * cast) * k;
            head += (12 * reach * (1 - lift) - 16 * lift * (1 - cast)) * k;
            bodyX += (8 * reach * (1 - lift) - 8 * lift * (1 - cast) + 14 * cast) * k;
            bodyY += (22 * lift * (1 - cast) - 34 * cast) * k;
            up += (-3 * reach * (1 - lift) + 1.5F * lift * (1 - cast)) * k;
            chest += t > 8 && t < 14 ? 2.4F * sin(t * 2.7F) : 0;
            armX -= 12 * lift * k;
            holds = t > 7 && t < 27;
            // out of the floor, then turned end on, so that it clears its head
            grip = -26 * (1 - pull);
            along = 90 * lift;
         }
         case FloorMob.REEL -> {
            float k = hold(t, 0, 5, 36, 50);
            bodyX -= 13 * k;
            head -= 24 * k;
            left -= 50 * k;
            armX += 14 * k;
            fore += 26 * k;
            bodyZ += 6 * sin(age * .2F) * k;
         }
         case Floor09Mobs.Root.DRINK -> {
            float k = ramp(t, 0, 16);
            up -= 6 * k;
            chest += 22 * k + 2 * sin(age * .24F);
            head += 24 * k + 3 * sin(age * .24F + 1);
            left -= 30 * k;
         }
         default -> {
         }
      }
      for (int i = 0; i < 3; i++) {
         float f = 1 + .22F * sin(age * .55F + i * 2) + .1F * sin(age * 1.3F + i), stream = act == Floor09Mobs.Verger.ROD ? hold(t, 2, 14, 27, 36) : act == Floor09Mobs.Verger.THRUST ? hold(t, 2, 10, 24, 32) : 0;
         p.size("flame" + i, 1, f, 1).turn("flame" + i, -fore * .85F, 0, 40 * stream * (t > 20 ? -1 : 1));
      }
      if (dying > 0) {
         // the plates open one after another; there is nothing in it; the rod stands for a breath
         for (int k = 0; k < 8; k++) {
            double a = Math.PI * 2 * (k + .5) / 8;
            float open = ramp(dying, .04F + k * .055F, .16F + k * .055F), th = 78 * open * open;
            p.turn("s" + k, (float)Math.sin(a) * th, 0, (float)-Math.cos(a) * th);
         }
         float sink = ramp(dying, .4F, .68F);
         p.size("core", 1 - .4F * sink, 1 - .93F * sink, 1 - .4F * sink).size("chest", 1 - .3F * sink, 1 - .55F * sink, 1 - .3F * sink).move("chest", 0, -30 * U * sink, 0).turn("head", 50 * sink, 0, 24 * sink).move("head", 0, -4 * U * sink, 0);
         p.size("train", 1, 1 - .5F * sink, 1).turn("armL", 0, 0, -40 * sink).mode("body", 2).mode("head", 2);
         // the arm goes, what it held stays upright, then falls
         p.move("armR", 0, 30 * U * sink * .5F, 0);
         p.turn("foreR", 0, 0, -88 * ramp(dying, .74F, .9F) * ramp(dying, .74F, .9F));
         p.move("rod", 0, -15 * U * sink * ramp(dying, .4F, .9F), 0);
      }
      p.turn("body", bodyX, bodyY, bodyZ).move("body", 0, up * U, 0).turn("chest", chest, armY, 0).turn("head", head, -bodyY * .4F, 0);
      p.turn("armR", armX - chest, 0, armZ).turn("foreR", fore - bodyX, 0, -bodyZ).move("rod", 0, rodY * U, 0).turn("armL", left, 0, -5 - 2 * breath);
      p.turn("train", -bodyX * .6F, -5 * gait, 0);
      if (holds) {
         p.move("grip", 0, grip * U, 0).turn("grip", -(left + chest + bodyX), 0, 0).turn("pew", 0, along, 0);
      } else {
         p.hide("grip").hide("pew");
      }
   }

   /** {@code arms}: a bit for each arm that is off, and three more for the one coming off now. */
   private static void graft(int form, int arms, DeepArt.Pose p, PoseStack stack, float age, int act, float t, float walk, float step, float dying) {
      if (form == 2 && dying > 0) {
         // the thing on the table is there now
         p.hide("root").hide("body").hide("legL").hide("legR");
         return;
      }
      float breath = sin(age * .06F), gait = sin(step * 1.2F) * walk;
      float body = 3 * walk + breath, bodyY = 6 * gait, bodyZ = 4.5F * gait, up = Math.abs(gait) * 1.4F, head = 4 + 2 * breath, headZ = 4 * sin(age * .031F);
      float pale = 8 + 3 * breath + 16 * gait, pale2 = -10, pale3 = -6 + 3 * breath, paleZ = -4, stretch = 1, black = -14 * gait, black2 = -8, red = 6 * gait, red2 = 4 * breath, redY = 0;
      float legs = 26 * gait;
      switch (act) {
         case FloorMob.SLEEP -> {
            head = 34;
            pale = 10;
            black = 4;
            body = 3 + .6F * breath;
            p.mode("head", 2).mode("body", 2);
         }
         case FloorMob.WAKE -> {
            float k = ramp(t, 6, 40), strain = 5 * sin(t * 1.9F) * hold(t, 2, 10, 26, 36);
            head = mix(34, head, k) + strain;
            body += 12 * hold(t, 6, 20, 26, 40);
            bodyY += strain;
            pale -= 40 * hold(t, 14, 24, 28, 42);
            black -= 30 * hold(t, 18, 26, 30, 42);
            if (t < 8) {
               p.mode("head", 2);
            }
         }
         case Floor09Mobs.Graft.PALE -> {
            float wind = ramp(t, 0, 12), go = ramp(t, 14, 17), end = ramp(t, 20, 28), k = 1 - end;
            pale = mix(mix(pale, 78, wind), -92, go) * k + pale * end;
            pale2 = mix(mix(pale2, 58, wind), -4, go) * k + pale2 * end;
            pale3 = mix(mix(pale3, 50, wind), 4, go) * k + pale3 * end;
            stretch = 1 + 1.35F * go * k;
            bodyY += (34 * wind - 62 * go) * k;
            body += 12 * go * k;
         }
         case Floor09Mobs.Graft.BLACK -> {
            float lift = ramp(t, 0, 20), fall = ramp(t, 27, 30), end = ramp(t, 50, 58), k = 1 - end;
            black = mix(mix(black, -172, lift), -58, fall * fall) * k + black * end;
            black2 = mix(black2, 0, lift) * k + black2 * end;
            body += (-14 * lift * (1 - fall) + 34 * fall) * k;
            bodyY += -12 * lift * k;
            up += (4 * lift * (1 - fall) - 5 * fall) * k;
            // it is stuck, and pulls
            body += t > 34 && t < 50 ? 1.6F * sin(t * 1.5F) : 0;
         }
         case Floor09Mobs.Graft.RED -> {
            float down = ramp(t, 0, 12), end = ramp(t, 38, 48), k = down * (1 - end);
            body += 30 * k;
            up -= 5 * k;
            red += 22 * k;
            red2 += -26 * k + (t > 12 && t < 38 ? 5 * sin(t * 1.3F) : 0);
            redY = 18 * k;
            head -= 18 * k;
         }
         case Floor09Mobs.Graft.GRASP -> {
            // the claw is drawn back and opens; then all of it goes forward
            float wind = ramp(t, 0, 14), go = ramp(t, 17, 20), end = ramp(t, 30, 42), k = 1 - end;
            red = mix(mix(mix(red, 44, wind), -66, go), red, end);
            red2 = mix(mix(mix(red2, -62, wind), -14, go), red2, end) + (t > 6 && t < 17 ? 4 * sin(t * 1.8F) : 0);
            redY = (26 * wind - 38 * go) * k;
            body += (-9 * wind + 27 * go) * k;
            bodyY += (-22 * wind + 40 * go) * k;
            up -= 3 * wind * k;
            head += (6 * wind - 14 * go) * k;
            pale += 18 * wind * k;
         }
         case Floor09Mobs.Graft.CLUTCH -> {
            // held up before it; the black arm comes across, takes hold, winds back and throws
            boolean strong = (arms & 2) == 0;
            float lift = ramp(t, 0, 7), take = ramp(t, 5, 12), wind = ramp(t, 13, 23), cast = ramp(t, 25, 29), end = ramp(t, 34, 46), k = 1 - end;
            float squeeze = t < 26 ? 2.5F * sin(t * 1.6F) : 0, away = strong ? ramp(t, 13, 20) : 0;
            red = mix(mix(mix(-66, -88, lift), strong ? -30 : -112, strong ? away : wind), strong ? 10 : -46, cast) * k + red * end;
            red2 = (mix(-14, 12, lift) + squeeze) * k + red2 * end;
            redY = mix(-12, strong ? 10 : -12, away) * k;
            if (strong) {
               black = mix(mix(mix(black, -78, take), -128, wind), -52, cast) * k + black * end;
               black2 = mix(mix(mix(black2, -34, take), -46, wind), 0, cast) * k + black2 * end;
            }
            body += (18 - 34 * wind + 46 * cast) * k;
            bodyY += (18 - 10 * lift + (strong ? 1 : -1) * (-26 * wind + 56 * cast)) * k;
            up += (-3 + 5 * lift - 5 * cast) * k;
            head += (-8 - 6 * lift + 10 * cast) * k;
         }
         case Floor09Mobs.Graft.VAULT -> {
            // the pale arm goes down before it like a pole; it swings over it, and comes down on both legs
            float plant = ramp(t, 0, 11), crouch = ramp(t, 8, 17), leap = ramp(t, 19, 23), fold = hold(t, 20, 26, 31, 36), land = ramp(t, 34, 37), end = ramp(t, 43, 54), k = 1 - end;
            pale = mix(mix(mix(mix(pale, -96, plant), -38, crouch), 74, ramp(t, 19, 29)), 26, land) * k + pale * end;
            pale2 = mix(mix(pale2, 4, plant), -30, land) * k + pale2 * end;
            pale3 = mix(pale3, 0, plant) * k + pale3 * end;
            stretch = 1 + (.55F * plant * (1 - ramp(t, 24, 32))) * k;
            body += (16 * crouch * (1 - leap) + 24 * leap * (1 - land) + 34 * land) * k;
            bodyY += -14 * crouch * (1 - land) * k;
            up += (-6 * crouch * (1 - leap) - 7 * land) * k;
            black = mix(mix(black, -118, leap), -30, land) * k + black * end;
            red += (34 * leap * (1 - land) - 20 * land) * k;
            head -= (20 * leap * (1 - land) + 12 * land) * k;
            legs = legs * end + 34 * fold + 8 * land * k;
         }
         case Floor09Mobs.Graft.TEAR -> {
            float pull = hold(t, 0, 8, 10, 16), reel = hold(t, 9, 13, 22, 34);
            bodyZ += 8 * sin(t * 2.4F) * pull;
            body -= 18 * reel;
            head -= 22 * reel;
            bodyY += 20 * reel;
         }
         case Floor09Mobs.Graft.WALK -> {
            head += 22 * ramp(t, 4, 26);
            body += 6;
         }
         case Floor09Mobs.Graft.LIE -> {
            head = mix(26, 0, ramp(t, 30, 50));
            legs = 14 * sin(t * .5F) * hold(t, 2, 6, 24, 30);
            float over = ramp(t, 30, 56);
            // up onto the table and over on its back, the head to the west
            stack.translate(2.1 * over, 1.75 * ramp(t, 22, 46), -3.1 * ramp(t, 20, 48));
            stack.mulPose(Axis.ZP.rotationDegrees(90 * over));
            stack.mulPose(Axis.YP.rotationDegrees(90 * over));
         }
         case FloorMob.REEL -> {
            float k = hold(t, 0, 5, 36, 50);
            body -= 16 * k;
            head += 26 * k * sin(age * .25F);
            pale += 30 * k;
            black += 20 * k;
         }
         default -> {
         }
      }
      String[] arm = {"pale", "black", "red"};
      for (int i = 0; i < 3; i++) {
         boolean off = (arms & 1 << i) != 0, now = act == Floor09Mobs.Graft.TEAR && (arms & 8 << i) != 0;
         if (!off || now && t < 9) {
            p.hide(arm[i] + "Off");
         }
         if (off && !(now && t < 32)) {
            p.hide(arm[i]);
         } else if (now) {
            // pulled out at its staples, down along the body, and over on the floor
            float fall = ramp(t, 9, 22), roll = ramp(t, 16, 26);
            p.move(arm[i], (i == 0 ? -9 : 9) * U * fall, (i == 2 ? -26 : -38) * U * fall * fall, 5 * U * fall).turn(arm[i], 0, 0, (i == 0 ? -76 : 76) * roll);
            p.size(arm[i], 1, 1 - .6F * ramp(t, 26, 32), 1);
         }
      }
      if (dying > 0) {
         float k = ramp(dying, 0, .7F);
         body += 70 * k;
         up -= 14 * k;
         head += 30 * k;
      }
      p.turn("body", body, bodyY, bodyZ).move("body", 0, up * U, 0).turn("head", head, -bodyY * .5F, headZ);
      p.turn("legL", legs, 0, 0).turn("legR", -legs, 0, 0).move("legL", 0, 3 * Math.max(0, gait) * U, 0).move("legR", 0, 3 * Math.max(0, -gait) * U, 0);
      p.turn("pale", pale, 0, paleZ).turn("pale2", pale2, 0, 0).turn("pale3", pale3, 0, 0).size("pale2", 1, stretch, 1).size("pale3", 1, (stretch + 1) / 2, 1);
      p.turn("black", black, 0, 3).turn("black2", black2, 0, 0).turn("red", red, redY, 0).turn("red2", red2, 0, 0);
   }

   // ---------------------------------------------------------------- things

   @Override
   void pose(FloorProp prop, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int state, float t) {
      switch (shape) {
         case "hall" -> hall(prop, p, age, state, t);
         case "altar" -> altar(p, age, state, t);
         case "glow" -> glow(p, t);
         case "burl", "knot" -> burl(p, age, state, t);
         case "drop" -> {
            float swell = ramp(t, 0, 18), fall = Math.clamp((t - 20) / 8, 0, 1);
            p.move("bead", 0, 14 * (1 - fall * fall), 0).size("bead", .3F + .8F * swell, .3F + .8F * swell + .5F * fall, .3F + .8F * swell);
            p.move("line", 0, 14, 0);
            if (t > 20) {
               p.hide("line");
            }
            if (t > 28.5F) {
               p.hide("bead");
            }
            if (state == 1 || t > 29) {
               p.hide("ring");
            } else {
               float beat = 1 + .03F * sin(t * .9F);
               p.size("ring", beat * ramp(t, 0, 4), 1, beat * ramp(t, 0, 4));
            }
         }
         case "splash" -> {
            float k = ramp(t, 0, 6) * (1 - ramp(t, 96, 122));
            p.size("pool", Math.max(.02F, k), 1, Math.max(.02F, k)).turn("pool", 0, prop.getId() * 77 % 360, 0);
         }
         case "fence" -> {
            for (int i = 2; i < 18; i++) {
               double a = Math.PI * 2 * (i + .5) / 20 + Math.PI / 2;
               float up = ramp(t, (i % 4) * 1.2F, 6 + (i % 4) * 1.2F), in = 44 * ramp(t, 17, 24) + 3 * sin(t * .8F + i), down = ramp(t, 32, 46);
               p.size("p" + i, 1, Math.max(.02F, up), 1).turn("p" + i, (float)-Math.sin(a) * in, 0, (float)Math.cos(a) * in).move("p" + i, 0, -2.4F * down, 0);
            }
         }
         case "coal" -> {
            // shaken out: it falls for as long as its ring warns, and burns down where it lies
            float k = Math.clamp(t / 14, 0, 1), out = ramp(t, 66, 84), land = hold(t, 13, 15, 15, 21);
            p.move("coal", 0, 1.7F * (1 - k * k) - .12F * out, 0).turn("coal", (1 - k) * 260, 0, (1 - k) * 140);
            p.size("coal", 1 + .35F * land, (1 - .3F * land) * (1 - .5F * out), 1 + .35F * land);
            for (int i = 0; i < 3; i++) {
               float f = 1 + .25F * sin(age * .6F + i * 2.3F) + .12F * sin(age * 1.4F + i), high = f * (1 - out);
               if (high < .05F) {
                  p.hide("lick" + i);
               } else {
                  p.size("lick" + i, 1, high, 1);
               }
            }
            if (t > 76) {
               p.mode("coal", 1);
            }
         }
         case "pew" -> {
            // thrown by a Verger: its state says how far, how many ticks and how deep (Floor09Mobs.Verger.pew)
            float far = (state & 1023) / 8.0F, fly = Math.max(1, state >> 10 & 63), deep = (state >> 16 & 511) / 8.0F - 32, k = Math.clamp(t / fly, 0, 1), s = t - fly;
            float arch = .6F + .12F * far, sink = 1.1F * ramp(s, 22, 42);
            p.move("all", 0, deep * k + arch * 4 * k * (1 - k) - sink, far * k).turn("all", -360 * k, 90 * (1 - ramp(k, .05F, .7F)), 0);
            if (s > 0) {
               // it breaks in the middle and lies there
               float open = ramp(s, 0, 5), hop = hold(s, 0, 3, 3, 8);
               p.move("a", -.3F * open, .35F * hop - .16F * open, .1F * open).turn("a", 0, -14 * open, 13 * open + 8 * hop);
               p.move("b", .3F * open, .25F * hop - .16F * open, -.15F * open).turn("b", 9 * open, 19 * open, -13 * open - 6 * hop);
            }
         }
         case "spike" -> {
            float up = ramp(t, 0, 3.5F), down = ramp(t, 20, 33);
            p.move("up", 0, -2.3F * (1 - up) - 2.4F * down, 0).turn("up", 2 * sin(t * 2) * (1 - ramp(t, 3, 12)), 0, 0);
         }
         default -> {
         }
      }
   }

   private static void burl(DeepArt.Pose p, float age, int state, float t) {
      float breath = sin(age * .08F), pool = 1 + .012F * breath;
      if (state < 4) {
         p.hide("broken");
         float hit = state == 0 ? 0 : 1 - ramp(t, 0, 10), bang = hit * sin(t * 1.9F);
         p.size("whole", 1 + .02F * breath + .1F * hit, 1 + .035F * breath - .16F * hit, 1 + .02F * breath + .1F * hit).turn("whole", 5 * bang, 0, 7 * bang);
         // each blow opens it further
         p.size("whole", 1 + .03F * state, 1, 1 + .03F * state);
      } else {
         pool = 1 - ramp(t, 4, 40);
         if (state == 4) {
            p.hide("whole");
            float k = ramp(t, 0, 5);
            p.size("broken", mix(.7F, 1, k), mix(1.6F, 1, k), mix(.7F, 1, k));
         } else {
            p.hide("broken").mode("whole", 1);
            float dry = ramp(t, 0, 50);
            p.size("whole", 1 - .1F * dry, 1 - .16F * dry, 1 - .1F * dry);
         }
      }
      if (pool < .03F) {
         p.hide("pool");
      } else {
         p.size("pool", pool, 1, pool);
      }
   }

   private static void hall(FloorProp prop, DeepArt.Pose p, float age, int state, float t) {
      nave = prop.getY();
      double eye = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition().y - nave;
      boolean under = eye < -2.5;
      // what a floor hides is not drawn
      if (under) {
         for (int i = 0; i < 8; i++) {
            p.hide("twigs" + i).hide("bough" + i);
         }
         for (String s : new String[] {"coatsW", "coatsE", "coatsSW", "coatsSE", "sewn", "frame", "lip", "gable", "eaves", "peg", "lantern", "gutterW", "gutterE"}) {
            p.hide(s);
         }
      } else {
         p.hide("tap").hide("collar").hide("below0").hide("below1").hide("below2").hide("below3");
      }
      boolean drinks = state == 1 && t < 164;
      for (int i = 0; i < 22; i++) {
         String fire = "fl" + i, cold = "bl" + i;
         float f = 1 + .16F * sin(age * .47F + i * 1.9F) + .09F * sin(age * 1.13F + i * 3.1F);
         if (drinks) {
            // bent flat to the tree, low and blue
            p.hide(fire).size(cold, 1, .8F + .2F * f, .9F + .3F * f);
            if (t < 6) {
               p.size(cold, 1, 1, t / 6);
            }
         } else {
            p.hide(cold).size(fire, 1, f, 1);
            if (state == 1) {
               p.size(fire, 1, ramp(t, 164, 174), 1);
            }
            if (state == 3 && i < BARS) {
               // nothing breathes in any more
               p.turn(fire, 15 * ramp(t, 0, 24), 0, 0);
            }
         }
      }
      // the air stands still while it drinks
      float clock = state == 0 ? age : state == 1 ? age - Math.min(t, 160) : age - 160, still = drinks ? .15F : state == 3 ? .3F : 1;
      for (int i = 0; i < 8; i++) {
         p.turn("twigs" + i, .9F * still * sin(clock * .021F + i * 1.3F), .5F * still * sin(clock * .017F + i), .9F * still * sin(clock * .026F + i * 2.1F));
      }
      for (int i = 0; i < 26; i++) {
         float at = clock * (.0021F + .0006F * (i % 5)) + i * .377F, k = at - (float)Math.floor(at), w = clock * .05F + i;
         float shown = ramp(k, 0, .06F) * (1 - ramp(k, .94F, 1));
         if (shown < .02F || under) {
            p.hide("leaf" + i);
            continue;
         }
         // down, and always a little nearer to the tree
         p.move("leaf" + i, 1.6F * sin(w * .7F), 13 - 20.6F * k, state == 3 ? 0 : -17 * k + 1.2F * sin(w * .5F));
         p.turn("leaf" + i, 40 * sin(w), 60 * sin(w * .3F) + i * 40, 50 * sin(w * .8F)).size("leaf" + i, shown, shown, shown);
      }
      if (state == 1) {
         for (int i = 0; i < 12; i++) {
            float from = 60 + (5 - i / 2) * 4;
            float k = hold(t, from, from + 5, from + 6, from + 14);
            p.move("pew" + i, 0, .16F * k, 0).turn("pew" + i, 0, 0, (i % 2 == 0 ? 1.4F : -1.4F) * k);
         }
      }
      // the violet runs on every beat; when the tree drinks three come at once
      float beat = age % 40 / 40;
      for (int i = 0; i < 3; i++) {
         String s = "slug" + i;
         float b = beat;
         if (state == 1 && t < 62) {
            if (t < 24 + i * 4) {
               p.hide(s);
               continue;
            }
            b = (t - 24 - i * 4) / 9 % 1;
         }
         p.move(s, 0, -1.5F / 63.6F * 12 * b, -12 * b);
      }
      p.move("slugM", 0, -8.9F * beat, 0);
   }

   private static void altar(DeepArt.Pose p, float age, int state, float t) {
      boolean cold = state == 5 && t < 164;
      for (String q : new String[] {"W", "E"}) {
         float f = 1 + .12F * sin(age * .5F + q.charAt(0)) + .07F * sin(age * 1.21F + q.charAt(0));
         p.hide(cold ? "fire" + q : "cold" + q);
         p.size("fire" + q, 1, 1, 1).move("fire" + q, 0, .02F * (f - 1), 0).size("cold" + q, 1, 1, .8F + .3F * f);
      }
      boolean bare = state >= 1 && state <= 3;
      if (!bare) {
         p.hide("tile").hide("table").hide("lamp").hide("wood").hide("dead");
         p.turn("ring", 0, age * .35F % 360, 0);
         return;
      }
      float fall = state == 1 ? ramp(t, 0, 18) : 1, tile = state == 1 ? ramp(t, 4, 26) : 1;
      p.move("cloth", 0, -1.02F * fall, .75F * fall).turn("cloth", 14 * hold(fall, 0, .4F, .6F, 1), 0, 0).size("cloth", 1 + .05F * fall, 1 - .84F * fall, 1 - .45F * fall);
      p.turn("gifts", 0, 0, 30 * fall);
      p.size("tile", mix(.35F, 1, tile), 1, mix(.35F, 1, tile));
      if (state == 1) {
         p.hide("lamp").hide("wood").hide("dead").turn("ring", 0, age * .35F % 360, 0);
         return;
      }
      float down = ramp(t, 4, 40);
      boolean lit = t > 44 && !(t > 47 && t < 50) && !(t > 53 && t < 54);
      p.move("lamp", 0, 8 * (1 - down), 0).turn("lamp", 0, 0, 3 * sin(t * .2F) * (1 - ramp(t, 40, 120)));
      if (!lit) {
         p.mode("lit", 1);
      }
      // the ring was its hoop all along
      p.turn("ring", 90 * ramp(t, 10, 40), 0, 0).move("ring", 0, -1.95F * down, 0).size("ring", mix(1, .92F, down), mix(1, .92F, down), mix(1, .5F, down));
      p.hide("chain").hide(t < 48 ? "dead" : "wood");
   }

   private static void glow(DeepArt.Pose p, float t) {
      for (int i = 0; i < 4; i++) {
         // out along the roots, like a swallow going the wrong way
         float k = hold(t, 60 + (3 - i) * 4, 64 + (3 - i) * 4, 70 + (3 - i) * 4, 80 + (3 - i) * 4);
         show(p, "way" + i, k, k);
      }
      for (int i = 0; i < 5; i++) {
         float up = ramp(t, 72 + i * 8, 84 + i * 8), away = ramp(t, 146 + (4 - i) * 4, 156 + (4 - i) * 4), k = up * (1 - away);
         float pulse = 1 + .025F * sin(t * .35F + i);
         show(p, "sheet" + i, k * pulse, 1);
         show(p, "who" + i, ramp(t, 82 + i * 8, 92 + i * 8) * (1 - away), 1);
         // they go down with the light
         p.move("sheet" + i, 0, -1.4F * away, 0).move("who" + i, 0, -1.4F * away, 0);
      }
      for (int i = 0; i < 3; i++) {
         float k = hold(t, 118 + i * 6, 126 + i * 6, 146, 152);
         show(p, "vein" + i, k, k);
      }
      float g = hold(t, 146, 152, 172, 188);
      show(p, "green", g, g);
   }

   private static void show(DeepArt.Pose p, String bone, float high, float wide) {
      if (high < .03F) {
         p.hide(bone);
      } else if (wide >= 1) {
         p.size(bone, 1, high, 1);
      }
   }

   // ---------------------------------------------------------------- air

   private static boolean below() {
      return !Double.isNaN(nave) && Minecraft.getInstance().gameRenderer.getMainCamera().getPosition().y - nave < -3;
   }

   @Override
   int fog() {
      return below() ? 0x0D0914 : 0x0E0A09;
   }

   @Override
   float fogNear() {
      return below() ? 20 : 70;
   }

   @Override
   float fogFar() {
      return below() ? 90 : 175;
   }

   @Override
   void light(float lit, float sky, Vector3f colours) {
      colours.set(.27F + .88F * lit, .24F + .74F * lit, .23F + .56F * lit);
   }
}
