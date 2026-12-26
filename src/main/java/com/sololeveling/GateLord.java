package com.sololeveling;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;

/**
 * A Lord of ours in one of the 48 gates: a creature of a floor with a bar and with phases no blow can skip. {@link #form}
 * is the phase, from 1, so its art sees it. Between two phases it plays {@link #TURN}, and nothing can hurt it then.
 */
public abstract class GateLord extends FloorMob {
   /** The turn to a new phase: {@link #turning} each tick. */
   public static final int TURN = 99;
   private int phases = 1;

   protected GateLord(EntityType<? extends GateLord> type, Level level, BossEvent.BossBarColor bar) {
      super(type, level, bar);
   }

   /** Health in ordinary monsters of its level, by rank E to S. Numbers for play to settle (docs/gates/BUILDING.md). */
   static final double[] HEALTH = {10, 14, 22, 32, 45, 60};

   /** A Lord's numbers: health by its rank, damage and speed as {@link FloorMob#stats}. Damage 1.6 is usual. */
   protected static AttributeSupplier.Builder lord(Rank rank, double damage, double speed) {
      return stats(HEALTH[rank.ordinal()], damage, speed).add(Attributes.FOLLOW_RANGE, 90.0).add(Attributes.KNOCKBACK_RESISTANCE, 1.0).add(Attributes.STEP_HEIGHT, 1.6)
         .add(Attributes.ARMOR, 4.0);
   }

   final void phases(int phases) {
      this.phases = Math.max(1, phases);
   }

   public final int phases() {
      return this.phases;
   }

   public final int phase() {
      return this.form();
   }

   /** One tick of an attack of its own: {@link #age} is how far it has come. End it with {@link #done}. */
   protected abstract void strike(ServerLevel level, int act);

   /** One tick of the turn to this phase, already begun: roar, change, throw them back. */
   protected void turning(ServerLevel level, int phase) {
   }

   /** Ticks the turn takes. */
   protected int turns() {
      return 50;
   }

   @Override
   protected final void attack(ServerLevel level, int act) {
      if (act != TURN) {
         this.strike(level, act);
         return;
      }
      if (this.age < 1) {
         return; // the tick the turn is called: a gate sets it up at 1, and one that reads that before has nothing to read
      }
      this.turning(level, this.phase());
      if (this.age >= this.turns()) {
         this.done(20);
      }
   }

   @Override
   protected float floorHealth() {
      int phase = this.phase();
      return phase >= this.phases ? 0.0F : this.getMaxHealth() * (1.0F - phase / (float)this.phases);
   }

   @Override
   protected void spent(ServerLevel level) {
      if (this.phase() >= this.phases) {
         return;
      }
      this.form(this.phase() + 1);
      this.act(TURN);
      if (this.stage instanceof GateStage gate) {
         gate.gate.turned(gate, this.phase());
      }
   }

   @Override
   protected boolean canReel() {
      return this.act() != TURN && super.canReel();
   }

   @Override
   protected boolean untouched(DamageSource source) {
      return this.act() == TURN || super.untouched(source);
   }

   @Override
   protected boolean small() {
      return false;
   }

   @Override
   protected int waking() {
      return 50;
   }

   @Override
   protected int dying() {
      return 70;
   }
}
