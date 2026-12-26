package com.sololeveling.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.sololeveling.FloorMob;
import com.sololeveling.FloorProp;
import com.sololeveling.GateD6;
import com.sololeveling.GateD6Crowd;
import com.sololeveling.GateD6Deck;
import com.sololeveling.GateD6Ringmaster;
import com.sololeveling.GateD6Shapes;
import com.sololeveling.GateRoll;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/** The Iron Carousel as it is seen: rain and bulbs, a floor and a roof that turn, and at the end neither, and the moon. */
final class GateD6Art extends FloorArt {
   // ---------------------------------------------------------------- its air

   private static float dry(float from, float to) {
      return mood() == GateD6.CLEAR ? ramp(moodSince(), from, to) : 0.0F;
   }

   private static boolean red() {
      GateRoll.Roll roll = roll();
      return roll != null && roll.red();
   }

   private static boolean dark() {
      GateRoll.Roll roll = roll();
      return roll != null && roll.twist() == GateRoll.Twist.DARKNESS;
   }

   private static final int[] WET = {0x0A1418, 0x132A32, 0x2C4A4E, 0x12262E, 0x070F15}, FIRE = {0x180A0A, 0x321416, 0x6A2A26, 0x2A1218, 0x100810}, NIGHT = {0x0A1420, 0x14283E, 0x34527A, 0x142A4C, 0x081226};

   @Override
   void sky(GateSky sky) {
      float open = dry(0, 130);
      int[] now = new int[5];
      for (int i = 0; i < 5; i++) {
         now[i] = GateSky.mix(red() ? FIRE[i] : WET[i], NIGHT[i], open);
      }
      sky.dome(now);
      if (open > 0) {
         sky.stars(420, GateSky.mix(0x00E8F0FF, 0xC0E8F0FF, open), 0.32);
         sky.disc(152, 40, 4.4, GateSky.mix(0x00F4F2E0, 0xFFF4F2E0, ramp(open, 0.3F, 1)), 16, GateSky.mix(0x00A8C0E0, 0x70A8C0E0, open));
         sky.disc(150.6, 41, 1.0, GateSky.mix(0x00D8D8CC, 0xB0D8D8CC, ramp(open, 0.3F, 1)), 0, 0);
         sky.disc(153.4, 38.6, 0.7, GateSky.mix(0x00D8D8CC, 0xA0D8D8CC, ramp(open, 0.3F, 1)), 0, 0);
      }
      // cloud that hangs low, and draws off at the end
      int low = red() ? 0x3A1A1C : 0x1A3038, high = red() ? 0x241216 : 0x10222A;
      sky.bank(34 + 40 * open, 52 + 40 * open, 12, GateSky.mix(0x80000000 | high, high, open), 0.5, 11);
      sky.bank(12, 30 - 14 * open, 12, GateSky.mix(0xA0000000 | low, 0x30000000 | low, open), 0.9, 4);
      sky.bank(-14, 4.5, 6, 0xF0081114, 0, 3);
   }

   @Override
   int fog() {
      return GateSky.mix(red() ? 0x3E1C1C : 0x1C3338, 0x24385A, dry(0, 130)) & 0xFFFFFF;
   }

   @Override
   float fogNear() {
      return 40.0F + 40.0F * dry(0, 130);
   }

   @Override
   float fogFar() {
      return 170.0F + 60.0F * dry(0, 130);
   }

   @Override
   void light(float lit, float sky, Vector3f colours) {
      float out = dry(60, 220), less = dark() ? 0.72F : 1.0F;
      float r = 0.42F + 0.74F * lit * less, g = 0.50F + 0.50F * lit * less, b = 0.56F + 0.26F * lit * less;
      if (red()) {
         r += 0.10F;
         g -= 0.12F + 0.08F * lit;
         b -= 0.14F;
      }
      // the bulbs are out: what is left is the moon
      colours.set(r + (0.50F + 0.10F * lit - r) * out, g + (0.58F + 0.10F * lit - g) * out, b + (0.76F + 0.08F * lit - b) * out);
   }

   // ---------------------------------------------------------------- who is here

   /** How somebody walks by themselves, the floor's own pace taken off: how fast now, how far in all, and the tick that was reckoned. */
   private static final class Gait {
      float fast, was, far, farWas;
      int tick = -1;
   }

   private static final Map<FloorMob, Gait> GAITS = new WeakHashMap<>();

   private static Gait gait(FloorMob mob) {
      Gait g = GAITS.computeIfAbsent(mob, k -> new Gait());
      if (g.tick != mob.tickCount) {
         g.tick = mob.tickCount;
         Vec3 by = GateD6Deck.carried(mob);
         float went = (float)Math.min(1.0, Math.hypot(mob.getX() - mob.xo - by.x, mob.getZ() - mob.zo - by.z));
         g.was = g.fast;
         g.fast += (Math.clamp((went - 0.012F) * 7.0F, 0.0F, 1.0F) - g.fast) * 0.35F;
         g.farWas = g.far;
         g.far += went;
      }
      return g;
   }

   @Override
   void pose(FloorMob mob, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int act, float t, float walk, float step, float dying) {
      Gait g = gait(mob);
      walk = Mth.lerp(partial, g.was, g.fast);
      step = Mth.lerp(partial, g.farWas, g.far);
      if (mob instanceof GateD6Crowd.Galloper) {
         GateD6Moves.horse(p, act, t, age + mob.getId() * 17, walk, step / 2.6F, dying, mob.flag(GateD6Crowd.Galloper.RUNS), mob instanceof GateD6Crowd.DrumHorse);
      } else if (mob instanceof GateD6Crowd.Hoopla) {
         int hoops = 0;
         for (int i = 0; i < 4; i++) {
            hoops += mob.flag(i) ? 0 : 1;
         }
         GateD6Moves.hoopla(p, act, t, age + mob.getId() * 17, walk, step / 1.9F, dying, hoops);
      } else if (mob instanceof GateD6Ringmaster lord) {
         GateD6Moves.ringmaster(p, act, t, age, walk, step / 2.0F, dying, lord.lasts(), lord.flag(GateD6Ringmaster.STOPPED), lord.flag(GateD6Ringmaster.HOLDS), lord.flag(GateD6Ringmaster.RUNS));
      }
   }

   // ---------------------------------------------------------------- what stands here

   /** Takes something that was put down on a deck round with it: the state's two lowest bits say on which. */
   private static void along(FloorProp prop, PoseStack stack, float partial, int state) {
      int deck = (state & 3) - 1;
      Vec3 middle = deck < 0 ? null : GateD6Deck.middle(deck);
      if (middle == null) {
         return;
      }
      double turned = GateD6Deck.rode(prop, deck, partial);
      Vec3 by = GateD6Deck.step(prop.getX() - middle.x, prop.getZ() - middle.z, turned);
      double yaw = Math.toRadians(prop.getYRot()), c = Math.cos(yaw), s = Math.sin(yaw), size = prop.size();
      stack.translate((by.x * c + by.z * s) / size, 0, (by.z * c - by.x * s) / size);
      stack.mulPose(Axis.YP.rotationDegrees((float)turned));
   }

   @Override
   void pose(FloorProp prop, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int state, float since) {
      float clock = prop.level().getGameTime() % 72000L + partial;
      switch (shape) {
         case "hall" -> hall(prop, p, clock, state, since, partial);
         case "gear0", "gear1", "gear2" -> p.turn("gear", 0, (float)GateD6Deck.shown(shape.charAt(4) - '0', partial), 0);
         case "rails" -> {
            for (int i = 0; i < GateD6Deck.RAILS.length; i++) {
               if ((state >> i & 1) == 0) {
                  p.hide("r" + i);
               } else {
                  p.size("r" + i, 1, 0.6F + 0.4F * sin(clock * 0.8F), 1);
               }
            }
         }
         case "ride" -> ride(p, state, since);
         case "mark" -> {
            along(prop, stack, partial, state);
            float k = Math.clamp(age / Math.max(1, state >> 2), 0.02F, 1.0F);
            p.size("grow", k, 1, k).turn("ring", 0, age * 3, 0);
            if (age > (state >> 2)) {
               p.hide("ring").hide("grow");
            }
         }
         case "hoop" -> {
            along(prop, stack, partial, state);
            float far = (state >> 2) / 10.0F, k = Math.clamp((age - 10) / 12.0F, 0.0F, 1.0F);
            if (age < 10) {
               p.hide("hoop");
            }
            if (age > 22) {
               p.hide("ring");
            }
            float gone = 1 - 0.99F * ramp(age, 46, 52), wide = (0.62F + 0.38F * k) * gone;
            p.move("hoop", 0, 2.9F * (1 - k) + 7.0F * k * (1 - k), far * (1 - k)).size("hoop", wide, 1, wide).turn("hoop", 24 * sin(k * 9) * (1 - k) + 5 * hold(age, 22, 23, 24, 30) * sin(age * 2), age * 24 * (1 - k), 0);
         }
         case "roller" -> {
            float at = state == 0 ? 0.5F * since : Math.max(0, (state - 1) / 100.0F - 0.75F * since);
            stack.translate(0, 0, at);
            p.turn("go", (float)Math.toDegrees(at / 0.6F), 0, 0);
         }
         case "lever" -> {
            p.turn("arm", state == 1 ? 64 * ramp(since, 0, 7) - 6 * hold(since, 7, 9, 10, 14) : 64 * (1 - ramp(since, 0, 30)), 0, 0);
            if (state == 1) {
               p.mode("bulb", 1);
            }
         }
         case "ringarm" -> {
            p.turn("arm", state == 0 ? -62 * (1 - ramp(since, 0, 16)) * (age > 20 ? 1 : 0) : -62 * ramp(since, state == 2 ? 10 : 0, state == 2 ? 30 : 7), 0, 0).turn("ring", 0, 0, 9 * sin(clock * 0.09F));
            if (state == 2) {
               p.hide("ring");
            }
         }
         case "striker" -> {
            float up = state == 1 ? Math.min(ramp(since, 0, 12), 1 - ramp(since, 430, 500)) : 0;
            p.move("weight", 0, 5.1F * up, 0).move("pad", 0, state == 1 ? -0.12F * hold(since, 0, 1, 3, 9) : 0, 0).turn("bell", 0, 0, state == 1 ? 16 * hold(since, 11, 12, 16, 60) * sin(since * 0.9F) : 0);
            if (state == 1 && since > 60 || dry(0, 1) > 0 && moodSince() > 134) {
               p.mode("bulbs", 1);
            }
         }
         case "queue" -> {
            float open = state == 0 ? 0 : state == 2 ? 1 : ramp(since, 0, 26);
            p.turn("leafL", 0, 96 * open, 0).turn("leafR", 0, -96 * open, 0);
            if (state >= 2 && since > GateD6.out("bq")) {
               p.mode("bq", 1);
            }
         }
         case "car" -> {
            // now and then the current still finds one
            int at = (int)(clock + prop.getX() * 31 + prop.getZ() * 57) % 137;
            if (at < 0 || at > 5 || at == 3 || mood() == GateD6.CLEAR) {
               p.hide("spark");
            }
         }
         case "ringmaster" -> {
            along(prop, stack, partial, state);
            GateD6Moves.still(p);
         }
         default -> {
         }
      }
   }

   private static void ride(DeepArt.Pose p, int state, float since) {
      boolean halted = GateD6Deck.halted(state);
      float runs = (float)GateD6Deck.runs(state), r = (float)GateD6Deck.RAILS[GateD6Deck.rail(state)];
      float high = halted ? 8 * ramp(since, 0, GateD6Deck.UP) : since < GateD6Deck.GO ? 8 * (1 - ramp(since, 0, GateD6Deck.DOWN)) : 8 * ramp(since, GateD6Deck.GO + runs, GateD6Deck.GO + runs + GateD6Deck.UP);
      float off = halted ? 1 - ramp(since, 0, 8) : ramp(since, GateD6Deck.GO - 4, GateD6Deck.GO + 6) * (1 - ramp(since, GateD6Deck.GO + runs - 4, GateD6Deck.GO + runs + 6));
      for (int i = 0; i < 3; i++) {
         String n = "" + (char)('x' + i);
         float a = (float)Math.toDegrees(GateD6Deck.at(state, i, since));
         p.turn("c" + i, 0, -a, 0).move("g" + i, r, high, 0).turn("g" + i, 0, GateD6Deck.back(state) ? 180 : 0, 0);
         GateD6Moves.rider(p, n, since * 0.17F + i * 0.3F, off);
         // their poles end under the roof, however high they hang
         p.size(n + "pole", 1, Math.max(0.05F, (11.0F - high - 2.45F) / 6.5F), 1);
      }
   }

   private static final String[] CHASE = {"be0", "be1", "be2"}, FAIR = {"br", "bt", "bd", "bf", "ba", "bl0", "bl1", "bs0", "bs1", "bs2", "s0", "s1", "s2", "s3", "s4"};

   private static void hall(FloorProp prop, DeepArt.Pose p, float clock, int state, float since, float partial) {
      int arr = state & GateD6.OTHER;
      boolean ending = (state & GateD6.ENDING) != 0, gears = GateD6Deck.middle(2) != null;
      // in pictures without a fight there are no clocks: it turns by itself
      float little = gears ? (float)GateD6Deck.shown(0, partial) : clock * 0.55F, inner = gears ? (float)GateD6Deck.shown(1, partial) : clock * 0.14F, outer = gears ? (float)GateD6Deck.shown(2, partial) : clock * 0.14F;
      p.hide("deck0" + (1 - arr));
      if (arr == 1) {
         p.hide("st1").hide("st2").hide("w2").hide("w3");
      }
      p.turn("deck0" + arr, 0, little, 0).turn("deck1", 0, inner, 0).turn("deck2", 0, outer, 0).turn("roof", 0, outer, 0);
      // the horses rise and fall with the turning, so they slow with it; at the end they sink and stand
      for (int k = 0; k < GateD6Shapes.HORSES; k++) {
         float high = (float)GateD6Shapes.horse(k)[2], sunk = ending ? ramp(since, GateD6.sinks(k), GateD6.sinks(k) + 46) : 0, by = 0.55F * sin(outer * 0.11F + k * 1.7F) * (1 - sunk) - (high - 0.15F) * sunk;
         p.move("h" + k, 0, by, 0).size("q" + k, 1, (11.3F - high - by - 1.6F) / (11.3F - high - 1.6F), 1);
         if (sunk > 0.98F) {
            p.mode("h" + k, 1);
         }
      }
      // the great wheel, the engine
      float gone = ending ? since < 240 ? since * since / 480 : since - 120 : 0, wheel = (clock - gone) * 0.11F;
      p.turn("stand", 0, 24, 0).turn("wheel", 0, 0, wheel);
      for (int i = 0; i < 16; i++) {
         p.turn("cab" + i, 0, 0, -wheel + 2 * sin(clock * 0.03F + i));
      }
      p.turn("fly", outer * 9, 0, 0).move("piston", 0.5F * sin(outer * 9 * Mth.DEG_TO_RAD), 0, 0);
      float wind = ending ? 1 - 0.7F * ramp(since, 100, 300) : 1;
      for (int i = 0; i < 5; i++) {
         p.turn("w" + i, 4 * sin(clock * 0.04F + i * 1.3F) * wind, 0, 0);
      }
      bulbs(p, clock, ending, since);
      if (arr == 1) {
         glow(p, "bs1", 3, false);
         glow(p, "bs2", 3, false);
      }
      rain(prop, p, clock, arr);
   }

   /** One group of bulbs: 0 lit, 1 out, 3 not there. In a red gate its red twin is seen in its place. */
   private static void glow(DeepArt.Pose p, String group, int mode, boolean red) {
      p.mode(group, red ? 3 : mode).mode("red_" + group, red ? mode : 3);
   }

   private static void bulbs(DeepArt.Pose p, float clock, boolean ending, float since) {
      boolean red = red(), dark = dark() && !ending;
      int run = (int)(clock / 7) % 3;
      for (int i = 0; i < 3; i++) {
         glow(p, CHASE[i], ending ? since > GateD6.out(CHASE[i]) ? 1 : 0 : i == run || dark && i == (run + 1) % 3 ? 1 : 0, red);
      }
      for (int i = 0; i < FAIR.length; i++) {
         // in the dark two in three are dead, and the rest cannot be relied on
         float at = (clock * 0.7F + i * 37) % 90;
         glow(p, FAIR[i], ending ? since > GateD6.out(FAIR[i]) ? 1 : 0 : dark && (i % 3 != 0 || at < 5 || at > 9 && at < 12) ? 1 : 0, red);
      }
      for (int i = 0; i < 16; i++) {
         glow(p, "bw" + i, ending ? since > GateD6.out("bw" + i) ? 1 : 0 : dark && i % 3 != 0 ? 1 : 0, red);
      }
   }

   /** Streaks in cells that all look alike: those round the camera are drawn, but none under a roof. */
   private static void rain(FloorProp prop, DeepArt.Pose p, float clock, int arr) {
      float stops = mood() == GateD6.CLEAR ? ramp(moodSince(), 0, 70) : 0;
      Vec3 eye = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition().subtract(prop.position());
      int n = GateD6Shapes.CELLS, wide = GateD6Shapes.CELL, tall = GateD6Shapes.FALL;
      int bx = (int)Math.floor(eye.x / wide) - n / 2, bz = (int)Math.floor(eye.z / wide) - n / 2;
      double fall = clock * 0.95 % tall, y = Math.floor((eye.y - 6 + fall) / tall) * tall - fall;
      for (int i = 0; i < n; i++) {
         for (int k = 0; k < n; k++) {
            String bone = "r" + (i * n + k);
            double x = (bx + i + 0.5) * wide, z = (bz + k + 0.5) * wide;
            int roofs = 0;
            for (int c = 0; c < 4; c++) {
               roofs += GateD6.covered(arr, x + (c % 2 * 2 - 1) * 2.0, z + (c / 2 * 2 - 1) * 2.0) ? 1 : 0;
            }
            if (roofs > 1 || GateD6.covered(arr, x, z) || stops >= 1 || (i * 5 + k * 3) % 7 < stops * 7) {
               p.hide(bone);
            } else {
               p.move(bone, (float)x, (float)y, (float)z);
            }
         }
      }
   }
}
