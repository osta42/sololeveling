package com.huntercampaign.client;

import com.huntercampaign.client.TessParts.Box;
import com.huntercampaign.client.TessParts.Part;
import java.util.ArrayList;
import java.util.List;

/**
 * The moths of Madder as plain numbers, as {@link TessParts}, and how they hold themselves. One body for all: small and white
 * over the roofs, broad with bands across the wings in the lofts, and Motley, with a longer tail end and a ruff like a collar
 * of fur. Nothing of the game in here, so tools/Chapter3Moths can paint them and look at them.
 */
public final class Chapter3Parts {
   public static final int W = 128, H = 128;
   /** What a moth is at; the same numbers on both sides. */
   public static final int FLY = 0, PERCH = 1, CLOTH = 2, DRINK = 3, BEAT = 4, SWOOP = 5, SHAKE = 6, DROP = 7, FALLEN = 8, DYING = 9, UNFOLD = 10;
   public static final List<Part> MOTH = moth();

   private Chapter3Parts() {
   }

   private static List<Part> moth() {
      List<Part> all = new ArrayList<>();
      all.add(new Part("thorax", "", 0, 12, 0, new Box(0, 0, -4, -3.5F, -4.5F, 8, 7, 9, 0)));
      all.add(new Part("ruff", "thorax", 0, -0.6F, -3.6F, new Box(36, 0, -5, -4.5F, -2, 10, 9, 4, 0.2F)));
      all.add(new Part("back", "thorax", 0, -3.2F, 0, new Box(66, 0, -3, -1, -3, 6, 2, 7, 0.3F)));
      all.add(new Part("belly", "thorax", 0, 0.2F, 4, new Box(0, 18, -3.5F, -3, 0, 7, 6, 8, 0.2F)));
      all.add(new Part("tail", "belly", 0, 0.2F, 7.4F, new Box(32, 18, -3, -2.5F, 0, 6, 5, 7, 0.1F)));
      all.add(new Part("tuft", "tail", 0, 0.2F, 6.4F, new Box(60, 18, -2, -1.8F, 0, 4, 4, 5, 0.1F)));
      all.add(new Part("head", "thorax", 0, 0, -5.2F, new Box(80, 18, -3, -3, -4, 6, 6, 4, 0)));
      all.add(new Part("eye_right", "head", -2.8F, -0.6F, -2.4F, new Box(100, 18, -1, -1.5F, -1.5F, 2, 3, 3, 0.35F)));
      all.add(new Part("eye_left", "head", 2.8F, -0.6F, -2.4F, new Box(110, 18, -1, -1.5F, -1.5F, 2, 3, 3, 0.35F)));
      all.add(new Part("feeler_right", "head", -1.4F, -2.8F, -2.6F, new Box(0, 32, -5, -12, 0, 6, 12, 0, 0)));
      all.add(new Part("feeler_left", "head", 1.4F, -2.8F, -2.6F, new Box(12, 32, -1, -12, 0, 6, 12, 0, 0)));
      all.add(new Part("coil", "head", 0, 2.4F, -3.6F, new Box(24, 32, -0.5F, -0.5F, -1.5F, 1, 3, 3, 0)));
      all.add(new Part("tongue", "head", 0, 2.4F, -3.4F, new Box(34, 32, -0.5F, 0, -0.5F, 1, 14, 1, -0.1F)));
      all.add(new Part("fore_right", "thorax", -3, -3.0F, -1.6F, new Box(-16, 48, -27, 0, -9, 27, 0, 16, 0)));
      all.add(new Part("fore_left", "thorax", 3, -3.0F, -1.6F, new Box(-16, 64, 0, 0, -9, 27, 0, 16, 0)));
      all.add(new Part("hind_right", "thorax", -3, -2.6F, 1.6F, new Box(-18, 80, -20, 0, -2, 20, 0, 18, 0)));
      all.add(new Part("hind_left", "thorax", 3, -2.6F, 1.6F, new Box(-18, 98, 0, 0, -2, 20, 0, 18, 0)));
      for (int side = -1; side <= 1; side += 2) {
         for (int i = 0; i < 3; i++) {
            String s = (side < 0 ? "leg_right" : "leg_left") + i;
            int u = 40 + i * 8 + (side < 0 ? 0 : 24);
            all.add(new Part(s, "thorax", side * 2.6F, 2.8F, -2.6F + i * 2.6F, new Box(u, 32, -0.5F, 0, -0.5F, 1, 6, 1, 0.1F)));
            all.add(new Part(s + "_foot", s, 0, 5.6F, 0, new Box(u + 4, 32, -0.5F, 0, -0.5F, 1, 7, 1, -0.05F)));
         }
      }
      return List.copyOf(all);
   }

   private static float ease(float t) {
      t = Math.clamp(t, 0.0F, 1.0F);
      return t * t * (3.0F - 2.0F * t);
   }

   private static float sin(float t) {
      return (float)Math.sin(t);
   }

   private static float mix(float t, float a, float b) {
      return a + (b - a) * t;
   }

   /**
    * Everything from the rest position. t: ticks at this act, age: ticks of its life, heavy: a big one beats its wings slowly,
    * pitch: how far it looks down, in radians.
    */
   public static void pose(FolkPose.Body b, int act, float t, float age, boolean heavy, float pitch) {
      float beat = heavy ? 0.42F : 1.15F, flap = sin(age * beat), after = sin(age * beat - 0.9F);
      // wings: lift (up is positive), sweep (back is positive)
      float fore = 0.25F + 0.75F * flap, hind = 0.15F + 0.62F * after, sweep = 0.1F, sweepHind = 0.1F;
      float bob = flap * (heavy ? 1.1F : 0.6F), lean = 0.12F + pitch * 0.5F, tail = 0.16F + 0.08F * sin(age * beat - 1.6F), head = 0.1F, roll = 0.0F;
      float legs = 0.55F, spread = 0.5F, tongue = 0.0F, feelers = 0.35F + 0.06F * sin(age * 0.21F), y = 0.0F, z = 0.0F;
      switch (act) {
         case PERCH -> {
            float breath = sin(age * 0.09F) * 0.03F;
            fore = -0.42F + breath;
            hind = -0.3F + breath;
            sweep = 0.95F;
            sweepHind = 0.55F;
            bob = 0.0F;
            lean = -0.12F;
            tail = -0.06F;
            legs = 0.05F;
            spread = 0.75F;
         }
         case CLOTH, UNFOLD -> {
            // hanging flat, head up: a cloth among cloths; then it lets go at the top and turns to the room
            float a = act == UNFOLD ? ease((t - 12.0F) / 22.0F) : 0.0F, stir = act == UNFOLD ? 0.16F * sin(t * 1.3F) * ease(t / 8.0F) * (1.0F - a) : 0.012F * sin(age * 0.05F);
            lean = mix(a, -1.5708F, lean);
            fore = mix(a, 0.02F + stir, 0.25F + 0.9F * flap);
            hind = mix(a, -0.02F - stir, hind);
            sweep = mix(a, 0.42F, 0.1F);
            sweepHind = mix(a, 0.12F, 0.1F);
            bob *= a;
            legs = mix(a, 0.1F, legs);
            tail = mix(a, 0.0F, tail);
            head = mix(a, 0.25F, head);
            feelers = mix(a, 1.3F, feelers);
         }
         case DRINK -> {
            float a = ease(t / 10.0F), gulp = sin(t * 0.5F) * 0.06F * a;
            lean = mix(a, lean, 0.62F);
            head = mix(a, head, 0.55F);
            fore = 0.75F + 0.3F * sin(age * 0.8F);
            hind = 0.55F + 0.24F * sin(age * 0.8F - 0.8F);
            tongue = a;
            tail = mix(a, tail, -0.35F) + gulp;
            legs = mix(a, legs, 0.2F);
         }
         case BEAT -> {
            // rears up, wings far back; then both clap forward
            float up = ease(t / 14.0F), clap = ease((t - 17.0F) / 4.0F), rest = ease((t - 30.0F) / 10.0F);
            lean = mix(rest, mix(up, lean, -0.75F) + 0.5F * clap, lean);
            fore = mix(rest, mix(clap, mix(up, fore, 1.35F), -0.35F), fore);
            hind = mix(rest, mix(clap, mix(up, hind, 1.05F), -0.25F), hind);
            sweep = mix(rest, mix(clap, 0.5F * up, -0.55F), sweep);
            tail = 0.4F * up * (1.0F - rest);
            legs = mix(up, legs, 0.9F);
         }
         case SWOOP -> {
            // wings laid back like a falling hawk
            float back = ease(t / 12.0F), go = ease((t - 14.0F) / 4.0F);
            lean = mix(go, mix(back, lean, -0.5F), 0.34F);
            fore = mix(go, 0.9F * back, 0.22F);
            hind = mix(go, 0.7F * back, 0.1F);
            sweep = mix(go, 0.1F, 0.85F);
            sweepHind = mix(go, 0.1F, 0.5F);
            legs = mix(go, legs, 1.25F);
            head = -0.2F;
            bob *= 1.0F - go;
         }
         case SHAKE -> {
            // hangs in the air and shivers till the dust flies
            float a = ease(t / 8.0F) * (1.0F - ease((t - 34.0F) / 8.0F));
            fore = mix(a, fore, 0.35F + 0.28F * sin(age * 3.1F));
            hind = mix(a, hind, 0.2F + 0.24F * sin(age * 3.1F + 1.0F));
            roll = 0.12F * a * sin(age * 2.3F);
            lean = mix(a, lean, -0.25F);
            feelers = mix(a, feelers, 1.0F);
         }
         case DROP -> {
            // folds up high and comes down on all six
            float up = ease(t / 12.0F), down = ease((t - 16.0F) / 3.0F), rise = ease((t - 34.0F) / 12.0F);
            fore = mix(rise, mix(down, mix(up, fore, 1.45F), -0.15F), fore);
            hind = mix(rise, mix(down, mix(up, hind, 1.2F), -0.1F), hind);
            lean = mix(rise, mix(down, mix(up, lean, -0.35F), 0.1F), lean);
            legs = mix(rise, mix(down, legs, -0.1F), legs);
            spread = mix(rise, mix(down, 0.4F, 1.1F), 0.5F);
            bob *= 1.0F - up;
         }
         case FALLEN -> {
            float a = ease(t / 6.0F), heave = sin(age * 0.35F) * 0.05F;
            fore = mix(a, fore, -0.16F + heave);
            hind = mix(a, hind, -0.2F - heave);
            sweep = 0.25F;
            lean = mix(a, lean, 0.16F);
            roll = 0.22F * a;
            head = mix(a, head, 0.5F);
            tail = -0.1F + heave;
            legs = mix(a, legs, 1.3F);
            spread = 1.0F;
            bob = 0.0F;
            y = 7.0F * a;
            feelers = mix(a, feelers, 1.5F);
         }
         case DYING -> {
            // beats and beats, each time a little less
            float left = 1.0F - ease(t / 110.0F);
            fore = -0.1F + left * (0.45F + 0.55F * sin(age * 0.95F));
            hind = -0.15F + left * (0.3F + 0.45F * sin(age * 0.95F - 0.8F));
            sweep = 0.2F;
            lean = -0.35F * left + 0.1F;
            roll = 0.3F * sin(t * 0.13F) * left;
            legs = 1.0F + 0.25F * sin(age * 0.7F) * left;
            y = 6.0F * ease(t / 14.0F);
            bob *= left;
         }
         default -> {
         }
      }
      b.move("thorax", 0.0F, y - bob, z);
      b.turn("thorax", lean, 0.0F, roll);
      b.turn("belly", -lean * 0.35F + tail * 0.6F, 0.0F, 0.0F);
      b.turn("tail", tail, 0.0F, 0.0F);
      b.turn("head", head - lean * 0.6F, 0.0F, 0.0F);
      b.turn("feeler_right", feelers, -0.3F, -0.42F);
      b.turn("feeler_left", feelers, 0.3F, 0.42F);
      b.turn("fore_right", 0.0F, sweep, fore);
      b.turn("fore_left", 0.0F, -sweep, -fore);
      b.turn("hind_right", 0.0F, sweepHind, hind);
      b.turn("hind_left", 0.0F, -sweepHind, -hind);
      b.show("tongue", tongue > 0.05F);
      b.show("coil", tongue <= 0.05F);
      b.size("tongue", 1.0F, Math.max(0.05F, tongue), 1.0F);
      b.turn("tongue", -lean * 0.4F - 0.15F, 0.0F, 0.0F);
      for (int side = -1; side <= 1; side += 2) {
         for (int i = 0; i < 3; i++) {
            String s = (side < 0 ? "leg_right" : "leg_left") + i;
            float sway = 0.06F * sin(age * 0.3F + i * 1.7F + side);
            b.turn(s, legs * 1.1F + (i - 1) * 0.42F * (1.0F - legs * 0.5F) - lean * 0.5F + sway, 0.0F, -side * spread);
            b.turn(s + "_foot", legs * 0.9F + 0.1F, 0.0F, side * spread * 0.85F);
         }
      }
   }
}
