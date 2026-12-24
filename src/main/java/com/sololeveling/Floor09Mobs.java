package com.sololeveling;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;

/** The four of the Root Chapel ({@link Floor09}): wood that has taken the shape of worship. */
public final class Floor09Mobs {
   static DeferredHolder<EntityType<?>, EntityType<Kneeler>> kneeler;
   static DeferredHolder<EntityType<?>, EntityType<Censer>> censer;
   static DeferredHolder<EntityType<?>, EntityType<Verger>> verger;
   static DeferredHolder<EntityType<?>, EntityType<Graft>> graft;
   static final int GOLD = 0xFFC850, ORANGE = 0xFF8A30, SAP = 0x40D08C;
   /** Pictures only: the creature steps aside and lets the room play. */
   static final int SHOW_MOMENT = 90, SHOW_END = 91;

   private Floor09Mobs() {
   }

   static void register() {
      kneeler = FloorMob.type(9, "kneeler", Kneeler::new, 0.95F, 2.2F);
      censer = FloorMob.type(9, "censer", Censer::new, 1.35F, 1.95F);
      verger = FloorMob.type(9, "verger", Verger::new, 1.3F, 3.8F);
      graft = FloorMob.type(9, "graft", Graft::new, 1.7F, 4.2F);
   }

   static void attributes(EntityAttributeCreationEvent event) {
      event.put(kneeler.get(), FloorMob.stats(1.0, 1.0, 0.25).build());
      event.put(censer.get(), FloorMob.stats(0.5, 1.0, 0.22).build());
      event.put(verger.get(), FloorMob.stats(2.5, 1.0, 0.19).build());
      event.put(graft.get(), FloorMob.stats(3.0, 1.0, 0.23).build());
   }

   /** What all four share: they mend only by drinking, and roots travel under a floor. */
   public abstract static class Root extends FloorMob {
      public static final int DRINK = 30, SINK = 31, RISE = 32;
      private float drunk, before;
      private boolean drinking, full;
      private int seeking, stuck;
      private Vec3 stood = Vec3.ZERO;

      protected Root(EntityType<? extends Root> type, Level level) {
         super(type, level);
      }

      /** Begins one of its attacks, or walks. */
      protected abstract void brawl(ServerLevel level, ServerPlayer hunter, double distance);

      protected abstract void strike(ServerLevel level, int act);

      protected final Floor09.Fight fight() {
         return Floor09.fight(this.stage);
      }

      /** Nothing mends it but the green. */
      @Override
      public void heal(float amount) {
         if (this.drinking) {
            super.heal(amount);
         }
      }

      @Override
      public boolean hurt(DamageSource source, float amount) {
         if (!this.level().isClientSide && this.asleep() && this.group() == 4 && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) && this.fight() != null && !this.fight().drunk) {
            // the tree wakes first
            this.fight().moment();
            return false;
         }
         return super.hurt(source, amount);
      }

      @Override
      protected final void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         Floor09.Fight fight = this.fight();
         if (fight != null && !this.full && this.thirsty() && this.getHealth() < this.getMaxHealth() * .4F) {
            Floor09.Pool pool = fight.nearest(this.stage.x(this.getX()), this.stage.y(this.getY()), this.stage.z(this.getZ()), 24);
            if (pool == null || ++this.seeking > 240) {
               this.full = this.seeking > 240;
            } else {
               double away = Math.hypot(pool.x - this.stage.x(this.getX()), pool.z - this.stage.z(this.getZ()));
               if (away < pool.r + .2 && (away < Math.max(1.6, pool.r - .7) || this.getNavigation().isDone())) {
                  this.act(DRINK);
                  return;
               }
               if (distance > 2.4 || this.gap > 0) {
                  if (this.tickCount % 10 == 0 || this.getNavigation().isDone()) {
                     Vec3 to = this.stage.world(pool.x, pool.y, pool.z), back = this.position().subtract(to).multiply(1, 0, 1).normalize().scale(Math.min(1.7, pool.r * .6));
                     this.getNavigation().moveTo(to.x + back.x, to.y, to.z + back.z, 1.0);
                  }
                  return;
               }
            }
         }
         if (this.stage != null && this.lost(distance)) {
            this.act(SINK);
            return;
         }
         this.brawl(level, hunter, distance);
      }

      protected boolean thirsty() {
         return true;
      }

      /** It wants to come and has not moved for six seconds. */
      private boolean lost(double distance) {
         if (distance < 7 && Math.abs(this.nearest().getY() - this.getY()) < 3) {
            this.stuck = 0;
            return false;
         }
         if (this.tickCount % 20 == 0) {
            this.stuck = this.position().distanceToSqr(this.stood) < .8 ? this.stuck + 1 : 0;
            this.stood = this.position();
         }
         if (this.stuck >= 6) {
            this.stuck = 0;
            return true;
         }
         return false;
      }

      @Override
      protected final void attack(ServerLevel level, int act) {
         switch (act) {
            case DRINK -> this.drink(level);
            case SINK -> {
               if (this.age == 1) {
                  this.sound(SoundEvents.ROOTED_DIRT_BREAK, 1.2F, .5F);
               }
               this.dirt(level, 4);
               if (this.age >= 24) {
                  this.under(level);
                  this.act(RISE);
               }
            }
            case RISE -> {
               if (this.age == 1) {
                  this.sound(SoundEvents.MANGROVE_ROOTS_BREAK, 1.4F, .5F);
               }
               this.dirt(level, 3);
               if (this.age >= 26) {
                  this.done(12);
               }
            }
            case SHOW_MOMENT, SHOW_END -> {
               if (this.age == 1 && this.fight() != null) {
                  if (act == SHOW_MOMENT) {
                     this.fight().moment();
                  } else {
                     this.fight().bare();
                     this.stage.after(30, this.fight()::laid);
                  }
                  Vec3 off = this.stage.world(30, 0, -14);
                  this.teleportTo(off.x, off.y, off.z);
               }
               this.setDeltaMovement(Vec3.ZERO);
            }
            default -> this.strike(level, act);
         }
      }

      protected final void dirt(ServerLevel level, int many) {
         level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.ROOTED_DIRT.defaultBlockState()), this.getX(), this.getY() + .2, this.getZ(), many, this.getBbWidth() * .6, .1, this.getBbWidth() * .6, .08);
      }

      /** Comes up again some blocks from the hunter, on ground that carries it. */
      private void under(ServerLevel level) {
         ServerPlayer hunter = this.nearest();
         if (hunter == null) {
            return;
         }
         for (int i = 0; i < 40; i++) {
            double a = this.random.nextDouble() * Math.PI * 2, r = 5 + this.random.nextDouble() * 3;
            for (int up = 2; up >= -3; up--) {
               BlockPos pos = BlockPos.containing(hunter.getX() + Math.cos(a) * r, hunter.getY() + up, hunter.getZ() + Math.sin(a) * r);
               Vec3 to = Vec3.atBottomCenterOf(pos);
               if (level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), net.minecraft.core.Direction.UP) && !level.getBlockState(pos.below()).is(Blocks.BARRIER)
                  && level.noCollision(this, this.getDimensions(this.getPose()).makeBoundingBox(to))
                  // on the hunter's side of every wall
                  && level.clip(new ClipContext(hunter.getEyePosition(), to.add(0, 1.2, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, hunter)).getType() == HitResult.Type.MISS) {
                  this.teleportTo(to.x, to.y, to.z);
                  return;
               }
            }
         }
      }

      private void drink(ServerLevel level) {
         Floor09.Fight fight = this.fight();
         if (this.age == 1) {
            this.before = this.getHealth();
            this.sound(SoundEvents.HONEY_BLOCK_SLIDE, 1.4F, .5F);
         }
         this.getNavigation().stop();
         double x = this.stage.x(this.getX()), y = this.stage.y(this.getY()), z = this.stage.z(this.getZ());
         boolean in = fight.pools.stream().anyMatch(p -> Math.hypot(p.x - x, p.z - z) < p.r + .6 && Math.abs(p.y - y) < 2);
         if (this.age > 14 && this.age % 10 == 0 && in) {
            float sip = this.getMaxHealth() * .015F;
            this.drinking = true;
            this.heal(sip);
            this.drinking = false;
            this.drunk += sip;
            this.before += sip;
            Fx.motes(level, this.getX(), this.getY() + this.getBbHeight() * .5, this.getZ(), 5, .5, .1, SAP);
         }
         if (this.age % 30 == 20) {
            this.sound(SoundEvents.HONEY_BLOCK_STEP, 1, .5F);
         }
         boolean torn = this.before - this.getHealth() > this.getMaxHealth() * .05F;
         if (torn || !in && this.age > 14 || this.drunk >= this.getMaxHealth() * .25F || this.age > 220) {
            this.full = true;
            if (torn) {
               this.torn(level);
            }
            this.done(16);
         }
      }

      /** Struck hard while it drank. */
      protected void torn(ServerLevel level) {
         this.sound(SoundEvents.MANGROVE_ROOTS_BREAK, 1.2F, .7F);
      }

      // ------------------------------------------------------------- blows

      /** The gold flash that says: now. */
      protected final void flash(ServerLevel level, double high) {
         Vec3 at = this.ahead(this.getBbWidth() * .7);
         Fx.motes(level, at.x, this.getY() + high, at.z, 8, .25, .04, GOLD);
         level.sendParticles(ParticleTypes.WAX_ON, at.x, this.getY() + high, at.z, 5, .25, .25, .25, .1);
         this.sound(SoundEvents.AXE_SCRAPE, .5F, 1.7F);
      }

      /** A strip of floor before it, this long and wide, drawn in light. */
      protected final void lane(ServerLevel level, double length, double wide, int colour) {
         if (this.age % 3 != 0) {
            return;
         }
         Vec3 on = this.ahead(1).subtract(this.position());
         for (double d = 1; d <= length; d += .9) {
            for (int q = -1; q <= 1; q += 2) {
               Fx.motes(level, this.getX() + on.x * d - on.z * q * wide / 2, this.getY() + .12, this.getZ() + on.z * d + on.x * q * wide / 2, 1, .02, 0, colour);
            }
         }
      }

      /** A weapon's blow at who stands in the strip before it. It can be parried. */
      protected final int thrust(double from, double length, double wide, float power) {
         Vec3 on = this.ahead(1).subtract(this.position());
         int hit = 0;
         for (ServerPlayer player : this.hunters(length + 4)) {
            double x = player.getX() - this.getX(), z = player.getZ() - this.getZ(), d = x * on.x + z * on.z, q = Math.abs(-x * on.z + z * on.x);
            if (d >= from && d <= length + .4 && q <= wide / 2 + .4 && Math.abs(player.getY() - this.getY()) < 4 && this.blow(player, power, .5)) {
               hit++;
            }
         }
         return hit;
      }

      protected final boolean blow(ServerPlayer player, float power, double push) {
         if (player.hurt(this.damageSources().mobAttack(this), this.power(power))) {
            player.knockback(push, this.getX() - player.getX(), this.getZ() - player.getZ());
            return true;
         }
         return false;
      }

      protected final void spike(double x, double y, double z, float size) {
         if (this.stage != null) {
            this.stage.prop("spike", this.stage.x(x), this.stage.y(y), this.stage.z(z), this.random.nextInt(360), 0).size(size).passing(34);
         }
         this.level().playSound(null, x, y, z, SoundEvents.ROOTED_DIRT_BREAK, net.minecraft.sounds.SoundSource.HOSTILE, 1.4F, .6F);
      }
   }

   // ---------------------------------------------------------------- the Kneeler

   public static final class Kneeler extends Root {
      public static final int HANDS = FIRST, BOW = FIRST + 1;
      private int bows = 60;

      public Kneeler(EntityType<? extends Kneeler> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "kneeler";
      }

      @Override
      protected int waking() {
         return 34;
      }

      @Override
      protected int dying() {
         return 34;
      }

      @Override
      protected void woken(ServerLevel level) {
         this.sound(SoundEvents.MANGROVE_ROOTS_BREAK, 1.6F, .45F);
      }

      @Override
      protected void always(ServerLevel level) {
         super.always(level);
         this.bows = Math.max(0, this.bows - 1);
         if (this.act() == WAKE && this.age % 8 == 0) {
            this.dirt(level, 5);
            this.sound(SoundEvents.WOOD_STEP, .8F, .5F);
         }
         if (this.act() == REST && this.tickCount % 14 == 0 && this.getDeltaMovement().horizontalDistanceSqr() > .002) {
            this.sound(SoundEvents.ROOTS_STEP, .7F, .6F);
         }
      }

      @Override
      public boolean hurt(DamageSource source, float amount) {
         // bent to the floor, its back lies open
         return super.hurt(source, this.act() == BOW && this.age > 20 ? amount * 1.5F : amount);
      }

      /** It lets the one with the rod go first. */
      private boolean waits() {
         return this.stage != null && this.tickCount % 200 < 120 && this.level().getEntitiesOfClass(Verger.class, this.getBoundingBox().inflate(10), v -> v.isAlive() && !v.asleep() && v.act() == REST).size() > 0;
      }

      @Override
      protected void brawl(ServerLevel level, ServerPlayer hunter, double distance) {
         this.stalk(hunter, this.waits() ? 4.6 : 2.1, 1.0);
         if (this.gap > 0 || Math.abs(hunter.getY() - this.getY()) > 2.5) {
            return;
         }
         if (distance < 2.7) {
            this.act(HANDS);
         } else if (distance > 3.4 && distance < 8.6 && this.bows == 0 && this.onGround()) {
            this.face(hunter.getX(), hunter.getZ(), 180);
            this.act(BOW);
         }
      }

      @Override
      protected void strike(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         if (act == HANDS) {
            if (this.age == 1) {
               this.sound(SoundEvents.WOOD_STEP, 1.2F, .5F);
            }
            if (this.age < 11 && hunter != null) {
               this.face(hunter.getX(), hunter.getZ(), 9);
            }
            if (this.age == 9) {
               this.flash(level, 2.7);
            }
            if (this.age == 16) {
               this.swing(2.8, 80, 1.0F);
               this.sound(SoundEvents.WOOD_BREAK, 1.2F, .7F);
               Vec3 at = this.ahead(1.5);
               Fx.shards(level, at.x, at.y + .3, at.z, 10, .5, .25, 0xA06040);
            }
            if (this.age >= 28) {
               this.done(44);
            }
         } else if (act == BOW) {
            if (this.age == 1) {
               this.bows = 110;
               this.sound(SoundEvents.MANGROVE_ROOTS_PLACE, 1.4F, .5F);
               for (int i = 0; i < 3; i++) {
                  Vec3 at = this.ahead(2.4 + i * 2.9);
                  double y = this.getY();
                  this.mark(at.x, y, at.z, 1.0, 22 + i * 4, 1.3F, ORANGE, () -> this.spike(at.x, y, at.z, 1.0F));
               }
            }
            if (this.age < 22) {
               this.lane(level, 9, 1.6, ORANGE);
            }
            if (this.age >= 58) {
               this.done(24);
            }
         }
      }
   }

   // ---------------------------------------------------------------- the Censer

   public static final class Censer extends Root {
      public static final int SWING = FIRST, SMOKE = FIRST + 1;
      /** Its cord has nowhere to hang from: it goes on its fingers. */
      public static final int WALKS = 1;
      private int smokes = 60, hits;
      private Vec3 way = Vec3.ZERO, cloud;
      private int cloudLeft;
      private final Set<UUID> touched = new HashSet<>();

      public Censer(EntityType<? extends Censer> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "censer";
      }

      @Override
      protected int waking() {
         return 30;
      }

      @Override
      protected int dying() {
         return 40;
      }

      @Override
      protected void woken(ServerLevel level) {
         this.sound(SoundEvents.CHAIN_STEP, 1.4F, .5F);
      }

      @Override
      protected void always(ServerLevel level) {
         super.always(level);
         this.smokes = Math.max(0, this.smokes - 1);
         if (this.stage != null && this.tickCount % 10 == 0) {
            double x = Math.abs(this.stage.x(this.getX())), y = this.stage.y(this.getY()), z = this.stage.z(this.getZ());
            boolean walks = z > 39 || y < -1 || x > 19 && z > -13;
            if (walks != this.flag(WALKS)) {
               this.flag(WALKS, walks);
            }
         }
         if (this.cloud != null && this.cloudLeft-- > 0) {
            if (this.cloudLeft % 3 == 0) {
               level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, this.cloud.x, this.cloud.y + .5, this.cloud.z, 3, 1.1, .4, 1.1, .004);
               circle(level, this.cloud.x, this.cloud.y + .15, this.cloud.z, 2.5, SAP, 9);
            }
            if (this.cloudLeft % 10 == 0) {
               for (ServerPlayer player : this.hunters(60)) {
                  if (flat(this.cloud.x, this.cloud.z, player) < 2.6 && Math.abs(player.getY() - this.cloud.y) < 2.5) {
                     this.burnt(player, .25F);
                  }
               }
            }
         }
      }

      @Override
      protected void brawl(ServerLevel level, ServerPlayer hunter, double distance) {
         double speed = this.flag(WALKS) ? .6 : 1.0;
         if (distance < 3.6 && this.smokes == 0 && this.gap <= 0) {
            this.act(SMOKE);
            return;
         }
         if (distance < 4.4 && this.gap > 0) {
            if (this.tickCount % 10 == 0) {
               Vec3 away = this.position().subtract(hunter.position()).multiply(1, 0, 1).normalize().scale(4);
               this.getNavigation().moveTo(this.getX() + away.x, this.getY(), this.getZ() + away.z, speed);
            }
         } else {
            this.stalk(hunter, 6, speed);
         }
         if (this.gap <= 0 && distance < 9 && Math.abs(hunter.getY() - this.getY()) < 2.5) {
            boolean other = this.level().getEntitiesOfClass(Censer.class, this.getBoundingBox().inflate(16), c -> c != this && c.isAlive() && c.act() == SWING).size() > 0;
            if (!other) {
               this.act(SWING);
            } else if (this.smokes == 0 && distance < 5) {
               this.act(SMOKE);
            }
         }
      }

      @Override
      protected void strike(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         if (act == SWING) {
            if (this.age == 1) {
               this.sound(SoundEvents.CHAIN_STEP, 1.6F, .45F);
               this.touched.clear();
               this.hits = 0;
            }
            if (this.age <= 14 && hunter != null) {
               this.face(hunter.getX(), hunter.getZ(), 12);
            }
            if (this.age <= 18) {
               this.lane(level, 10, 2, GOLD);
            }
            if (this.age == 10) {
               this.flash(level, 1.5);
            }
            if (this.age == 19 || this.age == 43) {
               this.way = this.ahead(1).subtract(this.position()).scale(this.age == 19 ? .95 : -.95);
               this.touched.clear();
               this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.4F, .55F);
            }
            boolean flies = this.age >= 19 && this.age < 29 || this.age >= 43 && this.age < 53;
            if (flies) {
               this.setDeltaMovement(this.way.x, Math.min(0, this.getDeltaMovement().y), this.way.z);
               this.hasImpulse = true;
               for (ServerPlayer player : this.hunters(3)) {
                  if (this.getBoundingBox().inflate(.45).intersects(player.getBoundingBox()) && this.touched.add(player.getUUID())) {
                     if (this.blow(player, .7F, .7)) {
                        this.hits++;
                     } else {
                        // turned aside: it winds itself up in its own cord
                        Combat.addPosture(this, Combat.maxPosture(this) * .7F, player);
                        this.setDeltaMovement(this.getDeltaMovement().scale(-.4));
                        this.way = Vec3.ZERO;
                     }
                  }
               }
            } else {
               this.setDeltaMovement(this.getDeltaMovement().multiply(.5, 1, .5));
            }
            if (this.age >= 60) {
               this.done(this.flag(WALKS) ? 90 : 70);
            }
         } else if (act == SMOKE) {
            if (this.age % 4 == 1 && this.age < 16) {
               this.sound(SoundEvents.BAMBOO_WOOD_HIT, 1, 1.2F + this.age * .03F);
            }
            if (this.age < 16) {
               if (this.age % 3 == 0) {
                  circle(level, this.getX(), this.getY() + .15, this.getZ(), 2.5, ORANGE, 14);
               }
            }
            if (this.age == 16) {
               this.smokes = 160;
               this.cloud = this.position();
               this.cloudLeft = 80;
               this.sound(SoundEvents.PUFFER_FISH_BLOW_OUT, 1.6F, .6F);
               level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, this.getX(), this.getY() + 1, this.getZ(), 24, .9, .5, .9, .03);
            }
            if (this.age >= 28) {
               this.done(30);
            }
         }
      }

      @Override
      protected void tickDeath() {
         if (this.deathTime == 14 && this.level() instanceof ServerLevel level) {
            this.sound(SoundEvents.HONEY_BLOCK_BREAK, 1.4F, .6F);
            Fx.shards(level, this.getX(), this.getY() + .5, this.getZ(), 26, .8, .4, 0xB07A35);
         }
         super.tickDeath();
      }
   }

   // ---------------------------------------------------------------- the Verger

   public static final class Verger extends Root {
      public static final int ROD = FIRST, RAIL = FIRST + 1, THRUST = FIRST + 2;
      private int rails = 50;
      private Vec3 ring = Vec3.ZERO;
      private double open;

      public Verger(EntityType<? extends Verger> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "verger";
      }

      @Override
      protected int waking() {
         return 40;
      }

      @Override
      protected int dying() {
         return 60;
      }

      @Override
      protected void woken(ServerLevel level) {
         this.sound(SoundEvents.NETHER_WOOD_HIT, 2.4F, .5F);
      }

      @Override
      protected void always(ServerLevel level) {
         super.always(level);
         this.rails = Math.max(0, this.rails - 1);
         // heard before it is seen
         if (this.act() == REST && this.tickCount % 26 == 0 && this.getDeltaMovement().horizontalDistanceSqr() > .001) {
            this.sound(SoundEvents.NETHER_WOOD_HIT, 1.8F, .6F);
         }
      }

      @Override
      protected void torn(ServerLevel level) {
         super.torn(level);
         this.sound(SoundEvents.SLIME_BLOCK_BREAK, 1.6F, .5F);
         Combat.addPosture(this, Combat.maxPosture(this) * 1.5F, this.nearest());
      }

      @Override
      protected void brawl(ServerLevel level, ServerPlayer hunter, double distance) {
         this.stalk(hunter, 3.4, 1.0);
         if (this.gap > 0 || Math.abs(hunter.getY() - this.getY()) > 2.5) {
            return;
         }
         if (this.rails == 0 && distance > 2.5 && distance < 13 && hunter.onGround()) {
            this.act(RAIL);
         } else if (distance < 4.9) {
            this.act(ROD);
         } else if (distance < 7.2) {
            this.act(THRUST);
         }
      }

      @Override
      protected void strike(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         switch (act) {
            case ROD -> {
               if (this.age == 1) {
                  this.sound(SoundEvents.WOOD_STEP, 1.6F, .4F);
               }
               if (this.age < 18 && hunter != null) {
                  this.face(hunter.getX(), hunter.getZ(), 6);
               }
               if (this.age == 14) {
                  this.flash(level, 2.6);
               }
               if (this.age == 24) {
                  this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.6F, .5F);
                  for (ServerPlayer player : this.hunters(9)) {
                     double d = flat(this.getX(), this.getZ(), player);
                     // against the robe the rod passes behind them
                     if (d > 1.7 && d <= 5.4 && this.off(player) <= 70 && Math.abs(player.getY() - this.getY()) < 4) {
                        this.blow(player, 1.6F, 1.5);
                     }
                  }
                  for (int i = -3; i <= 3; i++) {
                     double a = Math.toRadians(this.getYRot() + i * 20);
                     level.sendParticles(ParticleTypes.FLAME, this.getX() - Math.sin(a) * 4.4, this.getY() + 1.2, this.getZ() + Math.cos(a) * 4.4, 2, .15, .15, .15, .02);
                  }
               }
               if (this.age >= 40) {
                  this.done(60);
               }
            }
            case THRUST -> {
               if (this.age == 1) {
                  this.sound(SoundEvents.BAMBOO_WOOD_STEP, 1.6F, .5F);
               }
               if (this.age < 14 && hunter != null) {
                  this.face(hunter.getX(), hunter.getZ(), 8);
               }
               if (this.age < 20) {
                  this.lane(level, 7, 1.2, GOLD);
               }
               if (this.age == 13) {
                  this.flash(level, 2);
               }
               if (this.age == 20) {
                  this.sound(SoundEvents.PLAYER_ATTACK_STRONG, 1.4F, .6F);
                  this.lunge(.45, 0);
                  this.thrust(.5, 7, 1.2, 1.2F);
               }
               if (this.age >= 36) {
                  this.done(60);
               }
            }
            case RAIL -> this.rail(level, hunter);
            default -> this.done(20);
         }
      }

      private void rail(ServerLevel level, ServerPlayer hunter) {
         if (this.age == 1) {
            if (hunter == null) {
               this.done(20);
               return;
            }
            this.rails = 170;
            this.ring = hunter.position();
            this.open = Math.atan2(this.getZ() - this.ring.z, this.getX() - this.ring.x);
            this.sound(SoundEvents.NETHER_WOOD_HIT, 2.4F, .4F);
         }
         this.face(this.ring.x, this.ring.z, 10);
         if (this.age < 26 && this.age % 3 == 1) {
            for (int i = 0; i < 26; i++) {
               double a = Math.PI * 2 * i / 26;
               if (Math.abs(net.minecraft.util.Mth.wrapDegrees(Math.toDegrees(a - this.open))) > 21) {
                  Fx.motes(level, this.ring.x + Math.cos(a) * 3.5, this.ring.y + .15, this.ring.z + Math.sin(a) * 3.5, 1, .03, 0, ORANGE);
               }
            }
         }
         if (this.age == 26) {
            level.playSound(null, this.ring.x, this.ring.y, this.ring.z, SoundEvents.MANGROVE_ROOTS_PLACE, net.minecraft.sounds.SoundSource.HOSTILE, 2, .5F);
            if (this.stage != null) {
               this.stage.prop("fence", this.stage.x(this.ring.x), this.stage.y(this.ring.y), this.stage.z(this.ring.z), (float)Math.toDegrees(this.open) - 90, 0).passing(48);
            }
         }
         if (this.age > 26 && this.age < 50 && this.age % 3 == 0) {
            circle(level, this.ring.x, this.ring.y + .15, this.ring.z, 3.4 * (50 - this.age) / 24.0, ORANGE, 14);
         }
         if (this.age > 28 && this.age < 50 && this.age % 6 == 0) {
            // through the roots it hurts, through the gap it does not
            for (ServerPlayer player : this.hunters(30)) {
               double d = flat(this.ring.x, this.ring.z, player), a = Math.atan2(player.getZ() - this.ring.z, player.getX() - this.ring.x);
               if (d > 3 && d < 4 && Math.abs(player.getY() - this.ring.y) < 1.8 && Math.abs(net.minecraft.util.Mth.wrapDegrees(Math.toDegrees(a - this.open))) > 26 && this.burnt(player, .4F)) {
                  player.setDeltaMovement((this.ring.x - player.getX()) * .12, .15, (this.ring.z - player.getZ()) * .12);
                  player.hurtMarked = true;
               }
            }
         }
         if (this.age == 50) {
            level.playSound(null, this.ring.x, this.ring.y, this.ring.z, SoundEvents.WOOD_BREAK, net.minecraft.sounds.SoundSource.HOSTILE, 2, .5F);
            Fx.shards(level, this.ring.x, this.ring.y + .8, this.ring.z, 36, 1.4, .4, 0x9A5340);
            for (ServerPlayer player : this.hunters(40)) {
               if (flat(this.ring.x, this.ring.z, player) < 3.4 && Math.abs(player.getY() - this.ring.y) < 2.5) {
                  this.burnt(player, 1.8F);
               }
            }
         }
         if (this.age >= 58) {
            this.done(40);
         }
      }

      @Override
      protected void tickDeath() {
         if (this.deathTime % 7 == 1 && this.deathTime < 44) {
            this.sound(SoundEvents.MANGROVE_ROOTS_BREAK, 1.2F, .5F + this.deathTime * .008F);
         }
         if (this.deathTime == 52) {
            this.sound(SoundEvents.WOOD_FALL, 2, .5F);
         }
         super.tickDeath();
      }
   }

   // ---------------------------------------------------------------- the Graft

   public static final class Graft extends Root {
      public static final int PALE = FIRST, BLACK = FIRST + 1, RED = FIRST + 2, TEAR = FIRST + 3, WALK = FIRST + 4, LIE = FIRST + 5;
      private static final float[] ENDS = {.72F, .44F, .16F, .16F};
      private int turn, knocks, last = -1, walked;

      public Graft(EntityType<? extends Graft> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "graft";
      }

      /** Flags 0, 1 and 2: the pale, the black and the red arm are off. Flags 3 to 5: which is coming off now. */
      private int gone() {
         return (this.flag(0) ? 1 : 0) + (this.flag(1) ? 1 : 0) + (this.flag(2) ? 1 : 0);
      }

      @Override
      protected int waking() {
         return 44;
      }

      /** On the table it simply is not there any more: what lies there is a thing. */
      @Override
      protected int dying() {
         return this.form() == 2 ? 2 : 50;
      }

      @Override
      protected boolean thirsty() {
         return false;
      }

      @Override
      protected void woken(ServerLevel level) {
         this.sound(SoundEvents.CHAIN_BREAK, 2.4F, .5F);
         this.sound(SoundEvents.ARMOR_EQUIP_LEATHER.value(), 2, .5F);
      }

      @Override
      protected float floorHealth() {
         return this.getMaxHealth() * ENDS[this.gone()];
      }

      @Override
      protected boolean canReel() {
         return super.canReel() && this.act() < TEAR;
      }

      @Override
      protected boolean untouched(DamageSource source) {
         return this.gone() == 3 || super.untouched(source);
      }

      @Override
      public boolean hurt(DamageSource source, float amount) {
         if (!this.level().isClientSide && this.asleep() && this.stage != null && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) && source.getEntity() != null) {
            // strapped up, while others still stand: the straps hold, for a while
            if (!(this.stage.down(4) && this.stage.down(5)) && ++this.knocks < 9) {
               this.sound(SoundEvents.ARMOR_EQUIP_LEATHER.value(), 1.4F, .5F + .04F * this.knocks);
               return false;
            }
         }
         return super.hurt(source, amount);
      }

      @Override
      protected void spent(ServerLevel level) {
         if (this.act() < TEAR || this.act() > LIE) {
            if (this.gone() < 3) {
               // the arm that struck last
               int arm = this.last >= 0 && !this.flag(this.last) ? this.last : !this.flag(0) ? 0 : !this.flag(1) ? 1 : 2;
               this.clearFloor();
               this.flag(3, false);
               this.flag(4, false);
               this.flag(5, false);
               this.flag(3 + arm, true);
               this.flag(arm, true);
               this.act(TEAR);
            } else {
               this.act(WALK);
            }
         }
      }

      @Override
      protected void brawl(ServerLevel level, ServerPlayer hunter, double distance) {
         if (this.gone() == 3) {
            this.act(WALK);
            return;
         }
         while (this.flag(this.turn)) {
            this.turn = (this.turn + 1) % 3;
         }
         double reach = this.turn == 0 ? 7.2 : this.turn == 1 ? 5.4 : 15;
         if (flat(this.getX(), this.getZ(), hunter) > Math.min(reach, 5) - .6) {
            this.stalk(hunter, Math.min(reach, 5) - 1, 1.0);
         } else {
            this.getNavigation().stop();
         }
         if (this.getNavigation().isDone()) {
            this.face(hunter.getX(), hunter.getZ(), 5);
         }
         if (this.gap <= 0 && distance < reach && this.off(hunter) < 24 && Math.abs(hunter.getY() - this.getY()) < 2.5) {
            this.last = this.turn;
            this.act(PALE + this.turn);
            this.turn = (this.turn + 1) % 3;
         }
      }

      private void rest(int ticks) {
         this.done((int)(ticks * Math.pow(.75, this.gone())));
      }

      @Override
      protected void strike(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         switch (act) {
            case PALE -> {
               if (this.age == 1) {
                  this.sound(SoundEvents.AXE_STRIP, 1.6F, .6F);
               }
               if (this.age < 11 && hunter != null) {
                  this.face(hunter.getX(), hunter.getZ(), 5);
               }
               if (this.age < 16) {
                  this.lane(level, 8, 2, GOLD);
               }
               if (this.age == 9) {
                  this.flash(level, 3.2);
               }
               if (this.age == 16) {
                  this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.6F, .8F);
                  this.thrust(0, 8, 2, 1.0F);
                  for (int i = 1; i < 8; i++) {
                     Vec3 at = this.ahead(i);
                     level.sendParticles(ParticleTypes.CRIT, at.x, at.y + 1, at.z, 3, .2, .2, .2, .05);
                  }
               }
               if (this.age >= 28) {
                  this.rest(26);
               }
            }
            case BLACK -> {
               if (this.age == 1) {
                  this.sound(SoundEvents.WOOD_STEP, 2, .35F);
                  Vec3 at = this.ahead(4);
                  double y = this.getY();
                  this.mark(at.x, y, at.z, 3, 30, 2.4F, ORANGE, () -> {
                     this.sound(SoundEvents.WOOD_BREAK, 2.4F, .4F);
                     this.sound(SoundEvents.GENERIC_EXPLODE.value(), .7F, .7F);
                     level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.DARK_OAK_PLANKS.defaultBlockState()), at.x, y + .3, at.z, 60, 1.4, .3, 1.4, .2);
                  });
               }
               if (this.age >= 56) {
                  this.rest(40);
               }
            }
            case RED -> {
               if (this.age == 1 && hunter != null) {
                  this.sound(SoundEvents.ROOTED_DIRT_BREAK, 2, .5F);
                  Vec3 run = hunter.getKnownMovement().multiply(1, 0, 1);
                  double far = Math.min(.34, run.length());
                  run = far < .02 ? Vec3.ZERO : run.normalize().scale(far);
                  for (int i = 0; i < 3; i++) {
                     double x = hunter.getX() + run.x * i * 9, y = hunter.getY(), z = hunter.getZ() + run.z * i * 9;
                     if (i == 0 || far >= .02) {
                        this.mark(x, y, z, 1.6, 22 + i * 5, 1.3F, ORANGE, () -> this.spike(x, y, z, 1.35F));
                     }
                  }
               }
               if (this.age >= 48) {
                  this.rest(50);
               }
            }
            case TEAR -> {
               if (this.age == 1) {
                  this.sound(SoundEvents.AXE_STRIP, 2.4F, .5F);
                  this.sound(SoundEvents.CHAIN_BREAK, 2, .6F);
               }
               if (this.age == 10) {
                  this.sound(SoundEvents.WOOD_BREAK, 2.4F, .5F);
                  Fx.shards(level, this.getX(), this.getY() + 3, this.getZ(), 40, .9, .5, SAP);
                  level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.MANGROVE_WOOD.defaultBlockState()), this.getX(), this.getY() + 3, this.getZ(), 40, .8, .5, .8, .2);
               }
               if (this.age >= 34) {
                  this.done(12);
               }
            }
            case WALK -> this.walk(level);
            case LIE -> this.lie();
            default -> this.done(20);
         }
      }

      /** It turns from the hunters and goes to the altar, as it was taught. */
      private void walk(ServerLevel level) {
         Floor09.Fight fight = this.fight();
         if (fight == null) {
            this.act(LIE);
            return;
         }
         if (this.age == 1) {
            this.form(2);
            this.setDeltaMovement(Vec3.ZERO);
            this.clearFloor();
            fight.dry();
         }
         if (this.age < 30) {
            return;
         }
         Vec3 to = this.stage.world(0, 4, -42);
         double away = Math.hypot(this.getX() - to.x, this.getZ() - to.z);
         this.walked++;
         if (away < 1.6 && Math.abs(this.getY() - to.y) < 1.5) {
            this.act(LIE);
            return;
         }
         if (this.walked == 170 || this.walked > 180 && this.walked % 60 == 0 && away > 8) {
            // too far, or in a corner: the way roots go
            this.dirt(level, 30);
            this.sound(SoundEvents.ROOTED_DIRT_BREAK, 1.6F, .5F);
            Vec3 near = this.stage.world(0, 4, -37);
            this.teleportTo(near.x, near.y, near.z);
            this.dirt(level, 30);
         }
         if (this.walked > 300) {
            this.act(LIE);
            return;
         }
         if (this.tickCount % 10 == 0 || this.getNavigation().isDone()) {
            this.getNavigation().moveTo(to.x, to.y, to.z, 1.15);
         }
         if (this.walked % 14 == 0) {
            this.sound(SoundEvents.NETHER_WOOD_STEP, 2, .45F);
         }
      }

      private void lie() {
         Floor09.Fight fight = this.fight();
         this.getNavigation().stop();
         if (fight != null) {
            if (this.age == 1) {
               fight.bare();
            }
            if (this.age > 1 && this.age < 30) {
               Vec3 to = this.stage.world(0, 4, -42.4);
               this.face(to.x, this.getZ() + 6, 8);
               this.setDeltaMovement((to.x - this.getX()) * .1, this.getDeltaMovement().y, (to.z - this.getZ()) * .1);
            }
         }
         if (this.age == 44) {
            this.sound(SoundEvents.IRON_TRAPDOOR_OPEN, 1.4F, .5F);
         }
         if (this.age >= 58) {
            if (fight != null) {
               fight.laid();
            }
            this.hurt(this.damageSources().genericKill(), Float.MAX_VALUE);
         }
      }

      @Override
      protected void tickDeath() {
         if (this.form() == 2) {
            // no burst of light: the thing on the table is already in its place
            this.deathTime++;
            if (!this.level().isClientSide && this.deathTime >= this.dying()) {
               this.remove(RemovalReason.KILLED);
            }
            return;
         }
         super.tickDeath();
      }
   }
}
