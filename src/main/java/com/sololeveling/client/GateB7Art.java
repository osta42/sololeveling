package com.sololeveling.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.sololeveling.FloorMob;
import com.sololeveling.FloorProp;
import com.sololeveling.GateB7;
import com.sololeveling.GateB7Boss;
import com.sololeveling.GateB7Croupier;
import com.sololeveling.GateB7Folk;
import com.sololeveling.GateLord;
import com.sololeveling.GateRoll;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/** How the Long Odds is seen: a night river with banks that go by, a boat full of lamps, and those who play on it (docs/gates/b7-long-odds.md). */
final class GateB7Art extends FloorArt {
   /** The moods, as {@code GateB7} counts them: the house open, the lamps going out, the morning. */
   private static final int OPEN = 0, CLOSING = 1;

   // ---------------------------------------------------------------- its air

   private static boolean red() {
      GateRoll.Roll roll = roll();
      return roll != null && roll.red();
   }

   private static boolean dark() {
      GateRoll.Roll roll = roll();
      return roll != null && roll.twist() == GateRoll.Twist.DARKNESS;
   }

   /** How far the ending has come between two of its ticks, 0 while the house is open. */
   private static float closing(float from, float to) {
      return mood() == CLOSING ? ramp(moodSince(), from, to) : 0.0F;
   }

   private static final int[] NIGHT = {0x04070E, 0x081020, 0x26344F, 0x101B36, 0x070C1C}, BLOOD = {0x0E0406, 0x1C080C, 0x5A2424, 0x2A1020, 0x100814}, DAWN = {0x2A3446, 0x56607A, 0xE8B49C, 0x9AA6C4, 0x5C749E};

   @Override
   void sky(GateSky sky) {
      float day = closing(150, 260);
      int[] now = new int[5];
      for (int i = 0; i < 5; i++) {
         now[i] = GateSky.mix(red() ? BLOOD[i] : NIGHT[i], DAWN[i], day);
      }
      sky.dome(now);
      sky.stars(520, GateSky.mix(0xD0E4ECFF, 0x00E4ECFF, ramp(day, 0, 0.7F)), 0.34);
      int moon = red() ? 0xFFE86A50 : 0xFFF2F0E2;
      sky.disc(206, 34, 3.4, GateSky.mix(moon, 0x40F2F0E2, day), 17, GateSky.mix(red() ? 0x60E05A40 : 0x60A8C0F0, 0x00A8C0F0, day));
      sky.bank(18, 27, 6, GateSky.mix(red() ? 0x50401820 : 0x50303C58, 0x60F0C8B8, day), 0.35, 5);
      sky.bank(-10, 4.2, 5, GateSky.mix(red() ? 0xFF1C0C12 : 0xFF111A2C, 0xFF6C7690, day), 0, 8);
   }

   @Override
   int fog() {
      return GateSky.mix(red() ? 0x2E1418 : 0x18233A, 0xA79CA4, closing(150, 260)) & 0xFFFFFF;
   }

   @Override
   float fogNear() {
      return 44.0F;
   }

   @Override
   float fogFar() {
      return 150.0F + 40.0F * closing(150, 260);
   }

   @Override
   void light(float lit, float sky, Vector3f colours) {
      float out = closing(0, 100), day = closing(150, 260), lamp = lit * (dark() ? 0.62F : 1.0F) * (1.0F - 0.94F * out);
      float r = 0.27F + 0.88F * lamp, g = 0.33F + 0.62F * lamp, b = 0.50F + 0.24F * lamp;
      if (red()) {
         r += 0.10F;
         g -= 0.10F + 0.12F * lamp;
         b -= 0.14F;
      }
      colours.set(r + (0.86F - r) * day, g + (0.80F - g) * day, b + (0.82F - b) * day);
   }

   // ---------------------------------------------------------------- who plays

   @Override
   void pose(FloorMob mob, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int act, float t, float walk, float step, float dying) {
      switch (shape) {
         case "punter", "lady" -> punter(p, mob.getId(), mob.form(), age, act, t, walk, step, dying);
         case "stake" -> stake(p, mob.getHealth() / Math.max(1, mob.getMaxHealth()), age, act, t, walk, step, dying);
         case "sleight" -> sleight(p, mob.getId(), age, act, t, dying);
         case "pitboss" -> pitboss(p, mob.form(), age, act, t, walk, step, dying);
         case "croupier" -> croupier((GateB7Croupier)mob, p, partial, age, act, t, walk, dying);
         default -> {
         }
      }
   }

   private static float swing(float step, float shift) {
      return sin(step * Mth.TWO_PI + shift);
   }

   /** Two legs that walk: hip, then knee. */
   private static void legs(DeepArt.Pose p, float walk, float step, float wide) {
      for (int k = 0; k < 2; k++) {
         String s = k == 0 ? "L" : "R";
         float a = swing(step, k * Mth.PI) * walk;
         p.turn("leg" + s, a * wide, 0, 0).turn("shin" + s, walk * wide * 0.9F * Math.max(0, swing(step, k * Mth.PI + 1.9F)), 0, 0);
      }
      p.move("root", 0, 0.05F * walk * Math.abs(swing(step, 0.4F)), 0);
   }

   /** How a die is turned so that this number looks at you. */
   private static final float[][] FACES = {{0, 0}, {90, 0}, {0, -90}, {0, 90}, {-90, 0}, {0, 180}};

   private static void punter(DeepArt.Pose p, int id, int form, float age, int act, float t, float walk, float step, float dying) {
      float[] face = FACES[Math.clamp(form, 1, 6) - 1];
      float roll = act == GateB7Folk.Punter.ROLL ? 1 - ramp(t, 0, 13) : 0, idle = age * 0.05F + id;
      p.turn("head", face[0] + 900 * roll * roll, face[1] + 720 * roll * roll, 6 * sin(idle)).turn("hat", 0, 0, 4 * sin(idle));
      p.move("head", 0, 0.35F * hold(roll, 0.01F, 0.3F, 0.8F, 1), 0).move("hat", 0, 0.6F * hold(roll, 0.01F, 0.3F, 0.8F, 1), 0);
      legs(p, walk, step, 34);
      p.turn("tailL", 8 + 14 * walk + 3 * sin(idle * 2), 0, 0).turn("tailR", 8 + 14 * walk + 3 * sin(idle * 2 + 1), 0, 0);
      float bend = 4 + 9 * walk, turn = 0, armL = -8 - 24 * walk * swing(step, 0), elbowL = -22, outL = -8, armR = -22, elbowR = -46, outR = 9, cane = 66;
      switch (act) {
         case FloorMob.SLEEP -> {
            // bent over the table where they lost
            bend = 34;
            armL = -62;
            elbowL = -40;
            armR = -40;
            elbowR = -34;
            cane = 40;
            p.turn("head", 24, 0, 12).turn("hat", 24, 0, 12);
         }
         case FloorMob.WAKE -> {
            float k = 1 - ramp(t, 4, 18);
            bend += 32 * k;
            armL -= 50 * k;
            float shake = 12 * k + 30 * hold(t, 6, 9, 14, 20) * sin(t * 1.6F);
            p.turn("head", 24 * k, 0, shake).turn("hat", 24 * k, 0, shake);
         }
         case FloorMob.REEL -> {
            float k = hold(t, 0, 3, 9, 15);
            bend -= 26 * k;
            armL -= 60 * k;
            armR -= 40 * k;
            outL -= 40 * k;
         }
         case GateB7Folk.Punter.ROLL -> {
            float k = hold(t, 0, 4, 12, 17);
            armL -= 40 * k;
            outL -= 26 * k;
            bend -= 8 * k;
         }
         case GateB7Folk.Punter.CANE, GateB7Folk.Punter.DOUBLE -> {
            float last = act == GateB7Folk.Punter.DOUBLE && t > GateB7Folk.Punter.CANES + 2 ? GateB7Folk.Punter.SECOND : GateB7Folk.Punter.CANES;
            boolean other = last == GateB7Folk.Punter.SECOND;
            float up = ramp(t, last - 11, last - 4), down = ramp(t, last - 2, last + 1);
            armR = -22 - 120 * up + 96 * down;
            elbowR = -46 + 20 * down;
            outR = 9 + (other ? -30 : 34) * up * (1 - down);
            turn = (other ? 28 : -28) * up - (other ? 52 : -52) * down;
            bend += -10 * up + 32 * down;
            cane = 66 + 40 * up - 20 * down;
         }
         case GateB7Folk.Punter.LUNGE -> {
            float back = ramp(t, 1, 11), out = ramp(t, 14, 17);
            armR = -22 + 50 * back - 116 * out;
            elbowR = -46 - 44 * back + 88 * out;
            turn = -34 * back + 54 * out;
            bend += 8 * back + 22 * out;
            cane = 66 + 30 * back - 18 * out;
            p.turn("legL", -34 * out + 14 * back, 0, 0).turn("legR", 40 * out - 10 * back, 0, 0).turn("shinR", 22 * back, 0, 0);
         }
         case GateB7Folk.Punter.TRIP -> {
            float k = ramp(t, 0, 6) * (1 - ramp(t, 25, 34)), kick = k * sin(t * 0.5F);
            p.turn("root", 84 * k, 0, 0).move("root", 0, 0.16F * k, -0.7F * k);
            armL = -8 - 150 * k;
            armR = -22 - 120 * k;
            outL -= 20 * k;
            bend = 4 - 12 * k;
            p.turn("head", -40 * k, 0, 0).turn("shinL", 26 * k + 22 * kick, 0, 0).turn("shinR", 26 * k - 22 * kick, 0, 0);
         }
         case GateB7Folk.Punter.SPENT -> {
            float k = 1 - ramp(t, 8, 18);
            bend += 24 * k;
            armR = -22 - 12 * k;
            cane = 66 + 10 * k;
         }
         default -> bend += 1.4F * sin(idle);
      }
      if (dying > 0) {
         // the clothes fall in; the die drops, and rolls a little
         float k = ramp(dying, 0, 0.7F);
         p.size("legL", 1.2F, 1 - 0.9F * k, 1.2F).size("legR", 1.2F, 1 - 0.9F * k, 1.2F).move("legL", 0, -0.86F * k, 0).move("legR", 0, -0.86F * k, 0).move("body", 0, -0.84F * k, 0);
         bend += 82 * k;
         armL -= 50 * k;
         armR -= 40 * k;
         // it rolls on along the floor (the body lies on its front: ahead is now up along it)
         float on = ramp(dying, 0.35F, 1);
         p.move("head", 0, 0.8F * on, 0.02F).turn("head", 270 * on, 0, 0);
         p.move("hat", 0.5F * k, 0.3F * k, 0).turn("hat", -80 * k, 60 * k, 0);
      }
      p.turn("body", bend, turn, 0).turn("armL", armL, 0, outL).turn("foreL", elbowL, 0, 0).turn("armR", armR, 0, outR).turn("foreR", elbowR, 0, 0).turn("cane", cane, 0, 0);
   }

   private static void stake(DeepArt.Pose p, float left, float age, int act, float t, float walk, float step, float dying) {
      int chips = dying > 0 ? 1 : Math.clamp((int)Math.ceil(left * GateB7.CHIPS), 1, GateB7.CHIPS);
      for (int i = 0; i < GateB7.CHIPS; i++) {
         if (i >= chips) {
            p.hide("c" + i);
         } else {
            // they never lie quite still on one another
            p.turn("c" + i, 0, 9 * sin(age * 0.06F + i * 1.7F), 0).move("c" + i, 0.02F * sin(age * 0.11F + i * 0.8F) + 0.05F * walk * sin(age * 0.5F - i * 0.5F), 0, 0);
         }
      }
      float low = -Math.max(0, 6 - chips) * 0.1375F;
      p.move("eyes", 0, low, 0).move("armL", 0, low, 0).move("armR", 0, low, 0);
      legs(p, walk, step, 40);
      float lean = 5 * walk + 2 * sin(age * 0.07F), arm = -14 + 12 * sin(age * 0.09F);
      if (age % 90 < 4) {
         p.size("eyes", 1, 0.2F, 1);
      }
      switch (act) {
         case FloorMob.SLEEP -> {
            // only a pile of chips somebody left
            p.hide("eyes").move("root", 0, -0.29F, 0).size("legL", 1, 0.05F, 1).size("legR", 1, 0.05F, 1);
            arm = 30;
            p.size("armL", 0.1F, 0.1F, 0.1F).size("armR", 0.1F, 0.1F, 0.1F);
            lean = 0;
         }
         case FloorMob.WAKE -> {
            float k = 1 - ramp(t, 2, 12);
            p.move("root", 0, -0.29F * k + 0.2F * hold(t, 6, 10, 11, 16), 0).size("legL", 1, 1.01F - k, 1).size("legR", 1, 1.01F - k, 1).size("armL", 1.01F - k, 1.01F - k, 1.01F - k).size("armR", 1.01F - k, 1.01F - k, 1.01F - k);
         }
         case FloorMob.REEL -> lean -= 22 * hold(t, 0, 3, 9, 15);
         case GateB7Folk.Stake.ROLL -> {
            float down = ramp(t, 2, 12), run = Math.max(0, t - GateB7Folk.Stake.ROLLS);
            lean = 0;
            p.turn("root", 0, 0, 90 * down).move("root", 0.55F * down, 0.44F * down, 0).turn("pile", 0, 6 * hold(t, 11, 13, 17, 18) * sin(t * 1.8F) - run * 62, 0);
            p.size("legL", 1 - 0.95F * down, 1 - 0.95F * down, 1 - 0.95F * down).size("legR", 1 - 0.95F * down, 1 - 0.95F * down, 1 - 0.95F * down);
            arm = -14 + 60 * down;
         }
         case GateB7Folk.Stake.SPILL -> {
            float up = ramp(t, 1, 14), down = ramp(t, 15, 17), back = ramp(t, 24, 38);
            for (int i = 1; i < chips; i++) {
               float a = i * 2.4F, out = down * (1 - back);
               p.move("c" + i, Mth.cos(a) * 1.7F * out, 0.03F * i * up * (1 - down) - i * 0.1375F * out, Mth.sin(a) * 1.7F * out).turn("c" + i, 0, 160 * up, 0);
            }
            arm -= 130 * up * (1 - down);
         }
         case GateB7Folk.Stake.DOWN -> {
            float k = 1 - ramp(t, 30, 39);
            p.turn("root", 82 * k, 0, 0).move("root", 0, 0.42F * k, -0.7F * k);
            p.turn("legL", 26 * k * sin(t * 0.7F), 0, 0).turn("legR", -26 * k * sin(t * 0.7F), 0, 0);
            arm -= 90 * k;
         }
         default -> {
         }
      }
      if (dying > 0) {
         p.size("root", 1 + 0.5F * dying, 1 - 0.8F * ramp(dying, 0, 0.6F), 1 + 0.5F * dying).hide("eyes");
      }
      p.turn("pile", lean, 0, 0).turn("armL", arm, 0, -6).turn("armR", arm, 0, 6);
   }

   private static void sleight(DeepArt.Pose p, int id, float age, int act, float t, float dying) {
      float idle = age * 0.12F + id, spread = 1, fan = 0.25F, clap = 0, down = 0, throwing = 0;
      switch (act) {
         case FloorMob.SLEEP -> down = 1;
         case FloorMob.WAKE -> down = 1 - ramp(t, 3, 17);
         case FloorMob.REEL -> spread = 1 + 0.8F * hold(t, 0, 3, 9, 15);
         case GateB7Folk.Sleight.FAN -> {
            fan = ramp(t, 1, 11);
            throwing = ramp(t, 14, 17) * (1 - ramp(t, 20, 27));
         }
         case GateB7Folk.Sleight.CLAP -> clap = hold(t, 0, 5, 7, 13);
         default -> {
         }
      }
      down = Math.max(down, ramp(dying, 0, 0.6F));
      for (int k = -1; k <= 1; k += 2) {
         String g = "glove" + (k < 0 ? "L" : "R"), s = k < 0 ? "L" : "R";
         p.move(g, k * (0.10F * spread - 0.36F * clap) + 0.03F * sin(idle + k), 0.07F * sin(idle * 0.8F + k) * (1 - down) - 0.04F * down + 0.1F * throwing, 0.28F * throwing - 0.05F * clap);
         p.turn(g, -78 * down + 46 * throwing + 10 * sin(idle * 0.7F), k * (-70 * clap + 24), k * (-16 + 10 * sin(idle * 0.6F)));
         for (int f = 0; f < 4; f++) {
            p.turn("f" + s + f, 22 + 20 * sin(idle * 1.4F + f * 0.8F + k) * (1 - clap) - 18 * throwing - 14 * clap, 0, 0);
         }
      }
      p.move("deck", 0, 0.05F * sin(idle) - 0.42F * down + 0.12F * fan, 0.1F * fan).turn("deck", -80 * down, clap * 360, 0);
      if (throwing > 0) {
         p.size("deck", 1 - 0.99F * throwing, 1 - 0.99F * throwing, 1 - 0.99F * throwing);
      }
      for (int i = 0; i < 7; i++) {
         p.turn("k" + i, 0, 0, (i - 3) * -(4 + 21 * fan) * (1 - down));
         if (act == FloorMob.REST) {
            // they run from one hand to the other
            float a = age * 0.14F + i * 0.55F;
            p.move("k" + i, 0.16F * sin(a), 0.10F * Math.abs(Mth.cos(a)), 0);
         }
      }
   }

   private static void pitboss(DeepArt.Pose p, int form, float age, int act, float t, float walk, float step, float dying) {
      legs(p, walk, step, 24);
      float bend = 2 + 4 * walk, turn = 5 * walk * swing(step, 0), tilt = 1.2F * sin(age * 0.05F), nod = 0, armL = 6 - 18 * walk * swing(step, 0), foreL = -14, outL = -5, armR = 6 + 18 * walk * swing(step, 0), foreR = -14, outR = 5;
      // the reels
      for (int r = 0; r < 3; r++) {
         int stop = GateB7Boss.STOPS[r], show = form >= 4 ? r : Math.max(0, form - 1);
         float a = act == FloorMob.SLEEP ? r * 60 + 24 : show * 60;
         if (act == GateB7Boss.PULL) {
            float q = Math.clamp(t - 5, 0, stop);
            a += t < 5 ? 0 : Math.max(0, stop - t) * 53 + (t > stop ? 7 * hold(t, stop, stop + 1, stop + 1, stop + 5) : 0) * (q > 0 ? 1 : 0);
         } else if (act == GateB7Boss.TILT) {
            a += 16 * sin(t * 2.3F + r * 2);
         }
         p.turn("reel" + r, a, 0, 0);
      }
      if (act != GateB7Boss.PULL && act != GateB7Boss.TILT && (int)(age / 8) % 2 == 0 || act == GateB7Boss.PULL && (int)(t / 2) % 2 == 0 || act == GateB7Boss.TILT && (int)(t / 3) % 2 == 0 || act == FloorMob.SLEEP) {
         p.mode("lampbar", 1);
      }
      switch (act) {
         case FloorMob.SLEEP -> {
            bend = 14;
            nod = 26;
            armL = armR = -4;
         }
         case FloorMob.WAKE -> {
            float k = 1 - ramp(t, 4, 26);
            bend += 12 * k;
            nod = 26 * k;
            armR -= 70 * hold(t, 8, 14, 20, 28);
            foreR -= 60 * hold(t, 8, 14, 20, 28);
         }
         case FloorMob.REEL -> {
            float k = hold(t, 0, 3, 9, 15);
            bend -= 16 * k;
            armL -= 30 * k;
            armR -= 30 * k;
         }
         case GateB7Boss.PULL -> {
            // his right hand takes the left arm, and pulls it down
            float take = ramp(t, 0, 3) * (1 - ramp(t, 9, 14)), pull = hold(t, 3, 6, 8, 16);
            armL = 6 - 150 * hold(t, 0, 3, 3, 7);
            foreL = -14 + 10 * take;
            armR = 6 - 74 * take;
            foreR = -14 - 64 * take;
            outR = 5 - 34 * take;
            turn += 10 * take;
            bend += 10 * pull;
            nod = 24 * ramp(t, 12, 18);
         }
         case GateB7Boss.SLAM -> {
            float up = ramp(t, 1, 12), down = ramp(t, 15, 18), rise = 1 - ramp(t, 18, 23);
            armL = armR = 6 - 165 * up + 118 * down;
            foreL = foreR = -14 - 22 * up + 24 * down;
            bend += -14 * up + 58 * down;
            nod = -10 * up - 24 * down * rise;
         }
         case GateB7Boss.PAYOUT -> {
            float k = ramp(t, 1, 12) * (1 - ramp(t, 40, 44)), shake = t > GateB7Boss.PAYS && t < 42 ? 2.4F * sin(t * 2.6F) : 0;
            bend -= 12 * k;
            tilt += shake;
            armL = 6 - 20 * k;
            armR = 6 - 20 * k;
            outL = -5 - 44 * k;
            outR = 5 + 44 * k;
            foreL = foreR = -14 - 40 * k;
         }
         case GateB7Boss.RUN -> {
            float back = ramp(t, 1, 12), run = ramp(t, 14, 17);
            bend += 10 * back + 26 * run;
            turn += -26 * back + 44 * run;
            armR = 6 + 30 * back - 60 * run;
            foreR = -14 - 70 * back;
            outR = 5 + 20 * back;
            armL = 6 + 20 * run;
            nod = -20 * run;
         }
         case GateB7Boss.OPEN -> {
            float k = ramp(t, 0, 4) * (1 - ramp(t, 18, 26));
            bend += 30 * k;
            nod = 14 * k;
            armL -= 26 * k;
            armR -= 26 * k;
            tilt += 3 * k * sin(t * 0.5F);
         }
         case GateB7Boss.NOTHING -> {
            // he looks down at himself, and taps the glass
            float k = ramp(t, 2, 10) * (1 - ramp(t, 42, 50)), tap = k * Math.max(0, sin(t * 0.7F));
            nod = 44 * k;
            bend += 12 * k;
            armR = 6 - 50 * k;
            foreR = -14 - 74 * k - 12 * tap;
            outR = 5 - 26 * k;
         }
         case GateB7Boss.TILT -> {
            float k = ramp(t, 0, 3) * (1 - ramp(t, 52, 60));
            tilt += 9 * k * sin(t * 1.7F);
            turn += 8 * k * sin(t * 1.3F);
            armL = 6 - 60 * k + 40 * k * sin(t * 1.9F);
            armR = 6 - 60 * k - 40 * k * sin(t * 1.9F);
            outL -= 40 * k;
            outR += 40 * k;
            nod = -16 * k;
         }
         default -> {
         }
      }
      if (dying > 0) {
         float k = ramp(dying, 0, 0.35F), over = ramp(dying, 0.4F, 0.9F);
         p.turn("legL", -80 * k, 0, 0).turn("shinL", 160 * k, 0, 0).turn("legR", -80 * k, 0, 0).turn("shinR", 160 * k, 0, 0).move("root", 0, -0.55F * k, 0);
         p.turn("root", 74 * over, 0, 0);
         nod = 30 * k;
         p.mode("lampbar", 1);
      }
      p.turn("body", bend, turn, tilt).turn("head", nod, 0, 0).turn("armL", armL, 0, outL).turn("foreL", foreL, 0, 0).turn("armR", armR, 0, outR).turn("foreR", foreR, 0, 0);
   }

   // ---------------------------------------------------------------- the Croupier

   /** The way a card has to be turned on somebody who looks this way, for its face to look at the camera. */
   private static float toCamera(FloorMob mob, float partial) {
      Minecraft mc = Minecraft.getInstance();
      if (mc == null || mc.gameRenderer == null || mc.player == null || mc.gameRenderer.getMainCamera() == null || !mc.gameRenderer.getMainCamera().isInitialized()) {
         return 0;
      }
      Vec3 at = mc.gameRenderer.getMainCamera().getPosition();
      double x = at.x - Mth.lerp(partial, mob.xo, mob.getX()), z = at.z - Mth.lerp(partial, mob.zo, mob.getZ());
      return Mth.rotLerp(partial, mob.yBodyRotO, mob.yBodyRot) - (float)Math.toDegrees(Math.atan2(-x, z));
   }

   private static final String[] SIGNS = {"boot", "wheel", "eye", "coin"};

   private static void croupier(GateB7Croupier he, DeepArt.Pose p, float partial, float age, int act, float t, float walk, float dying) {
      int[] cards = {he.card(false), he.card(true)};
      float face = toCamera(he, partial), low = he.flag(GateB7Croupier.LOW) ? 1 : 0, both = cards[1] > 0 ? 1 : 0;
      boolean gone = dying > 0 || act == GateB7Croupier.LADY || act == FloorMob.WAKE;
      for (int c = 0; c < 2; c++) {
         String n = c == 0 ? "A" : "B";
         if (cards[c] == 0 || gone) {
            p.hide("card" + n);
            for (String sign : SIGNS) {
               p.hide(n + sign);
            }
            continue;
         }
         float side = (c == 0 ? -1 : 1) * (0.82F * both + 1.9F * low), yaw = (float)Math.toRadians(face);
         float turned = act == GateB7Croupier.DEALS ? 540 * (1 - ramp(t, GateB7Croupier.SHOWS, GateB7Croupier.SHOWS + 14)) : 0;
         // side by side as the one who looks at them sees it
         p.move("card" + n, side * Mth.cos(yaw), -3.1F * low + 0.08F * sin(age * 0.08F + c), -side * Mth.sin(yaw)).turn("card" + n, 0, face + turned, 0);
         for (int i = 0; i < 4; i++) {
            if (cards[c] != i + 1) {
               p.hide(n + SIGNS[i]);
            }
         }
         if (cards[c] == 2) {
            p.turn(n + "wheel", 0, 0, -age * 2);
         }
      }
      if (he.flag(GateB7Croupier.HOT) && !gone) {
         p.turn("coin", 0, age * 14, 0).move("coin", 0, 0.12F * sin(age * 0.3F), 0);
      } else {
         p.hide("coin");
      }
      if (act == GateB7Croupier.LADY) {
         // he folds up, to the thickness of a card
         float k = ramp(t, 0, 10);
         p.size("root", Math.max(0.001F, 1 - 0.4F * k), Math.max(0.001F, 1 - 0.4F * k), Math.max(0.001F, 1 - k));
         if (t >= 10) {
            p.size("root", 0.001F, 0.001F, 0.001F);
         }
      }
      // the wheel in his face: slow while he watches, fast while he thinks
      float think = act == GateB7Croupier.DEALS ? t * 14 * (1 - 0.5F * ramp(t, 0, 36)) : act == FloorMob.WAKE ? 500 * (1 - (float)Math.pow(1 - ramp(t, 0, 46), 3)) : 0;
      float stop = dying > 0 ? 260 * (1 - (float)Math.pow(1 - ramp(dying, 0, 0.5F), 2)) : age * 1.6F;
      p.turn("face", 0, 0, -stop - think).turn("ball", 0, 0, dying > 0 ? stop * 2 : age * 3.1F + think * 1.6F);
      // he glides: the legs only hang and lean
      float lean = 5 * walk + 2 * sin(age * 0.045F);
      p.turn("legL", 3 * walk + 2 * sin(age * 0.05F), 0, 0).turn("legR", 9 * walk + 2 * sin(age * 0.05F + 1), 0, 0).turn("shinL", 9 * walk, 0, 0).turn("shinR", 15 * walk, 0, 0);
      p.move("root", 0, 0.04F + 0.05F * sin(age * 0.06F), 0);
      for (int k = 0; k < 2; k++) {
         p.turn(k == 0 ? "tailL" : "tailR", 5 + 22 * walk + 4 * sin(age * 0.09F + k), 0, (k == 0 ? -1 : 1) * (3 + 2 * sin(age * 0.07F + k)));
      }
      // body: bend, turn, tilt; head: nod; the right arm with its rake: arm, elbow, out, and how the pole lies (0 upright, 90 ahead); the left: arm, elbow, out; ruff: how wide
      float bend = lean, turn = 4 * sin(age * 0.03F), tilt = 0, nod = 0, armR = -26, elbowR = -52, outR = 30, pole = 6, swing = 0, armL = -34, elbowL = -66, outL = -12, ruff = 1, fan = 1;
      boolean deals = true;
      switch (act) {
         case FloorMob.SLEEP, FloorMob.WAKE -> {
            float k = act == FloorMob.SLEEP ? 1 : 1 - ramp(t, 14, 40);
            bend += 16 * k;
            nod = 30 * k;
            ruff = 1 - 0.94F * k;
            fan = 1 - k;
            armL += 26 * k;
            armL -= act == FloorMob.WAKE ? 50 * hold(t, 26, 34, 40, 50) : 0;
            outL -= act == FloorMob.WAKE ? 50 * hold(t, 26, 34, 40, 50) : 0;
         }
         case FloorMob.REEL -> {
            float k = hold(t, 0, 3, 9, 15);
            bend -= 24 * k;
            nod = -14 * k;
            armL -= 40 * k;
            outL -= 40 * k;
         }
         case GateB7Croupier.RAKE -> {
            float back = ramp(t, 1, 12), go = ramp(t, 17, 22), end = 1 - ramp(t, 23, 28);
            turn = -72 * back + 150 * go * end;
            bend += 8 * back + 16 * go;
            armR = -26 - 46 * back;
            elbowR = -52 + 42 * back;
            outR = 30 + 12 * back - 18 * go;
            pole = 6 + 88 * back;
            tilt = -8 * back + 14 * go * end;
            armL = -34 + 40 * back;
            outL = -12 - 38 * back;
         }
         case GateB7Croupier.CARDS -> {
            float back = ramp(t, 1, 11), go = ramp(t, 14, 17), end = 1 - ramp(t, 20, 26);
            turn = 48 * back - 96 * go * end;
            armL = -34 - 46 * back;
            elbowL = -66 - 34 * back + 90 * go;
            outL = -12 + 58 * back - 118 * go * end;
            bend += 14 * go * end;
            fan = 1 + 0.4F * back;
            deals = t < 16;
         }
         case GateB7Croupier.CHIPS -> {
            // he points up, and then down
            float up = ramp(t, 1, 10), down = ramp(t, 22, 26), end = 1 - ramp(t, 27, 32);
            armL = -34 - 136 * up + 110 * down;
            elbowL = -66 + 60 * up;
            outL = -12 - 10 * up;
            nod = -24 * up + 34 * down * end;
            bend += -8 * up + 18 * down * end;
         }
         case GateB7Croupier.HOOK, GateB7Croupier.DRAGS -> {
            boolean drag = act == GateB7Croupier.DRAGS;
            float over = drag ? 1 : ramp(t, 1, 12), hit = drag ? 1 : ramp(t, 17, 20), pull = drag ? ramp(t, 0, 10) : 0;
            armR = -26 - 112 * over + 66 * hit + 20 * pull;
            elbowR = -52 + 40 * over - 40 * pull;
            pole = 6 - 30 * over + 116 * hit - 22 * pull;
            bend += -10 * over + 30 * hit - 24 * pull;
            turn = -12 * over + 6 * hit;
            armL = -34 - 20 * over;
         }
         case GateB7Croupier.COLLECT -> {
            // both arms wide, and then everything over the table
            float wide = ramp(t, 1, 20), go = ramp(t, 44, 52), end = 1 - ramp(t, 86, 96);
            armL = -34 - 30 * wide - 26 * go;
            armR = -26 - 30 * wide - 26 * go;
            elbowL = -66 + 50 * wide;
            elbowR = -52 + 40 * wide;
            outL = -12 - 76 * wide + 66 * go;
            outR = 30 + 60 * wide - 52 * go;
            pole = 6 + 70 * go * end;
            bend += -10 * wide + 34 * go * end;
            ruff = 1 + 0.16F * wide * end;
         }
         case GateB7Croupier.DEALS -> {
            float take = ramp(t, 0, 7), up = ramp(t, 8, 14), end = 1 - ramp(t, 28, 36);
            armL = -34 + 14 * take - 128 * up * end;
            elbowL = -66 - 30 * take + 86 * up * end;
            outL = -12 + 14 * take - 24 * up * end;
            nod = -16 * up * end;
            bend -= 6 * up * end;
         }
         case GateB7Croupier.OWES -> {
            // he counts it out of his waistcoat, coin by coin
            float k = ramp(t, 0, 5) * (1 - ramp(t, 33, 40)), count = sin(t * 0.75F);
            bend += 26 * k;
            nod = 34 * k;
            armL = -34 + 4 * k + 14 * k * count;
            elbowL = -66 - 30 * k;
            outL = -12 + 34 * k;
            pole = 6 + 16 * k;
            ruff = 1 - 0.35F * k;
            deals = false;
         }
         case GateB7Croupier.BROKE -> {
            float k = ramp(t, 0, 10) * (1 - ramp(t, 98, 110)), out = hold(t, 14, 24, 88, 98);
            p.turn("legL", -84 * k, 0, 0).turn("shinL", 166 * k, 0, 0).turn("legR", -84 * k, 0, 0).turn("shinR", 166 * k, 0, 0).move("root", 0, -1.42F * k, 0);
            bend += 20 * k;
            nod = 30 * k + 4 * sin(t * 0.2F) * k;
            // the pockets, turned out
            armL = -34 + 24 * out;
            elbowL = -66 + 26 * out;
            outL = -12 - 40 * out;
            pole = 6 + 74 * k;
            armR = -26 + 6 * k;
            outR = 30 + 24 * out;
            ruff = 1 - 0.8F * k;
            deals = false;
         }
         case GateB7Croupier.OPEN -> {
            float k = ramp(t, 0, 4) * (1 - ramp(t, 16, 26));
            bend += 18 * k;
            nod = 12 * k;
            pole = 6 + 18 * k;
            armR = -26 - 18 * k;
            deals = t > 24;
         }
         case GateLord.TURN -> {
            // all nine cards at once: double down
            float rise = ramp(t, 4, 20), end = 1 - ramp(t, 50, 60);
            armL = -34 - 60 * rise * end;
            elbowL = -66 + 54 * rise * end;
            outL = -12 - 70 * rise * end;
            armR = -26 - 40 * rise * end;
            outR = 30 + 50 * rise * end;
            elbowR = -52 + 30 * rise * end;
            bend -= 14 * rise * end;
            nod = -18 * rise * end;
            ruff = 1 + 0.35F * rise * end;
            p.move("root", 0, 0.7F * rise * end, 0).turn("ruff", 0, 0, 360 * ramp(t, 10, 44));
         }
         default -> {
         }
      }
      if (dying > 0) {
         // he lays the rake on the table; then the clothes sink together
         float lay = ramp(dying, 0.12F, 0.42F), sink = ramp(dying, 0.45F, 0.95F);
         bend += 30 * lay;
         nod = 26 * lay;
         armR = -26 - 30 * lay;
         pole = 6 + 84 * lay;
         ruff = 1 - 0.9F * lay;
         armL = -34 + 34 * lay;
         outL = -12;
         p.size("root", 1 + 0.35F * sink, 1 - 0.93F * sink, 1 + 0.35F * sink);
         deals = false;
      }
      p.turn("body", bend, turn, tilt).turn("head", nod - bend * 0.5F, -turn * 0.55F, 0);
      p.turn("armR", armR, 0, outR).turn("foreR", elbowR, 0, 0).turn("handR", pole - armR - elbowR - bend, swing, -Math.min(45, outR * 1.5F) * (1 - 0.66F * ramp(Math.abs(pole), 25, 70)));
      p.turn("armL", armL, 0, outL).turn("foreL", elbowL, 0, 0).turn("handL", 10 * sin(age * 0.08F), 0, 0);
      for (int i = 0; i < 9; i++) {
         // fanned out behind his head, or folded into one
         float a = -88 + i * 22;
         p.turn("r" + i, 0, 0, a * (1 - ruff) + 1.6F * sin(age * 0.07F + i * 0.9F));
      }
      for (int i = 0; i < 7; i++) {
         if (!deals) {
            p.hide("d" + i);
         } else {
            p.turn("d" + i, -100, 0, 0).turn("d" + i, 0, 0, (i - 3) * 15 * fan);
         }
      }
   }

   // ---------------------------------------------------------------- things

   /** Whether the lamps of this row are still lit: they go out from the stern to the bow. */
   private static boolean lit(int row) {
      return mood() != CLOSING || moodSince() < 2 + row * 8.6F;
   }

   @Override
   void pose(FloorProp prop, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int state, float since) {
      switch (shape) {
         case "hall" -> hall(p, age, state);
         case "paddle" -> {
            // it runs down: slower, and slower, and still
            float s = Math.min(since, 130), gone = state == 2 ? (age - since) * 2.4F + 2.4F * (s - s * s / 260) : age * 2.4F;
            p.turn("wheel", -gone, 0, 0);
         }
         case "shore" -> shore(p, age, state, since);
         case "machine" -> {
            float c = (age + state * 53) % 230;
            for (int r = 0; r < 3; r++) {
               float to = 24 + r * 12;
               p.turn("r" + r, (state * 7 + r * 3 + (int)((age + state * 53) / 230)) % 6 * 60 + Math.max(0, to - c) * 41, 0, 0);
            }
            p.turn("lever", 60 * hold(c, 0, 4, 5, 16), 0, 0);
            if (!lit(5) || c < 36 && (int)(c / 3) % 2 == 0) {
               p.mode("lamp", 1);
            }
         }
         case "table" -> {
            if (!lit(1)) {
               p.mode("lamp", 1);
            }
         }
         case "chandelier" -> {
            p.turn("root", 1.2F * sin(age * 0.03F), 0, 1.4F * sin(age * 0.023F));
            if (!lit(prop.getYRot() == 0 ? 2 : 5)) {
               p.mode("lit", 1);
            }
         }
         case "piano" -> {
            int beat = (int)(age / 5);
            for (int i = 0; i < 8; i++) {
               if (state == 1 && (beat * 5 + i * 3) % 7 == 0) {
                  p.move("k" + i, 0, -0.03F * (1 - age % 5 / 5), 0);
               }
            }
         }
         case "card" -> {
            float k = ramp(since, 0, 16);
            p.turn("card", 0, 360 * k, 0);
            for (int i = 0; i < 4; i++) {
               if (state != i + 1 || k < 0.25F) {
                  p.hide("s" + i);
               }
            }
            if (state > 0 && k >= 0.25F) {
               p.hide("back");
               if (state == 2) {
                  p.turn("s1", 0, 0, 0);
               }
            }
         }
         case "chips" -> {
            boolean ours = state >= 10;
            int n = state % 10, shown = n == 9 ? 3 : n;
            p.hide(ours ? "house" : "ours");
            for (int i = 0; i < 7; i++) {
               if (ours || i >= shown) {
                  p.hide("h" + i);
               } else if (i == shown - 1) {
                  p.move("h" + i, 0, 5 * (1 - ramp(since, 0, 9)), 0);
               }
            }
            for (int i = 0; i < 3; i++) {
               if (!ours || i >= shown) {
                  p.hide("y" + i);
               } else if (n == 9) {
                  // the bank is broken: they jump, and go
                  float k = ramp(since, 40 + i * 6, 80 + i * 6);
                  p.move("y" + i, 0, 0.5F * hold(since % 20, 0, 5, 6, 12) + 9 * k * k, 0).turn("y" + i, 0, since * 9, 0).size("y" + i, 1.001F - k, 1.001F - k, 1.001F - k);
               } else if (i == shown - 1) {
                  p.move("y" + i, 0, 5 * (1 - ramp(since, 0, 9)), 0);
               }
            }
         }
         case "red", "black" -> {
            if (state == 0 || since > 34 && (int)(since / 3) % 2 == 1) {
               p.hide("lit");
            }
         }
         case "ball" -> {
            if (state == 0) {
               p.hide("ball");
            } else {
               float k = 1 - ramp(since, 0, 50);
               p.turn("ball", 0, (state == 1 ? -15 : -45) - 1260 * k * k, 0).move("ball", 0, 0.16F * Math.abs(sin(since * 0.8F)) * hold(since, 30, 38, 40, 50), 0);
            }
         }
         case "tower" -> tower(p, state, since);
         case "thrown" -> {
            boolean back = state >= 1_000_000;
            float pitch = state % 1_000_000 / 1000 - 90;
            double len = state % 1000 / 10.0, out = GateB7.out(len, back, since), q = Math.toRadians(pitch);
            boolean sticks = back && out >= len - 0.05;
            p.move("card", 0, (float)(-Math.sin(q) * out), (float)(Math.cos(q) * out)).turn("card", pitch, sticks ? 20 * sin(since) * hold((float)(since - len / 0.85), 16, 20, 30, 32) : since * 46, 0);
         }
         case "cups" -> {
            int seed = (state - 1) % 100, which = (state - 1) / 100;
            for (int i = 0; i < 3; i++) {
               double[] at = GateB7.cup(seed, i, since);
               float up = ramp(since, 2, 12), hop = (float)Math.abs(at[1]) * 0.06F;
               p.move("c" + i, (float)at[0], hop - 3.4F * (1 - up), (float)at[1]);
               if (i != which) {
                  p.hide("e" + i);
               } else {
                  // it lies down flat once they are still
                  float flat = 1.001F - ramp(since, GateB7.SHUFFLED - 6, GateB7.SHUFFLED + 2);
                  p.size("e" + i, flat, flat, flat);
               }
            }
         }
         case "cup" -> p.hide("e").move("c", 0, 0.05F * Math.abs(sin(age * 0.1F)), 0);
         case "wave" -> wave(p, state, since);
         case "grille" -> {
            if (state == 1) {
               p.size("g", 1, 1 - 0.95F * ramp(since, 2, 16), 1);
            }
         }
         case "lifeboat" -> lifeboat(p, age, state, since);
         case "till" -> {
            float sink = state >= 100 ? ramp(since, 4, 50) : 0;
            p.move("root", 0, -2.4F * sink, 0);
            for (int i = 0; i < 20; i++) {
               if (i >= state) {
                  p.hide("c" + i);
               }
            }
         }
         case "leaving" -> {
            for (int i = 0; i < 12; i++) {
               float k = (since - i * 11) / 95;
               if (k <= 0 || k >= 1) {
                  p.hide("g" + i);
               } else {
                  float x = 18 + 40 * k, up = Math.max(0, x - 42) * 0.16F;
                  p.move("g" + i, x, up + 0.05F * sin(since * 0.6F + i), 0.5F * sin(i * 2.1F) + Math.max(0, x - 40) * 0.22F * sin(i * 1.3F));
               }
            }
         }
         default -> {
         }
      }
   }

   private static void hall(DeepArt.Pose p, float age, int state) {
      p.hide("a" + (1 - (state & 1)));
      for (int i = 0; i < GateB7.GROUPS; i++) {
         if (!lit(i) || mood() == CLOSING && !lit(i - 1) && (int)(age * 0.7F) % 2 == 0) {
            p.mode("l" + i, 1);
         }
      }
      boolean on = lit(0);
      for (int i = 0; i < 3; i++) {
         if (!on || (int)(age / 5) % 3 == i) {
            p.mode("s" + i, 1);
         }
      }
      if (!on) {
         p.mode("signlit", 1);
      }
      float run = mood() == CLOSING ? Math.max(0, 1 - moodSince() / 150) : 1;
      p.turn("signwheel", 0, 0, -age * 1.5F * (on ? 1 : 0));
      p.move("foam", 0, run > 0 ? 0 : -0.02F, age * 0.15F % 3.5F * run);
      if (run <= 0) {
         p.hide("foam");
      }
      for (int side = 0; side < 2; side++) {
         for (int i = 0; i < 5; i++) {
            float k = (age * 0.006F + i * 0.2F + side * 0.07F) % 1;
            float big = 0.5F + 2.2F * k;
            p.move((side == 0 ? "pl" : "pr") + i, 2 * sin(k * 5 + i), 13 * k, 26 * k).size((side == 0 ? "pl" : "pr") + i, big, big, big);
            if (run <= 0 || k > 0.96F) {
               p.hide((side == 0 ? "pl" : "pr") + i);
            }
         }
      }
   }

   /** The banks go by from north to south, always the same twelve pieces; when the house has closed they slow, and one landing comes alongside. */
   private static void shore(DeepArt.Pose p, float age, int state, float since) {
      boolean closing = state % 10 == 1;
      float s = Math.min(since, 150), gone = closing ? (age - since) * 0.15F + 0.15F * (s - s * s / 300) : age * 0.15F;
      for (int i = 0; i < 12; i++) {
         p.move("s" + i, 0, 0, (i * 25 + 60 + gone) % 300 - 150);
      }
      if (!closing || since < 30) {
         p.hide("pier");
         return;
      }
      float k = 1 - (float)Math.pow(1 - ramp(since, 30, 152), 2);
      int side = state / 10 == 0 ? -1 : 1;
      p.turn("pier", 0, side > 0 ? 0 : 180, 0).move("pier", side * (102 - 77.6F * k), 0.95F, GateB7.HALL_Z - 46 * (1 - k));
   }

   private static void tower(DeepArt.Pose p, int state, float since) {
      for (int i = 0; i < 10; i++) {
         String n = "t" + i;
         if (state == 0) {
            float k = ramp(since, 13 + i * 0.5F, 25 + i * 0.35F);
            if (since < 10) {
               p.hide(n);
            }
            p.move(n, 0, 20 * (1 - k * k), 0);
         } else if (state == 1) {
            float shake = hold(since, 0, 1, 2, 10);
            p.move(n, 0.06F * shake * sin(since * 2 + i), 0, 0);
         } else {
            float k = ramp(since, i * 0.4F, 16 + i * 0.6F), a = i * 2.4F, out = 0.4F + i * 0.28F, small = 1.001F - ramp(since, 22, 32);
            p.move(n, Mth.cos(a) * out * k, -i * 0.42F * k * k + 0.5F * hold(k, 0, 0.3F, 0.3F, 1), Mth.sin(a) * out * k).turn(n, 0, 300 * k, 24 * hold(k, 0, 0.5F, 0.6F, 1)).size(n, small, small, small);
         }
      }
   }

   private static void wave(DeepArt.Pose p, int state, float since) {
      int one = (state - 1) / 40, two = (state - 1) % 40;
      float on = since - GateB7Croupier.COLLECTS, up = ramp(since, 4, 36);
      float z = (float)GateB7Croupier.wall(Math.clamp(on, 0, GateB7Croupier.CROSSES)) - GateB7.HALL_Z, down = ramp(on, GateB7Croupier.CROSSES - 1, GateB7Croupier.CROSSES + 4);
      // before it sets out it stands where the round wall leaves it room
      float at = Math.clamp(z, -15.6F, 15.6F);
      double wide = Math.sqrt(16.7 * 16.7 - at * at);
      for (int i = 0; i < GateB7.SEGMENTS; i++) {
         String n = "w" + i;
         double x = Math.abs(i - 16.5);
         boolean gap = i >= one && i < one + 5 || i >= two && i < two + 5;
         // as it comes on it is wider than the wall is there at first: what has no room yet waits
         if (gap || x > wide + 0.3 || down >= 1) {
            p.hide(n);
         } else {
            float roll = on > 0 ? 0.16F * Math.abs(sin(since * 0.9F + i * 1.3F)) : 0.05F * up * sin(since * 0.6F + i * 1.7F);
            p.move(n, 0, -3 * (1 - up) - 3 * down + roll, at + 0.35F * sin(i * 0.7F + since * 0.25F));
         }
      }
   }

   private static void lifeboat(DeepArt.Pose p, float age, int state, float since) {
      if (state == 0) {
         p.hide("lit");
      }
      p.turn("boat", 0, 0, state < 2 ? 1.6F * sin(age * 0.035F) : 0);
      if (state == 2) {
         float down = ramp(since, 0, 80), row = Math.max(0, since - 92), pull = 0.10F * row + 0.25F * sin(row * 0.16F);
         p.move("boat", 0.03F * row, -12.9F * down + 0.06F * sin(since * 0.1F), -Math.max(0, pull)).turn("boat", 0, -ramp(since, 92, 140) * 16, 0);
         p.size("ropes", 1, 1 + 4.0F * down, 1);
         if (down >= 1) {
            p.hide("ropes");
         }
      }
   }
}
