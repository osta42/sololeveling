package com.sololeveling.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.logging.LogUtils;
import com.sololeveling.SculptSkin;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.neoforged.fml.ModList;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.slf4j.Logger;

/**
 * A hall's unmoving parts, kept on the graphics card. A hall is one great shape, and sending it over again for every
 * frame, twice with a shader (once for its shadows), was half of all the work of a frame: 27 to 36 frames a second on
 * the heavy floors with the card three quarters idle (quality check, 2026-12-24). The parts stand in groups; a group is
 * made anew when its light changes or one of its parts begins to move. Parts that have ever moved are left to
 * {@link DeepArt}. Only with a shader pack: Minecraft's own shaders reckon fog from the place a corner is sent with,
 * which has to be seen from the eye.
 */
final class DeepBake {
   private static final Logger LOG = LogUtils.getLogger();
   /** Faces to a group, about: small enough to make anew without a hitch, large enough that there are few. */
   private static final int GROUP = 3000;
   /** Groups made anew in one frame for their light alone. */
   private static final int RELIT = 2;
   /** From this many faces a moving part is drawn from the card; a smaller one is quicker sent. */
   private static final int ALONE = 100;

   private static final class Group {
      final List<Integer> parts = new ArrayList<>();
      final Vector3f middle = new Vector3f();
      float radius;
      VertexBuffer buffer;
      boolean stale = true, relight, empty;
   }

   /** What is kept of one hall, or of one shape in one light. */
   static final class Hall {
      final DeepArt.Shape shape;
      final int overlay;
      int faces;
      long used;

      private Hall(DeepArt.Shape shape, int overlay) {
         this.shape = shape;
         this.overlay = overlay;
      }

      Group[] groups;
      int[] group, light;
      /** Parts that have moved, changed or gone at some time, or hang on one that has. */
      boolean[] living;
      /** The moving parts with faces enough to be worth a buffer and a draw of their own, and what each was made with. */
      VertexBuffer[] own;
      int[] ownLight, ownMode;
   }

   /** The halls seen last, the oldest first: two stand at once while one gives way to the next. */
   private static final java.util.LinkedHashMap<DeepArt.Shape, Hall> HALLS = new java.util.LinkedHashMap<>(8, 0.75F, true);
   private static final int KEPT = 3;
   private static Method on, shadow;
   private static Object iris;
   private static boolean looked;

   private DeepBake() {
   }

   private static boolean ask(Method what) {
      try {
         return what != null && (boolean)what.invoke(iris);
      } catch (ReflectiveOperationException e) {
         on = shadow = null;
         return false;
      }
   }

   /** Whether a shader pack draws the world. */
   static boolean shaders() {
      if (!looked) {
         looked = true;
         if (ModList.get().isLoaded("iris")) {
            try {
               Class<?> api = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
               iris = api.getMethod("getInstance").invoke(null);
               shadow = api.getMethod("isRenderingShadowPass");
               on = api.getMethod("isShaderPackInUse");
            } catch (ReflectiveOperationException e) {
               LOG.warn("[solo_leveling] Iris is there but cannot be asked: the halls are drawn the slow way", e);
            }
         }
      }
      return ask(on);
   }

   /** Whether this is the shader's pass for shadows: what is seen from the sun or the moon, not from the eye. */
   static boolean shadowPass() {
      return shaders() && ask(shadow);
   }

   private static void close(Hall old) {
      for (Group g : old.groups) {
         if (g.buffer != null) {
            g.buffer.close();
         }
      }
      for (VertexBuffer b : old.own) {
         if (b != null) {
            b.close();
         }
      }
   }

   /** A hall's copy, or null without a shader pack. */
   static Hall hall(DeepArt.Shape shape) {
      if (!shaders()) {
         return null;
      }
      Hall hall = HALLS.get(shape);
      if (hall == null) {
         if (HALLS.size() >= KEPT) {
            close(HALLS.remove(HALLS.keySet().iterator().next()));
         }
         hall = begin(shape, OverlayTexture.NO_OVERLAY);
         HALLS.put(shape, hall);
      }
      return hall;
   }

   /** Things and creatures: one copy for each shape in each light, shared by all that stand in it. */
   private record Look(DeepArt.Shape shape, int light, int overlay, int modes) {
   }

   private static final java.util.LinkedHashMap<Look, Hall> THINGS = new java.util.LinkedHashMap<>(64, 0.75F, true);
   /** Shapes of fewer faces are quicker sent than kept. */
   private static final int WORTH = 150;
   /** Faces kept for things altogether (some 250 MB on the card; floor 15 alone uses half), faces newly kept in a hundredth of a second, and how long an unused copy stays. */
   private static final int ROOM = 1000000, NEW = 8000;
   private static final long STAYS = 5_000_000_000L;
   private static int room, made;
   private static long slot;

   /** The copy for a thing or a creature in the world, or null when it is to be sent face by face. */
   static Hall thing(DeepArt.Shape shape, int light, int overlay, byte[] modes) {
      // in a menu nothing is kept: the shader pack does not draw there, and its corners are laid out differently
      if (!shaders() || RenderSystem.getProjectionMatrix().m33() != 0 && !ask(shadow)) {
         return null;
      }
      Look key = new Look(shape, light, overlay, java.util.Arrays.hashCode(modes));
      long now = System.nanoTime();
      Hall kept = THINGS.get(key);
      if (kept == null) {
         int faces = 0;
         for (SculptSkin.Part part : shape.skin.parts) {
            faces += part.faces().length / SculptSkin.FACE;
         }
         if (faces < WORTH) {
            return null;
         }
         if (now / 10_000_000L != slot) {
            slot = now / 10_000_000L;
            made = 0;
         }
         if (made >= NEW) {
            return null;
         }
         while (room + faces > ROOM && !THINGS.isEmpty()) {
            var oldest = THINGS.entrySet().iterator().next();
            if (now - oldest.getValue().used < STAYS) {
               return null;
            }
            close(oldest.getValue());
            room -= oldest.getValue().faces;
            THINGS.remove(oldest.getKey());
         }
         made += faces;
         room += faces;
         kept = begin(shape, overlay);
         kept.faces = faces;
         THINGS.put(key, kept);
      }
      kept.used = now;
      return kept;
   }

   /** For each shape, the parts any copy of it has seen move: a new copy need not find out again. */
   private static final java.util.WeakHashMap<DeepArt.Shape, boolean[]> MOVED = new java.util.WeakHashMap<>();

   private static Hall begin(DeepArt.Shape shape, int overlay) {
      Hall hall = new Hall(shape, overlay);
      List<SculptSkin.Part> parts = shape.skin.parts;
      hall.group = new int[parts.size()];
      hall.light = new int[parts.size()];
      hall.living = MOVED.computeIfAbsent(shape, s -> new boolean[parts.size()]).clone();
      hall.own = new VertexBuffer[parts.size()];
      hall.ownLight = new int[parts.size()];
      hall.ownMode = new int[parts.size()];
      List<Group> all = new ArrayList<>();
      Group now = null;
      int faces = 0;
      for (int i = 0; i < hall.group.length; i++) {
         if (now == null || faces >= GROUP) {
            now = new Group();
            all.add(now);
            faces = 0;
         }
         hall.group[i] = all.size() - 1;
         now.parts.add(i);
         faces += parts.get(i).faces().length / SculptSkin.FACE;
      }
      hall.groups = all.toArray(Group[]::new);
      for (Group g : hall.groups) {
         float[] low = {Float.MAX_VALUE, Float.MAX_VALUE, Float.MAX_VALUE}, high = {-Float.MAX_VALUE, -Float.MAX_VALUE, -Float.MAX_VALUE};
         for (int i : g.parts) {
            SculptSkin.Part p = parts.get(i);
            float[] c = {p.cx(), p.cy(), p.cz()};
            for (int k = 0; k < 3; k++) {
               low[k] = Math.min(low[k], c[k] - p.radius());
               high[k] = Math.max(high[k], c[k] + p.radius());
            }
         }
         g.middle.set((low[0] + high[0]) / 2, (low[1] + high[1]) / 2, (low[2] + high[2]) / 2);
         g.radius = new Vector3f(high[0] - low[0], high[1] - low[1], high[2] - low[2]).length() / 2;
      }
      return hall;
   }

   private static boolean still(DeepArt.Pose p, int i) {
      float[] v = p.v;
      int k = i * 9;
      return p.mode[i] == 0 && v[k] == 0 && v[k + 1] == 0 && v[k + 2] == 0 && v[k + 3] == 0 && v[k + 4] == 0 && v[k + 5] == 0
         && v[k + 6] == 1 && v[k + 7] == 1 && v[k + 8] == 1;
   }

   /** Writes a part's faces as they stand in the shape, lit as {@link DeepArt} lights them. */
   private static void write(BufferBuilder out, float[] f, int light, int mode, int overlay) {
      int lit = LightTexture.pack(Math.max(LightTexture.block(light), 9), LightTexture.sky(light));
      for (int at = 0; at < f.length; at += SculptSkin.FACE) {
         float shine = f[at + 19], nx = f[at + 16], ny = f[at + 17], nz = f[at + 18];
         if (shine == 2 && mode == 2) {
            continue;
         }
         float len = (float)Math.sqrt(nx * nx + ny * ny + nz * nz);
         len = len == 0 ? 1 : len;
         int l = shine == 2 && mode == 0 ? LightTexture.FULL_BRIGHT : shine == 1 ? lit : light, colour = shine == 2 && mode == 1 ? 0xFF303038 : -1;
         for (int k = 0; k < 4; k++) {
            out.addVertex(f[at + k * 3], f[at + k * 3 + 1], f[at + k * 3 + 2], colour, k < 2 ? f[at + 12] : f[at + 14], k == 0 || k == 3 ? f[at + 13] : f[at + 15],
               overlay, l, nx / len, ny / len, nz / len);
         }
      }
   }

   private static VertexBuffer upload(VertexBuffer into, BufferBuilder out) {
      MeshData mesh = out.build();
      if (mesh == null) {
         if (into != null) {
            into.close();
         }
         return null;
      }
      VertexBuffer buffer = into == null ? new VertexBuffer(VertexBuffer.Usage.STATIC) : into;
      buffer.bind();
      buffer.upload(mesh);
      VertexBuffer.unbind();
      return buffer;
   }

   /** Whether a moving part is drawn by {@link #moving} and not sent face by face. */
   static boolean alone(float[] faces) {
      return faces.length >= ALONE * SculptSkin.FACE;
   }

   /** Draws the moving parts named, each where its matrix puts it. */
   static void moving(Hall hall, List<Integer> which, List<Matrix4f> where, List<Integer> lights, byte[] modes) {
      if (which.isEmpty()) {
         return;
      }
      for (int n = 0; n < which.size(); n++) {
         int i = which.get(n), light = lights.get(n);
         if (hall.own[i] == null || hall.ownLight[i] != light || hall.ownMode[i] != modes[i]) {
            hall.ownLight[i] = light;
            hall.ownMode[i] = modes[i];
            float[] f = hall.shape.skin.parts.get(i).faces();
            try (ByteBufferBuilder bytes = new ByteBufferBuilder(f.length / SculptSkin.FACE * 4 * 80)) {
               BufferBuilder out = new BufferBuilder(bytes, VertexFormat.Mode.QUADS, DefaultVertexFormat.NEW_ENTITY);
               write(out, f, light, modes[i], hall.overlay);
               hall.own[i] = upload(hall.own[i], out);
            }
         }
      }
      Matrix4f eye = new Matrix4f(RenderSystem.getModelViewMatrix());
      hall.shape.type.setupRenderState();
      for (int n = 0; n < which.size(); n++) {
         VertexBuffer buffer = hall.own[which.get(n)];
         if (buffer != null) {
            buffer.bind();
            buffer.drawWithShader(new Matrix4f(eye).mul(where.get(n)), RenderSystem.getProjectionMatrix(), RenderSystem.getShader());
         }
      }
      VertexBuffer.unbind();
      hall.shape.type.clearRenderState();
   }

   /** What is kept, in words, for the measuring runs. */
   static String told() {
      StringBuilder s = new StringBuilder();
      HALLS.forEach((shape, hall) -> {
         int faces = 0, parts = 0, moved = 0, small = 0, alone = 0;
         for (int i = 0; i < hall.living.length; i++) {
            int n = shape.skin.parts.get(i).faces().length / SculptSkin.FACE;
            faces += n;
            if (hall.living[i] && n > 0) {
               parts++;
               moved += n;
               small += n < ALONE ? n : 0;
               alone += n < ALONE ? 0 : 1;
            }
         }
         s.append(String.format("[%d parts, %d faces, %d groups; %d parts move with %d faces: %d drawn alone, %d faces sent] ", hall.living.length, faces, hall.groups.length, parts, moved, alone, small));
      });
      s.append(String.format("things: %d copies, %d faces", THINGS.size(), room));
      return s.toString();
   }

   private static void make(Hall hall, Group g) {
      DeepArt.Shape of = hall.shape;
      g.stale = false;
      int faces = 0;
      for (int i : g.parts) {
         faces += hall.living[i] ? 0 : of.skin.parts.get(i).faces().length / SculptSkin.FACE;
      }
      g.empty = faces == 0;
      if (g.empty) {
         return;
      }
      try (ByteBufferBuilder bytes = new ByteBufferBuilder(faces * 4 * 80)) {
         BufferBuilder out = new BufferBuilder(bytes, VertexFormat.Mode.QUADS, DefaultVertexFormat.NEW_ENTITY);
         for (int i : g.parts) {
            if (hall.living[i]) {
               continue;
            }
            write(out, of.skin.parts.get(i).faces(), hall.light[i], 0, hall.overlay);
         }
         g.buffer = upload(g.buffer, out);
      }
   }

   /** Draws what stands still of a hall. Returns which parts are left to draw one by one. */
   static boolean[] draw(Hall hall, DeepArt.Pose p, Matrix4f base, DeepArt.Light lights) {
      DeepArt.Shape shape = hall.shape;
      Group[] groups = hall.groups;
      int[] group = hall.group, light = hall.light;
      boolean[] living = hall.living;
      List<SculptSkin.Part> parts = shape.skin.parts;
      boolean[] dim = new boolean[groups.length];
      for (int i = 0; i < living.length; i++) {
         int parent = parts.get(i).parent();
         if (living[i]) {
            continue;
         }
         if (parent >= 0 && living[parent] || !still(p, i)) {
            living[i] = true;
            MOVED.get(shape)[i] = true;
            groups[group[i]].stale = true;
         } else if (parts.get(i).faces().length > 0) {
            int now = lights.at(parts.get(i).cx(), parts.get(i).cy(), parts.get(i).cz(), i);
            if (now != light[i]) {
               light[i] = now;
               dim[group[i]] = true;
            }
         }
      }
      for (int g = 0; g < groups.length; g++) {
         groups[g].stale |= groups[g].buffer == null && !groups[g].empty;
         groups[g].relight |= dim[g];
      }
      int left = RELIT;
      for (Group g : groups) {
         if (g.stale || g.relight && left-- > 0) {
            g.relight = false;
            make(hall, g);
         }
      }
      if (java.util.Arrays.stream(groups).allMatch(g -> g.empty)) {
         return living; // a creature: all of it moves
      }
      boolean shadows = shadowPass();
      Vector3f look = Minecraft.getInstance().gameRenderer.getMainCamera().getLookVector(), middle = new Vector3f();
      float scale = (float)Math.cbrt(Math.abs(base.determinant3x3()));
      Matrix4f view = new Matrix4f(RenderSystem.getModelViewMatrix()).mul(base);
      shape.type.setupRenderState();
      for (Group g : groups) {
         if (g.empty || !shadows && base.transformPosition(g.middle, middle).dot(look) < -g.radius * scale - 1.0F) {
            continue;
         }
         g.buffer.bind();
         g.buffer.drawWithShader(view, RenderSystem.getProjectionMatrix(), RenderSystem.getShader());
      }
      VertexBuffer.unbind();
      shape.type.clearRenderState();
      return living;
   }
}
