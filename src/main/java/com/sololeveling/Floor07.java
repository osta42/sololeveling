package com.sololeveling;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;

/**
 * Floor 7, the Drowned Stables (docs/floors/07-drowned-stables.md): the hospital's coach stables stand in water no deeper
 * than a knee, and what is in it goes under all the same. The ground is {@link Floor07Water}'s grid; here are its walls,
 * its light and its fight. The things in it are in {@link Floor07Shapes}.
 */
public final class Floor07 extends FloorPlan {
   static DeferredHolder<EntityType<?>, EntityType<Floor07Coacher>> coacher;
   static DeferredHolder<EntityType<?>, EntityType<Floor07Halter>> halter;
   static DeferredHolder<EntityType<?>, EntityType<Floor07Stilt>> stilt;
   static DeferredHolder<EntityType<?>, EntityType<Floor07Wheeler>> wheeler;
   /** The middle of the king's carriage. */
   static final double CARRIAGE = -46;
   private static final int CENTRE = (int)Floor07Water.CIRCLE;
   private static final BlockState LIT = Blocks.LIGHT.defaultBlockState();

   public Floor07() {
      super(7);
   }

   @Override
   public BoundingBox room() {
      return new BoundingBox(-60, -3, -70, 60, 33, 70);
   }

   @Override
   public BlockPos entry() {
      return new BlockPos(0, 0, 62);
   }

   @Override
   public BlockPos heart() {
      return new BlockPos(0, 0, -28);
   }

   @Override
   public int enemies() {
      return 14;
   }

   /** Hunting Ground, reshaped: the beasts and {@link Floor07Water} do it, quick in water and slow on stone. */
   @Override
   public boolean ownTwist() {
      return true;
   }

   /** These lie about the circle but are placed at the room's middle or the circle's. */
   @Override
   public double reach(String shape) {
      return switch (shape) {
         case "chains", "prints" -> 70.0;
         case "six" -> 40.0;
         default -> super.reach(shape);
      };
   }

   // ---------------------------------------------------------------- blocks

   private static boolean circle(int x, int z) {
      return z <= -14 && Math.hypot(x, z - CENTRE) <= 24.2;
   }

   private static double arc(double t) {
      return Math.max(0.0, 1.0 - t * t);
   }

   /** The first block over the free air at an open cell. */
   private static int ceiling(int x, int z) {
      int a = Math.abs(x);
      double h;
      if (circle(x, z)) {
         double d = Math.hypot(x, z - CENTRE);
         h = d < 5.2 ? 31 : 16 + 15.6 * Math.sqrt(1 - d * d / 676);
         if (z > -17 && a <= 9) {
            h = Math.min(h, 12);
         }
      } else if (a <= 9 && z <= -13 && z >= -17) {
         h = 7 + 6 * Math.pow(1 - a / 10.0, 0.7);
      } else if (z >= 51) {
         h = 10 + 3.4 * arc(x / 14.5);
      } else if (z == 50) {
         h = 5 + 6 * Math.pow(1 - a / 8.0, 0.6);
      } else if (z >= 42) {
         h = 10 + 4 * arc((z - 45.5) / 4.5);
      } else if (a <= 10 && z >= -8) {
         h = 15 + 10 * (1 - Math.pow(a / 11.5, 1.6));
      } else if (a >= 29 && z <= -20) {
         h = 9 + 2 * arc((z + 38) / 19.0);
      } else if (z <= -15 && z >= -19 && a >= 40) {
         h = 4 + 2.2 * Math.sqrt(arc((a - 43) / 4.0));
      } else if (z < -20) {
         h = 4 + 2.2 * Math.sqrt(arc((z + 38) / 4.0));
      } else if (z <= -9) {
         h = 10 + 3.4 * arc((z + 11.5) / 3.6);
      } else if (a >= 36) {
         h = 10 + 5 * (1 - Math.abs(a - 46.5) / 11.0);
      } else if (a >= 19 && a <= 25) {
         h = 10 + 3.4 * arc((a - 22) / 4.0);
      } else if (z >= 14 && z <= 19) {
         h = 7 + 2.4 * arc((z - 16.5) / 3.4);
      } else {
         h = 7;
      }
      return (int)Math.round(h);
   }

   private static BlockState slab(Block block, boolean wet) {
      return block.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.BOTTOM).setValue(BlockStateProperties.WATERLOGGED, wet);
   }

   private static BlockState upright(Block log, Direction.Axis axis) {
      return log.defaultBlockState().setValue(RotatedPillarBlock.AXIS, axis);
   }

   private static void light(FloorCanvas c, int x, int y, int z, int level) {
      if (c.empty(x, y, z)) {
         c.set(x, y, z, LIT.setValue(LightBlock.LEVEL, level));
      }
   }

   /** What a wall is made of, by where it stands: a wet foot, a string course, and each hall its own stone. */
   private static void wall(FloorCanvas c, int x, int y, int z) {
      double p = Sculpt.hash(x, y * 5 + 1, z);
      int a = Math.abs(x);
      if (y <= 0) {
         c.set(x, y, z, y == 0 && p < 0.25 ? Blocks.MOSSY_COBBLESTONE : Blocks.POLISHED_BLACKSTONE_BRICKS);
      } else if (z < -13 && Math.hypot(x, z - CENTRE) < 28.5) {
         boolean course = y == 9 || y == 15;
         c.set(x, y, z, course ? Blocks.WAXED_WEATHERED_CUT_COPPER : p < 0.08 ? Blocks.CRACKED_DEEPSLATE_TILES : Blocks.DEEPSLATE_TILES);
      } else if (a >= 28 && z < -18 && y <= 3) {
         c.set(x, y, z, y == 3 ? Blocks.STRIPPED_DARK_OAK_WOOD : Blocks.DARK_OAK_PLANKS);
      } else if (y == 6 && z < 50) {
         c.set(x, y, z, Blocks.POLISHED_DEEPSLATE);
      } else {
         c.set(x, y, z, p < 0.1 ? Blocks.CRACKED_DEEPSLATE_BRICKS : p > 0.96 ? Blocks.COBBLED_DEEPSLATE : Blocks.DEEPSLATE_BRICKS);
      }
   }

   private static boolean ribbed(int z) {
      return Math.floorMod(z - 41, 7) == 0;
   }

   private static void vault(FloorCanvas c, int x, int y, int z) {
      double p = Sculpt.hash(x, y, z * 3);
      if (circle(x, z)) {
         double a = Math.toDegrees(Math.atan2(x, z - CENTRE)) + 360, d = Math.hypot(x, z - CENTRE);
         double off = Math.abs((a + 11.25) % 22.5 - 11.25) * Math.PI / 180 * d;
         c.set(x, y, z, off < 0.75 || d > 5.2 && d < 6.6 ? Blocks.WAXED_WEATHERED_CUT_COPPER : p < 0.1 ? Blocks.TUFF : Blocks.TUFF_BRICKS);
      } else if (Math.abs(x) >= 36 && z > -9 && z < 42 || Math.abs(x) >= 29 && z <= -20) {
         c.set(x, y, z, p < 0.3 ? Blocks.SPRUCE_PLANKS : Blocks.DARK_OAK_PLANKS);
      } else {
         c.set(x, y, z, p < 0.1 ? Blocks.TUFF : p < 0.14 ? Blocks.MOSSY_COBBLESTONE : Blocks.TUFF_BRICKS);
      }
   }

   private static void ground(FloorCanvas c, int x, int z, byte kind) {
      double p = Sculpt.hash(x, 11, z);
      boolean runner = Math.abs(x) <= 2;
      switch (kind) {
         case Floor07Water.LAMP -> {
            c.set(x, -2, z, Blocks.VERDANT_FROGLIGHT);
            c.set(x, -1, z, LIT.setValue(LightBlock.LEVEL, 15).setValue(BlockStateProperties.WATERLOGGED, true));
         }
         case Floor07Water.WATER, Floor07Water.UNDER -> {
            c.set(x, -2, z, Blocks.BLACK_CONCRETE);
            Block bed = runner && z >= 44 ? Blocks.RED_NETHER_BRICK_SLAB : p < 0.17 ? Blocks.POLISHED_DEEPSLATE_SLAB : p < 0.5 ? Blocks.BLACKSTONE_SLAB : Blocks.POLISHED_BLACKSTONE_SLAB;
            c.set(x, -1, z, slab(bed, true));
            if (kind == Floor07Water.UNDER) {
               c.fill(x, 0, z, x, 4, z, Sculpt.WALL);
            }
         }
         case Floor07Water.POST -> {
            c.set(x, -2, z, Blocks.BLACK_CONCRETE);
            if (z <= -38) {
               dais(c, x, z);
               c.fill(x, 2, z, x, 8, z, Sculpt.WALL);
            } else if (Math.abs(x) <= 3 || Math.abs(x) >= 40) {
               c.set(x, -1, z, Blocks.POLISHED_TUFF);
               c.fill(x, 0, z, x, 2, z, Sculpt.WALL);
            } else {
               partition(c, x, z);
            }
         }
         default -> {
            c.set(x, -2, z, Blocks.BLACK_CONCRETE);
            if (z < -34 && z > -58 && Math.abs(x) <= 9) {
               dais(c, x, z);
               return;
            }
            boolean edge = false;
            for (int i = 0; i < 4; i++) {
               edge |= Floor07Water.wet(x + new int[] {1, -1, 0, 0}[i], z + new int[] {0, 0, 1, -1}[i]);
            }
            int a = Math.abs(x);
            if (z >= 50) {
               if (runner) {
                  c.set(x, -1, z, Sculpt.RED);
               } else {
                  c.set(x, -1, z, edge ? Blocks.WAXED_WEATHERED_CUT_COPPER : a == 3 || a == 9 ? Blocks.POLISHED_TUFF : Blocks.POLISHED_DEEPSLATE);
               }
            } else if (edge) {
               c.set(x, -1, z, Blocks.WAXED_WEATHERED_CUT_COPPER);
            } else if ((a >= 12 && a <= 17 || a >= 27 && a <= 32) && p < 0.6) {
               c.set(x, -1, z, upright(Blocks.HAY_BLOCK, p < 0.3 ? Direction.Axis.X : Direction.Axis.Z));
            } else {
               c.set(x, -1, z, p < 0.3 ? Blocks.TUFF_BRICKS : Blocks.POLISHED_TUFF);
            }
         }
      }
   }

   private static void dais(FloorCanvas c, int x, int z) {
      int step = Floor07Water.steps(x, z);
      boolean runner = Math.abs(x) <= 2;
      c.set(x, -1, z, step == 0 ? Blocks.WAXED_WEATHERED_CUT_COPPER : Blocks.POLISHED_BLACKSTONE);
      if (step == 1) {
         c.set(x, 0, z, slab(runner ? Blocks.RED_NETHER_BRICK_SLAB : Blocks.POLISHED_BLACKSTONE_SLAB, false));
      } else if (step >= 2) {
         c.set(x, 0, z, Blocks.POLISHED_BLACKSTONE);
      }
      if (step == 3) {
         c.set(x, 1, z, slab(runner ? Blocks.RED_NETHER_BRICK_SLAB : Blocks.POLISHED_BLACKSTONE_SLAB, false));
      }
   }

   /** Between two stalls: planks to a horse's back, bars over them, a post at each end up to the roof. */
   private static void partition(FloorCanvas c, int x, int z) {
      int a = Math.abs(x);
      if (a == 18 || a == 26 || a == 12 || a == 32) {
         c.fill(x, -1, z, x, ceiling(x, z) - 1, z, upright(Blocks.STRIPPED_DARK_OAK_LOG, Direction.Axis.Y));
         return;
      }
      c.set(x, -1, z, Blocks.POLISHED_BLACKSTONE_BRICKS);
      c.set(x, 0, z, Sculpt.hash(x, 3, z) < 0.25 ? Blocks.MOSSY_COBBLESTONE : Blocks.POLISHED_BLACKSTONE_BRICKS);
      c.set(x, 1, z, Blocks.DARK_OAK_PLANKS);
      c.set(x, 2, z, Sculpt.hash(x, 5, z) < 0.5 ? Blocks.SPRUCE_PLANKS : Blocks.DARK_OAK_PLANKS);
      c.set(x, 3, z, Blocks.IRON_BARS);
   }

   @Override
   protected void build(FloorCanvas c) {
      for (int x = -59; x <= 59; x++) {
         for (int z = -69; z <= 69; z++) {
            byte kind = Floor07Water.kind(x, z);
            boolean open = kind != Floor07Water.ROCK;
            int top = -9;
            for (int i = 0; i < 9; i++) {
               int nx = x + i % 3 - 1, nz = z + i / 3 - 1;
               if (Floor07Water.kind(nx, nz) != Floor07Water.ROCK) {
                  top = Math.max(top, ceiling(nx, nz));
               }
            }
            if (open) {
               int own = ceiling(x, z);
               vault(c, x, own, z);
               for (int y = own + 1; y <= top; y++) {
                  if (circle(x, z)) {
                     vault(c, x, y, z);
                  } else {
                     wall(c, x, y, z);
                  }
               }
               ground(c, x, z, kind);
            } else if (top > -9) {
               c.set(x, -2, z, Blocks.BLACK_CONCRETE);
               for (int y = -1; y <= top; y++) {
                  wall(c, x, y, z);
               }
            }
         }
      }
      this.ribs(c);
      this.lofts(c);
      this.niches(c);
      this.gate(c);
      this.lamps(c);
   }

   /** Oak ribs under the vaults, corbels under the ribs, tie beams in the side halls. */
   private void ribs(FloorCanvas c) {
      for (int z = -8; z <= 41; z++) {
         if (!ribbed(z)) {
            continue;
         }
         for (int side = -1; side <= 1; side += 2) {
            for (int y = 1; y <= 17; y++) {
               c.set(side * 11, y, z, upright(Blocks.POLISHED_BASALT, Direction.Axis.Y));
            }
            for (int i = 0; i < 4; i++) {
               c.fill(side * (10 - i), 12 + i * 2, z, side * (10 - i), 17 + i, z, Blocks.DARK_OAK_PLANKS);
            }
            for (int x = 19; x <= 25; x++) {
               c.set(side * x, ceiling(x, z) - 1, z, Blocks.DARK_OAK_PLANKS);
            }
            c.fill(side * 36, 9, z, side * 57, 9, z, upright(Blocks.STRIPPED_DARK_OAK_LOG, Direction.Axis.X));
            c.fill(side * 46, 10, z, side * 47, ceiling(46, z) - 1, z, upright(Blocks.STRIPPED_DARK_OAK_LOG, Direction.Axis.Y));
            for (int i = 0; i < 3; i++) {
               c.set(side * (36 + i), 8 - (2 - i), z, Blocks.DARK_OAK_PLANKS);
               c.set(side * (57 - i), 8 - (2 - i), z, Blocks.DARK_OAK_PLANKS);
            }
         }
         for (int x = -10; x <= 10; x++) {
            c.set(x, ceiling(x, z) - 1, z, Blocks.DARK_OAK_PLANKS);
         }
      }
      for (int x = -56; x <= 56; x += 7) {
         for (int z = 42; z <= 49; z++) {
            c.set(x, ceiling(x, z) - 1, z, Blocks.DARK_OAK_PLANKS);
         }
         for (int z = -14; z <= -9; z++) {
            if (!circle(x, z)) {
               c.set(x, ceiling(x, z) - 1, z, Blocks.DARK_OAK_PLANKS);
            }
         }
      }
      for (int z = 52; z <= 68; z += 8) {
         for (int x = -14; x <= 14; x++) {
            c.set(x, ceiling(x, z) - 1, z, Blocks.DARK_OAK_PLANKS);
         }
      }
      for (int side = -1; side <= 1; side += 2) {
         for (int z = -52; z <= -24; z += 7) {
            c.fill(side * 29, 8, z, side * 57, 8, z, upright(Blocks.STRIPPED_DARK_OAK_LOG, Direction.Axis.X));
         }
      }
   }

   /** Haylofts over the stalls look down on the Drive, and a barred window under each. */
   private void lofts(FloorCanvas c) {
      for (int bay : new int[] {34, 27, 20, 6, -1, -8}) {
         for (int side = -1; side <= 1; side += 2) {
            // the loft's own box, then its air
            for (int x = 11; x <= 14; x++) {
               for (int z = bay + 1; z <= bay + 6; z++) {
                  for (int y = 8; y <= 15; y++) {
                     boolean arch = z >= bay + 2 && z <= bay + 5 && y >= 9 && y <= (z == bay + 2 || z == bay + 5 ? 12 : 13);
                     if (x < 14 && arch) {
                        c.air(side * x, y, z);
                     } else if (x > 11) {
                        c.set(side * x, y, z, Blocks.DARK_OAK_PLANKS);
                     }
                  }
               }
            }
            for (int z = bay + 2; z <= bay + 5; z++) {
               c.set(side * 11, 9, z, Blocks.DARK_OAK_FENCE);
               c.set(side * 11, 8, z, Blocks.POLISHED_DEEPSLATE);
               if (Sculpt.hash(z, 4, side) < 0.6) {
                  c.set(side * 13, 9, z, upright(Blocks.HAY_BLOCK, Direction.Axis.X));
               }
            }
            if ((bay + side) % 3 == 0) {
               light(c, side * 12, 11, bay + 3, 11);
            }
            for (int z = bay + 3; z <= bay + 4; z++) {
               c.fill(side * 11, 1, z, side * 11, 3, z, Blocks.IRON_BARS);
            }
         }
      }
   }

   /** Sixteen niches round the circle; the four that would meet a door or the gate are left out. */
   private void niches(FloorCanvas c) {
      for (double[] n : nicheList()) {
         for (int x = -29; x <= 29; x++) {
            for (int z = -68; z <= -10; z++) {
               double dx = x, dz = z - CENTRE, along = dx * n[0] + dz * n[1], across = Math.abs(dx * n[1] - dz * n[0]);
               if (along < 20 || across > 3.2 || Floor07Water.kind(x, z) != Floor07Water.ROCK) {
                  continue;
               }
               double d = Math.hypot(dx, dz);
               if (d > 24.2 && d <= 26.2 && across <= 1.6) {
                  for (int y = 2; y <= (across < 0.9 ? 7 : 6); y++) {
                     c.air(x, y, z);
                  }
               } else if (d <= 28.4) {
                  for (int y = 0; y <= 8; y++) {
                     if (c.empty(x, y, z)) {
                        wall(c, x, y, z);
                     }
                  }
               }
               if (d <= 28.4 && c.empty(x, 1, z)) {
                  wall(c, x, 1, z);
               }
            }
         }
      }
   }

   static List<double[]> nicheList() {
      List<double[]> all = new java.util.ArrayList<>();
      for (int i = 0; i < 16; i++) {
         double a = Math.PI * 2 * (i + 0.5) / 16, x = Math.sin(a), z = Math.cos(a);
         if (z > 0.9 || z < -0.9) {
            continue;
         }
         all.add(new double[] {x, z});
      }
      return all;
   }

   /** The road he came by, walled up from this side in a paler stone. */
   private void gate(FloorCanvas c) {
      for (int x = -9; x <= 9; x++) {
         int a = Math.abs(x), top = (int)Math.round(9 + 9 * Math.pow(Math.max(0, 1 - a / 8.0), 0.6));
         for (int z = -65; z <= -58; z++) {
            if (Floor07Water.kind(x, z) != Floor07Water.ROCK) {
               continue;
            }
            for (int y = -1; y <= 21; y++) {
               if (a <= 7 && y < top) {
                  double p = Sculpt.hash(x + y, 3, y * 3);
                  c.set(x, y, z, p < 0.55 ? Blocks.CALCITE : p < 0.9 ? Blocks.DIORITE : Blocks.POLISHED_DIORITE);
               } else if (a <= 9 && y <= top + 1) {
                  c.set(x, y, z, upright(Blocks.POLISHED_BASALT, a >= 8 ? Direction.Axis.Y : Direction.Axis.X));
               } else if (c.empty(x, y, z) && z > -64) {
                  wall(c, x, y, z);
               }
            }
         }
      }
   }

   private void lamps(FloorCanvas c) {
      for (int x = -56; x <= 56; x += 6) {
         for (int z = -62; z <= 68; z += 6) {
            if (!Floor07Water.walks(x, z)) {
               continue;
            }
            boolean round = circle(x, z);
            int high = ceiling(x, z);
            light(c, x, 3, z, round ? 11 : 9);
            if (high > 14) {
               light(c, x, 11, z, round ? 10 : 8);
            }
            if (high > 22) {
               light(c, x, 19, z, round ? 11 : 8);
            }
         }
      }
      for (int[] l : LAMPLIGHT) {
         light(c, l[0], 3, l[1], 13);
      }
      // the lantern in the dome, and the carriage's two lamps
      for (int x = -5; x <= 5; x++) {
         for (int z = -5; z <= 5; z++) {
            double d = Math.hypot(x, z);
            if (d < 5.2) {
               boolean bar = x == 0 || z == 0 || d > 4.4;
               c.set(x, 31, CENTRE + z, bar ? Blocks.WAXED_WEATHERED_CUT_COPPER : FloorBlocks.PALE_ICE.get());
               c.set(x, 32, CENTRE + z, Blocks.SEA_LANTERN);
            }
         }
      }
      for (int side = -1; side <= 1; side += 2) {
         light(c, side * 4, 6, -39, 13);
         light(c, side * 4, 6, -53, 9);
      }
      light(c, 0, 26, CENTRE, 14);
      light(c, 0, 14, CENTRE, 12);
   }

   /** Stall lamps over the water: x, z, and which way the wall is behind them (0 south, 1 west, 2 north, 3 east). */
   static final int[][] LAMPLIGHT = {{-13, 57, 1}, {13, 57, 3}, {-13, 65, 1}, {13, 65, 3}, {-13, 30, 3}, {13, 30, 1}, {-31, 30, 1}, {31, 30, 3}, {-13, 2, 3}, {13, 2, 1}, {-31, 2, 1}, {31, 2, 3},
      {-56, -30, 1}, {-56, -46, 1}, {56, -30, 3}, {56, -46, 3}, {56, 38, 3}, {56, 23, 3}, {56, 9, 3}, {56, -5, 3}};

   // ---------------------------------------------------------------- shapes

   @Override
   public List<String> shapes() {
      return List.of("hall", "carriage", "chains", "six", "prints", "oil", "coacher", "halter", "stilt", "wheeler");
   }

   @Override
   protected void shape(String name, SculptProps s) {
      Floor07Shapes.make(name, s);
   }

   @Override
   public List<View> views() {
      return List.of(
         new View("lift", 0, 0.5, 62, 180, -3),
         new View("arch", 0, 0, 51, 180, 2),
         new View("ring-half", -3, 0.6, 26, 180, 24, 46, "coacher", Floor07Beast.RING),
         new View("ring-orange", -3, 0.6, 26, 180, 24, 12, "coacher", Floor07Beast.FALL),
         new View("up", -3, 0, 26, 180, 6, 9, "coacher", Floor07Beast.UP),
         new View("coacher", -3, 0, 26, 180, 4, 30, "coacher", DeepBoss.REST),
         new View("forelegs", -3, 0, 26, 180, 0, 12, "coacher", Floor07Coacher.FORELEGS),
         new View("kick", -3, 0, 26, 180, 4, 17, "coacher", Floor07Coacher.KICK),
         new View("flung", -3, 0.6, 26, 180, 14, 20, "coacher", Floor07Beast.FLUNG),
         new View("coacher-plunge", -3, 0, 26, 180, 6, 11, "coacher", Floor07Coacher.PLUNGE),
         new View("stilt-stride", -22, 0, 7, 180, -6, 16, "stilt", Floor07Stilt.STRIDE),
         new View("stilt-rake", -22, 0, 7, 180, -4, 21, "stilt", Floor07Stilt.RAKE),
         new View("wheeler-catch", 0, 0, -11, 90, 2, 24, "wheeler", Floor07Wheeler.CATCH),
         new View("wheeler-run", 0, 1, -11, 90, 12, 32, "wheeler", Floor07Wheeler.RUN),
         new View("halter", -14, 0, 20, 180, 4, 30, "halter", DeepBoss.REST),
         new View("halter-loop", -14, 0, 20, 180, 4, 13, "halter", Floor07Halter.LOOP),
         new View("stilt", -22, 0, 7, 180, -6, 30, "stilt", DeepBoss.REST),
         new View("stilt-spill", -22, 0, 7, 180, -6, 18, "stilt", Floor07Stilt.SPILL),
         new View("oil", -22, 0.8, 7, 180, 12, 40, "stilt", Floor07Stilt.SPILL),
         new View("stilt-stab", -22, 0, 7, 180, -4, 17, "stilt", Floor07Stilt.STAB),
         new View("wheeler", 0, 0, -11, 90, 2, 30, "wheeler", DeepBoss.REST),
         new View("wheeler-pole", 0, 0, -11, 90, 2, 20, "wheeler", Floor07Wheeler.POLE),
         new View("wheeler-wave", 0, 1, -11, 90, 12, 30, "wheeler", Floor07Wheeler.WAVE),
         new View("wheeler-stuck", 0, 0, -11, 90, 4, 24, "wheeler", Floor07Wheeler.STUCK),
         new View("aisle", -22, 0, 40, 180, 0),
         new View("coach-house", -40, 0, 41, 150, 2),
         new View("wash-yard", 40, 0, 40, 200, 2),
         new View("harness-room", -31, 0, -22, 130, 2),
         new View("farrier", 31, 0, -22, 230, 2),
         new View("circle", 0, 0, -16, 180, -4, 100, null, -1),
         new View("six-lines", 0, 0.5, -26, 180, 16, 195, "coacher", Floor07Beast.MOMENT),
         new View("chains", 0, 0.5, -20, 180, 0, 90, null, -1),
         new View("team", 5, 1, -12, 163, 4, 50, null, -1),
         new View("carriage", 10, 1.6, -34, 140, -6),
         new View("dome", 0, 20, -17, 180, 42));
   }

   // ---------------------------------------------------------------- creatures

   @Override
   protected void register() {
      coacher = FloorMob.type(7, "coacher", Floor07Coacher::new, 1.2F, 2.2F);
      halter = FloorMob.type(7, "halter", Floor07Halter::new, 0.8F, 1.8F);
      stilt = FloorMob.type(7, "stilt", Floor07Stilt::new, 1.1F, 4.2F);
      wheeler = FloorMob.type(7, "wheeler", Floor07Wheeler::new, 2.6F, 2.8F);
   }

   @Override
   protected void attributes(EntityAttributeCreationEvent event) {
      event.put(coacher.get(), FloorMob.stats(1.0, 1.0, 0.25).build());
      event.put(halter.get(), FloorMob.stats(0.5, 1.0, 0.25).build());
      event.put(stilt.get(), FloorMob.stats(0.8, 1.0, 0.2).build());
      event.put(wheeler.get(), FloorMob.stats(2.5, 1.0, 0.2).add(net.minecraft.world.entity.ai.attributes.Attributes.KNOCKBACK_RESISTANCE, 0.8).build());
   }

   /** The last team cannot be hurt, nor woken, before its hour. */
   static boolean waits(FloorStage stage, FloorMob mob) {
      return mob.group() >= 5 && !stage.memory.containsKey("fight");
   }

   // ---------------------------------------------------------------- the fight

   /** The great things of each fight going on: several parties may be on floors of their own. */
   private record Set(FloorProp hall, FloorProp carriage, FloorProp chains) {
   }

   private static final java.util.Map<FloorStage, Set> SETS = new java.util.WeakHashMap<>();

   @Override
   protected void begin(FloorStage stage) {
      Floor07Water.forget();
      SETS.put(stage, new Set(stage.prop("hall", 0, 0, 0, 0, 0), stage.prop("carriage", 0, 1.5, CARRIAGE, 0, 0), stage.prop("chains", 0, 0, 0, 0, 0)));
      double y = -0.5;
      Floor07Coacher first = stage.add(1, coacher.get(), 0, y, 25, 0);
      if (first != null) {
         first.lap = 80;
      }
      stage.add(2, halter.get(), -13, y, 15.5, 90);
      stage.add(2, halter.get(), -15, y, 17, 90);
      stage.add(2, halter.get(), -13, y, 18, 90);
      stage.add(3, stilt.get(), -21, y, -6, 0);
      stage.add(3, coacher.get(), -20, y, 9, 0);
      stage.add(4, wheeler.get(), 0, y, -11, 0);
      stage.add(4, halter.get(), 6, y, -11, 0);
      for (int side = -1; side <= 1; side += 2) {
         quick(stage.add(5, coacher.get(), side * 2, y, -20.5, 0));
         quick(stage.add(6, coacher.get(), side * 2, y, -26.5, 0));
      }
      quick(stage.add(7, wheeler.get(), 0, y, -32.4, 0));
      stage.add(7, stilt.get(), 20, y, -40, 90);
   }

   private static void quick(Floor07Beast beast) {
      if (beast != null) {
         beast.lap = 44;
      }
   }

   private static int get(FloorStage stage, String key) {
      return stage.memory.getOrDefault(key, 0);
   }

   private static boolean once(FloorStage stage, String key) {
      return stage.memory.putIfAbsent(key, 1) == null;
   }

   private static boolean circled(FloorStage stage, ServerPlayer player) {
      double x = stage.x(player.getX()), z = stage.z(player.getZ());
      return z < -16.5 && Math.hypot(x, z - CENTRE) < 24.5;
   }

   @Override
   protected void tick(FloorStage stage) {
      this.air(stage);
      if (stage.won) {
         return;
      }
      if (!stage.memory.containsKey("woke1") && stage.everyone().stream().anyMatch(p -> stage.z(p.getZ()) < 49.4) && once(stage, "woke1")) {
         stage.wake(1);
         stage.after(30, () -> stage.say("water"));
      }
      if (next(stage, 2, stage.down(1), stage.past(24))) {
         stage.wake(2);
      }
      if (next(stage, 3, stage.group(2).size() <= 1, stage.past(12))) {
         stage.wake(3);
      }
      if (next(stage, 4, stage.group(3).size() <= 1, stage.past(-8))) {
         stage.wake(4);
      }
      if (stage.memory.containsKey("moment")) {
         this.moment(stage);
      } else if (stage.down(1) && stage.down(2) && stage.down(3) && stage.down(4) && stage.hunters().stream().anyMatch(p -> circled(stage, p)) || stage.memory.containsKey("show")) {
         once(stage, "moment");
      }
      if (stage.memory.containsKey("fight")) {
         int t = stage.memory.merge("fight", 1, Integer::sum);
         int lost = 5 - stage.group(5).size() - stage.group(6).size() - (int)stage.group(7).stream().filter(Floor07Wheeler.class::isInstance).count();
         if ((lost >= 1 || t > 500 || stirred(stage, 6)) && once(stage, "woke6")) {
            stage.wake(6);
            SETS.get(stage).chains.state(3);
            snap(stage, -26);
         }
         if ((lost >= 2 || t > 1000 || stirred(stage, 7)) && once(stage, "woke7")) {
            stage.wake(7);
            SETS.get(stage).chains.state(4);
            snap(stage, -31);
         }
      }
   }

   /** The next group wakes when a hunter comes far enough, or by itself 8 seconds after the one before it is beaten: nobody has to look for it. */
   private static boolean next(FloorStage stage, int group, boolean beaten, boolean near) {
      if (!beaten || !stage.memory.containsKey("woke" + (group - 1)) || stage.memory.containsKey("woke" + group)) {
         return false;
      }
      int rest = stage.memory.merge("rest" + group, 1, Integer::sum);
      return (near || rest > 160) && once(stage, "woke" + group);
   }

   /** Someone of it was struck, and all of it is awake. */
   private static boolean stirred(FloorStage stage, int group) {
      return stage.group(group).stream().anyMatch(m -> !m.asleep());
   }

   private static void snap(FloorStage stage, double z) {
      for (int side = -1; side <= 1; side += 2) {
         stage.sound(SoundEvents.CHAIN_BREAK, side * 2, 1, z, 2.5F, 0.6F);
         stage.sound(SoundEvents.ANVIL_LAND, side * 2, 1, z, 0.7F, 1.6F);
      }
   }

   /** Six ripples, and then the chains. Nothing in it does harm. */
   private void moment(FloorStage stage) {
      int t = get(stage, "moment");
      if (t > 345) {
         return;
      }
      if (t == 259 && stage.hunters().stream().noneMatch(p -> circled(stage, p)) && !stage.memory.containsKey("show")) {
         return; // it waits for them
      }
      stage.memory.put("moment", t + 1);
      ServerPlayer hunter = stage.everyone().stream().filter(p -> circled(stage, p)).findFirst().orElse(null);
      if (t == 1) {
         FloorProp six = stage.prop("six", 0, 0, -28, 0, 0);
         six.passing(275);
      }
      if (t >= 30 && t < 220 && t % 10 == 0) {
         // each line has its own note, and is heard where it is
         int lines = Math.min(6, 1 + Math.max(0, t - 40) / 20), i = t / 10 % 6;
         if (i < lines) {
            double a = Math.PI * 2 * i / 6 + t * 0.03, r = t < 130 ? 12 : 7, hx = hunter == null ? 0 : stage.x(hunter.getX()), hz = hunter == null ? -28 : stage.z(hunter.getZ());
            stage.sound(SoundEvents.AMETHYST_BLOCK_RESONATE, hx + Math.cos(a) * r, 0, hz + Math.sin(a) * r, 1.8F, new float[] {0.5F, 0.6F, 0.67F, 0.75F, 0.89F, 1.0F}[i]);
         }
      }
      if (t == 260) {
         SETS.get(stage).chains.state(1);
      }
      if (t >= 260 && t < 280 && (t < 268 ? t % 4 == 0 : t % 2 == 0)) {
         stage.sound(SoundEvents.CHAIN_PLACE, 0, 1, -30, 2.0F, 0.6F + (t - 260) * 0.03F);
      }
      if (t == 280) {
         stage.sound(SoundEvents.ANVIL_LAND, 0, 2, -38, 1.4F, 0.5F);
         stage.sound(SoundEvents.WOOD_BREAK, 0, 3, CARRIAGE, 2.5F, 0.4F);
         stage.sound(SoundEvents.ARMOR_EQUIP_LEATHER.value(), 0, 3, CARRIAGE, 2.5F, 0.4F);
         SETS.get(stage).carriage.state(1);
      }
      if (t == 290) {
         stage.sound(SoundEvents.WOODEN_DOOR_OPEN, 0, 3, CARRIAGE, 2.5F, 0.4F);
      }
      if (t == 300) {
         for (int g = 5; g <= 7; g++) {
            for (FloorMob mob : stage.group(g)) {
               if (mob instanceof Floor07Beast beast && beast.asleep()) {
                  beast.harness(true);
                  stage.level.sendParticles(ParticleTypes.SPLASH, beast.getX(), beast.getY() + 0.7, beast.getZ(), 60, 0.7, 0.2, 1.2, 0.2);
               }
            }
         }
         stage.sound(SoundEvents.DOLPHIN_SPLASH, 0, 0, -26, 2.5F, 0.5F);
         stage.sound(SoundEvents.GENERIC_SPLASH, 0, 0, -20, 2.0F, 0.5F);
      }
      if (t >= 340 && once(stage, "fight")) {
         SETS.get(stage).chains.state(2);
         snap(stage, -21);
         stage.wake(5);
      }
   }

   /** Drips, and now and then one sound from far off. */
   private void air(FloorStage stage) {
      int t = get(stage, "moment");
      boolean hush = t > 0 && t < 345;
      if (hush || stage.everyone().isEmpty()) {
         return;
      }
      var random = stage.level.random;
      if (stage.age % 14 == 0) {
         ServerPlayer near = stage.everyone().get(random.nextInt(stage.everyone().size()));
         int x = (int)Math.round(stage.x(near.getX())) + random.nextInt(25) - 12, z = (int)Math.round(stage.z(near.getZ())) + random.nextInt(25) - 12;
         if (Floor07Water.walks(x, z) && Floor07Water.wet(x, z)) {
            Vec3 at = stage.world(x, 0, z);
            stage.level.sendParticles(ParticleTypes.FALLING_WATER, at.x, at.y + 6, at.z, 1, 0, 0, 0, 0);
            stage.level.sendParticles(ParticleTypes.CLOUD, at.x, at.y + 0.3, at.z, 1, 2.0, 0.05, 2.0, 0.003);
            stage.after(18, () -> {
               stage.level.sendParticles(ParticleTypes.SPLASH, at.x, at.y - 0.05, at.z, 3, 0.05, 0, 0.05, 0.02);
               stage.sound(SoundEvents.POINTED_DRIPSTONE_DRIP_WATER, x, 0, z, 0.7F, 0.6F + random.nextFloat() * 0.3F);
            });
         }
      }
      if (stage.age % 180 == 1) {
         for (ServerPlayer player : stage.everyone()) {
            player.playNotifySound(SoundEvents.CONDUIT_AMBIENT, net.minecraft.sounds.SoundSource.AMBIENT, 0.25F, 0.5F);
         }
      }
      if (stage.age >= get(stage, "far")) {
         stage.memory.put("far", stage.age + 200 + random.nextInt(300));
         double x = random.nextInt(90) - 45, z = random.nextInt(90) - 50;
         switch (random.nextInt(4)) {
            case 0 -> stage.sound(SoundEvents.CHAIN_STEP, x, 6, z, 1.6F, 0.5F);
            case 1 -> stage.sound(SoundEvents.WOODEN_DOOR_OPEN, x, 4, z, 0.9F, 0.4F);
            case 2 -> stage.sound(SoundEvents.ARMOR_EQUIP_LEATHER.value(), x, 5, z, 2.0F, 0.4F);
            default -> stage.sound(SoundEvents.BOAT_PADDLE_WATER, x, 0, z, 1.6F, 0.4F);
         }
      }
   }

   @Override
   protected void won(FloorStage stage) {
      SETS.get(stage).hall.state(1);
      SETS.get(stage).carriage.state(2);
      stage.prop("prints", 0, 0, 0, 0, 0);
      stage.after(60, () -> stage.sound(SoundEvents.WOODEN_DOOR_CLOSE, 0, 3, CARRIAGE, 2.5F, 0.4F));
      for (int i = 0; i < 6; i++) {
         int k = i;
         stage.after(10 + i * 24, () -> stage.sound(SoundEvents.AMETHYST_BLOCK_RESONATE, 0, 0, -32 + k * 4, 2.0F, 0.9F - k * 0.07F));
      }
   }
}
