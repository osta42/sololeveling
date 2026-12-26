package com.sololeveling.client;

import com.sololeveling.GateS2Shapes;

/**
 * How everything in the Stilled Storm moves, in bones and numbers only, so that it can be looked at outside the game.
 * In a stopped second nothing breathes and nothing sways: what stands, stands like a picture.
 */
final class GateS2Poses {
   /** What the wave, the hall, the ship and the bolt are told when the storm goes on for good ({@code GateS2Fight.ENDS}). */
   static final int ENDS = 256;
   private static final float TURN = (float)(Math.PI * 2);

   private GateS2Poses() {
   }

   // ---------------------------------------------------------------- easing

   static float sin(double a) {
      return (float)Math.sin(a);
   }

   static float cos(double a) {
      return (float)Math.cos(a);
   }

   static float line(float t, float a, float b) {
      return Math.clamp((t - a) / (b - a), 0.0F, 1.0F);
   }

   static float ramp(float t, float a, float b) {
      float k = line(t, a, b);
      return k * k * (3 - 2 * k);
   }

   /** Up from a to b, held to c, down to d. */
   static float hold(float t, float a, float b, float c, float d) {
      return ramp(t, a, b) * (1 - ramp(t, c, d));
   }

   /** A blow: slow to gather, sudden to land. */
   static float snap(float t, float a, float b) {
      float k = line(t, a, b);
      return 1 - (1 - k) * (1 - k) * (1 - k);
   }

   static float mix(float a, float b, float k) {
      return a + (b - a) * k;
   }

   /** The storm clock as seen: {@code state} says from which hour to which, and how the step swings past and settles. */
   static float clock(int state, float since, float late) {
      if (state >= ENDS) {
         return 8;
      }
      int from = state >> 4 & 15, to = state & 15;
      float t = since - late, go = ramp(t, 0, 13) * 1.2F - 0.2F * ramp(t, 13, 21), at = mix(from, to, go);
      return to == 7 ? at + line(since, 60, 3260) : at;
   }

   // ---------------------------------------------------------------- the wave

   private static final float[][] LEANS = {{0, 0, 0, 0}, {1, 0, 0, 0}, {2, 0.5F, 0, 0}, {3, 1, 0, 0}, {4, 1.5F, 0, 0}, {5, 2, 0, 1}, {6, 2.5F, 1, 2}, {7.5F, 3, 1.5F, 3}, {11, 4, 2, 4}};
   /** Coming down: tick; foot, belly, crest, lip; the move south and up; what is left of its height. */
   private static final float[][] FALLS = {{50, 13, 6, 4, 4, -2, -2, 1}, {80, 17, 12, 8, 4, -8, -5, 1}, {110, 22, 20, 12, 4, -17, -8, 0.95F}, {140, 26, 26, 16, 4, -26, -8, 0.7F}, {180, 28, 28, 18, 4, -30, -8, 0.25F}};

   private static float lean(float clock, int joint) {
      clock = Math.clamp(clock, 0, 8);
      int i = Math.min(7, (int)clock);
      return mix(LEANS[i][joint], LEANS[i + 1][joint], clock - i);
   }

   static void wave(DeepArt.Pose p, int state, float since) {
      boolean ends = state >= ENDS;
      float last = (state & 32) != 0 ? 6 : 7 + (state & 31) / 20.0F;
      for (int i = 0; i < GateS2Shapes.STAVES * 2; i++) {
         float x = Math.abs((i - GateS2Shapes.STAVES) * 10 + 5);
         if (!ends) {
            float c = clock(state, since, x / 16);
            for (int j = 0; j < 4; j++) {
               p.turn(GateS2Shapes.PARTS[j] + i, lean(c, j), 0, 0);
            }
            continue;
         }
         float t = since - x / 14;
         if (since > 186) {
            p.hide("foot" + i);
            continue;
         }
         float[] now = new float[7];
         float from = 0;
         for (int j = 0; j < 4; j++) {
            now[j] = lean(last, j);
         }
         now[6] = 1;
         for (float[] row : FALLS) {
            float k = line(t, from, row[0]);
            for (int j = 0; j < 7; j++) {
               now[j] = mix(now[j], row[j + 1], k);
            }
            from = row[0];
         }
         for (int j = 0; j < 4; j++) {
            p.turn(GateS2Shapes.PARTS[j] + i, now[j], 0, 0);
         }
         p.move("foot" + i, 0, now[5], now[4]).size("foot" + i, 1, now[6], 1);
         // the spray over the crest is torn off forward
         p.size("spume" + i, 1, 1 + ramp(t, 40, 110) * 1.4F, 1).turn("spume" + i, 30 * ramp(t, 40, 110), 0, 0);
      }
   }

   private static void hall(DeepArt.Pose p, int state, float since) {
      if (state < ENDS) {
         float c = clock(state, since, 0);
         for (int i = 0; i < GateS2Shapes.DROPS; i++) {
            p.move("drop" + i, 0, -0.45F * c, 0);
         }
         for (int i = 0; i < GateS2Shapes.SPOUT; i++) {
            p.turn("spout" + i, 0, 22.5F * c * (1 + 0.15F * i), 0);
         }
         return;
      }
      for (int i = 0; i < GateS2Shapes.DROPS; i++) {
         if (since > 24) {
            p.hide("drop" + i);
         } else {
            p.move("drop" + i, 0, -3.6F - 0.05F * since * since, 0);
         }
      }
      float front = since - 116;
      for (int i = 0; i < GateS2Shapes.SPOUT; i++) {
         float down = line(since, 60, 122);
         p.turn("spout" + i, 0, 180 + since * (3 + i), 0).move("spout" + i, 0, -30 * down * down, 0);
         if (since > 122) {
            p.hide("spout" + i);
         }
      }
      for (int i = 0; i < 5; i++) {
         float gone = line(front, -76 + i * 34, -46 + i * 34);
         p.move("curl" + i, 0, -4 * gone, 0);
         if (gone >= 1) {
            p.hide("curl" + i);
         }
      }
      if (front > 30) {
         p.hide("wreck");
      }
      for (int i = 0; i < GateS2Shapes.FAR; i++) {
         if (front > -44 + i * 40) {
            p.hide("far" + i);
         }
      }
   }

   private static void calm(DeepArt.Pose p, float since) {
      float front = since - 86;
      for (int i = 0; i < GateS2Shapes.CALM; i++) {
         float z = -225 + i * 10;
         if (since < 34 || front < z + 6) {
            p.hide("c" + i);
         } else {
            // low waves run south, one in six seconds
            p.move("c" + i, 0, 0.22F * sin(TURN * (since / 120 - z / 46)), 0).turn("c" + i, -1.3F * cos(TURN * (since / 120 - z / 46)), 0, 0);
         }
      }
   }

   /** The water parts round the floe as round a bow. */
   private static void surge(DeepArt.Pose p, float since) {
      float front = since - 86, up = ramp(since, 12, 30) * (1 - ramp(front, 96, 122)), w = (float)Math.sqrt(Math.max(0, 34 * 34 - (front + 34) * (front + 34)));
      for (int i = 0; i < GateS2Shapes.SURGE; i++) {
         float x = (i - GateS2Shapes.SURGE / 2) * 10 + 5, side = Math.signum(x), at = side * (w + Math.abs(x) * (120 - w) / 120), low = w > 1 ? 0.35F + 0.65F * ramp(Math.abs(at) - w, 4, 26) : 1;
         if (up <= 0.02F) {
            p.hide("s" + i);
            continue;
         }
         p.move("s" + i, at - x, -1.5F * (1 - up) + 0.4F * sin(since * 0.3F + i * 2), since - 26 - 0.05F * Math.abs(at) + 1.5F * sin(since * 0.13F + i * 1.7F));
         p.size("s" + i, 1, up * low * (1 + 0.12F * sin(since * 0.4F + i)), 1).turn("s" + i, 0, side * 24 * Math.min(1, w / 30) * (1 - ramp(Math.abs(at) - w, 10, 40)), 0);
      }
   }

   // ---------------------------------------------------------------- the ships

   private static void constancy(DeepArt.Pose p, int state, float since) {
      p.hide("full0").hide("full1").hide("hat");
      if (state < ENDS) {
         float c = clock(state, since, 4);
         p.turn("ship", -9, 82, 24 - 2 * c).move("ship", 0, -0.5F * c, 0);
         return;
      }
      if (since < 200) {
         // she goes down with the wave
         float k = line(since, 56, 112);
         p.turn("ship", -9 + 24 * k, 82, 8 - 30 * k * k).move("ship", 0, -4 - 34 * k * k, 9 * k);
         if (since > 114) {
            p.hide("ship");
         }
         return;
      }
      if (since > 1500) {
         p.hide("ship");
         return;
      }
      // and comes up bow first, shakes herself level, and goes
      float up = snap(since, 200, 236), level = ramp(since, 226, 262), go = since < 300 ? 0 : since < 400 ? line(since, 300, 400) * line(since, 300, 400) : 1 + (since - 400) * 0.012F;
      float rock = (1 - ramp(since, 240, 330)) * level;
      p.move("ship", 91 * go, -46 + 30.9F * up + 0.3F * sin(since * 0.05F), 6 - 68 * go);
      p.turn("ship", -52 * (1 - level) + 1.4F * sin(since * 0.05F + 1), 82 + 45 * ramp(since, 262, 330), 16 * rock * sin(since * 0.16F) + 2 * sin(since * 0.041F) + 4 * ramp(since, 310, 350));
      p.mode("hat", 0).turn("helm", 0, 0, 40 * sin(since * 0.03F));
      if (since > 300) {
         float full = ramp(since, 300, 330);
         for (int i = 0; i < 2; i++) {
            p.mode("full" + i, 0).hide("sail" + i).size("full" + i, 1, 0.35F + 0.65F * full, 0.2F + 0.8F * full);
         }
      }
      if (since > 400) {
         p.mode("lamp", 1);
      }
   }

   private static void masts(DeepArt.Pose p, int state, float since, int clock) {
      boolean ends = state >= ENDS && state >> 8 == 1 && (state & 255) == 0;
      int falling = ends ? 0 : state >> 8;
      for (int i = 0; i < 7; i++) {
         float a = -(40 + i * 101), tip;
         boolean down = !ends && (state & 1 << i) != 0;
         if (falling == i + 1) {
            float k = line(since, 9, 30);
            tip = 87 * k * k * k + (since > 30 ? -4 * sin((since - 30) * 0.7F) * (1 - ramp(since, 30, 44)) : 0);
         } else {
            tip = down ? 87 : 0.25F * clock;
         }
         p.turn("way" + i, 0, a, 0).turn("tip" + i, tip, 0, 0).turn("mast" + i, 0, -a, 0);
         if (!down || falling == i + 1 && since < 9) {
            p.hide("trunk" + i);
         }
      }
      if (ends) {
         float k = line(since, 0, 40);
         p.move("root", 0, -20 * k * k, 0).turn("root", 4 * k, 0, 6 * k);
      }
   }

   private static void patience(DeepArt.Pose p, int state, float since) {
      if (state >= ENDS) {
         float k = line(since, 0, 40);
         p.move("hulk", 0, -16 * k * k, 0).turn("hulk", 5 * k, 0, 4 * k);
      } else if (state == 1) {
         // she settles: what hangs in her swings, and hangs still again
         float left = 1 - ramp(since, 0, 70);
         p.turn("cloth", 0, 0, 3 + 9 * sin(since * 0.21F) * left).move("hulk", 0, -0.1F * snap(since, 0, 8), 0);
      }
   }

   // ---------------------------------------------------------------- things

   static void thing(String shape, DeepArt.Pose p, float age, int state, float since, int clock) {
      switch (shape) {
         case "hall" -> hall(p, state, since);
         case "wave" -> wave(p, state, since);
         case "calm" -> calm(p, since);
         case "surge" -> surge(p, since);
         case "constancy" -> constancy(p, state, since);
         case "masts" -> masts(p, state, since, clock);
         case "patience" -> patience(p, state, since);
         case "bolt" -> {
            int seen = state >= ENDS ? 22 + (int)(since * 2) : 9 + state;
            for (int i = 0; i < GateS2Shapes.BOLTS; i++) {
               if (i >= seen || state >= ENDS && since > 13) {
                  p.hide("b" + i);
               }
            }
         }
         case "strike" -> {
            float wide = since < 2 ? 0.01F : since < 7 ? 1.3F : Math.max(0.01F, 1.1F - (since - 7) * 0.09F);
            p.size("root", wide, 1, wide);
            if (since < 2 || since > 18 || since > 9 && (int)since % 4 == 0) {
               p.hide("root");
            }
         }
         case "roll" -> {
            float z = -28 + 0.35F * since, edge = (float)Math.sqrt(Math.max(0, 28.5F * 28.5F - z * z));
            for (int i = 0; i < 10; i++) {
               float x = -27 + i * 6, h = Math.clamp((edge - Math.abs(x) + 3) / 5, 0, 1) * ramp(since, 0, 8);
               if ((state & 256) != 0) {
                  h *= Math.max(ramp(Math.abs(z - 20), 4, 9), ramp(Math.abs(x), 3, 7));
               }
               if (i == (state & 15) || i == (state >> 4 & 15) || h < 0.06F) {
                  p.hide("r" + i);
               } else {
                  p.move("r" + i, 0, 0, z + 0.25F * sin(i * 2.1F)).size("r" + i, 1, h, 1).turn("r" + i, 3 * sin(since * 0.3F + i), 0, 0);
               }
            }
         }
         case "spar" -> {
            float n = Math.max(0, since - 20);
            p.move("spar", -28 + n, -1.2F * (1 - ramp(since, 6, 18)) - 1.4F * ramp(n, 52, 56) + 0.08F * Math.abs(sin(n * 0.9F)), 0).turn("spar", 0, 0, -n / 0.42F * 57.3F);
         }
         case "ball" -> {
            float n = Math.max(0, since - 16);
            for (int i = 0; i < 3; i++) {
               float r = i == 0 ? 0.42F : 0.26F, far = n * 0.9F * (1 - i * 0.03F);
               p.move("ball" + i, i * 0.15F * sin(n * 0.5F + i), 0, far).turn("ball" + i, far / r * 57.3F, 0, 0);
            }
         }
         case "breaker" -> {
            if (state == 1) {
               float k = line(since, 0, 52);
               p.size("breaker", 1 + 0.08F * k, 1 - 0.97F * k, 1 + 0.7F * k).move("breaker", 0, -0.3F * k, 1.2F * k);
               if (k >= 1) {
                  p.hide("breaker");
               }
            }
         }
         case "lamp" -> {
            if (state == 1) {
               p.turn("root", 0, 0, 13 * ramp(since, 0, 9)).size("light", 0.7F, 0.6F + 0.15F * sin(age * 0.7F), 0.7F);
            }
         }
         case "boat" -> boat(p, state, since);
         case "star" -> {
            float k = 0.25F + 0.75F * snap(since, 0, 4);
            p.size("root", k, 1, k);
         }
         case "rope" -> {
            float up = ramp(since, 2, 16), far = Math.clamp((since - 20) / 3, 0, 8);
            p.size("root", state / 10.0F, 1, 1).move("root", 0, -0.62F * (1 - up), far);
            for (int i = 0; i < 10; i++) {
               float u = (i - 4.5F) / 4.5F;
               p.move("rope" + i, 0, -0.16F * (1 - u * u), since > 20 && far < 8 ? -0.35F * (1 - u * u) : 0);
            }
         }
         case "spill" -> {
            for (int i = 0; i < 9; i++) {
               float t = since - Math.abs(i - 4) * 1.5F, k = line(t, 0, 24);
               p.move("p" + i, 0, -0.8F * ramp(t, 22, 44), -4 + 14 * (1 - (1 - k) * (1 - k))).size("p" + i, 1, Math.max(0.05F, ramp(t, 0, 5) * (1 - 0.95F * ramp(t, 14, 42))), 1);
            }
         }
         case "coat" -> {
            float down = line(since, 0, 7), k = 0.2F + 0.8F * snap(since, 3, 18), dry = 1 - ramp(since, 320, 356);
            p.size("water", k * dry + 0.01F, 1, k * dry + 0.01F).size("root", 0.5F + 0.5F * snap(since, 0, 9), 1 + 2.5F * (1 - snap(since, 0, 9)), 0.5F + 0.5F * snap(since, 0, 9));
            p.move("root", 0, 1.6F * (1 - down * down) - 0.5F * ramp(since, 330, 356), 0).move("hat", 0.3F * sin(since * 0.03F), 0.06F * sin(since * 0.08F), 0.2F * cos(since * 0.024F)).turn("hat", 4 * sin(since * 0.08F), since * 0.5F, 3 * sin(since * 0.06F));
         }
         case "depth" -> p.size("root", 0.15F + 0.85F * ramp(since, 0, 30), 1, 0.15F + 0.85F * ramp(since, 0, 30)).turn("dark", 0, since * 2, 0);
         case "lead" -> {
            float k = line(since, 0, 10);
            p.move("lead", 0, 15 * (1 - k * k), 0).turn("lead", since > 10 ? 9 : 0, 0, since > 10 ? 6 : 0);
         }
         case "float" -> {
            float k = line(since, 0, 20);
            p.move("float", 0, 1.6F * (1 - k) + 13 * k * (1 - k), state / 10.0F * k).turn("float", since * 21, 0, since * 9);
            if (since > 20) {
               p.hide("float");
            }
         }
         case "anchor" -> anchor(p, state, since);
         case "wheel" -> wheel(p, state, since);
         case "ysveld" -> ysveld(p, 1, 0, 0, 0, 0, 1, 0, false, false, false);
         default -> {
         }
      }
   }

   private static void boat(DeepArt.Pose p, int state, float since) {
      if (state == 0) {
         p.hide("pool").turn("boat", -22, 0, 3);
         return;
      }
      if (state == 2) {
         // after the ship, very small
         p.hide("wave").hide("pool").move("root", 0, 0.05F * sin(since * 0.09F), since * (0.04F + 0.0006F * Math.min(since, 200)));
         p.turn("boat", 4 * sin(since * 0.09F), 6 * sin(since * 0.021F), 5 * sin(since * 0.07F)).move("boat", 0, -0.55F, 0);
         return;
      }
      float over = ramp(since, 6, 30), down = ramp(since, 22, 46), flat = ramp(since, 30, 60);
      p.move("boat", 0, 0.06F * over * (1 - down) - 0.46F * down + 0.012F * sin(since * 0.09F) * flat, 0.55F * over).turn("boat", -22 + 22 * over + 34 * hold(since, 18, 28, 36, 50) + 2 * sin(since * 0.09F) * flat, 360 * ramp(since, 46, 96), 3 * (1 - over));
      p.size("wave", 1 + 0.3F * flat, 1 - 0.96F * flat, 1 + 0.6F * flat).size("pool", 0.1F + 0.9F * flat, 1, 0.1F + 0.9F * flat);
      if (since < 26) {
         p.hide("pool");
      }
   }

   private static void anchor(DeepArt.Pose p, int state, float since) {
      if (state == 4) {
         // up out of his hand, and down again
         float k = line(since, 15, 27);
         p.move("anchor", 0, since < 27 ? 42 * (1 - k * k) : -0.7F + 3 * ramp(since, 84, 91), 0).turn("anchor", since < 27 ? 0 : 7 + 2 * sin(since * 0.8F) * ramp(since, 44, 48), 0, since < 27 ? 0 : 5);
         if (since < 14) {
            p.hide("anchor");
         }
         if (since < 27) {
            p.hide("cracks");
         } else {
            p.hide("run");
         }
         return;
      }
      p.hide("run");
      if (state == 2) {
         float k = line(since, 0, 38);
         p.move("anchor", 0, -9.5F * k * k, 0).turn("anchor", 0, 0, 6 * k);
      }
   }

   private static void wheel(DeepArt.Pose p, int state, float since) {
      if (state == 3) {
         float far = since < 6 ? 0 : (since - 6) * (since - 6) / 2 * Math.min(1, 24 / Math.max(1, since - 6)) * 0.042F * 0.9F + Math.max(0, since - 30) * 0.45F;
         p.move("way", 0, 4.5F * (1 - snap(since, 0, 5)), far).turn("way", 0, -90, 0).turn("wheel", 0, 0, -far / 3.7F * 57.3F);
         return;
      }
      double t = Math.clamp(since / 60.0, 0, 1);
      double[] at = com.sololeveling.GateS2Path.bow(t, state == 1 ? 1 : -1), next = com.sololeveling.GateS2Path.bow(t + 0.01, state == 1 ? 1 : -1), was = com.sololeveling.GateS2Path.bow(t - 0.01, state == 1 ? 1 : -1);
      float head = (float)Math.toDegrees(Math.atan2(next[1] - was[1], next[0] - was[0]));
      p.move("way", (float)at[1], 0, (float)at[0]).turn("way", 0, head - 90, 10 * sin(t * Math.PI)).turn("wheel", 0, 0, -since * 9);
   }

   // ---------------------------------------------------------------- the crew: common to all

   static final int SLEEP = 1, WAKE = 2, REEL = 3, FIRST = 10;

   private static void legs(DeepArt.Pose p, float walk, float step, float wide) {
      float a = step * TURN, s = sin(a) * wide * walk;
      p.turn("legL", s, 0, 0).turn("legR", -s, 0, 0).turn("shinL", Math.max(0, cos(a)) * wide * 1.1F * walk, 0, 0).turn("shinR", Math.max(0, -cos(a)) * wide * 1.1F * walk, 0, 0);
      p.move("body", 0, 0.06F * Math.abs(sin(a)) * walk, 0);
   }

   static void creature(String shape, DeepArt.Pose p, int act, float t, float age, float walk, float step, float dying, boolean f0, boolean f1, boolean f2) {
      switch (shape) {
         case "stillhand" -> stillhand(p, act, t, walk, step, dying);
         case "spindrift" -> spindrift(p, act, t, age, walk, dying);
         case "leadsman" -> leadsman(p, act, t, age, walk, step, dying);
         case "bulkhead" -> bulkhead(p, act, t, walk, step, dying);
         case "prow" -> prow(p, act, t, walk, step, dying, f1, f2);
         case "trawl" -> trawl(p, act, t, age, walk, step, dying, f0);
         default -> {
         }
      }
   }

   private static void reel(DeepArt.Pose p, float t) {
      p.turn("body", -16 * hold(t, 0, 4, 18, 40), 9 * sin(t * 0.5F) * (1 - ramp(t, 10, 36)), 7 * sin(t * 0.38F) * (1 - ramp(t, 14, 40)));
   }

   private static void stillhand(DeepArt.Pose p, int act, float t, float walk, float step, float dying) {
      legs(p, walk, step, 34);
      // asleep it hauls on a rope that is not there
      float asleep = act == SLEEP ? 1 : act == WAKE ? 1 - snap(t, 5, 13) : 0, up = 1 - asleep;
      p.turn("body", -20 * asleep + 9 * up, 10 * asleep, 4 * up).turn("legL", -26 * asleep, 0, 0).turn("legR", 24 * asleep, 0, 0).turn("shinL", 10 * asleep, 0, 0).turn("shinR", 12 * asleep, 0, 0);
      p.turn("armL", -82 * asleep - 14 * up + 20 * sin(step * TURN) * walk, 0, 6 * up).turn("foreL", -14 * asleep - 26 * up, 0, 0).turn("armR", -66 * asleep - 30 * up, 0, -6 * up).turn("foreR", -12 * asleep - 24 * up, 0, 0);
      p.turn("head", 16 * asleep - 5 * up, act == WAKE ? 26 * hold(t, 4, 7, 11, 16) : 0, 0);
      switch (act) {
         case REEL -> {
            reel(p, t);
            p.turn("armL", -60, 0, 40).turn("armR", 30, 0, -30);
         }
         case FIRST -> {
            float w = ramp(t, 0, 10), s = snap(t, 12, 15), back = ramp(t, 18, 26), out = w * (1 - s);
            p.turn("body", -10 * out + 24 * s * (1 - back), -38 * out + 40 * s * (1 - back), 0).turn("armR", -126 * out - 46 * s * (1 - back), 0, -22 * out).turn("foreR", -36 * out + 20 * s * (1 - back), 0, 0);
            p.turn("hook", 62 * s * (1 - back), 0, 0);
            p.turn("armL", -46 * out + 30 * s * (1 - back), 0, 18 * out).turn("legL", -26 * s * (1 - back), 0, 0).turn("legR", 20 * s * (1 - back), 0, 0).turn("head", 0, 30 * out - 24 * s * (1 - back), 0);
         }
         case FIRST + 1 -> {
            float w = ramp(t, 0, 4) * (1 - ramp(t, 11, 14)), s = snap(t, 15, 18) * (1 - ramp(t, 22, 31));
            p.turn("armR", -140 * w - 58 * s, 0, -14 * w).turn("hook", 0, 32 * Math.min(t, 14), 0).move("hook", 0, 0.1F * s, 5.4F * s).turn("body", 22 * s, -26 * ramp(t, 8, 14) * (1 - snap(t, 15, 18)) + 18 * s, 0);
            p.turn("armL", -70 * s, 0, 24 * w).turn("legL", -30 * s, 0, 0).turn("legR", 26 * s, 0, 0);
         }
         case FIRST + 2 -> {
            float k = hold(t, 0, 7, 18, 23), go = ramp(t, 19, 23) * (1 - ramp(t, 44, 50));
            p.move("body", 0, -0.42F * k, 0).move("legL", 0, -0.42F * k, 0).move("legR", 0, -0.42F * k, 0).turn("legL", -84 * k, 0, 0).turn("shinL", 88 * k, 0, 0).turn("legR", 6 * k, 0, 0).turn("shinR", 80 * k, 0, 0);
            p.turn("body", 14 * k + 20 * go, 0, 0).turn("armL", -34 * k + 6 * go, 0, 44 * Math.max(k, go)).turn("armR", -34 * k + 6 * go, 0, -44 * Math.max(k, go));
         }
         case FIRST + 3 -> {
            float pull = 0.5F + 0.5F * sin(t * 0.45F);
            p.turn("body", 24 + 10 * pull, 0, 0).turn("armL", 40 - 30 * pull, 0, 8).turn("armR", 50 - 30 * pull, 0, -8).turn("foreL", -30 * pull, 0, 0).turn("foreR", -30 * pull, 0, 0);
         }
         case FIRST + 4 -> {
            float k = hold(t, 4, 9, 30, 36);
            p.turn("armL", -118 * k, 0, 30 * k).turn("foreL", -78 * k, 0, 0).turn("body", -13 * k, 0, -4 * k).turn("head", -6 * k, 0, 0);
         }
         default -> {
         }
      }
      if (dying > 0) {
         // it finishes the step it was taking
         float s = ramp(dying, 0, 0.35F), f = line(dying, 0.35F, 0.7F), flat = ramp(dying, 0.62F, 0.92F);
         p.turn("legL", -30 * s, 0, 0).turn("legR", 24 * s, 0, 0).turn("root", 84 * f * f, 0, 0).size("root", 1 + 0.25F * flat, 1, 1 - 0.82F * flat).turn("armL", -50 * f, 0, 40 * f).turn("armR", -40 * f, 0, -40 * f);
         if (flat > 0.3F) {
            p.hide("hook");
         }
      }
   }

   private static void spindrift(DeepArt.Pose p, int act, float t, float age, float walk, float dying) {
      boolean heap = act == FIRST + 2 || act == REEL || dying > 0;
      if (!heap) {
         p.hide("heap");
      }
      // three quick beats, then it hangs on spread wings
      float beat = age % 46, flap = act == SLEEP ? 0 : beat < 18 ? sin(beat / 6 * TURN) : 0;
      float wing = act == SLEEP ? 26 : 8, tip = act == SLEEP ? -34 : -6, pitch = 0, roll = act == SLEEP ? 14 : 5 * sin(age * 0.05F);
      wing += 30 * flap;
      tip += 26 * (beat < 18 && act != SLEEP ? sin((beat - 1.6F) / 6 * TURN) : 0);
      float back = 0;
      if (act == FIRST) {
         float shut = ramp(t, 2, 12), dive = snap(t, 16, 19) * (1 - ramp(t, 30, 36));
         wing = mix(wing, 40, shut) * (1 - 0.6F * dive);
         tip = mix(tip, 20, shut);
         back = 62 * shut * (1 - ramp(t, 30, 36));
         pitch = -26 * shut * (1 - dive) + 34 * dive;
         roll = 0;
      } else if (act == FIRST + 1) {
         float flat = ramp(t, 0, 6);
         wing = mix(wing, 0, flat) + 5 * sin(t * 2.6F) * flat;
         tip = mix(tip, 0, flat) - 7 * sin(t * 2.6F) * flat;
         pitch = -20 * flat;
         roll = 0;
      } else if (act == WAKE) {
         wing = 60 * hold(t, 0, 4, 7, 12);
      }
      if (heap) {
         float in = act == FIRST + 2 ? hold(t, 0, 4, 28, 40) : act == REEL ? hold(t, 0, 4, 60, 80) : 1;
         p.size("heap", Math.max(0.05F, in), Math.max(0.05F, in), Math.max(0.05F, in)).size("body", 1 - 0.9F * in, 1 - 0.94F * in, 1 - 0.9F * in).move("body", 0, -0.35F * in, 0);
         if (in > 0.92F) {
            p.hide("body");
         }
      }
      p.turn("body", pitch, 0, roll).turn("wingL", 0, back, wing).turn("wingR", 0, -back, -wing).turn("tipL", 0, back * 0.4F, tip).turn("tipR", 0, -back * 0.4F, -tip).turn("head", -pitch * 0.7F, 0, 0);
      if (dying > 0) {
         float k = 1 - ramp(dying, 0.3F, 1);
         p.size("heap", 1 + 0.9F * dying, Math.max(0.04F, k), 1 + 0.9F * dying);
      }
   }

   private static void leadsman(DeepArt.Pose p, int act, float t, float age, float walk, float step, float dying) {
      legs(p, walk, step, 26);
      if (dying <= 0) {
         p.hide("full");
      }
      float asleep = act == SLEEP ? 1 : act == WAKE ? 1 - ramp(t, 3, 14) : 0;
      p.turn("body", 5 + 9 * asleep, 0, 0).turn("head", 20 * asleep, act == WAKE ? 34 * hold(t, 8, 11, 14, 19) : 0, 0).turn("armL", -24, 0, 8).turn("foreL", -30, 0, 0).turn("armR", -34 + 22 * asleep, 0, -10).turn("foreR", -40 + 30 * asleep, 0, 0);
      // the line hangs straight whatever the arm does
      float hang = 74 - 52 * asleep - 5;
      switch (act) {
         case REEL -> {
            reel(p, t);
            p.turn("line", hang + 30 * sin(t * 0.4F), 0, 0);
         }
         case FIRST, FIRST + 1 -> {
            // round, slower and slower, and up out of sight
            float w = ramp(t, 0, 5), off = ramp(t, 9, 13), k = 1 - ramp(t, 20, 32), spin = 62 * t - 1.6F * t * t;
            p.turn("armR", -106 * w * k, 0, -16 * w * k).turn("foreR", 26 * w * k, 0, 0).turn("body", -9 * off * k, -14 * w * k, 0).turn("head", -34 * off * k, 0, 0).turn("armL", -40 * off * k, 0, 24 * w * k);
            p.turn("line", mix(hang, 60, w), spin * w, 0).size("line", 1, 1 + 0.7F * w, 1);
            if (t > 11 && t < 30) {
               p.hide("line");
            }
         }
         case FIRST + 2 -> {
            float w = ramp(t, 0, 9), s = line(t, 14, 24), k = 1 - ramp(t, 23, 30);
            p.turn("armR", -50 * w * k, 0, -44 * w * k).turn("foreR", 30 * w * k, 0, 0).turn("body", 12 * w * k, -50 * w * (1 - s) * k, 0).turn("line", mix(hang, 0, w * k), 0, -84 * w * k).size("line", 1, 1 + 1.5F * w * k, 1);
            p.turn("root", 0, 360 * ramp(s, 0, 1), 0);
         }
         default -> p.turn("line", hang + 11 * sin(step * TURN) * walk + 5 * sin(age * 0.06F) * (1 - asleep), 0, 0);
      }
      if (dying > 0) {
         float k = ramp(dying, 0, 0.45F), fall = ramp(dying, 0.62F, 1);
         p.move("body", 0, -0.72F * k, 0).move("legL", 0, -0.72F * k, 0).move("legR", 0, -0.72F * k, 0).turn("legL", -14 * k, 0, 0).turn("shinL", 96 * k, 0, 0).turn("legR", -14 * k, 0, 0).turn("shinR", 96 * k, 0, 0);
         p.turn("body", 10 * k + 34 * fall, 0, 0).turn("head", 22 * k, 0, 8 * k).turn("armL", 40 * k, 0, 0).turn("armR", 40 * k, 0, 0).size("full", 1, Math.max(0.05F, ramp(dying, 0.2F, 0.6F)), 1);
      }
   }

   private static void bulkhead(DeepArt.Pose p, int act, float t, float walk, float step, float dying) {
      float a = step * TURN * 0.7F;
      p.turn("legL", 24 * sin(a) * walk, 0, 0).turn("legR", -24 * sin(a) * walk, 0, 0).turn("shinL", 22 * Math.max(0, cos(a)) * walk, 0, 0).turn("shinR", 22 * Math.max(0, -cos(a)) * walk, 0, 0).turn("body", 3, 0, 4 * sin(a) * walk).move("body", 0, 0.05F * Math.abs(sin(a)) * walk, 0);
      float asleep = act == SLEEP ? 1 : act == WAKE ? 1 - ramp(t, 2, 16) : 0;
      p.move("body", 0, -0.45F * asleep, 0).turn("legL", -30 * asleep, 0, 0).turn("legR", -30 * asleep, 0, 0).turn("shinL", 46 * asleep, 0, 0).turn("shinR", 46 * asleep, 0, 0).turn("body", 7 * asleep, 0, 0);
      switch (act) {
         case REEL -> {
            reel(p, t);
            p.turn("door", 0, 34 * hold(t, 0, 5, 40, 60), 0);
         }
         case FIRST -> {
            float w = ramp(t, 0, 18), s = snap(t, 21, 24), k = 1 - ramp(t, 30, 40);
            p.turn("body", (-21 * w * (1 - s) + 24 * s) * k, 18 * w * (1 - s) * k - 12 * s * k, 0).turn("door", 0, (74 * w * (1 - s) - 6 * s) * k, 0).turn("legL", -18 * s * k, 0, 0).turn("legR", 16 * s * k, 0, 0);
         }
         case FIRST + 1 -> {
            float w = ramp(t, 0, 12), k = 1 - ramp(t, 31, 41);
            p.turn("body", 27 * w * k, 0, 0).move("body", 0, -0.3F * w * k, 0).turn("legL", 26 * w * k * (t > 17 ? sin(t * 1.1F) : 1), 0, 0).turn("legR", 26 * w * k * (t > 17 ? -sin(t * 1.1F) : 1), 0, 0);
         }
         case FIRST + 2 -> {
            float w = ramp(t, 0, 13);
            p.size("water", 1 + 0.12F * w, 1, 1 + 0.5F * w).turn("door", 6 * w, 10 * w + 3 * sin(t * 2.4F) * w, 0).turn("body", -9 * w, 0, 0);
         }
         case FIRST + 3 -> {
            float k = hold(t, 0, 4, 42, 50);
            p.turn("door", 0, (118 + 6 * sin(t * 0.3F) * (1 - ramp(t, 6, 30))) * k, 0).turn("body", -10 * k, 0, -5 * k).size("water", 1, 1 - 0.3F * k, 1);
         }
         default -> {
         }
      }
      if (dying > 0) {
         float o = snap(dying, 0, 0.3F), run = ramp(dying, 0.15F, 0.7F), f = line(dying, 0.55F, 1);
         p.turn("door", 0, 130 * o, 0).size("water", 1 + 0.5F * run, Math.max(0.03F, 1 - run), 1 + 1.3F * run).turn("root", -78 * f * f, 0, 0).turn("legL", -30 * run, 0, 0).turn("legR", -24 * run, 0, 0);
      }
   }

   private static final String[] RIBS = {"L0", "L1", "L2", "R0", "R1", "R2"};

   private static void prow(DeepArt.Pose p, int act, float t, float walk, float step, float dying, boolean left, boolean quick) {
      float run = act == FIRST && t >= (quick ? 14 : 22) ? 1 : walk, pace = act == FIRST && t >= (quick ? 14 : 22) ? t * 0.075F : step * 0.55F;
      float asleep = act == SLEEP ? 1 : act == WAKE ? 1 - ramp(t, 6, 28) : 0;
      for (int i = 0; i < 6; i++) {
         float a = (pace + (i < 3 ? 0 : 0.5F) + i % 3 * 0.33F) * TURN, side = i < 3 ? 1 : -1;
         p.turn("leg" + RIBS[i], 28 * sin(a) * run - (i % 3 - 1) * 16 * asleep, 0, side * (8 * Math.max(0, cos(a)) * run + 34 * asleep)).turn("shin" + RIBS[i], 20 * Math.max(0, cos(a)) * run, 0, -side * 40 * asleep);
      }
      p.move("body", 0, 0.12F * sin(pace * TURN * 2) * run - 0.72F * asleep, 0).turn("body", 3 * sin(pace * TURN * 2 + 1) * run, 0, 12 * asleep).turn("neck", 4 * sin(pace * TURN * 2) * run + 26 * asleep, 0, 0).turn("head", -10 * asleep, 0, 0).turn("jaw", act == WAKE ? 26 * hold(t, 10, 15, 24, 32) : 0, 0, 0);
      switch (act) {
         case REEL -> {
            reel(p, t);
            p.turn("neck", -16, 14 * sin(t * 0.3F), 0).turn("jaw", 20, 0, 0);
         }
         case FIRST -> {
            float from = quick ? 14 : 22, w = ramp(t, 0, from * 0.6F), go = snap(t, from - 2, from + 3) * (1 - ramp(t, from + 25, from + 33));
            p.turn("neck", 30 * w * (1 - go) + 36 * go, 0, 0).turn("head", 6 * w, 0, 0).turn("body", -9 * w * (1 - go) + 7 * go, 0, 0).turn("jaw", 16 * go, 0, 0);
            if (t < from) {
               p.turn("legL0", 30 * Math.max(0, sin(t * 0.7F)) * w, 0, 0).turn("legR0", 30 * Math.max(0, -sin(t * 0.7F)) * w, 0, 0);
            }
         }
         case FIRST + 1 -> {
            float w = ramp(t, 0, 16), s = snap(t, 19, 23), k = 1 - ramp(t, 28, 39), side = left ? 1 : -1;
            // up on the far side, and down on this one
            p.turn("body", 0, 0, side * (26 * w * (1 - s) - 40 * s) * k).move("body", side * (-0.3F * w * (1 - s) + 0.7F * s) * k, (0.35F * w * (1 - s) - 0.25F * s) * k, 0).turn("neck", 0, side * 30 * w * k, 0);
         }
         case FIRST + 2 -> {
            float w = ramp(t, 0, 20), s = snap(t, 24, 28), k = 1 - ramp(t, 58, 68);
            p.turn("body", (-42 * w * (1 - s) + 25 * s) * k, 0, 0).move("body", 0, (0.9F * w * (1 - s) - 0.6F * s) * k, 0).turn("neck", (-20 * w * (1 - s) + 22 * s) * k + (s > 0 ? 5 * sin(t * 0.5F) * k : 0), 0, 0).turn("jaw", 24 * w * (1 - s), 0, 0);
            p.turn("legL0", -60 * w * (1 - s), 0, 0).turn("legR0", -52 * w * (1 - s), 0, 0).turn("legL1", -30 * w * (1 - s), 0, 0).turn("legR1", -24 * w * (1 - s), 0, 0);
         }
         case FIRST + 3 -> {
            float k = 1 - ramp(t, 52, 60), tug = sin(t * 0.55F);
            p.turn("neck", 28 * k, 7 * tug * k, 0).turn("body", -4 * k + 5 * Math.max(0, tug) * k, 6 * tug * k, 0).turn("jaw", 14 * k, 0, 0);
         }
         case FIRST + 4 -> {
            float k = snap(t, 0, 7) * (1 - ramp(t, 40, 50));
            p.turn("body", 0, 24 * k, 72 * k).move("body", 0.4F * k, -0.7F * k, 0).turn("neck", -14 * k, 0, 8 * sin(t * 0.4F) * k);
            for (String rib : RIBS) {
               p.turn("leg" + rib, 22 * sin(t * 0.5F + rib.hashCode()) * k, 0, 0);
            }
         }
         default -> {
         }
      }
      if (dying > 0) {
         // like a ship going down: stern first, bow up
         float rear = ramp(dying, 0, 0.4F), sink = line(dying, 0.35F, 1);
         p.turn("root", -52 * rear, 0, 7 * sin(dying * 9)).move("root", 0, 0.8F * rear - 6.4F * sink * sink, -0.8F * rear).turn("jaw", 24 * rear, 0, 0);
      }
   }

   private static void trawl(DeepArt.Pose p, int act, float t, float age, float walk, float step, float dying, boolean under) {
      if (under) {
         p.hide("net").hide("armL").hide("armR");
         // its five lights close to a ring
         float shut = act == FIRST ? ramp(t, 0, 22) : 0;
         p.turn("shade", 0, age * 1.7F, 0).size("shade", 1 - 0.3F * shut, 1, 1 - 0.3F * shut);
         for (int i = 0; i < 5; i++) {
            float a = TURN * i / 5 + 0.3F, r = 0.5F * sin(age * 0.11F + i * 2) * (1 - shut);
            p.move("deep" + i, cos(a) * r, 0, sin(a) * r);
         }
         return;
      }
      p.hide("shade");
      float a = step * TURN * 0.7F, asleep = act == SLEEP ? 1 : act == WAKE ? 1 - ramp(t, 2, 18) : 0;
      p.turn("armL", 26 * sin(a) * walk, 16 * sin(a) * walk, 0).turn("armR", -26 * sin(a) * walk, 16 * sin(a) * walk, 0).move("net", 0, 0.14F * Math.abs(cos(a)) * walk, 0).turn("net", 5 * sin(a * 2) * walk, 0, 5 * sin(a) * walk);
      p.size("net", 1 + 0.14F * asleep, 1 - 0.5F * asleep, 1 + 0.14F * asleep).turn("armL", 0, 0, -24 * asleep).turn("armR", 0, 0, 24 * asleep);
      for (int i = 0; i < 5; i++) {
         if (asleep > 0.6F) {
            p.mode("float" + i, 1);
         }
      }
      switch (act) {
         case REEL -> p.size("net", 1.08F, 0.8F, 1.08F).turn("net", 0, 0, 9 * sin(t * 0.5F) * (1 - ramp(t, 10, 40)));
         case FIRST + 1 -> {
            float w = ramp(t, 0, 9), s = snap(t, 10, 14), k = 1 - ramp(t, 24, 33);
            p.turn("net", (-24 * w * (1 - s) + 18 * s) * k, 0, 0).turn("armL", -50 * w * (1 - s) * k, 0, 22 * w * k).turn("armR", -50 * w * (1 - s) * k, 0, -22 * w * k);
            for (int i = 0; i < 3; i++) {
               if (t < 28) {
                  p.hide("float" + i);
               }
            }
         }
         case FIRST + 2 -> {
            float w = ramp(t, 0, 12), k = 1 - ramp(t, 34, 45), go = ramp(t, 18, 21) * k;
            p.size("net", 1 + 0.18F * w * k, 1 - 0.56F * w * k, 1 + 0.2F * w * k).turn("armL", (-46 * w + 70 * go) * k, 0, -16 * w * k).turn("armR", (-46 * w + 70 * go) * k, 0, 16 * w * k);
         }
         case FIRST + 3 -> {
            float k = hold(t, 0, 5, 42, 50);
            p.size("net", 1 + 0.2F * k, 1 - 0.62F * k, 1 + 0.2F * k).turn("armL", 0, 26 * k, -30 * k).turn("armR", 0, -26 * k, 30 * k);
            for (int i = 0; i < 5; i++) {
               p.mode("float" + i, k > 0.5F && (int)(t / 5 + i) % 3 != 0 ? 1 : 0);
            }
         }
         case FIRST + 4 -> {
            // drawn tight round whoever is in it
            float pull = 0.5F + 0.5F * sin(t * 0.63F);
            p.size("net", 0.9F - 0.08F * pull, 1.12F + 0.12F * pull, 0.9F - 0.08F * pull).turn("armL", -54, -30, 18 * pull).turn("armR", -54, 30, -18 * pull);
         }
         default -> {
         }
      }
      if (dying > 0) {
         float up = hold(dying, 0, 0.2F, 0.24F, 0.5F), flat = ramp(dying, 0.25F, 0.7F);
         p.size("net", 1 + 0.45F * flat, Math.max(0.05F, 1 + 0.3F * up - 0.94F * flat), 1 + 0.45F * flat).turn("armL", 0, 40 * flat, -40 * flat).turn("armR", 0, -40 * flat, 40 * flat);
         for (int i = 0; i < 5; i++) {
            p.mode("float" + i, dying > 0.3F + i * 0.1F ? 1 : 0);
         }
      }
   }

   // ---------------------------------------------------------------- Ysveld

   /**
    * He is at work. {@code loose}: the wheel is off his back; {@code west}: which way the deck tilts; {@code caught}: the chain has somebody.
    */
   static void ysveld(DeepArt.Pose p, int act, float t, float age, float walk, float step, int phase, float dying, boolean loose, boolean west, boolean caught) {
      boolean young = phase >= 3 && !(act == 99 && t < 34);
      p.hide(young ? "oldface" : "youngface").hide("breath").hide("cast");
      if (young) {
         p.hide("beard");
      }
      if (act != SLEEP && !(act == 2 && t < 22)) {
         p.hide("snow");
      }
      if (loose) {
         p.hide("wheel");
      }
      // a heavy walk; under way the coat has thawed and moves
      float a = step * TURN * 0.55F, s = sin(a), wet = phase >= 2 ? 1 : 0, act0 = act == 0 ? 1 : 0;
      p.turn("legL", 23 * s * walk, 0, 0).turn("legR", -23 * s * walk, 0, 0).turn("shinL", 24 * Math.max(0, cos(a)) * walk, 0, 0).turn("shinR", 24 * Math.max(0, -cos(a)) * walk, 0, 0).move("hips", 0, 0.1F * Math.abs(s) * walk - 0.05F * walk, 0).turn("chest", 2, 5 * s * walk, 2 * s * walk);
      for (int i = 0; i < 5; i++) {
         p.turn("tail" + i, (5 * sin(a * 2 + i) * walk + 3 * sin(age * 0.07F + i * 1.3F)) * wet, 0, 4 * sin(age * 0.05F + i * 2) * wet);
      }
      p.turn("wheel", 0, 0, phase >= 2 ? age * (phase >= 3 ? 1.6F : 0.6F) : 0);
      p.turn("armR", 9 * s * walk, 0, 0).turn("armL", -3 * s * walk, 0, 0);
      switch (act) {
         case 1 -> p.turn("head", 12, 0, 0);
         case 2 -> {
            // snow falls; one spoke; his head comes round, then the anchor
            float k = 1 - ramp(t, 8, 26);
            p.turn("head", 12 * k, -48 * hold(t, 10, 20, 26, 40), 0).turn("wheel", 0, 0, 45 * snap(t, 4, 9)).move("snow", 0, -0.02F * Math.max(0, t - 6) * Math.max(0, t - 6), 0).turn("armL", -16 * hold(t, 28, 36, 40, 48), 0, 9 * hold(t, 28, 36, 40, 48)).turn("chest", 0, 12 * hold(t, 26, 36, 40, 49), 0);
         }
         case 3 -> {
            p.turn("chest", -14 * hold(t, 0, 5, 40, 70), 8 * sin(t * 0.3F) * (1 - ramp(t, 10, 50)), 6 * sin(t * 0.23F) * (1 - ramp(t, 10, 50))).turn("head", 22, 0, 0).turn("armR", 30, 0, -24).turn("legR", 16, 0, 0);
         }
         case 99 -> turning(p, t, phase);
         case 10 -> {
            float w = ramp(t, 0, 20), sw = snap(t, 22, 28), back = phase >= 2 ? ramp(t, 32, 41) : 0, sw2 = phase >= 2 ? snap(t, 44, 50) : 0, end = phase >= 2 ? 62 : 44, k = 1 - ramp(t, end - 12, end - 1);
            // right to left it goes from behind his left, round before him, and back
            float yaw = 74 * w - 150 * sw, low = 24 * w;
            if (back > 0) {
               yaw += 16 * back * (1 - sw2) - 8 * back + 138 * sw2;
            }
            p.turn("chest", 13 * w * k, yaw * 0.62F * k, 0).turn("hips", 0, yaw * 0.2F * k, 0).turn("armL", -26 * w * k, yaw * 0.32F * k, low * k).turn("foreL", 24 * w * k, 0, 0).turn("anchor", 62 * w * k, 0, 0).turn("head", -6 * w * k, -yaw * 0.5F * k, 0);
            p.turn("armR", -40 * w * k, 0, -18 * w * k).turn("legL", -20 * sw * k, 0, 0).turn("legR", 18 * w * k, 0, 0);
         }
         case 11 -> {
            float w = ramp(t, 0, 9), j = snap(t, 12, 16) * (1 - ramp(t, 19, 26)), k = 1 - ramp(t, 24, 33);
            // stock down: the anchor stands on its head
            p.turn("armL", -34 * w * k - 30 * j, -16 * w * k, 0).move("anchor", 0, 1.1F * w * k, 0.9F * j).turn("anchor", (-112 * w + 6 * j) * k, 0, 0).turn("armR", -58 * w * k - 16 * j, 0, 12 * w * k).turn("chest", 20 * j - 8 * w * k, 22 * w * k - 30 * j, 0).turn("legL", -22 * j, 0, 0);
         }
         case 12 -> {
            float w = ramp(t, 0, 8), th = snap(t, 9, 13), k = 1 - ramp(t, 20, 29);
            p.turn("armL", (30 * w - 170 * th) * k, 0, 12 * th * k).turn("foreL", 24 * w * k, 0, 0).turn("chest", (12 * w - 24 * th) * k, 0, 0).turn("head", -34 * th * k, 0, 0).turn("armR", -20 * th * k, 0, -30 * th * k);
            if (t > 11) {
               p.hide("anchor").mode("cast", 0).turn("cast", -84, 0, 0).size("cast", 1, 1, 1 + 4 * ramp(t, 11, 16));
            }
         }
         case 13 -> {
            float w = ramp(t, 0, 5), k = 1 - ramp(t, 52, 63), out = snap(t, 23, 26), in = ramp(t, caught ? 30 : 34, caught ? 50 : 54), far = 8.2F * out * (1 - in);
            p.turn("armL", (-70 * w - 12 * out) * k, 14 * out * k, 30 * w * (1 - out) * k).turn("chest", (-6 * w * (1 - out) + 16 * out * (1 - in) - 12 * in) * k, (-26 * w * (1 - out) + 18 * out) * k, 0);
            if (t < 23) {
               // twice round at his side
               p.turn("anchor", 90 * w - 31 * t, 0, 0);
            } else {
               float down = (float)Math.toRadians(70 * w * k - 12);
               p.turn("anchor", -84 * k, 0, 0).move("anchor", 0, -far * sin(down), far * cos(down));
               if (far > 0.4F) {
                  p.mode("cast", 0).size("cast", 1, 1, far).turn("cast", 70 * w * k - 12, 0, 0);
               }
            }
            p.turn("armR", -64 * in * k, 0, 18 * in * k).turn("legL", -20 * out * k, 0, 0).turn("legR", 20 * out * k, 0, 0);
         }
         case 14 -> {
            float w = ramp(t, 0, 24), out = snap(t, 27, 30) * (1 - ramp(t, 42, 53));
            p.turn("chest", -17 * w * (1 - snap(t, 27, 30)) + 17 * out, 0, 0).size("chest", 1 + 0.05F * w * (1 - snap(t, 27, 30)), 1, 1 + 0.08F * w * (1 - snap(t, 27, 30))).turn("head", -16 * w * (1 - snap(t, 27, 30)) + 6 * out, 0, 0).turn("armR", 26 * w - 70 * out, 0, -26 * w);
            if (t > 27 && t < 46) {
               float g = 0.3F + 0.75F * snap(t, 27, 36);
               p.mode("breath", 0).size("breath", g, g, g).turn("breath", -10, 0, 0);
            }
         }
         case 15 -> {
            float w = ramp(t, 0, 10), k = 1 - ramp(t, 84, 91), side = west ? -1 : 1, pull = snap(t, 24, 30);
            p.turn("armR", -148 * w * k, 0, -26 * w * k).turn("foreR", -52 * w * k, 0, 0).turn("wheel", 0, 0, side * (30 * snap(t, 4, 7) + 30 * snap(t, 14, 17) + 220 * ramp(t, 26, 60)) * k);
            // the whole of him leans up the slope
            p.turn("hips", 0, 0, side * 13 * pull * k).turn("legL", 0, 0, side * 10 * pull * k).turn("legR", 0, 0, side * 10 * pull * k).turn("head", 0, side * 20 * pull * k, 0);
         }
         case 16 -> {
            float w = ramp(t, 0, 20), st = snap(t, 27, 30), k = 1 - ramp(t, 60, 79);
            p.turn("armL", (-64 * w * (1 - st) - 8 * st) * k, 0, 0).move("anchor", 0, (1.5F * w * (1 - st) - 0.35F * st) * k, 0).turn("anchor", (60 * w * (1 - st) + 6 * st) * k, 0, 0).turn("armR", (-70 * w * (1 - st) - 26 * st) * k, 0, 16 * w * k).turn("chest", (-12 * w * (1 - st) + 13 * st) * k, 0, 0).turn("head", -10 * w * k, 0, 0);
         }
         case 17 -> {
            float w = ramp(t, 0, 12), th = snap(t, 23, 28), c = ramp(t, 76, 86);
            p.turn("armR", -150 * w * (1 - th) - 74 * th * (1 - ramp(t, 40, 60)) - 90 * c, 0, -20 * w * (1 - th)).turn("chest", 10 * w * (1 - th) + 18 * th * (1 - ramp(t, 34, 50)), -26 * w * (1 - th) + 24 * th * (1 - ramp(t, 34, 50)), 0);
            if (!loose) {
               // off his back, over his shoulder, and spinning
               p.move("wheel", -0.5F * w, 0.5F * w, 1.5F * w).turn("wheel", 0, -40 * w, -26 * Math.max(0, t - 8));
            }
         }
         case 18 -> {
            float w = ramp(t, 0, 10), fly = ramp(t, 24, 28) * (1 - snap(t, 35, 38)), land = snap(t, 35, 39) * (1 - ramp(t, 40, 50));
            p.turn("armR", -84 * w * (1 - land), 0, 0).turn("foreR", -10 * w, 0, 0).turn("chest", 20 * w * (1 - fly) + 40 * fly + 24 * land, 0, 0).turn("legL", 46 * fly, 0, 0).turn("legR", 30 * fly, 0, 0).turn("shinL", 40 * fly, 0, 0).turn("shinR", 30 * fly, 0, 0).turn("armL", (-120 * fly) + 20 * land, 0, 0).turn("anchor", -40 * fly, 0, 0);
         }
         case 19 -> {
            float w = ramp(t, 0, 12), th = snap(t, 13, 18), pull = ramp(t, 24, 43);
            p.turn("armL", 30 * w * (1 - th) - 138 * th + 60 * pull, 0, 10 * th).turn("armR", -120 * th + 56 * pull, 0, 14 * th).turn("chest", 10 * w * (1 - th) - 24 * th + 36 * pull, 0, 0).turn("head", -30 * th * (1 - pull), 0, 0).turn("legL", -22 * pull, 0, 0).turn("legR", 24 * pull, 0, 0);
            if (t > 15) {
               p.hide("anchor").mode("cast", 0).turn("cast", 88 - 40 * pull, 0, 0).size("cast", 1, 1, 1 + 13 * ramp(t, 15, 22));
            }
         }
         case 20 -> {
            // one hand out, not angry
            float k = ramp(t, 0, 24);
            p.turn("armR", -56 * k, 0, 6 * k).turn("foreR", 10 * k, 0, 0).turn("chest", 21 * k, 12 * k, 0).turn("head", 12 * k, 0, 0);
         }
         case 21 -> {
            float k = line(t, 4, 40);
            p.move("root", 0, -5.4F * k * k, 0).turn("head", 10 * k, 0, 0);
         }
         case 22 -> p.hide("root");
         case 23 -> {
            float k = 1 - snap(t, 0, 16);
            p.move("root", 0, -5.4F * k, 0).turn("chest", -20 * k, 0, 0).turn("armL", -80 * hold(t, 0, 6, 18, 34), 0, 20 * hold(t, 0, 6, 18, 34)).turn("head", -16 * k, 0, 0);
         }
         case 24 -> {
            float k = 1 - ramp(t, 52, 60), tug = 0.5F + 0.5F * sin(t * 0.31F);
            p.turn("armL", -46 * k, 0, -10 * k).turn("armR", -58 * k, 0, 16 * k).turn("chest", (18 - 26 * tug) * k, 0, 0).turn("legL", -20 * k, 0, 0).turn("legR", 20 * k, 0, 0).turn("head", 14 * k, 0, 0);
            if (t < 56) {
               p.hide("anchor");
            }
         }
         case 25 -> {
            float d = snap(t, 0, 7) * (1 - ramp(t, 62, 79));
            p.turn("root", 78 * d, 0, 0).move("root", 0, 0.5F * d, -1.8F * d).turn("armL", -96 * d, 0, 30 * d).turn("armR", -110 * d, 0, -24 * d).turn("head", -30 * d + 5 * sin(t * 0.3F) * d, 0, 0).turn("anchor", 40 * d, 0, 0);
         }
         case 26 -> {
            float k = 1 - ramp(t, 26, 40);
            p.turn("chest", -15 * snap(t, 0, 4) * k, 9 * sin(t * 0.35F) * k, 7 * sin(t * 0.28F) * k).turn("head", 20 * k, 0, 0).turn("armR", 24 * k, 0, -34 * k).turn("legR", 20 * k, 0, 0).turn("armL", 10 * k, 0, 12 * k);
         }
         case 27 -> {
            float k = 1 - ramp(t, 60, 69), pull = sin(t * 0.4F);
            p.turn("armL", (-76 + 10 * pull) * k, -36 * k, 0).turn("armR", (-76 - 10 * pull) * k, 36 * k, 0).turn("foreL", -34 * k, 0, 0).turn("foreR", -34 * k, 0, 0).turn("chest", 14 * k, 7 * pull * k, 0).turn("head", 10 * k, -9 * pull * k, 0);
            if (t < 62) {
               p.hide("anchor").mode("cast", 0).turn("cast", 82, 0, 0).size("cast", 1, 1, 14);
            }
         }
         case 28 -> p.turn("head", -14, 0, 0);
         default -> p.turn("head", 0, act0 > 0 && walk < 0.05F ? -14 : 0, 0);
      }
      if (dying > 0) {
         leaves(p, dying * 100);
      }
   }

   private static void turning(DeepArt.Pose p, float t, int phase) {
      if (phase == 2) {
         // he reaches back over his shoulder, takes hold of the wheel, and turns it
         float r = hold(t, 2, 12, 40, 50), pull = snap(t, 17, 22) + snap(t, 25, 30) + snap(t, 33, 38);
         p.turn("armR", -150 * r, 0, -30 * r).turn("foreR", -56 * r, 0, 0).turn("wheel", 0, 0, -70 * pull).turn("chest", -6 * r + 6 * sin(pull * 3.1F) * r, -10 * r, 0).turn("head", 14 * r, 0, 0);
         return;
      }
      // he looks up at the wave, and it moves; his beard melts, and there is a young face
      float up = hold(t, 0, 16, 64, 80), melt = ramp(t, 20, 36);
      p.turn("head", -36 * up, 0, 0).turn("chest", -9 * up, 0, 0).turn("armR", 16 * up, 0, -26 * up).turn("armL", 8 * up, 0, 9 * up).turn("wheel", 0, 0, 540 * ramp(t, 14, 80));
      if (t < 36) {
         p.mode("beard", 0).size("beard", 1, Math.max(0.05F, 1 - melt), 1);
      }
   }

   /** Tick by tick from the moment he falls: the anchor set down, the hat off, the hand opened, a nod to the ship, and he is water. */
   private static void leaves(DeepArt.Pose p, float t) {
      p.hide("anchor").hide("beard").hide("oldface").mode("youngface", 0);
      float hat = hold(t, 4, 14, 30, 37), look = hold(t, 16, 24, 30, 35), nod = hold(t, 33, 36, 37, 40);
      p.turn("armL", 24 * ramp(t, 0, 6), 0, -6 * ramp(t, 0, 6)).turn("armR", -128 * hold(t, 2, 9, 12, 20) - 52 * look, 0, 0).turn("foreR", -40 * hat, 0, 0).turn("head", 22 * look + 26 * nod, 20 * look, 0);
      p.move("hat", -0.9F * ramp(t, 9, 18), -1.5F * ramp(t, 11, 20), 0.9F * ramp(t, 9, 18)).turn("hat", 24 * ramp(t, 11, 20), 0, 30 * ramp(t, 11, 20));
      if (t > 24) {
         p.hide("wheel");
      }
      // he falls as water falls
      float f = line(t, 40, 47);
      p.size("root", 1 + 0.5F * f * f, Math.max(0.01F, 1 - f * f), 1 + 0.5F * f * f);
      if (t > 46) {
         p.hide("root");
      }
   }
}
