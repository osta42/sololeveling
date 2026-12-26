package com.sololeveling;

import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** The Toll (docs/gates/e3-tollbridge.md, section 7): a troll the bridge has grown over. He has no legs: he wades in the paving, and he pushes. */
public final class GateE3Toll extends GateLord {
   public static final int SHOVE = FIRST, OWED = FIRST + 1, UNDER = FIRST + 2, RISE = FIRST + 3, REELS = FIRST + 4, KNOCKS = FIRST + 5;
   /** He is in the stone, and nothing reaches him. */
   public static final int DOWN = 0;
   /** Ticks: Move Along, and its second half; both fists, and how long they are stuck; sinking, wading at most, the ring, stuck in his own hole; reeling; knocking. */
   public static final int PUSHES = 24, AGAIN = 20, SHOVE_ENDS = 46, FALLS = 28, OWED_ENDS = 84, SINKS = 20, WADES = 110, COMES = 26, RISE_ENDS = 86, REELS_END = 40, KNOCKS_END = 44, WAKES = 60;
   public static final double LONG = 8.0, HALF = 1.8, RING = 2.8, HOLE = 2.6;
   private Vec3 under;
   private int waits = 120, last, shoves;
   private boolean half, twice;

   public GateE3Toll(EntityType<? extends GateE3Toll> type, Level level) {
      super(type, level, BossEvent.BossBarColor.YELLOW);
   }

   @Override
   public String shape() {
      return "toll";
   }

   @Override
   protected int waking() {
      return WAKES;
   }

   @Override
   protected int turns() {
      return KNOCKS_END;
   }

   @Override
   protected double throwing() {
      return 5.0;
   }

   /** So far down is he, 0 to 1: for the art. */
   public static double sunk(int act, double t) {
      return switch (act) {
         case WAKE -> 1.0 - GateE3Bridge.smooth((t - 14.0) / 22.0);
         case UNDER -> GateE3Bridge.smooth((t - 4.0) / 14.0);
         case RISE -> t < COMES ? 1.0 : 0.0;
         default -> 0.0;
      };
   }

   private void setts(ServerLevel level, double x, double y, double z, int count, double wide) {
      level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.STONE_BRICKS.defaultBlockState()), x, y + 0.2, z, count, wide, 0.15, wide, 0.2);
   }

   @Override
   protected void woken(ServerLevel level) {
      this.sound(SoundEvents.DEEPSLATE_BREAK, 2.4F, 0.4F);
      this.setts(level, this.getX(), this.getY(), this.getZ(), 60, 1.2);
   }

   @Override
   protected void always(ServerLevel level) {
      super.always(level);
      this.waits--;
      if (this.act() != UNDER && this.act() != RISE && this.flag(DOWN)) {
         this.flag(DOWN, false);
      }
      if (this.act() == WAKE && this.age == 20) {
         this.sound(SoundEvents.RAVAGER_ROAR, 1.6F, 0.4F);
         this.setts(level, this.getX(), this.getY(), this.getZ(), 90, 1.6);
      }
      if (this.act() == REST && this.tickCount % 11 == 0 && this.getDeltaMovement().horizontalDistanceSqr() > 0.001) {
         this.sound(SoundEvents.STONE_BREAK, 0.8F, 0.4F);
         this.setts(level, this.getX(), this.getY(), this.getZ(), 10, 1.2);
      }
      if (!this.half && this.phases() == 1 && this.act() == REST && this.getHealth() < this.getMaxHealth() * 0.5F) {
         this.half = true;
         if (this.stage instanceof GateStage gate) {
            gate.gate.turned(gate, 2);
         }
         this.act(KNOCKS);
      }
   }

   private boolean lower() {
      return this.half || this.phase() > 1;
   }

   // ---------------------------------------------------------------- choosing

   @Override
   protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
      this.stalk(hunter, 3.2, 1.0);
      if (this.gap > 0) {
         return;
      }
      if (this.waits <= 0 && (distance > 4.5 || this.waits < -160) || distance > 13.0) {
         this.act(UNDER);
         this.last = UNDER;
      } else if (distance < 6.6 && (this.shoves >= 2 || this.last == SHOVE && this.random.nextInt(3) > 0)) {
         this.shoves = 0;
         this.last = OWED;
         this.act(OWED);
      } else if (distance < 6.4) {
         GateE3Fight.warn(this, hunter);
         this.shoves++;
         this.last = SHOVE;
         this.twice = false;
         this.act(SHOVE);
      }
   }

   @Override
   protected void parried(ServerPlayer player) {
      if (this.act() == SHOVE) {
         this.sound(SoundEvents.ANVIL_LAND, 1.0F, 0.6F);
         this.sound(SoundEvents.RAVAGER_STUNNED, 1.6F, 0.6F);
         this.act(REELS);
      }
   }

   /** Fists stuck, stuck in his own hole, or reeling: now. */
   public static boolean open(int act, double t) {
      return act == OWED && t > FALLS && t < OWED_ENDS - 6 || act == RISE && t > COMES + 4 && t < RISE_ENDS - 6 || act == REELS;
   }

   @Override
   public boolean hurt(DamageSource source, float amount) {
      if (!this.level().isClientSide && this.act() == OWED && open(OWED, this.age)) {
         amount *= 1.25F;
      }
      return super.hurt(source, amount);
   }

   @Override
   protected boolean untouched(DamageSource source) {
      return super.untouched(source) || this.flag(DOWN);
   }

   @Override
   protected boolean canReel() {
      return super.canReel() && this.act() != UNDER && this.act() != KNOCKS && !(this.act() == RISE && this.age <= COMES);
   }

   // ---------------------------------------------------------------- striking

   @Override
   protected void strike(ServerLevel level, int act) {
      ServerPlayer hunter = this.nearest();
      switch (act) {
         case SHOVE -> this.shove(level, hunter);
         case OWED -> this.owed(level, hunter);
         case UNDER -> this.wade(level);
         case RISE -> this.rises(level);
         case REELS -> {
            if (this.age % 14 == 3) {
               this.sound(SoundEvents.CHAIN_HIT, 1.2F, 0.5F);
            }
            if (this.age >= REELS_END) {
               this.done(16);
            }
         }
         default -> {
            this.knocks(level);
            if (this.age >= KNOCKS_END) {
               this.done(12);
            }
         }
      }
   }

   private void shove(ServerLevel level, ServerPlayer hunter) {
      int hits = this.twice ? AGAIN : PUSHES;
      if (this.age == 1) {
         this.sound(SoundEvents.GRINDSTONE_USE, 1.6F, 0.4F);
         this.sound(SoundEvents.RAVAGER_AMBIENT, 1.2F, 0.5F);
      }
      if (this.age < hits - 9 && hunter != null) {
         this.face(hunter.getX(), hunter.getZ(), 10.0F);
      }
      if (this.age == hits) {
         this.sound(SoundEvents.DEEPSLATE_BREAK, 2.0F, 0.5F);
         this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.8F, 0.4F);
         Vec3 on = this.ahead(1.0).subtract(this.position());
         for (double r = 1.5; r < LONG; r += 0.8) {
            this.setts(level, this.getX() + on.x * r, this.getY(), this.getZ() + on.z * r, 6, 0.7);
         }
         for (ServerPlayer one : this.hunters(LONG + 4.0)) {
            double x = one.getX() - this.getX(), z = one.getZ() - this.getZ(), far = x * on.x + z * on.z;
            if (far < -0.5 || far > LONG + 0.3 || Math.abs(x * on.z - z * on.x) > HALF + 0.3 || Math.abs(one.getY() - this.getY()) > 2.2) {
               continue;
            }
            if (Fight.hurt(one, this.damageSources().mobAttack(this), this.power(0.8F))) {
               GateE3Fight.push(this, one, one.getX() - on.x * 4.0, one.getZ() - on.z * 4.0, 8.0);
            }
            if (this.act() != SHOVE) {
               return;
            }
         }
      }
      if (this.act() == SHOVE && this.lower() && !this.twice && this.age == hits + 10) {
         // and the other hand
         this.twice = true;
         this.act(SHOVE);
         this.form2(true);
         return;
      }
      if (this.act() == SHOVE && this.age >= SHOVE_ENDS) {
         this.done(18);
      }
   }

   /** The second push comes from the other hand: its art asks. */
   public static final int LEFT = 1;

   private void form2(boolean left) {
      this.flag(LEFT, left);
   }

   @Override
   protected void act(int act) {
      super.act(act);
      if (this.flag(LEFT)) {
         this.flag(LEFT, false);
      }
   }

   private void owed(ServerLevel level, ServerPlayer hunter) {
      if (this.age == 1) {
         this.under = null;
         this.sound(SoundEvents.RAVAGER_ATTACK, 1.6F, 0.4F);
      }
      if (this.age == 6) {
         Vec3 to = hunter == null ? this.ahead(4.0) : hunter.position();
         double x = to.x - this.getX(), z = to.z - this.getZ(), d = Math.max(0.1, Math.hypot(x, z)), r = Math.clamp(d, 2.8, 6.6);
         this.under = new Vec3(this.getX() + x / d * r, this.stage.middle.getY(), this.getZ() + z / d * r);
         this.stage.prop("spot", this.stage.x(this.under.x), 0, this.stage.z(this.under.z), 0, 1).passing(FALLS - 6);
         this.sound(SoundEvents.AMETHYST_BLOCK_CHIME, 2.0F, 0.6F);
      }
      if (this.under == null) {
         return;
      }
      if (this.age < FALLS) {
         this.face(this.under.x, this.under.z, 16.0F);
      }
      if (this.age == FALLS) {
         this.sound(SoundEvents.MACE_SMASH_GROUND_HEAVY, 2.0F, 0.6F);
         this.sound(SoundEvents.DEEPSLATE_BREAK, 2.4F, 0.4F);
         this.setts(level, this.under.x, this.under.y, this.under.z, 90, 1.5);
         Fx.ring(level, this.under.x, this.under.y + 0.2, this.under.z, GateE3Bridge.WARNS);
         for (ServerPlayer one : this.hunters(RING + 10.0)) {
            if (flat(this.under.x, this.under.z, one) <= RING + 0.3 && Math.abs(one.getY() - this.under.y) < 2.2 && this.burnt(one, 1.3F)) {
               Wounds.add(one, Wounds.Kind.DENT, this, 1);
               GateE3Fight.push(this, one, this.under.x, this.under.z, 4.0);
            }
         }
         GateE3Fight fight = GateE3Fight.of(this);
         if (fight != null) {
            fight.crackAll(this.stage.x(this.under.x), this.stage.z(this.under.z), 4.0);
         }
      }
      if (this.age > FALLS + 8 && this.age < OWED_ENDS - 8 && this.age % 15 == 0) {
         this.sound(SoundEvents.RAVAGER_AMBIENT, 1.0F, 0.4F);
         this.setts(level, this.under.x, this.under.y, this.under.z, 8, 0.9);
      }
      if (this.age >= OWED_ENDS) {
         this.done(14);
      }
   }

   /** The hunter who is farthest off, of those who are on the bridge at all. */
   private ServerPlayer farthest() {
      ServerPlayer best = null;
      for (ServerPlayer one : this.hunters(70.0)) {
         if (best == null || flat(this.getX(), this.getZ(), one) > flat(this.getX(), this.getZ(), best)) {
            best = one;
         }
      }
      return best;
   }

   private void wade(ServerLevel level) {
      if (this.age == 1) {
         this.sound(SoundEvents.DEEPSLATE_BREAK, 2.4F, 0.4F);
         this.sound(SoundEvents.RAVAGER_AMBIENT, 1.4F, 0.4F);
      }
      if (this.age == 12) {
         this.flag(DOWN, true);
      }
      if (this.age % 4 == 0) {
         this.setts(level, this.getX(), this.getY(), this.getZ(), 12, 1.0);
      }
      if (this.age < SINKS) {
         return;
      }
      ServerPlayer prey = this.farthest();
      if (this.age % 9 == 0) {
         this.sound(SoundEvents.STONE_BREAK, 1.4F, 0.4F);
      }
      if (prey != null && this.age % 5 == 0) {
         this.getNavigation().moveTo(prey, 1.25);
      }
      double x = this.stage.x(this.getX()), z = this.stage.z(this.getZ());
      boolean room = z < -14.5 || z > -13.0 && GateE3Bridge.inside(x, z) > 1.4;
      if (prey == null || room && flat(this.getX(), this.getZ(), prey) < 1.0 && this.age > SINKS + 14 || this.age >= SINKS + WADES) {
         this.getNavigation().stop();
         this.setDeltaMovement(Vec3.ZERO);
         this.act(RISE);
      }
   }

   private void rises(ServerLevel level) {
      if (this.age == 1) {
         this.flag(DOWN, true);
         this.sound(SoundEvents.AMETHYST_BLOCK_CHIME, 2.0F, 0.6F);
      }
      if (this.age < COMES && this.age % 3 == 0) {
         this.setts(level, this.getX(), this.getY(), this.getZ(), 8, 1.1);
      }
      if (this.age == COMES) {
         this.flag(DOWN, false);
         this.sound(SoundEvents.MACE_SMASH_GROUND, 2.0F, 0.5F);
         this.sound(SoundEvents.DEEPSLATE_BREAK, 2.4F, 0.4F);
         this.setts(level, this.getX(), this.getY(), this.getZ(), 110, 1.5);
         Fx.ring(level, this.getX(), this.getY() + 0.2, this.getZ(), GateE3Bridge.WARNS);
         for (ServerPlayer one : this.hunters(HOLE + 4.0)) {
            if (flat(this.getX(), this.getZ(), one) <= HOLE + 0.3 && Math.abs(one.getY() - this.getY()) < 2.4 && this.burnt(one, 1.1F)) {
               GateE3Fight.push(this, one, this.getX(), this.getZ(), 5.0);
            }
         }
      }
      if (this.age > COMES + 8 && this.age % 16 == 0) {
         this.sound(SoundEvents.RAVAGER_STUNNED, 1.0F, 0.5F);
      }
      if (this.age >= RISE_ENDS) {
         this.waits = (this.lower() ? 170 : 230) + this.random.nextInt(60);
         this.done(16);
      }
   }

   @Override
   protected boolean kicks() {
      // while he is stuck he is stuck, and there is nobody behind one who is under the road
      return !open(this.act(), this.age) && !this.flag(DOWN) && this.act() != RISE && super.kicks();
   }

   /** Twice, with his knuckles. */
   private void knocks(ServerLevel level) {
      if (this.age == 14 || this.age == 30) {
         this.sound(SoundEvents.ANVIL_LAND, 1.0F, 0.4F);
         this.sound(SoundEvents.DEEPSLATE_PLACE, 2.4F, 0.4F);
         Vec3 at = this.ahead(1.8);
         this.setts(level, at.x, at.y, at.z, 40, 0.8);
      }
   }

   @Override
   protected void turning(ServerLevel level, int phase) {
      this.knocks(level);
      GateE3Fight fight = GateE3Fight.of(this);
      if (this.age == 30 && fight != null) {
         for (GateE3Bridge.Piece p : GateE3Bridge.PIECES) {
            if (p.onSquare()) {
               fight.crack(p);
            }
         }
      }
   }
}
