package com.sololeveling.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.sololeveling.FloorMob;
import com.sololeveling.FloorProp;
import com.sololeveling.GateC5;
import com.sololeveling.GateC5Crowd;
import com.sololeveling.GateC5Ropewalker;
import com.sololeveling.GateC5Shapes;
import com.sololeveling.GateC5Square;
import com.sololeveling.GateRoll;
import org.joml.Vector3f;

/** Rope City as it is seen: a bright afternoon deep in a canyon, everything on a line stirring in the wind; and the evening, when it is let down. */
final class GateC5Art extends FloorArt {
   // ---------------------------------------------------------------- its air

   private static float late(float from, float to) {
      return mood() == GateC5.EVENING ? ramp(moodSince(), from, to) : 0.0F;
   }

   private static boolean red() {
      GateRoll.Roll roll = roll();
      return roll != null && roll.red();
   }

   private static boolean dark() {
      GateRoll.Roll roll = roll();
      return roll != null && roll.twist() == GateRoll.Twist.DARKNESS;
   }

   // from straight down to straight up
   private static final int[] NOON = {0x7A8C52, 0xD9B58C, 0xE3E6D6, 0x7CBBE0, 0x3585C8}, COPPER = {0x3C2420, 0x9A4A2C, 0xE08A44, 0x9C3A24, 0x5A1E1C}, STORM = {0x6A4A2C, 0x9A6A3C, 0xB9854E, 0xA87440, 0x8C5E34}, DUSK = {0x3A4A38, 0xB4705A, 0xF0A468, 0x5C5A86, 0x24365E};

   private static int[] air() {
      return dark() ? STORM : red() ? COPPER : NOON;
   }

   @Override
   void sky(GateSky sky) {
      float k = late(0, 200);
      int[] from = air(), now = new int[5];
      for (int i = 0; i < 5; i++) {
         now[i] = GateSky.mix(from[i], DUSK[i], k);
      }
      sky.dome(now);
      if (k > 0.5F) {
         sky.stars(160, GateSky.mix(0x00FFF4E0, 0x90FFF4E0, ramp(k, 0.5F, 1)), 0.22);
      }
      if (!dark()) {
         // the sun stands over the southern rim, and goes down in the north where the canyon opens
         int sun = red() ? 0xFF8A4C : 0xFFF3CC;
         sky.disc(28, 62 - 20 * k, 5.4, GateSky.mix(0xFF000000 | sun, 0x00FFC890, ramp(k, 0, 0.6F)), 15, GateSky.mix(0x90000000 | sun, 0x00FFB070, ramp(k, 0, 0.6F)));
         sky.disc(181, 5.5, 6.4, GateSky.mix(0x00FFD090, 0xFFFFD090, ramp(k, 0.4F, 1)), 30, GateSky.mix(0x00FF9A58, 0xA0FF9A58, ramp(k, 0.4F, 1)));
      }
      int high = dark() ? 0x90A87440 : red() ? 0x70D07848 : 0x5CFFFFFF, low = dark() ? 0xD0A06C3C : red() ? 0x90A04A2C : 0x90F4E8D8;
      sky.bank(38, 50, 10, GateSky.mix(high, 0x70E89A80, k), 0.35, 5);
      sky.bank(17, 24, 8, GateSky.mix(low, 0x90F4B088, k), 0.5, 12);
      sky.bank(-12, 3.5, 4, GateSky.mix(dark() ? 0xF09A6A3C : red() ? 0xC08A3C28 : 0xC0D8A47C, 0xC0A0685C, k), 0, 3);
   }

   @Override
   int fog() {
      return GateSky.mix(dark() ? 0xB07C48 : red() ? 0xB45C38 : 0xD9CDB8, 0xC98A6A, late(0, 200)) & 0xFFFFFF;
   }

   @Override
   float fogNear() {
      float k = late(0, 120);
      return dark() ? 9.0F + 50.0F * k : 55.0F;
   }

   @Override
   float fogFar() {
      float k = late(0, 120);
      return dark() ? 58.0F + 170.0F * k : 230.0F;
   }

   @Override
   void light(float lit, float sky, Vector3f colours) {
      float k = late(20, 240), r = 0.64F + 0.50F * lit, g = 0.66F + 0.38F * lit, b = 0.76F + 0.12F * lit;
      if (dark()) {
         r = 0.62F + 0.26F * lit;
         g = 0.50F + 0.20F * lit;
         b = 0.40F + 0.12F * lit;
      } else if (red()) {
         r = 0.66F + 0.50F * lit;
         g = 0.48F + 0.24F * lit;
         b = 0.46F + 0.06F * lit;
      }
      colours.set(r + (0.58F + 0.56F * lit - r) * k, g + (0.50F + 0.34F * lit - g) * k, b + (0.60F + 0.04F * lit - b) * k);
   }

   // ---------------------------------------------------------------- who is here

   @Override
   void pose(FloorMob mob, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int act, float t, float walk, float step, float dying) {
      float own = age + mob.getId() * 17;
      if (mob instanceof GateC5Crowd.Washing) {
         float fast = (float)Math.min(1.0, Math.hypot(mob.getX() - mob.xo, mob.getZ() - mob.zo) * 3.0);
         GateC5Moves.washing(p, act, t, own, fast, dying, mob.flag(GateC5Crowd.Washing.HOLDS));
      } else if (mob instanceof GateC5Crowd.Rigger) {
         GateC5Moves.rigger(p, act, t, own, walk, step / 1.5F, dying, mob.flag(GateC5Crowd.Rigger.CAUGHT), mob.flag(9));
      } else if (mob instanceof GateC5Crowd.Ballast) {
         GateC5Moves.ballast(p, act, t, own, walk, step / 1.8F, dying, mob instanceof GateC5Crowd.Foreman, mob.flag(9));
      } else if (mob instanceof GateC5Ropewalker lord) {
         GateC5Moves.ropewalker(p, act, t, age, walk, step / 1.7F, dying, lord.lasts(), lord.flag(GateC5Ropewalker.ALOFT), lord.flag(GateC5Ropewalker.HOLDS), lord.flag(GateC5Ropewalker.TUMBLES), lord.phase() > 1);
      }
   }

   // ---------------------------------------------------------------- what is here

   @Override
   void pose(FloorProp prop, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int state, float since) {
      float clock = prop.level().getGameTime() % 72000L + partial;
      switch (shape) {
         case "hall" -> hall(p, clock, state, since);
         case "leaf" -> leaf(p, clock, state, since);
         case "windlass" -> windlass(p, state, since);
         case "span0", "span1" -> span(p, clock, state, since);
         case "tin" -> {
            if (state != 1) {
               p.hide("hum");
            } else {
               float k = 0.8F + 0.3F * sin(since * 1.4F);
               p.size("hum", k, k, 1).turn("tin", 3 * sin(since * 2.1F), 0, 0);
            }
         }
         default -> {
         }
      }
   }

   private static final double RIM = GateC5Shapes.LONG - 0.9;

   private static void leaf(DeepArt.Pose p, float clock, int state, float since) {
      boolean warns = state == GateC5Square.SAWN || state == GateC5Square.FRAYED;
      float left = GateC5Square.FRAYS - since;
      // quicker and quicker, the last second without a break
      boolean lit = warns && (state == GateC5Square.SAWN ? since < 20 || (int)(since / 5) % 3 != 2 : left < 24 || (int)(since / (left < 60 ? 3 : 5)) % 3 != 2);
      if (!lit) {
         p.hide("vstay").hide("vlow");
      }
      if (!warns) {
         p.hide("edge");
      } else if (!lit) {
         p.mode("edge", 1);
      }
      if (state != GateC5Square.SAWN) {
         p.hide("pinglow");
      } else {
         float k = 1 + 0.12F * sin(clock * 0.4F);
         p.size("pinglow", k, 1, k);
      }
      float down;
      switch (state) {
         case GateC5Square.DOWN -> {
            float t = Math.min(since, GateC5Square.SWINGS), fall = t / GateC5Square.SWINGS;
            down = since < GateC5Square.SWINGS ? 84 * fall * fall : 84 - 26 * (float)Math.exp(-(since - GateC5Square.SWINGS) * 0.06F) * Math.abs(sin((since - GateC5Square.SWINGS) * 0.17F)) + 1.5F * sin(clock * 0.05F);
         }
         case GateC5Square.HAULED -> down = 84 * (1 - ramp(since, 2, GateC5Square.HAULS));
         default -> down = 0;
      }
      if (state == GateC5Square.DOWN || state == GateC5Square.HAULED) {
         p.turn("deck", down, 0, 0);
      } else {
         p.hide("deck");
      }
      float shake = warns ? 0.5F * sin(since * 2.3F) : state == GateC5Square.WHOLE && since < 24 ? 3 * (1 - since / 24) * sin(since * 1.1F) : 0;
      if (state == GateC5Square.DOWN) {
         // the rope is through: its end swings in under the knot, and the ring's two go down with the boards
         float s = Math.min(since, 200);
         p.turn("stay", 28 - 28 * (float)Math.exp(-s * 0.03F) * (float)Math.cos(s * 0.16F), 0, 2 * sin(clock * 0.04F));
         p.hide("low");
         return;
      }
      p.turn("stay", shake + (state == GateC5Square.HAULED ? 28 * (1 - ramp(since, 0, 14)) : 0), 0, 0);
      double h = Math.toRadians(down), y = -0.1 - RIM * Math.sin(h) - GateC5Shapes.STAY_Y, z = GateC5Shapes.HINGE + RIM * Math.cos(h) - GateC5Shapes.STAY_Z, l = Math.hypot(y, z);
      p.turn("low", -(float)Math.toDegrees(Math.asin(z / l)), 0, 0).size("low", 1, (float)(l / GateC5Shapes.LOW), 1);
      if (state == GateC5Square.HAULED && since < 10) {
         p.hide("low");
      }
   }

   private static void windlass(DeepArt.Pose p, int state, float since) {
      if ((state & 1) == 0) {
         p.hide("skip").hide("turns");
         return;
      }
      float at = 90 - (float)GateC5Square.rope(state, since), out = Math.max(0.02F, ramp(since, 0, GateC5Square.LAID - 8));
      p.turn("skip", 0, at, 0).size("skip", 1, 1, out).turn("drum", 0, at, 0);
      if (since > GateC5Square.LAID + GateC5Square.ROUND * GateC5Square.ROUNDS - 6) {
         p.hide("turns");
      } else if ((state & 2) == 0) {
         p.move("turns", 0, 0.14F, 0).turn("turns", 0, at, 180);
      } else {
         p.turn("turns", 0, at, 0);
      }
   }

   private static void span(DeepArt.Pose p, float clock, int state, float since) {
      if (state == GateC5.STANDS) {
         p.hide("s0");
         return;
      }
      p.hide("hold");
      float down = state == GateC5.HANGS ? 1 : 1 - ramp(since, 4, GateC5.LIFT - 2), sway = 2 * sin(clock * 0.04F) * down;
      p.turn("s0", 86 * down + sway, 0, 0);
      for (int i = 1; i < 4; i++) {
         // while it is hauled up it hangs through
         p.turn("s" + i, sway - 16 * down * (1 - down) * 4 * (i == 1 ? 1 : 0.5F), 0, 0);
      }
   }

   // ---------------------------------------------------------------- everything over, under and round it

   private static final String[] FLOCK = new String[GateC5Shapes.SWIFTS];

   static {
      for (int i = 0; i < FLOCK.length; i++) {
         FLOCK[i] = "b" + (char)('A' + i);
      }
   }

   private static void hall(DeepArt.Pose p, float clock, int state, float since) {
      int arr = state & GateC5.OTHER;
      boolean ending = (state & GateC5.ENDING) != 0;
      p.hide("t" + (1 - arr));
      for (int i = 0; i < GateC5Shapes.HOUSES.length; i++) {
         double[] h = GateC5Shapes.HOUSES[i];
         float drop = 0, sway = 1;
         if (ending) {
            float k = Math.clamp((since - GateC5.sinks(i)) / GateC5.SINKS, 0.0F, 1.0F);
            k = k * k * (3 - 2 * k);
            drop = k * (float)(h[1] - GateC5Shapes.VALLEY);
            sway = 1 - k;
            if (i % 2 == 0) {
               // the bridges are taken in first
               float there = 1 - ramp(since, GateC5.sinks(i) - 24, GateC5.sinks(i));
               if (there <= 0.01F) {
                  p.hide("b" + i / 2);
               } else {
                  p.size("b" + i / 2, there, there, there);
               }
            }
         }
         float by = 0.10F * sin(clock * 0.031F + i * 1.9F) * sway;
         // two that share a bridge ride together
         float with = 0.10F * sin(clock * 0.031F + (i & ~1) * 1.9F) * sway;
         p.move("h" + i, 0, (i < 12 ? with : by) - drop, 0).size("r" + i, 1, (float)((h[4] + drop - (i < 12 ? with : by)) / h[4]), 1);
         boolean lamps = dark() && !ending || ending && since > GateC5.LAMPS + (i * 7 % 16) * 5;
         if (!lamps) {
            p.hide("lit" + i);
         }
      }
      float wind = ending ? 1 - 0.5F * ramp(since, 100, 300) : dark() ? 2.2F : 1;
      for (int i = 0; i < GateC5Shapes.LINES; i++) {
         p.turn("w" + i, (4 * sin(clock * 0.05F + i * 1.3F) + 2 * sin(clock * 0.13F + i)) * wind, 0, 0);
      }
      for (int i = 0; i < 3; i++) {
         p.turn("c" + i, 5 * sin(clock * 0.06F + i * 1.7F) * wind, 0, 0);
      }
      for (int i = 0; i < 7; i++) {
         p.turn("d" + i, 5 * sin(clock * 0.057F + i * 2.1F) * wind, 0, 0);
      }
      swifts(p, clock, ending, since);
   }

   /** Two flocks round the ropes over the square, and at the end low over the roofs. */
   private static void swifts(DeepArt.Pose p, float clock, boolean ending, float since) {
      for (int i = 0; i < FLOCK.length; i++) {
         String n = FLOCK[i];
         int flock = i % 2;
         float r = 13 + 6 * sin(i * 2.3F) + 3 * sin(clock * 0.011F + i), way = flock == 0 ? 1 : -1, a = way * (clock * 0.034F + i * 0.31F + 0.4F * sin(clock * 0.017F + i * 0.7F)), low = ending ? ramp(since, 170, 300) : 0;
         float x = (flock == 0 ? -12 : 15) + r * (float)Math.cos(a), z = (flock == 0 ? -24 : -44) + r * sin(a), y = 15 + 5 * flock + 3 * sin(clock * 0.03F + i * 1.1F) - 36 * low;
         float flap = sin(clock * 1.1F + i * 2) * (sin(clock * 0.06F + i) > 0 ? 1 : 0.15F);
         p.move(n, x, y, z).turn(n, -8 * (float)Math.cos(clock * 0.03F + i * 1.1F), (float)Math.toDegrees(-a) + (way < 0 ? 180 : 0), way * 26).turn(n + "R", 0, 0, 30 * flap).turn(n + "L", 0, 0, -30 * flap);
      }
   }
}
