package com.sololeveling.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.sololeveling.Floor03Belts;
import com.sololeveling.Floor03Mob;
import com.sololeveling.FloorMob;
import com.sololeveling.FloorProp;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/** How the Instrument Works moves (docs/floors/03-instrument-works.md): every machine from the one clock of {@link Floor03Belts}. */
final class Floor03Art extends FloorArt {
   /** Lengths of the fifth arm and the height of its shoulder: as it is carved. */
   private static final double UPPER = 2.1, FORE = 2.2, SHOULDER = 0.75;
   private static final int[] LOADS = {14, 14, 12};
   private Hum hum;

   // ---------------------------------------------------------------- its air

   @Override
   int fog() {
      return 0x0E1216;
   }

   @Override
   float fogNear() {
      return 60.0F;
   }

   @Override
   float fogFar() {
      return 170.0F;
   }

   @Override
   void light(float lit, float sky, Vector3f colours) {
      // cool in the shade, white under the lamps; warmth comes from the steel alone
      colours.set(0.25F + 0.86F * lit, 0.28F + 0.84F * lit, 0.34F + 0.78F * lit);
   }

   // ---------------------------------------------------------------- who is who

   @Override
   void pose(FloorMob mob, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int act, float t, float walk, float step, float dying) {
      float o = mob.getId() * 1.7F;
      switch (shape) {
         case "caliper" -> caliper(p, age + o, act, t, walk, step, dying, mob.flag(Floor03Mob.CRACKED), mob.flag(Floor03Mob.MEASURING), mob.flag(Floor03Mob.LEFT));
         case "journeyman" -> {
            FloorProp hall = Floor03Belts.hall();
            double beat = -1.0;
            if (hall != null) {
               double z = mob.getZ() - hall.getZ();
               beat = Floor03Belts.phase(z > 10.0 ? 0 : z > -10.0 ? 1 : 2, Floor03Belts.shown(partial));
            }
            journeyman(p, age + o, act, t, walk, step, dying, mob.flag(Floor03Mob.CRACKED), beat);
         }
         case "walkingpress" -> press(p, age + o, act, t, walk, step, dying, mob.flag(Floor03Mob.CRACKED), mob.flag(Floor03Mob.SHUT), mob.flag(Floor03Mob.HOLDS));
         default -> {
         }
      }
   }

   @Override
   void pose(FloorProp prop, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int state, float since) {
      switch (shape) {
         case "grip" -> p.hide("root");
         case "rivet" -> rivet(p, state, since);
         case "hall" -> this.hall(prop, p, partial, age, state, since);
         default -> {
         }
      }
   }

   /** It asleep-breathes, or wakes: 0 asleep to 1 awake. */
   private static float up(int act, float t, float from, float to) {
      return act == FloorMob.SLEEP ? 0.0F : act == FloorMob.WAKE ? ramp(t, from, to) : 1.0F;
   }

   /** A light that fails: whether it is out just now. */
   private static boolean flicker(float age) {
      return sin(age * 0.9F) + sin(age * 0.37F) > 1.45F;
   }

   // ---------------------------------------------------------------- the Caliper

   static void caliper(DeepArt.Pose p, float age, int act, float t, float walk, float step, float dying, boolean cracked, boolean measuring, boolean left) {
      if (dying > 0.0F) {
         // the pin flies, the legs part, the dial rolls away
         float go = 1.0F - (1.0F - dying) * (1.0F - dying), fall = Math.min(1.0F, dying * 1.8F);
         fall *= fall;
         p.move("body", 0, -1.86F * fall, 0);
         p.move("head", 0, 0.55F * sin(Math.min(1, dying * 1.8F) * 3.14F), 1.1F * go).turn("head", -90 * fall - 360 * go, 0, 200 * go);
         for (int side = -1; side <= 1; side += 2) {
            // each leg goes down to its own side
            String n = side < 0 ? "L" : "R";
            p.move("leg" + n, side * 0.35F * go, 0.02F * fall, 0).turn("leg" + n, 0, -side * 24 * go, side * 72 * fall).turn("shin" + n, 0, 0, side * 5 * fall);
         }
         p.turn("needle", 0, 0, 900 * go);
         p.mode("eye", dying > 0.55F || flicker(age * 3) ? 1 : 0);
         return;
      }
      float wake = up(act, t, 0, 14), breathe = sin(age * 0.11F);
      // asleep it stands folded shut, like one of those on the racks
      float open = 1.0F - 0.85F * (1.0F - wake), lift = 0.0F, lean = 3 * breathe * wake;
      float swing = sin(step * 1.5F) * 30 * walk;
      p.turn("legL", swing, 0, 0).turn("legR", -swing, 0, 0);
      p.turn("shinL", Math.max(0, -sin(step * 1.5F + 0.9F)) * 34 * walk, 0, 0).turn("shinR", Math.max(0, sin(step * 1.5F + 0.9F)) * 34 * walk, 0, 0);
      lift += Math.abs(Mth.cos(step * 1.5F)) * 0.10F * walk - 0.03F * walk;
      lean += 12 * walk;
      float needle = 30 * sin(age * 0.05F) + 14 * sin(age * 0.23F);
      if (measuring) {
         needle = 95 * sin(age * 0.8F);
         lean += 9;
         p.turn("body", 0, 0, 9 * sin(age * 0.35F));
      }
      switch (act) {
         case FloorMob.REEL -> {
            float r = ramp(t, 0, 5);
            lean += -24 * r;
            open += 0.5F * r;
            lift -= 0.16F * r;
            p.turn("body", 0, 10 * sin(t * 0.7F) * r, 9 * sin(t * 0.45F) * r);
            needle = t * 47;
         }
         case Floor03Mob.Caliper.PRICK -> {
            // one leg drawn far back, then all of it behind the point
            float back = hold(t, 0, 11, 13, 15), out = hold(t, 13, 15.5F, 22, 31);
            lean += -16 * back + 26 * out;
            lift += -0.10F * back + 0.12F * out;
            p.turn("legR", 52 * back - 82 * out, 0, -8 * back - 14 * out).turn("shinR", 38 * back - 12 * out, 0, 0);
            p.turn("legL", -8 * back + 26 * out, 0, 0);
            p.turn("body", 0, -20 * back + 12 * out, 0);
            needle = 80 * back - 80 * out;
         }
         case Floor03Mob.Caliper.SPAN -> {
            // opens in two clicks, then claps shut
            float one = ramp(t, 3, 5), two = ramp(t, 10, 12), shut = ramp(t, 16.5F, 18.2F), free = ramp(t, 26, 36);
            open += (0.9F * one + 1.0F * two) * (1 - shut) - 0.95F * shut * (1 - free);
            lift -= (0.12F * one + 0.2F * two) * (1 - shut);
            lean += 18 * shut * (1 - free) - 8 * two * (1 - shut);
            needle = -60 * one - 60 * two + 240 * shut;
         }
         case Floor03Mob.Caliper.CUT -> {
            // snips at the air, crouched; then both legs forward, wide open, and shut on whoever is there
            float ready = hold(t, 0, 6, 14, 17), snips = Math.abs(sin(t * 0.63F)) * ready;
            float kick = hold(t, 14, 18.5F, 24, 32), wide = hold(t, 13, 17.5F, 19, 20.5F), shut = hold(t, 19, 20.5F, 25, 34);
            open += 1.1F * snips + 1.9F * wide - 0.95F * shut;
            lift -= 0.26F * ready + 0.55F * kick + 0.12F * hold(t, 28, 32, 35, 41);
            lean += 16 * ready - 14 * kick + 10 * hold(t, 28, 32, 35, 41);
            p.turn("legL", -14 * ready - 74 * kick, 0, 0).turn("legR", -14 * ready - 74 * kick, 0, 0);
            p.turn("shinL", 20 * ready - 4 * kick, 0, 0).turn("shinR", 20 * ready - 4 * kick, 0, 0);
            // the cut lies a little aslant
            p.turn("body", 0, 0, 14 * kick);
            needle = 110 * snips - 200 * shut;
         }
         case Floor03Mob.Caliper.SPRING -> {
            // off one point, over, and down on the other
            float s = left ? 1 : -1, off = hold(t, 0, 2.5F, 7, 11), down = hold(t, 8, 10, 11, 14);
            open += 0.8F * off + 0.35F * down;
            lift += 0.05F * off - 0.16F * down;
            p.turn("body", 0, 0, s * (-20 * off + 9 * down));
            p.turn(left ? "legR" : "legL", 0, 0, -s * 14 * off);
            lean -= 8 * off;
            needle = s * 120 * off;
         }
         default -> {
         }
      }
      // the legs are carved open at rest; "open" counts from shut, 0, over that, 1, to spread, 3
      float each = 17 * (open - 1);
      p.turn("legL", 0, 0, -each).turn("legR", 0, 0, each);
      p.turn("shinL", 0, 0, 0.45F * each).turn("shinR", 0, 0, -0.45F * each);
      p.move("body", 0, lift, 0).turn("body", lean, 0, 2 * breathe * wake);
      p.turn("needle", 0, 0, needle * wake);
      p.mode("eye", wake < 0.35F || wake < 0.9F && flicker(age * 3) || cracked && flicker(age) ? 1 : 0);
   }

   // ---------------------------------------------------------------- the Journeyman

   static void journeyman(DeepArt.Pose p, float age, int act, float t, float walk, float step, float dying, boolean cracked, double beat) {
      p.hide("hot").hide("cast");
      if (cracked) {
         p.hide("plate");
      }
      if (dying > 0.0F) {
         // the lamp first; it stands a moment longer; then its knees go, and the barrel rolls off them
         float knees = ramp(dying, 0.42F, 0.62F), over = ramp(dying, 0.60F, 0.92F);
         over *= over;
         p.mode("flame", dying > 0.12F && !(dying < 0.3F && flicker(age * 4)) ? 2 : 0);
         for (String n : new String[] {"L", "R"}) {
            p.turn("leg" + n, -58 * knees, 0, 0).turn("shin" + n, 108 * knees, 0, 0).move("leg" + n, 0, -0.42F * knees, 0);
            p.turn("arm" + n, 16 * knees - 40 * over, 0, 0).turn("fore" + n, -20 + 20 * knees, 0, 0);
         }
         p.move("body", 0, -0.42F * knees - 0.28F * over, 0.55F * over).turn("body", 10 * ramp(dying, 0.2F, 0.4F) + 78 * over, 0, 24 * over);
         p.turn("lamp", 20 * over, 0, 0);
         return;
      }
      float wake = up(act, t, 4, 28), breathe = sin(age * 0.09F);
      float lean = 2 + 1.5F * breathe, bob = 0.0F, turn = 0.0F;
      float armR = 0, foreR = -14, armL = 0, foreL = -22, outR = 0, outL = 0, wrist = 0;
      float swing = sin(step * 1.25F) * 28 * walk;
      p.turn("legL", swing, 0, 0).turn("legR", -swing, 0, 0);
      p.turn("shinL", Math.max(0, -sin(step * 1.25F + 0.8F)) * 36 * walk, 0, 0).turn("shinR", Math.max(0, sin(step * 1.25F + 0.8F)) * 36 * walk, 0, 0);
      bob += (Math.abs(Mth.cos(step * 1.25F)) - 0.6F) * 0.06F * walk;
      armR += swing * 0.7F;
      armL -= swing * 0.7F;
      turn += sin(step * 1.25F) * 7 * walk;
      lean += 6 * walk;
      if (wake < 1.0F) {
         // at work: the hammer goes up while the belt runs and falls with the press
         float s = 1.0F - wake, ph = beat < 0.0 ? age % 96 : (float)beat;
         float raised = ph < 40 ? 0.12F * Math.abs(sin(ph * 0.3F)) * Math.max(0, 1 - ph / 14) : ramp(ph, 46, 80) * (1 - ramp(ph, 91, 96));
         lean += s * (15 - 8 * raised);
         armR += s * (-38 - 92 * raised);
         foreR += s * (-18 - 40 * raised);
         armL += s * -50;
         foreL += s * (-24 + 3 * breathe);
         turn += s * -10 * raised;
      }
      if (act == FloorMob.WAKE) {
         // puts the tool down, turns up its lamp, shakes itself
         float shrug = hold(t, 14, 20, 24, 30);
         outR += 14 * shrug;
         outL += 14 * shrug;
         bob += 0.05F * shrug;
         p.turn("lamp", 0, 16 * sin(t * 0.6F) * shrug, 0);
      }
      switch (act) {
         case FloorMob.REEL -> {
            float r = ramp(t, 0, 5);
            lean += 24 * r;
            bob -= 0.14F * r;
            armR += -12 * r;
            armL += -12 * r;
            foreR += 10 * r;
            outR += 12 * r;
            outL += 12 * r;
            p.turn("legL", -26 * r, 0, 0).turn("shinL", 40 * r, 0, 0).turn("legR", 12 * r, 0, 0).turn("shinR", 14 * r, 0, 0);
            p.turn("lamp", 14 * r, 10 * sin(t * 0.5F) * r, 14 * sin(t * 0.33F) * r);
         }
         case Floor03Mob.Journeyman.HAMMER -> {
            float back = hold(t, 0, 11, 12.5F, 16), hit = hold(t, 12.5F, 16, 22, 33);
            armR += -165 * back - 62 * hit;
            foreR += -52 * back + 4 * hit;
            outR += 16 * back;
            wrist += -20 * back + 14 * hit;
            armL += -34 * back + 26 * hit;
            lean += -13 * back + 30 * hit;
            turn += -26 * back + 24 * hit;
            bob -= 0.10F * hit;
            p.turn("legL", -20 * back - 30 * hit, 0, 0).turn("shinL", 12 * back + 30 * hit, 0, 0).turn("legR", 16 * hit, 0, 0);
         }
         case Floor03Mob.Journeyman.RIVET -> {
            // from its apron, held up until it glows, then over
            float take = hold(t, 0, 5, 7, 11), show = hold(t, 7, 13, 18, 22), back = hold(t, 18, 23, 24.5F, 27), thrown = hold(t, 24.5F, 27.5F, 32, 41);
            armL += -12 * take - 74 * show - 172 * back - 58 * thrown;
            foreL += -70 * take - 26 * show - 44 * back + 14 * thrown;
            outL += -14 * take + 8 * show;
            lean += 5 * take - 12 * back + 22 * thrown;
            turn += 22 * back - 24 * thrown;
            armR += 16 * back - 10 * thrown;
            float bite = t > 5 && t < 26.4F ? 1 : 0;
            p.turn("tongA", 0, 12 * (1 - bite), 0).turn("tongB", 0, -12 * (1 - bite), 0);
            if (bite > 0) {
               p.mode("hot", 0);
               float glow = 0.6F + 0.4F * ramp(t, 6, 18) + 0.05F * sin(t * 1.3F);
               p.size("hot", glow, glow, glow);
            }
         }
         case Floor03Mob.Journeyman.CAST -> {
            // stoops and hooks it out, draws it back, goes once round with it, lets go
            float gone = Floor03Mob.Journeyman.LOOSED, stoop = hold(t, 0, 7, 9, 16), out = hold(t, 12, 19, gone + 2, gone + 14), after = hold(t, gone - 1, gone + 3, gone + 8, gone + 20);
            float round = Math.clamp((t - 17) / (gone - 17), 0.0F, 1.0F);
            lean += 40 * stoop - 9 * out + 20 * after;
            bob -= 0.24F * stoop + 0.07F * out;
            armL += -44 * stoop - 66 * out - 26 * after;
            foreL += 10 * stoop + 16 * out + 6 * after;
            outL += 20 * out;
            // the other arm holds against it
            armR += 22 * stoop - 30 * out;
            outR += 54 * out;
            foreR -= 20 * out;
            turn += 26 * hold(t, 11, 17, 17, 24) - 22 * after;
            p.turn("root", 0, 360 * round * round * (2 - round), 0);
            for (int side = 0; side < 2; side++) {
               // small steps to stay under it
               float s = sin(t * 0.85F + side * 3.14F) * hold(t, 16, 19, gone - 1, gone + 3);
               p.turn(side == 0 ? "legL" : "legR", -30 * stoop + 20 * s, 0, (side == 0 ? -8 : 8) * out).turn(side == 0 ? "shinL" : "shinR", 44 * stoop + 18 * Math.max(0, s) + 8 * out, 0, 0);
            }
            boolean has = t > 7 && t < gone;
            p.turn("tongA", 0, has ? -14 : 12, 0).turn("tongB", 0, has ? 14 : -12, 0);
            if (has) {
               float glow = 1 + 0.03F * sin(t * 1.7F);
               p.mode("cast", 0).size("cast", glow, glow, glow);
            }
         }
         default -> {
         }
      }
      p.move("body", 0, bob, 0).turn("body", lean, turn, 1.2F * sin(age * 0.05F));
      p.turn("armR", armR, 0, outR).turn("foreR", foreR, 0, 0).turn("hammer", wrist, 0, 0);
      p.turn("armL", armL, 0, -outL).turn("foreL", foreL, 0, 0);
      p.turn("skirt", -lean * 0.8F - 10 * walk + 4 * sin(step * 2.5F) * walk, 0, 2 * breathe);
      p.turn("lamp", -lean * 0.35F, 0, 3 * sin(step * 1.25F) * walk);
      float flare = act == Floor03Mob.Journeyman.HAMMER ? hold(t, 0, 6, 15, 22) : 0;
      float f = 1 + 0.07F * sin(age * 0.7F) + 0.24F * flare;
      p.size("flame", 0.94F + 0.1F * flare, f * 0.94F, 0.94F + 0.1F * flare);
      p.mode("flame", wake < 0.3F || wake < 0.9F && flicker(age * 3) || cracked && flicker(age) ? 1 : 0);
   }

   // ---------------------------------------------------------------- the Walking Press

   static void press(DeepArt.Pose p, float age, int act, float t, float walk, float step, float dying, boolean cracked, boolean shut, boolean holds) {
      if (cracked) {
         p.hide("plate");
      }
      if (dying > 0.0F) {
         // the wheel runs away; the legs go one by one; the crown comes down on its own ram
         float run = Math.min(dying, 0.72F), down = 0;
         p.turn("wheel", 4200 * run * run, 0, 0);
         p.move("body", 0.02F * sin(age * 2.7F) * (1 - ramp(dying, 0.7F, 0.8F)), 0, 0.02F * sin(age * 3.1F) * (1 - ramp(dying, 0.7F, 0.8F)));
         float roll = 0, pitch = 0;
         for (int q = 0; q < 4; q++) {
            float g = ramp(dying, 0.22F + q * 0.11F, 0.36F + q * 0.11F);
            float sx = q < 2 ? -1 : 1, sz = q % 2 == 0 ? 1 : -1;
            float flat = ramp(dying, 0.70F, 0.82F);
            p.turn("leg" + q, -sz * 6 * g, 0, sx * (42 * g + 38 * flat)).turn("shin" + q, sz * 8 * g, 0, -sx * (76 * g - 14 * flat));
            roll += sx * -3.2F * g * (1 - ramp(dying, 0.7F, 0.84F));
            pitch += sz * 3.2F * g * (1 - ramp(dying, 0.7F, 0.84F));
            down += 0.16F * g;
         }
         float last = ramp(dying, 0.70F, 0.82F);
         down += 0.82F * last * last;
         p.move("body", 0, -down, 0).turn("body", pitch, 0, roll + 4 * last);
         // the ram stands on the floor already: the crown sinks round it
         p.move("ram", 0, -Math.min(1.12F, 1.12F * ramp(dying, 0.1F, 0.3F)) + Math.max(0, down - 0.02F), 0);
         p.mode("white", 1).mode("red", dying > 0.8F || flicker(age * 4) ? 1 : 0);
         return;
      }
      float wake = up(act, t, 8, 36), breathe = sin(age * 0.07F), bob = 0.015F * breathe * wake, lean = 0, ram = 0, wheel = age * 5 * wake;
      boolean red = false;
      float down = 0;
      float[] legs = new float[16];
      if (act == FloorMob.WAKE) {
         bob += -0.10F * hold(t, 6, 14, 20, 34) + 0.02F * sin(t * 2.4F) * hold(t, 2, 6, 24, 34);
         wheel = t * t * 0.14F;
         red = t > 4 && (t < 26 || flicker(age * 2));
         ram = -0.3F * hold(t, 16, 20, 24, 34);
      }
      for (int q = 0; q < 4; q++) {
         // a table walks corner by corner
         float a = step * 1.1F + (q == 0 || q == 3 ? 0 : (float)Math.PI) + (q % 2 == 0 ? 0 : 0.5F);
         float s = sin(a) * walk, up = Math.max(0, Mth.cos(a)) * walk;
         leg(legs, q, -17 * s - 9 * up, 0, 17 * up, 0);
      }
      p.turn("body", 0, 2 * sin(step * 1.1F) * walk, 2.6F * sin(step * 1.1F) * walk);
      if (shut) {
         // legs drawn under it, the ram down: it waits
         down = 0.8F;
         crouch(legs, 0.8F);
      }
      switch (act) {
         case FloorMob.REEL -> {
            float r = ramp(t, 0, 6);
            lean += 6 * r;
            down = 0.94F * r;
            crouch(legs, 1.5F * r);
            p.turn("body", 0, 0, 5 * sin(t * 0.3F) * r);
            wheel = age * 2 + 40 * sin(t * 0.4F);
            red = flicker(age * 2);
         }
         case Floor03Mob.WalkingPress.STAMP -> {
            red = t < Floor03Mob.WalkingPress.LANDS + 2;
            float squat = hold(t, 2, 20, 62, 71), lift = hold(t, 4, 22, 25.5F, 28);
            float hit = ramp(t, 25.5F, 28) * (1 - ramp(t, 62, 71)), stuck = hold(t, 30, 34, 58, 62);
            crouch(legs, 0.8F * squat - 0.4F * lift);
            // up into its crown, then down on the floor
            ram += 0.42F * lift;
            down = hit;
            // it pulls at itself
            crouch(legs, -0.35F * Math.max(0, sin((t - 30) * 0.8F)) * stuck);
            lean += 1.6F * sin((t - 30) * 0.8F) * stuck;
            bob += 0.02F * sin(t * 2.9F) * hold(t, 8, 20, 25, 27);
            wheel = age * 5 + (t < 28 ? t * t * 0.5F : 392);
         }
         case Floor03Mob.WalkingPress.SHUNT -> {
            float brace = hold(t, 0, 16, 20, 23), go = hold(t, 20, 23, 34, 44), stop = hold(t, 33, 36, 40, 50);
            red = t < 34;
            lean += -6 * brace + 9 * go - 5 * stop;
            crouch(legs, 0.7F * brace);
            p.move("body", 0, 0, -0.26F * brace + 0.12F * go);
            for (int q = 0; q < 4; q++) {
               float sz = q % 2 == 0 ? 1 : -1, gait = sin(t * 1.5F + (q == 0 || q == 3 ? 0 : 3.1F)) * go * (1 - stop);
               leg(legs, q, 12 * brace + 26 * gait - sz * 6 * brace, 0, (sz > 0 ? 8 : -14) * brace + 14 * Math.max(0, gait), 0);
            }
            wheel = age * 5 + t * t * 0.9F;
         }
         case Floor03Mob.WalkingPress.CLAMP -> {
            float shuts = Floor03Mob.WalkingPress.CLOSES, falls = Floor03Mob.WalkingPress.CRUSHES, frees = Floor03Mob.WalkingPress.OPENS;
            // rears on its hind legs, forelegs wide; they close, and keep closed only if someone is between them
            float end = holds ? falls + 2 : shuts + 6, raise = hold(t, 1, 17, end, end + 10), grips = hold(t, shuts - 2, shuts + 1, end, end + 8);
            float lift = holds ? hold(t, shuts + 6, falls - 8, falls - 3, falls) : 0, over = holds ? hold(t, falls - 6, falls - 0.5F, frees, frees + 11) : 0;
            float hit = holds ? ramp(t, falls - 3, falls) * (1 - ramp(t, frees, frees + 11)) : 0, strain = holds ? hold(t, shuts + 2, shuts + 5, falls - 5, falls - 2) : 0;
            red = t < end;
            lean += -11 * raise * (1 - over) + 5 * over + 1.2F * sin(t * 1.1F) * strain;
            for (int q = 0; q < 4; q++) {
               float sx = q < 2 ? -1 : 1;
               if (q % 2 == 0) {
                  leg(legs, q, -44 * raise + 1.5F * sin(t * 1.4F) * strain, sx * (22 * raise - 25 * grips), 26 * raise, -sx * (6 * raise + 14 * grips));
               } else {
                  // the hind feet stay where they are when it leans over them
                  leg(legs, q, 10 * raise + 20 * over, sx * 5 * raise, 0, -sx * 5 * raise);
               }
            }
            p.move("body", 0, 0, 0.95F * over);
            ram += 0.42F * lift;
            down = 0.96F * hit;
            wheel = age * 5 + (holds ? 420 * ramp(t, shuts, falls) : 0);
         }
         case Floor03Mob.WalkingPress.HOP -> {
            float jumps = Floor03Mob.WalkingPress.JUMPS, lands = Floor03Mob.WalkingPress.DOWN;
            float squat = hold(t, 1, 15, jumps - 1, jumps + 2), air = hold(t, jumps, jumps + 3, lands - 3, lands), slam = hold(t, lands - 0.5F, lands + 2, lands + 5, lands + 18);
            red = t < lands;
            lean += -5 * squat + 7 * air + 3 * slam;
            crouch(legs, 1.25F * squat + 1.45F * slam);
            for (int q = 0; q < 4; q++) {
               // in the air the feet hang back, each its own way
               float sz = q % 2 == 0 ? 1 : -1;
               leg(legs, q, (14 + 5 * sin(t * 0.9F + q)) * air, 0, (16 - 6 * sz) * air, 0);
            }
            ram += 0.34F * squat + 0.2F * air - 0.12F * slam;
            p.turn("body", 0, 0, 3.5F * sin((t - lands) * 0.9F) * hold(t, lands, lands + 1, lands + 3, lands + 16));
            bob += 0.015F * sin(t * 2.8F) * squat;
            wheel = age * 5 + t * t * 0.4F;
         }
         default -> {
         }
      }
      // the body hangs as high as its longest leg lets it: no foot goes through the floor
      float high = 0;
      for (int q = 0; q < 4; q++) {
         float sx = q < 2 ? -1 : 1, sz = q % 2 == 0 ? 1 : -1;
         leg(legs, q, -lean, 0, 0, 0);
         p.turn("leg" + q, legs[q * 4], 0, legs[q * 4 + 1]).turn("shin" + q, legs[q * 4 + 2], 0, legs[q * 4 + 3]);
         float[] foot = turned(-sx, -23, -sz * 1.4F, legs[q * 4 + 2], legs[q * 4 + 3]);
         foot = turned(foot[0] + sx * 2.4F, foot[1] - 19, foot[2] + sz * 3, legs[q * 4] + lean, legs[q * 4 + 1]);
         high = Math.max(high, -foot[1] + sz * 13.4F * sin(lean * Mth.DEG_TO_RAD));
      }
      bob += (high - 42) / 16;
      p.move("body", 0, bob, 0).turn("body", lean, 0, 0);
      p.move("ram", 0, ram - (1.13F + bob) * down, 0);
      p.turn("wheel", wheel, 0, 0);
      boolean dark = wake < 0.1F && act == FloorMob.SLEEP || cracked && flicker(age);
      p.mode("red", red && !dark ? 0 : 1).mode("white", !red && !dark && act != FloorMob.SLEEP ? 0 : 1);
   }

   private static void leg(float[] legs, int q, float x, float z, float shinX, float shinZ) {
      legs[q * 4] += x;
      legs[q * 4 + 1] += z;
      legs[q * 4 + 2] += shinX;
      legs[q * 4 + 3] += shinZ;
   }

   /** A direction as a bone turned so many degrees about x and z has it. */
   private static float[] turned(float x, float y, float z, float about, float roll) {
      float a = about * Mth.DEG_TO_RAD, r = roll * Mth.DEG_TO_RAD;
      float px = x * Mth.cos(r) - y * Mth.sin(r), py = x * Mth.sin(r) + y * Mth.cos(r);
      return new float[] {px, py * Mth.cos(a) - z * Mth.sin(a), py * Mth.sin(a) + z * Mth.cos(a)};
   }

   /** All four knees give outward by a share. */
   private static void crouch(float[] legs, float k) {
      for (int q = 0; q < 4; q++) {
         float sx = q < 2 ? -1 : 1, sz = q % 2 == 0 ? 1 : -1;
         leg(legs, q, -sz * 8 * k, sx * 24 * k, sz * 12 * k, -sx * 34 * k);
      }
   }

   // ---------------------------------------------------------------- a rivet

   static void rivet(DeepArt.Pose p, int state, float since) {
      int flies = state & 255;
      float far = (state >> 8) / 4.0F, t = since / Math.max(1, flies);
      if (t < 1.0F) {
         p.hide("spot");
         // its thrower stands behind it (-z); it comes in a high arc
         float high = 1.5F * (1 - t) + 4 * t * (1 - t) * (2.4F + far * 0.16F);
         p.move("rivet", 0, high, -far * (1 - t)).turn("rivet", since * 41, 0, 0);
         return;
      }
      float lies = since - flies, cool = 1 - ramp(lies, 38, 62);
      p.turn("rivet", 82, 20, 0).move("rivet", 0, 0.03F, 0);
      p.size("spot", cool * (1 + 0.05F * sin(lies * 0.9F)), 1, cool * (1 + 0.05F * sin(lies * 0.7F)));
      p.mode("rivet", lies > 58 ? 1 : 0);
      if (cool <= 0.02F) {
         p.hide("spot");
      }
   }

   // ================================================================ the hall

   /** What the arm that is alive does, from where, and to whom. */
   record Grip(int act, float since, double x, boolean holds, Vec3 to) {
   }

   private float up;

   private void hall(FloorProp prop, DeepArt.Pose p, float partial, float age, int state, float since) {
      if (this.hum == null || this.hum.isStopped()) {
         this.hum = new Hum();
         Minecraft.getInstance().getSoundManager().play(this.hum);
      }
      double clock = Floor03Belts.hall() == prop ? Floor03Belts.shown(partial) : Floor03Belts.clock(state, since);
      int mode = Floor03Belts.mode(state);
      if (mode != Floor03Belts.OVER) {
         // (once won, what was raised is let down from there)
         this.up = mode == Floor03Belts.HALT ? ramp(since, 100, 134) : Floor03Belts.raised(state) ? 1.0F : 0.0F;
      }
      Grip grip = null;
      FloorProp arm = Floor03Belts.grip();
      if (arm != null) {
         Vec3 at = arm.getPosition(partial);
         Vec3 from = at.add(0.0, 0.1, 0.0);
         Entity who = (arm.state() & 7) == Floor03Belts.GRAB && arm.state() >> 3 != 0 ? prop.level().getEntity(arm.state() >> 3) : null;
         boolean holds = who != null;
         if (who == null) {
            who = prop.level().getNearestPlayer(at.x, at.y, at.z, 9.0, false);
         }
         Vec3 to = who == null ? new Vec3(0.0, 0.6, 3.0) : who.getPosition(partial).add(0.0, holds ? 1.0 : 1.1, 0.0).subtract(from);
         grip = new Grip(arm.state() & 7, arm.since(partial), at.x - prop.getX(), holds, to);
      }
      hall(p, clock, mode, since, age, this.up, grip);
   }

   static void hall(DeepArt.Pose p, double clock, int mode, float since, float age, float up, Grip grip) {
      boolean live = mode == Floor03Belts.RUN;
      float turned = (float)(clock * 5.0 % 360.0);
      for (int b = 0; b < 3; b++) {
         int way = Floor03Belts.WAY[b];
         float phase = (float)Floor03Belts.phase(b, clock), load = (float)Floor03Belts.load(b, clock);
         float slide = load - (float)Math.floor(load + 1.0E-4);
         for (int i = 0; i < 6; i++) {
            p.move("s" + b + "_" + i, slide * way, 0, 0);
         }
         int near = -1;
         double least = 2.0;
         for (int k = 0; k < LOADS[b]; k++) {
            p.move("l" + b + "_" + k, load * way, 0, 0);
            double x = (k * 8 - 56) * way + load * way;
            if (b == 2 && grip != null && Math.abs(x - grip.x) < least) {
               least = Math.abs(x - grip.x);
               near = k;
            }
         }
         if (b == 2) {
            for (int k = 0; k < LOADS[2]; k++) {
               if (k == near) {
                  arm(p, "l2_" + k, grip);
               } else {
                  // they shake a little while they are carried
                  float o = k * 1.9F, go = live && phase > 10 && phase < 74 ? 1 : 0;
                  p.turn("l2_" + k + "h", 0, 0, 1.5F * sin(age * 0.8F + o) * go);
                  for (int f = 0; f < 4; f++) {
                     finger(p, "l2_" + k, f, 6 + 5 * sin(o * 3 + f * 2));
                  }
               }
            }
         }
         for (int i = 0; i < Floor03Belts.PRESSES[b].length; i++) {
            String n = "p" + b + i;
            float head = (float)Floor03Belts.head(phase), shiver = 0;
            if (!live) {
               // everything stands: the heads go up and stay
               head = Math.max(head, ramp(since, 0, 24));
            } else if (since < 40 && phase < Floor03Belts.LIFTED) {
               head = 1;
            }
            boolean warned = live && (phase >= Floor03Belts.WARNS || phase < Floor03Belts.LIFTS && since >= 40);
            if (live && phase > 74 && phase < Floor03Belts.DROPS) {
               shiver = 0.025F * sin(age * 2.9F + i) * ramp(phase, 74, 86);
            }
            p.move(n, shiver, -6.0F * (1 - head), 0);
            p.mode(n + "r", warned ? 0 : 1).mode(n + "w", warned ? 1 : 0);
            p.turn(n + "f", turned, 0, 0);
         }
         for (int part = 0; part < 3; part++) {
            p.turn("sh" + b + part, turned * 2 % 360, 0, 0);
         }
      }
      for (int i = 0; i < 6; i++) {
         // six gears in a row, each against the next
         p.turn("gear" + i, (i % 2 == 0 ? turned : -turned * 7 / 6 + 12), 0, 0);
      }
      for (int i = 0; i < 5; i++) {
         float s = 0.05F * sin(age * 0.06F + i * 1.3F);
         p.turn("curtain" + i, 0, 0, 40 * s);
      }
      stations(p, clock, live ? 1.0F : Math.max(0, 1 - since / 20), age);
      form(p, age, up, mode == Floor03Belts.OVER ? ramp(since, 50, 170) : 0);
   }

   private static void finger(DeepArt.Pose p, String n, int f, float open) {
      p.turn(n + "f" + f, 0, f == 2 ? open : f == 3 ? -open : 0, f == 0 ? -open : f == 1 ? open : 0);
   }

   /** The fifth arm, alive: every angle from where its wrist should be. */
   static void arm(DeepArt.Pose p, String n, Grip g) {
      float t = g.since, k, open, one = 0, spin = 0;
      Vec3 to = g.to;
      double flat = Math.hypot(to.x, to.z);
      Vec3 way = flat < 0.1 ? new Vec3(0, 0, 1) : new Vec3(to.x / flat, 0, to.z / flat);
      // before someone: the open hand, a little short of them
      Vec3 wait = way.scale(Mth.clamp(flat - 1.6, 1.4, 2.6)).add(0, 1.25, 0);
      Vec3 at = wait;
      switch (g.act) {
         case Floor03Belts.STIR -> {
            k = ramp(t, 9, 27);
            open = 0;
            one = 1;
            spin = 40 * sin(t * 0.12F) * k;
         }
         case Floor03Belts.GRAB -> {
            k = 1;
            float shut = ramp(t, 0, 3);
            open = 62 * (1 - shut) + (g.holds ? 16 : -4) * shut;
            if (g.holds) {
               // tries them left, then right, as one tries a tool in its socket
               double s = Math.sin(t * 0.24) * 0.35 * ramp(t, 4, 9);
               at = way.scale(Mth.clamp(flat - 0.75, 1.2, 3.4)).add(-way.z * s, Mth.clamp(to.y, 0.2, 2.0), way.x * s);
               spin = 70 * (float)Math.sin(t * 0.24) * ramp(t, 4, 9);
            } else {
               at = way.scale(3.1).add(0, -0.25 + 0.9 * (1 - ramp(t, 0, 4)), 0);
            }
         }
         case Floor03Belts.LETGO -> {
            open = 62 * hold(t, 0, 4, 12, 20) + 8;
            k = 1 - ramp(t, 8, 22);
            spin = 0;
         }
         case Floor03Belts.POINT -> {
            // up on its elbow, and north
            k = ramp(t, 0, 13);
            float reach = ramp(t, 9, 16);
            at = new Vec3(0.25, 2.2 + 0.9 * reach, -1.3 - 1.4 * reach);
            open = -3;
            spin = 4 * sin(t * 1.7F) * reach;
         }
         default -> {
            float fall = Math.min(1, t / 7);
            k = 1 - fall * fall;
            at = new Vec3(0.25, 3.1, -2.7);
            open = 9;
         }
      }
      double dist = Mth.clamp(at.length(), 0.5, UPPER + FORE - 0.03), rise = Math.asin(Mth.clamp(at.y / Math.max(0.01, at.length()), -1, 1));
      double a = Math.acos(Mth.clamp((UPPER * UPPER + dist * dist - FORE * FORE) / (2 * UPPER * dist), -1, 1));
      double e = Math.PI - Math.acos(Mth.clamp((UPPER * UPPER + FORE * FORE - dist * dist) / (2 * UPPER * FORE), -1, 1));
      float yaw = (float)Math.toDegrees(Math.atan2(at.z, -at.x)), lift = (float)Math.toDegrees(rise + a), bend = (float)Math.toDegrees(e);
      p.turn(n + "a", 0, yaw * k, -lift * k).turn(n + "u", 0, 0, bend * k);
      // the hand lies level, or along the arm when it points
      float level = g.act == Floor03Belts.POINT || g.act == Floor03Belts.LIMP ? -6 : lift - bend;
      p.turn(n + "h", spin, 0, level * k);
      for (int f = 0; f < 4; f++) {
         float o = one > 0 ? 62 * ramp(t, f == 0 ? 0 : 5 + f * 6, f == 0 ? 5 : 9 + f * 6) : open;
         if (g.act == Floor03Belts.POINT) {
            o = f == 0 ? -4 : -26 * ramp(t, 4, 12);
         }
         finger(p, n, f, o);
      }
   }

   private static void stations(DeepArt.Pose p, double clock, float live, float age) {
      float ph = (float)Floor03Belts.phase(2, clock);
      // they work while the belt stands
      float down = ph < 40 ? 1 - ramp(ph, 4, 26) : ramp(ph, 72, 88);
      for (int i = 0; i < 4; i++) {
         float o = i * 1.6F, d = down * live;
         p.turn("st" + i, 1.6F * sin(age * 0.05F + o), (1 - d) * 16 * sin(o + 1), (i % 2 == 0 ? -1 : 1) * (9 - 9 * d));
         p.turn("st" + i + "b", 0, 3 * sin(age * 0.07F + o) * (1 - d), (i % 2 == 0 ? -1 : 1) * (6 - 10 * d));
      }
      p.turn("st0c", 10 * sin(age * 0.09F), 0, 8 * sin(age * 0.07F));
      p.turn("st1blade", 0, 0, (float)(clock * 31 % 360));
      p.turn("st2c", 14 * down * live, 24 * sin(ph * 0.2F) * down * live, 0);
      p.turn("st3c", -10 + 10 * down * live, 0, 0);
   }

   /** The great dummy: its arms sway as if in a draught; they rise to the empty place; at the end they are let down. */
   private static void form(DeepArt.Pose p, float age, float up, float end) {
      float free = 1 - end;
      for (int i = 0; i < 4; i++) {
         float o = i * 2.1F, s = i % 2 == 0 ? 1 : -1, raise = up * free, high = i < 2 ? 1 : 0.8F;
         p.turn("f" + i, 1.5F * sin(age * 0.021F + o) * free, (2 * sin(age * 0.016F + o) - s * 10 * raise) * free, -s * (17 * raise * high) + s * (i < 2 ? 74 : 38) * end);
         p.turn("f" + i + "b", 2 * sin(age * 0.019F + o + 1) * free, (1.5F * sin(age * 0.024F + o) - s * 34 * raise) * free, s * (i < 2 ? 8 : 26) * end + -s * 6 * raise);
         p.turn("f" + i + "c", 2.5F * sin(age * 0.03F + o) * free + 10 * raise, 0, 2 * sin(age * 0.022F + o) * free);
      }
      p.turn("f1blade", 0, 0, age * 0.8F % 360 * free);
      p.turn("tag", 0, 14 * sin(age * 0.03F), 5 * sin(age * 0.05F));
   }

   // ---------------------------------------------------------------- the hum under everything

   /** Shafts, far off and everywhere; silent when they stand. */
   private static final class Hum extends AbstractTickableSoundInstance {
      Hum() {
         super(SoundEvents.MINECART_INSIDE, SoundSource.AMBIENT, SoundInstance.createUnseededRandom());
         this.looping = true;
         this.delay = 0;
         this.volume = 0.01F;
         this.pitch = 0.5F;
         this.relative = true;
         this.attenuation = Attenuation.NONE;
      }

      @Override
      public boolean canStartSilent() {
         return true;
      }

      @Override
      public void tick() {
         FloorProp hall = Floor03Belts.hall();
         Player player = Minecraft.getInstance().player;
         if (hall == null || player == null || hall.level() != player.level()) {
            this.stop();
            return;
         }
         boolean goes = Floor03Belts.mode(hall.state()) == Floor03Belts.RUN;
         this.volume = Mth.approach(this.volume, goes ? 0.25F : 0.0F, goes ? 0.012F : 0.02F);
         this.pitch = Mth.approach(this.pitch, goes ? 0.55F : 0.5F, 0.004F);
      }
   }
}
