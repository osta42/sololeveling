package com.huntercampaign.client;

import com.huntercampaign.people.Look;
import com.huntercampaign.people.Stance;

/**
 * The joints of a person for each {@link Stance}, and what hangs on them: skirts, coat tails, braids, what is in the hand. Plain
 * numbers, nothing of the game, so tools/FolkView.java can draw it without one. Angles as the game's models have them: an arm or
 * a leg goes forward with less than zero, a knee bends with more, an elbow with less.
 */
public final class FolkPose {
   /** Takes what comes out. */
   public interface Body {
      void turn(String part, float x, float y, float z);

      void move(String part, float x, float y, float z);

      void size(String part, float x, float y, float z);

      void show(String part, boolean seen);
   }

   static final int HX = 0, HY = 1, HZ = 2, BX = 3, BY = 4, BZ = 5, RX = 6, RY = 7, RZ = 8, RF = 9, LX = 10, LY = 11, LZ = 12, LF = 13, AX = 14, AZ = 15, AK = 16, CX = 17, CZ = 18, CK = 19, SINK = 20,
      OUT = 21, TX = 22, TZ = 23, HIPY = 24, ALL = 25;

   private FolkPose() {
   }

   private static float sin(double a) {
      return (float)Math.sin(a);
   }

   private static float ease(double t) {
      t = Math.clamp(t, 0.0, 1.0);
      return (float)(t * t * (3.0 - 2.0 * t));
   }

   /** 0 most of the time, up to 1 and back for a while in each round: small things people do now and then. */
   private static float now(double age, double every, double at, double lasts) {
      double t = ((age + at) % every) / lasts;
      return t >= 1.0 ? 0.0F : (float)Math.pow(Math.sin(Math.PI * t), 0.6);
   }

   private static boolean upright(Look.Thing thing) {
      return switch (thing) {
         case CROOK, STICK, BROOM, SPADE, ROD -> true;
         default -> false;
      };
   }

   private static void arms(float[] j, double rx, double ry, double rz, double rf, double lx, double ly, double lz, double lf) {
      right(j, rx, ry, rz, rf);
      left(j, lx, ly, lz, lf);
   }

   private static void right(float[] j, double x, double y, double z, double f) {
      j[RX] = (float)x;
      j[RY] = (float)y;
      j[RZ] = (float)z;
      j[RF] = (float)f;
   }

   private static void left(float[] j, double x, double y, double z, double f) {
      j[LX] = (float)x;
      j[LY] = (float)y;
      j[LZ] = (float)z;
      j[LF] = (float)f;
   }

   private static void legs(float[] j, double ax, double az, double ak, double cx, double cz, double ck, double sink) {
      j[AX] = (float)ax;
      j[AZ] = (float)az;
      j[AK] = (float)ak;
      j[CX] = (float)cx;
      j[CZ] = (float)cz;
      j[CK] = (float)ck;
      j[SINK] = (float)sink;
   }

   /** The joints for one stance, t ticks after it began. */
   static float[] joints(Look l, Stance s, float t, float age, float walk, float pace) {
      float[] j = new float[ALL];
      int k = Math.floorMod(l.who.hashCode(), 977);
      age += k * 7;
      float breath = sin(age * 0.07) * 0.02F, sway = sin(age * 0.031 + k) * 0.02F;
      // at ease: arms hang a little bent, weight on one leg and then on the other
      float shift = ease(sin(age * 0.011 + k) * 1.5 + 0.5) - 0.5F;
      arms(j, 0.04, 0, 0.09 + breath, -0.16, 0.04, 0, -0.09 - breath, -0.16);
      j[BX] = (float)l.hunch + breath * 0.5F;
      j[HX] = (float)-l.hunch * 0.85F - breath * 0.4F;
      j[BZ] = shift * 0.035F;
      j[HZ] = -shift * 0.03F;
      legs(j, 0.02, 0.03 + Math.max(0, shift) * 0.06, 0.02, -0.02, -0.03 + Math.min(0, shift) * 0.06, 0.02, 0);
      boolean bag = l.basket, hands = s == Stance.STAND || s == Stance.CHAT || s == Stance.HEAD_DOWN || s == Stance.LOOK_UP || s == Stance.LISTEN;
      if (upright(l.thing) && s != Stance.GARDEN) {
         if (l.thing == Look.Thing.STICK && !l.child) {
            right(j, -0.3 - j[BX] * 0.6, 0, 0.14, -0.5);
         } else {
            right(j, -0.35, 0.1, 0.16, -0.95);
         }
      }
      if (bag) {
         left(j, -0.25, 0, -0.1, -1.3);
      }
      if (l.roll) {
         left(j, 0.1, 0, -0.22, -0.75);
      }
      if (l.baby) {
         arms(j, -0.55 + breath, -0.35, 0, -1.25, -0.5 + breath, 0.35, 0, -1.35);
         j[BZ] = sin(age * 0.06) * 0.035F;
      }
      if (l.thing == Look.Thing.BOOK) {
         right(j, -0.2, -0.2, 0.05, -1.5);
      }
      switch (s) {
         case STAND -> own(l, j, age);
         case ARMS_FOLDED -> {
            arms(j, -0.62 + breath, -0.5, 0, -1.42, -0.5 + breath, 0.5, 0, -1.5);
            j[BX] -= 0.03F;
         }
         case HANDS_BACK -> {
            arms(j, 0.55, 0.35, -0.02, -0.75, 0.5, -0.35, 0.02, -0.85);
            j[BX] -= 0.06F;
            j[HX] += 0.04F + now(age, 200, 30, 60) * 0.1F;
         }
         case HEAD_DOWN -> {
            j[HX] += 0.5F;
            j[BX] += 0.08F;
            if (!upright(l.thing) && !bag && !l.baby) {
               arms(j, -0.5, -0.35, 0, -0.75, -0.5, 0.35, 0, -0.75);
            }
         }
         case LISTEN -> {
            // the head comes up, a little to one side, and everything else stops
            float a = ease(t / 7.0);
            j[HX] = (float)(-l.hunch * 0.85) - 0.3F * a;
            j[HZ] = 0.16F * a;
            j[HY] = -0.25F * a;
            j[BX] = (float)l.hunch - 0.04F * a;
         }
         case LOOK_UP -> {
            j[HX] -= 0.45F + sin(age * 0.05) * 0.04F;
            j[HY] = sin(age * 0.02) * 0.25F;
            if (!upright(l.thing) && !l.baby && l.thing != Look.Thing.BOOK) {
               right(j, -2.0, -0.3, 0, -0.95); // a hand over the eyes
            }
         }
         case WAVE -> right(j, -2.85, 0, -0.35 - sin(age * 0.45) * 0.22, -0.25);
         case POINT -> {
            right(j, -1.5, -0.1, 0, -0.05);
            j[BY] = 0.12F;
         }
         case SHRUG -> {
            float a = ease(t / 6.0) * (1.0F - ease((t - 22.0) / 10.0));
            arms(j, -0.35 * a, 0, 0.1 + 0.35 * a, -0.16 - 1.1 * a, -0.35 * a, 0, -0.1 - 0.35 * a, -0.16 - 1.1 * a);
            j[HZ] = 0.14F * a;
            j[HX] += 0.1F * a;
         }
         case CHAT -> {
            float a = 0.5F + 0.5F * sin(age * 0.11 + sin(age * 0.043)), b = 0.5F + 0.5F * sin(age * 0.083 + 1.0);
            if (!upright(l.thing) && !l.baby) {
               right(j, -0.35 - 0.35 * a, -0.1, 0.12 + 0.12 * b, -0.85 - 0.5 * a);
            }
            if (!bag && !l.baby && !l.roll && !l.oneArm) {
               left(j, -0.2 - 0.3 * b, 0.1, -0.12, -0.6 - 0.6 * b);
            }
            j[HX] += sin(age * 0.17) * 0.06F;
            j[HZ] += sin(age * 0.061) * 0.06F;
         }
         case HAT -> {
            float a = ease(t / 8.0), tip = ease((t - 10.0) / 5.0) * (1.0F - ease((t - 24.0) / 8.0));
            right(j, -2.3 * a, -0.42 * a, 0, -0.16 - 0.75 * a);
            j[HX] += 0.24F * tip;
            j[BX] += 0.05F * tip;
         }
         case PALM -> {
            right(j, -1.45, -0.05, 0, -0.12);
            j[HX] += 0.22F;
            j[BX] += 0.05F;
         }
         case CHEER -> {
            float a = Math.abs(sin(age * 0.2));
            arms(j, -2.95, 0, -0.3 - 0.15 * a, -0.35 * a, l.oneArm ? 0 : -2.95, 0, 0.3 + 0.15 * a, -0.35 * a);
            j[HX] -= 0.15F;
         }
         case COUNT -> {
            // on their fingers, and wrong, and again
            left(j, -0.55, 0.3, 0, -1.55);
            right(j, -0.6, -0.45, 0, -1.45 + sin(age * 0.28) * 0.16);
            j[HX] += 0.32F - now(age, 130, 0, 30) * 0.5F;
         }
         case SIT, EAT, ASLEEP -> {
            legs(j, -1.4, 0.06, 1.35, -1.4, -0.06, 1.35, 10);
            if (l.child) {
               j[AK] += sin(age * 0.13) * 0.25F;
               j[CK] += sin(age * 0.13 + 2.2) * 0.25F;
            }
            arms(j, -0.5, -0.1, 0.02, -0.55, l.oneArm ? 0 : -0.5, 0.1, -0.02, -0.55);
            if (l.baby) {
               arms(j, -0.55, -0.35, 0, -1.25, -0.5, 0.35, 0, -1.35);
            }
            if (s == Stance.EAT) {
               float a = now(age, 70, 0, 34);
               j[BX] += 0.16F;
               right(j, -0.75 - 0.35 * a, -0.35 - 0.1 * a, 0, -1.1 - 0.85 * a);
               left(j, l.oneArm ? 0 : -0.95, 0.35, 0, -0.75);
               j[HX] += 0.14F - 0.1F * a;
            } else if (s == Stance.ASLEEP) {
               j[BX] = 0.78F + breath * 1.6F;
               j[HX] = 0.55F;
               j[HY] = 0.55F;
               j[HZ] = 0.3F;
               arms(j, -1.75, -0.75, 0, -1.2, l.oneArm ? 0 : -1.75, 0.75, 0, -1.2);
            }
         }
         case GROUND -> {
            if (l.child || l.skirt != 0) {
               legs(j, -1.45, 0.14, 0.12, -1.45, -0.14, 0.12, 10);
               arms(j, -0.35, 0, 0.1, -0.5, -0.35, 0, -0.1, -0.5);
            } else {
               legs(j, -2.25, 0.05, 1.85, -1.4, -0.3, 0.3, 10);
               arms(j, -1.0, -0.15, 0, -0.35, l.oneArm ? 0 : 0.5, 0, -0.25, -0.1);
               j[BX] = -0.06F + breath;
            }
         }
         case KNEEL -> {
            kneel(l, j);
            j[BX] += 0.12F;
            j[HX] += 0.25F;
         }
         case POLISH -> {
            // the hook has been clean for years
            float a = sin(age * 0.33), b = sin(age * 0.66), stop = now(age, 260, 0, 70);
            right(j, -2.05 + 0.1 * a, -0.35 + 0.18 * b, 0, -0.55 - 0.12 * a);
            left(j, -1.75, 0.4, 0, -0.55);
            if (stop > 0.05F) { // holds it to the light
               right(j, lerp(stop, j[RX], -0.5), lerp(stop, j[RY], 0), 0.1, lerp(stop, j[RF], -0.9));
            }
            j[HX] -= 0.38F;
            j[HZ] = 0.1F * stop;
            j[BX] -= 0.03F;
         }
         case HAMMER -> {
            // up slowly, down at once, and it rings in the arm; after five she looks at what she has made
            float beat = age % 190.0F, blow = (beat % 30.0F) / 30.0F;
            float up = beat > 150.0F ? 0.0F : blow < 0.62F ? ease(blow / 0.62) : 1.0F - ease((blow - 0.62) / 0.1);
            float ring = beat > 150.0F || blow < 0.72F ? 0.0F : sin((blow - 0.72) * 60.0) * 0.06F * (1.0F - blow) * 4.0F;
            float looks = beat > 150.0F ? sin(Math.PI * (beat - 150.0) / 40.0) : 0.0F;
            right(j, -0.75 - 1.1 * up, -0.28, 0.05, -0.55 - 0.95 * up + ring);
            left(j, -0.9 - 0.3 * looks, 0.25, 0, -0.45 - 0.7 * looks);
            j[BX] = 0.3F - 0.16F * up - 0.12F * looks;
            j[BY] = 0.16F * up;
            j[HX] = 0.28F + 0.1F * looks;
            j[HZ] = 0.12F * looks;
            legs(j, 0.18, 0.1, 0.12, -0.24, -0.1, 0.2, 0.35);
         }
         case STIR -> {
            float a = age * 0.14F, taste = now(age, 300, 0, 60);
            right(j, -0.95 + 0.16 * sin(a), -0.25 + 0.2 * Math.cos(a), 0, -0.75 + 0.12 * sin(a + 1.0));
            right(j, lerp(taste, j[RX], -1.1), lerp(taste, j[RY], -0.45), 0, lerp(taste, j[RF], -1.75));
            left(j, 0.45, 0, -0.55, -1.5); // the other on the hip
            j[HX] += 0.3F - 0.45F * taste;
            j[BX] += 0.06F;
         }
         case SWEEP -> {
            float a = sin(age * 0.13);
            arms(j, -0.75, -0.3 + 0.25 * a, 0, -0.5, -0.95, 0.35 + 0.25 * a, 0, -0.55);
            j[BY] = 0.2F * a;
            j[BX] += 0.16F;
            j[HX] += 0.2F;
         }
         case DRAW -> {
            // flat on the ground over a map of somewhere
            legs(j, -1.35, 0.5, 1.9, -1.35, -0.5, 1.9, 9.6);
            j[BX] = 0.5F + breath;
            j[HX] = 0.28F - now(age, 220, 0, 60) * 0.55F;
            j[HZ] = sin(age * 0.03) * 0.15F;
            right(j, -1.05 + sin(age * 0.4) * 0.05, -0.25 + sin(age * 0.19) * 0.14, 0, -0.5);
            left(j, -1.0, 0.1, -0.15, -0.3);
         }
         case GARDEN -> {
            kneel(l, j);
            float a = 0.5F + 0.5F * sin(age * 0.12), up = now(age, 320, 0, 80);
            j[BX] = lerp(up, 0.55F + 0.1F * a, 0.05F);
            j[HX] = lerp(up, 0.35F, -0.2F);
            right(j, lerp(up, -1.1 - 0.35 * a, -0.4), -0.1, 0, lerp(up, -0.35 - 0.3 * a, -1.9));
            left(j, lerp(up, -1.25 + 0.2 * a, -0.35), 0.15, 0, -0.35);
         }
         case READ -> {
            arms(j, -0.65, -0.3, 0, -1.15, -0.65, 0.42, 0, -1.1);
            j[HX] += 0.42F;
            j[HY] = sin(age * 0.05) * 0.1F;
         }
         case LEAN -> {
            if (upright(l.thing)) {
               if (l.thing == Look.Thing.STICK) {
                  arms(j, -0.42 - j[BX] * 0.6, -0.3, 0, -0.42, -0.42 - j[BX] * 0.6, 0.3, 0, -0.42);
               } else {
                  arms(j, -0.62, -0.28, 0, -0.95, l.oneArm ? 0 : -0.66, 0.42, 0, -1.05);
               }
               j[BX] += 0.1F;
               j[HX] += 0.02F;
            } else {
               arms(j, -0.62, -0.5, 0, -1.42, -0.5, 0.5, 0, -1.5);
               j[BX] = -0.1F;
            }
            legs(j, 0.1, 0.02, 0.02, -0.25, 0.1, 0.35, 0.1);
         }
         case CARRY -> arms(j, -0.55, -0.05, 0.02, -1.0, l.oneArm ? 0 : -0.55, 0.05, -0.02, -1.0);
         case READY -> {
            guard(j);
            right(j, -0.75 + breath * 2, -0.05, 0.05, -0.75);
         }
         case WIND -> {
            float a = ease(t / 9.0);
            guard(j);
            j[BY] = 0.18F + 0.5F * a;
            j[BX] = 0.16F + 0.12F * a;
            right(j, lerp(a, -0.75, 0.35), lerp(a, -0.05, 0.25), 0.1 + 0.3 * a, lerp(a, -0.75, -1.65));
            left(j, -0.6 - 0.75 * a, 0.2, 0, -0.5);
            j[TX] = -0.2F * a;
         }
         case LUNGE -> {
            float a = ease(t / 3.0);
            legs(j, 0.85 * a, 0, 0.1, -1.15 * a, 0, 1.0 * a, 2.4 * a);
            j[BX] = 0.16F + 0.24F * a;
            j[BY] = lerp(a, 0.6F, -0.45F);
            right(j, lerp(a, 0.35, -1.5), 0.1, 0, lerp(a, -1.65, -0.05));
            left(j, 0.75 * a, 0, -0.35 * a, -0.5);
            j[TX] = lerp(a, -0.2F, 1.45F);
            j[HX] = -0.15F;
         }
         case CUT, BACKCUT -> {
            boolean first = s == Stance.CUT;
            float up = ease(t / 7.0), down = ease((t - 8.0) / 3.0), side = first ? 1.0F : -1.0F;
            guard(j);
            right(j, lerp(down, lerp(up, -0.75, first ? -2.3 : -1.5), first ? -0.7 : -1.6), lerp(down, 0.5 * up * side, -0.75 * side), 0, lerp(down, -0.9 * up, -0.1));
            j[BY] = lerp(down, 0.4F * up * side, -0.45F * side);
            j[BX] = 0.12F + 0.25F * down;
            legs(j, 0.35 * down, 0.05, 0.1, -0.2 - 0.4 * down, -0.05, 0.25 + 0.3 * down, 0.4 + 0.8 * down);
            j[TX] = 0.5F + 0.7F * down;
         }
         case PARRY -> {
            float a = ease(t / 2.0);
            guard(j);
            right(j, -1.35 * a, -0.65 * a, 0, -0.8);
            j[BY] = -0.2F * a;
            j[BX] = -0.05F;
            j[TX] = -0.65F * a;
            j[TZ] = 0.7F * a;
         }
         case REEL -> {
            float a = ease(t / 3.0);
            arms(j, -0.6 * a, 0, 1.3 * a, -0.35, -0.3 * a, 0, -0.95 * a, -0.35);
            j[BX] = -0.35F * a;
            j[HX] = -0.25F * a;
            legs(j, 0.45 * a, 0.05, 0.25 * a, -0.35 * a, -0.05, 0.3 * a, 0.5 * a);
         }
         case YIELD -> {
            kneel(l, j);
            j[BX] = 0.35F + breath * 2;
            j[HX] = 0.45F;
            arms(j, -0.55, -0.1, 0.05, -0.25, -0.3, 0.1, -0.05, -0.2);
         }
         default -> {
         }
      }
      if (!hands && l.oneArm) {
         left(j, 0.03, 0, -0.07, 0);
      }
      if (pace > 0.01F && !s.low()) {
         walk(l, s, j, walk, Math.min(1.0F, pace));
      }
      return j;
   }

   /** What each of them does when they only stand there. */
   private static void own(Look l, float[] j, float age) {
      switch (l.who) {
         case "osbert" -> {
            // straight as a broom, and now and then up on his toes
            float up = now(age, 170, 0, 40);
            arms(j, 0.02, 0, 0.05, -0.12, 0.45, -0.3, 0, -1.0);
            j[BX] = -0.05F;
            j[HX] = -0.04F;
            j[SINK] = -0.5F * up;
         }
         case "marrit" -> {
            // the hammer's weight, tossed a little; a neck that cracks
            float neck = now(age, 240, 0, 46), toss = now(age, 110, 20, 26);
            right(j, -0.35 - 0.2 * toss, 0, 0.16, -0.75 - 0.4 * toss);
            left(j, 0.4, 0, -0.5, -1.45);
            j[HZ] = 0.32F * neck;
            j[HX] += 0.08F * neck;
         }
         case "greer" -> {
            // quite still, one hand on the hilt
            arms(j, 0.06, 0, 0.1, -0.2, 0.12, 0, -0.3, -0.72);
            j[BZ] = j[HZ] = 0.0F;
            j[HX] += now(age, 300, 0, 90) * 0.06F;
         }
         case "ansel" -> {
            // pulls her shawl closer
            float cold = now(age, 210, 0, 60);
            right(j, lerp(cold, 0.02, -0.9), -0.4 * cold, 0.07, lerp(cold, -0.3, -1.75));
            j[HX] += 0.1F;
         }
         case "posy" -> {
            // cannot stand still
            j[BY] = sin(age * 0.12) * 0.28F;
            j[HZ] = sin(age * 0.07) * 0.14F;
            right(j, sin(age * 0.12) * 0.3, 0, 0.18, -0.25);
            j[SINK] = -Math.abs(sin(age * 0.12)) * 0.4F;
         }
         case "cook" -> {
            // both hands on his belly, or nearly
            float pat = now(age, 150, 0, 50);
            left(j, -0.5, 0.1, -0.15, -1.15 + sin(age * 0.5) * 0.1 * pat);
            right(j, -0.2, 0, 0.18, -0.85);
            j[BX] -= 0.08F;
         }
         default -> {
            float a = now(age, 260, l.who.length() * 31, 50);
            if (upright(l.thing) || l.baby || a < 0.02F) {
               return;
            }
            switch (Math.floorMod(l.who.hashCode(), 4)) {
               case 0 -> { // scratches the back of the head
                  right(j, lerp(a, 0.04, -2.3), -0.5 * a, 0.1, lerp(a, -0.16, -2.0) + sin(age * 0.9) * 0.08 * a);
                  j[HX] += 0.16F * a;
               }
               case 1 -> { // wipes the nose
                  right(j, lerp(a, 0.04, -1.25), -0.55 * a, 0.05, lerp(a, -0.16, -1.9));
                  j[HY] = 0.15F * a;
               }
               case 2 -> j[HY] = sin(age * 0.1) * 0.6F * a; // looks up and down the street
               default -> { // stretches a stiff back
                  right(j, 0.5 * a, 0, 0.1 + 0.4 * a, -0.16 - 1.2 * a);
                  j[BX] -= 0.16F * a;
                  j[HX] -= 0.1F * a;
               }
            }
         }
      }
   }

   private static void guard(float[] j) {
      j[BY] = 0.18F;
      j[BX] = 0.1F;
      left(j, 0.35, 0, -0.35, -1.1);
      legs(j, 0.28, 0.06, 0.16, -0.32, -0.06, 0.34, 0.6);
      j[TX] = 0.35F;
   }

   private static void kneel(Look l, float[] j) {
      if (l.skirt != 0) {
         legs(j, 0.05, 0.05, 1.5, 0.05, -0.05, 1.5, 4);
      } else {
         legs(j, 0.05, 0.05, 1.5, -1.25, -0.05, 1.25, 4);
      }
   }

   private static void walk(Look l, Stance s, float[] j, float walk, float pace) {
      float step = walk * 0.6662F, old = l.age >= 3 ? 0.72F : 1.0F, far = (l.skirt != 0 ? 0.62F : 0.85F) * pace * old, run = Math.max(0.0F, pace - 0.55F) * 2.0F;
      float a = (float)Math.cos(step), c = -a;
      // the knee gives while the leg comes forward
      j[AX] = a * far;
      j[CX] = c * far;
      j[AK] = 0.06F + Math.max(0.0F, sin(step)) * (0.75F + 0.5F * run) * pace;
      j[CK] = 0.06F + Math.max(0.0F, -sin(step)) * (0.75F + 0.5F * run) * pace;
      j[AZ] = j[CZ] = 0.0F;
      j[BX] += 0.04F * pace + 0.1F * run;
      j[HX] -= 0.03F * pace + 0.06F * run;
      j[BZ] = 0.0F;
      j[BY] += a * 0.07F * pace;
      j[SINK] = Math.abs(sin(step)) * -0.35F * pace + 0.25F * pace;
      if (!upright(l.thing) && !l.baby && l.thing != Look.Thing.BOOK && !s.fights()) {
         right(j, c * far * 0.75, 0, 0.08, -0.2 - 0.25 * pace - 0.5 * run);
      } else if (upright(l.thing)) {
         j[RX] += a * 0.12F * pace;
      }
      if (!l.basket && !l.baby && !l.roll) {
         left(j, a * far * 0.75, 0, -0.08, l.oneArm ? 0 : -0.2 - 0.25 * pace - 0.5 * run);
      }
   }

   private static float lerp(double f, double a, double b) {
      return (float)(a + (b - a) * f);
   }

   /** All of a person: from one stance into the next, then head, cloth and hair after it. */
   public static void pose(Look l, Stance s, Stance from, float t, float age, float walk, float pace, float headYaw, float headPitch, Body body) {
      float[] j = joints(l, s, t, age, walk, pace);
      float in = s.fights() ? 3.0F : s.low() || from.low() ? 14.0F : 9.0F;
      if (t >= 0.0F && t < in && from != s) {
         float[] old = joints(l, from, 100.0F, age, walk, pace);
         float f = ease(t / in);
         for (int i = 0; i < ALL; i++) {
            j[i] = lerp(f, old[i], j[i]);
         }
      }
      body.move("hip", 0, j[SINK], j[OUT]);
      body.turn("hip", 0, j[HIPY], 0);
      body.turn("torso", j[BX], j[BY], j[BZ]);
      float free = s == Stance.ASLEEP ? 0.0F : s == Stance.LISTEN ? 0.35F : 1.0F;
      headYaw = Math.clamp(headYaw, -1.25F, 1.25F);
      body.turn("head", j[HX] + headPitch * free * 0.9F, j[HY] - j[BY] * 0.8F + headYaw * free, j[HZ]);
      if (l.child) {
         body.size("head", 1.24F, 1.24F, 1.24F);
      }
      body.turn("right_arm", j[RX], j[RY], j[RZ]);
      body.turn("right_fore", j[RF], 0, 0);
      body.turn("left_arm", j[LX], j[LY], j[LZ]);
      body.turn("left_fore", j[LF], 0, 0);
      body.turn("right_leg", j[AX], 0, j[AZ]);
      body.turn("right_shin", j[AK], 0, 0);
      body.turn("left_leg", j[CX], 0, j[CZ]);
      body.turn("left_shin", j[CK], 0, 0);

      // the thing in the hand
      boolean upright = upright(l.thing);
      if (l.thing != Look.Thing.NONE) {
         float arm = j[RX] + j[RF] + j[BX];
         boolean busy = s == Stance.POLISH || s == Stance.DRAW;
         boolean seen = switch (l.thing) {
            case SABRE -> s.fights() && s != Stance.YIELD;
            case RAG -> s == Stance.POLISH || s == Stance.STAND;
            case PENCIL -> busy || s == Stance.STAND;
            case SICKLE -> s == Stance.GARDEN;
            case LADLE -> !s.low() && s != Stance.ARMS_FOLDED && s != Stance.HANDS_BACK && s != Stance.COUNT && s != Stance.HAT && s != Stance.PALM && s != Stance.LOOK_UP;
            case HAMMER -> !s.low() && s != Stance.ARMS_FOLDED && s != Stance.HANDS_BACK && s != Stance.COUNT && s != Stance.PALM && s != Stance.CARRY && s != Stance.LOOK_UP && s != Stance.HEAD_DOWN;
            case BOOK -> !s.low() && s != Stance.ARMS_FOLDED && s != Stance.HANDS_BACK && s != Stance.COUNT && s != Stance.WAVE && s != Stance.CHEER && s != Stance.PALM;
            default -> !s.low() && s != Stance.ARMS_FOLDED && s != Stance.HANDS_BACK && s != Stance.COUNT && s != Stance.CARRY && s != Stance.PALM && s != Stance.WAVE && s != Stance.CHEER && s != Stance.POINT;
         };
         body.show("thing", seen);
         if (upright) {
            body.turn("thing", -arm + (l.thing == Look.Thing.ROD ? 0.22F : 0.0F), 0, -j[RZ]);
         } else if (l.thing == Look.Thing.HAMMER || l.thing == Look.Thing.LADLE) {
            body.turn("thing", s == Stance.HAMMER ? 1.0F : s == Stance.STIR ? 2.3F : s == Stance.STAND ? 0.35F : 0.5F, 0, 0);
         } else if (l.thing == Look.Thing.RAG) {
            body.turn("thing", -arm * 0.85F, 0, sin(age * 0.33) * 0.2F);
         } else if (l.thing == Look.Thing.BOOK) {
            body.turn("thing", s == Stance.READ ? 1.2F : 1.55F, 0, 0);
         } else if (l.thing == Look.Thing.SABRE) {
            body.turn("thing", j[TX], 0, j[TZ]);
            body.turn("scabbard", 0.55F, 0, -0.1F);
            body.show("scabbard_hilt", !s.fights());
            body.show("scabbard_guard", !s.fights());
         } else {
            body.turn("thing", 0.3F, 0, 0);
         }
      }

      // cloth: what hangs follows the legs
      float right = j[AX], left = j[CX], stride = Math.abs(right - left), mean = (right + left) * 0.5F, bend = (j[AK] + j[CK]) * 0.5F;
      float air = sin(age * 0.07) * 0.02F, fast = Math.min(1.0F, pace);
      if (l.skirt != 0) {
         boolean low = s.low();
         float top = low ? mean : sin(walk * 0.6662) * 0.05F * fast;
         body.turn("skirt_top", top, 0, air);
         body.turn("skirt_low", low ? Math.min(1.5F, bend) : 0.08F * fast + air, 0, air);
         if (!low) {
            body.size("skirt_low", 1.0F, 1.0F, 1.0F + stride * 0.32F);
            body.size("skirt_top", 1.0F, 1.0F, 1.0F + stride * 0.14F);
         }
         body.turn("apron", -0.13F - stride * 0.08F, 0, 0);
      } else {
         float front = Math.min(right, left);
         body.turn("apron", Math.min(0.0F, front) * (s.low() ? 1.0F : 0.95F) - 0.04F, 0, air);
      }
      if (l.tails > 0) {
         float back = Math.max(0.0F, Math.max(right, left) + (right > left ? j[AK] : j[CK]) * 0.25F);
         boolean low = s.low();
         body.show("tail_back", !s.seated() && s != Stance.GROUND);
         body.turn("tail_right", Math.min(0.0F, right) - 0.04F, 0, low ? 0.1F : 0.02F);
         body.turn("tail_left", Math.min(0.0F, left) - 0.04F, 0, low ? -0.1F : -0.02F);
         body.turn("tail_back", low ? s == Stance.KNEEL || s == Stance.YIELD || s == Stance.GARDEN ? 0.55F : 1.25F : back * 0.8F + 0.05F + fast * 0.12F + air, 0, 0);
         body.turn("side_right", right * (low ? 0.7F : 0.4F), 0, 0.06F + fast * 0.05F);
         body.turn("side_left", left * (low ? 0.7F : 0.4F), 0, -0.06F - fast * 0.05F);
      }
      float pitch = j[HX] + headPitch * 0.9F * free + j[BX];
      // hair hangs down whichever way the head goes
      if (l.cut == Look.Hair.TAIL || l.cut == Look.Hair.BRAID || l.cut == Look.Hair.LONG) {
         body.turn("tail", Math.max(l.cut == Look.Hair.LONG ? 0.0F : -0.1F, -pitch * 0.8F) + 0.08F + fast * 0.22F + air, 0, air + sin(walk * 0.6662) * 0.08F * fast);
      }
      if (l.cut == Look.Hair.BRAIDS) {
         float hop = Math.abs(sin(walk * 0.6662)) * 0.5F * fast;
         body.turn("braid_right", -pitch * 0.5F, 0, 0.55F + hop + air * 2);
         body.turn("braid_left", -pitch * 0.5F, 0, -0.55F - hop - air * 2);
      }
      if (l.on == Look.Hat.RIDING) {
         body.turn("brim", 0.07F, 0, 0);
         body.turn("feather", 0.35F + air + fast * 0.1F, 0.18F, 0);
      }
      if (l.beard == Look.Beard.LONG) {
         body.turn("beard_low", -pitch * 0.8F - 0.05F, 0, air);
      }
      if (l.scarf != 0) {
         body.turn("scarf_tail", -0.05F - fast * 0.25F - j[BX], 0, -0.08F + air);
      }
      if (l.shawl != 0) {
         body.turn("shawl_back", 0.1F + fast * 0.1F - j[BX] * 0.3F, 0, 0);
         body.turn("shawl_knot", -0.05F, 0, 0);
      }
      if (l.cape) {
         body.turn("cape_back", 0.12F + fast * 0.3F + air, 0, 0);
      }
      if (l.on == Look.Hat.KERCHIEF) {
         body.turn("knot_tail", Math.max(0.05F, -pitch) + 0.15F + fast * 0.2F + air, 0, 0);
      }
      if (l.basket) {
         boolean seen = s != Stance.GARDEN && s != Stance.ARMS_FOLDED && s != Stance.COUNT && s != Stance.EAT && s != Stance.ASLEEP && s != Stance.HANDS_BACK && s != Stance.CARRY && s != Stance.CHEER && !s.low();
         body.show("basket", seen);
         body.turn("basket", -j[LX] - j[LF] - j[BX], 0, -j[LZ] + sin(walk * 0.6662) * 0.07F * fast);
      }
      if (l.doll) {
         body.turn("doll", -j[LX] - j[LF] - j[BX] + sin(walk * 0.6662) * 0.3F * fast, 0, 0);
      }
      if (l.roll) {
         body.show("roll", !s.low() && s != Stance.CHEER && s != Stance.COUNT);
         body.turn("roll", 0.2F, 0.04F, 0);
      }
      if (l.keys) {
         body.turn("keys", Math.min(0.0F, right) * 0.6F + air, 0, 0.1F + sin(walk * 0.6662) * 0.12F * fast);
      }
   }
}
