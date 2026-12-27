package com.sololeveling.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.sololeveling.FloorMob;
import com.sololeveling.FloorProp;
import com.sololeveling.GateRoll;
import com.sololeveling.GateS8;
import com.sololeveling.GateS8Run;
import org.joml.Vector3f;

/** Where gates go, as it is seen: violet dusk with every closed gate for a star; and, while one of the eight doors is open, the sky of what lies behind it. */
final class GateS8Art extends FloorArt {
   /** Straight down, below the edge, the edge, above it, straight up: at dusk, and under each of the eight rules. */
   private static final int[] DUSK = {0x1A1236, 0x4A3A78, 0xA68CCE, 0x5A4690, 0x1C1440}, NIGHT = {0x0C0818, 0x1E1638, 0x4C3C74, 0x20183E, 0x0A0716}, LATE = {0x020206, 0x05050C, 0x0C0A16, 0x06050E, 0x020206}, DAY = {0x8E7C74, 0xD8B898, 0xFFE4BC, 0xC8C6D8, 0x7E9CCC};
   private static final int[][] UNDER = {{0x0C1428, 0x26365C, 0x8A7A6C, 0x2A3A66, 0x0A1024}, {0x3A2410, 0x8A5A24, 0xE8A848, 0x9A6A40, 0x3C2C3A}, {0x5A8CB4, 0x8EC0DE, 0xD8EEF6, 0x7CB4E0, 0x3A78B8}, {0x6A3C5C, 0xC07898, 0xFFC8D4, 0xD49AC0, 0x7A6AA8},
      {0x2A0C14, 0x6E1E24, 0xD8603C, 0x6A2438, 0x1E0E26}, {0x06262C, 0x125058, 0x58B4AC, 0x1E5E6C, 0x0A222E}, {0x140806, 0x3E140A, 0xC8501C, 0x2E1612, 0x0C0808}, {0x9A8058, 0xD0B07C, 0xF4DEB0, 0xB8B4A8, 0x6E8098}};
   /** How the light of each rule colours what stands there. */
   private static final float[][] TINT = {{0.62F, 0.62F, 0.72F}, {0.86F, 0.70F, 0.50F}, {0.80F, 0.90F, 1.0F}, {0.92F, 0.76F, 0.86F}, {0.80F, 0.56F, 0.56F}, {0.52F, 0.76F, 0.78F}, {0.78F, 0.52F, 0.44F}, {0.98F, 0.90F, 0.76F}};
   private static float clock;

   private static boolean red() {
      GateRoll.Roll roll = roll();
      return roll != null && roll.red();
   }

   private static int rule() {
      int kind = mood() - GateS8.RULES;
      return kind >= 0 && kind < 8 ? kind : -1;
   }

   private static int alpha(int colour, double share) {
      return (int)(255 * Math.clamp(share, 0, 1)) << 24 | colour & 0xFFFFFF;
   }

   /** How many of the eight have shut, in the ending: 0 to 8. */
   private static float shut() {
      return mood() == GateS8.DAY ? 8 : mood() == GateS8.DARK ? Math.clamp((moodSince() - (GateS8.FIRST - GateS8.STANDS)) / GateS8.EACH_DOOR, 0, 8) : 0;
   }

   private static float day() {
      return mood() == GateS8.DAY ? ramp(moodSince(), 0, 34) : 0;
   }

   /** One of the five heights of the sky as it is now. */
   private static int sky(int i) {
      int base = red() ? GateSky.mix(DUSK[i], 0x5A1830, 0.45) : DUSK[i], night = red() ? GateSky.mix(NIGHT[i], 0x400C1C, 0.4) : NIGHT[i];
      int kind = rule();
      if (kind >= 0) {
         return GateSky.mix(phase() >= 3 ? night : base, UNDER[kind][i], 0.92 * ramp(moodSince(), 0, 24));
      }
      return switch (mood()) {
         case GateS8.ENDS -> GateSky.mix(base, night, ramp(moodSince(), 0, 40));
         case GateS8.DARK, GateS8.DAY -> GateSky.mix(GateSky.mix(night, LATE[i], shut() / 8), DAY[i], day());
         default -> base;
      };
   }

   @Override
   void sky(GateSky sky) {
      sky.dome(sky(0), sky(1), sky(2), sky(3), sky(4));
      int kind = rule();
      float veil = kind < 0 ? 0 : ramp(moodSince(), 0, 24), left = (1 - shut() / 8) * (mood() == GateS8.ENDS || phase() >= 3 ? 0.55F : 1), dim = kind == 0 || kind == 5 || kind == 6 ? 1 - 0.5F * veil : 1 - 0.95F * veil;
      if (left > 0.01F && dim > 0.02F) {
         sky.stars((int)(900 * left), alpha(red() ? 0xFFD0D8 : 0xE8DEFF, 0.9 * dim), 0.30);
         // every closed gate: near enough, one can see that it is an arch of light
         for (int i = 0; i < 46 * left; i++) {
            double yaw = 360 * rnd(i, 1), high = 78 * Math.pow(rnd(i, 2), 1.4) + 5, size = 0.42 + 0.55 * rnd(i, 3) * rnd(i, 4), beat = 0.75 + 0.25 * Math.sin(sky.time * 0.02 + i * 2.1);
            if (rnd(i, 5) < 0.4) {
               high = -high * 0.7;
            }
            int colour = i % 5 == 0 ? 0xFFE0B0 : i % 5 == 1 ? 0xA8E8E8 : 0xC8B0FF;
            sky.disc(yaw, high, size, alpha(colour, 0.95 * dim * beat), size * 4.5, alpha(colour, 0.34 * dim * beat));
            sky.disc(yaw, high - size * 0.9, size * 0.78, alpha(colour, 0.9 * dim * beat), size, alpha(colour, 0.1 * dim));
         }
      }
      float d = day(), n = (1 - d) * (1 - shut() / 8);
      if (kind < 0) {
         sky.bank(-9, 3, 5, alpha(red() ? 0x7A3450 : 0x6E58A0, 0.40 * n), 0.05, 4);
         sky.bank(-22, -8, 7, alpha(red() ? 0x4A1C34 : 0x40306C, 0.55 * n), 0.08, 9);
         sky.bank(14, 25, 7, alpha(red() ? 0x8E4460 : 0x8A72BC, 0.22 * n), 0.06, 15);
      } else {
         switch (kind) {
            case 0 -> {
               sky.bank(-6, 5, 5, alpha(0x46507C, 0.6 * veil), 0.05, 4);
               sky.disc(200, 24, 2.4, alpha(0xFFF0D0, veil), 16, alpha(0xFFD890, 0.35 * veil));
            }
            case 1 -> {
               sky.disc(140, 7, 5.5, alpha(0xFFE6A8, veil), 34, alpha(0xFFC060, 0.6 * veil));
               sky.bank(9, 21, 8, alpha(0x6E4428, 0.55 * veil), 0.10, 5);
               sky.bank(26, 40, 9, alpha(0x4C3230, 0.45 * veil), 0.14, 11);
            }
            case 2 -> {
               sky.bank(-14, 4, 9, alpha(0xFFFFFF, 0.75 * veil), 0.5, 5);
               sky.bank(14, 27, 9, alpha(0xFFFFFF, 0.55 * veil), 0.8, 12);
            }
            case 3 -> {
               sky.disc(160, 9, 4, alpha(0xFFF4EC, veil), 40, alpha(0xFFD0D8, 0.6 * veil));
               sky.bank(12, 24, 8, alpha(0xFFE2EA, 0.5 * veil), 0.10, 8);
            }
            case 4 -> {
               sky.curtain(-180, 180, 6, 30, alpha(0xFF7040, 0.4 * veil), 3, 0.06, 3);
               sky.bank(-8, 6, 6, alpha(0x4A1420, 0.7 * veil), 0.08, 6);
            }
            case 5 -> {
               sky.bank(-16, 6, 9, alpha(0x1C5C62, 0.8 * veil), 0.35, 6);
               sky.bank(18, 34, 10, alpha(0x16404A, 0.6 * veil), 0.25, 13);
            }
            case 6 -> {
               sky.bank(5, 26, 10, alpha(0x1A0C0A, 0.8 * veil), 0.12, 5);
               sky.bank(-14, 3, 6, alpha(0x7A2A10, 0.6 * veil), 0.06, 17);
            }
            default -> {
               sky.disc(-150, 34, 3.4, alpha(0xFFFFF0, veil), 40, alpha(0xFFF0C8, 0.6 * veil));
               sky.bank(-12, 2, 4, alpha(0xE0C48C, 0.7 * veil), 0.04, 9);
            }
         }
      }
      if (d > 0.01F) {
         sky.disc(180, 12, 5, alpha(0xFFFBEA, d), 60, alpha(0xFFE8C0, 0.7 * d));
      }
   }

   private static double rnd(int i, int k) {
      double x = Math.sin(i * 127.1 + k * 311.7) * 43758.5453;
      return x - Math.floor(x);
   }

   @Override
   int fog() {
      return sky(2) & 0xFFFFFF;
   }

   @Override
   float fogNear() {
      return 80;
   }

   @Override
   float fogFar() {
      return 330;
   }

   @Override
   void light(float lit, float sky, Vector3f colours) {
      float k = ramp(lit, 0.05F, 0.75F), d = day(), low = shut() / 8, v = rule() < 0 ? 0 : ramp(moodSince(), 0, 24);
      boolean red = red();
      float r = red ? 0.62F : 0.54F, g = red ? 0.44F : 0.50F, b = red ? 0.56F : 0.74F;
      if (mood() == GateS8.ENDS || phase() >= 3 && low == 0) {
         r *= 0.8F;
         g *= 0.8F;
         b *= 0.86F;
      }
      if (v > 0) {
         float[] tint = TINT[rule()];
         r += (tint[0] * 0.92F - r) * v;
         g += (tint[1] * 0.92F - g) * v;
         b += (tint[2] * 0.92F - b) * v;
      }
      float dark = 1 - 0.80F * low * (1 - d);
      r = (r + (0.98F - r) * d) * dark;
      g = (g + (0.90F - g) * d) * dark;
      b = (b + (0.78F - b) * d) * dark;
      float w = 1 - 0.55F * low * (1 - d);
      colours.set(r * (1 - k) + (0.52F * r + 0.55F) * w * k, g * (1 - k) + (0.52F * g + 0.48F) * w * k, b * (1 - k) + (0.52F * b + 0.44F) * w * k);
   }

   // ---------------------------------------------------------------- who is here

   @Override
   void pose(FloorMob mob, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int act, float t, float walk, float step, float dying) {
      GateS8Moves.pose(mob, shape, p, age, act, t, walk, step, dying);
   }

   // ---------------------------------------------------------------- what is here

   @Override
   void pose(FloorProp prop, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int state, float since) {
      clock = prop.level().getGameTime() % 72000L + partial;
      if (shape.startsWith("door")) {
         door(p, state, since);
         return;
      }
      switch (shape) {
         case "hall" -> hall(p, state);
         case "ring" -> ring(p, state, since);
         case "hammer" -> {
            p.turn("hammer", 1.4F * sin(clock * 0.017F), 0, 1.8F * sin(clock * 0.013F));
            float sink = mood() == GateS8.DARK ? ramp(moodSince(), GateS8.FIRST - GateS8.STANDS + 6 * GateS8.EACH_DOOR, GateS8.SINKS - GateS8.STANDS + 20) : mood() == GateS8.DAY ? 1 : 0;
            p.move("hammer", 0, -110 * sink * sink, 0);
            if (sink >= 1) {
               p.hide("hammer");
            }
         }
         case "arch" -> {
            for (int i = 0; i < 10; i++) {
               float k = (clock * 0.006F + i * 0.31F) % 1.0F, size = 1.3F * hold(k, 0, 0.2F, 0.7F, 1);
               p.move("mote" + i, 0.3F * sin(clock * 0.02F + i), 1.6F * k - 0.8F, 0.35F * sin(clock * 0.017F + i * 2)).size("mote" + i, size, size, size).turn("mote" + i, 0, clock * 2 + i * 40, 0);
            }
         }
         case "yours" -> yours(p, state, since);
         case "little" -> {
            float open = state == 2 ? 96 * ramp(since, 0, 12) : 0, tremble = state == 1 && since > 59 && since < 84 ? 2.2F * sin(since * 1.4F) : 0;
            p.turn("leaf", 0, -open + tremble, 0);
            if (state != 2) {
               p.hide("within");
            }
         }
         case "rise" -> rise(p, since);
         case "grip" -> {
            float beat = 0.5F + 0.5F * sin(clock * 0.16F);
            p.turn("ring", 9 * sin(clock * 0.11F), 0, 0).size("glow", 1 + 0.22F * beat, 1 + 0.22F * beat, 1);
         }
         case "beam" -> {
            p.turn("beam", 0, (float)-GateS8Run.beam(state, since), 0);
            boolean stands = state >= 1000000;
            float wide = !stands ? 1 + 0.03F * sin(clock * 0.3F) : since < GateS8Run.FINDS + GateS8Run.STANDS ? 1 - 0.45F * ramp(since, GateS8Run.FINDS, GateS8Run.FINDS + GateS8Run.STANDS) : 1.25F;
            p.size("beam", wide, 1, 1);
         }
         case "kite" -> {
            float k = ramp(since, 0, 26), up = 17 * (1 - k) * (1 - 0.3F * k), stuck = ramp(since, 26, 28), away = ramp(since, 34, 44);
            p.move("k", 3 * (1 - k) * sin(since * 0.3F), up + 1.2F + 14 * away, -9 * (1 - k) - 10 * away).turn("k", 118 * (1 - stuck) + 24 * stuck, 26 * sin(since * 0.4F) * (1 - k), 30 * sin(since * 0.35F) * (1 - k));
         }
         case "shears" -> {
            float rise = ramp(since, 0, 8), open = 24 * ramp(since, 2, 20) * (1 - ramp(since, 28, 30)), away = ramp(since, 48, 62);
            p.turn("bladeL", 0, open, 0).turn("bladeR", 0, -open, 0);
            for (String b : new String[] {"bladeL", "bladeR", "pin"}) {
               p.move(b, 0, -1.8F * (1 - rise) - 2.4F * away, 0);
            }
         }
         case "horses" -> {
            float up = ramp(since, 0, 30);
            for (int ring = 0; ring < 2; ring++) {
               float turned = (float)Math.toDegrees(since * (ring == 0 ? GateS8Run.INNER : GateS8Run.OUTER));
               p.turn("ring" + ring, 0, turned, 0);
               for (int k = 0; k < (ring == 0 ? 5 : 9); k++) {
                  p.move("h" + ring + k, 0, -6.2F * (1 - up) + 0.35F * sin(clock * 0.22F + k * 2.1F), 0).turn("h" + ring + k, 7 * sin(clock * 0.22F + k * 2.1F + 1), 0, 0);
               }
            }
         }
         case "sea" -> {
            float up = ramp(since, 0, GateS8Run.RISES), front = (float)GateS8Run.front(since), down = ramp(front, 27, 36);
            for (int i = 0; i < 16; i++) {
               if (i == state || i == state + 1) {
                  p.hide("s" + i);
                  continue;
               }
               float x = (i - 7.5F) * 3.7F, reach = (float)Math.sqrt(Math.max(0, 30 * 30 - x * x)), over = Math.max(0, Math.abs(front) - reach);
               p.move("s" + i, 0, -5.2F * (1 - up) - 6 * down - 0.35F * Math.min(8, over) + 0.3F * sin(clock * 0.2F + i * 0.8F), front).turn("s" + i, 6 * sin(clock * 0.16F + i * 0.6F), 0, 0);
            }
         }
         case "bud" -> {
            float open = state == 1 ? ramp(since, 0, 7) : 0, up = state == 1 ? 1 : ramp(since, 0, 16), beat = 1 + 0.06F * sin(clock * 0.2F);
            p.size("root", up, up, up).turn("bulb", 5 * sin(clock * 0.06F), 0, 5 * sin(clock * 0.05F)).size("bulb", beat + 0.4F * open, beat, beat + 0.4F * open);
            for (int i = 0; i < 6; i++) {
               double a = Math.PI * 2 * i / 6;
               p.turn("p" + i, (float)(80 * open * Math.sin(a)), 0, (float)(-80 * open * Math.cos(a)));
            }
            if (state == 1 && since > 8) {
               float s = 1 - ramp(since, 10, 23);
               p.size("bulb", s + 0.01F, s + 0.01F, s + 0.01F);
            }
         }
         case "sword" -> {
            float go = 2 * Math.max(0, since - GateS8Run.HANGS);
            p.move("sword", 0, 0, go).turn("sword", 0, 0, since < GateS8Run.HANGS ? 360 * (1 - ramp(since, 0, GateS8Run.HANGS - 1)) : go * 16);
            if (go > state) {
               p.hide("sword");
            }
         }
         case "fall" -> {
            float k = Math.min(1, since / 24), hop = since > 24 ? 0.5F * Math.max(0, sin((since - 24) * 0.5F)) * (1 - ramp(since, 24, 34)) : 0, up = ramp(since, 44, 66);
            p.move("hammer", 0, 34 * (1 - k * k * k) + hop + 40 * up * up, 0);
            float s = 0.35F + 0.65F * k;
            p.size("shadow", s, 1, s);
            if (since > 24) {
               p.hide("shadow").hide("rim");
            }
         }
         case "jaws" -> {
            // they stand up out of the ground, wait, and clap
            float up = ramp(since, 0, 9), shut = ramp(since, 20, 22), down = ramp(since, 40, 54);
            for (int d = -1; d <= 1; d += 2) {
               p.turn("jaw" + (d > 0 ? "L" : "R"), 0, 0, -d * (88 * (1 - up) + 88 * down) * 1.0F).move("jaw" + (d > 0 ? "L" : "R"), -d * 2.55F * shut * (1 - down), 0, 0);
            }
         }
         case "pane" -> {
            float up = ramp(since, 0, 8) * (1 - ramp(since, 38, 47)), open = 130 * ramp(since, 4, 14) * (1 - ramp(since, 32, 40));
            p.size("window", up + 0.01F, up + 0.01F, 1).turn("shutL", 0, open, 0).turn("shutR", 0, -open, 0);
            for (String b : new String[] {"shutL", "shutR"}) {
               p.size(b, up + 0.01F, up + 0.01F, 1);
            }
         }
         case "chunk" -> {
            for (int w = 0; w < 8; w++) {
               if (w != state) {
                  p.hide("w" + w);
               }
            }
            double a = Math.toRadians(22.5 + 45 * state);
            float fall = 0.035F * since * since, out = 0.08F * since;
            p.move("w" + state, out * (float)Math.sin(a), -0.15F - fall, out * (float)Math.cos(a)).turn("w" + state, (float)(0.5 * since * Math.cos(a)), 0, (float)(-0.5 * since * Math.sin(a)));
         }
         default -> {
         }
      }
   }

   private static void hall(DeepArt.Pose p, int gone) {
      for (int k : new int[] {1, 4, 7}) {
         if ((gone & 1 << k) != 0) {
            p.hide("far" + k);
         }
      }
      for (int i = 0; i < 5; i++) {
         if ((gone & 4) != 0) {
            p.hide("kite" + i);
         } else {
            p.move("kite" + i, 1.2F * sin(clock * 0.021F + i), 0.8F * sin(clock * 0.033F + i * 2), 0).turn("kite" + i, 14 + 5 * sin(clock * 0.05F + i), 8 * sin(clock * 0.03F + i), 9 * sin(clock * 0.041F + i * 2));
         }
      }
      float away = mood() == GateS8.DARK ? ramp(moodSince(), 20, 150) : mood() == GateS8.DAY ? 1 : 0;
      for (int i = 0; i < 9; i++) {
         if (away >= 1) {
            p.hide("drift" + i);
            continue;
         }
         p.move("drift" + i, 2 * sin(clock * 0.004F + i), 1.6F * sin(clock * 0.0061F + i * 2) - 90 * away * away, 2 * sin(clock * 0.0047F + i * 3)).turn("drift" + i, clock * (0.05F + 0.02F * (i % 3)), clock * 0.06F * (i % 2 == 0 ? 1 : -1), 0);
      }
   }

   private static void ring(DeepArt.Pose p, int state, float since) {
      for (int i = 0; i < 40; i++) {
         double a = Math.PI * 2 * (i + 0.5) / 40;
         float late = (float)(8 + 14 * (1 + Math.sin(a)) + 5 * rnd(i, 7)), t = state == 1 ? Math.max(0, since - late) : 0, sway = 0.5F * sin(clock * 0.006F + i * 0.5F);
         p.move("p" + i, sway * (float)Math.cos(a), sway * (float)Math.sin(a) - 0.03F * t * t, 0).turn("p" + i, 0.3F * t * (i % 2 == 0 ? 1 : -1), 0, 0.4F * t * (i % 3 - 1));
         if (t > 90) {
            p.hide("p" + i);
         }
      }
   }

   private static void door(DeepArt.Pose p, int state, float since) {
      float open = 0, shake = 0;
      boolean lit = false, bolt = false;
      if (state == GateS8Run.OPEN) {
         open = 112 * ramp(since, 0, 16);
         lit = true;
      } else if (state >= GateS8Run.PUSHED) {
         open = 112 * (1 - (state - GateS8Run.PUSHED) / 66.0F) + 7 * sin(since * 0.9F) * Math.max(0, 1 - since / 12);
         lit = true;
      } else if (state == GateS8Run.COMES) {
         open = 112 * ramp(since, 8, 20) * (1 - ramp(since, 46, 58));
         lit = true;
      } else if (state == GateS8Run.SINKS) {
         float fall = 0.035F * since * since;
         for (String b : new String[] {"frame", "leafL", "leafR", "bolt", "edge"}) {
            p.move(b, 0, -0.15F - fall, -0.08F * since);
            if (since > 80) {
               p.hide(b);
            }
         }
         p.hide("sheet").hide("bolt");
         return;
      } else if (state == GateS8Run.SLAMS) {
         // wide open once more, then shut for good
         open = since < 4 ? 40 * ramp(since, 0, 3) : 40 * (1 - ramp(since, 3, 5));
         shake = since < 16 ? 0.05F * sin(since * 2.4F) * (1 - since / 16) : 0;
         lit = since < 5;
      } else {
         bolt = state == GateS8Run.BOLTED;
         shake = bolt && since < 14 ? 0.06F * sin(since * 2.4F) * (1 - since / 14) : 0;
      }
      // they open away from the floor
      p.turn("leafL", 0, open, 0).turn("leafR", 0, -open, 0);
      if (shake != 0) {
         p.move("leafL", 0, 0, shake).move("leafR", 0, 0, shake);
      }
      if (!lit) {
         p.hide("sheet");
         if (state == GateS8Run.SLAMS || bolt) {
            p.hide("edge");
         }
      }
      if (bolt) {
         p.move("bolt", 0, 1.6F * (1 - ramp(since, 2, 7)), 0);
      } else {
         p.hide("bolt");
      }
   }

   /** 0: shut, with a line of day under it. 1: it opens. 2: it stands open. 10: hunters defend it, and it is only ajar. */
   private static void yours(DeepArt.Pose p, int state, float since) {
      float open = state == 1 ? 108 * ramp(since, 2, 30) : state == 2 ? 108 : state == 10 ? 26 + 2 * sin(clock * 0.05F) : 0;
      p.turn("leaf", 0, -open, 0);
      if (open < 1) {
         p.hide("day").hide("floor");
      } else {
         p.size("floor", 0.2F + 0.8F * Math.min(1, open / 100), 1, 0.3F + 0.7F * Math.min(1, open / 100));
      }
   }

   private static void rise(DeepArt.Pose p, float since) {
      for (int i = 0; i < 11; i++) {
         float t = since - 6 - 9 * i, k = ramp(t, 0, 42);
         if (t < 0 || t > 44) {
            p.hide("leaf" + i);
            continue;
         }
         p.move("leaf" + i, 9 * (1 - k) * (i % 2 == 0 ? 1 : -1), -34 * (1 - k) + 5 * hold(k, 0.55F, 0.8F, 0.85F, 1), 0).turn("leaf" + i, 540 * (1 - k), 200 * (1 - k), 0);
      }
   }

}
