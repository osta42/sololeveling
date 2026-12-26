package com.sololeveling.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.sololeveling.FloorMob;
import com.sololeveling.FloorProp;
import com.sololeveling.GateE7;
import com.sololeveling.GateE7Beast;
import com.sololeveling.GateE7Blot;
import com.sololeveling.GateE7Shapes;
import net.minecraft.util.Mth;
import org.joml.Vector3f;

/** The Blank Page as it is seen: paper to the end of the world, then ink all over it, or colour. */
final class GateE7Art extends FloorArt {
   private static final double[][] BIRD = new double[GateE7Shapes.BIRDS][];

   GateE7Art() {
      for (int i = 0; i < BIRD.length; i++) {
         BIRD[i] = GateE7Shapes.bird(i);
      }
   }

   // ---------------------------------------------------------------- its air

   /** How far the ink has climbed up the sky. */
   private static float night() {
      if (mood() == GateE7.NIGHT) {
         return ramp(moodSince(), 4, 60);
      }
      return mood() == GateE7.DAY && roll() != null && roll().red() ? 1 - ramp(moodSince(), 0, 34) : 0;
   }

   private static float day() {
      return mood() == GateE7.DAY ? ramp(moodSince(), 10, 150) : 0;
   }

   private static final int[] WHITE = {0xEDE8DC, 0xF4F0E6, 0xF6F2E9, 0xF4F0E6, 0xEFEADF}, BLACK = {0xE4DFD4, 0xD0CCC4, 0x4A484C, 0x141318, 0x08080C}, BLUE = {0x9CC890, 0xD6EEF8, 0xBFE4FA, 0x7CC4F4, 0x4AA2E8};

   @Override
   void sky(GateSky sky) {
      float dark = night(), day = day();
      int[] now = new int[5];
      for (int i = 0; i < 5; i++) {
         // ink runs down from the top, colour comes up from the horizon
         float ink = Math.clamp(dark * 2.2F - (4 - i) * 0.3F, 0, 1), blue = Math.clamp(day * 2.2F - i * 0.3F, 0, 1);
         now[i] = GateSky.mix(GateSky.mix(WHITE[i], BLACK[i], ink), BLUE[i], blue);
      }
      sky.dome(now);
      if (dark > 0.05F) {
         // scratched into it with something sharp
         sky.stars(150, (int)(255 * dark) << 24 | 0xF6F2E9, 0.34);
      }
   }

   @Override
   int fog() {
      return GateSky.mix(GateSky.mix(0xF4F0E6, 0x8A878A, night()), 0xCFEAF8, day()) & 0xFFFFFF;
   }

   @Override
   float fogNear() {
      return 90.0F;
   }

   @Override
   float fogFar() {
      return 380.0F;
   }

   @Override
   void light(float lit, float sky, Vector3f colours) {
      float dark = night(), day = day();
      colours.set(1.0F - 0.16F * dark + 0.05F * day, 0.985F - 0.17F * dark + 0.03F * day, 0.95F - 0.13F * dark - 0.02F * day);
   }

   // ---------------------------------------------------------------- who is here

   @Override
   void pose(FloorMob mob, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int act, float t, float walk, float step, float dying) {
      float clock = age + mob.getId() * 17;
      if (mob instanceof GateE7Beast beast) {
         // asleep they are only drawings; the wet ones fill with ink as they get up
         boolean dry = beast.dry() || act == FloorMob.SLEEP || act == FloorMob.WAKE && t < 13;
         if (mob instanceof GateE7Beast.Scrawl) {
            GateE7Moves.kind(p, GateE7Shapes.SCRAWL, dry);
            GateE7Moves.scrawl(p, act, t, clock, walk, step, dying);
         } else if (mob instanceof GateE7Beast.Crosshatch) {
            GateE7Moves.kind(p, GateE7Shapes.CROSS, dry);
            GateE7Moves.crosshatch(p, act, t, clock, walk, step, dying);
         } else {
            GateE7Moves.kind(p, GateE7Shapes.BIRD, dry);
            GateE7Moves.nib(p, act, t, clock, walk, step, dying);
         }
      } else if (mob instanceof GateE7Blot) {
         GateE7Moves.blot(p, act, t, clock, walk, step, dying);
      }
   }

   // ---------------------------------------------------------------- the page and what is drawn on it

   @Override
   void pose(FloorProp prop, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int state, float since) {
      float clock = prop.level().getGameTime() % 72000L + partial;
      switch (shape) {
         case "hall" -> hall(p, clock, state, since);
         case "line" -> line(p, prop.getId() * 13 + clock, state, since);
         case "spill" -> spill(p, since);
         case "drop" -> drop(p, state, since);
         case "stop" -> {
            float falls = ramp(since, 6, 24);
            p.turn("lay", 4 + 84 * falls * falls + 5 * hold(since, 24, 27, 27, 33), 24 * falls, 0);
            float there = ramp(since, 58, 70) * (1 - ramp(since, 176, 190));
            if (there <= 0) {
               p.hide("dot");
            }
            p.size("dot", there, there, there);
         }
         case "child" -> {
            if (state == 0) {
               p.hide("balloon").turn("arm", 0, 0, 5 * sin(clock * 0.05F));
            } else {
               float k = state == 1 ? ramp(since, 0, 14) : 1, pop = state == 1 ? 0.25F * hold(since, 8, 12, 12, 18) : 0;
               p.size("balloon", k + pop, k + pop, k + pop).turn("balloon", 4 * sin(clock * 0.06F), 0, 7 * sin(clock * 0.045F));
               p.turn("arm", 0, 0, state == 2 ? 24 * sin(clock * 0.34F) : 5 * sin(clock * 0.05F));
               p.move("body", 0, state == 2 ? 0.12F * Math.abs(sin(clock * 0.34F)) : 0, 0);
            }
         }
         default -> {
         }
      }
   }

   private static void hall(DeepArt.Pose p, float clock, int state, float since) {
      int arrangement = state & 1;
      float t = (state & 2) != 0 ? since : -1;
      p.hide("a" + (1 - arrangement));
      for (int i = 0; i < 4; i++) {
         p.hide("pool" + (1 - arrangement) + "_" + i);
         double[] at = GateE7Shapes.pool(arrangement, i);
         if (t > GateE7.when(at[0], at[1])) {
            p.hide("pool" + arrangement + "_" + i);
         }
      }
      if (t > GateE7.when(12, -20)) {
         p.hide("runs");
      }
      if (t > GateE7.when(17, -20)) {
         p.hide("bottle");
      }
      for (int i = 0; i < 4; i++) {
         p.hide((t > 6 + i * 5 ? "lp" : "lc") + i);
      }
      // the hills take their colour one after another, the farthest first
      for (int ring = 0; ring < GateE7Shapes.RINGS; ring++) {
         for (int i = 0; i < GateE7Shapes.PIECES; i++) {
            boolean done = t > 4 + (GateE7Shapes.RINGS - 1 - ring) * 14 + i * 7 % GateE7Shapes.PIECES * 2;
            p.hide((done ? "hp" : "hc") + ring + "_" + i);
         }
      }
      p.hide(t > 118 ? "guides" : "whole");
      if (t < 60) {
         p.hide("sun");
      } else {
         float k = ramp(t, 60, 90);
         p.size("sun", k, k, k);
         // it moves over: the tower somebody only thought of is going to stand where it was drawn
         float over = ramp(t, 78, 126);
         p.move("suns", -40 * over, 5 * over, 0);
      }
      for (int i = 0; i < GateE7Shapes.CLOUDS; i++) {
         p.move("cloud" + i, 3 * sin(clock * 0.004F + i * 2), 0.8F * sin(clock * 0.011F + i), 0);
      }
      for (int i = 0; i < BIRD.length; i++) {
         float a = clock * 0.012F + i, x = 9 * sin(a) + 3 * sin(a * 2.3F), y = 1.6F * sin(a * 1.7F), z = 5 * Mth.cos(a), flap = 26 * sin(clock * 0.24F + i * 1.7F) * (0.45F + 0.55F * sin(clock * 0.02F + i * 3));
         p.move("bird" + i + "L", x, y, z).turn("bird" + i + "L", 0, 0, -flap).move("bird" + i + "R", x, y, z).turn("bird" + i + "R", 0, 0, flap);
      }
   }

   private static void line(DeepArt.Pose p, float clock, int state, float since) {
      if (state != 3) {
         for (int i = 0; i < GateE7Shapes.FLAKES; i++) {
            p.hide("flake" + i);
         }
      }
      if (state == 0) {
         p.hide("dry");
         float up = ramp(since, 0, 7), over = 0.12F * hold(since, 4, 7, 8, 14);
         p.size("wet", 0.6F + 0.4F * up, Math.max(0.02F, up + over), 1.15F - 0.15F * up);
         runs(p, clock);
      } else if (state == 1) {
         p.hide("wet");
         float pop = 0.05F * hold(since, 0, 2, 2, 9);
         p.size("dry", 1 + pop, 1 + pop, 1 + 3 * pop);
      } else if (state == 2) {
         p.hide("dry");
         float down = ramp(since, 0, 9), gone = 1 - ramp(since, 15, 26);
         p.size("wet", (1 + 0.7F * down) * Math.max(0.02F, gone), Math.max(0.02F, 1 - 0.97F * down * down), (1 + 1.9F * down) * Math.max(0.02F, gone));
         runs(p, clock);
      } else {
         p.hide("wet").hide("dry");
         for (int i = 0; i < GateE7Shapes.FLAKES; i++) {
            float high = GateE7Shapes.flake(i), falls = Math.max(0, since - i % 3 * 2), y = Math.min(high, 0.016F * falls * falls), lies = y >= high ? 1 : y / high, gone = 1 - ramp(since, 22, 34);
            p.move("flake" + i, 0.5F * lies * sin(i * 2.1F), -y + 0.05F, 0.7F * lies * sin(i * 3.7F + 1)).turn("flake" + i, 88 * lies, 60 * lies * sin(i), 0).size("flake" + i, gone, gone, 1);
         }
      }
   }

   private static void runs(DeepArt.Pose p, float clock) {
      for (int k = 0; k < 5; k++) {
         p.move("run" + k + "a", 0, 0.45F - (clock * 0.018F + k * 0.37F) % 1.0F, 0).move("run" + k + "b", 0, 0.45F - (clock * 0.015F + k * 0.61F) % 1.0F, 0);
      }
   }

   /** The wave: its pieces stand in a ring that opens over the floor, and the film behind it is drawn back into the Blot. */
   private static void spill(DeepArt.Pose p, float since) {
      float far = (float)GateE7Blot.FAR, r = Math.min(far, since * (float)GateE7Blot.PACE), runs = far / (float)GateE7Blot.PACE;
      float high = ramp(since, 0, 4) * (1 - ramp(since, runs - 3, runs + 7));
      for (int i = 0; i < GateE7Shapes.WAVE; i++) {
         if (high <= 0.01F) {
            p.hide("w" + i);
            continue;
         }
         float a = 6.2832F * i / GateE7Shapes.WAVE, q = r + 0.25F * sin(i * 2.4F);
         p.move("w" + i, q * sin(a), 0, q * Mth.cos(a)).turn("w" + i, 0, a * Mth.RAD_TO_DEG, 0).size("w" + i, 0.3F + 6.2832F * r / GateE7Shapes.WAVE, high * (1.45F + 0.2F * sin(since * 0.7F + i * 1.9F)), 1);
      }
      float film = Math.max(0.02F, r * (1 - ramp(since, 28, 66)));
      p.size("film", film, since > 66 ? 0.1F : 1, film);
   }

   private static void drop(DeepArt.Pose p, int falls, float since) {
      float left = 1 - Math.min(1, since / Math.max(1, falls)), lies = since - falls;
      if (lies < 0) {
         p.hide("splash");
         p.move("drop", 0, 12 * left * (1.6F - 0.6F * left), -5 * left).size("drop", 1, 1.25F, 1);
         return;
      }
      p.hide("drop");
      float k = ramp(lies, 0, 3) * (1 - ramp(lies, 18, 30));
      p.size("splash", k, 1, k);
   }
}
