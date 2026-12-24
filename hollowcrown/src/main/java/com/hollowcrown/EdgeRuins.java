package com.hollowcrown;

/** Four edge camps in old ruins, one on each road: gatehouse (pass), defensive wall (frost), watchtower (ember), courtyard (verdant). */
final class EdgeRuins extends OuterCamp {
   EdgeRuins(Camps.Camp camp) {
      super(camp);
   }

   @Override
   void draw() {
      this.waygate();
      this.hearth(6);
   }
}
