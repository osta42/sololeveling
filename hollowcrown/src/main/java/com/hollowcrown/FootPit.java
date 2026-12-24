package com.hollowcrown;

/** The fighting pit at the southern foot. */
final class FootPit extends OuterCamp {
   FootPit(Camps.Camp camp) {
      super(camp);
   }

   @Override
   void draw() {
      this.waygate();
      this.hearth(6);
   }
}
