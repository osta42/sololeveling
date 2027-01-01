package com.huntercampaign.chapters;

import com.huntercampaign.people.Look;
import com.huntercampaign.people.Look.Beard;
import com.huntercampaign.people.Look.Hair;
import com.huntercampaign.people.Look.Hat;
import com.huntercampaign.people.Look.Over;
import com.huntercampaign.people.Look.Thing;
import com.huntercampaign.people.Look.Weave;
import java.util.List;
import java.util.function.Consumer;

/**
 * Hesper and the dyers of Madder. Everybody there is pale; what is left of colour on them says who they are: Orla's hands,
 * which four years have not washed, and the lining of Hesper's coat. Nothing of the game in here: tools/Chapter3Skin paints it.
 */
public final class Chapter3Looks {
   public static final List<String> ALL = List.of("hesper", "orla", "bastian", "pia", "pia_red", "corwen", "madder1", "madder2", "madder3");
   private static boolean done;

   private Chapter3Looks() {
   }

   /** Look keeps its maker to itself; the people of a later chapter come in by this one door. */
   private static void person(String who, String title, double tall, int width, int arms, int age, Consumer<Look> more) {
      try {
         var make = Look.class.getDeclaredConstructor(String.class, String.class);
         make.setAccessible(true);
         Look l = make.newInstance(who, title);
         l.tall = tall;
         l.width = width;
         l.arms = arms;
         l.age = age;
         more.accept(l);
      } catch (ReflectiveOperationException e) {
         throw new IllegalStateException("nobody called " + who + " can be made", e);
      }
   }

   public static synchronized void add() {
      if (done) {
         return;
      }
      done = true;
      person("hesper", "Hesper", 1.08, 7, 3, 2, l -> {
         l.skin = 0xd3ad94;
         l.eyes = 0x4f6a78;
         l.nose = 2;
         l.hair = 0xb9b6b0;
         l.cut = Hair.SHORT;
         l.shirt = 0xe4ddcd;
         l.worn = Over.JACKET;
         l.over = 0xb7ae9f;
         l.tails = 11;
         l.legs = 0x3f3d45;
         l.shoes = 0x2a2223;
         l.trim = 0x7d1f28;
         l.glasses = l.stock = l.boots = l.belt = l.gloves = l.woman = true;
         l.thing = Thing.BOOK;
      });
      person("orla", "Orla Weld", 0.93, 9, 4, 3, l -> {
         l.skin = 0xdcb9a4;
         l.eyes = 0x6b7a70;
         l.nose = 2;
         l.hair = 0xe6e2da;
         l.cut = Hair.BUN;
         l.shirt = 0xd6d2ca;
         l.skirt = 0xbdb9b2;
         l.skirtTo = 11;
         l.apron = 0xe9e6df;
         l.longApron = true;
         l.legs = 0xaaa69f;
         l.shoes = 0x77726b;
         l.on = Hat.KERCHIEF;
         l.hat = 0xf0ede6;
         l.hunch = 0.14;
         l.belly = 1;
         l.bareArms = l.woman = l.keys = true;
      });
      person("bastian", "Bastian Woad", 1.02, 10, 4, 2, l -> {
         l.skin = 0xcf9f85;
         l.eyes = 0x5f7f9a;
         l.nose = 3;
         l.hair = 0x9a9086;
         l.cut = Hair.CURLS;
         l.beard = Beard.FULL;
         l.shirt = 0xe5e2db;
         l.shirtWeave = Weave.CHECK;
         l.worn = Over.VEST;
         l.over = 0xa5a29c;
         l.legs = 0x8d8a86;
         l.shoes = 0x6a655f;
         l.belly = 3;
         l.deep = 5;
         l.bareArms = l.belt = l.ears = true;
      });
      for (String who : List.of("pia", "pia_red")) {
         person(who, "Pia", 0.6, 7, 3, 0, l -> {
            l.skin = who.equals("pia") ? 0xdccdc2 : 0xecc3a8;
            l.eyes = 0x6f9a80;
            l.hair = who.equals("pia") ? 0xbcb4a6 : 0xb98a4e;
            l.cut = Hair.BRAIDS;
            l.shirt = 0xe6e3dc;
            l.skirt = 0xd4d0c8;
            l.skirtTo = 8;
            l.legs = 0xe0dcd4;
            l.shoes = 0x8c8780;
            l.freckles = l.child = l.woman = true;
            if (who.equals("pia_red")) {
               l.shawl = 0xa81f28;
            }
         });
      }
      person("corwen", "Corwen", 1.03, 8, 3, 1, l -> {
         l.skin = 0xd3c5ba;
         l.eyes = 0x8a9396;
         l.nose = 1;
         l.hair = 0xa9a39a;
         l.cut = Hair.MESSY;
         l.beard = Beard.STUBBLE;
         l.shirt = 0xdedad2;
         l.worn = Over.VEST;
         l.over = 0xc2beb6;
         l.overWeave = Weave.KNIT;
         l.legs = 0xa09c95;
         l.shoes = 0x807b74;
      });
      person("madder1", "The fuller", 1.05, 9, 4, 1, l -> {
         l.skin = 0xb98e74;
         l.eyes = 0x54605a;
         l.nose = 1;
         l.hair = 0x77706a;
         l.cut = Hair.CROPPED;
         l.beard = Beard.SHORT;
         l.shirt = 0xdbd8d1;
         l.legs = 0x94918c;
         l.shoes = 0x6f6a63;
         l.apron = 0xefece5;
         l.longApron = l.bareArms = l.boots = l.belt = true;
      });
      person("madder2", "The silk winder", 0.97, 7, 3, 1, l -> {
         l.skin = 0xe3cbbd;
         l.eyes = 0x66706e;
         l.hair = 0xcfc9be;
         l.cut = Hair.LONG;
         l.shirt = 0xebe8e2;
         l.skirt = 0xcac7c0;
         l.skirtTo = 11;
         l.skirtWeave = Weave.STRIPE;
         l.legs = 0xb7b3ac;
         l.shoes = 0x8b867f;
         l.shawl = 0xf2efe9;
         l.woman = l.basket = true;
      });
      person("madder3", "The mordant boiler", 0.95, 8, 3, 3, l -> {
         l.skin = 0xc9a893;
         l.eyes = 0x707a7c;
         l.nose = 3;
         l.hair = 0xdedad3;
         l.cut = Hair.TUFTS;
         l.beard = Beard.LONG;
         l.shirt = 0xd0ccc4;
         l.worn = Over.JACKET;
         l.over = 0xb4b0a9;
         l.tails = 6;
         l.legs = 0x9a968f;
         l.shoes = 0x736e67;
         l.hunch = 0.2;
         l.ears = true;
         l.thing = Thing.STICK;
      });
   }
}
