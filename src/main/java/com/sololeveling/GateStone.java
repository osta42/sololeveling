package com.sololeveling;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * The stone of one of the 48 gates, in the world: a standing ring in the gate's own materials, from 5 blocks tall at E to
 * 16 at S, on a broken pavement between two pillars. What lies behind it leaks out.
 */
final class GateStone {
   /** The ring's radius to the middle of its stone, by rank. */
   private static final double[] RING = {2.6, 3.4, 4.4, 5.4, 6.6, 7.8};

   private GateStone() {
   }

   private static double ring(SealedGates.Site site) {
      return RING[site.rank.ordinal()];
   }

   private static int reach(SealedGates.Site site) {
      return (int)Math.ceil(ring(site) + 3.0);
   }

   private static BlockState of(GatePlan plan, double pick) {
      List<Block> stone = plan.stone();
      return stone.get(pick < 0.62 || stone.size() == 1 ? 0 : pick < 0.86 || stone.size() == 2 ? 1 : 2).defaultBlockState();
   }

   static void raise(ServerLevel level, SealedGates.Site site, GatePlan plan) {
      long seed = site.id * 7919L;
      double ring = ring(site);
      int reach = reach(site), top = (int)Math.ceil(ring * 2.0) + 2;
      BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
      for (int dx = -reach; dx <= reach; dx++) {
         for (int dz = -reach; dz <= reach; dz++) {
            double d = Math.hypot(dx, dz), h = GateSpace.hash(seed, dx, 0, dz);
            if (d > reach + 0.2 || d > reach - 1.6 && h < 0.45) {
               continue;
            }
            for (int up = 0; up <= top; up++) {
               if (!level.getBlockState(pos.set(site.x + dx, site.y + up, site.z + dz)).isAir()) {
                  level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
               }
            }
            level.setBlock(pos.set(site.x + dx, site.y - 1, site.z + dz), d < 1.8 ? Blocks.CRYING_OBSIDIAN.defaultBlockState() : of(plan, GateSpace.hash(seed, dx, 1, dz)), 2);
            // nothing hangs over a slope: the pavement goes down to the ground
            for (int down = 2; down <= 6 && !level.getBlockState(pos.set(site.x + dx, site.y - down, site.z + dz)).isSolid(); down++) {
               level.setBlock(pos, of(plan, GateSpace.hash(seed, dx, down, dz)), 2);
            }
         }
      }
      // upright in the x plane; two deep, three from rank B
      int deep = site.rank.ordinal() >= Rank.B.ordinal() ? 2 : 1;
      double centre = ring - 0.4;
      for (int dy = 0; dy <= top; dy++) {
         for (int dz = -reach; dz <= reach; dz++) {
            double d = Math.hypot(dy - centre, dz);
            if (Math.abs(d - ring) > (deep == 2 ? 0.95 : 0.62)) {
               continue;
            }
            for (int depth = 0; depth <= deep; depth++) {
               // the outer edge has crumbled
               if (d > ring + 0.3 && GateSpace.hash(seed, dy, depth + 20, dz) < 0.35) {
                  continue;
               }
               level.setBlock(pos.set(site.x + depth, site.y + dy, site.z + dz), of(plan, GateSpace.hash(seed, dy, depth, dz)), 2);
            }
         }
      }
      for (int side = -1; side <= 1; side += 2) {
         int height = 2 + site.rank.ordinal() + (int)(GateSpace.hash(seed, side, 3, 3) * 3);
         for (int dy = 0; dy < height; dy++) {
            level.setBlock(pos.set(site.x + 1, site.y + dy, site.z + side * (reach - 1)), of(plan, dy == height - 1 ? 1.0 : GateSpace.hash(seed, side, dy, 4)), 2);
         }
      }
      plan.dress(level, new BlockPos(site.x, site.y, site.z), ring);
   }

   /** Cleared or lost: the light goes out of its foot, and the crown of the ring falls. */
   static void darken(ServerLevel level, SealedGates.Site site) {
      int reach = reach(site), top = (int)Math.ceil(ring(site) * 2.0) + 2;
      BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
      for (int dx = -2; dx <= 2; dx++) {
         for (int dz = -2; dz <= 2; dz++) {
            if (level.getBlockState(pos.set(site.x + dx, site.y - 1, site.z + dz)).is(Blocks.CRYING_OBSIDIAN)) {
               level.setBlock(pos, Blocks.OBSIDIAN.defaultBlockState(), 3);
            }
         }
      }
      for (int dx = 0; dx <= 2; dx++) {
         for (int dz = -reach; dz <= reach; dz++) {
            for (int dy = (int)(top * 0.6); dy <= top; dy++) {
               if (GateSpace.hash(site.id, dx, dy, dz) < 0.55 && !level.getBlockState(pos.set(site.x + dx, site.y + dy, site.z + dz)).isAir()) {
                  level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
               }
            }
         }
      }
      level.sendParticles(ParticleTypes.LARGE_SMOKE, site.x + 1.0, site.y + ring(site), site.z + 0.5, 60, 0.6, ring(site) * 0.6, ring(site) * 0.6, 0.02);
   }

   /** The rift turning in the ring, and what leaks out of it. */
   static void draw(ServerLevel level, SealedGates.Site site, GatePlan plan, long now) {
      double ring = ring(site), x = site.x + 1.0, y = site.y + ring - 0.4, z = site.z + 0.5;
      int color = (site.roll.red() ? 0xFFFF3030 : site.rank.color) & 0xFFFFFF;
      DustParticleOptions dust = new DustParticleOptions(Vec3.fromRGB24(color).toVector3f(), 1.4F);
      DustParticleOptions tint = new DustParticleOptions(Vec3.fromRGB24(plan.color & 0xFFFFFF).toVector3f(), 1.2F);
      int arms = 12 + (int)(ring * 4);
      for (int i = 0; i < arms; i++) {
         double a = now * 0.07 + Math.PI * 2.0 * i / arms * 3.0, r = (ring - 0.8) * Math.sqrt((i + 1.0) / arms);
         level.sendParticles(i % 3 == 0 ? dust : tint, x, y + Math.sin(a) * r, z + Math.cos(a) * r, 1, 0, 0, 0, 0);
      }
      if (plan.leak() != null) {
         level.sendParticles(plan.leak(), x, y, z, 3 + site.rank.ordinal(), 0.5, ring * 0.5, ring * 0.5, 0.05);
      }
      plan.drift(level, new Vec3(x, y, z), ring, now);
      if (now % 100L == 0L) {
         level.playSound(null, x, y, z, SoundEvents.PORTAL_AMBIENT, SoundSource.HOSTILE, 0.4F + 0.1F * site.rank.ordinal(), site.roll.red() ? 0.5F : 0.75F);
      }
   }
}
