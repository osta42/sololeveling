package com.huntercampaign.people;

/** How somebody of the story holds themselves. client/PeopleModel has the joints for each; a scene asks for one with {@link Folk#hold}. */
public enum Stance {
   /** At ease; each person has small movements of their own here. */
   STAND,
   ARMS_FOLDED, HANDS_BACK, HEAD_DOWN, LISTEN, LOOK_UP, WAVE, POINT, SHRUG, CHAT, HAT, PALM, CHEER, COUNT,
   /** On a stair, slab or bench; where there is none, {@link Folk#hold} makes it GROUND. */
   SIT, GROUND, EAT, ASLEEP, KNEEL,
   /** Work: what belongs in the hand comes by itself. */
   POLISH, HAMMER, STIR, SWEEP, DRAW, GARDEN, READ, LEAN, CARRY,
   /** With a blade, for somebody who is to fight one day (Greer). WIND and REEL can be read before and after a blow. */
   READY, WIND, LUNGE, CUT, BACKCUT, PARRY, REEL, YIELD;

   public boolean seated() {
      return this == SIT || this == EAT || this == ASLEEP;
   }

   /** Both feet stay where they are, whatever the body does. */
   public boolean low() {
      return this.seated() || this == GROUND || this == KNEEL || this == GARDEN || this == DRAW || this == YIELD;
   }

   public boolean fights() {
      return this.ordinal() >= READY.ordinal();
   }
}
