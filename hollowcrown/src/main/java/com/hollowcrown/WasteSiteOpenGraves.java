package com.hollowcrown;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Tobit Crake's yard (docs/overhaul/WASTELAND.md, 5.6): a sunken graveyard with 44 open graves, three of them his own size,
 * one deep one beside them that is not empty, and three tombs whose stairs meet in passages below.
 * DOORS and LARGE are the same numbers as in AshLordCrake. No block in a static field: ground() is asked before there are any.
 */
final class WasteSiteOpenGraves extends WasteSite {
   private static final int[][] DOORS = {{-20, -13}, {20, -13}, {0, 23}}, LARGE = {{-9, 6}, {9, 6}, {0, -13}};
   private static final int GRAVES = 41, DEEP = 5, FLAT = 35, DOWN = 7;

   WasteSiteOpenGraves() {
      super("open-graves");
   }

   @Override
   double ground(double dx, double dz, double land) {
      double s = Terrain.smooth(FLAT - 1, this.reach + 8, Math.hypot(dx, dz));
      return (Math.floor(this.middle()) - DEEP) * (1 - s) + land * s;
   }

   @Override
   LordGround.Lord lord() {
      return LordGround.Lord.ash("crake", "acr", EntityType.HUSK, 26000, 190).at(0, 0, 90);
   }

   /** A lantern going from tomb to tomb. */
   @Override
   void seen(ServerLevel level) {
      double t = level.getGameTime() / 260.0, share = t - Math.floor(t);
      int[] a = DOORS[(int) (Math.floor(t) % 3)], b = DOORS[(int) ((Math.floor(t) + 1) % 3)];
      double x = this.x + 0.5 + (a[0] + (b[0] - a[0]) * share) * 0.8, z = this.z + 0.5 + (a[1] + (b[1] - a[1]) * share) * 0.8, y = this.middle() - DEEP + 6.5;
      for (ServerPlayer player : level.players()) {
         double far = Math.hypot(player.getX() - x, player.getZ() - z);
         if (far > 40 && far < 340) {
            level.sendParticles(player, ParticleTypes.FLAME, true, x, y, z, level.isNight() ? 26 : 12, 0.35, 0.5, 0.35, 0.004);
            level.sendParticles(player, ParticleTypes.CAMPFIRE_SIGNAL_SMOKE, true, x, y + 1.5, z, 2, 0.2, 0.3, 0.2, 0.01);
         }
      }
   }

   // ---------------------------------------------------------------- building

   private static BlockState tile() {
      return Blocks.DEEPSLATE_TILES.defaultBlockState();
   }

   @Override
   void build(WasteKit k) {
      WasteKit.Stuff earth = k.worn(Blocks.PODZOL, Blocks.COARSE_DIRT, Blocks.ROOTED_DIRT, Blocks.GRAVEL), stone = k.worn(Blocks.STONE_BRICKS, Blocks.CRACKED_STONE_BRICKS, Blocks.COBBLESTONE, Blocks.MOSSY_COBBLESTONE);
      int f = k.g(0, 0);
      for (int x = -FLAT; x <= FLAT; x++) {
         for (int z = -FLAT; z <= FLAT; z++) {
            if (Math.hypot(x, z) < FLAT + 0.5) {
               k.set(x, k.g(x, z), z, earth);
            }
         }
      }
      this.way(k, stone);
      this.fence(k, stone);
      this.passages(k, f);
      for (int i = 0; i < 3; i++) {
         this.tomb(k, i, f);
      }
      for (int[] at : LARGE) {
         this.large(k, at[0], at[1], f);
      }
      this.best(k, 0, -25, f);
      this.graves(k, earth);
      this.trees(k);
      this.shed(k, f);
      k.drifts(0.3);
   }

   /** The road through the yard from west to east, worn into the ground, steps where it goes down. */
   private void way(WasteKit k, WasteKit.Stuff stone) {
      for (int x = -45; x <= 45; x++) {
         int bend = (int) Math.round(1.6 * Math.sin(x * 0.11));
         for (int z = bend - 2; z <= bend + 2; z++) {
            if (Math.hypot(x, z) > 45 || Math.abs(z - bend) == 2 && k.chance(x, 1, z) < 0.45 || k.chance(x, 2, z) < 0.1) {
               continue;
            }
            int g = k.g(x, z);
            k.set(x, g, z, stone);
            k.set(x, g + 1, z, WasteKit.AIR);
            k.keep(x, z);
            // half a step up wherever the next one is higher
            for (Direction d : new Direction[] {Direction.EAST, Direction.WEST}) {
               if (k.g(x + d.getStepX(), z) > g) {
                  k.set(x, g + 1, z, WasteKit.stair(Blocks.COBBLESTONE_STAIRS, d));
               }
            }
         }
      }
   }

   /** Iron rails on the rim, long since leaning out of their posts, and a gate at each end of the road. */
   private void fence(WasteKit k, WasteKit.Stuff stone) {
      java.util.Set<Long> done = new java.util.HashSet<>();
      for (int i = 0; i < 720; i++) {
         double a = Math.PI * 2 * i / 720;
         int x = (int) Math.round(Math.cos(a) * 41), z = (int) Math.round(Math.sin(a) * 41), g = k.g(x, z);
         if (Math.abs(z) < 6 || !done.add((long) x << 32 | z & 0xFFFFFFFFL)) {
            continue;
         }
         boolean post = i % 36 < 2, gone = k.noise(x, z, 9, 4) > 0.35;
         if (post) {
            k.foot(x, z, g + (gone ? 1 : 3), stone);
            if (!gone) {
               k.set(x, g + 4, z, WasteKit.slab(Blocks.STONE_BRICK_SLAB, false));
            }
         } else if (!gone) {
            k.set(x, g, z, stone);
            k.set(x, g + 1, z, Blocks.IRON_BARS);
            if (k.chance(x, 3, z) > 0.12) {
               k.set(x, g + 2, z, Blocks.IRON_BARS);
            }
         }
      }
      for (int side = -1; side <= 1; side += 2) {
         int x = side * 41, bend = (int) Math.round(1.6 * Math.sin(x * 0.11)), top = Math.max(k.g(x, bend - 4), k.g(x, bend + 4)) + 7;
         for (int d = -1; d <= 1; d += 2) {
            int z = bend + d * 4;
            for (int a = 0; a <= 1; a++) {
               k.foot(x + a * side, z, top - (side > 0 && d > 0 ? 3 : 0), stone);
               k.foot(x + a * side, z + d, top - 2 - (side > 0 && d > 0 ? 3 : 0), stone);
            }
         }
         if (side < 0) {
            // the western arch still stands, a lamp under it
            for (int z = -4; z <= 4; z++) {
               int w = Math.abs(z);
               Direction outward = z < 0 ? Direction.NORTH : Direction.SOUTH, inward = outward.getOpposite();
               for (int a = 0; a <= 1; a++) {
                  int px = x + a * side, pz = bend + z;
                  if (w == 3) {
                     k.set(px, top, pz, WasteKit.under(Blocks.STONE_BRICK_STAIRS, outward));
                  }
                  if (w >= 2) {
                     k.set(px, top + 1, pz, w == 2 ? WasteKit.under(Blocks.STONE_BRICK_STAIRS, outward) : stone.at(px, top + 1, pz));
                  }
                  k.set(px, top + 2, pz, w == 4 ? WasteKit.stair(Blocks.STONE_BRICK_STAIRS, inward) : stone.at(px, top + 2, pz));
                  if (w <= 2) {
                     k.set(px, top + 3, pz, w == 2 ? WasteKit.stair(Blocks.STONE_BRICK_STAIRS, inward) : Blocks.CHISELED_STONE_BRICKS.defaultBlockState());
                  }
                  if (w == 0) {
                     k.set(px, top + 4, pz, WasteKit.slab(Blocks.STONE_BRICK_SLAB, false));
                  }
               }
            }
            k.set(x, top + 1, bend, Blocks.CHAIN);
            k.set(x, top, bend, Blocks.SOUL_LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
         } else {
            // the eastern one lies where it fell
            k.heap(x - 3, bend + 7, 4, (a, b) -> 2.4 - 0.75 * Math.hypot(a - x + 3, b - bend - 7), stone, false);
         }
      }
   }

   /** u goes out from the middle through the door, v along the front. */
   private static int[] at(int tomb, int u, int v) {
      int[] d = DOORS[tomb];
      return switch (tomb) {
         case 0 -> new int[] {d[0] - u, d[1] + v};
         case 1 -> new int[] {d[0] + u, d[1] + v};
         default -> new int[] {d[0] + v, d[1] + u};
      };
   }

   private static Direction out(int tomb) {
      return tomb == 0 ? Direction.WEST : tomb == 1 ? Direction.EAST : Direction.SOUTH;
   }

   private static void put(WasteKit k, int tomb, int u, int y, int v, BlockState s) {
      int[] p = at(tomb, u, v);
      k.set(p[0], y, p[1], s);
   }

   private static void put(WasteKit k, int tomb, int u, int y, int v, WasteKit.Stuff s) {
      int[] p = at(tomb, u, v);
      k.set(p[0], y, p[1], s);
   }

   private void tomb(WasteKit k, int i, int f) {
      WasteKit.Stuff wall = switch (i) {
         case 0 -> k.worn(Blocks.DEEPSLATE_BRICKS, Blocks.CRACKED_DEEPSLATE_BRICKS, Blocks.COBBLED_DEEPSLATE);
         case 1 -> k.worn(Blocks.TUFF_BRICKS, Blocks.POLISHED_TUFF, Blocks.TUFF);
         default -> k.worn(Blocks.STONE_BRICKS, Blocks.CRACKED_STONE_BRICKS, Blocks.MOSSY_STONE_BRICKS);
      };
      Block stairs = i == 0 ? Blocks.DEEPSLATE_TILE_STAIRS : i == 1 ? Blocks.TUFF_BRICK_STAIRS : Blocks.STONE_BRICK_STAIRS;
      Block roof = i == 0 ? Blocks.DEEPSLATE_TILES : i == 1 ? Blocks.CHISELED_TUFF_BRICKS : Blocks.POLISHED_ANDESITE;
      Direction out = out(i), left = out.getClockWise(), toV = i == 2 ? Direction.EAST : Direction.SOUTH;
      for (int u = -2; u <= 9; u++) {
         for (int v = -4; v <= 4; v++) {
            int[] p = at(i, u, v);
            k.keep(p[0], p[1]);
            if (u < 0) {
               // the porch
               if (Math.abs(v) <= 3) {
                  put(k, i, u, f, v, Blocks.POLISHED_DEEPSLATE.defaultBlockState());
                  put(k, i, u, f + 4, v, wall);
                  for (int y = f + 1; y < f + 4; y++) {
                     put(k, i, u, y, v, WasteKit.AIR);
                  }
               }
               if (u == -2 && Math.abs(v) == 3) {
                  for (int y = f + 1; y <= f + 3; y++) {
                     put(k, i, u, y, v, Blocks.POLISHED_BASALT.defaultBlockState());
                  }
               }
               continue;
            }
            boolean edge = u == 0 || u == 9 || Math.abs(v) == 4;
            k.foot(p[0], p[1], f, WasteKit.of(Blocks.POLISHED_DEEPSLATE));
            for (int y = f + 1; y <= f + 5; y++) {
               put(k, i, u, y, v, edge ? wall : WasteKit.of(Blocks.AIR));
            }
            // a gabled roof, its ridge along the way in
            int h = 4 - Math.abs(v);
            for (int y = 0; y <= h; y++) {
               boolean skin = y == h;
               put(k, i, u, f + 6 + y, v, skin && v != 0 ? WasteKit.stair(stairs, v < 0 ? toV : toV.getOpposite()) : (y < h && !edge && y > 0) ? WasteKit.AIR : roof.defaultBlockState());
            }
         }
      }
      // the doorway: his height, and black behind
      for (int v = -1; v <= 1; v++) {
         for (int y = f + 1; y <= f + 4; y++) {
            put(k, i, 0, y, v, y == f + 4 && v != 0 ? WasteKit.under(stairs, v < 0 ? toV.getOpposite() : toV) : WasteKit.AIR);
         }
      }
      put(k, i, 0, f + 5, 0, Blocks.CHISELED_DEEPSLATE.defaultBlockState());
      // the stair begins at the far end and goes back under the door
      for (int s = 0; s <= DOWN; s++) {
         int u = 7 - s, y = f - s;
         for (int v = -1; v <= 1; v++) {
            for (int up = 1; up <= (u >= 2 ? s : 4); up++) {
               put(k, i, u, y + up, v, WasteKit.AIR);
            }
            put(k, i, u, y, v, s == 0 ? tile() : s == DOWN ? tile() : WasteKit.stair(Blocks.COBBLED_DEEPSLATE_STAIRS, out));
            put(k, i, u, y - 1, v, wall);
         }
         for (int v = -2; v <= 2; v += 4) {
            for (int up = -1; up <= Math.min(4, s - 1); up++) {
               put(k, i, u, y + up, v, wall);
            }
         }
      }
      // rails round the hole, a coffin on each side, a light
      for (int u = 2; u <= 6; u++) {
         for (int v = -2; v <= 2; v += 4) {
            if (u % 2 == 0) {
               continue;
            }
            put(k, i, u, f + 1, v, Blocks.CHAIN.defaultBlockState());
         }
      }
      for (int v = -3; v <= 3; v += 6) {
         for (int u = 3; u <= 5; u++) {
            put(k, i, u, f + 1, v, u == 4 ? Blocks.POLISHED_DEEPSLATE.defaultBlockState() : WasteKit.stair(Blocks.POLISHED_DEEPSLATE_STAIRS, u == 3 ? out : out.getOpposite()));
         }
         put(k, i, 4, f + 2, v, Blocks.WHITE_CANDLE.defaultBlockState().setValue(CandleBlock.CANDLES, 2 + i % 2).setValue(CandleBlock.LIT, true));
      }
      put(k, i, 8, f + 5, 0, Blocks.SOUL_LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
   }

   private void hollow(WasteKit k, int x0, int z0, int x1, int z1, int floor, int high, WasteKit.Stuff wall) {
      for (int x = x0 - 1; x <= x1 + 1; x++) {
         for (int z = z0 - 1; z <= z1 + 1; z++) {
            boolean edge = x < x0 || x > x1 || z < z0 || z > z1;
            for (int y = floor; y <= floor + high + 1; y++) {
               BlockState now = k.p.get(x, y, z);
               if (edge || y == floor || y == floor + high + 1) {
                  if (now == null || !now.isAir()) {
                     k.set(x, y, z, y == floor && !edge ? k.worn(Blocks.DEEPSLATE_TILES, Blocks.CRACKED_DEEPSLATE_TILES, Blocks.COARSE_DIRT).at(x, y, z) : wall.at(x, y, z));
                  }
               } else {
                  k.set(x, y, z, WasteKit.AIR);
               }
            }
         }
      }
   }

   /** From the two western and eastern tombs along one line, from the third to it, and a chamber where the middle of the yard is. */
   private void passages(WasteKit k, int f) {
      int b = f - DOWN;
      WasteKit.Stuff wall = k.worn(Blocks.COBBLED_DEEPSLATE, Blocks.DEEPSLATE_BRICKS, Blocks.PACKED_MUD, Blocks.ROOTED_DIRT);
      this.hollow(k, -21, -14, 21, -12, b, 3, wall);
      this.hollow(k, -1, -12, 1, 23, b, 3, wall);
      this.hollow(k, -5, -4, 5, 4, b, 4, wall);
      // through where they meet
      for (int y = b + 1; y <= b + 3; y++) {
         for (int v = -1; v <= 1; v++) {
            for (int z : new int[] {-12, -11, -5, -4, 4, 5}) {
               k.set(v, y, z, WasteKit.AIR);
            }
         }
      }
      // roots, shelves for the dead, few lights
      for (int x = -18; x <= 18; x += 6) {
         if (Math.abs(x) < 3) {
            continue;
         }
         for (int d = -1; d <= 1; d += 2) {
            int z = -13 + d * 2;
            for (int a = 0; a <= 2; a++) {
               k.set(x + a, b + 2, z + d, wall);
               k.set(x + a, b + 1, z, Blocks.BONE_BLOCK.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.X));
               k.set(x + a, b + 2, z, k.chance(x + a, 7, z) < 0.5 ? Blocks.SKELETON_SKULL.defaultBlockState() : WasteKit.AIR);
               k.set(x + a, b + 1, z + d, wall);
            }
         }
      }
      for (int[] at : new int[][] {{-12, -13}, {12, -13}, {0, 15}}) {
         k.set(at[0], b + 3, at[1], Blocks.SOUL_LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
      }
      // the chamber: his bench, his tools, stones begun
      for (int x = -5; x <= 5; x += 10) {
         for (int z = -4; z <= 4; z += 8) {
            for (int y = b + 1; y <= b + 4; y++) {
               k.set(x, y, z, Blocks.POLISHED_BASALT);
            }
         }
      }
      k.set(-4, b + 1, 0, Blocks.STONECUTTER);
      k.set(-4, b + 1, 1, Blocks.STRIPPED_DARK_OAK_LOG);
      k.set(-4, b + 2, 1, Blocks.CANDLE.defaultBlockState().setValue(CandleBlock.CANDLES, 3).setValue(CandleBlock.LIT, true));
      for (int z = -2; z <= 2; z += 2) {
         k.set(4, b + 1, z, Blocks.CHISELED_STONE_BRICKS);
         k.set(4, b + 2, z, z == 0 ? WasteKit.slab(Blocks.STONE_BRICK_SLAB, false) : WasteKit.AIR);
      }
      // the hidden find: behind a curtain of roots off the third tomb's passage, with a lectern free for the story's v32
      this.hollow(k, 3, 16, 6, 19, b, 3, wall);
      for (int y = b + 1; y <= b + 2; y++) {
         k.set(2, y, 17, y == b + 2 ? Blocks.HANGING_ROOTS.defaultBlockState() : WasteKit.AIR);
      }
      k.chest(6, b + 1, 18, Direction.WEST, "ruin");
      k.set(5, b + 1, 16, Blocks.LECTERN.defaultBlockState().setValue(LecternBlock.FACING, Direction.SOUTH));
      k.set(3, b + 1, 19, Blocks.CANDLE.defaultBlockState().setValue(CandleBlock.CANDLES, 2).setValue(CandleBlock.LIT, true));
      // bright enough to find the desk under a shader too
      k.set(5, b + 3, 17, Blocks.LANTERN.defaultBlockState().setValue(net.minecraft.world.level.block.LanternBlock.HANGING, true));
   }

   /** One of the three that fit him: three by five, a kerb, a headboard nobody has written on. */
   private void large(WasteKit k, int x, int z, int f) {
      for (int a = -2; a <= 2; a++) {
         for (int b = -3; b <= 3; b++) {
            boolean edge = Math.abs(a) == 2 || Math.abs(b) == 3;
            k.keep(x + a, z + b);
            k.set(x + a, f, z + b, edge ? k.worn(Blocks.POLISHED_DEEPSLATE, Blocks.COBBLED_DEEPSLATE).at(x + a, f, z + b) : WasteKit.AIR);
            k.set(x + a, f - 1, z + b, edge ? tile() : Blocks.PODZOL.defaultBlockState());
            k.set(x + a, f + 1, z + b, WasteKit.AIR);
         }
      }
      int head = z > 0 ? z + 4 : z - 4; // never on the road
      for (int a = -1; a <= 1; a++) {
         k.keep(x + a, head);
         k.set(x + a, f + 1, head, Blocks.POLISHED_DEEPSLATE);
         k.set(x + a, f, head, tile());
         k.set(x + a, f + 2, head, a == 0 ? Blocks.POLISHED_DEEPSLATE.defaultBlockState() : WasteKit.stair(Blocks.POLISHED_DEEPSLATE_STAIRS, a < 0 ? Direction.EAST : Direction.WEST));
      }
   }

   /** The best grave of the yard: three deep, sides like a table, candles kept burning, and somebody in it already. */
   private void best(WasteKit k, int x, int z, int f) {
      for (int a = -3; a <= 3; a++) {
         for (int b = -4; b <= 4; b++) {
            int m = Math.max(Math.abs(a) - 1, Math.abs(b) - 2); // 0 and less inside, 1 the wall, 2 the kerb
            k.keep(x + a, z + b);
            k.set(x + a, f + 1, z + b, WasteKit.AIR);
            if (m <= 0) {
               k.set(x + a, f - 3, z + b, Blocks.POLISHED_DEEPSLATE);
               k.clear(x + a, z + b, f - 2, f);
            } else {
               for (int y = f - 3; y <= f; y++) {
                  k.set(x + a, y, z + b, y == f ? Blocks.SMOOTH_STONE : Blocks.POLISHED_DEEPSLATE);
               }
            }
         }
      }
      for (int b = -1; b <= 1; b++) {
         k.set(x, f - 2, z + b, WasteKit.log(Blocks.STRIPPED_DARK_OAK_WOOD, Direction.Axis.Z));
         k.set(x, f - 1, z + b, Blocks.WHITE_CARPET);
      }
      for (int y = f - 2; y <= f; y++) {
         k.set(x + 1, y, z + 2, WasteKit.ladder(Direction.NORTH));
      }
      for (int a = -3; a <= 3; a += 6) {
         for (int b = -4; b <= 4; b += 4) {
            k.set(x + a, f + 1, z + b, Blocks.WHITE_CANDLE.defaultBlockState().setValue(CandleBlock.CANDLES, 2 + Math.abs(b) / 4).setValue(CandleBlock.LIT, true));
         }
      }
      // its stone has no name on it either, but this one has been polished
      for (int a = -1; a <= 1; a++) {
         k.set(x + a, f + 1, z - 4, Blocks.POLISHED_DIORITE);
         k.set(x + a, f + 2, z - 4, a == 0 ? Blocks.POLISHED_DIORITE.defaultBlockState() : WasteKit.stair(Blocks.POLISHED_DIORITE_STAIRS, a < 0 ? Direction.EAST : Direction.WEST));
      }
   }

   private static boolean free(int x, int z) {
      if (Math.abs(x) < 6 && z > -32 && z < -18) {
         return false;
      }
      if (Math.hypot(x, z) > FLAT - 2 || Math.hypot(x, z) < 6 || Math.abs(z) < 5) {
         return false;
      }
      for (int[] d : LARGE) {
         if (Math.abs(x - d[0]) < 5 && z > d[1] - 7 && z < d[1] + 7) {
            return false;
         }
      }
      if (Math.abs(x) > 14 && Math.abs(x) < 32 && Math.abs(z + 13) < 7 || Math.abs(x) < 7 && z > 17) {
         return false;
      }
      return !(x > 18 && x < 28 && z > 12 && z < 22);
   }

   private void graves(WasteKit k, WasteKit.Stuff earth) {
      List<int[]> all = new ArrayList<>();
      for (int row = -32; row <= 32; row += 6) {
         for (int x = -32; x <= 32; x += 4) {
            int at = x + Math.floorMod(row / 6, 2) * 2, z = row + (k.chance(x, 5, row) < 0.4 ? 1 : 0);
            if (free(at, z)) {
               all.add(new int[] {at, z});
            }
         }
      }
      // those nearest the edge stay lawn if there are more than he counts
      all.sort(java.util.Comparator.comparingDouble(p -> Math.hypot(p[0], p[1])));
      if (all.size() < GRAVES) {
         throw new IllegalStateException("only " + all.size() + " graves fit");
      }
      for (int i = 0; i < GRAVES; i++) {
         int x = all.get(i)[0], z = all.get(i)[1], g = k.g(x, z);
         for (int b = 0; b <= 2; b++) {
            k.set(x, g, z + b, WasteKit.AIR);
            k.set(x, g + 1, z + b, WasteKit.AIR);
            k.set(x, g - 1, z + b, k.chance(x, 6, z + b) < 0.12 ? Blocks.BONE_BLOCK : Blocks.ROOTED_DIRT);
            k.keep(x, z + b);
         }
         // what came out of it lies beside it, and the spade's work is still sharp
         int side = k.chance(x, 8, z) < 0.5 ? 1 : -1;
         for (int b = 0; b <= 2; b++) {
            if (k.chance(x, 9, z + b) < 0.75) {
               k.set(x + side, g + 1, z + b, b == 1 ? Blocks.COARSE_DIRT.defaultBlockState() : WasteKit.slab(Blocks.MUD_BRICK_SLAB, false));
            }
         }
         int kind = (int) (k.chance(x, 10, z) * 6);
         k.set(x, g, z - 1, earth);
         switch (kind) {
            case 0 -> k.set(x, g + 1, z - 1, Blocks.STONE_BRICK_WALL);
            case 1 -> {
               k.set(x, g + 1, z - 1, Blocks.COBBLED_DEEPSLATE_WALL);
               k.set(x, g + 2, z - 1, Blocks.COBBLED_DEEPSLATE_WALL);
            }
            case 2 -> k.set(x, g + 1, z - 1, WasteKit.stair(Blocks.STONE_BRICK_STAIRS, Direction.NORTH));
            case 3 -> {
               k.set(x, g + 1, z - 1, Blocks.SPRUCE_FENCE);
               k.set(x, g + 2, z - 1, Blocks.SPRUCE_FENCE);
            }
            case 4 -> k.set(x, g + 1, z - 1, Blocks.CHISELED_STONE_BRICKS);
            default -> {
               k.set(x, g + 1, z - 1, Blocks.POLISHED_ANDESITE);
               k.set(x, g + 2, z - 1, WasteKit.slab(Blocks.POLISHED_ANDESITE_SLAB, false));
            }
         }
         if (i % 9 == 4) {
            k.set(x - side, g + 1, z - 1, Blocks.CANDLE.defaultBlockState().setValue(CandleBlock.CANDLES, 1 + i % 3).setValue(CandleBlock.LIT, true));
         }
      }
   }

   private void trees(WasteKit k) {
      for (int[] t : new int[][] {{-30, 14, 9}, {13, 30, 11}, {-13, -31, 10}, {31, 9, 8}}) {
         int x = t[0], z = t[1], g = k.g(x, z), h = t[2];
         k.beam(x, g - 1, z, x + 1, g + h, z, Blocks.DARK_OAK_LOG);
         k.beam(x + 1, g - 1, z, x + 1, g + 2, z, Blocks.DARK_OAK_LOG);
         for (int i = 0; i < 6; i++) {
            double a = i * 2.4 + x, l = 5.6 - i * 0.6;
            this.limb(k, x, g + (int) (h * (0.45 + 0.1 * i)), z, Math.cos(a) * l, 3, Math.sin(a) * l);
         }
      }
   }

   /** A bare branch, every piece touching the last one, twigs at its end. */
   private void limb(WasteKit k, int x, int y, int z, double dx, double dy, double dz) {
      double l = Math.abs(dx) + dy + Math.abs(dz), sx = 0, sy = 0, sz = 0;
      int n = (int) Math.round(l);
      for (int i = 1; i <= n; i++) {
         double t = (double) i / n, ax = Math.abs(dx * t - sx), ay = dy * t - sy, az = Math.abs(dz * t - sz);
         Direction.Axis axis;
         if (ay >= ax && ay >= az) {
            sy++;
            axis = Direction.Axis.Y;
         } else if (ax >= az) {
            sx += Math.signum(dx);
            axis = Direction.Axis.X;
         } else {
            sz += Math.signum(dz);
            axis = Direction.Axis.Z;
         }
         k.set(x + (int) sx, y + (int) sy, z + (int) sz, i > n - 3 ? Blocks.DARK_OAK_FENCE.defaultBlockState() : WasteKit.log(Blocks.DARK_OAK_WOOD, axis));
      }
      k.set(x + (int) sx, y + (int) sy + 1, z + (int) sz, Blocks.DARK_OAK_FENCE);
   }

   /** Where he keeps his things: a lean-to with a bed too short for him. */
   private void shed(WasteKit k, int f) {
      for (int x = 20; x <= 26; x++) {
         for (int z = 14; z <= 19; z++) {
            k.keep(x, z);
            k.foot(x, z, f, k.worn(Blocks.SPRUCE_PLANKS, Blocks.COARSE_DIRT));
            int roof = f + 3 + (z - 13) / 2;
            boolean back = z == 19, side = x == 20 || x == 26;
            for (int y = f + 1; y < roof; y++) {
               k.set(x, y, z, back || side && z > 14 ? k.worn(Blocks.SPRUCE_PLANKS, Blocks.STRIPPED_SPRUCE_WOOD).at(x, y, z) : side ? WasteKit.log(Blocks.DARK_OAK_LOG, Direction.Axis.Y) : WasteKit.AIR);
            }
            k.set(x, roof, z, WasteKit.slab(Blocks.DARK_OAK_SLAB, (z - 13) % 2 == 1));
         }
      }
      k.set(25, f + 1, 18, Blocks.HAY_BLOCK);
      k.set(24, f + 1, 18, Blocks.BROWN_CARPET);
      k.set(23, f + 1, 18, Blocks.BROWN_CARPET);
      k.set(21, f + 1, 18, Blocks.BARREL);
      k.set(21, f + 2, 18, Blocks.LANTERN);
      k.set(21, f + 1, 17, Blocks.GRINDSTONE);
      k.set(25, f + 1, 16, Blocks.DECORATED_POT);
   }
}
