package com.sololeveling.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.sololeveling.AshLordCrake;
import com.sololeveling.AshLordCrake.Lord;
import com.sololeveling.FloorMob;
import com.sololeveling.FloorProp;
import com.sololeveling.GateLord;

/** How {@link AshLordCrake} moves: low, quick and from the shoulders, the spade always the last thing to arrive. */
final class AshLordCrakeArt extends FloorArt {
   @Override
   void pose(FloorMob mob, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int act, float t, float walk, float step, float dying) {
      if (shape.equals("buried")) {
         buried(p, stack, age, act, t, walk, step, dying);
         return;
      }
      float beat = sin(age * 0.07F), swing = sin(step * 6.2832F), sway = swing * 26.0F * walk;
      float torso = 2.0F * beat + 6.0F * walk, turn = -swing * 7.0F * walk, head = -3.0F * beat, look = 0.0F, down = 0.0F, lean = 0.0F;
      float armR = sway * 0.35F, armRz = 0.0F, foreR = 0.0F, spade = 0.0F, spadeZ = 0.0F, armL = -sway * 0.9F, foreL = -8.0F - 10.0F * walk, clod = 0.0F, sink = 0.0F, grip = 0.0F;
      if (act == FloorMob.SLEEP || act == FloorMob.WAKE) {
         // sitting against his spade, the hat over his face
         float up = act == FloorMob.SLEEP ? 0.0F : ramp(t, 14, 44), low = 1.0F - up;
         down = 0.62F * low;
         torso += 20.0F * low;
         head = head * up + 34.0F * low;
         armR -= 30.0F * low;
         foreR += 20.0F * low;
         spade += 10.0F * low;
         armL -= 40.0F * low;
         look = act == FloorMob.WAKE ? 30.0F * hold(t, 20, 27, 31, 38) - 30.0F * hold(t, 31, 38, 41, 48) : 0.0F;
      } else if (act == FloorMob.REEL) {
         float back = hold(t, 0, 4, 9, 16);
         torso -= 30.0F * back;
         head -= 20.0F * back;
         armR -= 30.0F * back;
         armL -= 60.0F * back;
      } else if (act == Lord.SPADE) {
         float one = hold(t, 0, Lord.BLOW1 - 5, Lord.BLOW1 - 3, Lord.BLOW1), oneHit = hold(t, Lord.BLOW1 - 3, Lord.BLOW1, Lord.BLOW1 + 3, Lord.BLOW1 + 7);
         float two = hold(t, Lord.BLOW1 + 4, Lord.BLOW2 - 4, Lord.BLOW2 - 2, Lord.BLOW2), twoHit = hold(t, Lord.BLOW2 - 2, Lord.BLOW2 + 1, Lord.BLOW2 + 4, Lord.BLOW2 + 9);
         float late = hold(t, Lord.BLOW2 + 6, Lord.BLOW2 + 16, Lord.BLOW3 - 3, Lord.BLOW3), lateHit = hold(t, Lord.BLOW3 - 3, Lord.BLOW3, Lord.BLOW3 + 10, Lord.BLOW3 + 22);
         armR += -135.0F * one - 60.0F * oneHit - 70.0F * two - 75.0F * twoHit - 165.0F * late - 58.0F * lateHit;
         spade += -30.0F * one - 70.0F * oneHit - 60.0F * two - 85.0F * twoHit - 20.0F * late - 78.0F * lateHit;
         turn += 24.0F * one - 14.0F * oneHit + 62.0F * two - 62.0F * twoHit;
         torso += -14.0F * one + 20.0F * oneHit - 26.0F * late + 34.0F * lateHit;
         armL += -50.0F * late - 30.0F * lateHit - 20.0F * two;
         head += 10.0F * late - 16.0F * lateHit;
         lean = 0.14F * lateHit;
         grip = hold(t, 2, 8, Lord.BLOW3 + 10, Lord.BLOW3 + 22);
         spadeZ = late * 3.0F * sin(age * 2.4F);
      } else if (act == Lord.EARTH) {
         float dig = hold(t, 1, 6, 10, 15), toss = hold(t, 13, Lord.THROWS + 1, Lord.THROWS + 5, Lord.THROWS + 14);
         torso += 34.0F * dig - 12.0F * toss;
         armR += -40.0F * dig - 105.0F * toss;
         spade += -46.0F * dig - 62.0F * toss;
         armL += -40.0F * dig - 70.0F * toss;
         turn += 20.0F * dig - 26.0F * toss;
         grip = hold(t, 12, 17, Lord.THROWS + 5, Lord.THROWS + 14);
         clod = t > 7 && t < Lord.THROWS ? 1.0F : 0.0F;
      } else if (act == Lord.GRAVE) {
         float point = hold(t, 3, Lord.POINTS, Lord.POINTS + 22, Lord.POINTS + 38);
         armL += -96.0F * point;
         foreL = foreL * (1.0F - point) + 28.0F * point;
         head -= 12.0F * point;
         torso -= 8.0F * point;
         look = 14.0F * point * sin(age * 0.16F);
      } else if (act == Lord.HELPERS) {
         float knock = hold(t, Lord.CALLS - 20, Lord.CALLS - 17, Lord.CALLS - 15, Lord.CALLS - 13) + hold(t, Lord.CALLS - 13, Lord.CALLS - 10, Lord.CALLS - 8, Lord.CALLS - 6) + hold(t, Lord.CALLS - 6, Lord.CALLS - 3, Lord.CALLS - 1, Lord.CALLS + 1);
         float ear = hold(t, 2, 8, Lord.CALLS + 4, Lord.CALLS + 14);
         torso += 18.0F * ear;
         armR -= 26.0F * knock;
         head += 12.0F * ear;
         look = -26.0F * ear;
         armL -= 62.0F * ear;
         foreL -= 50.0F * ear;
      } else if (act == Lord.TOMB) {
         float in = ramp(t, 4, Lord.INSIDE), out = ramp(t, Lord.OUT - 8, Lord.OUT);
         sink = in * (1.0F - out);
         torso += 26.0F * hold(t, 0, 8, Lord.INSIDE, Lord.INSIDE + 4);
         float wind = hold(t, Lord.OUT - 4, Lord.OUT + 2, Lord.OUTBLOW - 2, Lord.OUTBLOW), hit = hold(t, Lord.OUTBLOW - 2, Lord.OUTBLOW + 1, Lord.OUTBLOW + 10, Lord.OUTBLOW + 24);
         armR += -80.0F * wind - 78.0F * hit;
         spade += -50.0F * wind - 84.0F * hit;
         turn += 58.0F * wind - 54.0F * hit;
         grip = hold(t, Lord.OUT - 4, Lord.OUT, Lord.OUTBLOW + 10, Lord.OUTBLOW + 24);
         torso += 12.0F * hit;
      } else if (act == Lord.OWN) {
         sink = ramp(t, 6, Lord.SINKS) * (1.0F - ramp(t, Lord.RISES - 2, Lord.RISES + 3));
         float up = hold(t, Lord.RISES - 2, Lord.RISES + 3, Lord.RISES + 10, Lord.RISES + 26), spent = hold(t, Lord.RISES + 14, Lord.RISES + 24, Lord.RISES + 36, Lord.RISES + 44);
         armR -= 170.0F * up;
         spade -= 20.0F * up;
         grip = up;
         armL -= 120.0F * up;
         torso += -16.0F * up + 26.0F * spent;
         head += 18.0F * spent;
      } else if (act == Lord.OPEN) {
         float open = hold(t, 0, 5, 38, 50);
         torso -= 24.0F * open;
         armR -= 118.0F * open;
         armRz = 40.0F * open;
         grip = open;
         spade -= 40.0F * open;
         armL -= 44.0F * open;
         down = 0.18F * open;
         turn += 16.0F * open;
      } else if (act == Lord.FELL) {
         float in = hold(t, 0, 5, 84, 98);
         down = 1.35F * in;
         torso -= 18.0F * in;
         armL += -150.0F * in + 14.0F * in * sin(age * 0.5F);
         armR += -140.0F * in - 14.0F * in * sin(age * 0.44F);
         spade -= 44.0F * in;
         head -= 24.0F * in;
      } else if (act == GateLord.TURN) {
         float digs = t < 50 ? 0.5F - 0.5F * (float)Math.cos(t * 6.2832F / 8.0F) : 0.0F, end = hold(t, 50, 55, 62, 69);
         torso += 26.0F * hold(t, 0, 5, 46, 52) - 20.0F * digs - 14.0F * end;
         armR += -44.0F * hold(t, 0, 5, 46, 52) - 40.0F * digs - 20.0F * end;
         spade += -40.0F * hold(t, 0, 5, 46, 52) + 30.0F * digs;
         armL += -50.0F * hold(t, 0, 5, 46, 52) - 20.0F * digs - 60.0F * end;
         down = 0.5F * hold(t, 6, 44, 52, 68);
         head += 30.0F * end;
      }
      if (sink > 0.0F) {
         stack.translate(0.0F, -5.6F * sink, 0.0F);
      }
      if (down > 0.0F || lean != 0.0F || dying > 0.0F) {
         stack.translate(0.0F, -Math.max(down, 0.9F * ramp(dying, 0.05F, 0.5F)), lean);
      }
      torso += 46.0F * ramp(dying, 0.1F, 0.7F);
      head += 30.0F * ramp(dying, 0.3F, 0.9F);
      armR -= 30.0F * ramp(dying, 0.1F, 0.6F);
      float bend = Math.min(1.0F, Math.max(down, 0.9F * ramp(dying, 0.05F, 0.5F)));
      for (int d = 0; d < 2; d++) {
         String w = d == 0 ? "L" : "R";
         float s = d == 0 ? sway : -sway;
         p.turn("leg" + w, s - 46.0F * bend, 0, 0).turn("shin" + w, Math.max(0.0F, -s) * 0.8F + 82.0F * bend, 0, 0);
      }
      p.turn("body", 0, turn * 0.35F, 0).turn("torso", torso, turn * 0.65F, 1.6F * swing * walk).turn("head", head - torso * 0.45F, look - turn * 0.5F, 0);
      p.turn("armR", armR, 0, armRz).turn("foreR", foreR, 0, 0).turn("spade", spade - armR * 0.12F, 0, spadeZ).move("spade", 0, -1.7F * grip * (float)Math.cos(Math.toRadians(spade - armR * 0.12F)), -1.7F * grip * (float)Math.sin(Math.toRadians(spade - armR * 0.12F))).turn("armL", armL, 0, 0).turn("foreL", foreL, 0, 0);
      p.turn("sack", 3.0F * sin(step * 12.5664F) * walk + 1.4F * beat, 0, 0).turn("hat", 0, 0, 2.0F * swing * walk);
      if (clod <= 0.0F) {
         p.hide("clod");
      }
      for (int i = 0; i < 13; i++) {
         if (i == 2 || i == 3) {
            continue; // left open in front
         }
         p.turn("k" + i, (4.0F + 12.0F * walk) * sin(age * 0.19F + i * 1.3F), 0, 0);
      }
      boolean dark = act == FloorMob.SLEEP || act == FloorMob.WAKE && t < 18 || dying > 0.55F;
      for (int i = 0; i < 7; i++) {
         if (dark && (i != 3 || dying > 0.8F)) {
            p.hide("f" + i);
         } else {
            float f = 1.0F + 0.22F * sin(age * 0.9F + i * 2.1F);
            p.size("f" + i, 1.0F, f, 1.0F).turn("f" + i, -30.0F * walk, 0, 7.0F * sin(age * 0.6F + i));
         }
      }
   }

   private static void buried(DeepArt.Pose p, PoseStack stack, float age, int act, float t, float walk, float step, float dying) {
      float rise = act == FloorMob.SLEEP ? 1.0F : act == FloorMob.WAKE ? 1.0F - ramp(t, 0, 22) : 0.0F, swing = sin(step * 6.2832F) * 24.0F * walk;
      float up = act >= FloorMob.FIRST ? hold(t, 0, 11, 14, 17) : 0.0F, hit = act >= FloorMob.FIRST ? hold(t, 14, 17, 20, 28) : 0.0F;
      stack.translate(0.0F, -1.9F * Math.max(rise, ramp(dying, 0.3F, 1.0F)), 0.0F);
      p.turn("legL", swing, 0, 0).turn("legR", -swing, 0, 0).turn("body", 8.0F + 16.0F * hit - 10.0F * up + 40.0F * dying, 5.0F * sin(age * 0.11F), 0);
      p.turn("head", 6.0F * sin(age * 0.13F), 0, 14.0F * sin(age * 0.05F));
      float reach = -70.0F - 90.0F * rise - 60.0F * up + 20.0F * hit;
      p.turn("armL", reach + 6.0F * sin(age * 0.2F), 0, 0).turn("armR", reach - 6.0F * sin(age * 0.2F), 0, 0);
   }

   @Override
   void pose(FloorProp prop, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int state, float since) {
      switch (shape) {
         case "grave" -> {
            float open = hold(since, 0, 26, 74, 90);
            stack.scale(Math.max(0.05F, open), 1.0F, Math.max(0.05F, open));
            for (int i = 0; i < 4; i++) {
               p.move("e" + i, 0, 0.12F * open + (since < 30 ? 0.05F * sin(age * 1.9F + i * 1.7F) : 0.0F) - 0.5F * (1.0F - open), 0);
            }
         }
         case "stone" -> {
            float up = hold(since, 0, 9, 78, 90);
            stack.translate(0.0F, -2.0F * (1.0F - up), 0.0F);
            p.turn("slab", 0, 0, 4.0F * (1.0F - up));
         }
         case "candle" -> {
            for (int i = 0; i < 3; i++) {
               if (state == 0) {
                  p.hide("f" + i);
               } else {
                  p.size("f" + i, 1.0F, ramp(since, i * 3, i * 3 + 5) * (1.0F + 0.2F * sin(age * 0.8F + i * 2)), 1.0F);
               }
            }
         }
         default -> {
         }
      }
   }
}
