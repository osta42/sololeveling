package com.sololeveling;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** Who still keeps the Serpent Stair: the Broom, the Toller and the Scaleling, and two greater ones, the Porter and the Cast Skin. */
public final class GateA5Keepers {
   private GateA5Keepers() {
   }

   /** What all of them share: they look where they were turned, take turns, and stand open once parried. */
   public abstract static class Keeper extends FloorMob {
      public static final int OPEN = 40;
      private int open;
      protected boolean parried;

      Keeper(EntityType<? extends Keeper> type, Level level) {
         super(type, level);
      }

      Keeper(EntityType<? extends Keeper> type, Level level, BossEvent.BossBarColor bar) {
         super(type, level, bar);
      }

      @Override
      protected BodyRotationControl createBodyControl() {
         return new BodyRotationControl(this) {
            @Override
            public void clientTick() {
               Keeper.this.yBodyRot = Keeper.this.getYRot();
               Keeper.this.yHeadRot = Keeper.this.getYRot();
            }
         };
      }

      protected boolean may() {
         GateA5Serpent all = GateA5Serpent.of(this.stage);
         return this.gap <= 0 && (all == null || all.turn());
      }

      @Override
      protected void parried(ServerPlayer player) {
         super.parried(player);
         this.parried = true;
      }

      protected void opened(int ticks) {
         this.parried = false;
         this.open = ticks;
         Holds.drop(this);
         this.act(OPEN);
      }

      @Override
      public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
         return false;
      }

      @Override
      protected final void attack(ServerLevel level, int act) {
         if (act == OPEN) {
            this.getNavigation().stop();
            if (this.age >= this.open) {
               this.done(14);
            }
            return;
         }
         if (this.age <= 1) {
            this.parried = false;
         }
         this.blow(level, act, this.nearest());
      }

      protected abstract void blow(ServerLevel level, int act, ServerPlayer hunter);

      protected void end(int at, int gap, int open) {
         if (this.parried) {
            this.opened(open);
         } else if (this.age >= at) {
            this.done(gap);
         }
      }

      protected void turn(ServerPlayer hunter, float speed) {
         if (hunter != null) {
            this.face(hunter.getX(), hunter.getZ(), speed);
         }
      }

      protected void glint(ServerLevel level, double up) {
         Vec3 at = this.ahead(0.9);
         Fx.shards(level, at.x, this.getY() + up, at.z, 5, 0.1, 0.12, GateA5Serpent.WHITE);
         this.sound(SoundEvents.AMETHYST_BLOCK_HIT, 0.9F, 1.8F);
      }

      /** Goes round a hunter at this distance, if the stair is wide enough for it. */
      protected void round(ServerPlayer hunter, double far, double speed) {
         if (this.tickCount % 12 == 0 || this.getNavigation().isDone()) {
            for (int way = this.getId() % 2 == 0 ? 1 : -1, tries = 0; tries < 2; tries++, way = -way) {
               double a = Math.atan2(this.getZ() - hunter.getZ(), this.getX() - hunter.getX()) + 0.6 * way;
               Vec3 to = new Vec3(hunter.getX() + Math.cos(a) * far, hunter.getY(), hunter.getZ() + Math.sin(a) * far);
               if (this.ground(to)) {
                  this.getNavigation().moveTo(to.x, to.y, to.z, speed);
                  return;
               }
            }
            this.getNavigation().stop();
         }
      }

      /** Whether there is ground to stand on there, and room; half a step up or down counts too. */
      protected boolean ground(Vec3 at) {
         Level level = this.level();
         for (int dy = 1; dy >= -1; dy--) {
            BlockPos p = BlockPos.containing(at).above(dy);
            if (!level.getBlockState(p.below()).getCollisionShape(level, p.below()).isEmpty() && level.getBlockState(p).getCollisionShape(level, p).isEmpty() && level.getBlockState(p.above()).getCollisionShape(level, p.above()).isEmpty()) {
               return true;
            }
         }
         return false;
      }

      protected void back(ServerPlayer hunter, double far, double speed) {
         if (this.tickCount % 10 == 0) {
            Vec3 away = this.position().add(this.position().subtract(hunter.position()).multiply(1, 0, 1).normalize().scale(far));
            if (this.ground(away)) {
               this.getNavigation().moveTo(away.x, away.y, away.z, speed);
            }
         }
         this.turn(hunter, 14);
      }

      protected int along(double far, double half, float power, double thrown, Wounds.Kind wound) {
         double a = Math.toRadians(this.getYRot()), dx = -Math.sin(a), dz = Math.cos(a);
         int hit = 0;
         for (ServerPlayer one : this.hunters(far + 3)) {
            double px = one.getX() - this.getX(), pz = one.getZ() - this.getZ(), along = px * dx + pz * dz, across = Math.abs(px * dz - pz * dx);
            if (along > -0.3 && along < far && across < half + 0.3 && Math.abs(one.getY() - this.getY()) < 2.2 && Fight.hurt(one, this.damageSources().mobAttack(this), this.power(power))) {
               Fight.throwBack(one, this.getX(), this.getZ(), thrown, 0.28);
               if (wound != null) {
                  Wounds.add(one, wound, this, 1);
               }
               hit++;
            }
         }
         return hit;
      }

      protected void lane(ServerLevel level, double far, double half) {
         GateA5Serpent.lane(level, this.position(), this.getYRot(), far, half, GateA5Serpent.ROSE);
      }
   }

   // ---------------------------------------------------------------- the Broom

   /** Sweeps the stair from the top to the bottom, and then from the top again. Flanks: goes round, low and quick. */
   public static final class Broom extends Keeper {
      public static final int SWEEP = FIRST, JAB = FIRST + 1;
      private long jab;

      public Broom(EntityType<? extends Broom> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "broom";
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         if (this.gap <= 0 && Math.abs(hunter.getY() - this.getY()) < 1.6) {
            if (distance > 3 && distance < 7 && level.getGameTime() > this.jab && this.may()) {
               this.jab = level.getGameTime() + 110;
               this.act(JAB);
               return;
            }
            if (distance < 3.4 && this.may()) {
               this.act(SWEEP);
               return;
            }
         }
         if (distance < 7 && this.gap > 8) {
            this.round(hunter, 4.6, 1.1);
            this.turn(hunter, 14);
         } else {
            this.stalk(hunter, 2.8, 1.05);
         }
      }

      @Override
      protected void blow(ServerLevel level, int act, ServerPlayer hunter) {
         if (act == SWEEP) {
            if (this.age < 12) {
               this.turn(hunter, 14);
            }
            if (this.age == 10) {
               this.glint(level, 0.8);
            }
            if (this.age == 16) {
               Vec3 at = this.ahead(1.6);
               this.sound(SoundEvents.BRUSH_GRAVEL, 1.6F, 0.7F);
               this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.0F, 0.8F);
               level.sendParticles(ParticleTypes.CLOUD, at.x, at.y + 0.3, at.z, 14, 0.9, 0.1, 0.9, 0.05);
               this.swing(3.4, 170, 0.8F);
            }
            this.end(38, 26, 28);
         } else if (act == JAB) {
            if (this.age < 11) {
               this.turn(hunter, 18);
            }
            if (this.age == 6 || this.age == 11) {
               this.lane(level, 6, 0.6);
            }
            if (this.age == 9) {
               this.glint(level, 1.2);
            }
            if (this.age == 15) {
               this.lunge(0.75, 0.05);
               this.sound(SoundEvents.TRIDENT_THROW.value(), 1.0F, 1.2F);
            }
            if (this.age == 18) {
               this.along(3.4, 0.7, 1.0F, 2, null);
            }
            this.end(44, 30, 34);
         } else {
            this.done(10);
         }
      }
   }

   // ---------------------------------------------------------------- the Toller

   /** Carries a bell as big as itself and strikes the hours of nobody. Guards: the bell is its shield. */
   public static final class Toller extends Keeper {
      public static final int RAM = FIRST, TOLL = FIRST + 1;
      private long toll;

      public Toller(EntityType<? extends Toller> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "toller";
      }

      @Override
      public boolean hurt(DamageSource source, float amount) {
         if (!this.level().isClientSide && source.getEntity() instanceof ServerPlayer hunter && (this.act() == REST || this.act() == RAM && this.age < 16) && this.off(hunter) < 65) {
            this.sound(SoundEvents.BELL_BLOCK, 0.8F, 1.4F);
            amount *= 0.34F;
         }
         return super.hurt(source, amount);
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         if (Math.abs(hunter.getY() - this.getY()) < 1.6) {
            if (distance < 6 && level.getGameTime() > this.toll && this.may()) {
               this.toll = level.getGameTime() + 170;
               this.act(TOLL);
               return;
            }
            if (distance < 3.6 && this.may()) {
               this.act(RAM);
               return;
            }
         }
         this.stalk(hunter, 2.8, 1.0);
         this.turn(hunter, 5);
      }

      @Override
      protected void blow(ServerLevel level, int act, ServerPlayer hunter) {
         if (act == RAM) {
            if (this.age < 13) {
               this.turn(hunter, 14);
            }
            if (this.age == 11) {
               this.glint(level, 1.3);
            }
            if (this.age == 17) {
               this.lunge(0.6, 0);
               this.sound(SoundEvents.BELL_BLOCK, 1.6F, 0.7F);
               this.swing(3.3, 100, 1.0F);
            }
            this.end(48, 26, 40);
         } else if (act == TOLL) {
            if (this.age == 1) {
               this.sound(SoundEvents.CHAIN_PLACE, 1.4F, 0.6F);
               this.mark(this.getX(), this.getY(), this.getZ(), 2.9, 24, 1.1F, GateA5Serpent.ROSE, () -> {
                  this.sound(SoundEvents.BELL_BLOCK, 3.0F, 0.5F);
                  this.sound(SoundEvents.BELL_RESONATE, 2.0F, 0.8F);
               });
            }
            // the bell hangs from both hands now, and nothing covers it
            this.end(70, 30, 40);
         } else {
            this.done(10);
         }
      }
   }

   // ---------------------------------------------------------------- the Scaleling

   /** One of the great serpent's scales, got up and gone about by itself. Leaps. */
   public static final class Scaleling extends Keeper {
      public static final int SPRING = FIRST, NIP = FIRST + 1;
      private Vec3 land = Vec3.ZERO;
      private long spring;

      public Scaleling(EntityType<? extends Scaleling> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "scaleling";
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         if (this.gap <= 0 && Math.abs(hunter.getY() - this.getY()) < 2.5) {
            if (distance > 3 && distance < 9 && level.getGameTime() > this.spring && this.hasLineOfSight(hunter) && this.may()) {
               this.spring = level.getGameTime() + 100;
               this.land = hunter.position();
               this.act(SPRING);
               return;
            }
            if (distance < 2.4 && this.may()) {
               this.act(NIP);
               return;
            }
         }
         if (this.gap > 10 && distance < 5) {
            this.back(hunter, 5, 1.2);
         } else if (distance < 8) {
            this.round(hunter, 5.5, 1.2);
         } else {
            this.stalk(hunter, 5, 1.15);
         }
      }

      @Override
      protected void blow(ServerLevel level, int act, ServerPlayer hunter) {
         if (act == SPRING) {
            if (this.age <= 14) {
               this.face(this.land.x, this.land.z, 24);
               if (this.age % 4 == 1) {
                  circle(level, this.land.x, this.land.y + 0.15, this.land.z, 1.7, GateA5Serpent.ROSE, 16);
               }
            }
            if (this.age == 1) {
               this.sound(SoundEvents.COPPER_STEP, 1.4F, 1.4F);
            }
            if (this.age == 14) {
               Fight.fling(this, this.land, 0.62);
               this.sound(SoundEvents.BREEZE_JUMP, 0.9F, 1.3F);
            }
            if (this.age > 18 && this.age < 44 && this.onGround()) {
               this.age = 44;
               for (ServerPlayer one : this.hunters(4)) {
                  if (flat(this.getX(), this.getZ(), one) < 2.1 && Math.abs(one.getY() - this.getY()) < 2 && Fight.hurt(one, this.damageSources().mobAttack(this), this.power(1.0F))) {
                     Fight.throwBack(one, this.getX(), this.getZ(), 1.6, 0.25);
                     Wounds.add(one, Wounds.Kind.VENOM, this, 1);
                  }
               }
               this.sound(SoundEvents.COPPER_HIT, 1.4F, 0.9F);
               Fx.shards(level, this.getX(), this.getY() + 0.2, this.getZ(), 8, 0.6, 0.25, 0x5AAB92);
            }
            this.end(64, 24, 30);
         } else if (act == NIP) {
            if (this.age < 9) {
               this.turn(hunter, 24);
            }
            if (this.age == 7) {
               this.glint(level, 0.8);
            }
            if (this.age == 13) {
               this.lunge(0.35, 0.1);
               this.sound(SoundEvents.EVOKER_FANGS_ATTACK, 0.8F, 1.5F);
               this.swing(2.5, 80, 0.6F);
            }
            this.end(30, 30, 24);
         } else {
            this.done(10);
         }
      }
   }

   // ---------------------------------------------------------------- an elite: the Porter

   /** Carried everyone's gifts up, every day; nobody ever told him to put them down. */
   public static final class Porter extends Keeper {
      public static final int STAFF = FIRST, HEAP = FIRST + 1, DOWN = FIRST + 2;
      private long heap, down;
      private final java.util.Set<ServerPlayer> run = new java.util.HashSet<>();

      public Porter(EntityType<? extends Porter> type, Level level) {
         super(type, level, BossEvent.BossBarColor.YELLOW);
      }

      @Override
      public String shape() {
         return "porter";
      }

      @Override
      protected int waking() {
         return 34;
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         long now = level.getGameTime();
         boolean flat = Math.abs(hunter.getY() - this.getY()) < 1.8;
         if (distance > 7 && distance < 15 && now > this.down && flat && this.hasLineOfSight(hunter) && this.may()) {
            this.down = now + 220;
            this.act(DOWN);
         } else if (distance > 4 && distance < 14 && now > this.heap && this.hasLineOfSight(hunter) && this.may()) {
            this.heap = now + 150;
            this.act(HEAP);
         } else if (distance < 4.8 && flat && this.may()) {
            this.act(STAFF);
         } else {
            this.stalk(hunter, 3.8, 1.0);
         }
      }

      @Override
      protected void blow(ServerLevel level, int act, ServerPlayer hunter) {
         if (act == STAFF) {
            if (this.age < 17) {
               this.turn(hunter, 11);
            }
            if (this.age == 15) {
               this.glint(level, 3.0);
            }
            if (this.age == 13 || this.age == 18) {
               this.lane(level, 5.4, 1.0);
            }
            if (this.age == 22) {
               this.sound(SoundEvents.ANVIL_LAND, 1.4F, 0.7F);
               Fx.shards(level, this.ahead(4).x, this.getY() + 0.3, this.ahead(4).z, 14, 0.8, 0.3, 0x8A9088);
               this.along(5.6, 1.0, 1.4F, 4, null);
            }
            this.end(60, 24, 44);
         } else if (act == HEAP) {
            if (this.age < 10) {
               this.turn(hunter, 14);
            }
            if (this.age == 6 && hunter != null) {
               this.sound(SoundEvents.DECORATED_POT_STEP, 1.8F, 0.6F);
               for (int i = 0; i < 3; i++) {
                  double a = this.getId() + i * 2.1, r = i == 0 ? 0 : 2.6;
                  Vec3 at = hunter.position().add(Math.cos(a) * r, 0, Math.sin(a) * r);
                  this.mark(at.x, at.y, at.z, 1.35, 30 + i * 5, 0.9F, GateA5Serpent.ROSE, () -> this.sound(SoundEvents.DECORATED_POT_SHATTER, 1.8F, 0.8F));
                  this.stage.after(12 + i * 5, () -> {
                     if (this.isAlive()) {
                        Fight.hurl(this, this.position().add(0, 3.4, 0), at, Blocks.DECORATED_POT.defaultBlockState(), 0.7F, 0.0F, 0.1);
                     }
                  });
               }
            }
            this.end(62, 24, 30);
         } else if (act == DOWN) {
            // head down, all of it behind him: one cannot stop on a stair
            if (this.age == 1) {
               this.run.clear();
               this.sound(SoundEvents.RAVAGER_STEP, 2.0F, 0.6F);
            }
            if (this.age < 17) {
               this.turn(hunter, 13);
            }
            if (this.age == 10 || this.age == 16 || this.age == 21) {
               this.lane(level, 12, 1.3);
            }
            if (this.age >= 24 && this.age < 42) {
               if (this.ground(this.ahead(1.8))) {
                  this.lunge(0.7, this.getDeltaMovement().y);
               } else {
                  this.setDeltaMovement(0, this.getDeltaMovement().y, 0);
                  this.age = 42;
               }
               if (this.age % 4 == 0) {
                  this.sound(SoundEvents.RAVAGER_STEP, 1.6F, 0.8F);
               }
               for (ServerPlayer one : this.hunters(4)) {
                  if (flat(this.getX(), this.getZ(), one) < 2.3 && this.off(one) < 80 && Math.abs(one.getY() - this.getY()) < 2.2 && this.run.add(one) && Fight.hurt(one, this.damageSources().mobAttack(this), this.power(1.3F))) {
                     Fight.throwBack(one, this.getX(), this.getZ(), 4.5, 0.4);
                  }
               }
            }
            this.end(78, 26, 50);
         } else {
            this.done(10);
         }
      }
   }

   // ---------------------------------------------------------------- an elite: the Cast Skin

   /** The skin it left behind on the landing, which has not noticed that nobody is in it. Grabs. */
   public static final class CastSkin extends Keeper {
      public static final int LASH = FIRST, WRAP = FIRST + 1, RATTLE = FIRST + 2;
      private long wrap, rattle;

      public CastSkin(EntityType<? extends CastSkin> type, Level level) {
         super(type, level, BossEvent.BossBarColor.WHITE);
      }

      @Override
      public String shape() {
         return "castskin";
      }

      @Override
      protected int waking() {
         return 36;
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         long now = level.getGameTime();
         boolean flat = Math.abs(hunter.getY() - this.getY()) < 1.8;
         if (distance < 4.4 && now > this.rattle && this.may()) {
            this.rattle = now + 210;
            this.act(RATTLE);
         } else if (distance < 6 && now > this.wrap && flat && Holds.can(hunter) && this.may()) {
            this.wrap = now + 260;
            this.act(WRAP);
         } else if (distance < 7 && flat && this.may()) {
            this.act(LASH);
         } else if (distance < 3.5) {
            this.back(hunter, 6, 1.2);
         } else {
            this.stalk(hunter, 5.4, 1.1);
         }
      }

      @Override
      protected void blow(ServerLevel level, int act, ServerPlayer hunter) {
         if (act == LASH) {
            if (this.age < 13) {
               this.turn(hunter, 15);
            }
            if (this.age == 8 || this.age == 13) {
               this.lane(level, 7, 0.8);
            }
            if (this.age == 12) {
               this.glint(level, 2.4);
            }
            if (this.age == 18) {
               this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.6F, 1.3F);
               this.sound(SoundEvents.LEASH_KNOT_BREAK, 2.0F, 0.6F);
               this.along(7.2, 0.8, 1.0F, 2.5, Wounds.Kind.BLEED);
            }
            this.end(46, 24, 38);
         } else if (act == WRAP) {
            if (this.age < 16) {
               this.turn(hunter, 13);
            }
            if (this.age % 5 == 0 && this.age < 21) {
               this.lane(level, 6, 1.0);
            }
            if (this.age == 22) {
               this.sound(SoundEvents.WOOL_PLACE, 2.0F, 0.5F);
               for (ServerPlayer one : this.hunters(8)) {
                  if (flat(this.getX(), this.getZ(), one) < 6.2 && this.off(one) < 16 && Math.abs(one.getY() - this.getY()) < 2.2 && Fight.hurt(one, this.damageSources().mobAttack(this), this.power(0.5F)) && Holds.can(one)
                     && Holds.seize(this, one, 36, 1.9, 1.2, p -> Holds.toss(this, p, 6, this.power(0.8F)))) {
                     break;
                  }
               }
            }
            if (this.age > 24 && this.age < 60 && Holds.of(this) == null && !this.parried) {
               this.age = 60;
            }
            this.end(84, 26, 44);
         } else if (act == RATTLE) {
            if (this.age == 1) {
               this.mark(this.getX(), this.getY(), this.getZ(), 3.2, 26, 1.2F, GateA5Serpent.ROSE, () -> this.sound(SoundEvents.BONE_BLOCK_BREAK, 2.4F, 0.6F));
            }
            if (this.age % 3 == 0 && this.age < 26) {
               this.sound(SoundEvents.NOTE_BLOCK_HAT.value(), 1.6F, 0.6F + this.age * 0.04F);
            }
            this.end(60, 26, 30);
         } else {
            this.done(10);
         }
      }

      @Override
      public void die(DamageSource source) {
         Holds.drop(this);
         super.die(source);
      }
   }
}
