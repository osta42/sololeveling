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
import com.sololeveling.GateE4Well;
import com.sololeveling.GateRoll;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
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
 * The air of The Wishing Well (docs/gates/e4-wishing-well.md, sections 3 and 7) and its warnings: the shaft of light, the wishes that fly,
 * rain, and the water that rises. Warnings are cut out of the blocks' own faces and lie a hand's breadth over them, on top of the carved coins. All places are the gate's own.
 */
final class GateE4Glow {
   private static final int WIDE = 27, SOUTH = 27, NORTH = -27, LOW = -1, HIGH = 4;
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

   private record Warning(Area area, float grown) {
   }

   // what this frame's shapes have told
   private boolean seen;
   private double ox, oy, oz;
   private float time;
   /** Ticks of the ending, or -1. */
   private float ends;
   private final List<Warning> warnings = new ArrayList<>();

   // ---------------------------------------------------------------- told by the poses

   /** The place itself was drawn: its middle stands here. */
   void place(double x, double y, double z, float time, float ends) {
      this.seen = true;
      this.ox = x;
      this.oy = y;
      this.oz = z;
      this.time = time;
      this.ends = ends;
   }

   void sector(double x, double y, double z, double angle, double half, double reach, float grown) {
      List<double[]> lines = new ArrayList<>();
      double a = Math.toRadians(angle - half), b = Math.toRadians(angle + half);
      lines.add(through(x, z, Math.cos(a), -Math.sin(a)));
      lines.add(through(x, z, -Math.cos(b), Math.sin(b)));
      round(lines, x, z, reach, angle, half);
      this.warnings.add(new Warning(new Area(lines, y - 1.3, y + 1.6, x - reach, z - reach, x + reach, z + reach), grown));
   }

   void circle(double x, double y, double z, double r, float grown) {
      List<double[]> lines = new ArrayList<>();
      round(lines, x, z, r, 0, 180);
      this.warnings.add(new Warning(new Area(lines, y - 1.3, y + 1.6, x - r, z - r, x + r, z + r), grown));
   }

   /** A strip from here along a hunter's yaw. */
   void lane(double x, double y, double z, double yaw, double from, double to, double half, float grown) {
      double dx = -Math.sin(Math.toRadians(yaw)), dz = Math.cos(Math.toRadians(yaw));
      List<double[]> lines = new ArrayList<>();
      lines.add(through(x + dx * from, z + dz * from, dx, dz));
      lines.add(through(x + dx * to, z + dz * to, -dx, -dz));
      lines.add(through(x + dz * half, z - dx * half, -dz, dx));
      lines.add(through(x - dz * half, z + dx * half, dz, -dx));
      this.warnings.add(new Warning(new Area(lines, y - 1.3, y + 1.6, x - to - 2, z - to - 2, x + to + 2, z + to + 2), grown));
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
      for (int z = NORTH; z <= SOUTH; z++) {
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
                  double lift = 0.004, over = 0.13, x0 = x - 0.5 + box.minX, x1 = x - 0.5 + box.maxX, y0 = y + box.minY, y1 = y + box.maxY, z0 = z - 0.5 + box.minZ, z1 = z - 0.5 + box.maxZ;
                  double[][] c = switch (side) {
                     case UP -> new double[][]{{x0, y1 + over, z0}, {x0, y1 + over, z1}, {x1, y1 + over, z1}, {x1, y1 + over, z0}};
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
      if (this.ends < GateE4Well.FULL) {
         this.beam();
      }
      if (this.ends >= 0) {
         this.wishes();
         this.water();
         this.rain();
         this.bow();
      }
      this.ground();
      this.warnings.clear();
   }

   /** Where gold light lies, something is due. */
   private void ground() {
      if (this.warnings.isEmpty()) {
         return;
      }
      VertexConsumer out = this.sink.begin(true, OVER, false, true);
      for (Warning w : this.warnings) {
         Area area = this.own(w.area);
         int fill = (int)(70 + 100 * Math.clamp(w.grown, 0.0F, 1.0F)) << 24 | GateE4Well.WARNS, line = 0xFF000000 | GateSky.mix(0xFF000000 | GateE4Well.WARNS, 0xFFFFF4C8, 0.35) & 0xFFFFFF;
         this.lay(out, area, 0.0, 1, (x, y, z, nx, ny, nz) -> fill);
         this.lay(out, area, 0.14, 1, (x, y, z, nx, ny, nz) -> line);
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

   // ---------------------------------------------------------------- light and water

   private static double hash(int a, int b) {
      double h = Math.sin(a * 127.1 + b * 311.7) * 43758.5453;
      return h - Math.floor(h);
   }

   /** What the sky throws down: a shaft of light that ends on the heap, and dust in it. */
   private void beam() {
      double grey = this.ends < 0 ? 0.0 : GateE4Well.smooth((this.ends - GateE4Well.GREY) / 30.0) * (1.0 - 0.8 * GateE4Well.smooth((this.ends - 370.0) / 60.0)), strong = 1.0 - 0.85 * grey;
      VertexConsumer out = this.sink.begin(false, ADDS, false, false);
      int sides = 20, rows = 9;
      double sway = 0.5 * Math.sin(this.time * 0.006);
      for (int shell = 0; shell < 5; shell++) {
         double wide = 1.0 - shell * 0.17;
         for (int i = 0; i < sides; i++) {
            double a = Math.PI * 2 * i / sides, b = Math.PI * 2 * (i + 1) / sides;
            for (int k = 0; k < rows; k++) {
               double t0 = k / (double)rows, t1 = (k + 1.0) / rows;
               this.shaft(out, a, t0, wide, sway, shell, strong);
               this.shaft(out, b, t0, wide, sway, shell, strong);
               this.shaft(out, b, t1, wide, sway, shell, strong);
               this.shaft(out, a, t1, wide, sway, shell, strong);
            }
         }
      }
      for (int i = 0; i < 90; i++) {
         // dust, or what is left of it
         double fall = (this.time * (0.0016 + 0.002 * hash(i, 1)) + hash(i, 2)) % 1.0, a = hash(i, 3) * 6.283 + this.time * 0.004 * (hash(i, 4) - 0.5), r = 5.2 * Math.sqrt(hash(i, 5)), y = 24.0 * (1.0 - fall);
         double lit = Math.sin(Math.PI * fall) * strong * (0.5 + 0.5 * Math.sin(this.time * 0.05 + i));
         this.spark(out, Math.sin(a) * r, y, GateE4Well.HEAPZ * (1.0 - y / GateE4Well.TOP) + Math.cos(a) * r, 0.022, byteOf(0.55 * lit) << 24 | 0xFFF2C8);
      }
      this.sink.end();
   }

   private void shaft(VertexConsumer out, double a, double t, double wide, double sway, int shell, double strong) {
      double r = (6.2 - 0.8 * t) * wide, y = (GateE4Well.TOP - 4) * (1.0 - t), z = (GateE4Well.HEAPZ + sway) * t;
      double streak = 0.75 + 0.25 * Math.sin(a * 5 + shell * 1.9 + this.time * 0.008), fades = Math.min(1.0, t * 3.0) * (1.0 - 0.75 * GateE4Well.smooth((t - 0.88) / 0.12));
      this.point(out, Math.sin(a) * r, y, z + Math.cos(a) * r, byteOf(0.05 * streak * fades * strong) << 24 | 0xCFEFF0);
   }

   /** A small square that looks at the camera. */
   private void spark(VertexConsumer out, double x, double y, double z, double size, int colour) {
      double dx = x - this.cx, dy = y - this.cy, dz = z - this.cz, d = Math.max(0.01, Math.sqrt(dx * dx + dy * dy + dz * dz)), h = Math.max(0.01, Math.hypot(dx, dz));
      double rx = dz / h * size, rz = -dx / h * size, ux = -dx * dy / (h * d) * size, uy = h / d * size, uz = -dz * dy / (h * d) * size;
      this.point(out, x - rx - ux, y - uy, z - rz - uz, colour);
      this.point(out, x + rx - ux, y - uy, z + rz - uz, colour);
      this.point(out, x + rx + ux, y + uy, z + rz + uz, colour);
      this.point(out, x - rx + ux, y + uy, z - rz + uz, colour);
   }

   /** Every wish it ever ate goes home. */
   private void wishes() {
      if (this.ends < GateE4Well.WISHES || this.ends > 270) {
         return;
      }
      VertexConsumer out = this.sink.begin(false, ADDS, false, false);
      for (int i = 0; i < 90; i++) {
         double t = this.ends - GateE4Well.WISHES - i * 1.0;
         if (t < 0) {
            continue;
         }
         double out0 = GateE4Well.smooth(t / 26.0), up = 0.010 * t * t * (0.8 + 0.5 * hash(i, 7)), y = 1.5 + 2.2 * out0 + up;
         if (y > GateE4Well.TOP + 14) {
            continue;
         }
         double a = i * 2.39996 + t * 0.045 * (i % 2 == 0 ? 1 : -1), r = (1.2 + 5.6 * hash(i, 8)) * out0;
         double x = this.wx * (1 - out0) + Math.sin(a) * r, z = this.wz * (1 - out0) + Math.cos(a) * r, beat = 0.8 + 0.2 * Math.sin(t * 0.4 + i);
         int c = i % 5 == 0 ? 0xFFB0C8 : i % 3 == 0 ? 0xBFF4FF : 0xFFD980;
         this.spark(out, x, y, z, 0.34, byteOf(0.10 * beat) << 24 | c);
         this.spark(out, x, y, z, 0.17, byteOf(0.26 * beat) << 24 | c);
         this.spark(out, x, y, z, 0.075, byteOf(0.95 * beat) << 24 | 0xFFF8E4);
         for (int k = 1; k < 5; k++) {
            this.spark(out, x - Math.sin(a) * 0.01 * k, y - k * (0.12 + 0.012 * t), z - Math.cos(a) * 0.01 * k, 0.07 - k * 0.011, byteOf(0.4 * beat * (1 - k / 5.0)) << 24 | c);
         }
      }
      this.sink.end();
   }

   /** How high the coins lie here, in the world. */
   double lies(double x, double z) {
      GateRoll.Roll roll = FloorArt.roll();
      return this.oy + GateE4Well.ground(roll == null ? 0 : roll.arrangement(), Math.round(x - this.ox), Math.round(z - this.oz));
   }

   /** Where it fell: the wishes come from there. */
   private double wx, wz;

   void fell(double x, double z) {
      this.wx = x - this.ox;
      this.wz = z - this.oz;
   }

   private double wave(double x, double z) {
      return 0.05 * Math.sin(x * 0.9 + this.time * 0.07) + 0.04 * Math.sin(z * 1.3 - this.time * 0.09 + x * 0.4) + 0.03 * Math.sin((x + z) * 2.1 + this.time * 0.13);
   }

   private int wet(double x, double z, double day) {
      double glint = Math.pow(0.5 + 0.5 * Math.sin(x * 1.7 + this.time * 0.06 + 1.4 * Math.sin(z * 0.9 + this.time * 0.04)) * Math.sin(z * 2.1 - this.time * 0.05 + x * 0.6), 5.0), r = Math.hypot(x, z);
      int c = GateSky.mix(GateSky.mix(0xFF2E8C8E, 0xFF1C5F66, Math.clamp(r / 22.0, 0.0, 1.0)), 0xFF5CB8C0, 0.55 * day);
      return byteOf(0.66 + 0.2 * glint) << 24 | GateSky.mix(c, 0xFFE8FFFF, Math.clamp(glint * 0.85, 0.0, 1.0)) & 0xFFFFFF;
   }

   private void water() {
      if (this.ends < GateE4Well.WETS) {
         return;
      }
      boolean full = this.ends >= GateE4Well.FULL;
      double level = full ? GateE4Well.TOP - 1.96 : GateE4Well.water(this.ends), edge = Math.max(GateE4Well.wide(level), GateE4Well.wide(level - 1)) + 0.7, day = GateE4Well.smooth((level - 20) / 45.0);
      VertexConsumer out = this.sink.begin(false, OVER, !full, false);
      int sides = 48, rows = 14;
      for (int k = 0; k < rows; k++) {
         double r0 = edge * k / rows, r1 = edge * (k + 1) / rows;
         for (int i = 0; i < sides; i++) {
            double a = Math.PI * 2 * i / sides, b = Math.PI * 2 * (i + 1) / sides;
            this.wetAt(out, a, r0, level, day, full);
            this.wetAt(out, a, r1, level, day, full);
            this.wetAt(out, b, r1, level, day, full);
            this.wetAt(out, b, r0, level, day, full);
         }
      }
      this.sink.end();
   }

   private void wetAt(VertexConsumer out, double a, double r, double level, double day, boolean full) {
      double x = Math.sin(a) * r, z = Math.cos(a) * r;
      this.point(out, x, level + (full ? 0.0 : this.wave(x, z)), z, full ? 0xFF1F6A70 : this.wet(x, z, day));
   }

   private void rain() {
      double falls = GateE4Well.smooth((this.ends - GateE4Well.RAIN + 14) / 30.0) * (1.0 - GateE4Well.smooth((this.ends - 385.0) / 40.0));
      if (falls <= 0.0) {
         return;
      }
      double floor = Math.max(0.1, GateE4Well.water(this.ends));
      VertexConsumer out = this.sink.begin(false, OVER, false, false);
      for (int i = 0; i < 420; i++) {
         if (hash(i, 11) > falls) {
            continue;
         }
         double speed = 1.5 + 0.5 * hash(i, 12), high = 26.0, y = floor + high - (this.time * speed + hash(i, 13) * 400.0) % high, r = Math.min(9.5, GateE4Well.wide(floor + 3) - 1) * Math.sqrt(hash(i, 14)), a = hash(i, 15) * 6.283;
         double x = Math.sin(a) * r, z = Math.cos(a) * r, dx = x - this.cx, dz = z - this.cz, d = Math.max(0.3, Math.hypot(dx, dz)), wide = 0.012 + 0.0009 * d, sx = dz / d * wide, sz = -dx / d * wide, tall = 0.9 + 0.5 * hash(i, 16);
         int c = byteOf(0.42 * Math.min(1.0, d / 1.5)) << 24 | 0xCDE8EE, fade = 0x00CDE8EE;
         this.point(out, x - sx, y, z - sz, c);
         this.point(out, x + sx, y, z + sz, c);
         this.point(out, x + sx, y + tall, z + sz, fade);
         this.point(out, x - sx, y + tall, z - sz, fade);
      }
      // rings where drops land
      for (int i = 0; i < 130; i++) {
         if (hash(i, 21) > falls) {
            continue;
         }
         double t = (this.time * 0.055 + hash(i, 22)) % 1.0;
         int turn = (int)Math.floor(this.time * 0.055 + hash(i, 22)) % 1000;
         double r = Math.min(11.0, GateE4Well.wide(floor) - 1) * Math.sqrt(hash(i * 7 + turn, 23)), a = hash(i * 5 + turn, 24) * 6.283, x = Math.sin(a) * r, z = Math.cos(a) * r, w = 0.06 + 0.34 * t;
         if (floor < 0.2 && Math.hypot(x, z - GateE4Well.HEAPZ) < 0.5) {
            continue;
         }
         int c = byteOf(0.5 * (1.0 - t)) << 24 | 0xE4F8FA;
         for (int k = 0; k < 8; k++) {
            double p = Math.PI * 2 * k / 8, q = Math.PI * 2 * (k + 1) / 8, y = floor + 0.09;
            this.point(out, x + Math.sin(p) * w, y, z + Math.cos(p) * w, c);
            this.point(out, x + Math.sin(q) * w, y, z + Math.cos(q) * w, c);
            this.point(out, x + Math.sin(q) * (w + 0.03), y, z + Math.cos(q) * (w + 0.03), c);
            this.point(out, x + Math.sin(p) * (w + 0.03), y, z + Math.cos(p) * (w + 0.03), c);
         }
      }
      this.sink.end();
   }

   /** After rain. */
   private void bow() {
      double shows = GateE4Well.smooth((this.ends - 405.0) / 60.0);
      if (shows <= 0.0) {
         return;
      }
      int[] colours = {0x8A5CE0, 0x5C8CF0, 0x5CD8C8, 0x8CE070, 0xF4E468, 0xF8A850, 0xF06A5C};
      VertexConsumer out = this.sink.begin(false, OVER, false, false);
      double far = 210.0;
      for (int band = 0; band <= 7; band++) {
         double r0 = 104 + band * 2.6, r1 = r0 + 2.6;
         int c0 = band == 0 ? 0 : colours[band - 1], c1 = band == 7 ? 0 : colours[band];
         for (int i = 0; i < 48; i++) {
            double a = Math.PI * i / 48, b = Math.PI * (i + 1) / 48;
            this.bowAt(out, a, r0, far, band == 0 ? colours[0] : c0, band == 0 ? 0.0 : shows);
            this.bowAt(out, b, r0, far, band == 0 ? colours[0] : c0, band == 0 ? 0.0 : shows);
            this.bowAt(out, b, r1, far, band == 7 ? colours[6] : c1, band == 7 ? 0.0 : shows);
            this.bowAt(out, a, r1, far, band == 7 ? colours[6] : c1, band == 7 ? 0.0 : shows);
         }
      }
      this.sink.end();
   }

   private void bowAt(VertexConsumer out, double a, double r, double far, int colour, double shows) {
      double x = -70 + Math.cos(a) * r, y = GateE4Well.TOP - 22 + Math.sin(a) * r;
      this.point(out, x, y, -far, byteOf(0.34 * shows * Math.sin(a) * Math.min(1.0, (y - GateE4Well.TOP) / 30.0)) << 24 | colour);
   }
}
