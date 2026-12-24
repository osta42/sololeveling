package com.sololeveling;

import java.util.function.Consumer;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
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
            if (player.hurt(this.damageSources().mobAttack(this), this.power(power))) {
               player.knockback(0.5, this.getX() - player.getX(), this.getZ() - player.getZ());
               if (hit != null) {
                  hit.accept(player);
                  player.hurtMarked = true;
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
      public static final int SLOP = FIRST, DRAG = FIRST + 1;
      /** For its art: it is down in the gold and moving. */
      public static final int SWIMS = 0;
      private int bouts, swim, back, slop;
      private double tx, tz;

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
         if (this.gap <= 0 && this.slop <= 0 && distance > 4 && distance < 12 && this.hasLineOfSight(hunter)) {
            this.bouts++;
            this.act(SLOP);
            return;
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
         this.come(hunter, 2.2, quick, false);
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
         if (act == SLOP) {
            if (this.age == 1) {
               this.slop = 90;
               this.sound(SoundEvents.MAGMA_CUBE_SQUISH, 1.6F, 0.5F);
               {
                  Vec3 to = hunter != null ? hunter.position() : this.ahead(5);
                  double x = to.x, y = Math.max(to.y, this.stage.middle.getY() - 0.4), z = to.z;
                  this.fight().spill(x, y, z, 16, true, 1.4);
                  this.mark(x, y, z, 1.4, 16, 0.6F, Floor16Fight.BLUE, () -> {
                     this.patch(x, y, z, 1.4, 60, false);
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
      public static final int THRUST = FIRST, BROAD = FIRST + 1, BREAK = FIRST + 2;
      /** For its art: rod 0, 1 or 2 is broken off. */
      public static final int GONE = 1;
      private int thrown, broad, off = 60;
      private float aim;

      public Sprue(EntityType<? extends Sprue> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return this.act() == SET ? "sprue_set" : "sprue";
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
         if (this.tickCount % 11 == 0 && !this.getNavigation().isDone()) {
            this.sound(SoundEvents.COPPER_STEP, 0.7F, 1.3F);
         }
         if (this.gap <= 0) {
            if (distance < 2.9 && this.broad <= 0) {
               this.act(BROAD);
               return;
            }
            if (distance < 4.2 && this.off(hunter) < 40) {
               this.act(THRUST);
               return;
            }
            if (this.thrown < 3 && this.off <= 0 && distance > 5.5 && distance < 14 && this.hasLineOfSight(hunter)) {
               this.act(BREAK);
               return;
            }
         }
         this.come(hunter, 2.6, 1.0, false);
      }

      @Override
      protected void play(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         switch (act) {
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
                  this.strike(3.0, 200, 0, 0.9F, p -> {
                     Vec3 out = p.position().subtract(this.position()).multiply(1, 0, 1).normalize().scale(0.6);
                     p.setDeltaMovement(out.x, 0.3, out.z);
                  });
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
      public static final int CLAP = FIRST, POUR = FIRST + 1, CASTS = FIRST + 2, OPENS = FIRST + 3, SPOILT = FIRST + 4, JAMMED = FIRST + 5;
      private int awake, pour = 40, since;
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
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         this.pour--;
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
            if (distance < 3.3) {
               this.act(CLAP);
               return;
            }
            if (this.pour <= 0 && distance < 10 && distance > 3.5) {
               this.act(POUR);
               return;
            }
         }
         this.come(hunter, 2.4, 1.0, false);
      }

      @Override
      protected void play(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         Floor16Fight fight = this.fight();
         switch (act) {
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
                  if (this.strike(3.4, 130, 0, 1.9F, null) && !Combat.staggered(this)) {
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
                     fight.spill(at.x, y, at.z, ticks, false, 1.5);
                     this.mark(at.x, y, at.z, 1.5, ticks, 1.2F, Floor16Fight.BLUE, () -> {
                        this.patch(at.x, y, at.z, 1.5, 60, false);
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
      public static final int LONG = FIRST, HOOPS = FIRST + 1, DOWNFALL = FIRST + 2;
      /** For its art: the left or right fore arm has fallen off; it strikes with the left; it stands in molten gold. */
      public static final int NO_LEFT = 0, NO_RIGHT = 1, LEFT = 2, SAGS = 3, HOOPLESS = 4;
      private int hoops = 60, down = 60, burnt, singed;
      private float aim;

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

      private int lost() {
         return (this.flag(NO_LEFT) ? 1 : 0) + (this.flag(NO_RIGHT) ? 1 : 0);
      }

      @Override
      protected void always(ServerLevel level) {
         super.always(level);
         if (this.asleep() || this.stage == null) {
            return;
         }
         boolean hot = this.molten();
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
                  this.mark(this.getX(), this.getY(), this.getZ(), wide, 32, 2.4F, Floor16Fight.BLUE, () -> {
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
