package com.sololeveling.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.sololeveling.HallMath;
import com.sololeveling.Net;
import com.sololeveling.Pocket;
import com.sololeveling.Ride;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

/**
 * The lift as it is seen. For those in the car, the shaft goes by, down or up. For everyone in the basement: the gate
 * slides, the wheels over the car turn, the chains run, and the hand of the great dial goes to the floor the car is at.
 */
final class LiftView {
   private static final int SIDES = 32, DOWN = 26, UP = 14;
   private static final double RADIUS = 5.4;
   private static final float SPEED = 0.42F; // blocks a tick at full speed
   private static final int OPEN = 0, SHUTTING = 1, SINKING = 2, RISING = 3, OPENING = 4;
   private static int phase, floor, whole, depth;
   private static BlockPos car;
   private static long began = -1;
   private static boolean rider;
   /** Where the great dial's hand is, and how far the wheels have turned. */
   private static float hand = -1, wheels, handSpeed;
   private static float seen;

   private LiftView() {
   }

   static void ride(Net.LiftRide ride) {
      Minecraft mc = Minecraft.getInstance();
      if (mc.level == null || mc.player == null) {
         return;
      }
      phase = ride.phase();
      floor = ride.floor();
      whole = ride.ticks();
      depth = ride.depth();
      car = ride.car();
      began = mc.level.getGameTime();
      double x = mc.player.getX() - car.getX() - 0.5, z = mc.player.getZ() - car.getZ() - 0.5;
      rider = (phase == SINKING || phase == RISING) && x * x + z * z < 5.0 * 5.0 && Math.abs(mc.player.getY() - car.getY() - 1) < 4;
      if (hand < 0) {
         hand = depth;
      }
      DeepArt.ready("dial", "gate", "winch", "car");
      com.sololeveling.FloorPlan plan = phase == SINKING ? com.sololeveling.FloorPlan.of(floor) : null;
      if (plan != null) {
         for (String shape : plan.shapes()) {
            DeepArt.ready("f" + com.sololeveling.FloorPlan.two(floor) + "/" + shape);
         }
      }
      if (phase == SINKING && floor == 10) {
         DeepArt.ready("theatre", "surgeon", "strike");
      } else if (phase == SINKING && floor == 20) {
         DeepArt.ready("cathedral", "bed", "knight", "risen", "void", "cable", "feed0", "feed1", "feed2", "feed3", "spike0", "spike1", "spike2", "spike3", "hand", "lance", "anchor0", "anchor1", "anchor2", "anchor3");
      }
   }

   static void clear() {
      began = -1;
      phase = OPEN;
      rider = false;
      hand = -1;
      car = null;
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
         return floor > 15 ? "crying_obsidian" : "cut_copper";
      }
      if (rib == 4 && side % 8 == 0) {
         return floor > 15 ? "amethyst_block" : "pearlescent_froglight_side";
      }
      if (floor <= 9) {
         return p < 12 ? "cracked_deepslate_bricks" : p < 20 ? "mossy_stone_bricks" : p < 50 ? "stone_bricks" : "deepslate_bricks";
      }
      if (floor == 10) {
         return p < 20 ? "cut_copper" : p < 34 ? "spruce_planks" : p < 70 ? "polished_blackstone_bricks" : "deepslate_tiles";
      }
      if (floor <= 13) {
         return p < 20 ? "packed_ice" : p < 32 ? "blue_ice" : p < 60 ? "cobbled_deepslate" : "deepslate_bricks";
      }
      if (floor <= 15) {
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
      if (t < 0 || mc.player.distanceToSqr(car.getX(), car.getY(), car.getZ()) > 90.0 * 90.0) {
         clear();
         return;
      }
      boolean basement = mc.level.dimension() == Level.OVERWORLD;
      if (basement) {
         basement(mc, event, t);
      } else if (!Pocket.is(mc.level)) {
         clear();
         return;
      }
      if (rider && t < whole + 30) {
         shaft(mc, event, t);
      }
   }

   /** What moves in the basement for everyone to see. */
   private static void basement(Minecraft mc, RenderLevelStageEvent event, float t) {
      float now = mc.level.getGameTime() + event.getPartialTick().getGameTimeDeltaPartialTick(false), dt = Math.clamp(now - seen, 0.0F, 4.0F);
      seen = now;
      boolean moving = phase == SINKING && t < whole;
      // the hand follows the car down, a little late and a little springy, and comes home to the world's depth
      float at = phase == SINKING ? floor * Math.clamp(travelled(Math.min(t, whole), whole) / travelled(whole, whole), 0.0F, 1.0F) : depth;
      handSpeed += ((at - hand) * 0.02F - handSpeed * 0.16F) * dt;
      hand += handSpeed * dt;
      float speed = moving ? Math.min(1, Math.min(t, whole - t) / 30.0F) : 0;
      wheels += speed * 7.0F * dt;
      Vec3 cam = event.getCamera().getPosition();
      PoseStack pose = event.getPoseStack();
      MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
      DeepArt.Shape dial = DeepArt.shape("dial"), gate = DeepArt.shape("gate"), winch = DeepArt.shape("winch");
      if (dial != null) {
         pose.pushPose();
         pose.translate(car.getX() + 0.5 - cam.x, car.getY() + 8.5 - cam.y, car.getZ() - 22 + 0.02 - cam.z);
         DeepArt.Pose p = new DeepArt.Pose(dial.skin).turn("hand", 0, 0, (float)-Math.toDegrees(HallMath.angle(hand)));
         DeepArt.draw(dial, p, pose, buffers, LightTexture.pack(12, 0), OverlayTexture.NO_OVERLAY);
         buffers.endBatch(dial.type);
         pose.popPose();
      }
      if (winch != null) {
         pose.pushPose();
         pose.translate(car.getX() + 0.5 - cam.x, car.getY() + 17.2 - cam.y, car.getZ() + 0.5 - cam.z);
         DeepArt.Pose p = new DeepArt.Pose(winch.skin).turn("wheel-1", wheels, 0, 0).turn("wheel1", -wheels, 0, 0).turn("wheel-1b", 0, 0, wheels).turn("wheel1b", 0, 0, -wheels);
         DeepArt.draw(winch, p, pose, buffers, LightTexture.pack(11, 0), OverlayTexture.NO_OVERLAY);
         buffers.endBatch(winch.type);
         pose.popPose();
      }
      // the gate: the server's bars stand in it while it is shut
      float up = phase == SHUTTING ? 1 - DeepArt.ramp(t, 0, Ride.SLIDE) : phase == OPENING ? DeepArt.ramp(t, 0, Ride.SLIDE) : phase == SINKING ? 0 : 1;
      if (gate != null) {
         pose.pushPose();
         pose.translate(car.getX() + 0.5 - cam.x, car.getY() + 1 + 2.75 * up - cam.y, car.getZ() + 4.5 - cam.z);
         DeepArt.Pose p = new DeepArt.Pose(gate.skin);
         // raised, it is folded behind the car's lintel
         p.size("root", 1, 1 - 0.72F * up, 1);
         int light = LevelRenderer.getLightColor(mc.level, car.offset(0, 2, 5));
         DeepArt.draw(gate, p, pose, buffers, light, OverlayTexture.NO_OVERLAY);
         buffers.endBatch(gate.type);
         pose.popPose();
      }
      if (moving) {
         chains(mc, pose, buffers, cam);
      }
   }

   /** Links running over the four chains the car hangs from. */
   private static void chains(Minecraft mc, PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam) {
      RenderType type = RenderType.entityCutoutNoCull(InventoryMenu.BLOCK_ATLAS);
      VertexConsumer out = buffers.getBuffer(type);
      TextureAtlasSprite s = mc.getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(ResourceLocation.withDefaultNamespace("block/chain"));
      pose.pushPose();
      pose.translate(car.getX() + 0.5 - cam.x, car.getY() + 6 - cam.y, car.getZ() + 0.5 - cam.z);
      float run = wheels * 0.03F;
      for (int c = 0; c < 4; c++) {
         float cx = c == 0 ? 2 : c == 1 ? -2 : 0, cz = c == 2 ? 2 : c == 3 ? -2 : 0, off = (c & 1) == 0 ? run - Mth.floor(run) : 1 - (run - Mth.floor(run));
         for (int y = 0; y < 11; y++) {
            for (int k = 0; k < 2; k++) {
               float w = 0.14F, x = k == 0 ? w : 0, z = k == 0 ? 0 : w, y0 = y + off, y1 = y0 + 1, u0 = k == 0 ? s.getU(0) : s.getU(3 / 16.0F), u1 = k == 0 ? s.getU(3 / 16.0F) : s.getU(6 / 16.0F);
               int light = LightTexture.pack(10, 0);
               vertex(out, pose, cx - x, y1, cz - z, u0, s.getV0(), light, 0, 1);
               vertex(out, pose, cx - x, y0, cz - z, u0, s.getV1(), light, 0, 1);
               vertex(out, pose, cx + x, y0, cz + z, u1, s.getV1(), light, 0, 1);
               vertex(out, pose, cx + x, y1, cz + z, u1, s.getV0(), light, 0, 1);
            }
         }
      }
      buffers.endBatch(type);
      pose.popPose();
   }

   private static void shaft(Minecraft mc, RenderLevelStageEvent event, float t) {
      float gone = mc.options.screenEffectScale().get() <= 0.0 ? 0.0F : travelled(Math.min(t, whole), whole);
      if (phase == RISING) {
         gone = -gone;
      }
      int first = Mth.floor(gone);
      Vec3 cam = event.getCamera().getPosition();
      PoseStack pose = event.getPoseStack();
      pose.pushPose();
      pose.translate(car.getX() + 0.5 - cam.x, car.getY() - cam.y, car.getZ() + 0.5 - cam.z);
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
      TextureAtlasSprite black = atlas.apply(ResourceLocation.withDefaultNamespace("block/black_concrete"));
      for (float y : new float[] {-DOWN + 1.0F, UP - 1.0F}) {
         float r = (float)RADIUS;
         float[][] corners = y < 0 ? new float[][] {{-r, -r}, {-r, r}, {r, r}, {r, -r}} : new float[][] {{-r, -r}, {r, -r}, {r, r}, {-r, r}};
         for (float[] c : corners) {
            out.addVertex(pose.last(), c[0], y, c[1]).setColor(0xFF000000).setUv(c[0] < 0 ? black.getU0() : black.getU1(), c[1] < 0 ? black.getV0() : black.getV1())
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
