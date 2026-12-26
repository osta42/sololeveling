package com.sololeveling.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.sololeveling.FloorMob;
import com.sololeveling.FloorProp;
import com.sololeveling.GateRoll;
import com.sololeveling.GateS7;
import com.sololeveling.GateS7Cinderane;
import com.sololeveling.GateS7Elites;
import com.sololeveling.GateS7Kin;
import com.sololeveling.GateS7Shapes;
import org.joml.Vector3f;

/** How gate s7 moves, and mostly how it does not: its fire stands still but for one second after each of its Lord's deaths. */
final class GateS7Art extends FloorArt {
   private static final int SLEEP = FloorMob.SLEEP, WAKE = FloorMob.WAKE, REEL = FloorMob.REEL, TURN = 99;

   // ---------------------------------------------------------------- its air

   /** How far the air is now in each of the moods, each from 0 to 1. */
   private static final float[] AIR = new float[5];
   private static final float[] PACE = {0, 0.05F, 0.05F, 0.16F, 0.06F};
   private static float last = -1000;

   private static boolean red() {
      GateRoll.Roll roll = roll();
      return roll != null && roll.red();
   }

   private static void breathe(float time) {
      int base = mood();
      float gone = time - last;
      boolean at = gone <= 0 || gone > 60;
      last = time;
      for (int i = 1; i <= 4; i++) {
         float to = i == base ? 1 : 0, step = at ? 1 : gone * PACE[i == base ? i : Math.clamp(base, 1, 4)];
         AIR[i] = AIR[i] < to ? Math.min(to, AIR[i] + step) : Math.max(to, AIR[i] - step);
      }
   }

   /** The ash in the air after the last second: 1 while one sees no more than ten steps. */
   private static float ash() {
      return mood() == GateS7.ASH ? hold(moodSince(), 0, 10, 136, 200) : 0;
   }

   /** How much the fire is alive now: only for the twenty ticks of a second. */
   private static float alive() {
      int mood = mood();
      return mood >= 1 && mood <= 3 ? hold(moodSince(), 0, 3, GateS7.MOVES - 4, GateS7.MOVES + 1) : 0;
   }

   private static int mix(int a, int b, float t) {
      t = Math.clamp(t, 0.0F, 1.0F);
      int r = (int)((a >> 16 & 255) + ((b >> 16 & 255) - (a >> 16 & 255)) * t), g = (int)((a >> 8 & 255) + ((b >> 8 & 255) - (a >> 8 & 255)) * t), c = (int)((a & 255) + ((b & 255) - (a & 255)) * t);
      return r << 16 | g << 8 | c;
   }

   /** One colour out of five, by the air. */
   private static int air(int way, int second, int third, int end, int after) {
      return mix(mix(mix(mix(way, second, AIR[1]), third, AIR[2]), end, AIR[3]), after, AIR[4]);
   }

   @Override
   void sky(GateSky sky) {
      breathe(sky.time);
      boolean red = red();
      float ash = ash(), clear = AIR[4] * (1 - ash), smoke = 1 - AIR[4];
      int edge = red ? 0xC02818 : 0xD0642C, low = red ? 0x5A1414 : 0x6A3020;
      int grey = 0xA39C98;
      int[] dome = {air(0x3A1C18, 0x44201A, 0x5A2818, 0xE08030, 0xB8B4B0), air(low, mix(low, 0x8A3A1C, 0.5F), 0xA84A1C, 0xFFB050, 0xD0C8C0), air(edge, mix(edge, 0xF07A2C, 0.6F), 0xFF9A3C, 0xFFE090, 0xF2DCC4),
         air(red ? 0x3A1414 : 0x42201F, red ? 0x4A1614 : 0x5A2A20, 0x8A3A20, 0xFFA040, 0xC4D2DC), air(0x1C1318, 0x22141A, 0x34181A, 0xC05020, 0x8AACC8)};
      for (int i = 0; i < 5; i++) {
         dome[i] = mix(dome[i], grey, ash);
      }
      sky.dome(dome[0], dome[1], dome[2], dome[3], dome[4]);
      if (clear > 0.05F) {
         // a morning like any other
         sky.disc(118, 14, 3.4, 0xFFFFF2D8, 20 * clear, (int)(150 * clear) << 24 | 0xFFE4BC);
         sky.bank(3, 9, 3, (int)(120 * clear) << 24 | 0xF6EEE6, 0.02, 5);
      }
      if (smoke > 0.05F) {
         // smoke over the whole sky, lit from beneath; it does not drift
         sky.bank(16, 34, 9, (int)(150 * smoke) << 24 | air(0x3A2224, 0x442624, 0x6A3222, 0xE07A34, grey), 0, 21);
         sky.bank(7, 20, 7, (int)(170 * smoke) << 24 | air(0x5A2E26, 0x6A3426, 0x9A4622, 0xFFA048, grey), 0, 14);
         sky.bank(-3, 7, 5, (int)(200 * smoke) << 24 | air(0x8A3E22, 0xA04A24, 0xD0682A, 0xFFC870, grey), 0, 9);
      }
      sky.bank(-89, -4, 3, 0xF0000000 | mix(air(0x2A1614, 0x321814, 0x421C12, 0xA04A1C, 0x9C9894), grey, ash), 0, 4);
   }

   @Override
   int fog() {
      return mix(air(red() ? 0x6A1C16 : 0x7A3A24, red() ? 0x7A2016 : 0x8E4426, 0xB05A2A, 0xFFB860, 0xD8D0C8), 0xA39C98, ash());
   }

   @Override
   float fogNear() {
      float ash = ash();
      return (110 - 60 * AIR[4]) * (1 - ash) + 1.5F * ash;
   }

   @Override
   float fogFar() {
      float ash = ash();
      return (330 - 190 * AIR[4]) * (1 - ash) + 13 * ash;
   }

   @Override
   void light(float lit, float sky, Vector3f colours) {
      float more = 0.06F * AIR[1] + 0.14F * AIR[2] + 0.5F * AIR[3] + 0.12F * alive();
      colours.set(0.52F + 0.56F * lit + more, 0.42F + 0.44F * lit + more * 0.7F, 0.43F + 0.27F * lit + more * 0.35F);
      if (red()) {
         colours.mul(1.06F, 0.86F, 0.84F);
      }
      colours.lerp(new Vector3f(0.90F + 0.10F * lit, 0.89F + 0.09F * lit, 0.88F + 0.08F * lit), AIR[4]);
   }

   // ---------------------------------------------------------------- the city's fire

   private static float ease(float t) {
      t = Math.clamp(t, 0.0F, 1.0F);
      return t * t * (3 - 2 * t);
   }

   private static void hall(DeepArt.Pose p, float age) {
      int mood = mood();
      float since = moodSince(), alive = alive();
      if (mood == GateS7.ASH) {
         float gone = ramp(since, 0, 14), smoke = ramp(since, 6, 60);
         for (int i = 0; i < GateS7Shapes.FLAMES; i++) {
            shrink(p, "f" + i, 1 - gone);
         }
         shrink(p, "a0", 1 - gone);
         shrink(p, "a1", 1 - gone);
         for (int i = 0; i < GateS7Shapes.SMOKES; i++) {
            shrink(p, "m" + i, 1 - smoke);
         }
         if (since > 24) {
            p.hide("still");
         }
         return;
      }
      // what each second has left behind: longer, and leaning another way
      float move = ease(since / GateS7.MOVES), from = mood == 0 ? 0 : mood - 1 + move;
      for (int i = 0; i < GateS7Shapes.FLAMES; i++) {
         float own = own(i), wild = alive * sin(age * 1.9F + i * 2.1F), tall = 1 + 0.16F * from * (0.6F + 0.8F * own) + 0.4F * alive + 0.16F * wild;
         p.size("f" + i, 1 + 0.05F * from + 0.14F * alive, tall, 1 + 0.05F * from + 0.14F * alive).turn("f" + i, -5 * from * own + 5 * alive * sin(age * 1.3F + i), 23 * from * (own - 0.5F), -7 * from * (own - 0.3F) - 8 * alive + 5 * wild);
      }
      for (int i = 0; i < 2; i++) {
         p.size("a" + i, 1 + 0.10F * from + 0.12F * alive, 1 + 0.12F * from + 0.2F * alive * sin(age * 1.7F + i), 1);
      }
      for (int i = 0; i < GateS7Shapes.SMOKES; i++) {
         p.move("m" + i, 1.6F * from, 2.4F * from, 0).turn("m" + i, 0, 2.5F * from, 0);
      }
      if (mood == GateS7.LAST) {
         p.move("still", 0, -1.5F * ramp(since, 0, 12), 0);
      }
   }

   private static float own(int i) {
      return (float)com.sololeveling.GateS7Ground.hash(i, 17, 5);
   }

   private static void shrink(DeepArt.Pose p, String bone, float k) {
      if (k < 0.02F) {
         p.hide(bone);
      } else {
         p.size(bone, k, k, k);
      }
   }

   @Override
   void pose(FloorProp prop, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int state, float since) {
      float size = prop.size();
      switch (shape) {
         case "hall" -> hall(p, age);
         case "bird" -> bird(p, state, since, age);
         case "spire" -> {
            // it has been falling for three seconds, and rests in between
            float a = state == 0 ? 0 : state == 1 ? ease(since / GateS7.MOVES) : 1, b = state < 2 ? 0 : (float)Math.pow(Math.clamp(since / (GateS7.MOVES - 4), 0.0F, 1.0F), 1.6);
            float x = 8 + 54 * a - 62 * b, y = -16 * a - 45.5F * b, z = 27 * a - 8 * b;
            p.move("top", -2 * a + 10 * b, y, z).turn("top", x, 10 * a - 10 * b, -9 + 4 * a + 89 * b);
            for (int i = 0; i < GateS7Shapes.CHUNKS; i++) {
               float own = own(i + 200), fall = (18 + 26 * own) * a;
               p.move("k" + i, 0, -fall, (6 + 14 * own) * a).turn("k" + i, 50 * a * own, 80 * a * own, 0);
               if (state == 2) {
                  p.move("k" + i, 0, -40 * b, 0);
                  if (since > 14) {
                     p.hide("k" + i);
                  }
               }
            }
         }
         case "blaze" -> {
            if (state == 0) {
               float up = since > 900 ? 1 : ramp(since, 0, 9), wild = since < GateS7.MOVES ? 1 : 0;
               p.size("f", 0.4F + 0.6F * up + 0.08F * wild * sin(age * 1.6F), Math.max(0.03F, up * (1 + 0.22F * wild * sin(age * 2.1F))), 0.4F + 0.6F * up);
            } else {
               shrink(p, "f", (1 + 0.3F * ramp(since, 0, 3)) * (1 - ramp(since, 4, 12)));
            }
         }
         case "sparks" -> {
            if (state == 0) {
               p.move("up", 0, 0.10F * sin(age * 0.07F), 0).size("rim", 1, 1 + 2 * Math.abs(sin(age * 0.05F)), 1).turn("rim", 0, age * 0.6F, 0);
            } else {
               p.size("up", 1.3F, 1.6F, 1.3F).move("up", 0, since * 0.3F, 0).hide("rim");
            }
         }
         case "mark" -> {
            stack.scale(1, 1 / size, 1);
            float in = Math.clamp(since / Math.max(1, state), 0.02F, 1);
            p.size("in", in, 1, in).turn("ticks", 0, age * 2.4F, 0);
            if (state == 1) {
               // a ring that only says: in here you are safe
               p.hide("in").hide("ticks");
            } else if (since > state + 1) {
               p.hide("rim").hide("in").hide("ticks");
            }
         }
         case "lane" -> {
            int ticks = state & 127, turn = state >> 7 & 511, far = state >> 16 & 127;
            float wide = (state >> 23 & 63) / 4.0F;
            stack.mulPose(com.mojang.math.Axis.YP.rotationDegrees(-turn));
            p.size("sides", wide, 1, far);
            for (int i = 0; i < 5; i++) {
               p.move("c" + i, 0, 0, (i + since / 12.0F) / 5 % 1 * far * 0.94F).size("c" + i, wide, 1, 6);
            }
            if (since > ticks + 1) {
               p.hide("sides");
               for (int i = 0; i < 5; i++) {
                  p.hide("c" + i);
               }
            }
         }
         case "strip" -> strip(p, age, state, since);
         case "quill" -> {
            if (state == 0) {
               float in = ramp(since, 0, 4);
               p.move("f", 0, 5 * (1 - in), 0).turn("f", 7 * hold(since, 4, 6, 7, 16) * sin(since * 1.4F), 0, 0);
               p.size("glow", 1 + 0.1F * sin(age * 0.4F), 1, 1 + 0.1F * sin(age * 0.4F));
            } else {
               p.move("f", 0, since * 0.7F, 0).size("f", 1, Math.max(0.02F, 1 - since / 8), 1);
            }
         }
         case "beam" -> {
            float t = Math.clamp(since / Math.max(1, state), 0.0F, 1.0F);
            p.move("b", 0, since < state ? 13 * (1 - t * t * t) : 0, 0).turn("b", 0, 0, since < state ? 34 * (1 - t) : 0);
            if (since < state * 0.4F) {
               p.hide("b");
            }
         }
         case "ashes" -> {
            float in = ramp(since, 0, 14), out = state == 1 ? 1 : 1 - ramp(since, 52, 70);
            p.size("heap", Math.max(0.02F, in * (0.5F + 0.5F * out)), Math.max(0.02F, in * out), Math.max(0.02F, in * (0.5F + 0.5F * out)));
            float beat = state == 1 ? 1 - ramp(since, 0, 10) : in * out * (1 + 0.35F * Math.max(0, sin(age * 0.35F)) + ramp(since, 30, 52));
            shrink(p, "glow", beat);
         }
         case "brand" -> p.turn("orb", 0, age * 7, 0).move("orb", 0, 0.12F * sin(age * 0.2F) - 0.5F * ramp(since, 40, 70), 0).size("orb", 1 + 1.2F * ramp(since, 20, 70), 1 + 1.2F * ramp(since, 20, 70), 1 + 1.2F * ramp(since, 20, 70));
         case "sapling" -> {
            if (state == 1) {
               shrink(p, "spark", 1 - ramp(since, 0, 7));
               p.turn("tree", 0, 0, 7 * hold(since, 4, 9, 12, 40) * sin(since * 0.5F)).size("tree", 1, 1 + 0.12F * ramp(since, 20, 50), 1);
            }
         }
         case "linden" -> {
            float up = state == 0 ? 1 : ease(since / 100);
            p.size("trunk", Math.max(0.03F, up), Math.max(0.03F, up), Math.max(0.03F, up)).turn("crown", 1.4F * sin(age * 0.05F) * up * AIR[4], 0, 1.8F * sin(age * 0.041F) * up * AIR[4]);
         }
         default -> {
         }
      }
   }

   private static void bird(DeepArt.Pose p, int state, float since, float age) {
      if (state == 0) {
         float alive = alive();
         p.turn("wR0", 0, 0, -3 * alive * sin(age)).turn("wL0", 0, 0, 3 * alive * sin(age));
         return;
      }
      // it was never only fire: it lifts its wings, folds them, and comes down
      float lift = hold(since, 0, 11, 14, 24), fold = ramp(since, 14, 28), down = (float)Math.pow(ramp(since, 18, 54), 1.7), k = 1 - 0.72F * down;
      p.turn("wR0", -56 * fold, -58 * fold, -34 * lift + 24 * fold).turn("wL0", -56 * fold, 58 * fold, 34 * lift - 24 * fold).turn("wR1", 0, -12 * fold, -16 * lift).turn("wL1", 0, 12 * fold, 16 * lift);
      p.turn("neck", 26 * fold, 0, 0).turn("body", 40 * hold(since, 16, 26, 44, 54), 0, 0).move("root", 0, -55 * down, 27 * down).size("root", k, k, k);
      if (since > 54) {
         p.hide("body");
      }
   }

   private static void strip(DeepArt.Pose p, float age, int state, float since) {
      int ticks = state & 127, cells = state >> 7 & 63;
      float wide = (state >> 13 & 63) / 20.0F, fire = ramp(since, ticks - 1, ticks + 3) * (1 - ramp(since, ticks + 13, ticks + 24)), near = since / Math.max(1, ticks);
      for (int i = 0; i < GateS7Shapes.CELLS; i++) {
         float off = Math.abs(i - GateS7Shapes.CELLS / 2 + 0.5F);
         String s = "s" + i, f = "f" + i;
         if (off > cells / 2.0F) {
            p.hide(s).hide(f);
            continue;
         }
         if (since > ticks + 1) {
            p.hide(s);
         } else {
            float in = ramp(since, off * 0.35F, off * 0.35F + 5);
            p.size(s, wide, Math.max(0.05F, in * (1 + 0.5F * near)), 1).move(s, 0, 0.05F * sin(age * 0.5F + i), 0);
         }
         if (fire < 0.03F) {
            p.hide(f);
         } else {
            p.size(f, wide, fire * (1 + 0.2F * sin(age * 1.8F + i * 1.7F)), 1);
         }
      }
   }

   // ---------------------------------------------------------------- creatures

   @Override
   void pose(FloorMob mob, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int act, float t, float walk, float step, float dying) {
      float own = age + mob.getId() * 13, stride = sin(step * 0.9F) * walk;
      boolean open = mob.flag(0);
      switch (shape) {
         case "firedog" -> firedog(p, own, act, t, walk, step, open, dying);
         case "flueswift" -> flueswift(p, own, act, t, open, dying);
         case "pailman" -> pailman(p, own, act, t, stride, open, dying);
         case "firehook" -> firehook(p, own, act, t, stride, open, dying);
         case "inglenook" -> inglenook(p, own, act, t, walk, step, open, mob.flag(1), dying);
         case "weathercock" -> weathercock(p, own, act, t, walk, step, open, dying);
         default -> cinderane(p, age, act, t, walk, step, open, mob.form(), dying);
      }
   }

   /** 0 asleep, 1 awake: how far it has got up. */
   private static float up(int act, float t, float ticks) {
      return act == SLEEP ? 0 : act == WAKE ? ramp(t, 2, ticks) : 1;
   }

   /** Fire on something that lives is alive, unless it sleeps. */
   private static void burn(DeepArt.Pose p, String bone, float age, float up, float more) {
      p.size(bone, 1 + 0.05F * up * sin(age * 0.9F) + 0.2F * more, (0.8F + 0.2F * up) * (1 + 0.14F * up * sin(age * 0.7F)) + 0.5F * more, 1 + 0.05F * up * sin(age * 1.1F));
   }

   private static void firedog(DeepArt.Pose p, float age, int act, float t, float walk, float step, boolean open, float dying) {
      float up = up(act, t, 18), low = 1 - up;
      p.move("body", 0, -0.30F * low + 0.05F * walk * sin(step * 1.8F), 0).turn("head", 22 * low - 4 * sin(age * 0.08F), 10 * up * sin(age * 0.05F), 0).turn("jaw", 4 + 4 * up * sin(age * 0.2F), 0, 0).turn("tail", 0, 12 * up * sin(age * 0.3F), 0);
      float fire = 0;
      for (int i = 0; i < 4; i++) {
         float run = 34 * walk * sin(step * 1.8F + (i == 0 || i == 3 ? 0 : 3.14F));
         p.turn("leg" + i, run, 0, (i % 2 * 2 - 1) * 34 * low);
      }
      if (act == GateS7Kin.Firedog.LEAP) {
         float in = hold(t, 0, 11, 13, 16), out = hold(t, 14, 17, 20, 23);
         p.move("body", 0, -0.16F * in + 0.75F * hold(t, 13, 17, 18, 22), -0.22F * in).turn("body", 12 * in - 16 * hold(t, 13, 16, 17, 21) + 20 * hold(t, 18, 21, 22, 30), 0, 0);
         p.turn("jaw", 10 * in + 34 * out, 0, 0);
         for (int i = 0; i < 4; i++) {
            p.turn("leg" + i, (i < 2 ? -1 : 1) * (56 * out - 18 * in), 0, 0);
         }
         fire = in + out;
      }
      if (act == GateS7Kin.Firedog.SNAP) {
         float in = hold(t, 0, 8, 10, 12), out = hold(t, 10, 12, 15, 22);
         p.move("body", 0, 0, -0.16F * in + 0.3F * out).turn("head", -20 * in + 14 * out, 0, 0).turn("jaw", 30 * in - 4 * out, 0, 0);
      }
      if (open) {
         p.turn("body", 24 + 2 * sin(age * 0.5F), 0, 5 * sin(age * 0.3F)).move("body", 0, -0.12F, 0).turn("head", -10, 12 * sin(age * 0.6F), 0);
         fire = -0.5F;
      }
      if (act == REEL) {
         p.turn("body", -14 * hold(t, 0, 3, 8, 14), 0, 0);
      }
      burn(p, "flame", age, up, fire);
      if (dying > 0) {
         p.turn("body", 0, 0, 82 * ramp(dying, 0, 0.35F)).move("body", 0, -0.28F * ramp(dying, 0, 0.4F), 0);
         shrink(p, "flame", 1 - ramp(dying, 0.1F, 0.6F));
      }
   }

   private static void flueswift(DeepArt.Pose p, float age, int act, float t, boolean open, float dying) {
      float up = up(act, t, 16), rest = 1 - up, beat = sin(age * 0.75F) * up, fold = rest;
      p.move("body", 0, 0.05F * sin(age * 0.75F + 2) * up - 0.3F * rest, 0);
      if (act == GateS7Kin.Flueswift.TRAIL) {
         float glide = hold(t, 8, 12, 21, 26);
         beat *= 1 - glide;
         p.turn("body", 0, 0, 20 * glide * sin(t * 0.5F)).turn("tail", 0, 0, -20 * glide);
      }
      if (act == GateS7Kin.Flueswift.PECK) {
         p.turn("body", -26 * hold(t, 0, 10, 12, 15) + 68 * hold(t, 13, 16, 21, 22), 0, 0);
         if (t > 13 && t < 23) {
            fold = 0.75F;
            beat = 0;
         }
      }
      if (open) {
         // stuck by its beak
         p.turn("body", 64 + 6 * sin(age), 0, 0).move("body", 0, 0.14F, 0);
         beat = 0.8F * sin(age * 1.1F);
      }
      p.turn("wingR", 0, 46 * fold, (-30 * beat - 6) * (1 - fold)).turn("wingL", 0, -46 * fold, (30 * beat + 6) * (1 - fold));
      p.turn("tipR", 0, 66 * fold, -24 * sin(age * 0.75F - 0.9F) * up * (1 - fold)).turn("tipL", 0, -66 * fold, 24 * sin(age * 0.75F - 0.9F) * up * (1 - fold));
      p.turn("head", 30 * rest - 4, 8 * up * sin(age * 0.09F), 0).turn("tail", 6 * sin(age * 0.2F) * up, 8 * sin(age * 0.13F) * up, 0);
      if (dying > 0) {
         float s = Math.max(0.02F, 1 - ramp(dying, 0.6F, 1));
         p.turn("body", 0, 260 * dying, 70 * ramp(dying, 0, 0.5F)).size("root", s, s, s);
      }
   }

   private static void pailman(DeepArt.Pose p, float age, int act, float t, float stride, boolean open, float dying) {
      float up = up(act, t, 20), low = 1 - up;
      p.turn("legR", 30 * stride, 0, 0).turn("legL", -30 * stride, 0, 0);
      p.turn("body", 4 + 16 * low + 1.5F * sin(age * 0.07F), 0, 2.5F * stride).turn("head", 26 * low - 3, 9 * up * sin(age * 0.045F), 0);
      p.turn("pailR", 14 * stride + 3 * sin(age * 0.11F) * up, 0, 0).turn("pailL", -14 * stride + 3 * sin(age * 0.11F + 1) * up, 0, 0);
      p.turn("armR", -10 - 12 * stride, 0, 0).turn("armL", -10 + 12 * stride, 0, 0).turn("foreR", -16, 0, 0).turn("foreL", -16, 0, 0);
      if (act == GateS7Kin.Pailman.THROW) {
         float in = hold(t, 0, 12, 15, 18), out = hold(t, 15, 18, 22, 32);
         p.turn("body", -8 * in + 16 * out, 40 * in - 34 * out, 0).turn("armR", 40 * in - 86 * out, 0, -20 * in).turn("foreR", -34 * in + 20 * out, 0, 0).turn("throw", -30 * in + 80 * out, 0, 0).turn("armL", -30 * in, 0, 0);
         if (t > 19) {
            p.turn("throw", 20, 0, 0);
         }
      }
      if (act == GateS7Kin.Pailman.YOKE) {
         float in = hold(t, 0, 14, 16, 18), out = hold(t, 15, 18, 24, 34), round = ramp(t, 15, 26);
         p.turn("body", 0, -46 * in + 720 * ease(round), 0).turn("pailR", 0, 0, -14 * in - 78 * out).turn("pailL", 0, 0, 14 * in + 78 * out).turn("armR", 0, 0, -50 * (in + out)).turn("armL", 0, 0, 50 * (in + out)).move("body", 0, -0.1F * in, 0);
      }
      if (open) {
         p.turn("body", 14 + 4 * sin(age * 0.24F), 0, 12 * sin(age * 0.2F)).turn("head", 14, 20 * sin(age * 0.2F), 10 * sin(age * 0.2F + 1));
      }
      if (act == REEL) {
         p.turn("body", -18 * hold(t, 0, 3, 8, 14), 0, 0);
      }
      if (dying > 0) {
         // the pails were all there was to it: they come down one into the other
         float k = ramp(dying, 0, 0.6F);
         p.move("body", 0, -0.62F * k, 0).turn("legR", 0, 0, -70 * k).turn("legL", 0, 0, 70 * k).turn("body", 0, 0, 26 * k).turn("head", 40 * k, 0, 0).move("head", 0, -0.2F * k, 0);
      }
   }

   private static void firehook(DeepArt.Pose p, float age, int act, float t, float stride, boolean open, float dying) {
      float up = up(act, t, 22), low = 1 - up;
      p.turn("legR", 26 * stride - 30 * low, 0, 0).turn("legL", -26 * stride - 30 * low, 0, 0).turn("shinR", 10 * Math.abs(stride) + 56 * low, 0, 0).turn("shinL", 10 * Math.abs(stride) + 56 * low, 0, 0);
      p.move("root", 0, -0.24F * low, 0).turn("body", 5 + 30 * low + 1.2F * sin(age * 0.06F), 0, 3 * stride).turn("head", 24 * low - 4, 8 * up * sin(age * 0.05F), 0);
      p.turn("armR", 8 - 8 * stride, 0, -5).turn("foreR", -8, 0, 0).turn("armL", 8 * stride, 0, 8 + 2 * sin(age * 0.07F)).turn("foreL", -14, 0, 0).turn("pole", -10, 0, 0);
      if (act == GateS7Kin.Firehook.HOOK) {
         float in = hold(t, 0, 12, 15, 18), out = hold(t, 15, 18, 20, 30);
         p.turn("armR", 34 * in - 58 * out, 0, 0).turn("foreR", -18 * in + 4 * out, 0, 0).turn("pole", -10 * in + 120 * out, 0, 0).turn("body", 6 * in + 12 * out, 30 * in - 26 * out, 0).move("pole", 0, 0, 0.9F * out).turn("armL", -60 * out, 0, 0);
      }
      if (act == GateS7Kin.Firehook.PULL) {
         float reach = hold(t, 2, 14, 20, 26), pull = hold(t, 22, 31, 34, 46);
         p.turn("armR", -132 * reach - 34 * pull, 0, 0).turn("foreR", -14 * reach - 20 * pull, 0, 0).turn("pole", 74 * reach + 92 * pull, 0, 0).turn("body", -12 * reach + 24 * pull, 0, 0).turn("head", -26 * reach + 8 * pull, 0, 0).turn("armL", -110 * reach - 40 * pull, 0, 0);
      }
      if (open) {
         p.turn("body", 26, 0, 4 * sin(age * 0.4F)).turn("armR", -50 + 6 * sin(age * 0.5F), 0, 0).turn("armL", -50 + 6 * sin(age * 0.5F + 2), 0, 0).turn("pole", 96, 0, 0).turn("head", -8, 0, 0);
      }
      if (act == REEL) {
         p.turn("body", -16 * hold(t, 0, 3, 8, 14), 0, 0);
      }
      burn(p, "flame", age, up, act == GateS7Kin.Firehook.PULL ? 0.5F * hold(t, 4, 16, 30, 40) : 0);
      if (dying > 0) {
         float k = ramp(dying, 0, 0.7F);
         p.turn("body", 84 * k, 0, 0).move("body", 0, -0.75F * k, 0).turn("legR", -70 * k, 0, 0).turn("legL", -84 * k, 0, 0);
         shrink(p, "flame", 1 - k);
      }
   }

   private static void inglenook(DeepArt.Pose p, float age, int act, float t, float walk, float step, boolean open, boolean wide, float dying) {
      float up = up(act, t, 26), low = 1 - up, doors = 0, fire = 0;
      p.move("body", 0, -0.34F * low + 0.05F * walk * Math.abs(sin(step * 1.2F)), 0).turn("body", 0, 0, 3.4F * walk * sin(step * 1.2F)).turn("flue", 0, 0, -2.4F * walk * sin(step * 1.2F) + sin(age * 0.05F) * up);
      for (int d = 0; d < 2; d++) {
         p.turn("legR" + d, 24 * walk * sin(step * 1.2F + d * 3.14F), 0, -16 * low).turn("legL" + d, 24 * walk * sin(step * 1.2F + 3.14F + d * 3.14F), 0, 16 * low);
      }
      p.turn("armR", 10 * walk * sin(step * 1.2F) + 26 * low, 0, 0).turn("armL", -10 * walk * sin(step * 1.2F) + 26 * low, 0, 0).turn("poker", 22 + 2 * sin(age * 0.08F), 0, 0).turn("tongs", 20, 0, 0);
      if (act == GateS7Elites.Inglenook.DRAUGHT) {
         doors = hold(t, 3, 12, 84, 92);
         float in = hold(t, 6, 20, 24, 28), blow = hold(t, 24, 28, 50, 56);
         p.turn("body", -9 * in + 7 * blow, 0, 0).size("body", 1 + 0.05F * in, 1 + 0.03F * in, 1 + 0.06F * in);
         p.turn("armR", 26 * (in + blow), 0, -30 * (in + blow)).turn("armL", 26 * (in + blow), 0, 30 * (in + blow));
         fire = 0.8F * in + 1.4F * blow;
         p.size("fire", 1, 1, 1 + 1.6F * blow);
      }
      if (act == GateS7Elites.Inglenook.POKER) {
         float in = hold(t, 0, 11, 13, 15), out = hold(t, 13, 15, 18, 29);
         p.turn("body", 0, 30 * in - 32 * out, 0).turn("armR", -34 * in - 44 * out, 0, -60 * in).turn("foreR", -30 * in, 0, 0).turn("poker", -20 * in + 8 * out, 0, 0);
      }
      if (act == GateS7Elites.Inglenook.MOVING) {
         float in = hold(t, 0, 16, 21, 25), run = hold(t, 24, 26, 42, 46), jolt = hold(t, 43, 45, 47, 56);
         p.turn("body", -10 * in + 11 * run + 14 * jolt, 0, 2.5F * run * sin(t * 1.4F)).move("body", 0, -0.12F * in, -0.2F * in).turn("flue", -8 * run + 20 * jolt, 0, 0);
         p.turn("armR", -46 * run, 0, 0).turn("armL", -46 * run, 0, 0);
         for (int d = 0; d < 2; d++) {
            p.turn("legR" + d, 34 * run * sin(t * 1.4F + d * 3.14F), 0, 0).turn("legL" + d, 34 * run * sin(t * 1.4F + 3.14F + d * 3.14F), 0, 0);
         }
      }
      if (wide || open) {
         doors = Math.max(doors, act == GateS7Elites.Inglenook.MOVING ? ramp(t, 42, 47) : doors);
      }
      if (open) {
         p.turn("body", 5, 0, 1.6F * sin(age * 0.5F)).turn("armR", 16, 0, 0).turn("armL", 16, 0, 0);
         fire = 0.1F + 0.15F * sin(age * 0.8F);
      }
      p.turn("doorR", 0, -118 * doors, 0).turn("doorL", 0, 118 * doors, 0);
      burn(p, "fire", age, up, Math.max(0, fire) * 0.5F);
      if (dying > 0) {
         float k = ramp(dying, 0.1F, 0.8F);
         p.turn("body", 0, 0, 5 * sin(dying * 40) * (1 - k) + 12 * k).move("body", 0, -0.5F * k, 0).turn("flue", 0, 0, 62 * k).move("flue", 0.3F * k, -0.2F * k, 0);
         shrink(p, "fire", 1 - k);
      }
   }

   private static void weathercock(DeepArt.Pose p, float age, int act, float t, float walk, float step, boolean open, float dying) {
      float up = up(act, t, 24), low = 1 - up, hop = Math.abs(sin(step * 0.8F)) * walk;
      p.move("spindle", 0, 0.30F * hop, 0).turn("spindle", 6 * walk * sin(step * 0.8F), 0, 9 * low).turn("body", 4 * sin(age * 0.06F) * up, 0, 0).turn("vane", 0, 7 * up * sin(age * 0.035F), 0);
      p.turn("head", 26 * low - 3, 14 * up * sin(age * 0.07F), 0).turn("jaw", 3, 0, 0).turn("wingR", 0, 0, -6 * hop * 4).turn("wingL", 0, 0, 6 * hop * 4).turn("tail", 3 * sin(age * 0.08F), 0, 0);
      if (act == GateS7Elites.Weathercock.POINTS) {
         // round and round, and then it stands
         float turn = 1 - ramp(t, 0, 14), stand = hold(t, 12, 16, 30, 36);
         p.turn("vane", 0, 900 * turn * turn, 0).turn("body", 10 * stand, 0, 0).turn("head", -14 * stand, 0, 0).turn("jaw", 26 * stand, 0, 0).turn("wingR", 0, 0, -52 * stand).turn("wingL", 0, 0, 52 * stand).turn("tail", -14 * stand, 0, 0);
      }
      if (act == GateS7Elites.Weathercock.WHIRL) {
         float in = hold(t, 0, 14, 17, 21), spin = ramp(t, 16, 40), out = hold(t, 17, 21, 38, 44);
         p.turn("vane", 0, -40 * in + 1080 * spin, 0).turn("spindle", 0, 0, 9 * out * sin(t * 0.8F)).turn("wingR", 0, 0, -70 * out).turn("wingL", 0, 0, 70 * out).turn("body", 16 * out, 0, 0);
         float leap = 0;
         for (int i = 1; i < 3; i++) {
            leap += hold(t, 15 + i * 8, 18 + i * 8, 19 + i * 8, 22 + i * 8);
         }
         p.move("spindle", 0, 0.5F * leap, 0);
      }
      if (act == GateS7Elites.Weathercock.PECK) {
         float in = hold(t, 0, 9, 11, 13) + hold(t, 15, 19, 20, 22), out = hold(t, 11, 13, 14, 17) + hold(t, 20, 22, 24, 34);
         p.turn("body", -18 * in + 34 * out, 0, 0).turn("head", -20 * in + 20 * out, 0, 0).turn("spindle", -5 * in + 14 * out, 0, 0).turn("tail", 20 * out, 0, 0);
      }
      if (open) {
         p.turn("vane", 0, 0, 13 + 6 * sin(age * 0.3F)).turn("body", 26, 0, 0).turn("head", 24, 0, 6 * sin(age * 0.3F)).turn("wingR", 0, 0, -14).turn("wingL", 0, 0, 14);
      }
      if (act == REEL) {
         p.turn("spindle", -14 * hold(t, 0, 3, 8, 14), 0, 0);
      }
      if (dying > 0) {
         float k = ramp(dying, 0, 0.7F);
         p.turn("spindle", 0, 0, 86 * k * k).turn("vane", 0, 420 * k, 0);
      }
   }

   // ---------------------------------------------------------------- Cinderane


   private static void feathers(DeepArt.Pose p, int life, float age) {
      for (int j = 0; j < 3; j++) {
         for (String w : new String[]{"R", "L"}) {
            String bone = "l" + w + j;
            if (life == 1) {
               p.hide(bone);
            } else {
               p.size(bone, 1, 0.92F + 0.08F * sin(age * 0.8F + j * 1.3F) + (life == 3 ? 0.14F : -0.06F), 1);
               p.hide("b" + w + j);
            }
            if (life == 3) {
               p.hide("a" + w + j).hide("c" + w + j);
            }
         }
         if (life == 1 || life == 2 && j != 1) {
            p.hide("g" + j);
         } else {
            p.size("g" + j, 1, 1 + 0.16F * sin(age * 0.9F + j), 1).hide("m" + j);
         }
      }
      if (life == 1) {
         p.hide("back");
      } else {
         p.size("back", 1, (life == 3 ? 1.35F : 0.9F) * (1 + 0.14F * sin(age * 0.7F)), 1).hide("mantle");
      }
      if (life == 3) {
         p.hide("hull");
      }
   }

   private static void cinderane(DeepArt.Pose p, float age, int act, float t, float walk, float step, boolean open, int form, float dying) {
      boolean turn = act == TURN;
      feathers(p, turn && t < GateS7Cinderane.PASSES + 6 ? Math.max(1, form - 1) : Math.max(1, form), age);
      float stride = sin(step * 0.55F) * walk, fold = 1, lift = 0;
      p.turn("legR", 26 * stride, 0, 0).turn("legL", -26 * stride, 0, 0).turn("shinR", 14 * Math.max(0, -stride), 0, 0).turn("shinL", 14 * Math.max(0, stride), 0, 0).turn("footR", -10 * stride, 0, 0).turn("footL", 10 * stride, 0, 0);
      p.move("body", 0, 0.10F * sin(age * 0.07F) - 0.12F * Math.abs(stride), 0).turn("body", 2 + 1.5F * sin(age * 0.07F), 0, 3 * stride);
      p.turn("n0", 3 * sin(age * 0.06F), 4 * sin(age * 0.031F), 0).turn("n1", 3 * sin(age * 0.06F - 0.6F), 4 * sin(age * 0.031F - 0.5F), 0).turn("n2", 3 * sin(age * 0.06F - 1.2F), 4 * sin(age * 0.031F - 1), 0).turn("head", -2, 6 * sin(age * 0.031F - 1.6F), 0);
      p.turn("jaw", 3 + 2 * sin(age * 0.09F), 0, 0).turn("crest", 5 * sin(age * 0.08F), 0, 0);
      float beat = 1 + 0.10F * sin(age * 0.18F);
      p.size("heart", beat, beat, beat);
      for (int i = 0; i < 7; i++) {
         p.turn("q" + i, 3 * sin(age * 0.05F + i * 0.7F), 3 * sin(age * 0.043F + i), 0).turn("p" + i, 5 * sin(age * 0.05F + i * 0.7F - 0.9F), 0, 0);
      }
      switch (act) {
         case SLEEP -> {
            p.hide("body");
            return;
         }
         case WAKE -> {
            if (t < GateS7Cinderane.LANDS - 12) {
               p.hide("body");
               return;
            }
            float down = ramp(t, GateS7Cinderane.LANDS - 12, GateS7Cinderane.LANDS), spread = hold(t, 56, 64, 78, 90);
            p.move("root", 0, 40 * (1 - down) * (1 - down), 0);
            fold = 1 - spread;
            lift = 26 * spread;
            p.turn("legR", -20 * (1 - down), 0, 0).turn("legL", -20 * (1 - down), 0, 0).turn("body", 16 * hold(t, 55, 57, 58, 66) - 14 * spread, 0, 0).turn("n0", -10 * spread, 0, 0).turn("n1", -8 * spread, 0, 0).turn("head", -8 * spread, 0, 0).turn("jaw", 32 * spread, 0, 0);
         }
         case GateS7Cinderane.BEAK -> {
            float in = hold(t, 0, 14, 17, 20), out = hold(t, 17, 20, 23, 36);
            p.turn("body", -9 * in + 30 * out, 0, 0).turn("n0", -20 * in + 30 * out, 0, 0).turn("n1", -14 * in + 28 * out, 0, 0).turn("n2", 26 * in + 12 * out, 0, 0).turn("head", 22 * in - 26 * out, 0, 0).turn("jaw", 24 * in, 0, 0);
            p.move("body", 0, -0.5F * out, 0.7F * out - 0.5F * in).turn("legR", -16 * out, 0, 0).turn("legL", -16 * out, 0, 0);
            fold = 1 - 0.35F * in - 0.2F * out;
            lift = 14 * in;
         }
         case GateS7Cinderane.TALON -> {
            float in = hold(t, 0, 6, 8, 11), air = hold(t, 7, 11, 21, 25), stamp = hold(t, 23, 25, 27, 34);
            p.move("body", 0, -0.7F * in - 0.5F * stamp, 0).turn("body", 12 * in - 24 * air + 10 * stamp, 0, 0).turn("legR", -58 * air, 0, 0).turn("shinR", 16 * air, 0, 0).turn("footR", -34 * air, 0, 0).turn("legL", -10 * air, 0, 0).turn("shinL", 26 * air, 0, 0).turn("n0", 12 * air, 0, 0).turn("head", 10 * air, 0, 0);
            fold = 1 - air;
            lift = air * 26 * sin(t * 0.6F) + 16 * air;
         }
         case GateS7Cinderane.WINGS -> {
            float inR = hold(t, 0, 13, 15, 18), outR = hold(t, 15, 18, 21, 28), inL = hold(t, 19, 30, 31, 34), outL = hold(t, 31, 34, 37, 48);
            p.turn("body", 0, 26 * inR - 34 * outR - 26 * inL + 34 * outL, 0).turn("body", 6 * (outR + outL), 0, 0);
            float bigR = Math.max(inR, outR), bigL = Math.max(inL, outL);
            wing(p, "R", 1, 1 - bigR, 30 * inR - 30 * outR, -40 * inR + 78 * outR);
            wing(p, "L", -1, 1 - bigL, 30 * inL - 30 * outL, -40 * inL + 78 * outL);
            p.turn("head", 0, -20 * (inR + outR) + 20 * (inL + outL), 0);
            fold = -1;
         }
         case GateS7Cinderane.BREATH -> {
            float in = hold(t, 0, 16, 20, 24), now = GateS7Cinderane.points(t), blow = hold(t, 20, 24, 48, 56), snap = hold(t, 56, 60, 62, 68);
            float side = now > -90 ? now : t < 22 ? -52 * ramp(t, 10, 22) : 52 * (1 - ramp(t, 50, 58));
            p.turn("n0", -18 * in + 10 * blow, -side * 0.3F, 0).turn("n1", -14 * in + 14 * blow, -side * 0.35F, 0).turn("n2", 10 * in + 12 * blow, -side * 0.3F, 0).turn("head", 6 * in - 14 * blow - 14 * snap, 0, 0).turn("jaw", 10 * in + 30 * blow + 34 * snap, 0, 0).turn("body", -8 * in + 6 * blow, 0, 0);
            fold = 1 - 0.5F * in - 0.3F * blow - 0.8F * snap;
            lift = 10 * in + 24 * snap;
            p.size("heart", beat + 0.8F * in + 0.4F * blow, beat + 0.8F * in + 0.4F * blow, beat + 0.8F * in);
         }
         case GateS7Cinderane.QUILLS -> {
            float in = hold(t, 0, 8, 10, 14), out = hold(t, 9, 12, 20, 30), call = hold(t, 38, 44, 58, 66);
            fold = 1 - Math.max(Math.max(in, out), call);
            lift = 48 * in - 26 * out + 20 * call;
            p.turn("body", -14 * in + 14 * out - 8 * call, 0, 0).turn("n0", -10 * call, 0, 0).turn("n1", -10 * call, 0, 0).turn("jaw", 30 * call, 0, 0);
         }
         case GateS7Cinderane.DRAG -> {
            float in = hold(t, 0, 16, 26, 31), run = hold(t, 27, 31, 44, 50);
            p.move("body", 0, -1.1F * in - 1.5F * run, -0.8F * in).turn("body", 6 * in + 32 * run, 0, 0).turn("n0", 14 * run - 10 * in, 0, 0).turn("n1", -8 * run, 0, 0).turn("n2", -14 * run, 0, 0).turn("head", -16 * run, 0, 0).turn("jaw", 22 * run, 0, 0);
            p.turn("legR", -20 * in + 44 * run * sin(t * 0.9F) - 24 * run, 0, 0).turn("legL", -20 * in - 44 * run * sin(t * 0.9F) - 24 * run, 0, 0).turn("shinR", 26 * in, 0, 0).turn("shinL", 26 * in, 0, 0);
            fold = 1 - Math.max(in, run);
            lift = 26 * in - 24 * run;
            if (t > 27) {
               p.turn("wR0", 0, 24 * run, 0).turn("wL0", 0, -24 * run, 0);
            }
         }
         case GateS7Cinderane.STOOP -> {
            float rise = hold(t, 0, 4, 20, 24), dive = hold(t, 40, 44, 53, 56), hit = hold(t, 55, 57, 60, 70);
            fold = t < 26 ? 1 - rise : dive > 0 ? 0.6F * dive : 0;
            lift = 40 * rise * sin(t * 0.7F) - 6 * hit;
            p.turn("body", -26 * rise + 74 * dive + 14 * hit, 0, 0).turn("legR", 40 * rise, 0, 0).turn("legL", 40 * rise, 0, 0).turn("n0", 20 * rise, 0, 0);
         }
         case GateS7Cinderane.SECOND -> {
            float cry = hold(t, 0, 10, 36, 46), burst = hold(t, 41, 45, 50, 62);
            fold = 1 - Math.max(cry, burst);
            lift = 34 * cry + 6 * sin(age * 0.8F) * cry - 14 * burst;
            p.turn("body", -16 * cry + 8 * burst, 0, 0).turn("n0", -14 * cry, 0, 0).turn("n1", -14 * cry, 0, 0).turn("n2", -10 * cry, 0, 0).turn("head", -14 * cry, 0, 0).turn("jaw", 38 * cry, 0, 0).turn("crest", 26 * cry, 0, 0);
         }
         case GateS7Cinderane.BRAND -> {
            float in = hold(t, 0, 10, 14, 25);
            p.turn("n0", -10 * in, 0, 0).turn("head", 14 * in, 0, 0).turn("jaw", 28 * in, 0, 0).turn("crest", 34 * in, 0, 0);
            fold = 1 - 0.4F * in;
            lift = 16 * in;
         }
         case GateS7Cinderane.DRAUGHT -> {
            float in = hold(t, 0, 14, 44, 47);
            p.move("body", 0, -1.3F * in, 0).turn("body", 14 * in, 0, 0).turn("n0", 30 * in, 0, 0).turn("n1", 26 * in, 0, 0).turn("n2", 20 * in, 0, 0).turn("head", 20 * in, 0, 0).turn("legR", -26 * in, 0, 0).turn("legL", -26 * in, 0, 0).turn("shinR", 40 * in, 0, 0).turn("shinL", 40 * in, 0, 0);
            p.size("heart", 1 + 1.3F * ramp(t, 4, 46), 1 + 1.3F * ramp(t, 4, 46), 1 + 0.9F * ramp(t, 4, 46));
            fold = 1 - 0.7F * in;
            lift = -14 * in + 2 * sin(t * 1.4F) * in;
         }
         case GateS7Cinderane.SPENT -> {
            // wings out on the ground, breast bare
            float in = ramp(t, 0, 6);
            p.move("body", 0, -0.7F * in + 0.1F * sin(age * 0.3F), 0).turn("body", -6 * in, 0, 3 * sin(age * 0.16F)).turn("n0", 26 * in, 0, 0).turn("n1", 24 * in, 10 * sin(age * 0.12F), 0).turn("n2", 14 * in, 0, 0).turn("head", 10 * in, 0, 8 * sin(age * 0.12F)).turn("jaw", 14 + 6 * sin(age * 0.4F), 0, 0);
            p.turn("legR", -16 * in, 0, 0).turn("legL", -16 * in, 0, 0).turn("shinR", 24 * in, 0, 0).turn("shinL", 24 * in, 0, 0);
            fold = 1 - 0.7F * in;
            lift = -22 * in;
            p.size("heart", beat * 1.35F, beat * 1.35F, beat * 1.35F);
         }
         case TURN -> {
            // he falls together; the second goes by; he gets up out of the ash
            float fall = ramp(t, 0, GateS7Cinderane.FALLS), rise = ease((t - GateS7Cinderane.RISES) / 26), spread = hold(t, 78, 94, 106, 120);
            if (t < GateS7Cinderane.RISES) {
               float s = 1 - ramp(t, 18, 32);
               p.move("root", 0, -2.4F * ramp(t, 14, 32), 0).size("root", Math.max(0.02F, s), Math.max(0.02F, s), Math.max(0.02F, s)).turn("n0", 40 * fall, 0, 0).turn("n1", 36 * fall, 0, 0).turn("n2", 26 * fall, 0, 0).turn("body", 14 * fall, 0, 8 * sin(t * 0.8F) * (1 - fall)).move("body", 0, -2.2F * fall, 0);
               p.turn("legR", -40 * fall, 0, 0).turn("legL", -40 * fall, 0, 0).turn("shinR", 70 * fall, 0, 0).turn("shinL", 70 * fall, 0, 0);
               fold = 0.3F + 0.7F * fall;
               lift = -20 * fall;
               if (s < 0.03F) {
                  p.hide("body");
                  return;
               }
            } else {
               float s = Math.max(0.02F, 0.2F + 0.8F * rise);
               p.move("root", 0, -4.0F * (1 - rise), 0).size("root", s, s, s).turn("n0", 40 * (1 - rise) - 12 * spread, 0, 0).turn("n1", 40 * (1 - rise) - 10 * spread, 0, 0).turn("head", -10 * spread, 0, 0).turn("jaw", 34 * spread, 0, 0).turn("body", -12 * spread, 0, 0);
               fold = 1 - spread;
               lift = 40 * spread;
            }
         }
         default -> {
         }
      }
      if (act == REEL) {
         p.turn("body", -10 * hold(t, 0, 3, 8, 14), 0, 0).turn("n0", -14 * hold(t, 0, 3, 8, 14), 0, 0);
      }
      if (fold >= 0) {
         float breath = 2.2F * sin(age * 0.07F);
         wing(p, "R", 1, fold, 0, lift + breath);
         wing(p, "L", -1, fold, 0, lift + breath);
      }
      if (dying > 0) {
         float k = ramp(dying, 0, 0.45F), s = Math.max(0.02F, 1 - ramp(dying, 0.35F, 0.7F));
         p.turn("n0", 44 * k, 0, 0).turn("n1", 40 * k, 0, 0).turn("n2", 26 * k, 0, 0).move("root", 0, -2.6F * k, 0).size("root", s, s, s);
         shrink(p, "heart", 1 - k);
         if (s < 0.03F) {
            p.hide("body");
         }
      }
   }

   /** One wing: 1 folded at his side, 0 spread; then turned back and lifted as a whole. {@code side} 1 is the right one. */
   private static void wing(DeepArt.Pose p, String w, int side, float fold, float back, float lift) {
      // folded, the wing lies back along his flank with its feathers hanging, so it also rolls about its own length
      p.turn("w" + w + "0", -74 * fold, side * (-72 * fold + back), side * (38 * fold - lift)).size("w" + w + "0", 1 - 0.2F * fold, 1, 1);
      p.turn("w" + w + "1", 0, side * (-9 * fold + back * 0.3F), side * (8 * fold - lift * 0.4F));
      p.turn("w" + w + "2", 0, side * (-12 * fold), -side * lift * 0.3F);
   }
}
