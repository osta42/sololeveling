package com.sololeveling;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * The Pale Astronomer, who would not close the shutter. Moths sit on him like a cloak and take part of every blow; when the
 * light of a glass falls on him they leave him for it, and he is blind.
 */
public final class GateC1Astronomer extends GateLord {
   public static final int MEASURE = FIRST, CIRCLE = FIRST + 1, CHART = FIRST + 2, WINGS = FIRST + 3, GLASS = FIRST + 4;
   /** The light has fallen on him; a thrust of his was turned. */
   public static final int BLIND = FIRST + 5, OPEN = FIRST + 6;
   /** For his art: he wears his veil; he comes down out of the sky as he wakes. */
   public static final int VEILED = 0, DESCENDS = 1;
   private static final double NEAR = 3.0, WIDE = 8.0;
   private static final int[] BLOWS = {16, 29, 47};
   private int open, lit, bare;
   /** Where the dividers stand while they draw their ring. */
   private double cx, cz;
   private boolean parried;
   private long circle, chart, wings, burning;
   private final List<Vec3> signs = new ArrayList<>();
   private final Map<ServerPlayer, Integer> burnt = new HashMap<>();
   private GateC1Glass glass;

   public GateC1Astronomer(EntityType<? extends GateC1Astronomer> type, Level level) {
      super(type, level, BossEvent.BossBarColor.WHITE);
      if (!level.isClientSide) {
         this.flag(VEILED, true);
      }
   }

   @Override
   protected BodyRotationControl createBodyControl() {
      return new BodyRotationControl(this) {
         @Override
         public void clientTick() {
            GateC1Astronomer.this.yBodyRot = GateC1Astronomer.this.getYRot();
            GateC1Astronomer.this.yHeadRot = GateC1Astronomer.this.getYRot();
         }
      };
   }

   @Override
   public String shape() {
      return "astronomer";
   }

   @Override
   protected double throwing() {
      return 4.5;
   }

   private GateC1Fight house() {
      return GateC1Fight.of(this.stage);
   }

   // ---------------------------------------------------------------- the veil

   @Override
   public boolean hurt(DamageSource source, float amount) {
      if (!this.level().isClientSide && source.getEntity() instanceof ServerPlayer) {
         amount *= this.flag(VEILED) ? 0.6F : this.act() == BLIND || this.act() == OPEN ? 1.25F : 1.0F;
         if (this.flag(VEILED) && this.tickCount % 5 == 0 && this.level() instanceof ServerLevel level) {
            Fx.motes(level, this.getX(), this.getY() + 3, this.getZ(), 6, 0.7, 0.08, GateC1Fight.PALE);
         }
      }
      return super.hurt(source, amount);
   }

   @Override
   protected void always(ServerLevel level) {
      super.always(level);
      GateC1Fight house = this.house();
      if (!this.isAlive() || this.act() == TURN || this.act() == WAKE || this.act() == SLEEP) {
         return;
      }
      if (this.bare > 0 && --this.bare == 0) {
         this.flag(VEILED, true);
         this.sound(SoundEvents.PHANTOM_FLAP, 1.4F, 0.8F);
      }
      if (house == null) {
         return;
      }
      if (this.flag(VEILED) && house.lit(this) != null) {
         if (this.lit++ % 3 == 0) {
            Fx.motes(level, this.getX(), this.getY() + 3.5, this.getZ(), 8, 0.9, 0.2, GateC1Fight.PALE);
         }
         if (this.lit >= 10) {
            this.blinded(level);
         }
      } else {
         this.lit = Math.max(0, this.lit - 1);
      }
   }

   private void blinded(ServerLevel level) {
      this.release();
      this.clearFloor();
      this.lit = 0;
      this.flag(VEILED, false);
      this.bare = 70 + (this.phase() >= 3 ? 160 : 240);
      this.act(BLIND);
      this.sound(SoundEvents.PHANTOM_HURT, 2.0F, 0.6F);
      this.sound(SoundEvents.AMETHYST_CLUSTER_BREAK, 2.0F, 0.6F);
      Fx.motes(level, this.getX(), this.getY() + 3, this.getZ(), 90, 1.2, 0.5, GateC1Fight.PALE);
   }

   /** A hunter has struck the wheel while the glass was his: the light goes through his own eye. */
   void robbed() {
      if (this.act() == GLASS && this.level() instanceof ServerLevel level) {
         this.blinded(level);
      }
   }

   private void release() {
      if (this.glass != null) {
         this.glass.free();
         this.glass = null;
      }
   }

   // ---------------------------------------------------------------- the fight

   @Override
   protected void parried(ServerPlayer player) {
      super.parried(player);
      this.parried = true;
   }

   private void turn(ServerPlayer hunter, float speed) {
      if (hunter != null) {
         this.face(hunter.getX(), hunter.getZ(), speed);
      }
   }

   private GateC1Glass near() {
      GateC1Fight house = this.house();
      if (house == null) {
         return null;
      }
      for (GateC1Glass one : house.glasses) {
         if (!one.dead && !one.shines() && one.far(this) < one.to + 1 && this.hunters(40).stream().anyMatch(p -> one.far(p) < one.to)) {
            return one;
         }
      }
      return null;
   }

   @Override
   protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
      long now = level.getGameTime();
      if (this.gap <= 0) {
         if (this.phase() >= 2 && now > this.burning && this.near() != null) {
            this.burning = now + 560;
            this.begin(GLASS);
            return;
         }
         boolean crowd = this.hunters(NEAR + 1.5).size() > 1;
         if (now > this.circle && distance < WIDE - 0.5 && (crowd || this.random.nextInt(3) == 0)) {
            this.circle = now + 240;
            this.begin(CIRCLE);
            return;
         }
         if (now > this.wings && distance < 7.5 && this.random.nextInt(3) == 0) {
            this.wings = now + 220;
            this.begin(WINGS);
            return;
         }
         if (now > this.chart && (distance > 7 || this.random.nextInt(4) == 0)) {
            this.chart = now + 260;
            this.begin(CHART);
            return;
         }
         if (distance < 4.6) {
            this.begin(MEASURE);
            return;
         }
      }
      this.stalk(hunter, 3.4, 1.0);
   }

   private void begin(int act) {
      this.parried = false;
      this.act(act);
   }

   @Override
   protected void strike(ServerLevel level, int act) {
      ServerPlayer hunter = this.nearest();
      switch (act) {
         case MEASURE -> this.measure(level, hunter);
         case CIRCLE -> this.circle(level);
         case CHART -> this.chart(level, hunter);
         case WINGS -> this.wings(level, hunter);
         case GLASS -> this.glass(level, hunter);
         case BLIND, OPEN -> {
            this.getNavigation().stop();
            if (act == BLIND && this.age % 6 == 0) {
               Fx.motes(level, this.getX(), this.getY() + 4.6, this.getZ(), 6, 0.3, 0.1, GateC1Fight.WHITE);
            }
            if (this.age >= (act == BLIND ? 70 : this.open)) {
               this.done(16);
            }
         }
         default -> this.done(10);
      }
   }

   /** Two sweeps of the closed dividers and a thrust. */
   private void measure(ServerLevel level, ServerPlayer hunter) {
      if (this.age < 13 || this.age > 17 && this.age < 26 || this.age > 30 && this.age < 42) {
         this.turn(hunter, 12);
      }
      if (this.age == 6 || this.age == 21 || this.age == 34) {
         Vec3 at = this.ahead(1.6);
         Fx.shards(level, at.x, this.getY() + 3.4, at.z, 8, 0.2, 0.16, GateC1Fight.WHITE);
         this.sound(SoundEvents.AMETHYST_BLOCK_HIT, 1.4F, this.age == 34 ? 1.0F : 1.6F);
      }
      if (this.age == 12 || this.age == 25) {
         this.lunge(0.30, 0);
      }
      if (this.age == BLOWS[0] || this.age == BLOWS[1]) {
         this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.6F, 0.6F);
         Vec3 at = this.ahead(2.6);
         Fx.slash(level, at.x, this.getY() + 1.4, at.z, 2, 0.4, GateC1Fight.PALE);
         this.swing(5.0, 150.0F, 1.0F);
      }
      if (this.age >= 32 && this.age < BLOWS[2] && this.age % 4 == 0) {
         GateC1Fight.lane(level, this.position(), this.getYRot(), 7, 0.9);
      }
      if (this.age == 45) {
         this.parried = false;
         this.lunge(0.5, 0);
      }
      if (this.age == BLOWS[2]) {
         this.sound(SoundEvents.TRIDENT_THROW.value(), 1.8F, 0.7F);
         double a = Math.toRadians(this.getYRot()), dx = -Math.sin(a), dz = Math.cos(a);
         for (ServerPlayer one : this.hunters(10)) {
            double px = one.getX() - this.getX(), pz = one.getZ() - this.getZ(), along = px * dx + pz * dz;
            if (along > -0.4 && along < 7.2 && Math.abs(px * dz - pz * dx) < 1.2 && Math.abs(one.getY() - this.getY()) < 3 && Fight.hurt(one, this.damageSources().mobAttack(this), this.power(1.3F))) {
               Fight.throwBack(one, this.getX(), this.getZ(), this.throwing(), 0.36);
            }
         }
         if (this.parried) {
            this.opened(40);
            return;
         }
      }
      if (this.age >= BLOWS[2] + 26) {
         this.done(22);
      }
   }

   private void opened(int ticks) {
      this.parried = false;
      this.open = ticks;
      this.act(OPEN);
      this.sound(SoundEvents.SHIELD_BLOCK, 1.4F, 0.6F);
   }

   /** One leg stands, the other draws a ring: all between the two lines is struck. */
   private void circle(ServerLevel level) {
      boolean twice = this.phase() >= 3;
      if (this.age == 1) {
         this.sound(SoundEvents.ANVIL_LAND, 0.8F, 1.6F);
         double a = Math.toRadians(this.getYRot());
         this.cx = this.getX() - Math.sin(a) * 1.12 - Math.cos(a) * 1.3;
         this.cz = this.getZ() + Math.cos(a) * 1.12 - Math.sin(a) * 1.3;
      }
      double x = this.cx, y = this.getY() + 0.15, z = this.cz;
      if (this.age <= 36) {
         // the line runs round as the leg does
         double to = 0.25 + Math.clamp((this.age - 4) / 32.0, 0.0, 1.0);
         for (int i = 0; i < 5; i++) {
            double a = Math.toRadians(this.getYRot()) + Math.PI * 2 * (to - i / 180.0);
            GateC1Fight.dust(level, x - Math.sin(a) * WIDE, y, z + Math.cos(a) * WIDE, GateC1Fight.WHITE, 2.0F);
         }
         if (this.age % 5 == 0) {
            circle(level, x, y, z, WIDE, GateC1Fight.RED, 54);
            circle(level, x, y, z, NEAR, GateC1Fight.RED, 22);
            circle(level, x, y, z, NEAR + 0.25, GateC1Fight.WHITE, 16);
         }
         if (this.age % 9 == 0) {
            this.sound(SoundEvents.GRINDSTONE_USE, 0.7F, 0.7F + this.age * 0.02F);
         }
      }
      if (this.age == 36) {
         this.sound(SoundEvents.AMETHYST_BLOCK_BREAK, 2.4F, 0.5F);
         this.sound(SoundEvents.LIGHTNING_BOLT_IMPACT, 0.7F, 1.5F);
         for (int i = 0; i < 40; i++) {
            double a = Math.PI * 2 * i / 40, r = NEAR + (WIDE - NEAR) * ((i * 7 % 10) / 10.0);
            Fx.shards(level, x + Math.cos(a) * r, y + 0.4, z + Math.sin(a) * r, 2, 0.2, 0.35, GateC1Fight.PALE);
         }
         for (ServerPlayer one : this.hunters(WIDE + 3)) {
            double d = flat(x, z, one);
            if (d >= NEAR && d <= WIDE && Math.abs(one.getY() - this.getY()) < 2.5 && this.burnt(one, 1.4F)) {
               Fight.throwBack(one, x, z, 3.0, 0.4);
            }
         }
         if (twice) {
            this.markExactly(x, this.getY(), z, 3.5, 22, 1.2F, GateC1Fight.RED, () -> this.sound(SoundEvents.AMETHYST_BLOCK_BREAK, 2.4F, 0.7F));
         }
      }
      if (this.age >= (twice ? 92 : 70)) {
         this.done(22);
      }
   }

   /** Six stars, or eight, joined by lines; they fall in the order they were drawn. */
   private void chart(ServerLevel level, ServerPlayer hunter) {
      int count = this.phase() >= 2 ? 8 : 6;
      if (this.age == 1) {
         this.signs.clear();
         List<ServerPlayer> all = this.hunters(30);
         Vec3 at = hunter == null ? this.ahead(6) : hunter.position();
         double a = this.random.nextDouble() * 6.28;
         for (int i = 0; i < count; i++) {
            if (i > 0) {
               ServerPlayer next = all.isEmpty() || i % 3 != 0 ? null : all.get(i / 3 % all.size());
               for (int tries = 0; tries < 12; tries++) {
                  a += 0.7 + this.random.nextDouble() * 1.1;
                  Vec3 to = (next != null && tries == 0 ? next.position() : at).add(Math.cos(a) * 3.6, 0, Math.sin(a) * 3.6);
                  if (this.floor(to)) {
                     at = to;
                     break;
                  }
               }
            }
            Vec3 star = new Vec3(at.x, this.floorAt(at), at.z);
            this.signs.add(star);
            this.markExactly(star.x, star.y, star.z, 1.9, 28 + i * 5, 0.9F, GateC1Fight.RED, () -> {
               level.playSound(null, star.x, star.y, star.z, SoundEvents.AMETHYST_CLUSTER_BREAK, net.minecraft.sounds.SoundSource.HOSTILE, 1.6F, 0.8F);
               for (int k = 0; k < 9; k++) {
                  GateC1Fight.dust(level, star.x, star.y + k * 0.8, star.z, k < 3 ? GateC1Fight.WHITE : GateC1Fight.PALE, 2.4F - k * 0.2F);
               }
            });
         }
         this.sound(SoundEvents.ENCHANTMENT_TABLE_USE, 2.0F, 0.7F);
      }
      if (this.age % 4 == 2 && this.age < 26 + count * 5) {
         for (int i = Math.max(0, (this.age - 28) / 5); i + 1 < this.signs.size(); i++) {
            Vec3 a = this.signs.get(i), b = this.signs.get(i + 1);
            double l = a.distanceTo(b);
            for (double t = 0; t < l; t += 0.7) {
               Vec3 p = a.lerp(b, t / l);
               GateC1Fight.dust(level, p.x, p.y + 0.2, p.z, GateC1Fight.WHITE, 0.9F);
            }
         }
      }
      if (this.age < 24) {
         this.turn(hunter, 5);
      }
      if (this.age >= 28 + count * 5 + 24) {
         this.done(16);
      }
   }

   private double floorAt(Vec3 at) {
      GateC1Fight house = this.house();
      double y = house == null ? Double.NaN : house.place.ground(this.stage.x(at.x), this.stage.z(at.z));
      return Double.isNaN(y) ? this.getY() : this.stage.world(0, y, 0).y;
   }

   private boolean floor(Vec3 at) {
      GateC1Fight house = this.house();
      return house == null || !Double.isNaN(house.place.ground(this.stage.x(at.x), this.stage.z(at.z))) && Math.hypot(this.stage.x(at.x) - house.great.x, this.stage.z(at.z) - house.great.z) > 3.2;
   }

   private void wings(ServerLevel level, ServerPlayer hunter) {
      if (this.age < 18) {
         this.turn(hunter, 9);
      }
      if (this.age == 1) {
         this.sound(SoundEvents.PHANTOM_FLAP, 2.0F, 0.5F);
      }
      if (this.age >= 5 && this.age < 26 && this.age % 4 == 1) {
         GateC1Fight.cone(level, this.position(), this.getYRot(), 9, 80);
      }
      if (this.age == 26) {
         this.sound(SoundEvents.ENDER_DRAGON_FLAP, 2.0F, 0.8F);
         for (int i = 0; i < 40; i++) {
            double a = Math.toRadians(this.getYRot() - 40 + 80 * this.random.nextDouble()), r = 1.5 + 7.5 * this.random.nextDouble();
            level.sendParticles(ParticleTypes.CLOUD, this.getX() - Math.sin(a) * r, this.getY() + 0.8, this.getZ() + Math.cos(a) * r, 0, -Math.sin(a), 0.1, Math.cos(a), 0.4);
            Fx.motes(level, this.getX() - Math.sin(a) * r, this.getY() + 1.2, this.getZ() + Math.cos(a) * r, 1, 0.2, 0.1, GateC1Fight.PALE);
         }
         for (ServerPlayer one : this.hunters(12)) {
            if (flat(this.getX(), this.getZ(), one) <= 9 && this.off(one) <= 40 && Math.abs(one.getY() - this.getY()) < 4 && this.burnt(one, 0.8F)) {
               Fight.throwBack(one, this.getX(), this.getZ(), 4.0, 0.35);
               Wounds.add(one, Wounds.Kind.FROST, this, 2);
            }
         }
      }
      if (this.age >= 56) {
         this.done(18);
      }
   }

   /** He takes the glass: its light burns, and walks. Whoever strikes the wheel takes it back. */
   private void glass(ServerLevel level, ServerPlayer hunter) {
      if (this.age == 1) {
         this.glass = this.near();
         if (this.glass == null) {
            this.done(5);
            return;
         }
         this.burnt.clear();
         this.glass.take();
         this.sound(SoundEvents.BEACON_POWER_SELECT, 2.4F, 0.6F);
      }
      if (this.glass == null) {
         this.done(5);
         return;
      }
      Vec3 pier = this.stage.world(this.glass.x, 0, this.glass.z);
      this.face(pier.x, pier.z, 10);
      if (this.age < 34 && this.age % 8 == 0) {
         this.stage.sound(SoundEvents.NOTE_BLOCK_BIT.value(), this.glass.x, this.glass.y + 3, this.glass.z, 2.0F, 0.6F + this.age * 0.02F);
      }
      if (this.age == 34) {
         int by = this.random.nextBoolean() ? 135 : -135;
         if (hunter != null) {
            // it goes the way the hunter it fights stands
            float want = GateC1Fight.yaw(hunter.getX() - pier.x, hunter.getZ() - pier.z);
            by = net.minecraft.util.Mth.wrapDegrees(want - this.glass.angle()) >= 0 ? 135 : -135;
         }
         this.glass.sweep(by);
         this.sound(SoundEvents.BLAZE_SHOOT, 2.0F, 0.5F);
      }
      if (this.age > 34 && this.age <= 124) {
         if (this.age % 12 == 0) {
            this.stage.sound(SoundEvents.FIRE_AMBIENT, this.glass.x, this.glass.y + 2, this.glass.z, 2.0F, 1.2F);
         }
         if (this.age % 2 == 0) {
            Vec3 at = this.glass.at(this.random.nextDouble(), this.random.nextDouble() * 2 - 1, 0.1), w = this.stage.world(at.x, at.y, at.z);
            level.sendParticles(ParticleTypes.SMALL_FLAME, w.x, w.y, w.z, 3, 0.4, 0.05, 0.4, 0.02);
         }
         for (ServerPlayer one : this.hunters(60)) {
            if (this.glass.over(one) && this.stage.y(one.getY()) < this.glass.y + 1.2 && this.burnt.getOrDefault(one, -99) < this.age - 10) {
               this.burnt.put(one, this.age);
               if (this.burnt(one, 0.5F)) {
                  Wounds.add(one, Wounds.Kind.BURN, this, 1);
               }
            }
         }
      }
      if (this.age == 125) {
         this.release();
      }
      if (this.age >= 155) {
         this.done(16);
      }
   }

   // ---------------------------------------------------------------- turning, dying

   @Override
   protected int turns() {
      return 60;
   }

   @Override
   protected void turning(ServerLevel level, int phase) {
      this.getNavigation().stop();
      if (this.age == 1) {
         this.release();
         this.clearFloor();
         this.bare = 0;
         this.sound(SoundEvents.PHANTOM_AMBIENT, 2.4F, 0.5F);
      }
      if (this.age == 24) {
         this.sound(SoundEvents.ENDER_DRAGON_FLAP, 2.4F, 0.6F);
         Fx.motes(level, this.getX(), this.getY() + 3, this.getZ(), 90, 2.0, 0.5, GateC1Fight.PALE);
         for (ServerPlayer one : this.hunters(7)) {
            Fight.throwBack(one, this.getX(), this.getZ(), 4.0, 0.35);
         }
      }
      if (this.age == 48) {
         this.flag(VEILED, true);
      }
   }

   @Override
   public void die(DamageSource source) {
      this.release();
      this.flag(VEILED, false);
      super.die(source);
      this.sound(SoundEvents.PHANTOM_DEATH, 2.4F, 0.5F);
   }

   @Override
   protected int dying() {
      return 90;
   }

   @Override
   protected void tickDeath() {
      this.deathTime++;
      if (!(this.level() instanceof ServerLevel level)) {
         return;
      }
      if (this.deathTime % 4 == 0) {
         Fx.motes(level, this.getX(), this.getY() + 1 + 4 * this.random.nextDouble(), this.getZ(), 14, 0.8, 0.25, GateC1Fight.PALE);
      }
      if (this.deathTime >= this.dying()) {
         this.remove(RemovalReason.KILLED);
      }
   }
}
