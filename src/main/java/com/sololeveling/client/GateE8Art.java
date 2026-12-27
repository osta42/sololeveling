package com.sololeveling.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.sololeveling.FloorMob;
import com.sololeveling.FloorProp;
import com.sololeveling.GateE8;
import com.sololeveling.GateE8Double;
import com.sololeveling.GateE8Groom;
import com.sololeveling.GateE8Guest;
import com.sololeveling.GateE8Shapes;
import net.minecraft.util.Mth;
import org.joml.Vector3f;

/** The Fox Wedding as it is seen: a low gold sun, rain through it, and every shadow lying the same way. */
final class GateE8Art extends FloorArt {
   private static final float RAD = (float)(Math.PI / 180.0);
   /** The way shadows fall, from south to east; the rain's fall in a tick. */
   private static final float AWAY = 60.0F, FALLS = 0.8F;

   GateE8Art() {
   }

   // ---------------------------------------------------------------- its air

   private static float amber() {
      if (mood() == GateE8.AMBER) {
         return ramp(moodSince(), 0, 60);
      }
      return mood() == GateE8.CLEAR && roll() != null && roll().red() ? 1 - ramp(moodSince(), 0, 40) : 0;
   }

   private static float clear() {
      return mood() == GateE8.CLEAR ? ramp(moodSince(), 0, 70) : 0;
   }

   private static final int[] GOLD = {0x7C8C58, 0xD8CC90, 0xFBE6AC, 0xDCD8AE, 0x92BCC4}, DEEP = {0x6A5C38, 0xB48C50, 0xF6BC68, 0xB89C7C, 0x5C6C84}, WASHED = {0x8CB07C, 0xCFE4DC, 0xD6EEF6, 0x84C4EE, 0x4596DC};
   private static final int[] BOW = {0xE2483C, 0xF08A34, 0xF6DE4C, 0x5CC25C, 0x4694DC, 0x5A5CC4, 0x8C50B4};

   @Override
   void sky(GateSky sky) {
      float low = amber(), after = clear();
      int[] now = new int[5];
      for (int i = 0; i < 5; i++) {
         now[i] = GateSky.mix(GateSky.mix(GOLD[i], DEEP[i], low), WASHED[i], after);
      }
      sky.dome(now);
      // the sun, in the west-north-west: everything's shadow says so
      sky.disc(116.5, 27, 4.6, GateSky.mix(0xFFFFFBE8, 0xFFFFE2A0, low), 40, GateSky.mix(GateSky.mix(0xB0FFE9A8, 0xC0FFB860, low), 0x60FFF6D8, after));
      sky.bank(-14, 8, 5, GateSky.mix(GateSky.mix(0x90FFF0C4, 0xA0E8A868, low), 0x60FFFFFF, after), 0.12, 4);
      sky.bank(-14, 4.5, 3, GateSky.mix(GateSky.mix(0xC0E8DCA4, 0xC0C89860, low), 0xB0BCD8C8, after), 0.05, 9);
      if (after > 0.01F) {
         float bow = ramp(moodSince(), 14, 80);
         for (int i = 0; i < BOW.length; i++) {
            sky.disc(300, -9, 40.5 - i * 0.95, 0x00FFFFFF, 2.0, (int)(170 * bow) << 24 | BOW[i]);
         }
         sky.disc(300, -9, 49.5, 0x00FFFFFF, 1.6, (int)(46 * bow) << 24 | BOW[0]);
         sky.disc(300, -9, 48.4, 0x00FFFFFF, 1.6, (int)(46 * bow) << 24 | BOW[4]);
      }
   }

   @Override
   int fog() {
      return GateSky.mix(GateSky.mix(0xF2E2AE, 0xDCA868, amber()), 0xD8EDF0, clear()) & 0xFFFFFF;
   }

   @Override
   float fogNear() {
      return 26.0F + 60.0F * clear();
   }

   @Override
   float fogFar() {
      return 210.0F + 190.0F * clear();
   }

   @Override
   void light(float lit, float sky, Vector3f colours) {
      float low = amber(), after = clear();
      // warm in the open, and blue near the lanterns
      colours.set(1.0F - 0.04F * low - 0.1F * lit * (1 - after), 0.95F - 0.1F * low + 0.04F * after + 0.02F * lit, 0.76F - 0.2F * low + 0.2F * after + 0.22F * lit * (1 - after));
   }

   // ---------------------------------------------------------------- who is here

   @Override
   void pose(FloorMob mob, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int act, float t, float walk, float step, float dying) {
      float clock = age + mob.getId() * 17;
      p.turn("shadow", 0, AWAY + (mob.tickCount == 0 ? mob.yBodyRot : Mth.rotLerp(partial, mob.yBodyRotO, mob.yBodyRot)), 0);
      if (mob instanceof GateE8Guest.Linkboy) {
         GateE8Moves.linkboy(p, act, t, clock, walk, step, dying);
      } else if (mob instanceof GateE8Guest.Rainkeeper) {
         GateE8Moves.rainkeeper(p, act, t, clock, walk, step, dying);
      } else if (mob instanceof GateE8Guest.Dowry) {
         GateE8Moves.dowry(p, act, t, clock, walk, step, dying);
      } else if (mob instanceof GateE8Groom groom) {
         p.hide("fox");
         // in the round of thrusts he waits for his own turn, as the two others do
         float own = act == GateE8Groom.LAST ? groom.thrusts(t) : 0;
         if (act == GateE8Groom.LAST) {
            act = own < 0 || own > 34 ? GateE8Groom.THREE : GateE8Groom.CLOSED;
            t = own < 0 ? 40 : own > 34 ? 40 : own;
         }
         GateE8Moves.groom(p, act, t, age, walk, step, dying);
      } else if (mob instanceof GateE8Double) {
         p.hide("man");
         GateE8Moves.groom(p, act, t, age, walk, step, 0);
      }
   }

   // ---------------------------------------------------------------- the wood and what stands in it

   @Override
   void pose(FloorProp prop, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int state, float since) {
      float clock = prop.level().getGameTime() % 72000L + partial;
      switch (shape) {
         case "hall" -> hall(p, clock, state, since);
         case "stone" -> {
            p.turn("shadow", 0, AWAY + prop.getYRot(), 0);
            if (state == 0) {
               p.hide("fire");
            } else {
               flicker(p, clock, ramp(since, 0, 12) + 0.6F * hold(since, 4, 8, 9, 16));
            }
         }
         case "litter" -> {
            // the blind is rolled up
            float up = state == 0 ? 0 : ramp(since, 0, 16) - 0.08F * hold(since, 13, 16, 16, 22);
            p.size("blind", 1, 1 - 0.88F * up, 1 + 3 * up);
         }
         case "him" -> {
            float far = state / 10.0F, k = ramp(since, 8, 76), going = hold(since, 8, 18, 64, 76), a = AWAY + prop.getYRot();
            p.move("him", 0, 0, far * k).turn("him", 0, a + 3 * going * sin(since * 0.42F), 0).size("him", 1 + 0.03F * going * sin(since * 0.42F), 1, 1 + 0.025F * going * sin(since * 0.84F));
         }
         case "pair" -> {
            float k = ramp(since, 24, 30) * Math.max(0, since - 24) * 0.21F, going = ramp(since, 24, 34), fade = 1 - ramp(since, 122, 146), x = sin(AWAY * RAD), z = Mth.cos(AWAY * RAD), out = ramp(since, 0, 18);
            // she comes out beside him, and they go
            p.move("him", x * k - 0.95F * z * going, 0, z * k + 0.95F * x * going).turn("him", 0, AWAY + 3 * going * sin(since * 0.4F), 0).size("him", fade, 1, fade);
            p.move("her", x * k + 1.05F * z * going + -1.0F * (1 - out), 0.012F, z * k - 1.05F * x * going - 2.4F * (1 - out)).turn("her", 0, AWAY + 3 * going * sin(since * 0.4F + 1.4F), 0).size("her", fade * Math.max(0.01F, out), 1, fade * Math.max(0.01F, out));
         }
         case "guest" -> GateE8Moves.guest(p, since, state, AWAY + prop.getYRot());
         case "hop" -> {
            // three skips, 12 ticks each, and a third of the way each
            float wide = state / 10.0F, at = Math.min(3, since / 12), in = at - (int)at, gone = 1 - ramp(since, 37, 43);
            p.move("fire", 0, 1.5F * 4 * in * (1 - in) * (at < 3 ? 1 : 0), wide * at / 3 + 0.01F);
            flicker(p, clock * 1.7F, gone * (1 - 0.25F * hold(in * 12, 0, 1, 2, 4)));
         }
         case "flame" -> {
            if (state < 0) {
               float k = ramp(since, -state - 3, -state + 3) * (1 - ramp(since, -state + 14, -state + 26));
               flicker(p, clock * 1.4F, 1.5F * k);
            } else {
               float left = 1 - Math.min(1, since / Math.max(1, state)), lies = since - state;
               p.move("fire", 0, 13 * left, 0);
               flicker(p, clock * 1.4F, lies < 0 ? 0.8F : 1.35F * (1 - ramp(lies, 8, 22)));
            }
         }
         case "gust" -> {
            float now = Math.min((float)GateE8Groom.FAR, since * (float)GateE8Groom.PACE), end = (float)(GateE8Groom.FAR / GateE8Groom.PACE), high = ramp(since, 0, 3) * (1 - ramp(since, end - 1, end + 6));
            for (int row = 0; row < GateE8Shapes.ROWS; row++) {
               float far = Math.max(0.2F, now - row * 0.62F);
               if (high <= 0.01F) {
                  p.hide("row" + row);
               } else {
                  p.move("row" + row, 0.12F * sin(since * 1.3F + row), 0, far).size("row" + row, far * 0.155F, high * (1 - 0.13F * row) * (0.9F + 0.1F * sin(since * 1.9F + row)), 1);
               }
            }
         }
         case "leaves" -> {
            for (int i = 0; i < GateE8Shapes.LEAVES; i++) {
               float a = i * 2.4F, out = (0.8F + 1.3F * (i * 0.37F % 1)) * (1 - (float)Math.exp(-since * 0.16F)), down = 0.0042F * since * since, k = 1 - ramp(since, 22, 38);
               p.move("leaf" + i, out * sin(a + since * 0.05F), 0.5F * out - down * (0.7F + i % 4 * 0.2F), out * Mth.cos(a + since * 0.05F)).turn("leaf" + i, since * (9 + i % 5 * 3), i * 40 + since * 7, since * 5).size("leaf" + i, k, k, k);
            }
         }
         case "ring" -> {
            float far = state / 10.0F * ramp(since, 0, 7), k = 1 - ramp(since, 7, 15);
            for (int i = 0; i < GateE8Shapes.DROPS; i++) {
               float a = 6.2832F * i / GateE8Shapes.DROPS;
               p.move("drop" + i, far * sin(a), 0.5F * k * sin(Math.min(3.14F, since * 0.4F)), far * Mth.cos(a)).turn("drop" + i, 0, a / RAD, 0).size("drop" + i, 0.3F + 0.6F * far, k, k);
            }
         }
         default -> {
         }
      }
   }

   private static void flicker(DeepArt.Pose p, float clock, float k) {
      if (k <= 0.01F) {
         p.hide("fire");
         return;
      }
      p.size("fire", k * (1 + 0.08F * sin(clock * 0.7F)), k * (1 + 0.16F * sin(clock * 0.53F)), k * (1 + 0.08F * sin(clock * 0.7F + 2))).turn("fire", 5 * sin(clock * 0.31F), clock * 5, 5 * sin(clock * 0.27F));
   }

   private static void hall(DeepArt.Pose p, float clock, int state, float since) {
      int arrangement = state & 1;
      boolean ends = (state & 2) != 0;
      float t = ends ? since : -1;
      p.hide("a" + (1 - arrangement));
      for (int i = 0; i < GateE8Shapes.COMMON + GateE8Shapes.WAYS; i++) {
         String name = i < GateE8Shapes.COMMON ? "c" + i : "w" + arrangement + "_" + (i - GateE8Shapes.COMMON);
         p.turn("l" + name, 5 * sin(clock * 0.06F + i * 1.9F), 0, 4 * sin(clock * 0.047F + i * 2.6F));
         if (t > GateE8.CLEARS + i * 5) {
            p.mode("l" + name, 1);
         }
      }
      rain(p, ends ? clock - since : clock, t);
   }

   /** The drops fall, slow down, hang in the air, and go out. */
   private static void rain(DeepArt.Pose p, float base, float t) {
      float high = GateE8Shapes.SKY, fallen = base * FALLS, k = 1;
      if (t >= 0) {
         float slow = GateE8.SLOWS, still = GateE8.HANGS, span = still - slow;
         fallen += FALLS * (Math.min(t, slow) + (t <= slow ? 0 : t >= still ? span * 0.5F : (t - slow) - (t - slow) * (t - slow) / (2 * span)));
         k = 1 - ramp(t, GateE8.GONE - 24, GateE8.GONE);
      }
      for (int i = 0; i < GateE8Shapes.CURTAINS; i++) {
         if (k <= 0.01F) {
            p.hide("rain" + i);
            continue;
         }
         float down = (fallen + i * high / GateE8Shapes.CURTAINS) % high;
         p.move("rain" + i, 0, high - down - 1.2F + (t > GateE8.HANGS ? 0.05F * sin(t * 0.08F + i) : 0), 0);
         if (k < 1) {
            // too many drops to be made small one by one: a curtain at a time goes out
            if (i * 7 % GateE8Shapes.CURTAINS >= k * GateE8Shapes.CURTAINS) {
               p.hide("rain" + i);
            }
         }
      }
   }
}
