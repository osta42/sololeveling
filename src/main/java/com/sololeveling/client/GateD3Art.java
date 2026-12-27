package com.sololeveling.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.sololeveling.FloorMob;
import com.sololeveling.FloorProp;
import com.sololeveling.GateD3;
import com.sololeveling.GateD3Folk;
import com.sololeveling.GateD3Shapes;
import com.sololeveling.GateD3Warden;
import com.sololeveling.GateLord;
import com.sololeveling.GateRoll;
import org.joml.Vector3f;

/** How the Mushroom Parish moves: its people, the wind in everything, and the caps that shut like umbrellas when it is night at last. */
final class GateD3Art extends FloorArt {
   private static final int CAPS = GateD3Shapes.CAPS, LEAVES = GateD3Shapes.LEAVES;
   /** How far the wind has carried what drifts, and when that was last reckoned. */
   private double windX, windZ;
   private float last = -1;

   // ---------------------------------------------------------------- creatures

   @Override
   void pose(FloorMob mob, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int act, float t, float walk, float step, float dying) {
      switch (shape) {
         case "chorister" -> chorister(p, stack, age, act, t, walk, step, dying);
         case "sexton" -> sexton(p, stack, age, act, t, walk, step, dying);
         default -> warden(mob, p, stack, age, act, t, walk, step, dying);
      }
   }

   private static float asleep(int act, float t, float until) {
      return act == FloorMob.SLEEP ? 1 : act == FloorMob.WAKE ? 1 - ramp(t, 3, until) : 0;
   }

   /** What gold spores do to them all: back, back, and out with it. */
   private static float sneeze(float t) {
      return t % 23 < 13 ? -ramp(t % 23, 0, 11) : 1.6F * hold(t % 23, 12, 15, 17, 23);
   }

   private static void chorister(DeepArt.Pose p, PoseStack stack, float age, int act, float t, float walk, float step, float dying) {
      float swing = sin(step * 6.2832F) * 34 * walk, bow = 0, turn = 0, head = 4 * sin(age * 0.09F), roll = 5 * sin(age * 0.045F) * (1 - walk), armL = 0, armR = 0, mouth = 0.55F + 0.35F * Math.abs(sin(age * 0.11F)), wide = 1, high = 1, hop = Math.abs(sin(step * 6.2832F)) * 0.09F * walk;
      float sleep = asleep(act, t, 16);
      if (sleep > 0) {
         // still on its feet, still humming
         bow = 12 * sleep;
         head = 26 * sleep + 2 * sin(age * 0.05F);
         mouth = 0.55F - 0.3F * sleep;
         wide = 1 - 0.22F * sleep;
         high = 1 + 0.12F * sleep;
      }
      if (act == GateD3Folk.Chorister.SING) {
         float in = hold(t, 0, 18, 22, 25), out = hold(t, 22, 26, 40, 50);
         bow = -16 * in + 12 * out;
         head = -26 * in - 4 * out;
         armL = -30 * in - 18 * out;
         armR = -30 * in - 50 * out;
         mouth = 0.4F + 0.5F * in + 1.5F * out + 0.15F * out * sin(age * 1.3F);
         wide = 1 + 0.16F * in - 0.12F * out;
         high = 1 + 0.22F * in - 0.12F * out;
         roll = 0;
      } else if (act == GateD3Folk.Chorister.BOOK) {
         float back = hold(t, 0, 8, 11, 13), on = hold(t, 11, 14, 19, 30);
         armL = -110 * back - 20 * on;
         bow = -10 * back + 30 * on;
         turn = 24 * back - 30 * on;
         hop += 0.12F * hold(t, 10, 13, 14, 17);
      } else if (act == GateD3Folk.One.OPEN || act == FloorMob.REEL) {
         float n = act == FloorMob.REEL ? -0.8F : sneeze(t);
         bow = 26 * n;
         head = 22 * n;
         armL = armR = -60;
         mouth = 0.6F + Math.abs(n) * 0.6F;
         wide = 1 + 0.1F * n;
      }
      if (dying > 0) {
         // it sits down, and the cap comes down over it
         float a = ramp(dying, 0, 0.4F), b = ramp(dying, 0.35F, 0.85F);
         hop = -0.30F * a;
         head = 24 * b;
         mouth *= 1 - b;
         p.move("head", 0, -0.30F * b, 0).move("cap", 0, -0.12F * b, 0);
         wide = 1 + 0.12F * b;
         high = 1 - 0.06F * b;
         swing = 0;
         stack.translate(0, -0.12F * ramp(dying, 0.8F, 1), 0);
      }
      p.move("all", 0, hop, 0).turn("all", 0, 0, roll * 0.5F);
      p.turn("body", bow, turn, 0).turn("head", head, -turn * 0.6F, roll).size("mouth", mouth, mouth, 1).size("cap", wide, high, wide);
      p.turn("armL", armL, 0, 0).turn("armR", armR - swing * 0.4F, 0, 0).turn("legL", swing - bow * 0.2F, 0, 0).turn("legR", -swing - bow * 0.2F, 0, 0);
      p.turn("book", act == GateD3Folk.Chorister.BOOK ? 0 : 6 * sin(age * 0.07F), 0, 0);
   }

   private static void sexton(DeepArt.Pose p, PoseStack stack, float age, int act, float t, float walk, float step, float dying) {
      float swing = sin(step * 6.2832F) * 26 * walk, bow = 2 * sin(age * 0.05F), turn = 0, head = 3 * sin(age * 0.05F + 1), armL = 0, armR = 0, fore = 0, spade = 0, crouch = 0;
      float sleep = asleep(act, t, 17);
      if (sleep > 0) {
         // asleep over the spade
         bow = 10 * sleep + sin(age * 0.04F);
         head = 22 * sleep;
         armR = -14 * sleep;
         crouch = 0.06F * sleep;
      }
      if (act == GateD3Folk.Sexton.SPADE) {
         float up = hold(t, 0, 12, 16, 19), down = hold(t, 16, 19, 38, 50);
         armR = -150 * up - 34 * down;
         armL = -128 * up - 30 * down;
         spade = 70 * up + 46 * down;
         bow = -20 * up + 26 * down;
         head = 6 * up - 14 * down;
         crouch = 0.14F * down;
      } else if (act == GateD3Folk.Sexton.DIG) {
         float up = hold(t, 0, 6, 8, 10), in = hold(t, 7, 10, 44, 56);
         armR = -40 * up - 12 * in;
         armL = -44 * up - 34 * in;
         spade = -10 * in;
         bow = -6 * up + 20 * in + 4 * in * sin(age * 0.8F);
         crouch = 0.16F * in;
         head = -10 * in;
      } else if (act == GateD3Folk.One.OPEN || act == FloorMob.REEL) {
         float n = act == FloorMob.REEL ? -0.8F : sneeze(t);
         bow = 20 * n;
         head = 24 * n;
         armL = -50;
         armR = 20;
         spade = -14;
      }
      if (dying > 0) {
         float a = ramp(dying, 0, 0.45F), b = ramp(dying, 0.4F, 0.95F);
         crouch = 0.34F * a + 0.1F * b;
         bow = 20 * a + 34 * b;
         head = 20 * b;
         armR = -20 * a;
         armL = 20 * a;
         spade = 70 * b;
         swing = 0;
      }
      stack.translate(0, 0.03F * walk * Math.abs(sin(step * 6.2832F)) - crouch, 0);
      float legs = crouch * 90;
      p.turn("body", bow, turn, 1.5F * sin(step * 6.2832F) * walk).turn("head", head - bow * 0.5F, 0, 0);
      p.turn("armL", armL - swing * 0.5F, 0, 0).turn("armR", armR + swing * 0.2F, 0, 0).turn("foreR", fore, 0, 0).turn("spade", spade, 0, 0).move("spade", 0, 0.5F * walk, 0);
      p.turn("legL", swing - legs, 0, 4 * crouch).turn("legR", -swing + legs, 0, -4 * crouch);
   }

   private static void warden(FloorMob mob, DeepArt.Pose p, PoseStack stack, float age, int act, float t, float walk, float step, float dying) {
      float bow = 2 + 1.4F * sin(age * 0.045F), turn = 0, head = 2 * sin(age * 0.045F + 1), roll = 2.5F * sin(step * 6.2832F) * walk, armL = 0, armR = 0, armRz = 0, crook = 0, sink = 0, wide = 1 + 0.02F * sin(age * 0.045F), high = 1, cope = 1;
      switch (act) {
         case FloorMob.SLEEP, FloorMob.WAKE -> {
            float k = asleep(act, t, 19);
            bow = 18 * k;
            head = 26 * k;
            wide = 1 - 0.3F * k;
            high = 1 + 0.25F * k;
         }
         case GateD3Warden.CROOK -> {
            float back = hold(t, 0, 15, 18, 20), on = hold(t, 18, 23, 30, 48), level = Math.max(back, on);
            turn = -70 * back + 84 * on;
            armR = -34 * level;
            armRz = -22 * back;
            crook = 92 * level - armR;
            bow = 10 * level;
            armL = 16 * level;
         }
         case GateD3Warden.BREATH -> {
            float in = hold(t, 0, 30, 34, 38), out = hold(t, 34, 40, 62, 82);
            bow = -20 * in + 26 * out;
            head = -22 * in - 6 * out;
            armL = 30 * in - 46 * out;
            armR = 14 * in - 10 * out;
            crook = -armR;
            wide = 1 + 0.24F * in - 0.18F * out;
            high = 1 + 0.35F * in - 0.2F * out + 0.03F * out * sin(age * 1.7F);
            cope = 1 + 0.12F * in;
         }
         case GateD3Warden.RING -> {
            float up = hold(t, 0, 12, 40, 58);
            armL = -130 * up;
            head = -16 * up;
            bow = -8 * up;
            armR = -8 * up;
            cope = 1 + 0.05F * up;
         }
         case GateD3Warden.THREADS -> {
            float up = hold(t, 0, 12, 15, 18), down = hold(t, 15, 18, 58, 72);
            armR = -70 * up - 26 * down;
            crook = 60 * up + 10 * down - armR * 0.2F;
            bow = -10 * up + 24 * down;
            head = 10 * down;
            sink = 0.18F * down;
            p.move("crook", 0, 0.7F * up - 0.55F * down, 0);
         }
         case FloorMob.REEL, GateD3Warden.OPEN -> {
            float n = act == FloorMob.REEL ? -0.7F : sneeze(t);
            bow = 22 * n + 6;
            head = 24 * n;
            armL = -30 - 20 * n;
            armR = 12;
            crook = 10 * n;
            high = 1 - 0.18F * n;
            wide = 1 + 0.12F * n;
         }
         case GateLord.TURN -> {
            float down = hold(t, 0, 10, 16, 22), up = hold(t, 18, 26, 38, 50);
            sink = 0.4F * down;
            bow = 34 * down - 18 * up;
            head = 20 * down - 24 * up;
            armL = 20 * down - 100 * up;
            armR = -90 * up;
            crook = 40 * up;
            wide = 1 - 0.25F * down + 0.3F * up;
            high = 1 + 0.1F * down + 0.25F * up;
            cope = 1 + 0.16F * up;
         }
         default -> {
         }
      }
      if (dying > 0) {
         // the service is over: it leans on the crook, and shuts
         float a = ramp(dying, 0, 0.35F), b = ramp(dying, 0.3F, 0.75F);
         sink = 0.5F * a + 0.7F * b;
         bow = 10 * a + 12 * b;
         head = 30 * b;
         wide = 1 - 0.45F * b;
         high = 1 + 0.3F * b;
         armR = -20 * a;
         crook = 14 * a;
         armL = 10 * a;
         cope = 1 - 0.1F * b;
         p.size("robe", 1 + 0.08F * b, 1 - 0.36F * ramp(dying, 0, 0.75F), 1 + 0.08F * b);
      } else if (sink > 0) {
         p.size("robe", 1, 1 - sink * 0.6F, 1);
      }
      p.turn("all", 0, 0, roll).move("body", 0, -sink, 0).turn("robe", 3 * walk, turn * 0.25F, 0);
      p.turn("body", bow, turn, 0).turn("cope", -bow * 0.4F + 2 * sin(age * 0.05F), 0, 0).size("cope", cope, 1, cope).turn("head", head - bow * 0.3F, -turn * 0.5F, 0).size("cap", wide, high, wide);
      p.turn("armL", armL, 0, 0).turn("armR", armR + 5 * sin(step * 6.2832F) * walk, 0, armRz).turn("crook", crook - bow, 0, -armRz);
      p.turn("keys", -armL - bow + 8 * sin(age * 0.12F), 0, 10 * sin(age * 0.09F) * (0.3F + walk));
   }

   // ---------------------------------------------------------------- things

   @Override
   void pose(FloorProp prop, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int state, float since) {
      switch (shape) {
         case "hall" -> hall(p, age, state, since);
         case "bell" -> {
            float k = state == 0 ? 0 : (float)Math.exp(-since * 0.018F);
            p.turn("swing", 40 * k * sin(since * 0.16F), 0, 0).turn("clapper", 26 * k * sin(since * 0.16F - 0.9F), 0, 0);
         }
         case "doors" -> {
            float open = state == 0 ? 0 : state == 1 ? ramp(since, 0, 26) : 1 - ramp(since, 0, 34);
            p.turn("left", 0, 104 * open, 0).turn("right", 0, -98 * open, 0);
         }
         case "ripe" -> {
            float wide = 1 + 0.025F * sin(age * 0.08F), high = 1 + 0.03F * sin(age * 0.08F + 2), lean = 2 * sin(age * 0.05F);
            if (state == 1) {
               float swell = ramp(since, 0, 6), flat = ramp(since, 7, 12);
               wide = 1 + 0.25F * swell - 0.35F * flat;
               high = 1 + 0.2F * swell - 0.85F * flat;
            } else if (state == 2) {
               float k = ramp(since, 0, 335);
               wide = 0.9F - 0.3F * (1 - k) + 0.1F * k;
               high = 0.35F + 0.65F * k;
            }
            p.size("ball", wide, high, wide).turn("ball", lean, 0, lean * 0.6F).mode("ball", state == 0 || state == 1 && since < 8 || state == 2 && since > 300 ? 0 : 1);
         }
         case "sleeper" -> {
            float in = sin(age * 0.05F);
            p.size("blanket", 1, 1 + 0.06F * in, 1).turn("head", 0, 0, 3 * in + (state == 1 ? 10 * hold(since, 0, 8, 20, 40) : 0));
            float up = age * 0.012F % 1;
            p.move("breath", 0.12F * sin(up * 9), 1.1F * up, 0).size("breath", 0.5F + up, 0.5F + up, 0.5F + up);
            if (up > 0.86F) {
               p.hide("breath");
            }
         }
         case "cloud" -> {
            float big = ramp(since, 0, 14) * (1 - ramp(since, 128, 156));
            for (int i = 0; i < GateD3Shapes.PUFFS; i++) {
               double a = i * 2.4 + age * 0.012, r = i == 0 ? 0 : 1.1;
               p.move("p" + i, (float)(Math.cos(a) * r * big), 0.35F * sin(i * 1.9F + age * 0.04F), (float)(Math.sin(a) * r * big + GateD3.drift(since)));
               float w = big * (1.5F + 0.3F * sin(i * 2 + age * 0.05F));
               p.size("p" + i, w, w * 0.85F, w).turn("p" + i, age * 0.7F, age * (1 + i % 3), 0);
               if (big < 0.04F) {
                  p.hide("p" + i);
               }
            }
         }
         case "bank" -> bank(p, age, state, since);
         case "jet" -> {
            for (int i = 0; i < GateD3Shapes.GUSTS; i++) {
               float far = 10.2F * (i + 0.6F) / GateD3Shapes.GUSTS * ramp(since, 0, 5 + i), w = (0.8F + i * 0.24F) * ramp(since, 0, 4) * (1 - ramp(since, 16 + i, 40));
               p.move("p" + i, 0.8F * sin(i * 2.6F) * i / 9.0F, 0.2F + 0.25F * sin(i * 1.7F), far + since * 0.02F).size("p" + i, w, w, w * 1.2F).turn("p" + i, age * 5, age * 7 + i * 40, 0);
               if (w < 0.04F) {
                  p.hide("p" + i);
               }
            }
         }
         case "burst" -> {
            for (int i = 0; i < GateD3Shapes.GUSTS; i++) {
               double a = i * Math.PI * 2 / GateD3Shapes.GUSTS;
               float far = 2.7F * ramp(since, 0, 10), w = 1.5F * ramp(since, 0, 3) * (1 - ramp(since, 8, 26));
               p.move("p" + i, (float)Math.cos(a) * far, 0.7F * ramp(since, 0, 12), (float)Math.sin(a) * far).size("p" + i, w, w, w).turn("p" + i, age * 4, i * 40, 0);
               if (w < 0.04F) {
                  p.hide("p" + i);
               }
            }
         }
         case "ring" -> {
            float r = state / 10.0F;
            for (int i = 0; i < GateD3Shapes.RINGED; i++) {
               double a = Math.PI * 2 * i / GateD3Shapes.RINGED;
               float up = ramp(since, i * 0.9F, i * 0.9F + 7), pop = hold(since, 25, 30, 33, 40), k = up * (1 + 0.5F * pop) * (1 - ramp(since, 40, 56));
               p.move("m" + i, (float)Math.cos(a) * r, -0.05F, (float)Math.sin(a) * r).size("m" + i, k, k, k).turn("m" + i, 10 * pop, -(float)Math.toDegrees(a), 14 * pop * sin(i));
               if (k < 0.04F) {
                  p.hide("m" + i);
               }
            }
         }
         case "thread" -> {
            for (int i = 0; i < GateD3Shapes.KNOTS; i++) {
               float up = ramp(since, i * 0.8F, i * 0.8F + 3) * (1 - ramp(since, 44, 60)), leap = state == GateD3Shapes.KNOTS ? 6 * hold(since, 19, 21, 27, 36) : 0;
               p.move("k" + i, 0, 0.1F * sin(age * 0.6F + i) * up * 0.3F, i).size("k" + i, 1, up * (1 + leap), 1);
               if (i >= state || up < 0.03F) {
                  p.hide("k" + i);
               }
            }
         }
         default -> {
         }
      }
   }

   private static void bank(DeepArt.Pose p, float age, int far, float since) {
      float go = since - GateD3.WARNS;
      double front = Math.min(far, go * GateD3.GOES);
      for (int i = 0; i < GateD3Shapes.WAVES; i++) {
         float x, y, z, w;
         if (go < 0) {
            // it gathers where it will come from
            float k = ramp(since, i, GateD3.WARNS);
            double a = i * 2.4 + since * 0.05;
            x = (float)(Math.cos(a) * 1.5 * (1.2 - k * 0.6));
            y = 0.5F * sin(i * 1.3F) + 0.4F;
            z = (float)(Math.sin(a) * 0.7 - 0.4);
            w = 0.8F * k;
         } else {
            float over = 1 - ramp((float)(go * GateD3.GOES - far), 0, 5);
            x = (float)(((i % 8) + 0.5) / 8 * 2 - 1) * (float)GateD3.HALF * ramp(go, 0, 7);
            y = (i < 8 ? 0 : 1.1F) + 0.3F * sin(age * 0.3F + i * 1.7F) - 0.2F;
            z = (float)Math.max(-0.4, front - 0.6 - (i < 8 ? 0 : 1.0) - 0.5 * (i % 3));
            w = (1.5F + 0.4F * sin(i * 2.2F)) * over * (0.6F + 0.4F * ramp(go, 0, 6));
         }
         p.move("p" + i, x, y, z).size("p" + i, w, w, w).turn("p" + i, age * 6 + i * 30, i * 50, 0);
         if (w < 0.04F) {
            p.hide("p" + i);
         }
      }
   }

   /** The state holds which way the wind goes, which way it went, and whether the caps close (GateD3Service). */
   private void hall(DeepArt.Pose p, float age, int state, float since) {
      boolean closing = (state & 64) != 0;
      float to = (state & 7) * 45, from = (state >> 3 & 7) * 45, by = ((to - from + 540) % 360) - 180, round = closing ? 1 : ramp(since, 24, 46), yaw = from + by * round;
      float slack = closing ? ramp(since, 0, 70) : 0.75F * hold(since, 0, 12, 24, 40), blows = 1 - slack;
      double a = Math.toRadians(yaw), dx = Math.sin(a), dz = Math.cos(a);
      if (this.last >= 0) {
         double dt = Math.clamp(age - this.last, 0.0F, 4.0F);
         this.windX += dx * dt * 0.05 * blows;
         this.windZ += dz * dt * 0.05 * blows;
      }
      this.last = age;
      for (int i = 0; i < GateD3Shapes.PENNANTS; i++) {
         for (int k = 0; k < GateD3Shapes.LINKS; k++) {
            float wave = 15 * sin(age * 0.3F - k * 1.1F + i * 1.7F) * blows;
            p.turn("n" + i + "_" + k, k == 0 ? 84 * slack + 6 : 2 * slack, k == 0 ? yaw + wave * 0.6F : wave, 0);
         }
      }
      p.turn("cock", 0, yaw + 7 * sin(age * 0.07F) * blows, 0);
      for (int i = 0; i < GateD3Shapes.SWARMS; i++) {
         double x = wrap(this.windX + 50 * frac(i * 0.618), 50) - 25, z = wrap(this.windZ + 66 * frac(i * 0.377 + 0.2), 66) - 28, y = -2.6 + 7 * frac(i * 0.754) + 0.6 * sin(age * 0.03F + i);
         p.move("w" + i, (float)x, (float)y, (float)z).turn("w" + i, 0, yaw + age * 0.15F, 0);
         if (closing) {
            float k = 1 - ramp(since, 60, 130);
            p.size("w" + i, k, k, k);
            if (k < 0.05F) {
               p.hide("w" + i);
            }
         }
      }
      // the great cap is the last to shut
      for (int c = 0; c < CAPS; c++) {
         float start = c == 0 ? 104 : 14 + (CAPS - 1 - c) * 13, shut = closing ? ramp(since, start, start + 58) : 0;
         for (int i = 0; i < LEAVES; i++) {
            float breath = sin(age * 0.028F + c * 1.3F + i * 0.5F), lag = closing ? ramp(since, start + (i % 3) * 5, start + 52 + (i % 3) * 5) : 0;
            p.turn("f" + c + "_" + i, 24 + 2.5F * breath + 58 * lag, i * 360.0F / LEAVES, 0).turn("g" + c + "_" + i, 16 + 3 * breath + 14 * lag, 0, 0);
            if (shut > 0.75F) {
               p.mode("f" + c + "_" + i, 1).mode("g" + c + "_" + i, 1);
            }
         }
      }
      if (closing && since > 120) {
         p.mode("root", 1);
      }
   }

   private static double frac(double x) {
      return x - Math.floor(x);
   }

   private static double wrap(double x, double span) {
      return x - Math.floor(x / span) * span;
   }

   // ---------------------------------------------------------------- its air

   private static boolean red() {
      GateRoll.Roll roll = roll();
      return roll != null && roll.red();
   }

   private static float night() {
      return mood() == GateD3.NIGHT ? ramp(moodSince(), 0, 170) : mood() == GateD3.LATE ? 0.2F * ramp(moodSince(), 0, 600) : 0;
   }

   private static int blend(int a, int b, float k) {
      return GateSky.mix(a, b, k);
   }

   @Override
   void sky(GateSky sky) {
      float k = night();
      boolean red = red();
      sky.dome(blend(red ? 0xFF3A1622 : 0xFF33233A, 0xFF0C1020, k), blend(red ? 0xFFB04038 : 0xFFD08850, 0xFF1C2440, k), blend(red ? 0xFF7A2C40 : 0xFF9A5C68, 0xFF18203C, k), blend(red ? 0xFF3E1C38 : 0xFF4E3C66, 0xFF10162E, k), blend(0xFF241F44, 0xFF090D20, k));
      sky.stars(Math.round(120 + 900 * k), blend(0x40F0E8FF, 0xD0F0F0FF, k), 0.3);
      if (k > 0.05F) {
         sky.disc(215, 24 + 10 * k, 4.6, blend(0x00F4ECD0, 0xFFF4ECD0, k), 12, blend(0x00B8C4E8, 0x70B8C4E8, k));
      } else {
         sky.disc(262, 1, 6, red ? 0xFFFF7060 : 0xFFFFC070, 26, red ? 0x80FF5040 : 0x90FFA050);
      }
      sky.bank(-20, 3, 3, blend(red ? 0xE0502030 : 0xE0604058, 0xE0161C34, k), 0.08, 5);
      sky.bank(-40, -3, 2.5, blend(red ? 0xF0381828 : 0xF0403048, 0xF010162A, k), -0.12, 14);
   }

   @Override
   int fog() {
      return blend(red() ? 0xFF6A3040 : 0xFF7A5664, 0xFF161C34, night()) & 0xFFFFFF;
   }

   @Override
   float fogNear() {
      return 34;
   }

   @Override
   float fogFar() {
      return 150;
   }

   @Override
   void light(float lit, float sky, Vector3f colours) {
      GateRoll.Roll roll = roll();
      float k = night(), dim = roll != null && roll.twist() == GateRoll.Twist.DARKNESS && mood() != GateD3.NIGHT ? 0.68F : 1;
      float r = (red() ? 0.60F : 0.54F) + 0.62F * lit, g = 0.45F + 0.55F * lit, b = 0.56F + 0.22F * lit;
      colours.set((r + (0.40F + 0.5F * lit - r) * k) * dim, (g + (0.46F + 0.5F * lit - g) * k) * dim, (b + (0.66F + 0.3F * lit - b) * k) * dim);
   }
}
