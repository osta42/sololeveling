package com.sololeveling;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** What is going on in one Salt Saints: the unfinished figures and how far each is, who has got up, whose turn it is. */
final class GateC2Fight {
   /** Warnings are turquoise with a white line: everything else here is rose, and red would be lost in it. */
   static final int WARN = 0x2EE6D6, WHITE = 0xFFFFFF, DUST = 0xF2DED4, ROSE = 0xFFA088;
   /** Blows that break a figure, by its stage. */
   private static final int[] BLOWS = {5, 5, 4, 3};
   private static final Map<GateStage, GateC2Fight> ALL = new WeakHashMap<>();

   /** A place where a figure stands, may stand again, or has stood. */
   static final class Place {
      final double x, y, z;
      final float yaw;
      /** The group whose creatures work on it; 0 for his own in the Workshop. */
      final int group;
      Figure figure;

      Place(double x, double y, double z, float yaw, int group) {
         this.x = x;
         this.y = y;
         this.z = z;
         this.yaw = yaw;
         this.group = group;
      }
   }

   /** One that is not finished. Its prop's state: how far (0 to 3), cracks (0 to 4) times 4, and 32 while somebody works on it. */
   static final class Figure {
      final Place place;
      final int trade;
      FloorProp prop;
      int stage, struck, worked;

      Figure(Place place, int trade, int stage) {
         this.place = place;
         this.trade = trade;
         this.stage = stage;
      }

      int state() {
         return this.stage + 4 * Math.min(4, (this.struck * 4 + BLOWS[this.stage] - 1) / BLOWS[this.stage]) + (this.worked > 0 ? 32 : 0);
      }

      void show() {
         if (this.prop.state() != this.state()) {
            this.prop.state(this.state());
         }
      }

      double far(FloorMob mob) {
         return Math.hypot(this.prop.getX() - mob.getX(), this.prop.getZ() - mob.getZ());
      }
   }

   final GateStage stage;
   final GateC2Place place;
   final List<Place> places = new ArrayList<>();
   private final List<FloorMob> risen = new ArrayList<>();
   FloorProp hedge, spring, tears;
   private int called, lastBlow = -100, trades;

   GateC2Fight(GateStage stage) {
      this.stage = stage;
      this.place = GateC2Place.of(stage.arrangement);
      ALL.put(stage, this);
   }

   static GateC2Fight of(FloorStage stage) {
      return stage instanceof GateStage gate ? ALL.get(gate) : null;
   }

   static void forget(GateStage stage) {
      ALL.remove(stage);
   }

   static float yaw(double dx, double dz) {
      return (float)Math.toDegrees(Math.atan2(-dx, dz));
   }

   // ---------------------------------------------------------------- the unfinished

   Place place(double x, double y, double z, float yaw, int group) {
      Place one = new Place(x, y, z, yaw, group);
      this.places.add(one);
      return one;
   }

   /** A block for a new figure, so far done, where none stands. */
   Figure block(Place where, int stage) {
      if (where.figure != null || this.stage.won) {
         return null;
      }
      Figure one = new Figure(where, this.trades++ % 3, stage);
      where.figure = one;
      one.prop = this.stage.prop("raw_" + GateC2Shapes.TRADES[one.trade], where.x, where.y, where.z, where.yaw, one.state(), 1.3F, 2.2F, (prop, hunter) -> this.struck(one, hunter));
      return one;
   }

   List<Figure> figures() {
      List<Figure> all = new ArrayList<>();
      for (Place one : this.places) {
         if (one.figure != null) {
            all.add(one.figure);
         }
      }
      return all;
   }

   private void struck(Figure one, ServerPlayer hunter) {
      if (one.place.figure != one || this.stage.won) {
         return;
      }
      one.struck++;
      Vec3 at = one.prop.position();
      this.chips(at.x, at.y + 1.2, at.z, 10, 0.35);
      this.stage.level.playSound(null, at.x, at.y, at.z, SoundEvents.CALCITE_BREAK, net.minecraft.sounds.SoundSource.HOSTILE, 1.4F, 0.7F + 0.12F * one.struck);
      if (one.struck < BLOWS[one.stage]) {
         one.show();
         return;
      }
      one.place.figure = null;
      one.prop.discard();
      this.chips(at.x, at.y + 1, at.z, 60, 0.6);
      Fx.shards(this.stage.level, at.x, at.y + 1.1, at.z, 30, 0.5, 0.4, DUST);
      this.stage.level.playSound(null, at.x, at.y, at.z, SoundEvents.AMETHYST_CLUSTER_BREAK, net.minecraft.sounds.SoundSource.HOSTILE, 2.0F, 0.6F);
      this.stage.level.playSound(null, at.x, at.y, at.z, SoundEvents.DECORATED_POT_SHATTER, net.minecraft.sounds.SoundSource.HOSTILE, 1.6F, 0.6F);
      if (this.stage.lord() instanceof GateC2Carver he && he.isAlive()) {
         he.broken(one, hunter);
      }
   }

   /** One more stage of work. At the last it has a face, and gets up. */
   void advance(Figure one) {
      if (one.place.figure != one || this.stage.won) {
         return;
      }
      one.stage++;
      one.struck = 0;
      Vec3 at = one.prop.position();
      this.chips(at.x, at.y + 2.3 - one.stage * 0.5, at.z, 24, 0.5);
      Fx.motes(this.stage.level, at.x, at.y + 1.4, at.z, 10, 0.4, 0.08, ROSE);
      this.stage.level.playSound(null, at.x, at.y, at.z, SoundEvents.CALCITE_HIT, net.minecraft.sounds.SoundSource.HOSTILE, 2.0F, 1.1F);
      this.stage.level.playSound(null, at.x, at.y, at.z, SoundEvents.AMETHYST_BLOCK_CHIME, net.minecraft.sounds.SoundSource.HOSTILE, 1.6F, 0.7F + 0.2F * one.stage);
      if (one.stage < 4) {
         one.show();
         return;
      }
      one.place.figure = null;
      one.prop.discard();
      int group = one.place.group == 0 ? 9 : this.stage.clear == GateRoll.Clear.HOLD ? this.stage.waveGroup() : one.place.group;
      GateC2Folk.Neighbour up = this.stage.add(group, GateC2.neighbour(), one.place.x, one.place.y, one.place.z, one.place.yaw);
      if (up != null) {
         GateStage.worthless(up);
         up.trade(one.trade);
         up.fresh();
         this.risen.add(up);
         Fx.ring(this.stage.level, at.x, at.y + 0.2, at.z, ROSE);
         this.stage.level.playSound(null, at.x, at.y, at.z, SoundEvents.AMETHYST_BLOCK_RESONATE, net.minecraft.sounds.SoundSource.HOSTILE, 2.2F, 0.8F);
      }
   }

   /** Those who got up are as many as should be at a time. */
   boolean full() {
      this.risen.removeIf(mob -> !mob.isAlive());
      return this.risen.size() >= 2 + this.stage.party;
   }

   /** Somebody works on it now: it shows for a second. */
   void works(Figure one) {
      one.worked = 26;
      one.show();
   }

   /** The unfinished figure that is farthest along, the nearer of two alike, no farther off than this. */
   Figure best(FloorMob mob, double reach, int group) {
      Figure best = null;
      for (Figure one : this.figures()) {
         if ((group < 0 || one.place.group == group) && one.far(mob) <= reach && Math.abs(one.prop.getY() - mob.getY()) < 6
            && (best == null || one.stage > best.stage || one.stage == best.stage && one.far(mob) < best.far(mob))) {
            best = one;
         }
      }
      return best;
   }

   /** The empty place nearest to him with nobody on it: a new block pushes up there. */
   boolean grows(FloorMob mob, double reach, int stage, int group) {
      Place best = null;
      for (Place one : this.places) {
         Vec3 at = this.stage.world(one.x, one.y, one.z);
         if (one.figure == null && (group < 0 || one.group == group) && !this.stage.near(one.x, one.z, 2.5) && at.distanceTo(mob.position()) < reach && at.distanceTo(mob.position()) > 2.5
            && (best == null || at.distanceTo(mob.position()) < this.stage.world(best.x, best.y, best.z).distanceTo(mob.position()))) {
            best = one;
         }
      }
      if (best == null || this.block(best, stage) == null) {
         return false;
      }
      Vec3 at = this.stage.world(best.x, best.y, best.z);
      this.chips(at.x, at.y + 0.4, at.z, 40, 0.8);
      this.stage.sound(SoundEvents.GRINDSTONE_USE, best.x, best.y, best.z, 1.6F, 0.5F);
      return true;
   }

   // ---------------------------------------------------------------- manners

   /** One blow is begun at a time, with a breath between. */
   boolean turn() {
      if (this.stage.age - this.lastBlow < Math.max(6, 20 - 4 * this.stage.party)) {
         return false;
      }
      this.lastBlow = this.stage.age;
      return true;
   }

   /** A group is called when hunters come to it, and wakes as fast as there may be more awake. */
   void call(int group, GateC2Place.Area area) {
      List<FloorMob> all = this.stage.group(group);
      if (all.isEmpty()) {
         return;
      }
      int bit = 1 << group;
      if ((this.called & bit) == 0) {
         if (!this.stage.near(area.x(), area.z(), 12.5) && all.stream().allMatch(FloorMob::asleep)) {
            return;
         }
         this.called |= bit;
      }
      int room = Math.max(this.stage.most() - this.stage.awake(), this.stage.awake() == 0 ? 1 : 0);
      for (FloorMob one : all) {
         if (room > 0 && one.isAlive() && one.asleep()) {
            one.rouse();
            room--;
         }
      }
   }

   /** The next free place in an area, counting from {@code k}: clear of blocks, of people and of figures. */
   double[] spot(GateC2Place.Area a, int[] k) {
      for (int tries = 0; tries < 160; tries++, k[0]++) {
         double q = k[0] * 2.39996, r = 0.28 + (k[0] * 0.137) % 0.5, x = a.x() + Math.cos(q) * a.rx() * r, z = a.z() + Math.sin(q) * a.rz() * r;
         if (this.free(x, a.y(), z)) {
            k[0]++;
            return new double[] {x, a.y(), z};
         }
      }
      return new double[] {a.x(), a.y(), a.z() + 3};
   }

   private boolean free(double x, double y, double z) {
      for (Place one : this.places) {
         if (Math.hypot(one.x - x, one.z - z) < 2.6) {
            return false;
         }
      }
      for (int dx = -1; dx <= 1; dx++) {
         for (int dz = -1; dz <= 1; dz++) {
            for (int up = 0; up < 4; up++) {
               BlockPos at = this.stage.middle.offset((int)Math.round(x) + dx, (int)y + up, (int)Math.round(z) + dz);
               if (!this.stage.level.getBlockState(at).getCollisionShape(this.stage.level, at).isEmpty()) {
                  return false;
               }
            }
         }
      }
      return true;
   }

   // ---------------------------------------------------------------- the way to him

   void bar() {
      double[] m = this.place.mouth();
      this.hedge = this.stage.prop("crystals", m[0], -1, m[1], yaw(m[2], m[3]), 0);
      this.barriers(Blocks.AIR, Blocks.BARRIER);
   }

   void unbar() {
      if (this.hedge != null) {
         this.hedge.state(1);
         this.barriers(Blocks.BARRIER, Blocks.AIR);
         this.hedge = null;
      }
   }

   private void barriers(Block from, Block to) {
      for (BlockPos one : this.place.gap()) {
         BlockPos at = this.stage.middle.offset(one);
         if (this.stage.level.getBlockState(at).is(from)) {
            this.stage.level.setBlock(at, to.defaultBlockState(), 2);
         }
      }
   }

   // ---------------------------------------------------------------- dust

   void chips(double x, double y, double z, int count, double spread) {
      this.stage.level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.CALCITE.defaultBlockState()), x, y, z, count, spread, spread, spread, 0.1);
      this.stage.level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.PINK_TERRACOTTA.defaultBlockState()), x, y, z, count / 2, spread, spread, spread, 0.1);
   }

   static void dust(ServerLevel level, double x, double y, double z, int colour, float size) {
      level.sendParticles(new DustParticleOptions(Vec3.fromRGB24(colour).toVector3f(), size), x, y, z, 1, 0, 0, 0, 0);
   }

   /** Two edges and a white line between: something will come along here. */
   static void lane(ServerLevel level, Vec3 from, double yaw, double length, double half) {
      double a = Math.toRadians(yaw), dx = -Math.sin(a), dz = Math.cos(a);
      for (double t = 0.6; t <= length; t += 0.8) {
         for (int side = -1; side <= 1; side++) {
            dust(level, from.x + dx * t - dz * half * side, from.y + 0.15, from.z + dz * t + dx * half * side, side == 0 ? WHITE : WARN, side == 0 ? 0.8F : 1.4F);
         }
      }
   }

   /** The edges of a cone before a creature, and a white arc across its end. */
   static void cone(ServerLevel level, Vec3 from, double yaw, double length, double wide) {
      for (int side = -1; side <= 1; side += 2) {
         double a = Math.toRadians(yaw + side * wide / 2);
         for (double t = 0.8; t <= length; t += 0.8) {
            dust(level, from.x - Math.sin(a) * t, from.y + 0.15, from.z + Math.cos(a) * t, WARN, 1.4F);
         }
      }
      int parts = (int)(Math.toRadians(wide) * length / 0.8);
      for (int i = 0; i <= parts; i++) {
         double a = Math.toRadians(yaw - wide / 2 + wide * i / parts);
         dust(level, from.x - Math.sin(a) * length, from.y + 0.15, from.z + Math.cos(a) * length, WHITE, 1.0F);
      }
   }

   void tick() {
      for (Figure one : this.figures()) {
         if (one.worked > 0 && --one.worked == 0) {
            one.show();
         }
      }
   }
}
