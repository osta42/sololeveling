package com.sololeveling.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.sololeveling.FloorMob;
import com.sololeveling.FloorProp;
import com.sololeveling.GateC8;
import com.sololeveling.GateRoll;
import java.util.ArrayList;
import java.util.List;
import org.joml.Vector3f;

/**
 * The Night Train as it is seen. The train stands; the land goes by. All of it hangs on one number, {@link #gone}: how far
 * the train has come. It only ever grows, by the speed the track is told, on each hunter's own screen, so nothing can jitter.
 */
final class GateC8Art extends FloorArt {
   private static final float LONG = 60;
   private static final int SLOTS = 7;
   /** Where a stretch of land comes in, far ahead. */
   private static final float FIRST = -190;
   private static final String[] LANDS = {"woods", "bridge", "pass", "", "heights", "fields", "fields"};
   private static float clock, last = -1;
   private static double gone;
   private static float speed = (float)GateC8.SPEED;
   /** Which land began at which distance, the newest last. */
   private static final List<double[]> CHANGES = new ArrayList<>();

   private static boolean red() {
      GateRoll.Roll roll = roll();
      return roll != null && roll.red();
   }

   // ---------------------------------------------------------------- how far it has come

   private static void rolls(int state, float since) {
      speed = (float)GateC8.speed(state, since);
      float passed = clock - last;
      if (last < 0 || passed < 0 || passed > 60) {
         gone = clock * GateC8.SPEED;
         CHANGES.clear();
      } else {
         gone += speed * passed;
      }
      last = clock;
      int land = mood();
      if (land == GateC8.TUNNEL) {
         return;
      }
      if (moodSince() > 300 && !CHANGES.isEmpty() && CHANGES.get(CHANGES.size() - 1)[1] != land) {
         // it has been so for long: whoever only now sees it finds no other land
         CHANGES.clear();
      }
      // coming out of the tunnel all of it is new: nobody saw it change
      if (CHANGES.isEmpty() || land == GateC8.HEIGHTS && CHANGES.get(CHANGES.size() - 1)[1] != land) {
         CHANGES.clear();
         CHANGES.add(new double[] {-1e9, land});
      } else if (!LANDS[(int)CHANGES.get(CHANGES.size() - 1)[1]].equals(LANDS[land])) {
         CHANGES.add(new double[] {gone, land});
      }
   }

   private static float place(int slot) {
      return (float)((slot * LONG + gone) % (SLOTS * LONG)) + FIRST;
   }

   /** What lies on this stretch: whatever the land was when it came in. */
   private static String land(int slot) {
      double from = gone - (place(slot) - FIRST);
      int land = CHANGES.isEmpty() ? mood() : (int)CHANGES.get(0)[1];
      for (double[] change : CHANGES) {
         if (change[0] <= from) {
            land = (int)change[1];
         }
      }
      return LANDS[land];
   }

   // ---------------------------------------------------------------- its air

   /** How far the morning has come. */
   private static float day() {
      return mood() == GateC8.ARRIVED ? 1 : mood() == GateC8.MORNING ? ramp(moodSince(), 10, 260) : 0;
   }

   private static float under() {
      return mood() == GateC8.TUNNEL ? ramp(moodSince(), 0, 6) : mood() == GateC8.HEIGHTS ? 1 - ramp(moodSince(), 0, 14) : 0;
   }

   private static int alpha(int colour, double share) {
      return (int)(255 * Math.clamp(share, 0, 1)) << 24 | colour & 0xFFFFFF;
   }

   @Override
   void sky(GateSky sky) {
      float d = day(), n = 1 - d;
      boolean red = red(), high = mood() == GateC8.HEIGHTS;
      int foot = GateSky.mix(red ? 0x3A2230 : 0x26324E, 0xC8B2A4, d), low = GateSky.mix(red ? 0x4A2836 : 0x3A4A6E, 0xF4CFA4, d), mid = GateSky.mix(0x1C2748, 0xC9B3BE, d), top = GateSky.mix(0x080D1E, 0x6F8DB8, d);
      sky.dome(foot, low, mid, GateSky.mix(0x101833, 0x93A5C4, d), top);
      if (n > 0.02F) {
         sky.stars(high ? 900 : 520, alpha(0xDDE6FF, 0.85 * n), 0.32);
         int moon = red ? 0xE8503C : 0xF2F0E2, ring = red ? 0x8E2A24 : 0x8FA6DA;
         sky.bank(7, 12, 5, alpha(0x55658E, 0.30 * n), 0.10, 5);
         sky.bank(19, 27, 8, alpha(0x2C3858, 0.34 * n), 0.18, 11);
         sky.disc(150, 21, 3.6, alpha(moon, n), 20, alpha(ring, 0.42 * n));
      }
      if (d > 0.02F) {
         sky.disc(-90, 3 + 7 * d, 2.6, alpha(0xFFF4DC, d), 32, alpha(0xFFC888, 0.6 * d));
         sky.curtain(-160, -20, 0.5, 12, alpha(0xFFC48C, 0.6 * d), 1.2, 0.02, 3);
         sky.bank(14, 20, 6, alpha(0xE8B8A0, 0.5 * d), 0.08, 9);
         sky.bank(28, 35, 8, alpha(0xD8C0CC, 0.35 * d), 0.12, 21);
      }
      // mountains that keep up with the train
      double sink = high ? -9 : 0;
      sky.bank(-20 + sink, 7 + sink, 7, 0xFF000000 | GateSky.mix(red ? 0x4A3444 : 0x46567C, 0xB8A6B4, d), 0.02 * speed, 2);
      sky.bank(-20 + sink, 3 + sink, 5, 0xFF000000 | GateSky.mix(red ? 0x34243A : 0x303D60, 0x9C97A4, d), 0.05 * speed, 7);
      sky.bank(-26 + sink, -2 + sink, 3, 0xFF000000 | GateSky.mix(0x222C48, 0x8D9584, d), 0.10 * speed, 13);
   }

   @Override
   int fog() {
      int night = red() ? 0x33202E : 0x222E4B;
      return GateSky.mix(GateSky.mix(night, 0xE2C8B0, day()), 0x08080C, under()) & 0xFFFFFF;
   }

   @Override
   float fogNear() {
      return 60 - 30 * under();
   }

   @Override
   float fogFar() {
      return 200 - 60 * day() - 60 * under();
   }

   /** Blue where only the moon is, amber beside a lamp. */
   @Override
   void light(float lit, float sky, Vector3f colours) {
      float k = ramp(lit, 0.12F, 0.80F), d = day(), u = 1 - 0.45F * under();
      boolean red = red();
      float r = red ? 0.46F : 0.40F, g = red ? 0.38F : 0.48F, b = red ? 0.52F : 0.68F;
      r += (0.95F - r) * d;
      g += (0.85F - g) * d;
      b += (0.78F - b) * d;
      colours.set((r * (1 - k) + 1.10F * k) * u, (g * (1 - k) + 0.90F * k) * u, (b * (1 - k) + 0.62F * k) * u);
   }

   // ---------------------------------------------------------------- who is here

   @Override
   void pose(FloorMob mob, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int act, float t, float walk, float step, float dying) {
      GateC8Moves.pose(mob, shape, p, age, act, t, walk, step, dying);
   }

   // ---------------------------------------------------------------- what is here

   @Override
   void pose(FloorProp prop, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int state, float since) {
      clock = prop.level().getGameTime() % 72000L + partial;
      switch (shape) {
         case "track" -> {
            rolls(state, since);
            for (int i = 0; i < SLOTS; i++) {
               p.move("s" + i, 0, 0, place(i));
            }
         }
         case "woods", "bridge", "pass", "heights", "fields" -> {
            for (int i = 0; i < SLOTS; i++) {
               p.move("s" + i, 0, 0, place(i));
               if (!land(i).equals(shape)) {
                  p.hide("s" + i);
               }
            }
         }
         case "tunnel" -> p.move("bore", 0, 0, -96 + (float)GateC8.FASTER * since);
         case "station" -> {
            double left = state == 1 ? 0 : GateC8.SPEED * (Math.max(0, GateC8.SLOWFROM - since) + sq(1 - Math.clamp((since - GateC8.SLOWFROM) / (GateC8.STOPS - GateC8.SLOWFROM), 0, 1)) * (GateC8.STOPS - GateC8.SLOWFROM) / 2);
            for (String b : new String[] {"platform", "slabs", "house"}) {
               p.move(b, 0, 0, (float)-left);
            }
            if (state == 1) {
               p.hide("slabs");
            }
         }
         case "hall" -> hall(p, state);
         case "smoke" -> smoke(p);
         case "flakes" -> flakes(p);
         case "gauge" -> gauge(p, state, since);
         case "lost" -> lost(p, state, since);
         case "third", "diners" -> {
            for (int i = 0; i < 16; i++) {
               // everybody rocks with the train, and breathes at their own pace
               p.turn("z" + i, 1.2F * sin(clock * 0.21F), 0, 1.4F * sin(clock * 0.13F)).turn("z" + i + "h", 10 + 5 * sin(clock * (0.045F + 0.004F * (i % 5)) + i * 2), 0, 5 * sin(clock * 0.13F + 0.6F) + 8 * sin(i * 3.1F));
            }
         }
         case "walkers" -> walkers(p, since);
         case "cord" -> {
            float swing = state == 1 ? 26 * sin(since * 0.6F) * Math.max(0, 1 - since / 50) : 2.5F * sin(clock * 0.13F);
            p.turn("pull", swing * 0.5F, 0, swing).move("pull", 0, state == 1 ? -0.5F * hold(since, 0, 2, 6, 14) : 0, 0);
            float wink = 1 + 0.35F * Math.max(0, sin(clock * 0.16F));
            p.size("shine", wink, wink, wink);
            if (state != 0) {
               p.hide("shine");
            }
         }
         case "taillamp" -> {
            float beat = state == 0 ? 0.95F : state == 1 ? 0.8F + 0.12F * sin(clock * 0.3F) : 0.55F + 0.3F * sin(clock * 0.7F);
            if (state >= 3) {
               p.hide("flame");
            } else {
               p.hide("dim").size("flame", beat, beat, beat);
            }
         }
         case "case" -> thrown(p, state / 10.0F, since);
         case "caps" -> {
            for (int i = 0; i < 3; i++) {
               if (i != state) {
                  p.hide("c" + i);
               }
            }
            float k = ramp(since, 0, 9);
            p.move("c" + state, 0, 3.2F * (1 - k) * (0.4F + k), 0).turn("c" + state, 360 * (1 - k), 0, 0);
            if (since > 9 && (int)(since / (since > 16 ? 1.5F : 3)) % 2 == 0) {
               p.size("c" + state, 1.12F, 1.12F, 1.12F);
            }
         }
         case "dog" -> dog(p, state, since);
         case "wreck" -> wreck(p, since);
         case "lordsits" -> GateC8Moves.sits(p, clock);
         default -> {
         }
      }
   }

   private static double sq(double x) {
      return x * x;
   }

   /** Fittings that go with their carriage, and all the wheels: they turn by the way, not by the clock. */
   private static void hall(DeepArt.Pose p, int state) {
      boolean over = (state & GateC8.OVER) != 0, torn = (state & GateC8.TORN) != 0;
      for (int c = 0; c < 5; c++) {
         boolean left = c < 3 && (state & 1 << c) != 0;
         if (left) {
            p.hide("car" + c);
         }
         for (int w = 0; w < 4; w++) {
            if (left) {
               p.hide("w" + c + w);
            } else {
               p.turn("w" + c + w, turn(1), 0, 0);
            }
         }
      }
      if (over || (state & 2) != 0) {
         p.hide("third");
      }
      if (over || (state & 4) != 0) {
         p.hide("dining");
      }
      if (!over || (state & 2) != 0) {
         p.hide("mail");
      }
      if (!over || (state & 4) != 0) {
         p.hide("goods");
      }
      if (torn) {
         p.hide("ceiling");
      }
      float a = turn(3.4F), r = (float)Math.toRadians(a);
      for (int k = 0; k < 4; k++) {
         p.turn("drive" + k, a, 0, 0);
      }
      p.turn("pilot", turn(1.3F), 0, 0);
      p.move("rodL", 0, 1.5F * (float)Math.cos(r), 1.5F * (float)Math.sin(r)).move("rodR", 0, -1.5F * (float)Math.sin(r), 1.5F * (float)Math.cos(r));
   }

   /** Degrees a wheel of this radius has turned: the train goes north, so the ground pulls its foot south. */
   private static float turn(float radius) {
      return (float)(-Math.toDegrees(gone / radius) % 360);
   }

   /** Out of the funnel and back over all of them; when the train stands it goes straight up. */
   private static void smoke(DeepArt.Pose p) {
      float fast = Math.clamp(speed / (float)GateC8.SPEED, 0, 1.2F);
      boolean hidden = mood() == GateC8.TUNNEL;
      for (int i = 0; i < 26; i++) {
         float k = (clock * 0.0085F + i / 26.0F) % 1.0F, far = (float)Math.pow(k, 1.35);
         String b = k < 0.10F ? "w" + i : "p" + i;
         p.hide(k < 0.10F ? "p" + i : "w" + i);
         if (hidden) {
            p.hide(b);
            continue;
         }
         float z = -76 + 175 * far * fast, y = 1.5F + (15 + 22 * (1 - fast)) * (float)Math.pow(k, 0.72) + 1.5F * sin(i * 2.3F), size = (2.2F + 5.9F * k) * hold(k, 0, 0.012F, 0.80F, 1.0F);
         p.move(b, (3 + 9 * k) * fast * sin(i * 1.7F + 0.6F) * 0.6F + 7 * k, y, z).size(b, size, size * 0.8F, size * (1 + 0.5F * fast)).turn(b, 0, i * 57 + 40 * k, 0);
      }
      for (int i = 0; i < 12; i++) {
         float k = (clock * 0.021F + i * 0.083F) % 1.0F;
         if (hidden || fast < 0.3F) {
            p.hide("k" + i);
            continue;
         }
         float size = 1 - k;
         p.move("k" + i, 3 * sin(i * 2.9F) * k + 2 * k, 1 + 9 * (float)Math.sqrt(k) + 1.4F * sin(i * 5.1F + clock * 0.1F) * k, -76 + 95 * k * fast).size("k" + i, size, size, size);
      }
   }

   private static void flakes(DeepArt.Pose p) {
      boolean none = mood() == GateC8.TUNNEL || day() > 0.35F;
      for (int i = 0; i < 14; i++) {
         if (none) {
            p.hide("f" + i);
            continue;
         }
         float z = (float)((gone * 1.06F + i * 21) % 294) - 170;
         p.move("f" + i, 0, 1.4F * sin(clock * 0.03F + i * 2) - 0.02F * z, z).size("f" + i, 1, 1, 0.4F + 0.8F * speed);
      }
   }

   /** 0: a beam as high as a hunter's head over the saloon's floor. 1: over the roofs. */
   private static void gauge(DeepArt.Pose p, int state, float since) {
      float z = (since - GateC8.GAUGE) * (float)GateC8.SPEED, base = state == 1 ? -10.6F : -1.6F;
      p.move("frame", 0, base, z).move("beam", 0, 0, z).turn("beam", -7 * sin(since * 0.3F) * 0.4F, 0, 0);
      p.move("chains", 0, 1, z).size("chains", 1, 15.4F + base, 1);
   }

   /** Under 10: it is left behind. From 10 on: it comes after them into the station. */
   private static void lost(DeepArt.Pose p, int state, float since) {
      int kind = state % 10;
      float z;
      if (state < 10) {
         // for a moment it still keeps up; at the end it stands on the line and the line goes away
         float t = Math.max(0, since - 3);
         z = t < 70 ? t * t * (float)GateC8.SPEED / 140 : (t - 35) * (float)GateC8.SPEED;
         p.turn("car", 0, 0, 0.8F * sin(since * 0.3F) * Math.max(0, 1 - since / 60));
      } else {
         z = 150 * (float)sq(1 - ramp(since, 0, 44)) + 0.12F * hold(since, 43, 45, 46, 52);
      }
      p.move("car", 0, 0, z);
      boolean lit = kind == 1 || kind == 3, open = kind == 4;
      p.hide(lit ? "shut" : "lit");
      if (open) {
         p.hide("house").hide("shut").hide("lit");
      } else {
         p.hide("open");
      }
      if (kind != 0) {
         p.hide("tail");
      }
   }

   /** They get out, look about them, and go to the doors with the day behind them. */
   private static void walkers(DeepArt.Pose p, float since) {
      for (int i = 0; i < 12; i++) {
         String b = "m" + i;
         float t = since - 4 - i * 5.5F, out = 30 + (i * 17) % 50, door = out < 54 ? 24 : 80, stand = 18, side = 10.2F, x, z = out, yaw = -90;
         if (t < 0) {
            p.hide(b);
            continue;
         }
         float a = ramp(t, 0, stand);
         x = 8.2F + (side - 8.2F) * a;
         float walks = t < stand ? 1 : 0, wait = stand + 10 + 6 * (i % 3);
         if (t >= wait) {
            // straight for the door, at a walk
            float dx = 22.6F - side, dz = door - out, far = (float)Math.sqrt(dx * dx + dz * dz), k = (t - wait) * 0.17F / far;
            if (k >= 1) {
               p.hide(b);
               continue;
            }
            x = side + dx * k;
            z = out + dz * k;
            yaw = (float)Math.toDegrees(Math.atan2(dx, dz));
            walks = 1;
         } else if (t > stand) {
            yaw = -90 + 50 * sin((t - stand) * 0.12F);
         } else {
            yaw = 90;
         }
         if (t > stand && t < wait) {
            yaw = 90 + 60 * sin((t - stand) * 0.3F);
         }
         float leg = 30 * sin(t * 0.55F + i) * walks;
         p.move(b, x, 0.03F * Math.abs(sin(t * 0.55F + i)) * walks, z).turn(b, 0, yaw, 0);
         p.turn(b + "legL", leg, 0, 0).turn(b + "legR", -leg, 0, 0).turn(b + "armL", -leg * 0.4F, 0, 0).turn(b + "armR", leg * 0.8F, 0, 0);
      }
   }

   /** Thrown so far along +z in twenty ticks, over and over; then it bursts. */
   private static void thrown(DeepArt.Pose p, float far, float since) {
      float k = Math.min(1, since / 20);
      if (k < 1) {
         p.move("whole", 0, 2.4F * (1 - k) + 9 * k * (1 - k), far * k).turn("whole", 0, 40, 0).turn("whole", 500 * k, 0, 0);
         for (int i = 0; i < 7; i++) {
            p.hide("b" + i);
         }
         return;
      }
      p.hide("whole");
      float t = since - 20, sink = ramp(t, 50, 70);
      for (int i = 0; i < 7; i++) {
         float a = i * 0.9F, r = 1.3F * ramp(t, 0, 9);
         p.move("b" + i, r * sin(a), (float)Math.max(0, 1.6F * Math.min(t, 12) / 12 * (1 - Math.min(t, 12) / 12) * 4) - 0.3F * sink - 0.18F, far + r * (float)Math.cos(a)).turn("b" + i, 200 * (1 - ramp(t, 0, 12)), i * 50, 0);
      }
   }

   /** 0 asleep. 1 awake in its basket. 2 on the platform. */
   private static void dog(DeepArt.Pose p, int state, float since) {
      if (state == 2) {
         p.hide("basket").hide("gift").hide("lies").hide("liestail").hide("lieshead").hide("eyes");
         p.turn("sitstail", 0, 34 * sin(clock * 0.75F), 0).turn("sitshead", -14 + 5 * sin(clock * 0.05F), 14 * sin(clock * 0.04F), 10 * hold(since % 90, 40, 46, 60, 66));
         return;
      }
      p.hide("sits").hide("sitstail").hide("sitshead");
      p.size("lies", 1, 1 + 0.035F * sin(clock * 0.07F), 1);
      if (state == 0) {
         p.hide("eyes").hide("gift").turn("lieshead", 12, 0, 0).turn("liestail", 0, 0, 0);
      } else {
         float up = ramp(since, 2, 12);
         p.turn("lieshead", 12 - 30 * up, 16 * sin(clock * 0.05F) * up, 8 * sin(clock * 0.07F) * up).move("lieshead", 0, 0.12F * up, 0).turn("liestail", 0, 30 * Math.max(0, sin(clock * 0.8F)) * up, 0);
         p.move("gift", 0, 0.5F * hold(since, 14, 18, 18, 24) - 0.12F * ramp(since, 18, 24), 0.55F * ramp(since, 14, 24));
         if (since < 14) {
            p.hide("gift");
         }
      }
   }

   private static void wreck(DeepArt.Pose p, float since) {
      for (int i = 0; i < 12; i++) {
         float t = since - (i / 2) * 1.0F;
         if (t < 0) {
            continue;
         }
         float side = i % 2 == 0 ? -1 : 1;
         p.move("k" + i, side * 0.16F * t, 0.55F * t - 0.02F * t * t, 0.09F * t * t).turn("k" + i, 9 * t, side * 3 * t, side * 7 * t);
      }
   }
}
