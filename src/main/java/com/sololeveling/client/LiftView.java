package com.sololeveling.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.sololeveling.Net;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

/**
 * The shaft going by while the lift moves: a round wall of the game's own stone drawn close outside the standing car,
 * scrolling up. Brick and cellar at the top, frost and scorched stone further down, crystal and dark near the bottom.
 * With the game's distortion effects turned off it stands still, for hunters the movement makes ill.
 */
final class LiftView {
   private static final int SIDES = 32, DOWN = 26, UP = 14;
   private static final double RADIUS = 5.4;
   private static final float SPEED = 0.42F; // blocks a tick at full speed
   private static int floor, whole, car;
   private static long began = -1;

   private LiftView() {
   }

   static void ride(Net.LiftRide ride) {
      Minecraft mc = Minecraft.getInstance();
      floor = ride.floor();
      whole = ride.ticks();
      car = ride.y();
      began = whole > 0 && mc.level != null ? mc.level.getGameTime() : -1;
   }

   /** How far the car has come after t of its ticks: it starts and stops gently. */
   private static float travelled(float t, float whole) {
      float ease = 30.0F, end = whole - t;
      return SPEED * (t < ease ? t * t / (2.0F * ease) : end < ease ? whole - ease - end * end / (2.0F * ease) : t - ease / 2.0F);
   }

   private static int dice(int a, int b) {
      int h = a * 374761393 + b * 668265263;
      h = (h ^ h >>> 13) * 1274126177;
      return Math.floorMod(h ^ h >>> 16, 100);
   }

   private static String stone(int side, int row, int floor) {
      int p = dice(side, row), rib = Math.floorMod(row, 8);
      if (rib == 0) {
         return floor > 30 ? "crying_obsidian" : "cut_copper";
      }
      if (rib == 4 && side % 8 == 0) {
         return floor > 30 ? "amethyst_block" : "pearlescent_froglight_side";
      }
      if (floor <= 10) {
         return p < 12 ? "cracked_deepslate_bricks" : p < 20 ? "mossy_stone_bricks" : p < 50 ? "stone_bricks" : "deepslate_bricks";
      }
      if (floor <= 20) {
         return p < 20 ? "packed_ice" : p < 32 ? "blue_ice" : p < 60 ? "cobbled_deepslate" : "deepslate_bricks";
      }
      if (floor <= 30) {
         return p < 14 ? "magma" : p < 40 ? "blackstone" : p < 60 ? "smooth_basalt" : "polished_blackstone_bricks";
      }
      return p < 34 ? "amethyst_block" : p < 52 ? "crying_obsidian" : p < 80 ? "obsidian" : "deepslate_tiles";
   }

   static void render(RenderLevelStageEvent event) {
      Minecraft mc = Minecraft.getInstance();
      if (began < 0 || event.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES || mc.level == null || mc.player == null) {
         return;
      }
      float t = mc.level.getGameTime() - began + event.getPartialTick().getGameTimeDeltaPartialTick(false);
      if (t < 0 || t > whole + 40 || mc.level.dimension() != net.minecraft.world.level.Level.OVERWORLD || Math.abs(mc.player.getX()) > 8 || Math.abs(mc.player.getZ()) > 8) {
         began = -1;
         return;
      }
      float gone = mc.options.screenEffectScale().get() <= 0.0 ? 0.0F : travelled(Math.min(t, whole), whole);
      int first = Mth.floor(gone);
      Vec3 cam = event.getCamera().getPosition();
      PoseStack pose = event.getPoseStack();
      pose.pushPose();
      pose.translate(0.5 - cam.x, car - cam.y, 0.5 - cam.z);
      MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
      RenderType type = RenderType.entitySolid(InventoryMenu.BLOCK_ATLAS);
      VertexConsumer out = buffers.getBuffer(type);
      var atlas = mc.getTextureAtlas(InventoryMenu.BLOCK_ATLAS);
      for (int row = -DOWN; row < UP; row++) {
         // this row of the wall, counted down the shaft, and where it is just now
         int id = row - first;
         float y0 = row + (gone - first), y1 = y0 + 1.0F;
         for (int side = 0; side < SIDES; side++) {
            String name = stone(side, id, floor);
            TextureAtlasSprite s = atlas.apply(ResourceLocation.withDefaultNamespace("block/" + name));
            double a0 = Math.PI * 2 * side / SIDES, a1 = Math.PI * 2 * (side + 1) / SIDES;
            float x0 = (float)(Math.cos(a0) * RADIUS), z0 = (float)(Math.sin(a0) * RADIUS), x1 = (float)(Math.cos(a1) * RADIUS), z1 = (float)(Math.sin(a1) * RADIUS);
            float nx = (float)-Math.cos((a0 + a1) / 2), nz = (float)-Math.sin((a0 + a1) / 2);
            // the car's own lamp reaches the wall beside it and fades above and below; the lights in the wall are lit
            boolean lit = name.startsWith("pearlescent") || name.equals("magma") || name.equals("amethyst_block") && Math.floorMod(id, 8) == 4;
            int light = lit ? LightTexture.FULL_BRIGHT : LightTexture.pack(Math.clamp(12 - (int)(Math.abs(y0 - 2) * 0.6F), 2, 12), 0);
            vertex(out, pose, x1, y1, z1, s.getU1(), s.getV0(), light, nx, nz);
            vertex(out, pose, x0, y1, z0, s.getU0(), s.getV0(), light, nx, nz);
            vertex(out, pose, x0, y0, z0, s.getU0(), s.getV1(), light, nx, nz);
            vertex(out, pose, x1, y0, z1, s.getU1(), s.getV1(), light, nx, nz);
         }
      }
      // the dark below and above
      TextureAtlasSprite dark = atlas.apply(ResourceLocation.withDefaultNamespace("block/black_concrete"));
      for (float y : new float[] {-DOWN + 1.0F, UP - 1.0F}) {
         float r = (float)RADIUS;
         float[][] corners = y < 0 ? new float[][] {{-r, -r}, {-r, r}, {r, r}, {r, -r}} : new float[][] {{-r, -r}, {r, -r}, {r, r}, {-r, r}};
         for (float[] c : corners) {
            out.addVertex(pose.last(), c[0], y, c[1]).setColor(0xFF000000).setUv(c[0] < 0 ? dark.getU0() : dark.getU1(), c[1] < 0 ? dark.getV0() : dark.getV1())
               .setOverlay(OverlayTexture.NO_OVERLAY).setLight(0).setNormal(pose.last(), 0, y < 0 ? 1 : -1, 0);
         }
      }
      buffers.endBatch(type);
      pose.popPose();
   }

   private static void vertex(VertexConsumer out, PoseStack pose, float x, float y, float z, float u, float v, int light, float nx, float nz) {
      out.addVertex(pose.last(), x, y, z).setColor(-1).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose.last(), nx, 0, nz);
   }
}
