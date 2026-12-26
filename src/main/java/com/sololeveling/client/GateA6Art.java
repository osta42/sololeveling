package com.sololeveling.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.sololeveling.FloorMob;
import com.sololeveling.FloorProp;
import com.sololeveling.GateA6;
import com.sololeveling.GateA6Bull;
import com.sololeveling.GateA6Maze;
import com.sololeveling.GateA6Round;
import com.sololeveling.GateA6Thread;
import com.sololeveling.GateRoll;
import com.sololeveling.HallMath;
import net.minecraft.util.Mth;
import org.joml.Vector3f;

/** How gate a6 looks alive: a white sky without weather, one thread that is always bright, and in the end an evening. */
final class GateA6Art extends FloorArt {
   private static final int IN = 1, APART = 2, END = 3, FAR = 8;
   /** How much time is left under a time limit (1 all), and what of it is drawn. */
   private float left = 1, drawn = 1, was = -1;

   private static boolean red() {
      GateRoll.Roll roll = roll();
      return roll != null && roll.red();
   }

   private static boolean dark() {
      GateRoll.Roll roll = roll();
      return roll != null && roll.twist() == GateRoll.Twist.DARKNESS;
   }

   private static float hash(int a, int b) {
      return (float)HallMath.hash(a, b, 97);
   }

   /** From 0 to 1 while the mist lifts. */
   private static float evening() {
      return mood() == END ? ramp(moodSince(), GateA6.MIST - 40, GateA6.LINE + 40) : 0;
   }

   // ---------------------------------------------------------------- the place

   private void hall(DeepArt.Pose p, float age, int state) {
      boolean second = state >= 2000;
      state %= 2000;
      this.left = state >= 1000 ? (state - 1000) / 255F : 1;
      float dt = this.was < 0 || age < this.was ? 0 : Math.min(5, age - this.was);
      this.was = age;
      this.drawn += (this.left - this.drawn) * Math.min(1, dt * .03F);
      hall(p, age, second ? "b" : "a", mood() == END ? moodSince() : -1);
   }

   /** {@code end} is how long the end has lasted, or -1. */
   static void hall(DeepArt.Pose p, float age, String on, float end) {
      p.hide(on.equals("a") ? "b" : "a");
      for (int i = 0; i < 5; i++) {
         p.move(on + "t" + i, 0, .12F * sin(age * .03F + i * 2), 0);
      }
      if (end < 0) {
         return;
      }
      // it goes slack everywhere at once
      for (int i = 0; i < 5; i++) {
         float f = Math.max(0, end - 3);
         p.move(on + "t" + i, 0, -f * f * .045F, 0);
         if (end > 26) {
            p.hide(on + "t" + i);
         }
      }
      // and then all that stands goes down, from the middle outward
      sinks(p, "n5", end, 62, 60, 40);
      for (int i = 1; i <= 3; i++) {
         sinks(p, on + "n" + i, end, 130 + i * 8, 60, 31);
      }
      sinks(p, "n0", end, 190, 60, 34);
      sinks(p, on + "o", end, 128, 50, 11);
      for (int i = 0; i < FAR; i++) {
         sinks(p, "f" + i, end, 176 + i * 13, 46, 42);
      }
   }

   private static void sinks(DeepArt.Pose p, String bone, float t, float from, float takes, float deep) {
      float f = ramp(t, from, from + takes);
      if (f >= .995F) {
         p.hide(bone);
      } else {
         p.move(bone, 0, -deep * f * f, 0);
      }
   }

   // ---------------------------------------------------------------- things

   @Override
   void pose(FloorProp prop, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int state, float since) {
      if (shape.equals("hall")) {
         this.hall(p, age, state);
      } else {
         thing(shape, p, age, state, since);
      }
   }

   static void thing(String shape, DeepArt.Pose p, float age, int state, float since) {
      switch (shape) {
         case "way" -> {
            int many = state >> 24;
            float x = 0, z = 0;
            for (int i = 0; i < GateA6Thread.CELLS; i++) {
               float on = ramp(since, i * 2, i * 2 + 8);
               if (i >= many || on < .02F) {
                  p.hide("s" + i);
                  continue;
               }
               int way = state >> 2 * i & 3;
               float dx = way == 0 ? 1 : way == 2 ? -1 : 0, dz = way == 1 ? 1 : way == 3 ? -1 : 0;
               p.move("s" + i, x, .02F * sin(age * .05F + i), z).turn("s" + i, 0, dx == 0 ? dz > 0 ? 0 : 180 : 90 * dx, 0).size("s" + i, 1, 1, on);
               x += dx * GateA6Maze.PITCH;
               z += dz * GateA6Maze.PITCH;
            }
         }
         case "strand" -> {
            boolean lit = (state & GateA6Thread.LIT) != 0;
            float x = 0, z = 0;
            for (int i = 0; i < GateA6Thread.PIECE; i++) {
               int d = state >> 5 * i & 31;
               if (d == 0) {
                  p.hide("k" + i);
                  continue;
               }
               double a = (d - 1) * Math.PI * 2 / GateA6Thread.WAYS;
               float dx = (float)Math.cos(a), dz = (float)Math.sin(a), wide = lit ? 1.7F + .5F * sin(age * .6F - i * .7F) : 1;
               p.move("k" + i, x, lit ? .06F : 0, z).turn("k" + i, 0, (float)Math.toDegrees(Math.atan2(dx, dz)), 0).size("k" + i, wide, wide, 1.02F);
               x += dx * (float)GateA6Thread.STEP;
               z += dz * (float)GateA6Thread.STEP;
            }
         }
         case "ball" -> {
            float in = ramp(since, 0, 10);
            p.move("ball", 0, .1F + .09F * sin(age * .09F) + 1.4F * (1 - in) * (1 - in), 0).turn("ball", 0, age * 1.4F, 7 * sin(age * .05F));
            p.turn("mark", 0, -age * 1.2F, 0).size("mark", 1 + .08F * sin(age * .12F), 1, 1 + .08F * sin(age * .12F));
         }
         case "stone" -> {
            if (state == 0) {
               for (int i = 0; i < 9; i++) {
                  p.hide("r" + i);
               }
               // once broken it comes back up out of the ground
               p.move("stone", 0, -6 * (1 - ramp(since, 0, 12)) * (age > since + 4 ? 1 : 0), 0);
            } else {
               p.hide("stone");
               for (int i = 0; i < 9; i++) {
                  float t = Math.min(1, since / 13), a = i * 2.4F, h = 1.6F + 3 * hash(i, 1);
                  p.move("r" + i, -Mth.cos(a) * (1 - t) * .9F, 2 * h * t * (1 - t) + (1 - t) * 1.9F, -Mth.sin(a) * (1 - t) * .9F).turn("r" + i, 260 * (1 - t) * (hash(i, 2) - .5F), 200 * (1 - t), 140 * (1 - t));
               }
            }
         }
         case "line" -> {
            boolean taut = state >= 1000;
            float l = state % 1000 / 4F, grow = taut ? 1 : ramp(since, 0, 6), wide = taut ? 1.3F + .4F * sin(age * 2.4F) : 1;
            p.size("line", wide, wide, l * grow).move("line", taut ? .05F * sin(age * 3.1F) : 0, taut ? .8F * ramp(since, 2, 12) : 0, 0);
         }
         case "straight" -> p.size("line", 1, 1, state / 4F * ramp(since, 0, 50));
         case "root" -> {
            p.hide(state == 0 ? "withy" : "stake").hide(state == 2 ? "withy" : "bobbin");
            if (state == 2) {
               p.hide("stake");
               float t = Math.min(1, since / 28), down = since > 40 ? (since - 40) * .1F : 0;
               p.move("bobbin", 0, 22 * (1 - t * t) - down, 0).turn("bobbin", since < 28 ? since * 9 : 74, 0, since < 28 ? since * 6 : 20);
            } else {
               String bone = state == 0 ? "stake" : "withy";
               float up = ramp(since, 0, 3) * (1 - ramp(since, state == 0 ? 32 : 46, state == 0 ? 45 : 59));
               p.move(bone, 0, -2.6F * (1 - up), 0);
               if (up < .02F) {
                  p.hide(bone);
               }
            }
         }
         case "ground" -> {
            // the more is cut, the fewer turns are left
            for (int i = 0; i < 6; i++) {
               if (state > 14 + (5 - i) * 15) {
                  p.hide("c" + i);
               } else {
                  p.turn("c" + i, 0, 1.4F * sin(age * (state > 60 ? .9F : .06F) + i), 0);
               }
            }
            p.turn("mark", 0, age * .5F, 0);
         }
         case "toy" -> {
            float in = ramp(since, 0, 7);
            p.size("toy", in, in, in);
            if (state == 0) {
               p.hide("fourth").turn("toy", -9, 0, -11).move("toy", 0, -.02F, 0);
            }
         }
         case "wheel" -> {
            if (state == 0) {
               p.turn("wheel", 0, 0, 24).move("wheel", 0, -.09F, 0);
            } else {
               // a little way by itself, and it lies down
               float r = 1.6F * ramp(since, 0, 34), f = ramp(since, 32, 46);
               p.move("wheel", 0, -.24F * f, r).turn("wheel", 0, 40 * f * f, 84 * f);
               p.turn("wheel", f > 0 ? 0 : (float)Math.toDegrees(r / .31F), 0, 0);
            }
         }
         default -> {
         }
      }
   }

   @Override
   void pose(FloorMob mob, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int act, float t, float walk, float step, float dying) {
      boolean runs = mob.flag(GateA6Bull.RUNNING);
      int phase = phase();
      if (mob instanceof GateA6Round) {
         // the same bull, doing one thing only
         runs = act == GateA6Round.COMES || act == GateA6Round.RUNS || act == GateA6Round.GOES;
         act = act == GateA6Round.WAITS ? GateA6Bull.FOLLOW : act == GateA6Round.STUCK ? GateA6Bull.STUCK : runs ? GateA6Bull.WALKS : act;
         phase = 1;
      }
      GateA6Poses.pose(runs, phase, mob.getId(), shape, p, age, act, t, walk, step, dying);
   }

   // ---------------------------------------------------------------- its air

   private static final int[] MILK = {0x6E7A66, 0xA3AD98, 0xC6CBB6, 0xB0BCAA, 0x93A596}, DUSK = {0x1C2826, 0x2A3A38, 0x3C504C, 0x2C403E, 0x1C2C2E}, BRUISE = {0x241A20, 0x3A2A32, 0x5C4450, 0x42303E, 0x2A1E2A}, GOLD = {0x8C8058, 0xC8B478, 0xF2D69A, 0xB9C4B4, 0x7FA2BC};

   private static int fade(int colour, float share) {
      return (int)(255 * Math.clamp(share, 0, 1)) << 24 | colour & 0xFFFFFF;
   }

   /** How much of the day is gone: with the time under a limit, a little with him. */
   private float late() {
      return Math.max(dark() ? 1 : 0, (1 - this.drawn) * .85F);
   }

   @Override
   void sky(GateSky sky) {
      float evening = evening(), late = this.late();
      boolean red = red();
      int[] dome = new int[5];
      for (int i = 0; i < 5; i++) {
         int c = GateSky.mix(red ? BRUISE[i] : MILK[i], DUSK[i], red ? late * .6F : late);
         dome[i] = GateSky.mix(c, GOLD[i], evening);
      }
      sky.dome(dome);
      // a sun like a coin behind paper, in the north-west; later low and gold in the west
      double yaw = 145 - 35 * evening, high = 26 - 12 * late - 17 * evening;
      int sun = GateSky.mix(red ? 0x7A3A44 : GateSky.mix(0xF6F4E6, 0x9FB0A4, late), 0xFFE2A0, evening), glow = GateSky.mix(red ? 0x6A3844 : 0xE6E6D2, 0xFFC87A, evening);
      sky.disc(yaw, high, 2.1 + 1.2 * evening, fade(sun, .95F), 9 + 14 * evening, fade(glow, (.55F - .3F * late) + .2F * evening));
      // no cloud, only depth
      int haze = fog();
      sky.bank(-4, 5, 1.5, fade(haze, .5F * (1 - evening)), .05, 3);
      if (evening > 0) {
         // it was a meadow, with low hills behind it
         sky.bank(-6, 5.4, 2.6, fade(0x8C9E92, evening), 0, 9);
         sky.bank(-6, 3.0, 2.2, fade(0x7C8C5E, evening), 0, 21);
         sky.bank(14, 17, 2.4, fade(0xFFE4B8, evening * .35F), .12, 33);
      }
   }

   @Override
   int fog() {
      float late = this.late();
      int c = red() ? GateSky.mix(0x5C4450, 0x3A2C36, late) : GateSky.mix(0xC2C8B4, 0x34463F, late);
      if (mood() == IN || mood() == APART) {
         c = GateSky.mix(c, 0x9AA694, red() ? .1F : .3F * (1 - late));
      }
      return GateSky.mix(c, 0xEBD4A0, evening()) & 0xFFFFFF;
   }

   @Override
   float fogNear() {
      return dark() ? 18 : 52 + 60 * evening();
   }

   @Override
   float fogFar() {
      return (dark() ? 130 : 215) + 160 * evening();
   }

   /** The same light everywhere, without shadows; a little less of it under the hedges. */
   @Override
   void light(float lit, float sky, Vector3f c) {
      float late = this.late(), shade = .80F + .20F * sky;
      Vector3f day = red() ? new Vector3f(.80F, .66F, .70F) : new Vector3f(.94F, .97F, .88F);
      day.lerp(red() ? new Vector3f(.54F, .44F, .50F) : new Vector3f(.48F, .58F, .56F), late);
      day.mul(shade);
      c.set(day.x + (1.05F - day.x) * lit * .8F, day.y + (.96F - day.y) * lit * .8F, day.z + (.80F - day.z) * lit * .7F);
      c.lerp(new Vector3f(1.08F, .97F, .76F), evening());
      c.set(Math.max(c.x, .40F), Math.max(c.y, .40F), Math.max(c.z, .40F));
   }
}
