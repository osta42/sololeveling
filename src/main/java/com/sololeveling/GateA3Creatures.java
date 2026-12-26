package com.sololeveling;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** The five that keep the hour: bronze ones on the tick, sand between. Section 7 of docs/gates/a3-unspent-hour.md. */
public final class GateA3Creatures {
   private GateA3Creatures() {
   }

   // ================================================================ Minute

   /** A pair of dividers. They stand round a hunter like numerals, and one at a time comes in. */
   public static final class Minute extends GateA3Creature {
      public static final int PRICK = FIRST, DESCRIBE = FIRST + 1, TOPPLED = FIRST + 2;
      /** Wound up by the Unwinder until then: it moves on the half tick too. */
      int quick;
      private boolean mine;
      /** It has risen once already. */
      boolean again;

      Minute(EntityType<? extends Minute> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "minute";
      }

      boolean wound() {
         return this.quick > this.tickCount;
      }

      @Override
      protected void always(ServerLevel level) {
         super.always(level);
         this.flag(1, this.wound());
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         GateA3Sand sand = this.sand();
         this.face(hunter.getX(), hunter.getZ(), 20);
         if (this.mine && distance < 3.0) {
            if (this.gap <= 0 && this.due(14)) {
               this.act(PRICK);
               return;
            }
         } else if (this.gap <= 0 && distance < 3.9 && this.ready(DESCRIBE) && this.due(20) && !this.mine) {
            this.act(DESCRIBE);
            return;
         }
         if (!this.beat() && !(this.wound() && this.half())) {
            return;
         }
         Vec3 anchor = this.drawn(hunter);
         if (anchor != null) {
            if (this.distanceToSqr(anchor) > 5) {
               this.go(anchor, 2.2);
            }
            return;
         }
         if (!this.mine && this.gap <= 0 && distance < 8 && (sand == null || sand.pricker(this, this.stage.age))) {
            this.mine = true;
         }
         if (this.mine) {
            if (distance > 2.4) {
               this.go(hunter.position(), Math.min(2.2, distance - 1.7));
            }
            return;
         }
         // its place among the others: so many of them, so many numerals
         List<Minute> all = new ArrayList<>();
         for (Minute one : level.getEntitiesOfClass(Minute.class, hunter.getBoundingBox().inflate(16))) {
            if (one.isAlive() && !one.asleep()) {
               all.add(one);
            }
         }
         all.sort(Comparator.comparingInt(net.minecraft.world.entity.Entity::getId));
         int at = Math.max(0, all.indexOf(this)), n = Math.max(1, all.size());
         double first = n == 0 || all.isEmpty() ? 0 : Math.atan2(all.getFirst().getZ() - hunter.getZ(), all.getFirst().getX() - hunter.getX());
         double a = first + Math.PI * 2 * at / n;
         Vec3 to = new Vec3(hunter.getX() + Math.cos(a) * 5, hunter.getY(), hunter.getZ() + Math.sin(a) * 5);
         double far = Math.hypot(to.x - this.getX(), to.z - this.getZ());
         if (far > .8) {
            this.go(to, Math.min(2.2, far));
         }
      }

      private void go(Vec3 to, double blocks) {
         this.strideTo(to.x, to.y, to.z, blocks);
         this.sound(SoundEvents.COPPER_STEP, .7F, 1.6F);
      }

      private void leave() {
         this.mine = false;
         GateA3Sand sand = this.sand();
         if (sand != null) {
            sand.pricked(this, this.stage.age);
         }
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         switch (act) {
            case PRICK -> {
               if (hunter != null && this.age < 9) {
                  this.face(hunter.getX(), hunter.getZ(), 16);
               }
               if (this.age == 1) {
                  this.sound(SoundEvents.TRIPWIRE_CLICK_ON, .9F, 1.7F);
               }
               if (this.age == 14) {
                  this.sound(SoundEvents.COPPER_STEP, 1.2F, 1.9F);
                  this.swing(2.8, 40, .6F);
               }
               if (this.act() == PRICK && this.age >= 22) {
                  this.leave();
                  if (hunter != null) {
                     this.stride(this.getX() - hunter.getX(), this.getZ() - hunter.getZ(), 2.2);
                  }
                  this.done(60);
               }
            }
            case DESCRIBE -> {
               if (this.age % 3 == 1 && this.age < 20) {
                  ring(level, this.getX(), this.getY() + .15, this.getZ(), 4.0, GateA3Sand.BRONZE, 26);
                  ring(level, this.getX(), this.getY() + .15, this.getZ(), 1.5, GateA3Sand.BRONZE, 10);
               }
               if (this.age == 20) {
                  this.sound(SoundEvents.TRIDENT_THROW.value(), .9F, 1.5F);
                  for (ServerPlayer one : this.hunters(5)) {
                     double d = flat(this.getX(), this.getZ(), one);
                     if (d >= 1.5 && d <= 4.2 && Math.abs(one.getY() - this.getY()) < 2 && Fight.hurt(one, this.damageSources().mobAttack(this), this.power(.7F))) {
                        Fight.throwBack(one, this.getX(), this.getZ(), 2, .3);
                        Wounds.add(one, Wounds.Kind.BLEED, this, 1);
                     }
                  }
               }
               if (this.act() == DESCRIBE && this.age >= 30) {
                  this.rest(DESCRIBE, 140);
                  this.done(24);
               }
            }
            case TOPPLED -> {
               if (this.age >= this.openFor) {
                  this.leave();
                  this.done(20);
               }
            }
            default -> this.done(20);
         }
      }

      @Override
      protected void parried(ServerPlayer player) {
         if (this.act() == PRICK || this.act() == DESCRIBE) {
            this.sound(SoundEvents.COPPER_BREAK, 1.0F, 1.4F);
            this.lie(TOPPLED, 40);
         }
      }

      @Override
      protected boolean open(int act) {
         return act == TOPPLED;
      }

      @Override
      public void die(DamageSource source) {
         super.die(source);
         GateA3Sand sand = this.sand();
         if (sand != null) {
            sand.pricked(this, this.stage.age);
            if (!this.again) {
               sand.fallen = this.position();
               sand.fallenAt = this.stage.age;
            }
         }
      }
   }

   // ================================================================ Drift

   /** Sand in a sail. It goes under where the ground is sand, and never strikes on the tick. */
   public static final class Drift extends GateA3Creature {
      public static final int DIVE = FIRST, RISE = FIRST + 1, FILL = FIRST + 2, WRAP = FIRST + 3, SLEEVE = FIRST + 4, FLAT = FIRST + 5;
      private boolean struck;

      Drift(EntityType<? extends Drift> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "drift";
      }

      /** Whether the ground here is sand it can go under. */
      private boolean sandy(double x, double z) {
         double y = ground(this.level(), x, this.getY(), z, 3);
         if (Double.isNaN(y)) {
            return false;
         }
         BlockState state = this.level().getBlockState(net.minecraft.core.BlockPos.containing(x, y - .1, z));
         return state.is(GateA3Glass.sand.get()) || state.is(GateA3Glass.sandSlab.get());
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         Vec3 anchor = this.drawn(hunter);
         if (anchor != null) {
            if (this.distanceToSqr(anchor) > 5 && (this.tickCount % 10 == 0 || this.getNavigation().isDone())) {
               this.getNavigation().moveTo(anchor.x, anchor.y, anchor.z, 1.0);
            }
            return;
         }
         if (this.gap <= 0) {
            if (distance < 3.2 && this.ready(SLEEVE) && this.between(13)) {
               this.act(SLEEVE);
               return;
            }
            if (distance < 4.8 && distance > 1.5 && this.ready(WRAP) && this.between(16) && Holds.can(hunter)) {
               this.act(WRAP);
               return;
            }
            if (distance > 5 && this.ready(DIVE) && this.sandy(this.getX(), this.getZ())) {
               // whom nothing has hurt for longest
               this.hunters(28).stream().min(Comparator.comparingInt(p -> p.getLastHurtByMobTimestamp())).ifPresent(this::prey);
               this.act(DIVE);
               return;
            }
         }
         this.stalk(hunter, 2.4, 1.0);
         if (this.tickCount % 14 == 0 && !this.getNavigation().isDone()) {
            this.sound(SoundEvents.WOOL_STEP, .8F, .6F);
         }
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         switch (act) {
            case DIVE -> {
               if (this.age == 1) {
                  this.sound(SoundEvents.SAND_BREAK, 1.2F, .7F);
               }
               if (this.age == 10) {
                  this.flag(UNDER, true);
               }
               if (this.age > 10) {
                  double dx = hunter == null ? 0 : hunter.getX() - this.getX(), dz = hunter == null ? 0 : hunter.getZ() - this.getZ(), d = Math.hypot(dx, dz);
                  boolean blocked = d > .1 && !this.sandy(this.getX() + dx / d * 1.2, this.getZ() + dz / d * 1.2);
                  if ((d < 1 || blocked || hunter == null || this.age > 90) && this.between(20)) {
                     this.act(RISE);
                     return;
                  }
                  if (d >= 1 && !blocked) {
                     this.face(hunter.getX(), hunter.getZ(), 30);
                     this.setDeltaMovement(dx / d * Math.min(.5, d), this.getDeltaMovement().y, dz / d * Math.min(.5, d));
                  }
                  if (this.age % 4 == 0) {
                     level.sendParticles(GateA3Sand.dust(), this.getX(), this.getY() + .5, this.getZ(), 6, .5, .1, .5, 0);
                     this.sound(SoundEvents.SAND_STEP, .7F, .6F);
                  }
               }
            }
            case RISE -> {
               this.setDeltaMovement(0, this.getDeltaMovement().y, 0);
               if (this.age == 1) {
                  this.sound(SoundEvents.SAND_FALL, 1.8F, 1.2F);
                  this.markExactly(this.getX(), this.getY(), this.getZ(), 2.2, 19, 1.1F, GateA3Sand.SAND, null);
               }
               if (this.age % 3 == 0) {
                  ring(level, this.getX(), this.getY() + .12, this.getZ(), 2.45, GateA3Sand.DARK, 18);
               }
               if (this.age >= 20) {
                  this.flag(UNDER, false);
                  this.sound(SoundEvents.SAND_BREAK, 1.6F, .7F);
                  this.rest(DIVE, 120);
                  this.lie(FILL, 16);
               }
            }
            case WRAP -> {
               if (this.age == 1) {
                  this.struck = false;
                  this.sound(SoundEvents.WOOL_BREAK, 1.2F, .6F);
                  if (hunter != null) {
                     this.face(hunter.getX(), hunter.getZ(), 180);
                  }
               }
               Vec3 way = way(this.getYRot());
               if (this.age % 4 == 1 && this.age < 16) {
                  lane(level, this.position(), way.x, way.z, 5, 2, GateA3Sand.SAND);
                  lane(level, this.position(), way.x, way.z, 5, 2.4, GateA3Sand.DARK);
               }
               if (this.age == 16) {
                  this.sound(SoundEvents.SAND_BREAK, 1.2F, .9F);
                  for (ServerPlayer one : inLane(this, this.hunters(8), way, 5, 2)) {
                     if (Fight.hurt(one, this.damageSources().mobAttack(this), this.power(.5F)) && this.act() == WRAP && !this.struck) {
                        Wounds.add(one, Wounds.Kind.BLEED, this, 1);
                        this.struck = Holds.seize(this, one, 30, .9, .4, held -> {
                           this.aim(level);
                           Holds.toss(this, held, 6, this.power(.6F));
                        });
                     }
                  }
               }
               if (this.act() == WRAP && this.age >= (this.struck ? 50 : 26)) {
                  this.rest(WRAP, 160);
                  this.done(26);
               }
            }
            case SLEEVE -> {
               if (hunter != null && this.age < 8) {
                  this.face(hunter.getX(), hunter.getZ(), 14);
               }
               if (this.age == 1) {
                  this.sound(SoundEvents.WOOL_STEP, 1.2F, .5F);
               }
               if (this.age == 13) {
                  this.swing(3, 90, .7F);
               }
               if (this.act() == SLEEVE && this.age >= 22) {
                  this.rest(SLEEVE, 45);
                  this.done(14);
               }
            }
            case FILL, FLAT -> {
               if (this.age >= this.openFor) {
                  this.done(12);
               }
            }
            default -> this.done(20);
         }
      }

      /** Turns to throw whom it holds into a Gnomon's reach, if one is about. */
      private void aim(ServerLevel level) {
         level.getEntitiesOfClass(Gnomon.class, this.getBoundingBox().inflate(18), g -> g.isAlive() && !g.asleep()).stream().min(Comparator.comparingDouble(g -> g.distanceToSqr(this)))
            .ifPresent(g -> this.face(g.getX(), g.getZ(), 180));
      }

      @Override
      protected void parried(ServerPlayer player) {
         if (this.act() == SLEEVE) {
            this.rest(SLEEVE, 45);
            this.lie(FLAT, 30);
         } else if (this.act() == WRAP) {
            this.rest(WRAP, 160);
            this.lie(FILL, 16);
         }
      }

      @Override
      protected boolean open(int act) {
         return act == FILL || act == FLAT;
      }

      @Override
      protected boolean canReel() {
         return super.canReel() && this.act() != DIVE && this.act() != RISE;
      }
   }

   // ================================================================ Gnomon

   /** A sundial that gets up. Its shadow lies where it looks; {@link #form} less one is how long it is. */
   public static final class Gnomon extends GateA3Creature {
      public static final int POINT = FIRST, THREE = FIRST + 1, FIN = FIRST + 2, LIES = FIRST + 3;
      private int blows;
      private double side = 1;

      Gnomon(EntityType<? extends Gnomon> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "gnomon";
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         this.face(hunter.getX(), hunter.getZ(), 8);
         if (this.gap <= 0) {
            if (distance < 3.4 && this.ready(FIN) && this.due(14)) {
               this.act(FIN);
               return;
            }
            if (distance < 11 && distance > 3 && this.ready(THREE) && this.due(24)) {
               this.act(THREE);
               return;
            }
            if (distance < 17.5 && this.ready(POINT) && this.due(34) && this.hasLineOfSight(hunter) && !this.crowded(level, hunter)) {
               this.act(POINT);
               return;
            }
         }
         if (!this.beat()) {
            return;
         }
         Vec3 anchor = this.drawn(hunter);
         if (anchor != null && this.distanceToSqr(anchor) > 5) {
            this.hop(anchor.x - this.getX(), anchor.z - this.getZ(), anchor);
         } else if (distance > 16 || !this.hasLineOfSight(hunter)) {
            this.hop(hunter.getX() - this.getX(), hunter.getZ() - this.getZ(), hunter.position());
         } else if (distance < 10 && distance > 4) {
            this.hop(this.getX() - hunter.getX(), this.getZ() - hunter.getZ(), null);
         } else if (this.blows >= 2) {
            // to another place, a quarter round
            double dx = hunter.getX() - this.getX(), dz = hunter.getZ() - this.getZ();
            this.hop(-dz * this.side, dx * this.side, null);
            if (this.blows++ > 5) {
               this.blows = 0;
               this.side = -this.side;
            }
         }
      }

      private void hop(double x, double z, Vec3 to) {
         if (to != null) {
            this.strideTo(to.x, to.y, to.z, 1.6);
         } else {
            this.stride(x, z, 1.6);
         }
         this.sound(SoundEvents.GRINDSTONE_USE, .5F, .6F);
      }

      /** Another's shadow already comes from about this side. */
      private boolean crowded(ServerLevel level, ServerPlayer hunter) {
         double mine = Math.atan2(this.getZ() - hunter.getZ(), this.getX() - hunter.getX());
         for (Gnomon one : level.getEntitiesOfClass(Gnomon.class, hunter.getBoundingBox().inflate(20))) {
            if (one != this && one.act() == POINT) {
               double other = Math.atan2(one.getZ() - hunter.getZ(), one.getX() - hunter.getX());
               if (Math.abs(net.minecraft.util.Mth.wrapDegrees(Math.toDegrees(mine - other))) < 40) {
                  return true;
               }
            }
         }
         return false;
      }

      /** How far its shadow falls this way before something breaks it. */
      private double falls(ServerLevel level, Vec3 way, double most) {
         Vec3 from = this.position().add(0, 1.2, 0);
         HitResult hit = level.clip(new ClipContext(from, from.add(way.scale(most)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
         return hit.getType() == HitResult.Type.MISS ? most : hit.getLocation().distanceTo(from);
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         switch (act) {
            case POINT -> {
               if (this.age == 1) {
                  this.sound(SoundEvents.GRINDSTONE_USE, 1.1F, .6F);
               }
               if (this.age <= 20 && hunter != null) {
                  this.face(hunter.getX(), hunter.getZ(), 7);
                  if (this.age % 2 == 0) {
                     this.form(1 + (int)Math.ceil(this.falls(level, way(this.getYRot()), 18)));
                  }
               }
               if (this.age == 20) {
                  this.sound(SoundEvents.COPPER_TRAPDOOR_CLOSE, 1.0F, .7F);
               }
               if (this.age == 34) {
                  this.sound(SoundEvents.AMETHYST_BLOCK_BREAK, 1.6F, .7F);
                  this.blaze(way(this.getYRot()), this.form() - 1, 1.6, 1.0F);
               }
               if (this.act() == POINT && this.age >= 46) {
                  this.blows++;
                  this.rest(POINT, 70);
                  this.done(24);
               }
            }
            case THREE -> {
               if (this.age == 1) {
                  this.form(13);
                  this.sound(SoundEvents.GRINDSTONE_USE, 1.2F, .8F);
                  if (hunter != null) {
                     this.face(hunter.getX(), hunter.getZ(), 60);
                  }
               }
               if (this.age == 24) {
                  this.sound(SoundEvents.AMETHYST_BLOCK_BREAK, 1.6F, .9F);
                  for (int k = -1; k <= 1; k++) {
                     Vec3 way = way(this.getYRot() + k * 25);
                     this.blaze(way, this.falls(level, way, 12), 1.4, .8F);
                  }
               }
               if (this.act() == THREE && this.age >= 36) {
                  this.blows++;
                  this.rest(THREE, 130);
                  this.done(24);
               }
            }
            case FIN -> {
               if (hunter != null && this.age < 8) {
                  this.face(hunter.getX(), hunter.getZ(), 14);
               }
               if (this.age == 1) {
                  this.sound(SoundEvents.COPPER_DOOR_OPEN, 1.2F, .6F);
               }
               if (this.age == 14) {
                  this.sound(SoundEvents.ANVIL_LAND, .5F, 1.3F);
                  this.swing(3.2, 60, .8F);
               }
               if (this.act() == FIN && this.age >= 26) {
                  this.rest(FIN, 80);
                  this.done(20);
               }
            }
            case LIES -> {
               if (this.age >= this.openFor) {
                  this.done(20);
               }
            }
            default -> this.done(20);
         }
      }

      private void blaze(Vec3 way, double length, double wide, float power) {
         for (ServerPlayer one : inLane(this, this.hunters(length + 4), way, length, wide)) {
            if (this.burnt(one, power)) {
               Fight.throwBack(one, this.getX(), this.getZ(), 2, .3);
               Wounds.add(one, Wounds.Kind.BURN, this, 1);
            }
         }
      }

      @Override
      protected void parried(ServerPlayer player) {
         if (this.act() == FIN) {
            this.rest(FIN, 80);
            this.lie(LIES, 50);
         }
      }

      @Override
      protected boolean open(int act) {
         return act == LIES;
      }

      @Override
      protected int dying() {
         return 30;
      }
   }

   // ================================================================ Old Pendulum

   /** Four legs and a bob that is never still, until it is parried. */
   public static final class OldPendulum extends GateA3Creature {
      public static final int SWING = FIRST, TWICE = FIRST + 1, WALK = FIRST + 2, STILL = FIRST + 3;
      private float yaw;

      OldPendulum(EntityType<? extends OldPendulum> type, Level level) {
         super(type, level, BossEvent.BossBarColor.YELLOW);
      }

      @Override
      public String shape() {
         return "pendulum";
      }

      @Override
      protected boolean kicks() {
         return false;
      }

      @Override
      protected boolean small() {
         return false;
      }

      @Override
      protected void always(ServerLevel level) {
         super.always(level);
         if (!this.asleep() && this.beat() && this.isAlive()) {
            this.sound(SoundEvents.BELL_BLOCK, .5F, .4F);
         }
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         this.face(hunter.getX(), hunter.getZ(), 5);
         if (this.gap <= 0 && this.off(hunter) < 20) {
            if (distance > 9 && distance < 17 && this.ready(WALK) && this.due(20)) {
               this.act(WALK);
               return;
            }
            if (distance < 8 && this.ready(TWICE) && this.due(24) && this.random.nextInt(3) == 0) {
               this.act(TWICE);
               return;
            }
            if (distance < 8.5 && this.ready(SWING) && this.due(30)) {
               this.act(SWING);
               return;
            }
            if (distance < 5 && this.ready(WALK) && this.due(20)) {
               this.act(WALK);
               return;
            }
         }
         if (this.beat()) {
            Vec3 to = this.drawn(hunter);
            if (to == null && distance > 6) {
               to = hunter.position();
            }
            if (to != null && this.distanceToSqr(to) > 9) {
               this.strideTo(to.x, to.y, to.z, 2.4);
               this.sound(SoundEvents.COPPER_STEP, 1.4F, .5F);
            }
         }
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         switch (act) {
            case SWING -> {
               if (hunter != null && this.age < 18) {
                  this.face(hunter.getX(), hunter.getZ(), 5);
               }
               if (this.age == 1) {
                  this.sound(SoundEvents.CHAIN_PLACE, 1.6F, .5F);
               }
               this.warn(level, 0, 9, 3, 30);
               if (this.age == 30) {
                  this.sound(SoundEvents.BELL_BLOCK, 2.0F, .5F);
                  this.bob(0, 9, 3, 1.4F, 7);
               }
               if (this.act() == SWING && this.age >= 44) {
                  this.rest(SWING, 80);
                  this.done(24);
               }
            }
            case TWICE -> {
               if (this.age == 1 && hunter != null) {
                  this.face(hunter.getX(), hunter.getZ(), 40);
                  this.sound(SoundEvents.CHAIN_PLACE, 1.6F, .7F);
               }
               this.warn(level, -20, 8, 2.6, 24);
               this.warn(level, 20, 8, 2.6, 44);
               if (this.age == 24 || this.age == 44) {
                  this.sound(SoundEvents.BELL_BLOCK, 1.8F, this.age == 24 ? .6F : .7F);
                  this.bob(this.age == 24 ? -20 : 20, 8, 2.6, .9F, 4);
               }
               if (this.act() == TWICE && this.age >= 58) {
                  this.rest(TWICE, 120);
                  this.done(24);
               }
            }
            case WALK -> {
               if (this.age == 1) {
                  this.sound(SoundEvents.CHAIN_BREAK, 1.8F, .5F);
                  if (hunter != null) {
                     this.face(hunter.getX(), hunter.getZ(), 40);
                  }
                  this.yaw = this.getYRot();
               }
               Vec3 way = way(this.yaw);
               if (this.age < 20 && this.age % 4 == 1) {
                  lane(level, this.position(), way.x, way.z, 16, 5, GateA3Sand.BRONZE);
               }
               // four strides; the feet of each come down on a tick
               int into = this.age - 20;
               if (into >= 0 && into < 80 && into % 20 == 2) {
                  for (int side = -1; side <= 1; side += 2) {
                     Vec3 at = this.position().add(way.scale(4)).add(-way.z * side * 1.5, 0, way.x * side * 1.5);
                     double y = ground(level, at.x, at.y, at.z, 4);
                     this.markExactly(at.x, Double.isNaN(y) ? at.y : y, at.z, 1.6, 17, 1.0F, GateA3Sand.BRONZE, null);
                  }
               }
               if (into >= 0 && into < 80 && into % 20 == 12) {
                  this.stride(way.x, way.z, 4);
               }
               if (into > 0 && into <= 80 && into % 20 == 0) {
                  this.sound(SoundEvents.ANVIL_LAND, .8F, .5F);
               }
               if (this.age >= 108) {
                  this.rest(WALK, 160);
                  this.done(24);
               }
            }
            case STILL -> {
               if (this.age % 10 == 1) {
                  this.sound(SoundEvents.CHAIN_STEP, 1.0F, .5F);
               }
               if (this.age >= this.openFor) {
                  this.done(20);
               }
            }
            default -> this.done(20);
         }
      }

      private void warn(ServerLevel level, float turn, double length, double wide, int until) {
         if (this.age < until && this.age % 4 == 1) {
            Vec3 way = way(this.getYRot() + turn);
            lane(level, this.position(), way.x, way.z, length, wide, GateA3Sand.BRONZE);
         }
      }

      private void bob(float turn, double length, double wide, float power, double blocks) {
         for (ServerPlayer one : inLane(this, this.hunters(length + 4), way(this.getYRot() + turn), length, wide)) {
            if (Fight.hurt(one, this.damageSources().mobAttack(this), this.power(power))) {
               Fight.throwBack(one, this.getX(), this.getZ(), blocks, .4);
               if (blocks > 5) {
                  Wounds.add(one, Wounds.Kind.DENT, this, 1);
               }
            }
         }
      }

      @Override
      protected void parried(ServerPlayer player) {
         if (this.act() == SWING || this.act() == TWICE) {
            this.rest(this.act(), 100);
            this.sound(SoundEvents.ANVIL_LAND, 1.6F, .7F);
            this.lie(STILL, 60);
         }
      }

      @Override
      protected boolean open(int act) {
         return act == STILL;
      }

      @Override
      protected float softer() {
         return this.act() == STILL ? 1.25F : 1.0F;
      }

      @Override
      protected int waking() {
         return 40;
      }

      @Override
      protected int dying() {
         return 70;
      }
   }

   // ================================================================ the Unwinder

   /** A mainspring in a skirt: it winds up the Minutes, and sets fallen ones going again. */
   public static final class Unwinder extends GateA3Creature {
      public static final int WIND = FIRST, AGAIN = FIRST + 1, LETGO = FIRST + 2, WHIP = FIRST + 3, WOBBLE = FIRST + 4, SPRUNG = FIRST + 5;
      private Minute whom;
      private int hits, raised;
      private boolean broken;

      Unwinder(EntityType<? extends Unwinder> type, Level level) {
         super(type, level, BossEvent.BossBarColor.YELLOW);
      }

      @Override
      public String shape() {
         return "unwinder";
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         this.face(hunter.getX(), hunter.getZ(), 7);
         GateA3Sand sand = this.sand();
         if (this.gap <= 0) {
            if (distance < 4.4 && this.ready(LETGO) && this.due(22)) {
               this.act(LETGO);
               return;
            }
            if (distance < 5 && this.ready(WHIP) && this.due(14)) {
               this.act(WHIP);
               return;
            }
            if (sand != null && !this.broken && this.raised < 2 && sand.fallen != null && this.stage.age - sand.fallenAt < 400 && this.ready(AGAIN)
               && this.position().distanceTo(sand.fallen) < 16) {
               this.act(AGAIN);
               return;
            }
            if (this.ready(WIND)) {
               this.whom = level.getEntitiesOfClass(Minute.class, this.getBoundingBox().inflate(14), m -> m.isAlive() && !m.asleep() && !m.wound()).stream()
                  .min(Comparator.comparingDouble(m -> m.distanceToSqr(this))).orElse(null);
               if (this.whom != null) {
                  this.act(WIND);
                  return;
               }
            }
         }
         if (!this.beat()) {
            return;
         }
         // five behind its Minutes, if it has any
         Minute front = level.getEntitiesOfClass(Minute.class, this.getBoundingBox().inflate(20), m -> m.isAlive() && !m.asleep()).stream().min(Comparator.comparingDouble(m -> m.distanceToSqr(hunter)))
            .orElse(null);
         Vec3 to = this.drawn(hunter);
         if (to == null && front != null && distance < 14) {
            double dx = this.getX() - hunter.getX(), dz = this.getZ() - hunter.getZ(), d = Math.max(.1, Math.hypot(dx, dz));
            to = new Vec3(hunter.getX() + dx / d * 9, hunter.getY(), hunter.getZ() + dz / d * 9);
         } else if (to == null && distance > 4) {
            to = hunter.position();
         }
         if (to != null && Math.hypot(to.x - this.getX(), to.z - this.getZ()) > 1.4) {
            this.strideTo(to.x, to.y, to.z, 2.4);
         }
         this.sound(SoundEvents.CHAIN_STEP, .7F, 1.4F);
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         switch (act) {
            case WIND -> {
               if (this.whom == null || !this.whom.isAlive()) {
                  this.done(20);
                  return;
               }
               this.face(this.whom.getX(), this.whom.getZ(), 20);
               if (this.age % 4 == 1) {
                  this.sound(SoundEvents.CHAIN_PLACE, .9F, 1.2F + this.age * .02F);
                  Vec3 from = this.position().add(0, 2.8, 0), to = this.whom.position().add(0, 1.8, 0);
                  for (int i = 0; i <= 12; i++) {
                     Vec3 at = from.lerp(to, i / 12.0);
                     level.sendParticles(new net.minecraft.core.particles.DustParticleOptions(Vec3.fromRGB24(0xFFD46A).toVector3f(), .8F), at.x, at.y, at.z, 1, 0, 0, 0, 0);
                  }
               }
               if (this.age >= 34) {
                  this.whom.quick = this.whom.tickCount + 160;
                  this.rest(WIND, 260);
                  this.done(30);
               }
            }
            case AGAIN -> {
               GateA3Sand sand = this.sand();
               if (this.age == 1) {
                  this.hits = 0;
               }
               if (sand == null || sand.fallen == null) {
                  this.done(20);
                  return;
               }
               this.face(sand.fallen.x, sand.fallen.z, 10);
               if (this.age % 5 == 1) {
                  this.sound(SoundEvents.CHAIN_PLACE, 1.2F, 1.8F - this.age * .014F);
                  ring(level, sand.fallen.x, sand.fallen.y + .15, sand.fallen.z, 1.2, 0xFFD46A, 12);
               }
               if (this.age >= 60) {
                  Vec3 at = sand.fallen;
                  sand.fallen = null;
                  this.raised++;
                  Minute one = this.stage.add(0, GateA3.minute.get(), this.stage.x(at.x), this.stage.y(at.y), this.stage.z(at.z), this.getYRot());
                  if (one != null) {
                     one.again = true;
                     one.setHealth(one.getMaxHealth() * .6F);
                     one.rouse();
                  }
                  this.rest(AGAIN, 400);
                  this.done(30);
               }
            }
            case LETGO -> {
               if (this.age == 1) {
                  this.sound(SoundEvents.CHAIN_BREAK, 1.6F, .6F);
               }
               if (this.age % 3 == 1 && this.age < 22) {
                  ring(level, this.getX(), this.getY() + .15, this.getZ(), 5, GateA3Sand.BRONZE, 34);
               }
               if (this.age == 22) {
                  this.sound(SoundEvents.TRIDENT_RIPTIDE_1.value(), 1.4F, .8F);
                  for (ServerPlayer one : this.hunters(6)) {
                     if (flat(this.getX(), this.getZ(), one) <= 5.2 && Math.abs(one.getY() - this.getY()) < 3 && this.burnt(one, 1.3F)) {
                        Fight.throwBack(one, this.getX(), this.getZ(), 6, .5);
                        Wounds.add(one, Wounds.Kind.UNMOORED, this, 1);
                     }
                  }
                  this.rest(LETGO, 140);
                  this.lie(WOBBLE, 40);
               }
            }
            case WHIP -> {
               if (hunter != null && this.age < 8) {
                  this.face(hunter.getX(), hunter.getZ(), 14);
               }
               if (this.age == 1) {
                  this.sound(SoundEvents.CHAIN_FALL, 1.2F, 1.5F);
               }
               if (this.age == 14) {
                  this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.2F, 1.5F);
                  this.swing(5, 60, .7F);
               }
               if (this.act() == WHIP && this.age >= 24) {
                  this.rest(WHIP, 60);
                  this.done(18);
               }
            }
            case WOBBLE, SPRUNG -> {
               if (this.age >= this.openFor) {
                  this.done(20);
               }
            }
            default -> this.done(20);
         }
      }

      @Override
      public boolean hurt(DamageSource source, float amount) {
         int was = this.act();
         boolean hit = super.hurt(source, amount);
         if (hit && !this.level().isClientSide && this.isAlive() && this.act() == was) {
            if (was == WIND) {
               this.rest(WIND, 200);
               this.sound(SoundEvents.CHAIN_BREAK, 1.2F, 1.4F);
               this.done(20);
            } else if (was == AGAIN) {
               if (source.getEntity() instanceof ServerPlayer hunter && this.off(hunter) > 115) {
                  // the key: it is never wound again
                  this.broken = true;
                  this.flag(2, true);
                  this.sound(SoundEvents.ITEM_BREAK, 1.8F, .6F);
                  this.lie(SPRUNG, 60);
               } else if (++this.hits >= 3) {
                  this.rest(AGAIN, 400);
                  this.done(20);
               }
            }
         }
         return hit;
      }

      @Override
      protected boolean open(int act) {
         return act == WOBBLE || act == SPRUNG;
      }

      @Override
      protected float softer() {
         return this.act() == SPRUNG ? 1.3F : 1.0F;
      }

      @Override
      protected int waking() {
         return 30;
      }

      @Override
      protected int dying() {
         return 50;
      }
   }
}
