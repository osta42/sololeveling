package com.huntercampaign.chapters;

import com.huntercampaign.people.Look;
import com.huntercampaign.people.Look.Beard;
import com.huntercampaign.people.Look.Hair;
import com.huntercampaign.people.Look.Hat;
import com.huntercampaign.people.Look.Over;
import com.huntercampaign.people.Look.Thing;
import com.huntercampaign.people.Look.Weave;
import java.lang.reflect.Constructor;
import java.util.function.Consumer;

/**
 * The people of chapter 2 in words and colours, beside those of people/Look. Nothing of the game in here: tools/Chapter2Folk.java
 * paints them. A look can only be made in its own file, so the door is opened from here; a public Look.add would do instead.
 */
public final class Chapter2Looks {
   private Chapter2Looks() {
   }

   private static void add(String who, String title, Consumer<Look> how) {
      if (Look.ALL.containsKey(who)) {
         return;
      }
      try {
         Constructor<Look> made = Look.class.getDeclaredConstructor(String.class, String.class);
         made.setAccessible(true);
         how.accept(made.newInstance(who, title)); // puts itself into Look.ALL
      } catch (ReflectiveOperationException e) {
         throw new IllegalStateException("no look for " + who, e);
      }
   }

   public static void init() {
      add("wat", "Wat", l -> {
         l.tall = 0.74;
         l.width = 7;
         l.arms = 3;
         l.age = 0;
         l.child = l.ears = l.belt = true;
         l.skin = 0xe2b48f;
         l.eyes = 0x5a6f4a;
         l.cut = Hair.MESSY;
         l.hair = 0xc9a45c;
         l.shirt = 0xd6cbb2;
         l.worn = Over.JACKET; // his father's, three sizes too large
         l.over = 0x6b5a3e;
         l.overWeave = Weave.TWEED;
         l.tails = 10;
         l.legs = 0x4a5560;
         l.shoes = 0x46321f;
         l.thing = Thing.CROOK;
      });
      add("plough", "The ploughman", l -> {
         l.tall = 1.05;
         l.width = 10;
         l.deep = 5;
         l.arms = 4;
         l.age = 2;
         l.nose = 2;
         l.belly = 1;
         l.skin = 0xb98058;
         l.eyes = 0x6a7a86;
         l.cut = Hair.SHORT;
         l.hair = 0x9a8f80;
         l.beard = Beard.WHISKERS;
         l.on = Hat.BRIM;
         l.hat = 0x6f6a60;
         l.shirt = 0xcabf9f;
         l.worn = Over.JACKET;
         l.over = 0x868b90;
         l.tails = 9;
         l.legs = 0x5a5146;
         l.shoes = 0x3c2c1f;
         l.boots = l.belt = true;
         l.scarf = 0x93303a;
         l.thing = Thing.CUP;
      });
      add("lace", "The lace girl", l -> {
         l.tall = 0.94;
         l.width = 7;
         l.arms = 3;
         l.age = 0;
         l.woman = l.freckles = true;
         l.skin = 0xeac3a8;
         l.eyes = 0x6a4f8a;
         l.cut = Hair.CURLS;
         l.hair = 0x8a3f24;
         l.on = Hat.COIF;
         l.hat = 0xf0ece2;
         l.shirt = 0xece6d8;
         l.skirt = 0x848a92;
         l.skirtTo = 11;
         l.shawl = 0xb9bdc2;
         l.shawlWeave = Weave.KNIT;
         l.legs = 0xd8d0c0;
         l.shoes = 0x3a2a22;
         l.thing = Thing.CUP;
      });
      add("doorman", "The door man", l -> {
         l.tall = 1.01;
         l.width = 9;
         l.arms = 4;
         l.age = 1;
         l.nose = 2;
         l.skin = 0xcf9a78;
         l.eyes = 0x4f5f6a;
         l.cut = Hair.CROPPED;
         l.hair = 0x6a5238;
         l.beard = Beard.STUBBLE;
         l.shirt = 0xb8ae98;
         l.worn = Over.JACKET;
         l.over = 0x5a5f5c;
         l.tails = 7;
         l.legs = 0x4b4338;
         l.shoes = 0x33261c;
         l.boots = l.belt = l.ears = true;
         l.scarf = 0xc9a25a;
      });
   }
}
