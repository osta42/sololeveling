package com.sololeveling;

import static com.sololeveling.Sculpt.v;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The ward's own module (docs/floors/02-long-ward.md, "The ward module"): one bay of 12 blocks, its cubicles, beds,
 * curtain rails and lamp, with no place of floor 2 in it, so that floor 19 can set up the same ward in pieces.
 *
 * <p>A bay is named by its lowest (northern) z, {@code lo}: the blocks {@code lo} to {@code lo + 11} are a pier, four of a
 * cubicle, two of a door, four of a cubicle and a pier. Shapes count from the middle of block 0, so a cubicle's middle is at
 * {@code lo + 2.5} or {@code lo + 8.5} and its front at 7.5. Side 1 is east, -1 west.
 */
public final class Floor02Ward {
   public static final int BAY = 12, CROWN = 27;
   /** The curtains' front, the bed's middle and the wall behind it, from the runner's middle. */
   public static final double FRONT = 7.5, BED = 11.5, WALL_AT = 13.5;
   /** Linen with a light behind it, the same far off, its hem, and what is seen through it. */
   public static final Sculpt.Mat LIT = Sculpt.mat(Sculpt.CLOTH, 0.6, 0, 0xB98648, 0xAD7B40, 0xC49254), FAR = Sculpt.mat(Sculpt.CLOTH, 0.6, 0, 0x7C5830, 0x73512B, 0x866036),
      HEM = Sculpt.mat(Sculpt.CLOTH, 0.6, 0, 0x74301F, 0x68291A, 0x7F3825), KING = Sculpt.mat(Sculpt.CLOTH, 0.6, 0, 0x7A1C28, 0x6C1722, 0x882330),
      SHADE = Sculpt.mat(Sculpt.CLOTH, 0, 0, 0x120B07, 0x0E0805, 0x160E09), GAZE = Sculpt.mat(Sculpt.GLOW, 3, 0, 0xFFE0A8), INK = Sculpt.mat(Sculpt.CLOTH, 0, 0, 0x1B120A, 0x150E08),
      ENAMEL = Sculpt.mat(Sculpt.METAL, 0, 0, 0x2C5A48, 0x265040, 0x336652), CHINA = Sculpt.mat(Sculpt.METAL, 0, 0, 0xB9BDB8, 0xACB1AC, 0xC7CBC6);

   private Floor02Ward() {
   }

   // ---------------------------------------------------------------- blocks

   public static BlockState light(int level) {
      return Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL, level);
   }

   /** The underside of the vault this far from the middle, in blocks over the floor. */
   public static double vault(double x) {
      double t = Math.min(1, Math.abs(x) / 14.2);
      return 17 + 8.6 * Math.sqrt(1 - t * t) + 1.4 * (1 - t);
   }

   /** The vault over one bay: ribs on its ends and from corner to corner, the fields between them two blocks deeper. */
   public static void vault(FloorCanvas c, int y, int lo) {
      for (int z = lo; z < lo + BAY; z++) {
         double cross = 14.5 * Math.abs(2 * (z - lo - 5.5) / 11);
         for (int x = -15; x <= 15; x++) {
            int ax = Math.abs(x);
            boolean end = z == lo || z == lo + BAY - 1, rib = end || Math.abs(ax - cross) < 0.9 || ax == 0;
            int low = (int)Math.floor(vault(ax)), top = Math.min(29, (int)Math.floor(vault(Math.max(0, ax - 1))) + 3);
            int from = ax == 15 ? 17 : low + (rib ? 0 : ax > 11 ? 1 : 2);
            for (int h = from; h <= Math.max(from, top); h++) {
               c.set(x, y + h, z, rib && h < from + 2 ? Sculpt.PALE : Sculpt.DEEP);
            }
         }
      }
   }

   /** The runner, its brass border and the tiles on both sides of it, out to {@code wide}. */
   public static void floor(FloorCanvas c, int y, int z, int wide) {
      for (int x = -wide; x <= wide; x++) {
         int ax = Math.abs(x);
         c.set(x, y - 1, z, ax <= 2 ? Sculpt.RED : ax == 3 ? Sculpt.BRASS : Sculpt.DTILE);
      }
   }

   /**
    * One bay of the ward in blocks: floor, arcade, doors, the walk behind it, the shelf of the upper tier, the vault.
    * {@code sides} 0 for both, else one of them alone. Beds are cover: unseen walls stand where they are drawn.
    */
   public static void bay(FloorCanvas c, int y, int lo, int sides) {
      for (int z = lo; z < lo + BAY; z++) {
         int k = z - lo;
         floor(c, y, z, 13);
         if (k == 0 || k == 11) {
            for (int x = 4; x <= 13; x++) {
               c.set(x, y - 1, z, Sculpt.PALE);
               c.set(-x, y - 1, z, Sculpt.PALE);
            }
         }
         for (int side = -1; side <= 1; side += 2) {
            if (sides == 0 || sides == side) {
               slice(c, y, z, k, side);
            }
         }
      }
      vault(c, y, lo);
      for (int side = -1; side <= 1; side += 2) {
         if (sides != 0 && sides != side) {
            continue;
         }
         // what never goes out: by the beds, over the door, in the walk
         for (int k : new int[] {1, 10}) {
            c.set(side * 10, y, lo + k, light(11));
         }
         c.set(side * 13, y + 3, lo + 5, light(12));
         c.set(side * 8, y, lo + 5, light(9));
         c.set(side * 8, y, lo + 6, light(9));
         for (int k = 2; k < 12; k += 6) {
            c.set(side * 18, y + 6, lo + k, side < 0 ? Blocks.LANTERN.defaultBlockState().setValue(net.minecraft.world.level.block.LanternBlock.HANGING, true)
               : Blocks.SOUL_LANTERN.defaultBlockState().setValue(net.minecraft.world.level.block.LanternBlock.HANGING, true));
            c.set(side * (k == 2 ? 20 : 17), y + 1, lo + k + 3, light(12));
            c.set(side * (k == 2 ? 17 : 20), y + 1, lo + k - 1, light(12));
         }
         c.set(side * 16, y + 13, lo + 5, light(8));
      }
      for (int k = 0; k < 12; k += 3) {
         c.set(3, y, lo + k, light(10));
         c.set(-3, y, lo + k, light(10));
      }
   }

   private static void slice(FloorCanvas c, int y, int z, int k, int s) {
      boolean pier = k == 0 || k == 11, door = k == 5 || k == 6;
      BlockState post = Blocks.STRIPPED_DARK_OAK_LOG.defaultBlockState(), beam = post.setValue(RotatedPillarBlock.AXIS, net.minecraft.core.Direction.Axis.Z);
      for (int x = 14; x <= 15; x++) {
         c.set(s * x, y - 1, z, Sculpt.PALE);
         for (int h = 0; h <= 17; h++) {
            if (door && h < 4) {
               continue;
            }
            boolean arch = h >= 9 && h <= 14 && k >= 1 && k <= 10 && !(h == 14 && (k < 3 || k > 8)) && !(h == 13 && (k < 2 || k > 9));
            if (arch) {
               continue;
            }
            if (h == 8 || h == 17) {
               c.set(s * x, y + h, z, Sculpt.OLDBRASS);
            } else if (pier) {
               c.set(s * x, y + h, z, h == 7 || h == 15 ? Blocks.CHISELED_TUFF_BRICKS.defaultBlockState() : Blocks.POLISHED_TUFF.defaultBlockState());
            } else if (h < 5) {
               boolean frame = k == 1 || k == 4 || k == 7 || k == 10;
               c.set(s * x, y + h, z, h == 4 ? beam : frame ? post : Blocks.DARK_OAK_PLANKS.defaultBlockState());
            } else {
               c.set(s * x, y + h, z, Sculpt.TUFF);
            }
         }
      }
      if (pier) {
         // half columns before the piers, up into the ribs
         for (int h = 0; h <= 19; h++) {
            c.set(s * 13, y + h, z, h == 0 || h == 16 ? Blocks.CHISELED_TUFF_BRICKS : Blocks.POLISHED_TUFF);
         }
      } else if (k == 2 || k == 3 || k == 8 || k == 9) {
         for (int x = 10; x <= 12; x++) {
            c.set(s * x, y, z, Sculpt.WALL);
         }
      }
      // the back walk: linen store's boards in the west, the sluice's stone and gutter in the east
      for (int x = 16; x <= 21; x++) {
         if (s > 0 && x == 21) {
            c.set(x, y - 1, z, Blocks.WAXED_WEATHERED_CUT_COPPER);
         } else {
            c.set(s * x, y - 1, z, s > 0 ? Sculpt.TUFF : x == 16 || x == 21 ? Sculpt.OAK : Sculpt.SPRUCE);
         }
         c.set(s * x, y + 7, z, pier ? Sculpt.PALE : s < 0 ? Sculpt.OAK : Sculpt.DEEP);
         c.set(s * x, y + 8, z, x < 20 ? Sculpt.OAK : Sculpt.DEEP);
         c.set(s * x, y + 16, z, Sculpt.DEEP);
      }
      if (pier) {
         c.set(s * 21, y + 6, z, Sculpt.PALE);
         c.set(s * 16, y + 6, z, Sculpt.PALE);
      }
      for (int h = 0; h < 7; h++) {
         c.set(s * 22, y + h, z, pier ? Sculpt.PALE : h == 3 ? Sculpt.OLDBRASS : h < 3 ? s < 0 ? Sculpt.OAK : Sculpt.BLACK : Sculpt.DEEP);
      }
      for (int h = 9; h < 16; h++) {
         c.set(s * 20, y + h, z, h == 14 ? Sculpt.OLDBRASS : Sculpt.BLACK);
      }
   }

   // ---------------------------------------------------------------- shapes, counted in blocks from the middle

   private static double turn(int side) {
      return side * -90.0;
   }

   /**
    * The still parts of a cubicle: bed, locker, plate with its number, night light, rail and the two side curtains.
    * {@code fine} is the bone for what need not be seen from afar, both bones made before.
    */
   public static void cubicle(SculptProps s, double z, int side, int number, boolean red, boolean king, String bone, String fine) {
      Sculpt.Mat cloth = king ? KING : LIT;
      s.at(side * FRONT, 0, z, turn(side), 1);
      s.bone(bone, "root", null);
      rail(s, 32, 96);
      for (int e = -1; e <= 1; e += 2) {
         for (int i = 0; i < 11; i++) {
            double at = -10 - i * 8, out = (i & 1) * 1.7 - .8;
            s.bar(v(e * (32 + out * .5), 46.6, at), v(e * (32 + out), 5.8 + 1.2 * Sculpt.hash(i, number, e + 5), at + .7), v(0, 0, 1), 8.8, 1.1 + (i & 1) * .3, cloth);
         }
         s.box(e * 32 - 1.7, 5.2, -95, e * 32 + 1.7, 7.4, -5, HEM);
         shadeOnSide(s, e, number);
      }
      double[] bed = s.w(v(0, 0, -64));
      s.bed(bed[0], bed[1], bed[2], turn(side), red);
      s.at(side * FRONT, 0, z, turn(side), 1);
      // locker: body, top, door, knob, feet
      s.box(16, 1.5, -95, 27, 13.2, -84, Sculpt.SPRUCE);
      s.box(15.3, 13.2, -95.4, 27.7, 14.5, -83.2, Sculpt.OAK);
      nightLight(s, side > 0 ? -14 : 14, -40);
      s.bone(fine, "root", null);
      for (int i = 0; i < 9; i++) {
         s.limb(v(-28 + i * 7, 45.6, 0), v(-28 + i * 7, 49.4, 0), .7, Sculpt.OLDBRASS);
      }
      for (int e = -1; e <= 1; e += 2) {
         for (int i = 0; i < 11; i++) {
            s.limb(v(e * 32, 45.6, -10 - i * 8), v(e * 32, 49.4, -10 - i * 8), .7, Sculpt.OLDBRASS);
         }
      }
      s.box(17, 3, -84, 26, 12, -83.4, Sculpt.OAK);
      s.box(21, 7, -83.4, 22, 8, -82.6, Sculpt.BRASS);
      for (int i = 0; i < 4; i++) {
         s.box(16.4 + (i & 1) * 8.6, 0, -94.4 + (i >> 1) * 8.6, 18 + (i & 1) * 8.6, 1.5, -92.8 + (i >> 1) * 8.6, Sculpt.OAK);
      }
      dressing(s, number);
      // the plate
      s.box(-4, 32, -96, 4, 37, -95.2, Sculpt.OLDBRASS);
      s.box(-3.4, 32.6, -95.2, 3.4, 36.4, -94.8, Sculpt.BRASS);
      digits(s, number, 0, 34.5, -94.8, 2.6, INK);
   }

   /** The curtain's rail, a U of brass tube with round corners, and its two hangers; {@code half} and {@code deep} in units. */
   public static void rail(SculptProps s, double half, double deep) {
      for (int e = -1; e <= 1; e += 2) {
         s.limb(v(e * half, 48, -deep), v(e * half, 48, -7), 1.6, Sculpt.BRASS);
         s.limb(v(e * half, 48.05, -8), v(e * (half - 2.4), 48.05, -2.2), 1.55, Sculpt.BRASS);
         s.limb(v(e * (half - 2.2), 48.1, -2.4), v(e * (half - 8), 48.1, 0), 1.5, Sculpt.BRASS);
         s.limb(v(e * (half - 2.4), 48.4, -2.4), v(e * (half - 2.4), 80, -deep), .95, Sculpt.OLDBRASS);
         s.box(e * (half - 2.4) - 1.6, 77.5, -deep, e * (half - 2.4) + 1.6, 82.5, -deep + 1.4, Sculpt.BRASS);
         s.box(e * half - 1.7, 46.2, -deep, e * half + 1.7, 49.8, -deep + 1.2, Sculpt.BRASS);
      }
      s.limb(v(-half + 7, 48, 0), v(half - 7, 48, 0), 1.6, Sculpt.BRASS);
   }

   /**
    * The two front halves of a cubicle's curtain at the place counted from now ({@code at}: z to the aisle), as the bones
    * {@code name + "l"} and {@code "r"}, each hung from its own corner.
    */
   public static void front(SculptProps s, String name, String parent, boolean king, int seed) {
      for (int e = -1; e <= 1; e += 2) {
         s.bone(name + (e < 0 ? "l" : "r"), parent, v(e * 31, 47, 0));
         for (int i = 0; i < 4; i++) {
            double x = e * (4.3 + i * 8), out = (i & 1) * 1.8 - .9;
            s.bar(v(x, 46.8, out * .5), v(x + .8 * (Sculpt.hash(i, seed, 3) - .5), 5.7 + 1.1 * Sculpt.hash(i, seed, 9), out), v(1, 0, 0), 9, 1.1 + (i & 1) * .3, king ? KING : LIT);
         }
         s.box(Math.min(e * .4, e * 32), 5.1, -1.8, Math.max(e * .4, e * 32), 7.3, 1.8, HEM);
      }
   }

   /** What stands on a locker: no two neighbours alike. */
   private static void dressing(SculptProps s, int number) {
      switch (number % 6) {
         case 0 -> {
            // dry flowers in a jug
            s.disc(v(21, 17, -89), v(0, 1, 0), 2, 5, 4, CHINA);
            for (int i = 0; i < 5; i++) {
               double a = i * 1.3, r = 2.5 + (i & 1);
               s.limb(v(21, 19, -89), v(21 + Math.cos(a) * r, 25 + (i & 1) * 2, -89 + Math.sin(a) * r), .35, Sculpt.LEATHER);
               s.box(21 + Math.cos(a) * r - .8, 24.4 + (i & 1) * 2, -89.8 + Math.sin(a) * r, 21 + Math.cos(a) * r + .8, 26 + (i & 1) * 2, -88.2 + Math.sin(a) * r, i % 2 == 0 ? Sculpt.ROYAL : Sculpt.BONE);
            }
         }
         case 1 -> {
            s.disc(v(19, 16.5, -90), v(0, 1, 0), 1.2, 4, 4, Sculpt.GLASSB);
            s.disc(v(19, 19, -90), v(0, 1, 0), .6, 1.4, 3, Sculpt.OLDBRASS);
            s.box(22, 14.5, -91, 26, 15.6, -86, Sculpt.ROYAL);
         }
         case 2 -> {
            s.disc(v(22, 15, -89), v(0, 1, 0), 3.4, 1, 6, CHINA);
            s.limb(v(20, 15.8, -88), v(25, 16.6, -91), .5, Sculpt.STEEL);
         }
         case 3 -> {
            s.box(18, 14.5, -92, 25, 15.7, -87, Sculpt.LINEN);
            s.box(18.4, 15.7, -91.6, 24.4, 16.8, -87.6, Sculpt.BANDAGE);
         }
         case 4 -> {
            s.limb(v(19, 14.5, -91), v(19.4, 20, -91), 1.1, Sculpt.BONE);
            s.disc(v(19, 14.8, -91), v(0, 1, 0), 2.2, .6, 5, Sculpt.OLDBRASS);
         }
         default -> s.disc(v(24, 16, -91), v(0, 1, 0), 1.5, 3, 5, Sculpt.STEEL);
      }
   }

   private static void nightLight(SculptProps s, double x, double z) {
      s.disc(v(x, .7, z), v(0, 1, 0), 2.4, 1.2, 5, Sculpt.BRASS);
      s.disc(v(x, 2.3, z), v(0, 1, 0), 1.5, 2.4, 4, Sculpt.AMBER);
      s.ring(v(x, 3.6, z), v(0, 1, 0), 1.7, .4, .5, 8, Sculpt.OLDBRASS, 0);
   }

   /** A dome of amber glass set in the border, at a place in blocks. */
   public static void floorLight(SculptProps s, double x, double y, double z) {
      s.at(x, y, z, 0, 1);
      s.disc(v(0, .3, 0), v(0, 1, 0), 4.6, .8, 4, Sculpt.OLDBRASS);
      s.disc(v(0, .8, 0), v(0, 1, 0), 3.2, 1.4, 4, Sculpt.AMBER);
   }

   /** The night light throws the bed and whoever lies in it on the side curtains too. */
   private static void shadeOnSide(SculptProps s, int e, int number) {
      double x = e * 34.4;
      s.box(x - .2, 8, -81, x + .2, 12.6, -46, SHADE);
      s.box(x - .24, 12, -80, x + .24, 15.4 + Sculpt.hash(number, e + 2, 1), -71, SHADE);
   }

   /** The ward lamp, hung from the crown over a place on the runner, as one bone that swings from its top. */
   public static void wardLamp(SculptProps s, String bone, double x, double z) {
      s.at(x, 0, z, 0, 1);
      s.bone(bone, "root", v(0, CROWN * 16, 0));
      for (double h = 152; h < CROWN * 16 - 4; h += 8.6) {
         boolean odd = (int)((h - 152) / 8.6 + .5) % 2 == 1;
         double w = 1.7;
         for (int e = -1; e <= 1; e += 2) {
            s.box(odd ? -.35 : e * w - .4, h, odd ? e * w - .4 : -.35, odd ? .35 : e * w + .4, h + 9.4, odd ? e * w + .4 : .35, Sculpt.OLDBRASS);
         }
      }
      s.disc(v(0, 150, 0), v(0, 1, 0), 3.4, 5, 6, Sculpt.BRASS);
      s.ring(v(0, 147, 0), v(0, 1, 0), 5.4, 1.2, 1.4, 10, Sculpt.BRASS, 0);
      for (int i = 0; i < 4; i++) {
         double a = Math.PI * (i + .5) / 2;
         s.limb(v(Math.cos(a) * 3, 151, Math.sin(a) * 3), v(Math.cos(a) * 13, 139.4, Math.sin(a) * 13), .8, Sculpt.BRASS);
      }
      for (int i = 0; i < 16; i++) {
         double a = Math.PI * 2 * i / 16, c = Math.cos(a), q = Math.sin(a);
         double[] across = v(-q, 0, c);
         s.bar(v(c * 5, 146, q * 5), v(c * 13, 141.6, q * 13), across, 5.3, 1, (i & 1) == 0 ? Sculpt.BRASS : Sculpt.OLDBRASS);
         s.bar(v(c * 12.4, 142, q * 12.4), v(c * 20.6, 134.6, q * 20.6), across, 8.3, 1, (i & 1) == 0 ? Sculpt.OLDBRASS : Sculpt.BRASS);
         s.bar(v(c * 11.6, 140.8, q * 11.6), v(c * 19.7, 133.9, q * 19.7), across, 8, .5, ENAMEL);
      }
      s.ring(v(0, 134.4, 0), v(0, 1, 0), 20.8, 1.1, 1.3, 24, Sculpt.BRASS, 0);
      s.disc(v(0, 139.6, 0), v(0, 1, 0), 4.2, 3, 6, Sculpt.OLDBRASS);
      s.disc(v(0, 136, 0), v(0, 1, 0), 6.4, 5, 7, Sculpt.LAMP);
      s.disc(v(0, 131.5, 0), v(0, 1, 0), 8.8, 5.6, 8, Sculpt.LAMP);
      s.disc(v(0, 127, 0), v(0, 1, 0), 6, 4, 7, Sculpt.LAMP);
      s.disc(v(0, 123.8, 0), v(0, 1, 0), 1.6, 2.6, 5, Sculpt.BRASS);
   }

   // ---------------------------------------------------------------- shadows on the cloth

   /**
    * Someone in bed, as the cloth shows them: flat, just before the curtain counted from now. Bones: {@code name} (all),
    * {@code name + "t"} the trunk, which sits up round the hip, {@code "h"} the head, {@code "e"} its two holes of light,
    * {@code "a"} the arm. Lying as made.
    */
   public static void lying(SculptProps s, String name, String parent) {
      double z = 2.9;
      s.bone(name, parent, v(4, 15, z));
      s.box(-24, 9.4, z - .2, 24, 12.2, z + .2, SHADE);
      s.box(-24.6, 5.8, z - .18, -22.6, 19, z + .18, SHADE);
      s.box(23, 5.8, z - .18, 24.6, 16, z + .18, SHADE);
      s.bar(v(3, 14.5, z), v(12.5, 17.8, z), v(0, 0, 1), .46, 5.4, SHADE);
      s.bar(v(11.5, 17.6, z), v(20, 13.4, z), v(0, 0, 1), .5, 4.2, SHADE);
      s.bar(v(19.5, 13, z), v(21.6, 17.6, z), v(0, 0, 1), .44, 2.4, SHADE);
      s.bone(name + "t", name, v(4, 14.6, z));
      s.bar(v(5, 14.6, z), v(-5, 15.6, z), v(0, 0, 1), .54, 6, SHADE);
      s.bar(v(-4, 15.6, z), v(-11.5, 15.8, z), v(0, 0, 1), .58, 7.4, SHADE);
      s.bar(v(-10.5, 15.4, z), v(-14.5, 15.6, z), v(0, 0, 1), .5, 3, SHADE);
      s.bone(name + "a", name + "t", v(-10, 17, z));
      s.bar(v(-10.4, 17.4, z), v(-2.6, 19, z), v(0, 0, 1), .62, 2.2, SHADE);
      s.bar(v(-3, 19, z), v(4.6, 17.2, z), v(0, 0, 1), .66, 1.8, SHADE);
      for (int i = 0; i < 4; i++) {
         s.bar(v(4.2, 17.8 - i * .5, z), v(8 - (i & 1), 18.6 - i * 1.3, z), v(0, 0, 1), .6 + i * .02, .7, SHADE);
      }
      s.bone(name + "h", name + "t", v(-14, 15.6, z));
      s.bar(v(-13.6, 15.8, z), v(-20.4, 16.2, z), v(0, 0, 1), .7, 6.6, SHADE);
      s.bar(v(-15, 17.8, z), v(-19, 18.6, z), v(0, 0, 1), .64, 4.6, SHADE);
      s.bar(v(-16.4, 20.4, z), v(-17.6, 21.4, z), v(0, 0, 1), .74, 1.6, SHADE);
      s.bone(name + "e", name + "h", v(-17, 17, z));
      s.box(-18.4, 17.8, z + .3, -17.3, 18.8, z + .5, GAZE);
      s.box(-18.4, 14.6, z + .3, -17.3, 15.6, z + .5, GAZE);
   }

   /** Someone standing behind the cloth: {@code name}, its head {@code "h"} and its eyes {@code "e"}. Feet on the floor. */
   public static void standing(SculptProps s, String name, String parent, int seed) {
      double z = 2.9, tall = 1.9 * (Sculpt.hash(seed, 4, 4) - .5);
      s.bone(name, parent, v(0, 6, z));
      for (int e = -1; e <= 1; e += 2) {
         s.bar(v(e * 1.8, 20, z), v(e * 2.4, 6, z), v(0, 0, 1), .4 + e * .03, 2.6, SHADE);
         s.bar(v(e * 4.6, 32 + tall, z), v(e * (6.4 + (seed + e & 1)), 21, z), v(0, 0, 1), .5 + e * .03, 1.9, SHADE);
         s.bar(v(e * (6.4 + (seed + e & 1)), 21.6, z), v(e * 5.4, 12, z), v(0, 0, 1), .56 + e * .03, 1.6, SHADE);
         for (int i = 0; i < 3; i++) {
            s.bar(v(e * 5.4, 12.6, z), v(e * (4.4 + i * 1.1), 8.6 - (i & 1), z), v(0, 0, 1), .5 + i * .04, .6, SHADE);
         }
      }
      s.bar(v(0, 18.6, z), v(.4, 33.6 + tall, z), v(1, 0, 0), 7.4, .62, SHADE);
      s.bar(v(.3, 28, z), v(.3, 33.8 + tall, z), v(1, 0, 0), 10.6, .54, SHADE);
      s.bone(name + "h", name, v(.4, 33.6 + tall, z));
      s.bar(v(.3, 33 + tall, z), v(.4, 36.4 + tall, z), v(1, 0, 0), 2.6, .5, SHADE);
      s.bar(v(.4, 35.6 + tall, z), v(.5, 42.6 + tall, z), v(1, 0, 0), 5.8, .7, SHADE);
      s.bar(v(.4, 37 + tall, z), v(.5, 41.4 + tall, z), v(1, 0, 0), 7, .64, SHADE);
      s.bone(name + "e", name + "h", v(.4, 39 + tall, z));
      s.box(-1.9, 38.8 + tall, z + .4, -.7, 40 + tall, z + .6, GAZE);
      s.box(1.5, 38.8 + tall, z + .4, 2.7, 40 + tall, z + .6, GAZE);
   }

   // ---------------------------------------------------------------- numbers

   private static final int[] SEGMENTS = {0b1110111, 0b0100100, 0b1011101, 0b1101101, 0b0101110, 0b1101011, 0b1111011, 0b0100101, 0b1111111, 0b1101111};

   /** A number in strokes, its middle here, facing +z, this high, in the units counted in now. */
   public static void digits(SculptProps s, int number, double x, double y, double z, double high, Sculpt.Mat m) {
      String text = Integer.toString(number);
      double w = high * .5, t = high * .14, step = w * 1.5, from = x - step * (text.length() - 1) / 2;
      for (int i = 0; i < text.length(); i++) {
         int on = SEGMENTS[text.charAt(i) - '0'];
         double cx = from + i * step;
         for (int k = 0; k < 7; k++) {
            if ((on & 1 << k) == 0) {
               continue;
            }
            // top, upper left, upper right, middle, lower left, lower right, bottom
            boolean flat = k == 0 || k == 3 || k == 6;
            double ax = flat ? cx : cx + (k == 1 || k == 4 ? -w / 2 : w / 2), ay = k == 0 ? y + high / 2 : k == 3 ? y : k == 6 ? y - high / 2 : k < 3 ? y + high / 4 : y - high / 4;
            double hx = flat ? w / 2 : t / 2, hy = flat ? t / 2 : high / 4 - t / 4;
            s.box(ax - hx, ay - hy, z, ax + hx, ay + hy, z + high * (flat ? .11 : .09), m);
         }
      }
   }
}
