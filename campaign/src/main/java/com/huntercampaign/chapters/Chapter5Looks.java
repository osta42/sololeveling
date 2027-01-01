package com.huntercampaign.chapters;

import com.huntercampaign.people.Look;
import com.huntercampaign.people.Look.Beard;
import com.huntercampaign.people.Look.Hair;
import com.huntercampaign.people.Look.Hat;
import com.huntercampaign.people.Look.Over;
import com.huntercampaign.people.Look.Thing;
import com.huntercampaign.people.Look.Weave;
import java.lang.reflect.Constructor;
import java.util.List;

/**
 * Who waits at the end of the tracks, and how they look. Nothing of the game in here: tools/Chapter5Skin.java paints from it.
 * They have walked for weeks and sat for two years: washed-out colours, patched, dust on the hems.
 */
public final class Chapter5Looks {
   /** Ivo first, then the camp. */
   public static final List<String> ALL = List.of("ivo", "c5_maud", "c5_hob", "c5_sella", "c5_jory", "c5_fenn", "c5_oda", "c5_carpenter", "c5_knitter", "c5_oldman", "c5_girl", "c5_smith", "c5_mother");

   /** Those nobody names: they sit at the fires and stand at the back. */
   public static final List<String> QUIET = java.util.stream.IntStream.rangeClosed(1, 12).mapToObj(i -> "c5_quiet" + i).toList();
   public static final List<String> EVERY = java.util.stream.Stream.concat(ALL.stream(), QUIET.stream()).toList();

   private Chapter5Looks() {
   }

   private static Look add(String who, String title) {
      try {
         // Look keeps its constructor to itself; the report asks for it to be opened
         Constructor<Look> make = Look.class.getDeclaredConstructor(String.class, String.class);
         make.setAccessible(true);
         return make.newInstance(who, title);
      } catch (ReflectiveOperationException e) {
         throw new IllegalStateException(e);
      }
   }

   private static Look person(String who, String title, double tall, int width, int arms, int age, int skin, int eyes, int nose, Hair cut, int hair, Beard beard) {
      Look l = add(who, title);
      l.tall = tall;
      l.width = width;
      l.arms = arms;
      l.age = age;
      l.skin = skin;
      l.eyes = eyes;
      l.nose = nose;
      l.cut = cut;
      l.hair = hair;
      l.beard = beard;
      l.dust = true;
      return l;
   }

   private static void wears(Look l, int shirt, Weave weave, Over worn, int over, Weave overWeave, int tails, int legs, int shoes, boolean boots) {
      l.shirt = shirt;
      l.shirtWeave = weave;
      l.worn = worn;
      l.over = over;
      l.overWeave = overWeave;
      l.tails = tails;
      l.legs = legs;
      l.shoes = shoes;
      l.boots = boots;
   }

   private static void skirt(Look l, int color, Weave weave) {
      l.skirt = color;
      l.skirtWeave = weave;
      l.skirtTo = 11;
      l.woman = true;
   }

   public static void init() {
      if (Look.ALL.containsKey("ivo")) {
         return;
      }
      // Tess's brother: her skin, hair and eyes; her scarf, washed out; the post's coat, bleached to straw
      Look l = person("ivo", "Ivo", 1.05, 8, 3, 0, 0xd9a882, 0x5f7f66, 0, Hair.TAIL, 0x6e3520, Beard.STUBBLE);
      wears(l, 0xd3c7aa, Weave.PLAIN, Over.JACKET, 0xa8966c, Weave.PLAIN, 8, 0x56504a, 0x46301f, true);
      l.scarf = 0xc4867a;
      l.apron = 0xcabfa4;
      l.belt = l.bareArms = l.freckles = true;
      l.thing = Thing.LADLE;

      l = person("c5_maud", "Maud", 1.0, 7, 3, 3, 0xe4bda4, 0x52697c, 1, Hair.BUN, 0xb9b3a8, Beard.NONE);
      wears(l, 0xd9d3c2, Weave.PLAIN, Over.JACKET, 0x5d6672, Weave.TWEED, 7, 0x3a3836, 0x33261d, false);
      skirt(l, 0x4f545c, Weave.PLAIN);
      l.glasses = l.stock = true;
      l.thing = Thing.BOOK;

      l = person("c5_hob", "Hob", 1.02, 10, 4, 3, 0xdaa98a, 0x6b5a3a, 3, Hair.SHORT, 0xcfc9bb, Beard.FULL);
      wears(l, 0x8c7c62, Weave.PLAIN, Over.JACKET, 0x54493a, Weave.PLAIN, 9, 0x4c463e, 0x352619, true);
      l.belly = 2;
      l.deep = 5;
      l.on = Hat.BRIM;
      l.hat = 0x5c4a34;
      l.cape = l.belt = l.gloves = true;
      l.thing = Thing.STICK;

      l = person("c5_sella", "Sella", 0.98, 8, 3, 1, 0xd8a580, 0x3f5f7a, 1, Hair.BRAID, 0x59402a, Beard.NONE);
      wears(l, 0xcfc8b6, Weave.PLAIN, Over.VEST, 0x4f6a84, Weave.PLAIN, 0, 0x8d8370, 0x3f2d20, false);
      skirt(l, 0x52708c, Weave.PLAIN);
      l.apron = 0xd6cdb8;

      l = person("c5_jory", "Jory", 1.06, 9, 4, 1, 0x8f5f42, 0x2e1d12, 2, Hair.CROPPED, 0x1d1613, Beard.SHORT);
      wears(l, 0xa7a08b, Weave.CHECK, Over.VEST, 0x6c5136, Weave.PLAIN, 0, 0x4d5257, 0x35281f, true);
      l.belt = l.bareArms = true;
      l.thing = Thing.HAMMER;

      l = person("c5_fenn", "Fenn", 0.9, 10, 4, 2, 0xe2a486, 0x4b6a3c, 2, Hair.TUFTS, 0xb0622e, Beard.MOUSTACHE);
      wears(l, 0x93573f, Weave.PLAIN, Over.VEST, 0x5b6240, Weave.CHECK, 0, 0x5f5445, 0x3a2a1d, true);
      l.belly = 2;
      l.deep = 5;
      l.belt = l.ears = true;

      l = person("c5_oda", "Oda", 1.1, 7, 3, 2, 0xe6c2ab, 0x6f7d86, 2, Hair.KNOT, 0x8c8579, Beard.NONE);
      wears(l, 0x6d5a6b, Weave.PLAIN, Over.NONE, 0, Weave.PLAIN, 0, 0x4a4340, 0x30241c, false);
      skirt(l, 0x5f4d5e, Weave.STRIPE);
      l.shawl = 0xa59a84;
      l.shawlWeave = Weave.KNIT;

      l = person("c5_carpenter", "The carpenter", 1.03, 9, 4, 1, 0xc68e67, 0x54452e, 1, Hair.MESSY, 0x4c3a29, Beard.FULL);
      wears(l, 0xb4a888, Weave.STRIPE, Over.FUR, 0xa39a86, Weave.PLAIN, 0, 0x5d5a50, 0x3d2d20, true);

      l = person("c5_knitter", "The girl who knits", 0.95, 7, 3, 0, 0x6b4630, 0x2a1a10, 0, Hair.CURLS, 0x1b1410, Beard.NONE);
      wears(l, 0xb9794a, Weave.KNIT, Over.NONE, 0, Weave.PLAIN, 0, 0x6a6458, 0x40301f, true);
      l.on = Hat.KNIT;
      l.hat = 0x8a9a6c;
      l.scarf = 0xd6c79a;
      l.woman = true;

      l = person("c5_oldman", "The old man", 0.94, 7, 3, 3, 0xe3bda6, 0x8297a5, 3, Hair.TUFTS, 0xe4e0d6, Beard.LONG);
      wears(l, 0x9ba39c, Weave.PLAIN, Over.JACKET, 0x6f6a5c, Weave.TWEED, 7, 0x5b574e, 0x34281f, false);
      l.hunch = 0.2;
      l.ears = true;

      l = person("c5_girl", "The bean girl", 0.8, 7, 3, 0, 0xe3b08c, 0x6a8a5a, 0, Hair.BOB, 0x9a6a35, Beard.NONE);
      wears(l, 0xc7b891, Weave.PLAIN, Over.NONE, 0, Weave.PLAIN, 0, 0x6f7a5a, 0x4a3524, true);
      l.on = Hat.STRAW;
      l.hat = 0xcbb070;
      l.basket = l.child = l.freckles = true;

      l = person("c5_smith", "The quiet one", 1.08, 10, 4, 2, 0x5a3b2a, 0x21150e, 2, Hair.BALD, 0x15100d, Beard.SHORT);
      wears(l, 0x8f8a7c, Weave.PLAIN, Over.NONE, 0, Weave.PLAIN, 0, 0x45474b, 0x2d241d, true);
      l.belt = l.ears = l.bareArms = true;
      l.shawl = 0x6d7b84;

      l = person("c5_mother", "The singer", 1.0, 8, 3, 1, 0xcf9673, 0x4a3320, 1, Hair.LONG, 0x2c201a, Beard.NONE);
      wears(l, 0xb7a58a, Weave.PLAIN, Over.NONE, 0, Weave.PLAIN, 0, 0x8b7f6a, 0x3c2c1f, false);
      skirt(l, 0x7f5a46, Weave.PLAIN);
      l.on = Hat.HEADSCARF;
      l.hat = 0xa58b5a;
      l.shawl = 0x8c6f5a;
      quiet();
   }

   private static void quiet() {
      Look l = person("c5_quiet1", "The cooper", 1.04, 9, 4, 2, 0xd9a684, 0x5b6b72, 2, Hair.SHORT, 0x7a6a55, Beard.FULL);
      wears(l, 0xa89b80, Weave.PLAIN, Over.VEST, 0x5a4c3a, Weave.PLAIN, 0, 0x4e4a44, 0x38291d, true);

      l = person("c5_quiet2", "The dyer", 0.97, 8, 3, 1, 0x7d5238, 0x2b1b11, 1, Hair.BUN, 0x1d1511, Beard.NONE);
      wears(l, 0xb5a78e, Weave.PLAIN, Over.NONE, 0, Weave.PLAIN, 0, 0x6c6254, 0x3b2b1e, false);
      skirt(l, 0x66735f, Weave.PLAIN);
      l.shawl = 0x9a6f4a;

      l = person("c5_quiet3", "The shepherd", 1.07, 8, 3, 3, 0xe0b598, 0x7a8b93, 2, Hair.LONG, 0xc4beb0, Beard.LONG);
      wears(l, 0x94907f, Weave.KNIT, Over.FUR, 0xb0a68e, Weave.PLAIN, 0, 0x5a5448, 0x3a2b1f, true);

      l = person("c5_quiet4", "The milkmaid", 0.96, 8, 3, 0, 0xecc4a8, 0x54789a, 0, Hair.BRAIDS, 0xc09a5c, Beard.NONE);
      wears(l, 0xcdc3ab, Weave.PLAIN, Over.VEST, 0x7b5a4c, Weave.PLAIN, 0, 0x8a7f6c, 0x3f2f21, false);
      skirt(l, 0x7c7462, Weave.STRIPE);

      l = person("c5_quiet5", "The drover", 1.0, 10, 4, 1, 0xb5794f, 0x3c2918, 2, Hair.CURLS, 0x2a1c14, Beard.STUBBLE);
      wears(l, 0x8a6f52, Weave.CHECK, Over.NONE, 0, Weave.PLAIN, 0, 0x53504a, 0x33251b, true);
      l.on = Hat.BRIM;
      l.hat = 0x6b5740;

      l = person("c5_quiet6", "The seamstress", 1.02, 7, 3, 2, 0xe2b596, 0x5f6b4c, 1, Hair.KNOT, 0x6a4430, Beard.NONE);
      wears(l, 0xa3958a, Weave.PLAIN, Over.NONE, 0, Weave.PLAIN, 0, 0x6d665c, 0x372a20, false);
      skirt(l, 0x6b5560, Weave.PLAIN);
      l.shawl = 0xbcae94;

      l = person("c5_quiet7", "The tiler", 1.05, 8, 4, 0, 0xcf9a72, 0x4a5a3c, 1, Hair.MESSY, 0x8a5a34, Beard.NONE);
      wears(l, 0xb09f7e, Weave.STRIPE, Over.NONE, 0, Weave.PLAIN, 0, 0x5f5a4e, 0x3d2d20, true);
      l.belt = l.bareArms = true;

      l = person("c5_quiet8", "The boatwoman", 1.06, 9, 4, 2, 0x94623f, 0x3a2415, 2, Hair.CROPPED, 0x50483f, Beard.NONE);
      wears(l, 0x7f8c8a, Weave.KNIT, Over.NONE, 0, Weave.PLAIN, 0, 0x4c5357, 0x30251d, true);
      l.woman = true;

      l = person("c5_quiet9", "The clerk", 0.99, 7, 3, 1, 0xe5bfa4, 0x6a7a86, 1, Hair.SHORT, 0x3a2c22, Beard.MOUSTACHE);
      wears(l, 0xc9c2b0, Weave.PLAIN, Over.JACKET, 0x59584f, Weave.TWEED, 7, 0x4a4742, 0x2f241c, false);
      l.glasses = true;

      l = person("c5_quiet10", "The grandmother", 0.9, 8, 3, 3, 0xdcae90, 0x6f7f86, 2, Hair.BUN, 0xd8d3c6, Beard.NONE);
      wears(l, 0x8d8894, Weave.PLAIN, Over.NONE, 0, Weave.PLAIN, 0, 0x5c564e, 0x33271e, false);
      skirt(l, 0x55505c, Weave.PLAIN);
      l.shawl = 0x8e5a4a;
      l.hunch = 0.15;

      l = person("c5_quiet11", "The mason", 1.03, 10, 4, 1, 0x6a4530, 0x23160e, 2, Hair.BALD, 0x1a130f, Beard.FULL);
      wears(l, 0xa2a096, Weave.PLAIN, Over.VEST, 0x6a6150, Weave.PLAIN, 0, 0x56524a, 0x35281f, true);
      l.belly = 1;

      l = person("c5_quiet12", "The fiddler", 1.01, 7, 3, 0, 0xdba47e, 0x54683e, 1, Hair.TAIL, 0xa4622f, Beard.NONE);
      wears(l, 0x9b7a5c, Weave.PLAIN, Over.JACKET, 0x4f5b4a, Weave.PLAIN, 6, 0x5b5348, 0x3a2b1f, true);
      l.on = Hat.FLATCAP;
      l.hat = 0x6e6350;
   }
}
