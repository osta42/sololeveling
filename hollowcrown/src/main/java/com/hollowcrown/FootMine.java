package com.hollowcrown;

/** The abandoned mine at the northern foot. */
final class FootMine extends OuterCamp {
   FootMine(Camps.Camp camp) {
      super(camp);
   }

   @Override
   void draw() {
      this.waygate();
      this.hearth(6);
   }
}
