package com.sololeveling.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.sololeveling.Floor07Beast;
import com.sololeveling.Floor07Coacher;
import com.sololeveling.Floor07Halter;
import com.sololeveling.Floor07Shapes;
import com.sololeveling.Floor07Stilt;
import com.sololeveling.Floor07Wheeler;
import com.sololeveling.FloorMob;
import com.sololeveling.FloorProp;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.joml.Vector3f;

/** How floor 7 moves: ripples over black water, what comes up out of them, and the king's carriage. */
final class Floor07Art extends FloorArt {
   private static final float TAU = (float)(Math.PI * 2);
   /** The water's face over a beast's feet, and a little more, so that no shader's waves drown the line. */
   private static final float FACE = 0.48F;

   @Override
   int fog() {
      return 0x070B0B;
   }

   @Override
   float fogNear() {
      return 45.0F;
   }

   @Override
   float fogFar() {
      return 210.0F;
   }

   @Override
   void light(float lit, float sky, Vector3f colours) {
      // silver-green in the dark, warm only close to a lamp
      colours.set(0.23F + 0.92F * lit, 0.29F + 0.84F * lit, 0.29F + 0.7F * lit);
   }

   // ---------------------------------------------------------------- creatures

   @Override
   void pose(FloorMob mob, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int act, float t, float walk, float step, float dying) {
      if (mob instanceof Floor07Stilt stilt) {
         stilt(stilt, p, age, act, t, walk, step, dying);
         return;
      }
      if (!(mob instanceof Floor07Beast beast)) {
         return;
      }
      float yaw = Mth.rotLerp(partial, mob.yBodyRotO, mob.yBodyRot);
      p.turn("ripple", 0, yaw, 0);
      if (shape.equals("coacher")) {
         if (beast.under()) {
            p.hide("all");
         } else {
            coacher((Floor07Coacher)beast, p, partial, age, act, t, walk, step, dying);
         }
         ripple(beast, p, partial, yaw, act, t, age, 36, 24, 1);
      } else if (shape.equals("wheeler")) {
         if (beast.under()) {
            p.hide("aall").hide("ball").hide("join");
         } else {
            wheeler((Floor07Wheeler)beast, p, partial, age, act, t, walk, step, dying);
         }
         wave(p, act, t, age);
         ripple(beast, p, partial, yaw, act, t, age, 36, 24, 2);
      } else {
         if (beast.under()) {
            p.hide("all");
         } else {
            halter((Floor07Halter)beast, p, age, act, t, walk, dying);
         }
         strap((Floor07Halter)beast, p, partial, yaw, act, t, age);
         ripple(beast, p, partial, yaw, act, t, age, 0, 0, 1);
      }
   }

   /** Hair and harness that never came out of the water, a horse's breath, and its four legs. */
   private static void horse(DeepArt.Pose p, String b, float age, float walk, float step, float seed) {
      for (int i = 0; i < 11; i++) {
         p.turn(b + "m" + i, sin(age * 0.055F + i * 0.45F + seed) * 11 - 6 * walk, 0, sin(age * 0.043F + i * 0.8F + seed) * 12);
         p.turn(b + "m" + i + "b", sin(age * 0.055F + i * 0.45F + seed - 0.9F) * 18 - 8 * walk, 0, sin(age * 0.043F + i * 0.8F + seed - 0.8F) * 18);
      }
      for (int i = 0; i < 6; i++) {
         p.turn(b + "t" + i, sin(age * 0.05F - i * 0.6F + seed) * 6 - walk * 5, sin(age * 0.041F - i * 0.7F + seed) * 7, 0);
      }
      for (int i = 0; i < 2; i++) {
         p.turn(b + "strap" + i, sin(age * 0.05F + i * 2 + seed) * 12, 0, sin(age * 0.06F + i + seed) * 14).turn(b + "strap" + i + "b", sin(age * 0.05F + i * 2 + seed - 1) * 18, 0, sin(age * 0.06F + i + seed - 1) * 20);
      }
      p.turn(b + "bell", sin(age * 0.07F + seed) * 6 + sin(step * 2) * 14 * walk, 0, 0);
      p.move(b + "body", 0, sin(age * 0.07F + seed) * 0.02F + Math.abs(sin(step)) * 0.07F * walk, 0);
      p.turn(b + "n0", sin(age * 0.04F + seed) * 2 + sin(step * 2) * 4 * walk, sin(age * 0.021F + seed) * 5, 0).turn(b + "n1", sin(age * 0.04F + seed - 0.7F) * 2, sin(age * 0.021F + seed - 0.6F) * 5, 0)
         .turn(b + "head", sin(age * 0.04F + seed - 1.4F) * 3 - sin(step * 2) * 3 * walk, sin(age * 0.021F + seed - 1.2F) * 5, 0).turn(b + "jaw", 2 + sin(age * 0.07F + seed) * 2, 0, 0);
      String[] legs = {"fl", "hr", "fr", "hl"};
      for (int i = 0; i < 4; i++) {
         float phase = step + (i < 2 ? 0 : (float)Math.PI) + (i % 2) * 0.5F, swing = sin(phase), lift = Math.max(0, sin(phase + (float)Math.PI / 2)) * walk;
         boolean fore = i % 2 == 0;
         p.turn(b + legs[i] + "0", -swing * 25 * walk - lift * (fore ? 14 : 8), 0, 0).turn(b + legs[i] + "1", lift * (fore ? 48 : -34), 0, 0).turn(b + legs[i] + "2", lift * (fore ? 26 : 34) + swing * 8 * walk, 0, 0);
      }
   }

   private static void fold(DeepArt.Pose p, String b, String leg, float k) {
      boolean fore = leg.charAt(0) == 'f';
      p.turn(b + leg + "0", fore ? -62 * k : -48 * k, 0, 0).turn(b + leg + "1", fore ? 112 * k : 74 * k, 0, 0).turn(b + leg + "2", fore ? 40 * k : -30 * k, 0, 0);
   }

   private static void coacher(Floor07Coacher mob, DeepArt.Pose p, float partial, float age, int act, float t, float walk, float step, float dying) {
      float seed = mob.getId() * 1.7F % 7;
      horse(p, "", age, walk, step, seed);
      if (dying > 0) {
         float kneel = ramp(dying, 0, 0.35F), sink = ramp(dying, 0.3F, 1);
         fold(p, "", "fl", kneel);
         fold(p, "", "fr", kneel * 0.94F);
         fold(p, "", "hl", sink);
         fold(p, "", "hr", sink * 0.95F);
         p.turn("all", kneel * 14 * (1 - sink), 0, sink * 7).turn("n0", 18 * kneel, 0, 0).turn("n1", 14 * kneel, 0, 0).turn("head", 10 * kneel, 0, 0);
         melt(p, "all", mob.dry(), kneel * 0.55F, sink, 3.4F);
         return;
      }
      switch (act) {
         case FloorMob.SLEEP -> {
            // in harness, before its hour: up it comes, and only the head follows the hunter
            float up = ramp(mob.emerged(partial), 0, 34);
            p.move("all", 0, -2.9F * (1 - up), 0).turn("n0", 22 * (1 - up), sin(age * 0.03F + seed) * 8, 0).turn("head", 12 * (1 - up), 0, 0);
         }
         case FloorMob.WAKE -> {
            float k = hold(t, 0, 8, 14, 24);
            p.turn("body", 5 * k, 0, 0).turn("n0", 20 * k, 0, 0).turn("n1", 12 * k, 0, 0).turn("fl0", -14 * k, 0, 0).turn("hr0", 16 * k, 0, 0).move("all", 0, -0.1F * k, 0.14F * k);
         }
         case FloorMob.REST -> {
            if (mob.flag(0)) {
               // it has lost them: past the blinkers it sees nothing
               p.turn("n0", -4, sin(age * 0.36F) * 24, 0).turn("n1", 0, sin(age * 0.36F - 0.5F) * 15, 0).turn("head", 0, sin(age * 0.36F - 1) * 18, sin(age * 0.36F) * 8);
            }
         }
         case FloorMob.REEL -> {
            float k = hold(t, 0, 4, 10, 18);
            p.turn("all", 0, 0, 9 * k).turn("body", 6 * k, 0, 0).turn("n0", 16 * k, 28 * k, 0).turn("head", 0, 26 * k, 14 * k);
            fold(p, "", "fl", 0.35F * k);
         }
         case Floor07Beast.UP -> rise(p, "", t);
         case Floor07Beast.FLUNG -> {
            // thrown out on its side, legs beating
            float up = ramp(t, 0, 5), down = 1 - ramp(t, 28, 38), fly = hold(t, 0, 5, 6, 12);
            p.move("all", 0, -1.6F * (1 - up) + 1.5F * fly + 0.45F * down * up, 0).turn("all", -10 * fly, 0, 82 * up * down);
            for (int i = 0; i < 4; i++) {
               String l = new String[] {"fl", "fr", "hl", "hr"}[i];
               p.turn(l + "0", sin(age * 0.55F + i * 1.7F) * 22 * down - 14 * down, 0, 0).turn(l + "1", (sin(age * 0.55F + i * 1.7F - 1) * 24 + 26) * down * (i < 2 ? 1 : -1), 0, 0);
            }
            p.turn("n0", -10 * down, sin(age * 0.3F) * 12 * down, 0).turn("n1", -8 * down, 0, 0).turn("head", 0, sin(age * 0.3F - 1) * 18 * down, 0).turn("jaw", 16 * down, 0, 0);
         }
         case Floor07Beast.DIVE -> {
            float k = ramp(t, 0, 7), d = ramp(t, 4, 14);
            fold(p, "", "fl", k);
            fold(p, "", "fr", k);
            fold(p, "", "hl", d);
            fold(p, "", "hr", d);
            p.turn("all", 16 * k, 0, 0).move("all", 0, -0.5F * k - 2.7F * d, 0.4F * d).turn("n0", 18 * k, 0, 0).turn("n1", 12 * k, 0, 0);
         }
         case Floor07Coacher.FORELEGS -> {
            // rears, one hoof, and the other
            float up = ramp(t, 0, 10), one = ramp(t, 11, 14), two = ramp(t, 22, 26), again = hold(t, 14, 21, 23, 26), off = 1 - ramp(t, 28, 40);
            float rear = up * (1 - 0.55F * one) + 0.25F * again - two * 0.35F;
            p.turn("body", -38 * Math.max(0, rear) * off, 0, 0).turn("n0", (18 * up - 16 * one + 10 * again) * off, 0, 0).turn("n1", 14 * up * off, 0, 0).turn("head", 16 * up * off, 0, 0).turn("jaw", 14 * up * off, 0, 0);
            float left = up * (1 - one), right = up * (1 - two);
            p.turn("fl0", (-58 * up + 8 * one) * off * (1 - two), 0, 0).turn("fl1", 92 * left * off, 0, 0).turn("fl2", 30 * left * off, 0, 0);
            p.turn("fr0", (-66 * up + 14 * two) * off, 0, 0).turn("fr1", 100 * right * off, 0, 0).turn("fr2", 34 * right * off, 0, 0);
            p.turn("hl0", 9 * up * off, 0, 0).turn("hr0", 13 * up * off, 0, 0).move("all", 0, 0, 0.3F * (one + two) * 0.5F * off);
         }
         case Floor07Coacher.KICK -> {
            float lean = hold(t, 0, 12, 20, 30), draw = hold(t, 4, 13, 14, 16), out = hold(t, 14, 16, 19, 27);
            p.turn("n0", 34 * lean, 0, 0).turn("n1", 18 * lean, 0, 0).turn("head", -8 * lean, 0, 0).turn("all", 9 * lean + 6 * out, 0, 0).move("all", 0, 0.12F * out, 0.3F * lean);
            for (String l : new String[] {"hl", "hr"}) {
               p.turn(l + "0", -40 * draw + 66 * out, 0, l.equals("hl") ? -5 * out : 5 * out).turn(l + "1", 62 * draw + 22 * out, 0, 0).turn(l + "2", 40 * out, 0, 0);
            }
            p.turn("fl0", -9 * lean - 6 * out, 0, 0).turn("fr0", -9 * lean - 6 * out, 0, 0);
         }
         case Floor07Coacher.PLUNGE -> {
            // gathers itself on its haunches, leaps, and goes in nose first, the tail last
            float sit = hold(t, 0, 6, 7, 10), leap = hold(t, 7, 11, 11.5F, 15), in = ramp(t, 10, 18);
            p.turn("body", -20 * sit, 0, 0).turn("all", -16 * leap + 52 * in, 0, 0).move("all", 0, -0.3F * sit + 0.95F * leap - 3.6F * in, -0.3F * sit + 0.9F * leap + 1.5F * in);
            p.turn("n0", 26 * sit - 14 * leap + 20 * in, 0, 0).turn("n1", 14 * sit - 8 * leap + 14 * in, 0, 0).turn("head", 14 * sit + 18 * in, 0, 0).turn("jaw", 12 * leap, 0, 0);
            fold(p, "", "fl", 0.75F * sit + 0.9F * in);
            fold(p, "", "fr", 0.6F * sit + 0.8F * in);
            for (String l : new String[] {"hl", "hr"}) {
               p.turn(l + "0", -30 * sit + 58 * Math.max(leap, in), 0, 0).turn(l + "1", 44 * sit + 14 * in, 0, 0).turn(l + "2", -16 * sit + 34 * Math.max(leap, in), 0, 0);
            }
         }
         default -> {
         }
      }
   }

   /** Out of the water, forefeet first. */
   private static void rise(DeepArt.Pose p, String b, float t) {
      float up = ramp(t, 0, 6), back = 1 - ramp(t, 7, 16);
      p.move(b + "all", 0, -2.8F * (1 - up) + 0.35F * hold(t, 2, 6, 7, 12), 0).turn(b + "body", -46 * back, 0, 0).turn(b + "n0", 14 * back, 0, 0).turn(b + "head", 20 * back, 0, 0).turn(b + "jaw", 20 * back, 0, 0);
      fold(p, b, "fl", 0.9F * back);
      fold(p, b, "fr", 0.7F * back);
   }

   /** Water takes it as if there were no floor; on stone it runs out flat, as black water. */
   private static void melt(DeepArt.Pose p, String bone, boolean dry, float kneel, float sink, float deep) {
      if (dry) {
         p.move(bone, 0, -kneel * 0.6F, 0).size(bone, 1 + 0.6F * sink, Math.max(0.015F, 1 - sink), 1 + 0.45F * sink);
      } else {
         p.move(bone, 0, -kneel - deep * sink, 0);
      }
   }

   private static void both(DeepArt.Pose p, float x, float z, float y, float ahead) {
      // the join hangs higher than the feet it turns about
      float a = x * (float)(Math.PI / 180), b = z * (float)(Math.PI / 180), h = 1.71F;
      p.turn("aall", x, 0, z).turn("ball", x, 0, z).turn("join", x, 0, z);
      p.move("aall", 0, y - 0.68F * Mth.sin(b), ahead).move("ball", 0, y + 0.68F * Mth.sin(b), ahead).move("join", -h * Mth.sin(b), y + h * (Mth.cos(a) * Mth.cos(b) - 1), ahead + h * Mth.sin(a));
   }

   private static void wheeler(Floor07Wheeler mob, DeepArt.Pose p, float partial, float age, int act, float t, float walk, float step, float dying) {
      horse(p, "a", age, walk, step, 1);
      horse(p, "b", age * 1.07F, walk, step + 0.9F, 4);
      // two heads that never look the same way
      p.turn("an0", 0, 11 + sin(age * 0.027F) * 9, 0).turn("ahead", 0, 9 * sin(age * 0.031F), 0).turn("bn0", 0, -11 + sin(age * 0.023F + 2) * 9, 0).turn("bhead", 0, 9 * sin(age * 0.029F + 1), 0);
      p.turn("pole", sin(age * 0.05F) * 1.5F + sin(step * 2) * 2 * walk, sin(step) * 3 * walk, 0);
      if (dying > 0) {
         float first = ramp(dying, 0, 0.3F), look = ramp(dying, 0.22F, 0.4F), second = ramp(dying, 0.4F, 0.62F), sink = ramp(dying, 0.58F, 1);
         p.turn("an0", 34 * first, -11 * first, 0).turn("an1", 24 * first, 0, 0).turn("ahead", 12 * first, 0, 0);
         p.turn("bn0", 28 * second, -26 * look, 0).turn("bn1", 12 * second, -18 * look, 0).turn("bn2", 16 * second, -14 * look, 0).turn("bhead", 6 * second, -10 * look, -10 * second);
         for (String l : new String[] {"fl", "fr"}) {
            fold(p, "a", l, first);
            fold(p, "b", l, second);
         }
         both(p, 9 * second * (1 - sink), -5 * first * (1 - second), 0, 0);
         melt(p, "aall", mob.dry(), 0.5F * second, sink, 3.8F);
         melt(p, "ball", mob.dry(), 0.5F * second, sink, 3.8F);
         p.move("join", 0, -0.5F * second - (mob.dry() ? 1.7F : 3.8F) * sink, 0);
         if (mob.dry()) {
            p.size("join", 1 + 0.6F * sink, Math.max(0.015F, 1 - sink), 1 + 0.45F * sink);
         }
         return;
      }
      switch (act) {
         case FloorMob.SLEEP -> both(p, 0, 0, -3.3F * (1 - ramp(mob.emerged(partial), 0, 38)), 0);
         case FloorMob.WAKE -> {
            float k = hold(t, 0, 8, 14, 24);
            both(p, 3 * k, 0, 0, 0.2F * k);
            p.turn("an0", 22 * k, 0, 0).turn("bn0", 16 * k, 0, 0);
         }
         case FloorMob.REEL -> {
            float k = hold(t, 0, 4, 10, 18);
            both(p, 0, 6 * k, 0, 0);
            p.turn("an0", 12 * k, 26 * k, 0).turn("bn0", 20 * k, 14 * k, 0);
         }
         case Floor07Beast.UP -> {
            float up = ramp(t, 0, 7), back = 1 - ramp(t, 8, 16);
            both(p, -24 * back, 0, -3.2F * (1 - up) + 0.3F * hold(t, 2, 7, 8, 13), 0.5F * back);
            for (String l : new String[] {"fl", "fr"}) {
               fold(p, "a", l, 0.9F * back);
               fold(p, "b", l, 0.7F * back);
            }
            p.turn("an0", 8 * back, 14 * back, 0).turn("bn0", 4 * back, -14 * back, 0).turn("ajaw", 20 * back, 0, 0).turn("bjaw", 20 * back, 0, 0).turn("pole", -12 * back, 0, 0);
         }
         case Floor07Beast.FLUNG -> {
            float up = ramp(t, 0, 6), down = 1 - ramp(t, 27, 38), fly = hold(t, 0, 5, 6, 12);
            both(p, 0, 32 * up * down, -2.0F * (1 - up) + 0.9F * fly, 0);
            for (int i = 0; i < 4; i++) {
               String l = new String[] {"fl", "fr", "hl", "hr"}[i];
               p.turn("b" + l + "0", (sin(age * 0.5F + i * 1.7F) * 20 - 14) * down, 0, 0).turn("b" + l + "1", (sin(age * 0.5F + i * 1.7F - 1) * 24 + 26) * down * (i < 2 ? 1 : -1), 0, 0);
            }
            p.turn("an0", 20 * down, 20 * down, 0).turn("bn0", -8 * down, sin(age * 0.3F) * 16 * down, 0);
         }
         case Floor07Beast.DIVE -> {
            float k = ramp(t, 0, 7), d = ramp(t, 4, 14);
            both(p, 10 * k, 0, -0.5F * k - 3.1F * d, 0.4F * d);
            for (String l : new String[] {"fl", "fr", "hl", "hr"}) {
               fold(p, "a", l, l.charAt(0) == 'f' ? k : d);
               fold(p, "b", l, l.charAt(0) == 'f' ? k : d);
            }
            p.turn("an0", 18 * k, 0, 0).turn("bn0", 18 * k, 0, 0);
         }
         case Floor07Wheeler.POLE -> {
            // drawn back to one side, then all the way round before it
            float side = mob.flag(1) ? 1 : -1, back = ramp(t, 0, 16), sweep = ramp(t, 17, 24), off = 1 - ramp(t, 28, 40);
            p.turn("pole", -6 * back * off, side * (92 * back - 176 * sweep) * off, 0);
            both(p, 0, -side * (5 * back - 10 * sweep) * off, 0, 0.3F * sweep * off);
            // the necks rise out of its way
            p.turn("an0", -20 * back * off, 0, 0).turn("bn0", -20 * back * off, 0, 0).turn("an1", -8 * back * off, 0, 0).turn("bn1", -8 * back * off, 0, 0).turn("ahead", 22 * back * off, side * 12 * back * off, 0).turn("bhead", 22 * back * off, side * 12 * back * off, 0);
         }
         case Floor07Wheeler.HEADS -> {
            bite(p, "a", hold(t, 0, 10, 11, 14), hold(t, 11, 14, 17, 26));
            bite(p, "b", hold(t, 14, 24, 25, 28), hold(t, 25, 28, 31, 40));
         }
         case Floor07Wheeler.WAVE -> {
            float k = hold(t, 0, 16, 25, 40), push = hold(t, 24, 27, 30, 42);
            for (String b : new String[] {"a", "b"}) {
               p.turn(b + "n0", 40 * k, 0, 0).turn(b + "n1", 22 * k - 14 * push, 0, 0).turn(b + "n2", 6 * k - 20 * push, 0, 0).turn(b + "head", -34 * k - 10 * push, 0, 0);
               fold(p, b, "fl", 0.16F * k);
            }
            both(p, 5 * k, 0, 0, -0.35F * k + 0.8F * push);
         }
         case Floor07Wheeler.CATCH -> {
            // the pole sinks into the water, the haunches gather, then both step in under it
            float low = ramp(t, 0, 16), in = ramp(t, 21, 25), off = 1 - ramp(t, 32, 46), back = low * (1 - in);
            p.turn("pole", (17 * low - 12 * in) * off, 0, 0);
            both(p, (5 * back + 3 * in) * off, 0, -0.22F * back * off, (-0.55F * back + 0.55F * in) * off);
            for (String b : new String[] {"a", "b"}) {
               float s = b.equals("a") ? 1 : -1;
               p.turn(b + "n0", (-18 * back + 8 * in) * off, s * 9 * low * off, 0).turn(b + "n1", (-10 * back + 6 * in) * off, 0, 0).turn(b + "head", (24 * back - 4 * in) * off, 0, 0).turn(b + "jaw", 14 * in * off, 0, 0);
               p.turn(b + "hl0", -14 * back * off, 0, 0).turn(b + "hr0", -14 * back * off, 0, 0).turn(b + "fl0", (12 * back - 30 * in) * off, 0, 0).turn(b + "fr0", (12 * back - 18 * in) * off, 0, 0).turn(b + "fl1", 30 * in * off, 0, 0);
            }
         }
         case Floor07Wheeler.HANG -> {
            // up with whoever hangs there, a dip to swing, and the fling
            float hung = Floor07Wheeler.HUNG, up = ramp(t, 0, 7), dip = hold(t, hung - 10, hung - 3, hung - 2, hung + 2), fling = hold(t, hung - 2, hung + 2, hung + 5, hung + 17), off = 1 - ramp(t, hung + 4, hung + 17), shake = sin(age * 0.8F) * 3 * up * off;
            p.turn("pole", -36 * up * off + 22 * dip - 34 * fling + shake, shake * 0.8F, 0);
            both(p, -5 * up * off + 7 * dip - 9 * fling, 0, 0.1F * fling, -0.15F * up * off - 0.3F * dip + 0.4F * fling);
            for (String b : new String[] {"a", "b"}) {
               float s = b.equals("a") ? 1 : -1;
               p.turn(b + "n0", 14 * up * off + 14 * dip - 26 * fling, s * 15 * up * off, 0).turn(b + "n1", 8 * dip - 16 * fling, s * 7 * up * off, 0).turn(b + "head", -10 * up * off - 12 * fling, -s * 12 * up * off, shake * s).turn(b + "jaw", 18 * fling, 0, 0);
               fold(p, b, "fl", 0.35F * fling);
               fold(p, b, "fr", 0.28F * fling);
            }
         }
         case Floor07Wheeler.RUN -> {
            // paws the bed, heads go down, and then eight legs at full stretch
            float low = ramp(t, 0, 18), at = Floor07Wheeler.RUN_AT, go = ramp(t, at - 2, at + 4), paw = hold(t, 2, 6, 16, 22) * Math.max(0, sin(t * 0.75F));
            both(p, 4 * low + 2 * go, sin(t * 0.45F) * 3 * go, -0.18F * low + 0.14F * go * Math.abs(sin(t * 0.45F)), -0.4F * low + 0.5F * go);
            for (String b : new String[] {"a", "b"}) {
               p.turn(b + "n0", 30 * low, 0, 0).turn(b + "n1", 16 * low - 10 * go, 0, 0).turn(b + "n2", -8 * go, 0, 0).turn(b + "head", -26 * low - 6 * go, 0, 0).turn(b + "jaw", 10 * go, 0, 0);
               for (int i = 0; i < 4; i++) {
                  String l = b + new String[] {"fl", "fr", "hl", "hr"}[i];
                  float phase = t * 0.9F + (i < 2 ? 0 : 2.3F) + (i % 2) * 0.6F + (b.equals("a") ? 0 : 0.5F), lift = Math.max(0, Mth.cos(phase));
                  p.turn(l + "0", -sin(phase) * 26 * go - lift * 10 * go, 0, 0).turn(l + "1", (i < 2 ? 44 : -30) * lift * go, 0, 0);
               }
            }
            p.turn("afl0", -34 * paw, 0, 0).turn("afl1", 52 * paw, 0, 0).turn("bfr0", -30 * paw, 0, 0).turn("bfr1", 46 * paw, 0, 0).turn("pole", 5 * low, 0, 0);
         }
         case Floor07Wheeler.STUCK -> {
            float k = hold(t, 0, 8, 40, 50), pull = sin(age * 0.24F) * 10 * k;
            p.turn("an0", 8 * k, 34 * k + pull, 0).turn("an1", 0, 22 * k, 0).turn("ahead", 0, 18 * k, 16 * k).turn("bn0", 8 * k, -34 * k + pull, 0).turn("bn1", 0, -22 * k, 0).turn("bhead", 0, -18 * k, -16 * k);
            p.turn("pole", 8 * k, sin(age * 0.24F + 1) * 12 * k, 0).turn("ajaw", 14 * k, 0, 0).turn("bjaw", 14 * k, 0, 0);
            both(p, 0, sin(age * 0.24F) * 4 * k, 0, 0);
            p.turn("afl0", -22 * k - pull, 0, 8 * k).turn("bfr0", -22 * k + pull, 0, -8 * k);
         }
         default -> {
         }
      }
   }

   private static void bite(DeepArt.Pose p, String b, float back, float down) {
      p.turn(b + "n0", -24 * back + 34 * down, 0, 0).turn(b + "n1", -14 * back + 16 * down, 0, 0).turn(b + "n2", 10 * back - 6 * down, 0, 0).turn(b + "head", 26 * back - 20 * down, 0, 0).turn(b + "jaw", 28 * back * 0.6F + 26 * down, 0, 0)
         .turn(b + "body", -5 * back + 5 * down, 0, 0);
   }

   /** The wave: drawn back, stood up, and let go. */
   private static void wave(DeepArt.Pose p, int act, float t, float age) {
      if (act == Floor07Wheeler.RUN) {
         // the same water thrown aside instead: a wedge at its breast, running with it
         float grow = ramp(t, 6, Floor07Wheeler.RUN_AT), go = ramp(t, Floor07Wheeler.RUN_AT - 2, Floor07Wheeler.RUN_AT + 5);
         for (int i = 0; i < 9; i++) {
            int out = i - 4;
            float a = Math.abs(out);
            p.move("w" + i, -out * 0.7F * (1 - go), 0.36F, 2.0F - a * 0.55F).turn("w" + i, 0, 29 * Math.signum(out) * go, 0)
               .size("w" + i, 1.14F, Math.max(0.03F, (0.16F * grow + (1.15F - 0.13F * a) * go) * (1 + 0.14F * sin(age * 0.7F + i * 1.3F))), 0.7F + 0.6F * go);
         }
         return;
      }
      float far = 2 + Math.max(0, t - Floor07Wheeler.WAVE_AT) * (float)Floor07Wheeler.WAVE_PACE;
      if (act != Floor07Wheeler.WAVE || far > Floor07Wheeler.WAVE_FAR + 2 || t < 4) {
         p.hide("wave");
         return;
      }
      float tall = 0.12F + 0.88F * ramp(t, 8, Floor07Wheeler.WAVE_AT), off = 1 - ramp(far, (float)Floor07Wheeler.WAVE_FAR - 1.5F, (float)Floor07Wheeler.WAVE_FAR + 2);
      for (int i = 0; i < 9; i++) {
         float edge = Math.abs(i - 4) * 0.13F;
         p.move("w" + i, 0, 0.36F, far + 0.9F * (1 - ramp(t, 4, 22)) - edge).size("w" + i, 1, Math.max(0.03F, tall * off * (1 + 0.12F * sin(age * 0.5F + i * 1.3F))), 0.7F + 0.5F * tall);
      }
   }

   private static void halter(Floor07Halter mob, DeepArt.Pose p, float age, int act, float t, float walk, float dying) {
      float seed = mob.getId() * 1.3F % 6;
      for (int i = 0; i < 5; i++) {
         p.turn("u" + i, sin(age * 0.08F - i * 0.7F + seed) * 5 + walk * (i == 1 || i == 2 ? 12 : -4), 0, sin(age * 0.063F - i * 0.8F + seed) * 6);
      }
      for (int i = 0; i < 8; i++) {
         p.turn("d" + i, sin(age * 0.05F - i * 0.5F + seed) * 1.5F, sin(age * (0.07F + 0.0F) - i * 0.75F + seed) * (10 + 14 * walk), 0);
      }
      for (int i = 0; i < 9; i++) {
         p.turn("f" + i, sin(age * 0.11F + i * 0.7F) * 14, sin(age * 0.09F + i * 1.1F) * 14, 0);
      }
      p.turn("head", sin(age * 0.05F + seed) * 5, sin(age * 0.037F + seed) * 12, sin(age * 0.041F + seed) * 6);
      p.turn("cheekLe", sin(age * 0.07F) * 16, 0, sin(age * 0.06F + 1) * 14).turn("cheekRe", sin(age * 0.07F + 1) * 16, 0, sin(age * 0.06F) * 14);
      if (dying > 0) {
         // the light runs out of it, and an empty halter drops
         float out = ramp(dying, 0, 0.5F), drop = ramp(dying, 0.35F, 0.8F), gone = ramp(dying, 0.75F, 1);
         for (int i = 0; i < 8; i++) {
            float k = Math.max(0.03F, 1 - ramp(out, (7 - i) * 0.08F, (7 - i) * 0.08F + 0.4F));
            p.size("d" + i, k, k, 1);
         }
         for (int i = 0; i < 5; i++) {
            p.turn("u" + i, (i == 0 ? 0 : 20) * drop, 0, 7 * drop);
         }
         p.turn("head", 34 * drop, 0, 58 * drop).move("all", 0, -0.35F * drop - 0.8F * gone, 0).mode("u0", 1);
         return;
      }
      float open = 0;
      switch (act) {
         case FloorMob.REEL -> {
            float k = hold(t, 0, 4, 10, 18);
            p.turn("u0", -22 * k, 0, 24 * k).turn("head", 0, 40 * k, 30 * k);
         }
         case Floor07Beast.UP -> {
            float k = 1 - ramp(t, 0, 9);
            p.move("all", 0, -2.4F * k, 0).turn("u1", -20 * hold(t, 2, 6, 8, 15), 0, 0);
         }
         case Floor07Beast.FLUNG -> {
            float k = ramp(t, 0, 4) * (1 - ramp(t, 28, 38));
            p.move("all", 0, 0.9F * hold(t, 0, 5, 6, 13), 0).turn("u1", 34 * k, 0, 16 * k).turn("u2", 40 * k, sin(age * 0.4F) * 30 * k, 0).turn("head", 0, sin(age * 0.4F) * 40 * k, 40 * k);
         }
         case Floor07Beast.DIVE -> {
            float k = ramp(t, 0, 13);
            p.turn("u0", 40 * k, 0, 0).turn("u2", 24 * k, 0, 0).move("all", 0, -2.2F * k * k, 0.5F * k);
         }
         case Floor07Halter.LOOP -> {
            float back = hold(t, 0, 11, 12, 15), out = hold(t, 12, 15, 18, 27);
            open = back;
            p.turn("u1", -16 * back + 22 * out, 0, 0).turn("u2", -14 * back + 14 * out, 0, 0).turn("u3", -10 * back, 0, 0).turn("head", 24 * back - 12 * out, 0, 0);
         }
         case Floor07Halter.NIP -> {
            float back = hold(t, 0, 9, 10, 12), out = hold(t, 10, 12, 14, 21);
            open = 0.35F * back;
            p.turn("u1", -12 * back + 24 * out, 0, 0).turn("u3", 12 * out, 0, 0).turn("head", 10 * back, 0, 0);
            for (int i = 0; i < 9; i++) {
               float a = TAU * i / 9;
               p.turn("f" + i, -Mth.sin(a) * (52 * back - 34 * out), Mth.cos(a) * (52 * back - 34 * out), 0);
            }
         }
         case Floor07Halter.PAIR -> {
            // rises tall, both cheeks wide, the head swings from one to the other, and it lashes out at both
            float tall = hold(t, 0, 10, 18, 22), out = hold(t, 19, 23, 27, 38), look = sin(t * 0.6F) * 26 * hold(t, 0, 5, 14, 19);
            open = 1.3F * tall;
            p.turn("u0", -16 * tall + 12 * out, 0, 0).turn("u1", 8 * tall + 20 * out, 0, 0).turn("u2", -14 * tall + 16 * out, 0, 0).turn("u3", -12 * tall, look * 0.4F, 0).turn("head", 22 * tall - 18 * out, look, look * 0.4F).move("all", 0, 0.22F * tall, 0.3F * out);
            for (int i = 0; i < 9; i++) {
               float a = TAU * i / 9;
               p.turn("f" + i, -Mth.sin(a) * 40 * tall, Mth.cos(a) * 40 * tall, 0);
            }
         }
         case Floor07Halter.LEASH -> {
            // lies along its way like an eel, the strap over its shoulder
            float in = ramp(t, 0, 8), beat = sin(age * 0.32F);
            open = 0.3F;
            p.turn("u0", 14 * in, 0, 0).turn("u1", 16 * in, 9 * beat * in, 0).turn("u2", 8 * in, 11 * beat * in, 0).turn("head", -26 * in, -12 * beat * in, 8 * beat * in);
            for (int i = 0; i < 8; i++) {
               p.turn("d" + i, 0, sin(age * 0.32F - i * 0.75F) * 13 * in, 0);
            }
         }
         case Floor07Halter.HOLD -> {
            float pull = sin(age * 0.5F) * 5;
            open = 0.2F;
            p.turn("u0", -20 + pull, 0, 0).turn("u1", -10, 0, 0).turn("head", 14 - pull, 0, 0);
         }
         default -> {
         }
      }
      p.turn("cheekL", 0, -38 * open, 16 * open).turn("cheekR", 0, 38 * open, -16 * open);
   }

   /** The strap: thrown straight out, or run from the halter to whom it holds. */
   private static void strap(Floor07Halter mob, DeepArt.Pose p, float partial, float yaw, int act, float t, float age) {
      float a = yaw * (float)(Math.PI / 180), fx = -Mth.sin(a), fz = Mth.cos(a);
      double x = fx * 0.9, y = 1.45, z = fz * 0.9, tx, ty, tz;
      float sag = 0;
      Entity held = mob.holds(), second = mob.second();
      boolean pairs = held != null && second != null && (act == Floor07Halter.LEASH || act == Floor07Halter.PAIR && t > 10);
      if (!pairs) {
         p.hide("noose2");
         for (int i = 0; i < 14; i++) {
            p.hide("q" + i);
         }
      } else {
         double[] a1 = about(mob, held, partial), b1 = about(mob, second, partial);
         float tight = 1 - 0.18F * ramp(t, 0, 5) + 0.04F * sin(age * 0.6F);
         if (act == Floor07Halter.PAIR) {
            // two loops go out together, and come back empty if they caught nobody
            float out = hold(t, 19, 22, 24, 36), up = 1 - ramp(t, 19, 22);
            for (double[] to : new double[][] {a1, b1}) {
               to[0] = x + (to[0] - x) * out;
               to[1] = y + 0.7 * up + (to[1] - y) * out;
               to[2] = z + (to[2] - z) * out;
            }
            float apart = 0.6F * (1 - out);
            a1[0] += fz * apart;
            a1[2] -= fx * apart;
            b1[0] -= fz * apart;
            b1[2] += fx * apart;
            run(p, "k", x, y, z, a1, 0.3F * out * (1 - out), age);
            run(p, "q", x, y, z, b1, 0.3F * out * (1 - out), age);
            tight = 1;
         } else {
            // one strap between the two, and its own to the middle of that
            float slack = 0.4F * (float)Math.max(0, 1 - Math.hypot(b1[0] - a1[0], b1[2] - a1[2]) / 3.6);
            run(p, "k", a1[0], a1[1], a1[2], b1, slack, age);
            run(p, "q", x, y, z, new double[] {(a1[0] + b1[0]) / 2, (a1[1] + b1[1]) / 2 - slack, (a1[2] + b1[2]) / 2}, 0.2F, age);
         }
         p.move("noose", (float)a1[0], (float)a1[1], (float)a1[2]).turn("noose", sin(age * 0.3F) * 5, age * 1.5F, 0).size("noose", tight, 1, tight);
         p.move("noose2", (float)b1[0], (float)b1[1], (float)b1[2]).turn("noose2", sin(age * 0.3F + 1) * 5, -age * 1.5F, 0).size("noose2", tight, 1, tight);
         return;
      }
      if (act == Floor07Halter.HOLD && held != null) {
         tx = Mth.lerp(partial, held.xOld, held.getX()) - Mth.lerp(partial, mob.xOld, mob.getX());
         ty = Mth.lerp(partial, held.yOld, held.getY()) - Mth.lerp(partial, mob.yOld, mob.getY()) + 1.05;
         tz = Mth.lerp(partial, held.zOld, held.getZ()) - Mth.lerp(partial, mob.zOld, mob.getZ());
         sag = 0.35F * (float)Math.max(0, 1 - Math.hypot(tx, tz) / 3.2);
         float tight = 1 - 0.18F * ramp(t, 0, 5) + 0.04F * sin(age * 0.6F);
         p.move("noose", (float)tx, (float)ty, (float)tz).turn("noose", sin(age * 0.3F) * 5, age * 1.5F, 0).size("noose", tight, 1, tight);
      } else if (act == Floor07Halter.LOOP && t > 9) {
         float out = 0.4F + 4.6F * hold(t, 11, 14, 17, 27);
         tx = fx * out;
         tz = fz * out;
         ty = 1.2 + 0.25 * sin(t * 0.8F);
         sag = 0.3F * (1 - hold(t, 11, 14, 17, 27));
         p.move("noose", (float)tx, (float)ty, (float)tz).turn("noose", 70, 0, 0);
      } else {
         p.hide("noose");
         for (int i = 0; i < 14; i++) {
            p.hide("k" + i);
         }
         return;
      }
      run(p, "k", x, y, z, new double[] {tx, ty, tz}, sag, age);
   }

   /** Where a hunter's middle is from the halter's feet. */
   private static double[] about(Floor07Halter mob, Entity who, float partial) {
      return new double[] {Mth.lerp(partial, who.xOld, who.getX()) - Mth.lerp(partial, mob.xOld, mob.getX()), Mth.lerp(partial, who.yOld, who.getY()) - Mth.lerp(partial, mob.yOld, mob.getY()) + 1.05,
         Mth.lerp(partial, who.zOld, who.getZ()) - Mth.lerp(partial, mob.zOld, mob.getZ())};
   }

   /** Fourteen lengths of strap from one place to another. */
   private static void run(DeepArt.Pose p, String links, double x, double y, double z, double[] to, float sag, float age) {
      double ox = x, oy = y, oz = z, tx = to[0], ty = to[1], tz = to[2];
      for (int i = 0; i < 14; i++) {
         float u = (i + 1) / 14.0F;
         double nx = x + (tx - x) * u, nz = z + (tz - z) * u, ny = y + (ty - y) * u - sag * 4 * u * (1 - u) + 0.03 * sin(age * 0.8F + i);
         double dx = nx - ox, dy = ny - oy, dz = nz - oz, flat = Math.hypot(dx, dz), len = Math.sqrt(flat * flat + dy * dy);
         p.move(links + i, (float)(ox + dx / 2), (float)(oy + dy / 2), (float)(oz + dz / 2)).turn(links + i, 0, heading(dx, dz), (float)Math.toDegrees(Math.atan2(dy, flat))).size(links + i, (float)(len / 0.45), 1, 1);
         ox = nx;
         oy = ny;
         oz = nz;
      }
   }

   private static void stilt(Floor07Stilt mob, DeepArt.Pose p, float age, int act, float t, float walk, float step, float dying) {
      float seed = mob.getId() * 1.1F % 5;
      for (int i = 0; i < 22; i++) {
         p.turn("c" + i, sin(age * 0.05F + i * 0.9F) * 4 + 5 * walk, 0, sin(age * 0.043F + i * 1.3F) * 4);
      }
      // the joints from trunk to beak, so the lamp can hang straight whatever they do
      float[] j = {sin(age * 0.03F + seed) * 1.5F, sin(age * 0.035F + seed) * 3, sin(age * 0.035F + seed - 0.8F) * 3, sin(age * 0.035F + seed - 1.6F) * 2, 4 + sin(age * 0.03F) * 2};
      float side = sin(age * 0.017F + seed) * 7, crouch = 4 + sin(age * 0.03F + seed) * 1.5F, flare = 1 + 0.12F * sin(age * 0.7F) + 0.08F * sin(age * 1.9F), lower = 1;
      boolean rest = act == FloorMob.SLEEP || act == FloorMob.WAKE;
      if (act == FloorMob.SLEEP || act == FloorMob.WAKE) {
         // asleep it is one more whip pole with a lamp
         float k = act == FloorMob.SLEEP ? 1 : 1 - ramp(t, 2, 24);
         side *= 1 - k;
         j[0] = j[0] * (1 - k) - 16 * k;
         j[1] = j[1] * (1 - k) - 24 * k;
         j[2] = j[2] * (1 - k) + 26 * k;
         j[3] = j[3] * (1 - k) + 6 * k;
         j[4] = j[4] * (1 - k) + 32 * k;
         crouch *= 1 - k;
         flare *= 1 - 0.45F * k;
      }
      float drop = 0;
      if (dying > 0) {
         float knees = ramp(dying, 0, 0.45F), body = ramp(dying, 0.25F, 0.65F), neck = ramp(dying, 0.45F, 0.85F), gone = ramp(dying, 0.75F, 1);
         crouch += 74 * knees;
         j[0] += 24 * body;
         j[1] += 34 * neck;
         j[2] += 20 * neck;
         j[4] += 10 * neck;
         side += 24 * neck;
         drop = 0.9F * body + 2.2F * gone;
         flare *= 1 - 0.3F * neck;
      } else {
         switch (act) {
            case FloorMob.REEL -> {
               float k = hold(t, 0, 5, 11, 18);
               crouch += 40 * k;
               j[0] += 16 * k;
               j[1] += 30 * k;
               side += 30 * k;
               p.turn("all", 0, 0, 13 * k);
            }
            case Floor07Stilt.SPILL -> {
               float up = hold(t, 0, 14, 18, 23), throwing = hold(t, 18, 23, 26, 38);
               j[0] += -14 * up + 14 * throwing;
               j[1] += -26 * up + 24 * throwing;
               j[2] += -8 * up + 14 * throwing;
               j[4] += -36 * up + 14 * throwing;
               crouch = Math.max(0, crouch - 4 * up) + 8 * throwing;
               flare *= 1 + 1.4F * up;
               lower += 14 * up;
            }
            case Floor07Stilt.STRIDE -> {
               // stands up on its toes, one leg over, then the other
               float tall = hold(t, 0, 9, 30, 42), first = hold(t, 5, 13, 14, 19), after = hold(t, 19, 26, 27, 32), look = hold(t, 6, 14, 24, 34);
               crouch = crouch * (1 - tall);
               drop = -0.25F * tall;
               j[0] += 10 * look;
               j[1] += 30 * look;
               j[2] += 20 * look;
               j[4] += 34 * look;
               p.turn("legL0", -78 * first, 0, 7 * first).turn("legL1", 64 * first, 0, 0).turn("legL2", 20 * first, 0, 0);
               p.turn("legR0", -78 * after + 24 * first, 0, -7 * after).turn("legR1", 64 * after, 0, 0).turn("legR2", 20 * after - 18 * first, 0, 0).turn("legL0", 24 * after, 0, 0).turn("legL2", -18 * after, 0, 0);
               p.turn("all", 0, 0, 4 * after - 4 * first);
            }
            case Floor07Stilt.RAKE -> {
               // a leg drawn far back, and through the fire in one long sweep
               float back = hold(t, 2, 14, 17, 20), through = hold(t, 17, 21, 25, 38), lean = hold(t, 2, 12, 24, 38);
               p.turn("legR0", 38 * back - 66 * through, 0, -14 * back + 10 * through).turn("legR1", 26 * back + 10 * through, 0, 0).turn("legR2", -20 * back + 34 * through, 0, 0);
               p.turn("all", 0, 12 * back - 12 * through, 5 * lean);
               j[0] += 12 * back - 14 * through;
               j[1] += 10 * back - 18 * through;
               j[2] += 8 * lean;
               side += 16 * lean;
               flare *= 1 + 0.5F * through;
            }
            case Floor07Stilt.STAB -> {
               float back = hold(t, 0, 13, 13.5F, 16), down = hold(t, 14, 16, 38, 48), tug = hold(t, 20, 24, 34, 38) * sin(t * 0.9F);
               j[0] += -12 * back + 40 * down + 4 * tug;
               j[1] += -44 * back + 34 * down;
               j[2] += 52 * back - 8 * down + 5 * tug;
               j[3] += 20 * back - 8 * down;
               j[4] += -10 * back - 6 * down;
               crouch += 8 * back + 46 * down;
               flare *= 1 - 0.7F * hold(t, 2, 10, 40, 48);
            }
            default -> {
            }
         }
      }
      float a = crouch * (float)(Math.PI / 180);
      p.move("all", 0, -2.85F * (1 - Mth.cos(a)) - drop, act == Floor07Stilt.STAB ? 0.9F * hold(t, 14, 16, 38, 48) : 0);
      for (int i = 0; i < 2; i++) {
         String l = i == 0 ? "legL" : "legR";
         float phase = step * 0.7F + i * (float)Math.PI, lift = Math.max(0, Mth.cos(phase)) * walk, swing = Mth.sin(phase) * walk;
         p.turn(l + "0", crouch - swing * 22 - lift * 34, 0, 0).turn(l + "1", -2 * crouch + lift * 62, 0, 0).turn(l + "2", crouch - lift * 20 + swing * 16, 0, 0);
      }
      p.turn("trunk", j[0], 0, 0).turn("n0", j[1], side, 0).turn("n1", j[2], side * 0.6F, 0).turn("n2", j[3], 0, 0).turn("beak", j[4], side * 0.4F, 0).turn("lower", lower, 0, 0);
      float sway = rest && act == FloorMob.SLEEP ? 0 : sin(age * 0.09F + seed) * 5;
      p.turn("lamp", -(j[0] + j[1] + j[2] + j[3] + j[4]) + sway, 0, sway * 0.6F).size("flame", flare, flare * (1 + 0.1F * sin(age * 1.3F)), flare);
   }

   // ---------------------------------------------------------------- the ripple

   /** Turns a thing made along x to go this way. */
   private static float heading(double dx, double dz) {
      return (float)Math.toDegrees(Math.atan2(-dz, dx));
   }

   /** Water at a block's place; {@code y} is anything in the block it lies in. */
   private static boolean water(Level level, double x, double y, double z) {
      return !level.getFluidState(BlockPos.containing(x, y, z)).isEmpty();
   }

   /** A piece of a ring, in the ripple's own frame, or hidden where the ring leaves the water. */
   private static void lay(DeepArt.Pose p, String bone, Level level, double mx, double my, double mz, double cx, double cz, float a, float r, float length, float y, float tall, float wide) {
      double x = cx + Mth.cos(a) * r, z = cz + Mth.sin(a) * r;
      if (!water(level, x, my - 0.2, z)) {
         p.hide(bone);
         return;
      }
      p.move(bone, (float)(x - mx), y, (float)(z - mz)).turn(bone, 0, heading(-Mth.sin(a), Mth.cos(a)), 0).size(bone, length, tall, wide);
   }

   private static void ripple(Floor07Beast mob, DeepArt.Pose p, float partial, float yaw, int act, float t, float age, int pale, int hot, int crests) {
      Level level = mob.level();
      double mx = Mth.lerp(partial, mob.xOld, mob.getX()), my = Mth.lerp(partial, mob.yOld, mob.getY()), mz = Mth.lerp(partial, mob.zOld, mob.getZ());
      double cx = mob.ringX(partial), cz = mob.ringZ(partial);
      boolean under = mob.under();
      float wide = mob.ringRadius(), wake = act == FloorMob.WAKE ? ramp(t, 0, 4) : act == FloorMob.SLEEP ? 0 : 1;
      boolean crest = under && wake > 0 && (act == FloorMob.WAKE || act == Floor07Beast.UNDER || act == Floor07Beast.BEHIND || act == Floor07Beast.RING || act == Floor07Beast.SHORE && t < 14);
      float yawing = yaw * (float)(Math.PI / 180);
      for (int k = 0; k < crests; k++) {
         String b = "crest" + k;
         if (!crest) {
            p.hide(b);
            continue;
         }
         double x = mx, z = mz, dx = -Mth.sin(yawing), dz = Mth.cos(yawing);
         if (act == Floor07Beast.RING) {
            float a = mob.ringFrom() + TAU * t / mob.ringLap() - k * 0.42F, in = ramp(t, 0, 7), r = wide + k * 0.6F;
            x += (cx + Mth.cos(a) * r - x) * in;
            z += (cz + Mth.sin(a) * r - z) * in;
            dx = -Mth.sin(a);
            dz = Mth.cos(a);
         } else if (k == 1) {
            x += dz * 0.9;
            z -= dx * 0.9;
         }
         if (!water(level, x, my - 0.2, z)) {
            p.hide(b);
            continue;
         }
         p.move(b, (float)(x - mx), FACE + 0.02F * sin(age * 0.5F), (float)(z - mz)).turn(b, 0, heading(dx, dz), 0).size(b, 1, wake * (1 + 0.1F * sin(age * 0.43F + k)), 1);
         p.turn(b + "l", 0, sin(age * 0.6F) * 4, 0).turn(b + "r", 0, sin(age * 0.6F + 1) * 4, 0);
         for (int i = 0; i < 5; i++) {
            p.turn(b + "m" + i, sin(age * 0.13F + i) * 16, 0, sin(age * 0.17F + i * 1.4F) * 12);
         }
      }
      // it blots out the lamps it goes over
      if (crest && water(level, mx, my - 0.2, mz)) {
         p.move("shade", 0, FACE - 0.075F, 0).turn("shade", 0, heading(-Mth.sin(yawing), Mth.cos(yawing)), 0);
      } else {
         p.hide("shade");
      }
      boolean up = act == Floor07Beast.UP || act == Floor07Beast.FLUNG;
      for (int i = 0; i < pale; i++) {
         String b = "r" + i;
         float a = TAU * (i + 0.5F) / pale;
         if (act == Floor07Beast.RING && under) {
            if ((i + 1.0F) / pale > t / mob.ringLap()) {
               p.hide(b);
            } else {
               lay(p, b, level, mx, my, mz, cx, cz, mob.ringFrom() + a, wide, wide / 4.4F, FACE + 0.012F * sin(age * 0.4F + i), 1, 1);
            }
         } else if (act == Floor07Beast.CLOSED && under) {
            float flash = 1 + 1.6F * hold(t, 0, 2, 2, 7);
            lay(p, b, level, mx, my, mz, cx, cz, mob.ringFrom() + a, wide, wide / 4.4F, FACE, flash, flash * 0.8F + 0.2F);
         } else if (up && t < 16) {
            // what the leap leaves: a ring that runs out, and is no blow
            float r = 1.2F + 5.5F * ramp(t, 0, 16);
            lay(p, b, level, mx, my, mz, mx, mz, a, r, r / 4.4F, FACE - 0.03F, 0.7F * (1 - t / 17), 0.8F * (1 - t / 17));
         } else {
            p.hide(b);
         }
      }
      boolean falling = act == Floor07Beast.FALL && under, shore = act == Floor07Beast.SHORE && under;
      for (int i = 0; i < hot; i++) {
         String b = "o" + i;
         if (!falling && !shore) {
            p.hide(b);
            continue;
         }
         float a = TAU * i / hot + (falling ? t * 0.02F : 0), end = falling ? mob.fallTicks() : 20;
         float r = falling ? wide + (mob.fallsTo() - wide) * ramp(t, 1, end * 0.7F) : (float)Floor07Beast.SHORE_WIDE, beat = 1 + 0.35F * sin(t * (0.5F + 0.9F * t / end));
         lay(p, b, level, mx, my, mz, cx, cz, a, r, r * TAU / hot / 1.16F, FACE + 0.02F, (0.6F + 0.4F * ramp(t, 0, 4)) * beat + 0.5F * ramp(t, end * 0.7F, end), falling ? 1 : 0.7F * ramp(t, 0, 5));
      }
      for (int i = 0; i < 14; i++) {
         String b = "crown" + i;
         if (!up || t > 15) {
            p.hide(b);
            continue;
         }
         float a = TAU * i / 14, size = (crests == 2 ? 1.7F : pale == 0 ? 0.55F : 1.1F), high = hold(t, 0, 4, 6, 15) * (1 + 0.25F * sin(i * 2.3F));
         float out = (0.2F + 0.9F * ramp(t, 0, 15)) * size;
         p.move(b, Mth.cos(a) * (out - 0.2F), 0.36F, Mth.sin(a) * (out - 0.2F)).size(b, size, Math.max(0.02F, high * size * 1.25F), size);
      }
   }

   // ---------------------------------------------------------------- things

   @Override
   void pose(FloorProp prop, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int state, float since) {
      switch (shape) {
         case "hall" -> hall(p, age, state, since);
         case "carriage" -> carriage(p, age, state, since);
         case "chains" -> chains(p, age, state, since);
         case "six" -> six(prop, p, partial, age, since);
         case "prints" -> prints(prop, p, since);
         case "oil" -> {
            float out = state == 1 ? 64 : 104, up = ramp(since, 0, 7) * (1 - ramp(since, out - 12, out));
            p.size("pool", 0.3F + 0.7F * up, 1, 0.3F + 0.7F * up);
            for (int i = 0; i < 18; i++) {
               p.size("fire" + i, 0.7F + 0.3F * up, Math.max(0.02F, up * (0.8F + 0.35F * sin(age * 0.7F + i * 2.1F) + 0.2F * sin(age * 1.7F + i))), 0.7F + 0.3F * up).turn("fire" + i, sin(age * 0.4F + i) * 9, 0, sin(age * 0.33F + i * 1.7F) * 9);
            }
         }
         default -> {
         }
      }
   }

   private static void hall(DeepArt.Pose p, float age, int state, float since) {
      // the heap as it fell, and the mail coach on its side
      p.turn("pile0", 14, 0, 26).turn("pile1", -12, 0, -34).turn("pile2", 12, 0, 8).turn("pile3", -28, 0, 48).turn("pile4", 10, 0, -58);
      p.turn("mail", -82, 0, 0).turn("mailwheel", 0, 0, age * 0.35F);
      p.turn("landau", 0, 0, 7).turn("hearse", 4, 0, -3);
      for (int i = 0; i < 12; i++) {
         p.turn("sling" + i, 0, 0, sin(age * 0.028F + i * 1.9F) * 3.5F).turn("sling" + i, sin(age * 0.021F + i * 0.7F) * 2, 0, 0);
      }
      for (int i = 0; i < 3; i++) {
         p.turn("great" + i, sin(age * 0.015F + i) * 0.9F, 0, sin(age * 0.012F + i * 2) * 1.1F);
      }
      for (int i = 0; i < 6; i++) {
         p.turn("rope" + i, sin(age * 0.013F + i * 1.3F) * 1.4F, 0, sin(age * 0.011F + i * 2.1F) * 1.4F);
      }
      for (int i = 0; i < 46; i++) {
         float glow = 1 + (state > 0 ? 0.35F * ramp(since, 0, 80) : 0) + 0.03F * sin(age * 0.05F + i * 1.7F);
         p.size("cage" + i, 1, glow, 1);
      }
   }

   private static void carriage(DeepArt.Pose p, float age, int state, float since) {
      float roll = state == 0 ? 0 : state == 1 ? ramp(since, 0, 26) : 1, jolt = state == 1 ? (float)Math.exp(-since * 0.05F) * Math.min(1, since / 3) : 0;
      float open = state == 1 ? ramp(since, 10, 40) + 0.05F * sin(since * 0.3F) * hold(since, 34, 40, 44, 80) : state == 2 ? 1 - ramp(since, 40, 62) : 0;
      for (String bone : new String[] {"frame", "body", "wheelBL", "wheelBR", "wheelFL", "wheelFR"}) {
         p.move(bone, 0, 0, 1.2F * roll);
      }
      p.turn("wheelBL", 33 * roll, 0, 0).turn("wheelBR", 33 * roll, 0, 0).turn("wheelFL", 43 * roll, 0, 0).turn("wheelFR", 43 * roll, 0, 0);
      p.turn("body", sin(age * 0.021F) * 0.6F - sin(since * 0.28F) * 7 * jolt, 0, sin(age * 0.017F + 1) * 0.7F + sin(since * 0.2F) * 4 * jolt);
      p.turn("doorL", 0, 112 * open, 0).turn("doorR", 0, -112 * open, 0);
      float part = 1 - 0.62F * (state == 0 ? 0 : state == 1 ? ramp(since, 12, 44) : 1);
      p.size("curtainL", part, 1, 1).size("curtainR", part, 1, 1).turn("curtainL", sin(age * 0.03F) * 1.5F, 0, 0).turn("curtainR", sin(age * 0.03F + 1) * 1.5F, 0, 0);
      float flare = 1 + 0.08F * sin(age * 0.6F) + 0.06F * sin(age * 1.7F) + (state == 1 ? 0.7F * hold(since, 0, 6, 30, 70) : 0);
      p.size("flameL", flare, flare, flare).size("flameR", flare, flare * 0.97F, flare);
      p.turn("lampL", sin(since * 0.3F) * 9 * jolt, 0, 0).turn("lampR", sin(since * 0.3F + 0.4F) * 9 * jolt, 0, 0);
   }

   private static void link(double[] l, float u, float tight, float whip, float age, double ahead, double[] to) {
      // slack it goes down into the water by the wheels, and lies under it
      double fall = Math.min(1, u * 3.2), sx = l[0] + (l[3] - l[0]) * u, sz = l[2] + ahead + 0.6 * fall + (l[5] - l[2]) * 0.9 * Math.max(0, u - 0.2), sy = l[1] - (l[1] + 1.1) * Math.pow(fall, 0.8);
      double tx = l[0] + (l[3] - l[0]) * u, tz = l[2] + ahead + (l[5] - l[2] - ahead) * u, ty = l[1] + (l[4] - l[1]) * u - 0.5 * u * (1 - u) + 0.02 * sin(age * 0.9F + u * 20);
      to[0] = sx + (tx - sx) * tight + whip * 0.7 * sin(age * 0.8F + u * 9) * u;
      to[1] = sy + (ty - sy) * tight + whip * 1.4 * u * Math.abs(sin(u * 6 + age * 0.5F));
      to[2] = sz + (tz - sz) * tight;
   }

   private static void chains(DeepArt.Pose p, float age, int state, float since) {
      double ahead = state == 0 ? 0 : state == 1 ? 1.2 * ramp(since, 20, 46) : 1.2;
      double[] a = new double[3], b = new double[3];
      for (int l = 0; l < Floor07Shapes.LINES.length; l++) {
         double[] line = Floor07Shapes.LINES[l];
         int n = (int)line[6], breaks = 2 + l / 2;
         for (int i = 0; i < n; i++) {
            float u = (i + 0.5F) / n, tight, whip = 0;
            if (state == 0) {
               tight = 0;
            } else if (state == 1) {
               tight = ramp(since, u * 15, u * 15 + 6) * (1 + 0.05F * sin(since * 1.3F) * (1 - ramp(since, 22, 44)));
            } else if (state < breaks) {
               tight = 1;
            } else if (state == breaks) {
               tight = 1 - ramp(since, 1, 13);
               whip = hold(since, 0, 3, 5, 15);
            } else {
               tight = 0;
            }
            link(line, u - 0.4F / n, tight, whip, age, ahead, a);
            link(line, u + 0.4F / n, tight, whip, age, ahead, b);
            double dx = b[0] - a[0], dy = b[1] - a[1], dz = b[2] - a[2];
            String bone = "c" + l + "_" + i;
            if (a[1] < -1 && b[1] < -1) {
               p.hide(bone);
               continue;
            }
            p.move(bone, (float)(a[0] + b[0]) / 2, (float)(a[1] + b[1]) / 2, (float)(a[2] + b[2]) / 2).turn(bone, (float)Math.toDegrees(-Math.atan2(dy, Math.hypot(dx, dz))), (float)Math.toDegrees(Math.atan2(dx, dz)), 0);
         }
      }
   }

   private static final double[][] FROM = {{-8, -61}, {22, -38}, {0, -16}, {-22, -38}, {15, -55}, {-15, -22}};
   private static double sixX, sixZ;
   private static int sixId = -1;
   private static float sixAge;

   /** Where the head of a line is after so many ticks, about the hunter. */
   private static void line(int l, float s, double cx, double cz, double[] to) {
      float a = TAU * l / 6 + s * 0.045F, in = ramp(s, 30 + l * 20, 84 + l * 12);
      double x = cx + Mth.cos(a) * 7, z = cz + Mth.sin(a) * 7;
      to[0] = FROM[l][0] + (x - FROM[l][0]) * in;
      to[1] = FROM[l][1] + (z - FROM[l][1]) * in;
   }

   /** Six lines that come, go round the hunter, meet, and are gone. */
   private static void six(FloorProp prop, DeepArt.Pose p, float partial, float age, float s) {
      Level level = prop.level();
      double ox = prop.getX(), oy = prop.getY(), oz = prop.getZ() + 28;
      Player near = level.getNearestPlayer(prop, 60);
      double hx = near == null ? 0 : Mth.lerp(partial, near.xOld, near.getX()) - ox, hz = near == null ? -28 : Mth.lerp(partial, near.zOld, near.getZ()) - oz;
      if (sixId != prop.getId()) {
         sixId = prop.getId();
         sixX = hx;
         sixZ = hz;
      } else if (s < 220) {
         float k = 1 - (float)Math.exp(-0.12F * Math.max(0, age - sixAge));
         sixX += (hx - sixX) * k;
         sixZ += (hz - sixZ) * k;
      }
      sixAge = age;
      double[] at = new double[2], then = new double[2];
      for (int l = 0; l < 6; l++) {
         float begin = 30 + l * 20;
         boolean gone = s < begin || s >= 221;
         for (int i = -1; i < 14; i++) {
            String bone = i < 0 ? "line" + l : "p" + l + "_" + i;
            float when = s - (i + 1) * 1.66F;
            if (gone || when < begin) {
               p.hide(bone);
               continue;
            }
            line(l, when, sixX, sixZ, at);
            line(l, when - 0.8F, sixX, sixZ, then);
            if (!water(level, at[0] + ox, oy - 0.7, at[1] + oz)) {
               p.hide(bone);
               continue;
            }
            double dx = at[0] - then[0], dz = at[1] - then[1];
            p.move(bone, (float)at[0], -0.02F, (float)at[1] + 28).turn(bone, 0, heading(dx, dz), 0).size(bone, i < 0 ? 1 : Math.clamp((float)Math.hypot(dx, dz) / 0.8F * 1.66F / 0.6F, 0.6F, 2.4F), i < 0 ? 1.15F : 1, 1);
         }
      }
      for (int i = 0; i < 44; i++) {
         String bone = "m" + i;
         float a = TAU * i / 44, left = 1 - ramp(s, 236, 262);
         double x = sixX + Mth.cos(a) * 7, z = sixZ + Mth.sin(a) * 7;
         if (s < 221 || left <= 0.02F || !water(level, x + ox, oy - 0.7, z + oz)) {
            p.hide(bone);
         } else {
            p.move(bone, (float)x, -0.02F, (float)z + 28).turn(bone, 0, heading(-Mth.sin(a), Mth.cos(a)), 0).size(bone, 1, left, left * (1 + 0.8F * hold(s, 221, 223, 224, 232)));
         }
      }
   }

   /** The last rings run outward, and under them the bed shows how long they have gone round. */
   private static void prints(FloorProp prop, DeepArt.Pose p, float since) {
      for (int r = 0; r < 14; r++) {
         float in = ramp(since, 24 + r * 9, 60 + r * 9);
         if (in <= 0.01F) {
            p.hide("round" + r);
         } else {
            p.move("round" + r, 0, -0.06F * (1 - in), 0);
         }
      }
      for (int i = 0; i < 48; i++) {
         int set = i / 24;
         float t = since - 10 - set * 24, turn = t % 48 / 48, a = TAU * (i % 24 + 0.5F * set) / 24, r = 10 + 14 * turn;
         String bone = "wave" + i;
         double x = Mth.sin(a) * r, z = -38 + Mth.cos(a) * r;
         if (t < 0 || t >= 144 || !water(prop.level(), prop.getX() + x, prop.getY() - 0.7, prop.getZ() + z)) {
            p.hide(bone);
         } else {
            p.move(bone, (float)x, -0.03F, (float)z).turn(bone, 0, heading(Mth.cos(a), -Mth.sin(a)), 0).size(bone, r * TAU / 24 / 2.36F, 1 - 0.7F * turn, 1.2F - 0.8F * turn);
         }
      }
   }
}
