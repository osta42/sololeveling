package com.sololeveling;

import static com.sololeveling.Sculpt.hash;
import static com.sololeveling.Sculpt.mat;
import static com.sololeveling.Sculpt.v;

import com.sololeveling.Sculpt.Mat;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;

/** What is carved in the Foundling Moon: its ropes, the moon that flies, what falls off it, its light, and what drifts. Who lives there is in {@link GateB5Bodies}. */
final class GateB5Shapes {
   static final Mat SKIN = mat(Sculpt.ROCK, .30, .05, 0xdfe2e0, 0xd2d6d6, 0xeaecea), DUSTY = mat(Sculpt.ROCK, .34, .05, 0xf2f6fc, 0xe8eef8), SEA = mat(Sculpt.ROCK, .2, .05, 0x9aa0a4, 0x8e9498), UNDER = mat(Sculpt.ROCK, .2, .1, 0xc0c4c8, 0xb2b8be), DEEP = mat(Sculpt.ROCK, .14, .1, 0x877a74, 0x7a6e6a), INNER = mat(Sculpt.GLOW, 2.2, 0, 0xf4eefa, 0xe6e4ff),
      CORAL = mat(Sculpt.GLOW, 3, 0, 0xff6a3c), CORALD = mat(Sculpt.GLOW, 2, 0, 0xe04a20), BEAM = mat(Sculpt.GLOW, 4, 0, 0xf0f6ff), BEAMD = mat(Sculpt.GLOW, 3, 0, 0xbcd4ff), ROPE = mat(Sculpt.CLOTH, .06, .05, 0xb8a988, 0xa89a7a, 0xc8ba98), IRON = mat(Sculpt.METAL, 0, .5, 0x4a505e, 0x404654, 0x565c6a), GLASS = mat(Sculpt.TILE, .3, .9, 0xc4dce8, 0xb4d0e0),
      LAMP = mat(Sculpt.GLOW, 4, 0, 0xffd08a), STRAW = mat(Sculpt.CLOTH, .02, .05, 0xb0a070, 0x9c8e62, 0xc2b282);
   static final List<String> NAMES = List.of("ropes", "foundling", "stone", "flung", "shaft", "full", "little", "jar", "adrift", "woolgather", "leadfoot", "hushabye", "nurse");
   /** Things adrift: x, height over the ground they left, z, what. */
   static final double[][] ADRIFT = {{-12, 4, 30, 0}, {13, 5, 28, 1}, {-30, 3, 14, 2}, {18, 3.4, 24, 3}, {-5, 7, 24, 4}, {34, 4, 12, 5}, {-38, 5, -4, 1}, {36, 6, -20, 0}, {-34, 4.5, -30, 3}, {8, 9, 18, 2}, {26, 6, -36, 4}, {-20, 6, -42, 5}, {5, 3, 36, 5}, {-46, 4, -26, 4}, {46, 3.5, -4, 2}, {-14, 9, 14, 3}};

   private GateB5Shapes() {
   }

   static void carve(String name, SculptProps s) {
      switch (name) {
         case "ropes" -> ropes(s);
         case "foundling" -> foundling(s);
         case "stone" -> stone(s);
         case "flung" -> flung(s);
         case "shaft" -> shaft(s);
         case "full" -> full(s);
         case "little" -> little(s);
         case "jar" -> jar(s);
         case "adrift" -> adrift(s);
         default -> GateB5Bodies.carve(name, s);
      }
   }

   /** Eight ropes in one: bones r0 to r7, each from the head of its post to the moon. */
   private static void ropes(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      for (int i = 0; i < GateB5Place.POSTS; i++) {
         double a = GateB5Place.angle(i), x = Math.sin(a) * GateB5Place.POSTED + .5, z = GateB5Place.MID + Math.cos(a) * GateB5Place.POSTED + .5, y = GateB5Place.HEAD - .9;
         s.bone("p" + i, "root", v(x, y, z));
         for (int k = 0; k < 4; k++) {
            s.ring(v(x, y - .24 + k * .2, z), v(0, 1, 0), 1.24, .2, .2, 12, ROPE, 0);
         }
         s.bone("r" + i, "root", v(x, y, z));
         double[] to = GateB5Place.tied(i), from = v(x - Math.sin(a) * 1.2, y + .1, z - Math.cos(a) * 1.2), last = from;
         int parts = 13;
         for (int k = 1; k <= parts; k++) {
            double t = k / (double)parts;
            double[] p = Sculpt.mix(from, to, t);
            // they pull: hardly any sag
            p[1] -= 1.1 * 4 * t * (1 - t);
            s.limb(last, p, .30, ROPE);
            // the lay of the rope
            double[] m = Sculpt.mix(last, p, .5);
            s.bar(Sculpt.mix(last, p, .2), Sculpt.mix(last, p, .8), v(.6, .8, .3), .36, .18, k % 2 == 0 ? STRAW : ROPE);
            if (k == 5 || k == 9) {
               // rags tied on, so that nobody walks into it
               s.bar(m, v(m[0] + .1, m[1] - 1.1, m[2]), v(1, 0, 0), .3, .06, GateB5Bodies.LINEN);
            }
            last = p;
         }
         // a hook driven into it
         double[] in = v(to[0] - Math.sin(a) * .8, to[1], to[2] - Math.cos(a) * .8);
         s.limb(to, in, .5, IRON);
         s.ring(v(to[0] + Math.sin(a) * .2, to[1], to[2] + Math.cos(a) * .2), v(Math.cos(a), 0, -Math.sin(a)), .5, .16, .16, 9, IRON, 0);
      }
   }

   private static Mat of(int kind) {
      return switch (kind) {
         case 0 -> SKIN;
         case 1 -> DUSTY;
         case 2 -> SEA;
         case 3 -> UNDER;
         case 4 -> DEEP;
         default -> INNER;
      };
   }

   /** The moon itself, block for block what stands there, to fly. Bone moon, turning about its middle. */
   private static void foundling(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("moon", "root", v(0, GateB5Place.MOONY, GateB5Place.MID));
      Set<BlockPos> skin = new HashSet<>();
      List<BlockPos> all = GateB5Place.moon();
      for (BlockPos at : all) {
         boolean out = false;
         for (var side : net.minecraft.core.Direction.values()) {
            BlockPos n = at.relative(side);
            out |= !GateB5Place.moon(n.getX(), n.getY(), n.getZ());
         }
         if (out) {
            skin.add(at);
         }
      }
      // runs of one kind along x, then along z
      double e = .02;
      for (BlockPos at : all) {
         if (!skin.remove(at)) {
            continue;
         }
         int kind = kind(at), dx = 0, dz = 0;
         while (skin.contains(at.east(dx + 1)) && kind(at.east(dx + 1)) == kind) {
            skin.remove(at.east(++dx));
         }
         while (dx == 0 && skin.contains(at.south(dz + 1)) && kind(at.south(dz + 1)) == kind) {
            skin.remove(at.south(++dz));
         }
         s.box(at.getX() - .5 - e, at.getY() - e, at.getZ() - .5 - e, at.getX() + .5 + dx + e, at.getY() + 1 + e, at.getZ() + .5 + dz + e, of(kind));
      }
      // hidden inside, so that no light falls through
      s.disc(v(1.5, GateB5Place.MOONY + 1.5, GateB5Place.MID - 1), v(0, 1, 0), 6, 6, 6, INNER);
      // stubs of the hooks
      for (int i = 0; i < GateB5Place.POSTS; i++) {
         double[] to = GateB5Place.tied(i);
         double a = GateB5Place.angle(i);
         s.limb(v(to[0] + Math.sin(a) * .5, to[1] - .6, to[2] + Math.cos(a) * .5), v(to[0], to[1] + .1, to[2]), .3, ROPE);
      }
   }

   private static int kind(BlockPos at) {
      int kind = GateB5Place.kind(at.getX(), at.getY(), at.getZ());
      return kind == 1 ? 0 : kind;
   }

   /** One piece of moon about its middle, as wide as {@code r} says. */
   private static void piece(SculptProps s, double x, double y, double z, double r, int seed) {
      s.disc(v(x, y, z), v(.3, 1, .2), r * .62, r * 1.05, 5, INNER);
      for (int i = 0; i < 26; i++) {
         double q = 1 - 2 * (i + .5) / 26, a = i * 2.39996 + seed, w = Math.sqrt(1 - q * q), h = hash(i, seed, 41), far = r * (.62 + .16 * h);
         double[] c = v(x + Math.cos(a) * w * far, y + q * far, z + Math.sin(a) * w * far), n = v(Math.cos(a) * w, q, Math.sin(a) * w);
         // left open on one side: there its light comes out
         if (i % 9 == 4) {
            continue;
         }
         double[] side = Sculpt.norm(Sculpt.cross(n, v(.3, .9, .1)));
         double k = r * (.34 + .16 * hash(i, seed, 42));
         s.bar(v(c[0] - side[0] * k * .6, c[1] - side[1] * k * .6, c[2] - side[2] * k * .6), v(c[0] + side[0] * k * .6, c[1] + side[1] * k * .6, c[2] + side[2] * k * .6), Sculpt.cross(n, side), k * 1.3, k * 1.1, h > .75 ? SEA : h > .4 ? SKIN : DUSTY);
      }
   }

   /** Falls, then lies there: bones rock, bits, ring. */
   private static void stone(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("rock", "root", v(0, 1.0, 0));
      piece(s, 0, 1.0, 0, 1.15, 3);
      s.bone("tail", "root", v(0, 1.0, 0));
      for (int i = 0; i < 7; i++) {
         double a = i * 2.4, r = .3 + .1 * i;
         s.shard(v(Math.cos(a) * r, 1.6, Math.sin(a) * r), v(Math.cos(a) * r * .6, 4.6 + 1.4 * hash(i, 1, 43), Math.sin(a) * r * .6), .26, i % 2 == 0 ? BEAM : BEAMD);
      }
      s.bone("bits", "root", v(0, 0, 0));
      for (int i = 0; i < 11; i++) {
         double a = i * 2.4, r = 1.1 + 1.1 * hash(i, 2, 43), k = .12 + .16 * hash(i, 3, 43);
         s.box(Math.cos(a) * r - k, 0, Math.sin(a) * r - k, Math.cos(a) * r + k, k * 1.4, Math.sin(a) * r + k, i % 4 == 0 ? INNER : SKIN);
      }
      // round what may be struck: thin, silver, turning
      s.bone("ring", "root", v(0, 1.0, 0));
      for (int i = 0; i < 6; i++) {
         double a = Math.PI * i / 3;
         for (int k = 0; k < 3; k++) {
            double b = a + k * .2, c = b + .2;
            s.limb(v(Math.cos(b) * 1.75, 1.0, Math.sin(b) * 1.75), v(Math.cos(c) * 1.75, 1.0, Math.sin(c) * 1.75), .07 + .03 * k, BEAMD);
         }
      }
   }

   /** The same, struck: it flies to the south of itself (+z). Bones rock, tail. */
   private static void flung(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("path", "root", v(0, 0, 0));
      s.bone("rock", "path", v(0, 0, 0));
      piece(s, 0, 0, 0, 1.15, 3);
      s.bone("tail", "path", v(0, 0, 0));
      for (int i = 0; i < 10; i++) {
         double a = i * 2.4, r = .25 + .08 * i;
         s.shard(v(Math.cos(a) * r, Math.sin(a) * r, -.7), v(Math.cos(a) * r * .5, Math.sin(a) * r * .5, -4.4 - 2 * hash(i, 4, 43)), .24, i % 2 == 0 ? BEAM : BEAMD);
      }
   }

   /** How high a shaft of light goes. */
   static final double SHAFT = 46;

   /** A line first, then light from the sky to the floor. Bones line, foot, beam, flare. */
   private static void shaft(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("line", "root", v(0, 0, 0));
      s.box(-.055, 0, -.055, .055, SHAFT, .055, CORAL);
      for (int i = 0; i < 9; i++) {
         s.box(-.16, 1 + i * 5, -.16, .16, 1.12 + i * 5, .16, CORAL);
      }
      s.bone("foot", "root", v(0, 0, 0));
      for (int i = 0; i < 20; i++) {
         double a = Math.PI * i / 10, b = a + Math.PI / 13;
         s.limb(v(Math.cos(a) * 1.35, .1, Math.sin(a) * 1.35), v(Math.cos(b) * 1.35, .1, Math.sin(b) * 1.35), .12, i % 5 == 0 ? CORAL : CORALD);
      }
      s.bone("beam", "root", v(0, 0, 0));
      s.box(-.42, 0, -.42, .42, SHAFT, .42, BEAM);
      s.bar(v(0, 0, 0), v(0, SHAFT, 0), v(1, 0, 1), .84, .82, BEAM);
      for (int i = 0; i < 7; i++) {
         double a = Math.PI * 2 * i / 7, r = .72 + .24 * hash(i, 5, 43), top = SHAFT * (.5 + .5 * hash(i, 6, 43));
         s.limb(v(Math.cos(a) * r, 0, Math.sin(a) * r), v(Math.cos(a) * r, top, Math.sin(a) * r), .12, BEAMD);
      }
      s.bone("flare", "root", v(0, 0, 0));
      for (int i = 0; i < 12; i++) {
         double a = Math.PI * i / 6;
         s.shard(v(Math.cos(a) * .4, .1, Math.sin(a) * .4), v(Math.cos(a) * (2.2 + .8 * (i % 2)), .5 + .7 * (i % 3), Math.sin(a) * (2.2 + .8 * (i % 2))), .2, i % 2 == 0 ? BEAM : BEAMD);
      }
   }

   /** The crib's floor at Full Moon: a coral ring that closes (bone ring, drawn as wide as the crib), and the dust that shines (d0 to d3). */
   private static void full(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("ring", "root", v(0, 0, 0));
      double r = GateB5Place.CRIB - .6;
      for (int i = 0; i < 72; i++) {
         double a = Math.PI * i / 36, b = Math.PI * (i + 1) / 36;
         s.limb(v(Math.cos(a) * r, .14, Math.sin(a) * r), v(Math.cos(b) * r, .14, Math.sin(b) * r), .3, i % 6 == 0 ? CORAL : CORALD);
         if (i % 6 == 0) {
            s.shard(v(Math.cos(a) * r, .16, Math.sin(a) * r), v(Math.cos(a) * (r - 2.6), .16, Math.sin(a) * (r - 2.6)), .34, CORAL);
         }
      }
      for (int k = 0; k < 4; k++) {
         s.bone("d" + k, "root", v(0, 0, 0));
         for (int i = 0; i < 56; i++) {
            double a = (i * 4 + k) * 2.39996, d = (GateB5Place.CRIB - 1) * Math.sqrt((i + .5) / 56), w = .14 + .3 * hash(i, k, 44);
            s.box(Math.cos(a) * d - w, .02, Math.sin(a) * d - w, Math.cos(a) * d + w, .07 + .02 * k, Math.sin(a) * d + w, i % 3 == 0 ? BEAMD : BEAM);
         }
      }
   }

   /** The little one in its nest: bones moon and glow. */
   private static void little(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("nest", "root", v(0, 0, 0));
      for (int i = 0; i < 40; i++) {
         double a = i * 2.39996, r = 1.0 + .5 * hash(i, 1, 45), y = .12 + .5 * hash(i, 2, 45), k = .24 + .18 * hash(i, 3, 45);
         s.box(Math.cos(a) * r - k, y - k * .7, Math.sin(a) * r - k, Math.cos(a) * r + k, y + k * .7, Math.sin(a) * r + k, i % 5 == 0 ? GateB5Bodies.WOOLD : GateB5Bodies.WOOL);
      }
      for (int i = 0; i < 18; i++) {
         double a = i * 2.39996 + .5, r = 1.7 + .2 * hash(i, 4, 45);
         s.limb(v(Math.cos(a) * r, .1 + .3 * hash(i, 5, 45), Math.sin(a) * r), v(Math.cos(a + .7) * r, .1 + .4 * hash(i, 6, 45), Math.sin(a + .7) * r), .09, STRAW);
      }
      s.disc(v(0, .16, 0), v(0, 1, 0), 1.2, .3, 7, GateB5Bodies.WOOLD);
      s.bone("moon", "root", v(0, 1.0, 0));
      piece(s, 0, 1.0, 0, .62, 9);
      s.bone("glow", "root", v(0, 1.0, 0));
      for (int i = 0; i < 10; i++) {
         double a = Math.PI * i / 5;
         s.shard(v(Math.cos(a) * .85, 1.0 + .1 * (i % 2), Math.sin(a) * .85), v(Math.cos(a) * (1.25 + .3 * (i % 2)), 1.2 + .3 * (i % 3), Math.sin(a) * (1.25 + .3 * (i % 2))), .08, BEAMD);
      }
   }

   /** On the moon's back: a jar with a lamp in it, and a small blanket, folded. Bones flame and jar. */
   private static void jar(SculptProps s) {
      s.bone("jar", "root", v(0, 0, 0));
      for (int i = 0; i < 10; i++) {
         double a = Math.PI * i / 5;
         if (i % 2 == 0) {
            s.limb(v(Math.cos(a) * 3.6, 1, Math.sin(a) * 3.6), v(Math.cos(a) * 3.6, 9, Math.sin(a) * 3.6), .7, GLASS);
         }
      }
      s.disc(v(0, .6, 0), v(0, 1, 0), 4, 1.2, 7, GLASS);
      s.ring(v(0, 9.2, 0), v(0, 1, 0), 3.2, .8, 1, 12, GLASS, 0);
      s.disc(v(0, 10.4, 0), v(0, 1, 0), 3.5, 1.5, 7, GateB5Bodies.WOOD);
      s.ring(v(0, 9.8, 0), v(0, 1, 0), 3.6, .5, .6, 12, GateB5Bodies.TWINE, 0);
      s.disc(v(0, 1.8, 0), v(0, 1, 0), 1.6, 1.6, 6, GateB5Bodies.LINEN);
      s.bone("flame", "jar", v(0, 2.6, 0));
      s.shard(v(0, 2.8, 0), v(0, 6.6, 0), 1.7, LAMP);
      s.bone("blanket", "root", v(9, 0, 1));
      for (int i = 0; i < 4; i++) {
         s.box(5 + .3 * i, i * 1.1, -4.4 + .2 * i, 13.4 - .2 * i, i * 1.1 + 1, 5 - .3 * i, i % 2 == 0 ? GateB5Bodies.BLUE : GateB5Bodies.LINEN);
      }
      s.box(8.2, 4.3, -.6, 10.2, 4.6, 1.4, GateB5Bodies.STAR);
   }

   /** What has let go of the ground: bones a0 and on, one thing each. */
   private static void adrift(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      for (int i = 0; i < ADRIFT.length; i++) {
         double x = ADRIFT[i][0], z = ADRIFT[i][2], y = GateB5Place.of(0).stand(x, z) + ADRIFT[i][1];
         s.bone("a" + i, "root", v(x, y, z));
         switch ((int)ADRIFT[i][3]) {
            case 0 -> {
               // a chair
               s.box(x - .4, y - .05, z - .4, x + .4, y + .07, z + .4, GateB5Bodies.WOOD);
               for (int d = 0; d < 4; d++) {
                  double cx = x + (d % 2 * 2 - 1) * .33, cz = z + (d / 2 * 2 - 1) * .33;
                  s.limb(v(cx, y - .62, cz), v(cx, y + (d > 1 ? .95 : 0), cz), .1, GateB5Bodies.WOODD);
               }
               s.box(x - .33, y + .5, z + .28, x + .33, y + .62, z + .38, GateB5Bodies.WOOD);
               s.box(x - .33, y + .78, z + .28, x + .33, y + .94, z + .38, GateB5Bodies.WOOD);
            }
            case 1 -> {
               // a bucket, and its water beside it, round
               GateC1Shapes.tube(s, v(x, y - .4, z), v(0, 1, 0), new double[][] {{0, .28}, {.4, .36}, {.75, .42}}, 10, .07, GateB5Bodies.WOOD);
               s.disc(v(x, y - .36, z), v(0, 1, 0), .28, .08, 6, GateB5Bodies.WOODD);
               s.ring(v(x, y + .02, z), v(0, 1, 0), .39, .05, .1, 12, IRON, 0);
               s.disc(v(x + .3, y + .95, z - .2), v(0, 1, 0), .24, .3, 5, GateB5Bodies.MIST);
               s.disc(v(x - .1, y + 1.3, z + .1), v(0, 1, 0), .13, .18, 5, GateB5Bodies.MIST);
            }
            case 2 -> {
               // a lantern, still lit
               s.box(x - .2, y - .3, z - .2, x + .2, y - .22, z + .2, IRON);
               s.box(x - .2, y + .24, z - .2, x + .2, y + .32, z + .2, IRON);
               for (int d = 0; d < 4; d++) {
                  s.limb(v(x + (d % 2 * 2 - 1) * .17, y - .25, z + (d / 2 * 2 - 1) * .17), v(x + (d % 2 * 2 - 1) * .17, y + .27, z + (d / 2 * 2 - 1) * .17), .05, IRON);
               }
               s.box(x - .11, y - .22, z - .11, x + .11, y + .14, z + .11, LAMP);
               s.ring(v(x, y + .46, z), v(0, 0, 1), .14, .04, .04, 9, IRON, 0);
            }
            case 3 -> {
               // a pillow, and feathers
               s.bar(v(x, y, z - .45), v(x, y, z + .45), v(1, .2, 0), 1.2, .34, GateB5Bodies.LINEN);
               s.bar(v(x, y, z - .3), v(x, y, z + .3), v(1, .2, 0), .9, .46, GateB5Bodies.LINEN);
               for (int k = 0; k < 5; k++) {
                  double a = k * 1.9;
                  s.bar(v(x + Math.cos(a) * 1.1, y + .3 * k - .4, z + Math.sin(a) * 1.1), v(x + Math.cos(a) * 1.1 + .22, y + .3 * k - .3, z + Math.sin(a) * 1.1), v(0, 0, 1), .1, .02, GateB5Bodies.LINEND);
               }
            }
            case 4 -> {
               // a wheel off a cart
               s.ring(v(x, y, z), v(.4, .3, 1), .85, .12, .16, 16, GateB5Bodies.WOODD, 0);
               double[] n = Sculpt.norm(v(.4, .3, 1)), u = Sculpt.norm(Sculpt.cross(v(0, 1, 0), n)), q = Sculpt.cross(n, u);
               for (int k = 0; k < 5; k++) {
                  double a = Math.PI * k / 5, c = Math.cos(a) * .82, w = Math.sin(a) * .82;
                  s.limb(v(x - u[0] * c - q[0] * w, y - u[1] * c - q[1] * w, z - u[2] * c - q[2] * w), v(x + u[0] * c + q[0] * w, y + u[1] * c + q[1] * w, z + u[2] * c + q[2] * w), .09, GateB5Bodies.WOOD);
               }
               s.disc(v(x, y, z), n, .18, .3, 6, IRON);
            }
            default -> {
               // three books and their pages
               for (int k = 0; k < 3; k++) {
                  double bx = x + (k - 1) * .75, by = y + .5 * (k % 2), bz = z + .3 * k;
                  s.bar(v(bx, by, bz), v(bx + .3, by + .12, bz), v(0, 0, 1), .5, .06, k == 1 ? GateB5Bodies.LILAC : GateB5Bodies.BLUED);
                  s.bar(v(bx, by, bz), v(bx - .3, by + .12, bz), v(0, 0, 1), .5, .06, k == 1 ? GateB5Bodies.LILAC : GateB5Bodies.BLUED);
                  s.bar(v(bx, by + .07, bz), v(bx + .27, by + .18, bz), v(0, 0, 1), .44, .05, GateB5Bodies.LINEN);
                  s.bar(v(bx, by + .07, bz), v(bx - .27, by + .18, bz), v(0, 0, 1), .44, .05, GateB5Bodies.LINEN);
               }
            }
         }
      }
   }
}
