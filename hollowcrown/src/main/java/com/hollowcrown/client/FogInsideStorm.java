package com.hollowcrown.client;

import com.hollowcrown.client.FogInsideShapes.Mesh;
import java.util.ArrayList;
import java.util.List;

/**
 * What the storm within the fog is made of this frame, and in which order it is painted, far to near. No game classes:
 * FogInside (the game) and tools/FogInsidePreview (pictures without the game) each bring a {@link Painter}.
 * <p>
 * The air is a few round sheets of mist about the camera, each cutting through one solid noise that is fixed to the world
 * and driven by the wind, so walking moves the hunter through it. Between them stand the far shapes, shafts of light,
 * blue disturbances and passing forms. All of it is blended over the finished picture.
 */
final class FogInsideStorm {
   /** Paints for the storm. Corners are given from the camera, in the world's directions. */
   interface Painter {
      /** One round sheet: `floor` is how much of it is there even in its gaps, `ragged` how far its depth wanders. */
      void sheet(float radius, float opacity, float floor, float ragged, int index);

      /** The far shapes: dark, each spot painted once. Corner colour alpha is how clearly the shape shows; u is how lit it is. */
      void shapes(Mesh mesh);

      /** Flat drawings from the sprite picture. */
      void sprites(Mesh mesh);

      /** Bare coloured quads: the driven ash. */
      void flakes(Mesh mesh);
   }

   /** Height of the ground at a place, for the feet of the shapes. */
   interface Ground {
      double at(double x, double z);
   }

   /** The far backdrop hides everything beyond it. Shapes show from here to about {@link #NEAR_SHAPE}. */
   static final float BACKDROP = 46.0F;
   static final double NEAR_SHAPE = 17.0;
   /** Where the game's own fog has closed over the land: the sheets have made it dim well before. */
   static final float SIGHT = 17.0F;
   /** Added to every sheet beyond arm's length when a shader pack is on: many ignore the game's own fog. */
   static final float THICK = 0.20F;
   private static final float[] SHEETS = {34, 25, 18, 13, 9, 5.6F, 3.1F}, SOLID = {0.36F, 0.40F, 0.42F, 0.40F, 0.33F, 0.24F, 0.17F}, FLOOR = {0.45F, 0.42F, 0.38F, 0.30F, 0.20F, 0.08F, 0.0F};
   private static final int SHAPE_SLOT = 2;
   private static final double LANE = 25.0, ARC = 31.0, RING = 3000.0;
   private static final int CELLS = (int) Math.round(Math.PI * 2 * RING / ARC);
   private static final float[] DARK_DAY = {0.150F, 0.158F, 0.190F}, LIGHT_DAY = {0.625F, 0.635F, 0.650F}, DARK_NIGHT = {0.026F, 0.031F, 0.050F}, LIGHT_NIGHT = {0.160F, 0.185F, 0.245F};
   private static final float[] BLUE = {0.36F, 0.60F, 1.0F};

   /** One drawing waiting for its turn: a strip of quads standing in the world. */
   private record Sprite(double far, float[] uv, double x, double y, double z, double ax, double az, double width, double height, double wave, float r, float g, float b, float a) {
   }

   private static final class Form {
      double x, y, z, vx, vz, age, life, wide, high;
      float[] uv;
      boolean flip;
   }

   final float[] dark = new float[3], light = new float[3];
   /** Towards the light that swells deep in the storm (flat direction), and its strength now. */
   double flareX = 1, flareZ;
   float flare, surge, day, within;
   /** Seconds, and how far the wind has carried the air. */
   double time, driftX, driftY, driftZ;

   private final List<Form> forms = new ArrayList<>();
   private final List<Sprite> sprites = new ArrayList<>();
   private final Mesh mesh = new Mesh();
   private double nextForm = 1, nextFlare = 4, flareAge = 99, flareSize, sinceIn = 99, calm = 99;
   /** Ground under each shape: the same for ever, so asked once. */
   private final java.util.Map<Long, Double> feet = new java.util.HashMap<>();
   /** Set when the hunter has just stepped in; whoever plays the sound of it clears it. */
   boolean entered;
   private boolean in;
   private long count = 1;

   private static double soft(double a, double b, double x) {
      double t = Math.max(0, Math.min(1, (x - a) / (b - a)));
      return t * t * (3 - 2 * t);
   }

   private double roll() {
      return FogInsideShapes.hash(this.count++, 31, 7);
   }

   private double roll(double from, double to) {
      return from + (to - from) * this.roll();
   }

   /** Sets the colours for the time of day, 0 deep night to 1 full day. */
   void hour(float day) {
      this.day = day;
      for (int i = 0; i < 3; i++) {
         this.dark[i] = DARK_NIGHT[i] + (DARK_DAY[i] - DARK_NIGHT[i]) * day;
         this.light[i] = LIGHT_NIGHT[i] + (LIGHT_DAY[i] - LIGHT_NIGHT[i]) * day;
      }
   }

   /** Moves the storm on. `lookX, lookZ`: which way the hunter faces. */
   void step(double dt, double camX, double camY, double camZ, double lookX, double lookZ, float within, float day) {
      this.within = within;
      this.time += dt;
      this.hour(day);
      double r = Math.max(1, Math.sqrt(camX * camX + camZ * camZ)), outX = camX / r, outZ = camZ / r, l = Math.sqrt(lookX * lookX + lookZ * lookZ) + 1.0E-6;
      lookX /= l;
      lookZ /= l;
      // stepping in: a gust, a light far within, and something that crosses the way at once
      this.calm = this.in ? 0 : this.calm + dt;
      if (within > 0.35F && !this.in) {
         this.in = true;
         if (this.calm > 5) {
            this.sinceIn = 0;
            this.entered = true;
            this.flareAge = 0;
            this.flareSize = 1;
            this.flareX = -outX;
            this.flareZ = -outZ;
            this.nextFlare = 9;
            this.nextForm = 0.35;
         }
      } else if (within < 0.2F) {
         this.in = false;
      }
      this.sinceIn += dt;
      this.surge = (float) (soft(0, 0.4, this.sinceIn) * soft(6, 1.2, this.sinceIn));
      double wind = 6.5 + 1.5 * Math.sin(this.time * 0.23) + 9 * this.surge;
      this.driftX += outZ * wind * dt;
      this.driftZ -= outX * wind * dt;
      this.driftY += 0.9 * dt;
      // a slow light: over a second to rise, three to fall, never a flash
      this.flareAge += dt;
      if (this.flareAge > this.nextFlare) {
         this.flareAge = 0;
         this.nextFlare = this.roll(8, 15);
         this.flareSize = this.roll(0.35, 0.8);
         double a = this.roll(0, Math.PI * 2);
         this.flareX = Math.cos(a);
         this.flareZ = Math.sin(a);
      }
      this.flare = (float) (this.flareSize * soft(0, 1.1, this.flareAge) * soft(4.6, 1.3, this.flareAge));
      this.nextForm -= dt;
      if (this.nextForm <= 0 && within > 0.3F && this.forms.size() < 3) {
         this.nextForm = this.roll(4.5, 10);
         this.spawn(camX, camY, camZ, lookX, lookZ);
      }
      for (Form form : this.forms) {
         form.age += dt;
         form.x += form.vx * dt;
         form.z += form.vz * dt;
      }
      this.forms.removeIf(form -> form.age > form.life);
   }

   private void spawn(double camX, double camY, double camZ, double lookX, double lookZ) {
      Form form = new Form();
      double turn = this.roll(-0.5, 0.5), dx = lookX * Math.cos(turn) - lookZ * Math.sin(turn), dz = lookX * Math.sin(turn) + lookZ * Math.cos(turn);
      double kind = this.roll(), far = this.roll(11.5, 17), side = this.roll() < 0.5 ? -1 : 1, speed;
      if (kind < 0.6 || this.sinceIn < 1) {
         form.uv = FogInsideShapes.SWIMMER;
         form.wide = this.roll(13, 20);
         form.high = form.wide * 0.5;
         speed = this.roll(5, 8);
         form.y = camY + this.roll(-1, 6);
      } else if (kind < 0.92) {
         form.uv = FogInsideShapes.STRIDER;
         form.high = this.roll(8, 13);
         form.wide = form.high * 0.8;
         speed = this.roll(1.5, 3);
         form.y = camY - 3 + form.high * 0.5;
      } else {
         form.uv = FogInsideShapes.FLOCK;
         form.wide = form.high = this.roll(9, 13);
         speed = this.roll(6, 9);
         form.y = camY + this.roll(3, 8);
      }
      form.life = this.roll(4, 5.5);
      form.vx = -dz * side * speed;
      form.vz = dx * side * speed;
      form.flip = true;
      form.x = camX + dx * far - form.vx * form.life * 0.42;
      form.z = camZ + dz * far - form.vz * form.life * 0.42;
      this.forms.add(form);
   }

   /** Paints this frame. `share` thins the ash (the game's particle setting), `simple` is the plain way without the storm's shader. */
   void paint(Painter painter, double camX, double camY, double camZ, Ground ground, float share, boolean simple) {
      this.sprites.clear();
      this.shafts(camX, camY, camZ);
      this.disturbances(camX, camY, camZ);
      this.passing(camX, camY, camZ);
      this.scraps(camX, camY, camZ, simple ? 26 : 16);
      this.sprites.sort((a, b) -> Double.compare(b.far, a.far));
      painter.sheet(BACKDROP, 1.0F, 1.0F, 0.12F, 0);
      int next = 0;
      for (int i = 0; i < SHEETS.length; i++) {
         next = this.flush(painter, next, SHEETS[i], camX, camY, camZ);
         if (i == SHAPE_SLOT) {
            this.shapes(camX, camY, camZ, ground);
            if (this.mesh.corners > 0) {
               painter.shapes(this.mesh);
            }
         }
         if (!simple || i % 2 == 0) {
            float more = simple ? 1.5F : 1.0F;
            painter.sheet(SHEETS[i], SOLID[i] * more, FLOOR[i], 0.42F, i + 1);
         }
      }
      this.flush(painter, next, 0, camX, camY, camZ);
      this.ash(camX, camY, camZ, share);
      if (this.mesh.corners > 0) {
         painter.flakes(this.mesh);
      }
   }

   private int flush(Painter painter, int next, double nearest, double camX, double camY, double camZ) {
      this.mesh.clear();
      while (next < this.sprites.size() && this.sprites.get(next).far > nearest) {
         Sprite s = this.sprites.get(next++);
         int parts = s.wave > 0 ? 14 : 1;
         for (int k = 0; k < parts; k++) {
            for (int c = 0; c < 4; c++) {
               double t = (k + (c == 1 || c == 2 ? 1 : 0)) / (double) parts, v = c < 2 ? 1 : 0;
               double sway = s.wave * (0.25 + t) * Math.sin(this.time * 2.6 - t * 5.5);
               this.mesh.add(s.x + s.ax * (t - 0.5) * s.width - camX, s.y + (0.5 - v) * s.height + sway - camY, s.z + s.az * (t - 0.5) * s.width - camZ,
                     s.uv[0] + (s.uv[2] - s.uv[0]) * t, s.uv[1] + (s.uv[3] - s.uv[1]) * v, s.r, s.g, s.b, s.a);
            }
         }
      }
      if (this.mesh.corners > 0) {
         painter.sprites(this.mesh);
      }
      return next;
   }

   private void facing(double far, float[] uv, double x, double y, double z, double camX, double camZ, double width, double height, float[] c, double alpha) {
      double dx = x - camX, dz = z - camZ, l = Math.sqrt(dx * dx + dz * dz) + 1.0E-6;
      if (alpha > 0.004) {
         this.sprites.add(new Sprite(far, uv, x, y, z, -dz / l, dx / l, width, height, 0, c[0], c[1], c[2], (float) alpha));
      }
   }

   /** Thin upright lights that stand in the world, each slowly waking and dying. */
   private void shafts(double camX, double camY, double camZ) {
      double cell = 9.0;
      float n = 1 - this.day;
      float[] c = {0.80F - 0.42F * n, 0.85F - 0.32F * n, 0.92F - 0.10F * n};
      long cx = (long) Math.floor(camX / cell), cz = (long) Math.floor(camZ / cell);
      for (long x = cx - 4; x <= cx + 4; x++) {
         for (long z = cz - 4; z <= cz + 4; z++) {
            if (FogInsideShapes.hash(x, z, 1) > 0.42) {
               continue;
            }
            double px = (x + FogInsideShapes.hash(x, z, 2)) * cell, pz = (z + FogInsideShapes.hash(x, z, 3)) * cell, d = Math.hypot(px - camX, pz - camZ);
            double wake = 0.5 + 0.5 * Math.sin(this.time * Math.PI * 2 / (9 + 8 * FogInsideShapes.hash(x, z, 4)) + 40 * FogInsideShapes.hash(x, z, 5));
            double alpha = (0.05 + 0.33 * wake * wake) * soft(3, 8, d) * soft(36, 24, d) * this.within;
            this.facing(d, FogInsideShapes.SHAFT, px, camY + 12, pz, camX, camZ, 1.1 + 3.2 * FogInsideShapes.hash(x, z, 6), 74, c, alpha);
         }
      }
   }

   /** Faint blue lights in the air with a slow branching line in some of them. */
   private void disturbances(double camX, double camY, double camZ) {
      double cell = 17.0;
      long cx = (long) Math.floor(camX / cell), cy = (long) Math.floor(camY / cell), cz = (long) Math.floor(camZ / cell);
      double strong = 0.30 + 0.22 * (1 - this.day);
      for (long x = cx - 2; x <= cx + 2; x++) {
         for (long y = cy - 1; y <= cy + 1; y++) {
            for (long z = cz - 2; z <= cz + 2; z++) {
               double period = 9 + 9 * FogInsideShapes.hash(x, z, y * 7 + 11), at = this.time / period + 9 * FogInsideShapes.hash(x, z, y * 7 + 12), t = (at - Math.floor(at)) * period;
               long turn = (long) Math.floor(at);
               if (t > 4.2) {
                  continue;
               }
               double px = (x + FogInsideShapes.hash(x + turn, z, y * 7 + 13)) * cell, py = (y + FogInsideShapes.hash(x + turn, z, y * 7 + 14)) * cell, pz = (z + FogInsideShapes.hash(x + turn, z, y * 7 + 15)) * cell;
               double d = Math.sqrt((px - camX) * (px - camX) + (py - camY) * (py - camY) + (pz - camZ) * (pz - camZ));
               double alpha = strong * soft(0, 1.4, t) * soft(4.2, 1.6, t) * soft(8, 14, d) * soft(38, 28, d) * this.within, size = 9 + 8 * FogInsideShapes.hash(x, z, y + 16);
               this.facing(d, FogInsideShapes.BLOOM, px, py, pz, camX, camZ, size, size, BLUE, alpha);
               if (FogInsideShapes.hash(x + turn, z, y * 7 + 17) > 0.45) {
                  this.facing(d - 0.1, FogInsideShapes.VEIN, px, py, pz, camX, camZ, size * 0.75, size * 0.95, new float[]{0.62F, 0.80F, 1.0F}, alpha * 1.1);
               }
            }
         }
      }
   }

   private void passing(double camX, double camY, double camZ) {
      for (Form form : this.forms) {
         double d = Math.hypot(form.x - camX, form.z - camZ), speed = Math.hypot(form.vx, form.vz);
         double alpha = 0.80 * soft(0, form.life * 0.25, form.age) * soft(form.life, form.life * 0.7, form.age) * soft(3, 8, d) * soft(34, 22, d) * this.within;
         if (alpha > 0.01) {
            // the drawing's head is at its left end, so it points the way it goes
            this.sprites.add(new Sprite(d, form.uv, form.x, form.y, form.z, -form.vx / speed, -form.vz / speed, form.wide, form.high, form.high * (form.uv == FogInsideShapes.SWIMMER ? 0.09 : 0.025),
                  this.dark[0] * 0.45F, this.dark[1] * 0.45F, this.dark[2] * 0.5F, (float) alpha));
         }
      }
   }

   /** Torn mist driven past between the sheets: what makes the storm move. */
   private void scraps(double camX, double camY, double camZ, int many) {
      double r = Math.max(1, Math.sqrt(camX * camX + camZ * camZ)), wx = camZ / r, wz = -camX / r, box = 38;
      for (int i = 0; i < many; i++) {
         double fast = 1.05 + 0.55 * FogInsideShapes.hash(i, 1, 61);
         double x = wrap(FogInsideShapes.hash(i, 3, 61) * box + this.driftX * fast - camX, box), z = wrap(FogInsideShapes.hash(i, 5, 61) * box + this.driftZ * fast - camZ, box);
         double y = wrap(FogInsideShapes.hash(i, 4, 61) * 15 + this.driftY * 0.5 - camY, 15) + 3, d = Math.hypot(x, z);
         double alpha = (0.20 + 0.34 * FogInsideShapes.hash(i, 6, 61)) * soft(3, 7, d) * soft(18.5, 12, d) * soft(-4.5, -2, y) * soft(10.5, 7, y) * this.within;
         if (alpha > 0.01) {
            boolean pale = i % 3 != 0;
            float m = pale ? 0.74F : 0.16F, w = (float) (9 + 9 * FogInsideShapes.hash(i, 7, 61));
            this.sprites.add(new Sprite(d, FogInsideShapes.SCRAP, camX + x, camY + y, camZ + z, wx, wz, w, w * 0.34, w * 0.015, this.dark[0] + (this.light[0] - this.dark[0]) * m,
                  this.dark[1] + (this.light[1] - this.dark[1]) * m, this.dark[2] + (this.light[2] - this.dark[2]) * m, (float) alpha));
         }
      }
   }

   private void shapes(double camX, double camY, double camZ, Ground ground) {
      this.mesh.clear();
      double r = Math.sqrt(camX * camX + camZ * camZ), angle = Math.atan2(camZ, camX), limit = BACKDROP + FogInsideShapes.REACH;
      if (r < 100) {
         return;
      }
      long lane = Math.round((r - RING) / LANE), cell = Math.round(angle / (Math.PI * 2) * CELLS);
      for (long i = lane - 2; i <= lane + 2; i++) {
         for (long j = cell - 2; j <= cell + 2; j++) {
            long k = Math.floorMod(j, CELLS);
            if (FogInsideShapes.hash(i, k, 21) > 0.72) {
               continue;
            }
            double a = (j + (i & 1) * 0.5 + (FogInsideShapes.hash(i, k, 22) - 0.5) * 0.45) / CELLS * Math.PI * 2, pr = RING + (i + (FogInsideShapes.hash(i, k, 23) - 0.5) * 0.45) * LANE;
            double px = Math.cos(a) * pr, pz = Math.sin(a) * pr, d = Math.hypot(px - camX, pz - camZ);
            double clear = soft(NEAR_SHAPE, NEAR_SHAPE + 10, d);
            if (d > limit || clear < 0.01) {
               continue;
            }
            int kind = (int) (((FogInsideShapes.hash(k / 3, i, 24) * FogInsideShapes.KINDS) + k * 3 + i * 5) % FogInsideShapes.KINDS + FogInsideShapes.KINDS) % FogInsideShapes.KINDS;
            // most stand with their broad side to one who comes through the wall
            double turn = a + Math.PI / 2 + (FogInsideShapes.hash(i, k, 25) - 0.5) * 1.3, cos = Math.cos(turn), sin = Math.sin(turn), size = 0.55 + 0.45 * Math.pow(FogInsideShapes.hash(i, k, 26), 1.6);
            double foot = this.feet.computeIfAbsent(i * 4096 + k, key -> ground.at(px, pz));
            float[] shape = FogInsideShapes.SHAPE[kind];
            for (int n = 0; n < shape.length; n += 4) {
               double sx = shape[n] * size, sy = shape[n + 1] * size, sz = shape[n + 2] * size;
               // the air bends what is far: a slow lean that travels up the shape
               double bend = 0.30 * Math.sin(sy * 0.21 - this.time * 0.8 + i);
               double x = px + sx * cos - sz * sin + bend * cos - camX, y = foot + sy - camY, z = pz + sx * sin + sz * cos + bend * sin - camZ;
               this.mesh.add(x, y, z, shape[n + 3], sy, this.dark[0] * 0.5F, this.dark[1] * 0.5F, this.dark[2] * 0.55F, (float) (clear * this.within));
            }
         }
      }
   }

   /** Ash driven past, each speck a short streak along the wind; the cloud of it has no edge and costs nothing to remember. */
   private void ash(double camX, double camY, double camZ, float share) {
      this.mesh.clear();
      double r = Math.max(1, Math.sqrt(camX * camX + camZ * camZ)), wx = camZ / r, wz = -camX / r, box = 24;
      int specks = (int) (460 * share);
      double push = 1.0 + 1.6 * this.surge;
      for (int i = 0; i < specks; i++) {
         double fast = 1.0 + 0.6 * FogInsideShapes.hash(i, 1, 51), wob = this.time * (0.7 + FogInsideShapes.hash(i, 2, 51)) + i;
         double x = wrap(FogInsideShapes.hash(i, 3, 51) * box + this.driftX * fast * 1.15 + Math.sin(wob) * 0.8 - camX, box);
         double y = wrap(FogInsideShapes.hash(i, 4, 51) * box + this.driftY * 0.8 * fast + Math.sin(wob * 1.7) * 0.7 - camY, box);
         double z = wrap(FogInsideShapes.hash(i, 5, 51) * box + this.driftZ * fast * 1.15 + Math.cos(wob) * 0.8 - camZ, box);
         double d = Math.sqrt(x * x + y * y + z * z), alpha = 0.85 * soft(0.8, 2.2, d) * soft(12, 7, d) * this.within;
         if (alpha < 0.02) {
            continue;
         }
         double kind = FogInsideShapes.hash(i, 6, 51), coarse = FogInsideShapes.hash(i, 7, 51), width = 0.005 + 0.020 * coarse * coarse * coarse, length = (0.04 + 0.13 * fast * FogInsideShapes.hash(i, 8, 51)) * push;
         // across the streak, square to the line of sight
         double lx = wx, ly = 0.16 * Math.cos(wob), lz = wz, sx = ly * z - lz * y, sy = lz * x - lx * z, sz = lx * y - ly * x, sl = Math.sqrt(sx * sx + sy * sy + sz * sz) + 1.0E-6;
         sx *= width / sl;
         sy *= width / sl;
         sz *= width / sl;
         float cr = kind > 0.96 ? BLUE[0] : kind > 0.55 ? this.light[0] * 1.15F : this.dark[0] * 0.5F, cg = kind > 0.96 ? BLUE[1] : kind > 0.55 ? this.light[1] * 1.12F : this.dark[1] * 0.5F,
               cb = kind > 0.96 ? BLUE[2] : kind > 0.55 ? this.light[2] * 1.08F : this.dark[2] * 0.5F;
         float al = (float) alpha;
         this.mesh.add(x - lx * length - sx, y - ly * length - sy, z - lz * length - sz, 0, 0, cr, cg, cb, 0);
         this.mesh.add(x + lx * length - sx, y + ly * length - sy, z + lz * length - sz, 0, 0, cr, cg, cb, al);
         this.mesh.add(x + lx * length + sx, y + ly * length + sy, z + lz * length + sz, 0, 0, cr, cg, cb, al);
         this.mesh.add(x - lx * length + sx, y - ly * length + sy, z - lz * length + sz, 0, 0, cr, cg, cb, 0);
      }
   }

   private static double wrap(double v, double box) {
      return v - Math.floor(v / box) * box - box / 2;
   }

   /** The colour of the air at eye height, for the game's own fog. */
   float[] air() {
      float[] c = new float[3];
      for (int i = 0; i < 3; i++) {
         c[i] = this.dark[i] + (this.light[i] - this.dark[i]) * 0.50F;
      }
      return c;
   }

   /** A world coordinate or drift, wrapped to a length in which the shader's noise repeats without a seam. */
   static float turn(double v) {
      return (float) (v - Math.floor(v / 8192.0) * 8192.0);
   }

   /** A box about the camera, for the shader's sheets: only the direction of each spot matters. */
   static void box(Mesh mesh, double s) {
      double[][] c = {{-s, -s, -s}, {s, -s, -s}, {s, s, -s}, {-s, s, -s}, {-s, -s, s}, {s, -s, s}, {s, s, s}, {-s, s, s}};
      int[][] faces = {{0, 1, 2, 3}, {5, 4, 7, 6}, {4, 0, 3, 7}, {1, 5, 6, 2}, {3, 2, 6, 7}, {4, 5, 1, 0}};
      for (int[] face : faces) {
         for (int k : face) {
            mesh.add(c[k][0], c[k][1], c[k][2], 0, 0, 1, 1, 1, 1);
         }
      }
   }

   /** The plain way: a sheet as a round tent of coloured quads; the first is bare colour, the others carry scraps of mist. */
   void dome(Mesh mesh, float radius, float opacity, int index, double camX, double camY, double camZ) {
      int around = 24, up = 10;
      double slide = Math.hypot(this.driftX, this.driftZ) / (radius * Math.PI * 2) * (index % 2 == 0 ? 1 : 1.3) + index * 0.21;
      for (int i = 0; i < around; i++) {
         for (int j = 0; j < up; j++) {
            for (int k = 0; k < 4; k++) {
               double e = (j + (k == 1 || k == 2 ? 1 : 0)) / (double) up, t = (i + (k > 1 ? 1 : 0)) / (double) around, tilt = (e - 0.5) * Math.PI, a = t * Math.PI * 2;
               double y = Math.sin(tilt), flat = Math.cos(tilt), toFlare = Math.max(0, Math.cos(a) * this.flareX + Math.sin(a) * this.flareZ);
               double lit = 0.22 + 0.42 * soft(-0.55, 0.95, y) + 0.10 * Math.sin(a * 3 + this.time * 0.13 + index), blue = 0.35 * this.flare * Math.pow(toFlare, 5) * flat;
               float r = (float) (this.dark[0] + (this.light[0] - this.dark[0]) * lit + 0.20 * blue), g = (float) (this.dark[1] + (this.light[1] - this.dark[1]) * lit + 0.34 * blue),
                     b = (float) (this.dark[2] + (this.light[2] - this.dark[2]) * lit + 0.60 * blue);
               if (index == 0) {
                  mesh.add(Math.cos(a) * flat * radius, y * radius, Math.sin(a) * flat * radius, 0, 0, r, g, b, (float) soft(0, 0.85, this.within));
               } else {
                  // three scraps round, two up; each quad stays within its own scrap's picture
                  double local = i % 8 / 8.0 + (k > 1 ? 0.125 : 0), tall = j % 5 / 5.0 + (k == 1 || k == 2 ? 0.2 : 0), turned = a + slide * Math.PI * 2 + (j / 5) * 0.9;
                  float[] uv = FogInsideShapes.SCRAP;
                  mesh.add(Math.cos(turned) * flat * radius, y * radius, Math.sin(turned) * flat * radius, uv[0] + (uv[2] - uv[0]) * local, uv[1] + (uv[3] - uv[1]) * tall, r, g, b,
                        (float) (Math.min(1, opacity * 1.3) * this.within));
               }
            }
         }
      }
   }

   /** The plain way for the far shapes: each corner's own share of the haze, worked out here. */
   void haze(Mesh mesh) {
      for (int i = 0; i < mesh.corners * Mesh.STRIDE; i += Mesh.STRIDE) {
         double x = mesh.v[i], y = mesh.v[i + 1] * 0.62, z = mesh.v[i + 2];
         mesh.v[i + 8] *= (float) (0.8 * soft(45, 23, Math.sqrt(x * x + y * y + z * z)));
      }
   }
}
