package com.huntercampaign.chapters;

import com.huntercampaign.Campaign;
import com.huntercampaign.people.Folk;
import com.huntercampaign.people.People;
import com.huntercampaign.people.Stance;
import com.huntercampaign.places.Spots;
import java.util.List;
import java.util.Map;
import net.minecraft.server.level.ServerLevel;

/**
 * The people of Madder, each with a day of their own in their own town: the same life Threescore's people lead, by Madder's
 * spots. What the people's package keeps to itself is reached by its own names here, in this one place.
 */
final class Chapter3People {
   /** Who lives there; Pia is there once, before or after she has the red cloth. */
   private static final List<String> TOWN = List.of("orla", "bastian", "corwen", "madder1", "madder2", "madder3");

   private Chapter3People() {
   }

   static void init() {
      Chapter3Looks.add();
      life("orla", "vats", Stance.STIR, true, 1, 0.85, false, false, Stance.HANDS_BACK, Stance.STAND);
      life("pia", "", null, false, 1, 1.3, true, true, Stance.LOOK_UP, Stance.GROUND);
      life("pia_red", "", null, false, 1, 1.4, false, true, Stance.CHEER, Stance.WAVE, Stance.LOOK_UP);
      life("corwen", "corwen", Stance.LEAN, true, 2, 0.6, true, false, Stance.HEAD_DOWN);
      life("bastian", "", null, false, 3, 1.05, false, false, Stance.CARRY, Stance.HANDS_BACK, Stance.STAND);
      life("madder1", "", null, false, 4, 0.7, false, false, Stance.HEAD_DOWN, Stance.STAND);
      life("madder2", "", null, false, 5, 0.7, true, false, Stance.STAND, Stance.LOOK_UP);
      life("madder3", "", null, false, 6, 0.55, true, false, Stance.LEAN, Stance.HEAD_DOWN);
      life("hesper", "sick.door", Stance.READ, true, 7, 1.05, false, false, Stance.ARMS_FOLDED, Stance.READ);
   }

   @SuppressWarnings("unchecked")
   private static void life(String who, String work, Stance at, boolean always, int home, double pace, boolean minds, boolean child, Stance... habits) {
      try {
         Class<?> life = Class.forName("com.huntercampaign.people.People$Life");
         var make = life.getDeclaredConstructors()[0];
         make.setAccessible(true);
         var lives = People.class.getDeclaredField("LIVES");
         lives.setAccessible(true);
         ((Map<String, Object>)lives.get(null)).put(who, make.newInstance(work, at, always, home, pace, minds, child, true, habits));
      } catch (ReflectiveOperationException e) {
         throw new IllegalStateException("no life for " + who, e);
      }
   }

   /** Whose spots somebody lives by. */
   static void lives(Folk one, String place) {
      try {
         var day = Folk.class.getDeclaredField("day");
         day.setAccessible(true);
         var field = day.get(one).getClass().getDeclaredField("place");
         field.setAccessible(true);
         field.set(day.get(one), place);
      } catch (ReflectiveOperationException e) {
         Campaign.LOG.error("[campaign] {} cannot be told where to live", one.who(), e);
      }
   }

   /** Threescore's roll call must not look for them at Threescore's doors. */
   static void started(ServerLevel level) {
      for (String who : Chapter3Looks.ALL) {
         if (People.get(level, who) == null) {
            People.leaves(level, who);
         }
      }
   }

   static Folk make(ServerLevel level, String who, Spots.Spot spot) {
      Folk one = People.make(level, who, spot);
      lives(one, "madder.");
      return one;
   }

   /** Everybody at home in Madder, where a hunter is near. */
   static void town(ServerLevel level) {
      int n = 0;
      for (String who : TOWN) {
         n++;
         settle(level, who, "madder.home." + (who.equals("orla") ? 1 : who.equals("corwen") ? 2 : who.equals("bastian") ? 3 : n));
      }
      settle(level, Chapter3Ground.of(level).scarf ? "pia_red" : "pia", "madder.home.1");
      for (String gone : List.of(Chapter3Ground.of(level).scarf ? "pia" : "pia_red")) {
         if (People.get(level, gone) != null) {
            People.get(level, gone).discard();
         }
      }
   }

   private static void settle(ServerLevel level, String who, String door) {
      if (People.get(level, who) == null && Spots.get(level, door) != null) {
         make(level, who, Spots.get(level, door)).free();
      }
   }

   static void tick(ServerLevel level) {
      if (level.getGameTime() % 60 != 0) {
         return;
      }
      Spots.Spot square = Spots.get(level, "madder.square");
      if (square != null && level.players().stream().anyMatch(one -> one.position().distanceToSqr(square.at()) < 130.0 * 130.0) && level.isLoaded(net.minecraft.core.BlockPos.containing(square.at()))) {
         town(level);
      }
   }
}
