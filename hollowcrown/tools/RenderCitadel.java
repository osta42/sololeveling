package com.hollowcrown;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.stream.IntStream;
import javax.imageio.ImageIO;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.*;
import net.minecraft.world.phys.AABB;

/**
 * Builds the castle with the mod's own code, without starting the game: saves it, compares it with a saved one and
 * draws it with the game's own textures, sun, shadow and soft shade. Seconds a run. The game's pictures stay the
 * final check. Started by hollowcrown/tools/render-citadel.sh:
 *   time | save <file> | diff <old file> | views <view file> <out folder> [name part] | probe x y z
 */
public final class RenderCitadel {
   static final int X0 = -112, X1 = 127, Z0 = -80, Z1 = 223, Y0 = System.getenv("LOW") == null ? 96 : 16, Y1 = 367;
   static final int NX = X1 - X0 + 1, NZ = Z1 - Z0 + 1, NY = Y1 - Y0 + 1;
   static BlockState[] vox = new BlockState[NX * NY * NZ];
   /** The same blocks as their shapes, null for air: what a ray reads. */
   static double[][][] shape;

   static int at(int x, int y, int z) {
      return ((y - Y0) * NZ + z - Z0) * NX + x - X0;
   }

   public static void main(String[] a) throws Exception {
      PrintStream out = System.out;
      net.neoforged.fml.loading.LoadingModList.of(List.of(), List.of(), List.of(), List.of(), Map.of());
      net.minecraft.SharedConstants.tryDetectVersion();
      net.minecraft.server.Bootstrap.bootStrap();
      if (Block.getId(Blocks.STONE.defaultBlockState()) <= 0) {
         // the game numbers its block states while it loads mods; here nobody has
         BuiltInRegistries.BLOCK.forEach(b -> b.getStateDefinition().getPossibleStates().forEach(Block.BLOCK_STATE_REGISTRY::add));
      }
      long t = System.nanoTime();
      build();
      out.println("built in " + (System.nanoTime() - t) / 1000000 + " ms");
      switch (a[0]) {
         case "time" -> {
            // the best of twelve builds, to compare two versions of the source
            long best = Long.MAX_VALUE;
            for (int i = 0; i < 12; i++) {
               long from = System.nanoTime();
               build();
               best = Math.min(best, System.nanoTime() - from);
            }
            out.println("best build " + best / 1000000 + " ms");
         }
         case "save" -> save(a[1]);
         case "diff" -> diff(a[1], out);
         case "probe" -> {
            int x = Integer.parseInt(a[1]), z = Integer.parseInt(a[3]);
            for (int y = Integer.parseInt(a[2]); y < Integer.parseInt(a[2]) + 12; y++) {
               out.println(y + " " + vox[at(x, y, z)]);
            }
         }
         default -> views(a[1], a[2], a.length > 3 ? a[3] : "", out);
      }
      out.println("done in " + (System.nanoTime() - t) / 1000000 + " ms");
      out.flush();
      System.exit(0);
   }

   static void build() {
      List<int[]> chunks = new ArrayList<>();
      for (int cx = X0 >> 4; cx <= X1 >> 4; cx++) {
         for (int cz = Z0 >> 4; cz <= Z1 >> 4; cz++) {
            chunks.add(new int[] {cx, cz});
         }
      }
      BlockState air = Blocks.AIR.defaultBlockState();
      chunks.parallelStream().forEach(c -> {
         LevelChunkSection[] sections = new LevelChunkSection[24];
         for (int i = 0; i < 24; i++) {
            sections[i] = new LevelChunkSection(new PalettedContainer<>(Block.BLOCK_STATE_REGISTRY, air, PalettedContainer.Strategy.SECTION_STATES), null);
         }
         net.minecraft.world.level.LevelHeightAccessor height = net.minecraft.world.level.LevelHeightAccessor.create(0, 384);
         ProtoChunk chunk = new ProtoChunk(new net.minecraft.world.level.ChunkPos(c[0], c[1]), UpgradeData.EMPTY, sections, new net.minecraft.world.ticks.ProtoChunkTicks<>(),
               new net.minecraft.world.ticks.ProtoChunkTicks<>(), height, null, null);
         for (int x = c[0] * 16; x < c[0] * 16 + 16; x++) {
            for (int z = c[1] * 16; z < c[1] * 16 + 16; z++) {
               for (int y = 90; y <= Palace.Y0; y++) {
                  Marks.put(chunk, x, y, z, Blocks.GRASS_BLOCK.defaultBlockState());
               }
               Citadel.column(chunk, x, z);
            }
         }
         for (int x = c[0] * 16; x < c[0] * 16 + 16; x++) {
            for (int z = c[1] * 16; z < c[1] * 16 + 16; z++) {
               for (int y = Y0; y <= Y1; y++) {
                  vox[at(x, y, z)] = sections[y >> 4].getBlockState(x & 15, y & 15, z & 15);
               }
            }
         }
      });
   }

   static void save(String file) throws IOException {
      if (Block.getId(Blocks.STONE.defaultBlockState()) <= 0) {
         throw new IOException("block states have no numbers");
      }
      try (DataOutputStream o = new DataOutputStream(new BufferedOutputStream(new java.util.zip.GZIPOutputStream(new FileOutputStream(file))))) {
         for (BlockState s : vox) {
            o.writeInt(Block.getId(s));
         }
      }
   }

   static boolean solid(BlockState s) {
      return !s.isAir();
   }

   static boolean glass(BlockState s) {
      return s.getBlock() instanceof StainedGlassBlock || s.getBlock() instanceof StainedGlassPaneBlock || s.is(Blocks.TINTED_GLASS);
   }

   /** The castle's parts, by column, so a comparison can say where a change lies. */
   static String part(int x, int z) {
      Citadel.Tower t = Citadel.towerAt(x, z);
      if (t != null) {
         return "tower " + t.x() + "," + t.z();
      }
      double r = Citadel.rho(x, z);
      if (r <= 27) {
         return "keep";
      }
      if (Citadel.rho(x, z + 34) <= 14) {
         return "apse";
      }
      Citadel.Block b = Citadel.blockAt(x, z);
      return b != null ? "block " + b.id() : r <= 30 ? "round the keep" : Citadel.rim(x, z) > 0 ? "rock and land" : "open ground";
   }

   static void diff(String file, PrintStream out) throws IOException {
      BlockState[] old = new BlockState[vox.length];
      try (DataInputStream i = new DataInputStream(new BufferedInputStream(new java.util.zip.GZIPInputStream(new FileInputStream(file))))) {
         for (int n = 0; n < old.length; n++) {
            old[n] = Block.stateById(i.readInt());
         }
      }
      Map<String, int[]> parts = new TreeMap<>();
      int insideKeep = 0, glassMoved = 0, glassColour = 0, far = 0, higher = 0, under = 0;
      List<String> first = new ArrayList<>();
      for (int x = X0; x <= X1; x++) {
         for (int z = Z0; z <= Z1; z++) {
            double r = Citadel.rho(x, z);
            int topOld = 0, topNew = 0;
            int cover = Y1; // the old column's top: a change under it in another part is a change inside a room or a roof
            while (cover > Y0 && !solid(old[at(x, cover, z)])) {
               cover--;
            }
            for (int y = Y0; y <= Y1; y++) {
               BlockState o = old[at(x, y, z)], n = vox[at(x, y, z)];
               if (solid(o)) {
                  topOld = y;
               }
               if (solid(n)) {
                  topNew = y;
               }
               if (o == n) {
                  continue;
               }
               int[] c = parts.computeIfAbsent(part(x, z), k -> new int[4]);
               c[0]++;
               c[solid(o) ? solid(n) ? 1 : 2 : 3]++;
               int h = y - Citadel.F;
               if (r <= 27) {
                  int radius = h <= Citadel.TIER1 ? 27 : h <= Citadel.TIER2 ? 19 : 12;
                  if (r <= radius - 2 && h <= Citadel.TIER3 && Citadel.towerAt(x, z) == null) {
                     insideKeep++;
                     if (first.size() < 12) {
                        first.add("inside " + x + " " + h + " " + z + " " + o + " -> " + n);
                     }
                  }
               }
               if (y < cover && Citadel.blockAt(x, z) != null && r > 27) {
                  under++;
               }
               if (glass(o) != glass(n)) {
                  glassMoved++;
                  if (first.size() < 40 && glassMoved < 28) {
                     first.add("glass " + x + " " + h + " " + z + " " + o + " -> " + n);
                  }
               } else if (glass(o)) {
                  glassColour++;
               }
               if (!solid(o) && solid(n)) {
                  // how far a new block stands from the nearest old one (box distance)
                  int near = 9;
                  for (int d = 1; d <= 4 && near == 9; d++) {
                     for (int dx = -d; dx <= d && near == 9; dx++) {
                        for (int dz = -d; dz <= d && near == 9; dz++) {
                           int px = x + dx, pz = z + dz;
                           if (px >= X0 && px <= X1 && pz >= Z0 && pz <= Z1 && solid(old[at(px, y, pz)])) {
                              near = d;
                           }
                        }
                     }
                  }
                  if (near > 3) {
                     far++;
                     if (far < 12) {
                        first.add("far " + x + " " + h + " " + z + " " + n);
                     }
                  }
               }
            }
            if (topNew != topOld && Citadel.built(x, z)) {
               higher++;
               if (higher < 12) {
                  first.add("top " + x + " " + z + " " + (topOld - Citadel.F) + " -> " + (topNew - Citadel.F) + " " + part(x, z));
               }
            }
         }
      }
      parts.forEach((k, v) -> out.println(k + ": " + v[0] + " changed (" + v[1] + " swapped, " + v[2] + " removed, " + v[3] + " added)"));
      out.println("inside the keep's rooms: " + insideKeep + "; glass added or lost: " + glassMoved + ", recoloured: " + glassColour + "; new blocks over 3 from old ones: " + far
            + "; changed under the roofs of the straight parts, walls included: " + under + "; built columns whose top moved: " + higher);
      first.forEach(out::println);
   }

   // ---- drawing ----

   record Skin(int[][] side, int[][] top, int[][] bottom, int tint, float light) {
   }

   static final Map<BlockState, double[][]> BOXES = new java.util.concurrent.ConcurrentHashMap<>();
   static final Map<Block, Skin> SKINS = new java.util.concurrent.ConcurrentHashMap<>();
   static final double[][] NONE = {}, FULL = {{0, 0, 0, 1, 1, 1}};

   static double[][] boxes(BlockState s) {
      return BOXES.computeIfAbsent(s, k -> {
         if (k.isAir()) {
            return NONE;
         }
         if (!k.getFluidState().isEmpty() && k.is(Blocks.WATER)) {
            return FULL;
         }
         if (k.getBlock() instanceof BushBlock) {
            return new double[][] {{0.35, 0, 0.35, 0.65, 0.7, 0.65}};
         }
         List<AABB> l = k.getShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO).toAabbs();
         double[][] r = new double[l.size()][];
         for (int i = 0; i < r.length; i++) {
            AABB b = l.get(i);
            r[i] = new double[] {b.minX, b.minY, b.minZ, b.maxX, b.maxY, b.maxZ};
         }
         return r;
      });
   }

   static String read(String path) throws IOException {
      try (InputStream in = Blocks.class.getResourceAsStream("/assets/minecraft/" + path)) {
         return in == null ? null : new String(in.readAllBytes(), StandardCharsets.UTF_8);
      }
   }

   static int[][] texture(String name) throws IOException {
      if (name == null) {
         return new int[][] {{0xFF808080}};
      }
      try (InputStream in = Blocks.class.getResourceAsStream("/assets/minecraft/textures/" + name.replace("minecraft:", "") + ".png")) {
         BufferedImage img = ImageIO.read(in);
         int w = img.getWidth();
         int[][] px = new int[w][w];
         for (int y = 0; y < w; y++) {
            for (int x = 0; x < w; x++) {
               px[y][x] = img.getRGB(x, y);
            }
         }
         return px;
      }
   }

   static Skin skin(BlockState s) {
      return SKINS.computeIfAbsent(s.getBlock(), b -> {
         try {
            String id = BuiltInRegistries.BLOCK.getKey(b).getPath();
            Map<String, String> tex = new HashMap<>();
            if (id.equals("water")) {
               tex.put("all", "block/water_still");
            } else {
               String js = read("blockstates/" + id + ".json");
               java.util.regex.Matcher m = java.util.regex.Pattern.compile("\"model\"\\s*:\\s*\"([^\"]+)\"").matcher(js);
               String model = m.find() ? m.group(1) : null;
               while (model != null) {
                  String text = read("models/" + model.replace("minecraft:", "") + ".json");
                  if (text == null) {
                     break;
                  }
                  JsonObject o = JsonParser.parseString(text).getAsJsonObject();
                  if (o.has("textures")) {
                     o.getAsJsonObject("textures").entrySet().forEach(e -> tex.putIfAbsent(e.getKey(), e.getValue().getAsString()));
                  }
                  model = o.has("parent") ? o.get("parent").getAsString() : null;
               }
            }
            String any = tex.values().stream().filter(v -> !v.startsWith("#")).findFirst().orElse(null);
            String all = pick(tex, any, "all", "side", "wall", "pane", "cross", "texture", "particle");
            boolean green = b instanceof LeavesBlock && !id.contains("azalea") || id.equals("short_grass") || id.equals("fern") || id.contains("vine");
            return new Skin(texture(id.equals("grass_block") ? "block/dirt" : all), texture(pick(tex, all, "top", "end")), texture(pick(tex, all, "bottom", "end")),
                  id.equals("water") ? 0x3F76E4 : green ? 0x5A8A45 : 0, b.defaultBlockState().getLightEmission() / 15f);
         } catch (Exception e) {
            return new Skin(new int[][] {{0xFFFF00FF}}, new int[][] {{0xFFFF00FF}}, new int[][] {{0xFFFF00FF}}, 0, 0);
         }
      });
   }

   static String pick(Map<String, String> tex, String other, String... keys) {
      for (String k : keys) {
         String v = tex.get(k);
         while (v != null && v.startsWith("#")) {
            v = tex.get(v.substring(1));
         }
         if (v != null) {
            return v;
         }
      }
      return other;
   }

   static final class Hit {
      double t, u, v;
      int nx, ny, nz;
      BlockState state;
   }

   /** Walks a ray through the blocks; a shadow ray stops at the first hit. */
   static boolean cast(double ox, double oy, double oz, double dx, double dy, double dz, double max, Hit hit) {
      double t = 0;
      // enter the box
      double[] o = {ox, oy, oz}, d = {dx, dy, dz}, lo = {X0, Y0, Z0}, hi = {X1 + 1, Y1 + 1, Z1 + 1};
      double end = max;
      for (int i = 0; i < 3; i++) {
         if (Math.abs(d[i]) < 1e-9) {
            if (o[i] < lo[i] || o[i] >= hi[i]) {
               return false;
            }
            continue;
         }
         double a = (lo[i] - o[i]) / d[i], b = (hi[i] - o[i]) / d[i];
         t = Math.max(t, Math.min(a, b));
         end = Math.min(end, Math.max(a, b));
      }
      if (t >= end) {
         return false;
      }
      t += 1e-7;
      int x = (int) Math.floor(ox + dx * t), y = (int) Math.floor(oy + dy * t), z = (int) Math.floor(oz + dz * t);
      int sx = dx > 0 ? 1 : -1, sy = dy > 0 ? 1 : -1, sz = dz > 0 ? 1 : -1;
      double ix = 1 / dx, iy = 1 / dy, iz = 1 / dz;
      double tx = (x + (sx > 0 ? 1 : 0) - ox) * ix, ty = (y + (sy > 0 ? 1 : 0) - oy) * iy, tz = (z + (sz > 0 ? 1 : 0) - oz) * iz;
      if (dx == 0) tx = 1e30;
      if (dy == 0) ty = 1e30;
      if (dz == 0) tz = 1e30;
      while (x >= X0 && x <= X1 && y >= Y0 && y <= Y1 && z >= Z0 && z <= Z1) {
         double[][] s = shape[at(x, y, z)];
         if (s != null) {
            double best = 1e30;
            for (double[] b : s) {
               double near = -1e30, farT = 1e30;
               int axis = 0;
               double p0 = (x + b[0] - ox) * ix, p1 = (x + b[3] - ox) * ix;
               if (Math.min(p0, p1) > near) { near = Math.min(p0, p1); axis = 0; }
               farT = Math.min(farT, Math.max(p0, p1));
               p0 = (y + b[1] - oy) * iy; p1 = (y + b[4] - oy) * iy;
               if (Math.min(p0, p1) > near) { near = Math.min(p0, p1); axis = 1; }
               farT = Math.min(farT, Math.max(p0, p1));
               p0 = (z + b[2] - oz) * iz; p1 = (z + b[5] - oz) * iz;
               if (Math.min(p0, p1) > near) { near = Math.min(p0, p1); axis = 2; }
               farT = Math.min(farT, Math.max(p0, p1));
               if (near <= farT && near > 1e-6 && near < best && near < max) {
                  best = near;
                  if (hit == null) {
                     return true;
                  }
                  double hx = ox + dx * near - x, hy = oy + dy * near - y, hz = oz + dz * near - z;
                  hit.t = near;
                  hit.state = vox[at(x, y, z)];
                  hit.nx = axis == 0 ? -sx : 0;
                  hit.ny = axis == 1 ? -sy : 0;
                  hit.nz = axis == 2 ? -sz : 0;
                  hit.u = axis == 0 ? hz : hx;
                  hit.v = axis == 1 ? hz : 1 - hy;
               }
            }
            if (best < 1e29) {
               return true;
            }
         }
         if (tx < ty && tx < tz) {
            if (tx > max) return false;
            x += sx;
            tx += sx * ix;
         } else if (ty < tz) {
            if (ty > max) return false;
            y += sy;
            ty += sy * iy;
         } else {
            if (tz > max) return false;
            z += sz;
            tz += sz * iz;
         }
      }
      return false;
   }

   static void views(String file, String folder, String only, PrintStream out) throws IOException {
      shape = new double[vox.length][][];
      IntStream.range(0, vox.length).parallel().forEach(n -> shape[n] = vox[n].isAir() ? null : boxes(vox[n]));
      new File(folder).mkdirs();
      for (String line : Files.readAllLines(Path.of(file))) {
         String[] p = line.trim().split("\\s+");
         if (p.length < 6 || p[0].startsWith("#") || !Arrays.stream(only.split(",")).anyMatch(p[0]::contains)) {
            continue;
         }
         double cx = Double.parseDouble(p[1]), cy = p[2].startsWith("+") ? Palace.Y0 + 1 + Double.parseDouble(p[2]) : Double.parseDouble(p[2]), cz = Double.parseDouble(p[3]);
         double yaw = Math.toRadians(Double.parseDouble(p[4])), pitch = Math.toRadians(Double.parseDouble(p[5]));
         int w = 1100, h = 700;
         double f = h / 2.0 / Math.tan(Math.toRadians(35));
         double fx = -Math.sin(yaw) * Math.cos(pitch), fy = -Math.sin(pitch), fz = Math.cos(yaw) * Math.cos(pitch);
         double rx = -Math.cos(yaw), rz = -Math.sin(yaw);
         double ux = rz * fy * -1, uy = rz * fx - rx * fz, uz = rx * fy;
         if (uy < 0) { ux = -ux; uy = -uy; uz = -uz; }
         final double ax = ux, ay = uy, az = uz;
         // a late morning sun, on the side the camera looks from
         double lx = 0.55, ly = 0.62, lz = 0.56;
         if (p.length > 6 && p[6].contains("n")) lz = -lz;
         if (p.length > 6 && p[6].contains("w")) lx = -lx;
         final double sunX = lx, sunY = ly, sunZ = lz;
         BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
         IntStream.range(0, h).parallel().forEach(py -> {
            Hit hit = new Hit();
            int[] row = new int[w];
            for (int px = 0; px < w; px++) {
               double sr = 0, sg = 0, sb = 0;
               for (int aa = 0; aa < 2; aa++) {
                  double a = (px + 0.25 + aa * 0.5 - w / 2.0) / f, b = (h / 2.0 - py - 0.25 - aa * 0.5) / f;
                  double dx = fx + rx * a + ax * b, dy = fy + ay * b, dz = fz + rz * a + az * b, l = Math.sqrt(dx * dx + dy * dy + dz * dz);
                  dx /= l; dy /= l; dz /= l;
                  double[] c = shade(cx, cy, cz, dx, dy, dz, hit, sunX, sunY, sunZ, px * 7919 + py * 104729 + aa, 0);
                  sr += c[0]; sg += c[1]; sb += c[2];
               }
               row[px] = b8(sr / 2) << 16 | b8(sg / 2) << 8 | b8(sb / 2);
            }
            synchronized (img) {
               img.setRGB(0, py, w, 1, row, 0, w);
            }
         });
         ImageIO.write(img, "png", new File(folder, p[0] + ".png"));
         out.println(p[0]);
      }
   }

   static int b8(double v) {
      return (int) Math.max(0, Math.min(255, Math.pow(Math.max(0, v), 1 / 2.2) * 255));
   }

   static double[] shade(double ox, double oy, double oz, double dx, double dy, double dz, Hit hit, double sx, double sy, double sz, int seed, int deep) {
      if (!cast(ox, oy, oz, dx, dy, dz, 900, hit)) {
         if (dy < -0.01) {
            double t = (Palace.Y0 + 1 - oy) / dy;
            double fog = Math.min(1, t / 900);
            return new double[] {0.10 + 0.35 * fog, 0.17 + 0.33 * fog, 0.05 + 0.6 * fog};
         }
         double k = Math.max(0, dy);
         return new double[] {0.45 - 0.25 * k, 0.55 - 0.25 * k, 0.72 - 0.1 * k};
      }
      Skin skin = skin(hit.state);
      boolean turf = hit.state.is(Blocks.GRASS_BLOCK);
      int[][] tex = hit.ny > 0 ? skin.top : hit.ny < 0 ? skin.bottom : skin.side;
      int c = tex[Math.floorMod((int) (hit.v * tex.length), tex.length)][Math.floorMod((int) (hit.u * tex.length), tex.length)];
      double r = lin(c >> 16), g = lin(c >> 8), b = lin(c);
      if (turf && hit.ny > 0) {
         r *= 0.28; g *= 0.5; b *= 0.12; // grass_block_top is grey
      } else if (skin.tint != 0) {
         r *= lin(skin.tint >> 16) * 1.6;
         g *= lin(skin.tint >> 8) * 1.6;
         b *= lin(skin.tint) * 1.6;
      }
      double px = ox + dx * hit.t + hit.nx * 1e-4, py = oy + dy * hit.t + hit.ny * 1e-4, pz = oz + dz * hit.t + hit.nz * 1e-4, dist = hit.t;
      int nx = hit.nx, ny = hit.ny, nz = hit.nz;
      double ndl = nx * sx + ny * sy + nz * sz, sun = 0;
      if (ndl > 0 && !cast(px, py, pz, sx, sy, sz, 300, null)) {
         sun = ndl;
      }
      double open = 0;
      int n = 6;
      for (int i = 0; i < n; i++) {
         seed = seed * 1103515245 + 12345;
         double u1 = (seed >>> 8 & 0xFFFF) / 65536.0;
         seed = seed * 1103515245 + 12345;
         double u2 = (seed >>> 8 & 0xFFFF) / 65536.0 * Math.PI * 2, q = Math.sqrt(1 - u1 * u1);
         double vx = q * Math.cos(u2) + nx, vy = q * Math.sin(u2) + ny, vz = 2 * u1 - 1 + nz;
         double len = Math.sqrt(vx * vx + vy * vy + vz * vz) + 1e-9;
         open += cast(px, py, pz, vx / len, vy / len, vz / len, 6, null) ? 0.15 : 0.75 + 0.25 * vy / len;
      }
      open /= n;
      double face = ny > 0 ? 1 : ny < 0 ? 0.6 : nz != 0 ? 0.92 : 0.78;
      double amb = open * face * 0.95, li = skin.light;
      double fog = 1 - Math.exp(-dist / 1500);
      return new double[] {mix(r * (amb * 0.82 + sun * 1.9 + li), 0.45, fog), mix(g * (amb * 0.92 + sun * 1.75 + li * 0.8), 0.55, fog), mix(b * (amb * 1.1 + sun * 1.45 + li * 0.5), 0.72, fog)};
   }

   static double mix(double a, double b, double t) {
      return a + (b - a) * t;
   }

   static double lin(int v) {
      return Math.pow((v & 255) / 255.0, 2.2);
   }
}
