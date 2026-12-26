package com.sololeveling;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;

/**
 * The pieces of gate a4's tower that move: each is one list of real blocks, the same on the server, which lays and takes
 * them, and on the client, which draws them as one body while they are under way (docs/gates/a4-long-fall.md, section 4).
 *
 * <p>Places of sectors, shards and flights are the gate's own; columns, walls and wrecks are counted from their own foot.
 */
public final class GateA4Pieces {
   /** The kinds of sector; a sector's piece is kind * 6 + its number. */
   public static final int FLAT = 0, RAISED = 1, SHARD = 2;
   public static final int FLIGHT = 18, COLUMN = 21, WALL = 22, STUMP = 23, WRECK = 30, WRECKS = 10;
   /** The piece of the Drawing Floor that never moves reaches so far, the sectors to {@link #RIM}. */
   public static final double CORE = 13.5, RIM = 27.0;
   /** Where a raised sector's terrace begins, and how high it is. */
   public static final double TERRACE = 20.0;
   public static final int HIGH = 3;
   /** Half the width of a wall, its height, and where its two doorways stand and how wide half of one is. */
   public static final int WIDE = 20, TALL = 6;
   public static final double DOOR = 10.0, GAP = 2.0;

   public record Cell(int x, int y, int z, BlockState state) {
   }

   private static final Map<Integer, List<Cell>> KEPT = new ConcurrentHashMap<>();

   private GateA4Pieces() {
   }

   public static List<Cell> cells(int piece) {
      return KEPT.computeIfAbsent(piece, GateA4Pieces::make);
   }

   /** Which of the six sectors a place lies in: 0 begins in the east and they go round by the south; 4 is the north. */
   public static int sector(double x, double z) {
      return (int)Math.floorMod((long)Math.floor(Math.toDegrees(Math.atan2(z, x)) / 60.0), 6L);
   }

   /** The middle of a sector, so far out. */
   public static double[] middle(int sector, double r) {
      double a = Math.toRadians(sector * 60 + 30);
      return new double[]{Math.cos(a) * r, Math.sin(a) * r};
   }

   /** Where feet stand on this kind of sector at this place, or -99 if it has no floor there. */
   public static double feet(int kind, double x, double z) {
      double r = Math.hypot(x, z);
      if (r <= CORE) {
         return 0;
      }
      if (r > RIM || kind < 0 || kind == SHARD && !shard(x, z)) {
         return -99;
      }
      return kind != RAISED ? 0 : r >= TERRACE - 1 ? HIGH : Math.max(0, Math.floor(r - 13.0) * .5);
   }

   private static boolean shard(double x, double z) {
      double r = Math.hypot(x, z), off = Math.abs(((Math.toDegrees(Math.atan2(z, x)) % 60) + 60) % 60 - 30);
      double ragged = Sculpt.hash((int)Math.round(x), 3, (int)Math.round(z));
      return r > CORE && r < 24.2 + ragged * 1.6 && off < 17.5 + ragged * 3;
   }

   private static List<Cell> make(int piece) {
      List<Cell> all = new ArrayList<>();
      if (piece < FLIGHT) {
         sector(all, piece / 6, piece % 6);
      } else if (piece < COLUMN) {
         flight(all, piece - FLIGHT);
      } else if (piece == COLUMN || piece == STUMP) {
         column(all, piece == STUMP);
      } else if (piece == WALL) {
         wall(all);
      } else {
         wreck(all, piece - WRECK);
      }
      return List.copyOf(all);
   }

   static double hash(int x, int y, int z) {
      return Sculpt.hash(x, y, z);
   }

   static BlockState slab(Block block, SlabType half) {
      return block.defaultBlockState().setValue(SlabBlock.TYPE, half);
   }

   /** The white floor of the drawing, with the lines that are laid in it. */
   static Block paper(int x, int z) {
      double r = Math.hypot(x, z);
      if (Math.abs(r - 12.6) < .5) {
         return Blocks.LAPIS_BLOCK;
      }
      if (Math.abs(r - 25.4) < .5) {
         return Blocks.LIGHT_BLUE_TERRACOTTA;
      }
      if (Math.floorMod(x, 6) == 0 || Math.floorMod(z, 6) == 0) {
         return Blocks.QUARTZ_BRICKS;
      }
      double h = hash(x, 11, z);
      return h < .18 ? Blocks.CALCITE : Blocks.SMOOTH_QUARTZ;
   }

   /** What walls of the tower are made of. */
   static Block brick(int x, int y, int z) {
      double h = hash(x, y, z);
      return h < .035 ? Blocks.GRANITE : h < .06 ? Blocks.POLISHED_GRANITE : Blocks.BRICKS;
   }

   static Block trim(int x, int y, int z) {
      double h = hash(x, y + 77, z);
      return h < .2 ? Blocks.CRACKED_STONE_BRICKS : h < .36 ? Blocks.POLISHED_ANDESITE : Blocks.STONE_BRICKS;
   }

   /** What shows where a piece was torn off below. */
   static Block torn(int x, int y, int z) {
      double h = hash(x, y + 31, z);
      return h < .38 ? Blocks.BRICKS : h < .62 ? Blocks.COBBLESTONE : h < .82 ? Blocks.STONE_BRICKS : h < .87 ? Blocks.GRANITE : Blocks.ANDESITE;
   }

   private static boolean in(int kind, int sector, int x, int z) {
      double r = Math.hypot(x, z);
      return r > CORE && r <= RIM && sector(x + .001, z + .001) == sector && (kind != SHARD || shard(x, z));
   }

   private static void sector(List<Cell> all, int kind, int sector) {
      for (int x = -27; x <= 27; x++) {
         for (int z = -27; z <= 27; z++) {
            if (!in(kind, sector, x, z)) {
               continue;
            }
            double r = Math.hypot(x, z);
            boolean side = !in(kind, sector, x + 1, z) || !in(kind, sector, x - 1, z) || !in(kind, sector, x, z + 1) || !in(kind, sector, x, z - 1);
            boolean way = sector == 4 && Math.abs(x) <= 3;
            // its torn underside, thicker towards the middle
            int deep = 1 + (int)(hash(x / 2, 5, z / 2) * 1.6 + hash(x, 6, z) * 1.3 + Math.max(0, 5 - Math.abs(r - 19) * .7) * .55);
            for (int d = 1; d <= deep; d++) {
               all.add(new Cell(x, -1 - d, z, d == 1 && side ? trim(x, -2, z).defaultBlockState() : torn(x, -1 - d, z).defaultBlockState()));
            }
            if (hash(x, 9, z) < .035 && r > 16) {
               for (int d = 1; d <= 2 + (int)(hash(x, 10, z) * 3); d++) {
                  all.add(new Cell(x, -1 - deep - d, z, Blocks.CHAIN.defaultBlockState()));
               }
            }
            double feet = feet(kind, x, z);
            if (kind != RAISED || feet < .4) {
               all.add(new Cell(x, -1, z, paper(x, z).defaultBlockState()));
               if (kind == FLAT && r > 26.0 && !way) {
                  // what is left of the wall that stood on the rim
                  double h = hash(x / 3, 21, z / 3) * 2.4 + hash(x, 22, z) * .8 - .6;
                  for (int y = 0; y < h; y++) {
                     all.add(new Cell(x, y, z, (y == 0 ? trim(x, y, z) : brick(x, y, z)).defaultBlockState()));
                  }
               }
               continue;
            }
            all.add(new Cell(x, -1, z, torn(x, -1, z).defaultBlockState()));
            int whole = (int)Math.floor(feet);
            boolean half = feet - whole > .4;
            boolean edge = side || r > 25.5 || r < TERRACE + 1.5;
            for (int y = 0; y < whole; y++) {
               boolean top = y == whole - 1 && !half;
               if (top || edge) {
                  all.add(new Cell(x, y, z, (top ? r > 25.5 ? trim(x, y, z) : r < TERRACE ? Blocks.SMOOTH_QUARTZ : paper(x, z) : y == 1 ? trim(x, y, z) : brick(x, y, z)).defaultBlockState()));
               }
            }
            if (half) {
               all.add(new Cell(x, whole, z, slab(Blocks.SMOOTH_QUARTZ_SLAB, SlabType.BOTTOM)));
            }
            if (r > 26.0 && !way) {
               // the wall of a storey: brick between stone, tall windows, its top broken off
               double a = Math.toDegrees(Math.atan2(z, x));
               double window = ((a % 12) + 12) % 12;
               int top = HIGH + 3 + (int)(hash(x / 2, 23, z / 2) * 3.4);
               for (int y = HIGH; y < top; y++) {
                  boolean open = window > 3.6 && window < 8.4 && y > HIGH && y < HIGH + 4;
                  if (!open) {
                     all.add(new Cell(x, y, z, (window < 2 || window > 10 || y == HIGH ? trim(x, y, z) : brick(x, y, z)).defaultBlockState()));
                  }
               }
            }
         }
      }
   }

   /** One of the three pieces of the Last Flight: up by half steps, over, and down again. */
   private static void flight(List<Cell> all, int which) {
      for (int k = 0; k < 7; k++) {
         int z = -48 + which * 7 + k;
         double feet = flightFeet(z);
         int whole = (int)Math.floor(feet);
         boolean half = feet - whole > .4;
         for (int x = -3; x <= 3; x++) {
            if (Math.abs(x) == 3) {
               if (k == 0 || k == 6 || k == 3) {
                  all.add(new Cell(x, whole - 1, z, Blocks.POLISHED_ANDESITE.defaultBlockState()));
                  all.add(new Cell(x, whole, z, Blocks.STONE_BRICKS.defaultBlockState()));
                  all.add(new Cell(x, whole + 1, z, k == 3 ? Blocks.LANTERN.defaultBlockState() : Blocks.STONE_BRICK_WALL.defaultBlockState()));
               } else {
                  all.add(new Cell(x, whole - 1, z, trim(x, whole, z).defaultBlockState()));
                  all.add(new Cell(x, whole, z, Blocks.STONE_BRICK_WALL.defaultBlockState()));
               }
               continue;
            }
            all.add(new Cell(x, whole - 1, z, (Math.abs(x) == 2 ? trim(x, whole - 1, z) : Blocks.SMOOTH_QUARTZ).defaultBlockState()));
            if (half) {
               all.add(new Cell(x, whole, z, slab(Math.abs(x) == 2 ? Blocks.STONE_BRICK_SLAB : Blocks.SMOOTH_QUARTZ_SLAB, SlabType.BOTTOM)));
            }
            int deep = 1 + (int)(hash(x, 41, z) * 2) + (Math.abs(x) < 2 ? 1 : 0) - (k == 0 || k == 6 ? 1 : 0);
            for (int d = 0; d < deep; d++) {
               all.add(new Cell(x, whole - 2 - d, z, torn(x, whole - 2 - d, z).defaultBlockState()));
            }
         }
      }
   }

   static double flightFeet(int z) {
      double t = Math.min(z + 48, -28 - z);
      return Math.min(2.0, Math.floor(t / 2.0) * .5);
   }

   private static void column(List<Cell> all, boolean broken) {
      for (int x = -1; x <= 1; x++) {
         for (int z = -1; z <= 1; z++) {
            boolean corner = x != 0 && z != 0;
            all.add(new Cell(x, 0, z, (corner ? slab(Blocks.SMOOTH_QUARTZ_SLAB, SlabType.BOTTOM) : Blocks.CHISELED_QUARTZ_BLOCK.defaultBlockState())));
            if (!broken) {
               all.add(new Cell(x, 7, z, corner ? slab(Blocks.SMOOTH_QUARTZ_SLAB, SlabType.TOP) : Blocks.CHISELED_QUARTZ_BLOCK.defaultBlockState()));
            }
            if (!corner) {
               int top = broken ? 1 + (int)(hash(x, 51, z) * 2) : 6;
               for (int y = 1; y <= top; y++) {
                  all.add(new Cell(x, y, z, Blocks.QUARTZ_PILLAR.defaultBlockState()));
               }
            }
         }
      }
   }

   /** Whether a wall has one of its doorways here, counted from its middle. */
   public static boolean doorway(double along) {
      return Math.abs(Math.abs(along) - DOOR) <= GAP + .5;
   }

   private static void wall(List<Cell> all) {
      for (int x = -WIDE; x <= WIDE; x++) {
         int top = TALL + (int)(hash(x / 2, 61, 0) * 2.6);
         boolean door = doorway(x), frame = !door && (doorway(x - 1) || doorway(x + 1));
         for (int y = 0; y < top; y++) {
            if (door && y < 4) {
               continue;
            }
            boolean window = (Math.abs(x) <= 1 || Math.abs(Math.abs(x) - 16) <= 1) && y >= 2 && y <= 4;
            BlockState state = window ? Blocks.GLASS_PANE.defaultBlockState().setValue(net.minecraft.world.level.block.IronBarsBlock.EAST, true).setValue(net.minecraft.world.level.block.IronBarsBlock.WEST, true)
               : (y == 0 || frame && y < 5 || door && y == 4 || y == 5 ? trim(x, y, 0) : brick(x, y, 0)).defaultBlockState();
            all.add(new Cell(x, y, 0, state));
         }
         if (!door) {
            all.add(new Cell(x, 0, 1, Blocks.STONE_BRICKS.defaultBlockState()));
            if (x % 4 == 0) {
               all.add(new Cell(x, 1, 1, trim(x, 1, 1).defaultBlockState()));
               all.add(new Cell(x, 2, 1, Blocks.STONE_BRICK_WALL.defaultBlockState()));
            }
         }
      }
   }

   // ---------------------------------------------------------------- wreckage: lighter than the tower, so it goes up past it

   private static void wreck(List<Cell> all, int which) {
      switch (which % 5) {
         case 0 -> { // a chimney with a bit of roof
            for (int y = -4; y <= 4; y++) {
               for (int x = -1; x <= 1; x++) {
                  for (int z = -1; z <= 1; z++) {
                     if ((x != 0 || z != 0) && (y < 3 || hash(x, y, z + which) < .6)) {
                        all.add(new Cell(x, y, z, brick(x, y, z + which).defaultBlockState()));
                     }
                  }
               }
            }
            for (int x = -5; x <= 5; x++) {
               for (int z = -4; z <= 4; z++) {
                  if (Math.hypot(x, z * 1.2) < 4.2 + hash(x, 3, z + which) * 1.8 && Math.abs(x) + Math.abs(z) > 1 && !(Math.abs(x) < 2 && Math.abs(z) < 2)) {
                     all.add(new Cell(x, -1 - Math.abs(x) / 2, z, (x % 3 == 0 ? Blocks.WAXED_WEATHERED_CUT_COPPER : Blocks.WAXED_OXIDIZED_CUT_COPPER).defaultBlockState()));
                  }
               }
            }
         }
         case 1 -> { // a wall with a window
            for (int x = -5; x <= 5; x++) {
               int top = 3 + (int)(hash(x, 1, which) * 3), foot = -3 - (int)(hash(x, 2, which) * 3);
               for (int y = foot; y <= top; y++) {
                  boolean hole = Math.abs(x) <= 1 && Math.abs(y) <= 2;
                  if (!hole) {
                     all.add(new Cell(x, y, 0, (Math.abs(x) == 2 && Math.abs(y) <= 3 || y == -3 ? trim(x, y, which) : brick(x, y, which)).defaultBlockState()));
                  } else if (y < 2 || x == 0) {
                     all.add(new Cell(x, y, 0, Blocks.GLASS_PANE.defaultBlockState().setValue(net.minecraft.world.level.block.IronBarsBlock.EAST, true).setValue(net.minecraft.world.level.block.IronBarsBlock.WEST, true)));
                  }
               }
            }
         }
         case 2 -> { // half a flight of stairs
            for (int k = -4; k <= 4; k++) {
               for (int x = -2; x <= 2; x++) {
                  all.add(new Cell(x, k, k, Blocks.STONE_BRICK_STAIRS.defaultBlockState().setValue(net.minecraft.world.level.block.StairBlock.FACING, Direction.SOUTH)));
                  all.add(new Cell(x, k - 1, k, trim(x, k, which).defaultBlockState()));
               }
               all.add(new Cell(2, k + 1, k, Blocks.DARK_OAK_FENCE.defaultBlockState()));
            }
         }
         case 3 -> { // a floor with its beams and a bookshelf still on it
            for (int x = -5; x <= 5; x++) {
               for (int z = -4; z <= 4; z++) {
                  if (Math.hypot(x, z) < 4 + hash(x, 4, z + which) * 2) {
                     all.add(new Cell(x, 0, z, (Math.abs(x) % 4 == 0 ? Blocks.DARK_OAK_PLANKS : Blocks.SPRUCE_PLANKS).defaultBlockState()));
                     if (z % 3 == 0) {
                        all.add(new Cell(x, -1, z, Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.X)));
                     }
                     if (z == -2 && Math.abs(x) < 3) {
                        for (int y = 1; y <= 3; y++) {
                           all.add(new Cell(x, y, z, Blocks.BOOKSHELF.defaultBlockState()));
                        }
                     }
                  }
               }
            }
         }
         default -> { // a turret top
            for (int y = -3; y <= 5; y++) {
               double r = y < 0 ? 2.6 : 3.4 * (1 - y / 5.5);
               for (int x = -4; x <= 4; x++) {
                  for (int z = -4; z <= 4; z++) {
                     double d = Math.hypot(x, z);
                     if (d <= r && d > r - 1.5) {
                        boolean hole = y == -2 && (x == 0 || z == 0);
                        if (!hole) {
                           all.add(new Cell(x, y, z, (y >= 0 ? (x + z) % 3 == 0 ? Blocks.WAXED_WEATHERED_CUT_COPPER : Blocks.WAXED_OXIDIZED_CUT_COPPER : y == -1 ? trim(x, y, z) : brick(x, y, z)).defaultBlockState()));
                        }
                     }
                  }
               }
            }
         }
      }
   }
}
