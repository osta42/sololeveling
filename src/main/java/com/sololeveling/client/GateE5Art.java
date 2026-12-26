package com.sololeveling.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.sololeveling.FloorMob;
import com.sololeveling.FloorProp;
import com.sololeveling.GateE5;
import com.sololeveling.GateE5Hung;
import com.sololeveling.GateE5Mother;
import com.sololeveling.GateE5Shapes;
import java.util.Map;
import java.util.WeakHashMap;
import org.joml.Vector3f;

/** The Puppet Cart as it is seen: a night made of paper on strings, a curtain, and behind the paper a real sky. */
final class GateE5Art extends FloorArt {
   /** How low she hangs, eased: for each of them on screen, how far, and when that was last worked out. */
   private static final Map<FloorMob, float[]> LOW = new WeakHashMap<>();

   // ---------------------------------------------------------------- its air

   private static float end(float from, float to) {
      return mood() == GateE5.CLOSING ? ramp(moodSince(), from, to) : 0.0F;
   }

   private static float encore() {
      return mood() == GateE5.ENCORE ? ramp(moodSince(), 0, 40) : 0.0F;
   }

   private static final int[] NIGHT = {0x0A1424, 0x16304A, 0x2F5A78, 0x1A3862, 0x0C1C40}, LOWER = {0x100C22, 0x241A40, 0x4A2E60, 0x2A2050, 0x120E30}, GREY = {0x26303C, 0x506070, 0xA8B0B4, 0x5C7494, 0x283C62};

   @Override
   void sky(GateSky sky) {
      float real = end(0, 70), grey = end(80, 180), low = encore();
      int[] now = new int[5];
      for (int i = 0; i < 5; i++) {
         now[i] = GateSky.mix(GateSky.mix(NIGHT[i], LOWER[i], low), GREY[i], grey);
      }
      sky.dome(now);
      // before the end the only stars are of paper
      if (real > 0) {
         sky.stars(1400, GateSky.mix(GateSky.mix(0x00E8F0FF, 0xE0E8F0FF, real), 0x30E8F0FF, grey), 0.34);
      }
      if (grey > 0) {
         sky.disc(-90, -3, 3, 0x00FFE8C0, 40, GateSky.mix(0x00FFD8A0, 0x70FFD8A0, grey));
      }
      sky.bank(-20, 5, 4, GateSky.mix(0xF00E2230, 0xF0303E46, grey), 0, 4);
      sky.bank(-20, 2, 3, GateSky.mix(0xFF0A1A24, 0xFF24302F, grey), 0, 9);
   }

   @Override
   int fog() {
      return GateSky.mix(GateSky.mix(0x254A66, 0x3A2650, encore()), 0x98A2A8, end(80, 180)) & 0xFFFFFF;
   }

   @Override
   float fogNear() {
      return 34.0F;
   }

   @Override
   float fogFar() {
      return 130.0F;
   }

   @Override
   void light(float lit, float sky, Vector3f colours) {
      float out = end(76, 160), grey = end(110, 180), low = encore();
      float lamp = lit * (1 - 0.75F * out) * (1 - 0.25F * low);
      colours.set(0.42F + 0.78F * lamp + 0.16F * grey + 0.08F * low, 0.50F + 0.58F * lamp + 0.14F * grey - 0.08F * low, 0.68F + 0.30F * lamp + 0.06F * grey);
   }

   // ---------------------------------------------------------------- who is here

   @Override
   void pose(FloorMob mob, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int act, float t, float walk, float step, float dying) {
      float clock = age + mob.getId() * 17;
      if (mob instanceof GateE5Hung.Caper) {
         GateE5Moves.caper(p, act, t, clock, walk, step, dying, mob.flag(GateE5Hung.CUT), mob.flag(GateE5Hung.SITS), age);
      } else if (mob instanceof GateE5Hung.Major major) {
         GateE5Moves.major(p, act, t, clock, walk, step, dying, mob.flag(GateE5Hung.CUT), mob.flag(GateE5Hung.SITS), age, major.guards());
      } else if (mob instanceof GateE5Mother) {
         float[] seen = LOW.computeIfAbsent(mob, k -> new float[]{0, age});
         float by = Math.clamp((age - seen[1]) / 9.0F, 0.0F, 1.0F);
         seen[0] += Math.clamp((mob.flag(GateE5Mother.LOW) ? 1 : 0) - seen[0], -by, by);
         seen[1] = age;
         boolean[] cut = new boolean[4];
         for (int i = 0; i < 4; i++) {
            cut[i] = mob.flag(i);
         }
         GateE5Moves.mother(p, act, t, clock, walk, step, dying, ramp(seen[0], 0, 1), cut, mob.flag(GateE5Mother.STUCK), mob.flag(GateE5Mother.HOLDS));
      }
   }

   // ---------------------------------------------------------------- what stands and hangs here

   @Override
   void pose(FloorProp prop, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int state, float since) {
      thing(p, shape, prop.level().getGameTime() % 72000L + partial, age, state, since, mood() == GateE5.ENCORE);
   }

   static void thing(DeepArt.Pose p, String shape, float clock, float age, int state, float since, boolean encore) {
      switch (shape) {
         case "hall" -> hall(p, clock, state, since, encore);
         case "curtain" -> curtain(p, clock, state, since);
         case "bag", "whale", "lamp" -> weight(p, shape, clock, state, since);
         case "cord" -> {
            float in = ramp(age, 0, 8);
            p.size("warn", in, 1, state == 0 ? 0.7F + 0.6F * Math.abs(sin(age * 0.4F)) : 1);
            if (state != 0) {
               p.hide("warn");
            }
            if (state == 0) {
               p.hide("taut");
            } else if (state == 1) {
               p.move("taut", 0, 0.05F * sin(since * 2.4F) * (1 - ramp(since, 0, 26)), 0);
            } else {
               float gone = ramp(since, 0, 10);
               p.size("taut", 1 - gone, 1, 1).move("taut", 0, 0.8F * sin(gone * 3.1F), 0);
            }
         }
         case "bead" -> {
            float beat = 1 + 0.14F * sin(clock * 0.3F);
            p.size("bead", beat, beat, beat).turn("bead", 0, clock * 6, 0);
         }
         case "noose" -> {
            if (state == 0) {
               p.move("loop", 0, 9 * (1 - ramp(age, 0, 12)), 0).turn("loop", 0, age * 4, 0);
            } else {
               p.move("loop", 0, 22 * ramp(since, 0, 11) + 0.6F, 0).size("loop", 0.45F, 1, 0.45F);
            }
         }
         case "leash" -> {
            if (state == 0) {
               p.turn("leash", 0, 8 * sin(clock * 0.2F), 5 * sin(clock * 0.31F));
            } else {
               p.move("leash", 0, 16 * ramp(since, 0, 10), 0);
            }
         }
         case "child" -> child(p, clock, state, since);
         default -> {
            if (shape.startsWith("line")) {
               line(p, GateE5.span(shape.charAt(4) - '0'), clock, state, since);
            }
         }
      }
   }

   private static void hall(DeepArt.Pose p, float clock, int state, float since, boolean encore) {
      boolean over = state % 10 == 1;
      float t = over ? since : 0;
      if (state / 10 == 0) {
         p.hide("washing");
      }
      p.hide(encore ? "smile" : "frown");
      p.turn("cross", 0.8F * sin(clock * 0.013F), 2.5F * sin(clock * 0.009F), 0.8F * sin(clock * 0.011F));
      p.turn("moon", 0, 5 * sin(clock * 0.012F), 1.2F * sin(clock * 0.017F));
      for (int i = 0; i < GateE5Shapes.STARS; i++) {
         p.turn("star" + i, 0, 26 * sin(clock * 0.02F + i * 1.7F), 1.5F * sin(clock * 0.024F + i));
      }
      for (int i = 0; i < GateE5Shapes.CLOUDS; i++) {
         p.move("cloud" + i, 0.7F * sin(clock * 0.008F + i * 2), 0.15F * sin(clock * 0.02F + i), 0);
      }
      for (int i = 0; i < 4; i++) {
         p.turn("board" + i, 0.7F * sin(clock * 0.021F + i), 3 * sin(clock * 0.015F + i * 2), 0);
      }
      p.turn("cloth", 0.5F * sin(clock * 0.03F), 0, 0);
      if (!over) {
         return;
      }
      // all that hung is let down behind the wood
      p.turn("cross", -8 * ramp(t, 10, 60), 14 * ramp(t, 10, 120), 12 * ramp(t, 10, 60)).move("cross", 0, -46 * ramp(t, 50, 140), -17 * ramp(t, 14, 74));
      sinks(p, "moon", t, 44, 128, 36);
      for (int i = 0; i < GateE5Shapes.STARS; i++) {
         sinks(p, "star" + i, t, 30 + i * 13 % 40, 100 + i * 13 % 40, 40);
         if (t < 140) {
            // back over the wood first, so that none comes down before the curtain
            p.move("star" + i, 0, 0, -22 * ramp(t, 8, 62 + i * 13 % 40));
         }
      }
      for (int i = 0; i < GateE5Shapes.CLOUDS; i++) {
         sinks(p, "cloud" + i, t, 40 + i * 6, 124 + i * 5, 36);
      }
      for (int i = 0; i < 4; i++) {
         sinks(p, "board" + i, t, 54 + i * 6, 122 + i * 6, 15);
      }
      if (t > 141) {
         p.hide("cross");
      }
      // and the lamps go out: along the stage first, then over the arch
      for (int i = 0; i < GateE5Shapes.FEET; i++) {
         if (t > GateE5.LAMPS + 4 * i) {
            p.mode("foot" + i, 1);
         }
      }
      for (int i = 0; i < GateE5Shapes.ARCH; i++) {
         if (t > GateE5.LAMPS + 4 * (GateE5Shapes.FEET + i)) {
            p.mode("arch" + i, 1);
         }
      }
   }

   private static void sinks(DeepArt.Pose p, String bone, float t, float from, float to, float far) {
      if (t >= to) {
         p.hide(bone);
      } else {
         p.move(bone, 0, -far * ramp(t, from, to), 0);
      }
   }

   private static void curtain(DeepArt.Pose p, float clock, int state, float since) {
      float open = state == 0 ? 0 : state == 1 ? ramp(since, 0, 50) : 1 - ramp(since, 0, 62);
      for (int side = -1; side <= 1; side += 2) {
         for (int k = 0; k < GateE5Shapes.PLEATS; k++) {
            String bone = (side < 0 ? "left" : "right") + k;
            float shut = 0.48F + k * 0.955F, apart = 8.5F - (GateE5Shapes.PLEATS - 1 - k) * 0.27F, wide = 1 - 0.62F * open;
            float moving = open > 0 && open < 1 ? 1 : 0.25F;
            p.move(bone, side * (apart - shut) * open, 0, 0.05F * moving * sin(clock * 0.11F + k * 0.9F)).size(bone, wide, 1, 1 + 0.9F * open);
            p.turn(bone, 0, 0, side * 1.6F * moving * sin(clock * 0.09F + k * 0.5F));
         }
      }
   }

   private static void weight(DeepArt.Pose p, String shape, float clock, int state, float since) {
      float high = GateE5.HIGH, up = switch (state) {
         case 0 -> high;
         case 1 -> high * Math.max(0, 1 - (since / GateE5.FALLS) * (since / GateE5.FALLS));
         case 2 -> 0;
         case 3 -> high * ramp(since, 8, GateE5.RISES);
         default -> high * (1 - ramp(since, 20, 84));
      };
      p.move("all", 0, up, 0);
      float rope = (19 + high - up) / 19;
      switch (state) {
         case 0 -> p.turn("all", 0, 14 * sin(clock * 0.013F), 1.6F * sin(clock * 0.04F));
         case 1 -> p.size("rope", 1, Math.max(0.02F, 0.5F - since * 0.045F), 1).turn("all", 0, 0, since * 0.8F);
         case 2 -> {
            float bounce = since < 9 ? 0.25F * sin(since / 9 * 3.1416F) : 0;
            p.hide("rope").move("all", 0, bounce, 0).turn("all", 0, 0, shape.equals("whale") ? 14 : 8);
         }
         case 3 -> p.size("rope", 1, rope * Math.max(0.02F, ramp(since, 0, 7)), 1).turn("all", 0, 0, 8 * (1 - ramp(since, 8, 16)));
         default -> {
            p.size("rope", 1, rope, 1);
            if (since > 100) {
               p.hide("rope");
            } else if (since > 84) {
               p.move("rope", 0, 30 * ramp(since, 84, 100), 0);
            }
         }
      }
   }

   private static void line(DeepArt.Pose p, double[] span, float clock, int state, float since) {
      p.turn("ribbon", 0, 0, 9 * sin(clock * 0.09F));
      float gone = switch (state) {
         case 0, 1 -> 0;
         case 2 -> ramp(since, 0, 9);
         case 3 -> 1 - ramp(since, 4, 26);
         default -> ramp(since, 0, 30);
      };
      if (state == 1) {
         float beat = 1.7F + 0.5F * sin(clock * 0.5F);
         p.size("cord", beat, 1, beat);
      }
      if (gone >= 0.99F) {
         p.hide("cord");
      } else if (gone > 0) {
         // it is drawn away upwards
         float left = 1 - gone;
         p.size("cord", left, left, left).move("cord", (float)span[0] * gone, (float)(span[1] - 0.6) * gone, (float)span[2] * gone);
      }
   }

   private static void child(DeepArt.Pose p, float clock, int state, float since) {
      float up = state == 0 ? 0 : ramp(since, 0, 14), wave = state == 0 ? 0 : hold(since, 16, 24, 76, 90);
      p.turn("head", 26 * (1 - up) + 2 * sin(clock * 0.03F), 8 * up * sin(clock * 0.04F), 6 * up);
      p.turn("shinL", 9 * sin(clock * 0.07F), 0, 0).turn("shinR", 9 * sin(clock * 0.07F + 2), 0, 0);
      p.turn("armR", -118 * wave, 0, 18 * wave).turn("foreR", 24 * wave, 0, wave * 30 * sin(since * 0.42F));
   }
}
