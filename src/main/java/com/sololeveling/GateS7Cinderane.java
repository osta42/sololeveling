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
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Cinderane, Lord of gate s7 (docs/gates/s7-burning-minute.md, section 5): the bird of fire over the city. He dies three times, and
 * each time the whole city burns on for one second ({@link GateS7#second}). Whenever he is spent the coal in his breast is bare.
 */
public final class GateS7Cinderane extends GateLord {
   public static final int BEAK = FIRST, TALON = FIRST + 1, WINGS = FIRST + 2, BREATH = FIRST + 3, QUILLS = FIRST + 4, DRAG = FIRST + 5, STOOP = FIRST + 6, SECOND = FIRST + 7, BRAND = FIRST + 8, DRAUGHT = FIRST + 9, SPENT = FIRST + 10;
   /** Flags: the coal is bare; he is in the air. */
   public static final int OPEN = 0, FLIES = 1;
   /** Ticks: his first landing; the blows; his death and when he gets up again. */
   public static final int LANDS = 56, BEAKS = 20, TALONS = 24, HELD = 60, RECALL = 60, DRAGS = 30, STOOPS = 56, SECONDS = 44, BRANDS = 70, BURSTS = 48, FALLS = 30, PASSES = 34, RISES = 70;
   private static final float BARE = 1.5F;
   static final double INNER = 4.4, OUTER = 13.0, SHARED = 5.0;
   private ServerPlayer mark, branded;
   private final Set<UUID> hit = new HashSet<>();
   private final List<FloorProp> quills = new ArrayList<>();
   private FloorProp brand, ring;
   private int last, breathed = -200, quilled = -200, dragged = -200, stooped = -300, cried = -300, brandedAt = -400, drew = -300, spent = 50, left;
   private Vec3 from, to;
   private float yaw;

   public GateS7Cinderane(EntityType<? extends GateS7Cinderane> type, Level level) {
      super(type, level, BossEvent.BossBarColor.RED);
   }

   @Override
   public String shape() {
      return "cinderane";
   }

   private GateStage gate() {
      return this.stage instanceof GateStage gate ? gate : null;
   }

   private GateS7 place(GateStage gate) {
      return (GateS7)gate.gate;
   }

   @Override
   protected int waking() {
      return 92;
   }

   @Override
   protected int turns() {
      return 124;
   }

   @Override
   protected int dying() {
      return 60;
   }

   @Override
   protected double throwing() {
      return 6.0;
   }

   @Override
   protected void woken(ServerLevel level) {
      GateStage gate = this.gate();
      if (gate != null) {
         GateS7.mark(gate, this, this.position(), 6.0, LANDS, 0.5F, () -> {
            this.sound(SoundEvents.GENERIC_EXPLODE.value(), 2.4F, 0.6F);
            this.sound(SoundEvents.ENDER_DRAGON_GROWL, 4.0F, 1.3F);
         });
      }
   }

   @Override
   protected void always(ServerLevel level) {
      super.always(level);
      if (this.act() < FIRST && this.act() != TURN) {
         this.flag(OPEN, false);
         this.flag(FLIES, false);
      }
      boolean flies = this.flag(FLIES);
      this.noPhysics = flies;
      this.setNoGravity(flies);
      if (flies) {
         this.fallDistance = 0.0F;
      }
      this.brand(level);
   }

   // ---------------------------------------------------------------- moving

   private void rest() {
      this.getNavigation().stop();
      this.setDeltaMovement(0.0, this.isNoGravity() ? 0.0 : Math.min(0.0, this.getDeltaMovement().y), 0.0);
   }

   private void aim(float turn) {
      if (turn > 0 && this.mark != null && this.mark.isAlive()) {
         this.face(this.mark.getX(), this.mark.getZ(), turn);
      }
      this.rest();
   }

   private boolean go(double blocks) {
      Vec3 ahead = this.ahead(1.0).subtract(this.position());
      return GateS7Kin.drift(this, this.stage, ahead.x * blocks, ahead.z * blocks, 1.8, 1.6);
   }

   private void fly(Vec3 to) {
      this.getNavigation().stop();
      this.setDeltaMovement(Vec3.ZERO);
      this.setPos(to);
   }

   private static double ease(double t) {
      t = Math.clamp(t, 0.0, 1.0);
      return t * t * (3 - 2 * t);
   }

   /** Firm ground near there, for all of him. */
   private Vec3 landing(GateStage gate, Vec3 at) {
      double x = gate.x(at.x), z = gate.z(at.z);
      for (double r = 0; r <= 16; r += 2) {
         for (int k = 0; k < 8; k++) {
            double px = x + Math.cos(Math.PI * k / 4) * r, pz = z + Math.sin(Math.PI * k / 4) * r;
            if (GateS7.firm(gate, px, pz, 2.2)) {
               return gate.world(px, GateS7.ground(gate, px, pz), pz);
            }
         }
      }
      return gate.world(0, GateS7Ground.HIGH, GateS7Ground.PZ);
   }

   /** The nearest place where he can lie while this second goes by. */
   private Vec3 spared(GateStage gate, int second) {
      double x = gate.x(this.getX()), z = gate.z(this.getZ());
      for (double r = 0; r <= 40; r += 1.5) {
         for (int k = 0; k < 16; k++) {
            double px = x + Math.cos(Math.PI * k / 8) * r, pz = z + Math.sin(Math.PI * k / 8) * r;
            if (GateS7.spared(gate, px, pz, second)) {
               return gate.world(px, GateS7.ground(gate, px, pz), pz);
            }
         }
      }
      return gate.world(0, GateS7Ground.HIGH, GateS7Ground.PZ);
   }

   // ---------------------------------------------------------------- what he does next

   @Override
   protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
      GateStage gate = this.gate();
      if (gate == null) {
         return;
      }
      this.mark = hunter;
      int next = this.gap > 0 ? 0 : this.choose(gate, hunter, distance, this.phase());
      if (next == 0) {
         this.stalk(hunter, 5.2, 1.0);
      } else {
         this.begin(next);
      }
   }

   private void begin(int act) {
      this.last = act;
      this.hit.clear();
      this.act(act);
   }

   /** He is spent: he stands bent over his own coal. */
   private void spent(int ticks) {
      this.spent = ticks;
      this.begin(SPENT);
   }

   private boolean rested(int since, int ticks) {
      return this.tickCount - since > ticks;
   }

   private static boolean square(GateStage gate, double wx, double wz) {
      return Math.hypot(gate.x(wx), gate.z(wz) - GateS7Ground.PZ) < GateS7Ground.PR + 1;
   }

   private int choose(GateStage gate, ServerPlayer hunter, double distance, int phase) {
      var random = this.getRandom();
      if (distance > 26.0 || Math.abs(hunter.getY() - this.getY()) > 5.0 || !square(gate, hunter.getX(), hunter.getZ()) && this.rested(this.stooped, 160)) {
         this.stooped = this.tickCount;
         return STOOP;
      }
      if (phase >= 2 && this.rested(this.cried, 420) && square(gate, hunter.getX(), hunter.getZ())) {
         this.cried = this.tickCount;
         return SECOND;
      }
      if (phase >= 3 && this.rested(this.brandedAt, 460) && this.left <= 0) {
         this.brandedAt = this.tickCount;
         return BRAND;
      }
      if (phase >= 3 && this.rested(this.drew, 380) && distance < 12.0) {
         this.drew = this.tickCount;
         return DRAUGHT;
      }
      if (phase >= 2 && this.rested(this.stooped, 360) && random.nextInt(3) == 0) {
         this.stooped = this.tickCount;
         return STOOP;
      }
      if (this.rested(this.quilled, 280) && random.nextInt(3) == 0) {
         this.quilled = this.tickCount;
         return QUILLS;
      }
      if (distance > 7.0 && this.rested(this.dragged, 260) && random.nextInt(2) == 0) {
         this.dragged = this.tickCount;
         return DRAG;
      }
      if (distance < 13.0 && this.rested(this.breathed, 240) && random.nextInt(3) == 0) {
         this.breathed = this.tickCount;
         return BREATH;
      }
      if (distance < 8.0) {
         return this.last != WINGS && random.nextInt(2) == 0 ? WINGS : this.last != TALON && random.nextInt(3) == 0 ? TALON : BEAK;
      }
      return distance < 12.0 && this.last != TALON ? TALON : 0;
   }

   // ---------------------------------------------------------------- the blows

   @Override
   protected void strike(ServerLevel level, int act) {
      GateStage gate = this.gate();
      if (gate == null) {
         this.done(20);
         return;
      }
      switch (act) {
         case BEAK -> {
            this.aim(this.age < 14 ? 9.0F : 0.0F);
            if (this.age == 3) {
               this.sound(SoundEvents.PHANTOM_AMBIENT, 2.4F, 0.4F);
            }
            if (this.age > 14 && this.age <= BEAKS && (this.mark == null || flat(this.getX(), this.getZ(), this.mark) > 4.0)) {
               this.go(0.4);
            }
            if (this.age == BEAKS) {
               GateS7Kin.strip(this, this.position(), this.getYRot(), 8.0, 3.0, 1.0F, this.hit);
               this.sound(SoundEvents.ANVIL_LAND, 1.0F, 1.3F);
               Vec3 at = this.ahead(6.0);
               Fx.shards(level, at.x, at.y + 0.4, at.z, 12, 0.5, 0.3, GateS7.FIRE);
            }
            if (this.age >= 38) {
               this.done(12);
            }
         }
         case TALON -> this.talon(level, gate);
         case WINGS -> {
            this.aim(this.age < 12 || this.age > 20 && this.age < 28 ? 8.0F : 0.0F);
            if (this.age == 4 || this.age == 21) {
               this.sound(SoundEvents.ENDER_DRAGON_FLAP, 2.4F, 0.6F);
            }
            if (this.age == 18 || this.age == 34) {
               this.swing(8.5, 160.0F, this.age == 18 ? 0.8F : 1.0F);
               Vec3 at = this.ahead(4.6);
               Fx.slash(level, at.x, at.y + 1.2, at.z, 6, 1.6, GateS7.FIRE);
               this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 2.4F, 0.4F);
            }
            if (this.age >= 52) {
               this.done(14);
            }
         }
         case BREATH -> this.breath(level, gate);
         case QUILLS -> this.quills(gate);
         case DRAG -> this.drag(level, gate);
         case STOOP -> this.stoop(level, gate);
         case SECOND -> this.cry(gate);
         case BRAND -> {
            this.aim(6.0F);
            if (this.age == 12) {
               ServerPlayer hunter = this.far(gate);
               if (hunter != null) {
                  this.branded = hunter;
                  this.left = BRANDS;
                  this.brand = gate.prop("brand", gate.x(hunter.getX()), gate.y(hunter.getY()), gate.z(hunter.getZ()), 0, 0).passing(BRANDS + 4);
                  this.ring = gate.prop("mark", gate.x(hunter.getX()), gate.y(hunter.getY()) + 0.08, gate.z(hunter.getZ()), 0, BRANDS).size((float)SHARED).passing(BRANDS + 4);
               }
               this.sound(SoundEvents.PHANTOM_AMBIENT, 3.0F, 1.4F);
            }
            if (this.age >= 26) {
               this.done(10);
            }
         }
         case DRAUGHT -> this.draught(level, gate);
         case SPENT -> {
            this.rest();
            this.flag(OPEN, true);
            if (this.age % 9 == 1) {
               this.sound(SoundEvents.FIRE_EXTINGUISH, 0.6F, 0.6F);
            }
            if (this.age >= this.spent) {
               this.flag(OPEN, false);
               this.done(14);
            }
         }
         default -> this.done(20);
      }
   }

   /** Whoever is farthest off: the brand should have a way to go. */
   private ServerPlayer far(GateStage gate) {
      ServerPlayer best = null;
      double most = -1;
      for (ServerPlayer player : gate.hunters()) {
         double far = flat(this.getX(), this.getZ(), player);
         if (far > most) {
            most = far;
            best = player;
         }
      }
      return best;
   }

   /** A hop onto a ring. */
   private void talon(ServerLevel level, GateStage gate) {
      if (this.age == 1) {
         this.to = null;
         this.sound(SoundEvents.ENDER_DRAGON_FLAP, 2.0F, 0.8F);
      }
      if (this.age < 8) {
         this.aim(12.0F);
         return;
      }
      if (this.age == 8) {
         Vec3 at = this.mark == null ? this.ahead(6.0) : this.mark.position();
         Vec3 way = at.subtract(this.position()).multiply(1, 0, 1);
         at = way.length() > 12 ? this.position().add(way.normalize().scale(12)) : at;
         this.from = this.position();
         this.to = this.landing(gate, at);
         this.flag(FLIES, true);
         GateS7.mark(gate, this, this.to, 3.6, TALONS - 8, 1.3F, () -> {
            this.sound(SoundEvents.RAVAGER_STEP, 3.0F, 0.5F);
            for (ServerPlayer player : this.hunters(8.0)) {
               if (flat(this.to.x, this.to.z, player) < 3.6 && Math.abs(player.getY() - this.to.y) < 2.0) {
                  Wounds.add(player, Wounds.Kind.BLEED, this, 1);
               }
            }
         });
      }
      if (this.from == null || this.to == null) {
         this.done(20);
         return;
      }
      if (this.age <= TALONS) {
         double t = (this.age - 8) / (double)(TALONS - 8);
         this.fly(this.from.lerp(this.to, ease(t)).add(0, Math.sin(t * Math.PI) * 3.4, 0));
         return;
      }
      this.fly(this.to);
      this.flag(FLIES, false);
      this.spent(34);
   }

   /** Where his breath points now, in degrees from where he looks, or -99 while there is none. */
   public static float points(float t) {
      return t < 22 || t > 50 ? -99 : -52 + 104 * (t - 22) / 28;
   }

   /** What he breathes hangs there as sparks. All of it is fire at once. */
   private void breath(ServerLevel level, GateStage gate) {
      this.aim(this.age < 16 ? 7.0F : 0.0F);
      if (this.age == 2) {
         this.sound(SoundEvents.BREEZE_INHALE, 3.0F, 0.5F);
      }
      for (int i = 0; i < 5; i++) {
         if (this.age == 23 + i * 6) {
            float at = this.getYRot() - 46.0F + 23.0F * i;
            double a = Math.toRadians(at);
            GateS7.strip(gate, this.position().add(-Math.sin(a) * 8.0, 0, Math.cos(a) * 8.0), at, 6.0, 3.6, HELD - this.age);
            this.sound(SoundEvents.AMETHYST_BLOCK_CHIME, 2.4F, 0.6F + 0.12F * i);
         }
      }
      float now = points(this.age);
      if (now > -90 && this.age % 2 == 0) {
         double a = Math.toRadians(this.getYRot() + now);
         for (int i = 0; i < 6; i++) {
            double d = 3 + 10 * level.random.nextDouble();
            Fx.motes(level, this.getX() - Math.sin(a) * d, this.getY() + 0.6 + level.random.nextDouble() * 2.4, this.getZ() + Math.cos(a) * d, 1, 0.4, 0.01, GateS7.WARN);
         }
      }
      if (this.age == HELD) {
         this.sound(SoundEvents.FIRECHARGE_USE, 4.0F, 0.5F);
         this.sound(SoundEvents.GENERIC_EXPLODE.value(), 1.6F, 0.9F);
         Vec3 mouth = this.position().add(0, 2.0, 0);
         for (ServerPlayer player : this.hunters(20.0)) {
            double far = flat(this.getX(), this.getZ(), player);
            if (far < 2.4 || far > 14.2 || this.off(player) > 58.0F || Math.abs(player.getY() - this.getY()) > 3.5 || GateS7.behind(gate, mouth, player.position().add(0, 1.0, 0))) {
               continue;
            }
            if (Fight.hurt(player, Fight.area(this), this.power(1.3F))) {
               Wounds.add(player, Wounds.Kind.BURN, this, 2);
            }
         }
      }
      if (this.age >= HELD + 8) {
         this.spent(30);
      }
   }

   /** Three feathers for each hunter. They come down standing, and then they want to go home. */
   private void quills(GateStage gate) {
      this.aim(this.age < 20 ? 7.0F : 0.0F);
      if (this.age == 1) {
         this.quills.clear();
         this.sound(SoundEvents.ENDER_DRAGON_FLAP, 2.4F, 1.1F);
      }
      if (this.age == 10) {
         int many = 0;
         for (ServerPlayer player : gate.hunters()) {
            if (many++ >= 4 || flat(this.getX(), this.getZ(), player) > 30.0) {
               continue;
            }
            double turn = this.getRandom().nextDouble() * Math.PI * 2;
            for (int i = 0; i < 3; i++) {
               double r = i == 0 ? 0 : 3.4;
               Vec3 at = player.position().add(Math.cos(turn + i * 2.2) * r, 0, Math.sin(turn + i * 2.2) * r);
               if (GateS7.ground(gate, gate.x(at.x), gate.z(at.z)) < -90) {
                  continue;
               }
               GateS7.mark(gate, this, at, 1.5, 16, 0.6F, () -> {
                  if (this.act() == QUILLS) {
                     double top = GateS7.ground(gate, gate.x(at.x), gate.z(at.z));
                     this.quills.add(gate.prop("quill", gate.x(at.x), top > -90 ? top : gate.y(at.y), gate.z(at.z), this.getRandom().nextFloat() * 360.0F, 0).passing(60));
                     gate.sound(SoundEvents.TRIDENT_HIT_GROUND, gate.x(at.x), gate.y(at.y), gate.z(at.z), 1.4F, 0.7F);
                  }
               });
            }
         }
      }
      if (this.age == RECALL - 18) {
         this.sound(SoundEvents.PHANTOM_AMBIENT, 3.0F, 0.8F);
         for (FloorProp quill : this.quills) {
            GateS7.lane(gate, quill.position(), this.home(quill), Math.max(2.0, quill.position().subtract(this.position()).horizontalDistance()), 1.4, 18);
         }
      }
      if (this.age == RECALL) {
         this.hit.clear();
         for (FloorProp quill : this.quills) {
            GateS7Kin.strip(this, quill.position(), this.home(quill), quill.position().subtract(this.position()).horizontalDistance(), 1.4, 0.8F, this.hit);
            quill.state(1);
            quill.passing(8);
         }
         this.quills.clear();
         this.sound(SoundEvents.TRIDENT_RETURN, 3.0F, 0.6F);
      }
      if (this.age >= RECALL + 14) {
         this.done(14);
      }
   }

   private float home(FloorProp quill) {
      return (float)(Mth.atan2(this.getZ() - quill.getZ(), this.getX() - quill.getX()) * Mth.RAD_TO_DEG) - 90.0F;
   }

   /** Across the square with both wings on the ground. A flame of glass in the way stops him, and hurts him more than us. */
   private void drag(ServerLevel level, GateStage gate) {
      if (this.age <= DRAGS) {
         this.aim(this.age < 12 ? 10.0F : 0.0F);
         if (this.age == 2) {
            this.sound(SoundEvents.RAVAGER_ROAR, 2.0F, 1.3F);
         }
         if (this.age == 12) {
            GateS7.lane(gate, this.position(), this.getYRot(), 24.0, 6.0, DRAGS - 12);
         }
         return;
      }
      if (this.age <= DRAGS + 15) {
         Vec3 ahead = this.ahead(2.6);
         if (this.place(gate).shatter(gate, gate.x(ahead.x), gate.z(ahead.z))) {
            this.sound(SoundEvents.ENDER_DRAGON_HURT, 3.0F, 1.2F);
            this.spent(60);
            return;
         }
         boolean went = this.go(1.6);
         GateS7Kin.strip(this, this.position(), this.getYRot(), 2.6, 6.0, 1.4F, this.hit);
         if (this.age % 2 == 0) {
            Fx.shards(level, this.getX(), this.getY() + 0.4, this.getZ(), 10, 2.4, 0.25, GateS7.FIRE);
         }
         if (this.age % 4 == 0) {
            this.sound(SoundEvents.RAVAGER_STEP, 2.4F, 0.6F);
         }
         if (went) {
            return;
         }
      }
      this.spent(36);
   }

   /** Up out of sight, and down again on whom he had in mind. */
   private void stoop(ServerLevel level, GateStage gate) {
      if (this.age == 1) {
         this.flag(FLIES, true);
         this.from = this.position();
         this.to = null;
         this.sound(SoundEvents.ENDER_DRAGON_FLAP, 4.0F, 0.6F);
      }
      if (this.from == null) {
         this.from = this.position();
      }
      if (this.age <= 20) {
         this.fly(this.from.add(0, 46 * Math.pow(this.age / 20.0, 2), 0));
         return;
      }
      ServerPlayer hunter = this.mark != null && this.mark.isAlive() ? this.mark : this.nearest();
      if (this.age < 34 && hunter != null) {
         // nothing stands on the ground yet; sparks run after them
         for (int i = 0; i < 8; i++) {
            double a = Math.PI * i / 4 + this.age * 0.2;
            Fx.motes(level, hunter.getX() + Math.cos(a) * 2.4, hunter.getY() + 0.3, hunter.getZ() + Math.sin(a) * 2.4, 1, 0.05, 0.0, GateS7.WARN);
         }
         if (this.age % 5 == 0) {
            level.playSound(null, hunter.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, net.minecraft.sounds.SoundSource.HOSTILE, 2.0F, 0.5F + this.age * 0.02F);
         }
      }
      if (this.age == 34) {
         this.to = this.landing(gate, hunter == null ? this.from : hunter.position());
         this.sound(SoundEvents.PHANTOM_SWOOP, 6.0F, 0.4F);
         GateS7.mark(gate, this, this.to, 5.0, STOOPS - 34, 1.5F, () -> {
            this.sound(SoundEvents.GENERIC_EXPLODE.value(), 3.0F, 0.6F);
            level.sendParticles(ParticleTypes.FLAME, this.to.x, this.to.y + 0.4, this.to.z, 60, 2.4, 0.3, 2.4, 0.12);
         });
      }
      if (this.to == null) {
         this.fly(this.from.add(0, 46, 0));
         return;
      }
      if (this.age <= STOOPS) {
         double t = Math.clamp((this.age - 44) / (double)(STOOPS - 44), 0.0, 1.0);
         this.fly(this.to.add(0, 46 * (1 - t * t), 0));
         return;
      }
      this.fly(this.to);
      this.flag(FLIES, false);
      this.spent(50);
   }

   /** The fire has a second of its own: strips across the square, with room between them. */
   private void cry(GateStage gate) {
      this.aim(this.age < 10 ? 6.0F : 0.0F);
      if (this.age == 2) {
         this.sound(SoundEvents.ENDER_DRAGON_GROWL, 5.0F, 1.6F);
      }
      int many = gate.red ? 4 : 3;
      if (this.age == 8) {
         this.yaw = this.getRandom().nextInt(4) * 45.0F;
         double apart = 44.0 / many, shift = (this.getRandom().nextDouble() - 0.5) * 5.0;
         this.from = new Vec3(apart, shift, 0);
         for (int i = 0; i < many; i++) {
            double off = (i - (many - 1) / 2.0) * apart + shift, half = Math.sqrt(Math.max(9, 25.0 * 25.0 - off * off)), a = Math.toRadians(this.yaw);
            GateS7.strip(gate, gate.world(Math.cos(a) * off, GateS7Ground.HIGH, GateS7Ground.PZ + Math.sin(a) * off), this.yaw, half, 5.0, SECONDS - 8);
         }
      }
      if (this.age == SECONDS && this.from != null) {
         this.sound(SoundEvents.FIRECHARGE_USE, 5.0F, 0.4F);
         double a = Math.toRadians(this.yaw);
         for (ServerPlayer player : gate.hunters()) {
            double x = gate.x(player.getX()), z = gate.z(player.getZ()) - GateS7Ground.PZ, off = x * Math.cos(a) + z * Math.sin(a);
            if (Math.hypot(x, z) > 27 || gate.y(player.getY()) > GateS7Ground.HIGH + 3) {
               continue;
            }
            for (int i = 0; i < many; i++) {
               if (Math.abs(off - (i - (many - 1) / 2.0) * this.from.x - this.from.y) < 2.7) {
                  if (Fight.hurt(player, Fight.area(this), this.power(1.4F))) {
                     Wounds.add(player, Wounds.Kind.BURN, this, 1);
                  }
                  break;
               }
            }
         }
      }
      if (this.age >= SECONDS + 22) {
         this.done(16);
      }
   }

   /** The spark over one hunter goes with them while he fights on. What it does is shared by all who stand by. */
   private void brand(ServerLevel level) {
      GateStage gate = this.gate();
      if (this.left <= 0 || gate == null) {
         return;
      }
      this.left--;
      if (this.branded == null || !this.branded.isAlive() || this.branded.isRemoved() || this.act() == TURN || gate.won) {
         this.left = 0;
         for (FloorProp prop : new FloorProp[]{this.brand, this.ring}) {
            if (prop != null) {
               prop.passing(1);
            }
         }
         return;
      }
      Vec3 at = this.branded.position();
      double top = GateS7.ground(gate, gate.x(at.x), gate.z(at.z)), y = top > -90 ? gate.world(0, top, 0).y : at.y;
      this.brand.setPos(at.x, at.y, at.z);
      this.ring.setPos(at.x, y + 0.08, at.z);
      if (this.left % 10 == 0) {
         level.playSound(null, this.branded.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, net.minecraft.sounds.SoundSource.HOSTILE, 2.4F, 2.0F - this.left * 0.018F);
      }
      if (this.left == 0) {
         List<ServerPlayer> by = new ArrayList<>();
         for (ServerPlayer player : gate.hunters()) {
            if (player == this.branded || flat(at.x, at.z, player) < SHARED && Math.abs(player.getY() - at.y) < 3.0) {
               by.add(player);
            }
         }
         float share = Math.min(1.2F, 2.4F / Math.max(1, by.size()));
         for (ServerPlayer player : by) {
            Fight.hurt(player, Fight.area(this), this.power(share));
         }
         Fx.ring(level, at.x, y + 0.2, at.z, GateS7.FIRE);
         level.sendParticles(ParticleTypes.FLAME, at.x, y + 0.8, at.z, 60, 2.2, 0.6, 2.2, 0.1);
         gate.sound(SoundEvents.FIRECHARGE_USE, gate.x(at.x), gate.y(at.y), gate.z(at.z), 3.0F, 0.6F);
      }
   }

   /** He draws everything in. The only place that does not burn is right beside him. */
   private void draught(ServerLevel level, GateStage gate) {
      this.aim(0.0F);
      if (this.age == 1) {
         this.sound(SoundEvents.BREEZE_INHALE, 4.0F, 0.4F);
         gate.prop("mark", gate.x(this.getX()), gate.y(this.getY()) + 0.06, gate.z(this.getZ()), 0, BURSTS).size((float)OUTER).passing(BURSTS + 4);
         gate.prop("mark", gate.x(this.getX()), gate.y(this.getY()) + 0.08, gate.z(this.getZ()), 0, 1).size((float)INNER).passing(BURSTS + 4);
      }
      if (this.age > 10 && this.age < BURSTS - 2 && this.age % 2 == 0) {
         for (int i = 0; i < 4; i++) {
            double a = level.random.nextDouble() * Math.PI * 2, d = 6 + 7 * level.random.nextDouble();
            level.sendParticles(ParticleTypes.FLAME, this.getX() + Math.cos(a) * d, this.getY() + 0.5 + level.random.nextDouble(), this.getZ() + Math.sin(a) * d, 0, -Math.cos(a), 0.05, -Math.sin(a), 0.4);
         }
      }
      if (this.age > 12 && this.age < BURSTS - 4 && this.age % 6 == 0) {
         for (ServerPlayer player : this.hunters(18.0)) {
            double far = flat(this.getX(), this.getZ(), player);
            if (far > 4.0 && far < 15.0 && !player.isCrouching()) {
               Fight.fling(player, this.position(), 0.32);
            }
         }
      }
      if (this.age == BURSTS) {
         this.sound(SoundEvents.GENERIC_EXPLODE.value(), 4.0F, 0.5F);
         this.sound(SoundEvents.FIRECHARGE_USE, 4.0F, 0.4F);
         for (int i = 0; i < 40; i++) {
            double a = Math.PI * i / 20;
            level.sendParticles(ParticleTypes.FLAME, this.getX() + Math.cos(a) * 5, this.getY() + 0.5, this.getZ() + Math.sin(a) * 5, 0, Math.cos(a), 0.1, Math.sin(a), 0.7);
         }
         for (ServerPlayer player : this.hunters(18.0)) {
            double far = flat(this.getX(), this.getZ(), player);
            if (far > INNER && far < OUTER + 0.3 && Math.abs(player.getY() - this.getY()) < 4.0 && !GateS7.behind(gate, this.position().add(0, 1.6, 0), player.position().add(0, 1.0, 0))
               && Fight.hurt(player, Fight.area(this), this.power(1.5F))) {
               Fight.throwBack(player, this.getX(), this.getZ(), this.throwing(), 0.4);
            }
         }
         this.spent(60);
      }
   }

   // ---------------------------------------------------------------- blows he takes, and his deaths

   @Override
   public boolean hurt(DamageSource source, float amount) {
      if (!this.level().isClientSide && source.getEntity() instanceof ServerPlayer && this.flag(OPEN)) {
         amount *= BARE;
         Vec3 at = this.ahead(1.4);
         Fx.shards((ServerLevel)this.level(), at.x, at.y + 4.0, at.z, 7, 0.6, 0.3, GateS7.FIRE);
      }
      return super.hurt(source, amount);
   }

   /** He falls together, the fire goes on by one second, and he gets up out of the ash. */
   @Override
   protected void turning(ServerLevel level, int phase) {
      GateStage gate = this.gate();
      this.rest();
      if (gate == null) {
         return;
      }
      if (this.age == 1) {
         this.flag(OPEN, false);
         // he falls to where there is ground, and where neither the next fire nor the Watch comes to stand in him
         this.flag(FLIES, false);
         this.from = this.position();
         this.to = this.spared(gate, phase - 1);
         for (FloorProp quill : this.quills) {
            quill.passing(1);
         }
         this.quills.clear();
         this.sound(SoundEvents.ENDER_DRAGON_HURT, 4.0F, 0.6F);
      }
      if (this.age <= 18 && this.from != null && this.to != null) {
         this.fly(this.from.lerp(this.to, ease(this.age / 18.0)));
      }
      if (this.age == 20) {
         gate.prop("ashes", gate.x(this.getX()), gate.y(this.getY()), gate.z(this.getZ()), this.getYRot(), 0).passing(RISES + 20);
         this.sound(SoundEvents.FIRE_EXTINGUISH, 3.0F, 0.4F);
         level.sendParticles(ParticleTypes.WHITE_ASH, this.getX(), this.getY() + 2, this.getZ(), 200, 2.4, 2.0, 2.4, 0.02);
      }
      if (this.age == PASSES) {
         this.place(gate).second(gate, this, phase - 1);
      }
      if (this.age > PASSES + GateS7.MOVES && this.age < RISES && this.age % 6 == 0) {
         this.sound(SoundEvents.WARDEN_HEARTBEAT, 4.0F, 0.6F + (this.age - 50) * 0.02F);
      }
      if (this.age == RISES - 4) {
         GateS7.mark(gate, this, this.position(), 6.0, 26, 0.6F, () -> this.sound(SoundEvents.GENERIC_EXPLODE.value(), 2.0F, 0.8F));
      }
      if (this.age == RISES + 22) {
         this.sound(SoundEvents.ENDER_DRAGON_GROWL, 5.0F, phase == 2 ? 1.3F : 1.0F);
         this.cried = this.tickCount - 240;
         this.brandedAt = this.tickCount - 300;
         this.drew = this.tickCount - 160;
      }
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource source) {
      return SoundEvents.CHAIN_HIT;
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SoundEvents.FIRE_EXTINGUISH;
   }
}
