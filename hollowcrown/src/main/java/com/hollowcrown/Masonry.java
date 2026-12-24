package com.hollowcrown;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;

/**
 * The castle's masonry kit: what every outer wall is composed from. How to use it, with worked samples of a tower and a
 * wing: docs/overhaul/ext-keep.md.
 *
 * A wall is seen from outside as a drawing. A {@link Spot} is one block of it: `u` blocks along, `h` blocks up, `out`
 * blocks out from the wall's face (0 the face itself, 1 to 3 standing out of it, below 0 inside the wall). Each piece
 * below answers for one spot: a block; AIR where it cuts into the face; or null where it has nothing to say. A wall asks
 * its pieces in order of importance and takes the first answer ({@link #first}), then falls back on {@link #body}.
 *
 * Only the face (`out` 0) may be cut, never the layer behind it: that one is the room's own wall and holds the glass.
 */
final class Masonry {
   private Masonry() {
   }

   static final BlockState AIR = Blocks.AIR.defaultBlockState();

   // ---- stones ----

   /** One stone in every shape the kit cuts it to. */
   record Stone(BlockState full, BlockState stair, BlockState slab, BlockState wall) {
      static Stone of(Block full, Block stair, Block slab, Block wall) {
         return new Stone(full.defaultBlockState(), stair.defaultBlockState(), slab.defaultBlockState(), wall.defaultBlockState());
      }

      BlockState slabTop() {
         return this.slab.setValue(SlabBlock.TYPE, SlabType.TOP);
      }

      /** A step that rises towards `up`: a weathered slope. */
      BlockState slope(Direction up) {
         return this.stair.setValue(StairBlock.FACING, up);
      }

      /** The same turned over: a corbel whose top reaches out from the side it is fixed to. */
      BlockState corbel(Direction fixed) {
         return this.stair.setValue(StairBlock.FACING, fixed).setValue(StairBlock.HALF, Half.TOP);
      }
   }

   static final Stone DEEP = Stone.of(Blocks.DEEPSLATE_BRICKS, Blocks.DEEPSLATE_BRICK_STAIRS, Blocks.DEEPSLATE_BRICK_SLAB, Blocks.DEEPSLATE_BRICK_WALL);
   static final Stone SMOOTH = Stone.of(Blocks.POLISHED_DEEPSLATE, Blocks.POLISHED_DEEPSLATE_STAIRS, Blocks.POLISHED_DEEPSLATE_SLAB, Blocks.POLISHED_DEEPSLATE_WALL);
   static final Stone TILES = Stone.of(Blocks.DEEPSLATE_TILES, Blocks.DEEPSLATE_TILE_STAIRS, Blocks.DEEPSLATE_TILE_SLAB, Blocks.DEEPSLATE_TILE_WALL);
   static final Stone GREY = Stone.of(Blocks.STONE_BRICKS, Blocks.STONE_BRICK_STAIRS, Blocks.STONE_BRICK_SLAB, Blocks.STONE_BRICK_WALL);
   static final Stone WEATHERED = Stone.of(Blocks.TUFF_BRICKS, Blocks.TUFF_BRICK_STAIRS, Blocks.TUFF_BRICK_SLAB, Blocks.TUFF_BRICK_WALL);
   static final Stone FINE = Stone.of(Blocks.POLISHED_TUFF, Blocks.POLISHED_TUFF_STAIRS, Blocks.POLISHED_TUFF_SLAB, Blocks.POLISHED_TUFF_WALL);
   static final Stone BLACK = Stone.of(Blocks.POLISHED_BLACKSTONE_BRICKS, Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS, Blocks.POLISHED_BLACKSTONE_BRICK_SLAB, Blocks.POLISHED_BLACKSTONE_BRICK_WALL);

   private static final BlockState CRACKED = Blocks.CRACKED_DEEPSLATE_BRICKS.defaultBlockState(), CRACKED_TILES = Blocks.CRACKED_DEEPSLATE_TILES.defaultBlockState();
   private static final BlockState BLACK_CRACKED = Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS.defaultBlockState(), CARVED = Blocks.CHISELED_DEEPSLATE.defaultBlockState();
   private static final BlockState CARVED_PALE = Blocks.CHISELED_TUFF_BRICKS.defaultBlockState(), PILLAR = Blocks.POLISHED_BASALT.defaultBlockState();
   private static final BlockState AMETHYST = Blocks.AMETHYST_BLOCK.defaultBlockState();

   /**
    * A building's manner, one family throughout: `frame` surrounds windows and panels, `band` runs in courses and
    * cornices, `shaft` stands in slim columns, `high` is the wall's stone near the roof, `tip` ends its pinnacles.
    */
   record Style(Stone frame, Stone band, Stone shaft, Stone high, BlockState carved, BlockState tip) {
      /** The same manner with dark frames: for blind panels and arcades, so that windows stay the brightest thing on the wall. */
      Style quiet() {
         return new Style(SMOOTH, this.band, this.shaft, this.high, this.carved, this.tip);
      }
   }

   /** The keep: grey stone frames, pale tuff bands, amethyst tips. The richest. */
   static final Style KEEP = new Style(GREY, FINE, FINE, WEATHERED, CARVED_PALE, AMETHYST);
   /** The great towers: as the keep, tipped in stone. */
   static final Style TOWER = new Style(GREY, FINE, GREY, WEATHERED, CARVED_PALE, FINE.wall);
   /** The chapel: the palest frames. */
   static final Style CHAPEL = new Style(WEATHERED, FINE, FINE, WEATHERED, CARVED_PALE, AMETHYST);
   /** The gatehouse: dark, heavy frames, grey bands. */
   static final Style FORT = new Style(SMOOTH, GREY, SMOOTH, GREY, CARVED, SMOOTH.wall);
   /** The wings: grey frames, dark shafts. */
   static final Style WING = new Style(GREY, WEATHERED, SMOOTH, WEATHERED, CARVED, GREY.wall);
   /** Rear blocks, south range, small turrets: dark frames only. */
   static final Style PLAIN = new Style(SMOOTH, WEATHERED, SMOOTH, DEEP, CARVED, SMOOTH.wall);

   // ---- where a block stands on a wall ----

   /** One block of a wall as seen from outside; `in` points into the wall, `right` the way `u` grows, `flat` false on slanting and round walls. */
   record Spot(int u, int h, int out, Direction in, Direction right, boolean flat) {
      Spot at(int height) {
         return new Spot(this.u, height, this.out, this.in, this.right, this.flat);
      }

      /** The same spot counted from another middle. */
      Spot from(int middle) {
         return new Spot(this.u - middle, this.h, this.out, this.in, this.right, this.flat);
      }

      int side() {
         return Math.abs(this.u);
      }

      /** The way along the wall towards u = 0 side: `right` when `plus`. */
      Direction along(boolean plus) {
         return plus ? this.right : this.right.getOpposite();
      }
   }

   /** A spot on a straight wall that faces away from `in`; u is the caller's own count, growing east or south. */
   static Spot straight(int u, int h, int out, Direction in) {
      return new Spot(u, h, out, in, in.getAxis() == Direction.Axis.Z ? Direction.EAST : Direction.SOUTH, true);
   }

   /** A spot on an eight-sided wall `r` from its centre (measured as Citadel.rho does); u is 0 in the middle of each side. */
   static Spot eight(int dx, int dz, int h, double r) {
      int ax = Math.abs(dx), az = Math.abs(dz);
      boolean slant = ax + az > 1.4143 * Math.max(ax, az);
      int out = (int) Math.ceil(Citadel.rho(dx, dz) - r);
      Direction in = inward(dx, dz);
      if (slant) {
         return new Spot((ax - az) / 2, h, out, in, Direction.EAST, false);
      }
      return new Spot(in.getAxis() == Direction.Axis.X ? dz : dx, h, out, in, in.getAxis() == Direction.Axis.X ? Direction.SOUTH : Direction.EAST, true);
   }

   /** A spot on a round wall, cut into `sides` equal fields: u is 0 in the middle of each field, and the first middle lies due east. */
   static Spot round(int dx, int dz, int h, double r, int sides) {
      double d = Math.hypot(dx, dz), a = Math.atan2(dz, dx) / (Math.PI * 2) * sides, off = a - Math.round(a);
      return new Spot((int) Math.round(off * Math.PI * 2 * (r + 0.5) / sides), h, (int) Math.ceil(d - r), inward(dx, dz), Direction.EAST, false);
   }

   private static Direction inward(int dx, int dz) {
      return Math.abs(dx) > Math.abs(dz) ? (dx > 0 ? Direction.WEST : Direction.EAST) : dz > 0 ? Direction.NORTH : Direction.SOUTH;
   }

   /** The first piece that has something to say. */
   static BlockState first(BlockState... pieces) {
      for (BlockState piece : pieces) {
         if (piece != null) {
            return piece;
         }
      }
      return null;
   }

   // ---- the wall itself ----

   /**
    * The wall's plain stone, zone by zone: black foundation, deepslate bricks with a tiled course every sixth, and the
    * style's lighter stone near `top`. Zones join in teeth two blocks wide; cracked stone lies in patches along the
    * courses, never as single specks. `h` counts from the building's foot.
    */
   static BlockState body(Style style, int x, int y, int z, int h, int top) {
      int tooth = (Math.floorDiv(x + z, 2) + Math.floorDiv(x - z, 2) & 1) == 0 ? 0 : 2, up = h + (Math.floorMod(y, 2) == 0 ? tooth : 0);
      double worn = Terrain.noise(x / 5.0 + z / 5.0, y / 2.2, 433) + 0.35 * Terrain.noise(x / 17.0, z / 17.0 + y / 19.0, 434);
      if (up < 6) {
         return worn > 0.5 ? BLACK_CRACKED : BLACK.full;
      }
      if (up >= top - 7) {
         return style.high.full;
      }
      if (worn > 0.52) {
         return CRACKED;
      }
      return Math.floorMod(h, 6) == 0 ? TILES.full : DEEP.full;
   }

   /** Alternating long and short corner stones, `edge` being the last block before the corner. */
   static BlockState corner(Spot s, int edge, Stone stone) {
      int back = edge - s.side();
      return s.out == 0 && back >= 0 && back <= (Math.floorMod(s.h, 4) < 2 ? 1 : 0) ? stone.full : null;
   }

   /** A heavy sloped foot: `high` courses of black stone standing out, two blocks out below and one above, each with a weathered top. */
   static BlockState plinth(Spot s, int high, int reach) {
      int tall = high - (s.out - 1) * 3;
      if (s.out < 1 || s.out > reach || s.h < 0 || s.h > tall) {
         return null;
      }
      return s.h < tall ? BLACK.full : lean(s, SMOOTH);
   }

   // ---- openings ----

   /** An opening in a wall: its first column, its width, its lowest and highest rows. */
   record Bay(int from, int width, int sill, int head) {
      /** Columns in from the nearer jamb: 0 beside it, below 0 outside the opening. */
      int in(int u) {
         return Math.min(u - this.from, this.from + this.width - 1 - u);
      }

      /** Columns off the middle one, or the middle pair. */
      int off(int u) {
         return (this.width - 1) / 2 - this.in(u);
      }

      boolean holds(Spot s) {
         return this.in(s.u) >= 0 && s.h >= this.sill && s.h <= this.head;
      }

      boolean left(int u) {
         return u - this.from < this.from + this.width - 1 - u;
      }
   }

   /** The stone that fills an opening's top corners into a pointed arch, or null in the clear; `steep` rows of rise for each column in. */
   static BlockState point(Spot s, Bay b, Stone stone, int steep) {
      int off = b.off(s.u), down = b.head - s.h;
      boolean middle = off == 0 && b.width % 2 == 1;
      if (middle || down > off * steep) {
         return null;
      }
      return down < off * steep ? stone.full : s.flat ? stone.corbel(s.along(!b.left(s.u))) : b.width > 2 ? stone.full : null;
   }

   /**
    * A window built into the wall round an opening that is already there. In the face: a pointed head, quoined jambs, a
    * lintel and, three wide or more, a mullion with a cusped top. Standing out: a corbelled sill, a slim shaft each side and
    * a pitched hood with a finial. `rich` 0 leaves the shafts and finial off, 1 is whole.
    * The caller cuts the clear part (`Bay.holds`) and keeps its glass one block back.
    */
   static BlockState window(Spot s, Bay b, Style style, int rich) {
      int in = b.in(s.u), off = b.off(s.u);
      if (in < -1) {
         return null;
      }
      if (s.out == 0) {
         if (b.holds(s)) {
            BlockState point = point(s, b, style.frame, 1);
            if (point == null && b.width >= 3 && b.width % 2 == 1 && off == 0 && b.head - b.sill >= 5) {
               // the mullion, carrying a carved stone where the two lights end
               return s.h == b.head - 2 ? style.frame.full : s.h < b.head - 2 ? style.frame.wall : AIR;
            }
            return point == null ? AIR : point;
         }
         return s.h == b.sill - 1 || s.h == b.head + 1 && in >= 0 ? style.frame.full : in == -1 && s.h >= b.sill && s.h <= b.head
               ? (Math.floorMod(s.h, 4) < 3 ? style.frame.full : null) : null;
      }
if (s.out != 1) {
   return null;
}
if (!s.flat) {
   // a bent wall takes a plain sill and a drip stone: shafts and pitched hoods break up on its corners
   return in < 0 ? null : s.h == b.sill - 1 ? style.band.slabTop() : s.h == b.head + 1 ? style.band.slab : null;
}
BlockState hood = hood(s, b, style, rich > 0);
      if (hood != null) {
         return hood;
      }
      if (s.h == b.sill - 1) {
         return s.flat ? style.band.corbel(s.in) : style.band.slabTop();
      }
      if (rich > 0 && in == -1 && s.h >= b.sill && s.h < b.head - Math.max(0, off - 1)) {
         return s.h == b.sill ? style.frame.full : style.shaft.wall;
      }
      return null;
   }

   /** A pitched hood over an opening, one block out, following its pointed head down to a stop beside each jamb. */
   static BlockState hood(Spot s, Bay b, Style style, boolean finial) {
      int in = b.in(s.u), off = b.off(s.u), row = b.head + 1 - off;
      if (s.out != 1 || in < -1) {
         return null;
      }
      boolean middle = off == 0 && b.width % 2 == 1;
      if (s.h == row) {
         return middle ? style.band.full : s.flat ? style.band.slope(s.along(b.left(s.u))) : style.band.slab;
      }
      if (middle && finial && s.h > row && s.h <= row + 2) {
         return s.h == row + 1 ? style.carved : style.shaft.wall;
      }
      return null;
   }

   /** A blind panel cut one deep into the face: a pointed (or, with `steep` 0, square) recess in a flush border of the frame stone. */
   static BlockState panel(Spot s, Bay b, Style style, int steep) {
      int in = b.in(s.u);
      if (s.out != 0 || in < -1 || s.h < b.sill - 1 || s.h > b.head + 1) {
         return null;
      }
      if (b.holds(s)) {
         BlockState point = steep == 0 ? null : point(s, b, style.frame, steep);
         return point == null ? AIR : point;
      }
      return style.frame.full;
   }

/**
 * A great blind arch spanning the wall between two ribs, standing one block out: the wall itself becomes its recess.
 * `half` columns each side of u = 0 are clear, the arch's crown is at row `head`; its edge is picked out in the frame stone, in dark stone on a bent wall.
 */
static BlockState span(Spot s, int half, int head, Style style, BlockState body) {
   if (s.out != 1 || s.side() > half || s.h > head) {
      return null;
   }
   int down = head - s.h, solid = s.side();
   return down < solid ? body : down == solid && s.side() > 0 ? (s.flat ? style.frame.corbel(s.along(s.u > 0)) : SMOOTH.full) : null;
}

/** A row of equal blind panels between two columns: `width` clear, one post between. Centred on u = 0 when from = -to. */
   static BlockState arcade(Spot s, int from, int to, int width, int sill, int head, Style style, int steep) {
      if (s.u < from - 1 || s.u > to + 1) {
         return null;
      }
      int field = Math.floorDiv(s.u - from, width + 1), start = from + field * (width + 1);
      if (s.u < from || start + width - 1 > to) {
         return s.out == 0 && s.h >= sill - 1 && s.h <= head + 1 && s.u >= from - 1 && s.u <= to + 1 ? style.frame.full : null;
      }
      return panel(s, new Bay(start, width, sill, head), style, steep);
   }

   // ---- courses ----

   /** A slope that sheds rain outwards; a slab where the wall is not straight. */
   static BlockState lean(Spot s, Stone stone) {
      return s.flat ? stone.slope(s.in) : stone.slab;
   }

   /** A shelf's underside: a corbel, or a high slab where the wall is not straight. */
   static BlockState shelf(Spot s, Stone stone) {
      return s.flat ? stone.corbel(s.in) : stone.slabTop();
   }

   /** A string course: a moulding one block out at row `row`, sloped on top; `heavy` lays a full course under it. */
   static BlockState course(Spot s, int row, Stone stone, boolean heavy) {
      if (s.out != 1) {
         return s.out == 0 && s.h == row ? stone.full : null;
      }
      return heavy ? s.h == row ? stone.full : s.h == row + 1 ? lean(s, stone) : s.h == row - 1 ? shelf(s, stone) : null : s.h == row ? shelf(s, stone) : null;
   }

   /**
    * The cornice under a roof, its top at row `top`: a band one block out over a row of small arches on corbels, and with
    * `reach` 2 a second lip beyond it.
    */
   static BlockState cornice(Spot s, int top, int reach, Style style) {
      int down = top - s.h;
      if (down < 0 || down > 3) {
         return null;
      }
      boolean foot = Math.floorMod(s.u, 2) == 0;
      return switch (s.out) {
         case 0 -> down == 0 ? style.band.full : down <= 2 ? style.frame.full : null;
         case 1 -> down == 0 ? (reach > 1 ? style.band.full : shelf(s, style.band)) : down == 1 ? style.frame.full : down == 2 ? (foot ? style.carved : null) : foot ? shelf(s, style.frame) : null;
         case 2 -> reach > 1 && down == 0 ? shelf(s, style.band) : null;
         default -> null;
      };
   }

   /** A low pierced parapet standing on a cornice's edge, `row` its first row: posts and a rail. */
   static BlockState parapet(Spot s, int row, int out, Style style) {
      return s.out != out ? null : s.h == row ? (Math.floorMod(s.u, 3) == 0 ? style.band.full : style.frame.wall) : s.h == row + 1 ? style.band.slab : null;
   }

   /** Battlements: `row` the solid course, merlons two wide over it with sloped caps. */
   static BlockState battlement(Spot s, int row, int out, Style style) {
      if (s.out != out || s.h < row || s.h > row + 2) {
         return null;
      }
      boolean merlon = Math.floorMod(s.u, 4) < 2;
      return s.h == row ? style.frame.full : merlon ? (s.h == row + 1 ? style.band.full : style.band.slab) : s.h == row + 1 ? style.band.slab : null;
   }

   // ---- what stands against a wall ----

   /**
    * A buttress `half` * 2 + 1 wide round u = 0, from row `foot` to `top`. It stands `reach` out at the foot and steps back
    * one block at a time, each step with a weathered slope and a pale course under it; its last stage ends in a slope
    * against the wall.
    */
   static BlockState buttress(Spot s, int half, int foot, int top, int reach, Style style, BlockState body) {
      if (s.side() > half || s.out < 1 || s.out > reach || s.h < foot) {
         return null;
      }
      int end = top - (top - foot) * (s.out - 1) / (reach + 1) - (s.out - 1) * 2;
      if (s.h > end) {
         return null;
      }
      int down = end - s.h;
      return down == 0 ? lean(s, style.band) : down == 1 ? style.band.full : down == 2 && s.side() == 0 ? style.carved : down == 7 ? style.frame.full : body;
   }

   /** A shallow pilaster, one block out and one wide at u = 0: base, shaft, capital. */
   static BlockState pilaster(Spot s, int foot, int top, Style style) {
      if (s.u != 0 || s.out != 1 || s.h < foot || s.h > top) {
         return null;
      }
      return s.h == foot || s.h == top - 1 ? style.frame.full : s.h == top ? shelf(s, style.band) : style.shaft.wall;
   }

   /** A pinnacle `high` rows tall, `row` 1 its lowest: carved base, pillar, a collar, a slim top and the style's tip. */
   static BlockState pinnacle(int row, int high, Style style) {
      return row < 1 || row > high ? null : row == high ? style.tip : row == 1 ? style.carved : row == high - 1 ? style.frame.wall : row == high - 2 ? style.band.full : PILLAR;
   }

   // ---- roofs and spires ----

   /** A roof's surface: tiles in deep courses, a plain course of polished slate every seventh row, worn patches following the rows. */
   static BlockState tiles(int x, int y, int z, int row) {
      int m = Math.floorMod(row, 7);
      return m == 0 ? SMOOTH.full : Terrain.noise(x / 5.0 + z / 5.0, y / 2.0, 436) > 0.55 ? CRACKED_TILES : TILES.full;
   }

   /** A spire's surface: as a roof's, with a belt of lozenges (`along` counts blocks round it) every twentieth row. */
   static BlockState spire(int x, int y, int z, int row, int along) {
      int m = Math.floorMod(row, 20);
      if (m >= 15 && m <= 19) {
         int d = Math.abs(m - 17) + Math.abs(Math.floorMod(along, 4) - 2);
         return m == 15 || m == 19 ? SMOOTH.full : d == 0 || d == 2 ? DEEP.full : TILES.full;
      }
      return Terrain.noise(x / 5.0 + z / 5.0, y / 2.0, 436) > 0.55 ? CRACKED_TILES : TILES.full;
   }

   /** What stands on a spire's raised rib, `row` above it (1 the rib itself): every `every`th block out carries a crocket. */
   static BlockState rib(int row, int from, int every, Style style) {
      return row == 1 ? style.frame.full : row == 2 && Math.floorMod(from, every) == 0 ? style.shaft.wall : null;
   }

   /** The crest on a roof's ridge, `row` above it: a pale rail, a post every third block, the style's tip every ninth. */
   static BlockState ridge(int row, int along, Style style) {
      return row == 0 ? style.band.full : row == 1 ? (Math.floorMod(along, 3) == 0 ? style.shaft.wall : style.band.slab) : row == 2 && Math.floorMod(along, 9) == 0 ? style.tip : null;
   }

   // ---- glass ----

   private static final BlockState SMOKE = Blocks.GRAY_STAINED_GLASS.defaultBlockState();
   private static final BlockState PALE = Blocks.LIGHT_GRAY_STAINED_GLASS.defaultBlockState();

   /** The wings' smoky glass: grey panes with one paler row across each window's middle. `row` counts from the sill. */
   static BlockState smoke(int row, int tall) {
      return row == tall / 2 ? PALE : SMOKE;
   }
}
