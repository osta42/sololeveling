package com.sololeveling;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;

/**
 * The blocks of the Giant's Anvil (docs/gates/s1-giants-anvil.md, sections 3 and 4): seven pieces of a workshop over a lake
 * of fire, and the giant's tools that lie between them. The pieces are the same in both arrangements, the tools are not.
 */
final class GateS1Place {
   /** One piece: its edges, all inside, and where feet stand on it. */
   record Piece(int x0, int x1, int z0, int z1, int y) {
      boolean holds(double x, double z, double in) {
         return x >= this.x0 + in && x <= this.x1 - in && z >= this.z0 + in && z <= this.z1 - in;
      }

      double middleX() {
         return (this.x0 + this.x1) / 2.0;
      }

      double middleZ() {
         return (this.z0 + this.z1) / 2.0;
      }
   }

   static final Piece DOORSTEP = new Piece(-16, 16, 78, 100, 16), BENCH = new Piece(-88, -52, 40, 80, 12), SCUTTLE = new Piece(52, 88, 40, 80, 12), SWAGE = new Piece(-20, 20, 26, 58, 4),
      BELLOWS = new Piece(-94, -62, -30, 14, 4), TROUGH = new Piece(62, 94, -36, 16, 4), ANVIL = new Piece(-33, 33, -51, -9, 0);
   static final List<Piece> PIECES = List.of(DOORSTEP, BENCH, SCUTTLE, SWAGE, BELLOWS, TROUGH, ANVIL);
   /** The lake as it lies, and as high as it comes in the last heat. */
   static final double LAKE = -52.0, LAKE_RED = -30.0, LAKE_HIGH = -12.0;
   /** Where the anvil hangs from, and what a hunter can stand behind on it. */
   static final int[][] SHACKLES = {{-31, -49}, {28, -49}, {-31, -14}, {28, -14}};
   /** The cracks in the face: where each begins; it runs ten to the east in five bends. */
   static final int[][] CRACKS = {{-27, -38}, {-21, -20}, {-14, -33}, {-8, -14}, {-1, -45}, {6, -24}, {12, -38}, {14, -13}, {22, -31}};

   private final FloorCanvas c;
   private final int arrangement;

   private GateS1Place(FloorCanvas c, int arrangement) {
      this.c = c;
      this.arrangement = arrangement;
   }

   static void build(FloorCanvas c, int arrangement) {
      GateS1Place place = new GateS1Place(c, arrangement);
      place.pillars();
      place.furnace();
      place.door();
      place.bench();
      place.scuttle();
      place.swage();
      place.bellows();
      place.trough();
      place.anvil();
      for (Map<BlockPos, BlockState> way : ways(arrangement)) {
         way.forEach((at, state) -> {
            if (c.empty(at.getX(), at.getY(), at.getZ())) {
               c.set(at.getX(), at.getY(), at.getZ(), state);
            }
         });
      }
      place.lights();
   }

   // ---------------------------------------------------------------- where is what

   /** The piece a place lies over, or null over the deep and on the tools. The horn is not the anvil. */
   static Piece piece(double x, double z) {
      for (Piece piece : PIECES) {
         if (piece.holds(x, z, -0.5)) {
            return piece;
         }
      }
      return null;
   }

   static boolean horn(double x, double z) {
      return x >= 33.5 && x <= 52.5 && Math.abs(z + 30) <= hornHalf((int)Math.round(x)) + 0.5;
   }

   private static int hornHalf(int x) {
      return (int)Math.round(17 - (x - 34) * 14 / 18.0);
   }

   /** A bend of a crack: how far to the side it is, k from 0 to 5. */
   static double[] crack(int n, int k) {
      double side = k == 0 || k == 5 ? 0 : (k % 2 == 0 ? -1 : 1) * (0.7 + 1.2 * Sculpt.hash(n, k, 5));
      return new double[] {CRACKS[n][0] + k * 2.0, CRACKS[n][1] + side};
   }

   /** How far this place on the face is from the nearest crack. */
   static double toCrack(double x, double z) {
      double best = 1e9;
      for (int n = 0; n < CRACKS.length; n++) {
         for (int k = 0; k < 5; k++) {
            double[] a = crack(n, k), b = crack(n, k + 1);
            double dx = b[0] - a[0], dz = b[1] - a[1], t = Math.clamp(((x - a[0]) * dx + (z - a[1]) * dz) / (dx * dx + dz * dz), 0.0, 1.0);
            best = Math.min(best, Math.hypot(x - a[0] - dx * t, z - a[1] - dz * t));
         }
      }
      return best;
   }

   /** Whether one of the four shackles stands between two places on the face. */
   static boolean sheltered(double x0, double z0, double x1, double z1) {
      for (int[] s : SHACKLES) {
         double cx = s[0] + 1.5, cz = s[1] + 1.5, dx = x1 - x0, dz = z1 - z0, l = dx * dx + dz * dz;
         if (l < 1) {
            return false;
         }
         double t = ((cx - x0) * dx + (cz - z0) * dz) / l;
         if (t > 0.05 && t < 0.98 && Math.hypot(x0 + dx * t - cx, z0 + dz * t - cz) < 2.3) {
            return true;
         }
      }
      return false;
   }

   /** One of the things that belong on the anvil: its shackles, the giant's sword, the foot of a way. */
   static boolean own(int x, int y, int z) {
      for (int[] s : SHACKLES) {
         if (x >= s[0] && x <= s[0] + 3 && z >= s[1] && z <= s[1] + 3 && y <= 6) {
            return true;
         }
      }
      return y <= 1 && (x >= -25 && x <= -4 && z >= -49 && z <= -46 || Math.abs(x) >= 32);
   }

   // ---------------------------------------------------------------- the giant's tools, that are the ways

   private interface Look {
      BlockState at(int along, double across, boolean slab);
   }

   /** A straight way seven wide from one place to another, in steps of half a block, where no piece lies. {@code deep} more courses hang under it. */
   private static Map<BlockPos, BlockState> way(double x0, double y0, double z0, double x1, double y1, double z1, double half, int deep, Look look) {
      Map<BlockPos, BlockState> out = new LinkedHashMap<>();
      double dx = x1 - x0, dz = z1 - z0, l = Math.hypot(dx, dz);
      dx /= l;
      dz /= l;
      int in = (int)Math.ceil(half) + 4;
      for (int x = (int)Math.min(x0, x1) - in; x <= Math.max(x0, x1) + in; x++) {
         for (int z = (int)Math.min(z0, z1) - in; z <= Math.max(z0, z1) + in; z++) {
            double along = (x - x0) * dx + (z - z0) * dz, across = (z - z0) * dx - (x - x0) * dz;
            if (Math.abs(across) > half || along < -4 || along > l + 4 || piece(x, z) != null) {
               continue;
            }
            int twice = (int)Math.round((y0 + (y1 - y0) * Math.clamp(along / l, 0.0, 1.0)) * 2);
            int y = Math.floorDiv(twice, 2);
            if ((twice & 1) != 0) {
               out.put(new BlockPos(x, y, z), look.at((int)Math.round(along), across, true));
            }
            if (y >= 1 || !horn(x, z)) {
               // on the horn it lies on top
               out.put(new BlockPos(x, y - 1, z), look.at((int)Math.round(along), across, false));
            }
            for (int d = 1; d <= deep; d++) {
               if (Math.abs(across) <= half - d * 0.8) {
                  out.put(new BlockPos(x, y - 1 - d, z), look.at((int)Math.round(along), across, false));
               }
            }
         }
      }
      return out;
   }

   private static BlockState pick(boolean slab, Block block, Block half) {
      return (slab ? half : block).defaultBlockState();
   }

   /** A wooden rule: a burnt mark every fourth block, a long one every eighth, and none after thirty: it was never finished. */
   private static BlockState rule(int along, double across, boolean slab) {
      boolean mark = along >= 0 && along <= 30 && along % 4 == 0 && across > (along % 8 == 0 ? -0.5 : 1.5);
      return mark ? pick(slab, Blocks.DARK_OAK_PLANKS, Blocks.DARK_OAK_SLAB) : pick(slab, Blocks.SPRUCE_PLANKS, Blocks.SPRUCE_SLAB);
   }

   /** A file: teeth aslant over its first half, the other half still smooth. */
   private static BlockState file(int along, double across, boolean slab) {
      boolean tooth = along < 19 && Math.floorMod(along + (int)Math.round(across), 3) == 0 && Math.abs(across) < 2.9;
      return tooth ? pick(slab, Blocks.DEEPSLATE_TILES, Blocks.DEEPSLATE_TILE_SLAB) : pick(slab, Blocks.POLISHED_DEEPSLATE, Blocks.POLISHED_DEEPSLATE_SLAB);
   }

   /** A sword with no edge to it: pale steel and a dark groove. */
   private static BlockState blade(int along, double across, boolean slab) {
      return Math.abs(across) < 0.8 ? pick(slab, Blocks.POLISHED_DEEPSLATE, Blocks.POLISHED_DEEPSLATE_SLAB) : pick(slab, Blocks.POLISHED_ANDESITE, Blocks.POLISHED_ANDESITE_SLAB);
   }

   /** Plates laid over two chains. */
   private static BlockState plates(int along, double across, boolean slab) {
      return Math.abs(across) > 2.5 ? pick(slab, Blocks.WAXED_EXPOSED_CUT_COPPER, Blocks.WAXED_EXPOSED_CUT_COPPER_SLAB)
         : Math.floorMod(along, 4) == 0 ? pick(slab, Blocks.POLISHED_BLACKSTONE_BRICKS, Blocks.POLISHED_BLACKSTONE_BRICK_SLAB) : pick(slab, Blocks.POLISHED_BLACKSTONE, Blocks.POLISHED_BLACKSTONE_SLAB);
   }

   private static BlockState board(int along, double across, boolean slab) {
      return Math.floorMod((int)Math.round(across + 10), 3) == 0 ? pick(slab, Blocks.SPRUCE_PLANKS, Blocks.SPRUCE_SLAB) : pick(slab, Blocks.DARK_OAK_PLANKS, Blocks.DARK_OAK_SLAB);
   }

   /** The way onto the anvil: it is laid in the canvas, and stands on end while a purge has not opened it. */
   static Map<BlockPos, BlockState> plank(int arrangement) {
      return arrangement == 0 ? way(62, 4, -30, 46, 0, -30, 3.4, 0, GateS1Place::board) : way(-62, 4, -26, -33, 0, -26, 3.4, 0, GateS1Place::board);
   }

   /** A hold's own way in: a ladle from the doorstep to the swage. */
   static Map<BlockPos, BlockState> ladle() {
      return way(0, 16, 77, 0, 4, 59, 3.4, 0, (along, across, slab) -> Math.abs(across) > 2.5 ? pick(slab, Blocks.WAXED_EXPOSED_CUT_COPPER, Blocks.WAXED_EXPOSED_CUT_COPPER_SLAB)
         : pick(slab, Blocks.POLISHED_BLACKSTONE, Blocks.POLISHED_BLACKSTONE_SLAB));
   }

   /** In a hold: the great blade that comes down for the way after him. */
   static Map<BlockPos, BlockState> greatBlade() {
      return way(0, 4, 25, 0, 0, -8, 3.4, 0, GateS1Place::blade);
   }

   private static List<Map<BlockPos, BlockState>> ways(int arrangement) {
      Map<BlockPos, BlockState> east = way(70, 12, 40, 74, 4, 16, 3.4, 0, GateS1Place::plates), west = way(-70, 12, 40, -74, 4, 14, 3.4, 0, GateS1Place::plates);
      if (arrangement == 0) {
         return List.of(way(-16, 16, 88, -52, 12, 72, 3.4, 0, GateS1Place::rule), way(-52, 12, 54, -20, 4, 46, 3.4, 1, GateS1Place::file),
            way(20, 4, 46, 52, 12, 54, 3.4, 3, (along, across, slab) -> slab ? Blocks.DARK_OAK_SLAB.defaultBlockState()
               : Math.floorMod(along, 9) == 0 ? Blocks.WAXED_CUT_COPPER.defaultBlockState() : Blocks.STRIPPED_DARK_OAK_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.X)),
            east, west, plank(0));
      }
      return List.of(way(16, 16, 88, 52, 12, 72, 3.4, 0, GateS1Place::rule), east, west, way(62, 4, 8, 20, 4, 38, 3.4, 0, GateS1Place::blade), way(-20, 4, 38, -62, 4, 6, 3.4, 0, GateS1Place::blade), plank(1));
   }

   /** The horn, block by block: it falls away in the last heat, and stands again when the gate begins. */
   static Map<BlockPos, BlockState> horn() {
      Map<BlockPos, BlockState> out = new LinkedHashMap<>();
      for (int x = 34; x <= 52; x++) {
         int half = hornHalf(x), deep = 8 - (x - 34) * 5 / 18;
         BlockState state = (x % 4 == 2 ? Blocks.WAXED_EXPOSED_CUT_COPPER : Blocks.POLISHED_BLACKSTONE).defaultBlockState();
         for (int d = 1; d <= deep; d++) {
            // round underneath
            int here = half - (d <= 2 ? 0 : (d - 2) * (d - 2) * half / 60);
            for (int z = -here; z <= here; z++) {
               if (d <= 2 || d == deep || Math.abs(z) >= here - 1 || x == 52) {
                  out.put(new BlockPos(x, -d, -30 + z), state);
               }
            }
         }
      }
      return out;
   }

   // ---------------------------------------------------------------- the hall

   private void pillars() {
      for (int side = -1; side <= 1; side += 2) {
         for (int z0 : new int[] {76, 40, 4, -32, -68}) {
            for (int y = -32; y <= 76; y++) {
               int hoop = Math.floorMod(y + 32, 19);
               boolean band = hoop < 3;
               BlockState state = band ? ((y + 32) / 19 % 2 == 0 ? Blocks.WAXED_CUT_COPPER : Blocks.POLISHED_BLACKSTONE_BRICKS).defaultBlockState() : null;
               int out = band ? 1 : 0;
               for (int z = -10 - out; z <= 10 + out; z++) {
                  boolean slot = !band && Math.abs(z) <= 1 && y > -14 && y < 66;
                  int x = side * (96 - out + (slot ? 1 : 0));
                  this.c.set(x, y, z0 + z, state != null ? state : slot ? Blocks.SHROOMLIGHT.defaultBlockState() : basalt(z, y, z0));
                  if (slot) {
                     // the lips of the slot
                     this.c.set(side * 95, y, z0 - 2, Blocks.POLISHED_BASALT);
                     this.c.set(side * 95, y, z0 + 2, Blocks.POLISHED_BASALT);
                  }
               }
               for (int d = 1; d <= 11; d++) {
                  for (int e = -1; e <= 1; e += 2) {
                     this.c.set(side * (96 - out + d), y, z0 + e * (10 + out), state != null ? state : basalt(d, y, z0 + e));
                  }
               }
            }
         }
      }
   }

   /** Great dressed stones: a joint every eight courses, and here and there one that is rougher. */
   private static BlockState basalt(int a, int y, int seed) {
      int row = Math.floorDiv(y, 8), stone = Math.floorDiv(a + (row & 1) * 5, 10);
      boolean joint = Math.floorMod(y, 8) == 0 || Math.floorMod(a + (row & 1) * 5, 10) == 0;
      if (joint) {
         return Blocks.POLISHED_BASALT.defaultBlockState();
      }
      return (Sculpt.hash(stone, row, seed) < 0.16 ? Blocks.BASALT : Blocks.SMOOTH_BASALT).defaultBlockState();
   }

   static boolean mouth(double x, double y) {
      double a = x / 32.0, b = (y - 8) / 28.0;
      return Math.abs(x) <= 31 && y >= -14 && b < Math.sqrt(Math.max(0, 1 - a * a));
   }

   static boolean eye(double x, double y) {
      double a = Math.abs(x) - 13;
      return a > 0 && a < 23 && y > 58 + a * 0.45 && y < 68 + a * 0.5;
   }

   /** The furnace has a face: a mouth with bars, two slanted eyes, a brow. The fire is drawn. */
   private void furnace() {
      for (int x = -70; x <= 70; x++) {
         for (int y = -32; y <= 86; y++) {
            if (eye(x, y)) {
               continue;
            }
            if (mouth(x, y)) {
               if (Math.floorMod(x + 1, 10) < 2) {
                  this.c.set(x, y, -100, Blocks.POLISHED_BASALT);
               }
               continue;
            }
            boolean lip = mouth(x * 0.89, y > 8 ? 8 + (y - 8) * 0.87 : y + 4) || eye(x, y - 2) || eye(x, y + 2);
            int relief = lip ? 4 : (Math.floorDiv(x, 9) + Math.floorDiv(y, 12) & 1);
            BlockState state = lip || Math.floorMod(y, 24) < 2 ? Blocks.WAXED_EXPOSED_CUT_COPPER.defaultBlockState()
               : Sculpt.hash(Math.floorDiv(x, 9), Math.floorDiv(y, 12), 3) < 0.35 ? Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState() : basalt(x, y, 9);
            for (int d = Math.max(0, relief - 3); d <= relief; d++) {
               this.c.set(x, y, -102 + d, state);
            }
            if (relief == 1) {
               this.c.set(x, y, -102, state);
            }
         }
      }
   }

   /** The door they come in under, as high as a tower, and the worn step before it. */
   private void door() {
      for (int x = -118; x <= 118; x++) {
         boolean leaf = Math.abs(x) <= 40;
         for (int y = leaf ? 24 : -32; y <= 92; y++) {
            if (!leaf) {
               this.c.set(x, y, Math.abs(x) <= 44 ? 100 : 102, Math.abs(x) <= 44 ? Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState() : basalt(x, y, 4));
               continue;
            }
            boolean frame = Math.abs(x) >= 35 || Math.abs(x) <= 2 || y < 30 || y > 86 || y >= 54 && y <= 59;
            Block wood = Math.floorMod(x, 6) == 0 ? Blocks.STRIPPED_DARK_OAK_LOG : Blocks.DARK_OAK_PLANKS;
            this.c.set(x, y, frame ? 101 : 102, frame ? Blocks.STRIPPED_DARK_OAK_LOG : wood);
         }
      }
      // the dark under it, and the sill
      this.c.fill(-40, 13, 105, 40, 24, 105, Blocks.BLACK_CONCRETE);
      for (int x = -44; x <= 44; x++) {
         for (int z = 98; z <= 104; z++) {
            this.c.set(x, 15, z, Math.floorMod(x, 11) == 0 ? Blocks.POLISHED_BLACKSTONE_BRICKS : Blocks.POLISHED_BLACKSTONE);
         }
         for (int y = 9; y < 15; y++) {
            this.c.set(x, y, 98, Blocks.POLISHED_BLACKSTONE_BRICKS);
         }
      }
      Piece p = DOORSTEP;
      for (int x = p.x0; x <= p.x1; x++) {
         for (int z = p.z0; z <= p.z1; z++) {
            double worn = Math.hypot(x / 7.0, (z - 86) / 11.0);
            this.c.set(x, 15, z, worn < 0.85 + 0.3 * Sculpt.hash(x, z, 1) ? Blocks.POLISHED_ANDESITE : Sculpt.hash(x, z, 2) < 0.2 ? Blocks.STONE : Blocks.ANDESITE);
         }
      }
      this.skirt(p, 14, 9, (x, y, z) -> (Sculpt.hash(x + y, z, 3) < 0.3 ? Blocks.STONE : Blocks.ANDESITE).defaultBlockState());
      // the clogs that were made for him are drawn; nobody walks through them
      for (int side = -1; side <= 1; side += 2) {
         this.c.fill(side * 11 - 1, 16, 91, side * 11 + 1, 18, 99, Sculpt.WALL);
      }
   }

   private interface Stuff {
      BlockState at(int x, int y, int z);
   }

   /** The four sides of a piece, from one height down to another. */
   private void skirt(Piece p, int top, int foot, Stuff stuff) {
      for (int y = foot; y <= top; y++) {
         for (int x = p.x0; x <= p.x1; x++) {
            this.c.set(x, y, p.z0, stuff.at(x, y, p.z0));
            this.c.set(x, y, p.z1, stuff.at(x, y, p.z1));
         }
         for (int z = p.z0 + 1; z < p.z1; z++) {
            this.c.set(p.x0, y, z, stuff.at(p.x0, y, z));
            this.c.set(p.x1, y, z, stuff.at(p.x1, y, z));
         }
      }
   }

   private void pier(int x0, int z0, int x1, int z1, int top, int foot, Block block, Block band) {
      for (int y = foot; y <= top; y++) {
         Block here = Math.floorMod(y, 11) == 0 ? band : block;
         for (int x = x0; x <= x1; x++) {
            for (int z = z0; z <= z1; z++) {
               if (x == x0 || x == x1 || z == z0 || z == z1) {
                  this.c.set(x, y, z, here);
               }
            }
         }
      }
   }

   // ---------------------------------------------------------------- the pieces

   private void bench() {
      Piece p = BENCH;
      BlockState grain = Blocks.STRIPPED_DARK_OAK_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Z);
      for (int x = p.x0; x <= p.x1; x++) {
         for (int z = p.z0; z <= p.z1; z++) {
            int board = Math.floorDiv(x + 88, 6);
            boolean seam = Math.floorMod(x + 88, 6) == 5, butt = Math.floorMod(z + board * 13, 31) == 0;
            this.c.set(x, 11, z, seam || butt ? Blocks.DARK_OAK_PLANKS.defaultBlockState() : board % 3 == 1 ? Blocks.SPRUCE_PLANKS.defaultBlockState() : grain);
            this.c.set(x, 9, z, Blocks.DARK_OAK_PLANKS);
         }
      }
      this.skirt(p, 11, 9, (x, y, z) -> y == 10 ? grain : Blocks.DARK_OAK_PLANKS.defaultBlockState());
      this.pier(-84, 48, -78, 72, 8, -32, Blocks.POLISHED_BLACKSTONE_BRICKS, Blocks.WAXED_CUT_COPPER);
      this.pier(-62, 48, -56, 72, 8, -32, Blocks.POLISHED_BLACKSTONE_BRICKS, Blocks.WAXED_CUT_COPPER);
      // drawn: the vice, the mug, five nails
      this.c.fill(-87, 12, 57, -83, 19, 63, Sculpt.WALL);
      this.c.fill(-82, 12, 73, -78, 19, 77, Sculpt.WALL);
      for (int[] nail : NAILS) {
         this.c.fill(nail[0], 12, nail[1], nail[0], 17, nail[1], Sculpt.WALL);
      }
   }

   static final int[][] NAILS = {{-57, 62}, {-60, 46}, {-68, 77}, {-74, 66}, {-79, 44}};

   private static boolean trayClear(int x, int z) {
      return x >= 58 && x <= 82 && z >= 47 && z <= 73 || x < 58 && (Math.abs(z - 54) <= 5 || Math.abs(z - 72) <= 5) || Math.abs(x - 70) <= 5 && z < 47;
   }

   private void scuttle() {
      Piece p = SCUTTLE;
      for (int x = p.x0; x <= p.x1; x++) {
         for (int z = p.z0; z <= p.z1; z++) {
            this.c.set(x, 11, z, Math.floorMod(x, 9) == 0 || Math.floorMod(z, 9) == 0 ? Blocks.POLISHED_BLACKSTONE : Blocks.POLISHED_BLACKSTONE_BRICKS);
            this.c.set(x, 10, z, Blocks.POLISHED_BLACKSTONE);
            if (trayClear(x, z)) {
               // dust and crumbs
               if (Sculpt.hash(x, z, 8) < 0.12) {
                  this.c.set(x, 11, z, Sculpt.hash(x, z, 9) < 0.5 ? Blocks.COAL_BLOCK : Blocks.BLACKSTONE);
               }
               continue;
            }
            // lumps three blocks wide, each of its own height
            int a = Math.floorDiv(x + (Math.floorDiv(z, 3) & 1), 3), b = Math.floorDiv(z, 3);
            int high = 2 + (int)(Sculpt.hash(a, b, 21) * 3.6);
            boolean corner = Math.floorMod(x + (b & 1), 3) != 1 && Math.floorMod(z, 3) != 1;
            Block lump = Sculpt.hash(a, b, 22) < 0.3 ? Blocks.BLACKSTONE : Blocks.COAL_BLOCK;
            for (int y = 0; y < high - (corner ? 1 : 0); y++) {
               boolean ember = y == 0 && Sculpt.hash(a, b, 23) < 0.16 && z != p.z0 && x != p.x0;
               this.c.set(x, 12 + y, z, ember ? Blocks.MAGMA_BLOCK : lump);
            }
         }
      }
      this.skirt(p, 11, 6, (x, y, z) -> (y == 9 ? Blocks.WAXED_EXPOSED_CUT_COPPER : Blocks.POLISHED_BLACKSTONE_BRICKS).defaultBlockState());
      this.c.fill(p.x0, 6, p.z0, p.x1, 6, p.z1, Blocks.POLISHED_BLACKSTONE);
   }

   static boolean hole(double x, double z) {
      return x >= -14.5 && x <= -8.5 && z >= 47.5 && z <= 53.5 || Math.hypot(x - 11, z - 50) <= 3.6 || x >= -15.5 && x <= -5.5 && z >= 30.5 && z <= 33.5
         || Math.abs(z - 33) <= 3.1 && Math.abs(x - 12) + Math.abs(z - 33) * 0.55 <= 3.6;
   }

   private void swage() {
      Piece p = SWAGE;
      for (int x = p.x0; x <= p.x1; x++) {
         for (int z = p.z0; z <= p.z1; z++) {
            boolean rim = !hole(x, z) && (hole(x + 1, z) || hole(x - 1, z) || hole(x, z + 1) || hole(x, z - 1));
            if (hole(x, z)) {
               continue;
            }
            for (int y = rim ? -6 : 2; y <= 3; y++) {
               this.c.set(x, y, z, rim ? (y == 3 ? Blocks.IRON_BLOCK : y < 0 ? Blocks.MAGMA_BLOCK : Blocks.POLISHED_DEEPSLATE)
                  : (Math.floorDiv(x, 5) + Math.floorDiv(z, 5) & 1) == 0 ? Blocks.POLISHED_DEEPSLATE : Blocks.DEEPSLATE_TILES);
            }
         }
      }
      this.skirt(p, 3, -6, (x, y, z) -> (y == 3 || y == -6 ? Blocks.WAXED_EXPOSED_CUT_COPPER : Blocks.POLISHED_DEEPSLATE).defaultBlockState());
      // the stump it stands on: only its bark, so that the fire shows through the holes
      for (int y = -32; y <= -7; y++) {
         double r = 15.5 + Math.max(0, -22 - y) * 0.5;
         for (int k = 0; k < 220; k++) {
            double a = Math.PI * 2 * k / 220, q = r + 0.7 * Math.sin(a * 9);
            this.c.put((int)Math.round(Math.cos(a) * (q + 2)), y, 42 + (int)Math.round(Math.sin(a) * q), Math.floorMod(y, 13) == 0 ? Blocks.POLISHED_BLACKSTONE_BRICKS : Blocks.STRIPPED_DARK_OAK_LOG);
         }
      }
   }

   private void bellows() {
      Piece p = BELLOWS;
      for (int x = p.x0; x <= p.x1; x++) {
         for (int z = p.z0; z <= p.z1; z++) {
            boolean edge = x - p.x0 < 2 || p.x1 - x < 2 || z - p.z0 < 2 || p.z1 - z < 2;
            boolean stud = edge && Math.floorMod(x - p.x0, 5) == 1 && Math.floorMod(z - p.z0, 6) == 1;
            this.c.set(x, 3, z, stud ? Blocks.WAXED_COPPER_BLOCK : edge ? Blocks.STRIPPED_DARK_OAK_LOG : Math.floorMod(x, 7) == 0 ? Blocks.SPRUCE_PLANKS : Blocks.DARK_OAK_PLANKS);
            this.c.set(x, 2, z, Blocks.DARK_OAK_PLANKS);
            this.c.set(x, -16, z, Blocks.DARK_OAK_PLANKS);
         }
      }
      for (int y = -15; y <= 1; y++) {
         // folds: out and in again
         int in = Math.floorMod(y, 4) < 2 ? Math.floorMod(y, 4) : 4 - Math.floorMod(y, 4);
         BlockState skin = (Math.floorMod(y, 4) == 2 ? Blocks.BROWN_WOOL : Blocks.BROWN_TERRACOTTA).defaultBlockState();
         Piece fold = new Piece(p.x0 + in, p.x1 - in, p.z0 + in, p.z1 - in, 0);
         this.skirt(fold, y, y, (x, h, z) -> skin);
      }
      this.pier(-84, -14, -72, -2, -17, -32, Blocks.POLISHED_BLACKSTONE_BRICKS, Blocks.WAXED_CUT_COPPER);
      // the foot of its handle
      this.c.fill(-93, 4, -9, -91, 7, -7, Blocks.STRIPPED_DARK_OAK_LOG);
   }

   static final Piece WATER = new Piece(68, 88, -30, 10, 3);

   private void trough() {
      Piece p = TROUGH;
      BlockState grate = Blocks.IRON_TRAPDOOR.defaultBlockState().setValue(TrapDoorBlock.HALF, Half.TOP).setValue(TrapDoorBlock.OPEN, false);
      for (int x = p.x0; x <= p.x1; x++) {
         for (int z = p.z0; z <= p.z1; z++) {
            boolean pool = WATER.holds(x, z, 0);
            this.c.set(x, -4, z, pool ? Blocks.DEEPSLATE_TILES : Blocks.TUFF_BRICKS);
            if (pool) {
               this.c.fill(x, -3, z, x, 2, z, Blocks.WATER);
               if (Math.abs(z + 16) <= 2 || Math.abs(z) <= 2) {
                  this.c.set(x, 3, z, grate);
               }
               continue;
            }
            boolean lip = WATER.holds(x, z, -1), edge = x == p.x0 || x == p.x1 || z == p.z0 || z == p.z1;
            this.c.set(x, 3, z, lip ? (Sculpt.hash(x, z, 6) < 0.4 ? Blocks.MOSSY_STONE_BRICKS : Blocks.POLISHED_TUFF) : edge ? Blocks.CHISELED_TUFF_BRICKS
               : Sculpt.hash(x, z, 7) < 0.25 ? Blocks.POLISHED_TUFF : Blocks.TUFF_BRICKS);
            this.c.set(x, 2, z, lip ? Blocks.MOSSY_STONE_BRICKS : Blocks.TUFF_BRICKS);
            if (lip) {
               this.c.fill(x, -3, z, x, 1, z, Blocks.DEEPSLATE_TILES);
            }
         }
      }
      this.skirt(p, 2, -5, (x, y, z) -> (Math.floorMod(y, 4) == 0 ? Blocks.POLISHED_TUFF : Blocks.TUFF_BRICKS).defaultBlockState());
      for (int z : new int[] {-32, 4}) {
         this.pier(66, z, 74, z + 8, -6, -32, Blocks.TUFF_BRICKS, Blocks.POLISHED_TUFF);
         this.pier(82, z, 90, z + 8, -6, -32, Blocks.TUFF_BRICKS, Blocks.POLISHED_TUFF);
      }
   }

   private void anvil() {
      Piece p = ANVIL;
      for (int x = p.x0; x <= p.x1; x++) {
         for (int z = p.z0; z <= p.z1; z++) {
            int in = Math.min(Math.min(x - p.x0, p.x1 - x), Math.min(z - p.z0, p.z1 - z));
            Block face = in == 0 || in == 2 ? Blocks.POLISHED_BLACKSTONE_BRICKS : in == 1 ? Blocks.WAXED_EXPOSED_CUT_COPPER
               : (Math.floorDiv(x, 3) + Math.floorDiv(z, 3) & 1) == 0 ? Blocks.POLISHED_BASALT : Blocks.POLISHED_BLACKSTONE;
            this.c.set(x, -1, z, face);
            this.c.set(x, -2, z, Blocks.POLISHED_BLACKSTONE);
            this.c.set(x, -9, z, Blocks.POLISHED_BLACKSTONE);
         }
      }
      this.skirt(p, -2, -9, (x, y, z) -> (y == -5 ? Blocks.MAGMA_BLOCK : y == -9 || y == -2 ? Blocks.POLISHED_BLACKSTONE_BRICKS : Blocks.SMOOTH_BASALT).defaultBlockState());
      // the waist
      for (int y = -50; y <= -10; y++) {
         double t = (-10 - y) / 40.0, w = 25 - 11 * Math.sin(t * Math.PI * 0.8), d = 16 - 7 * Math.sin(t * Math.PI * 0.8);
         Piece ring = new Piece((int)-w, (int)w, -30 - (int)d, -30 + (int)d, 0);
         Block block = Math.floorMod(y, 9) < 2 ? Blocks.WAXED_CUT_COPPER : Blocks.POLISHED_BLACKSTONE_BRICKS;
         this.skirt(ring, y, y, (x, h, z) -> block.defaultBlockState());
         if (y == -10 || y == -18 || y == -26) {
            this.c.fill(ring.x0, y, ring.z0, ring.x1, y, ring.z1, Blocks.POLISHED_BLACKSTONE_BRICKS);
         }
      }
      horn().forEach((at, state) -> this.c.set(at.getX(), at.getY(), at.getZ(), state));
      for (int[] s : SHACKLES) {
         this.c.fill(s[0], 0, s[1], s[0] + 3, 5, s[1] + 3, Blocks.WAXED_CUT_COPPER);
         this.c.fill(s[0], 2, s[1], s[0] + 3, 3, s[1] + 3, Blocks.POLISHED_BLACKSTONE_BRICKS);
         this.c.fill(s[0] + 1, 6, s[1] + 1, s[0] + 2, 6, s[1] + 2, Blocks.WAXED_COPPER_BLOCK);
      }
      // the giant's sword, one end still white
      for (int x = -25; x <= -4; x++) {
         this.c.fill(x, 0, -48, x, 0, -47, x > -8 ? Blocks.OCHRE_FROGLIGHT : Blocks.IRON_BLOCK);
         if (x < -4) {
            this.c.set(x, 0, -49, Blocks.POLISHED_ANDESITE_SLAB);
            this.c.set(x, 0, -46, Blocks.POLISHED_ANDESITE_SLAB);
         }
      }
   }

   // ---------------------------------------------------------------- light nobody sees

   private void light(int x, int y, int z, int level) {
      if (this.c.empty(x, y, z)) {
         this.c.set(x, y, z, Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL, level));
      }
   }

   private void lights() {
      for (Piece p : PIECES) {
         for (int x = p.x0 + 2; x <= p.x1; x += 7) {
            for (int z = p.z0 + 2; z <= p.z1; z += 7) {
               this.light(x, p.y + (p == SCUTTLE && !trayClear(x, z) ? 6 : 4), z, p == TROUGH ? 13 : 11);
            }
         }
      }
      for (Map<BlockPos, BlockState> way : ways(this.arrangement)) {
         for (BlockPos at : way.keySet()) {
            if (Math.floorMod(at.getX(), 7) == 0 && Math.floorMod(at.getZ(), 7) == 0) {
               this.light(at.getX(), at.getY() + 4, at.getZ(), 10);
            }
         }
      }
      for (int x = 36; x <= 50; x += 7) {
         this.light(x, 4, -30, 11);
      }
      // the furnace's own on its rim, and high ones over the anvil, for the hammer
      for (int x = -28; x <= 28; x += 14) {
         this.light(x, 6, -94, 15);
         this.light(x, 22, -94, 15);
      }
      for (int x = -36; x <= 36; x += 12) {
         this.light(x, 34, 98, 9);
         this.light(x, 58, 98, 8);
      }
   }

   /** Where light is made stronger for the last picture. */
   static List<BlockPos> daylight() {
      List<BlockPos> out = new java.util.ArrayList<>();
      for (int x = ANVIL.x0 + 2; x <= ANVIL.x1; x += 14) {
         for (int z = ANVIL.z0 + 2; z <= ANVIL.z1; z += 7) {
            out.add(new BlockPos(x, 4, z));
         }
      }
      return out;
   }
}
