package com.sololeveling;

import java.util.function.Consumer;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** What lives in the Crown Foundry: the scum of the metal, its waste, its mould and its rejects. */
public final class Floor16Mobs {
   /** Set by the hammer, for all that are made of gold. */
   public static final int SET = 40;

   private Floor16Mobs() {
   }

   abstract static class Cast extends FloorMob {
      private Vec3 post, was;
      private int still, beat = -1, last = REST;
      /** Ticks to stay set. */
      private int firm = 40;

      Cast(EntityType<? extends Cast> type, Level level) {
         super(type, level);
      }

      protected final Floor16Fight fight() {
         return Floor16.fight(this.stage);
      }

      /** Made of gold: the blow sets it. */
      protected boolean gold() {
         return true;
      }

      /** Down in a river. */
      protected final Floor16Gold.Piece river() {
         Floor16Fight fight = this.fight();
         return fight == null ? null : fight.in(this);
      }

      protected final boolean molten() {
         Floor16Gold.Piece p = this.river();
         return p != null && !this.fight().set(p);
      }

      @Override
      protected boolean canReel() {
         return super.canReel() && this.act() != SET;
      }

      @Override
      protected void always(ServerLevel level) {
         super.always(level);
         Floor16Fight fight = this.fight();
         if (fight == null) {
            return;
         }
         if (this.post == null) {
            this.post = this.position();
         }
         this.setting(fight);
         this.lost(level);
         this.last = this.act();
      }

      private void setting(Floor16Fight fight) {
         if (!this.gold() || fight.mode != Floor16Gold.BEATING && fight.mode != Floor16Gold.AGAIN || this.beat == fight.beats()) {
            return;
         }
         double far = Math.hypot(this.stage.x(this.getX()), this.stage.z(this.getZ()));
         Floor16Gold.Piece p = this.river();
         double start = p == null ? far / 2 : p.start();
         int t = fight.time();
         if (t < start) {
            return;
         }
         this.beat = fight.beats();
         if (t > start + 6 || this.asleep() || this.act() == WAKE || this.act() == REEL || !this.isAlive()) {
            return;
         }
         this.firm = p == null ? 40 : (int)Math.ceil(start + Floor16Gold.FIRM) - t;
         this.act(SET);
         this.setDeltaMovement(0, this.getDeltaMovement().y, 0);
         this.sound(SoundEvents.COPPER_PLACE, 1.0F, 0.6F);
         Fx.ring((ServerLevel)this.level(), this.getX(), this.getY() + 0.3, this.getZ(), Floor16Fight.BLUE);
      }

      /** Who cannot get on, or is where nobody should be, starts again from where it first stood. */
      private void lost(ServerLevel level) {
         if (this.asleep() || this.tickCount % 20 != 0) {
            return;
         }
         double x = this.stage.x(this.getX()), y = this.stage.y(this.getY()), z = this.stage.z(this.getZ());
         boolean out = y < -1.6 || y > 6 || Math.max(Math.abs(x), Math.abs(z)) > 62.5 || Math.abs(x) + Math.abs(z) > 114;
         ServerPlayer hunter = this.nearest();
         boolean goes = this.act() == REST && this.last == REST && hunter != null && this.distanceTo(hunter) > this.content();
         if (!goes || this.was == null || this.was.distanceToSqr(this.position()) > 0.6) {
            this.was = this.position();
            this.still = 0;
         } else {
            this.still += 20;
         }
         if (out || this.still >= 120 || this.isInWall()) {
            Fx.shards(level, this.getX(), this.getY() + 1, this.getZ(), 20, 0.5, 0.3, 0xFFC24A);
            this.getNavigation().stop();
            this.teleportTo(this.post.x, this.post.y + 0.05, this.post.z);
            this.setDeltaMovement(Vec3.ZERO);
            this.fallDistance = 0;
            Fx.shards(level, this.getX(), this.getY() + 1, this.getZ(), 20, 0.5, 0.3, 0xFFC24A);
            this.was = null;
            this.still = 0;
         }
      }

      /** How far off a hunter may be without its wanting to come nearer. */
      protected double content() {
         return 4.0;
      }

      /** Comes on, however long the way, over the gold or round it by the bridges. */
      protected final void come(ServerPlayer hunter, double near, double speed, boolean round) {
         double d = flat(this.getX(), this.getZ(), hunter);
         if (!round && d < 9 && Math.abs(hunter.getY() - this.getY()) < 2.0 && this.hasLineOfSight(hunter)) {
            this.stalk(hunter, near, speed);
            return;
         }
         if (d <= near && Math.abs(hunter.getY() - this.getY()) < 2.5) {
            this.getNavigation().stop();
            this.face(hunter.getX(), hunter.getZ(), 14.0F);
            return;
         }
         if (this.tickCount % 6 == 0 || this.getNavigation().isDone()) {
            Vec3 to = this.fight() == null ? null : this.fight().way(this, hunter, round);
            if (to != null && to.distanceToSqr(this.position()) > 1.0) {
               this.getNavigation().moveTo(to.x, to.y, to.z, speed);
            } else {
               this.getNavigation().moveTo(hunter, speed);
            }
         }
      }

      /** Throws a hunter off as far as such a blow should. */
      protected final void away(ServerPlayer player, float power) {
         Fight.throwBack(player, this.getX(), this.getZ(), Fight.blocks(this) * Math.clamp(power, 0.6, 1.2), 0.36);
      }

      /** Whether it could stand there, on the ground it is on now: no wall, no ledge, nothing in the way. */
      protected final boolean clear(double x, double z) {
         if (this.stage == null || !Floor16Room.Ways.free(this.stage.x(x), this.stage.z(z))) {
            return false;
         }
         AABB there = this.getBoundingBox().move(x - this.getX(), 0, z - this.getZ());
         return this.level().noCollision(this, there.move(0, 0.6, 0)) && !this.level().noCollision(this, there.move(0, -0.9, 0));
      }

      /** How far it could go straight on along this yaw, up to {@code most}. */
      protected final double run(float yaw, double most) {
         double a = Math.toRadians(yaw), d = 0;
         while (d < most && this.clear(this.getX() - Math.sin(a) * (d + 0.5), this.getZ() + Math.cos(a) * (d + 0.5))) {
            d += 0.5;
         }
         return Math.min(d, most);
      }

      protected final float yawTo(double x, double z) {
         return (float)Math.toDegrees(Mth.atan2(z - this.getZ(), x - this.getX())) - 90.0F;
      }

      /** Goes on by itself for a tick, as part of a move; never where it could not stand. */
      protected final void slide(float yaw, double speed) {
         double a = Math.toRadians(yaw), x = -Math.sin(a), z = Math.cos(a);
         boolean on = this.clear(this.getX() + x * (speed + 0.4), this.getZ() + z * (speed + 0.4));
         this.setDeltaMovement(on ? x * speed : 0, this.getDeltaMovement().y, on ? z * speed : 0);
      }

      /** Whoever stands furthest off, within these distances and in sight. Null if nobody does. */
      protected final ServerPlayer far(double least, double most) {
         ServerPlayer best = null;
         double top = least;
         for (ServerPlayer player : this.hunters(most + 4.0)) {
            double d = flat(this.getX(), this.getZ(), player);
            if (d >= top && d <= most && Math.abs(player.getY() - this.getY()) < 2.5 && this.hasLineOfSight(player)) {
               top = d;
               best = player;
            }
         }
         return best;
      }

      private int side, sideAt = -100;

      /** 1 or -1: which way round a hunter it goes. Its kind take turns, so two always come from both sides. */
      protected final int side() {
         if (this.stage != null && this.tickCount - this.sideAt > 60) {
            this.sideAt = this.tickCount;
            int n = 0;
            for (int group = 0; group <= 5; group++) {
               for (FloorMob mob : this.stage.group(group)) {
                  if (mob != this && mob.getType() == this.getType() && !mob.asleep() && mob.getId() < this.getId()) {
                     n++;
                  }
               }
            }
            this.side = (n & 1) == 0 ? 1 : -1;
         }
         return this.side == 0 ? 1 : this.side;
      }

      /** Walks round a hunter: to a place this far from them and this many degrees on. False if there is no room for it on either side. */
      protected final boolean aside(ServerPlayer hunter, double radius, double degrees, double speed) {
         if (Math.abs(hunter.getY() - this.getY()) > 1.5) {
            return false;
         }
         if (this.tickCount % 7 != 0 && !this.getNavigation().isDone()) {
            return true;
         }
         double from = Math.atan2(this.getZ() - hunter.getZ(), this.getX() - hunter.getX());
         for (int way = 1; way >= -1; way -= 2) {
            double a = from + Math.toRadians(degrees) * this.side() * way, x = hunter.getX() + Math.cos(a) * radius, z = hunter.getZ() + Math.sin(a) * radius;
            if (this.clear(x, z) && this.getNavigation().moveTo(x, this.getY(), z, speed)) {
               return true;
            }
         }
         return false;
      }

      /** Another of these is in the middle of an attack on this hunter. */
      protected final boolean taken(ServerPlayer hunter) {
         for (int group = 0; group <= 5; group++) {
            for (FloorMob mob : this.stage.group(group)) {
               if (mob != this && mob.act() >= FIRST && mob.act() < SET && mob.distanceToSqr(hunter) < 81.0 && mob.nearest() == hunter) {
                  return true;
               }
            }
         }
         return false;
      }

      /** Leaves a wound on all whom its blow on this ground has just hurt. */
      protected final void wounds(double x, double z, double radius, Wounds.Kind kind) {
         this.stage.after(2, () -> {
            for (ServerPlayer player : this.stage.hunters()) {
               if (flat(x, z, player) < radius + 4.0 && player.getLastHurtByMob() == this && player.tickCount - player.getLastHurtByMobTimestamp() <= 4) {
                  Wounds.add(player, kind, this, 1);
               }
            }
         });
      }

      /** A blow of a limb or a weapon at all before it. True if a hunter turned it aside. */
      protected final boolean strike(double reach, float arc, double wide, float power, Consumer<ServerPlayer> hit) {
         boolean parried = false;
         for (ServerPlayer player : this.hunters(reach + 5.0)) {
            double d = flat(this.getX(), this.getZ(), player), off = Math.toRadians(this.off(player));
            boolean in = wide > 0 ? Math.cos(off) * d > -0.3 && Math.cos(off) * d <= reach + 0.4 && Math.abs(Math.sin(off) * d) <= wide / 2 + 0.35 : d <= reach + 0.4 && this.off(player) <= arc / 2;
            if (!in || Math.abs(player.getY() - this.getY()) > 4.5) {
               continue;
            }
            float before = Combat.posture(this);
            boolean held = Combat.staggered(this);
            if (Fight.hurt(player, this.damageSources().mobAttack(this), this.power(power))) {
               if (hit != null) {
                  hit.accept(player);
                  player.hurtMarked = true;
               } else {
                  this.away(player, power);
               }
            } else if (Combat.posture(this) > before || !held && Combat.staggered(this)) {
               parried = true;
            }
         }
         return parried;
      }

      @Override
      protected final void attack(ServerLevel level, int act) {
         if (act == SET) {
            this.getNavigation().stop();
            this.setDeltaMovement(0, Math.min(0, this.getDeltaMovement().y), 0);
            if (this.age >= this.firm) {
               this.sound(SoundEvents.LAVA_POP, 1.2F, 0.7F);
               this.done(6);
            }
         } else {
            this.play(level, act);
         }
      }

      protected abstract void play(ServerLevel level, int act);

      /** How much harder blows land on it now. */
      protected float open(DamageSource source) {
         return this.act() == SET ? 1.5F : 1.0F;
      }

      @Override
      public boolean hurt(DamageSource source, float amount) {
         return super.hurt(source, source.getEntity() instanceof ServerPlayer ? amount * this.open(source) : amount);
      }

      @Override
      public boolean isPushable() {
         return this.act() != SET && super.isPushable();
      }

      @Override
      public void knockback(double strength, double x, double z) {
         if (this.act() != SET) {
            super.knockback(strength, x, z);
         }
      }

      @Override
      public void die(DamageSource source) {
         boolean first = !this.dead;
         super.die(source);
         if (first && this.dead && this.level() instanceof ServerLevel level && this.stage != null && this.fight() != null) {
            this.fight().fell(this);
            this.fallen(level);
         }
      }

      /** What it leaves as it dies. */
      protected void fallen(ServerLevel level) {
      }

      protected final FloorProp leave(String shape, int state, int ticks) {
         return this.stage.prop(shape, this.stage.x(this.getX()), this.stage.y(this.getY()), this.stage.z(this.getZ()), this.yBodyRot, state).passing(ticks);
      }

      @Override
      protected void tickDeath() {
         this.deathTime++;
         if (this.level() instanceof ServerLevel level) {
            if (this.deathTime % 5 == 0) {
               Fx.motes(level, this.getX(), this.getY() + this.getBbHeight() * 0.4, this.getZ(), 8, this.getBbWidth() * 0.4, 0.05, 0xFFC24A);
            }
            if (this.deathTime >= this.dying()) {
               this.remove(RemovalReason.KILLED);
            }
         }
      }
   }

   // ---------------------------------------------------------------- dross

   /** The dark skin that floats on molten metal. It swims, comes out, strikes twice and goes back. */
   public static final class Dross extends Cast {
      public static final int SLOP = FIRST, DRAG = FIRST + 1, SMEAR = FIRST + 2;
      /** For its art: it is down in the gold and moving. */
      public static final int SWIMS = 0;
      private int bouts, swim, back, slop, smear = 50;
      private double tx, tz, run;
      private float aim;
      private boolean struck, turned;

      public Dross(EntityType<? extends Dross> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return this.act() == SET ? "dross_set" : "dross";
      }

      @Override
      protected void always(ServerLevel level) {
         super.always(level);
         this.slop--;
         this.smear--;
         boolean in = this.river() != null;
         if (this.flag(SWIMS) != in) {
            this.flag(SWIMS, in);
            if (!this.asleep()) {
               this.sound(SoundEvents.MAGMA_CUBE_SQUISH, 1.2F, 0.6F);
            }
         }
         if (in && !this.asleep() && this.tickCount % 5 == 0 && this.act() != SET) {
            level.sendParticles(ParticleTypes.LAVA, this.getX(), this.getY() + 0.3, this.getZ(), 1, 0.3, 0, 0.3, 0);
         }
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         Floor16Gold.Piece in = this.river();
         double quick = in != null ? 1.5 : 1.0;
         if (this.bouts >= 2) {
            // back to the river, if it is not too far
            Floor16Gold.Piece near = Floor16Gold.nearest(this.stage.x(this.getX()), this.stage.z(this.getZ()));
            if (in != null) {
               this.bouts = 0;
               this.swim = 70 + this.random.nextInt(50);
            } else if (++this.back > 90 || near.off(this.stage.x(this.getX()), this.stage.z(this.getZ())) > 16) {
               this.bouts = 0;
               this.back = 0;
            } else {
               this.go(near.x(), near.z(), 1.15);
               return;
            }
         }
         this.back = 0;
         if (this.gap <= 0 && distance < 3.0 && this.level(hunter)) {
            this.bouts++;
            this.act(DRAG);
            return;
         }
         if (this.gap <= 0 && this.smear <= 0 && this.tickCount % 4 == 0 && in == null && distance > 3.5 && distance < 8 && this.level(hunter) && this.run(this.past(hunter), 9) >= 5) {
            this.bouts++;
            this.act(SMEAR);
            return;
         }
         if (this.gap <= 0 && this.slop <= 0) {
            ServerPlayer far = this.far(4, 12);
            if (far != null) {
               this.prey(far);
               this.bouts++;
               this.act(SLOP);
               return;
            }
         }
         if (in != null && this.swim > 0) {
            // glides along beside them, never for more than six seconds
            this.swim--;
            Floor16Gold.Piece by = Floor16Gold.nearest(this.stage.x(hunter.getX()), this.stage.z(hunter.getZ()));
            if (Math.hypot(by.x() - this.stage.x(this.getX()), by.z() - this.stage.z(this.getZ())) > 3 && by.off(this.stage.x(hunter.getX()), this.stage.z(hunter.getZ())) < 14) {
               this.along(by, 1.5);
               return;
            }
            this.swim = Math.min(this.swim, 12);
         }
         // two streams: one goes round them this way, the next the other, and neither waits in front of them
         if (in == null && (this.gap > 0 && distance < 4.5 && this.aside(hunter, 5.0, 40, 1.0) || distance > 4 && distance < 13 && this.aside(hunter, Math.max(2.4, distance * 0.7), 42, 1.1))) {
            return;
         }
         this.come(hunter, 2.2, quick, false);
      }

      /** The way of its smear: close by them, on its own side, so that the trail lies beside them. */
      private float past(ServerPlayer hunter) {
         double x = hunter.getX() - this.getX(), z = hunter.getZ() - this.getZ(), l = Math.max(0.5, Math.hypot(x, z));
         return this.yawTo(hunter.getX() - z / l * 0.9 * this.side(), hunter.getZ() + x / l * 0.9 * this.side());
      }

      /** Flat on the ground and away: a run past them that leaves the ground burning. */
      private void smear(ServerPlayer hunter) {
         if (this.age == 1) {
            this.smear = 170;
            this.struck = this.turned = false;
            this.run = 0;
            this.aim = this.getYRot();
            this.sound(SoundEvents.MAGMA_CUBE_SQUISH, 1.6F, 0.4F);
         }
         if (hunter != null && this.age <= 6) {
            this.aim = this.past(hunter);
         }
         this.face(this.getX() - Math.sin(Math.toRadians(this.aim)) * 4, this.getZ() + Math.cos(Math.toRadians(this.aim)) * 4, 30.0F);
         if (this.age == 6) {
            this.run = this.run(this.aim, 9);
            if (this.run < 2) {
               this.done(20);
               return;
            }
         }
         if (this.age >= 6 && this.age < 19 && this.age % 3 == 0) {
            this.fight().lane(this.getX(), this.getY(), this.getZ(), this.aim, this.run + 0.6, 2.0);
         }
         if (this.age == 19) {
            this.sound(SoundEvents.LAVA_POP, 1.6F, 0.5F);
            this.sound(SoundEvents.FIRECHARGE_USE, 0.8F, 0.6F);
         }
         if (this.age >= 19 && this.age < 39) {
            if ((this.age - 19) % 4 == 0) {
               double x = this.getX(), y = this.getY(), z = this.getZ();
               if (this.river() == null) {
                  this.fight().spill(x, y, z, 1, false, 1.1);
                  this.patch(x, y, z, 1.1, 60, false);
               }
            }
            this.slide(this.aim, this.run / 20);
            for (ServerPlayer player : this.struck ? java.util.List.<ServerPlayer>of() : this.hunters(4)) {
               if (flat(this.getX(), this.getZ(), player) < 1.35 && this.level(player)) {
                  this.struck = true;
                  if (Fight.hurt(player, this.damageSources().mobAttack(this), this.power(0.6F))) {
                     this.away(player, 0.6F);
                     Wounds.add(player, Wounds.Kind.BURN, this, 1);
                  }
                  break;
               }
            }
            if (this.turned) {
               this.setDeltaMovement(0, 0, 0);
               this.done(50);
               return;
            }
         }
         if (this.age >= 52) {
            this.done(40);
         }
      }

      /** Turned aside in its run, it lies where it is. */
      @Override
      protected void parried(ServerPlayer player) {
         this.turned = true;
      }

      private boolean level(ServerPlayer hunter) {
         return Math.abs(hunter.getY() - this.getY()) < 1.8;
      }

      /** Swims from piece to piece of the river towards this one. */
      private void along(Floor16Gold.Piece to, double speed) {
         double x = this.stage.x(this.getX()), z = this.stage.z(this.getZ()), least = 1e9;
         Floor16Gold.Piece next = to;
         for (Floor16Gold.Piece p : Floor16Gold.PIECES) {
            double d = Math.hypot(p.x() - x, p.z() - z);
            if (d > 1.5 && d < 7.5) {
               double on = Math.hypot(p.x() - to.x(), p.z() - to.z()) + d * 0.3;
               if (on < least) {
                  least = on;
                  next = p;
               }
            }
         }
         this.go(next.x(), next.z(), speed);
      }

      private void go(double x, double z, double speed) {
         if (this.tickCount % 8 == 0 || this.getNavigation().isDone() || Math.hypot(x - this.tx, z - this.tz) > 2) {
            this.tx = x;
            this.tz = z;
            Vec3 to = this.stage.world(x, 0, z);
            this.getNavigation().moveTo(to.x, to.y, to.z, speed);
         }
      }

      @Override
      protected void play(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         if (act == SMEAR) {
            this.smear(hunter);
            return;
         }
         if (act == SLOP) {
            if (this.age == 1) {
               this.slop = 90;
               this.sound(SoundEvents.MAGMA_CUBE_SQUISH, 1.6F, 0.5F);
               {
                  Vec3 to = hunter != null ? hunter.position() : this.ahead(5);
                  double x = to.x, y = Math.max(to.y, this.stage.middle.getY() - 0.4), z = to.z;
                  this.fight().spill(x, y, z, 16, true, 1.4 * WIDER);
                  this.mark(x, y, z, 1.4, 16, 0.6F, Floor16Fight.BLUE, () -> {
                     this.patch(x, y, z, 1.4 * WIDER, 60, false);
                     this.stage.sound(SoundEvents.MAGMA_CUBE_SQUISH, this.stage.x(x), 0, this.stage.z(z), 1.4F, 0.8F);
                  });
               }
            }
            if (hunter != null && this.age < 12) {
               this.face(hunter.getX(), hunter.getZ(), 12.0F);
            }
            if (this.age >= 26) {
               this.done(40);
            }
            return;
         }
         if (this.age == 1) {
            this.sound(SoundEvents.BASALT_HIT, 1.4F, 0.6F);
         }
         if (hunter != null && this.age < 9) {
            this.face(hunter.getX(), hunter.getZ(), 12.0F);
         }
         if (this.age == 14) {
            this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.0F, 0.7F);
            this.strike(2.8, 70, 0, 0.6F, p -> {
               Vec3 pull = this.position().subtract(p.position()).multiply(1, 0, 1).normalize().scale(0.62);
               p.setDeltaMovement(pull.x, 0.22, pull.z);
            });
         }
         if (this.age >= 28) {
            this.done(45);
         }
      }

      @Override
      protected void fallen(ServerLevel level) {
         this.sound(SoundEvents.LAVA_EXTINGUISH, 1.2F, 0.6F);
         this.leave("remains", 0, 110);
      }
   }

   // ---------------------------------------------------------------- sprue

   /** The waste of the pouring channel: a thin bright man full of rods, and the crown round his neck. */
   public static final class Sprue extends Cast {
      public static final int THRUST = FIRST, BROAD = FIRST + 1, BREAK = FIRST + 2, ARM = FIRST + 3, GUARD = FIRST + 4, RIPOSTE = FIRST + 5;
      /** For its art: rod 0, 1 or 2 is broken off; its left arm is off and not grown again. */
      public static final int GONE = 1, ARMLESS = 5;
      /** The form of one cast round a hunter: smaller, square, and with no crown. */
      public static final int TWIN = 2;
      private int thrown, broad, off = 60, arm = 80, grows, guard = 40, waits;
      private float aim;

      public Sprue(EntityType<? extends Sprue> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return this.act() == SET ? "sprue_set" : "sprue";
      }

      /** It came out of a mould that had shut on a hunter. */
      void copied() {
         this.form(TWIN);
         this.thrown = 3;
         this.setHealth(this.getMaxHealth() * 0.5F);
      }

      @Override
      public float scale() {
         return this.form() == TWIN ? 0.78F : 1.0F;
      }

      @Override
      protected EntityDimensions getDefaultDimensions(Pose pose) {
         EntityDimensions all = super.getDefaultDimensions(pose);
         return this.form() == TWIN ? all.scale(0.78F) : all;
      }

      @Override
      protected void always(ServerLevel level) {
         super.always(level);
         if (this.flag(ARMLESS) && this.act() != ARM && this.act() != SET && --this.grows <= 0) {
            // the metal runs down out of the shoulder and sets
            this.flag(ARMLESS, false);
            this.sound(SoundEvents.LAVA_POP, 1.4F, 1.2F);
            this.sound(SoundEvents.COPPER_PLACE, 1.0F, 0.8F);
         }
      }

      /** A blow that meets its raised spear: most of it is lost, and the answer follows. */
      @Override
      public boolean hurt(DamageSource source, float amount) {
         boolean met = this.meets(source), hurt = super.hurt(source, amount);
         if (met && this.isAlive() && this.act() == GUARD && source.getEntity() instanceof ServerPlayer hunter) {
            this.sound(SoundEvents.ANVIL_PLACE, 0.8F, 1.7F);
            this.sound(SoundEvents.AMETHYST_BLOCK_CHIME, 1.4F, 1.8F);
            Fx.shards((ServerLevel)this.level(), this.getX(), this.getY() + 1.6, this.getZ(), 12, 0.3, 0.3, 0xFFC24A);
            this.prey(hunter);
            this.act(RIPOSTE);
         }
         return hurt;
      }

      private boolean meets(DamageSource source) {
         return this.act() == GUARD && this.age >= 6 && this.age <= 34 && source.getEntity() instanceof ServerPlayer hunter && this.distanceTo(hunter) < 7 && this.off(hunter) < 80 && !Combat.staggered(this);
      }

      @Override
      protected float open(DamageSource source) {
         return this.meets(source) ? 0.25F : super.open(source);
      }

      @Override
      protected int waking() {
         return 24;
      }

      @Override
      protected int dying() {
         return 30;
      }

      @Override
      protected void woken(ServerLevel level) {
         this.sound(SoundEvents.SHIELD_BREAK, 0.9F, 1.4F);
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         this.broad--;
         this.off--;
         this.arm--;
         this.guard--;
         if (this.tickCount % 11 == 0 && !this.getNavigation().isDone()) {
            this.sound(SoundEvents.COPPER_STEP, 0.7F, 1.3F);
         }
         if (this.gap <= 0) {
            if (distance < 2.9 && this.broad <= 0) {
               this.act(BROAD);
               return;
            }
            if (distance < 5.0 && this.guard <= 0 && this.off(hunter) < 60) {
               if (this.random.nextFloat() < 0.45F) {
                  this.act(GUARD);
                  return;
               }
               this.guard = 60;
            }
            if (distance < 8 && this.waits < 45 && this.taken(hunter)) {
               // one at a time: this one goes round behind them meanwhile
               this.waits++;
               if (this.aside(hunter, 5.2, 40, 1.1)) {
                  return;
               }
            }
            if (distance < 4.2 && this.off(hunter) < 40) {
               this.waits = 0;
               this.act(THRUST);
               return;
            }
            ServerPlayer far = this.arm <= 0 && !this.flag(ARMLESS) ? this.far(5.5, 16) : null;
            if (far != null) {
               this.prey(far);
               this.act(ARM);
               return;
            }
            if (!this.flag(ARMLESS) && this.thrown < 3 && this.off <= 0 && distance > 5.5 && distance < 14 && this.hasLineOfSight(hunter)) {
               this.act(BREAK);
               return;
            }
         }
         // after a blow it gives ground and goes round, spear first
         if (this.gap > 0 && distance < 5.0 && this.aside(hunter, 5.0, 34, 1.0)) {
            return;
         }
         this.come(hunter, 2.6, 1.0, false);
      }

      @Override
      protected void play(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         switch (act) {
            case ARM -> {
               if (hunter != null && this.age < 18) {
                  this.face(hunter.getX(), hunter.getZ(), 14.0F);
               }
               if (this.age == 1) {
                  this.arm = 260;
                  this.sound(SoundEvents.COPPER_BREAK, 1.4F, 0.6F);
               }
               if (this.age == 11) {
                  // levered off at the shoulder with its own spear
                  this.grows = 130;
                  this.flag(ARMLESS, true);
                  this.sound(SoundEvents.SHIELD_BREAK, 1.6F, 1.0F);
                  this.sound(SoundEvents.CHAIN_BREAK, 1.4F, 1.4F);
                  Fx.shards(level, this.getX(), this.getY() + 1.9, this.getZ(), 16, 0.3, 0.3, 0xFFC24A);
               }
               if (this.age == 18) {
                  this.sound(SoundEvents.TRIDENT_THROW.value(), 1.6F, 0.8F);
                  Vec3 to = hunter == null || flat(this.getX(), this.getZ(), hunter) > 18 ? this.ahead(8) : hunter.position();
                  double x = to.x, y = Math.clamp(to.y, this.getY() - 1.0, this.getY() + 4.0), z = to.z, d = Math.hypot(x - this.getX(), z - this.getZ());
                  int state = (int)Math.round(d * 10) + 1000 * (int)Math.round((y - this.getY()) * 10 + 100);
                  this.stage.prop("arm", this.stage.x(this.getX()), this.stage.y(this.getY()), this.stage.z(this.getZ()), this.yawTo(x, z), state).passing(Floor16Shapes.ARM_FLIES + 60);
                  this.mark(x, y, z, 1.4, Floor16Shapes.ARM_FLIES, 1.0F, Floor16Fight.BLUE, () -> {
                     this.stage.sound(SoundEvents.COPPER_BULB_PLACE, this.stage.x(x), 0, this.stage.z(z), 2.0F, 0.6F);
                     this.stage.sound(SoundEvents.ANVIL_LAND, this.stage.x(x), 0, this.stage.z(z), 0.7F, 1.5F);
                     this.wounds(x, z, 1.4, Wounds.Kind.DENT);
                  });
               }
               if (this.age >= 36) {
                  this.done(34);
               }
            }
            case GUARD -> {
               if (this.age == 1) {
                  this.guard = 170;
                  this.sound(SoundEvents.COPPER_PLACE, 1.4F, 1.5F);
               }
               if (hunter != null) {
                  this.face(hunter.getX(), hunter.getZ(), 9.0F);
               }
               if (this.age >= 44) {
                  this.done(6);
               }
            }
            case RIPOSTE -> {
               if (hunter != null && this.age < 11) {
                  this.face(hunter.getX(), hunter.getZ(), 16.0F);
               }
               if (this.age == 5) {
                  this.sound(SoundEvents.AMETHYST_BLOCK_CHIME, 1.2F, 2.0F);
               }
               if (this.age >= 12 && this.age <= 14) {
                  // it steps in
                  this.slide(this.getYRot(), 0.5);
               }
               if (this.age == 14) {
                  this.sound(SoundEvents.TRIDENT_THROW.value(), 1.2F, 1.5F);
                  this.strike(4.0, 0, 1.3, 1.0F, null);
               }
               if (this.age >= 30) {
                  this.done(30);
               }
            }
            case THRUST -> {
               if (this.age == 1) {
                  this.sound(SoundEvents.COPPER_STEP, 1.4F, 0.7F);
               }
               if (hunter != null && this.age < 11) {
                  this.face(hunter.getX(), hunter.getZ(), 14.0F);
               }
               if (this.age == 9) {
                  this.sound(SoundEvents.AMETHYST_BLOCK_CHIME, 1.2F, 1.8F);
               }
               if (this.age == 15) {
                  this.lunge(0.34, 0.02);
               }
               if (this.age == 16) {
                  this.sound(SoundEvents.TRIDENT_THROW.value(), 1.0F, 1.3F);
                  this.strike(4.2, 0, 1.2, 1.1F, null);
               }
               if (this.age >= 32) {
                  this.done(28);
               }
            }
            case BROAD -> {
               if (this.age == 1) {
                  this.broad = 90;
                  this.sound(SoundEvents.COPPER_BREAK, 1.2F, 0.7F);
               }
               if (hunter != null && this.age < 12) {
                  this.face(hunter.getX(), hunter.getZ(), 10.0F);
               }
               if (this.age == 18) {
                  this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.2F, 1.2F);
                  this.strike(3.0, 200, 0, 0.9F, null);
               }
               if (this.age >= 34) {
                  this.done(40);
               }
            }
            default -> {
               if (this.age == 1) {
                  this.off = 120;
                  this.aim = this.getYRot();
               }
               if (hunter != null && this.age < 10) {
                  this.face(hunter.getX(), hunter.getZ(), 20.0F);
                  this.aim = this.getYRot();
               }
               if (this.age == 8) {
                  // off it comes, from its own shoulder
                  this.sound(SoundEvents.SHIELD_BREAK, 1.2F, 1.4F);
                  this.flag(GONE + this.thrown, true);
                  Fx.shards(level, this.getX(), this.getY() + 2, this.getZ(), 10, 0.3, 0.3, 0xFFC24A);
               }
               if (this.age <= 22 && this.age % 3 == 1) {
                  this.fight().lane(this.getX(), this.getY(), this.getZ(), this.age < 10 ? this.getYRot() : this.aim, 16, 1.0);
               }
               if (this.age == 22) {
                  this.thrown++;
                  this.sound(SoundEvents.TRIDENT_THROW.value(), 1.6F, 1.3F);
                  this.fight().shoot(this, "rod", this.getX(), this.getY(), this.getZ(), this.aim, 1.6, 16, 1.0, 0.9F);
               }
               if (this.age >= 36) {
                  this.done(30);
               }
            }
         }
      }

      @Override
      protected void fallen(ServerLevel level) {
         if (this.act() == SET) {
            this.sound(SoundEvents.COPPER_BREAK, 1.6F, 0.6F);
            this.sound(SoundEvents.SHIELD_BREAK, 1.2F, 0.7F);
         } else {
            this.sound(SoundEvents.LAVA_EXTINGUISH, 1.0F, 0.9F);
            this.leave("remains", 1, 110);
         }
      }
   }

   // ---------------------------------------------------------------- the mould

   /** Two halves of fireclay on a hinge. Once, between two blows of the hammer, it casts a Sprue, unless it is spoiled. */
   public static final class Mould extends Cast {
      public static final int CLAP = FIRST, POUR = FIRST + 1, CASTS = FIRST + 2, OPENS = FIRST + 3, SPOILT = FIRST + 4, JAMMED = FIRST + 5, SNATCH = FIRST + 6, TOPPLE = FIRST + 7, SPEWS = FIRST + 8;
      /** For its art: somebody is shut in it. */
      public static final int FULL = 0;
      private int awake, pour = 40, since, snatch = 60, topple = 50;
      private float aim;
      private boolean had, copied;
      private float taken;
      private boolean tried;

      public Mould(EntityType<? extends Mould> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "mould";
      }

      @Override
      protected boolean gold() {
         return false;
      }

      @Override
      protected int waking() {
         return 30;
      }

      @Override
      protected int dying() {
         return 50;
      }

      @Override
      protected void woken(ServerLevel level) {
         this.sound(SoundEvents.IRON_DOOR_OPEN, 1.6F, 0.4F);
      }

      @Override
      protected void always(ServerLevel level) {
         super.always(level);
         if (!this.asleep()) {
            this.awake++;
         }
         boolean full = this.act() == SNATCH && Holds.of(this) != null;
         if (this.flag(FULL) != full) {
            this.flag(FULL, full);
         }
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         this.pour--;
         this.snatch--;
         this.topple--;
         Floor16Fight fight = this.fight();
         if (!this.tried && fight.mode == Floor16Gold.BEATING && (this.awake > 200 || this.getHealth() < this.getMaxHealth() * 0.7F) && fight.time() < 30) {
            this.tried = true;
            this.since = fight.beats();
            this.taken = 0;
            this.act(CASTS);
            this.sound(SoundEvents.IRON_DOOR_CLOSE, 1.8F, 0.4F);
            return;
         }
         if (this.tickCount % 15 == 0 && !this.getNavigation().isDone()) {
            this.sound(SoundEvents.DECORATED_POT_PLACE, 1.6F, 0.5F);
         }
         if (this.gap <= 0) {
            if (distance < 3.4 && this.snatch <= 0 && this.off(hunter) < 50 && Holds.can(hunter)) {
               this.act(SNATCH);
               return;
            }
            if (distance < 3.3) {
               this.act(CLAP);
               return;
            }
            if (this.topple <= 0 && this.tickCount % 4 == 0 && distance > 3.8 && distance < 7.5 && Math.abs(hunter.getY() - this.getY()) < 1.5 && this.run(this.yawTo(hunter.getX(), hunter.getZ()), 4.5) >= 4) {
               this.act(TOPPLE);
               return;
            }
            ServerPlayer far = this.pour <= 0 ? this.far(3.5, 10) : null;
            if (far != null) {
               this.prey(far);
               this.act(POUR);
               return;
            }
         }
         this.come(hunter, 2.4, 1.0, false);
      }

      /** It opens on whoever it had shut on: out they go, and what was cast round them comes after. */
      private void spew(ServerPlayer player) {
         if (!this.isAlive() || this.act() != SNATCH) {
            return;
         }
         this.act(SPEWS);
         this.sound(SoundEvents.IRON_DOOR_OPEN, 2.0F, 0.6F);
         this.sound(SoundEvents.LAVA_POP, 1.8F, 0.6F);
         Holds.toss(this, player, 7.0, this.power(0.8F));
         Wounds.add(player, Wounds.Kind.BURN, this, 1);
      }

      /** Its whole height on the ground before it, from its foot on. */
      private void slam(ServerLevel level) {
         double a = Math.toRadians(this.aim), dx = -Math.sin(a), dz = Math.cos(a);
         for (ServerPlayer player : this.hunters(10)) {
            double x = player.getX() - this.getX(), z = player.getZ() - this.getZ(), along = x * dx + z * dz, side = Math.abs(x * dz - z * dx);
            if (along < -0.4 || along > 6.4 || side > 2.7 || Math.abs(player.getY() - this.getY()) > 2.5) {
               continue;
            }
            boolean under = along <= 5.1 && side <= 1.6;
            if (Fight.hurt(player, Fight.area(this), this.power(under ? 1.5F : 1.5F * Fight.SPLASH_SHARE))) {
               // out from under it, to the side they are on
               Fight.throwBack(player, this.getX() + dx * along, this.getZ() + dz * along, Fight.blocks(this) * (under ? 1.0 : 0.35), 0.36);
            }
         }
         for (int i = 1; i <= 4; i++) {
            Fx.shards(level, this.getX() + dx * i * 1.2, this.getY() + 0.3, this.getZ() + dz * i * 1.2, 10, 0.8, 0.3, Floor16Fight.BLUE);
         }
      }

      @Override
      protected void play(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         Floor16Fight fight = this.fight();
         switch (act) {
            case SNATCH -> {
               if (this.age == 1) {
                  this.snatch = 280;
                  this.had = false;
                  this.sound(SoundEvents.IRON_DOOR_OPEN, 1.8F, 0.7F);
                  this.sound(SoundEvents.LAVA_AMBIENT, 1.8F, 0.5F);
               }
               if (this.age == 13) {
                  this.sound(SoundEvents.AMETHYST_BLOCK_CHIME, 1.8F, 1.0F);
               }
               if (hunter != null && this.age < 19) {
                  this.face(hunter.getX(), hunter.getZ(), 5.0F);
               }
               if (this.age < 24 && this.age % 4 == 1) {
                  Vec3 at = this.ahead(1.9);
                  circle(level, at.x, this.getY() + 0.15, at.z, 1.6, Floor16Fight.BLUE, 16);
               }
               if (this.age >= 21 && this.age <= 24) {
                  this.slide(this.getYRot(), 0.28);
               }
               if (this.age == 25) {
                  this.sound(SoundEvents.IRON_DOOR_CLOSE, 2.0F, 0.4F);
                  boolean parried = this.strike(2.8, 90, 0, 0.5F, p -> {
                     if (!this.had && Holds.seize(this, p, 30, 0.1, 0.3, this::spew)) {
                        this.had = true;
                     } else {
                        this.away(p, 0.6F);
                     }
                  });
                  if (parried && !this.had && !Combat.staggered(this)) {
                     this.act(JAMMED);
                     return;
                  }
               }
               if (this.age > 25 && this.had) {
                  if (Holds.of(this) == null) {
                     // a friend has struck it open
                     this.act(JAMMED);
                     return;
                  }
                  if (this.age % 6 == 0) {
                     this.sound(SoundEvents.LAVA_POP, 1.4F, 0.6F + (this.age - 25) * 0.02F);
                  }
               }
               if (this.age >= (this.had ? 90 : 42)) {
                  this.done(46);
               }
            }
            case SPEWS -> {
               if (this.age == 14 && !this.copied) {
                  this.copied = true;
                  fight.copy(this);
                  this.sound(SoundEvents.SHIELD_BREAK, 1.2F, 1.2F);
               }
               if (this.age >= 42) {
                  this.done(40);
               }
            }
            case TOPPLE -> {
               if (this.age == 1) {
                  this.topple = 190;
                  this.aim = this.getYRot();
                  this.sound(SoundEvents.DECORATED_POT_STEP, 2.0F, 0.4F);
               }
               if (hunter != null && this.age <= 9) {
                  this.face(hunter.getX(), hunter.getZ(), 16.0F);
                  this.aim = this.getYRot();
               }
               if (this.age >= 3 && this.age < 28 && this.age % 3 == 0) {
                  fight.lane(this.getX(), this.getY(), this.getZ(), this.aim, 5.1, 3.2);
               }
               if (this.age == 20) {
                  this.sound(SoundEvents.IRON_DOOR_OPEN, 1.6F, 0.3F);
               }
               if (this.age == 28) {
                  this.sound(SoundEvents.HEAVY_CORE_PLACE, 2.4F, 0.4F);
                  this.sound(SoundEvents.MACE_SMASH_GROUND_HEAVY, 1.4F, 0.6F);
                  this.slam(level);
               }
               if (this.age >= 44 && this.age < 60) {
                  // it draws its foot up to where its head lies
                  this.slide(this.aim, 0.21);
                  if (this.age % 5 == 0) {
                     this.sound(SoundEvents.DECORATED_POT_PLACE, 1.6F, 0.5F);
                  }
               }
               if (this.age >= 66) {
                  this.done(30);
               }
            }
            case CLAP -> {
               if (this.age == 1) {
                  this.sound(SoundEvents.IRON_DOOR_OPEN, 1.8F, 0.4F);
               }
               if (this.age == 16) {
                  this.sound(SoundEvents.AMETHYST_BLOCK_CHIME, 1.6F, 1.4F);
               }
               if (hunter != null && this.age < 20) {
                  this.face(hunter.getX(), hunter.getZ(), 4.0F);
               }
               if (this.age == 26) {
                  this.sound(SoundEvents.HEAVY_CORE_PLACE, 2.0F, 0.6F);
                  this.sound(SoundEvents.DECORATED_POT_BREAK, 1.2F, 0.5F);
                  if (this.strike(3.4, 130, 0, 1.5F, p -> {
                     this.away(p, 1.5F);
                     Wounds.add(p, Wounds.Kind.DENT, this, 1);
                  }) && !Combat.staggered(this)) {
                     // it jams open on the parry
                     this.act(JAMMED);
                     return;
                  }
               }
               if (this.age >= 44) {
                  this.done(52);
               }
            }
            case JAMMED -> {
               if (this.age % 8 == 1) {
                  this.sound(SoundEvents.IRON_DOOR_CLOSE, 1.0F, 1.2F);
               }
               if (this.age >= 40) {
                  this.done(20);
               }
            }
            case POUR -> {
               if (this.age == 1) {
                  this.pour = 150;
                  this.sound(SoundEvents.DECORATED_POT_STEP, 1.8F, 0.4F);
                  this.sound(SoundEvents.LAVA_AMBIENT, 1.6F, 0.7F);
                  if (hunter != null) {
                     // it leans the way it looks: turned to them first, never after the rings are down
                     this.face(hunter.getX(), hunter.getZ(), 180.0F);
                  }
                  for (int i = 0; i < 3; i++) {
                     Vec3 at = this.ahead(2.2 + i * 3);
                     int ticks = 26 + i * 4;
                     double y = this.getY();
                     fight.spill(at.x, y, at.z, ticks, false, 1.5 * WIDER);
                     this.mark(at.x, y, at.z, 1.5, ticks, 1.2F, Floor16Fight.BLUE, () -> {
                        this.patch(at.x, y, at.z, 1.5 * WIDER, 60, false);
                        this.stage.sound(SoundEvents.LAVA_POP, this.stage.x(at.x), 0, this.stage.z(at.z), 1.6F, 0.6F);
                     });
                  }
               }
               if (this.age >= 52) {
                  this.done(50);
               }
            }
            case CASTS -> {
               if (this.age == 1) {
                  this.since = fight.beats();
                  this.taken = 0;
               }
               if (this.age % 20 == 0) {
                  this.sound(SoundEvents.LAVA_POP, 1.4F, 0.5F + this.age * 0.004F);
               }
               boolean blow = fight.beats() > this.since;
               if (this.taken >= this.getMaxHealth() * 0.35F / 2.5F) {
                  this.act(SPOILT);
                  fight.cast(this, false);
                  this.sound(SoundEvents.DECORATED_POT_BREAK, 2.0F, 0.5F);
                  this.sound(SoundEvents.LAVA_EXTINGUISH, 1.6F, 0.6F);
               } else if (blow && fight.time() > 4 || this.age > 220) {
                  this.act(OPENS);
                  this.sound(SoundEvents.IRON_DOOR_OPEN, 2.0F, 0.5F);
               }
            }
            case OPENS -> {
               if (this.age == 16) {
                  fight.cast(this, true);
               }
               if (this.age >= 40) {
                  this.done(30);
               }
            }
            default -> {
               if (this.age % 6 == 0) {
                  level.sendParticles(ParticleTypes.LAVA, this.getX(), this.getY() + 0.3, this.getZ(), 3, 0.8, 0, 0.8, 0);
               }
               if (this.age >= 40) {
                  this.done(20);
               }
            }
         }
      }

      @Override
      protected float open(DamageSource source) {
         if (this.act() == JAMMED) {
            return 1.5F;
         }
         if (this.act() == TOPPLE && this.age >= 28) {
            // on its face, its hinge up
            return 1.25F;
         }
         if (source.getEntity() instanceof ServerPlayer hunter && (this.act() == REST || this.act() == CASTS || this.act() == POUR) && this.off(hunter) < 90) {
            return 0.75F;
         }
         return 1.0F;
      }

      @Override
      public boolean hurt(DamageSource source, float amount) {
         float before = this.getHealth();
         boolean hurt = super.hurt(source, amount);
         if (hurt && this.act() == CASTS) {
            this.taken += Math.max(0, before - this.getHealth());
         }
         return hurt;
      }

      /** It is not stopped half way in a casting: it is spoiled, or it is not. */
      @Override
      protected boolean canReel() {
         return super.canReel() && this.act() != CASTS && this.act() != OPENS && this.act() != SPOILT;
      }

      @Override
      protected void fallen(ServerLevel level) {
         this.sound(SoundEvents.IRON_DOOR_CLOSE, 2.0F, 0.4F);
         this.stage.after(16, () -> this.stage.sound(SoundEvents.HEAVY_CORE_PLACE, this.stage.x(this.getX()) - 1, 0, this.stage.z(this.getZ()), 2.0F, 0.6F));
         this.stage.after(28, () -> this.stage.sound(SoundEvents.HEAVY_CORE_PLACE, this.stage.x(this.getX()) + 1, 0, this.stage.z(this.getZ()), 2.0F, 0.5F));
      }
   }

   // ---------------------------------------------------------------- the refused

   /** A giant of refused crowns. It is cold gold and fears the molten. */
   public static final class Refused extends Cast {
      public static final int LONG = FIRST, HOOPS = FIRST + 1, DOWNFALL = FIRST + 2, ANVILS = FIRST + 3, SCATTER = FIRST + 4;
      /** For its art: the left or right fore arm has fallen off; it strikes with the left; it stands in molten gold; it throws a second anvil. */
      public static final int NO_LEFT = 0, NO_RIGHT = 1, LEFT = 2, SAGS = 3, HOOPLESS = 4, TWICE = 5;
      private int hoops = 60, down = 60, anvils = 90, scatter = 140, burnt, singed;
      private float aim;
      private ServerPlayer mark;
      private Vec3 to;

      public Refused(EntityType<? extends Refused> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "refused";
      }

      @Override
      protected boolean gold() {
         return false;
      }

      @Override
      protected int waking() {
         return 32;
      }

      @Override
      protected int dying() {
         return 60;
      }

      @Override
      protected double content() {
         return 6.0;
      }

      /** As it stands up, its notch is turned to whoever is nearest. */
      void lookAtHunter() {
         ServerPlayer hunter = this.nearest();
         if (hunter != null) {
            this.face(hunter.getX(), hunter.getZ(), 180.0F);
         }
      }

      /** Its crowns are on their way over the floor: there is nothing here to strike. */
      private boolean strewn() {
         return this.act() == SCATTER && this.age >= 20 && this.age < 40;
      }

      @Override
      protected boolean untouched(DamageSource source) {
         return this.strewn() || super.untouched(source);
      }

      @Override
      protected boolean canReel() {
         return super.canReel() && this.act() != SCATTER;
      }

      @Override
      public boolean isPushable() {
         return !this.strewn() && super.isPushable();
      }

      /** Narrow as it is, it is a heavy one: it does not leave anybody behind it. */
      @Override
      protected boolean kicks() {
         return this.act() != SCATTER;
      }

      /** A place beside this hunter for the crowns to gather: dry, free, and with a free way to it. */
      private Vec3 spot(ServerPlayer hunter) {
         double from = this.random.nextDouble() * Math.PI * 2;
         for (int i = 0; i < 9; i++) {
            double a = from + i * Math.PI * 2 / 9, x = hunter.getX() + Math.cos(a) * 3.2, z = hunter.getZ() + Math.sin(a) * 3.2, d = Math.hypot(x - this.getX(), z - this.getZ());
            if (d < 5 || d > 18 || Floor16Gold.river(this.stage.x(x), this.stage.z(z), Floor16Gold.HALF + 1.2) || !this.clear(x, z)) {
               continue;
            }
            boolean way = true;
            for (double k = 1; k < d && way; k++) {
               way = Floor16Room.Ways.free(this.stage.x(this.getX() + (x - this.getX()) * k / d), this.stage.z(this.getZ() + (z - this.getZ()) * k / d));
            }
            if (way) {
               return new Vec3(x, this.stage.middle.getY() + 0.05, z);
            }
         }
         return null;
      }

      private int lost() {
         return (this.flag(NO_LEFT) ? 1 : 0) + (this.flag(NO_RIGHT) ? 1 : 0);
      }

      @Override
      protected void always(ServerLevel level) {
         super.always(level);
         if (this.asleep() || this.stage == null) {
            return;
         }
         if (this.flag(HOOPLESS) && this.act() != HOOPS) {
            this.flag(HOOPLESS, false);
         }
         boolean hot = this.molten() && !this.strewn();
         if (this.flag(SAGS) != hot) {
            this.flag(SAGS, hot);
         }
         if (hot && this.act() != WAKE && ++this.singed % 20 == 0) {
            this.sound(SoundEvents.LAVA_EXTINGUISH, 1.6F, 0.5F);
            level.sendParticles(ParticleTypes.LAVA, this.getX(), this.getY() + 0.5, this.getZ(), 10, 0.7, 0.2, 0.7, 0);
            if (this.burnt < 10) {
               this.burnt++;
               this.stage.hurt(this, 0.03F);
            }
         }
         float left = this.getHealth() / this.getMaxHealth();
         if (this.isAlive() && (left <= 0.6F && this.lost() == 0 || left <= 0.3F && this.lost() == 1)) {
            // the arm it struck with last falls apart for good
            boolean leftOne = this.flag(LEFT) && !this.flag(NO_LEFT) || this.flag(NO_RIGHT);
            this.flag(leftOne ? NO_LEFT : NO_RIGHT, true);
            this.sound(SoundEvents.CHAIN_BREAK, 2.4F, 0.8F);
            this.sound(SoundEvents.COPPER_BREAK, 2.0F, 1.2F);
            Vec3 side = this.ahead(1).subtract(this.position()).yRot((float)(leftOne ? Math.PI / 2 : -Math.PI / 2)).scale(1.4);
            this.stage.prop("spill", this.stage.x(this.getX() + side.x), this.stage.y(this.getY()), this.stage.z(this.getZ() + side.z), this.yBodyRot, 5).passing(100);
         }
      }

      private boolean crosses(ServerPlayer hunter, boolean set) {
         double x = this.stage.x(this.getX()), z = this.stage.z(this.getZ()), hx = this.stage.x(hunter.getX()) - x, hz = this.stage.z(hunter.getZ()) - z;
         int n = Math.max(1, (int)Math.hypot(hx, hz));
         for (int i = 1; i < n; i++) {
            double px = x + hx * i / n, pz = z + hz * i / n;
            if (Floor16Gold.river(px, pz, Floor16Gold.HALF) && !Floor16Room.bridge(px, pz) && this.fight().set(Floor16Gold.nearest(px, pz)) == set) {
               return true;
            }
         }
         return false;
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         this.hoops--;
         this.down--;
         this.anvils--;
         this.scatter--;
         if (this.tickCount % 12 == 0 && !this.getNavigation().isDone()) {
            this.sound(SoundEvents.CHAIN_PLACE, 1.6F, 1.5F);
            this.sound(SoundEvents.COPPER_STEP, 1.6F, 0.7F);
         }
         double reach = 7.5 - 1.5 * this.lost();
         if (this.gap <= 0) {
            if (distance < 4.2 && this.down <= 0) {
               this.act(DOWNFALL);
               return;
            }
            ServerPlayer far = this.anvils <= 0 || this.scatter <= 0 ? this.far(7, 20) : null;
            if (far != null && this.scatter <= 0) {
               this.to = this.spot(far);
               if (this.to != null) {
                  this.prey(far);
                  this.act(SCATTER);
                  return;
               }
               this.scatter = 40;
            }
            if (far != null && this.anvils <= 0) {
               this.prey(far);
               this.act(ANVILS);
               return;
            }
            if (distance > 5.5 && distance < 15 && this.hoops <= 0 && this.hasLineOfSight(hunter)) {
               this.act(HOOPS);
               return;
            }
            if (distance < reach - 0.4 && this.hasLineOfSight(hunter)) {
               this.flag(LEFT, this.flag(NO_RIGHT) || !this.flag(NO_LEFT) && !this.flag(LEFT));
               this.act(LONG);
               return;
            }
         }
         boolean in = this.river() != null;
         if (in) {
            // out again, by the shortest way; on the skin it feels for every step
            if (this.tickCount % 6 == 0 || this.getNavigation().isDone()) {
               this.getNavigation().moveTo(hunter, this.molten() ? 0.75 : 0.45);
            }
            return;
         }
         boolean bridge = distance < 20 && this.crosses(hunter, true) && !this.crosses(hunter, false);
         if (bridge) {
            // the gold is set and they stand beyond it: it takes the short way
            if (this.tickCount % 6 == 0 || this.getNavigation().isDone()) {
               this.getNavigation().moveTo(hunter, 1.0);
            }
            return;
         }
         this.come(hunter, 3.4, 1.0, this.crosses(hunter, false) || this.crosses(hunter, true) || distance > 9);
      }

      @Override
      protected void play(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         switch (act) {
            case ANVILS -> {
               if (this.age == 1) {
                  this.anvils = 230;
                  this.mark = hunter;
                  // one for each arm it still has
                  this.flag(TWICE, this.lost() == 0);
               }
               int turn = this.flag(TWICE) && this.age > 30 ? 30 : 0, t = this.age - turn;
               if (turn > 0 && t == 1) {
                  // the second is for somebody else, if anybody else is there
                  ServerPlayer first = this.mark;
                  this.mark = this.hunters(24).stream().filter(p -> p != first && flat(this.getX(), this.getZ(), p) > 3 && this.hasLineOfSight(p)).findAny().orElse(first);
               }
               ServerPlayer at = this.mark != null && Fight.fair(this.mark) && this.mark.level() == level ? this.mark : hunter;
               if (t == 1) {
                  this.sound(SoundEvents.CHAIN_PLACE, 1.8F, 0.8F);
               }
               if (t == 9) {
                  this.sound(SoundEvents.ANVIL_PLACE, 1.4F, 0.6F);
               }
               if (at != null && t < 14) {
                  this.face(at.getX(), at.getZ(), 14.0F);
               }
               if (t == 14) {
                  this.to = at == null || flat(this.getX(), this.getZ(), at) > 24 ? this.ahead(9) : at.position();
                  int ticks = 14 + (int)Math.ceil(Math.max(6.0, Math.hypot(this.to.x - this.getX(), this.to.z - this.getZ()) / 1.1));
                  this.markExactly(this.to.x, this.to.y, this.to.z, 2.2, ticks, 0.0F, Floor16Fight.BLUE, null);
               }
               if (t == 28 && this.to != null) {
                  this.sound(SoundEvents.CHAIN_BREAK, 2.0F, 0.9F);
                  this.sound(SoundEvents.TRIDENT_THROW.value(), 1.8F, 0.5F);
                  Vec3 hand = this.ahead(2.0).add(0, 5.4, 0);
                  Fight.hurl(this, hand, this.to, Blocks.ANVIL.defaultBlockState(), 1.5F, this.power(1.3F), 2.2, Wounds.Kind.DENT).landed = where -> level.playSound(null, where.x, where.y, where.z, SoundEvents.ANVIL_LAND, net.minecraft.sounds.SoundSource.HOSTILE, 2.0F, 0.7F);
               }
               if (this.age >= (this.flag(TWICE) ? 78 : 48)) {
                  this.mark = null;
                  this.done(40);
               }
            }
            case SCATTER -> {
               if (this.age == 1) {
                  this.scatter = 330;
                  this.sound(SoundEvents.CHAIN_BREAK, 2.4F, 0.8F);
                  if (this.to == null) {
                     this.to = this.position();
                  }
               }
               if (this.age < 18 && this.age % 3 == 0) {
                  this.sound(SoundEvents.COPPER_BULB_PLACE, 1.6F, 1.6F - this.age * 0.04F);
               }
               if (this.age == 18) {
                  double d = Math.hypot(this.to.x - this.getX(), this.to.z - this.getZ());
                  this.stage.prop("flock", this.stage.x(this.getX()), this.stage.y(this.getY()), this.stage.z(this.getZ()), this.yawTo(this.to.x, this.to.z), (int)Math.round(d * 10)).passing(44);
               }
               if (this.age == 22) {
                  // where they gather they come down all together
                  this.mark(this.to.x, this.to.y, this.to.z, 2.2, 25, 1.2F, Floor16Fight.BLUE, () -> {
                     this.sound(SoundEvents.ANVIL_LAND, 1.8F, 1.4F);
                     this.sound(SoundEvents.CHAIN_PLACE, 2.4F, 0.6F);
                  });
               }
               if (this.age >= 20 && this.age < 42 && this.age % 3 == 0) {
                  this.level().playSound(null, this.to.x, this.to.y, this.to.z, SoundEvents.CHAIN_STEP, net.minecraft.sounds.SoundSource.HOSTILE, 1.8F, 0.8F + (this.age - 20) * 0.03F);
               }
               if (this.age == 30) {
                  this.teleportTo(this.to.x, this.to.y, this.to.z);
                  this.setDeltaMovement(Vec3.ZERO);
                  this.fallDistance = 0;
                  if (hunter != null) {
                     this.face(hunter.getX(), hunter.getZ(), 180.0F);
                  }
               }
               if (this.age >= 68) {
                  this.done(24);
               }
            }
            case LONG -> {
               if (this.age == 1 || this.age == 6 || this.age == 11) {
                  this.sound(SoundEvents.CHAIN_PLACE, 1.8F, 1.5F - this.age * 0.04F);
               }
               if (this.age == 12) {
                  this.sound(SoundEvents.AMETHYST_BLOCK_CHIME, 1.8F, 1.5F);
               }
               if (hunter != null && this.age < 15) {
                  this.face(hunter.getX(), hunter.getZ(), 10.0F);
               }
               if (this.age == 20) {
                  this.sound(SoundEvents.CHAIN_BREAK, 2.2F, 1.2F);
                  this.sound(SoundEvents.TRIDENT_THROW.value(), 1.4F, 0.6F);
                  this.strike(7.5 - 1.5 * this.lost(), 0, 1.8, 1.4F, null);
               }
               if (this.age >= 42) {
                  this.done(23);
               }
            }
            case HOOPS -> {
               if (this.age == 1) {
                  this.hoops = 150;
                  this.aim = this.getYRot();
                  this.sound(SoundEvents.CHAIN_PLACE, 1.8F, 1.2F);
               }
               if (hunter != null && this.age < 9) {
                  this.face(hunter.getX(), hunter.getZ(), 24.0F);
                  this.aim = this.getYRot();
               }
               if (this.age <= 24 && this.age % 3 == 1) {
                  for (int i = -1; i <= 1; i++) {
                     this.fight().lane(this.getX(), this.getY(), this.getZ(), (this.age < 9 ? this.getYRot() : this.aim) + i * 24, 16, 1.1);
                  }
               }
               if (this.age == 24) {
                  this.flag(HOOPLESS, true);
                  this.sound(SoundEvents.COPPER_BULB_PLACE, 2.0F, 0.8F);
                  for (int i = -1; i <= 1; i++) {
                     this.fight().shoot(this, "hoop", this.getX(), this.getY(), this.getZ(), this.aim + i * 24, 0.8, 16, 1.1, 0.8F);
                  }
               }
               if (this.age >= 42) {
                  this.flag(HOOPLESS, false);
                  this.done(45);
               }
            }
            default -> {
               double wide = 3.6 - (this.lost() == 2 ? 1.5 : 0);
               if (this.age == 1) {
                  this.down = 170;
                  this.mark(this.getX(), this.getY(), this.getZ(), wide, 32, 1.6F, Floor16Fight.BLUE, () -> {
                     this.sound(SoundEvents.ANVIL_LAND, 2.0F, 1.3F);
                     this.sound(SoundEvents.CHAIN_BREAK, 2.4F, 0.7F);
                  });
               }
               if (this.age < 32 && this.age % 4 == 1) {
                  this.sound(SoundEvents.CHAIN_PLACE, 1.6F, 0.8F + this.age * 0.03F);
               }
               if (this.age >= 72) {
                  this.done(40);
               }
            }
         }
      }

      @Override
      protected float open(DamageSource source) {
         return this.flag(SAGS) ? 1.25F : 1.0F;
      }

      @Override
      protected void fallen(ServerLevel level) {
         this.sound(SoundEvents.CHAIN_BREAK, 3.0F, 0.6F);
         this.sound(SoundEvents.COPPER_BREAK, 2.4F, 0.8F);
         this.stage.prop("spill", this.stage.x(this.getX()), this.stage.y(this.getY()), this.stage.z(this.getZ()), this.yBodyRot, 18).passing(160);
         for (int i = 0; i < 8; i++) {
            float pitch = 1.0F + Mth.sin(i * 2.0F) * 0.3F;
            this.stage.after(4 + i * 5, () -> this.stage.sound(SoundEvents.COPPER_BULB_PLACE, this.stage.x(this.getX()), 0, this.stage.z(this.getZ()), 1.8F, pitch));
         }
      }
   }
}
