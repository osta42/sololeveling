package com.sololeveling.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.sololeveling.FloorMob;
import com.sololeveling.FloorProp;
import com.sololeveling.GateA1;
import com.sololeveling.GateA1Lord;
import com.sololeveling.GateA1Soldier;
import com.sololeveling.GateLord;
import com.sololeveling.GateRoll;
import net.minecraft.client.Minecraft;
import org.joml.Vector3f;

/**
 * How gate a1 moves, and its air: the black sun over the field, and the light that comes over the hill at the end.
 *
 * <p>Bones hang or stand as they were carved; a turn of +x leans forward what stands and swings back what hangs, so an arm is
 * raised by a turn below 0. What a hand holds points forward while the arm hangs, and is turned back by as much as the arm rises.
 */
final class GateA1Art extends FloorArt {
   private static final String[] SIDES = {"L", "R"};

   // ---------------------------------------------------------------- its air

   private static float along(float t, float from, float to) {
      return Math.clamp((t - from) / (to - from), 0.0F, 1.0F);
   }

   /** From 0 to 1: how far the day has come, in the ending. */
   private static float day() {
      return mood() % 10 == 2 ? ramp(moodSince(), 90, 220) : 0.0F;
   }

   @Override
   void sky(GateSky sky) {
      int mood = mood(), unit = mood % 10;
      float since = moodSince(), day = day(), rides = unit == 1 ? 1.0F : 0.0F, gone = Math.min(1.0F, mood / 10 / 8.0F);
      GateRoll.Roll roll = roll();
      boolean red = roll != null && roll.red();
      int[] dusk = {0x1A0B0A, 0x5A221A, 0x9E4428, 0x5C211E, 0x1A0E17}, dawn = {0x6E6A5E, 0xA8A08C, 0xE8D2A0, 0x9CC0DC, 0x5C93C8};
      int[] now = new int[5];
      for (int i = 0; i < 5; i++) {
         now[i] = GateSky.mix(dusk[i], dawn[i], day) & 0xFFFFFF;
      }
      sky.dome(now);
      double flicker = rides * (0.5 + 0.3 * Math.sin(sky.time * 0.31) + 0.2 * Math.sin(sky.time * 0.83)), flare = rides * (1 - ramp(since, 10, 90));
      int ring = red ? 0xFFFF3A28 : 0xFFFFB070, glow = red ? 0x58FF3020 : 0x58FF7A40;
      sky.disc(171, 24, 7.4, 0x00FF7040, 24 + 8 * rides + 10 * flare, faded(glow, 1 + 0.5 * flicker + flare - 0.75 * day));
      // the sun that was behind it all the time
      float bead = unit == 2 ? ramp(since, 88, 100) : 0.0F;
      if (bead > 0) {
         sky.disc(171, 24, 6.7, faded(0xFFFFF6DC, bead), 14 * day, faded(0x90FFE8B0, day));
      }
      float off = unit == 2 ? ramp(since, 94, 185) : 0.0F;
      if (off < 1) {
         int edge = faded(ring, 1 - off);
         sky.disc(171 + 15.5 * off, 24 + 1.5 * off, 6.7 - 0.12 * bead, faded(0xFF160505, 1 - off * off), 0.9 * (1 + rides + flicker), edge);
         if (gone > 0 && unit != 2) {
            // under a time limit the ring goes out, from the left to the right
            for (int i = 0; i < 26; i++) {
               double a = Math.PI * 2 * (i + 0.5) / 26;
               if ((1 - Math.cos(a)) / 2 < gone) {
                  sky.disc(171 + Math.cos(a + Math.PI) * 7.15 / Math.cos(Math.toRadians(24)), 24 + Math.sin(a) * 7.15, 0.95, 0xE0240A08, 0.35, 0xA0240A08);
               }
            }
         }
      }
      if (bead > 0 && off < 0.5F) {
         sky.disc(171 - 6.5, 24, 0.5 + 0.5 * bead, faded(0xFFFFFFFF, bead * (1 - 2 * off)), 7 * bead, faded(0xC0FFF6DC, bead * (1 - 2 * off)));
      }
      sky.bank(12, 21, 5, GateSky.mix(red ? 0x90100406 : 0x503A0E12, 0x38FFF0D0, day), 0.05 + 0.1 * rides, 5);
      sky.bank(28, 36, 7, GateSky.mix(0x38200A12, 0x28FFFFFF, day), 0.03, 9);
      sky.bank(-6, 3, 1.8, GateSky.mix(0xFF321411, 0xFF9C9478, day), 0, 3);
   }

   private static int faded(int colour, double share) {
      return (int)((colour >>> 24) * Math.clamp(share, 0.0, 1.0)) << 24 | colour & 0xFFFFFF;
   }

   @Override
   int fog() {
      return GateSky.mix(0x9E4428, 0xD8C49A, day()) & 0xFFFFFF;
   }

   @Override
   float fogNear() {
      return 45.0F + 45.0F * day();
   }

   @Override
   float fogFar() {
      return 230.0F + 70.0F * day();
   }

   @Override
   void light(float lit, float sky, Vector3f colours) {
      float d = day();
      colours.set(0.46F + 0.62F * lit, 0.33F + 0.50F * lit, 0.31F + 0.38F * lit).lerp(new Vector3f(0.86F + 0.2F * lit, 0.80F + 0.2F * lit, 0.70F + 0.2F * lit), d);
   }

   // ---------------------------------------------------------------- creatures

   @Override
   void pose(FloorMob mob, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int act, float t, float walk, float step, float dying) {
      if (mob instanceof GateA1Lord lord) {
         marshal(p, lord.mounted(), age, act, t, walk, step, lord.phase(), lord.flag(GateA1Lord.PLANTED), lord.flag(GateA1Lord.BURNS), lord.flag(GateA1Lord.AGAIN));
         return;
      }
      if (!(mob instanceof GateA1Soldier soldier)) {
         return;
      }
      float clock = mob.level().getGameTime() % GateA1Soldier.LOOP + partial, own = age + mob.getId() * 13;
      // woken, he stops dead in the middle of the blow; only then does he let go of it
      float frozen = 0;
      if (act == FloorMob.SLEEP) {
         frozen = 1;
      } else if (act == FloorMob.WAKE) {
         clock = (clock - t % GateA1Soldier.LOOP + GateA1Soldier.LOOP) % GateA1Soldier.LOOP;
         frozen = 1 - ramp(t, 12, 28);
         p.turn("head", 0, 0, 0);
      }
      if (act == GateA1Soldier.DOWN) {
         down(p, soldier instanceof GateA1Soldier.Lancer, t);
      }
      switch (soldier) {
         case GateA1Soldier.Standfast s -> standfast(p, own, act, t, walk, step, dying, frozen, clock, s.flag(GateA1Soldier.PAIR));
         case GateA1Soldier.Unhorser u -> unhorser(p, own, act, t, walk, step, dying, frozen, clock, u.flag(GateA1Soldier.PAIR), u.flag(GateA1Soldier.SECOND));
         case GateA1Soldier.Fletcher f -> fletcher(p, own, act, t, walk, step, dying, frozen, clock);
         case GateA1Soldier.Lancer l -> lancer(p, own, act, t, walk, step, dying, frozen);
         case GateA1Soldier.Bearer b -> bearer(p, own, act, t, walk, step, dying, frozen, b.flag(GateA1Soldier.Bearer.PLANTED));
         default -> {
         }
      }
      if (act == FloorMob.WAKE) {
         // the head first, then the rest of him
         float jerk = hold(t, 10, 14, 18, 26);
         p.turn("head", -6 * jerk, 24 * jerk, 5 * jerk);
      } else if (act == FloorMob.REEL) {
         float r = Math.min(1, t / 5);
         p.turn("body", -16 * r + 4 * sin(own * 0.3F), 0, 7 * sin(own * 0.17F) * r).turn("head", 20 * r, 0, 12 * sin(own * 0.21F) * r);
      }
   }

   /** Struck down beneath his standard; at the end of it he gets up again. */
   private static void down(DeepArt.Pose p, boolean rider, float t) {
      float d = ramp(t, 0, 7) * (1 - ramp(t, 22, 39));
      if (!rider) {
         p.turn("root", 0, 0, 0);
         sink(p, 0.86F * d);
         p.turn("body", 74 * d, 0, 0).turn("head", 14 * d, 0, 12 * d);
         p.turn("legL", -20 * d, 0, 14 * d).turn("shinL", 95 * d, 0, 0).turn("legR", -8 * d, 0, -14 * d).turn("shinR", 100 * d, 0, 0);
      }
   }

   private static void sink(DeepArt.Pose p, float blocks) {
      p.move("body", 0, -blocks, 0).move("legL", 0, -blocks, 0).move("legR", 0, -blocks, 0).move("coat", 0, -blocks, 0);
   }

   /** On the right knee, the left foot before him. {@code hip} is how high his hips are, in blocks. */
   private static void kneel(DeepArt.Pose p, float k, float hip) {
      sink(p, hip * k);
      p.turn("legL", -82 * k, 0, 6 * k).turn("shinL", 84 * k, 0, 0).turn("legR", 6 * k, 0, 0).turn("shinR", 82 * k, 0, 0);
   }

   /** Legs, breath, head and cloak: what all who walk have in common. */
   private static void stride(DeepArt.Pose p, float age, float walk, float step, float wide) {
      float a = sin(step), b = sin(step + 1.5708F);
      p.turn("legL", a * wide * walk, 0, 0).turn("legR", -a * wide * walk, 0, 0);
      p.turn("shinL", Math.max(0, b) * 1.3F * wide * walk, 0, 0).turn("shinR", Math.max(0, -b) * 1.3F * wide * walk, 0, 0);
      p.move("body", 0, -0.035F * walk * Math.abs(a), 0).turn("body", 4 * walk + 0.9F * sin(age * 0.06F), 3 * a * walk, 1.6F * b * walk);
      p.turn("head", -3 * walk + 1.2F * sin(age * 0.047F), 2 * sin(age * 0.031F), 0);
      p.turn("cloak", 5 + 16 * walk + 3 * sin(age * 0.09F), 0, 2 * sin(age * 0.07F)).turn("coat", 0, 0, 1.2F * a * walk);
   }

   /** Raises an arm: the upper part by so much, the fore part by so much more, and outward. */
   private static void arm(DeepArt.Pose p, String side, float upper, float fore, float out) {
      p.turn("arm" + side, -upper, 0, side.equals("L") ? out : -out).turn("fore" + side, -fore, 0, 0);
   }

   /** What a hand holds: level at 0, its point up above that. The arm has been raised by {@code raised} altogether. */
   private static void held(DeepArt.Pose p, String what, float raised, float up, float aside) {
      p.turn(what, raised - up, aside, 0);
   }

   /** As above, and slid through the hand along its own length, so that it never leaves the fist. */
   private static void held(DeepArt.Pose p, String what, float raised, float up, float aside, float slid) {
      held(p, what, raised, up, aside);
      float a = (raised - up) * 0.017453F, b = aside * 0.017453F, flat = sin(a + 1.5708F) * slid;
      p.move(what, sin(b) * flat, -sin(a) * slid, sin(b + 1.5708F) * flat);
   }

   private static void standfast(DeepArt.Pose p, float age, int act, float t, float walk, float step, float dying, float frozen, float clock, boolean pair) {
      stride(p, age, walk, step, 24);
      float push = 0, dip = 0, pull = 0, stab = 0, k = 0, up = 8, high = 0, low = 0;
      if (frozen > 0 && pair) {
         // he strikes high, is struck at low, and thrusts; each stopped by a finger's breadth
         high = hold(clock, 2, 10, 14, 22) * frozen;
         low = hold(clock, 24, 29, 32, 40) * frozen;
         pull = hold(clock, 40, 45, 45, 48) * frozen;
         stab = hold(clock, 45, 48, 51, 62) * frozen * 0.7F;
      } else if (frozen > 0) {
         // he marches on the spot
         stride(p, 0, 0.55F * frozen, age * 0.16F, 24);
      }
      switch (act) {
         case GateA1Soldier.Standfast.THRUST -> {
            pull = hold(t, 0, 9, 10, 12);
            stab = hold(t, 10, 12, 16, 25);
         }
         case GateA1Soldier.Standfast.SHOVE -> {
            dip = hold(t, 0, 8, 11, 14);
            push = hold(t, 11, 14, 17, 27);
         }
         case GateA1Soldier.Standfast.KNEEL -> k = hold(t, 0, 14, 76, 89);
         default -> {
         }
      }
      float d = ramp(dying, 0, 0.45F), sit = ramp(dying, 0.5F, 0.95F);
      kneel(p, Math.max(k, d), 0.57F);
      p.turn("body", 11 * stab + 16 * push - 5 * pull + 6 * k + 16 * d + 14 * sit, -14 * pull + 16 * stab, 0).turn("head", -8 * k + 26 * d, 0, 8 * sit);
      float left = 34 + 12 * push, fore = 46 - 10 * push - 8 * dip;
      arm(p, "L", left, fore, -10);
      p.turn("shield", left + fore + 12 * dip - 10 * high + 24 * d, 0, 0).move("shield", -0.2F + 0.1F * stab, -0.34F - 0.16F * dip - 0.1F * low, 0.22F * push + 0.04F * sin(step * 2) * walk);
      float upper = -16 - 26 * pull + 74 * stab + 60 * high + 10 * k, f = 62 - 44 * stab - 10 * k;
      arm(p, "R", upper * (1 - d), f * (1 - 0.5F * d), 6);
      held(p, "pike", upper * (1 - d) + f * (1 - 0.5F * d), up * (1 - stab) + 26 * high - 8 * low + 12 * k + 40 * d - 6 * stab, 3, -0.35F * pull - (pair ? 1.1F * frozen : 0));
   }

   private static void unhorser(DeepArt.Pose p, float age, int act, float t, float walk, float step, float dying, float frozen, float clock, boolean pair, boolean second) {
      stride(p, age, walk, step, 32);
      float crouch = 0.35F, hook = 0, drag = 0, plant = 0, fly = 0, whirl = 0, thrown = 0, haul = 0, high = 0, low = 0;
      if (frozen > 0) {
         if (pair) {
            // he wards the high one, sweeps low himself, and turns the thrust aside
            high = hold(clock, 3, 10, 14, 22) * frozen;
            low = hold(clock, 24, 30, 33, 42) * frozen;
            hook = hold(clock, 42, 47, 51, 64) * frozen * 0.6F;
         } else {
            stride(p, 0, 0.4F * frozen, age * 0.12F, 22);
         }
      }
      switch (act) {
         case GateA1Soldier.Unhorser.HOOK -> {
            hook = hold(t, 0, 7, 12, 14);
            drag = hold(t, 12, 15, 19, 27);
         }
         case GateA1Soldier.Unhorser.VAULT -> {
            plant = hold(t, 0, 9, 15, 18);
            fly = hold(t, 16, 20, 25, 30);
            crouch = 0.35F + 0.5F * hold(t, 26, 29, 32, 42);
         }
         case GateA1Soldier.Unhorser.DRAG -> {
            whirl = hold(t, 0, 5, 16, 18);
            thrown = hold(t, 17, 20, 36, 44);
            haul = hold(t, 19, 23, 38, 45);
         }
         default -> {
         }
      }
      float d = ramp(dying, 0, 0.7F);
      sink(p, 0.1F * crouch + 0.62F * d);
      p.turn("legL", -16 * crouch - 46 * fly - 24 * d, 0, 5).turn("shinL", 26 * crouch + 70 * fly + 96 * d, 0, 0).turn("legR", 8 * crouch - 20 * fly + 6 * d, 0, -5).turn("shinR", 16 * crouch + 84 * fly + 90 * d, 0, 0);
      p.turn("body", 10 * crouch + 22 * hook + 12 * plant - 12 * haul + 28 * fly + 64 * d, -18 + 26 * drag + 14 * whirl, -8 * d).turn("head", -10 * crouch - 14 * hook, 16, 0);
      float upper = 24 + 28 * hook - 50 * drag + 34 * plant + 110 * whirl + 44 * thrown - 38 * haul + 40 * high, fore = 52 - 30 * hook + 34 * drag + 30 * whirl - 20 * thrown + 34 * haul;
      arm(p, "R", upper * (1 - d), fore * (1 - 0.6F * d), 8);
      arm(p, "L", (52 + 10 * hook + 20 * plant + 30 * high) * (1 - d), 30 + 10 * drag, -18 * (1 - whirl));
      float raised = upper * (1 - d) + fore * (1 - 0.6F * d);
      held(p, "pole", raised, 26 - 48 * hook - 44 * drag - 74 * plant + 10 * fly + 34 * high - 40 * low - 60 * whirl - 60 * thrown, 26 - 26 * drag - 26 * hook - 18 * high, -0.5F * frozen * (pair ? 1 : 0) - 0.7F * drag + 0.3F * hook);
      // the rope: over his head, then out along the lane
      if (whirl > 0.02F || thrown > 0.02F) {
         float turn = t < 18 ? t * 48 : 0, l = t < 18 ? 0.62F : 0.6F + 4.4F * thrown;
         p.turn("line", raised + 6 * whirl - 7 * thrown, turn, 0).size("line", 1, 1, l);
      } else {
         p.hide("line");
      }
      p.turn("coil", 0, 0, 4 * sin(step) * walk);
   }

   private static void fletcher(DeepArt.Pose p, float age, int act, float t, float walk, float step, float dying, float frozen, float clock) {
      stride(p, age, walk, step, 24);
      float aim = 0.12F, draw = 0, hand = 0, sky = 0, call = 0;
      boolean nock = false;
      if (frozen > 0) {
         // he draws, holds, and lets the string down again, for ever
         aim = 0.12F + 0.88F * frozen * hold(clock, 4, 18, 52, 68);
         hand = draw = frozen * hold(clock, 14, 32, 44, 58);
         nock = true;
      }
      switch (act) {
         case GateA1Soldier.Fletcher.LOOSE -> {
            aim = 0.12F + 0.88F * hold(t, 0, 5, 18, 24);
            draw = ramp(t, 3, 11) * (1 - along(t, 14, 14.8F));
            hand = hold(t, 3, 11, 16, 23);
            nock = t < 14;
         }
         case GateA1Soldier.Fletcher.RAIN -> {
            aim = 0.12F + 0.88F * hold(t, 0, 7, 30, 40);
            draw = ramp(t, 6, 19) * (1 - along(t, 24, 24.8F));
            hand = hold(t, 6, 19, 26, 37);
            sky = hold(t, 2, 14, 28, 38);
            nock = t < 24;
         }
         case GateA1Soldier.Fletcher.CALL -> call = hold(t, 0, 7, 22, 33);
         default -> {
         }
      }
      float d = ramp(dying, 0, 0.8F), turn = 70 * aim, lift = 88 + 24 * sky;
      sink(p, 0.7F * d);
      p.turn("legL", -10 * aim - 60 * d, 0, 6 * aim).turn("shinL", 110 * d, 0, 0).turn("legR", 8 * aim - 30 * d, 0, -4 * aim).turn("shinR", 118 * d, 0, 0);
      p.turn("body", 40 * d, -turn + 24 * call, 22 * sky).turn("head", 20 * d - 24 * sky, turn - 20 * call, 0);
      p.turn("armL", -lift * aim * (1 - d), turn, 6).turn("foreL", -6 * (1 - aim), 0, 0);
      p.turn("bow", (lift * aim * (1 - d) + 6 * (1 - aim)) - 24 * sky * aim * (1 - d) - 34 * (1 - aim), 0, 0);
      // the right hand goes to the string and back to his cheek, the elbow behind it; let go, it stays there a moment
      float high = hand * sky;
      p.turn("armR", (-86 + 11 * hand + 23 * high) * aim - 84 * call, (47 + 18 * hand + 29 * high) * aim, (52 - 49 * hand - 18 * high) * aim - 10 * call);
      p.turn("foreR", -3 - 11 * (1 - aim) - (55 * hand + 25 * high) * aim - 4 * call, 0, (70 * hand - 29 * high) * aim);
      float angle = 23.7F * draw;
      p.turn("stringA", angle, 0, 0).size("stringA", 1, 1 + 0.09F * draw, 1).turn("stringB", -angle, 0, 0).size("stringB", 1, 1 + 0.09F * draw, 1);
      if (nock) {
         p.move("nock", 0, 0, -0.55F * draw);
      } else {
         p.hide("nock");
      }
   }

   private static void bearer(DeepArt.Pose p, float age, int act, float t, float walk, float step, float dying, float frozen, boolean planted) {
      stride(p, age, walk, step, 20);
      float lift = 0, drive = 0, back = 0, sweep = 0, shove = 0;
      switch (act) {
         case GateA1Soldier.Bearer.STAND_TO, GateA1Soldier.Bearer.FERRULE -> {
            float hit = act == GateA1Soldier.Bearer.STAND_TO ? 24 : 22;
            lift = hold(t, 0, 14, hit - 3, hit);
            drive = hold(t, hit - 2, hit + 1, hit + 8, hit + 14);
         }
         case GateA1Soldier.Bearer.SWEEP -> {
            back = hold(t, 0, 15, 17, 21);
            sweep = hold(t, 17, 22, 26, 36);
         }
         case GateA1Soldier.Bearer.FIST -> {
            back = 0.5F * hold(t, 0, 9, 11, 14);
            shove = hold(t, 11, 14, 17, 27);
         }
         default -> {
         }
      }
      float d = ramp(dying, 0, 0.5F);
      kneel(p, Math.max(0.35F * drive, d), 0.7F);
      p.turn("body", -9 * lift + 20 * drive + 14 * shove + 10 * d, -46 * back + 54 * sweep, 0).turn("head", -10 * lift + 34 * ramp(dying, 0.3F, 0.8F) + 10 * frozen, 26 * back - 30 * sweep, 0);
      if (planted) {
         arm(p, "R", 26 - 30 * back + 60 * shove, 60 - 50 * shove, 8);
         arm(p, "L", 26 + 60 * shove, 60 - 50 * shove, 8);
         p.hide("standard").hide("cloth");
         return;
      }
      // both hands at the pole, upright before him: he does not let it touch the ground, not even now
      float upper = 32 + 104 * lift - 10 * drive + 34 * sweep, fore = 58 - 26 * lift - 30 * drive - 34 * sweep;
      arm(p, "R", upper, fore, -14 + 26 * back);
      arm(p, "L", 44 + 92 * lift + 24 * sweep, 52 - 26 * lift - 16 * drive - 20 * sweep, -26);
      float over = upper + fore, lean = 5 * walk - 34 * back + 78 * sweep;
      p.turn("standard", over + lean, 0, 26 * back).move("standard", 0, -0.45F * drive, 0);
      float wind = 6 * sin(age * 0.07F) + 3 * sin(age * 0.16F);
      p.turn("cloth", -lean * 0.8F + 10 * walk + wind + 30 * drive - 40 * lift * (1 - along(t, 0, 20)), 0, 3 * sin(age * 0.05F) - 24 * back);
   }

   // ---------------------------------------------------------------- horses

   /**
    * A horse. {@code run} is 0 at a stand and 1 at the gallop, {@code go} how far its legs have come. {@code rear} stands it on its
    * hind legs, {@code knees} puts it on its fore ones, {@code lie} lays it down as horses lie. {@code big} is the size it was carved at.
    */
   private static void steed(DeepArt.Pose p, float age, float run, float go, float rear, float knees, float lie, float big) {
      float gallop = ramp(run, 0.5F, 0.95F), up = 1 - Math.max(rear, Math.max(knees, lie));
      for (int i = 0; i < 2; i++) {
         String l = SIDES[i];
         // at a walk the legs follow each other in fours, at the gallop fore and hind go nearly together
         float fore = go + (i == 0 ? 0 : 3.1416F + (0.75F - 3.1416F) * gallop), hind = go + (i == 0 ? 1.5708F : 4.7124F) * (1 - gallop) + (i == 0 ? 2.9F : 3.6F) * gallop;
         float wide = (22 + 26 * gallop) * Math.min(1, run * 2.2F) * up;
         float beat = sin(age * 0.5F + i * 2);
         p.turn("fore" + l + "g", sin(fore) * wide - (52 + 16 * beat) * rear - 62 * lie - (i == 0 ? 58 : 34) * knees, 0, 0);
         p.turn("knee" + l, Math.max(0, sin(fore + 1.5708F)) * wide * 1.7F + (92 + 20 * beat) * rear + 148 * lie + (i == 0 ? 132 : 118) * knees, 0, 0);
         p.turn("hind" + l + "g", sin(hind) * wide + 34 * rear * 0.9F - 76 * lie - 12 * knees, 0, (i == 0 ? 10 : -10) * lie);
         p.turn("hock" + l, -Math.max(0, -sin(hind + 1.5708F)) * wide * 0.9F - 6 * rear + 34 * lie, 0, 0);
      }
      float bob = sin(go + 0.6F);
      p.move("horse", 0, big * (0.09F * Math.abs(bob) * run * up - 0.62F * knees - 1.42F * lie + 0.34F * rear), -0.85F * big * rear);
      p.turn("horse", (4.5F * bob * gallop) * up - 40 * rear + 21 * knees, 0, 1.2F * sin(go * 0.5F) * run * up);
      p.turn("neck", 3 * sin(age * 0.05F) - 7 * bob * run + 12 * gallop + 14 * rear + 6 * knees + 38 * lie, 2 * sin(age * 0.033F), 0);
      p.turn("skull", 4 * sin(age * 0.041F) - 14 * gallop - 12 * rear + 24 * lie, 0, 0);
      p.turn("tail", 7 + 38 * gallop + 5 * sin(age * 0.09F) + 24 * rear - 20 * lie, 6 * sin(age * 0.07F), 5 * sin(age * 0.06F));
      p.turn("cloth", 0, 0, 1.4F * sin(age * 0.08F)).size("cloth", 1, 1 + 0.03F * sin(age * 0.11F) - 0.3F * lie, 1);
   }

   private static void lancer(DeepArt.Pose p, float age, int act, float t, float walk, float step, float dying, float frozen) {
      float go = step * 2.2F, run = walk, rear = 0, knees = 0, low = 0, cut = 0, back = 0, off = 0, lie = ramp(dying, 0, 0.7F), scrape = 0;
      switch (act) {
         case GateA1Soldier.Lancer.CHARGE -> {
            low = ramp(t, 8, 22);
            scrape = hold(t, 9, 12, 13, 16) + hold(t, 17, 20, 21, 24);
            run = t > 25 ? 1 : 0.35F * (1 - along(t, 12, 15));
            go = t > 25 ? t * 1.35F : -t * 0.4F;
         }
         case GateA1Soldier.Lancer.CUT -> {
            back = hold(t, 0, 10, 12, 14);
            cut = hold(t, 12, 15, 18, 26);
         }
         case GateA1Soldier.Lancer.STAMP -> {
            rear = hold(t, 1, 12, 18, 22);
            knees = 0.12F * hold(t, 21, 23, 40, 47);
         }
         case GateA1Soldier.Lancer.DAZED -> {
            low = 1 - ramp(t, 0, 10);
            rear = 0.3F * hold(t, 0, 3, 5, 14);
         }
         case GateA1Soldier.Lancer.THROWN -> {
            off = ramp(t, 0, 8) * (1 - ramp(t, 36, 45));
            rear = 0.35F * hold(t, 0, 4, 7, 16);
         }
         default -> {
         }
      }
      steed(p, age, run, go, rear, knees, lie, 0.88F);
      p.turn("foreLg", -26 * scrape, 0, 0).turn("kneeL", 44 * scrape, 0, 0).hide("fire");
      if (act == GateA1Soldier.Lancer.DAZED) {
         p.turn("neck", 24 + 6 * sin(age * 0.22F), 0, 0).turn("rider", 14, 0, 9 * sin(age * 0.17F));
      }
      // he sits; his legs end in the saddle
      p.turn("legL", -34, 0, 40).turn("shinL", 52, 0, 0).turn("legR", -34, 0, -40).turn("shinR", 52, 0, 0);
      p.move("rider", 0, -2.05F * off - 0.08F * sin(go + 1.2F) * run * 0.6F, 2.5F * off).turn("rider", 84 * off + 10 * (run > 0.9F ? 1 : 0) * low + 28 * rear + 58 * lie, -26 * cut + 20 * back, 0);
      p.turn("cloak", 10 + 44 * run + 5 * sin(age * 0.2F), 0, 0).turn("head", -8 * low + 26 * lie, 0, 0).turn("body", 2 * sin(age * 0.06F), 0, 0);
      float upper = 6 + 14 * low, fore = 66 - 26 * low;
      arm(p, "R", upper, fore, 12);
      held(p, "lance", upper + fore, 58 * (1 - low) + 5 * low - 40 * lie + 6 * frozen, 0);
      arm(p, "L", 30 + 110 * back + 24 * cut, 48 - 30 * cut, 12 + 34 * back + 46 * cut);
      if (back + cut > 0.02F) {
         held(p, "sabre", 78 + 110 * back - 6 * cut, 40 * back - 4 * cut, 40 * cut);
      } else {
         p.hide("sabre");
      }
   }

   // ---------------------------------------------------------------- the Marshal

   /** What his cloth does: {@code down} is how far the standard is leant forward, {@code wind} how fast he goes. */
   private static void colours(DeepArt.Pose p, float age, float down, float wind, float wrap, boolean burns) {
      for (int k = 0; k < 6; k++) {
         float wave = sin(age * 0.085F - k * 0.75F), more = sin(age * 0.19F - k * 1.1F);
         p.turn("flag" + k, -down * 0.86F + (5 + 9 * wind) * wave + 26 * wind + 34 * wrap, 5 * wave, 2.5F * more);
         p.turn("tail" + k, (7 + 10 * wind) * more + 14 * wind + 44 * wrap, 0, 3 * wave);
         if (burns) {
            p.size("burn" + k, 1, 1.2F + 0.7F * more + 0.4F * sin(age * 0.6F + k * 2), 1);
         } else {
            p.hide("burn" + k);
         }
      }
      for (int i = 0; i < 9; i++) {
         float wave = sin(age * 0.07F + i * 0.8F);
         p.turn("cape" + i, 3 + 30 * wind + 4 * wave, 0, (i - 4) * (0.8F + 1.6F * wind) + 2 * wave);
      }
      p.turn("plume", 6 + 16 * wind + 4 * sin(age * 0.1F), 0, 2 * sin(age * 0.06F));
   }

   private static void marshal(DeepArt.Pose p, boolean mounted, float age, int act, float t, float walk, float step, int phase, boolean planted, boolean burns, boolean again) {
      float go = step * (mounted ? 1.25F : 0.8F), run = walk, wind = walk;
      float down = 0, back = 0, across = 0, rear = 0, knees = 0, pull = 0, stab = 0, lift = 0, drive = 0, net = 0, wrap = 0, bow = 0, breathe = 0, kneel = 0, look = 0, left = 0, haul = 0, aside = 0, raise = 0,
         scrape = 0, breath = sin(age * 0.05F);
      switch (act) {
         case GateA1Lord.RIDE -> {
            down = ramp(t, 9, 25);
            scrape = hold(t, 9, 12, 13, 16) + hold(t, 17, 20, 21, 24);
            boolean off = t > 33;
            run = off ? 1 : 0.3F * (1 - along(t, 14, 18));
            go = off ? t * 0.8F : -t * 0.3F;
            wind = off ? 1 : 0.1F;
         }
         case GateA1Lord.WHEEL, GateA1Lord.STUMBLE, GateA1Lord.SNAG -> {
            down = 1 - ramp(t, 0, 16);
            wind = Math.max(walk, 0.7F * (1 - ramp(t, 0, 20)));
            if (act == GateA1Lord.SNAG) {
               knees = hold(t, 0, 4, 74, 90);
               aside = hold(t, 0, 5, 70, 88);
            } else if (act == GateA1Lord.STUMBLE) {
               knees = 0.45F * hold(t, 0, 5, 14, 29);
               bow = 0.5F * hold(t, 0, 5, 14, 29);
            }
         }
         case GateA1Lord.SWEEP -> {
            back = hold(t, 1, 17, 19, 23);
            across = hold(t, 19, 26, 29, 40);
         }
         case GateA1Lord.REAR -> {
            rear = hold(t, 1, 17, 22, 26);
            knees = 0.16F * hold(t, 25, 27, 60, 72);
         }
         case GateA1Lord.LINE -> {
            for (int k = 0; k < 3; k++) {
               float hit = 16 + 14 * k;
               pull += hold(t, k == 0 ? 0 : hit - 9, hit - 3, hit - 2, hit);
               stab += hold(t, hit - 2, hit + 1, hit + 3, hit + (k == 2 ? 14 : 6));
            }
         }
         case GateA1Lord.DROP -> {
            stab = 1 - ramp(t, 0, 8);
            bow = hold(t, 0, 8, 26, 35);
         }
         case GateA1Lord.PLANT -> {
            lift = hold(t, 1, 18, 26, 30);
            drive = hold(t, 27, 31, 36, 46);
         }
         case GateA1Lord.TAKE -> {
            net = hold(t, 1, 13, 17, 20);
            across = 0.8F * hold(t, 17, 22, 50, 60);
            wrap = hold(t, 19, 23, 50, 60);
         }
         case GateA1Lord.HAUL -> {
            wrap = 0.5F * (1 - ramp(t, 6, 40));
            haul = hold(t, 0, 5, 38, 45);
         }
         case GateA1Lord.CHARGE -> {
            down = 0.55F * ramp(t, 30, 50);
            run = 1;
            go = t * (mounted ? 0.8F : 0.72F);
            wind = 1;
         }
         case GateA1Lord.BREATH -> breathe = hold(t, 0, 10, 66, 80);
         case GateA1Lord.SQUARE -> raise = hold(t, 0, 10, 28, 40);
         case GateA1Lord.VOLLEY -> left = Math.max(hold(t, 0, 7, 9, 13), Math.max(hold(t, 14, 21, 23, 27), hold(t, 28, 35, 37, 44)));
         case GateA1Lord.FELLED -> {
            bow = hold(t, 0, 6, 56, 70);
            kneel = mounted ? 0 : 0.8F * bow;
         }
         case GateA1Lord.PULL -> {
            haul = 0.6F * hold(t, 0, 6, 34, 40);
            bow = 0.6F * hold(t, 2, 12, 28, 40);
         }
         case FloorMob.REEL -> {
            bow = 0.7F * Math.min(1, t / 5);
            aside = 0.6F * sin(age * 0.2F);
         }
         case FloorMob.WAKE -> look = -0.3F * hold(t, 14, 24, 34, 48);
         case GateLord.TURN -> {
            if (phase == 2) {
               // the horse sinks away beneath him; then a hand on its neck
               float up = Math.max(0, 1.95F - 2.4F * ramp(t, 4, 36)) * (1 - along(t, 24, 40));
               p.move("rider", 0, up, 0);
               float seat = 1 - ramp(t, 20, 36);
               p.turn("legL", -40 * seat, 0, 34 * seat).turn("shinL", 50 * seat, 0, 0).turn("legR", -40 * seat, 0, -34 * seat).turn("shinR", 50 * seat, 0, 0);
               float hand = hold(t, 38, 46, 62, 74);
               p.turn("chest", 26 * hand, 24 * hand, 6 * hand).turn("helm", 20 * hand, 10 * hand, 0).turn("armL", -34 * hand, 0, 16 * hand);
               raise = 0.5F * hold(t, 74, 82, 84, 90);
            } else {
               kneel = mounted ? 0 : hold(t, 8, 24, 70, 90);
               look = hold(t, 24, 40, 66, 84);
               raise = 0.8F * hold(t, 78, 88, 92, 100);
            }
         }
         default -> {
         }
      }
      if (mounted) {
         steed(p, age, run, go, rear, knees, 0, 1.7F);
         p.turn("foreLg", -26 * scrape, 0, 0).turn("kneeL", 44 * scrape, 0, 0);
         p.turn("rider", 30 * rear - 14 * knees - 8 * wind * down, 0, 0).move("rider", 0, -0.09F * sin(go + 1.3F) * run, 0);
         p.turn("neck", 10 * bow, 0, 0);
         if (again) {
            // it got up again as bones, with fire between them
            p.hide("hide").size("fire", 1, 1.05F + 0.14F * sin(age * 0.7F), 1);
         } else {
            p.hide("fire");
         }
      } else {
         float a = sin(go), b = sin(go + 1.5708F), wide = run > 0.95F ? 40 : 25;
         p.turn("legL", a * wide * run, 0, 0).turn("legR", -a * wide * run, 0, 0).turn("shinL", Math.max(0, b) * wide * 1.3F * run, 0, 0).turn("shinR", Math.max(0, -b) * wide * 1.3F * run, 0, 0);
         p.move("rider", 0, -0.1F * Math.abs(a) * run, 0);
         onKnee(p, kneel);
         float half = 1 - Math.abs(b);
         p.turn("chest", 0, 3 * a * run, 1.5F * half * run);
         if (stab > 0 || pull > 0) {
            // a half step with each thrust
            p.turn("legL", -26 * stab + 6 * pull, 0, 0).turn("shinL", 18 * stab, 0, 0).turn("legR", 24 * stab, 0, 0).move("rider", 0, -0.16F * stab, 0.35F * stab);
         }
      }
      p.turn("chest", 1.2F * breath + 7 * wind + 12 * stab - 6 * pull - 10 * lift + 20 * drive + 26 * bow + (24 + 5 * sin(age * 0.16F)) * breathe - 6 * raise + 8 * haul * sin(t * 0.35F),
         -48 * back + 62 * across - 40 * net - 12 * pull + 14 * stab, 9 * aside);
      p.turn("helm", 10 * bow + 16 * breathe - 5 * wind - 42 * look - 10 * lift, 30 * back - 34 * across + 22 * net, 0);
      // the right arm and what it holds
      float upper = 14 + 26 * down - 44 * pull + 62 * stab + 118 * lift + 26 * drive + 30 * across + 30 * net + 34 * breathe + 96 * raise + 24 * haul * sin(t * 0.35F),
         fore = 40 - 16 * down + 70 * pull - 32 * stab - 20 * lift - 18 * drive - 24 * across + 18 * net + 16 * breathe - 30 * raise + 20 * haul;
      p.turn("armR", -upper, 0, -(6 + 46 * back + 10 * across)).turn("foreR", -fore, 0, 0);
      float over = upper + fore;
      if (planted) {
         p.hide("standard");
         held(p, "sword", over, 46 * (1 - Math.max(stab, pull)) + 4 * pull - 4 * stab, 0);
         for (int k = 0; k < 6; k++) {
            p.hide("flag" + k).hide("tail" + k).hide("burn" + k);
         }
      } else {
         p.hide("sword");
         float level = Math.min(1, Math.max(stab, pull)), lean = 5 + 8 * wind + 72 * down + 73 * level + 66 * across + 20 * net + 104 * (act == GateA1Lord.DROP ? bow : 0) * 0.3F - 8 * raise + 12 * bow;
         p.turn("standard", over + lean, 0, 40 * back + 14 * net - 6 * aside).move("standard", 0, -0.7F * drive, 0);
      }
      colours(p, age, planted ? 0 : 72 * down + 60 * Math.min(1, stab + pull) + 50 * across, wind + 0.6F * across + 0.4F * back, wrap + 0.5F * net, burns && !planted);
      if (planted) {
         for (int k = 0; k < 6; k++) {
            p.hide("burn" + k);
         }
      }
      // the left: at the rein, at the pole, or lifted
      if (mounted) {
         p.turn("armL", -26 - 116 * left - 70 * lift - 20 * raise + 14 * rear, 0, 8 + 10 * left).turn("foreL", -44 + 30 * left, 0, 0);
         if (left + lift > 0.1F) {
            p.hide("rein");
         }
      } else {
         float both = Math.max(Math.max(lift, drive), Math.max(haul, Math.min(1, stab + pull) * (planted ? 0 : 1)));
         p.turn("armL", -8 - 130 * left - 104 * lift - 52 * both * (1 - lift) - 40 * breathe + 20 * sin(go) * run - 24 * haul * sin(t * 0.35F + 2), 0, 8 - 34 * both + 10 * left);
         p.turn("foreL", -18 - 34 * both + 10 * left - 20 * breathe, 0, 0);
      }
      p.hide("order").hide("within");
   }

   /** On one knee: his hips are 2.9 blocks high, his knee half as much. */
   private static void onKnee(DeepArt.Pose p, float k) {
      p.move("rider", 0, -1.5F * k, 0).turn("legL", -86 * k, 0, 6 * k).turn("shinL", 88 * k, 0, 0).turn("legR", 4 * k, 0, 0).turn("shinR", 86 * k, 0, 0);
   }

   /** What is left of him, in the ending: tick by tick as the plan tells it. */
   private static void relieved(DeepArt.Pose p, float yaw, float age, float t, boolean order) {
      p.hide("sword").hide("rein");
      float still = 1 - ramp(t, 20, 46), south = ramp(t, 18, 50), hand = t < 62 ? 1 : 0;
      // the shortest way round to the road, which is south
      p.turn("rider", 0, net.minecraft.util.Mth.wrapDegrees(yaw) * south, 0);
      float read = order ? hold(t, 66, 74, 86, 92) : 0, tuck = order ? hold(t, 86, 92, 95, 100) : 0;
      float salute = order ? hold(t, 98, 106, 120, 130) : hold(t, 66, 76, 98, 110);
      // both hands go to the helm, lift it off, and carry it down to his knee
      float off = ramp(t, 174, 184), lifts = ramp(t, 182, 190), settle = ramp(t, 198, 212), own = 1 - off;
      float upper = 14 + 48 * still * hand + 10 * (1 - still) * hand + 128 * salute + 30 * read, fore = 40 * hand + 96 * salute + 50 * read + 8;
      p.turn("armR", -upper * own + (-109 + 116 * settle) * off, (7 + 25 * settle) * off, (-6 - 12 * salute) * own + (28 - 15 * settle) * off).turn("foreR", -fore * own - (80 + 29 * settle) * off, 0, (6 + 8 * settle) * off);
      float l = 8 + 38 * read + 34 * tuck, f = 12 + 62 * read + 86 * tuck;
      p.turn("armL", -l * own + (-109 + 128 * settle) * off, (-7 - 15 * settle) * off, (6 - 20 * tuck) * own - (28 - 28 * settle) * off).turn("foreL", -f * own - (80 + 45 * settle) * off, 0, -(6 + 7 * settle) * off);
      p.turn("chest", 18 * still * 0.6F + 26 * settle, 0, 5 * settle).turn("helm", -7 * hold(t, 24, 44, 66, 90) + 24 * read - 12 * hold(t, 126, 150, 172, 178), 0, 0);
      if (hand > 0) {
         p.turn("standard", (upper + fore) + 40 * still * 0.7F + 4, 0, 0);
      } else {
         p.hide("standard");
         for (int k = 0; k < 6; k++) {
            p.hide("flag" + k).hide("tail" + k).hide("burn" + k);
         }
      }
      // no wind now: his cloak hangs
      for (int i = 0; i < 9; i++) {
         p.turn("cape" + i, 3 + 2 * sin(i * 0.8F) - 8 * settle, 0, (i - 4) * 0.8F);
      }
      for (int k = 0; k < 6; k++) {
         p.turn("flag" + k, -24 * still, 0, 0).hide("burn" + k);
      }
      if (order && t > 62 && t < 95) {
         p.size("order", 1, 1, 1);
      } else {
         p.hide("order");
      }
      // there is nobody in it
      float round = settle * (1 - settle) * 4;
      p.move("helm", 0.22F * settle, 1.0F * lifts - 2.35F * settle, 0.4F * lifts + 0.28F * settle + 0.9F * round).turn("helm", -8 * settle, 0, 9 * settle);
      if (t > 182 && t < 214) {
         float glow = ramp(t, 182, 190) * (1 - ramp(t, 197, 214));
         p.size("within", 0.12F + 0.33F * glow, 1 + 15 * glow, 0.12F + 0.33F * glow);
      } else {
         p.hide("within");
      }
      onKnee(p, settle);
   }

   // ---------------------------------------------------------------- things

   @Override
   void pose(FloorProp prop, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int state, float since) {
      float clock = prop.level().getGameTime() % 72000L + partial;
      switch (shape) {
         case "colours" -> cloths(p, clock, state, since);
         case "press" -> press(p, clock, state, since);
         case "ranks" -> ranks(p, clock, state, since);
         case "towers" -> towers(p, clock, state, since);
         case "engine" -> {
            for (int k = 0; k < 6; k++) {
               p.turn("chain" + k, 4 * sin(clock * 0.045F + k), 0, 5 * sin(clock * 0.037F + k * 1.7F));
            }
            p.move("ram", 0, 0.03F * sin(clock * 0.02F), 0).turn("ram", 0, 0.5F * sin(clock * 0.016F), 0);
         }
         case "wagon" -> wagon(p, state, since);
         case "shieldwall" -> shieldwall(p, clock, state, since);
         case "square" -> square(p, clock, state, since);
         case "wave" -> wave(prop, p, state, since);
         case "bonfire" -> flame(p, clock, 1);
         case "beacon" -> flame(p, clock, 0.16F + 0.0135F * state);
         case "hedge" -> hedge(p, state, since);
         case "courier" -> courier(p, clock, state, since);
         case "arrow" -> arrow(p, clock, state, since);
         case "standard_red", "standard_slate" -> standard(p, clock, state, since);
         case "marshal_mounted" -> marshal(p, true, clock, FloorMob.REST, 0, 0, 0, 1, false, false, false);
         case "marshal_foot" -> relieved(p, prop.getYRot(), clock, since, state == 2);
         case "horse" -> horse(p, clock, state, since);
         default -> {
         }
      }
   }

   private static void flame(DeepArt.Pose p, float clock, float high) {
      float a = sin(clock * 0.43F), b = sin(clock * 0.71F + 1);
      p.size("flame", (0.55F + 0.45F * Math.min(1, high)) * (1 + 0.06F * b), high * (1 + 0.1F * a + 0.07F * b), (0.55F + 0.45F * Math.min(1, high)) * (1 - 0.05F * b)).turn("flame", 3 * b, 9 * a, 3 * a);
   }

   /** When the light passes over this line of the field, in ticks of the ending. */
   private static float passes(double z) {
      return (float)(GateA1.DAWN + (z - GateA1.LIGHT_FROM) / GateA1.LIGHT_RUNS);
   }

   private static void cloths(DeepArt.Pose p, float clock, int state, float since) {
      double[][] all = GateA1.banners();
      for (int i = 0; i < all.length; i++) {
         double[] b = all[i];
         if (b == null) {
            continue;
         }
         String bone = "c" + i;
         float wind = state == 1 ? 1 - ramp(since, 0, 16) : 1, sway = sin(clock * 0.06F + i * 1.9F) * wind;
         p.turn(bone, 7 * sway + 3 * sin(clock * 0.15F + i) * wind, 0, 2 * sway);
         if (state != 1) {
            continue;
         }
         float d = since - passes(b[2]);
         if (d > 0) {
            // the cloth lets go of its pole, folds, and lies down
            float fall = Math.min(1, d / 17), lies = ramp(d, 9, 20);
            p.move(bone, 0.5F * sin(i * 2.1F) * fall, (float)-(b[3] - 0.12) * fall * fall, 0.6F * fall).turn(bone, -72 * lies, 34 * sin(i * 1.3F) * lies, 0).size(bone, 1 + 0.12F * lies, 1 - 0.5F * lies, 1);
         }
      }
   }

   private static void press(DeepArt.Pose p, float clock, int state, float since) {
      float shift = state == 0 ? 0.11F * sin(clock * 0.0393F) : 0, lean = state == 0 ? 13 : state == 1 ? 13 - 8 * ramp(since, 0, 20) : 5 * (1 - ramp(since, 0, 14)), sit = state == 2 ? ramp(since, 34, 66) : 0,
         turn = state == 2 ? ramp(since, 16, 36) : 0;
      for (int i = 0; i < 7; i++) {
         float own = state == 0 ? 0.03F * sin(clock * 0.11F + i * 1.7F) : 0;
         p.move("s" + i, 0, -0.95F * sit, shift + own + 0.55F * sit).turn("s" + i, lean + 2 * own - 9 * sit, 180 * turn, 0);
         p.move("r" + i, 0, -0.95F * sit, shift - own - 0.55F * sit).turn("r" + i, -lean + 9 * sit, -180 * turn, 0);
      }
   }

   private static void ranks(DeepArt.Pose p, float clock, int state, float since) {
      for (int g = 0; g < 8; g++) {
         String bone = "rank" + g;
         if (state == 4) {
            // they go down as one lies down after a long day, the farthest first
            float d = ramp(since, g * 5, g * 5 + 42);
            p.size(bone, 1 + 0.05F * d, 1 - 0.88F * d, 1 + 0.05F * d);
            continue;
         }
         float up = state >= 2 ? 0.34F * (state == 2 ? hold(since, g, g + 6, 1e6F, 2e6F) : 1) + 0.09F * Math.max(0, sin(clock * 0.26F + g * 0.9F)) : 0, flinch = state == 1 || state == 3 ? hold(since, 0, 4, 10, 24) : 0;
         p.move(bone, 0, up - 0.12F * flinch, 0).turn(bone, 0, 0.35F * sin(clock * 0.03F + g), 0);
      }
   }

   private static void towers(DeepArt.Pose p, float clock, int state, float since) {
      float wind = state == 1 ? 1 - ramp(since, 0, 20) : 1, out = state == 1 ? ramp(since, 150, 215) : 0;
      for (int side = 0; side < 2; side++) {
         String s = side == 0 ? "R" : "S";
         for (int k = 0; k < 7; k++) {
            p.turn("face" + s + k, -(3 + 4 * sin(clock * 0.05F + k * 0.9F + side)) * wind, 0, 1.4F * sin(clock * 0.04F + k) * wind);
         }
         for (int k = 0; k < 6; k++) {
            p.turn("flag" + s + k, 0, (7 * sin(clock * 0.09F - k * 0.9F + side * 2) + (k == 0 ? 16 : 0)) * wind, k == 0 ? -7 * (1 - wind) : -9 * (1 - wind));
         }
         float a = sin(clock * 0.37F + side), b = sin(clock * 0.61F + side * 2);
         if (out < 0.99F) {
            p.size("fire" + s, 1 - 0.6F * out, (1 + 0.13F * a + 0.09F * b) * (1 - out), 1).turn("fire" + s, 0, 0, 3 * b);
         } else {
            p.hide("fire" + s);
         }
      }
   }

   private static void wagon(DeepArt.Pose p, int state, float since) {
      if (state == 0) {
         return;
      }
      // out of the gate and round, to stand along the bank on the far side
      float away = ramp(since, 0, 30), round = ramp(since, 6, 34);
      int s = state == 1 ? -1 : 1;
      p.move("wagon", 2.7F * s * round, 0, -3.4F * away).turn("wagon", 0, 90 * s * round, 0);
      for (int q = -1; q <= 1; q += 2) {
         for (int e = -1; e <= 1; e += 2) {
            p.turn("wheel" + q + e, 0, 0, 260 * s * away);
         }
      }
   }

   private static void shieldwall(DeepArt.Pose p, float clock, int state, float since) {
      float open = state == 0 ? 0 : state == 1 ? ramp(since, 4, 30) : 1, sit = state == 2 ? ramp(since, 10, 44) : 0;
      for (int i = 0; i < 5; i++) {
         boolean west = i < 3;
         int row = west ? i : 6 - i;
         float x = west ? -5.5F : 5.5F, z = 1.5F - row * 1.7F, home = -4 + 2 * i;
         p.move("m" + i, (x - home) * open, 0.02F * sin(clock * 0.05F + i) - 0.95F * sit, z * open).turn("m" + i, 7 * open * (1 - sit) - 8 * sit, (west ? 90 : -90) * open, 0);
         // the shields come down with one clap, before anybody steps back
         float low = state == 0 ? 0 : state == 1 ? ramp(since, 0, 3) : 1;
         p.move("shield" + i, 0, -0.34F * low, 0.06F * low).turn("shield" + i, -20 * low, 0, 0);
      }
   }

   private static void square(DeepArt.Pose p, float clock, int state, float since) {
      if (state >= 1000) {
         float out = ramp(since, 0, 36);
         p.move("side", 0, -2.9F * out * out, -(state - 1000) / 10.0F - 1.6F * out).turn("side", -8 * out, 0, 0);
         return;
      }
      // out of the mud they come, and close in step by step
      float half = (float)GateA1.half(since, state == 2), up = ramp(since, 0, 26);
      p.move("side", 0.04F * sin(clock * 0.2F), -2.9F * (1 - up) + (since < 145 ? 0.05F * Math.abs(sin(since * 0.26F)) : 0), -half + 0.1F * sin(clock * 0.09F));
   }

   private static void wave(FloorProp prop, DeepArt.Pose p, int state, float since) {
      int field = state >> 12, riders = field == 0 ? 12 : 5;
      double front = GateA1.front(field, since), middle = field == 1 ? 46 : 20;
      for (int i = 0; i < 12; i++) {
         if (i >= riders || (state & 1 << i) != 0) {
            p.hide("w" + i).hide("a" + i + "L").hide("a" + i + "R").hide("b" + i + "L").hide("b" + i + "R");
            continue;
         }
         float base = (i - 5.5F) * 5, across = field == 0 ? base : -(i - 2) * 5, go = (float)front * 0.62F + i * 2.3F, ahead = 0.7F * sin(i * 2.7F), bob = sin(go + 0.6F);
         double at = front + ahead, x = field == 0 ? across : at, z = field == 0 ? at : middle + (i - 2) * 5;
         float high = (float)GateA1.ground(x, z), next = (float)GateA1.ground(field == 0 ? x : x + 2, field == 0 ? z + 2 : z);
         float rises = ramp(since, i * 1.3F, 26 + i * 1.3F);
         p.move("w" + i, across - base, high + 0.16F * Math.abs(bob) - 3.4F * (1 - rises), (float)at).turn("w" + i, 5 * bob - (float)Math.toDegrees(Math.atan2(next - high, 2)), 0, 0);
         if (since < 50) {
            // they stand and stamp until he calls them
            p.turn("a" + i + "R", -24 * Math.max(0, sin(since * 0.3F + i * 1.9F)), 0, 0);
            continue;
         }
         p.turn("a" + i + "L", 46 * sin(go), 0, 0).turn("a" + i + "R", 46 * sin(go + 0.7F), 0, 0).turn("b" + i + "L", 44 * sin(go + 2.9F), 0, 0).turn("b" + i + "R", 44 * sin(go + 3.6F), 0, 0);
      }
   }

   private static void hedge(DeepArt.Pose p, int state, float since) {
      if (state == 0) {
         return;
      }
      float t = Math.min(1, since / 14), up = 4 * t * (1 - t), down = ramp(since, 6, 14);
      p.move("beam", 0.3F * t, 0.7F * up - 0.75F * down, -0.4F * t).turn("beam", 0, 13 * t, 9 * t);
      for (int k = 0; k < 7; k++) {
         float a = k * 2.4F + 0.7F;
         p.move("k" + k, 1.1F * sin(a) * t, (0.8F + 0.5F * sin(k * 1.7F)) * up - 0.78F * down, 1.6F * sin(a + 1.6F) * t).turn("k" + k, 70 * sin(k * 3.1F) * t, 60 * sin(a) * t, 82 * (k % 2 == 0 ? 1 : -1) * down);
      }
   }

   private static void courier(DeepArt.Pose p, float clock, int state, float since) {
      p.turn("bell", 10 * hold(clock % 120, 0, 3, 5, 26) * sin(clock * 0.5F), 0, 0).turn("neck", 1.2F * sin(clock * 0.02F), 0, 0).turn("head", 12, 0, 6);
      if (state == 0) {
         p.size("light", 1, 1 + 0.05F * sin(clock * 0.13F), 1);
         return;
      }
      // the seal cracks, his hand lets go, and the lantern goes out
      float open = ramp(since, 6, 24);
      p.turn("hands", 16 * open, 0, 0).move("hands", 0, -0.1F * open, 0.05F * open).turn("head", 14 * ramp(since, 20, 60), 0, 0);
      if (since < 12) {
         p.move("seal", 0.12F * along(since, 0, 12), 0.1F * along(since, 0, 5), 0).turn("seal", 0, 0, 60 * along(since, 0, 12));
      } else {
         p.hide("seal");
      }
      if (since > 26) {
         p.hide("tube");
      }
      if (since > 40) {
         p.hide("light");
      } else {
         p.size("light", 1, 1 - ramp(since, 20, 40), 1);
      }
   }

   /** What a state means is said in {@code GateA1Soldier.Fletcher}: in flight from 1000, shot at the sky 200, standing in the ground below 0. */
   private static void arrow(DeepArt.Pose p, float clock, int state, float since) {
      if (state >= 1000) {
         float pitch = (state - 1000) / 100 - 90, far = Math.min((state - 1000) % 100, since) * 1.8F, a = pitch * 0.017453F;
         p.move("arrow", 0, -sin(a) * far, sin(a + 1.5708F) * far).turn("arrow", pitch, 0, 0).hide("glow");
      } else if (state >= 0) {
         float far = since * 1.9F;
         p.move("arrow", 0, 0.94F * far, 0.34F * far).turn("arrow", -70, 0, 0).hide("glow");
      } else if (state <= -2000) {
         float pitch = -90 - (state + 2000), over = ramp(since, 0, 10);
         p.turn("arrow", pitch * (1 - over), 0, 24 * over).move("arrow", 0, -0.28F * over, 0).hide("glow");
      } else if (state <= -1000) {
         p.turn("arrow", -90 - (state + 1000) + 2.5F * sin(clock * 2.3F), 2.5F * sin(clock * 2.9F), 0).move("arrow", 0, 0.12F * ramp(since, 4, 20), 0).size("glow", 1.1F + 0.3F * sin(clock * 0.9F), 1.1F + 0.3F * sin(clock * 0.9F), 1);
      } else {
         p.turn("arrow", -90 - state + 9 * hold(since, 0, 1, 1, 9) * sin(since * 2.4F), 0, 0).hide("glow");
      }
   }

   private static void standard(DeepArt.Pose p, float clock, int state, float since) {
      float wind = state == 5 ? 0.25F : 1, fall = state == 9 ? along(since, 0, 22) : state == 5 ? along(since, 152, 182) : 0, hit = state == 2 || state == 3 ? hold(since, 0, 1, 2, 14) : 0;
      fall = fall * fall;
      p.turn("pole", 84 * fall + 5 * hit * sin(since * 1.4F), 0, 7 * hit * sin(since * 1.1F));
      p.turn("cloth", (6 * sin(clock * 0.07F) + 3 * sin(clock * 0.17F)) * wind - 60 * fall, 0, 2 * sin(clock * 0.05F) * wind);
   }

   private static void horse(DeepArt.Pose p, float clock, int state, float since) {
      p.hide("fire");
      float lie = 1, lift = 0;
      switch (state) {
         case 1 -> lie = ramp(since, 2, 42);
         case 2 -> {
            // up again, and the hide burns off it
            lie = 1 - ramp(since, 6, 42);
            if (since > 14) {
               p.hide("hide").mode("fire", 0).size("fire", 1, ramp(since, 14, 40) * (1.05F + 0.14F * sin(clock * 0.7F)), 1);
            }
         }
         case 3 -> lift = hold(since, 176, 188, 196, 214);
         case 4 -> lie = ramp(since, 24, 70);
         default -> {
         }
      }
      boolean dead = state == 3 || state == 4;
      steed(p, dead ? 0 : clock, 0, 0, 0, 0, lie, 1.7F);
      p.turn("neck", -40 * lift + (state == 1 ? 14 * ramp(since, 40, 80) : dead ? 14 * ramp(since, state == 3 ? 0 : 70, 100) * (1 - lift) : 0), 0, 0);
   }
}
