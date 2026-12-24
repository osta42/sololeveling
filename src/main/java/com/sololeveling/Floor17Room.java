package com.sololeveling;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;

/**
 * The Hall of Heirs as blocks (docs/floors/17-hall-of-heirs.md): four terraces and a court, each two blocks higher than
 * the last and each under a vault eight blocks higher. One function, {@link #half}, says how high the floor is; blocks,
 * the rolling crown, the Ninth's train and every creature ask it.
 *
 * <p>The spurs between the bays start 28 blocks from the middle, not 17 as planned: nearer, they would hide every statue
 * but the first pair from the lift, and the level line of heads is what the hall is for.
 */
public final class Floor17Room {
   /** The heirs: x and z of the middle of each plinth, half its width, its height, the figure's height. I is west, II east, and so on. */
   static final int[][] HEIRS = {{-25, 57, 2, 2, 8}, {25, 57, 2, 2, 8}, {-25, 26, 3, 3, 13}, {25, 26, 3, 3, 13}, {-25, -4, 4, 4, 18}, {25, -4, 4, 4, 18}, {-25, -34, 5, 5, 23}, {25, -34, 5, 5, 23}};
   /** The four bays: south edge, north edge, middle, the vault's crown. */
   static final int[][] BAYS = {{73, 43, 57, 32}, {38, 13, 26, 40}, {8, -17, -4, 48}, {-22, -47, -34, 56}};
   /** The side doors' middles. */
   static final int[] DOORS = {71, 46, 16, -14, -44, -56};
   /** How high a throne's back is, by pair. */
   static final int[] BACKS = {4, 6, 8, 10};
   static final int COURT = -51, PLINTH_Z = -84, TOP = 15;
   private static final int SPUR = 28;

   private Floor17Room() {
   }

   // ---------------------------------------------------------------- how high the floor is

   /** The hall floor's height at a row of blocks, in half blocks. */
   public static int half(int z) {
      if (z >= 43) {
         return 0;
      }
      if (z <= COURT) {
         return 16;
      }
      int bay = (42 - z) / 30, in = (42 - z) % 30;
      return bay * 4 + Math.min(4, in + 1);
   }

   /** The height of the hall's own floor along its length. */
   public static double ground(double z) {
      return half((int)Math.floor(z + 0.5)) / 2.0;
   }

   /** The height one stands at: the floor, or the dais, the flight and the last plinth where they are. */
   public static double ground(double x, double z) {
      double g = ground(z), d = Math.hypot(x, z - PLINTH_Z);
      if (d < 6.4) {
         return TOP;
      }
      if (Math.abs(x) <= 2.5 && z < -64.5 && z > -78.6) {
         return 8 + (int)Math.floor(-64 - Math.floor(z + 0.5)) / 2.0;
      }
      if (d < 7.6) {
         return 9;
      }
      double a = Math.abs(x);
      if (a > 13.5 && a < 20.5) {
         for (int[] bay : BAYS) {
            if (Math.abs(z - bay[2]) < 3.5) {
               return a < 15.5 || a > 18.5 || Math.abs(z - bay[2]) > 1.5 ? g + 1 : g + 2;
            }
         }
      }
      return g;
   }

   static double arch(double across, int crown) {
      return crown - 18 + 18 * Math.sqrt(Math.max(0, 1 - across * across / 1369.0));
   }

   static double dome(double r) {
      return 40 + 24 * Math.sqrt(Math.max(0, 1 - r * r / 1369.0));
   }

   private static boolean court(int x, int z) {
      return z <= COURT && Math.abs(x) <= 35 && (z >= -62 || Math.hypot(x, z + 62) <= 35.6);
   }

   private static int roof(int x, int z) {
      return (int)Math.round(z >= -62 ? dome(Math.abs(x)) : dome(Math.hypot(x, z + 62)));
   }

   private static BlockState slab(Block block) {
      return block.defaultBlockState();
   }

   private static BlockState stair(Block block, Direction up, boolean hanging) {
      return block.defaultBlockState().setValue(StairBlock.FACING, up).setValue(StairBlock.HALF, hanging ? Half.TOP : Half.BOTTOM);
   }

   static BlockState light(int level) {
      return Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL, level);
   }

   // ---------------------------------------------------------------- building

   static void build(FloorCanvas c) {
      floors(c);
      for (int i = 0; i < 4; i++) {
         vault(c, i);
         sides(c, i);
      }
      for (int i = 0; i < 3; i++) {
         step(c, i);
      }
      antechamber(c);
      court(c);
      walks(c);
      doors(c);
      heirs(c);
      last(c);
      lights(c);
   }

   /** One row of floor at its height: a whole block, or a slab on one. */
   private static void tread(FloorCanvas c, int x, int z, BlockState whole, BlockState step) {
      int h = half(z), y = h / 2 - 1;
      if ((h & 1) == 0) {
         c.set(x, y, z, whole);
      } else {
         c.set(x, y, z, whole);
         c.set(x, y + 1, z, step);
      }
   }

   private static BlockState square(int x, int z) {
      int a = Math.floorMod(x + 2, 5), b = Math.floorMod(z, 5);
      if (a == 4 || b == 4) {
         return (Sculpt.hash(x, 5, z) < 0.07 ? Blocks.CRACKED_DEEPSLATE_TILES : Blocks.DEEPSLATE_TILES).defaultBlockState();
      }
      boolean light = (Math.floorDiv(x + 2, 5) + Math.floorDiv(z, 5) & 1) == 0;
      return (light ? Blocks.POLISHED_DEEPSLATE : Blocks.POLISHED_BLACKSTONE).defaultBlockState();
   }

   private static void floors(FloorCanvas c) {
      BlockState edge = slab(Blocks.POLISHED_BLACKSTONE_SLAB);
      for (int x = -35; x <= 35; x++) {
         for (int z = -98; z <= 98; z++) {
            boolean ante = z >= 74;
            if (ante ? Math.abs(x) > 14 : z <= COURT && !court(x, z)) {
               continue;
            }
            BlockState whole = square(x, z);
            if (Math.abs(x) <= 3 && z >= -64) {
               whole = Math.abs(x) == 3 ? Blocks.WAXED_CUT_COPPER.defaultBlockState() : Blocks.RED_WOOL.defaultBlockState();
               if ((half(z) & 1) == 1) {
                  whole = Blocks.POLISHED_BLACKSTONE.defaultBlockState();
               }
            }
            tread(c, x, z, whole, edge);
         }
      }
      // rings of brass and marble round the place where nobody stands
      for (int x = -20; x <= 20; x++) {
         for (int z = -104; z <= -64; z++) {
            double d = Math.hypot(x, z - PLINTH_Z);
            if (court(x, z) && Math.abs(x) > 3) {
               if (Math.abs(d - 13.5) < 0.55) {
                  c.set(x, 7, z, Blocks.WAXED_CUT_COPPER);
               } else if (Math.abs(d - 17) < 0.6 || Math.abs(d - 10.5) < 0.55) {
                  c.set(x, 7, z, Blocks.SMOOTH_QUARTZ);
               }
            }
         }
      }
   }

   /** A bay's vault: a wide low barrel under a star of marble ribs. */
   private static void vault(FloorCanvas c, int bay) {
      int south = BAYS[bay][0], north = BAYS[bay][1], crown = BAYS[bay][3];
      double mid = (south + north) / 2.0, far = (south - north) / 2.0;
      for (int x = -35; x <= 35; x++) {
         int y = (int)Math.round(arch(x, crown)), up = Math.abs(x) == 0 ? y : (int)Math.round(arch(Math.abs(x) - 1, crown));
         for (int z = north; z <= south; z++) {
            double off = Math.abs(z - mid) / far, a = Math.abs(x) / 35.0;
            boolean rib = Math.abs(a - off) * 35 < 0.8 || Math.abs(a - (1 - off)) * 35 < 0.8 || Math.abs(z - mid) < 0.8 || x == 0;
            for (int q = y; q <= Math.max(y, up - 1); q++) {
               c.set(x, q, z, rib ? Blocks.SMOOTH_QUARTZ.defaultBlockState() : panel(x, z));
            }
            if (rib) {
               c.set(x, y - 1, z, x == 0 && Math.abs(z - mid) < 0.8 ? Blocks.CHISELED_QUARTZ_BLOCK : Blocks.SMOOTH_QUARTZ);
            }
         }
      }
   }

   private static BlockState panel(int x, int z) {
      return (Sculpt.hash(x, 11, z) < 0.06 ? Blocks.CRACKED_DEEPSLATE_TILES : Blocks.DEEPSLATE_TILES).defaultBlockState();
   }

   /** Where one vault ends and the next, higher one begins: an upright half moon of wall, and in it a window that faces north. */
   private static void step(FloorCanvas c, int i) {
      int north = BAYS[i + 1][0] + 1, low = BAYS[i][3], high = BAYS[i + 1][3];
      moon(c, north, north + 3, low, high, 15, low + 1.4, 6.2);
      for (int side = -1; side <= 1; side += 2) {
         spur(c, side, north, north + 3, low);
      }
   }

   private static void moon(FloorCanvas c, int z, int south, int low, int high, double wide, double foot, double tall) {
      for (int x = -35; x <= 35; x++) {
         int y0 = (int)Math.round(arch(x, low)), y1 = (int)Math.round(high == 64 ? dome(Math.abs(x)) : arch(x, high)), up = Math.abs(x) == 0 ? y0 : (int)Math.round(arch(Math.abs(x) - 1, low));
         // the soffit of the arch below, in marble
         for (int q = z; q <= south; q++) {
            for (int y = y0; y <= Math.max(y0, up - 1); y++) {
               c.set(x, y, q, q == z || q == south ? Blocks.SMOOTH_QUARTZ : Blocks.QUARTZ_BRICKS);
            }
            c.set(x, y0 - 1, q, q == z || q == south ? Blocks.QUARTZ_BRICKS : Blocks.POLISHED_BLACKSTONE_BRICKS);
            c.set(x, y1 + 1, q, Blocks.DEEPSLATE_TILES);
         }
         for (int y = y0 + 1; y <= y1 + 1; y++) {
            face(c, x, y, z, wide, foot, tall, Blocks.DEEPSLATE_BRICKS, y > y0 + 1);
         }
      }
   }

   /** One block of a half moon's face: wall, frame, or window. */
   private static void face(FloorCanvas c, int x, int y, int z, double wide, double foot, double tall, Block wall, boolean open) {
      double u = x / wide, v = (y - foot) / tall, r = Math.hypot(u, v);
      if (v < 0 || r > 1 || !open) {
         boolean frame = v > -1.2 / tall && Math.hypot(x / (wide + 1.6), Math.max(0, y - foot) / (tall + 1.3)) <= 1;
         c.set(x, y, z, frame ? Blocks.SMOOTH_QUARTZ : wall);
         return;
      }
      double a = Math.toDegrees(Math.atan2(v * 0.9, u));
      boolean lead = Math.abs(Math.IEEEremainder(a, 22.5)) * r < 2.1 && r > 0.3 || Math.abs(r - 0.62) < 0.05 || r < 0.12;
      if (lead) {
         c.set(x, y, z, Blocks.POLISHED_BLACKSTONE);
      }
      int petal = (int)Math.floor(a / 22.5);
      double p = Sculpt.hash(x, y, z);
      c.set(x, y, z + 1, r < 0.3 || r > 0.85 && p < 0.5 ? Blocks.WHITE_STAINED_GLASS : r > 0.62 ? (petal & 1) == 0 ? Blocks.PINK_STAINED_GLASS : Blocks.MAGENTA_STAINED_GLASS
         : (petal & 1) == 0 && p < 0.8 ? Blocks.MAGENTA_STAINED_GLASS : Blocks.PINK_STAINED_GLASS);
      c.set(x, y, z + 2, Blocks.OCHRE_FROGLIGHT);
   }

   /** The pier between two bays, standing back from the nave. */
   private static void spur(FloorCanvas c, int side, int z0, int z1, int crown) {
      int g = half(z0) / 2, foot = half(z1 + 1) / 2;
      for (int x = SPUR; x <= 35; x++) {
         int top = (int)Math.round(arch(x, crown));
         for (int z = z0; z <= z1; z++) {
            boolean corner = x == SPUR && (z == z0 || z == z1), shell = x == SPUR || z == z0 || z == z1;
            for (int y = foot; y < top; y++) {
               if (!shell) {
                  continue;
               }
               int k = y - g;
               Block b = k < 2 ? Blocks.POLISHED_BLACKSTONE : k == 2 ? Blocks.CHISELED_POLISHED_BLACKSTONE : corner ? k % 7 == 6 ? Blocks.CHISELED_QUARTZ_BLOCK : Blocks.QUARTZ_PILLAR
                  : k % 9 == 0 ? Blocks.POLISHED_DEEPSLATE : Blocks.DEEPSLATE_BRICKS;
               c.set(side * x, y, z, b);
            }
         }
      }
      // a foot and a capital of brass and marble
      for (int z = z0 - 1; z <= z1 + 1; z++) {
         int f = half(z) / 2;
         if ((half(z) & 1) == 0) {
            c.set(side * (SPUR - 1), f, z, stair(Blocks.POLISHED_BLACKSTONE_STAIRS, side > 0 ? Direction.EAST : Direction.WEST, false));
         }
         int cap = (int)Math.round(arch(SPUR, crown)) - 3;
         c.set(side * (SPUR - 1), cap, z, stair(Blocks.SMOOTH_QUARTZ_STAIRS, side > 0 ? Direction.EAST : Direction.WEST, true));
         c.set(side * (SPUR - 1), cap + 1, z, Blocks.SMOOTH_QUARTZ);
      }
   }

   /** A bay's two long walls: behind each figure a tall dark panel in a marble arch, so it stands clear. */
   private static void sides(FloorCanvas c, int bay) {
      int south = BAYS[bay][0], north = BAYS[bay][1], mid = BAYS[bay][2], crown = BAYS[bay][3], top = (int)Math.round(arch(35, crown)) + 1, g = half(mid) / 2;
      int wide = 5 + bay, tall = top - 3;
      for (int side = -1; side <= 1; side += 2) {
         for (int z = north - 4; z <= south + 1; z++) {
            for (int y = Math.max(0, half(z) / 2 - 1); y <= top; y++) {
               int k = y - g;
               double u = Math.abs(z - mid), arch = tall - wide + Math.sqrt(Math.max(0, wide * wide - u * u));
               boolean in = u <= wide && y <= arch, rim = !in && u <= wide + 1.4 && y <= tall - wide + Math.sqrt(Math.max(0, (wide + 1.4) * (wide + 1.4) - u * u));
               Block b = k < 2 ? Blocks.POLISHED_BLACKSTONE : k == 2 ? Blocks.CHISELED_POLISHED_BLACKSTONE : in ? (u + y) % 6 == 0 && Sculpt.hash(z, y, 3) < 0.25 ? Blocks.POLISHED_BLACKSTONE : Blocks.BLACK_TERRACOTTA
                  : rim ? Blocks.SMOOTH_QUARTZ : k % 9 == 0 ? Blocks.POLISHED_DEEPSLATE : Sculpt.hash(z, y, side) < 0.08 ? Blocks.CRACKED_DEEPSLATE_BRICKS : Blocks.DEEPSLATE_BRICKS;
               c.set(side * 36, y, z, b);
            }
         }
         for (int z = north; z <= south; z++) {
            c.set(side * 35, top - 1, z, stair(Blocks.SMOOTH_QUARTZ_STAIRS, side > 0 ? Direction.EAST : Direction.WEST, true));
         }
      }
   }

   private static void antechamber(FloorCanvas c) {
      for (int z = 74; z <= 99; z++) {
         for (int y = 0; y <= 18; y++) {
            for (int side = -1; side <= 1; side += 2) {
               if (z > 74) {
                  c.set(side * 15, y, z, parlour(z, y));
               }
            }
         }
         for (int x = -14; x <= 14; x++) {
            if (z == 99) {
               for (int y = 0; y <= 18; y++) {
                  c.set(x, y, z, parlour(x, y));
               }
               continue;
            }
            // coffers
            boolean beam = Math.floorMod(x + 2, 6) == 4 || Math.floorMod(z, 6) == 0;
            c.set(x, 18, z, beam ? Blocks.POLISHED_BLACKSTONE : Blocks.DEEPSLATE_TILES);
            if (beam) {
               c.set(x, 17, z, Math.floorMod(x + 2, 6) == 4 && Math.floorMod(z, 6) == 0 ? Blocks.CHISELED_QUARTZ_BLOCK : Blocks.DARK_OAK_PLANKS);
            }
         }
      }
      // the wall the hall begins with, seen on the way home: the arch, and over it the first of the five windows
      for (int x = -35; x <= 35; x++) {
         int top = (int)Math.round(arch(x, 32));
         for (int y = 0; y <= top + 1; y++) {
            double lift = 11.5 + 3.5 * Math.sqrt(Math.max(0, 1 - x * x / 210.0));
            if (Math.abs(x) <= 14 && y <= lift) {
               continue;
            }
            if (Math.abs(x) <= 16 && y <= lift + 1.8 && y < 18) {
               c.set(x, y, 74, y < 2 ? Blocks.POLISHED_BLACKSTONE : Blocks.SMOOTH_QUARTZ);
               continue;
            }
            face(c, x, y, 74, 14, 19.6, 10.6, y < 2 ? Blocks.POLISHED_BLACKSTONE : y == 2 ? Blocks.CHISELED_POLISHED_BLACKSTONE : Blocks.DEEPSLATE_BRICKS, true);
         }
         for (int z = 75; z <= 77; z++) {
            // over the lintel, behind the window
            c.set(x, top + 1, z, Blocks.DEEPSLATE_TILES);
         }
      }
   }

   private static BlockState parlour(int along, int y) {
      Block b = y < 5 ? Math.floorMod(along, 6) == 0 ? Blocks.STRIPPED_DARK_OAK_LOG : Blocks.DARK_OAK_PLANKS : y == 5 ? Blocks.WAXED_EXPOSED_CUT_COPPER : Math.floorMod(along, 6) == 0 ? Blocks.POLISHED_BLACKSTONE
         : Blocks.DEEPSLATE_TILES;
      return b.defaultBlockState();
   }

   private static void court(FloorCanvas c) {
      moon(c, -50, -48, 56, 64, 15, 57.2, 6);
      for (int side = -1; side <= 1; side += 2) {
         spur(c, side, -50, -48, 56);
      }
      for (int x = -37; x <= 37; x++) {
         for (int z = -100; z <= COURT; z++) {
            if (court(x, z)) {
               // the opening the chain comes through
               if (Math.abs(x) <= 2 && Math.abs(z - PLINTH_Z) <= 2) {
                  continue;
               }
               int y = roof(x, z), up = y;
               for (Direction d : Direction.Plane.HORIZONTAL) {
                  int nx = x + d.getStepX(), nz = z + d.getStepZ();
                  if (court(nx, nz)) {
                     up = Math.max(up, roof(nx, nz) - 1);
                  }
               }
               double r = z >= -62 ? Math.abs(x) : Math.hypot(x, z + 62), a = Math.toDegrees(Math.atan2(x, -62 - z)), off = Math.abs(Math.IEEEremainder(a, 22.5)) * Math.PI / 180 * r;
               boolean rib = z < -62 && off < 0.8 || z >= -62 && (x == 0 || z == -62) || Math.abs(r - 24) < 0.7 || Math.abs(r - 11) < 0.6;
               for (int q = y; q <= up; q++) {
                  c.set(x, q, z, rib ? Blocks.SMOOTH_QUARTZ.defaultBlockState() : panel(x, z));
               }
               if (rib) {
                  c.set(x, y - 1, z, Blocks.SMOOTH_QUARTZ);
               }
               continue;
            }
            boolean edge = false;
            for (Direction d : Direction.Plane.HORIZONTAL) {
               edge |= court(x + d.getStepX(), z + d.getStepZ());
            }
            if (!edge) {
               continue;
            }
            int along = z >= -62 ? z : (int)Math.round(Math.toDegrees(Math.atan2(x, -62 - z)) / 1.6);
            for (int y = 7; y <= 47; y++) {
               int k = y - 8;
               Block b = k < 2 ? Blocks.POLISHED_BLACKSTONE : k == 2 ? Blocks.CHISELED_POLISHED_BLACKSTONE : Math.floorMod(along, 14) == 0 ? Blocks.QUARTZ_PILLAR : k == 33 ? Blocks.SMOOTH_QUARTZ
                  : k % 9 == 0 ? Blocks.POLISHED_DEEPSLATE : Blocks.DEEPSLATE_BRICKS;
               c.set(x, y, z, b);
            }
         }
      }
      for (int x = -3; x <= 3; x++) {
         for (int z = PLINTH_Z - 3; z <= PLINTH_Z + 3; z++) {
            boolean wall = Math.abs(x) == 3 || Math.abs(z - PLINTH_Z) == 3;
            for (int y = 57; y <= 64 && wall; y++) {
               c.set(x, y, z, y < 60 ? Blocks.SMOOTH_QUARTZ : Blocks.QUARTZ_BRICKS);
            }
            c.set(x, 65, z, wall || (x & 1) == 0 && (z & 1) == 0 ? Blocks.QUARTZ_BRICKS : Blocks.PEARLESCENT_FROGLIGHT);
         }
      }
   }

   private static void walks(FloorCanvas c) {
      BlockState planks = Blocks.DARK_OAK_PLANKS.defaultBlockState(), step = slab(Blocks.DARK_OAK_SLAB);
      for (int side = -1; side <= 1; side += 2) {
         for (int z = -59; z <= 75; z++) {
            int g = half(z) / 2, top = (half(z) + 1) / 2 + 10;
            boolean end = z == -59 || z == 75, frame = Math.floorMod(z, 8) == 4;
            for (int x = 37; x <= 48; x++) {
               boolean wall = end || x == 37 || x == 48;
               if (!wall) {
                  tread(c, side * x, z, planks, step);
                  c.set(side * x, top, z, frame ? Blocks.STRIPPED_DARK_OAK_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.X) : planks);
                  if (frame && (x == 38 || x == 47)) {
                     c.set(side * x, top - 1, z, stair(Blocks.DARK_OAK_STAIRS, (x == 38) == side > 0 ? Direction.WEST : Direction.EAST, true));
                  }
                  continue;
               }
               for (int y = g - 1; y <= top + (half(z) < 16 ? 1 : 0); y++) {
                  int k = y - g;
                  Block b = frame && !end ? Blocks.STRIPPED_DARK_OAK_LOG : k < 3 ? Blocks.STRIPPED_DARK_OAK_WOOD : k == 3 ? Blocks.WAXED_EXPOSED_CUT_COPPER : Blocks.GRAY_TERRACOTTA;
                  c.set(side * x, y, z, b);
               }
            }
         }
      }
   }

   private static void doors(FloorCanvas c) {
      for (int side = -1; side <= 1; side += 2) {
         for (int door : DOORS) {
            int g = half(door) / 2;
            for (int z = door - 3; z <= door + 3; z++) {
               int u = Math.abs(z - door), top = u == 3 ? -1 : u == 2 ? 4 : 5;
               for (int y = 0; y <= 7; y++) {
                  for (int x = 36; x <= 37; x++) {
                     if (y <= top) {
                        c.air(side * x, g + y, z);
                     } else if (x == 36 && y <= (u == 3 ? 6 : 7)) {
                        c.set(side * x, g + y, z, y == 7 && u == 0 ? Blocks.CHISELED_QUARTZ_BLOCK : Blocks.SMOOTH_QUARTZ);
                     }
                  }
               }
               if (u < 3) {
                  c.set(side * 36, g - 1, z, Blocks.WAXED_CUT_COPPER);
                  c.set(side * 37, g - 1, z, Blocks.DARK_OAK_PLANKS);
               }
            }
         }
      }
   }

   private static void heirs(FloorCanvas c) {
      for (int i = 0; i < HEIRS.length; i++) {
         int[] h = HEIRS[i];
         int g = half(h[1]) / 2, side = h[0] < 0 ? -1 : 1;
         plinth(c, h[0], h[1], g, h[2], h[3]);
         // nobody dashes through the figure
         int thick = h[2] / 3;
         c.fill(h[0] - thick, g + h[3], h[1] - thick, h[0] + thick, g + h[3] + 5, h[1] + thick, Sculpt.WALL);
         dais(c, side, h[1], g, i / 2);
      }
      for (int side = -1; side <= 1; side += 2) {
         plinth(c, side * 25, -64, 8, 5, 6);
         c.fill(side * 25 - 1, 14, -66, side * 25 + 1, 18, -62, Sculpt.WALL);
      }
   }

   private static void plinth(FloorCanvas c, int px, int pz, int g, int wide, int high) {
      for (int x = -wide; x <= wide; x++) {
         for (int z = -wide; z <= wide; z++) {
            boolean edge = Math.max(Math.abs(x), Math.abs(z)) == wide, corner = Math.abs(x) == wide && Math.abs(z) == wide;
            for (int y = 0; y < high; y++) {
               if (y == high - 1 || edge) {
                  c.set(px + x, g + y, pz + z, y == 0 && high > 2 ? Blocks.POLISHED_BLACKSTONE : y == high - 1 ? Blocks.SMOOTH_QUARTZ : corner ? Blocks.QUARTZ_PILLAR : Blocks.QUARTZ_BRICKS);
               }
            }
         }
      }
   }

   /** What a throne stands on: one block up, a step before it, and an unseen seat a block higher still. */
   private static void dais(FloorCanvas c, int side, int mid, int g, int pair) {
      for (int x = 13; x <= 20; x++) {
         for (int z = mid - 4; z <= mid + 4; z++) {
            boolean rim = x == 13 || Math.abs(z - mid) == 4;
            if (rim) {
               c.set(side * x, g, z, slab(Blocks.POLISHED_BLACKSTONE_SLAB));
            } else {
               c.set(side * x, g, z, x == 14 || x == 20 || Math.abs(z - mid) == 3 ? Blocks.SMOOTH_QUARTZ : Blocks.POLISHED_BLACKSTONE);
            }
         }
      }
      for (int z = mid - 1; z <= mid + 1; z++) {
         c.set(side * 15, g + 1, z, slab(Blocks.DARK_OAK_SLAB));
         for (int x = 16; x <= 18; x++) {
            c.set(side * x, g + 1, z, Blocks.DARK_OAK_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.DOUBLE));
         }
         c.fill(side * 19, g + 1, z, side * 19, g + 4, z, Sculpt.WALL);
      }
   }

   /** The last plinth, its foot, and the flight up to it. */
   private static void last(FloorCanvas c) {
      for (int x = -8; x <= 8; x++) {
         for (int z = -8; z <= 8; z++) {
            double d = Math.hypot(x, z);
            int wz = PLINTH_Z + z;
            if (d <= 6.4) {
               for (int y = 8; y < TOP; y++) {
                  if (y == TOP - 1 || d > 5.2) {
                     c.set(x, y, wz, y == TOP - 1 ? Math.abs(d - 4.4) < 0.5 ? Blocks.WAXED_CUT_COPPER : Blocks.SMOOTH_QUARTZ : y == 9 || y == 13 ? Blocks.SMOOTH_QUARTZ : Blocks.QUARTZ_PILLAR);
                  }
               }
            } else if (d <= 7.6) {
               c.set(x, 8, wz, Blocks.POLISHED_BLACKSTONE);
            }
         }
      }
      for (int k = 1; k <= 14; k++) {
         int z = -64 - k, y = 8 + k / 2;
         for (int x = -2; x <= 2; x++) {
            for (int q = 8; q < y; q++) {
               if (q == y - 1 || Math.abs(x) == 2) {
                  c.set(x, q, z, Blocks.SMOOTH_QUARTZ);
               }
            }
            if ((k & 1) == 1) {
               c.set(x, y, z, Blocks.SMOOTH_QUARTZ_SLAB);
            }
         }
      }
   }

   private static void lit(FloorCanvas c, int x, int y, int z, int level) {
      if (c.empty(x, y, z)) {
         c.set(x, y, z, light(level));
      }
   }

   private static void lights(FloorCanvas c) {
      // all ground that can be walked on
      for (int z = -96; z <= 96; z += 7) {
         int y = (half(z) + 1) / 2 + 4;
         for (int x = -28; x <= 28; x += 7) {
            if (z >= 74 ? Math.abs(x) <= 14 : z > COURT || court(x, z)) {
               lit(c, x, y, z, 9);
            }
         }
      }
      for (int side = -1; side <= 1; side += 2) {
         for (int z = -54; z <= 74; z += 16) {
            lit(c, side * 46, (half(z) + 1) / 2 + 6, z, 11);
            lit(c, side * 42, (half(z + 8) + 1) / 2 + 3, z + 8, 7);
         }
      }
      // the windows' light on every figure: from the south and from above, and before the face
      for (int[] h : HEIRS) {
         int g = half(h[1]) / 2 + h[3], side = h[0] < 0 ? -1 : 1, off = h[2] + 2;
         for (int y = g + 2; y <= g + h[4] + 3; y += 7) {
            lit(c, h[0] - side * off, y, h[1], 12);
            lit(c, h[0] - side * (off - 1), y + 3, h[1] + off, 12);
            lit(c, h[0] - side * (off - 1), y + 3, h[1] - off, 11);
         }
         lit(c, h[0], g + h[4] + 3, h[1] - off, 13);
      }
      for (int x = -24; x <= 24; x += 8) {
         lit(c, x, 30, -59, 12);
         lit(c, x, 46, -60, 12);
         lit(c, x, 32, -70, 11);
      }
      // candles along the runner
      for (int z : Floor17.CANDLES) {
         for (int side = -1; side <= 1; side += 2) {
            int g = half(z) / 2;
            c.set(side * 9, g, z, Sculpt.WALL);
            c.set(side * 9, g + 1, z, Sculpt.WALL);
            c.set(side * 9, g + 5, z, light(14));
         }
      }
      // what falls through the opening
      for (int y = TOP + 3; y < 62; y += 5) {
         lit(c, 0, y, PLINTH_Z, 15);
      }
      // before the windows
      for (int[] w : new int[][] {{73, 23}, {38, 34}, {8, 42}, {-22, 50}, {-51, 58}}) {
         for (int x = -8; x <= 8; x += 8) {
            lit(c, x, w[1], w[0], 14);
         }
      }
      // the great curtain, from below
      for (int a = -60; a <= 60; a += 24) {
         int x = (int)Math.round(Math.sin(Math.toRadians(a)) * 29), z = -62 - (int)Math.round(Math.cos(Math.toRadians(a)) * 29);
         lit(c, x, 14, z, 11);
         lit(c, x, 28, z, 10);
      }
   }
}
