package com.sololeveling.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.sololeveling.FloorMob;
import com.sololeveling.FloorProp;
import com.sololeveling.GateLord;
import com.sololeveling.GateS1;
import com.sololeveling.GateS1Brazhal;
import com.sololeveling.GateS1Chainhand;
import com.sololeveling.GateS1Clinker;
import com.sololeveling.GateS1Nipper;
import com.sololeveling.GateS1Riveter;
import com.sololeveling.GateS1Striker;
import com.sololeveling.GateS1Thing;
import com.sololeveling.GateS1Wheeze;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.util.Mth;
import org.joml.Vector3f;

/** The air and the movement of gate s1: the hammer nobody holds, its shadow, the lake that goes black, the smith and his iron. */
final class GateS1Art extends FloorArt {
   private static final float TURN = (float)(Math.PI * 2.0);
   // what the great hammer does, as GateS1Hammer says it
   private static final int HANG = 0, LOW = 1, FOLLOW = 2, TAPPED = 3, TWICE = 4, HELD = 5, FALL = 6, LIFT = 7, STRAIGHT = 8, LAST = 9, ASIDE = 10, LAID = 11, QUICK = 12;

   // ---------------------------------------------------------------- the air

   private static boolean red() {
      var roll = roll();
      return roll != null && roll.red();
   }

   /** 0 in fire, 1 when grey day has come in. */
   private static float day() {
      int mood = mood();
      return mood == GateS1.DAY ? ramp(moodSince(), 0, 70) : 0.0F;
   }

   /** 0 while the lake burns, 1 once it is black. */
   private static float black() {
      int mood = mood();
      return mood == GateS1.DAY ? 1.0F : mood == GateS1.QUENCHES ? ramp(moodSince(), 0, 112) : 0.0F;
   }

   @Override
   void sky(GateSky sky) {
      float q = black(), d = day(), heat = mood() == GateS1.LAST_HEAT ? ramp(moodSince(), 0, 300) : 0.0F;
      boolean red = red();
      int[] burns = red ? new int[] {0xFF3A1C, 0x8A160C, 0x30080A, 0x160506, 0x060204} : new int[] {0xFF6A1C, 0x8A2C0C, 0x2A0F07, 0x140806, 0x060304};
      int[] cold = {0x0C0C0E, 0x15181B, 0x2A2F33, 0x1A1E22, 0x0B0D10}, light = {0x3A4246, 0x5E6A70, 0x8FA0A8, 0xAEBBC1, 0xC9D3D7};
      int[] now = new int[5];
      for (int i = 0; i < 5; i++) {
         now[i] = GateSky.mix(GateSky.mix(GateSky.mix(burns[i], i < 3 ? 0xFF7A24 : 0x4A1A0A, heat * 0.4), cold[i], q), light[i], d);
      }
      sky.dome(now);
      if (d < 1.0F) {
         sky.bank(-4, 13, 5, GateSky.mix(GateSky.mix(0x99401508, 0xB0303438, q), 0x008FA0A8, d), 0.4, 3);
         sky.bank(20, 38, 6, GateSky.mix(GateSky.mix(0xCC120706, 0xCC101214, q), 0x008FA0A8, d), -0.3, 8);
      }
      if (d > 0.0F) {
         // the smoke hole, and under the great door
         sky.disc(0, 78, 9, GateSky.mix(0x00E8F0F2, 0xFFE8F0F2, d), 26, GateSky.mix(0x00C8D6DC, 0xA0C8D6DC, d));
         sky.bank(2, 9, 2, GateSky.mix(0x00B4C2C8, 0x70B4C2C8, d), 0.2, 5);
      }
   }

   @Override
   int fog() {
      int hot = red() ? 0x30080A : 0x2A0F07;
      if (mood() == GateS1.LAST_HEAT) {
         hot = GateSky.mix(hot, 0x5A1F0A, ramp(moodSince(), 0, 400));
      }
      if (mood() == GateS1.RINGS) {
         // the one great blow: all goes white for a breath
         hot = GateSky.mix(hot, 0xD8E4EA, hold(moodSince(), 0, 2, 8, 50) * 0.7F);
      }
      return GateSky.mix(GateSky.mix(hot, 0x24282C, black()), 0x8FA0A8, day());
   }

   @Override
   float fogNear() {
      return 70.0F - 30.0F * black() + 20.0F * day();
   }

   @Override
   float fogFar() {
      return 260.0F;
   }

   @Override
   void light(float lit, float sky, Vector3f c) {
      float r = 0.34F + 0.90F * lit, g = 0.24F + 0.72F * lit, b = 0.22F + 0.52F * lit;
      if (red()) {
         g *= 0.86F;
         b *= 0.88F;
      }
      float flash = mood() == GateS1.RINGS ? hold(moodSince(), 0, 2, 6, 44) : 0.0F, q = black(), d = day();
      // cold iron light while the steam goes over, then an even grey
      r = Mth.lerp(d, Mth.lerp(q, r, 0.30F + 0.50F * lit), 0.52F + 0.58F * lit) + 0.5F * flash;
      g = Mth.lerp(d, Mth.lerp(q, g, 0.32F + 0.52F * lit), 0.57F + 0.60F * lit) + 0.52F * flash;
      b = Mth.lerp(d, Mth.lerp(q, b, 0.36F + 0.55F * lit), 0.61F + 0.61F * lit) + 0.56F * flash;
      c.set(r, g, b);
   }

   // ---------------------------------------------------------------- things

   @Override
   void pose(FloorProp prop, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int state, float since) {
      float slow = prop.level().getGameTime() % 72000L + partial;
      switch (shape) {
         case "hall" -> hall(p, slow, state, since);
         case "lake" -> lake(p, slow);
         case "hammer" -> hammer(prop, p, stack, slow, partial, state, since);
         case "shadow" -> shadow(p, stack, state, since);
         case "chain" -> chain(p, slow + prop.getId() * 7, state, since);
         case "plank0", "plank1" -> {
            float down = state == 0 ? 0 : fall(since, 24);
            p.turn("board", 0, 0, 90 * (1 - down) - (shape.equals("plank0") ? -14 : -8) * down);
            if (state == 0) {
               p.turn("board", 0.4F * sin(slow * 0.05F), 0, 0);
            } else {
               p.turn("hold", 0, 0, 24 * sin(since * 0.2F) * (1 - ramp(since, 0, 60)));
            }
         }
         case "blade" -> {
            // it hangs by its chains, level and thirty blocks up, until he has gone over
            float down = state == 0 ? 0 : state == 1 ? fall(since, 24) : 1;
            stack.translate(0, 30 * (1 - down), 0);
            p.turn("blade", -7 * down + (1 - down) * (3 + sin(slow * 0.03F)), 0, (1 - down) * 2 * sin(slow * 0.021F));
            if (state == 2) {
               p.hide("blade");
            }
         }
         case "horn" -> {
            p.mode("joint", 0);
            if (state == 1) {
               float t = Math.max(0, since - 2);
               p.move("horn", 0.02F * t, -0.022F * t * t, 0).turn("horn", 0.25F * t, 0, -0.75F * t);
            } else {
               p.move("horn", 0, 0.02F, 0).size("joint", 1, 1 + 0.4F * sin(slow * 0.9F), 1);
            }
         }
         case "cracks" -> {
            for (int i = 0; i < 9; i++) {
               p.mode("dull" + i, 0);
               if (state == 1 || state == 2 && since <= 12 || mood() >= GateS1.QUENCHES) {
                  p.hide("dull" + i);
               }
               if (state != 1) {
                  p.hide("warn" + i);
               } else {
                  float grow = 0.25F + 0.75F * ramp(since, 0, 14);
                  p.size("warn" + i, grow, 1, 1);
               }
               if (state != 2 || since > 12) {
                  p.hide("burn" + i);
               } else {
                  p.size("burn" + i, 1, 1 + 6 * hold(since, 0, 2, 5, 12), 1);
               }
            }
         }
         case "dent" -> {
            // orange for eight seconds, then a scar
            if (since > 160 || mood() >= GateS1.SILENT) {
               p.hide("glow");
            } else {
               p.size("glow", 1, 1 - 0.7F * ramp(since, 60, 160), 1);
            }
         }
         case "coldnail" -> {
            p.turn("ring", 0, slow * 0.4F, 0);
            if (state == 1) {
               p.turn("nail", 0, 30, -5).hide("ring");
            }
         }
         case "little" -> {
            float wink = hold(slow % 120, 0, 5, 9, 18);
            if (wink < 0.05F) {
               p.hide("glint");
            } else {
               p.size("glint", wink, 1, wink).turn("glint", 0, slow * 2, 0);
            }
         }
         case "rivet" -> {
            // 0 flies, 1 lies and glows, 2 and 3 the great one of the side way: cold, then ready
            if (state == 0) {
               p.turn("rivet", 0, 0, slow * 34).hide("ring");
            } else if (state == 1) {
               p.turn("rivet", 62, 0, 0).hide("tail").size("ring", 1 + 0.12F * sin(slow * 0.3F), 1, 1 + 0.12F * sin(slow * 0.3F));
               if (since > 80) {
                  p.mode("rivet", since % 6 < 3 ? 1 : 0);
               }
            } else {
               p.hide("tail").hide("ring");
               if (state == 2) {
                  p.mode("rivet", 1);
               } else {
                  float beat = 1 + 0.14F * Math.max(0, sin(slow * 0.18F));
                  p.size("rivet", beat, beat, beat);
               }
            }
         }
         case "vicechain" -> {
            float up = ramp(since, 0, 60);
            p.size("chain", 1, up, up).turn("chain", 0.4F * sin(slow * 0.04F), 0, 0.5F * sin(slow * 0.031F));
         }
         case "water" -> water(p, slow, since);
         case "brazhal" -> {
            if ((state & 1) == GateS1.LIES) {
               lying(p, stack, slow, 0);
               bare(p, 0, false, false, 0, 0);
            } else {
               kneeling(p, stack, 1, since, slow);
               bare(p, 0, false, false, 3, state >> 2);
               p.hide("hammer");
               // one knuckle, once
               float knock = hold(since, 20, 28, 28, 31);
               p.turn("foreL", -16 * knock, 0, 0).turn("handL", 12 * knock, 0, 0);
            }
            cold(p);
         }
         case "whole" -> whole(p, stack, state, since);
         case "striker" -> {
            // gone cold on his knees, the plate held out
            for (int i = 0; i < 4; i++) {
               p.hide("hot" + i);
            }
            strikerKneels(p, stack, 1);
         }
         default -> {
         }
      }
   }

   /** Falling: slow, then all at once. */
   private static float fall(float t, float ticks) {
      float x = Math.clamp(t / ticks, 0.0F, 1.0F);
      return x * x * x;
   }

   private static void hall(DeepArt.Pose p, float slow, int state, float since) {
      boolean red = red();
      int mood = mood();
      float q = moodSince(), breath = 0.5F + 0.5F * sin(slow * TURN / 200);
      for (int k = 0; k < 5; k++) {
         if (!red) {
            p.hide("red" + k);
         }
         // two by two, from the furnace to the door
         if (!(mood == GateS1.DAY || mood == GateS1.QUENCHES && q > 12 + (4 - k) * 17)) {
            p.hide("out" + k);
         }
      }
      boolean closing = mood == GateS1.QUENCHES || mood == GateS1.DAY, closed = mood == GateS1.DAY || closing && q > 92;
      float low = state == 1 ? 0.62F + 0.38F * (1 - ramp(since, 0, 40)) : 1.0F, sink = closing ? 1 - (mood == GateS1.DAY ? 1 : ramp(q, 20, 92)) : mood >= GateS1.SILENT ? 0.7F : 1.0F;
      float swell = mood == GateS1.LAST_HEAT ? 1.25F : 1.0F;
      for (int i = 0; i < 4; i++) {
         if (closed) {
            p.hide("fire" + i);
         } else {
            float lick = mood >= GateS1.SILENT ? 0 : 0.10F * sin(slow * (0.11F + i * 0.017F) + i * 2) + 0.05F * sin(slow * 0.31F + i);
            p.size("fire" + i, 1, Math.max(0.03F, (0.86F + 0.14F * breath + lick) * low * sink * swell), 1);
         }
      }
      for (String side : new String[] {"L", "R"}) {
         if (closed) {
            p.hide("eye" + side);
         } else {
            float wink = closing ? 1 - ramp(q, 40, 88) : 0.9F + 0.1F * breath;
            p.size("eye" + side, 1, Math.max(0.04F, wink), 1);
         }
         if (!closed) {
            p.hide("lid" + side);
         }
      }
      if (!closed) {
         p.hide("shut");
      }
      if (mood == GateS1.DAY) {
         p.mode("line", q > 30 ? 1 : 0);
      }
      if (state == 1) {
         p.turn("valve", 0, 0, 270 * ramp(since, 0, 40));
      }
      if (state == 2) {
         p.move("jaw", 1.8F * ramp(since, 0, 50), 0, 0);
      }
   }

   private static void lake(DeepArt.Pose p, float slow) {
      int mood = mood();
      float q = moodSince();
      for (int j = 0; j < 26; j++) {
         float over = mood == GateS1.DAY ? 1 : mood == GateS1.QUENCHES ? ramp(q, j * 4, j * 4 + 15) : 0;
         float still = 1 - over;
         p.move("row" + j, 0.7F * sin(slow * 0.011F + j) * still, (0.45F * sin(slow * 0.027F + j * 0.8F) + 0.2F * sin(slow * 0.05F + j * 1.9F)) * still + 1.6F * sin(over * 3.1416F), 0);
         if (over > 0) {
            p.turn("row" + j, 180 * over, 0, 0);
         }
      }
   }

   /** Where the hammer is drawn, for it is told of only by where and what. */
   private static final class Hang {
      double x, z, y, tilt, turn, side, from;
      int state = -1;
      float at;
   }

   private static final Map<FloorProp, Hang> HANGS = new WeakHashMap<>();

   private static void hammer(FloorProp prop, DeepArt.Pose p, PoseStack stack, float slow, float partial, int state, float since) {
      Hang h = HANGS.computeIfAbsent(prop, k -> new Hang());
      double x = Mth.lerp(partial, prop.xo, prop.getX()), z = Mth.lerp(partial, prop.zo, prop.getZ());
      boolean fresh = h.state < 0;
      if (h.state != state) {
         h.from = h.y;
         h.state = state;
      }
      float dt = fresh ? 1000 : Math.clamp(slow - h.at, 0.0F, 10.0F);
      h.at = slow;
      double y, tilt = 0, turn = 0, side = 0;
      switch (state) {
         case HANG -> {
            y = 39;
            tilt = 37;
            turn = 48;
         }
         case FOLLOW -> {
            y = 25;
            tilt = 14;
            turn = 48;
         }
         case TAPPED -> {
            y = 19;
            tilt = 9;
            turn = 48;
         }
         case TWICE -> {
            y = 13;
            tilt = 5;
            turn = 48;
         }
         case HELD -> {
            y = 13 + 3 * ramp(since, 20, 32);
            turn = 48;
         }
         case FALL -> {
            y = 0;
            turn = 48;
         }
         case LIFT -> {
            y = 25;
            tilt = 16;
            turn = 48;
         }
         case QUICK -> {
            y = 15;
            turn = 48;
         }
         case STRAIGHT -> y = 21;
         case LAST -> y = 0;
         case ASIDE -> {
            y = 9 * hold(since, 0, 12, 24, 40) - 7 * ramp(since, 14, 40);
            side = 90 * ramp(since, 10, 36);
         }
         case LAID -> {
            y = -7;
            side = 90;
         }
         default -> {
            // LOW: it hangs, waiting to be told
            y = 25;
            tilt = 22;
            turn = 48;
         }
      }
      double quick = 1 - Math.exp(-0.36 * dt), easy = 1 - Math.exp((state == LIFT || state == STRAIGHT ? -0.07 : state == QUICK ? -0.4 : -0.16) * dt);
      h.x += (x - h.x) * quick;
      h.z += (z - h.z) * quick;
      if (fresh || state == ASIDE || state == LAID) {
         h.x = x;
         h.z = z;
      }
      if (state == FALL || state == LAST) {
         // eight ticks from where it hung to the iron
         h.y = fresh ? 0 : h.from * (1 - fall(since, 8)) + (since > 8 ? 0.5 * Math.exp(-(since - 8) * 0.35) * Math.abs(Math.sin((since - 8) * 0.9)) : 0);
         h.tilt *= 1 - easy;
      } else if (state == ASIDE || state == LAID) {
         h.y = y;
         h.tilt = tilt;
      } else {
         h.y += (y - h.y) * easy;
         h.tilt += (tilt - h.tilt) * easy;
      }
      // counted in the world, so that turning the thing itself is never seen
      float yaw = prop.getYRot() > 90 ? 180 : 0;
      if (state >= STRAIGHT && state <= LAID) {
         turn = -yaw;
      }
      h.turn += (turn - h.turn) * (state >= STRAIGHT && state <= LAID ? 1 - Math.exp(-0.08 * dt) : quick);
      h.side = side;
      double dx = h.x - x, dz = h.z - z;
      if (yaw > 0) {
         // the stack is turned already
         dx = -dx;
         dz = -dz;
      }
      boolean hangs = state != FALL && state != LAST && state != LAID && state != ASIDE;
      stack.translate(dx, h.y + (hangs ? 0.35 * Math.sin(slow * 0.022) : 0), dz);
      // the haft stays away to the north-east, up in the smoke
      p.turn("all", 0, (float)h.turn + yaw, (float)h.tilt + (hangs ? 0.5F * sin(slow * 0.017F) : 0));
      p.turn("all", (float)h.side, 0, 0);
      boolean struck = state == LAST && since > 9 || state == ASIDE || state == LAID;
      p.hide(struck ? "face" : "cold");
   }

   private static void shadow(DeepArt.Pose p, PoseStack stack, int state, float since) {
      float wide = state == FOLLOW ? 1.34F - 0.08F * ramp(since, 0, 24) : state == TAPPED ? 1.26F - 0.14F * ramp(since, 0, 12) : state == TWICE ? 1.12F - 0.08F * ramp(since, 0, 12) : 1.04F - 0.04F * ramp(since, 0, 4);
      boolean sharp = state == HELD;
      stack.scale(wide, 1, wide);
      float full = sharp ? 1.0F : state == TWICE ? 0.72F : state == TAPPED ? 0.5F : 0.3F;
      for (int i = 0; i < 10; i++) {
         // soft at first: only stripes of dark; whole where it will fall
         p.size("strip" + i, sharp ? 1 : 1 - 0.09F * (i % 2), 1, Math.min(1, full + (sharp ? 0 : 0.12F * sin(i * 1.7F))));
      }
      if (sharp) {
         p.size("edge", 1, 1 + 3 * hold(since % 14, 0, 4, 6, 14) + 5 * hold(since, 0, 3, 5, 12), 1);
      } else {
         p.hide("edge");
      }
   }

   private static void chain(DeepArt.Pose p, float slow, int state, float since) {
      float sway = 0.8F * sin(slow * 0.023F);
      if (state == 0) {
         p.turn("high", sway * 0.2F, 0, 0);
         return;
      }
      // the lower part whips down into the deep, the upper swings out
      p.turn("low", 0, 0, -118 * fall(since, 22) + 9 * sin(Math.max(0, since - 22) * 0.4F) * (1 - ramp(since, 22, 60)));
      if (since > 90) {
         p.hide("low");
      }
      p.turn("high", sway, 0, 26 * sin(since * 0.055F) * (float)Math.exp(-since * 0.006));
   }

   private static void water(DeepArt.Pose p, float slow, float since) {
      for (int i = 0; i < 6; i++) {
         float from = ramp(since, i * 3, 26 + i * 3), thin = 1 - 0.75F * ramp(since, 150, 230);
         p.size("fall" + i, thin, from, 1).move("fall" + i, 0, -((slow * 1.9F + i * 5) % 9), 0.4F * i);
         if (since > 230 && i > 1) {
            p.hide("fall" + i);
         }
      }
      float foam = ramp(since, 24, 44) * (1 - 0.6F * ramp(since, 150, 230));
      p.size("foam", 1, Math.max(0.01F, foam * (1 + 0.2F * sin(slow * 0.7F))), Math.max(0.01F, foam));
   }

   // ---------------------------------------------------------------- creatures

   @Override
   void pose(FloorMob mob, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int act, float t, float walk, float step, float dying) {
      float swing = sin(step * TURN) * walk;
      if (mob instanceof GateS1Thing thing) {
         for (int i = 0; i < 4; i++) {
            if (!thing.hot() || dying > 0.2F) {
               p.hide("hot" + i);
            }
         }
      }
      switch (shape) {
         case "clinker" -> clinker(p, stack, age, act, t, step, walk, dying);
         case "nipper" -> nipper((GateS1Nipper)mob, p, stack, age, act, t, swing, walk, dying);
         case "riveter" -> riveter(p, stack, age, act, t, step, walk, dying);
         case "wheeze" -> wheeze(p, stack, age, act, t, step, walk, dying);
         case "striker" -> striker((GateS1Striker)mob, p, stack, age, act, t, swing, walk, dying);
         case "chainhand" -> chainhand(p, stack, age, act, t, swing, walk, dying);
         case "brazhal" -> smith((GateS1Brazhal)mob, p, stack, age, act, t, swing, step, walk, dying);
         default -> {
         }
      }
   }

   /** Struck cold: it shudders and stands. */
   private static float quench(int act, float t) {
      return act == GateS1Thing.QUENCHED ? 1 - ramp(t, 30, 40) : 0;
   }

   private static void clinker(DeepArt.Pose p, PoseStack stack, float age, int act, float t, float step, float walk, float dying) {
      boolean asleep = act == FloorMob.SLEEP, rolled = asleep || act == GateS1Clinker.FLARE && t > 6 || act == GateS1Clinker.FLUNG || act == FloorMob.WAKE && t < 9;
      if (dying > 0) {
         // the light goes out, and it falls into seven plates
         p.hide("core").hide("ball").hide("head");
         for (int i = 0; i < 7; i++) {
            float a = i * 2.4F;
            p.move("plate" + i, sin(a) * 0.5F * dying, 0.35F * sin(dying * 3.1F) - 0.28F * dying, sin(a + 1.57F) * 0.5F * dying).turn("plate" + i, 140 * dying * sin(a), 60 * dying, 160 * dying);
         }
         p.size("legsA", 1, 1 - 0.8F * dying, 1).size("legsB", 1, 1 - 0.8F * dying, 1);
         return;
      }
      if (rolled) {
         p.hide("body");
         float roll = act == GateS1Clinker.FLUNG ? t * 40 : act == FloorMob.WAKE ? t * 20 : 0;
         p.turn("ball", roll, 0, 0);
         if (asleep) {
            p.hide("ember").hide("white");
         } else if (act == GateS1Clinker.FLARE) {
            float k = ramp(t, 6, 24), shake = 1 + 0.14F * k + 0.08F * k * sin(t * 2.6F);
            p.size("ball", shake, shake, shake);
            if (t < 15) {
               p.hide("white");
            }
         } else {
            p.hide("white");
         }
         return;
      }
      p.hide("ball");
      float scurry = sin(step * TURN * 2) * walk * 24;
      p.turn("legsA", 0, scurry, 4 * walk).turn("legsB", 0, -scurry, -4 * walk).move("body", 0, 0.03F * Math.abs(sin(step * TURN * 2)) * walk, 0);
      float ripple = act == FloorMob.REST ? 1 : 0.4F;
      for (int i = 0; i < 7; i++) {
         p.turn("plate" + i, 5 * ripple * sin(age * 0.16F - i * 0.8F), 0, 0);
      }
      p.turn("head", 6 * sin(age * 0.2F), 12 * sin(age * 0.09F), 0).size("core", 1, 1 + 0.08F * sin(age * 0.2F), 1);
      if (act == GateS1Clinker.NIP) {
         float up = hold(t, 0, 9, 11, 13);
         p.turn("body", -48 * up + 14 * hold(t, 11, 13, 15, 20), 0, 0).turn("head", 22 * up + 8 * sin(t * 2.4F) * up, 0, 0);
      } else if (act == GateS1Thing.OPEN) {
         float over = hold(t, 0, 8, 32, 40);
         stack.translate(0, 0.62F * over, 0);
         p.turn("body", 0, 0, 180 * over).turn("legsA", 0, 24 * sin(t * 1.1F) * over, 0).turn("legsB", 0, -24 * sin(t * 1.1F) * over, 0);
      } else if (act == FloorMob.REEL) {
         p.turn("body", 0, 0, 14 * sin(t * 0.7F));
      }
      p.turn("body", 0, 0, 5 * quench(act, t) * sin(t * 1.9F));
   }

   private static void nipper(GateS1Nipper mob, DeepArt.Pose p, PoseStack stack, float age, int act, float t, float swing, float walk, float dying) {
      float jaws = 6 + 3 * sin(age * 0.07F), down = 0;
      if (act == FloorMob.SLEEP || act == FloorMob.WAKE) {
         // a tool on the floor; it gets up on its handles
         float lie = act == FloorMob.SLEEP ? 1 : 1 - ramp(t, 4, 24);
         stack.translate(0, 0.14F * lie, -1.0F * lie);
         stack.mulPose(Axis.XP.rotationDegrees(88 * lie));
         p.turn("legL", 0, 0, -10 * lie).turn("legR", 0, 0, 10 * lie);
         jaws = act == FloorMob.SLEEP ? -4 : -4 * lie + 24 * hold(t, 14, 18, 20, 24);
      } else if (dying > 0) {
         // the rivet falls out, and the two halves with it
         float k = ramp(dying, 0.15F, 1);
         p.move("rivet", 0, -1.4F * fall(dying, 0.7F), 0.5F * dying).turn("legL", 0, 0, 74 * k).turn("jawR", 0, 0, 84 * k).turn("legR", 0, 0, -74 * k).turn("jawL", 0, 0, -84 * k).move("body", 0, -1.25F * k, 0);
         return;
      }
      p.turn("legL", swing * 32, 0, 0).turn("legR", -swing * 32, 0, 0).turn("shinL", Math.max(0, -swing) * 30, 0, 0).turn("shinR", Math.max(0, swing) * 30, 0, 0);
      p.turn("body", 8 * walk, 0, swing * 5);
      switch (act) {
         case GateS1Nipper.CLICK -> jaws = 26 - 34 * hold(t, 1, 4, 4, 7) - 34 * hold(t, 7, 10, 10, 13);
         case GateS1Nipper.SNAP -> {
            jaws = 44 * hold(t, 0, 9, 12, 14) - 6 * hold(t, 13, 14, 18, 24);
            p.turn("body", -16 * hold(t, 0, 8, 11, 13) + 42 * hold(t, 11, 14, 17, 24), 0, 0);
         }
         case GateS1Nipper.CARRY -> {
            down = hold(t, 0, 12, 26, 32);
            jaws = mob.flag(GateS1Nipper.HOLDS) ? 9 : 40 * down;
            p.turn("body", (mob.flag(GateS1Nipper.HOLDS) ? 26 : 66) * down, 0, 0).turn("legL", -40 * down, 0, 0).turn("legR", -40 * down, 0, 0).turn("shinL", 46 * down, 0, 0).turn("shinR", 46 * down, 0, 0);
         }
         case GateS1Nipper.VAULT -> {
            float sink = hold(t, 0, 14, 18, 21), air = hold(t, 19, 23, 28, 32);
            p.move("body", 0, -0.55F * sink, 0).turn("legL", 0, 0, 34 * sink - 12 * air).turn("legR", 0, 0, -34 * sink + 12 * air).turn("body", -14 * sink + 26 * air, 0, 0);
            jaws += 26 * air;
         }
         case GateS1Thing.OPEN -> {
            jaws = 50 * hold(t, 0, 3, 34, 40);
            p.turn("body", -22 + 4 * sin(t * 0.9F), 0, 9 * sin(t * 0.5F));
         }
         case FloorMob.REEL -> {
            jaws = 30;
            p.turn("body", 24, 0, 8 * sin(t * 0.4F));
         }
         default -> {
         }
      }
      p.turn("body", 0, 0, 5 * quench(act, t) * sin(t * 1.9F));
      p.turn("jawL", 0, 0, -jaws).turn("jawR", 0, 0, jaws);
   }

   private static void riveter(DeepArt.Pose p, PoseStack stack, float age, int act, float t, float step, float walk, float dying) {
      if (dying > 0) {
         // the pot tips over and goes dark
         stack.mulPose(Axis.ZP.rotationDegrees(88 * fall(dying, 0.8F)));
         p.mode("coals", dying > 0.5F ? 1 : 0).turn("arm", 60 * dying, 0, 0);
         return;
      }
      for (int i = 0; i < 3; i++) {
         p.turn("leg" + i, 26 * walk * sin(step * TURN + i * 2.09F), 0, 0);
      }
      p.turn("body", 0, 0, 5 * walk * sin(step * TURN)).turn("coals", 0, 5 * sin(age * 0.05F), 0);
      float back = 0, thumb = 0;
      if (act == FloorMob.SLEEP || act == FloorMob.WAKE) {
         float lie = act == FloorMob.SLEEP ? 1 : 1 - ramp(t, 4, 18);
         p.move("body", 0, -0.42F * lie, 0);
         for (int i = 0; i < 3; i++) {
            p.size("leg" + i, 1, 1 - 0.55F * lie, 1);
         }
         p.turn("arm", 26 * lie, 0, 0);
         if (act == FloorMob.SLEEP) {
            p.mode("coals", 1);
         }
      } else if (act == GateS1Riveter.RIVET) {
         back = ramp(t, 0, 13) - ramp(t, 14, 16);
         thumb = hold(t, 13, 16, 17, 24);
      } else if (act == GateS1Riveter.SEAM) {
         float stamp = hold(t, 0, 3, 3, 5) + hold(t, 7, 10, 10, 12) + hold(t, 14, 17, 17, 19);
         p.move("body", 0, 0.16F * stamp, 0);
         back = ramp(t, 10, 21) - ramp(t, 22, 24);
         thumb = hold(t, 21, 24, 26, 34);
      } else if (act == GateS1Thing.OPEN || act == FloorMob.REEL) {
         p.turn("body", 12 * sin(t * 0.4F), 0, 9 * sin(t * 0.33F));
         back = 0.4F;
      }
      p.turn("arm", -38 * back + 20 * thumb, 0, 0).turn("thumb", -52 * back + 58 * thumb, 0, 0);
      p.turn("body", 0, 0, 5 * quench(act, t) * sin(t * 1.9F));
   }

   private static void wheeze(DeepArt.Pose p, PoseStack stack, float age, int act, float t, float step, float walk, float dying) {
      float full = 1 + 0.07F * sin(age * 0.09F), open = 5 * sin(age * 0.09F), nose = 0;
      if (dying > 0) {
         // one long breath out
         float k = ramp(dying, 0, 0.85F);
         p.size("lung", 1 - 0.75F * k, 1, 1).turn("boardL", 0, -16 * k, 0).turn("boardR", 0, 16 * k, 0).turn("snout", 34 * k, 0, 0).turn("body", 0, 0, 70 * ramp(dying, 0.5F, 1)).move("body", 0, -0.5F * ramp(dying, 0.5F, 1), 0);
         return;
      }
      float waddle = sin(step * TURN) * walk;
      p.turn("boardL", 18 * waddle, 0, 0).turn("boardR", -18 * waddle, 0, 0).turn("body", 0, 0, 7 * waddle);
      switch (act) {
         case FloorMob.SLEEP -> {
            full = 0.45F;
            open = -9;
            nose = 30;
         }
         case FloorMob.WAKE -> {
            full = 0.45F + 0.75F * hold(t, 2, 14, 15, 20) + 0.5F * ramp(t, 14, 20);
            nose = 30 * (1 - ramp(t, 4, 14));
         }
         case GateS1Wheeze.STOKE -> {
            full = 1 + 0.4F * ramp(t, 0, 28) - 0.7F * ramp(t, 29, 38);
            open = 26 * ramp(t, 0, 28) - 34 * ramp(t, 29, 38);
            nose = -12 * ramp(t, 0, 20);
         }
         case GateS1Wheeze.GUST -> {
            full = 1 + 0.3F * ramp(t, 0, 20) - 0.65F * ramp(t, 21, 27);
            open = 22 * ramp(t, 0, 20) - 32 * ramp(t, 21, 27);
            nose = 8 * sin(t * 1.2F) * ramp(t, 0, 20) * (1 - ramp(t, 20, 26));
         }
         case GateS1Thing.OPEN, FloorMob.REEL -> {
            full = 0.7F;
            nose = 24;
            p.turn("body", 0, 0, 9 * sin(t * 0.4F));
         }
         default -> {
         }
      }
      p.size("lung", full, 1 + (full - 1) * 0.3F, 1 + (full - 1) * 0.25F).turn("boardL", 0, open, 0).turn("boardR", 0, -open, 0).turn("snout", nose, 0, 0);
      p.turn("body", 0, 0, 5 * quench(act, t) * sin(t * 1.9F));
   }

   private static void strikerKneels(DeepArt.Pose p, PoseStack stack, float k) {
      stack.translate(0, -0.72F * k, 0);
      p.turn("legL", -84 * k, 0, 0).turn("shinL", 88 * k, 0, 0).turn("legR", 6 * k, 0, 0).turn("shinR", 84 * k, 0, 0);
      p.turn("chest", 20 * k, 0, 0).turn("armL", -64 * k, -8 * k, 0).turn("foreL", -14 * k, 0, 0).turn("armR", 14 * k, 0, -8 * k);
   }

   private static void striker(GateS1Striker mob, DeepArt.Pose p, PoseStack stack, float age, int act, float t, float swing, float walk, float dying) {
      if (dying > 0) {
         strikerKneels(p, stack, ramp(dying, 0, 0.6F));
         return;
      }
      if (act == FloorMob.SLEEP || act == FloorMob.WAKE) {
         float k = act == FloorMob.SLEEP ? 1 : 1 - ramp(t, 6, 30);
         strikerKneels(p, stack, k);
         p.turn("chest", 14 * k, 0, 0);
         return;
      }
      float breath = sin(age * 0.06F);
      p.turn("legL", swing * 30, 0, 0).turn("legR", -swing * 30, 0, 0).turn("shinL", Math.max(0, -swing) * 34, 0, 0).turn("shinR", Math.max(0, swing) * 34, 0, 0);
      p.turn("chest", 4 + 1.5F * breath, swing * 7, 0).move("body", 0, -0.04F * Math.abs(swing), 0);
      // the sledge drags beside him
      p.turn("armR", 12 - swing * 14, 0, -7).turn("foreR", -6, 0, 0);
      float guard = mob.flag(GateS1Striker.GUARD) ? 1 : 0;
      float up = guard;
      switch (act) {
         case GateS1Striker.PLATE -> {
            float back = hold(t, 0, 9, 11, 14), out = hold(t, 11, 14, 18, 28);
            p.turn("chest", 10 * back + 16 * out, -22 * back + 34 * out, 0).turn("armL", -34 * out + 16 * back, 0, 0);
            up = 1;
         }
         case GateS1Striker.SLEDGE -> {
            float lift = hold(t, 2, 20, 22, 26), stuck = hold(t, 23, 26, 62, 72);
            p.turn("chest", -20 * lift + 42 * stuck, 10 * stuck, 0).turn("armR", -168 * lift - 74 * stuck, 0, 8 * lift).turn("foreR", -24 * lift + 6 * stuck, 0, 0).turn("sledge", 30 * stuck, 0, 0);
            p.turn("armL", -120 * lift - 30 * stuck, 0, 0).turn("legL", -18 * stuck, 0, 0).turn("legR", 16 * stuck, 0, 0);
            if (stuck > 0.9F) {
               // he tugs at it
               p.turn("chest", -5 * Math.max(0, sin(t * 0.5F)), 0, 0);
            }
            up = 0;
         }
         case GateS1Striker.RUN -> {
            float set = ramp(t, 0, 18);
            p.turn("chest", 30 * set, -14 * set, 0).turn("armR", 36 * set, 0, -14 * set);
            if (t < 24) {
               p.turn("legR", 26 * Math.max(0, sin(t * 0.85F)), 0, 0).turn("shinR", 30 * Math.max(0, sin(t * 0.85F)), 0, 0);
            } else {
               float run = sin(t * 0.75F);
               p.turn("legL", run * 46, 0, 0).turn("legR", -run * 46, 0, 0).turn("shinL", Math.max(0, -run) * 60, 0, 0).turn("shinR", Math.max(0, run) * 60, 0, 0).move("body", 0, 0.08F * Math.abs(run), 0);
            }
            up = 1;
         }
         case GateS1Striker.ANSWER -> {
            float back = hold(t, 0, 11, 13, 16), out = hold(t, 13, 17, 21, 30);
            p.turn("body", 0, -46 * back + 100 * out, 0).turn("armR", -50 * (back + out), 0, -40 * (back + out));
         }
         case GateS1Thing.OPEN, FloorMob.REEL -> {
            float k = hold(t, 0, 7, act == FloorMob.REEL ? 60 : 38, act == FloorMob.REEL ? 70 : 48);
            p.turn("chest", 28 * k, 0, 7 * sin(t * 0.3F) * k).turn("armL", 20 * k, 0, 24 * k).turn("armR", 14 * k, 0, -14 * k).turn("legL", -16 * k, 0, 0).turn("shinL", 24 * k, 0, 0);
            up = 0;
         }
         default -> {
         }
      }
      p.turn("armL", -52 * up, -16 * up, 0).turn("foreL", -34 * up, -20 * up, 0);
      p.turn("chest", 0, 0, 5 * quench(act, t) * sin(t * 1.9F));
   }

   private static void chainhand(DeepArt.Pose p, PoseStack stack, float age, int act, float t, float swing, float walk, float dying) {
      boolean hangs = act == GateS1Chainhand.LET_GO && t < 74, hooks = act == GateS1Chainhand.HOOK && t >= 23 && t < 36;
      if (!hangs) {
         p.hide("line");
      }
      if (!hooks) {
         p.hide("throw");
      }
      if (dying > 0) {
         // link by link, from the hands inward; the pulley rolls away
         for (String side : new String[] {"L", "R"}) {
            shrink(p, "hand" + side, dying, 0, 0.25F);
            shrink(p, "fore" + side, dying, 0.12F, 0.4F);
            shrink(p, "arm" + side, dying, 0.28F, 0.55F);
            shrink(p, "shin" + side, dying, 0.3F, 0.6F);
            shrink(p, "leg" + side, dying, 0.45F, 0.75F);
         }
         p.move("body", 0, -1.6F * ramp(dying, 0.4F, 0.8F), 0).move("wheel", 0, -1.0F * fall(dying, 0.6F), 2.6F * ramp(dying, 0.5F, 1)).turn("wheel", 700 * ramp(dying, 0.5F, 1), 0, 0).turn("head", 40 * dying, 0, 0);
         return;
      }
      if (act == FloorMob.SLEEP || act == FloorMob.WAKE) {
         // a heap of slack chain
         float k = act == FloorMob.SLEEP ? 1 : 1 - ramp(t, 4, 30);
         p.move("body", 0, -1.45F * k, 0).turn("body", 34 * k, 0, 0).turn("head", 40 * k, 0, 0).turn("legL", -80 * k, 0, 40 * k).turn("legR", -80 * k, 0, -40 * k).turn("shinL", 96 * k, 0, 0).turn("shinR", 96 * k, 0, 0);
         p.turn("armL", -26 * k, 0, 34 * k).turn("armR", -26 * k, 0, -34 * k).turn("foreL", -58 * k, 0, 0).turn("foreR", -58 * k, 0, 0).turn("wheel", act == FloorMob.WAKE ? 30 * sin(t * 0.9F) * k : 0, 0, 0);
         return;
      }
      // it hangs more than it stands: everything sways a little late
      float sway = sin(age * 0.055F), late = sin(age * 0.055F - 0.9F), later = sin(age * 0.055F - 1.8F);
      p.turn("body", 10 + 5 * walk, swing * 9, 3 * sway).turn("head", -6 + 3 * late, 8 * late, 0).turn("wheel", age * 1.2F + swing * 40, 0, 0);
      p.turn("legL", swing * 36, 0, 3).turn("legR", -swing * 36, 0, -3).turn("shinL", 8 + Math.max(0, -swing) * 40, 0, 0).turn("shinR", 8 + Math.max(0, swing) * 40, 0, 0);
      p.turn("armL", -swing * 30 + 5 * late, 0, 6 + 3 * sway).turn("armR", swing * 30 + 5 * late, 0, -6 + 3 * sway).turn("foreL", -10 + 7 * later, 0, 0).turn("foreR", -10 + 7 * later, 0, 0).turn("handL", 8 * later, 0, 0).turn("handR", 8 * later, 0, 0);
      switch (act) {
         case GateS1Chainhand.LASH -> {
            float back = hold(t, 0, 12, 13, 16), out = hold(t, 13, 17, 20, 30);
            p.turn("body", 8 * out, -40 * back + 74 * out, 0).turn("armR", 30 * back - 84 * out, 0, -52 * back - 20 * out).turn("foreR", -30 * back + 6 * out, 0, 0).size("foreR", 1, 1 + 1.7F * out, 1).size("armR", 1, 1 + 0.5F * out, 1);
         }
         case GateS1Chainhand.HOOK -> {
            if (t < 23) {
               // three turns of the hook over its head
               p.turn("armR", -150, 0, 0).turn("foreR", 0, t / 23 * 1080, 0).turn("handR", 40, 0, 0).turn("body", -6, 0, 0);
            } else {
               float pull = ramp(t, 27, 34);
               p.turn("armR", -88 * hold(t, 21, 23, 34, 40), 0, 0).turn("body", 20 * (1 - pull) - 18 * pull * (1 - ramp(t, 34, 40)), 0, 0).size("throw", 1, 1, Math.max(0.05F, ramp(t, 22, 24) * (1 - 0.86F * pull)));
            }
         }
         case GateS1Chainhand.LET_GO -> {
            float up = hold(t, 0, 5, 72, 76);
            p.turn("armL", -168 * up, 0, -8 * up).turn("armR", -168 * up, 0, 8 * up).turn("legL", 24 * up + 8 * sway, 0, 0).turn("legR", 14 * up + 8 * late, 0, 0).turn("body", 8 * sin(age * 0.12F) * up, 0, 0).turn("line", 3 * sway, 0, 0);
            if (t > 73) {
               p.turn("armL", 120, 0, 0).turn("armR", 120, 0, 0);
            }
         }
         case GateS1Thing.OPEN, FloorMob.REEL -> {
            float k = hold(t, 0, 5, 42, 50);
            p.move("body", 0, -1.1F * k, 0).turn("body", 62 * k, 0, 0).turn("legL", -70 * k, 0, 18 * k).turn("legR", -70 * k, 0, -18 * k).turn("shinL", 80 * k, 0, 0).turn("shinR", 80 * k, 0, 0).turn("armL", -50 * k, 0, 24 * k).turn("armR", -50 * k, 0, -24 * k);
         }
         default -> {
         }
      }
      p.turn("body", 0, 0, 5 * quench(act, t) * sin(t * 1.9F));
   }

   private static void shrink(DeepArt.Pose p, String bone, float t, float from, float to) {
      float k = Math.max(0.02F, 1 - ramp(t, from, to));
      p.size(bone, k, k, k);
   }

   // ---------------------------------------------------------------- the smith

   /** What he shows of himself: the heat, his open chest, the nail, his dents. */
   private static void bare(DeepArt.Pose p, float slow, boolean hot, boolean nail, int phase, int dents) {
      if (!hot) {
         for (int i = 0; i < 5; i++) {
            p.hide("hot" + i);
         }
      }
      if (!nail) {
         p.hide("nail");
      }
      if (phase < 3) {
         p.hide("open");
      } else {
         p.hide("frame").hide("barsL").hide("barsR");
      }
      for (int i = 0; i < 3; i++) {
         if (i >= dents) {
            p.hide("scar" + i);
         }
      }
   }

   /** His fire is out. */
   private static void cold(DeepArt.Pose p) {
      for (int i = 0; i < 8; i++) {
         p.mode("fire" + i, 1).size("fire" + i, 1, 0.25F, 1);
      }
      for (String bone : new String[] {"seams", "eyes", "beard", "gapsL", "gapsR", "white", "open"}) {
         if (!bone.equals("open")) {
            p.mode(bone, 1);
         }
      }
   }

   /** On his back, his hammer in his hand; {@code up} brings him to his feet. */
   private static void lying(DeepArt.Pose p, PoseStack stack, float slow, float up) {
      float sit = ramp(up, 0, 0.45F), stand = ramp(up, 0.4F, 1), lie = 1 - sit;
      // feet stay where they are: the back comes off the iron first, then he rises over his knees
      stack.translate(0, 0.62F * (1 - stand) - 0.15F * sit * (1 - stand), 0);
      stack.mulPose(Axis.XP.rotationDegrees(-90 * lie));
      float crouch = sit * (1 - stand);
      stack.translate(0, -0.95F * crouch, 0);
      p.turn("legL", -88 * crouch, 0, 10 * crouch).turn("legR", -88 * crouch, 0, -10 * crouch).turn("shinL", 96 * crouch, 0, 0).turn("shinR", 96 * crouch, 0, 0).turn("chest", 26 * crouch, 0, 0);
      p.turn("armR", 4 * lie - 30 * crouch, 0, -26 * lie).turn("armL", 4 * lie - 40 * crouch, 0, 22 * lie).turn("handR", 80 * lie, 0, 0).turn("head", 0, 20 * lie, 0);
      p.turn("legL", 0, 0, 7 * lie).turn("legR", 0, 0, -7 * lie);
   }

   private static void kneeling(DeepArt.Pose p, PoseStack stack, float k, float since, float slow) {
      stack.translate(0, -0.78F * k, 0);
      p.turn("legL", -78 * k, 0, 8 * k).turn("shinL", 92 * k, 0, 0).turn("legR", 4 * k, 0, -4 * k).turn("shinR", 86 * k, 0, 0);
      for (int i = 0; i < 5; i++) {
         p.turn("strip" + i, -34 * k, 0, 0);
      }
      // the left hand flat on the iron, the head bowed
      p.turn("chest", 38 * k, 0, 0).turn("head", 30 * k, 0, 0).turn("armL", -62 * k, 0, 6 * k).turn("foreL", -14 * k, 0, 0).turn("handL", 38 * k, 0, 0).turn("armR", -20 * k, 0, -8 * k).turn("foreR", -10 * k, 0, 0);
   }

   private static void fires(DeepArt.Pose p, float age, float high) {
      for (int i = 0; i < 8; i++) {
         p.size("fire" + i, 1, Math.max(0.12F, high * (0.9F + 0.22F * sin(age * (0.23F + i * 0.031F) + i * 1.9F) + 0.1F * sin(age * 0.61F + i))), 1);
      }
   }

   private static void smith(GateS1Brazhal mob, DeepArt.Pose p, PoseStack stack, float age, int act, float t, float swing, float step, float walk, float dying) {
      int phase = mob.form(), dents = 0;
      for (int bit = GateS1Brazhal.DENTS; bit < GateS1Brazhal.DENTS + 3; bit++) {
         dents += mob.flag(bit) ? 1 : 0;
      }
      boolean torn = phase >= 3 && !(act == GateLord.TURN && t < 26);
      bare(p, age, mob.flag(GateS1Brazhal.HOT) && dying <= 0, mob.flag(GateS1Brazhal.NAIL), torn ? 3 : phase == 3 ? 2 : phase, dents);
      if (dying > 0) {
         // the hammer slips from him; on his knees, his fire burns low
         float k = ramp(dying, 0.15F, 0.75F);
         kneeling(p, stack, k, 0, age);
         p.move("hammer", 0, -1.4F * fall(dying, 0.3F), 0.4F * ramp(dying, 0, 0.3F)).turn("hammer", 0, 0, 80 * ramp(dying, 0.05F, 0.3F));
         if (dying > 0.6F) {
            p.hide("hammer");
         }
         fires(p, age, 1 - 0.8F * dying);
         return;
      }
      if (act == FloorMob.SLEEP || act == FloorMob.WAKE) {
         float w = act == FloorMob.SLEEP ? 0 : t;
         lying(p, stack, age, ramp(w, 58, 98));
         for (int i = 0; i < 8; i++) {
            // the fire lights, bar by bar
            if (w < 3 + i * 3.4F) {
               p.mode("fire" + i, 1);
            }
         }
         fires(p, age, 0.3F + 0.7F * ramp(w, 0, 34));
         // the left hand comes up; opens and shuts its three fingers
         float hand = hold(w, 28, 40, 54, 64), shut = hold(w, 40, 44, 44, 48) + hold(w, 48, 52, 52, 56);
         p.turn("armL", -96 * hand, 0, -10 * hand);
         fingers(p, 70 * shut);
         if (w < 30) {
            p.mode("eyes", 1).mode("gapsL", 1).mode("gapsR", 1).mode("beard", 1).mode("seams", 1);
         }
         p.turn("head", -34 * hold(w, 70, 80, 88, 98), 0, 0);
         return;
      }
      float breath = sin(age * TURN / 100);
      fires(p, age, 0.92F + 0.12F * breath + (phase >= 3 ? 0.25F : 0));
      // heavy: he falls from foot to foot
      p.turn("legL", swing * 26, 0, 0).turn("legR", -swing * 26, 0, 0).turn("shinL", 4 + Math.max(0, -swing) * 30, 0, 0).turn("shinR", 4 + Math.max(0, swing) * 30, 0, 0);
      p.move("body", 0, -0.05F * Math.abs(sin(step * TURN)) * walk - 0.02F, 0).turn("body", 0, swing * 5, sin(step * TURN + 0.6F) * 3 * walk);
      for (int i = 0; i < 5; i++) {
         p.turn("strip" + i, -Math.abs(swing) * 13 + 2.5F * sin(age * 0.05F + i) - 2, 0, 0);
      }
      p.turn("chest", 7 + 1.5F * breath, -swing * 8, 0).turn("head", -4 - breath, swing * 4, 0).turn("jaw", 3 + 3 * breath, 0, 0);
      p.turn("armL", -swing * 16 - 5, 0, 7 + breath).turn("foreL", -16, 0, 0).turn("armR", swing * 8 - 6, 0, -8 - breath).turn("foreR", -12, 0, 0).turn("handR", 8, 0, 0);
      float curl = mob.flag(GateS1Brazhal.NAIL) ? 60 : 14 + 6 * breath;
      switch (act) {
         case GateS1Brazhal.FULLER -> {
            float back = hold(t, 0, 17, 19, 22), out = hold(t, 19, 24, 32, 46);
            p.turn("body", 0, -38 * back + 34 * out, 0).turn("chest", 6 * back + 10 * out, -46 * back + 62 * out, -6 * back).turn("armR", -22 * (back + out), -20 * back + 30 * out, -52 * back - 34 * out).turn("handR", 10 * out, 0, 0);
            p.turn("armL", 26 * back - 20 * out, 0, 18 * out).turn("legL", -14 * out, 0, 0).turn("legR", 14 * out, 0, 0).turn("head", 0, 50 * back - 40 * out, 0);
         }
         case GateS1Brazhal.UPSET -> {
            float up = hold(t, 0, 20, 24, 28), stuck = hold(t, 25, 28, 68, 78);
            over(p, up, stuck);
            stack.translate(0, 0.12F * up, 0);
            if (stuck > 0.9F) {
               // it sticks, and he pulls
               float pull = Math.max(0, sin((t - 30) * 0.38F));
               p.turn("chest", -9 * pull, 0, 3 * sin(t * 0.8F)).turn("foreR", -8 * pull, 0, 0).turn("foreL", -8 * pull, 0, 0);
            }
            curl = 70;
         }
         case GateS1Brazhal.FINGERS -> {
            float wind = hold(t, 0, 14, 17, 20), reach = hold(t, 17, 20, mob.flag(GateS1Brazhal.HOLDS) ? 200 : 32, 210);
            if (mob.flag(GateS1Brazhal.HOLDS)) {
               float before = ramp(t, 22, 30);
               p.turn("armL", -92 + 14 * before, -34 * before, 0).turn("foreL", -34 * before, 0, 0).turn("chest", -8 * before, 0, 0).turn("head", 14 * before, 0, 0);
               curl = 56;
            } else {
               p.turn("chest", 20 * reach - 8 * wind, 34 * wind - 28 * reach, 0).turn("armL", 34 * wind - 88 * reach * (1 - ramp(t, 32, 48)), 0, 16 * wind).turn("foreL", -30 * wind, 0, 0);
               curl = t < 20 ? 14 - 34 * ramp(t, 0, 12) : 60 * (1 - ramp(t, 36, 48));
            }
         }
         case GateS1Brazhal.DRAW -> {
            float nod = hold(t, 3, 6, 6, 10) + hold(t, 9, 12, 12, 16) + hold(t, 15, 18, 18, 22);
            p.turn("head", 16 * nod, 0, 0);
            float up = hold(t, 6, 19, 21, 24) + hold(t, 32, 45, 47, 50) + hold(t, 54, 59, 60, 63), down = hold(t, 21, 24, 28, 38) + hold(t, 47, 50, 53, 58) + hold(t, 60, 63, 72, 90);
            over(p, up * 0.72F, down * 0.8F);
         }
         case GateS1Brazhal.BREATH -> {
            float in = hold(t, 0, 22, 24, 28), out = hold(t, 25, 28, 54, 58), empty = hold(t, 55, 62, 98, 110);
            p.turn("chest", -18 * in + 12 * out + 24 * empty, 0, 0).turn("armL", 24 * in + 12 * out, 0, 26 * in + 32 * out).turn("armR", 16 * in + 10 * out, 0, -22 * in - 26 * out).turn("head", -16 * in + 6 * out + 26 * empty, 0, 0).turn("jaw", 26 * out + 14 * empty, 0, 0);
            p.turn("barsL", 0, 104 * (in + out + empty > 1 ? 1 : in + out + empty), 0).turn("barsR", 0, -104 * Math.min(1, in + out + empty), 0);
            fires(p, age, 1 + 0.5F * in + 0.9F * out - 0.75F * empty);
            if (empty > 0.5F) {
               for (int i = 0; i < 8; i += 2) {
                  p.mode("fire" + i, 1);
               }
            }
         }
         case GateS1Brazhal.CALL -> {
            if (t < 76) {
               float up = tapUp(t, 30) + tapUp(t, 58) + tapUp(t, 72), down = tapDown(t, 30) + tapDown(t, 58) + tapDown(t, 72);
               over(p, up * 0.42F, down * 0.7F);
               p.turn("head", 8 * down, 0, 0);
            } else if (walk < 0.25F && mob.flag(GateS1Brazhal.HOT)) {
               // his shoulder under it, his back to them
               float push = ramp(t, 126, 152);
               p.turn("chest", 40 - 34 * push, 0, 0).turn("armL", -150 * ramp(t, 122, 132), 0, 12).turn("armR", 10, 0, -10).turn("legL", -34 * (1 - push), 0, 0).turn("shinL", 46 * (1 - push), 0, 0).turn("legR", 20 * (1 - push), 0, 0);
               stack.translate(0, -0.14F * (1 - push), 0);
            } else {
               // he looks up at it
               p.turn("head", -30, 0, 0);
            }
         }
         case GateS1Brazhal.SLAG -> {
            // out of his own arm
            float take = hold(t, 0, 10, 16, 21), back = hold(t, 16, 22, 23, 26), away = hold(t, 23, 27, 32, 48);
            p.turn("armR", -44 * take, 26 * take, 0).turn("foreR", -36 * take, 30 * take, 0).turn("armL", -50 * take - 150 * back - 70 * away, -34 * take, 0).turn("foreL", -52 * take - 30 * back, 0, 0).turn("chest", 14 * take - 16 * back + 26 * away, 20 * take + 26 * back - 26 * away, 0);
            curl = 60 * Math.max(take, back);
         }
         case GateS1Brazhal.CRACKS -> {
            float set = hold(t, 0, 5, 58, 68);
            stack.translate(0, -0.42F * set, 0);
            p.turn("legL", -58 * set, 0, 0).turn("shinL", 74 * set, 0, 0).turn("legR", 12 * set, 0, 0).turn("shinR", 48 * set, 0, 0).turn("chest", 32 * set, 0, 0).turn("armR", -34 * set, 0, 0).turn("handR", 24 * set, 0, 0).turn("armL", -40 * set, 0, 14 * set).turn("head", -26 * set, 0, 0);
            curl = 0;
         }
         case GateS1Brazhal.ROW -> {
            float point = hold(t, 0, 12, 110, 130);
            p.turn("armR", -92 * point, 0, 0).turn("foreR", 8 * point, 0, 0).turn("chest", 0, 12 * point * sin(t * 0.04F), 0).turn("head", -14 * point, 0, 0);
         }
         case GateS1Brazhal.HEAVE -> {
            float take = ramp(t, 0, 26), haul = hold(t, 30, 44, 72, 90);
            p.turn("armL", -128 * take + 26 * haul, 0, 0).turn("armR", -128 * take + 26 * haul, 0, 0).turn("foreL", -20 * haul, 0, 0).turn("foreR", -20 * haul, 0, 0).turn("chest", 10 * take - 40 * haul, 0, 3 * sin(t * 0.5F) * haul).turn("legL", -34 * haul, 0, 6).turn("legR", -34 * haul, 0, -6).turn("shinL", 24 * haul, 0, 0).turn("shinR", 24 * haul, 0, 0);
            // his own hammer stands in the anvil meanwhile
            p.hide("hammer");
            curl = 66;
         }
         case GateS1Brazhal.LOOK -> p.turn("head", -10, 14 * sin(t * 0.05F), 0).turn("chest", 10, 0, 0).size("eyes", 1.3F, 1.3F, 1.2F);
         case GateS1Brazhal.STRIDE -> {
            float crouch = hold(t, 0, 18, 22, 26), air = hold(t, 23, 28, 48, 54), land = hold(t, 52, 55, 60, 74);
            stack.translate(0, -0.6F * crouch - 0.55F * land, 0);
            p.turn("legL", -62 * crouch + 30 * air - 62 * land, 0, 0).turn("legR", -62 * crouch - 46 * air - 62 * land, 0, 0).turn("shinL", 92 * crouch + 40 * air + 92 * land, 0, 0).turn("shinR", 92 * crouch + 60 * air + 92 * land, 0, 0);
            p.turn("chest", 30 * crouch + 8 * air + 34 * land, 0, 0).turn("armL", 34 * crouch - 60 * air - 20 * land, 0, 20 * air).turn("armR", 34 * crouch - 120 * air - 50 * land, 0, -20 * air).turn("handR", 40 * land, 0, 0);
         }
         case GateS1Brazhal.PULL -> {
            float grip = hold(t, 0, 10, 20, 26), up = hold(t, 22, 28, 34, 40);
            p.turn("chest", 46 * grip - 8 * up, 0, 0).turn("armL", -70 * grip - 110 * up, 0, 0).turn("legL", -26 * grip, 0, 0).turn("shinL", 40 * grip, 0, 0);
            curl = 70;
         }
         case GateS1Brazhal.FETCH -> {
            float bend = hold(t, 4, 14, 38, 50);
            stack.translate(0, -0.3F * bend, 0);
            p.turn("chest", 62 * bend, 0, 0).turn("armR", -34 * bend, 0, 0).turn("legL", -40 * bend, 0, 0).turn("shinL", 56 * bend, 0, 0).turn("legR", 8 * bend, 0, 0).turn("shinR", 34 * bend, 0, 0).turn("armL", 30 * bend, 0, 24 * bend);
            if (t < 34) {
               // it jumps, turns over, and lies there
               p.move("hammer", 0, 0.9F * hold(t, 0, 5, 5, 10) - 0.5F * ramp(t, 6, 12), 0.7F * ramp(t, 0, 10)).turn("hammer", 320 * ramp(t, 0, 11), 0, 60 * ramp(t, 4, 12));
            }
         }
         case GateS1Brazhal.CRUSHED -> {
            float k = hold(t, 0, 4, 92, 110);
            kneeling(p, stack, k, 0, age);
            p.turn("armR", -46 * k, 0, -16 * k).turn("chest", 14 * k + 3 * sin(t * 0.12F) * k, 0, 5 * k * sin(t * 0.7F) * (1 - ramp(t, 0, 30))).turn("head", 10 * k, 0, 9 * sin(t * 0.1F) * k);
         }
         case GateS1Brazhal.REBOUND, FloorMob.REEL -> {
            float k = hold(t, 0, 6, 32, 46);
            p.turn("chest", -20 * k, 16 * k, 4 * sin(t * 0.3F) * k).turn("armR", -50 * k, 0, -58 * k).turn("armL", -20 * k, 0, 52 * k).turn("head", -14 * k, 0, 0).turn("legR", 20 * k, 0, 0).turn("legL", -12 * k, 0, 0);
            curl = -14;
         }
         case GateS1Brazhal.QUENCHED -> p.turn("chest", 22, 0, 5 * sin(t * 1.7F) * (1 - ramp(t, 20, 40))).mode("gapsL", 1).mode("gapsR", 1).mode("seams", 1);
         case GateLord.TURN -> {
            if (phase < 3) {
               // he looks up, and strikes the anvil once
               over(p, hold(t, 4, 14, 16, 20) * 0.9F, hold(t, 17, 20, 28, 40));
               p.turn("head", -36 * hold(t, 22, 32, 44, 50), 0, 0);
            } else {
               // he tears the brass off his chest and throws it into the fire
               float grip = hold(t, 2, 14, 18, 26), away = hold(t, 24, 32, 40, 56), roar = hold(t, 50, 62, 86, 100);
               p.turn("armL", -66 * grip - 40 * away, -40 * grip, 60 * away).turn("armR", -66 * grip - 40 * away, 40 * grip, -60 * away).turn("foreL", -58 * grip, 0, 0).turn("foreR", -58 * grip, 0, 0).turn("chest", 22 * grip - 26 * away - 24 * roar, 0, 0);
               p.turn("head", -30 * roar, 0, 3 * sin(t * 1.4F) * roar).turn("jaw", 34 * roar, 0, 0).turn("armL", -20 * roar, 0, 40 * roar).turn("armR", -20 * roar, 0, -40 * roar);
               fires(p, age, 1 + 0.9F * roar + 0.5F * away);
            }
         }
         default -> {
         }
      }
      fingers(p, curl);
   }

   /** Both hands over the head, and down before him. */
   private static void over(DeepArt.Pose p, float up, float down) {
      p.turn("chest", -20 * up + 38 * down, 0, 0).turn("armR", -146 * up - 52 * down, 0, 10 * up).turn("foreR", -22 * up + 8 * down, 0, 0).turn("handR", -8 * up + 34 * down, 0, 0);
      p.turn("armL", -138 * up - 58 * down, -12 * up, -14 * up - 10 * down).turn("foreL", -34 * up - 10 * down, 0, 0).turn("legL", -12 * down, 0, 0).turn("legR", 10 * down, 0, 0).turn("shinL", 14 * down, 0, 0).turn("head", -12 * up - 14 * down, 0, 0);
   }

   private static float tapUp(float t, float at) {
      return hold(t, at - 11, at - 4, at - 3, at);
   }

   private static float tapDown(float t, float at) {
      return hold(t, at - 3, at, at + 2, at + 6);
   }

   private static void fingers(DeepArt.Pose p, float curl) {
      for (int i = 0; i < 4; i++) {
         p.turn("finger" + i, curl, 0, 0);
      }
      p.turn("thumb", curl * 0.6F, 0, 0);
   }

   /** Finished. He turns his hand over, twice, and shuts it; reaches up and pulls the chain; and then stands still for good. */
   private static void whole(DeepArt.Pose p, PoseStack stack, int state, float since) {
      // it begins at 116 of the ending
      float t = since + 116;
      if (state == 0) {
         p.hide("gift");
      }
      float up = ramp(t, 128, 150), look = hold(t, 150, 160, 186, 194), pull = hold(t, 192, 200, 204, 214), rest = ramp(t, 206, 230);
      kneeling(p, stack, 1 - up, 0, t);
      p.turn("chest", 3 * up, 0, 0).turn("armR", -4 * up, 0, -6 * up).turn("foreR", -8 * up, 0, 0);
      p.turn("armL", -52 * look - 160 * pull - 16 * rest, -14 * look, 5 * up).turn("foreL", -52 * look - 8 * pull - 30 * rest, 0, 0).turn("handL", 0, 180 * (ramp(t, 160, 168) + ramp(t, 171, 179)), 0);
      p.turn("head", 24 * look - 26 * pull + 6 * rest, 14 * look, 0);
      fingers(p, 66 * hold(t, 180, 185, 204, 212) + (state == 0 ? 8 : 40) * rest);
   }
}
