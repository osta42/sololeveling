package com.hollowcrown;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Blocks;

/** For tests only (-Dhollowcrown.sampleplace=true): a bowl with the stand-in Lord, the smallest whole ground of a Lord. Never in a real game. */
final class WasteSiteSampleGround extends WasteSite {
   WasteSiteSampleGround() {
      super("sample-ground");
   }

   /** Six blocks deep, level for two thirds of its reach. */
   @Override
   double ground(double dx, double dz, double land) {
      double s = Terrain.smooth(this.reach * 0.65, this.reach, Math.hypot(dx, dz));
      return (this.middle() - 6) * (1 - s) + land * s;
   }

   @Override
   LordGround.Lord lord() {
      return new LordGround.Lord("solo_leveling:asa_lord", EntityType.HUSK, 26000, 190, 0, -12, 0);
   }

   @Override
   void build(WasteKit k) {
      for (int i = 0; i < 8; i++) {
         int x = (int) Math.round(30 * Math.cos(i * Math.PI / 4)), z = (int) Math.round(30 * Math.sin(i * Math.PI / 4));
         k.foot(x, z, k.g(x, z) + 4, k.worn(Blocks.TUFF_BRICKS, Blocks.COBBLED_DEEPSLATE));
      }
      k.drifts(0.6);
   }
}
