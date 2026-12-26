package com.sololeveling;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/**
 * The Bull before he has risen, for the length of one run: he comes out of the maze, follows the thread that was laid,
 * runs down what stands on it, and is gone. Nothing hurts him; he hunts nobody. Section 2 of docs/gates/a6-red-thread.md.
 */
public class GateA6Round extends GateA6Creature {
   public static final int COMES = FIRST, WAITS = FIRST + 1, RUNS = FIRST + 2, GOES = FIRST + 3, STUCK = FIRST + 4;
   private final List<double[]> path = new ArrayList<>();
   private final Set<UUID> met = new HashSet<>();
   private GateA6Hedges hedges;
   private GateA6Thread thread;
   private double at;

   public GateA6Round(EntityType<? extends GateA6Round> type, Level level) {
      super(type, level);
      this.noPhysics = true;
      this.setNoGravity(true);
   }

   @Override
   public String shape() {
      return "bull";
   }

   @Override
   protected boolean airborne() {
      return true;
   }

   @Override
   protected boolean kicks() {
      return false;
   }

   @Override
   protected int dying() {
      return 4;
   }

   @Override
   public boolean hurt(DamageSource source, float amount) {
      return false;
   }

   @Override
   protected boolean canReel() {
      return false;
   }

   /** Four cells back into the maze from where the thread begins: from there he comes. */
   void sets(GateA6Hedges hedges, GateA6Thread thread) {
      this.hedges = hedges;
      this.thread = thread;
      double[] start = thread.trail.points.get(0);
      int cell = GateA6Maze.at(start[0], start[1]), part = thread.trail.part;
      GateA6Maze maze = hedges.maze;
      this.path.clear();
      List<Integer> best = List.of();
      for (int c = 0; c < GateA6Maze.CELLS; c++) {
         if (maze.part(c) != part && (part == GateA6Maze.HEART || maze.part(c) == GateA6Maze.PLAIN)) {
            List<Integer> way = maze.way(c, cell);
            // out of sight, but not from the other end of it all
            if (way.size() > best.size() && way.size() <= 6) {
               best = way;
            }
         }
      }
      for (int c : best) {
         this.path.add(new double[]{GateA6Maze.x(c), GateA6Maze.z(c)});
      }
      if (!this.path.isEmpty()) {
         this.path.remove(this.path.size() - 1);
      }
      this.path.add(start);
      double[] first = this.path.get(0);
      this.put(first[0], first[1], 1);
      this.act(COMES);
   }

   private void put(double x, double z, double turn) {
      Vec3 to = this.stage.world(x, 0, z);
      double dx = to.x - this.getX(), dz = to.z - this.getZ();
      this.setDeltaMovement(Vec3.ZERO);
      if (Math.hypot(dx, dz) > .02 && Math.hypot(dx, dz) < 4) {
         float yaw = (float)Math.toDegrees(Math.atan2(dz, dx)) - 90;
         this.setYRot(this.getYRot() + (float)(net.minecraft.util.Mth.wrapDegrees(yaw - this.getYRot()) * turn));
         this.yBodyRot = this.yHeadRot = this.getYRot();
      }
      this.moveTo(to.x, to.y, to.z, this.getYRot(), 0);
   }

   /** Goes so far along a line of points; true at its end. */
   private boolean along(List<double[]> line, double step) {
      this.at += step;
      double left = this.at;
      for (int i = 0; i + 1 < line.size(); i++) {
         double[] a = line.get(i), b = line.get(i + 1);
         double l = Math.hypot(b[0] - a[0], b[1] - a[1]);
         if (left <= l) {
            double t = l < .01 ? 1 : left / l;
            this.put(a[0] + (b[0] - a[0]) * t, a[1] + (b[1] - a[1]) * t, .4);
            return false;
         }
         left -= l;
      }
      double[] end = line.get(line.size() - 1);
      this.put(end[0], end[1], .4);
      return true;
   }

   @Override
   protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
      this.discard();
   }

   private void hoofs(int every) {
      if (this.age % every == 0) {
         this.sound(SoundEvents.RAVAGER_STEP, 2.6F, .6F);
         this.sound(SoundEvents.WOOD_STEP, 2, .5F);
      }
   }

   @Override
   protected void strike(ServerLevel level, int act) {
      if (this.thread == null || this.thread.trail == null && act != GOES || this.age > 400) {
         this.discard();
         return;
      }
      switch (act) {
         case COMES -> {
            this.hoofs(4);
            if (this.age % 7 == 0 && this.thread.trail != null) {
               this.thread.edges();
            }
            if (this.along(this.path, 1.05)) {
               this.at = 0;
               this.thread.light();
               this.act(WAITS);
            }
         }
         case WAITS -> {
            // he noses for it; it is not finished before the hunter has let go of it
            if (this.age % 5 == 1) {
               this.thread.edges();
            }
            double[] a = this.thread.trail.points.get(0), b = this.thread.trail.points.get(Math.min(1, this.thread.trail.points.size() - 1));
            this.face(this.getX() + b[0] - a[0], this.getZ() + b[1] - a[1], 12);
            this.setDeltaMovement(Vec3.ZERO);
            if (this.age == 8) {
               this.sound(SoundEvents.COW_AMBIENT, 2.6F, .45F);
            }
            if (this.age > 30) {
               this.at = 0;
               this.act(RUNS);
            }
         }
         case RUNS -> {
            this.hoofs(3);
            if (this.age % 6 == 1) {
               this.thread.edges();
            }
            boolean end = this.along(this.thread.trail.points, .95);
            this.tramples(level);
            GateA6Thread.Stone stone = this.thread.stone(this.stage.x(this.getX()), this.stage.z(this.getZ()), GateA6Thread.CORNER);
            if (stone != null) {
               this.thread.breaks(stone);
               this.act(STUCK);
            } else if (end && this.thread.trail.done()) {
               this.act(GOES);
               this.thread.clear();
            } else if (end) {
               this.at -= .95;
            }
         }
         case STUCK -> {
            this.setDeltaMovement(Vec3.ZERO);
            if (this.age > 34) {
               this.act(GOES);
               this.thread.clear();
            }
         }
         default -> {
            // down into the ground, where the thread ends
            this.setDeltaMovement(0, -.32, 0);
            if (this.age == 1) {
               this.sound(SoundEvents.ROOTED_DIRT_BREAK, 3, .5F);
            }
            if (this.age % 3 == 0) {
               level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.ROOTED_DIRT.defaultBlockState()), this.getX(), this.stage.world(0, .2, 0).y, this.getZ(), 40, 1.6, .2, 2.4, .1);
            }
            if (this.age > 26) {
               this.discard();
            }
         }
      }
   }

   private void tramples(ServerLevel level) {
      GateStage gate = this.gate();
      Vec3 d = way(this.getYRot());
      for (FloorMob one : level.getEntitiesOfClass(FloorMob.class, this.getBoundingBox().inflate(3, 0, 3))) {
         if (one == this || !one.isAlive() || one instanceof GateLord || !(one instanceof GateA6Creature other)) {
            continue;
         }
         double x = one.getX() - this.getX(), z = one.getZ() - this.getZ(), along = x * d.x + z * d.z, off = Math.abs(x * -d.z + z * d.x);
         if (along < -3.6 || along > 4.2 || off > 1.7 + one.getBbWidth() / 2 || !this.met.add(one.getUUID())) {
            continue;
         }
         boolean great = one instanceof GateA6Elites.Pleacher || one instanceof GateA6Elites.Distaff;
         if (one.asleep()) {
            gate.wake(one.group());
         }
         gate.hurt(one, great ? .15F : .45F);
         if (one.isAlive()) {
            other.thrown(60);
            if (!great) {
               one.setDeltaMovement(d.x * .3 + -d.z * .25 * Math.signum(x * -d.z + z * d.x), .42, d.z * .3 + d.x * .25 * Math.signum(x * -d.z + z * d.x));
            }
         }
         this.sound(SoundEvents.MACE_SMASH_GROUND, 1.6F, .7F);
      }
      for (ServerPlayer one : this.hunters(8)) {
         double x = one.getX() - this.getX(), z = one.getZ() - this.getZ(), along = x * d.x + z * d.z, off = Math.abs(x * -d.z + z * d.x);
         if (along > -3 && along < 4.4 && off < 2 && Math.abs(one.getY() - this.getY()) < 3 && this.met.add(one.getUUID()) && this.burnt(one, 1)) {
            Fight.throwBack(one, one.getX() - d.x + d.z * .8, one.getZ() - d.z - d.x * .8, 6, .4);
         }
      }
   }
}
