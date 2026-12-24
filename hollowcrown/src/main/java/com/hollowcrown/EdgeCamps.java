package com.hollowcrown;

/** Four edge camps between the roads: roadside line (pass-frost), hunting lodge (frost-ember), split camp round a rock (ember-verdant), checkpoint (verdant-pass). */
final class EdgeCamps extends OuterCamp {
   EdgeCamps(Camps.Camp camp) {
      super(camp);
   }

   @Override
   void draw() {
      this.waygate();
      this.hearth(6);
   }
}
