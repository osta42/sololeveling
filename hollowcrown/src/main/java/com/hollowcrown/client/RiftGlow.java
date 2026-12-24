package com.hollowcrown.client;

import com.hollowcrown.HollowCrown;
import com.hollowcrown.Terrain;
import com.hollowcrown.Waste;
import com.hollowcrown.WasteRifts;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import org.joml.Vector3f;

/**
 * The three rifts' tears (WasteRifts.TEARS), drawn as ribbons that turn to the eye along a bent line in space, so they
 * have a shape from every side. Only the game's own position-texture-colour shader and plain blending: a shader pack
 * swaps in its own version and nothing here depends on it. No depth is read, no extra pass is made.
 */
public final class RiftGlow {
   /** Seen whole to here, gone at SIGHT. */
   private static final double CLEAR = 200, SIGHT = 240, HUM = 30;
   private static final ResourceLocation SOFT = ResourceLocation.fromNamespaceAndPath(HollowCrown.MODID, "rift_soft"),
         VEIL = ResourceLocation.fromNamespaceAndPath(HollowCrown.MODID, "rift_veil");

   /** A tear with its foot in the world. */
   private record Place(WasteRifts.Tear tear, double x, double y, double z, AABB box) {
      Vec3 point(double along, double up, double out) {
         return new Vec3(this.x + along * this.tear.cos() - out * this.tear.sin(), this.y + up, this.z + along * this.tear.sin() + out * this.tear.cos());
      }
   }

   private static List<Place> places;
   private static boolean texturesMade;
   private static Hum hum;

   private RiftGlow() {
   }

   public static void init(IEventBus modBus) {
      NeoForge.EVENT_BUS.addListener(RiftGlow::onStage);
      NeoForge.EVENT_BUS.addListener(RiftGlow::onTick);
   }

   private static List<Place> places() {
      if (places == null) {
         List<Place> made = new ArrayList<>();
         for (WasteRifts.Tear t : WasteRifts.TEARS) {
            Waste.Site s = Waste.site(t.site());
            double y = Terrain.height(s.x(), s.z()) + 1;
            made.add(new Place(t, s.x() + 0.5, y, s.z() + 0.5, new AABB(s.x() - 12, y - 4, s.z() - 12, s.x() + 13, y + 26, s.z() + 13)));
         }
         places = List.copyOf(made);
      }
      return places;
   }

   // ---- drawing ----

   /** After the clouds, so a cloud behind a tear is not painted over it. */
   private static void onStage(RenderLevelStageEvent event) {
      Minecraft mc = Minecraft.getInstance();
      if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_WEATHER || mc.level == null || mc.level.dimension() != Level.OVERWORLD) {
         return;
      }
      Vec3 cam = event.getCamera().getPosition();
      double sight = Math.min(SIGHT, mc.options.getEffectiveRenderDistance() * 16.0);
      for (Place p : places()) {
         double d = Math.sqrt(cam.distanceToSqr(p.x, p.y + 9, p.z));
         if (d < sight && event.getFrustum().isVisible(p.box)) {
            // the air between hides it as it hides the land, storms included
            float start = RenderSystem.getShaderFogStart(), end = RenderSystem.getShaderFogEnd();
            float seen = 1 - smooth(sight * CLEAR / SIGHT, sight, d);
            if (end > start) {
               seen *= 1 - smooth(start, end, d);
            }
            if (seen > 0.01F) {
               draw(event, mc.level, p, cam, d, seen);
            }
         }
      }
   }

   private static float smooth(double from, double to, double v) {
      float t = Mth.clamp((float) ((v - from) / (to - from)), 0, 1);
      return t * t * (3 - 2 * t);
   }

   /** Takes one tear's layers in order: which picture, light added or plain, and the shapes. */
   interface Sink {
      void layer(boolean veil, boolean additive, Consumer<VertexConsumer> shapes);
   }

   private static void draw(RenderLevelStageEvent event, ClientLevel level, Place p, Vec3 cam, double d, float seen) {
      if (!texturesMade) {
         makeTextures();
      }
      float partial = event.getPartialTick().getGameTimeDeltaPartialTick(false);
      float time = (level.getGameTime() % 240000L + partial) / 20.0F;
      float night = 1 - Mth.clamp((level.getSkyDarken(partial) - 0.2F) / 0.8F, 0, 1);
      Matrix4fStack stack = RenderSystem.getModelViewStack();
      stack.pushMatrix();
      stack.set(new Matrix4f(event.getModelViewMatrix()));
      RenderSystem.applyModelViewMatrix();
      RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
      RenderSystem.setShaderColor(1, 1, 1, 1);
      RenderSystem.enableDepthTest();
      RenderSystem.enableBlend();
      RenderSystem.disableCull();
      RenderSystem.depthMask(false);
      layers(p, cam, d, seen, time, night, (veil, additive, shapes) -> {
         RenderSystem.setShaderTexture(0, veil ? VEIL : SOFT);
         if (additive) {
            RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);
         } else {
            RenderSystem.defaultBlendFunc();
         }
         BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
         shapes.accept(buffer);
         MeshData mesh = buffer.build();
         if (mesh != null) {
            BufferUploader.drawWithShader(mesh);
         }
      });
      RenderSystem.defaultBlendFunc();
      RenderSystem.disableBlend();
      RenderSystem.enableCull();
      RenderSystem.depthMask(true);
      stack.popMatrix();
      RenderSystem.applyModelViewMatrix();
   }

   private static void layers(Place p, Vec3 cam, double d, float seen, float time, float night, Sink sink) {
      List<Ribbon> ribbons = new ArrayList<>();
      WasteRifts.Strand[] strands = p.tear.strands();
      for (int i = 0; i < strands.length; i++) {
         ribbons.add(new Ribbon(p, strands[i], cam, d > 110 ? 28 : i == 0 ? 72 : 30, time, i));
      }
      float[] glow = rgb(p.tear.glow()), rim = rgb(p.tear.rim()), deep = rgb(p.tear.deep());
      float breath = 0.9F + 0.1F * Mth.sin(time * 0.7F), far = (float) Math.max(1, d / 70);
      // the air round it: a dark bruise that shows by day, then its light, stronger at night
      sink.layer(false, false, b -> ribbons.forEach(r -> r.band(b, 1.25F, 1.3F, mix(deep, glow, 0.45F), 0.5F * seen * (1 - 0.6F * night))));
      sink.layer(false, true, b -> ribbons.forEach(r -> {
         r.band(b, 1.3F, 5.5F, glow, (0.12F + 0.22F * night) * seen * breath);
         r.band(b, 1.15F, 1.9F, glow, (0.22F + 0.26F * night) * seen * breath);
      }));
      // the opening: near black, with slow light drifting far behind it
      sink.layer(false, false, b -> ribbons.forEach(r -> r.fill(b, deep, 0.97F * seen, 0, 0, 0, true)));
      sink.layer(true, true, b -> ribbons.forEach(r -> {
         r.fill(b, glow, 0.7F * seen, 0.085F, 0.020F * time, 0.55F, false);
         r.fill(b, rim, 0.42F * seen, 0.17F, -0.034F * time, 0.25F, false);
      }));
      // the torn edge
      sink.layer(false, false, b -> ribbons.forEach(r -> r.rim(b, 0.17F * far, rim, 0.95F * seen, time)));
      sink.layer(false, true, b -> ribbons.forEach(r -> r.rim(b, 0.62F * far, glow, (0.40F + 0.30F * night) * seen, time)));
   }

   private static float[] rgb(int c) {
      return new float[] {(c >> 16 & 255) / 255F, (c >> 8 & 255) / 255F, (c & 255) / 255F};
   }

   private static float[] mix(float[] a, float[] b, float t) {
      return new float[] {Mth.lerp(t, a[0], b[0]), Mth.lerp(t, a[1], b[1]), Mth.lerp(t, a[2], b[2])};
   }

   /** One strand this frame: its line seen from the camera, the direction across it, and how far each edge is torn open. */
   private static final class Ribbon {
      final int n;
      final float[] x, y, z, sx, sy, sz, left, right, taper;
      final float viewU, viewV;
      /** How far its light reaches: a splinter's less than the main strand's. */
      final float air;

      Ribbon(Place p, WasteRifts.Strand strand, Vec3 cam, int n, float time, int index) {
         this.n = n;
         this.air = index == 0 ? 1 : 0.32F;
         this.x = new float[n + 1];
         this.y = new float[n + 1];
         this.z = new float[n + 1];
         this.sx = new float[n + 1];
         this.sy = new float[n + 1];
         this.sz = new float[n + 1];
         this.left = new float[n + 1];
         this.right = new float[n + 1];
         this.taper = new float[n + 1];
         int salt = 7400 + index * 10 + WasteRifts.TEARS.indexOf(p.tear) * 100;
         for (int i = 0; i <= n; i++) {
            double t = (double) i / n, s = t * n / 4.0 * 72 / n;
            double[] q = WasteRifts.at(strand, t);
            double up = q[1];
            // it hangs in the air like cloth in deep water
            double sway = 0.22 * Math.sin(up * 0.35 + time * 0.23 + index * 2), kink = 0.34 * WasteRifts.rough(s / 1.3, index * 7.7, salt) * Math.min(1, q[3] * 2);
            Vec3 at = p.point(q[0] + sway + kink, up, q[2] + 0.5 * sway);
            this.x[i] = (float) (at.x - cam.x);
            this.y[i] = (float) (at.y - cam.y);
            this.z[i] = (float) (at.z - cam.z);
            double open = q[3] * (0.94 + 0.06 * Math.sin(time * 0.6 + up * 0.5)), torn = Math.min(open, 1.2);
            this.taper[i] = (float) Math.min(1, 5 * Math.min(t, 1 - t));
            this.left[i] = (float) (open + torn * (0.34 * WasteRifts.rough(s / 0.8, time * 0.05, salt + 1) + 0.2 * WasteRifts.rough(s / 0.27, time * 0.11, salt + 2)));
            this.right[i] = (float) (open + torn * (0.34 * WasteRifts.rough(s / 0.8, time * 0.05, salt + 3) + 0.2 * WasteRifts.rough(s / 0.27, time * 0.11, salt + 4)));
         }
         // seen from its side the tear is narrower, never gone
         Vector3f view = new Vector3f(this.x[n / 2], 0, this.z[n / 2]);
         float len = Math.max(0.01F, view.length());
         float across = (float) Math.abs(-view.x * p.tear.sin() + view.z * p.tear.cos()) / len, narrow = 0.42F + 0.58F * across;
         for (int i = 0; i <= n; i++) {
            // across the smooth line, not its small kinks: else the soft light breaks into spikes
            double t = (double) i / n, reach = 0.16;
            double[] a = WasteRifts.at(strand, Math.max(0, t - reach)), c = WasteRifts.at(strand, Math.min(1, t + reach));
            Vec3 along = p.point(c[0], c[1], c[2]).subtract(p.point(a[0], a[1], a[2]));
            Vector3f side = along.toVector3f().cross(this.x[i], this.y[i], this.z[i]);
            if (side.lengthSquared() < 1.0E-6F) {
               side.set(1, 0, 0);
            }
            side.normalize();
            this.sx[i] = side.x;
            this.sy[i] = side.y;
            this.sz[i] = side.z;
            this.left[i] *= narrow;
            this.right[i] *= narrow;
         }
         // the picture behind the opening shifts against the edge as the eye moves: it seems to lie far within
         this.viewU = (float) ((view.x * p.tear.cos() + view.z * p.tear.sin()) / len);
         this.viewV = this.y[n / 2] / len;
      }

      private void vertex(VertexConsumer b, int i, float off, float u, float v, float[] c, float alpha) {
         b.addVertex(this.x[i] + this.sx[i] * off, this.y[i] + this.sy[i] * off, this.z[i] + this.sz[i] * off).setUv(u, v)
               .setColor(c[0], c[1], c[2], Mth.clamp(alpha, 0, 1));
      }

      /** A soft band round the whole strand. */
      void band(VertexConsumer b, float times, float more, float[] c, float alpha) {
         for (int i = 0; i < this.n; i++) {
            int j = i + 1;
            float a0 = alpha * this.taper[i], a1 = alpha * this.taper[j], m0 = more * this.air * this.taper[i], m1 = more * this.air * this.taper[j];
            this.vertex(b, i, -this.left[i] * times - m0, 0, 0.5F, c, a0);
            this.vertex(b, i, this.right[i] * times + m0, 1, 0.5F, c, a0);
            this.vertex(b, j, this.right[j] * times + m1, 1, 0.5F, c, a1);
            this.vertex(b, j, -this.left[j] * times - m1, 0, 0.5F, c, a1);
         }
      }

      /** The opening itself. Plain: one flat colour, read from the soft hump.s middle. */
      void fill(VertexConsumer b, float[] c, float alpha, float scale, float drift, float depth, boolean plain) {
         for (int i = 0; i < this.n; i++) {
            int[] row = {i, i, i + 1, i + 1};
            float[] off = {-this.left[i], this.right[i], this.right[i + 1], -this.left[i + 1]};
            for (int k = 0; k < 4; k++) {
               float u = plain ? 0.5F : scale * off[k] + depth * this.viewU + drift * 0.6F;
               float v = plain ? 0.5F : scale * (this.y[row[k]] - this.y[0]) + depth * this.viewV + drift;
               this.vertex(b, row[k], off[k], u, v, c, alpha);
            }
         }
      }

      /** A soft line along both edges, brighter in slow runs. */
      void rim(VertexConsumer b, float wide, float[] c, float alpha, float time) {
         for (int side = -1; side <= 1; side += 2) {
            for (int i = 0; i < this.n; i++) {
               int j = i + 1;
               float e0 = side < 0 ? -this.left[i] : this.right[i], e1 = side < 0 ? -this.left[j] : this.right[j];
               float w0 = wide * (0.35F + 0.65F * this.taper[i]), w1 = wide * (0.35F + 0.65F * this.taper[j]);
               float a0 = alpha * this.run(i, side, time), a1 = alpha * this.run(j, side, time);
               this.vertex(b, i, e0 - w0, 0, 0.5F, c, a0);
               this.vertex(b, i, e0 + w0, 1, 0.5F, c, a0);
               this.vertex(b, j, e1 + w1, 1, 0.5F, c, a1);
               this.vertex(b, j, e1 - w1, 0, 0.5F, c, a1);
            }
         }
      }

      private float run(int i, int side, float time) {
         return 0.72F + 0.28F * Mth.sin(22F * i / this.n + side * 1.7F - time * 1.1F);
      }
   }

   /** SOFT: a gentle hump across. VEIL: tiling drifts of light with far sparks. */
   private static void makeTextures() {
      texturesMade = true;
      NativeImage soft = new NativeImage(64, 4, false);
      for (int x = 0; x < 64; x++) {
         for (int y = 0; y < 4; y++) {
            soft.setPixelRGBA(x, y, (int) (255 * soft((x + 0.5) / 64)) << 24 | 0xFFFFFF);
         }
      }
      NativeImage veil = new NativeImage(128, 128, false);
      for (int x = 0; x < 128; x++) {
         for (int y = 0; y < 128; y++) {
            veil.setPixelRGBA(x, y, (int) (255 * veil(x, y)) << 24 | 0xFFFFFF);
         }
      }
      register(SOFT, soft);
      register(VEIL, veil);
   }

   private static double soft(double u) {
      double q = Math.abs(2 * u - 1);
      return Math.pow(1 - q, 2) * (1 + 2 * q) * (1 - 0.35 * q);
   }

   private static double veil(int x, int y) {
      if (((x * 73856093 ^ y * 19349663) >>> 3) % 211 == 0) {
         return 0.95; // far sparks
      }
      double sum = 0, weight = 0;
      for (int o = 0, cells = 4; o < 4; o++, cells *= 2) {
         double w = 1.0 / (1 << o);
         sum += w * tiled(x * cells / 128.0, y * cells / 128.0, cells, 7450 + o);
         weight += w;
      }
      return Math.pow(1 - Math.abs(2 * sum / weight - 1), 7) * 0.9;
   }

   private static void register(ResourceLocation id, NativeImage image) {
      DynamicTexture texture = new DynamicTexture(image);
      Minecraft.getInstance().getTextureManager().register(id, texture);
      texture.setFilter(true, false);
   }

   /** Value noise, 0 to 1, that repeats after `cells`. */
   private static double tiled(double x, double y, int cells, int salt) {
      int x0 = (int) x, y0 = (int) y;
      double fx = x - x0, fy = y - y0;
      fx = fx * fx * (3 - 2 * fx);
      fy = fy * fy * (3 - 2 * fy);
      return Mth.lerp(fy, Mth.lerp(fx, cell(x0, y0, cells, salt), cell(x0 + 1, y0, cells, salt)),
            Mth.lerp(fx, cell(x0, y0 + 1, cells, salt), cell(x0 + 1, y0 + 1, cells, salt)));
   }

   private static double cell(int x, int y, int cells, int salt) {
      RandomSource r = RandomSource.create((x % cells) * 341873128712L + (y % cells) * 132897987541L + salt * 42317861L);
      r.nextFloat();
      return r.nextFloat();
   }

   // ---- near it: motes and a hum ----

   private static void onTick(ClientTickEvent.Post event) {
      Minecraft mc = Minecraft.getInstance();
      LocalPlayer player = mc.player;
      if (player == null || mc.level == null || mc.isPaused() || mc.level.dimension() != Level.OVERWORLD) {
         return;
      }
      for (Place p : places()) {
         double d = Math.sqrt(player.distanceToSqr(p.x, p.y + 6, p.z));
         if (d < HUM && (hum == null || hum.isStopped())) {
            hum = new Hum(p);
            mc.getSoundManager().play(hum);
         }
         if (d < 64) {
            motes(mc.level, p);
         }
      }
   }

   private static void motes(ClientLevel level, Place p) {
      RandomSource r = level.random;
      if (r.nextInt(3) == 0) {
         // dust off the burnt ground, drawn in
         double a = r.nextDouble() * Math.PI * 2, out = 3 + 9 * r.nextDouble();
         level.addParticle(ParticleTypes.WHITE_ASH, p.x + out * Math.cos(a), p.y + 1 + 9 * r.nextDouble(), p.z + out * Math.sin(a),
               -0.04 * Math.cos(a), 0.05, -0.04 * Math.sin(a));
      }
      if (r.nextInt(4) == 0) {
         // sparks off the torn edge
         WasteRifts.Strand[] strands = p.tear.strands();
         double[] q = WasteRifts.at(strands[r.nextInt(3) == 0 ? r.nextInt(strands.length) : 0], r.nextDouble());
         Vec3 at = p.point(q[0] + (r.nextBoolean() ? 1 : -1) * q[3], q[1], q[2] + 0.6 * (r.nextDouble() - 0.5));
         float[] c = rgb(p.tear.glow());
         level.addParticle(new DustParticleOptions(new Vector3f(c[0], c[1], c[2]), 0.7F), at.x, at.y, at.z, 0, 0, 0);
      }
   }

   /** A low steady hum that follows the distance; stops when the hunter leaves. */
   private static final class Hum extends AbstractTickableSoundInstance {
      Hum(Place place) {
         super(SoundEvents.BEACON_AMBIENT, SoundSource.AMBIENT, SoundInstance.createUnseededRandom());
         this.x = place.x;
         this.y = place.y + 6;
         this.z = place.z;
         this.looping = true;
         this.delay = 0;
         this.pitch = 0.5F;
         this.volume = 0.01F;
         this.attenuation = SoundInstance.Attenuation.NONE; // tick() makes the volume follow the distance
      }

      @Override
      public void tick() {
         Minecraft mc = Minecraft.getInstance();
         double d = mc.player == null || mc.level == null || mc.level.dimension() != Level.OVERWORLD ? HUM * 2 : Math.sqrt(mc.player.distanceToSqr(this.x, this.y, this.z));
         if (d > HUM + 6) {
            this.stop();
            return;
         }
         this.volume += (0.55F * (1 - smooth(6, HUM, d)) + 0.01F - this.volume) * 0.08F;
         this.pitch = 0.5F + 0.02F * Mth.sin(mc.level.getGameTime() * 0.03F);
      }
   }
}
