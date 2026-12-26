package com.sololeveling.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.sololeveling.FloorMob;
import com.sololeveling.FloorProp;
import com.sololeveling.GateB1;
import com.sololeveling.GateB1Court;
import com.sololeveling.GateB1Queen;
import com.sololeveling.GateLord;
import com.sololeveling.GateRoll;
import org.joml.Vector3f;

/** How the Amber Court moves and what its air looks like: gold until she is kept, then a winter morning. */
final class GateB1Art extends FloorArt {
   private static final String[] SIDES = {"L", "R"};
   private static String[][] only;

   // ---------------------------------------------------------------- creatures

   @Override
   void pose(FloorMob mob, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int act, float t, float walk, float step, float dying) {
      float swing = sin(step * 6.2832F) * 28 * walk;
      if (act == FloorMob.WAKE && mob.flag(0) && !shape.equals("queen")) {
         // down out of a cell, on a thread
         stack.translate(0, 7 * (1 - ramp(t, 0, 18)), 0);
      }
      switch (shape) {
         case "usher" -> usher(p, stack, age, act, t, swing, dying);
         case "cupbearer" -> cupbearer(p, stack, age, act, t, swing, dying, mob.form());
         case "chandler" -> chandler(mob, p, stack, age, act, t, swing, dying);
         case "sealer" -> sealer(p, stack, age, act, t, swing, dying);
         case "queen" -> queen(mob, p, stack, age, act, t, dying);
         default -> {
         }
      }
   }

   private static void usher(DeepArt.Pose p, PoseStack stack, float age, int act, float t, float swing, float dying) {
      float bow = 0, arm = 0, fly = 0, abd = 0;
      p.turn("legL", swing, 0, 0).turn("legR", -swing, 0, 0).turn("shinL", Math.max(0, -swing), 0, 0).turn("shinR", Math.max(0, swing), 0, 0);
      switch (act) {
         case FloorMob.SLEEP -> bow = 42 + 2 * sin(age * 0.05F);
         case FloorMob.WAKE -> bow = 42 * (1 - ramp(t, 4, 18));
         case FloorMob.REEL, GateB1Court.Usher.OPEN -> bow = -18 + 4 * sin(age * 0.6F);
         case GateB1Court.Usher.NEEDLE -> {
            arm = 35 * hold(t, 0, 8, 12, 14) - 85 * hold(t, 12, 15, 18, 25);
            bow = -8 * hold(t, 0, 8, 12, 14) + 22 * hold(t, 12, 15, 18, 25);
         }
         case GateB1Court.Usher.TAILS -> {
            bow = 40 * hold(t, 0, 7, 12, 15);
            fly = 1 - ramp(t, 28, 34);
            arm = -100 * hold(t, 20, 27, 32, 42);
         }
         case GateB1Court.Usher.LAST -> {
            abd = -95 * ramp(t, 4, 18);
            fly = 1;
            bow = -14 * ramp(t, 0, 12);
            p.hide("cane");
         }
         default -> bow = 2 * sin(age * 0.08F);
      }
      bow += 80 * ramp(dying, 0, 0.6F);
      stack.translate(0, -0.45F * ramp(dying, 0.3F, 0.9F), 0);
      p.turn("torso", bow, 0, 0).turn("head", -bow * 0.3F, 0, 0).turn("armR", arm - swing * 0.4F, 0, 0).turn("foreR", arm * 0.35F, 0, 0).turn("armL", swing * 0.4F - bow * 0.5F, 0, 0).turn("abd", abd, 0, 0);
      float buzz = fly * (35 + 22 * sin(age * 2.4F));
      p.turn("tailL", fly * 25, 0, buzz).turn("tailR", fly * 25, 0, -buzz);
   }

   private static void cupbearer(DeepArt.Pose p, PoseStack stack, float age, int act, float t, float swing, float dying, int form) {
      float full = Math.clamp((4 - form) / 3.0F, 0.12F, 1.0F), arm = 0, squash = 0.02F * sin(age * 0.12F);
      for (int i = 0; i < 4; i++) {
         p.turn("leg" + i, i == 0 || i == 3 ? swing : -swing, 0, 0);
      }
      switch (act) {
         case FloorMob.SLEEP -> p.turn("head", 25, 0, 0);
         case GateB1Court.Cupbearer.LADLE -> arm = 70 * hold(t, 0, 14, 16, 20) - 75 * hold(t, 16, 20, 26, 38);
         case GateB1Court.Cupbearer.TOP_UP -> arm = -95 * hold(t, 0, 8, 28, 36);
         case GateB1Court.Cupbearer.SHOVE -> squash = -0.18F * hold(t, 0, 10, 12, 14) + 0.25F * hold(t, 12, 15, 17, 26);
         case GateB1Court.Cupbearer.REFILL -> {
            arm = 25 + 20 * sin(t * 0.25F);
            p.turn("body", 10, 0, 0);
         }
         case GateB1Court.Cupbearer.FLAT -> {
            float k = hold(t, 0, 6, 34, 40);
            stack.translate(0, 1.2F * k, 0);
            stack.mulPose(com.mojang.math.Axis.XP.rotationDegrees(-170 * k));
            for (int i = 0; i < 4; i++) {
               p.turn("leg" + i, 25 * sin(age * 0.9F + i * 1.6F), 0, 0);
            }
         }
         case FloorMob.REEL, GateB1Court.Usher.OPEN -> p.turn("body", -14, 0, 5 * sin(age * 0.5F));
         default -> {
         }
      }
      // swelling, then gone
      float swell = 1 + 0.45F * ramp(dying, 0, 0.62F);
      if (dying > 0.66F) {
         p.hide("body");
      }
      p.turn("armR", arm, 0, 0).size("body", swell * (1 + squash), swell * (1 - squash), swell * (1 + squash));
      p.size("honey", 0.55F + 0.45F * full, full, 0.55F + 0.45F * full).turn("swim", 0, age * 1.5F, 0).size("swim", 1, full, 1);
      if (form >= 4) {
         p.hide("cup");
      }
   }

   private static void chandler(FloorMob mob, DeepArt.Pose p, PoseStack stack, float age, int act, float t, float swing, float dying) {
      p.turn("legL", swing * 0.8F, 0, 0).turn("legR", -swing * 0.8F, 0, 0);
      boolean bare = mob.flag(GateB1Court.Chandler.BARE);
      float lean = 0, plate = 0, flame = 1, arm = 0;
      switch (act) {
         case FloorMob.SLEEP -> {
            lean = 14;
            flame = 0.4F;
         }
         case GateB1Court.Chandler.DOOR -> {
            lean = -14 * hold(t, 0, 14, 18, 20) + 24 * hold(t, 18, 21, 28, 40);
            plate = -16 * hold(t, 0, 14, 18, 20);
            flame = 1 + 0.9F * hold(t, 0, 10, 20, 28);
            arm = bare ? -90 * hold(t, 4, 16, 20, 30) : 0;
         }
         case GateB1Court.Chandler.WALL -> plate = 26 * (hold(t, 0, 1, 3, 7) + hold(t, 11, 13, 15, 20)) - 18 * hold(t, 6, 10, 11, 13);
         case GateB1Court.Chandler.WICKS -> {
            lean = 30 * hold(t, 0, 14, 22, 34);
            flame = 1 + 1.6F * hold(t, 0, 14, 22, 30);
         }
         case FloorMob.REEL, GateB1Court.Usher.OPEN -> lean = -12 + 3 * sin(age * 0.5F);
         default -> lean = 1.5F * sin(age * 0.06F);
      }
      p.turn("body", lean + 24 * ramp(dying, 0.5F, 1), 0, 0).turn("plate", plate, 0, 0).turn("armL", arm, 0, 0).turn("armR", arm, 0, 0);
      stack.translate(0, -1.7F * ramp(dying, 0.55F, 1), 0);
      for (int i = 0; i < 5; i++) {
         float f = dying * 6 > i + 0.5F ? 0.01F : flame * (0.9F + 0.18F * sin(age * 0.7F + i * 2));
         p.size("flame" + i, Math.min(1.3F, f), f, Math.min(1.3F, f));
      }
      if (bare) {
         p.hide("plate");
      }
      if (!mob.flag(GateB1Court.Chandler.CRACK1)) {
         p.hide("crack1");
      }
      if (!mob.flag(GateB1Court.Chandler.CRACK2)) {
         p.hide("crack2");
      }
   }

   private static void sealer(DeepArt.Pose p, PoseStack stack, float age, int act, float t, float swing, float dying) {
      float arm = 0, side = 0, lean = 0, left = 0;
      switch (act) {
         case FloorMob.SLEEP -> arm = -70 + 6 * sin(age * 0.07F);
         case FloorMob.WAKE -> arm = -70 * (1 - ramp(t, 10, 36));
         case GateB1Court.Sealer.STAMP -> {
            arm = -150 * hold(t, 0, 16, 20, 24) - 42 * hold(t, 20, 24, 52, 56);
            lean = -12 * hold(t, 0, 16, 20, 24) + 22 * hold(t, 20, 24, 50, 56);
         }
         case GateB1Court.Sealer.CROSS -> {
            arm = -60 * hold(t, 0, 10, 38, 46);
            side = -65 * hold(t, 0, 13, 16, 19) + 75 * hold(t, 16, 19, 27, 30) - 60 * hold(t, 28, 31, 36, 46);
         }
         case GateB1Court.Sealer.SEALED -> left = -80 * hold(t, 0, 14, 34, 46);
         case GateB1Court.Sealer.HOLDS -> {
            left = -80;
            arm = -140 * hold(t, 14, 34, 37, 41);
         }
         case GateB1Court.Sealer.DRIP -> side = 9 * sin(t * 1.5F) * hold(t, 0, 6, 24, 30);
         case FloorMob.REEL, GateB1Court.Usher.OPEN -> lean = 20;
         default -> {
         }
      }
      float melt = ramp(dying, 0, 0.6F);
      p.turn("body", lean, side * 0.5F, 0).turn("armR", arm, side * 0.5F, 0).turn("armL", left, 0, 0);
      p.size("robe", 1 + 0.35F * melt, 1 - 0.93F * melt, 1 + 0.35F * melt).move("body", 0, -1.75F * melt, 0).size("body", 1 + 0.2F * melt, 1 - 0.9F * melt, 1 + 0.2F * melt);
      p.turn("old", 82 * ramp(dying, 0.75F, 1), 0, 0).move("old", 0, -0.75F * ramp(dying, 0.75F, 1), 0);
      if (dying == 0) {
         p.hide("old");
      }
      for (int i = 0; i < 8; i++) {
         p.turn("hem" + i, 4 * sin(age * 0.1F + i) + swing * 0.3F, 0, 0);
      }
   }

   // ---------------------------------------------------------------- Quessith

   private static void queen(FloorMob mob, DeepArt.Pose p, PoseStack stack, float age, int act, float t, float dying) {
      float fold = 0, spread = 0, beat = 5, lean = 0, tail = 0, armX = 0, armL = 0, armR = 0, down = 0, head = 0, hands = 0;
      switch (act) {
         case FloorMob.SLEEP -> fold = 1;
         case FloorMob.WAKE -> {
            fold = 1 - ramp(t, 36, 56);
            beat = 3 + 5 * ramp(t, 56, 62);
            head = 28 * (1 - ramp(t, 18, 30));
         }
         case GateB1Queen.REAP -> {
            armX = -45 * hold(t, 0, 10, 34, 44);
            armR = -50 * hold(t, 0, 13, 15, 18) + 85 * hold(t, 15, 19, 26, 34);
            armL = 50 * hold(t, 8, 27, 29, 32) - 85 * hold(t, 29, 33, 36, 44);
            lean = 14 * hold(t, 14, 19, 34, 40);
         }
         case GateB1Queen.STING -> {
            tail = -26 * ramp(t, 0, 18) - 6 * ramp(t, 20, 23);
            lean = -24 * ramp(t, 4, 20);
         }
         case GateB1Queen.DESCENT -> {
            float dive = mob.flag(GateB1Queen.PLUNGE) ? 1 : 0;
            fold = 0.55F * dive;
            beat = dive > 0 ? 0 : 14;
            armX = -30;
         }
         case GateB1Queen.SUP -> {
            lean = 12;
            head = 12;
            hands = -40;
         }
         case GateB1Queen.DECREE -> armR = 0;
         case GateB1Queen.GALE -> {
            spread = 18 * hold(t, 24, 50, 94, 98);
            beat = t > 54 ? 26 : 5;
            armX = 18;
         }
         case GateB1Queen.KEPT -> {
            armL = 50 * ramp(t, 0, 18) - 80 * ramp(t, 26, 31);
            armR = -50 * ramp(t, 0, 18) + 80 * ramp(t, 26, 31);
            armX = -40;
            hands = -60 * ramp(t, 0, 18);
         }
         case GateB1Queen.HOLDS -> {
            armX = -50;
            armL = -30;
            armR = 30;
            hands = -50;
         }
         case GateB1Queen.MIRED -> {
            down = ramp(t, 0, 5);
            beat = 0;
         }
         case GateB1Queen.OPEN, FloorMob.REEL -> {
            down = mob.flag(GateB1Queen.DOWN) ? 0.6F * ramp(t, 0, 6) : 0;
            spread = -14;
            head = 16;
            beat = 3;
         }
         case GateLord.TURN -> {
            spread = 14;
            beat = 24;
            lean = -16 * hold(t, 0, 10, 46, 60);
            head = -20 * hold(t, 0, 10, 46, 60);
         }
         default -> {
         }
      }
      if (act == GateB1Queen.DECREE) {
         p.turn("armR", -65 * hold(t, 0, 20, 118, 128), 0, 0);
      }
      if (mob.flag(GateB1Queen.GOWN)) {
         spread += 12;
      }
      spread -= 30 * dying;
      head += 24 * dying;
      figure(p, stack, age, fold, spread, beat * (1 - dying), lean, tail, armX + 25 * dying, armL, armR, down, head, hands);
      if (act == GateB1Queen.MIRED) {
         // one pair after another tears loose
         int free = mob.flag(GateB1Queen.SHAKES) ? 4 : (int)(t / 20);
         for (int i = 0; i < 4; i++) {
            float z = i < free ? 20 * sin(age * 1.6F + i) : -48 + i * 14;
            p.turn("wL" + i, 0, 0, z).turn("wR" + i, 0, 0, -z);
         }
      }
      if (mob.flag(GateB1Queen.LOOSE)) {
         p.hide("point").turn("ruff", -28 + 4 * sin(age * 0.2F), 0, 9);
      }
      if (act == FloorMob.SLEEP || act == FloorMob.WAKE && t < 20) {
         p.mode("eyeL", 1).mode("eyeR", 1);
      }
   }

   /** Her body for whatever she does, alive, asleep on her comb, or kept. */
   private static void figure(DeepArt.Pose p, PoseStack stack, float age, float fold, float spread, float beat, float lean, float tail, float armX, float armL, float armR, float down, float head, float hands) {
      stack.translate(0, 0.12F * sin(age * 0.09F) * (1 - down) * (1 - fold) - 3.1F * down, 0);
      p.turn("body", lean + 26 * down, 0, 0).turn("head", head, 0, 0);
      for (int i = 0; i < 6; i++) {
         p.turn("ab" + i, tail + 15 * down + 1.6F * sin(age * 0.07F - i * 0.7F), 0, 0);
      }
      for (int i = 0; i < 4; i++) {
         float z = spread * (1 - i * 0.25F) + beat * sin(age * (0.9F + beat * 0.05F) + i * 0.8F) - fold * (92 - i * 22), y = -112 * fold;
         p.turn("wL" + i, 0, y, z).turn("wR" + i, 0, -y, -z);
      }
      p.turn("armL", armX, armL, 0).turn("armR", armX, armR, 0);
      for (String n : SIDES) {
         p.turn("fold" + n, hands + 3 * sin(age * 0.11F), 0, 0).turn("ant" + n, 5 * sin(age * 0.13F), 0, 0).turn("leg" + n, 3 * sin(age * 0.06F), 0, 0);
      }
   }

   // ---------------------------------------------------------------- things

   @Override
   void pose(FloorProp prop, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int state, float since) {
      float clock = prop.level().getGameTime() % 72000L + partial;
      switch (shape) {
         case "hall" -> hall(p, clock, state, since);
         case "queen" -> {
            float open = state >= 2 ? ramp(since, 0, 14) : 0, drawn = state == 3 ? ramp(since, 0, 18) : 0;
            float fold = state == 0 ? 1 : drawn, live = state == 0 ? clock * 0.5F : 0;
            // from slack, as she died, to asleep once more
            figure(p, stack, live, fold, state == 0 ? 0 : -30 * (1 - drawn), 0, 0, 0, state == 0 ? 0 : 25 * (1 - drawn), 0, 0, 0, state == 0 ? 28 : state == 1 ? 24 : 24 - 44 * (state == 2 ? open : 1 - drawn), state >= 2 ? -35 * (state == 2 ? open : 1) : 0);
            p.hide("drop").mode("eyeL", state == 2 ? 0 : 1).mode("eyeR", state == 2 ? 0 : 1);
         }
         case "comb", "comblet" -> {
            for (int i = 0; i < 5; i++) {
               p.turn("c" + i, 0.7F * sin(clock * 0.013F + state), 0, 0.5F * sin(clock * 0.017F + state * 2));
            }
         }
         case "larder" -> {
            boolean gone = state == 6 || state == 8;
            float beat = 1 + 0.025F * sin(clock * 0.08F);
            p.size("honey", beat, 1, beat).mode("whole", gone ? 3 : 0).mode("stump", gone ? 0 : 3).mode("honey", state >= 6 ? 3 : 0).mode("dull", state == 7 ? 0 : 3);
            for (int c = 1; c <= 5; c++) {
               p.mode("crack" + c, state >= c && state < 6 ? 0 : 3);
            }
         }
         case "seventh" -> {
            if (state == 1) {
               p.turn("cap", 0, 0, -65 * ramp(since, 0, 6)).move("cap", 0, -6.6F * Math.min(1, (float)Math.pow(Math.max(0, since - 6) / 8, 2)), 0.9F * ramp(since, 6, 14));
            }
         }
         case "young" -> young(p, stack, clock, state, since);
         case "lid" -> {
            float open = state == 1 ? -108 * ramp(since, 0, 24) : 0;
            for (int i = 0; i < 6; i++) {
               p.turn("r" + i, 0, 60 * i, 0).turn("l" + i, open + (state == 2 ? 4 * sin(clock * 1.7F + i * 2) : 0), 0, 0);
            }
         }
         case "film" -> {
            float run = state == 1 ? ramp(since, 0, 40) : 0;
            p.size("film", 1 + 0.1F * run, Math.max(0.02F, 1 - run), 1 + 0.8F * run).size("runs", 1, 1, 1 + run);
            if (run >= 1) {
               p.hide("film");
            }
         }
         case "waxwall" -> {
            float up = state == 0 ? ramp(since, 0, 7) : 1;
            p.size("wall", 1, Math.max(0.02F, up), 1).mode("crack1", state >= 1 ? 0 : 3).mode("crack2", state >= 2 ? 0 : 3);
         }
         case "piece" -> {
            float left = 1 - Math.min(1, since / 40);
            stack.translate(0, 45 * (1 - (1 - left) * (1 - left)), 0);
            p.turn("piece", 14 * left * sin(since * 0.2F), 50 * left, 0);
         }
         case "crooked" -> {
            if (state == 1) {
               p.turn("cap", 104 * ramp(since, 0, 16), 0, 0);
            }
         }
         case "tap" -> {
            float turned = state == 0 ? 0 : 120 * (state - 1 + ramp(since, 0, 14));
            p.turn("wheel", 0, 0, turned).mode("pale", state >= 3 ? 0 : 3).mode("pipe", state >= 3 ? 3 : 0);
         }
         case "opencell" -> {
            float hurt = state > 20 ? 0 : 1 - state / 20.0F, glow = (1 - 0.8F * hurt) * (1 + 0.05F * sin(clock * 0.1F));
            for (int k = 0; k < 6; k++) {
               // they press it shut, petal by petal
               double a = Math.PI / 3 * k;
               p.turn("petal" + k, -(float)Math.sin(a) * 42 * hurt, 0, (float)Math.cos(a) * 42 * hurt);
            }
            p.size("glow", glow, 1, glow).mode("glow", hurt > 0.7F ? 1 : 0).move("small", 0, 0.03F * sin(clock * 0.1F), 0);
            if (state > 20) {
               p.hide("small");
            }
         }
         case "lake" -> stack.translate(0, 1.5F * Math.clamp((state - 1 + Math.min(1, since / 200)) / 102, 0.0F, 1.0F) + 0.03F * sin(clock * 0.03F), 0);
         case "pale" -> {
            for (int k = 0; k < 4; k++) {
               p.mode("ring" + k, since > 3 + k * 4 ? 0 : 3);
            }
            p.mode("canal", since > 20 ? 0 : 3);
         }
         case "kept" -> kept(p, clock, state, since);
         case "swarm" -> {
            float wide = state == 0 ? 26 : 16;
            for (int i = 0; i < 12; i++) {
               float q = Math.max(0, since - i * 2), a = i * 0.5236F + q * 0.035F, r = wide * (1 - ramp(q, 0, 46)), y = q * q * 0.022F;
               p.move("s" + i, r * (float)Math.cos(a), y, r * sin(a)).turn("s" + i, 0, q * 4, 0);
               if (q <= 0 || y > 90) {
                  p.hide("s" + i);
               }
            }
         }
         case "day" -> p.size("day", 1, state / 12.0F / prop.size() * ramp(since, 0, 16), 1);
         default -> {
         }
      }
   }

   private static void hall(DeepArt.Pose p, float clock, int state, float since) {
      if (only == null) {
         only = new String[][] {GateB1.only(0), GateB1.only(1)};
      }
      for (String bone : only[1 - (state & 1)]) {
         p.hide(bone);
      }
      boolean ending = state >= 2, set = ending && since > 32;
      // once it has set, everything stands as it was that moment
      float run = set ? clock - since + 32 : clock;
      for (int i = 0; i < 7; i++) {
         float length = i < 5 ? 59 : 47.5F;
         for (int k = 0; k < 3; k++) {
            float at = (run * 0.11F + length * k / 3 + i * 7) % length;
            p.move("bead" + i + "_" + k, 0, -Math.max(0, at), 0);
         }
         if (ending) {
            p.turn("rope" + i, 6 * ramp(since, 0, 24), 0, i % 2 == 0 ? 5 * ramp(since, 0, 24) : -5 * ramp(since, 0, 24));
         }
         if (set) {
            p.mode("rope" + i, 1);
            for (int k = 0; k < 3; k++) {
               p.mode("bead" + i + "_" + k, 1);
            }
         } else {
            float w = 1 + 0.06F * sin(clock * 0.05F + i);
            p.size("rope" + i, w, 1, w);
         }
      }
      for (int i = 0; i < 3; i++) {
         float w = set ? 1 : 1 + 0.12F * sin(clock * 0.3F + i * 2);
         p.size("a" + (state & 1) + "_pour" + i, w, 1, w);
      }
      if ((state & 1) == 0) {
         for (int i = 0; i < 5; i++) {
            for (int k = 0; k < 8; k++) {
               float b = 1 + 0.08F * sin(clock * 0.06F + i * 1.3F);
               p.size("a0_cradle" + i + "_" + k, b, b, b);
            }
         }
      }
   }

   private static void young(DeepArt.Pose p, PoseStack stack, float clock, int state, float since) {
      int what = state % 10;
      float far = state / 10 % 1000 / 4.0F, higher = state / 10000 / 4.0F - 32, wing = 45 * sin(clock * 2.6F);
      // its size is a quarter, so four of its own to a block
      if (what == 1) {
         float left = 1 - ramp(since, 2, 26);
         stack.translate(0, 4 * (higher * left + 2.5F * sin(left * 3.1416F)), 4 * far * left);
         wing *= left > 0.02F ? 1 : 0.1F;
      } else {
         stack.translate(sin(since * 0.3F) * 2, 4 * 0.075F * since * since, 0);
         if (since > 40) {
            stack.scale(0, 0, 0);
         }
      }
      for (int i = 0; i < 4; i++) {
         p.turn("wing" + i, 0, 0, i % 2 == 0 ? wing : -wing);
      }
   }

   private static void kept(DeepArt.Pose p, float clock, int state, float since) {
      float up = state == 0 ? ramp(since, 2, 28) : 1, foot = state == 0 ? ramp(since, 0, 8) : 1, lid = state == 0 ? ramp(since, 22, 29) : 1;
      p.size("foot", Math.max(0.05F, foot), Math.max(0.05F, foot), Math.max(0.05F, foot)).size("posts", 1, Math.max(0.02F, up), 1).size("lid", Math.max(0.02F, lid), 1, Math.max(0.02F, lid)).size("flaws", 1, Math.max(0.02F, up), 1);
      if (state == 0) {
         p.move("flaws", 0, 0.15F * sin(clock * 0.2F), 0);
      }
      if (lid < 0.03F) {
         p.hide("lid");
      }
   }

   // ---------------------------------------------------------------- its air

   private static float winter() {
      return mood() == GateB1.WINTER ? ramp(moodSince(), 0, 60) : 0;
   }

   private static float hush() {
      return mood() == GateB1.HUSH ? ramp(moodSince(), 0, 16) : 0;
   }

   private static boolean red() {
      GateRoll.Roll roll = roll();
      return roll != null && roll.red();
   }

   private static int blend(int a, int b, float k) {
      int out = 0;
      for (int s = 0; s <= 16; s += 8) {
         out |= Math.round((a >> s & 255) + ((b >> s & 255) - (a >> s & 255)) * k) << s;
      }
      return out;
   }

   @Override
   void sky(GateSky sky) {
      float w = winter();
      sky.dome(blend(0x3A1E04, 0xB8C4D4, w), blend(0x5A3208, 0xC8D4E2, w), blend(0x7A480E, 0xE4ECF4, w), blend(0x5A3208, 0xC4D6EA, w), blend(0x3A1E04, 0xDCE8F6, w));
   }

   @Override
   int fog() {
      return blend(red() ? 0x6A2408 : 0x5A3208, 0xAEBDD0, winter());
   }

   @Override
   float fogNear() {
      return 40 + 20 * winter();
   }

   @Override
   float fogFar() {
      return 190 + 70 * winter();
   }

   @Override
   void light(float lit, float sky, Vector3f colours) {
      GateRoll.Roll roll = roll();
      float dim = 1 - 0.35F * hush() - (mood() == GateB1.LAST_AUDIENCE ? 0.3F * ramp(moodSince(), 0, 40) : 0) - (roll != null && roll.twist() == GateRoll.Twist.DARKNESS ? 0.3F : 0), w = winter();
      dim = Math.max(0.45F, dim) * (1 - w) + w;
      colours.set(((0.70F + 0.45F * lit) * (1 - w) + (0.62F + 0.35F * lit) * w) * dim, ((0.52F + 0.42F * lit) * (1 - w) + (0.68F + 0.35F * lit) * w) * dim, ((0.32F + 0.34F * lit) * (1 - w) + (0.80F + 0.35F * lit) * w) * dim);
   }
}
