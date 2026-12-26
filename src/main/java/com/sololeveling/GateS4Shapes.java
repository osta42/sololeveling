package com.sololeveling;

import static com.sololeveling.Sculpt.hash;
import static com.sololeveling.Sculpt.mat;
import static com.sololeveling.Sculpt.mix;
import static com.sololeveling.Sculpt.v;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Function;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SlabBlock;

/** What gate s4 is carved of (docs/gates/s4-eclipse-wyrm.md): the flight round the backs, what lives on them, and Umbral. */
public final class GateS4Shapes {
   private static final Sculpt.Mat VOID = mat(Sculpt.TILE, 0, .5, 0x231f2c, 0x1c1925, 0x2b2636), SCALE = mat(Sculpt.METAL, 0, .8, 0x443d56, 0x3a344a, 0x4f4763), HORN = mat(Sculpt.METAL, 0, .9, 0x6e6580, 0x5e566f, 0x7f7592),
      LIGHT = mat(Sculpt.GLOW, 6, 0, 0xffe9c0), CORONA = mat(Sculpt.GLOW, 4, 0, 0xffd89a), DAY = mat(Sculpt.GLOW, 3, 0, 0xffe2a0), NIGHT = mat(Sculpt.GLOW, 3, 0, 0x9cc0ff), WARN = mat(Sculpt.GLOW, 5, 0, 0xff3b5c), FIRE = mat(Sculpt.GLOW, 5, 0, 0xffb45a),
      PA = mat(Sculpt.BRICK, 0, .1, 0xd9d2a0, 0xcfc894, 0xe2dbac), PB = mat(Sculpt.ROCK, 0, .1, 0xb9a878, 0xad9c6e, 0xc4b384), PC = mat(Sculpt.ROCK, 0, .1, 0xe6dfbe, 0xdcd4b0), PF = mat(Sculpt.ROCK, 0, .2, 0xeae5d8, 0xded8c8),
      PM = mat(Sculpt.CLOTH, 0, .05, 0xb5622c, 0xaa5a28, 0xc06c34), PN = mat(Sculpt.CLOTH, 0, .05, 0xc87a42, 0xbc703a),
      DA = mat(Sculpt.TILE, 0, .3, 0x3a3a42, 0x34343b, 0x43434c), DB = mat(Sculpt.TILE, 0, .3, 0x2c5147, 0x27483f, 0x335c50), DC = mat(Sculpt.TILE, 0, .4, 0x484850, 0x404048), DF = mat(Sculpt.ROCK, 0, .3, 0x868a88, 0x7a7e7c),
      DM = mat(Sculpt.PLANK, 0, .05, 0x2b6963, 0x27605a, 0x307370), DN = mat(Sculpt.CLOTH, 0, .05, 0x3a8a86, 0x347c78), VIOLET = mat(Sculpt.CRYSTAL, .1, .9, 0x8a55d8, 0x7444c0, 0xa676ea),
      CLOUD = mat(Sculpt.ROCK, .16, 0, 0x8c85a0, 0x8881a0, 0x908aa4), CLOUDM = mat(Sculpt.ROCK, .3, 0, 0xb898a2, 0xb4949f, 0xbd9da6), CLOUDL = mat(Sculpt.ROCK, .45, 0, 0xe6b89c, 0xe1b299, 0xebbfa2), CLOUDW = mat(Sculpt.ROCK, .5, 0, 0xf4f3f4, 0xf0eff2, 0xf8f7f6), CLOUDS = mat(Sculpt.ROCK, .4, 0, 0xccd6e6, 0xc7d2e3, 0xd2dbe9), PEAK = mat(Sculpt.ROCK, 0, .1, 0x1e1b2a, 0x181622, 0x252134), SNOW = mat(Sculpt.ROCK, .1, .1, 0x8a88a8, 0x7c7a9c),
      CHITIN = mat(Sculpt.TILE, 0, .5, 0x2a3440, 0x232c37, 0x323e4c), CHITINL = mat(Sculpt.TILE, 0, .5, 0x8f8868, 0x837c5e, 0x9c9574), FLESH = mat(Sculpt.CLOTH, 0, .2, 0x5a4a5c, 0x4e4050, 0x665468),
      LIT = mat(Sculpt.CLOTH, .7, .05, 0xf0e2bc, 0xe4d6b0), UNLIT = mat(Sculpt.CLOTH, 0, .05, 0x14111c, 0x0e0c14), STRAP = mat(Sculpt.CLOTH, 0, .1, 0x4b3322, 0x40291a, 0x573c28), RAG = mat(Sculpt.CLOTH, 0, .03, 0x4e4a5e, 0x434052, 0x5a566c),
      SKIN = mat(Sculpt.CLOTH, 0, .2, 0x3c3648, 0x342e40, 0x464054), SKINL = mat(Sculpt.CLOTH, .05, .3, 0x6e6680, 0x625a74, 0x7a728c), DREAD = mat(Sculpt.CLOTH, .1, 0, 0x2a2140, 0x221a36, 0x33294c);
   private static final double[] X = {1, 0, 0}, Y = {0, 1, 0}, Z = {0, 0, 1};
   /** Joints of a dragon's neck; cloud heaps; peaks; pieces of his neck. */
   public static final int NECKS = 9, HEAPS = 90, PEAKS = 5, NECK = 18;

   private GateS4Shapes() {
   }

   static void make(String name, SculptProps s) {
      switch (name) {
         case "hall" -> hall(s);
         case "wing" -> wing(s);
         case "tail" -> tail(s);
         case "him" -> him(s);
         case "neck" -> neck(s);
         case "veil" -> veil(s);
         case "mark" -> mark(s);
         case "lane" -> lane(s);
         case "row" -> row(s);
         case "glow" -> glow(s);
         case "coil" -> coil(s);
         case "lash" -> lash(s);
         case "lantern" -> lantern(s);
         case "ember" -> ember(s);
         case "umbral" -> umbral(s);
         case "maw" -> maw(s);
         case "underscale" -> underscale(s);
         case "halfshade" -> halfshade(s);
         case "gloamling" -> gloamling(s);
         case "outrider" -> outrider(s);
         case "noonleech" -> noonleech(s);
         case "shed" -> shed(s);
         default -> throw new IllegalArgumentException("Gate s4 has no " + name);
      }
   }

   // ---------------------------------------------------------------- the flight

   private static void hall(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      dragon(s, "P", GateS4Backs.axis(0, 1), 1.2, 2, .9, PA, PB, PF, DAY, PC);
      dragon(s, "D", 36, 1.2, -56, -1, DA, DB, DF, NIGHT, DC);
      ends(s, "P", GateS4Backs.axis(0, 116), -2, 116, 3.4, PA, PB, PF);
      ends(s, "D", GateS4Backs.axis(1, 102), 3.6, 102, 1.8, DA, DB, VIOLET);
      for (int i = 0; i < HEAPS; i++) {
         s.bone("c" + i, "root", v(0, 0, 0));
         double g = 7 + 11 * hash(i, 4, 9);
         heap(s, i, g, CLOUD, CLOUDM, CLOUDL);
         s.bone("w" + i, "root", v(0, 0, 0));
         heap(s, i, g * 1.05, CLOUDS, CLOUDW, CLOUDW);
      }
      for (int i = 0; i < PEAKS; i++) {
         s.bone("m" + i, "root", v(0, 0, 0));
         double h = 34 + 20 * hash(i, 2, 44);
         for (int k = 0; k < 9; k++) {
            double t = k / 9.0, w = (1 - t) * h * .55 + 1.2, dx = (hash(i, k, 45) - .5) * w * .5, dz = (hash(i, k, 46) - .5) * w * .5;
            s.bar(v(dx, t * h, dz), v(dx * .6, (t + .16) * h, dz * .6), v(Math.cos(k), 0, Math.sin(k)), w * 1.5, w * 1.3, k > 5 ? SNOW : PEAK);
         }
      }
   }

   /** Puffs of a cloud, each of three boxes; low ones wide and dark, high ones small and lit. */
   private static void heap(SculptProps s, int seed, double g, Sculpt.Mat low, Sculpt.Mat mid, Sculpt.Mat high) {
      for (int k = 0; k < 6; k++) {
         double q = g * (k == 0 ? 1 : .78 - k * .07), a = k * 2.4 + 6.28 * hash(seed, k, 21), far = k == 0 ? 0 : g * (.95 - k * .13), x = Math.cos(a) * far * 1.2, z = Math.sin(a) * far, y = k * g * .13;
         Sculpt.Mat m = k < 2 ? low : k < 4 ? mid : high;
         s.box(x - q, y - q * .3, z - q * .68, x + q, y + q * .26, z + q * .68, m);
         s.box(x - q * .7, y - q * .34, z - q, x + q * .7, y + q * .3, z + q, m);
         s.box(x - q * .66, y - q * .46, z - q * .62, x + q * .66, y + q * .52, z + q * .62, k < 2 ? mid : high);
      }
   }

   private static double[] nape(double side, double t) {
      return v(side * 15 * t * t, 11 * Math.sin(t * 2.2) * Math.sqrt(t), -36 * t);
   }

   /** Neck and head of one of the two, from where its back ends; it looks north and a little to one side. */
   private static void dragon(SculptProps s, String who, double x, double y, double z, double side, Sculpt.Mat a, Sculpt.Mat b, Sculpt.Mat horn, Sculpt.Mat eye, Sculpt.Mat belly) {
      double[] o = v(x, y - 2.6, z);
      for (int i = 0; i < NECKS; i++) {
         double[] q = plus(o, nape(side, i / (double)NECKS)), e = plus(o, nape(side, (i + 1) / (double)NECKS));
         double w = 13.4 - 6.8 * i / NECKS;
         s.bone("n" + who + i, i == 0 ? "root" : "n" + who + (i - 1), q);
         s.bar(mix(q, e, -.15), mix(q, e, 1.12), X, w, w * .92, a);
         s.bar(mix(q, e, .06), mix(q, e, .72), X, w * .74, w * 1.06, b);
         double[] c = mix(q, e, .5);
         s.bar(v(q[0], q[1] - w * .42, q[2]), v(e[0], e[1] - w * .4, e[2]), X, w * .6, w * .3, belly);
         for (int k = -1; k <= 1; k += 2) {
            s.shard(v(c[0] + k * w * .3, c[1] + w * .38, c[2]), v(c[0] + k * w * .54, c[1] + w * .5 + 2.8, c[2] + 3.6), 1.6, horn);
            s.bar(v(q[0] + k * w * .5, q[1] - w * .1, q[2]), v(e[0] + k * w * .47, e[1] - w * .1, e[2] + .6), Y, .5, w * .44, b);
         }
      }
      // scales that climb from the back to the neck, so that it does not begin with a wall
      s.bone("n" + who + "0", "root", null);
      for (int i = 0; i < 6; i++) {
         double t = i / 5.0, up = o[1] + 2.4 + 4.4 * t, back = z + 6.6 - 6.4 * t, w = 12.4 + 1.4 * t;
         s.bar(v(x, up - .9, back + 1.6), v(x, up + .5, back - 1.5), X, w, .8, i % 2 == 0 ? b : a);
         for (int k = -1; k <= 1; k += 2) {
            s.bar(v(x + k * w * .47, up - 2.6, back + .8), v(x + k * w * .47, up - 2.6, back - 1.4), X, 1, 4.6, i % 2 == 0 ? a : b);
            s.shard(v(x + k * w * .36, up, back), v(x + k * w * .5, up + 1.6 + t, back + 2.2), 1, horn);
         }
      }
      double[] h = plus(o, nape(side, 1));
      s.bone("h" + who, "n" + who + (NECKS - 1), h);
      Function<double[], double[]> at = p -> v(h[0] + p[0], h[1] + p[1], h[2] + p[2]);
      s.bar(at.apply(v(0, 1.2, 1.5)), at.apply(v(0, 1, -4.6)), X, 6.4, 5.2, a);
      s.bar(at.apply(v(0, 1.4, -3.6)), at.apply(v(0, .5, -9)), X, 4.6, 3.4, a);
      s.bar(at.apply(v(0, .7, -8)), at.apply(v(0, .1, -12.4)), X, 3.6, 2.4, a);
      s.bar(at.apply(v(0, 2.6, -2)), at.apply(v(0, 1.5, -11.4)), X, 1.6, 1.2, b);
      for (int k = -1; k <= 1; k += 2) {
         s.bar(at.apply(v(k * 2.5, 3.6, 0)), at.apply(v(k * 2, 2.4, -5.8)), X, 1.5, 1.1, b);
         s.disc(at.apply(v(k * 1.3, 1.2, -11.6)), v(k, .4, 0), .6, .6, 5, b);
         double[] q = v(k * 2.3, 3.4, 1);
         for (int i = 0; i < 6; i++) {
            double t = (i + 1) / 6.0;
            double[] e = v(k * (2.3 + 2.6 * t), 3.4 + 4.6 * t - 1.6 * t * t, 1 + 8.4 * t);
            s.limb(at.apply(q), at.apply(e), 1.7 - 1.35 * t, horn);
            q = e;
         }
         for (int i = 0; i < 4; i++) {
            s.shard(at.apply(v(k * 2.8, 1.4 - i * 1.1, 1)), at.apply(v(k * (5.4 - i * .6), 2.2 - i * 1.7, 4.4 - i * .5)), 1, i % 2 == 0 ? horn : a);
         }
         for (int i = 0; i < 6; i++) {
            s.shard(at.apply(v(k * (1.9 - i * .12), -.6, -5 - i * 1.2)), at.apply(v(k * (1.9 - i * .12), -1.9, -5.2 - i * 1.2)), .5, Sculpt.BONE);
         }
      }
      s.bone("e" + who, "h" + who, at.apply(v(0, 2, -3.6)));
      s.bar(at.apply(v(-3.3, 1.9, -3.6)), at.apply(v(3.3, 1.9, -3.6)), Y, 1.6, .9, eye);
      s.bone("j" + who, "h" + who, at.apply(v(0, -1.6, -.4)));
      s.bar(at.apply(v(0, -2.1, 0)), at.apply(v(0, -2.2, -10.6)), X, 3.8, 1.3, belly);
      s.bar(at.apply(v(0, -2.7, 0)), at.apply(v(0, -2.7, -8)), X, 2.6, .9, b);
   }

   /** What is left of a tail behind the last blocks of it. */
   private static void ends(SculptProps s, String who, double x, double y, double z, double wide, Sculpt.Mat a, Sculpt.Mat b, Sculpt.Mat fin) {
      for (int i = 0; i < 6; i++) {
         double w = wide * 2 * (1 - i * .13), q = z + i * 6;
         s.bone("t" + who + i, i == 0 ? "root" : "t" + who + (i - 1), v(x, y, q));
         s.bar(v(x, y - w * .4, q - .6), v(x, y - w * .4 + .1, q + 6.6), X, w, w * .8, a);
         s.bar(v(x, y - w * .38, q + .6), v(x, y - w * .38, q + 4.4), X, w * .7, w * .86, b);
         s.shard(v(x, y - .4, q + 2), v(x, y + 2.6, q + 5), 1.1, fin);
      }
      for (int k = -1; k <= 1; k += 2) {
         for (int i = 0; i < 4; i++) {
            s.bar(v(x, y - 1, z + 36), v(x + k * (3 + i * 2.4), y - 1 + i * .4, z + 46 - i * 2.6), Y, 2.6, .4, i % 2 == 0 ? fin : b);
         }
      }
   }

   private static double[] plus(double[] a, double[] b) {
      return v(a[0] + b[0], a[1] + b[1], a[2] + b[2]);
   }

   // ---------------------------------------------------------------- parts that become ground

   private static Sculpt.Mat like(Block block) {
      if (block == Blocks.SMOOTH_RED_SANDSTONE || block == Blocks.SMOOTH_RED_SANDSTONE_SLAB) {
         return PM;
      } else if (block == Blocks.CUT_RED_SANDSTONE || block == Blocks.CUT_RED_SANDSTONE_SLAB || block == Blocks.RED_SANDSTONE || block == Blocks.RED_SANDSTONE_SLAB) {
         return PN;
      } else if (block == Blocks.SMOOTH_QUARTZ || block == Blocks.SMOOTH_QUARTZ_SLAB) {
         return PF;
      } else if (block == Blocks.DARK_PRISMARINE || block == Blocks.DARK_PRISMARINE_SLAB) {
         return DB;
      } else if (block == Blocks.OCHRE_FROGLIGHT || block == Blocks.GILDED_BLACKSTONE) {
         return CORONA;
      } else if (block == Blocks.BLACKSTONE || block == Blocks.BLACKSTONE_SLAB || block == Blocks.OBSIDIAN) {
         return SCALE;
      } else if (block == Blocks.POLISHED_BLACKSTONE || block == Blocks.POLISHED_BLACKSTONE_SLAB || block == Blocks.POLISHED_BLACKSTONE_BRICKS || block == Blocks.POLISHED_BLACKSTONE_BRICK_SLAB) {
         return VOID;
      }
      return DA;
   }

   /** Blocks as boxes: rows of one material along z, each on the bone it belongs to. */
   private static void rows(SculptProps s, List<GateS4Place.Cell> cells, Function<GateS4Place.Cell, String> bone, Function<String, double[]> pivot, Function<String, String> parent) {
      Map<Long, GateS4Place.Cell> all = new HashMap<>();
      TreeMap<Long, TreeMap<Integer, GateS4Place.Cell>> rows = new TreeMap<>();
      for (GateS4Place.Cell c : cells) {
         all.put(net.minecraft.core.BlockPos.asLong(c.x(), c.y(), c.z()), c);
      }
      for (GateS4Place.Cell c : all.values()) {
         boolean seen = false;
         for (net.minecraft.core.Direction d : net.minecraft.core.Direction.values()) {
            GateS4Place.Cell by = all.get(net.minecraft.core.BlockPos.asLong(c.x() + d.getStepX(), c.y() + d.getStepY(), c.z() + d.getStepZ()));
            seen |= by == null || by.state().getBlock() instanceof SlabBlock;
         }
         if (seen) {
            rows.computeIfAbsent((c.x() + 512L) << 20 | c.y() + 512L, k -> new TreeMap<>()).put(c.z(), c);
         }
      }
      for (TreeMap<Integer, GateS4Place.Cell> row : rows.values()) {
         GateS4Place.Cell first = null, last = null;
         for (GateS4Place.Cell c : row.values()) {
            if (first != null && (c.z() != last.z() + 1 || like(c.state().getBlock()) != like(first.state().getBlock()) || c.state().getBlock() instanceof SlabBlock != first.state().getBlock() instanceof SlabBlock || !bone.apply(c).equals(bone.apply(first)))) {
               lay(s, first, last, bone.apply(first), pivot, parent);
               first = null;
            }
            first = first == null ? c : first;
            last = c;
         }
         lay(s, first, last, bone.apply(first), pivot, parent);
      }
   }

   private static void lay(SculptProps s, GateS4Place.Cell a, GateS4Place.Cell b, String bone, Function<String, double[]> pivot, Function<String, String> parent) {
      s.bone(bone, parent.apply(bone), pivot.apply(bone));
      s.box(a.x() - .5, a.y(), a.z() - .5, a.x() + .5, a.y() + (a.state().getBlock() instanceof SlabBlock ? .5 : 1), b.z() + .5, like(a.state().getBlock()));
   }

   /** Her east wing, in three parts that bend. */
   private static void wing(SculptProps s) {
      double[][] at = {v(-24.5, -.8, 26), v(-9, 1.6, 24), v(6, 3.2, 22)};
      for (int i = 0; i < 3; i++) {
         s.bone("a" + i, i == 0 ? "root" : "a" + (i - 1), v(at[i][0], at[i][1], at[i][2]));
      }
      rows(s, GateS4Place.over(0), c -> c.x() < -9 ? "a0" : c.x() < 6 ? "a1" : "a2", b -> at[b.charAt(1) - '0'], b -> b.equals("a0") ? "root" : "a" + (b.charAt(1) - '1'));
   }

   private static int joint(double x, double z) {
      double best = 99;
      int at = 0;
      for (int i = 1; i < GateS4Backs.LINE.length; i++) {
         double d = GateS4Backs.segment(x, z, GateS4Backs.LINE[i - 1][0], GateS4Backs.LINE[i - 1][1], GateS4Backs.LINE[i][0], GateS4Backs.LINE[i][1]);
         if (d < best) {
            best = d;
            at = i - 1;
         }
      }
      return Math.min(6, at / 4);
   }

   /** His tail as it lies when it is over, in seven parts. */
   private static void tail(SculptProps s) {
      Function<String, double[]> pivot = b -> {
         double[] p = GateS4Backs.LINE[(b.charAt(1) - '0') * 4];
         return v(p[0], p[2] - 2, p[1]);
      };
      for (int i = 0; i < 7; i++) {
         s.bone("a" + i, i == 0 ? "root" : "a" + (i - 1), pivot.apply("a" + i));
      }
      rows(s, GateS4Place.over(1), c -> "a" + joint(c.x(), c.z()), pivot, b -> b.equals("a0") ? "root" : "a" + (b.charAt(1) - '1'));
   }

   private static void him(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("back", "root", v(88, -10, -4));
      rows(s, GateS4Place.him(), c -> "back", b -> v(88, -10, -4), b -> "root");
      s.bone("back", "root", null);
      for (int i = 0; i < 5; i++) {
         // his tail, where the blocks of it end
         double w = 5 - i * .9, z = 50 + i * 6;
         s.bar(v(86, 1 - i * .8, z - 1), v(84 - i, .2 - i * .8, z + 6.4), X, w, w * .8, i % 2 == 0 ? VOID : SCALE);
      }
   }

   /** Pieces of his neck, each along +z from its own root; the art lays them from his back to his head. */
   private static void neck(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      for (int i = 0; i < NECK; i++) {
         double t = i / (double)(NECK - 1), w = 10 - 5.6 * t;
         s.bone("s" + i, "root", v(0, 0, 0));
         s.bar(v(0, 0, -.5), v(0, 0, 4.5), X, w, w * .84, VOID);
         s.bar(v(0, w * .08, .3), v(0, w * .08, 3.2), X, w * .76, w * .92, SCALE);
         s.bar(v(0, 0, .8), v(0, 0, 2.6), X, w * 1.07, w * .5, SCALE);
         for (int k = -1; k <= 1; k++) {
            s.shard(v(k * w * .32, w * .4, 1.6), v(k * w * .5, w * (k == 0 ? .92 : .76), -1.2), 1.1, HORN);
         }
         for (int k = 0; k < 2; k++) {
            s.bar(v(-w * .32, -w * .4, .7 + k * 2.2), v(w * .32, -w * .4, .7 + k * 2.2), Z, 1.5, .5, HORN);
         }
         s.bone("g" + i, "s" + i, v(0, 0, 0));
         s.ring(v(0, w * .02, 3.6), Z, w * .47, .3, .3, 10, CORONA, 0);
         s.bar(v(-w * .28, -w * .44, 1.8), v(w * .28, -w * .44, 1.8), Z, .5, .3, LIGHT);
      }
   }

   // ---------------------------------------------------------------- warnings and small things

   /** A curtain of shadow across his back, its middle at the root. */
   private static void veil(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      for (int i = 0; i < 30; i++) {
         double x = -21 + i * 1.45, h = 9 + 4 * hash(i, 1, 51);
         s.bone("v" + i % 6, "root", v(0, 12, 0));
         for (int k = 0; k < 2; k++) {
            double q = (hash(i, k, 52) - .5) * .9;
            s.bar(v(x + k * .7, -8, q), v(x + k * .7 + .3 * (hash(i, k, 53) - .5), h - k * 3, q), X, 1.1, .16, k == 0 ? DREAD : UNLIT);
         }
         if (i % 3 == 0) {
            s.bar(v(x, -2 + 7 * hash(i, 5, 51), .5), v(x, 1 + 8 * hash(i, 5, 51), .5), X, .12, .06, CORONA);
         }
      }
   }

   private static void mark(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("rim", "root", v(0, 0, 0));
      s.ring(v(0, .03, 0), Y, .97, .07, .07, 28, WARN, 0);
      s.bone("in", "root", v(0, 0, 0));
      s.disc(v(0, .012, 0), Y, .93, .02, 14, UNLIT);
      s.ring(v(0, .03, 0), Y, .94, .035, .04, 24, WARN, 0);
      s.bone("ticks", "root", v(0, 0, 0));
      for (int i = 0; i < 9; i++) {
         double a = Math.PI * 2 * i / 9;
         s.shard(v(Math.cos(a) * .95, .03, Math.sin(a) * .95), v(Math.cos(a) * .76, .03, Math.sin(a) * .76), .05, WARN);
      }
   }

   /** One block long and wide, forward along +z from the root. */
   private static void lane(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("sides", "root", v(0, 0, 0));
      s.box(-.5, 0, 0, -.45, .06, 1, WARN);
      s.box(.45, 0, 0, .5, .06, 1, WARN);
      s.box(-.5, 0, .985, .5, .06, 1, WARN);
      for (int i = 0; i < 5; i++) {
         s.bone("c" + i, "root", v(0, 0, 0));
         s.bar(v(-.36, .03, 0), v(.01, .03, .07), Y, .07, .03, WARN);
         s.bar(v(.36, .03, 0), v(-.01, .03, .07), Y, .07, .03, WARN);
      }
   }

   /** One row of his scales across his back, in three parts; the state says which one stays down. */
   private static void row(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      for (int p = -1; p <= 1; p++) {
         s.bone("w" + (p + 1), "root", v(0, 0, 0));
         s.box(p * 7 - 3.3, .05, -1.1, p * 7 + 3.3, .1, -1, WARN);
         s.box(p * 7 - 3.3, .05, 1, p * 7 + 3.3, .1, 1.1, WARN);
         s.bone("r" + (p + 1), "root", v(p * 7, -1, 0));
         for (int i = 0; i < 9; i++) {
            double x = p * 7 - 3.1 + i * .78, d = Math.pow(Math.abs(x) / 11, 3) * 4, h = 2 + 1.6 * hash(i, p + 1, 61);
            s.shard(v(x, -1 - d, .5 - i % 2 * .8), v(x + .3 * p, h - d, -.7 - i % 2 * .8), .9, i % 3 == 0 ? HORN : SCALE);
            s.bar(v(x, -1 - d, .6), v(x, .2 - d, .5), X, .3, .1, CORONA);
         }
      }
   }

   /** A light that stays when he lies before the sun. */
   private static void glow(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("floor", "root", v(0, 0, 0));
      s.disc(v(0, .03, 0), Y, 2.3, .05, 16, DAY);
      s.ring(v(0, .05, 0), Y, 2.5, .16, .1, 28, LIGHT, 0);
      s.bone("rays", "root", v(0, 0, 0));
      for (int i = 0; i < 40; i++) {
         double a = Math.PI * 2 * i / 40, h = 1 + 4.5 * hash(i, 1, 62) * hash(i, 2, 62);
         s.bar(v(Math.cos(a) * 2.4, 0, Math.sin(a) * 2.4), v(Math.cos(a) * 2.5, h, Math.sin(a) * 2.5), v(-Math.sin(a), 0, Math.cos(a)), .09, .04, i % 2 == 0 ? LIGHT : DAY);
      }
      s.bone("orb", "root", v(0, 5.4, 0));
      s.disc(v(0, 5.4, 0), Y, .42, .6, 6, LIGHT);
      s.disc(v(0, 5.4, 0), Z, .42, .6, 6, LIGHT);
   }

   /** His empty skin, lain round someone: a ring one block wide in radius, its low end towards +x. */
   private static void coil(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      int n = 22;
      for (int i = 0; i < n; i++) {
         double from = Math.toRadians(34), a = from + (Math.PI * 2 - from * 2) * i / n, b = from + (Math.PI * 2 - from * 2) * (i + 1.15) / n, h = .34 + .3 * Math.sin(Math.PI * i / n);
         s.bone("k" + i, "root", v(Math.cos(a), 0, Math.sin(a)));
         s.bar(v(Math.cos(a), h * .5, Math.sin(a)), v(Math.cos(b), h * .5, Math.sin(b)), Y, h, .26, i % 2 == 0 ? SKIN : SKINL);
         s.shard(v(Math.cos(a) * 1.05, h, Math.sin(a) * 1.05), v(Math.cos(a) * 1.22, h + .22, Math.sin(a) * 1.22), .08, HORN);
      }
      s.bone("low", "root", v(0, 0, 0));
      s.bar(v(.9, .02, -.5), v(.9, .02, .5), Y, .04, .05, DAY);
   }

   /** His tail, as it falls across a back: along z, its middle at the root. */
   private static void lash(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("tail", "root", v(0, 0, -14));
      for (int i = 0; i < 9; i++) {
         double w = 4.4 - i * .3, z = -14 + i * 3;
         s.bar(v(0, w * .42, z - .3), v(0, w * .42, z + 3.4), X, w, w * .84, i % 2 == 0 ? VOID : SCALE);
         s.shard(v(0, w * .8, z + 1), v(0, w * .8 + 1.4, z - 1.4), .8, HORN);
         for (int k = -1; k <= 1; k += 2) {
            s.shard(v(k * w * .4, w * .5, z + 1), v(k * w * .72, w * .7, z - 1), .6, HORN);
         }
      }
      s.shard(v(0, .9, 13), v(0, .6, 18), 1.8, HORN);
   }

   private static void lantern(SculptProps s) {
      s.at(0, 0, 0, 0, 1);
      s.bone("scale", "root", v(-7, 1, 0));
      s.bar(v(-9, 1, 0), v(8, 4.4, 0), Z, 18, 1.4, PB);
      s.bar(v(-7, 2.2, 0), v(6, 4.9, 0), Z, 13, 1.2, PC);
      s.bone("hook", "root", v(0, 0, -10));
      s.limb(v(0, 0, -10), v(0, 26, -12), 1.8, PF);
      s.limb(v(0, 26, -12), v(0, 28, -5), 1.4, PF);
      s.limb(v(0, 28, -5), v(0, 25, -3), 1, PF);
      s.bone("lamp", "root", v(0, 3, 4));
      s.disc(v(0, 4.8, 4), Y, 3.6, 1.6, 6, Sculpt.OLDBRASS);
      s.disc(v(0, 13, 4), Y, 3.4, 1.4, 6, Sculpt.OLDBRASS);
      s.disc(v(0, 14.6, 4), Y, 2, 2, 6, Sculpt.BRASS);
      for (int i = 0; i < 4; i++) {
         double a = Math.PI * (i / 2.0 + .25);
         s.limb(v(Math.cos(a) * 2.9, 4.6, 4 + Math.sin(a) * 2.9), v(Math.cos(a) * 2.7, 13, 4 + Math.sin(a) * 2.7), .7, Sculpt.BRASS);
      }
      s.ring(v(0, 17.2, 4), X, 1.7, .5, .6, 8, Sculpt.BRASS, 0);
      s.bone("flame", "lamp", v(0, 5.6, 4));
      s.disc(v(0, 7.6, 4), Y, 1.5, 3, 5, FIRE);
      s.shard(v(0, 7.6, 4), v(0, 12.6, 4), 2, LIGHT);
   }

   /** An ember of day in a bowl of scales. */
   private static void ember(SculptProps s) {
      s.at(0, 0, 0, 0, 1);
      for (int r = 0; r < 2; r++) {
         for (int i = 0; i < 8; i++) {
            double a = Math.PI * (i + r * .5) / 4, c = Math.cos(a), n = Math.sin(a), q = 9 - r * 2;
            s.bar(v(c * 4, 1 + r * 3, n * 4), v(c * (q + 5), 10 + r * 4, n * (q + 5)), v(-n, 0, c), 8 - r * 2, 1.6, r == 0 ? DA : PA);
         }
      }
      s.disc(v(0, 3, 0), Y, 8, 4, 8, DC);
      s.bone("flame", "root", v(0, 12, 0));
      s.disc(v(0, 13, 0), Y, 5, 7, 8, LIGHT);
      s.disc(v(0, 13, 0), X, 5, 7, 8, LIGHT);
      s.disc(v(0, 13, 0), Z, 5, 7, 8, DAY);
      s.bone("rays", "root", v(0, 13, 0));
      for (int i = 0; i < 12; i++) {
         double a = Math.PI * i / 11;
         s.shard(v(Math.cos(a) * 7, 13 + Math.sin(a) * 7, 0), v(Math.cos(a) * (12 + i % 2 * 5), 13 + Math.sin(a) * (12 + i % 2 * 5), 0), 1.6, CORONA);
      }
   }

   // ---------------------------------------------------------------- what lives on the backs

   /** A louse as wide as a shield; its back is a scale like the others, light on the pale one's side of it. */
   private static void underscale(SculptProps s) {
      s.at(0, 0, 0, 0, 1);
      s.bone("body", "root", v(0, 6, 0));
      s.disc(v(0, 6, 0), Y, 7.6, 4, 9, FLESH);
      s.bar(v(0, 6, -9), v(0, 5.4, 8), X, 9, 3.6, FLESH);
      s.bone("shell", "body", v(0, 8, -9));
      for (int i = 0; i < 4; i++) {
         double z = -9 + i * 5.2, w = i == 0 ? 13 : i == 3 ? 14 : 18;
         s.bar(v(0, 10.6 - Math.abs(i - 1.4) * .8, z), v(0, 9.8 - Math.abs(i - 1.4) * 1.1, z + 7), X, w, 2, i % 2 == 0 ? CHITIN : CHITINL);
         for (int k = -1; k <= 1; k += 2) {
            s.bar(v(k * w * .42, 9.8, z + .4), v(k * (w * .5 + 2), 5.6, z + 1.4), Z, 6, 1.4, i % 2 == 0 ? CHITINL : CHITIN);
         }
      }
      s.bar(v(0, 12, -7), v(0, 11, 9), X, 2.4, 1.4, CHITINL);
      s.bone("head", "body", v(0, 6, 9));
      s.disc(v(0, 6, 10.4), Z, 4, 4, 7, CHITIN);
      for (int k = -1; k <= 1; k += 2) {
         s.box(k * 2.2 - .8, 6.6, 12, k * 2.2 + .8, 8, 13, NIGHT);
         s.limb(v(k * 1.8, 8.4, 11), v(k * 6, 12.4, 17), .6, CHITINL);
         s.bone(k < 0 ? "jawR" : "jawL", "head", v(k * 2.4, 5, 12));
         s.bar(v(k * 2.6, 5, 11.6), v(k * 3.8, 4.4, 15), Y, 1.4, 1.6, CHITINL);
         s.shard(v(k * 3.8, 4.4, 14.6), v(k * .6, 4, 18.4), 1.5, Sculpt.BONE);
      }
      for (int i = 0; i < 6; i++) {
         int k = i % 2 * 2 - 1;
         double z = -5 + (i / 2) * 5;
         s.bone("leg" + i, "body", v(k * 6, 6, z));
         s.limb(v(k * 6, 6, z), v(k * 11.4, 8.6, z + (i / 2 - 1) * 2), 1.7, CHITIN);
         s.limb(v(k * 11.4, 8.6, z + (i / 2 - 1) * 2), v(k * 14, .3, z + (i / 2 - 1) * 4), 1.2, CHITINL);
      }
   }

   private static Sculpt.Mat side(int k) {
      return k < 0 ? UNLIT : LIT;
   }

   /** Split from head to foot: one side lit by a sun that is not there. */
   private static void halfshade(SculptProps s) {
      s.at(0, 0, 0, 0, 1);
      for (int k = -1; k <= 1; k += 2) {
         String n = k < 0 ? "R" : "L";
         Sculpt.Mat m = side(k);
         s.bone("leg" + n, "root", v(k * 2.2, 20, 0));
         s.limb(v(k * 2.2, 20, 0), v(k * 2.8, 10, 1.4), 2.5, m);
         s.bone("shin" + n, "leg" + n, v(k * 2.8, 10, 1.4));
         s.limb(v(k * 2.8, 10.4, 1.4), v(k * 3, 1, -1), 1.8, m);
         s.bar(v(k * 3, .7, -1.6), v(k * 3.2, .7, 4.4), X, 2, 1.3, m);
      }
      s.bone("body", "root", v(0, 20, 0));
      for (int k = -1; k <= 1; k += 2) {
         Sculpt.Mat m = side(k);
         s.box(k < 0 ? -3.2 : 0, 19, -1.8, k < 0 ? 0 : 3.2, 24, 1.8, m);
         s.bar(v(k * 1.6, 23, 0), v(k * 2.4, 33, -.4), X, 4, 4.6, m);
         s.bar(v(k * .6, 33.6, -.2), v(k * 6.4, 32.6, -.4), Y, 2.6, 3.8, m);
         for (int i = 0; i < 4; i++) {
            // what hangs from the waist
            double x = k * (1 + i * 1.1);
            s.bar(v(x, 21, -1.6), v(x * 1.5, 6 + 3 * hash(i, k + 1, 71), -3.4 - hash(i, k + 2, 71) * 2), X, 1.3, .4, m);
            s.bar(v(x, 21, 1.8), v(x * 1.3, 10 + 4 * hash(i, k + 1, 72), 2.4), X, 1.2, .4, m);
         }
      }
      s.box(-.35, 19, 1.9, .35, 33.4, 2.6, CORONA);
      s.bone("head", "body", v(0, 34, 0));
      for (int k = -1; k <= 1; k += 2) {
         Sculpt.Mat m = side(k);
         s.box(k < 0 ? -2.6 : 0, 35, -2.6, k < 0 ? 0 : 2.6, 41, 2.6, m);
         s.shard(v(k * 1.8, 40, -.6), v(k * 4.6, 46.5, -4), 1.6, m);
         s.shard(v(k * 1, 40.6, .4), v(k * 1.6, 48, -2.4), 1.3, m);
      }
      s.box(-2, 37.6, 2.5, -.6, 38.8, 3.1, LIGHT);
      s.box(.6, 37.6, 2.5, 2, 38.8, 3.1, UNLIT);
      for (int k = -1; k <= 1; k += 2) {
         String n = k < 0 ? "R" : "L";
         Sculpt.Mat m = side(k);
         s.bone("arm" + n, "body", v(k * 5.8, 32.4, 0));
         s.limb(v(k * 5.8, 32.4, 0), v(k * 7.4, 22.6, 1), 1.9, m);
         s.bone("fore" + n, "arm" + n, v(k * 7.4, 22.6, 1));
         s.limb(v(k * 7.4, 23, 1), v(k * 7, 14.6, 5), 1.5, m);
         // each has one blade, a sickle like the rim of a hidden sun
         double[] p = null;
         for (int i = 0; i <= 7; i++) {
            double a = -.5 + i * .3;
            double[] e = v(k * 7, 14.4 - 8 + 8 * Math.cos(a), 5 + 12 * Math.sin(a) * .9 + 4);
            if (p != null) {
               s.bar(p, e, X, .6, 2.5 - i * .26, k < 0 ? CORONA : UNLIT);
            }
            p = e;
         }
      }
   }

   /** A wyrmling, all wing and mouth. */
   private static void gloamling(SculptProps s) {
      s.at(0, 0, 0, 0, 1);
      s.bone("body", "root", v(0, 9, 0));
      s.bar(v(0, 9, -7), v(0, 9.6, 6), X, 5.6, 5, FLESH);
      s.bar(v(0, 11.4, -6), v(0, 12, 5), X, 4, 1.4, DB);
      for (int i = 0; i < 4; i++) {
         s.shard(v(0, 12, -5 + i * 3.2), v(0, 15 - i * .3, -8 + i * 3.2), 1, DF);
      }
      s.bone("head", "body", v(0, 10, 6));
      s.bar(v(0, 11, 4.6), v(0, 11.6, 13), X, 7, 4.4, DM);
      s.bar(v(0, 13.6, 5), v(0, 13, 11.6), X, 4, 1.2, DB);
      for (int k = -1; k <= 1; k += 2) {
         s.box(k * 3.5 - .5, 11.2, 7.4, k * 3.5 + .5, 12.8, 9.6, NIGHT);
         s.shard(v(k * 2.8, 13, 6), v(k * 5.4, 17, 1), 1.5, DF);
         for (int i = 0; i < 4; i++) {
            s.shard(v(k * (3 - i * .1), 9.4, 7 + i * 1.7), v(k * (3 - i * .1), 7, 7.4 + i * 1.7), .8, Sculpt.BONE);
         }
      }
      s.bone("jaw", "head", v(0, 8.6, 5.6));
      s.bar(v(0, 7.6, 5), v(0, 6.8, 12.6), X, 6.4, 1.7, DM);
      s.bar(v(0, 8.5, 6), v(0, 7.8, 11.4), X, 4.6, .6, LIGHT);
      for (int k = -1; k <= 1; k += 2) {
         String n = k < 0 ? "R" : "L";
         s.bone("wing" + n, "body", v(k * 2.6, 11, 1));
         s.limb(v(k * 2.6, 11, 1), v(k * 15, 13, 5), 1.6, DF);
         s.bone("tip" + n, "wing" + n, v(k * 15, 13, 5));
         double[] w = v(k * 15, 13, 5);
         double[][] f = {v(k * 33, 12, -2), v(k * 29, 11, -11), v(k * 21, 10.6, -16)};
         for (int i = 0; i < 3; i++) {
            s.limb(w, f[i], .9 - i * .1, DF);
         }
         sail(s, w, f[0], f[1], DN);
         sail(s, w, f[1], f[2], DM);
         s.bone("wing" + n, "body", null);
         sail(s, w, f[2], v(k * 2.6, 10, -6), DN);
         sail(s, w, v(k * 2.6, 10, -6), v(k * 2.6, 11, 1), DM);
      }
      s.bone("tail", "body", v(0, 9, -7));
      for (int i = 0; i < 6; i++) {
         s.bar(v(0, 9 + i * .2, -6.6 - i * 3), v(0, 9.2 + i * .2, -10 - i * 3), X, 3.4 - i * .5, 3 - i * .42, i % 2 == 0 ? FLESH : DB);
      }
      for (int k = -1; k <= 1; k += 2) {
         s.bar(v(0, 10, -23), v(k * 5, 10.4, -29), Y, 2.8, .4, DN);
      }
   }

   /** A thin triangle of strips from a corner to the far side. */
   private static void sail(SculptProps s, double[] w, double[] a, double[] b, Sculpt.Mat m) {
      int n = 5;
      for (int i = 0; i < n; i++) {
         double[] p = mix(w, a, (i + .5) / n), q = mix(w, b, (i + .5) / n);
         double far = Math.sqrt(Sculpt.dot(Sculpt.sub(a, w), Sculpt.sub(a, w))) / n;
         s.bar(p, q, Sculpt.norm(Sculpt.sub(a, w)), far * 1.12, .34, m);
      }
   }

   /** Who rode them: a saddle for a shield, a hook on a pole. */
   private static void outrider(SculptProps s) {
      s.at(0, 0, 0, 0, 1);
      for (int k = -1; k <= 1; k += 2) {
         String n = k < 0 ? "R" : "L";
         s.bone("leg" + n, "root", v(k * 3.4, 15, 0));
         s.bar(v(k * 3.4, 15.6, 0), v(k * 5.2, 8, 2.4), X, 3.8, 4, STRAP);
         s.bone("shin" + n, "leg" + n, v(k * 5.2, 8, 2.4));
         s.bar(v(k * 5.2, 8.6, 2.4), v(k * 4.6, 1, 0), X, 3, 3.2, RAG);
         s.box(k * 4.6 - 1.9, 0, -2.2, k * 4.6 + 1.9, 2, 4.4, STRAP);
         s.ring(v(k * 5, 6, 1.6), Y, 2.2, .7, 1, 8, Sculpt.OLDBRASS, 0);
      }
      s.bone("body", "root", v(0, 15, 0));
      s.disc(v(0, 16, 0), Y, 5, 4, 7, STRAP);
      s.bar(v(0, 17, 0), v(0, 28, 1.6), X, 9, 6, RAG);
      s.bar(v(0, 28.6, .8), v(0, 31.6, .6), X, 13, 6.6, STRAP);
      for (int k = -1; k <= 1; k += 2) {
         s.bar(v(k * 4, 30.6, 4), v(-k * 3.6, 17, 3.6), Z, 1.6, .8, Sculpt.LEATHER);
         s.box(-1.1, 23, 4, 1.1, 25.2, 5.2, Sculpt.BRASS);
         s.shard(v(k * 5.6, 31.6, -.4), v(k * 9, 35, -3.4), 2.4, DF);
      }
      // the long coat the wind has torn, and the strap he is tied with
      for (int i = 0; i < 8; i++) {
         double x = -4.6 + i * 1.32;
         s.bone("coat" + i % 2, "body", v(0, 17, -3));
         s.bar(v(x, 18, -2.8), v(x * 1.35, 3 + 4 * hash(i, 1, 81), -8 - 4 * hash(i, 2, 81)), X, 1.7, .5, i % 3 == 0 ? STRAP : RAG);
      }
      s.bone("strap", "body", v(0, 17, -4));
      for (int i = 0; i < 6; i++) {
         s.bar(v(i * .5, 17 - i * 1.4, -4 - i * 2.6), v(i * .5 + .5, 15.6 - i * 1.4, -6.8 - i * 2.6), X, 1.8, .6, Sculpt.LEATHER);
      }
      s.box(1.6, 7, -21, 4.6, 10, -18.6, Sculpt.OLDBRASS);
      s.bone("head", "body", v(0, 31.6, 1));
      s.disc(v(0, 34.6, 1.4), Y, 3.4, 5.4, 7, RAG);
      s.disc(v(0, 37.6, .6), Y, 4, 2.6, 7, STRAP);
      s.bar(v(0, 38.6, 1), v(0, 35, -7), X, 5, 1.8, STRAP);
      for (int k = -1; k <= 1; k += 2) {
         // flying glasses, one still lit
         s.disc(v(k * 1.6, 35.4, 4.6), Z, 1.5, 1.2, 7, Sculpt.BRASS);
         s.disc(v(k * 1.6, 35.4, 5), Z, 1, 1.2, 6, k < 0 ? DAY : UNLIT);
      }
      s.bone("armL", "body", v(6.4, 29.6, 1));
      s.limb(v(6.4, 29.6, 1), v(8, 21, 4), 2.8, RAG);
      s.bone("foreL", "armL", v(8, 21, 4));
      s.limb(v(8, 21, 4), v(5, 19, 10), 2.4, STRAP);
      // the saddle, held before him
      s.bar(v(4, 28, 11), v(4, 9, 11), X, 11, 2.6, Sculpt.LEATHER);
      s.bar(v(4, 29.6, 10.4), v(4, 26, 13.2), X, 9, 3.4, STRAP);
      s.bar(v(4, 11, 11), v(4, 7.6, 14), X, 12, 2.6, STRAP);
      for (int i = 0; i < 6; i++) {
         s.disc(v(4 + (i % 2 * 2 - 1) * 4.4, 12 + i / 2 * 6, 12.4), Z, .8, .8, 5, Sculpt.BRASS);
      }
      s.disc(v(4, 19, 12.6), Z, 2.4, 1, 8, Sculpt.OLDBRASS);
      s.bone("armR", "body", v(-6.4, 29.6, 1));
      s.limb(v(-6.4, 29.6, 1), v(-8.4, 21, 0), 2.8, RAG);
      s.bone("foreR", "armR", v(-8.4, 21, 0));
      s.limb(v(-8.4, 21, 0), v(-8.6, 17, 6), 2.4, STRAP);
      s.bone("pole", "foreR", v(-8.6, 17, 6));
      s.limb(v(-8.6, 17, -14), v(-8.6, 17, 30), 1.2, PF);
      s.limb(v(-8.6, 17, 30), v(-8.6, 20.6, 34), 1.4, Sculpt.STEEL);
      s.limb(v(-8.6, 20.6, 34), v(-8.6, 18.6, 38), 1.3, Sculpt.STEEL);
      s.shard(v(-8.6, 18.6, 38), v(-8.6, 12.6, 33), 1.7, Sculpt.STEEL);
      s.shard(v(-8.6, 17, 29), v(-8.6, 17, 41), 1.5, Sculpt.STEEL);
      s.ring(v(-8.6, 17, 26), Z, 1.2, .6, 1.2, 8, Sculpt.BRASS, 0);
   }

   /** Fat with light it has sucked out of the scales. */
   private static void noonleech(SculptProps s) {
      s.at(0, 0, 0, 0, 1);
      s.bone("body", "root", v(0, 18, 0));
      double[] r = {9, 14, 17.5, 18.5, 17, 13, 8};
      for (int i = 0; i < 7; i++) {
         double z = -19 + i * 5.8;
         s.disc(v(0, 18.5 - Math.abs(i - 3) * .6, z), Z, r[i], 5, 11, i % 2 == 0 ? FLESH : CHITIN);
         if (i < 6) {
            s.bone("seam" + i % 3, "body", v(0, 18, 0));
            s.disc(v(0, 18.2 - Math.abs(i - 2.6) * .6, z + 2.9), Z, Math.min(r[i], r[i + 1]) * .985 + .5, 1.5, 11, LIGHT);
            s.bone("body", "root", null);
         }
         for (int k = -2; k <= 2; k++) {
            // it has grown plates like those it feeds under
            double a = k * .42;
            s.bar(v(Math.sin(a) * r[i], 18.5 + Math.cos(a) * r[i], z - 3), v(Math.sin(a) * (r[i] + 1.6), 18.5 + Math.cos(a) * (r[i] + 1.6), z + 3.6), v(Math.cos(a), -Math.sin(a), 0), r[i] * .38, 1.4, (i + k & 1) == 0 ? CHITIN : CHITINL);
         }
      }
      for (int i = 0; i < 10; i++) {
         int k = i % 2 * 2 - 1;
         double z = -14 + i / 2 * 6.5;
         s.bone("leg" + i, "body", v(k * 11, 8, z));
         s.limb(v(k * 10, 9, z), v(k * 19, 8, z + 1), 2.6, FLESH);
         s.limb(v(k * 19, 8.4, z + 1), v(k * 21.6, .6, z + 3), 1.9, CHITINL);
      }
      s.bone("head", "body", v(0, 17, 17));
      s.disc(v(0, 17, 19), Z, 9.4, 6, 10, CHITIN);
      s.ring(v(0, 17, 22.6), Z, 8.4, 2.4, 2.6, 14, FLESH, 0);
      s.disc(v(0, 17, 21.4), Z, 6, 2, 9, LIGHT);
      for (int i = 0; i < 12; i++) {
         double a = Math.PI * i / 6;
         s.bone("t" + i % 3, "head", v(0, 17, 23));
         s.shard(v(Math.cos(a) * 7.6, 17 + Math.sin(a) * 7.6, 23), v(Math.cos(a) * 3, 17 + Math.sin(a) * 3, 26), 2, Sculpt.BONE);
      }
      s.bone("head", "body", null);
      for (int k = -1; k <= 1; k += 2) {
         for (int i = 0; i < 3; i++) {
            s.disc(v(k * (7 + i * .5), 23 - i * 3.4, 20.6), v(k, .3, 1), 1.1, 1.2, 5, NIGHT);
         }
         s.limb(v(k * 5, 25, 20), v(k * 11, 33, 28), .9, CHITINL);
      }
   }

   /** The cast skin of his young head and neck, standing by itself, open along the belly, nothing in it. */
   private static void shed(SculptProps s) {
      s.at(0, 0, 0, 0, 1);
      double[][] at = {{0, 3, -46}, {0, 4, -30}, {0, 6, -14}, {0, 14, -2}, {0, 26, 2}, {0, 38, -1}, {0, 48, 2}};
      double[] w = {7, 11, 14, 15, 14, 12, 11};
      String[] bone = {"t1", "t0", "low", "mid", "high", "top"};
      String[] parent = {"t0", "low", "root", "low", "mid", "high"};
      int[] order = {2, 1, 0, 3, 4, 5};
      for (int i : order) {
         double[] a = at[i], b = at[i + 1];
         s.bone(bone[i], parent[i], i < 3 ? v(b[0], b[1], b[2]) : v(a[0], a[1], a[2]));
         for (int j = 0; j < 3; j++) {
            // hoops with gaps: one sees through it
            double[] q = mix(a, b, j / 3.0), e = mix(a, b, j / 3.0 + .3);
            double u = w[i] + (w[i + 1] - w[i]) * j / 3;
            boolean up = i > 2;
            double[] back = up ? v(0, 0, -1) : v(0, 1, 0);
            s.bar(plus(q, scale(back, u * .42)), plus(e, scale(back, u * .42)), X, u * .8, 1, j == 1 ? SKINL : SKIN);
            for (int k = -1; k <= 1; k += 2) {
               s.bar(plus(q, v(k * u * .46, up ? 0 : u * .06, 0)), plus(e, v(k * u * .46, up ? 0 : u * .06, 0)), up ? Z : Y, u * .72, .8, j == 1 ? SKIN : SKINL);
               s.bar(plus(plus(q, v(k * u * .42, 0, 0)), scale(back, -u * .34)), plus(plus(e, v(k * u * .3, 0, 0)), scale(back, -u * .4)), X, u * .22, .6, SKINL);
            }
            if (j != 1) {
               s.shard(plus(q, scale(back, u * .44)), plus(plus(q, scale(back, u * .8)), up ? v(0, -3, 0) : v(0, 0, -4)), 1.6, HORN);
            }
         }
      }
      s.bone("head", "top", v(0, 49, 2));
      s.bar(v(0, 54, -4), v(0, 52, 9), X, 13, 1.4, SKIN);
      s.bar(v(0, 53, 8), v(0, 48.6, 21), X, 9.6, 1.4, SKINL);
      for (int k = -1; k <= 1; k += 2) {
         s.bar(v(k * 6, 50, -4), v(k * 5.4, 49, 9), Y, 1.2, 7.6, SKINL);
         s.bar(v(k * 4.8, 49, 8), v(k * 3, 47, 20), Y, 1, 4.4, SKIN);
         s.ring(v(k * 6.8, 51.4, 4), v(k, .1, .4), 2.4, .9, 1, 9, HORN, 0);
         double[] q = v(k * 5, 54, -3);
         for (int i = 0; i < 3; i++) {
            double[] e = v(k * (5 + (i + 1) * 2.6), 54 + (i + 1) * 3, -3 - (i + 1) * 4.4);
            s.limb(q, e, 2 - i * .5, HORN);
            q = e;
         }
         for (int i = 0; i < 5; i++) {
            s.shard(v(k * (4.4 - i * .3), 47.4 - i * .3, 10 + i * 2.2), v(k * (4.2 - i * .3), 44.4 - i * .3, 10.4 + i * 2.2), 1, SKINL);
         }
      }
      s.bone("jaw", "head", v(0, 46, -1));
      s.bar(v(0, 44.4, -1), v(0, 41.6, 18), X, 8, 1.1, SKIN);
      s.bone("rag", "mid", v(0, 24, 4));
      for (int i = 0; i < 7; i++) {
         double x = -7 + i * 2.3;
         s.bar(v(x, 22 + 6 * hash(i, 1, 91), 6), v(x * 1.2, 6 + 6 * hash(i, 2, 91), 9 + 3 * hash(i, 3, 91)), X, 1.9, .4, i % 2 == 0 ? SKIN : SKINL);
      }
   }

   private static double[] scale(double[] a, double by) {
      return v(a[0] * by, a[1] * by, a[2] * by);
   }

   // ---------------------------------------------------------------- Umbral

   /** His head and his crown, its joint at (0, y, z). */
   private static void head(SculptProps s, String on, double y, double z, boolean low) {
      Function<double[], double[]> at = p -> v(p[0], p[1] - 134 + y, p[2] - 2 + z);
      s.bone("crown", on, at.apply(v(0, 140, 4)));
      s.ring(at.apply(v(0, 140, 4)), v(0, .1, 1), 22, 5, 3, 30, VOID, 0);
      for (int i = 0; i < 26; i++) {
         double a = Math.PI * 2 * i / 26 + .06, r = i % 2 == 0 ? 56 : 42, n = Math.sin(a), c = Math.cos(a);
         if (n < (low ? -.5 : -.8)) {
            continue;
         }
         s.bone("ray" + i % 4, "crown", at.apply(v(0, 140, 4)));
         s.shard(at.apply(v(c * 22, 140 + n * 22, 3)), at.apply(v(c * r, 140 + n * r, -10)), 5.4, i % 2 == 0 ? HORN : SCALE);
         s.bone("fire" + i % 4, "ray" + i % 4, at.apply(v(0, 140, 4)));
         s.limb(at.apply(v(c * 26, 140 + n * 26, 2)), at.apply(v(c * (r - 14), 140 + n * (r - 14), -3)), 1.4, CORONA);
      }
      s.bone("ring", "crown", at.apply(v(0, 140, 4)));
      s.ring(at.apply(v(0, 140, 5)), v(0, .1, 1), 25, 1.6, 2, 40, LIGHT, 0);
      s.bone("head", on, at.apply(v(0, 134, 2)));
      s.bar(at.apply(v(0, 146, -6)), at.apply(v(0, 142, 24)), X, 26, 18, VOID);
      s.bar(at.apply(v(0, 145, 18)), at.apply(v(0, 134, 52)), X, 19, 12, SCALE);
      s.bar(at.apply(v(0, 138, 46)), at.apply(v(0, 129, 66)), X, 13, 8, VOID);
      s.bar(at.apply(v(0, 153, -2)), at.apply(v(0, 141, 54)), X, 5, 4, HORN);
      s.bar(at.apply(v(0, 133, 20)), at.apply(v(0, 126.6, 54)), X, 9, 3, CORONA);
      for (int k = -1; k <= 1; k += 2) {
         s.disc(at.apply(v(k * 11, 147, 20)), v(k, .1, .5), 3, 1, 5, VOID);
         s.bar(at.apply(v(k * 9, 153, 6)), at.apply(v(k * 8, 147, 34)), X, 6, 4, HORN);
         s.bar(at.apply(v(k * 9.6, 141, 20)), at.apply(v(k * 6.6, 132, 60)), X, 2.4, 4, HORN);
         double[] q = v(k * 10, 152, -2);
         for (int i = 0; i < 5; i++) {
            double t = (i + 1) / 5.0;
            double[] e = v(k * (10 + 14 * t), 152 + 16 * t, -2 - 34 * t);
            s.limb(at.apply(q), at.apply(e), 7 - 5.4 * t, HORN);
            q = e;
         }
         for (int i = 0; i < 4; i++) {
            s.shard(at.apply(v(k * 11, 142 - i * 5, 2)), at.apply(v(k * (20 - i * 2), 139 - i * 7, -9 + i * 2)), 4, i % 2 == 0 ? HORN : SCALE);
         }
         for (int i = 0; i < 7; i++) {
            s.shard(at.apply(v(k * (8 - i * .5), 136 - i * 1.4, 28 + i * 5)), at.apply(v(k * (8 - i * .5), 127 - i * 1.4, 29 + i * 5)), 2.4, Sculpt.BONE);
         }
      }
      s.bone("eyes", "head", at.apply(v(0, 147, 20)));
      for (int k = -1; k <= 1; k += 2) {
         s.ring(at.apply(v(k * 11.4, 147, 20)), v(k, .1, .5), 3.6, 1.2, 1.4, 12, LIGHT, 0);
      }
      s.bone("jaw", "head", at.apply(v(0, 131, 6)));
      s.bar(at.apply(v(0, 130, 4)), at.apply(v(0, 122, 54)), X, 17, 6, VOID);
      s.bar(at.apply(v(0, 126, 6)), at.apply(v(0, 119, 40)), X, 11, 4, SCALE);
      for (int k = -1; k <= 1; k += 2) {
         for (int i = 0; i < 5; i++) {
            s.shard(at.apply(v(k * (7 - i * .4), 130 - i * 1.2, 24 + i * 5.6)), at.apply(v(k * (7.4 - i * .4), 138 - i * 1.2, 24 + i * 5.6)), 2, Sculpt.BONE);
         }
      }
      s.bone("glow", "jaw", at.apply(v(0, 131, 12)));
      s.bar(at.apply(v(0, 133, 12)), at.apply(v(0, 127, 48)), X, 11, 4, LIGHT);
      // what bursts out of him at the end
      s.bone("burst", "head", at.apply(v(0, 134, 50)));
      for (int i = 0; i < 12; i++) {
         double a = Math.PI * i / 6, r = 26 + i % 3 * 12;
         s.shard(at.apply(v(Math.cos(a) * 3, 132 + Math.sin(a) * 3, 52)), at.apply(v(Math.cos(a) * r, 132 + Math.sin(a) * r, 80 + i % 2 * 24)), 3.4, LIGHT);
      }
   }

   private static void maw(SculptProps s) {
      s.at(0, 0, 0, 0, 1);
      s.bone("body", "root", v(0, 22, 0));
      s.bar(v(0, 24, -26), v(0, 23, 4), X, 24, 22, VOID);
      s.bar(v(0, 26, -22), v(0, 25, -2), X, 19, 23, SCALE);
      head(s, "body", 20, 2, true);
      // light between the scales of his neck
      s.bone("core", "body", v(0, 22, -10));
      s.ring(v(0, 23.6, -14), Z, 12.6, 1.2, 1.4, 14, CORONA, 0);
   }

   /** All of him as he comes: he looks towards +z; about eleven blocks to the top of the crown. */
   private static void umbral(SculptProps s) {
      s.at(0, 0, 0, 0, 1);
      double[][] up = {{0, 18, -34, 42}, {0, 24, -14, 44}, {0, 42, 4, 46}, {0, 66, 8, 44}, {0, 88, 2, 36}, {0, 106, -6, 29}, {0, 122, -4, 25}, {0, 136, 4, 22}};
      String[] bone = {"hip", "hip", "body", "body", "neckA", "neckA", "neckB"};
      s.bone("hip", "root", v(0, 20, -20));
      s.bone("body", "hip", v(0, 36, 0));
      s.bone("neckA", "body", v(0, 80, 4));
      s.bone("neckB", "neckA", v(0, 112, -5));
      for (int i = 1; i < up.length; i++) {
         s.bone(bone[i - 1], "root", null);
         piece(s, up[i - 1], up[i], up[i][3], i > 2);
      }
      double[][] tail = {{0, 18, -30, 42}, {0, 15, -62, 38}, {4, 13, -94, 34}, {12, 11, -124, 29}, {22, 9, -152, 24}, {30, 7, -178, 18}, {34, 5, -202, 12}, {36, 4, -224, 7}};
      for (int i = 1; i < tail.length; i++) {
         s.bone("t" + (i - 1), i == 1 ? "hip" : "t" + (i - 2), v(tail[i - 1][0], tail[i - 1][1], tail[i - 1][2]));
         piece(s, tail[i - 1], tail[i], tail[i][3], false);
      }
      // the plates of his breast, and what he keeps behind them
      for (int i = 0; i < 9; i++) {
         double y = 26 + i * 9, z = 25 + 6 * Math.sin(i * .5) - (i > 5 ? (i - 5) * 5 : 0), w = 30 - i * 1.8;
         s.bone("plate" + i % 3, "body", v(0, 60, 20));
         s.bar(v(-w / 2, y, z), v(w / 2, y, z), Y, 6.4, 5, HORN);
         s.bone("core", "body", v(0, 60, 16));
         s.bar(v(-w / 2 + 2, y + 4.4, z - 2), v(w / 2 - 2, y + 4.4, z - 2), Y, 2.4, 4, LIGHT);
      }
      for (int k = -1; k <= 1; k += 2) {
         String n = k < 0 ? "R" : "L";
         double[] sh = v(k * 22, 70, 4), el = v(k * 54, 62, 2), wr = v(k * 58, 26, 24), ha = v(k * 57, 7, 34);
         s.bone("arm" + n, "body", sh);
         s.limb(sh, el, 17, VOID);
         s.limb(mix(sh, el, .2), mix(sh, el, .9), 12, SCALE);
         s.bar(mix(sh, el, .15), mix(sh, el, .8), Z, 13, 18.4, SCALE);
         s.disc(sh, X, 14, 14, 7, SCALE);
         s.bone("fore" + n, "arm" + n, el);
         s.limb(el, wr, 14, VOID);
         s.bar(mix(el, wr, .1), mix(el, wr, .8), X, 15.4, 9, SCALE);
         s.shard(el, v(k * 68, 84, -14), 9, HORN);
         s.shard(mix(el, wr, .3), v(k * 68, 52, -6), 6, HORN);
         s.bone("hand" + n, "fore" + n, wr);
         s.limb(wr, ha, 12, SCALE);
         for (int f = -1; f <= 2; f++) {
            double[] kn = v(k * 57 + f * 9 - 4, 9, 46), ti = v(k * 57 + f * 12 - 5, 1, 60);
            s.limb(ha, kn, 6, VOID);
            s.shard(kn, ti, 5, HORN);
         }
      }
      head(s, "neckB", 134, 2, false);
   }

   private static void piece(SculptProps s, double[] a, double[] b, double w, boolean stands) {
      for (int j = 0; j < 3; j++) {
         double t = j / 3.0;
         double[] q = mix(v(a[0], a[1], a[2]), v(b[0], b[1], b[2]), t - .06), e = mix(v(a[0], a[1], a[2]), v(b[0], b[1], b[2]), t + .4);
         s.bar(q, e, X, w * (1 - .05 * j), w * .86, j % 2 == 0 ? VOID : SCALE);
         for (int k = -1; k <= 1; k += 2) {
            s.shard(v(q[0] + k * w * .34, q[1] + (stands ? 0 : w * .36), q[2] - (stands ? w * .36 : 0)), v(q[0] + k * w * .62, q[1] + w * .2 + (stands ? -8 : 8), q[2] - w * .8), Math.max(2, w * .15), HORN);
         }
      }
   }
}
