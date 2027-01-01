package com.huntercampaign.people;

/**
 * What the model of a person asks its entity. {@link Folk} answers it; a boss with the same body (Greer, later) implements it
 * too and is drawn by the same client/PeopleRender.
 */
public interface Posed {
   /** The name in {@link Look#ALL}: "greer". */
   String who();

   Stance stance();

   /** The one before, to come from. */
   Stance was();

   /** Ticks since the stance began. */
   float since(float partial);

   /** Not to be seen at all: at home behind a door, or sent away by a scene. */
   boolean gone();
}
