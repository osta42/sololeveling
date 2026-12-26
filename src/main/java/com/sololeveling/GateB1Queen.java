package com.sololeveling;

import java.util.ArrayDeque;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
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

/**
 * Quessith, the Amber Queen. She never walks: every step of her way is worked out here and she is put there, so no blow, slope
 * or broken-off move can leave her hanging. Between and after moves {@link #always} brings her back to her height by itself.
 */
public final class GateB1Queen extends GateLord {
   public static final int REAP = FIRST, STING = FIRST + 1, DESCENT = FIRST + 2, SUP = FIRST + 3, DECREE = FIRST + 4, GALE = FIRST + 5, KEPT = FIRST + 6;
   /** In a hunt: up through the roof and down over a hall; and back. */
   public static final int SHAFT = FIRST + 7, AWAY = FIRST + 8;
   /** Her wings lie in honey; she stands open; she holds a hunter. */
   public static final int MIRED = FIRST + 9, OPEN = FIRST + 10, HOLDS = FIRST + 11;
   /** For her art: down on the floor; ruff loose and a point of the crown gone; standing on her sting; drinking; shaking honey off quickly. */
   public static final int DOWN = 0, LOOSE = 1, GOWN = 2, DRINKS = 3, SHAKES = 4, PLUNGE = 5;
   private static final int RED = GateB1Courtier.RED, WHITE = GateB1Courtier.WHITE, GOLD = GateB1Courtier.GOLD;
   private static final double HOVER = 0.6;

   private final ArrayDeque<Vec3> trail = new ArrayDeque<>();
   private final Map<UUID, Vec3> stood = new HashMap<>();
   private final Set<Integer> hit = new HashSet<>();
   private Vec3 from, to, ring, going = Vec3.ZERO;
   private int last = SLEEP, open, turned, fixed, landed, arrived, round = 1, ropes;
   private long sups, gales, decrees, descents, mires, keeps, struckAt, visits, came;
   private boolean twice, soft, parried;
   private float mark, lost, cameWith;
   private GateB1Fight.Larder larder;
   private boolean cell;
   private ServerPlayer aim;
   /** The hall she is in; null for the Court, or the street in a hold. */
   private GateB1Place.Hall hall;
   private boolean street;

   public GateB1Queen(EntityType<? extends GateB1Queen> type, Level level) {
      super(type, level, BossEvent.BossBarColor.YELLOW);
      this.noPhysics = true;
      this.setNoGravity(true);
   }

   @Override
   public String shape() {
      return "queen";
   }

   @Override
   public float scale() {
      return 1.2F;
   }

   @Override
   protected int waking() {
      return 100;
   }

   @Override
   protected int turns() {
      return 60;
   }

   @Override
   protected int dying() {
      return 40;
   }

   @Override
   protected double throwing() {
      return 5.0;
   }

   @Override
   protected double reaches() {
      return 60.0;
   }

   @Override
   protected BodyRotationControl createBodyControl() {
      return new BodyRotationControl(this) {
         @Override
         public void clientTick() {
            GateB1Queen.this.yBodyRot = GateB1Queen.this.getYRot();
            GateB1Queen.this.yHeadRot = GateB1Queen.this.getYRot();
         }
      };
   }

   /** Nothing moves her but herself. */
   @Override
   public void travel(Vec3 way) {
      this.setDeltaMovement(Vec3.ZERO);
   }

   private GateB1Fight court() {
      return this.stage instanceof GateStage gate ? GateB1Fight.of(gate) : null;
   }

   // ---------------------------------------------------------------- where she is

   /** She comes along this way while she wakes. All of it in the gate's own places. */
   void arrive(Vec3 from, Vec3 to, GateB1Place.Hall hall, boolean street) {
      this.from = this.stage.world(from.x, from.y, from.z);
      this.to = this.stage.world(to.x, to.y, to.z);
      this.hall = hall;
      this.street = street;
   }

   /** The middle of where she may fly now, and how far from it: x, z, reach. */
   private double[] range() {
      return this.street ? new double[] {0, 30, 9} : this.hall != null ? new double[] {this.hall.x(), this.hall.z(), 12} : new double[] {0, GateB1Place.CZ, GateB1Place.RIM - 1.2};
   }

   private boolean may(double lx, double lz) {
      if (this.street) {
         return Math.abs(lx) <= 8 && lz >= 17 && lz <= 44;
      }
      return this.hall != null ? this.hall.holds(lx, lz, 1.8) : Math.hypot(lx, lz - GateB1Place.CZ) <= GateB1Place.RIM - 1.0;
   }

   /** This hunter is where she can get at them. */
   private boolean within(ServerPlayer hunter) {
      GateB1Fight court = this.court();
      if (court == null) {
         return true;
      }
      double lx = court.stage.x(hunter.getX()), lz = court.stage.z(hunter.getZ());
      double floor = court.place.ground(lx, lz);
      if (this.street) {
         return Math.abs(lx) <= 11 && lz >= 14 && lz <= 48;
      }
      boolean here = this.hall != null ? this.hall.holds(lx, lz, -0.5) : Math.hypot(lx, lz - GateB1Place.CZ) <= GateB1Place.RIM + 1.5;
      return here && (Double.isNaN(floor) || court.stage.y(hunter.getY()) > floor - 2);
   }

   private double floor() {
      GateB1Fight court = this.court();
      if (court == null) {
         ServerPlayer one = this.closest();
         return one == null ? this.getY() - HOVER : one.getY();
      }
      return court.stage.world(0, this.hall == null ? 0 : this.hall.y(), 0).y;
   }

   /** One tick of the way to a place: no faster than {@code speed}, up or down no faster than {@code climb}, never out of her range. */
   private void glide(double x, double y, double z, double speed, double climb) {
      Vec3 way = new Vec3(x - this.getX(), 0, z - this.getZ());
      double far = way.length();
      Vec3 want = far < 1.0E-3 ? Vec3.ZERO : way.scale(Math.min(speed, far) / far);
      this.going = this.going.lerp(want, 0.3);
      double nx = this.getX() + this.going.x, nz = this.getZ() + this.going.z, ny = this.getY() + Math.clamp(y - this.getY(), -climb, climb);
      GateB1Fight court = this.court();
      if (court != null) {
         double lx = court.stage.x(nx), lz = court.stage.z(nz);
         if (!this.may(lx, lz)) {
            // along the edge, a little inwards
            double[] r = this.range();
            double dx = r[0] - lx, dz = r[1] - lz, l = Math.max(0.01, Math.hypot(dx, dz));
            nx = this.getX() + this.going.x * 0.3 + dx / l * 0.18;
            nz = this.getZ() + this.going.z * 0.3 + dz / l * 0.18;
         }
      }
      this.setPos(nx, ny, nz);
   }

   private void still(double y) {
      this.glide(this.getX(), y, this.getZ(), 0, 0.3);
   }

   private void turn(ServerPlayer hunter, float speed) {
      if (hunter != null) {
         this.face(hunter.getX(), hunter.getZ(), speed);
      }
   }

   // ---------------------------------------------------------------- every tick

   @Override
   protected void woken(ServerLevel level) {
      this.visits = level.getGameTime() + 100 + 500;
      this.sups = level.getGameTime() + 100 + 800;
      this.gales = level.getGameTime() + 200;
      this.decrees = level.getGameTime() + 200;
      this.descents = level.getGameTime() + 200;
      this.keeps = level.getGameTime() + 200;
      this.mark = this.getMaxHealth();
   }

   @Override
   protected void always(ServerLevel level) {
      super.always(level);
      this.fallDistance = 0;
      int act = this.act();
      if (act == SLEEP) {
         return;
      }
      if (act != this.last) {
         this.changed(act);
      }
      if (act == WAKE) {
         this.descend();
         return;
      }
      if (act == REST || act == REEL || act == OPEN || act == MIRED) {
         // however the last move ended, she is at her height again
         boolean down = this.flag(DOWN) || act == MIRED;
         double y = this.floor() + (down || this.flag(GOWN) ? 0.05 : HOVER);
         if (act == REST) {
            // sideways she is led by what she wants: see fight
            this.setPos(this.getX(), this.getY() + Math.clamp(y - this.getY(), -0.35, 0.35), this.getZ());
         } else {
            this.still(y);
         }
      }
      if (this.getHealth() < this.getMaxHealth() * 0.2F && !this.flag(LOOSE) && act != TURN) {
         this.flag(LOOSE, true);
         this.sound(SoundEvents.AMETHYST_CLUSTER_BREAK, 2.0F, 0.6F);
      }
      if (this.tickCount % 70 == 0) {
         this.sound(SoundEvents.BEACON_AMBIENT, 3.0F, 0.4F);
      }
   }

   /** The one place where a move is let go of, however it ended. */
   private void changed(int act) {
      this.last = act;
      this.flag(DRINKS, false);
      this.flag(PLUNGE, false);
      if (act != MIRED) {
         this.flag(SHAKES, false);
      }
      if (act != OPEN) {
         this.flag(DOWN, false);
      }
      if (act != DESCENT) {
         this.twice = false;
      }
      this.parried = false;
      this.turned = 0;
      this.arrived = 0;
      this.landed = 0;
      this.fixed = 0;
      this.hit.clear();
      this.stood.clear();
      this.trail.clear();
      if (act == DESCENT || act == SHAFT || act == AWAY) {
         this.ring = null;
      }
   }

   /** Out of the cell behind her throne, or down through a roof. */
   private void descend() {
      if (this.from == null) {
         return;
      }
      double t = Math.clamp((this.age - 58) / 30.0, 0.0, 1.0), e = t * t * (3 - 2 * t);
      this.setPos(this.from.x + (this.to.x - this.from.x) * e, this.from.y + (this.to.y - this.from.y) * e, this.from.z + (this.to.z - this.from.z) * e);
      if (this.age == 20) {
         this.sound(SoundEvents.AMETHYST_BLOCK_HIT, 3.0F, 0.5F);
      }
      if (this.age == 36 || this.age == 41 || this.age == 46 || this.age == 51) {
         this.sound(SoundEvents.AMETHYST_BLOCK_RESONATE, 2.4F, 0.6F + (this.age - 36) * 0.03F);
      }
      if (this.age == 60) {
         this.sound(SoundEvents.BEACON_AMBIENT, 6.0F, 0.4F);
      }
      if (this.age == 86) {
         this.sound(SoundEvents.HONEY_BLOCK_STEP, 2.0F, 0.6F);
         Fx.ring((ServerLevel)this.level(), this.getX(), this.floor() + 0.15, this.getZ(), GOLD);
      }
      if (this.age == 88 || this.age == 94) {
         this.sound(SoundEvents.TRIDENT_THROW.value(), 2.0F, 0.5F + (this.age - 88) * 0.03F);
      }
   }

   // ---------------------------------------------------------------- what she chooses

   private int rest(int ticks) {
      return (int)(ticks * (this.phase() >= 2 ? 0.85 : 1.0) * (this.phase() >= 3 ? 0.85 : 1.0));
   }

   private boolean low() {
      return this.getHealth() < this.getMaxHealth() * 0.2F;
   }

   @Override
   protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
      GateB1Fight court = this.court();
      long now = level.getGameTime();
      if (!this.within(hunter)) {
         ServerPlayer other = this.hunters(80).stream().filter(this::within).min(Comparator.comparingDouble(p -> p.distanceToSqr(this))).orElse(null);
         if (other == null) {
            this.alone(level, hunter, now);
            return;
         }
         this.prey(other);
         hunter = other;
         distance = flat(this.getX(), this.getZ(), hunter);
      }
      if (this.hall != null && !this.street && court != null && court.stage.clear == GateRoll.Clear.HUNT && this.gap <= 0
         && (now - this.came > 800 || this.cameWith - this.getHealth() > this.getMaxHealth() * 0.15F)) {
         this.act(AWAY);
         return;
      }
      if (this.gap <= 0 && this.choose(level, court, hunter, distance, now)) {
         return;
      }
      this.circle(hunter, distance);
   }

   private boolean choose(ServerLevel level, GateB1Fight court, ServerPlayer hunter, double distance, long now) {
      if (this.thirsty(court, now)) {
         this.act(SUP);
         return true;
      }
      if (this.phase() >= 3 && now > this.keeps && distance < 9 && Holds.can(hunter)) {
         this.keeps = now + 400;
         this.act(KEPT);
         return true;
      }
      boolean dived = now - this.descents < 120 - 280;
      if (this.phase() >= 2 && !dived) {
         boolean wide = this.hall == null && !this.street;
         if (wide && now > this.gales && now > this.decrees - 480 + 160 && this.hunters(60).stream().anyMatch(p -> this.within(p) && flat(this.getX(), this.getZ(), p) >= 6)) {
            this.gales = now + 560;
            this.act(GALE);
            return true;
         }
         if (now > this.decrees && now > this.gales - 560 + 160) {
            this.decrees = now + 480;
            this.aim = hunter;
            this.act(DECREE);
            return true;
         }
      }
      if (now > this.descents) {
         boolean pool = court != null && court.honey.nearest(court.stage.x(hunter.getX()), court.stage.z(hunter.getZ()), 5) != null;
         this.descents = now + 40;
         if (this.random.nextFloat() < (pool ? 0.6F : 0.35F)) {
            this.descents = now + 280;
            this.act(DESCENT);
            return true;
         }
      }
      if (distance > 5.2 && distance < 11) {
         this.act(STING);
         return true;
      }
      if (distance <= 6.0) {
         this.act(REAP);
         return true;
      }
      return false;
   }

   /** Round her hunter, at a distance she likes, leaning into it; never over the open cell. */
   private void circle(ServerPlayer hunter, double distance) {
      if (this.random.nextInt(140) == 0) {
         this.round = -this.round;
      }
      double a = Math.atan2(this.getZ() - hunter.getZ(), this.getX() - hunter.getX()) + 0.32 * this.round, near = this.gap <= 0 ? 4.6 : 6.4;
      double x = hunter.getX() + Math.cos(a) * near, z = hunter.getZ() + Math.sin(a) * near;
      GateB1Fight court = this.court();
      if (court != null) {
         double lx = court.stage.x(x), lz = court.stage.z(z);
         if (!this.may(lx, lz)) {
            this.round = this.tickCount % 20 == 0 ? -this.round : this.round;
         }
         if (court.stage.clear == GateRoll.Clear.HOLD) {
            BlockPos cell = court.stage.gate.anchor(court.stage.arrangement);
            double dx = lx - cell.getX(), dz = lz - cell.getZ(), l = Math.max(0.1, Math.hypot(dx, dz));
            if (l < 5.5) {
               x += dx / l * (5.5 - l);
               z += dz / l * (5.5 - l);
            }
         }
      }
      this.glide(x, this.getY(), z, distance > 12 ? 0.36 : 0.26, 0);
      this.turn(hunter, 10);
   }

   private boolean thirsty(GateB1Fight court, long now) {
      if (court == null || this.hall != null && court.stage.clear == GateRoll.Clear.HUNT || this.low() || now < this.sups || this.getHealth() > this.cap() - this.getMaxHealth() * 0.0125F) {
         return false;
      }
      return court.nearest(court.stage.x(this.getX()), court.stage.z(this.getZ())) != null;
   }

   /** She never drinks herself past nine tenths of what she had when this phase began. */
   private float cap() {
      return this.mark * 0.9F;
   }

   /** Nobody is where she is. */
   private void alone(ServerLevel level, ServerPlayer hunter, long now) {
      GateB1Fight court = this.court();
      if (court == null) {
         return;
      }
      if (this.gap <= 0) {
         // whoever shoots at her from over the lake is answered there
         if (now - this.struckAt < 60 && now > this.decrees && this.hasLineOfSight(hunter)) {
            this.decrees = now + 240;
            this.aim = hunter;
            this.act(DECREE);
            return;
         }
         if (this.hall != null && court.stage.clear == GateRoll.Clear.HUNT) {
            this.act(AWAY);
            return;
         }
         if (this.thirsty(court, now)) {
            this.act(SUP);
            return;
         }
         if (court.stage.clear == GateRoll.Clear.HUNT && this.phase() == 1 && now > this.visits && court.larders.stream().anyMatch(GateB1Fight.Larder::full)) {
            GateB1Place.Hall best = null;
            int most = 0;
            for (GateB1Place.Hall one : court.place.halls) {
               int in = (int)court.stage.hunters().stream().filter(p -> one.holds(court.stage.x(p.getX()), court.stage.z(p.getZ()), 0)).count();
               if (in > most) {
                  most = in;
                  best = one;
               }
            }
            this.visits = now + 500 + this.random.nextInt(200);
            if (best != null) {
               this.larder = null;
               this.next = best;
               this.act(SHAFT);
               return;
            }
            this.visits = now + 60;
         }
      }
      double a = now * 0.012;
      double[] r = this.range();
      Vec3 at = court.stage.world(r[0] + Math.cos(a) * r[2] * 0.4, 0, r[1] + Math.sin(a) * r[2] * 0.4);
      this.glide(at.x, this.getY(), at.z, 0.22, 0);
      this.turn(hunter, 6);
   }

   private GateB1Place.Hall next;

   // ---------------------------------------------------------------- being struck

   @Override
   protected void parried(ServerPlayer player) {
      super.parried(player);
      this.parried = true;
   }

   @Override
   public boolean hurt(DamageSource source, float amount) {
      if (this.level().isClientSide || !(source.getEntity() instanceof ServerPlayer)) {
         return super.hurt(source, amount);
      }
      float had = this.getHealth();
      boolean hurt = super.hurt(source, this.act() == MIRED ? amount * 1.25F : amount);
      if (hurt) {
         this.lost += Math.max(0, had - this.getHealth());
         this.struckAt = this.level().getGameTime();
      }
      return hurt;
   }

   @Override
   protected boolean canReel() {
      int act = this.act();
      return super.canReel() && act != SHAFT && act != AWAY && !(act == DESCENT && this.fixed > 0);
   }

   private void opened(int ticks, boolean down) {
      this.open = ticks;
      this.act(OPEN);
      this.changed(OPEN);
      this.flag(DOWN, down);
   }

   // ---------------------------------------------------------------- what she does

   private void flash(ServerLevel level, double side) {
      double a = Math.toRadians(this.getYRot());
      Vec3 at = this.ahead(1.6).add(Math.cos(a) * side, 5.4, Math.sin(a) * side);
      Fx.shards(level, at.x, at.y, at.z, 8, 0.2, 0.15, WHITE);
      this.sound(SoundEvents.AMETHYST_BLOCK_RESONATE, 1.6F, 1.4F);
   }

   @Override
   protected void strike(ServerLevel level, int act) {
      if (act != this.last) {
         this.changed(act);
      }
      ServerPlayer hunter = this.nearest();
      if (hunter != null && this.age == 1 && !this.within(hunter)) {
         ServerPlayer other = this.hunters(80).stream().filter(this::within).findFirst().orElse(null);
         if (other != null) {
            this.prey(other);
            hunter = other;
         }
      }
      switch (act) {
         case REAP -> this.reap(level, hunter);
         case STING -> this.sting(level, hunter);
         case DESCENT -> this.descent(level, hunter);
         case SUP -> this.sup(level);
         case DECREE -> this.decree(level, hunter);
         case GALE -> this.gale(level);
         case KEPT -> this.kept(level, hunter);
         case HOLDS -> this.holding(level);
         case SHAFT -> this.shaft(level);
         case AWAY -> this.away();
         case MIRED -> {
            if (this.age % 20 == 1) {
               this.sound(SoundEvents.HONEY_BLOCK_SLIDE, 1.6F, 0.6F);
            }
            if (this.age % 4 == 0) {
               level.sendParticles(ParticleTypes.FALLING_HONEY, this.getX(), this.getY() + 2, this.getZ(), 6, 3, 0.6, 3, 0);
            }
            if (this.age >= (this.flag(SHAKES) ? 20 : 80)) {
               this.done(this.rest(26));
            }
         }
         case OPEN -> {
            if (this.age >= this.open) {
               this.done(this.rest(26));
            }
         }
         default -> this.done(20);
      }
   }

   /** Both glaives, one after the other. */
   private void reap(ServerLevel level, ServerPlayer hunter) {
      if (this.age < 16 || this.age > 19 && this.age < 30) {
         this.turn(hunter, 13);
      }
      if (this.age == 8 || this.age == 22) {
         this.flash(level, this.age == 8 ? -1.8 : 1.8);
      }
      if (hunter != null && this.age > 10 && this.age <= 32) {
         Vec3 at = flat(this.getX(), this.getZ(), hunter) > 3.4 ? this.ahead(3) : this.position();
         this.glide(at.x, this.floor() + HOVER, at.z, 0.2, 0.3);
      } else {
         this.still(this.floor() + HOVER);
      }
      if (this.age == 18 || this.age == 32) {
         this.sound(SoundEvents.TRIDENT_THROW.value(), 1.8F, 0.7F);
         this.parried = false;
         this.swing(6.4, 140.0F, this.age == 18 ? 0.9F : 1.0F);
         this.turned += this.parried ? 1 : 0;
      }
      if (this.age >= 34) {
         if (this.turned >= 2) {
            this.opened(50, true);
         } else {
            this.opened(24, false);
         }
      }
   }

   /** Straight ahead, from under her. */
   private void sting(ServerLevel level, ServerPlayer hunter) {
      if (this.age < 16) {
         this.turn(hunter, 10);
      }
      this.still(this.floor() + HOVER);
      if (this.age < 22) {
         if (this.age % 4 == 1) {
            GateB1Courtier.lane(level, new Vec3(this.getX(), this.floor(), this.getZ()), this.getYRot(), 11.5, 1.1);
         }
         if (this.age == 1) {
            this.sound(SoundEvents.BEE_LOOP_AGGRESSIVE, 1.8F, 0.6F);
         }
         return;
      }
      if (this.age == 22) {
         this.sound(SoundEvents.BEE_STING, 2.0F, 0.5F);
         this.sound(SoundEvents.TRIDENT_THROW.value(), 1.6F, 0.6F);
         double a = Math.toRadians(this.getYRot()), dx = -Math.sin(a), dz = Math.cos(a);
         this.parried = false;
         for (ServerPlayer one : this.hunters(16)) {
            double px = one.getX() - this.getX(), pz = one.getZ() - this.getZ(), along = px * dx + pz * dz, off = Math.abs(px * dz - pz * dx);
            if (along > -0.5 && along < 11.9 && off < 1.5 && Math.abs(one.getY() - this.floor()) < 3 && Fight.hurt(one, this.damageSources().mobAttack(this), this.power(1.3F))) {
               Fight.throwBack(one, this.getX(), this.getZ(), 4, 0.35);
               Wounds.add(one, Wounds.Kind.VENOM, this, 1);
            }
         }
         for (double t = 1; t < 11.5; t += 0.7) {
            GateB1Courtier.dust(level, new Vec3(this.getX() + dx * t, this.floor() + 0.5, this.getZ() + dz * t), GOLD, 2.0F);
         }
         this.soft = this.parried;
      }
      if (this.age >= 26) {
         this.opened(this.soft ? 50 : 36, this.soft);
      }
   }

   /** Up, and down again where her ring has come to lie. */
   private void descent(ServerLevel level, ServerPlayer hunter) {
      GateB1Fight court = this.court();
      double floor = this.floor(), top = floor + 9.5;
      if (this.landed > 0) {
         return;
      }
      if (this.fixed == 0) {
         if (this.age % 6 == 1) {
            this.sound(SoundEvents.ENDER_DRAGON_FLAP, 1.8F, 0.9F + this.age * 0.025F);
         }
         if (hunter == null) {
            this.done(20);
            return;
         }
         this.trail.addLast(hunter.position());
         Vec3 at = this.trail.size() > 8 ? this.trail.removeFirst() : this.trail.peekFirst();
         double lx = court == null ? 0 : court.stage.x(at.x), lz = court == null ? 0 : court.stage.z(at.z);
         if (court == null || this.may(lx, lz)) {
            this.ring = new Vec3(at.x, floor, at.z);
         } else if (this.ring == null) {
            // they stand at the edge: as near to them as she may come
            double[] r = this.range();
            double dx = lx - r[0], dz = lz - r[1], l = Math.max(0.1, Math.hypot(dx, dz)), k = Math.min(l, r[2] - 2) / l;
            Vec3 in = court.stage.world(r[0] + dx * k, 0, r[1] + dz * k);
            this.ring = new Vec3(in.x, floor, in.z);
         }
         if (this.age % 3 == 1) {
            circle(level, this.ring.x, floor + 0.15, this.ring.z, 3.2 * WIDER, RED, 26);
            circle(level, this.ring.x, floor + 0.16, this.ring.z, 1.6 * WIDER, WHITE, 14);
         }
         this.turn(hunter, 12);
         this.glide(this.ring.x, top, this.ring.z, 0.5, 0.75);
         if (this.age >= 24) {
            boolean honeyed = court != null && court.honey.in(hunter);
            int still = honeyed ? 34 : this.twice ? 24 : 16;
            this.fixed = this.age + still;
            Vec3 at2 = this.ring;
            this.mark(at2.x, at2.y, at2.z, 3.2, still, 1.6F, RED, () -> this.down(level, at2));
         }
         return;
      }
      int left = this.fixed - this.age;
      if (this.age % 5 == 0) {
         circle(level, this.ring.x, floor + 0.16, this.ring.z, 1.6 * WIDER, WHITE, 14);
      }
      if (left > 4) {
         this.glide(this.ring.x, top, this.ring.z, 0.8, 0.5);
      } else {
         this.flag(PLUNGE, true);
         this.setPos(this.getX() + (this.ring.x - this.getX()) * 0.5, Math.max(floor + 0.1, this.getY() - 2.4), this.getZ() + (this.ring.z - this.getZ()) * 0.5);
      }
      if (left < -20) {
         // the ring is gone and she never landed: it cannot be, but she shall not hang there for it
         this.done(20);
      }
   }

   /** She is on the floor, or in the honey. */
   private void down(ServerLevel level, Vec3 at) {
      if (this.act() != DESCENT) {
         return;
      }
      this.landed = this.age;
      this.setPos(at.x, at.y + 0.1, at.z);
      GateB1Fight court = this.court();
      GateB1Honey.Pool pool = court == null ? null : court.honey.at(court.stage.x(at.x), court.stage.z(at.z));
      long now = level.getGameTime();
      if (pool == null) {
         this.sound(SoundEvents.GENERIC_EXPLODE.value(), 1.6F, 1.4F);
         level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.HONEYCOMB_BLOCK.defaultBlockState()), at.x, at.y + 0.3, at.z, 60, 1.8, 0.3, 1.8, 0.2);
         if (this.low() && !this.twice) {
            this.act(DESCENT);
            this.changed(DESCENT);
            this.twice = true;
         } else {
            this.opened(30, true);
         }
         return;
      }
      this.sound(SoundEvents.HONEY_BLOCK_FALL, 2.4F, 0.5F);
      this.sound(SoundEvents.SLIME_BLOCK_BREAK, 1.6F, 0.5F);
      level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.HONEY_BLOCK.defaultBlockState()), at.x, at.y + 0.5, at.z, 120, 2.2, 0.5, 2.2, 0.3);
      boolean again = now < this.mires;
      this.act(MIRED);
      this.changed(MIRED);
      this.flag(SHAKES, again);
      if (!again) {
         this.mires = now + 80 + 240;
         int held = 80;
         court.stage.after(held, () -> court.honey.dry(pool, 300));
      }
   }

   /** To the nearest full larder, and she drinks. In a hold it may be the open cell. */
   private void sup(ServerLevel level) {
      GateB1Fight court = this.court();
      if (court == null) {
         this.done(20);
         return;
      }
      if (this.age == 1) {
         this.sups = level.getGameTime() + 600;
         this.larder = court.nearest(court.stage.x(this.getX()), court.stage.z(this.getZ()));
         this.cell = court.stage.clear == GateRoll.Clear.HOLD && this.random.nextInt(3) == 0;
         if (this.larder == null && !this.cell) {
            this.done(10);
            return;
         }
      }
      double x, y, z;
      if (this.cell) {
         BlockPos at = court.stage.gate.anchor(court.stage.arrangement);
         x = at.getX();
         y = at.getY() + 2.3;
         z = at.getZ();
      } else {
         x = this.larder.x;
         y = this.larder.y + 6.2;
         z = this.larder.z;
      }
      Vec3 at = court.stage.world(x, y, z);
      if (!this.cell && !this.larder.full()) {
         this.sound(SoundEvents.PHANTOM_DEATH, 1.4F, 1.2F);
         this.opened(45, true);
         return;
      }
      if (this.arrived == 0) {
         double[] r = this.range();
         Vec3 middle = court.stage.world(r[0], 0, r[1]), way = new Vec3(this.getX() - at.x, 0, this.getZ() - at.z);
         if (this.cell || way.length() < 0.5) {
            way = way.length() < 0.5 ? new Vec3(0, 0, -1) : way;
         } else {
            way = new Vec3(middle.x - at.x, 0, middle.z - at.z);
         }
         way = way.normalize().scale(this.cell ? 2.6 : 3.2);
         this.glide(at.x + way.x, this.floor() + (this.cell ? HOVER : 1.4), at.z + way.z, 0.42, 0.2);
         this.face(at.x, at.z, 12);
         if (Math.hypot(this.getX() - at.x - way.x, this.getZ() - at.z - way.z) < 0.7 || this.age > 110) {
            this.arrived = this.age;
            this.lost = 0;
            this.sound(SoundEvents.HONEY_BLOCK_SLIDE, 1.6F, 0.5F);
         }
         return;
      }
      this.still(this.floor() + (this.cell ? HOVER : 1.4));
      this.face(at.x, at.z, 12);
      int t = this.age - this.arrived;
      if (this.lost >= this.getMaxHealth() * 0.04F) {
         this.sound(SoundEvents.PHANTOM_DEATH, 1.4F, 1.2F);
         this.opened(45, true);
         return;
      }
      if (this.age % 2 == 0) {
         Vec3 mouth = this.ahead(0.6).add(0, 7.4, 0);
         for (int i = 0; i < 7; i++) {
            double q = (i + this.age % 6 / 6.0) / 7;
            GateB1Courtier.dust(level, at.lerp(mouth, q).add(0, -Math.sin(Math.PI * q) * 0.5, 0), GOLD, t < 20 ? 0.8F : 1.8F);
         }
      }
      if (t < 20) {
         return;
      }
      this.flag(DRINKS, true);
      int most = this.cell ? 60 : 100;
      if (t % 20 == 0 && t > 20) {
         this.sound(SoundEvents.HONEY_DRINK, 1.8F, 0.6F);
         float can = Math.min(this.getMaxHealth() * 0.0125F, this.cap() - this.getHealth());
         if (can > 0) {
            this.heal(can);
         }
      }
      if (t >= most || t % 20 == 0 && this.getHealth() >= this.cap() - 0.1F) {
         if (!this.cell) {
            this.larder.drunk();
            this.sound(SoundEvents.CANDLE_EXTINGUISH, 1.6F, 0.6F);
         }
         this.done(this.rest(26));
      }
   }

   /** A crown of light over one hunter's head, then five ropes of honey. */
   private void decree(ServerLevel level, ServerPlayer hunter) {
      GateB1Fight court = this.court();
      if (this.age == 1) {
         this.ropes = 0;
         this.sound(SoundEvents.BELL_RESONATE, 2.4F, 1.4F);
         if (this.aim == null || !this.aim.isAlive() || this.aim.level() != level) {
            this.aim = hunter;
         }
      }
      if (this.aim == null || !this.aim.isAlive() || this.aim.isSpectator() || this.aim.level() != level) {
         this.done(this.rest(26));
         return;
      }
      this.still(this.floor() + 2.0);
      this.turn(this.aim, 8);
      if (this.age % 3 == 0) {
         double y = this.aim.getY() + 2.6;
         for (int i = 0; i < 6; i++) {
            double a = Math.PI / 3 * i + this.age * 0.06;
            GateB1Courtier.dust(level, new Vec3(this.aim.getX() + Math.cos(a) * 0.5, y + (i % 2) * 0.22, this.aim.getZ() + Math.sin(a) * 0.5), i % 2 == 0 ? GOLD : RED, 1.2F);
         }
      }
      if (this.age >= 30 && (this.age - 30) % 18 == 0 && this.ropes < 5) {
         this.ropes++;
         Vec3 at = this.aim.position();
         double ground = court == null ? Double.NaN : court.place.ground(court.stage.x(at.x), court.stage.z(at.z)), y = Double.isNaN(ground) ? at.y : court.stage.world(0, ground, 0).y;
         this.mark(at.x, y, at.z, 1.8, 14, 0.7F, RED, () -> {
            this.sound(SoundEvents.HONEY_BLOCK_PLACE, 1.6F, 0.5F);
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.HONEY_BLOCK.defaultBlockState()), at.x, y + 0.5, at.z, 40, 0.8, 0.5, 0.8, 0.1);
            if (court != null && !court.stage.won) {
               court.honey.pour(court.stage.x(at.x), court.stage.z(at.z), 1.8, 240, -1);
            }
         });
         circle(level, at.x, y + 0.16, at.z, 0.9 * WIDER, WHITE, 10);
         if (court != null) {
            for (int k = 0; k < 7; k++) {
               int step = k;
               court.stage.after(8 + k, () -> level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.HONEY_BLOCK.defaultBlockState()), at.x, y + 13 - step * 2, at.z, 26, 0.25, 1.4, 0.25, 0));
            }
         }
      }
      if (this.age >= 30 + 18 * 5 + 8) {
         this.aim = null;
         this.done(this.rest(40));
      }
   }

   /** From the rim, all eight wings at once. */
   private void gale(ServerLevel level) {
      GateB1Fight court = this.court();
      List<ServerPlayer> all = this.hunters(70).stream().filter(this::within).toList();
      if (this.age == 1) {
         this.sound(SoundEvents.ELYTRA_FLYING, 0.8F, 1.6F);
         if (all.isEmpty()) {
            this.done(20);
            return;
         }
         Vec3 sum = Vec3.ZERO;
         for (ServerPlayer one : all) {
            sum = sum.add(one.position());
         }
         sum = sum.scale(1.0 / all.size());
         double[] r = this.range();
         Vec3 middle = court == null ? this.position() : court.stage.world(r[0], 0, r[1]), way = middle.subtract(sum).multiply(1, 0, 1);
         way = way.length() < 0.5 ? new Vec3(0, 0, -1) : way.normalize();
         this.ring = middle.add(way.scale(court == null ? 8 : r[2] - 2.5));
      }
      double floor = this.floor();
      if (this.age <= 30) {
         double far = Math.hypot(this.ring.x - this.getX(), this.ring.z - this.getZ());
         this.glide(this.ring.x, floor + 3, this.ring.z, Math.min(2.2, 1.6 * far / Math.max(6, 31 - this.age)), 0.2);
         this.face(this.ring.x * 2 - this.getX(), this.ring.z * 2 - this.getZ(), 0);
         this.turn(all.stream().findFirst().orElse(null), 14);
         return;
      }
      this.still(floor + 1.2);
      double a = Math.toRadians(this.getYRot());
      if (this.age <= 54) {
         this.turn(all.stream().findFirst().orElse(null), 4);
         if (this.age % 2 == 0) {
            for (int i = 0; i < 9; i++) {
               double b = a + Math.toRadians(-35 + 70.0 * i / 8), d = 3 + (this.age - 30) * 1.25;
               GateB1Courtier.dust(level, new Vec3(this.getX() - Math.sin(b) * d, floor + 0.25, this.getZ() + Math.cos(b) * d), i == 0 || i == 8 ? RED : WHITE, 1.6F);
            }
         }
         if (this.age == 54) {
            this.sound(SoundEvents.BREEZE_WIND_CHARGE_BURST.value(), 2.6F, 0.6F);
         }
         return;
      }
      if (this.age <= 94) {
         if (this.age % 8 == 0) {
            this.sound(SoundEvents.ENDER_DRAGON_FLAP, 2.4F, 0.8F);
         }
         for (int i = 0; i < 5; i++) {
            double b = a + Math.toRadians(-35 + 70.0 * this.random.nextDouble()), d = 3 + 28 * this.random.nextDouble();
            level.sendParticles(ParticleTypes.CLOUD, this.getX() - Math.sin(b) * d, floor + 0.4 + this.random.nextDouble() * 1.6, this.getZ() + Math.cos(b) * d, 0, -Math.sin(b), 0.02, Math.cos(b), 0.9);
         }
         for (ServerPlayer one : all) {
            if (flat(this.getX(), this.getZ(), one) > 34 || this.off(one) > 35) {
               continue;
            }
            this.stood.putIfAbsent(one.getUUID(), one.position());
            if (court != null && (court.honey.in(one) || court.sheltered(court.stage.x(this.getX()), court.stage.z(this.getZ()), court.stage.x(one.getX()), court.stage.z(one.getZ())))) {
               continue;
            }
            Vec3 way = one.position().subtract(this.position()).multiply(1, 0, 1).normalize();
            one.setDeltaMovement(way.x * 0.35, one.getDeltaMovement().y, way.z * 0.35);
            one.hurtMarked = true;
            if (this.age % 10 == 0) {
               this.burnt(one, 0.15F);
            }
         }
         return;
      }
      for (ServerPlayer one : all) {
         Vec3 at = this.stood.get(one.getUUID());
         if (at != null && at.subtract(one.position()).horizontalDistance() >= 8) {
            Wounds.add(one, Wounds.Kind.UNMOORED, this, 1);
         }
      }
      this.opened(50, true);
   }

   /** All four arms open. What they close on, the honey closes on too. */
   private void kept(ServerLevel level, ServerPlayer hunter) {
      double floor = this.floor();
      if (this.age < 20) {
         this.turn(hunter, 9);
      }
      if (this.age < 26) {
         this.still(floor + 0.05);
         if (this.age == 1) {
            this.sound(SoundEvents.BEACON_ACTIVATE, 1.8F, 0.6F);
         }
         if (this.age % 4 == 1) {
            GateB1Courtier.lane(level, new Vec3(this.getX(), floor, this.getZ()), this.getYRot(), 9, 1.4);
         }
         return;
      }
      if (this.age < 36) {
         Vec3 at = this.ahead(4);
         this.going = at.subtract(this.position()).multiply(1, 0, 1).normalize().scale(0.8);
         this.glide(at.x, floor + 0.05, at.z, 0.8, 0.3);
         for (ServerPlayer one : this.hunters(8)) {
            if (flat(this.getX(), this.getZ(), one) < 2.6 && this.off(one) < 70 && Math.abs(one.getY() - floor) < 3) {
               this.parried = false;
               boolean struck = Fight.hurt(one, this.damageSources().mobAttack(this), this.power(0.6F));
               if (struck && !this.parried && Holds.seize(this, one, 36, 2.8, 2.2, p -> {
                  this.sound(SoundEvents.TRIDENT_THROW.value(), 1.8F, 0.5F);
                  Holds.toss(this, p, 8, this.power(0.8F));
               })) {
                  this.sound(SoundEvents.HONEY_BLOCK_SLIDE, 2.0F, 0.4F);
                  this.act(HOLDS);
                  this.changed(HOLDS);
               } else {
                  this.opened(50, true);
               }
               return;
            }
         }
         return;
      }
      this.opened(50, true);
   }

   private void holding(ServerLevel level) {
      this.still(this.floor() + 0.05);
      ServerPlayer held = Holds.of(this);
      GateB1Fight court = this.court();
      if (held != null) {
         if (court != null && this.hall == null && !this.street) {
            Vec3 seventh = court.stage.world(GateB1Place.SEVENTH[0], 0, GateB1Place.SEVENTH[1]);
            this.face(seventh.x, seventh.z, 6);
         }
         level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.HONEY_BLOCK.defaultBlockState()), held.getX(), held.getY() + 1, held.getZ(), 6, 0.5, 0.8, 0.5, 0);
      }
      if (held == null && this.age > 2 || this.age > 60) {
         this.done(this.rest(40));
      }
   }

   // ---------------------------------------------------------------- the shafts

   /** Up through the Lid. Over one hall the hatch trembles and wax dust falls: there she will be. */
   private void shaft(ServerLevel level) {
      GateB1Fight court = this.court();
      if (court == null || this.next == null) {
         this.done(20);
         return;
      }
      if (this.age == 1) {
         this.sound(SoundEvents.ENDER_DRAGON_FLAP, 2.4F, 0.7F);
         GateB1.hatch(court.stage, null, 2);
         GateB1.hatch(court.stage, this.next, 2);
      }
      if (this.age <= 18) {
         this.setPos(this.getX(), this.getY() + 2.8, this.getZ());
         return;
      }
      if (this.age == 19) {
         this.hall = this.next;
         this.came = level.getGameTime();
         this.cameWith = this.getHealth();
         court.stage.move(this, this.hall.x(), this.hall.y() + this.hall.h() + 6, this.hall.z());
      }
      Vec3 foot = court.stage.world(this.next.x(), this.next.y(), this.next.z());
      if (this.age % 4 == 0) {
         circle(level, foot.x, foot.y + 0.2, foot.z, 3.6, WHITE, 18);
         level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.HONEYCOMB_BLOCK.defaultBlockState()), foot.x, foot.y + this.next.h() - 1, foot.z, 14, 2.4, 0.2, 2.4, 0);
      }
      if (this.age % 14 == 0) {
         court.stage.sound(SoundEvents.BEACON_AMBIENT, this.next.x(), this.next.y() + 8, this.next.z(), 3.0F, 0.35F);
      }
      if (this.age >= 60) {
         this.act(DESCENT);
         this.changed(DESCENT);
      }
   }

   private void away() {
      GateB1Fight court = this.court();
      if (court == null) {
         this.done(20);
         return;
      }
      if (this.age == 1) {
         this.sound(SoundEvents.ENDER_DRAGON_FLAP, 2.4F, 0.7F);
      }
      if (this.age < 18) {
         double[] r = this.range();
         Vec3 middle = court.stage.world(r[0], 0, r[1]);
         this.setPos(this.getX() + (middle.x - this.getX()) * 0.2, this.getY() + 1.2, this.getZ() + (middle.z - this.getZ()) * 0.2);
         return;
      }
      if (this.age == 18) {
         this.home();
         return;
      }
      this.still(this.floor() + HOVER);
      this.setPos(this.getX(), Math.max(this.floor() + HOVER, this.getY() - 1.6), this.getZ());
      if (this.getY() <= this.floor() + HOVER + 0.1 || this.age > 80) {
         // she goes to drink at once if she needs it
         this.sups = Math.min(this.sups, this.level().getGameTime());
         this.done(10);
      }
   }

   /** Back over the Court, high up. */
   private void home() {
      GateB1Fight court = this.court();
      if (court != null && this.hall != null) {
         this.hall = null;
         this.going = Vec3.ZERO;
         court.stage.move(this, 0, 40, GateB1Place.CZ);
      }
   }

   // ---------------------------------------------------------------- the turns

   @Override
   protected void turning(ServerLevel level, int phase) {
      GateB1Fight court = this.court();
      if (this.age == 1) {
         this.changed(TURN);
         this.mark = this.getHealth();
         this.clearFloor();
         Holds.drop(this);
         this.sound(SoundEvents.PHANTOM_DEATH, 3.0F, 0.6F);
         if (court != null && court.stage.clear == GateRoll.Clear.HUNT) {
            this.home();
         }
         this.flag(GOWN, phase >= 3);
      }
      double y = this.floor() + (phase >= 3 ? Math.max(0.05, 4 - this.age * 0.09) : 3.0);
      if (this.getY() > y + 4) {
         this.setPos(this.getX(), this.getY() - 1.4, this.getZ());
      } else {
         this.still(y);
      }
      if (this.age % 10 == 0 && this.age < 50) {
         this.sound(SoundEvents.ENDER_DRAGON_FLAP, 2.6F, 0.7F);
         Fx.ring(level, this.getX(), this.floor() + 0.3, this.getZ(), GOLD);
      }
      long now = level.getGameTime();
      this.gales = Math.max(this.gales, now + 200);
      this.decrees = Math.max(this.decrees, now + 60);
      this.keeps = Math.max(this.keeps, now + 60);
   }

   @Override
   public void die(DamageSource source) {
      super.die(source);
      Holds.drop(this);
      this.sound(SoundEvents.AMETHYST_CLUSTER_BREAK, 3.0F, 0.5F);
      this.sound(SoundEvents.PHANTOM_DEATH, 2.0F, 0.4F);
   }

   /** Not a cloud of light: she only goes slack. The ending moves her meanwhile. */
   @Override
   protected void tickDeath() {
      this.deathTime++;
      if (this.level() instanceof ServerLevel && this.deathTime >= this.dying()) {
         this.remove(RemovalReason.KILLED);
      }
   }
}
