package com.huntercampaign.people;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * How each person looks, in words and colours. Nothing of the game in here: client/FolkParts builds the body from it and
 * tools/FolkSkin.java paints it. One line to change somebody, then paint again.
 */
public final class Look {
   public enum Hair { BALD, CROPPED, SHORT, MESSY, CURLS, BOB, LONG, BUN, TAIL, BRAID, BRAIDS, TUFTS, KNOT }

   public enum Hat { NONE, FLATCAP, BRIM, STRAW, KERCHIEF, HEADSCARF, COIF, KNIT, COOK, WRAP, RIDING }

   public enum Beard { NONE, STUBBLE, SHORT, FULL, LONG, MOUSTACHE, WHISKERS }

   public enum Weave { PLAIN, STRIPE, CHECK, KNIT, TWEED }

   /** What is worn over the shirt. */
   public enum Over { NONE, VEST, JACKET, FUR }

   public enum Thing { NONE, HAMMER, RAG, LADLE, BROOM, CROOK, STICK, PENCIL, ROD, SPADE, BOOK, SICKLE, SABRE, CUP }

   public static final Map<String, Look> ALL = new LinkedHashMap<>();

   public final String who, title;
   public double tall = 1.0, hunch;
   public int width = 8, deep = 4, arms = 4, belly, tails, age = 1, nose, skirtTo;
   public boolean child, boots, belt, basket, roll, baby, glasses, oneArm, bareArms, longApron, freckles, scar, ears, dust, woman, doll, cape, gloves, stock, tape, keys, bandage;
   public int skin = 0xd9a882, hair = 0x6e4a2c, eyes = 0x5a4632, shirt = 0xcdbf9f, over, legs = 0x4a4440, shoes = 0x3d2a1e, skirt, apron, shawl, scarf, hat, trim = 0xc09a4a;
   public Hair cut = Hair.SHORT;
   public Hat on = Hat.NONE;
   public Beard beard = Beard.NONE;
   public Weave shirtWeave = Weave.PLAIN, overWeave = Weave.PLAIN, skirtWeave = Weave.PLAIN, shawlWeave = Weave.PLAIN;
   public Over worn = Over.NONE;
   public Thing thing = Thing.NONE;

   private Look(String who, String title) {
      this.who = who;
      this.title = title;
      ALL.put(who, this);
   }

   private Look body(double tall, int width, int arms, int age) {
      this.tall = tall;
      this.width = width;
      this.arms = arms;
      this.age = age;
      return this;
   }

   private Look face(int skin, int eyes, int nose) {
      this.skin = skin;
      this.eyes = eyes;
      this.nose = nose;
      return this;
   }

   private Look hair(Hair cut, int color, Beard beard) {
      this.cut = cut;
      this.hair = color;
      this.beard = beard;
      return this;
   }

   private Look hat(Hat on, int color) {
      this.on = on;
      this.hat = color;
      return this;
   }

   private Look shirt(int color, Weave weave) {
      this.shirt = color;
      this.shirtWeave = weave;
      return this;
   }

   private Look over(Over worn, int color, Weave weave, int tails) {
      this.worn = worn;
      this.over = color;
      this.overWeave = weave;
      this.tails = tails;
      return this;
   }

   private Look legs(int color, int shoes, boolean boots) {
      this.legs = color;
      this.shoes = shoes;
      this.boots = boots;
      return this;
   }

   private Look skirt(int color, Weave weave, int to) {
      this.skirt = color;
      this.skirtWeave = weave;
      this.skirtTo = to;
      this.woman = true;
      return this;
   }

   private Look apron(int color, boolean full) {
      this.apron = color;
      this.longApron = full;
      return this;
   }

   private Look shawl(int color, Weave weave) {
      this.shawl = color;
      this.shawlWeave = weave;
      return this;
   }

   private Look has(Thing thing) {
      this.thing = thing;
      return this;
   }

   private Look also(java.util.function.Consumer<Look> more) {
      more.accept(this);
      return this;
   }

   static {
      // ---- the named
      new Look("osbert", "Osbert Tull").body(1.04, 7, 3, 3).face(0xdcb196, 0x6f8fa8, 3).hair(Hair.TUFTS, 0xece8de, Beard.WHISKERS).shirt(0xd9d2bf, Weave.PLAIN)
         .over(Over.JACKET, 0x4a3352, Weave.PLAIN, 10).legs(0xb9ab8d, 0x2b2422, false).has(Thing.RAG).also(l -> {
            l.ears = l.stock = l.keys = true;
         });
      new Look("marrit", "Marrit Cobb").body(1.0, 9, 4, 2).face(0x9c6746, 0x3a2a1c, 1).hair(Hair.KNOT, 0x1f1815, Beard.NONE).hat(Hat.KERCHIEF, 0xa8482c).shirt(0x6f7468, Weave.PLAIN)
         .legs(0x3f3a3c, 0x33251c, true).apron(0x8a5a34, true).has(Thing.HAMMER).also(l -> l.bareArms = l.belt = l.woman = l.dust = l.gloves = true);
      new Look("greer", "Greer Averill").body(1.03, 8, 3, 2).face(0xe0b79c, 0x6d8a93, 1).hair(Hair.TAIL, 0x2e2725, Beard.NONE).hat(Hat.RIDING, 0x4b4f55).shirt(0xe6dfcf, Weave.PLAIN)
         .over(Over.JACKET, 0x8e949b, Weave.PLAIN, 11).legs(0x3a3a42, 0x2a2220, true).has(Thing.SABRE).also(l -> {
            l.cape = l.belt = l.woman = l.gloves = true;
            l.trim = 0xcfa85a;
         });
      new Look("ansel", "The widow Ansel").body(0.95, 7, 3, 3).face(0xe2bba2, 0x5c6f6a, 1).hair(Hair.BUN, 0xa79a86, Beard.NONE).shirt(0x2f2c33, Weave.PLAIN).skirt(0x2b282f, Weave.PLAIN, 11)
         .shawl(0x57505c, Weave.KNIT).legs(0x26242a, 0x2a211c, false).has(Thing.SICKLE).also(l -> l.basket = l.stock = true);
      new Look("posy", "Posy").body(0.68, 7, 3, 0).face(0xe6b795, 0x4e7a5a, 0).hair(Hair.BRAIDS, 0xb5642c, Beard.NONE).shirt(0xe0d4b8, Weave.PLAIN).skirt(0xcf9a2e, Weave.PLAIN, 8)
         .legs(0xd8cbb0, 0x5a3a24, true).has(Thing.PENCIL).also(l -> l.child = l.roll = l.freckles = true);
      new Look("cook", "The cook").body(0.98, 10, 4, 2).face(0xe3a98c, 0x4a6a82, 2).hair(Hair.BALD, 0x8a4a22, Beard.MOUSTACHE).hat(Hat.COOK, 0xe8e2d2).shirt(0x7f97a6, Weave.STRIPE)
         .legs(0x54483c, 0x3a2a1e, false).apron(0xe2dac6, true).has(Thing.LADLE).also(l -> {
            l.belly = 3;
            l.deep = 5;
            l.ears = true;
         });

      // ---- the nine chimneys
      new Look("folk1", "The thatcher").body(1.0, 9, 4, 2).face(0xbf8458, 0x4f5a38, 2).hair(Hair.SHORT, 0x8b7a5e, Beard.SHORT).hat(Hat.STRAW, 0xd6b25c).shirt(0xb98a3c, Weave.PLAIN)
         .legs(0x5c4a36, 0x40301f, true).also(l -> l.belt = true);
      new Look("folk2", "The washerwoman").body(0.95, 9, 4, 2).face(0xe3ae92, 0x54789a, 1).hair(Hair.BUN, 0x8f4f2a, Beard.NONE).hat(Hat.COIF, 0xe9e4d8).shirt(0xd8d2c2, Weave.PLAIN)
         .skirt(0x3f6288, Weave.PLAIN, 11).legs(0xcfc6b4, 0x3a2a1e, false).apron(0xdfe3e4, false).also(l -> {
            l.basket = l.bareArms = true;
            l.belly = 1;
            l.deep = 5;
         });
      new Look("folk3", "The goatherd").body(1.02, 7, 3, 0).face(0xd39a70, 0x7a6a34, 1).hair(Hair.MESSY, 0xa67c44, Beard.NONE).hat(Hat.KNIT, 0x55733a).shirt(0x8a7355, Weave.PLAIN)
         .over(Over.FUR, 0xe3dac4, Weave.PLAIN, 0).legs(0x6a5a44, 0x4a3624, true).has(Thing.CROOK);
      new Look("folk4", "Old Nan").body(0.84, 8, 3, 3).face(0xd7aa8c, 0x6a7a86, 2).hair(Hair.CROPPED, 0xd8d4ca, Beard.NONE).hat(Hat.HEADSCARF, 0x93303a).shirt(0x4a5a4a, Weave.PLAIN)
         .skirt(0x4d4038, Weave.PLAIN, 11).shawl(0xa8894e, Weave.CHECK).legs(0x3a332e, 0x2e231b, false).has(Thing.STICK).also(l -> l.hunch = 0.38);
      new Look("folk5", "The baker").body(0.97, 8, 4, 1).face(0xd6a585, 0x4a3422, 1).hair(Hair.CURLS, 0x3a2a20, Beard.SHORT).shirt(0xece5d6, Weave.PLAIN).legs(0x6d6860, 0x3d2f24, false)
         .apron(0xd9cdb4, true).also(l -> l.belly = 1);
      new Look("folk6", "The schoolmistress").body(1.05, 7, 3, 2).face(0xe7bfa6, 0x4b6a4a, 2).hair(Hair.BUN, 0x7a3a22, Beard.NONE).shirt(0x6b7d52, Weave.PLAIN).skirt(0x5d6e47, Weave.TWEED, 11)
         .legs(0x3a342e, 0x2e2119, false).has(Thing.BOOK).also(l -> l.glasses = l.stock = true);
      new Look("folk7", "The baker's boy").body(0.72, 7, 3, 0).face(0xe9b894, 0x5d86a0, 0).hair(Hair.MESSY, 0xc2531f, Beard.NONE).hat(Hat.FLATCAP, 0x5b4c3c).shirt(0x9c4a3a, Weave.CHECK)
         .legs(0x5a5d48, 0x4a3424, false).has(Thing.STICK).also(l -> l.child = l.freckles = l.ears = true);
      new Look("folk8", "The little girl").body(0.56, 7, 3, 0).face(0xecc2a4, 0x4f7fb0, 0).hair(Hair.BOB, 0xdcb765, Beard.NONE).shirt(0xe9dfce, Weave.PLAIN).skirt(0x5f8fc0, Weave.PLAIN, 8)
         .legs(0xe3d7c2, 0x7a3030, false).also(l -> l.child = l.doll = true);
      new Look("folk9", "The ferryman").body(1.02, 9, 4, 2).face(0xa86f48, 0x6fa0b0, 2).hair(Hair.SHORT, 0x6f6c68, Beard.FULL).hat(Hat.BRIM, 0x3c4a44).shirt(0xc8bda2, Weave.KNIT)
         .over(Over.JACKET, 0x2f5a5a, Weave.PLAIN, 7).legs(0x474c52, 0x39332a, true).has(Thing.ROD);
      new Look("folk10", "The gatekeeper").body(1.03, 9, 4, 2).face(0xc9946c, 0x50606a, 1).hair(Hair.CROPPED, 0x4f4338, Beard.STUBBLE).shirt(0xb9ae96, Weave.PLAIN)
         .over(Over.JACKET, 0x8a3b34, Weave.PLAIN, 6).legs(0xc0b294, 0x2c2420, true).also(l -> l.oneArm = l.scar = l.belt = true);
      new Look("folk11", "The young mother").body(0.96, 7, 3, 0).face(0xc98d66, 0x4a2f1c, 0).hair(Hair.LONG, 0x3c2416, Beard.NONE).shirt(0xe2d6bd, Weave.PLAIN).skirt(0x7d2f4e, Weave.PLAIN, 11)
         .legs(0xcdbfa8, 0x40291c, false).shawl(0xd8a07a, Weave.STRIPE).also(l -> l.baby = true);
      new Look("folk12", "The sexton").body(1.1, 8, 3, 3).face(0xd2b09a, 0x77827c, 2).hair(Hair.BALD, 0x59544e, Beard.NONE).shirt(0xa9a394, Weave.PLAIN)
         .over(Over.JACKET, 0x26272b, Weave.PLAIN, 11).legs(0x2f3034, 0x241e1b, false).has(Thing.SPADE).also(l -> l.ears = true);

      // ---- home from the Pit
      new Look("folk13", "The slate splitter").body(1.07, 10, 4, 1).face(0x6f4a33, 0x2a1c12, 1).hair(Hair.BALD, 0x17120f, Beard.FULL).shirt(0xa39a86, Weave.PLAIN)
         .legs(0x4c5158, 0x2f2620, true).also(l -> {
            l.bareArms = l.belt = l.dust = l.ears = l.bandage = true;
            l.deep = 5;
         });
      new Look("folk14", "The crane woman").body(0.99, 8, 3, 1).face(0xdba67f, 0x5a7a72, 0).hair(Hair.CROPPED, 0xb7a06a, Beard.NONE).shirt(0x59758a, Weave.PLAIN)
         .over(Over.VEST, 0x59432f, Weave.PLAIN, 0).legs(0x58524a, 0x3a2c20, true).also(l -> l.woman = l.bandage = l.dust = l.belt = true);
      new Look("folk15", "The carpenter").body(1.0, 8, 4, 2).face(0xcf9c78, 0x6a4a26, 2).hair(Hair.SHORT, 0x5a3a22, Beard.MOUSTACHE).shirt(0xd2c19a, Weave.STRIPE)
         .over(Over.VEST, 0x6e4a2a, Weave.PLAIN, 0).legs(0x66604c, 0x3e2d20, false).apron(0xa98e62, false).also(l -> l.belt = true);
      new Look("folk16", "The elder twin").body(1.0, 8, 4, 0).face(0xb27a52, 0x3b2616, 1).hair(Hair.CURLS, 0x241711, Beard.NONE).shirt(0xc45c35, Weave.PLAIN).legs(0x4a4640, 0x3a2a1e, true)
         .also(l -> l.dust = l.belt = true);
      new Look("folk17", "The younger twin").body(1.0, 8, 4, 0).face(0xb27a52, 0x3b2616, 1).hair(Hair.CURLS, 0x241711, Beard.NONE).shirt(0x3c8073, Weave.PLAIN).legs(0x4a4640, 0x3a2a1e, true)
         .also(l -> {
            l.dust = l.belt = true;
            l.scarf = 0xd8c48a;
         });
      new Look("folk18", "The tailor").body(0.91, 7, 3, 2).face(0xe2b798, 0x4b5a72, 2).hair(Hair.TUFTS, 0x3f3833, Beard.MOUSTACHE).shirt(0xeae4d6, Weave.PLAIN)
         .over(Over.VEST, 0x7a2f57, Weave.STRIPE, 0).legs(0x3d3f52, 0x2a2120, false).also(l -> l.glasses = l.tape = l.ears = true);
      new Look("folk19", "The weaver").body(1.0, 8, 3, 1).face(0x5f3e2b, 0x22150d, 1).hair(Hair.CROPPED, 0x17110e, Beard.NONE).hat(Hat.WRAP, 0xd9822b).shirt(0x2f6f73, Weave.PLAIN)
         .skirt(0x2f6f73, Weave.STRIPE, 11).legs(0x4a3424, 0x3a2418, false).shawl(0xe0b048, Weave.STRIPE);
      new Look("folk20", "The thatcher's girl").body(0.9, 7, 3, 0).face(0xd89f75, 0x6d7a3c, 0).hair(Hair.BRAID, 0xa88a4a, Beard.NONE).shirt(0xd8cdb4, Weave.PLAIN)
         .over(Over.VEST, 0x4f6b3c, Weave.PLAIN, 0).legs(0x7a5c3c, 0x4c3422, true).also(l -> l.woman = l.freckles = l.belt = true);
      new Look("folk21", "The water boy").body(0.76, 7, 3, 0).face(0x8a5a3a, 0x2c1b10, 0).hair(Hair.CURLS, 0x1c1410, Beard.NONE).shirt(0xbdb49c, Weave.PLAIN).legs(0x54606a, 0x46321f, false)
         .also(l -> {
            l.child = l.dust = true;
            l.scarf = 0x3f74a8;
         });
      new Look("folk22", "The old clerk").body(0.93, 8, 3, 3).face(0xe0b8a0, 0x5f7080, 2).hair(Hair.SHORT, 0xdedace, Beard.LONG).hat(Hat.FLATCAP, 0x4a5562).shirt(0xcfc6b0, Weave.PLAIN)
         .over(Over.VEST, 0x52606e, Weave.TWEED, 0).legs(0x59503f, 0x332720, false).has(Thing.STICK).also(l -> l.hunch = 0.16);
   }

   public static Look of(String who) {
      return ALL.getOrDefault(who, ALL.get("folk1"));
   }
}
