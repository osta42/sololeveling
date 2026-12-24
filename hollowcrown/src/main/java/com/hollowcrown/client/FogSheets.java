package com.hollowcrown.client;

import java.util.Arrays;

/**
 * The fog wall's shape, colours and nine-second opening, without any game classes, so that the game (FogRender) and the
 * off-screen preview (tools/FogPreview.java) draw exactly the same thing. Lengths are blocks; `along` is the way round the
 * ring from east, `up` the height above {@link #BASE}. The look itself is the shader fog_wall.fsh.
 */
public final class FogSheets {
   /** The y the wall's heights are measured from: a little under the Greywaste's edge. */
   public static final float BASE = 60;
   public static final double RING = 3000, ROUND = Math.PI * 2.0 * RING;
   /** The wall's two faces. These numbers are FogWall's and Region's, which need the game; FogRender checks that they agree. */
   public static final int INNER = 2980, OUTER = 3020;
   /** One repeat of the cloud picture. A whole number of them goes round the ring, so there is no seam anywhere. */
   public static final float TILE = (float) (ROUND / 96.0);
   public static final int COLUMNS = 112;
   private static final float[] ROWS = {-480, 0, 22, 55, 100, 150, 205, 300};
   /** The highest and lowest point kept in the painted picture used under shader packs. */
   public static final float PAINT_LOW = -10, PAINT_HIGH = 300;
   /** Ground mist: blocks out from the wall's face, and how solid the mist is at each. */
   private static final float[] MIST_OUT = {-9, 3, 14, 26, 42}, MIST_EDGE = {0.0F, 0.72F, 0.55F, 0.32F, 0.0F};
   private static final float MIST = 420.0F;
   /** How far the wall's ends run before the haze has them, in render distances. The wall shows only while its nearest point is within one. */
   private static final double BEYOND = 2.4;
   public static final float SECONDS = 9.0F;

   /**
    * One of the five layers. top: its usual height; torn: the share of the height above which it is ragged; density: how few
    * holes it has; opacity: how much it hides; grain: size of its billows (a multiple of 1/32, so the ring closes); drift:
    * blocks a second along the ring; rise: blocks a second upwards; flash: how much of the deep lightning it carries.
    */
   public record Layer(double radius, float top, float torn, float density, float opacity, float grain, float drift, float rise, float phase, float flash,
         float ash, float[] foot, float[] body, float[] crest) {
   }

   /** From the Greywaste's side outwards: a high violet veil, torn storm cloud, the dark heart, the buttressed face, low ash mist. */
   public static final Layer[] LAYERS = {
         new Layer(INNER + 3, 205, 0.30F, 0.62F, 0.72F, 1.0F, 1.1F, 2.4F, 0.13F, 0.35F, 0.6F, rgb(0x2A2B33), rgb(0x565865), rgb(0x8F909E)),
         new Layer(INNER + 11, 236, 0.42F, 0.86F, 0.93F, 0.75F, -0.8F, 1.7F, 0.41F, 0.8F, 0.4F, rgb(0x202229), rgb(0x4A4E5A), rgb(0x84899A)),
         new Layer(RING, 250, 0.52F, 1.0F, 1.0F, 0.5F, 0.45F, 1.0F, 0.67F, 1.0F, 0.2F, rgb(0x1A1C23), rgb(0x3E434F), rgb(0x747B8C)),
         new Layer(OUTER - 11, 212, 0.40F, 0.84F, 0.90F, 0.75F, -1.3F, 1.5F, 0.29F, 0.6F, 0.7F, rgb(0x23232A), rgb(0x53545F), rgb(0x91939F)),
         new Layer(OUTER - 2, 128, 0.16F, 0.60F, 0.66F, 1.25F, 1.9F, 2.9F, 0.83F, 0.2F, 1.0F, rgb(0x34322F), rgb(0x6B6A6B), rgb(0x9C9CA2))};
   /** Colours of the ground mist and of the flat sheet that closes the wall from above. */
   private static final float[] MIST_COLOUR = rgb(0x45444A), LID_COLOUR = rgb(0x4B505C);

   private static float[] rgb(int c) {
      return new float[]{(c >> 16 & 255) / 255.0F, (c >> 8 & 255) / 255.0F, (c & 255) / 255.0F};
   }

   /** Receives points: place relative to the camera, along and up in blocks, distance 0 to 1, and an edge weight 0 to 1. */
   public interface Sink {
      void point(float x, float y, float z, float along, float up, float far, float edge, int column, int row);
   }

   /** Receives the shader's settings. */
   public interface Settings {
      void set(String name, float... values);
   }

   /** The top of the ground at a place, for the mist. */
   public interface Ground {
      float at(int slot, double x, double z);
   }

   /** One frame's view of the wall: which stretch of the ring shows, and how far the opening has come (seconds, 0 = shut). */
   public static final class View {
      final double camX, camY, camZ, camR, angle, reach, gone, bend;
      public final float time, open;
      final double openAlong;
      /** Points past this distance are pulled in along the line of sight. */
      public double pull;
      /** False when no part of the ring is in reach. */
      public final boolean seen;

      public View(double camX, double camY, double camZ, double gone, float time, float open, double openAngle) {
         this.camX = camX;
         this.camY = camY;
         this.camZ = camZ;
         this.gone = gone;
         this.time = time;
         this.open = open;
         camR = Math.sqrt(camX * camX + camZ * camZ);
         angle = Math.atan2(camZ, camX);
         seen = camR > 1 && Math.abs(camR - RING) < gone;
         pull = gone * 0.96;
         // its two ends run on past the land into the haze, drawn no farther off than the land is: cut off at the land's own
         // edge, a stretch this short read as a hill or a pillar and never as a wall
         double far = gone * BEYOND, cos = camR < 1 ? 2 : (camR * camR + RING * RING - far * far) / (2 * camR * RING);
         reach = seen ? Math.acos(Math.max(-1, cos)) * RING : 1;
         // columns stand close together straight ahead of the camera and further apart along the ring
         double near = Math.max(25, Math.min(reach, Math.abs(camR - RING))), low = 0.01, high = 7;
         for (int i = 0; i < 24; i++) {
            double mid = (low + high) / 2;
            if (reach * mid / Math.sinh(mid) > near) low = mid; else high = mid;
         }
         bend = low;
         double turn = openAngle - angle;
         openAlong = (angle + turn - Math.PI * 2 * Math.round(turn / (Math.PI * 2))) * RING;
      }

      /** Blocks along the ring of a column, from the point nearest the camera. */
      double offset(int column) {
         return reach * Math.sinh(bend * (2.0 * column / COLUMNS - 1)) / Math.sinh(bend);
      }

      /** 0 straight ahead, 1 where the wall has dissolved: at its two ends, and all of it when the hunter stands almost out of reach. */
      float end(int column) {
         double nearest = Math.abs(camR - RING), left = 1 - Math.abs(offset(column)) / reach;
         return (float) Math.max(0, Math.min(1, 1 - left * (1 - smooth(0.84, 0.98, nearest / gone))));
      }

      boolean outside() {
         return camR > RING;
      }
   }

   private FogSheets() {
   }

   public static float smooth(double from, double to, double value) {
      float t = (float) Math.max(0, Math.min(1, (value - from) / (to - from)));
      return t * t * (3 - 2 * t);
   }

   /** How much of the fog is left for what a hunter sees inside it and for the mist, 1 to 0, over the opening. */
   public static float strength(float open) {
      return 1 - smooth(2.0, 8.6, open);
   }

   /** Half the width of the gap in the layer that is `order`-th from the hunter, in blocks. */
   static float gap(View v, int order) {
      double start = 1.1 + 0.72 * order, t = (v.open - start) / (SECONDS - 0.3 - start);
      // widened by the angle it fills in the hunter's sight, so that the last of the curtains leaves their view at the very end, near or far
      double near = Math.max(45, Math.abs(v.camR - RING)), angle = 87 * Math.pow(Math.min(t, 1), 2.7);
      return t <= 0 ? 0 : (float) Math.min(v.reach * 1.3 + 60, near * Math.tan(Math.toRadians(angle)) + 14 * smooth(0, 0.22, t));
   }

   /** The colour the far air takes on near the wall, by day, and how much of it at a distance from the ring, 0 to 0.6. */
   public static final float[] AIR = {0.60F, 0.62F, 0.66F};

   public static float gloom(double distance) {
      return 0.6F * (1 - smooth(60, 420, Math.abs(distance)));
   }

   /** Receives the veil: a direction from the camera and how thick the haze is there. */
   public interface Haze {
      void point(float x, float y, float z, float thick);
   }

   /**
    * The ash haze that hangs in the sky on the wall's side, drawn over the sky before the land: the wall's ends dissolve
    * into it instead of standing cut off against the blue.
    */
   public static void veil(View v, float strength, Haze sink) {
      double nearest = Math.abs(v.camR - RING), all = strength * (1 - smooth(0.80, 0.99, nearest / v.gone)) * (1 - 0.5 * smooth(120, 320, v.camY - BASE));
      if (all <= 0.004) {
         return;
      }
      double toward = v.angle + (v.outside() ? Math.PI : 0), top = Math.toDegrees(Math.atan2(330, nearest + 40));
      double[] ups = {-90, -12, 0, top * 0.35, top * 0.7, top * 1.1, 90};
      float[] thick = {0.9F, 0.9F, 0.9F, 0.80F, 0.58F, 0.22F, 0.0F};
      quads(ups.length, 36, (c, r) -> {
         double turn = Math.toRadians(c * 10 - 180), e = Math.toRadians(ups[r]), side = Math.abs(turn) / Math.PI;
         double a = toward + turn;
         sink.point((float) (40 * Math.cos(e) * Math.cos(a)), (float) (40 * Math.sin(e)), (float) (40 * Math.cos(e) * Math.sin(a)), (float) (all * thick[r] * (1 - smooth(0.12, 0.80, side))));
      });
   }

   /** The settings every sheet of a frame shares. light: what the hour does to the colours; haze: the air far off. */
   public static void common(View v, Settings s, float[] light, float[] haze, float hazeShare, float glow, float cut) {
      s.set("FogTime", v.time);
      s.set("Tile", TILE);
      s.set("Light", light);
      s.set("Haze", haze[0], haze[1], haze[2], hazeShare);
      s.set("Glow", glow);
      s.set("Cut", cut);
      float react = smooth(0, 0.7, v.open) * (1 - smooth(2.6, 5.5, v.open));
      s.set("Wake", (float) v.openAlong, react, v.open * 62.0F, 0.85F * smooth(1.6, 5.0, v.open));
      s.set("Wear", 1.1F * smooth(7.3, SECONDS + 0.6, v.open));
   }

   /** The layers from the farthest to the nearest. */
   public static Layer[] sorted(View v) {
      Layer[] out = LAYERS.clone();
      Arrays.sort(out, (a, b) -> Double.compare(Math.abs(b.radius - v.camR), Math.abs(a.radius - v.camR)));
      return out;
   }

   /** Settings of one layer; `order` 0 is the nearest to the hunter. False when it need not be drawn. */
   public static boolean layer(View v, Layer l, int order, Settings s) {
      // a sheet the camera is about to pass through fades out; the game's own fog has taken over by then
      float near = smooth(3, 15, Math.max(Math.abs(l.radius - v.camR), v.camY - BASE - l.top * 0.9));
      if (near <= 0.004F || v.open >= SECONDS) {
         return false;
      }
      s.set("Flat", 0);
      s.set("Shape", l.top, l.torn, l.density, l.opacity * near);
      s.set("Motion", l.grain, l.drift, l.rise, l.phase);
      s.set("Extra", l.flash, l.ash, 1 - smooth(40, 170, Math.abs(l.radius - v.camR)));
      s.set("Foot", l.foot);
      s.set("Body", l.body);
      s.set("Crest", l.crest);
      s.set("Gap", gap(v, order));
      return true;
   }

   /** How far a layer bulges out of its circle: slow buttresses and hollows, wider at the foot. */
   private static double bulge(Layer l, double a, float up) {
      double p = l.phase * 20, fold = 0.55 * Math.sin(150 * a + p) + 0.3 * Math.sin(263 * a - p * 1.7) + 0.15 * Math.sin(611 * a + p * 3 + up * 0.02);
      double out = l.radius >= RING ? 1 : -1, foot = Math.max(0, 1 - Math.max(up, 0) / 70);
      return fold * 4.5 + out * foot * foot * (l.radius == RING ? 2 : 5);
   }

   private static void put(View v, Sink sink, double radius, double a, double y, float along, float up, float edge, int column, int row) {
      double dx = radius * Math.cos(a) - v.camX, dy = y - v.camY, dz = radius * Math.sin(a) - v.camZ;
      double d = Math.sqrt(dx * dx + dy * dy + dz * dz), scale = d > v.pull ? v.pull / d : 1;
      sink.point((float) (dx * scale), (float) (dy * scale), (float) (dz * scale), along, up, v.end(column), edge, column, row);
   }

   private static void quads(int rows, int columns, Row maker) {
      for (int c = 0; c < columns; c++) {
         for (int r = 0; r < rows - 1; r++) {
            maker.at(c, r);
            maker.at(c, r + 1);
            maker.at(c + 1, r + 1);
            maker.at(c + 1, r);
         }
      }
   }

   private interface Row {
      void at(int column, int row);
   }

   /** One layer as quads. */
   public static void wall(View v, Layer l, Sink sink) {
      double back = (v.outside() ? -1 : 1) * 55.0 * smooth(2.8, SECONDS, v.open);
      quads(ROWS.length, COLUMNS, (c, r) -> {
         double s = v.offset(c), a = v.angle + s / RING, from = (a * RING - v.openAlong) / 260;
         put(v, sink, l.radius + bulge(l, a, ROWS[r]) + back * Math.exp(-from * from), a, BASE + ROWS[r], (float) (a * RING), ROWS[r], 1, c, r);
      });
   }

   /** Seen from above, the gaps between the sheets are closed by a flat, lumpy sheet part-way up. */
   public static boolean lid(View v, Settings s, Sink sink) {
      if (v.camY < BASE + 145 || v.open >= SECONDS) {
         return false;
      }
      flat(v, s, LID_COLOUR, 0.98F * smooth(145, 190, v.camY - BASE), 1.0F, 0.4F, 0.31F, 2);
      if (sink != null) {
         quads(5, COLUMNS, (c, r) -> {
            double a = v.angle + v.offset(c) / RING, radius = INNER + 2 + 9 * r;
            put(v, sink, radius, a, BASE + 122 + 11 * Math.sin(190 * a + r * 1.9) + 6 * Math.sin(420 * a - r), (float) (a * RING), (float) radius, 1, c, r);
         });
      }
      return true;
   }

   private static void flat(View v, Settings s, float[] colour, float opacity, float grain, float drift, float phase, int order) {
      s.set("Flat", 1);
      s.set("Shape", 1, 0, 1, opacity);
      s.set("Motion", grain, drift, 0.6F, phase);
      s.set("Extra", 0, 0.5F, 0);
      s.set("Foot", colour);
      s.set("Body", colour);
      s.set("Crest", colour);
      s.set("Gap", gap(v, order) * 0.85F);
   }

   /** Two low sheets of mist (sheet 0 and 1) over the ground on one side of the wall, near the camera only. */
   public static boolean mist(View v, boolean outer, int sheet, Settings s, Ground ground, Sink sink) {
      double face = outer ? OUTER : INNER, sign = outer ? 1 : -1;
      if (Math.abs(v.camR - face) > MIST || v.open >= SECONDS) {
         return false;
      }
      flat(v, s, MIST_COLOUR, 0.8F * strength(v.open), sheet == 0 ? 2.5F : 1.5F, sheet == 0 ? 1.6F : -1.1F, 0.2F + sheet * 0.43F, 0);
      if (sink != null) {
         float raise = sheet == 0 ? 0.9F : 1.4F, climb = sheet == 0 ? 0.8F : 2.6F, weight = sheet == 0 ? 1.0F : 0.8F;
         double[][] high = new double[COLUMNS + 1][MIST_OUT.length], lean = new double[COLUMNS + 1][MIST_OUT.length];
         for (int c = 0; c <= COLUMNS; c++) {
            for (int r = 0; r < MIST_OUT.length; r++) {
               // the mean of three places five blocks apart: mist flows over a step in the ground, it does not copy it
               double a = v.angle + v.offset(c) / RING, radius = face + sign * MIST_OUT[r], by = 5 / RING;
               int slot = (outer ? 0 : 8) + r;
               double before = ground.at(slot, radius * Math.cos(a - by), radius * Math.sin(a - by)), after = ground.at(slot, radius * Math.cos(a + by), radius * Math.sin(a + by));
               high[c][r] = (before + ground.at(slot, radius * Math.cos(a), radius * Math.sin(a)) + after) / 3 + raise + climb * (1 - r / 4.0F) * (1 - r / 4.0F);
               lean[c][r] = (after - before) / 10;
            }
         }
         quads(MIST_OUT.length, COLUMNS, (c, r) -> {
            double a = v.angle + v.offset(c) / RING, cos = Math.cos(a), sin = Math.sin(a), radius = face + sign * MIST_OUT[r], y = high[c][r];
            double dx = v.camX - radius * cos, dy = v.camY - y, dz = v.camZ - radius * sin, d = Math.hypot(dx, dz);
            // seen along its surface a sheet would end in a hard rim, so there it is not
            int r0 = Math.max(0, r - 1), r1 = Math.min(MIST_OUT.length - 1, r + 1);
            double out = (high[c][r1] - high[c][r0]) / (sign * (MIST_OUT[r1] - MIST_OUT[r0])), along = lean[c][r];
            double facing = Math.abs(dy - out * (dx * cos + dz * sin) - along * (dz * cos - dx * sin)) / Math.sqrt((1 + out * out + along * along) * (d * d + dy * dy) + 1.0E-6);
            put(v, sink, radius, a, y, (float) (a * RING), (float) radius, MIST_EDGE[r] * weight * smooth(0, 0.08, facing) * (1 - smooth(MIST * 0.5, MIST, d)), c, r);
         });
      }
      return true;
   }

   /** The place of a row in a painted band, 0 at its foot to 1 at its top. */
   public static float band(boolean flat, int row, float up) {
      return flat ? row / 4.0F : Math.max(0, Math.min(1, (up - PAINT_LOW) / (PAINT_HIGH - PAINT_LOW)));
   }

   /** What the shader does for the fades, for the plain picture: worked out at each point. */
   public static float plainFade(View v, float along, float far, float edge, float gap) {
      double side = Math.abs(along - v.openAlong), soft = 8 + Math.min(gap * 0.35, 38);
      float shut = gap <= 0 ? 1 : smooth(gap - soft, gap + soft, side);
      float thin = 1 - 0.85F * smooth(1.6, 5.0, v.open) * (float) Math.exp(-side * side / 9000);
      return edge * shut * thin * (1 - (float) Math.pow(smooth(0.22, 1, far), 0.45)) * (1 - smooth(7.3, SECONDS, v.open));
   }

   // ---- the cloud picture and the plain fallback ----

   public static final int NOISE = 256;

   /** The cloud picture: it repeats without a seam. Red holds large lobes, green fine wisps, blue slow wide patches. As ABGR. */
   public static int[] noise() {
      float[] r = fbm(NOISE, 4, 5, 11, true), g = fbm(NOISE, 8, 4, 23, false), b = fbm(NOISE, 2, 3, 37, false);
      int[] out = new int[NOISE * NOISE];
      for (int i = 0; i < out.length; i++) {
         out[i] = 0xFF000000 | (int) (b[i] * 255) << 16 | (int) (g[i] * 255) << 8 | (int) (r[i] * 255);
      }
      return out;
   }

   public static final int PLAIN_WIDE = 1536, PLAIN_BAND = 128;
   /** Every sheet has its own strip of a picture: the five layers, the two mists within and without, the lid. */
   public static final int BANDS = 10, MIST_BAND = 5, LID_BAND = 9;

   /**
    * The last resort when the shader is missing: still pictures one above the other (see BANDS),
    * each two tiles wide and repeating, with torn tops and dark feet painted in. As ABGR, without the hour's light.
    */
   public static int[] plain() {
      int[] cloud = noise(), out = new int[PLAIN_WIDE * PLAIN_BAND * BANDS];
      for (int band = 0; band < BANDS; band++) {
         Layer l = band < 5 ? LAYERS[band] : null;
         for (int py = 0; py < PLAIN_BAND; py++) {
            float up = PAINT_LOW + (PAINT_HIGH - PAINT_LOW) * (py + 0.5F) / PLAIN_BAND;
            for (int px = 0; px < PLAIN_WIDE; px++) {
               float u = 2.0F * px / PLAIN_WIDE, w = l == null ? 3.0F * py / PLAIN_BAND : up / TILE, p = l == null ? band * 0.37F : l.phase;
               float big = pick(cloud, u * 1.5F + p, w * 0.9F, 0), fine = pick(cloud, u * 4 + p, w * 2.6F, 8), streak = pick(cloud, u * 6, w * 0.5F + p, 8);
               float d = big * 0.5F + fine * 0.3F + streak * 0.2F, a, k = 0.72F + 0.5F * d;
               float[] c;
               if (l == null) {
                  a = smooth(0.25, 0.65, d) * 0.8F;
                  c = band == LID_BAND ? LID_COLOUR : MIST_COLOUR;
               } else {
                  float h = l.top * (0.7F + 0.45F * pick(cloud, u * 0.5F + p, 0.37F + p, 16)), solid = (1 - smooth(l.torn * h, h, up)) * (l.density + (1 - l.density) * (1 - smooth(0, 45, up)));
                  a = smooth(0, 0.3, d + solid * 1.3F - 1) * l.opacity;
                  float low = smooth(-5, 110, up), high = smooth(0.5 * h, 1.1 * h, up);
                  c = new float[3];
                  for (int i = 0; i < 3; i++) {
                     c[i] = l.foot[i] + (l.body[i] - l.foot[i]) * low;
                     c[i] += (l.crest[i] - c[i]) * high;
                  }
               }
               out[(band * PLAIN_BAND + py) * PLAIN_WIDE + px] = (int) (a * 255) << 24 | byteOf(c[2] * k) << 16 | byteOf(c[1] * k) << 8 | byteOf(c[0] * k);
            }
         }
      }
      return out;
   }

   private static int byteOf(float value) {
      return Math.max(0, Math.min(255, (int) (value * 255)));
   }

   private static float pick(int[] cloud, float u, float v, int shift) {
      float x = (u - (float) Math.floor(u)) * NOISE, y = (v - (float) Math.floor(v)) * NOISE;
      int x0 = (int) x, y0 = (int) y;
      float fx = x - x0, fy = y - y0;
      float a = at(cloud, x0, y0, shift), b = at(cloud, x0 + 1, y0, shift), c = at(cloud, x0, y0 + 1, shift), d = at(cloud, x0 + 1, y0 + 1, shift);
      return (a + (b - a) * fx) * (1 - fy) + (c + (d - c) * fx) * fy;
   }

   private static float at(int[] cloud, int x, int y, int shift) {
      return (cloud[(y & NOISE - 1) * NOISE + (x & NOISE - 1)] >> shift & 255) / 255.0F;
   }

   /** Cloud noise that repeats at the picture's edge, spread to the full range 0 to 1. With `billow` it is puffed into rounded lumps. */
   private static float[] fbm(int size, int cells, int octaves, int seed, boolean billow) {
      float[] out = new float[size * size];
      float low = Float.MAX_VALUE, high = -Float.MAX_VALUE;
      for (int y = 0; y < size; y++) {
         for (int x = 0; x < size; x++) {
            float sum = 0, amp = 1;
            int period = cells;
            for (int o = 0; o < octaves; o++) {
               float n = lattice((float) x / size * period, (float) y / size * period, period, seed + o * 101);
               sum += amp * (billow ? 1 - Math.abs(2 * n - 1) : n);
               amp *= 0.5F;
               period *= 2;
            }
            out[y * size + x] = sum;
            low = Math.min(low, sum);
            high = Math.max(high, sum);
         }
      }
      for (int i = 0; i < out.length; i++) {
         out[i] = (out[i] - low) / (high - low);
      }
      return out;
   }

   private static float lattice(float x, float y, int period, int seed) {
      int x0 = (int) Math.floor(x), y0 = (int) Math.floor(y);
      float fx = x - x0, fy = y - y0;
      fx = fx * fx * (3 - 2 * fx);
      fy = fy * fy * (3 - 2 * fy);
      int x1 = Math.floorMod(x0 + 1, period), y1 = Math.floorMod(y0 + 1, period);
      x0 = Math.floorMod(x0, period);
      y0 = Math.floorMod(y0, period);
      float a = hash(x0, y0, seed), b = hash(x1, y0, seed), c = hash(x0, y1, seed), d = hash(x1, y1, seed);
      return (a + (b - a) * fx) * (1 - fy) + (c + (d - c) * fx) * fy;
   }

   private static float hash(int x, int y, int seed) {
      int h = x * 374761393 + y * 668265263 + seed * 1274126177;
      h = (h ^ h >>> 13) * 1274126177;
      return ((h ^ h >>> 16) & 0xFFFF) / 65535.0F;
   }
}
