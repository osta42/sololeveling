package com.huntercampaign.foes;

import com.huntercampaign.Story;
import com.sololeveling.Combat;
import com.sololeveling.Fx;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/**
 * The toll men. Each kind teaches one thing by how he fights: the sword is slow and buries itself (step aside), the shield
 * turns every blow until the arm behind it gives (keep at it), the knife slips every blow and answers (parry the answer).
 * In the Pit the same men stand guard ({@link Watch}).
 */
public class TollMan extends Foe {
   public static final int SWORD = 0, SHIELD = 1, WAITER = 2, COLD = 3, OVERSEER = 4;
   /** Ticks of warning before each blow lands; the last {@link #GLINT} of them after a glint. */
   static final int CHOP_AT = 27, BASH_AT = 15, HIT_AT = 15, THRUST_AT = 17, GLINT = 7;
   /** How long he stands open: blade in the ground, guard broken, parried, overreached. */
   static final int STUCK_FOR = 36, REEL_FOR = 50, SPENT_FOR = 18;
   static final float CHOP_SHARE = 0.26F, BASH_SHARE = 0.12F, HIT_SHARE = 0.16F, THRUST_SHARE = 0.24F;
   /** What one blow on the shield takes of the arm behind it: four in all. */
   static final float GUARD_BLOW = 0.26F;

   public final int kind;
   private int blows, blocked = -100, side = 1, lost;
   /** On duty: which post is his, and where he has been sent in between. */
   int post = -1, looking;
   Vec3 sent;
   private Vec3 heading, stood;
   boolean flees = true;

   public TollMan(EntityType<? extends TollMan> type, Level level, int kind) {
      super(type, level);
      this.kind = kind;
   }

   static AttributeSupplier.Builder attributes(double health, double speed) {
      return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, health).add(Attributes.MOVEMENT_SPEED, speed).add(Attributes.ATTACK_DAMAGE, 4.0).add(Attributes.FOLLOW_RANGE, 64.0)
         .add(Attributes.KNOCKBACK_RESISTANCE, 0.7).add(Attributes.STEP_HEIGHT, 1.1);
   }

   // ---------------------------------------------------------------- what reaches him

   private boolean guarding() {
      return this.kind == SHIELD && switch (this.act()) {
         case STAND, READY, BASH_WIND, BASH, LOOK -> true;
         default -> false;
      };
   }

   @Override
   protected float open(ServerPlayer one, DamageSource source) {
      if (this.mode == DUTY && this.notice() < 100) {
         return 3.0F; // never saw it coming
      }
      if (this.mode != FIGHT) {
         this.begin(one);
      }
      if (this.guarding() && this.before(one.position(), 0.2)) {
         this.block(one);
         return 0.0F;
      }
      if (this.kind == WAITER && (this.act() == READY || this.act() == SLIP)) {
         if (this.act() == READY) {
            this.slip(one);
         }
         return 0.0F;
      }
      return switch (this.act()) {
         case STUCK, SNEEZE -> 1.5F;
         case REEL -> 1.7F;
         default -> 1.0F;
      };
   }

   @Override
   protected boolean struckByTess(DamageSource source) {
      if (this.guarding() && source.getEntity() != null && this.before(source.getEntity().position(), 0.2)) {
         this.sound(SoundEvents.SHIELD_BLOCK, 0.6F, 1.2F);
         return false;
      }
      return super.struckByTess(source);
   }

   @Override
   protected float most() {
      return this.mode == DUTY ? 1.0F : 0.3F;
   }

   private void block(ServerPlayer one) {
      if (this.tickCount - this.blocked < 6) {
         return; // one blow, however often it touches
      }
      this.blocked = this.tickCount;
      this.sound(SoundEvents.SHIELD_BLOCK, 1.0F, 0.8F + 0.4F * Combat.posture(this) / Combat.maxPosture(this));
      Vec3 at = this.position().add(Vec3.directionFromRotation(0.0F, this.yBodyRot).scale(0.7)).add(0.0, 1.1, 0.0);
      this.world().sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.SPRUCE_PLANKS.defaultBlockState()), at.x, at.y, at.z, 14, 0.2, 0.35, 0.2, 0.1);
      Combat.addPosture(this, Combat.maxPosture(this) * GUARD_BLOW, one);
      if (this.broken()) {
         this.sound(SoundEvents.ZOMBIE_ATTACK_WOODEN_DOOR, 0.9F, 0.8F);
         this.act(REEL);
      }
   }

   /** Under the blow and to the side of it; the answer follows. */
   private void slip(ServerPlayer one) {
      Vec3 to = one.position().subtract(this.position()).multiply(1.0, 0.0, 1.0);
      to = to.lengthSqr() < 0.01 ? this.getLookAngle() : to.normalize();
      this.side = -this.side;
      for (int i = 0; i < 2; i++) {
         Vec3 aside = new Vec3(-to.z * this.side * 0.55, 0.0, to.x * this.side * 0.55);
         if (this.level().noCollision(this, this.getBoundingBox().move(aside.scale(2.0)))) {
            this.setDeltaMovement(aside);
            break;
         }
         this.side = -this.side;
      }
      this.getNavigation().stop();
      this.sound(SoundEvents.PLAYER_ATTACK_NODAMAGE, 0.9F, 1.3F);
      this.act(SLIP);
   }

   // ---------------------------------------------------------------- each tick

   @Override
   protected void tick(ServerPlayer one) {
      switch (this.mode) {
         case FIGHT -> this.fight(one);
         case DUTY -> this.duty(one);
         case TURN -> {
            this.turn(one.position(), 12.0F);
            if (Foes.next(this) && one.distanceToSqr(this) < 30.0 * 30.0 && this.since() > 25) {
               this.begin(one);
               this.says(one, "foe_road", Foes.kind(this));
            }
         }
         case BEATEN -> {
            if (this.flees && this.since() > 60) {
               this.mode = GONE;
               this.act(FLEE);
            } else if (!this.flees && this.since() > 20 * 90 && one.distanceToSqr(this) > 20.0 * 20.0) {
               this.discard();
            }
         }
         case GONE -> {
            if (this.since() % 10 == 0) {
               Vec3 away = this.position().subtract(one.position()).multiply(1.0, 0.0, 1.0).normalize().scale(12.0);
               Vec3 to = this.home != null && this.home.distanceToSqr(this.position()) > 9.0 && this.home.distanceToSqr(one.position()) > 64.0 ? this.home : this.position().add(away);
               this.getNavigation().moveTo(to.x, to.y, to.z, 1.5);
            }
            if (this.since() > 200 || this.since() > 40 && one.distanceToSqr(this) > 26.0 * 26.0) {
               this.discard();
            }
         }
         default -> this.idle(one);
      }
   }

   protected void idle(ServerPlayer one) {
   }

   private void fight(ServerPlayer one) {
      if (this.notice() > 0) {
         this.notice(this.notice() - 2);
      }
      LivingEntity foe = this.victim(one);
      double far = this.distanceTo(foe);
      int since = this.since();
      if (this.broken() && this.act() != REEL) {
         this.act(REEL);
         return;
      }
      if (this.group.equals("pit") && this.hides(one, far)) {
         return;
      }
      switch (this.act()) {
         case READY -> this.ready(one, foe, far, since);
         case WIND -> {
            // over the head, and the line is fixed while there is still time to leave it
            this.still();
            if (since < CHOP_AT - GLINT) {
               this.turn(foe.position(), 14.0F);
               this.aim = foe.position().subtract(this.position()).multiply(1.0, 0.0, 1.0);
            } else if (since == CHOP_AT - GLINT) {
               this.glint(1.0);
            }
            if (since >= CHOP_AT) {
               this.act(STUCK);
               this.chop(foe);
            }
         }
         case STUCK -> {
            this.still();
            if (since > STUCK_FOR) {
               this.act(this.kind == COLD && ++this.blows % 2 == 0 ? SNEEZE : READY);
            }
         }
         case BASH_WIND -> {
            this.still();
            this.turn(foe.position(), 8.0F);
            if (since >= BASH_AT) {
               this.aim = Vec3.directionFromRotation(0.0F, this.getYRot());
               this.act(BASH);
               this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 0.9F, 0.6F);
               this.setDeltaMovement(this.aim.scale(0.45));
               if (this.inLane(foe, 3.2, 1.2)) {
                  Blow blow = this.strike(foe, BASH_SHARE);
                  if (blow == Blow.TOOK) {
                     foe.push(this.aim.x * 0.6, 0.2, this.aim.z * 0.6);
                     foe.hurtMarked = true;
                  } else if (blow == Blow.PARRIED) {
                     this.act(REEL);
                  }
               }
            }
         }
         case BASH -> {
            if (since > 14) {
               this.act(READY);
            }
         }
         case RAISE -> {
            this.still();
            if (since < HIT_AT - 5) {
               this.turn(foe.position(), 12.0F);
            }
            if (since >= HIT_AT) {
               this.aim = Vec3.directionFromRotation(0.0F, this.getYRot());
               this.act(HIT);
               this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 0.8F, 0.9F);
               if (this.inLane(foe, 3.0, 1.1) && this.strike(foe, HIT_SHARE) == Blow.PARRIED) {
                  this.act(REEL);
               }
            }
         }
         case HIT -> {
            if (since > 16) {
               this.act(READY);
            }
         }
         case SLIP -> {
            this.turn(foe.position(), 40.0F);
            if (since > 5) {
               this.act(DRAW);
            }
         }
         case DRAW -> {
            this.still();
            if (since < THRUST_AT - 3) {
               this.turn(foe.position(), 30.0F);
               this.aim = foe.position().subtract(this.position()).multiply(1.0, 0.0, 1.0);
            }
            if (since == THRUST_AT - GLINT) {
               this.glint(0.0);
            }
            if (since >= THRUST_AT) {
               this.act(THRUST);
               this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 0.9F, 1.4F);
            }
         }
         case THRUST -> {
            Vec3 by = this.aim.lengthSqr() < 0.01 ? this.getLookAngle() : this.aim.normalize();
            this.setDeltaMovement(by.x * 0.85, this.getDeltaMovement().y, by.z * 0.85);
            if (!this.struck && this.inLane(foe, 1.9, 0.75)) {
               this.setDeltaMovement(Vec3.ZERO);
               if (this.strike(foe, THRUST_SHARE) == Blow.PARRIED) {
                  this.blows++;
                  this.act(REEL);
                  return;
               }
            }
            if (since >= 4) {
               this.setDeltaMovement(Vec3.ZERO);
               this.act(SPENT);
            }
         }
         case SPENT -> {
            this.still();
            if (since > SPENT_FOR) {
               this.act(READY);
            }
         }
         case SNEEZE -> this.sneeze(since);
         case REEL -> {
            this.still();
            if (since > REEL_FOR && !this.broken()) {
               this.act(READY);
            }
         }
         case WHISTLE -> {
            this.still();
            if (since > 24) {
               this.act(READY);
            }
         }
         default -> this.act(READY);
      }
   }

   private void ready(ServerPlayer one, LivingEntity foe, double far, int since) {
      boolean sees = this.getSensing().hasLineOfSight(foe);
      if (this.kind == SHIELD) {
         // the door is heavy: whoever goes round him is quicker than he turns
         this.turn(foe.position(), 5.0F);
         if (far < 2.7 && since > 12 && this.before(foe.position(), 0.6) && Foes.mayStrike(one, this)) {
            this.still();
            this.act(++this.blows % 3 == 0 ? RAISE : BASH_WIND);
         } else if (far > 2.2 && since % 5 == 0) {
            this.getNavigation().moveTo(foe, 0.95);
         } else if (far <= 2.2) {
            this.still();
         }
         return;
      }
      this.turn(foe.position(), 20.0F);
      if (this.kind == WAITER) {
         boolean swings = one == foe && com.sololeveling.Sys.data(one).time("parry.until") < this.level().getGameTime() && one.swinging && one.swingTime <= 1 && far < 4.5;
         if (swings) {
            this.slip(one);
         } else if (since > 75 && far < 4.5 && sees && Foes.mayStrike(one, this)) {
            this.act(DRAW); // even he has had enough of waiting
         } else if (since % 8 == 0) {
            Vec3 to = foe.position().subtract(this.position()).multiply(1.0, 0.0, 1.0);
            to = to.lengthSqr() < 0.01 ? this.getLookAngle() : to.normalize();
            if (far > 4.0) {
               this.getNavigation().moveTo(foe, 1.1);
            } else {
               // round the hunter, at a knife's length and a half
               Vec3 round = foe.position().subtract(to.scale(3.3)).add(-to.z * 1.6 * this.side, 0.0, to.x * 1.6 * this.side);
               if (!this.getNavigation().moveTo(round.x, round.y, round.z, 0.7)) {
                  this.side = -this.side;
               }
            }
         }
         return;
      }
      if (far < 2.9 && since > 10 && sees && Foes.mayStrike(one, this)) {
         this.still();
         this.act(this.kind == OVERSEER ? RAISE : WIND);
      } else if (far > 2.3 && since % 5 == 0) {
         this.getNavigation().moveTo(foe, far > 8.0 ? 1.2 : 0.9);
      } else if (far <= 2.3) {
         this.still();
      }
   }

   private void still() {
      this.getNavigation().stop();
   }

   private void glint(double up) {
      Vec3 hand = this.position().add(Vec3.directionFromRotation(0.0F, this.getYRot() + 50.0F).scale(0.5)).add(0.0, 1.0 + up, 0.0);
      Fx.slash(this.world(), hand.x, hand.y, hand.z, 3, 0.15, 0xFFFFFF);
      this.sound(SoundEvents.TRIDENT_RETURN, 0.8F, up > 0.0 ? 1.3F : 1.8F);
   }

   private void chop(LivingEntity foe) {
      Vec3 by = this.aim.lengthSqr() < 0.01 ? this.getLookAngle() : this.aim.normalize();
      this.aim = by;
      this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.0F, 0.6F);
      if (this.inLane(foe, 3.5, 0.95) && this.strike(foe, CHOP_SHARE) == Blow.PARRIED) {
         this.act(REEL);
         return;
      }
      Vec3 at = this.position().add(by.scale(2.2));
      var ground = this.level().getBlockState(net.minecraft.core.BlockPos.containing(at.x, this.getY() - 0.5, at.z));
      if (!ground.isAir()) {
         this.world().sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, ground), at.x, this.getY() + 0.1, at.z, 24, 0.25, 0.1, 0.25, 0.1);
      }
      this.sound(SoundEvents.ANVIL_LAND, 0.25F, 1.5F);
   }

   static final int SNEEZES_AT = 20, WIPES_FOR = 46;

   /** Ah... ah... and then nothing exists for him for a good two seconds. */
   final void sneeze(int since) {
      this.still();
      if (since == 1 || since == 10) {
         this.sound(SoundEvents.VILLAGER_AMBIENT, 0.9F, since == 1 ? 1.3F : 1.5F);
      } else if (since == SNEEZES_AT) {
         this.sound(SoundEvents.PANDA_SNEEZE, 2.0F, 0.6F);
         Vec3 nose = this.getEyePosition().add(Vec3.directionFromRotation(20.0F, this.getYRot()).scale(0.5));
         this.world().sendParticles(ParticleTypes.SNEEZE, nose.x, nose.y - 0.3, nose.z, 12, 0.1, 0.05, 0.1, 0.02);
         this.world().sendParticles(ParticleTypes.CLOUD, nose.x, nose.y - 0.3, nose.z, 5, 0.1, 0.05, 0.1, 0.02);
      } else if (since > SNEEZES_AT + WIPES_FOR) {
         this.act(this.mode == FIGHT ? READY : STAND);
      }
   }

   /** Whether he can see nothing at all just now. */
   public final boolean blind() {
      return this.act() == SNEEZE && this.since() >= SNEEZES_AT - 4;
   }

   // ---------------------------------------------------------------- on duty

   /** In a fight in the Pit: out of sight long enough and he goes back to his post. */
   private boolean hides(ServerPlayer one, double far) {
      this.lost = far > 5.0 && !this.getSensing().hasLineOfSight(one) ? this.lost + 1 : 0;
      if (this.lost < 120 || this.act() != READY) {
         return false;
      }
      this.lost = 0;
      this.mode = DUTY;
      this.setTarget(null);
      this.notice(55);
      this.looking = 60;
      this.act(LOOK);
      this.says(one, "foe_pit", "lost");
      return true;
   }

   /** He climbs down steps and never drops further: the lamp brackets under the benches are two and three blocks down, and nobody gets off them again. */
   @Override
   public int getMaxFallDistance() {
      return 1;
   }

   /** On duty he looks for his way across the whole Pit (posts lie up to 90 blocks of walking apart); in a fight only as far as he sees. */
   @Override
   protected net.minecraft.world.entity.ai.navigation.PathNavigation createNavigation(net.minecraft.world.level.Level level) {
      return new net.minecraft.world.entity.ai.navigation.GroundPathNavigation(this, level) {
         @Override
         protected net.minecraft.world.level.pathfinder.Path createPath(java.util.Set<net.minecraft.core.BlockPos> targets, int offset, boolean up, int accuracy, float range) {
            boolean duty = TollMan.this.mode == DUTY;
            this.setMaxVisitedNodesMultiplier(duty ? 8.0F : 1.0F);
            return super.createPath(targets, offset, up, accuracy, duty ? 192.0F : range);
         }
      };
   }

   private void duty(ServerPlayer one) {
      Watch watch = Watch.of(one);
      if (watch == null) {
         return;
      }
      int sure = this.notice();
      float seen = Watch.sight(this, one);
      if (seen > 0.0F) {
         sure = Math.min(100, sure + Math.max(1, Math.round(seen)));
      } else if (this.tickCount % 2 == 0) {
         sure--;
      }
      this.notice(sure);
      if (sure >= 100) {
         watch.seen(one, this);
         return;
      }
      if (sure >= 35) {
         // he has stopped, and looks; that is the moment to be gone
         this.still();
         if (this.act() != LOOK) {
            this.act(LOOK);
            this.sound(SoundEvents.VILLAGER_AMBIENT, 0.7F, 0.7F);
         }
         if (seen > 0.0F) {
            this.turn(one.position(), 4.0F);
         }
         return;
      }
      if (this.act() == LOOK) {
         this.act(STAND);
      }
      Vec3 to = this.sent != null ? this.sent : this.home;
      if (to.distanceToSqr(this.position()) > 1.6) {
         if ((this.tickCount + this.getId()) % 20 == 0 && this.getNavigation().isDone() || to != this.heading) {
            this.heading = to;
            this.getNavigation().moveTo(this.getNavigation().createPath(net.minecraft.core.BlockPos.containing(to), 0), this.sent != null ? 1.15 : 0.95); // to the very block: one beside it is not his post
         }
         if (this.stood == null || this.position().distanceToSqr(this.stood) > 2.25) {
            this.stood = this.position(); // he gets on
            this.lost = 0;
         }
         // no step further for ten seconds, and nobody looking: he has arrived
         if (++this.lost > 200 && (one.distanceToSqr(this) > 24.0 * 24.0 || !one.hasLineOfSight(this))) {
            this.lost = 0;
            this.teleportTo(to.x, to.y, to.z);
         }
         return;
      }
      this.lost = 0;
      if (this.sent != null) {
         this.face(this.getYRot() + 3.0F);
         if (++this.looking > 110) {
            this.looking = 0;
            this.sent = null;
         }
      } else {
         this.still();
         this.face(Mth.approachDegrees(this.getYRot(), this.homeYaw + 38.0F * Mth.sin((this.tickCount + this.getId() * 37) * 0.025F), 5.0F));
      }
   }

   /** On duty at this post, now or at the end of his walk. */
   void post(int post, Vec3 at, float yaw) {
      this.mode = DUTY;
      this.post = post;
      this.home = at;
      this.homeYaw = yaw;
      this.lost = 0;
      this.flees = false;
   }

   @Override
   protected void wounded(ServerPlayer one) {
      Watch watch = this.mode == DUTY ? Watch.of(one) : null;
      if (watch != null) {
         watch.seen(one, this);
      }
   }

   @Override
   protected void again() {
      if (this.group.equals("pit")) {
         this.mode = DUTY;
         this.sent = null;
         this.lost = 0;
         this.setTarget(null);
         this.getNavigation().stop();
         this.notice(0);
         if (this.home != null) {
            this.teleportTo(this.home.x, this.home.y, this.home.z);
         }
         this.act(STAND);
      } else {
         super.again();
      }
   }

   @Override
   protected void fallen(ServerPlayer one) {
      super.fallen(one);
      if (!this.flees) {
         this.act(OUT);
      }
   }

   /** Everything is over: he takes to his heels. */
   void run() {
      this.setTarget(null);
      this.notice(0);
      this.mode = GONE;
      this.act(FLEE);
   }

   protected final Story story(ServerPlayer one) {
      return Story.of(one);
   }

   @Override
   public void addAdditionalSaveData(CompoundTag tag) {
      super.addAdditionalSaveData(tag);
      tag.putInt("Post", this.post);
      tag.putBoolean("Flees", this.flees);
      if (this.group.equals("pit") && this.mode == FIGHT) {
         tag.putInt("Mode", DUTY);
      }
   }

   @Override
   public void readAdditionalSaveData(CompoundTag tag) {
      super.readAdditionalSaveData(tag);
      this.post = tag.getInt("Post");
      this.flees = tag.getBoolean("Flees");
      if (this.mode == BEATEN && !this.flees) {
         this.act(OUT);
      }
   }
}
