package com.hollowcrown;

import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.ChainBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.PointedDripstoneBlock;
import net.minecraft.world.level.block.WallBannerBlock;
import net.minecraft.world.level.block.WallSignBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DripstoneThickness;

/**
 * Every block of the Old Kings' Barrow. dx east, dz south of its middle; heights `h` count from the ground at the middle (y0).
 * The door looks north to the road; behind it the floor goes down in three flights: h -4, -7, -10. Seen from the first chamber the
 * fire of the third burns at the end of the line.
 *
 * <p>The mound lies on the land as it is; what is below the land is dug out and lined. Each chamber is of its own time: rough
 * standing stones, then pale plaster under a timber vault, then dark cut stone with pale ribs.
 */
final class BarrowBuild {
   private static final Direction N = Direction.NORTH, E = Direction.EAST, S = Direction.SOUTH, W = Direction.WEST;
   private static final Direction.Axis X = Direction.Axis.X, Y = Direction.Axis.Y, Z = Direction.Axis.Z;
   static final int FLOOR1 = -4, FLOOR2 = -7, FLOOR3 = -10;
   /** The third chamber: its middle south of the place's, and its half width; its corners are cut off. */
   static final int MID = 15, WIDE = 9;
   /** dx, height over the middle's ground, dz. The reader of the lectern stands south of it. */
   static final int[] LECTERN = {-7, FLOOR3 + 1, 10}, CHEST = {0, FLOOR3 + 1, 19};
   private static final int[][] GUARDS = {{6, 11}, {-6, 11}, {6, 19}, {-6, 19}};

   private final WasteKit k;
   private final int y0;

   BarrowBuild(WasteKit k) {
      this.k = k;
      this.y0 = k.y0;
   }

   void all() {
      this.mound();
      this.front();
      this.hollow();
      this.first();
      this.second();
      this.third();
      this.lights();
      this.green();
      for (int[] g : GUARDS) {
         this.k.guard(0, g[0], this.y0 + FLOOR3 + 1, g[1]);
      }
   }

   private void set(int x, int h, int z, BlockState s) {
      String drawn = s.getBlock() instanceof WallBannerBlock ? "minecraft:banner" : s.is(Blocks.DECORATED_POT) ? "minecraft:decorated_pot" : null;
      if (drawn != null) { // the game draws these from saved data: without it they stay unseen
         CompoundTag tag = new CompoundTag();
         tag.putString("id", drawn);
         this.k.p.set(x, this.y0 + h, z, s, tag);
         return;
      }
      this.k.set(x, this.y0 + h, z, s);
   }

   private void set(int x, int h, int z, Block b) {
      this.set(x, h, z, b.defaultBlockState());
   }

   private void set(int x, int h, int z, WasteKit.Stuff s) {
      this.k.set(x, this.y0 + h, z, s);
   }

   // ---- the mound

   /** The face of the forecourt: a shallow bay, its two ends reaching forward. */
   private static int face(int x) {
      return (int)Math.round(-19 - 4 * (x / 10.0) * (x / 10.0));
   }

   private static double wide(double z) {
      double w = z < 4 ? 14.5 : 14.5 - 4.5 * Terrain.smooth(4, 21, z);
      return Math.min(w, Math.sqrt(Math.max(0, 25.4 * 25.4 - z * z)));
   }

   private static double high(double z) {
      double h = 10.6 - 5.2 * Terrain.smooth(-12, 17, z);
      return h * Math.sqrt(Math.max(0, 1 - Math.pow(Terrain.clamp((z - 12) / 13.6), 2.4))) * (z < -19 ? 1 - 0.13 * (-19 - z) : 1);
   }

   /** The mound's top in blocks over y0, or a number below -50 where it is not. */
   private double top(int x, int z) {
      if (z < face(x) || z < -23) {
         return -99;
      }
      double w = wide(z), t = Math.abs(x) / w;
      if (t >= 1) {
         return -99;
      }
      return high(z) * Math.pow(1 - t * t, 1.05) + 0.55 * this.k.noise(x, z, 7, 21) + 0.5 * this.k.noise(x, z, 3.1, 22);
   }

   private int crown(int x, int z) {
      double t = this.top(x, z);
      return t < -50 ? this.k.g(x, z) : Math.max(this.k.g(x, z), this.y0 + (int)Math.round(t));
   }

   private void mound() {
      for (int x = -this.k.reach; x <= this.k.reach; x++) {
         for (int z = -this.k.reach; z <= this.k.reach; z++) {
            int g = this.k.g(x, z), top = this.crown(x, z);
            for (int y = g; y <= top && top > g; y++) {
               this.k.set(x, y, z, y == top ? Blocks.GRASS_BLOCK : y > top - 3 ? Blocks.DIRT : Blocks.COBBLESTONE);
            }
            // turf on the risers too: grass shows bare earth at its side, moss is green all round
            int low = top;
            for (int[] d : new int[][] {{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
               low = Math.min(low, Math.abs(x + d[0]) > this.k.reach || Math.abs(z + d[1]) > this.k.reach ? top : this.crown(x + d[0], z + d[1]));
            }
            for (int y = top; y > low && top > g; y--) {
               this.k.set(x, y, z, Blocks.MOSS_BLOCK);
            }
         }
      }
      // kerbstones round its foot, some sunk, some gone
      WasteKit.Stuff kerb = this.k.worn(Blocks.STONE, Blocks.ANDESITE, Blocks.TUFF, Blocks.MOSSY_COBBLESTONE);
      for (double z = -20; z <= 25; z += 0.25) {
         for (int side = -1; side <= 1; side += 2) {
            int x = (int)Math.round(side * (wide(z) - 0.4)), zz = (int)Math.round(z), stone = Math.floorDiv(zz + side, 3);
            double luck = this.k.chance(stone, 5, side);
            if (Math.floorMod(zz + side, 3) == 2 || luck < 0.2 || Math.hypot(x, zz) > 26) {
               continue;
            }
            int g = this.k.g(x, zz);
            this.k.foot(x, zz, g + (luck > 0.72 ? 2 : 1), kerb);
         }
      }
   }

   /** The forecourt: tall stones with dry walling between them, the door between the two tallest, and its leaf drawn aside. */
   private void front() {
      WasteKit.Stuff dry = this.k.worn(Blocks.COBBLESTONE, Blocks.STONE_BRICKS, Blocks.MOSSY_COBBLESTONE, Blocks.MOSSY_COBBLESTONE), tall = this.k.worn(Blocks.STONE, Blocks.STONE, Blocks.ANDESITE, Blocks.TUFF);
      for (int x = -11; x <= 11; x++) {
         int a = Math.abs(x), z = face(x);
         boolean stone = a == 4 || a == 5 || a == 7 || a == 8 || a == 10 || a == 11;
         int wall = (int)Math.round(8.2 - 5.2 * Math.pow(a / 11.0, 1.4));
         if (Math.hypot(x, z - 1) > 26) {
            continue;
         }
         for (int d = 0; d <= 1; d++) {
            this.k.foot(x, z + d, this.y0 + wall, dry);
         }
         if (stone) {
            int s = wall - 1 + (this.k.chance(a / 3 * 3 + (x < 0 ? 50 : 0), 9, 1) < 0.5 ? 1 : 0) - (a % 3 == 2 ? 0 : 1);
            this.k.foot(x, z - 1, this.y0 + s, tall);
            this.k.foot(x, z, this.y0 + s, tall);
         } else if (a > 3) {
            this.set(x, wall + 1, z, this.k.chance(x, 3, z) < 0.5 ? Blocks.MOSS_CARPET.defaultBlockState() : WasteKit.AIR);
         }
      }
      // the portal
      for (int side = -1; side <= 1; side += 2) {
         for (int z = -21; z <= -18; z++) {
            this.k.foot(2 * side, z, this.y0 + 5, WasteKit.of(Blocks.POLISHED_ANDESITE));
            this.k.foot(3 * side, z, this.y0 + 5, tall);
         }
      }
      for (int x = -4; x <= 4; x++) {
         for (int z = -21; z <= -18; z++) {
            this.set(x, 5, z, Math.abs(x) == 4 ? Blocks.STONE : Blocks.SMOOTH_STONE);
            this.set(x, 6, z, Math.abs(x) == 4 ? WasteKit.stair(Blocks.STONE_STAIRS, x < 0 ? E : W) : Blocks.SMOOTH_STONE.defaultBlockState());
         }
         if (Math.abs(x) <= 1) {
            this.set(x, 6, -21, Blocks.CHISELED_STONE_BRICKS);
         }
         if (Math.abs(x) <= 3) {
            this.set(x, 7, -21, x == 0 ? Blocks.SMOOTH_STONE.defaultBlockState() : Math.abs(x) == 3 ? WasteKit.slab(Blocks.SMOOTH_STONE_SLAB, false) : WasteKit.stair(Blocks.STONE_STAIRS, x < 0 ? E : W));
         }
      }
      // the paving, one flag deep in the land, thinning towards the trail
      WasteKit.Stuff flags = this.k.worn(Blocks.SMOOTH_STONE, Blocks.STONE_BRICKS, Blocks.ANDESITE, Blocks.MOSSY_STONE_BRICKS, Blocks.MOSS_BLOCK);
      for (int x = -11; x <= 11; x++) {
         for (int z = -26; z < face(x); z++) {
            if (Math.hypot(x, z) > 26.2 || this.k.solid(x, this.y0 + 1, z) && this.k.p.get(x, this.y0 + 1, z) != null) {
               continue;
            }
            double gone = Math.abs(x) / 11.0 + 0.35 * this.k.noise(x, z, 4, 23) + (z < -23 && Math.abs(x) > 2 ? 0.4 : 0);
            this.k.clear(x, z, Math.max(this.k.g(x, z), this.y0) + 1, this.y0 + 4);
            this.k.foot(x, z, this.y0 - 1, WasteKit.of(Blocks.DIRT));
            this.set(x, 0, z, gone < 0.5 ? flags.at(x, 0, z) : gone < 0.8 ? (this.k.chance(x, 1, z) < 0.5 ? Blocks.MOSS_BLOCK : Blocks.COARSE_DIRT).defaultBlockState() : Blocks.GRASS_BLOCK.defaultBlockState());
         }
      }
      // the door's leaf, one great slab, rolled along its groove to the west
      for (int x = -6; x <= -4; x++) {
         for (int h = 1; h <= 4; h++) {
            this.set(x, h, -22, x == -5 && h == 3 ? Blocks.CHISELED_STONE_BRICKS : Blocks.POLISHED_ANDESITE);
         }
      }
      for (int x = -3; x <= 2; x++) {
         this.set(x, 0, -22, WasteKit.slab(Blocks.SMOOTH_STONE_SLAB, false));
      }
      // two low lamp stones where the paving begins
      for (int side = -1; side <= 1; side += 2) {
         this.set(3 * side, 1, -25, Blocks.STONE);
         this.set(3 * side, 2, -25, Blocks.CHISELED_STONE_BRICKS);
         this.set(3 * side, 3, -25, Blocks.LANTERN);
      }
   }

   // ---- what is dug out

   /** How far out one is in the third chamber, in blocks of its half width: a square with its corners cut off. */
   static double out(double dx, double dz) {
      double a = Math.abs(dx), b = Math.abs(dz - MID);
      return Math.max(Math.max(a, b), (a + b) * 0.6);
   }

   /** The top of the floor along the middle line; the stairs lie on it. */
   private static int floor(int z) {
      return z <= -19 ? 0 : z <= -15 ? -19 - z : z <= -8 ? FLOOR1 : z <= -5 ? FLOOR1 - 8 - z : z <= 2 ? FLOOR2 : z <= 5 ? FLOOR2 + 2 - z : FLOOR3;
   }

   private static boolean stairs(int z) {
      return z >= -18 && z <= -15 || z >= -7 && z <= -5 || z >= 3 && z <= 5;
   }

   private static boolean open(int x, int h, int z) {
      int a = Math.abs(x);
      if (z >= -21 && z <= 5 && a <= 1 && h > floor(z) && h <= floor(z) + (stairs(z) ? 5 : 4)) {
         return true;
      }
      if (z >= -14 && z <= -8) { // each course of the first chamber's roof reaches further in
         int up = h - FLOOR1;
         if (up >= 1 && a <= (up <= 3 ? 4 : 7 - up)) {
            return true;
         }
         return up >= 1 && a >= 5 && a <= 8 && Math.abs(z + 11) <= (up <= 3 ? 2 : up == 4 ? 1 : -1);
      }
      if (z >= -4 && z <= 2) { // a round vault
         int up = h - FLOOR2;
         if (up >= 1 && a <= 4 && (up <= 4 || Math.hypot(a, up - 4) < 4.4)) {
            return true;
         }
         return up >= 1 && a >= 5 && a <= 8 && Math.abs(z + 1) <= (up <= 3 ? 2 : up == 4 ? 1 : -1);
      }
      if (z >= MID - WIDE && z <= MID + WIDE) {
         int up = h - FLOOR3;
         double r = up <= 5 ? WIDE : WIDE * Math.sqrt(Math.max(0, 1 - Math.pow((up - 5) / 6.0, 2)));
         return up >= 1 && up <= 10 && out(x, z) <= r + 0.05;
      }
      return false;
   }

   private void hollow() {
      WasteKit.Stuff rough = this.k.worn(Blocks.STONE, Blocks.ANDESITE, Blocks.TUFF, Blocks.COBBLESTONE, Blocks.MOSSY_COBBLESTONE), earth = this.k.worn(Blocks.PACKED_MUD, Blocks.PACKED_MUD, Blocks.COARSE_DIRT, Blocks.ROOTED_DIRT);
      WasteKit.Stuff white = this.k.worn(Blocks.CALCITE, Blocks.CALCITE, Blocks.POLISHED_DIORITE); // behind the pall, or black cloth is lost before a dark wall
      WasteKit.Stuff pale = this.k.worn(Blocks.TUFF_BRICKS, Blocks.TUFF_BRICKS, Blocks.POLISHED_TUFF);
      WasteKit.Stuff dark = this.k.worn(Blocks.DEEPSLATE_TILES, Blocks.DEEPSLATE_BRICKS, Blocks.DEEPSLATE_TILES);
      for (int x = -11; x <= 11; x++) {
         for (int z = -21; z <= 25; z++) {
            for (int h = FLOOR3 - 1; h <= 5; h++) {
               if (open(x, h, z)) {
                  this.set(x, h, z, WasteKit.AIR);
                  continue;
               }
               boolean over = false, under = false, beside = false;
               for (int dx = -1; dx <= 1; dx++) {
                  for (int dz = -1; dz <= 1; dz++) {
                     under |= open(x + dx, h + 1, z + dz);
                     over |= open(x + dx, h - 1, z + dz);
                     beside |= open(x + dx, h, z + dz);
                  }
               }
               if (!over && !under && !beside || z < -18) {
                  continue;
               }
               boolean floor = open(x, h + 1, z);
               if (z <= -8) {
                  this.set(x, h, z, floor ? earth : rough);
               } else if (z <= 2) {
                  this.set(x, h, z, floor ? Math.abs(x) <= 1 ? Blocks.SMOOTH_STONE : (x + z & 1) == 0 ? Blocks.POLISHED_ANDESITE : Blocks.TUFF_BRICKS
                        : h > FLOOR2 + 4 && Math.abs(x) <= 5 && z > -5 && z < 3 ? Blocks.SPRUCE_PLANKS : h == FLOOR2 + 1 ? Blocks.STONE_BRICKS : z <= -5 ? Blocks.STONE_BRICKS : Blocks.CALCITE);
               } else {
                  this.set(x, h, z, x > 3 && z > 4 && z < 11 && h > FLOOR3 && h <= FLOOR3 + 5 ? white : z > 4 && Math.abs(x) > 2 && h > FLOOR3 && h <= FLOOR3 + 5 ? pale : dark);
               }
            }
         }
      }
      // the three flights
      for (int z = -18; z <= 5; z++) {
         if (stairs(z)) {
            for (int x = -1; x <= 1; x++) {
               this.set(x, floor(z), z, WasteKit.stair(z < -8 ? Blocks.COBBLESTONE_STAIRS : z < 3 ? Blocks.STONE_BRICK_STAIRS : Blocks.POLISHED_DEEPSLATE_STAIRS, N));
               this.set(x, floor(z) - 1, z, z < -8 ? Blocks.COBBLESTONE : Blocks.STONE_BRICKS);
            }
         }
      }
      // smooth sill of the door
      for (int x = -1; x <= 1; x++) {
         for (int z = -21; z <= -19; z++) {
            this.set(x, 0, z, Blocks.SMOOTH_STONE);
         }
      }
   }

   // ---- graves

   /** A king's place: the name stone at its foot, three blocks of bed behind it. `a` blocks from the stone towards the head, `b` across. */
   private final class Bed {
      final int x, z, floor;
      final Direction foot;

      Bed(int x, int floor, int z, Direction foot) {
         this.x = x;
         this.floor = floor;
         this.z = z;
         this.foot = foot;
      }

      void set(int a, int up, int b, BlockState s) {
         Direction right = this.foot.getClockWise();
         BarrowBuild.this.set(this.x - this.foot.getStepX() * a + right.getStepX() * b, this.floor + up, this.z - this.foot.getStepZ() * a + right.getStepZ() * b, s);
      }

      void set(int a, int up, int b, Block s) {
         this.set(a, up, b, s.defaultBlockState());
      }

      /** Solid sides and a lid. */
      void tomb(Block side, Block lid) {
         for (int a = 1; a <= 3; a++) {
            for (int b = -1; b <= 1; b++) {
               this.set(a, 1, b, side);
               this.set(a, 2, b, WasteKit.slab(lid, false));
            }
         }
      }

      /** The stone at the foot, with what is cut in it; none: it stays smooth. */
      void stone(Block stone, Block shoulder, String... lines) {
         this.set(0, 1, 0, stone);
         this.set(0, 2, 0, stone);
         Direction right = this.foot.getClockWise();
         this.set(0, 1, 1, WasteKit.stair(shoulder, right.getOpposite()));
         this.set(0, 1, -1, WasteKit.stair(shoulder, right));
         if (lines.length > 0) {
            CompoundTag tag = new CompoundTag();
            tag.putString("id", "minecraft:sign");
            tag.put("front_text", text(lines));
            tag.put("back_text", text());
            tag.putBoolean("is_waxed", true);
            BarrowBuild.this.k.p.set(this.x + this.foot.getStepX(), BarrowBuild.this.y0 + this.floor + 2, this.z + this.foot.getStepZ(), Blocks.BIRCH_WALL_SIGN.defaultBlockState().setValue(WallSignBlock.FACING, this.foot), tag);
         }
      }
   }

   private static CompoundTag text(String... lines) {
      CompoundTag tag = new CompoundTag();
      ListTag list = new ListTag();
      int first = lines.length < 4 ? 1 : 0;
      for (int i = 0; i < 4; i++) {
         list.add(StringTag.valueOf("\"" + (i >= first && i - first < lines.length ? lines[i - first] : "") + "\""));
      }
      tag.put("messages", list);
      tag.putString("color", "black");
      tag.putBoolean("has_glowing_text", false);
      return tag;
   }

   private static BlockState candles(Block candle, int n, boolean lit) {
      return candle.defaultBlockState().setValue(CandleBlock.CANDLES, n).setValue(CandleBlock.LIT, lit);
   }

   private static BlockState lantern() {
      return Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true);
   }

   private static BlockState banner(Block wall, Direction facing) {
      return wall.defaultBlockState().setValue(WallBannerBlock.FACING, facing);
   }

   /** The oldest: standing stones, stamped earth, a roof of slabs each laid a little further in. */
   private void first() {
      for (int[] p : new int[][] {{2, -14}, {-2, -14}, {2, -8}, {-2, -8}}) {
         for (int up = 1; up <= 4; up++) {
            this.set(p[0], FLOOR1 + up, p[1], up == 1 && this.k.chance(p[0], 2, p[1]) < 0.5 ? Blocks.MOSSY_COBBLESTONE : Blocks.STONE);
         }
      }
      // flat stones where everybody has walked
      for (int z = -14; z <= -8; z++) {
         for (int x = -1; x <= 1; x++) {
            if (this.k.chance(x, 8, z) < 0.62) {
               this.set(x, FLOOR1, z, this.k.chance(x, 9, z) < 0.5 ? Blocks.STONE : Blocks.ANDESITE);
            }
         }
      }
      // Oswin's: unhewn, moss on it, a pot at either side of the stone
      Bed one = new Bed(5, FLOOR1, -11, W);
      one.tomb(Blocks.COBBLESTONE, Blocks.STONE_SLAB);
      for (int a = 1; a <= 3; a++) {
         one.set(a, 1, 1, Blocks.MOSSY_COBBLESTONE);
      }
      one.set(3, 2, 0, WasteKit.stair(Blocks.STONE_STAIRS, E));
      one.stone(Blocks.STONE, Blocks.COBBLESTONE_STAIRS, "OSWIN", "THE FIRST.", "DIED OLD.");
      one.set(1, 1, 2, Blocks.DECORATED_POT);
      one.set(3, 1, -2, Blocks.DECORATED_POT);
      one.set(1, 1, -2, candles(Blocks.CANDLE, 3, true));
      // Brannoc's: he lies in his boat, on a floor the colour of the sea
      Bed two = new Bed(-5, FLOOR1, -11, E);
      for (int a = 1; a <= 3; a++) {
         for (int b = -2; b <= 2; b++) {
            two.set(a, 0, b, (a + b & 1) == 0 ? Blocks.PRISMARINE : Blocks.PRISMARINE_BRICKS);
         }
         two.set(a, 1, 0, Blocks.SPRUCE_PLANKS);
         two.set(a, 1, 1, WasteKit.under(Blocks.DARK_OAK_STAIRS, N));
         two.set(a, 1, -1, WasteKit.under(Blocks.DARK_OAK_STAIRS, S));
         two.set(a, 2, 0, a == 3 ? WasteKit.slab(Blocks.SMOOTH_QUARTZ_SLAB, false) : Blocks.CYAN_CARPET.defaultBlockState());
      }
      two.set(1, 1, 0, WasteKit.under(Blocks.DARK_OAK_STAIRS, W));
      two.set(3, 2, 1, WasteKit.slab(Blocks.DARK_OAK_SLAB, false));
      two.set(3, 2, -1, WasteKit.slab(Blocks.DARK_OAK_SLAB, false));
      two.stone(Blocks.STONE, Blocks.COBBLESTONE_STAIRS, "BRANNOC.", "DIED AT SEA.", "BROUGHT HOME.");
      two.set(2, 1, 2, Blocks.BARREL);
      two.set(1, 1, -2, candles(Blocks.CANDLE, 2, true));
   }

   /** Pale plaster, a timber vault on stone ribs, a floor of two stones. */
   private void second() {
      for (int z : new int[] {-4, 2}) {
         for (int side = -1; side <= 1; side += 2) {
            for (int up = 1; up <= 4; up++) {
               this.set(4 * side, FLOOR2 + up, z, up == 1 || up == 4 ? Blocks.CHISELED_STONE_BRICKS.defaultBlockState() : WasteKit.log(Blocks.STRIPPED_DARK_OAK_LOG, Y));
            }
            this.set(4 * side, FLOOR2 + 5, z, WasteKit.under(Blocks.DARK_OAK_STAIRS, side < 0 ? W : E));
            this.set(3 * side, FLOOR2 + 6, z, WasteKit.under(Blocks.DARK_OAK_STAIRS, side < 0 ? W : E));
            this.set(3 * side, FLOOR2 + 7, z, Blocks.DARK_OAK_PLANKS);
            this.set(2 * side, FLOOR2 + 7, z, WasteKit.under(Blocks.DARK_OAK_STAIRS, side < 0 ? W : E));
         }
         for (int x = -1; x <= 1; x++) {
            this.set(x, FLOOR2 + 8, z, WasteKit.log(Blocks.STRIPPED_DARK_OAK_LOG, X));
         }
      }
      for (int z = -4; z <= 2; z++) {
         this.set(0, FLOOR2 + 8, z, WasteKit.log(Blocks.STRIPPED_DARK_OAK_LOG, Z));
      }
      // Edrith's: bright cloth, flowers, music
      Bed three = new Bed(5, FLOOR2, -1, W);
      three.tomb(Blocks.POLISHED_DIORITE, Blocks.SMOOTH_QUARTZ_SLAB);
      three.stone(Blocks.CALCITE, Blocks.POLISHED_DIORITE_STAIRS, "QUEEN EDRITH.", "DIED LAUGHING.");
      three.set(3, 3, 0, banner(Blocks.YELLOW_WALL_BANNER, W));
      three.set(3, 1, 2, Blocks.JUKEBOX);
      three.set(1, 1, 2, Blocks.POTTED_ORANGE_TULIP);
      three.set(1, 1, -2, Blocks.POTTED_DANDELION);
      three.set(2, 1, -2, Blocks.POTTED_POPPY);
      three.set(3, 1, -2, candles(Blocks.YELLOW_CANDLE, 3, true));
      // Corvan's: every blanket in the house, and a stove
      Bed four = new Bed(-5, FLOOR2, -1, E);
      four.tomb(Blocks.POLISHED_DIORITE, Blocks.SMOOTH_QUARTZ_SLAB);
      Block[] blanket = {Blocks.RED_WOOL, Blocks.WHITE_WOOL};
      for (int b = -1; b <= 1; b++) {
         for (int a = 1; a <= 2; a++) {
            four.set(a, 1, b, blanket[a - 1]);
            four.set(a, 2, b, a == 1 ? Blocks.BROWN_CARPET : Blocks.RED_CARPET);
         }
      }
      four.stone(Blocks.CALCITE, Blocks.POLISHED_DIORITE_STAIRS, "CORVAN.", "DIED OF A COLD.");
      four.set(3, 1, -2, Blocks.BRICKS);
      four.set(3, 2, -2, Blocks.BRICKS);
      four.set(3, 3, -2, Blocks.BRICK_WALL);
      four.set(2, 1, -2, WasteKit.slab(Blocks.BRICK_SLAB, false));
      four.set(1, 1, 2, Blocks.BROWN_WOOL);
      four.set(1, 2, 2, Blocks.WHITE_CARPET);
      four.set(3, 1, 2, candles(Blocks.CANDLE, 3, true));
   }

   // ---- the third chamber

   private void third() {
      // the floor in rings, a pale way through the middle
      for (int x = -WIDE; x <= WIDE; x++) {
         for (int z = MID - WIDE; z <= MID + WIDE; z++) {
            double o = out(x, z);
            if (o <= WIDE + 0.05) {
               this.set(x, FLOOR3, z, Math.abs(x) <= 1 && z < 22 ? Blocks.SMOOTH_STONE : o > 6.3 ? Blocks.POLISHED_DEEPSLATE : o > 5 ? Blocks.TUFF_BRICKS : Blocks.POLISHED_TUFF);
            }
         }
      }
      // eight pale ribs from the floor to the crown
      for (int[] d : new int[][] {{3, 9}, {-3, 9}, {3, -9}, {-3, -9}, {9, 3}, {9, -3}, {-9, 3}, {-9, -3}}) {
         for (int up = 1; up <= 5; up++) {
            this.set(d[0], FLOOR3 + up, MID + d[1], up == 1 || up == 5 ? Blocks.CHISELED_STONE_BRICKS : Blocks.CALCITE);
         }
         for (int up = 6; up <= 11; up++) {
            // under each course of the dome, from where the course above begins to where this one ends: no gap between them
            for (double f = 1; f >= 0.1; f -= 0.04) {
               int x = (int)Math.round(d[0] * f), z = MID + (int)Math.round(d[1] * f);
               int bx = (int)Math.round(d[0] * (f + 0.12)), bz = MID + (int)Math.round(d[1] * (f + 0.12));
               if (open(x, FLOOR3 + up, z) && (!open(x, FLOOR3 + up + 1, z) || !open(bx, FLOOR3 + up, bz))) {
                  this.set(x, FLOOR3 + up, z, Blocks.CALCITE);
               }
            }
         }
      }
      Bed five = new Bed(3, FLOOR3, 10, N), six = new Bed(-3, FLOOR3, 10, N), seven = new Bed(3, FLOOR3, 15, N), eight = new Bed(-3, FLOOR3, 15, N);
      five.tomb(Blocks.POLISHED_DIORITE, Blocks.SMOOTH_STONE_SLAB);
      five.stone(Blocks.CALCITE, Blocks.POLISHED_DIORITE_STAIRS, "MERRIT.", "DIED YOUNG.", "MUCH MISSED.");
      // much missed: they still bring flowers
      int n = 0;
      for (int[] p : new int[][] {{1, -2}, {2, -2}, {3, -2}, {2, 2}, {3, 2}}) {
         five.set(p[0], 1, p[1], new Block[] {Blocks.POTTED_WHITE_TULIP, Blocks.POTTED_OXEYE_DAISY, Blocks.POTTED_LILY_OF_THE_VALLEY, Blocks.POTTED_PINK_TULIP, Blocks.POTTED_AZURE_BLUET}[n++]);
      }
      six.tomb(Blocks.POLISHED_DIORITE, Blocks.SMOOTH_STONE_SLAB);
      six.stone(Blocks.CALCITE, Blocks.POLISHED_DIORITE_STAIRS, "QUEEN ISOLDRA.", "DIED ASLEEP.");
      for (int b = -1; b <= 1; b++) {
         six.set(1, 1, b, Blocks.LIGHT_BLUE_WOOL);
         six.set(2, 1, b, Blocks.LIGHT_BLUE_WOOL);
         six.set(1, 2, b, Blocks.LIGHT_BLUE_CARPET);
         six.set(2, 2, b, Blocks.LIGHT_BLUE_CARPET);
      }
      seven.tomb(Blocks.POLISHED_DIORITE, Blocks.SMOOTH_STONE_SLAB);
      seven.stone(Blocks.CALCITE, Blocks.POLISHED_DIORITE_STAIRS, "THEODRIC.", "ASKED TO GO.", "WENT.");
      seven.set(3, 3, 0, candles(Blocks.WHITE_CANDLE, 1, true));
      seven.set(3, 2, 0, Blocks.SMOOTH_STONE);
      // the eighth: a smooth stone, a made bed, a folded cloth
      for (int a = 1; a <= 3; a++) {
         for (int b = -1; b <= 1; b++) {
            eight.set(a, 1, b, Blocks.WHITE_WOOL);
            eight.set(a, 2, b, a == 3 && b == 0 ? WasteKit.slab(Blocks.SMOOTH_QUARTZ_SLAB, false) : (a == 1 && b == 0 ? Blocks.GRAY_CARPET : Blocks.WHITE_CARPET).defaultBlockState());
         }
      }
      eight.stone(Blocks.SMOOTH_STONE, Blocks.POLISHED_DIORITE_STAIRS);

      this.pall();
      this.capstone();
      this.crossing();
      this.fire();
      this.tears();
      this.grave();
      this.name();

      for (int[] g : GUARDS) {
         this.set(g[0], FLOOR3, g[1], Blocks.CHISELED_DEEPSLATE);
         this.set(g[0], FLOOR3, g[1] + 1, Blocks.CHISELED_DEEPSLATE);
      }
      this.set(CHEST[0], CHEST[1] - 1, CHEST[2], Blocks.CHISELED_DEEPSLATE);
      this.k.chest(CHEST[0], this.y0 + CHEST[1], CHEST[2], N, "vault");
      // five lamps on long chains
      this.lamp(0, FLOOR3 + 7, MID);
      for (int x = -5; x <= 5; x += 10) {
         this.lamp(x, FLOOR3 + 5, 10);
         this.lamp(x, FLOOR3 + 5, 19);
      }
   }

   /** A lantern at this height on a chain from whatever roof is over it. */
   private void lamp(int x, int h, int z) {
      this.set(x, h, z, lantern());
      for (int up = h + 1; open(x, up, z) && !this.k.solid(x, this.y0 + up, z); up++) {
         this.set(x, up, z, Blocks.CHAIN.defaultBlockState().setValue(ChainBlock.AXIS, Y));
      }
   }

   /** One, to cover him: black cloth over a pale bier, its folds hanging down, pale stone seen between them; a light beside it. */
   private void pall() {
      for (int x = 5; x <= 8; x++) {
         for (int z = 8; z <= 9; z++) {
            this.set(x, FLOOR3 + 1, z, Blocks.POLISHED_DIORITE);
            this.set(x, FLOOR3 + 2, z, Blocks.CALCITE);
            this.set(x, FLOOR3 + 3, z, Blocks.BLACK_WOOL); // so high that the beds do not hide it from the middle
         }
      }
      this.set(5, FLOOR3 + 3, 10, banner(Blocks.BLACK_WALL_BANNER, S));
      this.set(7, FLOOR3 + 3, 10, banner(Blocks.BLACK_WALL_BANNER, S));
      this.set(4, FLOOR3 + 3, 8, banner(Blocks.BLACK_WALL_BANNER, W));
      this.set(8, FLOOR3 + 1, 10, Blocks.CHISELED_STONE_BRICKS);
      this.set(8, FLOOR3 + 2, 10, Blocks.LANTERN);
   }

   /** Two, to keep him: the covering stone, still on its rollers. */
   private void capstone() {
      for (int x = 7; x <= 9; x++) {
         for (int z = 13; z <= 17; z++) {
            if (z == 14 || z == 16) {
               this.set(x, FLOOR3 + 1, z, WasteKit.log(Blocks.STRIPPED_SPRUCE_LOG, X));
            }
            this.set(x, FLOOR3 + 2, z, Blocks.SMOOTH_STONE);
         }
      }
      for (int z = 14; z <= 16; z++) {
         this.set(8, FLOOR3 + 3, z, WasteKit.slab(Blocks.SMOOTH_STONE_SLAB, false));
      }
   }

   /** Three, to take him: a strip of dark water, a landing, a boat with its lamp. */
   private void crossing() {
      for (int x = 5; x <= 8; x++) {
         for (int z = 21; z <= 23; z++) {
            this.set(x, FLOOR3 - 1, z, Blocks.DARK_PRISMARINE);
            this.set(x, FLOOR3, z, Blocks.WATER);
         }
      }
      this.set(5, FLOOR3 + 1, 22, WasteKit.under(Blocks.SPRUCE_STAIRS, E));
      this.set(6, FLOOR3 + 1, 22, WasteKit.slab(Blocks.SPRUCE_SLAB, false));
      this.set(7, FLOOR3 + 1, 22, WasteKit.under(Blocks.SPRUCE_STAIRS, W));
      this.set(8, FLOOR3 + 1, 20, Blocks.SPRUCE_FENCE);
      this.set(8, FLOOR3 + 2, 20, Blocks.SPRUCE_FENCE);
      this.set(8, FLOOR3 + 3, 20, Blocks.LANTERN);
   }

   /** Four, to warm him: a laid fire, burning. It stands at the end of the line from the door. */
   private void fire() {
      for (int x = -2; x <= 2; x++) {
         for (int z = 22; z <= 24; z++) {
            this.set(x, FLOOR3, z, Blocks.BRICKS);
            if (Math.abs(x) <= 1) {
               this.set(x, FLOOR3 + 1, z, WasteKit.log(Blocks.STRIPPED_OAK_LOG, X));
            }
         }
      }
      for (int x = -1; x <= 1; x++) {
         this.set(x, FLOOR3 + 2, 23, Blocks.CAMPFIRE.defaultBlockState().setValue(CampfireBlock.LIT, true).setValue(CampfireBlock.FACING, x == 0 ? N : E));
         this.set(x, FLOOR3 + 2, 24, WasteKit.log(Blocks.OAK_LOG, X));
      }
   }

   /** Five, to wash him: a basin under a stone that drips, and towels. */
   private void tears() {
      this.set(-6, FLOOR3 + 1, 22, Blocks.WATER_CAULDRON.defaultBlockState().setValue(LayeredCauldronBlock.LEVEL, 3));
      int up = 1;
      while (open(-6, FLOOR3 + up, 22)) {
         up++;
      }
      this.set(-6, FLOOR3 + up, 22, Blocks.DRIPSTONE_BLOCK);
      DripstoneThickness[] thick = {DripstoneThickness.BASE, DripstoneThickness.MIDDLE, DripstoneThickness.MIDDLE, DripstoneThickness.FRUSTUM, DripstoneThickness.TIP};
      for (int i = 0; i < 5; i++) {
         this.set(-6, FLOOR3 + up - 1 - i, 22, Blocks.POINTED_DRIPSTONE.defaultBlockState().setValue(PointedDripstoneBlock.TIP_DIRECTION, Direction.DOWN).setValue(PointedDripstoneBlock.THICKNESS, thick[i]));
      }
      this.set(-7, FLOOR3 + 1, 22, Blocks.CALCITE);
      this.set(-7, FLOOR3 + 2, 22, Blocks.WHITE_CARPET);
      this.set(-6, FLOOR3 + 1, 23, Blocks.CALCITE);
      this.set(-6, FLOOR3 + 2, 23, candles(Blocks.LIGHT_BLUE_CANDLE, 2, true));
   }

   /** Six, to hold him: dug, squared, and the earth beside it. */
   private void grave() {
      for (int x = -9; x <= -7; x++) {
         for (int z = 13; z <= 17; z++) {
            boolean hole = x == -8 && z >= 14 && z <= 16;
            this.set(x, FLOOR3, z, hole ? WasteKit.AIR : (this.k.chance(x, 6, z) < 0.6 ? Blocks.COARSE_DIRT : Blocks.ROOTED_DIRT).defaultBlockState());
            this.set(x, FLOOR3 - 1, z, Blocks.COARSE_DIRT);
         }
      }
      for (int z = 14; z <= 16; z++) {
         this.set(-9, FLOOR3 + 1, z, Blocks.COARSE_DIRT);
      }
      this.set(-9, FLOOR3 + 2, 15, Blocks.COARSE_DIRT);
   }

   /** Seven, to let him go: a stone cut full of letters, and before it the desk for what is written here. */
   private void name() {
      for (int x = -8; x <= -6; x++) {
         for (int up = 1; up <= 4; up++) {
            this.set(x, FLOOR3 + up, 8, up > 1 && up < 4 ? Blocks.CHISELED_TUFF_BRICKS : Blocks.CALCITE);
         }
      }
      this.set(-7, FLOOR3 + 5, 8, WasteKit.slab(Blocks.SMOOTH_QUARTZ_SLAB, false));
      this.set(LECTERN[0], LECTERN[1], LECTERN[2], Blocks.LECTERN.defaultBlockState().setValue(LecternBlock.FACING, S));
      this.set(-8, FLOOR3 + 1, 9, candles(Blocks.WHITE_CANDLE, 4, true));
      this.set(-6, FLOOR3 + 1, 9, candles(Blocks.WHITE_CANDLE, 3, true));
   }

   /** Lanterns where one goes down; and a faint glow of the game's own unseen light, so that nothing is born in a dark corner here. */
   private void lights() {
      for (int x = -3; x <= 3; x += 6) {
         this.lamp(x, FLOOR1 + 4, -11);
         this.lamp(x, FLOOR2 + 5, -1);
      }
      for (int[] p : new int[][] {{0, 3, -17}, {7, FLOOR1 + 3, -9}, {-7, FLOOR1 + 3, -9}, {7, FLOOR2 + 3, 1}, {-7, FLOOR2 + 3, 1}, {0, FLOOR3 + 6, 4}, {9, FLOOR3 + 4, 10}, {-9, FLOOR3 + 4, 10}, {9, FLOOR3 + 4, 20}, {-9, FLOOR3 + 4, 20}, {9, FLOOR3 + 4, 15},
            {-9, FLOOR3 + 4, 15}}) {
         if (open(p[0], p[1], p[2])) {
            this.set(p[0], p[1], p[2], Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL, 9));
         }
      }
   }

   // ---- what grows

   private void green() {
      // seven stones along the ridge, lower and lower
      int[] ridge = {-15, -10, -5, 0, 5, 10, 15};
      for (int i = 0; i < 7; i++) {
         // each two blocks long and one thick, its broad side to the road, one shoulder lower than the other
         int z = ridge[i], x = (i & 1) == 0 ? 0 : i % 4 == 1 ? 1 : -1, tall = i < 3 ? 3 : 2;
         for (int part = 0; part <= 1; part++) {
            int top = this.crown(x, z + part), own = tall - (part == i % 2 ? 1 : 0);
            for (int up = 0; up <= own; up++) {
               this.k.set(x, top + up, z + part, this.k.chance(x, i * 7 + up, z + part) < 0.3 ? Blocks.ANDESITE : i % 3 == 1 ? Blocks.TUFF : Blocks.STONE);
            }
            this.k.set(x, top + own + 1, z + part, part == i % 2 ? WasteKit.stair(Blocks.STONE_STAIRS, part == 0 ? S : N) : WasteKit.slab(Blocks.STONE_SLAB, false));
         }
      }
      this.thorn(5, 19);
      for (int x = -this.k.reach; x <= this.k.reach; x++) {
         for (int z = -this.k.reach; z <= this.k.reach; z++) {
            int y = this.crown(x, z);
            BlockState on = this.k.p.get(x, y, z);
            if (on == null || !(on.is(Blocks.GRASS_BLOCK) || on.is(Blocks.MOSS_BLOCK)) || this.k.solid(x, y + 1, z)) {
               continue;
            }
            double u = this.k.chance(x, 41, z), lush = this.k.noise(x, z, 5, 11);
            if (u < 0.34 + 0.2 * lush) {
               this.k.set(x, y + 1, z, u < 0.24 ? Blocks.SHORT_GRASS : lush > 0.2 ? Blocks.OXEYE_DAISY : lush < -0.2 ? Blocks.FERN : Blocks.AZURE_BLUET);
            }
         }
      }
   }

   private static BlockState leaves(Block b) {
      return b.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true);
   }

   /** An old thorn on the mound's tail, bent by the west wind. */
   private void thorn(int x, int z) {
      int g = this.crown(x, z);
      double[][] trunk = {{x, g - 1, z}, {x, g + 3, z}, {x + 2, g + 6, z}, {x + 5, g + 7, z - 1}};
      for (int i = 0; i < 3; i++) {
         this.k.beam(trunk[i][0], trunk[i][1], trunk[i][2], trunk[i + 1][0], trunk[i + 1][1], trunk[i + 1][2], Blocks.OAK_LOG);
      }
      for (double[] c : new double[][] {{x + 2, g + 8, z, 2.6}, {x + 5, g + 8, z - 1, 2.9}, {x + 4, g + 7, z + 2, 2.2}}) {
         for (int dx = -3; dx <= 3; dx++) {
            for (int dy = -2; dy <= 2; dy++) {
               for (int dz = -3; dz <= 3; dz++) {
                  int a = (int)c[0] + dx, b = (int)c[1] + dy, e = (int)c[2] + dz;
                  if (Math.sqrt(dx * dx + 2.4 * dy * dy + dz * dz) < c[3] - 0.7 * this.k.chance(a, b, e) && !this.k.solid(a, b, e) && Math.hypot(a, e) < 26) {
                     this.k.set(a, b, e, leaves(this.k.chance(a, b + 9, e) < 0.25 ? Blocks.FLOWERING_AZALEA_LEAVES : Blocks.AZALEA_LEAVES));
                  }
               }
            }
         }
      }
   }
}
