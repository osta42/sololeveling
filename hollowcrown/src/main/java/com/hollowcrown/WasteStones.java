package com.hollowcrown;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.AmethystClusterBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** The singing stones: a broken ring of dark monoliths, leaning, fallen and afloat, lit by the crystal seams that run through them. */
final class WasteStones {
   private static final BlockState SEAM = Blocks.AMETHYST_BLOCK.defaultBlockState(), GLOW = Blocks.CRYING_OBSIDIAN.defaultBlockState();
   private static final Direction[] SIDES = Direction.values();

   /** Angle (degrees, 0 east, 90 south), distance out, lean (+ inwards), length, half width, height of its foot over the ground (0 stands, more floats). */
   private static final double[][] RING = {
         {262, 14, 0.10, 26, 2.7, 0}, {302, 15, 0.30, 17, 2.4, 0}, {338, 14, -0.12, 14, 2.1, 6}, {22, 15, 0.16, 21, 2.4, 0}, {100, 15, 0.22, 15, 2.3, 0},
         {142, 14, -0.22, 21, 2.5, 0}, {182, 15, 0.05, 14, 2.4, 6}, {222, 15, 0.34, 16, 2.3, 0}};

   private WasteStones() {
   }

   static void draw(WasteKit k) {
      floor(k);
      for (int i = 0; i < RING.length; i++) {
         stone(k, i, RING[i]);
      }
      // the one that fell outwards lies broken in two, in the gap to the south-east
      double fx = 9.5, fz = 11.5;
      int fy = k.g(10, 12);
      k.slabStone(fx, fy + 1.2, fz, 1, 0.03, 0.72, 6.2, 2.2, 1.9, 0.95, 1.1, grain(k, 20, 2.2, false));
      k.slabStone(fx + 6.6, fy + 0.9, fz + 4.4, 1, -0.05, 0.5, 5.2, 2.0, 1.6, 0.6, 1.5, grain(k, 21, 1.9, false));
      heart(k);
      clusters(k);
      k.chest(1, k.y0 - 2, -4, Direction.SOUTH, "cache");
      k.guard(0, k.y0 - 2, 4);
      k.guard(-8, k.g(-8, 5) + 1, 5);
      k.guard(9, k.g(9, -4) + 1, -4);
      k.guard(18, k.g(18, 5) + 1, 5);
      k.drifts(0.8);
   }

   /** A sunk round floor of dark stone, three steps down, cracked by seams that run out to each stone. */
   private static void floor(WasteKit k) {
      WasteKit.Stuff dark = k.worn(Blocks.POLISHED_DEEPSLATE, Blocks.DEEPSLATE_TILES, Blocks.CRACKED_DEEPSLATE_TILES);
      WasteKit.Stuff scorched = k.worn(Blocks.TUFF, Blocks.GRAY_CONCRETE_POWDER, Blocks.SMOOTH_BASALT);
      for (int x = -20; x <= 20; x++) {
         for (int z = -20; z <= 20; z++) {
            double d = Math.hypot(x, z) + 0.8 * k.noise(x, z, 5, 3);
            int top = d < 5.4 ? k.y0 - 3 : d < 6.6 ? k.y0 - 2 : d < 7.8 ? k.y0 - 1 : k.g(x, z);
            if (d < 7.8) {
               k.foot(x, z, top, dark);
               k.clear(x, z, top + 1, Math.max(k.g(x, z), top) + 2);
               k.keep(x, z);
            } else if (d < 17 + 3 * k.noise(x, z, 6, 4) && k.noise(x, z, 3.4, 5) < 0.75 - 0.075 * (d - 7)) {
               k.set(x, top, z, scorched);
            }
         }
      }
      for (double[] s : RING) {
         double a = Math.toRadians(s[0]);
         for (double r = 3; r < s[1] - 1; r += 0.4) {
            double w = a + 0.16 * Math.sin(r * 0.8 + s[0]);
            int x = (int) Math.round(r * Math.cos(w)), z = (int) Math.round(r * Math.sin(w)), y = k.g(x, z);
            while (!k.solid(x, y, z)) {
               y--;
            }
            if (k.chance(x, 1, z) < 0.85) {
               k.set(x, y, z, k.chance(x, 2, z) < 0.3 ? GLOW : k.chance(x, 2, z) < 0.6 ? SEAM : Blocks.OBSIDIAN.defaultBlockState());
               k.set(x, y + 1, z, WasteKit.AIR);
               k.keep(x, z);
            }
         }
      }
   }

   private static void stone(WasteKit k, int i, double[] s) {
      double a = Math.toRadians(s[0]), c = Math.cos(a), n = Math.sin(a), lean = s[2], afloat = s[5];
      double x = s[1] * c, z = s[1] * n;
      int y = k.g((int) Math.round(x), (int) Math.round(z));
      double turn = a + Math.PI / 2 + 0.35 * k.noise(x * 7, z * 7, 9, 6);
      // away from the ring's middle at the foot, so that leaning stones lean over it
      k.slabStone(x, y + (afloat > 0 ? afloat + 1 : -3), z, -c * lean, 1, -n * lean, s[3] + (afloat > 0 ? 0 : 3), s[4], s[4] * 0.72, 0.62, turn, grain(k, i, s[4], afloat > 0));
      if (afloat > 0) {
         // the stump it broke from, and shards on their way up
         k.slabStone(x + 0.8 * c, y - 3, z + 0.8 * n, c * 0.1, 1, n * 0.1, 6, s[4], s[4] * 0.8, 0.8, turn + 0.2, grain(k, i + 30, s[4], false));
         k.slabStone(x - 2.4 * n, y + 4.5, z + 2.4 * c, 0.3, 1, -0.2, 2.6, 1.0, 0.9, 0.5, turn, grain(k, i + 40, 9, false));
         k.slabStone(x + 3.2 * n, y + 8, z - 3.2 * c, -0.4, 1, 0.3, 3.2, 1.1, 0.8, 0.5, turn, grain(k, i + 50, 9, false));
      }
   }

   /** Bands of dark rock across the stone, corners knocked off, a slanted head, and a crooked seam up the face it turns to the middle. */
   private static WasteKit.Grain grain(WasteKit k, int i, double wide, boolean pointed) {
      double slant = 0.16 * ((i * 37 % 5) - 2) / 2.0;
      return (t, a, b, x, y, z) -> {
         double edge = Math.abs(a) + Math.abs(b), rough = 0.16 * k.noise(x + y * 1.3, z + y * 0.9, 3.1, 7);
         if (edge > 1.62 + rough || t > 0.94 + slant * a - 0.05 * Math.abs(b) + rough * 0.3 || pointed && t < 0.22 * (Math.abs(a) + 0.5 * Math.abs(b)) + rough * 0.4) {
            return null;
         }
         double crack = a - 0.42 * Math.sin(t * 7 + i) - 0.1 * Math.sin(t * 23 + i);
         if (wide < 5 && Math.abs(crack) < 0.55 / wide && b < -0.45 && t > 0.08 && t < 0.8 + 0.1 * Math.sin(i)) {
            return Math.sin(t * 17 + i * 2) > 0.25 ? GLOW : SEAM; // it burns in stretches, and is dull crystal between
         }
         double band = t * 5.3 + 0.35 * a + 0.5 * k.noise(x, z, 7, 8) + i * 0.37;
         Block rock = switch (Math.floorMod((int) Math.floor(band), 4)) {
            case 0 -> Blocks.SMOOTH_BASALT;
            case 1 -> Blocks.DEEPSLATE;
            case 2 -> Blocks.BLACKSTONE;
            default -> Blocks.COBBLED_DEEPSLATE;
         };
         return rock.defaultBlockState();
      };
   }

   /** What the ring turns round: a dark crystal hanging over the floor, two pieces drawn apart. */
   private static void heart(WasteKit k) {
      WasteKit.Grain crystal = (t, a, b, x, y, z) -> {
         double r = Math.abs(a) + Math.abs(b), full = t < 0.4 ? t / 0.4 : (1 - t) / 0.6;
         return r > full * 1.35 + 0.15 ? null : Math.abs(t - 0.4) < 0.05 ? GLOW : SEAM;
      };
      k.slabStone(0, k.y0 + 3, 0, 0.06, 1, 0.04, 14, 1.75, 1.75, 1, 0.78, crystal);
      k.slabStone(3.6, k.y0 + 8, -2.6, 0.25, 1, -0.2, 4, 1.0, 1.0, 1, 0, crystal);
      k.slabStone(-3.4, k.y0 + 2, 2.8, -0.3, 1, 0.1, 3.4, 1.0, 1.0, 1, 0.9, crystal);
      // the broken bowl under it
      for (int x = -2; x <= 2; x++) {
         for (int z = -2; z <= 2; z++) {
            double d = Math.hypot(x, z);
            if (d < 1.2) {
               k.set(x, k.y0 - 3, z, GLOW);
            } else if (d < 2.5 && k.chance(x, 3, z) < 0.75) {
               k.set(x, k.y0 - 2, z, WasteKit.slab(Blocks.DEEPSLATE_TILE_SLAB, false));
            }
         }
      }
   }

   /** Small crystals grow out of the seams wherever one lies open. */
   private static void clusters(WasteKit k) {
      for (int x = -21; x <= 21; x++) {
         for (int z = -21; z <= 21; z++) {
            for (int y = k.y0 - 3; y < k.y0 + 26; y++) {
               if (k.p.get(x, y, z) != SEAM) {
                  continue;
               }
               for (Direction d : SIDES) {
                  int nx = x + d.getStepX(), ny = y + d.getStepY(), nz = z + d.getStepZ();
                  if (k.chance(nx, ny, nz) < 0.09 && !k.solid(nx, ny, nz)) {
                     Block bud = k.chance(nz, ny, nx) < 0.6 ? Blocks.AMETHYST_CLUSTER : Blocks.LARGE_AMETHYST_BUD;
                     k.set(nx, ny, nz, bud.defaultBlockState().setValue(AmethystClusterBlock.FACING, d));
                  }
               }
            }
         }
      }
   }
}
