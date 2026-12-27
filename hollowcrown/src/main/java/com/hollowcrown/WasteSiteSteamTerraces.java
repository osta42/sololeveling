package com.hollowcrown;

import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;

/**
 * The Steam Terraces (docs/overhaul/WASTELAND.md, section 6): the old healing spring. White pools in steps up a hill, a path between them, one
 * green tree where the water comes out. A good place: nobody guards it, whoever stands in the water heals slowly, and nothing touches them there.
 */
final class WasteSiteSteamTerraces extends WasteSite {
   private static final String NAME = "steam-terraces";
   private static final Direction N = Direction.NORTH, E = Direction.EAST, S = Direction.SOUTH, W = Direction.WEST;
   /** The hill: its top, how high, how far each pool stands over the last. */
   private static final int TOP_X = 12, TOP_Z = 0, STEPS = 5;
   /** The bath house at the foot of the hill, the island with the tree. */
   private static final int HOUSE_X = -19, HOUSE_Z = 12, TREE_X = 18, TREE_Z = -7;
   /** The part of its health a hunter in the water gets back each second. */
   private static final float HEALS = 0.02F;

   WasteSiteSteamTerraces() {
      super(NAME);
   }

   @Override
   double ground(double dx, double dz, double land) {
      double s = Terrain.smooth(32, 56, Math.hypot(dx, dz));
      return this.middle() * (1 - s) + land * s;
   }

   // ---- its shape

   private static double far(double x, double z) {
      return Math.hypot((x - TOP_X) / (x < TOP_X ? 1.45 : 0.72), (z - TOP_Z) / 1.12);
   }

   /** The hill before it is cut into steps, in pools: 0 to STEPS. */
   private static double hill(double x, double z) {
      return STEPS * Terrain.clamp((25.5 - far(x, z)) / 21);
   }

   /** Which pool a column belongs to, 0 for the land outside. */
   private static int pool(WasteKit k, int x, int z) {
      double h = hill(x + 2.6 * k.noise(x, z, 8, 31), z + 2.6 * k.noise(x, z, 8, 32)) + 0.35 * k.noise(x, z, 5, 33);
      h *= Terrain.smooth(5, 9, Math.hypot(x - HOUSE_X, z - HOUSE_Z)) * (1 - Terrain.smooth(29, 32, Math.hypot(x, z)));
      return (int) Math.floor(Terrain.clamp(h / STEPS) * STEPS);
   }

   private static double pathZ(double x) {
      return 3.2 * Math.sin((x + 30) / 8.5) * Terrain.smooth(-31, -22, x);
   }

   private static boolean path(int x, int z) {
      return x >= -31 && x <= 7 && Math.abs(z - pathZ(x)) <= 1.2;
   }

   private static boolean isle(int x, int z) {
      return Math.hypot(x - TREE_X, z - TREE_Z) < 3.1;
   }

   private static boolean spout(int x, int z) {
      return Math.hypot(x - TOP_X - 4, z - TOP_Z - 1) < 2.4;
   }

   @Override
   void build(WasteKit k) {
      int g = k.y0;
      WasteKit.Stuff white = k.worn(Blocks.CALCITE, Blocks.CALCITE, Blocks.WHITE_TERRACOTTA, Blocks.DRIPSTONE_BLOCK);
      WasteKit.Stuff rust = k.worn(Blocks.DRIPSTONE_BLOCK, Blocks.TERRACOTTA, Blocks.ORANGE_TERRACOTTA, Blocks.WHITE_TERRACOTTA);
      int r = this.reach;
      for (int x = -r; x <= r; x++) {
         for (int z = -r; z <= r; z++) {
            if (Math.hypot(x, z) > r - 1) {
               continue;
            }
            int n = pool(k, x, z);
            if (path(x, z)) {
               this.step(k, g, x, z, white);
               continue;
            }
            if (n == 0) {
               // the ground round the foot is crusted white too, less and less
               if (hill(x, z) > 0 || k.chance(x, 1, z) < 0.6 - Math.hypot(x, z) / 60) {
                  if (Math.hypot(x, z) < 31 && k.noise(x, z, 5, 34) > -0.25) {
                     k.set(x, k.g(x, z), z, white);
                  }
               }
               continue;
            }
            k.keep(x, z);
            int top = g + 2 * n; // the water's own block
            boolean rim = false;
            int lowest = n;
            for (int a = -1; a <= 1; a++) {
               for (int b = -1; b <= 1; b++) {
                  int other = pool(k, x + a, z + b);
                  rim |= other < n || path(x + a, z + b);
                  lowest = Math.min(lowest, other);
               }
            }
            boolean dry = isle(x, z) || spout(x, z);
            k.foot(x, z, g, white);
            for (int y = g; y < top; y++) {
               // where the water has run over, iron has stained the stone
               k.set(x, y, z, rim && lowest < n && k.noise(x * 1.7 + z, z * 1.7 - x, 4, 35) > 0.05 ? rust : white);
            }
            boolean green = Math.hypot(x - TREE_X, z - TREE_Z) < 9 && k.noise(x, z, 3, 36) > -0.1;
            if (rim && !dry) {
               k.set(x, top, z, green ? Blocks.MOSS_BLOCK.defaultBlockState() : k.chance(x, 0, z) < 0.12 ? Blocks.SMOOTH_QUARTZ.defaultBlockState() : white.at(x, top, z));
            } else if (!dry) {
               k.set(x, top, z, Blocks.WATER);
            } else {
               k.set(x, top, z, white);
            }
         }
      }
      this.falls(k, g);
      this.spring(k, g, white);
      this.house(k);
      // seats cut beside the path, one for each second pool
      for (int x : new int[] {-20, -6, 4}) {
         int z = (int) Math.round(pathZ(x)) - 2;
         int y = top(k, x, z, g);
         k.set(x, y + 1, z, WasteKit.stair(Blocks.QUARTZ_STAIRS, N));
         k.set(x + 1, top(k, x + 1, z, g) + 1, z, WasteKit.stair(Blocks.QUARTZ_STAIRS, N));
      }
   }

   private static int top(WasteKit k, int x, int z, int g) {
      int y = g + 14;
      while (y > g - 3 && !k.solid(x, y, z)) {
         y--;
      }
      return y;
   }

   /** The path climbs with the hill, in half blocks. */
   private void step(WasteKit k, int g, int x, int z, WasteKit.Stuff white) {
      double h = Math.round(2 * (2 * hill(x, pathZ(x)))) / 2.0;
      h = Math.min(h, 2 * STEPS);
      int full = g + (int) Math.floor(h);
      k.keep(x, z);
      k.foot(x, z, Math.min(full, k.g(x, z)), white);
      for (int y = Math.min(full, k.g(x, z)); y <= full; y++) {
         k.set(x, y, z, y == full ? k.chance(x, y, z) < 0.3 ? Blocks.POLISHED_DIORITE.defaultBlockState() : Blocks.CALCITE.defaultBlockState() : white.at(x, y, z));
      }
      if (h > Math.floor(h)) {
         k.set(x, full + 1, z, WasteKit.slab(Blocks.POLISHED_DIORITE_SLAB, false));
      }
   }

   /** Here and there the water runs over a rim into the next pool: laid as it would come to rest by itself. */
   private void falls(WasteKit k, int g) {
      for (int x = -28; x <= 30; x++) {
         for (int z = -28; z <= 28; z++) {
            int n = pool(k, x, z);
            if (n < 2 || path(x, z) || k.chance(x, 7, z) > 0.2 || !k.solid(x, g + 2 * n, z) || isle(x, z) || spout(x, z)) {
               continue;
            }
            int top = g + 2 * n;
            for (Direction d : Direction.Plane.HORIZONTAL) {
               int ox = x + d.getStepX(), oz = z + d.getStepZ(), ix = x - d.getStepX(), iz = z - d.getStepZ();
               if (water(k, ix, top, iz) && water(k, ox, top - 2, oz) && pool(k, ox, oz) == n - 1
                     && k.solid(x + d.getStepZ(), top, z + d.getStepX()) && k.solid(x - d.getStepZ(), top, z - d.getStepX())) {
                  k.set(x, top, z, Blocks.WATER);
                  k.set(ox, top, oz, Blocks.WATER.defaultBlockState().setValue(LiquidBlock.LEVEL, 1));
                  k.set(ox, top - 1, oz, Blocks.WATER.defaultBlockState().setValue(LiquidBlock.LEVEL, 8));
                  break;
               }
            }
         }
      }
   }

   private static boolean water(WasteKit k, int x, int y, int z) {
      BlockState s = k.p.get(x, y, z);
      return s != null && s.is(Blocks.WATER) && s.getValue(LiquidBlock.LEVEL) == 0;
   }

   /** The rock the water comes from, and the one tree of the whole ash that is well. */
   private void spring(WasteKit k, int g, WasteKit.Stuff white) {
      int t = g + 2 * STEPS;
      for (int x = TOP_X + 1; x <= TOP_X + 7; x++) {
         for (int z = TOP_Z - 2; z <= TOP_Z + 4; z++) {
            double d = Math.hypot(x - TOP_X - 4, z - TOP_Z - 1);
            if (d < 2.4) {
               int high = (int) Math.round(5.4 - 1.7 * d + 1.2 * k.noise(x, z, 2.5, 37));
               for (int y = t; y <= t + high; y++) {
                  k.set(x, y, z, k.chance(x, y, z) < 0.35 ? Blocks.DRIPSTONE_BLOCK.defaultBlockState() : white.at(x, y, z));
               }
            }
         }
      }
      // out of the rock's west side, a block's fall into the highest pool
      int sx = TOP_X + 2, sz = TOP_Z + 1;
      k.set(sx, t + 1, sz, WasteKit.AIR);
      k.set(sx, t + 2, sz, WasteKit.AIR);
      for (int x = sx - 1; x <= sx; x++) {
         k.set(x, t, sz, Blocks.WATER);
      }
      k.set(sx + 1, t + 2, sz, Blocks.WATER);
      k.set(sx, t + 2, sz, Blocks.WATER.defaultBlockState().setValue(LiquidBlock.LEVEL, 1));
      k.set(sx, t + 1, sz, Blocks.WATER.defaultBlockState().setValue(LiquidBlock.LEVEL, 8));
      for (int side = -1; side <= 1; side += 2) {
         for (int y = t; y <= t + 3; y++) {
            k.set(sx, y, sz + side, white);
            k.set(sx + 1, y, sz + side, white);
         }
      }
      k.set(sx + 1, t + 1, sz, white);
      k.set(sx + 1, t + 3, sz, white);
      k.set(sx + 2, t + 2, sz, white);
      // the island: moss, flowers, an old azalea
      int soil = 0;
      for (int x = TREE_X - 3; x <= TREE_X + 3; x++) {
         for (int z = TREE_Z - 3; z <= TREE_Z + 3; z++) {
            if (isle(x, z)) {
               soil = Math.max(soil, g + 2 * pool(k, x, z) + 1);
            }
         }
      }
      for (int x = TREE_X - 3; x <= TREE_X + 3; x++) {
         for (int z = TREE_Z - 3; z <= TREE_Z + 3; z++) {
            double d = Math.hypot(x - TREE_X, z - TREE_Z);
            if (d < 3.1) {
               int y = d < 1.7 ? soil : soil - 1;
               for (int b = soil - 4; b < y; b++) {
                  k.set(x, b, z, b < y - 1 ? Blocks.CALCITE : Blocks.ROOTED_DIRT);
               }
               k.set(x, y, z, Blocks.MOSS_BLOCK);
               double c = k.chance(x, 3, z);
               if (d > 0.5 && c < 0.75) {
                  k.set(x, y + 1, z, c < 0.18 ? Blocks.AZURE_BLUET : c < 0.3 ? Blocks.WHITE_TULIP : c < 0.5 ? Blocks.SHORT_GRASS : c < 0.6 ? Blocks.FERN : Blocks.MOSS_CARPET);
               }
            }
         }
      }
      double[][] trunk = {{0, 1, 0}, {0, 2, 0}, {0, 3, 0}, {-1, 4, 0}, {-1, 5, 0}, {-1, 6, 1}, {1, 4, 0}, {2, 5, -1}, {2, 6, -1}};
      for (double[] b : trunk) {
         k.set(TREE_X + (int) b[0], soil + (int) b[1], TREE_Z + (int) b[2], WasteKit.log(Blocks.OAK_LOG, Direction.Axis.Y));
      }
      for (int x = -5; x <= 6; x++) {
         for (int z = -5; z <= 5; z++) {
            for (int y = 4; y <= 9; y++) {
               double a = Math.hypot(Math.hypot(x + 1.3, z - 0.8), 1.5 * (y - 6.6)), b = Math.hypot(Math.hypot(x - 2.2, z + 1.2), 1.5 * (y - 6.8));
               if (Math.min(a, b) < 2.9 + 0.8 * (k.chance(x + 40, y, z) - 0.5) && !k.solid(TREE_X + x, soil + y, TREE_Z + z)) {
                  Block leaf = k.chance(x, y, z + 40) < 0.33 ? Blocks.FLOWERING_AZALEA_LEAVES : Blocks.AZALEA_LEAVES;
                  k.set(TREE_X + x, soil + y, TREE_Z + z, leaf.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true));
               }
            }
         }
      }
   }

   /** Where people once left their clothes: a floor, five of six pillars, half a roof. Nobody keeps it any more, and nobody has spoiled it. */
   private void house(WasteKit k) {
      int g = k.y0;
      WasteKit.Stuff stone = k.worn(Blocks.SMOOTH_QUARTZ, Blocks.CALCITE, Blocks.POLISHED_DIORITE);
      for (int x = -4; x <= 4; x++) {
         for (int z = -3; z <= 3; z++) {
            int wx = HOUSE_X + x, wz = HOUSE_Z + z;
            k.keep(wx, wz);
            boolean edge = Math.abs(x) == 4 || Math.abs(z) == 3;
            k.foot(wx, wz, g, stone);
            if (edge) {
               k.set(wx, g + 1, wz, Math.abs(z) == 3 ? WasteKit.stair(Blocks.QUARTZ_STAIRS, z > 0 ? N : S) : WasteKit.stair(Blocks.QUARTZ_STAIRS, x > 0 ? W : E));
            } else {
               k.set(wx, g + 1, wz, (x + z & 1) == 0 ? Blocks.POLISHED_DIORITE : Blocks.SMOOTH_QUARTZ);
            }
            if (Math.abs(x) <= 3 && Math.abs(z) <= 2 && !(x > 1 && z < 1)) {
               k.set(wx, g + 6, wz, Math.abs(x) == 3 || Math.abs(z) == 2 ? stone.at(wx, g + 6, wz) : WasteKit.slab(Blocks.SMOOTH_QUARTZ_SLAB, true));
            }
         }
      }
      for (int[] p : new int[][] {{-3, -2, 4}, {0, -2, 4}, {3, -2, 2}, {-3, 2, 4}, {0, 2, 4}, {3, 2, 4}}) {
         for (int h = 0; h < p[2]; h++) {
            k.set(HOUSE_X + p[0], g + 2 + h, HOUSE_Z + p[1], WasteKit.log(Blocks.QUARTZ_PILLAR, Direction.Axis.Y));
         }
      }
      // the bench, hooks with nothing on them, a candle somebody still lights
      for (int x = -2; x <= -1; x++) {
         k.set(HOUSE_X + x, g + 2, HOUSE_Z + 2, WasteKit.stair(Blocks.SPRUCE_STAIRS, S));
      }
      k.set(HOUSE_X + 1, g + 2, HOUSE_Z + 2, Blocks.CANDLE.defaultBlockState().setValue(CandleBlock.CANDLES, 3).setValue(CandleBlock.LIT, true));
      k.set(HOUSE_X + 2, g + 2, HOUSE_Z + 1, Blocks.WHITE_CARPET);
      k.chest(HOUSE_X - 3, g + 2, HOUSE_Z, E, "cache");
      // the pillar that is down
      for (int x = 0; x < 3; x++) {
         int wx = HOUSE_X + 5 + x, wz = HOUSE_Z - 4;
         k.foot(wx, wz, k.g(wx, wz) + 1, WasteKit.of(Blocks.CALCITE));
         k.set(wx, k.g(wx, wz) + 1, wz, WasteKit.log(Blocks.QUARTZ_PILLAR, Direction.Axis.X));
      }
   }

   // ---- in the world

   /** Whether somebody stands in the terraces' own water. */
   static boolean bathes(LivingEntity who) {
      WasteSite here = Places.of(NAME);
      return here != null && who.level() instanceof ServerLevel level && level.getFluidState(who.blockPosition()).is(net.minecraft.tags.FluidTags.WATER) && WasteHostiles.ours(level) && Math.hypot(who.getX() - here.x - 0.5, who.getZ() - here.z - 0.5) < here.reach
            && Math.abs(who.getY() - Terrain.height(here.x, here.z)) < 24;
   }

   @Override
   void seen(ServerLevel level) {
      int g = Terrain.height(this.x, this.z);
      for (ServerPlayer p : level.players()) {
         double d = Math.hypot(p.getX() - this.x, p.getZ() - this.z);
         if (d > 340) {
            continue;
         }
         // steam: tall and slow for whoever is far, low over the pools for whoever is there
         for (int i = 0; i < 3; i++) {
            double a = level.random.nextDouble() * 6.283, w = Math.sqrt(level.random.nextDouble()) * 17;
            double x = this.x + 4 + w * Math.cos(a) * 1.3, z = this.z + w * Math.sin(a), y = g + 1.5 + 2 * hill(x - this.x, z - this.z);
            level.sendParticles(p, d > 60 ? ParticleTypes.CAMPFIRE_SIGNAL_SMOKE : ParticleTypes.CAMPFIRE_COSY_SMOKE, true, x, y, z, 1, 0.4, 0.2, 0.4, 0.004);
            if (d < 60) {
               level.sendParticles(p, ParticleTypes.CLOUD, false, x, y, z, 2, 1.6, 0.1, 1.6, 0.004);
            }
         }
         if (!p.isSpectator() && p.isAlive() && bathes(p)) {
            if (p.getHealth() < p.getMaxHealth()) {
               p.heal(p.getMaxHealth() * HEALS);
               level.sendParticles(p, ParticleTypes.HAPPY_VILLAGER, false, p.getX(), p.getY() + 1, p.getZ(), 2, 0.4, 0.4, 0.4, 0);
            }
            // whoever was after them loses heart
            for (Mob m : level.getEntitiesOfClass(Mob.class, new AABB(p.blockPosition()).inflate(48), m -> m instanceof Enemy && m.getTarget() == p)) {
               m.setTarget(null);
               m.getNavigation().stop();
            }
         }
      }
   }

   /** Nothing out here turns on somebody who stands in the water. */
   @EventBusSubscriber(modid = HollowCrown.MODID)
   static final class Peace {
      @SubscribeEvent
      static void onTarget(LivingChangeTargetEvent event) {
         if (event.getEntity() instanceof Enemy && event.getNewAboutToBeSetTarget() instanceof ServerPlayer p && bathes(p)) {
            event.setCanceled(true);
         }
      }
   }
}
