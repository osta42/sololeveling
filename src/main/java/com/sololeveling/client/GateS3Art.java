package com.sololeveling.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.sololeveling.FloorMob;
import com.sololeveling.FloorProp;
import com.sololeveling.GateLord;
import com.sololeveling.GateRoll;
import com.sololeveling.GateS3;
import com.sololeveling.GateS3Deep;
import com.sololeveling.GateS3Fathom;
import com.sololeveling.GateS3Sea;
import com.sololeveling.HallMath;
import net.minecraft.util.Mth;
import org.joml.Vector3f;

/** How the Parted Sea moves (docs/gates/s3-parted-sea.md): the walls from the same arithmetic the server throws hunters back with, all that swims in them, the six creatures and Old Fathom; and its sky, before and after. */
final class GateS3Art extends FloorArt {
   private static final int SHIELD = GateLord.TURN;
   /** Where "seatop", "deep" and "lamp" stand. */
   private static final double PY = 13, PZ = -28;
   /** What the five parts were last told, for what swims in them. */
   private final double[] caps = new double[GateS3Sea.SLICES];
   private int arr;
   private double hx, hy, hz;
   private boolean stands, child;

   GateS3Art() {
      java.util.Arrays.fill(this.caps, GateS3Sea.OPEN);
   }

   private static double hash(int a, int b) {
      return HallMath.hash(a, b, 33);
   }

   private static boolean red() {
      GateRoll.Roll roll = roll();
      return roll != null && roll.red();
   }

   /** 0 in the grey before day, 1 in the morning after. */
   private static float morning() {
      return mood() == GateS3.MORNING ? ramp(moodSince(), 0, 80) : 0;
   }

   /** How dark it is: Crush Depth, and the water overhead. */
   private static float dark() {
      return switch (mood()) {
         case GateS3.CRUSHED -> ramp(moodSince(), 0, 24) * 0.8F;
         case GateS3.DUSK -> 0.25F;
         case GateS3.UNDER -> 0.6F * ramp(moodSince(), 0, 14) - 0.35F * ramp(moodSince(), 30, 80);
         default -> 0;
      };
   }

   private double cap(double z) {
      return this.caps[GateS3Sea.slice(z)];
   }

   // ---------------------------------------------------------------- things

   @Override
   void pose(FloorProp prop, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int state, float since) {
      switch (shape) {
         case "sea1", "sea2", "sea3", "sea4", "sea5" -> this.sea(p, shape.charAt(3) - '1', age, state, since);
         case "seatop" -> this.top(p, age);
         case "hall" -> this.hall(prop, p, age, state);
         case "deep" -> this.deep(p, age);
         case "lamp" -> this.lamp(p, age, state, since);
         case "weir" -> {
            float r = state == 0 ? 0 : ramp(since, 0, 60);
            p.move("west", -15.5F * r + 0.06F * sin(age * 0.07F), 0, 0).move("east", 15.5F * r + 0.06F * sin(age * 0.06F + 2), 0, 0);
            if (r >= 1) {
               p.hide("west").hide("east");
            }
         }
         case "pump" -> {
            float every = phase() == 2 ? 45 : phase() == 3 ? 30 : 60, a = state == 0 ? sin(age / every * 6.2832F) : state == 1 ? -0.55F : -0.55F + 0.9F * hold(since, 0, 16, 20, 44);
            p.turn("beam", 0, 0, 15 * a).move("rodL", 0, -0.18F * a, 0).move("rodR", 0, 0.18F * a, 0).turn("wheel", 0, 0, state == 0 ? age * 360 / every : 0).turn("needle", 0, 0, state == 0 ? 60 * a : 110);
         }
         case "shot" -> p.turn("wheel", 0, 120 * (state - 1 + ramp(since, 0, 10)), 0).move("wheel", 0, phase() >= 3 ? 0.1F : 0, 0);
         case "small" -> this.small(p, age, state, since);
         case "lane" -> {
            float wide = (state & 255) / 10.0F, l = Math.max(0.5F, (state >> 8 & 255) / 4.0F), ticks = Math.max(1, state >> 16 & 255), side = (wide - 1) / 2;
            float in = Math.min(1, since / ticks), up = Math.min(1, since / 4);
            p.size("fill", wide, 1, Math.max(0.02F, l * in)).move("left", -side, 0, 0).size("left", 1, 1, l * up).move("right", side, 0, 0).size("right", 1, 1, l * up);
            p.move("end", 0, 0, l - 1).size("end", wide, 1, 1);
            for (int i = 0; i < 4; i++) {
               p.move("dart" + i, 0, 0.02F, (since * 0.42F + i * l / 4) % l);
            }
            if (since > ticks + 1) {
               p.hide("fill");
            }
         }
         case "needle" -> {
            boolean ball = (state >> 16 & 1) != 0;
            float warn = state & 255, l = state >> 8 & 255, z = since < warn ? -0.9F + 0.5F * ramp(since, warn * 0.4F, warn) : (since - warn) * (ball ? 1.4F : 0.9F);
            p.hide(ball ? "fish" : "ball").move("fish", 0, 0, z).move("ball", 0, 0.4F, z).turn("ball", 0, 0, since * 24).turn("aftn", 0, 16 * sin(age * 1.4F), 0).turn("fluken", 0, 24 * sin(age * 1.4F - 1), 0);
            if (since > warn && z > l + 1.5F) {
               p.hide("root");
            }
         }
         case "thread" -> p.size("line", 1, 1, state / 4.0F).move("line", 0, 0.03F * sin(age * 0.5F), 0).mode("line", since > 62 && (int)(since / 3) % 2 == 0 ? 1 : 0);
         case "wave" -> {
            float warn = state;
            p.size("wave", 1, 0.04F + 0.96F * ramp(since, 6, warn), 1).move("wave", 0, 0.12F * sin(age * 0.3F), since < warn ? 0 : (since - warn) * 0.45F);
         }
         case "foamline" -> this.foam(p, age, state, since);
         case "veil" -> this.veil(p, age, state, since);
         case "net" -> {
            if (state == 0) {
               float f = ramp(since, 0, 14);
               p.size("net", 0.3F + 0.7F * f, 1, 0.3F + 0.7F * f).move("net", 0, 7 * (1 - f * f), 0).turn("net", 0, 90 * (1 - f), 0);
            } else {
               p.size("net", 0.62F, 1.5F + 0.1F * sin(age * 0.9F), 0.62F);
            }
         }
         default -> {
         }
      }
   }

   /** Puts every slice of both walls where the sea's edge is now. Neighbours share their edges, so no gap shows. */
   private void sea(DeepArt.Pose p, int part, float age, int state, float since) {
      boolean red = red();
      for (int k = GateS3Sea.first(part); k < GateS3Sea.first(part + 1); k++) {
         double cap = GateS3Sea.cap(state, since, k);
         this.caps[k] = cap;
         for (int side = -1; side <= 1; side += 2) {
            String name = (side < 0 ? "w" : "e") + k;
            double south = GateS3Sea.at(this.arr, side, k, cap) + 0.15 * Math.sin(age * 0.035 + k * 0.55), north = GateS3Sea.at(this.arr, side, k + 1, cap) + 0.15 * Math.sin(age * 0.035 + (k + 1) * 0.55);
            double turn = Math.atan2(south - north, GateS3Sea.LONG);
            p.move(name, (float)((south + north) / 2), 0, 0).turn(name, 0, (float)Math.toDegrees(turn), 0).size(name, 1, 1, (float)(1 / Math.cos(turn)));
            p.hide((red ? "l" : "r") + name);
         }
      }
   }

   private void top(DeepArt.Pose p, float age) {
      float closed = mood() >= GateS3.UNDER ? ramp(moodSince(), 0, 40) : this.caps[47] < -4 ? 1 : 0;
      for (int r = 0; r < 25; r++) {
         double z = 96 - r * 12;
         for (int side = -1; side <= 1; side += 2) {
            double x = 0;
            for (int i = 0; i <= 12; i += 3) {
               x = Math.max(x, side * GateS3Sea.edge(this.arr, side, z - i, GateS3Sea.OPEN));
            }
            x = r >= 18 ? (x + 1) * (1 - closed) - 4 * closed : x + 8;
            p.move((side < 0 ? "tw" : "te") + r, side * (float)x, 0.12F * sin(age * 0.03F + r * 0.9F) + (side > 0 ? 0.03F : 0), 0);
         }
      }
      p.turn("beyond", 0, 0, 0);
      if (closed >= 1) {
         p.hide("beyond");
      }
      boolean whole = this.caps[47] < -4 && this.caps[0] < -4;
      float s = mood() == GateS3.MORNING ? 60 + moodSince() : moodSince();
      if (!whole || mood() == GateS3.UNDER || s < 116) {
         p.hide("far0").hide("far1");
      } else {
         // 40 blocks off when it is first seen, and on, until it is too small
         for (int i = 0; i < 2; i++) {
            float w = (1 - ramp(s, 300, 520)) * ramp(s, 116, 130);
            p.move("far" + i, 9, 0.12F * sin(age * 0.06F + i * 1.4F), 62 - (s - 116) * 0.34F).size("far" + i, w, w, w);
         }
         if (!this.child) {
            p.hide("far1");
         }
      }
      if (!whole || mood() == GateS3.UNDER) {
         p.hide("seam").hide("wash");
         return;
      }
      float run = ramp(s, 0, 62);
      p.move("seam", 0, 0.5F * hold(s, 20, 56, 60, 76) - 2.4F * ramp(s, 62, 84), -190 * (1 - run));
      p.move("wash", 0, 0, -8.4F + 10.6F * hold(s, 56, 84, 96, 136) + 0.25F * sin(age * 0.05F));
   }

   private void hall(FloorProp prop, DeepArt.Pose p, float age, int state) {
      this.arr = state;
      this.hx = prop.getX();
      this.hy = prop.getY();
      this.hz = prop.getZ();
      this.stands = true;
      p.hide("a" + (1 - state));
      for (int i = 0; i < 26; i++) {
         p.turn("kelp" + state + "_" + i, 2.6F * sin(age * 0.03F + i * 1.3F), 0, 2.2F * sin(age * 0.023F + i * 2.1F));
      }
      float glow = 1 + 0.05F * sin(age * 0.06F);
      p.size("gatelamp", glow, glow, 1);
      if (mood() != GateS3.DAY) {
         p.mode("gatelamp", 1);
      }
   }

   // ---------------------------------------------------------------- what swims in the walls

   /** Lays a bone on the skin of a wall. */
   private boolean lay(DeepArt.Pose p, String bone, int side, double z, double y, double out, float yaw, float pitch, float size) {
      if (z > 94 || z < -116 || y > 60.5 || y < GateS3Sea.bed(z) + 1.2) {
         p.hide(bone);
         return false;
      }
      double x = GateS3Sea.face(this.arr, side, z, y, this.cap(z)) - side * out;
      p.move(bone, (float)x, (float)(y - PY), (float)(z - PZ)).turn(bone, pitch, yaw, 0);
      if (size != 1) {
         p.size(bone, size, size, size);
      }
      return true;
   }

   private void deep(DeepArt.Pose p, float age) {
      int phase = phase();
      boolean red = red(), watching = phase >= 3 && mood() != GateS3.UNDER;
      for (int n = 0; n < 2; n++) {
         int side = n == 0 ? -1 : 1;
         double k = n == 0 ? .61 : .39, way = ((age * (n == 0 ? 0.055 : 0.08) + n * 90) % 250), head = 112 - way, high = 30 + 9 * Math.sin(age * 0.004 + n * 2) + n * 6;
         float back = 1;
         if (n == 0 && phase >= 2) {
            // it comes down to where he fights, and stands there
            head = -96 + 3 * Math.sin(age * 0.006);
            high = 13;
         }
         for (int i = 0; i < 26; i++) {
            double z = head + i * 1.5 * 1.8 * k, bend = 1.4 * k * Math.sin(age * 0.045 - i * 0.24) * (i / 25.0);
            double y = Math.max(high, n == 0 && phase >= 2 ? 0 : GateS3Sea.bed(Math.clamp(z, -110, 90)) + 15) + bend;
            // made with its head at the last ring: turned, the head goes first to the north
            this.lay(p, "whale" + n + "_" + (25 - i), side, z, y, 0.1, 180, 0, back);
         }
      }
      for (int i = 0; i < 46; i++) {
         int shoal = i / 8, side = shoal % 2 == 0 ? -1 : 1;
         double z, y;
         float yaw;
         if (watching) {
            z = -104 + 50 * hash(i, 1);
            y = 5 + 26 * hash(i, 2);
            side = i % 2 == 0 ? 1 : -1;
            yaw = z > -78 ? 180 : 0;
         } else {
            double speed = 0.05 + 0.035 * hash(shoal, 3), way = (age * speed + shoal * 47) % 220;
            boolean north = shoal % 3 != 0;
            z = (north ? 100 - way : -118 + way) + 8 * hash(i, 4) - 4 + 0.8 * Math.sin(age * 0.05 + i);
            y = GateS3Sea.bed(Math.clamp(z, -110, 97)) + 3.2 + 11 * hash(shoal, 5) + 4 * hash(i, 6) + 0.5 * Math.sin(age * 0.06 + i * 2);
            yaw = north ? 180 : 0;
         }
         if (this.lay(p, "fish" + i, side, z, y, 0.12, yaw, 5 * sin(age * 0.05F + i), 1)) {
            p.turn("tail" + i, 0, (watching ? 3 : 22) * sin(age * 0.45F + i), 0);
         }
      }
      for (int i = 0; i < 2; i++) {
         double z = 40 - (age * 0.045 + i * 80) % 150;
         this.lay(p, "ray" + i, i == 0 ? 1 : -1, z, GateS3Sea.bed(z) + 17 + 3 * Math.sin(age * 0.02 + i), 0.12, 0, 8 * sin(age * 0.05F + i), 1);
      }
      for (int i = 0; i < 40; i++) {
         double z = 92 - (age * 0.012 + 208 * hash(i, 8)) % 208, y = GateS3Sea.bed(z) + 2 + (58 - GateS3Sea.bed(z)) * hash(i, 9) + Math.sin(age * 0.02 + i);
         float size = 0.7F + 0.4F * sin(age * 0.05F + i * 2.4F);
         this.lay(p, (red ? "glintr" : "glint") + i, i % 2 == 0 ? 1 : -1, z, y, 0.1, 0, 0, size);
         p.hide((red ? "glint" : "glintr") + i);
      }
   }

   private void lamp(DeepArt.Pose p, float age, int state, float since) {
      this.child = (state >> 17 & 1) != 0;
      if ((state >> 19 & 1) != 0) {
         p.hide("root");
         return;
      }
      double from = (state & 255) - 118, to = (state >> 8 & 255) - 118, ticks = (state >> 20 & 255) * 2, t = ticks == 0 ? 1 : ramp(since, 0, (float)ticks), z = from + (to - from) * t;
      int side = (state >> 16 & 1) != 0 ? -1 : 1;
      boolean white = (state >> 18 & 1) != 0;
      float size = (float)(1.0 + 1.5 * Math.clamp((80 - z) / 150, 0, 1)) * (white ? 1.15F + 0.12F * sin(age * 0.3F) : 1);
      double y = GateS3Sea.bed(z) + 4.2 - Math.clamp((66 - z) / 44, 0, 2.2) * 0.5 + 0.18 * Math.sin(age * 0.05);
      double x = GateS3Sea.face(this.arr, side, z, y, this.cap(z)) - side * 0.25;
      p.move("root", (float)x, (float)(y - PY), (float)(z - PZ)).size("root", size, size, size).turn("root", 0, 0, 4 * sin(age * 0.06F));
      if ((state >> 17 & 1) == 0) {
         p.hide("child");
      } else {
         p.move("child", 0, 0.1F * sin(age * 0.09F), 0.15F * sin(age * 0.04F));
      }
   }

   private void small(DeepArt.Pose p, float age, int state, float since) {
      p.hide("soul");
      if (state == 0) {
         p.mode("light", (int)(age / 7) % 9 == 0 ? 1 : 0);
      } else if (state == 1) {
         p.mode("light", 1);
         if (since < 70) {
            // once round the finder, then through the wall and into the sea
            float a = since * 0.13F, r = 1.6F * ramp(since, 0, 12), out = ramp(since, 46, 70);
            p.mode("soul", 0).move("soul", r * sin(a) * (1 - out) - 9 * out, 0.9F * ramp(since, 0, 14) + 0.4F * sin(a * 2), r * Mth.cos(a) * (1 - out)).size("soul", 1.5F, 1.5F, 1.5F);
         }
      } else {
         float s = Math.min(1, since / 12) * (1 - ramp(since, 120, 146));
         p.size("root", s, s, s).mode("light", since > 104 ? 1 : 0);
      }
   }

   private void foam(DeepArt.Pose p, float age, int state, float since) {
      int first = state & 63, part = GateS3Sea.part(first);
      double cap = (state >> 6 & 63) - 5, ticks = state >> 12 & 255;
      for (int i = 0; i < 32; i++) {
         int k = first + i / 2, side = i % 2 == 0 ? -1 : 1;
         String bone = "f" + i;
         if (k >= GateS3Sea.first(part + 1)) {
            p.hide(bone);
            continue;
         }
         double south = GateS3Sea.at(this.arr, side, k, cap), north = GateS3Sea.at(this.arr, side, k + 1, cap), z = GateS3Sea.end(k) - GateS3Sea.LONG / 2;
         // it runs in from the wall to where the wall will stop
         double now = (GateS3Sea.at(this.arr, side, k, this.caps[k]) + GateS3Sea.at(this.arr, side, k + 1, this.caps[k])) / 2, x = (south + north) / 2, in = ramp(since, 0, 26);
         float fall = (float)Math.toDegrees(Math.atan2(GateS3Sea.bed(z - 2) - GateS3Sea.bed(z + 2), 4)), high = (float)(1 - ramp(since, (float)ticks, (float)ticks + 9)) * (0.8F + 0.3F * sin(age * 0.2F + i));
         p.move(bone, (float)(now + (x - now) * in), (float)(GateS3Sea.bed(z) - GateS3Sea.UP[part] + (Math.abs(fall) > 5 ? 0.9 : 0)), (float)(z - GateS3Sea.AT[part]));
         p.turn(bone, fall, (float)Math.toDegrees(Math.atan2(south - north, GateS3Sea.LONG)), 0).size(bone, 1, Math.max(0.02F, high), 1);
      }
   }

   private void veil(DeepArt.Pose p, float age, int state, float since) {
      float high = (state >> 1) / 66.0F, up = Math.max(0, since - 8) * 0.95F * high, wide = 1.7F - 0.7F * ramp(since, 0, 12);
      p.size("tube", wide, high, wide).turn("tube", 0, age * 0.6F, 0).move("foam", 0, 66 * (high - 1), 0).turn("foam", 0, -age * 0.9F, 0);
      for (int i = 0; i < 5; i++) {
         p.move("swarm" + i, 0, (8 + i * 12) * (high - 1) + 0.8F * sin(age * 0.05F + i), 0).turn("swarm" + i, 0, age * (3 + i) * (i % 2 == 0 ? 1 : -1), 0);
      }
      // it comes up from below, looks, goes up with them for a while, and stays behind
      p.move("whale", 0, up + 1.2F - 9 * (1 - ramp(since, 22, 40)) - 9 * ramp(since, 58, 74), 0).turn("whale", 0, 40 - since * 0.9F, 0);
      if (since < 20 || since > 74) {
         p.hide("whale");
      }
      p.move("gold", 0, up + 1.5F + 0.3F * sin(age * 0.08F), 0).turn("gold", 0, age * 0.7F, 0);
      if ((state & 1) == 0) {
         p.hide("gold2");
      } else {
         p.move("gold2", 0, up + 1.9F + 0.3F * sin(age * 0.11F + 1), 0).turn("gold2", 0, age * 0.7F + 14, 0);
      }
   }

   // ---------------------------------------------------------------- creatures

   @Override
   void pose(FloorMob mob, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int act, float t, float walk, float step, float dying) {
      switch (shape) {
         case "stitchfish" -> fish(p, age, act, t, dying);
         case "hawser" -> rope(p, age, act, t, walk, dying);
         case "bell" -> bell(p, age, act, t, dying);
         case "keelback" -> crab(mob, p, age, act, t, walk, step, dying);
         case "figurehead" -> maiden(p, age, act, t, walk, dying);
         case "mantle" -> ray(p, age, act, t, dying);
         case "fathom" -> this.fathom(mob, p, partial, age, act, t, walk, step, dying);
         default -> {
         }
      }
   }

   private static void fish(DeepArt.Pose p, float age, int act, float t, float dying) {
      if (dying > 0) {
         // a needle dropped: it stands in the ground, and the thread goes out from end to end
         float f = ramp(dying, 0, 0.25F);
         p.turn("body", 84 * f, 0, 0).move("body", 0, 0.75F * f - 0.4F * ramp(dying, 0.7F, 1), 0).size("trail", 1, 1, Math.max(0.02F, 1 - dying * 1.3F)).mode("body", 1);
         return;
      }
      float beat = act == GateS3Deep.Stitchfish.STITCH && t > 16 ? 1.7F : act == FloorMob.SLEEP ? 0.12F : 0.5F, much = act == GateS3Deep.Stitchfish.LAND ? 0 : 1;
      p.turn("aft", 0, 15 * sin(age * beat) * much, 0).turn("fluke", 0, 24 * sin(age * beat - 0.9F) * much, 0).turn("head", 0, -6 * sin(age * beat + 0.6F) * much, 0).turn("trail", 0, 5 * sin(age * 0.2F), 0);
      switch (act) {
         case GateS3Deep.Stitchfish.STITCH -> {
            float draw = hold(t, 4, 14, 16, 18);
            p.move("body", 0, 0, -0.5F * draw).turn("body", 0, 0, t > 16 ? (t - 16) * 22 : 8 * sin(t * 1.6F) * draw);
         }
         case GateS3Deep.Stitchfish.LAND -> p.turn("body", 0, 0, 78).move("body", 0, -0.22F + 0.12F * Math.abs(sin(t * 0.45F)) * (1 - ramp(t, 30, 50)), 0).turn("aft", 0, 30 * sin(t * 0.8F), 0).turn("head", 0, -18 * sin(t * 0.8F), 0);
         case GateS3Deep.Stitchfish.TACK -> {
            float bow = hold(t, 0, 12, 14, 16);
            p.turn("body", -26 * hold(t, 13, 16, 20, 26), 0, 70 * (1 - ramp(t, 10, 16))).turn("aft", 0, 66 * bow, 0).turn("fluke", 0, 40 * bow, 0).turn("head", 0, -50 * bow, 0);
         }
         case FloorMob.REEL -> p.turn("body", 0, 0, 150).move("body", 0, -0.2F, 0);
         default -> {
         }
      }
   }

   private static void rope(DeepArt.Pose p, float age, int act, float t, float walk, float dying) {
      float much = act == FloorMob.SLEEP ? 0.35F : act == GateS3Deep.Hawser.CRAWL ? 2.6F : act == GateS3Deep.Hawser.TRIP || act == GateS3Deep.Hawser.TAKE && t > 18 ? 0.25F : 1;
      for (int j = 1; j < 8; j++) {
         p.turn("j" + j, act == GateS3Deep.Hawser.HANG ? 4 : 2.5F * much * sin(age * 0.07F - j * 0.6F), 6 * much * sin(age * (act == GateS3Deep.Hawser.CRAWL ? 0.28F : 0.06F) - j * 0.8F), 0);
      }
      p.turn("rope", 0, 0, 12 * sin(age * 0.04F));
      float jaw = 6 + 4 * sin(age * 0.09F);
      switch (act) {
         case GateS3Deep.Hawser.TAKE -> jaw = t < 18 ? 10 + 34 * ramp(t, 4, 14) : 48 * (1 - ramp(t, 22, 26));
         case GateS3Deep.Hawser.HOLD -> jaw = 16 + 4 * sin(age * 0.8F);
         case GateS3Deep.Hawser.HANG -> jaw = 34 + 6 * sin(age * 0.3F);
         case GateS3Deep.Hawser.TRIP -> {
            jaw = t < 14 ? 40 * ramp(t, 2, 12) : 4;
            p.turn("j0", 40 * hold(t, 8, 16, 20, 24), 0, 0);
         }
         case FloorMob.REEL -> jaw = 44;
         default -> {
         }
      }
      if (dying > 0) {
         // it untwists, and slides back
         jaw = 60 * ramp(dying, 0, 0.5F);
         p.move("rope", 0, -0.6F * ramp(dying, 0, 0.3F), -5.5F * ramp(dying, 0.45F, 1));
         for (int j = 1; j < 8; j++) {
            p.turn("j" + j, 0, 0, 38 * ramp(dying, 0.05F * j, 0.4F + 0.05F * j));
         }
      }
      for (int k = 0; k < 3; k++) {
         double a = Math.PI * 2 * k / 3 + Math.PI / 2;
         // each opens away from the middle
         p.turn("jaw" + k, (float)(-jaw * Math.sin(a)), (float)(jaw * Math.cos(a)), 0);
      }
   }

   private static void bell(DeepArt.Pose p, float age, int act, float t, float dying) {
      float breath = 1 + 0.05F * sin(age * 0.12F), swing = 4 * sin(age * 0.05F), light = 1;
      p.move("bell", 0, 0.12F * sin(age * 0.06F), 0);
      if (act == GateS3Deep.Bell.TOLL) {
         swing = t < 12 ? 6 * sin(t * 0.4F) : (8 + (t - 12) * 1.5F) * sin((t - 12) * 0.785F) * (1 - ramp(t, 36, 40));
         p.turn("clapper", 0, 0, -swing * 1.7F);
      } else if (act == GateS3Deep.Bell.SWELL) {
         light = 1 + 0.75F * ramp(t, 0, 34);
         breath += 0.32F * ramp(t, 0, 34) + 0.05F * sin(t * 1.2F);
      } else if (act == GateS3Deep.Bell.SUNK) {
         swing = 9 * sin(age * 0.09F);
         light = 0.7F;
      } else if (act == FloorMob.REEL) {
         swing = 34;
      }
      if (dying > 0) {
         swing = 60 * ramp(dying, 0, 0.6F);
         light = 1 - dying;
         breath = 1;
         p.move("bell", 0, -1.0F * ramp(dying, 0.1F, 0.5F), 0).mode("light", 1);
      }
      p.turn("bell", swing * 0.3F, 0, swing).size("bell", breath, 2 - breath, breath).size("light", light, light, light);
      for (int i = 0; i < 10; i++) {
         double a = Math.PI * 2 * i / 10;
         float curl = 9 * sin(age * 0.12F + i * 0.6F) - (act == GateS3Deep.Bell.SWELL ? 34 * ramp(t, 0, 30) : 0), c = (float)Math.cos(a), s = (float)Math.sin(a);
         p.turn("arm" + i, -s * curl, 0, c * curl).turn("tip" + i, -s * curl * 1.6F, 0, c * curl * 1.6F);
      }
   }

   private static void crab(FloorMob mob, DeepArt.Pose p, float age, int act, float t, float walk, float step, float dying) {
      boolean run = act == GateS3Deep.Keelback.KEEL && t > 22;
      float pace = run ? age * 1.6F : step * 6.2832F, much = run ? 1 : walk;
      for (int side = -1; side <= 1; side += 2) {
         for (int i = 0; i < 3; i++) {
            float a = pace + i * 2.1F + (side > 0 ? 3.14F : 0);
            p.turn("leg" + (side < 0 ? "L" : "R") + i, 0, 16 * sin(a) * much, side * 12 * Math.max(0, Mth.cos(a)) * much);
         }
      }
      p.turn("eyeL", 8 * sin(age * 0.05F), 0, 6 * sin(age * 0.07F)).turn("eyeR", 8 * sin(age * 0.06F + 1), 0, 6 * sin(age * 0.05F + 2)).turn("body", 0, 0, 2.5F * sin(pace) * much);
      p.hide("bubbles");
      float open = 6 + 3 * sin(age * 0.08F);
      if (act == FloorMob.SLEEP) {
         p.mode("bubbles", 0).move("bubbles", 0, (age * 0.05F) % 1.2F - 0.6F, 0).move("body", 0, -0.32F, 0).hide("eyeL").hide("eyeR").turn("clawR", 0, 50, 0).turn("clawL", 0, -50, 0);
         return;
      }
      if (mob.flag(GateS3Deep.Keelback.GUARD)) {
         p.turn("wood", 26, 0, 0).move("wood", 0, -0.1F, 0.3F).turn("clawR", 0, 30, 0).turn("clawL", 0, -30, 0);
      }
      switch (act) {
         case FloorMob.WAKE -> p.move("body", 0, -0.32F * (1 - ramp(t, 0, 16)), 0).turn("body", 0, 0, 7 * sin(t) * (1 - ramp(t, 8, 18)));
         case GateS3Deep.Keelback.CLAW -> {
            float up = hold(t, 0, 12, 14, 17), hit = hold(t, 14, 17, 21, 28);
            p.turn("clawR", -52 * up + 14 * hit, 34 * up - 40 * hit, 0).move("clawR", 0, 0, 0.5F * hit);
            open = 6 + 40 * up;
         }
         case GateS3Deep.Keelback.KEEL -> {
            float scrape = t < 13 ? sin(t * 1.0F) : 0;
            p.turn("body", 13 * ramp(t, 13, 24), 0, 0).turn("clawR", 0, 30 + 26 * scrape, 0).turn("clawL", 0, -30 + 26 * scrape, 0);
         }
         case GateS3Deep.Keelback.SHOT -> {
            float lid = hold(t, 2, 14, 32, 40), kick = hold(t, 23, 25, 27, 36);
            p.turn("lid", -100 * lid, 0, 0).move("gun", 0, 0, 0.3F * lid - 0.5F * kick).turn("body", -9 * kick - 4 * lid, 0, 0).move("body", 0, 0, -0.25F * kick);
         }
         case GateS3Deep.Keelback.TIPPED -> p.turn("body", 0, 0, 62 * hold(t, 0, 7, 32, 40)).move("body", 0, 0.5F * hold(t, 0, 7, 32, 40), 0);
         case FloorMob.REEL -> p.turn("body", -14, 0, 9 * sin(age * 0.8F));
         default -> {
         }
      }
      p.turn("clawR3", -open, 0, 0).turn("clawL3", -open, 0, 0);
      if (dying > 0) {
         // the planks slide off what was under them
         p.turn("wood", 0, 0, 96 * ramp(dying, 0, 0.4F)).move("wood", 1.5F * ramp(dying, 0, 0.4F), -0.7F * ramp(dying, 0.2F, 0.5F), 0).move("body", 0, -1.1F * ramp(dying, 0.55F, 1), 0);
      }
   }

   private static void maiden(DeepArt.Pose p, float age, int act, float t, float walk, float dying) {
      float roll = sin(age * 0.05F);
      p.turn("wave", 5 * walk, 0, 1.2F * roll).turn("hips", 2 * sin(age * 0.08F) * walk, 3 * roll, 0).turn("chest", 0, -2 * roll, 0).turn("head", 0, 3 * sin(age * 0.031F), 0);
      // the pole at rest: low, a little to the side
      switch (act) {
         case FloorMob.SLEEP -> p.move("wave", 0, -0.55F, 0).size("wave", 1, 0.8F, 1).turn("chest", 44, 0, 0).turn("head", 30, 0, 0).turn("armL", -20, 0, 14).turn("pole", 26, 0, 0);
         case FloorMob.WAKE -> {
            float d = 1 - ramp(t, 4, 34);
            p.move("wave", 0, -0.55F * d, 0).turn("chest", 44 * d, 0, 0).turn("head", 30 * d - 14 * hold(t, 24, 32, 36, 40), 0, 0).turn("pole", 26 * d, 0, 0);
         }
         case GateS3Deep.Figurehead.SPRIT -> {
            float back = hold(t, 0, 14, 17, 20), out = hold(t, 17, 20, 25, 32);
            p.turn("chest", 10 * out, -26 * back + 14 * out, 0).turn("armR", 34 * back - 46 * out, 0, 0).turn("pole", -34 * back + 36 * out, 26 * back - 14 * out, 0).move("pole", 0, 0, -1.2F * back + 1.7F * out).turn("armL", -40 * out, 0, 0);
         }
         case GateS3Deep.Figurehead.HALF -> {
            float wind = hold(t, 0, 16, 18, 22), spin = ramp(t, 18, 26);
            p.turn("hips", 0, 74 * wind - 220 * spin * (1 - ramp(t, 27, 36)), 0).turn("armR", -16 * spin, 0, 26 * hold(t, 10, 18, 26, 34)).turn("head", 0, -40 * wind, 0);
         }
         case GateS3Deep.Figurehead.SAIL -> {
            float lean = ramp(t, 4, 22);
            p.turn("wave", 14 * lean, 0, 0).turn("chest", 16 * lean, 0, 0).turn("armR", -20 * lean, 0, 0).turn("pole", 0, 0, t > 24 ? 6 * sin(t * 1.4F) : 0).turn("head", -22 * lean, 0, 0).turn("armL", 46 * lean, 0, -20 * lean);
         }
         case GateS3Deep.Figurehead.STUCK -> {
            float pull = sin(t * 0.3F) * hold(t, 6, 14, 44, 58);
            p.turn("chest", 22 * hold(t, 0, 4, 46, 60) + 10 * pull, 0, 0).turn("pole", 30 * hold(t, 0, 3, 48, 58), 0, 0).turn("armL", -60 * hold(t, 6, 14, 46, 58), 0, 0);
         }
         case GateS3Deep.Figurehead.HANDS, GateS3Deep.Figurehead.BROAD -> {
            float up = hold(t, 0, 16, act == GateS3Deep.Figurehead.HANDS ? 30 : 64, act == GateS3Deep.Figurehead.HANDS ? 40 : 78);
            p.turn("chest", -20 * up, 0, 0).turn("head", -30 * up, 0, 0).turn("armL", -120 * up, 0, -24 * up).turn("pole", -50 * up, 0, 0).move("wave", 0, 0.1F * up, 0);
         }
         case FloorMob.REEL -> p.turn("chest", -18, 0, 12).turn("head", 14, 20, 0);
         default -> p.turn("armL", 6 * sin(age * 0.05F + 1), 0, 0).turn("pole", 3 * sin(age * 0.06F), 0, 0);
      }
      if (dying > 0) {
         // she stands as she was carved, and is wood
         float still = 1 - ramp(dying, 0, 0.5F);
         p.turn("chest", -8 * (1 - still), 10 * sin(age) * still * 0.3F, 0).turn("head", -10 * (1 - still), 0, 0);
      }
   }

   private static void ray(DeepArt.Pose p, float age, int act, float t, float dying) {
      float speed = act == GateS3Deep.Mantle.CROSS || act == GateS3Deep.Mantle.TOW ? 0.32F : 0.13F, much = act == GateS3Deep.Mantle.DOWN || act == FloorMob.SLEEP ? 0.15F : 1, beat = sin(age * speed) * much, late = sin(age * speed - 0.9F) * much;
      p.turn("wingL", 0, 0, -16 * beat).turn("wingR", 0, 0, 16 * beat).turn("wingL2", 0, 0, -22 * late).turn("wingR2", 0, 0, 22 * late).move("body", 0, -0.12F * beat, 0);
      for (int i = 0; i < 6; i++) {
         p.turn("t" + i, 0, 5 * sin(age * 0.09F - i * 0.7F), 0);
      }
      switch (act) {
         case GateS3Deep.Mantle.BARB -> p.turn("t0", 9 * ramp(t, 0, 14), 0, 0).turn("t1", 9 * ramp(t, 0, 14), 0, 0);
         case GateS3Deep.Mantle.STING -> {
            // the tail rises over its back, waits, and comes down before it
            float up = 0.25F + 0.75F * ramp(t, 0, 13), down = hold(t, 16, 19, 22, 31), left = 1 - ramp(t, 24, 31);
            p.turn("t0", 34 * up * left + 14 * down, 0, 0).turn("t1", 32 * up * left + 18 * down, 0, 0).turn("t2", 34 * up * left + 12 * down, 0, 0).turn("t3", 30 * up * left - 10 * down, 0, 0).turn("body", -8 * up * left + 30 * down, 0, 0).move("body", 0, -1.6F * down, 0);
         }
         case GateS3Deep.Mantle.OUT -> p.turn("body", 24 + 5 * sin(t * 0.6F), 0, 0).turn("t0", 40, 0, 0).turn("t1", 50, 0, 0).turn("t2", 46, 0, 0).turn("t3", 20, 0, 0);
         case GateS3Deep.Mantle.NIGHT -> {
            float off = ramp(t, 28, 52), fold = ramp(t, 54, 60);
            for (int i = 0; i < 8; i++) {
               if (off * 9 > i + 0.5F) {
                  p.mode("town" + i, 1);
               }
            }
            p.turn("wingL", 0, 0, 14 * off - 20 * fold).turn("wingR", 0, 0, -14 * off + 20 * fold);
         }
         case GateS3Deep.Mantle.TOW -> p.turn("body", 0, 0, 10 * sin(age * 0.16F));
         case GateS3Deep.Mantle.DOWN -> p.move("body", 0, -0.42F, 0).turn("wingL", 0, 0, 9).turn("wingR", 0, 0, -9).turn("wingL2", 0, 0, 6 + 5 * sin(t * 0.3F)).turn("wingR2", 0, 0, -6 - 5 * sin(t * 0.3F));
         case FloorMob.SLEEP -> p.turn("body", 0, 0, 0);
         default -> {
         }
      }
      if (dying > 0) {
         // like a cloth; then the town goes dark, street by street
         float down = ramp(dying, 0, 0.3F);
         p.move("body", 0, -0.45F * down, 0).turn("wingL", 0, 0, 10 * down).turn("wingR", 0, 0, -10 * down);
         for (int i = 0; i < 8; i++) {
            if (dying > 0.3F + i * 0.08F) {
               p.mode("town" + i, 1);
            }
         }
      }
   }

   // ---------------------------------------------------------------- Old Fathom

   private void fathom(FloorMob mob, DeepArt.Pose p, float partial, float age, int act, float t, float walk, float step, float dying) {
      int phase = mob.form();
      boolean last = phase >= 3 && !(act == SHIELD && t < 70), hose = !(phase >= 3 && !(act == SHIELD && t < 34));
      if (last) {
         p.hide("lamp").hide("sling");
         p.move("water", 0, 0.32F, 0).size("window", 0.8F, 0.8F, 1);
      } else {
         p.hide("lamp2");
      }
      if (mob.flag(GateS3Fathom.BARE)) {
         p.hide("net0").hide("net1").hide("net2").hide("net3");
      }
      p.hide("air");
      if (mob.flag(GateS3Fathom.HEED)) {
         // thunder from the shore: he turns his head to it
         p.turn("helm", 0, Math.clamp(Mth.wrapDegrees(mob.yBodyRot), -75.0F, 75.0F), 0);
      }
      boolean gone = mob.flag(GateS3Fathom.WALLED) && !(act == GateS3Fathom.THROUGH && t > 8) && !(act == GateS3Fathom.EMERGE && t > 56) || act == GateS3Fathom.LURK || act == GateS3Fathom.WALL;
      if (act == FloorMob.WAKE) {
         float s = t + (mob.flag(GateS3Fathom.SHORT) ? 40 : 0);
         if (s < 66 || roll() != null && roll().clear() == GateRoll.Clear.HUNT) {
            gone = true;
         } else {
            // out of the wall, two heavy steps, then the lamp goes from one of them to the next
            float out = ramp(s, 70, 94) * 0.5F + ramp(s, 94, 106) * 0.25F + ramp(s, 108, 120) * 0.25F, foot = sin(ramp(s, 92, 120) * 6.2832F);
            p.move("root", 0, 0, -6.5F * (1 - out)).turn("legL", -26 * foot, 0, 0).turn("legR", 26 * foot, 0, 0).turn("body", 14 * (1 - ramp(s, 84, 116)), 0, 0).turn("helm", 0, 34 * hold(s, 118, 121, 123, 126) - 34 * hold(s, 124, 127, 129, 132), 0).turn("spear", 34 * (1 - ramp(s, 80, 104)), 0, 0);
            hose = s > 118;
         }
      }
      if (gone) {
         p.hide("root");
         return;
      }
      float breathe = sin(age * 0.05F), pace = step * 3.6F;
      // as under water: a pause with every foot down, and the lamp behind him in time
      float leg = Math.signum(sin(pace)) * (float)Math.pow(Math.abs(sin(pace)), 0.7), lift = Math.max(0, Mth.cos(pace));
      p.turn("legL", -30 * leg * walk, 0, 0).turn("legR", 30 * leg * walk, 0, 0).turn("shinL", 34 * lift * walk, 0, 0).turn("shinR", 34 * Math.max(0, -Mth.cos(pace)) * walk, 0, 0);
      p.move("body", 0, -0.07F * Math.abs(leg) * walk, 0).turn("body", 3 * walk, 0, 3.4F * leg * walk).turn("chest", 1.4F * breathe, -5 * leg * walk, 0).turn("armL", 12 * leg * walk + 2 * breathe, 0, -2).turn("armR", -5 * leg * walk, 0, 2);
      float trail = sin(pace - 1.1F) * walk;
      p.turn("rod1", 2 * breathe, 0, 3 * trail).turn("rod2", 2 * sin(age * 0.05F - 0.6F), 0, 4 * trail).turn("rod3", 3 * sin(age * 0.05F - 1.2F), 0, 5 * trail).turn("lamp", 7 * sin(age * 0.05F - 2) - 6 * walk, 0, 9 * trail).turn("lamp2", 6 * breathe, 0, 7 * sin(age * 0.07F) + 9 * trail);
      for (int i = 0; i < 4; i++) {
         p.turn("net" + i, -4 * walk + 2.4F * sin(age * 0.045F + i), 0, 1.5F * sin(age * 0.04F + i * 2));
      }
      if (phase >= 3) {
         p.turn("chest", -5, 0, 0);
      }
      switch (act) {
         case GateS3Fathom.THRUST -> {
            boolean stuck = mob.flag(GateS3Fathom.FOILED);
            float back = hold(t, 0, 14, 19, 22), out = hold(t, 19, 22, stuck ? 60 : 28, stuck ? 72 : 42), level = hold(t, 0, 12, stuck ? 60 : 32, stuck ? 72 : 46);
            p.turn("chest", 14 * out, -28 * back + 24 * out, 0).turn("body", 6 * out, 0, 0).turn("armR", 40 * back - 44 * out, 0, 0).turn("foreR", -22 * back + 16 * out, 0, 0).turn("spear", 84 * level - 24 * back + 26 * out, 24 * back - 20 * out, 0);
            p.move("spear", 0, 0, -0.9F * back + 1.6F * out).turn("legR", 18 * out, 0, 0).turn("legL", -24 * out, 0, 0);
            if (stuck && t > 26) {
               p.turn("chest", 7 * sin(t * 0.5F), 0, 0);
            }
         }
         case GateS3Fathom.ROUND -> {
            float wind = hold(t, 0, 18, 20, 23), spin = ramp(t, 20, 30), level = hold(t, 0, 14, 32, 44);
            p.turn("body", 0, 80 * wind - 240 * spin * (1 - ramp(t, 32, 46)), 0).turn("armR", -30 * level, 0, 38 * level).turn("spear", 88 * level, 0, 0).turn("armL", 0, 0, -26 * level);
         }
         case GateS3Fathom.BOOT -> {
            float up = hold(t, 0, 16, 26, 29), pull = sin(t * 0.33F) * hold(t, 34, 42, 74, 83);
            p.turn("legR", -58 * up, 0, 0).turn("shinR", 44 * up, 0, 0).turn("body", -9 * up + 7 * pull, 0, 9 * up).move("body", 0, -0.18F * hold(t, 28, 31, 70, 84), 0).turn("lamp", -26 * up, 0, 0).turn("armL", -34 * up - 24 * hold(t, 32, 40, 76, 84), 0, 0);
         }
         case GateS3Fathom.CAST, GateS3Fathom.HAUL, GateS3Fathom.HOLD -> {
            float wind = act == GateS3Fathom.CAST ? hold(t, 0, 18, 23, 27) : 0;
            boolean out = mob.flag(GateS3Fathom.THROWN);
            p.turn("chest", -12 * wind, -30 * wind, 0).turn("armR", -96 * wind, 0, 16 * wind).turn("spear", 100 * wind, 0, 0);
            if (out) {
               float far = act == GateS3Fathom.CAST ? 12.6F * hold(t, 26, 31, 40, 84) : act == GateS3Fathom.HAUL ? 11 * (1 - ramp(t, 1, 24)) + 1.4F : 1.2F, haul = sin(t * 0.5F);
               p.turn("spear", 88, 0, 0).move("spear", 0, 0, far).turn("armR", -18 + 22 * haul, 0, 0).turn("armL", -30 - 26 * haul, 0, 0).turn("body", -9, 0, 0);
            }
         }
         case GateS3Fathom.LURE -> {
            float on = ramp(t, 0, 24), s = sin(t * 0.09F);
            p.turn("rod2", 0, 0, 20 * s * on).turn("rod3", 14 * on, 0, 16 * s * on).turn("lamp", 0, 0, 34 * s * on).size("lamp", 1 + 0.22F * on, 1 + 0.22F * on, 1 + 0.22F * on).turn("chest", 8 * on, 0, 0).turn("armL", -16 * on, 0, -16 * on).turn("armR", 0, 0, 16 * on);
         }
         case GateS3Fathom.SNAP -> {
            float open = hold(t, 3, 9, 54, 62), bite = hold(t, 9, 12, 16, 24);
            p.turn("grille", 0, -118 * open, 0).turn("chest", 26 * bite - 6 * hold(t, 2, 8, 9, 12), 0, 0).turn("helm", 18 * bite, 0, 0).move("helm", 0, 0, 0.3F * bite).size("window", 1 + 0.1F * open, 1 + 0.1F * open, 1 + 2 * open).turn("armL", -50 * bite, 0, 0);
         }
         case GateS3Fathom.INTO -> p.turn("body", 10, 0, 0).turn("spear", 20, 0, 0).turn("legL", 26 * sin(t * 0.24F), 0, 0).turn("legR", -26 * sin(t * 0.24F), 0, 0);
         case GateS3Fathom.THROUGH -> {
            float go = ramp(t, 24, 32), foot = sin(t * 0.42F);
            p.turn("body", 24 * go, 0, 5 * foot).turn("legL", 40 * foot * go, 0, 0).turn("legR", -40 * foot * go, 0, 0).turn("shinL", 24 * go, 0, 0).turn("shinR", 24 * go, 0, 0).turn("spear", 84 * go, 0, 0).turn("armR", 12 * go, 0, 0).turn("armL", -44 * go, 0, 0);
            hose = false;
         }
         case GateS3Fathom.EMERGE -> {
            float foot = sin(t * 0.24F);
            p.turn("body", 10, 0, 0).turn("legL", 26 * foot, 0, 0).turn("legR", -26 * foot, 0, 0);
         }
         case GateS3Fathom.DRAW -> {
            float plant = hold(t, 0, 16, 146, 156), haul = sin(t * 0.21F) * hold(t, 20, 40, 88, 94), bent = hold(t, 88, 98, 142, 154);
            p.turn("body", -16 * hold(t, 30, 42, 86, 94) + 26 * bent, 0, 0).turn("chest", 8 * haul + 14 * bent, 12 * haul, 0).turn("armL", -62 * plant + 24 * haul, 0, 14 * plant).turn("armR", -44 * plant - 24 * haul, 0, -10 * plant).move("body", 0, -0.2F * bent, 0);
         }
         case GateS3Fathom.CLOAK -> {
            float back = hold(t, 0, 10, 12, 16), out = hold(t, 13, 18, 26, 40);
            p.turn("chest", -14 * back + 14 * out, 24 * back - 20 * out, 0).turn("armL", 58 * back - 120 * out, 0, -20 * back);
         }
         case GateS3Fathom.CRUSH -> {
            float up = hold(t, 0, 24, 1000, 1001);
            p.turn("spear", 12 * up, 0, 0).turn("armR", -34 * up, 0, 0).turn("armL", -120 * up, 0, -26 * up).turn("chest", -12 * up, 0, 0).turn("helm", -14 * up, 0, 0).move("body", 0, 0.03F * sin(t * 1.8F) * up, 0).size("lamp2", 1 + 0.35F * up, 1 + 0.35F * up, 1 + 0.35F * up);
         }
         case GateS3Fathom.WAVE -> {
            float up = hold(t, 14, 36, 46, 58), lean = ramp(t, 50, 70);
            p.turn("armR", -130 * up, 0, 0).turn("spear", 60 * up, 0, 0).turn("chest", -14 * up, 0, 0).turn("body", 22 * lean, 0, 0).turn("armL", -60 * lean, 0, 0).turn("legL", -20 * lean, 0, 0).turn("legR", 26 * lean, 0, 0);
         }
         case GateS3Fathom.KNEEL -> kneel(p, ramp(t, 0, 8));
         case GateS3Fathom.CHOKE -> {
            float on = hold(t, 0, 8, 58, 70);
            p.mode("air", 0).move("air", 0, (t * 0.12F) % 1.2F, 0).turn("chest", 20 * on + 9 * sin(t * 0.6F) * on, 9 * sin(t * 0.37F) * on, 0).turn("armL", -118 * on, 0, 34 * on).turn("armR", -20 * on, 0, 0).turn("helm", 10 * sin(t * 0.5F) * on, 0, 0).mode("window", (int)(t / 4) % 2);
         }
         case GateS3Fathom.GAZE -> p.turn("helm", 10 * ramp(t, 4, 16), 0, 0).turn("lamp2", 0, 0, 0).turn("chest", 7 * ramp(t, 4, 16), 0, 0).turn("armL", -34 * ramp(t, 10, 26), 0, 0);
         case FloorMob.REEL -> p.turn("chest", -14, 10, 0).turn("helm", -10, 0, 8).turn("body", -6, 0, 0);
         case SHIELD -> {
            if (phase == 2) {
               float plant = hold(t, 6, 24, 84, 98), lean = hold(t, 40, 62, 82, 96);
               p.turn("body", -20 * lean, 0, 0).turn("armL", -70 * plant, 0, 16 * plant).turn("armR", -64 * plant, 0, -14 * plant).turn("spear", 30 * plant, 0, 0).turn("helm", 10 * lean, 0, 0);
            } else {
               // he looks at the hose, and tears it out; takes the lamp down; stands straighter
               float look = hold(t, 2, 14, 24, 32), tear = hold(t, 24, 31, 40, 52), take = hold(t, 48, 62, 72, 88);
               p.turn("helm", 18 * look - 16 * take, -26 * look, 0).turn("chest", 16 * look - 16 * tear, 26 * tear, 0).turn("armL", -34 * look + 50 * tear - 150 * take, 0, -30 * tear);
            }
         }
         default -> {
         }
      }
      if (dying > 0) {
         this.sink(mob, p, dying * mob.deathLasts());
         hose = false;
      }
      this.hoses(mob, p, partial, hose);
   }

   private static void kneel(DeepArt.Pose p, float k) {
      p.move("body", 0, -0.62F * k, 0).turn("legL", -84 * k, 0, 0).turn("shinL", 84 * k, 0, 0).turn("legR", 12 * k, 0, 0).turn("shinR", 74 * k, 0, 0).turn("body", 14 * k, 0, 0).turn("chest", 14 * k, 0, 0).turn("helm", 12 * k, 0, 0).turn("armL", -36 * k, 0, 0);
   }

   /** The end of him: the spear falls, he kneels, sits, puts his hand round the lamp, looks up the road, and turns it down. There was nobody in it. */
   private void sink(FloorMob mob, DeepArt.Pose p, float t) {
      float fall = ramp(t, 2, 20), knee = ramp(t, 20, 36), sit = ramp(t, 36, 50), down = ramp(t, 86, 120), up = hold(t, 66, 74, 82, 90);
      kneel(p, knee * (1 - 0.4F * sit));
      p.move("body", 0, -0.42F * sit, 0).turn("legL", -10 * sit, 0, 0).turn("legR", -92 * sit, 0, 0).turn("shinR", -20 * sit, 0, 0);
      p.turn("spear", 0, 0, -86 * fall).move("spear", 0.6F * fall, -1.3F * fall - 0.3F * knee, 0);
      p.turn("armL", -26 * ramp(t, 44, 56), 0, 18 * ramp(t, 44, 56)).turn("helm", -26 * up + 26 * down, 0, 0);
      if (t > 82) {
         p.mode("window", 2).mode("lamp", 1).mode("lamp2", 1);
         p.hide("water");
      }
      p.size("body", 1 + 0.12F * down, Math.max(0.12F, 1 - 0.86F * down), 1 + 0.12F * down).turn("rod1", 40 * down, 0, 0);
   }

   /** From the Shot to his left hand, hanging, lying on the floor where it is long enough. */
   private void hoses(FloorMob mob, DeepArt.Pose p, float partial, boolean on) {
      double sx = this.hx - Mth.lerp(partial, mob.xo, mob.getX()), sy = this.hy + 1.25 - Mth.lerp(partial, mob.yo, mob.getY()), sz = this.hz - 66 - Mth.lerp(partial, mob.zo, mob.getZ());
      if (!on || !this.stands || Math.hypot(sx, sz) > 60) {
         for (int i = 0; i < 20; i++) {
            p.hide("hose" + i);
         }
         return;
      }
      double yaw = Math.toRadians(Mth.rotLerp(partial, mob.yBodyRotO, mob.yBodyRot)), c = Math.cos(yaw), s = Math.sin(yaw), size = mob.scale();
      double[] hand = {-24 / 16.0, 22 / 16.0, 15 / 16.0}, shot = {(sx * c + sz * s) / size, sy / size, (-sx * s + sz * c) / size};
      double far = Math.hypot(shot[0] - hand[0], shot[2] - hand[2]), sag = Math.max(0.2, 2.4 - far * 0.09);
      double[] last = hand;
      for (int i = 0; i < 20; i++) {
         double t = (i + 1) / 20.0;
         double[] next = {hand[0] + (shot[0] - hand[0]) * t + 0.22 * Math.sin(t * 9) * (1 - t) * t * 4, Math.max(t < 0.97 ? 0.06 : shot[1], hand[1] + (shot[1] - hand[1]) * t - sag * 4 * t * (1 - t)), hand[2] + (shot[2] - hand[2]) * t};
         double dx = next[0] - last[0], dy = next[1] - last[1], dz = next[2] - last[2], l = Math.max(0.001, Math.sqrt(dx * dx + dy * dy + dz * dz));
         p.move("hose" + i, (float)last[0], (float)last[1], (float)last[2]).turn("hose" + i, (float)-Math.toDegrees(Math.asin(dy / l)), (float)Math.toDegrees(Math.atan2(dx, dz)), 0).size("hose" + i, 1, 1, (float)(l / 0.525));
         last = next;
      }
   }

   // ---------------------------------------------------------------- its air

   @Override
   void sky(GateSky sky) {
      float m = morning(), d = dark(), r = red() ? 0.1F : 0;
      int[] before = {0x041a20, 0x0a323c, 0x5c8c94, 0x33606c, 0x1a3442}, after = {0x0a323c, 0x2c6670, 0xf4c89c, 0x9cc0cc, 0x5a8cb0};
      int[] now = new int[5];
      for (int i = 0; i < 5; i++) {
         now[i] = GateSky.mix(GateSky.mix(GateSky.mix(before[i], 0xc05038, r), after[i], m), 0x04181e, d);
      }
      sky.dome(now);
      if (m > 0) {
         sky.disc(160, -2 + 7 * m, 3, (int)(255 * m) << 24 | 0xFFF0C8, 12, (int)(128 * m) << 24 | 0xFFC880);
      }
      float day = (1 - m) * (1 - d);
      if (day > 0) {
         sky.disc(180, 16, 5, (int)(0x60 * day) << 24 | 0xb8d8d4, 14, (int)(0x38 * day) << 24 | 0xb8d8d4);
      }
      sky.bank(18, 30, 9, GateSky.mix(0x903a5c66, 0x70f0b890, m), 0.03, 4);
      sky.bank(-3, 9, 6, GateSky.mix(0xB0284650, 0x60d8a890, m), -0.02, 9);
   }

   @Override
   int fog() {
      int day = GateSky.mix(red() ? 0x3b5a5e : 0x2c5a62, 0xc8a88c, morning());
      return GateSky.mix(day, 0x061e26, dark()) & 0xFFFFFF;
   }

   @Override
   float fogNear() {
      return mood() == GateS3.CRUSHED ? 45 - 27 * ramp(moodSince(), 0, 24) : 45;
   }

   @Override
   float fogFar() {
      return mood() == GateS3.CRUSHED ? 270 - 200 * ramp(moodSince(), 0, 24) : 270;
   }

   @Override
   void light(float lit, float sky, Vector3f c) {
      float m = morning(), d = 1 - 0.6F * dark(), r = red() ? 0.04F : 0;
      c.set((0.36F + r + 0.78F * lit) * (1 - m) + (0.62F + 0.56F * lit) * m, (0.50F - r + 0.72F * lit) * (1 - m) + (0.56F + 0.52F * lit) * m, (0.53F - r + 0.62F * lit) * (1 - m) + (0.52F + 0.44F * lit) * m).mul(d);
   }
}
