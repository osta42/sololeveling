package com.sololeveling.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.sololeveling.FloorMob;
import com.sololeveling.FloorProp;
import com.sololeveling.GateE2;
import com.sololeveling.GateE2Folk;
import com.sololeveling.GateE2Straw;
import com.sololeveling.GateLord;
import com.sololeveling.GateRoll;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import org.joml.Vector3f;

/** How the Unreaped Field moves, which is hardly at all, and its evening (docs/gates/e2-unreaped-field.md). */
final class GateE2Art extends FloorArt {
   private final double[][][] patches = new double[2][][];
   /** Which patches of the falling wheat stood when it fell. */
   private final Map<FloorProp, boolean[]> stood = new WeakHashMap<>();

   @Override
   void pose(FloorMob mob, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int act, float t, float walk, float step, float dying) {
      switch (shape) {
         case "mawkin" -> mawkin(p, mob.getId(), act, t, mob.form(), mob.flag(GateE2Folk.Mawkin.CAUGHT), age, dying);
         case "stook" -> stook(p, mob.getId(), age, act, t, walk, step, dying);
         case "straw" -> straw(p, act, t, mob.form(), mob.flag(GateE2Straw.SUNK), mob.flag(GateE2Straw.BOTH), dying);
         default -> {
         }
      }
   }

   private static float wave(float t, float speed, float shift) {
      return sin(t * speed + shift);
   }

   // ---------------------------------------------------------------- the mawkin

   /** Its poses: legL, legR, bend, turn, tilt; left arm down, forward, elbow; right arm the same; head up, turn, tilt. */
   private static final float[][] POSES = {
      {0, 0, 0, 0, 0, 3, 0, 24, 5, 0, 30, 12, 0, 9},
      {-30, 26, 11, 14, 3, 34, 26, 22, 58, 34, 30, -4, -10, -14},
      {28, -32, 13, -16, -4, 62, 40, 26, 22, 20, 44, -6, 12, 24},
      {-14, 20, 20, 0, 0, -8, 74, 14, -4, 78, 10, -16, 0, -18},
      {-24, 10, -4, -20, 4, 20, 62, 30, -62, 30, -34, -4, 18, 20},
      {-34, 22, 40, 22, 0, 44, 52, 18, 30, 74, 12, -34, -14, 12}};

   private static void mawkin(DeepArt.Pose p, int id, int act, float t, int form, boolean caught, float age, float dying) {
      String[] hats = {"bucket", "brim", "hood"};
      for (int i = 0; i < 3; i++) {
         if (i != Math.floorMod(id, 3)) {
            p.hide(hats[i]);
         }
      }
      float[] now = POSES[Math.clamp(form, 1, 6) - 1].clone();
      if (act == GateE2Folk.Mawkin.RAKE) {
         blend(now, POSES[5], ramp(t, GateE2Folk.Mawkin.LANDS - 3, GateE2Folk.Mawkin.LANDS));
      } else if (act == FloorMob.REEL) {
         float k = hold(t, 0, 3, 9, 15);
         now[2] -= 26 * k;
         now[6] -= 30 * k;
         now[9] -= 30 * k;
         now[11] -= 20 * k;
      }
      if (caught) {
         // stiff in the middle of it: only the straw shakes
         float shake = 1.6F * wave(age, 2.7F, 0);
         now[8] += shake;
         now[4] += shake * 0.4F;
         now[11] -= 10;
      }
      if (dying > 0) {
         // what held it up lets go: a coat, a sack and some straw
         float k = ramp(dying, 0, 0.75F);
         now[2] += 60 * k;
         now[5] += 50 * k;
         now[8] += 50 * k;
         now[13] += 50 * k;
         p.move("root", 0, -0.2F * k, 0).size("root", 1 + 0.2F * k, 1 - 0.72F * k, 1 + 0.2F * k);
      }
      figure(p, "", now);
   }

   private static void blend(float[] a, float[] b, float k) {
      for (int i = 0; i < a.length; i++) {
         a[i] += (b[i] - a[i]) * k;
      }
   }

   private static void figure(DeepArt.Pose p, String pre, float[] f) {
      p.turn(pre + "legL", f[0], 0, 0).turn(pre + "legR", f[1], 0, 0).turn(pre + "body", f[2], f[3], f[4]).turn(pre + "tail", -f[2] * 0.6F, 0, 0);
      p.turn(pre + "armL", 0, f[6], f[5]).turn(pre + "foreL", 0, f[6] * 0.3F, f[7]);
      p.turn(pre + "armR", 0, -f[9], -f[8]).turn(pre + "foreR", 0, -f[9] * 0.3F, -f[10]);
      p.turn(pre + "head", f[11], f[12], f[13]);
   }

   // ---------------------------------------------------------------- the stook

   private static void stook(DeepArt.Pose p, int id, float age, int act, float t, float walk, float step, float dying) {
      float swing = sin(step * 6.2832F) * walk, up = Math.abs(swing) * 0.16F, bend = 6 * walk, back = 0, tilt = swing * 9, armL = -swing * 40, armR = swing * 40, liftL = 0, liftR = 0, legs = swing * 46, squash = 0, top = 5 * wave(age, 0.09F, id), kick = 0;
      switch (act) {
         case FloorMob.SLEEP -> {
            // a sheaf like any other, but for the two small lights
            squash = 0.16F;
            top = 0;
            liftL = liftR = -30;
            p.size("eyes", 1, 0.25F, 1);
         }
         case FloorMob.WAKE -> {
            squash = 0.16F * (1 - ramp(t, 2, 8));
            liftL = liftR = -30 + 60 * hold(t, 3, 8, 11, 16);
            tilt = 10 * wave(t, 1.6F, 0) * (1 - ramp(t, 8, 16));
            p.size("eyes", 1, 0.25F + 0.75F * ramp(t, 0, 4), 1);
         }
         case FloorMob.REEL -> {
            bend = -30 * hold(t, 0, 3, 9, 15);
            liftL = liftR = 50;
         }
         case GateE2Folk.Stook.CHAFF -> {
            float wind = hold(t, 0, 7, 10, 13), out = hold(t, 10, 14, 18, 24);
            liftL = liftR = 96 * wind + 20 * out;
            armL = armR = -30 * wind - 80 * out;
            bend = -24 * wind + 30 * out;
            squash = 0.12F * wind;
         }
         case GateE2Folk.Stook.LEAP -> {
            float low = hold(t, 0, 7, 11, 14), out = hold(t, 12, 15, 21, 25);
            squash = 0.3F * low;
            bend = 14 * low + 44 * out;
            armL = armR = 40 * low - 110 * out;
            liftL = liftR = 26 * low;
            legs = 30 * out;
         }
         case GateE2Folk.Stook.DOWN -> {
            back = 84 * hold(t, 0, 4, 20, 26);
            kick = hold(t, 3, 6, 18, 22);
            liftL = 40 + 20 * wave(t, 0.9F, 0);
            liftR = 40 - 20 * wave(t, 0.9F, 0);
            up = 0.22F * hold(t, 0, 4, 20, 26);
         }
         default -> {
         }
      }
      if (dying > 0) {
         float k = ramp(dying, 0, 0.8F);
         p.size("body", 1 + 0.8F * k, 1 - 0.75F * k, 1 + 0.8F * k).size("legL", 1.3F, 1 - 0.7F * k, 1.3F).size("legR", 1.3F, 1 - 0.7F * k, 1.3F).move("body", 0, -0.3F * k, 0);
         p.mode("eyes", 2);
         top += 60 * k;
      }
      p.move("root", 0, up, 0).turn("root", -back, 0, 0);
      p.turn("body", bend, 0, tilt).turn("top", top * 0.6F + bend * 0.2F, 0, top);
      if (squash > 0) {
         p.size("root", 1 + squash * 0.6F, 1 - squash, 1 + squash * 0.6F);
      }
      p.turn("legL", legs + 50 * kick * wave(t, 1.1F, 0), 0, 0).turn("legR", -legs - 50 * kick * wave(t, 1.1F, 0), 0, 0);
      p.turn("armL", armL, 0, -liftL).turn("armR", armR, 0, liftR);
   }

   // ---------------------------------------------------------------- Old Straw

   /** On his post, as a thing and not yet as a creature. */
   private static final int HANGS = -1;

   private static void straw(DeepArt.Pose p, int act, float t, int form, boolean sunk, boolean both, float dying) {
      float up = 0, bend = 3, turn = 0, tilt = 0, headX = 6, headY = 0, headZ = 7, flare = 0, eyes = 1, hatUp = 0, hatBack = 0;
      float downL = 14, foreL = 0, downR = 8, foreR = 0, elbowL = 12, elbowR = 6, handL = 0;
      float sx = 0, sy = 0, sz = 0;
      switch (act) {
         case HANGS, FloorMob.SLEEP -> {
            downL = downR = 0;
            headX = 24;
            if (act == FloorMob.SLEEP) {
               up = GateE2.HANG;
               p.move("root", 0, 0, -1.9F);
            }
         }
         case FloorMob.WAKE -> {
            // he lets go, drops, and stands up
            float fall = t < 12 ? 1 - (t / 12) * (t / 12) : 0, land = hold(t, 11, 14, 20, 34);
            up = GateE2.HANG * fall - 0.5F * land;
            p.move("root", 0, 0, -1.9F * fall);
            flare = 40 * hold(t, 2, 9, 12, 17);
            bend = 3 + 26 * land;
            headX = 24 + 20 * land - 34 * hold(t, 32, 42, 46, 50);
            downL = 14 * ramp(t, 12, 20) - 40 * hold(t, 2, 9, 12, 16);
            downR = 8 * ramp(t, 12, 20) - 30 * hold(t, 2, 9, 12, 16);
            eyes = ramp(t, 34, 42);
         }
         case FloorMob.REEL -> {
            float k = hold(t, 0, 4, 10, 15);
            bend = -14 * k;
            tilt = 8 * k;
            headX = -20 * k;
            downL = -20 * k;
         }
         case GateE2Straw.HOP -> {
            float low = hold(t, 0, 3, 4, 6), air = hold(t, 4, 6, 10, 12), land = hold(t, 11, 12, 13, 18);
            up = -0.28F * low - 0.12F * land;
            bend = 3 + 14 * low - 4 * air;
            flare = 34 * air;
            downL = 14 - 34 * air + 18 * low;
            downR = 8 - 22 * air + 12 * low;
            headX = 6 - 14 * air + 12 * low;
         }
         case GateE2Straw.REAP -> {
            float wind = hold(t, 0, 16, 21, 24), cut = hold(t, 21, 25.5F, 27, 40);
            float lie = hold(t, 2, 14, 27, 34);
            turn = 74 * wind - 104 * cut;
            bend = 3 + 6 * wind + 14 * cut;
            tilt = -7 * wind;
            downR = 8 + 22 * lie;
            foreR = -14 * wind + 16 * cut;
            sx = 90 * lie;
            sz = -96 * lie;
            headY = -52 * wind + 62 * cut;
            flare = 26 * cut;
            foreL = both ? 60 * lie : 20 * wind;
            downL = 14 + 14 * lie;
         }
         case GateE2Straw.BACK -> {
            float wind = hold(t, 0, 10, 14, 17), cut = hold(t, 14, 17.5F, 19, 28);
            turn = -110 * wind + 200 * cut - 200 * ramp(t, 19, 28) * cut;
            bend = 24 + 10 * cut;
            downR = 44;
            sx = -90;
            sz = -76;
            headY = 60 * wind;
            foreL = 66;
            downL = 40;
            flare = 30 * cut;
         }
         case GateE2Straw.ROW -> {
            float lift = hold(t, 1, 11, 15, 18), hit = hold(t, 16, 18, 22, 34);
            up = 0.62F * lift - 0.1F * hit;
            downL = 14 - 76 * lift + 44 * hit;
            foreL = 40 * lift + 70 * hit;
            handL = 30 * lift - 40 * hit;
            elbowL = 12 - 30 * lift;
            bend = 3 - 10 * lift + 26 * hit;
            headX = 6 - 16 * lift + 10 * hit;
            flare = 20 * lift;
         }
         case GateE2Straw.PLANT -> {
            float knock = 0;
            for (int i = 0; i < 3; i++) {
               knock = Math.max(knock, hold(t, i * 7, 3.5F + i * 7, 4.5F + i * 7, 6 + i * 7));
            }
            up = 0.55F * knock;
            flare = 16 * knock;
            downL = 14 - 24 * knock;
            headX = 6 - 12 * knock;
         }
         case GateE2Straw.STAND -> {
            // quite straight, arms out, as he was set up once; then the hat comes off his eyes
            float k = ramp(t, 0, 9), open = ramp(t, 12, 24);
            bend = 3 * (1 - k);
            downL = 14 * (1 - k);
            downR = 8 * (1 - k);
            elbowL = elbowR = 0;
            headX = 6 - 12 * k;
            headZ = 7 * (1 - k);
            hatUp = 0.34F * open;
            hatBack = -24 * open;
            eyes = 1 + 1.9F * open;
         }
         case GateE2Straw.OPEN -> {
            float k = ramp(t, 0, 7), breath = wave(t, 0.22F, 0);
            bend = 3 + (sunk ? 24 : 15) * k + 2 * breath;
            headX = 6 + (sunk ? 40 : 20) * k;
            headZ = 7 + 8 * k;
            downL = 14 + 34 * k;
            downR = 8 + 18 * k;
            sz = 12 * k;
            hatUp = -0.05F * k;
            eyes = sunk ? 0.4F : 0.8F;
            up = -0.1F * k;
         }
         case GateLord.TURN -> {
            // he tears the beam out of his sleeves
            float pull = hold(t, 2, 14, 18, 22), wide = hold(t, 18, 24, 44, 58);
            bend = 3 + 22 * pull - 16 * wide;
            foreL = 80 * pull;
            foreR = 60 * pull;
            tilt = 6 * wave(t, 1.8F, 0) * pull;
            downL = 14 - 40 * wide;
            downR = 8 - 30 * wide;
            headX = 20 * pull - 24 * wide;
            eyes = 1 + 1.4F * wide;
            flare = 30 * wide;
            float gone = ramp(t, 17, 34);
            p.move("beam", 2.6F * gone, 1.6F * hold(t, 16, 22, 24, 34) - 2.6F * gone, 1.8F * gone).turn("beam", 160 * gone, 70 * gone, 0);
         }
         default -> {
         }
      }
      if (form > 1 && (act != GateLord.TURN || t > 34)) {
         // with no beam in them his arms hang longer, and are quicker
         p.hide("beam");
         downL += act == FloorMob.REST ? 26 : 0;
         downR += act == FloorMob.REST ? 14 : 0;
      }
      if (dying > 0) {
         float straight = ramp(dying, 0, 0.12F), drop = ramp(dying, 0.12F, 0.3F), down = ramp(dying, 0.4F, 0.95F);
         bend = 3 * (1 - straight) + 30 * down;
         headX = -18 * straight + 60 * down;
         downL = 50 * down;
         downR = 50 * down;
         turn = tilt = 0;
         eyes = 1 - down;
         p.move("scythe", 0.3F * drop, -2.3F * drop, 0.7F * drop);
         sx = 84 * drop;
         sz = -30 * drop;
         sy = 40 * drop;
         p.size("body", 1 + 0.25F * down, 1 - 0.7F * down, 1 + 0.25F * down).move("body", 0, -1.2F * down, 0).size("post", 1, 1 - 0.6F * down, 1);
      }
      p.move("root", 0, up, 0);
      p.turn("body", bend, turn, tilt).turn("post", bend * 0.12F, 0, 0);
      p.turn("coatL", -flare * 0.5F, 0, -flare * 0.6F).turn("coatR", -flare * 0.5F, 0, flare * 0.6F).turn("tail", flare + Math.max(0, -bend), 0, 0);
      p.turn("armL", 0, foreL, downL).turn("foreL", 0, foreL * 0.2F, elbowL).turn("handL", 0, 0, handL);
      p.turn("armR", 0, -foreR, -downR).turn("foreR", 0, -foreR * 0.2F, -elbowR);
      // the scythe stays upright however the arm hangs, unless it is at work
      p.turn("scythe", sx, sy, sz + (sz == 0 ? downR + elbowR : 0));
      p.turn("head", headX, headY, headZ).move("hat", 0, hatUp, 0).turn("hat", hatBack, 0, 0);
      p.size("eyes", eyes, eyes, 1);
   }

   // ---------------------------------------------------------------- things

   @Override
   void pose(FloorProp prop, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int state, float since) {
      switch (shape) {
         case "hall" -> hall(p, age, state, since);
         case "fall0" -> this.fall(prop, p, 0, state, since);
         case "fall1" -> this.fall(prop, p, 1, state, since);
         case "straw" -> straw(p, HANGS, 0, 1, false, false, 0);
         case "hurdle" -> {
            float k = state == 0 ? 0 : Math.min(1, since / 9);
            p.turn("leaf", -88 * k * k + 5 * hold(since, 9, 11, 11, 14) * state, 0, 0).move("leaf", 0, 0.12F * k, 0);
         }
         case "doll" -> {
            if (state == 1) {
               p.move("doll", 0, 1.2F * ramp(since, 0, 16), 0).turn("doll", 0, 200 * ramp(since, 0, 16), 0).size("doll", 1 - ramp(since, 12, 18), 1 - ramp(since, 12, 18), 1 - ramp(since, 12, 18));
            } else if (state == 2) {
               p.turn("doll", 0, 0, 5 * wave(age, 0.05F, 0));
            }
         }
         default -> {
         }
      }
   }

   private static void hall(DeepArt.Pose p, float age, int state, float since) {
      int arrangement = state & 1;
      boolean over = state > 1;
      float after = over ? since : 0;
      if (!over || after < 96) {
         p.hide("windows");
      }
      if (over) {
         // slowly at first: they have not turned for a long time
         float k = Math.min(after, 90), angle = k * k / 180 * 1.5F + Math.max(0, after - 90) * 1.5F;
         p.turn("sails", 0, 0, -angle);
      }
      for (int a = 0; a < 2; a++) {
         boolean here = a == arrangement;
         for (int i = 0; i < GateE2.FIGURES; i++) {
            String pre = "a" + a + "d" + i;
            if (!here) {
               p.hide(pre + "body").hide(pre + "legL").hide(pre + "legR");
               continue;
            }
            float[] f = POSES[0].clone();
            f[13] += i * 4 - 8;
            if (over) {
               float k = ramp(after, 16 + i * 5, 40 + i * 5);
               f[5] += 62 * k;
               f[8] += 62 * k;
               f[11] += 24 * k;
            }
            figure(p, pre, f);
            // the crow is alive: every so often it looks the other way
            int beat = (int)(age / 34) + i * 7;
            float from = look(beat - 1, i), to = look(beat, i);
            p.turn(pre + "crow", 0, from + (to - from) * ramp(age % 34, 0, 3), 0);
            if (over && after > 100 + i * 4) {
               float k = ramp(after, 100 + i * 4, 170 + i * 4);
               p.move(pre + "crow", 0, 14 * k, -26 * k);
               if (k >= 1) {
                  p.hide(pre + "crow");
               }
            }
         }
         for (int k = 0; k < 4; k++) {
            String pre = "a" + a + "c" + k;
            if (!here) {
               p.hide(pre);
               continue;
            }
            float home = over ? ramp(after, 100 + k * 6, 176 + k * 6) : 0;
            double[] doll = GateE2.doll(a);
            // round and round over one spot; then home to the mill
            p.turn(pre, 0, -(age * (1.9F - k * 0.2F) + k * 95), 6 * wave(age, 0.05F, k));
            p.move(pre, (float)(-15 - doll[0]) * home, 1.1F * wave(age, 0.03F, k * 2) + 6 * home, (float)(-33 - doll[1]) * home);
            float beat = ((age + k * 31) % 90) < 34 || home > 0 ? 34 * wave(age, 0.75F, k) : 9 + 4 * wave(age, 0.12F, k);
            p.turn(pre + "L", 0, 0, -beat).turn(pre + "R", 0, 0, beat);
            if (home >= 1) {
               p.hide(pre);
            }
         }
      }
   }

   private static float look(int beat, int i) {
      return ((beat * 7919 + i * 104729) % 11 - 5) * 17.0F;
   }

   /** The harvest: every patch goes over, away from where he fell; those that were cut before are not there. */
   private void fall(FloorProp prop, DeepArt.Pose p, int arrangement, int state, float since) {
      if (this.patches[arrangement] == null) {
         this.patches[arrangement] = GateE2.patches(arrangement);
      }
      double[][] all = this.patches[arrangement];
      boolean[] there = this.stood.get(prop);
      if (state == 0) {
         if (there == null || (int)since % 8 == 0) {
            boolean[] now = new boolean[all.length];
            BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
            for (int i = 0; i < all.length; i++) {
               for (int k = 0; k < 9 && !now[i]; k++) {
                  pos.set(Math.floor(prop.getX() + all[i][0]) + k % 3 - 1, Math.floor(prop.getY() + all[i][1] + 1.2), Math.floor(prop.getZ() + all[i][2]) + k / 3 - 1);
                  now[i] = GateE2.stands(prop.level().getBlockState(pos));
               }
            }
            this.stood.put(prop, now);
         }
         for (int i = 0; i < all.length; i++) {
            p.hide("f" + i);
         }
         return;
      }
      for (int i = 0; i < all.length; i++) {
         String bone = "f" + i;
         if (there != null && !there[i]) {
            p.hide(bone);
            continue;
         }
         double dx = all[i][0], dz = all[i][2] - GateE2.FLOOR_Z, d = Math.max(0.1, Math.hypot(dx, dz));
         float t = Math.clamp((since - (float)d / 5 - (i * 37 % 5) * 0.6F) / 13, 0, 1), k = t * t;
         // up is to end lying this way, a hand over the ground
         double lie = Math.toRadians(90 - 85 * k), nx = dx / d + 0.25 * sin(i * 1.7F), nz = dz / d + 0.25 * sin(i * 2.3F), n = Math.hypot(nx, nz), ux = nx / n * Math.cos(lie), uy = Math.sin(lie), uz = nz / n * Math.cos(lie);
         p.turn(bone, (float)Math.toDegrees(Math.atan2(uz, uy)), 0, (float)Math.toDegrees(Math.asin(-ux)));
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

   /** 0 while the evening will not end; then the sun goes down at last. */
   private static float dusk() {
      return mood() == 0 ? 0 : ramp(moodSince(), 14, 176);
   }

   private static boolean red() {
      GateRoll.Roll roll = roll();
      return roll != null && roll.red();
   }

   @Override
   void sky(GateSky sky) {
      float d = dusk(), low = ramp(d, 0, 0.55F), late = ramp(d, 0.35F, 1);
      boolean red = red();
      // gold, then rose, then blue
      int edge = blend(blend(red ? 0xE8683C : 0xFFC86A, 0xE88858, low), 0x5A6488, late), mid = blend(blend(red ? 0xB04C44 : 0xE8A060, 0xB06A6E, low), 0x36406A, late),
         high = blend(blend(red ? 0x5A344E : 0x94708A, 0x54486E, low), 0x1C2348, late), top = blend(blend(red ? 0x2E2038 : 0x565074, 0x322E54, low), 0x0C1028, late);
      sky.dome(blend(0x5A4028, 0x161A2C, late), blend(blend(0x5A4028, 0x161A2C, late), edge, 0.5F), edge, edge, mid, high, top);
      if (late > 0.2F) {
         sky.stars(420, (int)(230 * ramp(late, 0.2F, 1)) << 24 | 0xE8ECFF, 0.5);
      }
      double up = (red ? 4 : 7.5) - 15 * ramp(d, 0, 0.62F);
      float shine = 1 - ramp(d, 0.4F, 0.72F);
      int sun = red ? 0xFF7844 : blend(0xFFF0B8, 0xFF9A50, low);
      if (shine > 0) {
         sky.disc(170, up, 3.2, 0x00FFFFFF, 46, (int)(84 * shine) << 24 | blend(red ? 0xFF5A30 : 0xFFC050, 0xFF6A40, low));
         sky.disc(170, up, red ? 6 : 4.4, (int)(255 * shine) << 24 | sun & 0xFFFFFF, red ? 9 : 8, (int)(190 * shine) << 24 | sun & 0xFFFFFF);
      }
      // long thin cloud, lit from below
      int cloud = blend(blend(red ? 0xC85040 : 0xF0A868, 0xC06468, low), 0x2A3054, late);
      sky.bank(13, 16.5, 1.4, 0x70000000 | cloud & 0xFFFFFF, 0, 4);
      sky.bank(22, 27, 2.4, 0x58000000 | blend(cloud, high, 0.35F) & 0xFFFFFF, 0, 9);
      sky.bank(36, 45, 4, 0x40000000 | blend(cloud, high, 0.6F) & 0xFFFFFF, 0, 15);
   }

   @Override
   int fog() {
      return blend(red() ? 0xC0684A : 0xE2AC66, 0x3C4668, dusk());
   }

   @Override
   float fogNear() {
      return 30;
   }

   @Override
   float fogFar() {
      return 205;
   }

   @Override
   void light(float lit, float sky, Vector3f colours) {
      float d = dusk();
      boolean red = red();
      float r = red ? 0.76F : 0.80F, g = red ? 0.54F : 0.68F, b = red ? 0.48F : 0.55F;
      r += (0.36F - r) * d;
      g += (0.41F - g) * d;
      b += (0.58F - b) * d;
      float lamp = lit * (0.25F + 0.75F * d);
      colours.set(r + 0.62F * lamp, g + 0.44F * lamp, b + 0.18F * lamp);
   }
}
