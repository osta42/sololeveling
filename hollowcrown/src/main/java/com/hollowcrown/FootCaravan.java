package com.hollowcrown;

/** The stranded caravan at the western foot. */
final class FootCaravan extends OuterCamp {
   FootCaravan(Camps.Camp camp) {
      super(camp);
   }

   @Override
   void draw() {
      this.waygate();
      this.hearth(6);
   }
}
