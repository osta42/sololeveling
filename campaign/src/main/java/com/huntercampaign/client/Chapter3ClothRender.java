package com.huntercampaign.client;

import com.huntercampaign.Campaign;
import com.huntercampaign.chapters.Chapter3Cloth;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** Draws cloth as cloth: a sheet in folds that stirs, gives way and drips, its dye soaking in from the hem. And the vats it came out of. */
final class Chapter3ClothRender extends EntityRenderer<Chapter3Cloth> {
   private static final ResourceLocation[] WEAVES = {skin("cloth_plain"), skin("cloth_bands"), skin("cloth_rings"), skin("cloth_print")};
   private static final ResourceLocation DYE = skin("dye"), SPILL = skin("spill"), WOOD = ResourceLocation.withDefaultNamespace("textures/block/stripped_oak_log.png"), IRON = ResourceLocation.withDefaultNamespace("textures/block/iron_block.png");

   private static ResourceLocation skin(String name) {
      return Campaign.id("textures/entity/c3/" + name + ".png");
   }

   private PoseStack.Pose pose;
   private VertexConsumer to;
   private int light;

   Chapter3ClothRender(EntityRendererProvider.Context context) {
      super(context);
   }

   @Override
   public ResourceLocation getTextureLocation(Chapter3Cloth cloth) {
      return WEAVES[0];
   }

   private void point(double x, double y, double z, int color, double shade, int alpha, double u, double v, int light) {
      int r = Mth.clamp((int)((color >> 16 & 255) * shade), 0, 255), g = Mth.clamp((int)((color >> 8 & 255) * shade), 0, 255), b = Mth.clamp((int)((color & 255) * shade), 0, 255);
      this.to.addVertex(this.pose, (float)x, (float)y, (float)z).setColor(r, g, b, alpha).setUv((float)u, (float)v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(this.pose, 0.0F, 1.0F, 0.0F);
   }

   private static int mix(int a, int b, double t) {
      int r = (int)Mth.lerp(t, a >> 16 & 255, b >> 16 & 255), g = (int)Mth.lerp(t, a >> 8 & 255, b >> 8 & 255), c = (int)Mth.lerp(t, a & 255, b & 255);
      return r << 16 | g << 8 | c;
   }

   /** The colour at a height of the cloth, 1 at the hem: what is new has come up from there. */
   private static int soaked(Chapter3Cloth cloth, double down) {
      if (cloth.now == -1) {
         return cloth.color();
      }
      double t = Mth.clamp(cloth.soak * 1.7 - (1.0 - down) * 0.7, 0.0, 1.0);
      return t >= 1.0 ? cloth.now : mix(cloth.was, cloth.now, t);
   }

   private static int lit(Chapter3Cloth cloth, double x, double y, double z, int least) {
      int light = LevelRenderer.getLightColor(cloth.level(), BlockPos.containing(x, y, z));
      return LightTexture.pack(Math.max(LightTexture.block(light), least), LightTexture.sky(light));
   }

   /** Colour carries its light with it; what is drained has less of it. */
   private static int least(Chapter3Cloth cloth) {
      int c = soaked(cloth, 0.5), high = Math.max(c >> 16 & 255, Math.max(c >> 8 & 255, c & 255)), low = Math.min(c >> 16 & 255, Math.min(c >> 8 & 255, c & 255));
      return (int)(cloth.glow() * (0.62 + 0.38 * Math.min(1.0, (high - low) / 90.0)));
   }

   @Override
   public void render(Chapter3Cloth cloth, float yaw, float partial, PoseStack stack, MultiBufferSource buffers, int light) {
      this.light = light;
      float time = cloth.tickCount + partial + cloth.seed() % 1000;
      stack.pushPose();
      stack.mulPose(Axis.YP.rotationDegrees(-cloth.getYRot()));
      this.pose = stack.last();
      switch (cloth.style()) {
         case Chapter3Cloth.HANG -> this.hang(cloth, time, partial, buffers);
         case Chapter3Cloth.SWAG -> this.swag(cloth, time, buffers);
         case Chapter3Cloth.VAT -> this.vat(cloth, time, buffers);
         case Chapter3Cloth.ROPE -> this.rope(cloth, buffers);
         default -> {
            this.to = buffers.getBuffer(RenderType.entityTranslucent(SPILL));
            this.blob(0.0, 0.012 + cloth.seed() % 7 * 0.001, 0.0, cloth.wide(), cloth.long_(), soaked(cloth, 1.0), 215, cloth.seed() * 0.7, light);
         }
      }
      stack.popPose();
   }

   // ---------------------------------------------------------------- cloth

   private void hang(Chapter3Cloth cloth, float time, float partial, MultiBufferSource buffers) {
      double w = cloth.wide(), h = cloth.long_(), thick = cloth.thick(), yaw = Math.toRadians(cloth.getYRot()), cos = Math.cos(yaw), sin = Math.sin(yaw);
      int least = least(cloth);
      int[] light = new int[4];
      for (int i = 0; i < 4; i++) {
         double x = (i % 2 == 0 ? -0.4 : 0.4) * w, y = i < 2 ? -Math.min(0.7, h * 0.4) : -h * 0.9;
         light[i] = lit(cloth, cloth.getX() + cos * x - sin * 0.2, cloth.getY() + y, cloth.getZ() + sin * x + cos * 0.2, least);
      }
      boolean near = this.entityRenderDispatcher.distanceToSqr(cloth) < 26 * 26;
      this.to = buffers.getBuffer(RenderType.entityCutoutNoCull(WEAVES[cloth.seed() % WEAVES.length]));
      this.sheet(cloth, time, partial, w, h, thick, 1, near, light);
      if (thick > 0.0) {
         this.sheet(cloth, time + 31, partial, w * 0.97, h * (0.55 + cloth.seed() % 30 * 0.01), thick, -1, near, light);
         // over the top
         int c = soaked(cloth, 0.0);
         this.point(-w / 2, 0.02, thick, c, 1.0, 255, 0, 0, light[0]);
         this.point(w / 2, 0.02, thick, c, 1.0, 255, w, 0, light[1]);
         this.point(w / 2, 0.02, -thick, c, 0.92, 255, w, thick * 2, light[1]);
         this.point(-w / 2, 0.02, -thick, c, 0.92, 255, 0, thick * 2, light[0]);
      } else {
         this.to = buffers.getBuffer(RenderType.entityCutoutNoCull(WOOD));
         this.box(-w / 2 - 0.16, -0.05, -0.05, w / 2 + 0.16, 0.05, 0.05, 0x8a6a4a, light[0]);
      }
      if (cloth.drop() > 0.0F) {
         this.drip(cloth, time, w, h, buffers, light[2]);
      }
   }

   private void sheet(Chapter3Cloth cloth, float time, float partial, double w, double h, double thick, int side, boolean near, int[] light) {
      int seed = cloth.seed(), across = Math.max(3, (int)Math.ceil(w * (near ? 7 : 3.5))), down = Math.max(3, (int)Math.ceil(h * (near ? 2.6 : 1.3)));
      double wind = cloth.wind, push = Mth.lerp(partial, cloth.pushWas, cloth.push);
      double[][] x = new double[down + 1][across + 1], y = new double[down + 1][across + 1], z = new double[down + 1][across + 1], shade = new double[down + 1][across + 1];
      for (int j = 0; j <= down; j++) {
         double t = j / (double)down, deep = 0.025 + 0.1 * Math.pow(t, 0.7);
         double sway = (Math.sin(time * 0.045 + seed) * 0.045 + Math.sin(time * 0.021 + seed * 0.3) * 0.05 * (wind - 0.6)) * t * t * h * 0.55;
         for (int i = 0; i <= across; i++) {
            double s = (i / (double)across - 0.5) * w, a = s * 5.6 + seed * 1.3 + 1.1 * Math.sin(s * 1.6 + seed) + side * 0.8 + Math.sin(time * 0.05 + t * 2.5) * 0.25 * wind * t;
            double fold = Math.sin(a) * 0.75 + 0.25 * Math.sin(a * 2.1 + t * 1.4), ripple = Math.sin(time * 0.09 * wind - t * 4.0 + s * 1.2) * 0.02 * wind * t;
            double edge = Math.pow(Math.abs(s) / (w / 2), 6);
            x[j][i] = s * (1.0 + 0.03 * t) + Math.cos(a) * deep * 0.35;
            y[j][i] = -t * h * (1.0 + 0.035 * Math.sin(s * 2.1 + seed) + 0.03 * edge) + 0.02 * (1 - t);
            double lean = sway + ripple, out = fold * deep;
            if (thick > 0.3 || thick == 0.0) { // something solid is behind it: every fold comes forward
               out = side * (fold + 1.05) * deep;
               lean = side * Math.abs(lean);
            }
            z[j][i] = side * thick + out + lean + push * t * Math.exp(-(s - cloth.pushAt) * (s - cloth.pushAt) * 1.4) * (side > 0 == push > 0 || thick < 0.3 ? 1.0 : 0.6);
            // bright where it comes forward, dark where it goes in, and a light from one side
            shade[j][i] = (0.83 + 0.13 * fold * side + 0.07 * Math.cos(a)) * (t < 0.08 ? 0.9 : 1.0) * (1.03 - 0.1 * t * t) * (side < 0 ? 0.88 : 1.0);
         }
      }
      for (int j = 0; j < down; j++) {
         int top = soaked(cloth, j / (double)down), low = soaked(cloth, (j + 1) / (double)down);
         // the hem has drunk most
         double a = j / (double)down, b = (j + 1) / (double)down;
         for (int i = 0; i < across; i++) {
            double g = i / (double)across, k = (i + 1) / (double)across;
            int l = between(light, g, a), r = between(light, k, a), lb = between(light, g, b), rb = between(light, k, b);
            double u0 = i / (double)across * w, u1 = (i + 1) / (double)across * w;
            this.point(x[j][i], y[j][i], z[j][i], top, shade[j][i], 255, u0, a * h, l);
            this.point(x[j + 1][i], y[j + 1][i], z[j + 1][i], low, shade[j + 1][i], 255, u0, b * h, lb);
            this.point(x[j + 1][i + 1], y[j + 1][i + 1], z[j + 1][i + 1], low, shade[j + 1][i + 1], 255, u1, b * h, rb);
            this.point(x[j][i + 1], y[j][i + 1], z[j][i + 1], top, shade[j][i + 1], 255, u1, a * h, r);
         }
      }
   }

   private static int between(int[] light, double across, double down) {
      double a = Mth.lerp2(across, down, LightTexture.block(light[0]), LightTexture.block(light[1]), LightTexture.block(light[2]), LightTexture.block(light[3]));
      double b = Mth.lerp2(across, down, LightTexture.sky(light[0]), LightTexture.sky(light[1]), LightTexture.sky(light[2]), LightTexture.sky(light[3]));
      return (int)(a * 16) | (int)(b * 16) << 16;
   }

   /** What it loses falls from the hem, and lies under it. */
   private void drip(Chapter3Cloth cloth, float time, double w, double h, MultiBufferSource buffers, int light) {
      int seed = cloth.seed(), color = soaked(cloth, 1.0);
      double x = (Chance.of(seed) - 0.5) * w * 0.7, z = cloth.thick(), floor = -cloth.drop(), every = 46 + seed % 50, at = time % every, fall = Math.sqrt((h + floor < 0 ? -floor - h : 0.1) / 0.03);
      this.to = buffers.getBuffer(RenderType.entityTranslucent(SPILL));
      this.blob(x, floor + 0.014 + seed % 9 * 0.001, z, 0.42 + Chance.of(seed + 5) * 0.5, 0.34 + Chance.of(seed + 9) * 0.34, color, 200, seed, light);
      if (at > fall && at < fall + 14) {
         double r = 0.06 + (at - fall) * 0.035;
         this.blob(x, floor + 0.026, z, r, r, mix(color, 0xFFFFFF, 0.45), (int)(150 * (1 - (at - fall) / 14)), 0, light);
      }
      if (at <= fall) {
         double y = -h - at * at * 0.03;
         this.to = buffers.getBuffer(RenderType.entityCutoutNoCull(WEAVES[0]));
         this.box(x - 0.022, y - 0.07, z - 0.022, x + 0.022, y, z + 0.022, color, light);
      }
   }

   private static final class Chance {
      static double of(int n) {
         long h = n * 0x9E3779B97F4A7C15L;
         h = (h ^ h >>> 29) * 0xBF58476D1CE4E5B9L;
         return (h >>> 20 & 0xFFFFF) / (double)0x100000;
      }
   }

   private void blob(double x, double y, double z, double a, double b, int color, int alpha, double turn, int light) {
      double c = Math.cos(turn), s = Math.sin(turn);
      int[][] at = {{-1, -1}, {-1, 1}, {1, 1}, {1, -1}};
      for (int[] p : at) {
         this.point(x + (p[0] * a * c - p[1] * b * s), y, z + (p[0] * a * s + p[1] * b * c), color, 1.0, alpha, p[0] * 0.5 + 0.5, p[1] * 0.5 + 0.5, light);
      }
   }

   /** From beam to beam over one's head, bunched where it is tied. */
   private void swag(Chapter3Cloth cloth, float time, MultiBufferSource buffers) {
      double w = cloth.wide(), l = cloth.long_(), sag = cloth.drop();
      int seed = cloth.seed(), across = 10, along = 14, least = least(cloth), light = lit(cloth, cloth.getX(), cloth.getY() - sag - 0.6, cloth.getZ(), least);
      this.to = buffers.getBuffer(RenderType.entityCutoutNoCull(WEAVES[seed % WEAVES.length]));
      double[][][] p = new double[along + 1][across + 1][];
      for (int j = 0; j <= along; j++) {
         double t = j / (double)along, open = 0.42 + 0.58 * Math.pow(Math.sin(Math.PI * t), 0.55), belly = 4 * t * (1 - t);
         for (int i = 0; i <= across; i++) {
            double s = i / (double)across - 0.5, a = s * 17 + seed, fold = Math.sin(a) * (0.05 + 0.03 * (1 - belly));
            double y = -0.1 - sag * belly * (1 - 0.35 * 4 * s * s) + fold + Math.sin(time * 0.03 + t * 3 + seed) * 0.04 * belly;
            p[j][i] = new double[] {s * w * open, y, (t - 0.5) * l, 0.86 + 0.12 * Math.sin(a) + 0.08 * Math.cos(a) - 0.12 * (1 - belly)};
         }
      }
      for (int j = 0; j < along; j++) {
         int c = soaked(cloth, 0.5 + Math.abs(j / (double)along - 0.5)), d = soaked(cloth, 0.5 + Math.abs((j + 1) / (double)along - 0.5));
         for (int i = 0; i < across; i++) {
            double u0 = i / (double)across * w, u1 = (i + 1) / (double)across * w, v0 = j / (double)along * l, v1 = (j + 1) / (double)along * l;
            double[] q = p[j][i], r = p[j + 1][i], s = p[j + 1][i + 1], t = p[j][i + 1];
            this.point(q[0], q[1], q[2], c, q[3], 255, u0, v0, light);
            this.point(r[0], r[1], r[2], d, r[3], 255, u0, v1, light);
            this.point(s[0], s[1], s[2], d, s[3], 255, u1, v1, light);
            this.point(t[0], t[1], t[2], c, t[3], 255, u1, v0, light);
         }
      }
   }

   private void rope(Chapter3Cloth cloth, MultiBufferSource buffers) {
      this.to = buffers.getBuffer(RenderType.entityCutoutNoCull(WEAVES[0]));
      double w = cloth.wide(), sag = cloth.drop();
      int parts = Math.max(6, (int)w);
      for (int i = 0; i < parts; i++) {
         double a = i / (double)parts, b = (i + 1) / (double)parts, x0 = (a - 0.5) * w, x1 = (b - 0.5) * w, y0 = -4 * sag * a * (1 - a), y1 = -4 * sag * b * (1 - b), r = 0.028;
         int c = 0x8d7c64;
         for (int k = 0; k < 2; k++) {
            double oy = k == 0 ? r : 0, oz = k == 0 ? 0 : r;
            this.point(x0, y0 - oy, -oz, c, 0.9 - k * 0.15, 255, x0 * 4, 0, this.light);
            this.point(x1, y1 - oy, -oz, c, 0.9 - k * 0.15, 255, x1 * 4, 0, this.light);
            this.point(x1, y1 + oy, oz, c, 0.9 - k * 0.15, 255, x1 * 4, 0.2, this.light);
            this.point(x0, y0 + oy, oz, c, 0.9 - k * 0.15, 255, x0 * 4, 0.2, this.light);
         }
      }
   }

   // ---------------------------------------------------------------- vats

   private static boolean in(int a, int b, double r) {
      return Math.hypot(a, b) < r;
   }

   private void vat(Chapter3Cloth cloth, float time, MultiBufferSource buffers) {
      double inner = cloth.wide(), outer = cloth.long_(), rim = cloth.drop(), face = rim - (rim % 1.0 > 0.1 ? 0.22 : 0.24);
      int seed = cloth.seed(), color = soaked(cloth, 0.6), least = least(cloth), r = (int)Math.ceil(outer);
      int light = lit(cloth, cloth.getX(), cloth.getY() + rim + 0.2, cloth.getZ(), least), side = lit(cloth, cloth.getX(), cloth.getY() + rim + 0.2, cloth.getZ(), cloth.glow() > 0 ? 9 : 0);
      // the dye: slow swirls, deeper to the middle
      this.to = buffers.getBuffer(RenderType.entityTranslucent(DYE));
      double turn = time * 0.0016 + seed;
      for (int a = -r; a <= r; a++) {
         for (int b = -r; b <= r; b++) {
            if (!in(a, b, inner)) {
               continue;
            }
            for (int q = 0; q < 4; q++) {
               double x0 = a - 0.5 + q % 2 * 0.5, z0 = b - 0.5 + q / 2 * 0.5;
               for (int[] p : new int[][] {{0, 0}, {0, 1}, {1, 1}, {1, 0}}) {
                  double x = x0 + p[0] * 0.5, z = z0 + p[1] * 0.5, far = Math.hypot(x, z) / inner, twist = turn + 1.6 * (1 - Math.min(1, far));
                  double u = (x * Math.cos(twist) - z * Math.sin(twist)) * 0.3, v = (x * Math.sin(twist) + z * Math.cos(twist)) * 0.3;
                  this.point(x, face + 0.018 * Math.sin(time * 0.06 + x * 2.3 + z * 1.7), z, color, 0.8 + 0.3 * Math.min(1, far * far), 250, u, v, light);
               }
            }
         }
      }
      // two hoops round the staves
      this.to = buffers.getBuffer(RenderType.entityCutoutNoCull(IRON));
      int iron = mix(0x6a625c, 0x3d3936, cloth.glow() > 0 ? 1.0 : 0.0);
      for (double y : rim > 1.6 ? new double[] {0.28, 1.0, 1.66} : new double[] {0.2, Math.min(0.72, rim - 0.28)}) {
         for (int a = -r; a <= r; a++) {
            for (int b = -r; b <= r; b++) {
               if (!in(a, b, outer) || in(a, b, inner)) {
                  continue;
               }
               for (int k = 0; k < 4; k++) {
                  int dx = k == 0 ? 1 : k == 1 ? -1 : 0, dz = k == 2 ? 1 : k == 3 ? -1 : 0;
                  if (!in(a + dx, b + dz, outer)) {
                     double e = 0.045;
                     if (dx != 0) {
                        this.box(a + dx * 0.5 - e, y, b - 0.5 - e, a + dx * 0.5 + e, y + 0.13, b + 0.5 + e, iron, side);
                     } else {
                        this.box(a - 0.5 - e, y, b + dz * 0.5 - e, a + 0.5 + e, y + 0.13, b + dz * 0.5 + e, iron, side);
                     }
                  }
               }
            }
         }
      }
      // what ran over the rim, and a long ladle left standing in it
      this.to = buffers.getBuffer(RenderType.entityCutoutNoCull(WEAVES[0]));
      int runs = inner > 3 ? 7 : 3;
      for (int i = 0; i < runs; i++) {
         int k = (int)(Chance.of(seed + i * 7) * 4), dx = k == 0 ? 1 : k == 1 ? -1 : 0, dz = k == 2 ? 1 : k == 3 ? -1 : 0, out = (int)Math.round(outer - 0.45);
         double along = (Chance.of(seed + i * 11) - 0.5) * 2.2, long_ = rim * (0.25 + 0.6 * Chance.of(seed + i * 13)), wide = 0.05 + 0.07 * Chance.of(seed + i * 17), e = out + 0.5 + 0.012;
         if (dx != 0) {
            this.box(Math.min(dx * e, dx * (e - 0.16)), rim - long_, along - wide, Math.max(dx * e, dx * (e - 0.16)), rim + 0.012, along + wide, color, side);
         } else {
            this.box(along - wide, rim - long_, Math.min(dz * e, dz * (e - 0.16)), along + wide, rim + 0.012, Math.max(dz * e, dz * (e - 0.16)), color, side);
         }
      }
      if (seed % 3 != 0 || inner > 3) {
         PoseStack stack = new PoseStack();
         stack.last().pose().set(this.pose.pose());
         stack.last().normal().set(this.pose.normal());
         double a = Chance.of(seed + 3) * Math.PI * 2;
         stack.translate(Math.cos(a) * (inner - 0.25), face, Math.sin(a) * (inner - 0.25));
         stack.mulPose(Axis.YP.rotation((float)-a));
         stack.mulPose(Axis.ZP.rotationDegrees(-31.0F + (float)Math.sin(time * 0.05) * 1.2F));
         PoseStack.Pose old = this.pose;
         this.pose = stack.last();
         this.to = buffers.getBuffer(RenderType.entityCutoutNoCull(WOOD));
         double long_ = inner > 3 ? 2.3 : 1.7;
         this.box(-0.045, -0.7, -0.045, 0.045, long_, 0.045, 0xffffff, side);
         this.box(-0.17, -0.95, -0.17, 0.17, -0.7, 0.17, 0xe0d0c0, side);
         this.box(-0.07, long_, -0.07, 0.07, long_ + 0.1, 0.07, 0xc0a890, side);
         this.pose = old;
      }
   }

   private void box(double x0, double y0, double z0, double x1, double y1, double z1, int c, int light) {
      double w = x1 - x0, h = y1 - y0, d = z1 - z0;
      this.quad(x0, y1, z0, x0, y1, z1, x1, y1, z1, x1, y1, z0, w, d, c, 1.0, light);
      this.quad(x0, y0, z1, x0, y0, z0, x1, y0, z0, x1, y0, z1, w, d, c, 0.55, light);
      this.quad(x0, y1, z1, x0, y0, z1, x1, y0, z1, x1, y1, z1, w, h, c, 0.84, light);
      this.quad(x1, y1, z0, x1, y0, z0, x0, y0, z0, x0, y1, z0, w, h, c, 0.8, light);
      this.quad(x1, y1, z1, x1, y0, z1, x1, y0, z0, x1, y1, z0, d, h, c, 0.68, light);
      this.quad(x0, y1, z0, x0, y0, z0, x0, y0, z1, x0, y1, z1, d, h, c, 0.7, light);
   }

   private void quad(double ax, double ay, double az, double bx, double by, double bz, double cx, double cy, double cz, double dx, double dy, double dz, double u, double v, int c, double shade, int light) {
      this.point(ax, ay, az, c, shade, 255, 0, 0, light);
      this.point(bx, by, bz, c, shade, 255, 0, v, light);
      this.point(cx, cy, cz, c, shade, 255, u, v, light);
      this.point(dx, dy, dz, c, shade, 255, u, 0, light);
   }
}
