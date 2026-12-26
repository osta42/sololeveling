package com.sololeveling;

import java.util.List;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * The Crow Judge. He is a robe full of crows with a maul, and he has never been contradicted. He points at one hunter and
 * the Jury goes for that one; whoever puts him in its way has him blind for five seconds. (docs/gates/d5-crows-assize.md)
 */
public final class GateD5Judge extends GateLord {
   public static final int ORDER = FIRST, WINGS = FIRST + 1, ADJOURN = FIRST + 2, SENTENCE = FIRST + 3, QUILLS = FIRST + 4, RISE = FIRST + 5, BLINDED = FIRST + 6;
   public static final int OPEN = GateD5Crow.OPEN;
   /** For his art: beak in the ground; the maul bounced; he is up; he comes from the bench; second dive; leans on the maul. */
   public static final int STUCK = 0, BOUNCED = 1, UP = 2, BENCH = 3, TWICE = 4, SPENT = 5;
   /** How long the Jury has him. */
   static final int BLIND = 100;
   private static final int WARN = GateD5Crow.WARN;

   private final int[] ready = new int[10];
   private int openFor, last = SLEEP, strikes;
   private boolean parried, risen, ambushed;
   private Vec3 from = Vec3.ZERO, spot = Vec3.ZERO, was = null;
   private ServerPlayer named, before;

   public GateD5Judge(EntityType<? extends GateD5Judge> type, Level level) {
      super(type, level, BossEvent.BossBarColor.WHITE);
   }

   @Override
   public String shape() {
      return "judge";
   }

   @Override
   protected int waking() {
      return this.flag(BENCH) ? 72 : 40;
   }

   @Override
   protected int turns() {
      return 72;
   }

   @Override
   protected int dying() {
      return 70;
   }

   @Override
   protected double throwing() {
      return 5.0;
   }

   @Override
   protected boolean kicks() {
      return this.act() != OPEN && this.act() != BLINDED && this.act() != RISE && !this.flag(UP);
   }

   private GateStage gate() {
      return this.stage instanceof GateStage gate ? gate : null;
   }

   private GateD5.Court court() {
      GateStage gate = this.gate();
      return gate == null ? null : GateD5.of(gate);
   }

   private boolean ready(int act) {
      return this.tickCount >= this.ready[act - FIRST];
   }

   private void again(int act, int ticks) {
      this.ready[act - FIRST] = this.tickCount + ticks;
   }

   /** While the Jury is out he lets it work. */
   private void rest(int ticks) {
      GateD5.Court court = this.court();
      this.done(court != null && court.out() ? (int)(ticks * 1.6) : ticks);
   }

   private void open(int ticks, int how) {
      this.openFor = ticks;
      this.act(OPEN);
      this.last = OPEN;
      for (int bit = STUCK; bit <= SPENT; bit++) {
         this.flag(bit, bit == how);
      }
      this.setNoGravity(false);
   }

   boolean risen() {
      return this.risen;
   }

   private boolean inCourt() {
      GateStage gate = this.gate();
      return gate != null && Math.hypot(gate.x(this.getX()), gate.z(this.getZ())) < 17.5 && this.getY() - gate.middle.getY() > -1.5;
   }

   // ---------------------------------------------------------------- one phase, and a turn in the middle of it

   @Override
   protected float floorHealth() {
      return this.phases() == 1 ? this.risen ? 0 : this.getMaxHealth() * 0.5F : super.floorHealth();
   }

   @Override
   protected void spent(ServerLevel level) {
      if (this.phases() == 1) {
         if (!this.risen) {
            this.act(RISE);
         }
         return;
      }
      super.spent(level);
   }

   @Override
   protected boolean canReel() {
      return this.act() != RISE && !this.flag(UP) && super.canReel();
   }

   @Override
   protected boolean untouched(DamageSource source) {
      return this.act() == RISE || super.untouched(source);
   }

   @Override
   protected void turning(ServerLevel level, int phase) {
      this.allRise(level);
   }

   // ---------------------------------------------------------------- what can touch him

   @Override
   public boolean hurt(DamageSource source, float amount) {
      if (!this.level().isClientSide && (this.act() == OPEN || this.act() == BLINDED || this.flag(SPENT))) {
         amount *= 1.25F;
      }
      return super.hurt(source, amount);
   }

   @Override
   protected void parried(ServerPlayer player) {
      this.parried = true;
   }

   /** The Jury has flown into him. False if it cannot have him now. */
   boolean mobbed(GateD5Jury jury) {
      int act = this.act();
      if (act == RISE || act == TURN || act == WAKE || act == SLEEP || act == BLINDED || this.flag(UP) || !this.isAlive()) {
         return false;
      }
      this.act(BLINDED);
      this.sound(SoundEvents.PARROT_IMITATE_RAVAGER, 3.0F, 0.5F);
      this.sound(SoundEvents.PHANTOM_FLAP, 3.0F, 0.7F);
      if (this.court() != null) {
         this.court().calm();
      }
      return true;
   }

   // ---------------------------------------------------------------- every tick

   void onBench() {
      this.flag(BENCH, true);
   }

   @Override
   protected void woken(ServerLevel level) {
      this.again(SENTENCE, 200);
      this.again(ADJOURN, 130);
      this.again(QUILLS, 0);
   }

   @Override
   protected void always(ServerLevel level) {
      super.always(level);
      int act = this.act();
      if (act != this.last) {
         this.changed(act);
      }
      if (act == WAKE) {
         this.entering(level);
      }
      if (act == REST) {
         if (this.was != null && this.was.distanceToSqr(this.position()) > 100) {
            // put down near a hunter by the hunt: he comes from above
            this.ambushed = true;
            this.act(ADJOURN);
         } else if (this.random.nextInt(150) == 0) {
            this.sound(SoundEvents.PARROT_IMITATE_VEX, 2.0F, 0.45F);
         }
      }
      this.was = this.position();
      if (this.tickCount % 26 == 0 && act == REST && this.getDeltaMovement().horizontalDistanceSqr() > 0.002) {
         this.sound(SoundEvents.WOOL_STEP, 1.6F, 0.5F);
      }
   }

   /** The one place where a move is let go of, however it ended. */
   private void changed(int act) {
      this.last = act;
      for (int bit : new int[] {STUCK, BOUNCED, UP, TWICE, SPENT}) {
         if (act != OPEN) {
            this.flag(bit, false);
         }
      }
      if (act != WAKE) {
         this.flag(BENCH, false);
      }
      if (act != ADJOURN && act != RISE && act != TURN && act != WAKE) {
         this.setNoGravity(false);
      }
      this.parried = false;
   }

   /** Moves him along an arc: a robe full of wings does not need stairs. */
   private void glide(Vec3 from, Vec3 to, double k, double high) {
      k = Math.clamp(k, 0, 1);
      double e = k * k * (3 - 2 * k);
      this.setDeltaMovement(Vec3.ZERO);
      this.fallDistance = 0;
      this.setPos(from.x + (to.x - from.x) * e, from.y + (to.y - from.y) * e + high * 4 * e * (1 - e), from.z + (to.z - from.z) * e);
      this.was = this.position();
   }

   private void entering(ServerLevel level) {
      GateStage gate = this.gate();
      ServerPlayer hunter = this.closest();
      if (hunter != null) {
         this.face(hunter.getX(), hunter.getZ(), 10);
      }
      if (this.age % 8 == 1 && this.age < 40) {
         this.sound(SoundEvents.PHANTOM_FLAP, 3.0F, 0.6F);
      }
      if (!this.flag(BENCH)) {
         if (this.age == 30) {
            this.sound(SoundEvents.WOOD_PLACE, 3.0F, 0.5F);
         }
         return;
      }
      if (this.age == 1) {
         this.from = this.position();
         this.setNoGravity(true);
      }
      if (this.age == 46) {
         this.sound(SoundEvents.WOOD_PLACE, 4.0F, 0.5F);
         this.sound(SoundEvents.ANVIL_LAND, 2.0F, 0.5F);
      }
      if (gate != null && this.age >= 54) {
         this.flag(UP, true);
         this.glide(this.from, gate.world(0, 0, -7), (this.age - 54) / 14.0, 1.6);
         if (this.age == 54) {
            this.sound(SoundEvents.ENDER_DRAGON_FLAP, 2.4F, 0.8F);
         }
         if (this.age == 68) {
            this.setNoGravity(false);
            this.flag(UP, false);
            this.sound(SoundEvents.RAVAGER_STEP, 2.4F, 0.6F);
         }
      }
   }

   // ---------------------------------------------------------------- all rise

   private void allRise(ServerLevel level) {
      GateStage gate = this.gate();
      GateD5.Court court = this.court();
      if (gate == null) {
         this.risen = true;
         this.done(20);
         return;
      }
      Vec3 bench = gate.world(0, GateD5Place.BENCH, GateD5Place.BENCHZ + 0.5);
      if (this.age == 1) {
         this.clearFloor();
         this.from = this.position();
         this.setNoGravity(true);
         this.flag(UP, true);
         this.sound(SoundEvents.ENDER_DRAGON_FLAP, 3.0F, 0.7F);
         for (ServerPlayer one : this.hunters(6)) {
            Fight.throwBack(one, this.getX(), this.getZ(), 5, 0.35);
         }
         court.recall();
         if (this.from.distanceTo(bench) > 40) {
            // too far to be seen flying there: he goes up here and comes down there
            level.sendParticles(ParticleTypes.SQUID_INK, this.getX(), this.getY() + 2, this.getZ(), 60, 1, 1.4, 1, 0.1);
            this.from = bench.add(0, 12, -6);
         }
      }
      if (this.age <= 16) {
         this.glide(this.from, bench, this.age / 16.0, 3);
      } else if (this.age < 56) {
         this.glide(bench, bench, 1, 0);
         this.flag(UP, false);
      }
      Vec3 middle = gate.world(0, 0, 0);
      this.face(middle.x, middle.z, 24);
      if (this.age == 24 || this.age == 36 || this.age == 48) {
         this.sound(SoundEvents.WOOD_PLACE, 4.0F, 0.5F);
         this.sound(SoundEvents.ANVIL_LAND, 2.6F, 0.5F);
         Fx.ring(level, this.getX(), this.getY() + 0.2, this.getZ(), WARN);
      }
      if (this.age == 24) {
         court.heads();
      } else if (this.age == 36) {
         court.empties();
      } else if (this.age == 48) {
         court.stands();
      }
      if (this.age >= 56) {
         this.flag(UP, true);
         this.glide(bench, gate.world(0, 0, -7), (this.age - 56) / 13.0, 1.6);
      }
      if (this.age >= 69) {
         this.risen = true;
         this.setNoGravity(false);
         this.flag(UP, false);
         this.again(SENTENCE, 60);
         this.again(ADJOURN, 200);
         this.sound(SoundEvents.RAVAGER_STEP, 2.4F, 0.6F);
         if (this.act() == RISE) {
            this.done(20);
         }
      }
   }

   // ---------------------------------------------------------------- what he chooses

   @Override
   protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
      if (this.gap <= 0 && this.choose(hunter, distance)) {
         return;
      }
      this.stalk(hunter, 3.4, 1.0);
   }

   private boolean choose(ServerPlayer hunter, double distance) {
      GateStage gate = this.gate();
      GateD5.Court court = this.court();
      boolean flat = Math.abs(hunter.getY() - this.getY()) < 3, out = court != null && court.out();
      boolean sits = gate != null && (gate.clear != GateRoll.Clear.HUNT || this.risen);
      if (sits && !out && this.ready(SENTENCE) && this.inCourt()) {
         this.named = this.whom();
         if (this.named != null) {
            this.again(SENTENCE, this.risen ? 440 : 640);
            this.act(SENTENCE);
            return true;
         }
      }
      if (!out && this.phase() >= 2 && this.ready(QUILLS) && distance > 3 && distance < 13 && flat) {
         this.again(QUILLS, 240);
         this.act(QUILLS);
         return true;
      }
      if (!out && this.ready(ADJOURN) && (distance > 6 || !flat || this.random.nextInt(30) == 0)) {
         this.again(ADJOURN, 230);
         this.act(ADJOURN);
         return true;
      }
      if (flat && distance < 4.8) {
         // never the same more than twice
         boolean order = this.strikes >= 2 ? false : this.strikes <= -2 || this.random.nextBoolean();
         this.strikes = order ? Math.max(1, this.strikes + 1) : Math.min(-1, this.strikes - 1);
         this.act(order ? ORDER : WINGS);
         return true;
      }
      return false;
   }

   /** One of the hunters, and never the same one twice running if there is another. */
   private ServerPlayer whom() {
      List<ServerPlayer> all = this.hunters(40);
      if (all.isEmpty()) {
         return null;
      }
      List<ServerPlayer> others = all.stream().filter(p -> p != this.before).toList();
      List<ServerPlayer> from = others.isEmpty() ? all : others;
      this.before = from.get(this.random.nextInt(from.size()));
      return this.before;
   }

   // ---------------------------------------------------------------- what he does

   @Override
   protected void strike(ServerLevel level, int act) {
      ServerPlayer hunter = this.nearest();
      switch (act) {
         case ORDER -> this.order(level, hunter);
         case WINGS -> this.wings(hunter);
         case ADJOURN -> this.adjourn(level, hunter);
         case SENTENCE -> this.sentence(level);
         case QUILLS -> this.quills(level, hunter);
         case RISE -> this.allRise(level);
         case BLINDED -> {
            this.setDeltaMovement(0, this.getDeltaMovement().y, 0);
            if (this.age % 6 == 1) {
               GateD5.stars(level, this);
            }
            if (this.age % 13 == 0) {
               this.sound(SoundEvents.PARROT_HURT, 2.0F, 0.45F);
            }
            if (this.age >= BLIND) {
               this.done(24);
            }
         }
         case OPEN -> {
            this.setDeltaMovement(0, this.getDeltaMovement().y, 0);
            if (this.age % 6 == 1) {
               GateD5.stars(level, this);
            }
            if (this.age >= this.openFor) {
               this.done(20);
            }
         }
         default -> this.done(20);
      }
   }

   private void order(ServerLevel level, ServerPlayer hunter) {
      if (this.age == 1) {
         this.sound(SoundEvents.WOODEN_DOOR_OPEN, 2.0F, 0.5F);
      }
      if (this.age < 17 && hunter != null) {
         this.face(hunter.getX(), hunter.getZ(), 9);
      }
      Vec3 at = this.ahead(3.2);
      if (this.age < 22 && this.age % 3 == 0) {
         circle(level, at.x, this.getY() + 0.15, at.z, 1.7, WARN, 14);
      }
      if (this.age == 22) {
         this.sound(SoundEvents.WOOD_BREAK, 3.0F, 0.5F);
         this.sound(SoundEvents.ANVIL_LAND, 2.0F, 0.5F);
         Fx.ring(level, at.x, this.getY() + 0.2, at.z, WARN);
         level.sendParticles(ParticleTypes.POOF, at.x, this.getY() + 0.1, at.z, 14, 0.9, 0.1, 0.9, 0.05);
         this.swing(5, 60, 1.4F);
         if (this.parried) {
            this.sound(SoundEvents.ANVIL_PLACE, 2.0F, 1.4F);
            this.open(40, BOUNCED);
            return;
         }
         this.flag(SPENT, true);
      }
      if (this.age >= 48) {
         this.rest(26);
      }
   }

   private void wings(ServerPlayer hunter) {
      if (this.age == 1) {
         this.sound(SoundEvents.PARROT_IMITATE_VEX, 2.4F, 0.5F);
      }
      if ((this.age < 11 || this.age > 15 && this.age < 21) && hunter != null) {
         this.face(hunter.getX(), hunter.getZ(), 12);
      }
      if (this.age == 14 || this.age == 23) {
         this.parried = false;
         this.sound(SoundEvents.ENDER_DRAGON_FLAP, 1.8F, 1.1F);
         GateD5Crow.blow(this, this.hunters(9), this.power(this.age == 14 ? 0.7F : 0.6F), 4.6, 130, this.age == 14 ? 1.5 : 4, this.age == 23 ? Wounds.Kind.BLEED : null);
         if (this.parried && this.age == 23) {
            this.open(30, BOUNCED);
            return;
         }
      }
      if (this.age >= 41) {
         this.rest(24);
      }
   }

   private void adjourn(ServerLevel level, ServerPlayer hunter) {
      int warn = this.flag(TWICE) ? 26 : 34, holds = warn - 14;
      if (this.age == 1) {
         this.from = this.position();
         this.spot = hunter == null ? this.position() : hunter.position();
         if (this.ambushed) {
            this.ambushed = false;
            this.from = this.position().add(0, 9, 0);
            this.setPos(this.from);
         }
         this.setNoGravity(true);
         this.flag(UP, true);
         this.sound(SoundEvents.ENDER_DRAGON_FLAP, 2.6F, 0.8F);
         this.sound(SoundEvents.PARROT_IMITATE_PHANTOM, 2.6F, 0.5F);
      }
      this.fallDistance = 0;
      if (this.age <= holds && hunter != null) {
         this.spot = this.landing(hunter.position());
         this.face(hunter.getX(), hunter.getZ(), 20);
      }
      if (this.age < warn && this.age % 3 == 0) {
         circle(level, this.spot.x, this.spot.y + 0.15, this.spot.z, 2.6, WARN, 20);
      }
      Vec3 above = this.spot.add(0, 9, 0);
      if (this.age <= warn - 6) {
         this.glide(this.from, above, this.age / (double)holds, 0);
      } else if (this.age <= warn) {
         double k = (this.age - warn + 6) / 6.0;
         this.setDeltaMovement(Vec3.ZERO);
         this.setPos(above.x, above.y - 9 * k * k, above.z);
         this.was = this.position();
         if (this.age == warn - 5) {
            this.sound(SoundEvents.PHANTOM_SWOOP, 3.0F, 0.6F);
         }
      }
      if (this.age == warn) {
         this.setNoGravity(false);
         this.flag(UP, false);
         this.sound(SoundEvents.RAVAGER_STEP, 3.0F, 0.5F);
         this.sound(SoundEvents.ROOTED_DIRT_BREAK, 3.0F, 0.5F);
         Fx.ring(level, this.getX(), this.getY() + 0.2, this.getZ(), WARN);
         level.sendParticles(ParticleTypes.POOF, this.getX(), this.getY() + 0.2, this.getZ(), 26, 1.6, 0.1, 1.6, 0.06);
         Fight.burst(this, this.getX(), this.getY(), this.getZ(), 2.6, this.power(1.5F), 5);
         if (this.risen && !this.flag(TWICE)) {
            this.act(ADJOURN);
            this.last = ADJOURN;
            this.flag(TWICE, true);
            return;
         }
         this.open(50, STUCK);
      }
   }

   /** Where he may come down: on ground, and in the court while the court sits. */
   private Vec3 landing(Vec3 at) {
      GateStage gate = this.gate();
      if (gate != null && this.inCourt()) {
         double x = gate.x(at.x), z = gate.z(at.z), d = Math.hypot(x, z);
         if (d > 13.5) {
            x *= 13.5 / d;
            z *= 13.5 / d;
         }
         if (z < -9.5 && Math.abs(x) < 9.5) {
            z = -9.5;
         }
         at = gate.world(x, gate.y(at.y), z);
      }
      double y = GateA3Creature.ground(this.level(), at.x, at.y, at.z, 6);
      return Double.isNaN(y) ? this.spot : new Vec3(at.x, y, at.z);
   }

   private void sentence(ServerLevel level) {
      this.setDeltaMovement(0, this.getDeltaMovement().y, 0);
      GateD5.Court court = this.court();
      if (this.named == null || !this.named.isAlive() || court == null) {
         this.done(20);
         return;
      }
      this.face(this.named.getX(), this.named.getZ(), 12);
      if (this.age == 2) {
         this.sound(SoundEvents.BOOK_PAGE_TURN, 3.0F, 0.6F);
      }
      if (this.age == 14) {
         court.name(this.named);
         this.sound(SoundEvents.PARROT_IMITATE_RAVAGER, 3.0F, 0.5F);
      }
      if (this.age > 14 && this.age < 40 && this.age % 4 == 0) {
         circle(level, this.named.getX(), this.named.getY() + 0.15, this.named.getZ(), 1.1, WARN, 12);
      }
      if (this.age == 40) {
         this.sound(SoundEvents.WOOD_PLACE, 4.0F, 0.5F);
         this.sound(SoundEvents.ANVIL_LAND, 2.4F, 0.5F);
         court.goes(this.named);
         GateStage gate = this.gate();
         if (this.risen && gate.party >= 3) {
            ServerPlayer other = this.whom();
            if (other != null && other != this.named) {
               gate.after(30, () -> {
                  if (this.isAlive() && other.isAlive()) {
                     court.name(other);
                     court.goes(other);
                  }
               });
            }
         }
      }
      if (this.age >= 56) {
         this.done(30);
      }
   }

   /** Five rows of feathers, fanned out from him, struck into the ground like pens. The way through is between them. */
   private void quills(ServerLevel level, ServerPlayer hunter) {
      GateStage gate = this.gate();
      if (this.age < 8 && hunter != null) {
         this.face(hunter.getX(), hunter.getZ(), 20);
      }
      if (this.age == 1) {
         this.sound(SoundEvents.PHANTOM_FLAP, 3.0F, 0.5F);
      }
      if (this.age == 8) {
         for (int row = -2; row <= 2; row++) {
            Vec3 way = GateA3Creature.way(this.getYRot() + row * 27);
            for (int i = 0; i < 5; i++) {
               Vec3 at = this.position().add(way.scale(2.8 + i * 2.2));
               double y = GateA3Creature.ground(level, at.x, this.getY(), at.z, 3);
               if (Double.isNaN(y)) {
                  break;
               }
               int ticks = 16 + i * 3;
               this.markExactly(at.x, y, at.z, 0.95, ticks, 0.8F, WARN, () -> {
                  if (gate != null) {
                     gate.prop("quill", gate.x(at.x), gate.y(y), gate.z(at.z), this.random.nextInt(360), 0).passing(46);
                  }
                  level.playSound(null, at.x, y, at.z, SoundEvents.ARROW_HIT, net.minecraft.sounds.SoundSource.HOSTILE, 1.2F, 0.7F);
               });
            }
         }
      }
      if (this.age >= 50) {
         this.rest(30);
      }
   }
}
