package com.sololeveling.client;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.sololeveling.GateD7Tide;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.AbstractCandleBlock;
import net.minecraft.world.level.block.ChainBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * The water of The Low-Tide Court (docs/gates/d7-low-tide-court.md, sections 3, 5 and 10) and its warnings: the shine on the
 * sand, the pools, the gully, the flats to the horizon, and the sea when it is let back in. Nothing of it can flow; it lies
 * over the blocks and takes the colour of the sky. Warnings are cut out of the blocks' own faces. All places are the gate's own.
 */
final class GateD7Glow {
   private static final int WIDE = 38, LOW = -2, HIGH = 3;
   /** Four corners and the way it faces. */
   private static final int FACE = 15;
   private static final int SIDES = 24;
   private final float[][] faces = new float[WIDE * 2 + 1][];
   private int next;
   private BlockPos scanned = BlockPos.ZERO;
   private int whose = -1;

   /** An area on the ground with straight or round edges: every place on the inner side of all its lines (a x + b z + c >= 0). */
   private record Area(List<double[]> lines, double low, double high, double x0, double z0, double x1, double z1) {
   }

   private record Warning(Area area, float grown, int colour) {
   }

   // what this frame's shapes have told
   private boolean seen;
   private double ox, oy, oz;
   private int arrangement, mood;
   private float time, moodSince;
   /** How far the shine has come over the bar, 0 to 1; how high the sea stands and how far south it is, in the ending. */
   private double tide, stands, comes;
   private final List<Warning> warnings = new ArrayList<>();

   // ---------------------------------------------------------------- told by the poses

   /** The place itself was drawn: its middle stands here. */
   void place(double x, double y, double z, int arrangement, float time, int mood, float moodSince, double tide) {
      this.seen = true;
      this.ox = x;
      this.oy = y;
      this.oz = z;
      this.arrangement = arrangement;
      this.time = time;
      this.mood = mood;
      this.moodSince = moodSince;
      this.tide = tide;
      boolean in = mood == GateD7Tide.IN;
      this.stands = in ? GateD7Tide.stands(moodSince) : 0.0;
      this.comes = in ? GateD7Tide.comes(moodSince) : -200.0;
   }

   /** World places, turned into the gate's own when they are drawn. */
   void sector(double x, double y, double z, double angle, double half, double reach, float grown) {
      this.sector(x, y - 1.3, y + 1.6, z, angle, half, reach, grown);
   }

   /** Between these two heights: the Burning Glass is told on the deck and on the gallery at once. */
   void sector(double x, double low, double high, double z, double angle, double half, double reach, float grown) {
      List<double[]> lines = new ArrayList<>();
      double a = Math.toRadians(angle - half), b = Math.toRadians(angle + half);
      lines.add(through(x, z, Math.cos(a), -Math.sin(a)));
      lines.add(through(x, z, -Math.cos(b), Math.sin(b)));
      round(lines, x, z, reach, angle, half);
      this.warnings.add(new Warning(new Area(lines, low, high, x - reach, z - reach, x + reach, z + reach), grown, GateD7Tide.WARNS));
   }

   void circle(double x, double y, double z, double r, float grown) {
      List<double[]> lines = new ArrayList<>();
      round(lines, x, z, r, 0, 180);
      this.warnings.add(new Warning(new Area(lines, y - 1.3, y + 1.6, x - r, z - r, x + r, z + r), grown, GateD7Tide.WARNS));
   }

   /** A strip from here along a hunter's yaw. */
   void lane(double x, double y, double z, double yaw, double from, double to, double half, float grown) {
      double dx = -Math.sin(Math.toRadians(yaw)), dz = Math.cos(Math.toRadians(yaw));
      List<double[]> lines = new ArrayList<>();
      lines.add(through(x + dx * from, z + dz * from, dx, dz));
      lines.add(through(x + dx * to, z + dz * to, -dx, -dz));
      lines.add(through(x + dz * half, z - dx * half, -dz, dx));
      lines.add(through(x - dz * half, z + dx * half, dz, -dx));
      this.warnings.add(new Warning(new Area(lines, y - 1.3, y + 1.6, x - to - 2, z - to - 2, x + to + 2, z + to + 2), grown, GateD7Tide.WARNS));
   }

   private static double[] through(double x, double z, double a, double b) {
      return new double[]{a, b, -a * x - b * z};
   }

   /** The round edge of an area, in straight pieces that touch the round from inside at their ends. */
   private static void round(List<double[]> lines, double x, double z, double r, double angle, double half) {
      int parts = (int)Math.max(3, Math.ceil(half * 2 / (360.0 / SIDES)));
      double inner = r * Math.cos(Math.toRadians(half / parts));
      for (int i = 0; i < parts; i++) {
         double a = Math.toRadians(angle - half + half * 2 * (i + 0.5) / parts);
         lines.add(through(x + Math.sin(a) * inner, z + Math.cos(a) * inner, -Math.sin(a), -Math.cos(a)));
      }
   }

   // ---------------------------------------------------------------- the faces of the blocks

   /** Looks at a few slices of the place again, so that what hunters dig is seen; at first at all of them. */
   void look(BlockGetter level, BlockPos middle, int hall) {
      if (hall != this.whose || !middle.equals(this.scanned)) {
         this.whose = hall;
         java.util.Arrays.fill(this.faces, null);
         this.scanned = middle.immutable();
      }
      for (int n = 0; n < 2; n++) {
         this.next = (this.next + 1) % this.faces.length;
         this.faces[this.next] = this.slice(level, this.next - WIDE);
      }
      for (int i = 0; i < this.faces.length; i++) {
         if (this.faces[i] == null) {
            this.faces[i] = this.slice(level, i - WIDE);
         }
      }
   }

   /** What of a block the light falls on. A fence's own outline has no gaps, and bars, chains and things that shine themselves are left as they are. */
   private static List<AABB> boxes(BlockGetter level, BlockPos at, BlockState state) {
      if (state.getBlock() instanceof FenceBlock) {
         List<AABB> all = new ArrayList<>();
         all.add(new AABB(0.375, 0.0, 0.375, 0.625, 1.0, 0.625));
         for (double y = 0.375; y < 1.0; y += 0.375) {
            for (Direction side : Direction.Plane.HORIZONTAL) {
               if (state.getValue(PipeBlock.PROPERTY_BY_DIRECTION.get(side))) {
                  double x = side.getStepX(), z = side.getStepZ();
                  all.add(new AABB(x < 0 ? 0.0 : x > 0 ? 0.625 : 0.4375, y, z < 0 ? 0.0 : z > 0 ? 0.625 : 0.4375, x > 0 ? 1.0 : x < 0 ? 0.375 : 0.5625, y + 0.1875, z > 0 ? 1.0 : z < 0 ? 0.375 : 0.5625));
               }
            }
         }
         return all;
      }
      if (state.getBlock() instanceof IronBarsBlock || state.getBlock() instanceof ChainBlock || state.getBlock() instanceof AbstractCandleBlock || state.getBlock() instanceof LanternBlock || state.getBlock() instanceof LadderBlock) {
         return List.of();
      }
      return state.getShape(level, at).toAabbs();
   }

   private float[] slice(BlockGetter level, int x) {
      float[] out = new float[FACE * 256];
      int n = 0;
      BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos(), by = new BlockPos.MutableBlockPos();
      for (int z = -WIDE - 4; z <= WIDE; z++) {
         if (x * x + (z + 4) * (z + 4) > 37.6 * 37.6) {
            continue;
         }
         for (int y = LOW; y <= HIGH; y++) {
            at.set(this.scanned.getX() + x, this.scanned.getY() + y, this.scanned.getZ() + z);
            BlockState state = level.getBlockState(at);
            if (state.isAir()) {
               continue;
            }
            for (AABB box : boxes(level, at, state)) {
               for (Direction side : Direction.values()) {
                  boolean out0 = side.getAxisDirection() == Direction.AxisDirection.POSITIVE;
                  double edge = out0 ? box.max(side.getAxis()) : box.min(side.getAxis());
                  if (side == Direction.DOWN || edge == (out0 ? 1.0 : 0.0) && level.getBlockState(by.setWithOffset(at, side)).isSolidRender(level, by)) {
                     continue;
                  }
                  if (n + FACE > out.length) {
                     out = java.util.Arrays.copyOf(out, out.length * 2);
                  }
                  double lift = 0.004, x0 = x - 0.5 + box.minX, x1 = x - 0.5 + box.maxX, y0 = y + box.minY, y1 = y + box.maxY, z0 = z - 0.5 + box.minZ, z1 = z - 0.5 + box.maxZ;
                  double[][] c = switch (side) {
                     case UP -> new double[][]{{x0, y1 + lift, z0}, {x0, y1 + lift, z1}, {x1, y1 + lift, z1}, {x1, y1 + lift, z0}};
                     case NORTH -> new double[][]{{x0, y0, z0 - lift}, {x0, y1, z0 - lift}, {x1, y1, z0 - lift}, {x1, y0, z0 - lift}};
                     case SOUTH -> new double[][]{{x0, y0, z1 + lift}, {x0, y1, z1 + lift}, {x1, y1, z1 + lift}, {x1, y0, z1 + lift}};
                     case WEST -> new double[][]{{x0 - lift, y0, z0}, {x0 - lift, y1, z0}, {x0 - lift, y1, z1}, {x0 - lift, y0, z1}};
                     default -> new double[][]{{x1 + lift, y0, z0}, {x1 + lift, y1, z0}, {x1 + lift, y1, z1}, {x1 + lift, y0, z1}};
                  };
                  for (int k = 0; k < 4; k++) {
                     for (int i = 0; i < 3; i++) {
                        out[n + k * 3 + i] = (float)c[k][i];
                     }
                  }
                  out[n + 12] = side.getStepX();
                  out[n + 13] = side.getStepY();
                  out[n + 14] = side.getStepZ();
                  n += FACE;
               }
            }
         }
      }
      return java.util.Arrays.copyOf(out, n);
   }

   // ---------------------------------------------------------------- cutting

   private final double[][] cut = new double[2][48 * 3];

   /** Cuts a flat piece of {@code n} corners by one line; {@code from} 0 or 1 says which of the two lists it is in. The new number of corners, in the other list. */
   private int cut(int from, int n, double[] line, double less, boolean turned) {
      double[] in = this.cut[from], out = this.cut[1 - from];
      int m = 0;
      double s = turned ? -1.0 : 1.0;
      for (int i = 0; i < n && m < 46; i++) {
         int j = (i + 1) % n;
         double a = s * (line[0] * in[i * 3] + line[1] * in[i * 3 + 2] + line[2] - less), b = s * (line[0] * in[j * 3] + line[1] * in[j * 3 + 2] + line[2] - less);
         if (a >= 0.0) {
            System.arraycopy(in, i * 3, out, m++ * 3, 3);
         }
         if (a >= 0.0 != b >= 0.0) {
            double t = a / (a - b);
            for (int k = 0; k < 3; k++) {
               out[m * 3 + k] = in[i * 3 + k] + (in[j * 3 + k] - in[i * 3 + k]) * t;
            }
            m++;
         }
      }
      return m;
   }

   private interface Paint {
      /** The colour at this place, on a face that looks this way. */
      int at(double x, double y, double z, float nx, float ny, float nz);
   }

   /** Every face of a block that lies in the area, cut to it, in triangles. With {@code rim} above 0 only so much along each of its lines. */
   private void lay(VertexConsumer out, Area area, double rim, int times, Paint paint) {
      List<double[]> lines = area.lines;
      int from = Math.max(0, (int)Math.floor(area.x0) + WIDE), to = Math.min(this.faces.length - 1, (int)Math.ceil(area.x1) + WIDE), all = lines.size();
      for (int s = from; s <= to; s++) {
         float[] f = this.faces[s];
         if (f == null) {
            continue;
         }
         face:
         for (int at = 0; at < f.length; at += FACE) {
            if (f[at + 4] < area.low || f[at + 1] > area.high || f[at + 2] > area.z1 && f[at + 8] > area.z1 || f[at + 2] < area.z0 && f[at + 8] < area.z0) {
               continue;
            }
            long crossed = 0L, close = 0L;
            for (int l = 0; l < all; l++) {
               double[] line = lines.get(l);
               double low = 1e9, high = -1e9;
               for (int k = 0; k < 4; k++) {
                  double d = line[0] * f[at + k * 3] + line[1] * f[at + k * 3 + 2] + line[2];
                  low = Math.min(low, d);
                  high = Math.max(high, d);
               }
               if (high <= 0.0) {
                  continue face;
               }
               crossed |= low < 0.0 ? 1L << l : 0L;
               close |= low < rim ? 1L << l : 0L;
            }
            if (rim > 0.0 && close == 0L) {
               continue;
            }
            for (int r = 0; r < (rim > 0.0 ? all : 1); r++) {
               if (rim > 0.0 && (close & 1L << r) == 0L) {
                  continue;
               }
               for (int k = 0; k < 12; k++) {
                  this.cut[0][k] = f[at + k];
               }
               int n = 4, list = 0;
               for (int l = 0; l < all && n > 2; l++) {
                  if ((crossed & 1L << l) != 0L) {
                     n = this.cut(list, n, lines.get(l), 0.0, false);
                     list = 1 - list;
                  }
               }
               if (rim > 0.0 && n > 2) {
                  n = this.cut(list, n, lines.get(r), rim, true);
                  list = 1 - list;
               }
               this.fan(out, this.cut[list], n, times, paint, f[at + 12], f[at + 13], f[at + 14]);
            }
         }
      }
   }

   private void fan(VertexConsumer out, double[] p, int n, int times, Paint paint, float nx, float ny, float nz) {
      for (int t = 0; t < times; t++) {
         for (int i = 1; i + 1 < n; i++) {
            for (int k : new int[]{0, i, i + 1}) {
               this.point(out, p[k * 3], p[k * 3 + 1], p[k * 3 + 2], paint.at(p[k * 3], p[k * 3 + 1], p[k * 3 + 2], nx, ny, nz));
            }
         }
      }
   }

   private double cx, cy, cz;

   private void point(VertexConsumer out, double x, double y, double z, int colour) {
      out.addVertex((float)(x - this.cx), (float)(y - this.cy), (float)(z - this.cz)).setColor(colour);
   }

   private static int rgb(double r, double g, double b) {
      return 0xFF000000 | byteOf(r) << 16 | byteOf(g) << 8 | byteOf(b);
   }

   private static int byteOf(double v) {
      return (int)(Math.clamp(v, 0.0, 1.0) * 255.0 + 0.5);
   }

   // ---------------------------------------------------------------- drawing it all

   /** How a sheet is laid over what is there: over it, multiplying it, or added to it. */
   static final int OVER = 0, MULTIPLIES = 1, ADDS = 2;

   /** Where the light is drawn: the screen, or a picture when it is looked at without the game. */
   interface Sink {
      /** Triangles, or four-cornered pieces. {@code hides}: what lies behind it is not drawn later. {@code close}: it lies on the blocks' own faces. */
      VertexConsumer begin(boolean triangles, int how, boolean hides, boolean close);

      void end();
   }

   private static final class Screen implements Sink {
      private BufferBuilder out;

      @Override
      public VertexConsumer begin(boolean triangles, int how, boolean hides, boolean close) {
         RenderSystem.enableBlend();
         RenderSystem.enableDepthTest();
         RenderSystem.disableCull();
         RenderSystem.setShader(GameRenderer::getPositionColorShader);
         RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
         RenderSystem.depthMask(hides);
         switch (how) {
            case MULTIPLIES -> RenderSystem.blendFunc(GlStateManager.SourceFactor.DST_COLOR, GlStateManager.DestFactor.ONE);
            case ADDS -> RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);
            default -> RenderSystem.defaultBlendFunc();
         }
         if (close) {
            RenderSystem.enablePolygonOffset();
            RenderSystem.polygonOffset(-1.0F, -4.0F);
         }
         return this.out = Tesselator.getInstance().begin(triangles ? VertexFormat.Mode.TRIANGLES : VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
      }

      @Override
      public void end() {
         MeshData mesh = this.out.build();
         if (mesh != null) {
            BufferUploader.drawWithShader(mesh);
         }
         RenderSystem.polygonOffset(0.0F, 0.0F);
         RenderSystem.disablePolygonOffset();
         RenderSystem.defaultBlendFunc();
         RenderSystem.enableCull();
         RenderSystem.depthMask(true);
         RenderSystem.disableBlend();
      }
   }

   Sink sink = new Screen();

   /** After everything solid has been drawn. {@code cam} is the camera's place in the world. */
   void draw(Vec3 cam) {
      if (!this.seen) {
         this.warnings.clear();
         return;
      }
      this.seen = false;
      this.cx = cam.x - this.ox;
      this.cy = cam.y - this.oy;
      this.cz = cam.z - this.oz;
      this.flats();
      this.water();
      this.ground();
      this.warnings.clear();
   }

   /** What the wave leaves dry, and what is about to be struck. */
   private void ground() {
      if (this.warnings.isEmpty()) {
         return;
      }
      VertexConsumer out = this.sink.begin(true, OVER, false, true);
      for (Warning w : this.warnings) {
         Area area = this.own(w.area);
         int fill = (int)(56 + 92 * Math.clamp(w.grown, 0.0F, 1.0F)) << 24 | w.colour, line = 0xF0000000 | w.colour;
         this.lay(out, area, 0.0, 1, (x, y, z, nx, ny, nz) -> fill);
         this.lay(out, area, 0.13, 1, (x, y, z, nx, ny, nz) -> line);
      }
      this.sink.end();
   }

   /** A warning was told in the world's places. */
   private Area own(Area w) {
      List<double[]> lines = new ArrayList<>();
      for (double[] l : w.lines) {
         lines.add(new double[]{l[0], l[1], l[2] + l[0] * this.ox + l[1] * this.oz});
      }
      return new Area(lines, w.low - this.oy, w.high - this.oy, w.x0 - this.ox, w.z0 - this.oz, w.x1 - this.ox, w.z1 - this.oz);
   }

   // ---------------------------------------------------------------- water

   private static final int DEEP = 0xFF2E7F86, SHALLOW = 0xFF6FB6AE, SKY_LOW = 0xFFF0F3EE, SKY_HIGH = 0xFF78B2DC, STORM_LOW = 0xFFB9B6BC, STORM_HIGH = 0xFF586A88, DRY = 0xFFDEC99E, DAMP = 0xFFB49870;
   /** Towards the sun, as a hunter looks at it. */
   private static final double SX = -0.62, SY = 0.60, SZ = -0.50;

   /** From 0 to 1, soft; it moves slowly with {@code drift}. */
   private double soft(double x, double z, double drift, int seed) {
      double t = this.time * 0.01 * drift;
      return Math.clamp(0.5 + 0.24 * Math.sin(x * 0.23 + t + seed) + 0.22 * Math.sin(z * 0.31 - t * 0.8 + seed * 1.7 + 1.1 * Math.sin(x * 0.13 + t * 0.3)) + 0.16 * Math.sin((x - z) * 0.57 + t * 1.6 + seed * 2.3), 0.0, 1.0);
   }

   /** The colour of the sky that water lying flat at this place shows, and how much of it, 0 to 1, in the alpha. */
   private int shine(double x, double y, double z, double least) {
      double dx = x - this.cx, dy = this.cy - y, dz = z - this.cz, far = Math.sqrt(dx * dx + dy * dy + dz * dz) + 1.0E-4, down = Math.clamp(dy / far, 0.0, 1.0);
      double k = least + (0.93 - least) * Math.pow(1.0 - down, 3.0), storm = this.mood == GateD7Tide.RED ? GateD7Tide.smooth(this.moodSince / 80.0) : 0.0;
      int sky = GateSky.mix(GateSky.mix(SKY_LOW, SKY_HIGH, Math.sqrt(down) * 1.15), GateSky.mix(STORM_LOW, STORM_HIGH, Math.sqrt(down) * 1.15), storm);
      // it glitters where the sun would be seen in it
      double sun = (dx * SX + dy * SY + dz * SZ) / far, rough = Math.sin(x * 5.1 + this.time * 0.11) * Math.sin(z * 6.3 - this.time * 0.09);
      if (sun > 0.86) {
         sky = GateSky.mix(sky, 0xFFFFFBEA, Math.clamp((sun - 0.86) / 0.14, 0.0, 1.0) * (0.45 + 0.55 * rough) * (1.0 - storm));
      }
      return byteOf(k) << 24 | sky & 0xFFFFFF;
   }

   private static int alpha(int colour, double share) {
      return byteOf((colour >>> 24) / 255.0 * Math.clamp(share, 0.0, 1.0)) << 24 | colour & 0xFFFFFF;
   }

   private interface High {
      double at(double x, double z, double r);
   }

   private interface Tint {
      int at(double x, double y, double z, double r);
   }

   private static final int ROUND = 120, OUT = 30;

   /** Everything beyond the gully: bars of sand, films of water between them, and the sea at the edge of the sky. */
   private void flats() {
      boolean in = this.mood == GateD7Tide.IN;
      double drowns = in ? GateD7Tide.smooth((this.moodSince - 20.0) / 90.0) : 0.0, storm = this.mood == GateD7Tide.RED ? GateD7Tide.smooth(this.moodSince / 80.0) : 0.0;
      int low = GateSky.mix(SKY_LOW, STORM_LOW, storm);
      VertexConsumer out = this.sink.begin(false, OVER, true, false);
      double level = -0.97 + (in ? Math.min(1.0, drowns) * (0.94 + this.stands) : 0.0);
      this.sheet(out, 48.0, 330.0, (x, z, r) -> level, (x, y, z, r) -> {
         double bars = 0.5 + 0.34 * Math.sin((z + 9.0 * Math.sin(x * 0.021 + 1.0)) * 0.115) + 0.2 * Math.sin(x * 0.037 + z * 0.052) + 0.12 * Math.sin(z * 0.41 + x * 0.09);
         double north = Math.clamp((-z - 60.0) / 190.0, 0.0, 1.0), film = GateD7Tide.smooth((0.62 - bars + 0.32 * this.tide + north * 0.9 + drowns * 1.6) / 0.22);
         int sand = GateSky.mix(DAMP, DRY, Math.clamp(bars * 1.5 - 0.7, 0.0, 1.0)), sky = this.shine(x, y, z, 0.35);
         int colour = GateSky.mix(sand, GateSky.mix(GateSky.mix(sand, SHALLOW, 0.4 + 0.4 * Math.max(north, drowns)), sky | 0xFF000000, (sky >>> 24) / 255.0), film);
         // the sea, and its lines of foam; in the ending they come in
         double sea = GateD7Tide.smooth((-z - 195.0 + 260.0 * drowns * GateD7Tide.smooth((this.moodSince - 20.0) / 40.0)) / 30.0);
         colour = GateSky.mix(colour, GateSky.mix(DEEP, SHALLOW, 0.25 + 0.4 * this.soft(x * 0.12, z * 0.12, 0.6, 3)), sea * (0.75 - 0.3 * drowns));
         double surf = Math.pow(Math.max(0.0, Math.sin(z * 0.16 - this.time * 0.02 + 1.4 * Math.sin(x * 0.03))), 14.0) * GateD7Tide.smooth((-z - 95.0) / 60.0) * (r < 260 ? 1.0 : 0.4);
         colour = GateSky.mix(colour, 0xFFFAFCFA, surf * 0.8);
         if (in) {
            double front = Math.abs(z - this.comes - 3.0 * Math.sin(x * 0.07));
            colour = GateSky.mix(colour, 0xFFFFFFFF, Math.clamp(1.0 - front / 5.0, 0.0, 1.0) * (1.0 - GateD7Tide.smooth((this.moodSince - 130.0) / 40.0)));
         }
         colour = GateSky.mix(colour, low, GateD7Tide.smooth((r - 150.0) / 180.0) * 0.92) & 0xFFFFFF;
         // over the blocks' own flats it only lies as water does
         double over = GateD7Tide.smooth((r - 51.0) / 6.0);
         return byteOf(Math.max(over, Math.min(1.0, film) * 0.72)) << 24 | colour;
      });
      this.sink.end();
   }

   private void sheet(VertexConsumer out, double from, double to, High high, Tint tint) {
      double[][] p = new double[2][ROUND * 3 + 3];
      int[][] c = new int[2][ROUND + 1];
      for (int i = 0; i <= OUT; i++) {
         double r = from + (to - from) * Math.pow(i / (double)OUT, 1.9);
         double[] now = p[i & 1];
         for (int k = 0; k <= ROUND; k++) {
            double a = Math.PI * 2 * k / ROUND, x = Math.sin(a) * r, z = Math.cos(a) * r - 4.0;
            now[k * 3] = x;
            now[k * 3 + 1] = high.at(x, z, r);
            now[k * 3 + 2] = z;
            c[i & 1][k] = tint.at(x, now[k * 3 + 1], z, r);
         }
         if (i > 0) {
            for (int k = 0; k < ROUND; k++) {
               this.corner(out, p[1 - (i & 1)], c[1 - (i & 1)], k);
               this.corner(out, p[1 - (i & 1)], c[1 - (i & 1)], k + 1);
               this.corner(out, now, c[i & 1], k + 1);
               this.corner(out, now, c[i & 1], k);
            }
         }
      }
   }

   private void corner(VertexConsumer out, double[] p, int[] c, int k) {
      this.point(out, p[k * 3], p[k * 3 + 1], p[k * 3 + 2], c[k]);
   }

   // what of the bar never changes, for its grid of whole blocks
   private static final int GRID = 38;
   private static double[] edge;

   private static double edge(int i, int k) {
      if (edge == null) {
         double[] all = new double[(GRID * 2 + 1) * (GRID * 2 + 1)];
         for (int a = 0; a <= GRID * 2; a++) {
            for (int b = 0; b <= GRID * 2; b++) {
               all[a * (GRID * 2 + 1) + b] = GateD7Tide.inside(a - GRID, b - GRID - 4.0);
            }
         }
         edge = all;
      }
      return edge[i * (GRID * 2 + 1) + k];
   }

   private final int[] colours = new int[(GRID * 2 + 1) * (GRID * 2 + 1)];

   private void water() {
      VertexConsumer out = this.sink.begin(false, OVER, false, false);
      boolean in = this.mood == GateD7Tide.IN;
      // the gully: deep, always moving, with foam at both its banks
      double full = in ? GateD7Tide.smooth((this.moodSince - 40.0) / 60.0) : 0.0, gully = -0.95 + 0.4 * this.tide + (0.5 + this.stands) * full;
      int parts = 150;
      double[][] at = new double[2][15];
      int[][] c = new int[2][5];
      for (int k = 0; k <= parts; k++) {
         double a = Math.PI * 2 * k / parts, sin = Math.sin(a), cos = Math.cos(a), shore = GateD7Tide.shore(sin * 10, cos * 10 - 4.0);
         for (int j = 0; j < 5; j++) {
            double r = shore + (j == 0 ? -0.2 : j == 1 ? 1.1 : j == 2 ? 3.2 : j == 3 ? 5.2 : 6.9), x = sin * r, z = cos * r - 4.0, y = gully + 0.05 * Math.sin(a * 40 + this.time * 0.07 + j);
            double foam = (j == 0 || j == 4 ? 0.85 : j == 1 || j == 3 ? 0.35 : 0.0) * this.soft(a * 60, j * 3 + this.time * 0.02, 3.0, 5);
            int sky = this.shine(x, y, z, 0.12), body = GateSky.mix(DEEP, SHALLOW, 0.5 * this.soft(x, z, 2.0, 2));
            at[k & 1][j * 3] = x;
            at[k & 1][j * 3 + 1] = y;
            at[k & 1][j * 3 + 2] = z;
            c[k & 1][j] = 0xF0000000 | GateSky.mix(GateSky.mix(body, sky | 0xFF000000, (sky >>> 24) / 255.0 * 0.8), 0xFFFFFFFF, foam) & 0xFFFFFF;
         }
         if (k > 0) {
            for (int j = 0; j < 4; j++) {
               this.corner(out, at[1 - (k & 1)], c[1 - (k & 1)], j);
               this.corner(out, at[1 - (k & 1)], c[1 - (k & 1)], j + 1);
               this.corner(out, at[k & 1], c[k & 1], j + 1);
               this.corner(out, at[k & 1], c[k & 1], j);
            }
         }
      }
      for (double[] pool : GateD7Tide.pools(this.arrangement)) {
         this.pool(out, pool);
      }
      this.film(out);
      this.sink.end();
   }

   private void pool(VertexConsumer out, double[] p) {
      int parts = 28;
      double y = -0.40 + 0.3 * this.tide * 0.9;
      for (int k = 0; k < parts; k++) {
         double[][] q = new double[4][];
         for (int j = 0; j < 2; j++) {
            double a = Math.PI * 2 * (k + j) / parts, u = Math.sin(a), w = Math.cos(a), g = 1.0 + 0.1 * Math.sin(a * 3 + p[0]) + 0.05 * Math.sin(a * 5 + p[1]);
            q[j] = new double[]{p[0] + u * p[2] * g, p[1] + w * p[3] * g};
            q[3 - j] = new double[]{p[0] + u * p[2] * g * 0.62, p[1] + w * p[3] * g * 0.62};
         }
         int[] c = new int[4];
         for (int j = 0; j < 4; j++) {
            int sky = this.shine(q[j][0], y, q[j][1], 0.14);
            boolean rim = j < 2;
            int body = GateSky.mix(rim ? SHALLOW : DEEP, sky | 0xFF000000, (sky >>> 24) / 255.0);
            c[j] = byteOf(rim ? 0.42 : 0.66) << 24 | body & 0xFFFFFF;
         }
         for (int j = 0; j < 4; j++) {
            this.point(out, q[j][0], y, q[j][1], c[j]);
         }
         int sky = this.shine(p[0], y, p[1], 0.14), mid = byteOf(0.72) << 24 | GateSky.mix(DEEP, sky | 0xFF000000, (sky >>> 24) / 255.0) & 0xFFFFFF;
         this.point(out, q[3][0], y, q[3][1], c[3]);
         this.point(out, q[2][0], y, q[2][1], c[2]);
         this.point(out, p[0], y, p[1], mid);
         this.point(out, p[0], y, p[1], mid);
      }
   }

   /** The shine on the bar itself; in the ending the water that covers it. */
   private void film(VertexConsumer out) {
      boolean in = this.mood == GateD7Tide.IN;
      int side = GRID * 2 + 1;
      double y = 0.025 + (in ? this.stands : 0.0);
      for (int i = 0; i < side; i++) {
         for (int k = 0; k < side; k++) {
            double e = edge(i, k), x = i - GRID, z = k - GRID - 4.0;
            if (e < -1.5) {
               this.colours[i * side + k] = 0;
               continue;
            }
            double n = this.soft(x, z * 1.7, 0.25, 9), want = 0.25 + 0.75 * Math.min(1.0, e / 21.0) + 0.42 * (n - 0.5), has = 0.66 + 0.68 * this.tide, wet = GateD7Tide.smooth((has - want) / 0.13);
            double line = Math.clamp(1.0 - Math.abs(has - want - 0.02) / 0.035, 0.0, 1.0) * (0.25 + 0.6 * this.tide), covered = 0.0;
            if (in) {
               double front = this.comes + 2.2 * Math.sin(x * 0.19) + 1.1 * Math.sin(x * 0.53 + this.time * 0.03);
               covered = GateD7Tide.smooth((front - z) / 3.0);
               wet = Math.max(wet, covered);
               line = Math.max(line * (1.0 - covered), Math.clamp(1.0 - Math.abs(front - z - 0.6) / 2.4, 0.0, 1.0) * (0.75 + 0.25 * n));
               // threads of foam it leaves behind
               line = Math.max(line, covered * 0.5 * Math.pow(this.soft(x * 1.6, z * 1.6, 2.5, 4), 5.0));
            }
            int sky = this.shine(x, y, z, 0.16);
            // damp sand is darker, then the sky lies on it
            double k0 = (sky >>> 24) / 255.0, a = wet * Math.max(0.40 + 0.58 * k0, covered * (0.45 + 0.5 * k0));
            int body = GateSky.mix(GateSky.mix(0xFF947850, SHALLOW, covered * 0.9), sky | 0xFF000000, Math.min(1.0, k0 * 1.12));
            body = GateSky.mix(body, 0xFFFFFFFF, line);
            this.colours[i * side + k] = byteOf(Math.max(a, line * 0.9) * Math.clamp((e + 1.5) / 1.5, 0.0, 1.0)) << 24 | body & 0xFFFFFF;
         }
      }
      for (int i = 0; i + 1 < side; i++) {
         for (int k = 0; k + 1 < side; k++) {
            int a = this.colours[i * side + k], b = this.colours[(i + 1) * side + k], c = this.colours[(i + 1) * side + k + 1], d = this.colours[i * side + k + 1];
            if ((a | b | c | d) >>> 24 == 0) {
               continue;
            }
            double x = i - GRID, z = k - GRID - 4.0;
            if (!in && GateD7Tide.pooled(this.arrangement, x + 0.5, z + 0.5)) {
               continue;
            }
            this.point(out, x, y, z, a);
            this.point(out, x, y, z + 1, d);
            this.point(out, x + 1, y, z + 1, c);
            this.point(out, x + 1, y, z, b);
         }
      }
   }

   /** The quiet water behind something, while a wave is on its way. */
   void quiet(double x, double z, double half, double deep, boolean west, float shown) {
      x += this.ox;
      z += this.oz;
      List<double[]> lines = new ArrayList<>();
      double x0 = west ? x : x - half, x1 = west ? x + deep : x + half, z0 = west ? z - half : z, z1 = west ? z + half : z + deep;
      lines.add(new double[]{1, 0, -x0});
      lines.add(new double[]{-1, 0, x1});
      lines.add(new double[]{0, 1, -z0});
      lines.add(new double[]{0, -1, z1});
      this.warnings.add(new Warning(new Area(lines, this.oy - 0.4, this.oy + 0.7, x0, z0, x1, z1), shown * 0.4F, 0x3FD8A0));
   }
}
