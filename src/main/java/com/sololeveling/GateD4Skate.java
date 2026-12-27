package com.sololeveling;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** A Dune Skate (docs/gates/d4-glass-dunes.md, section 4): a ray that swims in sand. Under the glass one sees its light, and that is the lesson for its Lord. */
public final class GateD4Skate extends FloorMob {
   public static final int SINK = FIRST, UNDER = FIRST + 1, LEAP = FIRST + 2, TAIL = FIRST + 3, STRANDED = FIRST + 4;
   /** Ticks: gone; the longest swim; the ring is up, in the air, lying there; the tail, and all of it; on its back. */
   public static final int SINKS = 14, SWIMS = 60, RISES = 20, FLIES = 16, LEAP_ENDS = 72, SWEEPS = 14, TAIL_ENDS = 32, STRANDED_ENDS = 46;
   public static final double ROUND = 1.8, SWEEP = 3.2;
   private Vec3 from, to;

   public GateD4Skate(EntityType<? extends GateD4Skate> type, Level level) {
      super(type, level);
   }

   @Override
   public String shape() {
      return "skate";
   }

   @Override
   public AABB getBoundingBoxForCulling() {
      return super.getBoundingBoxForCulling().inflate(3.0, 4.0, 3.0);
   }

   @Override
   protected int waking() {
      return 20;
   }

   @Override
   protected double throwing() {
      return 2.5;
   }

   @Override
   protected void woken(ServerLevel level) {
      this.sound(SoundEvents.BRUSH_SAND, 1.6F, 0.6F);
   }

   /** Whether it is under the glass: for blows, and for the art. */
   public static boolean below(int act, double t) {
      return act == SINK && t > SINKS - 4 || act == UNDER || act == LEAP && t < RISES;
   }

   @Override
   protected boolean untouched(DamageSource source) {
      return below(this.act(), this.age) || super.untouched(source);
   }

   @Override
   protected boolean canReel() {
      return this.act() != SINK && this.act() != UNDER && !(this.act() == LEAP && this.age < RISES + FLIES) && super.canReel();
   }

   private GateStage gate() {
      return this.stage instanceof GateStage gate ? gate : null;
   }

   @Override
   protected void always(ServerLevel level) {
      super.always(level);
      if (this.isNoGravity() && this.act() != UNDER && this.act() != LEAP) {
         this.setNoGravity(false);
         this.noPhysics = false;
      }
   }

   @Override
   protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
      this.stalk(hunter, 3.4, 0.9);
      if (this.gap > 0) {
         return;
      }
      if (distance < 2.9 && Math.abs(hunter.getY() - this.getY()) < 1.8 && this.random.nextInt(5) < 2) {
         this.act(TAIL);
      } else if (distance < 16.0) {
         this.act(SINK);
      }
   }

   @Override
   protected void parried(ServerPlayer player) {
      this.sound(SoundEvents.TURTLE_HURT, 1.4F, 0.8F);
      this.act(STRANDED);
   }

   @Override
   protected void attack(ServerLevel level, int act) {
      ServerPlayer hunter = this.nearest();
      this.getNavigation().stop();
      switch (act) {
         case SINK -> {
            if (this.age == 1) {
               this.sound(SoundEvents.SAND_BREAK, 1.6F, 0.6F);
            }
            if (this.age >= SINKS) {
               this.act(UNDER);
            }
         }
         case UNDER -> this.swims(hunter);
         case LEAP -> this.leaps();
         case TAIL -> {
            if (this.age == 1) {
               this.sound(SoundEvents.AMETHYST_BLOCK_RESONATE, 1.2F, 1.4F);
            }
            if (this.age < SWEEPS - 4 && hunter != null) {
               this.face(hunter.getX(), hunter.getZ(), 12.0F);
            }
            if (this.age == SWEEPS) {
               this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.2F, 0.8F);
               this.swing(SWEEP, 160.0F, 0.6F);
               if (this.act() != TAIL) {
                  return;
               }
            }
            if (this.age >= TAIL_ENDS) {
               this.done(18 + this.random.nextInt(16));
            }
         }
         default -> {
            if (this.age >= STRANDED_ENDS) {
               this.done(14);
            }
         }
      }
   }

   private void swims(ServerPlayer hunter) {
      this.setNoGravity(true);
      this.noPhysics = true;
      this.setDeltaMovement(Vec3.ZERO);
      if (this.age % 9 == 0) {
         this.sound(SoundEvents.BRUSH_SAND, 1.2F, 0.8F);
      }
      if (hunter != null) {
         double x = hunter.getX() - this.getX(), z = hunter.getZ() - this.getZ(), d = Math.max(0.01, Math.hypot(x, z)), goes = Math.min(d, 0.36);
         this.face(hunter.getX(), hunter.getZ(), 24.0F);
         this.slide(this.getX() + x / d * goes, this.getZ() + z / d * goes);
         if (d > 0.9 && this.age < SWIMS) {
            return;
         }
      }
      if (this.age >= 16) {
         this.act(LEAP);
      }
   }

   private void slide(double x, double z) {
      GateStage gate = this.gate();
      if (gate == null) {
         this.setPos(x, this.getY(), z);
         return;
      }
      double[] at = GateD4Pan.under(gate.arrangement, gate.x(x), gate.z(z), 1.6);
      int pane = GateD4Floor.of(gate).pane(gate, at[0], at[1]);
      if (pane >= 0 && this.act() == LEAP) {
         // it knows better than to come up there
         double[] mid = GateD4Pan.PANES[gate.arrangement][pane];
         double dx = at[0] - mid[0], dz = at[1] - mid[1], d = Math.max(0.1, Math.hypot(dx, dz));
         at = new double[]{mid[0] + dx / d * (GateD4Pan.PANE + 0.9), mid[1] + dz / d * (GateD4Pan.PANE + 0.9)};
      }
      Vec3 w = gate.world(at[0], 0, at[1]);
      this.setPos(w.x, w.y, w.z);
   }

   private void leaps() {
      GateStage gate = this.gate();
      if (this.age <= 1) {
         this.slide(this.getX(), this.getZ());
         this.from = this.position();
         Vec3 on = this.ahead(3.4);
         this.to = on;
         if (gate != null) {
            double[] at = GateD4Pan.under(gate.arrangement, gate.x(on.x), gate.z(on.z), 1.4);
            this.to = gate.world(at[0], 0, at[1]);
            gate.prop("ring", gate.x(this.getX()), 0, gate.z(this.getZ()), 0, (int)(ROUND * 10) + RISES * 1000).passing(RISES);
         }
         this.sound(SoundEvents.GLASS_HIT, 1.8F, 0.6F);
      }
      if (this.from == null || this.to == null) {
         this.from = this.to = this.position();
      }
      if (this.age < RISES) {
         this.setNoGravity(true);
         this.noPhysics = true;
         this.setDeltaMovement(Vec3.ZERO);
         return;
      }
      if (this.age == RISES) {
         this.sound(SoundEvents.TURTLE_HURT_BABY, 1.4F, 0.5F);
         if (gate != null) {
            GateD4Floor.of(gate).burst(gate, gate.x(this.getX()), gate.z(this.getZ()), 1.2);
         }
         for (ServerPlayer one : this.hunters(ROUND + 2.0)) {
            if (flat(this.getX(), this.getZ(), one) <= ROUND + 0.3 && Math.abs(one.getY() - this.getY()) < 2.4 && Fight.hurt(one, this.damageSources().mobAttack(this), this.power(0.8F))) {
               Fight.throwBack(one, this.getX(), this.getZ(), 2.5, 0.55);
            }
            if (this.act() != LEAP) {
               this.to = null;
               return;
            }
         }
      }
      int t = this.age - RISES;
      if (t > 0 && t <= FLIES) {
         double f = t / (double)FLIES;
         this.setNoGravity(true);
         this.noPhysics = true;
         this.setDeltaMovement(Vec3.ZERO);
         this.fallDistance = 0.0F;
         this.setPos(this.from.x + (this.to.x - this.from.x) * f, this.from.y + 12.0 * f * (1.0 - f), this.from.z + (this.to.z - this.from.z) * f);
      }
      if (t == FLIES + 1) {
         this.setNoGravity(false);
         this.noPhysics = false;
         this.sound(SoundEvents.TURTLE_EGG_CRACK, 1.4F, 0.5F);
      }
      if (this.age >= LEAP_ENDS) {
         this.done(24 + this.random.nextInt(20));
      }
   }
}
