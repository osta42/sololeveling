package com.hollowcrown.client;

import com.hollowcrown.HollowCrown;
import com.hollowcrown.Terrain;
import com.hollowcrown.client.FogInsideShapes.Mesh;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexSorting;
import java.io.IOException;
import java.util.concurrent.CompletableFuture;
import net.minecraft.client.Minecraft;
import net.minecraft.client.ParticleStatus;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import org.joml.Vector3f;
import org.lwjgl.opengl.GL11;

/**
 * What a hunter sees while inside the fog wall: the storm of {@link FogInsideStorm}, painted with the game. Looks only,
 * the rules are FogWall's (docs/overhaul/outer/fog-inside.md).
 * <p>
 * FogRender calls {@link #draw} each frame, which only notes how deep the hunter is. The painting is done after the whole
 * level, over the finished picture: a shader pack (Iris) has run all its passes by then and no longer replaces or blocks
 * shaders, so it looks the same with every pack and without one. Land in front of a sheet still hides it.
 */
public final class FogInside {
   private static final ResourceLocation NOISE = ResourceLocation.fromNamespaceAndPath(HollowCrown.MODID, "fog_inside_noise"), SPRITES = ResourceLocation.fromNamespaceAndPath(HollowCrown.MODID, "fog_inside_sprites");
   private static final FogInsideStorm STORM = new FogInsideStorm();
   private static final Game GAME = new Game();
   private static CompletableFuture<int[]> noise, sprites;
   private static boolean texturesMade;
   private static ShaderInstance shader;
   private static float within, strength;
   private static long notedAt, steppedAt;
   private static boolean noted;
   /** The land's depth, copied each frame before the storm is painted, so that mist can thin out towards land. */
   private static RenderTarget landDepth;
   private static boolean soft, kept, copyFails;
   /** For tests: paint nothing, or paint the plain way. */
   static boolean off, plain;

   private FogInside() {
   }

   public static void init(IEventBus modBus) {
      modBus.addListener(FogInside::shaders);
      NeoForge.EVENT_BUS.addListener(FogInside::onStage);
      NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, FogInside::onFogColour);
      NeoForge.EVENT_BUS.addListener(FogInside::onAngles);
      // drawn away from the game's own thread, long before anyone reaches the wall
      noise = CompletableFuture.supplyAsync(FogInsideShapes::noise);
      sprites = CompletableFuture.supplyAsync(FogInsideShapes::atlas);
      FogSound.init();
      if (System.getenv("HOLLOWCROWN_FOG_INSIDE") != null) {
         NeoForge.EVENT_BUS.register(new FogInsideShots(System.getenv("HOLLOWCROWN_FOG_INSIDE")));
      }
   }

   private static void shaders(RegisterShadersEvent event) {
      try {
         event.registerShader(new ShaderInstance(event.getResourceProvider(), ResourceLocation.fromNamespaceAndPath(HollowCrown.MODID, "fog_inside"), DefaultVertexFormat.POSITION_TEX_COLOR),
               made -> shader = made);
      } catch (IOException | RuntimeException e) {
         shader = null;
         HollowCrown.LOG.warn("The storm within the fog falls back to plain sheets, its shader did not load: {}", e.toString());
      }
   }

   /** How far one sees the land at full depth in the fog, in blocks; the storm's own sheets dim it from about 8. */
   static float sight(float partial) {
      return FogInsideStorm.SIGHT;
   }

   /** `within` is how deep the camera is, 0 to 1; `strength` falls to 0 as the fog lifts. Painted later, in {@link #onStage}. */
   static void draw(RenderLevelStageEvent event, float partial, float within, float strength) {
      FogInside.within = within;
      FogInside.strength = strength;
      noted = true;
      notedAt = System.nanoTime();
   }

   /** How much of the wall this player has before them, 0 when it has lifted or is far. For the sounds. */
   static float strength() {
      return System.nanoTime() - notedAt < 500_000_000L ? strength : 0.0F;
   }

   static float within() {
      return System.nanoTime() - notedAt < 500_000_000L ? within : 0.0F;
   }

   /** For the test run's log. */
   static String state() {
      return String.format("%.2f/%.2f", STORM.surge, STORM.flare);
   }

   private static float daylight(ClientLevel level, float partial) {
      return Mth.clamp((level.getSkyDarken(partial) - 0.2F) / 0.8F, 0.0F, 1.0F);
   }

   private static void onFogColour(ViewportEvent.ComputeFogColor event) {
      float w = within();
      Minecraft mc = Minecraft.getInstance();
      if (off || w <= 0.001F || mc.level == null || mc.level.dimension() != Level.OVERWORLD || event.getCamera().getFluidInCamera() != FogType.NONE) {
         return;
      }
      // this comes before the storm is painted: without it the first frame within would be black
      STORM.hour(daylight(mc.level, (float) event.getPartialTick()));
      float[] air = STORM.air();
      event.setRed(Mth.lerp(w, event.getRed(), air[0]));
      event.setGreen(Mth.lerp(w, event.getGreen(), air[1]));
      event.setBlue(Mth.lerp(w, event.getBlue(), air[2]));
   }

   /** The storm sways whoever stands in it, very slowly. Follows the game's "Distortion Effects" setting, down to none. */
   private static void onAngles(ViewportEvent.ComputeCameraAngles event) {
      float w = within();
      if (off || w <= 0.01F) {
         return;
      }
      double much = w * Minecraft.getInstance().options.screenEffectScale().get(), t = STORM.time;
      event.setRoll(event.getRoll() + (float) (much * (0.9 * Math.sin(t * 0.55) + 0.5 * Math.sin(t * 0.91 + 1.3) + 1.1 * STORM.surge * Math.sin(t * 1.7))));
   }

   private static void onStage(RenderLevelStageEvent event) {
      if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_LEVEL) {
         return;
      }
      boolean near = noted;
      noted = false;
      boolean landKept = kept;
      kept = false;
      if (!near) {
         // far from the wall, or it has lifted: nothing may linger after a jump away
         within = strength = 0.0F;
      }
      Minecraft mc = Minecraft.getInstance();
      if (!near || off || mc.level == null || mc.level.dimension() != Level.OVERWORLD) {
         return;
      }
      long now = System.nanoTime();
      double dt = mc.isPaused() ? 0.0 : Math.min(0.1, (now - steppedAt) * 1.0E-9);
      steppedAt = now;
      Vec3 cam = event.getCamera().getPosition();
      Vector3f look = event.getCamera().getLookVector();
      float day = daylight(mc.level, event.getPartialTick().getGameTimeDeltaPartialTick(false));
      STORM.step(dt, cam.x, cam.y, cam.z, look.x, look.z, within, day);
      if (STORM.entered) {
         STORM.entered = false;
         FogSound.enter();
      }
      if (within <= 0.004F) {
         return;
      }
      if (!texturesMade) {
         texturesMade = true;
         picture(NOISE, noise.join(), 256, 256);
         picture(SPRITES, sprites.join(), FogInsideShapes.ATLAS_W, FogInsideShapes.ATLAS_H);
         noise = sprites = null;
      }
      ParticleStatus some = mc.options.particles().get();
      if (landKept) {
         // the wall has since written itself into the depth, to hold back the clouds: the land's own comes back
         soft = true;
         mc.getMainRenderTarget().copyDepthFrom(landDepth);
      } else {
         soft = copyDepth(mc.getMainRenderTarget());
      }
      mc.getMainRenderTarget().bindWrite(false);
      Matrix4fStack stack = RenderSystem.getModelViewStack();
      stack.pushMatrix();
      stack.set(new Matrix4f(event.getModelViewMatrix()));
      RenderSystem.applyModelViewMatrix();
      RenderSystem.backupProjectionMatrix();
      RenderSystem.setProjectionMatrix(new Matrix4f(event.getProjectionMatrix()), VertexSorting.DISTANCE_TO_ORIGIN);
      RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
      RenderSystem.enableBlend();
      RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ZERO, GlStateManager.DestFactor.ONE);
      RenderSystem.enableDepthTest();
      RenderSystem.depthFunc(GL11.GL_LEQUAL);
      RenderSystem.depthMask(false);
      RenderSystem.disableCull();
      GAME.begin(cam, plain || shader == null);
      if (!GAME.simple) {
         shader.safeGetUniform("Inv").set(new Matrix4f(event.getProjectionMatrix()).mul(event.getModelViewMatrix()).invert());
         shader.safeGetUniform("Soft").set(soft ? 1.0F : 0.0F);
         RenderSystem.setShaderTexture(1, soft ? landDepth.getDepthTextureId() : 0);
      }
      STORM.paint(GAME, cam.x, cam.y, cam.z, (x, z) -> Terrain.height((int) Math.floor(x), (int) Math.floor(z)), some == ParticleStatus.ALL ? 1.0F : some == ParticleStatus.DECREASED ? 0.5F : 0.2F, GAME.simple);
      RenderSystem.depthMask(true);
      RenderSystem.enableCull();
      RenderSystem.defaultBlendFunc();
      RenderSystem.disableBlend();
      RenderSystem.restoreProjectionMatrix();
      stack.popMatrix();
      RenderSystem.applyModelViewMatrix();
   }

   /** Called by FogRender before the wall writes itself into the depth picture. False when the land could not be kept. */
   static boolean keepLand(RenderTarget main) {
      int bound = GlStateManager.getBoundFramebuffer();
      kept = copyDepth(main);
      GlStateManager._glBindFramebuffer(org.lwjgl.opengl.GL30.GL_FRAMEBUFFER, bound);
      return kept;
   }

   /** False when this graphics card or a shader pack's depth will not be copied: the sheets then cut into the land as they did. */
   private static boolean copyDepth(RenderTarget main) {
      if (copyFails || plain || shader == null) {
         return false;
      }
      if (landDepth == null || landDepth.width != main.width || landDepth.height != main.height || landDepth.isStencilEnabled() != main.isStencilEnabled()) {
         if (landDepth != null) {
            landDepth.destroyBuffers();
         }
         landDepth = new TextureTarget(main.width, main.height, true, Minecraft.ON_OSX);
         if (main.isStencilEnabled()) {
            landDepth.enableStencil();
         }
         while (GL11.glGetError() != GL11.GL_NO_ERROR) {
            // older faults are not ours
         }
         landDepth.copyDepthFrom(main);
         int fault = GL11.glGetError();
         if (fault != GL11.GL_NO_ERROR) {
            copyFails = true;
            HollowCrown.LOG.warn("The mist within the fog keeps its hard edges, the land's depth could not be copied: {}", fault);
            return false;
         }
         return true;
      }
      landDepth.copyDepthFrom(main);
      return true;
   }

   /** A copy of the finished picture's depth to read from, or -1 where it cannot be had. */
   static int depth(RenderTarget main) {
      return copyDepth(main) ? landDepth.getDepthTextureId() : -1;
   }

   private static void picture(ResourceLocation name, int[] colours, int width, int height) {
      NativeImage image = new NativeImage(width, height, false);
      for (int i = 0; i < colours.length; i++) {
         image.setPixelRGBA(i % width, i / width, colours[i]);
      }
      DynamicTexture texture = new DynamicTexture(image);
      Minecraft.getInstance().getTextureManager().register(name, texture);
      texture.bind();
      int wrap = name == NOISE ? GL11.GL_REPEAT : org.lwjgl.opengl.GL12.GL_CLAMP_TO_EDGE;
      RenderSystem.texParameter(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, wrap);
      RenderSystem.texParameter(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, wrap);
      texture.setFilter(true, false);
   }

   /** Whether a shader pack is drawing the world: most ignore the game's fog, so the sheets hide the land by themselves. */
   private static final class Packs {
      private static final java.lang.invoke.MethodHandle ASK = find();
      private static long askedAt;
      private static boolean on;

      private static java.lang.invoke.MethodHandle find() {
         if (!ModList.get().isLoaded("iris")) {
            return null;
         }
         try {
            Class<?> api = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
            return java.lang.invoke.MethodHandles.publicLookup().unreflect(api.getMethod("isShaderPackInUse")).bindTo(api.getMethod("getInstance").invoke(null));
         } catch (ReflectiveOperationException | RuntimeException e) {
            HollowCrown.LOG.warn("Could not ask Iris about its shader pack: {}", e.toString());
            return null;
         }
      }

      static boolean on() {
         long now = System.nanoTime();
         if (ASK != null && now - askedAt > 500_000_000L) {
            askedAt = now;
            try {
               on = (boolean) ASK.invoke();
            } catch (Throwable e) {
               on = false;
            }
         }
         return on;
      }
   }

   /** The painter that uses the game's drawing. */
   private static final class Game implements FogInsideStorm.Painter {
      private final Mesh own = new Mesh();
      private Vec3 cam = Vec3.ZERO;
      boolean simple;

      void begin(Vec3 cam, boolean simple) {
         this.cam = cam;
         this.simple = simple;
         if (!simple) {
            set("Cam", FogInsideStorm.turn(cam.x), FogInsideStorm.turn(cam.y), FogInsideStorm.turn(cam.z));
            set("Drift", FogInsideStorm.turn(STORM.driftX), FogInsideStorm.turn(STORM.driftY), FogInsideStorm.turn(STORM.driftZ));
            set("Dark", STORM.dark[0], STORM.dark[1], STORM.dark[2]);
            set("Light", STORM.light[0], STORM.light[1], STORM.light[2]);
            set("Flare", (float) STORM.flareX, (float) STORM.flareZ, STORM.flare);
            shader.safeGetUniform("Within").set(STORM.within);
            shader.safeGetUniform("Night").set(1.0F - STORM.day);
            shader.safeGetUniform("Thick").set(Packs.on() ? FogInsideStorm.THICK : 0.0F);
         }
      }

      private static void set(String name, float a, float b, float c) {
         shader.safeGetUniform(name).set(a, b, c);
      }

      private static void send(Mesh mesh, boolean pictured) {
         BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, pictured ? DefaultVertexFormat.POSITION_TEX_COLOR : DefaultVertexFormat.POSITION_COLOR);
         float[] v = mesh.v;
         for (int i = 0, end = mesh.corners * Mesh.STRIDE; i < end; i += Mesh.STRIDE) {
            buffer.addVertex(v[i], v[i + 1], v[i + 2]);
            if (pictured) {
               buffer.setUv(v[i + 3], v[i + 4]);
            }
            buffer.setColor(Math.min(v[i + 5], 1.0F), Math.min(v[i + 6], 1.0F), Math.min(v[i + 7], 1.0F), v[i + 8]);
         }
         MeshData data = buffer.build();
         if (data != null) {
            BufferUploader.drawWithShader(data);
         }
      }

      private static void storm(float mode) {
         RenderSystem.setShader(() -> shader);
         RenderSystem.setShaderTexture(0, NOISE);
         shader.safeGetUniform("Mode").set(mode);
      }

      @Override
      public void sheet(float radius, float opacity, float floor, float ragged, int index) {
         this.own.clear();
         if (this.simple) {
            STORM.dome(this.own, radius, opacity, index, this.cam.x, this.cam.y, this.cam.z);
            RenderSystem.setShader(index == 0 ? GameRenderer::getPositionColorShader : GameRenderer::getPositionTexColorShader);
            RenderSystem.setShaderTexture(0, SPRITES);
            send(this.own, index != 0);
            return;
         }
         FogInsideStorm.box(this.own, 8.0);
         storm(0.0F);
         shader.safeGetUniform("Sheet").set(radius, opacity, floor, ragged);
         shader.safeGetUniform("Index").set((float) index);
         send(this.own, true);
      }

      @Override
      public void shapes(Mesh mesh) {
         if (this.simple) {
            STORM.haze(mesh);
            RenderSystem.setShader(GameRenderer::getPositionColorShader);
         } else {
            storm(1.0F);
         }
         // first only where they are, so that no wall is painted over another wall of the same shape
         RenderSystem.depthMask(true);
         RenderSystem.colorMask(false, false, false, false);
         send(mesh, !this.simple);
         RenderSystem.colorMask(true, true, true, true);
         RenderSystem.depthMask(false);
         send(mesh, !this.simple);
      }

      @Override
      public void sprites(Mesh mesh) {
         if (this.simple) {
            RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
         } else {
            storm(2.0F);
         }
         RenderSystem.setShaderTexture(0, SPRITES);
         send(mesh, true);
      }

      @Override
      public void flakes(Mesh mesh) {
         RenderSystem.setShader(GameRenderer::getPositionColorShader);
         send(mesh, false);
      }
   }
}
