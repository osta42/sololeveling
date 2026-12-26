package com.sololeveling;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** The Potter, who made everyone in the village again (docs/gates/d1-kiln-village.md, sections 8 and 10). */
public final class GateD1Potter extends GateLord implements GateD1Clay.Of {
   public static final int WIRE = FIRST, THUMBS = 11, TOP = 12, RAISE = 13, SHED = 14, KNEAD = 15, LIKENESS = 16, CHIME = 17, OPEN = 40;
   /** The art's flags: giddy after the Top; holds somebody on the wheel; is china now. */
   public static final int GIDDY = 2, HOLDS = 3, CHINA = 4;
   /** Ticks a Thumb takes to come down, and between one and the next. */
   public static final int THUMB = 22, APART = 12;
   /** How long the clay stays baked before it is thrown off. */
   private static final int BAKED = 240;
   final GateD1Clay clay = new GateD1Clay(this, 70, 0.6F, 1.6F, 0.005F, -0.25);
   private final Set<UUID> struck = new HashSet<>();
   private int open, baked, raises = 160, tops = 60, thumbs = 30, kneads = 0, chimes = 0;
   private boolean likened, parried;

   GateD1Potter(EntityType<? extends GateD1Potter> type, Level level) {
      super(type, level, BossEvent.BossBarColor.WHITE);
   }

   @Override
   public String shape() {
      return this.flag(CHINA) ? "potter_china" : "potter" + this.clay.suffix();
   }

   @Override
   public GateD1Clay clay() {
      return this.clay;
   }

   private GateD1Fight village() {
      return this.stage instanceof GateStage gate ? GateD1Fight.of(gate) : null;
   }

   @Override
   protected BodyRotationControl createBodyControl() {
      return new BodyRotationControl(this) {
         @Override
         public void clientTick() {
            GateD1Potter.this.yBodyRot = GateD1Potter.this.getYRot();
            GateD1Potter.this.yHeadRot = GateD1Potter.this.getYRot();
         }
      };
   }

   @Override
   protected int waking() {
      return 60;
   }

   @Override
   protected int turns() {
      return 90;
   }

   // ---------------------------------------------------------------- the turn at half

   /** The health at which the Likenesses are thrown: half, or three quarters of a red gate's fight. */
   private float half() {
      return this.phases() > 1 ? 0.75F : 0.5F;
   }

   @Override
   protected float floorHealth() {
      return this.likened ? super.floorHealth() : this.getMaxHealth() * this.half();
   }

   @Override
   protected void spent(ServerLevel level) {
      if (!this.likened) {
         this.likened = true;
         Holds.drop(this);
         this.flag(HOLDS, false);
         this.clearFloor();
         if (this.stage instanceof GateStage gate && gate.clear == GateRoll.Clear.HUNT) {
            // home, to the wheel: whoever hunts must follow
            GateD1Clay.bits(level, this, Blocks.CLAY, 60);
            gate.move(this, 0, 0, GateD1Place.CZ);
            this.setYRot(0);
            this.sound(SoundEvents.GRINDSTONE_USE, 3.0F, 0.5F);
            gate.say("home");
         }
         this.act(LIKENESS);
         return;
      }
      super.spent(level);
   }

   @Override
   protected boolean canReel() {
      return this.act() != LIKENESS && this.act() != SHED && super.canReel();
   }

   @Override
   protected boolean untouched(DamageSource source) {
      return this.act() == LIKENESS || super.untouched(source);
   }

   // ---------------------------------------------------------------- the clay

   @Override
   protected void always(ServerLevel level) {
      super.always(level);
      if (!this.isAlive() || this.asleep() || this.act() == WAKE) {
         return;
      }
      GateD1Fight f = this.village();
      if (!this.flag(CHINA)) {
         this.clay.tick(level, f, this.act() == TOP ? 6.0 : 1.0, this.likened ? 0.5F : 1.0F);
         if (this.clay.fired()) {
            this.baked++;
            if (this.baked >= BAKED && this.act() == REST) {
               this.act(SHED);
            }
         }
      }
      if (this.tickCount % 24 == 0) {
         this.sound(SoundEvents.GRINDSTONE_USE, 0.5F, 0.5F);
      }
      if (this.getDeltaMovement().horizontalDistanceSqr() > 0.002 && this.tickCount % 3 == 0) {
         level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.MUD.defaultBlockState()), this.getX(), this.getY() + 0.1, this.getZ(), 5, 0.9, 0.05, 0.9, 0.05);
      }
   }

   @Override
   public void baked(ServerLevel level) {
      this.baked = 0;
      Holds.drop(this);
      this.flag(HOLDS, false);
      GateD1Fight f = this.village();
      if (f != null) {
         f.look(1);
      }
      if (this.act() == RAISE || this.act() == KNEAD || this.act() == REST) {
         this.opened(30, false);
      }
   }

   @Override
   public void soaked(ServerLevel level) {
      GateD1Fight f = this.village();
      if (f != null) {
         f.look(0);
      }
   }

   /** A kiln breathes on the Potter: most of a baking, and the end of any patient work. In china the glaze crazes. */
   @Override
   public void breath(ServerLevel level) {
      if (!this.isAlive() || this.act() == TURN || this.act() == LIKENESS || this.act() == WAKE) {
         return;
      }
      if (this.flag(CHINA)) {
         this.sound(SoundEvents.GLASS_BREAK, 2.0F, 0.6F);
         Fx.shards(level, this.getX(), this.getY() + 2.6, this.getZ(), 40, 1.0, 0.4, 0xEEF6FF);
         this.setHealth(Math.max(1.0F, this.getHealth() - this.getMaxHealth() * 0.06F));
         this.release();
         this.opened(40, false);
         return;
      }
      this.clay.warm(level, 50);
      if (this.act() == RAISE || this.act() == KNEAD) {
         this.release();
         this.opened(40, false);
      }
   }

   private void release() {
      Holds.drop(this);
      this.flag(HOLDS, false);
      this.clearFloor();
   }

   @Override
   public boolean hurt(DamageSource source, float amount) {
      if (!this.level().isClientSide && this.act() != TURN && this.act() != LIKENESS && this.act() != WAKE && !this.flag(CHINA)) {
         amount = this.clay.takes(source, amount);
      }
      return super.hurt(source, amount);
   }

   @Override
   protected void parried(ServerPlayer player) {
      super.parried(player);
      this.parried = true;
   }

   /** Staggered with somebody on the wheel: the hands are empty then. */
   @Override
   protected void act(int act) {
      if (act != KNEAD && this.flag(HOLDS)) {
         this.flag(HOLDS, false);
      }
      super.act(act);
   }

   private void opened(int ticks, boolean giddy) {
      this.parried = false;
      this.open = ticks;
      this.flag(GIDDY, giddy);
      this.act(OPEN);
   }

   // ---------------------------------------------------------------- choosing

   @Override
   protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
      this.stalk(hunter, 3.6, 1.0);
      if (this.gap > 0) {
         return;
      }
      int now = this.tickCount;
      boolean sees = this.hasLineOfSight(hunter), wet = !this.clay.fired() && !this.flag(CHINA);
      if (wet && now > this.raises && distance > 5.0 && this.stage instanceof GateStage gate && gate.awake() + 2 <= gate.most()) {
         this.raises = now + 500;
         this.act(RAISE);
      } else if (this.flag(CHINA) && now > this.chimes && distance < 6.0) {
         this.chimes = now + 190;
         this.act(CHIME);
      } else if (this.likened && now > this.kneads && distance < 3.9 && Holds.can(hunter)) {
         this.kneads = now + 240;
         this.act(KNEAD);
      } else if (now > this.tops && distance > 5.5 && distance < 18.0 && sees) {
         this.tops = now + 200;
         this.act(TOP);
      } else if (now > this.thumbs && distance > 4.4 && distance < 24.0) {
         this.thumbs = now + 170;
         this.act(THUMBS);
      } else if (distance < 5.0) {
         this.act(WIRE);
      }
   }

   private void turn(ServerPlayer hunter, float speed) {
      if (hunter != null) {
         this.face(hunter.getX(), hunter.getZ(), speed);
      }
   }

   private void warn(ServerLevel level) {
      Vec3 at = this.ahead(1.2);
      Fx.shards(level, at.x, at.y + 2.4, at.z, 9, 0.3, 0.16, GateD1Clay.BLUE);
      this.sound(SoundEvents.AMETHYST_BLOCK_RESONATE, 1.6F, 1.6F);
   }

   // ---------------------------------------------------------------- what the Potter does

   @Override
   protected void strike(ServerLevel level, int act) {
      ServerPlayer hunter = this.nearest();
      switch (act) {
         case WIRE -> this.wire(level, hunter);
         case THUMBS -> this.thumbs(level, hunter);
         case TOP -> this.top(level, hunter);
         case RAISE -> this.raise(level);
         case SHED -> this.shed(level);
         case KNEAD -> this.knead(level, hunter);
         case LIKENESS -> this.likeness(level);
         case CHIME -> this.chime(level);
         case OPEN -> {
            this.getNavigation().stop();
            if (this.age >= this.open) {
               this.flag(GIDDY, false);
               this.done(10);
            }
         }
         default -> this.done(20);
      }
   }

   private void wire(ServerLevel level, ServerPlayer hunter) {
      if (this.age < 13) {
         this.turn(hunter, 7.0F);
      }
      if (this.age == 1) {
         this.warn(level);
         this.sound(SoundEvents.AMETHYST_BLOCK_RESONATE, 2.0F, 2.0F);
      }
      if (this.age < 16 && this.age % 3 == 0) {
         // where it will pass
         for (int i = -8; i <= 8; i++) {
            double a = Math.toRadians(this.getYRot() + i * 10);
            GateD1Clay.dust(level, new Vec3(this.getX() - Math.sin(a) * 5.2, this.getY() + 0.15, this.getZ() + Math.cos(a) * 5.2), i % 2 == 0 ? GateD1Clay.BLUE : GateD1Clay.WHITE, 1.2F);
         }
      }
      if (this.age == 16) {
         this.parried = false;
         int hit = GateD1Clay.strike(this, 5.2, 160, 1.0F, p -> {
            GateD1Clay.push(this, p, 1.0F);
            Wounds.add(p, Wounds.Kind.BLEED, this, 1);
         });
         Vec3 at = this.ahead(3.2);
         Fx.slash(level, at.x, at.y + 1.3, at.z, 3, 1.2, 0xBFEAFF);
         this.sound(SoundEvents.TRIDENT_RIPTIDE_1.value(), 1.0F, hit > 0 ? 1.3F : 1.7F);
         if (this.parried) {
            this.sound(SoundEvents.CHAIN_BREAK, 2.0F, 1.6F);
            this.opened(40, false);
            return;
         }
      }
      if (this.age >= 36) {
         this.done(16);
      }
   }

   private void thumbs(ServerLevel level, ServerPlayer hunter) {
      if (this.age < 40) {
         this.turn(hunter, 5.0F);
      }
      if (this.age == 1) {
         this.warn(level);
         this.sound(SoundEvents.HONEY_BLOCK_SLIDE, 2.0F, 0.4F);
      }
      if (this.age % APART == 4 && this.age < 4 + APART * 3 && this.stage != null) {
         for (ServerPlayer p : this.hunters(34)) {
            double x = p.getX(), y = this.getY(), z = p.getZ();
            this.stage.prop("thumb", this.stage.x(x), this.stage.y(y), this.stage.z(z), (float)Math.toDegrees(Math.atan2(x - this.getX(), this.getZ() - z)), 0).passing(THUMB + 26);
            this.mark(x, y, z, 1.9, THUMB, 1.1F, GateD1Clay.BLUE, () -> {
               level.playSound(null, x, y, z, SoundEvents.MUD_BREAK, net.minecraft.sounds.SoundSource.HOSTILE, 2.4F, 0.4F);
               level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.CLAY.defaultBlockState()), x, y + 0.2, z, 50, 1.4, 0.2, 1.4, 0.2);
            });
         }
      }
      if (this.age >= 4 + APART * 2 + THUMB + 24) {
         this.done(14);
      }
   }

   private void top(ServerLevel level, ServerPlayer hunter) {
      if (this.age < 17) {
         this.turn(hunter, 7.0F);
      }
      if (this.age < 24) {
         if (this.age == 1) {
            this.warn(level);
            this.struck.clear();
         }
         if (this.age % 4 == 1) {
            GateD1Clay.lane(level, this.position(), this.getYRot(), 17, 1.5);
            this.sound(SoundEvents.GRINDSTONE_USE, 1.4F, 0.6F + this.age * 0.05F);
         }
         return;
      }
      Vec3 to = this.ahead(1.0).subtract(this.position());
      this.setDeltaMovement(to.x * 0.82, this.onGround() ? -0.05 : -0.4, to.z * 0.82);
      this.hasImpulse = true;
      this.parried = false;
      for (ServerPlayer p : this.hunters(4.5)) {
         if (flat(this.getX(), this.getZ(), p) < 2.3 && this.struck.add(p.getUUID()) && Fight.hurt(p, this.damageSources().mobAttack(this), this.power(1.3F))) {
            GateD1Clay.push(this, p, 1.2F);
         }
      }
      if (this.age % 2 == 0) {
         level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.CLAY.defaultBlockState()), this.getX(), this.getY() + 0.4, this.getZ(), 10, 1.2, 0.3, 1.2, 0.2);
      }
      boolean wall = this.age > 26 && this.horizontalCollision;
      if (this.parried || wall || this.age >= 45) {
         this.setDeltaMovement(Vec3.ZERO);
         if (wall) {
            this.sound(SoundEvents.MACE_SMASH_GROUND_HEAVY, 1.6F, 0.6F);
         }
         this.opened(wall || this.parried ? 60 : 44, true);
      }
   }

   private void raise(ServerLevel level) {
      if (this.age == 1) {
         this.warn(level);
         this.sound(SoundEvents.MUD_PLACE, 2.0F, 0.4F);
      }
      if (this.age < 40) {
         if (this.age % 5 == 0) {
            for (int side = -1; side <= 1; side += 2) {
               Vec3 at = this.beside(side);
               circle(level, at.x, at.y + 0.15, at.z, 1.1, 0xA8BACE, 10);
               level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.CLAY.defaultBlockState()), at.x, at.y + 0.1, at.z, 8, 0.5, 0.1, 0.5, 0.05);
            }
            this.sound(SoundEvents.SLIME_BLOCK_STEP, 1.2F, 0.5F);
         }
         return;
      }
      if (this.age == 40 && this.stage instanceof GateStage gate) {
         GateD1Fight f = this.village();
         for (int side = -1; side <= 1; side += 2) {
            Vec3 at = this.beside(side);
            GateD1Folk made = gate.add(GateD1Fight.RAISED, GateD1.NEIGHBOUR.get(), gate.x(at.x), 0, gate.z(at.z), this.getYRot());
            if (made != null) {
               GateStage.worthless(made);
               made.flag(GateD1Folk.RISES, true);
               made.rouse();
            }
         }
         this.sound(SoundEvents.SLIME_BLOCK_BREAK, 2.0F, 0.4F);
      }
      if (this.age >= 54) {
         this.done(20);
      }
   }

   /** Level ground before one hand. */
   private Vec3 beside(int side) {
      double a = Math.toRadians(this.getYRot() + side * 42), x = this.getX() - Math.sin(a) * 3.2, z = this.getZ() + Math.cos(a) * 3.2;
      GateD1Fight f = this.village();
      if (f != null) {
         double[] free = f.place.near(f.stage.x(x), f.stage.z(z), 0.5);
         if (free != null) {
            return f.stage.world(free[0], 0, free[1]);
         }
      }
      return new Vec3(x, this.getY(), z);
   }

   private void shed(ServerLevel level) {
      if (this.age == 1) {
         this.warn(level);
         this.sound(SoundEvents.DECORATED_POT_HIT, 2.0F, 0.6F);
         this.markExactly(this.getX(), this.getY(), this.getZ(), 5.0, 25, 1.3F, GateD1Clay.BLUE, null);
      }
      if (this.age < 26 && this.age % 5 == 0) {
         this.sound(SoundEvents.DECORATED_POT_HIT, 1.6F, 0.7F + this.age * 0.03F);
         Fx.shards(level, this.getX(), this.getY() + 2, this.getZ(), 8, 0.9, 0.2, 0xFFF0D0);
      }
      if (this.age == 26) {
         this.sound(SoundEvents.DECORATED_POT_SHATTER, 3.0F, 0.5F);
         GateD1Clay.bits(level, this, Blocks.TERRACOTTA, 120);
         this.clay.soak(level);
      }
      if (this.age >= 56) {
         this.done(14);
      }
   }

   private void knead(ServerLevel level, ServerPlayer hunter) {
      if (this.age < 15) {
         this.turn(hunter, 7.0F);
      }
      if (this.age == 1) {
         this.warn(level);
         this.sound(SoundEvents.SLIME_BLOCK_PLACE, 2.0F, 0.4F);
      }
      if (this.age == 18) {
         this.parried = false;
         ServerPlayer[] got = new ServerPlayer[1];
         GateD1Clay.strike(this, 4.0, 90, 0.5F, p -> got[0] = got[0] == null ? p : got[0]);
         if (this.parried) {
            this.opened(40, false);
            return;
         }
         if (got[0] != null && Holds.seize(this, got[0], 30, 1.7, 0.7, p -> {
            this.flag(HOLDS, false);
            Holds.toss(this, p, 8.0, this.power(0.5F));
            this.sound(SoundEvents.PLAYER_ATTACK_KNOCKBACK, 2.0F, 0.5F);
         })) {
            this.flag(HOLDS, true);
            this.sound(SoundEvents.HONEY_BLOCK_PLACE, 2.0F, 0.4F);
         }
      }
      if (this.flag(HOLDS)) {
         if (Holds.of(this) == null) {
            this.flag(HOLDS, false);
            this.opened(40, false);
            return;
         }
         if (this.age % 6 == 0) {
            this.sound(SoundEvents.GRINDSTONE_USE, 1.4F, 1.2F);
            Vec3 at = this.ahead(1.7);
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.CLAY.defaultBlockState()), at.x, at.y + 0.9, at.z, 12, 0.4, 0.3, 0.4, 0.15);
         }
      } else if (this.age >= 54) {
         this.done(16);
      }
   }

   private void likeness(ServerLevel level) {
      if (this.age == 1) {
         this.sound(SoundEvents.GRINDSTONE_USE, 3.0F, 1.4F);
         for (ServerPlayer p : this.hunters(7)) {
            Fight.throwBack(p, this.getX(), this.getZ(), 6.0, 0.4);
         }
         if (this.stage instanceof GateStage gate) {
            gate.say("likeness");
         }
      }
      if (this.age < 60 && this.age % 4 == 0) {
         Vec3 at = this.ahead(2.6);
         level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.CLAY.defaultBlockState()), at.x, at.y + this.age / 30.0, at.z, 8, 0.4, 0.2, 0.4, 0.1);
         this.sound(SoundEvents.SLIME_BLOCK_STEP, 1.2F, 0.7F + this.age * 0.01F);
      }
      if (this.age == 60 && this.stage instanceof GateStage gate) {
         int i = 0;
         for (ServerPlayer p : gate.hunters()) {
            Vec3 way = p.position().subtract(this.position()).multiply(1, 0, 1).normalize();
            Vec3 at = this.position().add(way.scale(3.0));
            GateD1Fight f = this.village();
            double[] free = f == null ? null : f.place.near(gate.x(at.x) + i * 0.3, gate.z(at.z), 0.5);
            GateD1Folk.Likeness made = gate.add(GateD1Fight.RAISED, GateD1.LIKENESS.get(), free == null ? gate.x(at.x) : free[0], 0, free == null ? gate.z(at.z) : free[1], GateD1Fight.yaw(way.x, way.z));
            if (made != null) {
               GateStage.worthless(made);
               made.of(p);
               made.rouse();
            }
            i++;
         }
         this.sound(SoundEvents.SLIME_BLOCK_BREAK, 2.0F, 0.6F);
      }
      if (this.age >= 90) {
         this.done(20);
      }
   }

   // ---------------------------------------------------------------- china, in a red gate

   @Override
   protected void turning(ServerLevel level, int phase) {
      GateD1Fight f = this.village();
      if (this.age == 1) {
         this.release();
         this.sound(SoundEvents.BLAZE_SHOOT, 3.0F, 0.4F);
         for (ServerPlayer p : this.hunters(8)) {
            Fight.throwBack(p, this.getX(), this.getZ(), 7.0, 0.4);
         }
         if (f != null) {
            f.breatheAll();
         }
      }
      if (this.age < 60 && this.age % 3 == 0) {
         level.sendParticles(ParticleTypes.FLAME, this.getX(), this.getY() + 2, this.getZ(), 24, 1.2, 1.6, 1.2, 0.03);
      }
      if (this.age == 60) {
         this.clay.soak(level);
         this.flag(CHINA, true);
         var speed = this.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED);
         if (speed != null) {
            speed.setBaseValue(speed.getBaseValue() * 1.2);
         }
         this.sound(SoundEvents.AMETHYST_CLUSTER_PLACE, 4.0F, 0.5F);
         this.sound(SoundEvents.GLASS_PLACE, 4.0F, 0.5F);
         Fx.shards(level, this.getX(), this.getY() + 3, this.getZ(), 60, 1.2, 0.6, 0xEEF6FF);
         Fx.ring(level, this.getX(), this.getY() + 0.3, this.getZ(), 0xEEF6FF);
         if (this.stage instanceof GateStage gate) {
            gate.say("china");
         }
      }
   }

   /** A flick against its own belly: first the ring near by, then the one outside it. */
   private void chime(ServerLevel level) {
      if (this.age == 1) {
         this.warn(level);
         this.markExactly(this.getX(), this.getY(), this.getZ(), 4.3, 24, 1.1F, GateD1Clay.BLUE, () -> this.sound(SoundEvents.BELL_BLOCK, 3.0F, 1.6F));
      }
      if (this.age > 14 && this.age < 40 && this.age % 3 == 0) {
         circle(level, this.getX(), this.getY() + 0.15, this.getZ(), 5.0, GateD1Clay.WHITE, 24);
         circle(level, this.getX(), this.getY() + 0.15, this.getZ(), 9.0, GateD1Clay.BLUE, 42);
      }
      if (this.age == 40) {
         this.sound(SoundEvents.BELL_BLOCK, 3.0F, 2.0F);
         for (int i = 0; i < 26; i++) {
            double a = i * Math.PI / 13;
            Fx.shards(level, this.getX() + Math.cos(a) * 7, this.getY() + 0.5, this.getZ() + Math.sin(a) * 7, 3, 0.5, 0.3, 0xEEF6FF);
         }
         for (ServerPlayer p : this.hunters(10)) {
            double d = flat(this.getX(), this.getZ(), p);
            if (d >= 5.0 && d <= 9.0 && p.getY() < this.getY() + 1.2 && this.burnt(p, 1.1F)) {
               Fight.throwBack(p, this.getX(), this.getZ(), this.throwing(), 0.4);
            }
         }
      }
      if (this.age >= 66) {
         this.done(14);
      }
   }

   // ---------------------------------------------------------------- the end

   @Override
   public void die(DamageSource source) {
      super.die(source);
      Holds.drop(this);
      this.sound(SoundEvents.DECORATED_POT_BREAK, 3.0F, 0.4F);
      this.sound(SoundEvents.GRINDSTONE_USE, 3.0F, 0.5F);
   }

   /** The ending plays it: the Potter runs down as the wheel does, and is brought back to the middle. */
   @Override
   protected void tickDeath() {
      this.deathTime++;
      if (this.level() instanceof ServerLevel && this.deathTime >= this.dying()) {
         this.remove(RemovalReason.KILLED);
      }
   }
}
