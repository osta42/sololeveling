package com.sololeveling;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** What one fight in the Amber Court has besides its creatures: the honey, the larders, whose turn it is, what stands in the way. */
final class GateB1Fight {
   private static final Map<GateStage, GateB1Fight> ALL = new HashMap<>();
   /** What a larder shows: 0 to 5 cracks, burst, drunk empty, and that broken too. */
   static final int BURST = 6, DRUNK = 7, GONE = 8;

   /** One of the cells she feeds from. */
   final class Larder {
      final double x, y, z;
      final FloorProp prop;
      private int hits;

      Larder(double x, double z, float yaw) {
         this.x = x;
         this.z = z;
         this.y = GateB1Fight.this.floor(x, z);
         this.prop = GateB1Fight.this.stage.prop("larder", x, this.y, z, yaw, 0, 3.6F, 9.0F, (prop, hunter) -> this.struck(hunter));
      }

      boolean full() {
         return this.prop.state() < BURST;
      }

      private void struck(ServerPlayer hunter) {
         GateStage s = GateB1Fight.this.stage;
         if (s.won || this.prop.state() == BURST || this.prop.state() == GONE) {
            return;
         }
         if (this.prop.state() == DRUNK) {
            this.prop.state(GONE);
            s.sound(SoundEvents.CANDLE_BREAK, this.x, this.y + 5, this.z, 1.4F, 0.5F);
            this.splinters(20);
            return;
         }
         this.hits++;
         if (this.hits < 6) {
            this.prop.state(this.hits);
            s.sound(SoundEvents.AMETHYST_CLUSTER_HIT, this.x, this.y + 5, this.z, 1.4F, 0.6F + this.hits * 0.1F);
            this.splinters(6);
            return;
         }
         this.burst(hunter);
      }

      /** It breaks, and what was in it lies at its foot for good: a trap for her. */
      void burst(ServerPlayer hunter) {
         GateStage s = GateB1Fight.this.stage;
         if (!this.full()) {
            return;
         }
         this.prop.state(BURST);
         s.sound(SoundEvents.GLASS_BREAK, this.x, this.y + 5, this.z, 2.0F, 0.6F);
         s.sound(SoundEvents.HONEY_BLOCK_BREAK, this.x, this.y + 2, this.z, 2.0F, 0.5F);
         this.splinters(60);
         GateB1Fight.this.honey.pour(this.x, this.z, 3.0, 0, 0);
         if (hunter != null && s.twist == GateRoll.Twist.NO_NATURAL_HEALING) {
            hunter.setHealth(Math.min(hunter.getMaxHealth(), hunter.getHealth() + hunter.getMaxHealth() * 0.08F));
         }
      }

      void drunk() {
         if (this.full()) {
            this.prop.state(DRUNK);
         }
      }

      private void splinters(int count) {
         GateStage s = GateB1Fight.this.stage;
         Vec3 at = s.world(this.x, this.y + 6.2, this.z);
         s.level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.HONEY_BLOCK.defaultBlockState()), at.x, at.y, at.z, count, 0.9, 1.2, 0.9, 0.1);
      }
   }

   /** A wall a Chandler has beaten up. */
   private static final class Wall {
      BlockPos[] cells;
      FloorProp prop;
      int until, hits;
   }

   final GateStage stage;
   final GateB1Place place;
   final GateB1Honey honey;
   final List<Larder> larders = new ArrayList<>();
   /** Combs that have come down, by their number in {@link GateB1Place#FALLEN}. */
   final List<double[]> cover = new ArrayList<>();
   private final List<Wall> walls = new ArrayList<>();
   /** What stands in the place, for the plan to move. */
   FloorProp hall, sleeper, film, lid, seventh, cell, lake, crooked, queen, kept, young;
   final Map<GateB1Place.Hall, FloorProp> hatches = new HashMap<>();
   /** Who found the crooked one, and she sits on their shoulder. */
   ServerPlayer finder;
   /** Groups that have been called, a bit each; how often the tap was struck; places used up in each hall. */
   int called, taps;
   final Map<Object, Integer> used = new HashMap<>();
   Vec3 sealer = Vec3.ZERO, grave = Vec3.ZERO;
   private GateB1Court.Usher first, second;
   private int firstAt, secondAt;
   private long seen;

   GateB1Fight(GateStage stage) {
      this.stage = stage;
      this.place = GateB1Place.of(stage.arrangement);
      this.honey = new GateB1Honey(stage, this.place);
      this.seen = stage.level.getGameTime();
      ALL.values().removeIf(f -> f.stage.level.getServer() != stage.level.getServer() || stage.level.getGameTime() - f.seen > 100);
      ALL.put(stage, this);
   }

   static GateB1Fight of(GateStage stage) {
      return ALL.get(stage);
   }

   /** The floor here, or 0 where there is none. */
   double floor(double x, double z) {
      double y = this.place.ground(x, z);
      return Double.isNaN(y) ? 0 : y;
   }

   static float yaw(double dx, double dz) {
      return (float)Math.toDegrees(Math.atan2(-dx, dz));
   }

   void larder(double x, double z, double towardX, double towardZ) {
      this.larders.add(new Larder(x, z, yaw(towardX - x, towardZ - z)));
   }

   /** The full larder nearest to a place, or null. */
   Larder nearest(double x, double z) {
      Larder best = null;
      for (Larder one : this.larders) {
         if (one.full() && (best == null || Math.hypot(one.x - x, one.z - z) < Math.hypot(best.x - x, best.z - z))) {
            best = one;
         }
      }
      return best;
   }

   // ---------------------------------------------------------------- manners

   /** One Usher at a time goes in, a second and a quarter apart. If the hunter is stuck in honey, two. */
   boolean turn(GateB1Court.Usher who, ServerPlayer hunter, boolean held) {
      int now = this.stage.age;
      if (who.gap > 0) {
         if (this.first == who) {
            this.first = null;
         }
         if (this.second == who) {
            this.second = null;
         }
         return false;
      }
      if (this.first == who || this.second == who && held) {
         return true;
      }
      if (this.free(this.first, this.firstAt, now)) {
         this.first = who;
         this.firstAt = now;
         return true;
      }
      if (held && this.free(this.second, this.secondAt, now)) {
         this.second = who;
         this.secondAt = now;
         return true;
      }
      return false;
   }

   private boolean free(GateB1Court.Usher one, int since, int now) {
      return now - since > 25 && (one == null || !one.isAlive() || one.act() != DeepBoss.REST) || now - since > 70 || since == 0;
   }

   // ---------------------------------------------------------------- walls

   /** Part of a way in or out, or too near to one: nothing may be built there. */
   boolean way(double x, double z) {
      if (Math.hypot(x, z - GateB1Place.CZ) < GateB1Place.RIM - 3) {
         return Math.hypot(x, z - GateB1Place.CZ) < 3.5;
      }
      for (GateB1Place.Hall hall : this.place.halls) {
         if (hall.holds(x, z, 3.2)) {
            return false;
         }
      }
      return !(this.place.arrangement == 1 && Math.abs(x) < 8 && z > 19 && z < 44);
   }

   void wall(BlockPos[] cells, Vec3 at, float yaw) {
      Wall wall = new Wall();
      wall.cells = cells;
      wall.until = this.stage.age + 160;
      for (BlockPos cell : cells) {
         this.honey.put(cell, Blocks.BARRIER.defaultBlockState());
      }
      double x = this.stage.x(at.x), y = this.stage.y(at.y), z = this.stage.z(at.z);
      wall.prop = this.stage.prop("waxwall", x, y, z, yaw, 0, 3.6F, 2.2F, (prop, hunter) -> {
         wall.hits++;
         this.stage.sound(SoundEvents.CANDLE_BREAK, x, y + 1, z, 1.4F, 0.6F);
         if (wall.hits < 3) {
            prop.state(wall.hits);
         } else {
            wall.until = 0;
         }
      });
      this.walls.add(wall);
      this.stage.sound(SoundEvents.CALCITE_PLACE, x, y + 1, z, 1.6F, 0.5F);
   }

   private void take(Wall wall) {
      for (BlockPos cell : wall.cells) {
         this.honey.back(cell);
      }
      Vec3 at = wall.prop.position();
      this.stage.level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.SMOOTH_SANDSTONE.defaultBlockState()), at.x, at.y + 1, at.z, 40, 1.4, 0.7, 1.4, 0.05);
      wall.prop.discard();
   }

   /** A comb has landed here: it can be walked round and stood behind. */
   void fallen(double x, double z) {
      this.cover.add(new double[] {x, z});
      for (int dx = -1; dx <= 1; dx++) {
         for (int y = 0; y < 4; y++) {
            BlockPos at = this.stage.middle.offset((int)Math.round(x) + dx, y, (int)Math.round(z));
            if (this.honey.empty(at)) {
               this.honey.put(at, Blocks.BARRIER.defaultBlockState());
            }
         }
      }
   }

   /** Something solid stands between her wings and this place: a fallen comb, or the stalk of a larder. */
   boolean sheltered(double fromX, double fromZ, double x, double z) {
      for (double[] one : this.cover) {
         if (behind(fromX, fromZ, x, z, one[0], one[1], 2.0)) {
            return true;
         }
      }
      for (Larder one : this.larders) {
         if (behind(fromX, fromZ, x, z, one.x, one.z, 1.3)) {
            return true;
         }
      }
      return false;
   }

   private static boolean behind(double ax, double az, double bx, double bz, double x, double z, double wide) {
      double dx = bx - ax, dz = bz - az, l = Math.hypot(dx, dz);
      if (l < 0.5) {
         return false;
      }
      double along = ((x - ax) * dx + (z - az) * dz) / l, off = Math.abs((x - ax) * dz - (z - az) * dx) / l;
      return off < wide && along > 0 && l - along > 0 && l - along < 9;
   }

   void tick() {
      this.seen = this.stage.level.getGameTime();
      this.honey.tick();
      for (Wall wall : List.copyOf(this.walls)) {
         if (this.stage.age >= wall.until) {
            this.walls.remove(wall);
            this.take(wall);
         }
      }
   }

   /** The fight is over: nothing that was put up for it stays. */
   void clear() {
      for (Wall wall : this.walls) {
         this.take(wall);
      }
      this.walls.clear();
   }
}
