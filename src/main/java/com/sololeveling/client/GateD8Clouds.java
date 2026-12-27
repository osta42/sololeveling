package com.sololeveling.client;

import com.sololeveling.HallMath;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;

/**
 * The sea of cloud and the storm that stands in it, painted on the sky: rounds with soft rims, laid from the farthest to
 * the nearest. Each has its place in the gate and is seen from the hunter's own eye, so that it moves as a real one would.
 */
final class GateD8Clouds {
   /** Where the storm stands, from the gate's middle. */
   private static final double X = -14, Y = -4, Z = -150;
   /** The gate's middle in the world; null until the storm has been seen. */
   private static Vec3 middle;

   /** One round of cloud: its place, its size, how far it is lit (0 to 1), and whether it is of the storm. */
   private record Round(double x, double y, double z, double r, double lit, double west, boolean storm) {
   }

   private static final List<Round> ALL = make();

   private GateD8Clouds() {
   }

   private static double hash(int a, int b) {
      return HallMath.hash(a, b, 381);
   }

   private static List<Round> make() {
      List<Round> all = new ArrayList<>();
      for (int i = 0; i < 96; i++) {
         double a = i * 2.39996, d = 26 + 190 * Math.pow((i + .5) / 96, .8), r = 9 + 8 * hash(i, 1) + d * .055;
         all.add(new Round(Math.cos(a) * d, -21 - r * .35 + d * .05 * hash(i, 2), -8 + Math.sin(a) * d, r, .55 + .45 * hash(i, 3), 0, false));
      }
      // the storm: a wide foot, a tower that leans, an anvil blown to the east
      for (int i = 0; i < 9; i++) {
         double a = i * 2.39996, d = 42 * Math.sqrt((i + .5) / 9);
         all.add(new Round(X + Math.cos(a) * d, Y - 6 + 5 * hash(i, 4), Z + Math.sin(a) * d * .5, 15 + 5 * hash(i, 5), .1, 0, true));
      }
      for (int row = 0; row < 7; row++) {
         for (int i = 0; i < 5; i++) {
            double a = Math.PI * 2 * i / 5 + row * .9, x = Math.cos(a) * (17 - 1.1 * row) + row * 1.4 + 4 * hash(row, i + 20);
            all.add(new Round(X + x, Y + 6 + row * 10 + 4 * hash(row, i + 30), Z + Math.sin(a) * 13, 7.5 + 9 * hash(row, i + 40), .15 + .11 * row, Math.max(0, -x / 20), true));
         }
      }
      for (int i = 0; i < 17; i++) {
         double a = i * 2.39996, d = Math.sqrt((i + .5) / 17), x = 16 + Math.cos(a) * d * 56;
         all.add(new Round(X + x, Y + 76 + 4 * hash(i, 6) - 3 * d, Z + Math.sin(a) * d * 22, 12 - 5 * d + 6 * hash(i, 7), .8, x < 0 ? .7 : 0, true));
      }
      return all;
   }

   /** Tells where the gate lies. */
   static void lies(Vec3 at) {
      middle = at;
   }

   private static Vec3 eye() {
      Minecraft mc = Minecraft.getInstance();
      // without a game (the preview tool): from where the world's picture is taken
      return mc == null || mc.gameRenderer == null || middle == null ? new Vec3(6, 4.6, 33) : mc.gameRenderer.getMainCamera().getPosition().subtract(middle);
   }

   /** Which way the hunter looks; null without a game. */
   private static Vec3 look() {
      Minecraft mc = Minecraft.getInstance();
      return mc == null || mc.gameRenderer == null ? null : new Vec3(mc.gameRenderer.getMainCamera().getLookVector());
   }

   /** {@code foot}, {@code body}, {@code crown}: the colours from the shade to the light; {@code sun}: what looks west. {@code dark}: how black the storm is; {@code gone}: how far it has sunk. */
   static void draw(GateSky sky, int foot, int body, int crown, int sun, double dark, double gone) {
      Vec3 eye = eye(), look = look();
      List<Round> near = new ArrayList<>(ALL);
      near.sort((a, b) -> Double.compare(far(b, eye), far(a, eye)));
      for (Round c : near) {
         double x = c.x, y = c.y, z = c.z, r = c.r;
         if (c.storm) {
            if (gone >= 1) {
               continue;
            }
            y = Y - 16 * gone + (y - Y) * (1 - .97 * gone) - 14 * gone;
            x += 60 * gone * (y - Y) / 80;
         } else {
            y += .7 * Math.sin(sky.time * .009 + c.x);
            x += 2.5 * Math.sin(sky.time * .0021 + c.z);
         }
         double dx = x - eye.x, dy = y - eye.y, dz = z - eye.z, flat = Math.sqrt(dx * dx + dz * dz), whole = Math.sqrt(flat * flat + dy * dy);
         if (whole < r * 1.15) {
            continue;
         }
         if (look != null && (dx * look.x + dy * look.y + dz * look.z) / whole < -.05 - r / whole) {
            // behind the hunter: not worth the drawing
            continue;
         }
         double yaw = Math.toDegrees(Math.atan2(-dx, dz)), high = Math.toDegrees(Math.atan2(dy, flat)), size = Math.toDegrees(Math.asin(r / whole));
         int low = GateSky.mix(foot, body, c.lit), lit = GateSky.mix(GateSky.mix(body, crown, .35 + .65 * c.lit), sun, c.west);
         if (c.storm) {
            // one body, not a heap of balls
            low = GateSky.mix(low, lit, .5);
            low = GateSky.mix(low, 0xFF3C4464, dark * .92);
            lit = GateSky.mix(lit, 0xFF5E6688, dark * .92);
         }
         // far cloud goes into the haze
         double haze = Math.min(.5, whole / 520) * (c.storm ? 1 - .85 * dark : 1);
         low = GateSky.mix(low, body, haze);
         lit = GateSky.mix(lit, body, haze * .6);
         double side = size * .16 / Math.max(.3, Math.cos(Math.toRadians(high)));
         sky.disc(yaw, high, size * .93, low | 0xFF000000, size * .07, low | 0xFF000000);
         // the light comes from the west and from above
         sky.disc(yaw - side * west(yaw), high + size * .22, size * .34, lit | 0xFF000000, size * .44, lit | 0xFF000000);
      }
      for (int k = 0; k < 4 && gone <= 0; k++) {
         // light goes about in it
         double beat = (sky.time * .017 + k * .29) % 1, on = beat < .06 ? Math.sin(Math.PI * beat / .06) * (.6 + .4 * Math.sin(sky.time * 2.7)) : 0;
         if (on > .02) {
            double x = X - 8 + 9 * k - eye.x, y = Y + 14 + 17 * k - eye.y, z = Z - eye.z, flat = Math.sqrt(x * x + z * z);
            int light = (int)(200 * on) << 24 | 0xF0F6FF;
            sky.disc(Math.toDegrees(Math.atan2(-x, z)), Math.toDegrees(Math.atan2(y, flat)), 1.2, light, 7, light);
         }
      }
   }

   /** Which way the sun is from there: it stands at yaw 90. */
   private static double west(double yaw) {
      return Math.sin(Math.toRadians(yaw - 90));
   }

   private static double far(Round c, Vec3 eye) {
      double x = c.x - eye.x, y = c.y - eye.y, z = c.z - eye.z;
      return x * x + y * y + z * z;
   }
}
