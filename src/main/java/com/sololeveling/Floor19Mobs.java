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
      private final int[] cool = new int[12];
      private final List<FloorProp> shown = new ArrayList<>();
      private int heavy, stuck, inLight;
      private double wasX, wasZ;
      private boolean over;
      /** Its own place, and the last on which it stood safely. */
      protected Vec3 own, foot;
      /** Somebody turned the last blow aside. */
      protected boolean parried;
      private int side = 1;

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

      /** Something it draws that goes with it when the attack is broken off. */
      final FloorProp show(String shape, Vec3 at, float yaw, int state, int ticks) {
         FloorProp prop = FloorProp.place((ServerLevel)this.level(), "f19/" + shape, at.x, at.y, at.z, yaw, 1.0F, state).passing(ticks);
         this.shown.add(prop);
         return prop;
      }

      final void unwarn() {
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

      /** It may come again, whether or not it has caught its breath: for what follows straight on another. */
      final boolean rested(int act) {
         return this.cool[act - FIRST] <= 0;
      }

      protected int rest(int ticks) {
         return ticks;
      }

      @Override
      protected void parried(ServerPlayer player) {
         this.parried = true;
      }

      /**
       * Throws a hunter back from a point, a share of this creature's usual distance: hardly at all on a ribbon, and no farther
       * than there is ground. Away from lamps one falls slowly and flies half as far again.
       */
      final void push(ServerPlayer player, double fromX, double fromZ, double share) {
         if (share <= 0) {
            return;
         }
         double blocks = Fight.blocks(this) * share, x = player.getX() - fromX, z = player.getZ() - fromZ, l = Math.hypot(x, z);
         if (this.ribbon(player)) {
            blocks *= 0.3;
         } else if (l > 0.05) {
            double far = player.hasEffect(MobEffects.SLOW_FALLING) ? 1.6 : 1.0;
            while (blocks > 1.0 && this.floor(player.getX() + x / l * blocks * far, player.getZ() + z / l * blocks * far) == null) {
               blocks -= 0.5;
            }
         }
         Fight.throwBack(player, fromX, fromZ, blocks, 0.35);
      }

      /**
       * Something lands: the full blow in the inner half, three fifths to the edge, a quarter in the splash ({@link Fight#burst}), but
       * nobody is thrown over an edge. What runs through the floor ({@code low}) misses whoever is in the air. Returns who stood inside.
       */
      final List<ServerPlayer> burst(Vec3 at, double radius, float power, boolean low) {
         List<ServerPlayer> hit = new ArrayList<>();
         for (ServerPlayer player : this.hunters(60.0)) {
            double d = flat(at.x, at.z, player), up = player.getY() - at.y;
            if (d > radius + Fight.SPLASH || up < -1.5 || up > (low ? 0.8 : 3.2)) {
               continue;
            }
            float share = d <= radius * 0.5 ? 1.0F : d <= radius + 0.3 ? Fight.EDGE_SHARE : Fight.SPLASH_SHARE;
            if (this.burnt(player, power * share)) {
               this.push(player, at.x, at.z, share == 1.0F ? 1.0 : share == Fight.EDGE_SHARE ? 0.7 : 0.35);
               if (share != Fight.SPLASH_SHARE) {
                  hit.add(player);
               }
            }
         }
         return hit;
      }

      /** {@code push}: how far it throws, as a share of the usual. */
      final List<ServerPlayer> strike(double reach, float arc, float power, double push) {
         List<ServerPlayer> hit = new ArrayList<>();
         this.parried = false;
         for (ServerPlayer player : this.hunters(reach + 4.0)) {
            if (flat(this.getX(), this.getZ(), player) > reach + 0.3 || this.off(player) > arc / 2.0F || Math.abs(player.getY() - this.getY()) > 3.2) {
               continue;
            }
            if (Fight.hurt(player, this.damageSources().mobAttack(this), this.power(power))) {
               this.push(player, this.getX(), this.getZ(), push);
               hit.add(player);
            }
         }
         return hit;
      }

      /** A straight blow, {@code wide} across. */
      final List<ServerPlayer> thrust(double reach, double wide, float power, double push) {
         List<ServerPlayer> hit = new ArrayList<>();
         this.parried = false;
         double a = Math.toRadians(this.getYRot()), dx = -Math.sin(a), dz = Math.cos(a);
         for (ServerPlayer player : this.hunters(reach + 4.0)) {
            double x = player.getX() - this.getX(), z = player.getZ() - this.getZ(), along = x * dx + z * dz, off = Math.abs(x * dz - z * dx);
            if (along < 0.2 || along > reach + 0.3 || off > wide / 2 + 0.3 || Math.abs(player.getY() - this.getY()) > 3.2) {
               continue;
            }
            if (Fight.hurt(player, this.damageSources().mobAttack(this), this.power(power))) {
               this.push(player, player.getX() - dx, player.getZ() - dz, push);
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
         this.parried = false;
         this.brush(half, power, struck, 1.0);
         return goes && !this.parried;
      }

      /** Strikes whoever it touches as it rushes by, each once. It stops at the first who parries. Returns whom it hurt. */
      final List<ServerPlayer> brush(double half, float power, Set<UUID> struck, double push) {
         List<ServerPlayer> hit = new ArrayList<>();
         for (ServerPlayer player : this.hunters(half + 3.0)) {
            if (flat(this.getX(), this.getZ(), player) <= half + 0.5 && Math.abs(player.getY() - this.getY()) < 3.0 && struck.add(player.getUUID())) {
               if (Fight.hurt(player, this.damageSources().mobAttack(this), this.power(power))) {
                  Vec3 back = this.ahead(-1.0);
                  this.push(player, back.x, back.z, push);
                  hit.add(player);
               }
               if (this.parried) {
                  break;
               }
            }
         }
         return hit;
      }

      // ------------------------------------------------------------- walking otherwise than straight on

      /** Whether it lets itself stand here. */
      protected boolean may(double x, double z) {
         return true;
      }

      /** One tick of a step this way without turning round: only over whole ground, never on a ribbon. */
      final boolean drift(double dx, double dz, double step) {
         double l = Math.hypot(dx, dz);
         if (l < 0.01 || this.stage == null) {
            return false;
         }
         double nx = this.getX() + dx / l * (step + 0.8), nz = this.getZ() + dz / l * (step + 0.8);
         if (!this.free(nx, nz) || Floor19Map.ribbon(this.stage.z(nz)) || !this.may(nx, nz)) {
            return false;
         }
         this.getNavigation().stop();
         if (this.hurtTime < 5) {
            // a blow that pushes it is felt first
            this.setDeltaMovement(dx / l * step, this.getDeltaMovement().y, dz / l * step);
         }
         return true;
      }

      /** Circles a hunter between these two distances and keeps its face to them; the other way round if something is in the way. */
      final boolean orbit(ServerPlayer hunter, double near, double far, double step) {
         double x = this.getX() - hunter.getX(), z = this.getZ() - hunter.getZ(), l = Math.hypot(x, z);
         if (l < 0.1 || l > far + 5.0 || Math.abs(hunter.getY() - this.getY()) > 2.5) {
            return false;
         }
         if (this.tickCount % 50 == 0 && this.random.nextInt(3) == 0) {
            this.side = -this.side;
         }
         x /= l;
         z /= l;
         double in = l < near ? 1.2 : l > far ? -1.2 : 0.0;
         boolean goes = this.drift(-z * this.side + x * in, x * this.side + z * in, step);
         if (!goes) {
            this.side = -this.side;
            goes = this.drift(-z * this.side + x * in, x * this.side + z * in, step) || in != 0.0 && this.drift(x * in, z * in, step);
         }
         if (goes) {
            this.face(hunter.getX(), hunter.getZ(), 14.0F);
         }
         return goes;
      }

      /** Another of its group is at this hunter's throat already: it waits its turn. */
      final boolean taken(ServerPlayer hunter) {
         if (this.stage == null || this.group() == 0) {
            return false;
         }
         for (FloorMob other : this.stage.group(this.group())) {
            if (other != this && other.isAlive() && other instanceof Visitor visitor && visitor.presses() && visitor.nearest() == hunter) {
               return true;
            }
         }
         return false;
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
         if (this.act() == REEL || this.act() == DROP || this.act() == REST) {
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
      public static final int CANE = FIRST, ACROSS = FIRST + 1, FLOWERS = FIRST + 2, THRUST = FIRST + 3, YIELD = FIRST + 4;
      private final Set<UUID> struck = new HashSet<>();
      private static final float FLOWERS_WIDE = (float)WIDER;
      private Vec3 ring;

      /** It is busy with somebody at arm's length. */
      boolean presses() {
         int act = this.act();
         return act == CANE || act == THRUST || act == ACROSS || act == YIELD;
      }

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
         boolean waits = this.taken(hunter), even = Math.abs(hunter.getY() - this.getY()) < 2.5;
         if (waits || this.gap > 0) {
            // round them, just out of reach, until it is its turn
            if (!this.orbit(hunter, waits ? 4.2 : 3.2, waits ? 6.5 : 4.6, 0.13 * this.pace())) {
               this.stalk(hunter, waits ? 4.5 : 3.0, this.pace());
            }
         } else {
            this.stalk(hunter, 2.2, this.pace());
         }
         if (!waits && distance < 2.8 && this.hurtTime > 0 && this.ready(YIELD)) {
            this.begin(YIELD, 120);
         } else if (!waits && distance > 1.6 && distance < 4.0 && even && this.ready(THRUST)) {
            this.begin(THRUST, 130);
         } else if (!waits && distance < 2.8 && this.ready(CANE)) {
            this.begin(CANE, 45);
         } else if (!waits && !this.lit() && distance > 4.0 && distance < 7.0 && this.ready(ACROSS) && even && this.free(hunter.getX(), hunter.getZ())) {
            this.begin(ACROSS, 130);
         } else if (distance > (waits ? 2.0 : 4.0) && distance < 9.0 && this.ready(FLOWERS) && this.floor(hunter.getX(), hunter.getZ()) != null) {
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
                  this.strike(2.8, 110.0F, 1.0F, 1.0);
               }
               if (this.age >= 28) {
                  if (!this.parried && this.rested(YIELD)) {
                     this.begin(YIELD, 120);
                  } else {
                     this.done(14);
                  }
               }
            }
            case THRUST -> {
               // the arm lies: it starts, stops, and comes when one has stopped waiting. The line on the floor does not lie
               if (this.age == 1) {
                  this.sound(SoundEvents.ARMOR_EQUIP_LEATHER.value(), 1.2F, 1.1F);
               }
               if (this.age < 9) {
                  this.turnTo(14.0F);
               }
               if (this.age == 9) {
                  this.warn("line", this.position(), this.getYRot(), 4.4F, Floor19Shapes.AMBER_LINE, 22);
                  this.sound(SoundEvents.STONE_BUTTON_CLICK_ON, 1.2F, 0.8F);
               }
               if (this.age == 16) {
                  this.sound(SoundEvents.PLAYER_ATTACK_WEAK, 1.2F, 1.5F);
               }
               if (this.age == 31) {
                  this.sound(SoundEvents.TRIDENT_THROW.value(), 1.0F, 1.3F);
                  for (ServerPlayer player : this.thrust(4.4, 0.8, 1.1F, 0.7)) {
                     Wounds.add(player, Wounds.Kind.BLEED, this, 1);
                  }
               }
               if (this.age >= 46) {
                  this.done(18);
               }
            }
            case YIELD -> {
               ServerPlayer hunter = this.nearest();
               if (this.age == 1) {
                  this.sound(SoundEvents.PHANTOM_FLAP, 0.7F, 1.2F);
               }
               if (hunter == null) {
                  this.done(10);
                  return;
               }
               this.face(hunter.getX(), hunter.getZ(), 20.0F);
               double distance = flat(this.getX(), this.getZ(), hunter);
               if (this.age <= 13 && distance < 5.6) {
                  this.drift(this.getX() - hunter.getX(), this.getZ() - hunter.getZ(), 0.3);
               }
               if (this.age >= 16) {
                  // and then comes through them, under a lamp as well
                  if (distance > 2.5 && distance < 7.0 && this.rested(ACROSS) && Math.abs(hunter.getY() - this.getY()) < 2.5 && this.free(hunter.getX(), hunter.getZ())) {
                     this.begin(ACROSS, 130);
                  } else {
                     this.done(6);
                  }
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
               if (this.age > 20 && this.age <= 26 && !this.glide(1.0, 0.7, 1.2F, this.struck) && this.age < 26) {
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
                  this.warn("ring", this.ring, 0, FLOWERS_WIDE, Floor19Shapes.WHITE_LINE, 24);
                  this.warn("petals", this.ring, 0, FLOWERS_WIDE, 0, 34);
                  this.sound(SoundEvents.AZALEA_LEAVES_BREAK, 1.3F, 1.2F);
               }
               if (this.age < 20) {
                  this.turnTo(8.0F);
               }
               if (this.age == 25) {
                  level.playSound(null, this.ring.x, this.ring.y, this.ring.z, SoundEvents.CHERRY_LEAVES_FALL, this.getSoundSource(), 2.0F, 0.7F);
                  level.sendParticles(ParticleTypes.WHITE_ASH, this.ring.x, this.ring.y + 0.4, this.ring.z, 30, 0.5, 0.3, 0.5, 0.02);
                  for (ServerPlayer player : this.burst(this.ring, FLOWERS_WIDE, 0.8F, false)) {
                     player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 1));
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
      public static final int DROPS = FIRST, NEEDLE = FIRST + 1, DRIP = FIRST + 2, ROLL = FIRST + 3;
      /** A drop's ring, and how long somebody hangs on the drip at most. */
      private static final double DROP_WIDE = 0.8 * WIDER;
      private static final int DRIPS = 60;
      /** Flags from here on: a bottle that is broken. */
      public static final int BROKEN = 1;
      /** The flag of one whose tube is in somebody. */
      public static final int DRINKS = 5;
      private static final double TETHER = 12;
      private final Vec3[] at = new Vec3[4];
      private int falling;
      private double shot, rollX, rollZ;
      /** Who hangs on its drip, and what is drawn between the two. */
      private ServerPlayer drip;
      private FloorProp hose;
      private boolean torn;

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
         if (this.act() != DRIP && this.flag(DRINKS)) {
            // broken off by a stagger
            this.loose();
         }
         if (this.act() == REST && this.tickCount % 9 == 0 && this.getDeltaMovement().horizontalDistanceSqr() > 0.0006) {
            this.sound(SoundEvents.ITEM_FRAME_ROTATE_ITEM, 0.6F, 1.6F);
         }
      }

      @Override
      protected boolean may(double x, double z) {
         return this.within(x, z);
      }

      private boolean within(double x, double z) {
         return this.own != null && Math.hypot(x - this.own.x, z - this.own.z) <= TETHER && this.floor(x, z) != null;
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         this.face(hunter.getX(), hunter.getZ(), 9.0F);
         if (this.orbit(hunter, 8.0, 12.0, 0.11 * this.pace())) {
            this.face(hunter.getX(), hunter.getZ(), 9.0F);
         } else if (this.tickCount % 8 == 0 || this.getNavigation().isDone()) {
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
         if (distance < 4.5 && this.rested(ROLL) && this.gap < 10 && this.behind(hunter)) {
            this.begin(ROLL, 110);
         } else if (distance > 1.5 && distance < 5.0 && this.ready(NEEDLE)) {
            this.begin(NEEDLE, 50);
         } else if (distance > 4.0 && distance < 9.5 && this.ready(DRIP) && this.whole() > 0 && Math.abs(hunter.getY() - this.getY()) < 2.5) {
            this.shot = Math.min(10.0, distance + 1.5);
            this.begin(DRIP, 200);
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
            case DRIP -> this.drip(level);
            case ROLL -> {
               // it kicks off and rolls away backwards, all its glass ringing, and spills where it stood
               ServerPlayer hunter = this.nearest();
               if (hunter != null) {
                  this.face(hunter.getX(), hunter.getZ(), 20.0F);
               }
               if (this.age == 1) {
                  this.sound(SoundEvents.CHAIN_STEP, 1.4F, 1.6F);
                  this.sound(SoundEvents.GLASS_HIT, 1.4F, 1.3F);
                  if (this.fight() != null) {
                     this.fight().wet(this.position());
                  }
               }
               if (this.age > 3 && this.age <= 17) {
                  if (this.age % 4 == 0) {
                     this.sound(SoundEvents.ITEM_FRAME_ROTATE_ITEM, 1.0F, 1.8F);
                  }
                  this.drift(this.rollX, this.rollZ, 0.42);
               }
               if (this.age >= 24) {
                  this.done(4);
               }
            }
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
                     this.thrust(5.0, 0.8, 0.9F, 1.0);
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

      /** Room to roll away from this hunter: straight back, or past one side. */
      private boolean behind(ServerPlayer hunter) {
         double x = this.getX() - hunter.getX(), z = this.getZ() - hunter.getZ(), l = Math.hypot(x, z);
         if (l < 0.1) {
            return false;
         }
         for (float turn : new float[] {0, 35, -35, 70, -70}) {
            double c = Math.cos(Math.toRadians(turn)), s = Math.sin(Math.toRadians(turn)), dx = (x * c - z * s) / l, dz = (x * s + z * c) / l;
            if (this.within(this.getX() + dx * 4.5, this.getZ() + dz * 4.5) && this.free(this.getX() + dx * 4.5, this.getZ() + dz * 4.5)) {
               this.rollX = dx;
               this.rollZ = dz;
               return true;
            }
         }
         return false;
      }

      /** A tube shot out flat. In whomever it stays, it slows them and drinks: it heals, and in the end a broken bottle is whole again. */
      private void drip(ServerLevel level) {
         if (this.age == 1) {
            this.drip = null;
            this.torn = false;
            this.turnTo(180.0F);
            this.warn("line", this.position(), this.getYRot(), (float)this.shot, Floor19Shapes.AMBER_LINE, 22);
            this.sound(SoundEvents.CHAIN_PLACE, 1.4F, 1.3F);
            this.sound(SoundEvents.BOTTLE_FILL, 1.2F, 0.6F);
         }
         if (this.age < 23) {
            return;
         }
         if (this.age == 23) {
            this.sound(SoundEvents.TRIDENT_THROW.value(), 1.0F, 1.3F);
            List<ServerPlayer> hit = this.thrust(this.shot, this.shot * 0.14, 0.5F, 0.0);
            if (this.parried) {
               this.smash(level);
            }
            if (this.parried || hit.isEmpty()) {
               this.drip = null;
            } else {
               this.drip = hit.get(0);
               for (ServerPlayer player : hit) {
                  // the first in its way
                  if (this.distanceToSqr(player) < this.distanceToSqr(this.drip)) {
                     this.drip = player;
                  }
               }
               this.torn = false;
               this.flag(DRINKS, true);
               this.unwarn();
               this.sound(SoundEvents.HONEY_DRINK, 1.4F, 0.6F);
               this.hose = this.show("hose", this.position(), this.getYRot(), 8, DRIPS + 6);
            }
            return;
         }
         if (this.drip == null) {
            if (this.age >= 40) {
               this.done(24);
            }
            return;
         }
         double far = this.distanceTo(this.drip);
         if (!this.drip.isAlive() || this.drip.isSpectator() || this.drip.isCreative() || this.drip.hasDisconnected() || this.drip.level() != level || far > 12.0 || this.torn) {
            this.sound(SoundEvents.LEASH_KNOT_BREAK, 1.8F, 1.2F);
            Fx.shards(level, this.getX(), this.getY() + 1.8, this.getZ(), 14, 0.4, 0.3, 0xA66BF2);
            this.loose();
            this.done(34);
            return;
         }
         this.face(this.drip.getX(), this.drip.getZ(), 20.0F);
         if (this.hose != null && !this.hose.isRemoved()) {
            double x = this.drip.getX() - this.getX(), z = this.drip.getZ() - this.getZ();
            this.hose.moveTo(this.getX(), this.getY(), this.getZ(), (float)Math.toDegrees(Mth.atan2(z, x)) - 90.0F, 0.0F);
            // its length in eighths, and above that how much higher they stand than it
            this.hose.state((int)Math.clamp(Math.hypot(x, z) * 8, 4, 127) | (int)Math.clamp((this.drip.getY() - this.getY()) * 8 + 32, 0, 63) << 7);
         }
         int on = this.age - 23;
         if (on % 12 == 0) {
            this.drip.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 14, 1, true, false, false));
            if (this.burnt(this.drip, 0.15F)) {
               this.heal(this.getMaxHealth() * 0.02F);
            }
            this.sound(SoundEvents.HONEY_DRINK, 1.0F, 0.8F + on * 0.008F);
         }
         if (on >= DRIPS) {
            for (int i = 3; i >= 0; i--) {
               if (this.flag(BROKEN + i)) {
                  this.flag(BROKEN + i, false);
                  this.sound(SoundEvents.BOTTLE_FILL, 1.6F, 1.2F);
                  break;
               }
            }
            this.loose();
            this.done(24);
         }
      }

      private void loose() {
         this.drip = null;
         this.flag(DRINKS, false);
         if (this.hose != null) {
            this.hose.discard();
            this.hose = null;
         }
      }

      @Override
      public boolean hurt(DamageSource source, float amount) {
         boolean hurt = super.hurt(source, amount);
         if (hurt && !this.level().isClientSide && this.drip != null && source.getEntity() instanceof ServerPlayer) {
            // any blow on it tears the tube out
            this.torn = true;
         }
         return hurt;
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
               this.at[i] = i == 0 ? first : new Vec3(first.x + Math.cos(a) * 2.3, first.y, first.z + Math.sin(a) * 2.3);
            }
         }
         this.turnTo(5.0F);
         for (int i = 0; i < this.falling; i++) {
            Vec3 to = this.at[i];
            int from = 1 + i * 6;
            if (this.age == from) {
               this.sound(SoundEvents.NOTE_BLOCK_HAT.value(), 1.0F, 1.2F + i * 0.2F);
               this.sound(SoundEvents.AMETHYST_BLOCK_CHIME, 1.4F, 1.0F + i * 0.15F);
               this.warn("ring", to, 0, (float)DROP_WIDE, Floor19Shapes.WHITE_LINE, 26);
               this.warn("drop", to, 0, 1.0F, 0, 40);
            }
            if (this.age == from + 26) {
               level.playSound(null, to.x, to.y, to.z, SoundEvents.POINTED_DRIPSTONE_DRIP_WATER, this.getSoundSource(), 2.0F, 0.6F);
               level.playSound(null, to.x, to.y, to.z, SoundEvents.GENERIC_SPLASH, this.getSoundSource(), 0.6F, 1.5F);
               this.burst(to, DROP_WIDE, 0.8F, false);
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
      public static final int SET = FIRST, STRAP = FIRST + 1, TAKE = FIRST + 2, CARRY = FIRST + 3, CHARGE = FIRST + 4;
      /** Ticks he holds on, and how far he runs with somebody. */
      private static final int HOLD = 40;
      private static final double RUN = 11.0, SET_WIDE = 3.0 * WIDER;
      private final Set<UUID> struck = new HashSet<>();
      private float way;
      private double left;
      private int let;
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
            float yaw = Mth.approachDegrees(this.looked, this.getYRot(), this.act() == CARRY ? 10.0F : 5.0F);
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
         if (this.gap > 0 && distance < 5.0) {
            // his back is what they want: he goes round with them
            if (!this.orbit(hunter, 2.6, 4.0, 0.09 * this.pace())) {
               this.stalk(hunter, 2.4, this.pace());
            }
         } else {
            this.stalk(hunter, 2.4, this.pace());
         }
         boolean before = this.off(hunter) < 40.0F;
         if (distance > 5.5 && distance < 12.0 && this.off(hunter) < 50.0F && this.ready(CHARGE) && Math.abs(hunter.getY() - this.getY()) < 2.0) {
            float to = this.towards(hunter.getX() - this.getX(), hunter.getZ() - this.getZ());
            double run = this.run(to, distance + 2.0);
            if (run > distance - 1.0) {
               this.way = to;
               this.left = run;
               this.begin(CHARGE, 200);
               return;
            }
         }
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
                  this.warn("ring", this.position(), 0, (float)SET_WIDE, Floor19Shapes.WHITE_LINE, 24);
                  this.sound(SoundEvents.ARMOR_EQUIP_LEATHER.value(), 2.0F, 0.5F);
               }
               if (this.age == 10) {
                  this.sound(SoundEvents.CROSSBOW_LOADING_MIDDLE.value(), 1.4F, 0.5F);
               }
               if (this.age == 25) {
                  this.sound(SoundEvents.ANVIL_LAND, 1.0F, 0.5F);
                  this.sound(SoundEvents.GENERIC_EXPLODE.value(), 0.6F, 0.8F);
                  level.sendParticles(ParticleTypes.POOF, this.getX(), this.getY() + 0.2, this.getZ(), 40, 1.9, 0.1, 1.9, 0.04);
                  Fx.ring(level, this.getX(), this.getY() + 0.2, this.getZ(), 0xFFFFFF);
                  // it runs through the floor: whoever is in the air is not there
                  this.burst(this.position(), SET_WIDE, 1.5F, true);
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
                  this.strike(5.0, 180.0F, 1.2F, 1.0);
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
                  this.seize(this.strike(2.5, 100.0F, 0.8F, 0.0));
                  if (this.act() != TAKE) {
                     return;
                  }
               }
               if (this.age >= 44) {
                  this.done(20);
               }
            }
            case CARRY -> this.carry(level);
            case CHARGE -> {
               if (this.age == 1) {
                  this.struck.clear();
                  this.warn("beam", this.position(), this.way, (float)Math.max(4.0, this.left), Floor19Shapes.AMBER_LINE, 24);
                  this.sound(SoundEvents.RAVAGER_AMBIENT, 1.2F, 0.6F);
               }
               if (this.age <= 24) {
                  this.setYRot(Mth.approachDegrees(this.getYRot(), this.way, 5.0F));
                  if (this.age % 8 == 0) {
                     this.sound(SoundEvents.RAVAGER_STEP, 1.2F, 0.6F);
                  }
                  return;
               }
               if (this.left > 0.0) {
                  this.parried = false;
                  boolean goes = this.rush(0.5);
                  List<ServerPlayer> hit = this.brush(1.0, 0.9F, this.struck, 0.0);
                  if (this.parried) {
                     // turned aside at full run: he stands there with his back open
                     this.done(44);
                     return;
                  }
                  if (!hit.isEmpty()) {
                     this.seize(hit);
                     if (this.act() != CHARGE) {
                        return;
                     }
                  }
                  if (!goes) {
                     this.left = 0.0;
                  }
                  if (this.left <= 0.0) {
                     this.age = 100;
                  }
               } else if (this.age >= 116) {
                  this.done(24);
               }
            }
            default -> this.done(10);
         }
      }

      // ------------------------------------------------------------- the run

      private float towards(double x, double z) {
         return (float)Math.toDegrees(Mth.atan2(z, x)) - 90.0F;
      }

      /** How far he can run this way: whole ground, room for his shoulders, and never on to a ribbon. */
      private double run(float yaw, double most) {
         if (this.stage == null || Floor19Map.ribbon(this.fz())) {
            return 0.0;
         }
         double a = Math.toRadians(yaw), dx = -Math.sin(a), dz = Math.cos(a), far = 0.0;
         while (far + 0.5 <= most) {
            double x = this.getX() + dx * (far + 1.3), z = this.getZ() + dz * (far + 1.3);
            if (Floor19Map.ribbon(this.stage.z(z)) || !this.free(x, z) || !this.stands(x + dz * 0.8, z - dx * 0.8) || !this.stands(x - dz * 0.8, z + dx * 0.8)) {
               break;
            }
            far += 0.5;
         }
         return far;
      }

      private boolean stands(double x, double z) {
         Vec3 at = this.floor(x, z);
         return at != null && Math.abs(at.y - this.getY()) < 0.7 && !Floor19Map.filled((int)Math.floor(this.stage.x(x) + 0.5), (int)Math.floor(this.stage.z(z) + 0.5));
      }

      /** One tick at a run, where he looks. */
      private boolean rush(double step) {
         Vec3 to = this.ahead(step + 0.8);
         boolean goes = this.free(to.x, to.z) && !Floor19Map.ribbon(this.stage.z(to.z)) && !this.horizontalCollision;
         Vec3 way = this.ahead(1.0).subtract(this.position());
         this.setDeltaMovement(goes ? way.x * step : 0.0, this.getDeltaMovement().y, goes ? way.z * step : 0.0);
         this.left -= step;
         if (goes && this.age % 5 == 0) {
            this.sound(SoundEvents.RAVAGER_STEP, 1.6F, 0.7F);
         }
         return goes;
      }

      /** Takes hold of the first of these who can be held; whoever cannot is thrown as by any blow. */
      private void seize(List<ServerPlayer> hit) {
         for (ServerPlayer player : hit) {
            if (Holds.of(this) == null && !this.ribbon(player) && Holds.seize(this, player, HOLD, 1.6, 1.3, this::letGo)) {
               this.flee(player);
               this.let = 0;
               this.struck.clear();
               this.struck.add(player.getUUID());
               this.unwarn();
               this.act(CARRY);
               this.sound(SoundEvents.ARMOR_EQUIP_LEATHER.value(), 2.0F, 0.6F);
               this.warn("beam", this.position(), this.way, (float)Math.max(3.0, this.left), Floor19Shapes.AMBER_LINE, 14);
            } else {
               this.push(player, this.getX(), this.getZ(), 1.0);
            }
         }
      }

      /** Where he runs to: away from the others; with nobody else about, north, where everybody is taken. */
      private void flee(ServerPlayer player) {
         double ax = 0.0, az = 0.0;
         int others = 0;
         for (ServerPlayer other : this.hunters(40.0)) {
            if (other != player) {
               ax += this.getX() - other.getX();
               az += this.getZ() - other.getZ();
               others++;
            }
         }
         double l = Math.hypot(ax, az);
         if (others == 0 || l < 0.1) {
            ax = 0.0;
            az = -1.0;
            l = 1.0;
         }
         double best = -100.0;
         for (int i = 0; i < 24; i++) {
            float yaw = i * 15.0F - 180.0F;
            double a = Math.toRadians(yaw), run = this.run(yaw, RUN), worth = run + 6.0 * (-Math.sin(a) * ax + Math.cos(a) * az) / l - Math.abs(Mth.wrapDegrees(yaw - this.getYRot())) / 60.0;
            if (worth > best) {
               best = worth;
               this.way = yaw;
               this.left = run;
            }
         }
      }

      /** He turns, runs with them over whoever stands in his way, and throws them. Freed by a friend's blow, a parry or a stagger. */
      private void carry(ServerLevel level) {
         if (this.let > 0) {
            if (this.age >= this.let + 16) {
               this.done(24);
            }
            return;
         }
         if (Holds.of(this) == null || this.age > HOLD + 10) {
            Holds.drop(this);
            this.sound(SoundEvents.LEASH_KNOT_BREAK, 1.6F, 0.7F);
            this.done(34);
            return;
         }
         if (this.age <= 14) {
            this.setYRot(Mth.approachDegrees(this.getYRot(), this.way, 10.0F));
         } else if (this.left > 0.0 && this.age < HOLD - 4 && Math.abs(Mth.wrapDegrees(this.getYRot() - this.way)) < 25.0F) {
            this.parried = false;
            if (!this.rush(0.5)) {
               this.left = 0.0;
            }
            this.brush(1.0, 1.0F, this.struck, 1.0);
            if (this.parried) {
               // somebody stood in his way and turned him aside
               Holds.drop(this);
               this.done(44);
            }
         } else if (Math.abs(Mth.wrapDegrees(this.getYRot() - this.way)) >= 25.0F) {
            this.setYRot(Mth.approachDegrees(this.getYRot(), this.way, 10.0F));
         }
      }

      /** The throw: as far ahead as there is ground, or on to a friend of theirs who stands that way. */
      private void letGo(ServerPlayer player) {
         if (this.act() != CARRY) {
            return;
         }
         this.let = Math.max(1, this.age);
         this.sound(SoundEvents.PLAYER_ATTACK_KNOCKBACK, 1.8F, 0.5F);
         this.burnt(player, 0.5F);
         double far = 8.0;
         for (; far > 1.5; far -= 1.0) {
            Vec3 to = this.ahead(far);
            if (this.floor(to.x, to.z) != null) {
               break;
            }
         }
         Holds.toss(this, player, far, this.power(0.6F));
         if (player.hasEffect(MobEffects.SLOW_FALLING)) {
            // out of the lamps one stays in the air far longer
            player.setDeltaMovement(player.getDeltaMovement().multiply(0.6, 1.0, 0.6));
            player.hurtMarked = true;
         }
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
      public static final int CLEAVE = FIRST, SWEEP = FIRST + 1, LUNGE = FIRST + 2, LAID = FIRST + 3, RISE = FIRST + 4, OUT = FIRST + 5, LEAVE = FIRST + 6, TWIN = FIRST + 7, BEHIND = FIRST + 8, BACKSTAB = FIRST + 9;
      private static final double RISE_WIDE = 2.4 * WIDER;
      private static final double[][] DARK = {{-13, -60}, {13, -60}, {-13, -72}, {13, -72}, {-13, -86}, {13, -86}};
      private final Set<UUID> struck = new HashSet<>();
      private boolean asked;
      private double[] goal;
      private double slid;
      private Vec3 other;
      private float otherYaw;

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
         return this.act() == LAID || this.act() == LEAVE || this.act() == BEHIND;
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
         // round them between two blows, in the dark if he can
         if (this.gap <= 0 || distance > 9.0 || !this.orbit(hunter, 3.6, 6.0, 0.15)) {
            this.stalk(hunter, 2.6, 1.0);
         }
         ServerPlayer back = this.ready(BEHIND) ? this.standsBack() : null;
         if (back != null) {
            this.prey(back);
            this.begin(BEHIND, 220);
         } else if (distance < 6.0 && this.ready(TWIN) && this.across(hunter)) {
            this.begin(TWIN, 170);
         } else if (distance < this.reach(3.4, 5.0) && this.ready(SWEEP)) {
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

      /** Whoever keeps farthest out of it, if that is far enough and he can come up behind them. */
      private ServerPlayer standsBack() {
         ServerPlayer best = null;
         double far = 8.0;
         for (ServerPlayer player : this.hunters(45.0)) {
            double d = flat(this.getX(), this.getZ(), player);
            if (d > far && Math.abs(player.getY() - this.getY()) < 3.0 && this.behind(player) != null) {
               best = player;
               far = d;
            }
         }
         return best;
      }

      /** Ground of the last floor on which he can stand up. */
      private boolean good(double x, double z) {
         if (this.stage == null) {
            return false;
         }
         int px = (int)Math.floor(this.stage.x(x) + 0.5), pz = (int)Math.floor(this.stage.z(z) + 0.5);
         return Floor19Map.piece(px, pz) == Floor19Map.LAST && this.floor(x, z) != null && !Floor19Map.filled(px, pz);
      }

      /** A place at this hunter's back, or as near to it as there is ground; null if there is none. */
      private Vec3 behind(ServerPlayer player) {
         for (float turn : new float[] {180, 145, -145, 110, -110}) {
            double a = Math.toRadians(player.getYRot() + turn), x = player.getX() - Math.sin(a) * 2.8, z = player.getZ() + Math.cos(a) * 2.8;
            if (this.good(x, z)) {
               return this.floor(x, z);
            }
         }
         return null;
      }

      /** Finds the place across from him where his second half stands up. */
      private boolean across(ServerPlayer hunter) {
         double x = hunter.getX() - this.getX(), z = hunter.getZ() - this.getZ(), l = Math.hypot(x, z);
         if (l < 0.1) {
            return false;
         }
         for (float turn : new float[] {0, 35, -35, 70, -70}) {
            double c = Math.cos(Math.toRadians(turn)), s = Math.sin(Math.toRadians(turn)), tx = hunter.getX() + (x * c - z * s) / l * 2.6, tz = hunter.getZ() + (x * s + z * c) / l * 2.6;
            if (this.good(tx, tz)) {
               this.other = this.floor(tx, tz);
               this.otherYaw = (float)Math.toDegrees(Mth.atan2(hunter.getZ() - tz, hunter.getX() - tx)) - 90.0F;
               return true;
            }
         }
         return false;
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
                  this.thrust(reach, reach * 0.27, 1.6F, 1.0);
               }
               if (this.age >= 46) {
                  this.done(14);
               }
            }
            case TWIN -> {
               if (this.age == 1) {
                  this.turnTo(180.0F);
                  this.slid = this.reach(3.4, 5.0);
                  if (this.other == null) {
                     this.other = this.ahead(5.2);
                     this.otherYaw = this.getYRot() + 180.0F;
                  }
                  this.warn("arc", this.position(), this.getYRot(), (float)this.slid, Floor19Shapes.AMBER_LINE, 26);
                  if (this.other != null) {
                     this.warn("arc", this.other, this.otherYaw, (float)this.slid, Floor19Shapes.WHITE_LINE, 26);
                     this.show("twin", this.other, this.otherYaw, this.lit() ? 1 : 0, 46);
                     level.playSound(null, this.other.x, this.other.y + 1.0, this.other.z, SoundEvents.WOOL_BREAK, this.getSoundSource(), 2.0F, 0.4F);
                  }
                  this.sound(SoundEvents.WOOL_BREAK, 1.6F, 0.6F);
               }
               if (this.age == 16) {
                  this.sound(SoundEvents.PLAYER_BREATH, 1.8F, 0.4F);
               }
               if (this.age == 27) {
                  this.twin(level);
                  if (this.act() != TWIN) {
                     return;
                  }
               }
               if (this.age >= 46) {
                  this.done(18);
               }
            }
            case BEHIND -> {
               if (this.age == 1) {
                  this.sound(SoundEvents.WOOL_FALL, 1.2F, 0.4F);
               }
               if (this.age < 14) {
                  return;
               }
               ServerPlayer hunter = this.nearest();
               Vec3 to = hunter == null ? null : this.behind(hunter);
               if (to == null) {
                  // nowhere to come up but here
                  this.act(RISE);
                  return;
               }
               level.sendParticles(ParticleTypes.REVERSE_PORTAL, this.getX(), this.getY() + 0.2, this.getZ(), 16, 0.6, 0.05, 0.6, 0.02);
               this.getNavigation().stop();
               this.setDeltaMovement(Vec3.ZERO);
               this.teleportTo(to.x, to.y, to.z);
               this.face(hunter.getX(), hunter.getZ(), 180.0F);
               this.act(BACKSTAB);
            }
            case BACKSTAB -> {
               if (this.age == 1) {
                  this.slid = this.reach(4.0, 5.0);
                  this.warn("beam", this.position(), this.getYRot(), (float)this.slid, Floor19Shapes.AMBER_LINE, 22);
                  // the one thing they get to hear of him
                  this.sound(SoundEvents.WOOL_BREAK, 2.4F, 0.5F);
                  this.sound(SoundEvents.PLAYER_BREATH, 2.4F, 0.5F);
               }
               if (this.age == 23) {
                  this.sound(SoundEvents.PLAYER_ATTACK_STRONG, 1.8F, 0.7F);
                  for (ServerPlayer player : this.thrust(this.slid, this.slid * 0.27, 1.2F, 1.0)) {
                     Wounds.add(player, Wounds.Kind.UNMOORED, this, 1);
                  }
               }
               if (this.age >= 42) {
                  this.done(16);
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
                  this.strike(this.reach(3.4, 5), 180.0F, 1.1F, 1.0);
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
                  if (!this.glide((this.slid - 1.6) / 6, 0.9, 1.3F, this.struck) && this.parried) {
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
                  this.warn("ring", this.position(), 0, (float)RISE_WIDE, Floor19Shapes.WHITE_LINE, 20);
                  this.sound(SoundEvents.WOOL_BREAK, 1.2F, 0.5F);
               }
               if (this.age == 21) {
                  this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.8F, 0.4F);
                  this.burst(this.position(), RISE_WIDE, 1.3F, false);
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

      /** Both cut in the same tick, before anyone is thrown. Turn the king's own blow aside, and the other half tears. */
      private void twin(ServerLevel level) {
         this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.8F, 0.5F);
         List<ServerPlayer> hit = this.strike(this.slid, 180.0F, 0.8F, 0.0);
         if (this.parried) {
            this.unwarn();
            this.sound(SoundEvents.WOOL_BREAK, 2.4F, 0.9F);
            if (this.other != null) {
               Fx.shards(level, this.other.x, this.other.y + 1.6, this.other.z, 30, 0.6, 0.35, 0xC4ADF2);
            }
            this.done(44);
         } else if (this.other != null) {
            level.playSound(null, this.other.x, this.other.y + 1.0, this.other.z, SoundEvents.PLAYER_ATTACK_SWEEP, this.getSoundSource(), 1.8F, 0.6F);
            double a = Math.toRadians(this.otherYaw), dx = -Math.sin(a), dz = Math.cos(a);
            for (ServerPlayer player : this.hunters(16.0)) {
               double x = player.getX() - this.other.x, z = player.getZ() - this.other.z;
               if (Math.hypot(x, z) > this.slid + 0.3 || x * dx + z * dz < 0 || Math.abs(player.getY() - this.other.y) > 3.2) {
                  continue;
               }
               // two blades, two wounds: the first does not cover for the second
               player.invulnerableTime = Math.min(player.invulnerableTime, 10);
               if (this.burnt(player, 0.8F) && !hit.contains(player)) {
                  this.push(player, this.other.x, this.other.z, 1.0);
               }
            }
         }
         for (ServerPlayer player : hit) {
            this.push(player, this.getX(), this.getZ(), 0.8);
         }
      }

      @Override
      protected boolean canReel() {
         return super.canReel() && this.act() != LEAVE && this.act() != LAID && this.act() != RISE && this.act() != BEHIND;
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
