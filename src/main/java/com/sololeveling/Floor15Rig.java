package com.sololeveling;

import java.util.HashMap;
import java.util.Map;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * How the drakes of floor 15 stand and move. The same sums turn their bones on the client and tell the server where the
 * Broodmother's head, neck, tail and feet are, so she can be struck where she looks to be. Lengths in blocks, she faces
 * +z, her left is +x; angles in degrees: a positive x turn bends a neck down and lifts a tail.
 */
public final class Floor15Rig {
   private Floor15Rig() {
   }

   /** Whatever takes a pose: the client's bones, or {@link Fk}. */
   public interface Out {
      void turn(String bone, float x, float y, float z);

      void move(String bone, float x, float y, float z);

      void size(String bone, float x, float y, float z);

      /** 0 as painted, 1 its lights out, 2 its lights gone, 3 not there. */
      void mode(String bone, int mode);
   }

   // ---------------------------------------------------------------- how each is made

   /** One kind's joints, on its left side; the right is its mirror. */
   public static final class Frame {
      double[] body, shoulder, elbow, wrist, hip, knee, hock, paw, head, tip, wing;
      double[][] neck, tail;
      double nose, arm, fore, finger, girth, headSize, drop;
      /** The folded wing: where arm, forearm and fingers point, from the way the wing is raised towards the back. */
      float foldArm = 60, foldFore = -60, foldFinger = 107, foldRoll = 80;
      final Map<String, String> parent = new HashMap<>();
      final Map<String, double[]> pivot = new HashMap<>();

      void joints() {
         this.joint("whole", "root", new double[3]);
         this.joint("body", "whole", this.body);
         String last = "body";
         for (int i = 0; i < this.neck.length; i++) {
            this.joint("n" + i, last, this.neck[i]);
            last = "n" + i;
         }
         this.joint("head", last, this.head);
         this.joint("jaw", "head", new double[] {0, this.head[1] - 0.28 * this.headSize, this.head[2] + 0.5 * this.headSize});
         last = "body";
         for (int i = 0; i < this.tail.length; i++) {
            this.joint("t" + i, last, this.tail[i]);
            last = "t" + i;
         }
         for (int side = -1; side <= 1; side += 2) {
            String s = side > 0 ? "l" : "r";
            this.joint("f" + s, "body", side(this.shoulder, side));
            this.joint("f" + s + "2", "f" + s, side(this.elbow, side));
            this.joint("f" + s + "3", "f" + s + "2", side(this.wrist, side));
            this.joint("h" + s, "body", side(this.hip, side));
            this.joint("h" + s + "2", "h" + s, side(this.knee, side));
            this.joint("h" + s + "3", "h" + s + "2", side(this.hock, side));
            if (this.wing != null) {
               double[] at = side(this.wing, side), el = along(at, side, 15, this.arm), wr = along(el, side, 0, this.fore);
               this.joint("w" + s, "body", at);
               this.joint("w" + s + "1", "w" + s, at);
               this.joint("w" + s + "s", "w" + s + "1", at);
               this.joint("w" + s + "2", "w" + s + "1", el);
               this.joint("w" + s + "t", "w" + s + "2", el);
               for (int i = 0; i < 4; i++) {
                  this.joint("w" + s + "3" + i, "w" + s + "2", wr);
               }
            }
         }
      }

      private void joint(String name, String parent, double[] at) {
         this.parent.put(name, parent);
         this.pivot.put(name, at);
      }
   }

   static double[] side(double[] p, int side) {
      return new double[] {p[0] * side, p[1], p[2]};
   }

   /** A point this far out along the open wing, turned this much from straight out towards the back. */
   static double[] along(double[] from, int side, double degrees, double length) {
      double a = Math.toRadians(degrees);
      return new double[] {from[0] + side * Math.cos(a) * length, from[1], from[2] - Math.sin(a) * length};
   }

   /** Where the open wing's four fingers point. */
   static final double[] FINGERS = {5, 28, 52, 78};

   private static double[] v(double x, double y, double z) {
      return new double[] {x, y, z};
   }

   public static final Frame MOTHER = new Frame(), TAPPED = new Frame(), BEATER = new Frame(), HUNG = new Frame(), EYAS = new Frame();

   static {
      Frame f = MOTHER;
      f.body = v(0, 6.2, 0);
      f.shoulder = v(2.7, 6.6, 4.6);
      f.elbow = v(3.7, 3.6, 3.4);
      f.wrist = v(3.5, 1.1, 5.0);
      f.hip = v(2.4, 6.2, -5.0);
      f.knee = v(3.5, 3.4, -3.4);
      f.hock = v(3.3, 1.6, -6.3);
      f.paw = v(3.3, 0.2, -4.6);
      f.neck = new double[][] {{0, 7.4, 6.0}, {0, 8.6, 8.2}, {0, 10.3, 9.9}, {0, 12.0, 11.1}};
      f.head = v(0, 13.1, 12.9);
      f.nose = 5.5;
      f.tail = new double[][] {{0, 6.6, -6.4}, {0, 5.6, -9.4}, {0, 4.3, -12.2}, {0, 3.1, -14.8}, {0, 2.2, -17.2}};
      f.tip = v(0, 1.7, -19.6);
      f.wing = v(1.9, 8.8, 3.4);
      f.arm = 5;
      f.fore = 8;
      f.finger = 13.4;
      f.girth = 5;
      f.headSize = 1.9;
      f.drop = 3.0;
      f = TAPPED;
      f.body = v(0, 2.3, 0);
      f.shoulder = v(0.5, 2.15, 1.0);
      f.elbow = v(0.7, 1.6, 0.75);
      f.wrist = v(0.62, 1.4, 1.2);
      f.hip = v(0.5, 2.2, -0.9);
      f.knee = v(0.85, 1.25, -0.35);
      f.hock = v(0.8, 0.6, -1.3);
      f.paw = v(0.8, 0.06, -0.75);
      f.neck = new double[][] {{0, 2.6, 1.1}, {0, 3.15, 1.65}, {0, 3.85, 1.9}, {0, 4.5, 1.8}};
      f.head = v(0, 4.95, 2.0);
      f.nose = 1.35;
      f.tail = new double[][] {{0, 2.35, -1.2}, {0, 1.95, -1.8}, {0, 1.5, -2.4}};
      f.tip = v(0, 1.15, -3.0);
      f.wing = v(0.45, 2.8, 0.7);
      f.arm = 1.4;
      f.fore = 1.6;
      f.finger = 3.2;
      f.girth = 1.3;
      f.headSize = 0.5;
      f.drop = 1.2;
      f.foldArm = 30;
      f.foldFore = -20;
      f.foldFinger = 128;
      f.foldRoll = -76;
      f = BEATER;
      f.body = v(0, 3.0, 0);
      f.shoulder = v(1.25, 3.2, 1.6);
      f.elbow = v(1.75, 1.8, 1.05);
      f.wrist = v(1.65, 0.55, 1.8);
      f.hip = v(1.1, 3.0, -1.6);
      f.knee = v(1.6, 1.7, -0.9);
      f.hock = v(1.5, 0.8, -2.2);
      f.paw = v(1.5, 0.1, -1.4);
      f.neck = new double[][] {{0, 3.6, 2.0}, {0, 4.3, 2.75}, {0, 5.1, 3.1}};
      f.head = v(0, 5.65, 3.5);
      f.nose = 1.9;
      f.tail = new double[][] {{0, 3.1, -2.2}, {0, 2.4, -3.0}, {0, 1.7, -3.6}};
      f.tip = v(0, 1.2, -4.3);
      f.wing = v(0.9, 4.3, 1.1);
      f.arm = 1.8;
      f.fore = 2.3;
      f.finger = 3.2;
      f.girth = 2.7;
      f.headSize = 0.8;
      f.drop = 1.4;
      f = HUNG;
      f.body = v(0, 2.6, 0);
      f.shoulder = v(0.85, 2.7, 1.2);
      f.elbow = v(1.1, 1.7, 0.9);
      f.wrist = v(1.05, 0.8, 1.4);
      f.hip = v(0.8, 2.6, -1.2);
      f.knee = v(1.1, 1.6, -0.7);
      f.hock = v(1.05, 0.8, -1.7);
      f.paw = v(1.05, 0.1, -1.1);
      f.neck = new double[][] {{0, 2.95, 1.5}, {0, 3.4, 2.15}, {0, 4.0, 2.5}};
      f.head = v(0, 4.4, 2.9);
      f.nose = 1.5;
      f.tail = new double[][] {{0, 2.7, -1.6}, {0, 2.2, -2.3}, {0, 1.5, -2.8}};
      f.tip = v(0, 0.9, -3.2);
      f.wing = v(0.6, 3.5, 0.8);
      f.arm = 1.3;
      f.fore = 1.9;
      f.finger = 2.8;
      f.girth = 1.7;
      f.headSize = 0.6;
      f.drop = 1.2;
      f = EYAS;
      f.body = v(0, 0.75, 0);
      f.shoulder = v(0.27, 0.76, 0.38);
      f.elbow = v(0.38, 0.44, 0.28);
      f.wrist = v(0.36, 0.17, 0.44);
      f.hip = v(0.25, 0.72, -0.36);
      f.knee = v(0.38, 0.42, -0.18);
      f.hock = v(0.35, 0.21, -0.48);
      f.paw = v(0.35, 0.03, -0.3);
      f.neck = new double[][] {{0, 0.9, 0.48}, {0, 1.05, 0.66}};
      f.head = v(0, 1.18, 0.8);
      f.nose = 0.62;
      f.tail = new double[][] {{0, 0.76, -0.55}, {0, 0.62, -0.8}};
      f.tip = v(0, 0.52, -1.08);
      f.girth = 0.62;
      f.headSize = 0.36;
      f.drop = 0.42;
      for (Frame each : new Frame[] {MOTHER, TAPPED, BEATER, HUNG, EYAS}) {
         each.joints();
      }
   }

   /** How the things of the floor are divided, for the client: see {@link Floor15Shapes}. */
   public static final int LINKS = Floor15Shapes.LINKS, LINE = Floor15Shapes.LINE, SLABS = Floor15Shapes.SLABS, STAY = Floor15Shapes.STAY;

   public static double[] slab(int i) {
      return Floor15Shapes.slab(i);
   }

   /** Where a chain holds her: a point beside a cuff. {@code leg} as in {@link #chainOf}. */
   public static Vector3f cuff(Fk her, int leg) {
      int side = leg % 2 == 0 ? 1 : -1;
      double[] a = side(leg < 2 ? MOTHER.elbow : MOTHER.hock, side), b = side(leg < 2 ? MOTHER.wrist : MOTHER.paw, side), p = Sculpt.mix(a, b, leg < 2 ? .7 : .3);
      return her.at(LEGS[leg] + (leg < 2 ? "2" : "3"), p[0] + side * .95, p[1], p[2]);
   }

   /** Where a grown one wears its line. */
   public static Vector3f collar(Fk one, boolean tapped) {
      double[][] n = tapped ? TAPPED.neck : BEATER.neck;
      double[] p = tapped ? Sculpt.mix(n[1], n[2], .2) : Sculpt.mix(n[0], n[1], .55);
      return one.at(tapped ? "n1" : "n0", p[0], p[1] - .1, p[2] + (tapped ? .4 : .7));
   }

   // ---------------------------------------------------------------- easing

   public static float ramp(float t, float from, float to) {
      float x = Math.clamp((t - from) / (to - from), 0.0F, 1.0F);
      return x * x * (3 - 2 * x);
   }

   public static float hold(float t, float a, float b, float c, float d) {
      return ramp(t, a, b) * (1 - ramp(t, c, d));
   }

   private static float sin(float t) {
      return (float)Math.sin(t);
   }

   // ---------------------------------------------------------------- a stance

   /** A drake's stance in few numbers; {@link #emit} makes bones' turns of them. */
   public static final class Stance {
      /** 0 on its feet, 1 on its belly. */
      public float crouch;
      public float wholeX, wholeZ, wholeUp, bodyX, bodyY, bodyZ, bodyUp;
      /** Each joint of the neck, on top of how it is made; the whole neck to its left. */
      public final float[] neck = new float[4];
      public float neckY;
      /** The head against the horizon, whatever the neck does. */
      public float headX, headY, headZ, jaw;
      public float tailX, tailY, tailCurl;
      /** Left, right: 0 folded, 1 spread; how far raised over the fold's own; the arm swung back. */
      public final float[] open = new float[2], raise = new float[2], reach = new float[2];
      /** fore left, fore right, hind left, hind right: upper, lower, paw, and out to the side. */
      public final float[][] leg = new float[4][4];
      public float walk, step;
      public float lids, throat, veins;

      Stance neck(float a, float b, float c, float d, float share) {
         this.neck[0] += a * share;
         this.neck[1] += b * share;
         this.neck[2] += c * share;
         this.neck[3] += d * share;
         return this;
      }

      void wings(float open, float raise) {
         for (int i = 0; i < 2; i++) {
            this.open[i] = open;
            this.raise[i] = raise;
         }
      }

      void leg(int which, float upper, float lower, float paw, float out) {
         this.leg[which][0] += upper;
         this.leg[which][1] += lower;
         this.leg[which][2] += paw;
         this.leg[which][3] += out;
      }
   }

   private static final String[] LEGS = {"fl", "fr", "hl", "hr"};

   public static void emit(Frame f, Stance s, Out p) {
      p.turn("whole", s.wholeX, 0, s.wholeZ);
      p.move("whole", 0, s.wholeUp, 0);
      p.turn("body", s.bodyX, s.bodyY, s.bodyZ);
      p.move("body", 0, s.bodyUp - (float)f.drop * s.crouch, 0);
      float bent = s.bodyX + s.wholeX;
      int n = f.neck.length;
      for (int i = 0; i < n; i++) {
         float x = s.neck[i];
         if (i == n - 1) {
            for (int k = n; k < 4; k++) {
               x += s.neck[k];
            }
         }
         bent += x;
         p.turn("n" + i, x, s.neckY / n, 0);
      }
      p.turn("head", s.headX - bent, s.headY, s.headZ);
      p.turn("jaw", s.jaw, 0, 0);
      int m = f.tail.length;
      for (int i = 0; i < m; i++) {
         p.turn("t" + i, s.tailX / m, s.tailY / m + s.tailCurl * i / m, 0);
      }
      float c = s.crouch;
      for (int i = 0; i < 4; i++) {
         float phase = s.step + (i == 0 || i == 3 ? 0 : (float)Math.PI) + (i > 1 ? 0.5F : 0), swing = sin(phase) * s.walk, lift = Math.max(0, (float)Math.cos(phase)) * s.walk;
         float[] l = s.leg[i];
         int side = i % 2 == 0 ? 1 : -1;
         if (i < 2) {
            p.turn(LEGS[i], 12 * c - 20 * swing + l[0], 0, side * l[3]);
            p.turn(LEGS[i] + "2", -60 * c + 34 * lift + l[1], 0, 0);
            p.turn(LEGS[i] + "3", 48 * c + 16 * swing + 22 * lift + l[2], 0, 0);
         } else {
            p.turn(LEGS[i], -31 * c - 20 * swing - 8 * lift + l[0], 0, side * l[3]);
            p.turn(LEGS[i] + "2", 46 * c + 26 * lift + l[1], 0, 0);
            p.turn(LEGS[i] + "3", -46 * c + 16 * swing - 14 * lift + l[2], 0, 0);
         }
      }
      if (f.wing != null) {
         for (int i = 0; i < 2; i++) {
            String w = i == 0 ? "wl" : "wr";
            int side = i == 0 ? 1 : -1;
            float o = s.open[i], k = 1 - o, arm = (f.foldArm - 15) * k + s.reach[i], fore = (f.foldFore - f.foldArm + 15) * k;
            p.turn(w, 0, 0, side * (f.foldRoll * k + s.raise[i]));
            p.turn(w + "1", 0, side * arm, 0);
            p.turn(w + "2", 0, side * fore, 0);
            for (int j = 0; j < 4; j++) {
               p.turn(w + "3" + j, 0, side * k * (f.foldFinger + 3 * j - f.foldFore - (float)FINGERS[j]), 0);
            }
            p.size(w + "s", 1, 1, 0.14F + 0.86F * o);
            p.size(w + "t", 1, 1, 0.12F + 0.88F * o);
         }
      }
      p.mode("lid", s.lids > 0.5F ? 0 : 3);
      p.mode("eyes", s.lids > 0.5F ? 3 : 0);
   }

   // ---------------------------------------------------------------- where a bone is

   /** Follows the bones without drawing them: for the server, and for what hangs from a drake. */
   public static final class Fk implements Out {
      private final Frame frame;
      private final Map<String, float[]> set = new HashMap<>();

      public Fk(Frame frame) {
         this.frame = frame;
      }

      private float[] of(String bone) {
         return this.set.computeIfAbsent(bone, b -> new float[] {0, 0, 0, 0, 0, 0, 1, 1, 1});
      }

      @Override
      public void turn(String bone, float x, float y, float z) {
         float[] v = this.of(bone);
         v[0] += x;
         v[1] += y;
         v[2] += z;
      }

      @Override
      public void move(String bone, float x, float y, float z) {
         float[] v = this.of(bone);
         v[3] += x;
         v[4] += y;
         v[5] += z;
      }

      @Override
      public void size(String bone, float x, float y, float z) {
         float[] v = this.of(bone);
         v[6] *= x;
         v[7] *= y;
         v[8] *= z;
      }

      @Override
      public void mode(String bone, int mode) {
      }

      /** Where a point that belongs to this bone is now, before the creature itself is turned. */
      public Vector3f at(String bone, double x, double y, double z) {
         Vector3f p = new Vector3f((float)x, (float)y, (float)z);
         for (String b = bone; b != null && !b.equals("root"); b = this.frame.parent.get(b)) {
            float[] v = this.set.get(b);
            double[] o = this.frame.pivot.get(b);
            if (v == null || o == null) {
               continue;
            }
            float r = (float)(Math.PI / 180);
            new Matrix4f().translate((float)o[0] + v[3], (float)o[1] + v[4], (float)o[2] + v[5]).rotateY(v[1] * r).rotateX(v[0] * r).rotateZ(v[2] * r).scale(v[6], v[7], v[8])
               .translate((float)-o[0], (float)-o[1], (float)-o[2]).transformPosition(p);
         }
         return p;
      }
   }

   // ---------------------------------------------------------------- the Broodmother

   /** The neck laid out low before her with her chest up, and with her belly on the ground; aimed; drawn back; raised. */
   private static final float[] LOW = {68, 16, 10, -23}, LAID = {51, 16, 10, -23}, AIM = {40, 16, 10, -23}, COIL = {-31, -34, 20, 66}, HIGH = {-21, 16, 10, -24};

   private static void neck(Stance s, float[] to, float share) {
      s.neck(to[0], to[1], to[2], to[3], share);
   }

   private static boolean has(int told, int bit) {
      return (told & 1 << bit) != 0;
   }

   /**
    * Her stance. {@code form} is one more than the chains broken; {@code turning} is how fast she turns, to her left;
    * {@code told} are her flags ({@link Floor15Mother}).
    */
   public static Stance mother(int act, float t, int form, float age, float walk, float step, float turning, int told) {
      Stance s = new Stance();
      boolean furious = has(told, Floor15Mother.FURY);
      float breath = sin(age * 0.055F);
      s.walk = Math.min(1, walk + Math.abs(turning) * 0.22F);
      s.step = step * 0.55F + age * 0.09F * Math.min(1, Math.abs(turning) * 0.3F);
      s.bodyUp = 0.1F * breath - 0.12F * walk * Math.abs(sin(s.step));
      s.bodyZ = 1.6F * walk * sin(s.step);
      s.neckY = 8 * sin(age * 0.021F) + 5 * turning;
      s.headX = 4 + 3 * sin(age * 0.034F);
      s.headY = 4 * sin(age * 0.017F);
      s.tailX = -4 + 3 * sin(age * 0.04F);
      s.tailY = 16 * sin(age * 0.031F) - 8 * turning + 10 * walk * sin(s.step);
      s.tailCurl = 14 * sin(age * 0.027F + 1);
      s.wings(0.015F + 0.015F * breath, 0);
      neck(s, LOW, 0.10F + 0.02F * breath);
      s.throat = furious ? 0.7F : form >= 5 ? 0.45F + 0.15F * breath : 0;
      s.veins = furious ? 0.8F : 0;
      if (has(told, Floor15Mother.LAST) && act == DeepBoss.REST) {
         // tired: her head hangs, and one wing is laid towards the glass
         neck(s, LOW, 0.42F);
         s.headX += 14;
         s.bodyUp -= 0.5F;
         s.open[1] = 0.5F;
         s.raise[1] = -28 + 3 * breath;
      }
      switch (act) {
         case DeepBoss.SLEEP -> {
            asleep(s, 1, breath);
            if (has(told, Floor15Mother.HEAD)) {
               neck(s, LAID, -0.45F);
            }
            s.lids = has(told, Floor15Mother.HEAD) || has(told, Floor15Mother.EYE) ? 0 : 1;
         }
         case DeepBoss.WAKE -> {
            float down = 1 - ramp(t, 16, 52);
            asleep(s, down, breath);
            neck(s, LAID, -0.3F * hold(t, 6, 18, 30, 50));
            s.wings(0.12F * hold(t, 24, 38, 44, 58), 0);
            s.bodyX = -9 * hold(t, 16, 30, 34, 50);
            s.lids = t < 5 ? 1 : 0;
         }
         case DeepBoss.REEL -> {
            float d = hold(t, 0, 5, 26, 40);
            s.bodyZ += 7 * d;
            s.bodyX += 5 * d;
            s.crouch = 0.35F * d;
            neck(s, LOW, 0.55F * d);
            s.neckY += 34 * d;
            s.headZ = 24 * d;
            s.jaw = 16 * d;
            s.wings(0.35F * d, -30 * d);
         }
         case Floor15Mother.RAKE -> {
            float a = hold(t, 0, 15, 17, 20), one = hold(t, 17, 20, 23, 29), b = hold(t, 22, 30, 31, 34), two = hold(t, 31, 34, 38, 46);
            s.crouch = 0.22F * (a + b) + 0.1F * (one + two);
            s.bodyZ += -7 * a + 5 * one + 7 * b - 5 * two;
            s.bodyY = 20 * a - 26 * one - 20 * b + 26 * two;
            s.leg(0, 30 * a - 74 * one, 46 * a - 6 * one, -30 * a + 20 * one, 26 * a - 16 * one);
            s.leg(1, 30 * b - 74 * two, 46 * b - 6 * two, -30 * b + 20 * two, 26 * b - 16 * two);
            neck(s, LOW, 0.3F);
            s.neckY = -14 * a + 14 * one + 14 * b - 14 * two;
            s.jaw = 12;
         }
         case Floor15Mother.BITE -> {
            boolean parried = has(told, Floor15Mother.PARRIED);
            float end = parried ? 72 : 52, back = hold(t, 0, 16, 20, 23), out = hold(t, 20, 23, end, end + 12);
            neck(s, COIL, back);
            neck(s, LOW, 0.9F * out);
            s.neckY *= 1 - Math.max(back, out);
            s.neckY += parried ? 16 * out : 0;
            s.headX = 10 * back + (parried ? 10 : 2) * out;
            s.headY = 0;
            s.headZ = parried ? 26 * out : 0;
            s.jaw = 34 * hold(t, 12, 20, 21, 24) + (t > 26 ? 5 * out * (1 + breath) : 0);
            s.bodyX = -5 * back + 7 * out;
            s.crouch = 0.12F * (back + out);
         }
         case Floor15Mother.TAIL -> {
            float up = hold(t, 0, 16, 19, 22), cut = hold(t, 19, 26, 30, 44);
            s.tailX = 34 * up - 14 * cut;
            s.tailY = -84 * up + 104 * cut + 6 * sin(t * 2.4F) * up;
            s.tailCurl = -30 * up + 40 * cut;
            s.bodyY = 7 * up - 14 * cut;
            s.neckY = 46 * up + 30 * cut;
            s.crouch = 0.12F * (up + cut);
         }
         case Floor15Mother.LASH -> {
            // drawn far round to one side, along the stone to the other, and back again
            float warn = hold(t, 0, 18, 22, 27), low = hold(t, 20, 25, 46, 58), over = hold(t, 0, 16, 50, 64);
            float side = -1 * ramp(t, 0, 18) + 2 * ramp(t, 22, 29) - 2 * ramp(t, 40, 47) + ramp(t, 50, 64);
            s.tailX = 30 * warn - 16 * low + 10 * hold(t, 30, 35, 38, 42);
            s.tailY = 92 * side + 5 * sin(t * 2.6F) * warn;
            s.tailCurl = 34 * side - 60 * (hold(t, 21, 24, 25, 30) - hold(t, 39, 42, 43, 48));
            s.bodyY = -12 * side;
            s.bodyZ = 4 * side;
            s.neckY = 52 * over;
            s.headY = 22 * over;
            s.crouch = 0.24F * Math.max(warn, low);
            s.jaw = 12 * low;
         }
         case Floor15Mother.WHIRL -> {
            // first the head finds them over her shoulder, then the rest of her comes after it
            float look = hold(t, 0, 12, 16, 30), go = hold(t, 13, 18, 32, 42), left = has(told, Floor15Mother.LEFT) ? 1 : -1;
            s.neckY = s.neckY * (1 - look) + left * 96 * look;
            s.headY = left * 36 * look;
            neck(s, HIGH, 0.45F * look);
            s.crouch = 0.16F * look + 0.1F * go;
            s.bodyUp += 0.35F * go;
            s.bodyZ = -left * 6 * go;
            s.tailY -= left * 40 * look;
            s.tailCurl = -left * 46 * go;
            s.wings(0.02F + 0.24F * go, 10 * go);
            s.jaw = 16 * go;
         }
         case Floor15Mother.CHAINS -> {
            float up = hold(t, 0, 18, 23, 26), down = hold(t, 23, 26, 32, 46);
            s.bodyX = -13 * up + 4 * down;
            s.bodyUp += 0.7F * up - 0.3F * down;
            for (int i = 0; i < 4; i++) {
               if (form > chainOf(i) + 1) {
                  s.leg(i, i < 2 ? -46 * up : -26 * up, 50 * up, -10 * up, 6 * up);
               }
            }
            neck(s, HIGH, 0.7F * up);
            neck(s, LOW, 0.35F * down);
            s.wings(0.16F * up, 0);
         }
         case Floor15Mother.GUTTER, Floor15Mother.FIRE -> {
            boolean fails = act == Floor15Mother.GUTTER;
            float fill = ramp(t, 0, 34), aim = fails ? hold(t, 22, 38, 41, 47) : hold(t, 20, 38, 80, 94), cough = fails ? hold(t, 41, 46, 78, 92) : 0;
            neck(s, HIGH, 0.6F * hold(t, 0, 16, 22, 36));
            neck(s, AIM, aim);
            neck(s, LOW, 0.8F * cough);
            s.neckY *= 1 - Math.max(aim, cough);
            s.headY = 0;
            s.headX = 9 * aim + 16 * cough;
            s.jaw = 38 * hold(t, 28, 38, fails ? 46 : 80, fails ? 60 : 90) + 12 * cough * Math.abs(sin(t * 0.7F));
            s.throat = fails ? fill * (1 - ramp(t, 40, 45)) * 0.75F : fill * (1 - ramp(t, 80, 90) * 0.6F);
            s.crouch = 0.2F * aim + 0.4F * cough;
            s.bodyX = 5 * cough * Math.abs(sin(t * 0.55F));
         }
         case Floor15Mother.STOOP -> {
            float crouched = hold(t, 0, 12, 14, 20), air = hold(t, 14, 22, 84, 90), dive = hold(t, 72, 84, 86, 89), lie = hold(t, 86, 89, 136, 150);
            flight(s, air, age, 0.36F);
            s.crouch = 0.75F * crouched + lie;
            s.wholeX = 26 * dive - 16 * hold(t, 14, 20, 24, 36);
            neck(s, LOW, 0.25F * air);
            neck(s, LAID, lie);
            s.neckY *= 1 - lie;
            s.wings(Math.max(0.1F * crouched, Math.max(air * (1 - 0.55F * dive), 0.8F * lie)), 0);
            for (int i = 0; i < 2; i++) {
               s.raise[i] = 26 * sin(age * 0.36F) * air * (1 - dive) + 44 * dive - 14 * lie;
            }
         }
         case Floor15Mother.GALE -> {
            float rear = hold(t, 0, 24, 66, 82), beat = hold(t, 26, 31, 68, 74);
            s.bodyX = -17 * rear;
            s.bodyUp += 1.1F * rear;
            s.leg(0, -28 * rear, 44 * rear, 0, 0);
            s.leg(1, -20 * rear, 52 * rear, 0, 0);
            neck(s, HIGH, 0.6F * rear);
            for (int i = 0; i < 2; i++) {
               s.open[i] = 0.72F * rear;
               s.raise[i] = 58 * rear * (1 - beat) + beat * (20 + 48 * sin(t * 0.85F));
               s.reach[i] = 20 * rear * (1 - beat) - 14 * beat * sin(t * 0.85F);
            }
            s.jaw = 14 * rear;
         }
         case Floor15Mother.HEAVE -> {
            float pull = 0;
            for (int i = 0; i < 3; i++) {
               pull += hold(t, 8 + i * 20, 14 + i * 20, 17 + i * 20, 24 + i * 20) * (0.7F + 0.15F * i);
            }
            float free = hold(t, 55, 58, 60, 70);
            s.crouch = 0.34F * pull;
            s.bodyX = 9 * pull - 6 * free;
            s.bodyUp += 0.2F * free;
            neck(s, LOW, 0.62F * pull);
            neck(s, HIGH, 0.6F * free);
            s.neckY = 5 * sin(t * 1.9F) * pull;
            s.headX = 12 * pull - 10 * free;
            s.jaw = 18 * pull;
            s.tailX = 18 * pull;
            for (int i = 0; i < 4; i++) {
               s.leg(i, (i < 2 ? 16 : 18) * pull, i < 2 ? 0 : -10 * pull, i < 2 ? -12 * pull : 0, 5 * pull);
            }
            s.wings(0.10F * pull, 6 * pull);
            s.lids = pull > 0.6F ? 1 : 0;
         }
         case Floor15Mother.GAZE -> {
            float d = hold(t, 0, 14, 68, 80);
            neck(s, AIM, 0.8F * d);
            s.neckY *= 1 - d;
            s.headY *= 1 - d;
            s.headX = 6 * d;
            s.headZ = 7 * d * sin(ramp(t, 24, 60) * 3.1F);
            s.crouch = 0.1F * d;
            s.tailY *= 1 - 0.8F * d;
            s.tailCurl *= 1 - 0.8F * d;
            s.lids = t > 44 && t < 48 ? 1 : 0;
         }
         case Floor15Mother.MOMENT -> moment(s, t, breath);
         case Floor15Mother.FALL -> fall(s, t, age);
         default -> {
         }
      }
      return s;
   }

   /** Which chain holds a foot (fore left, fore right, hind left, hind right): 0 north-east, 1 north-west, 2 south-west, 3 south-east. */
   public static int chainOf(int leg) {
      return leg == 0 ? 1 : leg == 1 ? 0 : leg;
   }

   private static void asleep(Stance s, float d, float breath) {
      s.crouch = d;
      s.bodyUp = 0.12F * breath;
      s.neckY *= 1 - d;
      s.headY *= 1 - d;
      s.headX = s.headX * (1 - d) - d;
      neck(s, LOW, -0.1F * d);
      neck(s, LAID, d);
      s.tailX = -14 * d;
      s.tailY = 60 * d;
      s.tailCurl = 46 * d;
   }

   private static void flight(Stance s, float d, float age, float beat) {
      s.wings(d, 26 * sin(age * beat) * d);
      s.leg(0, 50 * d, 40 * d, 20 * d, 0);
      s.leg(1, 50 * d, 40 * d, 20 * d, 0);
      s.leg(2, 60 * d, 20 * d, 30 * d, 0);
      s.leg(3, 60 * d, 20 * d, 30 * d, 0);
      s.tailX = 8 * sin(age * beat - 1.2F) * d;
      s.bodyUp += -0.8F * sin(age * beat) * d;
      s.walk *= 1 - d;
   }

   /** The last chain and the sky (docs/floors/15-bleeding-pens.md, section 8). */
   private static void moment(Stance s, float t, float breath) {
      float pull = hold(t, 2, 10, 28, 34), look = hold(t, 34, 42, 50, 54), bite = hold(t, 52, 56, 58, 62), breathe = hold(t, 64, 82, 84, 88), air = hold(t, 84, 90, 126, 138),
         fallen = hold(t, 134, 140, 172, 192), eggs = hold(t, 164, 174, 184, 190), roar = hold(t, 192, 200, 216, 226);
      s.neckY *= 1 - Math.max(pull, fallen);
      s.crouch = 0.3F * pull;
      s.bodyX = 10 * pull;
      neck(s, LOW, 0.6F * pull);
      s.jaw = 16 * pull;
      neck(s, HIGH, 1.1F * look);
      s.headX = 4 + 6 * pull - 48 * look;
      // round to the chain at her right hind foot
      s.neckY += -150 * bite;
      neck(s, LOW, 0.5F * bite);
      s.headY += -40 * bite;
      s.jaw += 30 * hold(t, 52, 55, 56, 58);
      s.throat = Math.max(ramp(t, 60, 72) * 0.8F, roar);
      s.veins = ramp(t, 64, 82) * (1 - ramp(t, 150, 220));
      neck(s, HIGH, 0.8F * breathe);
      s.crouch += 0.4F * hold(t, 74, 82, 84, 87) + 0.85F * fallen;
      s.bodyUp = 0.1F * breath;
      flight(s, air, t, 0.45F);
      float open = Math.max(hold(t, 66, 82, 128, 142), 0.55F * fallen);
      for (int i = 0; i < 2; i++) {
         s.open[i] = Math.max(open, 0.55F * roar);
         s.raise[i] = 34 * breathe + 40 * sin(t * 0.45F) * air + 24 * roar;
      }
      s.wholeX = -58 * hold(t, 86, 96, 112, 120) + 40 * hold(t, 118, 126, 132, 138);
      neck(s, LOW, 0.3F * hold(t, 110, 113, 116, 124));
      s.wholeZ = 24 * hold(t, 122, 138, 160, 182);
      neck(s, LAID, fallen * (1 - 0.55F * eggs));
      s.neckY += 40 * eggs;
      s.raise[0] += 14 * eggs - 20 * fallen;
      s.raise[1] -= 30 * fallen;
      neck(s, HIGH, 0.9F * roar);
      s.headX += -14 * roar;
      s.jaw += 44 * roar;
      s.headZ = 5 * sin(t * 1.8F) * roar;
   }

   /** Ticks her end is played for; from {@link #CRAWL} to {@link #THERE} she moves. */
   public static final int END = 200, CRAWL = 26, THERE = 126;

   private static void fall(Stance s, float t, float age) {
      float sink = ramp(t, 0, 24), crawl = hold(t, CRAWL - 4, CRAWL + 6, THERE - 6, THERE + 8), curl = ramp(t, THERE - 10, 168), still = ramp(t, 150, 196);
      float breath = sin(age * 0.05F) * (1 - still);
      s.walk = 0.75F * crawl;
      s.step = t * 0.13F;
      s.crouch = 0.62F * sink + 0.38F * curl;
      s.bodyUp = 0.12F * breath;
      s.bodyZ = 4 * crawl * sin(t * 0.13F);
      s.neckY = 6 * crawl * sin(t * 0.065F) + 92 * curl;
      s.headY = 16 * curl;
      neck(s, LOW, -0.1F * sink + 0.55F * sink * (1 - curl));
      // the chin on the sill of the glass
      neck(s, LAID, 0.72F * curl);
      s.headX = 14 * sink * (1 - curl) + 2 * curl;
      s.tailX = -8 * sink - 6 * curl;
      s.tailY = 10 * crawl * sin(t * 0.1F) + 62 * curl;
      s.tailCurl = 34 * curl;
      s.throat = 0;
      s.veins = 0;
      s.wings(0.1F * sink, -8 * sink);
      s.open[0] = 0.1F * sink + 0.55F * curl;
      s.raise[0] = -8 * sink - 24 * curl + 1.2F * breath;
      s.lids = t > 178 || t > 158 && t < 163 ? 1 : 0;
   }

   // ---------------------------------------------------------------- the garrison

   public static Stance tapped(int act, float t, float age, float walk, float step, int told) {
      Stance s = new Stance();
      float breath = sin(age * 0.08F);
      boolean fury = has(told, Floor15Mobs.FURY);
      s.walk = walk;
      s.step = step;
      s.bodyUp = 0.03F * breath + 0.05F * walk * Math.abs(sin(step));
      s.bodyX = 3 * walk;
      s.neckY = 14 * sin(age * 0.03F);
      s.neck(6 + 4 * walk * sin(step * 2), 4 * breath, -6, -2, 1);
      s.headX = 6 + 4 * sin(age * 0.05F);
      s.tailX = 6 + 4 * breath;
      s.tailY = 22 * sin(age * 0.05F);
      // it walks on the thumbs of its wings
      s.reach[0] = -20 * walk * sin(step);
      s.reach[1] = 20 * walk * sin(step);
      s.raise[0] = s.raise[1] = 2 * breath;
      s.leg(0, 24, -40, 10, 0);
      s.leg(1, 24, -40, 10, 0);
      s.veins = fury ? 1 : 0;
      s.throat = fury ? 0.8F : 0;
      switch (act) {
         case DeepBoss.SLEEP -> doze(s, 1, breath);
         case DeepBoss.WAKE -> {
            doze(s, 1 - ramp(t, 4, 18), breath);
            s.lids = t < 5 ? 1 : 0;
         }
         case DeepBoss.REEL -> reel(s, t);
         case Floor15Mobs.TEAR -> tear(s, t);
         case Floor15Mobs.DAZED -> dazed(s, t);
         case Floor15Mobs.SNAP -> {
            boolean parried = has(told, Floor15Mobs.PARRIED);
            float end = parried ? 46 : 22, back = hold(t, 0, 11, 13, 15), out = hold(t, 13, 15, end, end + 8);
            s.neck(-40, -46, 34, 58, back);
            s.neck(74, 26, 18, -10, 0.85F * out);
            s.neckY *= 1 - Math.max(back, out);
            s.headX = 8 * back + (parried ? 20 : 4) * out;
            s.headZ = parried ? 30 * out : 0;
            s.jaw = 36 * hold(t, 8, 13, 14, 16);
            s.bodyX = -5 * back + 9 * out;
         }
         case Floor15Mobs.HOOK -> {
            boolean left = has(told, Floor15Mobs.SIDE);
            int i = left ? 0 : 1, sign = left ? 1 : -1;
            float up = hold(t, 0, 15, 17, 20), cut = hold(t, 17, 21, 24, 34);
            s.bodyZ = sign * (16 * up - 6 * cut);
            s.bodyY = sign * (24 * up - 40 * cut);
            s.open[i] = 0.3F * up + 0.36F * cut;
            s.raise[i] = 96 * up + 74 * cut;
            s.reach[i] = 26 * up - 56 * cut;
            s.neck(-20, -10, 10, 20, up);
            s.jaw = 14 * up;
         }
         case Floor15Mobs.SKIM -> {
            float set = hold(t, 0, 16, 21, 24), go = hold(t, 21, 24, 36, 44);
            s.wings(Math.max(0.9F * set, go), 14 * set + 5 * go * sin(t));
            s.reach[0] = s.reach[1] = 0;
            s.crouch = 0.5F * set;
            s.bodyX = -8 * set + 4 * go;
            s.neck(56, 22, 14, -16, Math.max(set * 0.55F, 0.9F * go));
            s.neckY = 0;
            s.headX = 0;
            s.leg(2, 54 * go, 30 * go, 30 * go, 0);
            s.leg(3, 54 * go, 30 * go, 30 * go, 0);
            s.tailX = 14 * go;
            s.walk = 0;
         }
         case Floor15Mobs.LEAK -> {
            // the neck goes back and shivers; then it is thrown across, and what runs from the collar flies
            float back = hold(t, 0, 12, 22, 26), fling = hold(t, 21, 25, 34, 46), over = ramp(t, 23, 33);
            s.neck(-34, -30, 14, 34, back);
            s.neck(52, 20, 10, -8, 0.8F * fling);
            s.neckY = 9 * sin(t * 1.9F) * back + (-52 + 104 * over) * fling;
            s.headX = -12 * back + 6 * fling;
            s.headZ = 16 * sin(t * 1.4F) * back - 24 * fling;
            s.jaw = 12 * back + 28 * fling;
            s.bodyX = -7 * back + 6 * fling;
            s.open[0] = s.open[1] = 0.22F * back;
            s.raise[0] += 34 * back;
            s.raise[1] += 34 * back;
            s.throat = Math.max(s.throat, 0.9F * ramp(t, 4, 18) * (1 - ramp(t, 34, 46)));
         }
         case Floor15Mobs.SWING -> {
            // it leans on its line: the collar is drawn towards the post, the body hangs outwards from it
            float in = has(told, Floor15Mobs.SIDE) ? 1 : -1, set = hold(t, 0, 12, 16, 20), go = hold(t, 16, 21, 42, 53);
            s.neck(22, 6, 0, -4, 0.5F * set + go);
            s.neckY = in * (30 * set + 46 * go);
            s.headY = -in * 34 * go;
            s.headX = 0;
            s.bodyZ = -in * (7 * set + 24 * go);
            s.crouch = 0.35F * set;
            s.jaw = 18 * go;
            s.wings(0.3F * set + 0.82F * go, 26 * set + 10 * go + 5 * sin(t * 0.9F) * go);
            s.reach[0] = s.reach[1] = 0;
            s.leg(2, 40 * go, 20 * go, 24 * go, 0);
            s.leg(3, 40 * go, 20 * go, 24 * go, 0);
            s.tailY = -in * 34 * go;
            s.walk *= 1 - go;
         }
         case Floor15Mobs.PLOUGH -> {
            float d = hold(t, 0, 3, 32, 42);
            s.crouch = 0.95F * d;
            s.bodyZ = 22 * d;
            s.neck(66, 22, 14, -10, 0.85F * d);
            s.neckY = 30 * d;
            s.headZ = 30 * d;
            s.wings(0.6F * d, 30 * d);
            s.walk = 0;
         }
         case Floor15Mobs.FALL -> {
            // the wings one after the other, then the neck along the ground
            float a = ramp(t, 0, 9), b = ramp(t, 8, 17), c = ramp(t, 12, 26);
            s.walk = 0;
            s.crouch = 0.4F * a + 0.55F * b;
            s.open[0] = 0.4F * hold(t, 0, 3, 5, 12);
            s.open[1] = 0.4F * hold(t, 6, 10, 12, 19);
            s.raise[0] = 40 * a;
            s.raise[1] = 40 * b;
            s.neck(64, 24, 14, -14, 0.9F * c);
            s.neckY *= 1 - c;
            s.headX = 4;
            s.lids = t > 24 ? 1 : 0;
         }
         default -> {
         }
      }
      return s;
   }

   private static void doze(Stance s, float d, float breath) {
      s.crouch = 0.9F * d;
      s.neck(40, 30, 24, 20, 0.8F * d);
      s.neckY = s.neckY * (1 - d) + 60 * d;
      s.headX = 20 * d;
      s.tailY += 50 * d;
      s.raise[0] += 34 * d;
      s.raise[1] += 34 * d;
      s.bodyUp += 0.04F * breath;
      s.lids = d > 0.6F ? 1 : 0;
   }

   private static void reel(Stance s, float t) {
      float d = hold(t, 0, 5, 26, 38);
      s.bodyZ += 12 * d;
      s.bodyX += -6 * d;
      s.neck(40, 10, 10, 6, 0.7F * d);
      s.neckY += 40 * d;
      s.headZ += 26 * d;
      s.jaw += 14 * d;
      s.crouch += 0.3F * d;
      s.open[0] += 0.3F * d;
      s.open[1] += 0.2F * d;
   }

   private static void tear(Stance s, float t) {
      float d = hold(t, 0, 8, 14, 20), shake = d * sin(t * 2.2F);
      s.neck(-40, -20, 0, 10, d);
      s.neckY = 26 * shake;
      s.headX = -34 * d;
      s.jaw = 34 * d;
      s.bodyX += -8 * d;
      s.open[0] += 0.4F * d;
      s.open[1] += 0.4F * d;
      s.raise[0] += 40 * d;
      s.raise[1] += 40 * d;
      s.throat = ramp(t, 8, 18);
      s.veins = ramp(t, 10, 20);
   }

   private static void dazed(Stance s, float t) {
      float d = hold(t, 0, 10, 48, 60);
      s.neck(44, 14, 10, 2, 0.8F * d);
      s.neckY = 12 * sin(t * 0.12F) * d;
      s.headX = 16 * d;
      s.headZ = 8 * sin(t * 0.1F) * d;
      s.bodyZ += 3 * sin(t * 0.13F) * d;
      s.crouch += 0.16F * d;
      s.lids = t > 20 && t < 30 ? 1 : 0;
   }

   public static Stance beater(int act, float t, float age, float walk, float step, int told) {
      Stance s = new Stance();
      float breath = sin(age * 0.1F);
      boolean fury = has(told, Floor15Mobs.FURY);
      s.walk = walk;
      s.step = step;
      s.bodyUp = 0.05F * breath;
      s.bodyZ = 3 * walk * sin(step);
      s.neckY = 18 * sin(age * 0.045F);
      s.neck(8 + 3 * breath, 0, -4, 0, 1);
      s.headX = 8;
      s.jaw = 5 + 4 * breath;
      s.tailY = 18 * sin(age * 0.05F);
      // it cannot keep them still
      s.wings(0.12F + 0.05F * sin(age * 0.17F), -8 + 5 * sin(age * 0.13F));
      s.veins = fury ? 1 : 0;
      s.throat = fury ? 0.8F : 0;
      switch (act) {
         case DeepBoss.SLEEP -> {
            doze(s, 1, breath);
            s.wings(0.02F, 0);
         }
         case DeepBoss.WAKE -> {
            doze(s, 1 - ramp(t, 6, 24), breath);
            float d = hold(t, 14, 22, 26, 32);
            s.wings(0.02F + 0.5F * d, -20 * d);
            s.lids = t < 6 ? 1 : 0;
         }
         case DeepBoss.REEL -> reel(s, t);
         case Floor15Mobs.TEAR -> tear(s, t);
         case Floor15Mobs.DAZED -> dazed(s, t);
         case Floor15Mobs.DOWNBEAT -> {
            boolean left = has(told, Floor15Mobs.SIDE);
            int i = left ? 0 : 1, sign = left ? 1 : -1;
            float up = hold(t, 0, 14, 22, 25), cut = hold(t, 22, 25, 31, 42);
            s.open[i] = Math.min(1, Math.max(s.open[i], up + 0.95F * cut));
            s.raise[i] = 74 * up - 30 * cut + 2 * sin(t * 2) * up;
            s.bodyZ = sign * (12 * up - 14 * cut);
            s.neckY = sign * (40 * up + 30 * cut);
            s.jaw = 18 * up;
            s.crouch = 0.25F * cut;
         }
         case Floor15Mobs.DROP -> {
            float gather = hold(t, 0, 9, 11, 14), air = hold(t, 11, 15, 27, 30), back = hold(t, 28, 32, 66, 80);
            s.crouch = 0.7F * gather;
            flight(s, air, t, 0.7F);
            // jerked short, and over on its back
            s.wholeZ = 172 * hold(t, 22, 31, 64, 80);
            s.wholeUp = 4.1F * back;
            s.wings(Math.max(air, 0.9F * back), air * 40 * sin(t * 0.7F) - 12 * back + 5 * sin(t * 0.5F) * back);
            for (int i = 0; i < 4; i++) {
               s.leg(i, 30 * back + 14 * back * sin(t * 0.45F + i * 1.7F), 30 * back, 0, 0);
            }
            s.neck(30, 10, 0, 0, back);
            s.jaw = 20 * back;
         }
         case Floor15Mobs.SNATCH -> {
            float rear = hold(t, 0, 16, 20, 23), grab = hold(t, 20, 23, 28, 44);
            s.bodyX = -24 * rear + 12 * grab;
            s.bodyUp += 0.6F * rear;
            // both forefeet up and open, then down and shut
            s.leg(0, -62 * rear - 46 * grab, 34 * rear + 8 * grab, -34 * rear + 30 * grab, 20 * rear - 6 * grab);
            s.leg(1, -62 * rear - 46 * grab, 34 * rear + 8 * grab, -34 * rear + 30 * grab, 20 * rear - 6 * grab);
            s.wings(0.12F + 0.4F * rear + 0.2F * grab, 42 * rear - 12 * grab);
            s.neck(-16, -6, 6, 0, rear);
            s.neck(44, 12, 4, 0, 0.8F * grab);
            s.neckY *= 1 - Math.max(rear, grab);
            s.jaw = 20 * rear + 10 * grab;
         }
         case Floor15Mobs.CARRY -> {
            float air = ramp(t, 0, 6), opens = ramp(t, 37, 42);
            flight(s, air, t, 0.62F);
            for (int i = 0; i < 2; i++) {
               // over the flight's own: these two hang down before it and hold
               s.leg(i, -92 * air, -34 * air, -10 * air, (4 + 16 * opens) * air);
            }
            s.neck(40, 14, 4, 0, 0.8F * air);
            s.neckY = 6 * sin(t * 0.2F) * air;
            s.headX = 34 * air;
            s.jaw = 8 + 10 * opens;
         }
         case Floor15Mobs.SETTLE -> {
            float air = 1 - ramp(t, 20, 28), land = hold(t, 22, 27, 29, 38);
            flight(s, air, t, 0.62F);
            for (int i = 0; i < 2; i++) {
               s.leg(i, -60 * air, -20 * air, 0, 14 * (1 - ramp(t, 0, 12)));
            }
            s.neck(34, 10, 0, 0, 0.7F * Math.max(air, land));
            s.headX = 20 * air + 8;
            s.crouch = 0.5F * land;
            s.wings(Math.max(air, 0.5F * land), 30 * sin(t * 0.62F) * air - 12 * land);
         }
         case Floor15Mobs.OVER -> {
            float set = hold(t, 0, 12, 15, 19), air = hold(t, 15, 20, 38, 44), land = hold(t, 40, 43, 47, 56);
            flight(s, air, t, 0.8F);
            s.crouch = 0.65F * set + 0.6F * land;
            s.wings(Math.max(0.12F, Math.max(0.6F * set, Math.max(air, 0.8F * land))), 56 * set + 32 * sin(t * 0.8F) * air - 14 * land);
            s.bodyX = -6 * set;
            s.wholeX = -20 * hold(t, 16, 20, 24, 31) + 14 * hold(t, 30, 35, 38, 42);
            s.neck(34, 12, 0, 0, 0.6F * air + 0.7F * land);
            s.neckY *= 1 - Math.max(set, air);
            s.headX = 26 * air;
            s.jaw = 16 * set + 10 * air;
         }
         case Floor15Mobs.GALE -> {
            float rear = hold(t, 0, 22, 66, 74), beat = hold(t, 25, 29, 66, 72), pant = hold(t, 72, 80, 100, 110);
            s.bodyX = -20 * rear + 6 * pant;
            s.bodyUp += 0.5F * rear;
            s.leg(0, -30 * rear, 50 * rear, 0, 0);
            s.leg(1, -20 * rear, 56 * rear, 0, 0);
            for (int i = 0; i < 2; i++) {
               s.open[i] = Math.max(s.open[i], 0.9F * rear);
               s.raise[i] = 60 * rear * (1 - beat) + beat * (16 + 50 * sin(t * 0.9F)) - 30 * pant;
               s.reach[i] = 18 * rear * (1 - beat);
            }
            s.neck(50, 14, 6, 0, 0.8F * pant);
            s.jaw = 16 * rear + (18 + 10 * sin(t * 0.6F)) * pant;
            s.crouch = 0.3F * pant;
         }
         case Floor15Mobs.FALL -> {
            float down = ramp(t, 0, 14), in = ramp(t, 14, 32);
            s.walk = 0;
            s.crouch = down;
            s.wings(0.95F * down * (1 - 0.95F * in), -14 * down * (1 - in));
            s.neck(52, 16, 8, 0, 0.9F * down);
            s.neckY *= 1 - down;
            s.headX = 3;
            s.lids = t > 28 ? 1 : 0;
         }
         default -> {
         }
      }
      return s;
   }

   /** {@code lift}: how far a sleeping one has raised its head, at the end. */
   public static Stance eyas(int act, float t, float age, float walk, float step, float lift, int told) {
      Stance s = new Stance();
      float breath = sin(age * 0.11F);
      s.walk = walk * 1.5F;
      s.step = step * 1.5F;
      s.bodyZ = 7 * walk * sin(step * 1.5F);
      s.bodyUp = 0.015F * breath + 0.05F * walk * Math.abs(sin(step * 1.5F));
      s.headX = 4 + 6 * sin(age * 0.07F);
      s.headY = 18 * sin(age * 0.041F);
      s.headZ = 8 * sin(age * 0.03F);
      s.tailX = 14;
      s.tailY = 26 * sin(age * 0.13F);
      switch (act) {
         case DeepBoss.SLEEP -> curled(s, 1, breath, 0);
         case DeepBoss.WAKE -> curled(s, 1 - ramp(t, 3, 15), breath, 0);
         case DeepBoss.REEL -> {
            reel(s, t);
            s.neckY *= 0.5F;
         }
         case Floor15Mobs.NIP -> {
            float low = hold(t, 0, 9, 11, 13), out = hold(t, 11, 13, 16, 24);
            s.crouch = 0.4F * low;
            s.neck(34, 10, 0, 0, low);
            s.neck(26, -8, 0, 0, out);
            s.headX = 4 - 12 * out;
            s.headY = 0;
            s.jaw = 10 * low + 30 * hold(t, 9, 12, 13, 15);
            s.bodyX = -8 * low + 12 * out;
         }
         case Floor15Mobs.HOP -> {
            float set = hold(t, 0, 14, 17, 19), air = hold(t, 17, 20, 25, 28), roll = ramp(t, 27, 34) * (1 - ramp(t, 48, 56));
            s.crouch = 0.85F * set;
            s.bodyZ = 5 * sin(t * 2.6F) * set;
            s.neck(-16, -6, 0, 0, set);
            s.bodyX = -14 * air;
            for (int i = 0; i < 4; i++) {
               s.leg(i, (i < 2 ? -50 : 40) * air + 30 * roll * sin(t * 0.6F + i * 1.6F), 0, 0, 0);
            }
            s.wholeZ = 176 * roll;
            s.wholeUp = 1.12F * roll;
            s.jaw = 20 * (air + 0.6F * roll);
         }
         case Floor15Mobs.PULL -> {
            float low = hold(t, 2, 12, 18, 21), air = hold(t, 19, 22, 27, 32);
            s.crouch = 0.55F * low;
            s.bodyZ += 4 * sin(t * 2.3F) * low;
            s.neck(38, 12, 0, 0, low);
            s.neck(14, -10, 0, 0, air);
            s.headX = 2 - 10 * air;
            s.headY = 0;
            s.headZ = 0;
            s.bodyX = -14 * air;
            s.jaw = 16 * low + 36 * air;
            for (int i = 0; i < 4; i++) {
               s.leg(i, (i < 2 ? -56 : 42) * air, 0, 0, i < 2 ? 12 * air : 0);
            }
         }
         case Floor15Mobs.LATCH -> {
            // teeth shut, feet braced, all of it pulling backwards
            float d = ramp(t, 0, 4), tug = sin(t * 0.9F);
            s.walk = 0;
            s.crouch = (0.38F + 0.1F * tug) * d;
            s.bodyX = (-9 + 5 * tug) * d;
            s.bodyY = 9 * sin(t * 0.55F) * d;
            s.neck(12, -14, 0, 0, d);
            s.neckY = 14 * sin(t * 1.1F) * d;
            s.headX = -14 * d;
            s.headY = 0;
            s.headZ = 26 * sin(t * 1.1F + 0.6F) * d;
            s.jaw = 9 * d;
            for (int i = 0; i < 4; i++) {
               s.leg(i, -26 * d, 0, 0, 8 * d);
            }
            s.tailX = 26 * d;
            s.tailY = 40 * sin(t * 0.8F) * d;
         }
         case Floor15Mobs.ROLL -> {
            float roll = ramp(t, 0, 7) * (1 - ramp(t, 23, 31));
            s.walk = 0;
            for (int i = 0; i < 4; i++) {
               s.leg(i, 30 * roll * sin(t * 0.6F + i * 1.6F), 0, 0, 0);
            }
            s.wholeZ = -176 * roll;
            s.wholeUp = 1.12F * roll;
            s.neck(-14, 0, 0, 0, roll);
            s.jaw = 14 * roll;
         }
         case Floor15Mobs.PERCH -> {
            boolean wall = has(told, Floor15Mobs.SIDE);
            float set = hold(t, 0, 6, 8, 11), up = hold(t, 8, 11, 16, 20), sit = hold(t, 16, 21, 34, 38), down = hold(t, 35, 38, 44, 47), land = hold(t, 45, 48, 52, 62), air = Math.max(up, down);
            s.crouch = 0.8F * set + (wall ? 0.2F : 0.65F) * sit + 0.8F * land;
            s.bodyX = -16 * up + 10 * down;
            // against a wall it hangs upright by its hind claws, chest out
            s.wholeX = wall ? -46 * sit : 0;
            s.bodyZ = 6 * sin(t * 2.4F) * hold(t, 24, 28, 34, 37);
            s.neck(26, 14, 0, 0, sit + 0.5F * down);
            s.headX = 22 * sit;
            s.headY *= 1 - sit;
            s.jaw = (10 + 10 * sin(t * 1.3F)) * hold(t, 23, 25, 30, 34) + 28 * down;
            for (int i = 0; i < 4; i++) {
               s.leg(i, (i < 2 ? -50 : 40) * air + (wall ? i < 2 ? -30 : -34 : 0) * sit, (wall && i > 1 ? 30 : 0) * sit, 0, (wall ? 16 : 0) * sit);
            }
            s.tailX = 14 - (wall ? 40 : 0) * sit;
            s.walk = 0;
         }
         case Floor15Mobs.CALL -> {
            float d = hold(t, 0, 8, 22, 30);
            s.crouch = 0.35F * d;
            s.bodyX = -14 * d;
            s.neck(-26, -10, 0, 0, d);
            s.headX = -34 * d;
            s.headY = 5 * sin(t * 2.4F) * d;
            s.jaw = (30 + 8 * sin(t * 1.6F)) * d;
         }
         case Floor15Mobs.FALL -> {
            // twice round, and down
            float d = ramp(t, 14, 28);
            s.bodyY = 720 * ramp(t, 0, 20);
            s.walk = 1 - d;
            s.step = t * 0.7F;
            curled(s, d, breath, lift);
         }
         default -> {
         }
      }
      return s;
   }

   private static void curled(Stance s, float d, float breath, float lift) {
      s.crouch = d;
      s.walk *= 1 - d;
      s.bodyZ = s.bodyZ * (1 - d) - 10 * d;
      s.neck(20, 22, 0, 0, d * (1 - lift));
      s.neckY = 128 * d * (1 - lift);
      s.headY = s.headY * (1 - d) + 24 * d * (1 - lift);
      s.headX = s.headX * (1 - d) + 20 * d * (1 - lift);
      s.tailX = 14 * (1 - d) - 20 * d;
      s.tailY = s.tailY * (1 - d) + 110 * d;
      s.bodyUp = 0.03F * breath;
      s.lids = d > 0.6F && lift < 0.3F ? 1 : 0;
   }

   /** One that hangs in its sling: {@code away} is where its head is turned, {@code down} how far it has been let down. */
   public static Stance hung(int variant, float age, float away, float down) {
      Stance s = new Stance();
      float breath = sin(age * 0.045F + variant * 2), up = 1 - down;
      s.wholeUp = 0.42F * up;
      s.bodyZ = 1.4F * sin(age * 0.021F + variant) * up;
      s.bodyX = (variant == 1 ? 5 : variant == 2 ? -4 : 1) * up;
      s.bodyUp = 0.03F * breath;
      float hang = up * (variant == 0 ? 0.75F : variant == 1 ? 1.0F : 0.55F);
      s.neck(46, 20, 12, 0, hang);
      s.neckY = away * 80 + 6 * sin(age * 0.017F + variant);
      s.headY = away * 34;
      s.headX = 16 * hang + 4 - 5 * Math.abs(away);
      s.headZ = away * -12;
      for (int i = 0; i < 4; i++) {
         float loose = up * 2.2F * sin(age * 0.03F + i * 1.9F + variant);
         s.leg(i, (i < 2 ? 14 : 20) * up + loose, (i < 2 ? 18 : -14) * up, 26 * up, 0);
      }
      s.tailX = -34 * up + 4 * breath;
      s.tailY = 10 * sin(age * 0.019F + variant);
      s.lids = variant == 1 && up > 0.5F && Math.abs(away) < 0.2F || (age + variant * 37) % 130 < 5 ? 1 : 0;
      return s;
   }
}
