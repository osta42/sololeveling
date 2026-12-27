package com.sololeveling.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.sololeveling.FloorMob;
import com.sololeveling.FloorProp;
import com.sololeveling.GateD2Falls;
import com.sololeveling.GateD2Fetter;
import com.sololeveling.GateD2Gatehand;
import com.sololeveling.GateD2Marl;
import com.sololeveling.GateD2Shapes;
import com.sololeveling.GateLord;
import net.minecraft.util.Mth;
import org.joml.Vector3f;

/** How The Chained Falls moves and is lit (docs/gates/d2-chained-falls.md): the river on its chains, how it comes down, the water that rises, Marl and what works for it. */
final class GateD2Art extends FloorArt {
   private static final int AIR = 0xFFD9ECEA, LINKS = 38, JETS = 12;
   private double hallX, hallY, hallZ;

   /** Ticks since this chain broke; below 0 while it holds. */
   private static float broken(int chain) {
      int mood = mood();
      float since = moodSince();
      if (mood >= GateD2Falls.ENDS) {
         int from = Math.min(2, mood - GateD2Falls.ENDS);
         return chain < from ? 1000.0F : since - GateD2Falls.LETS - (chain - from) * 5;
      }
      int gone = GateD2Falls.gone(mood);
      return chain < gone - 1 ? 1000.0F : chain == gone - 1 ? since : -1.0F;
   }

   // ---------------------------------------------------------------- the river

   private void hall(DeepArt.Pose p, float age, int arrangement) {
      int mood = mood();
      boolean ends = mood >= GateD2Falls.ENDS;
      float since = moodSince(), end = ends ? since : -1.0F;
      int holds = 0;
      while (holds < 3 && broken(holds) >= 0.0F) {
         holds++;
      }
      for (int c = 0; c < 3; c++) {
         this.chain(p, c, broken(c), age);
         this.belly(p, c, broken(c), age);
      }
      if (holds >= 3) {
         p.hide("hem");
      } else {
         float comes = holds == 0 ? 1.0F : ramp(broken(holds - 1), 4, 16);
         p.move("hem", 0, (float)(GateD2Falls.CHAINS[holds][1] - GateD2Falls.CHAINS[0][1]), (float)(GateD2Falls.CHAINS[holds][0] - GateD2Falls.CHAINS[0][0])).size("hem", 1, comes * (1 + 0.05F * sin(age * 0.07F)) + 0.01F, 1);
      }
      this.flood(p, age, GateD2Falls.water(mood, since), end);
      this.falls(p, age, end);
      float opens = ramp(end, GateD2Falls.OPENS, GateD2Falls.OPENS + 46);
      p.turn("leafL", 0, -80 * opens, 0).turn("leafR", 0, 80 * opens, 0);
      if (arrangement == 0) {
         p.hide("wheel");
      } else {
         float goes = Math.max(0.0F, end - GateD2Falls.CRASH - 30);
         p.turn("wheel", 2.2F * goes * ramp(goes, 0, 60) + 0.8F * sin(age * 0.03F), 0, 0);
      }
      p.turn("drum", mood == 0 ? -age * 5 : 0, 0, 0);
   }

   private void chain(DeepArt.Pose p, int c, float t, float age) {
      for (int d = -1; d <= 1; d += 2) {
         String side = d < 0 ? "L" : "R";
         for (int i = 0; i < 6; i++) {
            if (t < 0) {
               p.turn("c" + c + side + i, 0.5F * sin(age * 0.06F + i + c), 0, 0.12F * sin(age * 0.09F + i * 1.3F + c));
               continue;
            }
            // it swings down about the wall, lashes once, and hangs
            float falls = (float)GateD2Falls.smooth(t / (9.0 + i * 2.0)), lash = (float)Math.exp(-t * 0.035F) * sin(t * 0.21F - i * 0.7F) * falls;
            p.turn("c" + c + side + i, 9 * lash + (i == 0 ? 2.0F : 0.3F) * sin(age * 0.04F + c), 0, d * ((i == 0 ? 72 : i < 3 ? 6 : 1) * falls + 7 * lash));
         }
      }
   }

   private void belly(DeepArt.Pose p, int b, float t, float age) {
      int rows = GateD2Shapes.ROWS;
      double ground = GateD2Falls.TIER[b] - 0.5;
      for (int i = 0; i < rows; i++) {
         String bone = "b" + b + "r" + i;
         if (t < 0) {
            p.move(bone, 0, 0.10F * sin(age * 0.05F + i * 0.55F + b * 2), 0);
            continue;
         }
         // the lower end goes first
         float late = Math.max(0.0F, t - (rows - 1 - i) * 0.7F), down = 0.055F * late * late;
         if (GateD2Shapes.hung(b, (i + 0.5) / rows, 0)[1] - down < ground) {
            p.hide(bone);
         } else {
            p.move(bone, 0, -down, 0.05F * late).turn(bone, 1.2F * late * sin(i * 2.1F), 0, 0.5F * late * sin(i * 1.3F)).size(bone, 1 + 0.012F * late, 1, 1 + 0.02F * late);
         }
      }
      for (int i = 0; i < GateD2Shapes.FISH; i++) {
         String bone = "b" + b + "f" + i;
         if (t > 5) {
            p.hide(bone);
            continue;
         }
         // round and round, just under the skin of it
         float a = age * (0.014F + 0.003F * i) * (i % 2 == 0 ? 1 : -1) + i * 1.9F + b;
         double x = 9.5 * Math.cos(a) * (0.6 + 0.1 * i), q = 0.5 + 0.34 * Math.sin(a);
         double[] at = GateD2Shapes.hung(b, q, x), next = GateD2Shapes.hung(b, q + 0.02, x);
         float slope = (float)Math.toDegrees(Math.atan2(at[1] - next[1], next[2] - at[2])), way = (float)Math.toDegrees(Math.atan2(-Math.sin(a), 0.9 * Math.cos(a))) * (i % 2 == 0 ? 1 : 1) + (i % 2 == 0 ? 0 : 180);
         p.move(bone, (float)at[0], (float)at[1] - 0.62F, (float)at[2]).turn(bone, slope, way + 7 * sin(age * 0.4F + i), 0);
      }
      for (int i = 0; i < GateD2Shapes.GLINTS; i++) {
         String bone = "b" + b + "g" + i;
         float q = Mth.frac(age * (0.0035F + 0.0008F * (i % 3)) + i * 0.37F);
         if (t >= 0) {
            p.hide(bone);
            continue;
         }
         double x = (i - 3) * 3.9 + 1.4 * Math.sin(age * 0.02 + i);
         double[] at = GateD2Shapes.hung(b, q, x), next = GateD2Shapes.hung(b, q + 0.02, x);
         float f = 0.02F + hold(q, 0.05F, 0.3F, 0.7F, 0.95F);
         p.move(bone, (float)at[0], (float)at[1] - 0.62F, (float)at[2]).turn(bone, (float)Math.toDegrees(Math.atan2(at[1] - next[1], next[2] - at[2])), 0, 0).size(bone, f, f, f);
      }
   }

   private void flood(DeepArt.Pose p, float age, double water, float end) {
      boolean runs = end > GateD2Falls.CRASH + 16;
      float off = ramp(end, GateD2Falls.OPENS + 40, GateD2Falls.RUNS);
      for (int i = 0; i < GateD2Shapes.FLOOD; i++) {
         double z = GateD2Shapes.row(i), ground = z > GateD2Falls.EDGE1 + 2 ? 0 : z > GateD2Falls.EDGE2 + 2 ? 6 : z > GateD2Falls.BACK ? 12 : 10;
         float heave = 0.07F * sin(age * 0.07F + i * 0.8F);
         for (int part = 0; part < 2; part++) {
            String bone = "w" + i + (part == 0 ? "m" : "s");
            // what is left of it at last is a river, with banks
            double high = part == 0 ? Math.max(water, runs ? ground + 0.13 : -9) : water - 0.42 * off;
            if (high < ground + 0.03) {
               p.hide(bone);
            } else {
               p.move(bone, (i % 2 == 0 ? 0.4F : -0.4F) * sin(age * 0.03F + i), (float)high + (high - ground > 0.4 ? heave : 0.2F * heave), 0);
            }
         }
      }
      for (int i = 0; i < 2; i++) {
         if (!runs || water > GateD2Falls.TIER[i + 1] - 0.4) {
            p.hide("step" + i);
         } else {
            p.size("step" + i, 0.54F, 1 + 0.02F * sin(age * 0.5F + i), 1 + 0.05F * sin(age * 0.37F + i * 2));
         }
      }
   }

   private void falls(DeepArt.Pose p, float age, float end) {
      float front = (end - GateD2Falls.COMES) / (GateD2Falls.CRASH - GateD2Falls.COMES);
      front = front <= 0 ? 0 : Math.min(1, front * front);
      int pieces = GateD2Shapes.FALL;
      for (int i = 0; i < pieces; i++) {
         float shown = Math.clamp(front * pieces - i, 0.0F, 1.0F);
         if (shown <= 0) {
            p.hide("f" + i);
         } else {
            p.size("f" + i, 1, shown, 1 + 0.12F * sin(age * 0.45F - i * 1.7F));
         }
      }
      double top = GateD2Falls.LIP, foot = 11.0, high = top - foot;
      for (int i = 0; i < GateD2Shapes.STREAKS; i++) {
         float q = Mth.frac(age * (0.026F + 0.004F * (i % 4)) + i * 0.618F);
         q = 0.35F * q + 0.65F * q * q;
         if (front <= 0 || q > front) {
            p.hide("s" + i);
         } else {
            p.move("s" + i, -13.6F + 27.2F * Mth.frac(i * 0.381F + 0.13F), (float)(top - 1 - q * (high - 2)), (float)(GateD2Falls.CLIFF + 1.6 + 1.7 * Math.sqrt(q) + 0.55));
         }
      }
      float lands = end - GateD2Falls.CRASH, much = lands < 0 ? 0 : 1 + 2.4F * (float)Math.exp(-lands * 0.05F) * ramp(lands, 0, 6);
      for (int i = 0; i < 12; i++) {
         if (much <= 0) {
            p.hide("p" + i);
            continue;
         }
         float beat = Mth.frac(age * 0.05F + i * 0.43F), s = much * (0.55F + 0.9F * beat);
         p.move("p" + i, -13.5F + 27.0F * i / 11, 11.0F + 0.5F * beat, (float)GateD2Falls.CLIFF + 4.4F + 1.4F * beat).size("p" + i, s, s * (1.15F - 0.5F * beat), s).turn("p" + i, 0, i * 47, 0);
      }
      float bow = ramp(end, GateD2Falls.OPENS + 30, GateD2Falls.OPENS + 100);
      if (bow <= 0) {
         p.hide("bow");
      } else {
         p.size("bow", 1, bow, 1);
      }
   }

   // ---------------------------------------------------------------- things

   @Override
   void pose(FloorProp prop, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int state, float since) {
      switch (shape) {
         case "hall" -> {
            this.hallX = prop.getX();
            this.hallY = prop.getY();
            this.hallZ = prop.getZ();
            this.hall(p, age, state);
         }
         case "bollard" -> this.bollard(prop, p, age, state, since);
         case "ring" -> {
            float wide = state % 1000 / 10.0F, ticks = Math.max(1, state / 1000), f = Math.clamp(since / ticks, 0.04F, 1.0F);
            if (DeepBake.shadowPass()) {
               p.hide("ring").hide("ringg");
            }
            p.size("ring", wide, 1, wide).turn("ring", 0, age * 2, 0).size("ringg", wide * f, 1.2F, wide * f);
         }
         case "drop" -> {
            float ticks = Math.max(1, state), q = since / ticks;
            if (q < 1) {
               float left = 1 - q * q;
               p.move("drop", 0, 26 * left, 0).turn("drop", 0, since * 9, 0).size("drop", 0.8F, 1.3F, 0.8F);
               if (q < 0.25F) {
                  p.hide("drop");
               }
            } else {
               float out = (since - ticks) / 6;
               p.size("drop", 1.2F + 1.4F * out, Math.max(0.02F, 0.6F * (1 - out)), 1.2F + 1.4F * out);
            }
         }
         case "boat" -> this.boat(prop, p, age, state, since);
         case "bird" -> {
            // up, once round, and away over the rim
            float up = ramp(since, 0, 26), a = since * 0.055F, r = 5 * up, beat = 62 * sin(since * 1.5F);
            p.move("bird", r * Mth.sin(a), 0.16F * since * up, r * Mth.cos(a) - 5 * up + 0.02F * Math.max(0, since - 60)).turn("bird", -24 * up, a * Mth.RAD_TO_DEG + 90, 14 * up);
            p.turn("wingL", 0, 0, (64 + beat) * up).turn("wingR", 0, 0, -(64 + beat) * up);
            if (since > 170) {
               p.hide("bird");
            }
         }
         case "marl" -> {
            this.quiet(p);
            this.marl(null, p, age, FloorMob.SLEEP, 0, 0, 0, 0);
         }
         default -> {
         }
      }
   }

   private void bollard(FloorProp prop, DeepArt.Pose p, float age, int state, float since) {
      double x = prop.getX() - this.hallX, y = prop.getY() - this.hallY, z = prop.getZ() - this.hallZ;
      int tier = Math.clamp((int)Math.round(y / 6), 0, 2);
      double up = GateD2Falls.CHAINS[tier][1] + GateD2Falls.lifts(x) - y - 1.4, on = GateD2Falls.CHAINS[tier][0] - z, far = Math.hypot(up, on);
      float gone = broken(tier);
      if (Math.abs(x) > 60 || Math.abs(z) > 60 || gone > 16) {
         p.hide("tether");
      } else {
         p.turn("tether", (float)Math.toDegrees(Math.atan2(on, up)) + 0.4F * sin(age * 0.08F + (float)x), 0, 0).size("tether", 1, (float)(far / 26.2) * (1 - 0.96F * ramp(gone, 0, 15)), 1);
      }
      float side = x > 0 ? 1 : -1, hit = (float)Math.exp(-since * 0.12F) * sin(since * 1.6F);
      switch (state) {
         case 1 -> p.turn("wraps", 0, 40 * ramp(since, 0, 14), 0).move("wraps", 0, -0.42F * ramp(since, 0, 14), 0);
         case 2 -> p.turn("post", 0, 0, side * (13 * ramp(since, 0, 3) + 6 * hit));
         case 3 -> p.turn("post", 0, 0, side * (76 * ramp(since, 0, 9) + 5 * hit)).move("wraps", 0, -0.42F * ramp(since, 0, 14), 0);
         default -> {
         }
      }
   }

   /** It waits in the dry; in the end it sails, out through the gates. */
   private void boat(FloorProp prop, DeepArt.Pose p, float age, int state, float since) {
      double x = prop.getX() - this.hallX, z = prop.getZ() - this.hallZ;
      float bob = state == 1 ? hold(since, 0, 6, 30, 60) : 0;
      if (Math.abs(x) > 60 || Math.abs(z) > 60) {
         p.turn("boat", 0, 0, 8);
         return;
      }
      double water = GateD2Falls.water(mood(), moodSince());
      float swims = water > 0 ? 1 : 0;
      p.turn("boat", 0, 0, 9 * (1 - swims));
      if (mood() >= GateD2Falls.ENDS && moodSince() > GateD2Falls.OPENS) {
         float q = ramp(moodSince(), GateD2Falls.OPENS + 20, GateD2Falls.ENDING - 6), side = x > 0 ? 1 : -1, yaw = prop.getYRot() * Mth.DEG_TO_RAD;
         // out of the culvert, then with the river: turned back by how the thing itself is turned
         double tx = -side * (Math.abs(x) - 3) * ramp(q, 0, 0.55F), tz = 30 * Math.pow(q, 1.6), c = Math.cos(yaw), s = Math.sin(yaw);
         p.move("boat", (float)(tx * c + tz * s), (float)water, (float)(-tx * s + tz * c)).turn("boat", 5 * sin(age * 0.11F), -side * 80 * (1 - ramp(q, 0.3F, 0.7F)) + prop.getYRot(), 6 * sin(age * 0.09F));
      } else {
         p.move("boat", 0, (float)Math.clamp(water, 0.0, 2.2) + 0.04F * swims * sin(age * 0.1F) + 0.12F * bob * Math.abs(sin(since * 0.4F)), 0).turn("boat", 4 * swims * sin(age * 0.09F), 10 * bob * sin(since * 0.3F), 0);
      }
   }

   // ---------------------------------------------------------------- creatures

   @Override
   void pose(FloorMob mob, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int act, float t, float walk, float step, float dying) {
      boolean told = dying == 0.0F && !DeepBake.shadowPass();
      switch (shape) {
         case "marl" -> {
            this.quiet(p);
            this.marl(mob instanceof GateD2Marl marl ? marl : null, p, age, act, t, walk, step, dying);
            if (told) {
               this.warns(mob, p, age, act, t);
            }
         }
         case "fetter" -> {
            lane(p, "wlane", 2, GateD2Fetter.FAR, age, told && act == GateD2Fetter.LEAP && t < GateD2Fetter.COILS);
            round(p, "wring", t / GateD2Fetter.SNAPS, told && act == GateD2Fetter.SNAP && t < GateD2Fetter.SNAPS);
            this.fetter(mob, p, age, act, t, walk, step, dying);
         }
         default -> {
            lane(p, "wshove", 2, GateD2Gatehand.RUNS + 0.9, age, told && act == GateD2Gatehand.SHOVE && t < GateD2Gatehand.SETS);
            lane(p, "whook", 2, GateD2Gatehand.POLE, age, told && act == GateD2Gatehand.HOOK && t < GateD2Gatehand.REACHES);
            this.gatehand(mob, p, age, act, t, walk, step, dying);
         }
      }
   }

   private static void lane(DeepArt.Pose p, String bone, int arrows, double length, float age, boolean seen) {
      if (!seen) {
         p.hide(bone);
      } else {
         p.size(bone, 1, 1, (float)length);
      }
      for (int i = 0; i < arrows; i++) {
         if (seen) {
            p.move(bone + i, 0, 0, 0.6F + (float)(length - 1.2) * Mth.frac(age * 0.045F + i / (float)arrows));
         } else {
            p.hide(bone + i);
         }
      }
   }

   /** A round, or a part of one, that fills up. */
   private static void round(DeepArt.Pose p, String bone, float f, boolean seen) {
      if (!seen) {
         p.hide(bone).hide(bone + "g");
      } else {
         float g = Math.clamp(f, 0.06F, 1.0F);
         p.size(bone + "g", g, 1.15F, g);
      }
   }

   private void quiet(DeepArt.Pose p) {
      p.hide("thrown");
      for (int i = 0; i < LINKS; i++) {
         p.hide("l" + i);
      }
      for (int i = 0; i < JETS; i++) {
         p.hide("j" + i);
      }
      lane(p, "wlane", 4, 1, 0, false);
      round(p, "wkey", 0, false);
      round(p, "wjet", 0, false);
      round(p, "wwhirl", 0, false);
   }

   private static void show(DeepArt.Pose p, String bone) {
      p.mode(bone, 0);
   }

   private void warns(FloorMob mob, DeepArt.Pose p, float age, int act, float t) {
      switch (act) {
         case GateD2Marl.ANCHOR -> {
            if (t < GateD2Marl.THROWS + GateD2Marl.OUT) {
               show(p, "wlane");
               for (int i = 0; i < 4; i++) {
                  show(p, "wlane" + i);
               }
               double length = mob instanceof GateD2Marl marl ? marl.length() : 0;
               lane(p, "wlane", 4, length < 1.5 ? GateD2Marl.LONG : length + 0.6, age, true);
            }
         }
         case GateD2Marl.CRANK -> this.fills(p, "wkey", t / GateD2Marl.STRIKES);
         case GateD2Marl.SLUICE -> this.fills(p, "wjet", t < GateD2Marl.OPENS ? t / GateD2Marl.OPENS : t < GateD2Marl.SHUTS ? 0.999F : 1);
         case GateD2Marl.WHIRL -> this.fills(p, "wwhirl", t < GateD2Marl.SPINS ? t / GateD2Marl.SPINS : t < GateD2Marl.SPINS + GateD2Marl.TURNS ? 0.999F : 1);
         default -> {
         }
      }
   }

   private void fills(DeepArt.Pose p, String bone, float f) {
      if (f < 1) {
         show(p, bone);
         show(p, bone + "g");
         round(p, bone, f, true);
      }
   }

   /** The anchor at the end of its chain: how far out, how high its ring, in which direction (degrees to its left), how far tipped. */
   private void chained(DeepArt.Pose p, double far, double high, float yaw, float tip, float sag, double fromY, double fromZ) {
      show(p, "thrown");
      double a = Math.toRadians(yaw), sx = Math.sin(a), cz = Math.cos(a);
      double ring = Math.max(0.4, far - 1.45);
      p.move("thrown", (float)(sx * ring), (float)high, (float)(cz * ring)).turn("thrown", -90 + tip, yaw, 0);
      double dz = ring - fromZ, dy = high - fromY, length = Math.max(0.3, Math.hypot(dz, dy));
      int links = Math.clamp((int)Math.ceil(length / 0.46), 1, LINKS);
      for (int i = 0; i < links; i++) {
         double f = (i + 0.5) / links, z = fromZ + dz * f, y = fromY + dy * f - sag * 4 * f * (1 - f);
         String bone = "l" + i;
         show(p, bone);
         p.move(bone, (float)(sx * z), (float)Math.max(0.12, y), (float)(cz * z)).turn(bone, (float)-Math.toDegrees(Math.atan2(dy - sag * 4 * (1 - 2 * f), dz)), yaw, 0);
      }
   }

   private void marl(GateD2Marl mob, DeepArt.Pose p, float age, int act, float t, float walk, float step, float dying) {
      float slow = sin(age * 0.06F), sway = sin(step * 6.2832F) * walk, bow = 0, turn = 0, roll = 3 * sway, low = 0.02F * slow, open = 0, drum = 0, wind = 1;
      float aLx = 4 * slow + 16 * sway, aLz = 0, aLy = 0, fL = -8, aRx = -4 * slow - 10 * sway, aRz = 0, aRy = 0, fR = -6, key = 0, keyZ = 0, look = 3 * sin(age * 0.031F), nod = 0;
      float legL = -26 * sway, legR = 26 * sway;
      low += 0.06F * Math.abs(sway);
      if (dying > 0) {
         // it sits down, all of it, and the gate of its head goes up for good
         float sits = ramp(dying, 0.05F, 0.35F), last = ramp(dying, 0.45F, 0.7F);
         low = -0.82F * sits;
         legL = legR = -78 * sits;
         bow = 10 * sits + 8 * last;
         nod = 14 * last;
         aLx = aRx = -34 * sits + 14 * last;
         aLz = 12 * sits;
         aRz = -12 * sits;
         open = 0.35F * last;
         key = 74 * ramp(dying, 0.2F, 0.45F);
         p.hide("bird").turn("hat", 10 * last, 0, 0).move("hat", 0, 0, 0.08F * last);
      }
      switch (dying > 0 ? FloorMob.REST : act) {
         case FloorMob.SLEEP -> {
            // it turns the winch, as it was told to
            float a = age * 0.0873F;
            bow = 14 + 5 * Mth.cos(a);
            aLx = -58 + 17 * Mth.cos(a);
            aRx = -58 + 17 * Mth.cos(a);
            fL = fR = -26 + 15 * sin(a);
            aLz = 10;
            aRz = -10;
            nod = 6;
            p.hide("key").hide("anchor");
         }
         case FloorMob.WAKE -> {
            float up = ramp(t, 2, 12), jumps = hold(t, GateD2Marl.LEAPS - 6, GateD2Marl.LEAPS - 1, GateD2Marl.LEAPS, GateD2Marl.LEAPS + 5), air = hold(t, GateD2Marl.LEAPS, GateD2Marl.LEAPS + 5, GateD2Marl.DOWN - 5, GateD2Marl.DOWN), lands = hold(t, GateD2Marl.DOWN - 1, GateD2Marl.DOWN + 2, GateD2Marl.DOWN + 6, GateD2Marl.WAKES);
            look = 0;
            bow = 14 * (1 - up) + 24 * jumps - 14 * air + 26 * lands;
            low -= 0.34F * jumps + 0.4F * lands;
            legL = -42 * air - 26 * (jumps + lands);
            legR = 22 * air + 26 * (jumps + lands);
            aLx = -58 * (1 - up) - 120 * air - 30 * lands;
            aRx = -58 * (1 - up) - 110 * air - 30 * lands;
            aLz = 46 * air + 16 * lands;
            aRz = -46 * air - 16 * lands;
            wind = 1 + 6 * air;
            open = 0.6F * hold(t, GateD2Marl.DOWN + 6, GateD2Marl.DOWN + 9, GateD2Marl.WAKES - 8, GateD2Marl.WAKES);
         }
         case GateD2Marl.CRANK -> {
            float back = hold(t, 0, 13, 17, 20), hit = hold(t, 17, 22, 30, 44), flat = Math.min(1, back + hit);
            turn = -66 * back + 78 * hit;
            bow = 8 * back + 14 * hit;
            aRx = -72 * flat;
            aRy = -26 * back + 30 * hit;
            fR = -10 * flat;
            key = 88 * flat + 6 * hit;
            aLx = 24 * back - 20 * hit;
            aLz = 34 * flat;
            legL = -20 * back + 24 * hit;
            legR = 20 * back - 24 * hit;
            low -= 0.16F * flat;
            wind = 1 + 2 * hit;
         }
         case GateD2Marl.ANCHOR -> {
            float whirls = hold(t, 2, 9, GateD2Marl.THROWS - 3, GateD2Marl.THROWS), out = hold(t, GateD2Marl.THROWS - 3, GateD2Marl.THROWS + 1, GateD2Marl.THROWS + GateD2Marl.OUT + 4, GateD2Marl.THROWS + GateD2Marl.OUT + GateD2Marl.STUCK), hauls = hold(t, GateD2Marl.THROWS + GateD2Marl.OUT + 5, GateD2Marl.THROWS + GateD2Marl.OUT + GateD2Marl.STUCK, 50, 58);
            aLx = -156 * whirls - 86 * out - 62 * hauls;
            aLz = 14 * whirls;
            fL = -14 * whirls - 34 * hauls;
            turn = 28 * whirls - 22 * out + 10 * hauls;
            bow = -10 * whirls + 20 * out - 12 * hauls + 3 * hauls * sin(t * 1.1F);
            legL = -24 * out;
            legR = 22 * (out + hauls * 0.6F);
            low -= 0.14F * (out + hauls);
            drum = t < GateD2Marl.THROWS ? -t * t * 0.9F : 40 * t;
            look = 0;
            if (t < GateD2Marl.THROWS) {
               p.turn("anchor", 112 * whirls, 0, 0).turn("foreL", 0, 26 * sin(t * 1.15F) * whirls, 26 * Mth.cos(t * 1.15F) * whirls);
            } else if (t < GateD2Marl.ANCHOR_ENDS - 12) {
               p.hide("anchor");
               double length = mob == null || mob.length() < 1 ? GateD2Marl.LONG : mob.length(), far = GateD2Marl.out(t, length);
               float stuck = hold(t, GateD2Marl.THROWS + GateD2Marl.OUT - 1, GateD2Marl.THROWS + GateD2Marl.OUT, GateD2Marl.THROWS + GateD2Marl.OUT + GateD2Marl.STUCK, GateD2Marl.THROWS + GateD2Marl.OUT + GateD2Marl.STUCK + 3);
               if (far > 1.9) {
                  this.chained(p, far, 1.5 - 0.95 * stuck, 0, 34 * stuck, 0.45F * stuck + 0.1F, 1.9, 1.3);
               }
            }
         }
         case GateD2Marl.SLUICE -> {
            float leans = ramp(t, 3, GateD2Marl.OPENS - 6) * (1 - ramp(t, GateD2Marl.SHUTS + 2, GateD2Marl.SHUTS + 14)), pours = hold(t, GateD2Marl.OPENS - 2, GateD2Marl.OPENS + 1, GateD2Marl.SHUTS - 1, GateD2Marl.SHUTS + 2);
            bow = 25 * leans + 1.5F * pours * sin(t * 1.9F);
            nod = 12 * leans;
            open = 0.12F * hold(t, 2, 6, 12, 16) + pours;
            aLx = 26 * leans;
            aRx = -20 * leans;
            aLz = 34 * leans;
            aRz = -14 * leans;
            legL = -20 * leans;
            legR = 24 * leans;
            low -= 0.16F * leans;
            look = 0;
            this.jet(p, age, t);
         }
         case GateD2Marl.HAUL -> {
            float up = hold(t, 2, 14, GateD2Marl.YANKS - 1, GateD2Marl.YANKS + 3), down = hold(t, GateD2Marl.YANKS, GateD2Marl.YANKS + 4, 38, 52);
            aLx = -168 * up - 40 * down;
            aRx = -150 * up - 30 * down;
            aLz = -10 * up;
            fL = -10 - 50 * down;
            fR = -6 - 40 * down;
            bow = -16 * up + 26 * down;
            low += 0.1F * up - 0.36F * down;
            legL = -24 * down;
            legR = 24 * down;
            nod = -16 * up;
            drum = 14 * t;
         }
         case GateD2Marl.WHIRL -> {
            float turns = (float)GateD2Marl.turned(t), out = ramp(t, 6, GateD2Marl.SPINS) * (1 - ramp(t, GateD2Marl.SPINS + GateD2Marl.TURNS, GateD2Marl.SPINS + GateD2Marl.TURNS + 10));
            aLx = -84 * out;
            aRx = -30 * out;
            aRz = -50 * out;
            bow = -8 * out;
            low -= 0.2F * out;
            turn = -turns;
            look = 0;
            wind = 1 + 7 * hold(t, 14, 24, 50, 66);
            drum = 30 * Math.min(t, GateD2Marl.SPINS);
            legL = -14 * out;
            legR = 14 * out;
            if (out > 0.12F && t < GateD2Marl.WHIRL_ENDS - 12) {
               p.hide("anchor");
               this.chained(p, GateD2Marl.ROUND * out, 0.9, -turns, 0, 0.1F, 1.9, 1.3);
            }
         }
         case GateD2Marl.BOUND -> {
            boolean wet = mob != null && mob.flag(GateD2Marl.DRENCHED);
            float ends = wet ? GateD2Marl.BOUND_WET : GateD2Marl.BOUND_DRY, holds = 1 - ramp(t, ends - 14, ends), strains = holds * (t < GateD2Marl.STRAINS ? ramp(t, 0, 8) : 1), tug = strains * sin(t * (t < GateD2Marl.STRAINS ? 0.9F : 0.42F));
            float splash = wet ? hold(t, GateD2Marl.STRAINS + 24, GateD2Marl.STRAINS + 28, GateD2Marl.STRAINS + 44, GateD2Marl.STRAINS + 70) : 0;
            bow = -20 * strains + 7 * tug + 48 * splash;
            low -= 0.24F * strains + 0.3F * splash;
            aLx = -88 * strains;
            aRx = -78 * strains + 40 * splash;
            aRz = 16 * strains;
            fL = -10 - 14 * tug;
            legL = -34 * strains;
            legR = 18 * strains;
            key = -20 * strains;
            nod = 10 * strains + 16 * splash;
            drum = 5 * tug;
            look = 16 * strains * sin(t * 0.12F);
            double length = mob == null || mob.length() < 1.5 ? 9 : mob.length();
            if (holds > 0.05F) {
               p.hide("anchor");
               this.chained(p, length + 0.4, 1.15, 0, 10 + 3 * tug, 0.12F - 0.06F * tug, 1.75, 1.25);
            }
         }
         case GateD2Marl.CLIMBS -> {
            float winds = hold(t, 0, 7, 11, 14), up = hold(t, 12, 16, GateD2Marl.LANDS - 7, GateD2Marl.LANDS), air = hold(t, 15, 21, GateD2Marl.LANDS - 5, GateD2Marl.LANDS), lands = hold(t, GateD2Marl.LANDS - 1, GateD2Marl.LANDS + 2, GateD2Marl.LANDS + 5, GateD2Marl.CLIMBS_ENDS);
            aLx = -60 * winds - 172 * up - 24 * lands;
            aRx = 20 * air - 24 * lands;
            aRz = -30 * air;
            bow = 14 * winds - 8 * up + 28 * lands;
            low -= 0.3F * winds + 0.42F * lands;
            legL = 26 * air - 24 * lands;
            legR = 40 * air + 24 * lands;
            wind = 1 + 6 * air;
            nod = -14 * up;
            drum = 50 * t;
            if (up > 0.3F) {
               p.hide("anchor");
               // up to one of the river's chains
               for (int i = 0; i < 30; i++) {
                  show(p, "l" + i);
                  p.move("l" + i, 1.1F, 4.2F + i * 0.46F, 0.5F + 0.1F * i).turn("l" + i, -78, 0, 0);
               }
            }
         }
         case GateD2Marl.BREAKS -> {
            float up = hold(t, 2, 12, GateD2Marl.PARTS - 2, GateD2Marl.PARTS + 2), down = hold(t, GateD2Marl.PARTS - 1, GateD2Marl.PARTS + 3, GateD2Marl.PARTS + 10, GateD2Marl.BREAKS_ENDS), tug = up * sin(t * 0.9F);
            aLx = -166 * up - 34 * down;
            aRx = -160 * up - 34 * down;
            aLz = 16 * up;
            aRz = -16 * up;
            fL = fR = -8 - 16 * tug - 30 * down;
            bow = -20 * up + 6 * tug + 34 * down;
            low += 0.08F * up * sin(t * 0.9F) - 0.45F * down;
            legL = -26 * down;
            legR = 26 * down;
            open = 0.8F * up;
            nod = -12 * up;
            drum = -60 * t * up;
         }
         case GateD2Marl.DAZED -> {
            float f = ramp(t, 0, 6) * (1 - ramp(t, 36, GateD2Marl.DAZED_ENDS));
            bow = -18 * hold(t, 0, 3, 6, 12) + 20 * f;
            roll += 7 * f * sin(t * 0.22F);
            look = 24 * f * sin(t * 0.19F);
            nod = 12 * f;
            low -= 0.34F * f;
            aLx = 6 * f;
            aRx = -44 * f;
            aLz = 16 * f;
            key = 28 * f;
            legL = -22 * f;
            legR = 22 * f;
            open = 0.35F * f * (0.6F + 0.4F * sin(t * 0.6F));
         }
         case GateLord.TURN -> {
            float up = hold(t, 2, 14, 22, 26), down = hold(t, 23, 27, 34, 54);
            aLx = -120 * up - 20 * down;
            aRx = -120 * up - 20 * down;
            aLz = 40 * up + 20 * down;
            aRz = -40 * up - 20 * down;
            bow = -20 * up + 26 * down;
            low -= 0.35F * down;
            legL = -24 * down;
            legR = 24 * down;
            open = 0.3F * up + hold(t, 22, 25, 36, 46);
            drum = 30 * t;
         }
         case FloorMob.REEL -> {
            float f = hold(t, 0, 3, 9, 18);
            bow = -18 * f;
            turn = 12 * f;
            aLx = -36 * f;
            aLz = 30 * f;
            aRz = -24 * f;
            legR = 20 * f;
         }
         default -> {
         }
      }
      p.move("hips", 0, low, 0).turn("hips", 0, turn * 0.35F, roll * 0.4F).turn("body", bow, turn * 0.65F, roll * 0.6F).turn("legL", legL, 0, 0).turn("legR", legR, 0, 0);
      if (low < 0) {
         // knees out
         p.turn("legL", 0, 0, -22 * low).turn("legR", 0, 0, 22 * low).move("legL", 0, low * 0.45F, 0).move("legR", 0, low * 0.45F, 0).size("legL", 1, 1 + 0.36F * low, 1).size("legR", 1, 1 + 0.36F * low, 1);
      }
      p.turn("armL", aLx, aLy, aLz).turn("armR", aRx, aRy, aRz).turn("foreL", fL, 0, 0).turn("foreR", fR, 0, 0);
      // key and anchor hang straight, whatever the arm does, unless they are at work
      if (key == 0 && act != GateD2Marl.ANCHOR || act == GateD2Marl.BOUND) {
         p.turn("key", -(aRx + fR + bow) * 0.9F, 0, 0);
      }
      p.turn("key", key, 0, keyZ);
      if (act != GateD2Marl.ANCHOR) {
         p.turn("anchor", -(aLx + fL + bow) + 5 * sin(age * 0.08F), 0, -aLz);
      }
      p.turn("head", nod - bow * 0.35F, look, 0).move("paddle", 0, 0.62F * open, 0).turn("drum", drum + 30 * sway, 0, 0).turn("pinL", open * 360, 0, 0).turn("pinR", open * 360, 0, 0);
      for (int i = 0; i < 5; i++) {
         double a = Math.toRadians((i - 2) * 33);
         float flaps = 2 + 2 * sin(age * 0.09F + i * 0.8F) + 6 * walk + 5 * (wind - 1) + Math.max(0, -bow) * 0.4F, c = (float)Math.cos(a), s = (float)Math.sin(a);
         // away from the body, each its own way
         p.turn("coat" + i, flaps * c, 0, -flaps * s).turn("tail" + i, (flaps * 0.9F + 3 * sin(age * 0.13F + i)) * c, 0, -flaps * 0.9F * s);
      }
      if (dying == 0) {
         float hop = hold(Mth.frac(age / 170) * 170, 60, 63, 64, 67);
         p.move("bird", 0, 0.1F * hop, 0).turn("bird", 0, 50 * sin((float)Math.floor(age / 85) * 2.4F), 0).turn("birdhead", 0, 34 * sin((float)Math.floor(age / 31) * 1.9F), 12 * sin((float)Math.floor(age / 47)));
         p.turn("wingL", 0, 0, 40 * Math.max(hop, Math.min(1, (wind - 1) * 0.2F)) * (1 + sin(age * 1.7F))).turn("wingR", 0, 0, -40 * Math.max(hop, Math.min(1, (wind - 1) * 0.2F)) * (1 + sin(age * 1.7F)));
      }
   }

   /** Out of its head, down to the ground and along it. */
   private void jet(DeepArt.Pose p, float age, float t) {
      if (t < GateD2Marl.OPENS || t > GateD2Marl.SHUTS + 5) {
         return;
      }
      double full = Math.min(GateD2Marl.JET, (t - GateD2Marl.OPENS + 1) * 2.0), from = t > GateD2Marl.SHUTS ? (t - GateD2Marl.SHUTS) * 2.2 : 0;
      for (int i = 0; i < JETS; i++) {
         double d = 1.5 + i * 0.95 + Mth.frac(age * 0.5F) * 0.95 - 0.95 * 0.5;
         if (d > full || d < from) {
            continue;
         }
         double y = d < 6 ? 0.62 + 2.35 * Math.pow(1 - (d - 1.3) / 4.7, 1.6) : 0.62, slope = d < 6 ? Math.toDegrees(Math.atan(2.35 * 1.6 / 4.7 * Math.pow(Math.max(0, 1 - (d - 1.3) / 4.7), 0.6))) : 0;
         float beat = 1 + 0.12F * sin(age * 1.3F + i * 1.9F);
         show(p, "j" + i);
         p.move("j" + i, 0.05F * sin(age + i), (float)y, (float)d).turn("j" + i, (float)slope, 0, age * 17 + i * 40).size("j" + i, beat, beat, 1.05F);
      }
   }

   private void fetter(FloorMob mob, DeepArt.Pose p, float age, int act, float t, float walk, float step, float dying) {
      float id = mob.getId() * 1.9F, wave = sin(step * 6.2832F), gap = 1 - 0.3F * walk * (0.5F + 0.5F * wave), arch = 0.1F + 0.34F * walk * (0.5F + 0.5F * wave) + 0.02F * sin(age * 0.1F + id);
      float open = 32 + 6 * sin(age * 0.11F + id), openB = 24, pitch = 6 * sin(age * 0.07F + id), up = 0.10F * walk * Math.max(0, -wave), pitchB = 0, frontY = 0, backY = 0;
      switch (dying > 0 ? -1 : act) {
         case -1 -> {
            float f = ramp(dying, 0, 0.3F);
            open = openB = 32 + 52 * f;
            arch = 0.1F * (1 - f);
            pitch = 80 * f;
            pitchB = -80 * f;
            gap = 1 + 0.35F * f;
         }
         case FloorMob.SLEEP -> {
            open = openB = 74;
            pitch = 78;
            pitchB = -78;
            arch = -0.12F;
         }
         case FloorMob.WAKE -> {
            float f = ramp(t, 3, 15);
            open = 74 - 42 * f;
            openB = 74 - 50 * f;
            pitch = 78 * (1 - f);
            pitchB = -78 * (1 - f);
            arch = -0.12F + 0.22F * f;
         }
         case GateD2Fetter.LEAP -> {
            float coil = hold(t, 0, 11, GateD2Fetter.COILS - 1, GateD2Fetter.COILS + 1), air = hold(t, GateD2Fetter.COILS - 1, GateD2Fetter.COILS + 3, GateD2Fetter.COILS + GateD2Fetter.FLIES, GateD2Fetter.COILS + GateD2Fetter.FLIES + 3), snap = ramp(t, GateD2Fetter.COILS + GateD2Fetter.FLIES - 1, GateD2Fetter.COILS + GateD2Fetter.FLIES + 1) * (1 - ramp(t, 32, 40));
            gap = 1 - 0.62F * coil + 0.6F * air;
            arch = 0.1F + 0.62F * coil - 0.05F * air;
            pitch = -34 * coil + 34 * air;
            up += 0.26F * coil;
            open = 34 + 34 * Math.max(coil, air) * (1 - snap) - 34 * snap;
         }
         case GateD2Fetter.SNAP -> {
            float back = hold(t, 0, 9, GateD2Fetter.SNAPS - 2, GateD2Fetter.SNAPS), spin = ramp(t, GateD2Fetter.SNAPS - 2, GateD2Fetter.SNAPS + 6);
            p.turn("root", 0, 360 * spin, 0);
            float out = hold(t, GateD2Fetter.SNAPS - 2, GateD2Fetter.SNAPS, GateD2Fetter.SNAPS + 5, GateD2Fetter.SNAPS + 12);
            gap = 1 - 0.4F * back + 1.1F * out;
            up += 0.5F * back + 0.3F * out;
            pitch = -40 * back + 50 * out;
            open = 32 + 36 * back;
         }
         case GateD2Fetter.SHUT -> {
            // one cuff above the other round somebody's shins, the chain about them
            float on = ramp(t, 0, 3) * (1 - ramp(t, GateD2Fetter.KEEPS, GateD2Fetter.KEEPS + 8)), jerk = on * sin(t * 1.9F);
            if (on > 0.5F) {
               p.move("front", 0, 0.34F, -0.94F).turn("front", 90, 0, 6 * jerk).move("back", 0, 0.02F, 0.94F).turn("back", 90, 180, -5 * jerk);
               for (int i = 0; i < 5; i++) {
                  float a = 1.0F + i * 1.05F;
                  p.move("k" + i, 0.5F * Mth.sin(a), 0.06F + 0.03F * i - 0.02F * jerk, 0.5F * Mth.cos(a) - (0.34F - i * 0.17F)).turn("k" + i, 0, a * Mth.RAD_TO_DEG + 90, 0);
               }
               for (String e : new String[]{"front", "back"}) {
                  p.turn(e + "L", 0, 0, 0).turn(e + "R", 0, 0, 0);
               }
               return;
            }
         }
         case GateD2Fetter.UPSET -> {
            float over = ramp(t, 0, 6) * (1 - ramp(t, 34, GateD2Fetter.UPSET_ENDS));
            p.turn("root", 0, 0, 172 * over).move("root", 0, 0.86F * over, 0);
            open = 32 + 26 * over * sin(t * 1.1F);
            openB = 24 + 26 * over * sin(t * 1.1F + 2);
            arch = 0.1F - 0.16F * over;
            pitch = 10 * over * sin(t * 0.8F);
         }
         case FloorMob.REEL -> {
            float f = hold(t, 0, 3, 7, 14);
            pitch = -40 * f;
            gap = 1 - 0.35F * f;
            arch = 0.1F + 0.3F * f;
         }
         default -> {
         }
      }
      float half = 0.52F * gap;
      frontY += up;
      p.move("front", 0, frontY, half - 0.52F).turn("front", pitch, 8 * sin(age * 0.05F + id), 0).move("back", 0, backY, 0.52F - half).turn("back", pitchB, 0, 0);
      p.turn("frontL", 0, 0, -open).turn("frontR", 0, 0, open).turn("backL", 0, 0, -openB).turn("backR", 0, 0, openB);
      for (int i = 0; i < 5; i++) {
         float f = (i + 0.5F) / 5, y = arch * 4 * f * (1 - f) + frontY * (1 - f) + backY * f - 0.1F, z = half * (1 - 2 * f), slope = arch * 4 * (1 - 2 * f) + backY - frontY;
         p.move("k" + i, 0, Math.max(-0.24F, y), z - (0.34F - i * 0.17F)).turn("k" + i, (float)Math.toDegrees(Math.atan2(slope, 2 * half)), 0, 0).size("k" + i, 1, 1, Math.max(0.75F, gap));
      }
   }

   private void gatehand(FloorMob mob, DeepArt.Pose p, float age, int act, float t, float walk, float step, float dying) {
      float id = mob.getId() * 1.3F, sway = sin(step * 6.2832F) * walk, breath = sin(age * 0.08F + id), bow = 4, low = 0.02F * breath, turn = 0, legL = -34 * sway, legR = 34 * sway, aL = 0, aLy = 0, aR = 4 * breath, aRy = 0, doorX = 0, doorY = 0.05F * Math.abs(sway), doorZ = 0, doorTilt = 2 * sway, pole = -4, long_ = 1, brow = 0;
      switch (dying > 0 ? -1 : act) {
         case -1 -> {
            float back = ramp(dying, 0.05F, 0.5F), door = ramp(dying, 0.2F, 0.6F);
            bow = -82 * back;
            low = -0.36F * back;
            legL = legR = -60 * back;
            aL = aR = -50 * back;
            p.turn("door", 82 * back + 88 * door, 0, 0);
            doorY = -0.75F * door;
            doorZ = 0.5F * door;
            pole = -70 * back;
         }
         case FloorMob.SLEEP -> {
            // a post with a door leaning on it
            low = -0.34F;
            bow = 0;
            doorTilt = 0;
            p.turn("door", -8, 0, 0);
            brow = -0.09F;
         }
         case FloorMob.WAKE -> {
            float f = ramp(t, 4, 18);
            low = -0.34F * (1 - f);
            bow = 4 * f - 10 * hold(t, 8, 12, 14, 22);
            brow = -0.09F * (1 - f);
            p.turn("door", -8 * (1 - f), 0, 0);
         }
         case GateD2Gatehand.SHOVE -> {
            float back = hold(t, 0, 13, 16, 19), runs = hold(t, GateD2Gatehand.SETS - 1, GateD2Gatehand.SETS + 2, GateD2Gatehand.SETS + GateD2Gatehand.PUSHES, GateD2Gatehand.SETS + GateD2Gatehand.PUSHES + 5), spent = hold(t, 30, 35, 42, 50);
            bow = 4 - 14 * back + 24 * runs + 26 * spent;
            low = -0.16F * back - 0.1F * runs - 0.16F * spent;
            doorZ = -0.16F * back + 0.3F * runs;
            doorY = 0.06F * back;
            aL = -10 * runs;
            legL = -46 * runs * sin(t * 1.2F) - 20 * back;
            legR = 46 * runs * sin(t * 1.2F) + 20 * back;
            aLy = 46 * spent;
            p.turn("door", -bow * 0.7F, 0, 0);
            doorX = 0.5F * spent;
            brow = -0.03F * back;
         }
         case GateD2Gatehand.HOOK -> {
            float aims = ramp(t, 0, 9) * (1 - ramp(t, 32, GateD2Gatehand.HOOK_ENDS)), out = hold(t, GateD2Gatehand.REACHES - 3, GateD2Gatehand.REACHES, GateD2Gatehand.REACHES + 5, 32);
            pole = 90 * aims - 4 * (1 - aims);
            aR = -16 * aims;
            long_ = 1 + 1.42F * out;
            turn = -16 * aims + 24 * out;
            bow = 4 + 12 * out - 5 * aims;
            aLy = 40 * aims;
            doorX = 0.62F * aims;
            legR = 24 * aims;
            legL = -20 * aims;
            p.turn("door", 0, 44 * aims, 0).move("pole", 0, 0, -0.35F * hold(t, 4, 11, 12, 15));
         }
         case GateD2Gatehand.SITS -> {
            float f = ramp(t, 0, 6) * (1 - ramp(t, 34, GateD2Gatehand.SITS_ENDS));
            bow = 4 - 20 * f + 5 * f * sin(t * 0.4F);
            low = -0.38F * f;
            legL = legR = -74 * f;
            turn = 14 * f * sin(t * 0.25F);
            // the door lies before it
            p.turn("door", 84 * f, 0, 0);
            doorY = -1.0F * f;
            doorZ = 0.7F * f;
            aL = 24 * f;
            aR = 20 * f;
            pole = -20 * f;
            brow = 0.05F * f;
         }
         case FloorMob.REEL -> {
            float f = hold(t, 0, 3, 8, 15);
            bow = 4 - 20 * f;
            aLy = 24 * f;
            legR = 20 * f;
         }
         default -> {
         }
      }
      p.move("body", 0, low, 0).turn("body", bow, turn, 2 * sway).turn("legL", legL, 0, 0).turn("legR", legR, 0, 0).size("legL", 1, 1 + 0.6F * low, 1).size("legR", 1, 1 + 0.6F * low, 1).move("legL", 0, low * 0.4F, 0).move("legR", 0, low * 0.4F, 0);
      p.turn("armL", aL, aLy, 0).turn("armR", aR, aRy, 0).move("door", doorX, doorY, doorZ).turn("door", 0, 0, doorTilt).turn("pole", pole - aR - bow, 0, 0).size("pole", 1, long_, 1).size("tip", 1, 1 / long_, 1);
      p.move("brow", 0, brow + 0.012F * breath, 0).turn("jaw", 4 * breath + (act == GateD2Gatehand.SHOVE || act == GateD2Gatehand.HOOK ? 12 * hold(t, 4, 10, 22, 30) : 0), 0, 0);
   }

   // ---------------------------------------------------------------- the air

   @Override
   void sky(GateSky sky) {
      sky.dome(AIR, AIR, AIR, 0xFFE4F1EC, 0xFFB4DBE8, 0xFF7FBCE0, 0xFF5EA2D2);
      // over the lip of the fall, so that it stands in the river
      sky.disc(152, 58, 2.8, 0xFFFFFBEA, 20, 0x90FFF4D2);
      sky.bank(6, 24, 6.0, 0x66FFFFFF, 0.05, 4);
      sky.bank(30, 38, 4.0, 0x4CFFFFFF, -0.04, 9);
   }

   @Override
   int fog() {
      return AIR & 0xFFFFFF;
   }

   @Override
   float fogNear() {
      return 46.0F;
   }

   @Override
   float fogFar() {
      return 250.0F;
   }

   @Override
   void light(float lit, float sky, Vector3f colours) {
      // shade in a gorge is green and blue; where a lamp stands it is warm
      float up = 0.76F + 0.36F * sky;
      colours.set(0.86F * up + 0.24F * lit, 0.95F * up + 0.13F * lit, 0.93F * up + 0.03F * lit);
   }
}
