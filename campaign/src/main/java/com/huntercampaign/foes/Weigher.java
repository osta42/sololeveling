package com.huntercampaign.foes;

import com.huntercampaign.Steps;
import com.huntercampaign.Story;
import com.sololeveling.Fx;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/**
 * The Weigher, Ruddock's right hand: slow, huge, with a steelyard for a club. Where it comes down a ring runs out along the
 * ground, and one jumps it. After every third he has to lean on the thing and breathe.
 */
public final class Weigher extends Foe {
   static final int HEAVE_AT = 30, AGAIN_AT = 12, SWING_AT = 20, LEAN_FOR = 64, REEL_FOR = 50;
   static final float SLAM_SHARE = 0.34F, RING_SHARE = 0.2F, SWEEP_SHARE = 0.24F;
   /** The ring: how fast it runs, how far, how thick it is and how high one has to be over it. */
   static final double RING_SPEED = 0.42, RING_FAR = 11.0, RING_HALF = 0.4, RING_HIGH = 0.35;

   static final class Ring {
      final Vec3 at;
      final BlockState ground;
      int age;
      boolean spent;

      Ring(Vec3 at, BlockState ground) {
         this.at = at;
         this.ground = ground;
      }

      double radius() {
         return 1.2 + RING_SPEED * this.age;
      }
   }

   final List<Ring> rings = new ArrayList<>();
   private final ServerBossEvent bar = new ServerBossEvent(this.getDisplayName(), BossEvent.BossBarColor.YELLOW, BossEvent.BossBarOverlay.PROGRESS);
   private int slams, blows;
   private boolean second, twice;

   public Weigher(EntityType<? extends Weigher> type, Level level) {
      super(type, level);
   }

   static AttributeSupplier.Builder attributes() {
      return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 66.0).add(Attributes.MOVEMENT_SPEED, 0.22).add(Attributes.ATTACK_DAMAGE, 6.0).add(Attributes.FOLLOW_RANGE, 48.0)
         .add(Attributes.KNOCKBACK_RESISTANCE, 1.0).add(Attributes.STEP_HEIGHT, 1.1);
   }

   @Override
   protected float open(ServerPlayer one, DamageSource source) {
      if (this.mode != FIGHT) {
         this.begin(one);
      }
      return this.act() == LEAN || this.act() == REEL ? 1.6F : 1.0F;
   }

   @Override
   protected float most() {
      return 0.12F;
   }

   @Override
   protected float tess() {
      return 0.006F;
   }

   @Override
   public void begin(ServerPlayer one) {
      if (this.mode == FIGHT || this.beaten()) {
         return;
      }
      super.begin(one);
      this.bar.addPlayer(one);
      this.rings.clear();
      this.slams = 0;
      this.twice = this.getHealth() < this.getMaxHealth() * 0.5F;
      Story story = Story.of(one);
      if (story.get("foes.weigher").isEmpty()) {
         story.set("foes.weigher", "met");
         Steps.card(one, "NOTHING LEAVES UNWEIGHED", "THE WEIGHER");
         this.says(one, "foe_weigher", "met");
         this.act(STAND);
      }
   }

   /** Whole again as far as the half he was in: what was won there stays won. */
   @Override
   protected void again() {
      super.again();
      this.rings.clear();
      this.bar.removeAllPlayers();
      this.setHealth(this.getMaxHealth() * (this.twice ? 0.5F : 1.0F));
   }

   @Override
   protected void fallen(ServerPlayer one) {
      super.fallen(one);
      this.rings.clear();
      this.bar.removeAllPlayers();
      this.world().sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, this.getX(), this.getY() + 0.2, this.getZ(), 20, 1.2, 0.1, 1.2, 0.02);
      this.sound(SoundEvents.ANVIL_LAND, 1.0F, 0.4F);
   }

   @Override
   protected void tick(ServerPlayer one) {
      if (this.mode == IDLE) {
         this.turn(one.position(), 3.0F);
         if (this.since() > 40 && one.distanceToSqr(this) < 100.0 && this.getSensing().hasLineOfSight(one)) {
            this.begin(one);
         }
         return;
      }
      if (this.mode != FIGHT) {
         return;
      }
      this.bar.setProgress(this.getHealth() / this.getMaxHealth());
      for (Ring ring : List.copyOf(this.rings)) { // a copy: a ring that brings the hunter down ends the fight, and all rings with it
         if (this.run(ring, one)) {
            this.rings.remove(ring);
         }
      }
      if (this.mode != FIGHT) {
         return;
      }
      if (!this.twice && this.getHealth() < this.getMaxHealth() * 0.5F) {
         this.twice = true;
         this.says(one, "foe_weigher", "twice");
      }
      if (this.broken() && this.act() != REEL) {
         this.act(REEL);
         return;
      }
      int since = this.since();
      double far = this.distanceTo(one);
      switch (this.act()) {
         case STAND -> {
            this.turn(one.position(), 6.0F);
            if (since > 60) {
               this.act(READY);
            }
         }
         case READY -> {
            this.turn(one.position(), 7.0F);
            if (far < 3.9 && since > 12 && ++this.blows % 3 == 0) {
               this.getNavigation().stop();
               this.act(SWING);
            } else if (far < 4.2 && since > 12 || far < 9.5 && since > 46) {
               this.getNavigation().stop();
               this.second = false;
               this.act(HEAVE);
            } else if (far > 3.0 && since % 5 == 0) {
               this.getNavigation().moveTo(one, far > 9.0 ? 1.25 : 0.9);
            }
         }
         case HEAVE -> {
            this.getNavigation().stop();
            int at = this.second ? AGAIN_AT : HEAVE_AT;
            if (since < at - 7) {
               this.turn(one.position(), 9.0F);
            }
            if (since == at - 9) {
               this.sound(SoundEvents.RAVAGER_AMBIENT, 0.8F, 0.7F);
            }
            if (since >= at) {
               this.slam(one);
            }
         }
         case SLAM -> {
            if (since > (this.twice && !this.second ? 5 : 24)) {
               if (this.twice && !this.second) {
                  this.second = true;
                  this.act(HEAVE);
               } else if (++this.slams >= 3) {
                  this.slams = 0;
                  this.act(LEAN);
                  this.says(one, "foe_weigher", "lean");
               } else {
                  this.act(READY);
               }
            }
         }
         case SWING -> {
            this.getNavigation().stop();
            if (since < SWING_AT - 4) {
               this.turn(one.position(), 9.0F);
            }
            if (since == SWING_AT - 7) {
               this.sound(SoundEvents.TRIDENT_RETURN, 1.0F, 0.6F);
            }
            if (since >= SWING_AT) {
               this.act(SWEEP);
               this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.2F, 0.4F);
               if (far < 4.3 && Math.abs(one.getY() - this.getY()) < 2.5 && this.before(one.position(), 0.1)) {
                  Blow blow = this.strike(one, SWEEP_SHARE);
                  if (blow == Blow.PARRIED) {
                     this.act(REEL);
                  } else if (blow == Blow.TOOK) {
                     Vec3 away = one.position().subtract(this.position()).multiply(1.0, 0.0, 1.0).normalize();
                     one.push(away.x * 0.9, 0.3, away.z * 0.9);
                     one.hurtMarked = true;
                  }
               }
            }
         }
         case SWEEP -> {
            if (since > 20) {
               this.act(READY);
            }
         }
         case LEAN -> {
            if (since > LEAN_FOR) {
               this.act(READY);
            }
         }
         case REEL -> {
            if (since > REEL_FOR && !this.broken()) {
               this.act(READY);
            }
         }
         default -> this.act(READY);
      }
   }

   /** Where the steelyard comes down; from there the ring runs. */
   private void slam(ServerPlayer one) {
      Vec3 at = this.position().add(Vec3.directionFromRotation(0.0F, this.getYRot()).scale(2.6));
      BlockState ground = this.level().getBlockState(BlockPos.containing(at.x, this.getY() - 0.5, at.z));
      if (ground.isAir()) {
         ground = this.getBlockStateOn();
      }
      this.act(SLAM);
      this.world().sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, ground), at.x, this.getY() + 0.2, at.z, 60, 0.7, 0.2, 0.7, 0.2);
      this.world().sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, at.x, this.getY() + 0.1, at.z, 8, 0.6, 0.05, 0.6, 0.02);
      this.sound(SoundEvents.MACE_SMASH_GROUND_HEAVY, 1.2F, 0.7F);
      this.sound(SoundEvents.ANVIL_LAND, 0.5F, 0.5F);
      Ring ring = new Ring(new Vec3(at.x, this.getY(), at.z), ground);
      if (one.position().subtract(at).horizontalDistanceSqr() < 1.7 * 1.7 && Math.abs(one.getY() - this.getY()) < 2.5) {
         ring.spent = true; // one blow, not the blow and its ring
         if (this.strike(one, SLAM_SHARE) == Blow.PARRIED) {
            this.act(REEL);
         }
      }
      this.rings.add(ring);
   }

   /** One tick of a ring. True once it has run out. */
   private boolean run(Ring ring, ServerPlayer one) {
      ring.age++;
      double r = ring.radius();
      if (r > RING_FAR) {
         return true;
      }
      BlockParticleOption dirt = new BlockParticleOption(ParticleTypes.BLOCK, ring.ground);
      DustParticleOptions brass = new DustParticleOptions(new Vector3f(0.95F, 0.68F, 0.25F), 0.8F);
      int dots = (int)(r * 9.0) + 9;
      for (int i = 0; i < dots; i++) {
         double a = Math.PI * 2.0 * i / dots, x = ring.at.x + Math.cos(a) * r, z = ring.at.z + Math.sin(a) * r, y = this.floor(x, ring.at.y, z);
         if (Double.isNaN(y)) {
            continue;
         }
         // the edge is sparks that are gone at once, so that one sees where it is, not where it was
         this.world().sendParticles(ParticleTypes.CRIT, x, y + 0.15, z, 1, 0.0, 0.05, 0.0, 0.0);
         if (i % 4 == ring.age % 4) {
            this.world().sendParticles(brass, x, y + 0.1, z, 1, 0.02, 0.02, 0.02, 0.0);
         }
         if (i % 3 == ring.age % 3) {
            this.world().sendParticles(dirt, x, y + 0.15, z, 1, 0.05, 0.1, 0.05, 0.05);
         }
      }
      if (ring.age % 5 == 0) {
         this.level().playSound(null, ring.at.x, ring.at.y, ring.at.z, SoundEvents.DEEPSLATE_TILES_BREAK, net.minecraft.sounds.SoundSource.HOSTILE, 0.8F, 0.5F);
      }
      double far = Math.sqrt(one.position().subtract(ring.at).horizontalDistanceSqr());
      if (!ring.spent && Math.abs(far - r) < RING_HALF) {
         double ground = this.floor(one.getX(), ring.at.y, one.getZ());
         if (!Double.isNaN(ground) && one.getY() < ground + RING_HIGH) {
            ring.spent = true;
            share = RING_SHARE;
            one.invulnerableTime = 0;
            // the ground itself: nobody's blade to parry
            boolean took = one.hurt(new DamageSource(this.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(DamageTypes.MOB_ATTACK_NO_AGGRO)), 6.0F);
            share = 0.0F;
            if (took) {
               one.push(0.0, 0.42, 0.0);
               one.hurtMarked = true;
               Fx.ring(this.world(), one.getX(), one.getY() + 0.1, one.getZ(), 0xE0502E);
            }
         }
      }
      return false;
   }

   /** The ground a ring runs on here: a step up or down at most. Not a number where it breaks off. */
   private double floor(double x, double y, double z) {
      for (int dy = 1; dy >= -1; dy--) {
         BlockPos p = BlockPos.containing(x, y + dy - 0.5, z);
         if (!this.level().getBlockState(p).getCollisionShape(this.level(), p).isEmpty()) {
            return this.level().getBlockState(p.above()).getCollisionShape(this.level(), p.above()).isEmpty() ? p.getY() + this.level().getBlockState(p).getCollisionShape(this.level(), p).max(net.minecraft.core.Direction.Axis.Y)
               : Double.NaN;
         }
      }
      return Double.NaN;
   }

   @Override
   public void remove(RemovalReason reason) {
      this.bar.removeAllPlayers();
      super.remove(reason);
   }

   @Override
   public void addAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
      super.addAdditionalSaveData(tag);
      tag.putBoolean("Twice", this.twice);
   }

   @Override
   public void readAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
      super.readAdditionalSaveData(tag);
      this.twice = tag.getBoolean("Twice");
   }

}
