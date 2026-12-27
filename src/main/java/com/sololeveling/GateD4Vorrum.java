package com.sololeveling;

import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Vorrum, Who Swallowed the Storm (docs/gates/d4-glass-dunes.md, section 5): blind, and at home under the glass. Its own light gives it away there; dark glass stops it; sand carries none of its lightning. */
public final class GateD4Vorrum extends GateLord {
   public static final int SPADE = FIRST, BEAM = FIRST + 1, DIVE = FIRST + 2, UNDER = FIRST + 3, BURST = FIRST + 4, STUCK = FIRST + 5, CLAP = FIRST + 6, DAZED = FIRST + 7;
   /** Ticks. */
   public static final int WAKES = 62, BREAKS = 26, FIRST_CLAW = 19, SECOND_CLAW = 33, SPADE_ENDS = 56, LIGHTS = 24, OUT = 12, BEAM_ENDS = 62, DIGS = 14, GONE = 28, SWIMS = 90, RISES = 22, BURST_ENDS = 50, STUCK_ENDS = 104, CHARGES = 46, CLAP_ENDS = 80, DAZED_ENDS = 48;
   public static final double REACH = 5.2, ARC = 130.0, LONG = 16.0, HALF = 1.2, ROUND = 3.3, HOLE = 2.7, WIDE = 18.0;
   /** So many open plates it needs before it lets the lightning into the floor: there must be sand to stand on. */
   private static final int ENOUGH = 14;
   private final Set<Integer> met = new HashSet<>();
   private Vec3 along = Vec3.ZERO;
   private int since, claps, pane = -1;

   public GateD4Vorrum(EntityType<? extends GateD4Vorrum> type, Level level) {
      super(type, level, BossEvent.BossBarColor.GREEN);
   }

   @Override
   public String shape() {
      return "vorrum";
   }

   /** It is long, and its warnings are longer. */
   @Override
   public AABB getBoundingBoxForCulling() {
      return super.getBoundingBoxForCulling().inflate(WIDE, 8.0, WIDE);
   }

   @Override
   protected int waking() {
      return WAKES;
   }

   @Override
   protected int turns() {
      return 58;
   }

   @Override
   protected double throwing() {
      return 5.5;
   }

   private GateStage gate() {
      return this.stage instanceof GateStage gate ? gate : null;
   }

   private double px() {
      return this.stage.x(this.getX());
   }

   private double pz() {
      return this.stage.z(this.getZ());
   }

   /** Whether it is under the glass, where no blow comes: for the art too. */
   public static boolean below(int act, double t) {
      return act == WAKE && t < BREAKS || act == DIVE && t > DIGS + 6 || act == UNDER || act == BURST && t < RISES;
   }

   @Override
   protected boolean untouched(DamageSource source) {
      return below(this.act(), this.age) || super.untouched(source);
   }

   @Override
   protected boolean canReel() {
      int act = this.act();
      return act != DIVE && act != UNDER && act != BURST && act != STUCK && super.canReel();
   }

   @Override
   protected boolean kicks() {
      int act = this.act();
      return act != DIVE && act != UNDER && act != BURST && act != STUCK && act != DAZED && super.kicks();
   }

   @Override
   public boolean hurt(DamageSource source, float amount) {
      if (!this.level().isClientSide && (this.act() == STUCK || this.act() == DAZED)) {
         amount *= 1.25F;
      }
      return super.hurt(source, amount);
   }

   @Override
   protected void parried(ServerPlayer player) {
      if (this.act() == SPADE) {
         this.sound(SoundEvents.AMETHYST_CLUSTER_BREAK, 2.0F, 0.5F);
         this.sound(SoundEvents.RAVAGER_STUNNED, 1.8F, 0.6F);
         this.act(DAZED);
      }
   }

   @Override
   protected void woken(ServerLevel level) {
      this.sound(SoundEvents.WARDEN_DIG, 2.4F, 0.6F);
   }

   @Override
   protected void always(ServerLevel level) {
      super.always(level);
      int act = this.act();
      if (this.isNoGravity() && !below(act, this.age)) {
         this.setNoGravity(false);
         this.noPhysics = false;
      }
      if (act == WAKE) {
         if (this.age % 8 == 0 && this.age < BREAKS) {
            this.sound(SoundEvents.GLASS_HIT, 2.0F, 0.4F + this.age * 0.01F);
         }
         if (this.age == BREAKS) {
            this.opens(3.2);
            this.shock(level, 7.0);
         }
         if (this.age == BREAKS + 10) {
            this.sound(SoundEvents.WARDEN_ROAR, 2.4F, 0.7F);
         }
      }
      if (act == REST && this.tickCount % 13 == 0 && this.getDeltaMovement().horizontalDistanceSqr() > 0.001) {
         this.sound(SoundEvents.RAVAGER_STEP, 1.4F, 0.6F);
      }
      if (act == REST && this.tickCount % 50 == 0) {
         this.sound(SoundEvents.AMETHYST_BLOCK_RESONATE, 1.2F, 0.5F);
      }
   }

   private void opens(double wide) {
      if (this.gate() != null) {
         GateD4Floor.of(this.gate()).burst(this.gate(), this.px(), this.pz(), wide);
      }
   }

   /** It throws them back and hurts nobody by it. */
   private void shock(ServerLevel level, double wide) {
      this.sound(SoundEvents.MACE_SMASH_GROUND_HEAVY, 2.0F, 0.6F);
      level.sendParticles(ParticleTypes.CLOUD, this.getX(), this.getY() + 0.3, this.getZ(), 50, 1.8, 0.2, 1.8, 0.08);
      for (ServerPlayer one : this.hunters(wide)) {
         Fight.throwBack(one, this.getX(), this.getZ(), 5.0, 0.4);
      }
   }

   // ---------------------------------------------------------------- choosing

   @Override
   protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
      this.stalk(hunter, 3.8, 1.0);
      if (this.gap > 0) {
         return;
      }
      GateStage gate = this.gate();
      boolean full = this.phase() > 1 && gate != null && GateD4Floor.of(gate).open() >= ENOUGH;
      int next;
      if (full && this.claps <= 0) {
         next = CLAP;
      } else if (this.since >= 2 || distance > 18.0) {
         // never three without a dive: the dive is what can be used against it
         next = DIVE;
      } else if (distance < 5.4) {
         next = this.random.nextInt(4) == 0 ? DIVE : SPADE;
      } else {
         next = this.random.nextInt(5) < 3 ? BEAM : DIVE;
      }
      this.since = next == DIVE ? 0 : this.since + 1;
      this.claps = next == CLAP ? 4 : this.claps - 1;
      this.act(next);
   }

   // ---------------------------------------------------------------- striking

   @Override
   protected void strike(ServerLevel level, int act) {
      ServerPlayer hunter = this.nearest();
      switch (act) {
         case SPADE -> this.spade(hunter);
         case BEAM -> this.beam(level, hunter);
         case DIVE -> this.dive(level, hunter);
         case UNDER -> this.under(hunter);
         case BURST -> this.burst(level);
         case STUCK -> this.stuck();
         case CLAP -> this.clap(level);
         default -> {
            if (this.age % 14 == 4) {
               this.sound(SoundEvents.RAVAGER_STUNNED, 1.0F, 0.7F);
            }
            if (this.age >= DAZED_ENDS) {
               this.done(14);
            }
         }
      }
   }

   private void spade(ServerPlayer hunter) {
      if (this.age == 1) {
         this.sound(SoundEvents.RAVAGER_AMBIENT, 1.6F, 0.6F);
      }
      if (hunter != null && (this.age < FIRST_CLAW - 6 || this.age > FIRST_CLAW + 2 && this.age < SECOND_CLAW - 5)) {
         this.face(hunter.getX(), hunter.getZ(), 10.0F);
      }
      if (this.age == FIRST_CLAW || this.age == SECOND_CLAW) {
         this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 2.0F, 0.5F);
         this.sound(SoundEvents.GLASS_HIT, 2.0F, 0.5F);
         this.swing(REACH, (float)ARC, this.age == FIRST_CLAW ? 1.0F : 0.9F);
         if (this.act() != SPADE) {
            return;
         }
      }
      if (this.age >= SPADE_ENDS) {
         this.done(16);
      }
   }

   private void beam(ServerLevel level, ServerPlayer hunter) {
      if (this.age == 1) {
         this.met.clear();
         this.along = Vec3.ZERO;
         this.sound(SoundEvents.BEACON_ACTIVATE, 2.0F, 1.4F);
      }
      if (this.age < LIGHTS - 6 && hunter != null) {
         this.face(hunter.getX(), hunter.getZ(), 10.0F);
      }
      if (this.age < LIGHTS) {
         return;
      }
      if (this.along == Vec3.ZERO) {
         this.along = this.ahead(1.0).subtract(this.position());
         this.sound(SoundEvents.TRIDENT_THUNDER.value(), 2.4F, 0.8F);
         if (this.gate() != null) {
            // where it runs over open sand, the sand is glass again
            for (double d = 3.0; d <= LONG; d += 1.5) {
               GateD4Floor.of(this.gate()).mend(this.gate(), this.px() + this.along.x * d, this.pz() + this.along.z * d, HALF + 0.3);
            }
         }
      }
      if (this.age < LIGHTS + OUT) {
         for (int i = 0; i < 5; i++) {
            double d = 2.5 + this.random.nextDouble() * (LONG - 2.5);
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, this.getX() + this.along.x * d, this.getY() + 0.5, this.getZ() + this.along.z * d, 3, 0.4, 0.3, 0.4, 0.2);
         }
         for (ServerPlayer one : this.hunters(LONG + 3.0)) {
            double x = one.getX() - this.getX(), z = one.getZ() - this.getZ(), far = x * this.along.x + z * this.along.z, by = Math.abs(x * this.along.z - z * this.along.x);
            if (far > 0.5 && far < LONG + 0.3 && by < HALF + 0.3 && Math.abs(one.getY() - this.getY()) < 3.0 && this.met.add(one.getId()) && this.burnt(one, 1.1F)) {
               Fight.throwBack(one, this.getX(), this.getZ(), 4.0, 0.35);
            }
         }
      }
      if (this.age >= BEAM_ENDS) {
         this.done(16);
      }
   }

   private void dive(ServerLevel level, ServerPlayer hunter) {
      if (this.age == 1) {
         this.sound(SoundEvents.WARDEN_DIG, 2.4F, 0.8F);
      }
      if (this.age == DIGS) {
         this.opens(HOLE);
         level.sendParticles(ParticleTypes.CLOUD, this.getX(), this.getY() + 0.3, this.getZ(), 40, 1.4, 0.2, 1.4, 0.06);
      }
      if (this.age > DIGS + 6) {
         this.sunk();
      }
      if (this.age >= GONE) {
         this.act(UNDER);
      }
   }

   private void sunk() {
      this.setNoGravity(true);
      this.noPhysics = true;
      this.setDeltaMovement(Vec3.ZERO);
      this.fallDistance = 0.0F;
      if (this.stage != null) {
         this.setPos(this.getX(), this.stage.world(0, 0, 0).y, this.getZ());
      }
   }

   private void under(ServerPlayer hunter) {
      this.sunk();
      if (this.age % 7 == 0) {
         this.sound(SoundEvents.WARDEN_DIG, 1.2F, 1.3F);
         this.sound(SoundEvents.GLASS_HIT, 1.4F, 0.4F);
      }
      double d = 0.0;
      if (hunter != null) {
         double x = hunter.getX() - this.getX(), z = hunter.getZ() - this.getZ();
         d = Math.max(0.01, Math.hypot(x, z));
         // a hunter who runs can just stay ahead, and so lead it
         double goes = Math.min(d, 0.12 + 0.17 * Math.min(1.0, this.age / 16.0));
         this.face(hunter.getX(), hunter.getZ(), 18.0F);
         double nx = this.getX() + x / d * goes, nz = this.getZ() + z / d * goes;
         GateStage gate = this.gate();
         if (gate != null) {
            double[] at = GateD4Pan.under(gate.arrangement, gate.x(nx), gate.z(nz), 2.6);
            Vec3 w = gate.world(at[0], 0, at[1]);
            boolean bank = Math.hypot(w.x - nx, w.z - nz) > 0.05;
            nx = w.x;
            nz = w.z;
            if (bank && d < 5.0) {
               // whoever waits on the bank is not safe for ever
               d = Math.min(d, 1.0);
            }
         }
         this.setPos(nx, this.getY(), nz);
      }
      if (this.age >= 26 && d < 1.2 || this.age >= SWIMS) {
         this.act(BURST);
      }
   }

   private void burst(ServerLevel level) {
      GateStage gate = this.gate();
      if (this.age <= 1) {
         this.pane = gate == null ? -1 : GateD4Floor.of(gate).pane(gate, this.px(), this.pz());
         if (this.stage != null) {
            this.stage.prop("ring", this.px(), 0, this.pz(), 0, (int)(ROUND * 10) + RISES * 1000).passing(RISES);
            this.stage.prop("cracks", this.px(), 0, this.pz(), this.random.nextInt(360), RISES).passing(RISES);
         }
      }
      if (this.age < RISES) {
         this.sunk();
         if (this.age % 5 == 0) {
            this.sound(SoundEvents.GLASS_HIT, 2.2F, 0.4F + this.age * 0.03F);
         }
         return;
      }
      if (this.age == RISES) {
         if (gate != null) {
            gate.move(this, this.px(), 0, this.pz());
            if (this.pane >= 0) {
               GateD4Floor.of(gate).knock(gate, this.pane);
               this.act(STUCK);
               return;
            }
         }
         this.opens(HOLE);
         this.sound(SoundEvents.WARDEN_EMERGE, 2.0F, 1.2F);
         this.sound(SoundEvents.MACE_SMASH_GROUND_HEAVY, 2.0F, 0.6F);
         for (ServerPlayer one : this.hunters(ROUND + 3.0)) {
            if (flat(this.getX(), this.getZ(), one) <= ROUND + 0.3 && Math.abs(one.getY() - this.getY()) < 3.0 && this.burnt(one, 1.3F)) {
               Fight.throwBack(one, this.getX(), this.getZ(), 4.5, 0.7);
            }
         }
      }
      if (this.age >= BURST_ENDS) {
         this.done(12);
      }
   }

   private void stuck() {
      if (this.age % 18 == 6) {
         this.sound(SoundEvents.RAVAGER_STUNNED, 1.6F, 0.6F);
         this.sound(SoundEvents.GLASS_HIT, 1.6F, 0.5F);
      }
      if (this.age == STUCK_ENDS - 16 && this.gate() != null) {
         GateD4Floor.of(this.gate()).loose(this.gate(), this.px(), this.pz());
         this.sound(SoundEvents.WARDEN_EMERGE, 1.8F, 1.3F);
      }
      if (this.age >= STUCK_ENDS) {
         this.done(8);
      }
   }

   /** It lets the lightning into the glass. Whoever stands on sand hears it go by. */
   private void clap(ServerLevel level) {
      if (this.age == 1) {
         this.sound(SoundEvents.BEACON_POWER_SELECT, 2.4F, 0.5F);
      }
      if (this.age < CHARGES && this.age % 6 == 0) {
         this.sound(SoundEvents.AMETHYST_BLOCK_RESONATE, 2.0F, 0.6F + this.age * 0.02F);
      }
      if (this.age == CHARGES) {
         this.sound(SoundEvents.LIGHTNING_BOLT_THUNDER, 3.0F, 0.8F);
         this.sound(SoundEvents.TRIDENT_THUNDER.value(), 2.4F, 0.6F);
         GateStage gate = this.gate();
         for (ServerPlayer one : this.hunters(WIDE)) {
            if (flat(this.getX(), this.getZ(), one) > WIDE || one.getY() > this.getY() + 0.8 && !one.onGround() || gate != null && GateD4Floor.of(gate).sandy(gate, gate.x(one.getX()), gate.z(one.getZ()))) {
               continue;
            }
            this.burnt(one, 1.3F);
            if (gate != null) {
               GateD4Floor.of(gate).told(gate);
            }
         }
         for (int i = 0; i < 60; i++) {
            double a = this.random.nextDouble() * Math.PI * 2, d = 2.0 + this.random.nextDouble() * (WIDE - 2.0);
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, this.getX() + Math.sin(a) * d, this.getY() + 0.15, this.getZ() + Math.cos(a) * d, 2, 0.2, 0.1, 0.2, 0.2);
         }
      }
      if (this.age >= CLAP_ENDS) {
         this.done(18);
      }
   }

   @Override
   protected void turning(ServerLevel level, int phase) {
      if (this.age == 2) {
         this.sound(SoundEvents.WARDEN_ROAR, 2.6F, 0.6F);
      }
      if (this.age == 24) {
         // the storm wants to know where its lightning is
         this.sound(SoundEvents.LIGHTNING_BOLT_THUNDER, 4.0F, 0.7F);
         this.opens(4.2);
         this.shock(level, 9.0);
         this.claps = 0;
      }
   }
}
