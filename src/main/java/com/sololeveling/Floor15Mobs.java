package com.sololeveling;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** The garrison of the Bleeding Pens: the young, the tapped and the beater (docs/floors/15-bleeding-pens.md, 6). */
public final class Floor15Mobs {
   public static final int NIP = 10, HOP = 11, CALL = 12, SNAP = 13, HOOK = 14, SKIM = 15, PLOUGH = 16, DOWNBEAT = 17, DROP = 18, GALE = 19, TEAR = 20, DAZED = 21, FALL = 22;
   /** Flags: furious; which side it strikes from (on: its left); its blow was turned aside; still on its line; guarding a young one. */
   public static final int FURY = 0, SIDE = 1, PARRIED = 2, TIED = 3, GUARD = 4;
   /** How far a line lets a drake go from its post. */
   static final double LINE = 14.0;

   private Floor15Mobs() {
   }

   /** What all of them share: they find their way round the mews, and go down gently. */
   abstract static class Drake extends FloorMob {
      private int fallen;
      private double lastX, lastZ;
      private int still, setBack;

      Drake(EntityType<? extends Drake> type, Level level) {
         super(type, level);
      }

      Floor15Fight fight() {
         return this.stage == null ? null : Floor15Fight.of(this.stage);
      }

      @Override
      public AABB getBoundingBoxForCulling() {
         return this.getBoundingBox().inflate(this.reach());
      }

      double reach() {
         return 5.0;
      }

      /** Which of the four ways round the arena a place lies on: 0 west, 1 the brood room, 2 east, 3 the south walk; -1 elsewhere. */
      private static int side(double x, double z) {
         return z <= -56.5 ? 1 : z >= 36.5 ? 3 : x < -44 ? 0 : x > 44 ? 2 : -1;
      }

      private static final double[][] CORNERS = {{-51, -62}, {51, -62}, {51, 42}, {-51, 42}};

      /** As {@link #stalk}, but round the corners of the mews, which are too far for the game's own way-finding. */
      void hunt(ServerPlayer hunter, double near, double speed) {
         if (this.stage == null) {
            this.stalk(hunter, near, speed);
            return;
         }
         double x = this.stage.x(this.getX()), z = this.stage.z(this.getZ()), hx = this.stage.x(hunter.getX()), hz = this.stage.z(hunter.getZ());
         int mine = side(x, z), theirs = side(hx, hz);
         if (mine < 0 || theirs < 0 || mine == theirs || Math.hypot(hx - x, hz - z) < 20) {
            this.stalk(hunter, near, speed);
         } else {
            // corner i lies between side i and side i + 1
            int turn = Math.floorMod(theirs - mine, 4), corner;
            if (turn == 2) {
               double[] on = CORNERS[mine], back = CORNERS[Math.floorMod(mine - 1, 4)], on2 = CORNERS[Math.floorMod(mine + 1, 4)], back2 = CORNERS[Math.floorMod(mine - 2, 4)];
               double a = Math.hypot(on[0] - x, on[1] - z) + Math.hypot(on2[0] - hx, on2[1] - hz), b = Math.hypot(back[0] - x, back[1] - z) + Math.hypot(back2[0] - hx, back2[1] - hz);
               corner = a <= b ? mine : Math.floorMod(mine - 1, 4);
            } else {
               corner = turn == 1 ? mine : Math.floorMod(mine - 1, 4);
            }
            double[] c = CORNERS[corner];
            if (this.tickCount % 10 == 0 || this.getNavigation().isDone()) {
               Vec3 to = this.stage.world(c[0], 0, c[1]);
               if (Math.hypot(c[0] - x, c[1] - z) < 4) {
                  // round it, into the way they are on
                  double[] far = CORNERS[turn == 1 || turn == 2 && corner == mine ? Math.floorMod(corner + 1, 4) : Math.floorMod(corner - 1, 4)];
                  to = this.stage.world(c[0] + Math.clamp(far[0] - c[0], -14, 14), 0, c[1] + Math.clamp(far[1] - c[1], -14, 14));
               }
               this.getNavigation().moveTo(to.x, to.y, to.z, speed);
            }
         }
         this.unstick(hunter, near, new double[] {x, z});
      }

      /** What gets nowhere for six seconds is set down where it can go on. */
      private void unstick(ServerPlayer hunter, double near, double[] at) {
         if (Math.hypot(at[0] - this.lastX, at[1] - this.lastZ) > 0.8 || this.distanceTo(hunter) < near + 3.0) {
            this.lastX = at[0];
            this.lastZ = at[1];
            this.still = 0;
         } else if (++this.still > 120) {
            this.still = 0;
            Vec3 to = null;
            if (this.setBack++ % 2 == 0) {
               for (int i = 0; i < 16 && to == null; i++) {
                  double a = Math.PI * i / 8, r = i < 8 ? 7 : 4;
                  Vec3 p = new Vec3(hunter.getX() + Math.cos(a) * r, this.stage.middle.getY(), hunter.getZ() + Math.sin(a) * r);
                  int part = Floor15Hall.area((int)Math.round(this.stage.x(p.x)), 0, (int)Math.round(this.stage.z(p.z)));
                  if (part != 0 && this.level().noCollision(this, this.getDimensions(this.getPose()).makeBoundingBox(p))) {
                     to = p;
                  }
               }
            }
            if (to == null) {
               to = this.start();
            }
            ((ServerLevel)this.level()).sendParticles(ParticleTypes.POOF, this.getX(), this.getY() + 1, this.getZ(), 20, 0.8, 0.8, 0.8, 0.02);
            this.moveTo(to.x, to.y, to.z, this.getYRot(), 0);
            this.getNavigation().stop();
            ((ServerLevel)this.level()).sendParticles(ParticleTypes.POOF, to.x, to.y + 1, to.z, 20, 0.8, 0.8, 0.8, 0.02);
         }
      }

      private Vec3 start;

      Vec3 start() {
         return this.start == null ? this.position() : this.start;
      }

      @Override
      protected void always(ServerLevel level) {
         if (this.start == null) {
            this.start = this.position();
         }
         super.always(level);
      }

      /** Everyone in a part of a ring about it, turned from where it looks: blows that a weapon can turn aside, or not. */
      int sweep(float turned, double reach, float arc, float power, boolean parry) {
         int hit = 0;
         for (ServerPlayer player : this.hunters(reach + 4.0)) {
            float to = (float)Math.toDegrees(Mth.atan2(player.getZ() - this.getZ(), player.getX() - this.getX())) - 90.0F;
            if (flat(this.getX(), this.getZ(), player) > reach + 0.4 || Math.abs(player.getY() - this.getY()) > 4.0 || Math.abs(Mth.wrapDegrees(to - this.getYRot() - turned)) > arc / 2.0F || !this.sees(player)) {
               continue;
            }
            if (parry ? player.hurt(this.damageSources().mobAttack(this), this.power(power)) : this.burnt(player, power)) {
               player.knockback(0.6, this.getX() - player.getX(), this.getZ() - player.getZ());
               hit++;
            }
         }
         return hit;
      }

      /** Nothing solid stands between: a pillar, a partition, a drum. */
      boolean sees(ServerPlayer player) {
         return this.level().clip(new ClipContext(this.position().add(0, 1.4, 0), player.position().add(0, 1.0, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this)).getType() == HitResult.Type.MISS;
      }

      // ------------------------------------------------------------- going down

      @Override
      public void die(DamageSource source) {
         super.die(source);
         if (!this.level().isClientSide && this.isDeadOrDying()) {
            this.act(FALL);
            this.getNavigation().stop();
            this.clearFloor();
            this.down();
         }
      }

      /** It has just been beaten. */
      void down() {
      }

      /** It is gone: what is left where it lay. */
      void gone() {
      }

      @Override
      protected void tickDeath() {
         // no red flush and no shards: they lie down
         if (this.level().isClientSide) {
            return;
         }
         if (++this.fallen >= this.dying()) {
            this.gone();
            this.remove(RemovalReason.KILLED);
         }
      }
   }

   // ---------------------------------------------------------------- the young

   public static final class Eyas extends Drake {
      /** The number on its tag, 7 to 10: an empty cradle has the same. */
      int number = 7;
      private int callAgain, hopAgain;
      private boolean struck;

      public Eyas(EntityType<? extends Eyas> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "eyas";
      }

      /** Its number is its form: the art shows it. */
      void number(int n) {
         this.number = n;
         this.form(n);
      }

      @Override
      protected int waking() {
         return 16;
      }

      @Override
      protected int dying() {
         return 30;
      }

      @Override
      protected void woken(ServerLevel level) {
         this.sound(SoundEvents.FOX_SNIFF, 1.0F, 1.3F);
      }

      @Override
      public boolean hurt(DamageSource source, float amount) {
         boolean hurt = super.hurt(source, amount);
         if (hurt && !this.level().isClientSide) {
            this.sound(SoundEvents.PARROT_AMBIENT, 1.0F, 0.7F);
            Floor15Fight fight = this.fight();
            if (!this.struck && fight != null) {
               this.struck = true;
               fight.youngStruck();
            }
            if (this.act() == CALL && this.isAlive()) {
               this.done(20);
            }
         }
         return hurt;
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         this.callAgain--;
         this.hopAgain--;
         if (this.callAgain <= 0 && this.getHealth() < this.getMaxHealth() * 0.5F && this.guard() != null) {
            this.callAgain = 200;
            this.act(CALL);
            return;
         }
         if (this.gap > 12 && distance < 4.5) {
            // in and out
            if (this.tickCount % 6 == 0 || this.getNavigation().isDone()) {
               double a = Mth.atan2(this.getZ() - hunter.getZ(), this.getX() - hunter.getX()) + (this.getId() % 2 == 0 ? 0.6 : -0.6);
               this.getNavigation().moveTo(hunter.getX() + Math.cos(a) * 6, this.getY(), hunter.getZ() + Math.sin(a) * 6, 1.1);
            }
            return;
         }
         this.hunt(hunter, 1.7, 1.0);
         if (this.gap <= 0 && Math.abs(hunter.getY() - this.getY()) < 2.0) {
            if (distance < 2.2) {
               this.act(NIP);
            } else if (this.hopAgain <= 0 && distance > 2.8 && distance < 5.0 && this.off(hunter) < 25 && this.sees(hunter)) {
               this.hopAgain = 90;
               this.act(HOP);
            }
         }
      }

      private Grown guard() {
         if (this.stage == null) {
            return null;
         }
         Grown best = null;
         for (int g = 1; g <= 4; g++) {
            for (FloorMob mob : this.stage.group(g)) {
               if (mob instanceof Grown one && one.distanceTo(this) < 16 && !one.flag(TIED) && (best == null || one.distanceTo(this) < best.distanceTo(this))) {
                  best = one;
               } else if (mob instanceof Grown one && one.distanceTo(this) < 12 && best == null) {
                  best = one;
               }
            }
         }
         return best;
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         switch (act) {
            case NIP -> {
               if (this.age == 1) {
                  this.sound(SoundEvents.FOX_AGGRO, 0.8F, 1.5F);
               }
               if (this.age < 9 && hunter != null) {
                  this.face(hunter.getX(), hunter.getZ(), 12);
               }
               if (this.age == 12) {
                  this.lunge(0.3, 0.05);
                  this.swing(2.2, 70, 0.6F);
                  this.sound(SoundEvents.FOX_BITE, 1.0F, 1.2F);
               }
               if (this.age >= 24) {
                  this.done(34);
               }
            }
            case HOP -> {
               if (this.age == 1) {
                  this.sound(SoundEvents.WOOL_BREAK, 1.0F, 0.6F);
               }
               if (this.age < 8 && hunter != null) {
                  this.face(hunter.getX(), hunter.getZ(), 14);
               }
               if (this.age == 18) {
                  this.sound(SoundEvents.FOX_AGGRO, 1.0F, 1.2F);
                  this.lunge(0.56, 0.36);
               }
               if (this.age == 26) {
                  this.setDeltaMovement(this.getDeltaMovement().multiply(0.2, 1, 0.2));
                  this.sweep(0, 1.6, 360, 0.9F, true);
                  level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.PACKED_MUD.defaultBlockState()), this.getX(), this.getY() + 0.1, this.getZ(), 14, 0.6, 0.1, 0.6, 0.05);
               }
               if (this.age >= 56) {
                  this.done(20);
               }
            }
            case FALL -> {
               if (this.age >= 90) {
                  this.done(20);
               }
            }
            case CALL -> {
               if (this.age % 7 == 1) {
                  this.sound(SoundEvents.PARROT_AMBIENT, 1.4F, 0.6F + this.age * 0.012F);
               }
               if (this.age == 24) {
                  Grown guard = this.guard();
                  if (guard != null) {
                     guard.guard(this);
                  }
               }
               if (this.age >= 30) {
                  this.done(20);
               }
            }
            default -> this.done(20);
         }
      }

      @Override
      void down() {
         this.sound(SoundEvents.FOX_SLEEP, 1.2F, 1.2F);
      }

      @Override
      void gone() {
         if (this.stage != null) {
            FloorProp asleep = this.stage.prop("eyas", this.stage.x(this.getX()), this.stage.y(this.getY()), this.stage.z(this.getZ()), this.yBodyRot, this.number);
            Floor15Fight fight = this.fight();
            if (fight != null) {
               fight.young.add(asleep);
            }
         }
      }
   }

   // ---------------------------------------------------------------- the grown: each on its line

   /** A grown drake: bled through a line from its collar to a post. */
   abstract static class Grown extends Drake {
      private Vec3 post;
      private FloorProp tap;
      private boolean loosed;
      private int guarding;
      private Eyas ward;

      Grown(EntityType<? extends Grown> type, Level level) {
         super(type, level);
      }

      /** Ties it to a post, whose thing draws the line. */
      void tie(FloorProp tap) {
         this.tap = tap;
         this.post = tap.position();
         this.flag(TIED, true);
         tap.state(this.getId() * 4);
      }

      boolean tied() {
         return this.flag(TIED);
      }

      /** Its tap was shut: the line falls off by itself, and it does not know what to do. */
      void shut() {
         if (!this.tied() || !this.isAlive()) {
            return;
         }
         this.loosed = true;
         this.untie(1);
         if (!this.asleep()) {
            this.act(DAZED);
         }
      }

      /** Comes loose by itself: it has to come to the hunters. */
      void tearLoose() {
         if (this.tied() && this.isAlive()) {
            if (this.asleep()) {
               this.rouse();
            }
            this.wantsLoose = true;
         }
      }

      private boolean wantsLoose;

      private void untie(int how) {
         this.flag(TIED, false);
         if (this.tap != null) {
            this.tap.state(this.getId() * 4 + how);
         }
      }

      void guard(Eyas ward) {
         if (this.asleep()) {
            this.rouse();
         }
         this.ward = ward;
         this.guarding = 80;
         this.flag(GUARD, true);
      }

      @Override
      protected float power(float share) {
         return super.power(share) * (this.flag(FURY) ? 1.25F : 1.0F);
      }

      @Override
      protected void done(int gap) {
         super.done(this.flag(FURY) ? gap * 3 / 4 : gap);
      }

      @Override
      protected boolean canReel() {
         return super.canReel() && this.act() != TEAR;
      }

      @Override
      public boolean hurt(DamageSource source, float amount) {
         return super.hurt(source, this.flag(GUARD) ? amount * 0.75F : amount);
      }

      @Override
      protected void always(ServerLevel level) {
         super.always(level);
         if (this.guarding > 0 && --this.guarding == 0) {
            this.flag(GUARD, false);
            this.ward = null;
         }
         if (this.tied()) {
            double dx = this.getX() - this.post.x, dz = this.getZ() - this.post.z, far = Math.hypot(dx, dz);
            if (far > LINE) {
               // the line holds it
               double by = Math.min(0.6, far - LINE);
               this.move(net.minecraft.world.entity.MoverType.SELF, new Vec3(-dx / far * by, 0, -dz / far * by));
               this.setDeltaMovement(this.getDeltaMovement().multiply(0.2, 1, 0.2));
            }
            int act = this.act();
            if ((this.wantsLoose || this.getHealth() <= this.getMaxHealth() * 0.5F) && act != SLEEP && act != WAKE && act != TEAR && act != REEL && this.isAlive()) {
               this.wantsLoose = false;
               this.act(TEAR);
            }
            if (this.tickCount % 40 == 0) {
               this.level().playSound(null, this.post.x, this.post.y + 1, this.post.z, SoundEvents.GLASS_STEP, net.minecraft.sounds.SoundSource.HOSTILE, 0.5F, 1.7F);
            }
         }
      }

      /** One tick of what all grown ones do; true if it was that. */
      boolean common(ServerLevel level, int act) {
         if (act == TEAR) {
            if (this.age == 1) {
               this.sound(SoundEvents.CHAIN_PLACE, 1.4F, 0.6F);
            }
            if (this.age == 12) {
               if (this.tied()) {
                  this.untie(2);
                  this.sound(SoundEvents.GLASS_BREAK, 1.6F, 0.7F);
                  Fx.shards(level, this.getX(), this.getY() + this.getBbHeight() * 0.8, this.getZ(), 26, 0.7, 0.4, 0xA764FF);
               }
               this.flag(FURY, true);
               this.sound(SoundEvents.PHANTOM_HURT, 1.6F, 0.5F);
            }
            if (this.age >= 22) {
               this.done(10);
            }
            return true;
         }
         if (act == DAZED) {
            if (this.age == 1) {
               this.sound(SoundEvents.SNIFFER_IDLE, 1.3F, 1.1F);
            }
            if (this.age >= 60) {
               this.done(12);
            }
            return true;
         }
         if (act == FALL) {
            // only for a picture
            if (this.age >= 60) {
               this.done(12);
            }
            return true;
         }
         return false;
      }

      /** Walks: before the young one that called, round the end of its line, or to the hunter. */
      void roam(ServerPlayer hunter, double near, double speed) {
         if (this.guarding > 0 && this.ward != null && this.ward.isAlive()) {
            Vec3 to = this.ward.position().add(hunter.position().subtract(this.ward.position()).normalize().scale(2.4));
            if (this.distanceToSqr(to) > 4 && this.tickCount % 6 == 0) {
               this.getNavigation().moveTo(to.x, this.getY(), to.z, speed * 1.25);
               return;
            }
         }
         if (!this.tied()) {
            this.hunt(hunter, near, speed);
            return;
         }
         if (flat(this.post.x, this.post.z, hunter) < LINE + near) {
            this.stalk(hunter, near, speed);
         } else if (this.tickCount % 10 == 0) {
            // back and forth at the end of the line, looking at who stands outside it
            double a = Mth.atan2(hunter.getZ() - this.post.z, hunter.getX() - this.post.x) + 0.7 * Mth.sin(this.tickCount * 0.02F);
            this.getNavigation().moveTo(this.post.x + Math.cos(a) * 11, this.post.y, this.post.z + Math.sin(a) * 11, speed);
         }
      }

      @Override
      void down() {
         if (this.tied()) {
            this.untie(1);
         }
      }

      @Override
      protected int dying() {
         return 34;
      }
   }

   public static final class Tapped extends Grown {
      private final Set<UUID> cut = new HashSet<>();
      private int skimAgain;

      public Tapped(EntityType<? extends Tapped> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "tapped";
      }

      @Override
      double reach() {
         return 15.0;
      }

      @Override
      protected void woken(ServerLevel level) {
         this.sound(SoundEvents.PHANTOM_FLAP, 1.2F, 0.7F);
         this.sound(SoundEvents.WARDEN_TENDRIL_CLICKS, 1.0F, 0.7F);
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         this.skimAgain--;
         this.roam(hunter, 2.9, 1.0);
         if (this.tickCount % 9 == 0 && this.getDeltaMovement().horizontalDistanceSqr() > 0.004) {
            this.sound(SoundEvents.GLASS_STEP, 0.4F, 1.6F);
         }
         if (this.gap > 0 || Math.abs(hunter.getY() - this.getY()) > 3.0) {
            return;
         }
         if (distance < 3.8 && this.off(hunter) < 50) {
            boolean hook = this.random.nextInt(5) < 2;
            if (hook) {
               this.flag(SIDE, this.random.nextBoolean());
            }
            this.act(hook ? HOOK : SNAP);
         } else if (!this.tied() && this.skimAgain <= 0 && distance > 5 && distance < 12.5 && this.off(hunter) < 14 && this.sees(hunter)) {
            this.skimAgain = 130;
            this.act(SKIM);
         }
      }

      @Override
      protected void act(int act) {
         if (act == SNAP) {
            this.flag(PARRIED, false);
         }
         super.act(act);
      }

      @Override
      protected void parried(ServerPlayer player) {
         if (this.act() == SNAP) {
            this.flag(PARRIED, true);
            this.sound(SoundEvents.PHANTOM_HURT, 1.0F, 0.8F);
         } else if (this.act() == SKIM) {
            this.act(PLOUGH);
         }
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         if (this.common(level, act)) {
            return;
         }
         ServerPlayer hunter = this.nearest();
         switch (act) {
            case SNAP -> {
               if (this.age == 1) {
                  this.sound(SoundEvents.WARDEN_TENDRIL_CLICKS, 1.0F, 1.2F);
               }
               if (this.age < 10 && hunter != null) {
                  this.face(hunter.getX(), hunter.getZ(), 10);
               }
               if (this.age == 14) {
                  this.sound(SoundEvents.PHANTOM_BITE, 1.3F, 0.8F);
                  this.swing(3.6, 50, 1.0F);
               }
               if (this.age >= (this.flag(PARRIED) ? 52 : 28)) {
                  this.done(40);
               }
            }
            case HOOK -> {
               if (this.age == 1) {
                  this.sound(SoundEvents.PHANTOM_FLAP, 1.0F, 0.6F);
               }
               if (this.age < 12 && hunter != null) {
                  this.face(hunter.getX(), hunter.getZ(), 8);
               }
               if (this.age == 18) {
                  this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.2F, 0.6F);
                  this.swing(4.2, 140, 1.3F);
                  Vec3 at = this.ahead(2.4);
                  level.sendParticles(ParticleTypes.SWEEP_ATTACK, at.x, at.y + 1.1, at.z, 2, 0.6, 0.2, 0.6, 0);
               }
               if (this.age >= 34) {
                  this.done(70);
               }
            }
            case SKIM -> {
               if (this.age == 1) {
                  this.cut.clear();
                  this.sound(SoundEvents.PHANTOM_FLAP, 1.5F, 0.5F);
               }
               if (this.age < 8 && hunter != null) {
                  this.face(hunter.getX(), hunter.getZ(), 8);
               }
               if (this.age < 22 && this.age % 3 == 0) {
                  Vec3 at = this.ahead(-2.0);
                  level.sendParticles(ParticleTypes.CLOUD, at.x, at.y + 0.2, at.z, 3, 0.7, 0.05, 0.7, 0.02);
               }
               if (this.age == 22) {
                  this.sound(SoundEvents.PHANTOM_SWOOP, 1.5F, 0.8F);
               }
               if (this.age >= 22 && this.age < 34) {
                  Vec3 to = this.ahead(1.0).subtract(this.position());
                  this.setDeltaMovement(to.x * 1.08, this.getDeltaMovement().y, to.z * 1.08);
                  this.hasImpulse = true;
                  for (ServerPlayer player : this.hunters(5)) {
                     double up = player.getY() - this.getY();
                     if (up < 1.8 && up > -1.5 && flat(this.getX(), this.getZ(), player) < 1.8 && this.cut.add(player.getUUID())) {
                        player.hurt(this.damageSources().mobAttack(this), this.power(1.6F));
                        if (this.act() != SKIM) {
                           return;
                        }
                     }
                  }
                  if (this.horizontalCollision && this.age > 24) {
                     this.setDeltaMovement(Vec3.ZERO);
                     this.age = 34;
                  }
               }
               if (this.age == 34) {
                  this.setDeltaMovement(this.getDeltaMovement().multiply(0.15, 1, 0.15));
               }
               if (this.age >= 46) {
                  this.done(30);
               }
            }
            case PLOUGH -> {
               if (this.age == 1) {
                  this.sound(SoundEvents.PHANTOM_HURT, 1.3F, 0.6F);
                  this.setDeltaMovement(this.getDeltaMovement().multiply(0.4, 1, 0.4));
                  level.sendParticles(ParticleTypes.CLOUD, this.getX(), this.getY() + 0.2, this.getZ(), 16, 0.9, 0.1, 0.9, 0.04);
               }
               if (this.age >= 42) {
                  this.done(30);
               }
            }
            default -> this.done(20);
         }
      }

      @Override
      void down() {
         super.down();
         this.sound(SoundEvents.PHANTOM_DEATH, 1.0F, 0.6F);
      }
   }

   public static final class Beater extends Grown {
      private int dropAgain, galeAgain;
      private final Set<UUID> thrown = new HashSet<>();

      public Beater(EntityType<? extends Beater> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "beater";
      }

      @Override
      double reach() {
         return 16.0;
      }

      @Override
      protected int waking() {
         return 34;
      }

      @Override
      protected void woken(ServerLevel level) {
         this.sound(SoundEvents.CHAIN_PLACE, 1.6F, 0.5F);
         this.sound(SoundEvents.CAMEL_AMBIENT, 1.4F, 0.5F);
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         this.dropAgain--;
         this.galeAgain--;
         this.roam(hunter, 3.8, 1.0);
         if (this.tickCount % 26 == 0) {
            this.sound(SoundEvents.WOOL_BREAK, 0.8F, 0.5F);
         }
         if (this.gap > 0 || Math.abs(hunter.getY() - this.getY()) > 3.5) {
            return;
         }
         if (this.tied() && this.dropAgain <= 0 && distance < 5.5) {
            this.dropAgain = 150;
            this.act(DROP);
         } else if (!this.tied() && this.galeAgain <= 0 && distance > 3.5 && distance < 13 && this.off(hunter) < 25 && this.sees(hunter)) {
            this.galeAgain = 150;
            this.act(GALE);
         } else if (distance < 6.4) {
            float to = (float)Math.toDegrees(Mth.atan2(hunter.getZ() - this.getZ(), hunter.getX() - this.getX())) - 90.0F;
            // its left lies at a smaller yaw
            this.flag(SIDE, Mth.wrapDegrees(to - this.getYRot()) < 0);
            this.act(DOWNBEAT);
         }
      }

      @Override
      public boolean hurt(DamageSource source, float amount) {
         return super.hurt(source, this.act() == DROP && this.age > 30 ? amount * 1.5F : amount);
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         if (this.common(level, act)) {
            return;
         }
         ServerPlayer hunter = this.nearest();
         switch (act) {
            case DOWNBEAT -> {
               if (this.age == 1) {
                  this.sound(SoundEvents.WOOL_BREAK, 1.6F, 0.4F);
               }
               if (this.age == 24) {
                  this.sweep(this.flag(SIDE) ? -90 : 90, 7, 180, 1.9F, true);
                  this.sound(SoundEvents.ENDER_DRAGON_FLAP, 1.4F, 0.8F);
                  double a = Math.toRadians(this.getYRot() + (this.flag(SIDE) ? -90 : 90));
                  level.sendParticles(ParticleTypes.CLOUD, this.getX() - Math.sin(a) * 4, this.getY() + 0.2, this.getZ() + Math.cos(a) * 4, 30, 2, 0.1, 2, 0.08);
               }
               if (this.age >= 42) {
                  this.done(60);
               }
            }
            case DROP -> {
               if (this.age == 1) {
                  this.sound(SoundEvents.CHAIN_PLACE, 1.6F, 0.7F);
               }
               if (this.age == 12) {
                  this.sound(SoundEvents.ENDER_DRAGON_FLAP, 1.4F, 0.7F);
                  this.setDeltaMovement(0, 0.72, 0);
                  this.hasImpulse = true;
               }
               if (this.age == 22) {
                  this.sound(SoundEvents.CHAIN_BREAK, 1.8F, 0.6F);
               }
               if (this.age == 30) {
                  this.sweep(0, 4.5, 360, 2.6F, false);
                  this.sound(SoundEvents.MACE_SMASH_GROUND_HEAVY, 1.3F, 0.7F);
                  level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.PACKED_MUD.defaultBlockState()), this.getX(), this.getY() + 0.1, this.getZ(), 60, 2.2, 0.1, 2.2, 0.1);
               }
               if (this.age >= 82) {
                  this.done(34);
               }
            }
            case GALE -> {
               if (this.age == 1) {
                  this.thrown.clear();
                  this.sound(SoundEvents.BREEZE_INHALE, 1.5F, 0.6F);
               }
               if (this.age < 20 && hunter != null) {
                  this.face(hunter.getX(), hunter.getZ(), 4);
               }
               if (this.age < 28 && this.age % 3 == 0) {
                  gather(level, this, 9, 70);
               }
               if (this.age >= 28 && this.age < 68) {
                  if (this.age % 7 == 0) {
                     this.sound(SoundEvents.ENDER_DRAGON_FLAP, 1.3F, 0.9F);
                  }
                  for (ServerPlayer player : this.hunters(16)) {
                     if (flat(this.getX(), this.getZ(), player) < 14 && flat(this.getX(), this.getZ(), player) > 2.6 && this.off(player) < 35 && this.sees(player)) {
                        blow(this, player, 0.25, 0.5F, this.thrown);
                     }
                  }
                  gust(level, this, 13, 70);
               }
               if (this.age >= 110) {
                  this.done(24);
               }
            }
            default -> this.done(20);
         }
      }

      @Override
      void down() {
         super.down();
         this.sound(SoundEvents.CAMEL_DEATH, 1.3F, 0.5F);
      }

      @Override
      protected int dying() {
         return 40;
      }
   }

   // ---------------------------------------------------------------- wind, for the beater and for her

   /** Straw and dust run toward it: the sign of a gale. */
   static void gather(ServerLevel level, FloorMob from, double reach, float arc) {
      for (int i = 0; i < 5; i++) {
         double a = Math.toRadians(from.getYRot() + (from.getRandom().nextFloat() - 0.5F) * arc), r = 4 + from.getRandom().nextDouble() * reach;
         double x = from.getX() - Math.sin(a) * r, z = from.getZ() + Math.cos(a) * r;
         level.sendParticles(ParticleTypes.CLOUD, x, from.getY() + 0.25, z, 0, from.getX() - x, 0.2, from.getZ() - z, 0.05);
      }
   }

   static void gust(ServerLevel level, FloorMob from, double reach, float arc) {
      for (int i = 0; i < 3; i++) {
         double a = Math.toRadians(from.getYRot() + (from.getRandom().nextFloat() - 0.5F) * arc), r = 2 + from.getRandom().nextDouble() * reach * 0.5;
         level.sendParticles(ParticleTypes.CLOUD, from.getX() - Math.sin(a) * r, from.getY() + 0.4 + from.getRandom().nextDouble() * 1.4, from.getZ() + Math.cos(a) * r, 0, -Math.sin(a), 0.03, Math.cos(a), 0.9);
      }
   }

   /** Pushes one hunter away; thrown against something solid it hurts, once. */
   static void blow(FloorMob from, ServerPlayer player, double strength, float power, Set<UUID> thrown) {
      Vec3 away = player.position().subtract(from.position()).multiply(1, 0, 1).normalize();
      Vec3 now = player.getDeltaMovement();
      double along = now.dot(away);
      player.setDeltaMovement(now.add(away.scale(Math.max(0, strength - along))));
      player.hurtMarked = true;
      if (!from.level().noCollision(player, player.getBoundingBox().move(away.scale(0.4)).inflate(-0.05, -0.3, -0.05)) && thrown.add(player.getUUID())) {
         from.burnt(player, power);
      }
   }
}
