package com.sololeveling.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.sololeveling.FloorMob;
import com.sololeveling.FloorProp;
import com.sololeveling.GateE6;
import com.sololeveling.GateE6Beast;
import com.sololeveling.GateE6Maker;
import com.sololeveling.GateE6Shapes;
import com.sololeveling.GateE6Wind;
import net.minecraft.util.Mth;
import org.joml.Vector3f;

/** Kite Hill as it is seen: noon, the biggest sky there is, and everything in it on the wind. */
final class GateE6Art extends FloorArt {
   private static final float RAD = (float)(Math.PI / 180.0);
   private static final int MIDDLE = -6;
   private static final double[][] KITE = new double[GateE6Shapes.KITES][], FLOCK = new double[GateE6Shapes.FLOCKS][], CLUMP = new double[GateE6Shapes.GRASS][], CLOUD = new double[GateE6Shapes.CLOUDS][];
   private static final boolean[][] GROWS = new boolean[2][GateE6Shapes.GRASS];

   GateE6Art() {
      for (int i = 0; i < KITE.length; i++) {
         KITE[i] = GateE6Shapes.kite(i);
      }
      for (int i = 0; i < FLOCK.length; i++) {
         FLOCK[i] = GateE6Shapes.flock(i);
      }
      for (int i = 0; i < CLOUD.length; i++) {
         CLOUD[i] = GateE6Shapes.cloud(i);
      }
      for (int i = 0; i < CLUMP.length; i++) {
         CLUMP[i] = GateE6Shapes.clump(i);
         GROWS[0][i] = GateE6Shapes.grows(i, 0);
         GROWS[1][i] = GateE6Shapes.grows(i, 1);
      }
   }

   // ---------------------------------------------------------------- its air

   private static float gale() {
      return mood() == GateE6.GALE ? ramp(moodSince(), 0, 60) : 0.0F;
   }

   private static final int[] NOON = {0x6E9A78, 0xA8D0DC, 0xD2ECFA, 0x74BEF2, 0x2E7FDC}, STORM = {0x6A6450, 0xA89468, 0xF4D08A, 0x9A9C9C, 0x4E6484};

   @Override
   void sky(GateSky sky) {
      float low = gale();
      int[] now = new int[5];
      for (int i = 0; i < 5; i++) {
         now[i] = GateSky.mix(NOON[i], STORM[i], low);
      }
      sky.dome(now);
      sky.disc(-52, 50, 4.2, GateSky.mix(0xFFFFFFF4, 0xFFFFF0C8, low), 34, GateSky.mix(0x70FFF6D8, 0x90FFD890, low));
      sky.bank(-14, 4.5, 3.4, GateSky.mix(0xE0A9CFE4, 0xE0B09E80, low), 0, 4);
      sky.bank(-14, 2.4, 2.6, GateSky.mix(0xF08FBFC8, 0xF0948A68, low), 0, 9);
   }

   @Override
   int fog() {
      return GateSky.mix(0xD2ECFA, 0xF0D092, gale()) & 0xFFFFFF;
   }

   @Override
   float fogNear() {
      return 70.0F;
   }

   @Override
   float fogFar() {
      return 340.0F;
   }

   @Override
   void light(float lit, float sky, Vector3f colours) {
      float low = gale();
      colours.set(1.0F + 0.06F * lit, 0.99F + 0.04F * lit - 0.06F * low, 0.94F + 0.02F * lit - 0.2F * low);
   }

   // ---------------------------------------------------------------- who is here

   @Override
   void pose(FloorMob mob, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int act, float t, float walk, float step, float dying) {
      float clock = age + mob.getId() * 17;
      // where the wind goes, seen from this creature, and how hard it pulls at its cloth
      float to = (GateE6Gale.points() + Mth.rotLerp(partial, mob.yBodyRotO, mob.yBodyRot)) * RAD;
      FloorProp hall = GateE6Gale.hall();
      float pull = Math.max(0.35F * Math.min(1, GateE6Gale.strength() / 0.35F), hall == null ? 0 : GateE6Gale.gust(mob.getX() - hall.getX(), mob.getZ() - hall.getZ()));
      if (mob instanceof GateE6Beast.Tatter) {
         GateE6Moves.tatter(p, act, t, clock, walk, step, dying, to, pull, mob.flag(GateE6Beast.Tatter.CLINGS), mob.flag(GateE6Beast.Tatter.LONG));
      } else if (mob instanceof GateE6Beast.Sailhare) {
         GateE6Moves.sailhare(p, act, t, clock, walk, step, dying, to, pull);
      } else if (mob instanceof GateE6Beast.Thistleback) {
         GateE6Moves.thistleback(p, act, t, clock, walk, step, dying, mob.flag(GateE6Beast.Thistleback.BARE));
      } else if (mob instanceof GateE6Maker) {
         GateE6Moves.maker(p, act, t, clock, walk, step, dying, to, pull);
      }
   }

   // ---------------------------------------------------------------- what flies and stands here

   @Override
   void pose(FloorProp prop, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int state, float since) {
      float clock = prop.level().getGameTime() % 72000L + partial;
      switch (shape) {
         case "hall" -> {
            GateE6Gale.look(prop, clock, state, since);
            hall(p, clock, state, since);
         }
         case "dart" -> {
            float left = 1 - Math.min(1, since / Math.max(1, state)), lies = since - state;
            p.move("dart", 0, 15 * left, -13.2F * left).turn("dart", 0, 0, 40 * left * sin(since * 0.5F));
            if (lies > 0) {
               p.turn("dart", 7 * sin(lies * 1.9F) * (1 - ramp(lies, 0, 14)), 0, 0).move("dart", 0, -1.1F * ramp(lies, 24, 40), 0);
            }
         }
         case "down" -> {
            float left = 1 - Math.min(1, since / Math.max(1, state)), gone = ramp(since - state, 2, 13);
            for (int i = 0; i < 6; i++) {
               p.move("seed" + i, 0.5F * left * sin(clock * 0.12F + i), 4.2F * left + 0.25F * i * left - 0.4F * gone, 0.5F * left * sin(clock * 0.1F + i * 2)).turn("seed" + i, 10 * sin(clock * 0.14F + i), clock * 5 + i * 60, 10 * sin(clock * 0.11F + i * 2)).size("seed" + i, 1 - gone, 1 - gone, 1 - gone);
            }
         }
         case "unflown" -> unflown(p, prop, clock, state, since);
         default -> {
         }
      }
   }

   private static void unflown(DeepArt.Pose p, FloorProp prop, float clock, int state, float since) {
      float to = GateE6Gale.points(), pull = GateE6Gale.strength();
      if (state == 0) {
         // caught by its tail in the thorn, tugging
         p.turn("kite", 14 + 7 * sin(clock * 0.09F) * (0.4F + pull), 28 + 9 * sin(clock * 0.05F), 24 + 11 * sin(clock * 0.13F) * (0.4F + pull));
         p.turn("tail", 10 * sin(clock * 0.1F), 0, -20 + 8 * sin(clock * 0.12F));
         return;
      }
      FloorProp hall = GateE6Gale.hall();
      double ox = hall == null ? 16 : prop.getX() - hall.getX(), oy = hall == null ? 4 : prop.getY() - hall.getY(), oz = hall == null ? 2 : prop.getZ() - hall.getZ();
      float up = state == 1 ? ramp(since, 6, 110) : 1, down = state == 2 ? ramp(since, 0, 76) : 0;
      float wx = sin(to * RAD), wz = Mth.cos(to * RAD), sway = 1.5F * sin(clock * 0.05F);
      float ax = wx * 9 + sway * wz, ay = 25 + 1.4F * sin(clock * 0.07F), az = MIDDLE + wz * 9 - sway * wx;
      float rock = down * (1 - down) * 4;
      p.move("kite", (float)(ax - ox) * up * (1 - down) + (float)(2.3 - ox) * down + 1.6F * rock * sin(since * 0.16F), (float)(ay - oy) * up * (1 - down) + (float)(6.35 - oy) * down + 5 * up * (1 - up), (float)(az - oz) * up * (1 - down) + (float)(-4.3 - oz) * down);
      float free = ramp(since, 0, 24) * (1 - down);
      if (state == 2) {
         free = 1 - down;
      }
      p.turn("kite", 34 * free - 88 * down + 26 * rock * sin(since * 0.16F + 1), (to + 180) * (state == 1 ? ramp(since, 0, 30) : 1), 9 * sin(clock * 0.11F) * free);
      p.turn("tail", -52 * free * Math.min(1, pull * 2.4F) + 12 * sin(clock * 0.2F) * free, 10 * sin(clock * 0.16F), 0);
   }

   private static void hall(DeepArt.Pose p, float clock, int state, float since) {
      int way = GateE6Wind.way(state), arrangement = GateE6Wind.arrangement(state);
      boolean still = GateE6Wind.what(state) == GateE6Wind.STILL, gust = GateE6Wind.what(state) == GateE6Wind.GUST;
      float to = GateE6Gale.points(), pull = GateE6Gale.strength(), over = still ? since : 0;
      p.hide("stones" + (1 - arrangement)).hide("turf" + (1 - arrangement));
      for (int i = 0; i < 6; i++) {
         for (int k = 0; k < GateE6Shapes.RIBBONS; k++) {
            p.hide("r" + (1 - arrangement) + "_" + i + "_" + k).hide("r" + (1 - arrangement) + "_" + i + "_" + k + "b");
         }
      }
      p.turn("cap", 0, to + 180, 0).turn("sails", 0, 0, -GateE6Gale.sails());
      kites(p, clock, to, pull, over, still);
      double wx = GateE6Wind.wx(way), wz = GateE6Wind.wz(way);
      for (int i = 0; i < CLUMP.length; i++) {
         String bone = "g" + i;
         if (!GROWS[arrangement][i]) {
            p.hide(bone);
            continue;
         }
         double[] c = CLUMP[i];
         float blown = gust ? (float)(GateE6Wind.blows(way, since, c[0], c[2]) * GateE6Wind.open(arrangement, way, c[0], c[2])) : 0;
         float lean = (still ? Math.min(1, pull / 0.35F) : 1) * (13 + 6 * sin(clock * 0.09F - (float)(c[0] * wx + c[2] * wz) * 0.35F)) * (1 - blown) + blown * (66 + 6 * sin(clock * 0.8F + i));
         p.turn(bone, lean, to, 0);
      }
      ribbons(p, arrangement, clock, to, pull);
      wind(p, clock, way, arrangement, since, to, pull, gust);
      for (int i = 0; i < CLOUD.length; i++) {
         double[] c = CLOUD[i];
         float x = wrap((float)c[0] + GateE6Gale.cloudX(), 210), z = wrap((float)c[2] + GateE6Gale.cloudZ(), 210), size = 1 - ramp(Math.max(Math.abs(x), Math.abs(z)), 165, 208);
         p.move("c" + i, x - (float)c[0], 0, z - (float)c[2]).size("c" + i, Math.max(0.01F, size), Math.max(0.01F, size), Math.max(0.01F, size));
      }
   }

   private static float wrap(float v, float half) {
      return v - 2 * half * Mth.floor((v + half) / (2 * half));
   }

   /** Kites stand down the wind from their pegs. When it drops, every one of them comes down. */
   private static void kites(DeepArt.Pose p, float clock, float to, float pull, float over, boolean still) {
      float hard = Math.clamp((pull - 0.35F) / 0.65F, 0, 1);
      for (int i = 0; i < KITE.length; i++) {
         double[] k = KITE[i];
         float a = (to + (9 + 7 * hard) * sin(clock * (0.021F + 0.03F * hard) + i * 1.9F)) * RAD, high = ((float)k[4] - 13 * hard + 4 * sin(clock * 0.017F + i * 2.7F)) * RAD, far = (float)k[3];
         float x = sin(a) * Mth.cos(high) * far, y = sin(high) * far, z = Mth.cos(a) * Mth.cos(high) * far;
         String kite = "k" + i, line = "l" + i, tail = "t" + i;
         float starts = GateE6.FIRST_DOWN - 14 + (i * 37 % 100) * 1.05F, down = still ? ramp(over, starts, starts + 78) : 0;
         float whips = (4 + 16 * hard) * sin(clock * (0.22F + 0.3F * hard) + i);
         if (down <= 0) {
            p.move(kite, x, y, z).turn(kite, 9 * hard + 3 * sin(clock * 0.06F + i), to + 180, whips * 0.5F);
            if (k[6] != 4) {
               p.turn(tail, whips * 0.4F, whips, 0);
            }
            // the line is one block long: it is turned to the kite and drawn out to it
            p.turn(line, (float)Math.toDegrees(Math.acos(y / far)), (float)Math.toDegrees(Math.atan2(x, z)), 0).size(line, 1, far, 1);
            continue;
         }
         p.hide(line);
         // where it comes to lie: half way back to its peg, and not on the mill or the heart
         double lx = k[0] + x * 0.45, lz = k[2] + z * 0.45, off = Math.hypot(lx, lz + 21);
         if (off < 8.5) {
            lx *= 8.5 / Math.max(off, 0.5);
            lz = -21 + (lz + 21) * 8.5 / Math.max(off, 0.5);
         }
         off = Math.hypot(lx, lz - MIDDLE);
         if (off < 4) {
            lx += 5;
         } else if (off > 24 && i % 4 != 3) {
            // most of them come down on the hill itself
            double near = 13 + i * 7 % 11;
            lx *= near / off;
            lz = MIDDLE + (lz - MIDDLE) * near / off;
         }
         // flat on the grass, its head uphill
         off = Math.hypot(lx, lz - MIDDLE);
         float lies = off > 12 && off < 27 ? -68 : -88, round = Mth.wrapDegrees((float)Math.toDegrees(Math.atan2(lx, lz - MIDDLE)) - to - 180);
         float rock = 4 * down * (1 - down), sway = sin(over * 0.13F + i);
         float gx = (float)(lx - k[0]), gz = (float)(lz - k[2]), gy = (float)(GateE6Shapes.ground(lx, lz) + 0.34 + 0.03 * (i % 9) - k[1]);
         p.move(kite, x + (gx - x) * down + 3.2F * rock * sway, y + (gy - y) * down, z + (gz - z) * down + 2 * rock * sin(over * 0.1F + i * 2));
         p.turn(kite, lies * down + 30 * rock * sin(over * 0.13F + i + 1.4F), to + 180 + round * down, 34 * rock * sway);
         if (k[6] != 4) {
            p.turn(tail, -40 * rock, 0, 24 * down * sin(i * 3.1F));
         }
      }
      for (int i = 0; i < FLOCK.length; i++) {
         double[] f = FLOCK[i];
         String bone = "f" + i;
         float starts = GateE6.FIRST_DOWN - 10 + (i * 29 % 100) * 0.9F, down = still ? ramp(over, starts, starts + 88) : 0, rock = 4 * down * (1 - down);
         // three flocks come down on the top, the others on the fields; all lie flat
         boolean top = i < 3;
         double lx = top ? 4.5 * Math.cos(i * 2.1) : f[0], lz = top ? MIDDLE + 4.5 * Math.sin(i * 2.1) : f[2], ly = (top ? 6 : GateE6Shapes.ground(lx, lz)) + 0.3 + 0.05 * i % 0.3;
         p.move(bone, (float)(lx - f[0]) * down + (1 - down) * (2 + 3 * hard) * sin(clock * 0.02F + i) + 4 * rock * sin(over * 0.09F + i), (float)(ly - f[1]) * down + (1 - down) * 1.6F * sin(clock * 0.027F + i * 2), (float)(lz - f[2]) * down + 4 * rock * sin(over * 0.07F + i * 2));
         float small = top ? 1 - 0.4F * down : 1;
         p.turn(bone, -88 * down, to + 180 + 70 * i * down, 5 * hard * (1 - down) * sin(clock * 0.2F + i) + 7 * rock * sin(over * 0.11F + i)).size(bone, small, small, 1 - 0.985F * down);
      }
   }

   private static void ribbons(DeepArt.Pose p, int arrangement, float clock, float to, float pull) {
      for (int i = 0; i < 6; i++) {
         double[] stone = GateE6Shapes.stone(arrangement, i);
         float here = Math.max(pull * 0.8F, GateE6Gale.gust(stone[0] - 0.5 * GateE6Wind.wx(0), stone[1]));
         for (int k = 0; k < GateE6Shapes.RIBBONS; k++) {
            String bone = "r" + arrangement + "_" + i + "_" + k;
            float beat = clock * (0.25F + 0.5F * here) + i * 2 + k * 1.3F, hang = 84 * (1 - Math.min(1, here * 1.5F));
            p.turn(bone, hang + 12 * here * sin(beat), to + 16 * here * sin(beat * 0.8F) + (k - 1.5F) * 7, 0);
            p.turn(bone + "b", -hang * 0.1F + 20 * here * sin(beat - 1.2F), 26 * here * sin(beat * 0.8F - 1.2F), 0);
         }
      }
   }

   /** What shows the wind itself: the front, and the streaks behind it. Behind a stone there are none. */
   private static void wind(DeepArt.Pose p, float clock, int way, int arrangement, float since, float to, float pull, boolean gust) {
      double wx = GateE6Wind.wx(way), wz = GateE6Wind.wz(way);
      float front = (since - GateE6Wind.SETS_OUT) * GateE6Wind.PACE - GateE6Wind.OUT;
      for (int i = 0; i < GateE6Shapes.FRONT; i++) {
         double beside = (i - (GateE6Shapes.FRONT - 1) / 2.0) * 2.15, along = front - 0.03 * beside * beside * 0.25, x = wx * along - wz * beside, z = wz * along + wx * beside + MIDDLE;
         if (!gust || front < -30 || front > 30 || Math.hypot(x, z - MIDDLE) > 27 || GateE6Wind.open(arrangement, way, x, z) < 0.5) {
            p.hide("w" + i);
            continue;
         }
         float beat = 0.8F + 0.35F * sin(clock * 0.9F + i * 2);
         p.move("w" + i, (float)x, (float)GateE6Shapes.ground(x, z) + 0.1F, (float)z).turn("w" + i, -12, to, 0).size("w" + i, 1, 1.5F * beat, 1.6F);
      }
      for (int i = 0; i < GateE6Shapes.STREAKS; i++) {
         float a = (i * 0.618034F) % 1, b = (i * 0.754878F) % 1, c = (i * 0.569840F) % 1;
         double along = -32 + (clock * (gust ? 1.35F : 0.45F) + c * 640) % 64, beside = (a - 0.5) * 52, x = wx * along - wz * beside, z = wz * along + wx * beside + MIDDLE;
         float shows = gust ? (float)(GateE6Wind.blows(way, since, x, z) * GateE6Wind.open(arrangement, way, x, z)) : 0;
         if (i % 6 == 0) {
            shows = Math.max(shows, 0.45F * Math.min(1, pull * 2.6F) * (gust ? 0.5F : 1));
         }
         shows *= ramp((float)along, -32, -22) * (1 - ramp((float)along, 22, 32));
         if (shows < 0.05F) {
            p.hide("s" + i);
            continue;
         }
         float y = (float)GateE6Shapes.ground(x, z) + 0.5F + 3.4F * b;
         p.move("s" + i, (float)x, y + 0.25F * sin(clock * 0.2F + i), (float)z).turn("s" + i, 3 * sin(clock * 0.15F + i), to, 0).size("s" + i, shows, shows, 0.5F + 0.9F * shows);
      }
   }
}
