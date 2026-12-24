package com.hollowcrown.client;

import com.hollowcrown.HollowCrown;
import com.hollowcrown.Terrain;
import com.hollowcrown.Waste;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexSorting;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;

/**
 * The Greywaste's air: a lasting far haze, falling ash, storms and clear spells (docs/overhaul/outer/ash-weather.md).
 * Looks and sound only, on the client; {@link WasteAirClock} says when. It comes in from the forest's foot and gives
 * way before the fog wall, where {@link FogRender} takes over: its fog is never touched, because that event arrives
 * here cancelled and is then not delivered.
 *
 * To hold a state: -Dhollowcrown.air=haze|fall|clear|storm, or /wasteair haze|fall|clear|storm|auto (operators).
 */
public final class WasteAir {
   /** Where the air comes in at the forest's foot, and where it gives way before the fog wall (the falling ash later than the haze). */
   private static final double IN_FROM = 1560, IN = 1760, OUT_FROM = 2700, OUT = 2950, ASH_OUT_FROM = 2920, ASH_OUT = 2975;
   /** Each land's share, in Waste's order (dunes, ridges, channels, craters, flats, buried): of sight, and of falling ash. */
   private static final double[] LAND_SIGHT = {0.88, 1.05, 1.0, 0.95, 1.35, 0.95}, LAND_FALL = {1.3, 0.9, 0.75, 1.0, 0.5, 1.1};
   /** Falling ash and storm streaks in the air at once at their fullest, with all particles on. */
   private static final int FLAKES = 230, STREAKS = 250;
   private static final double UNSEEN = 2500;

   private static int held = -1;
   private static boolean off;
   private static WasteAirClock.Air air = WasteAirClock.at(0);
   private static double landSight = 1, landFall = 1;
   /** 0 to 1: how much of the haze, and of the falling ash, belongs to where the camera is; how open its place is to the sky. */
   private static float presence, ash, open = 1;
   private static boolean roofed, fresh = true;
   private static double owedFlakes, owedStreaks;
   private static ClientLevel last;
   /** Blocks a tick; read by the particles, which some mods tick on other threads. */
   static volatile double windX, windZ;
   private static final RandomSource RANDOM = RandomSource.create();
   private static java.util.function.BooleanSupplier shaderPack;
   /** The ash by distance under a shader pack, and the fog colour the game last asked for. */
   private static net.minecraft.client.renderer.ShaderInstance farShader;
   private static final float[] COLOUR = {0.6F, 0.6F, 0.6F};
   /** How much of the haze and the ash fall is laid over a shader pack's land outside storms: such packs have some haze of their own. */
   private static final float HAZE_UNDER_PACK = 0.55F;

   private WasteAir() {
   }

   public static void init(IEventBus modBus) {
      hold(System.getProperty("hollowcrown.air", "auto"));
      modBus.addListener(WasteAir::shaders);
      NeoForge.EVENT_BUS.addListener(WasteAir::onTick);
      NeoForge.EVENT_BUS.addListener(WasteAir::onFog);
      NeoForge.EVENT_BUS.addListener(WasteAir::onFogColour);
      NeoForge.EVENT_BUS.addListener(WasteAir::onStage);
      NeoForge.EVENT_BUS.addListener(WasteAir::onCommands);
      if (Boolean.getBoolean("hollowcrown.airshots")) {
         NeoForge.EVENT_BUS.addListener(WasteAirShots::onTick);
      }
   }

   private static void shaders(net.neoforged.neoforge.client.event.RegisterShadersEvent event) {
      try {
         event.registerShader(new net.minecraft.client.renderer.ShaderInstance(event.getResourceProvider(), ResourceLocation.fromNamespaceAndPath(HollowCrown.MODID, "ash_far"), DefaultVertexFormat.POSITION_COLOR), made -> farShader = made);
      } catch (java.io.IOException | RuntimeException e) {
         farShader = null;
         HollowCrown.LOG.warn("The ash hides nothing far off under a shader pack, its shader did not load: {}", e.toString());
      }
   }

   // ---- for others ----

   /** How far one sees in this air at the camera now, in blocks; 2,500 and more where there is none of it. */
   public static float sight() {
      return (float) Math.exp(Mth.lerp(presence, Math.log(UNSEEN), Math.log(air.sight() * landSight)));
   }

   /** How much of a storm the camera stands in, 0 to 1. */
   public static float storm() {
      return (float) air.storm() * presence;
   }

   /** The wind here, 0 to 1. */
   public static float wind() {
      return (float) air.wind() * ash;
   }

   /** Holds a state by its name; any other word gives the air back to the clock. */
   static boolean hold(String name) {
      off = name.equals("off"); // frame rate runs only: the air taken away
      held = java.util.Arrays.asList(WasteAirClock.NAMES).indexOf(name.toLowerCase(Locale.ROOT));
      return held >= 0;
   }

   static float open() {
      return roofed ? open * 0.5F : open;
   }

   // ---- each tick ----

   private static void onTick(ClientTickEvent.Post event) {
      Minecraft mc = Minecraft.getInstance();
      ClientLevel level = mc.level;
      if (level != last) {
         last = level;
         presence = ash = 0;
         fresh = true;
         WasteAirVeil.clear();
      }
      if (level == null || mc.player == null || mc.isPaused()) {
         return;
      }
      if (level.dimension() != Level.OVERWORLD) {
         presence = ash = 0;
         WasteAirSound.tick(mc, 0, 0, 1);
         return;
      }
      Vec3 cam = mc.gameRenderer.getMainCamera().getPosition();
      double r = Math.sqrt(cam.x * cam.x + cam.z * cam.z);
      long now = level.getGameTime();
      air = held >= 0 ? WasteAirClock.held(held, now) : WasteAirClock.at(now);
      if (off || r < IN_FROM - 40 || r > ASH_OUT + 40) {
         presence = ash = 0;
         fresh = true;
         WasteAirVeil.clear();
         WasteAirSound.tick(mc, 0, 0, 1);
         return;
      }
      BlockPos eye = BlockPos.containing(cam);
      boolean known = level.hasChunk(eye.getX() >> 4, eye.getZ() >> 4);
      float sky = known ? (float) WasteAirClock.smooth(0, 9, level.getBrightness(LightLayer.SKY, eye)) : 1;
      roofed = known && level.getHeight(Heightmap.Types.MOTION_BLOCKING, eye.getX(), eye.getZ()) > cam.y + 0.5;
      open += (sky - open) * (fresh ? 1 : 0.05F);
      if (fresh || now % 10 == 0) {
         double[] w = Waste.lands(eye.getX(), eye.getZ());
         double s = 0, f = 0;
         for (int k = 0; k < w.length; k++) {
            s += w[k] * LAND_SIGHT[k];
            f += w[k] * LAND_FALL[k];
         }
         landSight += (s - landSight) * (fresh ? 1 : 0.08);
         landFall += (f - landFall) * (fresh ? 1 : 0.08);
      }
      fresh = false;
      double in = WasteAirClock.smooth(IN_FROM, IN, r);
      double high = 1 - 0.7 * WasteAirClock.smooth(Terrain.EDGE_Y + 70, Terrain.EDGE_Y + 210, cam.y);
      // only deep underground is the haze gone: from a dim room one still sees the storm through the door
      presence = (float) (in * (1 - WasteAirClock.smooth(OUT_FROM, OUT, r)) * high * WasteAirClock.smooth(0, 0.2, open));
      ash = (float) (in * (1 - WasteAirClock.smooth(ASH_OUT_FROM, ASH_OUT, r)) * high);
      double gust = WasteAirClock.gust(now), speed = (0.03 + 0.72 * air.wind() * air.wind()) * gust;
      windX = speed * Math.cos(air.angle());
      windZ = speed * Math.sin(air.angle());
      spawn(mc, level, cam);
      WasteAirVeil.tick(level, cam, share(mc) * presence * (float) air.storm());
      WasteAirSound.tick(mc, wind(), (float) air.storm() * ash, (float) gust);
   }

   /** The player's particle setting. */
   private static float share(Minecraft mc) {
      return switch (mc.options.particles().get()) {
         case ALL -> 1.0F;
         case DECREASED -> 0.5F;
         case MINIMAL -> 0.15F;
      };
   }

   private static void spawn(Minecraft mc, ClientLevel level, Vec3 cam) {
      float share = share(mc) * ash * (open < 0.02F ? 0 : roofed ? 0.5F : 1);
      double storm = air.storm(), fall = air.fall() * landFall;
      owedFlakes += FLAKES * share * fall * (1 - 0.5 * storm) / WasteAirFlake.LIFE;
      owedStreaks += STREAKS * share * WasteAirClock.smooth(0.55, 1, air.wind()) * (0.25 + 0.75 * storm) * Math.min(1.1, landFall) / WasteAirFlake.STREAK_LIFE;
      for (; owedFlakes >= 1; owedFlakes--) {
         one(mc, level, cam, false);
      }
      for (; owedStreaks >= 1; owedStreaks--) {
         one(mc, level, cam, true);
      }
   }

   private static void one(Minecraft mc, ClientLevel level, Vec3 cam, boolean streak) {
      double a = RANDOM.nextDouble() * Math.PI * 2, far = (streak ? 17 : 15) * Math.sqrt(RANDOM.nextDouble()), lead = streak ? 0.5 * WasteAirFlake.STREAK_LIFE : 0.4 * WasteAirFlake.LIFE;
      // it starts upwind, so that half-way through its life it is round the camera
      double back = Math.min(1, 14 / (lead * Math.hypot(windX, windZ) + 0.01)) * lead;
      double x = cam.x + far * Math.cos(a) - back * windX, z = cam.z + far * Math.sin(a) - back * windZ;
      double y = cam.y + (streak ? -3 + 9 * RANDOM.nextDouble() : -3 + 13 * RANDOM.nextDouble());
      int bx = Mth.floor(x), bz = Mth.floor(z);
      // open to the sky, or not at all
      if (!level.hasChunk(bx >> 4, bz >> 4) || y < level.getHeight(Heightmap.Types.MOTION_BLOCKING, bx, bz) + 0.2) {
         return;
      }
      mc.particleEngine.add(new WasteAirFlake(level, x, y, z, streak, (float) air.storm(), sprite(mc, streak ? "ash_streak" : "ash_flake_" + RANDOM.nextInt(4))));
   }

   private static TextureAtlasSprite sprite(Minecraft mc, String name) {
      return ((TextureAtlas) mc.getTextureManager().getTexture(TextureAtlas.LOCATION_PARTICLES)).getSprite(ResourceLocation.fromNamespaceAndPath(HollowCrown.MODID, name));
   }

   // ---- the game's own fog ----

   private static void onFog(ViewportEvent.RenderFog event) {
      if (presence <= 0.001F || event.getType() != FogType.NONE) {
         return;
      }
      float sight = sight(), storm = storm(), far = event.getFarPlaneDistance(), near = event.getNearPlaneDistance();
      if (event.getMode() == FogRenderer.FogMode.FOG_SKY) {
         // the sky's dome hangs 16 blocks over the eye: in a storm it goes under as well
         event.setFarPlaneDistance(Math.min(far, Mth.lerp(storm, sight * 0.9F, 20)));
         event.setNearPlaneDistance(Math.min(near, Mth.lerp(storm, 0, -40)));
      } else {
         event.setFarPlaneDistance(Math.min(far, sight));
         event.setNearPlaneDistance(Math.min(near, sight * Mth.lerp(storm, 0.16F, 0.03F)));
      }
      event.setCanceled(true);
   }

   private static float day(ClientLevel level, float partial) {
      return Mth.clamp((level.getSkyDarken(partial) - 0.2F) / 0.8F, 0, 1);
   }

   /** The storm's own colour as the hour lights it. */
   private static float[] amber(ClientLevel level, float partial) {
      float day = day(level, partial), bright = 0.09F + 0.91F * day;
      return new float[] {0.565F * bright, 0.485F * bright, Mth.lerp(day, 0.47F, 0.385F) * bright};
   }

   private static void onFogColour(ViewportEvent.ComputeFogColor event) {
      ClientLevel level = Minecraft.getInstance().level;
      if (presence <= 0.001F || level == null || event.getCamera().getFluidInCamera() != FogType.NONE) {
         return;
      }
      float storm = Math.min(1, storm() * 1.15F), warm = (float) air.tint() * presence, clear = (float) air.clear() * presence;
      float[] amber = amber(level, (float) event.getPartialTick());
      event.setRed(Mth.clamp(Mth.lerp(storm, event.getRed() * (1 + 0.035F * warm - 0.05F * clear), amber[0]), 0, 1));
      event.setGreen(Mth.clamp(Mth.lerp(storm, event.getGreen() * (1 + 0.005F * warm - 0.015F * clear), amber[1]), 0, 1));
      event.setBlue(Mth.clamp(Mth.lerp(storm, event.getBlue() * (1 - 0.055F * warm + 0.03F * clear), amber[2]), 0, 1));
      COLOUR[0] = event.getRed();
      COLOUR[1] = event.getGreen();
      COLOUR[2] = event.getBlue();
   }

   // ---- drawing ----

   /** True while an Iris shader pack is on. */
   static boolean shaderPack() {
      if (shaderPack == null) {
         shaderPack = () -> false;
         try {
            Class<?> api = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
            Object iris = api.getMethod("getInstance").invoke(null);
            java.lang.reflect.Method used = api.getMethod("isShaderPackInUse");
            shaderPack = () -> {
               try {
                  return (Boolean) used.invoke(iris);
               } catch (ReflectiveOperationException e) {
                  return false;
               }
            };
         } catch (ReflectiveOperationException | LinkageError e) {
            // no Iris
         }
      }
      return shaderPack.getAsBoolean();
   }

   private static void onStage(RenderLevelStageEvent event) {
      ClientLevel level = Minecraft.getInstance().level;
      if (presence <= 0.001F || level == null) {
         return;
      }
      float partial = event.getPartialTick().getGameTimeDeltaPartialTick(false);
      if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_LEVEL) {
         if (shaderPack() && farShader != null) {
            far(event);
            if (storm() > 0.01F) {
               veil(event, level, partial); // near, so it goes over the far ash
            }
         }
         light(day(level, partial));
         return;
      }
      boolean sky = event.getStage() == RenderLevelStageEvent.Stage.AFTER_SKY;
      if (storm() <= 0.01F || !sky && event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || sky && shaderPack() || !sky && shaderPack() && farShader != null) {
         return;
      }
      veil(event, level, partial);
   }

   private static void veil(RenderLevelStageEvent event, ClientLevel level, float partial) {
      boolean sky = event.getStage() == RenderLevelStageEvent.Stage.AFTER_SKY;
      Matrix4fStack stack = RenderSystem.getModelViewStack();
      stack.pushMatrix();
      stack.set(new Matrix4f(event.getModelViewMatrix()));
      RenderSystem.applyModelViewMatrix();
      RenderSystem.enableBlend();
      RenderSystem.defaultBlendFunc();
      RenderSystem.depthMask(false);
      RenderSystem.disableCull();
      if (sky) {
         cover(amber(level, partial), 0.88F * Math.min(1, storm() * 1.15F));
      } else {
         WasteAirVeil.draw(event.getCamera(), partial, amber(level, partial));
      }
      RenderSystem.setShaderColor(1, 1, 1, 1);
      RenderSystem.depthMask(true);
      RenderSystem.enableCull();
      RenderSystem.disableBlend();
      stack.popMatrix();
      RenderSystem.applyModelViewMatrix();
   }

   /** In a storm the sun and stars drown: a box of its colour round the camera, before the land is drawn. The sun stays as a pale disc. */
   private static void cover(float[] c, float alpha) {
      RenderSystem.disableDepthTest();
      RenderSystem.setShader(GameRenderer::getPositionColorShader);
      BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
      float s = 40;
      float[][] corners = {{-s, -s, -s}, {s, -s, -s}, {s, s, -s}, {-s, s, -s}, {-s, -s, s}, {s, -s, s}, {s, s, s}, {-s, s, s}};
      int[][] faces = {{0, 1, 2, 3}, {5, 4, 7, 6}, {4, 0, 3, 7}, {1, 5, 6, 2}, {3, 2, 6, 7}, {4, 5, 1, 0}};
      for (int[] face : faces) {
         for (int k : face) {
            buffer.addVertex(corners[k][0], corners[k][1], corners[k][2]).setColor(c[0], c[1], c[2], alpha);
         }
      }
      BufferUploader.drawWithShader(buffer.buildOrThrow());
      RenderSystem.enableDepthTest();
   }

   /**
    * Shader packs do not heed the game's fog: under one the ash is laid over the finished picture by how far off each spot
    * of it is. False when the depth cannot be read.
    */
   private static boolean far(RenderLevelStageEvent event) {
      if (farShader == null) {
         return false;
      }
      Minecraft mc = Minecraft.getInstance();
      int depth = FogInside.depth(mc.getMainRenderTarget());
      mc.getMainRenderTarget().bindWrite(false);
      if (depth < 0) {
         return false;
      }
      float sight = sight(), storm = Math.min(1, storm() * 1.15F);
      RenderSystem.disableDepthTest();
      RenderSystem.depthMask(false);
      RenderSystem.disableCull();
      RenderSystem.enableBlend();
      RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ZERO, GlStateManager.DestFactor.ONE);
      farShader.safeGetUniform("Inv").set(new Matrix4f(event.getProjectionMatrix()).invert());
      farShader.safeGetUniform("Reach").set(sight * Mth.lerp(storm, 0.16F, 0.03F), sight);
      farShader.safeGetUniform("Much").set(Mth.lerp(storm, HAZE_UNDER_PACK * presence, 1), 0.96F * storm);
      RenderSystem.setShader(() -> farShader);
      RenderSystem.setShaderTexture(1, depth);
      farShader.setSampler("Sampler1", depth);
      BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
      for (int[] c : new int[][] {{-1, -1}, {1, -1}, {1, 1}, {-1, 1}}) {
         buffer.addVertex(c[0], c[1], 0).setColor(COLOUR[0], COLOUR[1], COLOUR[2], 1);
      }
      BufferUploader.drawWithShader(buffer.buildOrThrow());
      RenderSystem.defaultBlendFunc();
      RenderSystem.disableBlend();
      RenderSystem.enableCull();
      RenderSystem.depthMask(true);
      RenderSystem.enableDepthTest();
      return true;
   }

   /**
    * The light: the finished picture is dimmed towards amber-grey in a storm and lifted a little in a clear spell. One
    * flat sheet that multiplies what is there; it reads no depth, and works on a shader pack's picture as on the game's.
    */
   private static void light(float day) {
      float storm = storm() * Mth.lerp(day, 0.35F, 1), clear = (float) air.clear() * presence * day;
      if (storm < 0.01F && clear < 0.01F) {
         return;
      }
      // half is no change
      float r = 0.5F * Mth.lerp(storm, 1 + 0.075F * clear, 0.90F), g = 0.5F * Mth.lerp(storm, 1 + 0.065F * clear, 0.81F), b = 0.5F * Mth.lerp(storm, 1 + 0.045F * clear, 0.67F);
      Matrix4f projection = new Matrix4f(RenderSystem.getProjectionMatrix());
      VertexSorting sorting = RenderSystem.getVertexSorting();
      Matrix4fStack stack = RenderSystem.getModelViewStack();
      stack.pushMatrix();
      stack.identity();
      RenderSystem.applyModelViewMatrix();
      RenderSystem.setProjectionMatrix(new Matrix4f(), VertexSorting.DISTANCE_TO_ORIGIN);
      RenderSystem.disableDepthTest();
      RenderSystem.depthMask(false);
      RenderSystem.disableCull();
      RenderSystem.enableBlend();
      RenderSystem.blendFunc(GlStateManager.SourceFactor.DST_COLOR, GlStateManager.DestFactor.SRC_COLOR);
      RenderSystem.setShader(GameRenderer::getPositionColorShader);
      BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
      buffer.addVertex(-1, -1, 0).setColor(r, g, b, 1);
      buffer.addVertex(1, -1, 0).setColor(r, g, b, 1);
      buffer.addVertex(1, 1, 0).setColor(r, g, b, 1);
      buffer.addVertex(-1, 1, 0).setColor(r, g, b, 1);
      BufferUploader.drawWithShader(buffer.buildOrThrow());
      RenderSystem.defaultBlendFunc();
      RenderSystem.disableBlend();
      RenderSystem.enableCull();
      RenderSystem.depthMask(true);
      RenderSystem.enableDepthTest();
      RenderSystem.setProjectionMatrix(projection, sorting);
      stack.popMatrix();
      RenderSystem.applyModelViewMatrix();
   }

   private static void onCommands(RegisterClientCommandsEvent event) {
      var root = Commands.literal("wasteair").requires(source -> source.hasPermission(2));
      for (String name : new String[] {"auto", "haze", "fall", "clear", "storm"}) {
         root.then(Commands.literal(name).executes(context -> {
            hold(name);
            context.getSource().sendSuccess(() -> Component.literal("Greywaste air: " + name), false);
            return 1;
         }));
      }
      event.getDispatcher().register(root);
   }
}
