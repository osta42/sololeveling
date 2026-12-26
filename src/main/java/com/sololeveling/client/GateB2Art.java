package com.sololeveling.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.sololeveling.FloorMob;
import com.sololeveling.FloorProp;
import com.sololeveling.GateB2;
import com.sololeveling.GateB2Crowd;
import com.sololeveling.GateB2Nine;
import com.sololeveling.GateB2Shapes;
import com.sololeveling.GateRoll;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import org.joml.Vector3f;

/** The Lantern Night as it is seen: a red night, two hundred lanterns that go out one by one, a mask that opens, and an ordinary morning. */
final class GateB2Art extends FloorArt {
   private static final List<List<GateB2Shapes.Lit>> DARK = List.of(GateB2.dark(0), GateB2.dark(1));
   /** For each doorkeeper on screen: how far his screen is up, and when that was last worked out. */
   private static final Map<FloorMob, float[]> SCREENS = new WeakHashMap<>();

   // ---------------------------------------------------------------- its air

   /** 0 in the night, 1 in the morning. */
   private static float dawn(float from, float to) {
      return mood() == GateB2.MORNING ? ramp(moodSince(), from, to) : 0.0F;
   }

   private static boolean red() {
      GateRoll.Roll roll = roll();
      return roll != null && roll.red();
   }

   private static final int[] NIGHT = {0x0A0A1A, 0x24142E, 0x6A2430, 0x1A1026, 0x08081A}, BLUE = {0x141C38, 0x2C3A5E, 0x6A6A8C, 0x2C3E70, 0x16224C}, DAY = {0x6A7A60, 0x9AA880, 0xFFD9A0, 0x9CC4E4, 0x5C96D0};

   @Override
   void sky(GateSky sky) {
      float first = dawn(70, 160), then = dawn(165, 250);
      int[] now = new int[5];
      for (int i = 0; i < 5; i++) {
         now[i] = GateSky.mix(GateSky.mix(NIGHT[i], BLUE[i], first), DAY[i], then);
      }
      sky.dome(now);
      if (first < 1) {
         sky.stars(500, GateSky.mix(0x90FFE8D0, 0x00FFE8D0, first), 0.35);
      }
      if (red()) {
         float set = dawn(40, 100);
         if (set < 1) {
            sky.disc(150, 34 - 40 * set, 7, 0xFFC83028, 15, 0x60E03020);
            sky.disc(148.6, 35 - 40 * set, 1.6, 0xFFA82420, 0, 0);
            sky.disc(152, 32 - 40 * set, 1.1, 0xFFB02822, 0, 0);
         }
      }
      if (then > 0) {
         sky.disc(180, 3 + 6 * then, 3.5, GateSky.mix(0x00FFF4D8, 0xFFFFF4D8, then), 14, GateSky.mix(0x00FFD090, 0x90FFD090, then));
         sky.bank(8, 11, 3, GateSky.mix(0x00FFE8C8, 0x50FFE8C8, then), 0.12, 5);
      }
      sky.bank(-14, 3, 5, GateSky.mix(0xE0140C18, 0xD0788C8C, then), 0, 3);
   }

   @Override
   int fog() {
      return GateSky.mix(GateSky.mix(red() ? 0x5A1820 : 0x4A1C28, 0x3C4668, dawn(70, 160)), 0xE8D2B0, dawn(165, 250)) & 0xFFFFFF;
   }

   @Override
   float fogNear() {
      return 80.0F;
   }

   @Override
   float fogFar() {
      return 250.0F;
   }

   @Override
   void light(float lit, float sky, Vector3f colours) {
      float first = dawn(20, 180), then = dawn(180, 250), low = 1 - 0.22F * first * (1 - then);
      float r = (0.56F + 0.72F * lit) * low, g = (0.40F + 0.62F * lit) * low, b = (0.46F + 0.50F * lit) * low;
      // when the lanterns are out what is left is blue
      r += (0.50F + 0.12F * lit - r) * first;
      g += (0.55F + 0.12F * lit - g) * first;
      b += (0.70F + 0.10F * lit - b) * first;
      colours.set(r + (0.95F - r) * then, g + (0.92F - g) * then, b + (0.86F - b) * then);
      if (mood() == GateB2.DIM || mood() == GateB2.BACK) {
         float k = mood() == GateB2.DIM ? ramp(moodSince(), 0, 12) : 1 - ramp(moodSince(), 0, 10);
         colours.mul(1 - 0.24F * k, 1 - 0.18F * k, 1 - 0.08F * k);
      }
   }

   // ---------------------------------------------------------------- who is here

   @Override
   void pose(FloorMob mob, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int act, float t, float walk, float step, float dying) {
      if (mob instanceof GateB2Crowd.Reveller) {
         GateB2Moves.reveller(p, act, t, age + mob.getId() * 17, walk, step, dying, mob.flag(GateB2Crowd.Reveller.SPLIT), mob.flag(GateB2Crowd.Reveller.PRESS), mob.flag(GateB2Crowd.Reveller.WEEPS));
      } else if (mob instanceof GateB2Crowd.Seller) {
         // the first to be thrown is the one whose bone is called L
         GateB2Moves.seller(p, act, t, age + mob.getId() * 17, walk, step, dying, mob.flag(GateB2Crowd.Seller.RIGHT), mob.flag(GateB2Crowd.Seller.LEFT), mob.flag(GateB2Crowd.Seller.BURSTS));
      } else if (mob instanceof GateB2Crowd.Tumbler) {
         GateB2Moves.tumbler(p, act, t, age + mob.getId() * 17, walk, step, dying, mob.flag(GateB2Crowd.Tumbler.HIGH));
      } else if (mob instanceof GateB2Crowd.Doorkeeper) {
         float[] seen = SCREENS.computeIfAbsent(mob, k -> new float[] {mob.flag(GateB2Crowd.Doorkeeper.UP) ? 1 : 0, age});
         float to = mob.flag(GateB2Crowd.Doorkeeper.UP) ? 1 : 0, by = Math.clamp((age - seen[1]) / 9.0F, 0.0F, 1.0F);
         seen[0] += Math.clamp(to - seen[0], -by, by);
         seen[1] = age;
         GateB2Moves.doorkeeper(p, act, t, age, walk, step, dying, ramp(seen[0], 0, 1), Math.clamp(5 - mob.form(), 0, 4), mob.flag(GateB2Crowd.Doorkeeper.FULL));
      } else if (mob instanceof GateB2Nine nine) {
         int[] cracks = new int[8];
         for (int i = 0; i < 8; i++) {
            cracks[i] = nine.cracks(i);
         }
         GateB2Moves.nine(p, new GateB2Moves.Nine(nine.phase(), nine.worn(), nine.how(), nine.flag(GateB2Nine.FULL), nine.flag(GateB2Nine.BARE), cracks), act, t, age, walk, step, dying);
      }
   }

   // ---------------------------------------------------------------- what stands here

   @Override
   void pose(FloorProp prop, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int state, float since) {
      float clock = prop.level().getGameTime() % 72000L + partial;
      switch (shape) {
         case "hall" -> hall(p, clock, state, since);
         case "greatmask" -> great(p, clock, state, since);
         case "shutter" -> shutter(p, state, since);
         case "string0", "string1", "string2" -> string(p, clock + (float)prop.getZ() * 7, state, since);
         case "cleat" -> {
            p.turn("tassel", 5 * sin(clock * 0.06F) + (state == 1 ? 60 * hold(since, 0, 2, 3, 30) * sin(since) : 0), 0, 4 * sin(clock * 0.05F));
            if (state == 1) {
               p.hide("rope");
            }
         }
         case "carp" -> carp(p, clock, state, since);
         case "bench" -> {
            for (int k = 0; k < 3; k++) {
               if (state < k + 1 || state >= 3 && since > 4) {
                  p.hide("crack" + k);
               }
            }
            if (state >= 3) {
               float k = ramp(since, 0, 9);
               p.move("maskL", 0.25F * k, -0.35F * k * k, -0.5F * k).turn("maskL", 60 * k, 0, 60 * k).move("maskR", 0.35F * k, -0.35F * k * k, 0.5F * k).turn("maskR", -70 * k, 0, 50 * k);
            }
         }
         case "closed" -> closed(p, clock, state, since);
         case "lamp" -> {
            p.turn("lantern", 0, 0, 3 * sin(clock * 0.05F));
            if (state <= 0) {
               p.hide("glimmer");
            } else {
               float k = (0.35F + 0.065F * state) * (0.96F + 0.04F * sin(clock * 0.4F) * sin(clock * 0.13F));
               p.size("glimmer", 1.0F, k, 1.0F);
            }
         }
         case "plate" -> p.turn("plate", 0, age * 46, 0);
         case "falsemask" -> {
            float k = ramp(age, 0, 4) * (state == 1 ? 1 - ramp(since, 0, 4) : 1);
            p.move("mask", 0, 0.08F * sin(clock * 0.2F), state == 1 ? 0.8F * ramp(since, 0, 3) : 0).size("mask", k + 0.001F, k + 0.001F, k + 0.001F);
         }
         case "fallen" -> {
            float gone = ramp(age, 250, 300);
            p.size("heap", 1 - 0.5F * gone, 1 - 0.999F * gone, 1 - 0.5F * gone).move("face", 0, -0.7F * gone, 0).size("face", 1.001F - gone, 1.001F - gone, 1.001F - gone);
         }
         case "folded" -> {
            float up = 1 - ramp(age, 0, 26);
            stack.translate(0.25F * sin(age * 0.2F) * up, 2.6F * up, 0);
         }
         case "umbrella" -> {
            float rise = 1 - ramp(age, 0, 40), end = state == 1 ? ramp(since, 40, 200) : 0;
            stack.translate(3 * sin(clock * 0.011F) * (1 - rise), -9 * rise + 0.5F * sin(clock * 0.04F) - 12.4F * end, 2 * sin(clock * 0.017F));
            p.turn("top", 7 * sin(clock * 0.03F), clock * 2.4F, 6 * sin(clock * 0.023F));
            GateB2Moves.ribs(p, 1 - 0.9F * end, 0);
            if (end >= 1) {
               p.hide("top");
            }
         }
         case "bigmask" -> {
            stack.translate(0, 1.25F, 0);
            if (state == 1) {
               p.turn("root", 0, 9 * sin(since * 2.3F), 7 * sin(since * 1.9F));
               stack.translate(0, 0, 0.35F * ramp(since, 0, 12));
            }
         }
         case "nine" -> GateB2Moves.robe(p, clock);
         default -> {
         }
      }
   }

   private static void hall(DeepArt.Pose p, float clock, int state, float since) {
      int arr = state & GateB2.OTHER;
      GateRoll.Roll roll = roll();
      boolean pulse = roll != null && roll.twist() == GateRoll.Twist.DARKNESS && (state & GateB2.ENDING) == 0;
      for (GateB2Shapes.Lit l : GateB2Shapes.lits()) {
         if ((l.stands() >> arr & 1) == 0) {
            p.hide(l.bone());
         }
      }
      for (GateB2Shapes.Lit l : GateB2Shapes.BODIES) {
         if ((l.stands() >> arr & 1) == 0) {
            p.hide(l.bone());
         }
      }
      float breath = (state & GateB2.BREATH) != 0 ? hold(since, 0, 26, 30, 36) * 24 - hold(since, 30, 38, 58, 78) * 30 : 0;
      for (int i = 0; i < GateB2Shapes.strings(); i++) {
         float near = i > 9 ? 1 : i > 6 ? 0.6F : 0.25F;
         p.turn("w" + i, (pulse ? 7 : 2.4F) * sin(clock * 0.045F + i * 1.3F) + breath * near, 0, 0);
         for (int k = 0; k < 7; k++) {
            p.turn("s" + i + "_" + k, 4 * sin(clock * 0.07F + i * 2 + k) + breath * near * 0.6F, 0, 4 * sin(clock * 0.06F + i + k * 1.9F));
         }
      }
      p.turn("cloths", 4 * sin(clock * 0.04F), 0, 0).turn("cloths2", 4 * sin(clock * 0.037F + 1), 0, 0);
      p.turn("gate", 0.4F * sin(clock * 0.03F), 0, 0);
      if ((state & GateB2.ENDING) != 0) {
         List<GateB2Shapes.Lit> dark = DARK.get(arr);
         for (int i = 0; i < dark.size(); i++) {
            if (since > GateB2.out(i, dark.size())) {
               p.mode(dark.get(i).bone(), 2);
            }
         }
         if (since > 60) {
            p.mode("market", 2).mode("gate", 2);
         }
         if (since > 170) {
            p.mode("hillLights", 2);
         }
         if (since < 170) {
            p.hide("morning");
         }
      } else {
         p.hide("morning");
         if (mood() == GateB2.DIM) {
            for (int i = 11; i < 16; i++) {
               for (int k = i & 1; k < 7; k += 2) {
                  p.mode("s" + i + "_" + k, 1);
               }
            }
         }
         if (pulse) {
            for (int i = 0; i < 16; i++) {
               float at = (clock + i * 3) % 80;
               for (int k = 0; k < 7; k++) {
                  if (at > 6) {
                     p.mode("s" + i + "_" + k, 1);
                  }
               }
            }
         }
      }
      // those that were let go: up for ever, and never any smaller; at the end they come down
      float down = (state & GateB2.ENDING) != 0 ? ramp(since, 120, 300) : 0;
      int gone = roll != null && roll.twist() == GateRoll.Twist.TIME_LIMIT ? (int)(6 * late(clock)) : 0;
      for (int b = 0; b < GateB2Shapes.skies(); b++) {
         float drift = clock * 0.0021F + b;
         p.move("sky" + b, 4 * sin(drift * 1.3F), 5 * sin(drift) - 125 * down, 4 * sin(drift * 0.9F + 1)).turn("sky" + b, 0, clock * 0.004F * (b % 2 == 0 ? 1 : -1), 0);
         if (b < gone || down > 0) {
            p.mode("sky" + b, down > 0 ? 1 : 2);
         }
         if (down >= 1) {
            p.hide("sky" + b);
         }
      }
   }

   private static float began = -1;

   /** How much of the seventeen minutes has gone since this gate was first seen here: only for the look of the sky. */
   private static float late(float clock) {
      if (began < 0 || clock < began || clock - began > 24000) {
         began = clock;
      }
      return Math.clamp((clock - began) / 20400.0F, 0.0F, 1.0F);
   }

   private static void great(DeepArt.Pose p, float clock, int state, float since) {
      float lids = state == GateB2.SLEEPS ? 1 : state == GateB2.SEES ? 1 - ramp(since, 0, 24) : 0, brow = 0, mouth = 0, cracked = 0, open = 0;
      switch (state) {
         case GateB2.SEES -> brow = 0.45F * ramp(since, 10, 26);
         case GateB2.BREATHES -> {
            brow = 0.45F + 0.75F * hold(since, 0, 22, 58, 66);
            mouth = hold(since, 27, 33, 58, 66);
         }
         case GateB2.CRACKS -> {
            lids = 0.5F;
            cracked = ramp(since, 0, 30);
         }
         case GateB2.OPENS -> {
            lids = 0.5F;
            cracked = 1;
            open = ramp(since, 0, 62);
         }
         default -> brow = 0.03F * sin(clock * 0.03F);
      }
      for (int e = -1; e <= 1; e += 2) {
         String n = e < 0 ? "L" : "R";
         p.move("lid" + n, 0, -0.75F * lids, 0.06F * lids).move("brow" + n, -e * 0.5F * brow, -1.1F * brow, 0).turn("brow" + n, 0, 0, e * 9 * brow);
         p.size("mouth" + n, 1 - 0.2F * mouth, 1 + 3.2F * mouth, 1).move("lip" + n, 0, 1.4F * mouth, 0).move("low" + n, 0, -2.2F * mouth, 0);
         // away from us, to the north, like the leaves of a gate
         p.turn("leaf" + n, 0, -e * 106 * open, 0);
         if (state >= GateB2.CRACKS) {
            p.mode("eye" + n, 2);
         }
      }
      if (cracked <= 0 || open > 0.12F) {
         p.hide("dawn");
      } else {
         p.size("dawn", 0.3F + 1.5F * cracked, cracked, 1);
      }
      for (int k = 0; k < 7; k++) {
         float up = Math.min(6.4F * ramp(since, 0, 44), 0.2F + k * 0.86F);
         if (state == GateB2.OPENS) {
            p.move("slat" + k, 0, up, 0);
            if (up >= k * 0.86F) {
               p.hide("slat" + k);
            }
         }
      }
   }

   private static void shutter(DeepArt.Pose p, int state, float since) {
      for (int k = 0; k < 5; k++) {
         float up = state == 0 ? 0 : state == 2 ? 9 : 4.4F * ramp(since, k * 5, k * 5 + 20);
         for (int j = 0; j < 6; j++) {
            float to = j * 4.0F / 6;
            if (up > to) {
               p.hide("r" + k + "_" + j);
            } else {
               p.move("r" + k + "_" + j, 0, up, 0);
            }
         }
      }
   }

   private static void string(DeepArt.Pose p, float clock, int state, float since) {
      float fall = 0, shake = 0, out = -1;
      if (state == 1) {
         shake = 9 * hold(since, 0, 4, 14, 20) * sin(since * 2.2F);
         float q = Math.clamp((since - 13) / 11.0F, 0.0F, 1.0F);
         fall = q * q;
         out = 24;
         if (since > 130) {
            p.move("wire", 0, -2 * ramp(since, 130, 160), 0);
         }
         if (since > 160) {
            p.hide("wire");
         }
      } else if (state == 3) {
         out = 0;
      }
      p.turn("wire", 2 * sin(clock * 0.05F) * (1 - fall) + shake, 0, 0).move("wire", 0, -9.4F * fall, 0).size("wire", 1, 1 - 0.55F * fall, 1);
      for (int k = 0; k < 13; k++) {
         p.turn("l" + k, 5 * sin(clock * 0.07F + k) * (1 - fall) + 60 * fall * (k % 2 == 0 ? 1 : -1), 0, 4 * sin(clock * 0.06F + k * 2) + 30 * fall * sin(k * 2.0F));
         if (out >= 0 && since > out + (k * 5 % 13) * 3) {
            p.mode("l" + k, 2);
         }
      }
   }

   private static void carp(DeepArt.Pose p, float clock, int state, float since) {
      for (int k = 1; k < 9; k++) {
         p.turn("seg" + k, 0, 1.7F * sin(clock * 0.05F - k * 0.6F), 0.7F * sin(clock * 0.04F - k * 0.5F));
      }
      p.turn("tail", 0, 12 * sin(clock * 0.05F - 6), 0).turn("finL", 7 * sin(clock * 0.06F), 0, 0).turn("finR", -7 * sin(clock * 0.06F), 0, 0);
      p.turn("head", 0, 2 * sin(clock * 0.05F), state == 2 ? 10 * hold(since, 0, 14, 40, 70) : 0);
      if (state == 1 && since > 130) {
         for (int k = 0; k < 9; k++) {
            if (since > 134 + k * 3) {
               p.mode("seg" + k, 2);
            }
         }
         p.mode("head", 2);
      }
   }

   private static void closed(DeepArt.Pose p, float clock, int state, float since) {
      boolean open = state > 3 || state == 3 && since > 64;
      if (state < 2 || open) {
         p.hide("slit");
      } else if (state == 2) {
         p.size("slit", ramp(since, 4, 9) + 0.001F, 1, 1);
      }
      if (state < 2) {
         p.hide("within");
      }
      if (state < 4) {
         p.hide("glint");
      }
      if (state < 5) {
         p.hide("sign");
      } else {
         float k = ramp(since, 0, 20);
         p.size("sign", k + 0.001F, k + 0.001F, k + 0.001F).turn("sign", 4 * sin(clock * 0.06F), 0, 3 * sin(clock * 0.05F));
      }
      for (int j = 0; j < 7; j++) {
         // by a hand's breadth, and then all the way
         float up = state < 3 ? 0 : state > 3 ? 9 : 0.4F * ramp(since, 24, 30) + 5 * ramp(since, 44, 64);
         if (up > j * 0.7F + 0.45F) {
            p.hide("sh" + j);
         } else {
            p.move("sh" + j, 0, Math.min(up, j * 0.7F), 0);
         }
      }
      p.turn("lid", state >= 4 ? -108 * (state == 4 ? ramp(since, 0, 9) : 1) : 0, 0, 0);
   }
}
