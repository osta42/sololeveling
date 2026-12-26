package com.sololeveling;

import java.util.HashSet;
import java.util.Set;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Who came up out of the Mirror Lake: one that dives, one that catches, one that flies, and the Double. */
public final class GateB3Folk {
   private GateB3Folk() {
   }

   // ---------------------------------------------------------------- the Slip

   /** It goes through the water as if it were air, runs along under it with its feet up, and comes up behind whoever makes rings. */
   public static final class Slip extends GateB3Creature {
      public static final int SNAP = FIRST, DIVE = FIRST + 1, SWIM = FIRST + 2, RISE = FIRST + 3;
      private long dive;
      private Vec3 up;

      public Slip(EntityType<? extends Slip> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "slip";
      }

      @Override
      protected void woken(ServerLevel level) {
         this.sound(SoundEvents.PLAYER_SPLASH, 0.6F, 1.5F);
      }

      private double floor() {
         return this.stage.middle.getY();
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         long now = level.getGameTime();
         GateB3Fight house = this.house();
         if (this.gap <= 0) {
            if (house != null && now > this.dive && distance < 9 && distance > 2.2 && house.water(this.stage.x(this.getX()), this.stage.z(this.getZ())) && this.stage.y(this.getY()) < 0.3) {
               this.dive = now + 150 + this.random.nextInt(60);
               this.act(DIVE);
               return;
            }
            if (distance < 2.3 && this.may()) {
               this.act(SNAP);
               return;
            }
         }
         this.stalk(hunter, this.gap > 12 ? 4.6 : 1.7, 1.0);
      }

      private void depth(boolean down) {
         this.flag(UNDER, down);
         this.setNoGravity(down);
         this.noPhysics = down;
         this.setDeltaMovement(Vec3.ZERO);
         this.setPos(this.getX(), down ? this.floor() - 1 - this.getBbHeight() : this.floor(), this.getZ());
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         if (this.standing(act)) {
            return;
         }
         if (this.age == 1) {
            this.parried = false;
         }
         ServerPlayer hunter = this.nearest();
         GateB3Fight house = this.house();
         switch (act) {
            case SNAP -> {
               if (this.age < 10) {
                  this.turn(hunter, 24);
               }
               if (this.age == 6) {
                  this.glint(level, 0.8);
               }
               if (this.age == 13) {
                  this.sound(SoundEvents.FOX_BITE, 1.0F, 0.8F);
                  this.lunge(0.3, 0.05);
                  if (this.swing(2.4, 60.0F, 0.5F) > 0 && hunter != null && this.random.nextInt(3) == 0) {
                     Wounds.add(hunter, Wounds.Kind.BLEED, this, 1);
                  }
               }
               if (this.parried) {
                  this.opened(26);
               } else if (this.age >= 33) {
                  this.done(20);
               }
            }
            case DIVE -> {
               if (house == null) {
                  this.done(10);
               } else if (this.age == 6) {
                  house.splash(this.getX(), this.getZ(), 0.55F);
               } else if (this.age >= 13) {
                  this.depth(true);
                  this.act(SWIM);
               }
            }
            case SWIM -> this.swim(level, house);
            case RISE -> {
               if (house == null || this.up == null) {
                  this.depth(false);
                  this.done(10);
                  return;
               }
               if (this.age == 16) {
                  this.setPos(this.up.x, this.getY(), this.up.z);
                  this.depth(false);
                  house.splash(this.up.x, this.up.z, 0.8F);
                  this.sound(SoundEvents.FOX_BITE, 1.2F, 0.6F);
                  for (ServerPlayer one : this.hunters(6)) {
                     if (flat(this.up.x, this.up.z, one) <= 1.3 && one.getY() < this.floor() + 1.2 && Fight.hurt(one, this.damageSources().mobAttack(this), this.power(0.6F))) {
                        Fight.throwBack(one, this.up.x, this.up.z, 2.0, 0.5);
                     }
                  }
               }
               if (this.age > 16) {
                  this.turn(hunter, 4);
               }
               if (this.parried && this.age > 16) {
                  this.opened(34);
               } else if (this.age >= 50) {
                  this.done(16);
               }
            }
            default -> this.done(10);
         }
      }

      private void swim(ServerLevel level, GateB3Fight house) {
         if (house == null) {
            this.depth(false);
            this.done(10);
            return;
         }
         ServerPlayer loud = house.heard(this.getX(), this.getZ(), 16);
         Vec3 to = loud != null ? loud.position() : house.lastRing(60);
         if (to != null) {
            this.face(to.x, to.z, 16);
            double dx = to.x - this.getX(), dz = to.z - this.getZ(), d = Math.hypot(dx, dz), k = Math.min(0.31, d) / Math.max(0.01, d);
            if (house.water(this.stage.x(this.getX() + dx * k), this.stage.z(this.getZ() + dz * k))) {
               this.setPos(this.getX() + dx * k, this.getY(), this.getZ() + dz * k);
            }
            if (this.age > 14 && d < 1.8 && loud != null && house.turn()) {
               this.surface(house, loud.position());
               return;
            }
         }
         if (this.age % 6 == 0) {
            house.ring(this.getX(), this.getZ(), 0.5, GateB3Fight.DARK);
         }
         if (this.age >= 110) {
            // nobody made a ring: it comes up where it is, and has to look for them
            this.surface(house, this.position());
         }
      }

      private void surface(GateB3Fight house, Vec3 at) {
         this.up = new Vec3(at.x, this.floor(), at.z);
         if (!house.water(this.stage.x(at.x), this.stage.z(at.z))) {
            this.up = new Vec3(this.getX(), this.floor(), this.getZ());
         }
         this.act(RISE);
         this.markExactly(this.up.x, this.floor(), this.up.z, 1.3, 16, 0, GateB3Fight.WARN, null);
         this.level().playSound(null, this.up.x, this.floor(), this.up.z, SoundEvents.BUBBLE_COLUMN_UPWARDS_AMBIENT, SoundSource.HOSTILE, 1.0F, 1.4F);
      }

      @Override
      protected boolean canReel() {
         return super.canReel() && !this.flag(UNDER);
      }
   }

   // ---------------------------------------------------------------- the Reed Fisher

   public static final class Fisher extends GateB3Creature {
      public static final int CAST = FIRST, POLE = FIRST + 1;
      public static final double LINE = 10;
      private long cast;

      public Fisher(EntityType<? extends Fisher> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "fisher";
      }

      @Override
      protected void woken(ServerLevel level) {
         this.sound(SoundEvents.BAMBOO_BREAK, 1.0F, 0.7F);
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         long now = level.getGameTime();
         if (this.gap <= 0) {
            if (distance < 3.3 && this.may()) {
               this.act(POLE);
               return;
            }
            if (now > this.cast && distance > 3.8 && distance < LINE - 0.5 && this.hasLineOfSight(hunter) && this.may()) {
               this.cast = now + 110;
               this.act(CAST);
               return;
            }
         }
         this.stalk(hunter, now > this.cast ? 7.5 : 3.0, 1.0);
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         if (this.standing(act)) {
            return;
         }
         if (this.age == 1) {
            this.parried = false;
         }
         ServerPlayer hunter = this.nearest();
         switch (act) {
            case CAST -> {
               if (this.age < 14) {
                  this.turn(hunter, 14);
               }
               if (this.age >= 5 && this.age < 20 && this.age % 4 == 1) {
                  GateB3Fight.lane(level, this.position(), this.getYRot(), LINE, 0.7);
               }
               if (this.age == 14) {
                  this.sound(SoundEvents.FISHING_BOBBER_RETRIEVE, 1.0F, 0.6F);
               }
               if (this.age == 20) {
                  this.sound(SoundEvents.FISHING_BOBBER_THROW, 1.6F, 0.6F);
                  ServerPlayer first = null;
                  for (ServerPlayer one : this.hunters(LINE + 1)) {
                     double d = flat(this.getX(), this.getZ(), one), off = Math.toRadians(this.off(one));
                     if (d <= LINE && off < 1.2 && Math.sin(off) * d < 0.95 && Math.abs(one.getY() - this.getY()) < 2.2 && (first == null || d < flat(this.getX(), this.getZ(), first))) {
                        first = one;
                     }
                  }
                  if (first != null && Fight.hurt(first, this.damageSources().mobAttack(this), this.power(0.5F))) {
                     // hooked: over the water to its feet
                     Vec3 to = this.ahead(2.2);
                     Fight.fling(first, new Vec3(to.x, this.getY(), to.z), 0.9);
                     this.sound(SoundEvents.FISHING_BOBBER_RETRIEVE, 1.6F, 0.9F);
                  }
               }
               if (this.parried) {
                  // the hook was struck aside, and the line pulls it over
                  this.lunge(0.5, 0.1);
                  this.opened(44);
               } else if (this.age >= 50) {
                  this.done(18);
               }
            }
            case POLE -> {
               if (this.age < 12) {
                  this.turn(hunter, 18);
               }
               if (this.age == 7) {
                  this.glint(level, 1.4);
               }
               if (this.age == 15) {
                  this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.0F, 0.8F);
                  this.swing(3.4, 160.0F, 0.8F);
               }
               if (this.parried) {
                  this.opened(30);
               } else if (this.age >= 39) {
                  this.done(22);
               }
            }
            default -> this.done(10);
         }
      }
   }

   // ---------------------------------------------------------------- the Glass Darter

   public static final class Darter extends GateB3Creature {
      public static final int DART = FIRST;
      public static final double FAR = 9;
      private final Set<ServerPlayer> hit = new HashSet<>();
      private float side = 1;

      public Darter(EntityType<? extends Darter> type, Level level) {
         super(type, level);
         this.setNoGravity(true);
         this.moveControl = new MoveControl(this) {
            @Override
            public void tick() {
               if (this.operation == Operation.MOVE_TO) {
                  this.operation = Operation.WAIT;
                  Darter.this.steer(new Vec3(this.wantedX, this.wantedY, this.wantedZ), 0.26);
               }
            }
         };
      }

      @Override
      public String shape() {
         return "darter";
      }

      @Override
      public boolean causeFallDamage(float distance, float by, net.minecraft.world.damagesource.DamageSource source) {
         return false;
      }

      @Override
      protected void woken(ServerLevel level) {
         this.side = this.random.nextBoolean() ? 1 : -1;
         this.sound(SoundEvents.AMETHYST_BLOCK_CHIME, 0.8F, 1.7F);
      }

      private void steer(Vec3 to, double speed) {
         Vec3 d = to.subtract(this.position());
         double l = d.length();
         Vec3 want = l < 0.4 ? Vec3.ZERO : d.scale(Math.min(speed, l * 0.3) / l);
         this.setDeltaMovement(this.getDeltaMovement().scale(0.7).add(want.scale(0.4)));
         this.hasImpulse = true;
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         if (this.gap <= 0 && distance < 8 && distance > 3 && Math.abs(hunter.getY() - this.getY()) < 3 && this.may()) {
            this.act(DART);
            return;
         }
         // it stands off to one side, then to the other, as they do over water
         if (this.tickCount % 50 == 0) {
            this.side = -this.side;
         }
         double a = Math.atan2(this.getZ() - hunter.getZ(), this.getX() - hunter.getX()) + 0.5 * this.side;
         this.steer(new Vec3(hunter.getX() + Math.cos(a) * 5.6, hunter.getY() + 1.7 + 0.3 * Math.sin(this.tickCount * 0.2), hunter.getZ() + Math.sin(a) * 5.6), 0.34);
         this.turn(hunter, 20);
         if (this.tickCount % 34 == 0) {
            this.sound(SoundEvents.BEE_LOOP, 0.3F, 1.8F);
         }
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         if (this.standing(act)) {
            // it hangs low, within reach
            this.setDeltaMovement(0, this.onGround() ? 0 : -0.06, 0);
            return;
         }
         ServerPlayer hunter = this.nearest();
         if (act != DART) {
            this.done(10);
            return;
         }
         if (this.age == 1) {
            this.parried = false;
            this.hit.clear();
            this.sound(SoundEvents.AMETHYST_BLOCK_CHIME, 1.0F, 1.9F);
         }
         if (this.age < 10) {
            this.turn(hunter, 20);
            if (hunter != null) {
               this.steer(new Vec3(this.getX(), hunter.getY() + 0.7, this.getZ()), 0.2);
            }
         } else if (this.age < 14) {
            this.setDeltaMovement(this.getDeltaMovement().scale(0.4));
         }
         if (this.age >= 3 && this.age < 14 && this.age % 4 == 3) {
            GateB3Fight.lane(level, this.position().add(0, 0.2, 0), this.getYRot(), FAR, 0.6);
         }
         if (this.age == 14) {
            this.sound(SoundEvents.TRIDENT_RIPTIDE_1.value(), 0.7F, 1.8F);
         }
         if (this.age >= 14 && this.age < 21 && !this.parried) {
            Vec3 on = this.ahead(1).subtract(this.position());
            this.setDeltaMovement(on.x * 1.28, 0, on.z * 1.28);
            this.hasImpulse = true;
            for (ServerPlayer one : this.hunters(3)) {
               if (flat(this.getX(), this.getZ(), one) < 1.2 && Math.abs(one.getY() + 0.9 - this.getY() - 0.4) < 1.5 && this.hit.add(one)) {
                  Fight.hurt(one, this.damageSources().mobAttack(this), this.power(0.7F));
               }
            }
         }
         if (this.age >= 21 && this.age < 24) {
            this.setDeltaMovement(this.getDeltaMovement().scale(0.3));
         }
         if (this.age >= 24) {
            this.setDeltaMovement(this.getDeltaMovement().x * 0.8, this.y() > 0.7 ? -0.05 : 0, this.getDeltaMovement().z * 0.8);
         }
         if (this.parried) {
            this.opened(40);
         } else if (this.age >= 56) {
            this.done(26 + this.random.nextInt(16));
         }
      }

      private double y() {
         return this.stage == null ? 0 : this.stage.y(this.getY());
      }
   }

   // ---------------------------------------------------------------- the Double: the elite

   public static final class Two extends GateB3Creature {
      public static final int REAP = FIRST, OVER = FIRST + 1, THREE = FIRST + 2;
      /** Flag: the dark half stands up. */
      public static final int TURNED = 1;
      /** Ticks into the turn when it lands. */
      public static final int LANDS = 26;
      private long over, three;

      public Two(EntityType<? extends Two> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "double";
      }

      @Override
      protected int waking() {
         return 34;
      }

      @Override
      protected void woken(ServerLevel level) {
         this.sound(SoundEvents.AMETHYST_BLOCK_RESONATE, 1.6F, 0.6F);
         if (this.house() != null) {
            this.house().splash(this.getX(), this.getZ(), 1.2F);
         }
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         long now = level.getGameTime();
         if (this.gap <= 0) {
            if (now > this.over && distance > 2.5 && distance < 6.2 && this.may()) {
               this.over = now + 150;
               this.act(OVER);
               return;
            }
            if (now > this.three && distance < 14 && distance > 3 && this.may()) {
               this.three = now + 190;
               this.act(THREE);
               return;
            }
            if (distance < 3.7 && this.may()) {
               this.act(REAP);
               return;
            }
         }
         this.stalk(hunter, 2.9, 1.0);
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         if (this.standing(act)) {
            return;
         }
         if (this.age == 1) {
            this.parried = false;
         }
         ServerPlayer hunter = this.nearest();
         GateB3Fight house = this.house();
         switch (act) {
            case REAP -> {
               if (this.age < 13) {
                  this.turn(hunter, 16);
               }
               if (this.age == 8) {
                  this.glint(level, 2.0);
               }
               if (this.age == 17) {
                  this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.4F, 0.6F);
                  Vec3 at = this.ahead(2);
                  Fx.slash(level, at.x, this.getY() + 1.4, at.z, 2, 0.3, GateB3Fight.FOAM);
                  if (this.swing(3.9, 200.0F, 1.0F) > 0 && hunter != null && flat(this.getX(), this.getZ(), hunter) < 4.4) {
                     Wounds.add(hunter, Wounds.Kind.BLEED, this, 1);
                  }
               }
               if (this.parried) {
                  this.opened(38);
               } else if (this.age >= 45) {
                  this.done(22);
               }
            }
            case OVER -> {
               if (this.age < 16) {
                  this.turn(hunter, 9);
               }
               if (this.age >= 4 && this.age < LANDS && this.age % 4 == 0) {
                  GateB3Fight.lane(level, this.position(), this.getYRot(), 6, 1.3);
               }
               if (this.age == LANDS) {
                  double a = Math.toRadians(this.getYRot()), dx = -Math.sin(a), dz = Math.cos(a);
                  for (ServerPlayer one : this.hunters(9)) {
                     double x = one.getX() - this.getX(), z = one.getZ() - this.getZ(), on = x * dx + z * dz, off = Math.abs(x * dz - z * dx);
                     if (on > -0.8 && on < 6.2 && off < 1.6 && Math.abs(one.getY() - this.getY()) < 2.4 && this.burnt(one, 1.5F)) {
                        Fight.throwBack(one, this.getX(), this.getZ(), 5, 0.4);
                     }
                  }
                  if (house != null) {
                     Vec3 at = this.ahead(3.4);
                     house.splash(at.x, at.z, 1.6F);
                  }
                  this.sound(SoundEvents.GENERIC_EXPLODE.value(), 0.7F, 1.4F);
                  this.flag(TURNED, !this.flag(TURNED));
                  // it has gone over: it stands a stride further on
                  this.lunge(0.7, 0);
               }
               if (this.age >= 62) {
                  this.done(22);
               }
            }
            case THREE -> {
               this.turn(hunter, 5);
               if (this.age == 1) {
                  this.sound(SoundEvents.AMETHYST_BLOCK_CHIME, 1.8F, 0.5F);
                  var all = this.hunters(18);
                  for (int i = 0; i < 3; i++) {
                     Vec3 at = all.isEmpty() ? this.ahead(4 + i * 2) : all.get(i % all.size()).position();
                     if (i > 0 && !all.isEmpty()) {
                        double a = this.random.nextDouble() * Math.PI * 2;
                        at = at.add(Math.cos(a) * 2.8, 0, Math.sin(a) * 2.8);
                     }
                     Vec3 to = at;
                     this.markExactly(to.x, to.y, to.z, 1.7, 24 + i * 5, 0.8F, GateB3Fight.WARN, () -> {
                        if (house != null) {
                           house.splash(to.x, to.z, 1.0F);
                        }
                        Fx.shards(level, to.x, to.y + 0.8, to.z, 10, 0.2, 0.5, GateB3Fight.WHITE);
                     });
                  }
               }
               if (this.age >= 60) {
                  this.done(20);
               }
            }
            default -> this.done(10);
         }
      }
   }
}
