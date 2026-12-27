package com.sololeveling;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/**
 * The Goad (docs/gates/b6-walking-hill.md, section 9): he has driven the giant for so long that he has grown into its neck. In
 * the first half he sits there and fights with his reach; then he tears loose and walks. Who pulls out his spurs makes him
 * reel, and gives the giant a hand free.
 */
public final class GateB6Goad extends GateLord {
   public static final int PRICK = FIRST, LASH = FIRST + 1, FLINCH = FIRST + 2, HAUL = FIRST + 3, REIN = FIRST + 4, CHARGE = FIRST + 5, DRIVE = FIRST + 6, STORM = FIRST + 7, SPENT = FIRST + 8, GRASPED = FIRST + 9;
   /** Ticks: both thrusts; the lash; the goad going in, and once more for each of a storm; the haul; the rein and the ring after it; the charge begins, and at most how long it runs; the spurs go in; the turn. */
   public static final int ONE = 16, TWO = 30, LASHES = 18, GOES = 24, EACH = 30, HAULS = 84, REINS = 20, PULLS = 10, STAMPS = 16, RUNS = 24, RUNNING = 20, DRIVES = 40, TURNS = 60;
   public static final double LONG = 11, REACH = 8.5, STRIPS = 22, FAR = 40, WAVE = 1.5, REIN_LANE = 13, CHARGE_LANE = 17, STAMP = 3.6;
   /** Torn loose of his seat; one long strip instead of many; the rein has caught somebody. */
   public static final int LOOSE = 0, SINGLE = 1, CAUGHT = 2;
   private static final int[] LASTS = {30, 34, 44, 50, 60, 70, 90};
   private int spent = 34, flinch = 100, haul = 260, rein = 160, charge = 90, storm = 120, last, afar, away;
   private boolean stuck;
   private Vec3 hold;
   private ServerPlayer pulled;
   private final Set<UUID> hit = new HashSet<>();

   public GateB6Goad(EntityType<? extends GateB6Goad> type, Level level) {
      super(type, level, BossEvent.BossBarColor.RED);
   }

   @Override
   public String shape() {
      return "lord";
   }

   private GateStage gate() {
      return this.stage instanceof GateStage gate ? gate : null;
   }

   private GateB6Harness harness() {
      GateStage gate = this.gate();
      return gate != null && gate.gate instanceof GateB6 plan ? plan.harness(gate) : null;
   }

   boolean loose() {
      return this.flag(LOOSE);
   }

   /** He has his legs again: from the turn on, and in a hunt from the start. */
   void tear() {
      this.flag(LOOSE, true);
      if (this.harness() != null) {
         this.harness().loose();
      }
   }

   @Override
   protected int turns() {
      return TURNS;
   }

   @Override
   protected double throwing() {
      return 4.0;
   }

   // ---------------------------------------------------------------- what can be done to him

   @Override
   protected boolean canReel() {
      return this.act() != SPENT && this.act() != GRASPED && this.act() != DRIVE && super.canReel();
   }

   @Override
   public boolean hurt(DamageSource source, float amount) {
      return super.hurt(source, !this.level().isClientSide && source.getEntity() != null && this.act() == SPENT ? amount * 1.3F : amount);
   }

   private void open(int ticks) {
      this.spent = ticks;
      this.act(SPENT);
   }

   /** How long he stands open now, for his art. */
   public int lasts() {
      for (int i = 0; i < LASTS.length; i++) {
         if (this.flag(8 + i)) {
            return LASTS[i];
         }
      }
      return 34;
   }

   @Override
   protected void act(int act) {
      if (act != this.act() && !this.level().isClientSide) {
         this.leave(act);
      }
      if (act == SPENT) {
         for (int i = 0; i < LASTS.length; i++) {
            this.flag(8 + i, LASTS[i] == this.spent);
         }
      }
      super.act(act);
   }

   /** Tidies up after what he did, however it ended. */
   private void leave(int next) {
      if (this.act() == DRIVE && this.harness() != null) {
         this.harness().driven(this.age >= DRIVES);
      }
      if (this.act() == GRASPED && this.hold != null) {
         this.setPos(this.hold.x, this.hold.y, this.hold.z);
      }
      this.flag(CAUGHT, false);
      if (next != FLINCH) {
         this.flag(SINGLE, false);
      }
      this.pulled = null;
      this.noPhysics = false;
      this.setNoGravity(false);
   }

   @Override
   public void die(DamageSource source) {
      if (!this.level().isClientSide) {
         this.leave(REST);
      }
      super.die(source);
   }

   /** One of his chains has been jerked: he reels. False if nothing can reach him now. */
   boolean tugged(int ticks) {
      int act = this.act();
      if (!this.isAlive() || act == SLEEP || act == WAKE || act == TURN || act == GRASPED) {
         return false;
      }
      this.sound(SoundEvents.CHAIN_BREAK, 2.4F, 0.6F);
      this.sound(SoundEvents.RAVAGER_HURT, 2.0F, 1.2F);
      this.open(ticks);
      return true;
   }

   /** The hand has closed on him. */
   void grasped(Vec3 at) {
      if (!this.isAlive() || this.act() == TURN || this.act() == WAKE) {
         return;
      }
      this.act(GRASPED);
      this.hold = at;
   }

   /** One of his own boulders. */
   void stoned() {
      if (this.isAlive() && this.act() != TURN && this.act() != GRASPED && this.act() != WAKE) {
         this.sound(SoundEvents.ANVIL_LAND, 1.4F, 0.6F);
         this.open(50);
      }
   }

   void rolls(ServerPlayer hunter, double fromX, double fromZ) {
      if (this.burnt(hunter, 0.9F)) {
         Fight.throwBack(hunter, fromX, fromZ, 3.0, 0.35);
      }
   }

   void ring(Vec3 at, double radius, int ticks, float share) {
      this.markExactly(at.x, at.y, at.z, radius, ticks, share, GateB6.VIOLET, null);
   }

   // ---------------------------------------------------------------- every tick

   @Override
   protected void always(ServerLevel level) {
      super.always(level);
      this.flinch--;
      this.haul--;
      this.rein--;
      this.charge--;
      this.storm--;
      GateStage gate = this.gate();
      if (gate != null && this.isAlive() && !this.loose() && this.act() != GRASPED) {
         // grown in: he does not leave it, and nothing moves him
         Vec3 seat = gate.world(0, 0, GateB6Shapes.SEAT);
         this.setPos(seat.x, seat.y, seat.z);
         this.setDeltaMovement(Vec3.ZERO);
      }
   }

   private boolean on(double x, double z) {
      GateStage gate = this.gate();
      return gate != null && GateB6Harness.ground(gate.x(x), gate.z(z));
   }

   private void begin(int act) {
      this.last = act;
      this.act(act);
   }

   @Override
   protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
      GateStage gate = this.gate();
      GateB6Harness harness = this.harness();
      if (gate == null || harness == null) {
         return;
      }
      boolean here = this.on(this.getX(), this.getZ()), there = this.on(hunter.getX(), hunter.getZ());
      this.afar = distance > (this.loose() ? 18 : 15) || !this.hasLineOfSight(hunter) ? this.afar + 1 : 0;
      this.away = there ? 0 : this.away + 1;
      if (this.gap <= 0 && this.choose(gate, harness, hunter, distance, here, there)) {
         return;
      }
      if (!this.loose()) {
         this.face(hunter.getX(), hunter.getZ(), 7.0F);
         return;
      }
      if (gate.clear != GateRoll.Clear.PURGE && this.phase() > 1 && !there && this.away < 240) {
         // from half on the shoulders are his ground
         Vec3 home = gate.world(0, 0, -34);
         if (this.position().distanceToSqr(home) > 9.0) {
            if (this.tickCount % 8 == 0 || this.getNavigation().isDone()) {
               this.getNavigation().moveTo(home.x, home.y, home.z, 1.1);
            }
         } else {
            this.getNavigation().stop();
            this.face(hunter.getX(), hunter.getZ(), 8.0F);
         }
         return;
      }
      this.stalk(hunter, 5.0, distance > 12.0 ? 1.4 : 1.0);
   }

   private boolean choose(GateStage gate, GateB6Harness harness, ServerPlayer hunter, double distance, boolean here, boolean there) {
      boolean sees = this.hasLineOfSight(hunter) && Math.abs(hunter.getY() - this.getY()) < 3.0;
      if (here && harness.due() && this.last != DRIVE) {
         this.begin(DRIVE);
         return true;
      }
      if (this.afar > 70 && distance < FAR) {
         // whoever stands off gets one that goes all the way
         this.afar = 0;
         this.away = 0;
         this.begin(FLINCH);
         this.flag(SINGLE, true);
         return true;
      }
      if (this.phase() > 2 && this.storm <= 0 && this.last != STORM && distance < STRIPS) {
         this.storm = 560;
         this.begin(STORM);
         return true;
      }
      if (this.haul <= 0 && here && there && this.last != HAUL) {
         this.haul = 420 + this.random.nextInt(120);
         this.begin(HAUL);
         return true;
      }
      if (this.flinch <= 0 && distance < STRIPS - 3 && this.last != FLINCH) {
         this.flinch = 210 + this.random.nextInt(70);
         this.begin(FLINCH);
         return true;
      }
      if (this.rein <= 0 && sees && distance > 5.0 && distance < REIN_LANE - 0.5 && this.last != REIN) {
         this.rein = 260 + this.random.nextInt(80);
         this.begin(REIN);
         return true;
      }
      if (this.loose() && this.charge <= 0 && sees && distance > 5.5 && distance < CHARGE_LANE - 1 && this.last != CHARGE) {
         this.charge = 170 + this.random.nextInt(60);
         this.begin(CHARGE);
         return true;
      }
      if (sees && distance < REACH && (this.last != LASH || distance < 3.2) && this.off(hunter) < 80.0F) {
         this.begin(this.random.nextInt(3) == 0 && distance > 3.0 ? PRICK : LASH);
         return true;
      }
      if (sees && distance < LONG && this.off(hunter) < 60.0F) {
         this.begin(PRICK);
         return true;
      }
      return false;
   }

   // ---------------------------------------------------------------- his attacks

   private boolean inLane(ServerPlayer player, double yaw, double from, double to, double wide) {
      double a = Math.toRadians(yaw), fx = -Math.sin(a), fz = Math.cos(a), dx = player.getX() - this.getX(), dz = player.getZ() - this.getZ(), along = dx * fx + dz * fz;
      return along > from && along <= to + 0.3 && Math.abs(-dx * fz + dz * fx) <= wide / 2.0 + 0.3 && Math.abs(player.getY() - this.getY()) < 3.0;
   }

   @Override
   protected void strike(ServerLevel level, int act) {
      ServerPlayer hunter = this.nearest();
      switch (act) {
         case PRICK -> this.prick(hunter);
         case LASH -> this.lash(hunter);
         case FLINCH -> this.flinch(level, hunter);
         case STORM -> this.storm(level);
         case HAUL -> this.haul(hunter);
         case REIN -> this.rein(hunter);
         case CHARGE -> this.charge(level, hunter);
         case DRIVE -> this.drive();
         case GRASPED -> this.held();
         case SPENT -> {
            if (this.age >= this.spent) {
               this.done(12);
            }
         }
         default -> this.done(20);
      }
   }

   private void prick(ServerPlayer hunter) {
      if (this.age == 1) {
         this.sound(SoundEvents.TRIDENT_RETURN, 1.6F, 0.6F);
      }
      if (hunter != null && (this.age < ONE - 5 || this.age > ONE + 3 && this.age < TWO - 5)) {
         this.face(hunter.getX(), hunter.getZ(), 11.0F);
      }
      if (this.age == ONE || this.age == TWO) {
         this.sound(SoundEvents.TRIDENT_THROW.value(), 2.0F, 0.7F);
         for (ServerPlayer player : this.hunters(LONG + 3.0)) {
            if (this.inLane(player, this.getYRot(), -0.5, LONG, 1.4) && Fight.hurt(player, this.damageSources().mobAttack(this), this.power(0.9F))) {
               Fight.throwBack(player, this.getX(), this.getZ(), 2.5, 0.3);
            }
            if (this.act() != PRICK) {
               return;
            }
         }
      }
      if (this.age >= TWO + 20) {
         this.done(14);
      }
   }

   private void lash(ServerPlayer hunter) {
      if (this.age == 1) {
         this.sound(SoundEvents.LEASH_KNOT_PLACE, 1.8F, 0.5F);
      }
      if (hunter != null && this.age < LASHES - 5) {
         this.face(hunter.getX(), hunter.getZ(), 11.0F);
      }
      if (this.age == LASHES) {
         this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 2.0F, 0.6F);
         this.sound(SoundEvents.FIREWORK_ROCKET_BLAST, 1.6F, 1.6F);
         for (ServerPlayer player : this.hunters(REACH + 3.0)) {
            if (flat(this.getX(), this.getZ(), player) <= REACH + 0.4 && this.off(player) <= 85.0F && Math.abs(player.getY() - this.getY()) < 3.5 && Fight.hurt(player, this.damageSources().mobAttack(this), this.power(0.8F))) {
               Fight.throwBack(player, this.getX(), this.getZ(), 2.0, 0.3);
               Wounds.add(player, Wounds.Kind.BLEED, this, 1);
            }
            if (this.act() != LASH) {
               return;
            }
         }
      }
      if (this.age >= LASHES + 20) {
         this.done(14);
      }
   }

   /** The ways the ground bursts: degrees from where he looks. */
   public static double way(int i, boolean loose, boolean single, int turn) {
      return single ? 0 : loose || turn >= 0 ? i * 360.0 / 7 + Math.max(0, turn) * 360.0 / 14 : (i - 2) * 32.0;
   }

   public static int ways(boolean loose, boolean single, boolean storm) {
      return single ? 1 : loose || storm ? 7 : 5;
   }

   private void burst(ServerLevel level, int since, int turn, float share) {
      boolean single = this.flag(SINGLE);
      double reach = single ? FAR : STRIPS, pace = single ? 2.6 : WAVE, from = since * pace, to = Math.min(reach, from + pace);
      if (since == 0) {
         this.hit.clear();
         this.sound(SoundEvents.ANVIL_LAND, 2.0F, 0.5F);
         this.sound(SoundEvents.RAVAGER_ROAR, 1.6F, 0.4F);
      }
      if (from >= reach) {
         return;
      }
      int n = ways(this.loose(), single, turn >= 0);
      for (int i = 0; i < n; i++) {
         double yaw = this.getYRot() + way(i, this.loose(), single, turn), a = Math.toRadians(yaw), x = this.getX() - Math.sin(a) * to, z = this.getZ() + Math.cos(a) * to;
         if (GateB6.solid(level, x, this.getY(), z)) {
            Fx.shards(level, x, this.getY() + 0.5, z, 6, 0.5, 0.35, GateB6.VIOLET);
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.GRASS_BLOCK.defaultBlockState()), x, this.getY() + 0.4, z, 14, 0.5, 0.3, 0.5, 0.25);
         }
         for (ServerPlayer player : this.hunters(reach + 3.0)) {
            if (!this.hit.contains(player.getUUID()) && this.inLane(player, yaw, from - 0.4, to, 1.6)) {
               this.hit.add(player.getUUID());
               if (this.burnt(player, share)) {
                  Fight.throwBack(player, this.getX(), this.getZ(), 2.0, 0.5);
               }
            }
         }
      }
   }

   private void flinch(ServerLevel level, ServerPlayer hunter) {
      if (this.age == 1) {
         this.sound(SoundEvents.BELL_BLOCK, 1.6F, 0.6F);
      }
      if (this.age < 9 && hunter != null) {
         this.face(hunter.getX(), hunter.getZ(), 20.0F);
      }
      if (this.age >= GOES) {
         this.burst(level, this.age - GOES, -1, 1.0F);
         if (this.age >= GOES + 16) {
            this.open(44);
         }
      }
   }

   private void storm(ServerLevel level) {
      int turn = (this.age - 1) / EACH, at = (this.age - 1) % EACH;
      if (at == 0 && turn < 3) {
         this.sound(SoundEvents.BELL_BLOCK, 1.8F, 0.6F + turn * 0.1F);
      }
      // the last burst runs on while the next is shown
      if (turn > 0 && at < 16) {
         this.burst(level, at, turn - 1, 0.9F);
      }
      if (turn >= 3 && at >= 16) {
         this.open(60);
      }
   }

   private void haul(ServerPlayer hunter) {
      GateB6Harness harness = this.harness();
      GateStage gate = this.gate();
      if (harness == null || gate == null) {
         this.done(20);
         return;
      }
      if (hunter != null && this.age < 12) {
         this.face(hunter.getX(), hunter.getZ(), 10.0F);
      }
      if (this.age == 1) {
         this.sound(SoundEvents.CHAIN_PLACE, 2.4F, 0.5F);
         gate.sound(SoundEvents.RAVAGER_AMBIENT, 0, 6, -70, 5.0F, 0.4F);
      }
      if (this.age == 6) {
         double z = hunter == null ? GateB6Place.GZ : gate.z(hunter.getZ()), dir = this.random.nextBoolean() ? 1 : -1;
         harness.haul(dir, z);
         if (this.phase() > 1) {
            gate.after(30, () -> {
               if (this.isAlive() && this.act() != TURN) {
                  harness.haul(-dir, z > GateB6Place.GZ ? z - 11 : z + 11);
               }
            });
         }
      }
      if (this.age >= HAULS) {
         this.done(24);
      }
   }

   private void rein(ServerPlayer hunter) {
      if (this.age % 7 == 1 && this.age < REINS) {
         this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.0F, 0.9F + this.age * 0.02F);
      }
      if (this.age < REINS - 6 && hunter != null) {
         this.face(hunter.getX(), hunter.getZ(), 11.0F);
      }
      if (this.age == REINS) {
         this.sound(SoundEvents.CROSSBOW_SHOOT, 1.8F, 0.7F);
         ServerPlayer taken = null;
         for (ServerPlayer player : this.hunters(REIN_LANE + 2.0)) {
            if (this.inLane(player, this.getYRot(), -0.5, REIN_LANE, 1.2) && this.hasLineOfSight(player) && (taken == null || player.distanceToSqr(this) < taken.distanceToSqr(this))) {
               taken = player;
            }
         }
         boolean caught = taken != null && Fight.hurt(taken, this.damageSources().mobAttack(this), this.power(0.4F));
         if (this.act() != REIN) {
            return;
         }
         if (!caught) {
            this.open(30);
            return;
         }
         this.pulled = taken;
         this.flag(CAUGHT, true);
         this.sound(SoundEvents.CHAIN_PLACE, 1.6F, 0.8F);
         Vec3 near = this.ahead(3.0);
         if (flat(this.getX(), this.getZ(), taken) > 4.0 && GateB6.solid(this.level(), near.x, this.getY(), near.z)) {
            Fight.fling(taken, near, 1.0);
         }
      }
      if (this.pulled != null && this.age == REINS + PULLS) {
         // and now the butt of the goad, all round him
         this.ring(this.position(), STAMP, STAMPS, 1.0F);
         this.sound(SoundEvents.BELL_BLOCK, 1.4F, 0.8F);
      }
      if (this.age >= REINS + PULLS + STAMPS + 16) {
         this.done(18);
      }
   }

   private void charge(ServerLevel level, ServerPlayer hunter) {
      if (this.age == 1) {
         this.sound(SoundEvents.RAVAGER_ROAR, 1.6F, 1.0F);
         this.hit.clear();
         this.stuck = false;
      }
      if (this.age < RUNS - 6 && hunter != null) {
         this.face(hunter.getX(), hunter.getZ(), 12.0F);
      }
      if (this.age < RUNS) {
         return;
      }
      int run = this.age - RUNS;
      if (run >= RUNNING) {
         this.setDeltaMovement(this.getDeltaMovement().multiply(0.3, 1.0, 0.3));
         this.open(30);
         return;
      }
      Vec3 on = this.ahead(1.7), tip = this.ahead(4.4);
      if (this.stuck || !GateB6.solid(level, on.x, this.getY(), on.z)) {
         this.setDeltaMovement(0.0, this.getDeltaMovement().y, 0.0);
         this.open(this.stuck ? 70 : 30);
         return;
      }
      this.lunge(CHARGE_LANE / RUNNING, this.getDeltaMovement().y);
      if (this.age % 4 == 0) {
         this.sound(SoundEvents.RAVAGER_STEP, 1.6F, 0.8F);
      }
      BlockPos at = BlockPos.containing(tip.x, this.getY() + 1.4, tip.z);
      if (run > 1 && (this.horizontalCollision || !level.getBlockState(at).getCollisionShape(level, at).isEmpty())) {
         // the goad has gone into wood or stone, up to the iron
         this.stuck = true;
         this.sound(SoundEvents.TRIDENT_HIT_GROUND, 2.4F, 0.5F);
         this.sound(SoundEvents.ZOMBIE_ATTACK_WOODEN_DOOR, 1.6F, 0.6F);
         return;
      }
      for (ServerPlayer player : this.hunters(8.0)) {
         if (!this.hit.contains(player.getUUID()) && this.inLane(player, this.getYRot(), -1.0, 4.4, 2.2)) {
            this.hit.add(player.getUUID());
            if (Fight.hurt(player, this.damageSources().mobAttack(this), this.power(1.2F))) {
               Fight.throwBack(player, this.getX(), this.getZ(), 4.0, 0.4);
            }
            if (this.act() != CHARGE) {
               return;
            }
         }
      }
   }

   private void drive() {
      GateB6Harness harness = this.harness();
      if (harness == null) {
         this.done(20);
         return;
      }
      if (this.age == 1) {
         harness.warn(this, DRIVES);
         this.sound(SoundEvents.BELL_BLOCK, 2.0F, 0.5F);
         this.sound(SoundEvents.CHAIN_PLACE, 2.0F, 0.6F);
      }
      if (this.age == DRIVES) {
         harness.driven(true);
      }
      if (this.age >= DRIVES + 16) {
         this.done(14);
      }
   }

   /** In the giant's hand: up, shaken, and let go. */
   private void held() {
      if (this.hold == null) {
         this.done(20);
         return;
      }
      int t = GateB6Gait.SHUT + this.age;
      this.noPhysics = true;
      this.setNoGravity(true);
      this.setPos(this.hold.x, this.hold.y + Math.max(0, GateB6Gait.carried(t)), this.hold.z);
      this.setDeltaMovement(Vec3.ZERO);
      if (t > GateB6Gait.LIFTED && t < GateB6Gait.LETS && t % 9 == 0) {
         this.sound(SoundEvents.CHAIN_HIT, 2.0F, 0.6F);
      }
      if (t >= GateB6Gait.LETS + 8) {
         this.sound(SoundEvents.ANVIL_LAND, 1.6F, 0.5F);
         this.sound(SoundEvents.RAVAGER_STUNNED, 2.0F, 0.8F);
         Fx.shards((ServerLevel)this.level(), this.hold.x, this.hold.y + 0.5, this.hold.z, 30, 1.4, 0.4, 0x6A4A30);
         if (this.gate() != null) {
            this.gate().hurt(this, 0.08F);
         }
         if (this.isAlive() && this.act() == GRASPED) {
            this.open(90);
         }
      }
   }

   @Override
   protected void parried(ServerPlayer player) {
      switch (this.act()) {
         case PRICK -> this.open(34);
         case LASH -> this.open(30);
         case REIN -> this.open(34);
         case CHARGE -> this.open(50);
         default -> {
         }
      }
   }

   // ---------------------------------------------------------------- half

   /** Sixty ticks: he pulls his roots out of its neck, one after another, and stands up. */
   @Override
   protected void turning(ServerLevel level, int phase) {
      if (this.age == 1) {
         for (ServerPlayer player : this.hunters(6.0)) {
            Fight.throwBack(player, this.getX(), this.getZ(), 2.5, 0.35);
         }
         this.sound(SoundEvents.RAVAGER_ROAR, 2.4F, 0.6F);
      }
      if (!this.loose() && this.age >= 10 && this.age < 46 && this.age % 6 == 0) {
         double a = this.age / 6.0 * Math.PI / 3;
         Fx.shards(level, this.getX() + Math.cos(a) * 1.6, this.getY() + 0.4, this.getZ() + Math.sin(a) * 1.6, 16, 0.5, 0.4, 0x6A4A30);
         this.sound(SoundEvents.ROOTED_DIRT_BREAK, 2.4F, 0.5F);
         this.sound(SoundEvents.CHAIN_BREAK, 1.6F, 0.6F);
      }
      if (this.age == 46) {
         this.tear();
         this.sound(SoundEvents.RAVAGER_ROAR, 2.4F, 0.9F);
      }
      if (this.age >= TURNS) {
         this.charge = 20;
         this.haul = 150;
         this.storm = 80;
      }
   }

   // ---------------------------------------------------------------- his sounds

   @Override
   protected SoundEvent getHurtSound(DamageSource source) {
      return SoundEvents.HORSE_SADDLE;
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SoundEvents.CHAIN_BREAK;
   }

   @Override
   protected void playStepSound(BlockPos pos, net.minecraft.world.level.block.state.BlockState state) {
      this.playSound(SoundEvents.ROOTED_DIRT_STEP, 1.0F, 0.6F);
   }
}
