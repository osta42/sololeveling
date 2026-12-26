package com.sololeveling.client;

import static com.sololeveling.client.FloorArt.hold;
import static com.sololeveling.client.FloorArt.ramp;
import static com.sololeveling.client.FloorArt.sin;

import com.sololeveling.FloorMob;
import com.sololeveling.GateE5Hung;
import com.sololeveling.GateE5Mother;
import com.sololeveling.GateLord;
import java.util.HashMap;
import java.util.Map;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** Every stance of the players and of Mother Strings. What hangs is moved from above: hands lead, and bodies follow. */
final class GateE5Moves {
   private static final float RAD = (float)(Math.PI / 180.0);

   private GateE5Moves() {
   }

   /** A pose that remembers its turns, so that strings can be kept upright whatever the limb below them does. */
   private static final class Limbs {
      final DeepArt.Pose p;
      final Map<String, float[]> turns = new HashMap<>();

      Limbs(DeepArt.Pose p) {
         this.p = p;
      }

      Limbs turn(String bone, float x, float y, float z) {
         this.p.turn(bone, x, y, z);
         float[] r = this.turns.computeIfAbsent(bone, k -> new float[3]);
         r[0] += x;
         r[1] += y;
         r[2] += z;
         return this;
      }

      /** Turns this string back by all that the bones over it were turned. */
      void upright(String string, float lean, String... chain) {
         Quaternionf q = new Quaternionf();
         for (String bone : chain) {
            float[] r = this.turns.get(bone);
            if (r != null) {
               q.rotateY(r[1] * RAD).rotateX(r[0] * RAD).rotateZ(r[2] * RAD);
            }
         }
         Vector3f e = q.invert().rotateX(lean * RAD).getEulerAnglesYXZ(new Vector3f());
         this.p.turn(string, e.x / RAD, e.y / RAD, e.z / RAD);
      }
   }

   private static float mix(float a, float b, float t) {
      return a + (b - a) * t;
   }

   /** The last moments: strings go, it folds and lies in a heap. */
   private static void heap(Limbs l, float dying) {
      float k = ramp(dying, 0, 0.42F), settle = dying > 0.42F ? 0.05F * sin((dying - 0.42F) * 18) * (1 - dying) : 0;
      l.p.move("body", 0, (-0.62F + settle) * k, 0);
      l.turn("body", 58 * k, 0, 14 * k).turn("head", 40 * k, 30 * k, 12 * k);
      l.turn("legL", -118 * k, -26 * k, 0).turn("shinL", 78 * k, 0, 0).turn("legR", -98 * k, 34 * k, 0).turn("shinR", 40 * k, 0, 0);
      l.turn("armL", -62 * k, 0, -40 * k).turn("armR", -40 * k, 0, 52 * k).turn("foreL", -20 * k, 0, 0).turn("foreR", -34 * k, 0, 0);
   }

   private static void strings(Limbs l, float dying, boolean cut) {
      boolean gone = dying > 0;
      for (String s : new String[]{"L", "R", "M"}) {
         boolean off = gone || cut && s.equals("L");
         l.p.hide(off ? "string" + s : "string" + s + "end");
         if (!off) {
            if (s.equals("M")) {
               l.upright("stringM", 0, "body", "head");
            } else {
               l.upright("string" + s, 0, "body", "arm" + s, "fore" + s);
            }
         }
      }
   }

   /** Asleep, on a bench or on the line, and getting up from there. False when it does neither. */
   private static boolean resting(Limbs l, int act, float t, float clock, boolean sits, float age) {
      if (act != FloorMob.SLEEP && act != FloorMob.WAKE) {
         return false;
      }
      float k = act == FloorMob.SLEEP ? 1 : 1 - ramp(t, 12, 25);
      if (sits) {
         l.p.move("body", 0, -0.74F * k, -0.05F * k);
         l.turn("legL", -84 * k, 6 * k, 0).turn("shinL", 78 * k, 0, 0).turn("legR", -84 * k, -6 * k, 0).turn("shinR", 78 * k, 0, 0);
         l.turn("armL", -22 * k, 0, -6 * k).turn("armR", -22 * k, 0, 6 * k).turn("foreL", -34 * k, 0, 0).turn("foreR", -34 * k, 0, 0);
         float droop = act == FloorMob.SLEEP ? 1 : 1 - ramp(t, 0, 4);
         l.turn("body", 5 * k, 0, 1.2F * sin(clock * 0.03F) * k);
         // the head first: right round, to see who has come in
         l.turn("head", 22 * droop, act == FloorMob.WAKE ? 176 * hold(t, 1, 8, 17, 26) : 0, 7 * droop * sin(clock * 0.01F));
      } else {
         float down = act == FloorMob.WAKE && age < 60 ? 6 * (1 - ramp(t, 0, 18)) : 0;
         l.p.move("body", 0, 0.32F * k + down, 0);
         l.turn("body", 8 * k, 12 * k * sin(clock * 0.022F), 3 * k * sin(clock * 0.035F)).turn("head", 34 * k, 0, 8 * k);
         l.turn("legL", 7 * k + 4 * k * sin(clock * 0.04F), 0, 0).turn("legR", -4 * k + 4 * k * sin(clock * 0.04F + 1), 0, 0).turn("shinL", 12 * k, 0, 0).turn("shinR", 9 * k, 0, 0);
         l.turn("armL", -52 * k, 0, -14 * k).turn("armR", -40 * k, 0, 16 * k).turn("foreL", 34 * k, 0, 0).turn("foreR", 30 * k, 0, 0);
      }
      return true;
   }

   /** Steps of what has no weight of its own: knees too high, feet put down too late. */
   private static void steps(Limbs l, float clock, float walk, float step, float hop) {
      float a = sin(step * 6.2832F), b = sin(step * 6.2832F + 1.2F);
      l.turn("legL", -42 * a * walk - 10 * walk, 0, 0).turn("legR", 42 * a * walk - 10 * walk, 0, 0);
      l.turn("shinL", 34 * walk * (1 + b), 0, 0).turn("shinR", 34 * walk * (1 - b), 0, 0);
      l.p.move("body", 0, hop * walk * Math.abs(a) + 0.03F * (1 - walk) * Math.abs(sin(clock * 0.09F)), 0);
      l.turn("body", 5 * walk, 6 * walk * a, 2 * sin(clock * 0.07F));
   }

   private static void tangled(Limbs l, float t) {
      float k = hold(t, 0, 5, 21, 30);
      l.p.move("body", 0, -0.36F * k, 0);
      l.turn("body", 24 * k, 0, -13 * k).turn("head", 22 * k, 0, 9 * k);
      l.turn("legL", 12 * k, 0, 0).turn("shinL", 82 * k, 0, 0).turn("legR", -76 * k, 0, 0).turn("shinR", 70 * k, 0, 0);
      l.turn("armR", -70 * k, 0, 26 * k).turn("foreR", -24 * k, 0, 0);
   }

   static void caper(DeepArt.Pose p, int act, float t, float clock, float walk, float step, float dying, boolean cut, boolean sits, float age) {
      Limbs l = new Limbs(p);
      if (dying > 0) {
         heap(l, dying);
      } else if (!resting(l, act, t, clock, sits, age)) {
         steps(l, clock, walk, step, 0.16F);
         float idle = act == FloorMob.REST ? ramp(t, 0, 6) : 1 - ramp(t, 0, 5);
         l.turn("head", 0, 10 * sin(clock * 0.05F) * idle, 12 * sin(clock * 0.083F) * idle);
         l.turn("armR", (-24 - 14 * sin(clock * 0.11F)) * idle, 0, (24 + 8 * sin(clock * 0.09F)) * idle).turn("foreR", -58 * idle, 0, 0);
         if (cut) {
            // that arm has nothing to hold it up any more
            l.turn("armL", 4 + 14 * walk * sin(step * 6.2832F), 0, -3).turn("foreL", -4, 0, 0).turn("body", 0, 0, -5);
         } else {
            l.turn("armL", (-24 + 14 * sin(clock * 0.11F)) * idle, 0, (-24 - 8 * sin(clock * 0.09F)) * idle).turn("foreL", -58 * idle, 0, 0);
         }
         switch (act) {
            case FloorMob.REEL -> l.turn("body", -18 * hold(t, 0, 4, 9, 15), 0, 0).turn("head", -20 * hold(t, 0, 4, 9, 15), 0, 0);
            case GateE5Hung.TANGLED -> tangled(l, t);
            case GateE5Hung.Caper.SWING -> {
               float crouch = hold(t, 0, 4, 5, 9), fly = hold(t, 5, 10, 21, 25), land = hold(t, 24, 27, 32, 42);
               p.move("body", 0, -0.22F * crouch - 0.28F * land, 0);
               l.turn("legL", -40 * crouch - 96 * fly - 58 * land, 0, 0).turn("legR", -40 * crouch - 70 * fly - 58 * land, 0, 0).turn("shinL", 60 * crouch + 104 * fly + 84 * land, 0, 0)
                  .turn("shinR", 60 * crouch + 84 * fly + 84 * land, 0, 0);
               l.turn("armL", -164 * fly - 40 * land - 60 * crouch, 0, -22 * fly - 40 * land).turn("armR", -164 * fly - 40 * land - 60 * crouch, 0, 22 * fly + 40 * land);
               l.turn("body", 14 * land - 14 * fly, 360 * ramp(t, 7, 24), 0).turn("head", -10 * fly + 12 * land, 0, 0);
            }
            case GateE5Hung.Caper.SLAPS -> {
               float one = hold(t, 2, 9, 11, 14), two = hold(t, 11, 14, 20, 27), three = hold(t, 14, 17, 18, 21), four = hold(t, 18, 21, 24, 30);
               l.turn("body", 0, 40 * one - 42 * two + 26 * three, 0).turn("body", 12 * two, 0, 0);
               l.turn("armR", -92 * one - 78 * two, 0, 74 * one - 26 * two).turn("foreR", -40 * one, 0, 0);
               l.turn("armL", -88 * three - 80 * four, 0, -78 * three + 28 * four).turn("foreL", -36 * three, 0, 0);
               l.turn("legL", -20 * one, 0, 0).turn("legR", -26 * two, 0, 0).turn("shinR", 20 * two, 0, 0);
            }
            default -> {
            }
         }
      }
      strings(l, dying, cut);
   }

   static void major(DeepArt.Pose p, int act, float t, float clock, float walk, float step, float dying, boolean cut, boolean sits, float age, boolean guards) {
      Limbs l = new Limbs(p);
      if (dying > 0) {
         heap(l, dying);
      } else if (!resting(l, act, t, clock, sits, age)) {
         steps(l, clock, walk, step, 0.08F);
         float jaw = 7 + 7 * sin(clock * 0.05F);
         float blow = act == GateE5Hung.Major.SABRE ? 1 : 0, roll = act == GateE5Hung.Major.ROLL ? hold(t, 0, 5, 32, 42) : 0;
         if (cut) {
            l.turn("armL", 6 + 12 * walk * sin(step * 6.2832F), 0, -4).turn("foreL", 0, 0, 0).turn("body", 0, 0, -6);
         } else {
            // the drum before his chest: aside while he cuts, lifted while he drums
            float aside = blow * hold(t, 0, 7, 24, 36);
            l.turn("armL", -34 + 22 * aside - 16 * roll, 34 - 50 * aside, -6 * aside).turn("foreL", -8 - 12 * roll, 10, 0);
         }
         float ready = act == FloorMob.REST ? ramp(t, 0, 6) : 1 - ramp(t, 0, 5);
         l.turn("armR", (-30 + 4 * sin(clock * 0.06F) - 12 * walk * sin(step * 6.2832F)) * ready, 0, 10 * ready).turn("foreR", -34 * ready, 0, 0).turn("sabre", -24 * ready, 0, 0);
         switch (act) {
            case FloorMob.REEL -> l.turn("body", -14 * hold(t, 0, 4, 9, 15), 0, 0).turn("head", -16 * hold(t, 0, 4, 9, 15), 0, 0);
            case GateE5Hung.TANGLED -> tangled(l, t);
            case GateE5Hung.Major.SABRE -> {
               float wind = hold(t, 0, 11, 14, 18), cutting = hold(t, 14, 18, 25, 38);
               l.turn("body", 10 * cutting, 44 * wind - 46 * cutting, 0).turn("head", 0, -30 * wind + 30 * cutting, 0);
               l.turn("armR", -118 * wind - 66 * cutting, 0, 66 * wind - 22 * cutting).turn("foreR", -44 * wind - 8 * cutting, 0, 0).turn("sabre", -40 * wind + 34 * cutting, 0, 0);
               l.turn("legL", -30 * cutting, 0, 0).turn("shinL", 26 * cutting, 0, 0).turn("legR", 16 * cutting, 0, 0);
               jaw = 24 * cutting + 10 * wind;
            }
            case GateE5Hung.Major.ROLL -> {
               float beat = 0;
               for (float at : new float[]{3, 12, 21, 29}) {
                  beat = Math.max(beat, hold(t, at - 5, at - 2, at - 1, at + 1));
               }
               l.turn("armR", -62 * roll - 48 * beat, -34 * roll, 0).turn("foreR", -52 * roll - 20 * beat, 0, 0).turn("sabre", 40 * roll, 0, 0);
               p.move("body", 0, 0.12F * beat, 0);
               l.turn("legL", -34 * beat, 0, 0).turn("shinL", 40 * beat, 0, 0).turn("head", -14 * beat, 0, 0);
               jaw = 26 * beat;
            }
            default -> {
            }
         }
         p.turn("jaw", Math.max(0, jaw), 0, 0);
      }
      strings(l, dying, cut);
   }

   // ---------------------------------------------------------------- Mother Strings

   static void mother(DeepArt.Pose p, int act, float t, float clock, float walk, float step, float dying, float low, boolean[] cut, boolean stuck, boolean holds) {
      Limbs l = new Limbs(p);
      float fallen = act == GateE5Mother.FALLEN ? ramp(t, 0, 9) : act == GateE5Mother.THREADS ? 1 - ramp(t, 8, 38) : 0;
      if (dying > 0) {
         fallen = 0;
      }
      float sink = dying > 0 ? ramp(dying, 0.05F, 0.5F) : 0, calm = 1 - Math.max(fallen, sink);
      float bob = 0.07F * sin(clock * 0.06F) * calm, sway = sin(clock * 0.045F);
      float down = -0.62F * Math.max(low, Math.max(fallen, sink)) - 0.42F * Math.max(fallen, sink);
      if (act == FloorMob.WAKE) {
         float left = 1 - ramp(t, 0, 40);
         down += 11 * left;
         low = 0;
         l.turn("hover", 0, 300 * left, 0);
      }
      p.move("hover", 0, down + bob, 0);
      // skirts give when she sits down in them
      float sit = Math.max(Math.max(low * 0.6F, fallen), sink);
      for (int i = 0; i < 3; i++) {
         float late = sin(clock * 0.045F - 0.5F - i * 0.35F);
         l.turn("skirt" + i, 9 * walk * (1 - 0.2F * i) + 1.4F * sin(clock * 0.05F + i), 3 * late, 2.6F * late);
         p.size("skirt" + i, 1 + 0.2F * sit, 1 - (0.42F - 0.1F * i) * sit, 1 + 0.2F * sit);
      }
      l.turn("bootL", 13 * sin(clock * 0.07F) + 20 * walk - 74 * sit, 0, 0).turn("bootR", 13 * sin(clock * 0.07F + 1.6F) + 20 * walk - 66 * sit, 0, 0);
      l.turn("hover", 7 * walk, 0, 1.6F * sway);
      l.turn("chest", 0, 5 * sin(clock * 0.03F) * calm, -2 * sway).turn("head", 3 * sin(clock * 0.04F), 7 * sin(clock * 0.027F) * calm, 6 * sin(clock * 0.021F) * calm);
      for (int i = 0; i < 4; i++) {
         l.turn("reel" + i, 6 * sin(clock * 0.08F + i), 0, 7 * sin(clock * 0.07F + i * 2));
      }
      l.turn("thread", 8 * sin(clock * 0.06F), 0, 10 * sin(clock * 0.05F));
      float jaw = 4 + 9 * Math.max(0, sin(clock * 0.19F)) * (sin(clock * 0.023F) > 0.2F ? 1 : 0);

      // her upper hands, that work the crosses
      for (int i = 0; i < 2; i++) {
         String q = i == 0 ? "L" : "R";
         float s = i == 0 ? -1 : 1, limp = Math.max(cut[i] ? 1 : 0, Math.max(fallen, sink * 0.9F));
         if (act == GateE5Mother.THREADS && !cut[i]) {
            limp = fallen;
         }
         float work = 1 - limp;
         l.turn("arm" + q, 5 * sin(clock * 0.08F + i * 2) * work, 0, s * (-62 * limp + 5 * sin(clock * 0.06F + i) * work)).turn("fore" + q, 138 * limp + 7 * sin(clock * 0.1F + i * 3) * work, 0, 0);
         l.turn("cross" + q, 14 * sin(clock * 0.09F + i * 2) * work, 0, 12 * sin(clock * 0.11F + i) * work);
      }
      if (cut[2] || cut[3]) {
         l.turn("chest", 5, 0, (cut[2] ? 7 : 0) - (cut[3] ? 7 : 0));
      }
      l.turn("lowR", -4 + 4 * sin(clock * 0.05F), 0, 0).turn("lowL", -6 * sin(clock * 0.06F), 0, 0);

      if (dying > 0) {
         // she puts it all down: four hands in her lap, the head on her breast
         float k = ramp(dying, 0.25F, 0.8F);
         l.turn("chest", 20 * k, 0, 0).turn("head", 34 * k, 0, -8 * k).turn("lowR", 26 * k, 0, 18 * k).turn("lowL", 26 * k, 0, -18 * k).turn("lowfR", 30 * k, -40 * k, 0).turn("lowfL", 30 * k, 40 * k, 0);
         l.turn("needle", 36 * k, 0, 16 * k);
         jaw = 0;
      }
      switch (dying > 0 ? -1 : act) {
         case FloorMob.REEL -> l.turn("chest", -16 * hold(t, 0, 4, 10, 16), 0, 0).turn("head", -18 * hold(t, 0, 4, 10, 16), 0, 0);
         case GateLord.TURN -> {
            float k = hold(t, 0, 12, 36, 50);
            p.move("hover", 0, 0.9F * k, 0);
            l.turn("chest", -14 * k, 0, 0).turn("head", -12 * k, 360 * ramp(t, 8, 34), 0);
            l.turn("armL", 0, 0, -24 * k).turn("armR", 0, 0, 24 * k).turn("lowL", -30 * k, 0, -50 * k).turn("lowR", -30 * k, 0, 50 * k);
            jaw = 34 * k;
         }
         case GateE5Mother.NEEDLE -> {
            float wind = hold(t, 0, 13, 17, 21), blow = hold(t, 17, 21, stuck ? 66 : 32, stuck ? 80 : 50), strain = stuck ? blow : 0;
            l.turn("chest", -6 * wind + 14 * blow + 12 * strain, 62 * wind - 58 * blow, 0).turn("head", 0, -48 * wind + 44 * blow, 0);
            // the needle is laid level, its point outward, and carried round
            l.turn("lowR", -34 * wind - 46 * blow, 0, 30 * wind + 10 * blow).turn("lowfR", -10 * wind + 14 * blow, 0, 0);
            l.turn("needle", -4 * wind + (4 + 40 * strain) * blow, 92 * wind + 96 * blow, 0);
            l.turn("lowL", -30 * wind + 20 * blow, 0, -30 * blow);
            if (stuck) {
               l.turn("chest", 5 * strain * sin(t * 0.9F), 0, 0);
            }
            jaw = 8 * wind + 26 * blow;
         }
         case GateE5Mother.CRADLE -> {
            float lift = hold(t, 0, 16, 23, 27), pull = hold(t, 24, 27, 36, 54);
            for (int i = 0; i < 2; i++) {
               if (!cut[i]) {
                  String q = i == 0 ? "L" : "R";
                  float s = i == 0 ? -1 : 1;
                  l.turn("arm" + q, 0, 0, s * (38 * lift - 34 * pull)).turn("fore" + q, -22 * lift + 58 * pull, 0, s * -20 * lift).turn("cross" + q, 40 * lift * sin(t * 0.5F + i * 3), 0, 0);
               }
            }
            p.move("hover", 0, 0.35F * lift, 0);
            l.turn("chest", -12 * lift + 20 * pull, 0, 0).turn("head", -16 * lift + 4 * pull, 0, 0);
            l.turn("lowL", -60 * lift, 0, -28 * lift).turn("lowR", -30 * lift, 0, 34 * lift);
            jaw = 14 * lift + 22 * pull;
         }
         case GateE5Mother.CATCH -> {
            float reach = hold(t, 0, 10, 21, 26), hold = holds ? 1 : 0;
            l.turn("chest", 12 * reach - 6 * hold, -18 * reach, 0).turn("lowL", -58 * reach - 74 * hold, 0, 10 * reach).turn("lowfL", -10 * reach, 0, 0).turn("head", -6 * reach, 0, 16 * hold * sin(clock * 0.2F));
            for (int i = 0; i < 2; i++) {
               if (!cut[i]) {
                  String q = i == 0 ? "L" : "R";
                  l.turn("fore" + q, -26 * hold + 16 * hold * sin(clock * 0.35F + i * 3), 0, 0).turn("cross" + q, 0, 0, 34 * hold * sin(clock * 0.35F + i * 2));
               }
            }
            jaw = 10 * reach + hold * 22 * Math.abs(sin(clock * 0.3F));
         }
         case GateE5Mother.ENCORE -> {
            float up = hold(t, 0, 12, 20, 26), bow = hold(t, 22, 28, 38, 50);
            l.turn("armL", 0, 0, -36 * up).turn("armR", 0, 0, 36 * up).turn("lowL", -50 * up, 0, -44 * up - 20 * bow).turn("lowR", -20 * up, 0, 30 * up);
            l.turn("chest", -12 * up + 34 * bow, 0, 0).turn("head", 12 * bow, 0, 0);
            jaw = 26 * up;
         }
         case GateE5Mother.PENDULUM -> {
            float back = hold(t, 0, 18, 24, 29), fly = hold(t, 25, 30, 41, 50);
            p.move("hover", 0, 0.5F * back + 0.2F * fly, -0.5F * back);
            l.turn("hover", -22 * back + 34 * fly, 0, 0).turn("head", 14 * back - 22 * fly, 0, 0);
            l.turn("lowL", -40 * fly, 0, -46 * fly - 20 * back).turn("lowR", -30 * fly, 0, 40 * fly).turn("needle", 0, 70 * fly, 0);
            for (int i = 0; i < 3; i++) {
               l.turn("skirt" + i, 18 * fly - 12 * back, 0, 0);
            }
            jaw = 30 * fly;
         }
         case GateE5Mother.PINNED -> {
            float k = hold(t, 0, 4, 66, 80);
            l.turn("chest", 58 * k, 5 * sin(t * 0.7F) * k, 0).turn("head", -34 * k, 14 * sin(t * 0.8F) * k, 0);
            l.turn("lowL", -70 * k + 16 * k * sin(t * 0.9F), 0, -40 * k).turn("lowR", -40 * k + 16 * k * sin(t * 0.9F + 2), 0, 40 * k).turn("needle", -40 * k, 0, 0);
            l.turn("armL", 0, 0, 20 * k).turn("armR", 0, 0, -20 * k);
            jaw = 24 * k * Math.abs(sin(t * 0.4F));
         }
         case GateE5Mother.STUMBLE -> {
            float k = hold(t, 0, 5, 36, 50), reel = sin(t * 0.33F) * k;
            l.turn("chest", -20 * hold(t, 0, 4, 9, 16) + 18 * hold(t, 10, 18, 36, 50), 24 * reel, 12 * reel).turn("head", 20 * k, -30 * reel, 14 * reel);
            l.turn("lowL", -40 * k, 0, -50 * k + 20 * reel).turn("lowR", -20 * k, 0, 40 * k + 20 * reel);
            jaw = 18 * k;
         }
         case GateE5Mother.FALLEN, GateE5Mother.THREADS -> {
            l.turn("chest", 46 * fallen, 0, 10 * fallen).turn("head", 40 * fallen, 0, -14 * fallen).turn("lowL", 34 * fallen, 0, -22 * fallen).turn("lowR", 30 * fallen, 0, 22 * fallen).turn("needle", 20 * fallen, 30 * fallen, 0);
            if (act == GateE5Mother.THREADS) {
               float busy = hold(t, 4, 10, 32, 40);
               l.turn("lowL", -96 * busy + 20 * busy * sin(t * 0.8F), 0, 0).turn("lowR", -80 * busy + 20 * busy * sin(t * 0.8F + 2), 0, 0).turn("head", -26 * busy, 0, 0);
            }
         }
         default -> {
         }
      }
      p.turn("jaw", jaw, 0, 0);
      for (int i = 0; i < 4; i++) {
         l.upright("finger" + i, 9 * sin(clock * 0.13F + i * 1.3F), "hover", "chest", "lowL", "lowfL");
      }
      boolean gone = dying > 0;
      for (int i = 0; i < 4; i++) {
         String bone = (i < 2 ? "hold" : "back") + (i % 2 == 0 ? "L" : "R");
         boolean off = gone && dying > 0.04F + 0.07F * i || cut[i];
         p.hide(off ? bone : bone + "end");
         if (!off) {
            if (i < 2) {
               String q = i == 0 ? "L" : "R";
               l.upright(bone, 0, "hover", "chest", "arm" + q, "fore" + q);
            } else {
               l.upright(bone, 0, "hover", "chest");
            }
         }
      }
      for (String q : new String[]{"L", "R"}) {
         for (int k = 0; k < 3; k++) {
            l.upright("thread" + q + k, 5 * sin(clock * 0.09F + k), "hover", "chest", "arm" + q, "fore" + q, "cross" + q);
         }
      }
   }
}
