package com.sololeveling;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** The four machines of floor 6 (docs/floors/06-pump-house.md, 6). Every blow of theirs lands on a lub of {@link Floor06Pump}. */
public final class Floor06Machines {
   /** Told to the art: its valves stand open whatever the beat. */
   public static final int GAPING = 0;
   /** What is left of a hunter's blow while the valves are shut. */
   private static final float HIDE = 0.8F;

   private Floor06Machines() {
   }

   // ---------------------------------------------------------------- what they share

   public abstract static class Machine extends FloorMob {
      /** Where it stands guard. */
      Vec3 post;

      Machine(EntityType<? extends Machine> type, Level level) {
         super(type, level);
      }

      Floor06Pump pump() {
         return ((Floor06)this.stage.plan).pump;
      }

      /**
       * Begins an attack whose blow lands this many ticks on, if that is a lub; false if it is not yet time. Its art is
       * told the length of the warning by {@link #form}.
       */
      boolean begin(int act, int ticks) {
         if (!this.pump().fits(ticks)) {
            return false;
         }
         this.form(ticks);
         this.act(act);
         return true;
      }

      @Override
      public void show(int act) {
         this.form(24);
         super.show(act);
      }

      int heavy() {
         return this.pump().period();
      }

      /** The blow lands now: on a lub, and never sooner than the hunter was promised. */
      boolean lands(int least) {
         return this.age >= Math.min(least, this.form()) && this.pump().lub();
      }

      void rest(int beats) {
         this.done(beats * this.pump().period() - this.pump().period() / 2);
      }

      /** Thrown out of what it was doing. */
      void jolt() {
         if (this.canReel()) {
            this.clearFloor();
            this.act(REEL);
         }
      }

      boolean gaping() {
         return this.flag(GAPING);
      }

      @Override
      public boolean hurt(DamageSource source, float amount) {
         if (!this.level().isClientSide && this.stage != null && source.getEntity() instanceof ServerPlayer hunter) {
            Floor06 floor = (Floor06)this.stage.plan;
            if (floor.thinned.getOrDefault(hunter.getUUID(), 0L) > this.level().getGameTime()) {
               amount *= Floor06.THINNED;
            }
            // "Valves": the hide takes a fifth off every blow; with the valves up it takes nothing
            if (!this.gaping() && !floor.pump.open()) {
               amount *= HIDE;
            }
         }
         float before = this.getHealth();
         boolean hit = super.hurt(source, amount);
         if (hit && !this.level().isClientSide && source.getEntity() instanceof ServerPlayer) {
            this.struck((before - this.getHealth()) / this.getMaxHealth());
         }
         return hit;
      }

      /** A hunter's blow took this share of its health. */
      void struck(float share) {
      }

      /** Something to stand on here, no more than a step up or down. */
      boolean footing(double x, double z) {
         for (int dy = 1; dy >= -2; dy--) {
            BlockPos at = BlockPos.containing(x, this.getY() + dy - 0.2, z);
            if (!this.level().getBlockState(at).getCollisionShape(this.level(), at).isEmpty()) {
               return true;
            }
         }
         return false;
      }

      boolean sees(ServerPlayer hunter, double high) {
         return this.level().clip(new ClipContext(this.position().add(0, high, 0), hunter.position().add(0, 1, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this)).getType() == HitResult.Type.MISS;
      }

      /** Pushes a hunter flat along the ground: a third of it beside a drop, nothing in the air. */
      static void push(Machine by, ServerPlayer hunter, double x, double z, double force) {
         if (!hunter.onGround()) {
            force *= 0.35;
         }
         double l = Math.max(0.01, Math.hypot(x, z));
         hunter.setDeltaMovement(x / l * force, 0.16, z / l * force);
         hunter.hurtMarked = true;
      }

      /** Keeps to its post: false if it is to walk home first. */
      boolean guard(double reach) {
         if (this.post != null && this.distanceToSqr(this.post) > reach * reach) {
            if (this.tickCount % 10 == 0) {
               this.getNavigation().moveTo(this.post.x, this.post.y, this.post.z, 1.0);
            }
            return false;
         }
         return true;
      }
   }

   // ---------------------------------------------------------------- the Spigot

   public static final class Spigot extends Machine {
      public static final int SPURT = FIRST, BURST = FIRST + 1;
      private Vec3 bolt, way;
      private boolean fired;

      public Spigot(EntityType<? extends Spigot> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "spigot";
      }

      @Override
      protected int waking() {
         return 14;
      }

      @Override
      protected int dying() {
         return 30;
      }

      @Override
      public void knockback(double strength, double x, double z) {
         super.knockback(strength * 2.0, x, z);
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         this.getNavigation().stop();
         this.face(hunter.getX(), hunter.getZ(), 20.0F);
         if (this.pump().lub() && this.onGround()) {
            this.hop(hunter, distance);
            return;
         }
         if (this.gap > 0 || Math.abs(hunter.getY() - this.getY()) > 6.0) {
            return;
         }
         if (distance < 2.6 && (this.getHealth() < this.getMaxHealth() * 0.6F || (this.getId() + this.tickCount / 40) % 3 == 0)) {
            if (this.begin(BURST, Math.max(24, this.heavy()))) {
               return;
            }
         }
         if (distance > 2.0 && distance < 10.5 && this.sees(hunter, 0.8)) {
            this.begin(SPURT, this.pump().light());
         }
      }

      /** One hop to a beat, along the way there, never over an edge. */
      private void hop(ServerPlayer hunter, double distance) {
         double dx = hunter.getX() - this.getX(), dz = hunter.getZ() - this.getZ();
         boolean back = distance < 4.0 && this.getHealth() > this.getMaxHealth() * 0.6F, stay = distance >= 5.0 && distance <= 8.0;
         if (back || stay) {
            // away, or round
            double t = dx;
            dx = back ? -dx : (this.getId() & 1) == 0 ? dz : -dz;
            dz = back ? -dz : (this.getId() & 1) == 0 ? -t : t;
         } else {
            Path path = this.getNavigation().createPath(hunter, 1);
            if (path != null && !path.isDone()) {
               Vec3 next = path.getEntityPosAtNode(this, Math.min(path.getNodeCount() - 1, path.getNextNodeIndex() + 2));
               dx = next.x - this.getX();
               dz = next.z - this.getZ();
            }
         }
         double l = Math.max(0.01, Math.hypot(dx, dz));
         dx /= l;
         dz /= l;
         double far = 2.5;
         if (!this.footing(this.getX() + dx * 3.0, this.getZ() + dz * 3.0) || !this.footing(this.getX() + dx * 1.6, this.getZ() + dz * 1.6)) {
            far = this.footing(this.getX() + dx * 1.2, this.getZ() + dz * 1.2) ? 0.9 : 0.0;
         }
         this.setDeltaMovement(dx * far * 0.155, 0.36, dz * far * 0.155);
         this.hasImpulse = true;
         this.sound(SoundEvents.COPPER_BULB_TURN_ON, 0.8F, 1.2F);
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         if (act == SPURT) {
            if (this.bolt != null) {
               this.fly(level);
               return;
            }
            if (this.fired) {
               // the tap comes down again
               if (this.age >= this.form() + 11) {
                  this.rest(3);
               }
               return;
            }
            if (hunter != null && this.age < this.form() - 3) {
               this.face(hunter.getX(), hunter.getZ(), 16.0F);
               this.way = hunter.position().add(0, 0.9, 0);
            }
            if (this.age == 1) {
               this.sound(SoundEvents.BREEZE_INHALE, 0.6F, 1.7F);
            }
            if (this.age % 3 == 0) {
               Vec3 lip = this.ahead(0.75);
               level.sendParticles(ParticleTypes.WITCH, lip.x, this.getY() + 0.75, lip.z, 2, 0.05, 0.05, 0.05, 0.0);
            }
            if (this.lands(12)) {
               this.fired = true;
               this.bolt = this.ahead(0.8).add(0, 0.7, 0);
               Vec3 to = this.way == null ? this.ahead(5) : this.way;
               this.way = to.subtract(this.bolt).normalize();
               this.sound(SoundEvents.BREEZE_SHOOT, 1.0F, 1.6F);
            }
            return;
         }
         // it squats and whistles, and the ring goes where it goes
         if (this.age == 1) {
            this.sound(SoundEvents.BREEZE_SLIDE, 1.2F, 1.8F);
         }
         if (this.age % 3 == 0) {
            circle(level, this.getX(), this.getY() + 0.15, this.getZ(), 2.5, 0xFF7A2A, 22);
            level.sendParticles(ParticleTypes.CLOUD, this.getX(), this.getY() + 1.3, this.getZ(), 2, 0.1, 0.0, 0.1, 0.06);
         }
         if (this.age % 6 == 0) {
            this.sound(SoundEvents.NOTE_BLOCK_FLUTE.value(), 0.7F, 1.2F + 0.8F * this.age / Math.max(1, this.form()));
         }
         if (this.lands(20)) {
            this.sound(SoundEvents.GLASS_BREAK, 2.0F, 0.6F);
            this.sound(SoundEvents.WIND_CHARGE_BURST.value(), 1.6F, 0.8F);
            Fx.ring(level, this.getX(), this.getY() + 0.3, this.getZ(), 0xB060FF);
            Fx.shards(level, this.getX(), this.getY() + 0.8, this.getZ(), 70, 0.9, 0.7, 0xB060FF);
            for (ServerPlayer player : this.hunters(6.0)) {
               if (flat(this.getX(), this.getZ(), player) <= 2.7 && Math.abs(player.getY() - this.getY()) < 2.5) {
                  this.burnt(player, 1.4F);
               }
            }
            this.roomHurt(this.getMaxHealth() * 20.0F);
         }
      }

      private void fly(ServerLevel level) {
         for (int i = 0; i < 3; i++) {
            Vec3 next = this.bolt.add(this.way.scale(0.45));
            if (level.clip(new ClipContext(this.bolt, next, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this)).getType() != HitResult.Type.MISS || next.distanceToSqr(this.position()) > 121.0) {
               this.bolt = null;
               Fx.shards(level, next.x, next.y, next.z, 8, 0.2, 0.2, 0xA060FF);
               return;
            }
            this.bolt = next;
            Fx.motes(level, next.x, next.y, next.z, 2, 0.05, 0.0, 0xC9A2FF);
            level.sendParticles(ParticleTypes.WITCH, next.x, next.y, next.z, 1, 0.03, 0.03, 0.03, 0.0);
            for (ServerPlayer player : this.hunters(16.0)) {
               if (player.getBoundingBox().inflate(0.35).contains(next)) {
                  this.burnt(player, 0.6F);
                  Fx.shards(level, next.x, next.y, next.z, 14, 0.3, 0.3, 0xA060FF);
                  this.bolt = null;
                  return;
               }
            }
         }
      }

      @Override
      protected void act(int act) {
         this.bolt = null;
         this.fired = false;
         super.act(act);
      }
   }

   // ---------------------------------------------------------------- the Turncock

   public static final class Turncock extends Machine {
      public static final int LUBDUB = FIRST, PROD = FIRST + 1, FORCE = FIRST + 2;
      private int blows, next;
      private long forceAfter;
      private float slipped;
      private Vec3 plate;

      public Turncock(EntityType<? extends Turncock> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "turncock";
      }

      @Override
      protected int waking() {
         return 24;
      }

      @Override
      protected int dying() {
         return 70;
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         this.stalk(hunter, 3.0, 1.0);
         if (distance < 8.0) {
            this.face(hunter.getX(), hunter.getZ(), 9.0F);
         }
         if (this.gap > 0 || Math.abs(hunter.getY() - this.getY()) > 2.5) {
            return;
         }
         if (level.getGameTime() >= this.forceAfter && this.pump().vents) {
            Vec3 at = this.beside(hunter);
            if (at != null && this.begin(FORCE, Math.max(24, this.heavy()))) {
               this.plate = at;
               this.slipped = 0.0F;
               this.forceAfter = level.getGameTime() + 8L * this.heavy();
               this.mark(at.x, at.y, at.z, 2.0, this.form(), 0.9F, 0xFF9A3C, () -> {
                  this.pump().steam(at, true);
                  this.pump().scald(at);
               });
               return;
            }
         }
         int light = this.pump().light();
         if (this.next == 0 && distance < 3.9 && this.pump().fits(light) && this.pump().claim(hunter, light)) {
            this.blows = 0;
            this.begin(LUBDUB, light);
         } else if (this.next == 1 && distance < 6.0 && this.pump().fits(Math.max(20, this.heavy())) && this.pump().claim(hunter, Math.max(20, this.heavy()))) {
            this.blows = 0;
            this.begin(PROD, Math.max(20, this.heavy()));
         } else if (this.next == 1 && distance > 7.0) {
            this.next = 0;
         }
      }

      /** A vent within reach of its key with the hunter on it. */
      private Vec3 beside(ServerPlayer hunter) {
         for (int i = 0; i < 14; i++) {
            Vec3 at = this.pump().vent(i);
            if (at.distanceToSqr(this.position()) < 16.0 && at.distanceToSqr(this.position()) > 1.5 && at.distanceToSqr(hunter.position()) < 7.0) {
               return at;
            }
         }
         return null;
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         if (act == FORCE) {
            if (this.plate != null) {
               this.face(this.plate.x, this.plate.z, 12.0F);
            }
            if (this.age % 7 == 1) {
               this.sound(SoundEvents.GRINDSTONE_USE, 0.9F, 0.7F + this.age * 0.01F);
            }
            if (this.age >= this.form() + 12) {
               this.rest(3);
            }
            return;
         }
         if (hunter != null && this.age < this.form() * 0.7) {
            this.face(hunter.getX(), hunter.getZ(), act == PROD ? 7.0F : 10.0F);
         }
         if (act == LUBDUB) {
            if (this.age == 1 || this.age == 5 || this.age == 9) {
               this.sound(SoundEvents.CHAIN_PLACE, 1.0F, 0.7F + this.age * 0.05F);
            }
            if (this.blows == 0 && this.lands(12)) {
               this.blows = 1;
               this.sweep(level, 0.7F, 0.9F);
            } else if (this.blows == 1 && this.pump().dub()) {
               this.blows = 2;
               this.sweep(level, 0.9F, 0.7F);
               this.next = 1;
            } else if (this.blows == 2 && this.age >= this.form() + Floor06Pump.DUB[this.pump().step()] + 14) {
               this.rest(3);
            }
            return;
         }
         if (this.age == 1) {
            this.sound(SoundEvents.FIRE_EXTINGUISH, 0.9F, 0.5F);
         }
         if (this.age % 4 == 0 && this.blows == 0) {
            Vec3 tip = this.ahead(2.4);
            level.sendParticles(ParticleTypes.CLOUD, tip.x, this.getY() + 1.3, tip.z, 1, 0.05, 0.05, 0.05, 0.01);
         }
         if (this.blows == 0 && this.lands(20)) {
            this.blows = 1;
            this.next = 0;
            this.lunge(0.32, 0.02);
            this.sound(SoundEvents.IRON_GOLEM_ATTACK, 1.4F, 0.7F);
            double a = Math.toRadians(this.getYRot()), ax = -Math.sin(a), az = Math.cos(a);
            for (int i = 1; i <= 6; i++) {
               level.sendParticles(ParticleTypes.CRIT, this.getX() + ax * i, this.getY() + 1.3, this.getZ() + az * i, 3, 0.1, 0.1, 0.1, 0.1);
            }
            for (ServerPlayer player : this.hunters(9.0)) {
               double dx = player.getX() - this.getX(), dz = player.getZ() - this.getZ(), on = dx * ax + dz * az, side = Math.abs(dx * az - dz * ax);
               if (on > -0.3 && on <= 6.3 && side <= 1.0 && Math.abs(player.getY() - this.getY()) < 2.5 && player.hurt(this.damageSources().mobAttack(this), this.power(1.2F))) {
                  push(this, player, ax, az, 0.75);
               }
            }
         }
         if (this.blows == 1 && this.age >= this.form() + 20) {
            this.rest(4);
         }
      }

      private void sweep(ServerLevel level, float power, float pitch) {
         this.swing(4.0, 110.0F, power);
         this.sound(SoundEvents.IRON_GOLEM_ATTACK, 1.2F, pitch);
         Vec3 at = this.ahead(2.2);
         level.sendParticles(ParticleTypes.SWEEP_ATTACK, at.x, this.getY() + 1.3, at.z, 2, 0.5, 0.1, 0.5, 0.0);
      }

      /** Its key can be knocked out of the vent. */
      @Override
      void struck(float share) {
         if (this.act() == FORCE) {
            this.slipped += share;
            if (this.slipped >= 0.04F && this.age < this.form()) {
               this.plate = null;
               this.sound(SoundEvents.ANVIL_LAND, 1.0F, 1.5F);
               this.jolt();
               this.gap = 40;
            }
         }
      }
   }

   // ---------------------------------------------------------------- the Bellows

   public static final class Bellows extends Machine {
      public static final int BLAST = FIRST, CLAP = FIRST + 1, CHOKE = FIRST + 2;
      private boolean struck;
      private float taken;
      private int next;

      public Bellows(EntityType<? extends Bellows> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "bellows";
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
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         if (this.guard(14.0)) {
            if (distance > (this.next == 0 ? 6.0 : 3.2) && this.post != null && flat(this.post.x, this.post.z, hunter) < 16.0) {
               if (this.tickCount % 10 == 0) {
                  this.getNavigation().moveTo(hunter, 1.0);
               }
            } else {
               this.getNavigation().stop();
               this.face(hunter.getX(), hunter.getZ(), 4.0F);
            }
         }
         if (this.gap > 0 || Math.abs(hunter.getY() - this.getY()) > 3.0 || this.off(hunter) > 35.0F) {
            return;
         }
         if (distance < 3.8 && (this.next == 1 || distance < 2.4)) {
            if (this.begin(CLAP, Math.max(20, this.heavy()))) {
               this.struck = false;
               this.next = 0;
            }
         } else if (distance < 9.0 && this.begin(BLAST, Math.max(24, this.heavy()))) {
            this.struck = false;
            this.taken = 0.0F;
            this.next = 1;
            this.flag(GAPING, true);
         } else if (distance > 9.0) {
            this.next = 0;
         }
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         double a = Math.toRadians(this.getYRot()), ax = -Math.sin(a), az = Math.cos(a);
         switch (act) {
            case BLAST -> {
               if (this.struck) {
                  if (this.age >= this.form() + 13) {
                     this.rest(5);
                  }
                  return;
               }
               if (this.age == 1) {
                  this.sound(SoundEvents.BREEZE_INHALE, 2.2F, 0.5F);
                  this.sound(SoundEvents.WOOL_PLACE, 2.0F, 0.5F);
               }
               if (hunter != null && this.age < this.form() * 0.7) {
                  this.face(hunter.getX(), hunter.getZ(), 3.0F);
               }
               // streaks of air run into the throat
               for (int i = 0; i < 2; i++) {
                  double r = 5.0 + 4.0 * this.random.nextDouble(), side = (this.random.nextDouble() - 0.5) * r * 0.9;
                  double x = this.getX() + ax * r - az * side, z = this.getZ() + az * r + ax * side, y = this.getY() + 0.6 + this.random.nextDouble() * 1.8;
                  Vec3 to = this.position().add(ax * 1.6, 1.7, az * 1.6).subtract(x, y, z).normalize();
                  level.sendParticles(ParticleTypes.CLOUD, x, y, z, 0, to.x, to.y, to.z, 0.55);
               }
               for (ServerPlayer player : this.hunters(11.0)) {
                  if (this.before(player, 10.0, 60.0F) && player.onGround()) {
                     player.push(-ax * 0.035, 0.0, -az * 0.035);
                     player.hurtMarked = true;
                  }
               }
               if (this.lands(20)) {
                  this.struck = true;
                  this.flag(GAPING, false);
                  this.sound(SoundEvents.WIND_CHARGE_BURST.value(), 3.0F, 0.6F);
                  for (int i = 0; i < 40; i++) {
                     double turn = (this.random.nextDouble() - 0.5) * 1.05, x = ax * Math.cos(turn) - az * Math.sin(turn), z = az * Math.cos(turn) + ax * Math.sin(turn);
                     level.sendParticles(i % 6 == 0 ? ParticleTypes.GUST : ParticleTypes.CLOUD, this.getX() + ax * 1.8, this.getY() + 0.7 + this.random.nextDouble() * 1.6, this.getZ() + az * 1.8, 0, x, 0.02, z,
                        0.5 + this.random.nextDouble() * 0.7);
                  }
                  for (ServerPlayer player : this.hunters(11.0)) {
                     if (this.before(player, 9.0, 60.0F) && this.burnt(player, 1.3F)) {
                        push(this, player, player.getX() - this.getX(), player.getZ() - this.getZ(), 1.15);
                     }
                  }
               }
            }
            case CLAP -> {
               if (this.struck) {
                  if (this.age >= this.form() + 13) {
                     this.rest(4);
                  }
                  return;
               }
               if (this.age == 1) {
                  this.sound(SoundEvents.WOOL_PLACE, 2.0F, 0.4F);
                  this.sound(SoundEvents.CHAIN_PLACE, 1.6F, 0.5F);
               }
               if (this.age % 5 == 0) {
                  this.sound(SoundEvents.WOOL_PLACE, 1.4F, 0.5F + 0.012F * this.age);
               }
               if (hunter != null && this.age < this.form() * 0.7) {
                  this.face(hunter.getX(), hunter.getZ(), 4.0F);
               }
               if (this.lands(20)) {
                  this.struck = true;
                  this.swing(4.0, 120.0F, 1.7F);
                  this.sound(SoundEvents.ANVIL_LAND, 1.6F, 0.7F);
                  Vec3 at = this.ahead(2.2);
                  level.sendParticles(ParticleTypes.CRIT, at.x, this.getY() + 1.6, at.z, 26, 0.7, 0.6, 0.7, 0.4);
               }
            }
            default -> {
               if (this.age % 10 == 0) {
                  this.sound(SoundEvents.BREEZE_INHALE, 1.0F, 0.7F);
                  level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, this.getX() + ax * 1.7, this.getY() + 1.6, this.getZ() + az * 1.7, 3, 0.2, 0.2, 0.2, 0.01);
               }
               if (this.age >= 60) {
                  this.flag(GAPING, false);
                  this.rest(2);
               }
            }
         }
      }

      /** In the cone before its throat, with nothing solid between. */
      private boolean before(ServerPlayer player, double reach, float arc) {
         return flat(this.getX(), this.getZ(), player) <= reach && this.off(player) <= arc / 2.0F && Math.abs(player.getY() - this.getY()) < 3.0 && this.sees(player, 1.7);
      }

      @Override
      void struck(float share) {
         if (this.act() == BLAST && !this.struck) {
            this.taken += share;
            if (this.taken >= 0.05F) {
               this.sound(SoundEvents.BREEZE_HURT, 2.0F, 0.5F);
               this.flag(GAPING, true);
               this.act(CHOKE);
            }
         }
      }

      @Override
      protected void act(int act) {
         if (act != BLAST && act != CHOKE) {
            this.flag(GAPING, false);
         }
         super.act(act);
      }
   }

   // ---------------------------------------------------------------- the Governor

   public static final class Governor extends Machine {
      public static final int ROUND = FIRST, DROP = FIRST + 1, OPEN = FIRST + 2;
      /** The vents of the North Deck, first four and then the rest. */
      private static final int[][] DECK = {{4, 6, 11, 12}, {3, 5, 10, 13}};
      private boolean struck, opened;
      private int last, times;

      public Governor(EntityType<? extends Governor> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "governor";
      }

      @Override
      protected int waking() {
         return 34;
      }

      @Override
      protected int dying() {
         return 70;
      }

      /** How far its balls fly at a step. */
      public static double reach(int step) {
         return 4.0 + 0.55 * step;
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         if (this.guard(12.0)) {
            if (distance > 3.4 && this.post != null && flat(this.post.x, this.post.z, hunter) < 15.0) {
               this.stalk(hunter, 3.0, 1.0);
            } else {
               this.getNavigation().stop();
               this.face(hunter.getX(), hunter.getZ(), 6.0F);
            }
         }
         if (this.gap > 0 || Math.abs(hunter.getY() - this.getY()) > 4.0) {
            return;
         }
         int warn = Math.max(20, this.heavy());
         if (!this.opened && this.getHealth() < this.getMaxHealth() * 0.5F) {
            if (this.begin(OPEN, warn * 2)) {
               this.opened = true;
               this.vents(DECK[0], warn);
            }
            return;
         }
         if (distance < reach(this.pump().step()) + 0.6) {
            // near its foot it drops, further out it swings; never the same three times
            int act = distance < 2.4 ? DROP : ROUND;
            if ((this.tickCount / 40 & 3) == 0) {
               act = act == DROP ? ROUND : DROP;
            }
            if (act == this.last && this.times >= 2) {
               act = act == DROP ? ROUND : DROP;
            }
            if (this.begin(act, warn)) {
               this.times = act == this.last ? this.times + 1 : 1;
               this.last = act;
               this.struck = false;
               if (act == DROP) {
                  this.mark(this.getX(), this.getY(), this.getZ(), 3.2, warn, 2.6F, 0xFF7A2A, () -> {
                     this.sound(SoundEvents.ANVIL_LAND, 2.4F, 0.6F);
                     this.sound(SoundEvents.HEAVY_CORE_PLACE, 2.4F, 0.5F);
                     level.sendParticles(ParticleTypes.CLOUD, this.getX(), this.getY() + 0.2, this.getZ(), 40, 1.8, 0.1, 1.8, 0.12);
                  });
               }
            }
         }
      }

      private void vents(int[] which, int ticks) {
         for (int i : which) {
            Vec3 at = this.pump().vent(i);
            this.mark(at.x, at.y, at.z, 2.0, ticks, 0.9F, 0xFF9A3C, () -> this.pump().steam(at, true));
         }
         this.sound(SoundEvents.LAVA_EXTINGUISH, 2.4F, 0.6F);
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         int warn = this.form();
         if (act == OPEN) {
            if (this.age % 8 == 1) {
               this.sound(SoundEvents.GRINDSTONE_USE, 2.0F, 0.5F + 0.006F * this.age);
            }
            if (this.age == warn / 2) {
               this.vents(DECK[1], warn / 2);
            }
            if (this.age >= warn + 10) {
               this.rest(3);
            }
            return;
         }
         double reach = reach(this.pump().step());
         if (act == ROUND) {
            if (this.age % 5 == 1 && !this.struck) {
               this.sound(SoundEvents.BREEZE_SLIDE, 1.6F, 0.6F + 0.9F * this.age / Math.max(1, warn));
            }
            if (this.age % 4 == 0 && !this.struck) {
               circle(level, this.getX(), this.getY() + 0.15, this.getZ(), reach, 0xE8BD55, 34);
               circle(level, this.getX(), this.getY() + 0.15, this.getZ(), 1.8, 0x8AE0B0, 12);
            }
            if (!this.struck && this.lands(20)) {
               this.struck = true;
               this.sound(SoundEvents.IRON_GOLEM_ATTACK, 2.4F, 0.5F);
               this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 2.4F, 0.5F);
               for (int i = 0; i < 12; i++) {
                  double a = Math.PI * i / 6;
                  level.sendParticles(ParticleTypes.SWEEP_ATTACK, this.getX() + Math.cos(a) * reach * 0.8, this.getY() + 1.5, this.getZ() + Math.sin(a) * reach * 0.8, 1, 0, 0, 0, 0);
               }
               for (ServerPlayer player : this.hunters(reach + 3.0)) {
                  double d = flat(this.getX(), this.getZ(), player);
                  if (d >= 1.8 && d <= reach + 0.3 && Math.abs(player.getY() - this.getY()) < 3.0 && player.hurt(this.damageSources().mobAttack(this), this.power(1.8F))) {
                     push(this, player, player.getX() - this.getX(), player.getZ() - this.getZ(), 0.7);
                  }
               }
            }
            if (this.struck && this.age >= warn + 14) {
               this.rest(3);
            }
            return;
         }
         if (this.age % 5 == 1 && this.age < warn) {
            this.sound(SoundEvents.BREEZE_SLIDE, 1.6F, 1.4F - 0.8F * this.age / Math.max(1, warn));
         }
         if (this.age == warn) {
            // its balls stick in the deck for a beat
            this.flag(GAPING, true);
         }
         if (this.age >= warn + Math.max(24, this.heavy())) {
            this.flag(GAPING, false);
            this.rest(3);
         }
      }

      @Override
      protected void act(int act) {
         if (act != DROP) {
            this.flag(GAPING, false);
         }
         super.act(act);
      }
   }
}
