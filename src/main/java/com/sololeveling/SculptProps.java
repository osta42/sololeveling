package com.sololeveling;

/** The descent's smaller drawn things: the lift's car on a floor, tubes to cut, crystal from the floor, blows from above. */
public final class SculptProps extends SculptHalls {
   /** What each shape is called by {@link #make}. */
   public static SculptProps make(String name) {
      SculptProps floors = FloorPlan.make(name);
      if (floors != null) {
         return floors;
      }
      SculptProps s = new SculptProps();
      switch (name) {
         case "surgeon" -> {
            s.surgeon();
            // the chain behind the hook when it is thrown
            s.bone("chain", "body", v(-28, 30, 2));
            for (int i = 0; i < 16; i++) {
               s.box(-28.4, 29.6, 2 + i, -27.6, 30.4, 2.7 + i, IRON);
            }
         }
         case "bed" -> s.bedThrone(true);
         case "knight" -> s.crystalKing();
         case "risen" -> s.risen();
         case "theatre" -> s.grandTheatre();
         case "cathedral" -> s.cathedral(true);
         case "void" -> s.unmoored();
         case "car" -> s.car();
         case "cable" -> s.cable();
         case "strike" -> s.strike();
         case "hand" -> s.hand();
         case "lance" -> s.lance();
         case "dial" -> s.dial();
         case "gate" -> s.gate();
         case "winch" -> s.winch();
         default -> {
            int n = name.charAt(name.length() - 1) - '0';
            if (name.startsWith("spike")) {
               s.burst(0, -.4, 0, 0, 1, 0, 3.4, 9, 101 + n * 7);
            } else if (name.startsWith("feed")) {
               s.feed(n);
            } else {
               s.anchor(n);
            }
         }
      }
      s.blocks.clear();
      return s;
   }

   /** The floor cars: the basement's brass cage, smaller, its dial at the origin and its gate to the north. */
   private void car() {
      blocksAt(0, 0, -2.4, 0);
      disc(v(0, .04, 0), v(0, 1, 0), 3.3, .1, 10, OLDBRASS);
      disc(v(0, .07, 0), v(0, 1, 0), 2.5, .1, 8, BRASS);
      ring(v(0, .12, 0), v(0, 1, 0), 3.2, .14, .24, 24, BRASS, 0);
      ring(v(0, 1.1, 0), v(0, 1, 0), 3.2, .1, .1, 24, BRASS, 0);
      ring(v(0, 3.3, 0), v(0, 1, 0), 3.2, .16, .3, 24, OLDBRASS, 0);
      for (int i = 0; i < 24; i++) {
         double a = Math.PI * 2 * (i + .5) / 24, x = Math.cos(a) * 3.2, z = Math.sin(a) * 3.2;
         if (z < -2.6) {
            continue; // the gate
         }
         limb(v(x, .1, z), v(x, 3.3, z), i % 6 == 2 ? .22 : .08, i % 6 == 2 ? BRASS : IRON);
      }
      for (int i = 0; i < 8; i++) {
         double a = Math.PI * 2 * i / 8;
         limb(v(Math.cos(a) * 3.2, 3.35, Math.sin(a) * 3.2), v(0, 4.5, 0), .16, i % 2 == 0 ? BRASS : OLDBRASS);
      }
      disc(v(0, 4.5, 0), v(0, 1, 0), .7, .5, 6, BRASS);
      disc(v(0, 3.6, 0), v(0, 1, 0), .5, .5, 6, LAMP);
      limb(v(0, 3.8, 0), v(0, 4.4, 0), .1, IRON);
      for (int i = 0; i < 40; i++) {
         bar(v(0, 4.8 + i * .7, 0), v(0, 5.4 + i * .7, 0), (i & 1) == 0 ? v(1, 0, 0) : v(0, 0, 1), .3, .1, IRON);
      }
      bone("gate", "root", v(0, 0, -2.9));
      for (int i = -4; i <= 4; i++) {
         limb(v(i * .3, .15, -2.95), v(i * .3, 3, -2.95), .07, IRON);
      }
      for (double y : new double[] {.3, 1.6, 2.9}) {
         limb(v(-1.4, y, -2.95), v(1.4, y, -2.95), .12, BRASS);
      }
      bone("root", "", null);
      // the dial on its stand
      blocksAt(0, 0, 0, 0);
      disc(v(0, .15, 0), v(0, 1, 0), .5, .2, 6, OLDBRASS);
      limb(v(0, .2, 0), v(0, 1.15, 0), .22, BRASS);
      double[] n = norm(v(0, .55, -1));
      disc(v(0, 1.4, 0), n, .55, .14, 8, OLDBRASS);
      disc(v(0, 1.42, -.06), n, .42, .14, 8, BLACK);
      disc(v(0, 1.44, -.1), n, .13, .2, 5, CORE);
      for (int i = 0; i < 20; i++) {
         double a = Math.PI * 2 * i / 20;
         double[] c = v(Math.sin(a) * .47, 1.42 + Math.cos(a) * .41, -.09 + Math.cos(a) * .23);
         box(c[0] - .025, c[1] - .025, c[2] - .05, c[0] + .025, c[1] + .025, c[2], GOLD);
      }
   }

   /** More of the car's chain, from where its own ends: for a car in the open, whose end nobody may see. */
   private void cable() {
      blocksAt(0, 0, -2.4, 0);
      for (int i = 40; i < 240; i++) {
         bar(v(0, 4.8 + i * .7, 0), v(0, 5.4 + i * .7, 0), (i & 1) == 0 ? v(1, 0, 0) : v(0, 0, 1), .3, .1, IRON);
      }
   }

   private void strike() {
      blocksAt(0, 0, 0, 0);
      limb(v(0, 0, 0), v(0, 3.2, 0), .14, STEEL);
      limb(v(0, 2.6, 0), v(0, 5.4, 0), .9, FLUIDP);
      limb(v(0, 2.3, 0), v(0, 2.9, 0), 1.2, BRASS);
      limb(v(0, 5.2, 0), v(0, 6, 0), 1.2, BRASS);
      for (int i = 0; i < 8; i++) {
         limb(v(0, 6 + i * 5, 0), v(0, 11 + i * 5, 0), .55 + i * .05, i % 2 == 0 ? OLDBRASS : BRASS);
         disc(v(0, 6 + i * 5, 0), v(0, 1, 0), .62 + i * .04, .5, 6, IRON);
      }
      limb(v(.7, 6, 0), v(.9, 46, 0), .18, STEEL);
   }

   private void hand() {
      blocksAt(0, 0, 0, 0);
      limb(v(0, -5, .4), v(0, .6, 0), .9, SKIN);
      shard(v(.3, -2, .5), v(1.2, .6, 1.2), .5, AMETHYST);
      box(-1, .4, -.4, 1, 1.9, .5, SKIN);
      for (int i = 0; i < 5; i++) {
         double x = i == 4 ? 1.1 : -.85 + i * .56, y = i == 4 ? .8 : 1.8;
         bone("f" + i, "root", v(x, y, 0));
         limb(v(x, y, 0), v(x * 1.2, y + 1.3, -.2), .4, SKIN);
         bone("g" + i, "f" + i, v(x * 1.2, y + 1.3, -.2));
         shard(v(x * 1.2, y + 1.2, -.2), v(x * 1.3, y + 2.9, -.9), .36, PALECRY);
      }
   }

   private void lance() {
      blocksAt(0, 0, 0, 0);
      shard(v(.5, 5.5, .4), v(0, -.6, 0), .7, PALECRY);
      shard(v(.9, 3.6, .1), v(.2, -.3, .1), .4, AMETHYST);
   }

   private void feed(int n) {
      blocksAt(0, 0, 0, 0);
      double px = new double[] {-6, 6, -9, 9}[n], pz = new double[] {1, 1, -4, -4}[n];
      disc(v(0, .1, 0), v(0, 1, 0), .7, .2, 6, BRASS);
      limb(v(0, .1, 0), v(0, 5.4, 0), .2, BRASS);
      limb(v(-.7, 5.4, 0), v(.7, 5.4, 0), .22, BRASS);
      for (int s = -1; s <= 1; s += 2) {
         limb(v(s * .55, 3.9, 0), v(s * .55, 5, 0), .46, VIAL);
         limb(v(s * .55, 4.9, 0), v(s * .55, 5.3, 0), .56, BRASS);
         tube(v(s * .55, 3.9, 0), v(-px + s * .3, 4.6 - (n / 2) * .5, -4.2 - pz), 2.1 + s * .4, .17, TUBE);
      }
      limb(v(0, 1.3, 0), v(0, 2.3, 0), .7, VIAL);
      disc(v(0, 1.3, 0), v(0, 1, 0), .5, .16, 6, BRASS);
      disc(v(0, 2.4, 0), v(0, 1, 0), .5, .16, 6, BRASS);
   }

   private void anchor(int n) {
      blocksAt(0, 0, 0, 0);
      double a = Math.PI * (.12 + .76 * n / 3.0), x = Math.cos(a) * 15.6, z = Math.sin(a) * 15.6;
      for (int i = 0; i < 7; i++) {
         double b = Math.PI * 2 * i / 7;
         shard(v(0, 0, 0), v(Math.cos(b) * 1.8, 1.4 + (i & 1), Math.sin(b) * 1.8), .55, (i & 1) == 0 ? AMETHYST : PALECRY);
      }
      disc(v(0, 1.8, 0), v(0, 1, 0), .8, 1.6, 6, VIAL);
      disc(v(0, 2.8, 0), v(0, 1, 0), 1, .4, 6, BRASS);
      disc(v(0, .8, 0), v(0, 1, 0), 1, .4, 6, BRASS);
      tube(v(0, 2.8, 0), v(-x * .4, 122, -42 - z), 6, .7, TUBE);
   }

   // ---- the basement: what moves there

   /** The great dial on the north wall: its middle at the origin, facing south. Twenty marks and a hand. */
   private void dial() {
      blocksAt(0, 0, 0, 0);
      disc(v(0, 0, .06), v(0, 0, 1), 5.5, .1, 12, BLACK);
      ring(v(0, 0, .16), v(0, 0, 1), 5.7, .5, .3, 40, BRASS, 0);
      ring(v(0, 0, .16), v(0, 0, 1), 4.1, .12, .16, 40, OLDBRASS, 0);
      for (int i = 0; i <= 20; i++) {
         double a = angle(i), r = i % 10 == 0 ? 3.7 : 4.3;
         limb(v(Math.sin(a) * r, Math.cos(a) * r, .2), v(Math.sin(a) * 5.2, Math.cos(a) * 5.2, .2), i % 10 == 0 ? .42 : i % 5 == 0 ? .28 : .16, i % 10 == 0 && i > 0 ? PALECRY : GOLD);
      }
      gear(v(0, 0, .2), v(0, 0, 1), 1.5, OLDBRASS);
      bone("hand", "root", v(0, 0, 0));
      limb(v(0, -1.4, .42), v(0, 3.4, .42), .34, STEEL);
      shard(v(0, 2.6, .42), v(0, 5, .42), .55, AMETHYST);
      disc(v(0, 0, .5), v(0, 0, 1), .8, .3, 6, BRASS);
      disc(v(0, 0, .6), v(0, 0, 1), .4, .3, 5, CORE);
   }

   /** Where a floor stands on the dial, clockwise from the top left: 0 is the basement, 20 the bottom. */
   public static double angle(double floor) {
      return Math.toRadians(-150 + 15 * floor);
   }

   /** The basement car's gate, three blocks wide and high, its foot at the origin. */
   private void gate() {
      blocksAt(0, 0, 0, 0);
      for (int i = 0; i < 9; i++) {
         limb(v(-1.4 + i * .35, 0, 0), v(-1.4 + i * .35, 3, 0), .1, IRON);
      }
      for (double y : new double[] {.12, 1.5, 2.88}) {
         box(-1.5, y - .1, -.09, 1.5, y + .1, .09, BRASS);
      }
      disc(v(0, 1.5, .06), v(0, 0, 1), .4, .16, 6, GOLD);
   }

   /** The winding gear over the car: two wheels that turn while it runs. */
   private void winch() {
      for (int s = -1; s <= 1; s += 2) {
         blocksAt(0, 0, 0, 0);
         bone("wheel" + s, "root", v(s * 2, 0, 0));
         gear(v(s * 2, 0, 0), v(1, 0, 0), 1.7, BRASS);
         bone("wheel" + s + "b", "root", v(0, 0, s * 2));
         gear(v(0, 0, s * 2), v(0, 0, 1), 1.7, OLDBRASS);
      }
   }
}
