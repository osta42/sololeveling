package com.sololeveling;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * The one rule of the Amber Court: honey holds. Knows every pool, those built in and those made in the fight, and gives every
 * block it changed back. Who stands in honey is asked here and not of the world, so a hunter who digs or builds does not
 * change the rule.
 */
final class GateB1Honey {
   private static final int QUIET = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SUPPRESS_DROPS;

   /** Honey on the floor: its middle, how wide, and the ticks it has left (0: it stays). */
   static final class Pool {
      final double x, z, r;
      /** Cells of the floor have six sides and stand in its grid; what is poured is round. */
      final boolean six;
      final double y;
      final int owner;
      int left;
      /** Until this moment of the fight it is dry and holds nobody. */
      int dry;
      final List<BlockPos> blocks = new ArrayList<>();

      Pool(double x, double y, double z, double r, boolean six, int owner, int left) {
         this.x = x;
         this.y = y;
         this.z = z;
         this.r = r;
         this.six = six;
         this.owner = owner;
         this.left = left;
      }

      boolean holds(double px, double pz, double more) {
         return this.six ? GateB1Place.six(px - this.x, pz - this.z, this.r + more) : Math.hypot(px - this.x, pz - this.z) <= this.r + more;
      }
   }

   private final GateStage stage;
   private final GateB1Place place;
   /** What the fight changed, as it was. A gate is laid anew for every party, so no fight need know of another. */
   private final Map<BlockPos, BlockState> before = new HashMap<>();
   final List<Pool> pools = new ArrayList<>();
   /** Places poured honey keeps away from: x, z, how far. */
   final List<double[]> clear = new ArrayList<>();
   /** It has all set hard: nothing holds any more and nothing can be poured. */
   private boolean set;

   GateB1Honey(GateStage stage, GateB1Place place) {
      this.stage = stage;
      this.place = place;
      for (double[] p : GateB1Place.POOLS) {
         this.built(p[0], 0, p[1], 3.55);
      }
      for (double[] p : place.hallPools) {
         this.built(p[0], place.pouring.y(), p[1], 3.0);
      }
      this.clear.add(new double[] {0, GateB1Place.CZ, 3});
      this.clear.add(place.arrangement == 0 ? new double[] {-27, -28, 4} : new double[] {19, -9, 4});
   }

   private void built(double x, double y, double z, double r) {
      Pool pool = new Pool(x, y, z, r, true, 0, 0);
      this.cover(pool);
      this.pools.add(pool);
   }

   private void cover(Pool pool) {
      int wide = (int)Math.ceil(pool.r) + 1;
      for (int x = (int)Math.round(pool.x) - wide; x <= pool.x + wide; x++) {
         for (int z = (int)Math.round(pool.z) - wide; z <= pool.z + wide; z++) {
            if (pool.holds(x, z, 0) && Math.abs(this.place.ground(x, z) - pool.y) < 0.1) {
               pool.blocks.add(this.stage.middle.offset(x, (int)pool.y - 1, z));
            }
         }
      }
   }

   // ---------------------------------------------------------------- blocks

   /** Changes a block and remembers what was there. */
   void put(BlockPos pos, BlockState state) {
      BlockState now = this.stage.level.getBlockState(pos);
      if (now == state) {
         return;
      }
      this.before.putIfAbsent(pos.immutable(), now);
      this.stage.level.setBlock(pos, Block.pushEntitiesUp(now, state, this.stage.level, pos), QUIET);
   }

   void put(int x, int y, int z, BlockState state) {
      this.put(this.stage.middle.offset(x, y, z), state);
   }

   /** Gives a block back as it was. */
   void back(BlockPos pos) {
      BlockState old = this.before.get(pos);
      if (old != null) {
         this.stage.level.setBlock(pos, Block.pushEntitiesUp(this.stage.level.getBlockState(pos), old, this.stage.level, pos), QUIET);
      }
   }

   boolean empty(BlockPos pos) {
      return this.stage.level.getBlockState(pos).isAir();
   }

   // ---------------------------------------------------------------- the rule

   /** The pool that lies here and is wet, or null. */
   Pool at(double x, double z) {
      if (!this.set) {
         for (Pool pool : this.pools) {
            if (pool.dry <= this.stage.age && pool.holds(x, z, 0.45)) {
               return pool;
            }
         }
      }
      return null;
   }

   /** This one stands in honey: on its floor, not over it. */
   boolean in(Entity who) {
      Pool pool = this.at(this.stage.x(who.getX()), this.stage.z(who.getZ()));
      return pool != null && Math.abs(this.stage.y(who.getY()) - pool.y) < 1.3;
   }

   /** The wet pool nearest to a place, within reach of it, or null. */
   Pool nearest(double x, double z, double reach) {
      Pool best = null;
      double far = reach;
      for (Pool pool : this.pools) {
         double d = Math.hypot(pool.x - x, pool.z - z);
         if (d < far && pool.dry <= this.stage.age) {
            far = d;
            best = pool;
         }
      }
      return this.set ? null : best;
   }

   private boolean allowed(double x, double z, double r) {
      if (Double.isNaN(this.place.ground(x, z))) {
         return false;
      }
      for (double[] c : this.clear) {
         if (Math.hypot(c[0] - x, c[1] - z) < c[2] + r) {
            return false;
         }
      }
      return true;
   }

   /** Honey on the floor here, or as near as it may lie; it goes after {@code ticks} (0: never). Null if there is no room for it. */
   Pool pour(double x, double z, double r, int ticks, int owner) {
      if (this.set) {
         return null;
      }
      for (int step = 0; step < 24; step++) {
         double a = step * 2.4, d = step == 0 ? 0 : 0.8 + step * 0.25, px = x + Math.cos(a) * d, pz = z + Math.sin(a) * d;
         if (!this.allowed(px, pz, r)) {
            continue;
         }
         double y = this.place.ground(px, pz);
         if (y != Math.floor(y)) {
            continue;
         }
         Pool pool = new Pool(px, y, pz, r, false, owner, ticks);
         this.cover(pool);
         for (BlockPos pos : pool.blocks) {
            BlockState now = this.stage.level.getBlockState(pos);
            if (!now.isAir() && !now.is(Blocks.HONEY_BLOCK)) {
               this.put(pos, Blocks.HONEY_BLOCK.defaultBlockState());
            }
         }
         this.pools.add(pool);
         this.stage.sound(SoundEvents.HONEY_BLOCK_PLACE, px, y, pz, 1.0F, 0.7F);
         this.limit(owner);
         return pool;
      }
      return null;
   }

   /** At most two of one creature's and five of all of them; the oldest dries first. What stays for good does not count. */
   private void limit(int owner) {
      if (owner <= 0) {
         return;
      }
      int own = 0, all = 0;
      for (int i = this.pools.size() - 1; i >= 0; i--) {
         Pool pool = this.pools.get(i);
         if (pool.owner <= 0 || pool.left <= 0) {
            continue;
         }
         all++;
         own += pool.owner == owner ? 1 : 0;
         if (all > 5 || pool.owner == owner && own > 2) {
            pool.left = 1;
         }
      }
   }

   /** A cell of the Court's floor goes under. */
   void sink(double x, double z) {
      Pool pool = new Pool(x, 0, z, 3.55, true, 0, 0);
      this.cover(pool);
      for (BlockPos pos : pool.blocks) {
         this.put(pos.below(), Blocks.SHROOMLIGHT.defaultBlockState());
         this.put(pos, Blocks.HONEY_BLOCK.defaultBlockState());
      }
      this.pools.add(pool);
   }

   /** Someone tore loose from it: for a while it holds nobody. */
   void dry(Pool pool, int ticks) {
      if (this.set) {
         return;
      }
      pool.dry = this.stage.age + ticks;
      for (BlockPos pos : pool.blocks) {
         if (this.stage.level.getBlockState(pos).is(Blocks.HONEY_BLOCK)) {
            this.put(pos, Blocks.HONEYCOMB_BLOCK.defaultBlockState());
         }
      }
   }

   private void wet(Pool pool) {
      for (BlockPos pos : pool.blocks) {
         BlockState now = this.stage.level.getBlockState(pos);
         if (!now.is(Blocks.HONEY_BLOCK) && (!now.isAir() || pool.owner == 0)) {
            this.put(pos, Blocks.HONEY_BLOCK.defaultBlockState());
         }
      }
   }

   void tick() {
      if (this.set) {
         return;
      }
      for (Iterator<Pool> it = this.pools.iterator(); it.hasNext();) {
         Pool pool = it.next();
         if (pool.dry > 0 && pool.dry == this.stage.age) {
            pool.dry = 0;
            this.wet(pool);
         }
         if (pool.left > 0 && --pool.left == 0) {
            it.remove();
            for (BlockPos pos : pool.blocks) {
               boolean shared = false;
               for (Pool other : this.pools) {
                  shared |= other != pool && other.blocks.contains(pos);
               }
               if (!shared) {
                  this.back(pos);
               }
            }
         }
      }
      if (this.stage.age % 200 == 0) {
         // what was dug out fills again, but never under someone's feet
         for (Pool pool : this.pools) {
            if (pool.dry <= this.stage.age && this.stage.everyone().stream().noneMatch(p -> pool.holds(this.stage.x(p.getX()), this.stage.z(p.getZ()), 1.0))) {
               this.wet(pool);
            }
         }
      }
      if (this.stage.age % 12 == 0 && !this.pools.isEmpty()) {
         Pool pool = this.pools.get(this.stage.level.random.nextInt(this.pools.size()));
         if (pool.dry <= this.stage.age) {
            Vec3 at = this.stage.world(pool.x, pool.y + 0.1, pool.z);
            this.stage.level.sendParticles(ParticleTypes.LANDING_HONEY, at.x, at.y, at.z, 3, pool.r * 0.4, 0, pool.r * 0.4, 0);
         }
      }
   }

   /** Every pool no farther than this from a place turns to amber; when {@code all} has, honey is over. */
   void harden(double x, double z, double reach, boolean all) {
      this.set |= all;
      for (Pool pool : this.pools) {
         if (Math.hypot(pool.x - x, pool.z - z) - pool.r > reach) {
            continue;
         }
         for (BlockPos pos : pool.blocks) {
            if ((all || Math.hypot(this.stage.x(pos.getX() + 0.5) - x, this.stage.z(pos.getZ() + 0.5) - z) <= reach) && this.stage.level.getBlockState(pos).is(Blocks.HONEY_BLOCK)) {
               this.put(pos, Blocks.SMOOTH_SANDSTONE.defaultBlockState());
            }
         }
      }
   }
}
