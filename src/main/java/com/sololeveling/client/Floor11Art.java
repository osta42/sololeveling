package com.sololeveling.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.sololeveling.Floor11;
import com.sololeveling.Floor11Crowd.Fanwing;
import com.sololeveling.Floor11Crowd.Slump;
import com.sololeveling.Floor11Crowd.Standee;
import com.sololeveling.Floor11Crowd.Understudy;
import com.sololeveling.Floor11Shapes;
import com.sololeveling.FloorMob;
import com.sololeveling.FloorProp;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/**
 * Floor 11 alive (docs/floors/11-cold-store.md). Turns are in degrees: for a body that looks south, +x leans it forward
 * and -x lifts a hanging arm; moves are in blocks.
 */
final class Floor11Art extends FloorArt {
   private static final int RIBS = 8;
   private static long dusted;

   // ---------------------------------------------------------------- the air

   @Override
   int fog() {
      return 0x2A3945;
   }

   @Override
   float fogNear() {
      return 70.0F;
   }

   @Override
   float fogFar() {
      return 170.0F;
   }

   @Override
   void light(float lit, float sky, Vector3f colours) {
      // white-blue tubes, a dark one can still see in
      colours.set(0.29F + 0.88F * lit, 0.34F + 0.93F * lit, 0.42F + 0.92F * lit);
   }

   private static float lerp(float t, float a, float b) {
      return a + (b - a) * t;
   }

   private static float part(float x) {
      return x - Mth.floor(x);
   }

   // ================================================================ creatures

   @Override
   void pose(FloorMob mob, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int act, float t, float walk, float step, float dying) {
      switch (shape) {
         case "standee_coat", "standee_gown" -> standee(mob, p, age, act, t, walk, step, dying);
         case "fanwing" -> fanwing(mob, p, age, act, t, walk, dying);
         case "slump" -> slump(mob, p, age, act, t, walk, step, dying);
         case "understudy" -> understudy(mob, p, partial, age, act, t, walk, step, dying);
         default -> {
         }
      }
   }

   private static void standee(FloorMob mob, DeepArt.Pose p, float age, int act, float t, float walk, float step, float dying) {
      boolean broken = mob.flag(Standee.BROKEN);
      if (broken) {
         p.hide("barL").hide("barR");
      }
      if (act == FloorMob.SLEEP && dying == 0) {
         // both hands on a rail that is not there, eyes lowered
         p.hide("bar").turn("body", 9, 0, 0).turn("head", 17, 0, 0).turn("reach", -9, 0, 0);
         p.turn("legL", -2, 0, 0).turn("legR", 2, 0, 0);
         return;
      }
      if (dying > 0) {
         // white from the feet up, down on its knees, then snow
         float down = ramp(dying, 0.05F, 0.5F), snow = ramp(dying, 0.62F, 0.8F);
         p.move("root", 0, -0.5F * down, 0).turn("legL", -58 * down, 0, 0).turn("legR", 40 * down, 0, 0);
         p.turn("body", 32 * down, 0, 7 * down).turn("head", 26 * down, 0, 12 * down).turn("reach", 30 * down, 0, 0);
         p.size("bar", 1 - 0.9F * down, 1 - 0.7F * down, 1 - 0.7F * down).hide("barL").hide("barR");
         p.size("root", 1 + 0.3F * snow, 1 - 0.95F * snow, 1 + 0.3F * snow);
         if (dying > 0.79F) {
            p.hide("root");
         }
         return;
      }
      if (act == FloorMob.WAKE) {
         // it straightens with a jerk, and draws the rail out of the ice
         float up = ramp(t, 3, 9), out = ramp(t, 10, 22), shake = (1 - ramp(t, 8, 20)) * sin(t * 2.7F);
         p.turn("body", 9 - 12 * hold(t, 3, 8, 12, 20) - 5 * up, 0, 2.5F * shake).turn("head", 17 - 17 * up, 5 * shake, 6 * shake);
         p.turn("reach", -9 - 14 * hold(t, 8, 14, 18, 26), 0, 0).size("bar", Math.max(0.02F, out), 0.5F + 0.5F * out, 0.5F + 0.5F * out);
         p.turn("legR", -18 * hold(t, 12, 17, 19, 25), 0, 0);
         if (t < 10) {
            p.hide("bar");
         }
         return;
      }
      // it walks stiffly, from the hips, the rail held level
      float s = sin(step), still = 1 - walk;
      p.turn("legL", 27 * s * walk, 0, 0).turn("legR", -27 * s * walk, 0, 0).turn("skirt", 4 * walk * sin(step * 2), 0, 5 * s * walk);
      p.move("body", 0, 0.035F * walk * Math.abs(sin(step + 1.57F)), 0).turn("body", 4 + 3 * walk + 0.8F * sin(age * 0.05F) * still, 3 * s * walk, 1.6F * s * walk);
      p.turn("head", 2 * sin(age * 0.043F), 9 * sin(age * 0.031F) * still - 3 * s * walk, 3 * sin(age * 0.021F));
      p.turn("reach", 1.5F * sin(age * 0.06F), 0, 0);
      switch (act) {
         case Standee.SHOVE -> {
            float back = hold(t, 1, 10, 13, 15), out = hold(t, 13, 15, 18, 26);
            p.turn("body", -13 * back + 24 * out, 0, 0).turn("reach", -8 * back - 12 * out, 0, 0).move("reach", 0, 0, -0.3F * back + 0.34F * out);
            p.turn("legR", 22 * back - 30 * out, 0, 0).turn("legL", -10 * back + 26 * out, 0, 0).turn("head", 10 * back - 10 * out, 0, 0);
         }
         case Standee.SWEEP -> {
            float back = ramp(t, 1, 13), over = ramp(t, 15.5F, 20.5F), home = ramp(t, 23, 34), turn = (-78 * back + 178 * over) * (1 - home);
            p.turn("body", 7 * back * (1 - home), turn, -5 * back * (1 - over)).turn("head", 0, -turn * 0.45F, 0);
            p.turn("legL", -16 * back * (1 - home), 0, 0).turn("legR", 16 * back * (1 - home), 0, 0).turn("skirt", 0, -turn * 0.35F, 0);
            p.turn("reach", -5 * back * (1 - home), 0, 7 * back * (1 - over));
         }
         case Standee.DROP -> {
            float up = ramp(t, 4, 20), down = ramp(t, 25.5F, 28.2F), home = ramp(t, 34, 46), tremble = hold(t, 14, 20, 24, 26) * sin(t * 2.3F);
            float lift = up * (1 - down);
            p.turn("reach", -112 * lift + 44 * down * (1 - home) + 2 * tremble, 0, 0).turn("body", -14 * lift + 42 * down * (1 - home), 0, tremble);
            p.turn("head", -10 * lift - 16 * down * (1 - home), 0, 0).turn("legL", -20 * down * (1 - home), 0, 0).turn("legR", 24 * down * (1 - home) + 8 * lift, 0, 0);
            p.move("body", 0, -0.16F * down * (1 - home), 0);
         }
         case Standee.STUCK -> {
            // caught half round in the ice, it tugs
            float tug = Math.max(0, sin(t * 0.52F)), out = ramp(t, 42, 50), a = 1 - out;
            p.turn("body", (10 - 20 * tug) * a, (34 - 7 * tug) * a, -6 * a).turn("head", 14 * a, -30 * a, 0).turn("reach", 6 * tug * a, 0, 4 * a);
            p.turn("legL", (-26 + 8 * tug) * a, 0, 0).turn("legR", (22 - 8 * tug) * a, 0, 0);
         }
         case Standee.DAZED, FloorMob.REEL -> {
            float in = ramp(t, 0, 4), roll = sin(t * 0.23F);
            p.turn("body", (-16 + 9 * roll) * in, 8 * sin(t * 0.17F) * in, 9 * roll * in).turn("head", -14 * in, 16 * sin(t * 0.2F + 1) * in, 20 * sin(t * 0.23F + 0.8F) * in);
            p.turn("reach", 34 * in, 0, 10 * roll * in).turn("legL", 14 * in, 0, 0).turn("legR", -16 * in, 0, 0).move("body", 0, -0.07F * in, -0.05F * in);
         }
         default -> {
         }
      }
   }

   private static void wing(DeepArt.Pose p, String w, float q, float base, float half, float sweep, float tilt) {
      p.turn(w, tilt, q * sweep, 0);
      for (int i = 0; i < RIBS; i++) {
         p.turn(w + i, 0, 0, q * (base + half * (i - 3.5F) / 3.5F));
      }
   }

   private static void fanwing(FloorMob mob, DeepArt.Pose p, float age, int act, float t, float walk, float dying) {
      if (act == FloorMob.SLEEP && dying == 0) {
         // hung by its chains, head down, wings folded round it
         p.turn("body", 180, 0, 0).move("body", 0, 0.72F, 0);
         float a = 1.2F * sin(age * 0.03F);
         wing(p, "wL", -1, 80 + a, 4, -24, 0);
         wing(p, "wR", 1, 80 + a, 4, -24, 0);
         p.turn("feelL", 30, 0, 0).turn("feelR", 30, 0, 0);
         return;
      }
      if (dying > 0) {
         // the ribs let go one after another
         float open = ramp(dying, 0, 0.15F), fall = ramp(dying, 0.1F, 0.8F);
         p.turn("body", 60 * fall, 0, 70 * fall).move("body", 0, -0.24F * fall, 0);
         for (int side = 0; side < 2; side++) {
            float q = side == 0 ? -1 : 1;
            String w = side == 0 ? "wL" : "wR";
            for (int i = 0; i < RIBS; i++) {
               float own = ramp(dying, 0.12F + 0.07F * ((i * 5 + side * 3) % 8), 0.42F + 0.07F * ((i * 5 + side * 3) % 8));
               p.turn(w + i, 40 * own, q * 60 * own, q * ((10 + (30 + 25 * open) * (i - 3.5F) / 3.5F) * (1 - own) - 70 * own)).size(w + i, 1 - 0.85F * own, 1 - 0.6F * own, 1);
               if (own > 0.97F) {
                  p.hide(w + i);
               }
            }
         }
         for (int i = 0; i < 4; i++) {
            p.turn("leg" + i, 30 * fall, 0, 20 * fall * (i < 2 ? -1 : 1));
         }
         if (dying > 0.9F) {
            p.size("root", 1 - 6 * (dying - 0.9F), 1 - 6 * (dying - 0.9F), 1 - 6 * (dying - 0.9F));
         }
         return;
      }
      float beat = age * 0.95F + mob.getId(), flap = sin(beat), bob = sin(beat - 1);
      float base = 14 + 26 * flap, half = 46 - 5 * flap, sweep = 14 + 10 * bob, tilt = 0, pitch = 10 * walk, roll = 4 * sin(age * 0.05F), yaw = 0, legs = 14 + 10 * walk + 4 * sin(age * 0.13F);
      float lift = 0.05F * bob;
      p.turn("screw", 0, 0, 12 * sin(age * 0.09F)).turn("feelL", 7 * sin(age * 0.17F), 0, 5 * sin(age * 0.11F)).turn("feelR", 7 * sin(age * 0.17F + 1), 0, -5 * sin(age * 0.11F + 1));
      switch (act) {
         case FloorMob.WAKE -> {
            float over = ramp(t, 3, 12), a = 1 - over;
            pitch = 180 * a;
            lift = 0.72F * a + lift * over;
            base = lerp(over, 80, base);
            half = lerp(ramp(t, 7, 16), 4, half);
            sweep = lerp(over, -24, sweep);
         }
         case Fanwing.STOOP -> {
            // both fans snap shut and are laid back; then it is a dart
            float shut = hold(t, 0, 5, 26, 30), back = hold(t, 2, 14, 15, 17), dive = hold(t, 15, 17, 24, 30);
            base = lerp(shut, base, 16);
            half = lerp(shut, half, 9);
            sweep = lerp(shut, sweep, 58 + 8 * dive);
            pitch = -34 * back + 30 * dive;
            legs = lerp(shut, legs, 74);
            lift += 0.12F * back;
            roll *= 1 - shut;
            p.move("body", 0, 0, -0.3F * back).turn("body", 0, 0, 2.4F * back * sin(t * 2.6F));
         }
         case Fanwing.FAN -> {
            // spread wide, drawn back, and one great breath of cold
            float open = hold(t, 1, 8, 28, 34), draw = hold(t, 9, 20, 22, 24), blow = hold(t, 22, 24.5F, 27, 34);
            base = lerp(open, base, 6);
            half = lerp(open, half, 66);
            sweep = lerp(open, sweep, 8) + 42 * draw - 62 * blow;
            pitch = -20 * draw + 16 * blow + 1.6F * draw * sin(t * 2.4F);
         }
         case Fanwing.STARE -> {
            // the glasses are raised and screwed sharp
            float in = hold(t, 0, 5, 20, 24);
            half = lerp(in, half, 26);
            base = 4 + 14 * flap;
            pitch = 6 * in;
            p.size("body", 1 + 0.12F * in, 1 + 0.12F * in, 1 + 0.42F * in).turn("screw", 0, 0, 300 * ramp(t, 2, 14)).turn("feelL", 40 * in, 0, 0).turn("feelR", 40 * in, 0, 0);
         }
         case Fanwing.FOLDED -> {
            float down = hold(t, 0, 5, 50, 60), buzz = sin(age * 3.1F) * Math.max(0, sin(age * 0.35F));
            base = lerp(down, base, -20 + 7 * buzz);
            half = lerp(down, half, 5 + 5 * Math.abs(buzz));
            sweep = lerp(down, sweep, 34);
            pitch = 12 * down;
            roll = 64 * down + 3 * buzz;
            legs = lerp(down, legs, 40 + 20 * sin(age * 0.8F));
            lift = -0.18F * down;
         }
         case FloorMob.REEL -> {
            float in = hold(t, 0, 3, 14, 24);
            pitch = -30 * in;
            roll = 40 * in * sin(t * 0.4F);
            base += 30 * in;
         }
         default -> {
         }
      }
      p.move("body", 0, lift, 0).turn("body", pitch, yaw, roll);
      wing(p, "wL", -1, base, half, sweep, tilt);
      wing(p, "wR", 1, base, half, sweep, tilt);
      for (int i = 0; i < 4; i++) {
         p.turn("leg" + i, legs + 5 * sin(age * 0.2F + i * 1.7F), 0, 0);
      }
   }

   private static void arm(DeepArt.Pose p, int i, float x, float y, float z, float fore) {
      p.turn("arm" + i, x, y, z).turn("fore" + i, fore, 0, 0);
   }

   private static void slump(FloorMob mob, DeepArt.Pose p, float age, int act, float t, float walk, float step, float dying) {
      if (!mob.flag(Slump.GLASS) || dying > 0) {
         p.hide("glass");
      }
      if (!mob.flag(Slump.SOFT) || dying > 0) {
         p.hide("drip");
      }
      if (dying > 0) {
         // three clean pieces, and in each stands somebody, apart at last
         float gone = ramp(dying, 0, 0.12F), apart = ramp(dying, 0.02F, 0.34F), snow = ramp(dying, 0.62F, 0.76F);
         p.size("hill", 1 + 0.2F * gone, 1 - 0.97F * gone, 1 + 0.2F * gone);
         if (dying > 0.11F) {
            p.hide("hill");
         }
         for (int i = 0; i < 5; i++) {
            p.turn("arm" + i, 60 * gone, 0, 0).size("arm" + i, 1 - 0.95F * gone, 1 - 0.95F * gone, 1 - 0.95F * gone);
            if (dying > 0.11F) {
               p.hide("arm" + i);
            }
         }
         for (int i = 0; i < 3; i++) {
            p.move("one" + i, 0.34F * (i - 1) * apart, 0, 0).turn("one" + i, 3 * apart, 0, 2 * (i - 1) * apart).size("one" + i, 1 + 0.4F * snow, 1 - 0.95F * snow, 1 + 0.4F * snow);
            if (dying > 0.75F) {
               p.hide("one" + i);
            }
         }
         return;
      }
      p.hide("one0").hide("one1").hide("one2");
      boolean soft = mob.flag(Slump.SOFT);
      float breath = sin(age * 0.045F);
      if (act == FloorMob.SLEEP) {
         p.size("hill", 1.05F, 0.86F, 1.05F);
         arm(p, 0, 42, 0, 0, 20);
         arm(p, 1, 38, 0, 0, 24);
         arm(p, 2, 22, 0, 0, 10);
         p.move("arm0", 0, -0.3F, 0).move("arm1", 0, -0.36F, 0).move("arm2", 0, -0.12F, 0);
         return;
      }
      float s = sin(step * 0.8F), c = sin(step * 0.8F + 1.57F), sag = soft ? 0.05F * sin(age * 0.2F) : 0;
      p.size("hill", 1 + 0.012F * breath - 0.5F * sag, 1 - 0.014F * breath + sag, 1 + 0.012F * breath).turn("hill", 3 * walk + 2 * c * walk, 5 * s * walk, -4 * s * walk);
      for (int i = 0; i < 3; i++) {
         p.turn("face" + i, 3 * sin(age * 0.03F + i * 2), 7 * sin(age * 0.021F + i * 1.3F), 4 * sin(age * 0.026F + i));
      }
      float reel = act == FloorMob.REEL ? hold(t, 0, 4, 16, 28) : 0, wake = act == FloorMob.WAKE ? 1 - ramp(t, 4, 36) : 0;
      // hand after hand, set down flat
      arm(p, 3, -16 * walk * s - 10 * walk * Math.max(0, c), 0, 0, 10 * walk * Math.max(0, c));
      arm(p, 4, 16 * walk * s - 10 * walk * Math.max(0, -c), 0, 0, 10 * walk * Math.max(0, -c));
      float a0 = 3 * sin(age * 0.05F) - 10 * walk * s, a1 = 3 * sin(age * 0.041F + 1) + 10 * walk * s, a2 = 4 * sin(age * 0.047F + 2) + 9 * walk * c, f0 = 0, f1 = 0, f2 = 0;
      switch (act) {
         case FloorMob.WAKE -> {
            float shake = hold(t, 2, 10, 26, 36) * sin(t * 1.9F);
            p.size("hill", 1 + 0.05F * wake, 1 - 0.14F * wake, 1 + 0.05F * wake).turn("hill", -8 * hold(t, 14, 26, 30, 40), 0, 1.8F * shake);
            a0 = 42 * wake - 26 * hold(t, 14, 24, 30, 40);
            a1 = 38 * wake - 30 * hold(t, 18, 28, 32, 40);
            a2 = 22 * wake;
            f0 = f1 = 22 * wake;
         }
         case Slump.HANDS -> {
            // three arms go up, one after another; they come down together
            float down = ramp(t, 18, 20.5F), home = ramp(t, 26, 40);
            float u0 = ramp(t, 1, 8) * (1 - down), u1 = ramp(t, 7, 14) * (1 - down), u2 = ramp(t, 12, 18) * (1 - down), d = down * (1 - home);
            a0 = -88 * u0 + 40 * d;
            a1 = -84 * u1 + 38 * d;
            a2 = -92 * u2 + 20 * d;
            f0 = 24 * u0 - 12 * d;
            f1 = 26 * u1 - 14 * d;
            f2 = 26 * u2 - 6 * d;
            p.turn("hill", -10 * u1 + 20 * d, 0, 0);
         }
         case Slump.LEAN -> {
            float back = ramp(t, 3, 24), over = ramp(t, 29, 33), creak = hold(t, 12, 22, 27, 30) * sin(t * 1.7F);
            p.turn("root", -15 * back * (1 - over) + 62 * over, 0, 1.2F * creak);
            a0 = -36 * back + 6 * over;
            a1 = -40 * back + 6 * over;
            a2 = -30 * back;
         }
         case Slump.LYING -> {
            // on its faces, all backs
            float up = ramp(t, 36, 50), settle = ramp(t, 0, 3), a = 1 - up;
            p.turn("root", (62 + 14 * settle - 5 * hold(t, 2, 4, 4, 8)) * a, 0, 1.5F * sin(t * 0.5F) * a).move("root", 0, 0.35F * a, 0);
            a0 = (-34 + 12 * sin(t * 0.4F)) * a;
            a1 = (-38 + 12 * sin(t * 0.43F + 2)) * a;
            a2 = (-24 + 9 * sin(t * 0.5F + 1)) * a;
            f0 = f1 = -20 * a;
         }
         case Slump.SLUSH -> {
            float gather = ramp(t, 6, 24) * (1 - ramp(t, 28, 30.5F)), push = hold(t, 28, 30.5F, 36, 46), shake = gather * sin(t * 1.6F);
            p.turn("hill", 16 * gather + 14 * push, 0, shake).size("hill", 1 + 0.08F * gather, 1 - 0.1F * gather + 0.05F * push, 1 + 0.08F * gather);
            a0 = 50 * gather - 52 * push;
            a1 = 48 * gather - 50 * push;
            a2 = 40 * gather - 40 * push;
            f0 = f1 = f2 = 16 * gather - 18 * push;
         }
         default -> {
         }
      }
      p.turn("hill", -16 * reel, 0, 8 * reel * sin(t * 0.4F));
      arm(p, 0, a0 - 30 * reel, 0, 0, f0);
      arm(p, 1, a1 - 34 * reel, 0, 0, f1);
      arm(p, 2, a2 - 20 * reel, 0, 0, f2);
   }

   // ---------------------------------------------------------------- the Understudy

   private static final class Limbs {
      float bodyX, bodyY, bodyZ, headX, headY, headZ, legL, legR, kneeL, kneeR, drop;
      /** Arms: forward, outward, elbow, for L then R. */
      final float[] fore = new float[2], out = new float[2], bend = new float[2], turn = new float[2], hand = new float[2];

      void arm(int side, float w, float forward, float outward, float elbow, float hand) {
         this.fore[side] = lerp(w, this.fore[side], forward);
         this.out[side] = lerp(w, this.out[side], outward);
         this.bend[side] = lerp(w, this.bend[side], elbow);
         this.hand[side] = lerp(w, this.hand[side], hand);
      }

      void put(DeepArt.Pose p, float swing, float age) {
         p.move("root", 0, -this.drop, 0);
         p.turn("body", this.bodyX, this.bodyY, this.bodyZ).turn("head", this.headX, this.headY, this.headZ);
         p.turn("legL", this.legL, 0, 0).turn("legR", this.legR, 0, 0).turn("shinL", this.kneeL, 0, 0).turn("shinR", this.kneeR, 0, 0);
         for (int i = 0; i < 2; i++) {
            String side = i == 0 ? "L" : "R";
            float q = i == 0 ? -1 : 1;
            p.turn("arm" + side, -this.fore[i], q * this.turn[i], q * this.out[i]).turn("fore" + side, -this.bend[i], 0, 0).turn("hand" + side, -this.hand[i], 0, 0);
         }
         // the coat hangs true however they lean, and swings after them
         for (int i = 0; i < 4; i++) {
            float lift = Math.max(0, i < 2 ? this.bodyX * 0.35F : Math.max(-this.legL, -this.legR) * 0.55F);
            p.turn("coat" + i, (i < 2 ? -this.bodyX * 0.6F + lift : -lift - this.bodyX * 0.4F) + swing * (i % 2 == 0 ? 7 : -7) + 1.5F * sin(age * 0.06F + i), 0, 0);
         }
         p.turn("scarf", 0, 2.5F * sin(age * 0.11F), 2 * sin(age * 0.08F));
      }
   }

   /** The bow, from 0 upright to 1 as low as it goes, one hand on the breast. */
   private static void bow(DeepArt.Pose p, float b, float age) {
      Limbs l = new Limbs();
      l.bodyX = 58 * b;
      l.headX = 24 * b;
      l.arm(1, b, 34, -20, 104, 10);
      l.arm(0, b, -26, 16, 12, -10);
      l.legL = 0;
      l.legR = 0;
      l.put(p, 0, age);
   }

   private static void understudy(FloorMob mob, DeepArt.Pose p, float partial, float age, int act, float t, float walk, float step, float dying) {
      if (dying > 0) {
         p.hide("scalpel").hide("saw").hide("hook").hide("needle");
         // away from the hunter, to those who have watched
         float d = dying * mob.deathLasts(), body = Mth.rotLerp(partial, mob.yBodyRotO, mob.yBodyRot);
         p.turn("root", 0, -Mth.wrapDegrees(180 - body) * ramp(d, 4, 18), 0);
         bow(p, ramp(d, 22, 44), age);
         p.turn("legL", -14 * hold(d, 4, 9, 11, 17), 0, 0).turn("legR", 14 * hold(d, 6, 11, 13, 20), 0, 0);
         return;
      }
      if (act == FloorMob.SLEEP) {
         if (mob.flag(Understudy.AWAY)) {
            p.hide("root");
         }
         p.hide("scalpel").hide("saw").hide("hook").hide("needle");
         Limbs l = new Limbs();
         l.headX = 16 + 1.5F * sin(age * 0.03F);
         l.bodyX = 5;
         l.arm(0, 1, 36, 4, 34, 30);
         l.arm(1, 1, 36 + 3 * sin(age * 0.05F), 4, 34, 30 + 5 * sin(age * 0.05F));
         l.put(p, 0, age);
         return;
      }
      Limbs l = new Limbs();
      float s = sin(step * 0.9F), c = sin(step * 0.9F + 1.57F), rest = 1 - walk;
      // small, exact steps, back held straight
      l.legL = -30 * s * walk;
      l.legR = 30 * s * walk;
      l.kneeL = 34 * walk * Math.max(0, c);
      l.kneeR = 34 * walk * Math.max(0, -c);
      l.bodyX = 2 + 3 * walk;
      l.bodyY = 4 * s * walk;
      l.headX = 6;
      l.headY = 5 * sin(age * 0.037F) * rest;
      l.headZ = 3 * sin(age * 0.023F);
      l.arm(0, 1, 16 + 16 * s * walk + 2 * sin(age * 0.05F), 5, 26, 6);
      l.arm(1, 1, 16 - 16 * s * walk + 2 * sin(age * 0.05F + 1), 5, 30, 10);
      String tool = null;
      float grown = 1;
      switch (act) {
         case FloorMob.WAKE -> {
            float up = 1 - ramp(t, 4, 14), show = hold(t, 12, 20, 26, 34);
            l.bodyX += 3 * up;
            l.headX = 16 * up + 4;
            l.headY = -40 * hold(t, 4, 9, 11, 17);
            l.arm(0, up, 36, 4, 34, 30);
            l.arm(1, up, 36, 4, 34, 30);
            // the empty hands are held up, as before a washing
            l.arm(0, show, 48, 6, 92, 0);
            l.arm(1, show, 48, 6, 92, 0);
         }
         case Understudy.SCALPEL -> {
            tool = "scalpel";
            grown = ramp(t, 2, 6) * (1 - ramp(t, 30, 32));
            float back = hold(t, 1, 11, 12.5F, 14.5F), first = hold(t, 12.5F, 14.5F, 19, 22.5F), second = hold(t, 22.5F, 24.5F, 28, 36);
            l.arm(1, back, 60, 48, 70, 20);
            l.arm(1, first, 74, -30, 16, -62);
            l.arm(1, second, 80, 56, 12, -64);
            l.bodyY += 34 * back - 38 * first + 40 * second;
            l.bodyX += 6 * back + 14 * first + 12 * second;
            l.headY -= 26 * back - 26 * first + 28 * second;
            l.legR += 10 * back - 24 * first;
            l.legL += -8 * back + 16 * first - 22 * second;
            l.arm(0, Math.max(first, second), -20, 24, 40, 0);
         }
         case Understudy.SAW -> {
            tool = "saw";
            grown = ramp(t, 2, 9) * (1 - ramp(t, 32, 34));
            float back = ramp(t, 1, 14) * (1 - ramp(t, 17.5F, 20.5F)), over = hold(t, 17.5F, 21, 26, 38), judder = back * sin(t * 2.5F);
            l.bodyY += 74 * back - 82 * over;
            l.headY -= 58 * back - 56 * over;
            l.bodyX += 8 * back + 16 * over + 0.9F * judder;
            l.arm(1, back, 66, 46, 26, 24);
            l.arm(1, over, 72, -14, 14, -46);
            l.arm(0, Math.max(back, over), 70, -24, 40, 0);
            l.legL += -20 * back + 16 * over;
            l.legR += 18 * back - 24 * over;
            l.drop = 0.07F * Math.max(back, over);
         }
         case Understudy.HOOK -> {
            tool = "hook";
            grown = ramp(t, 3, 10) * (1 - ramp(t, 36, 38));
            float back = ramp(t, 4, 18) * (1 - ramp(t, 25, 27)), out = hold(t, 25, 27, 29, 32), pull = hold(t, 29, 34, 36, 42);
            l.arm(0, back, -62, 22, 18, -20);
            l.arm(0, out, 98, 2, 4, -4);
            l.arm(0, pull, 40, 10, 96, 30);
            l.arm(1, back, 78, 6, 6, 0);
            l.bodyY += -46 * back + 30 * out - 14 * pull;
            l.headY += 42 * back - 26 * out;
            l.bodyX += -4 * back + 24 * out - 12 * pull;
            l.legL += 18 * back - 28 * out;
            l.legR += -18 * back + 22 * out;
            // thrown the length of its lane, and drawn home
            p.size("hook", 1, 1 + 4.5F * out, 1 + 0.5F * out);
         }
         case Understudy.NEEDLE -> {
            tool = "needle";
            grown = hold(t, 2, 7, 40, 50);
            float up = hold(t, 1, 5, 44, 52), k = part((Math.max(4, t) - 4) / 6), prick = t > 3 && t < 36 ? 1 - ramp(k, 0, 0.7F) : 0;
            l.arm(1, up, 62 - 16 * prick, 8, 58 - 26 * prick, -96 + 34 * prick);
            l.arm(0, up, 58, 0, 60, 20);
            l.headX += 9 * up + 5 * prick;
            l.bodyX += 5 * up + 4 * prick;
         }
         case Understudy.CLOSING -> {
            // both hands flat on a table that is not there
            float down = ramp(t, 1, 11) * (1 - ramp(t, 60, 72)), spent = hold(t, 31, 38, 58, 70), press = hold(t, 26, 30, 32, 36);
            l.bodyX += 34 * down + 10 * spent + 7 * press;
            l.headX += 10 * down + 18 * spent;
            l.arm(0, down, 66 - 10 * press, 14, 8, 60);
            l.arm(1, down, 66 - 10 * press, 14, 8, 60);
            l.legL += -12 * down;
            l.legR += 14 * down;
            l.kneeL += 14 * down;
            l.kneeR += 10 * down;
            l.drop = 0.1F * down + 0.03F * spent * (1 + sin(t * 0.35F));
         }
         case Understudy.PAUSE -> {
            // what comes next? A finger taps it out
            float in = hold(t, 0, 7, mob.flag(Understudy.SURE) ? 24 : 34, mob.flag(Understudy.SURE) ? 30 : 40);
            l.headX += 12 * in;
            l.headY += 24 * in * sin(t * 0.16F);
            l.headZ += 9 * in;
            l.arm(1, in, 42, -10, 118, 24 + 8 * sin(t * 0.8F));
            l.arm(0, in, 26, -14, 88, 0);
            l.bodyX += 3 * in;
            p.turn("pointR", -18 * in * Math.max(0, sin(t * 0.8F)), 0, 0);
         }
         case Understudy.CALL -> {
            // up, all of you
            float up = hold(t, 2, 12, 26, 34), beat = hold(t, 12, 14, 15, 19);
            l.arm(0, up, 128 - 40 * beat, 30, 20, -10);
            l.arm(1, up, 128 - 40 * beat, 30, 20, -10);
            l.headX -= 22 * up;
            l.bodyX -= 9 * up - 10 * beat;
         }
         case FloorMob.REEL -> {
            float in = ramp(t, 0, 4), roll = sin(t * 0.26F);
            l.bodyX = -14 * in;
            l.bodyZ = 9 * roll * in;
            l.headX = -16 * in;
            l.headZ = 16 * roll * in;
            l.arm(0, in, 24 + 14 * roll, 46, 30, 0);
            l.arm(1, in, 24 - 14 * roll, 46, 30, 0);
            l.legL = -14 * in;
            l.legR = 18 * in;
            l.kneeL = 12 * in;
            l.drop = 0.05F * in;
         }
         default -> {
         }
      }
      for (String one : new String[] {"scalpel", "saw", "hook", "needle"}) {
         if (!one.equals(tool) || grown < 0.05F) {
            p.hide(one);
         } else {
            p.size(one, grown, grown, grown);
         }
      }
      l.put(p, s * walk, age);
   }

   // ================================================================ things

   @Override
   void pose(FloorProp prop, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int state, float since) {
      switch (shape) {
         case "hall" -> hall(prop, p, partial, age, state);
         case "bowed" -> {
            bow(p, 1, 0);
            for (int i = 0; i < 6; i++) {
               float up = ramp(since, 6 + i * 7, 22 + i * 7);
               if (up < 0.03F) {
                  p.hide("shell" + i);
               } else {
                  p.size("shell" + i, 1.25F - 0.2F * up, up, 1.25F - 0.2F * up);
               }
            }
            // the ice stands as high as they bow, not as high as they were
            p.size("shell5", 1, 0.8F, 1.1F);
         }
         case "trolley" -> trolley(prop, p, partial, age, state, since);
         case "rack_long", "rack_short" -> rack(p, state, since);
         case "breath" -> breath(p, "breath", prop.level().getGameTime() + partial + state * 23);
         case "slabs" -> slabs(p, since);
         case "strip" -> strip(p, state, since);
         case "wedge" -> {
            float fill = ramp(since, 0, state);
            p.size("edge", 5, 1, 5).size("sweep", Math.max(0.05F, 5 * fill), 1, Math.max(0.05F, 5 * fill));
            if (since > state + 1) {
               p.hide("root");
            }
         }
         case "draught" -> draught(p, state, since);
         case "tongs" -> {
            float go = state == 0 ? 0 : ramp(since, 0, 120), sway = state == 0 ? 2 * sin(age * 0.03F) : 13 * hold(since, 0, 14, 90, 170) * sin(since * 0.12F) + 2 * sin(age * 0.03F);
            p.move("root", 30 * go, 0, 0).turn("root", 0.6F * sway, 0, sway);
         }
         case "flywheels" -> {
            float turn = state == 0 ? age * 4.5F * ramp(since, 0, 40) : 60 * (1 - (float)Math.exp(-since / 16));
            float rad = turn * Mth.DEG_TO_RAD;
            for (int i = 0; i < 2; i++) {
               p.turn("wheel" + i, turn, 0, 0).turn("rod" + i, 7 * sin(rad + i * 3.1F), 0, 0).move("rod" + i, 0, 0.12F * sin(rad + i * 3.1F + 1.5F), 0);
            }
         }
         case "heap" -> {
            float in = ramp(since, 0, 9) * (1 - 0.95F * ramp(since, 340, 396));
            p.size("root", 0.4F + 0.6F * in, Math.max(0.03F, in), 0.4F + 0.6F * in);
         }
         case "icicle" -> {
            float grow = ramp(since, 0, 9), fall = Math.clamp((since - 19) / 5, 0, 1), out = ramp(since, 28, 42);
            p.move("fall", 0, 7 * (1 - fall * fall) - 0.6F * fall, 0).size("fall", grow, grow * (1 - 0.8F * out), grow);
            if (out > 0.98F) {
               p.hide("fall");
            }
            float burst = ramp(since, 23, 26) * (1 - ramp(since, 32, 43));
            if (burst < 0.03F) {
               p.hide("burst");
            } else {
               p.size("burst", 0.5F + 0.5F * burst, burst, 0.5F + 0.5F * burst);
            }
         }
         default -> {
         }
      }
   }

   private static void hall(FloorProp prop, DeepArt.Pose p, float partial, float age, int state) {
      Vec3 eye = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
      double ex = eye.x - prop.getX(), ey = eye.y - prop.getY(), ez = eye.z - prop.getZ();
      for (Floor11Shapes.Group g : Floor11Shapes.GROUPS) {
         double d = Math.sqrt((g.x() - ex) * (g.x() - ex) + (g.y() - ey) * (g.y() - ey) + (g.z() - ez) * (g.z() - ez));
         String seen = g.whole() != null && d < (g.mid() == null ? 34 : 40) ? g.whole() : g.mid() != null && d < 58 ? g.mid() : g.far();
         if (g.whole() != null && !g.whole().equals(seen)) {
            p.hide(g.whole());
         }
         if (g.mid() != null && !g.mid().equals(seen)) {
            p.hide(g.mid());
         }
         if (!g.far().equals(seen)) {
            p.hide(g.far());
         }
      }
      // the rows go dark from the top
      int dark = state & 15;
      for (int row = 0; row < 12; row++) {
         if (row >= 12 - dark) {
            p.mode("rl" + row, 1);
         }
      }
      if ((state & Floor11.LAMP) == 0) {
         p.mode("workglow", 1);
      }
      p.turn("worklamp", 0.5F * sin(age * 0.021F), 0, 0.7F * sin(age * 0.027F)).turn("ropes", 0.5F * sin(age * 0.03F), 0, 0.6F * sin(age * 0.023F));
      for (int i = 0; i < 4; i++) {
         p.turn("tongs" + i, 1.2F * sin(age * 0.025F + i), 0, 1.8F * sin(age * 0.031F + i * 2));
      }
      // rime in the air near the eye
      ClientLevel level = Minecraft.getInstance().level;
      if (level != null && level.getGameTime() != dusted) {
         dusted = level.getGameTime();
         for (int i = 0; i < 2; i++) {
            level.addParticle(ParticleTypes.WHITE_ASH, eye.x + (level.random.nextDouble() - 0.5) * 22, eye.y + (level.random.nextDouble() - 0.3) * 9, eye.z + (level.random.nextDouble() - 0.5) * 22, 0, -0.01, 0);
         }
      }
   }

   private static void breath(DeepArt.Pose p, String bone, float time) {
      float u = time % 60, in = ramp(u, 0, 11) * (1 - ramp(u, 26, 46));
      if (in < 0.06F) {
         p.hide(bone);
      } else {
         p.size(bone, 0.35F + 0.85F * in, 0.35F + 0.85F * in, 1);
      }
   }

   private static void trolley(FloorProp prop, DeepArt.Pose p, float partial, float age, int state, float since) {
      float t = state == 0 ? 0 : state == 2 ? 1000 : since;
      p.turn("lamp", 0.7F * sin(age * 0.02F), 0, 0.9F * sin(age * 0.026F));
      boolean dark = t >= 200 && t < 214, gone = t >= 207;
      if (dark) {
         p.mode("glow", 1);
      }
      if (gone) {
         // nothing in it but the shape of them; the tag still swings
         p.hide("figure").hide("breath");
         p.turn("tag", 0, 0, 34 * (float)Math.exp(-Math.max(0, t - 212) / 55) * sin((t - 212) * 0.28F));
         return;
      }
      p.hide("hollow").turn("figure", 3, 0, 0);
      float breath = hold(t, 30, 36, 44, 54) + hold(t, 60, 66, 74, 84);
      if (breath < 0.05F) {
         p.hide("breath");
      } else {
         p.size("breath", 0.4F + 0.8F * breath, 0.4F + 0.8F * breath, 1);
      }
      // it takes its time to look up, and it finds whoever is watching; at last its eyes go north
      Minecraft mc = Minecraft.getInstance();
      float to = 0;
      if (mc.player != null) {
         Vec3 at = mc.player.getPosition(partial);
         to = Math.clamp((float)Math.toDegrees(Mth.atan2(at.x - prop.getX(), at.z - prop.getZ())), -72, 72);
      }
      float turn = ramp(t, 80, 130), north = ramp(t, 180, 192);
      float side = to < 0 ? -1 : 1;
      p.turn("head", 20 * (1 - turn), lerp(north, to * turn, side * 84), 3 * hold(t, 90, 120, 150, 180));
      p.move("eyes", 0.012F * side * north, 0, 0);
   }

   private static void rack(DeepArt.Pose p, int state, float since) {
      int s = state % 100;
      float from = s % 10 - 4, to = s / 10 - 4;
      boolean rolls = state >= 100;
      float go = rolls ? Math.clamp((since - 20) / 40, 0, 1) : 1, x = lerp(go, from, to);
      float shake = rolls ? hold(since, 14, 20, 56, 62) * sin(since * 2.2F) : 0, stop = rolls ? 0 : from == to ? 0.8F * hold(since, 0, 1, 1, 9) : 0;
      p.move("all", x, 0, 0).turn("all", 0, 0, 0.12F * shake + 0.3F * stop);
      if (!rolls || since > 62) {
         p.hide("warn");
      } else if (since < 20 && part(since / 6.7F) > 0.6F) {
         p.mode("warn", 1);
      }
      p.turn("wheel", 0, 0, -90 * x + (rolls ? 20 * hold(since, 0, 8, 10, 20) : 0));
   }

   private static void slabs(DeepArt.Pose p, float since) {
      for (int i = 0; i < 3; i++) {
         float t = since - (2 - i) * 1.5F, over = Math.clamp(t / (8 + i * 2), 0, 1);
         over *= over;
         float away = ramp(since, 28, 39), low = 0.98F * i;
         p.turn("s" + i, 92 * over, 0, (i - 1) * 9 * over).move("s" + i, (i - 1) * 0.16F * over, -low * over + 0.06F * i * over, (0.2F + 0.75F * i) * over).size("s" + i, 1 - 0.7F * away, 1 - 0.7F * away, Math.max(0.03F, 1 - away));
      }
   }

   private static void strip(DeepArt.Pose p, int state, float since) {
      int ticks = state / 1_000_000;
      float wide = state / 1000 % 1000 / 10.0F, length = state % 1000 / 10.0F, fill = Math.clamp(since / ticks, 0, 1);
      p.move("left", -wide / 2 + 0.5F, 0, 0).size("left", 1, 1, length).move("right", wide / 2 - 0.5F, 0, 0).size("right", 1, 1, length);
      p.size("near", wide, 1, 1).size("far", wide, 1, 1).move("far", 0, 0, length - 1);
      p.size("line", wide, 1, 1.6F).move("line", 0, 0, length * fill);
      for (int i = 0; i < 6; i++) {
         float at = (i + 0.5F) / 6;
         p.size("dash" + i, wide, 1, Math.min(2, length / 5)).move("dash" + i, 0, 0, length * at);
         if (at > fill) {
            p.hide("dash" + i);
         }
      }
      if (since > ticks + 1) {
         p.hide("root");
      }
   }

   private static void draught(DeepArt.Pose p, int state, float since) {
      boolean falls = (state & 1) != 0;
      float roof = (state & 2) != 0 ? 22.3F : 12.3F, duct = ((state >> 2) - 128) / 10.0F, open = falls ? 1 - ramp(since, 62, 74) : ramp(since, 6, 26);
      p.move("mouth", duct, roof, 0).turn("leafL", 0, 0, -78 * open).turn("leafR", 0, 0, 78 * open);
      if (falls && since > 62) {
         p.hide("edge");
      } else if (!falls && part(since / 10) > 0.7F) {
         p.mode("edge", 1);
      }
      float rime = falls ? ramp(since, 2, 40) * (1 - ramp(since, 66, 81)) : 0;
      if (rime < 0.03F) {
         p.hide("rime");
      } else {
         p.size("rime", 0.4F + 0.6F * rime, 1, 0.4F + 0.6F * rime);
      }
      for (int i = 0; i < 5; i++) {
         float u = since / 13 + i / 5.0F, down = part(u), born = since - down * 13;
         if (!falls || born < 0 || born > 60) {
            p.hide("air" + i);
         } else {
            float spread = 0.45F + 0.55F * down;
            p.move("air" + i, duct * (1 - ramp(down, 0, 0.7F)), (roof - 1.5F) * (1 - down), 0).size("air" + i, spread, 1.7F, spread * (0.5F + 0.5F * down)).turn("air" + i, 0, i * 180, 0);
         }
      }
   }
}
