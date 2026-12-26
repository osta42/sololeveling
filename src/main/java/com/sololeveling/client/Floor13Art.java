package com.sololeveling.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.sololeveling.Floor13Mobs;
import com.sololeveling.Floor13Works;
import com.sololeveling.FloorMob;
import com.sololeveling.FloorProp;
import net.minecraft.util.Mth;
import org.joml.Vector3f;

/** How the Marrow Quarry moves: lamps that catch one after another, a rib that falls, four drakes, and one eye. */
final class Floor13Art extends FloorArt {
   // ---------------------------------------------------------------- its air

   @Override
   int fog() {
      return 0x131210;
   }

   /** What the hall was doing when it was last drawn, and where it stands: the air goes by it. */
   private static int did;
   private static float when;
   private static double south;

   /**
    * How far one sees. Until the moment there is nothing beyond the throat but the dark; then the dark goes back before
    * the lamps, bone by bone, to the hip. {@code z} is the camera's, in the floor's own places.
    */
   static float seen(double z, int state, float t) {
      if (state >= 2) {
         return 190.0F;
      }
      float shut = (float)Math.max(26.0, z + 3.0);
      if (state == 0) {
         return shut;
      }
      float front = t < 40.0F ? 8.0F : t < 88.0F ? 8.0F - 17.0F * (t - 40.0F) / 48.0F : -9.0F - (t - 88.0F);
      float far = Math.max(shut, (float)z - front + 10.0F * ramp(t, 40.0F, 60.0F));
      return Mth.lerp(ramp(t, 132.0F, 176.0F), Math.min(190.0F, far), 190.0F);
   }

   private static float far() {
      return seen(net.minecraft.client.Minecraft.getInstance().gameRenderer.getMainCamera().getPosition().z - south, did, when);
   }

   static float near(float far) {
      return far * (0.42F - 0.18F * ramp(far, 120.0F, 190.0F));
   }

   @Override
   float fogNear() {
      return near(far());
   }

   @Override
   float fogFar() {
      return far();
   }

   @Override
   void light(float lit, float sky, Vector3f colours) {
      colours.set(0.22F + 1.0F * lit, 0.215F + 0.95F * lit, 0.22F + 0.78F * lit);
   }

   // ---------------------------------------------------------------- things

   @Override
   void pose(FloorProp prop, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int state, float since) {
      if (shape.equals("hall")) {
         did = state;
         when = since;
         south = prop.getZ();
      }
      thing(shape, p, age, state, since, (float)(prop.getX() * 0.7 + prop.getZ()));
   }

   /** Everything a thing does, from numbers alone. */
   static void thing(String shape, DeepArt.Pose p, float age, int state, float t, float own) {
      switch (shape) {
         case "hall" -> hall(p, age, state, t);
         case "skull", "jaw" -> head(shape, p, state, t);
         case "rib5" -> rib(p, state, t);
         case "heart" -> {
            float hit = state == 0 ? 0.0F : ramp(t, 144.0F, 146.0F), swing = state == 0 ? 0.0F : hold(t, 142.0F, 150.0F, 200.0F, 420.0F);
            p.turn("swing", sin(age * 0.021F) * 0.5F + sin((t - 144.0F) * 0.055F) * 2.6F * swing, age * 0.12F, sin(age * 0.017F) * 0.4F);
            if (hit <= 0.0F) {
               p.hide("fire");
            } else {
               float s = (0.7F + 0.3F * hit) * (1.0F + 0.05F * sin(age * 0.9F));
               p.size("fire", 1.0F, s, 1.0F);
            }
         }
         // one block a second, for ever: after seven it looks the same again
         case "casks" -> p.move("run", 0.0F, state == 0 ? age * 0.05F % 7.0F : 3.0F, 0.0F);
         case "tank" -> {
            if (state == 0) {
               p.move("bubble", 0.0F, age * 0.014F % 0.7F, 0.0F).turn("bubble", 0.0F, age * 0.4F, 0.0F);
            } else {
               p.mode("bubble", 2);
            }
         }
         case "saw" -> {
            if (state == 0) {
               p.move("saw", 0.0F, 0.02F * sin(age * 0.5F), 0.95F * sin(age * Mth.TWO_PI / 48.0F));
            } else if (state == 1) {
               p.turn("saw", 2.0F, 0.0F, 3.0F);
            } else {
               // the rib goes, and the saw with it
               float f = ramp(t, 4.0F, 24.0F);
               p.move("saw", 2.6F * f, -9.4F * f * f, 1.2F * f).turn("saw", 30.0F * f, 20.0F * f, 84.0F * f);
            }
         }
         case "load" -> load(p, age, state, t, own);
         case "brake" -> {
            float f = state == 0 ? 0.0F : ramp(t, 0.0F, 5.0F);
            p.turn("lever", 62.0F * f + (state == 0 ? 0.0F : 4.0F * sin(t * 1.2F) * (1.0F - ramp(t, 5.0F, 22.0F))), 0.0F, 0.0F);
            p.turn("pawl", state == 0 ? 0.0F : -28.0F * f + 9.0F * sin(t * 2.6F) * (1.0F - ramp(t, 16.0F, 22.0F)), 0.0F, 0.0F);
         }
         // left behind with what was still on it
         case "sled" -> cargo(p, state);
         case "scale" -> p.turn("pointer", 0.0F, 0.0F, -46.0F + 1.2F * sin(age * 0.05F) + 0.5F * sin(age * 0.17F));
         default -> {
         }
      }
   }

   private static void hall(DeepArt.Pose p, float age, int state, float t) {
      float on = state == 0 ? -1.0F : state == 1 ? t : 1000.0F;
      for (int i = 0; i < Floor13Works.ROW.size(); i++) {
         float s = on - Floor13Works.ROW.get(i).when();
         String fire = "fire" + i;
         if (s < 0.0F) {
            p.hide(fire);
         } else {
            // it catches with a pop, then burns small and steady
            float big = s < 8.0F ? 2.3F * (1.0F - ramp(s, 1.0F, 8.0F)) + ramp(s, 0.0F, 6.0F) : 1.0F;
            float flick = 1.0F + 0.07F * sin(age * 0.8F + i * 1.7F) + 0.04F * sin(age * 1.9F + i);
            p.size(fire, big, big * flick, big);
         }
      }
      // the jacks take the weight: a hand's breadth down
      float sunk = state == 0 ? 0.0F : ramp(t, 0.0F, 5.0F) + 0.4F * sin(t * 1.6F) * (1.0F - ramp(t, 4.0F, 20.0F));
      for (int i = 0; i < 4; i++) {
         p.move("jack" + i, 0.0F, state == 2 ? -0.1F : -0.1F * sunk, 0.0F);
      }
      boolean runs = state != 2;
      for (int i = 0; i < 6; i++) {
         // it hangs from the tap for two seconds before it lets go
         float q = (age + i * 11.0F) % 52.0F;
         if (!runs) {
            p.hide("drop" + i);
         } else if (q < 42.0F) {
            float s = 0.4F + 1.1F * ramp(q, 0.0F, 42.0F);
            p.size("drop" + i, s, 0.6F + 1.8F * ramp(q, 10.0F, 42.0F), s);
         } else {
            float f = Math.min(1.0F, (q - 42.0F) / 4.0F);
            p.move("drop" + i, 0.0F, -0.62F * f * f, 0.0F);
            if (f >= 1.0F) {
               p.hide("drop" + i);
            }
         }
      }
      for (int i = 0; i < Floor13Works.RUNS.length; i++) {
         double[] r = Floor13Works.RUNS[i];
         float q = (age + i * 13.0F) % 40.0F / 40.0F;
         if (!runs) {
            p.hide("slug" + i);
         } else {
            float s = Math.min(1.0F, Math.min(q, 1.0F - q) * 14.0F);
            p.move("slug" + i, (float)(r[3] - r[0]) * q, (float)(r[4] - r[1]) * q, (float)(r[5] - r[2]) * q).size("slug" + i, s, s, s);
         }
      }
   }

   private static void head(String shape, DeepArt.Pose p, int state, float t) {
      boolean top = shape.equals("skull");
      // all the teeth tremble in their sockets
      float shake = state == 1 ? 1.0F - ramp(t, 8.0F, 24.0F) : state >= 2 && !top ? 1.0F - ramp(t, 3.0F, 12.0F) : 0.0F;
      if (shake > 0.0F) {
         for (int side = 0; side < 2; side++) {
            for (int i = 0; i < 8; i++) {
               String bone = (top ? "tooth" : "low") + (side == 0 ? "a" : "b") + i;
               float w = t * 2.3F + i * 1.9F + side * 3.0F;
               p.turn(bone, 2.2F * shake * sin(w), 0.0F, 2.6F * shake * sin(w * 1.27F)).move(bone, 0.0F, 0.03F * shake * sin(w * 1.7F), 0.0F);
            }
         }
      }
      if (!top) {
         return;
      }
      if (state == 1) {
         float sunk = ramp(t, 0.0F, 5.0F) + 0.35F * sin(t * 1.6F) * (1.0F - ramp(t, 4.0F, 20.0F));
         p.move("root", 0.0F, -0.1F * sunk, 0.0F);
      } else if (state >= 2) {
         p.move("root", 0.0F, -0.1F, 0.0F);
      }
      for (int side = 0; side < 2; side++) {
         String n = side == 0 ? "W" : "E";
         boolean this_ = state == 2 + side;
         if (!this_ || t > 172.0F) {
            p.hide("eye" + n).hide("slit" + n).hide("lid" + n);
            continue;
         }
         float open = 1.2F * ramp(t, 0.0F, 22.0F), way = side == 0 ? -1.0F : 1.0F;
         p.size("eye" + n, Math.max(0.02F, open), Math.max(0.02F, open), Math.max(0.02F, open));
         // it narrows as an eye does in light, passes over the hunter without stopping, and looks up
         float narrow = ramp(t, 40.0F, 74.0F), across = ramp(t, 44.0F, 84.0F), up = ramp(t, 82.0F, 116.0F);
         p.size("slit" + n, 1.25F - 0.75F * narrow, 1.0F, 1.0F);
         p.turn("eye" + n, 10.0F * (1.0F - across) - 27.0F * up, way * (-20.0F + 34.0F * across - 8.0F * up), 0.0F);
         // the dark that comes down over it, slowly, as a lid does
         float shut = ramp(t, 118.0F, 160.0F);
         if (shut <= 0.0F) {
            p.hide("lid" + n);
         } else {
            p.size("lid" + n, 1.0F, Math.max(0.02F, shut), 1.0F);
         }
      }
   }

   private static final double[][] LIES = {{5.6, -8.55, -2}, {18.6, -8.6, 3}, {27.4, -6.4, 19}};

   private static void rib(DeepArt.Pose p, int state, float t) {
      if (state == 0) {
         return;
      }
      // it leans, slowly, then fast, all of a piece about the cut
      float q = Math.min(1.0F, t / 60.0F);
      float lean = 5.0F * ramp(q, 0.0F, 0.25F) + 7.0F * q * q + 78.0F * q * q * q * q * q;
      double a = Math.toRadians(-lean);
      float land = ramp(t, 60.0F, 63.0F), jump = t > 60.0F ? Math.max(0.0F, sin((t - 60.0F) * 0.45F)) * (1.0F - ramp(t, 60.0F, 68.0F)) : 0.0F;
      for (int k = 0; k < 5; k++) {
         String bone = "p" + k;
         double[] at = com.sololeveling.Floor13.rest(k);
         double x = at[0] * Math.cos(a) - at[1] * Math.sin(a), y = at[0] * Math.sin(a) + at[1] * Math.cos(a);
         float mx = (float)(x - at[0]), my = (float)(y - at[1]), turn = -lean;
         if (k % 2 == 1) {
            // these two go to dust, and are the ways through
            if (t > 63.0F) {
               p.hide(bone);
               continue;
            }
            float s = 1.0F - 0.95F * land;
            p.size(bone, s, s, s);
         } else if (land > 0.0F) {
            double[] to = LIES[k / 2];
            mx = Mth.lerp(land, mx, (float)(to[0] - at[0]));
            my = Mth.lerp(land, my, (float)(to[1] - at[1])) + jump * 0.7F;
            turn = Mth.lerp(land, turn, (float)(to[2] - at[2])) + jump * 3.0F * (k == 2 ? -1.0F : 1.0F);
         }
         p.move(bone, mx, my, 0.0F).turn(bone, 0.0F, 0.0F, turn);
      }
   }

   private static void load(DeepArt.Pose p, float age, int state, float t, float own) {
      float sway = 1.4F * sin(age * 0.045F + own), over = 1.0F * sin(age * 0.037F + own * 1.7F);
      if (state < 2) {
         for (int i = 0; i < 9; i++) {
            p.hide("bit" + i);
         }
      }
      if (state == 0) {
         p.turn("rope", over, 0.0F, sway).turn("block", 0.0F, 6.0F * sin(age * 0.012F + own), 0.0F);
      } else if (state == 1) {
         // the ratchet runs: jerk by jerk, and then it is loose
         float slow = Math.min(16.0F, t), step = Mth.floor(slow / 2.0F) * 2.0F + ramp(slow % 2.0F, 0.0F, 1.0F) * 2.0F;
         float f = t < 16.0F ? 0.0F : Math.min(1.0F, (t - 16.0F) / 6.0F);
         p.move("block", 0.0F, -0.09F * step - 7.56F * f * f, 0.0F).turn("block", 2.0F * sin(t * 1.4F), 0.0F, 2.5F * sin(t * 1.1F));
         p.move("rope", 0.0F, 0.0F, 0.0F);
      } else {
         p.hide("block");
         p.turn("rope", 9.0F * sin(t * 0.2F) * (float)Math.exp(-t * 0.02F), 0.0F, 7.0F * sin(t * 0.17F) * (float)Math.exp(-t * 0.02F));
         for (int i = 0; i < 9; i++) {
            float a = i * 2.4F, far = ramp(t, 0.0F, 9.0F) * (0.7F + 0.16F * i), up = t < 9.0F ? sin(t / 9.0F * Mth.PI) * (0.7F + 0.12F * (i % 4)) : 0.0F, gone = 1.0F - ramp(t, 60.0F + i * 6.0F, 110.0F + i * 6.0F);
            p.move("bit" + i, Mth.cos(a) * far, -9.0F - 0.35F + up, sin(a) * far).turn("bit" + i, 90.0F * ramp(t, 0.0F, 9.0F) + i * 40.0F, i * 57.0F, 0.0F);
            if (gone <= 0.02F) {
               p.hide("bit" + i);
            } else {
               p.size("bit" + i, gone, gone, gone);
            }
         }
      }
   }

   // ---------------------------------------------------------------- creatures

   @Override
   void pose(FloorMob mob, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int act, float t, float walk, float step, float dying) {
      boolean furious = mob instanceof Floor13Mobs.Drake drake && drake.isFurious();
      int side = mob.flag(1) ? 1 : -1;
      if (mob instanceof Floor13Mobs.Hewer hewer && act == FloorMob.SLEEP) {
         // its blow at work falls with its sound
         age = Math.floorMod(mob.level().getGameTime() + hewer.beat(), 40L) + partial;
      }
      creature(shape, p, age, act, t, walk, step, dying, side, furious);
      if (mob instanceof Floor13Mobs.Hauler hauler) {
         float buck = act == Floor13Mobs.Hauler.CAST && dying <= 0.0F ? hold(t, 27.0F, 30.5F, 32.0F, 42.0F) : 0.0F, dip = act == Floor13Mobs.Hauler.CAST && dying <= 0.0F ? hold(t, 12.0F, 24.0F, 27.0F, 30.0F) : 0.0F;
         sled(p, hauler.loose(), Mth.rotLerp(partial, hauler.sledTurnO, hauler.sledTurn), (float)hauler.sledFar(), 27.0F * buck - 5.0F * dip, 0.62F * buck + 0.12F * dip);
         cargo(p, hauler.loose() ? Floor13Mobs.Hauler.LOAD : hauler.form() - 1);
      }
   }

   /** The sled behind its Hauler: turned so many degrees from straight behind, and so far off; the traces run to it. */
   static void sled(DeepArt.Pose p, boolean loose, float turn, float far) {
      sled(p, loose, turn, far, 0.0F, 0.0F);
   }

   /** What a Hauler has thrown is no longer on its sled: the three lumps first, and then the sawn block. */
   private static void cargo(DeepArt.Pose p, int gone) {
      for (int i = 0; i < Floor13Mobs.Hauler.LOAD; i++) {
         if (i < gone) {
            p.hide(i == 3 ? "cargo" : "cut" + i);
         }
      }
   }

   /** The same, its nose thrown up by so many degrees and all of it lifted so far. */
   private static void sled(DeepArt.Pose p, boolean loose, float turn, float far, float nose, float lift) {
      if (loose) {
         p.hide("sled");
         for (int k = -1; k <= 1; k += 2) {
            hang(p, k, -68.0F, 0.0F, 1.0F);
         }
         return;
      }
      float a = turn * Mth.DEG_TO_RAD, x = sin(a) * far, z = -Mth.cos(a) * far;
      p.move("sled", x, 0.0F, z).turn("sled", -nose, -turn, 0.0F);
      p.move("sled", 0.0F, lift, 0.0F);
      float high = 0.52F * Mth.cos(nose * Mth.DEG_TO_RAD) + 1.6F * sin(nose * Mth.DEG_TO_RAD) + lift, out = 1.6F * Mth.cos(nose * Mth.DEG_TO_RAD) - 0.52F * sin(nose * Mth.DEG_TO_RAD);
      for (int k = -1; k <= 1; k += 2) {
         // from the ring at the hip to the runner's nose
         float[] ring = ring(p, k);
         float ox = ring[0], oy = ring[1], oz = ring[2], nx = k * 1.02F, nz = out;
         float tx = x + nx * Mth.cos(a) - nz * sin(a), tz = z + nz * Mth.cos(a) + nx * sin(a);
         float dx = tx - ox, dy = high - oy, dz = tz - oz, flat = Mth.sqrt(dx * dx + dz * dz), all = Mth.sqrt(flat * flat + dy * dy);
         hang(p, k, (float)Math.toDegrees(Mth.atan2(dy, flat)), (float)Math.toDegrees(Mth.atan2(-dx, -dz)), all);
      }
   }

   /** Where the ring at its hip is now: the body has turned about its own middle. */
   private static float[] ring(DeepArt.Pose p, int k) {
      int b = 9; // the body is the first bone after the root
      org.joml.Vector3f v = new org.joml.Vector3f(k * 1.2F, 1.78F - 2.0F, -1.95F + 1.2F).rotateZ(p.v[b + 2] * Mth.DEG_TO_RAD).rotateX(p.v[b] * Mth.DEG_TO_RAD).rotateY(p.v[b + 1] * Mth.DEG_TO_RAD);
      return new float[] {v.x + p.v[b + 3], v.y + 2.0F + p.v[b + 4], v.z - 1.2F + p.v[b + 5]};
   }

   private static void hang(DeepArt.Pose p, int k, float down, float round, float length) {
      String trace = k > 0 ? "traceL" : "traceR";
      float[] at = ring(p, k);
      p.move(trace, at[0] - k * 1.2F, at[1] - 1.78F, at[2] + 1.95F).turn(trace, down, round, 0.0F).size(trace, 1.0F, 1.0F, length);
   }

   /** Everything a drake does, from numbers alone. */
   static void creature(String shape, DeepArt.Pose p, float age, int act, float t, float walk, float step, float dying, int side, boolean furious) {
      if (furious) {
         p.hide("lamp");
         float s = 1.0F + 0.25F * sin(age * 1.3F);
         p.size("rage", s, s, s);
      } else {
         p.hide("rage");
      }
      if (dying > 0.0F) {
         p.hide("lamp").hide("rage");
      }
      boolean glut = shape.startsWith("glut");
      float heavy = glut || shape.equals("hauler") ? 1.0F : 0.0F;
      if (dying <= 0.0F) {
         walks(p, age, act, walk, step, heavy);
      }
      switch (shape) {
         case "gnawer" -> gnawer(p, age, act, t, walk, dying, side);
         case "hewer" -> hewer(p, age, act, t, walk, dying, side);
         case "hauler" -> hauler(p, age, act, t, dying, side);
         default -> {
            if (glut) {
               glut(p, age, act, t, dying, side);
            }
         }
      }
      if (act == Floor13Mobs.Drake.CRY && dying <= 0.0F) {
         // whatever it did, its head goes straight up, all on one note
         float up = hold(t, 0.0F, 8.0F, 34.0F, 40.0F), shiver = up * sin(t * 2.4F);
         p.turn("chest", -14.0F * up, 0.0F, 0.0F).turn("neck", -34.0F * up, 0.0F, 1.2F * shiver).turn("head", -36.0F * up, 0.0F, 1.6F * shiver).turn("jaw", (26.0F + 3.0F * shiver) * up, 0.0F, 0.0F);
         p.turn("armL", 10.0F * up, 0.0F, 6.0F * up).turn("armR", 10.0F * up, 0.0F, -6.0F * up).turn("tail0", -10.0F * up, 0.0F, 0.0F).turn("tail1", 6.0F * up, 5.0F * shiver, 0.0F);
      }
      if (act == FloorMob.REEL && dying <= 0.0F) {
         float r = 1.0F - 0.3F * ramp(t, 0.0F, 14.0F);
         p.turn("body", 0.0F, 7.0F * r * side, 7.0F * r).turn("neck", 12.0F * r, 16.0F * r * sin(t * 0.35F), 0.0F).turn("head", 14.0F * r, 0.0F, 14.0F * r).turn("jaw", 16.0F * r, 0.0F, 0.0F).move("body", 0.0F, -0.06F - 0.12F * heavy, 0.0F);
      }
   }

   /** Breath, tail, and four feet two by two: each lifted as it comes forward, set down as it goes back. */
   private static void walks(DeepArt.Pose p, float age, int act, float walk, float step, float heavy) {
      float calm = act == FloorMob.SLEEP ? 0.0F : 1.0F, breath = sin(age * (0.10F - 0.03F * heavy));
      p.size("chest", 1.0F + 0.012F * breath, 1.0F + 0.014F * breath, 1.0F);
      p.turn("tail0", 0.0F, (4.0F * sin(age * 0.06F) + 9.0F * walk * sin(step)) * calm, 0.0F).turn("tail1", 0.0F, (6.0F * sin(age * 0.06F - 0.9F) + 12.0F * walk * sin(step - 0.8F)) * calm, 0.0F)
         .turn("tail2", 0.0F, (8.0F * sin(age * 0.06F - 1.8F) + 14.0F * walk * sin(step - 1.6F)) * calm, 0.0F);
      p.turn("neck", 1.2F * breath, 2.5F * sin(age * 0.037F) * calm, 0.0F);
      if (walk < 0.02F) {
         return;
      }
      float wide = (30.0F - 9.0F * heavy) * Math.min(1.0F, walk * 1.5F);
      for (int i = 0; i < 4; i++) {
         boolean front = i < 2, left = i % 2 == 0;
         float a = step + (front == left ? 0.0F : Mth.PI), swing = sin(a), lift = Math.max(0.0F, Mth.cos(a));
         String up = (front ? "arm" : "thigh") + (left ? "L" : "R"), low = (front ? "fore" : "shin") + (left ? "L" : "R");
         p.turn(up, -wide * swing - 8.0F * lift * walk, 0.0F, (left ? 1.0F : -1.0F) * 5.0F * lift * walk);
         p.turn(low, wide * 0.55F * swing + (front ? 26.0F : 20.0F) * lift * walk, 0.0F, 0.0F);
      }
      // the body goes like a lizard's: shoulders one way, hips the other
      p.turn("body", 0.0F, 5.0F * walk * sin(step), 2.0F * walk * sin(step)).turn("chest", 0.0F, -9.0F * walk * sin(step), 0.0F).turn("neck", 0.0F, 4.0F * walk * sin(step), 0.0F);
      p.move("body", 0.0F, (0.03F + 0.05F * heavy) * walk * Mth.cos(step * 2.0F), 0.0F);
   }

   private static void legs(DeepArt.Pose p, float arm, float fore, float thigh, float shin, float out) {
      p.turn("armL", arm, 0.0F, out).turn("armR", arm, 0.0F, -out).turn("foreL", fore, 0.0F, 0.0F).turn("foreR", fore, 0.0F, 0.0F);
      p.turn("thighL", thigh, 0.0F, out).turn("thighR", thigh, 0.0F, -out).turn("shinL", shin, 0.0F, 0.0F).turn("shinR", shin, 0.0F, 0.0F);
   }

   private static void gnawer(DeepArt.Pose p, float age, int act, float t, float walk, float dying, int side) {
      if (dying > 0.0F) {
         // rolls up, nose to tail, and is still
         float f = ramp(dying, 0.0F, 0.75F);
         p.turn("body", 0.0F, 0.0F, 62.0F * f).move("body", 0.0F, -0.2F * f, 0.0F).turn("chest", 0.0F, 44.0F * f, 0.0F).turn("neck", 0.0F, 42.0F * f, 0.0F).turn("head", 16.0F * f, 34.0F * f, 0.0F);
         p.turn("tail0", 0.0F, -44.0F * f, 0.0F).turn("tail1", 0.0F, -48.0F * f, 0.0F).turn("tail2", 0.0F, -50.0F * f, 0.0F);
         legs(p, 34.0F * f, 44.0F * f, -30.0F * f, 50.0F * f, -16.0F * f);
         return;
      }
      // its teeth are never still
      p.turn("jaw", 3.0F + 3.0F * sin(age * 0.9F), 0.0F, 0.0F);
      switch (act) {
         case FloorMob.SLEEP -> {
            // at work: it files at the bone before it
            float q = sin(age * 0.48F);
            p.turn("neck", 14.0F + 5.0F * q, 8.0F * sin(age * 0.11F), 0.0F).turn("jaw", 10.0F + 9.0F * q, 0.0F, 0.0F).move("chest", 0.0F, -0.04F, 0.03F * q).turn("tail0", 0.0F, 5.0F * q, 0.0F);
         }
         case FloorMob.WAKE -> {
            float up = hold(t, 0.0F, 6.0F, 12.0F, 20.0F);
            p.turn("chest", -16.0F * up, 0.0F, 0.0F).turn("head", -14.0F * up, 24.0F * sin(t * 0.7F) * up, 0.0F).turn("jaw", 18.0F * up, 0.0F, 0.0F);
            legs(p, 12.0F * up, 0.0F, 0.0F, 0.0F, 12.0F * up);
         }
         case Floor13Mobs.Gnawer.NIP -> {
            float back = hold(t, 0.0F, 7.0F, 11.0F, 13.0F), bite = hold(t, 11.0F, 13.0F, 15.0F, 20.0F);
            p.turn("jaw", 30.0F * back - 5.0F * bite, 0.0F, 0.0F).turn("neck", 12.0F * back - 12.0F * bite, 9.0F * sin(t * 1.9F) * back, 0.0F).turn("head", -14.0F * back + 8.0F * bite, 0.0F, 0.0F);
            p.move("body", 0.0F, -0.08F * back, -0.28F * back + 0.62F * bite).turn("chest", 7.0F * back - 9.0F * bite, 0.0F, 0.0F);
            legs(p, -18.0F * back + 26.0F * bite, 14.0F * back, 12.0F * back - 26.0F * bite, 0.0F, 8.0F * back);
         }
         case Floor13Mobs.Gnawer.LATCH -> {
            float flat = hold(t, 0.0F, 6.0F, 16.0F, 18.0F), fly = hold(t, 17.0F, 20.0F, 26.0F, 31.0F);
            p.move("body", 0.0F, -0.24F * flat, -0.2F * flat).turn("jaw", 20.0F * flat + 34.0F * fly, 0.0F, 0.0F).turn("chest", 5.0F * flat - 18.0F * fly, 0.0F, 0.0F).turn("tail0", 14.0F * flat - 8.0F * fly, 0.0F, 0.0F);
            legs(p, -10.0F * flat - 62.0F * fly, 24.0F * flat - 10.0F * fly, 14.0F * flat + 62.0F * fly, -12.0F * flat, 30.0F * flat);
            // the lamp dips twice
            float dip = hold(t, 3.0F, 5.0F, 5.0F, 8.0F) + hold(t, 10.0F, 12.0F, 12.0F, 15.0F);
            p.size("lamp", 1.0F, 1.0F - 0.85F * dip, 1.0F).turn("head", 22.0F * dip, 0.0F, 0.0F);
         }
         case Floor13Mobs.Gnawer.HANG -> {
            float w = sin(t * 0.9F);
            p.move("body", 0.0F, 0.75F, -0.1F).turn("body", -58.0F, 0.0F, 7.0F * w).turn("neck", 22.0F, 0.0F, 0.0F).turn("head", 26.0F, 0.0F, 11.0F * w).turn("jaw", 9.0F + 5.0F * w, 0.0F, 0.0F);
            legs(p, -52.0F, -22.0F, 26.0F + 22.0F * w, 20.0F, -8.0F);
            p.turn("tail0", 18.0F, 18.0F * w, 0.0F).turn("tail1", 8.0F, 24.0F * w, 0.0F);
         }
         case Floor13Mobs.Gnawer.BACK -> {
            float over = hold(t, 0.0F, 6.0F, 32.0F, 40.0F), kick = over * sin(t * 1.5F);
            p.turn("body", 0.0F, 0.0F, 180.0F * over).move("body", 0.0F, -0.2F * over + 0.6F * hold(t, 0.0F, 3.0F, 3.0F, 6.0F), 0.0F).turn("neck", -16.0F * over, 12.0F * kick, 0.0F).turn("jaw", 18.0F * over, 0.0F, 0.0F);
            p.turn("armL", -40.0F * kick, 0.0F, -24.0F * over).turn("armR", 40.0F * kick, 0.0F, 24.0F * over).turn("thighL", 38.0F * kick, 0.0F, -20.0F * over).turn("thighR", -38.0F * kick, 0.0F, 20.0F * over).turn("tail0", 0.0F, 26.0F * kick, 0.0F);
         }
         case Floor13Mobs.Gnawer.WALL -> {
            // up the wall and along it, flat to it as a lizard is; the wall is on its left if side is 1
            float roll = ramp(t, 0.0F, 6.0F), up = hold(t, 0.0F, 3.0F, 6.0F, 11.0F), q = t * 1.15F;
            p.turn("body", -38.0F * up, 6.0F * sin(q), side * 90.0F * roll).move("body", side * 0.06F * roll, 0.0F, 0.0F).turn("chest", 0.0F, -11.0F * sin(q), 0.0F).turn("neck", -8.0F * roll, 5.0F * sin(q), 0.0F).turn("jaw", 12.0F * roll, 0.0F, 0.0F);
            for (int i = 0; i < 4; i++) {
               boolean front = i < 2, left = i % 2 == 0;
               float a = q + (front == left ? 0.0F : Mth.PI);
               p.turn((front ? "arm" : "thigh") + (left ? "L" : "R"), -30.0F * sin(a) * roll, 0.0F, (left ? 1.0F : -1.0F) * (14.0F + 8.0F * Mth.cos(a)) * roll).turn((front ? "fore" : "shin") + (left ? "L" : "R"), 18.0F * sin(a) * roll, 0.0F, 0.0F);
            }
            p.turn("tail0", 0.0F, 12.0F * sin(q - 0.8F), 0.0F).turn("tail1", 0.0F, 16.0F * sin(q - 1.6F), 0.0F).turn("tail2", 0.0F, 18.0F * sin(q - 2.4F), 0.0F);
         }
         case Floor13Mobs.Gnawer.POUNCE -> {
            // head down on the wall, its face lifted to the hunter; it draws itself in, and lets go
            float turn = ramp(t, 0.0F, 7.0F), on = 1.0F - ramp(t, 13.0F, 16.0F), draw = hold(t, 7.0F, 11.0F, 13.0F, 15.0F), fly = hold(t, 14.0F, 17.0F, 28.0F, 36.0F);
            p.turn("body", 74.0F * turn * on - 10.0F * fly, 0.0F, side * 90.0F * (1.0F - turn)).move("body", 0.0F, 0.12F * turn * on, 0.30F * turn * on - 0.10F * draw);
            p.turn("chest", -14.0F * turn * on - 16.0F * fly, 0.0F, 0.0F).turn("neck", -26.0F * turn * on, 0.0F, 0.0F).turn("head", -26.0F * turn * on, 5.0F * sin(t * 1.7F) * draw, 0.0F).turn("jaw", 12.0F * turn * on + 34.0F * fly, 0.0F, 0.0F);
            legs(p, 16.0F * draw - 62.0F * fly, 20.0F * draw - 10.0F * fly, -18.0F * draw + 62.0F * fly, 26.0F * draw, 26.0F * turn * on);
            p.turn("tail0", -10.0F * draw - 8.0F * fly, 14.0F * sin(t * 0.8F) * on, 0.0F).turn("tail1", 0.0F, 18.0F * sin(t * 0.8F - 0.8F) * on, 0.0F);
            float dip = hold(t, 2.0F, 4.0F, 4.0F, 7.0F) + hold(t, 8.0F, 10.0F, 10.0F, 13.0F);
            p.size("lamp", 1.0F, 1.0F - 0.85F * dip, 1.0F);
         }
         default -> p.turn("head", 0.0F, 7.0F * sin(age * 0.13F) * (1.0F - walk), 0.0F);
      }
   }

   private static void hewer(DeepArt.Pose p, float age, int act, float t, float walk, float dying, int side) {
      String mine = side > 0 ? "L" : "R", other = side > 0 ? "R" : "L";
      if (act != Floor13Mobs.Hewer.HURL || dying > 0.0F || t < 11.0F || t >= 27.0F) {
         p.hide("rockL").hide("rockR");
      } else {
         float s = 0.35F + 0.65F * ramp(t, 11.0F, 17.0F);
         p.hide("rock" + other).size("rock" + mine, s, s, s);
      }
      if (dying > 0.0F) {
         // lays its head down upon its claws, the plate last, with a knock
         float f = ramp(dying, 0.0F, 0.5F), g = ramp(dying, 0.45F, 0.72F), knock = hold(dying, 0.72F, 0.76F, 0.76F, 0.84F);
         p.move("body", 0.0F, -0.52F * f, 0.0F).turn("chest", 10.0F * f, 0.0F, 0.0F).turn("neck", 20.0F * g, 0.0F, 0.0F).turn("head", 14.0F * g - 5.0F * knock, 0.0F, 9.0F * g);
         legs(p, -50.0F * f, 38.0F * f, -46.0F * f, 70.0F * f, 9.0F * f);
         p.turn("tail0", 8.0F * f, 0.0F, 0.0F);
         return;
      }
      p.turn("jaw", 2.0F + 2.0F * sin(age * 0.09F), 0.0F, 0.0F);
      if (act == FloorMob.REST) {
         p.turn("chest", 0.0F, 0.0F, 3.0F * walk * sin(age * 0.2F));
      }
      switch (act) {
         case FloorMob.SLEEP -> {
            // a miner at a face: up on the hind legs, back, and in, one blow every forty ticks
            float back = hold(age, 2.0F, 14.0F, 17.0F, 20.0F), in = hold(age, 17.0F, 20.0F, 24.0F, 36.0F);
            rear(p, 0.55F + 0.25F * back - 0.1F * in);
            p.turn("armL", -34.0F - 58.0F * back + 26.0F * in, 0.0F, 6.0F).turn("foreL", -20.0F - 20.0F * back + 26.0F * in, 0.0F, 0.0F).turn("armR", -24.0F + 8.0F * back, 0.0F, -6.0F).turn("foreR", -30.0F, 0.0F, 0.0F);
            p.turn("chest", -4.0F * back + 9.0F * in, -9.0F * back + 7.0F * in, 0.0F).turn("head", 8.0F * in, 0.0F, 0.0F);
         }
         case FloorMob.WAKE -> {
            float down = 1.0F - ramp(t, 6.0F, 18.0F), look = hold(t, 0.0F, 8.0F, 16.0F, 24.0F);
            rear(p, 0.55F * down);
            p.turn("armL", -34.0F * down, 0.0F, 0.0F).turn("armR", -24.0F * down, 0.0F, 0.0F).turn("foreL", -20.0F * down, 0.0F, 0.0F).turn("foreR", -30.0F * down, 0.0F, 0.0F).turn("head", -10.0F * look, 26.0F * look, 10.0F * look).turn("jaw", 14.0F * look, 0.0F, 0.0F);
         }
         case Floor13Mobs.Hewer.PICK -> {
            float up = hold(t, 0.0F, 9.0F, 13.0F, 16.0F), hit = hold(t, 13.0F, 16.0F, 20.0F, 26.0F);
            rear(p, 0.95F * up + 0.1F * hit);
            p.turn("arm" + mine, -108.0F * up - 18.0F * hit, 0.0F, side * 16.0F * up).turn("fore" + mine, -34.0F * up - 14.0F * hit, 0.0F, 0.0F);
            p.turn("arm" + other, -30.0F * up + 6.0F * hit, 0.0F, -side * 8.0F * up).turn("fore" + other, -24.0F * up, 0.0F, 0.0F);
            p.turn("chest", 12.0F * hit, side * (15.0F * up - 20.0F * hit), 0.0F).turn("neck", 10.0F * hit, 0.0F, 0.0F).move("body", 0.0F, 0.0F, -0.15F * up + 0.4F * hit);
         }
         case Floor13Mobs.Hewer.SPLIT -> {
            float up = hold(t, 0.0F, 12.0F, 23.0F, 26.0F), hit = hold(t, 23.0F, 26.0F, 54.0F, 64.0F), pull = hold(t, 30.0F, 34.0F, 50.0F, 56.0F) * sin(t * 0.8F);
            rear(p, 1.15F * up);
            for (int k = -1; k <= 1; k += 2) {
               String s = k > 0 ? "L" : "R";
               p.turn("arm" + s, -122.0F * up - 26.0F * hit, 0.0F, k * 9.0F * up).turn("fore" + s, -26.0F * up + 6.0F * hit, 0.0F, 0.0F);
            }
            // both claws are stuck: it heaves at them
            p.move("body", 0.0F, -0.22F * hit + 0.05F * pull, -0.2F * up + 0.32F * hit - 0.09F * pull).turn("chest", 13.0F * hit - 5.0F * pull, 0.0F, 0.0F).turn("neck", -10.0F * up + 6.0F * hit, 0.0F, 0.0F).turn("head", -10.0F * pull, 0.0F, 5.0F * pull);
            p.turn("thighL", 9.0F * pull, 0.0F, 0.0F).turn("thighR", -9.0F * pull, 0.0F, 0.0F);
         }
         case Floor13Mobs.Hewer.HURL -> {
            // one claw into the ground, a wrench, and a lump comes up on it; then high, and over the shoulder
            float lift = hold(t, 0.0F, 6.0F, 7.0F, 10.0F), dig = hold(t, 7.0F, 10.0F, 13.0F, 19.0F), pry = hold(t, 11.0F, 13.0F, 14.0F, 18.0F) * sin(t * 2.0F), high = hold(t, 14.0F, 21.0F, 24.0F, 27.5F), cast = hold(t, 24.5F, 27.5F, 31.0F, 42.0F);
            rear(p, 0.5F * lift + 1.05F * high + 0.15F * cast);
            p.turn("arm" + mine, -74.0F * lift + 6.0F * dig - 132.0F * high - 34.0F * cast, 0.0F, side * (10.0F * lift + 18.0F * high)).turn("fore" + mine, -26.0F * lift + 16.0F * dig - 44.0F * high + 10.0F * cast + 6.0F * pry, 0.0F, 0.0F);
            p.turn("arm" + other, -16.0F * high + 12.0F * cast, 0.0F, -side * (12.0F * dig + 16.0F * high)).turn("fore" + other, -20.0F * high, 0.0F, 0.0F);
            p.turn("chest", 13.0F * dig + 16.0F * cast - 6.0F * high, side * (-8.0F * dig + 20.0F * high - 26.0F * cast), side * 4.0F * pry).turn("neck", 12.0F * dig + 8.0F * cast, 0.0F, 0.0F).turn("head", -7.0F * pry, 0.0F, side * -6.0F * high);
            p.move("body", 0.0F, -0.24F * dig, 0.16F * dig - 0.30F * high + 0.45F * cast).turn("jaw", 12.0F * cast, 0.0F, 0.0F).turn("tail0", 0.0F, side * (-14.0F * high + 18.0F * cast), 0.0F);
         }
         case Floor13Mobs.Hewer.DIG -> {
            if (t >= 22.0F) {
               under(p);
               return;
            }
            // up, and down head first; the claws go like two picks, and the ground closes over it
            float up = hold(t, 0.0F, 5.0F, 6.0F, 9.0F), in = ramp(t, 6.0F, 11.0F), down = ramp(t, 8.0F, 21.0F), q = t * 1.5F;
            rear(p, 0.8F * up);
            p.turn("body", 46.0F * in, 5.0F * sin(q) * in, 0.0F).move("root", 0.0F, -3.7F * down * down, 0.5F * in);
            p.turn("armL", -96.0F * up + (-46.0F + 40.0F * sin(q)) * in, 0.0F, 16.0F * in).turn("foreL", -24.0F * up - 18.0F * sin(q) * in, 0.0F, 0.0F).turn("armR", -96.0F * up + (-46.0F - 40.0F * sin(q)) * in, 0.0F, -16.0F * in).turn("foreR", -24.0F * up + 18.0F * sin(q) * in, 0.0F, 0.0F);
            p.turn("neck", 10.0F * in, 0.0F, 0.0F).turn("head", 12.0F * in, 0.0F, 6.0F * sin(q) * in).turn("thighL", 22.0F * in + 14.0F * sin(q) * in, 0.0F, 0.0F).turn("thighR", 22.0F * in - 14.0F * sin(q) * in, 0.0F, 0.0F);
            p.turn("tail0", -20.0F * in, 10.0F * sin(q) * in, 0.0F).turn("tail1", -10.0F * in, 14.0F * sin(q - 0.8F) * in, 0.0F);
         }
         case Floor13Mobs.Hewer.RISE -> {
            if (t < 13.0F) {
               under(p);
               return;
            }
            // plate first, straight up, both claws thrown wide, and down on all four
            float out = ramp(t, 13.0F, 17.0F), high = hold(t, 13.0F, 15.0F, 18.0F, 24.0F), land = hold(t, 20.0F, 23.0F, 24.0F, 28.0F);
            rear(p, 1.25F * high);
            p.move("root", 0.0F, -3.4F * (1.0F - out) + 0.35F * high, 0.0F).turn("neck", -20.0F * high + 10.0F * land, 0.0F, 0.0F).turn("jaw", 24.0F * high, 0.0F, 0.0F).move("body", 0.0F, -0.2F * land, 0.0F);
            p.turn("armL", -84.0F * high + 8.0F * land, 0.0F, 40.0F * high).turn("armR", -84.0F * high + 8.0F * land, 0.0F, -40.0F * high).turn("foreL", -22.0F * high - 10.0F * land, 0.0F, 0.0F).turn("foreR", -22.0F * high - 10.0F * land, 0.0F, 0.0F);
            p.turn("head", 6.0F * land, 0.0F, 9.0F * sin(t * 1.4F) * land);
         }
         case Floor13Mobs.Hewer.THROAT -> {
            // the plate is thrown up and the throat is bare
            float up = hold(t, 0.0F, 4.0F, 33.0F, 40.0F), sway = sin(t * 0.4F) * up;
            rear(p, 0.4F * up);
            p.turn("neck", -36.0F * up, 5.0F * sway, 0.0F).turn("head", -42.0F * up, 0.0F, 7.0F * sway).turn("jaw", 24.0F * up, 0.0F, 0.0F);
            p.turn("armL", -24.0F * up, 0.0F, 30.0F * up).turn("armR", -24.0F * up, 0.0F, -30.0F * up).move("body", 0.0F, 0.0F, -0.35F * up);
         }
         default -> {
         }
      }
   }

   /** Beneath the ground: nothing of it is seen. */
   private static void under(DeepArt.Pose p) {
      p.move("root", 0.0F, -5.0F, 0.0F).size("root", 0.01F, 0.01F, 0.01F);
   }

   /** Up on the hind legs: 1 is as high as it goes. */
   private static void rear(DeepArt.Pose p, float much) {
      p.turn("body", -38.0F * much, 0.0F, 0.0F).move("body", 0.0F, 0.10F * much, 0.0F).turn("neck", 24.0F * much, 0.0F, 0.0F).turn("head", 8.0F * much, 0.0F, 0.0F);
      p.turn("thighL", 34.0F * much, 0.0F, 0.0F).turn("thighR", 34.0F * much, 0.0F, 0.0F).turn("shinL", 4.0F * much, 0.0F, 0.0F).turn("shinR", 4.0F * much, 0.0F, 0.0F).turn("tail0", 26.0F * much, 0.0F, 0.0F).turn("tail1", 8.0F * much, 0.0F, 0.0F);
   }

   private static void hauler(DeepArt.Pose p, float age, int act, float t, float dying, int side) {
      if (dying > 0.0F) {
         // sinks to its knees under the hump
         float f = ramp(dying, 0.0F, 0.45F), g = ramp(dying, 0.35F, 0.85F);
         p.move("body", 0.0F, -0.72F * f - 0.22F * g, 0.0F).turn("body", 6.0F * f - 4.0F * g, 0.0F, 8.0F * g).turn("neck", 20.0F * g, 0.0F, 6.0F * g).turn("head", 14.0F * g, 0.0F, 12.0F * g).turn("jaw", 9.0F * g, 0.0F, 0.0F);
         legs(p, 42.0F * f, -92.0F * f, -40.0F * f, 74.0F * f, 7.0F * g);
         return;
      }
      p.turn("jaw", 3.0F * Math.max(0.0F, sin(age * 0.14F)), 0.0F, 0.0F);
      switch (act) {
         case FloorMob.SLEEP -> {
            // stands and waits for its load, its weight on one side and then the other
            float w = sin(age * 0.025F);
            p.turn("neck", 14.0F, 6.0F * w, 0.0F).turn("head", 10.0F + 2.0F * sin(age * 0.05F), 0.0F, 0.0F).turn("body", 0.0F, 0.0F, 1.6F * w).move("body", 0.05F * w, -0.05F, 0.0F);
         }
         case FloorMob.WAKE -> {
            float up = hold(t, 0.0F, 14.0F, 22.0F, 30.0F);
            p.turn("neck", -16.0F * up, 14.0F * sin(t * 0.24F) * up, 0.0F).turn("head", -10.0F * up, 0.0F, 0.0F).turn("chest", -5.0F * up, 0.0F, 0.0F).move("body", 0.0F, 0.10F * up, 0.0F);
         }
         case Floor13Mobs.Hauler.SWEEP -> {
            // it looks over the shoulder the sled will come by, sets its feet, and throws its hips
            float look = hold(t, 0.0F, 10.0F, 25.0F, 30.0F), pull = hold(t, 14.0F, 26.0F, 27.0F, 30.0F), hurl = hold(t, 26.0F, 32.0F, 37.0F, 48.0F);
            p.turn("neck", -4.0F * look, side * 38.0F * look - side * 26.0F * hurl, 0.0F).turn("head", 0.0F, side * 30.0F * look - side * 12.0F * hurl, 0.0F);
            p.move("body", side * -0.12F * pull + side * 0.24F * hurl, -0.24F * look, 0.12F * pull).turn("body", 0.0F, side * 13.0F * pull - side * 22.0F * hurl, side * -5.0F * pull + side * 9.0F * hurl).turn("chest", 0.0F, side * -6.0F * pull + side * 11.0F * hurl, 0.0F);
            legs(p, 9.0F * look, -12.0F * look, -9.0F * look, 13.0F * look, 9.0F * look);
            p.turn("tail0", 0.0F, side * 30.0F * hurl, 0.0F);
         }
         case Floor13Mobs.Hauler.TRAMPLE -> {
            float lean = hold(t, 0.0F, 14.0F, 22.0F, 26.0F), run = hold(t, 23.0F, 26.0F, 40.0F, 50.0F), beat = sin(t * 0.85F);
            p.turn("neck", 18.0F * lean + 9.0F * run, 0.0F, 0.0F).turn("head", 8.0F * lean, 0.0F, 0.0F).turn("body", 6.0F * lean + 3.0F * beat * run, 0.0F, 0.0F).move("body", 0.0F, -0.18F * lean + 0.10F * beat * run, -0.26F * lean + 0.2F * run);
            legs(p, -14.0F * lean, 8.0F * lean, 24.0F * lean, -10.0F * lean, 0.0F);
            // it scrapes with one foot before it goes
            float scrape = hold(t, 6.0F, 10.0F, 16.0F, 20.0F) * sin(t * 0.9F);
            p.turn("armL", -14.0F * Math.max(0.0F, scrape), 0.0F, 0.0F).turn("foreL", 24.0F * scrape, 0.0F, 0.0F);
         }
         case Floor13Mobs.Hauler.SIT -> {
            float up = hold(t, 0.0F, 17.0F, 21.0F, 25.0F), down = hold(t, 22.0F, 25.0F, 33.0F, 42.0F);
            p.turn("body", -27.0F * up + 3.0F * down, 0.0F, 0.0F).move("body", 0.0F, 0.42F * up - 0.62F * down, -0.2F * up).turn("neck", 11.0F * up + 14.0F * down, 0.0F, 0.0F).turn("jaw", 14.0F * up, 0.0F, 0.0F);
            legs(p, -40.0F * up + 34.0F * down, 46.0F * up - 74.0F * down, 24.0F * up - 32.0F * down, 6.0F * up + 58.0F * down, 6.0F * up + 9.0F * down);
         }
         case Floor13Mobs.Hauler.CAST -> {
            // it leans back until the traces hang, and throws its whole weight into the yoke: the sled bucks behind it
            float back = hold(t, 2.0F, 20.0F, 26.0F, 29.0F), jerk = hold(t, 27.0F, 30.0F, 33.0F, 45.0F), w = sin(t * 0.9F) * hold(t, 14.0F, 18.0F, 24.0F, 28.0F);
            p.move("body", 0.0F, -0.30F * back - 0.16F * jerk, -0.55F * back + 0.62F * jerk).turn("body", -7.0F * back + 11.0F * jerk, 0.0F, 1.6F * w).turn("chest", -4.0F * back + 6.0F * jerk, 0.0F, 0.0F);
            p.turn("neck", -15.0F * back + 25.0F * jerk, 0.0F, 0.0F).turn("head", -8.0F * back + 12.0F * jerk, 0.0F, 0.0F).turn("jaw", 16.0F * jerk, 0.0F, 0.0F);
            legs(p, -22.0F * back + 26.0F * jerk, 10.0F * back - 24.0F * jerk, -20.0F * back + 24.0F * jerk, 30.0F * back - 8.0F * jerk, 7.0F * back);
            p.turn("tail0", -9.0F * back + 15.0F * jerk, 0.0F, 0.0F);
         }
         case Floor13Mobs.Hauler.WHEEL -> {
            // round on its forefeet, leaning into the turn; then it crouches behind what it pulls and looks back over it
            float set = hold(t, 0.0F, 9.0F, 13.0F, 17.0F), round = hold(t, 12.0F, 17.0F, 29.0F, 35.0F), low = hold(t, 30.0F, 38.0F, 64.0F, 72.0F), beat = sin(t * 1.0F) * round, peek = sin(t * 0.11F);
            p.move("body", side * 0.16F * round, -0.20F * set - 0.10F * round - 0.42F * low, 0.0F).turn("body", 3.0F * beat, side * -9.0F * round, side * 8.0F * round).turn("chest", 0.0F, side * -8.0F * round, 0.0F);
            p.turn("neck", 6.0F * low, side * 34.0F * set - side * 24.0F * round + side * 44.0F * low, 0.0F).turn("head", -6.0F * low, side * 26.0F * set - side * 10.0F * round + side * (34.0F + 6.0F * peek) * low, 0.0F);
            legs(p, 24.0F * low, -46.0F * low, -22.0F * low, 42.0F * low, 8.0F * set + 8.0F * low);
            p.turn("armL", -16.0F * beat, 0.0F, 9.0F * round).turn("armR", 16.0F * beat, 0.0F, -9.0F * round).turn("foreL", 14.0F * Math.max(0.0F, beat), 0.0F, 0.0F).turn("foreR", 14.0F * Math.max(0.0F, -beat), 0.0F, 0.0F);
            p.turn("thighL", 18.0F * beat, 0.0F, 0.0F).turn("thighR", -18.0F * beat, 0.0F, 0.0F);
         }
         case Floor13Mobs.Hauler.JOLT -> {
            float r = hold(t, 0.0F, 4.0F, 28.0F, 40.0F);
            p.turn("body", 5.0F * r, 0.0F, side * 10.0F * r + 2.0F * sin(t * 0.5F) * r).move("body", side * -0.18F * r, -0.4F * r, 0.15F * r).turn("neck", 13.0F * r, 14.0F * sin(t * 0.3F) * r, 0.0F).turn("head", 9.0F * r, 0.0F, 9.0F * r).turn("jaw", 13.0F * r, 0.0F, 0.0F);
            legs(p, 24.0F * r, -44.0F * r, -9.0F * r, 18.0F * r, 6.0F * r);
         }
         default -> {
         }
      }
   }

   private static void glut(DeepArt.Pose p, float age, int act, float t, float dying, int side) {
      // light that runs through it: bone by bone from the rump (0) to the throat (7)
      float[] shine = new float[8];
      float beat = age * 0.05F % 14.0F;
      if (act != FloorMob.SLEEP) {
         for (int i = 0; i < 8; i++) {
            shine[i] = 0.25F * Math.max(0.0F, 1.0F - Math.abs(beat - i));
         }
      }
      float slosh = sin(age * 0.09F);
      p.size("body", 1.0F + 0.012F * slosh, 1.0F - 0.014F * slosh, 1.0F);
      p.size("drip", 1.0F, 0.7F + 0.5F * Math.max(0.0F, sin(age * 0.07F)), 1.0F);
      if (dying > 0.0F) {
         // the light goes out of it from the head back, and it sinks into what it was
         float f = ramp(dying, 0.0F, 0.8F), s = 1.0F - 0.5F * f;
         p.size("body", s, 1.0F - 0.66F * f, 1.0F - 0.2F * f).move("body", 0.0F, -1.15F * f, 0.0F).turn("neck", 16.0F * f, 22.0F * f, 0.0F).turn("head", 9.0F * f, 16.0F * f, 9.0F * f);
         legs(p, 24.0F * f, -30.0F * f, -20.0F * f, 34.0F * f, 28.0F * f);
         for (int i = 0; i < 8; i++) {
            shine[i] = Math.max(0.0F, 1.0F - Math.abs(dying * 11.0F - (7 - i)) * 0.6F);
         }
      }
      switch (dying > 0.0F ? -1 : act) {
         case FloorMob.SLEEP -> {
            float b = sin(age * 0.035F);
            p.move("body", 0.0F, -0.42F + 0.03F * b, 0.0F).size("body", 1.0F + 0.018F * b, 1.0F + 0.022F * b, 1.0F).turn("neck", 14.0F, 28.0F, 0.0F).turn("head", 8.0F, 20.0F, 7.0F);
            legs(p, 24.0F, -26.0F, -24.0F, 40.0F, 20.0F);
            p.turn("tail0", 5.0F, 26.0F, 0.0F).turn("tail1", 0.0F, 34.0F, 0.0F).turn("tail2", 0.0F, 30.0F, 0.0F);
         }
         case FloorMob.WAKE -> {
            float down = 1.0F - ramp(t, 4.0F, 28.0F), look = hold(t, 12.0F, 20.0F, 26.0F, 34.0F);
            p.move("body", 0.0F, -0.42F * down, 0.0F).turn("neck", 14.0F * down - 14.0F * look, 28.0F * down, 0.0F).turn("head", -9.0F * look, 20.0F * down + 16.0F * sin(t * 0.5F) * look, 0.0F);
            legs(p, 24.0F * down, -26.0F * down, -24.0F * down, 40.0F * down, 20.0F * down);
            for (int i = 0; i < 8; i++) {
               shine[i] = Math.max(0.0F, 1.0F - Math.abs(t * 0.36F - i));
            }
         }
         case Floor13Mobs.Glut.BUTT -> {
            // the head is drawn back into the folds of the neck
            float back = hold(t, 0.0F, 11.0F, 15.0F, 18.0F), hit = hold(t, 15.0F, 18.0F, 21.0F, 28.0F);
            p.move("head", 0.0F, 0.06F * back, -0.75F * back + 0.45F * hit).move("neck", 0.0F, 0.1F * back, -0.3F * back + 0.3F * hit).turn("neck", -10.0F * back + 6.0F * hit, 0.0F, 0.0F).turn("head", 14.0F * back - 9.0F * hit, 0.0F, 0.0F);
            p.move("body", 0.0F, -0.1F * back, -0.3F * back + 0.62F * hit).turn("chest", -4.0F * back + 6.0F * hit, 0.0F, 0.0F);
            legs(p, -9.0F * back + 14.0F * hit, 0.0F, 9.0F * back - 16.0F * hit, 0.0F, 0.0F);
         }
         case Floor13Mobs.Glut.SPILL -> {
            // from the belly to the throat: go in
            float gulp = hold(t, 8.0F, 17.0F, 21.0F, 24.0F), out = hold(t, 22.0F, 24.0F, 32.0F, 40.0F);
            for (int i = 0; i < 8; i++) {
               shine[i] = t < 24.0F ? Math.max(0.0F, 1.2F - Math.abs(2.0F + t * 0.25F - i) * 0.8F) : i == 7 ? out : 0.0F;
            }
            p.turn("neck", -24.0F * gulp + 14.0F * out, 0.0F, 0.0F).turn("head", -16.0F * gulp - 5.0F * out, 0.0F, 0.0F).turn("jaw", 9.0F * gulp + 38.0F * out, 0.0F, 0.0F).move("body", 0.0F, 0.0F, -0.2F * gulp + 0.25F * out);
            p.size("neck", 1.0F + 0.2F * gulp, 1.0F + 0.2F * gulp, 1.0F).size("drip", 1.0F + 2.0F * out, 1.0F + 2.5F * out, 1.0F + 2.0F * out);
         }
         case Floor13Mobs.Glut.BELLY -> {
            // from the throat to the belly, and it rears: go out
            float up = hold(t, 2.0F, 20.0F, 27.0F, 31.0F), flat = hold(t, 28.0F, 31.0F, 56.0F, 66.0F);
            for (int i = 0; i < 8; i++) {
               shine[i] = t < 31.0F ? Math.max(0.0F, 1.2F - Math.abs(7.0F - Math.min(4.6F, t * 0.23F) - i) * 0.8F) : 0.0F;
            }
            p.turn("body", -30.0F * up, 0.0F, 0.0F).move("body", 0.0F, 0.55F * up - 0.72F * flat, -0.3F * up).turn("neck", 14.0F * up + 12.0F * flat, 0.0F, 0.0F).turn("head", 11.0F * up + 6.0F * flat, 0.0F, 0.0F);
            p.size("body", 1.0F + 0.10F * flat, 1.0F - 0.13F * flat, 1.0F + 0.04F * flat);
            legs(p, -44.0F * up - 26.0F * flat, 32.0F * up + 9.0F * flat, 26.0F * up + 18.0F * flat, 4.0F * up, 8.0F * up + 34.0F * flat);
         }
         case Floor13Mobs.Glut.GULP -> {
            // the mouth opens far too wide, the neck draws in, and all of it goes forward at once; its light goes out meanwhile
            float open = hold(t, 0.0F, 13.0F, 19.0F, 21.0F), snap = hold(t, 17.5F, 20.0F, 22.0F, 35.0F), shake = sin(t * 2.2F) * open;
            java.util.Arrays.fill(shine, 0.0F);
            shine[7] = 0.9F * open;
            p.turn("neck", -20.0F * open + 13.0F * snap, 0.0F, 1.5F * shake).turn("head", -26.0F * open + 6.0F * snap, 0.0F, 0.0F).turn("jaw", 58.0F * open + 6.0F * snap, 0.0F, 0.0F);
            p.move("neck", 0.0F, 0.0F, -0.32F * open + 0.45F * snap).move("head", 0.0F, 0.0F, -0.30F * open + 0.75F * snap).size("head", 1.0F + 0.35F * open, 1.0F + 0.35F * open, 1.0F);
            p.move("body", 0.0F, -0.12F * open, -0.35F * open + 0.75F * snap).turn("chest", -7.0F * open + 8.0F * snap, 0.0F, 0.0F).size("body", 1.0F - 0.05F * open, 1.0F - 0.05F * open, 1.0F);
            legs(p, -14.0F * open + 20.0F * snap, 6.0F * open, 12.0F * open - 22.0F * snap, 0.0F, 8.0F * open);
         }
         case Floor13Mobs.Glut.FULL -> {
            // a swelling goes down the neck; then the belly is full and kicks, and at the end it all comes up again
            float down = hold(t, 0.0F, 3.0F, 6.0F, 11.0F), full = ramp(t, 5.0F, 12.0F), up = ramp(t, 32.0F, 43.0F), kick = sin(t * 1.3F) * full, q = Math.abs(sin(t * 0.55F));
            for (int i = 0; i < 8; i++) {
               float at = t < 12.0F ? 7.0F - t * 0.4F : t < 32.0F ? 2.6F : 2.6F + (t - 32.0F) * 0.42F;
               shine[i] = Math.max(0.0F, 1.25F - Math.abs(at - i) * 0.6F) * (0.65F + 0.35F * q);
            }
            p.size("neck", 1.0F + 0.32F * down + 0.28F * up, 1.0F + 0.32F * down + 0.28F * up, 1.0F).size("body", 1.0F + 0.13F * full + 0.03F * kick, 1.0F + 0.09F * full - 0.03F * kick, 1.0F + 0.04F * full);
            p.turn("neck", -22.0F * down - 26.0F * up, 5.0F * kick, 0.0F).turn("head", -12.0F * down - 14.0F * up, 0.0F, 4.0F * kick).turn("jaw", 6.0F * full + 14.0F * up, 0.0F, 0.0F);
            p.turn("body", -5.0F * up, 0.0F, 3.0F * kick).move("body", 0.05F * kick, -0.10F * full + 0.08F * q * full, -0.35F * up);
            legs(p, 10.0F * full, -12.0F * full, -10.0F * full, 14.0F * full, 14.0F * full);
            p.turn("tail0", 0.0F, 14.0F * kick, 0.0F);
         }
         case Floor13Mobs.Glut.SPIT -> {
            float out = 1.0F - ramp(t, 6.0F, 22.0F), go = ramp(t, 0.0F, 2.0F) * out;
            shine[7] = out;
            shine[6] = 0.6F * out;
            p.turn("neck", 20.0F * go, 0.0F, 0.0F).turn("head", -12.0F * go, 0.0F, 0.0F).turn("jaw", 52.0F * go, 0.0F, 0.0F).move("neck", 0.0F, 0.0F, 0.3F * go).move("head", 0.0F, 0.0F, 0.35F * go).move("body", 0.0F, -0.1F * go, 0.5F * go);
            p.size("neck", 1.0F + 0.2F * go, 1.0F + 0.2F * go, 1.0F).size("body", 1.0F - 0.08F * go, 1.0F - 0.05F * go, 1.0F).size("drip", 1.0F + 2.0F * out, 1.0F + 2.6F * out, 1.0F + 2.0F * out);
            legs(p, 16.0F * go, 0.0F, -18.0F * go, 0.0F, 6.0F * go);
         }
         case Floor13Mobs.Glut.CHOKE -> {
            // it hangs its head and coughs, and its light stutters
            float low = hold(t, 0.0F, 5.0F, 34.0F, 44.0F), cough = low * Math.max(0.0F, sin(t * 0.7F)), w = sin(t * 2.6F) * low;
            for (int i = 0; i < 8; i++) {
               shine[i] = i > 4 ? cough : 0.0F;
            }
            p.turn("neck", 22.0F * low - 20.0F * cough, 4.0F * w, 0.0F).turn("head", 16.0F * low - 22.0F * cough, 0.0F, 5.0F * w).turn("jaw", 20.0F * low + 26.0F * cough, 0.0F, 0.0F);
            p.move("body", 0.0F, -0.34F * low + 0.12F * cough, -0.2F * low - 0.15F * cough).turn("body", 4.0F * low - 5.0F * cough, 0.0F, 1.5F * w).turn("chest", 5.0F * low - 9.0F * cough, 0.0F, 0.0F);
            legs(p, 26.0F * low, -34.0F * low, -18.0F * low, 30.0F * low, 14.0F * low);
            p.size("drip", 1.0F + low, 1.0F + 1.8F * low, 1.0F + low);
         }
         case Floor13Mobs.Glut.ROLL -> {
            // it draws in its feet and rocks away, goes over and over like a cask, comes up on its side and drops on its belly
            float tuck = hold(t, 8.0F, 20.0F, 44.0F, 54.0F), rock = hold(t, 12.0F, 21.0F, 24.0F, 28.0F), over = ramp(t, 26.0F, 45.0F), tip = hold(t, 45.0F, 51.0F, 55.0F, 60.0F), flat = hold(t, 57.0F, 60.0F, 78.0F, 88.0F);
            float round = -360.0F * over * side, hump = t > 26.0F && t < 45.0F ? (1.0F - Mth.cos(over * Mth.TWO_PI)) * 0.5F : 0.0F;
            for (int i = 0; i < 8; i++) {
               shine[i] = t < 60.0F ? 0.75F * tuck * Math.abs(sin(t * 0.3F + i * 0.8F)) : 0.0F;
            }
            p.turn("body", 0.0F, 0.0F, round + side * 17.0F * rock - side * 34.0F * tip).move("body", 0.0F, -0.5F * tuck + 0.75F * hump + 0.40F * tip - 0.66F * flat, 0.0F);
            p.turn("neck", 16.0F * tuck + 10.0F * flat, 0.0F, 0.0F).turn("head", 18.0F * tuck + 5.0F * flat, 0.0F, 0.0F).move("head", 0.0F, 0.0F, -0.35F * tuck).turn("tail0", 12.0F * tuck, 24.0F * tuck, 0.0F).turn("tail1", 0.0F, 34.0F * tuck, 0.0F).turn("tail2", 0.0F, 30.0F * tuck, 0.0F);
            p.size("body", 1.0F + 0.10F * flat, 1.0F - 0.13F * flat, 1.0F + 0.03F * flat);
            legs(p, 48.0F * tuck - 22.0F * flat, -70.0F * tuck + 8.0F * flat, -44.0F * tuck + 16.0F * flat, 72.0F * tuck, -8.0F * tuck + 32.0F * flat);
         }
         case Floor13Mobs.Glut.SEAM -> {
            float r = 1.0F - ramp(t, 6.0F, 24.0F), w = sin(t * 1.1F) * r;
            p.turn("body", 0.0F, 7.0F * w, 6.0F * w).turn("neck", -20.0F * r, 0.0F, 0.0F).turn("head", -14.0F * r, 12.0F * w, 0.0F).turn("jaw", 28.0F * r, 0.0F, 0.0F).size("body", 1.0F + 0.18F * r, 1.0F + 0.08F * r, 1.0F);
            java.util.Arrays.fill(shine, r);
         }
         default -> {
         }
      }
      for (int i = 0; i < 8; i++) {
         float s = shine[i];
         String wave = "wave" + i;
         if (s < 0.06F) {
            p.hide(wave);
         } else {
            float in = 0.985F + 0.02F * Math.min(1.0F, s);
            p.size(wave, in, in, 0.3F + 1.5F * Math.min(1.0F, s));
         }
      }
   }
}
