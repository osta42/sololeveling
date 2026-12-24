package com.hollowcrown;

import static com.hollowcrown.Citadel.*;
import static com.hollowcrown.Crag.*;
import static com.hollowcrown.CastleMeadow.*;
import static com.hollowcrown.CitadelKeep.*;
import static com.hollowcrown.Chapel.*;
import static com.hollowcrown.CitadelWings.*;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.chunk.ChunkAccess;

/** The Citadel's towers and turrets: walls, spires, galleries, winding stairs. */
final class CitadelTowers {
   /** A steep spire: coursed tiles with a raised rib up each of its eight edges, small gabled windows on the big ones, a finial and a rod. */
   static void cone(ChunkAccess chunk, int x, int z, Tower t, double d, double reach, boolean plain) {
      int dx = x - t.x(), dz = z - t.z(), base = F + t.top();
      boolean big = t.kind() != SLIM, rib = d > (big ? 2 : 1.2) && hip(dx, dz, d);
      double u = reach - d;
      // a big tower's spire flares out at the foot (a bell-cast eave) over its gallery
      double rise = big ? (u <= 2.6 ? u * 1.2 : 3.1 + (u - 2.6) * t.slope()) : u * t.slope();
      int top = base + (int) Math.round(rise);
      int from = !big ? (d > t.r() ? -1 : 1) : d > t.r() + 1.2 ? 0 : 1;
      int along = Masonry.round(dx, dz, 0, t.r(), 8).u();
      for (int y = Math.max(base + from, top - (int) Math.ceil(t.slope()) - 1); y <= top; y++) {
         int row = y - base;
         set(chunk, x, y, z, plain ? CONE : rib ? Masonry.SMOOTH.full() : row <= 0 ? Masonry.SMOOTH.full() : big && row > 4 ? Masonry.spire(x, y, z, row - 4, along) : Masonry.tiles(x, y, z, row));
      }
      if (big && rib) {
         // the rib stands one block proud, with a crocket on every third step
         set(chunk, x, top + 1, z, Masonry.SMOOTH.full());
         if (!plain && d < t.r() + 1 && ((int) d) % 3 == 1) {
            set(chunk, x, top + 2, z, Masonry.SMOOTH.wall());
         }
      }
      if (d < 0.8) {
         boolean prized = manner(t) == TURRET || t.top() > 90;
         set(chunk, x, top + 1, z, prized ? AMETHYST : Masonry.FINE.full());
         set(chunk, x, top + 2, z, prized ? AMETHYST : Masonry.FINE.wall());
         set(chunk, x, top + 3, z, ROD);
      }
      if (big && !plain) {
         lucarne(chunk, x, z, Math.min(Math.abs(dx), Math.abs(dz)), t.r() + 2 - Math.max(Math.abs(dx), Math.abs(dz)), base, top, tinted(t) ? STAINED[0] : Masonry.smoke(0, 4),
               tinted(t) ? AMETHYST : Masonry.FINE.wall());
      }
   }

   /** True on the eight lines that run out from a centre between the straight and the diagonal directions (an eight-sided shape's corners). */
   static boolean hip(int dx, int dz, double d) {
      double a = Math.atan2(dz, dx) / (Math.PI / 4) - 0.5;
      double off = Math.abs(a - Math.round(a)) * (Math.PI / 4);
      return d * Math.sin(off) < 0.55;
   }

   /** The keep's own: purple glass, an amethyst tip. */
   static void lucarne(ChunkAccess chunk, int x, int z, int cross, int depth, int base, int roofTop) {
      lucarne(chunk, x, z, cross, depth, base, roofTop, STAINED[0], AMETHYST);
   }

   /**
    * One column of a small gabled window standing out of a steep roof (a lucarne), on each of the four straight sides:
    * `cross` blocks off its middle, `depth` blocks behind its front; only what stands above the roof is laid.
    */
   static void lucarne(ChunkAccess chunk, int x, int z, int cross, int depth, int base, int roofTop, BlockState glass, BlockState tip) {
      if (cross > 2 || depth < 0 || depth > 3) {
         return;
      }
      if (cross == 2) {
         if (depth <= 2 && base + 4 > roofTop) {
            set(chunk, x, base + 4, z, ROOF_SLAB.setValue(SlabBlock.TYPE, SlabType.TOP));
         }
         return;
      }
      if (cross == 1) {
         for (int y = roofTop + 1; y <= base + 4; y++) {
            set(chunk, x, y, z, depth == 0 ? Masonry.GREY.full() : Masonry.DEEP.full());
         }
         if (base + 5 > roofTop) {
            set(chunk, x, base + 5, z, ROOF);
         }
         return;
      }
      if (depth == 0) {
         for (int y = roofTop + 1; y <= base + 7; y++) {
            int up = y - base;
            set(chunk, x, y, z, up <= 1 || up == 5 ? TRIM : up <= 4 ? glass : up == 6 ? ROOF : tip);
         }
      } else if (base + 6 > roofTop) {
         set(chunk, x, base + 6, z, ROOF);
      }
   }

   // ---- the walls from outside ----

   /** A tower's manner: the keep's turrets, the great round towers, those beside the chapel, the gatehouse's, the small ones. */
   private static final int TURRET = 0, GREAT = 1, CHURCH = 2, FORT = 3, SMALL = 4;

   static int manner(Tower t) {
      return t.kind() == SLIM ? SMALL : t.pitch() == 8 ? TURRET : t.z() < 0 ? CHURCH : t.z() == 120 ? FORT : GREAT;
   }

   private static Masonry.Style style(Tower t) {
      return switch (manner(t)) {
         case TURRET -> Masonry.KEEP;
         case GREAT -> Masonry.TOWER;
         case CHURCH -> Masonry.CHAPEL;
         case FORT -> Masonry.FORT;
         default -> Masonry.PLAIN;
      };
   }

   /** The coloured glass stays with the keep and the chapel; the towers of the wings and the gate have smoky glass, like the wings. */
   private static boolean tinted(Tower t) {
      return manner(t) == TURRET || manner(t) == CHURCH;
   }

   private static Masonry.Spot spot(Tower t, int dx, int dz, int h) {
      return t.round() ? Masonry.round(dx, dz, h, t.r(), 8) : Masonry.eight(dx, dz, h, t.r());
   }

   /** Iron bars across a loop, running along the wall. */
   private static BlockState bars(Masonry.Spot s) {
      return s.in().getAxis() == Direction.Axis.Z ? BARS : Blocks.IRON_BARS.defaultBlockState().setValue(net.minecraft.world.level.block.IronBarsBlock.NORTH, true)
            .setValue(net.minecraft.world.level.block.IronBarsBlock.SOUTH, true);
   }

   /** How high (above the ground floor) a neighbour stands at a column outside every tower, its roof counted; 0 on open ground. */
   static int stands(int x, int z) {
      double rho = rho(x, z), apse = rho(x, z + 34), glass = rho(x - 70, z - 104);
      if (rho <= 27) {
         return rho > 19 ? (int) (TIER1 + (27 - rho) * 1.5) + 1 : rho > 12 ? (int) (TIER2 + (19 - rho) * 1.5) + 1 : 200;
      }
      if (apse <= 14) {
         return 88 + (int) Math.round((15.5 - apse) * 1.7);
      }
      Block b = blockAt(x, z);
      if (b != null) {
         double mid = b.ridgeZ() ? (b.x1() + b.x2()) / 2.0 : (b.z1() + b.z2()) / 2.0, half = b.ridgeZ() ? (b.x2() - b.x1()) / 2.0 : (b.z2() - b.z1()) / 2.0;
         return b.eave() + (int) Math.floor((half + 1 - Math.abs((b.ridgeZ() ? x : z) - mid)) * 1.3) + 1;
      }
      return glass <= 12 ? 24 : 0;
   }

   /** The highest neighbour against a tower's wall column: below it the wall belongs to the rooms and roofs beside it, and stays as it is. */
   private static int cover(int x, int z, Tower t) {
      int high = 0;
      for (Direction way : Direction.Plane.HORIZONTAL) {
         int nx = x + way.getStepX(), nz = z + way.getStepZ();
         if (t.dist(nx, nz) > t.r()) {
            high = Math.max(high, stands(nx, nz));
         }
      }
      return high;
   }

   private static boolean open(int h, int cover) {
      return cover == 0 || h > cover;
   }

   /** Columns from the middle of a field at which its rib begins. */
   private static int edge(Masonry.Spot s, Tower t) {
      return t.round() ? t.r() == 12 ? 5 : t.r() == 10 ? 4 : 3 : s.flat() ? 3 : 2;
   }

   /** Half the width of the strip that holds a field's windows. */
   private static int strip(Tower t) {
      return t.r() >= 10 ? 2 : 1;
   }

   private static int step(Tower t) {
      return t.kind() == STAIR ? t.pitch() : 10;
   }

   /** Rows between two great courses: whole storeys, so that a course always marks a floor. */
   private static int stage(Tower t) {
      return manner(t) == TURRET ? 24 : 20;
   }

   private static BlockState body(Masonry.Spot s, int x, int z, Tower t) {
      return Masonry.body(style(t), x, F + s.h(), z, s.h(), t.top());
   }

   /** A tower's wall where it stands inside a neighbour, seen from the rooms there: as it always was. */
   private static BlockState within(Tower t, boolean edge, int x, int h, int z) {
      int down = t.top() - h;
      if (t.kind() == SLIM) {
         return edge && down == 5 ? AMETHYST : edge && (down == 2 || h % 20 == 0) ? TRIM : stone(x, F + h, z, down < 4 ? 0.7 : 0);
      }
      return edge && down == 6 ? AMETHYST : edge && (down == 3 || down == 9) ? TRIM : stone(x, F + h, z, down < 4 ? 0.7 : 0);
   }

   /** A big tower's face itself, round the windows: jambs, sill and head in the frame stone, a dark blind light where a window cannot be. */
   private static BlockState skin(Masonry.Spot s, int x, int z, Tower t) {
      int hh = Math.floorMod(s.h(), step(t)), a = s.side();
      if (s.h() > t.top() - 4 && s.h() < t.top()) {
         return Masonry.TILES.full(); // the dark behind the gallery's arches
      }
      if (s.h() > 6 && s.h() < t.top() - 8 && hh >= 2 && hh <= 7 && a <= 1) {
         return a == 0 && hh >= 3 && hh <= 6 ? Masonry.BLACK.full() : style(t).frame().full();
      }
      return body(s, x, z, t);
   }

   /** What stands out from a big tower, 1 or 2 blocks from its face: plinth, ribs, courses, the window strips, the gallery. */
   private static BlockState proud(Masonry.Spot s, int x, int z, Tower t) {
      int top = t.top(), h = s.h(), a = s.side(), edge = edge(s, t), w = strip(t), manner = manner(t), stage = stage(t);
      Masonry.Style style = style(t);
      if (h > top - 8) {
         return gallery(s, x, z, t);
      }
      BlockState plinth = Masonry.plinth(s, manner == FORT ? 8 : 5, 2);
      if (plinth != null) {
         return plinth;
      }
      int row = Math.floorMod(h, stage), at = h - row; // the course under this stage
      boolean course = at > 0 && at < top - 12;
      boolean next = at + stage < top - 12;
      int end = next ? at + stage : top - 7; // the course over it
      boolean rib = a >= edge;
      // the ribs' outer stage, stepped back at a course about half way up
      int half = Math.max(stage, Math.round(top * 0.55F / stage) * stage);
      if (s.out() == 2) {
         return !rib || h > half + 1 ? null : h == half + 1 ? Masonry.SMOOTH.slab() : h == half || row == 0 ? style.band().full() : body(s, x, z, t);
      }
      if (s.out() != 1) {
         return null;
      }
      if (course && row <= 1) {
         return row == 0 ? style.band().full() : rib ? body(s, x, z, t) : Masonry.lean(s, style.band());
      }
      if (h == end - 1) {
         return rib ? body(s, x, z, t) : Masonry.shelf(s, style.band());
      }
      if (rib) {
         return body(s, x, z, t);
      }
      return strip(s, x, z, t, end, w, edge);
   }

   /** The field between two ribs, one block out: a strip that holds the windows, and a sunk panel each side of it closed by an arch. */
   private static BlockState strip(Masonry.Spot s, int x, int z, Tower t, int end, int w, int edge) {
      int h = s.h(), a = s.side(), hh = Math.floorMod(h, step(t)), down = end - 2 - h, manner = manner(t);
      Masonry.Style style = style(t);
      if (a > w) {
         return down == 0 || down <= 1 && a == edge - 1 ? Masonry.SMOOTH.full() : null;
      }
      BlockState surround = manner == FORT ? Masonry.SMOOTH.full() : Masonry.WEATHERED.full();
      boolean lit = h > 6 && h < t.top() - 8 && hh >= 3 && hh <= 6;
      if (manner == CHURCH) {
         // two tall shafts to each field, a thin sill at every window, a pointed head only under the course
         return a == w ? style.frame().full() : hh == 2 && h > 6 ? Masonry.shelf(s, style.band()) : down == 0 || down <= 2 && a > 0 && a == w - 1 ? Masonry.SMOOTH.full() : null;
      }
      if (lit) {
         // a surround that shows from afar; on a slanting side the wall runs in steps, so one clean slit is left open there
         int ax = Math.abs(x - t.x()), az = Math.abs(z - t.z());
         boolean slant = Math.min(ax, az) * 2 > Math.max(ax, az);
         return a == w || (slant ? Math.abs(ax - az) > 1 : a > 0 && hh == 6) ? surround : null;
      }
      if (hh == 2) {
         // dark where a pale course runs just below it, and on the gatehouse
         return manner == FORT || h > stage(t) && Math.floorMod(h, stage(t)) == 2 ? Masonry.SMOOTH.full() : style.band().full();
      }
      return hh == 7 ? surround : a == w ? Masonry.SMOOTH.full() : a == 0 && hh == 0 ? style.carved() : body(s, x, z, t);
   }

   /** The gallery under a big tower's spire, carried on corbels: a parapet, dark arches between posts, a pale course under the eave. */
   private static BlockState gallery(Masonry.Spot s, int x, int z, Tower t) {
      int down = t.top() - s.h(), edge = edge(s, t);
      boolean post = Math.floorMod(s.side() - edge, 2) == 0;
      Masonry.Style style = style(t);
      if (s.out() == 2) {
         return down == 5 ? Masonry.shelf(s, style.band()) : down == 6 && post ? Masonry.shelf(s, Masonry.SMOOTH) : null;
      }
      if (s.out() != 1) {
         return null;
      }
      return switch (down) {
         case 0 -> style.band().full();
         case 1, 2, 3 -> post ? style.frame().full() : null;
         case 4 -> manner(t) == TURRET && s.flat() && s.side() == 0 ? AMETHYST : style.frame().full();
         case 5 -> style.band().full();
         case 6 -> Masonry.SMOOTH.full();
         case 7 -> post ? style.carved() : null;
         default -> null;
      };
   }

   /** A small turret's face: a sunk niche in each straight side of every storey, plain courses, a finished head. */
   private static BlockState slim(Masonry.Spot s, int x, int z, Tower t) {
      int hh = Math.floorMod(s.h(), 10), down = t.top() - s.h();
      if (down <= 3) {
         return down == 3 ? Masonry.SMOOTH.full() : Masonry.WEATHERED.full();
      }
      if (s.h() % 20 == 0 && s.h() > 0) {
         return Masonry.WEATHERED.full();
      }
      if (s.h() > 6 && down > 6 && s.flat() && s.side() == 0 && hh >= 2 && hh <= 7) {
         return hh == 2 || hh == 7 ? Masonry.SMOOTH.full() : AIR;
      }
      return Masonry.body(Masonry.PLAIN, x, F + s.h(), z, s.h(), t.top());
   }

   /** What stands out from a small turret: a plinth, corner ribs, a string course every second storey, a cornice under the eave. */
   private static BlockState slimProud(Masonry.Spot s, int x, int z, Tower t) {
      int down = t.top() - s.h();
      int dx = x - t.x(), dz = z - t.z();
      boolean rib = t.r() == 3 ? !s.flat() : hip(dx, dz, t.dist(x, z)); // a slim rib at every corner, from the plinth to the cornice
      if (s.out() != 1) {
         return null;
      }
      return Masonry.first(Masonry.plinth(s, 4, 1), down == 2 ? Masonry.WEATHERED.full() : down == 3 ? Masonry.shelf(s, Masonry.SMOOTH) : null,
            rib && down > 3 ? (s.h() % 20 == 0 ? Masonry.WEATHERED.full() : Masonry.body(Masonry.PLAIN, x, F + s.h(), z, s.h(), t.top())) : null,
            s.h() % 20 == 0 && down > 6 ? Masonry.shelf(s, Masonry.WEATHERED) : null, down == 4 ? Masonry.SMOOTH.full() : null);
   }

   /**
    * One column beside a tower, up to two blocks from its face, once everything else stands there: over open ground from the
    * ground up, over a neighbour from its roof up, and never inside one. Lays only into air (and over plants).
    */
   static void against(ChunkAccess chunk, int x, int z, Tower t) {
      Masonry.Spot s = spot(t, x - t.x(), z - t.z(), 0);
      if (s.out() < 1 || s.out() > 2) {
         return;
      }
      int from = 0;
      if (built(x, z) && stands(x, z) > t.top() - 2) {
         return; // the neighbour is higher: this would hang in its attic
      } else if (built(x, z)) {
         from = roofTop(chunk, x, z, t.top() - 2);
      } else if (s.out() == 2 && (Math.abs(x) <= 27 && z >= 12 && z <= 97 || Math.abs(x) <= 4)) {
         from = 14; // the courtyard's walks and the gate's road keep their full width
      }
      for (int h = from; h <= t.top(); h++) {
         BlockState piece = t.kind() == SLIM ? slimProud(s.at(h), x, z, t) : proud(s.at(h), x, z, t);
         if (piece != null) {
            lay(chunk, x, h, z, piece);
         }
      }
   }

   /** The lowest free row over whatever stands at a column, looking down from `high`. */
   static int roofTop(ChunkAccess chunk, int x, int z, int high) {
      int h = high;
      while (h > 0 && chunk.getBlockState(new net.minecraft.core.BlockPos(x, F + h - 1, z)).isAir()) {
         h--;
      }
      return h;
   }

   /** Lays a block where there is air, a plant, or (at the ground's own level) the ground. */
   static void lay(ChunkAccess chunk, int x, int h, int z, BlockState state) {
      BlockState old = chunk.getBlockState(new net.minecraft.core.BlockPos(x, F + h, z));
      if (h == 0 || old.isAir() || old.getBlock() instanceof net.minecraft.world.level.block.BushBlock) {
         set(chunk, x, F + h, z, state);
      }
   }

   /** The height (above the ground floor) up to which a tower's wall opens into the rooms beside it at a column; 0 if it does not. */
   static int opensInto(int x, int z, int h) {
      double rho = rho(x, z);
      if (rho <= 25 || rho <= 19.5 && h > TIER1) {
         return h <= TIER1 ? TIER1 : TIER2;
      }
      for (Block b : BLOCKS) {
         if (b.inside(x, z)) {
            return b.eave();
         }
      }
      return 0;
   }

   static void tower(ChunkAccess chunk, int x, int z, Tower t, double d) {
      int dx = x - t.x(), dz = z - t.z();
      double wall = t.kind() == SLIM ? 99 : t.r() - 1.6;
      if (t.kind() == SLIM) {
         int cover = cover(x, z, t);
         for (int h = 0; h <= t.top(); h++) {
            set(chunk, x, F + h, z, d > t.r() - 1 && open(h, cover) ? slim(Masonry.eight(dx, dz, h, t.r()), x, z, t) : within(t, d > t.r() - 1, x, h, z));
         }
         return;
      }
      // the door faces the point (tx, tz): `along` runs toward it, `cross` across it
      double len = Math.max(1, Math.hypot(t.tx() - t.x(), t.tz() - t.z())), ux = (t.tx() - t.x()) / len, uz = (t.tz() - t.z()) / len;
      double along = dx * ux + dz * uz, cross = Math.abs(-dx * uz + dz * ux);
      int step = t.kind() == STAIR ? t.pitch() : 10;
      if (d > wall) {
         Masonry.Spot foot = spot(t, dx, dz, 0);
         boolean slitColumn = (dx == 0 || dz == 0 || Math.abs(dx) == Math.abs(dz)) && opensInto(x, z, 1) == 0 && opensInto(x, z, 100) == 0;
         // a slit's glass sits one block back in the wall where the wall is two thick there
         boolean deep = t.dist(x - Integer.signum(dx), z - Integer.signum(dz)) > wall;
         // on slanting sides of some towers the wall's outer corner blocks used to hide the glass behind them: those are cut away
         int ax = Math.abs(dx), az = Math.abs(dz), m = Math.min(ax, az);
         boolean before = Math.abs(ax - az) == 1 && foot.out() == 0 && t.dist(t.x() + m, t.z() + m) > wall && t.dist(t.x() + m - 1, t.z() + m - 1) <= wall
               && opensInto(t.x() + Integer.signum(dx) * m, t.z() + Integer.signum(dz) * m, 1) == 0;
         int cover = cover(x, z, t);
         for (int h = 0; h <= t.top(); h++) {
            int hh = Math.floorMod(h, step), opens = opensInto(x, z, h);
            boolean door = opens > 0 && h < opens && along > 0 && cross <= 1.3 && hh >= 1 && hh <= 3 && (t.kind() == STAIR || h < opens);
            boolean keepDoor = door && (t.pitch() != 8 || isKeepLevel(h - hh));
            boolean merge = t.kind() == ROOMS && opens > 0 && h < opens && hh != 0;
            boolean light = h > 6 && hh >= 3 && hh <= 6 && h < t.top() - 8, bare = open(h, cover);
            BlockState state;
            if (keepDoor || merge) {
               state = AIR;
            } else if (slitColumn && light) {
               state = !deep ? tinted(t) ? stained(x, F + h, z) : Masonry.smoke(0, 4) : manner(t) == FORT && bare && foot.flat() ? bars(foot) : AIR;
            } else if (before && light && bare) {
               state = AIR;
            } else if (bare && foot.out() == 0) {
               state = skin(foot.at(h), x, z, t);
            } else {
               state = slitColumn && deep && h > 6 && (hh == 2 || hh == 7) && h < t.top() - 8 ? TRIM : within(t, d > t.r() - 0.8, x, h, z);
            }
            set(chunk, x, F + h, z, state);
         }
         return;
      }
      set(chunk, x, F, z, POLISHED);
      if (t.kind() == ROOMS) {
         for (int h = 10; h <= t.top() - 8; h += 10) {
            set(chunk, x, F + h, z, PLANKS);
            if (d < 0.8) {
               set(chunk, x, F + h - 1, z, HANGING);
            }
         }
         // what the east wing puts in it: storeys of 10, hh 0 is the floor itself
         for (int h = 0; h < t.top() - 8; h++) {
            BlockState inside = CitadelRooms.turret(dx, dz, d, wall, h / 10, h % 10);
            if (inside != null) {
               set(chunk, x, F + h, z, inside);
            }
         }
         return;
      }
      int to = t.top() - 12;
      spiral(chunk, x, z, dx, dz, d, Math.atan2(uz, ux), t.pitch(), 0, to, wall);
      // every winding stair ends in a room of its own under the spire (owner 2026-12-22: the stairs "lead nowhere");
      // its floor is left open over the last steps
      double turn = (Math.atan2(dz, dx) - Math.atan2(uz, ux)) / (Math.PI * 2), end = to / (double) t.pitch();
      double before = end - turn - Math.floor(end - turn);
      if (d < 1.3 || before >= 0.4) {
         set(chunk, x, F + to + 1, z, d < 1.3 ? PILLAR : DARK_PLANKS);
         int theme = java.util.Arrays.asList(TOWERS).indexOf(t);
         for (int hh = 1; hh <= 13; hh++) {
            BlockState state = CitadelRooms.loft(theme, dx, dz, d, wall, hh, Palace.hash(x, 77 + hh, z) % 100);
            if (state != null) {
               set(chunk, x, F + to + 1 + hh, z, state);
            }
         }
         // a loot chest against the wall, away from the stair head
         double at = Math.atan2(uz, ux) + Math.PI * 2 * (end + 0.3);
         int cx = (int) Math.round(Math.cos(at) * (wall - 0.7)), cz = (int) Math.round(Math.sin(at) * (wall - 0.7));
         if (dx == cx && dz == cz) {
            Direction face = Math.abs(cx) > Math.abs(cz) ? (cx > 0 ? Direction.WEST : Direction.EAST) : cz > 0 ? Direction.NORTH : Direction.SOUTH;
            set(chunk, x, F + to + 2, z, Blocks.CHEST.defaultBlockState().setValue(net.minecraft.world.level.block.ChestBlock.FACING, face));
            set(chunk, x, F + to + 3, z, AIR);
         }
      }
   }

   static boolean isKeepLevel(int h) {
      if (h == 0) {
         return true;
      }
      for (int level : KEEP) {
         if (level == h) {
            return true;
         }
      }
      // the library's gallery
      return h == 32 || h == 40;
   }

   /**
    * One column of a winding stair round a newel: half-block steps that climb `pitch` blocks each turn and stand level
    * with every floor at the door's side.
    */
   static void spiral(ChunkAccess chunk, int x, int z, int dx, int dz, double d, double doorAngle, int pitch, int from, int to, double reach) {
      if (d < 1.3) {
         for (int h = from + 1; h <= to; h++) {
            set(chunk, x, F + h, z, h % pitch == 4 ? CARVED : PILLAR);
         }
         return;
      }
      if (d > reach) {
         return;
      }
      double turn = (Math.atan2(dz, dx) - doorAngle) / (Math.PI * 2);
      turn -= Math.floor(turn);
      for (int n = 0; from + n * pitch + turn * pitch <= to; n++) {
         int q = (int) Math.floor(2 * (n * pitch + turn * pitch));
         int y = F + from + 1 + q / 2;
         set(chunk, x, y, z, q % 2 == 0 ? SLAB : SLAB_TOP);
         if (d > reach - 1.2 && n > 0 && Math.floorMod(q, 2 * pitch) == pitch) {
            set(chunk, x, y + 4, z, HANGING);
            set(chunk, x, y + 5, z, TRIM);
         }
      }
   }

}
