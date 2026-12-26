package com.sololeveling.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.sololeveling.Floor04;
import com.sololeveling.FloorMob;
import com.sololeveling.FloorProp;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/** The Kennels alive: the beasts by {@link Floor04Moves}, and here what is iron: shutters, wheel, lamps, falling loads. */
final class Floor04Art extends FloorArt {
   /** Where this floor's middle is, known from its hall: the leashes and the warm air need it. */
   private Vec3 middle;

   Floor04Art() {
   }

   @Override
   void pose(FloorMob mob, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int act, float t, float walk, float step, float dying) {
      switch (shape) {
         case "shorn" -> Floor04Moves.shorn(p, age + mob.getId() * 17, mob.flag(0), act, t, walk, step, dying);
         case "hark" -> {
            boolean down = mob.form() == 2;
            float leash = 1.4F;
            if (this.middle != null) {
               double r = Math.hypot(mob.getX() - this.middle.x, mob.getZ() - this.middle.z), y = net.minecraft.util.Mth.lerp(partial, mob.yo, mob.getY()) - this.middle.y;
               leash = (float)Math.clamp((r > 30 ? 6.7 : 3.75) - y - 1.12, .1, 5.5);
            }
            Floor04Moves.hark(p, age + mob.getId() * 17, !down, leash, mob.flag(0), act, t, walk, step, dying);
         }
         case "yoked" -> Floor04Moves.yoked(p, age, mob.flag(0), mob.flag(1), mob.flag(2), act, t, walk, step, dying);
         default -> {
         }
      }
   }

   @Override
   void pose(FloorProp prop, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int state, float since) {
      switch (shape) {
         case "hall" -> {
            this.middle = prop.position();
            hall(p, age, state, since);
         }
         case "wheel" -> wheel(p, age, state, since);
         case "load" -> load(p, age, state, since);
         case "shutter" -> shutter(p, state, since);
         case "gate" -> {
            float open = state == 0 ? 0 : 86 * ramp(since, 0, 40) + 3 * hold(since, 38, 42, 44, 60) * sin(since * .5F);
            p.turn("leafL", 0, open, 0).turn("leafR", 0, -open, 0);
         }
         case "lever" -> p.turn("handle", state == 0 ? 0 : 88 * ramp(since, 0, 6) - 9 * hold(since, 5, 7, 8, 14), 0, 0);
         case "yoke" -> p.turn("yoke", 0, 0, 2.4F * sin(since * .5F) * (1 - ramp(since, 0, 40)));
         default -> {
         }
      }
   }

   /** A lamp that is failing: dark, with a catch now and then. */
   private static boolean flicker(float age, int k) {
      float at = (age + k * 137) % (190 + k * 13);
      return at < 3 || at > 7 && at < 9 || at > 14 && at < 26;
   }

   static void hall(DeepArt.Pose p, float age, int state, float since) {
      for (int k = 0; k < 24; k++) {
         boolean on = k < 16 ? Floor04.burns(k) : k % 3 != 1;
         int south = k < 8 ? 7 - k : k - 8, north = k < 8 ? k : 15 - k;
         if (k < 16 && state == 1) {
            // one after another, from the lift's side toward the cage
            on &= since < south * 4;
         } else if (k < 16 && state == 0) {
            on &= since > north * 4 || since > 40;
         } else if (state == 2) {
            on |= since > 20 + 6 * k;
         }
         p.mode("lamp" + k, on || state != 1 && flicker(age, k) ? 0 : 1);
      }
      boolean moment = state == 1;
      for (int i = 0; i < 3; i++) {
         p.mode("greatlamp" + i, moment && since > 20 || i == 1 || flicker(age, i + 30) || (age + i * 61) % 97 < 50 ? 0 : 1);
      }
      // a bar's edge glows, and is cold again
      if (!moment || since < 100 || since > 138) {
         p.hide("glow");
      } else {
         p.mode("glow", since < 104 || since > 132 ? 1 : 0);
      }
      p.size("settle", 1, 1 + (moment ? 3.4F * hold(since, 0, 34, 46, 92) : 0), 1);
   }

   static void wheel(DeepArt.Pose p, float age, int state, float since) {
      int mode = state >> 8 & 3;
      float rate = mode == 0 ? .2F : mode == 1 ? .6F : 0, at = (state >> 10) / 10.0F + rate * since;
      if (mode == 2) {
         // it runs out, a little back, and stands
         at += 1.8F * ramp(since, 0, 14) - 1.8F * ramp(since, 14, 40);
      }
      p.turn("wheel", 0, -at, 0);
      for (int i = 0; i < 8; i++) {
         if ((state >> i & 1) != 0) {
            p.hide("load" + i);
         }
         p.turn("load" + i, 2.4F * sin(age * .061F + i * 2), 9 * sin(age * .023F + i), 2.4F * sin(age * .053F + i) + (mode == 1 ? 4 : 1.5F));
      }
   }

   static void load(DeepArt.Pose p, float age, int state, float since) {
      // 1 falls from the wheel, 10 hangs over a grate, 11 falls from there, 20 is gone
      float from = state == 1 ? 17.3F : 8.2F, ticks = state == 1 ? 30 : 24, top = state == 1 ? 24 : 33, y;
      if (state == 10) {
         y = from;
      } else if (state == 20) {
         y = 0;
      } else {
         float k = Math.clamp(since / ticks, 0, 1);
         // jerks loose, then drops
         y = from * (1 - k * k) + .2F * hold(since, 0, 2, 3, 6);
      }
      float land = state == 10 ? 0 : hold(since, ticks - .5F, ticks + 1.5F, ticks + 2, ticks + 9), lies = state == 20 ? 1 : state == 10 ? 0 : ramp(since, ticks, ticks + 7), gone = state == 20 ? ramp(since, 0, 18) : 0;
      p.move("meat", 0, y - .9F * lies, 0).size("meat", (1 + .3F * land) * (1 - gone), (1 - .35F * land) * (1 - gone), (1 + .3F * land) * (1 - gone));
      if (state == 10) {
         p.turn("meat", 0, 12 * sin(age * .03F), 0);
      }
      // it goes over on its side
      p.turn("meat", 0, 0, 78 * lies).move("meat", -.4F * lies, 0, 0);
      if (state == 20 || state != 10 && since > ticks + 2) {
         p.hide("chain");
      } else {
         p.move("chain", 0, y, 0).size("chain", 1, Math.max(.02F, (top - 5 - y) / 19), 1);
      }
   }

   static void shutter(DeepArt.Pose p, int state, float since) {
      float up = state == 1 ? ramp(since, 0, 16) : state == 2 ? 1 - ramp(since, 0, 7) : 0, bounce = state == 2 ? .12F * hold(since, 6, 8, 9, 12) : 0;
      for (int i = 0; i < 7; i++) {
         // each hangs on the one above, so they close up at the top one by one
         float shut = i * .57F, open = 4.1F + i * .15F;
         p.move("slat" + i, .015F * sin(since * 2 + i) * hold(since, 0, 2, 12, 18) * (state == 0 ? 0 : 1), Math.max(shut, Math.min(open, shut + 4.1F * up)) - shut + bounce, 0);
      }
      p.move("weightL", 0, -3.6F * up, 0).move("weightR", 0, -3.6F * up, 0);
   }

   // ---------------------------------------------------------------- its air

   @Override
   int fog() {
      float warm = 0;
      if (this.middle != null) {
         Vec3 eye = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
         warm = 1 - ramp((float)Math.hypot(eye.x - this.middle.x, eye.z - this.middle.z + 50), 6, 26);
      }
      int r = (int)(0x17 + warm * 0x2A), g = (int)(0x15 + warm * 0x06), b = (int)(0x14 + warm * 0x0C);
      return r << 16 | g << 8 | b;
   }

   @Override
   float fogNear() {
      return 45.0F;
   }

   @Override
   float fogFar() {
      return 170.0F;
   }

   @Override
   void light(float lit, float sky, Vector3f colours) {
      colours.set(.28F + .9F * lit, .265F + .84F * lit, .285F + .76F * lit);
   }
}
