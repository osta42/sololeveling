package com.sololeveling;

import com.sololeveling.Floor18City.House;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;

/** The Sleeping City in blocks: the island and its streets, every house twice (once overhead, upside down), the tower that hangs, and the window the hunter climbs out of. */
final class Floor18Build {
   /** What is y in the lower city is this less y in the hanging one. */
   static final int MIRROR = 61;
   /** The hanging city reaches this far south, and no nearer to the window. */
   static final int HANGS_TO = 50;
   private static final int OUT = 0, IN = 1, LEFT = 2, RIGHT = 3;
   private static final Direction[] FACE = {Direction.SOUTH, Direction.WEST, Direction.NORTH, Direction.EAST};
   private static final Block[] WALLS = {Blocks.LIGHT_BLUE_TERRACOTTA, Blocks.WHITE_TERRACOTTA, Blocks.LIGHT_GRAY_TERRACOTTA, Blocks.MAGENTA_TERRACOTTA, Blocks.CYAN_TERRACOTTA};
   private static final Block[] TILES = {Blocks.DEEPSLATE_TILES, Blocks.DARK_PRISMARINE, Blocks.WAXED_WEATHERED_CUT_COPPER};
   private static final Block[] TILE_STAIRS = {Blocks.DEEPSLATE_TILE_STAIRS, Blocks.DARK_PRISMARINE_STAIRS, Blocks.WAXED_WEATHERED_CUT_COPPER_STAIRS};
   private static final Block[] TILE_SLABS = {Blocks.DEEPSLATE_TILE_SLAB, Blocks.DARK_PRISMARINE_SLAB, Blocks.WAXED_WEATHERED_CUT_COPPER_SLAB};
   private final FloorCanvas c;
   private final Floor18City city = Floor18City.get();
   private House h;
   private boolean up = true;

   Floor18Build(FloorCanvas c) {
      this.c = c;
   }

   void all() {
      this.island();
      this.ends();
      this.bridges();
      for (House house : this.city.houses) {
         this.h = house;
         this.up = true;
         this.house();
      }
      this.hanging();
      this.tower();
      this.window();
      this.plinth();
      this.court();
      this.climb();
      this.lights();
   }

   // ---------------------------------------------------------------- the ground

   private static double chance(int x, int y, int z) {
      return Sculpt.hash(x, y, z);
   }

   private static Block paving(int x, int z, double edge) {
      double p = chance(x, 3, z);
      double round = Math.hypot(x - Floor18City.SQUARE_X, z - Floor18City.SQUARE_Z);
      if (round <= Floor18City.SQUARE_R + 0.2) {
         for (double ring : new double[] {9.5, 16.5, 25.5}) {
            if (Math.abs(round - ring) < 0.55) {
               return Blocks.WAXED_CUT_COPPER;
            }
         }
         double spoke = Math.toDegrees(Math.atan2(z - Floor18City.SQUARE_Z, x - Floor18City.SQUARE_X));
         if (round > 9.5 && round < 25.5 && Math.abs(Math.IEEEremainder(spoke, 30)) * round * Math.PI / 180 < 0.55) {
            return Blocks.POLISHED_DIORITE;
         }
         return round > 25.5 ? Blocks.POLISHED_DEEPSLATE : (int)(round / 2.4) % 2 == 0 ? Blocks.POLISHED_ANDESITE : p < 0.25 ? Blocks.ANDESITE : Blocks.POLISHED_DIORITE;
      }
      if (edge > -1.05) {
         return Blocks.POLISHED_DEEPSLATE;
      }
      for (Floor18City.Street s : Floor18City.STREETS) {
         if (s.main() && Floor18City.toLine(s.line(), x, z) < 0.62 && (x < Floor18City.COURT_X0 || x > Floor18City.COURT_X1 || z < Floor18City.COURT_Z0 || z > Floor18City.COURT_Z1)) {
            return Blocks.POLISHED_DIORITE;
         }
      }
      return p < 0.46 ? Blocks.POLISHED_ANDESITE : p < 0.72 ? Blocks.ANDESITE : p < 0.95 ? Blocks.STONE_BRICKS : Blocks.POLISHED_DIORITE;
   }

   private void island() {
      for (int x = -92; x <= 92; x++) {
         for (int z = -92; z <= 92; z++) {
            if (!this.city.ground(x, z)) {
               continue;
            }
            double canal = Floor18City.canal(x, z), rim = Floor18City.inland(x, z);
            boolean street = this.city.street(x, z), over = canal <= 0;
            if (over) {
               continue;
            }
            int top = Floor18City.level(x, z) - 1;
            if (z > 62) {
               continue; // the window has a floor of its own
            }
            if (this.city.court(x, z) || !street && this.city.house(x, z) == null && (z > 52 || Floor18City.paved(x, z) < 1.6) && canal > 1.4) {
               this.c.set(x, top, z, chance(x, 5, z) < 0.55 ? Blocks.TUFF_BRICKS : Blocks.STONE_BRICKS);
            } else if (street) {
               this.c.set(x, top, z, paving(x, z, Floor18City.paved(x, z)));
            } else {
               this.c.set(x, top, z, canal < 1.4 ? Blocks.CHISELED_TUFF_BRICKS : chance(x, 6, z) < 0.35 ? Blocks.PACKED_MUD : chance(x, 6, z) < 0.6 ? Blocks.TUFF : Blocks.MUD_BRICKS);
            }
            // stairs where the ground rises
            if (street && top >= 0) {
               this.c.set(x, top, z, Math.abs(x) >= 5 && z > 0 || Math.abs(x) >= 6 ? Blocks.POLISHED_DEEPSLATE.defaultBlockState() : top == 7 && z < -73 ? paving(x, z, -9).defaultBlockState()
                  : (chance(x, 8, z) < 0.5 ? Blocks.POLISHED_ANDESITE_STAIRS : Blocks.STONE_BRICK_STAIRS).defaultBlockState().setValue(StairBlock.FACING, z > 0 ? Direction.SOUTH : Direction.NORTH));
            }
            // under it: whole beneath the paving, hanging in ragged teeth, deeper toward the middle of the island
            double tooth = chance(Math.floorDiv(x, 2), 11, Math.floorDiv(z, 2)) * 0.7 + chance(x, 12, z) * 0.3;
            boolean cut = canal < 1.3 || street && rim < 1.2;
            int deep = cut ? 6 : rim < 2 ? 2 + (int)(2 * tooth) : tooth > 0.62 ? 3 + (int)((tooth - 0.62) * 9 + 2 * chance(Math.floorDiv(x, 5), 13, Math.floorDiv(z, 5))) : 2;
            int from = top - 1, to = Math.min(top - 1, -deep);
            for (int y = from; y >= to; y--) {
               boolean quay = canal < 1.3;
               this.c.set(x, y, z, quay ? y > -5 ? chance(x, y, z) < 0.1 ? Blocks.CHISELED_TUFF_BRICKS : Blocks.TUFF_BRICKS : Blocks.TUFF : y >= -2 ? Blocks.PACKED_MUD : y >= -4 ? Blocks.TUFF : Blocks.DEEPSLATE);
            }
            if (canal < 1.0 && !street && Math.floorMod(x, 5) == 0) {
               this.c.set(x, 0, z, Blocks.TUFF_BRICK_WALL);
            }
         }
      }
      // cheeks of the steps
      for (int z = 58; z <= 62; z++) {
         for (int s = -1; s <= 1; s += 2) {
            for (int y = 0; y < z - 57; y++) {
               this.c.set(s * 6, y, z, Blocks.TUFF_BRICKS);
            }
            this.c.set(s * 6, z - 57, z, Blocks.POLISHED_TUFF_SLAB);
         }
      }
      for (int z = -66; z >= -86; z--) {
         int top = Math.min(8, -65 - z);
         for (int s = -1; s <= 1; s += 2) {
            for (int y = 0; y < top; y++) {
               this.c.put(s * 7, y, z, Blocks.TUFF_BRICKS);
            }
            if (z > -83) {
               this.c.set(s * 7, top, z, Math.floorMod(z, 4) == 0 ? Blocks.CHISELED_TUFF_BRICKS : Blocks.POLISHED_TUFF_SLAB);
            }
         }
      }
   }

   /** The last blocks of a street that ends in the sky: its kerb stones stand up. */
   private void ends() {
      for (int i = 0; i < 4; i++) {
         for (int s = -1; s <= 1; s += 2) {
            this.stone(-82 - i, 0, -8 + s * 5, i);
            this.stone(81 + i, 0, -22 + s * 5, i);
            this.stone(s * 6, 8, -83 - i, i);
         }
      }
   }

   private void stone(int x, int y, int z, int i) {
      if (!this.c.empty(x, y - 1, z)) {
         this.c.set(x, y, z, i % 2 == 0 ? Blocks.POLISHED_DEEPSLATE : Blocks.POLISHED_DEEPSLATE_WALL);
         if (i == 3) {
            this.c.set(x, y + 1, z, Blocks.POLISHED_DEEPSLATE_SLAB);
         }
      }
   }

   private void bridges() {
      for (int x = -34; x <= 54; x++) {
         for (int z = -8; z <= 34; z++) {
            double canal = Floor18City.canal(x, z);
            if (canal > 0 || !this.city.street(x, z)) {
               continue;
            }
            boolean rail = !this.city.street(x - 1, z) || !this.city.street(x + 1, z);
            double q = Math.min(1, -canal / 4.2);
            this.c.set(x, -1, z, rail ? Blocks.CHISELED_TUFF_BRICKS : paving(x, z, -9));
            if (canal < -1.4 && !rail) {
               this.c.set(x, 0, z, chance(x, 3, z) < 0.5 ? Blocks.POLISHED_ANDESITE_SLAB : Blocks.STONE_BRICK_SLAB);
            }
            // the arch: thin at its crown, thick at the quays
            int thick = 1 + (int)Math.round(5 * Math.pow(1 - q, 1.7));
            for (int y = -2; y >= -1 - thick; y--) {
               this.c.set(x, y, z, Blocks.TUFF_BRICKS);
            }
            if (rail) {
               this.c.set(x, 0, z, Blocks.TUFF_BRICKS);
               this.c.set(x, 1, z, Math.floorMod(z, 4) == 0 ? Blocks.CHISELED_TUFF_BRICKS : Blocks.TUFF_BRICK_WALL);
               if (Math.floorMod(z, 4) == 0) {
                  this.c.set(x, 2, z, Blocks.POLISHED_TUFF_SLAB);
               }
            }
         }
      }
   }

   // ---------------------------------------------------------------- houses

   private Direction wind(int side) {
      int f = this.h.face;
      return FACE[side == OUT ? f : side == IN ? (f + 2) % 4 : side == RIGHT ? (f + 3) % 4 : (f + 1) % 4];
   }

   private void p(int u, int y, int v, BlockState state) {
      int x = this.h.wx(u, v), z = this.h.wz(u, v);
      if (!this.up) {
         y = MIRROR - y;
         if (state.hasProperty(StairBlock.HALF)) {
            state = state.setValue(StairBlock.HALF, state.getValue(StairBlock.HALF) == Half.TOP ? Half.BOTTOM : Half.TOP);
         }
         if (state.hasProperty(SlabBlock.TYPE) && state.getValue(SlabBlock.TYPE) != SlabType.DOUBLE) {
            state = state.setValue(SlabBlock.TYPE, state.getValue(SlabBlock.TYPE) == SlabType.TOP ? SlabType.BOTTOM : SlabType.TOP);
         }
      }
      // what stands out over a neighbour gives way to them
      House there = this.city.house(x, z);
      if (there != null && there != this.h && !this.c.empty(x, y, z)) {
         return;
      }
      this.c.set(x, y, z, state);
   }

   private void p(int u, int y, int v, Block block) {
      this.p(u, y, v, block.defaultBlockState());
   }

   private void gone(int u, int y, int v) {
      this.c.air(this.h.wx(u, v), this.up ? y : MIRROR - y, this.h.wz(u, v));
   }

   private BlockState stair(Block block, int tall, boolean upsideDown) {
      return block.defaultBlockState().setValue(StairBlock.FACING, this.wind(tall)).setValue(StairBlock.HALF, upsideDown ? Half.TOP : Half.BOTTOM);
   }

   private static BlockState slab(Block block, boolean high) {
      return block.defaultBlockState().setValue(SlabBlock.TYPE, high ? SlabType.TOP : SlabType.BOTTOM);
   }

   private BlockState beam(boolean along) {
      Direction.Axis axis = along ? this.wind(RIGHT).getAxis() : this.wind(OUT).getAxis();
      return Blocks.STRIPPED_DARK_OAK_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, axis);
   }

   /** What stands to one side of the house at this depth: how high it hides the wall there. */
   private int hidden(int side, int v) {
      House n = this.city.house(this.h.wx(side < 0 ? -1 : this.h.wide, v), this.h.wz(side < 0 ? -1 : this.h.wide, v));
      return n == null ? 0 : n.high();
   }

   private void house() {
      House h = this.h;
      int high = h.high(), wide = h.wide, jet = h.jetty ? 1 : 0;
      Block wall = WALLS[h.wall];
      boolean[] window = new boolean[wide];
      for (int u : h.windows()) {
         window[u] = true;
      }
      int door = h.door(), mid = wide / 2;
      int first = this.up ? 0 : 0;
      for (int y = first; y < high; y++) {
         int storey = y / 4, row = y % 4, v = storey > 0 ? -jet : 0;
         for (int u = 0; u < wide; u++) {
            boolean corner = u == 0 || u == wide - 1;
            if (storey == 0 && h.gate && Math.abs(u - mid) <= 1) {
               if (row == 3 && u != mid) {
                  this.p(u, y, v, this.stair(Blocks.TUFF_BRICK_STAIRS, u < mid ? LEFT : RIGHT, true));
               }
               continue;
            }
            if (storey == 0 && u == door && row < 2) {
               this.p(u, y, 1, Blocks.DARK_OAK_PLANKS);
               continue;
            }
            if (storey == 0 && h.shop && !corner && Math.abs(u - door) > 1) {
               this.p(u, y, v, row == 1 || row == 2 ? Blocks.GRAY_STAINED_GLASS_PANE : Blocks.DARK_OAK_PLANKS);
               continue;
            }
            if (window[u] && (row == 1 || row == 2) && u != door || window[u] && (row == 1 || row == 2) && storey > 0) {
               this.p(u, y, v, Blocks.GRAY_STAINED_GLASS_PANE);
               continue;
            }
            BlockState state;
            if (y == 0) {
               state = Blocks.TUFF_BRICKS.defaultBlockState();
            } else if (h.timber) {
               state = row == 3 ? this.beam(true) : corner || wide > 5 && u == mid && !window[u] ? Blocks.STRIPPED_DARK_OAK_LOG.defaultBlockState() : wall.defaultBlockState();
            } else {
               state = corner ? (y % 2 == 0 ? Blocks.TUFF_BRICKS : Blocks.POLISHED_TUFF).defaultBlockState() : row == 3 && storey == 0 ? Blocks.TUFF_BRICKS.defaultBlockState() : wall.defaultBlockState();
            }
            this.p(u, y, v, state);
         }
         // the two sides, as far as a neighbour does not hide them
         for (int s = -1; s <= 1; s += 2) {
            int u = s < 0 ? 0 : wide - 1;
            for (int k = 1 - (storey > 0 ? jet : 0); k < h.deep; k++) {
               if (k <= 0 || y >= this.hidden(s, k) || k == 1 && this.up) {
                  if (storey > 0 && k == 2 && (row == 1 || row == 2) && this.hidden(s, k) == 0) {
                     // a side that stands free has its windows too
                     this.p(u, y, k, Blocks.GRAY_STAINED_GLASS_PANE);
                     for (int o = -1; o <= 1; o += 2) {
                        this.p(u + s, y, k + o, Blocks.DARK_OAK_TRAPDOOR.defaultBlockState().setValue(TrapDoorBlock.FACING, this.wind(s < 0 ? LEFT : RIGHT)).setValue(TrapDoorBlock.OPEN, true)
                           .setValue(TrapDoorBlock.HALF, row == 1 ? Half.BOTTOM : Half.TOP));
                     }
                     if (row == 1) {
                        this.p(u + s, y - 1, k, slab(Blocks.POLISHED_TUFF_SLAB, true));
                     }
                     continue;
                  }
                  this.p(u, y, k, y == 0 ? Blocks.TUFF_BRICKS.defaultBlockState() : k == h.deep - 1 ? (h.timber ? Blocks.STRIPPED_DARK_OAK_LOG : Blocks.TUFF_BRICKS).defaultBlockState()
                     : h.timber && row == 3 ? this.beam(false) : wall.defaultBlockState());
               }
            }
         }
      }
      // sills, shutters
      for (int storey = 0; storey < h.storeys; storey++) {
         int v = storey > 0 ? -jet : 0, y = storey * 4;
         for (int u : h.windows()) {
            if (storey == 0 && (h.gate || h.shop || u == door)) {
               continue;
            }
            if (storey > 0 || !h.gate) {
               this.p(u, y, v - 1, slab(Blocks.POLISHED_TUFF_SLAB, true));
            }
            if (h.oriel && storey > 0 && this.oriel(u)) {
               continue;
            }
            for (int s = -1; s <= 1; s += 2) {
               for (int r = 1; r <= 2; r++) {
                  if (u + s != door || storey > 0) {
                     this.p(u + s, y + r, v - 1, Blocks.DARK_OAK_TRAPDOOR.defaultBlockState().setValue(TrapDoorBlock.FACING, this.wind(OUT)).setValue(TrapDoorBlock.OPEN, true)
                        .setValue(TrapDoorBlock.HALF, r == 1 ? Half.BOTTOM : Half.TOP));
                  }
               }
            }
         }
      }
      if (h.jetty) {
         for (int u = 0; u < wide; u++) {
            this.p(u, 3, -1, u % 2 == 0 ? this.stair(Blocks.DARK_OAK_STAIRS, IN, true) : slab(Blocks.DARK_OAK_SLAB, true));
            this.p(u, 4, -1, this.beam(true));
         }
      }
      if (h.oriel) {
         this.oriel();
      }
      switch (h.kind) {
         case House.EAVES -> this.eaves(jet);
         case House.MANSARD -> this.mansard(jet);
         default -> this.gable(jet, h.kind == House.STEPS);
      }
      this.chimney();
   }

   private int orielAt() {
      return this.h.wide == 9 ? 4 : this.h.chance(3) < 0.5 ? 5 : 1;
   }

   private boolean oriel(int u) {
      return Math.abs(u - this.orielAt()) <= 1;
   }

   /** A bay that stands out over the street on the first floor, with a roof of its own. */
   private void oriel() {
      int m = this.orielAt();
      Block tile = TILE_STAIRS[this.h.tile];
      for (int u = m - 1; u <= m + 1; u++) {
         this.p(u, 3, -1, this.stair(Blocks.DARK_OAK_STAIRS, IN, true));
         this.p(u, 4, -1, Blocks.STRIPPED_DARK_OAK_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, this.wind(RIGHT).getAxis()));
         for (int y = 5; y <= 6; y++) {
            this.p(u, y, -1, u == m ? Blocks.GRAY_STAINED_GLASS_PANE.defaultBlockState() : Blocks.STRIPPED_DARK_OAK_LOG.defaultBlockState());
         }
         this.p(u, 7, -1, u == m ? this.stair(tile, IN, false) : this.stair(tile, u < m ? RIGHT : LEFT, false));
      }
   }

   private void eaves(int jet) {
      House h = this.h;
      int high = h.high(), v0 = -1 - jet, v1 = h.deep;
      BlockState front = this.stair(TILE_STAIRS[h.tile], IN, false), back = this.stair(TILE_STAIRS[h.tile], OUT, false);
      for (int u = 0; u < h.wide; u++) {
         boolean end = u == 0 || u == h.wide - 1;
         for (int i = 0; v0 + i <= v1 - i; i++) {
            int y = high - 1 + i;
            if (v0 + i == v1 - i) {
               this.p(u, y, v0 + i, TILES[h.tile]);
               this.p(u, y + 1, v0 + i, slab(TILE_SLABS[h.tile], false));
            } else {
               this.p(u, y, v0 + i, end ? this.stair(Blocks.DARK_OAK_STAIRS, IN, false) : front);
               this.p(u, y, v1 - i, end ? this.stair(Blocks.DARK_OAK_STAIRS, OUT, false) : back);
               if (v0 + i == v1 - i - 1 && end) {
                  this.p(u, y + 1, v0 + i, slab(TILE_SLABS[h.tile], false));
               }
            }
            if (end && i > 0) {
               for (int k = high; k < y; k++) {
                  this.p(u, k, v0 + i, WALLS[h.wall]);
                  this.p(u, k, v1 - i, WALLS[h.wall]);
               }
            }
         }
      }
      if (h.chance(12) < 0.7) {
         // a window in the roof
         int m = h.wide / 2, v = -jet;
         for (int s = -1; s <= 1; s += 2) {
            this.p(m + s, high, v, Blocks.STRIPPED_DARK_OAK_LOG);
            this.p(m + s, high + 1, v, Blocks.STRIPPED_DARK_OAK_LOG);
            this.p(m + s, high + 1, v + 1, WALLS[h.wall]);
            for (int k = v - 1; k <= v + 1; k++) {
               this.p(m + s, high + 2, k, this.stair(TILE_STAIRS[h.tile], s < 0 ? RIGHT : LEFT, false));
            }
         }
         for (int k = v - 1; k <= v + 1; k++) {
            this.p(m, high + 2, k, TILES[h.tile]);
            this.p(m, high + 3, k, slab(TILE_SLABS[h.tile], false));
         }
         this.p(m, high, v, Blocks.GRAY_STAINED_GLASS_PANE);
         this.p(m, high + 1, v, Blocks.GRAY_STAINED_GLASS_PANE);
      }
   }

   /** How high the slope stands over the eaves, column by column from the edge. */
   static int[] slope(int wide) {
      return wide == 5 ? new int[] {1, 3, 5} : wide == 7 ? new int[] {1, 3, 5, 7} : new int[] {1, 3, 4, 5, 6};
   }

   private void gable(int jet, boolean steps) {
      House h = this.h;
      int high = h.high(), mid = h.wide / 2;
      int[] slope = slope(h.wide);
      for (int u = 0; u < h.wide; u++) {
         int i = Math.min(u, h.wide - 1 - u), top = slope[i], from = i == 0 ? 0 : slope[i - 1] + 1;
         for (int v = steps ? 1 - jet : -1 - jet; v <= h.deep; v++) {
            boolean verge = v == -1 - jet || v == h.deep;
            Block full = verge ? Blocks.DARK_OAK_PLANKS : TILES[h.tile], stairs = verge ? Blocks.DARK_OAK_STAIRS : TILE_STAIRS[h.tile], slab = verge ? Blocks.DARK_OAK_SLAB : TILE_SLABS[h.tile];
            for (int y = from; y < top; y++) {
               this.p(u, high + y, v, full);
            }
            this.p(u, high + top, v, u == mid ? slab(slab, false) : this.stair(stairs, u < mid ? RIGHT : LEFT, false));
         }
         int wall = steps ? top + 1 : from - 1;
         for (int y = 0; y <= wall; y++) {
            boolean pane = u == mid && h.wide > 5 && (y == 1 || y == 2);
            this.p(u, high + y, -jet, pane ? Blocks.GRAY_STAINED_GLASS_PANE.defaultBlockState() : steps && (y == wall || u == 0 || u == h.wide - 1) ? Blocks.POLISHED_TUFF.defaultBlockState()
               : h.timber && (u == mid || y == 3) ? (y == 3 ? this.beam(true) : Blocks.STRIPPED_DARK_OAK_LOG.defaultBlockState()) : WALLS[h.wall].defaultBlockState());
         }
         if (steps) {
            this.p(u, high + top + 2, -jet, u == mid ? Blocks.TUFF_BRICK_WALL.defaultBlockState() : slab(Blocks.POLISHED_TUFF_SLAB, false));
         }
      }
   }

   private void mansard(int jet) {
      House h = this.h;
      int high = h.high();
      for (int u = 0; u < h.wide; u++) {
         boolean end = u == 0 || u == h.wide - 1, window = false;
         for (int w : h.windows()) {
            window |= w == u;
         }
         this.p(u, high - 1, -1 - jet, slab(Blocks.POLISHED_TUFF_SLAB, true));
         for (int v = -jet; v < h.deep; v++) {
            boolean front = v == -jet, back = v == h.deep - 1;
            if (front || back || end) {
               for (int y = 0; y < 3; y++) {
                  this.p(u, high + y, v, front && window && y < 2 ? Blocks.GRAY_STAINED_GLASS_PANE : TILES[h.tile]);
               }
            }
            this.p(u, high + 3, v, front ? this.stair(TILE_STAIRS[h.tile], IN, false) : back ? this.stair(TILE_STAIRS[h.tile], OUT, false) : u == 0 ? this.stair(TILE_STAIRS[h.tile], RIGHT, false)
               : end ? this.stair(TILE_STAIRS[h.tile], LEFT, false) : slab(TILE_SLABS[h.tile], true));
         }
         if (window) {
            // each roof window under a little hood
            this.p(u, high + 2, -1 - jet, this.stair(TILE_STAIRS[h.tile], IN, false));
            this.p(u, high, -1 - jet, slab(Blocks.POLISHED_TUFF_SLAB, false));
         }
      }
   }

   private void chimney() {
      House h = this.h;
      int x = (int)Math.round(h.cx), z = (int)Math.round(h.cz), top = (int)Math.floor(h.cy) - 1;
      for (int y = top; y >= h.high(); y--) {
         int at = this.up ? y : MIRROR - y;
         if (!this.c.empty(x, at, z)) {
            break;
         }
         this.c.set(x, at, z, y == top ? Blocks.BRICK_WALL : Blocks.BRICKS);
      }
   }

   // ---------------------------------------------------------------- overhead

   private void hanging() {
      this.up = false;
      for (int x = -92; x <= 92; x++) {
         for (int z = -74; z <= HANGS_TO; z++) {
            if (!this.city.ground(x, z) || Floor18City.canal(x, z) <= 0 && !this.city.street(x, z)) {
               continue;
            }
            boolean street = this.city.street(x, z);
            this.c.set(x, MIRROR + 1, z, street ? this.city.court(x, z) ? Blocks.STONE_BRICKS : paving(x, z, Floor18City.paved(x, z)) : chance(x, 6, z) < 0.5 ? Blocks.TUFF : Blocks.MUD_BRICKS);
         }
      }
      for (House house : this.city.houses) {
         if (hangs(house)) {
            this.h = house;
            this.house();
         }
      }
      this.up = true;
   }

   static boolean hangs(House h) {
      return h.z <= HANGS_TO - 4 && h.z >= -72 && h.wz(h.wide - 1, h.deep) <= HANGS_TO && h.wz(0, h.deep) <= HANGS_TO;
   }

   /** The Lantern Tower: from the hanging square down to a point, over the thing under the cloth. */
   private void tower() {
      int cz = Floor18City.SQUARE_Z;
      for (int y = 27; y <= 62; y++) {
         double r = y >= 58 ? 6.4 + (y - 58) * 0.4 : y >= 38 ? 4.3 + (y - 38) * 0.08 : y >= 36 ? 5.6 : y >= 31 ? 3.2 : 4.6 * (y - 26.4) / 4.6;
         for (int x = -9; x <= 9; x++) {
            for (int z = -9; z <= 9; z++) {
               double d = Math.hypot(x, z), a = Math.toDegrees(Math.atan2(z, x));
               if (d > r) {
                  continue;
               }
               boolean rim = d > r - 1.25;
               boolean rib = Math.abs(Math.IEEEremainder(a, 45)) * d * Math.PI / 180 < 0.75;
               if (y >= 31 && y < 36) {
                  if (rim && rib) {
                     this.c.set(x, y, cz + z, Blocks.POLISHED_BLACKSTONE);
                  } else if (rim && (y == 31 || y == 35)) {
                     this.c.set(x, y, cz + z, Blocks.WAXED_CUT_COPPER);
                  }
               } else if (y == 36 || y == 37) {
                  this.c.set(x, y, cz + z, y == 36 ? rim ? Blocks.WAXED_CUT_COPPER : Blocks.POLISHED_BLACKSTONE : Blocks.POLISHED_BLACKSTONE);
               } else if (rim || y == 30) {
                  int row = Math.floorMod(y, 7);
                  boolean pane = y > 40 && y < 57 && !rib && (row == 2 || row == 3 || row == 4) && Math.abs(Math.IEEEremainder(a - 22.5, 45)) * d * Math.PI / 180 < 0.9;
                  this.c.set(x, y, cz + z, y < 31 ? rib ? Blocks.WAXED_WEATHERED_CUT_COPPER : Blocks.DEEPSLATE_TILES : pane ? Blocks.GRAY_STAINED_GLASS_PANE : rib || row == 6 ? Blocks.WAXED_WEATHERED_CUT_COPPER
                     : Blocks.CYAN_TERRACOTTA);
               }
            }
         }
      }
   }

   // ---------------------------------------------------------------- the great things below

   /** What the dome stands on. */
   private void plinth() {
      int cz = Floor18City.SQUARE_Z;
      for (int x = -8; x <= 8; x++) {
         for (int z = -8; z <= 8; z++) {
            double d = Math.hypot(x, z);
            if (d > 7.7) {
               continue;
            }
            if (d > 6.2) {
               this.c.set(x, 0, cz + z, Blocks.POLISHED_BLACKSTONE);
               this.c.set(x, 1, cz + z, Math.floorMod((int)Math.round(Math.toDegrees(Math.atan2(z, x)) / 15), 3) == 0 ? Blocks.CHISELED_POLISHED_BLACKSTONE : Blocks.POLISHED_BLACKSTONE_BRICKS);
               this.c.set(x, 2, cz + z, Blocks.WAXED_CUT_COPPER);
            } else {
               this.c.set(x, 2, cz + z, Blocks.POLISHED_BLACKSTONE);
            }
            // the glass over it is drawn: this is what one meets
            int glass = (int)(3 + 13.5 * Math.sqrt(Math.max(0, 1 - d * d / 61)));
            int inner = d > 6.6 ? 3 : (int)(3 + 13.5 * Math.sqrt(Math.max(0, 1 - (d + 1.1) * (d + 1.1) / 61)));
            for (int y = Math.min(inner, glass); y <= glass; y++) {
               this.c.set(x, y, cz + z, Sculpt.WALL);
            }
         }
      }
   }

   private void court() {
      // the well
      for (int x = -2; x <= 2; x++) {
         for (int z = -2; z <= 2; z++) {
            double d = Math.hypot(x, z);
            if (d > 1.2 && d < 2.5) {
               this.c.set(-37 + x, 0, -13 + z, Blocks.TUFF_BRICKS);
               this.c.set(-37 + x, 1, -13 + z, Blocks.POLISHED_TUFF_SLAB);
            } else if (d <= 1.2) {
               for (int y = -9; y < 0; y++) {
                  this.c.air(-37 + x, y, -13 + z);
               }
               this.c.set(-37 + x, 0, -13 + z, Sculpt.WALL);
            }
         }
      }
      stall(-54, -12, 0);
      stall(-34, 5, 1);
      stall(62, -17, 1);
   }

   /** A market stall, big enough to stand on. */
   private void stall(int x, int z, int seed) {
      for (int i = -2; i <= 2; i++) {
         this.c.set(x + i, 0, z + 1, i % 2 == 0 ? Blocks.BARREL : Blocks.DARK_OAK_PLANKS);
         for (int k = -1; k <= 1; k++) {
            this.c.set(x + i, 2, z + k, slab(Math.floorMod(i, 2) == seed ? Blocks.DARK_OAK_SLAB : Blocks.SPRUCE_SLAB, true));
         }
      }
      for (int s = -2; s <= 2; s += 4) {
         for (int k = -1; k <= 1; k += 2) {
            for (int y = k == 1 ? 1 : 0; y < 2; y++) {
               this.c.set(x + s, y, z + k, Blocks.DARK_OAK_FENCE);
            }
         }
      }
   }

   /** The house by the fork has ledges one can leap up by, for the love of the view. */
   private void climb() {
      this.h = this.city.nearest(1, 40, true);
      this.up = true;
      int w = this.h.wide, out = this.h.jetty ? -2 : -1;
      this.p(0, 0, out - 1, Blocks.BARREL);
      this.p(1, 0, out - 1, Blocks.BARREL);
      this.p(1, 1, out - 1, Blocks.SPRUCE_SLAB);
      for (int u = 2; u < Math.min(w, 5); u++) {
         this.p(u, 3, out, slab(Blocks.DARK_OAK_SLAB, true));
      }
      for (int u = Math.max(0, w - 3); u < w; u++) {
         this.p(u, 5, out, slab(Blocks.DARK_OAK_SLAB, true));
      }
      this.p(0, 6, out, slab(Blocks.DARK_OAK_SLAB, true));
      this.p(1, 6, out, slab(Blocks.DARK_OAK_SLAB, true));
   }

   // ---------------------------------------------------------------- the window

   /** His room: all that he had of the city was the window in it. */
   private void window() {
      BlockState panel = Blocks.STRIPPED_DARK_OAK_LOG.defaultBlockState();
      for (int x = -13; x <= 13; x++) {
         for (int z = 63; z <= 86; z++) {
            boolean side = Math.abs(x) >= 12, south = z >= 85, north = z == 63 || z == 64;
            if (z == 63) {
               // the sill's outer lip and the front of the house, as thick as a wall ought to be
               for (int y = -3 - (int)(3 * chance(x, 1, z)); y <= 30; y++) {
                  boolean open = Math.abs(x) <= 8 && y >= 6 && y <= 25 && arch(x, y);
                  if (!open) {
                     boolean frame = Math.abs(x) <= 10 && y >= 5 && y <= 27;
                     this.c.set(x, y, z, frame ? Math.abs(x) == 10 || y == 27 ? Blocks.WAXED_CUT_COPPER : Blocks.POLISHED_BLACKSTONE : y == 5 || y == 28 ? Blocks.POLISHED_TUFF : Math.abs(x) == 13
                        ? y % 2 == 0 ? Blocks.TUFF_BRICKS : Blocks.POLISHED_TUFF : Blocks.CYAN_TERRACOTTA);
                  }
               }
               continue;
            }
            this.c.set(x, 5, z, Math.abs(x) <= 2 && z < 73 ? Blocks.RED_WOOL : side || south ? Blocks.TUFF_BRICKS : (Math.floorDiv(x + 1, 3) + Math.floorDiv(z, 6) & 1) == 0 ? Blocks.DARK_OAK_PLANKS : Blocks.SPRUCE_PLANKS);
            this.c.set(x, 4, z, Blocks.TUFF_BRICKS);
            if (side || south) {
               for (int y = 3; y > -3 - (int)(4 * chance(x, 2, z)); y--) {
                  this.c.set(x, y, z, y > 0 ? Blocks.TUFF_BRICKS : y > -2 ? Blocks.TUFF : Blocks.DEEPSLATE);
               }
            } else if (chance(Math.floorDiv(x, 2), 4, Math.floorDiv(z, 2)) > 0.5) {
               this.c.set(x, 3, z, Blocks.TUFF);
            }
            boolean beam = Math.floorMod(z, 5) == 4 || Math.floorMod(x, 6) == 0;
            this.c.set(x, 28, z, beam ? panel.setValue(RotatedPillarBlock.AXIS, Math.floorMod(z, 5) == 4 ? Direction.Axis.X : Direction.Axis.Z) : Blocks.DARK_OAK_PLANKS.defaultBlockState());
            if (Math.floorMod(z, 5) == 4 && !north) {
               this.c.set(x, 27, z, panel.setValue(RotatedPillarBlock.AXIS, Direction.Axis.X));
            }
            for (int y = 6; y < 28; y++) {
               if (north) {
                  if (!(Math.abs(x) <= 8 && y <= 25 && arch(x, y))) {
                     boolean frame = Math.abs(x) <= 10 && y <= 27;
                     this.c.set(x, y, z, frame ? Math.abs(x) == 10 ? Blocks.WAXED_CUT_COPPER : Blocks.POLISHED_BLACKSTONE : y < 9 ? Blocks.DARK_OAK_PLANKS : Blocks.BLUE_TERRACOTTA);
                  }
               } else if (Math.abs(x) == 12 && !south || z == 85 && Math.abs(x) < 13) {
                  boolean post = Math.abs(x) == 12 ? Math.floorMod(z, 5) == 4 : Math.floorMod(x, 6) == 0;
                  this.c.set(x, y, z, post ? panel : y < 9 ? Blocks.DARK_OAK_PLANKS.defaultBlockState() : y == 9 || y == 26 ? Blocks.WAXED_EXPOSED_CUT_COPPER.defaultBlockState()
                     : (y + x + z & 3) == 0 ? Blocks.GRAY_TERRACOTTA.defaultBlockState() : Blocks.BLUE_TERRACOTTA.defaultBlockState());
               } else if (Math.abs(x) == 13 || z == 86) {
                  boolean corner = Math.abs(x) == 13 && (z == 86 || z == 64);
                  this.c.set(x, y, z, corner ? Blocks.TUFF_BRICKS : y == 6 || y == 17 ? Blocks.TUFF_BRICKS : Blocks.CYAN_TERRACOTTA);
               }
            }
         }
      }
      // its roof, steep, the gable to the city
      for (int z = 62; z <= 87; z++) {
         for (int x = -14; x <= 14; x++) {
            int i = 14 - Math.abs(x), y = 28 + i;
            Direction rise = x < 0 ? Direction.EAST : Direction.WEST;
            boolean verge = z == 62 || z == 87;
            if (x == 0) {
               this.c.set(x, y, z, verge ? Blocks.DARK_OAK_PLANKS : Blocks.DEEPSLATE_TILES);
               this.c.set(x, y + 1, z, Blocks.DEEPSLATE_TILE_SLAB);
            } else {
               this.c.set(x, y, z, (verge ? Blocks.DARK_OAK_STAIRS : Blocks.DEEPSLATE_TILE_STAIRS).defaultBlockState().setValue(StairBlock.FACING, rise));
            }
            if (z == 63 || z == 86) {
               for (int k = 29; k < y; k++) {
                  double round = Math.hypot(x, k - 34);
                  this.c.set(x, k, z, round < 2.2 ? Blocks.GRAY_STAINED_GLASS : round < 3.3 ? Blocks.WAXED_CUT_COPPER : (x & 3) == 0 ? Blocks.STRIPPED_DARK_OAK_LOG : Blocks.CYAN_TERRACOTTA);
               }
            }
         }
      }
      // two hollows worn into the sill by a pair of elbows
      for (int x = -8; x <= 8; x++) {
         this.c.set(x, 5, 63, Blocks.POLISHED_BLACKSTONE);
         if (Math.abs(x) <= 5) {
            this.c.set(x, 5, 63, Blocks.POLISHED_BLACKSTONE_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.SOUTH));
         }
      }
   }

   /** The top of the opening is a low arch. */
   private static boolean arch(int x, int y) {
      return y <= 25 - (int)Math.round(5 * Math.pow(Math.abs(x) / 8.5, 3));
   }

   // ---------------------------------------------------------------- light nobody sees the source of

   private void lights() {
      for (int x = -91; x <= 91; x++) {
         for (int z = -88; z <= 62; z++) {
            if (Math.floorMod(x, 6) == 0 && Math.floorMod(z, 6) == 0 && this.city.ground(x, z)) {
               boolean street = this.city.street(x, z);
               this.light(x, Floor18City.level(x, z) + 4, z, street ? 14 : 10);
               if (z >= -74 && z <= HANGS_TO && street) {
                  this.light(x, 57, z, 13);
               }
            }
         }
      }
      for (House h : this.city.houses) {
         this.light(h.wx(h.wide / 2, -2), h.high() + 1, h.wz(h.wide / 2, -2), 13);
         this.light(h.wx(h.wide / 2, 2), (int)h.top() + 2, h.wz(h.wide / 2, 2), 12);
         if (hangs(h)) {
            this.light(h.wx(h.wide / 2, 2), MIRROR - (int)h.top() - 2, h.wz(h.wide / 2, 2), 12);
            this.light(h.wx(h.wide / 2, -2), MIRROR - h.high() - 1, h.wz(h.wide / 2, -2), 12);
         }
      }
      for (double[] lamp : Floor18Shapes.lamps()) {
         this.light((int)Math.round(lamp[0]), (int)lamp[1] + 5, (int)Math.round(lamp[2]), 15);
      }
      for (int i = 0; i < 8; i++) {
         double a = Math.PI * 2 * i / 8;
         this.light((int)Math.round(Math.cos(a) * 9), 5, Floor18City.SQUARE_Z + (int)Math.round(Math.sin(a) * 9), 12);
         this.light((int)Math.round(Math.cos(a) * 9), 14, Floor18City.SQUARE_Z + (int)Math.round(Math.sin(a) * 9), 10);
         this.light((int)Math.round(Math.cos(a) * 8), 40, Floor18City.SQUARE_Z + (int)Math.round(Math.sin(a) * 8), 10);
      }
      this.light(0, 9, Floor18City.SQUARE_Z, 11);
      for (int z = 66; z <= 82; z += 8) {
         for (int x = -8; x <= 8; x += 8) {
            this.light(x, 13, z, z == 66 ? 13 : 11);
            this.light(x, 22, z, 10);
         }
      }
      for (int x = -8; x <= 8; x += 8) {
         this.light(x, 12, 61, 10);
         this.light(x, 24, 61, 9);
      }
   }

   private void light(int x, int y, int z, int level) {
      if (this.c.empty(x, y, z)) {
         this.c.set(x, y, z, Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL, level));
      }
   }
}
