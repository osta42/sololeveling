package com.sololeveling.client;

import com.sololeveling.Headless;
import com.sololeveling.SculptSkin;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/** The gates' own shapes, posed by their art and turned into faces, as DeepArt draws them. */
final class Skins {
   /** Block light at a place, or -1 for light that has no colour (pictures of one creature). */
   interface Light {
      float[] at(float x, float y, float z);
   }

   private static final Map<String, SculptSkin> MADE = new HashMap<>();
   private static final Map<SculptSkin, Raster.Tex> TEX = new java.util.IdentityHashMap<>();
   /** Bones an art turned that its shape does not have, by shape. */
   static final Map<String, Set<String>> LACKS = new TreeMap<>();

   private Skins() {
   }

   static SculptSkin skin(String name) {
      return MADE.computeIfAbsent(name, n -> {
         SculptSkin skin = SculptSkin.of(n);
         Map<String, Integer> names = Headless.get(SculptSkin.class, skin, "names");
         Headless.set(SculptSkin.class, skin, "names", new HashMap<>(names) {
            @Override
            public Integer getOrDefault(Object key, Integer or) {
               if (!this.containsKey(key)) {
                  LACKS.computeIfAbsent(n, k -> new TreeSet<>()).add(String.valueOf(key));
               }
               return super.getOrDefault(key, or);
            }
         });
         return skin;
      });
   }

   private static Matrix4f place(SculptSkin.Part part, float[] v, int i, Matrix4f parent) {
      int k = i * 9;
      float rad = (float)(Math.PI / 180);
      return new Matrix4f(parent).translate(part.x() + v[k + 3], part.y() + v[k + 4], part.z() + v[k + 5]).rotateY(v[k + 1] * rad).rotateX(v[k] * rad).rotateZ(v[k + 2] * rad)
         .scale(v[k + 6], v[k + 7], v[k + 8]).translate(-part.x(), -part.y(), -part.z());
   }

   /** The two lamps the game shades creatures and things with. */
   private static final Vector3f L0 = new Vector3f(0.2F, 1, -0.7F).normalize(), L1 = new Vector3f(-0.2F, 1, 0.7F).normalize();

   /** {@code dim} is the light there; {@code lamp} that of what shines by itself. {@code each}: light is asked for each part, as the hall's is. */
   static List<Raster.Face> faces(SculptSkin skin, DeepArt.Pose p, Matrix4f base, Light lights, float[] lamp, float[] little, boolean each) {
      List<Raster.Face> out = new ArrayList<>();
      Raster.Tex tex = TEX.computeIfAbsent(skin, s -> new Raster.Tex(s.width, s.height, s.pixels, false));
      int n = skin.parts.size();
      Matrix4f[] own = new Matrix4f[n];
      boolean[] gone = new boolean[n];
      Vector3f at = new Vector3f(), nv = new Vector3f();
      float[] whole = each ? null : lights.at(0, 0, 0);
      for (int i = 0; i < n; i++) {
         SculptSkin.Part part = skin.parts.get(i);
         gone[i] = p.mode[i] == 3 || part.parent() >= 0 && gone[part.parent()];
         own[i] = place(part, p.v, i, part.parent() < 0 ? new Matrix4f() : own[part.parent()]);
         float[] f = part.faces();
         if (gone[i] || f.length == 0) {
            continue;
         }
         Matrix4f m = new Matrix4f(base).mul(own[i]);
         Matrix3f nm = m.normal(new Matrix3f());
         float[] light = whole;
         if (each) {
            m.transformPosition(part.cx(), part.cy(), part.cz(), at);
            light = lights.at(at.x, at.y, at.z);
         }
         for (int k = 0; k < f.length; k += SculptSkin.FACE) {
            float shine = f[k + 19];
            if (shine == 2 && p.mode[i] == 2) {
               continue;
            }
            nv.set(f[k + 16], f[k + 17], f[k + 18]).mul(nm).normalize();
            float shade = Math.min(1, 0.4F + 0.6F * (Math.max(0, nv.dot(L0)) + Math.max(0, nv.dot(L1))));
            float[] l = shine == 2 && p.mode[i] == 0 ? lamp : shine == 1 ? max(light, little) : light;
            float dull = shine == 2 && p.mode[i] == 1 ? 0.2F : 1.0F;
            float[] pos = new float[12], rgb = new float[12];
            for (int c = 0; c < 4; c++) {
               m.transformPosition(f[k + c * 3], f[k + c * 3 + 1], f[k + c * 3 + 2], at);
               pos[c * 3] = at.x;
               pos[c * 3 + 1] = at.y;
               pos[c * 3 + 2] = at.z;
               for (int j = 0; j < 3; j++) {
                  rgb[c * 3 + j] = l[j] * shade * dull;
               }
            }
            float u0 = f[k + 12], v0 = f[k + 13], u1 = f[k + 14], v1 = f[k + 15];
            out.add(new Raster.Face(pos, new float[] {u0, v0, u0, v1, u1, v1, u1, v0}, rgb, tex, false));
         }
      }
      return out;
   }

   private static float[] max(float[] a, float[] b) {
      return new float[] {Math.max(a[0], b[0]), Math.max(a[1], b[1]), Math.max(a[2], b[2])};
   }
}
