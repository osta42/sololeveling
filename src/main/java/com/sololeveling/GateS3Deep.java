package com.sololeveling;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** The six creatures of the Parted Sea (docs/gates/s3-parted-sea.md, section 7). */
public final class GateS3Deep {
   private static final int ORANGE = GateS3Run.ORANGE;

   private GateS3Deep() {
   }

   // ---------------------------------------------------------------- what they share

   public abstract static class Sea extends FloorMob {
      /** Which wall it is in: -1 west, 1 east. */
      int side = 1;
      /** Struck while open: so much harder. */
      protected float open = 1.0F;
      protected boolean foiled;
      private final Set<UUID> struck = new HashSet<>();
      private int sunk;

      protected Sea(EntityType<? extends Sea> type, Level level, BossEvent.BossBarColor bar) {
         super(type, level, bar);
      }

      /** Without its gate (put up for a picture, or by a command) it only stands as it was told to. */
      @Override
      protected void customServerAiStep() {
         if (this.stage != null) {
            super.customServerAiStep();
         }
      }

      protected GateS3Run run() {
         return GateS3Run.of(this.stage);
      }

      protected double lx() {
         return this.stage.x(this.getX());
      }

      protected double ly() {
         return this.stage.y(this.getY());
      }

      protected double lz() {
         return this.stage.z(this.getZ());
      }

      protected void put(double x, double y, double z) {
         Vec3 at = this.stage.world(x, y, z);
         this.setDeltaMovement(Vec3.ZERO);
         this.fallDistance = 0.0F;
         this.setPos(at.x, at.y, at.z);
      }

      protected double bed(double x, double z) {
         return Math.max(this.run().ground(x, z), Math.round(GateS3Sea.bed(z)));
      }

      /** Lives in water: no weight, nothing in its way, until something breaks its move. */
      protected void swim(boolean on) {
         this.setNoGravity(on);
         this.noPhysics = on;
      }

      /** Whether it swims in what it is doing now. */
      protected boolean swims() {
         return false;
      }

      /** How deep in the wall it is, over 0 behind the skin. */
      protected double depth() {
         double x = this.lx(), z = this.lz(), y = this.ly();
         return this.stage == null ? 0 : Math.max(this.run().skin(-1, z, y) - x, x - this.run().skin(1, z, y));
      }

      @Override
      protected void always(ServerLevel level) {
         super.always(level);
         if (this.stage == null) {
            return;
         }
         this.swim(this.asleep() ? this.sleepsInWater() : this.act() != REEL && this.swims());
         this.sunk = !this.asleep() && this.depth() > 0.9 && this.nearestWithin(20) ? this.sunk + 1 : Math.max(0, this.sunk - 2);
      }

      protected boolean sleepsInWater() {
         return this.swims();
      }

      private boolean nearestWithin(double far) {
         ServerPlayer hunter = this.closest();
         return hunter != null && hunter.distanceToSqr(this) < far * far;
      }

      @Override
      protected boolean untouched(DamageSource source) {
         return super.untouched(source) || this.stage != null && !this.asleep() && this.depth() > 0.9 && this.sunk < 100;
      }

      @Override
      public boolean hurt(DamageSource source, float amount) {
         return super.hurt(source, source.getEntity() == null ? amount : amount * this.open);
      }

      @Override
      protected void act(int act) {
         this.open = 1.0F;
         this.foiled = false;
         this.struck.clear();
         super.act(act);
      }

      @Override
      protected void parried(ServerPlayer player) {
         this.foiled = true;
      }

      @Override
      public void die(DamageSource source) {
         if (!this.level().isClientSide && this.stage != null) {
            this.swim(false);
            double z = this.lz(), deep = this.depth();
            if (deep > -0.4) {
               // it falls out of the wall, on the road: nobody looks for a body in the sea
               int s = this.lx() > this.run().middle(z) ? 1 : -1;
               double x = this.run().limit(s, z) - s * 1.4;
               this.put(x, this.bed(x, z), z);
            }
            this.passed();
         }
         super.die(source);
      }

      /** It has just died. */
      protected void passed() {
      }

      /** Hits whoever its body goes through, each once in one move. */
      protected int graze(double wide, float power, double blocks, Wounds.Kind wound) {
         int hit = 0;
         for (ServerPlayer player : this.hunters(wide + 6.0)) {
            if (flat(this.getX(), this.getZ(), player) <= wide && Math.abs(player.getY() + 0.9 - this.getY() - this.getBbHeight() * 0.5) < 0.9 + this.getBbHeight() * 0.5 && !this.struck.contains(player.getUUID())) {
               this.struck.add(player.getUUID());
               if (Fight.hurt(player, this.damageSources().mobAttack(this), this.power(power))) {
                  Vec3 back = this.ahead(-3.0);
                  Fight.throwBack(player, back.x, back.z, blocks, 0.34);
                  if (wound != null) {
                     Wounds.add(player, wound, this, 1);
                  }
                  hit++;
               }
            }
         }
         return hit;
      }

      /** Hits everyone in a strip before it, once. */
      protected ServerPlayer strip(double from, double to, double wide, float power, double blocks, Wounds.Kind wound) {
         ServerPlayer first = null;
         double fx = -Math.sin(Math.toRadians(this.getYRot())), fz = Math.cos(Math.toRadians(this.getYRot())), best = 999;
         for (ServerPlayer player : this.hunters(to + 6.0)) {
            double x = player.getX() - this.getX(), z = player.getZ() - this.getZ(), along = x * fx + z * fz, off = Math.abs(x * fz - z * fx);
            if (along < from - 0.3 || along > to + 0.4 || off > wide * 0.5 + 0.35 || Math.abs(player.getY() - this.getY()) > 3.6 || this.struck.contains(player.getUUID())) {
               continue;
            }
            this.struck.add(player.getUUID());
            if (Fight.hurt(player, this.damageSources().mobAttack(this), this.power(power))) {
               if (blocks > 0) {
                  Fight.throwBack(player, this.getX(), this.getZ(), blocks, 0.36);
               }
               if (wound != null) {
                  Wounds.add(player, wound, this, 1);
               }
               if (along < best) {
                  best = along;
                  first = player;
               }
            }
         }
         return first;
      }

      protected void spray(double x, double y, double z, int count) {
         this.run().dust(ParticleTypes.SPLASH, x, y, z, count, 0.5);
      }

      protected void look(double dx, double dz) {
         float yaw = GateS3Run.yaw(dx, dz);
         this.setYRot(yaw);
         this.yBodyRot = yaw;
         this.setYHeadRot(yaw);
      }

      /** Which wall is nearer, of those anything can come out of. */
      protected int nearSide() {
         int s = this.lx() > this.run().middle(this.lz()) ? 1 : -1;
         return this.run().open(s, this.lz()) ? s : 1;
      }

      protected double within(double z) {
         int zone = GateS3Run.zone(this.lz());
         if (zone == 3 && this.run().a == 1 && z > -39.5 && z < -21.5) {
            // the ship stands before that wall: past her, on one side or the other
            z = z < -30.5 ? -40.5 : -20.5;
         }
         return Math.clamp(z, GateS3Run.north(zone) - 2.5, GateS3Run.south(zone) + 2.5);
      }

      /** A breath has just begun to move the walls here: nothing is begun on top of that. */
      protected boolean calm() {
         int part = GateS3Sea.part(GateS3Sea.slice(this.lz()));
         return this.run().part[part].since(0.0F) > 20;
      }

      @Override
      protected SoundEvent getAmbientSound() {
         return null;
      }

      @Override
      protected SoundEvent getHurtSound(DamageSource source) {
         return SoundEvents.ELDER_GUARDIAN_HURT;
      }

      @Override
      protected SoundEvent getDeathSound() {
         return null;
      }

      @Override
      public float getVoicePitch() {
         return 1.3F;
      }
   }

   // ---------------------------------------------------------------- the Stitchfish

   /** It sews the sea shut. Rest: it circles in the wall. */
   public static final class Stitchfish extends Sea {
      public static final int STITCH = FIRST, LAND = FIRST + 1, TACK = FIRST + 2, BACK = FIRST + 3;
      private int crossings, offset = 9, tacks;
      private double dx, dz, fromX, fromZ, x, y, z;
      private int land = 50;

      public Stitchfish(EntityType<? extends Stitchfish> type, Level level) {
         super(type, level, null);
         this.gap = 40;
      }

      @Override
      public String shape() {
         return "stitchfish";
      }

      @Override
      protected boolean swims() {
         return this.act() != LAND && this.act() != TACK;
      }

      @Override
      protected void woken(ServerLevel level) {
         this.side = this.run() != null ? this.nearSide() : 1;
         this.offset = this.getRandom().nextBoolean() ? 6 + this.getRandom().nextInt(8) : -6 - this.getRandom().nextInt(8);
         this.gap = 20 + this.getRandom().nextInt(50);
      }

      /** A bell has rung: across, at once. */
      void rung() {
         if (this.act() == REST) {
            this.gap = 0;
            this.offset = this.offset > 0 ? 3 : -3;
            this.cross();
         }
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         double hz = this.stage.z(hunter.getZ()), want = this.within(hz + this.offset), at = this.lz();
         double step = Mth.clamp(want - at, -0.42, 0.42), next = at + step;
         if (!this.run().open(this.side, next)) {
            this.side = 1;
         }
         // it circles: a slow wave in and out and up and down
         double deep = 1.5 + 0.7 * Math.sin(this.tickCount * 0.09 + this.getId()), edge = this.run().edge(this.side, next);
         this.put(edge + this.side * deep, this.bed(edge, next) + 0.7 + 0.5 * Math.sin(this.tickCount * 0.06 + this.getId() * 2), next);
         if (Math.abs(step) > 0.05) {
            this.look(0, step);
         } else {
            this.look(-this.side, 0.0);
         }
         if (this.run().narrow(at) && this.gap > 0) {
            this.gap--;
         }
         if (this.gap <= 0 && Math.abs(want - at) < 2.5 && this.calm()) {
            this.cross();
         }
      }

      private void cross() {
         this.act(STITCH);
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         switch (act) {
            case STITCH -> this.stitch();
            case LAND -> {
               this.open = 1.2F;
               if (this.age >= this.land) {
                  this.act(this.tacks < 1 && this.nearest() != null && flat(this.getX(), this.getZ(), this.nearest()) < 3.6 ? TACK : BACK);
               }
            }
            case TACK -> {
               ServerPlayer hunter = this.nearest();
               if (this.age == 1) {
                  this.tacks++;
                  this.sound(SoundEvents.AMETHYST_BLOCK_RESONATE, 1.2F, 1.2F);
               }
               if (this.age < 11 && hunter != null) {
                  this.face(hunter.getX(), hunter.getZ(), 20.0F);
               }
               if (this.age == 14) {
                  this.lunge(0.55, 0.34);
               }
               if (this.age > 14 && this.age < 24) {
                  this.graze(1.5, 0.5F, 2.0, Wounds.Kind.BLEED);
               }
               if (this.age >= 32) {
                  this.act(BACK);
               }
            }
            case BACK -> {
               if (this.age == 1) {
                  this.side = this.nearSide();
                  this.x = this.lx();
                  this.y = this.ly();
                  this.z = this.lz();
               }
               double edge = this.run().edge(this.side, this.z) + this.side * 1.6, far = edge - this.x, step = Math.signum(far) * Math.min(Math.abs(far), 0.6);
               this.x += step;
               this.y += Mth.clamp(this.bed(this.x, this.z) + 0.9 - this.y, -0.2, 0.2);
               this.put(this.x, this.y, this.z);
               this.look(far, 0);
               if (Math.abs(far) < 0.1 || this.age > 90) {
                  this.spray(edge, this.y, this.z, 10);
                  this.offset = -this.offset;
                  this.done(70);
               }
            }
            default -> this.done(20);
         }
      }

      private void stitch() {
         if (this.age == 1) {
            this.fromZ = this.lz();
            this.fromX = this.run().edge(this.side, this.fromZ);
            this.sound(SoundEvents.AMETHYST_BLOCK_RESONATE, 1.6F, 1.8F);
         }
         if (this.age <= 16) {
            double skin = this.run().edge(this.side, this.fromZ);
            this.put(skin + this.side * 1.0, this.bed(skin, this.fromZ) + 0.9, this.fromZ);
            if (this.age % 3 == 0) {
               this.spray(skin - this.side * 0.3, this.ly() + 0.4, this.fromZ, 10);
            }
         }
         ServerPlayer hunter = this.nearest();
         if (this.age == 6) {
            double tx = hunter == null ? this.run().middle(this.fromZ) : this.stage.x(hunter.getX()), tz = hunter == null ? this.fromZ : this.stage.z(hunter.getZ()), l = Math.max(0.1, Math.hypot(tx - this.fromX, tz - this.fromZ));
            this.dx = (tx - this.fromX) / l;
            this.dz = (tz - this.fromZ) / l;
            if (-this.side * this.dx < 0.4) {
               this.dx = -this.side * 0.92;
               this.dz = Math.copySign(0.39, this.dz);
            }
            double far = 3;
            while (far < 60 && (this.fromX + this.dx * far - this.run().limit(-this.side, this.fromZ + this.dz * far)) * this.side > 0) {
               far++;
            }
            this.run().lane(this.fromX, Math.round(GateS3Sea.bed(this.fromZ)), this.fromZ, GateS3Run.yaw(this.dx, this.dz), far, 1.0, 10);
            this.look(this.dx, this.dz);
         }
         if (this.age == 17) {
            this.sound(SoundEvents.TRIDENT_THROW.value(), 1.4F, 1.8F);
            this.x = this.fromX;
            this.z = this.fromZ;
            this.y = this.ly();
            this.crossings++;
         }
         if (this.age < 17) {
            return;
         }
         this.x += this.dx * 0.9;
         this.z += this.dz * 0.9;
         this.y += Mth.clamp(this.bed(this.x, this.z) + 0.75 - this.y, -0.45, 0.45);
         this.put(this.x, this.y, this.z);
         this.look(this.dx, this.dz);
         this.graze(1.25, 0.7F, 2.0, null);
         double left = (this.x - this.run().limit(-this.side, this.z)) * this.side;
         boolean blocked = !this.run().open(-this.side, this.z);
         if (this.foiled) {
            this.fallen(60);
         } else if ((this.crossings % 3 == 0 || blocked) && left < 4.0) {
            this.fallen(50);
         } else if (left < -1.2 || this.age > 90 || this.z > 96 || this.z < -104) {
            this.spray(this.x, this.y, this.z, 16);
            this.thread();
            this.side = -this.side;
            this.offset = -this.offset;
            this.done(80);
         }
      }

      private void fallen(int ticks) {
         this.thread();
         this.land = ticks;
         this.tacks = 0;
         this.swim(false);
         this.setDeltaMovement(this.stage == null ? Vec3.ZERO : new Vec3(this.dx * 0.2, 0.1, this.dz * 0.2));
         this.sound(SoundEvents.TRIDENT_HIT_GROUND, 0.8F, 1.6F);
         this.act(LAND);
      }

      /** The line it left: whoever walks through it breaks it, and is slowed. */
      private void thread() {
         double ax = this.fromX, az = this.fromZ, bx = this.x, bz = this.z, l = Math.hypot(bx - ax, bz - az), y = Math.round(GateS3Sea.bed(az));
         if (l < 4) {
            return;
         }
         FloorProp line = this.stage.prop("thread", ax, y, az, GateS3Run.yaw(bx - ax, bz - az), (int)(l * 4)).passing(80);
         double ux = (bx - ax) / l, uz = (bz - az) / l;
         float amount = this.power(0.15F);
         for (int t = 6; t < 80; t += 2) {
            this.stage.after(t, () -> {
               if (line.isRemoved()) {
                  return;
               }
               for (ServerPlayer player : this.stage.hunters()) {
                  double px = this.stage.x(player.getX()) - ax, pz = this.stage.z(player.getZ()) - az, along = px * ux + pz * uz, up = this.stage.y(player.getY()) - y;
                  if (along > 1 && along < l - 1 && Math.abs(px * uz - pz * ux) < 0.4 && up > -1.2 && up < 0.9) {
                     Fight.hurt(player, Fight.area(this), amount);
                     player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 20, 2));
                     player.level().playSound(null, player.blockPosition(), SoundEvents.AMETHYST_BLOCK_BREAK, net.minecraft.sounds.SoundSource.HOSTILE, 0.8F, 1.8F);
                     line.discard();
                     return;
                  }
               }
            });
         }
      }
   }

   // ---------------------------------------------------------------- the Hawser

   /** It takes hold. Its head looks away from the place it comes from, so the rope behind it leads back there. */
   public static final class Hawser extends Sea {
      public static final int TAKE = FIRST, HOLD = FIRST + 1, HANG = FIRST + 2, TRIP = FIRST + 3, CRAWL = FIRST + 4, SHIFT = FIRST + 5, IN = FIRST + 6;
      private double rootZ = Double.NaN, dx, dz, out;
      private int hits, far, tripGap, wantZ;
      private float before;

      public Hawser(EntityType<? extends Hawser> type, Level level) {
         super(type, level, null);
         this.gap = 50;
      }

      @Override
      public String shape() {
         return "hawser";
      }

      @Override
      protected boolean swims() {
         return this.act() != CRAWL;
      }

      @Override
      protected int dying() {
         return 30;
      }

      @Override
      protected boolean kicks() {
         return false;
      }

      @Override
      protected void woken(ServerLevel level) {
         this.side = this.nearSide();
         this.rootZ = this.lz();
      }

      /** Its head so far out of the wall, along where it aims, so high over the ground. */
      private void head(double out, double up) {
         double edge = this.run().edge(this.side, this.rootZ), x = edge + this.dx * out, z = this.rootZ + this.dz * out;
         this.put(x, Math.max(this.bed(x, z), Math.round(GateS3Sea.bed(this.rootZ))) + up, z);
         this.look(this.dx, this.dz);
         this.out = out;
      }

      private void aim(ServerPlayer hunter) {
         double edge = this.run().edge(this.side, this.rootZ), x = this.stage.x(hunter.getX()) - edge, z = this.stage.z(hunter.getZ()) - this.rootZ, l = Math.max(0.1, Math.hypot(x, z));
         this.dx = x / l;
         this.dz = z / l;
         if (-this.side * this.dx < 0.55) {
            this.dx = -this.side * 0.83;
            this.dz = Math.copySign(0.55, this.dz);
         }
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         if (Double.isNaN(this.rootZ)) {
            this.woken(level);
         }
         if (!this.run().open(this.side, this.rootZ)) {
            this.side = 1;
         }
         this.tripGap--;
         this.aim(hunter);
         this.head(-0.4 + 0.5 * Math.sin(this.tickCount * 0.05), 0.5);
         if (this.getHealth() < this.before - 0.5F) {
            this.hits++;
         }
         this.before = this.getHealth();
         if (this.hits >= 3) {
            this.hits = 0;
            this.act(SHIFT);
            return;
         }
         double edge = this.run().edge(this.side, this.rootZ), off = Math.abs(this.stage.x(hunter.getX()) - edge), reach = Math.hypot(off, this.stage.z(hunter.getZ()) - this.rootZ);
         this.far = off > 10 ? this.far + 1 : 0;
         if (this.far > 160) {
            this.far = 0;
            this.act(CRAWL);
         } else if (reach > 13 && this.gap <= 0) {
            this.act(SHIFT);
         } else if (this.gap <= 0 && this.calm()) {
            boolean ring = this.stage.group(this.group()).stream().noneMatch(m -> m != this && m instanceof Hawser h && (h.act() == TAKE || h.act() == HOLD));
            if (reach < 8.6 && ring && Holds.can(hunter)) {
               this.act(TAKE);
            } else if (off < 9.5 && this.tripGap <= 0) {
               this.act(TRIP);
            }
         }
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         double y = Math.round(GateS3Sea.bed(this.rootZ));
         switch (act) {
            case TAKE -> {
               if (this.age == 1) {
                  this.sound(SoundEvents.WOOD_STEP, 1.6F, 0.5F);
                  if (hunter != null) {
                     this.aim(hunter);
                  }
                  this.run().lane(this.run().edge(this.side, this.rootZ), y, this.rootZ, GateS3Run.yaw(this.dx, this.dz), 8, 1.6, 18);
               }
               if (this.age % 4 == 1 && this.age < 18) {
                  this.sound(SoundEvents.WOOD_STEP, 1.2F, 0.5F);
               }
               if (this.age <= 18) {
                  this.head(this.age < 10 ? this.age * 0.13 : 1.3 - (this.age - 10) * 0.2, 0.7);
                  return;
               }
               if (this.age <= 24) {
                  this.head((this.age - 18) * 1.35, 0.6);
                  for (ServerPlayer player : this.hunters(6)) {
                     if (!this.foiled && flat(this.getX(), this.getZ(), player) < 1.7 && Math.abs(player.getY() - this.getY()) < 2.4 && Fight.hurt(player, this.damageSources().mobAttack(this), this.power(0.5F))
                        && Holds.seize(this, player, 26, 1.0, 0.3, this::toss)) {
                        this.sound(SoundEvents.FISHING_BOBBER_RETRIEVE, 2.0F, 0.5F);
                        this.act(HOLD);
                        return;
                     }
                  }
                  if (this.foiled) {
                     this.act(HANG);
                  }
                  return;
               }
               this.act(IN);
            }
            case HOLD -> {
               this.open = 1.2F;
               this.head(Math.max(2.4, this.out - 0.5), 0.9);
               if (this.age > 4 && Holds.of(this) == null) {
                  this.act(IN);
               }
            }
            case HANG -> {
               this.open = 1.33F;
               this.head(Math.min(6.5, this.out), Math.max(0.0, 0.6 - this.age * 0.1));
               if (this.age >= 70) {
                  this.act(IN);
               }
            }
            case TRIP -> {
               this.trip(y);
            }
            case CRAWL -> {
               if (this.age < 20) {
                  this.head(this.age * 0.2, 0.1);
                  return;
               }
               this.swim(false);
               if (hunter != null) {
                  this.stalk(hunter, 2.6, 1.0);
               }
               if (this.age % 14 == 0) {
                  this.sound(SoundEvents.WOOD_STEP, 1.0F, 0.6F);
               }
               if (this.age >= 140) {
                  this.side = this.nearSide();
                  this.rootZ = this.within(this.lz());
                  double edge = this.run().edge(this.side, this.rootZ);
                  this.dx = -this.side;
                  this.dz = 0;
                  this.out = Math.abs(this.lx() - edge);
                  this.act(IN);
               }
            }
            case SHIFT -> {
               if (this.age == 1) {
                  double hz = hunter == null ? this.rootZ : this.stage.z(hunter.getZ()), by = 10 + this.getRandom().nextInt(7);
                  double to = this.within(this.rootZ + (hz > this.rootZ ? by : -by));
                  this.wantZ = (int)Math.round(Math.abs(to - this.rootZ) < 6 ? this.within(this.rootZ - (hz > this.rootZ ? by : -by)) : to);
                  this.sound(SoundEvents.FISHING_BOBBER_RETRIEVE, 1.2F, 0.5F);
               }
               this.rootZ += Mth.clamp(this.wantZ - this.rootZ, -0.6, 0.6);
               this.dx = -this.side;
               this.dz = 0;
               this.head(-Math.min(2.6, this.age * 0.4), 0.6);
               if (Math.abs(this.wantZ - this.rootZ) < 0.1 || this.age > 60) {
                  this.done(24);
               }
            }
            case IN -> {
               this.head(this.out - 0.55, 0.6);
               if (this.out <= -0.4) {
                  this.spray(this.lx(), this.ly(), this.lz(), 14);
                  this.done(110);
               }
            }
            default -> this.done(20);
         }
      }

      private void toss(ServerPlayer player) {
         // along the road, never into the sea
         float yaw = this.getYRot();
         this.look(-this.side * 0.45, this.getRandom().nextBoolean() ? 1 : -1);
         Holds.toss(this, player, 6.0, this.power(0.5F));
         this.setYRot(yaw);
         this.sound(SoundEvents.PLAYER_ATTACK_KNOCKBACK, 1.4F, 0.6F);
         this.act(IN);
      }

      private void trip(double y) {
         ServerPlayer hunter = this.nearest();
         double long_ = 9.0;
         if (this.age == 1) {
            this.tripGap = 240;
            this.sound(SoundEvents.WOOD_STEP, 1.6F, 0.6F);
            this.wantZ = hunter != null && this.stage.z(hunter.getZ()) < this.rootZ ? -1 : 1;
         }
         // from one side of its place to the other, the way its hunter stands
         double swing = this.age <= 20 ? -0.75 : -0.75 + 1.5 * (this.age - 20) / 16.0, angle = swing * this.wantZ;
         this.dx = -this.side * Math.cos(angle);
         this.dz = Math.sin(angle);
         this.head(Math.min(long_, this.age * 0.6), this.age < 14 ? 1.6 : 0.1);
         if (this.age == 8) {
            for (double a : new double[]{-0.75, 0.75}) {
               this.run().lane(this.run().edge(this.side, this.rootZ), y, this.rootZ, GateS3Run.yaw(-this.side * Math.cos(a), Math.sin(a)), long_, 0.5, 14);
            }
         }
         if (this.age == 20) {
            this.sound(SoundEvents.FISHING_BOBBER_RETRIEVE, 2.0F, 0.7F);
         }
         if (this.age > 20 && this.age <= 36) {
            double ex = this.run().edge(this.side, this.rootZ);
            for (ServerPlayer player : this.stage.hunters()) {
               double px = this.stage.x(player.getX()) - ex, pz = this.stage.z(player.getZ()) - this.rootZ, along = px * this.dx + pz * this.dz;
               if (along > 0 && along < long_ + 1 && Math.abs(px * this.dz - pz * this.dx) < 0.55 + along * 0.05 && this.stage.y(player.getY()) - y < 0.9 && player.invulnerableTime <= 0
                  && Fight.hurt(player, this.damageSources().mobAttack(this), this.power(0.8F))) {
                  Fight.throwBack(player, player.getX(), player.getZ() - this.wantZ, 3.0, 0.4);
                  Wounds.add(player, Wounds.Kind.DENT, this, 1);
               }
            }
            if (this.foiled) {
               this.act(HANG);
               return;
            }
         }
         if (this.age >= 44) {
            this.act(IN);
         }
      }
   }

   // ---------------------------------------------------------------- the Drift Bell

   /** It rings for the others. */
   public static final class Bell extends Sea {
      public static final int TOLL = FIRST, SWELL = FIRST + 1, SUNK = FIRST + 2;
      private double tx, tz;

      public Bell(EntityType<? extends Bell> type, Level level) {
         super(type, level, null);
         this.gap = 60;
      }

      @Override
      public String shape() {
         return "bell";
      }

      @Override
      protected boolean swims() {
         return true;
      }

      /** It hangs in the air, but walls are walls for it. */
      @Override
      protected void swim(boolean on) {
         this.setNoGravity(on);
      }

      private void drift(double x, double up, double z, double speed) {
         double y = this.bed(this.lx(), this.lz()) + up;
         Vec3 way = new Vec3(x - this.lx(), Mth.clamp(y - this.ly(), -1, 1), z - this.lz());
         double l = way.horizontalDistance();
         double s = l < 0.1 ? 0 : Math.min(speed, l * 0.2) / l;
         this.setDeltaMovement(this.getDeltaMovement().scale(0.7).add(way.x * s * 0.3, way.y * 0.06, way.z * s * 0.3));
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         double hx = this.stage.x(hunter.getX()), hz = this.stage.z(hunter.getZ()), x = this.lx(), z = this.lz();
         Keelback wall = null;
         for (FloorMob one : level.getEntitiesOfClass(Keelback.class, this.getBoundingBox().inflate(16), k -> k.isAlive() && !k.asleep())) {
            wall = (Keelback)one;
         }
         if (wall != null) {
            // behind it, seen from the hunter
            double wx = wall.lx(), wz = wall.lz(), l = Math.max(0.1, Math.hypot(wx - hx, wz - hz));
            this.drift(wx + (wx - hx) / l * 3, 3.0, wz + (wz - hz) / l * 3, 0.24);
         } else if (distance < 6 || distance > 10) {
            double want = 8, l = Math.max(0.1, Math.hypot(x - hx, z - hz));
            this.drift(hx + (x - hx) / l * want, 3.0, this.within(hz + (z - hz) / l * want), 0.24);
         } else {
            this.drift(x + Math.sin(this.tickCount * 0.03) * 2, 3.0, z, 0.08);
         }
         this.face(hunter.getX(), hunter.getZ(), 4.0F);
         if (this.getHealth() < this.getMaxHealth() * 0.4F) {
            this.act(SWELL);
         } else if (this.gap <= 0 && distance < 12) {
            this.act(TOLL);
         }
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         double floor = this.bed(this.lx(), this.lz());
         switch (act) {
            case TOLL -> {
               if (this.age == 1) {
                  this.tx = hunter == null ? this.lx() : this.stage.x(hunter.getX());
                  this.tz = hunter == null ? this.lz() : this.stage.z(hunter.getZ());
               }
               if (this.age < 12) {
                  this.drift(this.tx, 2.6, this.tz, 0.5);
               } else {
                  this.setDeltaMovement(this.getDeltaMovement().scale(0.4));
               }
               if (this.age == 12) {
                  Vec3 at = this.stage.world(this.lx(), floor, this.lz());
                  this.markExactly(at.x, at.y, at.z, 3.0, 24, 0.8F, ORANGE, this::ring);
               }
               if (this.age == 13 || this.age == 21 || this.age == 29) {
                  this.sound(SoundEvents.BELL_BLOCK, 0.5F, 0.6F);
               }
               if (this.age >= 38) {
                  this.act(SUNK);
               }
            }
            case SUNK -> {
               this.open = 1.2F;
               this.drift(this.lx(), 0.8, this.lz(), 0);
               if (this.age >= 50) {
                  this.done(120);
               }
            }
            case SWELL -> {
               if (this.age == 1) {
                  this.sound(SoundEvents.BELL_RESONATE, 1.6F, 0.7F);
               }
               if (this.age < 18 && hunter != null) {
                  this.drift(this.stage.x(hunter.getX()), 1.4, this.stage.z(hunter.getZ()), 0.6);
               } else {
                  this.setDeltaMovement(this.getDeltaMovement().scale(0.3));
               }
               if (this.age % 3 == 0) {
                  circle(level, this.getX(), this.stage.world(0, floor, 0).y + 0.15, this.getZ(), 0.8 + 2.8 * this.age / 34.0, ORANGE, 26);
               }
               if (this.age >= 34) {
                  this.burst(level, floor);
               }
            }
            default -> this.done(20);
         }
      }

      /** At the stroke every Stitchfish near crosses at once. */
      private void ring() {
         if (!this.isAlive() || this.act() != TOLL) {
            return;
         }
         this.sound(SoundEvents.BELL_BLOCK, 2.6F, 0.5F);
         for (Stitchfish fish : this.level().getEntitiesOfClass(Stitchfish.class, this.getBoundingBox().inflate(30, 12, 16), f -> f.isAlive())) {
            fish.rung();
         }
      }

      private void burst(ServerLevel level, double floor) {
         Vec3 at = this.stage.world(this.lx(), floor, this.lz());
         this.sound(SoundEvents.BELL_BLOCK, 3.0F, 1.4F);
         Fx.ring(level, at.x, at.y + 0.3, at.z, 0x60FFE0);
         Fx.shards(level, at.x, at.y + 1.0, at.z, 50, 1.4, 0.5, 0xA8F0D8);
         for (ServerPlayer player : this.stage.hunters()) {
            if (flat(at.x, at.z, player) < 3.9) {
               Wounds.add(player, Wounds.Kind.FROST, this, 1);
            }
         }
         Fight.burst(this, at.x, at.y, at.z, 3.6, this.power(1.2F), Fight.blocks(this));
         for (FloorMob one : level.getEntitiesOfClass(FloorMob.class, this.getBoundingBox().inflate(3.6, 4, 3.6), m -> m.isAlive() && (m instanceof Keelback || m instanceof Figurehead || m instanceof Mantle))) {
            this.stage.hurt(one, 0.15F);
            if (one instanceof Keelback wall) {
               wall.broken();
            }
         }
         this.stage.hurt(this, 5.0F);
      }
   }

   // ---------------------------------------------------------------- the Keelback

   /** The wall that walks. */
   public static final class Keelback extends Sea {
      public static final int CLAW = FIRST, KEEL = FIRST + 1, SHOT = FIRST + 2, TIPPED = FIRST + 3, GUARD = 0;
      private int guard, unguarded = 40, keelGap = 60, shotGap = 60;
      private float saved;
      private Vec3 aim = Vec3.ZERO;

      public Keelback(EntityType<? extends Keelback> type, Level level) {
         super(type, level, null);
      }

      @Override
      public String shape() {
         return "keelback";
      }

      @Override
      protected int dying() {
         return 36;
      }

      /** Asleep it is a piece of wreck, until one comes near. */
      @Override
      protected double senses() {
         return 5.0;
      }

      void broken() {
         this.lower();
         if (this.act() != TIPPED) {
            this.act(TIPPED);
         }
      }

      private void lower() {
         this.guard = 0;
         this.unguarded = 120;
         this.saved = 0;
         this.flag(GUARD, false);
      }

      /** All hands: its run, now. */
      void charge() {
         if (this.act() == REST) {
            this.act(KEEL);
         }
      }

      @Override
      public boolean hurt(DamageSource source, float amount) {
         if (this.flag(GUARD) && source.getEntity() instanceof ServerPlayer player && this.off(player) < 70 && this.saved < this.getMaxHealth() * 0.15F) {
            this.saved += amount * 0.7F;
            amount *= 0.3F;
            this.sound(SoundEvents.WOOD_BREAK, 1.0F, 0.7F);
         }
         return super.hurt(source, amount);
      }

      @Override
      protected void always(ServerLevel level) {
         super.always(level);
         this.keelGap--;
         this.shotGap--;
         if (this.guard > 0 && (--this.guard == 0 || this.saved >= this.getMaxHealth() * 0.15F || this.act() == REEL)) {
            this.lower();
         } else if (this.guard <= 0 && this.unguarded > 0) {
            this.unguarded--;
         }
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         if (this.guard <= 0 && this.unguarded <= 0 && distance < 9) {
            this.guard = 80;
            this.flag(GUARD, true);
            this.sound(SoundEvents.BARREL_OPEN, 1.2F, 0.5F);
         }
         // between the hunter and whom it shields
         FloorMob ward = null;
         for (Sea one : level.getEntitiesOfClass(Sea.class, this.getBoundingBox().inflate(14), m -> m.isAlive() && !m.asleep() && (m instanceof Hawser || m instanceof Bell))) {
            if (ward == null || one instanceof Hawser h && h.act() == Hawser.HOLD) {
               ward = one;
            }
         }
         if (ward != null && distance > 3.4) {
            Vec3 at = hunter.position().add(ward.position().subtract(hunter.position()).normalize().scale(3.6));
            if (this.tickCount % 8 == 0) {
               this.getNavigation().moveTo(at.x, hunter.getY(), at.z, 1.0);
            }
            this.face(hunter.getX(), hunter.getZ(), 10.0F);
         } else {
            this.stalk(hunter, 2.6, 0.9);
         }
         if (this.gap > 0 || !this.calm()) {
            return;
         }
         if (distance < 3.6 && this.off(hunter) < 60) {
            this.act(CLAW);
         } else if (distance > 5 && distance < 13 && this.keelGap <= 0) {
            this.act(KEEL);
         } else if (distance > 6 && distance < 18 && this.shotGap <= 0) {
            this.act(SHOT);
         }
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         switch (act) {
            case CLAW -> {
               if (this.age == 1) {
                  this.sound(SoundEvents.STONE_BREAK, 1.4F, 0.6F);
               }
               if (this.age < 11 && hunter != null) {
                  this.face(hunter.getX(), hunter.getZ(), 9.0F);
               }
               if (this.age == 16) {
                  this.swing(3.4, 110, 1.0F);
                  this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.4F, 0.6F);
               }
               if (this.foiled) {
                  this.act(TIPPED);
               } else if (this.age >= 28) {
                  this.done(40);
               }
            }
            case KEEL -> {
               if (this.age == 1) {
                  this.keelGap = 200;
                  this.lower();
               }
               if (this.age < 13 && hunter != null) {
                  this.face(hunter.getX(), hunter.getZ(), 12.0F);
                  Vec3 back = this.ahead(-0.12).subtract(this.position());
                  this.setDeltaMovement(back.x, this.getDeltaMovement().y, back.z);
               }
               if (this.age == 6 || this.age == 14) {
                  this.sound(SoundEvents.STONE_BREAK, 1.6F, 0.5F);
               }
               if (this.age == 13) {
                  this.run().lane(this.lx(), this.ly(), this.lz(), this.getYRot(), 14, 2.8, 10);
               }
               if (this.age > 22) {
                  Vec3 to = this.ahead(0.7).subtract(this.position());
                  this.setDeltaMovement(to.x, this.getDeltaMovement().y, to.z);
                  this.graze(2.0, 1.3F, 5.0, Wounds.Kind.DENT);
                  if (this.foiled) {
                     this.act(TIPPED);
                     return;
                  }
                  if (this.age >= 42 || this.depth() > -1.6 || this.horizontalCollision && this.age > 26) {
                     this.setDeltaMovement(0, 0, 0);
                     this.spray(this.lx(), this.ly() + 1, this.lz(), 20);
                     this.done(50);
                  }
               }
            }
            case SHOT -> {
               if (this.age == 1) {
                  this.shotGap = 150;
                  this.sound(SoundEvents.BARREL_OPEN, 1.6F, 0.5F);
                  this.aim = hunter == null ? this.ahead(8) : hunter.position();
                  this.markExactly(this.aim.x, this.aim.y, this.aim.z, 1.8, 30, 0.0F, ORANGE, null);
               }
               this.face(this.aim.x, this.aim.z, 12.0F);
               if (this.age == 18) {
                  this.sound(SoundEvents.LEVER_CLICK, 1.6F, 0.6F);
               }
               if (this.age == 24) {
                  this.sound(SoundEvents.GENERIC_EXPLODE.value(), 1.2F, 1.3F);
                  Fight.hurl(this, this.ahead(1.4).add(0, 1.3, 0), this.aim, Blocks.POLISHED_BLACKSTONE.defaultBlockState(), 0.7F, this.power(0.9F), 1.8);
               }
               if (this.age >= 40) {
                  this.done(40);
               }
            }
            case TIPPED -> {
               this.open = 1.33F;
               if (this.age == 1) {
                  this.lower();
                  this.sound(SoundEvents.WOOD_BREAK, 2.0F, 0.6F);
               }
               if (this.age >= 40) {
                  this.done(20);
               }
            }
            default -> this.done(20);
         }
      }
   }

   // ---------------------------------------------------------------- the Figurehead

   /** She stood at the bow. */
   public static final class Figurehead extends Sea {
      public static final int SPRIT = FIRST, HALF = FIRST + 1, SAIL = FIRST + 2, STUCK = FIRST + 3, HANDS = FIRST + 4, BROAD = FIRST + 5;
      private int sailGap = 80, handsGap = 240, broadGap = 60;
      private double line;

      public Figurehead(EntityType<? extends Figurehead> type, Level level) {
         super(type, level, BossEvent.BossBarColor.YELLOW);
      }

      @Override
      public String shape() {
         return "figurehead";
      }

      @Override
      protected int dying() {
         return 60;
      }

      @Override
      protected int waking() {
         return 40;
      }

      @Override
      protected void woken(ServerLevel level) {
         this.sound(SoundEvents.BOAT_PADDLE_LAND, 3.0F, 0.5F);
      }

      /** She stays, as she was carved. */
      @Override
      protected void passed() {
         double x = this.lx(), y = this.ly(), z = this.lz();
         float yaw = this.yBodyRot;
         FloorStage here = this.stage;
         here.after(59, () -> here.prop("figurehead", x, y, z, yaw, 1));
      }

      @Override
      protected void always(ServerLevel level) {
         super.always(level);
         this.sailGap--;
         this.handsGap--;
         this.broadGap--;
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         this.stalk(hunter, 4.4, 1.0);
         if (this.gap > 0 || !this.calm()) {
            return;
         }
         if (this.handsGap <= 0 && distance < 20) {
            this.act(HANDS);
         } else if (this.broadGap <= 0 && this.getHealth() < this.getMaxHealth() * 0.5F && GateS3Run.zone(this.lz()) < 4) {
            this.act(BROAD);
         } else if (distance > 7 && distance < 18 && this.sailGap <= 0) {
            this.act(SAIL);
         } else if (distance < 6.6) {
            this.act(distance < 5 && (this.off(hunter) > 50 || this.getRandom().nextInt(5) < 2) ? HALF : SPRIT);
         }
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         switch (act) {
            case SPRIT -> {
               if (this.age == 1) {
                  this.sound(SoundEvents.BOAT_PADDLE_LAND, 2.0F, 0.6F);
               }
               if (this.age < 11 && hunter != null) {
                  this.face(hunter.getX(), hunter.getZ(), 12.0F);
               }
               if (this.age == 11) {
                  this.run().lane(this.lx(), this.ly(), this.lz(), this.getYRot(), 6.5, 1.4, 8);
               }
               if (this.age == 19) {
                  this.strip(0, 6.5, 1.4, 1.0F, 4.0, Wounds.Kind.BLEED);
                  this.sound(SoundEvents.PLAYER_ATTACK_KNOCKBACK, 1.8F, 0.6F);
               }
               if (this.age >= (this.foiled ? 44 : 32)) {
                  this.done(35);
               }
            }
            case HALF -> {
               if (this.age == 1) {
                  this.sound(SoundEvents.WOOD_BREAK, 1.6F, 0.5F);
               }
               if (this.age < 12 && hunter != null) {
                  this.face(hunter.getX(), hunter.getZ(), 10.0F);
               }
               if (this.age % 3 == 0 && this.age < 20) {
                  circle(level, this.getX(), this.getY() + 0.15, this.getZ(), 5, ORANGE, 30);
               }
               if (this.age == 20) {
                  this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 2.0F, 0.5F);
                  for (ServerPlayer player : this.hunters(8)) {
                     double d = flat(this.getX(), this.getZ(), player);
                     if (d > 1.7 && d < 5.4 && this.off(player) < 110 && Math.abs(player.getY() - this.getY()) < 3 && Fight.hurt(player, this.damageSources().mobAttack(this), this.power(0.9F))) {
                        Fight.throwBack(player, this.getX(), this.getZ(), 4.0, 0.36);
                     }
                  }
               }
               if (this.age >= 36) {
                  this.done(50);
               }
            }
            case SAIL -> {
               if (this.age == 1) {
                  this.sailGap = 224;
                  this.sound(SoundEvents.BREEZE_WHIRL, 2.0F, 0.5F);
               }
               if (this.age < 14 && hunter != null) {
                  this.face(hunter.getX(), hunter.getZ(), 14.0F);
               }
               if (this.age == 14) {
                  this.line = 18;
                  this.run().lane(this.lx(), this.ly(), this.lz(), this.getYRot(), 18, 2.4, 10);
               }
               if (this.age > 24) {
                  Vec3 to = this.ahead(0.9).subtract(this.position());
                  this.setDeltaMovement(to.x, this.getDeltaMovement().y, to.z);
                  this.line -= 0.9;
                  this.graze(1.9, 1.3F, 6.0, null);
                  if (this.foiled || this.line <= 0 || this.depth() > -2.0 || this.horizontalCollision && this.age > 28) {
                     this.setDeltaMovement(Vec3.ZERO);
                     this.act(STUCK);
                  }
               }
            }
            case STUCK -> {
               this.open = 1.25F;
               if (this.age == 1) {
                  this.sound(SoundEvents.TRIDENT_HIT_GROUND, 2.0F, 0.5F);
               }
               if (this.age >= 60) {
                  this.done(30);
               }
            }
            case HANDS -> {
               if (this.age == 1) {
                  this.handsGap = 430;
                  this.sound(SoundEvents.GOAT_HORN_SOUND_VARIANTS.get(2).value(), 3.0F, 0.6F);
               }
               if (this.age == 30) {
                  for (ServerPlayer player : this.stage.hunters()) {
                     if (player.distanceTo(this) < 20) {
                        double z = this.stage.z(player.getZ());
                        this.run().called(this, 1, z - 4, player.position(), 18, false, 1.0, 0.7F);
                        int other = this.run().open(-1, z + 5) ? -1 : 1;
                        this.stage.after(8, () -> this.run().called(this, other, z + 5, player.position(), 18, false, 1.0, 0.7F));
                     }
                  }
                  for (Keelback one : level.getEntitiesOfClass(Keelback.class, this.getBoundingBox().inflate(24), k -> k.isAlive() && !k.asleep())) {
                     one.charge();
                     break;
                  }
               }
               if (this.age >= 40) {
                  this.done(40);
               }
            }
            case BROAD -> {
               if (this.age == 1) {
                  this.broadGap = 400;
                  this.sound(SoundEvents.BOAT_PADDLE_LAND, 3.0F, 0.4F);
               }
               if (this.age % 12 == 1 && this.age < 48) {
                  // four lanes right over the terrace, one after the other, four apart
                  int zone = GateS3Run.zone(this.lz()), i = this.age / 12;
                  double mid = (GateS3Run.north(zone) + GateS3Run.south(zone)) / 2.0;
                  this.run().called(this, this.stage instanceof GateStage g && g.arrangement == 0 ? -1 : 1, mid - 9.6 + i * 6.4, null, 26, true, 2.4, 0.8F);
               }
               if (this.age >= 80) {
                  this.done(30);
               }
            }
            default -> this.done(20);
         }
      }
   }

   // ---------------------------------------------------------------- the Mantle

   /** Its lights are a town at night. */
   public static final class Mantle extends Sea {
      public static final int CROSS = FIRST, BARB = FIRST + 1, NIGHT = FIRST + 2, TOW = FIRST + 3, DOWN = FIRST + 4, OUT = FIRST + 5, HOME = FIRST + 6, STING = FIRST + 7;
      private double dx, dz, x, y, z, far, mz;
      private int in, nightGap = 160, towGap = 100, next = BARB, towards = 1, down;

      public Mantle(EntityType<? extends Mantle> type, Level level) {
         super(type, level, BossEvent.BossBarColor.BLUE);
      }

      @Override
      public String shape() {
         return "mantle";
      }

      @Override
      protected boolean swims() {
         return this.act() != DOWN;
      }

      @Override
      protected boolean kicks() {
         return false;
      }

      @Override
      protected int dying() {
         return 60;
      }

      @Override
      protected void woken(ServerLevel level) {
         this.side = this.nearSide();
      }

      @Override
      protected void always(ServerLevel level) {
         super.always(level);
         this.nightGap--;
         this.towGap--;
      }

      private void here() {
         this.x = this.lx();
         this.y = this.ly();
         this.z = this.lz();
      }

      /** Glides towards a place, so far a tick. True once there. */
      private boolean glide(double tx, double up, double tz, double speed) {
         this.here();
         double wx = tx - this.x, wz = tz - this.z, l = Math.hypot(wx, wz), s = Math.min(speed, l);
         if (l > 0.3) {
            this.x += wx / l * s;
            this.z += wz / l * s;
            this.look(wx, wz);
         }
         this.y += Mth.clamp(Math.round(GateS3Sea.bed(this.z)) + up - this.y, -0.4, 0.4);
         this.put(this.x, this.y, this.z);
         return l <= 0.6;
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         double want = this.within(this.stage.z(hunter.getZ())), at = this.lz(), step = Mth.clamp(want - at, -0.5, 0.5);
         if (!this.run().open(this.side, at + step)) {
            this.side = 1;
         }
         double edge = this.run().edge(this.side, at + step);
         this.put(edge + this.side * 2.2, Math.round(GateS3Sea.bed(at + step)) + 2.4 + 0.5 * Math.sin(this.tickCount * 0.05), at + step);
         this.look(-this.side * 0.4, step == 0 ? 0.2 : step);
         this.in++;
         if ((this.gap > 0 || Math.abs(want - at) > 3) && this.in < 80 || !this.calm()) {
            return;
         }
         this.in = 0;
         if (this.nightGap <= 0) {
            this.act(NIGHT);
         } else if (this.towGap <= 0 && this.getRandom().nextInt(3) == 0) {
            this.act(TOW);
         } else {
            this.next = this.next == BARB ? CROSS : BARB;
            this.act(this.next);
         }
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         double hx = hunter == null ? this.run().middle(this.lz()) : this.stage.x(hunter.getX()), hz = hunter == null ? this.lz() : this.stage.z(hunter.getZ());
         switch (act) {
            case CROSS -> this.crossing(hx, hz);
            case BARB -> {
               // to its hunter first
               if (Math.hypot(this.lx() - hx, this.lz() - hz) > 5.2 && this.age < 34) {
                  this.glide(hx, 3.0, hz, 0.7);
               } else {
                  this.act(STING);
               }
            }
            case STING -> {
               int t = this.age;
               if (t == 1) {
                  this.look(hx - this.lx(), hz - this.lz());
                  this.run().lane(this.lx(), Math.round(GateS3Sea.bed(this.lz())), this.lz(), this.getYRot(), 6, 1.2, 18);
                  this.sound(SoundEvents.PHANTOM_SWOOP, 2.0F, 0.5F);
               }
               if (t == 19) {
                  this.sound(SoundEvents.TRIDENT_HIT_GROUND, 1.6F, 0.7F);
                  double keep = this.getY();
                  this.setPos(this.getX(), this.stage.world(0, Math.round(GateS3Sea.bed(this.lz())), 0).y, this.getZ());
                  this.strip(0, 6, 1.2, 1.0F, 3.0, Wounds.Kind.VENOM);
                  this.setPos(this.getX(), keep, this.getZ());
                  if (this.foiled) {
                     this.act(OUT);
                     return;
                  }
               }
               if (t >= 31) {
                  this.act(HOME);
               }
            }
            case OUT -> {
               // its tail is in the stone
               this.open = 1.25F;
               this.here();
               this.y += Mth.clamp(Math.round(GateS3Sea.bed(this.z)) + 1.0 - this.y, -0.2, 0.2);
               this.put(this.x, this.y, this.z);
               if (this.age >= 45) {
                  this.act(HOME);
               }
            }
            case NIGHT -> {
               if (this.age == 1) {
                  this.nightGap = 300;
                  this.sound(SoundEvents.PHANTOM_AMBIENT, 2.4F, 0.4F);
               }
               if (this.age < 28) {
                  this.glide(hx, 7.0, hz, 0.95);
                  return;
               }
               if (this.age == 28) {
                  Vec3 at = this.stage.world(this.lx(), this.bed(this.lx(), this.lz()), this.lz());
                  this.markExactly(at.x, at.y, at.z, 4.4, 32, 1.5F, ORANGE, null);
                  this.here();
               }
               if (this.age >= 54) {
                  this.y += Math.min(0, Math.max(-1.1, this.bed(this.x, this.z) - this.y));
               }
               this.put(this.x, this.y, this.z);
               if (this.age >= 61) {
                  this.sound(SoundEvents.GENERIC_BIG_FALL, 2.6F, 0.5F);
                  this.fall(60);
               }
            }
            case TOW -> {
               if (this.age == 1) {
                  this.towGap = 330;
                  this.towards = hx > this.run().middle(hz) ? 1 : -1;
                  if (!this.run().open(this.towards, hz)) {
                     this.towards = 1;
                  }
               }
               this.glide(this.run().middle(hz), 3.6, hz, 0.6);
               if (this.age % 10 == 0) {
                  this.sound(SoundEvents.PHANTOM_FLAP, 2.4F, 0.5F);
               }
               for (int i = 0; i < 3; i++) {
                  Vec3 at = this.stage.world(hx + this.getRandom().nextInt(11) - 5, this.stage.y(this.getY()) - 3.2, hz + this.getRandom().nextInt(11) - 5);
                  level.sendParticles(ParticleTypes.CLOUD, at.x, at.y, at.z, 0, this.towards, 0.02, 0, 0.35);
               }
               if (this.age > 24 && this.age <= 74) {
                  for (ServerPlayer player : this.stage.hunters()) {
                     if (player.distanceTo(this) < 14 && !this.lee(player)) {
                        player.push(this.towards * 0.1, 0, 0);
                        player.hurtMarked = true;
                     }
                  }
               }
               if (this.age >= 80) {
                  this.act(HOME);
               }
            }
            case DOWN -> {
               this.open = 1.25F;
               if (this.age >= this.down) {
                  this.act(HOME);
               }
            }
            case HOME -> {
               if (this.age == 1) {
                  this.side = this.nearSide();
               }
               double edge = this.run().edge(this.side, this.lz());
               if (this.glide(edge + this.side * 2.2, 2.6, this.within(this.lz()), 0.7) || this.age > 90) {
                  this.spray(edge, this.ly(), this.lz(), 30);
                  this.in = 0;
                  this.done(50);
               }
            }
            default -> this.done(20);
         }
      }

      private void fall(int ticks) {
         this.swim(false);
         this.act(DOWN);
         this.down = ticks;
      }

      /** Something tall between a hunter and the way they are pulled. */
      private boolean lee(ServerPlayer player) {
         double px = this.stage.x(player.getX()), pz = this.stage.z(player.getZ());
         for (double[] t : GateS3Place.tall(((GateStage)this.stage).arrangement)) {
            double along = (t[0] - px) * this.towards;
            if (along > 0 && along < 4 && Math.abs(t[1] - pz) < t[2] + 0.4) {
               return true;
            }
         }
         return false;
      }

      private void crossing(double hx, double hz) {
         double skin = this.run().edge(this.side, this.lz());
         if (this.age == 1) {
            this.sound(SoundEvents.PHANTOM_FLAP, 2.4F, 0.5F);
            this.mz = this.lz();
            double wx = hx - skin, wz = hz - this.mz, l = Math.max(0.1, Math.hypot(wx, wz));
            this.dx = wx / l;
            this.dz = wz / l;
            if (-this.side * this.dx < 0.7) {
               this.dx = -this.side * 0.9;
               this.dz = Math.copySign(0.43, wz);
            }
            this.far = 4;
            while (this.far < 60 && (skin + this.dx * this.far - this.run().limit(-this.side, this.mz + this.dz * this.far)) * this.side > 0) {
               this.far++;
            }
            this.run().lane(skin, Math.round(GateS3Sea.bed(this.mz)), this.mz, GateS3Run.yaw(this.dx, this.dz), this.far, 6.0, 26);
         }
         this.look(this.dx, this.dz);
         if (this.age <= 26) {
            this.put(skin + this.side * 1.4, Math.round(GateS3Sea.bed(this.mz)) + 1.0, this.mz);
            if (this.age % 4 == 0) {
               this.spray(skin, this.ly() + 0.5, this.mz + this.getRandom().nextInt(7) - 3, 12);
            }
            return;
         }
         if (this.age == 27) {
            this.sound(SoundEvents.PHANTOM_SWOOP, 2.4F, 0.5F);
            this.here();
         }
         this.x += this.dx * 0.8;
         this.z += this.dz * 0.8;
         this.y += Mth.clamp(Math.round(GateS3Sea.bed(this.z)) + 1.0 - this.y, -0.4, 0.4);
         this.put(this.x, this.y, this.z);
         this.graze(3.0, 1.2F, 5.0, null);
         if (this.age % 3 == 0) {
            this.run().dust(ParticleTypes.FALLING_WATER, this.x, this.y, this.z, 6, 1.6);
         }
         for (double[] t : GateS3Place.tall(((GateStage)this.stage).arrangement)) {
            if (this.age > 32 && Math.hypot(t[0] - this.x, t[1] - this.z) < t[2] + 1.6) {
               // into the mast: it falls
               this.sound(SoundEvents.WOOD_BREAK, 2.4F, 0.5F);
               this.fall(70);
               return;
            }
         }
         double left = (this.x - this.run().limit(-this.side, this.z)) * this.side;
         if (left < 2 && !this.run().open(-this.side, this.z)) {
            this.fall(70);
         } else if (left < -2 || this.age > 110) {
            this.spray(this.x, this.y, this.z, 40);
            this.side = -this.side;
            this.in = 0;
            this.done(60);
         }
      }
   }

   static List<Class<? extends Sea>> all() {
      return List.of(Stitchfish.class, Hawser.class, Bell.class, Keelback.class, Figurehead.class, Mantle.class);
   }
}
