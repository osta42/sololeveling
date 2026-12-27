package com.sololeveling.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.sololeveling.FloorMob;
import com.sololeveling.FloorProp;
import com.sololeveling.GateD4Fox;
import com.sololeveling.GateD4Oryx;
import com.sololeveling.GateD4Pan;
import com.sololeveling.GateD4Shapes;
import com.sololeveling.GateD4Skate;
import com.sololeveling.GateD4Vorrum;
import com.sololeveling.GateLord;
import com.sololeveling.HallMath;
import net.minecraft.util.Mth;
import org.joml.Vector3f;

/** How The Glass Dunes move and are lit (docs/gates/d4-glass-dunes.md): the light that goes round under the floor, Vorrum, the three kinds, a green sky after the storm. */
final class GateD4Art extends FloorArt {
   private static final String[] LEGS = {"FL", "FR", "BL", "BR"};

   private static float hash(int a, int b) {
      return (float)HallMath.hash(a, b, 41);
   }

   /** Now and then, for a moment: lightning far off, or in the glass. */
   private static float flash(float age, int seed, int every) {
      int n = Mth.floor(age / every);
      float t = age - n * every - hash(n, seed) * (every - 14);
      return t < 0 || t > 9 ? 0 : t < 2 || t > 4 && t < 6 ? 1 : 0.35F;
   }

   private static float clears() {
      return mood() == GateD4Pan.CLEARS ? ramp(moodSince(), GateD4Pan.HOME, GateD4Pan.COVERS) : 0;
   }

   private static float storm() {
      return mood() == GateD4Pan.STORM ? ramp(moodSince(), 0, 60) : mood() == GateD4Pan.CLEARS ? 1 - ramp(moodSince(), 0, GateD4Pan.HOME) : 0;
   }

   // ---------------------------------------------------------------- things

   private void hall(DeepArt.Pose p, float age, int arrangement) {
      String of = arrangement == 0 ? "a" : "b", not = arrangement == 0 ? "b" : "a";
      for (int i = 0; i < GateD4Shapes.WAVES; i++) {
         p.hide(not + i);
      }
      p.hide(not + "bolt").hide(not + "fire");
      boolean over = mood() == GateD4Pan.CLEARS;
      if (flash(age, 3, storm() > 0.5F ? 60 : 170) < 0.5F || over && moodSince() > GateD4Pan.HOME) {
         p.hide(of + "fire");
      }
      float since = moodSince();
      for (int i = 1; i < GateD4Shapes.TONGUES - 1; i++) {
         p.hide(not + "t" + i);
         float f = Math.clamp((since - GateD4Pan.FLOWS + 14 - 12 * hash(i, 1)) / 84, 0, 1);
         if (!over || f <= 0 || f >= 1) {
            p.hide(of + "t" + i);
         } else {
            float a = Mth.TWO_PI * (i + 0.5F) / GateD4Shapes.TONGUES, far = -5 + 15 * f;
            p.move(of + "t" + i, -Mth.sin(a) * far, 0.7F - 4.4F * f * f, -Mth.cos(a) * far);
         }
      }
      // it goes round and round down there, until it is called up
      if (mood() != 0) {
         p.hide("shade");
      } else {
         float a = age * 0.013F, r = 13 + 4 * sin(age * 0.009F);
         p.move("shade", Mth.sin(a) * r, 0, (float)GateD4Pan.MZ + Mth.cos(a) * r).turn("shade", 0, a * Mth.RAD_TO_DEG + 90, 0);
         this.paws(p, age);
      }
   }

   private void paws(DeepArt.Pose p, float age) {
      p.turn("pawL", 0, 26 * sin(age * 0.35F), 0).turn("pawR", 0, 26 * sin(age * 0.35F), 0).turn("shade", 0, 5 * sin(age * 0.35F), 0);
   }

   @Override
   void pose(FloorProp prop, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int state, float since) {
      switch (shape) {
         case "hall" -> this.hall(p, age, state);
         case "ring" -> {
            float wide = state % 1000 / 10.0F, ticks = Math.max(1, state / 1000), f = Math.clamp(since / ticks, 0.04F, 1);
            if (DeepBake.shadowPass()) {
               p.hide("ring").hide("ringg");
            }
            p.size("ring", wide, 1, wide).size("ringg", wide * f, 1.2F, wide * f);
         }
         case "cracks" -> {
            float f = Math.clamp(since / Math.max(1, state), 0.03F, 1);
            f = Math.min(1, 0.25F * Mth.ceil(f * 4) + 0.03F * f);
            p.size("cracks", f, 1, f);
         }
         case "strike" -> {
            float t = since - state;
            if (t < 0 || t > 8 || t > 2.5F && t < 4) {
               p.hide("strike");
            } else {
               p.turn("strike", 0, t > 3 ? 70 : 0, 0).size("strike", 1 - 0.07F * t, 1, 1 - 0.07F * t);
            }
         }
         case "shards" -> {
            for (int i = 0; i < GateD4Shapes.SHARDS; i++) {
               float a = i * 2.4F, out = 0.05F + 0.13F * hash(i, 1), up = 0.32F + 0.38F * hash(i, 2), y = up * since - 0.028F * since * since;
               if (y < -0.4F) {
                  p.hide("s" + i);
                  continue;
               }
               float r = 0.8F + 1.2F * hash(i, 5) + out * since;
               p.move("s" + i, Mth.sin(a) * r, y, Mth.cos(a) * r).turn("s" + i, since * (9 + 14 * hash(i, 3)), a * 57, since * (12 * hash(i, 4) - 6));
            }
         }
         case "kit" -> {
            float up = state == 1 ? ramp(since, 0, 12) : 0, breath = sin(age * 0.06F);
            // curled up, nose on tail
            this.curled(p, 1 - up, breath);
            p.turn("earL", 0, 0, 18 * up * Math.max(0, sin(age * 0.3F))).turn("earR", 0, 0, -10 * up * Math.max(0, sin(age * 0.23F + 1))).turn("head", -14 * up, 14 * up * sin(age * 0.05F), 10 * up * sin(age * 0.04F));
            p.turn("tail0", 0, 24 * up * sin(age * 0.35F), 0);
            if (state == 0) {
               p.hide("glow");
            }
         }
         default -> {
         }
      }
   }

   private void curled(DeepArt.Pose p, float f, float breath) {
      p.move("body", 0, -0.42F * f, 0).size("body", 1 + 0.02F * breath, 1 + 0.02F * breath, 1).turn("head", 42 * f, 38 * f, 0).move("head", 0, -0.12F * f, -0.1F * f).turn("tail0", 6 * f, 74 * f, 0).turn("tail1", 0, 62 * f, 0);
      for (String leg : LEGS) {
         boolean fore = leg.charAt(0) == 'F';
         p.turn("leg" + leg, (fore ? -74 : 66) * f, 0, 0).turn("shin" + leg, (fore ? 116 : -112) * f, 0, 0);
      }
   }

   // ---------------------------------------------------------------- creatures

   private static void lane(DeepArt.Pose p, String bone, int arrows, double length, float age, boolean seen) {
      if (!seen) {
         p.hide(bone);
      } else {
         p.size(bone, 1, 1, (float)length);
      }
      for (int i = 0; i < arrows; i++) {
         if (seen) {
            p.move(bone + i, 0, 0, 0.6F + (float)(length - 1.2) * Mth.frac(age * 0.045F + i / (float)arrows));
         } else {
            p.hide(bone + i);
         }
      }
   }

   private static void round(DeepArt.Pose p, String bone, float f, boolean seen) {
      if (!seen) {
         p.hide(bone).hide(bone + "g");
      } else {
         float g = Math.clamp(f, 0.06F, 1.0F);
         p.size(bone + "g", g, 1.15F, g);
      }
   }

   @Override
   void pose(FloorMob mob, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int act, float t, float walk, float step, float dying) {
      boolean told = dying == 0 && !DeepBake.shadowPass();
      switch (shape) {
         case "fox" -> {
            lane(p, "wlane", 2, GateD4Fox.FAR, age, told && act == GateD4Fox.POUNCE && t < GateD4Fox.COILS);
            round(p, "wring", t / GateD4Fox.RINGS, told && act == GateD4Fox.CHIME && t < GateD4Fox.RINGS);
            this.fox(mob, p, age, act, t, walk, step, dying);
         }
         case "skate" -> {
            round(p, "wtail", t / GateD4Skate.SWEEPS, told && act == GateD4Skate.TAIL && t < GateD4Skate.SWEEPS);
            this.skate(mob, p, age, act, t, walk, step, dying);
         }
         case "oryx" -> {
            lane(p, "wlane", 3, GateD4Oryx.FAR + 1, age, told && act == GateD4Oryx.CHARGE && t < GateD4Oryx.SCRAPES);
            this.oryx(mob, p, age, act, t, walk, step, dying);
         }
         default -> {
            lane(p, "wlane", 4, GateD4Vorrum.LONG, age, told && act == GateD4Vorrum.BEAM && t < GateD4Vorrum.LIGHTS);
            float claw = t < GateD4Vorrum.FIRST_CLAW ? t / GateD4Vorrum.FIRST_CLAW : (t - GateD4Vorrum.FIRST_CLAW) / (GateD4Vorrum.SECOND_CLAW - GateD4Vorrum.FIRST_CLAW);
            round(p, "wclaw", claw, told && act == GateD4Vorrum.SPADE && t < GateD4Vorrum.SECOND_CLAW);
            this.vorrum(p, age, act, t, walk, step, dying, told);
         }
      }
   }

   /** Four legs: a trot, or a gallop the faster it goes. */
   private static void trots(DeepArt.Pose p, float step, float walk, float wide, float still) {
      for (int i = 0; i < 4; i++) {
         float a = step * 6.2832F + (i == 0 || i == 3 ? 0 : 3.1416F), swing = sin(a) * walk, lift = Math.max(0, Mth.cos(a)) * walk;
         boolean fore = i < 2;
         p.turn("leg" + LEGS[i], -wide * swing + still, 0, 0).turn("shin" + LEGS[i], (fore ? 1 : -1) * 0 + (fore ? 1.3F : 1.1F) * wide * lift, 0, 0);
      }
   }

   private void fox(FloorMob mob, DeepArt.Pose p, float age, int act, float t, float walk, float step, float dying) {
      float id = mob.getId() * 1.7F, breath = sin(age * 0.12F + id), pitch = 0, up = 0.02F * breath, head = -4 + 3 * sin(age * 0.05F + id), look = 14 * sin(age * 0.037F + id), ears = 6 * Math.max(0, sin(age * 0.21F + id)), tail = 14 * sin(age * 0.1F + id), jaw = 0;
      if (dying > 0) {
         // it falls over, and it is glass
         float over = ramp(dying, 0, 0.35F), goes = ramp(dying, 0.45F, 1);
         p.turn("body", 0, 0, 86 * over).move("body", 0, -0.52F * over, 0).size("body", 1 - 0.3F * goes, 1 - 0.95F * goes, 1);
         p.hide("glow");
         for (String leg : LEGS) {
            p.turn("leg" + leg, 20 * over, 0, 0);
         }
         return;
      }
      switch (act) {
         case FloorMob.SLEEP -> {
            this.curled(p, 1, breath * 0.6F);
            p.hide("glow");
            return;
         }
         case FloorMob.WAKE -> {
            float f = 1 - ramp(t, 3, 15);
            this.curled(p, f, breath);
            p.turn("earL", 0, 0, 20 * hold(t, 2, 4, 7, 10)).turn("earR", 0, 0, -20 * hold(t, 5, 7, 10, 13));
            return;
         }
         case GateD4Fox.POUNCE -> {
            float coil = hold(t, 0, 8, GateD4Fox.COILS - 1, GateD4Fox.COILS + 2), air = hold(t, GateD4Fox.COILS - 1, GateD4Fox.COILS + 2, GateD4Fox.COILS + GateD4Fox.FLIES - 1, GateD4Fox.COILS + GateD4Fox.FLIES + 2);
            pitch = 14 * coil - 14 * air;
            up -= 0.2F * coil;
            head = -18 * coil + 10 * air;
            look = 0;
            ears = 34 * coil + 60 * air;
            jaw = 26 * air;
            tail = 30 * coil * sin(t * 1.4F);
            for (String leg : LEGS) {
               boolean fore = leg.charAt(0) == 'F';
               p.turn("leg" + leg, (fore ? -34 : 30) * coil + (fore ? -66 : 62) * air, 0, 0).turn("shin" + leg, (fore ? 50 : -56) * coil + (fore ? 20 : -10) * air, 0, 0);
            }
         }
         case GateD4Fox.CHIME -> {
            // head up, both ears struck like a fork
            float f = hold(t, 0, 7, GateD4Fox.RINGS + 4, 30), rings = t < GateD4Fox.RINGS ? 0 : (float)Math.exp(-(t - GateD4Fox.RINGS) * 0.16F);
            head = -40 * f;
            look = 0;
            ears = -12 * f + 16 * rings * sin(t * 3);
            jaw = 20 * hold(t, GateD4Fox.RINGS - 2, GateD4Fox.RINGS, 24, 30);
            p.size("earL", 1 + 0.2F * rings, 1 + 0.14F * f, 1).size("earR", 1 + 0.2F * rings, 1 + 0.14F * f, 1);
            up += 0.03F * f;
         }
         case GateD4Fox.UPSET -> {
            float over = ramp(t, 0, 6) * (1 - ramp(t, 32, GateD4Fox.UPSET_ENDS));
            p.turn("body", 0, 0, 150 * over).move("body", 0, -0.34F * over, 0);
            for (int i = 0; i < 4; i++) {
               p.turn("leg" + LEGS[i], 40 * over * sin(t * 0.9F + i * 1.6F), 0, 0).turn("shin" + LEGS[i], 30 * over, 0, 0);
            }
            head = 20 * over;
         }
         case FloorMob.REEL -> {
            float f = hold(t, 0, 3, 7, 14);
            pitch = -20 * f;
            head = -20 * f;
            ears = 40 * f;
         }
         default -> trots(p, step, walk, 34, 0);
      }
      p.move("body", 0, up + 0.04F * walk * Math.abs(sin(step * 6.2832F)), 0).turn("body", pitch, 0, 0).turn("head", head - pitch * 0.5F, look, 0).turn("jaw", jaw, 0, 0).turn("earL", -ears * 0.6F, 0, ears * 0.5F).turn("earR", -ears * 0.6F, 0, -ears * 0.5F);
      p.turn("tail0", 14 * walk, tail, 0).turn("tail1", 4 * breath, tail * 1.2F, 0);
   }

   private void skate(FloorMob mob, DeepArt.Pose p, float age, int act, float t, float walk, float step, float dying) {
      float id = mob.getId() * 1.3F, beat = sin(age * 0.16F + id), flap = 9 + 9 * walk, y = 0.35F + 0.06F * sin(age * 0.09F + id), pitch = 0, roll = 0, tail = 9 * sin(age * 0.1F + id), tailUp = 0;
      boolean below = dying == 0 && GateD4Skate.below(act, t);
      if (dying > 0) {
         float falls = ramp(dying, 0, 0.3F), goes = ramp(dying, 0.5F, 1);
         y = 0.35F * (1 - falls) - 0.4F * goes;
         flap = 0;
         roll = 14 * falls;
         p.hide("glow").turn("wingL0", 0, 0, 14 * falls).turn("wingR0", 0, 0, -14 * falls);
      }
      switch (dying > 0 ? FloorMob.REST : act) {
         case FloorMob.SLEEP -> {
            y = -0.14F;
            flap = 1.2F;
            tail *= 0.2F;
            p.hide("glow");
         }
         case FloorMob.WAKE -> {
            float f = ramp(t, 3, 18);
            y = -0.14F * (1 - f) + y * f;
            flap = 3 + 16 * f;
         }
         case GateD4Skate.SINK -> {
            float f = ramp(t, 1, GateD4Skate.SINKS - 2);
            y = y * (1 - f) - 1.5F * f + 0.5F * hold(t, 0, 3, 4, 7);
            pitch = 44 * f;
            flap = 24;
         }
         case GateD4Skate.LEAP -> {
            float air = (t - GateD4Skate.RISES) / GateD4Skate.FLIES;
            if (air >= 0 && air < 1) {
               pitch = -52 + 112 * air;
               flap = 26;
               y = 0.2F;
               tailUp = 20 * air;
            } else if (air >= 1) {
               // it lies there, and cannot start at once
               float lies = hold(t, GateD4Skate.RISES + GateD4Skate.FLIES, GateD4Skate.RISES + GateD4Skate.FLIES + 3, 60, GateD4Skate.LEAP_ENDS);
               pitch = 60 * (1 - ramp(t, GateD4Skate.RISES + GateD4Skate.FLIES, GateD4Skate.RISES + GateD4Skate.FLIES + 5));
               y = y * (1 - lies) - 0.1F * lies + 0.14F * lies * Math.max(0, sin(t * 0.5F));
               flap = 9 + 6 * lies * sin(t * 0.5F);
            }
         }
         case GateD4Skate.TAIL -> {
            float back = hold(t, 0, 9, GateD4Skate.SWEEPS - 3, GateD4Skate.SWEEPS), hit = hold(t, GateD4Skate.SWEEPS - 3, GateD4Skate.SWEEPS + 3, 22, 31);
            // over its back like a scorpion's, then round
            tailUp = 62 * back + 48 * hit;
            tail = 50 * back - 60 * hit;
            pitch = 12 * back;
            y += 0.12F * back;
         }
         case GateD4Skate.STRANDED -> {
            float over = ramp(t, 0, 6) * (1 - ramp(t, 36, GateD4Skate.STRANDED_ENDS));
            roll = 176 * over;
            y = y * (1 - over) + 0.45F * over;
            flap = 9 + 16 * over;
         }
         case FloorMob.REEL -> pitch = -30 * hold(t, 0, 3, 7, 14);
         default -> pitch = 6 * walk;
      }
      if (below) {
         if (act != GateD4Skate.SINK) {
            p.hide("body");
         }
         this.paws(p, age);
         p.size("shade", 1, 1, 1).turn("shade", 0, 0, 0);
      } else {
         p.hide("shade");
      }
      p.move("body", 0, y, 0).turn("body", pitch, 0, roll);
      float a = flap * beat, late = flap * 1.3F * sin(age * 0.16F + id - 0.9F);
      p.turn("wingL0", 0, 0, -a).turn("wingR0", 0, 0, a).turn("wingL1", 0, 0, -late).turn("wingR1", 0, 0, late);
      for (int i = 0; i < 3; i++) {
         p.turn("tail" + i, tailUp * (i == 0 ? 0.7F : 1), tail, 0);
      }
   }

   private void oryx(FloorMob mob, DeepArt.Pose p, float age, int act, float t, float walk, float step, float dying) {
      float id = mob.getId() * 2.1F, breath = sin(age * 0.07F + id), up = 0.015F * breath, pitch = 0, neck = 4 * breath * 0.5F + 5 * walk * sin(step * 6.2832F), head = 0, look = 10 * sin(age * 0.031F + id), roll = 0;
      boolean spark = flash(age, mob.getId() & 63, 90) > 0.5F;
      if (dying > 0) {
         float knees = ramp(dying, 0, 0.3F), over = ramp(dying, 0.3F, 0.65F);
         up = -0.85F * knees - 0.35F * over;
         roll = 80 * over;
         neck = 30 * knees;
         for (String leg : LEGS) {
            boolean fore = leg.charAt(0) == 'F';
            p.turn("leg" + leg, (fore ? -60 : 50) * knees, 0, 0).turn("shin" + leg, (fore ? 110 : -90) * knees, 0, 0);
         }
         spark = false;
      }
      switch (dying > 0 ? -1 : act) {
         case -1 -> {
         }
         case FloorMob.SLEEP, FloorMob.WAKE -> {
            float f = act == FloorMob.SLEEP ? 1 : 1 - ramp(t, 4, 20);
            up -= 0.86F * f;
            neck = 26 * f;
            head = 18 * f;
            for (String leg : LEGS) {
               boolean fore = leg.charAt(0) == 'F';
               p.turn("leg" + leg, (fore ? -72 : 60) * f, 0, 0).turn("shin" + leg, (fore ? 138 : -120) * f, 0, 0);
            }
            spark &= f < 0.5F;
         }
         case GateD4Oryx.CHARGE -> {
            float low = hold(t, 0, 10, GateD4Oryx.SCRAPES + GateD4Oryx.RUNS, 44), runs = hold(t, GateD4Oryx.SCRAPES - 1, GateD4Oryx.SCRAPES + 2, GateD4Oryx.SCRAPES + GateD4Oryx.RUNS, GateD4Oryx.SCRAPES + GateD4Oryx.RUNS + 5), scrape = hold(t, 2, 4, 14, 17);
            neck = 62 * low;
            head = 22 * low;
            look = 0;
            pitch = 7 * low;
            up += 0.12F * runs * Math.abs(sin(t * 0.9F));
            for (int i = 0; i < 4; i++) {
               float a = t * 0.9F + (i < 2 ? 0 : 2.2F) + (i % 2) * 0.5F;
               p.turn("leg" + LEGS[i], 52 * runs * sin(a) + (i == 0 ? -30 * scrape * sin(t * 0.8F) : 0), 0, 0).turn("shin" + LEGS[i], 44 * runs * Math.max(0, Mth.cos(a)) + (i == 0 ? 40 * scrape * Math.max(0, sin(t * 0.8F)) : 0), 0, 0);
            }
            spark = Mth.floor(t / 2) % 2 == 0 && t < 34;
         }
         case GateD4Oryx.CALL -> {
            float f = hold(t, 0, 12, 42, GateD4Oryx.CALL_ENDS), beat = hold(t, 12, 20, GateD4Oryx.FALLS - 3, GateD4Oryx.FALLS);
            // the horns to the sky, forefeet off the ground
            pitch = -20 * f - 10 * beat;
            neck = -16 * f;
            head = 34 * f;
            look = 0;
            up += 0.12F * f + 0.1F * beat;
            for (int i = 0; i < 4; i++) {
               p.turn("leg" + LEGS[i], i < 2 ? -50 * f - 10 * sin(t * 0.4F + i) * f : 24 * f + 10 * beat, 0, 0).turn("shin" + LEGS[i], i < 2 ? 80 * f : -6 * f, 0, 0);
            }
            spark = t > 6 && t < 48;
            float s = 1 + 0.5F * f * Math.abs(sin(t * 1.7F));
            p.size("spark", s, 1, s);
         }
         case GateD4Oryx.SITS -> {
            float f = ramp(t, 0, 7) * (1 - ramp(t, 34, GateD4Oryx.SITS_ENDS));
            up -= 0.5F * f;
            pitch = 20 * f;
            neck = 30 * f;
            head = 10 * f;
            look = 16 * f * sin(t * 0.3F);
            p.turn("legFL", -70 * f, 0, 0).turn("legFR", -70 * f, 0, 0).turn("shinFL", 134 * f, 0, 0).turn("shinFR", 134 * f, 0, 0).turn("legBL", -14 * f, 0, 0).turn("legBR", -14 * f, 0, 0);
            spark = false;
         }
         case FloorMob.REEL -> {
            float f = hold(t, 0, 3, 8, 15);
            pitch = -12 * f;
            neck = -24 * f;
         }
         default -> trots(p, step, walk, 30, 0);
      }
      if (!spark) {
         p.hide("spark");
      }
      p.move("body", 0, up, 0).turn("body", pitch, 0, roll).turn("neck", neck - pitch * 0.5F, look * 0.5F, 0).turn("head", head, look * 0.5F, 0).turn("tail", 8 * breath, 0, 20 * sin(age * 0.17F + id));
   }

   private void vorrum(DeepArt.Pose p, float age, int act, float t, float walk, float step, float dying, boolean told) {
      float slow = sin(age * 0.06F), stride = sin(step * 6.2832F) * walk, y = 0.02F * slow, z = 0, pitch = 0, yaw = 2.5F * stride, roll = 2 * stride, open = 0, head = 3 * slow, look = 12 * sin(age * 0.035F), chest = 0;
      float aL = -26 * stride, aR = 26 * stride, zL = 0, zR = 0, hL = 0, hR = 0, lL = 24 * stride, lR = -24 * stride, tail = 8 * sin(age * 0.05F), tailUp = 0, lit = 0.35F;
      boolean gone = dying == 0 && GateD4Vorrum.below(act, t), beam = false;
      int spokes = 0;
      switch (dying > 0 ? -1 : act) {
         case -1 -> {
            // it lies down as a dog does; then the light goes out of it
            float down = ramp(dying, 0.02F, 0.3F), rests = ramp(dying, 0.3F, 0.55F);
            y = -0.85F * down;
            aL = aR = -24 * down;
            zL = 26 * down;
            zR = -26 * down;
            lL = lR = 40 * down;
            head = 22 * rests - 14 * hold(dying, 0, 0.08F, 0.14F, 0.26F);
            open = hold(dying, 0, 0.08F, 0.2F, 0.4F);
            roll = 5 * rests;
            tail = 26 * rests;
            lit = dying < 0.7F ? 1 : 0;
            look = 0;
         }
         case FloorMob.WAKE -> {
            float up = ramp(t, GateD4Vorrum.BREAKS, GateD4Vorrum.BREAKS + 6), lands = hold(t, 36, 40, 43, 50), roars = hold(t, 38, 44, 54, 61);
            y = -3.2F * (1 - up) + 0.9F * hold(t, GateD4Vorrum.BREAKS + 2, GateD4Vorrum.BREAKS + 6, 34, 39) - 0.3F * lands;
            pitch = -62 * (1 - ramp(t, 32, 40)) - 12 * roars;
            aL = aR = -80 * (1 - ramp(t, 32, 40)) + 10 * lands;
            head = -18 * roars;
            open = roars;
            look = 0;
            lit = 1;
         }
         case GateD4Vorrum.SPADE -> {
            float back = hold(t, 0, 12, GateD4Vorrum.FIRST_CLAW - 3, GateD4Vorrum.FIRST_CLAW), one = hold(t, GateD4Vorrum.FIRST_CLAW - 3, GateD4Vorrum.FIRST_CLAW + 2, GateD4Vorrum.FIRST_CLAW + 6, GateD4Vorrum.SECOND_CLAW - 4), two = hold(t, GateD4Vorrum.SECOND_CLAW - 3, GateD4Vorrum.SECOND_CLAW + 2, GateD4Vorrum.SECOND_CLAW + 8, GateD4Vorrum.SPADE_ENDS);
            float other = hold(t, GateD4Vorrum.FIRST_CLAW + 2, GateD4Vorrum.SECOND_CLAW - 6, GateD4Vorrum.SECOND_CLAW - 3, GateD4Vorrum.SECOND_CLAW);
            pitch = -14 * Math.max(back, other) + 5 * Math.max(one, two);
            y += 0.16F * Math.max(back, other);
            aR = -76 * back + 14 * one;
            zR = -58 * back + 46 * one;
            aL = -76 * other + 14 * two;
            zL = 58 * other - 46 * two;
            hR = -30 * back;
            hL = -30 * other;
            chest = 30 * back - 32 * one - 30 * other + 32 * two;
            head = 8 * Math.max(one, two);
            look = 0;
            lit = 0.6F;
         }
         case GateD4Vorrum.BEAM -> {
            float opens = hold(t, 4, 18, 40, 50), out = hold(t, GateD4Vorrum.LIGHTS - 1, GateD4Vorrum.LIGHTS + 1, GateD4Vorrum.LIGHTS + GateD4Vorrum.OUT, GateD4Vorrum.LIGHTS + GateD4Vorrum.OUT + 3), back = hold(t, 4, 18, GateD4Vorrum.LIGHTS - 3, GateD4Vorrum.LIGHTS);
            open = opens;
            pitch = -9 * back + 3 * out;
            z = -0.3F * back + 0.1F * out;
            head = -10 * back + 7 * out + 2 * out * sin(t * 2.4F);
            aL = aR = -12 * opens;
            zL = 14 * opens;
            zR = -14 * opens;
            y -= 0.12F * opens;
            look = 0;
            lit = 1;
            beam = out > 0.4F;
         }
         case GateD4Vorrum.DIVE -> {
            float rears = hold(t, 0, 8, 10, GateD4Vorrum.DIGS), in = ramp(t, GateD4Vorrum.DIGS - 2, GateD4Vorrum.GONE - 4), digs = ramp(t, GateD4Vorrum.DIGS - 3, GateD4Vorrum.DIGS + 2);
            pitch = -26 * rears + 58 * in;
            y += 0.4F * rears - 4.2F * in;
            z = 0.8F * in;
            aL = -92 * rears - 40 * digs + 46 * digs * sin(t * 1.3F);
            aR = -92 * rears - 40 * digs - 46 * digs * sin(t * 1.3F);
            tailUp = 24 * in;
            tail = 26 * in * sin(t * 0.7F);
            look = 0;
            lit = 1;
         }
         case GateD4Vorrum.BURST -> {
            float f = t - GateD4Vorrum.RISES, up = ramp(f, 0, 4), falls = ramp(f, 8, 15), lands = hold(f, 13, 16, 18, 27);
            y = -3.4F * (1 - up) + 1.5F * up * (1 - falls) - 0.36F * lands;
            pitch = -72 * (1 - falls);
            aL = aR = -100 * (1 - falls) + 12 * lands;
            zL = 36 * (1 - falls);
            zR = -36 * (1 - falls);
            open = 1 - ramp(f, 10, 20);
            head = 14 * lands;
            look = 0;
            lit = 1;
         }
         case GateD4Vorrum.STUCK -> {
            // head and one arm through the dark glass, and no further
            float in = 1 - ramp(t, GateD4Vorrum.STUCK_ENDS - 16, GateD4Vorrum.STUCK_ENDS - 4), hit = hold(t, 0, 1, 4, 12), tug = in * sin(t * 0.33F);
            y = -2.45F * in + 0.12F * tug + 0.2F * hit;
            pitch = -38 * in + 3 * tug;
            roll = 7 * in * sin(t * 0.21F);
            head = 26 * in + 7 * sin(t * 0.17F) * in;
            look = 22 * in * sin(t * 0.12F);
            open = in * (0.72F + 0.14F * sin(t * 0.4F));
            aL = -96 * in + 14 * tug;
            zL = 34 * in;
            aR = -96 * in - 14 * tug;
            zR = -34 * in;
            lit = 0.8F;
         }
         case GateD4Vorrum.CLAP -> {
            float up = hold(t, 2, 16, GateD4Vorrum.CHARGES - 3, GateD4Vorrum.CHARGES), down = hold(t, GateD4Vorrum.CHARGES - 2, GateD4Vorrum.CHARGES + 1, GateD4Vorrum.CHARGES + 12, GateD4Vorrum.CLAP_ENDS);
            pitch = -30 * up + 5 * down;
            y += 0.5F * up - 0.4F * down + 0.02F * up * sin(t * 2.7F);
            aL = aR = -100 * up + 6 * down;
            zL = 30 * up + 30 * down;
            zR = -30 * up - 30 * down;
            lL = lR = 26 * up;
            tailUp = 40 * up;
            open = 0.4F * up + 0.9F * down;
            head = -14 * up + 12 * down;
            look = 0;
            lit = 1;
            spokes = !told ? 0 : t < GateD4Vorrum.CHARGES ? 1 : t < GateD4Vorrum.CHARGES + 9 ? 2 : 0;
         }
         case GateD4Vorrum.DAZED -> {
            float f = ramp(t, 0, 6) * (1 - ramp(t, 38, GateD4Vorrum.DAZED_ENDS));
            pitch = -16 * hold(t, 0, 3, 6, 12) + 4 * f;
            y -= 0.4F * f;
            roll = 6 * f * sin(t * 0.24F);
            head = 16 * f;
            look = 26 * f * sin(t * 0.2F);
            open = 0.6F * f;
            zL = 24 * f;
            zR = -24 * f;
         }
         case GateLord.TURN -> {
            float up = hold(t, 2, 14, 22, 26), down = hold(t, 23, 26, 40, 56);
            pitch = -36 * up + 3 * down;
            y += 0.6F * up - 0.36F * down;
            aL = aR = -108 * up;
            zL = 34 * up + 22 * down;
            zR = -34 * up - 22 * down;
            open = Math.max(up, down);
            head = -20 * up - 14 * down;
            look = 0;
            tailUp = 30 * up;
            lit = 1;
         }
         case FloorMob.REEL -> {
            float f = hold(t, 0, 3, 9, 18);
            pitch = -14 * f;
            head = -16 * f;
            look = 20 * f;
         }
         default -> {
         }
      }
      if (gone) {
         if (!(act == GateD4Vorrum.DIVE && t < GateD4Vorrum.GONE - 2)) {
            p.hide("body");
         }
         float grows = act == FloorMob.WAKE ? ramp(t, 0, 20) : 1, beat = 1 + (act == GateD4Vorrum.BURST ? 0.12F * sin(t * 1.6F) : 0);
         p.size("shade", grows * beat + 0.01F, 1, grows * beat + 0.01F);
         this.paws(p, age * (act == GateD4Vorrum.UNDER ? 2 : 1));
      } else {
         p.hide("shade");
      }
      p.move("body", 0, y, z).turn("body", pitch, yaw, roll).turn("chest", 0, chest, 0).turn("head", head - pitch * 0.35F, look, 0);
      p.turn("armL", aL, 0, -zL).turn("armR", aR, 0, -zR).turn("handL", hL, 0, 0).turn("handR", hR, 0, 0).turn("legL", lL - pitch * 0.5F, 0, 0).turn("legR", lR - pitch * 0.5F, 0, 0).turn("footL", -lL * 0.6F, 0, 0).turn("footR", -lR * 0.6F, 0, 0);
      for (int i = 0; i < 3; i++) {
         p.turn("tail" + i, tailUp * 0.6F - (i == 0 ? pitch * 0.2F : 0), tail * (0.7F + 0.3F * i) + 5 * sin(age * 0.07F - i), 0);
      }
      for (int i = 0; i < 4; i++) {
         float a = Mth.PI / 4 + i * Mth.HALF_PI, wide = 64 * open + 2 * sin(age * 0.2F + i) * (0.4F + open);
         p.turn("petal" + i, -Mth.sin(a) * wide, Mth.cos(a) * wide, 0);
      }
      if (open < 0.12F) {
         p.hide("core");
      } else {
         p.size("core", 0.6F + 0.5F * open, 0.6F + 0.5F * open, 0.4F + 0.6F * open);
      }
      // what it swallowed runs along it
      String[] fires = {"tailfire", "fire", "chestfire", "headfire", "treefire"};
      for (int i = 0; i < fires.length; i++) {
         float runs = Mth.frac(age * 0.03F * (0.6F + lit) - i * 0.18F);
         if (lit <= 0 || runs > lit) {
            p.hide(fires[i]);
         }
      }
      if (!beam) {
         p.hide("beam");
      } else {
         int jumps = Mth.floor(t / 2) % 3;
         p.move("beam", (jumps - 1) * 0.22F, jumps == 1 ? 0.12F : 0, 0).size("beam", 1, jumps == 2 ? 1.3F : 1, 1);
      }
      for (int i = 0; i < GateD4Shapes.SPOKES; i++) {
         if (spokes != 1) {
            p.hide("v" + i);
         } else {
            float f = Math.clamp((t + 4 * hash(i, 9)) / (GateD4Vorrum.CHARGES - 6), 0.12F, 1);
            p.size("v" + i, f, 1, f);
         }
         if (spokes != 2 || (Mth.floor(t) + i) % 3 == 0) {
            p.hide("b" + i);
         }
      }
   }

   // ---------------------------------------------------------------- the air

   @Override
   void sky(GateSky sky) {
      float clear = clears(), storm = storm(), age = moodSince();
      int low = GateSky.mix(GateSky.mix(0xFFD6DFA8, 0xFF9CB48C, storm), 0xFFF4DFA6, clear), mid = GateSky.mix(GateSky.mix(0xFF6FAE94, 0xFF3F7468, storm), 0xFFE2D2A8, clear), high = GateSky.mix(GateSky.mix(0xFF2F6A66, 0xFF1C4646, storm), 0xFF8FC4D0, clear), top = GateSky.mix(GateSky.mix(0xFF1D4A4C, 0xFF123234, storm), 0xFF5FA4C4, clear);
      sky.dome(low, low, low, low, mid, high, top);
      sky.disc(196, 9, 3.2, 0xFFFFF6D0, 26, 0x90FFF0B8);
      // the storm goes off to the north
      int thin = clear > 0.02F ? (int)(0xF4 * (1 - clear) + 0x26 * clear) << 24 : 0xF4000000;
      sky.bank(29, 60, 12, thin | GateSky.mix(GateSky.mix(0xFF2A5C5B, 0xFF14363A, storm), 0xFFFFFFFF, clear) & 0xFFFFFF, -0.07, 17);
      sky.bank(17, 33, 6.5, thin | GateSky.mix(GateSky.mix(0xFF397269, 0xFF1C474A, storm), 0xFFFFFFFF, clear) & 0xFFFFFF, 0.09, 11);
      sky.bank(8, 19, 4.2, thin | GateSky.mix(GateSky.mix(0xFF508A78, 0xFF2A5A58, storm), 0xFFFFFFFF, clear) & 0xFFFFFF, 0.05, 5);
      if (clear < 0.3F && storm > 0.3F && flash(age, 7, 80) > 0.5F) {
         sky.disc(170, 22, 1.0, 0xFFE8FFF8, 34, 0x70C8FFF0);
      }
   }

   @Override
   int fog() {
      return GateSky.mix(GateSky.mix(0xFFC4D4A4, 0xFF8FAA86, storm()), 0xFFF0DCA8, clears()) & 0xFFFFFF;
   }

   @Override
   float fogNear() {
      return 50.0F;
   }

   @Override
   float fogFar() {
      return 260.0F;
   }

   @Override
   void light(float lit, float sky, Vector3f colours) {
      float clear = clears(), storm = storm(), up = (0.64F + 0.36F * sky) * (1 - 0.16F * storm);
      colours.set(Mth.lerp(clear, 0.80F, 1.05F) * up + 0.14F * lit, Mth.lerp(clear, 0.98F, 0.96F) * up + 0.16F * lit, Mth.lerp(clear, 0.86F, 0.80F) * up + 0.1F * lit);
   }
}
