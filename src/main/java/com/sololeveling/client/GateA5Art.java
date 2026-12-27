package com.sololeveling.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.sololeveling.FloorMob;
import com.sololeveling.FloorProp;
import com.sololeveling.GateA5;
import com.sololeveling.GateA5Keepers;
import com.sololeveling.GateA5Ormoro;
import com.sololeveling.GateA5Serpent;
import com.sololeveling.GateLord;
import com.sololeveling.GateRoll;
import org.joml.Vector3f;

/** How the Serpent Stair moves: everything on it breathes at the pace of the mountain. Its air is a storm that is only held breath. */
final class GateA5Art extends FloorArt {

   // ---------------------------------------------------------------- creatures

   @Override
   void pose(FloorMob mob, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int act, float t, float walk, float step, float dying) {
      switch (shape) {
         case "broom" -> broom(p, stack, age, act, t, walk, step, dying);
         case "toller" -> toller(p, stack, age, act, t, walk, step, dying);
         case "scaleling" -> scaleling(p, stack, age, act, t, walk, step, dying);
         case "porter" -> porter(p, stack, age, act, t, walk, step, dying);
         case "castskin" -> castskin(p, stack, age, act, t, walk, step, dying);
         case "ormoro" -> ormoro(mob, p, stack, age, act, t, walk, dying);
         default -> {
         }
      }
   }

   private static float asleep(int act, float t, float from, float to) {
      return act == FloorMob.SLEEP ? 1 : act == FloorMob.WAKE ? 1 - ramp(t, from, to) : 0;
   }

   /** Legs, body, head and arms of a keeper. {@code low} is how far it sinks, in blocks; {@code tall} its size. */
   private static void keeper(DeepArt.Pose p, PoseStack stack, float age, float walk, float step, float tall, float bow, float turn, float head, float look, float armL, float armR, float foreL, float foreR, float low, float stride, float dying) {
      float swing = sin(step * 6.2832F) * 28 * walk;
      if (dying > 0) {
         // it sits down as if to rest, and leans over
         float a = ramp(dying, 0, 0.4F), b = ramp(dying, 0.35F, 0.95F);
         low = 0.42F * a + 0.2F * b;
         bow = 22 * a + 52 * b;
         head = 30 * a;
         armL = armR = 16 * a;
         foreL = foreR = 20 * b;
         swing = 0;
         stride = 0;
         if (dying > 0.6F) {
            p.mode("eyes", 3);
         }
      }
      stack.translate(0, (0.04F * walk * Math.abs(sin(step * 6.2832F)) - low) * tall, 0);
      float knee = low * 105;
      p.turn("body", bow, turn, 0).turn("head", head - bow * 0.4F, look - turn * 0.5F, 0);
      p.turn("armL", armL - swing * 0.3F, 0, 0).turn("armR", armR + swing * 0.3F, 0, 0).turn("foreL", foreL, 0, 0).turn("foreR", foreR, 0, 0);
      p.turn("legL", swing - knee - stride, 0, 0).turn("legR", -swing - knee + stride * 0.7F, 0, 0).turn("shinL", Math.max(0, -swing) * 0.9F + knee * 1.95F + stride, 0, 0).turn("shinR", Math.max(0, swing) * 0.9F + knee * 1.95F, 0, 0);
      p.turn("skirt", -bow * 0.7F + 5 * walk + 1.5F * sin(age * 0.05F), 0, 0);
   }

   private static void broom(DeepArt.Pose p, PoseStack stack, float age, int act, float t, float walk, float step, float dying) {
      float s = asleep(act, t, 4, 18), bow = 3 + 1.5F * sin(age * 0.05F) + 14 * s, turn = 0, head = 20 * s, armL = 0, armR = 0, foreR = 0, pole = 0, side = 0, low = 0, stride = 0;
      if (act == FloorMob.REST && walk < 0.1F) {
         // it goes on sweeping: nobody has told it to stop
         float k = sin(age * 0.09F);
         pole = -16 - 6 * k;
         side = 10 * k;
         turn = 7 * k;
         head = 8;
      }
      switch (act) {
         case GateA5Keepers.Broom.SWEEP -> {
            float back = hold(t, 0, 10, 13, 16), on = hold(t, 13, 18, 22, 36);
            turn = -72 * back + 70 * on;
            pole = -66 * Math.max(back, on);
            bow = 16 * Math.max(back, on);
            low = 0.16F * Math.max(back, on);
            armR = -14 * back - 24 * on;
            armL = -24 * back - 10 * on;
            stride = 20 * on;
         }
         case GateA5Keepers.Broom.JAB -> {
            float back = hold(t, 0, 9, 12, 14), on = hold(t, 12, 15, 20, 32);
            pole = 96 * Math.max(back, on);
            armR = 34 * back - 58 * on;
            foreR = -14 * back + 10 * on;
            turn = -34 * back + 24 * on;
            bow = -4 * back + 22 * on;
            armL = -20 * on;
            low = 0.1F * on;
            stride = 26 * on;
         }
         case FloorMob.REEL, GateA5Keepers.Broom.OPEN -> {
            bow = -14 + 3 * sin(age * 0.4F);
            head = -10;
            armL = -44;
            armR = -30;
            pole = 30;
         }
         default -> {
         }
      }
      float still = dying > 0 ? 1 - dying : 1;
      p.turn("broom", pole * still - bow - armR - foreR + (dying > 0 ? 80 * ramp(dying, 0.2F, 0.8F) : 0), 0, side);
      for (int i = 0; i < 3; i++) {
         p.turn("cape" + i, 3 * walk + (1.4F + 0.5F * i) * sin(age * 0.06F + i) + bow * -0.25F, 0, 0);
      }
      if (dying > 0) {
         p.turn("hat", 24 * dying, 0, 20 * dying);
      }
      keeper(p, stack, age, walk, step, 1, bow, turn, head, 0, armL, armR, 0, foreR, low, stride, dying);
   }

   private static void toller(DeepArt.Pose p, PoseStack stack, float age, int act, float t, float walk, float step, float dying) {
      float s = asleep(act, t, 4, 20), bow = 8 + sin(age * 0.05F) + 10 * s, turn = 0, head = 16 * s, arms = -30, bell = 4 * sin(step * 6.2832F) * walk + 2 * sin(age * 0.05F), up = 0, low = 0, stride = 0, clap = 0;
      switch (act) {
         case GateA5Keepers.Toller.RAM -> {
            float back = hold(t, 0, 11, 14, 17), on = hold(t, 14, 18, 24, 42);
            bow = 8 - 22 * back + 26 * on;
            bell = 40 * back - 58 * on;
            low = 0.18F * back + 0.1F * on;
            arms = -30 - 22 * on;
            stride = 26 * on;
            clap = 24 * on;
         }
         case GateA5Keepers.Toller.TOLL -> {
            float lift = hold(t, 0, 14, 21, 24), down = hold(t, 21, 25, 32, 52);
            up = 0.75F * lift + 0.42F * down;
            bow = 8 - 18 * lift + 14 * down;
            arms = -30 - 70 * lift;
            low = 0.22F * down;
            bell = 7 * down * sin(t * 0.9F);
            clap = -26 * down * sin(t * 0.9F);
            head = 14 * down;
         }
         case FloorMob.REEL, GateA5Keepers.Toller.OPEN -> {
            bow = 24 + 3 * sin(age * 0.4F);
            bell = 22 * sin(age * 0.35F);
            clap = -2 * sin(age * 0.35F);
            head = 14;
            low = 0.2F;
            up = 0.42F;
            arms = 10;
         }
         default -> {
         }
      }
      if (dying > 0) {
         // the bell comes down first, and rings
         up = -0.15F * ramp(dying, 0, 0.2F);
         bell = 10 * sin(dying * 22) * (1 - dying);
      }
      p.turn("bell", bell - (dying > 0 ? 22 * ramp(dying, 0, 0.4F) + 52 * ramp(dying, 0.35F, 0.95F) : bow), 0, 0).move("bell", 0, up, 0).turn("clapper", clap - bell * 0.5F, 0, 0);
      keeper(p, stack, age, walk, step, 1, bow, turn, head, 0, arms, arms, 0, 0, low, stride, dying);
   }

   private static void scaleling(DeepArt.Pose p, PoseStack stack, float age, int act, float t, float walk, float step, float dying) {
      float s = asleep(act, t, 2, 14), swing = sin(step * 6.2832F) * 34 * walk, pitch = 0, head = 3 * sin(age * 0.06F), jaw = 4, up = 0, curl = 60 * s, tuck = 50 * s, bristle = 2 * sin(age * 0.07F), tail = 0, roll = 0;
      up -= 0.2F * s;
      switch (act) {
         case GateA5Keepers.Scaleling.SPRING -> {
            float crouch = hold(t, 0, 9, 12, 15), air = hold(t, 13, 16, 24, 30);
            up = -0.2F * crouch;
            pitch = 8 * crouch - 20 * air;
            head = -14 * crouch + 8 * air;
            jaw = 34 * air;
            bristle = 26 * crouch;
            tuck = 34 * crouch - 40 * air;
            tail = -20 * crouch + 24 * air;
         }
         case GateA5Keepers.Scaleling.NIP -> {
            float back = hold(t, 0, 7, 10, 12), on = hold(t, 10, 13, 16, 28);
            pitch = -8 * back + 8 * on;
            head = -24 * back + 14 * on;
            jaw = 38 * back - 4 * on;
            bristle = 16 * back;
         }
         case FloorMob.REEL, GateA5Keepers.Scaleling.OPEN -> {
            roll = 24 + 4 * sin(age * 0.4F);
            head = -18;
            jaw = 20;
            bristle = -8;
         }
         default -> {
         }
      }
      if (dying > 0) {
         // over on its back, and then it is a scale again
         float k = ramp(dying, 0, 0.5F);
         roll = 172 * k;
         up = 0.55F * sin(Math.min(1, k) * 3.1416F) + 0.5F * k;
         curl = 70 * ramp(dying, 0.4F, 1);
         tuck = 70 * ramp(dying, 0.4F, 1);
         swing = 0;
         p.mode("eyes", 3);
      }
      if (s > 0.7F) {
         p.mode("eyes", 3);
      }
      stack.translate(0, up + 0.03F * walk * Math.abs(sin(step * 12.566F)), 0);
      p.turn("root", pitch, 0, roll);
      p.turn("head", head + curl * 0.8F, 3 * sin(age * 0.04F), 0).turn("jaw", Math.max(0, jaw), 0, 0);
      p.turn("legFL", swing - tuck, 0, 0).turn("legBR", swing + tuck, 0, 0).turn("legFR", -swing - tuck, 0, 0).turn("legBL", -swing + tuck, 0, 0);
      for (int i = 0; i < 4; i++) {
         p.turn("plate" + i, bristle * (0.6F + 0.2F * i), 0, 0);
      }
      for (int i = 0; i < 3; i++) {
         p.turn("tail" + i, tail - curl * 0.4F, 9 * sin(age * 0.1F - i * 0.8F) + 10 * walk * sin(step * 6.2832F - i), 0);
      }
   }

   private static void porter(DeepArt.Pose p, PoseStack stack, float age, int act, float t, float walk, float step, float dying) {
      float s = asleep(act, t, 6, 26), bow = 18 + 1.2F * sin(age * 0.05F) + 10 * s, turn = 0, head = -8 + 26 * s, armL = 6, armR = 0, foreR = 0, staff = 0, low = 0.05F + 0.2F * s, stride = 0, sway = 3.5F * sin(step * 6.2832F) * walk + sin(age * 0.04F), hop = 0;
      switch (act) {
         case GateA5Keepers.Porter.STAFF -> {
            float up = hold(t, 0, 14, 19, 22), on = hold(t, 19, 23, 30, 50);
            armR = -130 * up - 42 * on;
            foreR = -20 * up;
            staff = -34 * up + 78 * on;
            bow = 18 - 24 * up + 18 * on;
            turn = -14 * up + 10 * on;
            armL = -30 * up;
            stride = 28 * on;
            low = 0.05F + 0.16F * on;
            sway += 6 * on * sin(t * 0.8F);
         }
         case GateA5Keepers.Porter.HEAP -> {
            // he shrugs, and somebody's gift comes over his shoulder: three times
            for (float at : new float[] {18, 23, 28}) {
               float k = hold(t, at - 6, at - 2, at, at + 4);
               hop = Math.max(hop, k);
            }
            bow = 30 + 16 * hop;
            armL = -40 - 100 * hop;
            low = 0.12F + 0.1F * hop;
            staff = 10;
            sway += 8 * sin(t * 0.7F) * hold(t, 6, 12, 28, 36);
         }
         case GateA5Keepers.Porter.DOWN -> {
            float set = hold(t, 0, 14, 40, 54);
            bow = 18 + 44 * set;
            head = -8 - 30 * set;
            low = 0.05F + 0.16F * set;
            armL = -30 * set;
            armR = -24 * set;
            staff = 66 * set;
            sway += 5 * sin(t * 0.9F) * set;
         }
         case FloorMob.REEL, GateA5Keepers.Porter.OPEN -> {
            bow = -10 + 4 * sin(age * 0.3F);
            head = -12;
            armL = -50;
            low = 0.24F;
            sway = 9 * sin(age * 0.3F);
         }
         default -> {
         }
      }
      p.turn("staff", staff - bow - armR - foreR + (dying > 0 ? bow + 76 * ramp(dying, 0.3F, 0.8F) : 0), 0, 0);
      float open = dying > 0 ? ramp(dying, 0.35F, 0.9F) : 0;
      p.turn("pack1", 0.5F * hop * 10 + 8 * open, 0, sway * 0.5F).turn("pack2", hop * 8 + 14 * open, 0, sway * 0.8F).turn("pack3", hop * 10 + 20 * open, 0, sway + 12 * open);
      for (String d : new String[] {"L", "R"}) {
         p.turn("light" + d, -bow * 0.8F + 5 * sin(age * 0.08F + (d.equals("L") ? 1 : 0)), 0, -sway * 1.6F);
         if (dying > 0.8F) {
            p.mode("light" + d, 3);
         }
      }
      keeper(p, stack, age, walk, step, 1.62F, bow, turn, head, 0, armL, armR, 0, foreR, low, stride, dying);
   }

   private static void castskin(DeepArt.Pose p, PoseStack stack, float age, int act, float t, float walk, float step, float dying) {
      float s = asleep(act, t, 6, 30), rear = 0, fold = 0, twist = 0, head = 4 * sin(age * 0.05F), jaw = 8 + 3 * sin(age * 0.07F), shake = 0, sink = 0, wide = 1;
      fold = 26 * s;
      head += 30 * s;
      switch (act) {
         case GateA5Keepers.CastSkin.LASH -> {
            float back = hold(t, 0, 12, 15, 18), on = hold(t, 15, 19, 25, 44);
            rear = -9 * back + 14 * on;
            twist = -16 * back + 17 * on;
            head -= 14 * back;
            jaw += 26 * on;
         }
         case GateA5Keepers.CastSkin.WRAP -> {
            float back = hold(t, 0, 14, 19, 22), on = hold(t, 19, 23, 58, 70);
            rear = -8 * back + 19 * on;
            twist = 14 * back + 5 * on * sin(t * 0.3F);
            head += 30 * on - 20 * back;
            jaw += 30 * back;
            wide = 1 + 0.16F * back - 0.1F * on;
         }
         case GateA5Keepers.CastSkin.RATTLE -> {
            float up = hold(t, 0, 14, 34, 48);
            rear = -7 * up;
            head -= 16 * up;
            jaw += 30 * up;
            shake = up * 7;
            wide = 1 + 0.08F * up;
         }
         case FloorMob.REEL, GateA5Keepers.CastSkin.OPEN -> {
            rear = 10 + 2 * sin(age * 0.3F);
            head = 26;
            jaw = 30;
            wide = 0.88F;
         }
         default -> {
         }
      }
      if (dying > 0) {
         // there was nobody in it; it folds up like washing
         float k = ramp(dying, 0, 0.8F);
         fold = 40 * k;
         sink = 0.2F * k;
         wide = 1 - 0.35F * k;
         head = 40 * k;
         if (dying > 0.4F) {
            p.mode("eyes", 3);
         }
      }
      stack.translate(0, -sink, 0);
      for (int i = 0; i < 6; i++) {
         float w = sin(age * 0.06F - i * 0.7F), g = walk * sin(step * 6.2832F - i * 0.8F);
         p.turn("c" + i, rear + (i % 2 == 0 ? fold * 1.5F : -fold * 1.1F) + 1.6F * w, twist + 2 * w + 3 * g, 5 * g + shake * sin(age * 2.1F + i * 1.7F));
         p.size("c" + i, i == 0 ? wide : 1, 1, i == 0 ? wide : 1);
      }
      p.turn("head", head - rear * 2, -twist * 1.5F + shake * sin(age * 1.7F), 0).turn("jaw", Math.max(0, jaw), 0, 0);
      for (int i = 0; i < 10; i++) {
         p.turn("strip" + i, -rear * 1.5F + 6 * sin(age * 0.09F + i) + 8 * walk, 0, 7 * sin(age * 0.08F + i * 1.3F) + shake * 2 * sin(age * 1.9F + i));
      }
      for (int i = 0; i < 4; i++) {
         p.turn("t" + i, 0, 10 * sin(age * 0.05F - i * 0.9F) + 16 * walk * sin(step * 6.2832F - i * 0.9F), 0);
      }
   }

   private static void ormoro(FloorMob mob, DeepArt.Pose p, PoseStack stack, float age, int act, float t, float walk, float dying) {
      // {@code lean} is shared by the five parts of its neck; low ones first
      float s = asleep(act, t, 14, 46), low = 0, high = 0, twist = 0, head = 3 * sin(age * 0.04F), jaw = 5 + 2 * sin(age * 0.05F), coil = 0, mane = 4 * sin(age * 0.05F), look = 0, sink = 0, spin = 0;
      low = 24 * s;
      high = 14 * s;
      head += 20 * s;
      mane -= 30 * s;
      switch (act) {
         case GateA5Ormoro.BITE -> {
            float back = hold(t, 0, 12, 15, 18), on = hold(t, 15, 18, 24, 42);
            low = -9 * back + 24 * on;
            high = -12 * back + 18 * on;
            head = -12 * back - 34 * on;
            jaw = 40 * back + 30 * on * (1 - ramp(t, 18, 20));
            mane = 20 * back;
         }
         case GateA5Ormoro.SWEEP -> {
            // its tail goes round; the neck leans against it
            float back = hold(t, 0, 16, 21, 25), on = hold(t, 20, 32, 34, 50);
            spin = -60 * back + 300 * ramp(t, 21, 33) + 60 * ramp(t, 33, 52);
            low = 5 * Math.max(back, on);
            twist = 14 * back - 16 * on;
            head = 10 * back;
            jaw = 14;
         }
         case GateA5Ormoro.SLAM -> {
            float back = hold(t, 0, 16, 21, 24), on = hold(t, 21, 25, 68, 84);
            low = -10 * back + 31 * on;
            high = -14 * back + 17 * on;
            head = -10 * back - 48 * on;
            jaw = 24 * back + 4 * on;
            mane = 24 * back - 14 * on;
         }
         case GateA5Ormoro.COIL -> {
            float set = hold(t, 0, 16, 26, 30), on = hold(t, 27, 32, 40, 58);
            sink = 0.7F * set;
            low = 10 * set - 5 * on;
            spin = -360 * ramp(t, 24, 44);
            coil = -0.16F * set + 0.3F * on;
            head = 14 * set;
            mane = -16 * set + 26 * on;
         }
         case GateA5Ormoro.SHED -> {
            float up = hold(t, 0, 10, 26, 40);
            low = -5 * up;
            high = -5 * up;
            mane = 34 * up + 10 * up * sin(t * 2.2F);
            twist = 5 * up * sin(t * 1.5F);
            head = -14 * up;
            jaw = 20 * up;
         }
         case GateA5Ormoro.ROAR -> {
            float draw = hold(t, 0, 16, 26, 30), on = hold(t, 27, 31, 48, 62);
            low = -8 * draw + 4 * on;
            high = -9 * draw + 6 * on;
            head = 16 * draw - 30 * on;
            jaw = 6 * draw + 48 * on;
            mane = -12 * draw + 36 * on;
            look = 3 * on * sin(t * 1.4F);
         }
         case GateA5Ormoro.RUSH -> {
            float set = hold(t, 0, 18, 24, 27), on = hold(t, 24, 28, 42, 56);
            low = -8 * set + 26 * on;
            high = -6 * set + 9 * on;
            head = -30 * on;
            jaw = 12 * set + 26 * on;
            twist = 4 * on * sin(t * 0.8F);
            coil = -0.12F * on;
            mane = 10 * set - 22 * on;
         }
         case GateA5Ormoro.SEIZE -> {
            float back = hold(t, 0, 15, 20, 23), on = hold(t, 20, 24, 28, 34), lift = hold(t, 27, 36, 54, 62);
            low = -7 * back + 25 * on - 6 * lift;
            high = -9 * back + 18 * on - 5 * lift;
            head = -10 * back - 34 * on + 8 * lift;
            jaw = 42 * back + 10 * on + 10 * lift;
            twist = 9 * lift * sin(t * 0.5F);
         }
         case FloorMob.REEL, GateA5Ormoro.OPEN -> {
            float k = act == FloorMob.REEL ? 1 : ramp(t, 0, 6);
            low = 14 * k;
            high = 14 * k + 2 * sin(age * 0.2F);
            twist = 5 * sin(age * 0.13F);
            head = 4 * k;
            jaw = 22 * k;
            mane = -26 * k;
         }
         case GateLord.TURN -> {
            float down = hold(t, 0, 12, 18, 24), up = hold(t, 20, 30, 46, 58);
            low = 16 * down - 8 * up;
            high = 14 * down - 9 * up;
            head = 10 * down - 18 * up;
            jaw = 44 * up;
            mane = 40 * up;
            coil = 0.12F * up;
            look = 4 * up * sin(t * 1.3F);
         }
         default -> {
         }
      }
      if (dying > 0) {
         // it lies down along its own coil and is stone
         float a = ramp(dying, 0, 0.3F), b = ramp(dying, 0.25F, 0.8F);
         low = -5 * a * (1 - b) + 23 * b;
         high = 15 * b;
         twist = 7 * b;
         head = -14 * a * (1 - b) - 36 * b;
         jaw = 26 * a * (1 - b);
         mane = -34 * b;
         sink = 0.1F * b;
         p.size("eyes", 1, 1 - 0.95F * ramp(dying, 0.55F, 0.85F), 1);
         if (dying > 0.85F) {
            p.mode("eyes", 3);
         }
      }
      stack.translate(0, -sink * 0.4F, 0);
      for (int i = 0; i < 5; i++) {
         float w = sin(age * 0.045F - i * 0.6F);
         p.turn("b" + i, (i < 2 ? low : high) + 0.9F * w, twist + 1.1F * w + 2.5F * walk * sin(age * 0.2F - i * 0.7F), 0);
      }
      p.turn("head", head, look, 0).turn("jaw", Math.max(0, jaw), 0, 0);
      p.turn("coil", 0, spin + 3 * sin(age * 0.03F) + 9 * walk * sin(age * 0.12F), 0).size("coil", 1 + coil, 1, 1 + coil);
      for (int i = 0; i < 3; i++) {
         p.turn("end" + i, 0, 9 * sin(age * 0.06F - i) + (spin == 0 ? 0 : -14), 0);
      }
      for (int i = 0; i < 9; i++) {
         float a = 3.1416F * i / 8;
         p.turn("mane" + i, -mane * (float)Math.sin(a) + 2 * sin(age * 0.07F + i), 0, 0).size("mane" + i, 1 + mane * 0.004F, 1 + mane * 0.004F, 1);
      }
      for (String d : new String[] {"L", "R"}) {
         p.turn("beard" + d, -(low * 2 + high * 3 + head) * 0.8F + 5 * sin(age * 0.06F), 0, 5 * sin(age * 0.05F + (d.equals("L") ? 0 : 2)));
      }
      if (dying <= 0 && mob.form() > 1) {
         p.mode("eyes", (int)(age / 2) % 9 == 0 ? 1 : 0);
      }
   }

   // ---------------------------------------------------------------- things

   @Override
   void pose(FloorProp prop, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int state, float since) {
      switch (shape) {
         case "head0" -> head(p, 1, age, state, since);
         case "head1" -> head(p, -1, age, state, since);
         case "tail" -> {
            // up from behind the rim, down along the lane, and away over the side
            float up = ramp(since, 2, 26), down = ramp(since, GateA5Serpent.FALLS - 6, GateA5Serpent.FALLS), off = ramp(since, GateA5Serpent.LIES, GateA5Serpent.GONE);
            float high = -(1 - down) * (62 * up) + 16 * (1 - up);
            p.turn("t0", high - 10 * hold(since, 44, 46, 47, 52) * 0.3F, 0, 0).move("t0", 0, -14 * (1 - up) - 10 * off, -24 * (1 - up) - 40 * off);
            for (int i = 1; i < 4; i++) {
               p.turn("t" + i, (1 - down) * (-14 * up + 6 * sin(since * 0.12F - i)) + 5 * off, 5 * sin(since * 0.1F - i) * (1 - down) + 7 * off * sin(since * 0.16F - i), 0);
            }
         }
         case "ribs" -> {
            float open = state == 0 ? 0 : ramp(since, 0, 30);
            for (int i = 0; i < 4; i++) {
               float k = Math.clamp(open * 1.6F - i * 0.2F, 0.0F, 1.0F);
               p.turn("ribL" + i, 0, 0, -112 * k + sin(age * 0.05F + i)).turn("ribR" + i, 0, 0, 112 * k - sin(age * 0.05F + i));
            }
         }
         case "fin" -> {
            float ring = state == 1 ? Math.max(0, 1 - since / 60) : 0;
            p.turn("plate", 5 * ring * sin(since * 1.3F), 0, 2 * ring * sin(since * 1.9F));
            // spent while its light is out: it cannot be struck again so soon
            p.mode("glow", state == 1 ? since < 40 ? 0 : 3 : (int)(age / 24) % 3 == 0 ? 1 : 0);
         }
         case "post" -> p.turn("lantern", 4 * sin(age * 0.05F), 0, 3 * sin(age * 0.037F));
         case "cords" -> {
            for (int n = 0; n < 4; n++) {
               for (int i = 1; i < 11; i++) {
                  float w = sin(age * 0.11F + i * 0.7F + n);
                  p.turn("rag" + n + "_" + i, n < 2 ? 14 + 16 * w : 5 * w, 0, n < 2 ? 4 * w : 14 + 16 * w);
               }
            }
         }
         case "bell" -> {
            float ring = state == 1 ? Math.max(0, 1 - since / 110) : 0;
            p.turn("bell", 15 * ring * sin(since * 0.21F) + 0.7F * sin(age * 0.03F), 0, 5 * ring * sin(since * 0.17F));
            p.turn("beam", 0, 0, state == 1 ? 26 * hold(since, 0, 1, 2, 14) - 7 * ring * sin(since * 0.18F) : 0);
         }
         case "sleeper" -> {
            float in = 0.5F + 0.5F * sin(age * 0.05F), peek = state == 1 ? hold(since, 3, 10, 70, 90) : 0;
            p.size("breath", 1, 1 + 0.12F * in, 1).move("breath", 0, -0.04F * in, 0);
            p.turn("nose", -9 * peek, 0, 0).size("eye", 1, 0.08F + 0.92F * peek, 1);
            if (peek < 0.05F) {
               p.mode("eye", 3);
            }
         }
         case "lamp" -> {
            for (int i = 0; i < 20; i++) {
               if (i < state) {
                  p.size("f" + i, 1, 1 + 0.12F * sin(age * 0.5F + i * 1.7F), 1).turn("f" + i, 4 * sin(age * 0.2F + i), 0, 4 * sin(age * 0.23F + i * 2));
               } else {
                  p.size("f" + i, 1, 0.45F, 1).mode("f" + i, 3);
               }
            }
         }
         case "scale" -> {
            float k = Math.min(1, since / 30.0F);
            if (k < 1) {
               p.move("scale", 0, 32 * (1 - k * k), 0).turn("scale", since * 6 - 180, since * 17, 14 * sin(since * 0.4F)).hide("dust");
            } else {
               float gone = ramp(since, 56, 78);
               p.turn("scale", 13 * hold(since, 30, 31, 32, 44) * sin(since * 1.4F) + 8, 0, 6).move("scale", 0, -3.2F * gone, 0).size("dust", 1, 1 - 0.95F * gone, 1);
            }
         }
         default -> {
         }
      }
   }

   /** The great head: over the south side at first; at the summit when it breathes; at last away, and shut. */
   private static void head(DeepArt.Pose p, int m, float age, int state, float since) {
      float wide = 0, yaw = -30, pitch = 14, neck = 0, lift = 0, jaw = 9, roll = 0, breath = sin(age * 0.0393F);
      switch (state) {
         case GateA5Serpent.WAKES -> {
            wide = ramp(since, 0, 30) * (since > 34 && since < 40 ? 0.1F : 1);
            float up = ramp(since, 10, 60);
            pitch = 14 - 4 * up;
            yaw = -30 + 8 * sin(since * 0.02F) * up;
            jaw = 9 + 14 * hold(since, 20, 40, 60, 90);
            lift = 0.4F * up;
         }
         case GateA5Serpent.BREATH -> {
            float on = hold(since, 0, 30, 104, 140), draw = hold(since, 14, 40, 46, 50), blow = hold(since, GateA5Serpent.DRAWS - 1, GateA5Serpent.DRAWS + 3, 84, 94);
            wide = 1;
            yaw = -30 - 128 * on;
            neck = 34 * on;
            pitch = 10 + 10 * on - 10 * draw + 8 * blow;
            jaw = 9 + 12 * draw + 20 * blow;
            roll = blow * 1.2F * sin(since * 1.9F);
            lift = on;
         }
         case GateA5Serpent.WATCHES -> {
            wide = (int)(age / 5) % 23 == 0 ? 0.15F : 1;
            pitch = 10;
            yaw = -30 + 16 * sin(since * 0.012F);
            lift = 0.4F;
         }
         case GateA5Serpent.AWAY -> {
            // it turns from the mountain, lets go of it, and its eyes shut
            float on = ramp(since, 0, 110), shut = ramp(since, 120, GateA5.CLOSED);
            wide = 1 - shut;
            yaw = -30 + 88 * on;
            neck = 14 * on;
            pitch = 10 - 6 * hold(since, 20, 60, 90, 130) + 14 * shut;
            jaw = 9 - 5 * on;
            lift = 0.4F * (1 - on);
         }
         default -> {
         }
      }
      p.turn("neck0", 0, m * neck, 0).turn("neck1", 0, 0, m * (0.5F * breath - 4 * lift)).turn("neck2", 0, 0, 0).turn("neck3", -3 * lift, 0, 0);
      p.turn("skull", pitch + 0.8F * breath, m * yaw, roll).turn("jaw", Math.max(0, jaw + 1.5F * breath), 0, 0);
      for (int k = -1; k <= 1; k += 2) {
         String d = k < 0 ? "R" : "L";
         p.size("lid" + d, 1, 1 - 0.8F * wide, 1);
         if (wide < 0.05F) {
            p.mode("eye" + d, 3);
         }
         for (int i = 0; i < 5; i++) {
            p.turn("mane" + d + i, (state == GateA5Serpent.BREATH ? -14 * hold(since, 40, 52, 86, 110) : 0) + 1.6F * sin(age * 0.04F + i), 0, 0);
         }
         p.turn("beard" + d, -pitch + 4 * sin(age * 0.035F + k), 0, 4 * sin(age * 0.031F + k));
      }
   }

   // ---------------------------------------------------------------- its air

   private static boolean red() {
      GateRoll.Roll roll = roll();
      return roll != null && roll.red();
   }

   private static float calm() {
      return mood() == GateA5.CALM ? ramp(moodSince(), 0, 150) : 0;
   }

   private static float wrath() {
      return mood() == GateA5.MOVES ? ramp(moodSince(), 0, 80) : mood() == GateA5.OPEN ? 0.5F * ramp(moodSince(), 0, 80) : mood() == GateA5.CALM ? 1 - calm() : 0;
   }

   private static int blend(int a, int b, float k) {
      int out = 0;
      for (int s = 0; s <= 24; s += 8) {
         out |= Math.round((a >>> s & 255) + ((b >>> s & 255) - (a >>> s & 255)) * k) << s;
      }
      return out;
   }

   @Override
   void sky(GateSky sky) {
      boolean red = red();
      float calm = calm(), w = wrath();
      int low = blend(red ? 0x6A2018 : 0x8A5526, 0x4E7A68, 0.55F * w), edge = blend(red ? 0xB03A1E : 0xC67A2E, 0x7FA890, 0.5F * w);
      sky.dome(blend(red ? 0x241014 : 0x2A2A30, 0xC8B090, calm), blend(low, 0xF2C898, calm), blend(edge, 0xFFD9A2, calm), blend(red ? 0x3A2430 : 0x3A4658, 0x9CC0D4, calm), blend(red ? 0x160E16 : 0x1A2230, 0x4F86B8, calm));
      if (calm > 0.3F) {
         sky.stars(Math.round(260 * calm), blend(0x00FFFFFF, 0x90FFF4DC, calm), 0.3);
         sky.disc(250, 5, 6, 0xFFFFF0CC, 22, blend(0x00FFC070, 0xA8FFC880, calm));
      } else {
         // where the storm is thin a paler light comes through, over the head
         sky.disc(196, 34, 0.5, 0x00FFFFFF, 60, blend(0x70A8CCC8, 0x9078E8C4, w));
      }
      float thin = 1 - calm;
      sky.bank(16, 74, 2.2, blend(red ? 0xD0301820 : 0xD0283240, 0x10FFE8CC, calm), 0.9 * thin + 0.05, 4);
      sky.bank(8, 48, 2.8, blend(red ? 0xB0482430 : 0xB03E4A5A, 0x28FFE0C0, calm), 1.6 * thin + 0.08, 8);
      sky.bank(-50, -9, 3, blend(red ? 0xF0401C18 : 0xF0584A44, 0xF0F0D4B0, calm), 0.2, 12);
   }

   @Override
   int fog() {
      return blend(red() ? 0x4A2420 : blend(0x6E6458, 0x5C7468, 0.6F * wrath()), 0xE8C8A0, calm()) & 0xFFFFFF;
   }

   @Override
   float fogNear() {
      return 60 + 50 * calm();
   }

   @Override
   float fogFar() {
      return 250 + 90 * calm();
   }

   @Override
   void light(float lit, float sky, Vector3f colours) {
      GateRoll.Roll roll = roll();
      float dim = roll != null && roll.twist() == GateRoll.Twist.DARKNESS && mood() != GateA5.CALM ? 0.66F : 1, calm = calm(), w = wrath();
      float r = (red() ? 0.62F : 0.52F - 0.06F * w) + 0.66F * lit, g = 0.53F + 0.05F * w + 0.48F * lit, b = (red() ? 0.46F : 0.56F) + 0.22F * lit;
      colours.set((r + (1.06F - r) * calm) * dim, (g + (0.96F - g) * calm) * dim, (b + (0.84F - b) * calm) * dim);
   }
}
