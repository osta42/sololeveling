package com.sololeveling.client;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.sololeveling.SculptSkin;
import com.sololeveling.SoloLeveling;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/** Draws the descent's shapes ({@link SculptSkin}): bones turned by a {@link Pose}, painted from the shape's own picture. */
final class DeepArt {
   /** How each bone stands, over how it was made. Angles in degrees, moves in the shape's blocks. */
   static final class Pose {
      final float[] v;
      /** 0 as painted, 1 its lights out, 2 its lights gone, 3 not there. */
      final byte[] mode;
      final boolean[] moved;
      private final SculptSkin skin;

      Pose(SculptSkin skin) {
         this.skin = skin;
         this.v = new float[skin.parts.size() * 9];
         this.mode = new byte[skin.parts.size()];
         this.moved = new boolean[skin.parts.size()];
         for (int i = 0; i < skin.parts.size(); i++) {
            this.v[i * 9 + 6] = this.v[i * 9 + 7] = this.v[i * 9 + 8] = 1.0F;
         }
      }

      private int at(String bone) {
         int i = this.skin.index(bone);
         if (i >= 0) {
            this.moved[i] = true;
         }
         return i;
      }

      Pose turn(String bone, float x, float y, float z) {
         int i = this.at(bone);
         if (i >= 0) {
            this.v[i * 9] += x;
            this.v[i * 9 + 1] += y;
            this.v[i * 9 + 2] += z;
         }
         return this;
      }

      Pose move(String bone, float x, float y, float z) {
         int i = this.at(bone);
         if (i >= 0) {
            this.v[i * 9 + 3] += x;
            this.v[i * 9 + 4] += y;
            this.v[i * 9 + 5] += z;
         }
         return this;
      }

      Pose size(String bone, float x, float y, float z) {
         int i = this.at(bone);
         if (i >= 0) {
            this.v[i * 9 + 6] *= x;
            this.v[i * 9 + 7] *= y;
            this.v[i * 9 + 8] *= z;
         }
         return this;
      }

      Pose mode(String bone, int mode) {
         int i = this.skin.index(bone);
         if (i >= 0) {
            this.mode[i] = (byte)mode;
         }
         return this;
      }

      Pose hide(String bone) {
         return this.mode(bone, 3);
      }
   }

   /** A shape on the graphics card's side: null until it has been worked out. */
   static final class Shape {
      final SculptSkin skin;
      final RenderType type;

      Shape(SculptSkin skin, ResourceLocation picture) {
         this.skin = skin;
         this.type = RenderType.entitySolid(picture);
      }
   }

   private static final Map<String, CompletableFuture<SculptSkin>> MAKING = new HashMap<>();
   private static final Map<String, Shape> MADE = new HashMap<>();

   private DeepArt() {
   }

   /** Starts working a shape out, so it is ready when it is first seen. */
   static void ready(String... names) {
      for (String name : names) {
         MAKING.computeIfAbsent(name, n -> CompletableFuture.supplyAsync(() -> SculptSkin.of(n), net.minecraft.Util.backgroundExecutor()));
      }
   }

   static Shape shape(String name) {
      Shape shape = MADE.get(name);
      if (shape != null) {
         return shape;
      }
      ready(name);
      CompletableFuture<SculptSkin> making = MAKING.get(name);
      if (!making.isDone()) {
         return null;
      }
      SculptSkin skin = making.join();
      NativeImage image = new NativeImage(skin.width, skin.height, false);
      for (int y = 0; y < skin.height; y++) {
         for (int x = 0; x < skin.width; x++) {
            int c = skin.pixels[y * skin.width + x];
            image.setPixelRGBA(x, y, c & 0xFF00FF00 | c >> 16 & 255 | (c & 255) << 16);
         }
      }
      ResourceLocation id = ResourceLocation.fromNamespaceAndPath(SoloLeveling.MODID, "sculpt/" + name);
      Minecraft.getInstance().getTextureManager().register(id, new DynamicTexture(image));
      shape = new Shape(skin, id);
      MADE.put(name, shape);
      return shape;
   }

   private static Matrix4f place(SculptSkin.Part part, float[] v, int i, Matrix4f parent) {
      int k = i * 9;
      Matrix4f m = new Matrix4f(parent).translate(part.x() + v[k + 3], part.y() + v[k + 4], part.z() + v[k + 5]);
      float rad = (float)(Math.PI / 180.0);
      if (v[k + 1] != 0) {
         m.rotateY(v[k + 1] * rad);
      }
      if (v[k] != 0) {
         m.rotateX(v[k] * rad);
      }
      if (v[k + 2] != 0) {
         m.rotateZ(v[k + 2] * rad);
      }
      if (v[k + 6] != 1 || v[k + 7] != 1 || v[k + 8] != 1) {
         m.scale(v[k + 6], v[k + 7], v[k + 8]);
      }
      return m.translate(-part.x(), -part.y(), -part.z());
   }

   /** How a hall's parts are lit: each by the light at its own middle. */
   interface Light {
      int at(float x, float y, float z, int part);
   }

   static void draw(Shape shape, Pose p, PoseStack stack, MultiBufferSource buffers, int light, int overlay) {
      draw(shape, p, stack, buffers, (x, y, z, part) -> light, overlay, false, null);
   }

   /** As above, for what stands in the world and is drawn there frame after frame: kept on the graphics card where that is quicker. */
   static void drawKept(Shape shape, Pose p, PoseStack stack, MultiBufferSource buffers, int light, int overlay) {
      draw(shape, p, stack, buffers, (x, y, z, part) -> light, overlay, false, DeepBake.thing(shape, light, overlay, p.mode));
   }

   /**
    * Draws a shape. {@code still} is for the halls: parts behind the eye, and faces turned away from it, are left out.
    * The camera sits at the origin of the space entities are drawn in.
    */
   static void draw(Shape shape, Pose p, PoseStack stack, MultiBufferSource buffers, Light lights, int overlay, boolean still) {
      draw(shape, p, stack, buffers, lights, overlay, still, still ? DeepBake.hall(shape) : null);
   }

   private static void draw(Shape shape, Pose p, PoseStack stack, MultiBufferSource buffers, Light lights, int overlay, boolean still, DeepBake.Hall kept) {
      boolean baked = kept != null;
      boolean[] living = baked ? DeepBake.draw(kept, p, stack.last().pose(), lights) : null;
      // from the sun or the moon nothing is behind the eye or turned away from it
      boolean seen = still && !(baked && DeepBake.shadowPass());
      java.util.List<Integer> alone = new java.util.ArrayList<>(), aloneLight = new java.util.ArrayList<>();
      java.util.List<Matrix4f> where = new java.util.ArrayList<>();
      VertexConsumer out = buffers.getBuffer(shape.type);
      SculptSkin skin = shape.skin;
      Matrix4f base = stack.last().pose();
      Matrix3f baseNormal = stack.last().normal();
      int n = skin.parts.size();
      Matrix4f[] own = new Matrix4f[n];
      boolean[] gone = new boolean[n];
      Vector3f look = Minecraft.getInstance().gameRenderer.getMainCamera().getLookVector(), mid = new Vector3f(), nv = new Vector3f();
      for (int i = 0; i < n; i++) {
         SculptSkin.Part part = skin.parts.get(i);
         gone[i] = p.mode[i] == 3 || part.parent() >= 0 && gone[part.parent()];
         own[i] = place(part, p.v, i, part.parent() < 0 ? new Matrix4f() : own[part.parent()]);
         float[] f = part.faces();
         if (gone[i] || f.length == 0 || baked && !living[i]) {
            continue;
         }
         Matrix4f m = new Matrix4f(base).mul(own[i]);
         m.transformPosition(part.cx(), part.cy(), part.cz(), mid);
         float scale = (float)Math.cbrt(Math.abs(m.determinant3x3()));
         if (seen && mid.dot(look) < -part.radius() * scale - 1.0F) {
            continue;
         }
         own[i].transformPosition(part.cx(), part.cy(), part.cz(), nv);
         int light = lights.at(nv.x, nv.y, nv.z, i);
         if (baked && DeepBake.alone(f)) {
            alone.add(i);
            where.add(m);
            aloneLight.add(light);
            continue;
         }
         Matrix3f nm = new Matrix3f(baseNormal).mul(own[i].normal(new Matrix3f()));
         int lit = LightTexture.pack(Math.max(LightTexture.block(light), 9), LightTexture.sky(light));
         int mode = p.mode[i];
         float m00 = m.m00(), m01 = m.m01(), m02 = m.m02(), m10 = m.m10(), m11 = m.m11(), m12 = m.m12(), m20 = m.m20(), m21 = m.m21(), m22 = m.m22(), m30 = m.m30(), m31 = m.m31(), m32 = m.m32();
         for (int at = 0; at < f.length; at += SculptSkin.FACE) {
            float shine = f[at + 19];
            if (shine == 2 && mode == 2) {
               continue;
            }
            nv.set(f[at + 16], f[at + 17], f[at + 18]).mul(nm);
            float len = (float)Math.sqrt(nv.x * nv.x + nv.y * nv.y + nv.z * nv.z);
            nv.div(len == 0 ? 1 : len);
            float x = f[at], y = f[at + 1], z = f[at + 2];
            float wx = m00 * x + m10 * y + m20 * z + m30, wy = m01 * x + m11 * y + m21 * z + m31, wz = m02 * x + m12 * y + m22 * z + m32;
            if (seen && wx * nv.x + wy * nv.y + wz * nv.z > 0) {
               continue;
            }
            int l = shine == 2 && mode == 0 ? LightTexture.FULL_BRIGHT : shine == 1 ? lit : light;
            int colour = shine == 2 && mode == 1 ? 0xFF303038 : -1;
            float u0 = f[at + 12], v0 = f[at + 13], u1 = f[at + 14], v1 = f[at + 15];
            out.addVertex(wx, wy, wz, colour, u0, v0, overlay, l, nv.x, nv.y, nv.z);
            for (int k = 1; k < 4; k++) {
               x = f[at + k * 3];
               y = f[at + k * 3 + 1];
               z = f[at + k * 3 + 2];
               out.addVertex(m00 * x + m10 * y + m20 * z + m30, m01 * x + m11 * y + m21 * z + m31, m02 * x + m12 * y + m22 * z + m32, colour, k < 2 ? u0 : u1, k == 3 ? v0 : v1, overlay, l, nv.x, nv.y, nv.z);
            }
         }
      }
      if (baked) {
         DeepBake.moving(kept, alone, where, aloneLight, p.mode);
      }
   }

   /** From 0 to 1 between two moments, gently at both ends. */
   static float ramp(float t, float from, float to) {
      float x = Math.clamp((t - from) / (to - from), 0.0F, 1.0F);
      return x * x * (3 - 2 * x);
   }

   /** Up between the first two moments, held, and down between the last two. */
   static float hold(float t, float a, float b, float c, float d) {
      return ramp(t, a, b) * (1 - ramp(t, c, d));
   }
}
