package com.sololeveling.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.sololeveling.Floor08;
import com.sololeveling.Floor08Mobs.Cloche;
import com.sololeveling.Floor08Mobs.Cutting;
import com.sololeveling.Floor08Mobs.Espalier;
import com.sololeveling.Floor08Mobs.Grown;
import com.sololeveling.Floor08Mobs.Heliotrope;
import com.sololeveling.FloorMob;
import com.sololeveling.FloorProp;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/** The Physic Garden alive: a sun on a rail, a night of flowers, beds that breathe, and the four who came up. */
final class Floor08Art extends FloorArt {
   private static final float GZ = -12;
   /** From day to night, and how red the low sun makes it: told by the hall, used by its air. */
   private static float night, red;
   /** Where the wandering lamp is, in the world. */
   private static double wanderer;
   /** What each creature is still easing towards: four numbers and the age they were last moved at. */
   private final Map<FloorMob, float[]> eased = new WeakHashMap<>();

   private float ease(FloorMob mob, int slot, float want, float age, float ticks) {
      float[] e = this.eased.computeIfAbsent(mob, k -> new float[] {Float.NaN, Float.NaN, Float.NaN, Float.NaN, age, age, age, age});
      if (Float.isNaN(e[slot])) {
         e[slot] = want;
      }
      float step = Math.clamp(age - e[slot + 4], 0.0F, 5.0F) / ticks;
      e[slot + 4] = age;
      e[slot] = e[slot] < want ? Math.min(want, e[slot] + step) : Math.max(want, e[slot] - step);
      return e[slot] * e[slot] * (3 - 2 * e[slot]);
   }

   // ---------------------------------------------------------------- the air

   private static int blend(int a, int b, float t) {
      int r = (int)Mth.lerp(t, a >> 16 & 255, b >> 16 & 255), g = (int)Mth.lerp(t, a >> 8 & 255, b >> 8 & 255), c = (int)Mth.lerp(t, a & 255, b & 255);
      return r << 16 | g << 8 | c;
   }

   @Override
   int fog() {
      return blend(blend(0x5D6B3A, 0x0F1D2A, night), 0x7A3A1E, red * 0.8F);
   }

   @Override
   float fogNear() {
      return Mth.lerp(night, 60.0F, 45.0F);
   }

   @Override
   float fogFar() {
      return Mth.lerp(night, 150.0F, 130.0F);
   }

   @Override
   void light(float lit, float sky, Vector3f colours) {
      float r = Mth.lerp(night, 0.40F + 0.74F * lit, 0.20F + 0.74F * lit), g = Mth.lerp(night, 0.42F + 0.72F * lit, 0.27F + 0.72F * lit), b = Mth.lerp(night, 0.33F + 0.50F * lit, 0.40F + 0.70F * lit);
      colours.set(Mth.lerp(red, r, 0.58F + 0.55F * lit), Mth.lerp(red, g, 0.33F + 0.46F * lit), Mth.lerp(red, b, 0.24F + 0.34F * lit));
   }

   // ---------------------------------------------------------------- the hall

   /** Where the sun is after so many steps of its way, west negative. */
   private static float[] sky(float u, int side) {
      double[][] way = Floor08.SKY;
      int i = Math.clamp((int)u, 0, way.length - 2);
      float f = Math.clamp(u - i, 0.0F, 1.0F);
      return new float[] {side * (float)Mth.lerp(f, way[i][0], way[i + 1][0]), (float)Mth.lerp(f, way[i][1], way[i + 1][1])};
   }

   private void hall(FloorProp prop, DeepArt.Pose p, float partial, float age, int state, float t) {
      boolean dusk = state == Floor08.DUSK, dawn = state == Floor08.DAWN;
      // the sun on its rail
      float u;
      int side = -1;
      if (dusk) {
         float jerk = 0.12F * hold(t, 0, 2, 3, 7);
         u = 4 + jerk + ramp(t, 6, 44) + ramp(t, 44, 62);
      } else if (dawn) {
         side = 1;
         u = 6 - ramp(t, 22, 44) - 5 * ramp(t, 42, 178);
      } else {
         // a ratchet: it goes in small jumps
         float s = Math.clamp(t / 60.0F, 0.0F, 1.0F) * 12;
         float tooth = (Mth.floor(s) + ramp(s - Mth.floor(s), 0.55F, 1.0F)) / 12.0F;
         u = state == 0 ? 0 : state - 1 + Math.min(1.0F, tooth);
      }
      float[] at = sky(u, side);
      boolean gone = dusk && t > 118;
      p.move("sun", at[0], at[1] - (float)Floor08.SKY[0][1], 0);
      if (dusk) {
         p.turn("sun", 0, 0, 24 * hold(t, 0, 3, 5, 14) + 5 * sin(t * 0.9F) * hold(t, 2, 6, 30, 46));
      }
      p.turn("rays", 0, 0, age * 0.35F + (dusk ? t * 2 : 0));
      int colour = u < 1.6F ? 0 : u < 4.6F ? 1 : 2;
      for (int i = 0; i < 3; i++) {
         if (i != colour) {
            p.hide("sun" + i);
         }
      }
      if (gone) {
         p.hide("sun");
      }
      for (int i = 0; i < 7; i++) {
         if (dusk) {
            p.turn("west" + i, 0, 0, 82 * hold(t, 18 + i * 3, 27 + i * 3, Floor08.SHUT + i * 2, Floor08.SHUT + 4 + i * 2));
         } else if (dawn) {
            p.turn("east" + i, 0, 0, -82 * hold(t, 6 + i * 3, 15 + i * 3, 62 + i * 2, 68 + i * 2));
         }
      }
      night = dusk ? ramp(t, 60, 125) : dawn ? 1 - ramp(t, 24, 130) : 0;
      red = dusk ? hold(t, 8, 60, 98, 122) : dawn ? 0.55F * hold(t, 12, 40, 60, 130) : state >= 3 ? 0.18F * (state == 3 ? ramp(t, 0, 60) : 1) : 0;

      Vec3 eye = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
      float ex = (float)(eye.x - prop.getX()), ez = (float)(eye.z - prop.getZ());
      // what cannot be seen from here is not drawn
      if (ez < -4 && ez > -200) {
         p.hide("sown");
      }
      if (ez > -18) {
         p.hide("cut");
      }
      if (ex > -14) {
         p.hide("bare");
      }
      if (ex < 12) {
         p.hide("trained");
      }
      if (ez > 58) {
         p.hide("flower");
      } else {
         this.beds(prop, p, partial, age, dusk, dawn, t, at, gone);
      }
      if (ez > 0) {
         for (int n = 0; n < 48; n++) {
            p.turn("sprouts" + n, 2.2F * sin(age * 0.05F + n), 0, 2.2F * sin(age * 0.037F + n * 2));
         }
      }
      // roots lean after the sun, and at night feel about
      float lean = Math.clamp(-at[0] * 0.75F, -16.0F, 16.0F) * (1 - night), up = night * 6;
      for (int i = 0; i < 9; i++) {
         float a = age * (0.018F + 0.002F * i) + i * 1.7F;
         p.turn("reach" + i, (2 + up) * sin(a), 0, lean + (2 + up) * sin(a * 0.8F + 1));
         p.turn("tip" + i, (5 + up) * sin(a * 1.4F), 0, lean * 0.9F + (5 + up) * sin(a * 1.2F + 2));
      }
      // the violet main lets one slug through a beat
      float beat = age % 40 / 40.0F;
      p.move("slug", 0, -2.1F * beat, 0);
      if (beat > 0.96F) {
         p.hide("slug");
      }
      // the still: a drop grows, hangs, falls; after the win one last one, and the tray goes down
      float d = dawn ? t - 24 : age % 100;
      if (d < 0 || d > 90) {
         p.hide("drop");
      } else {
         float k = 0.15F + 0.85F * ramp(d, 0, 76), fall = Math.max(0, d - 80) / 10;
         p.size("drop", k, k, k);
         p.move("drop", 0, -0.46F * fall * fall, 0);
      }
      if (dawn) {
         p.move("tray", 0, -0.42F * ramp(t, 152, 176), -2.2F * ramp(t, 130, 150));
      }
      for (int i = 0; i < 16; i++) {
         float x = -46 + i % 8 * 12 + 5, near = (float)Math.abs(wanderer - prop.getX() - x), blow = 0.8F + 5 * Math.max(0, 1 - near / 14);
         p.turn("rack" + i, blow * sin(age * 0.07F + i), 0, 0);
      }
      // the wound-up bird
      float wound = dawn ? ramp(t, 150, 160) : 1 - ramp(age, 120, 270);
      p.turn("bird", 14 * wound * Math.max(0, sin(age * 0.9F)), 50 * wound * sin(age * 0.11F), 0);
   }

   private void beds(FloorProp prop, DeepArt.Pose p, float partial, float age, boolean dusk, boolean dawn, float t, float[] sun, boolean gone) {
      int count = Floor08.beds();
      for (int n = 0; n < count; n++) {
         double[] b = Floor08.bed(n);
         float x = (float)b[0], y = (float)b[1], z = (float)b[2], far = (float)Math.hypot(x, z - GZ);
         // the low sun goes through the leaves, from the west to the east, and leaves the same way
         float reach = (x + 34) * 0.12F;
         boolean glow = dusk && t > 46 + reach && t < Floor08.SHUT + 2 + reach;
         p.hide(glow ? "blanket" + n : "lit" + n);
         float breath = dusk ? hold(t, 118, 130, 208, 226) : 0, rise = dusk ? ramp(t, 120, 131) : dawn ? 1 - ramp(t, 60, 110) : 0;
         float swell = 1 + 0.035F * sin(age * 0.045F + n * 0.9F) + 0.14F * rise + 0.10F * breath;
         p.size("blanket" + n, 1, swell, 1);
         p.size("lit" + n, 1, swell, 1);

         float open = Floor08.MOONRISE + (far - 8) * 1.7F, wide = dusk ? ramp(t, open, open + 14) : dawn ? 1 - ramp(t, 50 + far, 70 + far) : 0;
         boolean own = n % 3 == 2;
         if (wide <= 0.02F) {
            p.hide("night" + n);
         } else {
            p.size("night" + n, wide, wide, 0.5F + 0.5F * wide);
         }
         if (wide > 0.35F) {
            p.hide(own ? "bloom" + n : "bud" + n);
         }
         // they grow
         float grown = dusk ? ramp(t, 180 + n % 7, 210 + n % 7) : dawn ? 1 - ramp(t, 90, 150) : 0;
         p.size("stem" + n, 1, 1 + 0.24F * grown, 1);
         float shiver = grown > 0 && grown < 1 ? 2.2F * sin(age * 1.4F + n) : 0;
         p.turn("stem" + n, 1.4F * sin(age * 0.031F + n), 0, 1.4F * sin(age * 0.027F + n * 1.7F) + shiver);

         // by day they look at the sun; after dark, one row after the other, at whoever is nearest
         float to = (float)Math.toDegrees(Mth.atan2(sun[0] - x, GZ - z)), look = -34;
         float row = 208 + Math.abs(z - GZ) * 0.8F, turned = dusk ? ramp(t, row, row + 12) : dawn ? 1 - ramp(t, 40, 90) : 0;
         if (turned > 0) {
            Player near = prop.level().getNearestPlayer(prop.getX() + x, prop.getY() + 4, prop.getZ() + z, 70, false);
            if (near != null) {
               Vec3 h = near.getPosition(partial);
               double dx = h.x - prop.getX() - x, dz = h.z - prop.getZ() - z, dy = h.y + 1.5 - prop.getY() - y - 2.4;
               to = Mth.rotLerp(turned, to, (float)Math.toDegrees(Mth.atan2(dx, dz)));
               look = Mth.lerp(turned, look, Math.clamp((float)-Math.toDegrees(Mth.atan2(dy, Math.hypot(dx, dz))), -40, 40));
            }
         } else if (gone) {
            look = 20;
         }
         p.turn("bloom" + n, n % 3 == 0 ? look * 0.35F : look, to, 0);
         p.turn("night" + n, look, to, 0);
      }
   }

   // ---------------------------------------------------------------- things

   @Override
   void pose(FloorProp prop, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int state, float since) {
      switch (shape) {
         case "hall" -> this.hall(prop, p, partial, age, state, since);
         case "lamp", "wander" -> {
            boolean first = age < 14;
            float shut = state == 1 ? ramp(since, 0, 10) : first ? 0 : 1 - ramp(since, 0, 12);
            for (int i = 0; i < 8; i++) {
               float k = 0.1F + 0.9F * Math.clamp(shut * 1.4F - i * 0.05F, 0.0F, 1.0F);
               p.size("iris" + i, k, 1, k);
            }
            if (shut > 0.97F) {
               p.hide("pool");
               p.hide("bulb");
            } else {
               p.size("pool", 1 - shut, 1, 1 - shut);
               p.turn("pool", 0, age * 0.12F, 0);
            }
            float pulse = 1 + 0.02F * sin(age * 0.13F);
            p.size("bulb", pulse, pulse, pulse);
            if (shape.equals("wander")) {
               wanderer = prop.getX();
               stack.translate(0, 4.5F, 0);
               stack.mulPose(Axis.ZP.rotationDegrees(1.2F * sin(age * 0.06F)));
               stack.translate(0, -4.5F, 0);
            }
         }
         case "cord", "ball" -> {
            float pull = state > 0 ? hold(since, 0, 3, 5, 12) + 0.18F * sin(since * 0.9F) * hold(since, 8, 12, 14, 34) : 0;
            p.move("pull", 0, -0.32F * pull, 0);
            float swing = shape.equals("cord") ? 5 : 1.6F;
            p.turn("pull", shape.equals("cord") ? swing * 0.5F * sin(age * 0.05F) : 0, age * 0.2F, shape.equals("cord") ? swing * sin(age * 0.07F) : 0);
         }
         case "winch" -> p.turn("wheel", state == 1 ? 900 * ramp(since, 0, 32) + 4 * sin(since * 0.7F) * hold(since, 30, 32, 34, 44) : state == 2 ? -900 * ramp(since, 0, 30) : 0, 0, 0);
         case "blind" -> {
            float down = state == 1 ? 8 * ramp(since, 0, 30) : state == 2 ? 8 * (1 - ramp(since, 0, 30)) : 0;
            for (int k = 0; k < 8; k++) {
               // the strips do not all run alike
               float own = Math.clamp(down * (1.12F - 0.12F * ((k * 5) % 8) / 8.0F), 0.0F, 8.0F);
               for (int i = 0; i < 8; i++) {
                  float s = Math.clamp(own - i, 0.0F, 1.0F);
                  String name = "sail" + k + "_" + i;
                  if (i == 0) {
                     s = Math.max(s, 0.3F);
                  }
                  if (s <= 0.02F) {
                     p.hide(name);
                  } else if (s < 1) {
                     p.size(name, s, s, s);
                  }
               }
            }
         }
         case "gate_wide", "gate_small" -> {
            int half = shape.equals("gate_wide") ? 7 : 3;
            float open = state == 0 ? 0 : ramp(since, 10, 42), k = 1 - 0.84F * open;
            for (int s = 0; s < 2; s++) {
               String name = s == 0 ? "left" : "right";
               p.size(name, k, 1 + 0.04F * sin(age * 0.05F) * (1 - open), 1 + 0.6F * open);
               for (int i = 0; i <= half * 2; i++) {
                  float bloom = state == 0 ? 0 : ramp(since, i * 1.6F * 7 / half * 0.6F, 14 + i * 1.6F * 7 / half * 0.6F);
                  if (bloom < 0.03F) {
                     p.hide(name + "bloom" + i);
                  } else {
                     p.size(name + "bloom" + i, bloom / k, bloom, bloom / (1 + 0.6F * open));
                     p.hide(name + "bud" + i);
                  }
               }
            }
         }
         case "hedge" -> {
            int phase = state >> 5;
            for (int i = 0; i < 5; i++) {
               if ((state >> i & 1) == 0) {
                  p.hide("cell" + i);
                  continue;
               }
               float late = Math.abs(i - 2) * 1.5F, high = phase == 0 ? ramp(since, late, 9 + late) + 0.08F * hold(since, 7 + late, 10 + late, 11 + late, 15) : phase == 1 ? 1 : 1 - ramp(since, 1 + late * 0.5F, 14);
               if (high < 0.03F) {
                  p.hide("cell" + i);
                  continue;
               }
               float thin = 0.8F + 0.2F * Math.min(1, high);
               p.size("cell" + i, 1, high, thin);
               p.turn("cell" + i, 0.8F * sin(age * 0.06F + i) + (phase == 0 ? 2.5F * sin(since * 1.7F + i) * hold(since, 0, 3, 10, 16) : 0), 0, 0);
            }
         }
         case "grasp" -> {
            float up = hold(since, 14, 23, 56, 72), curl = hold(since, 21, 27, 50, 56);
            p.move("arm", 0, -0.95F + 0.95F * up, 0);
            p.turn("arm", 4 * sin(age * 0.5F) * up, 0, -14 * curl);
            for (int i = 0; i < 5; i++) {
               p.turn("f" + i, 6 * sin(age * 0.6F + i), 0, i == 4 ? -20 * curl : 0).turn("f" + i, 52 * curl - 12 * (1 - curl), 0, 0);
               p.turn("g" + i, 70 * curl, 0, 0);
            }
            float swell = hold(since, 0, 16, 62, 78);
            stack.scale(1, Math.max(0.05F, swell), 1);
         }
         default -> {
         }
      }
   }

   // ---------------------------------------------------------------- creatures

   @Override
   void pose(FloorMob mob, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int act, float t, float walk, float step, float dying) {
      float droop = 1 - this.ease(mob, 0, mob.flag(Grown.LIT) ? 1 : 0, age, 14);
      switch (shape) {
         case "cutting" -> this.cutting(mob, p, stack, age, act, t, walk, step, dying, droop);
         case "espalier" -> this.espalier(mob, p, stack, age, act, t, walk, step, dying, droop);
         case "heliotrope" -> this.heliotrope(mob, p, stack, age, act, t, walk, step, dying, droop);
         case "cloche" -> this.cloche(mob, p, stack, age, act, t, walk, step, dying, droop);
         default -> {
         }
      }
   }

   private static void about(PoseStack stack, float y, float z, Axis axis, float angle) {
      stack.translate(0, y, z);
      stack.mulPose(axis.rotationDegrees(angle));
      stack.translate(0, -y, -z);
   }

   private void cutting(FloorMob mob, DeepArt.Pose p, PoseStack stack, float age, int act, float t, float walk, float step, float dying, float droop) {
      float in = 0, bunch = 0, open = 0, rear = 0, shake = 0, barbs = 0, under = 0;
      switch (act) {
         case FloorMob.SLEEP -> in = 1;
         case FloorMob.WAKE -> {
            in = 1 - ramp(t, 5, 17);
            shake = hold(t, 0, 3, 6, 12);
            open = hold(t, 10, 15, 17, 20);
         }
         case FloorMob.REEL -> {
            rear = -26 * ramp(t, 0, 5);
            open = ramp(t, 0, 4);
            shake = 0.5F * ramp(t, 0, 4);
         }
         case Cutting.CLUTCH -> {
            bunch = hold(t, 0, 11, 13, 16) + hold(t, 20, 23, 27, 32);
            rear = -34 * hold(t, 0, 12, 14, 18) + 18 * hold(t, 15, 18, 26, 32);
            open = hold(t, 13, 16, 19, 22);
         }
         case Cutting.TUMBLE -> {
            in = hold(t, 0, 9, 36, 47);
            shake = hold(t, 8, 12, 17, 19);
            if (t > 18 && t < 36) {
               // into the bend, as a rider leans
               about(stack, 0, 0, Axis.ZP, (mob.flag(Cutting.BENT) ? -17 : 17) * hold(t, 18, 21, 32, 36));
               about(stack, 0.45F, -0.3F, Axis.XP, (t - 18) * 40);
            }
         }
         case Cutting.THORNS -> {
            // draws itself together until the thorns stand, then flings the hand open
            float draw = hold(t, 0, 13, 15, 17);
            bunch = draw + 0.3F * hold(t, 24, 27, 29, 36);
            rear = -30 * draw + 24 * hold(t, 15, 18, 23, 34);
            open = 1.25F * hold(t, 16, 18, 24, 33);
            shake = 0.45F * hold(t, 6, 13, 15, 17);
            barbs = t < 17.5F ? ramp(t, 2, 13) : 0;
         }
         case Cutting.DIVE -> {
            // the pot goes down first, and pulls the arm after it
            under = ramp(t, 3, 17);
            shake = hold(t, 0, 4, 12, 17);
            bunch = hold(t, 0, 5, 8, 14);
            open = ramp(t, 11, 17);
         }
         case Cutting.LURK -> {
            under = 1;
            open = 1 + 0.1F * sin(age * 0.05F);
         }
         case Cutting.SPRING -> {
            under = 1 - ramp(t, 11, 15);
            bunch = hold(t, 0, 5, 10, 13);
            open = 1 - bunch - ramp(t, 20, 30);
            shake = hold(t, 0, 5, 10, 14);
            stack.translate(0, 0.9F * hold(t, 12, 16, 17, 23), 0);
         }
         case Cutting.BACK -> {
            float over = hold(t, 0, 6, 32, 39);
            about(stack, 0.5F, 0, Axis.ZP, 180 * over);
            open = over * (0.6F + 0.4F * sin(age * 0.8F));
            shake = 0.4F * over;
         }
         default -> {
         }
      }
      if (dying > 0) {
         in = 0;
         open = 1 - ramp(dying, 0.12F, 0.45F);
      }
      if (under > 0 && dying <= 0) {
         // upright in the soil: only the tips of the fingers look out
         stack.translate(0, -1.3F * under, 0);
         stack.mulPose(Axis.XP.rotationDegrees(-80 * under));
      }
      open = Math.max(0, open);
      if (barbs < 0.03F) {
         p.hide("barbs");
      } else {
         p.size("barbs", barbs, barbs, barbs);
      }
      float alive = 1 - in;
      p.turn("pot", -66 * in + 3 * walk * sin(step * 2), 5 * walk * sin(step), 5 * shake * sin(age * 2.4F) + 4 * walk * sin(step));
      p.move("fore", 0, 0.04F * in + 0.03F * walk * Math.abs(sin(step * 2)), -0.32F * in);
      float s = 1 - 0.66F * in;
      p.size("fore", s, s, s);
      p.turn("fore", -62 * in + rear + 7 * droop * alive + 1.5F * sin(age * 0.09F), 0, 4 * walk * sin(step));
      p.turn("wrist", 30 * bunch - 12 * open + 55 * in, 0, 0);
      p.turn("hand", 20 * bunch - 28 * open + 70 * in, 6 * walk * sin(step), 0);
      for (int i = 0; i < 5; i++) {
         float gait = step * 1.7F + i * 1.35F, lift = Math.max(0, sin(gait)) * walk, tap = walk < 0.1F && act == FloorMob.REST ? Math.max(0, sin(age * 0.35F - i * 0.7F) - 0.6F) * 26 : 0;
         p.turn("f" + i, 20 * walk * sin(gait + 1.6F) - 26 * lift - tap + 34 * bunch - 42 * open + 60 * in, (i - 1.5F) * -5 * open, 0);
         p.turn("g" + i, 24 * lift + 40 * bunch - 26 * open + 60 * in, 0, 0);
      }
      boolean cracked = mob.flag(Cutting.CRACKED);
      if (cracked) {
         p.turn("shard1", 8, 0, 9).move("shard1", 0.05F, 0.03F, 0);
         p.turn("shard3", -7, 0, -6).move("shard3", -0.04F, 0, 0);
      }
      if (dying <= 0) {
         p.hide("last");
         return;
      }
      // the pot falls in five pieces, the hand opens palm up, a flower comes out of it
      for (int i = 0; i < 5; i++) {
         float a = i * 1.257F + 0.6F, out = ramp(dying, 0, 0.3F);
         p.move("shard" + i, 0.7F * out * Mth.cos(a), -0.42F * out * out + 0.25F * sin(out * 3.14F), 0.6F * out * sin(a));
         p.turn("shard" + i, 80 * out * sin(a), 40 * out, -80 * out * Mth.cos(a));
      }
      float lie = ramp(dying, 0.1F, 0.45F);
      p.move("fore", 0, -0.16F * lie, 0.1F * lie);
      p.turn("fore", 0, 0, 168 * lie);
      float bloom = ramp(dying, 0.5F, 0.85F);
      // the hand lies on its back now: what grows up out of its palm grows down in its own eyes
      p.turn("last", 0, 0, 180);
      p.size("last", Math.max(0.01F, bloom), Math.max(0.01F, bloom), Math.max(0.01F, bloom));
      float sink = 1 - ramp(dying, 0.9F, 1);
      stack.scale(sink * 0.98F + 0.02F, sink * 0.98F + 0.02F, sink * 0.98F + 0.02F);
   }

   private void espalier(FloorMob mob, DeepArt.Pose p, PoseStack stack, float age, int act, float t, float walk, float step, float dying, float droop) {
      // how far each side is swung forward, in degrees; back is less than 0
      float[] fold = {8 + 3 * sin(age * 0.06F), 8 + 3 * sin(age * 0.06F + 1.2F)};
      float twist = 0, bend = 4 * droop, head = 6 + 8 * droop, stamp = 0, lift = 0, dig = 0, pull = 0, stretch = 0;
      int to = mob.flag(Espalier.HAULR) ? 1 : 0;
      switch (act) {
         case FloorMob.SLEEP -> {
            fold[0] = fold[1] = 0;
            head = 26 + 1.5F * sin(age * 0.05F);
            bend = 0;
         }
         case FloorMob.WAKE -> {
            // steps off like a gate that opens
            float k = ramp(t, 0, 22);
            head = 26 * (1 - k);
            twist = 38 * hold(t, 2, 12, 16, 28);
            fold[0] = -28 * hold(t, 4, 12, 18, 28);
            fold[1] = 40 * hold(t, 4, 12, 18, 28);
         }
         case FloorMob.REEL -> {
            float k = ramp(t, 0, 5);
            fold[0] = fold[1] = -34 * k;
            bend = -12 * k + 2 * sin(age * 0.7F);
            head = -18 * k;
         }
         case Espalier.RAKEL, Espalier.RAKER -> {
            int i = act == Espalier.RAKEL ? 0 : 1;
            float back = hold(t, 0, 13, 14, 17), over = hold(t, 14, 18, 22, 30);
            fold[i] += -52 * back + 98 * over;
            twist = (i == 0 ? 1 : -1) * (-22 * back + 34 * over);
            fold[1 - i] += -14 * over;
            bend += 8 * over;
         }
         case Espalier.SHUT -> {
            float back = hold(t, 0, 18, 19, 22), over = hold(t, 19, 23, 35, 42);
            fold[0] += -46 * back + 80 * over;
            fold[1] += -46 * back + 80 * over;
            bend += -8 * back + 14 * over + (back > 0.5F ? sin(age * 1.6F) : 0);
            head += -14 * back + 16 * over;
         }
         case Espalier.RUNNER -> {
            stamp = hold(t, 0, 5, 6, 8);
            bend += -8 * stamp + 24 * hold(t, 6, 9, 30, 39);
            head += 18 * hold(t, 6, 9, 30, 39);
            fold[0] += -24 * hold(t, 6, 10, 28, 39);
            fold[1] += -24 * hold(t, 6, 10, 28, 39);
         }
         case Espalier.HEDGE -> {
            // all six arms up, then into the ground; when it tears them out, the hedge stands
            lift = hold(t, 0, 9, 10, 13);
            dig = hold(t, 10, 14, 28, 33);
            float heave = hold(t, 27, 31, 34, 44);
            bend += -12 * lift + 26 * dig - 12 * heave + 1.2F * sin(t * 1.5F) * hold(t, 14, 17, 26, 28);
            head += -12 * lift + 20 * dig - 16 * heave;
            fold[0] += 30 * dig + 12 * heave;
            fold[1] += 30 * dig + 12 * heave;
            lift += 0.8F * heave;
         }
         case Espalier.HAUL -> {
            // one side reaches far out, then hand over hand; the other trails
            stretch = hold(t, 0, 8, 26, 37);
            pull = hold(t, 9, 12, 25, 30);
            fold[to] += -8 * stretch;
            fold[1 - to] += -30 * pull;
            twist = (to == 0 ? -1 : 1) * 9 * pull;
         }
         default -> {
         }
      }
      float swing = 26 * walk * sin(step);
      p.turn("legL", swing, 0, 0);
      p.turn("legR", -swing - 58 * stamp, 0, 0);
      p.move("trunk", 0, 0.03F * walk * Math.abs(sin(step)), 0);
      int way = to == 0 ? -1 : 1;
      p.turn("legL", 0, 0, -way * 24 * pull);
      p.turn("legR", 0, 0, -way * 24 * pull);
      p.turn("trunk", bend, twist + 5 * walk * sin(step), 1.2F * sin(age * 0.04F) - way * (15 * pull + 6 * stretch));
      p.turn("head", head, 10 * sin(age * 0.03F), 4 * sin(age * 0.045F));
      for (int s = 0; s < 2; s++) {
         String q = s == 0 ? "L" : "R";
         int out = s == 0 ? -1 : 1;
         float torn = this.ease(mob, 1 + s, mob.flag(s == 0 ? Espalier.TORNL : Espalier.TORNR) ? 1 : 0, age, 12);
         p.turn("side" + q, 0, -out * (fold[s] * (1 - 0.35F * torn) + 14 * torn), -out * 7 * torn);
         for (int i = 0; i < 3; i++) {
            // bottom to top; once their ties are gone they hang. In death they go from the top down
            float loose = Math.max(torn, dying <= 0 ? 0 : ramp(dying, 0.05F + (2 - i) * 0.12F, 0.22F + (2 - i) * 0.12F));
            float dangle = loose * 5 * sin(age * 0.16F + i + s);
            float hand = s == to ? sin(t * 0.85F + i * 2.1F) * pull : 0;
            p.turn("arm" + i + q, 14 * dig, 0, out * ((26 + 6 * i) * lift - (34 + 16 * i) * dig + (s == to ? 7 * stretch + 13 * hand : 0)));
            p.turn("fore" + i + q, 0, 0, -out * (26 * dig - 14 * lift + 20 * Math.max(0, -hand)));
            p.move("arm" + i + q, s == to ? out * (0.16F * stretch + 0.16F * hand) : 0, 0, 0);
            p.turn("arm" + i + q, 8 * loose, 0, -out * ((58 + 8 * i) * loose - 3 * sin(age * 0.07F + i)) + dangle);
            p.turn("fore" + i + q, -22 * loose, 0, -out * (16 * loose + 3 * droop) + dangle);
            if (loose > 0.15F) {
               p.hide("tie" + i + 0 + q);
               p.hide("tie" + i + 1 + q);
            }
         }
      }
      if (dying > 0) {
         p.turn("head", 34 * ramp(dying, 0, 0.4F), 0, 12 * ramp(dying, 0, 0.4F));
         float fall = ramp(dying, 0.58F, 0.9F);
         stack.mulPose(Axis.XP.rotationDegrees(86 * fall * fall));
         stack.translate(0, -0.9F * ramp(dying, 0.9F, 1), 0);
      }
   }

   private void heliotrope(FloorMob mob, DeepArt.Pose p, PoseStack stack, float age, int act, float t, float walk, float step, float dying, float droop) {
      boolean spent = mob.flag(Heliotrope.EMPTY) || act == FloorMob.SLEEP;
      float empty = this.ease(mob, 1, spent || dying > 0 ? 1 : 0, age, 22), tipped = this.ease(mob, 2, mob.flag(Heliotrope.TIPPED) ? 1 : 0, age, 8);
      float n0 = 24 * empty, n1 = 46 * empty, n2 = 30 * empty, dish = 6 * droop - 62 * tipped, wide = 1, lean = 0, scurry = 0, spin = 0;
      switch (act) {
         case FloorMob.REEL -> {
            lean = -14 * ramp(t, 0, 5);
            n0 -= 20 * ramp(t, 0, 5);
         }
         case Heliotrope.GLASS -> {
            float aim = hold(t, 0, 8, 26, 30), kick = hold(t, 27, 29, 31, 38);
            n0 += -12 * aim;
            n1 += 10 * aim;
            dish += 14 * aim - 26 * kick;
            wide = 1 + 0.16F * aim + 0.12F * kick;
         }
         case Heliotrope.BEAM -> {
            // the petals open as far as they go, and the whole stalk trembles behind the light
            float aim = hold(t, 0, 17, 60, 73), burn = hold(t, 19, 22, 58, 63), kick = hold(t, 18, 21, 23, 30);
            n0 += -20 * aim + 1.4F * sin(age * 1.3F) * burn;
            n1 += 18 * aim;
            n2 += 8 * aim;
            dish += 12 * aim - 16 * kick + 1.2F * sin(age * 1.7F) * burn;
            wide = 1 + 0.3F * aim + 0.05F * sin(age * 0.9F) * burn;
            lean = -7 * aim + 4 * burn;
            // once round while it burns
            spin = 28 * aim + 9 * Math.clamp(t - 20, 0.0F, 40.0F);
         }
         case Heliotrope.GLIDE -> {
            // gathers its skirt and runs on its roots, the head held still
            float up = hold(t, 0, 5, 7, 10);
            scurry = hold(t, 4, 7, 23, 31);
            lean = -5 * up + 13 * scurry;
            n0 += 10 * up - 18 * scurry;
            n1 += 9 * scurry;
            dish += 5 * scurry;
         }
         case Heliotrope.BOW -> {
            float up = hold(t, 0, 11, 12, 15), down = hold(t, 12, 15, 19, 28);
            n0 += -34 * up + 58 * down;
            n1 += -26 * up + 34 * down;
            n2 += -20 * up + 6 * down;
            lean = -8 * up + 16 * down;
         }
         default -> {
         }
      }
      p.turn("body", lean + 2 * droop, 0, 1.6F * sin(age * 0.05F));
      p.move("body", 0, 0.04F * walk * Math.abs(sin(step)) + 0.1F * scurry + 0.04F * scurry * sin(t * 1.9F), 0);
      p.turn("neck0", n0 + 1.6F * sin(age * 0.043F), 0, 2.4F * sin(age * 0.037F));
      p.turn("neck1", n1 + 2 * sin(age * 0.051F + 1), 0, 2 * sin(age * 0.041F + 2));
      p.turn("neck2", n2, 0, 0);
      p.turn("dish", dish - 40 * empty, 6 * sin(age * 0.03F) * (1 - empty), 0);
      for (int i = 0; i < 11; i++) {
         float a = 6.283F * i / 11, up = Math.max(0, sin(step * 1.3F + i * 2.1F)) * 24 * walk * (1 - scurry) + 2 * sin(age * 0.06F + i) + 38 * scurry * Math.max(0, sin(t * 1.5F + i * 2.1F));
         p.turn("skirt" + i, -sin(a) * up, 0, Mth.cos(a) * up);
      }
      for (int s = 0; s < 2; s++) {
         String q = s == 0 ? "L" : "R";
         float beg = 6 * sin(age * 0.05F) - 12 * empty;
         p.turn("arm" + q, beg, 0, 0);
         p.turn("fore" + q, -beg * 0.6F, 0, 0);
      }
      for (int i = 0; i < 14; i++) {
         float shut = empty * 0.55F, flutter = 1 + 0.03F * sin(age * 0.11F + i * 1.3F);
         p.size("petal" + i, (1 - shut) * wide * flutter, (1 - shut) * wide * flutter, 1 + 1.4F * empty);
         if (dying > 0) {
            float own = ramp(dying, 0.05F + i * 0.045F, 0.27F + i * 0.045F);
            p.move("petal" + i, 0.5F * own * sin(i * 2.1F + own * 5), -2.6F * own * own, 0.4F * own);
            if (own > 0.98F) {
               p.hide("petal" + i);
            }
         }
      }
      if (spin != 0) {
         p.turn("lens", 0, 0, spin);
      }
      p.hide(empty > 0.6F ? "lens" : "dull");
      if (dying > 0) {
         p.turn("neck0", 22 * dying, 0, 0);
         p.turn("body", 10 * ramp(dying, 0.5F, 0.9F), 0, 0);
         stack.translate(0, -3.4F * ramp(dying, 0.78F, 1), 0);
      }
   }

   private void cloche(FloorMob mob, DeepArt.Pose p, PoseStack stack, float age, int act, float t, float walk, float step, float dying, float droop) {
      boolean broken = mob.form() > 1;
      float curl = broken ? act == Cloche.BREAK ? 1 - ramp(t, 8, 26) : 0 : 1;
      float high = 0.04F * sin(age * 0.05F), splay = 0, press = 0, tip = 0, spine = 0, face = 0, armX = 0, fore = 0, lash = 0, strike = 0, rock = 0, rolled = 0, spin = 0;
      boolean eyes = broken;
      switch (act) {
         case FloorMob.SLEEP -> {
            high = -0.55F;
            splay = 26;
         }
         case FloorMob.WAKE -> {
            float k = 1 - ramp(t, 6, 26);
            high = -0.55F * k;
            splay = 26 * k;
            rock = 3 * hold(t, 4, 10, 18, 28);
         }
         case FloorMob.REEL -> {
            tip = -9 * ramp(t, 0, 5);
            spine = -14 * ramp(t, 0, 5);
            armX = -30 * ramp(t, 0, 5);
            rock = 2.4F;
         }
         case Cloche.SET -> {
            float up = hold(t, 0, 19, 22, 26), low = ramp(t, 23, 27);
            high = 0.42F * up - 0.5F * low;
            press = 46 * up;
            splay = 26 * low;
            rock = 1.6F * up;
         }
         case Cloche.STUCK -> {
            float k = 1 - ramp(t, 30, 40);
            high = -0.5F * k;
            splay = 26 * k;
            rock = 3.4F * hold(t, 3, 8, 30, 38);
         }
         case Cloche.TRAP -> {
            // down on its roots, a spring; then over them with an open mouth
            float low = hold(t, 0, 14, 19, 23), air = hold(t, 21, 25, 32, 36), land = ramp(t, 35, 37);
            high = -0.42F * low - 0.5F * land;
            splay = 24 * low + 26 * land;
            press = 74 * air;
            tip = 9 * low - 30 * hold(t, 20, 24, 27, 35);
            rock = 1.4F * hold(t, 4, 12, 17, 21);
            armX = -40 * air;
         }
         case Cloche.TRAPPED -> {
            // shut over somebody; at the end the rim comes up and tips them out
            float shut = 1 - ramp(t, 32, 39), up = hold(t, 32, 39, 42, 55);
            high = -0.5F * shut + 0.35F * up;
            splay = 26 * shut;
            tip = -42 * hold(t, 34, 40, 43, 55);
            rock = 4.2F * hold(t, 1, 4, 29, 34) * (0.5F + 0.5F * sin(age * 0.33F));
            // it has woken for a moment, and looks at who is in there with it
            face = 14 * hold(t, 4, 12, 28, 34);
            eyes = t > 6 && t < 34;
         }
         case Cloche.ROLL -> {
            rock = 3 * hold(t, 0, 4, 7, 10);
            high = -0.3F * hold(t, 0, 5, 7, 12);
            rolled = ramp(t, 7, 20);
            spin = 15 * Math.max(0, t - 21);
         }
         case Cloche.BUMP -> {
            rolled = 1 - ramp(t, 12, 26);
            spin = 9 * sin(t * 0.55F) * (1 - ramp(t, 2, 14));
            rock = 4 * hold(t, 22, 26, 27, 34);
         }
         case Cloche.LASH -> {
            lash = hold(t, 0, 15, 17, 20);
            strike = hold(t, 17, 20, 25, 35);
            tip = -10 * lash + 8 * strike;
         }
         case Cloche.HOT -> {
            tip = -24 * hold(t, 2, 19, 32, 41);
            high = 0.15F * hold(t, 2, 19, 32, 41);
            rock = 0.9F * hold(t, 6, 14, 22, 26);
         }
         case Cloche.OUT -> {
            float up = hold(t, 0, 16, 17, 20), down = hold(t, 17, 21, 26, 37);
            armX = -156 * up - 62 * down;
            fore = 30 * up - 20 * down;
            spine = -20 * up + 38 * down;
            face = -18 * up - 24 * down;
         }
         case Cloche.SIT -> {
            float k = hold(t, 0, 7, 48, 59);
            high = -0.5F * k;
            splay = 26 * k;
            spine = 34 * k + 2 * sin(age * 0.12F);
            face = 24 * k;
            eyes = k < 0.5F;
         }
         case Cloche.BREAK -> {
            armX = -60 * hold(t, 10, 20, 26, 34);
            spine = -16 * hold(t, 14, 22, 28, 34);
            face = -20 * hold(t, 14, 22, 28, 34);
            eyes = t > 16;
            rock = 4 * hold(t, 0, 2, 4, 12);
         }
         default -> {
         }
      }
      if (dying > 0) {
         curl = Math.max(curl, ramp(dying, 0, 0.35F));
         high -= 0.6F * ramp(dying, 0, 0.4F);
         splay += 26 * ramp(dying, 0, 0.4F);
         eyes = dying < 0.2F && broken;
      }
      if (rolled > 0 && dying <= 0) {
         // on its side, the knob out to one side, turning about its own middle
         stack.translate(0, 1.72F * rolled, 0);
         stack.mulPose(Axis.XP.rotationDegrees(spin));
         stack.mulPose(Axis.ZP.rotationDegrees(86 * rolled));
         stack.translate(0, -1.95F * rolled, 0);
         press = Math.max(press, 80 * rolled);
         walk *= 1 - rolled;
      }
      stack.translate(0, high + 0.05F * walk * Math.abs(sin(step)), 0);
      p.turn("bell", tip, 0, rock * sin(age * 0.8F) + 2.2F * walk * sin(step));
      for (int i = 0; i < 9; i++) {
         float a = 6.283F * (i + 0.5F) / 9, c = Mth.cos(a), s = sin(a);
         float gait = step + i * 2.1F, up = 20 * walk * Math.max(0, sin(gait)) + splay - press + 1.5F * sin(age * 0.05F + i), knee = -14 * walk * Math.max(0, sin(gait + 0.6F)) - splay * 0.6F + press * 0.9F;
         if (i == 1 || i == 2) {
            up += 62 * lash + 22 * strike;
            knee += 46 * lash + 66 * strike;
         }
         p.turn("leg" + i, -s * up, 0, c * up);
         p.turn("shin" + i, -s * knee, 0, c * knee);
      }
      // the sleeper: curled round the knees, or up and frightened
      float breath = 1.6F * sin(age * (broken ? 0.16F : 0.05F));
      p.turn("spine", 18 * curl - 6 * (1 - curl) + spine + breath, 0, 0);
      p.turn("face", 30 * curl - 4 * (1 - curl) + face, broken ? 8 * sin(age * 0.08F) * (1 - curl) : 0, 0);
      for (int s = 0; s < 2; s++) {
         String q = s == 0 ? "L" : "R";
         int out = s == 0 ? -1 : 1;
         float free = 1 - curl;
         p.turn("arm" + q, armX - 26 * free + 5 * free * sin(age * 0.12F + s), 0, out * (10 * free + 10 * hold(-armX, 60, 150, 200, 300)));
         p.turn("fore" + q, fore - 10 * free, 0, 0);
         p.turn("palm" + q, -16 * free, 0, 0);
         p.turn("thigh" + q, 4 * free, 0, out * 6 * free);
      }
      p.hide(eyes ? "lids" : "eyes");
      // the glass
      for (int i = 0; i < 4; i++) {
         boolean out = broken || i == 1 && mob.flag(Cloche.CRACK1) || i == 3 && mob.flag(Cloche.CRACK2);
         boolean flying = act == Cloche.BREAK && t < 14 && !(i == 1 && mob.flag(Cloche.CRACK1)) && !(i == 3 && mob.flag(Cloche.CRACK2));
         if (flying) {
            float a = 1.571F * (i + 0.5F), k = t / 14, far = 1.9F * k;
            p.move("glass" + i, Mth.cos(a) * far, 0.7F * k - 2.6F * k * k, sin(a) * far);
            p.turn("glass" + i, 46 * k * sin(a), 0, -46 * k * Mth.cos(a));
            float s = 1 - 0.45F * k;
            p.size("glass" + i, s, s, s);
         } else if (out) {
            p.hide("glass" + i);
         }
         if (!out) {
            p.hide("jag" + i);
         }
      }
      if (broken) {
         if (act == Cloche.BREAK && t < 16) {
            float k = t / 16;
            p.move("knob", 0.8F * k, 1.6F * k - 5.4F * k * k, -1.4F * k);
            p.turn("knob", 200 * k, 0, 90 * k);
         } else {
            p.hide("knob");
         }
      }
      if (dying <= 0) {
         p.hide("last");
      } else {
         float k = Math.max(0.01F, ramp(dying, 0.4F, 0.75F));
         p.size("last", k, k, k);
         stack.translate(0, -4.4F * ramp(dying, 0.84F, 1), 0);
      }
   }
}
