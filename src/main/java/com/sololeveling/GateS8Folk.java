package com.sololeveling;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** What belongs to doors and was never let in: turns are taken, a mistake leaves them open. */
public abstract class GateS8Folk extends FloorMob {
   /** Stands or lies open after a mistake of its own. Out of the way of the creatures' own numbers. */
   public static final int OPEN = FIRST + 31;
   /** What his people and he warn with: the violet of the gate, but far brighter than its stones. */
   static final int WARN = 0xE060FF;
   private final int[] ready = new int[8];
   private int openFor;
   /** A hunter has parried it in this move. */
   protected boolean parried;

   protected GateS8Folk(EntityType<? extends GateS8Folk> type, Level level) {
      super(type, level);
   }

   /** One tick of an attack of its own. */
   protected abstract void deed(ServerLevel level, int act);

   /** Nothing holds it: walk, or begin something. */
   protected abstract void goes(ServerLevel level, ServerPlayer hunter, double distance);

   protected final GateStage gate() {
      return this.stage instanceof GateStage gate ? gate : null;
   }

   protected final boolean ready(int act) {
      return this.tickCount >= this.ready[act - FIRST];
   }

   protected final void again(int act, int ticks) {
      this.ready[act - FIRST] = this.tickCount + ticks;
   }

   /** Only two of them, and one more for each hunter more, attack at the same time. */
   protected final boolean may() {
      GateStage gate = this.gate();
      int now = 0;
      for (GateS8Folk one : this.level().getEntitiesOfClass(GateS8Folk.class, this.getBoundingBox().inflate(28), m -> m != this && m.isAlive())) {
         if (one.act() >= FIRST && one.act() < FIRST + 4) {
            now++;
         }
      }
      return now < 1 + (gate == null ? 1 : gate.party);
   }

   protected final void open(int ticks) {
      this.openFor = ticks;
      this.act(OPEN);
   }

   @Override
   protected final void fight(ServerLevel level, ServerPlayer hunter, double distance) {
      this.goes(level, hunter, distance);
   }

   @Override
   protected final void attack(ServerLevel level, int act) {
      if (act == OPEN) {
         if (this.age % 6 == 1) {
            stars(level, this, 1);
         }
         if (this.age >= this.openFor) {
            this.done(12);
         }
         return;
      }
      if (this.age == 1) {
         this.parried = false;
      }
      this.deed(level, act);
   }

   @Override
   protected void parried(ServerPlayer player) {
      this.parried = true;
   }

   protected final void voice(SoundEvent sound, float volume, float pitch) {
      this.level().playSound(null, this.getX(), this.getY() + 0.5, this.getZ(), sound, SoundSource.HOSTILE, volume, pitch * (0.94F + this.random.nextFloat() * 0.12F));
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource source) {
      return SoundEvents.ZOMBIE_ATTACK_WOODEN_DOOR;
   }

   @Override
   protected float getSoundVolume() {
      return 0.5F;
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SoundEvents.WOODEN_DOOR_CLOSE;
   }

   // ---------------------------------------------------------------- helpers

   /** Stars over whoever stands open. */
   static void stars(ServerLevel level, LivingEntity mob, double high) {
      double y = mob.getY() + mob.getBbHeight() * high + 0.35, r = 0.35 + mob.getBbWidth() * 0.35, from = mob.tickCount * 0.3;
      for (int i = 0; i < 4; i++) {
         double a = from + i * Math.PI / 2;
         level.sendParticles(ParticleTypes.WAX_ON, mob.getX() + Math.cos(a) * r, y, mob.getZ() + Math.sin(a) * r, 1, 0, 0, 0, 0);
      }
   }

   static void dust(ServerLevel level, double x, double y, double z, int colour, float size) {
      level.sendParticles(new DustParticleOptions(Vec3.fromRGB24(colour).toVector3f(), size), x, y, z, 1, 0, 0, 0, 0);
   }

   /** A bow over the ground: the edge of a blow that goes round. */
   static void bow(ServerLevel level, FloorMob mob, double reach, double arc, int colour) {
      int n = Math.max(3, (int)(reach * arc / 50));
      for (int i = -n; i <= n; i++) {
         Vec3 way = GateA3Creature.way(mob.getYRot() + i * arc / 2 / n);
         dust(level, mob.getX() + way.x * reach, mob.getY() + 0.2, mob.getZ() + way.z * reach, colour, 1.5F);
      }
   }

   /** A blow before it, at everybody in reach: throws so far and leaves a wound. How many were hurt. */
   static int blow(FloorMob mob, List<ServerPlayer> hunters, float amount, double reach, double arc, double blocks, Wounds.Kind wound) {
      int hit = 0;
      for (ServerPlayer player : hunters) {
         double x = player.getX() - mob.getX(), z = player.getZ() - mob.getZ();
         float off = Math.abs(Mth.wrapDegrees((float)Math.toDegrees(Mth.atan2(z, x)) - 90.0F - mob.getYRot()));
         if (Math.hypot(x, z) <= reach + 0.4 && off <= arc / 2 && Math.abs(player.getY() - mob.getY()) < 3.2 && Fight.hurt(player, mob.damageSources().mobAttack(mob), amount)) {
            Fight.throwBack(player, mob.getX(), mob.getZ(), blocks, 0.3);
            if (wound != null) {
               Wounds.add(player, wound, mob, 1);
            }
            hit++;
         }
      }
      return hit;
   }

   protected final int blow(double reach, double arc, float power, double blocks, Wounds.Kind wound) {
      return blow(this, this.hunters(reach + 3), this.power(power), reach, arc, blocks, wound);
   }

   /** Somewhere to stand that far ahead, and all the way to it. */
   protected final boolean firm(Vec3 way, double far) {
      for (double d = Math.min(1.5, far); d <= far; d += 1.5) {
         if (Double.isNaN(GateA3Creature.ground(this.level(), this.getX() + way.x * d, this.getY() + 0.6, this.getZ() + way.z * d, 3))) {
            return false;
         }
      }
      return !Double.isNaN(GateA3Creature.ground(this.level(), this.getX() + way.x * far, this.getY() + 0.6, this.getZ() + way.z * far, 3));
   }

   // ---------------------------------------------------------------- the Hasp

   /** A padlock on four old keys. What it shuts on stays where it is for a while. */
   public static final class Hasp extends GateS8Folk {
      public static final int CLAMP = FIRST, SNAP = FIRST + 1;
      private final Set<ServerPlayer> struck = new HashSet<>();

      public Hasp(EntityType<? extends Hasp> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "hasp";
      }

      @Override
      protected int waking() {
         return 14;
      }

      @Override
      protected void woken(ServerLevel level) {
         this.voice(SoundEvents.CHAIN_PLACE, 1.2F, 1.2F);
         this.gap = 10 + this.random.nextInt(50);
      }

      @Override
      protected SoundEvent getHurtSound(DamageSource source) {
         return SoundEvents.CHAIN_HIT;
      }

      @Override
      protected SoundEvent getDeathSound() {
         return SoundEvents.CHAIN_BREAK;
      }

      @Override
      protected void goes(ServerLevel level, ServerPlayer hunter, double distance) {
         boolean flat = Math.abs(hunter.getY() - this.getY()) < 2.6;
         if (this.gap <= 0 && flat && this.may()) {
            if (distance < 2.3) {
               this.act(SNAP);
               return;
            }
            if (distance < 6 && this.ready(CLAMP) && this.hasLineOfSight(hunter)) {
               this.again(CLAMP, 90);
               this.act(CLAMP);
               return;
            }
         }
         if (this.tickCount % 9 == 0 && this.getDeltaMovement().horizontalDistanceSqr() > 0.002) {
            this.voice(SoundEvents.CHAIN_STEP, 0.5F, 1.5F);
         }
         this.stalk(hunter, this.gap > 0 ? 3.6 : 2, 1);
      }

      @Override
      protected void deed(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         if (this.age < 11 && hunter != null) {
            this.face(hunter.getX(), hunter.getZ(), 22);
         }
         Vec3 way = GateA3Creature.way(this.getYRot());
         if (act == CLAMP) {
            if (this.age == 1) {
               this.struck.clear();
               this.voice(SoundEvents.CHAIN_FALL, 1.2F, 1.5F);
            }
            if (this.age % 4 == 1 && this.age < 13) {
               GateA3Creature.lane(level, this.position(), way.x, way.z, 5, 1.1, WARN);
            }
            if (this.age == 14) {
               double far = hunter == null ? 4 : Math.clamp(this.distanceTo(hunter) + 0.6, 2, 5);
               this.setDeltaMovement(way.x * far * (this.firm(way, far) ? 0.17 : 0.03), 0.32, way.z * far * (this.firm(way, far) ? 0.17 : 0.03));
               this.hasImpulse = true;
               this.voice(SoundEvents.CROSSBOW_SHOOT, 0.9F, 0.8F);
            }
            if (this.age > 14 && this.age <= 24) {
               for (ServerPlayer one : this.hunters(4)) {
                  if (!this.struck.contains(one) && one.getBoundingBox().intersects(this.getBoundingBox().inflate(0.4, 0.3, 0.4))) {
                     this.struck.add(one);
                     if (Fight.hurt(one, this.damageSources().mobAttack(this), this.power(0.6F))) {
                        // the leg is in the lock: slow for two seconds
                        one.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 2));
                        this.voice(SoundEvents.ANVIL_PLACE, 0.8F, 1.7F);
                     }
                     if (this.parried) {
                        this.setDeltaMovement(way.x * -0.35, 0.3, way.z * -0.35);
                        this.open(40);
                        return;
                     }
                  }
               }
            }
            if (this.age >= 40) {
               this.done(34);
            }
         } else {
            if (this.age == 12) {
               this.voice(SoundEvents.CHAIN_HIT, 1.2F, 0.8F);
               this.blow(2.1, 90, 0.45F, 1.4, null);
               if (this.parried) {
                  this.open(40);
                  return;
               }
            }
            if (this.age >= 28) {
               this.done(26);
            }
         }
      }
   }

   // ---------------------------------------------------------------- the Draught

   /** What comes in under the door. It lies down flat, is behind a hunter, and stands up. */
   public static final class Draught extends GateS8Folk {
      public static final int UNDER = FIRST, RAKE = FIRST + 1;
      /** For its art: it lies flat on the ground, and nothing finds it. */
      public static final int FLAT = 0;
      private Vec3 to;

      public Draught(EntityType<? extends Draught> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "draught";
      }

      @Override
      protected int waking() {
         return 18;
      }

      @Override
      protected void woken(ServerLevel level) {
         this.voice(SoundEvents.BREEZE_IDLE_GROUND, 1.2F, 0.7F);
         this.again(UNDER, 20 + this.random.nextInt(60));
      }

      @Override
      protected SoundEvent getHurtSound(DamageSource source) {
         return SoundEvents.WOOL_HIT;
      }

      @Override
      protected SoundEvent getDeathSound() {
         return SoundEvents.BREEZE_LAND;
      }

      @Override
      protected boolean untouched(DamageSource source) {
         return this.flag(FLAT) || super.untouched(source);
      }

      @Override
      protected void always(ServerLevel level) {
         super.always(level);
         if (this.act() != UNDER && this.flag(FLAT)) {
            this.flag(FLAT, false);
         }
      }

      @Override
      protected void goes(ServerLevel level, ServerPlayer hunter, double distance) {
         boolean flat = Math.abs(hunter.getY() - this.getY()) < 2.6;
         if (this.gap <= 0 && flat && this.may()) {
            if (distance < 2.8) {
               this.act(RAKE);
               return;
            }
            if (distance > 3.5 && distance < 13 && this.ready(UNDER)) {
               this.again(UNDER, 130);
               this.act(UNDER);
               return;
            }
         }
         this.stalk(hunter, this.gap > 0 ? 4.6 : 2.4, 1);
      }

      @Override
      protected void deed(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         if (act == UNDER) {
            if (this.age == 1) {
               this.to = null;
               this.voice(SoundEvents.BREEZE_SLIDE, 1.2F, 0.8F);
            }
            if (this.age == 8) {
               this.flag(FLAT, true);
            }
            if (this.age >= 8 && this.age <= 26 && hunter != null) {
               if (this.age <= 18) {
                  // behind them, as they look now
                  Vec3 way = GateA3Creature.way(hunter.getYRot());
                  Vec3 at = hunter.position().subtract(way.x * 2.1, 0, way.z * 2.1);
                  if (!Double.isNaN(GateA3Creature.ground(level, at.x, at.y + 0.6, at.z, 2))) {
                     this.to = at;
                  }
               }
               if (this.to != null) {
                  Vec3 left = this.to.subtract(this.position());
                  double far = left.horizontalDistance(), speed = Math.min(0.75, far / Math.max(2, 27 - this.age) * 1.8);
                  if (far > 0.2) {
                     this.setDeltaMovement(left.x / far * speed, this.getDeltaMovement().y, left.z / far * speed);
                     this.hasImpulse = true;
                  }
                  this.face(this.to.x, this.to.z, 60);
               }
               if (this.age % 3 == 0) {
                  level.sendParticles(ParticleTypes.CLOUD, this.getX(), this.getY() + 0.1, this.getZ(), 2, 0.3, 0.02, 0.3, 0.01);
               }
            }
            if (this.age == 27) {
               this.flag(FLAT, false);
               this.setDeltaMovement(0, this.getDeltaMovement().y, 0);
               this.voice(SoundEvents.BREEZE_IDLE_AIR, 1.4F, 0.6F);
            }
            if (this.age >= 27 && this.age < 39 && hunter != null) {
               this.face(hunter.getX(), hunter.getZ(), 30);
               if (this.age % 4 == 0) {
                  bow(level, this, 2.6, 110, WARN);
               }
            }
            if (this.age == 41) {
               this.voice(SoundEvents.PLAYER_ATTACK_SWEEP, 1.2F, 0.8F);
               this.blow(2.6, 110, 0.9F, 2, null);
               if (this.parried) {
                  this.open(40);
                  return;
               }
            }
            if (this.age >= 62) {
               this.done(26);
            }
         } else {
            if ((this.age < 10 || this.age > 13 && this.age < 17) && hunter != null) {
               this.face(hunter.getX(), hunter.getZ(), 16);
            }
            if (this.age == 12 || this.age == 19) {
               this.parried = false;
               this.voice(SoundEvents.PLAYER_ATTACK_SWEEP, 1.0F, 1.3F);
               this.blow(2.4, 100, 0.45F, 1.2, null);
               if (this.parried) {
                  this.open(40);
                  return;
               }
            }
            if (this.age >= 34) {
               this.done(26);
            }
         }
      }
   }

   // ---------------------------------------------------------------- the Doorbearer

   /** A traveller behind their own front door. It is not they who are dangerous. */
   public static final class Doorbearer extends GateS8Folk {
      public static final int SHOVE = FIRST, COMEIN = FIRST + 1;
      /** For its art: the door stands open. */
      public static final int AJAR = 0;

      public Doorbearer(EntityType<? extends Doorbearer> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "doorbearer";
      }

      @Override
      protected int waking() {
         return 26;
      }

      @Override
      protected int dying() {
         return 34;
      }

      @Override
      protected void woken(ServerLevel level) {
         this.voice(SoundEvents.WOODEN_DOOR_OPEN, 1.2F, 0.5F);
         this.again(COMEIN, 50);
      }

      private boolean ajar() {
         return this.flag(AJAR);
      }

      /** The door is before them: a blow from there does next to nothing, until it stands open. */
      @Override
      public boolean hurt(DamageSource source, float amount) {
         if (!this.level().isClientSide && source.getSourcePosition() != null) {
            if (this.ajar()) {
               amount *= 1.25F;
            } else if (this.act() != OPEN) {
               Vec3 from = source.getSourcePosition().subtract(this.position()), way = GateA3Creature.way(this.getYRot());
               if (from.x * way.x + from.z * way.z > 0.35 * from.horizontalDistance()) {
                  amount *= 0.15F;
                  this.voice(SoundEvents.SHIELD_BLOCK, 1.0F, 0.6F);
               }
            }
         }
         return super.hurt(source, amount);
      }

      @Override
      protected void always(ServerLevel level) {
         super.always(level);
         if (this.act() != COMEIN && this.ajar()) {
            this.flag(AJAR, false);
            this.voice(SoundEvents.WOODEN_DOOR_CLOSE, 1.4F, 0.6F);
         }
      }

      @Override
      protected void goes(ServerLevel level, ServerPlayer hunter, double distance) {
         boolean flat = Math.abs(hunter.getY() - this.getY()) < 2.4;
         if (this.gap <= 0 && flat && this.may()) {
            if (distance < 3.2) {
               this.act(SHOVE);
               return;
            }
            if (distance < 7.4 && this.ready(COMEIN) && this.off(hunter) < 30 && this.hasLineOfSight(hunter)) {
               this.again(COMEIN, 150);
               this.act(COMEIN);
               return;
            }
         }
         this.stalk(hunter, 2.6, 1);
      }

      @Override
      protected void deed(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         Vec3 way = GateA3Creature.way(this.getYRot());
         if (this.age < 16 && hunter != null) {
            this.face(hunter.getX(), hunter.getZ(), 8);
         }
         if (act == SHOVE) {
            if (this.age % 4 == 1 && this.age < 19) {
               GateA3Creature.lane(level, this.position(), way.x, way.z, 3.6, 2, WARN);
            }
            if (this.age == 20) {
               if (this.firm(way, 1.8)) {
                  this.setDeltaMovement(way.x * 0.5, 0.05, way.z * 0.5);
                  this.hasImpulse = true;
               }
               this.voice(SoundEvents.ZOMBIE_ATTACK_WOODEN_DOOR, 1.4F, 0.6F);
               this.blow(3.3, 80, 1.0F, 4, null);
               if (this.parried) {
                  this.open(40);
                  return;
               }
            }
            if (this.age >= 44) {
               this.done(26);
            }
         } else {
            if (this.age == 1) {
               this.voice(SoundEvents.IRON_DOOR_OPEN, 1.4F, 0.5F);
            }
            if (this.age % 4 == 1 && this.age < 24) {
               GateA3Creature.lane(level, this.position(), way.x, way.z, 7, 1.6, WARN);
            }
            if (this.age == 18) {
               this.flag(AJAR, true);
               this.voice(SoundEvents.WOODEN_DOOR_OPEN, 1.8F, 0.6F);
            }
            if (this.age == 24) {
               this.voice(SoundEvents.WARDEN_ATTACK_IMPACT, 1.4F, 0.8F);
               for (ServerPlayer one : GateA3Creature.inLane(this, this.hunters(9), way, 7.2, 1.8)) {
                  if (this.hasLineOfSight(one) && Fight.hurt(one, this.damageSources().mobAttack(this), this.power(1.2F))) {
                     // it pulls them to the door
                     Fight.throwBack(one, one.getX() * 2 - this.getX(), one.getZ() * 2 - this.getZ(), 3, 0.25);
                  }
               }
               if (this.parried) {
                  this.open(56);
                  return;
               }
            }
            if (this.age > 26 && this.age % 6 == 1) {
               stars(level, this, 1);
            }
            if (this.age >= 70) {
               this.done(24);
            }
         }
      }
   }

   // ---------------------------------------------------------------- the Casement

   /** A window that walks. What looks out of it need not look out of this one. */
   public static final class Casement extends GateS8Folk {
      public static final int LOOK = FIRST, ELSEWHERE = FIRST + 1, SHUT = FIRST + 2;
      static final double FAR = 18, NEAR = 12;
      private Vec3 from = Vec3.ZERO, way = Vec3.ZERO;

      public Casement(EntityType<? extends Casement> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "casement";
      }

      @Override
      protected int waking() {
         return 22;
      }

      @Override
      protected void woken(ServerLevel level) {
         this.voice(SoundEvents.WOODEN_TRAPDOOR_OPEN, 1.4F, 0.6F);
         this.gap = 20 + this.random.nextInt(40);
      }

      @Override
      protected SoundEvent getHurtSound(DamageSource source) {
         return SoundEvents.GLASS_HIT;
      }

      @Override
      protected SoundEvent getDeathSound() {
         return SoundEvents.GLASS_BREAK;
      }

      @Override
      protected void goes(ServerLevel level, ServerPlayer hunter, double distance) {
         boolean flat = Math.abs(hunter.getY() - this.getY()) < 3;
         if (this.gap <= 0 && flat && this.may()) {
            if (distance < 3) {
               this.act(SHUT);
               return;
            }
            if (distance < 17 && this.ready(ELSEWHERE) && this.random.nextInt(2) == 0) {
               this.again(ELSEWHERE, 170);
               this.act(ELSEWHERE);
               return;
            }
            if (distance < 16 && this.hasLineOfSight(hunter)) {
               this.act(LOOK);
               return;
            }
         }
         if (distance < 5.5) {
            // it would rather look from farther off
            Vec3 away = this.position().subtract(hunter.position()).multiply(1, 0, 1).normalize();
            if (this.firm(away, 3)) {
               if (this.tickCount % 10 == 0) {
                  this.getNavigation().moveTo(this.getX() + away.x * 4, this.getY(), this.getZ() + away.z * 4, 1);
               }
               return;
            }
         }
         this.stalk(hunter, 11, 1);
      }

      private void shaft(ServerLevel level, Vec3 at, Vec3 way, double far, double high, float power) {
         for (double d = 0; d < far; d += 0.5) {
            level.sendParticles(ParticleTypes.END_ROD, at.x + way.x * d, at.y + high, at.z + way.z * d, 1, 0.05, 0.05, 0.05, 0.004);
         }
         level.playSound(null, at.x, at.y + 1, at.z, SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.HOSTILE, 2.0F, 0.6F);
         level.playSound(null, at.x, at.y + 1, at.z, SoundEvents.GUARDIAN_ATTACK, SoundSource.HOSTILE, 0.6F, 1.6F);
         for (ServerPlayer one : this.hunters(34)) {
            double x = one.getX() - at.x, z = one.getZ() - at.z, along = x * way.x + z * way.z, off = Math.abs(x * way.z - z * way.x);
            if (along > 0 && along < far && off < 0.95 && Math.abs(one.getY() - at.y) < 2.6) {
               this.burnt(one, power);
            }
         }
      }

      @Override
      protected void deed(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         switch (act) {
            case LOOK -> {
               if (this.age < 18 && hunter != null) {
                  this.face(hunter.getX(), hunter.getZ(), 12);
               }
               if (this.age == 1) {
                  this.voice(SoundEvents.WOODEN_TRAPDOOR_OPEN, 1.4F, 0.8F);
               }
               Vec3 ahead = GateA3Creature.way(this.getYRot());
               if (this.age % 4 == 1 && this.age < 26) {
                  GateA3Creature.lane(level, this.position(), ahead.x, ahead.z, FAR, 1.4, WARN);
               }
               if (this.age == 26) {
                  this.shaft(level, this.position(), ahead, FAR, 1.6, 1.0F);
               }
               if (this.age >= 52) {
                  this.done(36);
               }
            }
            case ELSEWHERE -> {
               if (this.age == 1) {
                  this.way = Vec3.ZERO;
                  this.voice(SoundEvents.WOODEN_TRAPDOOR_CLOSE, 1.4F, 0.7F);
               }
               if (this.age == 8 && hunter != null && this.gate() != null) {
                  // from the side they are not looking to
                  GateStage gate = this.gate();
                  Vec3 side = GateA3Creature.way(hunter.getYRot() + (this.random.nextBoolean() ? 100 : -100) + this.random.nextInt(40));
                  this.from = hunter.position().add(side.x * 6, 0, side.z * 6);
                  this.way = side.scale(-1);
                  float yaw = (float)Math.toDegrees(Mth.atan2(this.way.z, this.way.x)) - 90;
                  gate.prop("pane", gate.x(this.from.x), gate.y(this.from.y), gate.z(this.from.z), yaw, 0).passing(48);
                  level.playSound(null, this.from.x, this.from.y + 1, this.from.z, SoundEvents.WOODEN_TRAPDOOR_OPEN, SoundSource.HOSTILE, 1.8F, 1.2F);
               }
               if (this.way != Vec3.ZERO) {
                  if (this.age % 4 == 1 && this.age < 34) {
                     GateA3Creature.lane(level, this.from, this.way.x, this.way.z, NEAR, 1.4, WARN);
                  }
                  if (this.age == 34) {
                     this.shaft(level, this.from, this.way, NEAR, 1.1, 0.9F);
                  }
               }
               if (this.age >= 60) {
                  this.done(30);
               }
            }
            default -> {
               if (this.age < 12 && hunter != null) {
                  this.face(hunter.getX(), hunter.getZ(), 14);
               }
               if (this.age == 14) {
                  this.voice(SoundEvents.WOODEN_TRAPDOOR_CLOSE, 1.8F, 0.6F);
                  this.blow(2.7, 100, 0.6F, 3.5, null);
                  if (this.parried) {
                     this.open(40);
                     return;
                  }
               }
               if (this.age >= 32) {
                  this.done(24);
               }
            }
         }
      }
   }

   // ---------------------------------------------------------------- the Portcullis

   /** A bull with a gatehouse for a chest. */
   public static final class Portcullis extends GateS8Folk {
      public static final int CHARGE = FIRST, DROP = FIRST + 1, HOOK = FIRST + 2;
      /** For its art: it runs. */
      public static final int RUNS = 0;
      private static final int WINDS = 30;
      private final Set<ServerPlayer> struck = new HashSet<>();
      private Vec3 way = Vec3.ZERO;

      public Portcullis(EntityType<? extends Portcullis> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "portcullis";
      }

      @Override
      protected int waking() {
         return 36;
      }

      @Override
      protected int dying() {
         return 44;
      }

      @Override
      protected void woken(ServerLevel level) {
         this.voice(SoundEvents.RAVAGER_ROAR, 1.6F, 0.6F);
         this.voice(SoundEvents.CHAIN_FALL, 2.0F, 0.6F);
      }

      @Override
      protected SoundEvent getHurtSound(DamageSource source) {
         return SoundEvents.RAVAGER_HURT;
      }

      @Override
      protected SoundEvent getDeathSound() {
         return SoundEvents.ANVIL_LAND;
      }

      @Override
      protected void always(ServerLevel level) {
         super.always(level);
         if (this.act() != CHARGE && this.flag(RUNS)) {
            this.flag(RUNS, false);
         }
         if (this.act() == REST && this.tickCount % 14 == 0 && this.getDeltaMovement().horizontalDistanceSqr() > 0.001) {
            this.voice(SoundEvents.RAVAGER_STEP, 1.0F, 0.7F);
         }
      }

      @Override
      protected void goes(ServerLevel level, ServerPlayer hunter, double distance) {
         boolean flat = Math.abs(hunter.getY() - this.getY()) < 2.4;
         if (this.gap <= 0 && flat && this.may()) {
            if (distance > 5 && distance < 15 && this.ready(CHARGE) && this.hasLineOfSight(hunter)) {
               this.again(CHARGE, 160);
               this.act(CHARGE);
               return;
            }
            if (distance < 5 && this.ready(DROP)) {
               this.again(DROP, 110);
               this.act(DROP);
               return;
            }
            if (distance < 4.4) {
               this.act(HOOK);
               return;
            }
         }
         this.stalk(hunter, 3.4, 1);
      }

      @Override
      protected void deed(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         switch (act) {
            case CHARGE -> {
               if (this.age == 1) {
                  this.struck.clear();
                  this.voice(SoundEvents.RAVAGER_ROAR, 1.4F, 0.8F);
               }
               if (this.age < 22 && hunter != null) {
                  this.face(hunter.getX(), hunter.getZ(), 9);
               }
               this.way = GateA3Creature.way(this.getYRot());
               if (this.age % 4 == 1 && this.age < WINDS) {
                  GateA3Creature.lane(level, this.position(), this.way.x, this.way.z, 14, 2.8, WARN);
               }
               if (this.age == 12 || this.age == 22) {
                  this.voice(SoundEvents.RAVAGER_STEP, 1.8F, 0.6F);
               }
               if (this.age >= WINDS && this.age < WINDS + 22) {
                  if (!this.firm(this.way, 2.6) || this.horizontalCollision && this.age > WINDS + 2) {
                     // it digs its feet in: never over an edge
                     this.setDeltaMovement(0, this.getDeltaMovement().y, 0);
                     this.voice(SoundEvents.ANVIL_LAND, 1.4F, 0.6F);
                     this.open(44);
                     return;
                  }
                  this.flag(RUNS, true);
                  this.setDeltaMovement(this.way.x * 0.66, this.getDeltaMovement().y, this.way.z * 0.66);
                  this.hasImpulse = true;
                  if (this.age % 5 == 0) {
                     this.voice(SoundEvents.RAVAGER_STEP, 2.0F, 0.7F);
                  }
                  for (ServerPlayer one : this.hunters(5)) {
                     double x = one.getX() - this.getX(), z = one.getZ() - this.getZ(), along = x * this.way.x + z * this.way.z, off = Math.abs(x * this.way.z - z * this.way.x);
                     if (!this.struck.contains(one) && along > -1 && along < 2.7 && off < 1.8 && Math.abs(one.getY() - this.getY()) < 2.6) {
                        this.struck.add(one);
                        if (Fight.hurt(one, this.damageSources().mobAttack(this), this.power(1.4F))) {
                           Fight.throwBack(one, this.getX(), this.getZ(), 5, 0.4);
                        }
                        if (this.parried) {
                           this.setDeltaMovement(this.way.x * -0.3, 0.2, this.way.z * -0.3);
                           this.open(60);
                           return;
                        }
                     }
                  }
               } else if (this.age >= WINDS + 22) {
                  this.setDeltaMovement(0, this.getDeltaMovement().y, 0);
                  this.open(30);
               }
            }
            case DROP -> {
               if (this.age < 18 && hunter != null) {
                  this.face(hunter.getX(), hunter.getZ(), 8);
               }
               Vec3 ahead = GateA3Creature.way(this.getYRot());
               if (this.age == 1) {
                  this.voice(SoundEvents.CHAIN_PLACE, 2.0F, 0.6F);
               }
               if (this.age % 4 == 1 && this.age < 26) {
                  GateA3Creature.ring(level, this.getX() + ahead.x * 2.6, this.getY() + 0.1, this.getZ() + ahead.z * 2.6, 2.6, WARN, 22);
               }
               if (this.age == 26) {
                  this.voice(SoundEvents.ANVIL_LAND, 2.0F, 0.5F);
                  this.voice(SoundEvents.CHAIN_FALL, 2.0F, 0.7F);
                  level.sendParticles(ParticleTypes.POOF, this.getX() + ahead.x * 2.6, this.getY() + 0.2, this.getZ() + ahead.z * 2.6, 16, 1.2, 0.1, 1.2, 0.05);
                  for (ServerPlayer one : this.hunters(7)) {
                     if (flat(this.getX() + ahead.x * 2.6, this.getZ() + ahead.z * 2.6, one) < 2.8 && Math.abs(one.getY() - this.getY()) < 2.4 && this.burnt(one, 1.5F)) {
                        Wounds.add(one, Wounds.Kind.BLEED, this, 1);
                        Fight.throwBack(one, this.getX(), this.getZ(), 3, 0.3);
                     }
                  }
                  this.open(44);
               }
            }
            default -> {
               if (this.age < 13 && hunter != null) {
                  this.face(hunter.getX(), hunter.getZ(), 12);
               }
               if (this.age % 4 == 1 && this.age < 15) {
                  bow(level, this, 4, 100, WARN);
               }
               if (this.age == 16) {
                  this.voice(SoundEvents.PLAYER_ATTACK_SWEEP, 1.8F, 0.6F);
                  this.blow(4.1, 100, 0.8F, 4, null);
                  if (this.parried) {
                     this.open(40);
                     return;
                  }
               }
               if (this.age >= 36) {
                  this.done(20);
               }
            }
         }
      }
   }

   // ---------------------------------------------------------------- the Knocker

   /** A door that walks and asks to be let in. It asks three times. */
   public static final class Knocker extends GateS8Folk {
      public static final int KNOCKS = FIRST, COMEIN = FIRST + 1, CLAP = FIRST + 2;
      private static final int[] AT = {18, 34, 58};

      public Knocker(EntityType<? extends Knocker> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "knocker";
      }

      @Override
      protected int waking() {
         return 40;
      }

      @Override
      protected int dying() {
         return 50;
      }

      @Override
      protected void woken(ServerLevel level) {
         this.voice(SoundEvents.BELL_BLOCK, 2.0F, 0.5F);
         this.again(COMEIN, 160);
      }

      @Override
      protected SoundEvent getDeathSound() {
         return SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR;
      }

      @Override
      protected void goes(ServerLevel level, ServerPlayer hunter, double distance) {
         boolean flat = Math.abs(hunter.getY() - this.getY()) < 2.4;
         GateStage gate = this.gate();
         if (this.gap <= 0 && gate != null && this.ready(COMEIN) && gate.awake() + 2 <= gate.most()) {
            this.again(COMEIN, 500);
            this.act(COMEIN);
            return;
         }
         if (this.gap <= 0 && flat && this.may()) {
            if (distance < 7 && this.ready(KNOCKS)) {
               this.again(KNOCKS, 150);
               this.act(KNOCKS);
               return;
            }
            if (distance < 4) {
               this.act(CLAP);
               return;
            }
         }
         this.stalk(hunter, 3, 1);
      }

      @Override
      protected void deed(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         switch (act) {
            case KNOCKS -> {
               if (this.age < 40 && hunter != null) {
                  this.face(hunter.getX(), hunter.getZ(), 5);
               }
               double r = this.age <= AT[0] ? 3 : this.age <= AT[1] ? 4 : 9;
               if (this.age % 4 == 1 && this.age < AT[2]) {
                  GateA3Creature.ring(level, this.getX(), this.getY() + 0.1, this.getZ(), r, WARN, (int)(10 + r * 6));
               }
               for (int i = 0; i < 3; i++) {
                  if (this.age == AT[i]) {
                     this.voice(SoundEvents.ZOMBIE_ATTACK_IRON_DOOR, 2.4F, i == 2 ? 0.45F : 0.7F);
                     this.voice(SoundEvents.BELL_BLOCK, 1.6F, i == 2 ? 0.5F : 0.8F);
                     level.sendParticles(ParticleTypes.POOF, this.getX(), this.getY() + 0.1, this.getZ(), 14 + i * 10, r * 0.4, 0.05, r * 0.4, 0.04);
                     for (ServerPlayer one : this.hunters(12)) {
                        double far = flat(this.getX(), this.getZ(), one);
                        // the first two are blows in the air round it; the third goes over the ground
                        if (i < 2 && far <= r + 0.3 && Math.abs(one.getY() - this.getY()) < 3 && this.burnt(one, i == 0 ? 0.5F : 0.6F)) {
                           Fight.throwBack(one, this.getX(), this.getZ(), 1.5, 0.2);
                        }
                     }
                  }
               }
               // the wave runs outwards for nine ticks: over it one can jump
               if (this.age > AT[2] && this.age <= AT[2] + 9) {
                  double front = this.age - AT[2];
                  GateA3Creature.ring(level, this.getX(), this.getY() + 0.3, this.getZ(), front, 0xFFFFFF, (int)(10 + front * 6));
                  for (ServerPlayer one : this.hunters(13)) {
                     double far = flat(this.getX(), this.getZ(), one);
                     if (Math.abs(far - front + 0.3) < 0.75 && one.getY() - this.getY() < 0.35 && one.getY() - this.getY() > -1.5 && this.burnt(one, 1.3F)) {
                        Fight.throwBack(one, this.getX(), this.getZ(), 5, 0.4);
                     }
                  }
               }
               if (this.age >= AT[2] + 12) {
                  this.open(44);
               }
            }
            case COMEIN -> {
               if (this.age == 1) {
                  this.voice(SoundEvents.WOODEN_DOOR_OPEN, 2.0F, 0.5F);
               }
               if (this.age == 20 && this.gate() != null) {
                  GateStage gate = this.gate();
                  Vec3 way = GateA3Creature.way(this.getYRot());
                  for (int d = -1; d <= 1; d += 2) {
                     double x = this.getX() + way.x * 1.6 + way.z * d * 0.8, z = this.getZ() + way.z * 1.6 - way.x * d * 0.8, y = GateA3Creature.ground(level, x, this.getY() + 0.6, z, 2);
                     if (Double.isNaN(y)) {
                        x = this.getX();
                        y = this.getY();
                        z = this.getZ();
                     }
                     Hasp one = gate.add(this.group(), GateS8.HASP.get(), gate.x(x), gate.y(y), gate.z(z), this.getYRot());
                     if (one != null) {
                        GateStage.worthless(one);
                        one.rouse();
                     }
                  }
               }
               if (this.age >= 44) {
                  this.done(24);
               }
            }
            default -> {
               if (this.age < 13 && hunter != null) {
                  this.face(hunter.getX(), hunter.getZ(), 10);
               }
               if (this.age % 4 == 1 && this.age < 15) {
                  bow(level, this, 3.6, 90, WARN);
               }
               if (this.age == 16) {
                  this.voice(SoundEvents.ANVIL_LAND, 1.4F, 0.9F);
                  this.blow(3.7, 90, 0.8F, 4, null);
                  if (this.parried) {
                     this.open(40);
                     return;
                  }
               }
               if (this.age >= 38) {
                  this.done(22);
               }
            }
         }
      }
   }
}
