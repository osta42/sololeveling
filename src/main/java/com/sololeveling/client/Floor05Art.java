package com.sololeveling.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.sololeveling.Floor05Tower;
import com.sololeveling.FloorMob;
import com.sololeveling.FloorProp;
import org.joml.Vector3f;

/**
 * How The Mortuary moves. The numbers of the attacks and the ticks they strike at are those of {@code Floor05Dead} and
 * {@code Floor05Mortician}; each pose is a function of the clock alone, so that it can be looked at without a game.
 */
final class Floor05Art extends FloorArt {
   private static final int SLEEP = FloorMob.SLEEP, WAKE = FloorMob.WAKE, REEL = FloorMob.REEL, FIRST = FloorMob.FIRST;

   // ---------------------------------------------------------------- its air

   @Override
   int fog() {
      return 0x1B2A2B;
   }

   @Override
   float fogNear() {
      return 70.0F;
   }

   @Override
   float fogFar() {
      return 140.0F;
   }

   /** Cold and pale: the floor under a hunter's feet is never dark here. */
   @Override
   void light(float lit, float sky, Vector3f colours) {
      colours.set(0.30F + 0.76F * lit, 0.35F + 0.80F * lit, 0.37F + 0.76F * lit);
   }

   // ---------------------------------------------------------------- who is posed how

   @Override
   void pose(FloorMob mob, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int act, float t, float walk, float step, float dying) {
      switch (shape) {
         case "tray" -> tray(p, stack, age, act, t, walk, step, dying, mob.flag(0), mob.flag(1));
         case "drawn" -> drawn(p, stack, age, act, t, walk, step, dying, mob.flag(0));
         case "vigil" -> vigil(p, stack, age, act, t, walk, step, dying);
         case "loaded" -> loaded(p, stack, age, act, t, walk, step, dying, mob.level().getGameTime() % 120 + partial, mob.flag(0), mob.flag(2));
         case "unloaded" -> unloaded(p, stack, age, act, t, walk, step, dying, mob.flag(0), mob.flag(2));
         default -> {
         }
      }
   }

   @Override
   void pose(FloorProp prop, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int state, float since) {
      switch (shape) {
         case "hall" -> hall(p, age, state, since);
         case "long" -> drawer(p, stack, age, state, since);
         case "shove" -> shove(p, age, state, since);
         case "drop" -> drop(p, stack, state, since);
         case "disc" -> disc(p, stack, state, since);
         case "fallen" -> fallen(p, age, since);
         case "cabinet" -> cabinet(p, stack, age, state, since);
         case "lid" -> p.turn("lid", state == 0 ? 0 : -9 * knock(since), state == 0 ? 0 : 3 * knock(since) * sin(since * 3), 0);
         default -> {
            if (shape.startsWith("tag_")) {
               tag(p, stack, age, state, since);
            }
         }
      }
   }

   private static float knock(float since) {
      return Math.max(0, 1 - since / 9.0F) * Math.abs(sin(since * 1.4F));
   }

   // ---------------------------------------------------------------- Traybearer

   static void tray(DeepArt.Pose p, PoseStack stack, float age, int act, float t, float walk, float step, float dying, boolean dropped, boolean gone) {
      float swing = sin(step) * walk, flat = 0, breath = sin(age * 0.07F), lean = 4 + 3 * walk + breath, sway = 3 * swing, own = 0, up = 0, out = 0, level = 0, aside = 0;
      p.turn("legL", 34 * swing, 0, 0).turn("legR", -34 * swing, 0, 0);
      p.turn("body", 0, 5 * swing, 0).turn("head", 6 - 2 * breath, -4 * swing, 0);
      p.turn("rag", -8 * walk + 4 * sin(age * 0.09F), 0, 0).turn("tail", 5 * sin(age * 0.11F) - 12 * walk, 0, 0);
      if (act == SLEEP || act == WAKE) {
         float down = act == SLEEP ? 1 : 1 - ramp(t, 4, 18), jerk = act == WAKE ? hold(t, 6, 9, 11, 16) : 0;
         lean += 12 * down;
         sway += 6 * jerk;
         p.turn("head", 34 * down - 14 * jerk, 16 * jerk, 9 * down);
         own = -13 * down;
      } else if (act == REEL) {
         flat = ramp(t, 0, 7);
         lean += -16 * hold(t, 0, 4, 20, 40) + 3 * sin(t * 0.9F);
         sway += 6 * sin(t * 0.35F);
         p.turn("head", -22, 0, 10 * sin(t * 0.5F)).turn("armL", 24, 0, -14).turn("armR", 24, 0, 14);
      } else if (act == FIRST) {
         float back = hold(t, 1, 11, 13, 16), go = hold(t, 13.5F, 16, 19, 29);
         lean += -15 * back + 21 * go;
         out = 0.42F * go - 0.12F * back;
         p.turn("legL", 14 * back - 26 * go, 0, 0).turn("legR", -10 * back + 24 * go, 0, 0).turn("armL", 8 * back - 26 * go, 0, 0).turn("armR", 8 * back - 26 * go, 0, 0);
         stack.translate(0, 0, -0.18F * back);
      } else if (act == FIRST + 1) {
         up = hold(t, 2, 15, 18.5F, 22);
         flat = ramp(t, 18.5F, 22) * (1 - ramp(t, 56, 65));
         lean += -9 * up + 26 * flat;
         p.turn("armL", -104 * up - 30 * flat, 0, 0).turn("armR", -104 * up - 30 * flat, 0, 0);
         p.turn("head", -18 * up + 18 * flat, 0, 0).turn("legL", 12 * flat, 0, 0).turn("legR", -14 * flat, 0, 0);
      } else if (act == FIRST + 2) {
         // wound up like a spring, the tray laid flat beside it; then it is a door no more
         float wind = hold(t, 1, 14, 18, 21), go = ramp(t, 18, 21.5F), wait = ramp(t, 24, 32);
         level = ramp(t, 3, 13);
         aside = wind;
         lean += 10 * wind + 16 * go - 6 * wait;
         p.turn("body", 0, 62 * wind - 48 * go + 34 * wait, 0).turn("head", 0, -50 * wind + 40 * go - 30 * wait, 0);
         p.turn("armR", -14 * wind - 62 * go + 22 * wait + 4 * wait * sin(t * 0.7F), 0, 34 * wind + 18 * go).turn("armL", -30 * wind + 34 * go - 40 * wait, 0, -8 * wind);
         p.turn("legR", 22 * wind - 26 * go, 0, 0).turn("legL", -16 * wind + 22 * go, 0, 0);
         stack.translate(0, -0.05F * wind, -0.12F * wind + 0.16F * go);
      } else if (act == FIRST + 3) {
         // its edge on the floor, its shoulder behind it; then all of it at once
         float down = hold(t, 0, 7, 23, 26), heave = hold(t, 23.5F, 26, 29, 39), shake = down * sin(t * 2.7F);
         lean += 17 * down - 7 * hold(t, 19, 23, 24, 26) + 15 * heave;
         own = -15 * down - 8 * heave;
         sway += 1.6F * shake;
         out = -0.10F * down + 0.62F * heave;
         up = -0.05F * down + 0.10F * heave;
         p.turn("legL", -26 * down + 30 * heave, 0, 0).turn("legR", 32 * down - 34 * heave, 0, 0).turn("head", 14 * down - 20 * heave, 0, 6 * shake);
         p.turn("armL", -8 * down - 34 * heave, 0, 0).turn("armR", -8 * down - 34 * heave, 0, 0);
         stack.translate(0, -0.07F * down, -0.10F * down + 0.18F * heave);
      } else if (act == FIRST + 4) {
         // it has come home, and nearly takes the catcher with it
         float hit = 1 - ramp(t, 1, 11), knee = hold(t, 0, 3, 5, 11);
         lean += -19 * hit;
         out = -0.16F * hit;
         sway += 5 * hit * sin(t * 1.3F);
         p.turn("armL", 16 * hit, 0, 0).turn("armR", 16 * hit, 0, 0).turn("legL", 22 * knee, 0, 0).turn("legR", -18 * knee, 0, 0).turn("head", 14 * hit, 0, 0);
         stack.translate(0, 0, -0.16F * hit);
      } else if (dropped) {
         flat = 1;
         lean += 22 + 4 * sin(age * 0.3F);
         p.turn("body", 0, 9 * sin(age * 0.16F), 0).turn("armL", 12 + 10 * sin(age * 0.3F), 0, 0).turn("armR", 12 - 10 * sin(age * 0.3F), 0, 0);
      }
      if (dying > 0) {
         // the strings part and there is nobody in the linen
         flat = Math.max(flat, ramp(dying, 0, 0.22F));
         float sink = ramp(dying, 0.1F, 0.75F);
         lean += 14 * sink;
         sway += 9 * sink;
         p.turn("head", 50 * sink, 0, 24 * sink).turn("armL", 40 * sink, 0, -30 * sink).turn("armR", 40 * sink, 0, 30 * sink);
         p.move("body", 0, -0.98F * sink, 0).size("body", 1 + 0.22F * sink, 1 - 0.86F * sink, 1 + 0.35F * sink).size("legL", 1.2F, 1 - 0.9F * sink, 1.2F).size("legR", 1.2F, 1 - 0.9F * sink, 1.2F);
         p.move("legL", 0, -0.94F * sink, 0).move("legR", 0, -0.94F * sink, 0);
      }
      p.turn("body", lean, 0, sway);
      // the tray goes with the body while it is held, and by itself once it is not
      float hold = 1 - flat, a = (float)Math.toRadians(lean), c = (float)Math.cos(a) - 1, s = sin(a);
      p.turn("tray", (lean + own - 26 * up) * hold + 90 * flat, 0, sway * hold + 5 * flat);
      p.move("tray", 0.1F * flat, (0.25F * c - 0.69F * s + 1.15F * up + 0.03F * Math.abs(swing)) * hold - 1.13F * flat, (0.25F * s + 0.69F * c + out - 0.35F * up) * hold + 1.35F * flat);
      if (level > 0) {
         // round to its right hand, and over on its face
         p.turn("tray", 78 * level, 0, 0).move("tray", 0.72F * aside, -0.18F * level, -0.55F * aside);
      }
      if (gone || act == FIRST + 2 && t > 21) {
         p.hide("tray");
      }
   }

   // ---------------------------------------------------------------- Drawn

   static void drawn(DeepArt.Pose p, PoseStack stack, float age, int act, float t, float walk, float step, float dying, boolean hangs) {
      float wall = hangs ? 1 : act == FIRST ? 1 - ramp(t, 12, 18) : act == FIRST + 3 ? ramp(t, 3, 14) : 0;
      float fall = act == FIRST ? hold(t, 12, 14, 18, 20.5F) : 0, squash = act == FIRST ? hold(t, 19, 21, 23, 30) : 0;
      if (wall > 0) {
         stack.translate(0, 0.5F * wall, -1.28F * wall);
         stack.mulPose(Axis.XP.rotationDegrees(90 * wall));
      }
      float gait = hangs || walk > 0.05F ? Math.max(walk, 0) : 0;
      for (int side = -1; side <= 1; side += 2) {
         String n = side < 0 ? "L" : "R";
         float s = sin(step * 1.5F + (side < 0 ? 0 : 3.14F)) * gait, o = sin(step * 1.5F + (side < 0 ? 3.14F : 0)) * gait;
         p.turn("arm" + n, 0, -side * 6 + 26 * s, side * 9 * Math.max(0, s)).turn("fore" + n, -10 * s, 0, 0);
         p.turn("leg" + n, 0, 22 * o, side * 8 * Math.max(0, o)).turn("shin" + n, 8 * o, 0, 0);
      }
      p.turn("head", 6 * sin(age * 0.05F) + (hangs ? 0 : 14), 9 * sin(age * 0.031F), 5 * sin(age * 0.043F)).turn("strip", 10 * sin(age * 0.1F), 0, 8 * sin(age * 0.08F));
      p.move("body", 0, 0.02F * sin(age * 0.09F) - 0.16F * squash, 0);
      float fold = act == SLEEP ? 1 : act == WAKE ? 1 - ramp(t, 3, 13) : 0;
      if (fold > 0) {
         p.move("body", 0, -0.2F * fold, 0).turn("head", 26 * fold, 0, 0);
         for (int side = -1; side <= 1; side += 2) {
            String n = side < 0 ? "L" : "R";
            p.turn("arm" + n, 0, -side * 34 * fold, -side * 16 * fold).turn("leg" + n, 0, side * 30 * fold, -side * 14 * fold);
         }
         if (act == WAKE) {
            p.turn("head", 0, 26 * hold(t, 2, 5, 7, 12) * sin(t * 1.9F), 0);
         }
      }
      if (act == FIRST) {
         float gather = hold(t, 0, 5, 11, 13);
         p.move("body", 0, -0.14F * gather + 0.012F * gather * sin(t * 5), 0).turn("head", -24 * gather, 14 * gather * sin(t * 1.4F), 0);
         for (int side = -1; side <= 1; side += 2) {
            String n = side < 0 ? "L" : "R";
            p.turn("arm" + n, -34 * fall, 0, side * 30 * fall + side * 12 * squash).turn("fore" + n, -20 * fall, 0, side * 18 * fall).turn("leg" + n, 26 * fall, 0, side * 26 * fall + side * 12 * squash);
         }
      } else if (act == FIRST + 1) {
         float open = hold(t, 1, 9, 10, 12.5F), rear = hold(t, 1, 8, 28, 33), right = hold(t, 10, 12.4F, 15, 20), left = hold(t, 21, 24.4F, 27, 33), wind = hold(t, 16, 20, 21, 24);
         p.turn("body", -26 * rear, 16 * right - 16 * left, 0).move("body", 0, 0.24F * rear, 0).turn("head", 20 * rear, 0, 0);
         p.turn("legL", 24 * rear, 0, 0).turn("legR", 24 * rear, 0, 0);
         p.turn("armR", -40 * open - 34 * right, -46 * right, 34 * open).turn("foreR", -30 * open - 16 * right, 0, 26 * open);
         p.turn("armL", -40 * open - 40 * wind - 34 * left, 46 * left, -34 * open - 34 * wind).turn("foreL", -30 * open - 26 * wind - 16 * left, 0, -26 * open - 20 * wind);
      } else if (act == FIRST + 2) {
         // on its back, until it finds its hands again
         float over = hold(t, 0, 6, 30, 40);
         stack.translate(0, 0.95F * over, 0);
         stack.mulPose(Axis.ZP.rotationDegrees(176 * over));
         for (int side = -1; side <= 1; side += 2) {
            String n = side < 0 ? "L" : "R";
            float k = sin(t * 0.8F + side) * over;
            p.turn("arm" + n, 14 * k, 0, -side * 58 * over).turn("fore" + n, 22 * k, 0, side * 40 * over).turn("leg" + n, -18 * k, 0, -side * 56 * over).turn("shin" + n, 20 * k, 0, side * 38 * over);
         }
      } else if (act == FIRST + 4) {
         // back, away, and down on all fours again
         float gather = hold(t, 0, 5, 6, 8), fly = hold(t, 6, 9, 13, 16.5F), land = hold(t, 15, 17, 19, 26);
         p.move("body", 0, -0.24F * gather + 0.05F * fly - 0.2F * land, 0.14F * gather).turn("body", 13 * gather - 24 * fly + 9 * land, 0, 0).turn("head", -20 * gather + 30 * fly, 0, 0);
         for (int side = -1; side <= 1; side += 2) {
            String n = side < 0 ? "L" : "R";
            p.turn("arm" + n, -12 * gather - 34 * fly, side * 16 * fly, side * 14 * land - side * 10 * gather).turn("fore" + n, -26 * fly, 0, side * 10 * land);
            p.turn("leg" + n, 20 * gather + 36 * fly, 0, side * 14 * land).turn("shin" + n, 24 * fly - 10 * gather, 0, 0);
         }
      } else if (act == FIRST + 5) {
         // low behind, the head from side to side, and then long in the air
         float gather = hold(t, 0, 7, 10.5F, 12), fly = hold(t, 11, 13, 17, 20), claw = hold(t, 14, 17, 20, 22), land = hold(t, 19, 21, 23, 31), rock = gather * sin(t * 1.9F);
         p.move("body", 0.04F * rock, -0.26F * gather - 0.24F * land, -0.2F * gather).turn("body", -9 * gather + 8 * fly + 24 * claw, 5 * rock, 0).turn("head", -26 * gather - 14 * fly, 20 * rock, 0);
         for (int side = -1; side <= 1; side += 2) {
            String n = side < 0 ? "L" : "R";
            p.turn("arm" + n, 16 * gather - 58 * fly + 52 * claw, -side * 10 * gather, side * 18 * fly - side * 14 * claw + side * 12 * land).turn("fore" + n, -34 * fly + 30 * claw, 0, side * 12 * land);
            p.turn("leg" + n, -18 * gather + 44 * fly, side * 8 * rock, side * 14 * land).turn("shin" + n, 16 * gather + 26 * fly, 0, 0);
         }
      } else if (act == REEL) {
         p.turn("body", 5 * sin(t * 1.7F), 0, 9 * sin(t * 1.1F)).turn("head", 26, 0, 20 * sin(t * 1.3F));
      }
      if (dying > 0) {
         // folds up as a dry spider does
         float over = ramp(dying, 0, 0.3F), in = ramp(dying, 0.2F, 0.7F), sink = ramp(dying, 0.72F, 1);
         stack.translate(0, 0.95F * over - 0.5F * sink, 0);
         stack.mulPose(Axis.ZP.rotationDegrees(176 * over));
         for (int side = -1; side <= 1; side += 2) {
            String n = side < 0 ? "L" : "R";
            p.turn("arm" + n, 0, -side * 20 * in, -side * 42 * in).turn("fore" + n, 40 * in, 0, -side * 52 * in).turn("leg" + n, 0, side * 24 * in, -side * 40 * in).turn("shin" + n, -30 * in, 0, -side * 50 * in);
         }
         p.turn("head", 40 * in, 0, 0);
         stack.scale(1 - 0.4F * sink, 1 - 0.8F * sink, 1 - 0.4F * sink);
      }
   }

   // ---------------------------------------------------------------- Vigil

   static void vigil(DeepArt.Pose p, PoseStack stack, float age, int act, float t, float walk, float step, float dying) {
      float flame = 1 + 0.08F * sin(age * 0.6F) + 0.05F * sin(age * 1.37F), bow = 0, thin = 1;
      stack.translate(0, 0.05F + 0.05F * sin(age * 0.055F), 0);
      p.turn("body", 7 * walk, 0, 1.5F * sin(age * 0.04F)).turn("head", 9 + 3 * sin(age * 0.05F), 5 * sin(age * 0.027F), 0);
      for (int i = 0; i < 4; i++) {
         p.turn("hem" + i, 4 * sin(age * 0.08F + i * 1.7F) - 9 * walk, 0, 4 * sin(age * 0.066F + i * 2.1F));
      }
      if (act == SLEEP || act == WAKE) {
         float low = act == SLEEP ? 1 : 1 - ramp(t, 6, 26);
         flame *= 1 - 0.7F * low;
         bow = 10 * low;
         p.turn("head", 22 * low, 0, 0);
      } else if (act == FIRST) {
         float b = hold(t, 1, 14, 18, 30);
         bow = 26 * b;
         flame *= 1 + 0.9F * hold(t, 4, 16, 20, 28);
         p.turn("pole", 24 * b, 0, 7 * b).turn("head", 14 * b, 0, 0);
      } else if (act == FIRST + 1) {
         float in = hold(t, 0, 16, 23, 25), out = hold(t, 23, 25.5F, 29, 38);
         flame *= (1 - 0.86F * in) * (1 + 1.5F * out);
         thin = 1 + 0.12F * in - 0.08F * out;
         for (int i = 0; i < 4; i++) {
            float a = (float)(Math.PI * 2 * (i + 0.5F) / 4);
            p.turn("hem" + i, -sin(a) * 34 * out + sin(a) * 6 * in, 0, (float)Math.cos(a) * 34 * out - (float)Math.cos(a) * 6 * in);
         }
         p.turn("head", -18 * out + 12 * in, 0, 0);
      } else if (act == FIRST + 2) {
         // the bowl goes left, right and forward, and spills each time
         float left = hold(t, 1, 11, 13, 18), right = hold(t, 13, 19, 21, 26), fore = hold(t, 21, 27, 30, 42), lit = hold(t, 9, 12, 13, 16) + hold(t, 17, 20, 21, 24) + hold(t, 25, 28, 30, 36);
         bow = 5 * (left + right) + 20 * fore;
         flame *= 1 + 0.7F * lit;
         p.turn("pole", 12 * (left + right) + 26 * fore, 0, 36 * left - 36 * right).turn("body", 0, -16 * left + 16 * right, 7 * left - 7 * right).turn("head", 10 * fore, 14 * left - 14 * right, 0);
         for (int i = 0; i < 4; i++) {
            p.turn("hem" + i, 6 * fore, 0, -9 * left + 9 * right);
         }
      } else if (act == REEL) {
         bow = -14;
         flame *= 0.6F + 0.3F * sin(t * 2.3F);
         p.turn("pole", 10 * sin(t * 0.8F), 0, 14).turn("head", -16, 0, 12 * sin(t * 0.6F));
      }
      p.turn("body", bow, 0, 0).size("body", 1 / thin, thin, 1 / thin);
      if (dying > 0) {
         float go = ramp(dying, 0, 0.5F), drop = ramp(dying, 0.12F, 0.6F), late = ramp(dying, 0.65F, 1);
         p.size("flame", 1 - 0.75F * go, 1 + 3.6F * go * (1 - late), 1 - 0.75F * go).move("flame", 0, 1.1F * go, 0);
         if (dying > 0.92F) {
            p.hide("flame");
         }
         p.size("head", 1 + 0.5F * drop, 1 - 0.7F * drop, 1 + 0.5F * drop).move("head", 0, -2.18F * drop, 0);
         for (int i = 0; i < 4; i++) {
            float a = (float)(Math.PI * 2 * (i + 0.5F) / 4);
            p.move("hem" + i, 0, -1.08F * drop, 0).turn("hem" + i, -sin(a) * 74 * drop, 0, (float)Math.cos(a) * 74 * drop);
         }
         // the pole outlasts the one who held it, for a moment
         p.turn("pole", 0, 0, 84 * ramp(dying, 0.45F, 0.8F)).move("pole", 0, -1.5F * ramp(dying, 0.45F, 0.8F), 0);
         stack.scale(1, 1 - 0.35F * drop - 0.5F * late, 1);
      }
      p.size("flame", (0.7F + 0.3F * flame), flame, (0.7F + 0.3F * flame)).turn("flame", 4 * sin(age * 0.31F) - 14 * walk, age * 4, 4 * sin(age * 0.27F));
   }

   // ---------------------------------------------------------------- the Mortician, loaded

   /** The mallet goes with the left hand: where that has gone when the arm is turned by {@code turn} degrees. */
   private static void mallet(DeepArt.Pose p, float held, float turn) {
      float a = (float)Math.toRadians(turn), y = -21 / 16.0F, z = 10 / 16.0F, ny = y * (float)Math.cos(a) - z * sin(a), nz = y * sin(a) + z * (float)Math.cos(a);
      p.move("mallet", -0.5F * held, (43 / 16.0F + ny - 25 / 16.0F) * held, (5 / 16.0F + nz - 6 / 16.0F + 0.2F) * held).turn("mallet", (turn - 74) * held, 0, 0);
   }

   static void loaded(DeepArt.Pose p, PoseStack stack, float age, int act, float t, float walk, float step, float dying, float beat, boolean inside, boolean holding) {
      if (inside) {
         // in the wall, load and all
         stack.scale(0.0001F, 0.0001F, 0.0001F);
         return;
      }
      float swing = sin(step) * walk, breath = sin(age * 0.05F), armR = 0, foreR = 0, hook = 0, held = 0, armL = 0;
      p.turn("legL", 24 * swing, 0, 0).turn("legR", -24 * swing, 0, 0).turn("shinL", 12 * Math.max(0, -swing), 0, 0).turn("shinR", 12 * Math.max(0, swing), 0, 0);
      p.turn("body", 3 + breath, 0, 5 * swing).turn("cabinet", 0, 0, -3 * sin(step - 0.6F) * walk).turn("head", -3 - breath, 4 * sin(age * 0.023F), 0);
      p.turn("skirt", -4 * walk, 3 * swing, 0).move("body", 0, 0.05F * Math.abs(swing), 0);
      float ring = walk;
      armL = 14 * swing;
      armR = -6 * swing;
      if (act == SLEEP) {
         // at work: one blow every six seconds
         float up = hold(beat, 88, 104, 116.5F, 119.6F), after = 1 - ramp(beat, 0, 10);
         held = 1;
         armL = -44 - 46 * up + 6 * after;
         armR = -52;
         foreR = -8;
         p.turn("body", 17 - 5 * up + 2 * after, 0, 0).turn("head", 22 - 4 * up, 6 * sin(age * 0.02F), 0);
         p.hide("hook");
         ring = after * 0.5F;
      } else if (act == WAKE) {
         float rest = 1 - ramp(t, 8, 26), turn = hold(t, 14, 24, 34, 46), take = ramp(t, 34, 52);
         held = 1 - ramp(t, 8, 18);
         armL = -44 * rest;
         armR = -52 * rest - 44 * hold(t, 28, 38, 46, 58);
         p.turn("body", 17 * rest, 0, 0).turn("head", 22 * rest, 34 * turn, 7 * turn);
         if (t < 34) {
            p.hide("hook");
         }
         p.size("hook", 1, 0.3F + 0.7F * take, 1);
         ring = hold(t, 12, 16, 40, 58);
      } else if (act == FIRST) {
         float back = hold(t, 1, 12, 14.5F, 18), through = hold(t, 14.5F, 18.5F, 23, 35);
         armR = -34 * back - 62 * through;
         hook = 62 * back + 82 * through;
         p.turn("body", 5 * back + 9 * through, 56 * back - 64 * through, 0).turn("head", 0, -40 * back + 30 * through, 0).turn("cabinet", 0, -9 * back + 12 * through, 0);
         p.turn("legR", 16 * back - 16 * through, 0, 0).turn("legL", -12 * back + 18 * through, 0, 0);
         ring = back + through;
      } else if (act == FIRST + 1) {
         float reach = hold(t, 1, 11, 19, 23), yank = hold(t, 19.5F, 23.5F, 27, 36);
         armR = -96 * reach + 18 * yank;
         hook = 36 * reach - 14 * yank;
         p.turn("body", 9 * reach - 15 * yank, -8 * reach + 26 * yank, 0).turn("head", -14 * reach, 0, 0);
         armL = -20 * reach + 20 * yank;
         ring = yank;
      } else if (act == FIRST + 2) {
         float stampR = hold(t, 1, 4, 4.4F, 5.5F), stampL = hold(t, 9, 12, 12.4F, 13.5F), over = ramp(t, 17, 25) * (1 - ramp(t, 84, 99)), kick = over * (1 - ramp(t, 78, 84));
         p.turn("legR", -32 * stampR, 0, 0).turn("legL", -32 * stampL, 0, 0).turn("body", 8 * hold(t, 2, 14, 16, 19), 0, 5 * stampR - 5 * stampL);
         stack.translate(0, -0.62F * over, 0.35F * over);
         stack.mulPose(Axis.XP.rotationDegrees(-31 * over));
         p.turn("legL", (-34 + 26 * sin(t * 0.7F)) * kick, 0, 0).turn("legR", (-34 - 26 * sin(t * 0.7F)) * kick, 0, 0);
         p.turn("head", 26 * over, 12 * kick * sin(t * 0.23F), 0);
         armR = -40 * over + 12 * kick * sin(t * 0.5F);
         armL = -46 * over - 14 * kick * sin(t * 0.5F);
         ring = stampR + stampL + kick * 0.6F;
      } else if (act == FIRST + 3) {
         float up = hold(t, 0, 2.6F, 3, 4.4F), back = hold(t, 7, 13, 14.5F, 17), out = hold(t, 14.5F, 17.5F, 20, 31);
         held = 1 - ramp(t, 6, 9);
         armL = -46 - 44 * up;
         armL = armL * (1 - ramp(t, 6, 10)) + 48 * back - 104 * out;
         p.turn("body", 6 - 6 * back + 12 * out, -22 * back + 26 * out, 0);
         ring = up + out;
      } else if (act == FIRST + 9) {
         // the hook goes in low, comes up with somebody on it, and goes over like a sling
         float back = hold(t, 1, 15, 19, 22), thrust = hold(t, 19, 22, 24, 31), up = holding ? ramp(t, 23, 32) : t > 48 ? 1 - ramp(t, 55, 59) : 0, wind = hold(t, 47, 54, 55, 58), cast = hold(t, 55, 59, 65, 78), load = up * sin(t * 0.45F);
         armR = 26 * back - 52 * thrust - 36 * up + 10 * wind - 66 * cast;
         hook = -30 * back + 100 * thrust + 54 * up - 12 * wind + 98 * cast + 2.5F * load;
         armL = -18 * back + 20 * thrust - 66 * up + 40 * cast;
         p.turn("body", 11 * back + 12 * thrust - 9 * up - 6 * wind + 17 * cast, 30 * back - 14 * thrust + 12 * cast, 2 * load).turn("head", -8 * back - 16 * up, -22 * back + 10 * thrust, 0).turn("cabinet", 0, 0, -3 * load);
         p.turn("legR", 20 * back - 22 * thrust + 8 * up - 14 * cast, 0, 0).turn("legL", -14 * back + 20 * thrust - 10 * up + 16 * cast, 0, 0);
         ring = back * 0.5F + thrust + cast + 0.4F * up;
      } else if (act == FIRST + 10) {
         // cabinet first into the wall, as a drawer goes home; and out of it like one that is pulled
         float go = ramp(t, 0, 7) * (1 - ramp(t, 17, 18)), come = hold(t, 57, 59, 68, 79);
         stack.translate(0, 0.10F * go, 0);
         p.turn("body", -13 * go + 20 * come, 0, 0).turn("head", 10 * go - 14 * come, 0, 0);
         p.turn("legL", -30 * go + 26 * come + 6 * go * sin(t * 1.6F), 0, 0).turn("legR", -30 * go - 28 * come - 6 * go * sin(t * 1.6F), 0, 0);
         armL = -34 * go - 78 * come;
         armR = -30 * go - 60 * come;
         hook = 10 * go + 26 * come;
         ring = go + come;
      } else if (act == REEL) {
         float w = sin(t * 0.33F);
         p.turn("body", -11 + 4 * sin(t * 0.8F), 0, 8 * w).turn("head", -14, 18 * w, 12 * w).turn("legL", -9, 0, 0).turn("legR", 12, 0, 0);
         armR = 16;
         armL = -30 + 14 * w;
         hook = -12;
         ring = 0.8F;
      } else if (act == FIRST + 8) {
         // two buckles, then the load goes down where the thing itself will stand
         float reach = hold(t, 1, 5, 12, 16), down = ramp(t, 12, 23.4F);
         p.turn("body", -3 - breath + 9 * reach, 0, 0).turn("head", 16 * reach, 0, 0);
         p.turn("armL", -38 * reach, 0, 22 * reach).turn("foreL", -52 * reach, 0, 0).turn("armR", 0, 0, -10 * reach).turn("foreR", -34 * reach, 0, 0);
         p.move("cabinet", 0, -1.62F * down, -0.38F * down);
         if (t > 12) {
            p.hide("straps");
         }
         ring = reach;
         stack.translate(0, -0.1F * hold(t, 13, 20, 22, 24), 0);
      }
      if (dying > 0) {
         float d = ramp(dying, 0, 0.4F);
         stack.translate(0, -1.0F * d, 0);
         p.turn("body", 40 * d, 0, 0).turn("legL", -80 * d, 0, 0).turn("legR", -80 * d, 0, 0).turn("head", 24 * d, 0, 0);
      }
      p.turn("armR", armR, 0, 0).turn("foreR", foreR, 0, 0).turn("hook", hook - armR - foreR, 0, 0).turn("armL", armL, 0, 0);
      if (held > 0) {
         mallet(p, held, armL);
      }
      for (int i = 0; i < 4; i++) {
         float r = sin(age * 0.9F + i * 1.9F) * 7 * Math.min(1.4F, ring) + sin(age * 0.06F + i) * 1.5F;
         p.turn("tags" + i, r, r * 0.6F, 0);
      }
      // what is in the drawers does not lie still
      for (int i = 0; i < 9; i++) {
         float k = hold((age + i * 37) % 260, 0, 3, 6, 12);
         p.move("c" + i, 0, 0, -0.07F * k);
      }
   }

   // ---------------------------------------------------------------- the Mortician, unloaded

   static void unloaded(DeepArt.Pose p, PoseStack stack, float age, int act, float t, float walk, float step, float dying, boolean inside, boolean holding) {
      if (inside) {
         // in the wall, and nowhere to be seen
         stack.scale(0.0001F, 0.0001F, 0.0001F);
         return;
      }
      float swing = sin(step * 0.8F) * walk, armR = 0, armL = 0, foreR = 0, foreL = 0, hook = 0, out = 0, slot = 1, trail = walk, lean = 9 * walk;
      p.turn("legL", 20 * swing, 0, 0).turn("legR", -20 * swing, 0, 0).turn("head", 3 * sin(age * 0.031F) - 6 * walk, 5 * sin(age * 0.021F), 3 * sin(age * 0.017F));
      armL = 10 * swing + 2 * sin(age * 0.045F);
      armR = -7 * swing;
      if (act == FIRST + 3) {
         float up = hold(t, 0, 3, 3.4F, 5), back = hold(t, 7, 13, 14.5F, 17), go = hold(t, 14.5F, 17.5F, 20, 31);
         armL = -52 * hold(t, 0, 2, 6, 9) - 40 * up + 60 * back - 112 * go;
         foreL = -48 * hold(t, 0, 3, 6, 9) - 30 * back;
         p.turn("body", 0, -30 * back + 34 * go, 0);
         lean += 10 * go;
      } else if (act == FIRST + 1) {
         float reach = hold(t, 1, 11, 19, 23), yank = hold(t, 19.5F, 23.5F, 27, 36);
         armR = -128 * reach + 24 * yank;
         hook = 24 * reach - 20 * yank;
         lean += 10 * reach - 14 * yank;
         p.turn("body", 0, -8 * reach + 34 * yank, 0);
      } else if (act == FIRST + 4) {
         float up = hold(t, 0, 10, 12.5F, 16), down = hold(t, 12.5F, 16, 18, 22), back = hold(t, 18, 23, 24.5F, 28), low = hold(t, 24.5F, 28, 32, 43);
         armR = -162 * up - 58 * down - 30 * back - 58 * low;
         foreR = -16 * up;
         hook = -46 * up + 96 * down + 70 * back + 98 * low;
         armL = -90 * up - 20 * down + 24 * low;
         lean += -9 * up + 24 * down + 12 * back + 22 * low;
         p.turn("body", 0, 12 * up - 10 * down + 54 * back - 62 * low, 0).turn("head", 0, -30 * back + 34 * low, 0);
         trail = down + low;
      } else if (act == FIRST + 5) {
         float go = ramp(t, 0, 8) * (1 - ramp(t, 16, 18)), come = hold(t, 57, 59, 70, 84);
         lean += -16 * go + 44 * come;
         armL = -54 * go - 118 * come;
         armR = -54 * go - 118 * come;
         out = 24 * go - 6 * come;
         p.turn("legR", -34 * come, 0, 0).turn("legL", 30 * come, 0, 0).turn("head", -26 * come + 10 * go, 0, 0);
         slot = 1 + 0.5F * come;
         trail = -1.4F * go + 1.6F * come;
         if (t > 16 && t < 78) {
            p.hide("hook");
         }
      } else if (act == FIRST + 6) {
         float up = hold(t, 0, 7, 9, 12), pull = hold(t, 9, 12, 18, 26);
         armR = -172 * up - 70 * pull;
         hook = 4 * up + 10 * pull;
         armL = -150 * up - 20 * pull;
         out = 14 * up;
         lean += -8 * up + 12 * pull;
         p.turn("head", -26 * up + 12 * pull, 0, 0);
      } else if (act == FIRST + 7) {
         float wide = hold(t, 1, 14, 20, 24), grab = hold(t, 20.5F, 24, 28, 38), stand = ramp(t, 40, 52);
         armL = -58 * wide - 84 * grab - 66 * stand;
         armR = -58 * wide - 84 * grab;
         out = 46 * wide - 9 * grab;
         foreL = -12 * wide - 20 * grab;
         foreR = foreL;
         lean += -7 * wide + 30 * grab + 5 * stand;
         slot = 1 + 0.9F * wide;
         if (t < 40) {
            p.hide("hook");
         }
         if (stand > 0) {
            // a hand on the front, the other punches the tag
            float k = hold((t + 12) % 24, 6, 15, 22, 23.6F);
            foreR = -80 * stand - 26 * k * stand;
            armR += -14 * stand;
            p.hide("hook");
         }
      } else if (act == FIRST + 8) {
         float bent = 1 - ramp(t, 26, 46), loose = 1 - ramp(t, 30, 58);
         stack.scale(1, 1 - 0.38F * bent, 1);
         lean = 52 * bent;
         armL = -46 * bent;
         armR = -30 * bent;
         p.turn("head", 26 * bent - 10 * hold(t, 40, 48, 60, 80) - 24 * hold(t, 74, 84, 110, 120), 0, 0);
         p.size("veil1", 1, 1 - 0.6F * loose, 1).turn("veil0", -9 * hold(t, 30, 42, 50, 70), 0, 0);
         if (t < 114) {
            p.mode("slot", 2);
         }
         slot = 1 + hold(t, 114, 118, 124, 136);
         trail = hold(t, 30, 40, 50, 70);
      } else if (act == FIRST + 9) {
         float back = hold(t, 1, 15, 19, 22), thrust = hold(t, 19, 22, 24, 31), up = holding ? ramp(t, 23, 32) : t > 48 ? 1 - ramp(t, 55, 59) : 0, wind = hold(t, 47, 54, 55, 58), cast = hold(t, 55, 59, 65, 78), load = up * sin(t * 0.45F);
         armR = 34 * back - 58 * thrust - 27 * up + 14 * wind - 84 * cast;
         foreR = -26 * back;
         hook = -20 * back + 98 * thrust + 45 * up - 16 * wind + 100 * cast + 2.5F * load;
         armL = -38 * back + 26 * thrust - 20 * up - 30 * wind + 44 * cast;
         foreL = -40 * up;
         out = 6 * up;
         lean += 18 * back + 20 * thrust - 11 * up - 8 * wind + 26 * cast;
         p.turn("body", 0, 38 * back - 20 * thrust + 14 * cast, 3 * load).turn("head", -14 * up, -30 * back + 16 * thrust, 5 * load).turn("legR", 24 * back - 26 * thrust - 16 * cast, 0, 0).turn("legL", -18 * back + 24 * thrust + 20 * cast, 0, 0);
         slot = 1 + 0.35F * up + 0.4F * cast;
         trail = thrust + cast;
      } else if (act == FIRST + 10) {
         // straight as a candle, as if the floor moved and not they
         float go = ramp(t, 0, 8) * (1 - ramp(t, 16, 18)), come = hold(t, 57, 59, 68, 79);
         lean += -7 * go - 5 * come;
         armL = -12 * go + 20 * come;
         armR = -12 * go - 34 * come;
         foreL = -70 * go;
         foreR = -70 * go;
         out = 3 * go + 30 * come;
         hook = 14 * come;
         p.turn("head", 16 * go - 8 * come, 18 * come * sin(t * 0.2F), 0);
         slot = 1 - 0.6F * go + 0.6F * come;
         trail = -1.2F * go + 2 * come;
         if (t > 16 && t < 58) {
            p.hide("hook");
         }
      } else if (act == REEL) {
         float w = sin(t * 0.36F);
         lean = -13 + 5 * w;
         armL = -34 + 18 * w;
         armR = 14;
         out = 16;
         p.turn("head", -20, 24 * w, 14 * w).turn("legL", -12, 0, 0).turn("legR", 14, 0, 0);
         slot = 0.6F + 0.3F * sin(t * 2.1F);
      }
      if (dying > 0) {
         float d = dying * 120, kneel = hold(d, 0, 13, 48, 58), bow = hold(d, 2, 15, 46, 58), lie = ramp(d, 52, 74), fold = ramp(d, 72, 90);
         armL = -20 * bow;
         armR = -20 * bow;
         lean = 26 * bow;
         out = 0;
         slot = Math.max(0.05F, 1 - ramp(d, 84, 100));
         p.turn("head", 24 * bow, 0, 0).turn("legL", -72 * kneel, 0, 0).turn("legR", 40 * kneel, 0, 0);
         stack.translate(0, -1.1F * kneel + 1.12F * lie, 0);
         stack.mulPose(Axis.XP.rotationDegrees(-90 * lie));
         if (d > 22) {
            p.hide("hook");
         }
         // the veil is drawn straight, and lies under them
         p.turn("veil0", 13 * lie, 0, 0).size("veil1", 1 - 0.3F * lie, 1 - 0.55F * lie, 1).turn("veil1", 4 * lie, 0, 0);
         if (d > 60) {
            p.hide("veil2");
         }
         // hands crossed below the tag
         p.turn("foreL", -146 * fold, 0, 0).turn("foreR", -150 * fold, 0, 0).turn("armL", -6 * fold, 0, 13 * fold).turn("armR", -8 * fold, 0, -13 * fold);
         trail = 0;
      }
      p.turn("body", lean, 0, 0).turn("armL", armL - lean * 0.6F, 0, -out).turn("armR", armR - lean * 0.6F, 0, out).turn("foreL", foreL, 0, 0).turn("foreR", foreR, 0, 0);
      p.turn("hook", hook - armR - foreR - lean * 0.4F, 0, 0).size("slot", 1, slot, 1);
      for (int i = 0; i < 4; i++) {
         p.turn("robe" + i, 3 * sin(age * 0.07F + i * 1.6F) - lean * 0.55F - 5 * trail, 0, 2.4F * sin(age * 0.055F + i * 2.3F));
      }
      if (dying == 0) {
         p.turn("veil0", 2 * sin(age * 0.05F) + 6 * trail - lean * 0.5F, 2 * sin(age * 0.033F), 0).turn("veil1", 3 * sin(age * 0.05F - 0.8F) + 5 * trail, 0, 0).turn("veil2", 3 * sin(age * 0.05F - 1.6F) - 2 * trail, 3 * sin(age * 0.04F), 0)
            .turn("veil3", 2 * sin(age * 0.05F - 2.4F) - 4 * trail, 5 * sin(age * 0.04F - 0.7F), 0);
      }
   }

   // ---------------------------------------------------------------- the drawers

   /** How far one block of six stands open. {@code order} goes from 0 at the top north to 47 behind the hunter. */
   static float open(int state, float since, int order, int row) {
      int doing = state & 7;
      if (doing == 1) {
         float at = 24 + order * 40.0F / 47;
         return 2.5F * ramp(since, at, at + 7) - 2.2F * ramp(since, 76, 88) * ramp(since, at, at + 7) + 0.03F * hold(since, at + 6, at + 7, at + 9, at + 12) * sin(since * 4);
      }
      if (doing == 2) {
         return 0.3F;
      }
      return doing == 3 ? 0.3F * (1 - ramp(since, row * 1.25F, row * 1.25F + 8)) : 0;
   }

   static void hall(DeepArt.Pose p, float age, int state, float since) {
      int doing = state & 7;
      if (doing != 0) {
         for (int hour = 0; hour < 12; hour++) {
            float t = hour * 30 + 180;
            float x = -(float)Floor05Tower.wallX(t), z = -(float)Floor05Tower.wallZ(t);
            for (int k = 0; k < 4; k++) {
               float o = open(state, since, k * 12 + hour, 34 - k * 10);
               p.move("d" + hour + "_" + k, x * o, 0, z * o);
            }
         }
      }
      // Drawer 00001: rattles once, slides open; and is the last to shut
      float king = doing == 1 ? 2.6F * ramp(since, 12, 34) : doing == 2 ? 2.6F : doing == 3 ? 2.6F * (1 - ramp(since, 62, 73)) : 0;
      p.move("king", doing == 1 ? 0.03F * hold(since, 0, 1, 5, 8) * sin(since * 5) : 0, 0, king);
      // the gate over the walk
      boolean shut = (state & 8) != 0;
      float gate = shut ? doing == 0 ? 1 - ramp(since, 0, 12) : 0 : doing == 3 ? ramp(since, 0, 16) : 1;
      if (gate >= 1) {
         p.hide("gate");
      } else {
         p.move("gate", (float)Floor05Tower.wallX(250) * 5.4F * gate, 0, (float)Floor05Tower.wallZ(250) * 5.4F * gate);
      }
      float up = doing == 3 ? ramp(since, 90, 130) : 0;
      p.move("lower", 0, 4.9F * up, 0).turn("winch", doing == 3 ? 360 * 3 * ramp(since, 84, 134) : 0, 0, 0);
      p.turn("lamp", 0.7F * sin(age * 0.021F), 0, 0.6F * sin(age * 0.017F + 1));
      for (int i = 0; i < 3; i++) {
         p.turn("litter" + i, 1.1F * sin(age * 0.019F + i * 2), 0, 1.3F * sin(age * 0.015F + i)).turn("litter" + i, 0, 9 * sin(age * 0.008F + i * 1.3F), 0);
      }
   }

   static void drawer(DeepArt.Pose p, PoseStack stack, float age, int state, float since) {
      int mode = state % 10;
      float length = state / 10, out = 0, jitter = 0;
      boolean glow = false, load = mode < 5;
      switch (mode) {
         case 1 -> {
            out = 0.1F + 0.12F * ramp(since, 0, 20);
            jitter = 0.035F + 0.03F * ramp(since, 0, 22);
            glow = true;
         }
         case 2 -> {
            float f = Math.min(1, since / 8.0F);
            out = length * f + 0.25F * hold(since, 8, 9, 9.5F, 14);
            glow = since < 9;
         }
         case 3 -> {
            out = length;
            jitter = 0.05F;
            glow = true;
         }
         case 4 -> out = length * (1 - ramp(since, 0, 10) * ramp(since, -6, 10));
         case 5 -> jitter = 0.09F * Math.max(0, 1 - (since % 26) / 9.0F);
         case 6 -> {
            out = length * ramp(since, -2, length > 6 ? 10 : 6) * (1 - ramp(since, 20, 32));
            glow = since < 10 && length > 6;
         }
         case 7 -> out = length * ramp(since, 0, 34) * (1 - ramp(since, 82, 97));
         default -> {
         }
      }
      stack.scale(1, 1.35F, 1);
      out = Math.max(0, out + jitter * sin(age * 2.9F));
      p.move("front", jitter * 0.4F * sin(age * 3.7F), 0, out);
      float[] from = {0, 0.3F, 0.62F}, to = {0.42F, 0.74F, 1};
      for (int i = 0; i < 3; i++) {
         if (out < 0.3F) {
            p.hide("rail" + i);
         } else {
            p.move("rail" + i, 0, 0, out * from[i] - (from[i] == 0 ? 0.2F : 0)).size("rail" + i, 1, 1, (out * (to[i] - from[i]) + (from[i] == 0 ? 0.2F : 0)) / 24);
         }
      }
      if (!glow) {
         p.hide("glow");
      } else {
         float pulse = 1 + 0.02F * sin(age * 0.9F);
         p.size("glow", pulse, pulse, 1.3F);
      }
      if (!load || length > 0 && out < 1) {
         p.hide("load");
      }
   }

   static void shove(DeepArt.Pose p, float age, int state, float since) {
      float out = 0;
      if (state == 1) {
         out = 0.06F + 0.05F * sin(age * 3);
      } else if (state == 2) {
         out = 3 * ramp(since, -1, 4) * (1 - ramp(since, 14, 27));
      } else if (state == 3) {
         out = 2.5F * ramp(since, 0, 7) * (1 - ramp(since, 44, 56));
      }
      if (state != 1) {
         p.hide("glow");
      }
      p.move("out", 0, 0, out);
   }

   static void drop(DeepArt.Pose p, PoseStack stack, int state, float since) {
      boolean living = (state & 1) == 1;
      float far = state % 1000 / 2 / 4.0F, high = state / 1000, f = Math.clamp((since - 5) / 21.0F, 0, 1), down = ramp(since, 26, 29), gone = ramp(since, 52, 74);
      stack.translate(0, (high + 0.6F) * (1 - f * f) + 0.15F * (1 - f), -far * (1 - f));
      p.turn("fall", 300 * f - 300, 26 * f, 40 * sin(f * 3.1F)).turn("sheet", 34 * (1 - down) * sin(since * 0.8F), 0, 14 * sin(since));
      if (since < 4) {
         p.hide("fall");
      }
      p.size("fall", 1 + 0.12F * down, 1 - 0.3F * down, 1 + 0.12F * down).move("fall", 0, -0.12F * down, 0).size("sheet", 1, 1 - 0.75F * down, 1);
      if (!living && gone > 0) {
         stack.translate(0, -0.95F * gone, 0);
      }
   }

   /** The Traybearer's tray on its way: out at 1.1 blocks a tick, home at 1. The state tells how steeply. */
   static void disc(DeepArt.Pose p, PoseStack stack, int state, float since) {
      boolean home = state > 6000;
      float slope = (state - (home ? 11000 : 1000)) / 100.0F, flat = (home ? 1.0F : 1.1F) / (float)Math.sqrt(1 + slope * slope);
      stack.translate(0, slope * flat * since, flat * since);
      p.turn("disc", 5 * sin(since * 1.1F), (home ? -31 : 43) * since, 4 * sin(since * 0.9F)).turn("cord", 6 * sin(since * 1.3F), (home ? 180 : 0) + 9 * sin(since * 0.8F), 0);
   }

   static void fallen(DeepArt.Pose p, float age, float since) {
      float up = ramp(since, 34, 80);
      p.size("heap", 1 - 0.3F * up, 1 + 2.4F * up, 1 - 0.42F * up).turn("heap", 4 * up * sin(age * 0.9F), 0, 5 * up * sin(age * 0.7F));
      p.size("light", 0.3F + 0.7F * ramp(since, 0, 40), 1, 0.3F + 0.7F * ramp(since, 0, 40));
   }

   static void cabinet(DeepArt.Pose p, PoseStack stack, float age, int state, float since) {
      if (state == 10) {
         float f = ramp(since, 0, 14), sink = ramp(since, 40, 68);
         stack.translate(0, 0.35F * f - 1.2F * sink, 0);
         stack.mulPose(Axis.XP.rotationDegrees(-86 * f * f));
         stack.scale(1 + 0.05F * f, 1 - 0.06F * f, 1 - 0.45F * f);
         for (int i = 0; i < 9; i++) {
            p.move("c" + i, 0.1F * (i % 3 - 1) * f, 0, -0.55F * f).turn("c" + i, 20 * f * sin(i * 2.1F), 0, 25 * f * sin(i * 1.3F)).mode("c" + i, 2);
         }
         return;
      }
      float hit = state > 0 ? Math.max(0, 1 - since / 10) : 0;
      stack.mulPose(Axis.ZP.rotationDegrees((3.5F * hit * sin(since * 1.8F)) + state * 0.7F * (state % 2 == 0 ? 1 : -1)));
      for (int i = 0; i < 9; i++) {
         float k = hold((age + i * 61) % 190, 0, 4, 9, 16), burst = Math.max(0, 1 - since / 34) * Math.max(0, sin(since * 0.45F + i * 2.4F));
         p.move("c" + i, 0, 0, -0.08F * k - 0.42F * burst - 0.045F * state * (i % 3 == state % 3 ? 1 : 0.3F)).turn("c" + i, 0, 0, i % 4 == state % 4 ? 2.2F * state : 0);
      }
   }

   static void tag(DeepArt.Pose p, PoseStack stack, float age, int state, float since) {
      if (state >= 500) {
         boolean back = state > 6000;
         float slope = (state - (back ? 11000 : 1000)) / 100.0F, speed = back ? 1.6F : 1.2F, flat = speed / (float)Math.sqrt(1 + slope * slope);
         stack.translate(0, slope * flat * since - 0.6F, flat * since);
         p.turn("tag", since * 47, since * 21, 0);
      } else if (state == 1) {
         float drop = Math.max(0, 1 - since / 26);
         p.turn("tag", 0, 0, 38 * drop * sin(since * 0.7F));
      } else {
         stack.translate(0, 0.06F * sin(age * 0.12F), 0);
         p.turn("tag", 0, age * 4, 5 * sin(age * 0.15F));
      }
   }
}
