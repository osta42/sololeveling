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
import com.sololeveling.GateE3Bridge;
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
 * The air of The Tollbridge (docs/gates/e3-tollbridge.md, sections 3, 4 and 9) and its warnings: the gorge beyond the blocks,
 * mist in it, two falls, and the river that is there all along. Warnings are cut out of the blocks' own faces. All places are the gate's own.
 */
final class GateE3Glow {
   private static final int WIDE = 12, SOUTH = 29, NORTH = -36, LOW = -1, HIGH = 3;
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
      this.beyond();
      if (this.ends > GateE3Bridge.LETS_GO[0]) {
         this.river();
      }
      this.falls();
      this.mist();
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
         int fill = (int)(70 + 100 * Math.clamp(w.grown, 0.0F, 1.0F)) << 24 | GateE3Bridge.WARNS, line = 0xFF000000 | GateSky.mix(0xFF000000 | GateE3Bridge.WARNS, 0xFFFFF4C8, 0.35) & 0xFFFFFF;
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

   // ---------------------------------------------------------------- the gorge beyond the blocks

   /** From 0 to 1, soft; it moves slowly with {@code drift}. */
   private double soft(double x, double z, double drift, int seed) {
      double t = this.time * 0.01 * drift;
      return Math.clamp(0.5 + 0.22 * Math.sin(x * 0.061 + t + seed) + 0.2 * Math.sin(z * 0.103 - t * 0.8 + seed * 1.7 + 0.9 * Math.sin(x * 0.04 + t * 0.3)) + 0.14 * Math.sin((x - z) * 0.19 + t * 1.6 + seed * 2.3), 0.0, 1.0);
   }

   /** How far the air has cleared. */
   private double clear() {
      return GateE3Art.clears(this.ends);
   }

   /** This colour, as far off as this place is. */
   private int far(int colour, double x, double y, double z) {
      double dx = x - this.cx, dy = y - this.cy, dz = z - this.cz, clear = this.clear(), near = GateE3Art.near(clear), far = GateE3Art.far(clear);
      return 0xFF000000 | GateSky.mix(colour, GateE3Art.air(clear), GateE3Bridge.smooth((Math.sqrt(dx * dx + dy * dy + dz * dz) - near) / (far - near)));
   }

   private static final int EDGE = 44, END = 236;

   /** The two cliffs go on, up and down the gorge, with trees on them; behind them stand mountains, one paler than the other. */
   private void beyond() {
      double clear = this.clear();
      VertexConsumer out = this.sink.begin(false, OVER, true, false);
      // mountains: three rows
      for (int row = 2; row >= 0; row--) {
         double r = 175 + 42 * row;
         int parts = 90;
         double back = 0.70 + 0.12 * row;
         int body = GateSky.mix(GateSky.mix(0xFF5C746C, 0xFF5E8C76, clear), GateE3Art.air(clear), back - 0.12 * clear), foot = GateSky.mix(body, GateE3Art.air(clear), 0.75);
         for (int i = 0; i < parts; i++) {
            double a = Math.PI * 2 * i / parts, b = Math.PI * 2 * (i + 1) / parts, ha = this.ridge(a, row), hb = this.ridge(b, row);
            double xa = Math.sin(a) * r, za = Math.cos(a) * r, xb = Math.sin(b) * r, zb = Math.cos(b) * r;
            int lit = GateSky.mix(body, 0xFFFFFFFF, 0.05 * Math.sin(i * 2.3) + 0.05);
            this.point(out, xa, -60, za, foot);
            this.point(out, xa, ha, za, lit);
            this.point(out, xb, hb, zb, lit);
            this.point(out, xb, -60, zb, foot);
         }
      }
      if (this.shape == null) {
         this.shape = new float[4096 * 12];
         this.base = new int[4096];
         this.lay();
         this.shape = java.util.Arrays.copyOf(this.shape, this.quads * 12);
         this.shown = new int[this.quads];
      }
      double day = 0.80 + 0.22 * clear;
      // how far off each piece is changes slowly: their colours only every few blocks
      if (Math.abs(this.cx - this.wasX) + Math.abs(this.cy - this.wasY) + Math.abs(this.cz - this.wasZ) > 3.0 || Math.abs(clear - this.wasClear) > 0.02) {
         this.wasX = this.cx;
         this.wasY = this.cy;
         this.wasZ = this.cz;
         this.wasClear = clear;
         for (int q = 0; q < this.quads; q++) {
            this.shown[q] = this.far(GateSky.mix(0xFF000000, this.base[q], day), this.shape[q * 12], this.shape[q * 12 + 1], this.shape[q * 12 + 2]);
         }
      }
      float dx = (float)this.cx, dy = (float)this.cy, dz = (float)this.cz;
      for (int q = 0; q < this.quads; q++) {
         int at = q * 12, c = this.shown[q];
         if (this.ends < 0 && this.shape[at + 1] < -24 && this.shape[at + 4] < -20) {
            // under the mist
            continue;
         }
         for (int k = 0; k < 12; k += 3) {
            out.addVertex(this.shape[at + k] - dx, this.shape[at + k + 1] - dy, this.shape[at + k + 2] - dz).setColor(c);
         }
      }
      this.sink.end();
   }

   private float[] shape;
   private int[] base, shown;
   private int quads;
   private double wasX = 1.0E9, wasY, wasZ, wasClear = -1.0;

   private void quad(int colour, double... p) {
      if (this.quads == this.base.length) {
         this.base = java.util.Arrays.copyOf(this.base, this.quads * 2);
         this.shape = java.util.Arrays.copyOf(this.shape, this.quads * 24);
      }
      for (int i = 0; i < 12; i++) {
         this.shape[this.quads * 12 + i] = (float)p[i];
      }
      this.base[this.quads++] = colour;
   }

   private void wall(int c, double x0, double x1, double y0, double y1, double z0, double z1) {
      this.quad(c, x0, y0, z0, x0, y1, z0, x1, y1, z1, x1, y0, z1);
   }

   /** The cliffs, once and for all. */
   private void lay() {
      for (int side = -1; side <= 1; side += 2) {
         for (int way = -1; way <= 1; way += 2) {
            for (int x = EDGE; x < END; ) {
               int step = x < 90 ? 2 : x < 150 ? 4 : 8, to = x + step, high = step == 2 ? 3 : 6;
               double top = this.rim(side, way, x), top1 = this.rim(side, way, to), brow = GateE3Bridge.cliff(side, way * x, -1), brow1 = GateE3Bridge.cliff(side, way * to, -1);
               for (int y = -49; y < top; y += high) {
                  double y1 = Math.min(top, y + high), z = GateE3Bridge.cliff(side, way * x, y), h = GateE3Bridge.grain(x, y, side), band = Math.sin(y * 0.7 + 0.8 * Math.sin(x * 0.09));
                  int c = h > 0.9 ? 0xFF5F7A48 : band > 0.55 ? 0xFF7A7C76 : h > 0.6 ? 0xFF85867F : 0xFF74756F;
                  c = GateSky.mix(0xFF000000, c, 0.84 + 0.16 * h);
                  this.wall(c, way * x, way * to, y, y1, z, z);
                  double z1 = GateE3Bridge.cliff(side, way * to, y), zu = GateE3Bridge.cliff(side, way * x, y + high);
                  this.wall(GateSky.mix(0xFF000000, c, 0.82), way * to, way * to, y, y1, z, z1);
                  if (y1 < top) {
                     this.quad(0xFF6F7F58, way * x, y1, z, way * x, y1, zu, way * to, y1, zu, way * to, y1, z);
                  }
               }
               // behind the steps, so that no light comes through between two of them
               double deepest = -1.0E9;
               for (int y = -49; y < 0; y += 3) {
                  deepest = Math.max(deepest, side * GateE3Bridge.cliff(side, way * x, y));
               }
               this.wall(0xFF50524E, way * x, way * to, -49, top - 0.7, side * (deepest + 1.2), side * (deepest + 1.2));
               // the land behind: one unbroken slope, its foot sunk a little into the cliff's top
               double lip = -side * 1.6;
               int turf = GateSky.mix(0xFF000000, 0xFF56703F, 0.92 + 0.08 * GateE3Bridge.grain(x, 3, side));
               this.quad(turf, way * x, top - 0.6, brow + lip, way * x, top + 1.2, brow + side * 3, way * to, top1 + 1.2, brow1 + side * 3, way * to, top1 - 0.6, brow1 + lip);
               this.quad(turf, way * x, top + 1.2, brow + side * 3, way * x, top + 21, brow + side * 29, way * to, top1 + 21, brow1 + side * 29, way * to, top1 + 1.2, brow1 + side * 3);
               for (int n = 0; n < 3; n++) {
                  double h = GateE3Bridge.grain(x, n, 77 + side);
                  if (h > 0.45) {
                     continue;
                  }
                  double z = GateE3Bridge.cliff(side, way * x, -1) + side * (3 + n * 7 + 5 * h), tall = 9 + 16 * h, foot = top + 0.77 * (3 + n * 7) - 1, mx = way * x;
                  for (int k = 0; k < 5; k++) {
                     // tiers of a spruce, each a cross of two pointed sheets
                     double w = 3.4 - k * 0.62, y0 = foot + 1.5 + k * tall * 0.17, y1 = y0 + tall * 0.27;
                     int c = GateSky.mix(0xFF000000, h > 0.2 ? 0xFF4C6E4C : 0xFF3F5F44, 0.86 + 0.05 * k);
                     this.quad(c, mx - w, y0, z, mx, y1, z, mx, y1, z, mx + w, y0, z);
                     this.quad(c, mx, y0, z - w, mx, y1, z, mx, y1, z, mx, y0, z + w);
                  }
               }
               x = to;
            }
         }
      }
   }

   private double rim(int side, int way, int x) {
      return GateE3Bridge.rim(side, way * Math.min(x, 70)) + 3.0 * Math.sin(x * 0.11 + side) * Math.min(1.0, (x - EDGE) / 12.0);
   }

   /** How high a row of mountains stands in this direction. The gorge itself stays open. */
   private double ridge(double a, int row) {
      double h = 26 + 17 * row + 15 * Math.sin(a * 5 + row * 2.1) + 9 * Math.sin(a * 11 + row * 4.7) + 5 * Math.sin(a * 23 + row) + 2.2 * Math.sin(a * 47 + row * 3), open = Math.exp(-Math.pow((Math.abs(Math.sin(a)) - 1.0) / 0.012, 2.0));
      return h * (1.0 - 0.5 * open);
   }

   private static final double[] ALONG = along();

   private static double[] along() {
      double[] all = new double[49];
      for (int i = 0; i < 49; i++) {
         double t = (i - 24) / 24.0;
         all[i] = Math.signum(t) * (70.0 * Math.abs(t) + 170.0 * Math.pow(Math.abs(t), 3.0));
      }
      return all;
   }

   private interface High {
      double at(double x, double z);
   }

   private interface Tint {
      int at(double x, double y, double z);
   }

   /** One sheet from cliff to cliff, all along the gorge. */
   private void sheet(boolean hides, double south, double north, int across, High high, Tint tint) {
      VertexConsumer out = this.sink.begin(false, OVER, hides, false);
      double[][] y = new double[ALONG.length][across + 1];
      int[][] c = new int[ALONG.length][across + 1];
      for (int i = 0; i < ALONG.length; i++) {
         for (int k = 0; k <= across; k++) {
            double z = south + (north - south) * k / across;
            y[i][k] = high.at(ALONG[i], z);
            c[i][k] = tint.at(ALONG[i], y[i][k], z);
         }
      }
      for (int i = 0; i + 1 < ALONG.length; i++) {
         for (int k = 0; k < across; k++) {
            if ((c[i][k] | c[i + 1][k] | c[i][k + 1] | c[i + 1][k + 1]) >>> 24 == 0) {
               continue;
            }
            double z0 = south + (north - south) * k / across, z1 = south + (north - south) * (k + 1) / across;
            this.point(out, ALONG[i], y[i][k], z0, c[i][k]);
            this.point(out, ALONG[i], y[i][k + 1], z1, c[i][k + 1]);
            this.point(out, ALONG[i + 1], y[i + 1][k + 1], z1, c[i + 1][k + 1]);
            this.point(out, ALONG[i + 1], y[i + 1][k], z0, c[i + 1][k]);
         }
      }
      this.sink.end();
   }

   private void mist() {
      double sinks = this.ends < 0 ? 0.0 : GateE3Bridge.smooth((this.ends - GateE3Bridge.SINKS) / (GateE3Bridge.SUNK - GateE3Bridge.SINKS)), left = 1.0 - GateE3Bridge.smooth((sinks - 0.45) / 0.5);
      if (left <= 0.01) {
         return;
      }
      double low = 30.0 * sinks, clear = this.clear();
      int air = GateE3Art.air(clear), deep = GateSky.mix(0xFF9FB9AC, 0xFFCFDCCB, clear), pale = GateSky.mix(0xFFD6E4D9, 0xFFFFF8E8, clear);
      for (int layer = 0; layer < 5; layer++) {
         int n = layer;
         this.sheet(n == 0 && left > 0.98, 38, -46, 14, (x, z) -> -16.5 + n * 2.1 - low + (0.6 + 0.35 * n) * (this.soft(x * 1.7, z * 1.7, 2.0 + n, n * 5) * 2 - 1), (x, y, z) -> {
            double c = this.soft(x * (1.0 + 0.3 * n), z * (1.0 + 0.3 * n), 1.0 + n * 0.9, n * 7), fades = GateE3Bridge.smooth((Math.abs(x) - 110.0) / 110.0);
            double a = n == 0 ? left : left * (0.66 - 0.1 * n) * Math.clamp(c * 1.8 - 0.42, 0.0, 1.0);
            return byteOf(a) << 24 | GateSky.mix(GateSky.mix(deep, pale, n == 0 ? 0.15 + c * 0.6 : 0.4 + 0.6 * c), air, fades) & 0xFFFFFF;
         });
      }
   }

   /** Meadow and river, far down; beyond the blocks they are only drawn. */
   private void river() {
      this.sheet(true, 32, -42, 10, (x, z) -> -48.06 + (Math.abs(x) < EDGE - 1 ? -3.0 : 0.0), (x, y, z) -> this.far(GateSky.mix(0xFF5F8E44, 0xFF86AE58, this.soft(x * 3, z * 3, 0, 4)), x, y, z));
      double half = GateE3Bridge.RIVER + 0.6;
      VertexConsumer out = this.sink.begin(false, OVER, false, false);
      int parts = 150;
      double[][] at = new double[2][7 * 3];
      int[][] c = new int[2][7];
      for (int i = 0; i <= parts; i++) {
         double t = (i - parts / 2.0) / (parts / 2.0), x = Math.signum(t) * (60 * Math.abs(t) + 175 * Math.pow(Math.abs(t), 3)), mid = GateE3Bridge.river(x);
         for (int k = 0; k < 7; k++) {
            double u = k / 3.0 - 1.0, z = mid + u * half, wave = Math.sin(x * 0.55 - this.time * 0.09 + u * 2.2), glint = Math.pow(0.5 + 0.5 * wave * Math.sin(z * 1.9 + x * 0.3 + this.time * 0.04), 3.0);
            int water = GateSky.mix(0xFF2F8C94, 0xFF5FBDB4, Math.abs(u) * 0.8 + 0.2 * this.soft(x * 4, z * 4, 3, 2));
            water = GateSky.mix(water, 0xFFF6FBF4, Math.clamp(glint * 0.8 + (Math.abs(u) > 0.9 ? 0.35 : 0.0), 0.0, 1.0));
            at[i & 1][k * 3] = x;
            at[i & 1][k * 3 + 1] = -47.94 - (Math.abs(x) < EDGE ? 0.5 : 0.0) + 0.04 * wave;
            at[i & 1][k * 3 + 2] = z;
            c[i & 1][k] = 0xE8000000 | this.far(water, x, -48, z) & 0xFFFFFF;
         }
         if (i > 0) {
            for (int k = 0; k < 6; k++) {
               this.corner(out, at[1 - (i & 1)], c[1 - (i & 1)], k);
               this.corner(out, at[1 - (i & 1)], c[1 - (i & 1)], k + 1);
               this.corner(out, at[i & 1], c[i & 1], k + 1);
               this.corner(out, at[i & 1], c[i & 1], k);
            }
         }
      }
      this.sink.end();
   }

   private void corner(VertexConsumer out, double[] p, int[] c, int k) {
      this.point(out, p[k * 3], p[k * 3 + 1], p[k * 3 + 2], c[k]);
   }

   /** Where water comes over the edge: which cliff, how far east, how wide. */
   private static final double[][] FALLS = {{-1, -31, 3.2}, {1, 29, 2.4}, {-1, 38, 1.6}, {1, -78, 4.0}, {-1, 92, 4.4}};

   private void falls() {
      VertexConsumer out = this.sink.begin(false, OVER, false, false);
      double sinks = this.ends < 0 ? 0.0 : GateE3Bridge.smooth((this.ends - GateE3Bridge.SINKS) / 90.0), foot = -17.0 - 31.0 * sinks;
      for (double[] f : FALLS) {
         int side = (int)f[0], strips = 5;
         double top = GateE3Bridge.rim(side, (int)Math.round(f[1])) + 0.3, lip = 1.0E9;
         for (int y = -46; y < 0; y += 3) {
            for (int d = -2; d <= 2; d++) {
               lip = Math.min(lip, side * GateE3Bridge.cliff(side, (int)f[1] + d, y));
            }
         }
         for (int s = 0; s < strips; s++) {
            double x0 = f[1] + f[2] * (s / (double)strips - 0.5), x1 = x0 + f[2] / strips;
            for (int i = 0; i < 16; i++) {
               double t0 = i / 16.0, t1 = (i + 1) / 16.0, y0 = top + (foot - top) * t0, y1 = top + (foot - top) * t1;
               double z0 = side * (lip - 0.4 - 1.6 * Math.sqrt(t0) + (i == 0 ? 3.0 : 0.0)), z1 = side * (lip - 0.4 - 1.6 * Math.sqrt(t1));
               this.point(out, x0, y0, z0, this.spray(s, t0, x0, y0, z0));
               this.point(out, x1, y0, z0, this.spray(s, t0, x1, y0, z0));
               this.point(out, x1 + 0.3 * t1, y1, z1, this.spray(s, t1, x1, y1, z1));
               this.point(out, x0 - 0.3 * t1, y1, z1, this.spray(s, t1, x0, y1, z1));
            }
         }
      }
      this.sink.end();
   }

   private int spray(int strip, double t, double x, double y, double z) {
      double streak = 0.5 + 0.5 * Math.sin(t * 26.0 - this.time * 0.34 + strip * 2.4 + x);
      return byteOf((0.62 + 0.34 * streak) * (1.0 - 0.35 * t)) << 24 | this.far(GateSky.mix(0xFFA8CFCB, 0xFFFFFFFF, 0.35 + 0.65 * streak), x, y, z) & 0xFFFFFF;
   }
}
