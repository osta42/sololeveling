package com.sololeveling.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.sololeveling.FloorMob;
import com.sololeveling.FloorProp;
import com.sololeveling.GateB3;
import com.sololeveling.GateB3Below;
import com.sololeveling.GateB3Creature;
import com.sololeveling.GateB3Folk;
import com.sololeveling.GateB3Heron;
import com.sololeveling.GateLord;
import com.sololeveling.GateRoll;
import org.joml.Vector3f;

/** How those of the Mirror Lake move, and its sky, which is there twice: over the water and under it. */
final class GateB3Art extends FloorArt {
   private static final String[] SIDES = {"L", "R"};

   @Override
   void pose(FloorMob mob, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int act, float t, float walk, float step, float dying) {
      switch (shape) {
         case "slip" -> slip(mob, p, stack, age, act, t, walk, step, dying);
         case "fisher" -> fisher(p, stack, age, act, t, walk, step, dying);
         case "darter" -> darter(p, stack, age, act, t, dying);
         case "double" -> two(mob, p, stack, age, act, t, walk, step, dying);
         case "heron_pale", "heron_dark" -> {
            if (mob instanceof GateB3Below) {
               under(mob, p, stack, age, act, t, walk, step);
            } else {
               over(p, stack, age, act, t, walk, step, dying);
            }
         }
         default -> {
         }
      }
   }

   /** Feet up against the other side of the water. {@code high} is the creature's height: its head is where its place is. */
   private static void turned(PoseStack stack, float high) {
      stack.translate(0, high, 0);
      stack.mulPose(Axis.ZP.rotationDegrees(180));
   }

   // ---------------------------------------------------------------- the herons

   /** One stance. Angles in degrees; {@code y} in blocks. The neck's three lengths and the head are turned from their bow. */
   private static final class Stance {
      float y, body, roll, neck1, neck2, neck3, head, jaw, look, legR, legL, shinR, shinL, open, lift, fold, tail, crest;

      void legs(float thigh, float shin) {
         this.legR = this.legL = thigh;
         this.shinR = this.shinL = shin;
      }

      /** The neck laid out straight, so many degrees from upright, and the bill on along it. */
      void reach(float k, float down) {
         this.neck1 += k * (down - 24 - this.body - this.neck1);
         this.neck2 += k * (42 - this.neck2);
         this.neck3 += k * (-34 - this.neck3);
         this.head += k * (-82 - this.head);
      }
   }

   private static Stance stands(float age, float walk, float step) {
      Stance s = new Stance();
      float swing = sin(step * 6.2832F);
      s.legR = 26 * walk * swing;
      s.legL = -26 * walk * swing;
      s.shinR = -30 * walk * Math.max(0, sin(step * 6.2832F + 1.4F));
      s.shinL = -30 * walk * Math.max(0, -sin(step * 6.2832F + 1.4F));
      s.neck1 = 2 * sin(age * 0.05F) + 7 * walk * sin(step * 12.566F);
      s.head = -s.neck1;
      s.look = 5 * sin(age * 0.021F) * (1 - walk);
      s.crest = 3 * sin(age * 0.06F);
      return s;
   }

   private static void put(DeepArt.Pose p, PoseStack stack, Stance s, float age) {
      stack.translate(0, s.y, 0);
      p.turn("body", s.body, 0, s.roll).turn("neck1", s.neck1, s.look, 0).turn("neck2", s.neck2, s.look * 0.6F, 0).turn("neck3", s.neck3, 0, 0).turn("head", s.head, s.look, 0).turn("jaw", s.jaw, 0, 0);
      p.turn("legR", s.legR, 0, 0).turn("legL", s.legL, 0, 0).turn("shinR", s.shinR, 0, 0).turn("shinL", s.shinL, 0, 0);
      p.turn("footR", -s.legR - s.shinR, 0, 0).turn("footL", -s.legL - s.shinL, 0, 0).turn("tail", s.tail - s.body * 0.4F, 0, 0).turn("crest", s.crest, 0, 0);
      if (s.fold != 0) {
         // with bent legs all of it comes down
         p.move("body", 0, -s.fold, 0).move("legR", 0, -s.fold, 0).move("legL", 0, -s.fold, 0);
      }
      for (String side : SIDES) {
         int d = side.equals("L") ? 1 : -1;
         if (s.open > 0.04F) {
            p.hide("wing" + side).size("arm" + side, 0.25F + 0.75F * s.open, 0.4F + 0.6F * s.open, 1).turn("arm" + side, 0, -30 * d * (1 - s.open), d * s.lift).turn("hand" + side, 0, 0, d * (s.lift * 0.6F - 40 * (1 - s.open)));
         } else {
            p.hide("arm" + side);
         }
      }
      p.turn("ring", 0, 0, 3 * sin(age * 0.03F));
   }

   /** The one above, in whichever plumage. */
   private static void over(DeepArt.Pose p, PoseStack stack, float age, int act, float t, float walk, float step, float dying) {
      Stance s = stands(age, walk, step);
      switch (act) {
         case FloorMob.SLEEP -> s.neck1 = -20;
         case FloorMob.WAKE -> {
            float k = 1 - ramp(t, 8, 38);
            s.y = -7 * k;
            s.open = hold(t, 24, 36, 40, 50);
            s.lift = 10 + 24 * sin(t * 0.5F);
         }
         case FloorMob.REEL -> {
            s.neck1 = -24;
            s.body = -10;
            s.head = 16;
            s.jaw = 16;
         }
         case GateLord.TURN -> {
            float k = hold(t, 2, 14, 38, 50);
            s.body = -16 * k;
            s.neck1 = -22 * k;
            s.neck2 = -12 * k;
            s.head = -34 * k;
            s.jaw = 20 * k;
            s.open = k;
            s.lift = 22 * k + 9 * sin(t * 0.8F) * k;
            float g = 1 + 0.35F * hold(t, 14, 22, 26, 48);
            p.size("ring", g, g, 1);
         }
         case GateB3Heron.STITCH -> {
            for (int i = 0; i < 3; i++) {
               int on = 14 + 12 * i;
               float back = hold(t, on - 12, on - 5, on - 2, on), at = hold(t, on - 2, on, on + 2, on + (i == 2 ? 14 : 7));
               s.body += -8 * back + 17 * at;
               s.neck1 += -22 * back;
               s.neck2 += 20 * back;
               s.head += 8 * back;
               s.reach(at, 118);
               s.legR += 14 * at;
               s.legL -= 18 * at;
            }
            s.tail = 14 * hold(t, 2, 12, 40, 52);
         }
         case GateB3Heron.FAN -> {
            float up = hold(t, 0, 14, 20, 23), on = hold(t, 20, 23, 28, 44);
            s.open = Math.max(up, on);
            s.lift = 34 * up - 46 * on;
            s.body = -10 * up + 14 * on;
            s.neck1 = -14 * up + 10 * on;
            stack.mulPose(Axis.YP.rotationDegrees(-58 * up + 76 * on));
         }
         case GateB3Heron.STOOP -> stoop(s, t);
         case GateB3Heron.CROSSING -> crossing(s, t);
         case GateB3Heron.CHANGE -> {
            s.y = t < 20 ? -7.4F * ramp(t, 6, 19) : -7.4F * (1 - ramp(t, 21, 35));
            s.neck1 = 14 * hold(t, 0, 8, 30, 42);
            s.head = 12 * hold(t, 0, 8, 30, 42);
         }
         case GateB3Heron.DOWN -> {
            float k = hold(t, 0, 5, 46, 60);
            s.legs(44 * k, -78 * k);
            s.fold = 0.95F * k;
            s.body = 12 * k;
            s.roll = 9 * k + 2 * sin(age * 0.6F) * k;
            s.open = 0.55F * k;
            s.lift = -34 * k;
            s.neck1 = 34 * k;
            s.neck2 = 22 * k;
            s.head = -8 * k + 5 * sin(age * 0.4F) * k;
            s.jaw = 14 * k;
         }
         case GateB3Heron.OPEN -> {
            float k = hold(t, 0, 5, 30, 40);
            s.body = -14 * k;
            s.neck1 = -30 * k;
            s.head = 26 * k + 6 * sin(age * 0.6F) * k;
            s.look = 28 * k;
            s.open = 0.4F * k;
            s.lift = -10 + 10 * sin(age * 0.7F);
            s.jaw = 12 * k;
         }
         case GateB3Heron.SHAKES -> {
            s.y = 0;
            s.open = 0.6F * hold(t, 0, 3, 14, 26);
            s.lift = 8 * sin(t * 1.4F);
            s.neck1 += 10 * sin(t * 1.1F) * hold(t, 0, 4, 20, 30);
         }
         default -> {
         }
      }
      if (dying > 0) {
         s = stands(age, 0, 0);
         gone(p, s, dying);
      }
      put(p, stack, s, age);
   }

   /** It stands quite still, feet to feet with the other one, and then it is gone like breath. */
   private static void gone(DeepArt.Pose p, Stance s, float k) {
      s.neck1 = 12 * ramp(k, 0, 0.3F);
      s.head = 16 * ramp(k, 0, 0.3F);
      s.look = 0;
      float thin = 1 - ramp(k, 0.62F, 1);
      for (String bone : new String[] {"body", "legR", "legL"}) {
         p.size(bone, Math.max(0.02F, thin), 1 + 0.25F * (1 - thin), Math.max(0.02F, thin));
      }
   }

   private static void stoop(Stance s, float t) {
      float low = hold(t, 0, 7, 9, 12);
      s.legs(40 * low, -72 * low);
      s.fold = 0.9F * low;
      if (t > 9 && t < GateB3Heron.OVER) {
         float k = ramp(t, 9, 19);
         s.y = 30 * k * k;
         s.open = ramp(t, 9, 12);
         s.lift = 26 * sin((t - 9) * 1.1F);
         s.legs(-30, -20);
         s.neck1 = -10;
         s.head = -20;
      } else if (t >= GateB3Heron.OVER && t < GateB3Heron.LANDS) {
         float k = (t - GateB3Heron.OVER) / (GateB3Heron.LANDS - GateB3Heron.OVER);
         s.y = 30 * (1 - k) + 1.2F;
         s.body = 56;
         s.open = 0.7F;
         s.lift = 40;
         s.legs(-70, 20);
         s.reach(1, 176);
      } else if (t >= GateB3Heron.LANDS) {
         float k = 1 - ramp(t, GateB3Heron.LANDS + 6, GateB3Heron.LANDS + 26);
         s.legs(42 * k, -76 * k);
         s.fold = 0.9F * k;
         s.body = 30 * k;
         s.open = 0.9F * k;
         s.lift = -14 * k;
         s.reach(k, 150);
      }
   }

   /** Low, wings spread, then a run over the water with the neck laid out before it. */
   private static void crossing(Stance s, float t) {
      float low = hold(t, 0, 14, 31, 33), run = hold(t, 31, 33, 45, 52);
      s.legs(28 * low, -50 * low);
      s.fold = 0.5F * low;
      s.body = 8 * low + 26 * run;
      s.neck1 = -18 * low;
      s.open = Math.max(low, run) * 0.9F;
      s.lift = 14 * low - 6 * run;
      s.reach(run, 102);
      if (run > 0) {
         float w = sin(t * 1.5F);
         s.legR = 46 * w * run;
         s.legL = -46 * w * run;
         s.shinR = -50 * run * Math.max(0, -w);
         s.shinL = -50 * run * Math.max(0, w);
      }
   }

   /** The bill goes down past its own feet, that is, up through the water. */
   private static void stab(Stance s, float k) {
      s.legs(46 * k, -84 * k);
      s.fold = 1.05F * k;
      s.body = s.body * (1 - k) + 58 * k;
      s.reach(k, 178);
      s.tail = 20 * k;
   }

   /** The one below. */
   private static void under(FloorMob mob, DeepArt.Pose p, PoseStack stack, float age, int act, float t, float walk, float step) {
      int form = mob.form();
      Stance s = stands(age, 0, 0);
      switch (act) {
         case GateB3Below.WALKS, FloorMob.REST, FloorMob.SLEEP, FloorMob.WAKE -> {
            // it is moved by the lake, not by its feet: these keep time with the clock
            float w = sin(age * 0.24F);
            s.legR = 22 * w;
            s.legL = -22 * w;
            s.shinR = -24 * Math.max(0, sin(age * 0.24F + 1.4F));
            s.shinL = -24 * Math.max(0, -sin(age * 0.24F + 1.4F));
            s.neck1 = 6 * sin(age * 0.48F);
            s.head = 10;
         }
         case GateB3Below.SPEAR -> {
            int times = Math.max(1, phase());
            float at = 0, back = 0;
            for (int i = 0; i < times; i++) {
               float on = GateB3Below.WARNED + GateB3Below.NEXT * i;
               boolean last = i == times - 1;
               back = Math.max(back, hold(t, on - 16, on - 6, on - 3, on));
               at = Math.max(at, last ? ramp(t, on - 3, on) : hold(t, on - 3, on, on + 3, on + 8));
            }
            s.neck1 -= 26 * back;
            s.neck2 += 24 * back;
            s.body -= 12 * back;
            stab(s, at);
            stack.translate(0, 0, -0.9F * ramp(t, 10, 26));
         }
         case GateB3Below.STUCK -> {
            stab(s, 1);
            s.roll = 5 * sin(t * 0.9F);
            s.legR += 12 * sin(t * 0.8F);
            s.legL -= 12 * sin(t * 0.8F);
            stack.translate(0.05F * sin(t * 1.7F), 0.08F * sin(t * 1.3F), -0.9F);
         }
         case GateB3Below.PULLED -> {
            s.y = 0.35F;
            s.legs(52 + 14 * sin(age * 0.3F), -60);
            s.neck1 = 64;
            s.neck2 = 26;
            s.head = -20 + 7 * sin(age * 0.35F);
            s.jaw = 16;
            s.open = 0.7F;
            s.lift = -26 + 14 * sin(age * 0.28F);
            s.body = 6;
            s.fold = 2.35F;
            s.roll = 12;
         }
         case GateB3Below.SINKS -> {
            if (form == 2) {
               stab(s, 1 - ramp(t, 0, 10));
               stack.translate(0, 0, -0.9F * (1 - ramp(t, 0, 10)));
            } else {
               s.y = -7 * ramp(t, 1, 13);
               s.open = 0.4F * (1 - ramp(t, 0, 10));
            }
         }
         case GateB3Below.FURROW -> {
            float low = hold(t, 0, 16, 26, 29), run = hold(t, 27, 30, 42, 54);
            s.body = 8 * low + 30 * run;
            s.neck1 = -20 * low;
            s.legs(26 * low, -46 * low);
            s.fold = 0.5F * low;
            s.open = 0.8F * run;
            s.lift = -20 * run;
            s.reach(run, 100);
            if (run > 0) {
               float w = sin(t * 1.5F);
               s.legR = 46 * w * run;
               s.legL = -46 * w * run;
            }
         }
         case GateB3Below.CHANGES -> s.y = t < 20 ? 7.4F * ramp(t, 6, 19) : 7.4F * (1 - ramp(t, 21, 35));
         case GateB3Below.COMES -> {
            crossing(s, t);
            s.y = form == 1 ? 0 : -7 * (1 - ramp(t, 8, 15));
         }
         case GateB3Below.CROSSES -> crossing(s, t + 32);
         case GateB3Below.ALOFT -> {
            float c = t < 20 || phase() < 3 ? -1 : (t - 20) % 44;
            if (c >= 0 && c < 34) {
               s.neck1 = -22 * hold(c, 2, 12, 17, 20);
               s.body = 16 * hold(c, 17, 20, 23, 34);
               s.reach(hold(c, 17, 20, 23, 34), 124);
            }
         }
         case GateB3Below.MEETS -> gone(p, s, t / 66F);
         default -> {
         }
      }
      if (form == 1) {
         turned(stack, 6);
      } else if (form == 2) {
         turned(stack, -1);
      }
      put(p, stack, s, age);
   }

   // ---------------------------------------------------------------- those of the lake

   private static void slip(FloorMob mob, DeepArt.Pose p, PoseStack stack, float age, int act, float t, float walk, float step, float dying) {
      float wag = 9 * sin(age * 0.13F), run = walk, pitch = 0, up = 0, head = 0, jaw = 0, arch = 0;
      switch (act) {
         case FloorMob.SLEEP -> {
            p.turn("tail1", 0, 46, 0).turn("tail2", 0, 58, 0).turn("fore", 0, 34, 0).turn("head", 14, 50, 0);
            stack.translate(0, -0.12F + 0.02F * sin(age * 0.05F), 0);
            for (String side : SIDES) {
               p.turn("fore" + side, 60, 0, 0).turn("hind" + side, 60, 0, 0);
            }
            return;
         }
         case FloorMob.WAKE -> arch = 20 * hold(t, 4, 10, 14, 20);
         case GateB3Folk.Slip.SNAP -> {
            float back = hold(t, 0, 8, 10, 13), on = hold(t, 10, 13, 16, 26);
            arch = 24 * back - 10 * on;
            head = -20 * back + 6 * on;
            jaw = 34 * Math.max(back, 0) - 4 * on;
         }
         case GateB3Folk.Slip.DIVE -> {
            pitch = 62 * ramp(t, 2, 8);
            up = 0.5F * hold(t, 0, 4, 5, 8) - 1.9F * ramp(t, 5, 13);
         }
         case GateB3Folk.Slip.SWIM -> {
            wag = 24 * sin(age * 0.7F);
            run = 1;
            step = age * 0.09F;
         }
         case GateB3Folk.Slip.RISE -> {
            if (t >= 16) {
               pitch = -74 * hold(t, 15, 16, 19, 27);
               up = 1.0F * hold(t, 15, 19, 21, 27);
               jaw = 40 * hold(t, 15, 16, 19, 23);
               // then it shakes off the water
               wag = 26 * sin(t * 1.6F) * hold(t, 27, 30, 40, 48);
               p.turn("mid", 0, 0, 16 * sin(t * 1.6F) * hold(t, 27, 30, 40, 48));
            }
         }
         case FloorMob.REEL, GateB3Creature.OPEN -> {
            stack.translate(0, 0.5F, 0);
            stack.mulPose(Axis.ZP.rotationDegrees(168));
            wag = 20 * sin(age * 0.6F);
            head = -20;
         }
         default -> {
         }
      }
      if (mob.flag(GateB3Creature.UNDER)) {
         turned(stack, 0.9F);
      }
      stack.translate(0, up - 0.9F * dying, 0);
      if (pitch != 0) {
         stack.translate(0, 0.45F, 0);
         stack.mulPose(Axis.XP.rotationDegrees(pitch));
         stack.translate(0, -0.45F, 0);
      }
      float s = sin(step * 6.2832F) * run;
      if (act != GateB3Folk.Slip.RISE) {
         p.turn("mid", arch * 0.4F + 6 * s, wag * 0.2F, 0);
      }
      p.turn("fore", -arch, -wag * 0.3F, 0).turn("head", head + arch * 0.6F, -wag * 0.3F, 0).turn("jaw", jaw, 0, 0).turn("tail1", 5 * s, wag, 0).turn("tail2", 0, wag * 1.3F, 0);
      p.turn("foreL", 40 * s, 0, 0).turn("foreR", 40 * s - 16 * run, 0, 0).turn("hindL", -40 * s, 0, 0).turn("hindR", -40 * s + 16 * run, 0, 0);
   }

   private static void fisher(DeepArt.Pose p, PoseStack stack, float age, int act, float t, float walk, float step, float dying) {
      float swing = 20 * walk * sin(step * 6.2832F), bow = 2 + 1.5F * sin(age * 0.06F), turn = 0, armR = -26, armL = -20, rod = -58 + 2 * sin(age * 0.06F), head = 0, line = 0;
      switch (act) {
         case FloorMob.SLEEP -> {
            bow = 10;
            head = 16;
            rod = -34;
         }
         case FloorMob.WAKE -> head = 16 * (1 - ramp(t, 4, 14));
         case GateB3Folk.Fisher.CAST -> {
            float back = hold(t, 0, 12, 17, 20), on = hold(t, 17, 20, 38, 50);
            turn = -34 * back + 14 * on;
            armR = -26 - 92 * back - 34 * on;
            rod = -58 - 78 * back + 46 * on;
            bow = 2 - 10 * back + 12 * on;
            armL = -20 - 40 * Math.max(back, on);
            line = t < 20 ? 0 : t < 23 ? (t - 19) / 4 : 1 - ramp(t, 27, 40);
         }
         case GateB3Folk.Fisher.POLE -> {
            float back = hold(t, 0, 10, 13, 15), on = hold(t, 13, 16, 20, 34);
            turn = -78 * back + 82 * on;
            armR = -26 - 44 * Math.max(back, on);
            armL = -20 - 30 * Math.max(back, on);
            rod = -58 + 64 * Math.max(back, on);
            bow = 2 + 9 * on;
         }
         case FloorMob.REEL, GateB3Creature.OPEN -> {
            bow = 34 + 3 * sin(age * 0.5F);
            head = -20;
            armR = -70;
            armL = -76;
            rod = 0;
         }
         default -> {
         }
      }
      if (dying > 0) {
         // there was nobody in it
         p.size("cape", 1 + 0.35F * dying, Math.max(0.05F, 1 - dying), 1 + 0.35F * dying).move("cape", 0, -1.0F * dying, 0).turn("head", 0, 40 * dying, 24 * dying);
      } else {
         p.turn("head", head - bow * 0.4F, -turn * 0.5F, 0);
      }
      p.turn("hips", 0, turn, 0).turn("cape", bow, 0, 0).turn("armR", armR, 0, 0).turn("armL", armL, 0, 0).turn("rod", rod - armR - bow, 0, 0).turn("hang", -rod, 0, 0);
      p.turn("legR", swing, 0, 0).turn("legL", -swing, 0, 0);
      if (line > 0.02F) {
         // from the tip of the rod down to a hunter's chest, ten blocks from the feet
         p.hide("hang").turn("cast", 7.5F * line, 0, 0).size("cast", 1, 1, 0.7F * line).move("barb", 0, -0.92F * line * line, 6.95F * line);
      } else {
         p.hide("cast").hide("barb");
      }
   }

   private static void darter(DeepArt.Pose p, PoseStack stack, float age, int act, float t, float dying) {
      float beat = 26 * sin(age * 2.3F), pitch = 0, tail = -5, y = 0.12F * sin(age * 0.17F);
      switch (act) {
         case FloorMob.SLEEP -> {
            // it hangs as it was when the lake stood still
            beat = 8;
            y = 0;
         }
         case GateB3Folk.Darter.DART -> {
            pitch = -20 * hold(t, 0, 10, 13, 14) + 9 * hold(t, 13, 14, 20, 26);
            tail = 11 * hold(t, 0, 10, 13, 14) - 5;
            if (t > 24) {
               pitch = -14;
               beat *= 0.4F;
            }
         }
         case FloorMob.REEL, GateB3Creature.OPEN -> {
            pitch = 24;
            beat = 34 + 6 * sin(age * 3.1F);
            tail = 14;
         }
         default -> {
         }
      }
      stack.translate(0, y - 1.2F * dying, 0);
      p.turn("body", pitch, 0, 200 * dying).turn("head", 5 * sin(age * 0.11F) - pitch * 0.5F, 16 * sin(age * 0.07F), 0);
      for (int i = 0; i < 4; i++) {
         p.turn("tail" + i, tail, 3 * sin(age * 0.2F + i), 0);
      }
      p.turn("wingL", 0, 0, beat).turn("wingR", 0, 0, -beat).turn("hindL", 0, 0, -beat * 0.9F).turn("hindR", 0, 0, beat * 0.9F);
   }

   /** Which half is up, and how both hold themselves. The lower one does what the upper one does, a breath behind. */
   private static void two(FloorMob mob, DeepArt.Pose p, PoseStack stack, float age, int act, float t, float walk, float step, float dying) {
      boolean dark = mob.flag(GateB3Folk.Two.TURNED);
      float over = act == GateB3Folk.Two.OVER && t < GateB3Folk.Two.LANDS + 1 ? ramp(t, 15, 26) : 0;
      over = over * over;
      float lean = act == GateB3Folk.Two.OVER ? -14 * hold(t, 0, 11, 14, 16) : 0;
      if (act == FloorMob.WAKE) {
         stack.translate(0, -3.4F * (1 - ramp(t, 4, 28)), 0);
      }
      stack.translate(0, -3.4F * dying + 0.05F * sin(age * 0.07F), 0);
      p.turn("all", (dark ? 180 : 0) + 180 * over + lean + 4 * walk, 0, 0);
      for (int half = 0; half < 2; half++) {
         boolean up = half == 1 == dark;
         String n = half == 1 ? "2" : "";
         int m = half == 1 ? -1 : 1;
         float a = up ? age : age - 9, bow = 2 * sin(a * 0.06F), turn = 5 * sin(a * 0.04F), armR = -22, armL = -10, fore = -26, blade = 20, head = 0, wide = 0;
         switch (act) {
            case FloorMob.SLEEP -> {
               head = 24;
               armR = armL = -34;
               fore = -50;
               blade = 90;
            }
            case GateB3Folk.Two.REAP -> {
               if (up) {
                  float back = hold(t, 0, 11, 14, 17), on = hold(t, 14, 18, 24, 42);
                  turn = -84 * back + 96 * on;
                  armR = -22 - 52 * Math.max(back, on);
                  fore = -26 * (1 - Math.max(back, on));
                  blade = 20 - 30 * Math.max(back, on);
                  wide = 26 * back;
                  bow = 10 * on;
               }
            }
            case GateB3Folk.Two.OVER -> {
               float k = hold(t, 0, 12, 40, 60);
               armR = -22 - 134 * k;
               armL = -10 - 140 * k;
               fore = -26 + 16 * k;
               blade = 20 - 110 * k;
            }
            case GateB3Folk.Two.THREE -> {
               if (up) {
                  float k = hold(t, 0, 12, 40, 58);
                  armL = -10 - 60 * k;
                  armR = -22 - 40 * k;
                  head = 30 * k;
                  bow = 12 * k;
                  blade = 20 + 40 * k;
               } else {
                  float k = Math.max(hold(t, 20, 24, 25, 28), Math.max(hold(t, 25, 29, 30, 33), hold(t, 30, 34, 36, 44)));
                  armR = -160 * k - 22;
                  blade = 20 - 110 * k;
               }
            }
            case FloorMob.REEL, GateB3Creature.OPEN -> {
               bow = -16 + 4 * sin(age * 0.5F);
               head = -14;
               armR = armL = -20;
               wide = 40;
            }
            default -> {
            }
         }
         p.turn("chest" + n, bow, m * turn, 0).turn("head" + n, head - bow, -m * turn * 0.6F, 0).turn("armR" + n, armR, 0, -m * wide).turn("armL" + n, armL, 0, m * wide).turn("foreR" + n, fore, 0, 0).turn("foreL" + n, fore, 0, 0);
         p.turn("blade" + n, blade - armR - fore - bow, 0, 0);
      }
   }

   // ---------------------------------------------------------------- things

   @Override
   void pose(FloorProp prop, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int state, float since) {
      // the first ripple takes the lower half of everything with it
      boolean one = mood() == GateB3.RIPPLE && moodSince() > 52 || mood() == GateB3.MORNING;
      float wind = one ? ramp(moodSince() + (mood() == GateB3.MORNING ? 90 : 0), 52, 110) : 0;
      switch (shape) {
         case "reeds" -> {
            for (int i = 0; i < 4; i++) {
               float w = wind * (6 + 5 * sin(age * 0.09F + i + (float)prop.getX() * 0.2F));
               p.turn("up" + i, w * 0.5F, 0, w);
               if (one) {
                  p.hide("low" + i);
               }
            }
         }
         case "boat" -> {
            if (one) {
               p.hide("low");
            }
            p.turn("up", 0, 0, 2.5F * wind * sin(age * 0.07F));
         }
         case "lamp" -> {
            float k = state / 20.0F;
            stack.translate(0, 0.02F * sin(age * 0.05F), 0);
            if (state == 0) {
               p.hide("glass").hide("flame");
            } else {
               float f = (0.35F + 0.65F * k) * (1 + 0.05F * sin(age * 0.9F));
               p.hide("ember").size("flame", 1, f, 1);
               if (k < 0.3F && (int)(age / 5) % 3 == 0) {
                  p.mode("glass", 1);
               }
            }
         }
         case "hook" -> {
            if (state == 0) {
               p.hide("lit");
            } else {
               p.hide("litw");
               float s = 9 * sin(since * 0.25F) * (1 - ramp(since, 10, 70));
               p.turn("lit", 0, 0, s);
            }
            if (one) {
               p.hide("litw").hide("hookw");
            }
         }
         case "ripple" -> {
            float r = (float)(state == 1 ? GateB3.reach(since) : GateB3Heron.wide(since)), low = state == 1 ? 1.1F * (1 - ramp(since, 90, 118)) : 0.9F * (1 - ramp(since, 24, 32));
            r = Math.max(0.1F, r);
            p.size("ring", r, Math.max(0.02F, low), r).size("inner", r * 0.86F, Math.max(0.02F, low), r * 0.86F);
            if (low <= 0.02F) {
               p.hide("ring").hide("inner");
            }
         }
         case "splash" -> {
            for (int i = 0; i < 12; i++) {
               float k = since / 18, h = 4 * k * (1 - k) * (0.8F + 0.4F * sin(i * 2.7F));
               if (state == 9 || h <= 0.02F) {
                  p.hide("drop" + i);
               } else {
                  p.size("drop" + i, 0.7F + 0.5F * k, h * 1.1F, 0.7F + 0.5F * k);
               }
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
      return roll != null && roll.twist() == GateRoll.Twist.DARKNESS ? 0.62F : 1;
   }

   /** How far the morning has got. */
   private static float morning() {
      return mood() == GateB3.MORNING ? ramp(moodSince(), 0, 110) : 0;
   }

   private static int blend(int a, int b, float k) {
      int out = 0;
      for (int s = 0; s <= 24; s += 8) {
         out |= Math.round((a >>> s & 255) + ((b >>> s & 255) - (a >>> s & 255)) * k) << s;
      }
      return out;
   }

   private static int shade(int c, float by) {
      return (int)((c >> 16 & 255) * by) << 16 | (int)((c >> 8 & 255) * by) << 8 | (int)((c & 255) * by);
   }

   @Override
   int fog() {
      return shade(blend(red() ? 0xC98A78 : 0xE9EDDD, 0xFBF0D2, morning()) & 0xFFFFFF, dark());
   }

   @Override
   float fogNear() {
      return 14 + 40 * morning();
   }

   @Override
   float fogFar() {
      return 150 + 90 * morning();
   }

   @Override
   void sky(GateSky sky) {
      float d = dark(), m = morning();
      int far = this.fog(), high = shade(blend(red() ? 0x8A3A38 : 0x7FABB4, 0x7DB9DA, m) & 0xFFFFFF, d), mid = shade(blend(red() ? 0xB8685C : 0xBFD9D0, 0xD6E6DC, m) & 0xFFFFFF, d);
      sky.dome(shade(red() ? 0x561F24 : 0x4F8088, d), shade(red() ? 0x9C5048 : 0xA6CBC4, d), far, mid, high);
      // the sun stands one hand over the hills, twice; at the end one of them rises
      float up = 6.6F + 16 * m * m;
      int sun = red() ? 0xFFFF6A48 : 0xFFFFF6DC, light = red() ? 0xC0FF7A50 : 0xC0FFF0D0;
      sky.disc(180, up, 3.2, sun, 7 + 8 * m, light);
      if (mood() < GateB3.RIPPLE) {
         sky.disc(180, -6.6, 3.2, red() ? 0xFFE05A40 : 0xFFF1F3DC, 6, red() ? 0xA0E06A48 : 0xA0E6F0DC);
      }
      int b1 = 0xFF000000 | shade(red() ? 0xA8685E : 0xB4CCC5, d), b2 = 0xFF000000 | shade(red() ? 0x8C4E4A : 0x9BB9B3, d);
      sky.bank(-1, 4.2, 1.8, b1, 0, 11);
      sky.bank(-1, 2.2, 1.1, b2, 0, 12);
      sky.bank(1, -4.2, -1.8, 0xFF000000 | shade(b1 & 0xFFFFFF, 0.92F), 0, 11);
      sky.bank(1, -2.2, -1.1, 0xFF000000 | shade(b2 & 0xFFFFFF, 0.9F), 0, 12);
   }

   @Override
   void light(float lit, float sky, Vector3f c) {
      float d = dark(), m = morning();
      if (mood() == GateB3.LATE) {
         d *= 1 - 0.12F * ramp(moodSince(), 0, 200);
      }
      if (red()) {
         c.set((0.80F + 0.26F * lit) * d, (0.52F + 0.34F * lit) * d, (0.50F + 0.30F * lit) * d);
      } else {
         c.set((0.70F + 0.12F * m + 0.34F * lit) * d, (0.76F + 0.06F * m + 0.28F * lit) * d, (0.75F - 0.02F * m + 0.24F * lit) * d);
      }
   }
}
