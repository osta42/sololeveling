package com.sololeveling.client;

import static com.sololeveling.client.DeepArt.hold;
import static com.sololeveling.client.DeepArt.ramp;

import org.joml.Matrix3f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * How the gardeners of the Held Blossom move. Orrin's hands are laid on his shears: where the shears are is said for each
 * moment, and the arms are worked out from it, so his grip never slips.
 */
final class GateA2Moves {
   /** What the parts of the mod agree on: the numbers of the creatures' acts. */
   static final int REST = 0, SLEEP = 1, WAKE = 2, REEL = 3, TURN = 99;
   private static final float RAD = (float)(Math.PI / 180.0);

   private GateA2Moves() {
   }

   private static float sin(float t) {
      return (float)Math.sin(t);
   }

   private static float mix(float a, float b, float t) {
      return a + (b - a) * t;
   }

   // ---------------------------------------------------------------- Orrin

   /** One moment of him. Places in sixteenths before scaling, angles in degrees. */
   static final class Stand {
      /** Where the brass is, seen from the middle of his feet; how the shears are turned; how far each blade is opened. */
      float x = -3, y = 34, z = 19, turnX = -10, turnY = 0, turnZ = 38, open = 10;
      /** 0 the shears are whole, 1 he has a blade in each hand. */
      float apart;
      /** Where each lone blade's middle is, and its turn. */
      float[] one = {-20, 34, 12, -20, 0, -24}, two = {20, 34, 12, -20, 0, 24};
      float down, lean, twist, tilt, head, headTurn, headTilt, jaw, coat, sway;
      /** 1 while his hands are on nothing: then where they go. */
      float freeA, freeB;
      float[] handA = {-15, 34, 10}, handB = {15, 34, 10};
      boolean noShears, bare;

      Stand to(Stand o, float t) {
         Stand s = new Stand();
         s.x = mix(this.x, o.x, t);
         s.y = mix(this.y, o.y, t);
         s.z = mix(this.z, o.z, t);
         s.turnX = mix(this.turnX, o.turnX, t);
         s.turnY = mix(this.turnY, o.turnY, t);
         s.turnZ = mix(this.turnZ, o.turnZ, t);
         s.open = mix(this.open, o.open, t);
         s.apart = mix(this.apart, o.apart, t);
         s.down = mix(this.down, o.down, t);
         s.lean = mix(this.lean, o.lean, t);
         s.twist = mix(this.twist, o.twist, t);
         s.tilt = mix(this.tilt, o.tilt, t);
         s.head = mix(this.head, o.head, t);
         s.headTurn = mix(this.headTurn, o.headTurn, t);
         s.headTilt = mix(this.headTilt, o.headTilt, t);
         s.jaw = mix(this.jaw, o.jaw, t);
         s.coat = mix(this.coat, o.coat, t);
         s.sway = mix(this.sway, o.sway, t);
         s.freeA = mix(this.freeA, o.freeA, t);
         s.freeB = mix(this.freeB, o.freeB, t);
         for (int i = 0; i < 6; i++) {
            s.one[i] = mix(this.one[i], o.one[i], t);
            s.two[i] = mix(this.two[i], o.two[i], t);
         }
         for (int i = 0; i < 3; i++) {
            s.handA[i] = mix(this.handA[i], o.handA[i], t);
            s.handB[i] = mix(this.handB[i], o.handB[i], t);
         }
         s.noShears = t < 0.5F ? this.noShears : o.noShears;
         s.bare = this.bare || o.bare;
         return s;
      }

      Stand shears(float x, float y, float z, float turnX, float turnY, float turnZ, float open) {
         this.x = x;
         this.y = y;
         this.z = z;
         this.turnX = turnX;
         this.turnY = turnY;
         this.turnZ = turnZ;
         this.open = open;
         this.apart = 0;
         return this;
      }

      Stand body(float down, float lean, float twist, float tilt) {
         this.down = down;
         this.lean = lean;
         this.twist = twist;
         this.tilt = tilt;
         return this;
      }

      Stand look(float head, float turn, float tilt) {
         this.head = head;
         this.headTurn = turn;
         this.headTilt = tilt;
         return this;
      }

      Stand blades(float[] one, float[] two) {
         this.one = one;
         this.two = two;
         this.apart = 1;
         return this;
      }

      Stand hands(float ax, float ay, float az, float bx, float by, float bz) {
         this.freeA = this.freeB = 1;
         this.handA = new float[] {ax, ay, az};
         this.handB = new float[] {bx, by, bz};
         return this;
      }
   }

   /** Leaning on them, points on the ground; or, from the second phase, a blade in each hand. */
   static Stand rest(int phase) {
      Stand s = new Stand();
      return phase < 2 ? s : s.blades(new float[] {-19, 31, 13, -24, 0, -20}, new float[] {19, 31, 13, -24, 0, 20}).body(0, 5, 0, 0);
   }

   /** From one stand to the next at these ticks: {@code at[i]} is when {@code all[i]} is reached. */
   private static Stand along(float t, float[] at, Stand... all) {
      if (t <= at[0]) {
         return all[0];
      }
      for (int i = 1; i < all.length; i++) {
         if (t < at[i]) {
            return all[i - 1].to(all[i], ramp(t, at[i - 1], at[i]));
         }
      }
      return all[all.length - 1];
   }

   private static float[] at(float... ticks) {
      return ticks;
   }

   /** His own acts, as {@code GateA2Orrin} counts them. */
   static final int SNIP = 10, LONGCUT = 11, DIBBER = 12, THROW = 13, GRAFT = 14, SKY = 15, WINDFALL = 16, PRUNE = 17, CATCH = 18, HELD = 19, BENT = 20, FETCH = 21, MISSED = 22, FALLEN = 23, WALK = 24, WHISTLE = 25, TEND = 26, CHOP = SKY + 100;

   static Stand stand(int act, float t, int phase, boolean red) {
      Stand r = rest(phase), whole = rest(1);
      switch (act) {
         case SLEEP -> {
            return whole;
         }
         case WAKE -> {
            // he straightens, looks at the hunters as at a weed, and lifts the shears out of the lawn
            return along(t, at(0, 14, 30, 38, 50), whole, new Stand().body(0, -4, 0, 0).look(16, 0, 0), new Stand().shears(-2, 44, 20, -34, 0, 20, 8).body(0, -3, 10, 0).look(8, -12, 8),
               new Stand().shears(-1, 45, 21, -70, 0, 6, 26).body(0, 4, 0, 0).look(-6, 0, 0), r);
         }
         case REEL -> {
            Stand s = new Stand().shears(2, 30, 20, -20, 10, 46, 20).body(5, -14, 12, 8).look(-22, 14, 16);
            return along(t, at(0, 5, 26, 40), r, s, s, r);
         }
         case SNIP -> {
            Stand back = new Stand().shears(0, 47, 18, -84, 0, 0, 30).body(0, -5, -6, 0).look(6, 0, 0), out = new Stand().shears(0, 45, 29, -88, 0, 0, 1).body(1, 13, 0, 0).look(-10, 0, 0);
            return along(t, at(0, 9, 13, 15.5F, 20, 28), r, back, back, out, out, r);
         }
         case LONGCUT -> {
            Stand wind = new Stand().shears(-14, 40, 14, -88, 92, 0, 36).body(3, 6, 70, 0).look(0, -52, 0), through = new Stand().shears(10, 38, 20, -88, -70, 0, 30).body(4, 12, -62, 0).look(-4, 34, 0);
            wind.coat = 1;
            through.coat = -0.7F;
            return along(t, at(0, 15, 23, 29, 36, 48), r, wind, wind, through, through, r);
         }
         case BENT -> {
            // parried: bent over the shears
            Stand s = new Stand().shears(6, 20, 26, -40, -20, 40, 24).body(8, 32, -18, -6).look(12, 0, -10);
            return along(t, at(0, 5, 36, 45), new Stand().shears(10, 38, 20, -88, -40, 0, 30).body(4, 12, -30, 0), s, s, r);
         }
         case DIBBER -> {
            Stand up = new Stand().shears(0, 82, 12, 150, 0, 0, 2).body(-1, -12, 0, 0).look(20, 0, 0), in = new Stand().shears(0, 30, 27, -14, 0, 0, 2).body(9, 26, 0, 0).look(-12, 0, 0);
            up.shears(0, 84, 10, -20, 0, 0, 2);
            Stand pull = new Stand().shears(0, 33, 25, -12, 0, 4, 3).body(3, 8, 0, 4).look(4, 0, 6);
            return along(t, at(0, 14, 20, 23, 38, 43, 48, 53, 60, 66, 73, 82), r, up, up, in, in, pull, in, in, pull, in, new Stand().shears(0, 42, 24, -40, 0, 8, 6).body(0, -6, 0, 0), r);
         }
         case THROW -> {
            Stand back = new Stand().shears(-10, 52, 4, -88, 60, 0, 34).body(2, -10, 48, 0).look(0, -40, 0), go = new Stand().shears(4, 42, 26, -88, 0, 0, 34).body(3, 18, -30, 0).look(-6, 24, 0);
            Stand wait = new Stand().hands(-20, 38, 8, 12, 50, 26).body(1, 6, -12, 0).look(0, 6, 0);
            wait.noShears = true;
            Stand got = new Stand().shears(0, 48, 22, -80, 0, 0, 26).body(0, -8, 6, 0);
            return t < 24 ? along(t, at(0, 16, 21, 24), r, back, back, go) : t < 58 ? along(t, at(24, 30, 56), go.hands(-4, 44, 26, 8, 44, 26), wait, wait) : along(t, at(58, 62, 72), got, got, r);
         }
         case FETCH -> {
            // they lie on the lawn, he goes to get them
            Stand walk = new Stand().hands(-17, 28, 4, 17, 28, 4).body(0, 8, 0, 0).look(-12, 0, 0), stoop = new Stand().hands(-4, 8, 22, 6, 8, 22).body(12, 38, 0, 0).look(-6, 0, 0);
            walk.noShears = stoop.noShears = true;
            return t < 60 ? along(t, at(0, 6, 46, 58), walk, walk, walk, stoop) : along(t, at(60, 70), new Stand().shears(0, 20, 26, -30, 0, 30, 6).body(10, 30, 0, 0), r);
         }
         case GRAFT -> {
            Stand open = new Stand().shears(16, 34, 10, -14, 0, 14, 5).body(3, -6, -26, 0).look(0, 18, 0), take = new Stand().shears(16, 34, 10, -14, 0, 14, 5).body(4, 20, 24, 0).look(-8, -10, 0);
            open.freeA = take.freeA = 1;
            open.handA = new float[] {-22, 62, -4};
            take.handA = new float[] {-4, 34, 36};
            return along(t, at(0, 13, 19, 22, 28, 40), r, open, open, take, take, r);
         }
         case HELD -> {
            // he binds them, turn upon turn, as one binds a shoot
            Stand s = new Stand().shears(16, 30, 8, -10, 0, 14, 5).body(5, 14, 6, 0).look(-14, -8, 8 * sin(t * 0.25F));
            s.freeA = 1;
            s.handA = new float[] {-3 + 7 * sin(t * 0.5F), 38 + 5 * sin(t * 0.21F), 27 + 3 * (float)Math.cos(t * 0.5F)};
            return along(t, at(0, 5), new Stand().shears(16, 34, 10, -14, 0, 14, 5).body(4, 20, 24, 0), s);
         }
         case MISSED -> {
            Stand s = new Stand().shears(10, 24, 18, -8, 0, 20, 5).body(17, 22, 8, 0).look(-14, 0, 12);
            s.freeA = 1;
            s.handA = new float[] {-10, 6, 26};
            return along(t, at(0, 6, 31, 40), new Stand().shears(16, 34, 10, -14, 0, 14, 5).body(4, 20, 24, 0), s, s, r);
         }
         case SKY -> {
            Stand carry = new Stand().shears(-8, 46, 13, -96, 78, 0, 5).body(0, 3, 0, 0).look(-6, 0, 0);
            carry.sway = 1;
            return carry;
         }
         case CHOP -> {
            // the chop that ends it: 26 ticks seen, then down
            Stand up = new Stand().shears(0, 86, 6, 10, 0, 0, 30).body(-2, -16, 0, 0).look(18, 0, 0), in = new Stand().shears(0, 25, 28, -22, 0, 0, 3).body(15, 34, 0, 0).look(-10, 0, 0);
            return along(t, at(0, 14, 24, 27, 62, 72), rest(1), up, up, in, in, r);
         }
         case WINDFALL -> {
            Stand lift = new Stand().shears(14, 32, 12, -8, 0, 20, 5).body(-1, -20, 0, 0).look(30, 0, 14 * sin(t * 1.1F));
            lift.freeA = 1;
            lift.handA = new float[] {-15, 84, 6};
            Stand shake = new Stand().shears(14, 32, 12, -8, 0, 20, 5).body(4, 12, 0, 0).look(-16, 0, 0);
            shake.freeA = 1;
            shake.handA = new float[] {-18, 48, 24};
            return along(t, at(0, 9, 22, 27, 36, 48), r, lift, lift, shake, shake, r);
         }
         case PRUNE -> {
            // on his knees, the blades run out over the whole lawn: they are drawn twice as long while they close
            Stand kneel = new Stand().shears(0, 13, 24, -88, 0, 0, 32).body(20, 20, 0, 0).look(-4, 0, 0), shut = new Stand().shears(0, 11, 29, -89, 0, 0, 0.5F).body(22, 34, 0, 0).look(-10, 0, 0);
            Stand tug = new Stand().shears(0, 13, 27, -84, 0, 0, 2).body(16, 12, 0, 5).look(2, 0, 8);
            return red ? along(t, at(0, 14, 44, 54, 60, 76, 84, 92, 106, 116, 130, 142, 158, 166), r, kneel, kneel, shut, shut, kneel, kneel, shut, shut, tug, shut, tug, shut, r)
               : along(t, at(0, 14, 44, 54, 66, 78, 88, 100, 112, 126, 136), r, kneel, kneel, shut, shut, tug, shut, tug, shut, tug, r);
         }
         case CATCH -> {
            // both hands under it, skull at chest height; the shears let go of, for once
            Stand s = new Stand().hands(-7, 23, 30, 7, 23, 30).body(21, 17, 0, 0).look(-10, 0, 7 * sin(t * 0.08F));
            s.noShears = false;
            s.shears(24, 1, 12, -90, -24, 0, 6);
            return along(t, at(0, 7, 50, 60), r, s, s, r);
         }
         case WHISTLE -> {
            Stand s = new Stand().shears(12, 34, 14, -10, 0, 24, 6).body(0, -8, 0, 0).look(20, 0, 0);
            s.freeA = 1;
            s.handA = new float[] {-3, 66, 20};
            s.jaw = 8;
            return along(t, at(0, 7, 22, 32), r, s, s, r);
         }
         case WALK -> {
            return new Stand().shears(-6, 38, 14, -100, 70, 0, 4).body(0, 5, 0, 0).look(-14, 0, 0);
         }
         case TEND -> {
            // his back half turned: he takes one twig off the great tree, every eighty ticks
            float k = t % 80;
            Stand up = new Stand().shears(2, 72, 17, -152, 0, 0, 14).body(-1, -5, 0, 0).look(20, 0, 5), shut = new Stand().shears(2, 73, 18, -152, 0, 0, 0.5F).body(-1, -4, 0, 0).look(18, 0, 5);
            return along(k, at(0, 5, 12, 14, 24, 40), up, up, up, shut, shut, up);
         }
         case TURN -> {
            // straight, up at the crown, down at the ground as at a sick branch; then one cut on empty air
            Stand up = new Stand().body(-1, -8, 0, 0).look(34, 0, 0), look = new Stand().shears(-3, 38, 20, -30, 0, 26, 8).body(0, 12, 0, 6).look(-26, 0, 14), wide = new Stand().shears(0, 50, 22, -90, 0, 0, 42).body(0, -8, 0, 0).look(-4, 0, 0),
               shut = new Stand().shears(0, 46, 29, -90, 0, 0, 0.5F).body(2, 14, 0, 0).look(-8, 0, 0), sweep = new Stand().shears(-6, 40, 16, -30, 0, 30, 5).body(0, 4, 16, 0).look(-20, -16, 0);
            return along(t, at(0, 10, 16, 28, 44, 58, 60.5F, 68, 80, 90), r, up, up, look, wide, wide, shut, shut, sweep, r);
         }
         case FALLEN -> {
            Stand knees = new Stand().hands(-8, 26, 20, 11, 9, 23).body(23, 16, 0, 0).look(-14, 0, 6), palm = new Stand().hands(-9, 22, 24, 10, 8, 22).body(24, 22, 0, 0).look(-30, -10, 10), turned = new Stand().hands(-9, 12, 25, 10, 6, 22).body(26, 28, 0, 4).look(-34, -12, 14);
            for (Stand s : new Stand[] {knees, palm, turned}) {
               s.shears(20, 1.4F, 20, -90, -30, 0, 7);
               s.freeA = s.freeB = 1;
            }
            return along(t, at(0, 16, 24, 40, 52, 58), r, knees, knees, palm, palm, turned);
         }
         default -> {
            return r;
         }
      }
   }

   /** Lays the whole of him out: his body, then his hands on what they hold. {@code gone} is from 0 to 1 how far he has sunk into the turf. */
   static void orrin(DeepArt.Pose p, float age, int act, float t, int phase, boolean red, float walk, float step, float gone) {
      Stand s = stand(act, t, phase, red);
      float breath = sin(age * 0.055F), stride = walk * sin(step * 6.2832F * 0.5F);
      boolean quiet = act == REST || act == SLEEP;
      if (act == REST && phase >= 2) {
         // walking, the blades swing with him
         s = s.to(s, 0);
         s.one[2] += 5 * stride;
         s.two[2] -= 5 * stride;
         s.one[3] -= 10 * stride;
         s.two[3] += 10 * stride;
      } else if (act == REST && walk > 0.05F) {
         // the shears over his arm while he goes
         s = s.to(new Stand().shears(-3, 41, 17, -36, 0, 58, 5).body(0, 5, 0, 0), Math.min(1, walk * 2.5F));
         s.y += 1.4F * Math.abs(stride);
      }
      float down = s.down + 0.5F * breath + 1.3F * walk * Math.abs(sin(step * 6.2832F * 0.5F)), lean = s.lean + 1.2F * breath + 4 * walk;
      p.move("hip", 0, -down / 16.0F, 0);
      for (int i = 0; i < 4; i++) {
         float q = (i + 0.5F) * 1.5708F, swing = 6 * walk * sin(step * 6.2832F * 0.5F + q);
         p.size("coat" + i, 1 + 0.012F * down, Math.max(0.2F, (42 - down) / 42.0F), 1 + 0.012F * down);
         p.turn("coat" + i, swing + 2 * s.sway * sin(age * 0.1F + q), s.coat * 34 + s.twist * 0.25F + 2 * sin(age * 0.04F + q), 0);
      }
      p.turn("chest", lean, s.twist, s.tilt + 2.4F * stride);
      p.turn("neck", -lean * 0.3F + s.head * -0.35F, s.headTurn * 0.35F - s.twist * 0.4F, 0);
      p.turn("skull", s.head * -0.75F - lean * 0.4F + (quiet ? 2.5F * sin(age * 0.031F) : 0), s.headTurn * 0.7F - s.twist * 0.35F + (quiet ? 7 * sin(age * 0.017F) : 0), s.headTilt + (quiet ? 3 * sin(age * 0.023F) : 0));
      p.turn("jaw", s.jaw + 1.5F + 1.5F * breath, 0, 0);
      for (int i = 0; i < 3; i++) {
         float o = 0.8F * sin(age * 0.05F + i);
         p.turn("antA" + i, o, 0, -o).turn("antB" + i, o, 0, o);
      }
      for (int i = 0; i < 4; i++) {
         // half his blossom has come loose in the last phase
         if (phase >= 3 && i % 2 == 1) {
            float g = age * 0.045F + i * 2.1F;
            p.move("bloomA" + i, 0.5F * sin(g), 0.28F * sin(g * 0.7F), 0.5F * (float)Math.cos(g)).move("bloomB" + i, -0.5F * sin(g + 1), 0.3F * sin(g * 0.6F), 0.5F * (float)Math.cos(g + 1));
            p.size("bloomA" + i, 1.25F, 1.25F, 1.25F).size("bloomB" + i, 1.25F, 1.25F, 1.25F);
         }
      }
      // the frame his chest has now: what is said from the ground is turned into it
      Matrix3f chest = euler(lean, s.twist, s.tilt + 2.4F * stride), back = new Matrix3f(chest).transpose();
      Vector3f waist = new Vector3f(0, 44, 0), stood = new Vector3f(0, 44 - down, 0);
      Matrix3f shears = euler(s.turnX, s.turnY, s.turnZ);
      Vector3f brass = new Vector3f(s.x, s.y, s.z);
      Vector3f[] grips = new Vector3f[2];
      for (int i = 0; i < 2; i++) {
         int side = i == 0 ? -1 : 1;
         String mark = i == 0 ? "A" : "B";
         // the grip of a blade stands to the other side of it: the left hand holds the right blade
         int blade = -side;
         float[] lone = i == 0 ? s.one : s.two;
         Matrix3f held = new Matrix3f(shears).rotateZ(blade * s.open * RAD), alone = euler(lone[3], lone[4], lone[5]);
         Vector3f middle = new Vector3f(brass).lerp(new Vector3f(lone[0], lone[1], lone[2]), s.apart);
         Matrix3f turn = blend(held, alone, s.apart);
         Vector3f grip = turn.transform(new Vector3f(side * 3.9F, 14.5F, blade * 0.55F)).add(middle);
         String bone = blade < 0 ? "bladeA" : "bladeB";
         if (s.noShears) {
            p.hide(bone);
         } else {
            lay(p, bone, back, waist, stood, middle, turn);
         }
         float free = i == 0 ? s.freeA : s.freeB;
         float[] hand = i == 0 ? s.handA : s.handB;
         grips[i] = grip.lerp(new Vector3f(hand[0], hand[1], hand[2]), free);
         reach(p, mark, side, back, waist, stood, grips[i]);
      }
      if (s.noShears || s.apart > 0.35F) {
         p.hide("pivot");
      } else {
         lay(p, "pivot", back, waist, stood, brass, shears);
      }
      if (act == PRUNE) {
         float far = hold(t, 12, 34, red ? 100 : 56, red ? 112 : 70) * 2.6F;
         p.size("bladeA", 1 + far * 0.4F, 1 + far, 1).size("bladeB", 1 + far * 0.4F, 1 + far, 1);
      }
      if (gone > 0) {
         // his coat falls open and is turf
         p.move("hip", 0, -2.6F * gone, 0);
         for (int i = 0; i < 4; i++) {
            p.size("coat" + i, 1 + 0.9F * gone, 1 - 0.8F * gone, 1 + 0.9F * gone);
         }
         p.size("chest", 1 - 0.35F * gone, 1 - 0.6F * gone, 1 - 0.35F * gone).turn("chest", 30 * gone, 0, 0);
      }
   }

   private static Matrix3f euler(float x, float y, float z) {
      return new Matrix3f().rotateY(y * RAD).rotateX(x * RAD).rotateZ(z * RAD);
   }

   private static Matrix3f blend(Matrix3f a, Matrix3f b, float t) {
      if (t <= 0) {
         return a;
      }
      return t >= 1 ? b : new Quaternionf().setFromNormalized(a).slerp(new Quaternionf().setFromNormalized(b), t).get(new Matrix3f());
   }

   /** The angles, as a pose takes them, of this turn: about y, then x, then z. */
   static float[] angles(Matrix3f m) {
      // columns: m.m20 is the x of what z becomes
      float x = (float)Math.asin(Math.clamp(-m.m21(), -1.0F, 1.0F)), y, z;
      if (Math.abs(m.m21()) < 0.9999F) {
         y = (float)Math.atan2(m.m20(), m.m22());
         z = (float)Math.atan2(m.m01(), m.m11());
      } else {
         y = (float)Math.atan2(-m.m02(), m.m00());
         z = 0;
      }
      return new float[] {x / RAD, y / RAD, z / RAD};
   }

   /** Puts a part of his chest whose pivot is the origin at a place said from the ground, turned so. */
   private static void lay(DeepArt.Pose p, String bone, Matrix3f back, Vector3f waist, Vector3f stood, Vector3f to, Matrix3f turn) {
      Vector3f at = back.transform(new Vector3f(to).sub(stood)).add(waist);
      float[] a = angles(new Matrix3f(back).mul(turn));
      p.move(bone, at.x / 16, at.y / 16, at.z / 16).turn(bone, a[0], a[1], a[2]);
   }

   /** Two bones of an arm that hangs straight down, so that the hand comes to a place said from the ground. */
   private static void reach(DeepArt.Pose p, String mark, int side, Matrix3f back, Vector3f waist, Vector3f stood, Vector3f to) {
      float upper = 16, lower = 18.2F;
      Vector3f shoulder = new Vector3f(side * 10, 59, 1), hand = back.transform(new Vector3f(to).sub(stood)).add(waist), way = new Vector3f(hand).sub(shoulder);
      float far = Math.clamp(way.length(), 4.0F, (upper + lower) * 0.998F);
      way.normalize();
      float along = (upper * upper - lower * lower + far * far) / (2 * far), off = (float)Math.sqrt(Math.max(0, upper * upper - along * along));
      // the elbow goes out and down
      Vector3f bend = new Vector3f(side * 0.9F, -0.55F, -0.5F);
      bend.sub(new Vector3f(way).mul(bend.dot(way))).normalize();
      Vector3f elbow = new Vector3f(way).mul(along).add(new Vector3f(bend).mul(off)), fore = new Vector3f(way).mul(far).sub(elbow).normalize();
      float[] a = hang(elbow.normalize());
      Matrix3f inUpper = euler(a[0], 0, a[1]).transpose();
      float[] b = hang(inUpper.transform(fore));
      p.turn("arm" + mark, a[0], 0, a[1]).turn("fore" + mark, b[0], 0, b[1]);
   }

   /** The turns about x and z that make what hangs down point this way. */
   private static float[] hang(Vector3f d) {
      float z = (float)Math.asin(Math.clamp(d.x, -1.0F, 1.0F)), x = (float)Math.atan2(-d.z, -d.y);
      return new float[] {x / RAD, z / RAD};
   }

   // ---------------------------------------------------------------- the others

   static final int HOOK = 10, TWO = 11, STAKE = 12, KEEP = 13, SLIPPED = 14, AWAY = 15;

   static void grafter(DeepArt.Pose p, float age, int act, float t, float walk, float step, float dying) {
      float s = sin(step * 6.2832F), sway = sin(age * 0.06F);
      p.turn("legA", 32 * walk * s, 0, 0).turn("legB", -32 * walk * s, 0, 0).turn("shinA", 20 * walk * Math.max(0, -s), 0, 0).turn("shinB", 20 * walk * Math.max(0, s), 0, 0);
      p.turn("low", 6 * walk, 0, 0).turn("up", 3 * sway + 5 * walk, 5 * walk * s, 2 * sin(age * 0.041F));
      p.turn("armA", -20 * walk * s - 8, 0, -7 + 2 * sway).turn("foreA", -18, 0, 0).turn("armB", 20 * walk * s - 10, 0, 7 - 2 * sway).turn("foreB", -24, 0, 0);
      p.turn("head", -4 * sway, 9 * sin(age * 0.027F), 4 * sin(age * 0.033F));
      switch (act) {
         case SLEEP, WAKE -> {
            // its hook in a tree, reaching up
            float d = act == WAKE ? 1 - ramp(t, 4, 17) : 1;
            p.turn("armB", -128 * d, 0, 8 * d).turn("foreB", -14 * d, 0, 0).turn("armA", -62 * d, 14 * d, 0).turn("up", 5 * d, 0, 0).turn("head", 22 * d, 0, 0);
            p.turn("head", 0, 46 * (act == WAKE ? hold(t, 5, 10, 14, 20) : 0), 0);
         }
         case REEL -> {
            float d = hold(t, 0, 4, 22, 38);
            p.turn("up", -24 * d, 20 * d, 10 * d).turn("armA", 40 * d, 0, -30 * d).turn("armB", 30 * d, 0, 34 * d).turn("low", -8 * d, 0, 0);
         }
         case HOOK, TWO -> {
            float back = hold(t, 0, act == HOOK ? 10 : 12, act == HOOK ? 13 : 15, act == HOOK ? 16 : 18), cut = hold(t, act == HOOK ? 13 : 15, act == HOOK ? 16 : 18, act == HOOK ? 21 : 23, act == HOOK ? 30 : 32);
            float click = act == TWO ? Math.max(0, sin(t * 1.4F)) * hold(t, 0, 2, 7, 10) : 0;
            p.turn("up", 4 * back + 16 * cut, 50 * back - 62 * cut, 0).turn("armB", -150 * back - 62 * cut, -16 * back + 40 * cut, 26 * back - 20 * cut).turn("foreB", -46 * back + 20 * cut - 24 * click, 0, 0);
            p.turn("armA", -40 * back + 30 * cut, 0, -14 * back).turn("low", 0, 0, 0).turn("legA", -26 * cut, 0, 0).turn("legB", 24 * cut, 0, 0);
         }
         case STAKE -> {
            float snap = hold(t, 0, 7, 9, 13), up = hold(t, 9, 15, 20, 23), go = hold(t, 20, 23, 27, 36);
            p.turn("up", 18 * snap - 14 * up + 24 * go, -20 * up + 26 * go, 0).turn("armA", 34 * snap - 160 * up - 70 * go, 0, 10 * snap).turn("foreA", -60 * snap - 30 * up + 14 * go, 0, 0).turn("armB", 20 * up, 0, 16 * up).turn("head", 20 * snap, 0, 0);
         }
         case KEEP -> {
            // on its knees, both hands under what is falling
            float d = hold(t, 0, 6, 44, 52), k = 0.42F * d;
            p.move("low", 0, -k, 0).turn("legA", -84 * d, 0, 0).turn("shinA", 92 * d, 0, 0).turn("legB", 14 * d, 0, 0).turn("shinB", 74 * d, 0, 0);
            p.turn("up", -8 * d, 0, 0).turn("armA", -152 * d, 12 * d, 0).turn("armB", -152 * d, -12 * d, 0).turn("foreA", 10 * d, 0, 0).turn("foreB", 16 * d, 0, 0).turn("head", -36 * d, 0, 3 * d * sin(t * 0.5F));
         }
         case SLIPPED -> {
            // the graft has slipped: its upper half looks back to front
            float d = ramp(t, 0, 6) * (1 - ramp(t, 37, 45));
            p.turn("up", 8 * d, 176 * d + 6 * d * sin(t * 0.7F), 10 * d * sin(t * 0.35F)).turn("armA", -30 * d * (1 + sin(t * 0.8F)), 0, -20 * d).turn("armB", -30 * d * (1 - sin(t * 0.8F)), 0, 20 * d).turn("low", 4 * d * sin(t * 0.4F), 0, 0);
         }
         default -> {
         }
      }
      if (dying > 0) {
         // it parts at the graft, and falls as two different logs
         float d = ramp(dying, 0.05F, 0.7F);
         p.turn("low", -84 * d, 0, 6 * d).move("low", 0, -0.72F * d, 0).turn("up", 168 * d, 0, 14 * d).move("up", 0.1F * d, 0.12F * d, 0.55F * d).turn("armA", -30 * d, 0, 0).turn("armB", -20 * d, 0, 0);
      }
   }

   static final int RAKE = 10, SCHOOL = 11, FLOP = 12, TIRED = 13, FALLS = 14;

   static void koi(DeepArt.Pose p, float age, int act, float t, float walk, float dying) {
      float fast = act == RAKE && t > 17 && t < 32 ? 2.4F : act == SCHOOL ? 1.6F : act == TIRED ? 0.5F : 1, wave = age * 0.24F;
      float wide = act == FLOP ? 0 : fast > 1 ? 1.5F : 1;
      p.turn("body", 0, 5 * wide * sin(wave * fast), 3 * sin(age * 0.05F)).turn("head", 0, -7 * wide * sin(wave * fast + 0.6F), 0);
      for (int i = 0; i < 3; i++) {
         p.turn("tail" + i, 0, 13 * wide * sin(wave * fast - 0.7F - i * 0.75F), 0);
         p.turn("silk" + i, 2 * sin(age * 0.07F + i), 15 * wide * sin(wave * fast - 3 - i * 0.8F), 0);
      }
      p.turn("finA", 0, 0, -12 + 12 * sin(age * 0.13F)).turn("finB", 0, 0, 12 - 12 * sin(age * 0.13F)).turn("dorsal", 0, 0, 5 * sin(age * 0.09F));
      switch (act) {
         case SLEEP -> p.turn("body", 0, 0, 0);
         case RAKE -> {
            // it bends like a bow, then it is the arrow
            float bow = hold(t, 0, 11, 15, 18), go = hold(t, 16, 18, 30, 38);
            p.turn("head", 0, 32 * bow, 0).turn("tail0", 0, 34 * bow, 0).turn("tail1", 0, 30 * bow, 0).turn("tail2", 0, 26 * bow, 0).turn("finA", 0, 40 * go, 20 * bow).turn("finB", 0, -40 * go, -20 * bow).turn("body", 0, 0, 24 * go);
         }
         case SCHOOL -> p.turn("body", 0, 0, 34 * hold(t, 0, 8, 24, 32));
         case REEL -> p.turn("body", 0, 0, 50 * hold(t, 0, 6, 26, 40));
         case FLOP -> {
            float d = ramp(t, 0, 5), k = sin(t * 0.9F) * d * (1 - 0.5F * ramp(t, 20, 45));
            p.turn("body", 0, 0, 84 * d).turn("head", 0, 30 * k, 0).turn("tail0", 0, -28 * k, 0).turn("tail1", 0, -28 * k, 0).move("body", 0, -0.22F * d + 0.16F * Math.abs(k), 0);
         }
         case FALLS -> p.turn("body", -80 * hold(t, 0, 6, 34, 40), 0, 0);
         default -> {
         }
      }
      if (dying > 0) {
         p.turn("body", 0, 0, 176 * ramp(dying, 0, 0.45F));
      }
   }

   static final int POUR = 10, KNOCK = 11, WATER = 12, SPILT = 13;

   static void ewer(DeepArt.Pose p, float age, int act, float t, float walk, float step, float dying) {
      float s = sin(step * 6.2832F);
      p.move("body", 0, 0.05F * walk * Math.abs(s), 0).turn("body", 3 * walk, 0, 4 * walk * s);
      for (int i = 0; i < 3; i++) {
         p.turn("cape" + i, 3 * sin(age * 0.05F + i * 2), 3 * walk * s, 2 * sin(age * 0.043F + i));
      }
      // a spout that looks left and right
      p.turn("can", 0, act == REST ? 30 * sin(age * 0.035F) * (1 - walk) : 0, 2 * sin(age * 0.05F)).turn("armA", 4 * sin(age * 0.06F), 0, 0).turn("armB", -4 * sin(age * 0.06F), 0, 0);
      float bow = 0, shake = 0;
      switch (act) {
         case SLEEP, WAKE -> bow = 26 * (act == WAKE ? 1 - ramp(t, 6, 18) : 1);
         case POUR -> {
            bow = 44 * hold(t, 0, 14, 30, 42);
            p.turn("armA", -40 * hold(t, 0, 12, 30, 42), 0, 0).turn("armB", -40 * hold(t, 0, 12, 30, 42), 0, 0);
         }
         case WATER -> {
            bow = 20 * hold(t, 0, 8, 34, 42);
            p.turn("armA", -70 * hold(t, 0, 8, 34, 42), -10, 0).turn("armB", -70 * hold(t, 0, 8, 34, 42), 10, 0);
         }
         case KNOCK -> {
            float back = hold(t, 0, 10, 13, 16), out = hold(t, 13, 16, 20, 30);
            p.turn("can", -34 * back + 40 * out, -70 * back + 74 * out, 0).turn("back", 0, -26 * back + 34 * out, 0);
         }
         case SPILT -> {
            shake = hold(t, 0, 4, 34, 40);
            p.turn("can", 60 * shake, 0, 30 * shake + 10 * shake * sin(t * 0.6F)).turn("armA", -80 * shake, 0, -20 * shake).turn("armB", -80 * shake, 0, 20 * shake);
         }
         case REEL -> p.turn("back", -20 * hold(t, 0, 4, 24, 38), 0, 14 * hold(t, 0, 4, 24, 38));
         default -> {
         }
      }
      p.turn("back", bow, 0, 0).turn("can", bow * 0.35F, 0, 0);
      boolean runs = act == POUR && t > 4 || act == WATER;
      for (int i = 0; i < 8; i++) {
         float o = 0.05F * sin(age * 0.08F + i);
         float out = runs ? (t * 0.07F + i * 0.13F) % 1 : 0;
         p.move("bead" + i, o, o - (runs ? out * out * 1.6F : 0), runs ? out * 3 : 0);
         if (!runs && i > 3) {
            p.hide("bead" + i);
         }
      }
      if (dying > 0) {
         float d = ramp(dying, 0.1F, 0.75F);
         p.move("can", 0.5F * d, -1.75F * d * d, 0.7F * d).turn("can", 95 * d, 0, 40 * d).move("body", 0, -0.75F * d, 0).size("cape0", 1 + 0.4F * d, 1 - 0.8F * d, 1 + 0.4F * d).size("cape1", 1 + 0.4F * d, 1 - 0.8F * d, 1 + 0.4F * d).size("cape2", 1 + 0.4F * d, 1 - 0.8F * d, 1 + 0.4F * d)
            .turn("back", 60 * d, 0, 0);
      }
   }

   static final int CHARGE = 10, TOSS = 11, CLIPPINGS = 12, HEDGEUP = 13, STUCK = 14;

   /** {@code bare}: below half its health one side has no leaves. {@code shut}: it stands as a hedge. */
   static void topiary(DeepArt.Pose p, float age, int act, float t, float walk, float step, float dying, boolean bare, boolean running) {
      float s = sin(step * 6.2832F), breath = sin(age * 0.05F);
      float gallop = running ? 1.5F : 1;
      p.turn("leg0", 26 * walk * s * gallop, 0, 0).turn("leg3", 26 * walk * s * gallop, 0, 0).turn("leg1", -26 * walk * s * gallop, 0, 0).turn("leg2", -26 * walk * s * gallop, 0, 0);
      p.move("body", 0, 0.05F * walk * Math.abs(s) * gallop, 0).turn("body", running ? 5 * s : 0, 0, 0).turn("head", 2 * breath, act == REST ? 8 * sin(age * 0.03F) : 0, 0).turn("tail", 0, 20 * sin(age * 0.2F), 0);
      if (bare) {
         p.hide("leavesB");
      }
      switch (act) {
         case CHARGE -> {
            // back a little, then the ground is scraped
            float low = hold(t, 0, 12, 34, 38), scrape = t > 12 && t < 34 ? Math.max(0, sin((t - 12) * 0.86F)) : 0;
            p.turn("head", 26 * low + (t > 34 ? 18 : 0), 0, 0).turn("body", 6 * low, 0, 0).turn("leg1", -40 * scrape, 0, 0);
         }
         case TOSS -> {
            float down = hold(t, 0, 10, 13, 16), up = hold(t, 13, 16, 20, 30);
            p.turn("head", 36 * down - 46 * up, 14 * down - 24 * up, 12 * down - 16 * up).turn("body", 8 * down - 10 * up, 0, 0).turn("leg0", 0, 0, 0);
         }
         case CLIPPINGS -> {
            float d = hold(t, 0, 5, 24, 30);
            p.turn("body", 0, 0, 9 * d * sin(t * 1.9F)).turn("head", 0, 16 * d * sin(t * 1.9F + 1), 0);
         }
         case HEDGEUP -> {
            float d = hold(t, 0, 16, 88, 96);
            p.size("leaves", 1 + 0.22F * d, 1 + 0.1F * d, 1 + 0.16F * d).size("leavesB", 1 + 0.22F * d, 1 + 0.1F * d, 1 + 0.16F * d).turn("head", 30 * d, 0, 0).move("body", 0, -0.35F * d, 0);
         }
         case STUCK -> {
            float d = hold(t, 0, 3, 50, 60);
            p.turn("head", 14 * d, 6 * d * sin(t * 0.6F), 0).turn("body", 4 * d, 5 * d * sin(t * 0.6F), 0).size("leaves", 1 + 0.12F * d, 1, 1).hide("leavesB");
            p.turn("leg2", 20 * d * sin(t * 0.7F), 0, 0).turn("leg3", -20 * d * sin(t * 0.7F), 0, 0);
         }
         case REEL -> p.turn("body", -7 * hold(t, 0, 5, 24, 38), 0, 8 * hold(t, 0, 5, 24, 38)).turn("head", -20 * hold(t, 0, 5, 24, 38), 0, 0);
         default -> {
         }
      }
      if (dying > 0) {
         // the leaves drop off it as one and hang; the wire takes three more steps
         float d = ramp(dying, 0, 0.16F), go = ramp(dying, 0.16F, 0.8F), fall = ramp(dying, 0.8F, 1);
         for (String leaves : new String[] {"leaves", "leavesB", "mask", "hoof0", "hoof1", "hoof2", "hoof3"}) {
            p.move(leaves, 0, -0.75F * d, -1.5F * go).size(leaves, 1 + 0.1F * d, 1 - 0.55F * d, 1 + 0.1F * d);
         }
         p.move("body", 0, 0, 1.5F * go).turn("body", 0, 0, 80 * fall);
         for (int i = 0; i < 4; i++) {
            p.turn("leg" + i, 30 * (1 - fall) * go * sin(dying * 24 + (i == 0 || i == 3 ? 0 : 3.14F)), 0, 0);
         }
      }
   }

   static final int RAILS = 10, TIE = 11, LATTICE = 12, LEAN = 13, TIED = 14, FACE = 15;

   static void espalier(DeepArt.Pose p, float age, int act, float t, float walk, float step, float dying) {
      float s = sin(step * 6.2832F);
      for (int i = 0; i < 4; i++) {
         p.turn("root" + i, 0, 0, (i < 2 ? -1 : 1) * 16 * walk * Math.max(0, sin(step * 6.2832F + i * 1.57F)));
      }
      p.turn("trunk", 0, 0, 3 * walk * s).turn("top", 2 * sin(age * 0.04F), 12 * sin(age * 0.021F), 0);
      for (int k = 0; k < 4; k++) {
         float o = 2.2F * sin(age * 0.045F + k), up = 0, forward = 0, bend = 0;
         switch (act) {
            case RAILS -> {
               // up, pair by pair, then all down across the front
               up = 46 * hold(t, k * 3, k * 3 + 8, 19, 22) - 34 * hold(t, 19, 22, 27, 38);
               forward = 78 * hold(t, 19, 23, 28, 40);
            }
            case TIE -> {
               forward = -34 * hold(t, 0, 14, 21, 24) + 74 * hold(t, 21, 24, 28, 40);
               bend = 50 * hold(t, 22, 25, 28, 40);
            }
            case TIED -> {
               float d = hold(t, 0, 3, 32, 36);
               forward = 66 * d;
               bend = 64 * d;
            }
            case LATTICE -> {
               if (k < 2) {
                  up = -52 * hold(t, 0, 16, 34, 48);
                  forward = 50 * hold(t, 0, 16, 34, 48);
               }
            }
            case LEAN -> {
               if (k > 1) {
                  up = 36 * hold(t, 0, 6, 26, 32);
                  forward = 70 * hold(t, 0, 6, 26, 32);
               }
            }
            default -> {
            }
         }
         for (int side = -1; side <= 1; side += 2) {
            String mark = (side < 0 ? "A" : "B") + k;
            // one arm only when it leans to catch
            float share = act == LEAN && side > 0 ? 0 : 1;
            p.turn("arm" + mark, 0, side * -forward * share, side * (o + up * share)).turn("fore" + mark, 0, side * -bend * share, side * o);
            if (dying > 0) {
               // the rags come undone one after the other; the arms go up, free for the first time
               float d = ramp(dying, 0.1F + k * 0.15F, 0.4F + k * 0.15F);
               p.turn("arm" + mark, 0, 0, side * (58 + 6 * k) * d).move("lath" + mark, side * 0.2F * d, 0, -0.4F * d).turn("lath" + mark, 0, 0, side * 20 * d).size("lath" + mark, 1 - 0.8F * ramp(dying, 0.5F, 1), 1, 1);
            }
         }
      }
      switch (act) {
         case RAILS -> p.turn("trunk", 14 * hold(t, 19, 23, 28, 40) - 6 * hold(t, 0, 14, 18, 21), 0, 0);
         case TIE -> p.turn("trunk", 16 * hold(t, 21, 24, 28, 40) - 8 * hold(t, 0, 14, 20, 23), 0, 0);
         case LATTICE -> p.turn("trunk", 20 * hold(t, 0, 16, 34, 48), 0, 0);
         case LEAN -> p.turn("trunk", 18 * hold(t, 0, 6, 26, 32), 0, -10 * hold(t, 0, 6, 26, 32));
         case FACE -> p.turn("trunk", 82 * hold(t, 0, 7, 36, 45), 0, 0);
         case REEL -> p.turn("trunk", -13 * hold(t, 0, 5, 24, 38), 0, 5 * hold(t, 0, 5, 24, 38));
         default -> {
         }
      }
   }
}
