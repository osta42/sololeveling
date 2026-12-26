package com.sololeveling.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.sololeveling.FloorMob;
import com.sololeveling.FloorProp;
import com.sololeveling.Floor02Mobs.Bedridden;
import com.sololeveling.Floor02Mobs.Sister;
import com.sololeveling.Floor02Mobs.Snuffer;
import com.sololeveling.Floor02Mobs.Turner;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/** How floor 2 moves (docs/floors/02-long-ward.md): curtains and the shadows on them, lamps that go out, and those in the ward. */
final class Floor02Art extends FloorArt {
   private static final int DAZED = 40;
   private static final int[] WARDS = {2, 3, 4, 7, 8, 9, 12, 13, 14};
   /** Things whose state holds many switches: each switch is eased by itself. */
   private static final Map<FloorProp, Ease> EASED = new WeakHashMap<>();
   /** How dark the moment has made the air, from 0 to 1. */
   private static float dark;

   private static final class Ease {
      final float[] v = new float[32];
      float last = -1;
      float dt;

      void at(float age) {
         this.dt = this.last < 0 ? 1000 : Math.clamp(age - this.last, 0, 20);
         this.last = age;
      }

      float to(int i, boolean on, float ticks) {
         float step = this.dt / ticks;
         this.v[i] = on ? Math.min(1, this.v[i] + step) : Math.max(0, this.v[i] - step);
         return this.v[i];
      }
   }

   private static float smooth(float x) {
      return x * x * (3 - 2 * x);
   }

   // ---------------------------------------------------------------- the air

   @Override
   int fog() {
      return 0x0D0B09;
   }

   @Override
   float fogNear() {
      return 40 - 16 * dark;
   }

   @Override
   float fogFar() {
      return 230 - 80 * dark;
   }

   @Override
   void light(float lit, float sky, Vector3f colours) {
      colours.set(0.27F + 1.00F * lit, 0.25F + 0.80F * lit, 0.24F + 0.55F * lit);
   }

   // ---------------------------------------------------------------- things

   @Override
   void pose(FloorProp prop, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int state, float since) {
      switch (shape) {
         case "hall" -> hall(prop, p, age, state);
         case "front" -> front(prop, p, age, state, since);
         case "great" -> great(p, age, state, since);
         case "board" -> board(prop, p, age, state, since);
         case "arc", "line", "ring" -> warning(shape, p, state, since);
         case "lane" -> {
            float in = ramp(since, 0, 7);
            p.size("e", in, 1, in);
            for (int i = 0; i < 8; i++) {
               // the arrows run ahead, faster as it comes near
               float at = (since * (0.05F + since * 0.004F) + i / 8.0F) % 1.0F;
               float grow = in * (0.55F + 0.45F * sin((float)Math.PI * at));
               p.move("v" + i, 0, 0, (at * 8 - i) * 2.875F - 0.4F).size("v" + i, grow, 1, grow);
            }
         }
         case "hatch" -> {
            float in = ramp(since, 0, 8), full = ramp(since, 4, 24);
            p.size("e", 1, 1, in);
            for (int i = 0; i < 7; i++) {
               p.size("h" + i, 0.35F + 1.0F * full, 1, ramp(since, i, 9 + i));
            }
         }
         case "hush" -> {
            // its size is that of the whole wave: undo it for the height
            float r = Math.clamp((since + 0.5F) * 0.75F / 12, 0.02F, 1);
            p.size("wave", r, 1 / prop.size() * (1 - 0.6F * ramp(since, 11, 16)), r);
            p.turn("wave", 0, since * 2, 0);
         }
         case "cone" -> {
            float down = ramp(since, 17, 24.5F), up = ramp(since, 32, 42), r = 0.3F + 0.7F * ramp(since, 0, 22);
            p.move("cone", 0, 9.5F * (1 - down * down) + 10 * up * up, 0).size("cone", r, r, r);
            if (since < 6) {
               p.hide("cone");
            }
         }
         case "wreck" -> {
            float in = ramp(since, 0, 5), gone = ramp(since, 840, 900);
            p.size("wreck", 0.7F + 0.3F * in, in * (1 - gone) + 0.02F, 0.7F + 0.3F * in);
         }
         case "bedfall" -> {
            if (since < 21) {
               p.hide("bed");
            } else {
               float fall = Math.clamp((since - 21) / 7, 0, 1), rock = hold(since, 28, 31, 33, 40), gone = ramp(since, 56, 70);
               p.move("bed", 0, 11 * (1 - fall * fall) - 1.3F * gone, 0).turn("bed", 40 * (1 - fall) + 5 * rock, 60 * (1 - fall), -22 * (1 - fall) - 4 * rock);
            }
         }
         case "low" -> {
            // its height is its own, whatever its size: an ankle's. The bar goes round when the pole does
            boolean twice = (state & 1) != 0;
            float in = ramp(since, 0, 6), h = 1 / Math.max(0.1F, prop.size()), way = 180 * (ramp(since, 19, 27) - (twice ? ramp(since, 33, 41) : 0));
            float beat = 1 + 0.35F * hold(since, 13, 18, 20, 24) + (twice ? 0.35F * hold(since, 28, 32, 34, 38) : 0);
            p.size("wall", in, h * beat, in).size("bar", in, h, 0.3F + 0.7F * in).turn("bar", 0, -90 + way, 0);
         }
         case "bundle" -> {
            float far = (state & 511) / 10.0F, ticks = Math.max(1, state >> 9 & 63), up = (state >> 15) / 8.0F - 6, f = Math.clamp(since / ticks, 0, 1);
            if (f < 1) {
               p.hide("burst");
               p.move("roll", 0, 3.4F * (1 - f) + up * f + 4 * f * (1 - f) * (1 + 0.1F * far), 0.8F * (1 - f) + far * f).turn("roll", since * 31, 9 * sin(since * 0.6F), 0);
            } else {
               float open = ramp(since, ticks, ticks + 5), gone = ramp(since, ticks + 44, ticks + 58), s = (0.4F + 0.6F * open) * (1 - 0.9F * gone);
               p.hide("roll").move("burst", 0, up, far).size("burst", s, Math.max(0.05F, (1.8F - 0.8F * open) * (1 - gone)), s);
            }
         }
         case "oil" -> {
            float far = (state & 511) / 10.0F, ticks = Math.max(1, state >> 9 & 63), up = (state >> 15) / 8.0F - 6, f = Math.clamp(since / ticks, 0, 1);
            if (f < 1) {
               p.hide("pool");
               for (int i = 0; i < 12; i++) {
                  p.hide("f" + i);
               }
               float wob = 1 + 0.2F * sin(since * 1.7F);
               p.move("drop", 0, 1.5F * (1 - f) + up * f + 4 * f * (1 - f) * (0.8F + 0.06F * far), 0.7F * (1 - f) + far * f).turn("drop", -40 + 90 * f, 0, since * 24).size("drop", wob, 2 - wob, 1.2F);
            } else {
               p.hide("drop");
               float out = ramp(since, ticks, ticks + 6), gone = ramp(since, ticks + 72, ticks + 90), s = 0.15F + 0.85F * out;
               p.move("pool", 0, up, far).size("pool", s * (1 - 0.4F * gone), 1, s * (1 - 0.4F * gone));
               for (int i = 0; i < 12; i++) {
                  float lick = 0.75F + 0.35F * sin(since * 0.55F + i * 2.1F) + 0.2F * sin(since * 0.93F + i), grow = ramp(since, ticks + i * 0.4F, ticks + 6 + i * 0.4F) * (1 - ramp(since, ticks + 58 + i * 2, ticks + 70 + i * 1.6F));
                  p.move("f" + i, 0, up, far).size("f" + i, 0.4F + 0.6F * grow, Math.max(0.02F, lick * grow), 0.4F + 0.6F * grow).turn("f" + i, 6 * sin(since * 0.31F + i), 0, 9 * sin(since * 0.37F + i * 1.3F));
               }
            }
         }
         case "cot" -> {
            float far = (state & 511) / 10.0F, ticks = Math.max(1, state >> 9 & 63), f = Math.clamp((since - 21) / ticks, 0, 1), go = 1 - (1 - f) * (1 - f);
            float pull = ramp(since, 6, 20) * (1 - ramp(since, 21, 25)), stop = hold(since, 21 + ticks - 2, 21 + ticks, 21 + ticks + 1, 21 + ticks + 9), gone = ramp(since, ticks + 118, ticks + 131), shake = f > 0 && f < 1 ? sin(since * 2.3F) : 0;
            p.move("cot", 0.02F * sin(since * 1.9F) * pull, 0.03F * Math.abs(shake) - 1.2F * gone, far * go + 0.12F * pull).turn("cot", 7 * stop - 4 * ramp(since, 21, 23) * (1 - f), 2.2F * shake + 1.2F * sin(since * 1.7F) * pull, 1.5F * shake);
         }
         case "shade" -> {
            // it stands up out of the floor (0), or is what is left where she was (1)
            float s = state == 0 ? ramp(since, 1, 13) : 1 - ramp(since, 3, 22), thin = state == 0 ? 1 : 0.4F + 0.6F * s;
            p.size("shade", thin, Math.max(0.02F, s), 1).turn("shade", 0, 0, 2.5F * sin(since * 0.6F) * (1.2F - s)).size("stain", 0.3F + 0.7F * s, 1, 0.3F + 0.7F * s);
         }
         default -> {
         }
      }
   }

   /** The colour of a warning in its state's lowest bits, its length above them: its edge is there at once, its inside fills. */
   private static void warning(String shape, DeepArt.Pose p, int state, float since) {
      String[] all = {"a", "w", "o"};
      int c = Math.min(2, state & 3);
      for (int i = 0; i < 3; i++) {
         if (i != c) {
            p.hide(all[i]);
         }
      }
      float full = Math.clamp(since / Math.max(1, state >> 2), 0, 1), in = ramp(since, 0, 4), beat = 1 + 0.02F * sin(since * 1.3F);
      if (shape.equals("line")) {
         p.size(all[c] + "e", in, 1, in).size(all[c] + "f", 1, 1, Math.max(0.02F, full));
      } else {
         p.size(all[c] + "e", in * beat, 1, in * beat).size(all[c] + "f", Math.max(0.02F, full), 1, Math.max(0.02F, full));
      }
   }

   private static void front(FloorProp prop, DeepArt.Pose p, float age, int state, float since) {
      float seed = (float)(prop.getZ() * 1.7 + prop.getX());
      if (state != 2) {
         p.hide("fallen");
      }
      if (state != 3) {
         p.hide("hand");
      }
      float breath = 0.8F * sin(age * 0.045F + seed), hit = 0;
      switch (state) {
         case 0 -> hit = 9 * sin(since * 0.7F) * (1 - ramp(since, 0, 26));
         case 1 -> {
            float open = ramp(since, 0, 10), swing = sin(since * 0.45F) * 5 * (1 - ramp(since, 8, 40));
            for (String half : new String[] {"cl", "cr"}) {
               p.size(half, 1 - 0.8F * open, 1, 1 + 1.6F * open).turn(half, swing, 0, 0);
            }
            return;
         }
         case 2 -> {
            float fall = Math.clamp(since / 7, 0, 1);
            if (fall >= 1) {
               p.hide("cl").hide("cr");
            } else {
               p.move("cl", 0, -2.7F * fall * fall, 0.4F * fall).size("cl", 1, 1 - 0.7F * fall, 1).turn("cl", -20 * fall, 0, -14 * fall);
               p.move("cr", 0, -2.7F * fall * fall, 0.5F * fall).size("cr", 1, 1 - 0.7F * fall, 1).turn("cr", -26 * fall, 0, 10 * fall);
            }
            float lie = ramp(since, 3, 10);
            p.size("fallen", 0.6F + 0.4F * lie, Math.max(0.05F, lie * (1.4F - 0.4F * ramp(since, 8, 20))), 0.5F + 0.5F * lie);
            return;
         }
         case 3 -> {
            // it grows as it comes nearer to the cloth, then closes
            float grow = ramp(since, 0, 23), close = ramp(since, 23, 27), gone = ramp(since, 32, 40);
            float s = (0.25F + 0.95F * grow) * (1 - 0.95F * gone);
            p.size("hand", s, s, 1).move("hand", 0.12F * sin(since * 0.3F), 0, 0).turn("hand", 0, 0, 5 * sin(since * 0.21F));
            p.size("fingers", 1 + 0.12F * sin(since * 0.5F) - 0.35F * close, 1 - 0.55F * close, 1);
            hit = 6 * hold(since, 22, 25, 26, 36);
         }
         default -> p.mode("cl", 1).mode("cr", 1);
      }
      p.turn("cl", breath + hit, 0, 0.3F * breath).turn("cr", 0.8F * breath + hit, 0, -0.3F * breath);
   }

   private static void great(DeepArt.Pose p, float age, int state, float since) {
      for (int i = 0; i < 28; i++) {
         boolean west = i < 14;
         int n = west ? i : 27 - i;
         // the one nearest the middle runs first and farthest
         float t = state == 2 ? 1 : ramp(since, (13 - n) * 1.1F, 26 + (13 - n) * 1.1F), shut = state == 0 ? 1 - t : t;
         float home = -202.5F + n * 15, drawn = -203 + n * 2.7F, dx = (drawn - home) / 16 * (1 - shut);
         float ripple = state != 1 ? 0 : (float)Math.exp(-since * 0.04F) * 5, sway = 0.5F * sin(age * 0.03F + i * 0.5F) + ripple * sin(since * 0.35F - n * 0.6F);
         p.move("g" + i, west ? dx : -dx, 0, 0).size("g" + i, 0.3F + 0.7F * shut, 1, 2.2F - 1.2F * shut).turn("g" + i, sway, 0, 0);
      }
      if (state == 2 && since < 56) {
         float go = since / 56;
         p.move("sis", -11 + 22 * go, 0.12F * sin(since * 0.11F), 0).turn("sis", 0, 0, 1.2F * sin(since * 0.16F));
      } else {
         p.hide("sis");
      }
   }

   private static void board(FloorProp prop, DeepArt.Pose p, float age, int state, float since) {
      Ease e = EASED.computeIfAbsent(prop, k -> new Ease());
      e.at(age);
      for (int i = 0; i < 15; i++) {
         float down = e.to(i, (state & 1 << i) != 0, 7);
         p.size("s" + i, 1, Math.max(0.05F, down * down), 1);
         if (down >= 1) {
            p.hide("n" + i);
         }
      }
      p.size("s15", 1, 0.05F, 1);
      if ((state & 1 << 16) != 0 && since > 20) {
         p.mode("small", 1);
      } else if ((state & 1 << 15) != 0 && !still()) {
         boolean off = since > 2 && since < 8;
         if (off) {
            p.mode("small", 1);
            for (int i = 0; i < 16; i++) {
               p.mode("n" + i, 1);
            }
         }
      }
   }

   /** Someone asked their game for no flicker. */
   private static boolean still() {
      return Minecraft.getInstance() != null && Minecraft.getInstance().options.screenEffectScale().get() <= 0.0;
   }

   private static void hall(FloorProp prop, DeepArt.Pose p, float age, int state) {
      Ease e = EASED.computeIfAbsent(prop, k -> new Ease());
      e.at(age);
      Vec3 eye = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
      double ex = eye.x - prop.getX(), ey = eye.y - prop.getY(), ez = eye.z - prop.getZ();
      int out = state & 0x1FFF, dim = state >> 13 & 15;
      float stand = smooth(e.to(13, (state & 1 << 17) != 0, 9)), heads = smooth(e.to(14, (state & 1 << 18) != 0, 12));
      dark = smooth(e.to(15, Integer.bitCount(out) >= 9, 60));
      for (int i = 0; i < 13; i++) {
         int bay = i + 2;
         float off = e.to(i, (out & 1 << i) != 0, 5);
         String lamp = "l" + bay;
         boolean gone = off > 0.55F;
         if (dim == bay && (state & 1 << 19) != 0 && !still()) {
            gone |= (int)(age / 5) % 2 == 0;
         }
         p.mode(lamp, gone ? 1 : 0);
         // each hangs on 9 blocks of chain; one that has just been put out is still moving
         float sway = 0.35F + (off > 0 && off < 1 ? 1.6F : 0) + (dim == bay ? 0.8F : 0);
         p.turn(lamp, sway * sin(age * 0.052F + bay * 1.7F), 0, sway * 0.7F * sin(age * 0.041F + bay * 0.9F));
      }
      if ((out & 1 << 3) != 0 && (out & 1 << 4) != 0) {
         p.mode("flames", 2);
      } else {
         p.size("flames", 1, 1 + 0.004F * sin(age * 0.9F), 1);
      }
      for (int i = 0; i < 4; i++) {
         p.turn("bell" + i, 2.2F * sin(age * 1.1F + i), 0, 1.6F * sin(age * 0.9F + i * 2));
      }
      for (int bay : WARDS) {
         double mid = 78 - 12 * (bay - 1) + 5.5, far = Math.abs(ez - mid);
         if (far > 58) {
            p.hide("f" + bay);
         } else {
            // the sheets on the west walk part before whoever comes
            for (int k = 0; k < 2; k++) {
               double gap = Math.hypot(ez - mid - 3.75, Math.max(0, ex + 17));
               float part = (float)Math.clamp(1 - (gap - 0.4) / 2.2, 0, 1) * (ey < 6 ? 1 : 0);
               p.turn("s" + bay + k, (float)(ez > mid + 3.75 ? -1 : 1) * 38 * part + 1.6F * sin(age * 0.05F + bay + k), 0, 0).size("s" + bay + k, 1 - 0.45F * part, 1, 1);
            }
         }
         for (int side = -1; side <= 1; side += 2) {
            for (int north = 0; north < 2; north++) {
               String id = bay + (side < 0 ? "w" : "e") + north;
               float seed = bay * 2.1F + side + north * 3.3F;
               if (far < 40) {
                  float breath = 0.7F * sin(age * 0.045F + seed);
                  // bones of the hall turn in its own axes: these cloths face east or west
                  p.turn("c" + id + "l", 0, 0, breath).turn("c" + id + "r", 0, 0, 0.8F * breath);
               }
               lying(p, "p" + id, age, seed, 0);
               if (bay >= 7 && bay <= 9) {
                  if (stand < 0.98F) {
                     p.size("p" + id, 1, Math.max(0.02F, 1 - stand), 1);
                  } else {
                     p.hide("p" + id);
                  }
                  if (stand > 0.02F) {
                     p.size("q" + id, 1, stand, 1);
                     // every head to the same hunter
                     float to = (float)Math.clamp((ez - (mid + (north == 1 ? -3 : 3))) * 0.2, -1, 1);
                     p.move("q" + id + "h", 0, 0, 0.09F * to * heads).turn("q" + id + "h", (6 * to) * heads, 0, 0);
                     p.mode("q" + id + "e", heads > 0.5F ? 0 : 3);
                  } else {
                     p.hide("q" + id);
                  }
               }
            }
         }
      }
      for (int bay : new int[] {3, 8, 13}) {
         // up there somebody turns to look, slowly, and never at the same time
         p.mode("u" + bay + "e", sin(age * 0.004F + bay) > 0.7F ? 0 : 3);
         p.turn("u" + bay, 0.8F * sin(age * 0.02F + bay), 0, 0);
      }
   }

   /** A shadow in bed in the hall: it breathes. Its curtain faces east or west, so its height is all that moves. */
   private static void lying(DeepArt.Pose p, String name, float age, float seed, float up) {
      p.hide(name + "e");
      p.size(name + "t", 1, 1 + 0.07F * sin(age * 0.06F + seed), 1);
   }

   // ---------------------------------------------------------------- creatures

   @Override
   void pose(FloorMob mob, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int act, float t, float walk, float step, float dying) {
      switch (shape) {
         case "bedridden" -> bedridden(p, age + mob.getId() * 3, act, t, walk, step * 1.7F, dying);
         case "snuffer" -> snuffer(mob.flag(Snuffer.TWICE), p, age + mob.getId() * 3, act, t, walk, step, dying);
         case "turner" -> turner(mob.form(), mob.flag(Turner.LOAD), p, age, act, t, walk, step, dying);
         case "sister" -> sister(mob.flag(Sister.GONE), mob.flag(Sister.OUT), p, age, act, t, walk, dying);
         default -> {
         }
      }
   }

   private static void bedridden(DeepArt.Pose p, float age, int act, float t, float walk, float step, float dying) {
      boolean bed = act == FloorMob.SLEEP || act == FloorMob.WAKE && t < 21;
      if (bed) {
         // what the cloth shows: the bed is four blocks behind it and one high
         p.move("shade", 0, -1, 4);
         float up = act == FloorMob.WAKE ? ramp(t, 0, 15) : 0, look = act == FloorMob.WAKE ? ramp(t, 14, 19) : 0;
         p.turn("shadet", 0, 0, -74 * up).size("shadet", 1, 1 + 0.07F * (1 - up) * sin(age * 0.06F), 1);
         p.turn("shadeh", 0, 0, 58 * up - 14 * look).move("shadeh", 0.05F * look, 0, 0);
         p.turn("shadea", 0, 0, 46 * up + 60 * look);
         p.mode("shadee", look > 0.4F ? 0 : 3);
      } else {
         p.hide("shade");
      }
      float breath = sin(age * 0.11F);
      p.size("body", 1 + 0.02F * breath, 1 + 0.03F * breath, 1);
      for (int n = 0; n < 3; n++) {
         p.turn("tail" + n, 1.5F * sin(age * 0.07F - n), (5 + 9 * walk) * sin(age * 0.09F + step * 0.5F - n * 0.9F), 0);
      }
      if (dying > 0) {
         float curl = ramp(dying, 0, 0.35F), sink = ramp(dying, 0.45F, 1);
         p.turn("body", 0, 24 * curl, 82 * curl).move("body", 0, -0.18F * curl - 0.42F * sink, 0).size("body", 1, 1, 1 - 0.18F * curl);
         p.turn("head", 52 * curl, 0, 0);
         for (int e = -1; e <= 1; e += 2) {
            String s = e < 0 ? "L" : "R";
            p.turn("arm" + s, 46 * curl, -40 * e * curl, 0).turn("fore" + s, 40 * curl, 0, 0).turn("leg" + s, -52 * curl, 0, 0).turn("shin" + s, 34 * curl, 0, 0);
         }
         p.size("tail0", 1 + 0.7F * curl, 1, 1);
         return;
      }
      float a = sin(step), b = sin(step + 2.1F);
      for (int e = -1; e <= 1; e += 2) {
         String s = e < 0 ? "L" : "R";
         float go = e < 0 ? a : -a, lift = Math.max(0, e < 0 ? b : -b);
         p.turn("arm" + s, 30 * go * walk, 8 * e * walk, 14 * e * lift * walk).turn("fore" + s, -18 * lift * walk, 0, 0);
         p.turn("leg" + s, -26 * go * walk, 0, -10 * e * lift * walk).turn("shin" + s, 16 * lift * walk, 0, 0);
      }
      p.move("body", 0, 0.04F * Math.abs(a) * walk, 0).turn("body", 0, 5 * a * walk, 4 * a * walk);
      p.turn("head", 5 * sin(age * 0.05F) - 6 * walk, 9 * sin(age * 0.037F), 5 * sin(age * 0.043F));
      switch (act) {
         case FloorMob.SLEEP -> {
            // on its back, more or less, under a sheet that hides the rest
            p.turn("body", 0, 0, 0).move("body", 0, -0.12F, 0).turn("head", 24, 0, 18);
         }
         case FloorMob.WAKE -> {
            float leap = hold(t, 20, 24, 26, 30), rise = hold(t, 2, 14, 18, 23);
            p.turn("body", -26 * rise - 18 * leap, 0, 0).turn("head", -10 * rise, 14 * sin(t * 0.5F) * rise, 0);
            p.turn("armL", -50 * leap, 0, 0).turn("armR", -50 * leap, 0, 0).turn("legL", 40 * leap, 0, 0).turn("legR", 40 * leap, 0, 0);
         }
         case FloorMob.REEL, DAZED -> {
            float r = act == DAZED ? hold(t, 0, 4, 12, 18) + 0.45F : hold(t, 0, 3, 9, 14);
            p.turn("body", -14 * r, 10 * sin(t * 0.6F) * r, 16 * r).turn("head", -24 * r, 18 * sin(t * 0.8F) * r, 0).turn("armL", -40 * r, 0, -24 * r).turn("armR", 12 * r, 0, 10 * r);
         }
         case Bedridden.GRAB -> {
            float back = hold(t, 0, 11, 13, 16), out = hold(t, 13, 16, 18, 26);
            p.turn("body", 8 * back - 6 * out, -16 * back + 12 * out, 0).move("body", 0, -0.12F * back, -0.3F * back + 0.45F * out);
            p.turn("armR", 62 * back - 22 * out, -20 * back - 22 * out, 22 * back).turn("foreR", 34 * back - 34 * out, 0, 0).move("armR", 0, 0, 0.35F * out);
            p.turn("head", -26 * back + 6 * out, 0, 0);
         }
         case Bedridden.HOLD -> {
            float pull = ramp(t, 0, 16), shake = sin(t * 1.9F) * 3 * pull;
            p.turn("body", -9 * pull, shake, 0).move("body", 0, -0.05F, 0.35F - 0.5F * pull);
            for (String s : new String[] {"L", "R"}) {
               p.turn("arm" + s, -52 + 26 * pull, s.equals("L") ? 24 : -24, 0).turn("fore" + s, -44 + 14 * pull, 0, 0);
            }
            p.turn("head", -30 * pull, shake * 2, 0).size("tail0", 1 - 0.3F * pull, 1, 1 + 0.25F * pull);
         }
         case Bedridden.DRAG -> {
            // backwards on heels and elbows, both hands shut; the head goes up, and down on the leg
            float on = 1 - ramp(t, 23, 30), go = sin(t * 0.85F), bite = hold(t, 2, 6, 7, 9) + hold(t, 13, 17, 18, 20), snap = hold(t, 7, 9, 10, 14) + hold(t, 18, 20, 21, 25);
            p.turn("body", (-9 - 9 * bite + 13 * snap) * on, 5 * go * on, 3 * go * on).move("body", 0, (0.05F * bite - 0.1F * snap) * on, (-0.15F + 0.3F * snap) * on);
            for (String s : new String[] {"L", "R"}) {
               float e = s.equals("L") ? 1 : -1;
               p.turn("arm" + s, -26 * on, 24 * e * on, 0).turn("fore" + s, -30 * on, 0, 0);
               p.turn("leg" + s, 30 * e * go * on, 0, 0).turn("shin" + s, 18 * Math.max(0, -e * go) * on, 0, 0);
            }
            p.turn("head", (-38 * bite + 34 * snap) * on, 12 * sin(t * 2.1F) * snap, 14 * sin(t * 1.6F) * snap).size("tail0", 1, 1, 1 + 0.2F * on);
         }
         case Bedridden.CRAWL -> {
            // flat as a cloth, elbows and knees out to the sides, fast
            float flat = ramp(t, 0, 7), g = sin(t * 0.95F), h = sin(t * 0.95F + 1.6F);
            p.size("body", 1 + 0.12F * flat, 1 - 0.42F * flat, 1 + 0.1F * flat).move("body", 0, -0.2F * flat, 0).turn("body", 0, 9 * g * flat, 5 * g * flat);
            p.turn("head", -14 * flat, -10 * g * flat, 0);
            for (String s : new String[] {"L", "R"}) {
               float e = s.equals("L") ? 1 : -1;
               p.turn("arm" + s, 34 * e * g * flat, 0, 16 * e * flat).turn("fore" + s, -22 * Math.max(0, e * h) * flat, 0, 10 * e * flat);
               p.turn("leg" + s, -30 * e * g * flat, 0, 14 * e * flat).turn("shin" + s, 20 * Math.max(0, -e * h) * flat, 0, 0);
            }
            for (int n = 0; n < 3; n++) {
               p.turn("tail" + n, 4 * flat, 12 * sin(t * 0.95F - n * 1.1F) * flat, 0);
            }
         }
         case Bedridden.CARRIED -> {
            // hauled up by its sheet: it folds, and kicks
            float up = ramp(t, 0, 10), k = sin(t * 1.2F), q = sin(t * 0.9F + 1);
            p.turn("body", -16 * up, 0, 16 * k * up).turn("head", 34 * up + 10 * q * up, 18 * k * up, 0);
            p.turn("armL", 44 * up + 22 * k * up, -20 * up, 0).turn("armR", 44 * up - 22 * k * up, 20 * up, 0).turn("foreL", 40 * up, 0, 0).turn("foreR", 30 * up, 0, 0);
            p.turn("legL", -30 * up - 26 * q * up, 0, 0).turn("legR", -30 * up + 26 * q * up, 0, 0).turn("shinL", 34 * up, 0, 0).turn("shinR", 34 * up, 0, 0);
            for (int n = 0; n < 3; n++) {
               p.turn("tail" + n, -26 * up + 5 * k, 6 * q, 0);
            }
         }
         case Bedridden.FLOWN -> {
            // over and over, then all its fingers forward
            float reach = ramp(t, 5, 10), k = sin(t * 0.8F);
            p.turn("body", 360 * ramp(t, 0, 9), 0, 12 * k * (1 - reach)).turn("head", -26 * reach, 0, 0);
            p.turn("armL", -62 * reach, -16 * reach, 0).turn("armR", -62 * reach, 16 * reach, 0).turn("foreL", -40 * reach, 0, 0).turn("foreR", -40 * reach, 0, 0);
            p.turn("legL", 46 * reach, 0, 0).turn("legR", 46 * reach, 0, 0);
            for (int n = 0; n < 3; n++) {
               p.turn("tail" + n, 14 + 8 * sin(t * 1.1F - n), 9 * k, 0).size("tail" + n, 1, 1, 1.15F);
            }
         }
         case Bedridden.TANGLED -> {
            // rolled in its own curtain, all limbs caught
            float in = ramp(t, 0, 6) * (1 - ramp(t, 42, 50)), w = sin(t * 0.55F), v = sin(t * 0.83F + 1);
            p.turn("body", 0, 20 * v * in, 66 * in + 13 * w * in).move("body", 0, -0.22F * in, 0);
            p.turn("armL", 34 * in + 15 * w * in, 30 * in, 0).turn("armR", 34 * in - 15 * v * in, -30 * in, 0).turn("foreL", 34 * in, 0, 0).turn("foreR", 40 * in, 0, 0);
            p.turn("legL", -30 * in + 22 * v * in, 0, 0).turn("legR", -30 * in - 22 * w * in, 0, 0).turn("head", 24 * w * in, 20 * v * in, 0);
            for (int n = 0; n < 3; n++) {
               p.turn("tail" + n, -24 * in, 34 * in, 0).size("tail" + n, 1 + 0.3F * in, 1, 1 - 0.1F * in);
            }
         }
         default -> {
         }
      }
   }

   private static void snuffer(boolean twice, DeepArt.Pose p, float age, int act, float t, float walk, float step, float dying) {
      float a = sin(step), idle = sin(age * 0.06F);
      p.move("body", 0, 0.02F * idle + 0.03F * Math.abs(a) * walk, 0).turn("body", 3 + 5 * walk, 3 * a * walk, 2.4F * a * walk);
      p.turn("front", -4 * walk - 5 * a * walk + 1.2F * idle, 0, 0).turn("back", 9 * walk - 4 * a * walk - idle, 0, 0);
      p.turn("head", 4 + 2.5F * idle, 6 * sin(age * 0.031F), 3 * sin(age * 0.043F));
      p.turn("armL", -8 * a * walk + 2 * idle, 0, -2).turn("armR", 6 * a * walk, 0, 2);
      p.turn("tip", 7 * sin(age * 0.13F) + 12 * a * walk, 0, 4 * sin(age * 0.1F));
      p.size("ember", 1 + 0.12F * sin(age * 0.4F), 1 + 0.16F * sin(age * 0.53F), 1 + 0.12F * sin(age * 0.4F));
      // the pole stays upright whatever the arm does while walking
      p.turn("pole", -6 * a * walk - 3 - 5 * walk, 0, -2);
      if (dying <= 0) {
         p.hide("cap");
      } else {
         float fall = ramp(dying, 0.08F, 0.55F), roll = ramp(dying, 0.5F, 0.95F);
         p.hide("head").mode("capember", 1);
         p.size("body", 1 + 0.5F * fall, Math.max(0.06F, 1 - 0.93F * fall), 1 + 0.4F * fall).move("body", 0, -1.15F * fall, 0);
         // the cone drops, tips over, rolls in half a circle and stands still
         p.move("cap", 0.8F * sin(roll * 3.14F), -2.12F * fall * fall, 0.6F * fall + 0.7F * roll).turn("cap", 74 * hold(dying, 0.4F, 0.56F, 0.8F, 0.95F), 170 * roll, 0);
         p.turn("armL", -30 * fall, 0, -50 * fall).turn("armR", -20 * fall, 0, 60 * fall);
         return;
      }
      switch (act) {
         case FloorMob.SLEEP -> {
            // busy with a candle: bent to it, the pole reached out
            float dip = 0.5F + 0.5F * sin(age * 0.05F);
            p.turn("body", 10 + 8 * dip, 0, 0).turn("head", 14, 0, 0).turn("armR", -34 - 12 * dip, 0, 0).turn("pole", 58 + 16 * dip, 0, 0);
         }
         case FloorMob.WAKE -> {
            float up = ramp(t, 0, 14), snap = hold(t, 14, 17, 18, 24);
            p.turn("body", 14 * (1 - up), 0, 0).turn("head", 14 - 20 * up, 0, 26 * snap).turn("armR", -40 * (1 - up), 0, 0).turn("pole", 66 * (1 - up), 0, 0).turn("tip", 60 * snap, 0, 0);
         }
         case FloorMob.REEL, DAZED -> {
            float r = act == DAZED ? hold(t, 0, 4, 20, 27) : hold(t, 0, 3, 9, 14);
            p.turn("body", -20 * r, 14 * sin(t * 0.4F) * r, 7 * r).turn("head", 18 * sin(t * 0.7F) * r, 0, 22 * r).turn("armR", -20 * r, 0, 50 * r).turn("armL", -30 * r, 0, -48 * r).turn("pole", -24 * r, 0, -30 * r);
         }
         case Snuffer.THRUST -> {
            float level = hold(t, 0, 8, 19, 26), back = hold(t, 5, 12, 14, 16), out = hold(t, 14, 16, 18, 25);
            p.turn("body", -7 * back + 17 * out, -22 * back + 14 * out, 0).move("body", 0, 0, -0.25F * back + 0.75F * out);
            p.turn("armR", 26 * back - 50 * out, 0, 0).turn("foreR", -10 * back - 14 * out, 0, 0).turn("armL", -52 * level, 26 * level, 0).turn("foreL", -24 * level, 0, 0);
            p.turn("pole", 90 * level - 26 * back + 47 * out, 8 * back, 0).move("pole", 0, 0, -0.5F * back + 0.9F * out).turn("tip", 172 * ramp(t, 8, 12) * level, 0, 0);
            p.turn("head", 8 * out, 18 * back - 10 * out, 0);
         }
         case Snuffer.STEP -> {
            // a glide back: the gown blows forward, the pole comes up between it and them
            float go = hold(t, 0, 3, 7, 14), land = hold(t, 7, 9, 10, 14);
            p.turn("body", 15 * go - 7 * land, 0, 0).move("body", 0, 0.14F * go - 0.12F * land, 0).turn("front", -20 * go, 0, 0).turn("back", -13 * go, 0, 0);
            p.turn("armR", -34 * go, 14 * go, 0).turn("pole", 26 * go, 0, 18 * go).turn("armL", -18 * go, 0, -30 * go).turn("head", -12 * go + 6 * land, 0, 0).turn("tip", 30 * sin(t * 0.7F) * go, 0, 0);
         }
         case Snuffer.LOW -> {
            // it bows, lays the pole along the floor behind it, and swings it round with its whole body
            float end = twice ? 54 : 40, low = hold(t, 2, 14, end - 11, end), out = 1 - ramp(t, end - 11, end);
            float y = (-95 * ramp(t, 3, 16) + 190 * ramp(t, 19, 27) - (twice ? 190 * ramp(t, 33, 41) : 0)) * out;
            float rush = hold(t, 19, 22, 25, 30) + (twice ? hold(t, 33, 36, 39, 44) : 0);
            p.turn("body", 24 * low, 0.72F * y, 0).move("body", 0, -0.2F * low, 0).turn("head", -16 * low, -0.4F * y, 0);
            p.turn("armR", -26 * low, 0.28F * y, 12 * low).turn("foreR", -8 * low, 0, 0).turn("pole", 112 * low, 0, 0).move("pole", 0, 0, 0.35F * low + 0.35F * rush).turn("tip", -100 * low, 0, 0);
            p.turn("armL", -30 * low, 0, -40 * low).turn("front", 16 * low - 10 * rush, 0, 0).turn("back", -8 * low + 16 * rush, 0, 0);
         }
         case Snuffer.HOOK -> {
            float level = hold(t, 0, 10, 26, 34), wind = hold(t, 3, 15, 18, 20), go = ramp(t, 18, 23) * (1 - ramp(t, 27, 34));
            p.turn("body", 7 * level, -58 * wind + 66 * go, 0).turn("armR", -58 * level, -24 * wind + 30 * go, 24 * level).turn("foreR", -16 * level, 0, 0);
            p.turn("pole", 160 * level, 0, 0).turn("tip", -88 * level, 0, 0);
            p.turn("head", 0, 50 * wind - 44 * go, 0).turn("armL", -34 * level, 0, -26 * level).turn("back", 14 * go, 0, 0);
         }
         case Snuffer.SNUFF -> {
            float up = hold(t, 0, 10, 20, 24), down = hold(t, 21, 25, 30, 38);
            p.turn("armR", -128 * up - 48 * down, 0, 8 * up).turn("foreR", 34 * up, 0, 0).turn("pole", 92 * up + 80 * down, 0, 0).move("pole", 0, 0.2F * up, 0);
            p.turn("armL", -120 * up - 34 * down, 0, -14 * up).turn("body", -10 * up + 22 * down, 0, 0).turn("head", -24 * up + 16 * down, 0, 0);
            p.turn("tip", 40 * sin(t * 0.5F) * up, 0, 0);
         }
         case Snuffer.DOUSE -> {
            float up = hold(t, 0, 14, 34, 44), reach = hold(t, 14, 30, 33, 40), s = sin(t * 0.8F) * 2 * up;
            p.turn("armR", -140 * up, 0, 6 * up + s).turn("foreR", 42 * up, 0, 0).turn("pole", 98 * up + s, 0, 0).move("pole", 0, 0.15F * up + 0.3F * reach, 0);
            p.turn("armL", -112 * up, 0, -10 * up).turn("body", -9 * up, 0, 0).move("body", 0, 0.3F * reach, 0).turn("head", -34 * up, 0, 0);
         }
         default -> {
         }
      }
   }

   private static void turner(int form, boolean load, DeepArt.Pose p, float age, int act, float t, float walk, float step, float dying) {
      boolean bed = form == 1 && dying <= 0;
      if (act >= Turner.SWEEP && act <= Turner.DROP || act == Turner.HURL || act == Turner.SHOVE) {
         bed = false;
      }
      float idle = sin(age * 0.05F), a = sin(step * 0.8F);
      if (!bed) {
         p.hide("bed");
      } else {
         p.hide("iron");
         // one wheel is bent: the bed shivers with it
         p.move("bed", 0, 0.012F * sin(step * 3) * walk, 0).turn("bed", 0, 0.8F * sin(step * 1.6F) * walk, 0).turn("bedlamp", 9 * a * walk + 3 * idle, 0, 5 * sin(step * 1.3F) * walk);
      }
      if (!load || act == Turner.HURL) {
         p.hide("load");
      }
      if (!load || act != Turner.HURL) {
         p.hide("roll");
      }
      p.move("hips", 0, -0.03F * (1 + idle) + 0.05F * Math.abs(a) * walk, 0).turn("hips", 0, 5 * a * walk, 3 * a * walk);
      p.turn("body", 1.6F * idle, -6 * a * walk, -2 * a * walk).turn("head", 3 * idle + 8, 9 * sin(age * 0.029F), 4 * sin(age * 0.037F)).turn("apron", -4 * walk + 5 * a * walk, 0, 0);
      p.turn("legL", -26 * a * walk, 0, 0).turn("legR", 26 * a * walk, 0, 0).turn("shinL", 20 * Math.max(0, a) * walk, 0, 0).turn("shinR", 20 * Math.max(0, -a) * walk, 0, 0);
      if (bed) {
         // both hands on the foot rail
         p.turn("body", 13, 0, 0).turn("armL", -24, 10, 0).turn("armR", -24, -10, 0).turn("foreL", -12, 0, 0).turn("foreR", -12, 0, 0);
      } else {
         p.turn("armL", 16 * a * walk + 2 * idle, 0, -2).turn("armR", -10 * a * walk - 10, 0, 4).turn("foreR", -6, 0, 0);
      }
      if (dying > 0) {
         float sit = ramp(dying, 0, 0.4F), hand = hold(dying, 0.45F, 0.6F, 0.75F, 0.95F), nod = ramp(dying, 0.8F, 1);
         p.move("hips", 0, -0.95F * sit, -0.3F * sit).turn("hips", -10 * sit, 0, 0).turn("body", -6 * sit + 16 * nod, 0, 0);
         p.turn("legL", -78 * sit, 10 * sit, 0).turn("legR", -78 * sit, -10 * sit, 0).turn("shinL", 34 * sit, 0, 0).turn("shinR", 34 * sit, 0, 0).turn("apron", -72 * sit, 0, 0);
         // he smooths a blanket that is not there
         p.turn("armR", -42 * hand, -30 * hand + 26 * sin(dying * 26) * hand, 30 * hand).turn("foreR", -30 * hand, 0, 0).turn("armL", -8 * sit, 0, -12 * sit).turn("head", 34 * nod, 24 * hand, 0);
         p.hide("iron");
         return;
      }
      switch (act) {
         case FloorMob.SLEEP -> p.turn("head", 16, 0, 0).turn("body", 4, 0, 0);
         case FloorMob.WAKE -> {
            float up = hold(t, 0, 9, 14, 24);
            p.turn("body", -22 * up, 0, 0).turn("head", -26 * up, 20 * sin(t * 0.4F) * up, 0).turn("armL", 16 * up, 0, 0).turn("armR", 16 * up, 0, 0);
         }
         case FloorMob.REEL, DAZED -> {
            float r = act == DAZED ? hold(t, 0, 5, 50, 60) * (0.6F + 0.4F * hold(t, 0, 4, 14, 26)) : hold(t, 0, 3, 9, 14);
            p.turn("hips", -9 * r, 0, 5 * sin(t * 0.17F) * r).turn("body", -24 * r, 16 * sin(t * 0.13F) * r, 0).turn("head", -26 * r, 22 * sin(t * 0.21F) * r, 14 * r);
            p.turn("armL", -10 * r, 0, -40 * r).turn("armR", -10 * r, 0, 40 * r).turn("foreL", -30 * r, 0, 0).turn("foreR", -30 * r, 0, 0).turn("legL", -14 * r, 0, 0).turn("legR", 12 * r, 0, 0);
            if (bed) {
               p.turn("bed", -16 * hold(t, 0, 3, 5, 12), 7 * r, 0);
            }
         }
         case Turner.CHARGE -> {
            float draw = hold(t, 0, 20, 25, 28), go = ramp(t, 25, 29) * (1 - ramp(t, 58, 70)), shake = sin(t * 1.5F) * 1.4F * draw, run = sin(t * 0.75F);
            p.move("bed", shake * 0.02F, 0, -0.75F * draw + 0.25F * go).turn("bed", -5 * draw, shake, 0);
            p.move("hips", 0, -0.14F * draw - 0.08F * go, -0.7F * draw).turn("body", 10 * draw + 18 * go, 0, 0).turn("head", -16 * go, 0, 0);
            p.turn("legL", 24 * draw - 44 * run * go, 0, 0).turn("legR", -22 * draw + 44 * run * go, 0, 0).turn("shinL", 34 * Math.max(0, run) * go, 0, 0).turn("shinR", 34 * Math.max(0, -run) * go + 16 * draw, 0, 0);
            p.turn("armL", 8 * draw - 12 * go, 0, 0).turn("armR", 8 * draw - 12 * go, 0, 0);
            float flare = 1 + 0.9F * draw + 0.5F * go;
            p.size("bedlamp", flare, flare, flare);
         }
         case Turner.BREAK -> {
            float lift = hold(t, 0, 12, 15, 18), rip = hold(t, 14, 17, 20, 30);
            p.turn("bed", 0, 0, 26 * lift).move("bed", 0, 0.7F * lift, 0);
            p.turn("body", -18 * lift + 26 * rip, 20 * rip, 0).turn("armL", -46 * lift - 20 * rip, 0, -30 * rip).turn("armR", -46 * lift - 64 * rip, 0, 34 * rip).turn("head", -10 * lift, 0, 0);
         }
         case Turner.SWEEP -> {
            float back = hold(t, 0, 15, 20, 22), go = ramp(t, 20, 25) * (1 - ramp(t, 29, 36));
            p.turn("hips", 0, -22 * back + 20 * go, 0).turn("body", 6 * back + 12 * go, -44 * back + 50 * go, 0).turn("head", 0, 48 * back - 40 * go, 0);
            p.turn("armR", -52 * back - 66 * go, -38 * back + 52 * go, 34 * back).turn("foreR", -22 * back - 8 * go, 0, 0).turn("iron", 0, -30 * back + 28 * go, 0);
            p.turn("armL", -34 * back + 10 * go, 0, -26 * go).turn("legL", -16 * back, 0, 0).turn("legR", 18 * back - 22 * go, 0, 0);
         }
         case Turner.TURN -> {
            float low = hold(t, 0, 14, 22, 24), over = hold(t, 22, 27, 31, 40);
            p.hide("iron");
            p.move("hips", 0, -0.26F * low, 0.1F * low).turn("body", 34 * low - 30 * over, 0, 0).turn("head", -30 * low - 14 * over, 0, 0);
            p.turn("legL", -30 * low, 0, 0).turn("legR", -30 * low, 0, 0).turn("shinL", 34 * low, 0, 0).turn("shinR", 34 * low, 0, 0);
            p.turn("armL", -34 * low - 176 * over, 16 * low, 8 * over).turn("armR", -34 * low - 176 * over, -16 * low, -8 * over).turn("foreL", -20 * low, 0, 0).turn("foreR", -20 * low, 0, 0);
         }
         case Turner.HURL -> {
            // down for it, up over his head, far back, and away
            float low = hold(t, 0, 5, 7, 13), up = hold(t, 5, 13, 23, 27), back = hold(t, 16, 22, 23, 26), away = hold(t, 23, 27, 33, 48);
            p.hide("iron");
            p.move("hips", 0, -0.28F * low - 0.1F * away, 0.3F * away).turn("body", 32 * low - 8 * up - 16 * back + 34 * away, 0, 0).turn("head", -20 * low - 14 * up - 12 * away, 0, 0);
            p.turn("armL", -30 * low - 146 * up - 62 * away, 12 * low, 6 * up).turn("armR", -30 * low - 146 * up - 62 * away, -12 * low, -6 * up).turn("foreL", -14 * low + 30 * back, 0, 0).turn("foreR", -14 * low + 30 * back, 0, 0);
            p.turn("legL", -28 * low - 12 * back - 34 * away, 0, 0).turn("legR", -28 * low + 14 * back + 26 * away, 0, 0).turn("shinL", 34 * low + 14 * away, 0, 0).turn("shinR", 34 * low + 10 * away, 0, 0);
            p.move("roll", 0, -2.6F * (1 - ramp(t, 4, 13)) + 0.1F * sin(t * 0.7F), 1.2F * (1 - ramp(t, 4, 13)) - 0.5F * back).turn("roll", 9 * sin(t * 0.5F), 4 * sin(t * 0.4F), 0);
            if (t < 4) {
               p.hide("roll");
            }
         }
         case Turner.SHOVE -> {
            // a strap in his left hand: he leans into it until the bed gives
            float take = hold(t, 0, 8, 19, 23), lean = hold(t, 8, 19, 20, 23), yank = hold(t, 20, 25, 28, 36), strain = sin(t * 1.4F) * 2 * lean;
            p.move("hips", 0, -0.12F * lean, -0.3F * lean).turn("hips", 0, 14 * take - 30 * yank, 0);
            p.turn("body", 16 * take - 26 * lean + 10 * yank, 16 * take - 46 * yank + strain, 0).turn("head", -8 * take, -16 * take + 40 * yank, 0);
            p.turn("armL", -78 * take - 40 * yank, -10 * take - 40 * yank, -8 * take).turn("foreL", 14 * take - 58 * yank - 16 * lean, 0, 0).turn("armR", 14 * take - 20 * yank, 0, 22 * take);
            p.turn("legL", -30 * lean - 10 * yank, 0, 0).turn("shinL", 10 * lean, 0, 0).turn("legR", 24 * lean - 16 * yank, 0, 0).turn("shinR", 12 * lean, 0, 0).turn("apron", 10 * lean, 0, 0);
         }
         case Turner.DROP -> {
            float up = hold(t, 0, 12, 20, 25), away = hold(t, 21, 26, 34, 46);
            p.hide("iron");
            p.turn("body", -13 * up + 30 * away, 0, 0).turn("head", -18 * up, 0, 0).turn("armL", -148 * up - 60 * away, 0, 6 * up).turn("armR", -148 * up - 60 * away, 0, -6 * up);
            p.move("load", 0, -1.6F * (1 - ramp(t, 0, 12)), 0.5F * up).turn("load", 3 * sin(t * 0.6F) + 12 * up, 0, 4 * sin(t * 0.45F));
            p.move("hips", 0, -0.12F * up, 0).turn("legL", -14 * up, 0, 0).turn("legR", 12 * up, 0, 0);
         }
         default -> {
         }
      }
   }

   private static void sister(boolean gone, boolean out, DeepArt.Pose p, float age, int act, float t, float walk, float dying) {
      if (gone) {
         p.hide("body");
         return;
      }
      float idle = sin(age * 0.06F), slow = sin(age * 0.037F);
      // she glides: nothing under the hem moves but the hem
      p.move("body", 0, 0.05F * idle, 0).turn("body", 2 + 5 * walk, 0, 0.8F * slow);
      p.turn("dress", 5 * walk + 1.4F * slow, 0, 1.8F * sin(age * 0.075F)).turn("head", 3 - 4 * walk, 9 * sin(age * 0.023F), 2 * slow);
      p.turn("wingL", 0, 3 * idle, 0).turn("wingR", 0, -3 * idle, 0).turn("keys", 8 * sin(age * 0.17F) * (0.4F + walk), 0, 5 * sin(age * 0.12F));
      p.turn("armL", 3 * idle, 0, 0).turn("armR", -14, 0, 4).turn("lamp", 12 * sin(age * 0.09F) * (0.4F + 0.6F * walk), 0, 8 * sin(age * 0.075F));
      if (out) {
         p.mode("light", 1);
      }
      if (dying <= 0) {
         p.hide("left");
      } else {
         float l = ramp(dying, 0.05F, 0.2F), r = ramp(dying, 0.22F, 0.37F), c = ramp(dying, 0.4F, 0.55F), down = ramp(dying, 0.5F, 0.9F);
         p.turn("wingL", 0, 56 * l, 0).turn("wingR", 0, -56 * r, 0).turn("panel", 78 * c, 0, 0).turn("head", 14 * c, 0, 0);
         // the dress settles like a bell set on a table; her lamp stays standing, lit
         float flat = 1 - 0.86F * down;
         p.size("body", 1 + 0.18F * down, flat, 1 + 0.18F * down).move("body", 0, -1.35F * down - 0.16F * ramp(dying, 0.3F, 0.5F), 0);
         p.hide("lamp").turn("armR", -24 * c, -14 * c, 0).move("left", 0, -0.44F * ramp(dying, 0.1F, 0.4F), 0.45F * ramp(dying, 0.1F, 0.4F));
         return;
      }
      switch (act) {
         case FloorMob.SLEEP -> p.turn("head", 12, 0, 0).turn("armR", -12, 0, 0);
         case FloorMob.WAKE -> {
            float up = ramp(t, 0, 30), open = hold(t, 8, 22, 30, 40);
            p.turn("head", 12 * (1 - up), 0, 0).turn("wingL", 0, -26 * open, 0).turn("wingR", 0, 26 * open, 0).turn("armR", -46 * open, 0, 0).move("body", 0, 0.12F * open, 0);
         }
         case FloorMob.REEL, DAZED -> {
            float r = act == DAZED ? hold(t, 0, 5, 32, 42) : hold(t, 0, 3, 9, 14);
            p.turn("body", -20 * r, 14 * sin(t * 0.3F) * r, 9 * r).turn("dress", 18 * r, 0, -8 * r).turn("head", -16 * r, 0, 18 * r);
            p.turn("wingL", 0, 30 * r * sin(t * 0.5F), 0).turn("wingR", 0, 30 * r * sin(t * 0.43F + 1), 0).turn("armL", -40 * r, 0, -46 * r).turn("armR", -20 * r, 0, 46 * r).turn("lamp", 40 * sin(t * 0.5F) * r, 0, 0);
            if (r > 0.3F && !still() && (int)(t / 5) % 2 == 0) {
               p.mode("light", 1);
            }
         }
         case Sister.SWING, Sister.LEAP -> {
            float w = act == Sister.LEAP ? 4 : 0, back = hold(t, 0, 12 + w, 15 + w, 17 + w), go = ramp(t, 15 + w, 20 + w) * (1 - ramp(t, 24 + w, 32 + w)), big = 1 + 0.45F * back + 0.25F * go;
            p.turn("body", 6 * go, -50 * back + 58 * go, 0).turn("dress", 0, 20 * back - 30 * go, 0).turn("head", 0, 46 * back - 34 * go, 0);
            p.turn("armR", -58 * back - 72 * go, -36 * back + 40 * go, 40 * back).turn("foreR", 10 * back + 16 * go, 0, 0).turn("lamp", -34 * back + 72 * go, 0, 0).size("light", big, big, big);
            p.turn("armL", -26 * back, 0, -24 * go).turn("wingL", 0, -12 * go, 0).turn("wingR", 0, 12 * back, 0);
         }
         case Sister.OIL -> {
            // the lamp goes round once, low to high, and lets its oil fly
            float dip = hold(t, 0, 7, 9, 14), high = hold(t, 8, 16, 18, 21), cast = hold(t, 17, 21, 24, 38), big = 1 + 0.3F * dip + 0.8F * high;
            p.turn("body", 10 * dip - 14 * high + 18 * cast, -18 * dip - 24 * high + 26 * cast, 0).turn("dress", -8 * dip + 8 * high - 12 * cast, 0, 0).turn("head", 6 * dip - 8 * high, 16 * dip + 20 * high - 20 * cast, 0);
            p.turn("armR", 26 * dip - 128 * high - 74 * cast, -10 * high, 14 * high).turn("foreR", 8 * dip + 26 * high + 12 * cast, 0, 0).turn("lamp", -20 * dip + 40 * high + 96 * cast, 0, 0).size("light", big, big, big);
            p.turn("armL", -34 * high - 12 * cast, 0, -34 * high - 20 * cast).turn("wingL", 0, -10 * high + 12 * cast, 0).turn("wingR", 0, 10 * high - 12 * cast, 0);
            if (t > 21 && t < 34) {
               // hardly any left in it
               p.size("light", 0.55F, 0.55F, 0.55F);
            }
         }
         case Sister.SWAP -> {
            // she goes flat and dark, and is whole again where the shadow stood
            float thin = hold(t, 3, 14, 17, 23), open = hold(t, 16, 20, 21, 26);
            p.size("body", 1 - 0.88F * thin, 1 + 0.1F * thin, 1 - 0.3F * thin).turn("body", 0, 60 * thin, 0);
            p.turn("wingL", 0, 46 * thin - 22 * open, 0).turn("wingR", 0, -46 * thin + 22 * open, 0).turn("head", 16 * thin - 10 * open, 0, 0).turn("armL", -20 * thin, 0, 14 * thin).turn("armR", 10 * thin - 34 * open, 0, -10 * thin);
            if (t > 6 && t < 18) {
               p.mode("light", 1);
            }
         }
         case Sister.SHADOW -> {
            // the lamp low behind, one hand before it with its fingers wide
            float up = hold(t, 0, 14, 24, 38), shut = hold(t, 22, 26, 30, 38);
            p.turn("armR", 22 * up, -10 * up, 10 * up).turn("foreR", 16 * up, 0, 0).turn("armL", -104 * up + 24 * shut, 26 * up, -10 * up).turn("foreL", -30 * up - 30 * shut, 0, 0);
            p.turn("body", -7 * up + 13 * shut, 14 * up, 0).turn("head", 9 * up, -14 * up, 0).size("light", 1 + 0.5F * up, 1 + 0.5F * up, 1 + 0.5F * up);
         }
         case Sister.HUSH -> {
            float up = hold(t, 0, 16, 42, 56), spread = hold(t, 27, 30, 34, 46);
            p.turn("armL", -72 * up, 34 * up, 8 * up).turn("foreL", -78 * up, 0, 0).turn("head", 12 * up - 20 * spread, 0, 0).turn("body", 5 * up - 9 * spread, 0, 0);
            p.turn("wingL", 0, 16 * up - 48 * spread, 0).turn("wingR", 0, -16 * up + 48 * spread, 0).size("dress", 1 + 0.14F * spread, 1, 1 + 0.14F * spread).move("body", 0, 0.2F * spread, 0);
         }
         case Sister.ROUND -> {
            float bow = hold(t, 14, 30, 54, 62), big = 1 + 0.35F * bow * (1 + 0.15F * sin(t * 0.4F));
            p.turn("body", 36 * bow, 0, 0).turn("dress", -30 * bow, 0, 0).turn("head", 14 * bow, 10 * sin(t * 0.08F) * bow, 0).turn("armR", -52 * bow, 0, 0).turn("lamp", -14 * bow, 0, 0).size("light", big, big, big);
            p.turn("armL", -40 * bow, 10 * bow, 0).turn("foreL", -14 * bow + 7 * sin(t * 0.2F) * bow, 0, 0);
         }
         case Sister.HIDE -> {
            float fold = ramp(t, 0, 9), go = ramp(t, 6, 15);
            p.turn("wingL", 0, 52 * fold, 0).turn("wingR", 0, -52 * fold, 0).turn("head", 22 * fold, 0, 0).turn("armR", -30 * fold, 0, 0);
            if (t < 16) {
               p.size("body", 1 - 0.75F * go, 1 + 0.15F * go, 1 - 0.75F * go);
            }
         }
         default -> {
         }
      }
   }
}
