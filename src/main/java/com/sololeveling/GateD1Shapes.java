package com.sololeveling;

import static com.sololeveling.Sculpt.mat;
import static com.sololeveling.Sculpt.v;

import com.sololeveling.GateD1Bodies.Clay;
import com.sololeveling.Sculpt.Mat;
import java.util.ArrayList;
import java.util.List;

/** Everything carved in the Kiln Village (docs/gates/d1-kiln-village.md, section 5). Bodies are in {@link GateD1Bodies}. */
final class GateD1Shapes {
   static final List<String> NAMES;

   static {
      List<String> all = new ArrayList<>(List.of("potter_china", "hall", "crowd0", "crowd1", "damper", "flame", "greatflame", "thumb", "plug", "rain", "wetbowl", "sitter"));
      for (String body : List.of("neighbour", "crock", "carrier", "likeness", "potter")) {
         all.add(body);
         all.add(body + "_dry");
         all.add(body + "_fired");
      }
      NAMES = List.copyOf(all);
   }

   static final Mat RAIN = mat(Sculpt.PANE, .35, 0, 0x9fb4c8, 0x8aa2ba, 0xb4c6d6), MUDDY = mat(Sculpt.CLOTH, 0, .9, 0x4c4038, 0x43382f, 0x564a40), HEAP = mat(Sculpt.CLOTH, 0, .5, 0x5c4c40, 0x514238, 0x68574a),
      SACK = mat(Sculpt.CLOTH, 0, 0, 0x9c8a68, 0x8e7d5c, 0xaa9876), TILEM = mat(Sculpt.TILE, 0, .2, 0xa65a3a, 0x984f32, 0xb46a48);

   private GateD1Shapes() {
   }

   static void carve(String name, SculptProps s) {
      Clay clay = GateD1Bodies.clay(name);
      String body = name.indexOf('_') < 0 ? name : name.substring(0, name.indexOf('_'));
      switch (body) {
         case "neighbour" -> GateD1Bodies.neighbour(s, clay, false);
         case "crock" -> GateD1Bodies.crock(s, clay);
         case "carrier" -> GateD1Bodies.carrier(s, clay);
         case "likeness" -> GateD1Bodies.likeness(s, clay);
         case "potter" -> GateD1Bodies.potter(s, clay);
         case "sitter" -> sitter(s);
         case "hall" -> {
            hall(s, 0);
            hall(s, 1);
         }
         case "crowd0" -> crowd(s, 0);
         case "crowd1" -> crowd(s, 1);
         case "damper" -> damper(s);
         case "flame" -> flame(s, 3, 3);
         case "greatflame" -> flame(s, 5, 5);
         case "thumb" -> thumb(s);
         case "plug" -> plug(s);
         case "rain" -> rain(s);
         case "wetbowl" -> wetbowl(s);
         default -> {
         }
      }
   }

   // ---------------------------------------------------------------- people

   /** The one who does not turn: at the table with an empty bowl held out. Bones as a neighbour, and bowl. */
   private static void sitter(SculptProps s) {
      GateD1Bodies.neighbour(s, GateD1Bodies.WET, true);
      s.bone("bowl", "root", v(0, 17, 12));
      GateD1Bodies.turned(s, 0, 12, new double[][] {{1.6, 15.6}, {3.8, 17.6}, {4.2, 19.4}}, 8, .8, GateD1Bodies.JUG, GateD1Bodies.FIRED.b());
      s.disc(v(0, 15.9, 12), v(0, 1, 0), 2, .7, 4, GateD1Bodies.FIRED.b());
   }

   /** Everyone on the steps: bones p0.. (whole) and h0.. (heads), in the order of {@link GateD1Place#crowd}. */
   private static void crowd(SculptProps s, int arrangement) {
      int i = 0;
      double cz = GateD1Place.CZ;
      for (GateD1Place.Waiter w : GateD1Place.of(arrangement).crowd()) {
         Clay c = w.baked() ? GateD1Bodies.FIRED : Sculpt.hash(i, 7, 7) < .2 ? GateD1Bodies.DRY : GateD1Bodies.WET;
         s.at(w.x(), w.y(), w.z() - cz, w.yaw(), w.tall());
         double lean = (Sculpt.hash(i, 2, 1) - .5) * 3, arms = 3 * Sculpt.hash(i, 4, 1);
         boolean child = Sculpt.hash(i, 9, 1) < .16;
         if (child) {
            s.at(w.x(), w.y(), w.z() - cz, w.yaw(), w.tall() * .68);
         }
         s.bone("p" + i, "root", v(0, 0, 0));
         s.bar(v(0, 0, 0), v(lean * .3, 13, 0), v(1, 0, 0), 9, 6.4, c.b());
         s.box(-5.6, 0, -4, 5.6, 1.6, 5, c.b());
         s.bar(v(lean * .3, 12, 0), v(lean, 24, .4), v(1, 0, 0), 10.4, 6, c.a());
         if (i % 3 == 0) {
            s.bar(v(lean * .4, 20, 3.4), v(lean * .3, 4, 4), v(1, 0, 0), 7.6, .8, GateD1Bodies.LINEN);
         } else if (i % 3 == 1) {
            s.bar(v(lean - 1, 26.4, 0), v(lean - 6.6, 18, 0), v(0, 0, 1), 8, 1, GateD1Bodies.LEATHER);
            s.bar(v(lean + 1, 26.4, 0), v(lean + 6.6, 18, 0), v(0, 0, 1), 8, 1, GateD1Bodies.LEATHER);
         }
         for (int k = -1; k <= 1; k += 2) {
            s.limb(v(lean + k * 5.8, 23.6, 0), v(lean + k * 6.6, 10 + arms, 1.8), 3.6, c.a());
            s.box(lean + k * 6.6 - 1.9, 6.6 + arms, .4, lean + k * 6.6 + 1.9, 10.6 + arms, 4, c.b());
         }
         s.bone("h" + i, "p" + i, v(lean, 25, .4));
         s.limb(v(lean, 23.6, .2), v(lean, 27, .6), 3.4, c.b());
         s.box(lean - 3.5, 26.4, -3, lean + 3.5, 34, 3.6, c.a());
         for (int k = -1; k <= 1; k += 2) {
            s.box(lean + k * 1.7 - 1, 29.4, 3.4, lean + k * 1.7 + 1, 31.8, 3.9, GateD1Bodies.INK);
         }
         if (c.fired()) {
            s.bone("p" + i, "root", null);
            s.limb(v(lean - 2, 23, 3.7), v(lean + 1.4, 17, 3.7), .7, c.on());
            s.limb(v(lean + 1.4, 17, 3.7), v(lean - .6, 12.6, 3.7), .7, c.on());
         } else if (c.wet()) {
            s.box(lean - 2.4, 33.8, -1.6, lean + 1, 34.6, 1.6, c.on());
         }
         i++;
      }
      s.at(0, 0, 0, 0, 1);
   }

   // ---------------------------------------------------------------- the kilns

   /** The iron lever beside a mouth. Bones: lever, glow. */
   private static void damper(SculptProps s) {
      s.box(-3, 0, -3, 3, 2, 3, GateD1Bodies.SOOT);
      s.box(-2, 2, -2, 2, 17, 2, GateD1Bodies.KBRICK);
      s.box(-3.4, 14, -2.6, 3.4, 20, 2.6, GateD1Bodies.OLDIRON);
      s.ring(v(0, 17, 2.8), v(0, 0, 1), 2.6, .8, 1, 8, GateD1Bodies.OLDIRON, 0);
      s.limb(v(0, 17, -2), v(0, 17, -11), 1.6, GateD1Bodies.OLDIRON);
      s.box(-2.4, 14.6, -13, 2.4, 19.4, -10.4, GateD1Bodies.OLDIRON);
      s.bone("lever", "root", v(0, 17, 3.4));
      s.limb(v(0, 17, 3.6), v(0, 32, 5.6), 1.8, GateD1Bodies.OLDIRON);
      s.disc(v(0, 17, 3.6), v(0, 0, 1), 2, 1.6, 5, GateD1Bodies.OLDIRON);
      s.limb(v(0, 29, 5.2), v(0, 37, 6.2), 3, GateD1Bodies.DARKW);
      s.ring(v(0, 33, 5.7), v(0, 1, 0), 1.9, .8, 1.4, 7, GateD1Bodies.GLAZE, 0);
      s.bone("glow", "root", v(0, 17, 3));
      s.box(-1.2, 8, 1.8, 1.2, 12.6, 2.4, GateD1Bodies.HEAT);
   }

   /** The fire in a mouth: tongues t0.. on a bed. Its middle at the foot of the bars, looking to +z. */
   private static void flame(SculptProps s, double wide, double high) {
      s.at(0, 0, 0, 0, 1);
      int many = (int)(wide * 2 + 1);
      s.bone("bed", "root", v(0, 0, 0));
      for (int i = 0; i < many * 2; i++) {
         double x = (Sculpt.hash(i, 1, 9) - .5) * wide * 15, z = -4 - Sculpt.hash(i, 2, 9) * 9;
         s.box(x - 2.4, 0, z - 2, x + 2.4, 2 + 2.4 * Sculpt.hash(i, 3, 9), z + 2, i % 3 == 0 ? GateD1Bodies.SOOT : GateD1Bodies.HEAT);
      }
      for (int i = 0; i < many; i++) {
         double x = (i - (many - 1) / 2.0) * wide * 15 / many, h = high * 16 * (.45 + .35 * Sculpt.hash(i, 4, 9)), z = -5 - 3 * (i & 1);
         s.bone("t" + i, "root", v(x, 1, z));
         s.shard(v(x, 1, z), v(x + 2 * (Sculpt.hash(i, 5, 9) - .5), h, z + 1), 5.4, GateD1Bodies.HEAT);
         s.shard(v(x + 1.6, 1, z + 1.4), v(x + 2.4, h * .55, z + 2), 3, GateD1Bodies.EMBER);
      }
   }

   // ---------------------------------------------------------------- the Potter's work

   /** The Potter's own thumb, as big as a door, pointing down: its tip at y 0. */
   private static void thumb(SculptProps s) {
      Clay c = GateD1Bodies.WET;
      s.bone("thumb", "root", v(0, 0, 0));
      s.limb(v(0, 2, 0), v(0, 30, -4), 24, c.a());
      s.box(-10, 0, -9, 10, 5, 10, c.a());
      s.box(-13, 6, -11, 13, 24, 9, c.a());
      s.limb(v(0, 28, -4), v(0, 56, -12), 22, c.a());
      s.bar(v(0, 30, 7), v(0, 34, 7), v(1, 0, 0), 24, 5, c.b());
      s.limb(v(0, 54, -11), v(0, 76, -26), 26, c.b());
      // the nail, and the lines of the skin pressed into it
      s.bar(v(0, 4, 11.5), v(0, 22, 11.8), v(1, 0, 0), 15, 2, c.on());
      s.bar(v(0, 21, 12), v(0, 24, 12), v(1, 0, 0), 17, 3, c.b());
      for (int i = 0; i < 6; i++) {
         s.ring(v(0, -.2, 0), v(0, 1, 0), 2 + i * 1.6, .7, .6, 8 + i, c.b(), .12);
      }
      GateD1Bodies.drops(s, v(-10, 52, -6), v(10, 52, -6), 6, 2.4, 18, 5, c.a());
      GateD1Bodies.drops(s, v(-13, 74, -20), v(13, 74, -20), 5, 3, 26, 6, c.a());
   }

   /** What stops up the Yard Gate: over its blocks, hands and faces in the wet. Bones: skin, h0 to h7. */
   private static void plug(SculptProps s) {
      Clay c = GateD1Bodies.WET;
      s.bone("skin", "root", v(0, 0, 0));
      for (int i = 0; i < 26; i++) {
         double x = (Sculpt.hash(i, 1, 41) - .5) * 104, y = 6 + Sculpt.hash(i, 2, 41) * 76;
         s.disc(v(x, y, 24.4), v(.1 * (Sculpt.hash(i, 3, 41) - .5), .1, 1), 6 + 6 * Sculpt.hash(i, 4, 41), 2.6, 6, i % 3 == 0 ? c.b() : c.a());
      }
      GateD1Bodies.drops(s, v(-52, 82, 25), v(52, 82, 25), 14, 2.4, 22, 42, c.a());
      GateD1Bodies.drops(s, v(-48, 56, 26), v(50, 52, 26), 9, 1.8, 16, 43, c.on());
      double[][] at = {{-38, 50}, {-20, 66}, {-4, 38}, {16, 60}, {34, 44}, {44, 70}, {-46, 26}, {22, 24}};
      for (int i = 0; i < at.length; i++) {
         double x = at[i][0], y = at[i][1], t = (Sculpt.hash(i, 5, 41) - .5) * 5;
         s.bone("h" + i, "skin", v(x, y, 24));
         if (i % 3 == 2) {
            s.box(x - 4, y - 5, 23, x + 4, y + 5, 29, c.a());
            for (int k = -1; k <= 1; k += 2) {
               s.box(x + k * 2 - 1.2, y, 28.6, x + k * 2 + 1.2, y + 2.8, 29.4, GateD1Bodies.INK);
            }
         } else {
            s.limb(v(x, y, 23), v(x + t, y + 3, 32), 4.6, c.a());
            s.box(x + t - 3, y, 31, x + t + 3, y + 7, 34, c.b());
            for (int f = 0; f < 4; f++) {
               s.limb(v(x + t - 2.2 + f * 1.5, y + 6.6, 32.6), v(x + t - 3 + f * 2, y + 11, 34.4), 1.4, c.a());
            }
         }
      }
   }

   // ---------------------------------------------------------------- the ending

   /** Rain round whoever looks: r0 to r5 are sheets that fall on their own clocks, over 24 blocks. */
   private static void rain(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      for (int k = 0; k < 6; k++) {
         s.bone("r" + k, "root", v(0, 0, 0));
         for (int i = 0; i < 90; i++) {
            double a = Sculpt.hash(i, k, 91) * Math.PI * 2, r = 2 + 24 * Math.sqrt(Sculpt.hash(i, k, 92)), y = Sculpt.hash(i, k, 93) * 14, l = .5 + .6 * Sculpt.hash(i, k, 94);
            s.box(Math.cos(a) * r - .012, y, Math.sin(a) * r - .012, Math.cos(a) * r + .012, y + l, Math.sin(a) * r + .012, RAIN);
         }
      }
   }

   /** The bowl the two thin hands leave on the stone. Bone: water. */
   private static void wetbowl(SculptProps s) {
      s.at(0, 0, 0, 0, 1);
      GateD1Bodies.turned(s, 0, 0, new double[][] {{4, 0}, {11, 5}, {13, 11}, {12.4, 12}}, 12, 1.4, GateD1Bodies.GLAZE, GateD1Bodies.BONEW);
      s.disc(v(0, .8, 0), v(0, 1, 0), 4.6, 1.4, 5, GateD1Bodies.GLAZE);
      s.bone("water", "root", v(0, 2, 0));
      s.disc(v(0, 2, 0), v(0, 1, 0), 10.6, .8, 8, GateD1Bodies.WATER);
   }

   // ---------------------------------------------------------------- what stands about

   /** Fittings of one part of the village share a bone, so each part has its own light: {@code a0_x_z}, the arrangement first. */
   private static void cell(SculptProps s, GateD1Place place, double x, double z) {
      s.bone("a" + place.arrangement + "_" + Math.floorDiv((int)Math.floor(x), 10) + "_" + Math.floorDiv((int)Math.floor(z), 10), "root", v(0, 0, 0));
   }

   /** All that is carved and never moves: arches and hoops of the kilns, ware, the laid wheel, wet places. */
   private static void hall(SculptProps s, int arrangement) {
      GateD1Place place = GateD1Place.of(arrangement);
      for (GateD1Place.Kiln k : place.kilns) {
         double[] t = v(k.to().getStepX(), 0, k.to().getStepZ());
         double turn = Math.toDegrees(Math.atan2(t[0], t[2])), half = k.half() + .5, f = k.r() + 1.62, h = k.mouth();
         s.blocksAt(0, 0, 0, 0);
         s.bone("a" + arrangement + "k" + place.kilns.indexOf(k), "root", v(k.outX(k.r() + 1, 0), 2, k.outZ(k.r() + 1, 0)));
         s.blocksAt(k.x(), 0, k.z(), turn);
         // an arch of brick over the mouth, black with smoke above
         for (int i = 0; i < 11; i++) {
            double a = Math.PI * i / 11, b = Math.PI * (i + 1) / 11, r = half + .35, up = half * .62 / half;
            s.bar(v(Math.cos(a) * r, h - .4 + Math.sin(a) * r * up, f), v(Math.cos(b) * r, h - .4 + Math.sin(b) * r * up, f), v(0, 0, 1), .5, .62, i % 2 == 0 ? GateD1Bodies.KBRICK : GateD1Bodies.SOOT);
         }
         for (int i = 0; i < 5; i++) {
            s.box(-half * (1 - i * .16), h + 1.1 + i * .55, f - .13 - i * .02, half * (1 - i * .16), h + 1.7 + i * .55, f - .02, GateD1Bodies.SOOT);
         }
         for (int e = -1; e <= 1; e += 2) {
            s.box(e * (half + .32) - .3, 0, f - .25, e * (half + .32) + .3, h - .3, f + .22, GateD1Bodies.KBRICK);
            s.box(e * (half + .32) - .42, 0, f - .3, e * (half + .32) + .42, .4, f + .34, GateD1Bodies.SOOT);
         }
         // hoops of iron, each with its bolt
         double[] at = {.17, .33, .5, .68};
         for (int i = 0; i < 4; i++) {
            double y = Math.round(k.h() * at[i]) + .5, r = GateD1Place.bottle((y - .5) / (k.h() - 1)) * k.r() + .9;
            if (y < h + 4 && y > .8 * h - 1) {
               continue;
            }
            s.ring(v(0, y, 0), v(0, 1, 0), r, .16, .34, 24, GateD1Bodies.OLDIRON, 0);
            s.box(r * .7 - .3, y - .35, r * .7 - .3, r * .7 + .3, y + .35, r * .7 + .3, GateD1Bodies.OLDIRON);
         }
         // ash raked out before it
         for (int i = 0; i < 9; i++) {
            double x = (Sculpt.hash(i, k.x(), 5) - .5) * half * 3.4, z = f + .5 + Sculpt.hash(i, k.x(), 6) * 1.6, w = .14 + .2 * Sculpt.hash(i, k.x(), 7);
            s.box(x - w, 0, z - w, x + w, .08 + w * .5, z + w, i % 4 == 0 ? GateD1Bodies.HEAT : GateD1Bodies.SOOT);
         }
         s.blocksAt(0, 0, 0, 0);
      }
      still(s, place);
   }

   private static void still(SculptProps s, GateD1Place place) {
      FloorCanvas c = new FloorCanvas();
      place.build(c);
      // ware: on the ground by the walls, where no block stands
      int pots = 0;
      for (int i = 0; i < 1500 && pots < 64; i++) {
         double x = (Sculpt.hash(i, 1, 200 + place.arrangement) - .5) * 58, z = 32 - Sculpt.hash(i, 2, 200) * 68;
         int bx = (int)Math.round(x), bz = (int)Math.round(z);
         if (GateD1Place.away(bx, bz) > 0 || !c.empty(bx, 0, bz) || c.empty(bx, -1, bz) || place.heat(x, z) != null || Math.abs(x) < 5 && z > 24 || Math.abs(x) < 4 && z < 6 && z > -4) {
            continue;
         }
         boolean wall = false;
         for (int k = 0; k < 4; k++) {
            int dx = k == 0 ? 1 : k == 1 ? -1 : 0, dz = k == 2 ? 1 : k == 3 ? -1 : 0;
            wall |= !c.empty(bx + dx, 0, bz + dz) && !c.empty(bx + dx, 1, bz + dz) && Math.hypot(x + dx * .55 - (bx + dx * .55), z + dz * .55 - (bz + dz * .55)) < .6;
         }
         if (wall) {
            cell(s, place, bx, bz);
            pot(s, bx + (x - bx) * .3, 0, bz + (z - bz) * .3, .5 + .32 * Sculpt.hash(i, 3, 200), i);
            pots++;
         }
      }
      // on the shelves of the racks (top at y 2.5) and on the steps
      for (int x = -29; x <= 29; x++) {
         for (int z = 3; z <= 31; z++) {
            var top = c.exact(x, 2, z);
            if (top != null && top.is(net.minecraft.world.level.block.Blocks.SPRUCE_SLAB) && c.empty(x, 3, z)) {
               cell(s, place, x, z);
               pot(s, x - .22, 2.5, z + .1, .44 + .2 * Sculpt.hash(x, z, 5), x * 31 + z);
               pot(s, x + .26, 2.5, z - .12, .34 + .2 * Sculpt.hash(x, z, 6), x * 17 + z * 3);
            }
         }
      }
      s.blocksAt(0, 0, 0, 0);
      // wet places: a skin of slip on the clay in the ground
      for (int x = -28; x <= 28; x += 1) {
         for (int z = -36; z <= 31; z += 1) {
            var ground = c.exact(x, -1, z);
            if (ground != null && ground.is(net.minecraft.world.level.block.Blocks.CLAY) && c.empty(x, 0, z) && Sculpt.hash(x, 6, z) < .22) {
               cell(s, place, x, z);
               s.disc(v(x, .01, z), v(0, 1, 0), .5 + .4 * Sculpt.hash(x, 7, z), .05, 6, MUDDY);
            }
         }
      }
      // the wheel laid in the middle of the Yard: rings of the lathe, cut in the stone
      cell(s, place, 0, GateD1Place.CZ);
      for (int i = 0; i < 4; i++) {
         s.ring(v(0, .015, GateD1Place.CZ), v(0, 1, 0), 1.3 + i * .85, .1, .05, 26, i == 3 ? GateD1Bodies.OLDIRON : GateD1Bodies.STONEW, 0);
      }
      // boards of names over the doors, and a last pot on each roof's end
      for (GateD1Place.House h : place.houses) {
         double mx = (h.x0() + h.x1()) / 2, mz = (h.z0() + h.z1()) / 2, dx = h.door().getStepX(), dz = h.door().getStepZ();
         double x = dx == 0 ? mx : dx > 0 ? h.x1() + .62 : h.x0() - .62, z = dz == 0 ? mz : dz > 0 ? h.z1() + .62 : h.z0() - .62;
         s.blocksAt(0, 0, 0, 0);
         cell(s, place, x, z);
         s.blocksAt(x, 0, z, Math.toDegrees(Math.atan2(dx, dz)));
         double shift = h.open() ? .5 : 0;
         if (dx != 0) {
            shift = -shift * dx;
         } else {
            shift *= dz;
         }
         s.box(shift - .9, 3.1, -.1, shift + .9, 3.7, .06, GateD1Bodies.DARKW);
         for (int i = 0; i < 3; i++) {
            GateD1Bodies.Clay clay = i == 1 ? GateD1Bodies.FIRED : GateD1Bodies.DRY;
            s.box(shift - .62 + i * .46, 3.2, .04, shift - .3 + i * .46, 3.6, .13, clay.a());
            s.box(shift - .54 + i * .46, 3.4, .1, shift - .48 + i * .46, 3.5, .15, GateD1Bodies.INK);
            s.box(shift - .43 + i * .46, 3.4, .1, shift - .37 + i * .46, 3.5, .15, GateD1Bodies.INK);
         }
         s.blocksAt(0, 0, 0, 0);
      }
   }

   private static void pot(SculptProps s, double x, double y, double z, double size, int seed) {
      s.at(x, y, z, 360 * Sculpt.hash(seed, 8, 8), size);
      int kind = (int)(Sculpt.hash(seed, 2, 9) * 4), colour = (int)(Sculpt.hash(seed, 1, 9) * 6);
      Mat a = colour < 3 ? GateD1Bodies.JUG : colour == 3 ? GateD1Bodies.WET.a() : colour == 4 ? GateD1Bodies.GLAZE : GateD1Bodies.DRY.a();
      Mat b = colour < 3 ? GateD1Bodies.FIRED.b() : colour == 3 ? GateD1Bodies.WET.b() : GateD1Bodies.BONEW;
      double[][] p = switch (kind) {
         case 0 -> new double[][] {{4, 0}, {8.4, 6.4}, {8, 12}, {3.6, 16.8}, {5, 20}};
         case 1 -> new double[][] {{5, 0}, {6.4, 3}, {10, 12}, {8.8, 19}, {6.4, 21}};
         case 2 -> new double[][] {{4, 0}, {9, 4}, {11, 9}, {10.4, 10.4}};
         default -> new double[][] {{5.4, 0}, {6, 10}, {4, 17}, {3, 24}, {4.4, 26}};
      };
      GateD1Bodies.turned(s, 0, 0, p, 6, 1.6, a, b);
      s.disc(v(0, .8, 0), v(0, 1, 0), p[0][0] + .6, 1.6, 4, b);
      s.disc(v(0, p[p.length - 1][1] - 3, 0), v(0, 1, 0), p[p.length - 2][0] * .8, .8, 4, GateD1Bodies.INK);
      if (kind == 0) {
         s.ring(v(8, 12, 0), v(0, 0, 1), 3, 1.2, 1.4, 6, b, 0);
      }
      s.blocksAt(0, 0, 0, 0);
   }
}
