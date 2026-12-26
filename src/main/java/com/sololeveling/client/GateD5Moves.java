package com.sololeveling.client;

import static com.sololeveling.client.DeepArt.hold;
import static com.sololeveling.client.DeepArt.ramp;

import com.sololeveling.FloorMob;
import com.sololeveling.GateD5Crow;
import com.sololeveling.GateD5Crow.Pleader;
import com.sololeveling.GateD5Crow.Tipstaff;
import com.sololeveling.GateD5Judge;
import com.sololeveling.GateD5Jury;

/** How the court moves: rooks walk as old men do, crows as crows do, and the Judge as somebody made of them. A turn above 0 round x bends forward. */
final class GateD5Moves {
   private static final float ROUND = 1.0F;

   private GateD5Moves() {
   }

   private static float sin(float x) {
      return (float)Math.sin(x);
   }

   static void pose(FloorMob mob, String shape, DeepArt.Pose p, float age, int act, float t, float walk, float step, float dying) {
      float seed = mob.getId() * 1.7F;
      switch (shape) {
         case "tipstaff" -> tipstaff(p, act, t, age + seed, walk, step, dying, mob.flag(Tipstaff.CAUGHT));
         case "pleader" -> pleader(p, act, t, age + seed, dying, mob.flag(Pleader.FLIES), mob.flag(Pleader.DIVES), mob.flag(Pleader.TURNS), mob.flag(Pleader.LOW));
         case "jury" -> jury(p, act, t, age, dying);
         case "judge" -> judge(p, mob, act, t, age, walk, step, dying);
         default -> {
         }
      }
   }

   // ---------------------------------------------------------------- the Tipstaff

   private static void tipstaff(DeepArt.Pose p, int act, float t, float age, float walk, float step, float dying, boolean caught) {
      float leg = sin(step * ROUND) * walk, bob = Math.abs(leg) * 0.05F, breath = sin(age * 0.06F);
      // it looks at things first with one eye, then with the other, in jerks
      float peer = Math.floorMod((int)(age / 34), 3) - 1;
      float lean = 6 + 5 * walk, turn = 0, neck = 2 * breath, head = -4, look = 26 * peer * (1 - walk), tilt = 9 * peer * (1 - walk), jaw = 0;
      float armR = 0, foreR = 0, armL = 4 * breath, foreL = 0, crook = 0, crookOut = 0, armRy = 0, coat = 3 + 14 * walk;
      switch (act) {
         case FloorMob.SLEEP -> {
            // it leans on its crook and nods
            lean = 14;
            neck = 24 + 4 * sin(age * 0.05F);
            head = 14;
            look = 0;
            tilt = 0;
         }
         case FloorMob.WAKE -> {
            float k = 1 - ramp(t, 4, 14), up = hold(t, 12, 17, 20, 26);
            lean = 14 * k - 8 * up;
            neck = 24 * k - 16 * up;
            jaw = 26 * up;
            look = 0;
            tilt = 0;
         }
         case FloorMob.REEL -> {
            float k = hold(t, 0, 4, 11, 18);
            lean = -20 * k;
            neck = -20 * k;
            armL = -70 * k;
            jaw = 30 * k;
         }
         case Tipstaff.CROOK -> {
            float wind = hold(t, 0, 11, 13, 16), cast = ramp(t, 13, 16) * (1 - ramp(t, 27, 36)), pull = caught ? ramp(t, 17, 24) : 0;
            // back over the shoulder, then laid out along the ground at breast height; the hook looks forward
            armR = 34 * wind - 26 * cast + 30 * pull * cast;
            foreR = -20 * wind + 10 * cast - 10 * pull;
            crook = -52 * wind + 92 * cast - 10 * pull;
            crookOut = 1.05F * cast - 0.9F * pull;
            lean = -14 * wind + 24 * cast - 26 * pull;
            turn = -22 * wind + 18 * cast;
            armL = -30 * wind + 26 * cast;
            jaw = 16 * cast;
            look = 0;
            tilt = 0;
         }
         case Tipstaff.TIP -> {
            float wind = hold(t, 0, 7, 9, 12), jab = hold(t, 9, 12, 16, 26);
            // turned over: the brass tip goes in front
            crook = -86 * Math.max(wind, jab);
            armR = 30 * wind - 22 * jab;
            foreR = -40 * wind + 10 * jab;
            crookOut = 0.35F * wind - 0.8F * jab;
            lean = -10 * wind + 26 * jab;
            turn = -26 * wind + 22 * jab;
            look = 0;
            tilt = 0;
         }
         case Tipstaff.KNOCKS -> {
            float k = 0;
            for (int i = 1; i <= 3; i++) {
               k += hold(t, i * 12 - 9, i * 12 - 3, i * 12 - 3, i * 12);
            }
            armR = -34 * k;
            foreR = -16 * k;
            lean = 2 - 8 * k;
            neck = -8 * k + 8;
            float call = hold(t, 36, 40, 48, 54);
            neck -= 22 * call;
            jaw = 34 * call;
            armL = -96 * ramp(t, 20, 34) * (1 - ramp(t, 48, 56));
            look = 0;
            tilt = 0;
         }
         case GateD5Crow.OPEN -> {
            lean = 34 + 4 * sin(t * 0.4F);
            neck = 14 * sin(t * 0.3F);
            tilt = 18 * sin(t * 0.36F);
            armR = 30;
            armL = -20 + 16 * sin(t * 0.5F);
            crook = 26;
            look = 0;
         }
         default -> {
         }
      }
      p.move("body", 0, bob, 0).turn("body", lean, turn, 2.5F * leg).turn("neck", neck - lean * 0.5F, 0, 0).turn("head", head - lean * 0.3F, look - turn * 0.6F, tilt).turn("jaw", jaw, 0, 0);
      p.turn("legL", 34 * leg - 8, 0, 0).turn("legR", -34 * leg - 8, 0, 0).turn("shinL", 8 + 34 * Math.max(0, -leg), 0, 0).turn("shinR", 8 + 34 * Math.max(0, leg), 0, 0);
      p.turn("armR", armR - lean, armRy, 0).turn("foreR", foreR, 0, 0).turn("crook", crook - (armR + foreR), 0, 0).move("staff", 0, crookOut, 0);
      p.turn("armL", armL + 18 * leg, 0, 0).turn("foreL", foreL, 0, 0).turn("coat", coat * 0.5F, 0, 2 * sin(age * 0.09F)).turn("bells", 10 * sin(age * 0.2F) * (0.3F + walk), 0, 12 * leg);
      if (dying > 0) {
         // it folds up like an umbrella: the coat is left, then the wind has that
         float k = ramp(dying, 0, 0.45F), l = ramp(dying, 0.6F, 1);
         p.move("body", 0, -0.72F * k, 0).turn("body", 46 * k, 0, 10 * k).turn("legL", -70 * k, 0, 14 * k).turn("legR", -70 * k, 0, -14 * k).turn("shinL", 120 * k, 0, 0).turn("shinR", 120 * k, 0, 0).turn("crook", 70 * k, 0, 0);
         p.size("root", 1 - 0.95F * l, 1 - 0.95F * l, 1 - 0.95F * l);
      }
   }

   // ---------------------------------------------------------------- the Pleader

   private static void pleader(DeepArt.Pose p, int act, float t, float age, float dying, boolean flies, boolean dives, boolean turns, boolean low) {
      float talk = Math.max(0, sin(age * 0.55F)) * Math.max(0, sin(age * 0.07F)), body = 0, head = 0, look = 0, tilt = 0, jaw = 22 * talk, tail = 0, legs = 0, y = 0;
      float wing = 34 * sin(age * 0.78F), tip = 26 * sin(age * 0.78F - 1.1F), sweep = 0;
      boolean open = flies;
      float puff = 1;
      int jerk = Math.floorMod((int)(age / 13), 4);
      if (flies) {
         body = -4;
         head = 6;
         legs = 62;
         y = 0.05F * sin(age * 0.78F + 1.6F);
      } else {
         look = jerk == 0 ? 38 : jerk == 2 ? -38 : 0;
         tilt = jerk == 1 ? 16 : jerk == 3 ? -14 : 0;
         tail = 4 * sin(age * 0.2F);
      }
      switch (act) {
         case FloorMob.SLEEP -> {
            // its beak in its own feathers
            look = 146;
            head = 22;
            tilt = 0;
            jaw = 0;
            puff = 1.05F + 0.02F * sin(age * 0.05F);
            y = low ? -0.5F : 0;
         }
         case FloorMob.WAKE -> {
            open = t > 5;
            wing = 52 * sin(t * 1.1F);
            tip = 30 * sin(t * 1.1F - 1);
            look = 146 * (1 - ramp(t, 0, 4));
            jaw = 28;
            legs = 30;
         }
         case FloorMob.REEL -> {
            body = -24 * hold(t, 0, 4, 11, 18);
            jaw = 26;
         }
         case Pleader.STOOP -> {
            open = true;
            if (!dives) {
               // it hangs there, wings up, and says what it thinks of you
               float k = ramp(t, 0, 6);
               wing = 62 * k + 6 * sin(t * 1.4F);
               tip = 14 * k;
               body = -26 * k;
               head = 34 * k;
               jaw = 34 * k;
               legs = 20;
            } else {
               body = 42;
               head = -30;
               wing = 16;
               tip = -8;
               sweep = 58;
               legs = -30;
               jaw = 0;
               tail = -10;
            }
         }
         case Pleader.DOWN -> {
            float land = 1 - ramp(t, 0, 10), up = 0;
            open = t < 7;
            wing = 30 * land;
            tip = -20 * land;
            body = 16 * land;
            y = 0.07F * Math.abs(sin(t * 0.42F)) * (1 - land);
         }
         case Pleader.PECK -> {
            float a = hold(t, 4, 9, 9, 12), b = hold(t, 10, 12, 12, 15) + hold(t, 17, 19, 19, 23), c = hold(t, 14, 17, 17, 19);
            body = -16 * (a + c) + 30 * b;
            head = -26 * (a + c) + 34 * b;
            jaw = 20 * (a + c);
            look = 0;
            tilt = 0;
         }
         case Pleader.OBJECTION -> {
            open = true;
            float k = ramp(t, 2, 12) * (1 - ramp(t, 24, 34)), shout = hold(t, 12, 14, 20, 26);
            puff = 1 + 0.75F * k;
            body = -34 * k + 26 * shout;
            wing = 46 * k + 14 * sin(t * 1.5F);
            tip = 22 * k;
            jaw = 10 + 36 * shout;
            legs = 20;
         }
         case Pleader.SHINY -> {
            if (turns) {
               // turns it over, and over
               float k = sin(t * 0.33F);
               body = 14 + 8 * Math.max(0, k);
               head = 20 + 12 * k;
               look = 0;
               tilt = 32 * sin(t * 0.17F);
               jaw = 8 * Math.max(0, -k);
            }
         }
         case GateD5Crow.OPEN -> {
            // on its back, more or less
            float k = ramp(t, 0, 6);
            open = true;
            body = -12 * k;
            wing = -18 + 10 * sin(t * 0.6F);
            tip = -14;
            head = 10 * sin(t * 0.3F);
            tilt = 26 * sin(t * 0.36F);
            jaw = 18 + 8 * sin(t * 0.4F);
            y = -0.12F * k;
            legs = -50 * k;
            look = 0;
         }
         default -> {
         }
      }
      for (String q : new String[] {"L", "R"}) {
         p.hide((open ? "fold" : "wing") + q);
         float d = q.equals("L") ? 1 : -1;
         p.turn("wing" + q, 0, d * sweep, d * wing).turn("tip" + q, 0, d * sweep * 0.5F, d * tip).turn("leg" + q, legs, 0, 0);
         p.turn("band" + q, 8 * sin(age * 0.4F + d) - (flies ? 30 : 0), 0, 0);
      }
      p.move("body", 0, y, 0).turn("body", body, 0, 0).turn("head", head, look, tilt).turn("jaw", jaw, 0, 0).turn("tail", tail - body * 0.3F, 0, 0).size("root", puff, puff, puff);
      if (dying > 0) {
         float k = ramp(dying, 0, 0.4F), l = 1 - ramp(dying, 0.65F, 1);
         p.turn("root", 0, 200 * k, 88 * k).move("root", 0, 0.2F * k, 0).size("root", l + 0.02F, l + 0.02F, l + 0.02F);
      }
   }

   // ---------------------------------------------------------------- the Jury

   private static void jury(DeepArt.Pose p, int act, float t, float age, float dying) {
      float wide = act == FloorMob.WAKE ? 1.9F - 0.9F * ramp(t, 0, 12) : act == GateD5Jury.MOBS ? 0.95F : act == GateD5Jury.HOME ? 1 + 0.08F * t : 1, fast = act == GateD5Jury.MOBS ? 1.5F : 1, away = 1 + 3.2F * dying;
      for (int i = 0; i < 12; i++) {
         String b = "c" + i;
         float lap = age * (0.17F + 0.02F * (i % 3)) * fast + i * 2.399F, r = (0.7F + 0.32F * (i % 4) + 0.18F * sin(age * 0.13F + i)) * wide * away;
         float y = 0.65F + 0.19F * i % 1.9F + 0.3F * sin(age * 0.11F + i * 2.1F) + 2 * dying;
         p.move(b, r * sin(lap), y, r * (float)Math.cos(lap)).turn(b, 10 * sin(age * 0.2F + i), (float)Math.toDegrees(lap) + 90 - 16, -18);
         float beat = age * 1.05F + i * 1.7F;
         p.turn(b + "L", 0, 0, 12 + 46 * sin(beat)).turn(b + "R", 0, 0, -12 - 46 * sin(beat));
         if (dying > 0.55F + 0.035F * i) {
            p.hide(b);
         }
      }
      for (int g = 0; g < 5; g++) {
         p.turn("v" + g, 0, age * (7 + g) * fast + g * 60, 0).size("v" + g, wide * away, 1, wide * away).move("v" + g, 0, 0.3F + 0.25F * sin(age * 0.1F + g) + 2.4F * dying, 0);
         GateD5Art.beat(p, "v" + g, age * 0.95F + g * 1.3F, 1);
         if (dying > 0.6F + 0.06F * g) {
            p.hide("v" + g);
         }
      }
   }

   // ---------------------------------------------------------------- the Judge

   private static void judge(DeepArt.Pose p, FloorMob mob, int act, float t, float age, float walk, float step, float dying) {
      boolean up = mob.flag(GateD5Judge.UP);
      float leg = sin(step * ROUND * 0.8F) * walk, breath = sin(age * 0.055F), bob = 0.07F * Math.abs(leg), gust = 0.5F + 0.5F * sin(age * 0.055F);
      float peer = Math.floorMod((int)(age / 46), 4) == 1 ? 1 : Math.floorMod((int)(age / 46), 4) == 3 ? -1 : 0;
      float lean = 5 + 4 * walk, turn = 0, side = 2.4F * leg, neck = 2 * breath, head = 0, look = 18 * peer * (1 - walk), tilt = 7 * peer * (1 - walk), jaw = 0, wig = 0, wigY = 0, flare = 0.03F * gust, tail = 0;
      float armR = 0, armRz = 0, foreR = 0, maul = 0, armL = 0, armLz = 0, foreL = 0, page = 0, down = 0;
      switch (act) {
         case FloorMob.WAKE -> {
            if (mob.flag(GateD5Judge.BENCH)) {
               // first there are only crows; then he stands in them
               float in = ramp(t, 30, 44);
               p.size("root", 0.3F + 0.7F * in, 0.05F + 0.95F * in, 0.3F + 0.7F * in);
               if (t < 28) {
                  p.hide("root").hide("body").hide("legL").hide("legR");
               }
               flare += 0.5F * (1 - in);
               float k = hold(t, 34, 42, 42, 46);
               armR = -70 * k + 14 * hold(t, 42, 46, 50, 54);
            } else {
               float k = hold(t, 14, 26, 26, 30);
               armR = -70 * k;
               flare += 0.3F * (1 - ramp(t, 0, 16));
            }
            jaw = 18 * hold(t, 46, 50, 54, 60);
         }
         case FloorMob.REEL -> {
            float k = hold(t, 0, 4, 11, 18);
            lean = -16 * k;
            neck = -14 * k;
            armL = -36 * k;
            wig = 9 * k;
         }
         case GateD5Judge.ORDER -> {
            boolean spent = mob.flag(GateD5Judge.SPENT);
            float wind = hold(t, 0, 15, 18, 22), blow = ramp(t, 18, 22) * (1 - ramp(t, 38, 48));
            armR = -128 * wind - 4 * blow;
            foreR = -14 * wind + 22 * blow;
            maul = -66 * wind + 122 * blow;
            lean = -16 * wind + 40 * blow;
            turn = -14 * wind + 12 * blow;
            neck = 10 * wind - 14 * blow;
            jaw = 24 * hold(t, 18, 22, 26, 32);
            armL = -20 * wind + 16 * blow;
            flare += 0.16F * wind + 0.10F * hold(t, 21, 23, 26, 34);
            if (spent) {
               // out of breath
               neck += 5 * sin(t * 0.5F);
            }
         }
         case GateD5Judge.WINGS -> {
            float w1 = hold(t, 0, 10, 11, 14), a = hold(t, 11, 14, 16, 20), w2 = hold(t, 14, 19, 20, 23), b = hold(t, 20, 23, 26, 36);
            // the left first, from outside in; then the right, maul and all held back
            armLz = 92 * w1 + 48 * a;
            armL = 26 * w1 - 62 * a;
            turn = 26 * w1 - 40 * a - 26 * w2 + 40 * b;
            armRz = -92 * w2 - 48 * b;
            armR = 26 * w2 - 62 * b;
            maul = -50 * (w2 + b);
            lean = 5 + 12 * (a + b);
            jaw = 16 * (a + b);
            flare += 0.12F * (a + b);
         }
         case GateD5Judge.ADJOURN -> {
            float n = mob.flag(GateD5Judge.TWICE) ? 26 : 34, rise = ramp(t, 0, 10) * (1 - ramp(t, n - 7, n - 3)), drop = ramp(t, n - 6, n - 2);
            armLz = (74 + 34 * sin(t * 0.62F)) * rise + 30 * drop;
            armRz = -armLz;
            armR = 10;
            maul = -50;
            lean = -8 * rise + 74 * drop;
            neck = 24 * rise + 12 * drop;
            head = 14 * rise;
            jaw = 20 * rise;
            flare += 0.30F * rise - 0.02F * drop;
            page = 30 * rise + 70 * drop;
         }
         case GateD5Judge.SENTENCE -> {
            // he reads; he looks over his spectacles; the claw comes up; the maul comes down
            float read = hold(t, 0, 6, 11, 15), point = hold(t, 12, 17, 32, 42), lift = hold(t, 26, 35, 36, 40), hit = hold(t, 36, 40, 43, 52);
            foreL = -30 * read;
            neck = 18 * read - 16 * point;
            armL = -36 * point;
            armLz = 14 * point;
            page = 50 * point;
            jaw = 30 * hold(t, 14, 18, 22, 28);
            armR = -56 * lift + 8 * hit;
            maul = -14 * lift;
            lean = 5 - 8 * point + 10 * hit;
            look = 0;
            tilt = 0;
            flare += 0.10F * point;
         }
         case GateD5Judge.QUILLS -> {
            float k = ramp(t, 0, 7) * (1 - ramp(t, 24, 36)), shake = hold(t, 2, 7, 22, 26);
            armLz = 66 * k;
            armRz = -66 * k;
            lean = 26 * k;
            turn = 9 * sin(t * 1.9F) * shake;
            flare += (0.34F + 0.08F * sin(t * 1.9F)) * k;
            jaw = 22 * k;
            maul = -50 * k;
         }
         case GateD5Judge.RISE, GateD5Judge.TURN -> {
            for (int i = 0; i < 3; i++) {
               float at = 24 + 12 * i, lift = hold(t, at - 8, at - 3, at - 3, at), hit = hold(t, at - 1, at, at + 2, at + 5);
               armR += -72 * lift + 12 * hit;
               lean += -9 * lift + 10 * hit;
               jaw += 26 * hit;
            }
            armLz = 78 * ramp(t, 38, 46) * (1 - ramp(t, 54, 60));
            flare += 0.18F * ramp(t, 38, 46) * (1 - ramp(t, 60, 70));
            if (up) {
               armLz = 70 + 30 * sin(t * 0.6F);
               armRz = -armLz;
               armR = 0;
               flare += 0.22F;
            }
            look = 0;
            tilt = 0;
         }
         case GateD5Judge.BLINDED -> {
            // they are all over him, and his wig is over his eyes
            float k = ramp(t, 0, 5) * (1 - ramp(t, 88, 100));
            lean = (18 + 9 * sin(t * 0.31F)) * k;
            side = 9 * sin(t * 0.23F) * k;
            turn = 24 * sin(t * 0.17F) * k;
            armL = (-72 + 40 * sin(t * 0.6F)) * k;
            armLz = (40 + 34 * sin(t * 0.47F)) * k;
            armRz = (-26 - 26 * sin(t * 0.39F)) * k;
            armR = (-20 + 26 * sin(t * 0.43F)) * k;
            maul = -30 * k;
            neck = 14 * sin(t * 0.5F) * k;
            wig = 34 * k;
            wigY = -0.16F * k;
            jaw = (18 + 14 * sin(t * 0.7F)) * k;
            flare += (0.14F + 0.05F * sin(t * 0.8F)) * k;
            look = 0;
         }
         case GateD5Judge.OPEN -> {
            float k = ramp(t, 0, 4);
            look = 0;
            tilt = 0;
            if (mob.flag(GateD5Judge.STUCK)) {
               // his beak is in the ground: he pulls, with both feet
               float pull = sin(t * 0.55F);
               lean = 82 + 4 * pull;
               neck = 34;
               head = 26;
               down = 1.1F;
               armLz = 40 + 22 * sin(t * 0.7F);
               armRz = -40 - 22 * sin(t * 0.7F + 1);
               armR = 40;
               maul = 70;
               wig = 10;
               flare += 0.14F;
               page = 60;
            } else {
               // the maul has jumped back at him
               lean = -18 * k + 6 * sin(t * 0.35F);
               side = 7 * sin(t * 0.3F);
               armR = -96 * k + 40 * ramp(t, 8, 24);
               armRz = -30 * k;
               maul = -70 * k;
               armL = -44 * k;
               neck = 12 * sin(t * 0.4F);
               tilt = 14 * sin(t * 0.33F);
               wig = 14 * k;
               jaw = 22 * k;
            }
         }
         default -> {
         }
      }
      if (up && act == FloorMob.WAKE) {
         armLz = 70 + 30 * sin(t * 0.6F);
         armRz = -armLz;
         flare += 0.22F;
      }
      p.move("body", 0, bob - down, 0).turn("body", lean, turn, side).turn("neck", neck - lean * 0.35F, 0, 0).turn("head", head - lean * 0.15F, look - turn * 0.5F, tilt).turn("jaw", jaw, 0, 0);
      p.turn("wig", wig, wig * 0.7F, wig * 0.5F).move("wig", 0, wigY, 0.02F * wig).move("specs", 0, -0.004F * wig, 0);
      float legs = up ? 30 : act == GateD5Judge.OPEN && mob.flag(GateD5Judge.STUCK) ? -14 : 0;
      p.turn("legL", 30 * leg + legs, 0, 0).turn("legR", -30 * leg + legs, 0, 0);
      p.turn("armR", armR - lean * 0.6F, 0, armRz).turn("foreR", foreR, 0, 0).turn("maul", maul - (armR + lean * 0.4F + foreR), 0, 0);
      p.turn("armL", armL - lean * 0.4F + 6 * leg, 0, armLz).turn("foreL", foreL, 0, 0);
      // the robe: every row a little later than the one above it, and the wind in all of them
      for (int r = 0; r < 8; r++) {
         float w = flare * (0.4F + 0.12F * r), late = age * 0.09F - r * 0.45F;
         p.size("row" + r, 1 + w, 1 - 0.35F * w, 1 + w).turn("row" + r, -1.2F * r * walk + 1.2F * sin(late), 0, -(0.8F + 1.6F * gust) * 0.35F * r * 0.5F + 0.8F * sin(late + 1));
      }
      tail = Math.clamp((Math.abs(armL) + Math.abs(armLz)) / 50 + (up ? 1 : 0) + Math.max(0, -lean) / 18, 0, 1);
      // the page trails and lifts
      p.turn("page", -(armL + foreL - lean * 0.4F) - lean + page, 0, -armLz * 0.8F);
      for (int i = 0; i < 7; i++) {
         float w = sin(age * 0.11F - i * 0.7F);
         p.turn("page" + i, (i == 0 ? 0 : 3.4F * w) + (i > 3 ? 1.6F * w - 5 * walk : 0) + (up ? -9 : 0) + (i == 4 ? 30 * tail : i == 5 ? 34 * tail : 0), 0, 2 * sin(age * 0.07F - i * 0.5F));
      }
      if (dying > 0) {
         dies(p, dying);
      }
   }

   /** The robe opens from the bottom, row after row, and there is nobody in it. The wig is a thing of its own by then. */
   private static void dies(DeepArt.Pose p, float dying) {
      float k = ramp(dying, 0, 0.18F);
      p.turn("body", -10 * k, 0, 0).turn("neck", -16 * k, 0, 0).turn("jaw", 34 * k, 0, 0).turn("armR", -20 * k, 0, -44 * k).turn("armL", -20 * k, 0, 44 * k);
      if (dying > 0.06F) {
         p.hide("maul");
      }
      for (int r = 0; r < 8; r++) {
         float at = 0.10F + 0.035F * (7 - r), o = ramp(dying, at, at + 0.12F);
         p.size("row" + r, 1 + 1.3F * o, 1, 1 + 1.3F * o).move("row" + r, 0, 0.9F * o, 0);
         if (o > 0.97F) {
            p.hide("row" + r);
         }
      }
      if (dying > 0.24F) {
         p.hide("legL").hide("legR").hide("page");
      }
      if (dying > 0.29F) {
         p.hide("root").hide("body");
      }
   }
}
