package com.sololeveling.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.sololeveling.FloorMob;
import com.sololeveling.FloorProp;
import com.sololeveling.GateRoll;
import com.sololeveling.GateS5;
import com.sololeveling.GateS5Orbit;
import com.sololeveling.GateS5Spring;
import com.sololeveling.GateS5Worlds;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/** How gate s5 moves, and its air. The worlds themselves are drawn by {@link GateS5Sail}. */
final class GateS5Art extends FloorArt {
   private static final int SLEEP = FloorMob.SLEEP, WAKE = FloorMob.WAKE, REEL = FloorMob.REEL, TURN = 99, LEAP = 19;

   // ---------------------------------------------------------------- its air

   private static boolean red() {
      GateRoll.Roll roll = roll();
      return mood() == GateS5.RED || roll != null && roll.red();
   }

   private static float still() {
      return mood() == GateS5.STILL ? ramp(moodSince(), 60, 220) : 0.0F;
   }

   private static float dark() {
      int mood = mood();
      return mood == GateS5.UP ? ramp(moodSince(), 0, 80) : mood == GateS5.LAST || mood == GateS5.RED ? 1.0F : mood == GateS5.STILL ? 1 - ramp(moodSince(), 0, 100) : 0.0F;
   }

   /** In his last phase the light beats, slower and slower. From 0 to 1. */
   private static float beat() {
      if (mood() != GateS5.LAST) {
         return 0.0F;
      }
      double t = moodSince() / 20.0;
      // the beat's length grows from one second to four over three minutes
      return (float)Math.pow(0.5 + 0.5 * Math.cos(Math.PI * 2 * 60.0 * Math.log(1 + t / 60.0)), 3.0);
   }

   private static int blend(int a, int b, float t) {
      return GateSky.mix(a | 0xFF000000, b | 0xFF000000, t) & 0xFFFFFF;
   }

   @Override
   void sky(GateSky sky) {
      float dark = dark(), still = still(), beat = beat();
      boolean red = red();
      int[] calm = red ? new int[]{0x0A0504, 0x3A1A10, 0xC07048, 0x4E2018, 0x180A08} : new int[]{0x04130F, 0x17503F, 0x6FBF94, 0x145847, 0x041C16};
      int[] deep = red ? new int[]{0x080303, 0x2C100C, 0x96452C, 0x36120E, 0x100505} : new int[]{0x030D0B, 0x113E34, 0x4FA07E, 0x10483C, 0x031612};
      int[] end = {0x4E8E94, 0x9CD0CC, 0xE8F4E4, 0xA4D4E0, 0x5C9CC4};
      int[] now = new int[5];
      for (int i = 0; i < 5; i++) {
         now[i] = blend(blend(calm[i], deep[i], dark), end[i], still);
         now[i] = blend(now[i], red ? 0xD07040 : 0x9CE8C0, 0.10F * beat);
      }
      sky.dome(now);
      int mist = red ? 0x5A7A3020 : 0x5A3C9478, thin = red ? 0x30A05838 : 0x3080C8A8;
      if (still < 0.99F) {
         sky.bank(-34, -12, 5, fade(mist, 1 - still), 0.10, 3);
         sky.bank(-14, -2, 3, fade(thin, 1 - still), -0.16, 8);
         sky.bank(2, 11, 5, fade(thin, 0.8F * (1 - still)), 0.12, 14);
         sky.bank(24, 31, 7, fade(thin, 0.4F * (1 - still)), -0.07, 21);
      }
   }

   private static int fade(int colour, float by) {
      return (int)((colour >>> 24) * by) << 24 | colour & 0xFFFFFF;
   }

   @Override
   int fog() {
      int c = red() ? blend(0x7A3C28, 0x4A1E16, dark()) : blend(0x357A62, 0x1C5142, dark());
      return blend(c, 0xBCDCD8, still());
   }

   @Override
   float fogNear() {
      return 45.0F;
   }

   @Override
   float fogFar() {
      return 250.0F;
   }

   @Override
   void light(float lit, float sky, Vector3f colours) {
      float d = 1 - 0.14F * dark() + 0.10F * beat();
      colours.set((0.32F + 0.66F * lit) * d, (0.40F + 0.57F * lit) * d, (0.38F + 0.42F * lit) * d);
      if (red()) {
         colours.mul(1.10F, 0.84F, 0.80F);
      }
      colours.lerp(new Vector3f(0.62F + 0.42F * lit, 0.68F + 0.36F * lit, 0.70F + 0.28F * lit), still());
   }

   // ---------------------------------------------------------------- the machine

   /** Where a world is drawn now, from the middle: from the hunter's own clock, or from the gear if there is none. */
   private static Vec3 place(int way, FloorProp gear, float partial) {
      if (GateS5Orbit.sky() != null && GateS5Orbit.sky().arrangement >= 0) {
         return new Vec3(GateS5Orbit.shownX(way, partial), GateS5Orbit.shownY(way, partial), GateS5Orbit.shownZ(way, partial));
      }
      if (gear == null) {
         return Vec3.ZERO;
      }
      double a = GateS5Orbit.angle(gear.state(), gear.size(), gear.since(partial));
      return new Vec3(GateS5Orbit.x(way, a), GateS5Orbit.y(way) - GateS5Orbit.sunk(GateS5Orbit.mode(gear.state()), gear.since(partial)), GateS5Orbit.z(way, a));
   }

   /** What rides with a world is moved there; its state's three lowest bits say which. */
   private static void ride(FloorProp prop, PoseStack stack, float partial) {
      int way = (prop.state() & 7) - 1;
      float s = prop.size();
      if (way >= 0 && way < GateS5Orbit.WAYS) {
         Vec3 at = place(way, null, partial);
         stack.translate(at.x / s, 0, at.z / s);
      }
   }

   private void gear(FloorProp prop, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age) {
      int way = shape.charAt(4) - '0', arrangement = shape.charAt(5) - '0', mode = GateS5Orbit.mode(prop.state());
      float s = 1.0F / prop.size(), since = prop.since(partial);
      stack.scale(s, s, s);
      Vec3 at = place(way, prop, partial);
      if (mode == 3) {
         float hard = 0.03F + 0.07F * ramp(since, 0, 100);
         at = at.add(hard * sin(age * 2.9F), hard * 0.7F * sin(age * 3.7F), hard * sin(age * 3.3F + 1));
      }
      p.move("root", (float)at.x, (float)at.y, (float)at.z);
      double turn = Math.toDegrees(Math.atan2(at.z, at.x));
      if (way == GateS5Orbit.COMET) {
         // its tail lies behind it, and a little away from the sun
         double pace = GateS5Orbit.pace(prop.state(), prop.size(), since), a = Math.toRadians(turn);
         double e = Math.atan2(at.z / GateS5Orbit.LONG, at.x / GateS5Orbit.WIDE), dx = -Math.sin(e) * GateS5Orbit.WIDE, dz = Math.cos(e) * GateS5Orbit.LONG, l = Math.hypot(dx, dz), way1 = pace < 0 ? -1 : 1;
         dx = dx / l * way1 - Math.cos(a) * 0.45;
         dz = dz / l * way1 - Math.sin(a) * 0.45;
         float hum = 1 + 0.06F * sin(age * 0.4F);
         p.turn("tail", 0, (float)-Math.toDegrees(Math.atan2(dz, dx)), 0).size("tail", hum * (0.55F + 0.45F * (float)Math.min(1, Math.abs(pace) / 0.28)), 1, 1);
      } else {
         p.turn("arm", 0, (float)-turn, 0);
         if (mode == 1) {
            // it hangs crooked as it goes
            p.turn("cup", 8 * ramp(since, 0, 40), 0, 11 * ramp(since, 0, 50));
         }
      }
      if (at.y > -58) {
         GateS5Sail.draw(GateS5Orbit.WORLD[arrangement][way], at, prop.position(), stack, 1 + 0.12F * beat() - 0.1F * dark());
      }
   }

   private static float turns(float age) {
      if (mood() != GateS5.STILL) {
         return age;
      }
      float s = moodSince(), in = Math.min(s, 160);
      return age - s + in - in * in / 320;
   }

   private static void hall(DeepArt.Pose p, float age) {
      float t = turns(age);
      p.turn("w0", 0, t * 0.09F % 360, 0).turn("w1", 0, -t * 0.128F % 360, 0).turn("w2", 0, -t * 0.115F % 360, 0).turn("w3", 0, t * 0.15F % 360, 0).turn("w4", 0, t * 0.074F % 360, 0);
      p.turn("sunA", 0, t * 0.5F % 360, 0).turn("sunB", 0, -t * 0.34F % 360, 0);
   }

   @Override
   void pose(FloorProp prop, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int state, float since) {
      if (shape.startsWith("gear")) {
         this.gear(prop, shape, p, stack, partial, age);
         return;
      }
      float size = prop.size();
      switch (shape) {
         case "hall" -> hall(p, age);
         case "plates" -> {
            for (int i = 0; i < 8; i++) {
               String b = "p" + i;
               if (state == 0) {
                  float hard = 0.02F + 0.06F * ramp(since, 0, 100);
                  p.move(b, 0, 0.03F + hard * (0.5F + 0.5F * sin(age * 2.7F + i * 1.9F)), 0).turn(b, hard * 9 * sin(age * 2.3F + i), 0, hard * 9 * sin(age * 3.1F + i * 2));
               } else {
                  float t = state == 1 ? Math.max(0, since - i * 5 % 13) : Math.max(0, 40 - since);
                  float fall = state == 1 ? 0.03F * t * t : 0.03F * t * t, tilt = Math.min(80, t * 1.8F);
                  double a = Math.PI * (i + 0.5) / 4;
                  p.move(b, 0, -fall, 0).turn(b, (float)Math.sin(a) * tilt, 0, (float)-Math.cos(a) * tilt);
                  if (fall > 60) {
                     p.hide(b);
                  }
               }
            }
         }
         case "mark" -> {
            ride(prop, stack, partial);
            stack.scale(1, 1 / size, 1);
            float in = Math.clamp(since / Math.max(1, state >> 3), 0.02F, 1);
            p.size("in", in, 1, in).turn("ticks", 0, age * 2.4F, 0);
            if (since > (state >> 3) + 1) {
               p.hide("root").hide("rim").hide("in").hide("ticks");
            }
         }
         case "lane" -> {
            ride(prop, stack, partial);
            int bits = state >> 3, ticks = bits & 127, turn = bits >> 7 & 511, far = bits >> 16 & 31;
            float wide = (bits >> 21 & 31) / 4.0F;
            stack.mulPose(Axis.YP.rotationDegrees(-turn));
            p.size("sides", wide, 1, far);
            float run = since / 12.0F;
            for (int i = 0; i < 5; i++) {
               float at = ((i + run) / 5) % 1;
               p.move("c" + i, 0, 0, at * far * 0.94F).size("c" + i, wide, 1, 6);
            }
            if (since > ticks + 1) {
               for (int i = 0; i < 5; i++) {
                  p.hide("c" + i);
               }
               p.hide("sides");
            }
         }
         case "wave" -> {
            ride(prop, stack, partial);
            stack.scale(1, 1 / size, 1);
            float out = 1 + since * 0.02F;
            p.size("ring", out, 1 - 0.7F * ramp(since, 3, 7), out);
         }
         case "third" -> {
            Vec3 at = place(3, null, partial);
            float turn = (float)-Math.toDegrees(Math.atan2(at.z, at.x));
            for (int i = 0; i < 3; i++) {
               float in = ((since * 0.03F + i / 3.0F) % 1) * 0.5F + 0.55F;
               p.turn("a" + i, 0, turn, 0).size("a" + i, in, 1, in);
            }
            p.turn("edge", 0, turn, 0);
            if (since > 50) {
               p.hide("a0").hide("a1").hide("a2").hide("edge");
            }
         }
         case "pool" -> {
            ride(prop, stack, partial);
            boolean lit = state >> 3 == 1;
            float grow = lit ? 1 : ramp(since, 0, 8);
            p.size("oil", grow, 1, grow);
            for (int i = 0; i < 5; i++) {
               float f = lit ? (since < 26 ? 0.25F + 0.1F * ramp(since, 0, 26) : 1.5F * (1 - ramp(since, 32, 44))) * (0.8F + 0.3F * sin(age * 0.9F + i * 2)) : 0;
               p.size("f" + i, f, f, f);
               if (f < 0.02F) {
                  p.hide("f" + i);
               }
            }
         }
         case "moon" -> {
            ride(prop, stack, partial);
            float left = Math.max(0, 1 - since / 26);
            p.move("root", 0, left * 19 + 0.4F, left * left * -7).turn("ball", age * 9, age * 7, 0);
            if (since > 26) {
               p.hide("ball").hide("glow");
            }
         }
         case "piece" -> {
            ride(prop, stack, partial);
            float left = Math.max(0, 1 - since / 26);
            p.move("ball", 0, left * 24 + 0.35F, 0).turn("ball", left * 700, left * 300, 14 * (1 - left));
         }
         case "disc" -> {
            ride(prop, stack, partial);
            stack.mulPose(Axis.YP.rotationDegrees(-(state >> 3)));
            p.move("root", 0, 0, 12 * sin(Math.clamp(since / 40, 0, 1) * Mth.PI)).turn("root", 0, since * 31, 0);
         }
         case "arbor" -> p.size("flame", 1 + 0.06F * sin(age * 0.5F), 1 + 0.14F * sin(age * 0.37F), 1 + 0.06F * sin(age * 0.6F));
         case "toy" -> {
            float line = state == 0 ? 0 : ramp(since, 0, 40);
            float[] at = {70, 200, 310, 130};
            for (int i = 0; i < 4; i++) {
               p.turn("b" + i, 0, (at[i] + age * (i % 2 == 0 ? 0.6F : -0.5F) * (1 - line)) * (1 - line), 0);
            }
            p.size("flame", 1, 1 + 0.12F * sin(age * 0.5F), 1);
         }
         case "spring" -> {
            sit(p, 1);
            p.turn("key", 0, 0, -age * 0.12F % 360).hide("long").hide("tip").hide("flare");
         }
         default -> {
         }
      }
   }

   // ---------------------------------------------------------------- creatures

   private static void legs(DeepArt.Pose p, float walk, float step, float wide) {
      float a = wide * walk * sin(step * 6.2832F);
      p.turn("legR", a, 0, 0).turn("legL", -a, 0, 0);
   }

   @Override
   void pose(FloorMob mob, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int act, float t, float walk, float step, float dying) {
      float yaw = Mth.rotLerp(partial, mob.yBodyRotO, mob.yBodyRot);
      if (mob.onGround() || mob.isNoGravity()) {
         // the server's word comes three ticks late: its world has gone on meanwhile
         Vec3 with = GateS5Orbit.carried(mob);
         if (with.lengthSqr() > 0) {
            float s = 3.0F / mob.scale();
            stack.mulPose(Axis.YP.rotationDegrees(yaw));
            stack.translate(with.x * s, 0, with.z * s);
            stack.mulPose(Axis.YP.rotationDegrees(-yaw));
         }
      }
      float turns = step / 6.2832F, own = age + mob.getId() * 13;
      boolean open = mob.flag(0);
      switch (shape) {
         case "rowel" -> rowel(p, own, act, t, walk, turns, open, dying);
         case "oiler" -> oiler(p, own, act, t, walk, turns, open, dying);
         case "detent" -> detent(p, own, act, t, walk, turns, open, dying);
         case "stray" -> stray(p, own, act, t, dying);
         case "governor" -> governor(p, own, act, t, walk, turns, open, dying);
         case "occulter" -> occulter(p, own, act, t, walk, turns, open, dying);
         default -> lord(p, age, act, t, walk, turns, open, dying, mob.flag(1));
      }
   }

   /** 0 asleep, 1 awake: how far it has got up. */
   private static float up(int act, float t, float ticks) {
      return act == SLEEP ? 0 : act == WAKE ? ramp(t, 2, ticks) : 1;
   }

   private static void rowel(DeepArt.Pose p, float age, int act, float t, float walk, float step, boolean open, float dying) {
      float curl = 1 - up(act, t, 20), roll = 0;
      boolean rolls = act == 10;
      if (rolls) {
         curl = open ? 0 : ramp(t, 3, 15);
         roll = t < 18 ? 0 : (t - 18) * 62;
         if (t < 18) {
            p.turn("body", 0, 0, 0);
            roll = -40 * ramp(t, 4, 17);
         }
      }
      // rolled up it is only its wheel, and a little larger
      float grow = 1 + 0.22F * curl;
      p.size("wheel", 1, grow, grow).turn("wheel", rolls ? roll : walk * step * 360 + age * 0.4F, 0, 0);
      p.move("body", 0, -0.13F * curl, 0);
      float fold = 1 - 0.94F * curl;
      for (int i = 0; i < 4; i++) {
         float swing = 42 * walk * sin(step * 6.2832F * 1.5F + (i == 0 || i == 3 ? 0 : Mth.PI));
         p.turn("leg" + i, swing + (i < 2 ? -80 : 80) * curl, 0, 0).turn("shin" + i, Math.max(0, -swing * 0.7F) + (i < 2 ? 110 : -110) * curl, 0, 0);
         p.size("leg" + i, fold, fold, fold);
      }
      p.turn("neck", 80 * curl + 3 * sin(age * 0.08F), 0, 0).size("neck", fold, fold, fold).turn("tail", -60 * curl + 6 * sin(age * 0.15F), 14 * sin(age * 0.12F), 0).size("tail", fold, fold, fold);
      if (act == 11) {
         float back = hold(t, 2, 9, 10, 12), bite = hold(t, 10, 12, 15, 22);
         p.turn("neck", 26 * back - 30 * bite, 0, 0).turn("jaw", 38 * back, 0, 0).move("body", 0, 0, -0.18F * back + 0.3F * bite);
      }
      if (open) {
         // on its side, legs in the air
         p.turn("root", 0, 0, 82).move("root", 0.3F, 0.35F, 0);
         for (int i = 0; i < 4; i++) {
            p.turn("leg" + i, 24 * sin(age * 0.7F + i * 1.7F), 0, 0);
         }
      }
      if (act == REEL) {
         p.turn("body", -9, 0, 8 * sin(age * 0.9F)).turn("neck", -20, 0, 0);
      }
      if (act == LEAP) {
         float low = hold(t, 0, 6, 7, 10) + hold(t, 22, 25, 27, 34), air = hold(t, 8, 11, 20, 24);
         p.move("root", 0, -0.12F * low, 0).turn("body", 10 * low - 14 * air, 0, 0);
         for (int i = 0; i < 4; i++) {
            p.turn("leg" + i, (i < 2 ? -62 : 62) * air, 0, 0).turn("shin" + i, (i < 2 ? 40 : -40) * air, 0, 0);
         }
      }
      if (dying > 0) {
         // the wheel comes off and runs down
         p.turn("body", 0, 0, 70 * ramp(dying, 0, 0.5F)).move("body", 0, -0.55F * ramp(dying, 0, 0.5F), 0);
         falls(p, dying);
      }
   }

   private static void falls(DeepArt.Pose p, float dying) {
      float gone = 1 - 0.96F * ramp(dying, 0.6F, 1);
      p.size("root", gone, gone, gone);
   }

   private static void oiler(DeepArt.Pose p, float age, int act, float t, float walk, float step, boolean open, float dying) {
      float up = up(act, t, 20), down = 1 - up;
      legs(p, walk, step, 34);
      p.move("body", 0, -0.02F * sin(age * 0.09F) - 0.55F * down, 0).turn("body", 4 + 40 * down + 2 * sin(age * 0.07F), 3 * sin(age * 0.05F), 4 * walk * sin(step * 6.2832F));
      p.turn("legR", -70 * down, 0, 0).turn("legL", -70 * down, 0, 0).turn("head", 26 * down + 5 * sin(age * 0.11F), 10 * sin(age * 0.043F), 0);
      p.turn("armR", -8 + 24 * walk * sin(step * 6.2832F), 0, 0).turn("armL", -8 - 24 * walk * sin(step * 6.2832F), 0, 0);
      boolean spark = false;
      if (act == 10) {
         float back = hold(t, 0, 12, 14, 17), throwing = hold(t, 14, 18, 26, 38);
         p.turn("body", -24 * back + 26 * throwing, 0, 0).turn("head", -34 * back + 22 * throwing, 0, 0).turn("armR", -40 * back, 0, 0).turn("armL", -40 * back, 0, 0);
      } else if (act == 11) {
         float raise = hold(t, 0, 7, 20, 34), strike = hold(t, 8, 10, 11, 14) + hold(t, 14, 16, 18, 22);
         p.turn("armR", -58 * raise, 14 * strike, 0).turn("armL", -58 * raise, -26 * strike, 0).turn("body", 14 * raise, 0, 0);
         spark = strike > 0.6F;
      } else if (act == 12) {
         float back = hold(t, 0, 9, 9, 12), jab = hold(t, 9, 12, 16, 30);
         p.turn("body", -14 * back + 22 * jab, 0, 0).turn("head", -10 * back - 14 * jab, 0, 0).move("body", 0, 0, -0.15F * back + 0.4F * jab);
      }
      if (!spark) {
         p.hide("spark");
      } else {
         p.turn("spark", 0, 0, age * 40);
      }
      if (open) {
         p.turn("body", 18, 0, 0).turn("head", 24 + 4 * sin(age * 0.3F), 0, 0);
      }
      reel(p, act, age);
      leap(p, act, t);
      topple(p, dying);
   }

   private static void reel(DeepArt.Pose p, int act, float age) {
      if (act == REEL) {
         p.turn("body", -16, 0, 6 * sin(age * 0.8F)).turn("head", -16, 0, 0).turn("armR", 30, 0, -24).turn("armL", 30, 0, 24);
      }
   }

/** Over to the next world, or back to its own: down, off, down again. */
private static void leap(DeepArt.Pose p, int act, float t) {
   if (act == LEAP) {
      float low = hold(t, 0, 6, 7, 10) + hold(t, 22, 25, 27, 34), air = hold(t, 8, 11, 20, 24);
      p.move("body", 0, -0.22F * low, 0).turn("body", 22 * low + 8 * air, 0, 0).turn("legR", -52 * air - 16 * low, 0, 0).turn("legL", 34 * air - 16 * low, 0, 0);
      p.turn("armR", 40 * low - 46 * air, 0, -26 * air).turn("armL", 40 * low - 46 * air, 0, 26 * air);
   }
}

private static void topple(DeepArt.Pose p, float dying) {
      if (dying > 0) {
         float d = ramp(dying, 0, 0.6F);
         p.turn("root", -84 * d * d, 0, 0).move("root", 0, 0.2F * d, 0).turn("armR", -50 * d, 0, 0).turn("armL", -50 * d, 0, 0);
         falls(p, dying);
      }
   }

   private static void detent(DeepArt.Pose p, float age, int act, float t, float walk, float step, boolean open, float dying) {
      float up = up(act, t, 20), down = 1 - up;
      legs(p, walk, step, 30);
      p.turn("shinR", 14 * walk * (1 - sin(step * 6.2832F + 1)), 0, 0).turn("shinL", 14 * walk * (1 + sin(step * 6.2832F + 1)), 0, 0);
      p.turn("legR", -46 * down, 0, 0).turn("legL", -46 * down, 0, 0).turn("shinR", 92 * down, 0, 0).turn("shinL", 92 * down, 0, 0);
      p.move("body", 0, -0.46F * down + 0.02F * sin(age * 0.08F), 0).turn("body", 7 + 34 * down, 0, 0).turn("head", 22 * down, 16 * Math.signum(sin(age * 0.05F)) * ramp(Math.abs(sin(age * 0.05F)), 0.2F, 0.5F), 0);
      // crossed before it: what it does whenever it does nothing
      float guard = act == 0 ? 1 : 0, r = 0, l = 0;
      if (act == 10) {
         float back1 = hold(t, 0, 10, 11, 14), cut1 = hold(t, 11, 14, 16, 22), back2 = hold(t, 14, 24, 25, 28), cut2 = hold(t, 25, 28, 32, 46);
         guard = 1 - ramp(t, 0, 6);
         p.turn("body", 0, 38 * back1 - 34 * cut1 - 38 * back2 + 34 * cut2, 0).turn("armR", -96 * back1 - 58 * cut1, 0, -50 * back1 + 24 * cut1).turn("palR", -40 * back1 + 10 * cut1, 0, 0);
         p.turn("armL", -96 * back2 - 58 * cut2, 0, 50 * back2 - 24 * cut2).turn("palL", -40 * back2 + 10 * cut2, 0, 0);
      } else if (act == 11) {
         float back = hold(t, 0, 12, 14, 18), reach = hold(t, 14, 18, 19, 27);
         guard = 1 - ramp(t, 0, 8) + ramp(t, 27, 34);
         p.turn("armR", 30 * back - 84 * reach, 0, 0).turn("armL", 30 * back - 84 * reach, 0, 0).turn("palR", -50 * back + 30 * reach, 0, 0).turn("palL", -50 * back + 30 * reach, 0, 0).turn("body", -10 * back + 24 * reach, 0, 0).move("root", 0, -0.1F * reach, 0.95F * reach - 0.2F * back).turn("legL", -34 * reach, 0, 0).turn("legR", 30 * reach, 0, 0);
      }
      p.turn("armR", -34 * guard, 22 * guard, 0).turn("armL", -34 * guard, -22 * guard, 0).turn("palR", -52 * guard, 0, 20 * guard).turn("palL", -52 * guard, 0, -20 * guard);
      if (open) {
         p.turn("body", 16, 0, 0).turn("armR", 16, 0, -8).turn("armL", 16, 0, 8).turn("head", 24, 0, 0);
      }
      reel(p, act, age);
      leap(p, act, t);
      topple(p, dying);
   }

   private static void stray(DeepArt.Pose p, float age, int act, float t, float dying) {
      float up = up(act, t, 24);
      boolean down = act == 10 && t > 20;
      p.turn("rock", age * 3.1F * up, age * 4.3F * up, 0);
      float tail = up * (down ? 0.12F + 0.5F * ramp(t, 40, 50) : act == 10 ? 1.3F : 0.8F + 0.08F * sin(age * 0.5F));
      p.size("tail", Math.min(1, 0.4F + tail), Math.min(1, 0.4F + tail), Math.max(0.05F, tail));
      if (act == 10) {
         float dive = hold(t, 10, 14, 19, 22);
         p.turn("tail", 58 * dive, 0, 0);
         if (t < 12) {
            float pull = ramp(t, 0, 12);
            p.move("root", 0, 0.05F * sin(age * 3), 0).size("eye", 1 + pull * 0.4F, 1 + pull * 0.4F, 1);
         }
      }
      if (tail < 0.06F) {
         p.hide("tail");
      }
      if (act == SLEEP || down) {
         p.mode("eye", 1);
      }
      if (dying > 0) {
         falls(p, dying);
      }
   }

   private static void governor(DeepArt.Pose p, float age, int act, float t, float walk, float step, boolean open, float dying) {
      float up = up(act, t, 22), fast = 2.2F * up, lift = 14 * up, spin = age * 2.2F * up;
      boolean link = false;
      if (act == 10) {
         // turned faster and faster: the angle is the sum of it
         float s = Math.max(0, Math.min(t, 88) - 4), after = Math.max(0, t - 88);
         spin += s * s * 0.19F + after * Math.max(0, 33 - after * 0.36F) * (after < 60 ? 1 : 0);
         float wide = t < 26 ? 2.0F * ramp(t, 4, 26) : (float)Mth.clampedLerp(2.0, 4.6, (t - 26) / 60);
         // arms two blocks long, let out on their own chains when that is not enough
         float out = wide * (1 - ramp(t, 88, 100));
         lift = 14 + 80 * Math.min(1, out / 2.4F);
         float reach = Math.max(0, out - 2.3F);
         p.move("armR", -reach, 0, 0).move("armL", reach, 0, 0).size("linkR", 1, (reach + 0.1F) / 1.25F, 1).size("linkL", 1, (reach + 0.1F) / 1.25F, 1);
         link = reach > 0.02F;
      } else if (act == 11) {
         float raise = hold(t, 0, 12, 18, 22), fall = hold(t, 18, 22, 28, 46);
         lift += 120 * raise + 20 * fall;
         p.turn("spin", 74 * fall - 16 * raise, 0, 0);
         spin = 90;
      }
      p.turn("spin", 0, spin % 360, 0).turn("armR", 0, 0, -lift).turn("armL", 0, 0, lift).turn("linkR", 0, 0, -lift).turn("linkL", 0, 0, lift).move("collar", 0, 0.012F * Math.min(90, lift), 0);
      if (!link) {
         p.hide("linkR").hide("linkL");
      }
      for (int i = 0; i < 3; i++) {
         float s = walk * sin(step * 6.2832F + i * 2.1F);
         p.move("leg" + i, 0, 0.16F * Math.max(0, s), 0).turn("leg" + i, 9 * s, 0, 0);
      }
      p.move("body", 0, -0.45F * (1 - up) + 0.03F * sin(age * 0.1F), 0);
      if (open) {
         p.turn("body", 13, 0, 5 * sin(age * 0.2F));
      }
      if (act == LEAP) {
         float low = hold(t, 0, 6, 7, 10) + hold(t, 22, 25, 27, 34), air = hold(t, 8, 11, 20, 24);
         p.move("body", 0, -0.3F * low, 0).turn("body", 12 * air, 0, 0);
         for (int i = 0; i < 3; i++) {
            p.move("leg" + i, 0, -0.12F * air, 0);
         }
      }
      if (act == REEL) {
         p.turn("body", -12, 0, 9 * sin(age * 0.8F));
      }
      if (dying > 0) {
         float d = ramp(dying, 0, 0.6F);
         p.turn("body", 60 * d * d, 0, 20 * d).move("body", 0, -0.7F * d, 0);
         falls(p, dying);
      }
   }

   private static void occulter(DeepArt.Pose p, float age, int act, float t, float walk, float step, boolean open, float dying) {
      float up = up(act, t, 22), down = 1 - up;
      legs(p, walk, step, 24);
      p.move("body", 0, -0.5F * down + 0.02F * sin(age * 0.06F), 0).turn("body", 5 + 20 * down, 0, 2.4F * walk * sin(step * 6.2832F)).turn("legR", -60 * down, 0, 0).turn("legL", -60 * down, 0, 0).turn("head", 10 * down, 7 * sin(age * 0.04F), 0);
      p.turn("armR", -34, 0, 0).turn("armL", -34, 0, 0).move("disc", 0, 0.03F * sin(age * 0.06F) - 0.35F * down, 0.55F).turn("disc", 8 * down, 0, age * 0.8F);
      if (act == 10) {
         float back = hold(t, 0, 13, 15, 18);
         p.turn("body", -8 * back, 46 * back, 0).move("disc", -1.1F * back, 0.5F * back, -0.9F * back).turn("disc", 0, 46 * back, 0);
         float out = hold(t, 15, 19, 52, 58);
         p.turn("armR", -50 * out, 0, 0).turn("armL", 40 * out, 0, 18 * out);
         if (t > 18 && t < 58) {
            p.hide("disc");
         }
      } else if (act == 11) {
         float raise = hold(t, 0, 16, 22, 26), fall = hold(t, 22, 26, 34, 52);
         p.turn("body", -16 * raise + 26 * fall, 0, 0).turn("armR", -120 * raise - 20 * fall, 0, 0).turn("armL", -120 * raise - 20 * fall, 0, 0);
         p.turn("disc", 0, 90 * Math.max(raise, fall), 0).move("disc", 0, 2.7F * raise - 0.6F * fall, -0.4F * raise + 0.9F * fall);
      }
      if (open) {
         p.turn("body", 9, 0, 0).turn("head", 14, 0, 0);
      }
      reel(p, act, age);
      leap(p, act, t);
      topple(p, dying);
   }

   // ---------------------------------------------------------------- the Mainspring

   /** Sat down, slack: 1 quite, 0 not at all. */
   private static void sit(DeepArt.Pose p, float d) {
      p.move("root", 0, -1.95F * d, 0).turn("thighR", -72 * d, 14 * d, 0).turn("thighL", -72 * d, -14 * d, 0).turn("shinR", 58 * d, 0, 0).turn("shinL", 58 * d, 0, 0).turn("footR", 12 * d, 0, 0).turn("footL", 12 * d, 0, 0);
      p.turn("body", 15 * d, 0, 4 * d).turn("head", 34 * d, -10 * d, 0).turn("armR", 16 * d, 0, 0).turn("foreR", 10 * d, 0, 0).turn("armL", 12 * d, 0, 0);
      p.size("coilB", 1 + 0.10F * d, 1 + 0.10F * d, 1).mode("core", d > 0.5F ? 1 : 0);
   }

   private static void crouch(DeepArt.Pose p, float d) {
      p.move("root", 0, -0.95F * d, 0).turn("thighR", -40 * d, 0, 0).turn("thighL", -40 * d, 0, 0).turn("shinR", 62 * d, 0, 0).turn("shinL", 62 * d, 0, 0).turn("footR", -22 * d, 0, 0).turn("footL", -22 * d, 0, 0);
   }

   private static void coil(DeepArt.Pose p, float wound) {
      // wound tight, the outer windings draw in; let go they stand out of the barrel
      p.size("coilB", 1 - 0.16F * wound, 1 - 0.16F * wound, 1 + (wound < 0 ? -1.3F * wound : 0)).turn("coil", 0, 0, 50 * wound).turn("coilB", 0, 0, 28 * wound);
   }

   private static void ribbon(DeepArt.Pose p, float length, int side, float low, boolean tip) {
      if (length < 0.4F) {
         p.hide("long").hide("tip");
         return;
      }
// from the hand of that side down to the ground before him; level and low if from neither
float yaw = -8.4F * side, down = side == 0 ? 0 : 10.5F, x = 2.2F * side, y = low + (side == 0 ? 0 : 2.6F);
p.size("long", 1, 1, length).move("long", x, y, side == 0 ? 0 : 1).turn("long", down, yaw, 0);
if (side > 0) {
   p.hide("whip");
}
if (tip) {
   float c = Mth.cos(down * Mth.DEG_TO_RAD);
   p.move("tip", x + sin(yaw * Mth.DEG_TO_RAD) * c * length, y - sin(down * Mth.DEG_TO_RAD) * length, 1 + Mth.cos(yaw * Mth.DEG_TO_RAD) * c * length);
} else {
   p.hide("tip");
}
   }

   private static void lord(DeepArt.Pose p, float age, int act, float t, float walk, float step, boolean open, float dying, boolean twice) {
      int hand = 0;
      float low = 0, swing = walk * sin(step * 6.2832F * 0.6F), lift = walk * Mth.cos(step * 6.2832F * 0.6F), long_ = 0, key = age * 0.4F;
      boolean tip = false, flare = open;
      p.turn("thighR", 26 * swing, 0, 0).turn("thighL", -26 * swing, 0, 0).turn("shinR", 16 * Math.max(0, lift), 0, 0).turn("shinL", 16 * Math.max(0, -lift), 0, 0).move("hip", 0, 0.10F * Math.abs(swing) + 0.03F * sin(age * 0.06F), 0);
      p.turn("body", 1.5F * sin(age * 0.06F), 6 * swing, 2 * swing).turn("head", 2 * sin(age * 0.05F), 5 * sin(age * 0.037F), 0).turn("crest", -age * 0.3F % 360, 0, 0).turn("whip", age * 0.5F % 360, 0, 0);
      p.turn("armR", 3 * sin(age * 0.06F + 1), 0, 0).turn("armL", 4 * sin(age * 0.06F + 2) - 10 * swing, 0, 0);
      float wound = 0.1F * sin(age * 0.05F);
      int n = GateS5Spring.many(act);
      if (act == SLEEP) {
         sit(p, 1);
         key = 0;
      } else if (act == WAKE) {
         // the key first, then he
         sit(p, 1 - ramp(t, 26, 64));
         key = -300 * ramp(t, 0, 40);
         float roar = hold(t, 46, 60, 68, 80);
         p.turn("body", -16 * roar, 0, 0).turn("head", -26 * roar, 0, 0).turn("armR", 24 * roar, 0, -20 * roar).turn("armL", -20 * roar, 0, 24 * roar);
         wound = ramp(t, 0, 50) - ramp(t, 60, 80);
      } else if (n > 0) {
         int clicks = Math.min(n, (int)(t / 8));
         float into = clicks < n ? ramp(t - clicks * 8, 4, 8) : 0;
         key = -45 * (clicks + into);
         float wind = Math.min(1, (clicks + into) / 3.0F), end = GateS5Spring.blow(act, n - 1), over = 1 - ramp(t, end + 4, end + 14);
         wound = wind * over * (1 - ramp(t, 8 * n + 12, end));
         crouch(p, 0.35F * wind * over);
         float yaw = 0, reach = 0, high = 0;
         for (int i = 0; i < n; i++) {
            float at = GateS5Spring.blow(act, i), from = i == 0 ? 8 * n : GateS5Spring.blow(act, i - 1) + 2, side = i % 2 == 0 ? 1 : -1, big = i == n - 1 && n > 1 ? 1.35F : 1;
            if (t >= from && t < at + (i == n - 1 ? 14 : 2)) {
               float draw = ramp(t, from, Math.max(from + 5, at - 4)), cut = ramp(t, at - 4, at + 1);
               // wound to one side, then right through to the other
               yaw = side * big * (-46 * draw + 92 * cut) + (i > 0 ? side * 46 * (1 - draw) : 0);
               reach = cut * (i == n - 1 ? over : 1);
               high = big > 1 ? hold(t, from, at - 6, at - 4, at) : 0;
               if (i == n - 1) {
                  yaw *= over;
               }
            }
         }
         p.turn("body", 8 * reach - 12 * high, yaw * 0.62F, 0).turn("hip", 0, yaw * 0.25F, 0).turn("head", 0, -yaw * 0.7F, 0);
         p.turn("armR", -20 * reach - 56 * high, yaw * 0.35F, -14 * reach).turn("foreR", -34 * reach + 20 * high, 0, 0).turn("hookR", 26 * reach, 0, 0).turn("armL", -26 * reach - 40 * high, yaw * 0.3F, 10 * reach);
      } else if (act == GateS5Spring.LASH) {
         float back = hold(t, 0, 13, 17, 20), out = hold(t, 17, 20, 25, 33);
         p.turn("body", -10 * back + 16 * out, 34 * back - 26 * out, 0).turn("armL", 60 * back - 70 * out, 0, 26 * back).turn("foreL", 20 * back - 30 * out, 0, 0).turn("whip", 200 * back, 0, 0);
         crouch(p, 0.5F * out);
         long_ = 15 * out;
         hand = 1;
         low = 0.95F * 0.5F * out;
         wound = back - out;
      } else if (act == GateS5Spring.HOOK) {
         float back = hold(t, 0, 14, 19, 22), out = hold(t, 19, 22, 24, 32), cutBack = hold(t, 28, 37, 38, 42), cut = hold(t, 38, 42, 46, 56);
         p.turn("body", -8 * back + 18 * out + 8 * cut, -30 * back + 12 * out - 50 * cutBack + 48 * cut, 0).turn("armR", 36 * back - 60 * out - 30 * cutBack - 20 * cut, 0, 0).turn("foreR", -24 * out, 0, 0);
         crouch(p, 0.5F * out);
         if (out > 0.3F) {
            p.size("hookR", 0.2F, 0.2F, 0.2F);
         }
         long_ = 16 * out;
         hand = -1;
         low = 0.95F * 0.5F * out;
         tip = true;
      } else if (act == GateS5Spring.SWEEP) {
         float down = hold(t, 2, 26, 128, 140), wind = hold(t, 4, 30, 33, 37);
         double round = GateS5Spring.round(t, twice);
         if (t > (twice ? 128 : 74)) {
            down = 1 - ramp(t, twice ? 128 : 74, twice ? 140 : 86);
         }
         crouch(p, 0.95F * down);
         p.turn("body", 14 * down, -60 * wind, 0).turn("armR", -20 * down, 0, 0).turn("foreR", -20 * down, 0, 0).turn("head", 8 * down, 0, 0);
         if (round >= 0) {
            p.turn("root", 0, (float)-round, 0);
            long_ = 16;
            low = 0.95F * 0.95F * down;
            p.hide("whip");
         }
         wound = wind;
      } else if (act == GateS5Spring.SPRING) {
         float down = hold(t, 0, 20, 23, 26), fly = ramp(t, 23, 28);
         crouch(p, 1.15F * down);
         p.turn("body", 24 * down - 6 * fly, 0, 0).turn("thighR", 26 * fly, 0, 0).turn("thighL", -44 * fly, 0, 0).turn("shinR", 30 * fly, 0, 0).turn("shinL", 50 * fly, 0, 0).turn("armR", 40 * down - 74 * fly, 0, 0).turn("armL", 40 * down - 40 * fly, 0, 30 * fly);
         wound = down - 0.6F * fly;
      } else if (act == GateS5Spring.STAMP) {
         float raise = hold(t, 0, 13, 15, 18), down = hold(t, 15, 18, 22, 32);
         p.turn("thighR", -64 * raise, 0, 0).turn("shinR", 58 * raise, 0, 0).turn("body", -10 * raise + 14 * down, 0, 9 * raise).move("root", 0, -0.35F * down, 0).turn("armL", -30 * raise, 0, 20 * raise);
      } else if (act == GateS5Spring.BARREL) {
         float in = ramp(t, 6, 20) * (1 - ramp(t, open ? 200 : 46, open ? 210 : 58)), small = 1 - 0.93F * in, roll = t < 24 ? -50 * ramp(t, 14, 24) : (t - 24) * 24;
         if (open) {
            roll = 0;
         }
         for (String b : new String[]{"thighR", "thighL", "armR", "armL", "head", "key", "mantleR", "mantleL"}) {
            p.size(b, small, small, small);
         }
         // on its rim: the barrel stands across, and goes round about its own middle
         p.move("hip", 0, -3.5F * in, 0).turn("hip", 0, 90 * in, 0).turn("body", 0, 0, 0);
         p.turn("body", 0, 0, -roll * in);
         p.move("body", 0, 0, 0);
         float a = (float)Math.toRadians(-roll * in), arm = 1.5F * in;
         // its middle stays where it is while it turns
         p.move("body", arm * sin(a), arm - arm * Mth.cos(a), 0);
         wound = in;
      } else if (act == GateS5Spring.MOONS) {
         float raise = hold(t, 0, 6, 40, 54), beat = 0.5F + 0.5F * sin(t * 0.45F);
         p.turn("armL", -96 * raise, 0, 26 * raise).turn("foreL", -30 * raise * beat, 0, 0).turn("body", -10 * raise, 0, 0).turn("head", -20 * raise, 0, 0);
      } else if (act == GateS5Spring.OVERWIND) {
         float down = ramp(t, 0, 16) * (1 - ramp(t, 102, 110));
         sit(p, 0.62F * down);
         p.turn("body", 20 * down, 0, 0);
         key = -t * (4 + t * 0.12F);
         wound = ramp(t, 0, 110) * down;
      } else if (act == GateS5Spring.UNWOUND) {
         float draw = hold(t, 0, 30, 32, 37), out = hold(t, 32, 38, 70, 86);
         crouch(p, 0.7F * draw + 0.3F * out);
         p.turn("body", 22 * draw - 14 * out, 0, 0).turn("armR", 20 * draw - 20 * out, 0, -46 * out).turn("armL", 20 * draw - 20 * out, 0, 46 * out).turn("head", 10 * draw - 24 * out, 0, 0);
         wound = 1.2F * draw - 1.4F * out;
         flare = out > 0.4F;
         key = 500 * ramp(t, 32, 80);
      } else if (act == GateS5Spring.FALL) {
         float reach = hold(t, 0, 20, 24, 30), pull = hold(t, 24, 49, 52, 66), hum = pull * sin(age * 2.1F);
         p.turn("body", 18 * reach - 24 * pull, 0, hum).turn("armR", -70 * reach - 40 * pull, 0, 0).turn("armL", -70 * reach - 40 * pull, 0, 0).turn("foreR", 30 * pull, 0, 0);
         crouch(p, 0.7F * pull);
         wound = pull;
      } else if (act == GateS5Spring.DOWN || act == GateS5Spring.BROKEN) {
         float last = act == GateS5Spring.DOWN ? 50 : 70, sag = hold(t, 0, 10, last - 14, last);
         crouch(p, 0.9F * sag);
         p.turn("body", 26 * sag, 0, 4 * sag * sin(age * 0.12F)).turn("head", 24 * sag, 0, 0).turn("armR", 14 * sag, 0, 0).turn("armL", 16 * sag, 0, 8 * sag);
         wound = -0.9F * sag;
         key = 260 * ramp(t, 0, 34);
      } else if (act == TURN) {
         float shake = hold(t, 0, 10, 50, 70), roar = hold(t, 18, 26, 44, 64);
         p.turn("body", 14 * shake - 34 * roar, 3 * shake * sin(age * 2.2F), 0).turn("head", -26 * roar, 0, 0).turn("armR", -30 * roar, 0, -40 * roar).turn("armL", -30 * roar, 0, 40 * roar);
         key = 900 * ramp(t, 0, 60);
         wound = -shake;
         flare = roar > 0.4F;
      } else if (act == REEL) {
         p.turn("body", -13, 0, 5 * sin(age * 0.7F)).turn("head", -12, 0, 0);
      }
      if (dying > 0) {
         // he sits down, and the ribbon slides out of the barrel and lies still
         float d = ramp(dying, 0.02F, 0.45F), out = ramp(dying, 0.25F, 0.8F);
         sit(p, d);
         wound = -1.1F * out;
         p.move("coilB", 0, -1.2F * out, 0.7F * out);
         key = 40 * (1 - d);
         flare = false;
      }
      coil(p, wound);
      p.turn("key", 0, 0, key % 360);
      ribbon(p, long_, hand, low, tip);
      if (flare) {
         float beat = 0.8F + 0.25F * sin(age * 0.5F);
         p.size("flare", beat, beat, 1);
      } else {
         p.hide("flare");
      }
   }
}
