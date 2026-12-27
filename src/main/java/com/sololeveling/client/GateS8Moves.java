package com.sololeveling.client;

import static com.sololeveling.client.DeepArt.hold;
import static com.sololeveling.client.DeepArt.ramp;

import com.sololeveling.FloorMob;
import com.sololeveling.GateLord;
import com.sololeveling.GateS8;
import com.sololeveling.GateS8Folk;
import com.sololeveling.GateS8Folk.Casement;
import com.sololeveling.GateS8Folk.Doorbearer;
import com.sololeveling.GateS8Folk.Draught;
import com.sololeveling.GateS8Folk.Hasp;
import com.sololeveling.GateS8Folk.Knocker;
import com.sololeveling.GateS8Folk.Portcullis;
import com.sololeveling.GateS8Ostiary;
import org.joml.Matrix3f;
import org.joml.Vector3f;

/** How those move who live where gates go. A turn above 0 round x bends forward; an arm is raised forward by one below 0. */
final class GateS8Moves {
   private GateS8Moves() {
   }

   private static float sin(float x) {
      return (float)Math.sin(x);
   }

   static void pose(FloorMob mob, String shape, DeepArt.Pose p, float age, int act, float t, float walk, float step, float dying) {
      float seed = mob.getId() * 1.7F;
      switch (shape) {
         case "hasp" -> hasp(p, act, t, age + seed, walk, step, dying);
         case "draught" -> draught(p, act, t, age + seed, walk, step, dying, mob.flag(Draught.FLAT));
         case "doorbearer" -> doorbearer(p, act, t, age + seed, walk, step, dying, mob.flag(Doorbearer.AJAR));
         case "casement" -> casement(p, act, t, age + seed, walk, step, dying);
         case "portcullis" -> portcullis(p, act, t, age + seed, walk, step, dying, mob.flag(Portcullis.RUNS));
         case "knocker" -> knocker(p, act, t, age + seed, walk, step, dying);
         case "ostiary" -> ostiary(p, mob, act, t, age, walk, step, dying);
         default -> {
         }
      }
   }

   /** Falls to pieces, then is gone. */
   private static void gone(DeepArt.Pose p, float dying) {
      float l = 1 - ramp(dying, 0.72F, 1);
      p.size("root", l + 0.02F, l + 0.02F, l + 0.02F);
   }

   // ---------------------------------------------------------------- the Hasp

   private static void hasp(DeepArt.Pose p, int act, float t, float age, float walk, float step, float dying) {
      float leg = sin(step * 1.7F) * walk, jaw = 3 + 7 * Math.max(0, sin(age * 0.4F)) * Math.max(0, sin(age * 0.07F)), body = 0, y = 0, side = 3 * sin(step * 0.85F) * walk, spread = 0;
      switch (act) {
         case FloorMob.SLEEP -> {
            y = -0.28F;
            spread = 34;
            jaw = 0;
         }
         case FloorMob.WAKE -> {
            float k = 1 - ramp(t, 2, 9);
            y = -0.28F * k;
            spread = 34 * k;
            jaw = 40 * hold(t, 6, 9, 11, 14);
         }
         case FloorMob.REEL -> {
            body = -22 * hold(t, 0, 3, 10, 16);
            jaw = 30;
         }
         case Hasp.CLAMP -> {
            float k = hold(t, 0, 10, 13, 15), fly = hold(t, 14, 15, 21, 26), shut = ramp(t, 18, 20);
            y = -0.2F * k;
            spread = 22 * k - 26 * fly;
            body = 10 * k - 20 * fly;
            jaw = 74 * Math.max(k, fly * (1 - shut));
         }
         case Hasp.SNAP -> {
            float k = hold(t, 1, 9, 11, 12);
            jaw = 62 * k;
            body = -16 * k + 14 * hold(t, 11, 13, 15, 24);
         }
         case GateS8Folk.OPEN -> {
            float k = ramp(t, 0, 5);
            side = 176 * k;
            y = 0.62F * k;
            spread = 16 * sin(t * 0.8F);
            jaw = 20 + 16 * sin(t * 0.5F);
         }
         default -> {
         }
      }
      if (dying > 0) {
         // the shackle springs open, and it drops
         float k = ramp(dying, 0, 0.3F);
         jaw = 128 * k;
         y = -0.3F * k;
         spread = 40 * k;
         side = 24 * k;
         gone(p, dying);
      }
      p.move("body", 0, y + 0.05F * Math.abs(leg), 0).turn("body", body, 0, side).turn("jaw", -jaw, 0, 0);
      for (int i = 0; i < 4; i++) {
         float d = i % 2 == 0 ? -1 : 1, beat = (i == 0 || i == 3 ? 1 : -1) * 30 * leg;
         p.turn("leg" + i, beat, 0, d * spread);
      }
   }

   // ---------------------------------------------------------------- the Draught

   private static void draught(DeepArt.Pose p, int act, float t, float age, float walk, float step, float dying, boolean flat) {
      float y = 0.12F + 0.06F * sin(age * 0.09F), lean = 6 + 12 * walk, armL = -14 + 6 * sin(age * 0.07F), armR = -14 - 6 * sin(age * 0.08F), out = 8, squash = 1, wide = 1, turn = 0, blow = 1;
      switch (act) {
         case FloorMob.SLEEP -> {
            squash = 0.32F;
            y = 0;
            blow = 0.4F;
         }
         case FloorMob.WAKE -> {
            float k = ramp(t, 2, 16);
            squash = 0.32F + 0.68F * k;
            y *= k;
            armL = armR = -14 - 80 * hold(t, 8, 13, 15, 18);
         }
         case FloorMob.REEL -> lean = -26 * hold(t, 0, 3, 11, 18);
         case Draught.UNDER -> {
            float down = ramp(t, 1, 8), up = ramp(t, 26, 32), k = down * (1 - up);
            squash = 1 - 0.95F * k;
            wide = 1 + 1.1F * k;
            y = -0.02F * k + y * (1 - k);
            if (t >= 27) {
               float raise = hold(t, 28, 38, 40, 42), cut = hold(t, 40, 43, 48, 60);
               armL = armR = -14 - 140 * raise - 30 * cut;
               out = 8 + 26 * raise - 14 * cut;
               lean = -10 * raise + 26 * cut;
               y += 0.3F * raise;
            }
         }
         case Draught.RAKE -> {
            float a = hold(t, 1, 9, 11, 12), b = hold(t, 13, 17, 18, 19), ca = hold(t, 11, 13, 15, 18), cb = hold(t, 18, 20, 22, 30);
            armR = -14 - 100 * a - 40 * ca;
            armL = -14 - 100 * b - 40 * cb;
            turn = -30 * a + 34 * ca + 34 * b - 34 * cb;
            lean = 6 + 14 * (ca + cb);
         }
         case GateS8Folk.OPEN -> {
            float k = ramp(t, 0, 6);
            lean = 44 * k + 4 * sin(t * 0.4F);
            armL = armR = -30 * k;
            y = -0.15F * k;
         }
         default -> {
         }
      }
      if (flat) {
         p.hide("head");
      }
      if (dying > 0) {
         float k = ramp(dying, 0, 0.9F);
         squash = 1 - 0.9F * k;
         wide = 1 + 0.6F * k;
         blow = 3;
         gone(p, dying);
      }
      p.move("root", 0, y, 0).size("root", wide, squash, wide).turn("body", lean, turn, 3 * sin(age * 0.06F));
      p.turn("head", -lean * 0.6F, 14 * sin(age * 0.05F) * (1 - walk), 5 * sin(age * 0.04F));
      p.turn("armL", armL, 0, out).turn("armR", armR, 0, -out);
      for (int i = 0; i < 7; i++) {
         p.turn("rag" + i, blow * (6 * sin(age * 0.16F + i * 1.1F) + 20 * walk), 0, blow * 4 * sin(age * 0.11F + i * 1.9F));
      }
   }

   // ---------------------------------------------------------------- the Doorbearer

   private static void doorbearer(DeepArt.Pose p, int act, float t, float age, float walk, float step, float dying, boolean ajar) {
      float leg = sin(step * 0.9F) * walk, breath = sin(age * 0.06F), body = 8 + 2 * breath, turn = 0, y = 0, z = 0, dy = 0.02F * breath, dturn = 0, leaf = 0, head = -4 - body * 0.4F, reach = 0, arms = 0, lz = 0;
      switch (act) {
         case FloorMob.SLEEP -> {
            // sat down behind it, as at a station
            y = -0.34F;
            body = 16;
            head = 18;
            dy = 0.30F;
         }
         case FloorMob.WAKE -> {
            float k = 1 - ramp(t, 4, 20);
            y = -0.34F * k;
            body = 8 + 8 * k;
            head = -7 + 25 * k;
            dy = 0.30F * k;
            leaf = 16 * hold(t, 10, 14, 17, 22);
         }
         case FloorMob.REEL -> {
            body = 8 - 24 * hold(t, 0, 4, 11, 18);
            arms = -10;
         }
         case Doorbearer.SHOVE -> {
            float back = hold(t, 0, 14, 18, 20), go = hold(t, 18, 20, 26, 40);
            body = 8 - 14 * back + 18 * go;
            z = -0.25F * back + 0.4F * go;
            lz = -0.15F * back + 0.55F * go;
            dturn = -8 * back + 12 * go;
            arms = 8 * back - 12 * go;
         }
         case Doorbearer.COMEIN -> {
            float shake = t < 18 ? 3.5F * sin(t * 1.7F) * ramp(t, 1, 14) : 0, open = ramp(t, 17, 20) * (1 - ramp(t, 66, 70));
            leaf = 118 * open + Math.max(0, shake) * 2;
            dturn = shake;
            body = 8 - 10 * open;
            reach = hold(t, 19, 24, 28, 40);
            head = -14 + 20 * open;
         }
         case GateS8Folk.OPEN -> {
            float k = ramp(t, 0, 7);
            body = 34 * k;
            head = 18 * k;
            dy = -0.12F * k;
            dturn = -42 * k + 4 * sin(t * 0.3F);
            leaf = 60 * k;
            y = -0.2F * k;
         }
         default -> {
         }
      }
      if (ajar && act != Doorbearer.COMEIN) {
         leaf = 118;
      }
      if (dying > 0) {
         // they set it down, go in, and shut it behind them
         float k = ramp(dying, 0, 0.3F), in = ramp(dying, 0.3F, 0.62F);
         dy = -0.12F * k;
         leaf = 110 * k * (1 - ramp(dying, 0.6F, 0.72F));
         body = 8 * (1 - k);
         gone(p, dying);
         if (in > 0) {
            float s = 1 - 0.98F * in;
            for (String b : new String[] {"legL", "legR", "pack", "head", "armL", "armR"}) {
               p.size(b, s, s, s);
            }
            // the coat goes with them; the door keeps its size and its place
            float back = 1 / s - 1;
            p.size("body", s, s, s).size("door", 1 / s, 1 / s, 1 / s).move("door", 0, (0.4375F + dy) * back, 0.8125F * back);
         }
      }
      p.move("hips", 0, y + 0.05F * Math.abs(leg), z).turn("body", body, turn, 2 * leg);
      p.turn("head", head, 10 * sin(age * 0.03F) * (1 - walk), 0).turn("pack", 3 * breath + 5 * Math.abs(leg), 0, 4 * leg);
      p.turn("legL", 30 * leg - (y < -0.2F ? 60 : 0), 0, 0).turn("legR", -30 * leg - (y < -0.2F ? 60 : 0), 0, 0).turn("shinL", 18 * Math.max(0, -leg) + (y < -0.2F ? 70 : 0), 0, 0).turn("shinR", 18 * Math.max(0, leg) + (y < -0.2F ? 70 : 0), 0, 0);
      p.turn("armL", arms, 0, 0).turn("armR", arms, 0, 0);
      // the door is held upright whatever the back does
      p.move("door", 0, dy, lz).turn("door", -body + dturn * 0.4F, dturn * 0.3F, 1.5F * leg).turn("leaf", 0, -leaf, 0);
      if (reach < 0.02F) {
         p.hide("reach");
      } else {
         // carved lying back behind the door: it comes out as far as it is long
         p.move("reach", 0, 0, 6.6F * reach).size("reach", 0.7F + 0.5F * reach, 0.7F + 0.5F * reach, 1.3F * reach + 0.05F);
      }
      if (leaf < 1) {
         p.hide("within");
      }
   }

   // ---------------------------------------------------------------- the Casement

   private static void casement(DeepArt.Pose p, int act, float t, float age, float walk, float step, float dying) {
      float leg = sin(step * 1.1F) * walk, open = 22 + 5 * sin(age * 0.07F), body = 0, y = 0, look = 0.12F * sin(age * 0.05F), lean = 3 * sin(age * 0.05F), eye = 1;
      switch (act) {
         case FloorMob.SLEEP -> {
            open = 0;
            y = -0.3F;
         }
         case FloorMob.WAKE -> {
            float k = ramp(t, 3, 14);
            open = 22 * k + 60 * hold(t, 10, 15, 17, 22);
            y = -0.3F * (1 - k);
         }
         case FloorMob.REEL -> {
            body = -20 * hold(t, 0, 3, 11, 18);
            open = 70;
         }
         case Casement.LOOK -> {
            float k = ramp(t, 1, 12);
            open = 22 + 118 * k * (1 - ramp(t, 36, 48));
            eye = 1 + 0.9F * hold(t, 6, 24, 27, 34);
            body = -8 * hold(t, 8, 24, 26, 28) + 6 * hold(t, 26, 28, 30, 40);
            look = 0;
         }
         case Casement.ELSEWHERE -> {
            // its own shutters close; it looks out of another
            open = 22 * (1 - ramp(t, 1, 7) * (1 - ramp(t, 44, 56)));
            body = 10 * hold(t, 2, 8, 40, 52);
         }
         case Casement.SHUT -> {
            float k = hold(t, 1, 10, 12, 14);
            open = 22 + 130 * k - 22 * hold(t, 12, 14, 20, 30);
            body = -12 * k + 14 * hold(t, 12, 15, 18, 28);
         }
         case GateS8Folk.OPEN -> {
            float k = ramp(t, 0, 6);
            open = 150;
            lean = 24 * k + 5 * sin(t * 0.35F);
            y = -0.25F * k;
         }
         default -> {
         }
      }
      if (dying > 0) {
         float k = ramp(dying, 0, 0.45F);
         body = 84 * k;
         open = 160 * k;
         y = -0.6F * k;
         p.hide("light").hide("eye");
         gone(p, dying);
      }
      p.move("hips", 0, y + 0.06F * Math.abs(leg), 0).turn("body", body, 0, lean + 4 * leg);
      p.turn("legL", 30 * leg, 0, 0).turn("legR", -30 * leg, 0, 0).turn("shinL", 26 * Math.max(0, -leg) - 60 * y, 0, 0).turn("shinR", 26 * Math.max(0, leg) - 60 * y, 0, 0);
      p.turn("shutL", 0, open, 0).turn("shutR", 0, -open, 0).move("eye", look, 0.1F * sin(age * 0.031F), 0).size("eye", eye, eye * (sin(age * 0.05F) > 0.985F ? 0.1F : 1), 1);
   }

   // ---------------------------------------------------------------- the Portcullis

   private static void portcullis(DeepArt.Pose p, int act, float t, float age, float walk, float step, float dying, boolean runs) {
      float gait = step * (runs ? 0.9F : 0.7F), leg = sin(gait) * walk, breath = sin(age * 0.06F), body = 0, house = 2 * breath, y = 0, grille = 0.06F * breath, turn = 0, side = 0, paw = 0, fold = 0;
      switch (act) {
         case FloorMob.SLEEP -> {
            y = -0.62F;
            fold = 1;
            house = 10;
         }
         case FloorMob.WAKE -> {
            float k = 1 - ramp(t, 4, 24);
            y = -0.62F * k;
            fold = k;
            house = 10 * k - 16 * hold(t, 20, 26, 30, 36);
            grille = 0.8F * hold(t, 22, 28, 31, 33);
         }
         case FloorMob.REEL -> body = -10 * hold(t, 0, 4, 11, 18);
         case Portcullis.CHARGE -> {
            if (runs) {
               leg = sin(t * 0.8F);
               body = 4 + 5 * sin(t * 0.8F);
               house = 16;
            } else {
               float k = ramp(t, 2, 20);
               house = 22 * k;
               body = 5 * k;
               y = -0.12F * k;
               paw = 40 * Math.max(0, sin(t * 0.55F)) * k;
            }
         }
         case Portcullis.DROP -> {
            float up = hold(t, 2, 18, 23, 26), hit = ramp(t, 24, 26);
            body = -26 * up;
            y = 0.35F * up;
            grille = 1.15F * up * (1 - hit) - 0.45F * hit;
            house = -6 * up + 6 * hit;
         }
         case Portcullis.HOOK -> {
            float a = hold(t, 0, 12, 15, 17), b = hold(t, 14, 17, 20, 32);
            turn = 34 * a - 38 * b;
            house = 16 * a - 20 * b;
            side = -8 * a + 10 * b;
         }
         case GateS8Folk.OPEN -> {
            float k = ramp(t, 0, 5);
            grille = -0.45F * k;
            y = -0.35F * k;
            fold = 0.5F * k;
            house = 14 * k + 3 * sin(t * 0.35F);
            turn = 5 * sin(t * 0.3F) * k;
         }
         default -> {
         }
      }
      if (dying > 0) {
         float k = ramp(dying, 0, 0.4F);
         y = -1.05F * k;
         fold = k;
         side = 16 * k;
         house = 26 * k;
         grille = -0.5F * k;
         gone(p, dying);
      }
      p.move("body", 0, y + 0.07F * Math.abs(leg), 0).turn("body", body, 0, side + 2 * leg).turn("house", house, turn, 0).move("grille", 0, grille, 0).turn("tail", 10 * walk + 6 * breath, 14 * sin(age * 0.05F), 0);
      for (int i = 0; i < 4; i++) {
         float d = i == 0 || i == 3 ? 1 : -1, beat = 32 * d * leg - (i == 0 ? paw : 0) - body;
         boolean fore = i < 2;
         p.turn("leg" + i, beat - (fore ? 70 : 58) * fold, 0, (i % 2 == 0 ? -10 : 10) * fold).turn("shank" + i, 22 * Math.max(0, -d * leg) + (i == 0 ? paw * 1.2F : 0) + (fore ? 120 : 104) * fold, 0, 0);
      }
   }

   // ---------------------------------------------------------------- the Knocker

   private static void knocker(DeepArt.Pose p, int act, float t, float age, float walk, float step, float dying) {
      float leg = sin(step * 0.75F) * walk, breath = sin(age * 0.05F), body = 2 * breath, turn = 0, ring = 5 * breath + 12 * leg, armL = 0, armR = 0, spread = 4, y = 0, side = 5 * leg, jaw = 0, hatch = 0;
      switch (act) {
         case FloorMob.SLEEP -> {
            // a door that leans, and nobody would think anything of it
            y = -1.0F;
            body = -6;
            ring = 6;
         }
         case FloorMob.WAKE -> {
            float k = 1 - ramp(t, 6, 26);
            y = -1.0F * k;
            body = -6 * k;
            ring = -60 * hold(t, 18, 26, 28, 30);
            jaw = 0.3F * hold(t, 24, 30, 34, 40);
         }
         case FloorMob.REEL -> body = -16 * hold(t, 0, 4, 11, 18);
         case Knocker.KNOCKS -> {
            float a = hold(t, 4, 14, 16, 18), b = hold(t, 20, 30, 32, 34), c = hold(t, 38, 54, 56, 58), ha = hold(t, 16, 18, 19, 23), hb = hold(t, 32, 34, 35, 39), hc = hold(t, 56, 58, 62, 70);
            ring = -70 * a - 80 * b - 118 * c;
            body = -8 * a - 9 * b - 18 * c + 6 * (ha + hb) + 16 * hc;
            y = 0.25F * c - 0.12F * hc;
            armL = armR = -20 * c + 16 * hc;
            spread = 4 + 26 * c;
         }
         case Knocker.COMEIN -> {
            hatch = 112 * hold(t, 6, 14, 30, 42);
            body = -5 * hold(t, 4, 10, 32, 42);
            jaw = 0.25F * hold(t, 4, 8, 14, 20);
         }
         case Knocker.CLAP -> {
            float a = hold(t, 1, 12, 14, 16), b = hold(t, 14, 16, 20, 32);
            armL = armR = -46 * a - 62 * b;
            spread = 4 + 66 * a - 26 * b;
            body = -8 * a + 12 * b;
         }
         case GateS8Folk.OPEN -> {
            float k = ramp(t, 0, 6);
            body = 20 * k + 3 * sin(t * 0.3F);
            ring = -20 * k + 16 * sin(t * 0.4F);
            jaw = 0.3F * k;
            y = -0.2F * k;
            armL = armR = -20 * k;
         }
         default -> {
         }
      }
      if (dying > 0) {
         // face down, as a door falls that is kicked in
         float k = ramp(dying, 0.08F, 0.38F);
         body = 84 * k * k;
         y = -0.7F * k;
         ring = -30 * k;
         gone(p, dying);
      }
      p.move("hips", 0, y + 0.05F * Math.abs(leg), 0).turn("body", body, turn, side).turn("ring", ring - body * 0.6F, 0, 3 * leg).move("jaw", 0, -jaw, 0).turn("hatch", 0, -hatch, 0);
      p.turn("armL", armL - 14 * leg, 0, spread).turn("armR", armR + 14 * leg, 0, -spread).turn("legL", 24 * leg, 0, 0).turn("legR", -24 * leg, 0, 0);
   }

   // ---------------------------------------------------------------- the Ostiary

   /** Points the key where it is to point, whatever the arm does: {@code aimed} is how far its bit is lifted from straight down (below 0 forward), then turned about itself; lifted by {@code up}, and pushed on towards its bit by {@code out}. */
   private static void key(DeepArt.Pose p, float lean, float spin, float yoke, float arm, float side, float fore, float aimed, float turned, float tilted, float up, float out) {
      float rad = (float)Math.PI / 180;
      Matrix3f held = new Matrix3f().rotateY(spin * rad).rotateX(lean * rad).rotateZ(yoke * rad).rotateX(arm * rad).rotateZ(side * rad).rotateX(fore * rad).transpose();
      Matrix3f to = new Matrix3f().rotateY(spin * rad).rotateX(aimed * rad).rotateZ(tilted * rad).rotateY(turned * rad);
      Vector3f way = held.transform(to.transform(new Vector3f(0, -out, 0)).add(0, up, 0));
      Matrix3f m = held.mul(to);
      double x = -Math.asin(Math.clamp(m.m21, -1, 1)), y = Math.atan2(m.m20, m.m22), z = Math.atan2(m.m01, m.m11);
      p.move("key", way.x, way.y, way.z).turn("key", (float)Math.toDegrees(x), (float)Math.toDegrees(y), (float)Math.toDegrees(z));
   }

   private static void ostiary(DeepArt.Pose p, FloorMob mob, int act, float t, float age, float walk, float step, float dying) {
      float leg = sin(step * 0.42F) * walk, breath = sin(age * 0.045F), bob = 0.10F * Math.abs(leg);
      float root = 0, hipY = 0, lean = 1.2F * breath + 5 * walk, turn = 0, spin = 0, yoke = 0, tilt = 1.5F * leg, head = -1.2F * breath, headSide = 3 * sin(age * 0.021F);
      float armR = -6, armRz = 4, foreR = -4, armL = -6 + 6 * leg, armLz = 5, foreL = -14, keyX = 10, keyY = 0, keyZ = 0, keyUp = 0.35F * walk, keyOut = 0, thin = 1, aimed = Float.NaN;
      int form = Math.max(1, mob.form());
      float wide = form >= 2 ? 1 : 0, flap = 2.5F * sin(age * 0.05F), droop = 0;
      boolean dark = false;
      switch (act) {
         case FloorMob.SLEEP -> {
            root = -8.2F;
            dark = true;
         }
         case FloorMob.WAKE -> {
            float up = ramp(t, 4, 78);
            root = -8.2F * (1 - up);
            wide = 0.8F * hold(t, 80, 88, 92, 100);
            dark = t < 82;
            droop = 1 - ramp(t, 76, 88);
            armR = -6 - 20 * hold(t, 80, 86, 92, 100);
            keyUp = 0.8F * hold(t, 80, 86, 90, 94);
         }
         case FloorMob.REEL -> {
            lean = -12 * hold(t, 0, 4, 12, 20);
            headSide = 14;
         }
         case GateLord.TURN -> {
            float bend = hold(t, 0, 10, 24, 34), out = hold(t, 26, 40, 60, 72);
            lean = 20 * bend - 12 * out;
            head = 14 * bend - 12 * out;
            armL = armR = -20 * bend - 26 * out;
            armLz = 5 + 64 * out;
            armRz = 4 + 40 * out;
            keyX = 26 * out + 20 * bend;
            wide = form == 2 ? ramp(t, 24, 42) + 0.35F * hold(t, 36, 44, 56, 70) : 1 + 0.4F * out - 0.7F * bend;
         }
         case GateS8Ostiary.SWEEP -> {
            // from his right to his left, low; then back
            float wind = hold(t, 0, 18, 20, 22), go = ramp(t, 19, 24), windB = hold(t, 27, 38, 40, 42), back = ramp(t, 39, 44), rest = ramp(t, 52, 67), on = ramp(t, 3, 16) * (1 - rest);
            spin = (-62 * ramp(t, 2, 18) + 130 * go + 8 * windB - 138 * back) * (1 - rest);
            lean = 16 * on;
            armR = -6 - 46 * on;
            armRz = 4 + 14 * on;
            foreR = -4 - 8 * on;
            aimed = -56 * on;
            keyOut = 2.6F * on;
            keyUp = 0.3F * wind;
            armL = -6 - 30 * on;
            armLz = 5 + 40 * on;
         }
         case GateS8Ostiary.REAP -> {
            float on = ramp(t, 2, 14), go = ramp(t, 18, 30);
            spin = -70 * ramp(t, 2, 18) + 430 * go;
            lean = 14 * on;
            armR = -6 - 50 * on;
            armRz = 4 + 20 * on;
            aimed = -56 * on;
            keyOut = 2.6F * on;
            armLz = 5 + 60 * on;
            wide = Math.max(wide, 0.8F * go);
         }
         case GateS8Ostiary.LOCK -> {
            float up = hold(t, 1, 20, 25, 28), down = ramp(t, 25, 28);
            armR = -6 - 120 * up - 62 * down;
            foreR = -4 - 20 * up;
            armL = -6 - 70 * up - 58 * down;
            armLz = 5 + 34 * up - 24 * down;
            lean = -10 * up + 24 * down;
            aimed = -30 * down;
            keyUp = 0.6F * up;
            keyOut = 2.3F * down;
            keyY = 90 * ramp(t, 36, 41);
            head = 14 * down;
         }
         case GateS8Ostiary.JAWS -> {
            float out = hold(t, 1, 14, 23, 28), clap = hold(t, 24, 28, 34, 48);
            armL = -70 * out - 84 * clap;
            armR = -70 * out - 84 * clap;
            armLz = 5 + 56 * out - 20 * clap;
            armRz = 4 + 56 * out - 20 * clap;
            keyX = 10 + 70 * out + 84 * clap;
            lean = 10 * clap - 4 * out;
            wide = wide + 0.35F * out - 0.45F * clap;
         }
         case GateS8Ostiary.THROUGH -> {
            float in = ramp(t, 3, 14) * (1 - ramp(t, 36, 42)), aim = ramp(t, 37, 45) * (1 - ramp(t, 64, 82)), go = hold(t, 47, 50, 58, 76), back = hold(t, 38, 45, 47, 50);
            thin = 1 - 0.97F * in;
            root = 2.2F * in;
            armR = -6 - 52 * aim - 26 * go + 16 * back;
            aimed = -70 * aim;
            keyOut = 1.2F * aim + 3.2F * go - 1.6F * back;
            spin = -26 * back + 20 * go;
            lean = 6 * aim + 14 * go;
            wide *= 1 - 0.8F * aim;
            armL = -6 + 26 * go;
         }
         case GateS8Ostiary.TURNKEY -> {
            float up = hold(t, 2, 22, 62, 80), click = ramp(t, 30, 35);
            armR = -6 - 146 * up;
            armRz = 4 + 10 * up;
            foreR = -4 + 2 * up;
            aimed = -4 * up;
            keyY = 90 * click;
            keyUp = 0.6F * up;
            head = -16 * up;
            lean = -5 * up;
            wide = Math.max(wide, wide + 0.3F * hold(t, 28, 36, 50, 74));
            armL = -6 - 20 * up;
            armLz = 5 + 24 * up;
         }
         case GateS8Ostiary.OPEN -> {
            float end = 1 - ramp(t, 200, 220), k = ramp(t, 0, 7) * end;
            droop = 0.8F * k;
            if (mob.flag(GateS8Ostiary.STUCK)) {
               // it sits in the floor and does not come out
               float pull = sin(t * 0.55F);
               armR = -62 + 6 * pull;
               armL = -64 - 6 * pull;
               armLz = -18;
               lean = 20 - 8 * pull;
               aimed = -30 + 2 * pull;
               keyOut = 2.3F - 0.1F * pull;
               keyY = 90;
               head = 12;
            } else if (mob.flag(GateS8Ostiary.JAMMED)) {
               // it has turned back in his hand, and he looks at it
               armR = -6 - 66 * k;
               foreR = -4 - 40 * k;
               armRz = 4 - 14 * k;
               aimed = 0;
               keyZ = 24 * k;
               keyY = -90 * ramp(t, 0, 4);
               head = 22 * k;
               lean = 8 * k;
               headSide = -8 * k;
            } else if (mob.flag(GateS8Ostiary.FELLED)) {
               // the lintel has come down on one side
               hipY = -2.3F * k;
               lean = 30 * k;
               yoke = -15 * k;
               head = 22 * k;
               headSide = 14 * k + 3 * sin(t * 0.2F);
               armL = -44 * k;
               armR = -34 * k;
               keyX = 10 + 56 * k;
               keyUp = 1.6F * k;
               p.size("legL", 1, 1 - 0.3F * k, 1).size("legR", 1, 1 - 0.3F * k, 1);
            } else {
               lean = 17 * k + 1.6F * sin(t * 0.12F);
               head = 20 * k;
               headSide = 8 * sin(t * 0.09F);
               armL = -22 * k;
               armR = -18 * k;
               keyX = 30 * k;
            }
         }
         default -> {
         }
      }
      if (mob.flag(GateS8Ostiary.STILL) && act == FloorMob.REST) {
         // as a scarecrow stands: arms along the beam
         armLz = 84;
         armRz = 78;
         armL = armR = foreL = foreR = 0;
         keyX = 0;
         keyZ = 0;
         lean = 0;
         breath = flap = leg = bob = 0;
         headSide = 11;
         droop = 0.7F;
      }
      if (mob.flag(GateS8Ostiary.GONE)) {
         for (String b : new String[] {"root", "hips", "body", "yoke", "head"}) {
            p.hide(b);
         }
         p.size("root", 0.01F, 0.01F, 0.01F);
         return;
      }
      if (dying > 0) {
         // he looks at the key; he turns it round; he puts it into his own face, and turns it
         float d = dying * 76, look = ramp(d, 4, 18), turned = ramp(d, 22, 34), in = ramp(d, 36, 46), fall = ramp(d, 60, 75);
         droop = ramp(d, 0, 14);
         wide = 0.2F;
         lean = 6 * look * (1 - in);
         head = 16 * look * (1 - in) - 4 * in;
         headSide = 0;
         armR = -6 - 74 * look - 45 * turned;
         foreR = -4 - 14 * look + 18 * turned;
         armRz = 4 - 16 * look - 32 * turned;
         armL = -6 - 20 * look;
         armLz = 5 + 12 * look;
         // from upright before him to level, its bit towards his face
         aimed = 90 * turned;
         keyY = 90 * ramp(d, 50, 56);
         keyOut = -1.2F * look - 2.2F * turned + 1.6F * in;
         keyUp = 0.3F * look;
         root = -7.56F * fall;
         dark = d > 57;
         walk = leg = bob = 0;
         if (d > 72) {
            p.hide("key");
         }
      }
      p.move("root", 0, root, 0);
      if (thin < 1) {
         p.size("root", thin, 1 - 0.35F * (1 - thin), thin);
      }
      p.move("hips", 0, hipY + bob, 0).turn("hips", 0, spin * 0.55F, 0).turn("body", lean, spin * 0.45F, 0).turn("yoke", 0, turn, yoke + tilt).turn("head", head, 0, headSide);
      p.turn("legL", 13 * leg, 0, 0).turn("legR", -13 * leg, 0, 0);
      for (int d = -1; d <= 1; d += 2) {
         String q = d > 0 ? "L" : "R";
         float s = d * leg;
         p.turn("front" + q, -9 * Math.max(0, s) - 3 - 1.5F * breath, 0, 1.5F * d * sin(age * 0.05F)).turn("skirt" + q, 4 * s, 0, d * (1.5F + 1.5F * sin(age * 0.06F + d) + 3 * walk));
         p.turn("stole" + q, -lean * 0.8F - 5 * walk + 2 * sin(age * 0.07F + d), 0, 0);
         for (int i = 0; i < 5; i++) {
            float shut = 5 + 5.5F * i, open = 30 + 21 * i, z = shut + (open - shut) * wide;
            z = z * (1 - droop) + (3 + 3 * i) * droop + flap * (0.4F + 0.2F * i) * (d > 0 ? 1 : 0.9F);
            p.turn("wing" + q + i, lean * -0.5F * (1 - wide * 0.6F) + 7 * wide - 3 * walk, d * (6 + 3 * i) * wide, d * z);
         }
      }
      p.turn("train", 4 + 9 * walk + 1.5F * breath, 0, 2 * leg);
      p.turn("armR", armR, 0, -armRz).turn("foreR", foreR, 0, 0).turn("armL", armL, 0, armLz).turn("foreL", foreL, 0, 0).turn("handL", -foreL - armL * 0.6F, 0, -armLz * 0.7F);
      key(p, lean, spin * 0.45F, yoke + tilt, armR, -armRz, foreR, Float.isNaN(aimed) ? lean + armR + foreR + keyX : aimed, keyY, keyZ, keyUp, keyOut);
      p.turn("keys", -armL * 0.4F + 7 * leg, 0, 5 * sin(age * 0.09F));
      int face = FloorArt.mood() >= GateS8.RULES ? FloorArt.mood() - GateS8.RULES : 8;
      for (int k = 0; k <= 8; k++) {
         if (dark || k != Math.min(8, face)) {
            p.hide("face" + k);
         }
      }
      if (!dark) {
         p.hide("dark");
      }
      p.size("eye", 1 + 0.05F * breath, 1 + 0.05F * breath, 1);
   }
}
