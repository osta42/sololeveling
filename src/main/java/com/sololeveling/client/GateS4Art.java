package com.sololeveling.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.sololeveling.FloorMob;
import com.sololeveling.FloorProp;
import com.sololeveling.GateRoll;
import com.sololeveling.GateS4;
import com.sololeveling.GateS4Backs;
import com.sololeveling.GateS4Flight;
import com.sololeveling.GateS4Kin;
import com.sololeveling.GateS4Shapes;
import com.sololeveling.GateS4Umbral;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/** How gate s4 moves, and its air: the flight is all here, for what one stands on lies still. */
final class GateS4Art extends FloorArt {
   private static final int SLEEP = FloorMob.SLEEP, WAKE = FloorMob.WAKE, REEL = FloorMob.REEL, TURN = 99;

   // ---------------------------------------------------------------- its air

   /** How far the air is now in each of the moods from 1 to 4, each from 0 to 1; it follows the gate's word slowly. */
   private static final float[] AIR = new float[5];
   private static final float[] PACE = {0, 0.02F, 0.06F, 0.02F, 0.0125F};
   private static float last = -1000;

   private static boolean red() {
      GateRoll.Roll roll = roll();
      return roll != null && roll.red();
   }

   private static void breathe(float time) {
      int base = mood() % 10;
      float gone = time - last;
      boolean at = gone <= 0 || gone > 60;
      last = time;
      for (int i = 1; i <= 4; i++) {
         float to = i == base ? 1 : 0, step = at ? 1 : gone * (i == GateS4.TOTAL && to == 0 ? 0.1F : PACE[i]);
         AIR[i] = AIR[i] < to ? Math.min(to, AIR[i] + step) : Math.max(to, AIR[i] - step);
      }
   }

   /** The flight's nose, in degrees: up in a climb. */
   private static float tilt() {
      int tip = mood() / 10;
      return tip == 1 ? 15 * GateS4Flight.tipped(moodSince()) : tip == 2 ? -15 * GateS4Flight.tipped(moodSince()) : 1.2F * sin(last * 0.011F);
   }

   private static int blend(int a, int b, float t) {
      return GateSky.mix(a | 0xFF000000, b | 0xFF000000, Math.clamp(t, 0.0F, 1.0F)) & 0xFFFFFF;
   }

   private static int air(int way, int up, int total, int end, int day) {
      int c = blend(blend(blend(way, up, AIR[1]), end, AIR[3]), total, AIR[2]);
      return blend(c, day, AIR[4]);
   }

   private static int fade(int colour, float by) {
      return (int)((colour >>> 24) * Math.clamp(by, 0.0F, 1.0F)) << 24 | colour & 0xFFFFFF;
   }

   @Override
   void sky(GateSky sky) {
      breathe(sky.time);
      boolean red = red();
      int edge = red ? 0xC8402C : 0xE89A62, low = red ? 0x5A2028 : 0x74505A;
      // the sky's line in the north goes down when the nose goes up
      sky.roll(-tilt());
      sky.dome(air(0x2A2436, 0x241E30, 0x040308, 0x0E0B14, 0xB8D4F0), air(low, blend(low, 0x3A2C40, 0.3F), 0x08060E, 0x2A1C28, 0xD8E8F8), air(edge, blend(edge, 0x9A5A4A, 0.35F), 0x181222, red ? 0x8A2A20 : 0x9A5640, 0xF2F4F6),
         air(0x4C3F6C, 0x403660, 0x0C0916, 0x2A2042, 0x86BCF0), air(0x12142C, 0x0F1026, 0x050409, 0x090817, 0x3F86DC));
      float day = AIR[4], night = 1 - day;
      if (night > 0.02F) {
         sky.stars((int)(420 * night), fade(0xD0FFFFFF, night), 0.34);
      }
      // the light one sees by comes from round the black: a crown of rays, then the round itself
      float crown = (1 - 0.55F * AIR[1]) * (1 - AIR[2]) * (1 - 0.92F * AIR[3]) * night;
      double high = 15;
      if (day > 0) {
         sky.disc(180, high + 4, 8.6, 0xFFFFF6DC, 34 * day, fade(0xB0FFF0C8, day));
      }
      if (crown > 0.02F) {
         sky.disc(180, high, 9.2 + 0.25 * sin(last * 0.05F), fade(red ? 0xFFFF9A78 : 0xFFFFF2DC, crown), 27 * crown, fade(red ? 0x90FF7050 : 0x90FFE6C0, crown));
      }
      // when it is day the black goes off sideways like a lid
      float off = day > 0 ? ramp(moodSince(), 0, 110) : 0;
      if (off < 0.99F) {
         sky.disc(180 + 19 * off * off, high + 4 * day + 3 * off, 8.7, fade(blend(0x07060B, 0x86BCF0, off * off) | 0xFF000000, 1 - ramp(off, 0.7F, 1)), 0, 0);
      }
      int far = air(0x8A6A72, 0x6E5666, 0x0E0B14, 0x3A2830, 0xF4F6FA), near = air(0x5A5068, 0x4A4258, 0x0A0810, 0x241C2A, 0xE4ECF6);
      sky.bank(-30, -1.5, 4, 0xC0000000 | far, 0.05, 3);
      sky.bank(-89, -7, 6, 0xD0000000 | near, 0.10, 8);
   }

   @Override
   int fog() {
      return air(red() ? 0x7A3034 : 0x8A6870, red() ? 0x642830 : 0x6A5264, 0x0C0912, 0x382630, 0xDCE8F4);
   }

   @Override
   float fogNear() {
      return 70.0F;
   }

   @Override
   float fogFar() {
      return 270.0F;
   }

   @Override
   void light(float lit, float sky, Vector3f colours) {
      float dim = (1 - 0.12F * AIR[1]) * (1 - 0.62F * AIR[2]) * (1 - 0.24F * AIR[3]);
      colours.set((0.50F + 0.50F * lit) * dim, (0.45F + 0.47F * lit) * dim, (0.53F + 0.36F * lit) * dim);
      if (red()) {
         colours.mul(1.10F, 0.84F, 0.84F);
      }
      colours.lerp(new Vector3f(0.86F + 0.16F * lit, 0.86F + 0.14F * lit, 0.84F + 0.12F * lit), AIR[4]);
   }

   // ---------------------------------------------------------------- the flight

   private static float ease(float t) {
      t = Math.clamp(t, 0.0F, 1.0F);
      return t * t * (3 - 2 * t);
   }

   private static void hall(DeepArt.Pose p, float age, int arrangement) {
      float tan = (float)Math.tan(Math.toRadians(tilt())), day = AIR[4];
      for (int i = 0; i < GateS4Shapes.HEAPS; i++) {
         double deep = GateS4Backs.hash(i, 31, 1), side = GateS4Backs.hash(i, 32, 1) * 2 - 1;
         float x = (float)(side * (60 + 110 * GateS4Backs.hash(i, 33, 1))), pace = (float)(0.75 - 0.42 * deep);
         float z = (float)((GateS4Backs.hash(i, 34, 1) * 470 + age * pace) % 470) - 255, y = (float)(-38 - 30 * deep) + Math.min(14, z * tan * 0.8F);
         float in = Math.min(ramp(z, -255, -200), 1 - ramp(z, 165, 214)), dark = in * (1 - day), white = in * day;
         String c = "c" + i, w = "w" + i;
         if (dark < 0.01F) {
            p.hide(c);
         } else {
            p.move(c, x, y, z).size(c, dark, dark, dark);
         }
         if (white < 0.01F) {
            p.hide(w);
         } else {
            p.move(w, x, y + 1, z).size(w, white, white, white);
         }
      }
      for (int i = 0; i < GateS4Shapes.PEAKS; i++) {
         float z = (age * 0.42F + i * 300) % 1500 - 260;
         if (z > 230) {
            p.hide("m" + i);
            continue;
         }
         float in = Math.min(ramp(z, -260, -200), 1 - ramp(z, 170, 230));
         p.move("m" + i, (i % 2 * 2 - 1) * (112 + 14 * (i % 3)), -86 + 22 * in + z * tan, z);
      }
      boolean over = mood() == GateS4.DAY;
      float since = moodSince(), she = over ? hold(since, 50, 72, 120, 150) : 0, he = over ? hold(since, 100, 122, 170, 200) : 0;
      dragon(p, "P", age, 0, she, 1);
      dragon(p, "D", age, 40, he, -1);
      for (int i = 0; i < 6; i++) {
         p.turn("tP" + i, 1.6F * sin(age * 0.05F - i * 0.6F), 4.5F * sin(age * 0.037F - i * 0.7F), 0);
         p.turn("tD" + i, 1.6F * sin(age * 0.047F - i * 0.6F), 5.5F * sin(age * 0.041F - i * 0.7F + 2), 0);
      }
      if (arrangement == 1) {
         p.hide("tD0");
      }
   }

   private static void dragon(DeepArt.Pose p, String who, float age, float own, float call, int side) {
      float t = age + own, nose = tilt();
      for (int i = 0; i < GateS4Shapes.NECKS; i++) {
         float wave = sin(t * 0.045F - i * 0.5F);
         p.turn("n" + who + i, 0.7F * wave + nose * 0.09F + 3.4F * call, 0.9F * sin(t * 0.021F - i * 0.35F), 0);
      }
      // now and then one looks back at whoever is on it
      float look = hold((t + own * 9) % 900, 300, 350, 430, 480);
      p.turn("h" + who, 2 * sin(t * 0.045F - 5) - 8 * call - 3 * look, 34 * look * side + 3 * sin(t * 0.017F), 0);
      p.turn("j" + who, -5 - 1.5F * sin(t * 0.045F) - 24 * call, 0, 0);
      float blink = 1 - hold(t % 170, 0, 3, 5, 8);
      p.size("e" + who, 1, Math.max(0.05F, blink), 1);
   }

   /** The head he fights with in the third phase, and where the middle of the gate is. */
   private static GateS4Umbral head() {
      Minecraft mc = Minecraft.getInstance();
      if (mc == null || mc.level == null) {
         return null;
      }
      for (Entity e : mc.level.entitiesForRendering()) {
         if (e instanceof GateS4Umbral he) {
            return he;
         }
      }
      return null;
   }

   private static void neck(FloorProp prop, DeepArt.Pose p, float partial, float age, int state, float since) {
      GateS4Umbral he = head();
      Vec3 end = new Vec3(82, 6, -32), look = new Vec3(-0.8, 0, 0.6);
      float left = 1;
      if (he != null) {
         end = he.getPosition(partial).subtract(prop.getPosition(partial));
         double yaw = Math.toRadians(Mth.rotLerp(partial, he.yBodyRotO, he.yBodyRot));
         look = new Vec3(-Math.sin(yaw), 0, Math.cos(yaw));
         left = Math.clamp(he.getHealth() / (he.getMaxHealth() / 3.0F), 0.0F, 1.0F);
      }
      Vec3 root = new Vec3(GateS4Umbral.ROOTX, GateS4Umbral.ROOTY - 3, GateS4Umbral.ROOTZ), tip = end.add(look.scale(-2.2)).add(0, 2.2, 0);
      double far = tip.subtract(root).horizontalDistance(), sway = Math.sin(age * 0.04) * 2;
      Vec3 a = root.add(sway * 0.6, 16 + far * 0.16, -12), b = tip.add(look.scale(-10 - far * 0.12)).add(sway, 9 + far * 0.12, 0), was = root;
      int n = GateS4Shapes.NECK;
      for (int i = 0; i < n; i++) {
         double t = (i + 1) / (double)n, u = 1 - t;
         Vec3 at = root.scale(u * u * u).add(a.scale(3 * u * u * t)).add(b.scale(3 * u * t * t)).add(tip.scale(t * t * t)), way = at.subtract(was);
         double l = Math.max(0.01, way.length());
         String s = "s" + i, g = "g" + i;
         float thick = state == 0 ? 1 + 0.02F * sin(age * 0.08F - i * 0.5F) : 1 - ramp(since, 30 + (n - i) * 5, 60 + (n - i) * 5);
         if (thick < 0.02F) {
            p.hide(s);
         } else {
            p.move(s, (float)was.x, (float)was.y, (float)was.z).turn(s, (float)-Math.toDegrees(Math.asin(way.y / l)), (float)Math.toDegrees(Math.atan2(way.x, way.z)), 0).size(s, thick, thick, (float)(l / 4));
            float light = state == 1 ? 1.14F : (1 - left) * n > n - 1 - i ? 1.02F + 0.05F * sin(age * 0.15F - i) : 0;
            if (light == 0) {
               p.hide(g);
            } else {
               p.size(g, light, light, 1);
            }
         }
         was = at;
      }
   }

   @Override
   void pose(FloorProp prop, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int state, float since) {
      float size = prop.size();
      switch (shape) {
         case "hall" -> hall(p, age, state);
         case "wing" -> {
            float k = state == 0 ? 1 : 1 - ease(since / GateS4.LAYS);
            p.turn("a0", 0, 0, k * (15 + 9 * sin(age * 0.075F))).turn("a1", 0, 0, k * (10 + 12 * sin(age * 0.075F - 0.8F))).turn("a2", 0, 0, k * (4 + 17 * sin(age * 0.075F - 1.6F)));
         }
         case "tail" -> {
            float k = state == 0 ? 1 : 1 - ease(since / GateS4.LAYS);
            for (int i = 0; i < 7; i++) {
               p.turn("a" + i, k * (i == 0 ? -7 : 1.5F * sin(age * 0.05F - i * 0.6F)), k * ((i == 0 ? 2 : 19) + 4 * sin(age * 0.04F - i * 0.6F)), 0);
            }
         }
         case "him" -> {
            float k = 1 - ease(since / GateS4.RISES);
            p.move("back", 0, -58 * k, 14 * k).turn("back", 0, 0, -28 * k);
         }
         case "neck" -> neck(prop, p, partial, age, state, since);
         case "veil" -> {
            float up = state == 0 ? 0 : ramp(since, 0, 34);
            for (int i = 0; i < 6; i++) {
               String b = "v" + i;
               p.move(b, 0.25F * sin(age * 0.05F + i * 1.7F), 0, 0.5F * sin(age * 0.07F + i * 2.3F)).size(b, 1, Math.max(0.01F, 1 - ramp(up, i * 0.08F, 0.6F + i * 0.08F)) * (1 + 0.04F * sin(age * 0.06F + i)), 1);
               if (up > 0.99F) {
                  p.hide(b);
               }
            }
         }
         case "mark" -> {
            stack.scale(1, 1 / size, 1);
            float in = Math.clamp(since / Math.max(1, state), 0.02F, 1);
            p.size("in", in, 1, in).turn("ticks", 0, age * 2.4F, 0);
            if (since > state + 1) {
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
         case "row" -> {
            float up = since < 24 ? 0.04F + 0.12F * ramp(since, 0, 24) : (1 - ramp(since, 34, 43)) * (1 + 0.15F * hold(since, 24, 26, 26, 30));
            for (int i = 0; i < 3; i++) {
               if (i == state) {
                  p.hide("w" + i).hide("r" + i);
                  continue;
               }
               p.size("r" + i, 1, Math.max(0.02F, up), 1);
               if (since > 25) {
                  p.hide("w" + i);
               }
            }
         }
         case "glow" -> {
            float in = ramp(since, 0, 10);
            p.size("floor", in, 1, in).size("rays", 1, in * (0.85F + 0.15F * sin(age * 0.2F)), 1).turn("rays", 0, age * 0.8F, 0).move("orb", 0, 0.2F * sin(age * 0.1F), 0);
         }
         case "coil" -> {
            float wide = (float)GateS4Kin.Shed.wide(since), lie = state == 1 ? 1 - ramp(since, 0, 14) : 1;
            if (state == 1) {
               wide = 2.4F + since * 0.12F;
            }
            for (int i = 0; i < 22; i++) {
               String b = "k" + i;
               double a = Math.toRadians(34 + 292.0 * i / 22);
               float there = state == 1 ? 1 : ramp(since, i * 0.45F, i * 0.45F + 4);
               if (there * lie < 0.03F) {
                  p.hide(b);
               } else {
                  p.move(b, (float)Math.cos(a) * (wide - 1), 0.05F * sin(age * 0.6F + i), (float)Math.sin(a) * (wide - 1)).size(b, wide, 1.9F * there * lie, wide);
               }
            }
            p.move("low", 0.9F * (wide - 1), 0, 0).size("low", 1, 1, wide);
            if (state == 1 || since > 50) {
               p.hide("low");
            }
         }
         case "lash" -> {
            float up = since < state ? 1 - (float)Math.pow(since / Math.max(1, state), 3) : ramp(since, state + 14, state + 27);
            p.turn("tail", -88 * up, 0, 0);
            if (since > state + 27) {
               p.hide("tail");
            }
         }
         case "lantern" -> {
            float k = state == 0 ? 0 : ease(since / 38);
            p.turn("scale", 0, 0, state == 0 ? 0 : 20 * ramp(since, 0, 12)).move("lamp", 0, 0.52F * k + 0.5F * sin(k * Mth.PI), -0.44F * k).turn("lamp", k == 1 ? 7 * sin(age * 0.1F) : 0, 0, 0);
            p.size("flame", 1 + 0.08F * sin(age * 0.5F), (1 + 0.15F * sin(age * 0.37F)) * (1 + 0.3F * k), 1 + 0.08F * sin(age * 0.6F));
         }
         case "ember" -> {
            float beat = 1 + 0.05F * sin(age * 0.12F);
            p.size("flame", beat, beat, beat).move("flame", 0, 0.08F * sin(age * 0.05F), 0).turn("rays", 0, age * 1.4F, 0).move("rays", 0, 0.08F * sin(age * 0.05F), 0);
         }
         default -> {
         }
      }
   }

   // ---------------------------------------------------------------- creatures

   @Override
   void pose(FloorMob mob, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int act, float t, float walk, float step, float dying) {
      float own = age + mob.getId() * 13, stride = sin(step * 0.9F) * walk;
      boolean open = mob.flag(0), under = mob.flag(1);
      switch (shape) {
         case "underscale" -> underscale(p, own, act, t, walk, step, open, under, dying);
         case "halfshade" -> halfshade(p, own, act, t, stride, open, dying);
         case "gloamling" -> gloamling(p, own, act, t, open, dying);
         case "outrider" -> outrider(p, own, act, t, stride, open, dying);
         case "noonleech" -> noonleech(p, own, act, t, walk, step, open, dying, mob.form());
         case "shed" -> shed(p, own, act, t, walk, open, dying);
         case "maw" -> maw(p, age, act, t, open, dying);
         default -> umbral(p, age, act, t, walk, step, open, under, dying);
      }
   }

   /** 0 asleep, 1 awake: how far it has got up. */
   private static float up(int act, float t, float ticks) {
      return act == SLEEP ? 0 : act == WAKE ? ramp(t, 2, ticks) : 1;
   }

   private static void underscale(DeepArt.Pose p, float age, int act, float t, float walk, float step, boolean open, boolean under, float dying) {
      float flat = 1 - up(act, t, 18), dig = 0, back = open ? 1 : 0;
      if (act == GateS4Kin.Underscale.UP && !under && !open) {
         dig = t < 9 ? ramp(t, 0, 8) : 0;
      }
      if (act == GateS4Kin.Underscale.NIP) {
         float in = hold(t, 0, 8, 10, 13), out = hold(t, 10, 13, 16, 22);
         p.move("body", 0, 0.05F * in, 0.32F * out - 0.2F * in).turn("body", -14 * in + 12 * out, 0, 0).turn("jawR", 0, -34 * in + 10 * out, 0).turn("jawL", 0, 34 * in - 10 * out, 0);
      }
      if (under) {
         // only the hump of its back shows, and it runs
         p.move("body", 0, -0.46F + 0.05F * sin(age * 1.1F), 0).size("shell", 0.96F, 1.05F, 0.96F);
         for (int i = 0; i < 6; i++) {
            p.hide("leg" + i);
         }
         p.hide("head");
      }
      float low = Math.max(flat, dig);
      p.move("body", 0, -0.42F * low, 0).turn("body", 20 * dig, 0, 0);
      if (open) {
         float roll = 180 * ramp(back, 0, 1);
         p.move("body", 0, 0.32F, 0).turn("body", 0, 12 * sin(age * 0.5F), roll);
      }
      for (int i = 0; i < 6; i++) {
         float run = open ? 26 * sin(age * 1.3F + i * 2) : 24 * walk * sin(step * 2.2F + i * 2.1F);
         p.turn("leg" + i, 0, run, (i % 2 * 2 - 1) * (-40 * low + (open ? 24 : 0)));
      }
      p.turn("head", 4 * sin(age * 0.2F) + 26 * low, 8 * sin(age * 0.13F), 0).turn("jawR", 0, -5 - 5 * sin(age * 0.4F), 0).turn("jawL", 0, 5 + 5 * sin(age * 0.4F), 0);
      if (act == REEL) {
         p.turn("body", -16 * hold(t, 0, 3, 8, 14), 0, 0);
      }
      if (dying > 0) {
         p.turn("body", 0, 0, 180 * ramp(dying, 0, 0.35F)).move("body", 0, 0.3F * ramp(dying, 0, 0.3F) - 0.8F * ramp(dying, 0.5F, 1), 0);
      }
   }

   private static void halfshade(DeepArt.Pose p, float age, int act, float t, float stride, boolean open, float dying) {
      float thin = 1 - up(act, t, 20);
      p.turn("legR", 34 * stride, 0, 0).turn("legL", -34 * stride, 0, 0).turn("shinR", 16 * Math.abs(stride) + 6, 0, 0).turn("shinL", 16 * Math.abs(stride) + 6, 0, 0);
      p.turn("body", 5 + 1.5F * sin(age * 0.08F), 0, 0).turn("head", -4, 5 * sin(age * 0.05F), 2 * sin(age * 0.07F));
      p.turn("armR", 8 - 14 * stride, 0, -7).turn("armL", 8 + 14 * stride, 0, 7).turn("foreR", -24, 0, 0).turn("foreL", -24, 0, 0);
      if (thin > 0) {
         // asleep it is only a line in the air
         p.size("root", 1 - 0.86F * thin, 1, 1 - 0.3F * thin).turn("head", 24 * thin, 0, 0);
      }
      boolean change = act == GateS4Kin.Halfshade.CHANGE;
      if (act == GateS4Kin.Halfshade.CUT || change) {
         float at = change ? GateS4Kin.Halfshade.CUTS : 13, s = t - at + 13;
         float in = hold(s, 0, 9, 10.5F, 13), out = hold(s, 10.5F, 13, 17, 26);
         p.turn("armR", -120 * in - 62 * out, 40 * in - 46 * out, 0).turn("armL", -120 * in - 62 * out, -40 * in + 46 * out, 0).turn("body", -12 * in + 20 * out, 0, 0);
         if (change) {
            float gone = hold(t, 5, 13, 15, 22);
            p.size("root", 1 - 0.95F * gone, 1 + 0.25F * gone, 1 - 0.95F * gone);
         }
      }
      if (open) {
         p.turn("body", 22, 0, 6 * sin(age * 0.2F)).turn("head", 20, 0, 0).turn("armR", 14, 0, 0).turn("armL", 14, 0, 0);
      }
      if (act == REEL) {
         p.turn("body", -24 * hold(t, 0, 3, 8, 14), 0, 0);
      }
      if (dying > 0) {
         float k = ramp(dying, 0, 0.9F);
         p.size("root", Math.max(0.02F, 1 - k), 1 + 0.4F * k, 1);
      }
   }

   private static void gloamling(DeepArt.Pose p, float age, int act, float t, boolean open, float dying) {
      float rest = 1 - up(act, t, 16), beat = sin(age * 0.42F) * (1 - rest);
      p.move("body", 0, 0.08F * sin(age * 0.42F + 2) * (1 - rest) - 0.24F * rest, 0);
      float fold = rest;
      if (act == GateS4Kin.Gloamling.STOOP && t > 13 && t < 23) {
         fold = 0.8F;
         p.turn("body", 62, 0, 0);
         beat = 0;
      }
      p.turn("wingR", 0, 48 * fold, -(28 * beat + 6) * (1 - fold)).turn("wingL", 0, -48 * fold, (28 * beat + 6) * (1 - fold));
      p.turn("tipR", 0, 60 * fold, -26 * sin(age * 0.42F - 0.9F) * (1 - fold)).turn("tipL", 0, -60 * fold, 26 * sin(age * 0.42F - 0.9F) * (1 - fold));
      p.turn("tail", 8 * sin(age * 0.12F), 14 * sin(age * 0.09F) + 60 * rest, 0).turn("head", -4 + 24 * rest, 6 * sin(age * 0.07F), 0).turn("jaw", 5 + 3 * sin(age * 0.2F), 0, 0);
      if (act == GateS4Kin.Gloamling.SPIT) {
         float in = hold(t, 2, 14, 16, 18), out = hold(t, 16, 18, 21, 28);
         p.turn("body", -24 * in + 14 * out, 0, 0).turn("head", -22 * in + 18 * out, 0, 0).turn("jaw", 14 * in + 42 * out, 0, 0);
      }
      if (act == GateS4Kin.Gloamling.STOOP) {
         float in = hold(t, 0, 10, 12, 15);
         p.turn("body", -30 * in, 0, 0).turn("jaw", 26 * in, 0, 0);
      }
      if (open) {
         // it sticks by its teeth
         p.turn("body", 58 + 7 * sin(age * 0.9F), 0, 0).move("body", 0, 0.2F, 0).turn("wingR", 0, 10 * sin(age * 0.8F), -20).turn("wingL", 0, -10 * sin(age * 0.8F), 20);
      }
      if (dying > 0) {
         float k = ramp(dying, 0, 0.7F), s = 1 - ramp(dying, 0.6F, 1);
         p.turn("body", 30 * k, 200 * k, 0).move("body", 0, -0.4F * k, 0).size("root", Math.max(0.02F, s), Math.max(0.02F, s), Math.max(0.02F, s));
      }
   }

   private static void outrider(DeepArt.Pose p, float age, int act, float t, float stride, boolean open, float dying) {
      float kneel = 1 - up(act, t, 20);
      p.turn("legR", 28 * stride - 60 * kneel, 0, 0).turn("legL", -28 * stride - 60 * kneel, 0, 0).turn("shinR", 12 * Math.abs(stride) + 90 * kneel, 0, 0).turn("shinL", 12 * Math.abs(stride) + 90 * kneel, 0, 0);
      p.move("root", 0, -0.42F * kneel, 0).turn("body", 6 + 24 * kneel + sin(age * 0.07F), 0, 0).turn("head", 26 * kneel - 3, 5 * sin(age * 0.05F), 0);
      p.turn("coat0", 12 + 9 * sin(age * 0.3F), 0, 0).turn("coat1", 12 + 9 * sin(age * 0.3F + 1.4F), 0, 0).turn("strap", 14 + 12 * sin(age * 0.21F), 10 * sin(age * 0.13F), 0);
      p.turn("armR", 10 - 8 * stride, 0, 0).turn("foreR", -14, 0, 0).turn("pole", -10, 6, 0);
      if (act == GateS4Kin.Outrider.HOOK) {
         float in = hold(t, 0, 12, 15, 18), out = hold(t, 15, 18, 20, 30);
         p.turn("armR", 40 * in - 66 * out, 0, 0).turn("foreR", -20 * in + 10 * out, 0, 0).turn("pole", 6 * in + 50 * out, 0, 0).turn("body", 0, 34 * in - 30 * out, 0).move("pole", 0, 0, 1.7F * out).turn("armL", 0, -30 * (in + out), 0);
      }
      if (act == GateS4Kin.Outrider.HAUL) {
         float in = hold(t, 0, 14, 16, 18), round = ramp(t, 16, 24);
         p.turn("body", 0, -50 * in + 360 * round, 0).turn("armR", -60 * (in + hold(t, 16, 18, 24, 32)), 0, -40 * in).turn("pole", 40 * (in + hold(t, 16, 18, 24, 32)), 0, 0).turn("strap", 60 * round * (1 - ramp(t, 24, 34)), 0, 0);
      }
      if (open) {
         p.turn("body", 26, 0, 8 * sin(age * 0.18F)).turn("armL", 26, 0, 24).turn("head", 16, 0, 0);
      }
      if (act == REEL) {
         p.turn("body", -20 * hold(t, 0, 3, 8, 14), 0, 0);
      }
      if (dying > 0) {
         float k = ramp(dying, 0, 0.5F);
         p.turn("root", 86 * k * k, 0, 0).move("root", 0, 0.1F * k - 0.9F * ramp(dying, 0.7F, 1), 0);
      }
   }

   private static void noonleech(DeepArt.Pose p, float age, int act, float t, float walk, float step, boolean open, float dying, int seams) {
      float flat = 1 - up(act, t, 22), breath = sin(age * 0.09F), full = 1;
      if (act == GateS4Kin.Noonleech.DRAW) {
         float in = hold(t, 4, 12, 40, 44), out = hold(t, 41, 44, 48, 60);
         full += 0.16F * ramp(t, 8, 42) * (1 - ramp(t, 44, 54));
         p.turn("head", -14 * in + 16 * out, 0, 0).move("head", 0, 0, 0.35F * out).move("body", 0, 0, -0.3F * in + 0.7F * out);
         for (int i = 0; i < 3; i++) {
            float wide = 1 + 0.45F * in - 0.35F * out;
            p.size("t" + i, wide, wide, 1).turn("t" + i, 0, 0, age * 6 * in);
         }
      } else if (act == GateS4Kin.Noonleech.SPILL) {
         float puff = hold(t, 2, 6, 7, 10) + hold(t, 9, 13, 14, 17) + hold(t, 16, 20, 21, 25);
         full += 0.14F * puff;
         p.turn("head", -24 * puff, 0, 0);
      } else if (act == GateS4Kin.Noonleech.ROLL) {
         float in = ramp(t, 4, 20), roll = ramp(t, 24, 44);
         p.turn("body", 1080 * roll, 0, 0).move("body", 0, 0.12F * in * (1 - ramp(t, 44, 48)), -0.3F * hold(t, 4, 20, 23, 25));
         for (int i = 0; i < 10; i++) {
            float tuck = in * (1 - ramp(t, 44, 52));
            p.size("leg" + i, 1 - 0.8F * tuck, 1 - 0.8F * tuck, 1 - 0.8F * tuck);
         }
      } else if (act == GateS4Kin.Noonleech.SEAM) {
         full += 0.2F * hold(t, 0, 2, 4, 10) + 0.03F * sin(age * 1.6F);
      }
      p.size("body", (1 + 0.02F * breath) * full, (1 + 0.03F * breath) * full * (1 - 0.35F * flat), 1).move("body", 0, -0.35F * flat, 0);
      for (int i = 0; i < 3; i++) {
         // each quarter another seam stands open
         float g = 1 + 0.018F * seams + (i < seams - 1 ? 0.05F + 0.03F * sin(age * 0.3F + i) : 0) + (open ? 0.07F : 0);
         p.size("seam" + i, g, g, 1);
         if (act == SLEEP) {
            p.mode("seam" + i, 1);
         }
      }
      for (int i = 0; i < 10; i++) {
         p.turn("leg" + i, 0, 20 * walk * sin(step * 1.6F + i * 1.9F), (i % 2 * 2 - 1) * 12 * flat);
      }
      p.turn("head", 0, 7 * sin(age * 0.05F), 0);
      if (open && act != GateS4Kin.Noonleech.SEAM) {
         p.turn("body", 0, 0, 10 * sin(age * 0.2F)).turn("head", 18, 0, 0);
      }
      if (dying > 0) {
         float grow = 1 + 0.35F * ramp(dying, 0, 0.5F), gone = 1 - ramp(dying, 0.5F, 0.72F);
         p.size("root", Math.max(0.02F, grow * gone), Math.max(0.02F, grow * gone), Math.max(0.02F, grow * gone));
      }
   }

   private static void shed(DeepArt.Pose p, float age, int act, float t, float walk, boolean open, float dying) {
      float lie = 1 - up(act, t, 24), wind = sin(age * 0.07F);
      float low = lie, wide = 1, tall = 1;
      p.turn("rag", 10 + 9 * sin(age * 0.17F), 0, 0).turn("jaw", 8 + 5 * sin(age * 0.09F), 0, 0);
      p.turn("t0", 0, 9 * sin(age * 0.06F) + 16 * walk * sin(age * 0.25F), 0).turn("t1", 0, 14 * sin(age * 0.06F - 0.8F), 0);
      if (act == GateS4Kin.Shed.RING) {
         // it goes round its prey: here is nothing left of it but its skin's shadow
         float away = hold(t, 2, 12, 54, 60);
         low = Math.max(low, away);
         p.size("root", 1 - 0.98F * away, 1 - 0.98F * away, 1 - 0.98F * away);
      } else if (act == GateS4Kin.Shed.BILLOW) {
         float in = hold(t, 2, 20, 26, 30);
         wide = 1 + 0.42F * in;
         tall = 1 + 0.4F * in;
         low = ramp(t, 27, 30) * (1 - ramp(t, 58, 68));
         p.turn("jaw", 30 * in, 0, 0);
      } else if (act == GateS4Kin.Shed.WHIP) {
         float in = hold(t, 0, 10, 12, 14), out = hold(t, 12, 14, 18, 26);
         p.turn("mid", 0, 50 * in - 70 * out, 0).turn("high", 20 * out, 30 * in - 40 * out, 0).turn("top", 24 * out, 0, 0);
      }
      p.size("mid", wide, tall, wide);
      p.turn("low", 0, 5 * wind, 0).turn("mid", 4 + 5 * wind + 64 * low, 0, 0).turn("high", 6 * sin(age * 0.07F - 0.8F) + 12 * low, 6 * sin(age * 0.05F), 0).turn("top", 8 * sin(age * 0.07F - 1.6F) - 8 * low, 0, 0).turn("head", 6 * sin(age * 0.07F - 2.2F) - 40 * low, 8 * sin(age * 0.04F), 0);
      if (open && act != GateS4Kin.Shed.BILLOW) {
         p.turn("mid", 24, 0, 6 * sin(age * 0.2F)).turn("high", 22, 0, 0).turn("top", 20, 0, 0);
      }
      if (act == REEL) {
         p.turn("mid", -24 * hold(t, 0, 3, 8, 14), 0, 0);
      }
      if (dying > 0) {
         float k = ramp(dying, 0, 0.6F);
         p.size("root", 1 + 0.2F * k, Math.max(0.03F, 1 - k), 1 + 0.2F * k);
      }
   }

   // ---------------------------------------------------------------- Umbral

   /** What his head does by itself: rays, eyes, the light in his mouth. */
   private static void face(DeepArt.Pose p, float age, boolean open, float mouth) {
      for (int i = 0; i < 4; i++) {
         float w = 1 + 0.05F * sin(age * 0.07F + i * 1.6F) + (open ? 0.06F : 0);
         p.size("ray" + i, w, w, 1).turn("ray" + i, 0, 0, 1.4F * sin(age * 0.04F + i));
         p.size("fire" + i, 1 + 0.05F * sin(age * 0.23F + i * 2), 1 + 0.05F * sin(age * 0.23F + i * 2), 1);
      }
      p.turn("ring", 0, 0, age * 0.7F % 360).turn("jaw", 5 + 2 * sin(age * 0.06F) + 40 * mouth, 0, 0).size("glow", 1, (0.7F + 1.1F * mouth) * (1 + 0.08F * sin(age * 0.5F)), 1).turn("head", -9 * mouth, 0, 0);
      p.hide("burst");
   }

   private static void burst(DeepArt.Pose p, float age, float k) {
      if (k > 0) {
         p.mode("burst", 0).size("burst", k, k, k * (1 + 0.1F * sin(age * 0.9F))).turn("burst", 0, 0, age * 3);
      }
   }

   private static void umbral(DeepArt.Pose p, float age, int act, float t, float walk, float step, boolean open, boolean flies, float dying) {
      float breath = sin(age * 0.06F), mouth = 0, fly = flies ? 1 : 0, chin = 0;
      float hip = 0, body = 1.5F * breath, turn = 0, neckA = -4 + 2 * sin(age * 0.06F - 0.7F), neckB = 2 * sin(age * 0.06F - 1.4F), nod = 15 + 3 * sin(age * 0.06F - 2), look = 5 * sin(age * 0.023F);
      float armR = 0, armL = 0, liftR = 0, liftL = 0, tail = 0;
      float gait = step * 0.55F;
      armR += 24 * walk * sin(gait);
      armL += 24 * walk * sin(gait);
      liftR += 16 * walk * Math.max(0, sin(gait + 1.57F));
      liftL += 16 * walk * Math.max(0, -sin(gait + 1.57F));
      turn += 6 * walk * sin(gait);
      switch (act) {
         case WAKE -> {
            // out of the round and down in a long bow
            float k = 1 - ease(t / 62);
            p.move("root", 0, 44 * k * k + 10 * sin(k * Mth.PI), -58 * k);
            fly = Math.max(0, k * 1.6F - 0.3F);
            fly = Math.min(1, fly);
            mouth = hold(t, 62, 70, 82, 90);
            neckA -= 22 * mouth;
         }
         case REEL -> {
            float k = hold(t, 0, 4, 10, 18);
            neckA -= 20 * k;
            look += 24 * k * sin(age * 0.6F);
         }
         case TURN -> {
            float k = flies ? 0 : hold(t, 20, 26, 48, 60);
            mouth = k;
            neckA -= 26 * k;
            body -= 8 * k;
            liftR += 34 * k;
            liftL += 34 * k;
         }
         case GateS4Umbral.BITE -> {
            float in = hold(t, 0, 12, 16, 20), out = hold(t, 16, 20, 25, 38);
            neckA += -30 * in + 44 * out;
            neckB += -16 * in + 24 * out;
            nod += 38 * in - 40 * out;
            body += 8 * out;
            mouth = Math.max(hold(t, 4, 12, 18, 20), 0);
         }
         case GateS4Umbral.RAKE -> {
            float inR = hold(t, 0, 12, 15, 18), outR = hold(t, 15, 18, 21, 28), inL = hold(t, 18, 28, 31, 34), outL = hold(t, 31, 34, 38, 48);
            liftR += 58 * inR + 14 * outR;
            liftL += 58 * inL + 14 * outL;
            armR += -34 * inR + 66 * outR;
            armL += 34 * inL - 66 * outL;
            turn += -24 * inR + 34 * outR + 24 * inL - 34 * outL;
            body += 10 * (outR + outL);
            look += 16 * (inR - outR) - 16 * (inL - outL);
         }
         case GateS4Umbral.TAIL -> {
            tail = hold(t, 2, 20, 22, 26);
            turn += 26 * hold(t, 2, 18, 24, 40);
            look -= 26 * hold(t, 2, 18, 24, 40);
         }
         case GateS4Umbral.DUSK -> {
            float in = hold(t, 2, 18, 22, 26), b = GateS4Umbral.breath(t);
            mouth = hold(t, 10, 22, 58, 66);
            neckA -= 26 * in - 12 * mouth;
            nod += 12 * mouth;
            if (b > -90) {
               turn -= b * 0.35F;
               look -= b * 0.65F;
            }
         }
         case GateS4Umbral.SWALLOW -> {
            float in = hold(t, 2, 14, 56, 60), held = hold(t, 60, 66, 82, 92);
            mouth = Math.max(hold(t, 8, 16, 57, 60) * 1.25F, 0.3F * held);
            neckA += 24 * in + 10 * hold(t, 57, 60, 63, 70) - 20 * held;
            neckB += 16 * in;
            nod -= 18 * in - 8 * held;
            body += 1.5F * in * sin(age * 0.8F);
         }
         case GateS4Umbral.DOWN -> chin = hold(t, 0, 7, 40, 50);
         case GateS4Umbral.TOTALITY -> tail = 0;
         default -> {
         }
      }
      if (chin > 0) {
         hip += 12 * chin;
         neckA += 58 * chin;
         neckB += 34 * chin;
         nod -= 100 * chin;
         mouth = Math.max(mouth, chin * (0.75F + 0.12F * sin(age * 0.2F)));
         armR -= 20 * chin;
         armL += 20 * chin;
      }
      if (fly > 0) {
         // stretched out in the air, arms down and back
         hip += 66 * fly;
         p.move("root", 0, 1.6F * fly, 0);
         neckA += -20 * fly + 6 * fly * sin(age * 0.12F);
         neckB -= 22 * fly;
         nod -= 34 * fly;
         armR -= 34 * fly;
         armL += 34 * fly;
      }
      p.turn("hip", hip, 0, 0).turn("body", body, turn, 0).turn("neckA", neckA, look * 0.4F, 0).turn("neckB", neckB, look * 0.6F, 0);
      face(p, age, open, mouth);
      p.turn("head", nod, 0, 0).turn("crown", nod, 0, 0);
      p.turn("armR", 0, armR, -liftR).turn("armL", 0, armL, liftL).turn("foreR", 0, 0, liftR * 0.5F).turn("foreL", 0, 0, -liftL * 0.5F);
      for (int i = 0; i < 7; i++) {
         float curl = act == GateS4Umbral.TOTALITY && t > 30 ? 26 : 0;
         p.turn("t" + i, (i == 0 ? -hip : 0) + (i < 3 ? 22 : 8) * tail + 4 * fly * sin(age * 0.14F - i * 0.7F), (4 + 5 * walk + 5 * fly) * sin(age * 0.055F - i * 0.75F) + curl, 0);
      }
      for (int i = 0; i < 3; i++) {
         p.move("plate" + i, 0, 0, 0.05F + 0.04F * sin(age * 0.06F + i) + (open ? 0.12F : 0));
      }
      p.size("core", 1, 1, 1 + 0.05F * sin(age * 0.12F));
      if (dying > 0) {
         burst(p, age, ramp(dying, 0.1F, 0.6F));
         p.turn("neckA", 40 * ramp(dying, 0, 0.5F), 0, 0);
      }
   }

   private static void maw(DeepArt.Pose p, float age, int act, float t, boolean open, float dying) {
      float mouth = 0, nod = 3 * sin(age * 0.05F), look = 6 * sin(age * 0.031F), roll = 3 * sin(age * 0.04F), y = 0.1F * sin(age * 0.07F), z = 0;
      switch (act) {
         case TURN -> {
            mouth = hold(t, 96, 106, 114, 120);
            nod -= 26 * mouth;
         }
         case REEL -> look += 26 * hold(t, 0, 4, 10, 18) * sin(age * 0.6F);
         case GateS4Umbral.BITE -> {
            float in = hold(t, 0, 12, 16, 20), out = hold(t, 16, 20, 25, 38);
            nod += -24 * in + 12 * out;
            z = (-1.6F * in + 1.2F * out) / 1.5F;
            y += 0.8F * in / 1.5F;
            mouth = hold(t, 4, 12, 18, 20);
         }
         case GateS4Umbral.RAKE -> {
            float inR = hold(t, 0, 12, 15, 18), outR = hold(t, 15, 18, 21, 28), inL = hold(t, 18, 28, 31, 34), outL = hold(t, 31, 34, 38, 48);
            look += 58 * (inR - outR) - 58 * (inL - outL);
            roll += 26 * (inR - outR) - 26 * (inL - outL);
            z = 0.8F * (outR + outL);
            y -= 0.35F * (outR + outL);
            mouth = 0.4F * (outR + outL);
         }
         case GateS4Umbral.DUSK -> {
            float in = hold(t, 2, 18, 22, 26), b = GateS4Umbral.breath(t);
            mouth = hold(t, 10, 22, 58, 66);
            nod += -26 * in + 8 * mouth;
            look -= b > -90 ? b : 0;
         }
         case GateS4Umbral.SWALLOW -> {
            float in = hold(t, 2, 14, 56, 60), held = hold(t, 60, 66, 82, 92);
            mouth = Math.max(hold(t, 8, 16, 57, 60) * 1.25F, 0.3F * held);
            nod += 6 * in - 24 * held;
            roll += 2 * in * sin(age * 0.9F);
         }
         case GateS4Umbral.HEADFALL -> {
            float in = hold(t, 0, 12, 18, 26), down = hold(t, 24, 26, 68, 76);
            nod += -34 * in + 4 * down;
            y -= 0.45F * down;
            roll += 9 * down;
            mouth = Math.max(0.6F * in, down * (0.8F + 0.12F * sin(age * 0.2F)));
         }
         case GateS4Umbral.SHUDDER -> {
            mouth = hold(t, 2, 10, 60, 80);
            nod -= 24 * mouth;
            roll += 7 * mouth * sin(age * 1.1F);
         }
         default -> {
         }
      }
      p.move("body", 0, y, z).turn("body", nod, look, roll).size("core", 1 + 0.03F * sin(age * 0.2F), 1 + 0.03F * sin(age * 0.2F), 1);
      face(p, age, open, mouth);
      if (dying > 0) {
         float gone = 1 - ramp(dying, 0.82F, 1);
         p.turn("body", -30 * ramp(dying, 0, 0.3F), 0, 5 * sin(age * 1.3F)).turn("jaw", 26 * ramp(dying, 0, 0.3F), 0, 0).size("root", Math.max(0.02F, gone), Math.max(0.02F, gone), Math.max(0.02F, gone));
         burst(p, age, 1.6F * ramp(dying, 0.12F, 0.8F));
      }
   }
}
