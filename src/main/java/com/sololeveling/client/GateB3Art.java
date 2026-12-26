package com.sololeveling.client;

import org.joml.Vector3f;

final class GateB3Art extends FloorArt {
   private static final int HORIZON = 0xE9EDDD;

   @Override
   void sky(GateSky sky) {
      // straight down first; the third is the horizon
      sky.dome(0x4F8088, 0xA6CBC4, HORIZON, 0xBFD9D0, 0x7FABB4);
      sky.disc(180, 6.6, 3.2, 0xFFFFF6DC, 7, 0xC0FFF0D0);
      sky.disc(180, -6.6, 3.2, 0xFFF1F3DC, 6, 0xA0E6F0DC);
      sky.bank(-1, 4.2, 1.8, 0xFFB4CCC5, 0, 11);
      sky.bank(-1, 2.2, 1.1, 0xFF9BB9B3, 0, 12);
      sky.bank(1, -4.2, -1.8, 0xFFA3C2BD, 0, 11);
      sky.bank(1, -2.2, -1.1, 0xFF8AAEAA, 0, 12);
   }

   @Override
   int fog() { return HORIZON; }
   @Override
   float fogNear() { return 14; }
   @Override
   float fogFar() { return 150; }
   @Override
   void light(float lit, float sky, Vector3f c) { c.set(0.70F + 0.34F * lit, 0.76F + 0.28F * lit, 0.75F + 0.24F * lit); }
}
