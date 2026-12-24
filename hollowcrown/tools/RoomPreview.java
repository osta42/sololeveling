package com.hollowcrown;

import com.google.gson.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.*;
import java.util.zip.*;
import javax.imageio.ImageIO;
import net.minecraft.core.*;
import net.minecraft.core.registries.*;
import net.minecraft.data.registries.VanillaRegistries;
import net.minecraft.world.level.*;
import net.minecraft.world.level.biome.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.level.chunk.*;
import net.minecraft.world.phys.AABB;

/**
 * Builds the Citadel's middle with the mod's own code, without starting the game, and
 *   shots <views file> <out folder> [name prefix,...]   draws views with the game's own block models and textures
 *   walk <x y z>                                        walks it on foot from a place (default the hall) and lists what cannot be reached
 *   sum                                                 a checksum of the blocks
 * A quick look between runs of the real game, not a replacement for them. Start it with tools/room-preview.sh.
 */
public class RoomPreview {
   static int X0 = -112, X1 = 127, Z0 = -64, Z1 = 175, Y0 = 96, Y1 = 319;
   static final int NX = 240, NZ = 240, NY = 224;
   static final short[] vox = new short[NX * NY * NZ];
   static final List<BlockState> states = new ArrayList<>();
   static final Map<BlockState, Integer> ids = new HashMap<>();
   static final byte[] sky = new byte[NX * NY * NZ], lamp = new byte[NX * NY * NZ];
   static ZipFile assets;

   static int at(int x, int y, int z) {
      return x < X0 || x > X1 || z < Z0 || z > Z1 || y < Y0 || y > Y1 ? -1 : ((y - Y0) * NZ + z - Z0) * NX + x - X0;
   }

   static BlockState get(int x, int y, int z) {
      int i = at(x, y, z);
      return i < 0 ? Citadel.AIR : states.get(vox[i]);
   }

   static int id(BlockState s) {
      return ids.computeIfAbsent(s, k -> {
         states.add(k);
         return states.size() - 1;
      });
   }

   static void build() throws Exception {
      id(Citadel.AIR);
      Biome plains = VanillaRegistries.createLookup().lookupOrThrow(Registries.BIOME).getOrThrow(Biomes.PLAINS).value();
      MappedRegistry<Biome> biomes = new MappedRegistry<>(Registries.BIOME, com.mojang.serialization.Lifecycle.stable());
      Registry.register(biomes, Biomes.PLAINS, plains);
      biomes.freeze();
      LevelHeightAccessor tall = LevelHeightAccessor.create(-64, 640);
      List<int[]> todo = new ArrayList<>();
      for (int cx = X0 >> 4; cx <= X1 >> 4; cx++) {
         for (int cz = Z0 >> 4; cz <= Z1 >> 4; cz++) {
            todo.add(new int[]{cx, cz});
         }
      }
      todo.parallelStream().forEach(c -> {
         ProtoChunk chunk = new ProtoChunk(new ChunkPos(c[0], c[1]), UpgradeData.EMPTY, tall, biomes, null);
         for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
               Citadel.column(chunk, c[0] * 16 + x, c[1] * 16 + z);
            }
         }
         synchronized (vox) {
            for (int y = Y0; y <= Y1; y++) {
               LevelChunkSection s = chunk.getSections()[(y + 64) >> 4];
               for (int x = 0; x < 16; x++) {
                  for (int z = 0; z < 16; z++) {
                     vox[at(c[0] * 16 + x, y, c[1] * 16 + z)] = (short) id(s.getBlockState(x, y & 15, z));
                  }
               }
            }
         }
      });
   }

   // ---- light ----
   static void light() {
      int n = states.size();
      int[] block = new int[n], glow = new int[n];
      for (int i = 0; i < n; i++) {
         BlockState s = states.get(i);
         block[i] = Math.max(1, s.getLightBlock(EmptyBlockGetter.INSTANCE, BlockPos.ZERO));
         glow[i] = s.getLightEmission();
      }
      ArrayDeque<Integer> q = new ArrayDeque<>();
      for (int i = 0; i < vox.length; i++) {
         if (glow[vox[i]] > 0) {
            lamp[i] = (byte) glow[vox[i]];
            q.add(i);
         }
      }
      spread(lamp, q, block);
      for (int x = X0; x <= X1; x++) {
         for (int z = Z0; z <= Z1; z++) {
            for (int y = Y1; y >= Y0; y--) {
               int i = at(x, y, z);
               if (vox[i] != 0 && block[vox[i]] > 1) {
                  break;
               }
               sky[i] = 15;
               q.add(i);
            }
         }
      }
      spread(sky, q, block);
   }

   static void spread(byte[] map, ArrayDeque<Integer> q, int[] block) {
      while (!q.isEmpty()) {
         int i = q.poll(), l = map[i], x = i % NX, z = i / NX % NZ, y = i / NX / NZ;
         for (Direction d : Direction.values()) {
            int a = x + d.getStepX(), b = y + d.getStepY(), c = z + d.getStepZ();
            if (a < 0 || b < 0 || c < 0 || a >= NX || b >= NY || c >= NZ) {
               continue;
            }
            int j = (b * NZ + c) * NX + a, m = l - block[vox[j]];
            if (m > map[j]) {
               map[j] = (byte) m;
               q.add(j);
            }
         }
      }
   }

   // ---- models ----
   static final class Tex {
      int w, h;
      int[] px;
      boolean clear;
   }

   static final class Box {
      /** World (0..1 in the cell) to element space (0..16): row-major 3x3 and offset. */
      double[] m = new double[9], o = new double[3], lo = new double[3], hi = new double[3];
      Tex[] tex = new Tex[6];
      double[][] uv = new double[6][];
      int[] rot = new int[6];
      boolean[] tint = new boolean[6];
      boolean shade = true;
   }

   static final Map<String, Tex> TEX = new ConcurrentHashMap<>();
   static Box[][] models;
   static boolean[] full, glass;

   static Tex tex(String name) {
      return TEX.computeIfAbsent(name.replace("minecraft:", ""), k -> {
         try (InputStream in = assets.getInputStream(assets.getEntry("assets/minecraft/textures/" + k + ".png"))) {
            BufferedImage im = ImageIO.read(in);
            Tex t = new Tex();
            t.w = im.getWidth();
            t.h = Math.min(im.getHeight(), im.getWidth());
            t.px = new int[t.w * t.h];
            for (int y = 0; y < t.h; y++) {
               for (int x = 0; x < t.w; x++) {
                  t.px[y * t.w + x] = im.getRGB(x, y);
                  t.clear |= t.px[y * t.w + x] >>> 24 < 255;
               }
            }
            return t;
         } catch (Exception e) {
            return flat(0xFFFF00FF);
         }
      });
   }

   static Tex flat(int argb) {
      Tex t = new Tex();
      t.w = t.h = 1;
      t.px = new int[]{argb};
      return t;
   }

   static JsonObject json(String path) throws IOException {
      ZipEntry e = assets.getEntry("assets/minecraft/" + path + ".json");
      if (e == null) {
         return null;
      }
      try (Reader r = new InputStreamReader(assets.getInputStream(e))) {
         return JsonParser.parseReader(r).getAsJsonObject();
      }
   }

   static String prop(BlockState s, String name) {
      for (Property<?> p : s.getProperties()) {
         if (p.getName().equals(name)) {
            return name(s, p);
         }
      }
      return "";
   }

   static <T extends Comparable<T>> String name(BlockState s, Property<T> p) {
      return p.getName(s.getValue(p));
   }

   static boolean when(BlockState s, JsonObject w) {
      if (w.has("OR")) {
         for (JsonElement e : w.getAsJsonArray("OR")) {
            if (when(s, e.getAsJsonObject())) {
               return true;
            }
         }
         return false;
      }
      if (w.has("AND")) {
         for (JsonElement e : w.getAsJsonArray("AND")) {
            if (!when(s, e.getAsJsonObject())) {
               return false;
            }
         }
         return true;
      }
      for (var e : w.entrySet()) {
         if (!Arrays.asList(e.getValue().getAsString().split("\\|")).contains(prop(s, e.getKey()))) {
            return false;
         }
      }
      return true;
   }

   static Box[] model(BlockState s) throws IOException {
      List<Box> out = new ArrayList<>();
      String name = BuiltInRegistries.BLOCK.getKey(s.getBlock()).getPath();
      JsonObject def = json("blockstates/" + name);
      if (def != null && def.has("variants")) {
         for (var e : def.getAsJsonObject("variants").entrySet()) {
            boolean ok = true;
            for (String part : e.getKey().split(",")) {
               String[] kv = part.split("=");
               ok &= kv.length < 2 || prop(s, kv[0]).equals(kv[1]);
            }
            if (ok) {
               add(out, e.getValue());
               break;
            }
         }
      } else if (def != null) {
         for (JsonElement e : def.getAsJsonArray("multipart")) {
            JsonObject p = e.getAsJsonObject();
            if (!p.has("when") || when(s, p.getAsJsonObject("when"))) {
               add(out, p.get("apply"));
            }
         }
      }
      if (out.isEmpty() && !s.isAir()) {
         // drawn by the game from an entity model: a plain box in its colour
         String col = s.getBlock() instanceof AbstractBannerBlock b ? "block/" + b.getColor().getName() + "_wool" : s.getBlock() instanceof BedBlock b ? "block/" + b.getColor().getName() + "_wool"
               : s.getBlock() instanceof ChestBlock ? "block/spruce_planks" : s.getBlock() instanceof SkullBlock || s.getBlock() instanceof WallSkullBlock ? "block/bone_block_side"
               : s.is(Blocks.DECORATED_POT) ? "block/terracotta" : s.is(Blocks.WATER) ? "block/water_still" : s.is(Blocks.LAVA) ? "block/lava_still" : "block/stone";
         List<AABB> shape = s.getBlock() instanceof WallBannerBlock ? List.of(switch (s.getValue(WallBannerBlock.FACING)) {
            case NORTH -> new AABB(0.1, 0, 0.88, 0.9, 1, 0.94);
            case SOUTH -> new AABB(0.1, 0, 0.06, 0.9, 1, 0.12);
            case WEST -> new AABB(0.88, 0, 0.1, 0.94, 1, 0.9);
            default -> new AABB(0.06, 0, 0.1, 0.12, 1, 0.9);
         }) : s.is(Blocks.WATER) ? List.of(new AABB(0, 0, 0, 1, 0.88, 1)) : s.getShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO).toAabbs();
         for (AABB a : shape) {
            Box b = new Box();
            b.m[0] = b.m[4] = b.m[8] = 16;
            b.lo = new double[]{a.minX * 16, a.minY * 16, a.minZ * 16};
            b.hi = new double[]{a.maxX * 16, a.maxY * 16, a.maxZ * 16};
            Arrays.fill(b.tex, tex(col));
            for (int f = 0; f < 6; f++) {
               b.uv[f] = new double[]{0, 0, 16, 16};
            }
            if (s.getBlock() instanceof BedBlock && s.getValue(BedBlock.PART) == BedPart.HEAD) {
               b.tex[1] = tex("block/white_wool");
            }
            out.add(b);
         }
      }
      return out.toArray(new Box[0]);
   }

   static void add(List<Box> out, JsonElement apply) throws IOException {
      JsonObject v = apply.isJsonArray() ? apply.getAsJsonArray().get(0).getAsJsonObject() : apply.getAsJsonObject();
      int rx = v.has("x") ? v.get("x").getAsInt() : 0, ry = v.has("y") ? v.get("y").getAsInt() : 0;
      Map<String, String> tx = new HashMap<>();
      JsonArray elements = null;
      String name = v.get("model").getAsString();
      while (name != null) {
         JsonObject m = json("models/" + name.replace("minecraft:", ""));
         if (m == null) {
            break;
         }
         if (m.has("textures")) {
            for (var e : m.getAsJsonObject("textures").entrySet()) {
               tx.putIfAbsent(e.getKey(), e.getValue().isJsonObject() ? e.getValue().getAsJsonObject().get("sprite").getAsString() : e.getValue().getAsString());
            }
         }
         if (elements == null && m.has("elements")) {
            elements = m.getAsJsonArray("elements");
         }
         name = m.has("parent") ? m.get("parent").getAsString() : null;
      }
      if (elements == null) {
         return;
      }
      // cell space to model space: undo the variant's turn (x first, then y, both clockwise seen from + axis)
      double[] turn = mul(rot(0, Math.toRadians(rx)), rot(1, Math.toRadians(ry)));
      for (JsonElement el : elements) {
         JsonObject e = el.getAsJsonObject();
         Box b = new Box();
         double[] m = turn.clone(), org = {8, 8, 8};
         double[] off = {8, 8, 8};
         // p_model = turn * (16 p - 8) + 8
         if (e.has("rotation")) {
            JsonObject r = e.getAsJsonObject("rotation");
            double ang = Math.toRadians(r.get("angle").getAsDouble());
            int axis = "xyz".indexOf(r.get("axis").getAsString());
            double[] ro = arr(r.getAsJsonArray("origin")), inv = rot(axis, ang);
            m = mul(inv, turn);
            double[] t = app(inv, new double[]{8 - ro[0], 8 - ro[1], 8 - ro[2]});
            off = new double[]{t[0] + ro[0], t[1] + ro[1], t[2] + ro[2]};
         }
         double[] c = app(m, org);
         for (int i = 0; i < 9; i++) {
            b.m[i] = m[i] * 16;
         }
         for (int i = 0; i < 3; i++) {
            b.o[i] = off[i] - c[i];
         }
         b.lo = arr(e.getAsJsonArray("from"));
         b.hi = arr(e.getAsJsonArray("to"));
         b.shade = !e.has("shade") || e.get("shade").getAsBoolean();
         for (var f : e.getAsJsonObject("faces").entrySet()) {
            int d = Direction.byName(f.getKey()).get3DDataValue();
            JsonObject face = f.getValue().getAsJsonObject();
            String t = face.get("texture").getAsString();
            for (int g = 0; g < 9 && t != null && t.startsWith("#"); g++) {
               t = tx.get(t.substring(1));
            }
            b.tex[d] = t == null ? flat(0xFFFF00FF) : tex(t);
            double[] l = b.lo, h = b.hi;
            b.uv[d] = face.has("uv") ? arr(face.getAsJsonArray("uv")) : switch (d) {
               case 0 -> new double[]{l[0], 16 - h[2], h[0], 16 - l[2]};
               case 1 -> new double[]{l[0], l[2], h[0], h[2]};
               case 2 -> new double[]{16 - h[0], 16 - h[1], 16 - l[0], 16 - l[1]};
               case 3 -> new double[]{l[0], 16 - h[1], h[0], 16 - l[1]};
               case 4 -> new double[]{l[2], 16 - h[1], h[2], 16 - l[1]};
               default -> new double[]{16 - h[2], 16 - h[1], 16 - l[2], 16 - l[1]};
            };
            b.rot[d] = face.has("rotation") ? face.get("rotation").getAsInt() / 90 : 0;
            b.tint[d] = face.has("tintindex");
         }
         out.add(b);
      }
   }

   static double[] arr(JsonArray a) {
      double[] r = new double[a.size()];
      for (int i = 0; i < r.length; i++) {
         r[i] = a.get(i).getAsDouble();
      }
      return r;
   }

   /** The matrix that turns a point back by `ang` about an axis. Variant turns run the other way round from element turns. */
   static double[] rot(int axis, double ang) {
      double c = Math.cos(ang), s = Math.sin(ang);
      return switch (axis) {
         case 0 -> new double[]{1, 0, 0, 0, c, -s, 0, s, c};
         case 1 -> new double[]{c, 0, s, 0, 1, 0, -s, 0, c};
         default -> new double[]{c, s, 0, -s, c, 0, 0, 0, 1};
      };
   }

   static double[] mul(double[] a, double[] b) {
      double[] r = new double[9];
      for (int i = 0; i < 9; i++) {
         r[i] = a[i / 3 * 3] * b[i % 3] + a[i / 3 * 3 + 1] * b[i % 3 + 3] + a[i / 3 * 3 + 2] * b[i % 3 + 6];
      }
      return r;
   }

   static double[] app(double[] m, double[] p) {
      return new double[]{m[0] * p[0] + m[1] * p[1] + m[2] * p[2], m[3] * p[0] + m[4] * p[1] + m[5] * p[2], m[6] * p[0] + m[7] * p[1] + m[8] * p[2]};
   }

   static void models() throws IOException {
      models = new Box[states.size()][];
      full = new boolean[states.size()];
      glass = new boolean[states.size()];
      for (int i = 0; i < models.length; i++) {
         BlockState s = states.get(i);
         models[i] = model(s);
         full[i] = s.canOcclude() && s.isCollisionShapeFullBlock(EmptyBlockGetter.INSTANCE, BlockPos.ZERO);
         glass[i] = s.getBlock() instanceof TransparentBlock || s.getBlock() instanceof StainedGlassPaneBlock || s.is(Blocks.WATER);
      }
   }

   // ---- drawing ----
   static final double[] SHADE = {0.5, 1, 0.8, 0.8, 0.6, 0.6};

   /** The colour of one ray, 0..1 each. */
   static double[] ray(double ox, double oy, double oz, double dx, double dy, double dz) {
      double[] tint = {1, 1, 1};
      int x = (int) Math.floor(ox), y = (int) Math.floor(oy), z = (int) Math.floor(oz);
      int sx = dx > 0 ? 1 : -1, sy = dy > 0 ? 1 : -1, sz = dz > 0 ? 1 : -1;
      double ix = 1 / dx, iy = 1 / dy, iz = 1 / dz;
      double tx = ((dx > 0 ? x + 1 : x) - ox) * ix, ty = ((dy > 0 ? y + 1 : y) - oy) * iy, tz = ((dz > 0 ? z + 1 : z) - oz) * iz;
      for (int step = 0; step < 400; step++) {
         int i = at(x, y, z);
         if (i < 0) {
            break;
         }
         int id = vox[i];
         if (id != 0) {
            double after = -1e-6;
            for (int again = 0; again < 6; again++) {
               double best = 1e9;
               int bf = 0;
               Box bb = null;
               double lx = ox - x, ly = oy - y, lz = oz - z;
               for (Box b : models[id]) {
                  double near = -1e9, far = 1e9;
                  int nf = 0, ff = 0;
                  boolean miss = false;
                  for (int a = 0; a < 3; a++) {
                     double p = b.m[a * 3] * lx + b.m[a * 3 + 1] * ly + b.m[a * 3 + 2] * lz + b.o[a], v = b.m[a * 3] * dx + b.m[a * 3 + 1] * dy + b.m[a * 3 + 2] * dz;
                     int neg = a == 0 ? 4 : a == 1 ? 0 : 2;
                     if (Math.abs(v) < 1e-9) {
                        miss |= p < b.lo[a] || p > b.hi[a];
                        continue;
                     }
                     double t1 = (b.lo[a] - p) / v, t2 = (b.hi[a] - p) / v;
                     int f1 = neg, f2 = neg + 1;
                     if (t1 > t2) {
                        double t = t1;
                        t1 = t2;
                        t2 = t;
                        f1 = neg + 1;
                        f2 = neg;
                     }
                     if (t1 > near) {
                        near = t1;
                        nf = f1;
                     }
                     if (t2 < far) {
                        far = t2;
                        ff = f2;
                     }
                  }
                  if (miss || near > far + 1e-9) {
                     continue;
                  }
                  if (near > after && near < best && b.tex[nf] != null) {
                     best = near;
                     bf = nf;
                     bb = b;
                  } else if (far > after && far < best && near <= after && b.tex[ff] != null && b.tex[ff].clear && !glass[id]) {
                     best = far;
                     bf = ff;
                     bb = b;
                  }
               }
               if (bb == null) {
                  break;
               }
               int argb = texel(bb, bf, lx + dx * best, ly + dy * best, lz + dz * best);
               double al = (argb >>> 24) / 255.0;
               if (al < 0.1) {
                  after = best + 1e-6;
                  continue;
               }
               double r = (argb >> 16 & 255) / 255.0, g = (argb >> 8 & 255) / 255.0, bl = (argb & 255) / 255.0;
               if (bb.tint[bf]) {
                  boolean wt = states.get(id).is(Blocks.WATER) || states.get(id).is(Blocks.WATER_CAULDRON);
                  r *= wt ? 0.25 : 0.45;
                  g *= wt ? 0.46 : 0.7;
                  bl *= wt ? 0.89 : 0.3;
               }
               if (glass[id]) {
                  // light through stained glass takes its colour
                  if (al < 0.98) {
                     tint[0] *= 0.35 + 0.65 * r;
                     tint[1] *= 0.35 + 0.65 * g;
                     tint[2] *= 0.35 + 0.65 * bl;
                     break;
                  }
               }
               // which way the face looks in the world
               int a = bf / 2 == 0 ? 1 : bf / 2 == 1 ? 2 : 0, sg = bf % 2 == 0 ? -1 : 1;
               double nx = bb.m[a * 3] * sg / 16, ny = bb.m[a * 3 + 1] * sg / 16, nz = bb.m[a * 3 + 2] * sg / 16;
               double sh = !bb.shade ? 1 : nx * nx * 0.6 + ny * ny * (ny > 0 ? 1 : 0.5) + nz * nz * 0.8;
               double[] li = shine(x + lx + dx * best, y + ly + dy * best, z + lz + dz * best, nx, ny, nz, full[id], x, y, z, states.get(id).getLightEmission());
               return new double[]{tint[0] * r * sh * li[0], tint[1] * g * sh * li[1], tint[2] * bl * sh * li[2]};
            }
         }
         if (tx < ty && tx < tz) {
            x += sx;
            tx += sx * ix;
         } else if (ty < tz) {
            y += sy;
            ty += sy * iy;
         } else {
            z += sz;
            tz += sz * iz;
         }
      }
      return new double[]{tint[0] * 0.62, tint[1] * 0.75, tint[2] * 0.95};
   }

   static int texel(Box b, int f, double x, double y, double z) {
      double px = b.m[0] * x + b.m[1] * y + b.m[2] * z + b.o[0], py = b.m[3] * x + b.m[4] * y + b.m[5] * z + b.o[1], pz = b.m[6] * x + b.m[7] * y + b.m[8] * z + b.o[2];
      double wx = Math.max(1e-6, b.hi[0] - b.lo[0]), wy = Math.max(1e-6, b.hi[1] - b.lo[1]), wz = Math.max(1e-6, b.hi[2] - b.lo[2]);
      double fx = (px - b.lo[0]) / wx, fy = (py - b.lo[1]) / wy, fz = (pz - b.lo[2]) / wz, s, t;
      switch (f) {
         case 0 -> { s = fx; t = 1 - fz; }
         case 1 -> { s = fx; t = fz; }
         case 2 -> { s = 1 - fx; t = 1 - fy; }
         case 3 -> { s = fx; t = 1 - fy; }
         case 4 -> { s = fz; t = 1 - fy; }
         default -> { s = 1 - fz; t = 1 - fy; }
      }
      for (int r = 0; r < b.rot[f]; r++) {
         double o = s;
         s = t;
         t = 1 - o;
      }
      double[] uv = b.uv[f];
      Tex tx = b.tex[f];
      int u = (int) Math.floor((uv[0] + (uv[2] - uv[0]) * s) / 16 * tx.w), v = (int) Math.floor((uv[1] + (uv[3] - uv[1]) * t) / 16 * tx.h);
      return tx.px[Math.clamp(v, 0, tx.h - 1) * tx.w + Math.clamp(u, 0, tx.w - 1)];
   }

   static double[] shine(double x, double y, double z, double nx, double ny, double nz, boolean solid, int cx, int cy, int cz, int glow) {
      double l = 0, s = 0, ao = 0;
      if (!solid) {
         int i = at(cx, cy, cz);
         l = lamp[i];
         s = sky[i];
         ao = 1;
      } else {
         double px = x + nx * 0.5 - 0.5, py = y + ny * 0.5 - 0.5, pz = z + nz * 0.5 - 0.5;
         int bx = (int) Math.floor(px + 1e-4), by = (int) Math.floor(py + 1e-4), bz = (int) Math.floor(pz + 1e-4);
         double fx = Math.abs(nx) > 0.5 ? 0 : px - bx, fy = Math.abs(ny) > 0.5 ? 0 : py - by, fz = Math.abs(nz) > 0.5 ? 0 : pz - bz;
         if (Math.abs(nx) > 0.5) bx = (int) Math.round(px);
         if (Math.abs(ny) > 0.5) by = (int) Math.round(py);
         if (Math.abs(nz) > 0.5) bz = (int) Math.round(pz);
         int c = at((int) Math.floor(x + nx * 0.5), (int) Math.floor(y + ny * 0.5), (int) Math.floor(z + nz * 0.5));
         double cl = c < 0 ? 0 : lamp[c], cs = c < 0 ? 15 : sky[c];
         for (int k = 0; k < 8; k++) {
            double w = ((k & 1) == 0 ? 1 - fx : fx) * ((k & 2) == 0 ? 1 - fy : fy) * ((k & 4) == 0 ? 1 - fz : fz);
            if (w <= 0) {
               continue;
            }
            int i = at(bx + (k & 1), by + (k >> 1 & 1), bz + (k >> 2 & 1));
            boolean dark = i >= 0 && full[vox[i]];
            l += w * (i < 0 || dark ? cl : lamp[i]);
            s += w * (i < 0 ? 15 : dark ? cs : sky[i]);
            ao += w * (dark ? 0.3 : 1);
         }
      }
      l = Math.max(l, glow);
      double fl = l / 15, fs = s / 15;
      fl = fl / (4 - 3 * fl) * 1.5;
      fs = fs / (4 - 3 * fs);
      double[] c = {fl + fs, fl * ((fl * 0.6 + 0.4) * 0.6 + 0.4) + fs, fl * (fl * fl * 0.6 + 0.4) + fs};
      for (int i = 0; i < 3; i++) {
         double v = Math.min(1, c[i] * 0.96 + 0.03);
         v = v + (1 - Math.pow(1 - v, 4) - v) * 0.5;
         c[i] = Math.min(1, v * 0.96 + 0.03) * (0.25 + 0.75 * ao);
      }
      return c;
   }

   static BufferedImage draw(double[] v, int w, int h) {
      BufferedImage im = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
      double yaw = Math.toRadians(v[3]), pitch = Math.toRadians(v[4]), k = Math.tan(Math.toRadians(35));
      double fx = -Math.sin(yaw) * Math.cos(pitch), fy = -Math.sin(pitch), fz = Math.cos(yaw) * Math.cos(pitch);
      double rx = -Math.cos(yaw), rz = -Math.sin(yaw);
      double ux = -rz * fy, uy = rz * fx - rx * fz, uz = rx * fy;
      IntStream.range(0, h).parallel().forEach(j -> {
         for (int i = 0; i < w; i++) {
            double a = (2.0 * i / w - 1) * k * w / h, b = (1 - 2.0 * j / h) * k;
            double[] c = ray(v[0], v[1] + 1.62, v[2], fx + rx * a + ux * b + 1e-9, fy + uy * b + 1e-9, fz + rz * a + uz * b + 1e-9);
            im.setRGB(i, j, (int) (Math.min(1, c[0]) * 255) << 16 | (int) (Math.min(1, c[1]) * 255) << 8 | (int) (Math.min(1, c[2]) * 255));
         }
      });
      return im;
   }

   // ---- walking ----
   static List<AABB> solid(int x, int y, int z) {
      BlockState s = get(x, y, z);
      if (s.isAir() || s.getBlock() instanceof DoorBlock || s.getBlock() instanceof FenceGateBlock) {
         return List.of();
      }
      return s.getCollisionShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO).toAabbs();
   }

   static boolean fits(double x, double y, double z) {
      AABB me = new AABB(x - 0.3, y + 0.001, z - 0.3, x + 0.3, y + 1.8, z + 0.3);
      for (int a = (int) Math.floor(me.minX); a <= Math.floor(me.maxX); a++) {
         for (int b = (int) Math.floor(me.minY) - 1; b <= Math.floor(me.maxY); b++) {
            for (int c = (int) Math.floor(me.minZ); c <= Math.floor(me.maxZ); c++) {
               for (AABB s : solid(a, b, c)) {
                  if (s.move(a, b, c).intersects(me)) {
                     return false;
                  }
               }
            }
         }
      }
      return true;
   }

   /** The heights a hunter can stand at in the middle of a column's cell y. */
   static double top(int x, int y, int z) {
      double t = -1;
      for (AABB s : solid(x, y, z)) {
         if (s.minX < 0.8 && s.maxX > 0.2 && s.minZ < 0.8 && s.maxZ > 0.2) {
            t = Math.max(t, y + s.maxY);
         }
      }
      return t;
   }

   /** -Dwhole=true walks the whole castle, doors open and one-block jumps allowed; otherwise the keep, steps only. */
   static final boolean WHOLE = Boolean.getBoolean("whole");

   static void walk(int sx, int sy, int sz) {
      record P(int x, int z, double y) {
      }
      Set<P> seen = new HashSet<>();
      ArrayDeque<P> q = new ArrayDeque<>();
      P first = new P(sx, sz, sy);
      q.add(first);
      seen.add(first);
      while (!q.isEmpty()) {
         P p = q.poll();
         for (Direction d : Direction.Plane.HORIZONTAL) {
            int x = p.x + d.getStepX(), z = p.z + d.getStepZ();
            if (at(x, sy, z) < 0 || !WHOLE && Citadel.rho(x, z) > 27 && Citadel.rho(x, z + 34) > 13 && (Math.abs(x) > 42 || Math.abs(z) > 11) && !(Math.abs(x) < 13 && z > 0 && z < 44) || WHOLE && p.y < Citadel.F - 1) {
               continue;
            }
            // a step up of 0.6 without a jump, a drop of at most 1
            for (int y = (int) Math.floor(p.y) + 1; y >= (int) Math.floor(p.y) - 2; y--) {
               double t = top(x, y, z);
               if (t < 0 || t > p.y + (WHOLE ? 1.05 : 0.6) || t < p.y - 1.01) {
                  continue;
               }
               P n = new P(x, z, t);
               if (fits(x + 0.5, t, z + 0.5) && fits((p.x + x) / 2.0 + 0.5, Math.max(t, p.y), (p.z + z) / 2.0 + 0.5) && seen.add(n)) {
                  q.add(n);
               }
               break;
            }
         }
      }
      TreeMap<Integer, Integer> byLevel = new TreeMap<>();
      for (P p : seen) {
         byLevel.merge((int) Math.floor(p.y) - Citadel.F - 1, 1, Integer::sum);
      }
      System.out.println("places reached on foot, by height above the ground floor's own: " + byLevel);
      Set<Long> near = new HashSet<>();
      for (P p : seen) {
         near.add(BlockPos.asLong(p.x, (int) Math.floor(p.y), p.z));
      }
      // floor cells of each keep level that stand free but were not reached
      int[] levels = {0, 24, 32, 40, 48, 56, 64, 96, 120, 136};
      for (int l : levels) {
         StringBuilder map = new StringBuilder("level " + l + "\n");
         int lost = 0;
         for (int z = -47; z <= 27; z++) {
            for (int x = -27; x <= 27; x++) {
               boolean in = Citadel.rho(x, z) <= (l < 80 ? 25 : l < 120 ? 17 : 10) || l != 32 && l != 40 && l <= 64 && Citadel.rho(x, z + 34) <= 12;
               int y = Citadel.F + l;
               boolean reached = near.contains(BlockPos.asLong(x, y + 1, z)) || near.contains(BlockPos.asLong(x, y, z)) || near.contains(BlockPos.asLong(x, y + 2, z));
               boolean stand = in && top(x, y, z) == y + 1 && fits(x + 0.5, y + 1, z + 0.5);
               lost += stand && !reached ? 1 : 0;
               map.append(!in ? ' ' : reached ? '.' : stand ? '!' : top(x, y, z) < 0 && top(x, y + 1, z) < 0 ? 'o' : '#');
            }
            map.append('\n');
         }
         System.out.println(map.append("free but not reached: ").append(lost));
      }
      for (int i = 0; i < vox.length; i++) {
         if (states.get(vox[i]).is(Blocks.CHEST)) {
            int x = i % NX + X0, z = i / NX % NZ + Z0, y = i / NX / NZ + Y0;
            boolean ok = false;
            for (int a = -2; a <= 2; a++) {
               for (int b = -1; b <= 1; b++) {
                  for (int c = -2; c <= 2; c++) {
                     ok |= near.contains(BlockPos.asLong(x + a, y + b, z + c));
                  }
               }
            }
            System.out.println("chest " + x + " " + (y - Citadel.F) + " " + z + (ok ? " in reach" : " NOT REACHED") + (get(x, y + 1, z).isRedstoneConductor(EmptyBlockGetter.INSTANCE, BlockPos.ZERO) ? " LID BLOCKED" : ""));
         }
      }
   }

   static void sanity() {
      Map<String, Integer> bad = new TreeMap<>();
      Map<String, String> where = new HashMap<>();
      for (int i = 0; i < vox.length; i++) {
         BlockState s = states.get(vox[i]);
         int x = i % NX + X0, z = i / NX % NZ + Z0, y = i / NX / NZ + Y0;
         if (s.isAir() || y <= Y0 || y >= Y1 || Citadel.rho(x, z) > 25 && Citadel.rho(x, z + 34) > 12) {
            continue;
         }
         String why = null;
         BlockState under = get(x, y - 1, z), over = get(x, y + 1, z);
         Block b = s.getBlock();
         boolean footed = under.isFaceSturdy(EmptyBlockGetter.INSTANCE, BlockPos.ZERO, Direction.UP, SupportType.CENTER);
         boolean hung = over.isFaceSturdy(EmptyBlockGetter.INSTANCE, BlockPos.ZERO, Direction.DOWN, SupportType.CENTER) || over.is(Blocks.CHAIN) || over.is(Blocks.IRON_BARS);
         if (b instanceof LanternBlock) {
            why = s.getValue(LanternBlock.HANGING) ? hung ? null : "lantern hangs from nothing" : footed ? null : "lantern stands on nothing";
         } else if (b instanceof CandleBlock || b instanceof FlowerPotBlock) {
            why = footed ? null : "candle or pot stands on nothing";
         } else if (b instanceof CarpetBlock || b instanceof SkullBlock) {
            why = under.isAir() ? "carpet or skull over nothing" : null;
         } else if (b instanceof WallBannerBlock || b instanceof LadderBlock || b instanceof WallTorchBlock || b instanceof WallSkullBlock) {
            Direction f = s.getValue(HorizontalDirectionalBlock.FACING).getOpposite();
            BlockState back = get(x + f.getStepX(), y, z + f.getStepZ());
            why = back.isSolid() ? null : "wall piece without a wall";
         } else if (b instanceof ChainBlock && s.getValue(ChainBlock.AXIS) == Direction.Axis.Y) {
            why = over.isAir() ? "chain hangs from nothing" : null;
         } else if (b instanceof BedBlock) {
            Direction f = BedBlock.getConnectedDirection(s);
            BlockState o = get(x + f.getStepX(), y, z + f.getStepZ());
            why = o.is(b) && o.getValue(BedBlock.PART) != s.getValue(BedBlock.PART) && o.getValue(BedBlock.FACING) == s.getValue(BedBlock.FACING) ? null : "half a bed";
         } else if (b instanceof AmethystClusterBlock) {
            Direction f = s.getValue(AmethystClusterBlock.FACING).getOpposite();
            why = get(x + f.getStepX(), y + f.getStepY(), z + f.getStepZ()).isAir() ? "cluster on nothing" : null;
         } else {
            boolean alone = true;
            for (Direction f : Direction.values()) {
               alone &= get(x + f.getStepX(), y + f.getStepY(), z + f.getStepZ()).isAir();
            }
            why = alone ? "floating alone" : null;
         }
         if (why != null) {
            bad.merge(why, 1, Integer::sum);
            where.merge(why, " " + BuiltInRegistries.BLOCK.getKey(b).getPath() + "@" + x + "," + (y - Citadel.F) + "," + z, (p, q) -> p.length() > 500 ? p : p + q);
         }
      }
      bad.forEach((k, v) -> System.out.println(v + " x " + k + ":" + where.get(k)));
   }

   public static void main(String[] args) throws Exception {
      net.neoforged.fml.loading.LoadingModList.of(List.of(), List.of(), List.of(), List.of(), Map.of());
      net.minecraft.SharedConstants.tryDetectVersion();
      net.minecraft.server.Bootstrap.bootStrap();
      long t0 = System.nanoTime();
      build();
      System.out.printf("built in %.1f s, %d kinds of block%n", (System.nanoTime() - t0) / 1e9, states.size());
      if (args[0].equals("sum")) {
         long h = 1125899906842597L;
         for (int i = 0; i < vox.length; i++) {
            h = h * 31 + states.get(vox[i]).toString().hashCode();
         }
         System.out.printf("%016x%n", h);
         return;
      }
      if (args[0].equals("walk")) {
         walk(args.length > 3 ? Integer.parseInt(args[1]) : 0, args.length > 3 ? Integer.parseInt(args[2]) : Citadel.F + 1, args.length > 3 ? Integer.parseInt(args[3]) : 12);
         sanity();
         return;
      }
      assets = new ZipFile(System.getProperty("assets"));
      // a banner hangs down over the block under it
      int banners = 0;
      for (int i = vox.length - 1; i >= NX * NZ; i--) {
         if (states.get(vox[i]).getBlock() instanceof WallBannerBlock && vox[i - NX * NZ] == 0) {
            vox[i - NX * NZ] = vox[i];
            banners++;
            i--;
         }
      }
      light();
      models();
      File out = new File(args[2]);
      out.mkdirs();
      List<String> only = args.length > 3 ? List.of(args[3].split(",")) : List.of("");
      List<String[]> views = Files.readAllLines(Path.of(args[1])).stream().map(String::trim).filter(l -> !l.isEmpty() && !l.startsWith("#")).map(l -> l.split("\\s+"))
            .filter(p -> only.stream().anyMatch(p[0]::startsWith)).toList();
      int w = Integer.getInteger("w", 800), h = w * 9 / 16;
      // four to a sheet, so a room can be judged at one look
      for (int i = 0; i < views.size(); i += 4) {
         int n = Math.min(4, views.size() - i);
         BufferedImage sheet = new BufferedImage(n == 1 ? w : w * 2, n <= 2 ? h : h * 2, BufferedImage.TYPE_INT_RGB);
         StringBuilder name = new StringBuilder();
         for (int j = 0; j < n; j++) {
            String[] p = views.get(i + j);
            BufferedImage im = draw(new double[]{Double.parseDouble(p[1]), Double.parseDouble(p[2]), Double.parseDouble(p[3]), Double.parseDouble(p[4]), Double.parseDouble(p[5])}, w, h);
            sheet.getGraphics().drawImage(im, j % 2 * w, j / 2 * h, null);
            sheet.getGraphics().drawString(p[0], j % 2 * w + 8, j / 2 * h + 16);
         }
         File f = new File(out, String.format("sheet-%02d-%s.png", i / 4, views.get(i)[0]));
         ImageIO.write(sheet, "png", f);
         System.out.println(f.getPath());
      }
      System.out.printf("done in %.1f s%n", (System.nanoTime() - t0) / 1e9);
   }
}
