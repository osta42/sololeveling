package com.sololeveling;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** The Queen's courtiers: the Usher with the needle, the Cupbearer who pours, the Chandler with his door of wax, and the Sealer. */
public final class GateB1Court {
   private GateB1Court() {
   }

   // ---------------------------------------------------------------- the Usher

   /** Thin, stiff and polite. It circles, and one at a time goes in; if a hunter is stuck in honey, two do. */
   public static final class Usher extends GateB1Courtier {
      public static final int NEEDLE = FIRST, TAILS = FIRST + 1, LAST = FIRST + 2;
      private Vec3 land = Vec3.ZERO;
      private int landed;
      private long tails;
      /** The moment it dies of its last service, whatever becomes of that. */
      private int doom;
      private boolean hit;

      public Usher(EntityType<? extends Usher> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "usher";
      }

      @Override
      protected double senses() {
         return 9.0;
      }

      @Override
      protected void woken(ServerLevel level) {
         this.sound(SoundEvents.AMETHYST_BLOCK_HIT, 0.8F, 1.6F);
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         GateB1Fight court = this.court();
         boolean held = court != null && court.honey.in(hunter);
         if (this.doom == 0 && this.getHealth() < this.getMaxHealth() * 0.3F && this.gap <= 4 && distance < 14) {
            this.act(LAST);
            return;
         }
         boolean mine = court == null || court.turn(this, hunter, held);
         if (this.gap <= 0 && mine) {
            if (distance > 3.0 && distance < 7.0 && level.getGameTime() > this.tails && this.random.nextInt(3) == 0 && this.behind(hunter) != null) {
               this.act(TAILS);
            } else if (distance < 3.5) {
               this.act(NEEDLE);
            } else {
               this.stalk(hunter, 2.6, 1.15);
            }
            return;
         }
         // round the hunter, as far from the others as there is room
         List<GateB1Courtier> all = this.friends(24.0);
         int at = 0, of = 1;
         for (GateB1Courtier one : all) {
            if (one instanceof Usher) {
               of++;
               at += one.getId() < this.getId() ? 1 : 0;
            }
         }
         double a = level.getGameTime() * 0.012 + Math.PI * 2 * at / of;
         this.walk(new Vec3(hunter.getX() + Math.cos(a) * 5, hunter.getY(), hunter.getZ() + Math.sin(a) * 5), 0.9);
         if (this.getNavigation().isDone()) {
            this.turn(hunter, 14);
         }
      }

      /** Where it would come down behind the hunter: on this same floor, or nowhere. */
      private Vec3 behind(ServerPlayer hunter) {
         Vec3 way = hunter.position().subtract(this.position()).multiply(1, 0, 1);
         if (way.lengthSqr() < 0.2) {
            return null;
         }
         Vec3 to = hunter.position().add(way.normalize().scale(2.4));
         GateB1Fight court = this.court();
         if (court == null) {
            return to;
         }
         double y = court.place.ground(court.stage.x(to.x), court.stage.z(to.z));
         return Double.isNaN(y) || Math.abs(court.stage.world(0, y, 0).y - this.getY()) > 1.1 ? null : new Vec3(to.x, court.stage.world(0, y, 0).y, to.z);
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         if (this.standing(act)) {
            return;
         }
         ServerPlayer hunter = this.nearest();
         switch (act) {
            case NEEDLE -> {
               if (this.age == 1) {
                  this.parried = false;
               }
               if (this.age < 11) {
                  this.turn(hunter, 25);
               }
               if (this.age == 5) {
                  this.flash(level, this.ahead(0.7).add(0, 1.9, 0));
               }
               if (this.age == 13) {
                  this.sound(SoundEvents.TRIDENT_THROW.value(), 0.7F, 1.8F);
                  this.lunge(0.55, 0.05);
               }
               if (this.age == 15) {
                  this.swing(3.0, 50.0F, 0.7F);
               }
               if (this.parried) {
                  // it stumbles past
                  this.lunge(0.3, 0.05);
                  this.opened(25);
                  return;
               }
               if (this.age >= 25) {
                  this.done(40);
               }
            }
            case TAILS -> {
               if (this.age == 1) {
                  this.parried = false;
                  this.landed = 0;
                  this.tails = level.getGameTime() + 90;
                  Vec3 to = hunter == null ? null : this.behind(hunter);
                  if (to == null) {
                     this.done(8);
                     return;
                  }
                  this.land = to;
                  this.sound(SoundEvents.BEE_LOOP_AGGRESSIVE, 0.9F, 1.6F);
               }
               if (this.age < 14) {
                  if (this.age % 3 == 1) {
                     circle(level, this.land.x, this.land.y + 0.15, this.land.z, 0.8, WHITE, 8);
                  }
                  this.face(this.land.x, this.land.z, 25);
               } else if (this.age == 14) {
                  Fight.fling(this, this.land, 0.62);
               } else if (this.landed == 0) {
                  this.fallDistance = 0;
                  if (this.age > 17 && this.onGround() || this.age > 40) {
                     this.landed = this.age;
                  }
               } else {
                  int since = this.age - this.landed;
                  if (since < 7) {
                     this.turn(hunter, 40);
                  }
                  if (since == 2) {
                     this.flash(level, this.position().add(0, 1.6, 0));
                  }
                  if (since == 8) {
                     this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 0.8F, 1.5F);
                     this.swing(2.6, 160.0F, 0.6F);
                  }
                  if (this.parried) {
                     this.opened(22);
                  } else if (since >= 20) {
                     this.done(50);
                  }
               }
            }
            case LAST -> {
               if (this.age == 1) {
                  this.parried = false;
                  this.hit = false;
                  this.doom = this.tickCount + 24 + 30 + 20;
                  this.sound(SoundEvents.AMETHYST_CLUSTER_BREAK, 1.0F, 1.4F);
               }
               if (this.age < 24) {
                  this.turn(hunter, 25);
                  if (this.age % 4 == 1) {
                     this.sound(SoundEvents.BEE_LOOP_AGGRESSIVE, 0.7F, 0.9F + this.age * 0.045F);
                     circle(level, this.getX(), this.getY() + 0.15, this.getZ(), 1.4, RED, 10);
                  }
               } else if (this.age < 54 && !this.hit) {
                  if (hunter != null) {
                     this.turn(hunter, 9);
                     Vec3 to = this.ahead(1).subtract(this.position());
                     double pace = this.honeyed() ? 0.22 : 0.5;
                     this.setDeltaMovement(to.x * pace, Math.min(0, this.getDeltaMovement().y), to.z * pace);
                     this.hasImpulse = true;
                     for (ServerPlayer one : this.hunters(4.0)) {
                        if (flat(this.getX(), this.getZ(), one) < 1.4 && Math.abs(one.getY() - this.getY()) < 1.8) {
                           this.hit = true;
                           if (Fight.hurt(one, this.damageSources().mobAttack(this), this.power(1.2F))) {
                              Fight.throwBack(one, this.getX(), this.getZ(), 2.0, 0.3);
                              Wounds.add(one, Wounds.Kind.VENOM, this, 2);
                              this.sound(SoundEvents.BEE_STING, 1.0F, 0.8F);
                           }
                           break;
                        }
                     }
                  }
               } else {
                  this.setDeltaMovement(0, Math.min(0, this.getDeltaMovement().y), 0);
               }
            }
            default -> this.done(10);
         }
      }

      @Override
      protected void always(ServerLevel level) {
         super.always(level);
         if (this.doom > 0 && this.tickCount >= this.doom && this.isAlive()) {
            this.roomHurt(this.getMaxHealth() * 4);
         }
      }

      @Override
      public void die(DamageSource source) {
         super.die(source);
         this.sound(SoundEvents.AMETHYST_BLOCK_FALL, 0.8F, 0.7F);
      }
   }

   // ---------------------------------------------------------------- the Cupbearer

   /** Nearly all belly, and that full of honey. It pours from afar, mends the others, and bursts. */
   public static final class Cupbearer extends GateB1Courtier {
      public static final int LADLE = FIRST, TOP_UP = FIRST + 1, SHOVE = FIRST + 2, REFILL = FIRST + 3, FLAT = FIRST + 4;
      private Vec3 aim = Vec3.ZERO;
      private GateB1Courtier friend;
      private long mends;

      public Cupbearer(EntityType<? extends Cupbearer> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "cupbearer";
      }

      /** Pours left: its form is 1 when it is full, 4 when it is empty. */
      private int left() {
         return 4 - this.form();
      }

      @Override
      protected double senses() {
         return 8.0;
      }

      @Override
      protected double throwing() {
         return 5.0;
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         GateB1Fight court = this.court();
         if (this.gap <= 0) {
            if (distance < 2.6) {
               this.act(SHOVE);
               return;
            }
            if (this.left() == 0) {
               GateB1Honey.Pool pool = court == null ? null : court.honey.nearest(court.stage.x(this.getX()), court.stage.z(this.getZ()), 16);
               Vec3 at = pool == null ? null : court.stage.world(pool.x, pool.y, pool.z);
               if (at == null || at.distanceToSqr(this.position()) < Math.pow(pool.r + 1.4, 2) || this.gap < -160) {
                  this.act(REFILL);
               } else {
                  this.gap--;
                  this.walk(at, 1.1);
               }
               return;
            }
            if (level.getGameTime() > this.mends) {
               this.friend = null;
               for (GateB1Courtier one : this.friends(8.0)) {
                  if (!(one instanceof Sealer) && (one.getHealth() < one.getMaxHealth() * 0.7F || one instanceof Chandler c && c.bare())) {
                     this.friend = one;
                     break;
                  }
               }
               if (this.friend != null) {
                  this.act(TOP_UP);
                  return;
               }
            }
            if (distance > 4.5 && distance < 13.0 && this.hasLineOfSight(hunter)) {
               this.act(LADLE);
               return;
            }
         }
         // behind a Chandler if there is one, else seven to eleven off
         Vec3 away = this.position().subtract(hunter.position()).multiply(1, 0, 1);
         for (GateB1Courtier one : this.friends(14.0)) {
            if (one instanceof Chandler) {
               Vec3 past = one.position().subtract(hunter.position()).multiply(1, 0, 1);
               if (past.lengthSqr() > 1) {
                  this.walk(one.position().add(past.normalize().scale(3.0)), 1.0);
                  return;
               }
            }
         }
         if (distance < 7.0 && away.lengthSqr() > 0.1) {
            this.walk(this.position().add(away.normalize().scale(4.0)), 1.1);
         } else if (distance > 11.0 || !this.hasLineOfSight(hunter)) {
            this.stalk(hunter, 9.0, 1.0);
         } else {
            this.getNavigation().stop();
            this.turn(hunter, 12);
         }
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         if (this.standing(act)) {
            return;
         }
         ServerPlayer hunter = this.nearest();
         switch (act) {
            case LADLE -> {
               if (this.age == 1) {
                  if (hunter == null) {
                     this.done(10);
                     return;
                  }
                  this.aim = hunter.position().add(hunter.getDeltaMovement().multiply(6, 0, 6));
                  GateB1Fight court = this.court();
                  double ground = court == null ? Double.NaN : court.place.ground(court.stage.x(this.aim.x), court.stage.z(this.aim.z));
                  this.aim = new Vec3(this.aim.x, Double.isNaN(ground) ? hunter.getY() : court.stage.world(0, ground, 0).y, this.aim.z);
                  this.sound(SoundEvents.HONEY_BLOCK_SLIDE, 1.2F, 0.7F);
                  Vec3 at = this.aim;
                  int id = this.getId();
                  this.warned(at.x, at.y, at.z, 1.7, 30, 0.6F, () -> {
                     this.sound(SoundEvents.HONEY_BLOCK_FALL, 1.0F, 0.8F);
                     GateB1Fight now = this.court();
                     if (now != null) {
                        now.honey.pour(now.stage.x(at.x), now.stage.z(at.z), 1.8, 200, id);
                     }
                  });
               }
               this.face(this.aim.x, this.aim.z, 20);
               if (this.age == 18) {
                  this.form(this.form() + 1);
                  this.sound(SoundEvents.TRIDENT_THROW.value(), 0.6F, 0.7F);
               }
               if (this.age >= 18 && this.age <= 30) {
                  this.gob(level, (this.age - 18) / 12.0);
               }
               if (this.age >= 38) {
                  this.done(70);
               }
            }
            case TOP_UP -> {
               if (this.age == 1) {
                  this.mends = level.getGameTime() + 160;
                  this.sound(SoundEvents.BEEHIVE_DRIP, 1.2F, 0.8F);
               }
               if (this.friend == null || !this.friend.isAlive() || this.friend.distanceToSqr(this) > 100) {
                  this.done(20);
                  return;
               }
               this.face(this.friend.getX(), this.friend.getZ(), 20);
               Vec3 from = this.ahead(0.8).add(0, 1.9, 0), to = this.friend.position().add(0, this.friend.getBbHeight() * 0.6, 0);
               if (this.age % 2 == 0) {
                  for (int i = 0; i < 6; i++) {
                     double t = (i + this.age % 4 / 4.0) / 6;
                     dust(level, from.lerp(to, t).add(0, -Math.sin(Math.PI * t) * 0.5, 0), GOLD, 1.1F);
                  }
               }
               if (this.age >= 30) {
                  this.friend.heal(this.friend.getMaxHealth() * 0.1F);
                  if (this.friend instanceof Chandler c) {
                     c.mend();
                  }
                  this.form(this.form() + 1);
                  level.sendParticles(ParticleTypes.WAX_ON, to.x, to.y, to.z, 12, 0.5, 0.7, 0.5, 0);
                  this.sound(SoundEvents.HONEYCOMB_WAX_ON, 1.0F, 1.0F);
                  this.done(40);
               }
            }
            case SHOVE -> {
               if (this.age == 1) {
                  this.parried = false;
                  this.sound(SoundEvents.SLIME_BLOCK_BREAK, 0.8F, 0.6F);
               }
               if (this.age < 10) {
                  this.turn(hunter, 20);
               }
               if (this.age == 4) {
                  this.flash(level, this.ahead(0.8).add(0, 1.0, 0));
               }
               if (this.age == 14) {
                  this.sound(SoundEvents.HONEY_BLOCK_FALL, 1.0F, 1.2F);
                  this.swing(2.4, 120.0F, 0.5F);
               }
               if (this.parried) {
                  this.parried = false;
                  this.act(FLAT);
               } else if (this.age >= 26) {
                  this.done(60);
               }
            }
            case REFILL -> {
               this.getNavigation().stop();
               if (this.age % 16 == 1) {
                  this.sound(SoundEvents.HONEY_DRINK, 0.7F, 0.6F);
               }
               if (this.age % 27 == 0 && this.form() > 1) {
                  this.form(this.form() - 1);
               }
               if (this.age >= 82) {
                  this.form(1);
                  this.done(20);
               }
            }
            case FLAT -> {
               // on its back, all legs in the air
               if (this.age >= 40) {
                  this.done(20);
               }
            }
            default -> this.done(10);
         }
      }

      /** The honey in the air, from the ladle to where the ring lies. */
      private void gob(ServerLevel level, double t) {
         Vec3 from = this.ahead(0.7).add(0, 1.8, 0), at = from.lerp(this.aim, t).add(0, Math.sin(Math.PI * t) * 2.2, 0);
         level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.HONEY_BLOCK.defaultBlockState()), at.x, at.y, at.z, 9, 0.16, 0.16, 0.16, 0);
         for (int i = 0; i < 4; i++) {
            dust(level, at.add((this.random.nextDouble() - 0.5) * 0.5, (this.random.nextDouble() - 0.5) * 0.5, (this.random.nextDouble() - 0.5) * 0.5), 0xFFA828, 1.8F);
         }
         level.sendParticles(ParticleTypes.FALLING_HONEY, at.x, at.y, at.z, 1, 0.1, 0, 0.1, 0);
      }

      @Override
      public boolean hurt(DamageSource source, float amount) {
         boolean hurt = super.hurt(source, amount);
         if (hurt && !this.level().isClientSide && this.act() == TOP_UP && this.isAlive()) {
            this.sound(SoundEvents.GLASS_BREAK, 0.6F, 1.5F);
            this.done(50);
         }
         return hurt;
      }

      @Override
      public void die(DamageSource source) {
         super.die(source);
         this.sound(SoundEvents.HONEY_BLOCK_SLIDE, 1.3F, 0.5F);
      }

      @Override
      protected void tickDeath() {
         super.tickDeath();
         if (this.deathTime == 16 && this.level() instanceof ServerLevel level) {
            this.sound(SoundEvents.SLIME_BLOCK_BREAK, 1.6F, 0.5F);
            this.sound(SoundEvents.HONEY_BLOCK_BREAK, 1.6F, 0.6F);
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.HONEY_BLOCK.defaultBlockState()), this.getX(), this.getY() + 0.8, this.getZ(), 90, 0.9, 0.6, 0.9, 0.2);
            Fx.ring(level, this.getX(), this.getY() + 0.2, this.getZ(), GOLD);
            GateB1Fight court = this.court();
            if (court == null || court.stage.won) {
               return;
            }
            court.honey.pour(court.stage.x(this.getX()), court.stage.z(this.getZ()), 3.0, 300, this.getId());
            for (ServerPlayer hunter : this.hunters(6.0)) {
               if (flat(this.getX(), this.getZ(), hunter) <= 3.0 && Math.abs(hunter.getY() - this.getY()) < 2.5 && this.burnt(hunter, 0.4F)) {
                  Fight.throwBack(hunter, this.getX(), this.getZ(), 1.5, 0.25);
               }
            }
            for (GateB1Courtier one : this.friends(3.6)) {
               one.stick(40);
            }
         }
      }
   }

   // ---------------------------------------------------------------- the Chandler

   /** Broad and slow, five candles on its hump, a door of wax before it. From the front most of a blow is lost in the wax. */
   public static final class Chandler extends GateB1Courtier {
      public static final int DOOR = FIRST, WALL = FIRST + 1, WICKS = FIRST + 2;
      /** What its art is told: the first crack, the second, no plate. */
      public static final int CRACK1 = 1, CRACK2 = 2, BARE = 3;
      private final Set<Integer> hit = new HashSet<>();
      private float worn;
      private long walls, wicks;
      private float yaw;

      public Chandler(EntityType<? extends Chandler> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "chandler";
      }

      @Override
      protected double senses() {
         return 8.0;
      }

      @Override
      protected int waking() {
         return 26;
      }

      @Override
      protected int dying() {
         return 34;
      }

      boolean bare() {
         return this.flag(BARE);
      }

      /** Its plate is whole again. */
      void mend() {
         this.worn = 0;
         this.show();
         this.quick(false);
      }

      private void show() {
         float whole = this.getMaxHealth() * 0.15F;
         this.flag(CRACK1, this.worn > whole * 0.33F);
         this.flag(CRACK2, this.worn > whole * 0.66F);
         this.flag(BARE, this.worn >= whole);
      }

      private void quick(boolean on) {
         var speed = this.getAttribute(Attributes.MOVEMENT_SPEED);
         var id = net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(SoloLeveling.MODID, "gb1_bare");
         if (speed != null) {
            speed.removeModifier(id);
            if (on) {
               speed.addTransientModifier(new AttributeModifier(id, 0.3, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
            }
         }
      }

      private void wear(float amount) {
         if (this.bare()) {
            return;
         }
         this.worn += amount;
         this.show();
         Vec3 at = this.ahead(1.1).add(0, 1.2, 0);
         this.sound(SoundEvents.DEEPSLATE_HIT, 1.0F, 0.6F);
         if (this.level() instanceof ServerLevel level) {
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.SMOOTH_SANDSTONE.defaultBlockState()), at.x, at.y, at.z, this.bare() ? 60 : 8, 0.5, 0.7, 0.5, 0.1);
         }
         if (this.bare()) {
            this.sound(SoundEvents.SHIELD_BREAK, 1.2F, 0.7F);
            this.quick(true);
         }
      }

      @Override
      protected float takes(DamageSource source) {
         float share = super.takes(source);
         var from = source.getEntity();
         if (this.bare() || this.act() == OPEN || this.act() == REEL || from == null) {
            return share;
         }
         float to = (float)Math.toDegrees(net.minecraft.util.Mth.atan2(from.getZ() - this.getZ(), from.getX() - this.getX())) - 90.0F;
         return Math.abs(net.minecraft.util.Mth.wrapDegrees(to - this.getYRot())) > 80.0F ? share : share * 0.3F;
      }

      @Override
      public boolean hurt(DamageSource source, float amount) {
         boolean plate = !this.level().isClientSide && !this.asleep() && source.getEntity() instanceof ServerPlayer && this.takes(source) < 0.5F;
         boolean hurt = super.hurt(source, amount);
         if (hurt && plate) {
            this.wear(amount * 0.7F);
         }
         return hurt;
      }

      /** It comes round slowly, in honey half as fast, however its feet go. */
      @Override
      public void tick() {
         this.yaw = this.getYRot();
         super.tick();
         if (!this.level().isClientSide && this.isAlive() && !this.asleep()) {
            float turned = net.minecraft.util.Mth.approachDegrees(this.yaw, this.getYRot(), this.honeyed() ? 2.0F : this.bare() ? 9.0F : 4.0F);
            this.setYRot(turned);
            this.yBodyRot = turned;
            this.setYHeadRot(turned);
         }
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         if (this.gap <= 0) {
            long now = level.getGameTime();
            if (this.bare()) {
               if (distance < 3.4 && this.off(hunter) < 50) {
                  this.act(DOOR);
                  return;
               }
            } else if (distance < 5.6 && this.off(hunter) < 30) {
               this.act(DOOR);
               return;
            } else if (now > this.walls && distance > 5 && distance < 12 && this.off(hunter) < 40 && this.friends(12).stream().anyMatch(m -> m instanceof Cupbearer) && this.wallAt() != null) {
               this.act(WALL);
               return;
            }
            if (now > this.wicks && distance > 3.5 && distance < 11) {
               this.act(WICKS);
               return;
            }
         }
         this.stalk(hunter, this.bare() ? 2.4 : 3.2, 1.0);
      }

      /** The five by two blocks its wall would stand in, or null if they are not free. */
      private BlockPos[] wallAt() {
         GateB1Fight court = this.court();
         if (court == null) {
            return null;
         }
         double a = Math.toRadians(this.getYRot());
         Vec3 middle = this.ahead(3.0);
         BlockPos[] cells = new BlockPos[14];
         int n = 0;
         for (int i = -3; i <= 3; i++) {
            double x = middle.x + Math.cos(a) * i * 0.8, z = middle.z + Math.sin(a) * i * 0.8, lx = court.stage.x(x), lz = court.stage.z(z), ground = court.place.ground(lx, lz);
            if (Double.isNaN(ground) || Math.abs(court.stage.world(0, ground, 0).y - this.getY()) > 0.6 || court.way(lx, lz)) {
               return null;
            }
            BlockPos at = BlockPos.containing(x, this.getY() + 0.1, z);
            for (ServerPlayer one : this.hunters(16.0)) {
               if (flat(x, z, one) < 1.6) {
                  return null;
               }
            }
            if (!court.honey.empty(at) || !court.honey.empty(at.above())) {
               return null;
            }
            cells[n++] = at;
            cells[n++] = at.above();
         }
         return cells;
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         if (this.standing(act)) {
            return;
         }
         ServerPlayer hunter = this.nearest();
         switch (act) {
            case DOOR -> {
               if (this.bare()) {
                  this.sweep(level, hunter);
                  return;
               }
               if (this.age == 1) {
                  this.parried = false;
                  this.hit.clear();
                  this.sound(SoundEvents.DEEPSLATE_HIT, 1.2F, 0.5F);
               }
               if (this.age < 15) {
                  this.turn(hunter, 20);
               }
               if (this.age < 20) {
                  if (this.age % 4 == 1) {
                     lane(level, this.position(), this.getYRot(), 6.4, 1.2);
                  }
               } else if (this.age < 28) {
                  if (this.age == 20) {
                     this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.2F, 0.5F);
                  }
                  this.lunge(this.honeyed() ? 0.3 : 0.7, 0);
                  Vec3 front = this.ahead(1.2);
                  for (ServerPlayer one : this.hunters(5.0)) {
                     if (flat(front.x, front.z, one) < 1.55 && Math.abs(one.getY() - this.getY()) < 2.4 && this.hit.add(one.getId())
                        && Fight.hurt(one, this.damageSources().mobAttack(this), this.power(1.1F))) {
                        Fight.throwBack(one, this.getX(), this.getZ(), 7.0, 0.4);
                        Wounds.add(one, Wounds.Kind.DENT, this, 1);
                     }
                  }
               }
               if (this.parried) {
                  this.setDeltaMovement(Vec3.ZERO);
                  this.wear(this.getMaxHealth() * 0.05F);
                  this.opened(24);
               } else if (this.age >= 44) {
                  this.done(80);
               }
            }
            case WALL -> {
               if (this.age == 1 || this.age == 13) {
                  this.sound(SoundEvents.DEEPSLATE_HIT, 1.6F, 0.4F);
                  Vec3 foot = this.ahead(1.2);
                  Fx.ring(level, foot.x, foot.y + 0.1, foot.z, GOLD);
               }
               if (this.age % 4 == 1 && this.age < 26) {
                  double a = Math.toRadians(this.getYRot());
                  Vec3 middle = this.ahead(3.0);
                  for (int i = -5; i <= 5; i++) {
                     dust(level, middle.add(Math.cos(a) * i * 0.5, 0.15, Math.sin(a) * i * 0.5), GOLD, 1.3F);
                  }
               }
               if (this.age == 26) {
                  this.walls = level.getGameTime() + 240;
                  BlockPos[] cells = this.wallAt();
                  GateB1Fight court = this.court();
                  if (cells != null && court != null) {
                     court.wall(cells, this.ahead(3.0), this.getYRot());
                  }
               }
               if (this.age >= 40) {
                  this.done(60);
               }
            }
            case WICKS -> {
               if (this.age == 1) {
                  this.wicks = level.getGameTime() + 190;
                  this.sound(SoundEvents.CANDLE_AMBIENT, 1.6F, 0.6F);
                  if (hunter == null) {
                     this.done(10);
                     return;
                  }
                  double from = this.random.nextDouble() * Math.PI * 2;
                  for (int i = 0; i < 3; i++) {
                     double a = from + Math.PI * 2 * i / 3, x = hunter.getX() + Math.cos(a) * 2.5, z = hunter.getZ() + Math.sin(a) * 2.5, y = hunter.getY();
                     boolean burns = i == 0;
                     this.warned(x, y, z, 1.4, 22, 0.6F, () -> {
                        level.sendParticles(ParticleTypes.SMALL_FLAME, x, y + 0.3, z, 24, 0.8, 0.3, 0.8, 0.02);
                        this.sound(SoundEvents.CANDLE_EXTINGUISH, 1.0F, 0.7F);
                        for (ServerPlayer one : this.hunters(16.0)) {
                           if (burns && flat(x, z, one) < 1.4 * WIDER && Math.abs(one.getY() - y) < 2) {
                              Wounds.add(one, Wounds.Kind.BURN, this, 1);
                           }
                        }
                     });
                  }
               }
               if (this.age < 20) {
                  this.turn(hunter, 10);
               }
               if (this.age >= 36) {
                  this.done(40);
               }
            }
            default -> this.done(10);
         }
      }

      /** Without its plate it has only its arms. */
      private void sweep(ServerLevel level, ServerPlayer hunter) {
         if (this.age == 1) {
            this.parried = false;
         }
         if (this.age < 13) {
            this.turn(hunter, 12);
         }
         if (this.age == 5) {
            this.flash(level, this.ahead(0.8).add(0, 1.6, 0));
         }
         if (this.age == 18) {
            this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.0F, 0.6F);
            this.swing(3.2, 150.0F, 0.9F);
         }
         if (this.parried) {
            this.opened(28);
         } else if (this.age >= 32) {
            this.done(36);
         }
      }

      @Override
      protected void tickDeath() {
         super.tickDeath();
         if (this.deathTime % 5 == 1 && this.deathTime < 26) {
            this.sound(SoundEvents.CANDLE_EXTINGUISH, 1.0F, 1.2F - this.deathTime * 0.02F);
         }
      }
   }

   // ---------------------------------------------------------------- the Sealer

   /** It shut them all in, and is still at it. No face: a seal. */
   public static final class Sealer extends GateB1Courtier {
      public static final int STAMP = FIRST, CROSS = FIRST + 1, SEALED = FIRST + 2, DRIP = FIRST + 3, HOLDS = FIRST + 4;
      private Vec3 spot = Vec3.ZERO, first;
      private int turned;
      private long seals, drips;
      private ServerPlayer held;

      public Sealer(EntityType<? extends Sealer> type, Level level) {
         super(type, level, BossEvent.BossBarColor.YELLOW);
      }

      @Override
      public String shape() {
         return "sealer";
      }

      @Override
      protected double senses() {
         return 11.0;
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
         this.sound(SoundEvents.FIRE_EXTINGUISH, 1.0F, 0.6F);
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         if (this.first == null) {
            this.first = this.position();
         }
         long now = level.getGameTime();
         if (this.gap <= 0) {
            if (now > this.drips && this.getHealth() < this.getMaxHealth() * 0.5F && distance < 9) {
               this.act(DRIP);
               return;
            }
            if (now > this.seals && distance < 5.4 && distance > 1.8 && Holds.can(hunter)) {
               this.act(SEALED);
               return;
            }
            if (distance < 4.8 && (distance < 3.4 || this.random.nextBoolean())) {
               this.act(CROSS);
               return;
            }
            if (distance < 6.6) {
               this.act(STAMP);
               return;
            }
         }
         boolean home = this.stage instanceof GateStage gate && gate.clear != GateRoll.Clear.HOLD;
         if (home && this.first.distanceToSqr(this.position()) > 24 * 24) {
            this.walk(this.first, 1.0);
         } else {
            this.stalk(hunter, 3.6, 1.0);
         }
         if (this.tickCount % 36 == 0 && this.getDeltaMovement().horizontalDistanceSqr() > 0.001) {
            // the pole goes down at every third step
            Vec3 at = this.ahead(0.8);
            level.sendParticles(ParticleTypes.SMALL_FLAME, at.x, at.y + 0.1, at.z, 5, 0.3, 0, 0.3, 0);
            this.sound(SoundEvents.CANDLE_PLACE, 0.8F, 0.5F);
         }
      }

      private void burnRound(ServerLevel level, Vec3 at, double reach) {
         for (ServerPlayer one : this.hunters(16.0)) {
            if (flat(at.x, at.z, one) < reach && Math.abs(one.getY() - at.y) < 2) {
               Wounds.add(one, Wounds.Kind.BURN, this, 1);
            }
         }
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         if (this.standing(act)) {
            return;
         }
         ServerPlayer hunter = this.nearest();
         switch (act) {
            case STAMP -> {
               if (this.age == 1) {
                  if (hunter == null) {
                     this.done(10);
                     return;
                  }
                  Vec3 way = hunter.position().subtract(this.position()).multiply(1, 0, 1);
                  double far = way.length();
                  this.spot = far < 0.3 ? this.ahead(2) : this.position().add(way.scale(Math.min(1, 6.0 / far)));
                  this.spot = new Vec3(this.spot.x, hunter.getY(), this.spot.z);
                  this.sound(SoundEvents.FIRE_EXTINGUISH, 0.8F, 1.4F);
                  Vec3 at = this.spot;
                  this.warned(at.x, at.y, at.z, 2.2, 24, 1.5F, () -> {
                     this.sound(SoundEvents.GENERIC_EXPLODE.value(), 0.8F, 1.4F);
                     this.sound(SoundEvents.LAVA_EXTINGUISH, 0.8F, 0.8F);
                     this.burnRound(level, at, 2.2);
                     this.patch(at.x, at.y, at.z, 1.7, 60, false);
                  });
               }
               this.face(this.spot.x, this.spot.z, 18);
               if (this.age >= 14 && this.age < 24 && this.spot.distanceToSqr(this.position()) > 2.6 * 2.6) {
                  this.lunge(0.34, 0);
               }
               // the stamp sticks for a second and a half
               if (this.age >= 56) {
                  this.done(60);
               }
            }
            case CROSS -> {
               if (this.age == 1) {
                  this.turned = 0;
                  this.parried = false;
               }
               if (this.age < 15 || this.age > 19 && this.age < 28) {
                  this.turn(hunter, 14);
               }
               if (this.age == 7 || this.age == 22) {
                  this.flash(level, this.ahead(1).add(0, 2.2, 0));
               }
               if (this.age == 18 || this.age == 30) {
                  this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.2F, 0.5F);
                  this.lunge(0.3, 0);
                  this.swing(4.6, 150.0F, this.age == 18 ? 0.8F : 0.9F);
                  if (this.parried) {
                     this.parried = false;
                     this.turned++;
                  }
               }
               if (this.turned >= 2) {
                  this.opened(46);
               } else if (this.age >= 46) {
                  this.done(50);
               }
            }
            case SEALED -> {
               if (this.age == 1) {
                  this.parried = false;
                  this.held = null;
                  this.seals = level.getGameTime() + 220;
                  this.sound(SoundEvents.HONEY_BLOCK_SLIDE, 1.2F, 0.5F);
               }
               if (this.age < 18) {
                  this.turn(hunter, 14);
               }
               if (this.age < 22) {
                  if (this.age % 4 == 1) {
                     lane(level, this.position(), this.getYRot(), 5.4, 0.9);
                  }
                  Vec3 palm = this.ahead(1.0).add(0, 1.9, 0);
                  level.sendParticles(ParticleTypes.FALLING_HONEY, palm.x, palm.y, palm.z, 1, 0.15, 0.1, 0.15, 0);
               } else if (this.age < 29) {
                  this.lunge(0.5, 0);
                  for (ServerPlayer one : this.hunters(6.0)) {
                     if (flat(this.getX(), this.getZ(), one) < 2.0 && this.off(one) < 60 && Math.abs(one.getY() - this.getY()) < 2.4) {
                        boolean struck = Fight.hurt(one, this.damageSources().mobAttack(this), this.power(0.5F));
                        this.setDeltaMovement(Vec3.ZERO);
                        if (struck && !this.parried && Holds.seize(this, one, 40, 1.6, 0.2, this::shut)) {
                           this.held = one;
                           this.sound(SoundEvents.HONEYCOMB_WAX_ON, 1.4F, 0.5F);
                           this.act(HOLDS);
                        } else {
                           this.opened(this.parried ? 40 : 20);
                        }
                        return;
                     }
                  }
               } else if (this.age >= 46) {
                  this.done(40);
               }
            }
            case HOLDS -> {
               if (this.held != null && this.age % 3 == 0) {
                  // wax rises round them, cell by cell
                  double up = Math.min(1.9, this.age * 0.06);
                  for (int i = 0; i < 6; i++) {
                     double a = Math.PI / 3 * i;
                     dust(level, this.held.position().add(Math.cos(a) * 0.75, up, Math.sin(a) * 0.75), 0xE8D2A0, 2.0F);
                  }
               }
               if (this.age == 24) {
                  this.sound(SoundEvents.FIRE_EXTINGUISH, 0.9F, 1.4F);
               }
               if (this.age > 3 && Holds.of(this) == null || this.age > 60) {
                  this.held = null;
                  this.opened(40);
               }
            }
            case DRIP -> {
               if (this.age == 1) {
                  this.drips = level.getGameTime() + 260;
                  this.sound(SoundEvents.HONEY_BLOCK_BREAK, 1.4F, 0.5F);
                  double from = this.random.nextDouble() * Math.PI * 2;
                  for (int i = 0; i < 5; i++) {
                     double a = from + Math.PI * 2 * i / 5, d = 3.4 + 4 * this.random.nextDouble();
                     Vec3 at = i == 0 && hunter != null ? hunter.position() : this.position().add(Math.cos(a) * d, 0, Math.sin(a) * d);
                     this.warned(at.x, at.y, at.z, 1.3, 26, 0.6F, () -> {
                        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.SMOOTH_SANDSTONE.defaultBlockState()), at.x, at.y + 0.3, at.z, 26, 0.6, 0.3, 0.6, 0.05);
                        this.sound(SoundEvents.CANDLE_FALL, 1.4F, 0.6F);
                     });
                  }
               }
               if (this.age >= 44) {
                  this.done(50);
               }
            }
            default -> this.done(10);
         }
      }

      /** The stamp on the lid. */
      private void shut(ServerPlayer hunter) {
         this.sound(SoundEvents.GENERIC_EXPLODE.value(), 0.7F, 1.6F);
         this.sound(SoundEvents.GLASS_BREAK, 1.0F, 0.6F);
         if (this.burnt(hunter, 0.9F)) {
            Fight.throwBack(hunter, this.getX(), this.getZ(), 4.0, 0.35);
         }
         if (this.level() instanceof ServerLevel level) {
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.SMOOTH_SANDSTONE.defaultBlockState()), hunter.getX(), hunter.getY() + 1, hunter.getZ(), 40, 0.5, 0.8, 0.5, 0.1);
         }
      }

      @Override
      public void die(DamageSource source) {
         super.die(source);
         this.sound(SoundEvents.HONEY_BLOCK_SLIDE, 1.6F, 0.4F);
      }

      @Override
      protected void tickDeath() {
         super.tickDeath();
         if (this.deathTime == 34) {
            // it sets the stamp down, neatly
            this.sound(SoundEvents.CANDLE_PLACE, 1.4F, 0.4F);
         }
      }
   }
}
