import com.hollowcrown.Camps;
import com.hollowcrown.Terrain;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.LongAdder;
import java.util.stream.*;
import java.util.zip.*;

/**
 * Compares two saved proof worlds column by column: what the game really made, camps and Citadel included.
 *   java -cp <new classes> WorldCheck.java <region folder before> <region folder after>
 * Reports the locked columns (950 or more from the centre, or on the mountains) and the Citadel's (on or inside its
 * crag) that differ, and any water on the valley's columns after.
 */
public class WorldCheck {
   static final class Chunk { final Map<Integer, String[]> pal = new HashMap<>(); final Map<Integer, long[]> data = new HashMap<>(); final TreeSet<Integer> ys = new TreeSet<>(); }

   static double crag(int x, int z) {
      double a = x / 96.0, b = (z - 31) / 100.0;
      return (Math.sqrt(Math.sqrt(a * a * a * a + b * b * b * b)) - 1) * 98;
   }

   static boolean camp(int x, int z) {
      return Camps.ALL.stream().anyMatch(c -> Math.hypot(x - c.x(), z - c.z()) < 40);
   }

   public static void main(String[] args) throws Exception {
      Path before = Path.of(args[0]), after = Path.of(args[1]);
      LongAdder chunks = new LongAdder(), locked = new LongAdder(), lockedOff = new LongAdder(), castle = new LongAdder(), castleOff = new LongAdder(), valley = new LongAdder(), wet = new LongAdder();
      ConcurrentMap<String, LongAdder> where = new ConcurrentHashMap<>();
      List<Path> files;
      try (Stream<Path> s = Files.list(after)) { files = s.filter(p -> p.toString().endsWith(".mca") && Files.exists(before.resolve(p.getFileName()))).toList(); }
      files.parallelStream().forEach(p -> {
         try {
            byte[] a = Files.readAllBytes(before.resolve(p.getFileName())), b = Files.readAllBytes(p);
            String[] name = p.getFileName().toString().split("\\.");
            int rx = Integer.parseInt(name[1]), rz = Integer.parseInt(name[2]);
            for (int i = 0; i < 1024; i++) {
               int x0 = (rx * 32 + (i & 31)) * 16, z0 = (rz * 32 + (i >> 5)) * 16;
               if (Math.hypot(x0 + 8, z0 + 8) > 3000) continue;
               Chunk ca = chunk(a, i), cb = chunk(b, i);
               if (ca == null || cb == null) continue;
               chunks.increment();
               TreeSet<Integer> ys = new TreeSet<>(ca.ys); ys.addAll(cb.ys);
               for (int c = 0; c < 256; c++) {
                  int x = x0 + (c & 15), z = z0 + (c >> 4);
                  double r = Math.hypot(x, z), t = crag(x, z);
                  boolean lock = r >= 950 || Terrain.mountain(x, z) > 0, cit = t <= 0;
                  boolean off = false;
                  String first = "";
                  int water = Integer.MIN_VALUE;
                  for (int sy : ys) {
                     for (int y = 0; y < 16; y++) {
                        String m = at(ca, sy, y << 8 | c), n = at(cb, sy, y << 8 | c);
                        if (!off && !m.equals(n)) { off = true; first = (sy * 16 + y) + " " + m + " -> " + n; }
                        if (sy >= 5 && (n.startsWith("minecraft:water") || n.contains("waterlogged=true"))) water = sy * 16 + y;
                     }
                  }
                  if (lock) { locked.increment(); if (off) { lockedOff.increment(); note(where, "locked differs", x, z, first); } }
                  else if (cit) { castle.increment(); if (off) { castleOff.increment(); note(where, "castle differs", x, z, first); } }
                  else { valley.increment(); if (water != Integer.MIN_VALUE) { wet.increment(); note(where, "valley water", x, z, "y " + water + (camp(x, z) ? " in a camp" : "")); } }
               }
            }
         } catch (IOException e) { throw new UncheckedIOException(e); }
      });
      System.out.printf("%d chunks in both%nlocked columns %d, different %d%ncastle columns %d, different %d%nvalley columns %d, with water %d%n", chunks.sum(), locked.sum(), lockedOff.sum(), castle.sum(), castleOff.sum(), valley.sum(), wet.sum());
      new TreeMap<>(where).forEach((k, v) -> System.out.println("  " + k + "  x" + v.sum() + "  first " + FIRST.get(k)));
   }

   static final ConcurrentMap<String, String> FIRST = new ConcurrentHashMap<>();
   static void note(ConcurrentMap<String, LongAdder> w, String kind, int x, int z, String what) {
      String k = kind + " near " + Math.round(x / 64.0) * 64 + "," + Math.round(z / 64.0) * 64;
      w.computeIfAbsent(k, q -> new LongAdder()).increment();
      FIRST.putIfAbsent(k, x + "," + z + " " + what);
   }

   static String at(Chunk c, int sy, int i) {
      String[] pal = c.pal.get(sy);
      if (pal == null) return "minecraft:air";
      long[] d = c.data.get(sy);
      if (d == null || pal.length == 1) return pal[0];
      int bits = Math.max(4, 32 - Integer.numberOfLeadingZeros(pal.length - 1)), per = 64 / bits;
      return pal[(int) (d[i / per] >>> i % per * bits & (1L << bits) - 1)];
   }

   static Chunk chunk(byte[] f, int i) throws IOException {
      if (f.length < 8192) return null;
      int off = ((f[i * 4] & 255) << 16 | (f[i * 4 + 1] & 255) << 8 | f[i * 4 + 2] & 255) * 4096;
      if (off == 0) return null;
      int len = (f[off] & 255) << 24 | (f[off + 1] & 255) << 16 | (f[off + 2] & 255) << 8 | f[off + 3] & 255, type = f[off + 4];
      InputStream in = new ByteArrayInputStream(f, off + 5, len - 1);
      in = type == 2 ? new InflaterInputStream(in) : type == 1 ? new GZIPInputStream(in) : in;
      try (DataInputStream d = new DataInputStream(new BufferedInputStream(in, 1 << 16))) {
         d.readByte(); d.readUTF();
         Map<?, ?> root = (Map<?, ?>) tag(d, 10);
         if (!"minecraft:full".equals(root.get("Status"))) return null;
         Chunk c = new Chunk();
         for (Object o : (List<?>) root.get("sections")) {
            Map<?, ?> s = (Map<?, ?>) o;
            Map<?, ?> st = (Map<?, ?>) s.get("block_states");
            if (st == null) continue;
            int y = ((Number) s.get("Y")).intValue();
            c.ys.add(y);
            c.pal.put(y, ((List<?>) st.get("palette")).stream().map(q -> { Map<?, ?> m = (Map<?, ?>) q; Object pr = m.get("Properties"); return m.get("Name") + (pr == null ? "" : new TreeMap<>((Map<?, ?>) pr).toString()); }).toArray(String[]::new));
            if (st.get("data") != null) c.data.put(y, (long[]) st.get("data"));
         }
         return c;
      }
   }

   static Object tag(DataInputStream d, int t) throws IOException {
      switch (t) {
         case 1: return d.readByte();
         case 2: return d.readShort();
         case 3: return d.readInt();
         case 4: return d.readLong();
         case 5: return d.readFloat();
         case 6: return d.readDouble();
         case 7: { byte[] b = new byte[d.readInt()]; d.readFully(b); return b; }
         case 8: return d.readUTF();
         case 9: { int k = d.readByte(), n = d.readInt(); List<Object> l = new ArrayList<>(); for (int i = 0; i < n; i++) l.add(tag(d, k)); return l; }
         case 10: { Map<String, Object> m = new HashMap<>(); for (int k; (k = d.readByte()) != 0;) { String s = d.readUTF(); m.put(s, tag(d, k)); } return m; }
         case 11: { int[] a = new int[d.readInt()]; for (int i = 0; i < a.length; i++) a[i] = d.readInt(); return a; }
         case 12: { long[] a = new long[d.readInt()]; for (int i = 0; i < a.length; i++) a[i] = d.readLong(); return a; }
         default: throw new IOException("tag " + t);
      }
   }
}
