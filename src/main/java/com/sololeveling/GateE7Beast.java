package com.sololeveling;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * What has been drawn on the Blank Page. Wet it is ink, and a blade goes through it. Dry it is a finished drawing, and
 * nothing cuts it: until it goes to a pool and drinks, is led through one, or has a blow parried.
 */
public abstract class GateE7Beast extends FloorMob {
   /** The flag of dry ink. */
   public static final int DRY = 0;
   public static final int DRINKS = FIRST + 9;
   /** Ticks it stays wet, fights on dry, and is wet again after a parry. */
   static final int WETS = 280, THIRST = 120, SMUDGED = 80;
   private boolean struck;
   private int side = this.getRandom().nextBoolean() ? 1 : -1, left, dryFor, clinked;
   protected final Set<UUID> hit = new HashSet<>();

   protected GateE7Beast(EntityType<? extends GateE7Beast> type, Level level) {
      super(type, level);
      this.left = this.lasts();
   }

   /** One tick of an attack of its own. */
   protected abstract void trick(ServerLevel level, int act);

   /** Ticks it stays wet after it has drunk. */
   protected int lasts() {
      return WETS;
   }

   // ---------------------------------------------------------------- wet and dry

   public final boolean dry() {
      return this.flag(DRY);
   }

   protected GateE7Ink ink() {
      return this.stage instanceof GateStage gate ? GateE7.ink(gate) : null;
   }

   /** Wet for this long from now. */
   protected void wet(int ticks) {
      if (this.dry()) {
         this.flag(DRY, false);
         this.sound(SoundEvents.SLIME_BLOCK_PLACE, 1.2F, 0.7F);
         GateE7Ink ink = this.ink();
         if (ink != null) {
            ink.splash(this.getX(), this.getY() + 0.8, this.getZ(), 16, 0.4);
         }
         this.left = ticks;
      }
      this.left = Math.max(this.left, ticks);
      this.dryFor = 0;
   }

   protected void dries() {
      this.left = 0;
      if (!this.dry()) {
         this.flag(DRY, true);
         this.dryFor = 0;
         this.sound(SoundEvents.CALCITE_PLACE, 1.2F, 1.3F);
      }
   }

   private boolean inPool() {
      return this.stage instanceof GateStage gate && this.onGround() && GateE7Place.pool(this.stage.x(this.getX()), this.stage.z(this.getZ()), gate.arrangement) > -0.2;
   }

   @Override
   protected void always(ServerLevel level) {
      super.always(level);
      if (this.asleep() || this.act() == WAKE || !this.isAlive()) {
         return;
      }
      if (this.inPool()) {
         this.wet(this.lasts());
      } else if (this.dry()) {
         this.dryFor++;
      } else if (--this.left <= 0 && this.act() == REST) {
         this.dries();
      }
      if (!this.dry() && this.tickCount % 12 == 0) {
         level.sendParticles(ParticleTypes.SQUID_INK, this.getX(), this.getY() + 0.5, this.getZ(), 1, 0.2, 0.1, 0.2, 0.0);
      }
   }

   @Override
   protected boolean untouched(DamageSource source) {
      if (super.untouched(source)) {
         return true;
      }
      if (!this.dry() || source.getEntity() == null) {
         return false;
      }
      GateE7Ink ink = this.ink();
      if (ink != null && this.tickCount - this.clinked > 4) {
         this.clinked = this.tickCount;
         ink.clink(this.getX(), this.getY() + this.getBbHeight() * 0.6, this.getZ());
      }
      return true;
   }

   /** Struck aside, a dry drawing smudges. */
   @Override
   protected void parried(ServerPlayer player) {
      if (this.dry()) {
         this.wet(SMUDGED);
      }
   }

   // ---------------------------------------------------------------- the company

   @Override
   public boolean hurt(DamageSource source, float amount) {
      if (!this.level().isClientSide && this.asleep()) {
         this.struck = true;
      }
      return super.hurt(source, amount);
   }

   /** Never more awake than the stage wants: the rest of a group that is struck sleep on until there is room. */
   @Override
   public void rouse() {
      if (this.struck || !(this.stage instanceof GateStage gate) || !this.asleep() || gate.awake() < gate.most()) {
         super.rouse();
      }
   }

   @Override
   protected void woken(ServerLevel level) {
      this.sound(SoundEvents.BOOK_PAGE_TURN, 1.6F, 0.8F);
      this.sound(this.dry() ? SoundEvents.CALCITE_BREAK : SoundEvents.SLIME_SQUISH, 1.0F, 0.8F);
   }

   /** Whether another may begin an attack: never more than two at a time. */
   protected boolean turn() {
      int busy = 0;
      for (GateE7Beast one : this.level().getEntitiesOfClass(GateE7Beast.class, this.getBoundingBox().inflate(24.0))) {
         if (one != this && one.isAlive() && one.act() >= FIRST && one.act() != DRINKS) {
            busy++;
         }
      }
      return busy < 2;
   }

   @Override
   protected final void fight(ServerLevel level, ServerPlayer hunter, double distance) {
      if (this.dry() && this.dryFor > THIRST && this.thirsty()) {
         return;
      }
      this.hunts(hunter, distance);
   }

   /** Awake and not thirsty. */
   protected abstract void hunts(ServerPlayer hunter, double distance);

   /** Goes to the nearest pool, and drinks. */
   private boolean thirsty() {
      GateE7Ink ink = this.ink();
      if (ink == null) {
         return false;
      }
      double[] p = ink.pool(this.stage.x(this.getX()), this.stage.z(this.getZ()));
      Vec3 at = this.stage.world(p[0], GateE7Place.feet(p[0], p[1]), p[1]);
      double far = Math.hypot(at.x - this.getX(), at.z - this.getZ());
      // one that cannot get there drinks what it stands on: it must never stay dry for good
      if (far < p[2] + 0.7 || this.dryFor > THIRST + 220) {
         this.getNavigation().stop();
         this.act(DRINKS);
      } else if (this.tickCount % 10 == 0 || this.getNavigation().isDone()) {
         this.getNavigation().moveTo(at.x, at.y, at.z, 1.35);
      }
      return true;
   }

   @Override
   protected final void attack(ServerLevel level, int act) {
      if (act != DRINKS) {
         this.trick(level, act);
         return;
      }
      if (this.age == 4 || this.age == 12) {
         this.sound(SoundEvents.GENERIC_DRINK, 1.2F, 0.7F);
      }
      if (this.age == 9) {
         this.wet(this.lasts());
      }
      if (this.age >= 30) {
         this.done(12);
      }
   }

   /** Walks round a hunter at this distance. */
   protected void circle(ServerPlayer hunter, double near, double speed) {
      if (this.tickCount % 8 == 0 || this.getNavigation().isDone()) {
         double a = Mth.atan2(this.getZ() - hunter.getZ(), this.getX() - hunter.getX());
         for (int tries = 0; tries < 2; tries++) {
            double x = hunter.getX() + Math.cos(a + this.side * 0.7) * near, z = hunter.getZ() + Math.sin(a + this.side * 0.7) * near;
            if (this.free(x, z) && this.getNavigation().moveTo(x, hunter.getY(), z, speed)) {
               break;
            }
            this.side = -this.side;
         }
      }
      this.getLookControl().setLookAt(hunter, 30.0F, 30.0F);
   }

   protected boolean free(double x, double z) {
      return !(this.stage instanceof GateStage gate) || GateE7Place.free(this.stage.x(x), this.stage.z(z), gate.arrangement);
   }

   /** The body itself strikes whoever it runs into, each once in an attack. */
   protected void ram(double reach, float power) {
      for (ServerPlayer player : this.hunters(reach + 3.0)) {
         if (!this.hit.contains(player.getUUID()) && flat(this.getX(), this.getZ(), player) <= reach && Math.abs(player.getY() - this.getY()) < 2.2) {
            this.hit.add(player.getUUID());
            if (Fight.hurt(player, this.damageSources().mobAttack(this), this.power(power))) {
               Fight.throwBack(player, this.getX(), this.getZ(), this.throwing(), 0.34);
            }
         }
      }
   }

   @Override
   protected int waking() {
      return 24;
   }

   @Override
   protected int dying() {
      return 26;
   }

   // ================================================================ the Scrawl

   /** A hound made of one hurried line. */
   public static final class Scrawl extends GateE7Beast {
      public static final int POUNCE = FIRST, SNAP = FIRST + 1;

      public Scrawl(EntityType<? extends Scrawl> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "scrawl";
      }

      @Override
      protected void hunts(ServerPlayer hunter, double distance) {
         if (this.gap <= 0 && this.turn()) {
            if (distance < 2.3) {
               this.act(SNAP);
               return;
            }
            if (distance < 6.4 && distance > 3.0 && this.hasLineOfSight(hunter)) {
               this.hit.clear();
               this.act(POUNCE);
               return;
            }
            this.stalk(hunter, 1.9, 1.15);
            return;
         }
         this.circle(hunter, 4.6, 1.05);
      }

      @Override
      protected void trick(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         if (act == SNAP) {
            if (this.age == 1) {
               this.sound(SoundEvents.WOLF_GROWL, 1.0F, 1.5F);
            }
            if (hunter != null && this.age < 9) {
               this.face(hunter.getX(), hunter.getZ(), 14.0F);
            }
            if (this.age == 10 || this.age == 17) {
               this.lunge(0.24, 0.0);
               this.swing(2.3, 90.0F, 0.5F);
               this.sound(SoundEvents.FOX_BITE, 1.2F, 0.8F);
            }
            if (this.age >= 30) {
               this.done(26);
            }
            return;
         }
         if (hunter != null && this.age < 11) {
            this.face(hunter.getX(), hunter.getZ(), 14.0F);
         }
         if (this.age == 1) {
            this.sound(SoundEvents.WOLF_GROWL, 1.2F, 1.2F);
         }
         if (this.age == 13) {
            double far = hunter == null ? 5.0 : flat(this.getX(), this.getZ(), hunter);
            this.lunge(Math.clamp(far * 0.15, 0.55, 0.95), 0.36);
            this.sound(SoundEvents.BOOK_PAGE_TURN, 1.2F, 1.5F);
         }
         if (this.age >= 14 && this.age <= 25) {
            this.ram(1.5, 0.9F);
         }
         if (this.age >= 40) {
            this.done(34);
         }
      }
   }

   // ================================================================ the Crosshatch

   /** A boar, drawn slowly and with care: it begins dry. */
   public static final class Crosshatch extends GateE7Beast {
      public static final int CHARGE = FIRST, HOOK = FIRST + 1;
      private double wayX, wayZ;

      public Crosshatch(EntityType<? extends Crosshatch> type, Level level) {
         super(type, level);
         if (!level.isClientSide) {
            this.flag(DRY, true);
         }
      }

      @Override
      public String shape() {
         return "crosshatch";
      }

      @Override
      protected boolean canReel() {
         return !(this.act() == CHARGE && this.age >= 20) && super.canReel();
      }

      @Override
      protected void hunts(ServerPlayer hunter, double distance) {
         if (this.gap <= 0 && this.turn()) {
            if (distance < 2.6) {
               this.act(HOOK);
               return;
            }
            if (distance > 3.6 && distance < 10.0 && this.hasLineOfSight(hunter)) {
               this.hit.clear();
               this.act(CHARGE);
               return;
            }
         }
         this.stalk(hunter, 2.2, 1.0);
      }

      @Override
      protected void trick(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         if (act == HOOK) {
            if (this.age == 1) {
               this.sound(SoundEvents.HOGLIN_ANGRY, 1.0F, 1.2F);
            }
            if (hunter != null && this.age < 11) {
               this.face(hunter.getX(), hunter.getZ(), 9.0F);
            }
            if (this.age == 14) {
               this.lunge(0.3, 0.0);
               this.swing(2.7, 110.0F, 0.9F);
               this.sound(SoundEvents.HOGLIN_ATTACK, 1.2F, 1.0F);
            }
            if (this.age >= 34) {
               this.done(28);
            }
            return;
         }
         if (this.age < 15 && hunter != null) {
            this.face(hunter.getX(), hunter.getZ(), 9.0F);
         }
         if (this.age == 1 || this.age == 8 || this.age == 15) {
            this.sound(SoundEvents.UI_CARTOGRAPHY_TABLE_TAKE_RESULT, 1.4F, 0.7F);
         }
         if (this.age <= 20) {
            Vec3 to = this.ahead(1.0).subtract(this.position());
            this.wayX = to.x;
            this.wayZ = to.z;
            if (this.age % 4 == 1) {
               DustParticleOptions red = new DustParticleOptions(Vec3.fromRGB24(GateE7.RED).toVector3f(), 1.5F);
               for (double d = 1.0; d < 11.0; d += 0.5) {
                  double x = this.getX() + to.x * d, z = this.getZ() + to.z * d, y = this.stage == null ? this.getY() : this.stage.middle.getY() + GateE7Place.feet(this.stage.x(x), this.stage.z(z));
                  level.sendParticles(red, x, y + 0.12, z, 1, 0.0, 0.0, 0.0, 0.0);
               }
            }
            return;
         }
         if (this.age <= 42) {
            if (this.age % 5 == 0) {
               this.sound(SoundEvents.HOGLIN_STEP, 1.6F, 0.8F);
            }
            this.setDeltaMovement(this.wayX * 0.52, this.getDeltaMovement().y, this.wayZ * 0.52);
            this.hasImpulse = true;
            this.ram(1.7, 1.3F);
            if (this.horizontalCollision && this.age > 24) {
               this.sound(SoundEvents.CALCITE_HIT, 1.6F, 0.6F);
               this.age = 43;
            }
         }
         if (this.age == 43) {
            this.setDeltaMovement(this.getDeltaMovement().multiply(0.3, 1.0, 0.3));
         }
         if (this.age >= 66) {
            this.done(44);
         }
      }
   }

   // ================================================================ the Nib

   /** A wading bird whose beak is the nib of a pen. What it shoots is itself. */
   public static final class Nib extends GateE7Beast {
      public static final int FLICK = FIRST, JAB = FIRST + 1;
      private int shots;

      public Nib(EntityType<? extends Nib> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "nib";
      }

      @Override
      protected int lasts() {
         return 700;
      }

      @Override
      protected void wet(int ticks) {
         super.wet(ticks);
         this.shots = 0;
      }

      @Override
      protected void hunts(ServerPlayer hunter, double distance) {
         if (this.gap <= 0 && this.turn()) {
            if (distance < 2.8) {
               this.act(JAB);
               return;
            }
            if (!this.dry() && distance < 14.0 && this.hasLineOfSight(hunter)) {
               this.act(FLICK);
               return;
            }
            if (this.dry()) {
               this.stalk(hunter, 2.4, 1.1);
               return;
            }
         }
         this.circle(hunter, 8.0, 1.1);
      }

      @Override
      protected void trick(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         if (hunter != null && this.age < (act == JAB ? 9 : 16)) {
            this.face(hunter.getX(), hunter.getZ(), 12.0F);
         }
         if (act == JAB) {
            if (this.age == 1) {
               this.sound(SoundEvents.PARROT_IMITATE_VEX, 0.8F, 0.7F);
            }
            if (this.age == 11) {
               this.lunge(0.3, 0.0);
               this.swing(2.9, 50.0F, 0.7F);
               this.sound(SoundEvents.TRIDENT_HIT, 0.8F, 1.7F);
            }
            if (this.age >= 28) {
               this.done(30);
            }
            return;
         }
         if (this.age == 1) {
            this.sound(SoundEvents.INK_SAC_USE, 1.2F, 1.4F);
         }
         if ((this.age == 16 || this.age == 21 || this.age == 26) && hunter != null && this.stage != null) {
            this.sound(SoundEvents.SLIME_JUMP_SMALL, 1.2F, 1.5F);
            double lead = (this.age - 16) * 0.5;
            double x = this.stage.x(hunter.getX() + hunter.getDeltaMovement().x * lead), z = this.stage.z(hunter.getZ() + hunter.getDeltaMovement().z * lead), y = GateE7Place.feet(x, z);
            Vec3 at = this.stage.world(x, y, z);
            this.mark(at.x, at.y, at.z, 0.9, 18, 0.6F, GateE7.RED, () -> this.sound(SoundEvents.SLIME_BLOCK_HIT, 1.2F, 1.0F));
            this.stage.prop("drop", x, y, z, 0, 18).passing(50);
         }
         if (this.age >= 40) {
            if (++this.shots >= 3) {
               this.dries();
            }
            this.done(44);
         }
      }
   }
}
