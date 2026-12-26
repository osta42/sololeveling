package com.sololeveling.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.sololeveling.FloorMob;
import com.sololeveling.FloorProp;
import com.sololeveling.GateRoll;
import com.sololeveling.GateS2;
import com.sololeveling.GateS2Elites;
import com.sololeveling.GateS2Ysveld;
import org.joml.Vector3f;

/** The air of the Stilled Storm, and its creatures handed to {@link GateS2Poses}. */
final class GateS2Art extends FloorArt {
   /** The light of lightning, the wave down, the first gulls. */
   private static final float FLASH = 48, DOWN = 110, DAWN = 200;
   private long shaken = -1000;

   // ---------------------------------------------------------------- the hour

   private static boolean over() {
      return mood() >= GateS2.MORNING;
   }

   private static int clock() {
      return Math.min(8, mood());
   }

   /** 0 in the storm, 1 in the morning after it. */
   private static float morning() {
      return over() ? ramp(moodSince(), DAWN, DAWN + 80) : 0;
   }

   /** The one flash, that has been coming for so long. */
   private static float flash() {
      float t = moodSince();
      return !over() || t > 90 ? 0 : t < FLASH ? 0 : t < FLASH + 5 ? 1 : 1 - ramp(t, FLASH + 5, FLASH + 26);
   }

   /** Spray: the world is white and grey, and nothing far is seen. */
   private static float spray() {
      return over() ? hold(moodSince(), DOWN - 28, DOWN, DOWN + 60, DAWN + 80) : 0;
   }

   private static boolean red() {
      GateRoll.Roll roll = roll();
      return roll != null && roll.red();
   }

   private static boolean dark() {
      GateRoll.Roll roll = roll();
      return roll != null && roll.twist() == GateRoll.Twist.DARKNESS;
   }

   private static int mix(int a, int b, float k) {
      return GateSky.mix(a, b, k);
   }

   private static int alpha(int colour, float a) {
      return Math.round(Math.clamp(a, 0, 1) * 255) << 24 | colour & 0xFFFFFF;
   }

   // ---------------------------------------------------------------- the air

   @Override
   void sky(GateSky sky) {
      float day = morning(), white = Math.max(flash(), 0.75F * spray());
      int[] night = {0xFF060D1C, 0xFF0B2036, 0xFF2C5870, 0xFF122A44, 0xFF060D1C}, dawn = {0xFF0D2C3C, 0xFF3D7F8F, 0xFFFFD9B0, 0xFF9CC7DC, 0xFF4F86B8};
      int[] now = new int[5];
      for (int i = 0; i < 5; i++) {
         now[i] = mix(mix(night[i], dawn[i], day), flash() > 0.02F ? 0xFFF2F8FF : 0xFF9FB2BC, white);
      }
      sky.dome(now);
      float clear = 1 - Math.max(day, Math.max(flash(), spray()));
      if (clear > 0.02F) {
         sky.stars(700, alpha(0xDDF6FF, clear), 0.35);
         if (!dark()) {
            aurora(sky, clear);
         }
         // the storm's own cloud, low in the north, its edges held
         sky.bank(-4, 17, 9, alpha(0x0A1626, 0.75F * clear), over() ? 0.2 : 0.004 * clock(), 11);
         sky.bank(-4, 9, 6, alpha(0x132B40, 0.7F * clear), over() ? 0.3 : 0.006 * clock(), 23);
      }
      if (day > 0.02F) {
         sky.disc(150, 3, 2.4, alpha(0xFFF4DC, day), 10, alpha(0xFFC890, 0.55F * day));
         sky.bank(-3, 4, 3, alpha(0xF6D3BC, 0.45F * day), 0.05, 5);
         sky.bank(6, 9, 2.5, alpha(0xFFE9DC, 0.3F * day), 0.08, 9);
      }
   }

   /** Curtains that stand like a photograph, and move a little more with every hour the storm is given. */
   private static void aurora(GateSky sky, float clear) {
      float go = over() ? 1 : clock() / 8.0F;
      int low = red() ? 0xD0304A : 0x30D8A0, high = red() ? 0x7A2A9A : 0x7A5AD0;
      double drift = 0.02 * go;
      sky.curtain(95, 265, 20, 66, alpha(high, 0.26F * clear), 5, drift, 3);
      sky.curtain(110, 250, 13, 44, alpha(low, 0.5F * clear), 7, drift * 1.4, 7);
      sky.curtain(200, 335, 24, 52, alpha(low, 0.3F * clear), 5, -drift, 13);
      sky.curtain(20, 150, 30, 74, alpha(high, 0.24F * clear), 4, drift, 19);
   }

   @Override
   int fog() {
      int colour = mix(0xFF1C4256, 0xFFBFD6DE, morning());
      if (red()) {
         colour = mix(colour, 0xFF4A2A48, 0.45F * (1 - morning()));
      }
      colour = mix(colour, 0xFFA8B8C0, spray());
      return mix(colour, 0xFFF4FAFF, flash()) & 0xFFFFFF;
   }

   @Override
   float fogNear() {
      float near = 70 + 50 * morning();
      return near * (1 - 0.95F * spray()) * (1 - 0.9F * flash());
   }

   @Override
   float fogFar() {
      float far = 300 + 50 * morning();
      return (far + (45 - far) * spray()) * (1 - 0.7F * flash());
   }

   @Override
   void light(float lit, float sky, Vector3f colours) {
      this.shake();
      float day = morning(), white = flash();
      float r = 0.42F + 0.55F * lit, g = 0.52F + 0.50F * lit, b = 0.62F + 0.42F * lit;
      if (red()) {
         r += 0.10F;
         g -= 0.07F;
      }
      r += (0.92F + 0.2F * lit - r) * day + white * 0.9F;
      g += (0.84F + 0.2F * lit - g) * day + white * 0.95F;
      b += (0.78F + 0.18F * lit - b) * day + white;
      colours.set(r, g, b);
   }

   /** When the wave comes down, once. */
   private void shake() {
      var level = net.minecraft.client.Minecraft.getInstance().level;
      if (level == null || !over()) {
         return;
      }
      float t = moodSince();
      if (t >= DOWN && t < DOWN + 12 && this.shaken != level.getGameTime()) {
         this.shaken = level.getGameTime();
         CombatFx.shake(1.4F * (1 - (t - DOWN) / 14));
      }
   }

   // ---------------------------------------------------------------- what moves

   @Override
   void pose(FloorMob mob, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int act, float t, float walk, float step, float dying) {
      if (mob instanceof GateS2Ysveld him) {
         GateS2Poses.ysveld(p, act, t, age, walk, step, him.phase(), dying, him.flag(GateS2Ysveld.NO_WHEEL), him.flag(GateS2Ysveld.WEST), him.flag(GateS2Ysveld.CAUGHT));
      } else {
         GateS2Poses.creature(shape, p, act, t, age, walk, step, dying, mob.flag(GateS2Elites.Trawl.UNDER), mob.flag(1), mob.flag(2));
      }
   }

   @Override
   void pose(FloorProp prop, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int state, float since) {
      GateS2Poses.thing(shape, p, age, state, since, clock());
   }
}
