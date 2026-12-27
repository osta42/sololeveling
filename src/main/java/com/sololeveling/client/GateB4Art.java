package com.sololeveling.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.sololeveling.FloorMob;
import com.sololeveling.FloorProp;
import com.sololeveling.GateB4;
import com.sololeveling.GateB4Folk;
import com.sololeveling.GateB4Seneschal;
import com.sololeveling.GateLord;
import com.sololeveling.GateRoll;
import org.joml.Vector3f;

/** How Thornkeep moves, and its light: a dusk that has lasted a hundred years, until the roses open. */
final class GateB4Art extends FloorArt {
   // ---------------------------------------------------------------- creatures

   @Override
   void pose(FloorMob mob, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int act, float t, float walk, float step, float dying) {
      switch (shape) {
         case "trencherman", "marshal" -> knight(shape.equals("marshal"), p, stack, age, act, t, walk, step, dying);
         case "pricket" -> pricket(p, stack, age, act, t, walk, step, dying);
         case "rambler" -> rambler(p, stack, age, act, t, walk, step, dying);
         case "seneschal" -> seneschal(mob, p, stack, age, act, t, walk, step, dying);
         default -> {
         }
      }
   }

   /** How he sits at table: thighs forward, shins down, his chin on his chest. */
   private static void sit(DeepArt.Pose p, PoseStack stack, float k, float age, float lie) {
      stack.translate(0, -0.3F * k, -0.3F * k);
      p.turn("legL", -84 * k, 8 * k, 0).turn("legR", -84 * k, -8 * k, 0).turn("shinL", 84 * k, 0, 0).turn("shinR", 84 * k, 0, 0).turn("apron", -70 * k, 0, 0).turn("train", 12 * k, 0, 0);
      p.turn("body", (12 + 1.2F * sin(age * 0.05F)) * k + 34 * lie, 0, 0).turn("head", 26 * k - 10 * lie, 16 * lie, 14 * lie);
      p.turn("armL", (-26 - 24 * lie) * k, 12 * k, 0).turn("foreL", (-58 + 20 * lie) * k, 0, 0).turn("armR", (-26 - 30 * lie) * k, -12 * k, 0).turn("foreR", (-58 + 26 * lie) * k, 0, 0);
   }

   private static void knight(boolean marshal, DeepArt.Pose p, PoseStack stack, float age, int act, float t, float walk, float step, float dying) {
      float swing = sin(step * 6.2832F) * 28 * walk, bow = 3 + 1.5F * sin(age * 0.06F), turn = 0, head = 0, armL = -34, foreL = -56, armR = -14, armRz = 0, foreR = -34, crouch = 0, sword = 0, stepOn = 0;
      String blade = marshal ? "spit" : "sword";
      if (marshal) {
         armL = -50;
         foreL = -40;
         foreR = -50;
         sword = 30;
      }
      if (act == FloorMob.SLEEP || act == FloorMob.WAKE) {
         float k = act == FloorMob.SLEEP ? 1 : 1 - ramp(t, 8, marshal ? 34 : 26);
         sit(p, stack, k, age, 0);
         float up = 1 - k;
         p.turn("armL", armL * up, 0, 0).turn("foreL", foreL * up, 0, 0).turn("armR", armR * up, 0, 0).turn("foreR", foreR * up, 0, 0).turn(blade, sword * up + (marshal ? 80 : 0) * k, 0, 0);
         if (!marshal) {
            // the stool goes over behind him
            float over = act == FloorMob.WAKE ? ramp(t, 14, 24) : 0;
            p.turn("stool", -88 * over, 0, 0).move("stool", 0, 0.1F * over, -0.5F * over);
            if (act == FloorMob.SLEEP) {
               p.turn("platter", 0, 0, 0);
            }
         }
         if (act == FloorMob.SLEEP) {
            p.mode("head", (int)(age / 40) % 9 == 0 ? 1 : 0);
         }
         return;
      }
      if (!marshal) {
         p.hide("stool");
      }
      switch (act) {
         case FloorMob.REEL, GateB4Folk.Folk.OPEN -> {
            bow = -16 + 4 * sin(age * 0.5F);
            head = -14;
            armL = 10;
            armR = 24;
            foreL = -20;
         }
         default -> {
         }
      }
      if (!marshal && act == GateB4Folk.Trencherman.HACK) {
         float back = hold(t, 0, 10, 13, 15), on = hold(t, 13, 17, 24, 38);
         armR += -150 * back - 34 * on;
         foreR += 6 * back + 20 * on;
         sword = -24 * back + 40 * on;
         bow += -8 * back + 26 * on;
         turn = -18 * back + 12 * on;
         stepOn = 18 * on;
      } else if (!marshal && act == GateB4Folk.Trencherman.TURNS) {
         float a = hold(t, 0, 8, 10, 13), b = hold(t, 10, 14, 20, 25), c = hold(t, 25, 30, 34, 48);
         turn = -56 * a + 50 * b - 56 * c;
         armR += -44 * (a + b + c);
         armRz = -30 * a + 26 * b - 20 * c;
         foreR += 24 * (a + b + c);
         sword = 20 * b;
         bow += 8 * (b + c);
         stepOn = 12 * (b + c);
      } else if (!marshal && act == GateB4Folk.Trencherman.PLATTER) {
         float back = hold(t, 0, 8, 10, 12), on = hold(t, 10, 14, 18, 32);
         turn = 40 * back - 36 * on;
         armL += 26 * back - 40 * on;
         foreL += -20 * back + 44 * on;
         bow += 14 * on;
         stepOn = 20 * on;
      } else if (marshal && act == GateB4Folk.Marshal.SPIT) {
         float back = hold(t, 0, 13, 17, 19), on = hold(t, 17, 20, 28, 46), level = Math.max(back, on);
         turn = -44 * back + 22 * on;
         armR += 40 * back - 52 * on;
         foreR += 10 * level;
         sword = -armR - foreR - bow + 4 * level;
         bow += -4 * back + 16 * on;
         sword -= 12 * on;
         stepOn = 24 * on;
      } else if (marshal && act == GateB4Folk.Marshal.ROUND) {
         float back = hold(t, 0, 14, 18, 20), on = hold(t, 18, 23, 30, 46), level = Math.max(back, on);
         turn = -80 * back + 90 * on;
         armR += -14 * level;
         sword = -armR - foreR - bow * level + 6 * level;
         armL += 30 * level;
         bow += 8 * level;
      } else if (marshal && act == GateB4Folk.Marshal.SEAT) {
         // up, and then down on it with all he has
         float up = hold(t, 0, 14, 19, 23), down = hold(t, 20, 24, 44, 58);
         stack.translate(0, 0.7F * up, 0);
         crouch = 0.5F * down;
         bow += -14 * up + 18 * down;
         head = 10 * down;
         armR += -50 * up;
         armL += -30 * up;
      }
      if (dying > 0) {
         float k = ramp(dying, 0, 0.4F), l = ramp(dying, 0.35F, 0.9F);
         crouch = 0.45F * k;
         bow = 20 * k + 58 * l;
         head = 24 * k;
         armL = armR = 10 * k;
         foreL = foreR = -20;
         sword = 60 * l;
         stack.translate(0, -0.2F * l, 0);
         if (dying > 0.6F) {
            p.mode("head", 2);
         }
      }
      stack.translate(0, 0.05F * walk * Math.abs(sin(step * 6.2832F)) - crouch, 0);
      float knee = crouch * 95;
      p.turn("body", bow, turn, 0).turn("head", head - bow * 0.4F, -turn * 0.5F, 0).turn("visor", act == FloorMob.REEL ? -30 : 0, 0, 0);
      p.turn("armL", armL - swing * 0.3F, 0, 0).turn("foreL", foreL, 0, 0).turn("armR", armR + swing * 0.4F, 0, armRz).turn("foreR", foreR, 0, 0).turn(blade, sword, 0, 0);
      p.turn("legL", swing - knee - stepOn, 0, 0).turn("legR", -swing - knee + stepOn * 0.7F, 0, 0).turn("shinL", Math.max(0, -swing) * 0.9F + knee * 1.9F + stepOn, 0, 0).turn("shinR", Math.max(0, swing) * 0.9F + knee * 1.9F, 0, 0);
      p.turn("apron", -Math.abs(swing) * 0.7F - stepOn * 0.6F - knee * 0.6F, 0, 2 * sin(age * 0.07F)).turn("train", Math.abs(swing) * 0.6F + 4 * walk, 0, 0).turn("napkin", bow * -0.5F + 5 * walk * sin(step * 12.566F), 0, 0);
      p.turn("crest", -6 * walk + 3 * sin(age * 0.09F), 0, 0);
   }

   private static void pricket(DeepArt.Pose p, PoseStack stack, float age, int act, float t, float walk, float step, float dying) {
      float lean = 2 * sin(age * 0.08F) + 8 * walk, side = 6 * walk * sin(step * 6.2832F), flame = 1, arms = 0, crouch = 0, turn = 0;
      for (int i = 0; i < 3; i++) {
         float s = sin(step * 6.2832F + i * 2.1F) * walk;
         p.turn("leg" + i, 14 * s, 10 * s, 12 * s * (i - 1));
      }
      if (act == FloorMob.SLEEP || act == FloorMob.WAKE) {
         float k = act == FloorMob.SLEEP ? 1 : 1 - ramp(t, 2, 14);
         lean = 10 * k;
         crouch = 0.12F * k;
         flame = 1 - 0.75F * k;
         arms = 24 * k;
      } else if (act == FloorMob.REEL || act == GateB4Folk.Folk.OPEN) {
         lean = -26 + 5 * sin(age * 0.5F);
         flame = 0.3F;
         arms = 40;
      } else if (act == GateB4Folk.Pricket.SPILL) {
         float back = hold(t, 0, 10, 13, 15), on = hold(t, 13, 17, 22, 36);
         lean += -26 * back + 48 * on;
         flame = 1 + 1.1F * back - 0.6F * on;
         arms = -30 * back + 20 * on;
      } else if (act == GateB4Folk.Pricket.FLARE) {
         float up = hold(t, 0, 14, 18, 20), on = hold(t, 18, 21, 26, 40);
         crouch = 0.2F * up;
         flame = 1 - 0.6F * up + 1.8F * on;
         arms = 40 * up - 50 * on;
         turn = 380 * ramp(t, 16, 30);
      }
      if (dying > 0) {
         float k = ramp(dying, 0, 0.6F);
         lean = 88 * k;
         stack.translate(0, -0.42F * k, 0);
         flame = 1.6F * (1 - ramp(dying, 0.4F, 0.9F));
         p.size("head", 1, 1 - 0.55F * ramp(dying, 0.3F, 1), 1);
      }
      stack.translate(0, 0.07F * walk * Math.abs(sin(step * 6.2832F)) - crouch, 0);
      p.turn("body", lean, turn, side).turn("head", -lean * 0.3F, 0, 0).turn("armL", 0, 0, arms).turn("armR", 0, 0, -arms);
      float f = flame * (1 + 0.14F * sin(age * 0.7F));
      p.size("flame", 0.8F + 0.2F * f, f, 0.8F + 0.2F * f).turn("flame", -lean, 0, 6 * sin(age * 0.31F)).size("fireL", 1, f, 1).size("fireR", 1, f, 1).turn("fireL", 0, 0, -arms).turn("fireR", 0, 0, arms);
      if (flame < 0.06F) {
         p.hide("flame").hide("fireL").hide("fireR");
      }
   }

   private static void rambler(DeepArt.Pose p, PoseStack stack, float age, int act, float t, float walk, float step, float dying) {
      float lean = 0, crouch = 0.03F * sin(age * 0.08F), curl = 0, jaw = 6 + 5 * sin(age * 0.2F);
      float[] whip = {-70, -62, -58, -46};
      for (int i = 0; i < 4; i++) {
         whip[i] += 5 * sin(age * 0.09F - i * 0.7F);
      }
      if (act == FloorMob.SLEEP || act == FloorMob.WAKE) {
         curl = act == FloorMob.SLEEP ? 1 : 1 - ramp(t, 2, 16);
         crouch = 0.42F * curl;
         jaw = 0;
      } else if (act == FloorMob.REEL || act == GateB4Folk.Folk.OPEN) {
         lean = -24 + 5 * sin(age * 0.5F);
         jaw = 34;
      } else if (act == GateB4Folk.Rambler.WHIP) {
         float back = hold(t, 0, 10, 14, 17), on = hold(t, 14, 18, 22, 38);
         for (int i = 0; i < 4; i++) {
            whip[i] += -10 * back + (i == 0 ? 74 : 62 - i * 2) * on;
         }
         whip[0] += 12 * on;
         lean = -16 * back + 14 * on;
         crouch += 0.1F * on;
      } else if (act == GateB4Folk.Rambler.POUNCE) {
         float low = hold(t, 0, 12, 15, 17), fly = hold(t, 16, 19, 34, 46);
         crouch += 0.28F * low;
         curl = 0.5F * fly;
         lean = -20 * fly + 10 * low;
         jaw = 40 * fly;
      }
      if (dying > 0) {
         curl = ramp(dying, 0, 0.7F) * 1.25F;
         crouch = 0.5F * ramp(dying, 0.1F, 0.7F);
         for (int i = 0; i < 4; i++) {
            whip[i] = whip[i] * (1 - ramp(dying, 0.2F, 0.9F));
         }
         if (dying > 0.7F) {
            p.mode("body", 2);
         }
      }
      stack.translate(0, -crouch, 0);
      p.turn("body", lean, 0, 3 * walk * sin(step * 6.2832F)).turn("jaw", jaw, 0, 0);
      for (int i = 0; i < 5; i++) {
         double a = Math.PI * 2 * (i + .5) / 5 + Math.PI / 2;
         float c = (float)Math.cos(a), s = (float)Math.sin(a), g = sin(step * 6.2832F + i * 2.5F) * walk, lift = Math.max(0, g) * 22 + 1.5F * sin(age * 0.1F + i) + crouch * 40 + curl * 26;
         // up and down is a turn about the axis across the leg
         p.turn("leg" + i, -lift * s, g * 16, lift * c).turn("shin" + i, (lift * 1.3F + curl * 62) * s, 0, -(lift * 1.3F + curl * 62) * c);
      }
      for (int i = 0; i < 4; i++) {
         p.turn("whip" + i, whip[i], i == 0 ? 0 : 4 * sin(age * 0.07F + i), 0);
      }
   }

   private static void seneschal(FloorMob mob, DeepArt.Pose p, PoseStack stack, float age, int act, float t, float walk, float step, float dying) {
      float bow = 5 + 1.4F * sin(age * 0.045F), turn = 0, head = 4 * sin(age * 0.03F), armL = -36, foreL = -52, armR = -22, foreR = -42, armRz = 0, armLz = 0, knife = 0, crouch = 0, flame = 1, cover = 0, lean = 3 * walk * sin(step * 6.2832F);
      switch (act) {
         case FloorMob.SLEEP, FloorMob.WAKE -> {
            float k = act == FloorMob.SLEEP ? 1 : 1 - ramp(t, 16, 44);
            bow = 32 * k + 5;
            head = 24 * k;
            crouch = 0.5F * k;
            flame = 1 - 0.95F * k;
         }
         case GateB4Seneschal.CARVE -> {
            float back = hold(t, 0, 14, 19, 21), on = hold(t, 19, 23, 34, 52);
            armR += -140 * back - 26 * on;
            foreR += 10 * back + 26 * on;
            knife = -20 * back + 44 * on;
            bow += -10 * back + 30 * on;
            turn = -14 * back + 8 * on;
            // the lid goes down and aside, so that his face is seen
            armL += 26 * back;
            armLz = 34 * back;
         }
         case GateB4Seneschal.SLICE -> {
            float a = hold(t, 0, 14, 19, 22), b = hold(t, 19, 24, 34, 41), c = mob.form() > 1 ? hold(t, 38, 44, 50, 66) : 0;
            turn = -72 * a + 70 * b - 74 * c;
            armR += -36 * (a + b + c);
            foreR += 30 * (a + b + c);
            armRz = -26 * a + 20 * b - 20 * c;
            bow += 10 * (a + b + c);
         }
         case GateB4Seneschal.COVER -> {
            float back = hold(t, 0, 10, 12, 15), on = hold(t, 12, 17, 24, 50);
            armL += 30 * back - 80 * on;
            foreL += 30 * on;
            turn = 34 * back - 26 * on;
            cover = ramp(t, 14, 16) - ramp(t, 42, 54);
         }
         case GateB4Seneschal.SERVE -> {
            float back = hold(t, 0, 16, 21, 23), on = hold(t, 21, 25, 34, 50);
            armL += -20 * back - 50 * on;
            armLz = -30 * back + 60 * on;
            turn = 50 * back - 44 * on;
            bow += 14 * on;
            cover = -1;
         }
         case GateB4Seneschal.WAX -> {
            float k = hold(t, 0, 8, 40, 58);
            bow += 26 * k;
            head = 20 * k + 6 * sin(t * 0.7F) * k;
            armL += -40 * k;
            armR += -40 * k;
            armLz = 40 * k;
            armRz = -40 * k;
            flame = 1 + 1.4F * k;
         }
         case GateB4Seneschal.TOAST -> {
            float k = hold(t, 0, 12, 40, 54);
            armR += -110 * k;
            foreR += 26 * k;
            // straight up, and it rings on the lid
            knife = 80 * k + 24 * k * Math.max(0, sin(t * 0.628F));
            armLz = 26 * k;
            armL += -30 * k;
            foreL += -16 * k;
            bow += -12 * k;
            head = -10 * k;
         }
         case FloorMob.REEL, GateB4Seneschal.OPEN -> {
            float k = act == FloorMob.REEL ? 1 : ramp(t, 0, 5);
            bow += 24 * k + 4 * sin(age * 0.4F);
            head = 20 * k;
            armL += 40 * k;
            armR += 40 * k;
            crouch = 0.3F * k;
            flame = 1 - 0.7F * k;
         }
         case GateLord.TURN -> {
            // out, all seven; then higher than before
            float out = hold(t, 0, 6, 20, 25), up = hold(t, 24, 28, 38, 50);
            flame = 1 - out + 1.8F * up;
            bow += 24 * out - 20 * up;
            head = 18 * out - 14 * up;
            armL += -60 * up;
            armR += -60 * up;
            armLz = 46 * up;
            armRz = -46 * up;
         }
         default -> {
         }
      }
      if (dying > 0) {
         // one candle after another, and then only the gown is there
         float a = ramp(dying, 0, 0.5F), b = ramp(dying, 0.45F, 1);
         bow = 5 + 30 * a;
         head = 26 * a;
         armL = armR = -20 + 20 * a;
         crouch = 0.3F * a + 1.3F * b;
         knife = 50 * a;
         for (int i = 0; i < 7; i++) {
            if (dying > 0.1F + i * 0.1F) {
               p.hide("flame" + i);
            }
         }
      }
      stack.translate(0, 0.04F * walk * Math.abs(sin(step * 6.2832F)) - crouch * 0.6F, 0);
      p.turn("hips", 0, turn * 0.3F, lean).turn("body", bow, turn * 0.7F, 0).turn("head", head - bow * 0.5F, -turn * 0.5F, 0);
      p.turn("armL", armL, 0, armLz).turn("foreL", foreL, 0, 0).turn("armR", armR, 0, armRz).turn("foreR", foreR, 0, 0).turn("knife", knife - 6, 0, 0).turn("cover", -armL - foreL - bow, 0, 0).turn("keys", -bow, 0, 5 * sin(age * 0.1F));
      if (cover > 0.5F) {
         p.hide("cover");
      }
      for (int i = 0; i < 12; i++) {
         double a = Math.PI * 2 * (i + .5) / 12;
         float c = (float)Math.cos(a), s = (float)Math.sin(a), out = 2 * sin(age * 0.06F + i) + 7 * walk * sin(step * 12.566F + i * 1.1F) + crouch * 34;
         p.turn("skirt" + i, -out * s, 0, out * c);
      }
      for (int i = 0; i < 7; i++) {
         float f = Math.max(0.05F, flame * (1 + 0.15F * sin(age * 0.6F + i * 1.7F)));
         p.size("flame" + i, 0.8F + 0.2F * f, f, 0.8F + 0.2F * f).turn("flame" + i, -8 * walk, 0, 5 * sin(age * 0.27F + i));
         if (flame < 0.1F) {
            p.hide("flame" + i);
         }
      }
   }

   // ---------------------------------------------------------------- things

   @Override
   void pose(FloorProp prop, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int state, float since) {
      if (shape.startsWith("briar")) {
         p.turn("cane", 0, 0, 0.12F * sin(age * 0.02F + shape.charAt(5)));
         roses(p, 8, state == 1 ? since : -1, 6, age);
         return;
      }
      switch (shape) {
         case "thicket" -> {
            float up = state == 0 ? ramp(since, 0, 9) : state == 1 ? 1 - ramp(since, 4, 34) : 1;
            for (int i = 0; i < 7; i++) {
               p.size("c" + i, 0.4F + 0.6F * up, up, 0.4F + 0.6F * up).turn("c" + i, 2 * sin(age * 0.06F + i), 0, 2 * sin(age * 0.05F + i * 2));
               if (up <= 0.02F) {
                  p.hide("c" + i);
               }
            }
            if (state == 1) {
               float glow = 1 - ramp(since, 26, 48);
               p.size("coals", glow, 1, glow);
            } else {
               p.hide("coals");
            }
            roses(p, 3, state == 2 ? since : -1, 4, age);
         }
         case "hedge" -> {
            float left = state == 0 ? 1 : 1 - ramp(since, 6, 40);
            for (int i = 0; i < 7; i++) {
               float mine = state == 0 ? 1 : 1 - ramp(since, 2 + 5 * (3 - Math.abs(i - 3)), 22 + 6 * (3 - Math.abs(i - 3)));
               p.size("h" + i, 0.4F + 0.6F * mine, mine, 0.6F + 0.4F * mine);
               if (mine <= 0.02F || left <= 0) {
                  p.hide("h" + i);
               }
            }
         }
         case "board", "crown" -> {
            boolean out = state == 1 && since > 6;
            if (shape.equals("crown")) {
               p.turn("hang", 1.6F * sin(age * 0.03F), 0, 1.6F * sin(age * 0.023F));
               if (out) {
                  p.hide("fire");
               } else {
                  p.size("fire", 1, 1 + 0.1F * sin(age * 0.5F), 1);
               }
            } else if (out) {
               p.mode("candles", 2);
            }
         }
         case "sitter" -> {
            float lie = state == 0 ? 0 : ramp(since, 0, 40);
            sit(p, stack, 1, age * (1 - lie) + prop.getId() * 7, lie);
            roses(p, "bloom", state == 1 ? since - 40 : -1, age);
            if (state == 1 && since > 24) {
               p.mode("head", 2);
            }
         }
         case "stand" -> {
            float over = state == 1 ? ramp(since, 1, 12) : state == 2 ? 1 - ramp(since, 20, 90) : 0, fire = state == 1 ? 1 - ramp(since, 12, 18) : state == 0 ? ramp(since, 0, 8) : 0;
            float pool = state == 1 ? hold(since, 12, 16, 44, 62) : 0;
            p.turn("stem", 86 * over * over + (state == 0 ? sin(age * 0.04F) : 0), 0, 0);
            if (fire <= 0.03F) {
               p.hide("fire");
            } else {
               p.size("fire", 1, fire * (1 + 0.08F * sin(age * 0.6F)), 1);
            }
            if (pool <= 0.03F) {
               p.hide("pool");
            } else {
               p.size("pool", 0.5F + 0.5F * pool, pool * (1 + 0.2F * sin(age * 0.9F)), 0.5F + 0.5F * pool);
            }
         }
         case "taper" -> {
            float left = Math.max(0.08F, state / 20.0F);
            p.size("wax", 1, left, 1).move("fire", 0, -4 * (1 - left), 0).size("fire", 1, 1 + 0.12F * sin(age * 0.5F), 1).turn("fire", 0, 0, 4 * sin(age * 0.21F));
            if (state == 0) {
               p.hide("fire");
            }
         }
         case "wheel" -> {
            float spin = state == 2 ? 0 : age * 3;
            p.turn("turn", 0, 0, spin);
         }
         case "dish" -> {
            float on = 1 - ramp(since, 16, 28);
            p.move("lid", 0, since < 3 ? (3 - since) * 1.5F : 0.05F * sin(since * 3) * Math.max(0, 1 - since / 12), 0).size("lid", on, on, on);
            if (on <= 0.03F) {
               p.hide("lid");
            }
         }
         default -> {
         }
      }
   }

   private static void roses(DeepArt.Pose p, int count, float since, float each, float age) {
      for (int i = 0; i < count; i++) {
         roses(p, "r" + i, since < 0 ? -1 : since - i * each, age);
      }
   }

   private static void roses(DeepArt.Pose p, String bone, float since, float age) {
      if (since <= 0) {
         p.hide(bone);
         return;
      }
      float k = ramp(since, 0, 26), s = k * (1 + 0.25F * hold(since, 14, 22, 26, 40));
      p.size(bone, s, s * (1.6F - 0.6F * k), s).turn(bone, 0, 70 * (1 - k), 2 * sin(age * 0.05F + bone.length()));
   }

   // ---------------------------------------------------------------- its air

   private static boolean red() {
      GateRoll.Roll roll = roll();
      return roll != null && roll.red();
   }

   /** How far the roses have opened, and how far it has become evening. */
   private static float bloom() {
      return mood() == GateB4.ROSES ? ramp(moodSince(), 0, 90) : mood() == GateB4.REST ? 1 : 0;
   }

   private static float rest() {
      return mood() == GateB4.REST ? ramp(moodSince(), 0, 110) : 0;
   }

   private static int blend(int a, int b, float k) {
      int out = 0;
      for (int s = 0; s <= 24; s += 8) {
         out |= Math.round((a >>> s & 255) + ((b >>> s & 255) - (a >>> s & 255)) * k) << s;
      }
      return out;
   }

   /** Three times: the long dusk, the hour of the roses, the first night. */
   private static int three(int dusk, int roses, int night) {
      return blend(blend(dusk, roses, bloom()), night, rest());
   }

   @Override
   void sky(GateSky sky) {
      boolean red = red();
      float late = mood() == GateB4.LATE ? ramp(moodSince(), 0, 400) : 0, night = rest();
      sky.dome(three(red ? 0x24101C : 0x1E2038, 0x5A4468, 0x0C1226), three(red ? 0x8A3034 : 0xC87C74, 0xFFB8A0, 0x2C3C68), three(red ? 0x7A2838 : 0x9A6484, 0xF0A0B4, 0x24345E), three(red ? 0x40183A : 0x4C447C, 0xA880B8, 0x141E44),
         three(red ? 0x180C24 : 0x1C2250, 0x504C98, 0x080E28));
      sky.stars(Math.round(160 + 340 * late + 800 * night), blend(0x70FFF0E0, 0xD0E8F0FF, night), 0.3);
      if (night < 1) {
         // the sun, which has been going down for a hundred years
         sky.disc(232, 3 - 5 * night, 5, blend(red ? 0xFFFF6A50 : 0xFFFFC890, 0x00FFC890, night), 22, blend(red ? 0x90C03030 : 0x90FF9070, 0x00FF9070, night));
      }
      if (night > 0.02F) {
         sky.disc(140, 14 + 8 * night, 4.5, blend(0x00F4F0E0, 0xFFF4F0E0, night), 14, blend(0x00A0B8E0, 0x70A0B8E0, night));
      }
      // hills of thorn all round, and long clouds
      sky.bank(-24, 5, 4.5, three(red ? 0xFF1C0C14 : 0xFF1E2430, 0xFF4A3C50, 0xFF0A1020), 0, 14);
      sky.bank(-24, 1.5, 3.5, three(red ? 0xFF14080E : 0xFF161C22, 0xFF383440, 0xFF070C18), 0, 5);
      sky.bank(17, 25, 3.5, three(red ? 0x50A03848 : 0x50D08C98, 0x70FFC8C8, 0x20405078), 0.12, 21);
   }

   @Override
   int fog() {
      return three(red() ? 0x482030 : 0x5A4A68, 0xD8A0A8, 0x1C2848) & 0xFFFFFF;
   }

   @Override
   float fogNear() {
      return 60;
   }

   @Override
   float fogFar() {
      return 230;
   }

   @Override
   void light(float lit, float sky, Vector3f colours) {
      GateRoll.Roll roll = roll();
      float dim = roll != null && roll.twist() == GateRoll.Twist.DARKNESS && mood() < GateB4.ROSES ? 0.68F : 1, b = bloom(), n = rest();
      float r = (red() ? 0.58F : 0.48F) + 0.72F * lit, g = 0.44F + 0.54F * lit, u = 0.58F + 0.26F * lit;
      r += (0.98F - r) * b * 0.8F;
      g += (0.82F - g) * b * 0.8F;
      u += (0.84F - u) * b * 0.8F;
      r += (0.46F + 0.4F * lit - r) * n;
      g += (0.52F + 0.36F * lit - g) * n;
      u += (0.74F + 0.2F * lit - u) * n;
      colours.set(r * dim, g * dim, u * dim);
   }
}
