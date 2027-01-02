package com.huntercampaign.chapters;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * What one sees of the Rays' Shoal from afar, and what it tells. Round the dry pool stand the washers' lines, their white cloths
 * still on them, all blown one way. Over the far bank stands the frame for the one great cloth: empty, its beam cracked, black
 * rags at the corners, and scraps of the same black lie down the bank to the pool. On the banks lie the bones of the other rays,
 * who stayed when the water went. Nobody says a word about it.
 * <p>
 * Everything stands at least {@link #CLEAR} blocks from the middle, outside the level ground of the fight (Hollow Crown's
 * WasteSiteRaysShoal: level to 33, the Lord swims to 34 and counts as rock what stands within 38). Cloth and bones can be walked through.
 * Each piece is built once, as soon as its ground is loaded; a bone deep under its first post says that it has been.
 */
final class EndingShoal {
   static final double CLEAR = 40.0;
   private static final int QUIET = 2 | 16, DEEP = 4;
   private static final Block[] LINEN = {Blocks.WHITE_WOOL, Blocks.SNOW_BLOCK, Blocks.WHITE_WOOL, Blocks.CALCITE, Blocks.WHITE_CONCRETE_POWDER};

   private interface Work {
      void build(Site s);
   }

   /** A piece: its middle from the middle of the pool, how far it reaches, and what it is. */
   private record Piece(String name, int x, int z, int reach, Work work) {
   }

   private static final List<Piece> ALL = List.of(
      new Piece("frame", 0, -48, 18, EndingShoal::frame),
      new Piece("line.1", -19, 53, 11, s -> line(s, 9, 1)), new Piece("line.2", 20, 54, 11, s -> line(s, 9, 2)),
      new Piece("line.3", -22, 63, 11, s -> line(s, 8, 3)), new Piece("line.4", 21, 64, 11, s -> line(s, 8, 4)),
      new Piece("line.5", -30, -42, 11, s -> line(s, 9, 5)), new Piece("line.6", 29, -43, 11, s -> line(s, 9, 6)),
      new Piece("bones.1", -51, -12, 15, s -> bones(s, 0.25, 1.15)), new Piece("bones.2", 47, 22, 14, s -> bones(s, Math.PI - 0.5, 1.0)),
      new Piece("bones.3", 50, -38, 14, s -> bones(s, Math.PI - 0.65, 0.85)));

   private EndingShoal() {
   }

   /** Once a second. */
   static void tick(ServerPlayer hunter) {
      int[] pool = EndingSpots.field != null || !EndingBridge.crown() || !hunter.level().dimension().equals(Level.OVERWORLD) ? null : EndingBridge.place("rays-shoal");
      if (pool == null || Math.hypot(hunter.getX() - pool[0], hunter.getZ() - pool[1]) > 340.0) {
         return;
      }
      ServerLevel level = hunter.serverLevel();
      for (Piece piece : ALL) {
         int x = pool[0] + piece.x, z = pool[1] + piece.z;
         BlockPos mark = new BlockPos(x, EndingBridge.height(x, z) - DEEP, z);
         if (!loaded(level, mark, piece.reach) || level.getBlockState(mark).is(Blocks.BONE_BLOCK)) {
            continue;
         }
         level.setBlock(mark, Blocks.BONE_BLOCK.defaultBlockState(), QUIET);
         Site s = new Site(level, new BlockPos(x, EndingBridge.height(x, z) + 1, z));
         piece.work.build(s);
         Chapter4Cloth.write(level, s.zero, s.cloth, "shoal." + piece.name, new AABB(s.zero).inflate(piece.reach + 4.0, 40.0, piece.reach + 4.0));
         return; // one a second
      }
   }

   /** How many pieces stand, for the test. */
   static int built(ServerLevel level) {
      int[] pool = EndingBridge.place("rays-shoal");
      return (int)ALL.stream().filter(p -> level.getBlockState(new BlockPos(pool[0] + p.x, EndingBridge.height(pool[0] + p.x, pool[1] + p.z) - DEEP, pool[1] + p.z)).is(Blocks.BONE_BLOCK)).count();
   }

   static int pieces() {
      return ALL.size();
   }

   private static boolean loaded(ServerLevel level, BlockPos p, int reach) {
      for (int x = -1; x <= 1; x++) {
         for (int z = -1; z <= 1; z++) {
            if (!level.isLoaded(p.offset(x * reach, 0, z * reach))) {
               return false;
            }
         }
      }
      return true;
   }

   // ---------------------------------------------------------------- the ground it stands on

   private static final class Site {
      final ServerLevel level;
      final BlockPos zero;
      final Chapter4Cloth cloth = new Chapter4Cloth();

      Site(ServerLevel level, BlockPos zero) {
         this.level = level;
         this.zero = zero;
      }

      /** How high the ground is there, from the piece's own zero; its loose ash does not count. */
      double ground(double x, double z) {
         int wx = this.zero.getX() + (int)Math.floor(x), wz = this.zero.getZ() + (int)Math.floor(z);
         return EndingBridge.height(wx, wz) + 1 - this.zero.getY();
      }

      Vec3 on(double x, double up, double z) {
         return new Vec3(x, this.ground(x, z) + up, z);
      }

      void set(int x, int y, int z, BlockState state) {
         this.level.setBlock(this.zero.offset(x, y, z), state, QUIET);
      }

      /** A real post, sunk two blocks deep. */
      void post(int x, int z, int top, Block of) {
         for (int y = (int)this.ground(x + 0.5, z + 0.5) - 2; y <= top; y++) {
            this.set(x, y, z, of.defaultBlockState());
         }
      }
   }

   private static BlockState lying(Block log, Direction.Axis axis) {
      return log.defaultBlockState().setValue(RotatedPillarBlock.AXIS, axis);
   }

   // ---------------------------------------------------------------- the frame of the great cloth

   private static void frame(Site s) {
      Chapter4Cloth c = s.cloth;
      int top = 23;
      for (int side = -1; side <= 1; side += 2) {
         int x = side * 11;
         int low = (int)s.ground(x + 0.5, 0.5);
         // two timbers side by side below, one of them going on up
         s.post(x, 0, top + (side < 0 ? 3 : 2), Blocks.STRIPPED_BIRCH_LOG);
         s.post(x, 1, low + 12, Blocks.STRIPPED_BIRCH_LOG);
         s.post(x, -1, low + 6, Blocks.STRIPPED_OAK_LOG);
         for (int y : new int[] {low + 4, low + 10}) { // rope about them
            c.thing(new Vec3(x + 0.5, y, 0.5 + (y > low + 8 ? 0.5 : 0.0)), Blocks.BROWN_WOOL.defaultBlockState(), 1.14, 0.5, y > low + 8 ? 2.14 : 3.14, 0.0);
         }
         // struts to the front and the back, and to the outside
         for (int z = -1; z <= 1; z += 2) {
            c.pole(s.on(x + 0.5, -0.4, 0.5 + z * 7.0), new Vec3(x + 0.5, low + 13.0, 0.5 + z * 0.4), 0.42, Blocks.STRIPPED_BIRCH_LOG);
         }
         c.pole(s.on(x + 0.5 + side * 6.0, -0.4, 0.5), new Vec3(x + 0.5 + side * 0.3, low + 11.0, 0.5), 0.42, Blocks.STRIPPED_OAK_LOG);
         c.rope(new Vec3(x + 0.5, top + 1.0, 0.5), s.on(x + 0.5 + side * 5.5, 0.0, 7.5), 0.25);
         c.rope(new Vec3(x + 0.5, top + 1.0, 0.5), s.on(x + 0.5 + side * 5.5, 0.0, -6.5), 0.25);
      }
      // the beam: whole from the left, cracked where the pull came, its right end hanging in the ropes
      for (int x = -13; x <= 4; x++) {
         s.set(x, top, 0, lying(Blocks.STRIPPED_BIRCH_LOG, Direction.Axis.X));
      }
      s.set(-11, top, 0, Blocks.STRIPPED_BIRCH_LOG.defaultBlockState());
      c.pole(new Vec3(4.9, top + 0.55, 0.5), new Vec3(14.2, top - 2.3, 0.9), 0.95, Blocks.STRIPPED_BIRCH_LOG);
      for (int i = 0; i < 4; i++) { // splinters
         c.pole(new Vec3(4.8, top + 0.2 + 0.2 * i, 0.25 + 0.17 * i), new Vec3(6.0 + 0.25 * (i % 3), top + 0.5 + 0.28 * i, 0.1 + 0.25 * i), 0.13, Blocks.BIRCH_PLANKS);
      }
      c.rope(new Vec3(11.5, top + 2.0, 0.5), new Vec3(13.6, top - 1.6, 0.9), 0.0);
      c.thing(new Vec3(11.5, top - 2.15, 0.75), Blocks.BROWN_WOOL.defaultBlockState(), 1.35, 0.75, 1.35, 0.1);
      // the lower spar lies where it fell
      c.pole(s.on(-7.0, 0.3, 3.2), s.on(6.5, 0.35, 5.4), 0.55, Blocks.STRIPPED_BIRCH_LOG);

      // what is left of the cloth: the two upper corners, and threads along the beam
      rag(c, new Vec3(-10.3, top, 0.62), 6.2, 15.0, 0);
      rag(c, new Vec3(7.2, top - 0.9, 1.0), 4.0, 10.0, 1);
      double[][] bits = {{-3.4, 2.6}, {-2.5, 1.2}, {-1.4, 3.4}, {0.9, 0.9}, {2.3, 1.9}, {3.6, 0.7}};
      for (double[] b : bits) {
         c.sheet(new Vec3(b[0], top, 0.62), new Vec3(0.42, 0.0, 0.0), new Vec3(0.12, -b[1], 0.3), b[1] > 2.0 ? Blocks.BLACK_WOOL : Blocks.BLACK_CONCRETE);
      }
      // the loops it hung in, most of them empty
      for (int i = 0; i < 15; i++) {
         double x = -10.0 + i * 1.02;
         c.pole(new Vec3(x, top - 0.14, 0.5), new Vec3(x, top + 1.1, 0.5), 0.07, Blocks.BROWN_WOOL);
         c.pole(new Vec3(x, top + 1.03, -0.05), new Vec3(x, top + 1.03, 1.05), 0.07, Blocks.BROWN_WOOL);
      }
      // and the way it went: black scraps down the bank to the pool (the piece's z grows towards it)
      double[][] trail = {{-2.0, 2.4, 1.9, 0.4}, {0.9, 3.9, 1.3, 1.2}, {-0.6, 5.0, 2.3, 2.0}, {1.8, 6.1, 1.0, 0.1}, {0.3, 7.1, 1.6, 2.7}};
      for (double[] t : trail) {
         Vec3 a = s.on(t[0], 0.3, t[1]), way = new Vec3(Math.cos(t[3]), 0.0, Math.sin(t[3]));
         c.sheet(a, way.scale(t[2] * 0.6), new Vec3(-way.z * t[2], 0.06, way.x * t[2]), Blocks.BLACK_WOOL);
         c.sheet(a.add(way.scale(0.2)).add(0.0, 0.07, 0.0), way.scale(t[2] * 0.35), new Vec3(-way.z * 0.3, 0.16, way.x * 0.3).scale(1.8), Blocks.GRAY_WOOL);
      }
   }

   /** A corner of black cloth in strips of different lengths, blown a little towards the pool. */
   private static void rag(Chapter4Cloth c, Vec3 corner, double wide, double longest, int turned) {
      int strips = (int)Math.round(wide / 0.55);
      double one = wide / strips;
      for (int k = 0; k < strips; k++) {
         int from = turned == 0 ? k : strips - 1 - k;
         // longest at the post, torn off in steps towards the middle
         double length = longest * (1.0 - 0.82 * Math.pow(from / (double)strips, 0.7)) * (0.86 + 0.14 * ((k * 5 + 2) % 4) / 3.0);
         Vec3 at = corner.add(one * k, 0.0, 0.0);
         int parts = Math.max(2, (int)Math.round(length / 2.2));
         for (int i = 0; i < parts; i++) {
            double t = (i + 1.0) / parts;
            Vec3 to = corner.add(one * k + 0.25 * t * t * (k % 2 == 0 ? 1 : -0.6), -length * t, 2.2 * t * t * length / longest + 0.18 * Math.sin(k * 1.3 + i));
            c.sheet(at, new Vec3(one * (i == parts - 1 ? 0.62 : 1.0), 0.0, 0.0), to.subtract(at), (k + i) % 5 == 3 ? Blocks.BLACK_CONCRETE : Blocks.BLACK_WOOL);
            at = to;
         }
      }
   }

   // ---------------------------------------------------------------- the washers' lines

   /** Two posts, a line, and white cloths that have hung there ever since; all blown the same way, out from the pool, so that whoever comes sees them lit. */
   private static void line(Site s, int high, int n) {
      Chapter4Cloth c = s.cloth;
      int half = 8;
      double left = s.ground(-half + 0.5, 0.5), right = s.ground(half + 0.5, 0.5);
      int lt = (int)left + high, rt = (int)right + high - n % 2;
      s.post(-half, 0, lt, Blocks.STRIPPED_BIRCH_LOG);
      s.post(half, 0, rt, Blocks.STRIPPED_BIRCH_LOG);
      for (int side = -1; side <= 1; side += 2) {
         double top = side < 0 ? lt : rt, x = side * half + 0.5;
         c.pole(new Vec3(x, top + 0.2, -0.9), new Vec3(x, top + 0.2, 1.9), 0.2, Blocks.STRIPPED_OAK_LOG);
         c.stay(new Vec3(x, top + 0.6, 0.5), s.on(x + side * 4.0, 0.02, 0.8));
         c.pole(s.on(x, -0.3, 0.5 - 2.6), new Vec3(x, top - 3.5, 0.4), 0.26, Blocks.STRIPPED_OAK_LOG);
      }
      for (int row = 0; row < 2; row++) {
         double z = row == 0 ? -0.75 : 1.75;
         Vec3 a = new Vec3(-half + 0.5, lt + 0.3, z), b = new Vec3(half + 0.5, rt + 0.3, z);
         double sag = 0.7 + 0.25 * row;
         c.rope(a, b, sag);
         double at = 1.0 + 0.7 * ((n + row) % 3);
         for (int i = 0; at < 2 * half - 2.2; i++) {
            int kind = (i * 7 + n * 3 + row * 5) % 8;
            double wide = 1.7 + 0.5 * ((i + n) % 3);
            if (kind == 6) { // a gap: this one the wind has had
               c.sheet(Chapter4Cloth.on(a, b, sag, at / (2.0 * half)), new Vec3(0.3, 0.0, 0.0), new Vec3(0.05, -0.8, 0.15), LINEN[i % 5]);
               at += 1.4;
               continue;
            }
            Vec3 p = Chapter4Cloth.on(a, b, sag, at / (2.0 * half)), q = Chapter4Cloth.on(a, b, sag, (at + wide) / (2.0 * half));
            double ground = Math.max(s.ground(p.x, p.z), s.ground(q.x, q.z)), length = Math.min(p.y - ground - 0.7, 4.2 + 0.9 * ((i * 3 + n) % 4)) * (kind == 3 ? 0.55 : 1.0);
            sail(c, p, q.subtract(p), length, 0.75 + 0.25 * ((i + row) % 3), LINEN[(i + n + row) % LINEN.length], kind == 1 || kind == 4);
            at += wide + 0.35;
         }
      }
      if (n <= 2) { // where they stopped working: a basket, folded linen, and a bench
         double x = n == 1 ? 2.5 : -3.5;
         c.thing(s.on(x, 0.0, 4.0), Blocks.STRIPPED_BIRCH_LOG.defaultBlockState(), 0.3, 0.45, 0.5, 0.1);
         c.thing(s.on(x + 1.9, 0.0, 4.1), Blocks.STRIPPED_BIRCH_LOG.defaultBlockState(), 0.3, 0.45, 0.5, 0.1);
         c.thing(new Vec3(x + 0.95, Math.max(s.ground(x, 4.0), s.ground(x + 1.9, 4.1)) + 0.45, 4.05), Blocks.BIRCH_PLANKS.defaultBlockState(), 2.6, 0.1, 0.6, 0.05);
         double up = Math.max(s.ground(x, 4.0), s.ground(x + 1.9, 4.1)) + 0.55;
         for (int i = 0; i < 4; i++) {
            c.thing(new Vec3(x + 0.35, up + i * 0.12, 4.05), LINEN[i].defaultBlockState(), 0.72 - 0.03 * i, 0.11, 0.46, 0.05 + 0.07 * (i % 2));
         }
         c.thing(new Vec3(x + 1.45, up, 4.05), Blocks.COMPOSTER.defaultBlockState(), 0.55, 0.42, 0.55, 0.3);
      }
   }

   /** One cloth on a line, bellied by the wind. */
   private static void sail(Chapter4Cloth c, Vec3 corner, Vec3 wide, double length, double wind, Block of, boolean torn) {
      if (length < 0.8) {
         return;
      }
      int parts = 4;
      Vec3 at = corner;
      for (int i = 1; i <= parts; i++) {
         double t = i / (double)parts;
         Vec3 to = corner.add(0.3 * t * t * wind, -length * (t - 0.06 * t * t * wind), wind * (0.35 * Math.sin(Math.PI * t) + 1.1 * t * t));
         if (i == parts && torn) { // the hem hangs in two pieces
            c.sheet(at, wide.scale(0.44), to.subtract(at), of);
            c.sheet(at.add(wide.scale(0.62)), wide.scale(0.38), to.subtract(at).scale(0.55), of);
         } else {
            c.sheet(at, wide, to.subtract(at), of);
         }
         at = to;
      }
   }

   // ---------------------------------------------------------------- the other rays

   /** A ray's bones, its head along `turn`: the back half sunk in the ash, and the two great fins as ribs that stand in the air and bow down to their tips. */
   private static void bones(Site s, double turn, double size) {
      Chapter4Cloth c = s.cloth;
      double hx = Math.cos(turn), hz = Math.sin(turn), sx = -hz, sz = hx;
      // the back, sunk in at both ends, and the long tail
      int n = 13;
      for (int i = 0; i < n; i++) {
         double t = i / (n - 1.0), along = (7.0 - 14.0 * t) * size * 0.9;
         Vec3 p = s.on(0.5 + hx * along, 0.15 + 0.75 * Math.sin(Math.PI * Math.min(1.0, t * 1.15)), 0.5 + hz * along);
         double thick = (0.95 - 0.5 * t) * size;
         c.thing(p, Blocks.BONE_BLOCK.defaultBlockState(), thick * 0.8, thick, thick * 1.25, turn);
         c.pole(p.add(0.0, thick * 0.8, 0.0), p.add(-hx * 0.35, thick * 1.75, -hz * 0.35), 0.22 * size, Blocks.BONE_BLOCK);
      }
      Vec3 last = s.on(0.5 - hx * 6.4 * size, 0.3, 0.5 - hz * 6.4 * size);
      for (int i = 1; i <= 6; i++) {
         double along = (6.4 + 1.25 * i) * size, bend = 0.11 * i * i * size;
         Vec3 to = s.on(0.5 - hx * along + sx * bend, 0.25 - 0.06 * i, 0.5 - hz * along + sz * bend);
         c.pole(last, to, (0.42 - 0.05 * i) * size, Blocks.BONE_BLOCK);
         last = to;
      }
      // the head: a flat broad brow, two horns forward, hollow eyes
      Vec3 brow = s.on(0.5 + hx * 7.2 * size, 0.1, 0.5 + hz * 7.2 * size);
      c.thing(brow, Blocks.BONE_BLOCK.defaultBlockState(), 1.9 * size, 0.85 * size, 3.0 * size, turn);
      c.thing(brow.add(hx * 0.95 * size, 0.0, hz * 0.95 * size), Blocks.CALCITE.defaultBlockState(), 0.9 * size, 0.5 * size, 2.2 * size, turn);
      for (int side = -1; side <= 1; side += 2) {
         Vec3 out = new Vec3(sx * side, 0.0, sz * side);
         c.thing(brow.add(out.scale(1.05 * size)).add(hx * 0.45 * size, 0.47 * size, hz * 0.45 * size), Blocks.BLACK_CONCRETE.defaultBlockState(), 0.5 * size, 0.42 * size, 0.55 * size, turn);
         Vec3 horn = brow.add(out.scale(1.15 * size)).add(0.0, 0.4 * size, 0.0), tip = horn.add(new Vec3(hx, 0.0, hz).scale(2.3 * size)).add(out.scale(-0.35 * size)).add(0.0, 0.1, 0.0);
         c.pole(horn, horn.add(tip).scale(0.5).add(out.scale(0.35 * size)), 0.42 * size, Blocks.BONE_BLOCK);
         c.pole(horn.add(tip).scale(0.5).add(out.scale(0.35 * size)), tip, 0.28 * size, Blocks.BONE_BLOCK);
         // nine ribs to each fin, the middle ones longest; a few are broken off
         for (int r = 0; r < 9; r++) {
            double t = r / 8.0, root = (5.4 - 9.6 * t) * size * 0.95, reach = (4.2 + 6.4 * Math.sin(Math.PI * (0.16 + 0.74 * t))) * size, sweep = (-0.6 + 2.6 * t) * size;
            double high = (2.2 + 3.6 * Math.sin(Math.PI * (0.12 + 0.76 * t))) * size;
            boolean broken = (r * 5 + (side > 0 ? 2 : 0) + (int)(size * 20.0)) % 7 == 3;
            Vec3 from = s.on(0.5 + hx * root, 0.6, 0.5 + hz * root), at = from;
            int parts = 7;
            for (int i = 1; i <= (broken ? 3 : parts); i++) {
               double q = i / (double)parts, far = reach * Math.sin(q * Math.PI / 2.0), x = 0.5 + hx * (root - sweep * q * q) + sx * side * far, z = 0.5 + hz * (root - sweep * q * q) + sz * side * far;
               double arch = high * Math.sin(Math.PI * Math.pow(q, 0.72)), base = from.y * (1.0 - q) + s.ground(x, z) * q;
               Vec3 to = new Vec3(x, i == parts ? s.ground(x, z) - 0.35 : Math.max(base + arch, s.ground(x, z) + 0.2), z);
               c.pole(at, to, (0.46 - 0.035 * i) * size, i % 3 == 2 && r % 2 == 0 ? Blocks.CALCITE : Blocks.BONE_BLOCK);
               at = to;
            }
            if (broken) { // the rest of it lies below
               double x = 0.5 + hx * (root - sweep * 0.5) + sx * side * reach * 0.8, z = 0.5 + hz * (root - sweep * 0.5) + sz * side * reach * 0.8;
               c.pole(s.on(x, 0.12, z), s.on(x + sx * side * 2.2 * size + hx * 0.9, 0.16, z + sz * side * 2.2 * size + hz * 0.9), 0.27 * size, Blocks.BONE_BLOCK);
            }
         }
      }
   }
}
