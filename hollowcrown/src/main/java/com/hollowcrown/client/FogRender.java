package com.hollowcrown.client;

import com.hollowcrown.FogWall;
import com.hollowcrown.HollowCrown;
import com.hollowcrown.Region;
import com.hollowcrown.Terrain;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexSorting;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.function.BooleanSupplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;
import org.lwjgl.opengl.GL30;

/**
 * Draws the fog wall in the game (its shape, colours and opening: {@link FogSheets}; its look: shaders/core/fog_wall.fsh;
 * reasons and choices: docs/overhaul/outer/fog-wall.md). Three ways, chosen every frame:
 * <ul>
 * <li>DIRECT, without a shader pack: the sheets with our own shader.</li>
 * <li>PAINTED, with a shader pack: Iris leaves out every shader it does not know, so ours would show nothing. Before the
 * world is drawn, our shader paints each sheet flat into a picture; the sheets are then drawn as ordinary particles
 * wearing that picture, which every pack can light and fog in its own way. Nothing is left to the colour of single
 * points, which some packs (Complementary) do not blend. Last the wall's dark heart is drawn once more into the depth
 * alone: packs add their haze and light shafts afterwards by how far off the depth says things are, and without the wall
 * in it they drew the outlines of the trees behind (owner, 2026-12-24: "Hide them").</li>
 * <li>PLAIN, when our shader is missing or broken: the same sheets with a still picture made once.</li>
 * </ul>
 * Each hunter sees the nine-second opening once in a world: it waits until they stand in sight of the wall.
 */
public final class FogRender {
   private static final ResourceLocation NOISE = ResourceLocation.fromNamespaceAndPath(HollowCrown.MODID, "fog_noise");
   private static final ResourceLocation STILL = ResourceLocation.fromNamespaceAndPath(HollowCrown.MODID, "fog_still");
   private static final float BASE = FogSheets.BASE;
   private static final float[] BODY = {0.60F, 0.62F, 0.66F};
   private static final float TICK = FogSheets.SECONDS / 180.0F;
   /** The painted picture: wide (some packs take pictures under 1100 across for small particles and fade them), one strip a sheet. */
   private static final int PAINT_WIDE = 1536, PAINT_BAND = 176;

   private enum Way { DIRECT, PAINTED, PLAIN }

   private static ShaderInstance shader;
   private static boolean noiseMade, stillMade;
   private static RenderTarget painted;
   /** The dark heart's own strip, only where it is solid: what goes into the depth under a shader pack. */
   private static RenderTarget solid;
   /**
    * Bliss: Iris drops what is under 1 tenth thick, and Bliss, by distance, what is between 2 and 7 tenths; so the soft edges
    * became straight cuts. The painted sheets are shared out over SHARES pictures of 1 to 2 tenths that add up to them, and
    * one more for the solid heart (shaders/core/fog_share.fsh). Its clouds are laid over all that is not in the depth: there
    * the heart's edge has a fine grain, new in each frame, which Bliss's own smoothing blends.
    */
   private static ShaderInstance shareShader;
   private static final int SHARES = 5, GRAIN_BAND = 704;
   private static final RenderTarget[] shares = new RenderTarget[SHARES + 1];
   private static RenderTarget grained;
   private static VertexBuffer sheet;
   private static java.util.function.Supplier<String> packName;
   private static boolean paintedShares;
   private static int frame;
   /** The dark heart's place in FogSheets.LAYERS: the one layer that hides all behind it. */
   private static final int HEART = 2;
   /** Tests: leaves the wall out of a shader pack's depth, as it was before 2026-12-24, to compare pictures and frame times. */
   private static final boolean NO_DEPTH = Boolean.getBoolean("hollowcrown.fog.nodepth");
   /** The view the picture was painted for this frame; null when there is none. */
   private static FogSheets.View paintedView;
   private static BooleanSupplier pack;
   /** How deep in the fog the camera is this frame, 0 to 1; set while drawing, read by the fog events. */
   private static float within;

   /** Seconds of the opening that have passed for this player: 0 = the wall stands, 9 = it is gone. */
   private static float open, openBefore;
   private static double openAngle;
   private static boolean showing;
   private static int shutFor;
   private static ClientLevel known;
   private static UUID owner;
   private static final Set<String> SEEN = new HashSet<>();

   private static final int GROUND_SIZE = 1 << 14;
   private static final float[] GROUND = new float[GROUND_SIZE];
   private static final long[] GROUND_KEY = new long[GROUND_SIZE], GROUND_AT = new long[GROUND_SIZE];

   static {
      Arrays.fill(GROUND_AT, Long.MIN_VALUE);
   }

   private FogRender() {
   }

   public static void init(IEventBus modBus) {
      if (FogSheets.INNER != FogWall.INNER || FogSheets.OUTER != FogWall.OUTER || FogSheets.RING != Region.FOG_WALL) {
         HollowCrown.LOG.error("The fog wall is drawn elsewhere than it stands: FogSheets and FogWall disagree");
      }
      modBus.addListener(FogRender::shaders);
      NeoForge.EVENT_BUS.addListener(FogRender::onTick);
      NeoForge.EVENT_BUS.addListener(FogRender::onFrame);
      NeoForge.EVENT_BUS.addListener(FogRender::onStage);
      NeoForge.EVENT_BUS.addListener(FogRender::onFog);
      NeoForge.EVENT_BUS.addListener(FogRender::onFogColour);
   }

   private static void shaders(RegisterShadersEvent event) {
      shader = null;
      if (Boolean.getBoolean("hollowcrown.fog.plain")) {
         return; // tests: as if the shader were missing
      }
      try {
         event.registerShader(new ShaderInstance(event.getResourceProvider(), ResourceLocation.fromNamespaceAndPath(HollowCrown.MODID, "fog_wall"),
               DefaultVertexFormat.POSITION_TEX_COLOR), made -> shader = made);
      } catch (IOException | RuntimeException e) {
         HollowCrown.LOG.warn("The fog wall's shader did not load; the wall is drawn with a plain picture instead", e);
      }
      shareShader = null;
      try {
         event.registerShader(new ShaderInstance(event.getResourceProvider(), ResourceLocation.fromNamespaceAndPath(HollowCrown.MODID, "fog_share"),
               DefaultVertexFormat.POSITION_TEX_COLOR), made -> shareShader = made);
      } catch (IOException | RuntimeException e) {
         HollowCrown.LOG.warn("The fog wall's sharing shader did not load; under Bliss the wall has hard edges", e);
      }
   }

   /** True while a shader pack draws the world. Asked through Iris's own interface, which need not be there. */
   private static boolean shaderPack() {
      if (pack == null) {
         pack = () -> false;
         try {
            Class<?> api = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
            Object iris = api.getMethod("getInstance").invoke(null);
            var asks = api.getMethod("isShaderPackInUse");
            pack = () -> {
               try {
                  return (Boolean) asks.invoke(iris);
               } catch (ReflectiveOperationException e) {
                  return false;
               }
            };
         } catch (ReflectiveOperationException | LinkageError e) {
            HollowCrown.LOG.debug("No Iris: the fog wall uses its own shader");
         }
      }
      return pack.getAsBoolean();
   }

   /** True under Bliss, which needs the sheets shared out. Its name is asked of Iris itself; not found, all packs are alike. */
   private static boolean bliss() {
      if (packName == null) {
         packName = () -> "";
         try {
            var asks = Class.forName("net.irisshaders.iris.Iris").getMethod("getCurrentPackName");
            packName = () -> {
               try {
                  return String.valueOf(asks.invoke(null));
               } catch (ReflectiveOperationException e) {
                  return "";
               }
            };
         } catch (ReflectiveOperationException | LinkageError e) {
            HollowCrown.LOG.warn("Iris does not tell its shader pack's name; under Bliss the fog wall has hard edges");
         }
      }
      return shareShader != null && !NO_DEPTH && packName.get().toLowerCase(java.util.Locale.ROOT).contains("bliss");
   }

   private static Way way() {
      return shader == null ? Way.PLAIN : shaderPack() ? Way.PAINTED : Way.DIRECT;
   }

   // ---- the opening: once per hunter and world, when they can see it ----

   private static void onTick(ClientTickEvent.Post event) {
      Minecraft mc = Minecraft.getInstance();
      LocalPlayer player = mc.player;
      if (player == null || mc.level == null) {
         owner = null;
         known = null;
         return;
      }
      if (!player.getUUID().equals(owner)) {
         // a world just joined: no show for a hunter who has had it
         owner = player.getUUID();
         readSeen(mc);
         showing = false;
         shutFor = 0;
         open = openBefore = 0.0F;
      }
      openBefore = open;
      if (mc.level != known || player.tickCount < 40) {
         known = mc.level; // just arrived or risen again: the server has not yet said what is true
         if (FogWall.lifted(player) && SEEN.contains(seenKey(mc)) && !showing) {
            open = openBefore = FogSheets.SECONDS;
         }
         return;
      }
      if (FogWall.lifted(player)) {
         shutFor = 0;
         if (!showing && open < FogSheets.SECONDS) {
            if (SEEN.contains(seenKey(mc))) {
               open = openBefore = FogSheets.SECONDS;
            } else if (inSight(mc, player)) {
               showing = true;
               openAngle = Math.atan2(player.getZ(), player.getX());
               HollowCrown.LOG.info("The fog opens for {}", player.getScoreboardName());
            }
         }
         if (showing) {
            open = Math.min(FogSheets.SECONDS, open + TICK);
            if (open >= FogSheets.SECONDS) {
               showing = false;
               SEEN.add(seenKey(mc));
               writeSeen(mc);
            }
         }
      } else if (++shutFor > 20) {
         // taken back by a command: it closes as it opened, and may be earned and seen again
         showing = false;
         if (SEEN.remove(seenKey(mc))) {
            writeSeen(mc);
         }
         open = Math.max(0.0F, open - TICK);
      }
      ash(mc, player);
   }

   /** Near enough to see the wall and looking its way, or so near that it cannot be missed; in the fog itself always. */
   private static boolean inSight(Minecraft mc, LocalPlayer player) {
      if (player.level().dimension() != Level.OVERWORLD) {
         return false;
      }
      double r = Math.sqrt(player.getX() * player.getX() + player.getZ() * player.getZ()), away = r - FogSheets.RING;
      if (r > FogWall.INNER - 6 && r < FogWall.OUTER + 6) {
         return true;
      }
      if (Math.abs(away) > Math.min(mc.options.getEffectiveRenderDistance() * 16.0 * 0.8, 170.0) || !player.level().canSeeSky(player.blockPosition().above())) {
         return false;
      }
      Vec3 look = player.getLookAngle();
      double facing = -(look.x * player.getX() + look.z * player.getZ()) / r * Math.signum(away);
      return Math.abs(away) < 48.0 || facing > 0.55;
   }

   private static String seenKey(Minecraft mc) {
      String where = mc.getSingleplayerServer() != null || mc.getCurrentServer() == null ? "" : mc.getCurrentServer().ip + " ";
      return where + mc.player.getUUID();
   }

   /** In a world of one's own the note lies in the world's folder, so a new world starts anew; for servers in the game's. */
   private static Path seenFile(Minecraft mc) {
      return mc.getSingleplayerServer() != null ? mc.getSingleplayerServer().getWorldPath(LevelResource.ROOT).resolve("hollow_crown_fog_seen.txt")
            : mc.gameDirectory.toPath().resolve("config").resolve("hollow_crown_fog_seen.txt");
   }

   private static void readSeen(Minecraft mc) {
      SEEN.clear();
      try {
         Path file = seenFile(mc);
         if (Files.exists(file)) {
            SEEN.addAll(Files.readAllLines(file));
         }
      } catch (IOException e) {
         HollowCrown.LOG.warn("Could not read who has seen the fog open: {}", e.toString());
      }
   }

   private static void writeSeen(Minecraft mc) {
      try {
         Path file = seenFile(mc);
         Files.createDirectories(file.getParent());
         Files.write(file, SEEN, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
      } catch (IOException e) {
         HollowCrown.LOG.warn("Could not note who has seen the fog open: {}", e.toString());
      }
   }

   /** Seconds of the opening so far, for the test run. */
   static float opened() {
      return open;
   }

   private static float open(float partial) {
      return Mth.lerp(partial, openBefore, open);
   }

   /** A little ash and smoke in the air before the wall's face, near the hunter only. */
   private static void ash(Minecraft mc, LocalPlayer player) {
      double r = Math.sqrt(player.getX() * player.getX() + player.getZ() * player.getZ()), away = r - FogSheets.RING;
      if (Math.abs(away) > 75.0 || Math.abs(away) < 20.0 || open > 4.0F || !overworld() || mc.isPaused()) {
         return;
      }
      RandomSource random = player.getRandom();
      double angle = Math.atan2(player.getZ(), player.getX());
      for (int i = 0; i < 3; i++) {
         double a = angle + (random.nextDouble() - 0.5) * 56.0 / r, at = FogSheets.RING + Math.signum(away) * (19.0 + random.nextDouble() * Math.min(26.0, Math.abs(away) - 14.0));
         double y = player.getY() - 2.0 + random.nextDouble() * 16.0;
         mc.level.addParticle(i == 0 ? ParticleTypes.SMOKE : ParticleTypes.ASH, at * Math.cos(a), y, at * Math.sin(a), 0.0, i == 0 ? 0.05 : 0.0, 0.0);
      }
   }

   // ---- the air ----

   /** How deep in the fog a camera at this place is: 0 outside, 1 well within. */
   private static float withinAt(Vec3 cam, float strength) {
      double r = Math.sqrt(cam.x * cam.x + cam.z * cam.z);
      float radial = Math.min(FogSheets.smooth(FogWall.OUTER + 12, FogWall.OUTER - 3, r), FogSheets.smooth(FogWall.INNER - 12, FogWall.INNER + 3, r));
      float top = BASE + 200.0F;
      return radial * (1.0F - FogSheets.smooth(top - 40, top + 5, cam.y)) * strength;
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
      float partial = (float) event.getPartialTick(), strength = FogSheets.strength(open(partial));
      Vec3 cam = event.getCamera().getPosition();
      float w = within = withinAt(cam, strength);
      double r = Math.sqrt(cam.x * cam.x + cam.z * cam.z);
      if (r > FogSheets.RING && event.getCamera().getFluidInCamera() == FogType.NONE) {
         // outside, the air near the wall is thick with its ash (on the other side the Greywaste has its own weather)
         float dull = FogSheets.gloom(r - FogSheets.RING) * strength * (1.0F - w), bright = 0.10F + 0.90F * daylight(mc.level, partial);
         event.setRed(Mth.lerp(dull, event.getRed(), FogSheets.AIR[0] * bright));
         event.setGreen(Mth.lerp(dull, event.getGreen(), FogSheets.AIR[1] * bright));
         event.setBlue(Mth.lerp(dull, event.getBlue(), FogSheets.AIR[2] * bright));
      }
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

   private static FogSheets.View view(Vec3 cam, float partial) {
      Minecraft mc = Minecraft.getInstance();
      // an ash storm hides the wall as it hides the land
      return new FogSheets.View(cam.x, cam.y, cam.z, Math.min(mc.options.getEffectiveRenderDistance() * 16.0, WasteAir.sight()), (mc.level.getGameTime() % 240000L + partial) / 20.0F, open(partial), openAngle);
   }

   private static void onStage(RenderLevelStageEvent event) {
      Minecraft mc = Minecraft.getInstance();
      boolean sky = event.getStage() == RenderLevelStageEvent.Stage.AFTER_SKY;
      if (!sky && event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || mc.level == null || !overworld()) {
         return;
      }
      float partial = event.getPartialTick().getGameTimeDeltaPartialTick(false);
      if (open(partial) >= FogSheets.SECONDS) {
         return;
      }
      Vec3 cam = event.getCamera().getPosition();
      Way way = way();
      FogSheets.View view = way == Way.PAINTED && paintedView != null ? paintedView : view(cam, partial);
      if (!view.seen) {
         return;
      }
      Matrix4fStack stack = RenderSystem.getModelViewStack();
      stack.pushMatrix();
      stack.set(new Matrix4f(event.getModelViewMatrix()));
      RenderSystem.enableBlend();
      RenderSystem.defaultBlendFunc();
      RenderSystem.depthMask(false);
      RenderSystem.disableCull();
      if (sky) {
         RenderSystem.applyModelViewMatrix();
         float strength = FogSheets.strength(open(partial)), deep = withinAt(cam, strength);
         if (way != Way.PAINTED) {
            veil(view, strength * (1.0F - deep)); // a shader pack paints its own sky and far air
         }
         cover(mc.level, partial, deep);
         FogInside.draw(event, partial, deep, strength);
      } else {
         if (way == Way.PAINTED) {
            // the picture was painted from where the camera stood a frame ago
            stack.translate((float) (view.camX - cam.x), (float) (view.camY - cam.y), (float) (view.camZ - cam.z));
         }
         RenderSystem.applyModelViewMatrix();
         RenderSystem.enableDepthTest();
         switch (way) {
            case DIRECT -> direct(mc, view, partial);
            case PAINTED -> wear(mc, view);
            case PLAIN -> plain(mc, view, partial);
         }
      }
      RenderSystem.depthMask(true);
      RenderSystem.enableCull();
      RenderSystem.enableDepthTest();
      RenderSystem.disableBlend();
      stack.popMatrix();
      RenderSystem.applyModelViewMatrix();
   }

   private static void veil(FogSheets.View view, float strength) {
      float[] air = RenderSystem.getShaderFogColor().clone();
      RenderSystem.disableDepthTest();
      RenderSystem.setShader(GameRenderer::getPositionColorShader);
      BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
      FogSheets.veil(view, strength, (x, y, z, thick) -> buffer.addVertex(x, y, z).setColor(air[0], air[1], air[2], thick));
      draw(buffer);
   }

   private static void set(String name, float... v) {
      var uniform = shader.safeGetUniform(name);
      switch (v.length) {
         case 1 -> uniform.set(v[0]);
         case 2 -> uniform.set(v[0], v[1]);
         case 3 -> uniform.set(v[0], v[1], v[2]);
         default -> uniform.set(v[0], v[1], v[2], v[3]);
      }
   }

   /** As {@link #set}, but the sheets give way to the storm as the hunter goes in among them. */
   private static void setWithin(String name, float... v) {
      if (name.equals("Shape")) {
         set(name, v[0], v[1], v[2], v[3] * (1.0F - within));
      } else {
         set(name, v);
      }
   }

   /** What the hour does to the wall's colours: dim and blue at night, and a touch of the horizon's colour. */
   private static float[] light(ClientLevel level, float partial) {
      float day = daylight(level, partial), bright = 0.20F + 0.80F * day;
      float[] air = RenderSystem.getShaderFogColor(), tint = {0.74F, 0.85F, 1.0F}, out = new float[3];
      float most = Math.max(0.01F, Math.max(air[0], Math.max(air[1], air[2])));
      for (int i = 0; i < 3; i++) {
         out[i] = bright * Mth.lerp(day, tint[i], 1.0F) * (1.0F + 0.35F * day * (air[i] / most - 1.0F));
      }
      return out;
   }

   private static float glow(ClientLevel level, float partial) {
      float dark = 1.0F - daylight(level, partial);
      return 0.05F + 0.38F * dark * dark;
   }

   /** One sheet's drawing: which strip of the pictures it has, how it is set up and shaped. */
   private interface Sheets {
      void sheet(int band, boolean flat, java.util.function.Predicate<FogSheets.Settings> settings, java.util.function.Consumer<FogSheets.Sink> shape);
   }

   /** Every sheet from the farthest to the nearest: the mist beyond, the lid, the five layers, the mist on this side. */
   private static void each(ClientLevel level, FogSheets.View view, Sheets out) {
      boolean outside = view.camR > FogSheets.RING;
      FogSheets.Ground ground = (slot, x, z) -> ground(level, Mth.floor(x), Mth.floor(z));
      mists(view, !outside, ground, out);
      out.sheet(FogSheets.LID_BAND, true, s -> FogSheets.lid(view, s, null), sink -> FogSheets.lid(view, (name, v) -> { }, sink));
      FogSheets.Layer[] order = FogSheets.sorted(view);
      for (int i = 0; i < order.length; i++) {
         FogSheets.Layer layer = order[i];
         int from = order.length - 1 - i;
         out.sheet(Arrays.asList(FogSheets.LAYERS).indexOf(layer), false, s -> FogSheets.layer(view, layer, from, s), sink -> FogSheets.wall(view, layer, sink));
      }
      mists(view, outside, ground, out);
   }

   private static void mists(FogSheets.View view, boolean outer, FogSheets.Ground ground, Sheets out) {
      for (int sheet = 0; sheet < 2; sheet++) {
         int n = sheet;
         out.sheet(FogSheets.MIST_BAND + (outer ? 0 : 2) + n, true, s -> FogSheets.mist(view, outer, n, s, ground, null),
               sink -> FogSheets.mist(view, outer, n, (name, v) -> { }, ground, sink));
      }
   }

   private static void direct(Minecraft mc, FogSheets.View view, float partial) {
      makeNoise();
      RenderSystem.setShader(() -> shader);
      RenderSystem.setShaderTexture(0, NOISE);
      float[] air = RenderSystem.getShaderFogColor(), light = light(mc.level, partial);
      float glow = glow(mc.level, partial);
      FogSheets.common(view, FogRender::set, light, air, 0.85F, glow, 0.004F);
      if (within > 0.004F) {
         FogInside.keepLand(mc.getMainRenderTarget()); // the storm within is painted later and must meet the land, not the unseen sheets below
         if (within > 0.995F) {
            return; // the storm hides all of the wall by itself, and a sheet of it would stand in the ground as a line
         }
      }
      ownSheets(mc.level, view);
      // The game draws its clouds after this, and far clouds are painted the colour of the sky: in front of the wall they
      // would show as holes in it. So the wall is drawn once more, unseen, into the depth picture, pulled nearer than any
      // cloud that has faded; clouds near the camera still pass in front of the wall as they should.
      double pull = view.pull;
      view.pull = Math.min(pull, mc.options.getEffectiveRenderDistance() * 16 * 0.55);
      RenderSystem.colorMask(false, false, false, false);
      RenderSystem.depthMask(true);
      set("Cut", 0.5F);
      ownSheets(mc.level, view);
      RenderSystem.depthMask(false);
      RenderSystem.colorMask(true, true, true, true);
      view.pull = pull;
   }

   private static void ownSheets(ClientLevel level, FogSheets.View view) {
      each(level, view, (band, flat, settings, shape) -> {
         if (settings.test(FogRender::setWithin)) {
            BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
            shape.accept((x, y, z, along, up, far, edge, column, row) -> buffer.addVertex(x, y, z).setUv(along, up).setColor(far, edge, 1.0F, 1.0F));
            draw(buffer);
         }
      });
   }

   /** With a shader pack: before anything of the world is drawn, every sheet is painted flat into its strip of a picture. */
   private static void onFrame(RenderFrameEvent.Pre event) {
      Minecraft mc = Minecraft.getInstance();
      paintedView = null;
      if (mc.level == null || mc.player == null || !overworld() || open >= FogSheets.SECONDS || way() != Way.PAINTED) {
         return;
      }
      float partial = event.getPartialTick().getGameTimeDeltaPartialTick(false);
      FogSheets.View view = view(mc.gameRenderer.getMainCamera().getPosition(), partial);
      if (!view.seen) {
         return;
      }
      if (painted == null) {
         painted = new TextureTarget(PAINT_WIDE, PAINT_BAND * FogSheets.BANDS, false, Minecraft.ON_OSX);
         painted.setClearColor(0.0F, 0.0F, 0.0F, 0.0F);
         painted.setFilterMode(GL11.GL_LINEAR);
      }
      makeNoise();
      painted.clear(Minecraft.ON_OSX);
      painted.bindWrite(true);
      RenderSystem.backupProjectionMatrix();
      RenderSystem.setProjectionMatrix(new Matrix4f(), VertexSorting.ORTHOGRAPHIC_Z);
      Matrix4fStack stack = RenderSystem.getModelViewStack();
      stack.pushMatrix();
      stack.identity();
      RenderSystem.applyModelViewMatrix();
      RenderSystem.disableBlend();
      RenderSystem.disableDepthTest();
      RenderSystem.depthMask(false);
      RenderSystem.disableCull();
      RenderSystem.setShader(() -> shader);
      RenderSystem.setShaderTexture(0, NOISE);
      // the pack lights the sheets by the hour itself; only the glow is made stronger, for it is dimmed with the rest
      FogSheets.common(view, FogRender::set, new float[]{1.0F, 1.0F, 1.0F}, FogSheets.AIR, 0.5F, glow(mc.level, partial) * 1.6F, -1.0F);
      each(mc.level, view, (band, flat, settings, shape) -> {
         if (settings.test(FogRender::set)) {
            BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
            shape.accept((x, y, z, along, up, far, edge, column, row) -> buffer
                  .addVertex(2.0F * column / FogSheets.COLUMNS - 1.0F, 2.0F * (band + FogSheets.band(flat, row, up)) / FogSheets.BANDS - 1.0F, 0.0F)
                  .setUv(along, up).setColor(far, edge, 1.0F, 1.0F));
            draw(buffer);
         }
      });
      paintedShares = bliss();
      if (!NO_DEPTH) {
         heart(mc, view, paintedShares);
      }
      if (paintedShares) {
         share();
      }
      RenderSystem.enableCull();
      RenderSystem.depthMask(true);
      RenderSystem.enableDepthTest();
      stack.popMatrix();
      RenderSystem.applyModelViewMatrix();
      RenderSystem.restoreProjectionMatrix();
      mc.getMainRenderTarget().bindWrite(true);
      paintedView = view;
   }

   /**
    * Paints the dark heart once more, whole and without holes under its torn top, and nothing where it is thinner than
    * half: the top and the ends keep their soft look. As it opens, only what is still nearly solid counts.
    */
   private static void heart(Minecraft mc, FogSheets.View view, boolean grain) {
      if (grain) {
         if (grained == null) {
            grained = new TextureTarget(PAINT_WIDE, GRAIN_BAND, false, Minecraft.ON_OSX);
            grained.setClearColor(0.0F, 0.0F, 0.0F, 0.0F);
            grained.setFilterMode(GL11.GL_NEAREST);
         }
         grained.clear(Minecraft.ON_OSX);
         grained.bindWrite(true);
         frame = (frame + 1) % 64;
         set("Cut", 0.5F);
         set("Grain", 0.8F, frame);
         heart(mc, view, 0.25F * (1.0F - FogSheets.smooth(0.0, 2.5, view.open)));
         set("Grain", 0.0F, 0.0F);
         return;
      }
      if (solid == null) {
         solid = new TextureTarget(PAINT_WIDE, PAINT_BAND, false, Minecraft.ON_OSX);
         solid.setClearColor(0.0F, 0.0F, 0.0F, 0.0F);
         solid.setFilterMode(GL11.GL_LINEAR);
      }
      solid.clear(Minecraft.ON_OSX);
      solid.bindWrite(true);
      set("Cut", 0.5F + 0.4F * FogSheets.smooth(0.0, 1.2, view.open));
      heart(mc, view, 0.25F * (1.0F - FogSheets.smooth(0.0, 1.0, view.open)));
   }

   private static void heart(Minecraft mc, FogSheets.View view, float filled) {
      each(mc.level, view, (band, flat, settings, shape) -> {
         if (band == HEART && settings.test((name, v) -> {
            if (name.equals("Shape")) {
               set(name, v[0], v[1], v[2] + filled, v[3]);
            } else {
               set(name, v);
            }
         })) {
            BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
            shape.accept((x, y, z, along, up, far, edge, column, row) -> buffer
                  .addVertex(2.0F * column / FogSheets.COLUMNS - 1.0F, 2.0F * FogSheets.band(false, row, up) - 1.0F, 0.0F)
                  .setUv(along, up).setColor(far, edge, 1.0F, 1.0F));
            draw(buffer);
         }
      });
   }

   /** Bliss: shares the painted picture out over the thin ones. */
   private static void share() {
      RenderSystem.setShader(() -> shareShader);
      RenderSystem.setShaderTexture(0, painted.getColorTextureId());
      for (int i = 0; i < shares.length; i++) {
         if (shares[i] == null) {
            shares[i] = new TextureTarget(PAINT_WIDE, PAINT_BAND * FogSheets.BANDS, false, Minecraft.ON_OSX);
            shares[i].setClearColor(0.0F, 0.0F, 0.0F, 0.0F);
            shares[i].setFilterMode(GL11.GL_LINEAR);
         }
         shares[i].bindWrite(true);
         shareShader.safeGetUniform("Share").set(i + 1.0F);
         BufferBuilder all = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
         all.addVertex(-1.0F, -1.0F, 0.0F).setUv(0.0F, 0.0F).setColor(-1);
         all.addVertex(1.0F, -1.0F, 0.0F).setUv(1.0F, 0.0F).setColor(-1);
         all.addVertex(1.0F, 1.0F, 0.0F).setUv(1.0F, 1.0F).setColor(-1);
         all.addVertex(-1.0F, 1.0F, 0.0F).setUv(0.0F, 1.0F).setColor(-1);
         draw(all);
      }
   }

   /** Bliss: each sheet several times over, wearing one thin picture after the other. */
   private static void wearShares(Minecraft mc, FogSheets.View view, float inset) {
      if (sheet == null) {
         sheet = new VertexBuffer(VertexBuffer.Usage.DYNAMIC);
      }
      each(mc.level, view, (band, flat, settings, shape) -> {
         if (!settings.test((name, v) -> { })) {
            return;
         }
         BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.PARTICLE);
         shape.accept((x, y, z, along, up, far, edge, column, row) -> buffer.addVertex(x, y, z)
               .setUv((float) column / FogSheets.COLUMNS, (band + Mth.clamp(FogSheets.band(flat, row, up), inset, 1.0F - inset)) / FogSheets.BANDS)
               .setColor(1.0F, 1.0F, 1.0F, 1.0F).setLight(LightTexture.FULL_SKY));
         MeshData mesh = buffer.build();
         if (mesh == null) {
            return;
         }
         sheet.bind();
         sheet.upload(mesh);
         for (int i = 0; i < (band == HEART && view.open <= 0.0F ? SHARES + 1 : SHARES); i++) {
            RenderSystem.setShaderTexture(0, shares[i].getColorTextureId());
            sheet.drawWithShader(RenderSystem.getModelViewMatrix(), RenderSystem.getProjectionMatrix(), RenderSystem.getShader());
         }
         VertexBuffer.unbind();
      });
   }

   /** The sheets as particles wearing the painted picture, in one go. */
   private static void wear(Minecraft mc, FogSheets.View view) {
      if (paintedView == null) {
         return;
      }
      RenderSystem.setShader(GameRenderer::getParticleShader);
      RenderSystem.setShaderTexture(0, painted.getColorTextureId());
      mc.gameRenderer.lightTexture().turnOnLightLayer();
      float inset = 0.5F / PAINT_BAND;
      if (paintedShares) {
         wearShares(mc, view, inset);
      } else {
         wearWhole(mc, view, inset);
      }
      // the storm within meets the land, not the wall: close by, the land's depth is kept for it first, or the wall stays out
      if (!NO_DEPTH && within <= 0.995F && (within <= 0.004F || FogInside.keepLand(mc.getMainRenderTarget()))) {
         RenderSystem.setShaderTexture(0, (paintedShares ? grained : solid).getColorTextureId());
         RenderSystem.colorMask(false, false, false, false);
         RenderSystem.depthMask(true);
         BufferBuilder unseen = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.PARTICLE);
         each(mc.level, view, (band, flat, settings, shape) -> {
            if (band == HEART && settings.test((name, v) -> { })) {
               shape.accept((x, y, z, along, up, far, edge, column, row) -> unseen.addVertex(x, y, z)
                     .setUv((float) column / FogSheets.COLUMNS, Mth.clamp(FogSheets.band(false, row, up), inset, 1.0F - inset))
                     .setColor(1.0F, 1.0F, 1.0F, 1.0F).setLight(LightTexture.FULL_SKY));
            }
         });
         draw(unseen);
         RenderSystem.depthMask(false);
         RenderSystem.colorMask(true, true, true, true);
      }
      mc.gameRenderer.lightTexture().turnOffLightLayer();
   }

   private static void wearWhole(Minecraft mc, FogSheets.View view, float inset) {
      BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.PARTICLE);
      each(mc.level, view, (band, flat, settings, shape) -> {
         if (settings.test((name, v) -> { })) {
            shape.accept((x, y, z, along, up, far, edge, column, row) -> buffer.addVertex(x, y, z)
                  .setUv((float) column / FogSheets.COLUMNS, (band + Mth.clamp(FogSheets.band(flat, row, up), inset, 1.0F - inset)) / FogSheets.BANDS)
                  .setColor(1.0F, 1.0F, 1.0F, 1.0F).setLight(LightTexture.FULL_SKY));
         }
      });
      draw(buffer);
   }

   /** Without our shader: the same sheets with a still picture that only drifts; the fades are left to the points. */
   private static void plain(Minecraft mc, FogSheets.View view, float partial) {
      if (!stillMade) {
         stillMade = true;
         picture(STILL, FogSheets.plain(), FogSheets.PLAIN_WIDE, FogSheets.PLAIN_BAND * FogSheets.BANDS, false);
      }
      boolean lit = shaderPack();
      RenderSystem.setShader(GameRenderer::getParticleShader);
      RenderSystem.setShaderTexture(0, STILL);
      mc.gameRenderer.lightTexture().turnOnLightLayer();
      float[] light = lit ? new float[]{1.0F, 1.0F, 1.0F} : light(mc.level, partial), air = RenderSystem.getShaderFogColor();
      BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.PARTICLE);
      float inset = 0.5F / FogSheets.PLAIN_BAND;
      each(mc.level, view, (band, flat, settings, shape) -> {
         float[] now = new float[3];
         if (settings.test((name, v) -> {
            switch (name) {
               case "Shape" -> now[0] = band < FogSheets.LAYERS.length ? v[3] / FogSheets.LAYERS[band].opacity() : v[3];
               case "Motion" -> now[1] = v[1] * view.time / FogSheets.TILE;
               case "Gap" -> now[2] = v[0];
               default -> { }
            }
         })) {
            shape.accept((x, y, z, along, up, far, edge, column, row) -> {
               float alpha = now[0] * FogSheets.plainFade(view, along, far, edge, now[2]), haze = FogSheets.smooth(0.05, 0.85, far) * 0.85F;
               buffer.addVertex(x, y, z).setUv((along / FogSheets.TILE + now[1]) * 0.5F, (band + Mth.clamp(FogSheets.band(flat, row, up), inset, 1.0F - inset)) / FogSheets.BANDS)
                     .setColor(Mth.lerp(haze, light[0], air[0]), Mth.lerp(haze, light[1], air[1]), Mth.lerp(haze, light[2], air[2]), alpha)
                     .setLight(lit ? LightTexture.FULL_SKY : LightTexture.FULL_BRIGHT);
            });
         }
      });
      draw(buffer);
      mc.gameRenderer.lightTexture().turnOffLightLayer();
   }

   private static void draw(BufferBuilder buffer) {
      MeshData mesh = buffer.build();
      if (mesh != null) {
         BufferUploader.drawWithShader(mesh);
      }
   }

   /** The top of the ground at a column, looked up at most every two seconds: under leaves and trunks, on top of water. */
   private static float ground(ClientLevel level, int x, int z) {
      x &= ~1; // every second block is fine enough for mist
      z &= ~1;
      long key = BlockPos.asLong(x, 0, z), tick = level.getGameTime();
      int slot = (int) (key * 0x9E3779B97F4A7C15L >>> 50);
      if (GROUND_KEY[slot] == key && tick - GROUND_AT[slot] < 40 && tick >= GROUND_AT[slot]) {
         return GROUND[slot];
      }
      float y;
      if (!level.hasChunk(x >> 4, z >> 4)) {
         y = Terrain.height(x, z) + 1;
      } else {
         int top = level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z);
         BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
         for (int n = 0; n < 32; n++) {
            BlockState state = level.getBlockState(pos.set(x, top - 1, z));
            if (!state.is(BlockTags.LEAVES) && !state.is(BlockTags.LOGS) && (state.blocksMotion() || !state.getFluidState().isEmpty())) {
               break;
            }
            top--;
         }
         y = top;
      }
      GROUND[slot] = y;
      GROUND_KEY[slot] = key;
      GROUND_AT[slot] = tick;
      return y;
   }

   private static void makeNoise() {
      if (!noiseMade) {
         noiseMade = true;
         picture(NOISE, FogSheets.noise(), FogSheets.NOISE, FogSheets.NOISE, true);
      }
   }

   private static void picture(ResourceLocation name, int[] pixels, int wide, int high, boolean smaller) {
      NativeImage image = new NativeImage(wide, high, false);
      for (int i = 0; i < pixels.length; i++) {
         image.setPixelRGBA(i % wide, i / wide, pixels[i]);
      }
      DynamicTexture texture = new DynamicTexture(image);
      Minecraft.getInstance().getTextureManager().register(name, texture);
      texture.bind();
      GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL11.GL_REPEAT);
      GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL11.GL_REPEAT);
      if (smaller) {
         GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL12.GL_TEXTURE_MAX_LEVEL, 5);
         GL11.glTexParameterf(GL11.GL_TEXTURE_2D, GL12.GL_TEXTURE_MAX_LOD, 5.0F);
         GL30.glGenerateMipmap(GL11.GL_TEXTURE_2D);
         // the sheets are mostly seen at a slant: without this the far parts smear into streaks
         if (org.lwjgl.opengl.GL.getCapabilities().GL_EXT_texture_filter_anisotropic) {
            GL11.glTexParameterf(GL11.GL_TEXTURE_2D, 0x84FE, 8.0F);
         }
      }
      texture.setFilter(true, smaller);
   }
}
