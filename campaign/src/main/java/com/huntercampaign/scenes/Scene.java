package com.huntercampaign.scenes;

import com.huntercampaign.Steps;
import com.huntercampaign.Story;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Predicate;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;

/**
 * One step of the road as a list of beats, one after the other (docs/campaign/SCENES.md). The {@link Stage} plays the scene that
 * is written for the step its hunter is at. A beat may be skipped unless it {@link Beat#waits} for something only the hunter can
 * do; leaving the game goes back to the last {@link #mark}.
 */
public final class Scene {
   /** One beat. over is asked every tick; end is what must be true afterwards, however the beat ended (also when skipped). */
   public static final class Beat {
      final String name;
      Consumer<Play> start = p -> {
      };
      Predicate<Play> over = p -> true;
      Consumer<Play> end = p -> {
      };
      /** Waits for the hunter: cannot be skipped and never runs out. */
      boolean waits;
      /** Holds from here on (goal line, marks, light): done again when the scene goes on at a later mark. */
      boolean stands;
      /** After so many ticks it is over in any case; 0: never. */
      int longest;
      /** Only when the story holds this. */
      String when = "";
      boolean mark;

      Beat(String name) {
         this.name = name;
      }
   }

   public final String step;
   final List<Beat> beats = new ArrayList<>();
   private String when = "";
   /** Not played where this spot has not been built; and where a jump to this step begins. */
   String needs, from;

   private Scene(String step) {
      this.step = step;
   }

   /** The scene for this step of the road. */
   public static Scene of(String step) {
      Scene scene = new Scene(step);
      return scene.mark("start");
   }

   /** Only played where this spot is there. from: where a hunter stands who jumps to this step. */
   public Scene needs(String spot, String from) {
      this.needs = spot;
      this.from = from;
      return this;
   }

   private Beat add(String name) {
      Beat beat = new Beat(name);
      beat.when = this.when;
      this.beats.add(beat);
      return beat;
   }

   // ---------------------------------------------------------------- the shape

   /** A safe point: whoever leaves the game comes back to the last one. What follows it must set up whatever it needs. */
   public Scene mark(String name) {
      this.add(name).mark = true;
      return this;
   }

   /** The beats written inside happen only if the story holds this ("ruddock.end=work") when they are reached. */
   public Scene when(String holds, Consumer<Scene> inside) {
      String before = this.when;
      this.when = before.isEmpty() ? holds : before + "," + holds;
      inside.accept(this);
      this.when = before;
      return this;
   }

   /** At once. Also when skipped. */
   public Scene act(Consumer<Play> what) {
      this.add("act").start = what;
      return this;
   }

   /** At once, and again whenever the scene goes on at a later mark. */
   public Scene stand(Consumer<Play> what) {
      Beat beat = this.add("stand");
      beat.start = what;
      beat.stands = true;
      return this;
   }

   public Scene pause(int ticks) {
      this.add("pause").over = p -> p.age >= ticks;
      return this;
   }

   /** Until the hunter has done it. Never skipped, never over by itself. */
   public Scene until(String name, Predicate<Play> what) {
      return this.until(name, p -> {
      }, what);
   }

   public Scene until(String name, Consumer<Play> start, Predicate<Play> what) {
      Beat beat = this.add(name);
      beat.start = start;
      beat.over = what;
      beat.waits = true;
      return this;
   }

   /** For as long as it takes, at most so many ticks; end must hold afterwards also if it was skipped. */
   public Scene run(String name, int longest, Consumer<Play> start, Predicate<Play> over, Consumer<Play> end) {
      Beat beat = this.add(name);
      beat.start = start;
      beat.over = over;
      beat.end = end;
      beat.longest = longest;
      return this;
   }

   /** The step is done: XP, journal, and the next step's scene begins. */
   public Scene done() {
      return this.act(p -> Steps.done(p.hunter, this.step));
   }

   // ---------------------------------------------------------------- what the hunter is told

   /** The goal line says this instead of the step's own goal; empty: the step's own again. */
   public Scene aim(String goal) {
      return this.stand(p -> p.aim(goal));
   }

   /** Small lines under the goal, each with a box that can be ticked ({@link Play#tick}). None: gone. */
   public Scene list(String... lines) {
      return this.stand(p -> p.list(lines));
   }

   /** The quiet mark over a spot or over somebody. None: gone. */
   public Scene way(String... to) {
      return this.stand(p -> p.way(to));
   }

   public Scene card(String small, String large) {
      this.act(p -> Steps.card(p.hunter, small, large));
      return this;
   }

   /** Black: so long all black, then so long until the picture is back. */
   public Scene dark(int hold, int fade) {
      return this.act(p -> Scenes.dark(p.hunter, 0, hold, fade));
   }

   // ---------------------------------------------------------------- people

   /** They are there, now: made, or fetched from wherever they are. */
   public Scene bring(String who, String spot) {
      return this.act(p -> p.bring(who, spot));
   }

   /** They go there, and the scene waits for it. */
   public Scene walk(String who, String spot, double pace) {
      return this.run("walk " + who, 400, p -> Cast.walk(p.actor(who), p.spot(spot), pace), p -> p.age > 5 && Cast.there(p.actor(who)), p -> {
         if (!Cast.there(p.actor(who))) {
            Cast.place(p.actor(who), p.spot(spot));
         }
      });
   }

   /** They go there, and the scene goes on meanwhile. */
   public Scene send(String who, String spot, double pace) {
      return this.act(p -> Cast.walk(p.actor(who), p.spot(spot), pace));
   }

   /** They go out of the scene by that spot and are gone once nobody sees it. */
   public Scene leave(String who, String spot, double pace) {
      return this.act(p -> p.leave(who, spot, pace));
   }

   /** Turns to somebody: "hunter", or anybody of the scene. */
   public Scene look(String who, String at) {
      return this.act(p -> Cast.face(p.actor(who), p.body(at)));
   }

   /** A stance of the people's own (people/Stance), by its name. */
   public Scene hold(String who, String stance) {
      return this.act(p -> Cast.hold(p.actor(who), stance));
   }

   /** Theirs again: Tess comes along, the others go about their day. */
   public Scene free(String who) {
      return this.act(p -> p.free(who));
   }

   /**
    * They walk ahead to the spot, wait when the hunter falls behind, and it is over when the hunter is there too. The mark stands
    * over the spot. Whoever runs ahead of them is right as well.
    */
   public Scene lead(String who, String spot, double near) {
      this.way(spot);
      this.until("lead " + who + " " + spot, p -> Cast.walk(p.actor(who), p.spot(spot), 1.0), p -> Stage.lead(p, who, spot, near));
      return this.way();
   }

   /** The hunter goes there by themselves. */
   public Scene near(String spot, double near) {
      this.way(spot);
      this.until("near " + spot, p -> p.at(spot, near));
      return this.way();
   }

   // ---------------------------------------------------------------- talk

   /** A line in passing out of the talk's file ("passing"), and time to read it. */
   public Scene say(String who, String talk, String occasion) {
      this.run("say " + occasion, 300, p -> p.say(who, talk, occasion), p -> p.age >= p.reading, p -> {
      });
      return this;
   }

   /** A talk, waited for. Going away from it is an answer too. */
   public Scene talk(String who, String talk) {
      return this.run("talk " + talk, 0, p -> p.open(who, talk), p -> !p.talking(), p -> p.hush());
   }

   /** A talk that must end in this: whoever goes away from it can come back to them and go on. */
   public Scene talk(String who, String talk, String holds) {
      return this.until("talk " + talk, p -> p.open(who, talk), p -> Stage.talk(p, who, talk, holds));
   }

   // ---------------------------------------------------------------- sounds, sky

   /** One stroke of the bell, for the hunter alone. */
   public Scene bell(float loud) {
      return this.act(p -> p.bell(loud));
   }

   public Scene sound(SoundEvent what, String at, float loud, float pitch) {
      return this.act(p -> p.sound(what, at, loud, pitch));
   }

   public Scene step(String at) {
      return this.sound(SoundEvents.WOOD_STEP, at, 1.0F, 0.8F);
   }

   /** The sky goes on to this time of day (0 to 23999), always forwards, in so many ticks; nothing if it lies between from and until already. */
   public Scene sky(long time, int ticks, long from, long until) {
      return this.act(p -> Sky.to(p.level(), time, ticks, from, until));
   }

   public Scene rain(boolean rain) {
      return this.act(p -> Sky.rain(p.level(), rain));
   }

   // ---------------------------------------------------------------- reading

   /** The place of a mark, or of the beginning. */
   int index(String mark) {
      for (int i = 0; i < this.beats.size(); i++) {
         if (this.beats.get(i).mark && this.beats.get(i).name.equals(mark)) {
            return i;
         }
      }
      return 0;
   }

   public List<String> marks() {
      return this.beats.stream().filter(b -> b.mark).map(b -> b.name).toList();
   }

   boolean holds(Beat beat, Play p) {
      return beat.when.isEmpty() || Story.of(p.hunter).holds(beat.when);
   }

   /** All scenes, each under its step. */
   public static final Map<String, Scene> ALL = new HashMap<>();

   /** From now on this scene plays at its step. */
   public void add() {
      ALL.put(this.step, this);
   }
}
