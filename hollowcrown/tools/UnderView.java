package com.hollowcrown;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.PrintStream;
import java.nio.file.*;
import java.util.*;
import java.util.stream.IntStream;
import javax.imageio.ImageIO;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Greywaste's ways down without the game: pictures with the game's own light (each lamp spreads as in the game, the
 * sky falls in through the openings), and a walk that proves every chest can be reached and every place left again.
 * Started by hollowcrown/tools/under-view.sh. View line: `name site dx dy dz yaw pitch [bright]`, eyes at dx, dz from the site's
 * middle and dy over its ground; `bright` lights everything, to look at shapes.
 */
public final class UnderView {
   static int[] sky, lamp;
   static int cx, cz, g;

   public static void main(String[] a) throws Exception {
      PrintStream out = System.out;
      net.neoforged.fml.loading.LoadingModList.of(List.of(), List.of(), List.of(), List.of(), Map.of());
      net.minecraft.SharedConstants.tryDetectVersion();
      net.minecraft.server.Bootstrap.bootStrap();
      if (Block.getId(Blocks.STONE.defaultBlockState()) <= 0) {
         net.minecraft.core.registries.BuiltInRegistries.BLOCK.forEach(b -> b.getStateDefinition().getPossibleStates().forEach(Block.BLOCK_STATE_REGISTRY::add));
      }
      List<String[]> views = new ArrayList<>();
      for (String line : Files.readAllLines(Path.of(a[0]))) {
         String[] p = line.trim().split("\\s+");
         if (p.length >= 7 && !p[0].startsWith("#")) {
            views.add(p);
         }
      }
      new File(a[1]).mkdirs();
      for (Waste.Site s : Waste.SITES) {
         if (s.rank() != Waste.Rank.UNDER || a.length > 2 && !a[2].isEmpty() && !Arrays.asList(a[2].split(",")).contains(s.name())) {
            continue;
         }
         long from = System.nanoTime();
         cx = s.x();
         cz = s.z();
         g = Terrain.height(cx, cz);
         RenderPlace.X0 = (cx >> 4 << 4) - 112;
         RenderPlace.X1 = RenderPlace.X0 + 239;
         RenderPlace.Z0 = (cz >> 4 << 4) - 112;
         RenderPlace.Z1 = RenderPlace.Z0 + 239;
         RenderPlace.build();
         light();
         RenderPlace.shape = new double[RenderPlace.vox.length][][];
         IntStream.range(0, RenderPlace.vox.length).parallel().forEach(n -> RenderPlace.shape[n] = RenderPlace.vox[n].isAir() || RenderPlace.vox[n].is(Blocks.WATER) ? null : RenderPlace.boxes(RenderPlace.vox[n]));
         out.println("== " + s.name() + " ground " + g);
         walk(s, out);
         List<String> sheet = new ArrayList<>();
         for (String[] p : views) {
            if (p[1].equals(s.name())) {
               draw(p, a[1]);
               sheet.add(p[0]);
            }
         }
         sheet(a[1], s.name(), sheet);
         out.println("   " + (System.nanoTime() - from) / 1000000 + " ms");
      }
      out.flush();
      System.exit(0);
   }

   /** All of one place on one picture, two abreast. */
   static void sheet(String folder, String name, List<String> views) throws Exception {
      BufferedImage all = new BufferedImage(1600, 500 * ((views.size() + 1) / 2) + 1, BufferedImage.TYPE_INT_RGB);
      for (int i = 0; i < views.size(); i++) {
         all.getGraphics().drawImage(ImageIO.read(new File(folder, views.get(i) + ".png")), i % 2 * 800, i / 2 * 500, null);
      }
      ImageIO.write(all, "jpg", new File(folder, name + ".jpg"));
   }

   // ---- light, as the game spreads it

   static void light() {
      BlockState[] vox = RenderPlace.vox;
      int nx = 240, nz = 240, ny = vox.length / nx / nz, n = vox.length;
      sky = new int[n];
      lamp = new int[n];
      int[] block = new int[n];
      IntStream.range(0, n).parallel().forEach(i -> block[i] = vox[i].isAir() ? 0 : vox[i].getLightBlock(EmptyBlockGetter.INSTANCE, BlockPos.ZERO));
      ArrayDeque<Integer> q = new ArrayDeque<>();
      for (int i = 0; i < n; i++) {
         lamp[i] = vox[i].getLightEmission();
         if (lamp[i] > 0) {
            q.add(i);
         }
      }
      spread(lamp, block, q, nx, ny, nz);
      for (int x = 0; x < nx; x++) {
         for (int z = 0; z < nz; z++) {
            for (int y = ny - 1; y >= 0; y--) {
               int i = (y * nz + z) * nx + x;
               if (block[i] > 0) {
                  break;
               }
               sky[i] = 15;
               q.add(i);
            }
         }
      }
      spread(sky, block, q, nx, ny, nz);
   }

   static void spread(int[] l, int[] block, ArrayDeque<Integer> q, int nx, int ny, int nz) {
      int[] step = {1, -1, nx, -nx, nx * nz, -nx * nz};
      while (!q.isEmpty()) {
         int i = q.poll(), x = i % nx, z = i / nx % nz, y = i / nx / nz;
         for (int d = 0; d < 6; d++) {
            if (d == 0 && x == nx - 1 || d == 1 && x == 0 || d == 2 && z == nz - 1 || d == 3 && z == 0 || d == 4 && y == ny - 1 || d == 5 && y == 0) {
               continue;
            }
            int j = i + step[d], v = l[i] - Math.max(1, block[j]);
            if (v > l[j]) {
               l[j] = v;
               q.add(j);
            }
         }
      }
   }

   static double curve(double l) {
      double f = l / 15;
      return f / (4 - 3 * f);
   }

   /** Smooth light: the open cells round a point, by nearness. */
   static double soft(int[] l, double x, double y, double z) {
      double sum = 0, w = 0;
      int bx = (int) Math.floor(x - 0.5), by = (int) Math.floor(y - 0.5), bz = (int) Math.floor(z - 0.5);
      for (int i = 0; i < 8; i++) {
         int px = bx + (i & 1), py = by + (i >> 1 & 1), pz = bz + (i >> 2);
         if (px < RenderPlace.X0 || px > RenderPlace.X1 || pz < RenderPlace.Z0 || pz > RenderPlace.Z1 || py < RenderPlace.Y0 || py > RenderPlace.Y1) {
            continue;
         }
         int n = RenderPlace.at(px, py, pz);
         double k = (1 - Math.abs(px + 0.5 - x)) * (1 - Math.abs(py + 0.5 - y)) * (1 - Math.abs(pz + 0.5 - z)) + 1e-4;
         if (RenderPlace.vox[n].isAir() || RenderPlace.vox[n].getLightBlock(EmptyBlockGetter.INSTANCE, BlockPos.ZERO) < 15) {
            sum += k * l[n];
            w += k;
         }
      }
      return w == 0 ? 0 : sum / w;
   }

   static void draw(String[] p, String folder) throws Exception {
      double ex = cx + 0.5 + Double.parseDouble(p[2]), ey = g + 1 + Double.parseDouble(p[3]), ez = cz + 0.5 + Double.parseDouble(p[4]);
      double yaw = Math.toRadians(Double.parseDouble(p[5])), pitch = Math.toRadians(Double.parseDouble(p[6]));
      boolean bright = p.length > 7;
      int w = 800, h = 500;
      double fx = -Math.sin(yaw) * Math.cos(pitch), fy = -Math.sin(pitch), fz = Math.cos(yaw) * Math.cos(pitch);
      double rx = -Math.cos(yaw), rz = -Math.sin(yaw);
      double ux = -rz * fy, uy = rz * fx - rx * fz, uz = rx * fy; // right x forward
      if (uy < 0) {
         ux = -ux; uy = -uy; uz = -uz;
      }
      double tan = Math.tan(Math.toRadians(37)), fux = ux, fuy = uy, fuz = uz;
      BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
      IntStream.range(0, h).parallel().forEach(py -> {
         for (int px = 0; px < w; px++) {
            double[] c = new double[3];
            for (int s = 0; s < 2; s++) {
               double sx = ((px + (s & 1) * 0.5 + 0.25) / w * 2 - 1) * tan * w / h, sy = (1 - (py + s * 0.5 + 0.25) / h * 2) * tan;
               double dx = fx + rx * sx + fux * sy, dy = fy + fuy * sy, dz = fz + rz * sx + fuz * sy, len = Math.sqrt(dx * dx + dy * dy + dz * dz);
               double[] t = trace(ex, ey, ez, dx / len, dy / len, dz / len, bright, (py * 7919 + px) * 4 + s);
               for (int i = 0; i < 3; i++) {
                  c[i] += t[i] / 2;
               }
            }
            int rgb = 0;
            for (int i = 0; i < 3; i++) {
               rgb = rgb << 8 | (int) (255 * Math.pow(Math.min(1, c[i]), 1 / 2.2));
            }
            img.setRGB(px, py, rgb);
         }
      });
      ImageIO.write(img, "png", new File(folder, p[0] + ".png"));
   }

   static double[] trace(double ox, double oy, double oz, double dx, double dy, double dz, boolean bright, int seed) {
      double wet = 0, far = 0;
      // how much water lies in the way
      for (double t = 0; t < 40; t += 0.25) {
         int x = (int) Math.floor(ox + dx * t), y = (int) Math.floor(oy + dy * t), z = (int) Math.floor(oz + dz * t);
         if (x < RenderPlace.X0 || x > RenderPlace.X1 || z < RenderPlace.Z0 || z > RenderPlace.Z1 || y < RenderPlace.Y0 || y > RenderPlace.Y1) {
            break;
         }
         BlockState s = RenderPlace.vox[RenderPlace.at(x, y, z)];
         if (s.is(Blocks.WATER)) {
            wet += 0.25;
         } else if (s.isCollisionShapeFullBlock(EmptyBlockGetter.INSTANCE, BlockPos.ZERO)) {
            break;
         }
      }
      RenderPlace.Hit hit = new RenderPlace.Hit();
      for (int tries = 0; tries < 12; tries++) {
         if (!RenderPlace.cast(ox, oy, oz, dx, dy, dz, 260, hit)) {
            return new double[] {0.42, 0.44, 0.47};
         }
         far += hit.t;
         RenderPlace.Skin skin = RenderPlace.skin(hit.state);
         int[][] tex = hit.ny > 0 ? skin.top() : hit.ny < 0 ? skin.bottom() : skin.side();
         int c = tex[Math.floorMod((int) (hit.v * tex.length), tex.length)][Math.floorMod((int) (hit.u * tex.length), tex.length)];
         double px = ox + dx * hit.t, py = oy + dy * hit.t, pz = oz + dz * hit.t;
         if ((c >>> 24) < 100 && !hit.state.isCollisionShapeFullBlock(EmptyBlockGetter.INSTANCE, BlockPos.ZERO)) {
            ox = px + dx * 0.02; oy = py + dy * 0.02; oz = pz + dz * 0.02;
            far += 0.02;
            continue;
         }
         double qx = px + hit.nx * 0.02, qy = py + hit.ny * 0.02, qz = pz + hit.nz * 0.02;
         double open = 0;
         for (int i = 0; i < 4; i++) {
            seed = seed * 1103515245 + 12345;
            double u1 = (seed >>> 8 & 0xFFFF) / 65536.0;
            seed = seed * 1103515245 + 12345;
            double u2 = (seed >>> 8 & 0xFFFF) / 65536.0 * Math.PI * 2, r = Math.sqrt(1 - u1 * u1);
            open += RenderPlace.cast(qx, qy, qz, r * Math.cos(u2) + hit.nx, r * Math.sin(u2) + hit.ny, 2 * u1 - 1 + hit.nz, 1.3, null) ? 0.5 : 1;
         }
         open /= 4;
         double face = hit.ny > 0 ? 1 : hit.ny < 0 ? 0.55 : hit.nz != 0 ? 0.82 : 0.65;
         double day = curve(soft(sky, qx, qy, qz)), fire = curve(soft(lamp, qx, qy, qz)), lit = hit.state.getLightEmission() > 0 ? 0.9 : 0;
         if (bright) {
            day = Math.max(day, 0.8);
         }
         double sunny = hit.ny > 0 || hit.nx < 0 ? 0.25 * (RenderPlace.cast(qx, qy, qz, -0.45, 0.8, -0.35, 200, null) ? 0 : 1) : 0;
         double k = face * open, haze = Math.exp(-far / 420), water = Math.exp(-wet * 0.16);
         double r = RenderPlace.lin(c >> 16) * (k * (0.035 + day * 0.85 + fire * 1.15) + sunny + lit);
         double gr = RenderPlace.lin(c >> 8) * (k * (0.035 + day * 0.87 + fire * 1.08) + sunny + lit);
         double b = RenderPlace.lin(c) * (k * (0.04 + day * 0.9 + fire * 1.0) + sunny * 0.9 + lit);
         if (wet > 0) {
            r = r * water * 0.55 + 0.004; gr = gr * water * 0.75 + 0.01; b = b * water * 0.95 + 0.016;
         }
         return new double[] {r * haze + 0.42 * (1 - haze), gr * haze + 0.44 * (1 - haze), b * haze + 0.47 * (1 - haze)};
      }
      return new double[] {0.1, 0.1, 0.1};
   }

   // ---- the walk

   static BlockState state(int x, int y, int z) {
      return RenderPlace.vox[RenderPlace.at(cx + x, y, cz + z)];
   }

   /** The height of the ground inside this cell for a walker: 0 to 1.5, or -1 where a body cannot be. */
   static double floorIn(int x, int y, int z) {
      double top = 0;
      BlockState s = state(x, y, z);
      if (s.isAir()) {
         return 0;
      }
      for (var b : s.getCollisionShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO).toAabbs()) {
         top = Math.max(top, b.maxY);
      }
      return top;
   }

   static boolean wet(int x, int y, int z) {
      return !state(x, y, z).getFluidState().isEmpty();
   }

   /** Feet height (absolute) if a hunter can stand or swim in this cell, else NaN: 1.8 high, a jump of 1.2, steps by columns. */
   static double feet(int x, int y, int z) {
      double in = floorIn(x, y, z);
      if (in >= 1) {
         return Double.NaN;
      }
      double at = y + in;
      for (int h = 1; h <= 2; h++) {
         if (y + h < at + 1.8 && floorIn(x, y + h, z) > 0) {
            double low = 1;
            for (var b : state(x, y + h, z).getCollisionShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO).toAabbs()) {
               low = Math.min(low, b.minY);
            }
            if (y + h + low < at + 1.8) {
               return Double.NaN;
            }
         }
      }
      double below = floorIn(x, y - 1, z);
      return in > 0 || below >= 1 || wet(x, y, z) ? Math.max(at, y - 1 + (below > 1 ? below : 0)) : Double.NaN;
   }

   static void walk(Waste.Site s, PrintStream out) {
      int R = s.reach() + 5, low = RenderPlace.Y0 + 3, high = g + 30;
      Map<Long, Set<Long>> to = new HashMap<>(), from = new HashMap<>();
      Map<Long, Double> spots = new HashMap<>();
      for (int x = -R; x <= R; x++) {
         for (int z = -R; z <= R; z++) {
            for (int y = low; y <= high; y++) {
               double f = feet(x, y, z);
               if (!Double.isNaN(f)) {
                  spots.put(BlockPos.asLong(x, y, z), f);
               }
            }
         }
      }
      for (var e : spots.entrySet()) {
         BlockPos p = BlockPos.of(e.getKey());
         for (int[] d : new int[][] {{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
            int x = p.getX() + d[0], z = p.getZ() + d[1];
            for (int y = p.getY() + 1; y >= low; y--) {
               long k = BlockPos.asLong(x, y, z);
               Double f = spots.get(k);
               if (f != null) {
                  double up = f - e.getValue();
                  boolean room = up <= 0.01 || up <= 1.2 && floorIn(p.getX(), p.getY() + 2, p.getZ()) == 0;
                  if (room) {
                     to.computeIfAbsent(e.getKey(), q -> new HashSet<>()).add(k);
                     from.computeIfAbsent(k, q -> new HashSet<>()).add(e.getKey());
                  }
               }
               if (f != null || floorIn(x, y, z) >= 1 || y <= p.getY() && !Double.isNaN(floorIn(x, y, z)) && y < p.getY() && floorIn(x, y, z) > 0) {
                  if (y <= p.getY()) {
                     break;
                  }
               }
            }
         }
         // up and down in water
         for (int d = -1; d <= 1; d += 2) {
            long k = BlockPos.asLong(p.getX(), p.getY() + d, p.getZ());
            if (wet(p.getX(), p.getY(), p.getZ()) && spots.containsKey(k)) {
               to.computeIfAbsent(e.getKey(), q -> new HashSet<>()).add(k);
               from.computeIfAbsent(k, q -> new HashSet<>()).add(e.getKey());
            }
         }
      }
      long start = 0;
      for (int z = -R; z <= R && start == 0; z++) {
         long k = BlockPos.asLong(-R, Terrain.height(cx - R, cz + z) + 1, z);
         start = spots.containsKey(k) ? k : 0;
      }
      Set<Long> there = flood(start, to), back = flood(start, from);
      int below = 0, stuck = 0, dark = 0, bright = 0, sum = 0;
      StringBuilder where = new StringBuilder(), black = new StringBuilder();
      for (long k : there) {
         BlockPos p = BlockPos.of(k);
         if (p.getY() > Terrain.height(cx + p.getX(), cz + p.getZ()) - 3) {
            continue;
         }
         below++;
         int n = RenderPlace.at(cx + p.getX(), p.getY(), cz + p.getZ()), l = Math.max(lamp[n], sky[n]);
         sum += l;
         bright += lamp[n] >= 12 ? 1 : 0;
         if (l < 2) {
            dark++;
            if (dark % 12 == 1) {
               black.append(" ").append(p.getX()).append(",").append(p.getY() - g).append(",").append(p.getZ());
            }
         }
         if (!back.contains(k)) {
            stuck++;
            if (stuck < 8) {
               where.append(" ").append(p.getX()).append(",").append(p.getY() - g).append(",").append(p.getZ());
            }
         }
      }
      out.printf("   %d spots to stand below, mean light %.1f, darker than 2: %d%s, lamp light 12 or more: %d; no way back from %d%s%n", below, below == 0 ? 0 : (double) sum / below, dark, black, bright, stuck, where);
      for (int x = -s.reach(); x <= s.reach(); x++) {
         for (int z = -s.reach(); z <= s.reach(); z++) {
            for (int y = low; y <= high; y++) {
               if (state(x, y, z).getBlock() instanceof ChestBlock) {
                  boolean ok = false;
                  for (int[] d : new int[][] {{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
                     for (int dy = -1; dy <= 1; dy++) {
                        long k = BlockPos.asLong(x + d[0], y + dy, z + d[1]);
                        ok |= there.contains(k) && back.contains(k);
                     }
                  }
                  boolean opens = !state(x, y + 1, z).isRedstoneConductor(EmptyBlockGetter.INSTANCE, BlockPos.ZERO);
                  out.printf("   chest %d,%d,%d %s%s%n", x, y - g, z, ok ? "reached" : "NOT REACHED", opens ? "" : ", LID BLOCKED");
               }
            }
         }
      }
      for (int[] at : WasteUnder.GUARDS.get(s.name())) {
         boolean room = true;
         for (int h = 0; h < 3; h++) {
            room &= floorIn(at[0], g + at[1] + h, at[2]) == 0;
         }
         boolean ground = floorIn(at[0], g + at[1] - 1, at[2]) >= 0.5, on = there.contains(BlockPos.asLong(at[0], g + at[1], at[2]));
         out.printf("   guard %d,%d,%d %s%n", at[0], at[1], at[2], room && ground && on ? "stands" : "BAD room " + room + " ground " + ground + " walked " + on);
      }
      // a water block must be held on every side and below
      int leaks = 0, hanging = 0;
      StringBuilder drip = new StringBuilder();
      for (int x = -s.reach(); x <= s.reach(); x++) {
         for (int z = -s.reach(); z <= s.reach(); z++) {
            for (int y = low; y <= high; y++) {
               BlockState b = state(x, y, z);
               if (wet(x, y, z) && (state(x + 1, y, z).isAir() || state(x - 1, y, z).isAir() || state(x, y, z + 1).isAir() || state(x, y, z - 1).isAir() || state(x, y - 1, z).isAir()) && ++leaks < 6) {
                  drip.append(" ").append(x).append(",").append(y - g).append(",").append(z);
               }
               if (b.getBlock() instanceof FallingBlock && state(x, y - 1, z).isAir() && ++hanging < 6) {
                  drip.append(" falling ").append(x).append(",").append(y - g).append(",").append(z);
               }
            }
         }
      }
      out.printf("   water that would run: %d, loose blocks over air: %d%s%n", leaks, hanging, drip);
   }

   static Set<Long> flood(long start, Map<Long, Set<Long>> edges) {
      Set<Long> seen = new HashSet<>(Set.of(start));
      ArrayDeque<Long> q = new ArrayDeque<>(seen);
      while (!q.isEmpty()) {
         for (long k : edges.getOrDefault(q.poll(), Set.of())) {
            if (seen.add(k)) {
               q.add(k);
            }
         }
      }
      return seen;
   }
}
