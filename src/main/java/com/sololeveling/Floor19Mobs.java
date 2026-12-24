package com.sololeveling;

import java.util.ArrayList;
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
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Those who hold floor 19 (docs/floors/19-last-corridor.md, section 6). The first number of an attack's times is its warning. */
public final class Floor19Mobs {
   /** The flag of one who has the weight a lit lamp gives. */
   public static final int LIT = 0;

   private Floor19Mobs() {
   }

   /** What the four share: weight under lamps and none elsewhere, a way back from over an edge, warnings, blows. */
   abstract static class Adrift extends FloorMob {
      /** It has come into a lamp's ground: it stops, then drops to its knees. */
      public static final int DROP = 40;
      private final int[] cool = new int[8];
      private final List<FloorProp> shown = new ArrayList<>();
      private int heavy, stuck, inLight;
      private double wasX, wasZ;
      private boolean over;
      /** Its own place, and the last on which it stood safely. */
      protected Vec3 own, foot;
      /** Somebody turned the last blow aside. */
      protected boolean parried;

      Adrift(EntityType<? extends FloorMob> type, Level level) {
         super(type, level);
      }

      final Floor19Fight fight() {
         return Floor19Fight.of(this.stage);
      }

      final boolean lit() {
         return this.flag(LIT);
      }

      // ------------------------------------------------------------- places of the floor

      final double fx() {
         return this.stage.x(this.getX());
      }

      final double fz() {
         return this.stage.z(this.getZ());
      }

      /** The floor under a place in the world, or null over nothing. */
      final Vec3 floor(double x, double z) {
         if (this.stage == null) {
            return new Vec3(x, this.getY(), z);
         }
         double y = Floor19Map.under(this.stage.x(x), this.stage.z(z));
         return y == Floor19Map.NONE ? null : new Vec3(x, this.stage.middle.getY() + y, z);
      }

      /** It can go straight there and find ground all the way. */
      final boolean free(double x, double z) {
         return this.stage != null && Floor19Map.free(this.fx(), this.fz(), this.stage.x(x), this.stage.z(z));
      }

      /** On one of the ribbons nobody is thrown about. */
      final boolean ribbon(ServerPlayer player) {
         return this.stage != null && Floor19Map.ribbon(this.stage.z(player.getZ()));
      }

      // ------------------------------------------------------------- warnings

      /** Lays a warning down for some ticks: its colour in the lowest two bits, how long it lasts above them. It goes if the attack is broken off. */
      final FloorProp warn(String shape, Vec3 at, float yaw, float size, int colour, int ticks) {
         FloorProp prop = FloorProp.place((ServerLevel)this.level(), "f19/" + shape, at.x, at.y + 0.03, at.z, yaw, size, colour | ticks << 2).passing(ticks + 2);
         this.shown.add(prop);
         return prop;
      }

      private void unwarn() {
         this.shown.forEach(FloorProp::discard);
         this.shown.clear();
      }

      // ------------------------------------------------------------- blows

      final boolean ready(int act) {
         return this.gap <= 0 && this.cool[act - FIRST] <= 0;
      }

      /** Begins an attack, and it will not come again for this long. */
      final void begin(int act, int rest) {
         this.cool[act - FIRST] = this.rest(rest);
         this.unwarn();
         this.act(act);
      }

      protected int rest(int ticks) {
         return ticks;
      }

      @Override
      protected void parried(ServerPlayer player) {
         this.parried = true;
      }

      private void push(ServerPlayer player, double x, double z, double how) {
         player.knockback(this.ribbon(player) ? how * 0.3 : how, x, z);
      }

      final List<ServerPlayer> strike(double reach, float arc, float power, double push) {
         List<ServerPlayer> hit = new ArrayList<>();
         this.parried = false;
         for (ServerPlayer player : this.hunters(reach + 4.0)) {
            if (flat(this.getX(), this.getZ(), player) > reach + 0.3 || this.off(player) > arc / 2.0F || Math.abs(player.getY() - this.getY()) > 3.2) {
               continue;
            }
            if (player.hurt(this.damageSources().mobAttack(this), this.power(power))) {
               this.push(player, this.getX() - player.getX(), this.getZ() - player.getZ(), push);
               hit.add(player);
            }
         }
         return hit;
      }

      /** A straight blow, {@code wide} across. */
      final List<ServerPlayer> thrust(double reach, double wide, float power) {
         List<ServerPlayer> hit = new ArrayList<>();
         this.parried = false;
         double a = Math.toRadians(this.getYRot()), dx = -Math.sin(a), dz = Math.cos(a);
         for (ServerPlayer player : this.hunters(reach + 4.0)) {
            double x = player.getX() - this.getX(), z = player.getZ() - this.getZ(), along = x * dx + z * dz, off = Math.abs(x * dz - z * dx);
            if (along < 0.2 || along > reach + 0.3 || off > wide / 2 + 0.3 || Math.abs(player.getY() - this.getY()) > 3.2) {
               continue;
            }
            if (player.hurt(this.damageSources().mobAttack(this), this.power(power))) {
               this.push(player, -dx, -dz, 0.4);
               hit.add(player);
            }
         }
         return hit;
      }

      /** One tick of a rush along where it looks: it never leaves the floor. Whoever it passes is struck once. */
      final boolean glide(double step, double half, float power, Set<UUID> struck) {
         Vec3 to = this.ahead(step);
         boolean goes = this.free(to.x, to.z);
         if (goes) {
            this.setPos(to.x, this.getY(), to.z);
         }
         this.setDeltaMovement(0, Math.min(0, this.getDeltaMovement().y), 0);
         for (ServerPlayer player : this.hunters(half + 3.0)) {
            if (flat(this.getX(), this.getZ(), player) <= half + 0.5 && Math.abs(player.getY() - this.getY()) < 3.0 && struck.add(player.getUUID())) {
               this.parried = false;
               if (player.hurt(this.damageSources().mobAttack(this), this.power(power))) {
                  Vec3 back = this.ahead(-1.0).subtract(this.position());
                  this.push(player, back.x, back.z, 0.4);
               }
               if (this.parried) {
                  return false;
               }
            }
         }
         return goes;
      }

      final void turnTo(float speed) {
         ServerPlayer hunter = this.nearest();
         if (hunter != null) {
            this.face(hunter.getX(), hunter.getZ(), speed);
         }
      }

      /** Away from lamps they glide a fifth faster. */
      final double pace() {
         return this.lit() ? 1.0 : 1.2;
      }

      // ------------------------------------------------------------- weight

      /** The Shade only shrinks; the others drop. */
      protected boolean drops() {
         return true;
      }

      final int inLight() {
         return this.inLight;
      }

      @Override
      protected void always(ServerLevel level) {
         super.always(level);
         for (int i = 0; i < this.cool.length; i++) {
            this.cool[i]--;
         }
         this.heavy--;
         this.shown.removeIf(FloorProp::isRemoved);
         if (this.act() == REEL || this.act() == DROP) {
            this.unwarn();
         }
         if (this.stage == null) {
            return;
         }
         if (this.own == null) {
            this.own = this.foot = this.position();
         }
         Floor19Fight fight = this.fight();
         boolean lit = Floor19Map.lit(this.fx(), this.fz(), fight == null ? Floor19Map.DEAD : fight.out());
         this.inLight = lit ? this.inLight + 1 : 0;
         if (lit != this.lit()) {
            this.flag(LIT, lit);
         }
         if (lit && this.inLight < 30 && this.over && this.act() == REST && this.heavy <= 0 && this.drops()) {
            this.heavy = 240;
            this.over = false;
            this.act(DROP);
         } else if (!lit) {
            this.over = !this.asleep();
         } else if (this.inLight >= 30) {
            this.over = false;
         }
         this.edge(level);
         this.stranded(level);
      }

      /** Over an edge it falls slowly, and is back where it last stood, the worse for it. */
      private void edge(ServerLevel level) {
         double y = this.stage.y(this.getY());
         if (this.onGround() && Floor19Map.under(this.fx(), this.fz()) != Floor19Map.NONE && !Floor19Map.ribbon(this.fz())) {
            if (this.tickCount % 5 == 0) {
               this.foot = this.position();
            }
         } else if (!this.onGround() && y < -2.6) {
            this.setDeltaMovement(this.getDeltaMovement().multiply(0.9, 1, 0.9).with(net.minecraft.core.Direction.Axis.Y, Math.max(-0.22, this.getDeltaMovement().y)));
         }
         this.fallDistance = 0;
         if (y < -8.0) {
            this.come(level, this.foot);
            this.stage.hurt(this, 0.15F);
         }
      }

      private void stranded(ServerLevel level) {
         if (this.act() != REST) {
            this.stuck = 0;
            return;
         }
         if (this.tickCount % 10 != 0) {
            return;
         }
         ServerPlayer hunter = this.nearest();
         boolean still = Math.hypot(this.getX() - this.wasX, this.getZ() - this.wasZ) < 0.25;
         this.wasX = this.getX();
         this.wasZ = this.getZ();
         this.stuck = still && hunter != null && this.wants(hunter) ? this.stuck + 10 : 0;
         if (this.stuck >= 100) {
            this.stuck = 0;
            this.come(level, this.own);
         }
      }

      /** It means to go somewhere: standing still is being stuck. */
      protected boolean wants(ServerPlayer hunter) {
         return this.distanceTo(hunter) > 7.0;
      }

      /** Comes apart here and is whole again there. */
      protected final void come(ServerLevel level, Vec3 to) {
         level.sendParticles(ParticleTypes.REVERSE_PORTAL, this.getX(), this.getY() + 1.2, this.getZ(), 24, 0.4, 0.9, 0.4, 0.02);
         this.getNavigation().stop();
         this.setDeltaMovement(Vec3.ZERO);
         this.teleportTo(to.x, to.y, to.z);
         level.sendParticles(ParticleTypes.REVERSE_PORTAL, to.x, to.y + 1.2, to.z, 24, 0.4, 0.9, 0.4, 0.02);
         this.sound(SoundEvents.WOOL_FALL, 1.4F, 0.5F);
      }

      @Override
      protected void woken(ServerLevel level) {
         if (this.stage != null && this.group() != 0) {
            this.stage.wake(this.group());
         }
      }

      /** The act all share. */
      protected final boolean dropped(int act) {
         if (act != DROP) {
            return false;
         }
         if (this.age == 10) {
            this.sound(SoundEvents.PLAYER_BIG_FALL, 1.2F, 0.6F);
            ((ServerLevel)this.level()).sendParticles(ParticleTypes.WHITE_ASH, this.getX(), this.getY() + 0.2, this.getZ(), 16, 0.5, 0.05, 0.5, 0.01);
         }
         if (this.age >= 40) {
            this.done(12);
         }
         return true;
      }

      @Override
      public boolean hurt(DamageSource source, float amount) {
         if (!this.level().isClientSide && this.act() == DROP && this.age >= 10) {
            amount *= 1.5F;
         }
         return super.hurt(source, amount);
      }

      @Override
      public void die(DamageSource source) {
         this.unwarn();
         super.die(source);
         // the pieces do not fall
         this.setNoGravity(true);
         this.setDeltaMovement(Vec3.ZERO);
      }

      @Override
      public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
         return false;
      }

      @Override
      public boolean isPushable() {
         return !this.asleep() && this.act() != WAKE && super.isPushable();
      }

      @Override
      protected SoundEvent getHurtSound(DamageSource source) {
         return SoundEvents.WOOL_HIT;
      }

      @Override
      protected SoundEvent getDeathSound() {
         return null;
      }

      /** Where a hunter stands, on the floor, also while they jump; before itself if there is none. */
      final Vec3 aim(ServerPlayer hunter, double ahead) {
         if (hunter == null) {
            return this.ahead(ahead);
         }
         Vec3 at = this.floor(hunter.getX(), hunter.getZ());
         return at == null ? new Vec3(hunter.getX(), Math.min(hunter.getY(), this.getY()), hunter.getZ()) : at;
      }
   }

   // ================================================================ the Visitor

   public static final class Visitor extends Adrift {
      public static final int CANE = FIRST, ACROSS = FIRST + 1, FLOWERS = FIRST + 2;
      private final Set<UUID> struck = new HashSet<>();
      private Vec3 ring;

      public Visitor(EntityType<? extends Visitor> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "visitor";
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
      protected double senses() {
         return this.group() == 1 ? 8.0 : 0.0;
      }

      @Override
      protected void woken(ServerLevel level) {
         super.woken(level);
         this.sound(SoundEvents.WOODEN_DOOR_OPEN, 0.7F, 1.7F);
         this.sound(SoundEvents.FOX_SNIFF, 1.0F, 0.6F);
      }

      @Override
      protected void always(ServerLevel level) {
         super.always(level);
         if (this.act() == REST && this.tickCount % 14 == 0 && this.lit() && this.getDeltaMovement().horizontalDistanceSqr() > 0.001) {
            this.sound(SoundEvents.STONE_BUTTON_CLICK_ON, 0.5F, 1.3F);
         }
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         this.stalk(hunter, 2.2, this.pace());
         if (distance < 2.8 && this.ready(CANE)) {
            this.begin(CANE, 45);
         } else if (!this.lit() && distance > 4.0 && distance < 7.0 && this.ready(ACROSS) && Math.abs(hunter.getY() - this.getY()) < 2.5 && this.free(hunter.getX(), hunter.getZ())) {
            this.begin(ACROSS, 130);
         } else if (distance > 2.0 && distance < 8.0 && this.ready(FLOWERS) && this.floor(hunter.getX(), hunter.getZ()) != null) {
            this.begin(FLOWERS, 160);
         }
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         if (this.dropped(act)) {
            return;
         }
         switch (act) {
            case CANE -> {
               if (this.age == 1) {
                  this.turnTo(90.0F);
                  this.warn("arc", this.position(), this.getYRot(), 2.8F, Floor19Shapes.AMBER_LINE, 14);
                  this.sound(SoundEvents.ARMOR_EQUIP_LEATHER.value(), 1.4F, 0.8F);
               }
               if (this.age < 9) {
                  this.turnTo(10.0F);
               }
               if (this.age == 15) {
                  this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.0F, 1.3F);
                  this.strike(2.8, 110.0F, 1.0F, 0.4);
               }
               if (this.age >= 28) {
                  this.done(14);
               }
            }
            case ACROSS -> {
               if (this.age == 1) {
                  this.turnTo(180.0F);
                  this.struck.clear();
                  this.warn("beam", this.position(), this.getYRot(), 6.0F, Floor19Shapes.AMBER_LINE, 20);
                  this.sound(SoundEvents.PHANTOM_FLAP, 1.0F, 0.7F);
               }
               if (this.age == 21) {
                  this.sound(SoundEvents.ENDER_DRAGON_FLAP, 0.7F, 1.4F);
               }
               if (this.age > 20 && this.age <= 26 && !this.glide(1.0, 0.7, 1.3F, this.struck) && this.age < 26) {
                  this.done(30);
                  return;
               }
               if (this.age >= 38) {
                  this.done(16);
               }
            }
            case FLOWERS -> {
               if (this.age == 1) {
                  this.ring = this.aim(this.nearest(), 4.0);
                  this.warn("ring", this.ring, 0, 1.0F, Floor19Shapes.WHITE_LINE, 24);
                  this.warn("petals", this.ring, 0, 1.0F, 0, 34);
                  this.sound(SoundEvents.AZALEA_LEAVES_BREAK, 1.3F, 1.2F);
               }
               if (this.age < 20) {
                  this.turnTo(8.0F);
               }
               if (this.age == 25) {
                  level.playSound(null, this.ring.x, this.ring.y, this.ring.z, SoundEvents.CHERRY_LEAVES_FALL, this.getSoundSource(), 2.0F, 0.7F);
                  level.sendParticles(ParticleTypes.WHITE_ASH, this.ring.x, this.ring.y + 0.4, this.ring.z, 30, 0.5, 0.3, 0.5, 0.02);
                  for (ServerPlayer player : this.hunters(40.0)) {
                     if (flat(this.ring.x, this.ring.z, player) <= 1.3 && Math.abs(player.getY() - this.ring.y) < 2.4 && this.burnt(player, 0.8F)) {
                        player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 1));
                     }
                  }
               }
               if (this.age >= 36) {
                  this.done(20);
               }
            }
            default -> this.done(10);
         }
      }

      @Override
      public void die(DamageSource source) {
         super.die(source);
         this.sound(SoundEvents.WOOL_FALL, 1.2F, 0.6F);
         if (this.stage != null) {
            // it sets them down and straightens them; they stay
            Vec3 at = this.ahead(0.7), foot = this.floor(at.x, at.z);
            if (foot != null) {
               float yaw = this.getYRot();
               FloorStage stage = this.stage;
               stage.after(18, () -> stage.prop("bunch", stage.x(foot.x), stage.y(foot.y), stage.z(foot.z), yaw, 0));
            }
         }
      }
   }

   // ================================================================ the Feeder

   public static final class Feeder extends Adrift {
      public static final int DROPS = FIRST, NEEDLE = FIRST + 1;
      /** Flags from here on: a bottle that is broken. */
      public static final int BROKEN = 1;
      private static final double TETHER = 12;
      private final Vec3[] at = new Vec3[4];
      private int falling;

      public Feeder(EntityType<? extends Feeder> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "feeder";
      }

      @Override
      protected int dying() {
         return 46;
      }

      @Override
      protected void woken(ServerLevel level) {
         super.woken(level);
         this.sound(SoundEvents.GLASS_HIT, 1.6F, 0.7F);
         this.sound(SoundEvents.CHAIN_STEP, 1.2F, 1.4F);
      }

      int whole() {
         int n = 0;
         for (int i = 0; i < 4; i++) {
            n += this.flag(BROKEN + i) ? 0 : 1;
         }
         return n;
      }

      @Override
      protected boolean wants(ServerPlayer hunter) {
         return false;
      }

      @Override
      protected void always(ServerLevel level) {
         super.always(level);
         if (this.act() == REST && this.tickCount % 9 == 0 && this.getDeltaMovement().horizontalDistanceSqr() > 0.0006) {
            this.sound(SoundEvents.ITEM_FRAME_ROTATE_ITEM, 0.6F, 1.6F);
         }
      }

      private boolean within(double x, double z) {
         return this.own != null && Math.hypot(x - this.own.x, z - this.own.z) <= TETHER && this.floor(x, z) != null;
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         this.face(hunter.getX(), hunter.getZ(), 9.0F);
         if (this.tickCount % 8 == 0 || this.getNavigation().isDone()) {
            double x = hunter.getX() - this.getX(), z = hunter.getZ() - this.getZ(), l = Math.max(0.1, Math.hypot(x, z));
            if (distance < 8.0) {
               // straight back, or past one side if there is nothing behind it
               for (float turn : new float[] {180, 140, -140, 100, -100}) {
                  double c = Math.cos(Math.toRadians(turn)), s = Math.sin(Math.toRadians(turn)), tx = this.getX() + (x * c - z * s) / l * 3, tz = this.getZ() + (x * s + z * c) / l * 3;
                  if (this.within(tx, tz) && this.free(tx, tz)) {
                     this.getNavigation().moveTo(tx, this.getY(), tz, this.pace());
                     break;
                  }
               }
            } else if (distance > 12.0) {
               double tx = this.getX() + x / l * 3, tz = this.getZ() + z / l * 3;
               if (this.within(tx, tz)) {
                  this.getNavigation().moveTo(tx, this.getY(), tz, this.pace());
               } else {
                  this.getNavigation().stop();
               }
            } else {
               this.getNavigation().stop();
            }
         }
         if (distance > 1.5 && distance < 5.0 && this.ready(NEEDLE)) {
            this.begin(NEEDLE, 50);
         } else if (distance < 20.0 && distance > 3.0 && this.ready(DROPS) && this.whole() > 0 && this.floor(hunter.getX(), hunter.getZ()) != null) {
            this.begin(DROPS, 110);
         }
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         if (this.dropped(act)) {
            return;
         }
         switch (act) {
            case DROPS -> this.drops(level);
            case NEEDLE -> {
               if (this.age == 1) {
                  this.turnTo(180.0F);
                  this.warn("line", this.position(), this.getYRot(), 5.0F, Floor19Shapes.AMBER_LINE, 16);
                  this.sound(SoundEvents.CHAIN_PLACE, 1.0F, 1.7F);
               }
               if (this.age == 17) {
                  this.sound(SoundEvents.TRIDENT_THROW.value(), 0.9F, 1.6F);
                  this.parried = false;
                  // too near and it goes over their shoulder
                  boolean close = this.hunters(1.9).stream().anyMatch(p -> flat(this.getX(), this.getZ(), p) < 1.5);
                  if (!close) {
                     this.thrust(5.0, 0.8, 0.9F);
                  }
                  if (this.parried) {
                     this.smash(level);
                  }
               }
               if (this.age >= 30) {
                  this.done(18);
               }
            }
            default -> this.done(10);
         }
      }

      /** A parry goes up the tube and one bottle bursts. */
      private void smash(ServerLevel level) {
         for (int i = 0; i < 4; i++) {
            if (!this.flag(BROKEN + i)) {
               this.flag(BROKEN + i, true);
               this.sound(SoundEvents.GLASS_BREAK, 1.6F, 0.9F);
               Fx.shards(level, this.getX(), this.getY() + 2.4, this.getZ(), 20, 0.5, 0.3, 0xA66BF2);
               return;
            }
         }
      }

      private void drops(ServerLevel level) {
         if (this.age == 1) {
            this.falling = this.whole();
            Vec3 first = this.aim(this.nearest(), 6.0);
            for (int i = 0; i < 4; i++) {
               double a = this.random.nextDouble() * 0.8 + i * 2.1;
               this.at[i] = i == 0 ? first : new Vec3(first.x + Math.cos(a) * 1.75, first.y, first.z + Math.sin(a) * 1.75);
            }
         }
         this.turnTo(5.0F);
         for (int i = 0; i < this.falling; i++) {
            Vec3 to = this.at[i];
            int from = 1 + i * 6;
            if (this.age == from) {
               this.sound(SoundEvents.NOTE_BLOCK_HAT.value(), 1.0F, 1.2F + i * 0.2F);
               this.sound(SoundEvents.AMETHYST_BLOCK_CHIME, 1.4F, 1.0F + i * 0.15F);
               this.warn("ring", to, 0, 0.8F, Floor19Shapes.WHITE_LINE, 26);
               this.warn("drop", to, 0, 1.0F, 0, 40);
            }
            if (this.age == from + 26) {
               level.playSound(null, to.x, to.y, to.z, SoundEvents.POINTED_DRIPSTONE_DRIP_WATER, this.getSoundSource(), 2.0F, 0.6F);
               level.playSound(null, to.x, to.y, to.z, SoundEvents.GENERIC_SPLASH, this.getSoundSource(), 0.6F, 1.5F);
               for (ServerPlayer player : this.hunters(40.0)) {
                  if (flat(to.x, to.z, player) <= 1.05 && player.getY() - to.y < 2.4 && player.getY() - to.y > -2) {
                     player.invulnerableTime = Math.min(player.invulnerableTime, 10);
                     this.burnt(player, 1.2F);
                  }
               }
               if (this.fight() != null) {
                  this.fight().wet(to);
               }
            }
         }
         if (this.age >= 1 + this.falling * 6 + 32) {
            this.done(30);
         }
      }

      @Override
      public void die(DamageSource source) {
         super.die(source);
         this.sound(SoundEvents.BOTTLE_EMPTY, 1.8F, 0.6F);
         if (this.stage != null) {
            FloorStage stage = this.stage;
            Vec3 at = this.position();
            stage.after(38, () -> stage.sound(SoundEvents.LANTERN_FALL, stage.x(at.x), stage.y(at.y), stage.z(at.z), 1.6F, 0.6F));
         }
      }

      @Override
      protected SoundEvent getHurtSound(DamageSource source) {
         return SoundEvents.GLASS_HIT;
      }
   }

   // ================================================================ the Bearer

   public static final class Bearer extends Adrift {
      public static final int SET = FIRST, STRAP = FIRST + 1, TAKE = FIRST + 2;
      private float looked;
      private boolean looks;

      public Bearer(EntityType<? extends Bearer> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "bearer";
      }

      @Override
      protected int waking() {
         return 28;
      }

      @Override
      protected int dying() {
         return 66;
      }

      @Override
      protected void woken(ServerLevel level) {
         super.woken(level);
         this.sound(SoundEvents.RAVAGER_AMBIENT, 0.9F, 0.5F);
         this.sound(SoundEvents.ARMOR_EQUIP_LEATHER.value(), 1.8F, 0.5F);
      }

      @Override
      protected void always(ServerLevel level) {
         super.always(level);
         // he turns slowly, whatever his feet want
         if (this.looks && this.act() != SLEEP) {
            float yaw = Mth.approachDegrees(this.looked, this.getYRot(), 5.0F);
            this.setYRot(yaw);
            this.yBodyRot = yaw;
            this.setYHeadRot(yaw);
         }
         this.looks = true;
         this.looked = this.getYRot();
         if (!this.asleep() && this.isAlive() && this.tickCount % 70 == 0) {
            this.sound(SoundEvents.PLAYER_BREATH, 1.4F, 0.5F);
         }
         if (this.act() == REST && this.tickCount % 20 == 0 && this.getDeltaMovement().horizontalDistanceSqr() > 0.0006) {
            this.sound(SoundEvents.CHAIN_STEP, 0.8F, 0.6F);
         }
      }

      @Override
      public boolean hurt(DamageSource source, float amount) {
         if (!this.level().isClientSide && source.getEntity() instanceof ServerPlayer hunter && this.off(hunter) > 115.0F) {
            amount *= 1.5F;
            this.sound(SoundEvents.CHAIN_HIT, 1.0F, 0.7F);
         }
         return super.hurt(source, amount);
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         this.stalk(hunter, 2.4, this.pace());
         boolean before = this.off(hunter) < 40.0F;
         if (distance < 2.5 && before && this.ready(TAKE) && !this.ribbon(hunter) && !Floor19Map.ribbon(this.fz())) {
            this.begin(TAKE, 180);
         } else if (distance < 3.2 && this.ready(SET)) {
            this.begin(SET, 90);
         } else if (distance < 5.0 && this.off(hunter) < 80.0F && this.ready(STRAP)) {
            this.begin(STRAP, 60);
         }
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         if (this.dropped(act)) {
            return;
         }
         switch (act) {
            case SET -> {
               if (this.age == 1) {
                  this.warn("ring", this.position(), 0, 3.0F, Floor19Shapes.WHITE_LINE, 24);
                  this.sound(SoundEvents.ARMOR_EQUIP_LEATHER.value(), 2.0F, 0.5F);
               }
               if (this.age == 10) {
                  this.sound(SoundEvents.CROSSBOW_LOADING_MIDDLE.value(), 1.4F, 0.5F);
               }
               if (this.age == 25) {
                  this.sound(SoundEvents.ANVIL_LAND, 1.0F, 0.5F);
                  this.sound(SoundEvents.GENERIC_EXPLODE.value(), 0.6F, 0.8F);
                  level.sendParticles(ParticleTypes.POOF, this.getX(), this.getY() + 0.2, this.getZ(), 30, 1.4, 0.1, 1.4, 0.04);
                  Fx.ring(level, this.getX(), this.getY() + 0.2, this.getZ(), 0xFFFFFF);
                  for (ServerPlayer player : this.hunters(8.0)) {
                     // it runs through the floor: whoever is in the air is not there
                     if (flat(this.getX(), this.getZ(), player) <= 3.3 && player.getY() - this.getY() < 0.8 && player.getY() - this.getY() > -1.5) {
                        this.burnt(player, 2.0F);
                     }
                  }
               }
               if (this.age >= 44) {
                  this.done(16);
               }
            }
            case STRAP -> {
               if (this.age == 1) {
                  this.warn("arc", this.position(), this.getYRot(), 5.0F, Floor19Shapes.AMBER_LINE, 20);
               }
               if (this.age % 5 == 1 && this.age < 20) {
                  this.sound(SoundEvents.PLAYER_ATTACK_WEAK, 1.6F, 0.5F + this.age * 0.05F);
               }
               if (this.age == 21) {
                  this.sound(SoundEvents.LEASH_KNOT_BREAK, 2.0F, 0.6F);
                  this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.6F, 0.6F);
                  this.strike(5.0, 180.0F, 1.6F, 0.4);
               }
               if (this.age >= 36) {
                  this.done(16);
               }
            }
            case TAKE -> {
               if (this.age == 1) {
                  this.warn("ring", this.ahead(1.3), 0, 1.25F, Floor19Shapes.AMBER_LINE, 22);
                  this.sound(SoundEvents.PLAYER_BREATH, 2.0F, 0.6F);
               }
               if (this.age == 23) {
                  this.sound(SoundEvents.ARMOR_EQUIP_LEATHER.value(), 2.0F, 0.8F);
                  for (ServerPlayer player : this.strike(2.5, 100.0F, 1.2F, 0.0)) {
                     if (!this.ribbon(player)) {
                        this.carry(player);
                     }
                  }
               }
               if (this.age >= 44) {
                  this.done(20);
               }
            }
            default -> this.done(10);
         }
      }

      /** Eight blocks north and back towards the runner: where everybody is taken. The runner is whole, so there is always ground. */
      private void carry(ServerPlayer player) {
         double x = this.stage == null ? 0 : -this.stage.x(player.getX());
         player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 30, 0, true, false, false));
         player.setDeltaMovement(Mth.clamp(x * 0.09, -0.8, 0.8), 0.52, -0.72);
         player.hurtMarked = true;
         player.fallDistance = 0;
      }

      @Override
      protected SoundEvent getHurtSound(DamageSource source) {
         return SoundEvents.ARMOR_EQUIP_LEATHER.value();
      }

      @Override
      public void die(DamageSource source) {
         super.die(source);
         this.sound(SoundEvents.RAVAGER_STUNNED, 0.9F, 0.5F);
      }
   }

   // ================================================================ the Shade

   public static final class Shade extends Adrift {
      public static final int CLEAVE = FIRST, SWEEP = FIRST + 1, LUNGE = FIRST + 2, LAID = FIRST + 3, RISE = FIRST + 4, OUT = FIRST + 5, LEAVE = FIRST + 6;
      private static final double[][] DARK = {{-13, -60}, {13, -60}, {-13, -72}, {13, -72}, {-13, -86}, {13, -86}};
      private final Set<UUID> struck = new HashSet<>();
      private boolean asked;
      private double[] goal;
      private double slid;

      public Shade(EntityType<? extends Shade> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "shade";
      }

      @Override
      protected int waking() {
         return 30;
      }

      @Override
      protected int dying() {
         return 22;
      }

      @Override
      protected boolean drops() {
         return false;
      }

      @Override
      protected int rest(int ticks) {
         return this.stage != null && this.stage.hunters().size() > 2 ? ticks * 2 / 3 : ticks;
      }

      private boolean down() {
         return this.act() == LAID || this.act() == LEAVE;
      }

      @Override
      public boolean hurt(DamageSource source, float amount) {
         if (!this.level().isClientSide) {
            amount *= this.down() ? 2.0F : this.lit() ? 1.4F : 1.0F;
         }
         return super.hurt(source, amount);
      }

      private double reach(double light, double dark) {
         return this.lit() ? light : dark;
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         if (!this.asked && this.getHealth() < this.getMaxHealth() * 0.5F && this.fight() != null) {
            this.asked = true;
            this.begin(OUT, 10000);
            return;
         }
         if (this.inLight() > 100 && this.gap <= 0) {
            this.leave();
            return;
         }
         this.stalk(hunter, 2.6, 1.0);
         if (distance < this.reach(3.4, 5.0) && this.ready(SWEEP)) {
            this.begin(SWEEP, 60);
         } else if (distance < this.reach(4.0, 6.0) && this.ready(CLEAVE)) {
            this.begin(CLEAVE, 70);
         } else if (distance > 3.5 && distance < this.reach(7.0, 9.0) && this.ready(LUNGE) && this.free(hunter.getX(), hunter.getZ())) {
            this.begin(LUNGE, 110);
         } else if (distance > 5.0 && distance < 14.0 && this.ready(LAID)) {
            this.slid = 0;
            this.begin(LAID, 160);
         }
      }

      /** To the nearest dark place of the last floor. */
      private void leave() {
         this.goal = null;
         int out = this.fight() == null ? Floor19Map.DEAD : this.fight().out();
         for (double[] d : DARK) {
            if (!Floor19Map.lit(d[0], d[1], out) && (this.goal == null || Math.hypot(d[0] - this.fx(), d[1] - this.fz()) < Math.hypot(this.goal[0] - this.fx(), this.goal[1] - this.fz()))) {
               this.goal = d;
            }
         }
         if (this.goal != null) {
            this.begin(LEAVE, 100);
         }
      }

      /** One step of a shadow over the floor; false at an edge or against something. */
      private boolean slide(double x, double z) {
         double dx = x - this.getX(), dz = z - this.getZ(), l = Math.hypot(dx, dz);
         if (l < 0.5) {
            return false;
         }
         double nx = this.getX() + dx / l * 0.5, nz = this.getZ() + dz / l * 0.5;
         this.face(x, z, 30.0F);
         this.setDeltaMovement(0, Math.min(0, this.getDeltaMovement().y), 0);
         if (!this.free(nx, nz)) {
            return false;
         }
         this.setPos(nx, this.getY(), nz);
         this.slid += 0.5;
         return true;
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         if (this.dropped(act)) {
            return;
         }
         switch (act) {
            case CLEAVE -> {
               if (this.age == 1) {
                  this.turnTo(90.0F);
                  this.warn("beam", this.position(), this.getYRot(), (float)this.reach(4, 6), Floor19Shapes.AMBER_LINE, 26);
                  this.sound(SoundEvents.WOOL_BREAK, 1.6F, 0.5F);
               }
               if (this.age == 27) {
                  double reach = this.reach(4, 6);
                  this.sound(SoundEvents.PLAYER_ATTACK_STRONG, 1.8F, 0.5F);
                  this.sound(SoundEvents.TRIDENT_HIT_GROUND, 1.4F, 0.6F);
                  this.thrust(reach, reach * 0.27, 2.2F);
               }
               if (this.age >= 46) {
                  this.done(14);
               }
            }
            case SWEEP -> {
               if (this.age == 1) {
                  this.turnTo(90.0F);
                  this.warn("arc", this.position(), this.getYRot(), (float)this.reach(3.4, 5), Floor19Shapes.AMBER_LINE, 22);
                  this.sound(SoundEvents.WOOL_BREAK, 1.6F, 0.7F);
               }
               if (this.age == 23) {
                  this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.8F, 0.5F);
                  this.strike(this.reach(3.4, 5), 180.0F, 1.6F, 0.6);
               }
               if (this.age >= 38) {
                  this.done(14);
               }
            }
            case LUNGE -> {
               if (this.age == 1) {
                  this.turnTo(90.0F);
                  this.struck.clear();
                  this.slid = this.reach(7, 9);
                  this.warn("line", this.position(), this.getYRot(), (float)this.slid, Floor19Shapes.AMBER_LINE, 22);
                  this.sound(SoundEvents.WOOL_BREAK, 1.6F, 0.9F);
               }
               if (this.age == 23) {
                  this.sound(SoundEvents.TRIDENT_RIPTIDE_1.value(), 0.9F, 0.7F);
               }
               if (this.age > 22 && this.age <= 28) {
                  // the point goes before him, so his feet stop short of the line's end
                  if (!this.glide((this.slid - 1.6) / 6, 0.9, 1.8F, this.struck) && this.parried) {
                     this.done(34);
                     return;
                  }
               }
               if (this.age >= 44) {
                  this.done(16);
               }
            }
            case LAID -> {
               if (this.age == 1) {
                  this.sound(SoundEvents.WOOL_FALL, 0.6F, 0.5F);
               }
               if (this.age <= 8) {
                  return;
               }
               ServerPlayer hunter = this.nearest();
               if (hunter == null || this.slid >= 14.0 || !this.slide(hunter.getX(), hunter.getZ())) {
                  this.act(RISE);
               }
            }
            case RISE -> {
               if (this.age == 1) {
                  this.warn("ring", this.position(), 0, 2.4F, Floor19Shapes.WHITE_LINE, 20);
                  this.sound(SoundEvents.WOOL_BREAK, 1.2F, 0.5F);
               }
               if (this.age == 21) {
                  this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.8F, 0.4F);
                  for (ServerPlayer player : this.hunters(8.0)) {
                     if (flat(this.getX(), this.getZ(), player) <= 2.7 && Math.abs(player.getY() - this.getY()) < 3.0) {
                        this.burnt(player, 1.4F);
                     }
                  }
               }
               if (this.age >= 34) {
                  this.done(16);
               }
            }
            case OUT -> {
               if (this.age == 1) {
                  this.sound(SoundEvents.WOOL_BREAK, 1.4F, 0.4F);
               }
               if (this.stage != null) {
                  Vec3 lamp = this.stage.world(0, 0, -64);
                  this.face(lamp.x, lamp.z, 8.0F);
               }
               if (this.age == 40 && this.fight() != null) {
                  this.fight().douse(Floor19Map.SHADE_LAMP, 2.0F);
               }
               if (this.age >= 54) {
                  this.done(20);
               }
            }
            case LEAVE -> {
               if (this.age <= 8) {
                  return;
               }
               Vec3 to = this.goal == null || this.stage == null ? this.position() : this.stage.world(this.goal[0], 0, this.goal[1]);
               if (this.age > 60 || !this.slide(to.x, to.z)) {
                  // away from everyone, he stands up without a blow
                  this.act(WAKE);
               }
            }
            default -> this.done(10);
         }
      }

      @Override
      protected boolean canReel() {
         return super.canReel() && this.act() != LEAVE && this.act() != LAID && this.act() != RISE;
      }

      @Override
      public void die(DamageSource source) {
         super.die(source);
         if (this.fight() != null) {
            this.fight().goes(this.fx(), this.fz());
         }
      }

      @Override
      public boolean isPushable() {
         return !this.down() && super.isPushable();
      }
   }
}
