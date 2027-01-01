package com.huntercampaign.client;

import com.huntercampaign.chapters.Chapter5Acts;

/**
 * How what answers holds itself in each of its acts. Plain numbers, nothing of the game. A wader's leg: the thigh goes forward,
 * the shank back, the foot forward again; the hips sink as far as the standing leg is bent.
 */
public final class Chapter5Pose {
   private Chapter5Pose() {
   }

   private static float ease(double t) {
      t = Math.clamp(t, 0.0, 1.0);
      return (float)(t * t * (3.0 - 2.0 * t));
   }

   private static float sin(double a) {
      return (float)Math.sin(a);
   }

   /** One leg's three joints, and how deep it reaches under the hip. */
   private static double leg(FolkPose.Body b, String s, double thigh, double shank, double foot, double out) {
      b.turn(s + "thigh", (float)thigh, 0, (float)out);
      b.turn(s + "shank", (float)shank, 0, (float)-out);
      b.turn(s + "foot", (float)foot, 0, 0);
      b.turn(s + "toes", (float)-(thigh + shank + foot), 0, 0);
      b.turn(s + "toe_b", 0, 0.75F, 0);
      b.turn(s + "toe_c", 0, -0.75F, 0);
      return 2 + Chapter5Parts.THIGH * Math.cos(thigh) + Chapter5Parts.SHANK * Math.cos(thigh + shank) + Chapter5Parts.FOOT * Math.cos(thigh + shank + foot);
   }

   /** speaks: 0 to 1, how far the throat is blown up. bells: whether it still has them. */
   public static void pose(int act, float t, float age, float walk, float pace, float speaks, boolean bells, FolkPose.Body b) {
      float breath = sin(age * 0.05) * 0.03F, step = Math.min(1.0F, pace);
      // at ease: wading
      double rt = -0.55 - 0.5 * step * Math.cos(walk), lt = -0.55 + 0.5 * step * Math.cos(walk);
      double rs = 0.95 + 0.7 * step * Math.max(0, Math.sin(walk)), ls = 0.95 + 0.7 * step * Math.max(0, -Math.sin(walk));
      double rf = -0.55 + 0.1 * step, lf = -0.55 + 0.1 * step, lean = 0.06 + 0.05 * step, sink = 0, rout = 0, lout = 0;
      // the neck: four bones, then the head; positive bends it forward and down
      double n1 = 0.75, n2 = -0.95 + breath, n3 = -0.35 + breath, n4 = 0.45, head = 0.35 - breath, side = sin(age * 0.021) * 0.25, jaw = 0.04, wings = 0.04 + breath * 0.6;
      switch (act) {
         case Chapter5Acts.CIRCLE -> {
            head = 0.25;
            side = 0.5; // it listens to the side on which somebody stands
         }
         case Chapter5Acts.KICK -> {
            // the right leg is drawn up high, then it snaps forward
            float up = ease(t / 10.0), out = ease((t - 12.0) / 3.0), rest = ease((t - 22.0) / 14.0);
            rt = mix(mix(mix(rt, -1.5, up), -1.35, out), rt, rest);
            rs = mix(mix(mix(rs, 2.2, up), 0.25, out), rs, rest);
            rf = mix(mix(mix(rf, -1.1, up), -0.15, out), rf, rest);
            lean = mix(mix(lean, -0.18, up), 0.06, rest);
            wings = 0.04 + 0.75 * up * (1 - rest);
            n2 -= 0.3 * up * (1 - rest);
            jaw = 0.35 * out * (1 - rest);
         }
         case Chapter5Acts.SPEAK -> {
            // it stands quite still and holds its head low, as one does to a child
            float a = ease(t / 14.0);
            n1 = mix(n1, 1.15, a);
            n2 = mix(n2, -0.55, a);
            n3 = mix(n3, -0.25, a);
            n4 = mix(n4, 0.15, a);
            head = mix(head, 0.25, a);
            side = 0.18 * sin(age * 0.09) * a;
            jaw = 0.1 + 0.08 * Math.abs(sin(age * 0.5)) * a;
         }
         case Chapter5Acts.DRAW -> {
            // the head goes back over the shoulders
            float a = ease(t / 9.0);
            n1 = mix(1.15, -0.1, a);
            n2 = mix(-0.55, -1.15, a);
            n3 = mix(-0.25, 0.9, a);
            n4 = mix(0.15, 1.0, a);
            head = mix(0.25, 0.35, a);
            lean = -0.15 * a;
            wings = 0.04 + 0.5 * a;
            side = 0;
         }
         case Chapter5Acts.STAB, Chapter5Acts.STUCK -> {
            float a = act == Chapter5Acts.STAB ? ease(t / 4.0) : 1.0F, tug = act == Chapter5Acts.STUCK ? sin(t * 0.55) * (0.5F + 0.5F * sin(t * 0.13)) : 0;
            n1 = mix(-0.1, 1.55, a) + 0.05 * tug;
            n2 = mix(-1.15, 0.42, a) - 0.08 * tug;
            n3 = mix(0.9, 0.2, a);
            n4 = mix(1.0, -0.15, a) + 0.05 * tug;
            head = mix(0.35, -0.72, a);
            lean = mix(-0.15, 0.5, a) - 0.05 * tug;
            rt = mix(rt, -1.0, a);
            lt = mix(lt, -0.75, a);
            rs = mix(rs, 1.25, a);
            ls = mix(ls, 1.4, a);
            rout = 0.16 * a;
            lout = -0.16 * a;
            wings = 0.5 + 0.35 * Math.abs(tug);
            side = 0.06 * tug;
         }
         case Chapter5Acts.CALL -> {
            // both ends of it point at the sky: the horn
            float a = ease(t / 10.0) * (1 - ease((t - 34.0) / 8.0));
            n1 = mix(n1, 0.35, a);
            n2 = mix(n2, -0.45, a);
            n3 = mix(n3, -0.3, a);
            n4 = mix(n4, -0.1, a);
            head = mix(head, -0.55, a);
            jaw = 0.45 * a;
            wings = 0.04 + 0.35 * a;
         }
         case Chapter5Acts.RUN -> {
            n1 = 1.35;
            n2 = -0.35;
            n3 = -0.1;
            n4 = -0.1;
            head = -0.45;
            lean = 0.32;
            jaw = 0.25;
            wings = 0.95 + 0.25 * sin(age * 0.9);
            double w = age * 0.62;
            rt = -0.5 - 0.62 * Math.cos(w);
            lt = -0.5 + 0.62 * Math.cos(w);
            rs = 0.9 + 1.0 * Math.max(0, Math.sin(w));
            ls = 0.9 + 1.0 * Math.max(0, -Math.sin(w));
            side = 0;
         }
         case Chapter5Acts.ABOVE -> {
            // over somebody: one leg gone from the ground, the head folded down between
            rt = -1.45;
            rs = 2.25;
            rf = -1.1;
            n1 = 1.5;
            n2 = 0.35;
            n3 = 0.5;
            n4 = 0.5;
            head = 0.55;
            side = 0;
            wings = 0.3;
         }
         case Chapter5Acts.STAMP, Chapter5Acts.STAND -> {
            float a = act == Chapter5Acts.STAMP ? ease(t / 3.0) : 1.0F;
            rt = mix(-1.45, -0.2, a);
            rs = mix(2.25, 0.3, a);
            rf = mix(-1.1, -0.1, a);
            n1 = mix(1.5, 0.95, a);
            n2 = mix(0.35, -0.6, a);
            n3 = mix(0.5, -0.5, a);
            n4 = 0.5;
            head = 0.3 + 0.1 * sin(age * 0.35);
            side = 0.5 * sin(age * 0.16);
            wings = 0.5 * (1 - a) + 0.15;
         }
         case Chapter5Acts.HURT -> {
            float a = ease(t / 4.0) * (1 - ease((t - 30.0) / 12.0));
            n1 = mix(n1, -0.2, a);
            n2 = mix(n2, -0.9, a);
            head = mix(head, -0.3, a);
            side = 0.7 * sin(t * 0.7) * a;
            wings = 0.04 + 1.1 * a;
            jaw = 0.5 * a;
            lean = mix(lean, -0.25, a);
         }
         case Chapter5Acts.LAST -> {
            // it empties its pockets: stands, head low, and the throat glows once more and once more
            float a = ease(t / 30.0);
            n1 = mix(n1, 1.25, a);
            n2 = mix(n2, -0.1, a);
            n3 = mix(n3, 0.1, a);
            n4 = mix(n4, 0.1, a);
            head = mix(head, 0.15, a);
            lean = mix(lean, 0.2, a);
            side = 0.1 * sin(age * 0.04);
         }
         default -> {
         }
      }
      // the hips go down as the standing leg bends, and the body leans over them
      double r = leg(b, "right_", rt, rs, rf, rout), l = leg(b, "left_", lt, ls, lf, lout);
      boolean lifted = act == Chapter5Acts.KICK || act == Chapter5Acts.ABOVE || act == Chapter5Acts.STAMP;
      sink = 70.0 - (lifted ? l : Math.max(r, l));
      b.move("hip", 0, (float)sink, 0);
      b.turn("body", (float)lean, 0, 0);
      b.turn("neck1", (float)(n1 - lean * 0.6), (float)(side * 0.3), 0);
      b.turn("neck2", (float)n2, (float)(side * 0.35), 0);
      b.turn("neck3", (float)n3, (float)(side * 0.35), 0);
      b.turn("neck4", (float)n4, 0, 0);
      b.turn("head", (float)head, (float)(side * 0.5), (float)(side * 0.3));
      b.turn("jaw", (float)jaw, 0, 0);
      float blown = 0.55F + 0.15F * speaks + speaks * 0.5F * (1 + sin(age * 0.9) * 0.12F);
      b.size("pouch", blown, 0.7F + 0.55F * speaks, blown);
      // feathers and reeds
      for (int i = 0; i < 4; i++) {
         b.turn("reed" + i, -0.75F - 0.12F * i + sin(age * 0.06 + i) * 0.05F - (float)wings * 0.25F, 0, sin(i * 2.1) * 0.06F);
      }
      b.turn("crest", -0.35F + (float)jaw * 0.6F, 0, 0);
      b.turn("crest_right", -0.5F - (float)jaw * 0.5F + breath, -0.25F, 0);
      b.turn("crest_left", -0.5F - (float)jaw * 0.5F + breath, 0.25F, 0);
      b.turn("tail_mid", -0.35F + breath, 0, 0);
      b.turn("tail_right", -0.45F + breath, -0.3F, 0);
      b.turn("tail_left", -0.45F + breath, 0.3F, 0);
      b.turn("right_wing", (float)(0.08 + wings * 0.15), (float)(-0.04 - wings * 0.35), (float)(0.05 + wings * 0.75));
      b.turn("left_wing", (float)(0.08 + wings * 0.15), (float)(0.04 + wings * 0.35), (float)(-0.05 - wings * 0.75));
      b.turn("right_wing_tip", -0.2F, 0.05F, 0);
      b.turn("left_wing_tip", -0.2F, -0.05F, 0);
      b.turn("right_wing_rag", 0, 0, 0.07F + sin(age * 0.07) * 0.04F);
      b.turn("left_wing_rag", 0, 0, -0.07F - sin(age * 0.07) * 0.04F);
      b.turn("breast_rag", (float)-lean - 0.1F + sin(age * 0.055) * 0.05F, 0, 0);
      b.turn("breast_rag2", (float)-lean - 0.16F + sin(age * 0.055 + 1) * 0.05F, 0, 0);
      b.turn("neck_rag", -0.2F - (float)Math.max(0, n1) * 0.4F, 0, 0);
      // what hangs hangs down, whatever the neck does
      float swing = act == Chapter5Acts.RUN ? 0.6F : act == Chapter5Acts.CIRCLE ? 0.35F : 0.1F, up = (float)(-(n1 - lean * 0.6) - lean);
      b.turn("rope", up * 0.55F, 0, 0);
      b.turn("bell_a", up * 0.45F + sin(age * 0.45) * swing, 0, sin(age * 0.37) * swing);
      b.turn("bell_b", up * 0.45F + sin(age * 0.41 + 2) * swing, 0, sin(age * 0.33 + 1) * swing);
      b.turn("bell_c", up * 0.45F + sin(age * 0.48 + 4) * swing, 0, sin(age * 0.39 + 3) * swing);
      b.show("bell_a", bells);
      b.show("bell_b", bells);
      b.show("bell_c", bells);
      b.turn("lamp_cord", (float)-lean + sin(age * 0.2) * swing * 0.7F, 0, sin(age * 0.17) * swing * 0.5F);
      b.turn("horn_cord", (float)-lean + sin(age * 0.19) * swing * 0.5F, 0, (float)(wings * 0.7));
      b.turn("lace", (float)-lean + sin(age * 0.21 + 1) * swing * 0.6F, 0, (float)(-wings * 0.7));
      b.turn("ribbon", (float)(up - n2 + 0.2) + sin(age * 0.11) * 0.15F + swing * 0.5F, 0, sin(age * 0.08) * 0.1F);
   }

   private static double mix(double a, double b, double f) {
      return a + (b - a) * f;
   }
}
