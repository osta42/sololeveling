package com.sololeveling;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Those who hold floor 2 (docs/floors/02-long-ward.md, section 6). The first number of an attack's times is its warning. */
public final class Floor02Mobs {
   private Floor02Mobs() {
   }

   /** What the four share: warnings on the floor, blows that know when they were parried, reeling, and a way out when stuck. */
   abstract static class Patient extends FloorMob {
      public static final int DAZED = 40;
      private int daze, stuck;
      private double wasX, wasZ;
      /** Somebody turned the last blow aside. */
      protected boolean parried;

      Patient(EntityType<? extends FloorMob> type, Level level) {
         super(type, level);
      }

      final Floor02Fight fight() {
         return Floor02Fight.of(this.stage);
      }

      /** Lays a warning down for some ticks: its colour in the lowest two bits, how long it lasts above them. */
      final FloorProp warn(String shape, Vec3 at, float yaw, float size, int colour, int ticks) {
         return FloorProp.place((ServerLevel)this.level(), "f02/" + shape, at.x, at.y + 0.02, at.z, yaw, size, colour | ticks << 2).passing(ticks + 2);
      }

      final void daze(int ticks) {
         this.daze = ticks;
         this.act(DAZED);
      }

      /** For the art: a long reel. */
      protected boolean reeled(int act) {
         if (act != DAZED) {
            return false;
         }
         if (this.age >= this.daze) {
            this.done(14);
         }
         return true;
      }

      /** As {@link #swing}, but nothing nearer than {@code from} is hit, and it is known afterwards whether it was parried. */
      final List<ServerPlayer> strike(double from, double reach, float arc, float power, double push) {
         List<ServerPlayer> hit = new ArrayList<>();
         this.parried = false;
         long now = this.level().getGameTime();
         for (ServerPlayer player : this.hunters(reach + 4.0)) {
            double far = flat(this.getX(), this.getZ(), player);
            if (far > reach + 0.4 || far < from || this.off(player) > arc / 2.0F || Math.abs(player.getY() - this.getY()) > 3.5) {
               continue;
            }
            boolean ready = Sys.data(player).time("parry.until") >= now;
            if (player.hurt(this.damageSources().mobAttack(this), this.power(power))) {
               player.knockback(push, this.getX() - player.getX(), this.getZ() - player.getZ());
               hit.add(player);
            } else if (ready && Sys.data(player).time("parry.until") == 0L) {
               this.parried = true;
            }
         }
         return hit;
      }

      /** A straight blow, {@code wide} across. */
      final List<ServerPlayer> thrust(double reach, double wide, float power) {
         List<ServerPlayer> hit = new ArrayList<>();
         this.parried = false;
         long now = this.level().getGameTime();
         double a = Math.toRadians(this.getYRot()), dx = -Math.sin(a), dz = Math.cos(a);
         for (ServerPlayer player : this.hunters(reach + 4.0)) {
            double x = player.getX() - this.getX(), z = player.getZ() - this.getZ(), along = x * dx + z * dz, off = Math.abs(x * dz - z * dx);
            if (along < 0.2 || along > reach + 0.3 || off > wide / 2 + 0.3 || Math.abs(player.getY() - this.getY()) > 3) {
               continue;
            }
            boolean ready = Sys.data(player).time("parry.until") >= now;
            if (player.hurt(this.damageSources().mobAttack(this), this.power(power))) {
               player.knockback(0.5, -dx, -dz);
               hit.add(player);
            } else if (ready && Sys.data(player).time("parry.until") == 0L) {
               this.parried = true;
            }
         }
         return hit;
      }

      final void turnTo(float speed) {
         ServerPlayer hunter = this.nearest();
         if (hunter != null) {
            this.face(hunter.getX(), hunter.getZ(), speed);
         }
      }

      /** Steps away from them, still looking at them. */
      final void back(ServerPlayer hunter, double blocks, double speed) {
         double x = this.getX() - hunter.getX(), z = this.getZ() - hunter.getZ(), l = Math.max(0.1, Math.hypot(x, z));
         if (this.tickCount % 6 == 0 || this.getNavigation().isDone()) {
            this.getNavigation().moveTo(this.getX() + x / l * blocks, this.getY(), this.getZ() + z / l * blocks, speed);
         }
      }

      /** Runs a warning's end back along where it looks. */
      final float yaw() {
         return this.getYRot();
      }

      @Override
      protected void always(ServerLevel level) {
         super.always(level);
         // one that finds no way for five seconds steps through a curtain and out of another
         if (this.act() != REST || this.stage == null) {
            this.stuck = 0;
            return;
         }
         ServerPlayer hunter = this.nearest();
         if (this.tickCount % 10 == 0) {
            boolean still = Math.hypot(this.getX() - this.wasX, this.getZ() - this.wasZ) < 0.3;
            this.wasX = this.getX();
            this.wasZ = this.getZ();
            this.stuck = still && hunter != null && this.distanceTo(hunter) > 9.0 ? this.stuck + 10 : 0;
         }
         if (this.stuck >= 100 && hunter != null) {
            this.stuck = 0;
            this.through(level, hunter);
         }
      }

      private void through(ServerLevel level, ServerPlayer hunter) {
         double hx = this.stage.x(hunter.getX()), hz = this.stage.z(hunter.getZ());
         double side = hx > 0 ? 1 : -1;
         for (double step : new double[] {8, -8, 5, -5, 11, -11}) {
            double z = Mth.clamp(hz + step, -77, 76);
            double y = z < -18.5 && z > -42.5 ? -2 : 0;
            Vec3 to = this.stage.world(side * 6, y, z);
            AABB box = this.getDimensions(this.getPose()).makeBoundingBox(to);
            if (level.noCollision(this, box) && !level.noCollision(this, box.move(0, -0.6, 0))) {
               level.sendParticles(ParticleTypes.WHITE_ASH, this.getX(), this.getY() + 1, this.getZ(), 20, 0.4, 0.8, 0.4, 0.01);
               this.teleportTo(to.x, to.y, to.z);
               level.sendParticles(ParticleTypes.WHITE_ASH, to.x, to.y + 1, to.z, 20, 0.4, 0.8, 0.4, 0.01);
               this.sound(SoundEvents.WOOL_FALL, 1.4F, 0.7F);
               return;
            }
         }
      }

      @Override
      protected net.minecraft.sounds.SoundEvent getHurtSound(DamageSource source) {
         return SoundEvents.WOOL_HIT;
      }
   }

   // ================================================================ the Bedridden

   public static final class Bedridden extends Patient {
      public static final int GRAB = FIRST, HOLD = FIRST + 1, DRAG = FIRST + 2, TANGLED = FIRST + 3;
      private static final double OUT = 5.9;
      /** The curtain it lies behind. */
      Floor02Fight.Front front;
      private ServerPlayer holding;
      private int shy;

      public Bedridden(EntityType<? extends Bedridden> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "bedridden";
      }

      @Override
      protected int waking() {
         return 30;
      }

      @Override
      protected int dying() {
         return 60;
      }

      /** Still behind its cloth. */
      boolean abed() {
         return this.asleep() || this.act() == WAKE && this.age < 20;
      }

      boolean holds() {
         return this.act() == HOLD && this.holding != null;
      }

      @Override
      protected void woken(ServerLevel level) {
         this.sound(SoundEvents.PLAYER_BREATH, 1.6F, 0.6F);
         this.sound(SoundEvents.CHAIN_PLACE, 0.8F, 0.6F);
      }

      private double side() {
         return this.front == null ? 0 : this.front.side;
      }

      /** Puts it on the way from its bed to the floor before its curtain: 0 in bed, 1 there. */
      private void out(double t) {
         if (this.front == null) {
            return;
         }
         Vec3 to = this.stage.world(this.side() * (Floor02Ward.BED + (OUT - Floor02Ward.BED) * t), (1 - t * t) + Math.sin(Math.PI * t) * 0.5, this.front.z);
         this.setPos(to.x, to.y, to.z);
         this.setDeltaMovement(Vec3.ZERO);
         this.fallDistance = 0;
      }

      @Override
      protected void always(ServerLevel level) {
         super.always(level);
         if (this.shy > 0) {
            this.shy--;
         }
         if (this.act() == WAKE && this.front != null) {
            if (this.age == 12) {
               this.sound(SoundEvents.PLAYER_BREATH, 1.8F, 0.9F);
            }
            if (this.age == 20 && this.fight() != null) {
               this.fight().open(this.front);
            }
            if (this.age >= 22 && this.age <= 29) {
               this.out((this.age - 21) / 8.0);
            }
            if (this.age == 29) {
               this.sound(SoundEvents.MUD_FALL, 1.2F, 0.9F);
            }
         }
      }

      @Override
      public boolean hurt(DamageSource source, float amount) {
         if (this.level().isClientSide || !(source.getEntity() instanceof ServerPlayer)) {
            return super.hurt(source, amount);
         }
         if (this.abed()) {
            // struck through the cloth: it comes down with it
            this.act(TANGLED);
            if (this.fight() != null && this.front != null) {
               this.fight().drop(this.front);
               this.out(1);
            }
            this.sound(SoundEvents.RAVAGER_STUNNED, 0.7F, 1.7F);
            Fx.shards((ServerLevel)this.level(), this.getX(), this.getY() + 0.6, this.getZ(), 16, 0.8, 0.3, 0xFFD080);
            return super.hurt(source, amount * 2.0F);
         }
         boolean held = this.act() == HOLD;
         boolean done = super.hurt(source, amount);
         if (done && held && this.isAlive()) {
            this.release();
            this.daze(16);
         }
         return done;
      }

      private void release() {
         if (this.holding != null && this.fight() != null) {
            this.fight().held.remove(this.holding.getUUID());
         }
         this.holding = null;
         this.shy = 50;
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         if (this.shy > 0) {
            this.back(hunter, 5, 0.9);
            return;
         }
         // quick bursts of four blocks with stops between
         boolean moves = (this.tickCount + this.getId() * 7) % 34 < 20;
         if (moves || distance < 2.4) {
            this.stalk(hunter, 2.3, 1.0);
         } else {
            this.getNavigation().stop();
            this.face(hunter.getX(), hunter.getZ(), 16.0F);
         }
         if (this.gap <= 0 && distance < 3.0 && Math.abs(hunter.getY() - this.getY()) < 1.5) {
            this.act(GRAB);
         }
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         if (this.reeled(act)) {
            return;
         }
         switch (act) {
            case GRAB -> {
               if (this.age == 1) {
                  this.turnTo(90.0F);
                  this.warn("line", this.position(), this.yaw(), 3.2F, Floor02Shapes.WHITE, 14);
                  this.sound(SoundEvents.PLAYER_BREATH, 1.6F, 1.3F);
               }
               if (this.age == 13) {
                  this.lunge(0.35, 0.1);
               }
               if (this.age == 15) {
                  this.sound(SoundEvents.MUD_HIT, 1.2F, 1.2F);
                  List<ServerPlayer> hit = this.thrust(3.0, 0.9, 0.7F);
                  if (this.parried) {
                     this.daze(40);
                     return;
                  }
                  Floor02Fight fight = this.fight();
                  if (!hit.isEmpty() && fight != null && fight.held.size() < 2 && !fight.held.containsKey(hit.get(0).getUUID())) {
                     this.holding = hit.get(0);
                     fight.held.put(this.holding.getUUID(), this);
                     this.act(HOLD);
                     return;
                  }
               }
               if (this.age >= 26) {
                  this.shy = 24;
                  this.done(60);
               }
            }
            case HOLD -> this.hold(level);
            case DRAG -> {
               if (this.age >= 14) {
                  this.shy = 50;
                  this.done(60);
               }
            }
            case TANGLED -> {
               if (this.age % 9 == 3) {
                  this.sound(SoundEvents.WOOL_STEP, 1.0F, 0.8F);
               }
               if (this.age >= 50) {
                  this.done(12);
               }
            }
            default -> this.done(10);
         }
      }

      private void hold(ServerLevel level) {
         ServerPlayer who = this.holding;
         if (who == null) {
            if (this.age >= 20) {
               this.act(DRAG);
            }
            return;
         }
         if (!who.isAlive() || who.isSpectator() || who.distanceTo(this) > 3.6) {
            // dodged out of its hands
            this.release();
            this.daze(12);
            return;
         }
         this.face(who.getX(), who.getZ(), 30.0F);
         who.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 3, 5, false, false, false));
         if (this.age % 5 == 1) {
            this.sound(SoundEvents.WOOL_STEP, 1.0F, 0.5F + this.age * 0.03F);
            level.sendParticles(ParticleTypes.CRIT, who.getX(), who.getY() + 0.3, who.getZ(), 4, 0.2, 0.1, 0.2, 0.05);
         }
         if (this.age >= 20) {
            this.burnt(who, 0.9F);
            // four blocks towards its bed, or where it stands if that is behind it
            double x = this.front == null ? this.getX() - who.getX() : this.stage.world(this.side() * 8.5, 0, this.front.z).x - who.getX();
            double z = this.front == null ? this.getZ() - who.getZ() : this.stage.world(0, 0, this.front.z).z - who.getZ();
            double l = Math.max(0.5, Math.hypot(x, z)), pull = Math.min(1.25, l * 0.32);
            who.setDeltaMovement(x / l * pull, 0.22, z / l * pull);
            who.hurtMarked = true;
            this.sound(SoundEvents.WOOL_BREAK, 1.5F, 0.6F);
            this.release();
            this.act(DRAG);
         }
      }

      @Override
      public void die(DamageSource source) {
         this.release();
         super.die(source);
         this.sound(SoundEvents.NOTE_BLOCK_BELL.value(), 0.8F, 1.7F);
      }

      @Override
      public boolean isPushable() {
         return !this.asleep() && this.act() != WAKE && super.isPushable();
      }
   }

   // ================================================================ the Snuffer

   public static final class Snuffer extends Patient {
      public static final int THRUST = FIRST, HOOK = FIRST + 1, SNUFF = FIRST + 2, DOUSE = FIRST + 3;
      private int hook, snuff, unstruck, bay;

      public Snuffer(EntityType<? extends Snuffer> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "snuffer";
      }

      @Override
      protected int waking() {
         return 24;
      }

      @Override
      protected int dying() {
         return 44;
      }

      @Override
      protected void woken(ServerLevel level) {
         this.sound(SoundEvents.CHAIN_HIT, 1.6F, 0.6F);
      }

      @Override
      protected void always(ServerLevel level) {
         super.always(level);
         this.hook--;
         this.snuff--;
         this.unstruck++;
         if (this.act() == REST && this.tickCount % 24 == 0 && this.getDeltaMovement().horizontalDistanceSqr() > 0.001) {
            this.sound(SoundEvents.CHAIN_STEP, 0.7F, 1.3F);
         }
      }

      @Override
      public boolean hurt(DamageSource source, float amount) {
         if (!this.level().isClientSide && source.getEntity() instanceof ServerPlayer hunter) {
            this.unstruck = 0;
            if (this.off(hunter) > 120.0F) {
               // the pole is slow to turn
               amount *= 1.25F;
            }
            if (this.act() == DOUSE) {
               this.sound(SoundEvents.CHAIN_BREAK, 1.2F, 1.1F);
               this.done(20);
            }
         }
         return super.hurt(source, amount);
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         Floor02Fight fight = this.fight();
         if (this.unstruck > 240 && fight != null && this.gap <= 0) {
            int near = fight.nearestLit(this.stage.z(this.getZ()), 24);
            if (near != 0) {
               this.bay = near;
               double z = Floor02Hall.lo(near) + 5.5;
               Vec3 under = this.stage.world(0, 0, z);
               if (Math.hypot(this.getX() - under.x, this.getZ() - under.z) < 5.5) {
                  this.act(DOUSE);
               } else if (this.tickCount % 10 == 0 || this.getNavigation().isDone()) {
                  this.getNavigation().moveTo(under.x, under.y, under.z, 1.1);
               }
               return;
            }
            this.unstruck = 0;
         }
         if (distance < 2.4) {
            this.back(hunter, 5, 1.15);
         } else {
            this.stalk(hunter, 4.0, 1.0);
         }
         if (this.gap > 0) {
            return;
         }
         if (this.snuff <= 0 && distance > 3.0 && distance < 9.0) {
            this.snuff = 260;
            this.act(SNUFF);
         } else if (this.hook <= 0 && distance > 1.2 && distance < 3.9) {
            this.hook = 130;
            this.act(HOOK);
         } else if (distance < 4.8 && distance > 0.8) {
            this.act(THRUST);
         }
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         if (this.reeled(act)) {
            return;
         }
         switch (act) {
            case THRUST -> {
               if (this.age == 1) {
                  this.turnTo(120.0F);
                  this.warn("line", this.position(), this.yaw(), 5.0F, Floor02Shapes.AMBER, 14);
                  this.sound(SoundEvents.IRON_TRAPDOOR_CLOSE, 1.2F, 1.6F);
               }
               if (this.age == 15) {
                  this.sound(SoundEvents.TRIDENT_THROW.value(), 1.0F, 0.8F);
                  this.thrust(5.0, 0.8, 1.0F);
                  if (this.parried) {
                     this.daze(26);
                     return;
                  }
               }
               if (this.age >= 28) {
                  this.done(40);
               }
            }
            case HOOK -> {
               if (this.age == 1) {
                  this.turnTo(120.0F);
                  this.warn("arc", this.position(), this.yaw(), 4.0F, Floor02Shapes.AMBER, 18);
                  this.sound(SoundEvents.CHAIN_PLACE, 1.4F, 0.6F);
               }
               if (this.age == 19) {
                  this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.4F, 0.6F);
                  this.strike(1.5, 4.0, 180.0F, 1.2F, 1.3);
                  if (this.parried) {
                     this.daze(26);
                     return;
                  }
               }
               if (this.age >= 34) {
                  this.done(70);
               }
            }
            case SNUFF -> {
               if (this.age == 1) {
                  ServerPlayer hunter = this.nearest();
                  Vec3 at = hunter == null ? this.ahead(3.0) : new Vec3(hunter.getX(), this.stage == null ? hunter.getY() : this.ground(hunter), hunter.getZ());
                  this.warn("ring", at, 0, 1.0F, Floor02Shapes.AMBER, 24);
                  this.warn("cone", at, 0, 1.0F, 0, 42);
                  this.sound(SoundEvents.CHAIN_STEP, 1.6F, 0.5F);
                  this.mark(at.x, at.y, at.z, 1.0, 24, 1.5F, 0xFFD080, () -> {
                     this.level().playSound(null, at.x, at.y, at.z, SoundEvents.ANVIL_LAND, this.getSoundSource(), 0.7F, 1.3F);
                     for (ServerPlayer player : this.hunters(60.0)) {
                        if (flat(at.x, at.z, player) <= 1.3 && Math.abs(player.getY() - at.y) < 3) {
                           player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 1));
                        }
                     }
                  });
               }
               if (this.age < 20) {
                  this.turnTo(8.0F);
               }
               if (this.age >= 38) {
                  this.done(50);
               }
            }
            case DOUSE -> {
               if (this.age % 7 == 1 && this.age < 30) {
                  this.sound(SoundEvents.CHAIN_STEP, 1.8F, 0.5F + this.age * 0.02F);
               }
               if (this.age == 30) {
                  if (this.fight() != null && this.bay != 0) {
                     this.fight().douse(this.bay, 1.6F);
                  }
                  this.unstruck = 0;
               }
               if (this.age >= 44) {
                  this.done(30);
               }
            }
            default -> this.done(10);
         }
      }

      /** The height of the floor a hunter is over, also while they jump. */
      private double ground(ServerPlayer hunter) {
         Vec3 from = hunter.position().add(0, 0.2, 0);
         HitResult hit = this.level().clip(new ClipContext(from, from.add(0, -5, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
         return hit.getType() == HitResult.Type.MISS ? hunter.getY() : hit.getLocation().y;
      }

      @Override
      public void die(DamageSource source) {
         super.die(source);
         this.sound(SoundEvents.CANDLE_EXTINGUISH, 1.6F, 0.7F);
         this.sound(SoundEvents.BELL_BLOCK, 0.7F, 1.8F);
      }

      @Override
      protected net.minecraft.sounds.SoundEvent getHurtSound(DamageSource source) {
         return SoundEvents.CHAIN_HIT;
      }
   }

   // ================================================================ the Turner

   public static final class Turner extends Patient {
      public static final int CHARGE = FIRST, SWEEP = FIRST + 1, TURN = FIRST + 2, DROP = FIRST + 3, BREAK = FIRST + 4;
      /** The flag that his bed is over his head. */
      public static final int LOAD = 0;
      private static final int WARNED = 26, RUNS = 32;
      private int charges, turn;
      private float bed;
      private boolean dropped, crashed;
      private final List<ServerPlayer> thrown = new ArrayList<>();
      private float way;

      public Turner(EntityType<? extends Turner> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "turner";
      }

      @Override
      protected int waking() {
         return 24;
      }

      @Override
      protected int dying() {
         return 60;
      }

      @Override
      protected void woken(ServerLevel level) {
         this.sound(SoundEvents.NOTE_BLOCK_DIDGERIDOO.value(), 2.4F, 0.6F);
      }

      /** Going with the bed, past its warning. */
      private boolean runs() {
         return this.act() == CHARGE && this.age > WARNED;
      }

      @Override
      protected void always(ServerLevel level) {
         super.always(level);
         this.turn--;
         if (this.flag(LOAD) && this.act() != DROP) {
            this.flag(LOAD, false);
         }
         if (this.asleep() || !this.isAlive()) {
            return;
         }
         if (this.form() == 1 && this.tickCount % 22 == 0) {
            // the one wheel, heard long before he is seen
            this.sound(SoundEvents.ITEM_FRAME_ROTATE_ITEM, 2.6F, 0.5F);
            this.sound(SoundEvents.BAT_AMBIENT, 0.8F, 0.6F);
         }
         if (this.tickCount % 90 == 0 || this.tickCount % 90 == 14) {
            this.sound(SoundEvents.NOTE_BLOCK_DIDGERIDOO.value(), 1.4F, this.tickCount % 90 == 0 ? 0.6F : 0.5F);
         }
      }

      @Override
      public boolean hurt(DamageSource source, float amount) {
         if (!this.level().isClientSide && source.getEntity() instanceof ServerPlayer hunter) {
            if (this.act() == DAZED && this.crashed) {
               amount *= 1.5F;
            } else if (this.form() == 2 && this.act() == REST && this.off(hunter) < 60.0F) {
               amount *= 0.667F;
               this.sound(SoundEvents.SHIELD_BLOCK, 0.8F, 0.6F);
            }
            this.bed += this.form() == 1 ? amount : 0;
         }
         return super.hurt(source, amount);
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         this.crashed = false;
         if (this.form() == 1) {
            if (this.charges >= 3 || this.bed >= this.getMaxHealth() * 0.24F) {
               this.act(BREAK);
               return;
            }
            // the one farthest off, so that nobody is out of it
            ServerPlayer far = hunter;
            for (ServerPlayer one : this.hunters(26.0)) {
               if (flat(this.getX(), this.getZ(), one) > flat(this.getX(), this.getZ(), far)) {
                  far = one;
               }
            }
            this.stalk(far, 12.0, 1.0);
            if (this.gap <= 0 && flat(this.getX(), this.getZ(), far) < 22.0 && this.hasLineOfSight(far)) {
               this.face(far.getX(), far.getZ(), 180.0F);
               this.act(CHARGE);
            }
            return;
         }
         this.stalk(hunter, 2.4, 1.0);
         if (this.gap > 0) {
            return;
         }
         if (!this.dropped && this.getHealth() < this.getMaxHealth() * 0.5F && distance < 12.0) {
            this.dropped = true;
            this.act(DROP);
         } else if (this.turn <= 0 && distance < 2.6) {
            this.turn = 220;
            this.act(TURN);
         } else if (distance < 3.8) {
            this.act(SWEEP);
         }
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         if (this.reeled(act)) {
            return;
         }
         switch (act) {
            case CHARGE -> this.charge(level);
            case BREAK -> {
               if (this.age == 1) {
                  this.sound(SoundEvents.CHAIN_PLACE, 2.0F, 0.5F);
               }
               if (this.age == 16) {
                  this.sound(SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR, 1.4F, 0.7F);
                  this.sound(SoundEvents.ANVIL_LAND, 0.8F, 0.8F);
                  this.form(2);
                  this.warn("wreck", this.ahead(2.4), this.yaw(), 1.0F, 0, 900);
                  Vec3 at = this.ahead(2.4);
                  level.sendParticles(ParticleTypes.POOF, at.x, at.y + 0.6, at.z, 24, 0.7, 0.4, 0.7, 0.05);
               }
               if (this.age >= 30) {
                  this.done(16);
               }
            }
            case SWEEP -> {
               if (this.age == 1) {
                  this.form(2);
                  this.turnTo(90.0F);
                  this.warn("arc", this.position(), this.yaw(), 4.0F, Floor02Shapes.AMBER, 20);
                  this.sound(SoundEvents.ARMOR_EQUIP_LEATHER.value(), 2.0F, 0.5F);
               }
               if (this.age == 21) {
                  this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.8F, 0.5F);
                  this.strike(0, 4.0, 180.0F, 1.8F, 1.0);
                  if (this.parried) {
                     this.daze(30);
                     return;
                  }
               }
               if (this.age >= 36) {
                  this.done(60);
               }
            }
            case TURN -> {
               if (this.age == 1) {
                  this.form(2);
                  this.turnTo(90.0F);
                  this.warn("ring", this.ahead(1.6), 0, 1.25F, Floor02Shapes.WHITE, 22);
                  this.sound(SoundEvents.ARMOR_EQUIP_LEATHER.value(), 2.0F, 0.7F);
               }
               if (this.age == 23) {
                  Vec3 behind = this.ahead(-1.0).subtract(this.position());
                  List<ServerPlayer> hit = this.strike(0, 2.5, 100.0F, 1.6F, 0);
                  if (this.parried) {
                     this.daze(30);
                     return;
                  }
                  for (ServerPlayer player : hit) {
                     // over his shoulder, six blocks
                     player.setDeltaMovement(behind.x * 1.15, 0.75, behind.z * 1.15);
                     player.hurtMarked = true;
                  }
                  this.sound(SoundEvents.WOOL_BREAK, 1.8F, 0.5F);
               }
               if (this.age >= 40) {
                  this.done(70);
               }
            }
            case DROP -> {
               if (this.age == 1) {
                  this.form(2);
                  this.flag(LOAD, true);
                  ServerPlayer hunter = this.nearest();
                  Vec3 at = hunter == null ? this.ahead(4.5) : new Vec3(hunter.getX(), Math.min(hunter.getY(), this.getY() + 1.0), hunter.getZ());
                  if (hunter != null) {
                     this.face(at.x, at.z, 180.0F);
                  }
                  this.warn("ring", at, 0, 2.5F, Floor02Shapes.ORANGE, 28);
                  this.warn("bedfall", at, this.yaw() + 90, 1.0F, 0, 70);
                  this.sound(SoundEvents.RAVAGER_ROAR, 1.0F, 0.7F);
                  this.mark(at.x, at.y, at.z, 2.5, 28, 2.2F, 0xFF7A2A, () -> {
                     this.level().playSound(null, at.x, at.y, at.z, SoundEvents.ANVIL_LAND, this.getSoundSource(), 1.4F, 0.6F);
                     this.level().playSound(null, at.x, at.y, at.z, SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR, this.getSoundSource(), 1.2F, 0.6F);
                  });
               }
               if (this.age == 23) {
                  this.flag(LOAD, false);
               }
               if (this.age >= 46) {
                  this.done(50);
               }
            }
            default -> this.done(10);
         }
      }

      private void charge(ServerLevel level) {
         if (this.age == 1) {
            this.way = this.yaw();
            this.thrown.clear();
            this.warn("lane", this.position(), this.way, 1.0F, 0, WARNED + 4);
            this.sound(SoundEvents.RAVAGER_ROAR, 1.2F, 0.6F);
         }
         // the lane does not turn any more, so neither does he
         this.setYRot(this.way);
         this.yBodyRot = this.way;
         this.setYHeadRot(this.way);
         if (this.age <= WARNED) {
            if (this.age % 6 == 2) {
               this.sound(SoundEvents.BAT_AMBIENT, 1.4F, 0.5F + this.age * 0.02F);
            }
            return;
         }
         double a = Math.toRadians(this.way), dx = -Math.sin(a), dz = Math.cos(a);
         if (this.age <= WARNED + RUNS) {
            // the bed goes before him: what it strikes stops it, be it only a step
            Vec3 nose = this.position().add(dx * 3.6, 0, dz * 3.6);
            boolean stopped = !level.noBlockCollision(this, new AABB(nose.x - 0.6, nose.y + 0.15, nose.z - 0.6, nose.x + 0.6, nose.y + 1.0, nose.z + 0.6)) || this.age > WARNED + 3 && this.horizontalCollision;
            boolean hole = level.noBlockCollision(this, new AABB(nose.x - 0.4, nose.y - 0.35, nose.z - 0.4, nose.x + 0.4, nose.y - 0.05, nose.z + 0.4));
            if (stopped || hole) {
               this.setDeltaMovement(Vec3.ZERO);
               this.charges++;
               this.crashed = true;
               this.sound(SoundEvents.ANVIL_LAND, 1.4F, 0.7F);
               this.sound(SoundEvents.ZOMBIE_ATTACK_IRON_DOOR, 1.4F, 0.6F);
               level.sendParticles(ParticleTypes.POOF, nose.x, nose.y + 0.6, nose.z, 18, 0.6, 0.4, 0.6, 0.05);
               this.daze(60);
               return;
            }
            this.setDeltaMovement(dx * 0.75, this.getDeltaMovement().y, dz * 0.75);
            this.hasImpulse = true;
            if (this.age % 5 == 0) {
               this.sound(SoundEvents.MINECART_RIDING, 0.9F, 1.4F);
            }
            for (ServerPlayer player : this.hunters(8.0)) {
               double x = player.getX() - this.getX(), z = player.getZ() - this.getZ(), along = x * dx + z * dz, off = x * dz - z * dx;
               if (along > -0.6 && along < 4.4 && Math.abs(off) < 1.5 && Math.abs(player.getY() - this.getY()) < 1.4 && !this.thrown.contains(player)) {
                  this.thrown.add(player);
                  if (this.burnt(player, 2.6F)) {
                     double s = off >= 0 ? 1 : -1;
                     player.setDeltaMovement(dz * s * 1.0 + dx * 0.4, 0.5, -dx * s * 1.0 + dz * 0.4);
                     player.hurtMarked = true;
                  }
               }
            }
            return;
         }
         this.setDeltaMovement(this.getDeltaMovement().scale(0.5));
         if (this.age >= WARNED + RUNS + 14) {
            this.charges++;
            this.done(90);
         }
      }

      @Override
      public boolean isPushable() {
         return !this.runs() && super.isPushable();
      }

      @Override
      public void knockback(double strength, double x, double z) {
         if (!this.runs()) {
            super.knockback(strength * 0.4, x, z);
         }
      }

      @Override
      public void die(DamageSource source) {
         super.die(source);
         this.sound(SoundEvents.NOTE_BLOCK_DIDGERIDOO.value(), 2.0F, 0.5F);
      }

      @Override
      protected net.minecraft.sounds.SoundEvent getHurtSound(DamageSource source) {
         return SoundEvents.ARMOR_EQUIP_LEATHER.value();
      }
   }

   // ================================================================ the Night Sister

   public static final class Sister extends Patient {
      public static final int SWING = FIRST, SHADOW = FIRST + 1, HUSH = FIRST + 2, ROUND = FIRST + 3, HIDE = FIRST + 4, LEAP = FIRST + 5;
      /** Flags: her lamp is out; she cannot be seen. */
      public static final int OUT = 0, GONE = 1;
      private int shadow = 60, hush = 160, rounds;
      private boolean hidden;
      private float before;
      private Floor02Fight.Front behind;
      private Bedridden patient;
      private final List<Floor02Fight.Front> hands = new ArrayList<>();
      private final List<ServerPlayer> waved = new ArrayList<>();

      public Sister(EntityType<? extends Sister> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "sister";
      }

      @Override
      protected int waking() {
         return 40;
      }

      @Override
      protected int dying() {
         return 70;
      }

      @Override
      protected boolean canReel() {
         return super.canReel() && this.act() != HIDE;
      }

      @Override
      protected void woken(ServerLevel level) {
         this.sound(SoundEvents.CHAIN_HIT, 2.0F, 1.6F);
         this.sound(SoundEvents.PLAYER_BREATH, 2.0F, 0.4F);
      }

      @Override
      protected void always(ServerLevel level) {
         super.always(level);
         this.shadow--;
         this.hush--;
         if (this.act() != SHADOW && !this.hands.isEmpty()) {
            // staggered out of it: the hands let go
            this.letGo();
         }
         if (this.asleep() || !this.isAlive() || this.flag(GONE)) {
            return;
         }
         if (this.tickCount % 26 == 0) {
            this.sound(SoundEvents.CHAIN_HIT, 0.5F, 1.8F);
         }
         if (this.tickCount % 80 == 0 || this.tickCount % 80 == 40) {
            // the two notes he hummed
            this.sound(SoundEvents.NOTE_BLOCK_DIDGERIDOO.value(), 1.2F, this.tickCount % 80 == 0 ? 0.6F : 0.5F);
         }
      }

      @Override
      protected boolean untouched(DamageSource source) {
         return this.flag(GONE) || super.untouched(source);
      }

      /** Struck through the cloth she stands behind. */
      void found(ServerPlayer hunter) {
         if (this.act() != HIDE || this.behind == null) {
            return;
         }
         Floor02Fight.Front front = this.behind;
         this.fight().drop(front);
         this.behind = null;
         this.flag(GONE, false);
         Vec3 to = this.stage.world(front.side * 6.2, 0, front.z);
         this.setPos(to.x, to.y, to.z);
         this.sound(SoundEvents.RAVAGER_STUNNED, 1.0F, 1.4F);
         this.daze(60);
         this.flag(OUT, false);
         this.hurt(this.damageSources().playerAttack(hunter), (float)hunter.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE));
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         Floor02Fight fight = this.fight();
         float health = this.getHealth() / this.getMaxHealth();
         if (fight != null && (this.rounds == 0 && health < 0.75F || this.rounds == 1 && health < 0.35F)) {
            this.rounds++;
            this.patient = null;
            for (FloorMob mob : this.stage.group(7)) {
               if (mob.asleep() && mob instanceof Bedridden one) {
                  this.patient = one;
                  break;
               }
            }
            if (this.patient != null) {
               this.act(ROUND);
               return;
            }
         }
         if (fight != null && !this.hidden && health < 0.5F) {
            List<Floor02Fight.Front> all = fight.cloths(this.stage.x(this.getX()), this.stage.z(this.getZ()), 22);
            if (!all.isEmpty()) {
               this.hidden = true;
               this.behind = all.get(Math.min(all.size() - 1, 1 + this.getRandom().nextInt(3)));
               this.act(HIDE);
               return;
            }
         }
         this.stalk(hunter, 2.6, 1.0);
         if (this.gap > 0) {
            return;
         }
         if (this.shadow <= 0 && fight != null && distance < 16.0 && !this.cloths(hunter).isEmpty()) {
            this.shadow = 170;
            this.act(SHADOW);
         } else if (this.hush <= 0 && distance < 10.0) {
            this.hush = 320;
            this.act(HUSH);
         } else if (distance < 3.3) {
            this.act(SWING);
         }
      }

      private List<Floor02Fight.Front> cloths(ServerPlayer hunter) {
         return this.fight().cloths(this.stage.x(hunter.getX()), this.stage.z(hunter.getZ()), 11);
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         if (this.reeled(act)) {
            return;
         }
         switch (act) {
            case SWING -> this.swingLamp(level, 16);
            case LEAP -> this.swingLamp(level, 20);
            case SHADOW -> this.longShadow(level);
            case HUSH -> this.hushed(level);
            case ROUND -> this.round(level);
            case HIDE -> this.hide(level);
            default -> this.done(10);
         }
      }

      private void swingLamp(ServerLevel level, int warned) {
         if (this.age == 1) {
            this.turnTo(120.0F);
            this.warn("arc", this.position(), this.yaw(), 3.5F, Floor02Shapes.AMBER, warned);
            this.sound(SoundEvents.CHAIN_STEP, 1.4F, 1.7F);
         }
         if (this.age == warned + 1) {
            this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.4F, 0.8F);
            this.sound(SoundEvents.FIRECHARGE_USE, 0.8F, 1.3F);
            this.strike(0, 3.5, 180.0F, 1.4F, 0.6);
            if (this.parried) {
               this.sound(SoundEvents.CANDLE_EXTINGUISH, 1.6F, 1.0F);
               this.daze(40);
               return;
            }
         }
         if (this.age >= warned + 16) {
            this.done(45);
         }
      }

      private void longShadow(ServerLevel level) {
         Floor02Fight fight = this.fight();
         if (this.age == 1) {
            this.hands.clear();
            this.sound(SoundEvents.PLAYER_BREATH, 1.8F, 0.5F);
            List<ServerPlayer> hunters = this.hunters(26.0);
            if (fight != null && hunters.isEmpty()) {
               // looked at by nobody who can be hurt
               this.hands.addAll(fight.cloths(this.stage.x(this.getX()), this.stage.z(this.getZ()), 12).stream().limit(3).toList());
            }
            int most = hunters.size() < 2 ? 3 : 1;
            for (ServerPlayer hunter : hunters) {
               if (fight != null && this.hands.size() < 4) {
                  this.cloths(hunter).stream().filter(f -> !this.hands.contains(f)).limit(most).forEach(this.hands::add);
               }
            }
            for (Floor02Fight.Front front : this.hands) {
               front.set(Floor02Fight.HAND);
               this.warn("hatch", this.stage.world(front.x, 0, front.z), front.side * 90, 1.0F, 0, 24);
               this.stage.sound(SoundEvents.WOOL_STEP, front.x, 2, front.z, 1.6F, 0.5F);
            }
         }
         if (this.age == 25) {
            for (Floor02Fight.Front front : this.hands) {
               if (front.state() != Floor02Fight.HAND) {
                  // torn down before it could close
                  continue;
               }
               this.stage.sound(SoundEvents.PLAYER_ATTACK_SWEEP, front.x, 1, front.z, 1.6F, 0.5F);
               Vec3 mid = this.stage.world(front.side * 6.0, 0.8, front.z);
               level.sendParticles(ParticleTypes.SQUID_INK, mid.x, mid.y, mid.z, 26, 0.6, 0.4, 0.9, 0.02);
               for (ServerPlayer player : this.hunters(40.0)) {
                  double x = this.stage.x(player.getX()) * front.side, z = this.stage.z(player.getZ()) - front.z;
                  if (x > 4.3 && x < 8.0 && Math.abs(z) < 2.2 && this.stage.y(player.getY()) < 3.0) {
                     this.burnt(player, 1.3F);
                  }
               }
            }
         }
         if (this.age >= 40) {
            this.letGo();
            this.done(30);
         }
      }

      /** A wave of white that runs out over the floor. Whoever it reaches is not healed for five seconds. */
      private void hushed(ServerLevel level) {
         if (this.age == 1) {
            this.waved.clear();
            this.warn("ring", this.position(), 0, 1.4F, Floor02Shapes.WHITE, 28);
            this.sound(SoundEvents.PLAYER_BREATH, 2.4F, 1.6F);
         }
         if (this.age < 24) {
            this.turnTo(8.0F);
         }
         if (this.age == 28) {
            this.warn("hush", this.position(), 0, 12.0F, 0, 16);
            this.sound(SoundEvents.PLAYER_BREATH, 3.0F, 1.9F);
            this.sound(SoundEvents.WARDEN_SONIC_CHARGE, 0.6F, 1.7F);
         }
         if (this.age > 28 && this.age <= 44) {
            double r = (this.age - 28) * 0.75;
            for (ServerPlayer player : this.hunters(16.0)) {
               double far = flat(this.getX(), this.getZ(), player);
               if (this.waved.contains(player) || far > r + 0.5 || far < r - 1.1) {
                  continue;
               }
               if (!player.onGround() && player.getY() > this.getY() + 0.35 || this.covered(player)) {
                  continue;
               }
               this.waved.add(player);
               if (this.burnt(player, 1.0F)) {
                  Floor02Hush.hush(player, 100);
               }
            }
         }
         if (this.age >= 56) {
            this.done(40);
         }
      }

      private boolean covered(ServerPlayer player) {
         return this.level().clip(new ClipContext(this.position().add(0, 0.4, 0), player.position().add(0, 0.4, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this)).getType() != HitResult.Type.MISS;
      }

      /** She bows over a bed. Struck hard enough meanwhile she lets them sleep. */
      private void round(ServerLevel level) {
         if (this.age == 1) {
            this.before = this.getHealth();
            this.sound(SoundEvents.NOTE_BLOCK_CHIME.value(), 1.6F, 0.6F);
         }
         if (this.patient != null && this.patient.isAlive() && this.age < 40) {
            Vec3 to = this.stage.world(this.patient.side() * 5.6, 0, this.patient.front.z);
            if (Math.hypot(to.x - this.getX(), to.z - this.getZ()) > 0.8) {
               if (this.age % 5 == 1) {
                  this.getNavigation().moveTo(to.x, to.y, to.z, 1.6);
               }
            } else {
               this.getNavigation().stop();
               this.face(this.patient.getX(), this.patient.getZ(), 14.0F);
            }
         }
         if (this.age < 60) {
            if (this.patient != null && this.before - this.getHealth() >= this.getMaxHealth() * 0.15F) {
               this.sound(SoundEvents.CANDLE_EXTINGUISH, 1.6F, 0.8F);
               this.patient = null;
               this.daze(40);
            }
            return;
         }
         if (this.patient != null && this.patient.isAlive()) {
            this.patient.rouse();
         }
         this.patient = null;
         this.done(30);
      }

      /** Her lamp goes out and she with it: behind the one cloth that is dark. */
      private void hide(ServerLevel level) {
         Floor02Fight.Front front = this.behind;
         if (this.age == 1) {
            this.flag(OUT, true);
            this.sound(SoundEvents.CANDLE_EXTINGUISH, 2.0F, 0.7F);
         }
         if (front == null) {
            // only shown, or nowhere to go
            if (this.age >= 60) {
               this.flag(OUT, false);
               this.done(20);
            }
            return;
         }
         if (this.age == 14) {
            level.sendParticles(ParticleTypes.LARGE_SMOKE, this.getX(), this.getY() + 1.6, this.getZ(), 40, 0.5, 1.0, 0.5, 0.01);
            this.flag(GONE, true);
            Vec3 to = this.stage.world(front.side * 8.7, 0, front.z);
            this.setPos(to.x, to.y, to.z);
            front.set(Floor02Fight.DARK);
         }
         if (this.age > 14) {
            this.setDeltaMovement(Vec3.ZERO);
            if (this.age % 30 == 0) {
               this.sound(SoundEvents.CHAIN_HIT, 1.0F, 1.7F);
            }
         }
         if (this.age >= 160) {
            this.behind = null;
            this.flag(GONE, false);
            this.flag(OUT, false);
            this.fight().open(front);
            Vec3 to = this.stage.world(front.side * 6.2, 0, front.z);
            this.setPos(to.x, to.y, to.z);
            this.act(LEAP);
         }
      }

      @Override
      public void die(DamageSource source) {
         super.die(source);
         this.flag(GONE, false);
         this.sound(SoundEvents.BELL_BLOCK, 2.0F, 0.5F);
         this.letGo();
      }

      private void letGo() {
         for (Floor02Fight.Front front : this.hands) {
            if (front.state() == Floor02Fight.HAND) {
               front.set(Floor02Fight.SHUT);
            }
         }
         this.hands.clear();
      }
   }
}
