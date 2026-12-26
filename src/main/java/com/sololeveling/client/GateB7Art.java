package com.sololeveling.client;

import com.sololeveling.GateRoll;
import org.joml.Vector3f;

/** How the Long Odds is seen: a night river with banks that go by, a boat full of lamps, and those who play on it (docs/gates/b7-long-odds.md). */
final class GateB7Art extends FloorArt {
   /** The moods, as {@code GateB7} counts them: the house open, the lamps going out, the morning. */
   private static final int OPEN = 0, CLOSING = 1;

   // ---------------------------------------------------------------- its air

   private static boolean red() {
      GateRoll.Roll roll = roll();
      return roll != null && roll.red();
   }

   private static boolean dark() {
      GateRoll.Roll roll = roll();
      return roll != null && roll.twist() == GateRoll.Twist.DARKNESS;
   }

   /** How far the ending has come between two of its ticks, 0 while the house is open. */
   private static float closing(float from, float to) {
      return mood() == CLOSING ? ramp(moodSince(), from, to) : 0.0F;
   }

   private static final int[] NIGHT = {0x04070E, 0x081020, 0x26344F, 0x101B36, 0x070C1C}, BLOOD = {0x0E0406, 0x1C080C, 0x5A2424, 0x2A1020, 0x100814}, DAWN = {0x2A3446, 0x56607A, 0xE8B49C, 0x9AA6C4, 0x5C749E};

   @Override
   void sky(GateSky sky) {
      float day = closing(200, 330);
      int[] now = new int[5];
      for (int i = 0; i < 5; i++) {
         now[i] = GateSky.mix(red() ? BLOOD[i] : NIGHT[i], DAWN[i], day);
      }
      sky.dome(now);
      sky.stars(520, GateSky.mix(0xD0E4ECFF, 0x00E4ECFF, ramp(day, 0, 0.7F)), 0.34);
      int moon = red() ? 0xFFE86A50 : 0xFFF2F0E2;
      sky.disc(206, 34, 3.4, GateSky.mix(moon, 0x40F2F0E2, day), 17, GateSky.mix(red() ? 0x60E05A40 : 0x60A8C0F0, 0x00A8C0F0, day));
      sky.bank(18, 27, 6, GateSky.mix(red() ? 0x50401820 : 0x50303C58, 0x60F0C8B8, day), 0.35, 5);
      sky.bank(-10, 4.2, 5, GateSky.mix(red() ? 0xFF1C0C12 : 0xFF111A2C, 0xFF6C7690, day), 0, 8);
   }

   @Override
   int fog() {
      return GateSky.mix(red() ? 0x2E1418 : 0x18233A, 0xA79CA4, closing(200, 330)) & 0xFFFFFF;
   }

   @Override
   float fogNear() {
      return 44.0F;
   }

   @Override
   float fogFar() {
      return 150.0F + 40.0F * closing(200, 330);
   }

   @Override
   void light(float lit, float sky, Vector3f colours) {
      float out = closing(70, 175), day = closing(200, 330), lamp = lit * (dark() ? 0.62F : 1.0F) * (1.0F - 0.94F * out);
      float r = 0.27F + 0.88F * lamp, g = 0.33F + 0.62F * lamp, b = 0.50F + 0.24F * lamp;
      if (red()) {
         r += 0.10F;
         g -= 0.10F + 0.12F * lamp;
         b -= 0.14F;
      }
      colours.set(r + (0.86F - r) * day, g + (0.80F - g) * day, b + (0.82F - b) * day);
   }
}
