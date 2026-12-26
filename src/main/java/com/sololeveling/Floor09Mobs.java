package com.sololeveling;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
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
import net.minecraft.world.phys.AABB;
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
   static final int GOLD = 0xFFC850, ORANGE = 0xFF8A30, SAP = 0x40D08C, EMBER = 0xFF6A20;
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
      /** Which way round a hunter it goes: 1 is to its own left. */
      protected int side = this.random.nextBoolean() ? 1 : -1;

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

      // ------------------------------------------------------------- where it goes

      /** Whether its body fits there, over nothing higher than {@code step}, with ground close beneath. */
      protected final boolean footing(double x, double y, double z, double step) {
         AABB box = this.getDimensions(this.getPose()).makeBoundingBox(x, y, z).deflate(.08, 0, .08);
         return this.level().noCollision(this, box.move(0, step, 0)) && !this.level().noCollision(this, new AABB(box.minX, y - 1.2, box.minZ, box.maxX, y + step, box.maxZ));
      }

      /** The floor under a point, no more than four blocks down; else the point's own height. */
      protected final double ground(double x, double y, double z) {
         HitResult hit = this.level().clip(new ClipContext(new Vec3(x, y + .6, z), new Vec3(x, y - 4, z), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
         return hit.getType() == HitResult.Type.MISS ? y : hit.getLocation().y;
      }

      /** One tick of going sideways round a hunter with its face to them, about this far off. It never steps off a ledge or into a wall. */
      protected final void around(ServerPlayer hunter, double keep, double speed, float turns) {
         double far = flat(this.getX(), this.getZ(), hunter);
         if (far > keep + 4 || Math.abs(hunter.getY() - this.getY()) > 2.5 || !this.hasLineOfSight(hunter)) {
            this.stalk(hunter, keep, 1.0);
            return;
         }
         this.getNavigation().stop();
         this.face(hunter.getX(), hunter.getZ(), turns);
         if ((this.tickCount + this.getId() * 37) % 110 == 0) {
            this.side = -this.side;
         }
         this.sidle(far > keep + .8 ? .6F : far < keep - .8 ? -.7F : 0, .85F, speed);
      }

      /** Steps sideways (and on or back) without turning; 1 is its walking speed. */
      protected final void sidle(float on, float sideways, double speed) {
         Vec3 to = this.ahead(1).subtract(this.position());
         double reach = this.getBbWidth() * .5 + .5;
         if (!this.footing(this.getX() + to.z * this.side * reach, this.getY(), this.getZ() - to.x * this.side * reach, .6)) {
            this.side = -this.side;
            if (!this.footing(this.getX() + to.z * this.side * reach, this.getY(), this.getZ() - to.x * this.side * reach, .6)) {
               sideways = 0;
            }
         }
         if (on != 0 && !this.footing(this.getX() + to.x * Math.signum(on) * reach, this.getY(), this.getZ() + to.z * Math.signum(on) * reach, .6)) {
            on = 0;
         }
         // the game walks sideways at a quarter of its pace: made up for here
         double pace = this.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED);
         float push = (float)(4 * pace * speed);
         if (on == 0 && sideways == 0) {
            return;
         }
         if (push <= 1) {
            this.getMoveControl().strafe(on * push, sideways * this.side * push);
         } else {
            // quicker than the game lets anything sidestep
            double x = to.x * on + to.z * this.side * sideways, z = to.z * on - to.x * this.side * sideways, v = pace * pace * 2.16 * speed / Math.hypot(x, z);
            this.setDeltaMovement(x * v, this.getDeltaMovement().y, z * v);
            this.hasImpulse = true;
         }
      }

      /** The hunter who stands back the farthest between these distances, in sight, or null. */
      protected final ServerPlayer back(double near, double far) {
         ServerPlayer best = null;
         double most = near;
         for (ServerPlayer player : this.hunters(far + 4)) {
            double d = flat(this.getX(), this.getZ(), player);
            if (d >= most && d <= far && Math.abs(player.getY() - this.getY()) < 5 && this.hasLineOfSight(player)) {
               best = player;
               most = d;
            }
         }
         return best;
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
            if (d >= from && d <= length + .4 && q <= wide / 2 + .4 && Math.abs(player.getY() - this.getY()) < 4 && this.blow(player, power, 1)) {
               hit++;
            }
         }
         return hit;
      }

      /** A blow of its own body. {@code push} is a share of how far its kind throws a hunter. */
      protected final boolean blow(ServerPlayer player, float power, double push) {
         if (Fight.hurt(player, this.damageSources().mobAttack(this), this.power(power))) {
            Fight.throwBack(player, this.getX(), this.getZ(), Fight.blocks(this) * push, .35);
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
      public static final int HANDS = FIRST, BOW = FIRST + 1, LIFT = FIRST + 2, SLIDE = FIRST + 3;
      private int bows = 60, slides = 20, lifts;
      private Vec3 way = Vec3.ZERO;
      private boolean met;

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
         this.slides = Math.max(0, this.slides - 1);
         this.lifts = Math.max(0, this.lifts - 1);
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
         boolean waits = this.waits() || this.crowded();
         if (this.gap > 0 || waits) {
            // it has had its turn: back, and round them on its knees
            this.around(hunter, waits ? 5.2 : 4.2, 1.0, 14);
            return;
         }
         if (Math.abs(hunter.getY() - this.getY()) > 2.5) {
            this.stalk(hunter, 2.1, 1.0);
            return;
         }
         if (distance < 2.7) {
            this.act(this.lifts == 0 && this.random.nextInt(5) < 2 ? LIFT : HANDS);
         } else if (distance > 3.4 && distance < 8.6 && this.onGround() && this.hasLineOfSight(hunter) && (this.bows == 0 || this.slides == 0)) {
            this.face(hunter.getX(), hunter.getZ(), 180);
            this.act(this.slides == 0 && (this.bows > 0 || this.random.nextBoolean()) ? SLIDE : BOW);
         } else {
            this.stalk(hunter, 2.1, 1.0);
         }
      }

      /** Two at a time; the others wait their turn. */
      private boolean crowded() {
         return this.level().getEntitiesOfClass(Kneeler.class, this.getBoundingBox().inflate(9), k -> k != this && k.isAlive() && k.act() >= FIRST && k.act() <= SLIDE).size() >= 2;
      }

      /** Its slide meets a blade: it stops there. */
      @Override
      protected void parried(ServerPlayer player) {
         super.parried(player);
         if (this.act() == SLIDE) {
            this.way = Vec3.ZERO;
            this.setDeltaMovement(this.getDeltaMovement().scale(-.4));
         }
      }

      /** Down on its knees and forward over the boards; whoever it reaches, it rises under. */
      private void slide(ServerLevel level, ServerPlayer hunter) {
         if (this.age == 1) {
            this.slides = 150;
            this.way = Vec3.ZERO;
            this.met = false;
            this.sound(SoundEvents.MANGROVE_ROOTS_STEP, 1.6F, .45F);
         }
         if (this.age < 11 && hunter != null) {
            this.face(hunter.getX(), hunter.getZ(), 14);
         }
         if (this.age < 15) {
            this.lane(level, 7.4, 1.6, GOLD);
         }
         if (this.age == 8) {
            this.flash(level, 1.6);
         }
         if (this.age == 15) {
            this.way = this.ahead(1).subtract(this.position()).scale(.72);
            this.sound(SoundEvents.ROOTS_BREAK, 1.8F, .5F);
            this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1, .6F);
         }
         if (this.age >= 15 && this.age < 25 && this.way.lengthSqr() > 0) {
            if (!this.footing(this.getX() + this.way.x, this.getY(), this.getZ() + this.way.z, .6)) {
               this.way = Vec3.ZERO;
               this.setDeltaMovement(0, this.getDeltaMovement().y, 0);
            } else {
               this.setDeltaMovement(this.way.x, Math.min(0, this.getDeltaMovement().y), this.way.z);
               this.hasImpulse = true;
               this.dirt(level, 3);
               for (ServerPlayer player : this.hunters(4)) {
                  if (!this.met && this.getBoundingBox().inflate(.4).intersects(player.getBoundingBox())) {
                     this.met = true;
                     // only a shove: what follows is the blow
                     this.blow(player, .6F, .3);
                     this.way = Vec3.ZERO;
                     this.prey(player);
                  }
               }
            }
         } else if (this.age >= 25) {
            this.setDeltaMovement(this.getDeltaMovement().multiply(.5, 1, .5));
         }
         if (this.age >= 32) {
            if (hunter != null && flat(this.getX(), this.getZ(), hunter) < 3 && Math.abs(hunter.getY() - this.getY()) < 2.5 && this.lifts == 0) {
               this.act(LIFT);
            } else {
               this.done(26);
            }
         }
      }

      /** From the floor up, with both hands: it carries a hunter off their feet. */
      private void lift(ServerLevel level, ServerPlayer hunter) {
         if (this.age == 1) {
            this.lifts = 130;
            this.sound(SoundEvents.MANGROVE_ROOTS_PLACE, 1.3F, .7F);
         }
         if (this.age < 11 && hunter != null) {
            this.face(hunter.getX(), hunter.getZ(), 9);
         }
         if (this.age < 15 && this.age % 3 == 0) {
            Vec3 at = this.ahead(1.4);
            circle(level, at.x, at.y + .12, at.z, 1.3, GOLD, 12);
         }
         if (this.age == 9) {
            this.flash(level, .8);
         }
         if (this.age == 15) {
            this.sound(SoundEvents.PLAYER_ATTACK_KNOCKBACK, 1.4F, .6F);
            this.sound(SoundEvents.MANGROVE_ROOTS_BREAK, 1.2F, .8F);
            Vec3 at = this.ahead(1.5);
            for (int i = 0; i < 5; i++) {
               Fx.shards(level, at.x, at.y + .3 + i * .55, at.z, 4, .3, .2, 0xA06040);
            }
            for (ServerPlayer player : this.hunters(7)) {
               if (flat(this.getX(), this.getZ(), player) <= 3.2 && this.off(player) <= 42 && Math.abs(player.getY() - this.getY()) < 3
                  && Fight.hurt(player, this.damageSources().mobAttack(this), this.power(1.1F))) {
                  Fight.throwBack(player, this.getX(), this.getZ(), 1, .78);
               }
            }
         }
         if (this.age >= 34) {
            this.done(44);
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
                  this.mark(at.x, y, at.z, 1.0, 22 + i * 4, 1.3F, ORANGE, () -> this.spike(at.x, y, at.z, (float)WIDER));
               }
            }
            if (this.age < 22) {
               this.lane(level, 9, 2 * WIDER, ORANGE);
            }
            if (this.age >= 58) {
               this.done(24);
            }
         } else if (act == SLIDE) {
            this.slide(level, hunter);
         } else if (act == LIFT) {
            this.lift(level, hunter);
         } else {
            this.done(20);
         }
      }
   }

   // ---------------------------------------------------------------- the Censer

   public static final class Censer extends Root {
      public static final int SWING = FIRST, SMOKE = FIRST + 1, WHEEL = FIRST + 2;
      /** How wide its smoke lies, and a coal burns. */
      private static final double CLOUD = 2.5 * WIDER, COAL = .9;
      /** Ticks one turn round its circle takes, and when it begins. */
      private static final int TURN = 28, FROM = 22;
      /** Its cord has nowhere to hang from: it goes on its fingers. */
      public static final int WALKS = 1;
      private int smokes = 60, wheels = 40;
      private Vec3 middle = Vec3.ZERO;
      private double round, start;
      private int turning = 1;
      private boolean turned;
      /** What fell out of it and still burns: x, y, z and the ticks left. */
      private final List<double[]> coals = new ArrayList<>();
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
         this.wheels = Math.max(0, this.wheels - 1);
         this.embers(level);
         if (this.stage != null && this.tickCount % 10 == 0) {
            double x = Math.abs(this.stage.x(this.getX())), y = this.stage.y(this.getY()), z = this.stage.z(this.getZ());
            boolean walks = z > 39 || y < -1 || x > 19 && z > -13;
            if (walks != this.flag(WALKS)) {
               this.flag(WALKS, walks);
            }
         }
         if (this.cloud != null && this.cloudLeft-- > 0) {
            if (this.cloudLeft % 3 == 0) {
               level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, this.cloud.x, this.cloud.y + .5, this.cloud.z, 4, 1.4, .4, 1.4, .004);
               circle(level, this.cloud.x, this.cloud.y + .15, this.cloud.z, CLOUD, SAP, 13);
            }
            if (this.cloudLeft % 10 == 0) {
               for (ServerPlayer player : this.hunters(60)) {
                  if (flat(this.cloud.x, this.cloud.z, player) < CLOUD && Math.abs(player.getY() - this.cloud.y) < 2.5) {
                     this.burnt(player, .25F);
                  }
               }
            }
         }
      }

      /** A coal shaken out of it: it falls, and then burns where it lies. */
      private void coal() {
         double x = this.getX(), z = this.getZ(), y = this.ground(x, this.getY(), z);
         if (this.stage != null) {
            this.stage.prop("coal", this.stage.x(x), this.stage.y(y), this.stage.z(z), this.random.nextInt(360), 0).passing(86);
         }
         this.mark(x, y, z, COAL, 14, .3F, ORANGE, () -> {
            this.coals.add(new double[] {x, y, z, 60});
            this.level().playSound(null, x, y, z, SoundEvents.FIRECHARGE_USE, net.minecraft.sounds.SoundSource.HOSTILE, .6F, 1.3F);
         });
      }

      private void embers(ServerLevel level) {
         for (Iterator<double[]> it = this.coals.iterator(); it.hasNext();) {
            double[] c = it.next();
            if (--c[3] <= 0) {
               it.remove();
               continue;
            }
            if (c[3] % 5 == 0) {
               level.sendParticles(ParticleTypes.FLAME, c[0], c[1] + .15, c[2], 3, .45, .05, .45, .01);
               circle(level, c[0], c[1] + .1, c[2], COAL * WIDER, EMBER, 7);
            }
            if (c[3] % 12 == 0) {
               for (ServerPlayer player : this.hunters(60)) {
                  if (flat(c[0], c[2], player) < COAL * WIDER + .1 && Math.abs(player.getY() - c[1]) < 1.5 && this.burnt(player, .15F)) {
                     Wounds.add(player, Wounds.Kind.BURN, this, 1);
                  }
               }
            }
         }
      }

      /** Its cord hangs over a point between it and them: is the whole ring round that point free? */
      private boolean wheels(ServerPlayer hunter, double distance) {
         double r = Math.clamp(distance / 2, 2.6, 4.2);
         Vec3 to = hunter.position().subtract(this.position()).multiply(1, 0, 1).normalize();
         this.middle = this.position().add(to.scale(r));
         this.round = r;
         this.start = Math.atan2(-to.z, -to.x);
         this.turning = this.random.nextBoolean() ? 1 : -1;
         for (int i = 0; i < 14; i++) {
            double a = Math.PI * 2 * i / 14;
            if (!this.footing(this.middle.x + Math.cos(a) * r, this.getY(), this.middle.z + Math.sin(a) * r, .1)) {
               return false;
            }
         }
         return true;
      }

      /** Turned aside: it winds itself up in its own cord. */
      @Override
      protected void parried(ServerPlayer player) {
         super.parried(player);
         if (this.act() == SWING || this.act() == WHEEL) {
            Combat.addPosture(this, Combat.maxPosture(this) * .7F, player);
            this.setDeltaMovement(this.getDeltaMovement().scale(-.4));
            this.way = Vec3.ZERO;
            this.turned = true;
         }
      }

      /** Once round in a full circle, as far out as its cord lets it. Safe is the middle, or well outside. */
      private void wheel(ServerLevel level) {
         if (this.age == 1) {
            this.wheels = 190;
            this.turned = false;
            this.touched.clear();
            this.sound(SoundEvents.CHAIN_STEP, 1.8F, .4F);
         }
         if (this.age % 7 == 0 && this.age < FROM + TURN) {
            this.sound(SoundEvents.CHAIN_STEP, 1.2F, .5F + this.age * .006F);
         }
         this.face(this.middle.x, this.middle.z, 40);
         if (this.age < FROM + TURN && this.age % 3 == 0 && !this.turned) {
            // the two edges of the ring it sweeps
            circle(level, this.middle.x, this.middle.y + .12, this.middle.z, this.round - 1, GOLD, (int)(this.round * 4));
            circle(level, this.middle.x, this.middle.y + .12, this.middle.z, this.round + 1, GOLD, (int)(this.round * 7));
         }
         if (this.age == 12) {
            this.flash(level, 1.5);
         }
         if (this.age >= FROM && this.age < FROM + TURN && !this.turned) {
            double a = this.start + this.turning * Math.PI * 2 * (this.age - FROM + 1) / TURN;
            Vec3 way = new Vec3(this.middle.x + Math.cos(a) * this.round - this.getX(), 0, this.middle.z + Math.sin(a) * this.round - this.getZ());
            if (way.lengthSqr() > 2.2 * 2.2) {
               // something held it up
               this.turned = true;
            } else {
               this.setDeltaMovement(way.x, Math.min(0, this.getDeltaMovement().y), way.z);
               this.hasImpulse = true;
            }
            if ((this.age - FROM) % 7 == 4) {
               this.coal();
            }
            if ((this.age - FROM) % 9 == 0) {
               this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.2F, .5F);
            }
            for (ServerPlayer player : this.hunters(3)) {
               if (!this.turned && this.getBoundingBox().inflate(.45).intersects(player.getBoundingBox()) && this.touched.add(player.getUUID())) {
                  this.blow(player, .8F, 1);
               }
            }
         } else if (this.age >= FROM) {
            this.setDeltaMovement(this.getDeltaMovement().multiply(.5, 1, .5));
         }
         if (this.age >= FROM + TURN + 12) {
            this.done(80);
         }
      }

      @Override
      protected void brawl(ServerLevel level, ServerPlayer hunter, double distance) {
         double speed = this.flag(WALKS) ? .6 : 1.0;
         if (distance < 3.6 && this.smokes == 0 && this.gap <= 0) {
            this.act(SMOKE);
            return;
         }
         if (distance < 10) {
            this.around(hunter, 6, speed, 12);
         } else {
            this.stalk(hunter, 6, speed);
         }
         if (this.gap <= 0 && distance < 9 && Math.abs(hunter.getY() - this.getY()) < 2.5) {
            boolean other = this.level().getEntitiesOfClass(Censer.class, this.getBoundingBox().inflate(16), c -> c != this && c.isAlive() && (c.act() == SWING || c.act() == WHEEL)).size() > 0;
            if (!other && this.wheels == 0 && !this.flag(WALKS) && distance > 3 && this.onGround() && this.wheels(hunter, distance)) {
               this.act(WHEEL);
            } else if (!other) {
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
            if (this.age == 22 || this.age == 27 || this.age == 46 || this.age == 51) {
               this.coal();
            }
            boolean flies = this.age >= 19 && this.age < 29 || this.age >= 43 && this.age < 53;
            if (flies && !this.footing(this.getX() + this.way.x, this.getY(), this.getZ() + this.way.z, 1.05)) {
               // no further than the floor goes
               this.way = Vec3.ZERO;
            }
            if (flies) {
               this.setDeltaMovement(this.way.x, Math.min(0, this.getDeltaMovement().y), this.way.z);
               this.hasImpulse = true;
               for (ServerPlayer player : this.hunters(3)) {
                  if (this.getBoundingBox().inflate(.45).intersects(player.getBoundingBox()) && this.touched.add(player.getUUID())) {
                     this.blow(player, .7F, 1);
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
                  circle(level, this.getX(), this.getY() + .15, this.getZ(), CLOUD, ORANGE, 18);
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
         } else if (act == WHEEL) {
            this.wheel(level);
         } else {
            this.done(20);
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
      public static final int ROD = FIRST, RAIL = FIRST + 1, THRUST = FIRST + 2, PEW = FIRST + 3, PACE = FIRST + 4;
      /** How far out its rail stands: the fence is carved for 3.5. */
      private static final double RAILS = 3.5 * WIDER, SHATTER = 1.9 * WIDER;
      private int rails = 50, pews = 70, railed;
      private Vec3 aim = Vec3.ZERO, from;
      private int flown, flight;
      private double arch;
      private FloorProp pew;
      private final Set<UUID> struck = new HashSet<>();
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
         this.pews = Math.max(0, this.pews - 1);
         if (this.railed > 0) {
            this.rail(level);
         }
         if (this.from != null) {
            this.fly(level);
         }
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
         if (this.gap > 0) {
            // after a blow it gives ground, and its rod is between you
            this.around(hunter, 5.4, 1.0, 10);
            return;
         }
         ServerPlayer far = this.pews == 0 && this.from == null && this.onGround() ? this.back(6.5, 18) : null;
         if (far != null) {
            this.prey(far);
            this.act(PEW);
            return;
         }
         this.stalk(hunter, 3.4, 1.0);
         if (Math.abs(hunter.getY() - this.getY()) > 2.5) {
            return;
         }
         if (this.rails == 0 && this.railed == 0 && distance > RAILS && distance < 13 && hunter.onGround()) {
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
                        this.blow(player, 1.6F, 1.2);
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
            case RAIL -> {
               if (this.age == 1) {
                  if (hunter == null) {
                     this.done(20);
                     return;
                  }
                  this.rails = 190;
                  this.railed = 1;
                  this.ring = hunter.position();
                  this.open = Math.atan2(this.getZ() - this.ring.z, this.getX() - this.ring.x);
                  this.sound(SoundEvents.NETHER_WOOD_HIT, 2.4F, .4F);
               }
               this.face(this.ring.x, this.ring.z, 10);
               if (this.age >= 32) {
                  this.act(PACE);
               }
            }
            case PACE -> this.pace(hunter);
            case PEW -> this.pew(level, hunter);
            default -> this.done(20);
         }
      }

      /** The roots stand by themselves: it leaves its place and walks round behind them, and meets whoever comes out. */
      private void pace(ServerPlayer hunter) {
         double far = Math.hypot(this.getX() - this.ring.x, this.getZ() - this.ring.z), keep = RAILS + 1.8;
         this.face(this.ring.x, this.ring.z, 12);
         if (this.age % 13 == 4) {
            this.sound(SoundEvents.NETHER_WOOD_HIT, 1.8F, .55F);
         }
         this.sidle(far > keep + .5 ? .5F : far < keep - .5 ? -.7F : 0, 1, 2.6);
         boolean out = this.age > 8 && hunter != null && flat(this.ring.x, this.ring.z, hunter) > RAILS && flat(this.getX(), this.getZ(), hunter) < 5;
         if (out) {
            this.act(ROD);
         } else if (this.age >= 40 || this.railed == 0) {
            this.done(16);
         }
      }

      // ------------------------------------------------------------- the pew

      /** What it holds in its left hand, in the world. */
      private Vec3 hand(double ahead, double up) {
         Vec3 on = this.ahead(1).subtract(this.position());
         return this.position().add(on.x * ahead + on.z * -.78, up, on.z * ahead - on.x * -.78);
      }

      /** It pulls a pew out of the roots in the floor and throws it at whoever stands back. The nave's own pews stay where they are. */
      private void pew(ServerLevel level, ServerPlayer hunter) {
         if (this.age == 1) {
            this.pews = 230;
            this.sound(SoundEvents.MANGROVE_ROOTS_BREAK, 2, .45F);
         }
         if (this.age < 18 && hunter != null) {
            this.face(hunter.getX(), hunter.getZ(), 9);
            this.aim = new Vec3(hunter.getX(), this.ground(hunter.getX(), hunter.getY(), hunter.getZ()), hunter.getZ());
         }
         if (this.age == 1 && hunter == null) {
            this.done(20);
            return;
         }
         if (this.age > 4 && this.age < 15 && this.age % 2 == 0) {
            Vec3 at = this.hand(1.3, .2);
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.MANGROVE_ROOTS.defaultBlockState()), at.x, at.y, at.z, 10, .9, .1, .4, .1);
         }
         if (this.age == 13) {
            this.sound(SoundEvents.WOOD_BREAK, 2, .5F);
         }
         if (this.age == 18) {
            this.flash(level, 4);
         }
         if (this.age >= 15 && this.age < 27 && this.age % 3 == 0) {
            circle(level, this.aim.x, this.aim.y + .15, this.aim.z, SHATTER, ORANGE, 22);
         }
         if (this.age == 27) {
            this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 2, .4F);
            this.from = this.hand(1, 4.1);
            // the middle of a pew that has come to rest is half a block up
            Vec3 way = this.aim.add(0, .5, 0).subtract(this.from);
            double d = Math.min(way.horizontalDistance(), 60);
            this.flight = (int)Math.clamp(Math.round(d / .85), 12, 22);
            this.flown = 0;
            this.arch = .6 + .12 * d;
            this.struck.clear();
            this.pew = null;
            if (this.stage != null) {
               // everything its art needs to fly it: how far, how long, how deep
               int say = (int)Math.round(d * 8) | this.flight << 10 | (int)Math.round((Math.clamp(way.y, -30, 30) + 32) * 8) << 16;
               this.pew = this.stage.prop("pew", this.stage.x(this.from.x), this.stage.y(this.from.y), this.stage.z(this.from.z), (float)Math.toDegrees(Math.atan2(way.z, way.x)) - 90, say).passing(this.flight + 44);
            }
         }
         if (this.age >= 46) {
            this.done(50);
         }
      }

      private Vec3 flying(int at) {
         double k = at / (double)this.flight;
         Vec3 way = this.aim.add(0, .5, 0).subtract(this.from);
         return this.from.add(way.x * k, way.y * k + this.arch * 4 * k * (1 - k), way.z * k);
      }

      /** The pew in the air: its flight is known beforehand, so what is seen and what is struck are one. */
      private void fly(ServerLevel level) {
         Vec3 was = this.flying(this.flown), at = this.flying(++this.flown);
         if (this.flown % 3 == 0) {
            circle(level, this.aim.x, this.aim.y + .15, this.aim.z, SHATTER, ORANGE, 22);
         }
         if (this.flown >= this.flight) {
            this.burst(level, at);
            Fight.burst(this, this.aim.x, this.aim.y, this.aim.z, SHATTER, this.power(1.4F), Fight.blocks(this));
            this.from = null;
            return;
         }
         if (this.flown < this.flight - 1 && level.clip(new ClipContext(was, at, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this)).getType() != HitResult.Type.MISS) {
            // against a post
            this.burst(level, was);
            if (this.pew != null) {
               this.pew.discard();
            }
            this.from = null;
            return;
         }
         for (ServerPlayer player : this.hunters(40)) {
            // whoever stands in its way
            if (this.flown < this.flight - 2 && flat(at.x, at.z, player) < 1.5 && at.y > player.getY() - .5 && at.y < player.getY() + 2.3 && this.struck.add(player.getUUID())
               && Fight.hurt(player, this.damageSources().mobAttack(this), this.power(1.1F))) {
               Fight.throwBack(player, this.from.x, this.from.z, Fight.blocks(this), .4);
            }
         }
      }

      private void burst(ServerLevel level, Vec3 at) {
         level.playSound(null, at.x, at.y, at.z, SoundEvents.WOOD_BREAK, net.minecraft.sounds.SoundSource.HOSTILE, 2.4F, .5F);
         level.playSound(null, at.x, at.y, at.z, SoundEvents.MANGROVE_ROOTS_BREAK, net.minecraft.sounds.SoundSource.HOSTILE, 2, .6F);
         level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.MANGROVE_WOOD.defaultBlockState()), at.x, at.y + .3, at.z, 50, 1.3, .4, 1.3, .2);
         Fx.shards(level, at.x, at.y + .4, at.z, 26, 1.1, .5, 0x9A5340);
      }

      // ------------------------------------------------------------- the rail

      /** From its planting to its closing, whatever the Verger does meanwhile. */
      private void rail(ServerLevel level) {
         int age = this.railed++;
         if (age < 26 && this.act() != RAIL) {
            // broken off before it took root
            this.railed = 0;
            return;
         }
         if (age < 26 && age % 3 == 1) {
            for (int i = 0; i < 34; i++) {
               double a = Math.PI * 2 * i / 34;
               if (Math.abs(net.minecraft.util.Mth.wrapDegrees(Math.toDegrees(a - this.open))) > 21) {
                  Fx.motes(level, this.ring.x + Math.cos(a) * RAILS, this.ring.y + .15, this.ring.z + Math.sin(a) * RAILS, 1, .03, 0, ORANGE);
               }
            }
         }
         if (age == 26) {
            level.playSound(null, this.ring.x, this.ring.y, this.ring.z, SoundEvents.MANGROVE_ROOTS_PLACE, net.minecraft.sounds.SoundSource.HOSTILE, 2, .5F);
            if (this.stage != null) {
               this.stage.prop("fence", this.stage.x(this.ring.x), this.stage.y(this.ring.y), this.stage.z(this.ring.z), (float)Math.toDegrees(this.open) - 90, 0).size((float)WIDER).passing(48);
            }
         }
         if (age > 26 && age < 50 && age % 3 == 0) {
            circle(level, this.ring.x, this.ring.y + .15, this.ring.z, RAILS * (50 - age) / 24.0, ORANGE, 18);
         }
         if (age > 28 && age < 50 && age % 6 == 0) {
            // through the roots it hurts, through the gap it does not
            for (ServerPlayer player : this.hunters(30)) {
               double d = flat(this.ring.x, this.ring.z, player), a = Math.atan2(player.getZ() - this.ring.z, player.getX() - this.ring.x);
               if (d > RAILS - .5 && d < RAILS + .5 && Math.abs(player.getY() - this.ring.y) < 1.8 && Math.abs(net.minecraft.util.Mth.wrapDegrees(Math.toDegrees(a - this.open))) > 26 && this.burnt(player, .4F)) {
                  // back in: this one pulls
                  player.setDeltaMovement((this.ring.x - player.getX()) * .12, .15, (this.ring.z - player.getZ()) * .12);
                  player.hurtMarked = true;
               }
            }
         }
         if (age >= 50) {
            this.railed = 0;
            level.playSound(null, this.ring.x, this.ring.y, this.ring.z, SoundEvents.WOOD_BREAK, net.minecraft.sounds.SoundSource.HOSTILE, 2, .5F);
            Fx.shards(level, this.ring.x, this.ring.y + .8, this.ring.z, 46, 1.9, .4, 0x9A5340);
            Fight.burst(this, this.ring.x, this.ring.y, this.ring.z, RAILS, this.power(1.6F), Fight.blocks(this));
         }
      }

      /** Heavy, though it is slender: it answers whoever stays behind it. */
      @Override
      protected boolean kicks() {
         return true;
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
      public static final int PALE = FIRST, BLACK = FIRST + 1, RED = FIRST + 2, TEAR = FIRST + 3, WALK = FIRST + 4, LIE = FIRST + 5, GRASP = FIRST + 6, CLUTCH = FIRST + 7, VAULT = FIRST + 8;
      /** Its vault: it leaves the floor, comes down, and is as wide as this. */
      private static final int LEAVES = 20, LANDS = 36;
      private static final double CRUSH = 2.2 * WIDER;
      private int vaults = 60;
      private Vec3 up = Vec3.ZERO, down = Vec3.ZERO;
      private boolean thrown, landed;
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
         return super.canReel() && (this.act() < TEAR || this.act() >= GRASP && this.act() <= VAULT);
      }

      @Override
      protected void always(ServerLevel level) {
         super.always(level);
         this.vaults = Math.max(0, this.vaults - 1);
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
               Holds.drop(this);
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
         if (this.gap > 0) {
            // its next arm swings round to the front while it goes sideways
            this.around(hunter, 4.8, 1.0, 5);
            return;
         }
         if (this.vaults == 0 && !this.flag(0) && this.onGround()) {
            ServerPlayer far = this.back(6.5, 14);
            if (far != null && this.vaults(far)) {
               this.prey(far);
               this.last = 0;
               this.act(VAULT);
               return;
            }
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
            // the red arm takes who is near, and goes under the floor for who is not
            this.act(this.turn == 2 && distance < 4.6 && this.hunters(8).stream().anyMatch(Holds::can) ? GRASP : PALE + this.turn);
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
                        this.mark(x, y, z, 1.6, 22 + i * 5, 1.3F, ORANGE, () -> this.spike(x, y, z, 1.7F));
                     }
                  }
               }
               if (this.age >= 48) {
                  this.rest(50);
               }
            }
            case GRASP -> this.grasp(level, hunter);
            case CLUTCH -> this.clutch(level);
            case VAULT -> this.vault(level);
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

      /** The red claw opens, and closes on who stands before it. A parry turns it away. */
      private void grasp(ServerLevel level, ServerPlayer hunter) {
         if (this.age == 1) {
            this.sound(SoundEvents.MANGROVE_ROOTS_BREAK, 1.8F, .5F);
         }
         if (this.age < 15 && hunter != null) {
            this.face(hunter.getX(), hunter.getZ(), 5);
         }
         if (this.age < 20) {
            this.lane(level, 4.6, 2.2, GOLD);
         }
         if (this.age == 12) {
            this.flash(level, 2);
         }
         if (this.age == 20) {
            this.sound(SoundEvents.PLAYER_ATTACK_STRONG, 1.6F, .5F);
            ServerPlayer caught = null;
            for (ServerPlayer player : this.hunters(9)) {
               if (flat(this.getX(), this.getZ(), player) <= 4.8 && this.off(player) <= 28 && Math.abs(player.getY() - this.getY()) < 3
                  && Fight.hurt(player, this.damageSources().mobAttack(this), this.power(.6F))) {
                  Wounds.add(player, Wounds.Kind.BLEED, this, 1);
                  if (caught == null && Holds.can(player)) {
                     caught = player;
                  } else {
                     Fight.throwBack(player, this.getX(), this.getZ(), 3, .35);
                  }
               }
            }
            if (caught != null) {
               this.thrown = false;
               if (Holds.seize(this, caught, 28, 2.5, 1.2, this::hurlAway)) {
                  this.sound(SoundEvents.ROOTED_DIRT_BREAK, 2, .7F);
                  this.act(CLUTCH);
                  return;
               }
            }
         }
         if (this.age >= 42) {
            this.rest(40);
         }
      }

      /** The black arm has them now: away, at a friend if one is that way. With the black arm gone the red one does what it can. */
      private void hurlAway(ServerPlayer player) {
         this.thrown = true;
         boolean black = !this.flag(1);
         this.sound(SoundEvents.PLAYER_ATTACK_KNOCKBACK, 2, .45F);
         Fight.hurt(player, Fight.area(this), this.power(black ? .9F : .5F));
         Holds.toss(this, player, black ? 10 : 6, this.power(black ? .8F : .5F));
      }

      private void clutch(ServerLevel level) {
         ServerPlayer held = Holds.of(this);
         if (held == null && !this.thrown && this.age < 30) {
            // a friend cut them loose
            this.sound(SoundEvents.ROOTS_BREAK, 1.6F, .7F);
            this.rest(50);
            return;
         }
         if (held != null) {
            if (this.age % 8 == 2) {
               this.sound(SoundEvents.WOOD_STEP, 1.4F, .5F);
               Fx.shards(level, held.getX(), held.getY() + 1, held.getZ(), 6, .4, .15, SAP);
            }
            if (this.age == 9 && !this.flag(1)) {
               this.sound(SoundEvents.WOOD_PLACE, 2, .4F);
            }
            ServerPlayer other = this.hunters(16).stream().filter(p -> p != held && this.hasLineOfSight(p)).min(java.util.Comparator.comparingDouble(this::off)).orElse(null);
            if (other != null) {
               this.face(other.getX(), other.getZ(), 5);
            }
         }
         if (this.age >= 46) {
            this.rest(46);
         }
      }

      // ------------------------------------------------------------- the vault

      private static final double HIGH = 3;

      private Vec3 over(double k) {
         return new Vec3(this.up.x + (this.down.x - this.up.x) * k, this.up.y + (this.down.y - this.up.y) * k + HIGH * 4 * k * (1 - k), this.up.z + (this.down.z - this.up.z) * k);
      }

      /** Finds where it would come down beside them, and whether the way through the air is free. */
      private boolean vaults(ServerPlayer hunter) {
         this.up = this.position();
         double y = this.ground(hunter.getX(), hunter.getY(), hunter.getZ());
         this.down = new Vec3(hunter.getX(), y, hunter.getZ());
         if (!this.footing(this.down.x, y, this.down.z, .1)) {
            return false;
         }
         for (int i = 1; i < 8; i++) {
            Vec3 at = this.over(i / 8.0);
            if (!this.level().noCollision(this, this.getDimensions(this.getPose()).makeBoundingBox(at).deflate(.1).move(0, .15, 0))) {
               return false;
            }
         }
         return true;
      }

      /** It plants the pale arm like a pole and goes over it, down onto whoever stood back. */
      private void vault(ServerLevel level) {
         if (this.age == 1) {
            this.vaults = 190;
            this.landed = false;
            this.sound(SoundEvents.AXE_STRIP, 1.8F, .45F);
         }
         if (this.age < LEAVES) {
            this.face(this.down.x, this.down.z, 9);
         }
         if (!this.landed && this.age % 3 == 1) {
            circle(level, this.down.x, this.down.y + .15, this.down.z, CRUSH, ORANGE, 24);
         }
         if (this.age == 9) {
            this.flash(level, 1);
            this.sound(SoundEvents.WOOD_PLACE, 2, .4F);
         }
         if (this.age == LEAVES) {
            // it may have been pushed while it drew breath
            this.up = this.position();
            this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.8F, .4F);
            this.dirt(level, 24);
         }
         if (this.age >= LEAVES && this.age < LANDS) {
            Vec3 way = this.over((this.age - LEAVES + 1) / (double)(LANDS - LEAVES)).subtract(this.position());
            // a step at a time, so that nothing it is stuck behind throws it
            this.setDeltaMovement(way.length() > 2.4 ? way.normalize().scale(2.4) : way);
            this.hasImpulse = true;
            this.fallDistance = 0;
         } else if (this.age >= LANDS && !this.landed && (this.onGround() || this.age > LANDS + 12)) {
            this.landed = true;
            this.setDeltaMovement(Vec3.ZERO);
            this.sound(SoundEvents.WOOD_BREAK, 2.4F, .4F);
            this.sound(SoundEvents.GENERIC_EXPLODE.value(), .6F, .8F);
            this.dirt(level, 50);
            Fx.ring(level, this.getX(), this.getY() + .2, this.getZ(), ORANGE);
            Fight.burst(this, this.getX(), this.getY(), this.getZ(), CRUSH, this.power(1.3F), Fight.blocks(this));
         } else if (this.age == LANDS) {
            this.setDeltaMovement(0, Math.min(0, this.getDeltaMovement().y), 0);
         }
         if (this.landed && this.age >= LANDS + 18) {
            this.rest(30);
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
