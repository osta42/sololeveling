package com.hollowcrown;

/** The black altar at the eastern foot. */
final class FootAltar extends OuterCamp {
   FootAltar(Camps.Camp camp) {
      super(camp);
   }

   @Override
   void draw() {
      this.waygate();
      this.hearth(6);
   }
}
