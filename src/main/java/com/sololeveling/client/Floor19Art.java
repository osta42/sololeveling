package com.sololeveling.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.sololeveling.Floor19Map;
import com.sololeveling.Floor19Mobs;
import com.sololeveling.Floor19Mobs.Bearer;
import com.sololeveling.Floor19Mobs.Feeder;
import com.sololeveling.Floor19Mobs.Shade;
import com.sololeveling.Floor19Mobs.Visitor;
import com.sololeveling.FloorMob;
import com.sololeveling.FloorProp;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/** How floor 19 moves (docs/floors/19-last-corridor.md): everything is pulled north, breathes in one beat, and goes to him. */
final class Floor19Art extends FloorArt {
   private static final int DROP = 40;
   /** The hall's states and times: the same numbers as in Floor19Fight. */
   private static final int MOMENT = 1, AFTER = 2, END = 3, SNUFFED = 4;
   private static final int[] ORDER = {0, 1, 2, 4, 5, 7, 8, 9, 10};
   /** The wire's posts, as in Floor19Hall. */
   private static final int SPANS = 5, FOLDS = 9, LOST = 10, ADRIFT = 17;
   private static final float PI = (float)Math.PI;
   private static final Map<Entity, Ease> EASED = new WeakHashMap<>();
   private static float dark;

   private static final class Ease {
      final float[] v = new float[4];
      float last = -1, dt;

      void at(float age) {
         this.dt = this.last < 0 ? 1000 : Math.clamp(age - this.last, 0, 20);
         this.last = age;
      }

      float to(int i, boolean on, float ticks) {
         float step = this.dt / ticks;
         this.v[i] = on ? Math.min(1, this.v[i] + step) : Math.max(0, this.v[i] - step);
         return smooth(this.v[i]);
      }
   }

   private static float smooth(float x) {
      return x * x * (3 - 2 * x);
   }

   private static Ease ease(Entity of, float age) {
      Ease e = EASED.computeIfAbsent(of, k -> new Ease());
      e.at(age);
      return e;
   }

   // ---------------------------------------------------------------- the air

   @Override
   int fog() {
      return 0x120D20;
   }

   @Override
   float fogNear() {
      return 90 - 30 * dark;
   }

   @Override
   float fogFar() {
      return 260 - 60 * dark;
   }

   @Override
   void light(float lit, float sky, Vector3f colours) {
      colours.set(0.30F + 0.95F * lit, 0.26F + 0.76F * lit, 0.38F + 0.50F * lit);
   }

   // ---------------------------------------------------------------- things

   @Override
   void pose(FloorProp prop, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int state, float since) {
      switch (shape) {
         case "hall" -> hall(prop, p, age, state, since);
         case "bell" -> bell(p, state, since);
         case "board" -> board(p, state, since);
         case "runners" -> runners(p, since);
         case "home" -> {
            float far = state / 8F, go = ramp(since, 4, 40);
            p.move("man", 0, 0, -far * go * go).size("man", 1 - 0.25F * go, 1, 1 + 0.5F * go);
            if (since > 41) {
               p.hide("man");
            }
         }
         case "twin" -> shade(p, age, Shade.TWIN, since, 0, 0, 0, state == 1 ? 0 : 1, true);
         case "hose" -> hose(p, age, state);
         case "arc", "line", "beam", "ring" -> warning(shape, p, state, since);
         case "petals" -> {
            for (int i = 0; i < 14; i++) {
               float at = i * 0.9F, fall = Math.clamp((since - at) / 15, 0, 1), gone = ramp(since, 28, 34);
               if (since < at) {
                  p.hide("petal" + i);
                  continue;
               }
               p.move("petal" + i, 0.25F * sin(since * 0.3F + i) * (1 - fall), 3.2F * (1 - fall), 0.25F * sin(since * 0.23F + i * 2) * (1 - fall));
               p.turn("petal" + i, 60 * sin(since * 0.37F + i) * (1 - fall), i * 50 + since * 5 * (1 - fall), 40 * sin(since * 0.29F + i * 3) * (1 - fall)).size("petal" + i, 1 - gone, 1 - gone, 1 - gone);
            }
         }
         case "drop" -> {
            // it hangs, trembles, and is there
            float grow = ramp(since, 0, 8), fall = Math.clamp((since - 18) / 8, 0, 1), ring = ramp(since, 26, 36);
            if (since >= 26) {
               p.hide("drop").size("splash", 0.5F + 1.2F * ring, 1.3F * hold(since, 25, 28, 29, 36) + 0.02F, 0.5F + 1.2F * ring);
            } else {
               p.hide("splash").move("drop", 0, 7 * (1 - fall * fall) + 0.15F * sin(since * 0.7F), 0).size("drop", grow, grow * (1 + 0.5F * fall), grow);
            }
            if (since > 37) {
               p.hide("splash");
            }
         }
         case "wet" -> {
            float in = ramp(since, 0, 6) * (1 - ramp(since, 44, 62));
            p.size("wet", 0.2F + 0.8F * in, 1, 0.2F + 0.8F * in);
            if (since > 62) {
               p.hide("wet");
            }
         }
         default -> {
         }
      }
   }

   /** Drawn out to whoever hangs on it; its length in eighths of a block, and above that how much higher they stand. */
   private static void hose(DeepArt.Pose p, float age, int state) {
      float far = Math.max(0.5F, (state & 127) / 8F), high = (state >> 7) / 8F - 4, pulse = 0.05F * sin(age * 0.8F);
      if (state >> 7 == 0) {
         high = 0;
      }
      p.turn("hose", -(float)Math.toDegrees(Math.atan2(high, far)), 0, 0).size("hose", 1 + pulse, 1, far);
      for (int i = 0; i < 4; i++) {
         float k = 1 - (age * 0.045F + i * 0.25F) % 1;
         p.move("gulp" + i, 0, 2 - 0.875F * k - 1.125F * k * (1 - k) + high * k, far * k).size("gulp" + i, 0.8F + 0.5F * k, 0.8F + 0.5F * k, 1.2F);
      }
      p.move("needle", 0, 1.125F + high, far).turn("needle", 30, 0, 0);
   }

   /** The colour in the state's lowest bits, its length above them: the edge is there at once, the inside fills. */
   private static void warning(String shape, DeepArt.Pose p, int state, float since) {
      String own = (state & 3) == 0 ? "a" : "w";
      p.hide((state & 3) == 0 ? "w" : "a");
      float full = Math.clamp(since / Math.max(1, state >> 2), 0, 1), in = ramp(since, 0, 4), beat = 1 + 0.02F * sin(since * 1.3F);
      if (shape.equals("line") || shape.equals("beam")) {
         p.size(own + "e", in, 1, in).size(own + "f", 1, 1, Math.max(0.02F, full));
      } else {
         p.size(own + "e", in * beat, 1, in * beat).size(own + "f", Math.max(0.02F, full), 1, Math.max(0.02F, full));
      }
   }

   /** 1: struck, as on floor 1. 2: the button is down and stays down. */
   private static void bell(DeepArt.Pose p, int state, float since) {
      if (state != 1) {
         p.hide("wave");
         if (state == 2) {
            p.move("button", 0, -0.055F * ramp(since, 0, 4), 0);
         }
         return;
      }
      float ring = 1 - ramp(since, 0, 46);
      p.move("button", 0, -0.055F * hold(since, 0, 1.5F, 3, 8), 0);
      p.turn("bell", 1.3F * ring * sin(since * 2.1F), 0, 1.8F * ring * sin(since * 2.6F));
      if (since > 18) {
         p.hide("wave");
      } else {
         float wide = 1 + since * 0.55F;
         p.size("wave", wide, 1 - since / 20, wide);
      }
   }

   private static final int[][] SHOWN = {{0, 0, 0, 0, 1}, {4, 8, 1, 1, 3}};

   private static void board(DeepArt.Pose p, int state, float since) {
      int now = Math.clamp(state, 0, 1);
      for (int i = 0; i < 5; i++) {
         float end = i * 7 + 8, over = now == 0 ? 0 : ramp(since, i * 7, end), knock = now > 0 && since > end ? (1 - ramp(since, end, end + 12)) * sin((since - end) * 1.1F) : 0;
         p.turn("leaf" + i, 360 * over + 5 * knock, 0, 0);
         int shows = SHOWN[over < 0.5F ? 0 : 1][i], other = SHOWN[over < 0.5F ? 1 : 0][i];
         if (shows != other) {
            p.hide("leaf" + i + "n" + other);
         }
      }
   }

   // ---------------------------------------------------------------- the hall

   private static float lean(double z) {
      return (float)Floor19Map.lean(z);
   }

   /** Tick of the end at which the lamp nearest to here goes. */
   private static float goes(double z) {
      int best = 0;
      for (int k = 0; k < ORDER.length; k++) {
         if (Math.abs(Floor19Map.LAMPS[ORDER[k]][2] - z) < Math.abs(Floor19Map.LAMPS[ORDER[best]][2] - z)) {
            best = k;
         }
      }
      return 100 + best * 8;
   }

   private static void hall(FloorProp prop, DeepArt.Pose p, float age, int state, float t) {
      int phase = state & 3;
      Ease e = ease(prop, age);
      Vec3 eye = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
      double ex = eye.x - prop.getX(), ez = eye.z - prop.getZ();
      dark = e.to(0, phase == END && t > 170, 60);
      float wind = e.to(2, phase != MOMENT, phase == MOMENT ? 16 : 70);
      float breath = sin(age * 2 * PI / 120) * (phase == MOMENT ? 1 - ramp(t, 0, 5) : 1);
      for (int n = 0; n < Floor19Map.BEDS.length; n++) {
         cubicle(p, n, Math.hypot(Floor19Map.BEDS[n][0] - ex, Floor19Map.BEDS[n][2] - ez), age, phase, t, wind, breath);
      }
      lamps(p, e, age, phase, t, (state & SNUFFED) != 0);
      wire(p, age, phase, t);
      curtain(p, age, phase, t);
      if (!(phase == END && t > 175) && ez > -91) {
         // nobody can see the room behind the cloth
         p.hide("lobbyN").hide("car");
      }
      for (int i = 0; i < 3; i++) {
         p.move("flow" + i, 0, 0, -(age * 0.06F % 8));
      }
      for (int i = 0; i < 8; i++) {
         if (Math.abs(80 - i * 23 - ez) > 60) {
            p.hide("chairs" + i);
         }
      }
      for (int i = 0; i < Floor19Map.SEATS.length; i++) {
         p.mode("seat" + i, Math.abs(Floor19Map.SEATS[i][2] - ez) > 70 ? 3 : 0);
      }
      for (int i = 0; i < ADRIFT; i++) {
         float slow = age * 2 * PI / 800 + i * 1.7F;
         p.move("a" + i, 0.3F * sin(slow * 1.3F), 0.35F * sin(slow * 1.7F + i), 1.2F * sin(slow));
         if (i == 5) {
            // the wheel still turns
            p.turn("a5", age * 0.5F % 360, 6 * sin(slow), 0);
         } else {
            p.turn("a" + i, 5 * sin(slow * 0.8F), 12 * sin(slow * 0.6F), 5 * sin(slow * 0.7F + 1));
         }
      }
      for (int i = 0; i < LOST; i++) {
         float slow = age * 2 * PI / 800 + i * 0.63F;
         p.move("b" + i, 0, 0.3F * sin(slow * 1.4F), 1.0F * sin(slow)).turn("b" + i, 4 * sin(slow * 0.9F), 3 * sin(slow * 0.7F), 5 * sin(slow * 0.6F));
      }
      p.size("foot", 1, 1 + 0.5F * (0.5F + 0.5F * breath), 1);
      p.turn("lamp8", 1.6F * sin(age * 0.04F), 0, 1.2F * sin(age * 0.031F));
   }

   private static void cubicle(DeepArt.Pose p, int n, double far, float age, int phase, float t, float wind, float breath) {
      double[] b = Floor19Map.BEDS[n];
      float lean = lean(b[2]), turn = (float)b[4];
      p.turn("k" + n, 0, turn, 0);
      if (far > 58) {
         p.hide("f" + n);
      }
      // cloth pulled north keeps its length: turn, stretch, turn back (what it leans to is a slant, not a turn of the whole)
      float gust = 0.75F + 0.25F * sin(age * 0.045F + n * 0.9F) + 0.1F * sin(age * 0.13F + n);
      float slant = (float)Math.toRadians(50 * lean * wind * gust + 0.8F * sin(age * 0.05F + n) * wind), q = (float)Math.sin(slant), c = (float)Math.cos(slant);
      p.turn("v" + n, (float)Math.toDegrees(Math.atan2(-(1 + q), c)), 180 - turn, 0).size("v" + n, 1, (float)Math.sqrt(1 + q), (float)Math.sqrt(Math.max(0.01, 1 - q)));
      p.turn("x" + n, 45, 0, 0).turn("w" + n, 0, turn - 180, 0);
      String man = "p" + n, up = "q" + n;
      float longer = 1 + 0.4F * lean;
      if (phase == END) {
         float off = goes(b[2]), open = ramp(t, off - 30, off + 4);
         p.size("l" + n, 1 - 0.8F * open, 1, 1 + 1.4F * open).size("r" + n, 1 - 0.8F * open, 1, 1 + 1.4F * open);
         if (t > off) {
            p.mode("w" + n, 1).mode("l" + n, 1).mode("r" + n, 1);
         }
         p.hide(man).hide(up);
         if (open > 0.1F) {
            p.hide(man + "b");
         }
         return;
      }
      if (phase == AFTER) {
         p.hide(man).hide(up);
         return;
      }
      if (phase == MOMENT && t >= 140) {
         p.hide(man);
         float stand = ramp(t, 140, 146), down = ramp(t, 148, 156);
         if (t > 156) {
            p.hide(up);
         } else {
            p.size(up, longer, Math.max(0.02F, stand * (1 - down)), 1).move(up, 0, -0.35F * down, 0);
         }
         return;
      }
      p.hide(up);
      // all of them in the same tick
      float sit = phase == MOMENT ? ramp(t, 60, 65) : 0, look = phase == MOMENT ? ramp(t, 100, 118) : 0;
      p.size(man, longer * (1 - 0.25F * sit), 1 + 0.12F * lean, 1);
      p.size(man + "t", 1, 1 + 0.09F * breath * (1 - sit), 1).turn(man + "t", 0, 0, -74 * sit);
      p.turn(man + "h", 0, 0, 58 * sit - 14 * look).turn(man + "a", 0, 0, 46 * sit);
   }

   private static void lamps(DeepArt.Pose p, Ease e, float age, int phase, float t, boolean snuffed) {
      float out = e.to(1, snuffed, 6);
      for (int i = 0; i < Floor19Map.LAMPS.length; i++) {
         double[] l = Floor19Map.LAMPS[i];
         boolean off = (Floor19Map.DEAD & 1 << i) != 0 || i == 9 && out > 0.5F;
         if (phase == END) {
            for (int k = 0; k < ORDER.length; k++) {
               off |= ORDER[k] == i && t >= 100 + k * 8;
            }
         }
         p.mode("lamp" + i, off ? 1 : 0);
         if (off) {
            p.hide("edge" + i);
         } else {
            float beat = 1 + 0.002F * sin(age * 0.08F + i);
            p.size("edge" + i, beat, 1, beat);
         }
         if (i == 8) {
            continue;
         }
         float shake = phase == MOMENT ? hold(t, 44, 46, 60, 90) * 1.6F * sin(age * 1.3F + i) : i == 9 && out > 0 && out < 1 ? 3 * sin(age * 1.7F) : 0;
         p.turn("lamp" + i, 65 * lean(l[2]) + 1.1F * sin(age * 0.05F + i * 1.7F) + shake, 0, 0.9F * sin(age * 0.041F + i * 0.9F));
      }
   }

   private static void wire(DeepArt.Pose p, float age, int phase, float t) {
      float slack = phase == END ? ramp(t, 60, 72) : 0, swing = phase == END ? ramp(t, 60, 72) * (1 - ramp(t, 70, 190)) : 0;
      float hum = phase == MOMENT ? hold(t, 28, 32, 48, 110) : phase == END ? 0 : 0.16F;
      for (int i = 0; i < SPANS; i++) {
         float shiver = 1.1F * hum * sin(age * 2.7F + i * 0.8F), fall = slack * (13 + (i & 1) * 3) + 3 * swing * sin(t * 0.33F + i), side = 9 * swing * sin(t * 0.21F + i);
         p.turn("wireA" + i, -fall + shiver, side, 0).turn("wireB" + i, fall - shiver, -side, 0);
      }
      if (phase == MOMENT && t >= 30 && t < 44.5F) {
         float go = Math.clamp((t - 30) / 14, 0, 1);
         p.move("spark", 0, 0, 40 * go);
      } else {
         p.hide("spark");
      }
   }

   private static void curtain(DeepArt.Pose p, float age, int phase, float t) {
      for (int side = 0; side < 2; side++) {
         String name = side == 0 ? "foldW" : "foldE";
         int s = side == 0 ? -1 : 1;
         for (int i = 0; i < FOLDS; i++) {
            float open = phase == END ? ramp(t, 180 + i * 1.5F, 214 + i * 2) : 0, home = 0.55F + 1.08F * i, gathered = 5.15F + 0.52F * i, ripple = open > 0 && open < 1 ? 3 * sin(t * 0.5F - i * 0.7F) : 0;
            p.move(name + i, s * (gathered - home) * open, 0, 0).size(name + i, 1 - 0.48F * open, 1, 1 + 0.9F * open);
            p.turn(name + i, 0.7F * sin(age * 0.028F + i * 0.6F + side) + 0.4F, 0, s * ripple * 0.3F);
         }
      }
   }

   // ---------------------------------------------------------------- those who run

   private static final double[][][] ROADS = new double[Floor19Map.BEDS.length][][];
   private static final double[] LONG = new double[Floor19Map.BEDS.length];

   private static double hash(int a, int b) {
      double h = Math.sin(a * 12.9898 + b * 78.233) * 43758.5453;
      return h - Math.floor(h);
   }

   /** From the foot of a curtain to the runner, up it, round one end of the desk, and to where all meet. */
   private static double[][] road(int n) {
      if (ROADS[n] == null) {
         double[] b = Floor19Map.BEDS[n];
         double lane = (hash(n, 1) - 0.5) * 2.6, a = Math.toRadians(b[4]);
         double fx = b[0] + Math.sin(a) * 3.2, fz = b[2] + Math.cos(a) * 3.2;
         double[][] road = n % 3 == 1
            ? new double[][] {{fx, fz}, {lane, Math.min(fz - 3, 66)}, {lane, -40}, {-6, -44.5}, {-19.5, -46}, {-19.5, -56}, {lane - 3, -64}, {0, -85}}
            : new double[][] {{fx, fz}, {lane, Math.min(fz - 3, 66)}, {lane, -39}, {6.4 + lane * 0.4, -46}, {6.4 + lane * 0.4, -53}, {lane, -60}, {0, -85}};
         if (b[2] > 66) {
            road[1][1] = fz - 3;
         }
         double sum = 0;
         for (int i = 1; i < road.length; i++) {
            sum += Math.hypot(road[i][0] - road[i - 1][0], road[i][1] - road[i - 1][1]);
         }
         LONG[n] = sum;
         ROADS[n] = road;
      }
      return ROADS[n];
   }

   private static void runners(DeepArt.Pose p, float t) {
      for (int n = 0; n < Floor19Map.BEDS.length; n++) {
         String run = "run" + n;
         double[][] road = road(n);
         float from = (float)hash(n, 2) * 8, to = 70 + (float)hash(n, 3) * 16, go = Math.clamp((t - from) / (to - from), 0, 1);
         if (t < from || t > to + 8) {
            p.hide(run);
            continue;
         }
         double left = LONG[n] * go * (0.55 + 0.45 * go);
         int i = 1;
         double piece = 0;
         for (; i < road.length; i++) {
            piece = Math.hypot(road[i][0] - road[i - 1][0], road[i][1] - road[i - 1][1]);
            if (left <= piece || i == road.length - 1) {
               break;
            }
            left -= piece;
         }
         double at = Math.min(1, left / Math.max(0.01, piece)), dx = road[i][0] - road[i - 1][0], dz = road[i][1] - road[i - 1][1];
         double x = road[i - 1][0] + dx * at, z = road[i - 1][1] + dz * at, y = Floor19Map.under(x, z);
         if (y == Floor19Map.NONE) {
            y = 0;
         }
         float in = ramp(t, from, from + 5) * (1 - ramp(t, to, to + 8)), weave = 9 * sin(t * 0.6F + n);
         p.move(run, (float)x, (float)y + 0.012F * (n % 5), (float)z + 40).turn(run, 0, (float)Math.toDegrees(Math.atan2(-dx, -dz)) + weave, 0);
         p.size(run, in * (1 + 0.12F * sin(t * 0.9F + n)), 1, in * (1.1F + 0.5F * hold(t, from, from + 14, to - 12, to)));
      }
   }

   // ---------------------------------------------------------------- creatures

   @Override
   void pose(FloorMob mob, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int act, float t, float walk, float step, float dying) {
      Ease e = ease(mob, age);
      float up = e.to(0, !mob.flag(Floor19Mobs.LIT) && act != FloorMob.SLEEP, 15);
      float at = age + mob.getId() * 3;
      switch (shape) {
         case "visitor" -> {
            hang(p, act, t, up, at, dying);
            visitor(p, at, act, t, walk, step, dying, up);
         }
         case "feeder" -> {
            hang(p, act, t, up, at, dying);
            for (int i = 0; i < 4; i++) {
               if (mob.flag(Feeder.BROKEN + i)) {
                  p.hide("juice" + i).hide("bead" + i);
               }
            }
            feeder(p, at, act, t, walk, step, dying, up, e.to(1, mob.flag(Feeder.DRINKS), 7));
         }
         case "bearer" -> {
            hang(p, act, t, up, at, dying);
            // both may be broken off at any tick: he straightens up by himself
            bearer(p, at, act, t, walk, step, dying, e.to(1, act == Bearer.CARRY && t < 40, 6), e.to(2, act == Bearer.CHARGE && t >= 24 && t < 48 && walk > 0.15F, 5));
         }
         case "shade" -> shade(p, at, act, t, walk, step, dying, up, false);
         default -> {
         }
      }
   }

   /** Away from lamps they hang over the floor; at the line they stop, know it, and drop. */
   private static void hang(DeepArt.Pose p, int act, float t, float up, float age, float dying) {
      if (dying > 0) {
         return;
      }
      float high = act == DROP ? 1 - ramp(t, 9.5F, 12) : up;
      p.move("all", 0, high * (0.6F + 0.06F * sin(age * 0.07F)), 0);
   }

   /** Pieces do not fall: they part and go off to the north, each at its own time. The body keeps the way it looked, so this is its back. */
   private static void part(DeepArt.Pose p, String bone, float dying, float from, float x, float y, float z, float spin) {
      float go = Math.max(0, (dying - from) / (1 - from)), k = go * go;
      p.move(bone, x * k, y * k + 0.4F * go, z * k).turn(bone, spin * k, spin * 0.7F * k, spin * 0.5F * k);
      float left = 1 - ramp(dying, from + (1 - from) * 0.55F, 1);
      p.size(bone, Math.max(0.01F, left), Math.max(0.01F, left), Math.max(0.01F, left));
   }

   private static void visitor(DeepArt.Pose p, float age, int act, float t, float walk, float step, float dying, float up) {
      float a = sin(step), idle = sin(age * 0.05F), feet = walk * (1 - up);
      if (act != Visitor.CANE && act != Visitor.THRUST || dying > 0) {
         p.hide("knob");
      }
      for (int i = 0; i < 10; i++) {
         float round = PI * 2 * (i + 0.5F) / 10, front = sin(round);
         p.turn("tail" + i, (3 * sin(age * 0.06F + i) + 12 * walk * (front < 0 ? 1.4F : -0.2F) + 5 * a * walk) + 5 * up * sin(age * 0.09F + i * 1.3F), 0, 3 * sin(age * 0.05F + i * 2) * (1 + up));
      }
      for (int i = 0; i < 3; i++) {
         p.turn("veil" + i, -5 * walk + 2.2F * sin(age * 0.07F + i * 1.3F), 0, 1.4F * sin(age * 0.05F + i));
      }
      if (dying > 0) {
         // the flowers first: down on one knee, laid, straightened; then nobody is left to hold the coat up
         float kneel = ramp(dying, 0, 0.25F), fuss = hold(dying, 0.25F, 0.32F, 0.42F, 0.5F);
         p.move("hips", 0, -0.5F * kneel, 0).turn("body", 34 * kneel, 0, 0).turn("legL", -70 * kneel, 0, 0).turn("shinL", 84 * kneel, 0, 0).turn("legR", -4 * kneel, 0, 0).turn("shinR", 78 * kneel, 0, 0);
         p.turn("armL", -34 * kneel, 0, 6 * sin(dying * 60) * fuss).turn("foreL", -14 * kneel, 0, 0).turn("armR", -30 * kneel, -14 * fuss, 5 * sin(dying * 50) * fuss).turn("head", 22 * kneel, 0, 0);
         if (dying > 0.34F) {
            p.hide("bunch");
         }
         part(p, "armR", dying, 0.42F, 0.5F, 0.4F, -2, 90);
         part(p, "armL", dying, 0.48F, -0.5F, 0.5F, -2.4F, -70);
         part(p, "body", dying, 0.55F, 0, 0.5F, -2.6F, 40);
         part(p, "waist", dying, 0.5F, 0.2F, 0.2F, -1.4F, 30);
         part(p, "legL", dying, 0.6F, -0.3F, 0.3F, -1.8F, 60);
         part(p, "legR", dying, 0.62F, 0.3F, 0.3F, -1.8F, -60);
         for (int i = 0; i < 10; i++) {
            part(p, "tail" + i, dying, 0.5F + 0.02F * i, sin(i) * 0.6F, 0.4F, -2, 80 - i * 14);
         }
         // the hat last
         float hat = ramp(dying, 0.7F, 1);
         p.move("hat", 0, 0.7F * hat, -0.4F * hat).turn("hat", -30 * hat, 60 * hat, 0);
         return;
      }
      p.move("hips", 0, 0.035F * Math.abs(a) * feet, 0).turn("hips", 6 * up * walk, 3 * a * feet, 0);
      p.turn("body", 2 + 6 * walk + idle, -3 * a * walk, 0).turn("head", 3 - 4 * walk + 1.5F * idle, 5 * sin(age * 0.027F), 2 * sin(age * 0.031F));
      p.turn("legL", -30 * a * feet + 8 * up, 0, 0).turn("legR", 30 * a * feet + 14 * up, 0, 0).turn("shinL", 24 * Math.max(0, a) * feet + 12 * up, 0, 0).turn("shinR", 24 * Math.max(0, -a) * feet + 20 * up, 0, 0);
      p.turn("armR", 14 * a * walk, 0, 0).turn("cane", -14 * a * walk, 0, 0);
      switch (act) {
         case FloorMob.SLEEP -> sit(p, age, 1, 0);
         case FloorMob.WAKE -> sit(p, age, 1 - ramp(t, 13, 24), hold(t, 2, 7, 10, 15));
         case FloorMob.REEL -> {
            float r = hold(t, 0, 3, 9, 14);
            p.turn("body", -24 * r, 14 * r, 8 * r).turn("head", -18 * r, 0, 12 * r).turn("armR", -30 * r, 0, 46 * r).turn("armL", 10 * r, 0, -26 * r).move("hat", 0.03F * r, 0.12F * r, -0.08F * r).turn("hat", -14 * r, 0, 8 * r);
         }
         case DROP -> drop(p, t);
         case Visitor.CANE -> {
            // drawn back beside the hat, then across
            float back = hold(t, 0, 9, 14, 16), cut = ramp(t, 14, 17) * (1 - ramp(t, 21, 28));
            p.turn("body", -6 * back + 12 * cut, -34 * back + 46 * cut, 0).turn("head", 0, 26 * back - 30 * cut, 0).move("hips", 0, -0.05F * back, -0.1F * back + 0.25F * cut);
            p.turn("armR", -128 * back - 78 * cut, -16 * back + 48 * cut, 26 * back).turn("foreR", -48 * back - 4 * cut, 0, 0).turn("cane", -70 * back - 84 * cut, 0, 30 * cut);
            p.turn("armL", 12 * back, 0, -8 * back);
            float flash = hold(t, 5, 9, 14, 17) * (1.2F + 0.3F * sin(t * 1.6F));
            p.size("knob", Math.max(0.01F, flash), Math.max(0.01F, flash), Math.max(0.01F, flash));
         }
         case Visitor.THRUST -> {
            // drawn back at the hip, a false start, a wait, and then it comes
            float back = hold(t, 0, 8, 29, 31), lie = hold(t, 14, 16.5F, 17.5F, 21), out = ramp(t, 29, 31.5F) * (1 - ramp(t, 36, 46)), still = hold(t, 20, 23, 28, 30), draw = back * (1 - 0.45F * lie);
            p.turn("hips", 0, 0, 0).move("hips", 0, -0.09F * back - 0.12F * out, -0.16F * draw + 0.42F * out);
            p.turn("body", 8 * back + 16 * out, -38 * draw + 44 * out, 0).turn("head", -6 * back - 10 * out, 34 * draw - 40 * out, 7 * still);
            p.turn("armR", 42 * draw - 88 * out, 34 * draw - 40 * out, 10 * back).turn("foreR", -98 * draw - 2 * out, 0, 0).turn("cane", -34 * draw + 2 * out, 0, 0);
            p.turn("armL", 18 * back + 34 * out, 0, -12 * back - 22 * out);
            p.turn("legL", -16 * back - 30 * out, 0, 0).turn("shinL", 18 * back + 26 * out, 0, 0).turn("legR", 14 * back + 30 * out, 0, 0).turn("shinR", 10 * back, 0, 0);
            for (int i = 0; i < 10; i++) {
               p.turn("tail" + i, 26 * out * (sin(PI * 2 * (i + 0.5F) / 10) < 0 ? 1 : 0.2F), 0, 0);
            }
            // once for the lie, and brighter for the truth
            float flash = 0.7F * lie + hold(t, 24, 28, 31, 34) * (1.3F + 0.3F * sin(t * 1.7F));
            p.size("knob", Math.max(0.01F, flash), Math.max(0.01F, flash), Math.max(0.01F, flash));
         }
         case Visitor.YIELD -> {
            // it gives way like somebody in a doorway: a hand to the hat, the coat swept in before it
            float give = hold(t, 0, 4, 12, 17), skip = sin(t * 0.9F) * give;
            p.move("hips", 0, 0.05F * Math.abs(skip), 0).turn("hips", -10 * give, 0, 0).turn("body", -8 * give, 12 * give, 0).turn("head", 20 * give, -10 * give, 6 * give);
            p.turn("armL", 20 * give, 0, -34 * give).turn("armR", -112 * give, -18 * give, 10 * give).turn("foreR", -58 * give, 0, 0).turn("cane", 118 * give, 0, 24 * give);
            p.turn("legL", 26 * skip, 0, 0).turn("legR", -26 * skip, 0, 0).turn("shinL", 16 * give, 0, 0).turn("shinR", 16 * give, 0, 0);
            for (int i = 0; i < 10; i++) {
               p.turn("tail" + i, -30 * give * (sin(PI * 2 * (i + 0.5F) / 10) > 0 ? 1 : 0.35F), 0, 0);
            }
         }
         case Visitor.ACROSS -> {
            float lean = hold(t, 0, 14, 19, 21), go = ramp(t, 20, 22) * (1 - ramp(t, 27, 36));
            p.turn("hips", -22 * lean + 40 * go, 0, 0).move("hips", 0, 0, -0.25F * lean).turn("head", 14 * lean - 26 * go, 0, 0);
            p.turn("armR", 20 * lean - 96 * go, 0, 40 * lean).turn("cane", -20 * lean + 6 * go, 0, 0).turn("armL", 24 * lean + 26 * go, 0, -34 * lean);
            for (int i = 0; i < 10; i++) {
               float round = PI * 2 * (i + 0.5F) / 10;
               // the coat opens like a door
               p.turn("tail" + i, 44 * go - 18 * sin(round) * lean, 0, 42 * (float)Math.cos(round) * lean);
            }
         }
         case Visitor.FLOWERS -> {
            float out = hold(t, 0, 10, 26, 36), shake = 7 * sin(t * 1.1F) * hold(t, 10, 13, 22, 26);
            p.turn("armL", -52 * out, 22 * out, shake).turn("foreL", 26 * out, 0, 0).turn("body", 10 * out, 12 * out, 0).turn("head", 12 * out, 0, -6 * out).turn("bunch", 26 * out, 0, shake).turn("armR", 16 * out, 0, 8 * out);
         }
         default -> {
         }
      }
   }

   private static void sit(DeepArt.Pose p, float age, float sit, float touch) {
      p.move("hips", 0, -0.38F * sit, -0.06F * sit);
      for (String side : new String[] {"L", "R"}) {
         p.turn("leg" + side, -82 * sit, 0, 0).turn("shin" + side, 80 * sit, 0, 0);
      }
      for (int i = 0; i < 10; i++) {
         float front = sin(PI * 2 * (i + 0.5F) / 10);
         p.turn("tail" + i, front > 0.2F ? -62 * sit : front < -0.2F ? 24 * sit : -20 * sit, 0, 0);
         if (front < -0.2F) {
            p.size("tail" + i, 1, 1 - 0.35F * sit, 1);
         }
      }
      // bent over whoever lies there; once, before it rises, a hand on the blanket
      p.turn("body", 14 * sit + 10 * touch, 0, 0).turn("head", 20 * sit + 2 * sin(age * 0.03F) * sit, 0, 0);
      p.turn("armR", -10 * sit - 50 * touch, 0, 0).turn("cane", 8 * sit + 40 * touch, 0, 8 * sit).turn("armL", 12 * sit, 0, 0);
   }

   /** Ten ticks over the line without a movement, then thirty on its knees. */
   private static void drop(DeepArt.Pose p, float t) {
      float still = hold(t, 0, 3, 9, 11), knees = hold(t, 10, 13, 33, 40), jolt = hold(t, 11, 12.5F, 13, 18);
      p.turn("head", -14 * still + 34 * knees, 0, 0).turn("body", -6 * still + 26 * knees + 12 * jolt, 0, 4 * knees);
      p.move("hips", 0, -0.55F * knees, 0);
      for (String side : new String[] {"L", "R"}) {
         p.turn("leg" + side, -14 * knees, 0, 0).turn("shin" + side, 92 * knees, 0, 0).turn("arm" + side, -20 * knees, 0, (side.equals("L") ? -16 : 16) * knees);
      }
      for (int i = 0; i < 10; i++) {
         float round = PI * 2 * (i + 0.5F) / 10;
         p.turn("tail" + i, -28 * sin(round) * knees, 0, 28 * (float)Math.cos(round) * knees).size("tail" + i, 1, 1 - 0.35F * knees, 1);
      }
   }

   private static void feeder(DeepArt.Pose p, float age, int act, float t, float walk, float step, float dying, float up, float drinks) {
      for (int i = 0; i < 5; i++) {
         p.turn("wheel" + i, 0, 25 * sin(age * 0.04F + i * 2) * up, 0);
      }
      float beads = act == Feeder.DROPS ? 1 : 0;
      for (int i = 0; i < 4; i++) {
         float side = i < 2 ? -1 : 1, slow = age * 0.045F + i * 1.7F;
         p.turn("bottle" + i, 3 * sin(age * 0.08F + i) + 8 * walk * sin(step * 2 + i), 0, 3 * sin(age * 0.07F + i * 2));
         // four arms that feel their way
         p.turn("tube" + i, 9 * sin(slow), 0, side * (6 + 6 * sin(slow * 1.3F))).turn("tube" + i + "b", 14 * sin(slow * 1.1F + 1), 0, side * 8 * sin(slow * 0.8F)).turn("tube" + i + "c", 20 * sin(slow * 1.4F + 2), 10 * sin(slow), 0);
         p.size("juice" + i, 1, 0.9F + 0.05F * sin(age * 0.1F + i), 1);
         if (beads == 0) {
            p.hide("bead" + i);
         }
      }
      p.turn("sleeve", 5 * sin(age * 0.05F) + 10 * walk, 0, 4 * sin(age * 0.041F));
      p.turn("pole", 5 * walk + 1.2F * sin(age * 0.05F), 5 * sin(age * 0.02F), 2 * walk * sin(step)).turn("top", 2 * sin(age * 0.06F), 4 * sin(age * 0.033F), 2 * sin(age * 0.043F));
      if (dying > 0) {
         for (int i = 0; i < 4; i++) {
            // empty from left to right
            float empty = ramp(dying, 0.06F + i * 0.1F, 0.2F + i * 0.1F);
            p.size("juice" + i, 1, Math.max(0.02F, 1 - empty), 1);
            if (empty >= 1) {
               p.hide("juice" + i);
            }
            p.turn("tube" + i, 0, 0, 0).turn("tube" + i + "b", -10 * empty, 0, 0).turn("tube" + i + "c", 26 * empty, 0, 0);
            part(p, "bottle" + i, dying, 0.82F, 0, 0.2F, -0.8F, 20);
         }
         // it stands a while with nothing to hold, and tips over
         float tip = Math.clamp((dying - 0.68F) / 0.17F, 0, 1), knock = hold(dying, 0.85F, 0.88F, 0.89F, 0.95F);
         p.turn("all", -86 * tip * tip + 5 * knock, 0, 0);
         float gone = 1 - ramp(dying, 0.92F, 1);
         p.size("all", 1, 1, Math.max(0.02F, gone));
         return;
      }
      if (drinks > 0) {
         // it leans back on the tube, and its bottles fill in gulps
         p.turn("pole", -9 * drinks + 2.5F * sin(age * 0.8F) * drinks, 0, 0).turn("top", -6 * drinks, 0, 0);
         p.turn("tube1", -74 * drinks, 6 * drinks, 0).turn("tube1b", 8 * drinks, 0, 0).turn("tube1c", 34 * drinks, 0, 0).turn("tube2", -30 * drinks, 0, 26 * drinks);
         for (int i = 0; i < 4; i++) {
            float gulp = 0.5F + 0.5F * sin(age * 0.52F - i * 0.8F);
            p.size("juice" + i, 1 + 0.12F * gulp * drinks, 1 + 0.1F * gulp * drinks, 1 + 0.12F * gulp * drinks).turn("bottle" + i, 5 * sin(age * 0.8F + i) * drinks, 0, 0);
         }
      }
      switch (act) {
         case Feeder.DRIP -> {
            // one tube winds itself up behind the pole and is shot out flat
            float coil = hold(t, 0, 14, 21, 23), out = ramp(t, 21, 23.5F) * (1 - ramp(t, 27, 38)) * (1 - drinks), shiver = 3 * sin(t * 2.1F) * hold(t, 8, 14, 20, 22);
            p.turn("pole", 10 * coil + 14 * out, 24 * coil - 14 * out, 0).turn("top", shiver * 0.5F, 0, shiver);
            p.turn("tube1", 58 * coil - 84 * out, 12 * out, -14 * coil).turn("tube1b", -118 * coil - 6 * out, 0, 0).turn("tube1c", 96 * coil + 10 * out, 0, 0).size("tube1", 1, 1 + 1.6F * out, 1);
            p.size("juice1", 1 + 0.2F * coil, 1 - 0.35F * coil, 1 + 0.2F * coil).turn("bottle1", 16 * coil - 22 * out, 0, 0);
            p.turn("tube0", -16 * coil, 0, -34 * coil).turn("tube2", 10 * coil, 0, 16 * coil).turn("tube3", -16 * coil, 0, 34 * coil);
         }
         case Feeder.ROLL -> {
            float kick = hold(t, 0, 2, 3, 6), go = hold(t, 3, 6, 15, 23), rattle = sin(t * 1.8F) * hold(t, 2, 5, 17, 24);
            p.turn("pole", 16 * kick - 20 * go + 13 * hold(t, 15, 18, 19, 24), 0, 4 * rattle).turn("top", 8 * go, 0, 6 * rattle);
            for (int i = 0; i < 4; i++) {
               float side = i < 2 ? -1 : 1;
               // its tubes stay behind for a moment, spread as if to keep somebody off
               p.turn("tube" + i, 24 * kick - 58 * go, 0, side * 24 * go).turn("tube" + i + "b", -18 * go, 0, 0).turn("bottle" + i, 18 * rattle * (i % 2 == 0 ? 1 : -1), 0, 9 * rattle);
            }
            for (int i = 0; i < 5; i++) {
               p.turn("wheel" + i, 0, 50 * sin(t * 1.3F + i * 2) * go, 0);
            }
         }
         case FloorMob.SLEEP -> {
            for (int i = 0; i < 4; i++) {
               p.turn("tube" + i + "c", -16, 0, 0).size("juice" + i, 1, 0.8F, 1);
            }
            p.turn("top", 8, 0, 0);
         }
         case FloorMob.WAKE -> {
            float rise = hold(t, 0, 8, 12, 20), shiver = 5 * sin(t * 1.9F) * hold(t, 0, 4, 12, 18);
            p.turn("top", 8 * (1 - ramp(t, 0, 10)) - 8 * rise, shiver, shiver * 0.6F);
            for (int i = 0; i < 4; i++) {
               p.turn("tube" + i, -34 * rise, 0, (i < 2 ? -22 : 22) * rise).turn("tube" + i + "c", -40 * rise, 0, 0);
            }
         }
         case FloorMob.REEL -> {
            float r = hold(t, 0, 3, 9, 14);
            p.turn("pole", -16 * r, 24 * sin(t * 0.5F) * r, 9 * r).turn("top", -10 * r, 0, 12 * sin(t * 0.9F) * r);
            for (int i = 0; i < 4; i++) {
               p.turn("tube" + i, -40 * r, 0, (i < 2 ? -46 : 46) * r).turn("bottle" + i, 24 * sin(t * 1.1F + i) * r, 0, 0);
            }
         }
         case DROP -> {
            float knees = hold(t, 10, 13, 33, 40), jolt = hold(t, 10, 12, 13, 20);
            p.turn("pole", 30 * knees, 0, 10 * knees).turn("top", 16 * knees + 10 * jolt, 0, 0).move("all", 0, -0.12F * knees, 0);
            for (int i = 0; i < 4; i++) {
               p.turn("tube" + i, 20 * knees, 0, (i < 2 ? -20 : 20) * knees).turn("bottle" + i, 26 * jolt * sin(t + i), 0, 0);
            }
         }
         case Feeder.DROPS -> {
            float lift = hold(t, 0, 8, 44, 58);
            p.turn("top", -8 * lift, 0, 0).turn("pole", -4 * lift, 0, 0);
            for (int i = 0; i < 4; i++) {
               float own = t - i * 6, bright = hold(own, 0, 5, 14, 26), rise = ramp(own, 4, 16), gone = ramp(own, 16, 19);
               p.size("juice" + i, 1 + 0.16F * bright, 1 - 0.3F * ramp(own, 5, 14) + 0.12F * bright, 1 + 0.16F * bright);
               p.turn("tube" + i, -30 * lift, 0, (i < 2 ? -30 : 30) * lift);
               if (own < 4 || own > 19) {
                  p.hide("bead" + i);
               } else {
                  // each climbs out of its bottle, hangs, and is off
                  float s = (0.5F + 0.9F * rise) * (1 - gone);
                  p.move("bead" + i, 0, 1.3F * rise + 3 * gone, 0).size("bead" + i, s, s * (1 + gone), s);
               }
            }
         }
         case Feeder.NEEDLE -> {
            float coil = hold(t, 0, 11, 15, 17), out = ramp(t, 16, 18) * (1 - ramp(t, 21, 30));
            p.turn("pole", -10 * coil + 20 * out, -18 * coil + 16 * out, 0);
            p.turn("tube2", 46 * coil - 78 * out, -10 * out, 18 * coil).turn("tube2b", -96 * coil - 8 * out, 0, 0).turn("tube2c", 92 * coil + 6 * out, 0, 0);
            // it is longer than it looked
            p.size("tube2", 1, 1 + 1.1F * out, 1);
            p.turn("tube1", 14 * coil, 0, -20 * coil).turn("bottle2", 10 * coil - 18 * out, 0, 0);
         }
         default -> {
         }
      }
   }

   private static void bearer(DeepArt.Pose p, float age, int act, float t, float walk, float step, float dying, float holds, float runs) {
      float a = sin(step * 0.8F), idle = sin(age * 0.045F);
      boolean swings = act == Bearer.STRAP && dying <= 0;
      if (!swings) {
         p.hide("strap");
      }
      p.move("hips", 0, -0.03F * (1 + idle) + 0.05F * Math.abs(a) * walk, 0).turn("hips", 0, 5 * a * walk, 3.4F * a * walk);
      p.turn("body", 2 * idle + 3 * walk, -5 * a * walk, -2 * a * walk).turn("head", 4 * idle, 10 * sin(age * 0.021F), 0);
      p.turn("legL", -25 * a * walk, 0, 0).turn("legR", 25 * a * walk, 0, 0).turn("shinL", 20 * Math.max(0, a) * walk, 0, 0).turn("shinR", 20 * Math.max(0, -a) * walk, 0, 0);
      p.turn("armL", 14 * a * walk + 2 * idle, 0, -2).turn("armR", -14 * a * walk + 2 * idle, 0, 2).turn("apron", -3 * walk + 5 * a * walk, 0, 0).turn("skirt", 6 * walk, 0, 0);
      // the chair answers every step a little late
      p.turn("chair", 2.5F * sin(step * 1.6F - 0.9F) * walk + 0.8F * idle, 0, 3 * sin(step * 0.8F - 0.8F) * walk).turn("rug", 5 * sin(age * 0.05F) + 8 * walk, 0, 3 * sin(age * 0.037F));
      if (dying > 0) {
         // he kneels, turns his back to the doors, and holds the chair still for somebody who does not come
         float kneel = ramp(dying, 0.02F, 0.26F), still = ramp(dying, 0.2F, 0.32F);
         p.move("hips", 0, -0.72F * kneel, 0).turn("hips", 4 * kneel, 0, 0).turn("body", 18 * kneel, 0, 0).turn("head", 26 * still, 0, 0);
         p.turn("legL", -66 * kneel, 8 * kneel, 0).turn("shinL", 70 * kneel, 0, 0).turn("legR", -2 * kneel, 0, 0).turn("shinR", 84 * kneel, 0, 0).turn("apron", -44 * kneel, 0, 0).turn("skirt", 30 * kneel, 0, 0);
         p.turn("armL", 58 * still, 0, -22 * still).turn("armR", 58 * still, 0, 22 * still).turn("foreL", 26 * still, 0, 0).turn("foreR", 26 * still, 0, 0).turn("chair", -14 * kneel, 0, 0);
         part(p, "head", dying, 0.62F, 0, 0.6F, -1.4F, 50);
         part(p, "armL", dying, 0.66F, -0.9F, 0.4F, -1.6F, 60);
         part(p, "armR", dying, 0.68F, 0.9F, 0.4F, -1.6F, -60);
         part(p, "legL", dying, 0.72F, -0.4F, 0.2F, -1.2F, 40);
         part(p, "legR", dying, 0.72F, 0.4F, 0.2F, -1.2F, -40);
         part(p, "apron", dying, 0.68F, 0, 0.2F, -1.4F, 30);
         part(p, "skirt", dying, 0.7F, 0, 0.3F, -1.6F, -30);
         // the chair goes last
         float go = ramp(dying, 0.7F, 1);
         p.move("body", 0, 1.1F * go, -3.4F * go * go).turn("body", -12 * go, 0, 0).size("body", 1 - 0.55F * go, 1 - 0.55F * go, 1 - 0.55F * go);
         return;
      }
      if (holds > 0) {
         // both arms before him, and whoever it is on them, held away from his chest
         float heave = 3 * sin(age * 0.5F) * holds;
         p.turn("body", -9 * holds + 12 * holds * walk, 0, heave * 0.4F).turn("head", -8 * holds, 0, 0);
         p.turn("armL", -58 * holds + heave, 0, 7 * holds).turn("armR", -58 * holds - heave, 0, -7 * holds).turn("foreL", -30 * holds, 0, 0).turn("foreR", -30 * holds, 0, 0).turn("handL", -24 * holds, 0, 0).turn("handR", -24 * holds, 0, 0);
         p.turn("legL", -20 * a * walk * holds, 0, 0).turn("legR", 20 * a * walk * holds, 0, 0).turn("chair", 6 * sin(step * 1.6F) * walk * holds, 0, 5 * a * walk * holds);
      }
      if (runs > 0) {
         // head down, one shoulder first, and the empty chair leaping behind it
         p.turn("body", 30 * runs, -20 * runs, 0).turn("head", -14 * runs, 18 * runs, 0).move("hips", 0, 0.1F * Math.abs(a) * runs - 0.12F * runs, 0);
         p.turn("legL", -24 * a * runs, 0, 0).turn("legR", 24 * a * runs, 0, 0).turn("shinL", 26 * Math.max(0, a) * runs, 0, 0).turn("shinR", 26 * Math.max(0, -a) * runs, 0, 0);
         p.turn("armL", (-46 + 18 * a) * runs, 0, -20 * runs).turn("armR", (-46 - 18 * a) * runs, 0, 20 * runs).turn("foreL", -42 * runs, 0, 0).turn("foreR", -42 * runs, 0, 0);
         p.turn("chair", -12 * runs + 9 * sin(step * 1.6F) * runs, 0, 6 * a * runs).turn("skirt", 30 * runs, 0, 0).turn("rug", 24 * runs, 0, 0);
      }
      switch (act) {
         case Bearer.CARRY -> {
            // swung back over one shoulder, then thrown from both hands
            float back = hold(t, 31, 38, 39.5F, 41.5F), let = ramp(t, 39.5F, 42.5F) * (1 - ramp(t, 47, 56));
            p.turn("body", -20 * back + 34 * let, 24 * back - 14 * let, 0).turn("head", 10 * back - 12 * let, -14 * back, 0).move("hips", 0, -0.12F * back - 0.2F * let, -0.1F * back + 0.3F * let);
            p.turn("armL", -34 * back - 96 * let, 0, -10 * let).turn("armR", -34 * back - 96 * let, 0, 10 * let).turn("foreL", -26 * back - 6 * let, 0, 0).turn("foreR", -26 * back - 6 * let, 0, 0);
            p.turn("legL", -34 * let, 0, 0).turn("shinL", 34 * let, 0, 0).turn("legR", 24 * let, 0, 0).turn("chair", 14 * back - 20 * let, 0, 0);
         }
         case Bearer.CHARGE -> {
            // he sets one shoulder, and his foot scrapes three times
            float low = hold(t, 0, 12, 22, 25), scrape = Math.max(0, sin(t * 0.8F)) * hold(t, 2, 6, 20, 23);
            p.move("hips", 0, -0.3F * low, -0.18F * low).turn("body", 26 * low, -26 * low, 0).turn("head", -16 * low, 24 * low, 0);
            p.turn("legL", -36 * low, 0, 0).turn("shinL", 44 * low, 0, 0).turn("legR", 6 * low + 30 * scrape, 0, 0).turn("shinR", 26 * low + 20 * scrape, 0, 0).turn("apron", -20 * low, 0, 0);
            p.turn("armL", -30 * low, 0, -16 * low).turn("armR", 26 * low, 0, 18 * low).turn("foreL", -66 * low, 0, 0).turn("foreR", -40 * low, 0, 0).turn("chair", 10 * low, 0, 4 * sin(t * 1.6F) * low);
         }
         case FloorMob.SLEEP -> p.turn("head", 18, 0, 0).turn("body", 5, 0, 0).turn("armL", 34, 0, -8).turn("armR", 34, 0, 8).turn("foreL", 14, 0, 0).turn("foreR", 14, 0, 0);
         case FloorMob.WAKE -> {
            float lift = hold(t, 0, 10, 17, 28), let = 1 - ramp(t, 2, 14);
            p.turn("head", 18 * let - 14 * lift, 0, 0).turn("body", 5 * let - 12 * lift, 0, 0).turn("armL", 34 * let, 0, -8 - 14 * lift).turn("armR", 34 * let, 0, 8 + 14 * lift).turn("chair", 8 * lift, 0, 4 * sin(t * 0.9F) * lift);
         }
         case FloorMob.REEL -> {
            float r = hold(t, 0, 3, 9, 14);
            p.turn("hips", -8 * r, 0, 5 * r).turn("body", -16 * r, 12 * sin(t * 0.4F) * r, 0).turn("head", -22 * r, 0, 12 * r).turn("armL", -12 * r, 0, -44 * r).turn("armR", -12 * r, 0, 44 * r).turn("chair", -14 * r, 0, 10 * sin(t * 0.8F) * r);
         }
         case DROP -> {
            float still = hold(t, 0, 3, 9, 11), knees = hold(t, 10, 13, 33, 40), jolt = hold(t, 10, 12, 13, 20);
            p.move("hips", 0, -0.74F * knees, 0).turn("body", -6 * still + 22 * knees, 0, 0).turn("head", -12 * still + 14 * knees, 0, 0);
            p.turn("legL", -62 * knees, 0, 0).turn("shinL", 68 * knees, 0, 0).turn("legR", -4 * knees, 0, 0).turn("shinR", 86 * knees, 0, 0).turn("apron", -40 * knees, 0, 0);
            p.turn("armL", -52 * knees, 0, -16 * knees).turn("armR", -52 * knees, 0, 16 * knees).turn("foreL", -26 * knees, 0, 0).turn("foreR", -26 * knees, 0, 0).turn("chair", 16 * jolt, 0, 7 * sin(t * 0.9F) * jolt);
         }
         case Bearer.SET -> {
            float lift = hold(t, 0, 16, 23, 25), slam = ramp(t, 23, 26) * (1 - ramp(t, 32, 44)), shake = 2 * sin(t * 1.7F) * lift;
            p.turn("body", -20 * lift + 32 * slam, shake, 0).turn("head", -16 * lift + 10 * slam, 0, 0).move("hips", 0, 0.1F * lift - 0.42F * slam, 0);
            p.turn("armL", -152 * lift - 46 * slam, 0, -14 * lift + 6 * slam).turn("armR", -152 * lift - 46 * slam, 0, 14 * lift - 6 * slam).turn("foreL", -26 * lift, 0, 0).turn("foreR", -26 * lift, 0, 0);
            p.turn("legL", -34 * slam, -10 * slam, 0).turn("legR", -34 * slam, 10 * slam, 0).turn("shinL", 40 * slam, 0, 0).turn("shinR", 40 * slam, 0, 0).turn("chair", 12 * lift - 18 * slam, 0, shake).turn("apron", -20 * slam, 0, 0);
         }
         case Bearer.STRAP -> {
            float round = hold(t, 0, 7, 18, 21), go = ramp(t, 19, 23) * (1 - ramp(t, 28, 36)), spin = t * t * 1.6F;
            p.turn("body", -4 * round + 10 * go, -26 * round + 40 * go, 0).turn("head", 0, 22 * round - 26 * go, 0).turn("armL", 16 * round, 0, -18 * round);
            p.turn("armR", -158 * round - 72 * go, 38 * go, 20 * round).turn("foreR", -10 * round, 0, 0);
            // over his head it is a wheel; let go, it is a scythe
            p.turn("strap", 154 * round + 64 * go, spin * round + (-76 + 152 * ramp(t, 20, 25)) * go, 0);
            for (int i = 0; i < 6; i++) {
               p.turn("strap" + i, 2 * sin(t + i), 9 * round + (i > 0 ? -14 : 0) * hold(t, 19, 21, 23, 26), 0);
            }
            float out = ramp(t, 0, 5) * (1 - ramp(t, 31, 36));
            p.size("strap", 1, 1, Math.max(0.02F, out * (0.62F + 0.6F * go)));
         }
         case Bearer.TAKE -> {
            float open = hold(t, 0, 12, 20, 23), up = hold(t, 21, 25, 29, 36);
            p.move("hips", 0, -0.32F * open, 0.2F * up).turn("body", 26 * open - 26 * up, 0, 0).turn("head", -20 * open - 10 * up, 0, 0);
            p.turn("legL", -30 * open, 0, 0).turn("legR", -30 * open, 0, 0).turn("shinL", 36 * open, 0, 0).turn("shinR", 36 * open, 0, 0);
            p.turn("armL", -28 * open - 158 * up, 16 * open, -26 * open).turn("armR", -28 * open - 158 * up, -16 * open, 26 * open).turn("foreL", -8 * open - 16 * up, 0, 0).turn("foreR", -8 * open - 16 * up, 0, 0);
            p.turn("handL", -30 * open, 0, 0).turn("handR", -30 * open, 0, 0).turn("chair", -10 * open + 16 * up, 0, 0);
         }
         default -> {
         }
      }
   }

   private static void shade(DeepArt.Pose p, float age, int act, float t, float walk, float step, float dying, float up, boolean second) {
      // 5.7 as he is carved: 5.6 in the dark, 3.2 under a lamp
      float tall = 0.56F + 0.42F * up, a = sin(step * 0.7F), idle = sin(age * 0.045F);
      boolean lies = act == Shade.LAID || act == Shade.LEAVE || act == Shade.BEHIND;
      if (act != Shade.CLEAVE && act != Shade.SWEEP && act != Shade.LUNGE && act != Shade.TWIN && act != Shade.BACKSTAB || second || dying > 0) {
         p.hide("edge");
      }
      p.move("flat", 0, 0, -1.4F);
      if (dying > 0) {
         // he puts the blade down, folds, and is a shadow
         float down = ramp(dying, 0, 0.35F), fold = ramp(dying, 0.3F, 0.85F), left = ramp(dying, 0.7F, 0.95F);
         p.turn("armR", -40 * down * (1 - fold), 0, 10 * down).turn("foreR", -30 * down * (1 - fold), 0, 0).turn("head", 0, 0, 16 * down).size("all", tall * (1 + 0.1F * fold), Math.max(0.01F, tall * (1 - fold)), 1);
         p.size("flat", 0.2F + 0.45F * left, 1, 0.2F + 0.45F * left);
         if (dying < 0.7F) {
            p.hide("flat");
         }
         if (dying > 0.9F) {
            p.hide("all");
         }
         return;
      }
      for (int i = 0; i < 7; i++) {
         p.turn("rag" + i, 9 * sin(age * 0.06F + i) + 12 * walk, 0, 4 * sin(age * 0.05F + i * 1.7F));
      }
      p.turn("crown", 0, 0, 1.4F * sin(age * 0.031F)).turn("head", 0, 0, 3 * sin(age * 0.027F)).turn("body", 0, 0, 1.4F * idle);
      p.turn("legL", -24 * a * walk, 0, 0).turn("legR", 24 * a * walk, 0, 0).turn("shinL", 18 * Math.max(0, a) * walk, 0, 0).turn("shinR", 18 * Math.max(0, -a) * walk, 0, 0);
      p.turn("armL", 14 * a * walk, 0, -3 + 2 * idle).turn("armR", -8 * a * walk, 0, 5 + 2 * idle);
      if (!lies && !second && act != Shade.RISE && act != Shade.BACKSTAB && act != FloorMob.WAKE) {
         p.hide("flat");
      }
      float line = 0, high = 1, wide = 1;
      switch (act) {
         case FloorMob.SLEEP -> high = 0.01F;
         case FloorMob.WAKE -> {
            // out of the pool on the floor, crown last; then for half a second he is a line
            float rise = ramp(t, 1, 11);
            high = Math.max(0.01F, rise);
            line = 90 * hold(t, 10, 13, 18, 23);
            p.size("crown", 1, Math.max(0.02F, ramp(t, 9, 13)), 1).size("flat", 1 - 0.8F * rise, 1, 1 - 0.8F * rise);
            if (t > 11) {
               p.hide("flat");
            }
            p.turn("armR", 0, 0, 24 * hold(t, 20, 24, 26, 30)).turn("armL", 0, 0, -24 * hold(t, 20, 24, 26, 30));
         }
         case FloorMob.REEL -> {
            float r = hold(t, 0, 3, 9, 14);
            p.turn("body", -16 * r, 0, 18 * r).turn("head", 0, 0, 22 * r).turn("armR", 0, 0, 60 * r).turn("armL", 0, 0, -44 * r).move("all", 0.12F * sin(t * 2) * r, 0, -0.2F * r);
         }
         case Shade.CLEAVE -> {
            float raise = hold(t, 0, 18, 25, 27), cut = ramp(t, 25, 28) * (1 - ramp(t, 34, 46));
            p.turn("armR", -186 * raise - 58 * cut, 0, -14 * raise - 12 * cut).turn("foreR", -22 * raise, 0, 0).turn("blade", -12 * raise + 4 * cut, 0, 0);
            p.turn("body", -14 * raise + 30 * cut, 0, 6 * raise).turn("armL", 20 * raise + 30 * cut, 0, -34 * raise).turn("legL", -20 * cut, 0, 0).turn("legR", 26 * cut, 0, 0).turn("head", 10 * raise - 14 * cut, 0, 0);
            p.move("all", 0, 0, 0.35F * cut);
         }
         case Shade.SWEEP -> {
            // gone but for a line, and then he opens like a door
            float thin = hold(t, 2, 12, 20, 24), go = ramp(t, 21, 25) * (1 - ramp(t, 29, 38));
            line = 90 * thin;
            p.turn("armR", -84 * thin * 0.4F - 84 * go, 0, 66 * thin).turn("body", 6 * go, -40 * go, 0).turn("foreR", 0, 0, 8 * thin);
            if (go > 0) {
               p.turn("armR", 0, 70 - 140 * ramp(t, 21, 26), 0);
            }
            p.turn("armL", 0, 0, -30 * go);
         }
         case Shade.LUNGE -> {
            float draw = hold(t, 0, 16, 21, 23), go = ramp(t, 21, 24) * (1 - ramp(t, 30, 44));
            wide = 1 - 0.55F * draw;
            p.turn("body", -10 * draw + 42 * go, 0, 0).turn("armR", 46 * draw - 126 * go, 0, 0).turn("foreR", -60 * draw, 0, 0).turn("blade", -70 * draw - 6 * go, 0, 0);
            p.turn("legL", -30 * draw - 44 * go, 0, 0).turn("legR", 20 * draw + 46 * go, 0, 0).turn("shinR", 24 * go, 0, 0).turn("armL", 30 * go, 0, -40 * go).turn("head", 8 * draw - 30 * go, 0, 0).move("all", 0, -0.2F * draw - 0.3F * go, -0.3F * draw);
            for (int i = 0; i < 7; i++) {
               p.turn("rag" + i, 48 * go, 0, 0);
            }
         }
         case Shade.TWIN -> {
            // he tears in two: the other half stands up across from him, and both blades come round low
            float tear = hold(t, 0, 3, 9, 13), wait = hold(t, 5, 15, 24, 26), go = ramp(t, 25, 28.5F) * (1 - ramp(t, 34, 45));
            wide = 1 + (second ? 0 : 0.4F * tear * Math.abs(sin(t * 1.5F))) - 0.25F * wait;
            p.move("all", second ? 0 : 0.16F * sin(t * 2.3F) * tear, 0, -0.25F * wait + 0.4F * go);
            p.turn("body", 8 * wait + 14 * go, 34 * wait - 46 * go, 6 * wait).turn("head", 4 * go, -26 * wait + 30 * go, -10 * wait);
            p.turn("armR", 30 * wait - 74 * go, (62 - 132 * ramp(t, 25, 29)) * Math.max(go, 0.6F * wait), 44 * wait + 10 * go).turn("foreR", -18 * wait, 0, 0).turn("blade", -16 * wait - 8 * go, 0, 0);
            p.turn("armL", 0, 0, -58 * wait - 20 * go).turn("legL", -26 * go, 0, 0).turn("legR", 28 * go, 0, 0);
            for (int i = 0; i < 7; i++) {
               p.turn("rag" + i, 20 * go, 0, (i - 3) * 5 * tear);
            }
            if (second) {
               float rise = ramp(t, 2, 13), sink = ramp(t, 35, 45);
               high = Math.max(0.01F, rise * (1 - sink));
               p.size("flat", 1.2F * hold(t, 0, 3, 8, 13) + 1.2F * hold(t, 36, 41, 43, 46) + 0.01F, 1, 1.2F * hold(t, 0, 3, 8, 13) + 1.2F * hold(t, 36, 41, 43, 46) + 0.01F);
            }
         }
         case Shade.BEHIND -> {
            // down flat, and the shadow closes like water
            float fall = Math.clamp(t / 7, 0, 1), shut = Math.max(0.01F, 1.6F * (1 - ramp(t, 7, 13)));
            p.turn("all", 88 * fall * fall, 0, 0);
            if (fall >= 1) {
               p.hide("all").size("flat", shut, 1, shut);
            } else {
               p.hide("flat");
            }
         }
         case Shade.BACKSTAB -> {
            // nothing for a moment, a pool, and then he grows out of it, blade first
            float rise = ramp(t, 5, 15), back = hold(t, 5, 14, 21, 23.5F), cut = ramp(t, 21, 24) * (1 - ramp(t, 30, 42)), pool = Math.max(0.01F, 1.5F * hold(t, 3, 6, 9, 16));
            high = Math.max(0.01F, rise * (1 + 0.12F * hold(t, 12, 16, 20, 23)));
            wide = Math.max(0.05F, (0.4F + 0.6F * ramp(t, 12, 20)) * ramp(t, 3, 6));
            p.size("flat", pool, 1, pool);
            if (t > 16) {
               p.hide("flat");
            }
            // from over the left shoulder down across
            p.turn("armR", -168 * back - 40 * cut, 0, -52 * back + 34 * cut).turn("foreR", -30 * back, 0, -14 * back).turn("blade", -8 * back - 14 * cut, 0, 0);
            p.turn("body", -8 * back + 34 * cut, 26 * back - 30 * cut, -6 * back).turn("head", 12 * back - 18 * cut, 0, 10 * back).turn("armL", -40 * back + 60 * cut, 0, -18 * back - 20 * cut);
            p.turn("legL", -34 * cut, 0, 0).turn("legR", 30 * cut, 0, 0).move("all", 0, 0, 0.45F * cut);
            for (int i = 0; i < 7; i++) {
               p.turn("rag" + i, -14 * back + 34 * cut, 0, 0);
            }
         }
         case Shade.LAID, Shade.LEAVE -> {
            float fall = Math.clamp(t / 7, 0, 1);
            p.turn("all", 88 * fall * fall, 0, 0);
            if (fall >= 1) {
               p.hide("all");
               p.size("flat", 1.5F + 0.1F * sin(t * 0.9F), 1, 1.7F + 0.12F * sin(t * 0.7F)).turn("flat", 0, 5 * sin(t * 0.5F), 0);
            } else {
               p.hide("flat");
            }
         }
         case Shade.RISE -> {
            float up2 = ramp(t, 17, 22);
            high = Math.max(0.01F, up2);
            wide = 1 + 0.35F * hold(t, 18, 21, 23, 30);
            p.size("flat", 1.5F + 0.1F * sin(t * 1.4F) + 0.2F * ramp(t, 0, 16) - 1.4F * up2, 1, 1.7F - 1.4F * up2);
            p.turn("armR", 0, 0, 122 * hold(t, 17, 22, 25, 34)).turn("armL", 0, 0, -122 * hold(t, 17, 22, 25, 34));
            if (t > 22) {
               p.hide("flat");
            }
         }
         case Shade.OUT -> {
            float lift = hold(t, 0, 22, 42, 54), close = hold(t, 36, 40, 44, 52);
            p.turn("armL", -150 * lift, 0, -8 * lift).turn("foreL", -12 * lift + 30 * close, 0, 0).turn("body", -8 * lift, 0, -4 * lift).turn("head", -10 * lift, 0, -8 * lift);
         }
         default -> {
         }
      }
      p.turn("all", 0, line, 0).size("all", tall * wide, tall * high, 1);
   }
}
