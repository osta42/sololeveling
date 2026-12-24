package com.sololeveling.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.sololeveling.Floor01Mobs;
import com.sololeveling.FloorMob;
import com.sololeveling.FloorProp;
import net.minecraft.client.Minecraft;
import org.joml.Vector3f;

/** How the Admitting Hall moves: who waits in it, the bell nobody rang, the board that turns ({@code Floor01}). */
final class Floor01Art extends FloorArt {
   private static final float U = 1 / 16.0F;
   private static final int[][] SHOWN = {{4, 8, 1, 1, 2}, {4, 8, 1, 1, 3}, {0, 0, 0, 0, 1}};
   private static final int[][] CUT = {{4, 0}, {8, 0}, {1, 0}, {1, 0}, {2, 3, 1}};
   /** 0 while the hall only waits, 1 once the bell has rung. Read from the hall itself, so it is right for whoever joins. */
   private static float tense;

   // ---------------------------------------------------------------- its air

   @Override
   int fog() {
      return 0x4A4740;
   }

   @Override
   float fogNear() {
      return 70.0F - 15.0F * tense;
   }

   @Override
   float fogFar() {
      return 150.0F - 30.0F * tense;
   }

   @Override
   void light(float lit, float sky, Vector3f colours) {
      float down = 1.0F - 0.08F * tense;
      colours.set((0.30F + 0.95F * lit) * down, (0.29F + 0.88F * lit) * down, 0.27F + 0.70F * lit);
   }

   // ---------------------------------------------------------------- who lives there

   @Override
   void pose(FloorMob mob, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int act, float t, float walk, float step, float dying) {
      switch (shape) {
         case "clerk" -> clerk(mob.getId(), p, age, act, t, walk, step, dying);
         case "porter" -> porter(mob.form() < 2, p, age, act, t, walk, step, dying);
         default -> waiting(mob.getId(), Minecraft.getInstance().gameRenderer.getMainCamera().getPosition().distanceTo(mob.position()), p, age, act, t, walk, step, dying);
      }
   }

   /** A blow taken: quick to come, slow to go. */
   private static float reel(float t) {
      return hold(t, 0, 3, 7, 22);
   }

   static void waiting(int id, double far, DeepArt.Pose p, float age, int act, float t, float walk, float step, float dying) {
      float own = id * 1.7F;
      boolean asleep = act == FloorMob.SLEEP && dying == 0, waking = act == FloorMob.WAKE;
      // seated 1, on its feet 0: it slides forward off the bench before it turns round
      float sit = asleep ? 1 : waking ? 1 - ramp(t, 12, 28) : 0, back = asleep ? 1 : waking ? 1 - ramp(t, 10, 20) : 0;
      float up = asleep ? 0 : waking ? ramp(t, 0, 10) : 1;
      p.move("all", 0, -0.30F * sit, -0.93F * back);
      for (int side = -1; side <= 1; side += 2) {
         String q = side < 0 ? "R" : "L";
         p.turn("leg" + q, -78 * sit, 0, side * 3 * sit).turn("shin" + q, 84 * sit, 0, 0).turn("foot" + q, -6 * sit, 0, 0);
      }
      p.turn("skirtF", -66 * sit, 0, 0).turn("skirtB", 20 * sit, 0, 0).size("skirtB", 1, 1 - 0.55F * sit, 1);
      float push = waking ? hold(t, 10, 16, 18, 29) : 0;
      p.turn("body", -5 * sit + 30 * push, 0, 0);
      p.turn("head", 24 * (1 - up) - 14 * push + (waking ? -10 * hold(t, 2, 10, 14, 26) : 0), 0, (own % 3 < 1 ? 7 : -4) * (1 - up));
      // the ticket is held up beside the ear; the other hand lies in the lap
      float raised = asleep ? 1 : waking ? 1 - ramp(t, 8, 22) : 0, armR = -22 * raised, foreR = -140 * raised;
      p.turn("armR", armR, 0, 4 * raised).turn("foreR", foreR, 0, 0).turn("armL", -24 * sit, 0, 0).turn("foreL", -42 * sit, 0, -12 * sit);
      if (waking && t > 2) {
         // let go of: it drops straight down, however the hand is turned
         float fall = ramp(t, 2, 15), turned = (float)Math.toRadians(armR + foreR + 30 * push - 5 * sit);
         p.move("ticket", 0.05F * sin(t), -(float)Math.cos(turned) * fall * 1.75F, (float)Math.sin(turned) * fall * 1.75F).turn("ticket", 70 * fall, 140 * fall, 24 * sin(t * 0.7F));
      }
      if (!asleep && !(waking && t < 24)) {
         p.hide("ticket");
      }
      // under the seat its tag is still bright: that is how the living tell it from the settled
      boolean seated = asleep || waking && t < 13;
      p.hide(seated ? "tag" : "tagS");
      if (asleep) {
         float beat = (age + own * 9) % 74, shine = hold(beat, 0, 3, 4, 15);
         if (shine > 0.02F) {
            float s = shine * Math.clamp((float)far / 14.0F, 0.55F, 3.2F);
            p.size("glint", s, s, 1).turn("glint", 0, 0, 40 * shine);
         } else {
            p.hide("glint");
         }
         p.turn("tagS", 0, 9 * sin(age * 0.021F + own), 0);
         // the head sinks and is caught again, as it is in any waiting room
         float nod = (age + own * 31) % 260;
         p.turn("head", 9 * hold(nod, 0, 90, 96, 101), 0, 0);
      } else {
         p.hide("glint");
      }
      boolean dead = dying > 0;
      p.hide(dead && dying > 0.4F ? "tagB" : "tagG");
      if (asleep || waking) {
         return;
      }
      // on its feet: it leans, and the foot with the tag drags
      float go = walk, a = sin(step), b = sin(step + 1.5708F);
      p.move("all", 0, 0.02F * go * (Math.abs(b) - 0.5F), 0).turn("all", 0, 0, 3.4F * go * a);
      p.turn("legL", -30 * go * a, 0, 0).turn("shinL", 30 * go * Math.max(0, b), 0, 0);
      p.turn("legR", 20 * go * a + 5 * go, 0, 0).turn("shinR", 9 * go, 0, 0).turn("footR", 22 * go * Math.max(0, a) + 6 * go, 14, 0);
      p.turn("tag", -(20 * go * a + 14 * go) - (22 * go * Math.max(0, a) + 6 * go), 16 * sin(step * 0.5F) * go, 0);
      p.turn("skirtF", -12 * go * Math.abs(a), 0, 3 * a * go).turn("skirtB", 10 * go + 5 * go * b, 0, 2 * a * go);
      float idle = sin(age * 0.05F + own);
      p.turn("body", 7 + 3 * go, 4 * go * a, 1.6F * idle).turn("head", 8, -4 * go * a, 9 + 3 * sin(age * 0.031F + own));
      p.turn("armR", -9 + 10 * go * a, 0, -4 - idle).turn("armL", -14 - 8 * go * a, 0, 5 + idle).turn("foreR", -12, 0, 0).turn("foreL", -20, 0, 0);
      p.turn("handR", 0, 0, 6).turn("handL", 0, 0, -6);
      switch (act) {
         case Floor01Mobs.REACH -> {
            float wind = hold(t, 0, 9, 12, 16), hit = hold(t, 13, 17, 20, 30), shake = wind * 2.5F * sin(t * 2.4F);
            p.turn("body", -16 * wind + 24 * hit, 0, shake).turn("head", -14 * wind - 16 * hit, 0, 0).move("all", 0, -0.06F * hit, -0.08F * wind + 0.16F * hit);
            for (int side = -1; side <= 1; side += 2) {
               String q = side < 0 ? "R" : "L";
               p.turn("arm" + q, 58 * wind - 92 * hit, side * -16 * hit, side * (26 * wind + 4 * hit)).turn("fore" + q, -34 * wind + 14 * hit, 0, 0).turn("hand" + q, 26 * wind - 30 * hit, 0, 0);
            }
            p.turn("legR", 16 * hit, 0, 0).turn("legL", -24 * hit, 0, 0).turn("shinL", 20 * hit, 0, 0);
         }
         case Floor01Mobs.FALL -> {
            // it tips as a board tips: slowly past its balance, then all at once
            float lean = 26 * ramp(t, 0, 20) + 62 * ramp(t, 19, 27), rise = ramp(t, 56, 70), reach = ramp(t, 6, 20), kneel = hold(t, 55, 61, 63, 70), flat = ramp(t, 22, 27) * (1 - rise);
            p.turn("root", lean * (1 - rise), 0, 0).move("root", 0, 0.17F * flat, 0);
            if (t > 27) {
               p.move("root", 0, 0.05F * (1 - ramp(t, 27, 33)) * Math.abs(sin((t - 27) * 0.9F)), 0);
            }
            p.turn("body", -9 * reach * (1 - rise) + 26 * kneel, 0, 0).turn("head", -34 * reach * (1 - flat) + 8 * flat, 0, 26 * flat);
            for (int side = -1; side <= 1; side += 2) {
               String q = side < 0 ? "R" : "L";
               p.turn("arm" + q, -128 * reach * (1 - rise) + 40 * kneel, 0, side * (6 + 12 * flat)).turn("fore" + q, 8 * reach - 26 * kneel, 0, 0).turn("leg" + q, -52 * kneel * (side < 0 ? 1 : 0.5F), 0, 0)
                  .turn("shin" + q, 70 * kneel, 0, 0).turn("foot" + q, 46 * flat, 0, 0);
            }
            // while it lies, only its fingers work
            p.turn("handR", 12 * flat * sin(t * 0.7F), 0, 0).turn("handL", 9 * flat * sin(t * 0.5F + 2), 0, 0);
         }
         case FloorMob.REEL -> {
            float hit = reel(t);
            p.turn("body", -26 * hit, 16 * hit, 6 * hit).turn("head", -22 * hit, 0, -18 * hit).turn("armR", -40 * hit, 0, -34 * hit).turn("armL", -30 * hit, 0, 40 * hit).turn("legL", 22 * hit, 0, 0).turn("shinL", 14 * hit, 0, 0)
               .turn("legR", -14 * hit, 0, 0).move("all", 0, -0.05F * hit, -0.1F * hit);
         }
         default -> {
         }
      }
      if (dead) {
         // its number is called: the tag goes green, the knees go, and what falls over is hardly more than clothes
         float knees = ramp(dying, 0.05F, 0.45F), over = ramp(dying, 0.45F, 0.75F), empty = ramp(dying, 0.72F, 1);
         p.move("all", 0, -0.45F * knees, 0).turn("body", 14 * knees - 10 * over, 0, 0).turn("head", 26 * knees - 44 * over, 0, 20 * over);
         for (int side = -1; side <= 1; side += 2) {
            String q = side < 0 ? "R" : "L";
            p.turn("leg" + q, -8 * knees, 0, side * 5 * knees).turn("shin" + q, 92 * knees, 0, 0).turn("foot" + q, 40 * knees, 0, 0).turn("arm" + q, 12 * knees - 50 * over, 0, side * 12 * over);
         }
         p.turn("tag", -130 * knees, 0, 0).turn("skirtF", -18 * knees, 0, 0).turn("skirtB", 40 * knees, 0, 0);
         p.turn("root", 82 * over, 0, 0).move("root", 0, 0.26F * over * (1 - empty) + 0.02F * empty, 0).size("root", 1 + 0.08F * empty, 1, 1 - 0.86F * empty);
      }
   }

   static void clerk(int id, DeepArt.Pose p, float age, int act, float t, float walk, float step, float dying) {
      float own = id * 2.3F;
      boolean dead = dying > 0, asleep = act == FloorMob.SLEEP && !dead, waking = act == FloorMob.WAKE;
      float jerk = waking ? 5 * hold(t, 9, 11, 26, 33) * sin(t * 1.9F) : 0, fold = asleep ? 1 : waking ? 1 - ramp(t, 8, 30) : dead ? ramp(dying, 0.08F, 0.55F) : 0;
      if (asleep || waking && t < 9 && ((int)t & 3) != 2 || dead && dying > 0.08F && (dying > 0.3F || ((int)(dying * 40) & 1) == 0)) {
         p.mode("lamp", 1);
      }
      // folded away like a rule, knees by its ears, lower than its counter
      p.move("all", 0, -14 * U * fold, 0).turn("body", 60 * fold + jerk, 0, jerk * 0.6F).turn("head", 40 * fold - jerk, 0, jerk);
      for (int side = -1; side <= 1; side += 2) {
         String q = side < 0 ? "R" : "L";
         p.turn("leg" + q, -120 * fold, side * 8 * fold, 0).turn("shin" + q, 140 * fold, 0, 0).turn("arm" + q, -50 * fold, 0, side * 10 * fold + jerk).turn("fore" + q, -62 * fold, 0, 0);
      }
      p.turn("ledger", -48 * fold, 0, 0);
      if (asleep) {
         p.turn("body", 0.8F * sin(age * 0.03F + own), 0, 0);
      }
      if (!dead) {
         for (int i = 0; i < 14; i++) {
            p.hide("leaf" + i);
         }
      }
      if (asleep || waking) {
         return;
      }
      float go = walk, a = sin(step), b = sin(step + 1.5708F);
      p.turn("legR", 30 * go * a, 0, 0).turn("legL", -30 * go * a, 0, 0).turn("shinR", 34 * go * Math.max(0, -b), 0, 0).turn("shinL", 34 * go * Math.max(0, b), 0, 0);
      p.move("all", 0, 0.03F * go * Math.abs(b), 0).turn("body", 4 * go, 3 * go * a, 1.2F * sin(age * 0.04F + own));
      p.turn("head", 3 * sin(age * 0.037F + own), 9 * sin(age * 0.023F + own), 6 * sin(age * 0.029F)).turn("ledger", 3 * sin(age * 0.06F) + 6 * go * b, 0, 3 * go * a);
      // between its attacks it writes, and turns the page when it is full
      boolean busy = act >= FloorMob.FIRST || act == FloorMob.REEL || dead;
      float page = (age + own * 5) % 90, writing = busy ? 0 : 1 - go;
      p.turn("page", 0, 0, busy ? 0 : 166 * ramp(page, 60, 76));
      p.turn("armL", -26, 0, -3).turn("foreL", -34 + writing * 3 * sin(age * 0.9F), writing * (-8 + 10 * sin(page * 0.21F)), -7).turn("handL", 0, 0, writing * 5 * sin(age * 1.3F));
      p.turn("armR", -4 - 12 * go * a, 0, -5).turn("foreR", -14, 0, 0);
      switch (act) {
         case Floor01Mobs.STAMP -> {
            float up = hold(t, 0, 9, 10, 12), down = hold(t, 10, 12, 17, 26), jolt = t > 12 ? (1 - ramp(t, 12, 22)) * sin((t - 12) * 1.7F) : 0;
            // the elbow goes out, the wrist turns over: its face comes flat down on the page
            p.turn("armR", -138 * up + 29 * down, -14 * down, 10 * up - 95 * down).turn("foreR", -22 * up - 110 * down, 15 * down, -10 * down).turn("handR", 20 * up + 39 * down, 0, 40 * down);
            p.turn("body", -12 * up + 16 * down, -10 * up, 0).turn("head", -14 * up + 14 * down + 5 * jolt, 0, 0).turn("ledger", 8 * down + 9 * jolt, 0, 0).move("ledger", 0, 0.05F * jolt, 0).move("all", 0, -0.04F * down, 0);
         }
         case Floor01Mobs.SLIPS -> {
            float tear = hold(t, 0, 7, 12, 15), fling = hold(t, 13, 17, 24, 42), rip = tear * sin(t * 1.6F);
            p.turn("armR", -30 * tear + 10 * fling, 0, 18 * tear).turn("foreR", -46 * tear, 0, 20 * tear);
            p.turn("armL", -20 * tear - 58 * fling, 46 * fling - 30 * tear, 40 * fling).turn("foreL", -30 * tear + 40 * fling, 0, 0).turn("handL", 0, 0, 20 * rip);
            p.turn("body", 10 * tear - 4 * fling, -28 * tear + 34 * fling, 0).turn("head", 12 * tear - 8 * fling, 20 * tear - 26 * fling, 0);
            p.turn("ledger", 5 * rip, 0, 4 * rip).turn("page", 0, 0, 80 * tear + 20 * rip);
            if (t > 14 && t < 34) {
               p.hide("page");
            }
         }
         case Floor01Mobs.HAND -> {
            float back = hold(t, 0, 7, 11, 15), hit = hold(t, 12, 15, 18, 28);
            p.turn("armR", 46 * back - 88 * hit, 0, -14 * back + 8 * hit).turn("foreR", -86 * back + 40 * hit, 0, 0).turn("handR", 18 * back - 52 * hit, 0, 0);
            p.turn("body", -6 * back + 18 * hit, -30 * back + 34 * hit, 0).turn("head", -6 * hit, 24 * back - 28 * hit, 0).turn("legL", -20 * hit, 0, 0).turn("legR", 18 * hit, 0, 0).move("all", 0, -0.04F * hit, 0.18F * hit);
         }
         case FloorMob.REEL -> {
            float hit = reel(t);
            p.turn("body", -24 * hit, -14 * hit, 8 * hit).turn("head", -26 * hit, 0, 24 * hit).turn("armR", -30 * hit, 0, -40 * hit).turn("armL", -40 * hit, 0, 44 * hit).turn("ledger", 40 * hit, 0, 14 * hit).turn("legR", -20 * hit, 0, 0)
               .turn("shinR", 24 * hit, 0, 0);
            if (t < 6 && ((int)t & 1) == 0) {
               p.mode("lamp", 1);
            }
         }
         default -> {
         }
      }
      if (dead) {
         // the light goes, it folds, and there was never anything in the clothes but forms
         float gone = 1 - ramp(dying, 0.45F, 0.68F);
         if (gone <= 0.01F) {
            p.hide("all");
         } else {
            p.size("all", 0.5F + 0.5F * gone, gone, 0.5F + 0.5F * gone).move("all", 0, -6 * U * (1 - gone), 0);
         }
         for (int i = 0; i < 14; i++) {
            String leaf = "leaf" + i;
            float from = 0.4F + i % 5 * 0.03F, on = Math.clamp((dying - from) / (0.9F - from), 0, 1), high = Floor01Mobs.leaf(i) * U * 0.5F;
            if (dying < from) {
               p.hide(leaf);
               continue;
            }
            float turn = i * 2.4F, out = 0.9F * (1 - (1 - on) * (1 - on));
            p.move(leaf, sin(turn) * out + 0.12F * sin(on * 9 + i) * (1 - on), -high * 2 + high * (1 - on * on) + (0.03F + i * 0.004F), sin(turn + 1.57F) * out);
            p.turn(leaf, 60 * (1 - on) * sin(on * 7 + i), i * 47 + 120 * on, 50 * (1 - on) * sin(on * 8 + i * 2));
         }
      }
   }

   static void porter(boolean pushes, DeepArt.Pose p, float age, int act, float t, float walk, float step, float dying) {
      boolean dead = dying > 0, asleep = act == FloorMob.SLEEP && !dead, waking = act == FloorMob.WAKE;
      float slump = asleep ? 1 : waking ? 1 - ramp(t, 6, 30) : 0;
      if (!pushes) {
         p.hide("trolley");
      } else {
         p.hide("belt0");
      }
      float go = walk, a = sin(step), b = sin(step + 1.5708F), roll = step * 70;
      boolean running = act == Floor01Mobs.RUN && t >= 36;
      if (running) {
         go = 1.25F;
         a = sin(t * 0.95F);
         b = sin(t * 0.95F + 1.5708F);
         roll = t * 47;
      }
      // at rest
      float breath = sin(age * 0.07F);
      p.turn("body", 4 + breath * 0.9F, 0, 0).turn("head", 6 - breath, asleep || waking ? 0 : 7 * sin(age * 0.021F), 0);
      // a walk like a door being carried
      p.turn("legR", 28 * go * a, 0, 0).turn("legL", -28 * go * a, 0, 0).turn("shinR", 38 * go * Math.max(0, -b), 0, 0).turn("shinL", 38 * go * Math.max(0, b), 0, 0);
      p.turn("apron", -16 * go * Math.abs(a), 0, 4 * go * a).move("all", 0, 0.05F * go * (Math.abs(b) - 0.5F), 0).turn("all", 0, 4 * go * a, 2.4F * go * b).turn("body", 5 * go, -4 * go * a, 0);
      float bent = 0;
      if (pushes) {
         // both hands on the bar
         p.turn("armR", -9, 0, 11).turn("armL", -9, 0, -11).turn("foreR", -20, 0, 4).turn("foreL", -20, 0, -4);
         for (int i = 0; i < 4; i++) {
            p.turn("wheel" + i, roll, 0, 0);
         }
         p.turn("lantern", 5 * sin(age * 0.08F) + 14 * go * b, 0, 4 * sin(age * 0.061F)).move("trolley", 0, 0.012F * go * sin(step * 3), 0);
      } else {
         bent = -14 + 14 * go * a;
         p.turn("armR", bent, 0, -7).turn("foreR", -12, 0, 0).turn("armL", -8 - 18 * go * a, 0, 8).turn("foreL", -24, 0, 0);
      }
      if (slump > 0) {
         p.turn("body", 24 * slump, 0, 5 * slump).turn("head", 30 * slump, 0, -8 * slump).move("all", 0, -0.06F * slump, -0.1F * slump).turn("legR", -9 * slump, 0, 0).turn("shinR", 18 * slump, 0, 0).turn("legL", -9 * slump, 0, 0)
            .turn("shinL", 18 * slump, 0, 0).turn("armR", -14 * slump, 0, 0).turn("armL", -14 * slump, 0, 0);
         if (asleep) {
            p.mode("lantern", 1);
         }
      }
      if (waking) {
         // he straightens one shoulder at a time, then tries the wheels
         float left = hold(t, 10, 16, 18, 25), right = hold(t, 15, 21, 23, 30), pull = hold(t, 24, 28, 29, 35);
         p.turn("body", -6 * right, 10 * left - 10 * right, 7 * left - 7 * right).turn("head", -8 * hold(t, 18, 24, 28, 36), 18 * left - 18 * right, 0).move("trolley", 0, 0, -0.2F * pull).turn("lantern", 26 * pull * sin(t), 0, 0);
         if (t < 14 && ((int)(t * 0.6F) & 1) == 0) {
            p.mode("lantern", 1);
         }
      }
      // how straight the belt lies: 0 hanging and dragging, 1 taut
      float taut = 0;
      switch (act) {
         case Floor01Mobs.RUN -> {
            float brace = ramp(t, 0, 10), paw = t < 36 ? sin(t * 0.55F) * brace : 0, off = running ? 1 : 0;
            p.turn("body", 15 * brace + 7 * off, 0, 0).turn("head", -12 * brace, 0, 0).move("all", 0, -0.14F * brace, -0.12F * brace * (1 - off));
            if (!running) {
               // one boot scrapes; the trolley is drawn back and back
               p.turn("legL", -26 * brace, 0, 0).turn("shinL", 34 * brace, 0, 0).turn("legR", 18 * brace + 22 * paw, 0, 0).turn("shinR", 12 * brace + 20 * Math.max(0, paw), 0, 0);
               p.move("trolley", 0, 0, -0.22F * brace + 0.09F * paw).turn("trolley", -2.2F * brace * Math.abs(paw), 0, 0).turn("lantern", 24 * paw, 0, 10 * sin(t * 1.4F) * brace);
               p.turn("armR", 10 * brace, 0, 0).turn("armL", 10 * brace, 0, 0).turn("foreR", -24 * brace, 0, 0).turn("foreL", -24 * brace, 0, 0);
               for (int i = 0; i < 4; i++) {
                  p.turn("wheel" + i, -40 * brace + 28 * paw, 0, 0);
               }
            } else {
               p.turn("lantern", 26 + 12 * sin(t * 1.9F), 0, 14 * sin(t * 1.3F)).move("trolley", 0, 0.025F * Math.abs(sin(t * 2.1F)), 0).turn("trolley", 0, 1.2F * sin(t * 1.7F), 0.8F * sin(t * 2.3F));
               p.turn("armR", -12, 0, 0).turn("armL", -12, 0, 0).turn("apron", 26, 0, 0);
            }
         }
         case Floor01Mobs.CRASH -> {
            // it stops, he does not: over the bar, then on one knee until the hall stops turning
            float over = hold(t, 0, 4, 34, 56), daze = hold(t, 6, 14, 38, 58), shock = 1 - ramp(t, 0, 16);
            p.turn("body", 46 * over, 5 * daze * sin(t * 0.16F), 6 * daze * sin(t * 0.21F)).turn("head", 20 * over, 12 * daze * sin(t * 0.17F), 16 * daze * sin(t * 0.23F));
            p.move("all", 0, -0.34F * over, 0.2F * over).turn("legR", 6 * over, 0, 0).turn("shinR", 56 * over, 0, 0).turn("legL", -58 * over, 0, 0).turn("shinL", 64 * over, 0, 0);
            p.turn("armR", -48 * over, 0, -10 * over).turn("armL", -40 * over, 0, 14 * over).turn("foreR", -20 * over, 0, 0).turn("foreL", -34 * over, 0, 0);
            p.turn("trolley", 13 * shock * Math.abs(sin(t * 0.42F)), 5 * over, 0).move("trolley", 0, 0.3F * shock * Math.abs(sin(t * 0.42F)), 0).turn("lantern", 60 * shock * sin(t * 0.8F), 0, 0);
            if (t < 40 && ((int)(t * 0.45F) % 3) != 1) {
               p.mode("lantern", 1);
            }
         }
         case Floor01Mobs.SKID -> {
            float back = hold(t, 0, 4, 12, 20);
            p.turn("body", -20 * back, 0, 0).turn("head", 10 * back, 0, 0).turn("legR", -34 * back, 0, 0).turn("legL", -24 * back, 0, 0).move("all", 0, -0.12F * back, -0.1F * back).turn("armR", -16 * back, 0, 0).turn("armL", -16 * back, 0, 0)
               .turn("foreR", 14 * back, 0, 0).turn("foreL", 14 * back, 0, 0).turn("lantern", -50 * back, 0, 0).turn("trolley", 0, 7 * back * sin(t * 0.8F), 0);
         }
         case Floor01Mobs.SHOULDER -> {
            float wind = hold(t, 0, 12, 16, 21), hit = hold(t, 17, 21, 25, 38);
            p.turn("body", 8 * wind + 22 * hit, 38 * wind - 58 * hit, -5 * wind - 6 * hit).turn("head", 4 * wind - 8 * hit, -28 * wind + 44 * hit, 0).move("all", 0, -0.12F * wind - 0.08F * hit, -0.16F * wind + 0.3F * hit);
            p.turn("armL", 26 * wind - 44 * hit, 0, 12 * wind + 6 * hit).turn("foreL", -58 * wind - 74 * hit, 0, 0).turn("armR", 14 * wind + 30 * hit, 0, -14 * hit).turn("foreR", -20 * wind, 0, 0);
            p.turn("legL", -10 * wind - 34 * hit, 0, 0).turn("shinL", 18 * wind + 26 * hit, 0, 0).turn("legR", 8 * wind + 24 * hit, 0, 0).turn("shinR", 14 * wind + 8 * hit, 0, 0);
            p.turn("trolley", 0, 5 * wind - 9 * hit, 0).move("trolley", 0, 0, 0.32F * hit).turn("lantern", -30 * hit, 0, 30 * hit * sin(t));
         }
         case Floor01Mobs.BELT -> {
            float whirl = hold(t, 0, 7, 19, 22), hit = hold(t, 20, 23, 28, 44);
            bent += -146 * whirl - 96 * hit;
            taut = Math.max(whirl, hit);
            p.turn("armR", -146 * whirl - 96 * hit, 0, -6 * whirl + 6 * hit).turn("foreR", 6 * whirl + 22 * hit, 0, 0).turn("body", -9 * whirl + 20 * hit, -16 * whirl + 26 * hit, 0).turn("head", -4 * whirl - 10 * hit, 10 * whirl - 20 * hit, 0);
            p.turn("legL", -14 * whirl - 30 * hit, 0, 0).turn("shinL", 18 * whirl + 22 * hit, 0, 0).turn("legR", 20 * hit, 0, 0).move("all", 0, -0.05F * whirl - 0.12F * hit, 0.1F * hit).turn("armL", -20 * whirl + 28 * hit, 0, 22 * whirl);
            p.turn("belt0", 78 * whirl, t * 52 * (whirl > 0 ? 1 : 0), 0);
            float wave = (1 - ramp(t, 23, 34)) * hit;
            for (int i = 1; i < 8; i++) {
               p.turn("belt" + i, 26 * wave * sin(t * 1.3F - i * 0.9F), 0, -9 * whirl);
            }
            p.size("belt0", 1, 1 + 0.45F * hit, 1);
         }
         case Floor01Mobs.PUSH -> {
            // drawn back as far as his arms go, then let go of
            float back = hold(t, 0, 22, 26, 30), hit = hold(t, 27, 31, 38, 50), shake = back * sin(t * 2.2F);
            p.turn("body", -10 * back + 34 * hit, 0, 1.5F * shake).turn("head", 6 * back - 20 * hit, 0, 0).move("all", 0, -0.2F * back - 0.1F * hit, -0.34F * back + 0.2F * hit);
            p.turn("legL", -34 * back - 40 * hit, 0, 0).turn("shinL", 44 * back + 30 * hit, 0, 0).turn("legR", 14 * back + 34 * hit, 0, 0).turn("shinR", 26 * back, 0, 0);
            p.turn("armR", 18 * back - 74 * hit, 0, 8 * hit).turn("armL", 18 * back - 74 * hit, 0, -8 * hit).turn("foreR", -40 * back + 10 * hit, 0, 0).turn("foreL", -40 * back + 10 * hit, 0, 0);
            p.move("trolley", 0, 0.01F * shake, -0.42F * back).turn("lantern", -20 * back + 12 * shake, 0, 0);
            bent += -74 * hit;
            for (int i = 0; i < 4; i++) {
               p.turn("wheel" + i, -110 * back, 0, 0);
            }
         }
         case FloorMob.REEL -> {
            float hit = reel(t);
            p.turn("body", -16 * hit, 12 * hit, 7 * hit).turn("head", -14 * hit, 0, 14 * hit).turn("armL", -20 * hit, 0, 36 * hit).turn("legR", 20 * hit, 0, 0).turn("shinR", 12 * hit, 0, 0).turn("legL", -12 * hit, 0, 0).move("all", 0, -0.06F * hit, -0.1F * hit)
               .turn("lantern", 34 * hit * sin(t * 0.8F), 0, 0);
         }
         default -> {
         }
      }
      if (!pushes && !dead && taut < 1) {
         // from the hand to the floor, and along it behind him
         float drag = 1 - taut;
         p.turn("belt0", (12 - bent) * drag, 0, 0).turn("belt1", 14 * drag, 0, 0).turn("belt2", 60 * drag, 0, 0);
         for (int i = 3; i < 8; i++) {
            p.turn("belt" + i, 0, 0, 4.5F * drag * sin(age * 0.05F + step * 0.6F - i * 0.8F));
         }
      }
      if (dead) {
         float knees = ramp(dying, 0.04F, 0.34F), over = ramp(dying, 0.48F, 0.72F), thud = dying > 0.72F ? 1 - ramp(dying, 0.72F, 0.84F) : 0, empty = ramp(dying, 0.86F, 1);
         p.move("all", 0, -9.4F * U * knees, 0).turn("body", 12 * knees - 8 * over, 0, 0).turn("head", 22 * knees - 30 * over, 0, 14 * over);
         for (int side = -1; side <= 1; side += 2) {
            String q = side < 0 ? "R" : "L";
            p.turn("leg" + q, 0, 0, side * 6 * knees).turn("shin" + q, 90 * knees, 0, 0).turn("arm" + q, 16 * knees - 60 * over, 0, side * 20 * over).turn("fore" + q, 14 * knees, 0, 0);
         }
         p.turn("apron", -30 * knees, 0, 0).turn("root", 80 * over, 0, 0).move("root", 0, 0.42F * over + 0.05F * thud * Math.abs(sin(dying * 60)) - 0.34F * empty, 0).size("root", 1, 1, 1 - 0.8F * empty);
         // the belt he held goes slack; the trolley, if he still had it, is left dark
         p.turn("belt0", 12, 0, 0).turn("belt1", 30, 0, 20).turn("belt2", 50, 0, 30);
         p.mode("lantern", 1);
         if (over > 0) {
            p.hide("trolley");
         }
      }
   }

   // ---------------------------------------------------------------- what stands there

   @Override
   void pose(FloorProp prop, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int state, float since) {
      switch (shape) {
         case "hall" -> hall(p, age, state, since);
         case "bell" -> {
            if (state == 0) {
               p.hide("wave");
            } else {
               bell(p, since);
            }
         }
         case "board" -> board(p, state, since);
         case "ticket" -> {
            if (state == 0) {
               p.hide("slip");
            } else {
               float out = ramp(since, 8, 20), swing = (1 - ramp(since, 18, 70)) * sin((since - 18) * 0.35F);
               p.turn("crank", 360 * ramp(since, 0, 15), 0, 0).size("slip", 1, 1, 0.2F + 0.8F * out).turn("slip2", -76 * (1 - out) + (since > 18 ? 16 * swing : 0), 0, 0).size("slip2", 1, 0.1F + 0.9F * out, 1);
            }
         }
         case "doors" -> {
            if (state > 0) {
               // burst open: they hit the wall behind and come half back
               float open = 104 * ramp(since, 0, 7) - 17 * (1 - ramp(since, 7, 40)) * Math.abs(sin((since - 7) * 0.22F)) * (since > 7 ? 1 : 0);
               p.turn("west", 0, -open, 0).turn("east", 0, open * 0.95F, 0);
            }
         }
         case "lane" -> {
            for (int i = 0; i < 42; i++) {
               if (i >= state || i > since * 3.4F) {
                  p.hide("step" + i);
               } else if (Math.floorMod(i / 2 - (int)(since * 0.6F), 5) == 0) {
                  p.mode("step" + i, 1);
               }
            }
            p.move("end", 0, 0, Math.min(state, since * 3.4F));
         }
         case "stamp" -> stamp(p, since);
         case "ink" -> {
            float wet = 0.86F + 0.14F * ramp(since, 0, 5);
            p.size("ink", wet, 1, wet).move("ink", 0, -0.05F * ramp(since, 58, 84), 0);
         }
         case "slips" -> {
            for (int i = 0; i < 3; i++) {
               float far = state >> i * 5 & 31, on = since * Floor01Mobs.SLIP_SPEED;
               p.turn("way" + i, 0, -(i - 1) * Floor01Mobs.FAN, 0);
               if (on > far) {
                  p.hide("slip" + i);
               } else {
                  p.move("slip" + i, 0, 0.05F * sin(since * 0.8F + i), on).turn("slip" + i, 8 * sin(since * 1.3F + i), 14 * sin(since * 0.6F + i * 2), 34 * sin(since * 0.9F + i * 2));
               }
            }
         }
         case "runaway" -> {
            float far = state / 10.0F, on = Math.min(since * Floor01Mobs.PUSH_SPEED, far), after = since - far / Floor01Mobs.PUSH_SPEED, shock = after > 0 ? 1 - ramp(after, 0, 18) : 0;
            p.move("trolley", 0, 0.3F * shock * Math.abs(sin(after * 0.42F)), on).turn("trolley", 13 * shock * Math.abs(sin(after * 0.42F)), after > 0 ? 6 * ramp(after, 0, 5) : 1.4F * sin(since * 1.7F), 0);
            for (int i = 0; i < 4; i++) {
               p.turn("wheel" + i, on * 60, 0, 0);
            }
            p.turn("lantern", after > 0 ? 55 * (1 - ramp(after, 0, 50)) * sin(after * 0.35F) : 40 + 10 * sin(since * 1.9F), 0, 0);
            if (after > 3 && (after > 46 || ((int)(after * 0.4F) & 1) == 0)) {
               p.mode("lantern", 1);
            }
         }
         default -> {
         }
      }
   }

   /** The desk bell after a strike: the button dips, the dome trembles, one ring of light goes out over the desk. Floor 19 calls this too. */
   static void bell(DeepArt.Pose p, float since) {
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

   private static void hall(DeepArt.Pose p, float age, int state, float since) {
      tense = switch (state) {
         case 1 -> 0;
         case 2 -> ramp(since, 0, 60);
         case 3 -> 1 - ramp(since, 0, 90);
         default -> 0;
      };
      // the clock stands still while the hall listens
      float beat = switch (state) {
         case 1 -> 1 - ramp(since, 0, 14);
         case 2 -> ramp(since, 150, 210);
         case 3 -> ramp(since, 60, 120);
         default -> 1;
      };
      p.turn("pendulum", 0, 0, 7 * beat * sin(age * (float)Math.PI / 40));
      for (int i = 0; i < 10; i++) {
         p.turn("globe" + i, 0.35F * sin(age * 0.019F + i * 1.3F), 0, 0.45F * sin(age * 0.015F + i * 2.1F));
      }
      for (int i = 0; i < 8; i++) {
         float sway = 2 * sin(age * 0.028F + i * 1.9F);
         if (state == 2) {
            // the note goes through the rows from the desk to the lift, and every tag answers
            float on = since - 12 - (7 - i) * 4;
            if (on > 0) {
               sway += 40 * (1 - ramp(on, 0, 44)) * sin(on * 0.62F);
            }
         }
         p.turn("tags" + i, sway, 0, 0);
      }
      for (int i = 0; i < 4; i++) {
         p.size("drift" + i, 1, 1 + 0.03F * sin(age * 0.02F + i), 1);
      }
   }

   /** Five leaves; each goes once over, one after the other, and comes up with its new figure. */
   private static void board(DeepArt.Pose p, int state, float since) {
      int now = Math.clamp(state, 0, 2), before = Math.max(0, now - 1);
      for (int i = 0; i < 5; i++) {
         float over = now == 0 ? 1 : ramp(since, i * 7, i * 7 + 10), knock = now > 0 && since > i * 7 + 10 ? (1 - ramp(since, i * 7 + 10, i * 7 + 22)) * sin((since - i * 7 - 10) * 1.1F) : 0;
         p.turn("leaf" + i, now == 0 ? 0 : 360 * over + 5 * knock, 0, 0);
         int shows = SHOWN[over < 0.5F ? before : now][i];
         for (int n : CUT[i]) {
            if (n != shows) {
               p.hide("leaf" + i + "n" + n);
            }
         }
      }
   }

   private static void stamp(DeepArt.Pose p, float since) {
      float fall = Math.clamp(since / 24, 0, 1), lift = ramp(since, 33, 47), fill = Math.max(0.05F, ramp(since, 0, 23));
      if (since > 34) {
         p.hide("square").hide("fill");
      } else {
         p.size("fill", fill, 1, fill).size("square", 1 + 0.12F * (1 - ramp(since, 0, 6)), 1, 1 + 0.12F * (1 - ramp(since, 0, 6)));
         if (since > 14 && since < 24 && ((int)(since * 0.5F) & 1) == 0) {
            p.mode("square", 1);
         }
      }
      if (since < 3 || since > 47) {
         p.hide("stamp");
         return;
      }
      // out of the dark, faster and faster; a breath on the floor; then up again
      float squash = hold(since, 24, 25, 26, 31);
      p.move("stamp", 0, 22 * (1 - fall * fall * fall) + 22 * lift * lift, 0).size("stamp", 1 + 0.05F * squash, 1 - 0.1F * squash, 1 + 0.05F * squash);
   }
}
