package com.sololeveling.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.sololeveling.FloorMob;
import com.sololeveling.FloorProp;
import com.sololeveling.GateA2;
import com.sololeveling.GateA2Mobs;
import com.sololeveling.GateA2Orrin;
import com.sololeveling.GateRoll;
import org.joml.Vector3f;

/**
 * The Held Blossom's air and how its things move: petals that breathe but do not fall, a sun that does not go down, and
 * then, in the ending, all of it at once. How its gardeners move is in {@link GateA2Moves}.
 */
final class GateA2Art extends FloorArt {
   private static final int[] EVENING = {0xB98FC0, 0xDCA8B8, 0xFFCBB0, 0xE8A4C4, 0x6C7CC4}, GOLD = {0x9A7088, 0xD88C78, 0xFFC070, 0xD88C9C, 0x4C5CA0}, NIGHT = {0x141A34, 0x283458, 0x50608C, 0x263462, 0x0E1430},
      CRIMSON = {0x5A2838, 0x9A3C48, 0xE07858, 0xA03850, 0x3C2450}, VIOLET = {0x483060, 0x784C88, 0xC07C98, 0x80489C, 0x2C2860};

   private static boolean red() {
      GateRoll.Roll roll = roll();
      return roll != null && roll.red();
   }

   /** Ticks of the ending, or -1 before it. */
   private static float ending() {
      return mood() == GateA2.ENDING ? moodSince() : -1.0F;
   }

   /** Under a time limit: from 0 to 1 how far the sun has gone. */
   private static float sunk() {
      return mood() == GateA2.SINKING ? Math.min(1.0F, moodSince() / (20.0F * 60 * 19)) : 0.0F;
   }

   /** From 0, the held evening, to 1, a blue summer night. */
   private static float night() {
      float t = ending();
      return t < 0 ? 0.0F : ramp(t, 170, 275);
   }

   // ---------------------------------------------------------------- creatures

   @Override
   void pose(FloorMob mob, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int act, float t, float walk, float step, float dying) {
      switch (shape) {
         case "orrin" -> {
            int phase = mob.form();
            boolean home = act == GateA2Moves.TURN && phase == 2 && mob instanceof GateA2Orrin orrin && !orrin.begun() && roll() != null && roll().clear() == GateRoll.Clear.HUNT;
            if (dying > 0) {
               float at = dying * mob.deathLasts();
               GateA2Moves.orrin(p, age, GateA2Moves.FALLEN, at, phase, red(), 0, 0, ramp(at, 56, 70));
            } else if (home && ((GateA2Orrin)mob).tends()) {
               GateA2Moves.orrin(p, age, GateA2Moves.TEND, t, 1, red(), 0, 0, 0);
            } else if (home) {
               GateA2Moves.orrin(p, age, GateA2Moves.WALK, t, 1, red(), 0.6F, age * 0.05F, 0);
            } else {
               boolean steps = act == GateA2Moves.WALK || act == GateA2Moves.SKY;
               GateA2Moves.orrin(p, age, act, t, phase, red(), steps ? 0.7F : act == REST ? walk : 0, steps ? age * 0.055F : step, 0);
            }
         }
         case "grafter" -> GateA2Moves.grafter(p, age, act, mob instanceof GateA2Mobs.Grafter one && act == GateA2Moves.TWO && one.later() ? Math.max(0, t - 12) : t, walk, step, dying);
         case "koi" -> GateA2Moves.koi(p, age, act, t, walk, dying);
         case "ewer" -> GateA2Moves.ewer(p, age, act, t, walk, step, dying);
         case "topiary" -> GateA2Moves.topiary(p, age, act, t, act == GateA2Moves.CHARGE && t > 34 ? 1 : walk, step, dying, mob instanceof GateA2Mobs.Topiary boar && boar.bare(), act == GateA2Moves.CHARGE && t > 34);
         case "espalier" -> GateA2Moves.espalier(p, age, act, t, walk, step, dying);
         default -> {
         }
      }
   }

   private static final int REST = GateA2Moves.REST;

   // ---------------------------------------------------------------- things

   @Override
   void pose(FloorProp prop, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int state, float since) {
      switch (shape) {
         case "hall" -> hall(p, age, state, ending());
         case "petals", "petalsred" -> petals(p, age, state, since);
         case "roads0", "roads1" -> roads(p, age, state, since);
         case "west", "east", "south" -> piece(p, shape, age, state, since);
         case "drift", "driftred", "driftglow" -> drift(p, age, state, since);
         case "pad" -> {
            float in = Math.min(1, since / 3), out = ramp(since, 22, 34);
            for (int i = 0; i < 3; i++) {
               float a = i * 2.1F, far = (1 - in) * 0.8F + out * 1.1F;
               p.move("pad" + i, far * sin(a), -0.5F * out, far * sin(a + 1.57F)).size("pad" + i, in * (1 - out), 1, in * (1 - out));
            }
         }
         case "row" -> {
            // the petals come in from where they hung and stand in line
            for (int i = 0; i < 8; i++) {
               float k = ramp(since, 1 + i * 0.7F, 7 + i * 0.7F);
               p.move("row" + i, (1 - k) * (i % 2 == 0 ? 0.9F : -0.9F), (1 - k) * 0.8F, 0).size("row" + i, 1, Math.max(0.02F, k), 1);
            }
         }
         case "bough" -> {
            float d = Math.min(1, since / 26.0F);
            p.move("bough", 0, 24 * (1 - d * d), 0).turn("bough", 60 * (1 - d), 0, 34 * (1 - d));
         }
         case "sapling" -> sapling(p, age, state, since);
         case "landed" -> p.turn("landed", 0, 0, 1.2F * sin(age * 0.03F));
         case "youngtree" -> {
            float k = ramp(since, 0, 46), back = 1 + 0.08F * sin(k * 3.14F);
            p.size("tree", k * back, k * back, k * back).turn("tree", 0.8F * sin(age * 0.03F), 0, 0.8F * sin(age * 0.023F));
         }
         case "stake" -> p.size("stake", 1, Math.max(0.05F, Math.min(1, since / 5)), 1);
         case "shears" -> shears(p, state, since);
         case "shoot" -> {
            float k = ramp(since, 0, 18) * (1 - ramp(age, 146, 160));
            p.size("shoot", k, k, k).turn("shoot", 0, 0, 4 * sin(age * 0.08F));
         }
         // before the way is open he stands at the great tree and prunes
         case "orrin" -> GateA2Moves.orrin(p, age, GateA2Moves.TEND, state == 0 ? 0 : Math.min(since, 79), 1, red(), 0, 0, 0);
         default -> {
         }
      }
   }

   private static void hall(DeepArt.Pose p, float age, int cuts, float t) {
      for (int piece = 0; piece < 3; piece++) {
         if ((cuts & 1 << piece) != 0) {
            // these go with their ground
            p.hide("arch" + piece);
         }
      }
      if (t < 0) {
         return;
      }
      // the blossom that hung before the crown lets go, and behind it the leaves show
      for (int i = 0; i < 18; i++) {
         float k = ramp(t, 100 + i * 3, 190 + i * 3), sway = ramp(t, 60, 110) * sin(age * 0.045F + i);
         if (k >= 1) {
            p.hide("crown" + i).hide("strings" + i);
         } else {
            p.size("crown" + i, 1 - 0.25F * k, 1 - 0.25F * k, 1 - 0.25F * k).move("crown" + i, 0, 1.5F * k, 0);
            p.size("strings" + i, 1 - 0.6F * k, 1 - k, 1 - 0.6F * k).turn("strings" + i, 3 * sway, 0, 3 * sway);
         }
      }
      // the water lets go, from the top
      for (int i = 0; i < 6; i++) {
         String bone = i == 5 ? "still" : "fall" + i;
         float k = ramp(t, 140, 156 + i), run = t < 140 ? 0 : (t - 140) * 0.9F % 1.0F;
         if (i < 5) {
            p.size(bone, 1 + 0.12F * k, 1 + 1.5F * k, 1).move(bone, 0, -run * 0.6F * k, 0);
         } else {
            p.move(bone, 0.04F * k * sin(age * 0.9F), -0.12F * run * k, 0);
         }
      }
   }

   private static final float[] BANDS = {1.1F, 1.9F, 2.8F, 3.9F, 5.2F, 6.8F, 8.8F, 11.2F, 14.2F, 18, 23, 30};

   private static void petals(DeepArt.Pose p, float age, int state, float since) {
      float hand = state == 1 ? 0.28F * ramp(since, 0, 26) : state == 2 ? 0.0F : 0.0F;
      for (int i = 0; i < BANDS.length; i++) {
         float breath = 0.05F * sin(age * 0.035F + i * 0.9F);
         if (state < 2) {
            p.move("p" + i, 0, breath - hand, 0);
            continue;
         }
         // each band comes down by its own height, the lowest first; the ground takes them, and drawn ones make way for real ones
         float t = since - i * 5, fall = Math.max(0, t) * 0.055F + 0.0009F * Math.max(0, t) * Math.max(0, t), most = BANDS[i] + 0.2F;
         if (fall >= most + 0.6F) {
            p.hide("p" + i);
         } else {
            float loose = Math.min(1, Math.max(0, t) / 20);
            p.move("p" + i, 0.35F * loose * sin(age * 0.06F + i), breath * (1 - loose) - fall, 0.3F * loose * sin(age * 0.047F + i * 2));
         }
      }
      float t = state == 2 ? since : 0;
      if (t > 210) {
         p.hide("void");
      } else {
         p.move("void", 0.5F * Math.min(1, t / 20) * sin(age * 0.05F), 0.05F * sin(age * 0.03F) - hand - t * 0.13F, 0);
      }
      float lies = ramp(t, 18, 60);
      if (lies <= 0) {
         p.hide("sheet");
      } else {
         p.size("sheet", 1, lies, 1).move("sheet", 0, 0.5F * (1 - lies), 0);
      }
   }

   private static void roads(DeepArt.Pose p, float age, int state, float since) {
      int on = state & 7, fresh = state >> 4;
      for (int i = 0; i < 6; i++) {
         p.move("road" + i, 0, 0.02F * sin(age * 0.03F + i), 0);
         if ((on & 1) == 0) {
            p.hide("last" + i);
         } else if ((fresh & 1) != 0 && since < 64) {
            // petals stream in and lie down
            float k = ramp(since, 4, 60);
            p.move("last" + i, 3 * (1 - k) * sin(k * 5 + i), 4 * (1 - k), 0).size("last" + i, 0.3F + 0.7F * k, k, 0.3F + 0.7F * k);
         }
      }
      for (int side = 0; side < 2; side++) {
         boolean there = (on & 2 << side) != 0, now = (fresh & 2 << side) != 0;
         for (int i = 0; i < 6; i++) {
            String bone = (side == 0 ? "westroad" : "eastroad") + i;
            float k = !there ? 0 : now ? ramp(since, 10 + i * 3, 18 + i * 3) : 1;
            if (k <= 0) {
               p.hide(bone);
            } else {
               p.move(bone, 0, 1.6F * (1 - k), 0).size(bone, 1, Math.max(0.05F, k), 1);
            }
         }
      }
   }

   /** Cut loose, it tilts and drifts; in the ending it comes home. */
   private static void piece(DeepArt.Pose p, String shape, float age, int state, float since) {
      float k = state == 0 ? ramp(since, 2, 112) : 1 - ramp(since, 0, 52), tilt = state == 0 ? ramp(since, 2, 26) : 1 - ramp(since, 20, 52);
      float rock = 0.8F * sin(age * 0.021F) * k;
      switch (shape) {
         case "west" -> p.move("piece", -8 * k, -18 * k * k + 0.25F * rock, -10 * k).turn("piece", 3 * tilt, 0, 8 * tilt + rock);
         case "east" -> p.move("piece", 8 * k, -18 * k * k + 0.25F * rock, -10 * k).turn("piece", 3 * tilt, 0, -8 * tilt + rock);
         default -> p.move("piece", 0, -18 * k * k + 0.25F * rock, 10 * k).turn("piece", 8 * tilt + rock, 0, 0);
      }
   }

   private static void drift(DeepArt.Pose p, float age, int state, float since) {
      float low = 0, size = 1, rock = 0.02F * sin(age * 0.033F);
      switch (state) {
         case 1 -> {
            // it sinks, rocking
            low = 1.3F * Math.min(1, since / 60);
            rock = 0.18F * sin(since * 0.16F) * Math.min(1, since / 10);
            p.turn("drift", 7 * sin(since * 0.16F), 0, 6 * sin(since * 0.13F)).move("drift", rock, 0, 0);
         }
         case 2 -> low = 1.3F * (1 - ramp(since, 4, 60));
         case 3 -> {
            // burst one hand above the grass; long after, others gather
            float back = ramp(since, 740, 800);
            low = 1.3F * (1 - back);
            size = since < 12 ? 1 + 0.12F * since : back;
            if (since >= 12 && back <= 0) {
               p.hide("drift");
               return;
            }
            if (since < 12) {
               p.size("drift", size, 1 - since / 13, size).move("drift", 0, -low, 0);
               return;
            }
         }
         case 4 -> {
            low = since * 0.045F;
            size = 1 + since * 0.012F;
            if (low > 1.5F) {
               p.hide("drift");
               return;
            }
         }
         default -> {
         }
      }
      p.move("drift", 0, rock - low, 0).size("drift", size, size, size);
      p.turn("inner", 0, 1.5F * sin(age * 0.02F), 0).turn("outer", 0, -1.5F * sin(age * 0.017F), 0);
   }

   /** {@code state}: how much of it is left, 10 to 0; 20 once it may grow. */
   private static void sapling(DeepArt.Pose p, float age, int state, float since) {
      p.turn("stem", 1.5F * sin(age * 0.04F), 0, 1.5F * sin(age * 0.031F));
      if (state == 20) {
         float k = 1 + 0.9F * ramp(since, 0, 50);
         p.size("stem", k, k, k);
         return;
      }
      for (int i = 0; i < 10; i++) {
         if (i >= state) {
            // what they have clipped hangs where it was cut
            p.move("leaf" + i, 0.22F * sin(i * 2.4F), 0.1F + 0.02F * sin(age * 0.04F + i), 0.22F * sin(i * 2.4F + 1.57F)).turn("leaf" + i, 20 + i * 9, 0, 30).size("leaf" + i, 0.7F, 0.7F, 0.7F);
         }
      }
   }

   /** Flat, turning, out for 18 ticks and back for 16; or dropped where they were met. The thing is drawn 1.7 times its size. */
   private static void shears(DeepArt.Pose p, int state, float since) {
      float far, low = 0, spin = since * 38;
      if (state >= 100) {
         float d = Math.min(1, since / 6);
         far = state - 100;
         low = -1.05F * d * d;
         spin = 30 + 60 * (1 - d);
      } else {
         far = since <= 18 ? since : Math.max(0, 18 - (since - 18) * 18 / 16);
      }
      for (String bone : new String[] {"one", "two", "brass"}) {
         p.move(bone, 0, low / 1.7F, far / 1.7F).turn(bone, 0, spin, 0);
      }
   }

   // ---------------------------------------------------------------- its air

   private static int[] blend(int[] a, int[] b, float t) {
      int[] all = new int[a.length];
      for (int i = 0; i < a.length; i++) {
         all[i] = GateSky.mix(a[i], b[i], t) & 0xFFFFFF;
      }
      return all;
   }

   private static int[] dome() {
      float t = ending();
      int[] now = blend(red() ? CRIMSON : EVENING, VIOLET, ramp(sunk(), 0.78F, 1));
      if (t < 0) {
         return now;
      }
      // over gold and rose to blue
      return t < 215 ? blend(now, GOLD, ramp(t, 165, 210)) : blend(GOLD, NIGHT, ramp(t, 212, 275));
   }

   @Override
   void sky(GateSky sky) {
      float t = ending(), night = night(), high = 5 - 8 * sunk() - 13 * (t < 0 ? 0 : ramp(t, 170, 270));
      sky.dome(dome());
      if (night > 0.4F) {
         sky.stars(260, (int)(200 * ramp(night, 0.4F, 1)) << 24 | 0xE8ECFF, 0.32);
      }
      if (high > -6) {
         sky.disc(205, high, 3.4, red() ? 0xFFFF7050 : 0xFFFFF4D8, 14, red() ? 0x90E04030 : 0x90FFC890);
      }
      // the clouds stand still as well, until all of it goes
      double drift = t > 60 ? 0.05 : 0;
      int near = GateSky.mix(red() ? 0x90B06068 : 0x90FFE0D8, 0x903A4668, night), far = GateSky.mix(red() ? 0x70783048 : 0x70D8A8C8, 0x70222C50, night);
      sky.bank(-14, -5, 5, near, drift, 3);
      sky.bank(-24, -12, 6, far, drift, 8);
   }

   @Override
   int fog() {
      int now = GateSky.mix(red() ? 0xB86460 : 0xF2C4B8, 0x9070A0, ramp(sunk(), 0.78F, 1));
      return GateSky.mix(now, 0x3C4870, night()) & 0xFFFFFF;
   }

   @Override
   float fogNear() {
      return 90.0F;
   }

   @Override
   float fogFar() {
      return 330.0F;
   }

   @Override
   void light(float lit, float sky, Vector3f colours) {
      float night = night(), dusk = ramp(sunk(), 0.78F, 1);
      float r = 0.88F + 0.30F * lit, g = (red() ? 0.68F : 0.76F) + 0.28F * lit, b = (red() ? 0.70F : 0.78F) + 0.22F * lit;
      r += (0.72F + 0.2F * lit - r) * dusk;
      g += (0.60F + 0.2F * lit - g) * dusk;
      b += (0.86F + 0.2F * lit - b) * dusk;
      colours.set(r + (0.44F + 0.45F * lit - r) * night, g + (0.50F + 0.38F * lit - g) * night, b + (0.70F + 0.24F * lit - b) * night);
   }
}
