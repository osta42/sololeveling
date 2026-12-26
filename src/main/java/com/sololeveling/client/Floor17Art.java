package com.sololeveling.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.sololeveling.Floor17Mobs.Cadet;
import com.sololeveling.Floor17Mobs.Ninth;
import com.sololeveling.Floor17Mobs.Page;
import com.sololeveling.Floor17Mobs.Pretender;
import com.sololeveling.Floor17Mobs;
import com.sololeveling.Floor17Room;
import com.sololeveling.Floor17Shapes;
import com.sololeveling.FloorMob;
import com.sololeveling.FloorProp;
import java.util.List;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3f;
import org.joml.Vector3f;

/** The Hall of Heirs alive. Sleeves hang by their own weight, crests open like fans, and grey cloth falls over marble. */
final class Floor17Art extends FloorArt {
   /** 1 while the candles of the court have sunk to a blue point: set by the chain, which knows the moment. */
   private static float hush;
   /** Whose statue is under its cloth: told by the cloths. And where the hall stands. */
   static final boolean[] VEILED = new boolean[8];
   private static double middle;

   // ---------------------------------------------------------------- its air

   @Override
   int fog() {
      return 0x1D1519;
   }

   @Override
   float fogNear() {
      return 70.0F;
   }

   @Override
   float fogFar() {
      return 230.0F;
   }

   @Override
   void light(float lit, float sky, Vector3f colours) {
      colours.set(0.42F + 0.92F * lit, 0.375F + 0.80F * lit, 0.43F + 0.74F * lit);
   }

   // ---------------------------------------------------------------- small helpers

   private static float go(float t, float from, float to, float a, float b) {
      return a + (b - a) * ramp(t, from, to);
   }

   private static float hash(int i, int k) {
      float x = Mth.sin(i * 12.9898F + k * 78.233F) * 43758.547F;
      return x - Mth.floor(x);
   }

   private static void flash(DeepArt.Pose p, float t, float from, float to) {
      if (t < from || t >= to) {
         p.hide("glint");
         return;
      }
      float s = 0.35F + 0.75F * Math.abs(sin((t - from) * 0.75F + 0.5F));
      p.size("glint", s, s, s).turn("glint", 0, 0, t * 9);
   }

   /** Three pieces of a sleeve: {@code pitch} and {@code roll} are how its arm is turned, which it undoes; {@code wide} spreads it like a wing. */
   private static void sleeve(DeepArt.Pose p, String name, float pitch, float roll, float age, float walk, float wide, float lie) {
      float hang = 1 - wide;
      for (int i = 1; i <= 3; i++) {
         float share = i == 1 ? 0.62F : i == 2 ? 0.26F : 0.12F, stir = sin(age * 0.07F + i * 0.9F + roll) * (1.6F + walk * 5);
         p.turn(name + i, -pitch * share * hang + stir + walk * 7 * i * 0.5F + lie * (i == 1 ? 18 : i == 2 ? 46 : 26), 0, -roll * share * hang + stir * 0.6F);
         if (wide > 0) {
            p.size(name + i, 1, 1 + 0.12F * wide, 1 + (i == 1 ? 0.5F : 0.12F) * wide);
         }
      }
   }

   /** Quills q0.. of a crest: {@code open} 0 shut to 1 spread this many degrees each way, laid {@code back}. */
   private static void crest(DeepArt.Pose p, int n, float spread, float back, float age) {
      for (int i = 0; i < n; i++) {
         float k = n == 1 ? 0 : i / (n - 1.0F) * 2 - 1;
         p.turn("q" + i, -back - Math.abs(k) * 6, 0, -k * spread + sin(age * 0.11F + i * 1.7F) * 1.4F);
      }
   }

   // ---------------------------------------------------------------- creatures

   @Override
   void pose(FloorMob mob, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int act, float t, float walk, float step, float dying) {
      age += mob.getId() * 7;
      boolean crowned = mob.flag(Floor17Mobs.CROWN), carries = mob.flag(Floor17Mobs.CARRY);
      if (mob instanceof Page) {
         page(p, age, act, t, walk, step, dying, crowned, carries, mob.flag(Floor17Mobs.LOOT));
      } else if (mob instanceof Cadet) {
         cadet(p, age, act, t, walk, step, dying, crowned);
      } else if (mob instanceof Pretender) {
         pretender(p, age, act, t, walk, step, dying, crowned, Mth.wrapDegrees(mob.yBodyRot - mob.yBodyRotO));
      } else if (mob instanceof Ninth ninth) {
         ninth(p, age, act, t, walk, dying);
         train(ninth, p, partial, act, t, dying);
      }
   }

   static void page(DeepArt.Pose p, float age, int act, float t, float walk, float step, float dying, boolean crowned, boolean carries, boolean loot) {
      if (loot) {
         float s = 1 + 0.12F * sin(age * 0.35F);
         p.size("prize", s, s, s).turn("prize", 0, age * 5, 0);
      } else {
         p.hide("prize");
      }
      if (!crowned && !carries) {
         p.hide("crown");
      }
      float breath = sin(age * 0.09F), pitchR = 6, pitchL = 6, rollR = -8, rollL = 8, foreR = -24, foreL = -24, spread = 10 + 3 * breath, back = 34, wide = 0, eyes = 0, lean = 0, nod = 0, sink = 0;
      flash(p, act == Page.PLUCK ? t : act == Page.FLIT ? t - 5 : act == Page.SNATCH ? t - 3 : -1, 7, 12);
      float blink = age % 73 < 4 ? 1 : 0;
      if (act == FloorMob.SLEEP) {
         // curled up on the step of the throne
         sink = 4.6F;
         lean = 44;
         nod = 30;
         eyes = 1;
         spread = 4;
         back = 62;
         pitchR = pitchL = -46;
      } else if (act == FloorMob.WAKE) {
         float k = 1 - ramp(t, 2, 16);
         sink = 4.6F * k;
         lean = 44 * k;
         nod = 30 * k - 16 * hold(t, 12, 15, 17, 20);
         eyes = t < 6 ? 1 : 0;
         spread = 4 + 26 * hold(t, 8, 12, 16, 20);
         pitchR = pitchL = -46 * k + 6;
      } else if (act == FloorMob.REEL || act == Floor17Mobs.OPEN) {
         // tangled up in its own sleeves
         float k = Math.min(1, t / 5);
         lean = 58 * k;
         sink = 4.4F * k;
         pitchR = -120 * k + 8 * sin(t * 0.7F);
         pitchL = -100 * k - 8 * sin(t * 0.6F);
         rollR = -30 * k;
         rollL = 30 * k;
         nod = -34 * k;
         eyes = 0.6F;
         spread = 26;
         back = 60;
      } else if (act == Page.PLUCK) {
         float k = ramp(t, 0, 9), pull = ramp(t, 12, 15), out = ramp(t, 17, 24);
         pitchR = pitchL = 6 - 92 * k + 70 * pull;
         foreR = foreL = -24 + 20 * k - 74 * pull * (1 - out);
         rollR = -8 + 4 * k;
         rollL = 8 - 4 * k;
         lean = 14 * k - 22 * pull * (1 - out);
         nod = -12 * k;
         spread = 10 + 34 * k * (1 - out);
         back = 34 - 20 * k;
         if (crowned && t > 22) {
            // it has slipped over its eyes, and is pushed up again
            float s = hold(t, 22, 26, 32, 37);
            nod += 20 * s;
            pitchR = pitchL = -110 * s;
            foreR = foreL = -70 * s;
            p.move("crown", 0, 0.32F * s - 0.05F, 0.05F * s).turn("crown", 16 * s, 0, 6 * sin(t * 0.9F) * s);
         }
      } else if (act == Page.FLIT) {
         float k = ramp(t, 0, 12), fly = ramp(t, 17, 21), end = ramp(t, 29, 33);
         wide = k * (1 - end);
         rollR = -8 - 82 * wide;
         rollL = 8 + 82 * wide;
         pitchR = pitchL = 8 * sin(t * 0.8F) * k * (1 - fly);
         foreR = foreL = -24 * (1 - wide);
         lean = -10 * k + 74 * fly * (1 - end);
         nod = -50 * fly * (1 - end);
         spread = 10 + 30 * k;
         p.turn("legL", 50 * fly * (1 - end), 0, 0).turn("legR", 50 * fly * (1 - end), 0, 0);
      } else if (act == Page.SNATCH) {
         // low, from one foot to the other, its eyes on what it wants; then past them with both sleeves out
         float k = ramp(t, 0, 9), dash = ramp(t, 15, 18), out = ramp(t, 24, 32), low = k * (1 - dash), run = dash * (1 - out);
         float sway = sin(t * 0.85F) * low;
         sink = 2.3F * low + 0.8F * run;
         lean = 30 * low + 58 * run;
         nod = -26 * low - 40 * run;
         pitchR = go(low, 0, 1, 6, -62) - 104 * run;
         pitchL = go(low, 0, 1, 6, -62) - 104 * run;
         foreR = foreL = -24 - 56 * low + 16 * run;
         rollR = -8 + 22 * low - 22 * run + 40 * run * ramp(t, 19, 23);
         rollL = 8 - 22 * low + 22 * run - 40 * run * ramp(t, 19, 23);
         spread = 10 + 8 * low + 30 * run;
         back = 34 + 30 * run;
         p.turn("body", 0, 16 * sway, 9 * sway).turn("head", 0, -12 * sway, 0);
         p.turn("legL", 52 * run * sin(t * 1.3F), 0, 0).turn("legR", -52 * run * sin(t * 1.3F), 0, 0).turn("shinL", 26 * run, 0, 0).turn("shinR", 26 * run, 0, 0);
      } else if (act == Floor17Mobs.PRESENT) {
         // down on its knees, its brow to the floor, and what it brings held over its head
         float k = ramp(t, 0, 6) * (1 - ramp(t, 14, 16));
         sink = 4.2F * k;
         lean = 34 * k;
         nod = 34 * k;
         pitchR = pitchL = 6 - 150 * k;
         rollR = -8 + 16 * k;
         rollL = 8 - 16 * k;
         foreR = foreL = -24 + 14 * k;
         spread = 4;
         back = 60;
         p.move("prize", 0, 0.62F * k, 0.24F * k);
      } else if (act == Floor17Mobs.LIFT) {
         // both arms round it, and it is heavy
         float k = ramp(t, 0, 8), up = ramp(t, 18, 29);
         lean = 62 * k * (1 - up) + 6 * sin(t * 0.9F) * k * (1 - up);
         sink = 3 * k * (1 - up);
         pitchR = pitchL = -70 * k;
         rollR = -34 * k;
         rollL = 34 * k;
         nod = -30 * k * (1 - up);
      } else if (act == Floor17Mobs.GIVE) {
         float k = ramp(t, 0, 7);
         sink = 3.6F * k;
         p.turn("legR", 74 * k, 0, 0).turn("shinR", 18 * k, 0, 0).turn("legL", -62 * k, 0, 0).turn("shinL", 62 * k, 0, 0);
         pitchR = pitchL = -150 * k;
         rollR = 6 * k;
         rollL = -6 * k;
         nod = 24 * k;
         spread = 4;
         p.move("crown", 0, 0.5F * k, 0.45F * k);
      } else if (act == Floor17Mobs.DON) {
         float k = hold(t, 0, 6, 11, 18);
         pitchR = pitchL = -160 * k;
         p.move("crown", 0, 0.75F * (1 - ramp(t, 6, 13)), 0);
         spread = 10 + 34 * ramp(t, 11, 16);
      } else {
         float s = sin(step), c = sin(step + 1.6F);
         p.turn("legL", s * 46 * walk, 0, 0).turn("legR", -s * 46 * walk, 0, 0).turn("shinL", Math.max(0, c) * 40 * walk, 0, 0).turn("shinR", Math.max(0, -c) * 40 * walk, 0, 0);
         lean = 20 * walk;
         nod = -14 * walk;
         pitchR += 26 * walk - s * 10 * walk;
         pitchL += 26 * walk + s * 10 * walk;
         p.move("body", 0, Math.abs(c) * 0.05F * walk, 0).move("chest", 0, 0, 0);
         // it never runs straight
         p.turn("body", 0, 0, 13 * walk * sin(age * 0.26F));
         if (carries || loot) {
            pitchR = pitchL = -58;
            foreR = foreL = -30;
            lean += 10;
         }
      }
      if (dying > 0) {
         float k = ramp(dying, 0, 0.35F), gone = 1 - 0.86F * ramp(dying, 0.7F, 1);
         sink = 5 * k;
         lean = 40 * k;
         nod = 36 * k;
         eyes = k;
         pitchR = pitchL = -70 * k;
         rollR = 28 * k;
         rollL = -28 * k;
         foreR = foreL = -40 * k;
         spread = 10 * (1 - k);
         back = 70 * k;
         p.turn("legL", -80 * k, 12 * k, 0).turn("legR", -80 * k, -12 * k, 0).size("root", 1, gone, 1);
      }
      if (sink > 0 && act != Floor17Mobs.GIVE && dying == 0) {
         float k = sink / 4.6F;
         p.turn("legL", -84 * k, 10 * k, 0).turn("legR", -84 * k, -10 * k, 0).turn("shinL", 100 * k, 0, 0).turn("shinR", 100 * k, 0, 0);
      }
      p.move("body", 0, -sink / 16, 0).move("legL", 0, -sink / 16, 0).move("legR", 0, -sink / 16, 0);
      p.turn("body", lean * 0.45F, 0, 0).turn("chest", lean * 0.55F + breath * 1.5F, 0, 0).turn("head", nod - lean * 0.3F, sin(age * 0.045F) * 14 * (1 - walk) * (1 - eyes), sin(age * 0.031F) * 6);
      p.turn("armR", pitchR, 0, rollR).turn("armL", pitchL, 0, rollL).turn("foreR", foreR, 0, 0).turn("foreL", foreL, 0, 0);
      sleeve(p, "slvR", pitchR + foreR + lean, rollR, age, walk, wide, Math.clamp(sink / 4.6F, 0.0F, 1.0F));
      sleeve(p, "slvL", pitchL + foreL + lean, rollL, age + 9, walk, wide, Math.clamp(sink / 4.6F, 0.0F, 1.0F));
      crest(p, 5, spread, back, age);
      float shut = Math.max(eyes, blink);
      p.size("lidL", 1, 0.25F + 1.5F * shut, 1).size("lidR", 1, 0.25F + 1.5F * shut, 1);
      p.turn("tail", 10 * sin(age * 0.08F), 16 * sin(age * 0.06F) + 20 * walk * sin(step), 0);
   }

   static void cadet(DeepArt.Pose p, float age, int act, float t, float walk, float step, float dying, boolean crowned) {
      if (!crowned) {
         p.hide("crown");
      }
      float breath = sin(age * 0.06F), body = 0, chest = 0, neck = 0, head = 0, sink = 0, spread = 9 + 2 * breath, back = 44, wide = 0;
      // the needle points at the floor before it, the left hand is behind the back
      float armX = -10, armY = 0, armZ = -7, foreX = -24, handX = -20, leftX = 44, leftZ = -22, leftF = -62;
      float hipL = 0, hipR = 0, kneeL = 0, kneeR = 0, footL = 0, footR = 0;
      flash(p, act == Cadet.BOW ? t : act == Cadet.AGAIN ? t + 4 : act == Cadet.DESCEND ? t - 6 : act == Cadet.SALUTE ? t - 2 : act == Cadet.TRIPLE ? t < 20 ? t + 2 : t - 30 : -1, 11, 17);
      if (act == FloorMob.SLEEP || act == FloorMob.WAKE) {
         // on the throne: upright, knees together, the blade across them, chin on the breast
         float k = act == FloorMob.SLEEP ? 1 : 1 - ramp(t, 8, 22), up = 1 - k;
         sink = 9.5F * k;
         hipL = hipR = -72 * k;
         kneeL = kneeR = 58 * k;
         footL = footR = 0;
         neck = 26 * k - 18 * hold(t, 8, 12, 18, 26) * (act == FloorMob.WAKE ? 1 : 0);
         head = 22 * k;
         chest = 6 * k + breath * 1.2F * k;
         armX = go(k, 0, 1, armX, -28);
         armZ = go(k, 0, 1, armZ, -10);
         foreX = go(k, 0, 1, foreX, -56);
         armY = 0;
         handX = go(k, 0, 1, handX, -12);
         leftX = go(k, 0, 1, leftX, -26);
         leftZ = go(k, 0, 1, leftZ, 8);
         leftF = go(k, 0, 1, leftF, -40);
         spread = 3 + (act == FloorMob.WAKE ? 34 * hold(t, 12, 15, 20, 26) : 0);
         back = 66 * k + 30 * up;
      } else if (act == FloorMob.REEL) {
         float k = Math.min(1, t / 4);
         body = -14 * k;
         chest = -16 * k + 4 * sin(t * 0.5F);
         neck = -20 * k;
         head = 18 * k;
         armX = -40 * k;
         armZ = -52 * k;
         leftX = -20;
         leftZ = 40 * k;
         leftF = -30;
         hipL = -28 * k;
         hipR = 24 * k;
         kneeL = 20 * k;
         spread = 24;
         back = 60;
      } else if (act == Floor17Mobs.OPEN) {
         // the needle is in the floor, and will not come out
         float k = Math.min(1, t / 4), out = ramp(t, 33, 40), j = k * (1 - out), tug = sin(t * 0.8F) * j;
         body = 34 * j + 5 * tug;
         chest = 24 * j;
         neck = -30 * j + 6 * tug;
         head = -12 * j;
         armX = go(j, 0, 1, armX, -52 - 6 * tug);
         armZ = go(j, 0, 1, armZ, 6);
         foreX = go(j, 0, 1, foreX, -8);
         handX = go(j, 0, 1, handX, 4);
         leftX = go(j, 0, 1, leftX, -60 + 5 * tug);
         leftZ = go(j, 0, 1, leftZ, 34);
         leftF = go(j, 0, 1, leftF, -20);
         hipL = -34 * j;
         kneeL = 30 * j;
         hipR = 26 * j;
         sink = 2.6F * j;
         spread = 9 + 22 * j;
         back = 44 + 14 * j;
      } else if (act == Cadet.BOW || act == Cadet.AGAIN) {
         float a = act == Cadet.BOW ? 18 : 14, bow = hold(t, 0, 7, a - 4, a - 1), thrust = hold(t, a - 2, a, a + 4, a + 10), ready = hold(t, 0, 5, a + 5, a + 10);
         foreX = go(ready, 0, 1, foreX, -14);
         handX = go(ready, 0, 1, handX, 14);
         body = 38 * bow + 22 * thrust;
         chest = 24 * bow + 8 * thrust;
         neck = 8 * bow - 26 * thrust;
         head = 16 * bow - 4 * thrust;
         // blade back, then all of him behind it
         armX = armX + 78 * bow - 76 * thrust;
         armZ = armZ - 10 * bow + 8 * thrust;
         foreX = foreX + 4 * bow + 8 * thrust;
         handX = handX - 6 * bow - 26 * thrust;
         hipL = -14 * bow - 58 * thrust;
         kneeL = 10 * bow + 32 * thrust;
         footL = 20 * thrust;
         hipR = 10 * bow + 46 * thrust;
         kneeR = -8 * thrust;
         sink = 1.4F * bow + 4.6F * thrust;
         spread = 9 + 30 * bow * ramp(t, 4, 9) + 16 * thrust;
         back = 44 - 16 * bow;
      } else if (act == Cadet.SALUTE) {
         // the blade to the brow, swept down and out, drawn back; and then he is where the hunter was
         float up = hold(t, 0, 6, 10, 14), nod = hold(t, 5, 8, 10, 13), sweep = hold(t, 10, 13, 14, 17), coil = hold(t, 13, 17, 18, 20), thrust = hold(t, 18, 20, 27, 38);
         armX = armX - 54 * up - 20 * sweep + 82 * coil - 76 * thrust;
         armZ = armZ + 27 * up - 64 * sweep - 8 * coil + 8 * thrust;
         foreX = foreX - 68 * up + 10 * sweep + 6 * coil + 20 * thrust;
         handX = handX - 2 * up + 30 * sweep + 20 * coil + 8 * thrust;
         body = 26 * coil + 34 * thrust;
         chest = -7 * up + 16 * coil + 12 * thrust;
         neck = 12 * nod - 34 * thrust;
         head = 16 * nod - 10 * thrust;
         // the other hand flies up behind him, as a fencer's does
         leftX = go(thrust, 0, 1, leftX, 74);
         leftZ = go(thrust, 0, 1, leftZ, 30);
         leftF = go(thrust, 0, 1, leftF, -34);
         hipL = -22 * coil - 72 * thrust;
         kneeL = 34 * coil + 30 * thrust;
         footL = 26 * thrust;
         hipR = 12 * coil + 62 * thrust;
         kneeR = 14 * coil - 6 * thrust;
         sink = 2.6F * coil + 6.2F * thrust;
         spread = 9 + 26 * up + 30 * thrust;
         back = 44 - 26 * up + 14 * thrust;
      } else if (act == Cadet.TRIPLE) {
         // across, back again, and then the blade goes up and stays there
         float w1 = hold(t, 0, 9, 14, 16), c1 = hold(t, 14, 16, 21, 25), c2 = hold(t, 25, 27, 31, 37), high = hold(t, 31, 39, 48, 50), down = hold(t, 48, 50, 55, 64), ready = hold(t, 0, 7, 55, 64);
         float still = high * (1 - ramp(t, 47, 49)), twist = -40 * w1 + 44 * c1 - 40 * c2 - 14 * high + 10 * down;
         armX = go(ready, 0, 1, armX, -66) - 104 * high + 10 * down;
         armZ = go(ready, 0, 1, armZ, 0) - 60 * w1 + 36 * c1 - 58 * c2 + 10 * high + 8 * down;
         foreX = go(ready, 0, 1, foreX, -8) - 26 * w1 - 34 * high;
         handX = go(ready, 0, 1, handX, 0) - 16 * high - 14 * down;
         leftX = go(ready, 0, 1, leftX, 30) + 16 * high;
         body = 8 * w1 + 14 * c1 + 14 * c2 - 6 * high + 40 * down;
         chest = 6 * c1 + 6 * c2 - 10 * high + 18 * down;
         neck = -8 * c1 - 8 * c2 + 8 * high - 30 * down;
         head = 0.4F * sin(t * 2.1F) * still;
         hipL = -20 * w1 - 40 * c1 + 24 * c2 - 14 * high - 56 * down;
         kneeL = 18 * w1 + 26 * c1 + 10 * c2 + 40 * down;
         hipR = 14 * w1 + 28 * c1 - 38 * c2 + 12 * high + 40 * down;
         kneeR = 8 * c1 + 26 * c2;
         sink = 1.2F * w1 + 2.6F * c1 + 2.6F * c2 + 5.4F * down;
         spread = 9 + 14 * (c1 + c2) + 38 * high + 10 * down;
         back = 44 - 32 * high;
         p.turn("body", 0, twist * 0.4F, 0).turn("chest", 0, twist * 0.6F, 0).turn("neck", 0, -twist * 0.6F, 0);
      } else if (act == Cadet.GUARD) {
         float k = ramp(t, 2, 11) * (1 - ramp(t, 48, 52));
         // the blade stands before the face, and the face behind it does not open its eyes
         armX = go(k, 0, 1, armX, -64);
         armZ = go(k, 0, 1, armZ, 20);
         foreX = go(k, 0, 1, foreX, -92);
         handX = go(k, 0, 1, handX, -22);
         chest = -5 * k;
         spread = 9 + 34 * k;
         back = 44 - 34 * k;
         p.turn("handR", 0, 0, 2 * sin(age * 0.5F) * k);
      } else if (act == Cadet.RIPOSTE) {
         float k = hold(t, 0, 2, 6, 14);
         armX = -84 * k;
         armZ = 6 * k;
         foreX = -6 * k - 14 * (1 - k);
         handX = -4 * k;
         body = 20 * k;
         chest = 14 * k;
         neck = -22 * k;
         hipL = -44 * k;
         kneeL = 26 * k;
         hipR = 32 * k;
         sink = 3 * k;
         spread = 40;
         back = 20;
      } else if (act == Cadet.DESCEND) {
         float leap = hold(t, 0, 3, 8, 12), sit = ramp(t, 10, 14) * (1 - ramp(t, 23, 26)), fly = ramp(t, 23, 27) * (1 - ramp(t, 38, 42)), land = hold(t, 38, 41, 44, 50);
         wide = Math.max(ramp(t, 9, 16) * (1 - ramp(t, 39, 44)), 0.6F * leap);
         armX = go(wide, 0, 1, armX, -8);
         armZ = go(wide, 0, 1, armZ, -86 + 6 * sin(t * 0.35F));
         leftX = go(wide, 0, 1, leftX, -8);
         leftZ = go(wide, 0, 1, leftZ, 86 - 6 * sin(t * 0.35F));
         leftF = go(wide, 0, 1, leftF, -6);
         foreX = go(wide, 0, 1, foreX, -4);
         handX = go(wide, 0, 1, handX, 0);
         body = -16 * leap + 10 * sit + 66 * fly + 26 * land;
         neck = -34 * fly - 8 * sit;
         head = -22 * fly;
         hipL = -40 * leap - 26 * sit + 26 * fly - 50 * land;
         hipR = -20 * leap - 26 * sit + 34 * fly + 20 * land;
         kneeL = 50 * leap + 34 * sit + 30 * land;
         kneeR = 60 * leap + 34 * sit;
         sink = 3 * sit + 4 * land;
         spread = 9 + 36 * wide;
         back = 44 - 30 * sit;
      } else if (act == Floor17Mobs.LIFT) {
         float k = ramp(t, 0, 9), up = ramp(t, 20, 29), j = k * (1 - up);
         body = 56 * j;
         chest = 30 * j;
         neck = -20 * j;
         armX = go(k, 0, 1, armX, -50 - 90 * up);
         leftX = go(k, 0, 1, leftX, -50 - 90 * up);
         leftZ = go(k, 0, 1, leftZ, 8);
         leftF = go(k, 0, 1, leftF, -14);
         hipL = -44 * j;
         kneeL = 40 * j;
         hipR = 20 * j;
         sink = 4 * j;
      } else if (act == Floor17Mobs.DON) {
         // the head bends to it, then rises, and the crest snaps open
         float k = hold(t, 0, 5, 8, 13);
         neck = 30 * k;
         head = 14 * k;
         armX = go(k, 0, 1, armX, -140);
         foreX = go(k, 0, 1, foreX, -60);
         leftX = go(k, 0, 1, leftX, -140);
         leftZ = go(k, 0, 1, leftZ, 4);
         p.move("crown", 0, 0.6F * (1 - ramp(t, 4, 9)), 0);
         spread = 9 + 40 * hold(t, 11, 13, 15, 18);
         back = 44 - 34 * hold(t, 11, 13, 15, 18);
      } else {
         float s = sin(step), c = sin(step + 1.4F);
         hipL = s * 34 * walk;
         hipR = -s * 34 * walk;
         kneeL = Math.max(0, c) * 46 * walk;
         kneeR = Math.max(0, -c) * 46 * walk;
         footL = -hipL * 0.4F - kneeL * 0.4F;
         footR = -hipR * 0.4F - kneeR * 0.4F;
         sink = 0.5F * walk * Math.abs(s);
         body = 5 * walk;
         // the head stays level, as a heron's does
         neck = -5 * walk + 2 * breath;
         chest = breath;
         p.turn("body", 0, s * 5 * walk, 0).turn("chest", 0, -s * 5 * walk, 0);
      }
      float scale = 1;
      if (dying > 0) {
         float stand = ramp(dying, 0, 0.18F), kneel = ramp(dying, 0.22F, 0.5F), bend = ramp(dying, 0.46F, 0.68F);
         sink = 9.4F * kneel;
         hipL = -78 * kneel;
         kneeL = 84 * kneel;
         hipR = 6 * kneel;
         kneeR = 74 * kneel;
         footR = -20 * kneel;
         neck = 40 * bend;
         head = 26 * bend;
         chest = 10 * bend;
         armX = -10 + 8 * stand;
         armZ = -7 - 14 * kneel;
         foreX = -14 * (1 - stand) - 30 * kneel;
         handX = -20 - 30 * kneel;
         leftX = 44 * (1 - kneel);
         leftZ = -22 * (1 - kneel);
         leftF = -62 * (1 - kneel) - 20 * kneel;
         spread = 4;
         back = 70;
         // turns to leaf from the feet up: what is left grows thin
         scale = 1 - 0.8F * ramp(dying, 0.8F, 1);
         p.size("root", scale, 1 - 0.3F * ramp(dying, 0.8F, 1), scale);
      }
      p.move("body", 0, -sink / 16, 0).move("legL", 0, -sink / 16, 0).move("legR", 0, -sink / 16, 0);
      p.turn("body", body, 0, 0).turn("chest", chest, 0, 0).turn("neck", neck, 0, 0).turn("head", head, sin(age * 0.03F) * 4, 0);
      p.turn("armR", armX, armY, armZ).turn("foreR", foreX, 0, 0).turn("handR", handX, 0, 0);
      p.turn("armL", leftX, 0, leftZ).turn("foreL", leftF, 0, 0);
      p.turn("legL", hipL, 0, 2).turn("legR", hipR, 0, -2).turn("shinL", kneeL, 0, 0).turn("shinR", kneeR, 0, 0).turn("footL", footL, 0, 0).turn("footR", footR, 0, 0);
      sleeve(p, "slvR", armX + foreX + body + chest, armZ, age, walk, wide, 0);
      sleeve(p, "slvL", leftX + leftF + body + chest, leftZ, age + 11, walk, wide, 0);
      crest(p, 5, spread, back, age);
      float fold = Math.min(70, body + (act == FloorMob.SLEEP ? 0 : 0));
      p.turn("coatM", -fold * 0.8F + 10 * walk + 3 * sin(age * 0.05F), 0, 0).turn("coatL", -fold * 0.6F + 6 * walk + 3 * sin(age * 0.05F + 1), 0, 3 + 4 * walk).turn("coatR", -fold * 0.6F + 6 * walk + 3 * sin(age * 0.05F + 2), 0, -3 - 4 * walk);
      if (act == FloorMob.SLEEP || act == FloorMob.WAKE && t < 12 || dying > 0.4F) {
         // the skirts lie behind him on the seat
         p.turn("coatM", 58, 0, 0).turn("coatL", 40, 0, 14).turn("coatR", 40, 0, -14);
      }
   }

   /** Tilts a bone outward about the edge it hangs from, which looks along {@code angle}. */
   private static void tilt(DeepArt.Pose p, String bone, float angle, float degrees) {
      float rad = Mth.DEG_TO_RAD;
      Matrix3f m = new Matrix3f().rotateY(angle).rotateX(-degrees * rad).rotateY(-angle);
      p.turn(bone, (float)Math.asin(Math.clamp(-m.m21, -1.0F, 1.0F)) / rad, (float)Math.atan2(m.m20, m.m22) / rad, (float)Math.atan2(m.m01, m.m11) / rad);
   }

   static void pretender(DeepArt.Pose p, float age, int act, float t, float walk, float step, float dying, boolean crowned, float turning) {
      if (!crowned) {
         p.hide("crown");
      }
      float breath = sin(age * 0.05F), sink = 0, flat = 0, spin = 0, lean = 3 * breath, spread = 5 + 1.5F * breath, back = 58, n1 = -6, n2 = -10, n3 = 12, head = 6, jaw = 0, wide = 0;
      // arms folded before the breast
      float arm = -34, roll = 16, fore = -74, armL = -30, rollL = -16, foreL = -80, sit = 0;
      p.hide("legs");
      flash(p, act == Pretender.FAN ? t - 4 : act == Pretender.WALTZ ? t - 9 : act == Pretender.ASK ? t - 6 : -1, 9, 15);
      if (act == FloorMob.SLEEP || act == FloorMob.WAKE) {
         // the bell is let down round the seat, the neck laid back over one shoulder like a swan's
         float k = act == FloorMob.SLEEP ? 1 : 1 - ramp(t, 8, 30);
         sit = k;
         n1 = go(k, 0, 1, n1, 40);
         n2 = go(k, 0, 1, n2, 66);
         n3 = go(k, 0, 1, n3, 50);
         head = go(k, 0, 1, head, 20);
         spread = 3 + (act == FloorMob.WAKE ? 17 * hold(t, 20, 23, 29, 34) : 0);
         back = 74 * k + 40 * (1 - k);
      } else if (act == FloorMob.REEL || act == Floor17Mobs.OPEN) {
         // dizzy: the gown still turns, the head does not know where to
         float k = Math.min(1, t / 5), out = 1 - ramp(t, 34, 40);
         spin = 210 * (1 - (float)Math.exp(-t / 9));
         lean = 16 * k * out * sin(t * 0.28F);
         p.turn("body", 0, 0, 14 * k * out * sin(t * 0.21F + 1));
         n1 = -20 * k * out;
         n2 = 24 * k * out * sin(t * 0.3F);
         head = 24 * k * out;
         arm = armL = -10;
         roll = -46 * k * out;
         rollL = 46 * k * out;
         fore = foreL = -30;
         spread = 13;
      } else if (act == Pretender.FAN) {
         float k = ramp(t, 0, 6), snap = ramp(t, 6, 8), shot = ramp(t, 19, 21), out = ramp(t, 28, 38);
         n1 = go(k, 0, 1, n1, -34) + 64 * shot * (1 - out) + 28 * shot * out;
         n2 = go(k, 0, 1, n2, -34) + 40 * shot * (1 - out) + 24 * shot * out;
         n3 = go(k, 0, 1, n3, 46) - 34 * shot * (1 - out);
         head = 14 * k;
         spread = 5 + 14 * snap * (1 - out) + 1.2F * sin(t * 2.6F) * snap * (1 - shot);
         back = 58 - 52 * snap * (1 - out) + 30 * shot * (1 - out);
         roll = 16 - 60 * snap * (1 - out);
         rollL = -16 + 60 * snap * (1 - out);
         fore = -74 + 40 * snap * (1 - out);
         foreL = -80 + 40 * snap * (1 - out);
         flat = 6 * snap * (1 - out);
      } else if (act == Pretender.WALTZ) {
         float k = ramp(t, 0, 14), go = ramp(t, 23, 26), out = ramp(t, 40, 52), j = k * (1 - out);
         // arms open as for a partner
         arm = go(j, 0, 1, arm, -76);
         roll = go(j, 0, 1, roll, -40);
         fore = go(j, 0, 1, fore, -26);
         armL = go(j, 0, 1, armL, -40);
         rollL = go(j, 0, 1, rollL, 62);
         foreL = go(j, 0, 1, foreL, -44);
         spin = 720 * ramp(t, 24, 46);
         flat = 14 * hold(t, 24, 29, 40, 48);
         lean = -8 * j + 14 * go * (1 - out);
         n1 = -14 * j;
         head = 10 * j;
         p.turn("body", 0, 0, 10 * j);
         spread = 5 + 9 * j;
         back = 58 - 20 * j;
         wide = 0.3F * j;
      } else if (act == Pretender.ASK) {
         // one long hand held out, palm up, the other behind its back: may I
         float j = ramp(t, 0, 12) * (1 - ramp(t, 27, 36)), close = hold(t, 20, 22, 26, 32);
         arm = go(j, 0, 1, arm, -80) + 14 * close;
         roll = go(j, 0, 1, roll, 4);
         fore = go(j, 0, 1, fore, -10) - 58 * close;
         armL = go(j, 0, 1, armL, 40);
         rollL = go(j, 0, 1, rollL, -10);
         foreL = go(j, 0, 1, foreL, -72);
         lean = 16 * j + 8 * hold(t, 18, 21, 24, 32);
         n1 = go(j, 0, 1, n1, 26);
         n2 = go(j, 0, 1, n2, 18);
         n3 = go(j, 0, 1, n3, -18);
         head = 6 + 18 * hold(t, 3, 8, 12, 17);
         sink = 3 * j;
         flat = 5 * j;
         spread = 5 + 8 * j;
         back = 58 - 24 * j;
         p.turn("handR", -30 * j + 74 * close, 70 * j, 0);
      } else if (act == Pretender.SPIN) {
         // the whole creature turns; it leans away from whom it holds, and the gown stands out like a wheel
         float k = ramp(t, 0, 6), fast = ramp(t, 4, 30), loose = ramp(t, 39, 42), out = ramp(t, 46, 54), j = k * (1 - out);
         arm = go(j, 0, 1, arm, -84) + 20 * loose * (1 - out);
         roll = go(j, 0, 1, roll, 0) - 66 * loose * (1 - out);
         fore = go(j, 0, 1, fore, -8);
         armL = go(j, 0, 1, armL, -36);
         rollL = go(j, 0, 1, rollL, 84);
         foreL = go(j, 0, 1, foreL, -12);
         lean = -18 * fast * (1 - loose) + 20 * loose * (1 - out);
         n1 = go(j, 0, 1, n1, -24) + 30 * loose * (1 - out);
         n2 = go(j, 0, 1, n2, -14);
         n3 = go(j, 0, 1, n3, 30);
         head = 10 * j;
         flat = 24 * fast * (1 - out);
         spread = 5 + 13 * j;
         back = 58 - 30 * j;
         wide = 0.7F * fast * (1 - out);
         p.turn("body", 0, 0, 7 * j).turn("handR", go(loose, 0, 1, 44, -20) * j, 70 * j, 0);
      } else if (act == Pretender.CURTSEY) {
         float down = ramp(t, 0, 24), hit = ramp(t, 26, 28), up = ramp(t, 70, 78), j = down * (1 - up);
         sink = 25 * j;
         // the hem runs out as far as the ring on the floor
         float hem = 1 + (0.4F * down + 0.3F * hit) * (1 - up);
         p.size("hips", hem, 1, hem);
         flat = (54 * down + 14 * hit) * (1 - up);
         lean = 26 * j - 12 * hit * (1 - up);
         n1 = go(j, 0, 1, n1, 34);
         n2 = go(j, 0, 1, n2, 30);
         n3 = go(j, 0, 1, n3, 24);
         head = 30 * j;
         arm = go(j, 0, 1, arm, 10);
         armL = go(j, 0, 1, armL, 10);
         roll = go(j, 0, 1, roll, -74);
         rollL = go(j, 0, 1, rollL, 74);
         fore = go(j, 0, 1, fore, -16);
         foreL = go(j, 0, 1, foreL, -16);
         wide = 0.6F * j;
         spread = 5 + 15 * down * (1 - up);
         back = 58 - 30 * down * (1 - up);
      } else if (act == Floor17Mobs.LIFT) {
         float k = ramp(t, 0, 10), up = ramp(t, 20, 29), j = k * (1 - up);
         sink = 14 * j;
         flat = 26 * j;
         lean = 36 * j;
         n1 = 50 * j;
         n2 = 40 * j;
         arm = armL = go(k, 0, 1, -30, -80);
         roll = rollL = 0;
         fore = foreL = go(k, 0, 1, -74, -10 - 80 * up);
      } else if (act == Floor17Mobs.DON) {
         float k = hold(t, 0, 5, 8, 13), s = hold(t, 11, 13, 15, 18);
         n1 = 40 * k;
         n2 = 30 * k;
         head = 16 * k;
         p.move("crown", 0, 0.8F * (1 - ramp(t, 4, 9)), 0);
         spread = 5 + 13 * s;
         back = 58 - 46 * s;
      } else {
         // a step to this side, a step to that, one sleeve lifted
         float sway = sin(age * 0.0873F) * walk, a = Math.max(0, sway), b = Math.max(0, -sway);
         lean = 7 * walk + 2 * breath;
         p.turn("body", 0, 0, 11 * sway).turn("hips", 0, 0, -5 * sway);
         arm = go(a, 0, 1, arm, -40);
         roll = go(a, 0, 1, roll, -58);
         fore = go(a, 0, 1, fore, -30);
         armL = go(b, 0, 1, armL, -40);
         rollL = go(b, 0, 1, rollL, 58);
         foreL = go(b, 0, 1, foreL, -30);
         spin = 0;
         n1 += 4 * sin(age * 0.05F + 1);
         n3 += -4 * walk;
         flat = 3 * walk;
      }
      float root = 1;
      if (dying > 0) {
         float down = ramp(dying, 0, 0.4F), last = ramp(dying, 0.62F, 0.85F);
         sink = 30 * down;
         flat = 60 * down;
         lean = 30 * down + 40 * last;
         n1 = 20 * down + 40 * last;
         n2 = 20 * down + 30 * last;
         n3 = 10 * down + 20 * last;
         head = 24 * down;
         arm = armL = 10 * down;
         roll = -80 * down;
         rollL = 80 * down;
         fore = foreL = -10 * down;
         spread = 16 * down * (1 - last);
         back = 30 + 40 * last;
         root = 1 - 0.75F * ramp(dying, 0.86F, 1);
         p.size("root", 1, root, 1);
      }
      for (int g = 0; g < Floor17Shapes.GORES; g++) {
         float a = Mth.TWO_PI * (g + 0.5F) / Floor17Shapes.GORES, wave = (1.5F + 4 * walk) * sin(age * 0.09F + g * 1.9F);
         // one rib after another when it dies
         float f = dying > 0 ? 62 * ramp(dying, 0.05F * g, 0.05F * g + 0.14F) : flat;
         float out = f * 0.9F + wave * 0.5F - turning * 0.3F, low = f * 0.35F + wave + (sit > 0 ? 0 : 0);
         if (sit > 0) {
            // over the front of the seat and down
            out = go(sit, 0, 1, out, 24);
            low = go(sit, 0, 1, low, -34);
         }
         tilt(p, "g" + g, a, out);
         tilt(p, "h" + g, a, low);
      }
      if (sink > 6 || dying > 0) {
         p.mode("legs", 0).size("legs", 1, Math.max(0.12F, 1 - sink / 34), 1);
      }
      float drop = -(sink + 15 * sit) / 16;
      p.move("hips", 0, drop, 0).move("body", 0, drop, 0).move("legs", 0, drop, 0);
      p.turn("hips", 0, spin, 0).turn("body", lean, spin * (act == Pretender.WALTZ ? 1 : 0), 0);
      p.turn("n1", n1, 0, sit * 26).turn("n2", n2, 0, sit * 30).turn("n3", n3, 0, 0).turn("head", head, sin(age * 0.037F) * 7 * (1 - sit), 0).turn("jaw", jaw + (act == Pretender.FAN ? 22 * hold(t, 18, 20, 24, 30) : 0), 0, 0);
      p.turn("armR", arm, 0, roll).turn("foreR", fore, 0, roll > 0 ? 30 : 0).turn("armL", armL, 0, rollL).turn("foreL", foreL, 0, rollL < 0 ? -30 : 0);
      sleeve(p, "slvR", arm + fore + lean, roll, age, walk, wide, 0);
      sleeve(p, "slvL", armL + foreL + lean, rollL, age + 13, walk, wide, 0);
      crest(p, 9, spread * 4, back, age);
   }

   static void ninth(DeepArt.Pose p, float age, int act, float t, float walk, float dying) {
      float breath = sin(age * 0.045F), body = 0, belly = 4, chest = 2 * breath, neck = -4, neck2 = 6, head = 4, spread = 8 + breath, back = 52, turn = 0;
      float armR = -8, rollR = -10, foreR = -40, handR = 0, finR = 14, armL = -8, rollL = 10, foreL = -40, handL = 0, finL = 14, down = 0;
      flash(p, act == Ninth.HAND ? t : act == Ninth.THROW ? t - 5 : -1, 11, 17);
      // his own crown: gathered out of the train, thrown, caught, and put back where it came from
      float made = act == Ninth.THROW ? t < 24 ? ramp(t, 5, 13) : t < 60 ? 0 : 1 - ramp(t, 64, 71) : 0;
      if (made <= 0.02F || dying > 0) {
         p.hide("wreath");
      } else {
         p.size("wreath", made, made, made);
      }
      if (act == FloorMob.SLEEP || act == FloorMob.WAKE && t < 50) {
         // a carved garland
         down = act == FloorMob.SLEEP ? 1 : 1 - ramp(t, 30, 49);
         spread = 2;
         back = 80;
         armR = armL = go(down, 0, 1, -8, 14);
         rollR = -10 * (1 - down);
         rollL = 10 * (1 - down);
         foreR = foreL = -40 * (1 - down);
      } else if (act == FloorMob.WAKE) {
         float bow = hold(t, 54, 72, 94, 106), look = ramp(t, 98, 106);
         belly = 4 + 40 * bow;
         chest = 24 * bow;
         neck = -4 + 46 * bow - 26 * look;
         neck2 = 6 + 40 * bow;
         head = 4 + 22 * bow - 8 * look;
         // one human hand points up the steps
         armL = -8 - 30 * bow;
         rollL = 10 + 66 * bow;
         foreL = -40 + 30 * bow;
         finL = 14 - 10 * bow;
         armR = -8 - 34 * bow;
         rollR = -10 + 30 * bow;
         foreR = -40 - 40 * bow;
         finR = 14 + 66 * look;
         spread = 8 + 18 * bow;
         back = 52 - 20 * bow;
      } else if (act == FloorMob.REEL || act == Floor17Mobs.OPEN) {
         float k = Math.min(1, t / 5);
         belly = -16 * k;
         chest = -14 * k + 3 * sin(t * 0.5F);
         neck = -26 * k;
         head = 26 * k;
         armR = -30 * k;
         rollR = -62 * k;
         armL = -30 * k;
         rollL = 50 * k;
         foreR = foreL = -30;
         spread = 20;
         back = 66;
      } else if (act == Ninth.HAND) {
         // open, palm to the hunter; then it falls
         float up = ramp(t, 0, 10), blow = ramp(t, 16, 19), out = ramp(t, 24, 34);
         armR = go(up, 0, 1, -8, -138) + 92 * blow * (1 - out) + 130 * out;
         rollR = go(up, 0, 1, -10, -24) + 34 * blow * (1 - out) + 14 * out;
         foreR = go(up, 0, 1, -40, -26) + 20 * blow * (1 - out) - 14 * out;
         handR = -44 * up + 80 * blow * (1 - out) + 44 * out;
         finR = go(up, 0, 1, 14, -8) + 22 * out;
         belly = 4 - 10 * up + 40 * blow * (1 - out) + 10 * out;
         chest = -8 * up + 22 * blow * (1 - out) + 8 * out;
         turn = -16 * up + 44 * blow * (1 - out) + 16 * out;
         neck2 = 6 - 10 * blow * (1 - out);
         spread = 8 + 14 * up * (1 - out);
         back = 52 - 26 * up * (1 - out);
      } else if (act == Ninth.THROW) {
         float gather = hold(t, 0, 6, 9, 14), draw = hold(t, 9, 19, 22, 25), fling = hold(t, 22, 25, 31, 40), wait = hold(t, 33, 44, 57, 61), caught = hold(t, 58, 61, 64, 72);
         armR = -8 + 46 * gather - 54 * draw - 80 * fling - 90 * wait - 30 * caught;
         rollR = -10 - 12 * gather - 72 * draw + 38 * fling - 14 * wait - 40 * caught;
         foreR = -40 + 30 * gather - 12 * draw + 34 * fling + 26 * wait - 20 * caught;
         handR = 20 * draw - 34 * fling - 20 * wait + 24 * caught;
         finR = 14 + 40 * Math.max(Math.max(gather, draw), caught) - 22 * Math.max(fling, wait);
         turn = -26 * gather - 52 * draw + 58 * fling - 10 * wait - 34 * caught;
         belly = 4 + 12 * gather - 8 * draw + 18 * fling - 4 * wait - 8 * caught;
         chest = 10 * gather - 10 * draw + 14 * fling;
         neck = -4 + 8 * gather - 6 * wait;
         head = 4 - 8 * wait;
         armL = -8 - 40 * draw + 30 * fling;
         rollL = 10 + 34 * draw + 20 * fling;
         spread = 8 + 18 * Math.max(draw, wait);
         back = 52 - 26 * draw;
      } else if (act == Ninth.ORDER) {
         // both hands rise and part: you there, and you there. Then a nod
         float lift = hold(t, 0, 7, 10, 15), part = hold(t, 9, 14, 31, 40), nod = hold(t, 27, 30, 32, 38);
         armR = -8 - 96 * lift - 34 * part;
         armL = -8 - 96 * lift - 34 * part;
         rollR = -10 + 8 * lift - 66 * part;
         rollL = 10 - 8 * lift + 66 * part;
         foreR = foreL = -40 - 20 * lift + 34 * part;
         finR = finL = 14 - 18 * part;
         belly = 4 - 8 * lift - 4 * part + 8 * nod;
         chest = -8 * Math.max(lift, part);
         neck = -4 - 8 * part + 22 * nod;
         head = 4 + 14 * nod;
         spread = 8 + 22 * Math.max(lift, part);
         back = 52 - 36 * Math.max(lift, part);
      } else if (act == Ninth.GILDING) {
         float in = ramp(t, 0, 22) * (1 - ramp(t, 26, 28)), breathOut = hold(t, 26, 28, 38, 46);
         belly = 4 - 18 * in + 22 * breathOut;
         chest = -16 * in + 16 * breathOut;
         neck = -4 - 26 * in + 20 * breathOut;
         neck2 = 6 - 8 * in + 8 * breathOut;
         head = 4 + 24 * in - 14 * breathOut;
         armR = armL = -8 + 26 * in - 40 * breathOut;
         rollR = -10 - 50 * in - 30 * breathOut;
         rollL = 10 + 50 * in + 30 * breathOut;
         spread = 8 + 20 * Math.max(in, breathOut);
         back = 52 - 40 * Math.max(in, breathOut);
         float s = 1 + 0.12F * in;
         p.size("chest", s, 1, s);
      } else if (act == Ninth.AUDIENCE) {
         float k = ramp(t, 0, 14), pull = hold(t, 33, 38, 44, 50), held = hold(t, 44, 50, 84, 92);
         // both hands open, as for an audience; then he is held by his own train
         armR = -8 - 50 * k + 40 * pull;
         armL = -8 - 50 * k + 40 * pull;
         rollR = -10 - 46 * k + 40 * pull;
         rollL = 10 + 46 * k - 40 * pull;
         foreR = foreL = -40 + 26 * k - 50 * pull;
         finR = finL = 14 - 10 * k + 70 * pull;
         belly = 4 - 8 * k + 30 * pull - 18 * held;
         neck = -4 + 10 * k - 26 * held;
         turn = held * 16 * sin(t * 0.55F);
         spread = 8 + 18 * k;
         back = 52 - 24 * k + 20 * held;
      } else if (act == Ninth.REACH) {
         // very slowly; at a finger's breadth it is drawn up again
         float up = ramp(t, 12, 60), look = ramp(t, 64, 72) * (1 - ramp(t, 82, 90)), off = ramp(t, 76, 90);
         armR = -8 - 166 * up * (1 - off);
         rollR = -10 + 6 * up;
         foreR = -40 + 38 * up * (1 - off);
         handR = 6 * up;
         finR = 14 - 12 * up + 30 * look;
         neck = -4 - 30 * Math.max(up * (1 - off), look);
         head = 4 - 26 * Math.max(up * (1 - off), look);
         belly = 4 - 8 * up * (1 - off);
         chest = -10 * up * (1 - off);
         turn = 12 * up * (1 - off);
         armL = -8 - 10 * up;
         spread = 8 + 10 * up * (1 - off);
      } else {
         belly = 4 + 8 * walk;
         neck = -4 - 6 * walk;
         turn = 4 * walk * sin(age * 0.16F);
         armR += 4 * breath;
         armL += 4 * sin(age * 0.045F + 1.4F);
      }
      if (dying > 0) {
         // he lies down along the flight; one hand opens, and there is nothing in it
         down = 0.96F * ramp(dying, 0.05F, 0.5F);
         armR = -150 * ramp(dying, 0.1F, 0.55F);
         rollR = -6;
         foreR = -10;
         handR = 0;
         finR = 60 - 66 * ramp(dying, 0.62F, 0.8F);
         armL = 10;
         rollL = 24;
         foreL = -20;
         spread = 14 * (1 - ramp(dying, 0.3F, 0.7F));
         back = 60;
      }
      if (down > 0) {
         // flat along the floor, the face down
         p.turn("body", 80 * down, 0, 0).move("body", 0, -0.05F * down, 0.2F * down);
         belly = belly * (1 - down) + 8 * down;
         chest = chest * (1 - down) + 2 * down;
         neck = neck * (1 - down) - 6 * down;
         neck2 = neck2 * (1 - down) - 4 * down;
         head = head * (1 - down) - 8 * down;
      }
      p.turn("body", body, 0, 0).turn("belly", belly, turn * 0.5F, 0).turn("chest", chest, turn * 0.5F, 0).turn("neck", neck, 0, 0).turn("neck2", neck2, 0, 0).turn("head", head, sin(age * 0.028F) * 5 * (1 - down), 0);
      p.turn("armR", armR, 0, rollR).turn("foreR", foreR, 0, 0).turn("handR", handR, 0, 0).turn("finR", -finR, 0, 0);
      p.turn("armL", armL, 0, rollL).turn("foreL", foreL, 0, 0).turn("handL", handL, 0, 0).turn("finL", -finL, 0, 0);
      float tilt = belly + chest + 80 * down;
      sleeve(p, "slvR", armR + foreR + tilt, rollR, age, walk, 0, down);
      sleeve(p, "slvL", armL + foreL + tilt, rollL, age + 7, walk, 0, down);
      crest(p, 7, spread * 1.5F, back, age);
   }

   // ---------------------------------------------------------------- the train

   /** The garland's way: round the foot of the flight and of the last plinth, in the floor's own places, from his head backwards. */
   private static final double[][] LOOP = {{4.8, -62.6}, {3.6, -61.6}, {0, -60.9}, {-3.6, -61.6}, {-4.9, -64}, {-5.1, -73}, {-7.4, -77.4}, {-9.4, -84}, {-7.4, -90}, {0, -93}, {7.4, -90}, {9.4, -84}, {7.4, -77.4}, {5.1, -73}, {4.9, -65.5}};
   private static final double ROUND = along(LOOP, true);

   private static double along(double[][] p, boolean closed) {
      double l = 0;
      for (int i = 0; i + (closed ? 0 : 1) < p.length; i++) {
         double[] a = p[i], b = p[(i + 1) % p.length];
         l += Math.hypot(b[0] - a[0], b[1] - a[1]);
      }
      return l;
   }

   /** A place on the loop this far back from its start: x and z. */
   static double[] loop(double far) {
      far = (far % ROUND + ROUND) % ROUND;
      for (int i = 0; i < LOOP.length; i++) {
         double[] a = LOOP[i], b = LOOP[(i + 1) % LOOP.length];
         double l = Math.hypot(b[0] - a[0], b[1] - a[1]);
         if (far <= l) {
            return new double[] {a[0] + (b[0] - a[0]) * far / l, a[1] + (b[1] - a[1]) * far / l};
         }
         far -= l;
      }
      return LOOP[0];
   }

   /** A place on his trail this far behind him. */
   private static Vec3 trail(List<Vec3> trail, Vec3 now, Vec3 behind, double far) {
      Vec3 last = now;
      for (Vec3 p : trail) {
         double l = p.distanceTo(last);
         if (l > 6) {
            break;
         }
         if (far <= l && l > 1e-4) {
            return last.lerp(p, far / l);
         }
         far -= l;
         last = p;
      }
      return last.add(behind.scale(far));
   }

   private static void train(Ninth mob, DeepArt.Pose p, float partial, int act, float t, float dying) {
      Vec3 now = mob.getPosition(partial);
      float yaw = Mth.rotLerp(partial, mob.yBodyRotO, mob.yBodyRot) * Mth.DEG_TO_RAD;
      Vec3 behind = new Vec3(Mth.sin(yaw), 0, -Mth.cos(yaw));
      int n = Floor17Shapes.TRAIN + 1;
      Vec3[] at = new Vec3[n];
      double mx = mob.middle(), my = mob.floorY();
      // the ring round a hunter: from where he stands to the ring, then along it, the gap to the south
      float ring = act == Ninth.AUDIENCE ? hold(t, 0, 13, 84, 92) : 0, tight = act == Ninth.AUDIENCE ? hold(t, 34, 41, 80, 90) : 0;
      float bed = act == FloorMob.SLEEP ? 1 : act == FloorMob.WAKE ? 1 - ramp(t, 60, 105) : 0;
      double slid = act == FloorMob.WAKE ? ROUND * ramp(t, 0, 32) : 0;
      for (int i = 0; i < n; i++) {
         double far = 0.45 + i * Floor17Shapes.PITCH;
         Vec3 own = trail(mob.trail, now, behind, far);
         if (bed > 0) {
            double[] l = loop(far * 1.18 - slid);
            Vec3 to = new Vec3(mx + l[0], my + 8, l[1] + 0.5);
            own = own.lerp(to, bed);
         }
         if (ring > 0) {
            double r = 5 - 3.6 * tight, start = Math.atan2(now.x - mob.ringX(), now.z - mob.ringZ());
            // 300 degrees of it, open towards +z
            double k = i / (n - 1.0), a = Math.toRadians(30 + 300 * k);
            // begin on his own side, so that it does not cross itself
            if (Math.sin(start) < 0) {
               a = -a;
            }
            Vec3 to = new Vec3(mob.ringX() + Math.sin(a) * r, mob.ringZ() == 0 ? now.y : ground(mob, mob.ringX() + Math.sin(a) * r, mob.ringZ() + Math.cos(a) * r), mob.ringZ() + Math.cos(a) * r);
            own = own.lerp(to, ring * Math.min(1, (i + 1) / 4.0F));
         }
         at[i] = own;
      }
      train(p, at, now, yaw, dying);
   }

   private static double ground(Ninth mob, double x, double z) {
      return mob.floorY() + Floor17Room.ground(x - mob.middle(), z - 0.5);
   }

   /** Lays each piece between two places, in the space of a body that stands at {@code now} and looks along {@code yaw}. */
   static void train(DeepArt.Pose p, Vec3[] at, Vec3 now, float yaw, float dying) {
      float c = Mth.cos(yaw), s = Mth.sin(yaw);
      for (int i = 0; i < Floor17Shapes.TRAIN; i++) {
         Vec3 a = at[i], b = at[i + 1], m = a.add(b).scale(0.5).subtract(now), d = a.subtract(b);
         double flat = Math.hypot(d.x, d.z);
         float x = (float)(m.x * c + m.z * s), z = (float)(-m.x * s + m.z * c), turn = (float)Math.toDegrees(Math.atan2(d.x, d.z)) + yaw * Mth.RAD_TO_DEG, pitch = (float)-Math.toDegrees(Math.atan2(d.y, Math.max(0.2, flat)));
         float grow = (float)Mth.clamp(d.length() / Floor17Shapes.PITCH, 0.6, 1.5), low = 1 - 0.35F * ramp(dying, 0.2F + 0.02F * (Floor17Shapes.TRAIN - i), 0.6F + 0.02F * (Floor17Shapes.TRAIN - i));
         p.move("t" + i, x, (float)m.y, z).turn("t" + i, pitch, turn, 0).size("t" + i, 1, low, grow);
      }
   }

   // ---------------------------------------------------------------- things

   @Override
   void pose(FloorProp prop, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int state, float since) {
      switch (shape) {
         case "hall" -> {
            middle = prop.getX();
            hall(p, age);
         }
         case "candle" -> {
            if (state == 1) {
               float k = 1 - ramp(since, 0, 12);
               if (k <= 0.02F) {
                  p.hide("flame");
               }
               p.size("flame", k, k, k);
            } else {
               flame(p, "flame", age, prop.getId(), 1);
            }
         }
         case "chain" -> chain(p, age, state, since);
         case "lid" -> lid(p, state, since);
         case "beam" -> beam(p, age, state, since);
         case "quill" -> quill(p, state, since);
         case "wreath" -> wreath(p, state, since);
         default -> {
            if (shape.startsWith("crown")) {
               crown(p, state, since, prop.getX(), prop.getZ());
            } else if (shape.startsWith("cloth")) {
               cloth(p, shape.charAt(5) - '1', age, state, since);
               // under the cloth nobody needs to be drawn
               int row = shape.charAt(5) - '1';
               VEILED[row * 2 + (prop.getX() > middle ? 1 : 0)] = state == 1 && since > 47;
            }
         }
      }
   }

   private static void flame(DeepArt.Pose p, String bone, float age, int seed, float strong) {
      float f = 1 + 0.13F * sin(age * 0.43F + seed * 2.1F) + 0.08F * sin(age * 0.91F + seed);
      p.size(bone, strong, f * strong, strong).turn(bone, 3 * sin(age * 0.17F + seed), 0, 3 * sin(age * 0.23F + seed * 1.3F));
   }

   private static final int[] ROWS = {66, 48, 34, 18, 4, -12, -26, -42, -56};

   static void hall(DeepArt.Pose p, float age) {
      for (int i = 0; i < 8; i++) {
         if (VEILED[i]) {
            p.hide("heir" + i + "a").hide("heir" + i + "b").hide("heir" + i + "c");
         }
      }
      for (int z : ROWS) {
         for (int x = -9; x <= 9; x += 18) {
            String bone = "lights" + x + "_" + z;
            // in the court they sink to a point
            float k = z < -40 ? 1 - 0.72F * hush : 1;
            p.size(bone, 1, k * (1 + 0.1F * sin(age * 0.37F + z + x)), 1);
            if (k < 0.5F) {
               p.mode(bone, 1);
            }
         }
      }
   }

   /** The height of its hook over the plinth. */
   static float hook(int state, float t) {
      float brow = 1.75F + (float)Floor17Shapes.HANG, up = 42;
      return switch (state) {
         case 0 -> up;
         case 1 -> up + (brow - up) * ease(t / 130) - 0.06F * hold(t, 130, 132, 133, 140);
         case 2 -> brow + (17 - brow) * ramp(t, 0, 34);
         // over his raised hand
         case 3 -> 17 + (7.2F - 17) * ramp(t, 4, 58);
         case 4 -> brow - 60 * Math.clamp(t / 158, 0.0F, 1.0F) * Math.clamp(t / 30, 0.2F, 1.0F);
         case 6 -> 17 + (brow - 17) * ease(t / 130);
         case 7 -> 7.2F + (17 - 7.2F) * ramp(t, 0, 24);
         default -> -40;
      };
   }

   private static float ease(float k) {
      k = Math.clamp(k, 0.0F, 1.0F);
      return 1 - (1 - k) * (1 - k) * (0.4F + 0.6F * (1 - k));
   }

   static void chain(DeepArt.Pose p, float age, int state, float t) {
      hush = state == 1 ? ramp(t, 0, 14) : state == 2 ? 1 - ramp(t, 0, 20) : 0;
      if (state == 5) {
         p.hide("all");
         return;
      }
      p.move("all", 0, hook(state, t), 0);
      float calm = state == 1 || state == 6 ? 1 - 0.7F * ramp(t, 100, 180) : 0.6F;
      p.turn("hang", 2.4F * calm * sin(age * 0.05F), 26 * sin(age * 0.013F), 2.4F * calm * sin(age * 0.043F + 1));
      p.turn("links", 0, 10 * sin(age * 0.013F), 0);
   }

   static void lid(DeepArt.Pose p, int state, float t) {
      float k = state == 1 ? ramp(t, 0, 12) : state == 2 ? 1 - ramp(t, 0, 12) : 0;
      if (k <= 0) {
         p.hide("dark");
      }
      for (int i = 0; i < 8; i++) {
         // each leaf draws back under the rim
         p.size("leaf" + i, 1 - 0.92F * k * Math.abs(Mth.sin(i * Mth.PI / 4)), 1, 1 - 0.92F * k * Math.abs(Mth.cos(i * Mth.PI / 4)));
      }
   }

   static void beam(DeepArt.Pose p, float age, int state, float t) {
      for (int i = 0; i < 7; i++) {
         float y = 44 - (age * 0.035F + i * 44 / 7.0F) % 44;
         p.move("dust" + i, 0, y, 0).turn("dust" + i, 0, age * 0.12F + i * 50, 0);
         if (state == 1 && t > 6 * i || y < 0.3F) {
            p.hide("dust" + i);
         }
      }
   }

   static void quill(DeepArt.Pose p, int state, float t) {
      float reach = state / 8.0F, far = Math.min(t * 1.6F, reach);
      boolean stuck = t * 1.6F >= reach;
      // the point drops at the end, and it stays in the floor for a while
      p.move("quill", 0, stuck || reach > 13 ? -1.0F * ramp(far, 8, 14) : 0, far).turn("quill", 18 * ramp(far, 9, 14), 0, 0);
      if (stuck) {
         float s = 1 - ramp(t, 40, 50);
         p.turn("quill", 5 * sin(t * 1.9F) * (float)Math.exp(-(t - reach / 1.6F) / 6), 0, 0).size("quill", s, s, s);
      }
   }

   /** The Ninth's own crown: on its loop ({@link Floor17Mobs#flight}), or struck down and spinning on its rim. */
   static void wreath(DeepArt.Pose p, int state, float t) {
      if (state >= Floor17Mobs.FALLEN) {
         float high = (state & 255) / 8.0F, k = Math.min(1, t / 8), wobble = (float)Math.exp(-Math.max(0, t - 8) / 6), s = 1 - ramp(t, 32, 43);
         p.move("wreath", 0, high * (1 - k * k) + 0.1F + 0.25F * wobble * k, 0).turn("wreath", 34 * k * wobble * sin(t * 1.3F), 420 * (1 - (float)Math.exp(-t / 9)), 34 * k * wobble * sin(t * 1.3F + 1.6F)).size("wreath", s, s, s);
         return;
      }
      float reach = (state & 127) / 4.0F, rise = ((state >> 8 & 127) - 64) / 4.0F;
      double[] f = Floor17Mobs.flight(t, reach);
      float side = sin(t * Mth.TWO_PI / Floor17Mobs.FLIGHT);
      p.move("wreath", (float)f[1], reach <= 0 ? 0 : (float)(rise * f[0] / reach), (float)f[0]).turn("wreath", 0, t * 47, 0);
      // it leans into its curve
      float lean = -16 * side;
      p.size("wreath", 1.15F, 1.15F, 1.15F).turn("wreath", 0, 0, lean);
   }

   static void crown(DeepArt.Pose p, int state, float t, double wx, double wz) {
      if (state == 1) {
         // it has gone dull: spun flat, sunk with a clap
         p.move("way", 0, -0.29F - 0.1F * ramp(t, 90, 120), 0).turn("crown", 0, 260 * (1 - (float)Math.exp(-t / 7)), 0).turn("way", 7 * (float)Math.exp(-t / 6) * sin(t * 1.8F), 0, 0).mode("crown", 2);
         if (t > 100) {
            float s = 1 - ramp(t, 100, 120);
            p.size("way", s, s, s);
         }
         return;
      }
      if (state < 2 || t >= 40) {
         p.move("way", 0, -0.26F, 0);
         return;
      }
      float dx = ((state >> 2 & 255) - 128) / 4.0F, dz = ((state >> 10 & 255) - 128) / 4.0F, dy = ((state >> 18 & 255) - 128) / 4.0F;
      float k = Math.clamp(t / 34, 0.0F, 1.0F), way = 1 - (1 - k) * (1 - k), left = 1 - way, length = (float)Math.hypot(dx, dz);
      // down from the head in the first ticks, then over the floor, a hop on every step
      double here = Floor17Room.ground(wz - 0.5 + dz * left) - Floor17Room.ground(wz - 0.5);
      float fall = Math.max(0, dy + 2.4F - (float)here) * (1 - ramp(t, 0, 7)), hop = 0.45F * Math.abs(sin(way * length * 1.05F)) * (1 - k);
      float flat = ramp(t, 30, 38), wobble = hold(t, 28, 32, 34, 40);
      p.move("way", dx * left, (float)here + fall + hop + 0.24F * (1 - flat) - 0.26F * flat, dz * left);
      float dir = (float)Math.toDegrees(Math.atan2(-dx, -dz));
      p.turn("way", 0, dir + 220 * wobble, 90 * (1 - flat) + 13 * wobble * sin(t * 2.4F)).turn("crown", 0, -way * length / 0.52F * Mth.RAD_TO_DEG, 0);
   }

   static void cloth(DeepArt.Pose p, int pair, float age, int state, float t) {
      float h = (float)Floor17Shapes.FIGURE[pair], hoop = (float)Floor17Shapes.HOOP[pair] + h, r = h * 0.17F;
      for (int i = 0; i < Floor17Shapes.STRIPS; i++) {
         float a = Mth.TWO_PI * i / Floor17Shapes.STRIPS, s = Mth.sin(a), c = Mth.cos(a);
         for (int j = 0; j < Floor17Shapes.PIECES; j++) {
            String bone = "c" + i + "_" + j;
            float k0 = (float)j / Floor17Shapes.PIECES, own = (float)Floor17Shapes.outline(k0) * h, y = h * 1.05F * (1 - k0);
            // gathered up on its hoop in short bows
            float bunch = hoop - 0.026F * h * (0.4F + (j % 2)) - 0.005F * h * j, br = r * (0.96F + 0.1F * (j % 3));
            float fall = state == 0 ? 0 : ramp(t, 3 + (Floor17Shapes.PIECES - j) * 1.6F + 5 * hash(i, 3), 25 + (Floor17Shapes.PIECES - j) * 1.8F + 5 * hash(i, 3));
            float out = 4 * fall * (1 - fall) * h * 0.09F, rr = br + (own - br) * fall + out - own;
            p.move(bone, s * rr, (bunch - y) * (1 - fall), c * rr);
            float fold = 1 - fall;
            tilt(p, bone, a, (j % 2 == 0 ? 17 : -16) * fold + 16 * fall * (1 - fall) + (j == Floor17Shapes.PIECES - 1 && fall >= 1 ? 1.6F * sin(age * 0.045F + i * 1.3F) : 0));
            float thin = (1 - 0.5F * fold * j / Floor17Shapes.PIECES) * (1 + 0.9F * fall * fold), tall = 1 - 0.7F * fold + 2.2F * fall * fold;
            p.size(bone, thin, tall, thin);
         }
      }
   }
}
