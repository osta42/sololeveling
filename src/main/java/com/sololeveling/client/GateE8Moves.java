package com.sololeveling.client;

import static com.sololeveling.client.FloorArt.hold;
import static com.sololeveling.client.FloorArt.ramp;
import static com.sololeveling.client.FloorArt.sin;

import com.sololeveling.FloorMob;
import com.sololeveling.GateE8Groom;
import com.sololeveling.GateE8Guest;
import com.sololeveling.GateE8Shapes;
import com.sololeveling.GateLord;
import net.minecraft.util.Mth;

/** Every stance of the wedding guests and of the Groom. */
final class GateE8Moves {
   private static final float TURN = 6.2832F;

   private GateE8Moves() {
   }

   private static float mix(float a, float b, float t) {
      return a + (b - a) * t;
   }

   // ---------------------------------------------------------------- what every guest does

   /** Walking on hind feet, breathing, a tail. {@code n} is put before the names of its bones. */
   private static void gait(DeepArt.Pose p, String n, float k, float clock, float walk, float step) {
      float a = sin(step * TURN), b = Mth.cos(step * TURN), breath = sin(clock * 0.09F);
      p.turn(n + "legL", -38 * k * walk * a, 0, 0).turn(n + "legR", 38 * k * walk * a, 0, 0);
      p.move(n + "all", 0, 0.05F * k * walk * Math.abs(b), 0).turn(n + "body", k * (7 * walk + 1.2F * breath), k * 5 * walk * a, 0).turn(n + "head", k * (-5 * walk + 1.5F * breath), k * (1 - walk) * 12 * sin(clock * 0.031F), k * (1 - walk) * 5 * sin(clock * 0.023F));
      p.turn(n + "tail", 6 * sin(clock * 0.08F), 14 * sin(clock * 0.11F) + 10 * walk * a, 0).turn(n + "tail2", 6 * sin(clock * 0.08F - 0.8F), 12 * sin(clock * 0.11F - 0.9F), 0);
   }

   /** In file: heads bowed, still. When they wake the ears come up first. */
   private static float file(DeepArt.Pose p, String n, int act, float t, float clock) {
      float k = act == FloorMob.SLEEP ? 1 : act == FloorMob.WAKE ? 1 - ramp(t, 2, 9) : 0;
      if (k > 0 || act == FloorMob.WAKE) {
         float start = act == FloorMob.WAKE ? hold(t, 8, 11, 14, 22) : 0;
         p.turn(n + "head", 24 * k - 16 * start, 0, 9 * start).turn(n + "body", 7 * k - 8 * start, 0, 1.5F * k * sin(clock * 0.04F)).move(n + "all", 0, 0.16F * hold(t, 9, 11, 11, 14) * (act == FloorMob.WAKE ? 1 : 0), 0);
         p.turn(n + "tail", 16 * k - 20 * start, 0, 0);
      }
      return k;
   }

   private static void falls(DeepArt.Pose p, String n, float dying) {
      float k = ramp(dying, 0, 0.55F), s = 1 - ramp(dying, 0.7F, 1);
      p.turn(n + "all", -84 * k * k, 0, 0).turn(n + "head", -20 * k, 0, 0).turn(n + "armL", -60 * k, 0, 30 * k).turn(n + "armR", -60 * k, 0, -30 * k).turn(n + "legL", -30 * k, 0, 0).size(n + "all", s, s, s);
   }

   private static void reels(DeepArt.Pose p, String n, int act, float t) {
      if (act == FloorMob.REEL) {
         float k = hold(t, 0, 3, 10, 15);
         p.turn(n + "body", -20 * k, 8 * k, 0).turn(n + "head", -18 * k, 0, 10 * k).turn(n + "armL", -30 * k, 0, 30 * k).turn(n + "legL", -16 * k, 0, 0);
      }
   }

   // ================================================================ the Linkboy

   static void linkboy(DeepArt.Pose p, int act, float t, float clock, float walk, float step, float dying) {
      if (dying > 0) {
         falls(p, "", dying);
         p.size("shadow", 1 - dying, 1, 1 - dying).turn("lamp", 40 * dying, 0, 0).mode("lamp", dying > 0.4F ? 1 : 0);
         return;
      }
      float asleep = file(p, "", act, t, clock), idle = act == FloorMob.REST ? ramp(t, 0, 5) : 1 - ramp(t, 0, 4), a = sin(step * TURN);
      gait(p, "", asleep > 0 ? 0.2F : idle, clock, walk, step);
      // the pole is held before him; the lantern hangs, whatever the pole does
      float arm = -8, pole = 0, side = 0;
      p.turn("armL", idle * 22 * walk * a, 0, 6);
      if (act == GateE8Guest.Linkboy.SWING) {
         float back = hold(t, 0, 9, 10, 12), blow = ramp(t, 10, 14), end = 1 - ramp(t, 20, 31), on = Math.max(back, blow) * end;
         p.turn("body", 8 * blow * end, (-46 * back + 62 * blow) * end, 0).turn("head", 0, (30 * back - 30 * blow) * end, 0).turn("legL", -20 * blow * end, 0, 0).turn("legR", 18 * blow * end, 0, 0);
         arm = mix(-8, -66, on);
         side = (-36 * back + 30 * blow) * end;
         pole = 72 * on;
      } else if (act == GateE8Guest.Linkboy.FIRE) {
         float back = hold(t, 0, 11, 13, 16), flick = hold(t, 14, 17, 22, 36);
         p.turn("body", -12 * back + 18 * flick, 0, 0).move("all", 0, 0.12F * hold(t, 13, 15, 15, 18), 0).turn("armL", -50 * back - 20 * flick, 0, 20 * back);
         arm = -8 - 62 * back - 40 * flick;
         pole = -26 * back + 66 * flick;
         p.size("lamp", 1 + 0.25F * back, 1 + 0.25F * back, 1 + 0.25F * back);
      }
      p.turn("armR", arm, side, 0).turn("pole", pole, 0, 0).turn("lamp", -(arm + pole) * 0.9F + 9 * walk * a + 4 * sin(clock * 0.07F), 0, 6 * walk * sin(step * TURN + 1) + 4 * sin(clock * 0.053F));
      reels(p, "", act, t);
   }

   // ================================================================ the Rainkeeper

   static void rainkeeper(DeepArt.Pose p, int act, float t, float clock, float walk, float step, float dying) {
      if (dying > 0) {
         falls(p, "", dying);
         p.hide("shut").size("shadow", 1 - dying, 1, 1 - dying).turn("umb", -70 * dying, 60 * dying, 0);
         return;
      }
      float asleep = file(p, "", act, t, clock), idle = act == FloorMob.REST || act == GateE8Guest.Rainkeeper.SHOVE ? ramp(t, act == FloorMob.REST ? 0 : -9, act == FloorMob.REST ? 6 : -8) : 1 - ramp(t, 0, 5), a = sin(step * TURN);
      gait(p, "", asleep > 0 ? 0.2F : Math.max(idle, 0.3F), clock, walk * 0.8F, step);
      boolean guards = act == FloorMob.REST || act == GateE8Guest.Rainkeeper.SHOVE;
      // over her while she waits, before her when she fights
      float down = guards ? act == FloorMob.REST ? ramp(t, 0, 6) : 1 : act == FloorMob.WAKE ? ramp(t, 12, 22) : 0, arm = mix(4, -46, down), umb = mix(-6, 100, down), side = mix(0, 26, down), spin = 0;
      float held = 0;
      if (act == GateE8Guest.Rainkeeper.SHOVE) {
         float back = hold(t, 0, 9, 11, 13), push = hold(t, 11, 14, 18, 30);
         p.turn("body", -10 * back + 17 * push, 0, 0).move("all", 0, 0, -0.12F * back + 0.2F * push).turn("legL", -24 * push, 0, 0).turn("legR", 16 * push, 0, 0);
         arm += 26 * back - 34 * push;
         umb += -20 * back + 34 * push;
         held = push * 0.3F;
      } else if (act == GateE8Guest.Rainkeeper.SPIN) {
         float up = hold(t, 0, 6, 24, 28);
         arm = mix(-46, -128, up);
         umb = mix(100, 122, up);
         side = 26 * (1 - up);
         spin = t * t * 1.4F;
         p.turn("body", -7 * up, 0, 0).move("all", 0, 0.1F * hold(t, 16, 19, 20, 23), 0).turn("armL", -40 * up, 0, 40 * up);
      } else if (act == GateE8Guest.Rainkeeper.OPEN) {
         // it has folded: she shakes it
         float k = ramp(t, 0, 4), shake = hold(t, 14, 18, 60, 70) * sin(t * 0.7F);
         p.turn("body", 10 * k, 8 * shake, 0).turn("head", 14 * k, -8 * shake, 0);
         arm = -34 - 14 * shake;
         umb = 64 + 24 * shake;
      }
      boolean open = act != GateE8Guest.Rainkeeper.OPEN;
      p.hide(open ? "shut" : "open");
      p.turn("armR", arm + 3 * walk * a, side, 0).turn("umb", umb, 0, 0).turn("open", 0, spin + 0.4F * clock * (asleep > 0 ? 0.2F : 1), 0).move("umb", 0, held, 0);
      p.turn("armL", -26 * down, -10 * down, 0);
      reels(p, "", act, t);
   }

   // ================================================================ the Dowry

   static void dowry(DeepArt.Pose p, int act, float t, float clock, float walk, float step, float dying) {
      if (dying > 0) {
         falls(p, "f", dying);
         falls(p, "b", dying);
         float k = ramp(dying, 0, 0.3F), s = 1 - ramp(dying, 0.75F, 1);
         p.move("beam", 0, -0.24F * k, 0).turn("beam", 0, 0, 9 * k).turn("lid", 0, 0, -74 * k).size("beam", s, s, s).size("shadow", s, 1, s);
         return;
      }
      float idle = act == FloorMob.REST ? ramp(t, 0, 5) : 1 - ramp(t, 0, 5), b = Mth.cos(step * TURN);
      file(p, "f", act, t, clock);
      file(p, "b", act, t - 2, clock + 40);
      gait(p, "f", idle, clock, walk, step);
      gait(p, "b", idle, clock + 9, walk, step + 0.5F);
      for (String n : new String[]{"f", "b"}) {
         p.turn(n + "armL", -122, 0, 8).turn(n + "armR", -14 - 20 * walk * b, 0, -8);
      }
      p.move("beam", 0, 0.05F * walk * Math.abs(b), 0).turn("sling", 5 * sin(clock * 0.06F) + 7 * walk * b, 0, 4 * walk * sin(step * TURN));
      if (act == GateE8Guest.Dowry.CHEST) {
         float back = hold(t, 0, 15, 16, 19), blow = hold(t, 16, 19, 22, 36), brace = Math.max(back, blow);
         p.turn("sling", 52 * back - 64 * blow, 0, 0).move("fall", -0.3F * brace, 0, 0).turn("fbody", -12 * back + 10 * blow, 0, 12 * brace).turn("bbody", 14 * back - 8 * blow, 0, 0).turn("flegL", -26 * brace, 0, 0).turn("blegR", 26 * brace, 0, 0);
      } else if (act == GateE8Guest.Dowry.DOWN) {
         float lands = GateE8Guest.Dowry.LANDS, shut = lands + GateE8Guest.Dowry.OPENS, high = hold(t, 0, 15, 18, lands), low = hold(t, lands - 1, lands, shut + 2, shut + 12), open = hold(t, lands + 1, lands + 5, shut - 5, shut);
         p.move("beam", 0, 0.62F * high - 0.24F * low, 0).turn("lid", 0, 0, -104 * open - 8 * open * sin(t * 0.4F));
         for (String n : new String[]{"f", "b"}) {
            p.move(n + "all", 0, 0.16F * high, 0).turn(n + "body", -12 * high + 26 * low, 0, 0).turn(n + "armL", -40 * high + 30 * low, 0, 0).turn(n + "armR", -110 * high, 0, 0).turn(n + "head", -10 * high + 10 * low, 0, low * 8 * sin(t * 0.25F));
         }
      }
      reels(p, "f", act, t);
      reels(p, "b", act, t);
   }

   // ================================================================ the Groom

   /** The fan's slats, from shut (0) to wide open (1). */
   private static void fan(DeepArt.Pose p, float open) {
      for (int i = 0; i < 9; i++) {
         p.turn("s" + i, 0, 0, (i - 4) * 17.5F * open);
      }
   }

   static void groom(DeepArt.Pose p, int act, float t, float clock, float walk, float step, float dying) {
      float idle = act == FloorMob.REST ? ramp(t, 0, 8) : 1 - ramp(t, 0, 5), slow = sin(clock * 0.05F), a = sin(step * TURN), b = Mth.cos(step * TURN);
      if (dying > 0) {
         // the hat slides off, and what is left is an empty robe. The shadow stands
         float knee = ramp(dying, 0, 0.3F), slips = ramp(dying, 0.2F, 0.5F), empty = ramp(dying, 0.42F, 0.86F);
         p.move("hat", 0.9F * slips, -2.4F * slips * slips, 0.7F * slips).turn("hat", 30 * slips, 0, 74 * slips);
         p.move("all", 0, -0.55F * knee, 0).turn("body", 26 * knee, 0, 0).turn("head", 24 * knee, 0, 0).turn("armL", -20 * knee, 0, 10 * knee).turn("armR", -20 * knee, 0, -10 * knee).turn("fan", 90 * knee, 0, 0);
         p.size("all", 1 + 0.25F * empty, Math.max(0.03F, 1 - empty), 1 + 0.25F * empty);
         fan(p, 1 - knee);
         if (dying > 0.95F) {
            p.hide("all");
         }
         return;
      }
      float open = 1, armX = -34, armY = 0, armZ = -12, foreX = -26, fanX = 50, fanZ = 12, leftX = -14, leftZ = 6, leftFore = -30, down = 0, hat = 0;
      // he walks as if he were carried: only the robe sways, and the train comes after
      p.turn("robe", idle * 5 * walk, 0, idle * 2.5F * walk * a).size("robe", 1 + 0.02F * walk * b, 1, 1 + 0.03F * walk * a);
      p.turn("body", idle * (6 * walk + 1.2F * slow), idle * 4 * walk * a, 0).turn("head", idle * (-5 * walk + 1.5F * slow), idle * (1 - walk) * 9 * sin(clock * 0.021F), 0);
      for (int i = 0; i < GateE8Shapes.TAILS_SEEN; i++) {
         p.turn("t" + i, 2.5F * sin(clock * 0.05F - i * 0.6F) - (i == 0 ? 9 * walk : 0), 7 * sin(clock * 0.043F - i * 0.7F) + 6 * walk * sin(step * TURN - i * 0.7F), 0);
      }
      switch (act) {
         case FloorMob.SLEEP, FloorMob.WAKE -> {
            // only a hat, left lying in the rain
            down = act == FloorMob.SLEEP ? 1 : 1 - ramp(t, 8, 32);
            open = act == FloorMob.SLEEP ? 0 : ramp(t, 38, 42) + 0.1F * hold(t, 40, 42, 42, 46);
            float high = act == FloorMob.WAKE ? hold(t, 32, 39, 44, 50) : 0;
            armX = -34 - 60 * high;
            fanX = 50 + 56 * high;
            for (int i = 0; i < GateE8Shapes.TAILS_SEEN; i++) {
               p.turn("t" + i, (i < 2 ? 6 : -34) * down, 0, 0);
            }
         }
         case GateE8Groom.TURNS -> {
            float one = hold(t, 0, 13, 14, 16), cut = ramp(t, 14, 18), two = ramp(t, 27, 31), end = 1 - ramp(t, 40, 55), on = Math.max(one, cut) * end;
            // from his right, and back from his left
            float way = cut <= 0 ? -one : -1 + 2 * cut - 2 * two;
            p.turn("robe", 0, 14 * way * on, 0).turn("body", 5 * on, 42 * way * on, 0).turn("head", 0, -30 * way * on, 0);
            armX = mix(armX, -84, on);
            armY = 44 * way * on;
            armZ = mix(armZ, 0, on);
            foreX = mix(foreX, 0, on);
            fanX = mix(fanX, 164, on);
            fanZ = mix(fanZ, 20 * way, on);
            leftX = mix(leftX, -30 - 20 * Math.max(0, -way), on);
            leftZ = mix(leftZ, 34, on);
         }
         case GateE8Groom.CLOSED -> {
            float back = hold(t, 0, 10, 14, 17), out = hold(t, 14, 18, 30, 45), on = Math.max(back, out);
            open = 1 - ramp(t, 2, 6) + ramp(t, 38, 45);
            p.move("all", 0, -0.12F * back - 0.3F * out, 0).turn("robe", 16 * out, 0, 0).turn("body", 8 * back + 22 * out, -34 * back + 26 * out, 0).turn("head", -6 * back - 18 * out, 30 * back - 24 * out, 0);
            armX = mix(armX, -52 * back - 84 * out, on);
            armY = -20 * back;
            armZ = mix(armZ, 0, on);
            foreX = mix(foreX, -70 * back - 4 * out, on);
            fanX = mix(fanX, 210 * back + 166 * out, on);
            fanZ = mix(fanZ, 0, on);
            leftX = mix(leftX, -60 * back + 36 * out, on);
            leftZ = mix(leftZ, 26, out);
         }
         case GateE8Groom.GUST -> {
            float breaks = GateE8Groom.BREAKS, high = hold(t, 0, 16, breaks - 3, breaks + 1), low = hold(t, breaks - 2, breaks + 2, breaks + 38, breaks + 54), on = Math.max(high, low);
            p.move("all", 0, 0.1F * high - 0.22F * low, 0).turn("robe", -5 * high + 12 * low, 0, 0).turn("body", -16 * high + 34 * low, 0, 0).turn("head", -10 * high - 14 * low, 0, 0);
            armX = mix(armX, -168 * high - 62 * low, on);
            armY = 14 * on;
            armZ = mix(armZ, 0, on);
            foreX = mix(foreX, -12 * high - 6 * low, on);
            fanX = mix(fanX, 158 * high + 150 * low, on);
            fanZ = mix(fanZ, -14, on);
            leftX = mix(leftX, -166 * high - 64 * low, on);
            leftZ = mix(leftZ, -8, on);
            leftFore = mix(leftFore, -16, on);
         }
         case GateE8Groom.FIRE -> {
            float k = hold(t, 0, 13, 52, 72), calls = hold(t % 8, 0, 2, 3, 7) * k;
            p.turn("body", -6 * k, 0, 0).turn("head", -16 * k, 10 * k, 0);
            leftX = mix(leftX, -158 - 10 * calls, k);
            leftZ = mix(leftZ, 14, k);
            leftFore = mix(leftFore, -14 + 16 * calls, k);
            armX = mix(armX, -20, k);
            fanX = mix(fanX, 36, k);
         }
         case GateE8Groom.WHIRL -> {
            float k = ramp(t, 0, 7);
            p.turn("all", 0, 3.1F * t * t * 0.9F, 0).size("all", 1 - 0.3F * ramp(t, 14, 21), 1 + 0.06F * k, 1 - 0.3F * ramp(t, 14, 21));
            armX = mix(armX, -100, k);
            armZ = mix(armZ, -34, k);
            fanX = mix(fanX, 110, k);
            leftX = mix(leftX, -70, k);
            leftZ = mix(leftZ, 60, k);
            for (int i = 1; i < GateE8Shapes.TAILS_SEEN; i++) {
               p.turn("t" + i, 0, -24 * k, 0);
            }
         }
         case GateE8Groom.THREE -> {
            // the fan before the face, only the hat over it
            float k = ramp(t, 0, 5);
            armX = mix(armX, -62, k);
            armY = 34 * k;
            armZ = mix(armZ, 0, k);
            foreX = mix(foreX, -34, k);
            fanX = mix(fanX, 92, k);
            fanZ = mix(fanZ, -4, k);
            leftX = mix(leftX, -10, k);
            p.turn("head", 7 * k, 0, 0);
         }
         case GateE8Groom.CAUGHT -> {
            float k = ramp(t, 0, 6) * (1 - ramp(t, GateE8Groom.HELD - 14, GateE8Groom.HELD)), jolt = hold(t, 0, 2, 4, 10);
            down = 0.62F * k;
            open = 1 - 0.85F * k;
            hat = k;
            armX = mix(armX, -12, k);
            armZ = mix(armZ, -26, k);
            fanX = mix(fanX, 128, k);
            leftX = mix(leftX, -96, k);
            leftFore = mix(leftFore, -56, k);
            leftZ = mix(leftZ, -10, k);
            p.turn("body", -22 * jolt + (13 + 2 * sin(t * 0.2F)) * k, 0, 7 * k).turn("head", 8 * k, 0, -8 * k);
         }
         case GateLord.TURN -> {
            float k = hold(t, 2, 14, 42, 50), up = hold(t, 18, 28, 40, 48);
            down = 0.4F * hold(t, 0, 10, 16, 26);
            p.turn("all", 0, 360 * ramp(t, 16, 34), 0).turn("body", -12 * up, 0, 0).turn("head", -14 * up, 0, 0);
            open = 1 - hold(t, 0, 8, 20, 27);
            armX = mix(armX, -164, up);
            foreX = mix(foreX, -6, up);
            fanX = mix(fanX, 168, up);
            leftX = mix(leftX, -100, k);
            leftZ = mix(leftZ, 50, k);
            p.size("shadow", 1, 1, 1 + 0.25F * up);
         }
         case FloorMob.REEL -> {
            float k = hold(t, 0, 3, 10, 15);
            p.turn("body", -16 * k, 8 * k, 0).turn("head", -14 * k, 0, 0);
            armZ -= 24 * k;
            leftZ += 34 * k;
            hat = 0.4F * k;
         }
         default -> {
         }
      }
      if (down > 0) {
         p.move("all", 0, -1.45F * down, 0).turn("body", 40 * down * (act == GateE8Groom.CAUGHT ? 0.5F : 1), 0, 0).turn("head", 24 * down * (act == GateE8Groom.CAUGHT ? 0.2F : 1), 0, 0).size("shadow", 1, 1, 1 - 0.45F * down);
         armX = mix(armX, act == GateE8Groom.CAUGHT ? armX : -46, down);
         leftX = mix(leftX, act == GateE8Groom.CAUGHT ? leftX : -46, down);
         p.move("t0", 0, 0.5F * down, 0);
      }
      if (hat > 0) {
         p.turn("hat", 10 * hat, 0, -26 * hat).move("hat", 0.16F * hat, 0.02F * hat, 0);
      }
      fan(p, Math.max(0, open));
      p.turn("armR", armX + idle * 2 * slow, armY, armZ).turn("foreR", foreX, 0, 0).turn("fan", fanX, 0, fanZ).turn("armL", leftX + idle * 5 * walk * a, 0, leftZ).turn("foreL", leftFore, 0, 0);
   }

   // ================================================================ a guest, going home

   static void guest(DeepArt.Pose p, float since, int which, float away) {
      float start = 6 + which % 3 * 3, runs = Math.max(0, since - start), k = ramp(since, start, start + 8), q = runs * 0.62F, far = runs * 0.36F * k, gone = 1 - ramp(since, 72, 88), up = ramp(since, 0, 5), hop = Math.abs(sin(q * 0.5F));
      p.move("all", 0, 0.32F * k * hop + 0.7F * hold(since, 0, 4, 5, 9), far).turn("all", 9 * k * sin(q), 0, 0).size("all", up * gone, up * gone, up * gone);
      p.move("shadow", 0, 0, far).turn("shadow", 0, away, 0).size("shadow", up * gone, 1, up * gone);
      p.turn("leg0", -52 * k * sin(q), 0, 0).turn("leg1", -52 * k * sin(q + 0.5F), 0, 0).turn("leg2", 52 * k * sin(q + 0.3F), 0, 0).turn("leg3", 52 * k * sin(q + 0.8F), 0, 0);
      p.turn("head", -8 * k * sin(q), 0, 0).turn("tail", -34 * k + 8 * sin(q), 8 * sin(since * 0.3F), 0).turn("tail2", -30 * k, 0, 0);
   }
}
