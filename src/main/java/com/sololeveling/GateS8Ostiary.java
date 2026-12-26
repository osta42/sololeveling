package com.sololeveling;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * The Ostiary, who keeps the doors: a man under a lintel, with door leaves for wings and an arch with light in it for a face.
 * He turns his key, one of eight doors opens, and its gate's rule holds everywhere. (docs/gates/s8-where-gates-go.md)
 */
public final class GateS8Ostiary extends GateLord {
   public static final int SWEEP = FIRST, LOCK = FIRST + 1, JAWS = FIRST + 2, THROUGH = FIRST + 3, TURNKEY = FIRST + 4, REAP = FIRST + 5;
   public static final int OPEN = GateS8Folk.OPEN;
   /** For his art: the key sits in the floor; he stands still because he is looked at; he is in no place at all; the key has turned back in his hand; struck by the hammer. */
   public static final int STUCK = 0, STILL = 1, GONE = 2, JAMMED = 3, FELLED = 4;
   private static final int WARN = GateS8Folk.WARN;

   private final int[] ready = new int[8];
   private int openFor, last = SLEEP, strikes, lonely, out = -1;
   private boolean parried, byRule;
   private Vec3 aim = Vec3.ZERO;

   public GateS8Ostiary(EntityType<? extends GateS8Ostiary> type, Level level) {
      super(type, level, BossEvent.BossBarColor.PURPLE);
   }

   @Override
   public String shape() {
      return "ostiary";
   }

   @Override
   protected int waking() {
      return 100;
   }

   @Override
   protected int turns() {
      return this.phase() == 2 ? 70 : 90;
   }

   @Override
   protected int dying() {
      return 76;
   }

   @Override
   protected double throwing() {
      return 4.5;
   }

   @Override
   protected boolean kicks() {
      return this.act() != OPEN && this.act() != THROUGH && !this.flag(STILL);
   }

   private GateStage gate() {
      return this.stage instanceof GateStage gate ? gate : null;
   }

   private GateS8Run run() {
      GateStage gate = this.gate();
      return gate == null ? null : GateS8.of(gate);
   }

   private int rule() {
      GateS8Run run = this.run();
      return run == null ? -1 : run.rule();
   }

   private boolean ready(int act) {
      return this.tickCount >= this.ready[act - FIRST];
   }

   private void again(int act, int ticks) {
      this.ready[act - FIRST] = this.tickCount + ticks;
   }

   private void open(int ticks, int how) {
      this.openFor = ticks;
      this.act(OPEN);
      this.last = OPEN;
      this.flags(how);
   }

   private void flags(int only) {
      for (int bit = STUCK; bit <= FELLED; bit++) {
         this.flag(bit, bit == only);
      }
   }

   // ---------------------------------------------------------------- what the doors do with him

   /** A blow of a rule: no weapon turns it aside. */
   boolean burns(ServerPlayer one, float power) {
      return this.burnt(one, power);
   }

   void marks(Vec3 at, double radius, int ticks, float power, int colour, Runnable then) {
      this.markExactly(at.x, at.y, at.z, radius, ticks, power, colour, then);
   }

   /** A sword out of the last door: true if it was parried. */
   boolean sword(ServerPlayer one, float power) {
      boolean before = this.parried;
      this.parried = false;
      Fight.hurt(one, this.damageSources().mobAttack(this), this.power(power));
      boolean now = this.parried;
      this.parried = before;
      return now;
   }

   private void byRule(float share) {
      this.byRule = true;
      try {
         this.roomHurt(this.getMaxHealth() * share);
      } finally {
         this.byRule = false;
      }
   }

   /** It came back to him. */
   void cut() {
      if (this.isAlive() && this.act() != TURN) {
         this.sound(SoundEvents.TRIDENT_HIT, 2.0F, 0.8F);
         this.byRule(0.01F);
      }
   }

   /** The hammer has found him. */
   void hammered() {
      if (this.isAlive() && this.act() != TURN && !this.flag(GONE)) {
         this.sound(SoundEvents.ANVIL_LAND, 4.0F, 0.6F);
         this.byRule(0.03F);
         if (this.act() != TURN) {
            this.open(60, FELLED);
         }
      }
   }

   /** Somebody has shut the door he had opened: the key turns back in his hand. */
   void turnedBack() {
      if (this.isAlive() && this.act() != TURN && this.act() != WAKE) {
         this.sound(SoundEvents.CHAIN_BREAK, 4.0F, 0.6F);
         this.sound(SoundEvents.IRON_TRAPDOOR_CLOSE, 4.0F, 0.6F);
         this.open(70, JAMMED);
      }
   }

   // ---------------------------------------------------------------- what can touch him

   @Override
   protected boolean untouched(DamageSource source) {
      return this.flag(GONE) || super.untouched(source);
   }

   @Override
   public boolean hurt(DamageSource source, float amount) {
      if (!this.level().isClientSide && !this.byRule) {
         GateS8Run run = this.run();
         if (this.act() == OPEN) {
            amount *= 1.25F;
         } else if (run != null) {
            amount *= switch (run.rule()) {
               case GateS8Place.LAMP -> run.lit(this) ? 1.4F : 0.35F;
               case GateS8Place.FIELD -> this.flag(STILL) ? 0.35F : 1;
               case GateS8Place.BLOSSOM -> run.budding() > 0 ? 0.5F : 1;
               default -> 1;
            };
            if (amount > 0 && this.flag(STILL) && this.tickCount % 3 == 0) {
               this.sound(SoundEvents.WOOD_HIT, 1.6F, 0.6F);
            }
         }
         // on his own ground he is hard to reach from outside it
         if (run != null && source.getSourcePosition() != null && this.home() && !run.near(source.getSourcePosition())) {
            amount *= 0.3F;
         }
      }
      return super.hurt(source, amount);
   }

   /** He is where he belongs: on the round floor. */
   private boolean home() {
      GateStage gate = this.gate();
      return gate != null && Math.hypot(gate.x(this.getX()), gate.z(this.getZ()) - GateS8Place.CZ) < 30;
   }

   @Override
   protected void parried(ServerPlayer player) {
      this.parried = true;
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource source) {
      return SoundEvents.DEEPSLATE_BRICKS_HIT;
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SoundEvents.CHAIN_PLACE;
   }

   // ---------------------------------------------------------------- every tick

   @Override
   protected void woken(ServerLevel level) {
      this.again(JAWS, 200);
      this.again(THROUGH, 100);
      this.again(TURNKEY, 150);
   }

   @Override
   protected void always(ServerLevel level) {
      super.always(level);
      int act = this.act();
      if (act != this.last) {
         this.last = act;
         this.parried = false;
         if (act != OPEN) {
            this.flags(-1);
         }
      }
      if (act != REST || this.rule() != GateS8Place.FIELD) {
         if (this.flag(STILL)) {
            this.flag(STILL, false);
         }
      }
      if (act == WAKE) {
         this.entering(level);
      }
      if (act == REST) {
         if (this.tickCount % 22 == 0 && this.getDeltaMovement().horizontalDistanceSqr() > 0.001) {
            this.sound(SoundEvents.DEEPSLATE_STEP, 2.4F, 0.5F);
         }
         if (this.tickCount % 90 == 0) {
            this.sound(SoundEvents.CHAIN_STEP, 1.4F, 0.6F);
         }
      }
   }

   /** The arch comes up out of the floor first, then the lintel, then he. */
   private void entering(ServerLevel level) {
      if (this.age % 12 == 1 && this.age < 78) {
         this.sound(SoundEvents.DEEPSLATE_BREAK, 3.0F, 0.5F);
         level.sendParticles(ParticleTypes.POOF, this.getX(), this.getY() + 0.1, this.getZ(), 14, 1.4, 0.1, 1.4, 0.03);
      }
      if (this.age == 82) {
         this.sound(SoundEvents.BELL_BLOCK, 5.0F, 0.5F);
         this.sound(SoundEvents.ANVIL_LAND, 2.0F, 0.5F);
      }
   }

   // ---------------------------------------------------------------- the next phase

   @Override
   protected void turning(ServerLevel level, int phase) {
      GateStage gate = this.gate();
      if (this.age == 1) {
         this.clearFloor();
         this.flags(-1);
         this.sound(SoundEvents.CHAIN_FALL, 4.0F, 0.5F);
         this.sound(SoundEvents.DEEPSLATE_BREAK, 4.0F, 0.5F);
         for (ServerPlayer one : this.hunters(5)) {
            Fight.throwBack(one, this.getX(), this.getZ(), 4, 0.3);
         }
      }
      ServerPlayer hunter = this.closest();
      if (hunter != null) {
         this.face(hunter.getX(), hunter.getZ(), 8);
      }
      if (this.age == 30) {
         this.sound(SoundEvents.WOODEN_DOOR_OPEN, 5.0F, 0.5F);
         this.sound(SoundEvents.ENDER_DRAGON_FLAP, 4.0F, 0.5F);
      }
      if (gate != null && phase >= 3 && this.age % 16 == 0) {
         gate.sound(SoundEvents.DEEPSLATE_BRICKS_BREAK, 0, -4, GateS8Place.CZ, 6.0F, 0.5F);
      }
      this.again(TURNKEY, 20);
      this.again(THROUGH, 160);
   }

   // ---------------------------------------------------------------- what he chooses

   private boolean mine(ServerPlayer hunter) {
      // on the same piece as he
      GateS8Run run = this.run();
      return run == null || run.piece(this.getX(), this.getZ()) == run.piece(hunter.getX(), hunter.getZ()) && Math.abs(hunter.getY() - this.getY()) < 6;
   }

   @Override
   protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
      GateStage gate = this.gate();
      GateS8Run run = this.run();
      ServerPlayer one = hunter;
      if (gate != null && !this.mine(hunter)) {
         one = this.hunters(70).stream().filter(this::mine).findFirst().orElse(null);
      }
      if (one == null) {
         this.waits(gate, run, hunter);
         return;
      }
      this.lonely = 0;
      double far = flat(this.getX(), this.getZ(), one);
      if (this.rule() == GateS8Place.FIELD && run != null) {
         // he is what stands in the field: he moves when nobody looks
         boolean still = run.watched(this);
         this.flag(STILL, still);
         if (still) {
            this.getNavigation().stop();
            this.setDeltaMovement(0, this.getDeltaMovement().y, 0);
         } else if (far < 6.4 && this.gap <= 0) {
            this.act(REAP);
         } else {
            this.stalk(one, 4.5, 2);
         }
         return;
      }
      if (this.gap <= 0 && this.choose(one, far, run)) {
         return;
      }
      if (this.firmTo(one)) {
         this.stalk(one, 4.6, 1);
      } else {
         this.getNavigation().stop();
         this.face(one.getX(), one.getZ(), 8);
      }
   }

   private boolean firmTo(ServerPlayer one) {
      Vec3 way = one.position().subtract(this.position()).multiply(1, 0, 1);
      return way.length() < 5 || !Double.isNaN(GateA3Creature.ground(this.level(), this.getX() + way.normalize().x * 2.4, this.getY() + 0.6, this.getZ() + way.normalize().z * 2.4, 3));
   }

   /** Nobody is where he is. On his own ground he waits; in a hunt he goes to them by the doors. */
   private void waits(GateStage gate, GateS8Run run, ServerPlayer hunter) {
      this.getNavigation().stop();
      this.face(hunter.getX(), hunter.getZ(), 4);
      if (gate == null || run == null || gate.clear != GateRoll.Clear.HUNT || this.phase() > 1 || ++this.lonely < 400) {
         return;
      }
      this.lonely = 0;
      BlockPos to = GateS8Run.place(run.piece(hunter.getX(), hunter.getZ()));
      ServerLevel level = gate.level;
      level.sendParticles(ParticleTypes.REVERSE_PORTAL, this.getX(), this.getY() + 4, this.getZ(), 120, 1, 3, 1, 0.1);
      this.sound(SoundEvents.IRON_DOOR_CLOSE, 3.0F, 0.5F);
      gate.move(this, to.getX(), to.getY(), to.getZ());
      level.sendParticles(ParticleTypes.REVERSE_PORTAL, this.getX(), this.getY() + 4, this.getZ(), 120, 1, 3, 1, 0.1);
      this.sound(SoundEvents.IRON_DOOR_OPEN, 5.0F, 0.5F);
      this.sound(SoundEvents.BELL_BLOCK, 4.0F, 0.5F);
      this.gap = 40;
   }

   private boolean choose(ServerPlayer hunter, double distance, GateS8Run run) {
      boolean rules = run != null && this.home();
      if (rules && this.ready(TURNKEY) && run.ready() && run.next(this.phase()) >= 0) {
         this.act(TURNKEY);
         return true;
      }
      if (rules && this.phase() >= 2 && this.ready(THROUGH) && (distance > 9 || this.random.nextInt(4) == 0)) {
         this.again(THROUGH, 300);
         this.act(THROUGH);
         return true;
      }
      if (this.ready(JAWS) && distance < 24) {
         this.again(JAWS, this.phase() >= 3 ? 170 : 220);
         this.act(JAWS);
         return true;
      }
      if (distance < 9 && Math.abs(hunter.getY() - this.getY()) < 3.5) {
         // never the same more than twice
         boolean sweep = distance < 7.6 && this.strikes < 2 && (this.strikes <= -2 || this.random.nextBoolean());
         this.strikes = sweep ? Math.max(1, this.strikes + 1) : Math.min(-1, this.strikes - 1);
         this.act(sweep ? SWEEP : LOCK);
         return true;
      }
      return false;
   }

   // ---------------------------------------------------------------- what he does

   @Override
   protected void strike(ServerLevel level, int act) {
      ServerPlayer hunter = this.nearest();
      if (this.age > 3 && act != OPEN) {
         this.setDeltaMovement(this.getDeltaMovement().multiply(0.6, 1, 0.6));
      }
      switch (act) {
         case SWEEP -> this.sweep(level, hunter);
         case LOCK -> this.lock(level, hunter);
         case JAWS -> this.jaws(level, hunter);
         case THROUGH -> this.through(level, hunter);
         case TURNKEY -> this.turnkey(level, hunter);
         case REAP -> this.reap(level, hunter);
         case OPEN -> {
            this.setDeltaMovement(0, this.getDeltaMovement().y, 0);
            if (this.age % 6 == 1) {
               GateS8Folk.stars(level, this, this.flag(FELLED) ? 0.75 : 1.02);
            }
            if (this.age >= this.openFor) {
               this.done(18);
            }
         }
         default -> this.done(20);
      }
   }

   private void sweep(ServerLevel level, ServerPlayer hunter) {
      if ((this.age < 16 || this.age > 24 && this.age < 36) && hunter != null) {
         this.face(hunter.getX(), hunter.getZ(), 8);
      }
      if (this.age == 1) {
         this.sound(SoundEvents.CHAIN_PLACE, 3.0F, 0.5F);
      }
      if (this.age % 4 == 1 && this.age < 42) {
         GateS8Folk.bow(level, this, 8.5, 170, WARN);
      }
      if (this.age == 22 || this.age == 42) {
         boolean first = this.age == 22;
         this.parried = false;
         this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 4.0F, 0.4F);
         this.sound(SoundEvents.TRIDENT_RIPTIDE_1.value(), 2.0F, 0.6F);
         GateS8Folk.blow(this, this.hunters(12), this.power(first ? 1.1F : 0.9F), 8.5, 170, first ? 2 : 5, null);
         if (this.parried) {
            this.sound(SoundEvents.ANVIL_LAND, 3.0F, 1.2F);
            this.open(40, -1);
            return;
         }
      }
      if (this.age >= 68) {
         this.done(16);
      }
   }

   private void lock(ServerLevel level, ServerPlayer hunter) {
      if (this.age == 1) {
         this.sound(SoundEvents.CHAIN_FALL, 3.0F, 0.5F);
         this.aim = this.ahead(5);
      }
      if (this.age < 18) {
         if (hunter != null) {
            this.face(hunter.getX(), hunter.getZ(), 8);
            Vec3 way = GateA3Creature.way(this.getYRot());
            double far = Math.clamp(flat(this.getX(), this.getZ(), hunter), 3, 8);
            this.aim = this.position().add(way.x * far, 0, way.z * far);
         }
      }
      double x = this.aim.x, y = this.getY() + 0.12, z = this.aim.z;
      if (this.age % 4 == 1 && this.age < 28) {
         GateA3Creature.ring(level, x, y, z, 3.4, WARN, 30);
      }
      if (this.age % 4 == 1 && this.age >= 14 && this.age < 40) {
         GateA3Creature.ring(level, x, y, z, 6, 0xFF9AFF, 46);
      }
      if (this.age == 28) {
         this.flag(STUCK, true);
         this.sound(SoundEvents.ANVIL_LAND, 4.0F, 0.5F);
         level.sendParticles(ParticleTypes.POOF, x, y, z, 30, 1.6, 0.1, 1.6, 0.06);
         for (ServerPlayer one : this.hunters(14)) {
            if (flat(x, z, one) < 3.5 && Math.abs(one.getY() - this.getY()) < 3 && this.burnt(one, 1.5F)) {
               Fight.throwBack(one, x, z, 4, 0.4);
            }
         }
      }
      if (this.age == 40) {
         this.sound(SoundEvents.IRON_DOOR_CLOSE, 5.0F, 0.4F);
         this.sound(SoundEvents.DEEPSLATE_BRICKS_BREAK, 4.0F, 0.5F);
         for (int i = 0; i < 40; i++) {
            double a = i * Math.PI / 20;
            level.sendParticles(ParticleTypes.REVERSE_PORTAL, x + Math.cos(a) * 5, y, z + Math.sin(a) * 5, 2, 0.4, 0.2, 0.4, 0.05);
         }
         for (ServerPlayer one : this.hunters(18)) {
            if (flat(x, z, one) < 6.1 && one.getY() - this.getY() < 0.6 && one.getY() - this.getY() > -2 && this.burnt(one, 0.7F)) {
               Fight.throwBack(one, x, z, 3, 0.35);
            }
         }
      }
      if (this.age == 46) {
         // it sits fast
         this.open(46, STUCK);
      }
   }

   private void jaws(ServerLevel level, ServerPlayer hunter) {
      GateStage gate = this.gate();
      if (hunter != null && this.age < 28) {
         this.face(hunter.getX(), hunter.getZ(), 6);
      }
      if (this.age == 1) {
         this.sound(SoundEvents.WOODEN_DOOR_OPEN, 3.0F, 0.5F);
      }
      if (this.age == 6 && gate != null) {
         List<ServerPlayer> all = new ArrayList<>(this.hunters(26));
         java.util.Collections.shuffle(all, new java.util.Random(this.random.nextLong()));
         for (int i = 0; i < Math.min(all.size(), gate.party > 1 ? 2 : 1); i++) {
            ServerPlayer one = all.get(i);
            Vec3 at = one.position();
            float yaw = one.getYRot() + (this.random.nextBoolean() ? 0 : 90);
            gate.prop("jaws", gate.x(at.x), gate.y(at.y), gate.z(at.z), yaw, 0).passing(56);
            level.playSound(null, at.x, at.y, at.z, SoundEvents.WOODEN_DOOR_OPEN, SoundSource.HOSTILE, 2.4F, 0.6F);
            Vec3 way = GateA3Creature.way(yaw);
            for (int k = 0; k < 7; k++) {
               // the ground between them
               gate.after(1 + k * 3, () -> GateA3Creature.lane(level, at.subtract(way.scale(1.7)), way.x, way.z, 3.4, 5.4, WARN));
            }
            gate.after(22, () -> {
               level.playSound(null, at.x, at.y, at.z, SoundEvents.IRON_DOOR_CLOSE, SoundSource.HOSTILE, 3.0F, 0.6F);
               for (ServerPlayer p : this.isAlive() ? this.hunters(60) : List.<ServerPlayer>of()) {
                  double x = p.getX() - at.x, z = p.getZ() - at.z;
                  if (Math.abs(x * way.x + z * way.z) < 1.8 && Math.abs(x * way.z - z * way.x) < 2.7 && Math.abs(p.getY() - at.y) < 3 && this.burnt(p, 1.2F)) {
                     Wounds.add(p, Wounds.Kind.BLEED, this, 1);
                  }
               }
            });
         }
      }
      if (this.age >= 52) {
         this.done(18);
      }
   }

   /** He folds up into his own arch; a door across the floor lights up; he comes out of it and thrusts. */
   private void through(ServerLevel level, ServerPlayer hunter) {
      GateStage gate = this.gate();
      GateS8Run run = this.run();
      if (this.age == 1) {
         this.out = -1;
         this.sound(SoundEvents.ENDER_EYE_DEATH, 4.0F, 0.5F);
      }
      if (this.age == 14) {
         this.flag(GONE, true);
         level.sendParticles(ParticleTypes.REVERSE_PORTAL, this.getX(), this.getY() + 4, this.getZ(), 140, 0.8, 3, 0.8, 0.1);
         this.sound(SoundEvents.IRON_DOOR_CLOSE, 4.0F, 0.6F);
         if (run != null && hunter != null) {
            this.out = run.lights(hunter);
         }
      }
      if (this.age > 14 && this.age < 36) {
         this.setDeltaMovement(0, 0, 0);
         if (this.out < 0 && this.age % 4 == 0 && gate != null) {
            // no door is left: he will come up where the floor is brightest
            Vec3 at = gate.world(0, 0, GateS8Place.CZ);
            GateA3Creature.ring(level, at.x, at.y + 0.1, at.z, 2.4, WARN, 26);
         }
      }
      if (this.age == 36) {
         if (gate != null && run != null) {
            Vec3 in = this.out < 0 ? Vec3.ZERO : GateS8Run.inwards(this.out);
            double[] at = this.out < 0 ? new double[] {0, GateS8Place.CZ} : GateS8Place.door(this.out);
            gate.move(this, at[0] + in.x * 3.4, 0, at[1] + in.z * 3.4);
         }
         this.flag(GONE, false);
         if (hunter != null) {
            this.face(hunter.getX(), hunter.getZ(), 180);
         }
         this.sound(SoundEvents.IRON_DOOR_OPEN, 5.0F, 0.5F);
      }
      Vec3 way = GateA3Creature.way(this.getYRot());
      if (this.age >= 36 && this.age < 50) {
         if (hunter != null && this.age < 42) {
            this.face(hunter.getX(), hunter.getZ(), 12);
         }
         if (this.age % 3 == 0) {
            GateA3Creature.lane(level, this.position(), way.x, way.z, 13, 3, WARN);
         }
      }
      if (this.age == 50) {
         this.sound(SoundEvents.TRIDENT_THROW.value(), 5.0F, 0.4F);
         this.sound(SoundEvents.ANVIL_PLACE, 3.0F, 0.5F);
         for (ServerPlayer one : GateA3Creature.inLane(this, this.hunters(16), way, 13.2, 3)) {
            if (Fight.hurt(one, this.damageSources().mobAttack(this), this.power(1.4F))) {
               Fight.throwBack(one, this.getX(), this.getZ(), 5, 0.4);
            }
         }
         if (this.parried) {
            this.open(50, -1);
            return;
         }
      }
      if (this.age >= 84) {
         this.done(14);
      }
   }

   private void turnkey(ServerLevel level, ServerPlayer hunter) {
      GateS8Run run = this.run();
      if (this.age == 1) {
         this.sound(SoundEvents.CHAIN_PLACE, 4.0F, 0.5F);
         this.out = run == null ? -1 : run.next(this.phase());
      }
      if (this.age < 30 && this.out >= 0 && this.gate() != null) {
         // he turns to the door he means
         double[] at = GateS8Place.door(this.out);
         Vec3 to = this.gate().world(at[0], 0, at[1]);
         this.face(to.x, to.z, 10);
      }
      if (this.age == 34) {
         this.sound(SoundEvents.IRON_TRAPDOOR_OPEN, 5.0F, 0.4F);
         this.sound(SoundEvents.BELL_BLOCK, 5.0F, 0.5F);
         if (run != null) {
            run.opens(this.out);
         }
      }
      if (this.age > 40 && this.age % 8 == 0) {
         GateS8Folk.stars(level, this, 1.02);
      }
      if (this.age >= 84) {
         this.again(TURNKEY, 40);
         this.done(10);
      }
   }

   /** What he does when nobody looks. */
   private void reap(ServerLevel level, ServerPlayer hunter) {
      if (this.age == 1) {
         this.sound(SoundEvents.CROP_BREAK, 4.0F, 0.4F);
         this.sound(SoundEvents.CHAIN_PLACE, 3.0F, 0.7F);
      }
      if (this.age < 14 && hunter != null) {
         this.face(hunter.getX(), hunter.getZ(), 10);
      }
      if (this.age % 4 == 1 && this.age < 24) {
         GateA3Creature.ring(level, this.getX(), this.getY() + 0.15, this.getZ(), 7.5, 0xFFC030, 60);
      }
      if (this.age == 24) {
         this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 5.0F, 0.3F);
         this.sound(SoundEvents.TRIDENT_RIPTIDE_2.value(), 3.0F, 0.6F);
         GateS8Folk.blow(this, this.hunters(11), this.power(1.4F), 7.5, 361, 5, Wounds.Kind.BLEED);
         this.open(56, -1);
      }
   }
}
