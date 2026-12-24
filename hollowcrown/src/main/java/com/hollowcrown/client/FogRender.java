package com.hollowcrown.client;

import com.hollowcrown.FogWall;
import com.hollowcrown.HollowCrown;
import com.hollowcrown.Region;
import com.hollowcrown.Terrain;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.io.IOException;
import java.util.Arrays;
import java.util.Comparator;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;
import org.lwjgl.opengl.GL30;

/**
 * How the fog wall is drawn, without a shader pack (references and reasons: docs/HOLLOW_CROWN_FOG.md).
 * <ul>
 * <li>From outside and inside: five nested sheets round the ring, each the same drifting cloud picture at its own
 * size and speed, with a dark foot, rounded lobes along the top and edges that wear away instead of fading.</li>
 * <li>It shows only as far as the land is drawn, and dissolves towards that limit.</li>
 * <li>At the foot: two low sheets of mist creeping over the ground.</li>
 * <li>Within: the game's own fog is pulled in to a few blocks and the sky is covered; the sheets ahead and behind
 * still show as thicker drifts.</li>
 * <li>For a hunter the fog has lifted for, all of it rises and thins away over a few seconds and stays gone.</li>
 * </ul>
 * Cost: a few thousand flat quads a frame, built on the processor; nothing is drawn far from the ring.
 */
public final class FogRender {
   private static final ResourceLocation NOISE = ResourceLocation.fromNamespaceAndPath(HollowCrown.MODID, "fog_noise");
   private static final int SEGMENTS = 768;
   private static final double STEP = Math.PI * 2.0 / SEGMENTS;
   private static final float[] COS = new float[SEGMENTS], SIN = new float[SEGMENTS];
   /** The y the wall's heights are measured from: a little under the Greywaste's edge. */
   private static final float BASE = Terrain.EDGE_Y - 12;
   /**
    * The wall shows only as far as the land does (the owner's choice, 2026-12-17; a wall drawn to the horizon read as a
    * drum floating in the sky). This frame: where it has dissolved completely, and where that begins.
    */
   private static double gone = 192.0, thins = 120.0;
   /** Within this distance the sheets are drawn in full detail and the ground mist is drawn at all. */
   private static final double DETAIL = 800.0, MIST = 420.0;
   private static final int LIFT_TICKS = 180;
   private static final float[] FOOT = {0.37F, 0.40F, 0.46F}, BODY = {0.74F, 0.77F, 0.81F}, RIM = {0.96F, 0.97F, 0.98F};

   /** One sheet: its radius, height above BASE, how solid its body is, the size of one repeat of the cloud picture, and its drift. */
   private record Shell(double radius, float height, float solid, float opacity, float tile, float driftU, float driftV, float phase) {
   }

   private static final Shell[] SHELLS = {
         new Shell(FogWall.INNER + 2, 178, 0.80F, 0.92F, 236, 0.0021F, -0.0007F, 1.3F),
         new Shell(FogWall.INNER + 11, 216, 0.93F, 0.96F, 172, -0.0016F, -0.0011F, 4.1F),
         new Shell(Region.FOG_WALL, 252, 1.00F, 1.00F, 204, 0.0009F, -0.0015F, 2.6F),
         new Shell(FogWall.OUTER - 11, 216, 0.93F, 0.96F, 150, -0.0024F, -0.0009F, 5.9F),
         new Shell(FogWall.OUTER - 2, 178, 0.80F, 0.92F, 262, 0.0018F, -0.0012F, 0.4F)};
   private static final int ROWS = 6;
   private static final float[] ROW_EDGE = {1.0F, 1.0F, 1.0F, 1.0F, 0.60F, 0.0F};
   private static final float[][] ROW_COLOUR = {FOOT, FOOT, BODY, BODY, RIM, RIM};
   /** Ground mist: blocks out from the wall's face, and how solid the mist is at each. */
   private static final float[] MIST_OUT = {-3, 7, 17, 28, 40}, MIST_EDGE = {0.78F, 0.64F, 0.48F, 0.27F, 0.0F};

   private static ShaderInstance shader;
   private static boolean textureMade;
   /** 0 = the wall stands, 1 = it has lifted for this player. */
   private static float lift, liftBefore;
   private static java.util.UUID liftOwner;
   /** How deep in the fog the camera is this frame, 0 to 1; set while drawing, read by the fog events. */
   private static float within;
   private static final float[] GROUND = new float[SEGMENTS * 16];
   private static final long[] GROUND_AT = new long[SEGMENTS * 16];

   static {
      for (int i = 0; i < SEGMENTS; i++) {
         COS[i] = (float) Math.cos(i * STEP);
         SIN[i] = (float) Math.sin(i * STEP);
      }
      Arrays.fill(GROUND_AT, Long.MIN_VALUE);
   }

   private FogRender() {
   }

   public static void init(IEventBus modBus) {
      modBus.addListener(FogRender::shaders);
      NeoForge.EVENT_BUS.addListener(FogRender::onTick);
      NeoForge.EVENT_BUS.addListener(FogRender::onStage);
      NeoForge.EVENT_BUS.addListener(FogRender::onFog);
      NeoForge.EVENT_BUS.addListener(FogRender::onFogColour);
   }

   private static void shaders(RegisterShadersEvent event) {
      try {
         event.registerShader(new ShaderInstance(event.getResourceProvider(), ResourceLocation.fromNamespaceAndPath(HollowCrown.MODID, "fog_wall"),
               DefaultVertexFormat.POSITION_TEX_COLOR), made -> shader = made);
      } catch (IOException e) {
         throw new IllegalStateException("Hollow Crown: the fog wall's shader did not load", e);
      }
   }

   private static void onTick(ClientTickEvent.Post event) {
      Minecraft mc = Minecraft.getInstance();
      if (mc.player == null) {
         liftOwner = null;
         return;
      }
      boolean lifted = FogWall.lifted(mc.player);
      if (!mc.player.getUUID().equals(liftOwner) || mc.player.tickCount < 40) {
         // a world just joined: no show, the fog is simply there or not
         liftOwner = mc.player.getUUID();
         lift = liftBefore = lifted ? 1.0F : 0.0F;
         return;
      }
      liftBefore = lift;
      lift = Mth.clamp(lift + (lifted ? 1.0F : -1.0F) / LIFT_TICKS, 0.0F, 1.0F);
   }

   /** How much of the wall this player sees, 0 to 1. */
   private static float strength(float partial) {
      float l = Mth.lerp(partial, liftBefore, lift);
      return 1.0F - l * l * (3.0F - 2.0F * l);
   }

   private static float smooth(double from, double to, double value) {
      float t = Mth.clamp((float) ((value - from) / (to - from)), 0.0F, 1.0F);
      return t * t * (3.0F - 2.0F * t);
   }

   /** How deep in the fog a camera at this place is: 0 outside, 1 well within. */
   private static float withinAt(Vec3 cam, float strength) {
      double r = Math.sqrt(cam.x * cam.x + cam.z * cam.z);
      float radial = Math.min(smooth(FogWall.OUTER + 12, FogWall.OUTER - 3, r), smooth(FogWall.INNER - 12, FogWall.INNER + 3, r));
      float top = BASE + 200.0F;
      return radial * (1.0F - smooth(top - 40, top + 5, cam.y)) * strength;
   }

   private static void onFog(ViewportEvent.RenderFog event) {
      float w = within;
      if (w <= 0.001F || !overworld()) {
         return;
      }
      // thickening is even to the eye when the distance shrinks by a steady ratio, not a steady amount
      float far = (float) Math.exp(Mth.lerp(w, (float) Math.log(Math.max(event.getFarPlaneDistance(), 16.0F)), (float) Math.log(FogInside.sight((float) event.getPartialTick()))));
      event.setFarPlaneDistance(far);
      event.setNearPlaneDistance(Math.min(Mth.lerp(w, event.getNearPlaneDistance(), 0.0F), far * 0.3F));
      event.setCanceled(true);
   }

   private static void onFogColour(ViewportEvent.ComputeFogColor event) {
      Minecraft mc = Minecraft.getInstance();
      if (mc.level == null || !overworld()) {
         within = 0.0F;
         return;
      }
      // this event comes first in a frame, so the depth is worked out here for the rest of it
      float partial = (float) event.getPartialTick();
      float w = within = withinAt(event.getCamera().getPosition(), strength(partial));
      if (w <= 0.001F) {
         return;
      }
      float[] lit = lit(mc.level, partial, BODY);
      event.setRed(Mth.lerp(w, event.getRed(), lit[0]));
      event.setGreen(Mth.lerp(w, event.getGreen(), lit[1]));
      event.setBlue(Mth.lerp(w, event.getBlue(), lit[2]));
   }

   private static boolean overworld() {
      ClientLevel level = Minecraft.getInstance().level;
      return level != null && level.dimension() == Level.OVERWORLD;
   }

   /** 0 at deep night, 1 in full day. */
   private static float daylight(ClientLevel level, float partial) {
      return Mth.clamp((level.getSkyDarken(partial) - 0.2F) / 0.8F, 0.0F, 1.0F);
   }

   /** A fog colour as the hour lights it: dim and a little blue at night. */
   private static float[] lit(ClientLevel level, float partial, float[] colour) {
      float day = daylight(level, partial), bright = 0.15F + 0.85F * day;
      return new float[]{colour[0] * bright * Mth.lerp(day, 0.72F, 1.0F), colour[1] * bright * Mth.lerp(day, 0.84F, 1.0F), colour[2] * bright};
   }

   /** What one frame's drawing needs to know. */
   private record Frame(ClientLevel level, double camX, double camY, double camZ, double camR, float time, float reach, float[] haze, float bright,
         float nightR, float nightG, float rise, float strength, long tick) {
   }

   private static void onStage(RenderLevelStageEvent event) {
      Minecraft mc = Minecraft.getInstance();
      boolean sky = event.getStage() == RenderLevelStageEvent.Stage.AFTER_SKY;
      if (!sky && event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || shader == null || mc.level == null || !overworld()) {
         return;
      }
      float partial = event.getPartialTick().getGameTimeDeltaPartialTick(false);
      float strength = strength(partial);
      if (strength <= 0.002F) {
         return;
      }
      Vec3 cam = event.getCamera().getPosition();
      double camR = Math.sqrt(cam.x * cam.x + cam.z * cam.z);
      double land = mc.options.getEffectiveRenderDistance() * 16.0;
      gone = land;
      thins = land * 0.75;
      if (camR > FogWall.OUTER + gone || camR < FogWall.INNER - gone) {
         return;
      }
      Matrix4fStack stack = RenderSystem.getModelViewStack();
      stack.pushMatrix();
      stack.set(new Matrix4f(event.getModelViewMatrix()));
      RenderSystem.applyModelViewMatrix();
      RenderSystem.enableBlend();
      RenderSystem.defaultBlendFunc();
      RenderSystem.depthMask(false);
      RenderSystem.disableCull();
      if (sky) {
         cover(mc.level, partial, withinAt(cam, strength));
         FogInside.draw(event, partial, withinAt(cam, strength), strength);
      } else {
         float day = daylight(mc.level, partial);
         float[] fog = RenderSystem.getShaderFogColor();
         float l = 1.0F - strength;
         Frame frame = new Frame(mc.level, cam.x, cam.y, cam.z, camR, (mc.level.getGameTime() % 240000L + partial) / 20.0F,
               mc.gameRenderer.getDepthFar() * 0.9F, new float[]{fog[0], fog[1], fog[2]}, 0.15F + 0.85F * day, Mth.lerp(day, 0.72F, 1.0F),
               Mth.lerp(day, 0.84F, 1.0F), l * l * 170.0F, strength, mc.level.getGameTime());
         walls(frame, 0.05F + 0.22F * (1.0F - day));
      }
      RenderSystem.depthMask(true);
      RenderSystem.enableCull();
      RenderSystem.enableDepthTest();
      RenderSystem.disableBlend();
      stack.popMatrix();
      RenderSystem.applyModelViewMatrix();
   }

   /** Within the fog the sky, sun and stars are covered: a box of fog colour round the camera, drawn before the land. */
   private static void cover(ClientLevel level, float partial, float w) {
      if (w <= 0.001F) {
         return;
      }
      float[] c = lit(level, partial, BODY);
      RenderSystem.disableDepthTest();
      RenderSystem.setShader(GameRenderer::getPositionColorShader);
      BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
      float s = 40.0F;
      float[][] corners = {{-s, -s, -s}, {s, -s, -s}, {s, s, -s}, {-s, s, -s}, {-s, -s, s}, {s, -s, s}, {s, s, s}, {-s, s, s}};
      int[][] faces = {{0, 1, 2, 3}, {5, 4, 7, 6}, {4, 0, 3, 7}, {1, 5, 6, 2}, {3, 2, 6, 7}, {4, 5, 1, 0}};
      for (int[] face : faces) {
         for (int corner : face) {
            buffer.addVertex(corners[corner][0], corners[corner][1], corners[corner][2]).setColor(c[0], c[1], c[2], w);
         }
      }
      BufferUploader.drawWithShader(buffer.buildOrThrow());
   }

   private static void walls(Frame f, float glow) {
      if (!textureMade) {
         makeTexture();
      }
      // how far round the ring to draw, either way from the point nearest the camera
      double ring = Region.FOG_WALL, seen = gone + 40;
      double span;
      if (f.camR < 1.0) {
         return;
      }
      double cos = (f.camR * f.camR + ring * ring - seen * seen) / (2.0 * f.camR * ring);
      if (cos >= 1.0) {
         return;
      }
      span = cos <= -1.0 ? Math.PI : Math.acos(cos);
      if (f.camR > FogWall.OUTER + 60) {
         // from outside only the near face shows: stop where the ring turns away
         span = Math.min(span, Math.acos(ring / f.camR) + 0.04);
      }
      int centre = (int) Math.round(Math.atan2(f.camZ, f.camX) / STEP), reach = Math.min(SEGMENTS / 2, (int) Math.ceil(span / STEP));

      RenderSystem.enableDepthTest();
      RenderSystem.setShader(() -> shader);
      RenderSystem.setShaderTexture(0, NOISE);
      shader.safeGetUniform("FogTime").set(f.time);
      shader.safeGetUniform("Glow").set(glow);
      shader.safeGetUniform("Cut").set(0.004F);

      boolean inside = f.camR < Region.FOG_WALL;
      // the mist on the far side of the wall first, the sheets from the farthest to the nearest, then the mist on this side
      mist(f, centre, !inside);
      Shell[] order = SHELLS.clone();
      Arrays.sort(order, Comparator.comparingDouble((Shell s) -> -Math.abs(s.radius - f.camR)));
      if (f.camY > BASE + f.rise + 150) {
         lid(f, centre, reach);
      }
      for (Shell shell : order) {
         sheet(f, shell, centre, reach);
      }
      mist(f, centre, inside);
      hideFarClouds(f, order, centre, reach);
   }

   /**
    * The game draws its clouds after this, and far clouds are painted the colour of the sky: in front of the wall they
    * would show as holes in it. So the wall is drawn once more, unseen, into the depth picture, pulled nearer than any
    * cloud that has faded; clouds near the camera still pass in front of the wall as they should.
    */
   private static void hideFarClouds(Frame f, Shell[] order, int centre, int reach) {
      float near = Minecraft.getInstance().options.getEffectiveRenderDistance() * 16 * 0.55F;
      Frame pulled = new Frame(f.level, f.camX, f.camY, f.camZ, f.camR, f.time, Math.min(f.reach, near), f.haze, f.bright, f.nightR, f.nightG, f.rise, f.strength, f.tick);
      RenderSystem.colorMask(false, false, false, false);
      RenderSystem.depthMask(true);
      shader.safeGetUniform("Cut").set(0.5F);
      if (f.camY > BASE + f.rise + 150) {
         lid(pulled, centre, reach);
      }
      for (Shell shell : order) {
         sheet(pulled, shell, centre, reach);
      }
      shader.safeGetUniform("Cut").set(0.004F);
      RenderSystem.depthMask(false);
      RenderSystem.colorMask(true, true, true, true);
   }

   /** One column of a sheet: its points from the ground to the top, placed and coloured. */
   private static final class Column {
      final float[] x = new float[ROWS], y = new float[ROWS], z = new float[ROWS], r = new float[ROWS], g = new float[ROWS], b = new float[ROWS],
            edge = new float[ROWS], v = new float[ROWS];
      float u;
      double distance;
   }

   /** The top's outline: rounded lobes with clefts between them, slowly changing. 0 to 1. */
   private static float lobes(int index, Shell shell, float time) {
      double a = Math.floorMod(index, SEGMENTS) * STEP;
      double wide = 1.0 - Math.abs(Math.sin(31 * a + shell.phase + time * 0.0040));
      double narrow = 1.0 - Math.abs(Math.sin(83 * a + shell.phase * 2.3 - time * 0.0065));
      return (float) (0.52 * wide + 0.30 * narrow + 0.18 * (0.5 + 0.5 * Math.sin(190 * a + shell.phase * 5.0)));
   }

   /** Places a point for drawing: beyond the game's reach it is pulled nearer along the line of sight. Sets colour for the distance. */
   private static void place(Frame f, Column c, int row, double dx, double dy, double dz, float[] colour, float edge) {
      double d = Math.sqrt(dx * dx + dy * dy + dz * dz), scale = d > f.reach ? f.reach / d : 1.0;
      c.x[row] = (float) (dx * scale);
      c.y[row] = (float) (dy * scale);
      c.z[row] = (float) (dz * scale);
      // far away the wall takes on the colour of the air in front of it
      float haze = smooth(gone * 0.3, gone, d) * 0.8F;
      c.r[row] = Mth.lerp(haze, colour[0] * f.bright * f.nightR, f.haze[0]);
      c.g[row] = Mth.lerp(haze, colour[1] * f.bright * f.nightG, f.haze[1]);
      c.b[row] = Mth.lerp(haze, colour[2] * f.bright, f.haze[2]);
      // seen from within, the sheets are only slightly thicker drifts in the same grey as the air
      float merged = within * 0.9F;
      c.r[row] = Mth.lerp(merged, c.r[row], BODY[0] * f.bright * f.nightR);
      c.g[row] = Mth.lerp(merged, c.g[row], BODY[1] * f.bright * f.nightG);
      c.b[row] = Mth.lerp(merged, c.b[row], BODY[2] * f.bright);
      c.edge[row] = edge * (1.0F - smooth(thins, gone, Math.sqrt(dx * dx + dz * dz)));
   }

   private static void column(Frame f, Shell shell, int index, Column c, int repeats) {
      int m = Math.floorMod(index, SEGMENTS);
      double dx = shell.radius * COS[m] - f.camX, dz = shell.radius * SIN[m] - f.camZ;
      float h = shell.height * (0.78F + 0.22F * lobes(index, shell, f.time)), base = BASE + f.rise;
      c.distance = Math.sqrt(dx * dx + dz * dz);
      c.u = (float) index / SEGMENTS * repeats;
      float[] ys = {BASE - 420, base + 6, base + 52, base + 0.62F * h, base + 0.85F * h, base + h};
      for (int row = 0; row < ROWS; row++) {
         // as the wall lifts, its foot wears away from below
         float worn = row < 2 ? f.strength * f.strength * f.strength : row == 2 ? f.strength * (float) Math.sqrt(f.strength) : 1.0F;
         place(f, c, row, dx, ys[row] - f.camY, dz, ROW_COLOUR[row], ROW_EDGE[row] * shell.solid * worn);
         c.v[row] = -ys[row] / shell.tile;
      }
   }

   private static void quad(BufferBuilder buffer, Column a, Column b, int row) {
      int up = row + 1;
      buffer.addVertex(a.x[row], a.y[row], a.z[row]).setUv(a.u, a.v[row]).setColor(a.r[row], a.g[row], a.b[row], a.edge[row]);
      buffer.addVertex(a.x[up], a.y[up], a.z[up]).setUv(a.u, a.v[up]).setColor(a.r[up], a.g[up], a.b[up], a.edge[up]);
      buffer.addVertex(b.x[up], b.y[up], b.z[up]).setUv(b.u, b.v[up]).setColor(b.r[up], b.g[up], b.b[up], b.edge[up]);
      buffer.addVertex(b.x[row], b.y[row], b.z[row]).setUv(b.u, b.v[row]).setColor(b.r[row], b.g[row], b.b[row], b.edge[row]);
   }

   private static void draw(BufferBuilder buffer) {
      MeshData mesh = buffer.build();
      if (mesh != null) {
         BufferUploader.drawWithShader(mesh);
      }
   }

   private static void sheet(Frame f, Shell shell, int centre, int reach) {
      // a sheet the camera is about to pass through fades out; the game's own fog has taken over by then
      float top = BASE + f.rise + shell.height * 0.8F;
      float near = smooth(2.5, 13.0, Math.max(Math.abs(shell.radius - f.camR), f.camY - top));
      float opacity = shell.opacity * near * (float) Math.pow(f.strength, 1.3);
      if (opacity <= 0.004F) {
         return;
      }
      shader.safeGetUniform("Opacity").set(opacity);
      shader.safeGetUniform("Drift").set(shell.phase * 0.37F + f.time * shell.driftU, shell.phase * 0.61F + f.time * shell.driftV);
      int repeats = Math.max(1, (int) Math.round(Math.PI * 2.0 * shell.radius / shell.tile));
      BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
      Column a = new Column(), b = new Column();
      int index = centre - reach, end = centre + reach;
      column(f, shell, index, a, repeats);
      while (index < end) {
         // far stretches are drawn four segments at a time
         int step = 1;
         if (Math.floorMod(index, 4) == 0 && index + 4 <= end && a.distance > DETAIL) {
            column(f, shell, index + 4, b, repeats);
            step = b.distance > DETAIL ? 4 : 1;
         }
         if (step == 1) {
            column(f, shell, index + 1, b, repeats);
         }
         for (int row = 0; row < ROWS - 1; row++) {
            quad(buffer, a, b, row);
         }
         Column swap = a;
         a = b;
         b = swap;
         index += step;
      }
      draw(buffer);
   }

   /** Seen from above, the gaps between the sheets are closed by a flat sheet part-way up. */
   private static void lid(Frame f, int centre, int reach) {
      shader.safeGetUniform("Opacity").set((float) Math.pow(f.strength, 1.3));
      shader.safeGetUniform("Drift").set(0.5F + f.time * 0.0012F, 0.2F + f.time * 0.0009F);
      BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
      Column a = new Column(), b = new Column();
      float y = BASE + f.rise + 118.0F;
      for (int index = centre - reach; index <= centre + reach; index++) {
         int m = Math.floorMod(index, SEGMENTS);
         for (int side = 0; side < 2; side++) {
            double radius = side == 0 ? FogWall.INNER + 2 : FogWall.OUTER - 2;
            place(f, b, side, radius * COS[m] - f.camX, y - f.camY, radius * SIN[m] - f.camZ, BODY, 1.0F);
            b.v[side] = (float) radius / 190.0F;
         }
         b.u = (float) index / SEGMENTS * 99;
         if (index > centre - reach) {
            quad(buffer, a, b, 0);
         }
         Column swap = a;
         a = b;
         b = swap;
      }
      draw(buffer);
   }

   /** Two low sheets of mist over the ground on one side of the wall, near the camera only. */
   private static void mist(Frame f, int centre, boolean outer) {
      double face = outer ? FogWall.OUTER : FogWall.INNER, sign = outer ? 1.0 : -1.0;
      if (Math.abs(f.camR - face) > MIST || f.strength < 0.02F) {
         return;
      }
      int reach = (int) Math.ceil(MIST / (Region.FOG_WALL * STEP));
      for (int layer = 0; layer < 2; layer++) {
         float lift = layer == 0 ? 1.3F : 3.4F, tile = layer == 0 ? 74.0F : 118.0F, weight = layer == 0 ? 1.0F : 0.78F;
         shader.safeGetUniform("Opacity").set(0.86F * (float) Math.pow(f.strength, 2.0));
         shader.safeGetUniform("Drift").set(layer * 0.43F + f.time * 0.0031F * (float) sign, layer * 0.17F + f.time * (0.004F + 0.002F * layer) * (float) -sign);
         BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
         Column a = new Column(), b = new Column();
         for (int index = centre - reach; index <= centre + reach; index++) {
            int m = Math.floorMod(index, SEGMENTS);
            for (int row = 0; row < MIST_OUT.length; row++) {
               double radius = face + sign * MIST_OUT[row], wx = radius * COS[m], wz = radius * SIN[m];
               float ground = ground(f, m, (outer ? 0 : 8) + row, (int) Math.floor(wx), (int) Math.floor(wz));
               double dx = wx - f.camX, dz = wz - f.camZ;
               // the mist thins towards the limit of where it is drawn, so it has no end
               float fade = 1.0F - smooth(MIST * 0.6, MIST, Math.sqrt(dx * dx + dz * dz));
               place(f, b, row, dx, ground + lift + f.rise - f.camY, dz, BODY, MIST_EDGE[row] * weight * fade);
               b.v[row] = (float) radius / tile;
            }
            b.u = (float) index / SEGMENTS * Math.round(Math.PI * 2.0 * Region.FOG_WALL / tile);
            if (index > centre - reach) {
               for (int row = 0; row < MIST_OUT.length - 1; row++) {
                  quad(buffer, a, b, row);
               }
            }
            Column swap = a;
            a = b;
            b = swap;
         }
         draw(buffer);
      }
   }

   /** The top of the ground at a column, looked up at most every two seconds: under leaves and trunks, on top of water. */
   private static float ground(Frame f, int segment, int slot, int x, int z) {
      int key = segment * 16 + slot;
      if (f.tick - GROUND_AT[key] < 40 && f.tick >= GROUND_AT[key]) {
         return GROUND[key];
      }
      float y;
      if (!f.level.hasChunk(x >> 4, z >> 4)) {
         y = Terrain.height(x, z) + 1;
      } else {
         int top = f.level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z);
         BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
         for (int n = 0; n < 32; n++) {
            BlockState state = f.level.getBlockState(pos.set(x, top - 1, z));
            if (!state.is(BlockTags.LEAVES) && !state.is(BlockTags.LOGS) && (state.blocksMotion() || !state.getFluidState().isEmpty())) {
               break;
            }
            top--;
         }
         y = top;
      }
      GROUND[key] = y;
      GROUND_AT[key] = f.tick;
      return y;
   }

   /** The cloud picture, made once: it repeats without a seam. Red holds large lobes, green fine wisps, blue slow wide patches. */
   private static void makeTexture() {
      textureMade = true;
      int size = 256;
      float[][] channels = {fbm(size, 4, 5, 11, true), fbm(size, 8, 4, 23, false), fbm(size, 2, 3, 37, false)};
      NativeImage image = new NativeImage(size, size, false);
      for (int y = 0; y < size; y++) {
         for (int x = 0; x < size; x++) {
            int i = y * size + x;
            int r = (int) (channels[0][i] * 255.0F), g = (int) (channels[1][i] * 255.0F), b = (int) (channels[2][i] * 255.0F);
            image.setPixelRGBA(x, y, 0xFF000000 | b << 16 | g << 8 | r);
         }
      }
      DynamicTexture texture = new DynamicTexture(image);
      Minecraft.getInstance().getTextureManager().register(NOISE, texture);
      texture.bind();
      GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL12.GL_TEXTURE_MAX_LEVEL, 5);
      GL11.glTexParameterf(GL11.GL_TEXTURE_2D, GL12.GL_TEXTURE_MAX_LOD, 5.0F);
      GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL11.GL_REPEAT);
      GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL11.GL_REPEAT);
      GL30.glGenerateMipmap(GL11.GL_TEXTURE_2D);
      // the sheets are mostly seen at a slant: without this the far parts smear into streaks
      if (org.lwjgl.opengl.GL.getCapabilities().GL_EXT_texture_filter_anisotropic) {
         GL11.glTexParameterf(GL11.GL_TEXTURE_2D, 0x84FE, 8.0F);
      }
      texture.setFilter(true, true);
   }

   /** Cloud noise that repeats at the picture's edge, spread to the full range 0 to 1. With `billow` it is puffed into rounded lumps. */
   private static float[] fbm(int size, int cells, int octaves, int seed, boolean billow) {
      float[] out = new float[size * size];
      float low = Float.MAX_VALUE, high = -Float.MAX_VALUE;
      for (int y = 0; y < size; y++) {
         for (int x = 0; x < size; x++) {
            float sum = 0.0F, amp = 1.0F;
            int period = cells;
            for (int o = 0; o < octaves; o++) {
               float n = lattice((float) x / size * period, (float) y / size * period, period, seed + o * 101);
               sum += amp * (billow ? 1.0F - Math.abs(2.0F * n - 1.0F) : n);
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
      fx = fx * fx * (3.0F - 2.0F * fx);
      fy = fy * fy * (3.0F - 2.0F * fy);
      float a = hash(Math.floorMod(x0, period), Math.floorMod(y0, period), seed), b = hash(Math.floorMod(x0 + 1, period), Math.floorMod(y0, period), seed);
      float c = hash(Math.floorMod(x0, period), Math.floorMod(y0 + 1, period), seed), d = hash(Math.floorMod(x0 + 1, period), Math.floorMod(y0 + 1, period), seed);
      return Mth.lerp(fy, Mth.lerp(fx, a, b), Mth.lerp(fx, c, d));
   }

   private static float hash(int x, int y, int seed) {
      int h = x * 374761393 + y * 668265263 + seed * 1274126177;
      h = (h ^ h >>> 13) * 1274126177;
      return ((h ^ h >>> 16) & 0xFFFF) / 65535.0F;
   }
}
