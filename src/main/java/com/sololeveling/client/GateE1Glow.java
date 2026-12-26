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
import com.sololeveling.GateE1Light;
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
 * The light of The Last Lamp as it is seen (docs/gates/e1-last-lamp.md, section 2), and the fog and the sea under it. The
 * arms, the storm lamps' rings and the warnings are cut out of the faces of the blocks themselves, by the sums the server
 * uses ({@link GateE1Light}): where the stones are bright a creature can be hurt, to the pixel. All places are the gate's own.
 */
final class GateE1Glow {
   private static final int WIDE = 28, LOW = -7, HIGH = 13;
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

   private record Ring(double x, double y, double z, double r, float power) {
   }

   private record Warning(Area area, float grown) {
   }

   // what this frame's shapes have told
   private boolean seen;
   private double ox, oy, oz;
   private int state;
   private float since, time;
   private int mood;
   private float moodSince;
   private final List<Ring> rings = new ArrayList<>();
   private final List<Warning> warnings = new ArrayList<>();

   // ---------------------------------------------------------------- told by the poses

   /** The great lamp was drawn: its foot stands ten blocks over the gallery, at the middle. */
   void lamp(Vec3 at, int state, float since, float time, int mood, float moodSince) {
      this.seen = true;
      this.ox = at.x;
      this.oy = at.y - 10.0;
      this.oz = at.z;
      this.state = state;
      this.since = since;
      this.time = time;
      this.mood = mood;
      this.moodSince = moodSince;
   }

   /** World places, turned into the gate's own when they are drawn. */
   void ring(double x, double y, double z, double r, float power) {
      this.rings.add(new Ring(x, y, z, r, power));
   }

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
      this.warnings.add(new Warning(new Area(lines, low, high, x - reach, z - reach, x + reach, z + reach), grown));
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
   void look(BlockGetter level, BlockPos middle, int lamp) {
      if (lamp != this.whose || !middle.equals(this.scanned)) {
         this.whose = lamp;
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
      for (int z = -WIDE; z <= WIDE; z++) {
         if (x * x + z * z > 27.6 * 27.6) {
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
         this.rings.clear();
         this.warnings.clear();
         return;
      }
      this.seen = false;
      this.cx = cam.x - this.ox;
      this.cy = cam.y - this.oy;
      this.cz = cam.z - this.oz;
      this.sea();
      this.ground();
      this.air();
      this.rings.clear();
      this.warnings.clear();
   }

   /** 0 while the light is the lamp's amber, 1 when it is the Burning Glass. */
   private double red() {
      int mode = GateE1Light.mode(this.state);
      return mode == GateE1Light.BURN ? 1.0 : mode == GateE1Light.WARN ? GateE1Light.smooth(this.since / 24.0) : 0.0;
   }

   private Area arm(int arm, double half) {
      double angle = GateE1Light.angle(this.state, this.since) + arm * 180.0, a = Math.toRadians(angle - half), b = Math.toRadians(angle + half);
      return new Area(List.of(through(0, 0, Math.cos(a), -Math.sin(a)), through(0, 0, -Math.cos(b), Math.sin(b))), -100, 100, -WIDE, -WIDE, WIDE, WIDE);
   }

   private void ground() {
      double red = this.red();
      // the stones in their own colours, nearly three times as bright: what is there is multiplied, twice over
      VertexConsumer out = this.sink.begin(true, MULTIPLIES, false, true);
      double lr = 1.0, lg = 0.82 - 0.5 * red, lb = 0.5 - 0.26 * red;
      List<Area> arms = new ArrayList<>();
      for (int arm = 0; arm < GateE1Light.arms(this.state); arm++) {
         double half = GateE1Light.half(this.state, this.since, arm);
         if (half > 0.05) {
            Area area = this.arm(arm, half);
            arms.add(area);
            this.lay(out, area, 0.0, 2, (x, y, z, nx, ny, nz) -> {
               double r = Math.max(1.0, Math.hypot(x, z)), to = -(x * nx + z * nz) / r, k = (0.50 + 0.26 * Math.exp(-r / 22.0)) * (ny > 0.5F ? 1.0 : to > 0.0 ? 1.0 : 0.55);
               return rgb(lr * k, lg * k, lb * k);
            });
         }
      }
      List<Area> round = new ArrayList<>();
      for (Ring ring : this.rings) {
         List<double[]> lines = new ArrayList<>();
         double x = ring.x - this.ox, y = ring.y - this.oy, z = ring.z - this.oz;
         round(lines, x, z, ring.r, 0, 180);
         Area area = new Area(lines, y - 1.2, y + 2.9, x - ring.r, z - ring.r, x + ring.r, z + ring.r);
         round.add(area);
         this.lay(out, area, 0.0, 2, (px, py, pz, nx, ny, nz) -> {
            double d = Math.hypot(px - x, pz - z), k = ring.power * (0.78 - 0.25 * d / ring.r);
            return rgb(k, k * 0.78, k * 0.42);
         });
      }
      this.sink.end();
      // the edges, and the warnings over them
      out = this.sink.begin(true, ADDS, false, true);
      int edge = red > 0.5 ? 0xD0FF5040 : 0xB0FFC868;
      for (Area area : arms) {
         this.lay(out, area, 0.13, 1, (x, y, z, nx, ny, nz) -> edge);
      }
      for (int i = 0; i < round.size(); i++) {
         int c = (int)(150 * this.rings.get(i).power) << 24 | 0xFFC060;
         this.lay(out, round.get(i), 0.1, 1, (x, y, z, nx, ny, nz) -> c);
      }
      for (Warning w : this.warnings) {
         Area area = this.own(w.area);
         int fill = (int)(34 + 66 * w.grown) << 24 | GateE1Light.CRIMSON, line = 0xE0000000 | GateE1Light.CRIMSON;
         this.lay(out, area, 0.0, 1, (x, y, z, nx, ny, nz) -> fill);
         this.lay(out, area, 0.12, 1, (x, y, z, nx, ny, nz) -> line);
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

   // ---------------------------------------------------------------- the light in the air

   private static final double[] OUTWARD = {4.6, 8, 12, 16.4, 21, 26.3, 34, 48, 70, 110, 170, 240};

   private void air() {
      VertexConsumer out = this.sink.begin(false, ADDS, false, false);
      double red = this.red(), angle = GateE1Light.angle(this.state, this.since);
      int warm = GateSky.mix(0xFFFFC468, 0xFFFF5038, red) & 0xFFFFFF, hot = GateSky.mix(0xFFFFE8B8, 0xFFFF9080, red) & 0xFFFFFF;
      for (int arm = 0; arm < GateE1Light.arms(this.state); arm++) {
         double half = GateE1Light.half(this.state, this.since, arm);
         if (half <= 0.05) {
            continue;
         }
         double strong = Math.min(1.0, half / 5.0) * (1.0 + 0.8 * red);
         int planes = half > 12 ? 9 : 5;
         for (int k = 0; k < planes; k++) {
            double at = -1.0 + 2.0 * k / (planes - 1), a = Math.toRadians(angle + arm * 180.0 + half * at), sin = Math.sin(a), cos = Math.cos(a);
            boolean edge = k == 0 || k == planes - 1;
            for (int i = 0; i + 1 < OUTWARD.length; i++) {
               double r0 = OUTWARD[i], r1 = OUTWARD[i + 1], f0 = Math.exp(-r0 / 58.0) * strong, f1 = Math.exp(-r1 / 58.0) * strong;
               double foot0 = this.foot(r0 + 0.01, sin, cos), foot1 = this.foot(r1 - 0.01, sin, cos), mid = 15.0, wide0 = 3.0 + r0 * 0.05, wide1 = 3.0 + r1 * 0.05;
               // a wall on each edge, from the stones up; between them only a breath of it
               double wall = edge ? 0.24 : 0.014;
               this.sheet(out, sin, cos, r0, r1, foot0, foot1, mid - wide0, mid - wide1, warm, wall * f0, wall * f1, wall * 0.45 * f0, wall * 0.45 * f1);
               // the beam itself, at the height of the lens
               double core = (edge ? 0.12 : 0.15) * (1.0 - 0.45 * Math.abs(at));
               this.sheet(out, sin, cos, r0, r1, mid - wide0, mid - wide1, mid, mid, hot, wall * 0.45 * f0, wall * 0.45 * f1, core * f0, core * f1);
               this.sheet(out, sin, cos, r0, r1, mid, mid, mid + wide0, mid + wide1, hot, core * f0, core * f1, 0, 0);
            }
         }
      }
      // over a storm lamp's ring stands a low wall of light
      for (Ring ring : this.rings) {
         double x = ring.x - this.ox, y = ring.y - this.oy, z = ring.z - this.oz;
         for (int i = 0; i < SIDES; i++) {
            double a = Math.PI * 2 * i / SIDES, b = Math.PI * 2 * (i + 1) / SIDES;
            int low = (int)(64 * ring.power) << 24 | 0xFFC060;
            this.point(out, x + Math.sin(a) * ring.r, y + 0.02, z + Math.cos(a) * ring.r, low);
            this.point(out, x + Math.sin(b) * ring.r, y + 0.02, z + Math.cos(b) * ring.r, low);
            this.point(out, x + Math.sin(b) * ring.r, y + 1.0, z + Math.cos(b) * ring.r, 0xFFC060);
            this.point(out, x + Math.sin(a) * ring.r, y + 1.0, z + Math.cos(a) * ring.r, 0xFFC060);
         }
      }
      this.sink.end();
   }

   private void sheet(VertexConsumer out, double sin, double cos, double r0, double r1, double l0, double l1, double h0, double h1, int colour, double a0, double a1, double b0, double b1) {
      this.point(out, sin * r0, l0, cos * r0, byteOf(a0) << 24 | colour);
      this.point(out, sin * r1, l1, cos * r1, byteOf(a1) << 24 | colour);
      this.point(out, sin * r1, h1, cos * r1, byteOf(b1) << 24 | colour);
      this.point(out, sin * r0, h0, cos * r0, byteOf(b0) << 24 | colour);
   }

   /** What the light falls on, this far out: the deck, the gallery, or the fog. */
   private double foot(double r, double sin, double cos) {
      return r < GateE1Light.DECK ? 4.0 : r < GateE1Light.RAIL ? 0.0 : this.mood == 3 ? -12.0 : this.fog(sin * r, cos * r);
   }

   // ---------------------------------------------------------------- the fog, and the sea under it

   private static final int ROUND = 96, OUT = 25;
   private final double[] far = new double[OUT + 1];

   /** The height of the fog's top. */
   private double fog(double x, double z) {
      double t = this.time;
      return -10.0 + 0.8 * Math.sin(x * 0.085 + t * 0.011) + 0.7 * Math.sin(z * 0.07 - t * 0.013 + x * 0.031) + 0.45 * Math.sin((x + z) * 0.17 + t * 0.021);
   }

   /** From 0 to 1, slow and soft. */
   private double cloud(double x, double z, double drift, int seed) {
      double t = this.time * 0.01 * drift;
      return 0.5 + 0.22 * Math.sin(x * 0.061 + t + seed) + 0.2 * Math.sin(z * 0.083 - t * 0.8 + seed * 1.7 + 0.9 * Math.sin(x * 0.04 + t * 0.3)) + 0.12 * Math.sin((x - z) * 0.19 + t * 1.6 + seed * 2.3);
   }

   private void sea() {
      double s = this.mood == 3 ? this.moodSince : -1.0, sinks = GateE1Light.smooth((s - 60.0) / 110.0), clears = GateE1Light.smooth((s - 80.0) / 90.0), day = GateE1Light.smooth((s - 10.0) / 160.0);
      for (int i = 0; i <= OUT; i++) {
         this.far[i] = 10.5 + 250.0 * Math.pow(i / (double)OUT, 2.1);
      }
      int air = GateE1Art.horizon(day);
      if (s >= 0.0) {
         // the sea, quite flat, with the sun's road on it towards the east
         this.sheet(true, (x, z, r) -> -36.0 + 0.05 * Math.sin(x * 0.4 + this.time * 0.03), (x, z, r) -> {
            double away = Math.abs(GateE1Light.wrap(Math.toDegrees(Math.atan2(x, z)) - 90.0)), road = Math.exp(-away * away / (r < 60 ? 130.0 : 90.0)) * day;
            double glint = Math.pow(0.5 + 0.5 * Math.sin(x * 0.9 + this.time * 0.05) * Math.sin(z * 1.3 - this.time * 0.04 + x * 0.35), 2.0), foam = r < 34 ? Math.clamp((33.0 - r) / 5.0, 0.0, 0.5) : 0.0;
            int water = GateSky.mix(0xFF14283A, GateSky.mix(0xFF2C6880, 0xFF3F88A0, this.cloud(x, z, 0.4, 3)), day);
            water = GateSky.mix(water, 0xFFFFD890, road * (0.25 + 0.7 * glint));
            return GateSky.mix(GateSky.mix(water, 0xFFE8F0F0, foam), air, Math.clamp((r - 120.0) / 130.0, 0.0, 1.0));
         });
      }
      double left = 1.0 - clears;
      if (left <= 0.01) {
         return;
      }
      double low = 26.0 * sinks;
      int deep = GateSky.mix(0xFF3C5266, 0xFFC8B8B0, day * 0.8), pale = GateSky.mix(0xFF7D97AC, 0xFFF4E6D8, day * 0.8);
      // the body of it hides what is below; over it drift three thin sheets
      for (int layer = 0; layer < 4; layer++) {
         int n = layer;
         double thick = layer == 0 ? 1.0 : 0.42 - 0.08 * layer;
         this.sheet(n == 0 && left > 0.98, (x, z, r) -> this.fog(x, z) - 1.4 + n * 0.75 - low + (n == 0 ? 0.0 : 0.6 * this.cloud(x, z, 2.0 + n, n * 5)), (x, z, r) -> {
            double c = this.cloud(x, z, 1.0 + n * 0.8, n * 7), fades = Math.clamp((r - 90.0) / 150.0, 0.0, 1.0);
            double a = n == 0 ? left : left * thick * Math.clamp(c * 1.6 - 0.35, 0.0, 1.0) * (1.0 - fades);
            return byteOf(a) << 24 | GateSky.mix(GateSky.mix(deep, pale, n == 0 ? c * 0.7 : 0.45 + 0.5 * c), air, fades) & 0xFFFFFF;
         });
      }
      // where an arm crosses it the fog glows, with the same edges
      VertexConsumer out = this.sink.begin(false, ADDS, false, false);
      double red = this.red();
      int warm = GateSky.mix(0xFFFFA444, 0xFFFF4838, red) & 0xFFFFFF;
      for (int arm = 0; arm < GateE1Light.arms(this.state); arm++) {
         double half = GateE1Light.half(this.state, this.since, arm), middle = GateE1Light.angle(this.state, this.since) + arm * 180.0;
         if (half <= 0.05) {
            continue;
         }
         int parts = 10;
         for (int k = 0; k < parts; k++) {
            double a = Math.toRadians(middle - half + half * 2 * k / parts), b = Math.toRadians(middle - half + half * 2 * (k + 1) / parts);
            for (int i = 4; i < OUT; i++) {
               this.glow(out, a, this.far[i], low, left, warm);
               this.glow(out, b, this.far[i], low, left, warm);
               this.glow(out, b, this.far[i + 1], low, left, warm);
               this.glow(out, a, this.far[i + 1], low, left, warm);
            }
         }
      }
      this.sink.end();
   }

   private void glow(VertexConsumer out, double a, double r, double low, double left, int colour) {
      double x = Math.sin(a) * r, z = Math.cos(a) * r, c = this.cloud(x, z, 1.8, 7), k = left * Math.exp(-Math.max(0.0, r - 26.0) / 70.0) * (0.10 + 0.34 * c);
      this.point(out, x, this.fog(x, z) + 1.3 - low, z, byteOf(k) << 24 | colour);
   }

   private interface Height {
      double at(double x, double z, double r);
   }

   private interface Tint {
      int at(double x, double z, double r);
   }

   /** One sheet from the tower to the horizon. */
   private void sheet(boolean hides, Height height, Tint tint) {
      VertexConsumer out = this.sink.begin(false, OVER, hides, false);
      float[][] y = new float[OUT + 1][ROUND];
      int[][] c = new int[OUT + 1][ROUND];
      for (int i = 0; i <= OUT; i++) {
         for (int k = 0; k < ROUND; k++) {
            double x = Mth.sin((float)(Math.PI * 2 * k / ROUND)) * this.far[i], z = Mth.cos((float)(Math.PI * 2 * k / ROUND)) * this.far[i];
            y[i][k] = (float)height.at(x, z, this.far[i]);
            c[i][k] = tint.at(x, z, this.far[i]);
         }
      }
      for (int i = 0; i < OUT; i++) {
         for (int k = 0; k < ROUND; k++) {
            int next = (k + 1) % ROUND;
            for (int[] q : new int[][]{{i, k}, {i, next}, {i + 1, next}, {i + 1, k}}) {
               float a = (float)(Math.PI * 2 * q[1] / ROUND);
               this.point(out, Mth.sin(a) * this.far[q[0]], y[q[0]][q[1]], Mth.cos(a) * this.far[q[0]], c[q[0]][q[1]]);
            }
         }
      }
      this.sink.end();
   }
}
