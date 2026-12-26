package com.sololeveling;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Gulp (docs/gates/e4-wishing-well.md, section 5): a purse that has been alive for a very long time. It swims in the coins, and it comes up under you. */
public final class GateE4Gulp extends GateLord {
   public static final int SNAP = FIRST, FLOP = FIRST + 1, DIVE = FIRST + 2, COMES = FIRST + 3, CHANGE = FIRST + 4, BREATHES = FIRST + 5, DAZED = FIRST + 6, CHURN = FIRST + 7, CHOKES = FIRST + 8, MOUTHFUL = FIRST + 9, ERUPTS = FIRST + 10;
   /** Under the coins: nothing reaches it. */
   public static final int DOWN = 0;
   /** Its head has met a great coin, or a blade its jaw: longer or shorter open. */
   public static final int BELL = 1;
   /** Ticks. */
   public static final int WAKES = 54, BITES = 18, SNAP_ENDS = 40, HOPS = 16, FLIES = 11, FLOP_ENDS = 56, GOES = 20, SWIMS = 120, UP = 24, UP_AGAIN = 20, COMES_ENDS = 72, COUGHS = 22, CHANGE_ENDS = 66, DRAWS = 20, SHUTS = 70, BREATHES_ENDS = 102,
      JAW = 40, BUMPED = 90, CHURNS = 100, ERUPTS_ENDS = 76, CHOKED = 70, HOLDS = 34, MOUTHFUL_ENDS = 52;
   public static final double SNAPS = 4.8, BELLY = 3.2, HOLE = 2.7, THROAT = 1.25, FAR = 13.0, PULLS = 12.0, SHUT = 3.4, MIDDLE = 5.6, RUNS = 10.0;
   private Vec3 from, to;
   private int since, last = -1, coin = -1;
   private boolean half;

   public GateE4Gulp(EntityType<? extends GateE4Gulp> type, Level level) {
      super(type, level, BossEvent.BossBarColor.YELLOW);
   }

   @Override
   public String shape() {
      return "gulp";
   }

   @Override
   protected int waking() {
      return WAKES;
   }

   @Override
   protected int turns() {
      return CHOKED;
   }

   @Override
   protected double throwing() {
      return 5.0;
   }

   /** How far it is under the coins, 0 to 1: for the art. */
   public static double sunk(int act, double t) {
      return switch (act) {
         case WAKE -> 1.0 - GateE4Well.smooth((t - 20.0) / 6.0);
         case DIVE, CHURN -> GateE4Well.smooth((t - 9.0) / 9.0);
         case COMES -> t < 1000.0 ? 1.0 : 0.0;
         default -> 0.0;
      };
   }

   private boolean below() {
      return this.act() == WAKE && this.age < 22 || this.flag(DOWN);
   }

   private boolean lower() {
      return this.half || this.phase() > 1;
   }

   public int ups() {
      return this.lower() ? UP_AGAIN : UP;
   }

   @Override
   protected void woken(ServerLevel level) {
      this.sound(SoundEvents.CHAIN_FALL, 2.0F, 0.5F);
   }

   @Override
   public boolean isPushable() {
      return !this.flag(DOWN) && super.isPushable();
   }

   @Override
   protected void doPush(net.minecraft.world.entity.Entity entity) {
      if (!this.flag(DOWN)) {
         super.doPush(entity);
      }
   }

   private GateE4Fight fights() {
      return this.stage instanceof GateStage gate ? GateE4Fight.of(gate) : null;
   }

   @Override
   protected void always(ServerLevel level) {
      super.always(level);
      int act = this.act();
      if (this.flag(DOWN) && act != DIVE && act != COMES && act != CHURN && act != ERUPTS) {
         this.flag(DOWN, false);
      }
      if (this.isNoGravity() && act != FLOP) {
         this.setNoGravity(false);
         this.noPhysics = false;
      }
      if (act == WAKE) {
         if (this.age < 22 && this.age % 3 == 0) {
            GateE4Fight.spray(level, this.getX(), this.getY(), this.getZ(), 20, 1.6, 0.15);
         }
         if (this.age == 22) {
            this.sound(SoundEvents.GENERIC_EXPLODE.value(), 1.2F, 0.7F);
            this.sound(SoundEvents.RAVAGER_ROAR, 1.6F, 0.6F);
            this.sound(SoundEvents.CHAIN_BREAK, 2.4F, 0.6F);
            GateE4Fight.spray(level, this.getX(), this.getY() + 1.0, this.getZ(), 220, 2.0, 0.5);
            for (ServerPlayer one : this.hunters(6.0)) {
               Fight.throwBack(one, this.getX(), this.getZ(), 5.0, 0.4);
            }
         }
      }
      if (act == REST && this.tickCount % 13 == 0 && this.getDeltaMovement().horizontalDistanceSqr() > 0.001) {
         this.sound(SoundEvents.CHAIN_STEP, 0.9F, 0.6F);
         GateE4Fight.spray(level, this.getX(), this.getY(), this.getZ(), 8, 1.2, 0.05);
      }
      if (!this.half && this.phases() == 1 && act == REST && this.getHealth() < this.getMaxHealth() * 0.5F) {
         this.half = true;
         if (this.stage instanceof GateStage gate) {
            gate.gate.turned(gate, 2);
         }
         this.act(CHOKES);
      }
   }

   // ---------------------------------------------------------------- choosing

   @Override
   protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
      this.stalk(hunter, 3.4, 1.0);
      if (this.gap > 0) {
         return;
      }
      int next;
      if (this.since >= 3 || this.since == 2 && this.random.nextInt(2) == 0 || distance > 15.0) {
         next = this.lower() && this.last != CHURN && this.random.nextInt(3) == 0 ? CHURN : DIVE;
         this.since = 0;
      } else {
         this.since++;
         int[] can = distance < 5.0 ? new int[]{SNAP, SNAP, FLOP, BREATHES} : distance < 9.5 ? new int[]{FLOP, CHANGE, BREATHES} : new int[]{CHANGE, BREATHES, CHANGE};
         next = can[this.random.nextInt(can.length)];
         if (next == this.last && next != SNAP) {
            next = distance < 5.0 ? SNAP : distance < 9.5 && next != FLOP ? FLOP : next == CHANGE ? BREATHES : CHANGE;
         }
      }
      if (next == CHURN) {
         this.last = CHURN;
      } else if (next != DIVE) {
         this.last = next;
      }
      this.act(next);
   }

   @Override
   protected void parried(ServerPlayer player) {
      if (this.act() == SNAP) {
         this.sound(SoundEvents.ANVIL_LAND, 1.0F, 1.2F);
         this.sound(SoundEvents.RAVAGER_STUNNED, 1.4F, 0.9F);
         this.flag(BELL, false);
         this.act(DAZED);
      }
   }

   /** Now: for hunters who look, and for the art. */
   public static boolean open(int act, double t) {
      return act == DAZED || act == COMES && t > UP + 6 || act == ERUPTS && t > 8 || act == FLOP && t > HOPS + FLIES + 2 || act == BREATHES && t > SHUTS + 2;
   }

   @Override
   public boolean hurt(DamageSource source, float amount) {
      if (!this.level().isClientSide && (this.act() == DAZED && this.flag(BELL) || this.act() == BREATHES && this.age > SHUTS)) {
         amount *= 1.25F;
      }
      return super.hurt(source, amount);
   }

   @Override
   protected boolean untouched(DamageSource source) {
      return super.untouched(source) || this.flag(DOWN);
   }

   @Override
   protected boolean canReel() {
      int act = this.act();
      return super.canReel() && act != DIVE && act != CHURN && act != CHOKES && act != MOUTHFUL && !(act == FLOP && this.age > HOPS) && !((act == COMES || act == ERUPTS) && this.flag(DOWN));
   }

   @Override
   protected boolean kicks() {
      return !this.flag(DOWN) && !open(this.act(), this.age) && this.act() != MOUTHFUL && super.kicks();
   }

   // ---------------------------------------------------------------- striking

   @Override
   protected void strike(ServerLevel level, int act) {
      ServerPlayer hunter = this.nearest();
      switch (act) {
         case SNAP -> this.snap(level, hunter);
         case FLOP -> this.flop(level, hunter);
         case DIVE -> this.dive(level);
         case COMES -> this.comes(level);
         case CHANGE -> this.change(level, hunter);
         case BREATHES -> this.breathes(level, hunter);
         case DAZED -> {
            if (this.age % 18 == 6) {
               this.sound(this.flag(BELL) ? SoundEvents.NOTE_BLOCK_BELL.value() : SoundEvents.CHAIN_HIT, 1.4F, 0.6F);
            }
            if (this.age >= (this.flag(BELL) ? BUMPED : JAW)) {
               this.flag(BELL, false);
               this.done(14);
            }
         }
         case CHURN -> this.churn(level);
         case ERUPTS -> this.erupts(level);
         case MOUTHFUL -> this.mouthful(level);
         default -> {
            this.chokes(level);
            if (this.age >= CHOKED) {
               this.done(12);
            }
         }
      }
   }

   private void snap(ServerLevel level, ServerPlayer hunter) {
      if (this.age == 1) {
         this.sound(SoundEvents.CHAIN_PLACE, 1.6F, 0.6F);
         this.sound(SoundEvents.RAVAGER_AMBIENT, 1.0F, 0.9F);
      }
      if (this.age < BITES - 6 && hunter != null) {
         this.face(hunter.getX(), hunter.getZ(), 12.0F);
      }
      if (this.age == BITES) {
         this.sound(SoundEvents.CHEST_LOCKED, 2.0F, 0.6F);
         this.sound(SoundEvents.EVOKER_FANGS_ATTACK, 1.4F, 0.7F);
         this.swing(SNAPS, 84.0F, 0.9F);
         if (this.act() != SNAP) {
            return;
         }
      }
      if (this.age >= SNAP_ENDS) {
         this.done(18);
      }
   }

   /** Somewhere it can stand: in the arena, on the coins. */
   private Vec3 stand(double wx, double wz, double most) {
      double x = this.stage.x(wx), z = this.stage.z(wz), r = Math.hypot(x, z), f = r > most ? most / r : 1.0;
      x *= f;
      z *= f;
      int arr = this.stage instanceof GateStage gate ? gate.arrangement : 0;
      double[] wreck = GateE4Well.WRECK[arr];
      double d = Math.hypot(x - wreck[0], z - wreck[1]);
      if (d < 6.5) {
         // not into what has fallen in
         double q = d < 0.1 ? 0.0 : 6.5 / d, back = Math.hypot(wreck[0], wreck[1]);
         x = q == 0.0 ? wreck[0] * (back - 6.5) / back : wreck[0] + (x - wreck[0]) * q;
         z = q == 0.0 ? wreck[1] * (back - 6.5) / back : wreck[1] + (z - wreck[1]) * q;
         r = Math.hypot(x, z);
         if (r > most) {
            x *= most / r;
            z *= most / r;
         }
      }
      return this.stage.world(x, GateE4Well.ground(arr, Math.round(x), Math.round(z)), z);
   }

   private void flop(ServerLevel level, ServerPlayer hunter) {
      if (this.age == 1) {
         this.to = null;
         this.sound(SoundEvents.RAVAGER_AMBIENT, 1.4F, 0.5F);
      }
      if (this.age == 4) {
         Vec3 at = hunter == null ? this.ahead(4.0) : hunter.position();
         double x = at.x - this.getX(), z = at.z - this.getZ(), d = Math.max(0.1, Math.hypot(x, z)), r = Math.clamp(d, 2.0, 8.0);
         this.from = this.position();
         this.to = this.stand(this.getX() + x / d * r, this.getZ() + z / d * r, 17.0);
         this.ring(this.to, BELLY, HOPS + FLIES - 4);
      }
      if (this.to == null || this.from == null) {
         if (this.age > 6) {
            this.done(10);
         }
         return;
      }
      if (this.age < HOPS) {
         this.face(this.to.x, this.to.z, 16.0F);
      }
      int t = this.age - HOPS;
      if (t == 0) {
         this.from = this.position();
         this.sound(SoundEvents.SLIME_JUMP, 2.0F, 0.5F);
         this.sound(SoundEvents.CHAIN_BREAK, 1.6F, 0.8F);
         GateE4Fight.spray(level, this.getX(), this.getY(), this.getZ(), 50, 1.4, 0.2);
      }
      if (t > 0 && t <= FLIES) {
         this.setNoGravity(true);
         this.noPhysics = true;
         this.setDeltaMovement(Vec3.ZERO);
         double f = t / (double)FLIES;
         this.setPos(this.from.x + (this.to.x - this.from.x) * f, this.from.y + (this.to.y - this.from.y) * f + 11.0 * f * (1.0 - f), this.from.z + (this.to.z - this.from.z) * f);
         this.fallDistance = 0.0F;
      }
      if (t == FLIES) {
         this.setNoGravity(false);
         this.noPhysics = false;
         this.sound(SoundEvents.MACE_SMASH_GROUND_HEAVY, 1.8F, 0.6F);
         this.sound(SoundEvents.SLIME_SQUISH, 2.0F, 0.5F);
         this.sound(SoundEvents.CHAIN_FALL, 2.4F, 0.6F);
         GateE4Fight.spray(level, this.getX(), this.getY(), this.getZ(), 160, 2.2, 0.35);
         Fx.ring(level, this.getX(), this.getY() + 0.2, this.getZ(), GateE4Well.WARNS);
         for (ServerPlayer one : this.hunters(BELLY + 6.0)) {
            if (flat(this.getX(), this.getZ(), one) <= BELLY + 0.3 && Math.abs(one.getY() - this.getY()) < 2.2 && this.burnt(one, 1.2F)) {
               Wounds.add(one, Wounds.Kind.DENT, this, 1);
               Fight.throwBack(one, this.getX(), this.getZ(), 5.0, 0.4);
            }
         }
         if (this.lower()) {
            this.shaken(level);
         }
      }
      if (this.age >= FLOP_ENDS) {
         this.done(14);
      }
   }

   /** Coins shaken loose from the ledges above: under each hunter, and beside. */
   private void shaken(ServerLevel level) {
      var hunters = this.hunters(40.0);
      if (hunters.isEmpty()) {
         return;
      }
      for (int i = 0; i < Math.max(4, hunters.size()); i++) {
         ServerPlayer one = hunters.get(i % hunters.size());
         double a = this.random.nextDouble() * Math.PI * 2, r = i < hunters.size() ? 0.0 : 2.5 + this.random.nextDouble() * 3.0;
         this.drops(this.stand(one.getX() + Math.sin(a) * r, one.getZ() + Math.cos(a) * r, 24.0), 26 + i * 5);
      }
   }

   private void drops(Vec3 at, int ticks) {
      this.ring(at, 1.5, ticks);
      this.stage.prop("falls", this.stage.x(at.x), this.stage.y(at.y), this.stage.z(at.z), this.random.nextInt(360), ticks).passing(ticks + 24);
      this.stage.after(ticks, () -> {
         if (this.isRemoved() || !(this.level() instanceof ServerLevel level) || this.stage instanceof GateStage gate && gate.won) {
            return;
         }
         level.playSound(null, at.x, at.y, at.z, SoundEvents.ANVIL_LAND, net.minecraft.sounds.SoundSource.HOSTILE, 0.7F, 1.4F);
         GateE4Fight.spray(level, at.x, at.y, at.z, 24, 0.7, 0.2);
         for (ServerPlayer one : this.hunters(60.0)) {
            if (flat(at.x, at.z, one) <= 1.8 && Math.abs(one.getY() - at.y) < 2.2 && this.burnt(one, 0.5F)) {
               Fight.throwBack(one, at.x, at.z, 2.0, 0.3);
            }
         }
      });
   }

   /** A ring of light on the coins for so many ticks. */
   private void ring(Vec3 at, double wide, int ticks) {
      this.stage.prop("ring", this.stage.x(at.x), this.stage.y(at.y), this.stage.z(at.z), 0, (int)Math.round(wide * 10) + ticks * 1000).passing(ticks);
   }

   // ---------------------------------------------------------------- under the coins

   /** Whoever stands farthest off, of all who are here. */
   private ServerPlayer farthest() {
      ServerPlayer best = null;
      for (ServerPlayer one : this.hunters(70.0)) {
         if (best == null || flat(this.getX(), this.getZ(), one) > flat(this.getX(), this.getZ(), best)) {
            best = one;
         }
      }
      return best;
   }

   /** One tick of swimming: towards this place, no faster than so much. */
   private double swim(ServerLevel level, double wx, double wz, double speed) {
      Vec3 to = this.stand(wx, wz, 20.0);
      double x = to.x - this.getX(), z = to.z - this.getZ(), d = Math.hypot(x, z);
      if (d > 0.05) {
         this.face(to.x, to.z, 30.0F);
         double go = Math.min(d, speed), nx = this.getX() + x / d * go, nz = this.getZ() + z / d * go;
         Vec3 at = this.stand(nx, nz, 20.0);
         this.setDeltaMovement(Vec3.ZERO);
         this.setPos(at.x, at.y, at.z);
      }
      this.fallDistance = 0.0F;
      if (this.age % 2 == 0) {
         GateE4Fight.spray(level, this.getX(), this.getY(), this.getZ(), 10, 1.0, 0.12);
      }
      if (this.age % 6 == 0) {
         this.sound(SoundEvents.CHAIN_STEP, 1.4F, 0.5F);
      }
      return d;
   }

   private void goes(ServerLevel level) {
      if (this.age == 1) {
         this.sound(SoundEvents.RAVAGER_AMBIENT, 1.4F, 0.8F);
         this.getNavigation().stop();
      }
      if (this.age == 10) {
         this.sound(SoundEvents.CHAIN_FALL, 2.4F, 0.5F);
         this.sound(SoundEvents.PLAYER_SPLASH_HIGH_SPEED, 1.2F, 0.5F);
         GateE4Fight.spray(level, this.getX(), this.getY(), this.getZ(), 160, 1.6, 0.35);
      }
      if (this.age == 13) {
         this.flag(DOWN, true);
      }
   }

   private void dive(ServerLevel level) {
      this.goes(level);
      if (this.age <= GOES) {
         return;
      }
      ServerPlayer prey = this.farthest();
      if (prey == null) {
         this.act(COMES);
         return;
      }
      double left = this.swim(level, prey.getX(), prey.getZ(), this.lower() ? 0.42 : 0.36);
      if (left < 0.7 && this.age > GOES + 16 || this.age >= GOES + SWIMS) {
         this.act(COMES);
      }
   }

   private void comes(ServerLevel level) {
      int up = this.ups();
      if (this.age == 1) {
         this.flag(DOWN, true);
         this.coin = -1;
         this.sound(SoundEvents.AMETHYST_BLOCK_CHIME, 2.0F, 0.5F);
         this.ring(this.position(), HOLE, up - 1);
      }
      if (this.age < up) {
         if (this.age % 3 == 0) {
            GateE4Fight.spray(level, this.getX(), this.getY(), this.getZ(), 14, 1.3, 0.1);
         }
         if (this.age == up - 8) {
            this.sound(SoundEvents.CHAIN_PLACE, 2.0F, 0.4F);
         }
         return;
      }
      if (this.age == up) {
         GateE4Fight fight = this.fights();
         this.coin = fight == null ? -1 : fight.under((GateStage)this.stage, this.stage.x(this.getX()), this.stage.z(this.getZ()));
         this.flag(DOWN, false);
         if (this.coin >= 0) {
            // brass on gold
            fight.bump((GateStage)this.stage, this.coin);
            for (ServerPlayer one : this.hunters(6.0)) {
               if (flat(this.getX(), this.getZ(), one) < GateE4Well.GREAT + 0.8 && one.onGround()) {
                  Fight.throwBack(one, this.getX(), this.getZ(), 2.0, 0.42);
               }
            }
            this.sound(SoundEvents.RAVAGER_STUNNED, 2.0F, 0.8F);
            this.flag(BELL, true);
            this.act(DAZED);
            return;
         }
         this.sound(SoundEvents.GENERIC_EXPLODE.value(), 1.0F, 0.9F);
         this.sound(SoundEvents.CHAIN_FALL, 2.4F, 0.6F);
         this.sound(SoundEvents.CHEST_CLOSE, 2.4F, 0.5F);
         GateE4Fight.spray(level, this.getX(), this.getY() + 0.5, this.getZ(), 200, 1.6, 0.5);
         Fx.ring(level, this.getX(), this.getY() + 0.2, this.getZ(), GateE4Well.WARNS);
         ServerPlayer eaten = null;
         for (ServerPlayer one : this.hunters(HOLE + 5.0)) {
            double d = flat(this.getX(), this.getZ(), one);
            if (d > HOLE + 0.3 || Math.abs(one.getY() - this.getY()) > 2.6) {
               continue;
            }
            boolean in = eaten == null && d < THROAT && Holds.can(one);
            if (this.burnt(one, in ? 0.7F : 1.1F)) {
               if (in) {
                  eaten = one;
               } else {
                  Fight.throwBack(one, this.getX(), this.getZ(), 5.0, 0.62);
               }
            }
         }
         if (eaten != null && eaten.isAlive() && Holds.seize(this, eaten, HOLDS, 1.0, 1.3, hunter -> Holds.toss(this, hunter, 6.0, this.power(0.4F)))) {
            this.act(MOUTHFUL);
         }
         return;
      }
      if (this.age % 15 == 0) {
         this.sound(SoundEvents.RAVAGER_AMBIENT, 1.0F, 0.6F);
      }
      if (this.age >= up + COMES_ENDS - UP) {
         this.done(14);
      }
   }

   private void mouthful(ServerLevel level) {
      if (this.age == 1 || this.age == 12 || this.age == 23) {
         this.sound(SoundEvents.GENERIC_EAT, 2.0F, 0.5F);
         this.sound(SoundEvents.CHAIN_HIT, 1.2F, 0.7F);
      }
      if (this.age == HOLDS) {
         this.sound(SoundEvents.LLAMA_SPIT, 2.4F, 0.5F);
         Vec3 at = this.ahead(1.8);
         GateE4Fight.spray(level, at.x, at.y + 1.2, at.z, 60, 0.5, 0.4);
      }
      if (this.age < HOLDS && this.age > 4 && Holds.of(this) == null) {
         // somebody hit it, and it let go
         this.sound(SoundEvents.RAVAGER_STUNNED, 1.4F, 0.9F);
         this.flag(BELL, false);
         this.act(DAZED);
         return;
      }
      if (this.age >= MOUTHFUL_ENDS) {
         this.done(14);
      }
   }

   private void churn(ServerLevel level) {
      this.goes(level);
      if (this.age == GOES) {
         this.sound(SoundEvents.AMETHYST_BLOCK_CHIME, 2.4F, 0.4F);
         this.ring(this.stage.world(0, 0, 0), MIDDLE, CHURNS - GOES + UP);
         this.stage.prop("whirl", 0, 0, 0, 0, 0).passing(CHURNS - GOES + UP);
      }
      if (this.age <= GOES) {
         return;
      }
      double f = (this.age - GOES) / (double)(CHURNS - GOES), a = f * Math.PI * 6.0, r = RUNS * (1.0 - 0.8 * GateE4Well.smooth((f - 0.75) / 0.25));
      if (this.from == null || this.age == GOES + 1) {
         this.from = new Vec3(Math.atan2(this.stage.x(this.getX()), this.stage.z(this.getZ())), 0, 0);
      }
      a += this.from.x;
      Vec3 at = this.stage.world(Math.sin(a) * r, 0, Math.cos(a) * r);
      this.swim(level, at.x, at.z, 0.95);
      this.draws(level, 0.07 + 0.05 * f);
      if (this.age >= CHURNS) {
         Vec3 middle = this.stage.world(0, 0, 0);
         this.setPos(middle.x, middle.y, middle.z);
         this.from = null;
         this.act(ERUPTS);
      }
   }

   /** The floor runs round and inwards, and takes along whoever stands on it. */
   private void draws(ServerLevel level, double strong) {
      for (ServerPlayer one : this.hunters(40.0)) {
         double x = this.stage.x(one.getX()), z = this.stage.z(one.getZ()), r = Math.hypot(x, z);
         if (r < 1.0 || r > 17.5 || !one.onGround() || one.isCreative()) {
            continue;
         }
         double in = strong, round = strong * 0.9;
         GateE4Fight.drift(one, -x / r * in + z / r * round, -z / r * in - x / r * round);
      }
      if (this.age % 8 == 0) {
         for (int i = 0; i < 6; i++) {
            double a = this.random.nextDouble() * Math.PI * 2, r = 3.0 + this.random.nextDouble() * 12.0;
            Vec3 at = this.stage.world(Math.sin(a) * r, 0, Math.cos(a) * r);
            GateE4Fight.spray(level, at.x, at.y, at.z, 6, 0.5, 0.1);
         }
      }
      if (this.age % 14 == 0) {
         this.stage.sound(SoundEvents.CHAIN_FALL, 0, 0, 0, 2.0F, 0.4F);
      }
   }

   private void erupts(ServerLevel level) {
      if (this.age == 1) {
         this.flag(DOWN, true);
      }
      if (this.age < UP) {
         this.draws(level, 0.12);
         return;
      }
      if (this.age == UP) {
         this.flag(DOWN, false);
         this.sound(SoundEvents.GENERIC_EXPLODE.value(), 2.0F, 0.6F);
         this.sound(SoundEvents.RAVAGER_ROAR, 1.6F, 0.7F);
         this.sound(SoundEvents.CHAIN_BREAK, 2.4F, 0.4F);
         GateE4Fight.spray(level, this.getX(), this.getY() + 0.5, this.getZ(), 260, 3.2, 0.6);
         Fx.ring(level, this.getX(), this.getY() + 0.2, this.getZ(), GateE4Well.WARNS);
         for (ServerPlayer one : this.hunters(MIDDLE + 5.0)) {
            if (flat(this.getX(), this.getZ(), one) <= MIDDLE + 0.3 && one.getY() - this.getY() < 3.0 && this.burnt(one, 1.4F)) {
               Fight.throwBack(one, this.getX(), this.getZ(), 8.0, 0.6);
            }
         }
      }
      if (this.age > UP && this.age % 16 == 0) {
         this.sound(SoundEvents.RAVAGER_STUNNED, 1.0F, 0.6F);
      }
      if (this.age >= UP + ERUPTS_ENDS) {
         this.done(14);
      }
   }

   // ---------------------------------------------------------------- with its mouth open

   private void change(ServerLevel level, ServerPlayer hunter) {
      if (this.age == 1) {
         this.sound(SoundEvents.RAVAGER_AMBIENT, 1.6F, 0.4F);
         this.sound(SoundEvents.CHAIN_PLACE, 1.6F, 0.5F);
      }
      if (this.age < COUGHS - 7 && hunter != null) {
         this.face(hunter.getX(), hunter.getZ(), 12.0F);
      }
      int t = this.age - COUGHS;
      if (t < 0 || t > 24) {
         if (this.age >= CHANGE_ENDS) {
            this.done(16);
         }
         return;
      }
      if (t % 4 == 0) {
         this.sound(SoundEvents.LLAMA_SPIT, 1.6F, 0.6F);
         this.sound(SoundEvents.CHAIN_BREAK, 1.6F, 1.2F);
      }
      Vec3 on = this.ahead(1.0).subtract(this.position());
      for (int i = 0; i < 10; i++) {
         double a = (this.random.nextDouble() * 2 - 1) * Math.toRadians(18), dx = on.x * Math.cos(a) - on.z * Math.sin(a), dz = on.z * Math.cos(a) + on.x * Math.sin(a);
         level.sendParticles(new net.minecraft.core.particles.ItemParticleOption(net.minecraft.core.particles.ParticleTypes.ITEM, new net.minecraft.world.item.ItemStack(i % 3 == 0 ? net.minecraft.world.item.Items.COPPER_INGOT : net.minecraft.world.item.Items.GOLD_NUGGET)),
            this.getX() + on.x * 2.0, this.getY() + 1.7, this.getZ() + on.z * 2.0, 0, dx, 0.12 + this.random.nextDouble() * 0.12, dz, 0.9 + this.random.nextDouble() * 0.6);
      }
      if (t == 3 || t == 12 || t == 21) {
         for (ServerPlayer one : this.hunters(FAR + 3.0)) {
            if (flat(this.getX(), this.getZ(), one) <= FAR + 0.2 && this.off(one) <= 22.0F && Math.abs(one.getY() - this.getY()) < 4.0 && this.burnt(one, 0.35F)) {
               Fight.throwBack(one, this.getX(), this.getZ(), 2.2, 0.2);
            }
         }
      }
   }

   private void breathes(ServerLevel level, ServerPlayer hunter) {
      if (this.age == 1) {
         this.sound(SoundEvents.RAVAGER_AMBIENT, 1.4F, 0.5F);
      }
      if (hunter != null) {
         this.face(hunter.getX(), hunter.getZ(), this.age < DRAWS ? 10.0F : this.age < SHUTS ? 1.1F : 0.0F);
      }
      if (this.age >= DRAWS && this.age < SHUTS) {
         if (this.age % 10 == 0) {
            this.sound(SoundEvents.BREEZE_INHALE, 2.0F, 0.5F);
         }
         Vec3 mouth = this.ahead(1.8), on = this.ahead(1.0).subtract(this.position());
         for (int i = 0; i < 4; i++) {
            double r = 4.0 + this.random.nextDouble() * 8.0, a = (this.random.nextDouble() * 2 - 1) * 0.6, x = mouth.x + (on.x * Math.cos(a) - on.z * Math.sin(a)) * r, z = mouth.z + (on.z * Math.cos(a) + on.x * Math.sin(a)) * r;
            level.sendParticles(new net.minecraft.core.particles.ItemParticleOption(net.minecraft.core.particles.ParticleTypes.ITEM, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.GOLD_NUGGET)), x, this.getY() + 0.3, z, 0,
               (mouth.x - x) / r, 0.25, (mouth.z - z) / r, r * 0.07);
         }
         for (ServerPlayer one : this.hunters(PULLS + 2.0)) {
            double d = flat(this.getX(), this.getZ(), one);
            if (d > PULLS || d < 1.6 || this.off(one) > 34.0F || Math.abs(one.getY() - this.getY()) > 4.0) {
               continue;
            }
            GateE4Fight.drift(one, (this.getX() - one.getX()) / d * 0.14, (this.getZ() - one.getZ()) / d * 0.14);
         }
      }
      if (this.age == SHUTS) {
         this.sound(SoundEvents.CHEST_LOCKED, 2.4F, 0.4F);
         this.sound(SoundEvents.IRON_DOOR_CLOSE, 2.0F, 0.6F);
         for (ServerPlayer one : this.hunters(SHUT + 4.0)) {
            if (flat(this.getX(), this.getZ(), one) <= SHUT + 0.3 && this.off(one) <= 60.0F && Math.abs(one.getY() - this.getY()) < 3.0 && Fight.hurt(one, this.damageSources().mobAttack(this), this.power(1.2F))) {
               Fight.throwBack(one, this.getX(), this.getZ(), 5.0, 0.4);
            }
         }
      }
      if (this.age > SHUTS && this.age % 9 == 0) {
         this.sound(SoundEvents.GENERIC_EAT, 1.2F, 0.5F);
      }
      if (this.act() == BREATHES && this.age >= BREATHES_ENDS) {
         this.done(14);
      }
   }

   // ---------------------------------------------------------------- half beaten

   private void chokes(ServerLevel level) {
      if (this.age == 2) {
         this.sound(SoundEvents.RAVAGER_STUNNED, 2.0F, 0.5F);
      }
      if (this.age == 16 || this.age == 28 || this.age == 40) {
         this.sound(SoundEvents.PLAYER_BURP, 2.4F, 0.4F);
         this.sound(SoundEvents.CHAIN_FALL, 2.4F, 0.7F);
         Vec3 at = this.ahead(1.6);
         GateE4Fight.spray(level, at.x, at.y + 2.0, at.z, 120, 0.5, 0.6);
      }
      if (this.age == 16) {
         for (ServerPlayer one : this.hunters(7.0)) {
            Fight.throwBack(one, this.getX(), this.getZ(), 6.0, 0.4);
         }
      }
      GateE4Fight fight = this.fights();
      if (this.age == 40 && fight != null) {
         fight.whole((GateStage)this.stage);
         this.stage.sound(SoundEvents.BELL_BLOCK, 0, 1, 0, 2.4F, 0.8F);
      }
   }

   @Override
   protected void turning(ServerLevel level, int phase) {
      this.chokes(level);
   }
}
