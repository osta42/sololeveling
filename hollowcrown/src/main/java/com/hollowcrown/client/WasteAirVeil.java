package com.hollowcrown.client;

import com.hollowcrown.HollowCrown;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/**
 * A storm's body: a few dozen wide, soft swathes of ash that run with the wind over the open ground. They carry the
 * storm where a shader pack leaves the game's fog out. Plain blended quads, farthest first, that write no depth.
 */
final class WasteAirVeil {
   private static final ResourceLocation PICTURE = ResourceLocation.fromNamespaceAndPath(HollowCrown.MODID, "textures/environment/ash_veil.png");
   private static final int MOST = 34;
   private static final double NEAR = 5, FAR = 44;
   /** The game's shader drops every point under a tenth before this share is applied, so the soft rims stay soft. */
   private static final float SHARE = 0.34F;
   private static final RandomSource RANDOM = RandomSource.create();
   private static final List<Puff> PUFFS = new ArrayList<>();

   private static final class Puff {
      double x, y, z, xo, yo, zo, away;
      float wide, tall, shade, quick;
      int age, life, part;
      boolean flip;
   }

   private WasteAirVeil() {
   }

   static void clear() {
      PUFFS.clear();
   }

   /** `amount`: how many of them, 0 to 1. */
   static void tick(ClientLevel level, Vec3 cam, float amount) {
      for (int i = PUFFS.size() - 1; i >= 0; i--) {
         Puff p = PUFFS.get(i);
         p.xo = p.x;
         p.yo = p.y;
         p.zo = p.z;
         p.x += WasteAir.windX * p.quick;
         p.z += WasteAir.windZ * p.quick;
         double ground = ground(level, p.x, p.z);
         p.y += Mth.clamp(ground + p.tall * 0.55 - p.y, -0.12, 0.12); // it follows the land
         if (++p.age >= p.life) {
            PUFFS.remove(i);
         }
      }
      if (PUFFS.size() < Math.round(MOST * amount) && RANDOM.nextInt(3) > 0) {
         Puff p = new Puff();
         p.life = 70 + RANDOM.nextInt(60);
         p.quick = 0.7F + 0.4F * RANDOM.nextFloat();
         double a = RANDOM.nextDouble() * Math.PI * 2, far = NEAR + (FAR - NEAR) * Math.sqrt(RANDOM.nextDouble()), back = Math.min(26, 0.5 * p.life * p.quick * Math.hypot(WasteAir.windX, WasteAir.windZ));
         double wind = Math.atan2(WasteAir.windZ, WasteAir.windX);
         p.x = p.xo = cam.x + far * Math.cos(a) - back * Math.cos(wind);
         p.z = p.zo = cam.z + far * Math.sin(a) - back * Math.sin(wind);
         p.wide = 7 + 8 * RANDOM.nextFloat();
         p.tall = p.wide * (0.42F + 0.2F * RANDOM.nextFloat());
         double ground = ground(level, p.x, p.z);
         p.y = p.yo = ground + p.tall * 0.55 + 3 * RANDOM.nextDouble() * RANDOM.nextDouble();
         p.shade = 0.86F + 0.34F * RANDOM.nextFloat();
         p.flip = RANDOM.nextBoolean();
         p.part = RANDOM.nextInt(4);
         if (Math.abs(ground - cam.y) < 40) { // none in a hollow far below, none where the land is not there yet
            PUFFS.add(p);
         }
      }
   }

   private static double ground(ClientLevel level, double x, double z) {
      int bx = Mth.floor(x), bz = Mth.floor(z);
      return level.hasChunk(bx >> 4, bz >> 4) ? level.getHeight(Heightmap.Types.MOTION_BLOCKING, bx, bz) : -1000;
   }

   static void draw(Camera camera, float partial, float[] colour) {
      if (PUFFS.isEmpty()) {
         return;
      }
      Vec3 cam = camera.getPosition();
      for (Puff p : PUFFS) {
         p.away = Math.sqrt(cam.distanceToSqr(Mth.lerp(partial, p.xo, p.x), Mth.lerp(partial, p.yo, p.y), Mth.lerp(partial, p.zo, p.z)));
      }
      PUFFS.sort(Comparator.comparingDouble((Puff p) -> -p.away));
      RenderSystem.enableDepthTest();
      RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
      RenderSystem.setShaderTexture(0, PICTURE);
      RenderSystem.setShaderColor(1, 1, 1, SHARE);
      BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
      Vector3f left = camera.getLeftVector();
      float along = (float) Math.sqrt(left.x() * left.x() + left.z() * left.z()), lx = left.x() / along, lz = left.z() / along;
      for (Puff p : PUFFS) {
         // gone before the eye passes through it, and not yet there far out
         float alpha = Math.min(1, Math.min(p.age + partial, p.life - p.age - partial) / 22F) * (float) (WasteAirClock.smooth(3, 11, p.away) * (1 - WasteAirClock.smooth(38, 62, p.away)));
         if (alpha < 0.02F) {
            continue;
         }
         float x = (float) (Mth.lerp(partial, p.xo, p.x) - cam.x), y = (float) (Mth.lerp(partial, p.yo, p.y) - cam.y), z = (float) (Mth.lerp(partial, p.zo, p.z) - cam.z);
         float r = Math.min(1, colour[0] * p.shade), g = Math.min(1, colour[1] * p.shade), b = Math.min(1, colour[2] * p.shade);
         float u0 = (p.part & 1) * 0.5F, u1 = u0 + 0.5F, v0 = (p.part >> 1) * 0.5F, v1 = v0 + 0.5F, wx = lx * p.wide / 2, wz = lz * p.wide / 2, h = p.tall / 2;
         if (p.flip) {
            float swap = u0;
            u0 = u1;
            u1 = swap;
         }
         buffer.addVertex(x - wx, y - h, z - wz).setUv(u0, v1).setColor(r, g, b, alpha);
         buffer.addVertex(x + wx, y - h, z + wz).setUv(u1, v1).setColor(r, g, b, alpha);
         buffer.addVertex(x + wx, y + h, z + wz).setUv(u1, v0).setColor(r, g, b, alpha);
         buffer.addVertex(x - wx, y + h, z - wz).setUv(u0, v0).setColor(r, g, b, alpha);
      }
      MeshData mesh = buffer.build();
      if (mesh != null) {
         BufferUploader.drawWithShader(mesh);
      }
   }
}
