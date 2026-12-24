package com.sololeveling;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * A shape made ready to draw: every face of every cuboid, and one picture with all of them painted on it, pixel by pixel,
 * by the concept tool's own painter. Plain Java, so it can be worked out on another thread.
 */
public final class SculptSkin {
   /** Floats a face takes: four corners, the picture's two corners, the normal, how it shines. */
   public static final int FACE = 20;
   private static final int WIDE = 1024;

   /** One bone's faces: x,y,z of four corners, u0,v0,u1,v1, normal, shine (0 none, 1 a little, 2 of itself). */
   public record Part(String name, int parent, float x, float y, float z, float[] faces, float cx, float cy, float cz, float radius) {
   }

   public final List<Part> parts = new ArrayList<>();
   public final int width = WIDE;
   public final int height;
   /** The picture, ARGB. */
   public final int[] pixels;
   private final Map<String, Integer> names = new HashMap<>();

   private static final class Patch {
      final Sculpt.Mat m;
      final int w, h, seed;
      int x, y;

      Patch(Sculpt.Mat m, int w, int h, int seed) {
         this.m = m;
         this.w = w;
         this.h = h;
         this.seed = seed;
      }
   }

   public int index(String name) {
      return this.names.getOrDefault(name, -1);
   }

   public static SculptSkin of(String name) {
      boolean hall = name.equals("theatre") || name.equals("cathedral") || name.equals("void") || name.endsWith("/hall");
      return new SculptSkin(SculptProps.make(name), hall ? 48 : 96, hall ? 5 : 64);
   }

   private static int size(double half, double density) {
      return Math.max(1, (int)Math.ceil(half * 2 * density - 0.02));
   }

   SculptSkin(Sculpt shape, int most, int kinds) {
      Map<Object, Patch> patches = new HashMap<>();
      List<Patch[]> used = new ArrayList<>();
      for (Sculpt.Bone bone : shape.bones) {
         for (Sculpt.Box b : bone.boxes) {
            double density = Math.min(16.0, most / (2.0 * Math.max(b.hx, Math.max(b.hy, b.hz))));
            int w = size(b.hx, density), h = size(b.hy, density), d = size(b.hz, density);
            Patch[] faces = new Patch[6];
            for (int f = 0; f < 6; f++) {
               int pw = f < 2 ? d : w, ph = f < 2 || f > 3 ? h : d, seed = b.id % kinds * 31 + f / 2;
               if (b.m.style == Sculpt.GLOW) {
                  pw = ph = 2;
                  seed = 0;
               }
               int fw = pw, fh = ph, fs = seed;
               faces[f] = patches.computeIfAbsent(List.of(System.identityHashCode(b.m), pw, ph, seed), k -> new Patch(b.m, fw, fh, fs));
            }
            used.add(faces);
         }
      }
      // tallest first, in rows
      List<Patch> all = new ArrayList<>(patches.values());
      all.sort((a, b) -> b.h != a.h ? b.h - a.h : b.w != a.w ? b.w - a.w : a.seed - b.seed);
      int x = 0, y = 0, row = 0;
      for (Patch p : all) {
         if (x + p.w > WIDE) {
            x = 0;
            y += row;
            row = 0;
         }
         p.x = x;
         p.y = y;
         x += p.w;
         row = Math.max(row, p.h);
      }
      this.height = Math.max(16, y + row);
      this.pixels = new int[WIDE * this.height];
      for (Patch p : all) {
         paint(p);
      }
      int n = 0;
      for (Sculpt.Bone bone : shape.bones) {
         float[] out = new float[bone.boxes.size() * 6 * FACE];
         int at = 0;
         double[] low = {1e9, 1e9, 1e9}, high = {-1e9, -1e9, -1e9};
         for (Sculpt.Box b : bone.boxes) {
            Patch[] faces = used.get(n++);
            float shine = b.m.glow >= 0.5 ? 2 : b.m.glow > 0 ? 1 : 0;
            for (int f = 0; f < 6; f++) {
               int axis = f / 2, u = axis == 0 ? 2 : 0, v = axis == 1 ? 2 : 1;
               double sign = (f & 1) == 0 ? 1 : -1;
               double[] half = {b.hx, b.hy, b.hz}, c = {b.cx, b.cy, b.cz};
               double nx = b.r[axis * 3] * sign, ny = b.r[axis * 3 + 1] * sign, nz = b.r[axis * 3 + 2] * sign;
               // corners round the face; which way round depends on the axes' handedness
               double[][] ring = {{-1, 1}, {-1, -1}, {1, -1}, {1, 1}};
               double[][] p = new double[4][3];
               for (int k = 0; k < 4; k++) {
                  for (int i = 0; i < 3; i++) {
                     p[k][i] = c[i] + b.r[axis * 3 + i] * half[axis] * sign + b.r[u * 3 + i] * half[u] * ring[k][0] + b.r[v * 3 + i] * half[v] * ring[k][1];
                     low[i] = Math.min(low[i], p[k][i]);
                     high[i] = Math.max(high[i], p[k][i]);
                  }
               }
               double[] a = Sculpt.sub(p[1], p[0]), q = Sculpt.sub(p[2], p[1]), t = Sculpt.cross(a, q);
               boolean flip = t[0] * nx + t[1] * ny + t[2] * nz < 0;
               for (int k = 0; k < 4; k++) {
                  double[] w = p[flip ? 3 - k : k];
                  out[at + k * 3] = (float)w[0];
                  out[at + k * 3 + 1] = (float)w[1];
                  out[at + k * 3 + 2] = (float)w[2];
               }
               Patch patch = faces[f];
               float in = 0.02F, u0 = (patch.x + in) / WIDE, u1 = (patch.x + patch.w - in) / WIDE, v0 = (patch.y + in) / this.height, v1 = (patch.y + patch.h - in) / this.height;
               out[at + 12] = flip ? u1 : u0;
               out[at + 13] = v0;
               out[at + 14] = flip ? u0 : u1;
               out[at + 15] = v1;
               out[at + 16] = (float)nx;
               out[at + 17] = (float)ny;
               out[at + 18] = (float)nz;
               out[at + 19] = shine;
               at += FACE;
            }
         }
         float cx = 0, cy = 0, cz = 0, r = 0;
         if (at > 0) {
            cx = (float)((low[0] + high[0]) / 2);
            cy = (float)((low[1] + high[1]) / 2);
            cz = (float)((low[2] + high[2]) / 2);
            r = (float)Math.sqrt(Math.pow(high[0] - low[0], 2) + Math.pow(high[1] - low[1], 2) + Math.pow(high[2] - low[2], 2)) / 2;
         }
         this.names.put(bone.name, this.parts.size());
         this.parts.add(new Part(bone.name, bone.parent, (float)bone.x, (float)bone.y, (float)bone.z, out, cx, cy, cz, r));
      }
   }

   private static int pick(int[] cols, double at) {
      return cols[Math.min(cols.length - 1, (int)(at * cols.length))];
   }

   private void paint(Patch p) {
      int[] c = p.m.cols;
      int seed = p.seed;
      for (int pv = 0; pv < p.h; pv++) {
         for (int pu = 0; pu < p.w; pu++) {
            double edge = Math.min(Math.min(pu + .5, p.w - pu - .5), Math.min(pv + .5, p.h - pv - .5));
            double n = Sculpt.hash(pu, pv, seed), shade = .9 + .2 * n;
            int k = pick(c, Sculpt.hash(pu / 2, pv / 2, seed + 5));
            switch (p.m.style) {
               case Sculpt.BRICK -> {
                  int row = pv / 4, col = (pu + (row & 1) * 4) / 8;
                  k = pick(c, Sculpt.hash(row, col, seed));
                  if (pv % 4 == 0 || (pu + (row & 1) * 4) % 8 == 0) {
                     shade *= .55;
                  } else if (pv % 4 == 3) {
                     shade *= 1.12;
                  }
               }
               case Sculpt.TILE -> {
                  k = pick(c, Sculpt.hash(seed, 1, 3));
                  shade *= edge < 1 && p.w > 2 ? .62 : edge < 2 ? 1.1 : 1;
               }
               case Sculpt.PLANK -> {
                  k = pick(c, Sculpt.hash(pv / 4, seed, 1));
                  shade = .86 + .24 * Sculpt.hash(pu / 4, pv, seed);
                  if (pv % 4 == 0) {
                     shade *= .6;
                  }
               }
               case Sculpt.METAL -> {
                  shade = 1.08 + .12 * Sculpt.hash(pu, pv / 3, seed);
                  if (edge < .8 && p.w > 2 && p.h > 2) {
                     shade *= 1.4;
                  } else if (Sculpt.hash(pu / 2, pv / 2, seed + 9) > .93) {
                     shade *= .6;
                  }
               }
               case Sculpt.CRYSTAL -> {
                  k = pick(c, Sculpt.hash((int)((pu + pv * .5) / 5), seed, 2));
                  // the painter counts rows upwards; a picture's go down
                  shade = .8 + .35 * (pv + .5) / p.h;
                  if (edge < .9 && p.w > 2) {
                     shade *= 1.7;
                  }
               }
               case Sculpt.CLOTH, Sculpt.STAINED -> {
                  shade *= .82 + .3 * Sculpt.hash(pu / 2, 0, seed);
                  if (edge < .7 && p.w > 2) {
                     shade *= .85;
                  }
               }
               case Sculpt.ROCK -> k = pick(c, Sculpt.hash(pu / 4, pv / 3, seed));
               default -> shade = 1;
            }
            // the sheets shade in linear light: the same share of it here
            shade = Math.pow(shade, .4545);
            double r = (k >> 16 & 255) * shade, g = (k >> 8 & 255) * shade, b = (k & 255) * shade;
            if (p.m.style == Sculpt.STAINED) {
               double q = Sculpt.blob(pu, pv, seed);
               if (q > .6) {
                  double d = Math.min(1, (q - .6) * 7) * .9;
                  r += (78 - r) * d;
                  g += (20 - g) * d;
                  b += (22 - b) * d;
               }
            }
            this.pixels[(p.y + p.h - 1 - pv) * WIDE + p.x + pu] = 0xFF000000 | (int)Math.min(255, r) << 16 | (int)Math.min(255, g) << 8 | (int)Math.min(255, b);
         }
      }
   }
}
