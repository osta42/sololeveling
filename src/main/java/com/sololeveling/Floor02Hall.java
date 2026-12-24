package com.sololeveling;

import static com.sololeveling.Sculpt.v;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;

/** Floor 2's hall, block by block and fitting by fitting: the plan's section 2. The ward itself comes from {@link Floor02Ward}. */
final class Floor02Hall {
   /** Bays with beds. */
   static final int[] WARDS = {2, 3, 4, 7, 8, 9, 12, 13, 14};
   /** Beds whose front curtain is a thing of its own, because someone lies there or the Sister may use it: bay, 0 for its south bed and 1 for its north one, side. */
   static final int[][] SLEEPERS = {{3, 0, -1}, {4, 0, 1}, {4, 1, -1}, {7, 1, -1}, {8, 0, 1}, {9, 1, -1}, {12, 0, 1}, {13, 1, -1}};
   /** Loose cots in the second ward: x and z of their middles. */
   static final double[][] COTS = {{5.5, 13}, {-5.5, 9.5}, {5.5, 1.5}, {-5.5, -2.5}, {5.5, -10.5}, {-5.5, -14.5}};
   static final double STATION = 29.5;

   private Floor02Hall() {
   }

   /** The lowest z of a bay, counted from the lift. */
   static int lo(int bay) {
      return 78 - 12 * (bay - 1);
   }

   static int bayAt(double z) {
      return Math.clamp(15 - Math.floorDiv((int)Math.floor(z + 0.5) + 90, 12), 1, 15);
   }

   static boolean ward(int bay) {
      return bay >= 2 && bay <= 4 || bay >= 7 && bay <= 9 || bay >= 12 && bay <= 14;
   }

   /** The middle of a bed's cubicle along the ward; {@code north} 1 for the bay's northern one. */
   static double bed(int bay, int north) {
      return lo(bay) + (north == 1 ? 2.5 : 8.5);
   }

   static int number(int bay, int north, int side) {
      return 200 + bay * 4 + (side > 0 ? 2 : 0) + north;
   }

   static boolean missing(int bay, int side) {
      return bay == 14 && side < 0;
   }

   /** The front curtain is a thing of its own. */
   static boolean loose(int bay, int north, int side) {
      if (bay >= 12) {
         return !missing(bay, side);
      }
      for (int[] s : SLEEPERS) {
         if (s[0] == bay && s[1] == north && s[2] == side) {
            return true;
         }
      }
      return false;
   }

   /** The cubicle whose curtain was torn off long ago. */
   private static boolean torn(int bay, int north, int side) {
      return bay == 4 && north == 1 && side > 0;
   }

   // ---------------------------------------------------------------- blocks

   private static BlockState slab(Block block) {
      return block.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.BOTTOM);
   }

   static void build(FloorCanvas c) {
      for (int bay : WARDS) {
         Floor02Ward.bay(c, 0, lo(bay), 0);
      }
      crossing(c);
      wash(c);
      board(c);
      lobby(c);
      caps(c);
      rooms(c);
      for (double[] cot : COTS) {
         int x = (int)Math.floor(cot[0]), z = (int)Math.round(cot[1] - .5);
         for (int i = 0; i < 2; i++) {
            c.set(x + i, 0, z, Sculpt.WALL);
            c.set(x + i, 0, z + 1, Sculpt.WALL);
         }
      }
      for (int bay = 2; bay <= 14; bay++) {
         lamp(c, bay);
      }
      // no bed stands where the king's was
      c.clear(-12, 0, lo(14) + 1, -10, 0, lo(14) + 10);
      c.set(-10, 0, lo(14) + 1, Floor02Ward.light(11));
      c.set(-10, 0, lo(14) + 10, Floor02Ward.light(11));
   }

   /** Where a ward lamp's light stands: over the runner, and level with the four beds. */
   static int[][] lampLights(int bay) {
      int z = lo(bay);
      return new int[][] {{0, 3, z + 6, 15}, {0, 9, z + 6, 14}, {6, 3, z + 3, 14}, {6, 3, z + 8, 14}, {-6, 3, z + 3, 14}, {-6, 3, z + 8, 14}};
   }

   private static void lamp(FloorCanvas c, int bay) {
      for (int[] l : lampLights(bay)) {
         c.set(l[0], l[1], l[2], Floor02Ward.light(l[3]));
      }
   }

   /** What closes the ends of the walks, the upper tier and the nave wherever a row of bays ends. */
   private static void caps(FloorCanvas c) {
      for (int[] end : new int[][] {{78, 1}, {42, 0}, {17, 0}, {-18, 0}, {-43, 0}, {-78, 1}}) {
         int z = end[0];
         for (int s = -1; s <= 1; s += 2) {
            for (int x = 14; x <= 22; x++) {
               for (int y = 0; y <= 16; y++) {
                  boolean walk = x >= 16 && x <= 21 && y < 7;
                  if (y >= 8 && x > 15 || end[1] == 1 && walk) {
                     int at = end[1] == 1 ? z == 78 ? 78 : -79 : z;
                     c.set(s * x, y, at, walk && y < 3 ? Sculpt.OAK : Sculpt.DEEP);
                  }
               }
            }
         }
      }
   }

   private static void crossing(FloorCanvas c) {
      int z0 = 18, z1 = 41;
      Floor02Ward.vault(c, 0, 18);
      Floor02Ward.vault(c, 0, 30);
      for (int z = z0; z <= z1; z++) {
         for (int x = -30; x <= 30; x++) {
            int ax = Math.abs(x);
            double r = Math.hypot(x, z - STATION);
            Sculpt.Mat floor = r > 6.4 && r < 9.6 || r >= 9.6 && ax <= 2 ? Sculpt.RED : r > 5.6 && r < 10.5 || r >= 10.5 && ax == 3 ? Sculpt.BRASS : (Math.floorDiv(x, 3) + Math.floorDiv(z, 3) & 1) == 0 ? Sculpt.PALE : Sculpt.DTILE;
            c.set(x, -1, z, floor);
         }
         double t = Math.min(1, Math.abs(z - STATION) / 11.7), before = Math.min(1, Math.max(0, Math.abs(z - STATION) - 1) / 11.7);
         int arm = (int)Math.floor(8 + 8.5 * Math.sqrt(1 - t * t)), top = (int)Math.floor(8 + 8.5 * Math.sqrt(1 - before * before)) + 1;
         boolean jamb = z == z0 || z == z1;
         for (int s = -1; s <= 1; s += 2) {
            for (int x = 14; x <= 30; x++) {
               boolean nave = x <= 15, walk = x >= 16 && x <= 21;
               if (x == 30) {
                  for (int y = 0; y <= 18; y++) {
                     double w = Math.hypot((z - STATION) / 6.5, Math.max(0, y - 9) / 5.5);
                     boolean frame = y >= 2 && w > .86 && w < 1.12 || y == 2 && Math.abs(z - STATION) < 7, blind = y > 2 && w <= .86, mull = blind && (Math.abs(z - STATION) < 1 || y == 9);
                     c.set(s * x, y, z, y < 2 ? Sculpt.OAK : frame || mull ? Sculpt.PALE : blind ? Sculpt.ROCKM : Sculpt.TUFF);
                  }
                  continue;
               }
               if (jamb) {
                  for (int y = 0; y <= 17; y++) {
                     if (!walk || y >= 7) {
                        c.set(s * x, y, z, nave ? Sculpt.PALE : y == 7 ? Sculpt.OLDBRASS : y < 3 ? Sculpt.OAK : Sculpt.TUFF);
                     }
                  }
                  continue;
               }
               boolean rib = x % 5 == 4 || z == 29 || z == 30;
               for (int y = arm + (rib || nave ? 0 : 1); y <= (nave ? 17 : Math.max(arm + 1, top + 1)); y++) {
                  c.set(s * x, y, z, nave && y < arm + 2 || rib && y < arm + 1 ? Sculpt.PALE : y == 17 ? Sculpt.OLDBRASS : nave ? Sculpt.TUFF : Sculpt.DEEP);
               }
            }
            // the frame stands out before the blind window
            for (int y = 2; y <= 15; y++) {
               double w = Math.hypot((z - STATION) / 6.5, Math.max(0, y - 9) / 5.5);
               if (w > .92 && w < 1.12) {
                  c.set(s * 29, y, z, Sculpt.PALE);
               }
            }
         }
      }
      for (int s = -1; s <= 1; s += 2) {
         for (int x = 9; x <= 27; x += 6) {
            for (int z = 21; z <= 39; z += 6) {
               c.set(s * x, 0, z, Floor02Ward.light(12));
            }
         }
         for (int z = 18; z <= 41; z += 3) {
            if (Math.abs(z - STATION) > 6.5) {
               c.set(s * 3, 0, z, Floor02Ward.light(11));
            }
         }
         for (int z = 24; z <= 36; z += 6) {
            c.set(s * 29, 8, z, Floor02Ward.light(9));
            c.set(s * 6, 0, z, Floor02Ward.light(11));
         }
      }
      c.set(0, 0, 22, Floor02Ward.light(12));
      c.set(0, 0, 37, Floor02Ward.light(12));
      c.set(0, 1, 30, Floor02Ward.light(12));
      // the nurses' station: a ring desk with a stove in it
      for (int x = -6; x <= 6; x++) {
         for (int z = 23; z <= 36; z++) {
            double r = Math.hypot(x, z - STATION);
            if (r < 5.7 && r > 3.9) {
               c.set(x, 0, z, Blocks.DARK_OAK_PLANKS);
               c.set(x, 1, z, slab(Blocks.WAXED_CUT_COPPER_SLAB));
            } else if (r <= 3.9) {
               c.set(x, -1, z, Sculpt.OAK);
            }
         }
      }
      // the stove in it; nothing here is higher than two, or it would hide the board from the lift
      c.set(0, 0, 29, Sculpt.WALL);
      c.set(0, 0, 30, Sculpt.WALL);
   }

   private static void wash(FloorCanvas c) {
      for (int z = -42; z <= -19; z++) {
         int from = z + 42, south = -19 - z, near = Math.min(from, south);
         for (int x = -21; x <= 21; x++) {
            int ax = Math.abs(x);
            Object top = ax <= 2 ? Sculpt.RED : ax == 3 ? Sculpt.BRASS : null;
            if (near < 3) {
               // four half steps down
               c.set(x, -3, z, Sculpt.DEEP);
               c.set(x, -2, z, near == 2 ? slab(Blocks.POLISHED_DIORITE_SLAB) : Blocks.POLISHED_DIORITE.defaultBlockState());
               if (near == 0) {
                  c.set(x, -1, z, slab(Blocks.POLISHED_DIORITE_SLAB));
               }
            } else if (top != null) {
               c.set(x, -3, z, (Sculpt.Mat)top);
            } else {
               c.set(x, -3, z, ax == 8 || ax == 14 ? Blocks.WAXED_WEATHERED_CUT_COPPER : Blocks.POLISHED_DIORITE);
            }
         }
         int k = (z + 42) % 12;
         boolean pier = k == 0 || k == 11;
         for (int s = -1; s <= 1; s += 2) {
            for (int y = -3; y <= 7; y++) {
               c.set(s * 22, y, z, tile(y, z, k));
            }
            for (int x = 14; x <= 15; x++) {
               for (int y = -2; y <= 17; y++) {
                  int arch = 4 + (int)Math.round(2.6 * Math.sqrt(Math.max(0, 1 - Math.pow((k - 5.5) / 5, 2))));
                  if (pier || y > arch) {
                     c.set(s * x, y, z, y == 8 || y == 17 ? Sculpt.OLDBRASS : y > 8 ? pier ? Sculpt.PALE : Sculpt.TUFF : null);
                     if (y < 8) {
                        c.set(s * x, y, z, tile(y, z, k));
                     }
                  }
               }
               // blind arches over them, where the wards have their upper tier
               if (x == 14 && k >= 2 && k <= 9) {
                  for (int y = 10; y <= 14; y++) {
                     if (y < 14 || k > 3 && k < 8) {
                        c.air(s * x, y, z);
                        c.set(s * 15, y, z, y == 10 ? Sculpt.PALE : Sculpt.ROCKM);
                     }
                  }
               }
            }
            for (int x = 16; x <= 21; x++) {
               c.set(s * x, 7, z, pier ? Blocks.POLISHED_DIORITE : Blocks.CALCITE);
            }
            if (pier) {
               for (int y = -2; y <= 19; y++) {
                  c.set(s * 13, y, z, y < 8 ? Blocks.POLISHED_DIORITE : Blocks.POLISHED_TUFF);
               }
            }
         }
      }
      Floor02Ward.vault(c, 0, -30);
      Floor02Ward.vault(c, 0, -42);
      for (int s = -1; s <= 1; s += 2) {
         for (int z = -36; z <= -24; z += 6) {
            // the tubs can be stood behind
            for (int x = 10; x <= 12; x++) {
               c.set(s * x, -2, z, Sculpt.WALL);
               c.set(s * x, -2, z - 1, Sculpt.WALL);
            }
            for (int x = 6; x <= 18; x += 6) {
               c.set(s * x, -2, x == 12 ? z + 2 : z, Floor02Ward.light(12));
            }
            c.set(s * 3, -2, z, Floor02Ward.light(12));
            c.set(s * 21, 3, z, Floor02Ward.light(14));
         }
         for (int x : new int[] {3, 9, 15, 20}) {
            for (int z : new int[] {-20, -41}) {
               if (c.empty(s * x, 1, z)) {
                  c.set(s * x, 1, z, Floor02Ward.light(12));
               }
            }
         }
      }
   }

   private static Object white(int y, int z, int k) {
      return k == 0 || k == 11 ? Blocks.POLISHED_DIORITE : y == 4 ? Blocks.WHITE_GLAZED_TERRACOTTA : y < -1 ? Blocks.WAXED_WEATHERED_CUT_COPPER : Sculpt.hash(z, y, 3) < .22 ? Blocks.DIORITE : Blocks.CALCITE;
   }

   private static Block tile(int y, int z, int k) {
      return (Block)white(y, z, k);
   }

   private static void board(FloorCanvas c) {
      Floor02Ward.vault(c, 0, -90);
      for (int z = -90; z <= -79; z++) {
         int step = -79 - z;
         for (int x = -14; x <= 14; x++) {
            int ax = Math.abs(x);
            c.set(x, -1, z, Sculpt.DEEP);
            if (step == 0) {
               c.set(x, 0, z, slab(Blocks.POLISHED_TUFF_SLAB));
            } else if (step <= 2) {
               c.set(x, 0, z, ax <= 2 ? Sculpt.RED : ax == 3 ? Sculpt.BRASS : Sculpt.PALE);
               if (step == 2) {
                  c.set(x, 1, z, slab(Blocks.POLISHED_TUFF_SLAB));
               }
            } else {
               c.set(x, 0, z, Sculpt.DEEP);
               c.set(x, 1, z, step == 3 ? Sculpt.BRASS : ax <= 2 && step < 8 ? Sculpt.RED : ax == 3 && step < 8 || step == 8 && ax <= 3 ? Sculpt.BRASS : (x + z & 1) == 0 ? Sculpt.PALE : Sculpt.DTILE);
            }
         }
         int k = z + 90;
         for (int s = -1; s <= 1; s += 2) {
            for (int y = 0; y <= 18; y++) {
               boolean pier = k % 4 == 3;
               c.set(s * 15, y, z, y == 17 ? Sculpt.OLDBRASS : pier ? Sculpt.PALE : y < 7 ? Sculpt.OAK : Sculpt.TUFF);
               if (pier && y < 18) {
                  c.set(s * 14, y, z, y == 16 ? Blocks.CHISELED_TUFF_BRICKS : Blocks.POLISHED_TUFF);
               }
            }
         }
      }
      for (int x = -15; x <= 15; x++) {
         for (int y = 0; y <= 29; y++) {
            c.set(x, y, -91, Math.abs(x) < 12 && y < 22 ? Sculpt.OAK : Sculpt.DEEP);
         }
      }
      for (int x = -12; x <= 12; x += 4) {
         c.set(x, 2, -87, Floor02Ward.light(12));
         c.set(x, 2, -82, Floor02Ward.light(11));
         c.set(x, 12, -86, Floor02Ward.light(9));
      }
   }

   private static void lobby(FloorCanvas c) {
      for (int z = 79; z <= 89; z++) {
         for (int x = -10; x <= 10; x++) {
            int ax = Math.abs(x);
            c.set(x, -1, z, Math.hypot(x, z - 84) < 3.9 ? Sculpt.OLDBRASS : ax <= 2 && z < 81 ? Sculpt.RED : (x + z & 1) == 0 ? Sculpt.PALE : Sculpt.DTILE);
            boolean beam = z % 4 == 0 || ax == 5;
            if (Math.hypot(x, z - 84) >= 2.6) {
               c.set(x, 11, z, Sculpt.SPRUCE);
               if (beam && Math.hypot(x, z - 84) > 3.4) {
                  c.set(x, 10, z, Sculpt.OAK);
               }
            }
         }
         for (int s = -1; s <= 1; s += 2) {
            for (int y = 0; y <= 11; y++) {
               c.set(s * 11, y, z, z % 4 == 0 ? Sculpt.PALE : y < 4 ? Sculpt.OAK : y == 4 ? Sculpt.OLDBRASS : Sculpt.TUFF);
            }
         }
      }
      // the shaft over the car
      for (int x = -4; x <= 4; x++) {
         for (int z = 80; z <= 88; z++) {
            double r = Math.hypot(x, z - 84);
            for (int y = 11; y <= 24; y++) {
               if (r >= 2.6 && r < 4.1 && y > 11) {
                  c.set(x, y, z, y % 5 == 0 ? Sculpt.OLDBRASS : Sculpt.BLACK);
               }
            }
            if (r < 4.1) {
               c.set(x, 25, z, Sculpt.BLACK);
            }
         }
      }
      for (int x = -11; x <= 11; x++) {
         for (int y = 0; y <= 11; y++) {
            c.set(x, y, 90, y < 4 ? Sculpt.OAK : y == 4 ? Sculpt.OLDBRASS : Sculpt.TUFF);
         }
      }
      c.set(0, 1, 88, Floor02Ward.light(13));
      // the wall between, its doorway 9 wide and 10 high under an arch
      for (int x = -22; x <= 22; x++) {
         int ax = Math.abs(x);
         c.set(x, -1, 78, ax <= 2 ? Sculpt.RED : ax <= 4 ? Sculpt.BRASS : Sculpt.PALE);
         for (int y = 0; y <= 29; y++) {
            if (ax > 15 && y > 16 || y < 10 && ax <= 4 && !(y == 9 && ax == 4)) {
               continue;
            }
            boolean frame = ax <= 6 && y <= 11;
            c.set(x, y, 78, frame ? ax == 5 || y >= 10 && ax < 6 ? Sculpt.OLDBRASS : Sculpt.PALE : y < 4 ? Sculpt.OAK : y == 4 ? Sculpt.OLDBRASS : Sculpt.TUFF);
         }
      }
      for (int s = -1; s <= 1; s += 2) {
         c.set(s * 10, 6, 82, Blocks.WALL_TORCH.defaultBlockState().setValue(net.minecraft.world.level.block.WallTorchBlock.FACING, s > 0 ? net.minecraft.core.Direction.WEST : net.minecraft.core.Direction.EAST));
         c.set(s * 10, 6, 86, Blocks.WALL_TORCH.defaultBlockState().setValue(net.minecraft.world.level.block.WallTorchBlock.FACING, s > 0 ? net.minecraft.core.Direction.WEST : net.minecraft.core.Direction.EAST));
         c.set(s * 7, 1, 81, Floor02Ward.light(13));
         c.set(s * 7, 1, 87, Floor02Ward.light(13));
         c.set(s * 3, 1, 79, Floor02Ward.light(11));
         c.set(s * 4, 1, 84, Floor02Ward.light(13));
         c.set(s * 2, 0, 79, Floor02Ward.light(11));
         c.set(s * 9, 1, 84, Floor02Ward.light(11));
      }
   }

   /** The side rooms: 7 deep and 8 along the ward. */
   private static void rooms(FloorCanvas c) {
      for (int[] r : new int[][] {{3, -1}, {3, 1}, {8, -1}, {8, 1}, {13, 1}}) {
         int lo = lo(r[0]), s = r[1];
         boolean cell = r[0] == 13, wet = r[0] == 3 && s > 0;
         for (int z = lo + 1; z <= lo + 10; z++) {
            boolean ez = z == lo + 1 || z == lo + 10;
            for (int x = 22; x <= 30; x++) {
               boolean ex = x == 30;
               if (x > 22) {
                  c.set(s * x, -1, z, wet ? (x + z & 1) == 0 ? Blocks.POLISHED_DIORITE : Blocks.POLISHED_DEEPSLATE : cell ? Blocks.BROWN_WOOL : (x & 1) == 0 ? Blocks.SPRUCE_PLANKS : Blocks.DARK_OAK_PLANKS);
                  c.set(s * x, 5, z, x % 3 == 2 ? Sculpt.OAK : Sculpt.SPRUCE);
                  if (ez || ex) {
                     for (int y = 0; y < 5; y++) {
                        c.set(s * x, y, z, wet ? y < 3 ? Blocks.CALCITE : Blocks.DEEPSLATE_BRICKS : cell ? (y & 1) == 0 ? Blocks.BROWN_WOOL : Blocks.STRIPPED_SPRUCE_LOG : y < 2 ? Blocks.DARK_OAK_PLANKS : Blocks.TUFF_BRICKS);
                     }
                  }
               } else if (z == lo + 5 || z == lo + 6) {
                  for (int y = 0; y < 3; y++) {
                     c.air(s * x, y, z);
                     if (cell) {
                        c.set(s * x, y, z, y == 1 ? Blocks.IRON_BARS : Blocks.WAXED_EXPOSED_CUT_COPPER);
                     }
                  }
                  c.set(s * x, -1, z, Sculpt.PALE);
               }
            }
         }
         c.set(s * 26, 4, lo + 5, Blocks.LANTERN.defaultBlockState().setValue(net.minecraft.world.level.block.LanternBlock.HANGING, true));
         c.set(s * 24, 1, lo + 3, Floor02Ward.light(14));
         c.set(s * 28, 1, lo + 8, Floor02Ward.light(14));
      }
      // shelves to the ceiling in the linen store, sinks in the sluice
      int lo = lo(3);
      for (int z = lo + 2; z <= lo + 9; z++) {
         for (int y = 0; y < 5; y++) {
            c.set(-29, y, z, y % 2 == 0 ? Sculpt.hash(z, y, 8) < .7 ? Blocks.WHITE_WOOL : Blocks.LIGHT_GRAY_WOOL : Blocks.SPRUCE_PLANKS);
         }
         if (z != lo + 5 && z != lo + 6) {
            c.set(29, 0, z, Blocks.CALCITE);
            c.set(29, 1, z, slab(Blocks.POLISHED_DIORITE_SLAB));
         }
      }
      lo = lo(8);
      for (int z = lo + 5; z <= lo + 6; z++) {
         c.set(-26, 0, z, Sculpt.WALL);
      }
      c.set(26, 0, lo + 3, Sculpt.WALL);
      c.set(27, 0, lo + 3, Sculpt.WALL);
      lo = lo(13);
      for (int x = 26; x <= 28; x++) {
         c.set(x, 0, lo + 3, Sculpt.WALL);
      }
   }

   // ---------------------------------------------------------------- the fittings, drawn whole

   /** Bones: {@code b<bay>} a bay's fittings, {@code f<bay>} those too fine for afar, {@code l<bay>} its lamp, {@code x} what is never far enough to hide. */
   static void hall(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("x", "root", v(0, 0, 0));
      for (int bay : WARDS) {
         s.blocksAt(0, 0, 0, 0);
         double mid = lo(bay) + 5.5;
         s.bone("b" + bay, "root", v(0, 0, mid));
         s.bone("f" + bay, "root", v(0, 0, mid));
         for (int side = -1; side <= 1; side += 2) {
            if (missing(bay, side)) {
               kings(s, bay);
               continue;
            }
            for (int north = 0; north < 2; north++) {
               double z = bed(bay, north);
               int number = number(bay, north, side);
               Floor02Ward.cubicle(s, z, side, number, (number + bay) % 3 == 0, false, "b" + bay, "f" + bay);
               if (loose(bay, north, side)) {
                  continue;
               }
               s.at(side * Floor02Ward.FRONT, 0, z, side * -90.0, 1);
               String id = bay + (side < 0 ? "w" : "e") + north;
               if (torn(bay, north, side)) {
                  // two folds still hang, the rest lies on the floor
                  s.bone("b" + bay, "root", null);
                  s.bar(v(-27.5, 46.8, 0), v(-28.4, 14, .6), v(1, 0, 0), 9, 1.2, Floor02Ward.LIT);
                  s.bar(v(-20, 46.8, -1), v(-22.6, 27, .4), v(.9, .2, 0), 8, 1.4, Floor02Ward.LIT);
                  for (int i = 0; i < 5; i++) {
                     s.bar(v(-18 + i * 7, .7 + (i & 1) * .6, 3 + 4 * Sculpt.hash(i, 1, 1)), v(-8 + i * 7, 1 + (i & 1) * .7, 9 - 6 * Sculpt.hash(i, 2, 1)), v(0, 0, 1), 9 - i, 1.2, Sculpt.LINEN);
                  }
                  continue;
               }
               Floor02Ward.front(s, "c" + id, "b" + bay, false, number);
               Floor02Ward.lying(s, "p" + id, "b" + bay);
               if (bay >= 7 && bay <= 9) {
                  Floor02Ward.standing(s, "q" + id, "b" + bay, number);
               }
            }
         }
         tier(s, bay);
      }
      for (int bay = 2; bay <= 14; bay++) {
         Floor02Ward.wardLamp(s, "l" + bay, 0, lo(bay) + 5.5);
      }
      s.bone("x", "root", null);
      lights(s);
      things(s);
   }

   private static void lights(SculptProps s) {
      for (int bay = 2; bay <= 14; bay++) {
         s.bone(ward(bay) ? "b" + bay : "x", "root", null);
         for (int k = 0; k < 12; k += 3) {
            double z = lo(bay) + k;
            if ((bay == 5 || bay == 6) && Math.abs(z - STATION) < 6.6 || bay == 10 && k > 7 || bay == 11 && k < 4) {
               continue;
            }
            for (int side = -1; side <= 1; side += 2) {
               Floor02Ward.floorLight(s, side * 3, bay == 10 || bay == 11 ? -2 : 0, z);
            }
         }
      }
      s.bone("x", "root", null);
      for (int side = -1; side <= 1; side += 2) {
         for (int x = 9; x <= 27; x += 6) {
            for (int z = 21; z <= 39; z += 6) {
               Floor02Ward.floorLight(s, side * x, 0, z);
            }
         }
         for (int z = 24; z <= 36; z += 6) {
            Floor02Ward.floorLight(s, side * 6, 0, z);
         }
         for (int z = -36; z <= -24; z += 6) {
            Floor02Ward.floorLight(s, side * 6, -2, z);
            Floor02Ward.floorLight(s, side * 18, -2, z);
         }
      }
      for (int x = -12; x <= 12; x += 4) {
         Floor02Ward.floorLight(s, x, 2, -87);
      }
   }

   /** The upper tier: lit, shut, never reached. In one of each ward someone stands. */
   private static void tier(SculptProps s, int bay) {
      for (int side = -1; side <= 1; side += 2) {
         for (int north = 0; north < 2; north++) {
            double z = bed(bay, north);
            s.at(side * 16.2, 9, z, side * -90.0, 1);
            s.bone("b" + bay, "root", null);
            for (int i = 0; i < 8; i++) {
               double x = -28 + i * 8, out = (i & 1) * 2 - 1;
               s.bar(v(x, 46.6, out * .4), v(x + 1.4 * (Sculpt.hash(i, bay, side + 3) - .5), 4, out), v(1, 0, 0), 9.2, 1.4 + (i & 1) * .3, Floor02Ward.FAR);
            }
            s.limb(v(-34, 48, 0), v(34, 48, 0), 1.6, Sculpt.OLDBRASS);
            s.box(-32, 3.4, -1.9, 32, 5.4, 1.9, Floor02Ward.HEM);
            if (north == 0 && side > 0 && (bay == 3 || bay == 8 || bay == 13)) {
               Floor02Ward.standing(s, "u" + bay, "b" + bay, bay);
            }
         }
         // a rail before the arch
         s.bone("f" + bay, "root", null);
         s.at(side * 14, 9, lo(bay) + 5.5, side * -90.0, 1);
         s.limb(v(-78, 15, 5), v(78, 15, 5), 1.6, Sculpt.OLDBRASS);
         for (int i = 0; i < 14; i++) {
            s.limb(v(-78 + i * 12, 0, 5), v(-78 + i * 12, 15, 5), .8, Sculpt.IRON);
         }
      }
   }

   /** Where bed 1 stood: a rail twice as long, red cloth, nothing in it, and the marks of its castors. */
   private static void kings(SculptProps s, int bay) {
      double mid = lo(bay) + 5.5;
      s.bone("b" + bay, "root", null);
      s.at(-Floor02Ward.FRONT, 0, mid, 90, 1);
      Floor02Ward.rail(s, 80, 96);
      for (int e = -1; e <= 1; e += 2) {
         for (int i = 0; i < 11; i++) {
            double at = -10 - i * 8, out = (i & 1) * 1.7 - .8;
            s.bar(v(e * (80 + out * .5), 46.6, at), v(e * (80 + out), 6, at + .7), v(0, 0, 1), 8.8, 1.1 + (i & 1) * .3, Floor02Ward.KING);
         }
         // drawn back to both ends, as for someone carried out
         for (int i = 0; i < 6; i++) {
            double x = e * (77 - i * 2.4), out = (i & 1) * 4 - 2;
            s.bar(v(x, 46.8, out * .4), v(x + e * .6, 5.6, out), v(0, 0, 1), 5.6, 1.5, Floor02Ward.KING);
         }
         // four castors' marks, going north
         s.box(e * 9 - .8, .02, -76, e * 9 + .8, .3, -44, Floor02Ward.INK);
         s.bar(v(e * 9, .22, -44), v(30 + e * 8, .24, -20), v(0, 0, 1), 1.6, .3, Floor02Ward.INK);
         s.bar(v(30 + e * 8, .26, -20), v(92, .28, -14 + e * 7), v(0, 0, 1), 1.6, .3, Floor02Ward.INK);
      }
      s.box(-9, 32, -96, 9, 41, -95, Sculpt.OLDBRASS);
      s.box(-8, 33, -95, 8, 40, -94.4, Sculpt.GOLD);
      Floor02Ward.digits(s, 1, 0, 36.5, -94.4, 5, Floor02Ward.INK);
      // a crown's shape worn into the wall over it
      for (int i = 0; i < 5; i++) {
         double x = -10 + i * 5;
         s.bar(v(x, 52, -95.7), v(x * 1.25, 60 + (i == 2 ? 4 : i & 1), -95.7), v(1, 0, 0), 2, .5, Floor02Ward.INK);
      }
      s.box(-12, 49.4, -96, 12, 52.4, -95.4, Floor02Ward.INK);
      Floor02Ward.floorLight(s, -10, 0, lo(bay) + 1);
      Floor02Ward.floorLight(s, -10, 0, lo(bay) + 10);
   }

   private static void things(SculptProps s) {
      doors(s);
      station(s);
      for (int side = -1; side <= 1; side += 2) {
         for (int z = -36; z <= -24; z += 6) {
            tub(s, side * 11, z - .5, side, z);
            globe(s, side * 21.4, 4, z, side);
         }
      }
      for (int i = 0; i < COTS.length; i++) {
         s.bone("x", "root", null);
         s.bed(COTS[i][0], 0, COTS[i][1], COTS[i][0] > 0 ? 6 - i * 3 : 172 + i * 4, i % 2 == 0);
         if (i == 5) {
            for (int k = 0; k < 3; k++) {
               s.bar(v(-9, 12.6 - k, -6 + k * 7), v(8 - k * 5, 13.4, -5 + k * 7), v(0, 0, 1), 1.8, .5, Sculpt.LEATHER);
               s.bar(v(9.6, 12, -5 + k * 7), v(10.2, 3 + k, -4 + k * 7), v(0, 0, 1), 1.8, .5, Sculpt.LEATHER);
            }
         }
      }
      wheelchair(s, -5.6, lo(2) + 3, 200);
      // the back walks: sheets in the west, pipes in the east
      s.bone("x", "root", null);
      for (int bay : WARDS) {
         s.at(0, 0, lo(bay) + 5.5, 0, 1);
         s.bone("f" + bay, "root", null);
         for (int i = 0; i < 3; i++) {
            double x = (17.2 + i * .85) * 16;
            s.limb(v(x, 105 - i * 5, -96), v(x, 105 - i * 5, 96), 5 - i, i == 1 ? Sculpt.BRASS : Sculpt.OLDBRASS);
            s.disc(v(x, 105 - i * 5, -30 + i * 34), v(0, 0, 1), 4.6 - i * .6, 3, 6, Sculpt.IRON);
         }
         s.limb(v(-338, 90, 60), v(-254, 90, 60), .8, Sculpt.OLDBRASS);
         for (int e = 0; e < 2; e++) {
            s.bone("s" + bay + e, "b" + bay, v(-296 + (e * 2 - 1) * 40, 90, 60));
            for (int i = 0; i < 5; i++) {
               double cx = -296 + (e * 2 - 1) * (5 + i * 8);
               s.bar(v(cx, 90, 60 + (i & 1)), v(cx + 1, 14 + 6 * Sculpt.hash(i, bay, e), 60.6 - (i & 1) * 1.4), v(1, 0, 0), 9, .8 + (i & 1) * .3, Sculpt.LINEN);
            }
            s.bone("f" + bay, "root", null);
         }
      }
      s.bone("f8", "root", null);
      parlour(s);
      trolley(s, 27, lo(8) + 3.5, 90);
      s.bone("f8", "root", null);
      trolley(s, 24.2, lo(8) + 8.4, 20);
      s.bone("f3", "root", null);
      sluice(s);
      folded(s);
      s.bone("f13", "root", null);
      s.bed(27, 0, lo(13) + 3.5, -90, false);
      s.at(26.4, 0, lo(13) + 5, 0, 1);
      s.disc(v(0, 1, 0), v(0, 1, 0), 2.6, 1.4, 5, Sculpt.BRASS);
      s.disc(v(0, 3, 0), v(0, 1, 0), 1.6, 2.6, 4, Sculpt.AMBER);
      s.bone("f8", "root", null);
      // a dropped tray, and bandage run out across the tiles
      s.at(5.2, 0, lo(8) + 5.6, 31, 1);
      s.box(-6, .3, -4, 6, 1, 4, Sculpt.STEEL);
      for (int i = 0; i < 7; i++) {
         s.limb(v(-9 + i * 2.6, .5, 6 + 3 * Sculpt.hash(i, 1, 6)), v(-6 + i * 2.6, .7, 9 + 4 * Sculpt.hash(i, 2, 6)), .6, Sculpt.STEEL);
      }
      double[] last = v(-8, .5, 2);
      for (int i = 0; i < 9; i++) {
         double[] next = v(last[0] - 6 - 2 * Sculpt.hash(i, 3, 6), .5 + (i & 1) * .3, last[2] + 9 * (Sculpt.hash(i, 4, 6) - .45));
         s.bar(last, next, v(0, 0, 1), 2.6, .4, Sculpt.BANDAGE);
         last = next;
      }
   }

   /** Two padded leaves, folded back into the ward. */
   private static void doors(SculptProps s) {
      for (int e = -1; e <= 1; e += 2) {
         s.at(e * 4.6, 0, 77.6, e * 80, 1);
         s.bone("x", "root", null);
         double a = e < 0 ? 0 : -70, b = e < 0 ? 70 : 0;
         s.box(a, .6, -2, b, 142, 2, Sculpt.OAK);
         for (int row = 0; row < 7; row++) {
            for (int col = 0; col < 3; col++) {
               double x = a + 6 + col * 20.4, y = 8 + row * 18.6;
               if (row == 4 && col == 1) {
                  s.ring(v(x + 9, y + 8, 0), v(0, 0, 1), 7.6, 1.6, 6, 14, Sculpt.BRASS, 0);
                  s.disc(v(x + 9, y + 8, 0), v(0, 0, 1), 6.4, 4.6, 7, Sculpt.GLASSB);
                  continue;
               }
               s.box(x, y, -3.4, x + 18, y + 16.4, 3.4, Sculpt.LEATHER);
               s.box(x + 1.6, y + 1.6, -4.4, x + 16.4, y + 14.8, 4.4, Sculpt.LEATHER);
               s.box(x + 8.4, y + 7.6, -5, x + 9.8, y + 9, 5, Sculpt.BRASS);
            }
         }
         s.box(a - .4, 4, -3, a + 1.6, 140, 3, Sculpt.OLDBRASS);
         s.box(b - 1.6, 4, -3, b + .4, 140, 3, Sculpt.OLDBRASS);
      }
   }

   private static void station(SculptProps s) {
      s.at(0, 0, STATION, 0, 1);
      s.bone("x", "root", null);
      // mouldings round the desk
      s.ring(v(0, 4, 0), v(0, 1, 0), 92.5, 3, 7, 40, Sculpt.OAK, 0);
      s.ring(v(0, 21, 0), v(0, 1, 0), 92.8, 4, 3, 40, Sculpt.BRASS, 0);
      for (int i = 0; i < 20; i++) {
         double a = Math.PI * 2 * i / 20, c = Math.cos(a), q = Math.sin(a);
         s.bar(v(c * 92.6, 7, q * 92.6), v(c * 92.6, 19, q * 92.6), v(-q, 0, c), 3, 2.4, Sculpt.OLDBRASS);
      }
      // on it: ledgers, jars, candles, a rack of bells
      for (int i = 0; i < 11; i++) {
         double a = Math.PI * 2 * (i + .4) / 11, x = Math.cos(a) * 78, z = Math.sin(a) * 78;
         switch (i % 4) {
            case 0 -> {
               s.box(x - 5, 24.2, z - 4, x + 5, 25.8, z + 4, Sculpt.ROYAL);
               s.box(x - 4.4, 25.8, z - 3.5, x + 4.6, 26.8, z + 3.5, Sculpt.BONE);
               s.limb(v(x + 6, 24.4, z), v(x + 9, 31, z + 2), .5, Sculpt.HAIR);
            }
            case 1 -> {
               for (int k = 0; k < 3; k++) {
                  s.disc(v(x + k * 3.4 - 3, 26 + k * .8, z + (k & 1) * 3), v(0, 1, 0), 1.4, 4 + k * 1.4, 4, k == 1 ? Sculpt.GLASSB : Sculpt.STEEL);
                  s.disc(v(x + k * 3.4 - 3, 29 + k * 1.5, z + (k & 1) * 3), v(0, 1, 0), .8, 1.4, 3, Sculpt.OLDBRASS);
               }
            }
            default -> {
               s.disc(v(x, 24.8, z), v(0, 1, 0), 3, 1, 5, Sculpt.OLDBRASS);
               s.limb(v(x, 25, z), v(x + .3, 32 + (i & 1) * 2, z), 1.5, Sculpt.BONE);
            }
         }
      }
      // candles' flames: they go with the lamps of the crossing
      s.bone("flames", "root", null);
      for (int i = 0; i < 11; i++) {
         if (i % 4 > 1) {
            double a = Math.PI * 2 * (i + .4) / 11, x = Math.cos(a) * 78, z = Math.sin(a) * 78;
            s.limb(v(x + .3, 32.4 + (i & 1) * 2, z), v(x + .4, 35.4 + (i & 1) * 2, z), .9, Sculpt.CANDLE);
         }
      }
      s.disc(v(0, 30, 0), v(0, 1, 0), 3, 8, 5, Sculpt.AMBER);
      s.bone("x", "root", null);
      // in the middle a stove, its pipe going up into the vault
      s.disc(v(0, 9, 0), v(0, 1, 0), 9, 16, 7, Sculpt.IRON);
      s.disc(v(0, 18, 0), v(0, 1, 0), 10, 2, 7, Sculpt.OLDBRASS);
      s.disc(v(0, 25, 0), v(0, 1, 0), 4.2, 2, 5, Sculpt.OLDBRASS);
      s.disc(v(0, 35, 0), v(0, 1, 0), 4.2, 2, 5, Sculpt.OLDBRASS);
      for (int i = 0; i < 4; i++) {
         double a = Math.PI * (i + .5) / 2;
         s.limb(v(Math.cos(a) * 3.4, 25, Math.sin(a) * 3.4), v(Math.cos(a) * 3.4, 35, Math.sin(a) * 3.4), .7, Sculpt.BRASS);
      }
      s.limb(v(0, 36, 0), v(0, 80, 0), 3, Sculpt.IRON);
      s.disc(v(0, 118, 0), v(0, 1, 0), 5, 4, 6, Sculpt.OLDBRASS);
      s.limb(v(0, 78, 0), v(0, 428, 0), 5, Sculpt.IRON);
      for (int y = 140; y < 420; y += 40) {
         s.disc(v(0, y, 0), v(0, 1, 0), 3.8, 2.4, 6, Sculpt.OLDBRASS);
      }
      // four call bells on springs, each on a post of its own; keys hang under them
      for (int i = 0; i < 4; i++) {
         double x = (i & 1) * 100 - 50, z = (i >> 1) * 116 - 58;
         s.limb(v(x, 23, z), v(x, 88, z), 1.8, Sculpt.OAK);
         s.disc(v(x, 25, z), v(0, 1, 0), 2.6, 2, 5, Sculpt.OLDBRASS);
         s.disc(v(x, 89, z), v(0, 1, 0), 1.6, 2, 4, Sculpt.BRASS);
         s.limb(v(x, 82, z), v(x * .97, 97, z * .97), .9, Sculpt.OLDBRASS);
         s.limb(v(x * .97, 97, z * .97), v(x * .9, 96, z * .9), .9, Sculpt.OLDBRASS);
         s.limb(v(x - 7, 62, z), v(x + 7, 62, z), 1.2, Sculpt.OAK);
         for (int k = 0; k < 5; k++) {
            double kx = x - 6 + k * 3;
            s.limb(v(kx, 61.6, z + 1), v(kx + .3, 56 - (k & 1) * 1.6, z + 1.1), .5, k == i ? Sculpt.GOLD : Sculpt.IRON);
            s.box(kx, 55.6 - (k & 1) * 1.6, z + .8, kx + 1.2, 57 - (k & 1) * 1.6, z + 1.3, k == i ? Sculpt.GOLD : Sculpt.IRON);
         }
         s.bone("bell" + i, "x", v(x * .9, 96, z * .9));
         s.disc(v(x * .9, 93, z * .9), v(0, 1, 0), 2, 2, 5, Sculpt.BRASS);
         s.disc(v(x * .9, 90.8, z * .9), v(0, 1, 0), 3.2, 2.8, 6, Sculpt.BRASS);
         s.disc(v(x * .9, 88.8, z * .9), v(0, 1, 0), 3.8, 1.2, 6, Sculpt.GOLD);
         s.bone("x", "root", null);
      }
   }

   private static void tub(SculptProps s, double x, double z, int side, int seed) {
      s.at(x, -2, z, side * -90, 1);
      s.bone("x", "root", null);
      // the bowl: rounded ends, sides leaning out, a thick rim
      for (int i = 0; i < 20; i++) {
         double a = Math.PI * 2 * i / 20, c = Math.cos(a), q = Math.sin(a);
         double ex = Math.signum(c) * Math.pow(Math.abs(c), .8), ez = Math.signum(q) * Math.pow(Math.abs(q), .8);
         double[] low = v(ex * 8, 4, ez * 17), high = v(ex * 11.6, 17, ez * 22.4), side1 = v(-q * 11.6, 0, c * 22.4);
         s.bar(low, high, side1, 7.4, 1.4 + (i & 1) * .2, Floor02Ward.CHINA);
      }
      s.box(-8.6, 3, -17, 8.6, 5, 17, Floor02Ward.CHINA);
      for (int i = 0; i < 20; i++) {
         double a = Math.PI * 2 * i / 20, b = Math.PI * 2 * (i + 1) / 20;
         s.limb(v(Math.signum(Math.cos(a)) * Math.pow(Math.abs(Math.cos(a)), .8) * 12, 17.4, Math.signum(Math.sin(a)) * Math.pow(Math.abs(Math.sin(a)), .8) * 22.9),
            v(Math.signum(Math.cos(b)) * Math.pow(Math.abs(Math.cos(b)), .8) * 12, 17.4, Math.signum(Math.sin(b)) * Math.pow(Math.abs(Math.sin(b)), .8) * 22.9), 1.9, Floor02Ward.CHINA);
      }
      s.box(-9.6, 12.4, -19.4, 9.6, 13, 19.4, Floor02Ward.INK);
      for (int i = 0; i < 4; i++) {
         double cx = (i & 1) * 12 - 6, cz = (i >> 1) * 28 - 14;
         s.limb(v(cx, 5, cz), v(cx * 1.4, 0, cz * 1.1), 2.2, Sculpt.OLDBRASS);
         s.disc(v(cx * 1.4, 1, cz * 1.1), v(0, 1, 0), 1.8, 2, 4, Sculpt.BRASS);
      }
      // taps at the wall's end, a towel over the rim
      s.limb(v(0, 0, -26), v(0, 24, -26), 1.6, Sculpt.BRASS);
      s.limb(v(0, 24, -26), v(0, 23, -19), 1.5, Sculpt.BRASS);
      s.limb(v(-3.6, 21, -26), v(3.6, 21, -26), 1.2, Sculpt.BRASS);
      for (int e = -1; e <= 1; e += 2) {
         s.disc(v(e * 4, 21, -26), v(1, 0, 0), 1.6, 1, 4, Sculpt.OLDBRASS);
      }
      if ((seed & 1) == 0 && side > 0 || seed == -30) {
         s.bar(v(11, 18.8, 4), v(13.8, 6, 5), v(0, 0, 1), 9, .7, Sculpt.BANDAGE);
         s.bar(v(13, 18.8, 4), v(7, 14, 4.6), v(0, 0, 1), 9, .7, Sculpt.BANDAGE);
      }
   }

   private static void globe(SculptProps s, double x, double y, double z, int side) {
      s.at(x, y, z, side * -90, 1);
      s.box(-3, -3, -1, 3, 5, .6, Sculpt.BRASS);
      s.limb(v(0, 0, 0), v(0, 1, 7), 1.2, Sculpt.BRASS);
      s.disc(v(0, 2.4, 7), v(0, 1, 0), 2.6, 1.4, 5, Sculpt.OLDBRASS);
      s.disc(v(0, 5, 7), v(0, 1, 0), 4, 4, 6, Sculpt.LAMP);
      s.disc(v(0, 7.6, 7), v(0, 1, 0), 2.8, 2, 5, Sculpt.LAMP);
   }

   private static void wheelchair(SculptProps s, double x, double z, double turn) {
      s.bone("b2", "root", null);
      s.at(x, 0, z, turn, 1);
      for (int e = -1; e <= 1; e += 2) {
         s.ring(v(e * 8.4, 9.6, -2), v(1, 0, 0), 9, 1, 1, 18, Sculpt.OLDBRASS, 0);
         for (int i = 0; i < 6; i++) {
            double a = Math.PI * i / 6;
            s.limb(v(e * 8.4, 9.6 - Math.sin(a) * 8.8, -2 - Math.cos(a) * 8.8), v(e * 8.4, 9.6 + Math.sin(a) * 8.8, -2 + Math.cos(a) * 8.8), .4, Sculpt.IRON);
         }
         s.ring(v(e * 6.4, 3, 10), v(1, 0, 0), 2.6, .8, .9, 8, Sculpt.IRON, 0);
         s.limb(v(e * 6.6, 10, -7), v(e * 6.4, 27, -11), 1.1, Sculpt.SPRUCE);
         s.limb(v(e * 6.6, 16.6, -8), v(e * 6.8, 16, 6), 1.2, Sculpt.SPRUCE);
         s.limb(v(e * 6.4, 27, -11), v(e * 6.4, 27.6, -15), 1.1, Sculpt.LEATHER);
         s.limb(v(e * 6.4, 10, 6), v(e * 5, 2, 13), .9, Sculpt.IRON);
      }
      s.box(-6, 9.6, -7, 6, 11, 7, Sculpt.LEATHER);
      for (int i = 0; i < 4; i++) {
         s.bar(v(-5.8, 13 + i * 3.4, -8.2 - i * .8), v(5.8, 13 + i * 3.4, -8.2 - i * .8), v(0, 1, 0), 2.8, .8, Sculpt.SPRUCE);
      }
      s.box(-5, 1.4, 11, 5, 2.2, 15, Sculpt.OLDBRASS);
      s.bar(v(-4, 11.4, -2), v(5, 11.6, 8), v(0, 0, 1), 7, .7, Sculpt.ROYAL);
      s.bar(v(3, 11.4, 7), v(5, 3, 9.4), v(1, 0, 0), 8, .6, Sculpt.ROYAL);
   }

   private static void trolley(SculptProps s, double x, double z, double turn) {
      s.at(x, 0, z, turn, 1);
      for (int i = 0; i < 4; i++) {
         double cx = (i & 1) * 12 - 6, cz = (i >> 1) * 22 - 11;
         s.limb(v(cx, 3, cz), v(cx, 18, cz), 1, Sculpt.STEEL);
         s.disc(v(cx, 1.6, cz), v(1, 0, 0), 1.6, 1, 4, Sculpt.IRON);
      }
      for (int y = 6; y <= 17; y += 11) {
         s.box(-7, y, -12, 7, y + .9, 12, Sculpt.STEEL);
         s.box(-7.4, y + .4, -12.4, -6.6, y + 2, 12.4, Sculpt.STEEL);
         s.box(6.6, y + .4, -12.4, 7.4, y + 2, 12.4, Sculpt.STEEL);
      }
      for (int i = 0; i < 5; i++) {
         s.disc(v(-3 + 6 * Sculpt.hash(i, 1, 2), 19.6, -8 + i * 4), v(0, 1, 0), 1.2 + (i & 1) * .5, 3.4, 4, i % 2 == 0 ? Sculpt.GLASSB : Floor02Ward.CHINA);
      }
      s.box(-5, 7, -8, 5, 9.6, 6, Sculpt.LINEN);
   }

   private static void parlour(SculptProps s) {
      double z = lo(8) + 5.5;
      s.at(-26, 0, z, 0, 1);
      s.disc(v(0, 15, 0), v(0, 1, 0), 13, 1.4, 9, Sculpt.OAK);
      s.disc(v(0, 16.2, 0), v(0, 1, 0), 12, .8, 9, Sculpt.LINEN);
      s.limb(v(0, 0, 0), v(0, 15, 0), 3, Sculpt.SPRUCE);
      s.disc(v(0, 1.4, 0), v(0, 1, 0), 6, 2, 6, Sculpt.OAK);
      s.disc(v(0, 18.4, 0), v(0, 1, 0), 3, 3.4, 6, Floor02Ward.CHINA);
      s.limb(v(2, 18.6, 0), v(5.6, 20.4, 0), .8, Floor02Ward.CHINA);
      for (int e = -1; e <= 1; e += 2) {
         s.disc(v(e * 7, 17.4, 3), v(0, 1, 0), 1.7, 1.6, 5, Floor02Ward.CHINA);
         s.disc(v(e * 7, 16.8, 3), v(0, 1, 0), 2.6, .5, 5, Floor02Ward.CHINA);
         s.at(-26, 0, z + e * 2.1, e > 0 ? 180 : 0, 1);
         for (int i = 0; i < 4; i++) {
            double cx = (i & 1) * 9 - 4.5, cz = (i >> 1) * 9 - 6;
            s.limb(v(cx, 0, cz), v(cx, i < 2 ? 25 : 9, i < 2 ? cz - 1.4 : cz), 1.2, Sculpt.OAK);
         }
         s.box(-5.4, 8.6, -6.6, 5.4, 10, 4, Sculpt.ROYAL);
         for (int i = 0; i < 3; i++) {
            s.box(-3.4 + i * 2.8, 12, -7.4, -2.2 + i * 2.8, 24, -6.6, Sculpt.OAK);
         }
         s.box(-5.2, 23, -8, 5.2, 25.6, -6.6, Sculpt.OAK);
         s.at(-26, 0, z, 0, 1);
      }
      // a tall clock that ticks and does not go: ten past three
      s.at(-29.2, 0, z, 90, 1);
      s.box(-5, 0, -4, 5, 8, 4, Sculpt.OAK);
      s.box(-3.8, 8, -3, 3.8, 34, 3, Sculpt.SPRUCE);
      s.box(-5.2, 34, -3.8, 5.2, 46, 3.8, Sculpt.OAK);
      s.bar(v(-5.4, 46.4, 0), v(0, 50, 0), v(0, 0, 1), 8.6, 1.4, Sculpt.OAK);
      s.bar(v(5.4, 46.4, 0), v(0, 50, 0), v(0, 0, 1), 8.8, 1.3, Sculpt.OAK);
      s.disc(v(0, 40, 4), v(0, 0, 1), 4.4, .6, 8, Sculpt.BONE);
      s.ring(v(0, 40, 4.3), v(0, 0, 1), 4.6, .7, .9, 16, Sculpt.BRASS, 0);
      s.limb(v(0, 40, 4.7), v(2.3, 39.8, 4.7), .6, Floor02Ward.INK);
      s.limb(v(0, 40, 4.9), v(3, 41.8, 4.9), .4, Floor02Ward.INK);
      s.box(-2.4, 11, 3, 2.4, 31, 3.3, Floor02Ward.INK);
      s.limb(v(.6, 31, 3.6), v(1.2, 17, 3.6), .4, Sculpt.BRASS);
      s.disc(v(1.3, 16, 3.7), v(0, 0, 1), 1.8, .5, 5, Sculpt.BRASS);
   }

   private static void sluice(SculptProps s) {
      double z = lo(3);
      for (int i = 0; i < 6; i++) {
         s.at(28.4, 1.5, z + 2.5 + i * 1.3, -90, 1);
         if (i == 2 || i == 3) {
            continue;
         }
         s.disc(v(0, 3, 0), v(0, 1, 0), 3.4 - (i & 1) * .6, 6, 6, i == 4 ? Sculpt.APRON : Floor02Ward.CHINA);
         s.disc(v(0, 6.6, 0), v(0, 1, 0), 2.4, 1.4, 6, Floor02Ward.CHINA);
         s.tube(v(3, 5.6, 0), v(3, 1.4, 0), -1.4, .8, Floor02Ward.CHINA);
      }
      for (int i = 0; i < 3; i++) {
         s.at(29.4, 3, z + 3 + i * 2.6, -90, 1);
         s.limb(v(0, 0, 0), v(0, 0, 8), 1.3, Sculpt.BRASS);
         s.limb(v(0, .4, 8), v(0, -4, 8.6), 1.2, Sculpt.BRASS);
         s.disc(v(0, 1.8, 2), v(0, 1, 0), 2, 1, 4, Sculpt.OLDBRASS);
      }
   }

   /** On a shelf in the linen store, folded like the sheets: a sleeper with a tag. */
   private static void folded(SculptProps s) {
      s.at(-28.2, 1, lo(3) + 5.5, 90, 1);
      s.limb(v(-12, 4, 0), v(10, 4.4, 1), 6.4, Sculpt.BANDAGE);
      s.limb(v(-13, 5, 0), v(-18, 5.4, 1), 5.4, Sculpt.BANDAGE);
      s.limb(v(9, 4, 1), v(3, 5, 7), 4, Sculpt.BANDAGE);
      s.limb(v(3, 5, 7), v(13, 3, 7), 3.2, Sculpt.BANDAGE);
      s.limb(v(-9, 4, 4), v(-14, 3, 7), 2.6, Sculpt.BANDAGE);
      s.limb(v(14, 2.6, 7), v(16, 2.4, 9.4), 2, Sculpt.SKIN);
      tag(s, v(15.6, 1.2, 9.8));
   }

   /** The brass tag on everyone the hospital kept. */
   static void tag(SculptProps s, double[] at) {
      s.limb(at, v(at[0], at[1] - 1.8, at[2] + .4), .3, Sculpt.OLDBRASS);
      s.box(at[0] - 1.1, at[1] - 4.6, at[2] + .2, at[0] + 1.1, at[1] - 1.8, at[2] + .6, Sculpt.GOLD);
      s.box(at[0] - .7, at[1] - 3.5, at[2] + .6, at[0] + .7, at[1] - 3, at[2] + .75, Floor02Ward.INK);
   }
}
