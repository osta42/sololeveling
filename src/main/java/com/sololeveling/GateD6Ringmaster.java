package com.sololeveling;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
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
 * The Ringmaster (docs/gates/d6-iron-carousel.md, section 9): iron, wound up with a key, in a hat that is his own ride.
 * After every heavy blow he runs down and has to be wound again; that is when to hit him. At half his strength the floor
 * goes faster and its inner ring the other way.
 */
public final class GateD6Ringmaster extends GateLord implements GateD6Ride.Loose {
   public static final int CRACK = FIRST, WHEEL = FIRST + 1, ABOARD = FIRST + 2, SEAT = FIRST + 3, LAP = FIRST + 4, SPENT = FIRST + 5, RIDDEN = FIRST + 6, HALF = FIRST + 7, WHISTLE = FIRST + 8;
   /** The first crack was parried, so there is no second; he holds somebody on the whip; he is on his horse and it runs. */
   public static final int STOPPED = 0, HOLDS = 1, RUNS = 2, HALVED = 3;
   /** Ticks before each of them lands, and how long he turns to the second half. */
   public static final int CRACKS = 14, BACKS = 28, WHIRLS = 26, ROUND = 10, TAKES = 20, SWINGS = 34, MOUNTS = 34, TURNS = 70;
   public static final double NEAR = 2.6, FAR = 7.5, LANE = 8.0, SEAT_LANE = 7.0;
   static final double GALLOP = 0.9;
   private boolean halved;
   private int spent = 55, aboard = 120, seat = 260, lap = 400, close, away, last, blows, rail, way = 1, lapped;
   private double angle, gone;
   private ServerPlayer wanted;
   private final Set<UUID> struck = new HashSet<>();

   public GateD6Ringmaster(EntityType<? extends GateD6Ringmaster> type, Level level) {
      super(type, level, BossEvent.BossBarColor.YELLOW);
   }

   @Override
   public String shape() {
      return "ringmaster";
   }

   private GateD6Ride ride() {
      return GateD6Crowd.ride(this.stage);
   }

   private GateStage gate() {
      return this.stage instanceof GateStage gate ? gate : null;
   }

   /** The second half has begun: two rails at a time. */
   boolean second() {
      return this.halved || this.phase() > 1;
   }

   @Override
   public boolean loose() {
      return this.act() == LAP && this.flag(RUNS);
   }

   @Override
   protected boolean kicks() {
      // the whip's second crack goes all round behind him; more would leave no place to stand
      return false;
   }

   @Override
   protected double throwing() {
      return 5.0;
   }

   // ---------------------------------------------------------------- his health

   @Override
   protected float floorHealth() {
      return this.phases() > 1 ? super.floorHealth() : this.halved ? 0.0F : this.getMaxHealth() * 0.5F;
   }

   @Override
   protected void spent(ServerLevel level) {
      if (this.phases() > 1) {
         super.spent(level);
      } else if (!this.halved) {
         this.halved = true;
         this.flag(HALVED, true);
         this.act(HALF);
      }
   }

   @Override
   protected boolean untouched(DamageSource source) {
      return this.act() == HALF || super.untouched(source);
   }

   @Override
   protected boolean canReel() {
      return this.act() != HALF && this.act() != SPENT && this.act() != RIDDEN && super.canReel();
   }

   @Override
   public boolean hurt(DamageSource source, float amount) {
      boolean ours = !this.level().isClientSide && source.getEntity() != null;
      boolean hit = super.hurt(source, ours && (this.act() == SPENT || this.act() == RIDDEN) ? amount * 1.3F : amount);
      if (hit && ours && this.act() == WHISTLE && ++this.blows >= 3) {
         this.sound(SoundEvents.CHAIN_BREAK, 1.2F, 1.4F);
         this.runDown(30);
      }
      return hit;
   }

   @Override
   protected int turns() {
      return TURNS;
   }

   @Override
   protected void turning(ServerLevel level, int phase) {
      this.throwLever(level);
   }

   // ---------------------------------------------------------------- choosing

   @Override
   protected void always(ServerLevel level) {
      super.always(level);
      this.aboard--;
      this.seat--;
      this.lap--;
   }

   private void begin(int act) {
      this.last = act;
      this.struck.clear();
      this.blows = 0;
      this.flag(STOPPED, false);
      this.act(act);
   }

   /** The brake has been pulled by this hunter: he goes for them next. */
   void pulled(ServerPlayer hunter) {
      this.wanted = hunter;
   }

   @Override
   protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
      GateD6Ride ride = this.ride();
      GateStage gate = this.gate();
      if (ride == null || gate == null) {
         return;
      }
      boolean hunt = gate.clear == GateRoll.Clear.HUNT;
      if (distance > 30.0 && !hunt) {
         if (++this.away > 200) {
            Vec3 home = this.stage.world(0, 1, -4);
            if (this.tickCount % 20 == 0 && this.distanceToSqr(home) > 9.0) {
               this.getNavigation().moveTo(home.x, home.y, home.z, 1.0);
            }
            return;
         }
      } else {
         this.away = 0;
      }
      if (hunt && this.second() && ride.out(hunter.getX(), hunter.getZ()) > 24.0) {
         // he does not leave his carousel a second time: they have to come to him
         Vec3 home = this.stage.world(0, 1, -4);
         if (this.distanceToSqr(home) > 9.0) {
            if (this.tickCount % 20 == 0) {
               this.getNavigation().moveTo(home.x, home.y, home.z, 1.2);
            }
         } else {
            this.face(hunter.getX(), hunter.getZ(), 6.0F);
         }
         return;
      }
      // a lit rail under him: he steps off it, if he is let
      int under = ride.under(this.getX(), this.getZ(), 1.7);
      if (under >= 0 && ride.deck(this.getX(), this.getY(), this.getZ()) > 0) {
         double r = GateD6Deck.RAILS[under], out = ride.out(this.getX(), this.getZ()), to = out >= r && r < 18.0 || r < 8.0 ? r + 2.2 : r - 2.2;
         Vec3 off = ride.place(ride.round(this.getX(), this.getZ()), to);
         this.getNavigation().stop();
         this.getMoveControl().setWantedPosition(off.x, off.y, off.z, 1.0);
         return;
      }
      this.close = distance > 3.0 && distance < 7.5 ? this.close + 1 : Math.max(0, this.close - 1);
      if (this.gap <= 0 && Math.abs(hunter.getY() - this.getY()) < 3.0) {
         if (this.choose(level, ride, gate, hunter, distance, hunt)) {
            return;
         }
      }
      this.stalk(hunter, 3.4, distance > 14.0 ? 1.35 : 1.0);
   }

   private boolean choose(ServerLevel level, GateD6Ride ride, GateStage gate, ServerPlayer hunter, double distance, boolean hunt) {
      if (this.wanted != null) {
         ServerPlayer one = this.wanted;
         if (!Fight.fair(one) || one.level() != this.level() || this.distanceTo(one) > 24.0) {
            this.wanted = null;
         } else {
            this.prey(one);
            if (flat(this.getX(), this.getZ(), one) < SEAT_LANE - 0.6 && this.hasLineOfSight(one)) {
               this.wanted = null;
               this.seat = 380;
               this.begin(SEAT);
            } else {
               this.stalk(one, 5.0, 1.4);
            }
            return true;
         }
      }
      boolean on = ride.deck(hunter.getX(), hunter.getY(), hunter.getZ()) > 0, mine = ride.deck(this.getX(), this.getY(), this.getZ()) > 0;
      if (this.phase() > 1 && this.lap <= 0 && on && mine && !ride.trotting()) {
         this.lap = 700 + this.random.nextInt(160);
         this.begin(LAP);
         return true;
      }
      if (on && this.aboard <= 0 && this.last != ABOARD && !ride.braked() && !ride.trotting()) {
         this.aboard = 260 + this.random.nextInt(80);
         this.begin(ABOARD);
         return true;
      }
      if (hunt && !this.second() && this.last != WHISTLE && this.sleepers(gate) > 0) {
         this.begin(WHISTLE);
         return true;
      }
      int near = this.hunters(7.0).size();
      if (this.last != WHEEL && distance < 7.0 && (this.close > 50 || near > 1 && this.random.nextInt(4) == 0)) {
         this.close = 0;
         this.begin(WHEEL);
         return true;
      }
      if (this.seat <= 0 && this.last != SEAT) {
         ServerPlayer far = null;
         for (ServerPlayer one : this.hunters(SEAT_LANE)) {
            if (Holds.can(one) && this.hasLineOfSight(one) && (far == null || one.distanceToSqr(this) > far.distanceToSqr(this))) {
               far = one;
            }
         }
         if (far != null) {
            this.seat = 360 + this.random.nextInt(120);
            this.prey(far);
            this.begin(SEAT);
            return true;
         }
      }
      if (distance < 7.4 && this.off(hunter) < 60.0F && (this.last != CRACK || this.random.nextInt(12) == 0)) {
         this.begin(CRACK);
         return true;
      }
      if (distance < 5.0 && this.last == CRACK && this.random.nextInt(10) == 0) {
         this.close = 0;
         this.begin(WHEEL);
         return true;
      }
      return false;
   }

   /** The nearest group that still sleeps and would not be too much, or 0. */
   private int sleepers(GateStage gate) {
      int best = 0;
      double near = 1.0E9;
      for (int group = 1; group <= 3; group++) {
         List<FloorMob> all = gate.group(group);
         if (all.isEmpty() || !all.getFirst().asleep() || gate.awake() + all.size() > Math.max(6, gate.most())) {
            continue;
         }
         double d = all.getFirst().distanceToSqr(this);
         if (d < near) {
            near = d;
            best = group;
         }
      }
      return best;
   }

   // ---------------------------------------------------------------- his attacks

   private void runDown(int ticks) {
      this.spent = ticks;
      this.flag(HOLDS, false);
      this.act(SPENT);
      this.sound(SoundEvents.PISTON_CONTRACT, 1.6F, 0.6F);
   }

   private boolean inLane(ServerPlayer player, double to, double wide) {
      double a = Math.toRadians(this.getYRot()), fx = -Math.sin(a), fz = Math.cos(a), dx = player.getX() - this.getX(), dz = player.getZ() - this.getZ(), along = dx * fx + dz * fz;
      return along > -0.5 && along <= to + 0.3 && Math.abs(-dx * fz + dz * fx) <= wide / 2.0 + 0.3 && Math.abs(player.getY() - this.getY()) < 3.0;
   }

   @Override
   protected void strike(ServerLevel level, int act) {
      ServerPlayer hunter = this.nearest();
      switch (act) {
         case CRACK -> this.crack(level, hunter);
         case WHEEL -> this.wheel(level);
         case ABOARD -> this.aboard(hunter);
         case SEAT -> this.seat(level, hunter);
         case LAP -> this.lap(level, hunter);
         case HALF -> {
            this.throwLever(level);
            if (this.age >= TURNS) {
               this.done(20);
            }
         }
         case WHISTLE -> {
            if (this.age == 1) {
               this.sound(SoundEvents.ARMOR_EQUIP_GOLD.value(), 1.4F, 0.8F);
            }
            if (this.age == 18 || this.age == 24) {
               this.sound(SoundEvents.NOTE_BLOCK_FLUTE.value(), 4.0F, this.age == 18 ? 1.5F : 2.0F);
            }
            if (this.age >= 30) {
               GateStage gate = this.gate();
               int group = gate == null ? 0 : this.sleepers(gate);
               if (group > 0) {
                  gate.wake(group);
               }
               this.done(30);
            }
         }
         case SPENT, RIDDEN -> {
            int all = act == RIDDEN ? 70 : this.spent;
            if (act == RIDDEN && this.age == 1) {
               this.sound(SoundEvents.ANVIL_LAND, 2.0F, 0.5F);
            }
            // the key goes round three times, and he stands up
            if (this.age == all - 18 || this.age == all - 12 || this.age == all - 6) {
               this.sound(SoundEvents.SPYGLASS_USE, 2.0F, 0.6F);
               this.sound(SoundEvents.CHAIN_PLACE, 1.2F, 0.6F);
            }
            if (this.age >= all) {
               this.done(16);
            }
         }
         default -> this.done(20);
      }
   }

   /** Ticks his running down lasts, for his art. */
   public int lasts() {
      return this.act() == RIDDEN ? 70 : this.openFor();
   }

   // the length of a running down goes to the client in the high bits of the flags
   private int openFor() {
      for (int i = 0; i < LASTS.length; i++) {
         if (this.flag(8 + i)) {
            return LASTS[i];
         }
      }
      return 55;
   }

   private static final int[] LASTS = {30, 40, 55, 65, 80};

   @Override
   protected void act(int act) {
      if (act == SPENT) {
         for (int i = 0; i < LASTS.length; i++) {
            this.flag(8 + i, LASTS[i] == this.spent);
         }
      }
      if (act != LAP && this.act() == LAP) {
         this.flag(RUNS, false);
         if (this.ride() != null) {
            this.ride().dark(this.rail);
         }
      }
      if (act != SEAT && this.flag(HOLDS)) {
         this.flag(HOLDS, false);
         Holds.drop(this);
      }
      super.act(act);
   }

   private void crack(ServerLevel level, ServerPlayer hunter) {
      if (this.age == 1) {
         this.sound(SoundEvents.CHAIN_PLACE, 1.6F, 1.3F);
      }
      if (this.age < CRACKS - 4 && hunter != null) {
         this.face(hunter.getX(), hunter.getZ(), 12.0F);
      }
      if (this.age == CRACKS) {
         this.sound(SoundEvents.FIREWORK_ROCKET_BLAST, 1.6F, 1.7F);
         Vec3 tip = this.ahead(LANE - 0.4);
         Fx.shards(level, tip.x, tip.y + 0.5, tip.z, 12, 0.3, 0.4, GateD6Ride.GOLD);
         for (ServerPlayer player : this.hunters(12.0)) {
            if (this.inLane(player, LANE, 1.8) && Fight.hurt(player, this.damageSources().mobAttack(this), this.power(1.0F))) {
               Fight.throwBack(player, this.getX(), this.getZ(), 3.0, 0.3);
               Wounds.add(player, Wounds.Kind.BLEED, this, 1);
            }
         }
      }
      if (this.flag(STOPPED)) {
         // turned aside: his arm is flung up and he stands open
         if (this.age >= CRACKS + 45) {
            this.done(10);
         }
         return;
      }
      if (this.age == BACKS - 6) {
         this.sound(SoundEvents.CHAIN_PLACE, 1.4F, 0.8F);
      }
      if (this.age == BACKS) {
         this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.6F, 0.7F);
         this.swing(4.4, 200.0F, 0.7F);
      }
      if (this.age >= BACKS + 20) {
         this.done(8);
      }
   }

   private void wheel(ServerLevel level) {
      if (this.age < WHIRLS && this.age % 6 == 1) {
         this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.4F, 0.5F + this.age * 0.02F);
      }
      if (this.age == WHIRLS) {
         this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 2.4F, 0.5F);
         this.sound(SoundEvents.NOTE_BLOCK_BELL.value(), 2.0F, 0.6F);
      }
      if (this.age >= WHIRLS && this.age < WHIRLS + ROUND) {
         // once round, from before him, clockwise as seen from above
         double from = (this.age - WHIRLS) * 360.0 / ROUND, to = from + 360.0 / ROUND + 12.0;
         for (ServerPlayer player : this.hunters(11.0)) {
            double d = flat(this.getX(), this.getZ(), player), a = Mth.positiveModulo(Math.toDegrees(Math.atan2(player.getZ() - this.getZ(), player.getX() - this.getX())) - 90.0 - this.getYRot(), 360.0);
            if (d < NEAR - 0.1 || d > FAR + 0.3 || a < from || a > to || Math.abs(player.getY() - this.getY()) > 2.2 || !this.struck.add(player.getUUID())) {
               continue;
            }
            if (Fight.hurt(player, this.damageSources().mobAttack(this), this.power(1.4F))) {
               Fight.throwBack(player, this.getX(), this.getZ(), 6.0, 0.42);
            }
            if (this.act() != WHEEL) {
               return;
            }
         }
      }
      if (this.age >= WHIRLS + ROUND + 6) {
         this.runDown(55);
      }
   }

   private void aboard(ServerPlayer hunter) {
      GateD6Ride ride = this.ride();
      if (this.age == 1) {
         this.sound(SoundEvents.NOTE_BLOCK_BELL.value(), 3.0F, 1.0F);
      }
      if (hunter != null && this.age < 12) {
         this.face(hunter.getX(), hunter.getZ(), 16.0F);
      }
      if (this.age == 6 && hunter != null && ride != null) {
         int first = GateD6Deck.rail(ride.out(hunter.getX(), hunter.getZ()), -1);
         boolean back = this.random.nextBoolean();
         ride.aboard(this, first, back, hunter);
         if (this.second()) {
            // a second one beside it, the other way: there is always a free strip between
            int other = first >= 3 ? first - 2 : first + 2;
            ride.aboard(this, other, !back, hunter);
         }
      }
      if (this.age >= 26) {
         this.done(22);
      }
   }

   private void seat(ServerLevel level, ServerPlayer hunter) {
      if (this.age == 1) {
         this.sound(SoundEvents.CHAIN_FALL, 1.8F, 0.8F);
      }
      if (this.age < TAKES - 5 && hunter != null) {
         this.face(hunter.getX(), hunter.getZ(), 10.0F);
      }
      if (this.age == TAKES) {
         this.sound(SoundEvents.CROSSBOW_SHOOT, 1.6F, 0.7F);
         ServerPlayer taken = null;
         for (ServerPlayer player : this.hunters(10.0)) {
            if (this.inLane(player, SEAT_LANE, 1.2) && (taken == null || player.distanceToSqr(this) < taken.distanceToSqr(this))) {
               taken = player;
            }
         }
         boolean hit = taken != null && Fight.hurt(taken, this.damageSources().mobAttack(this), this.power(0.4F));
         if (this.act() != SEAT) {
            return;
         }
         double ahead = hit ? Mth.clamp(flat(this.getX(), this.getZ(), taken) - 0.5, 3.0, 5.0) : 0.0;
         if (hit && Holds.seize(this, taken, SWINGS, ahead, 1.6, held -> {
            this.flag(HOLDS, false);
            Holds.toss(this, held, 9.0, this.power(0.8F));
            this.sound(SoundEvents.PLAYER_ATTACK_KNOCKBACK, 1.6F, 0.6F);
         })) {
            Wounds.add(taken, Wounds.Kind.UNMOORED, this, 1);
            this.flag(HOLDS, true);
         } else {
            this.runDown(40);
         }
         return;
      }
      if (this.age > TAKES) {
         if (this.flag(HOLDS) && Holds.of(this) != null) {
            // round and round
            float by = 5.0F + 9.0F * Math.min(1.0F, (this.age - TAKES) / 12.0F);
            this.setYRot(this.getYRot() + by);
            this.yBodyRot = this.getYRot();
            this.setYHeadRot(this.getYRot());
            if (this.age % 8 == 0) {
               this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.4F, 0.6F);
            }
         } else if (this.flag(HOLDS)) {
            // a friend cut them loose
            this.runDown(40);
         } else if (this.age > TAKES + SWINGS + 14) {
            this.done(20);
         }
      }
   }

   private void lap(ServerLevel level, ServerPlayer hunter) {
      GateD6Ride ride = this.ride();
      if (ride == null) {
         this.done(20);
         return;
      }
      if (this.age == 1) {
         this.rail = GateD6Deck.rail(hunter == null ? 13.8 : ride.out(hunter.getX(), hunter.getZ()), -1);
         this.way = this.random.nextBoolean() ? 1 : -1;
         ride.light(this.rail, MOUNTS + 200);
         this.sound(SoundEvents.NOTE_BLOCK_BELL.value(), 3.0F, 0.6F);
         this.sound(SoundEvents.CHAIN_PLACE, 2.0F, 0.6F);
      }
      double r = GateD6Deck.RAILS[this.rail];
      if (this.age < MOUNTS) {
         // on to his rail and round to the way it goes
         double a = ride.round(this.getX(), this.getZ());
         if (this.age > 6 && this.age < 26) {
            Vec3 to = ride.place(a, r).subtract(this.position());
            Floor03Belts.shift(this, new Vec3(to.x, 0.0, to.z).scale(0.22));
         }
         this.face(this.getX() - Math.sin(a) * this.way * 8.0, this.getZ() + Math.cos(a) * this.way * 8.0, 14.0F);
         if (this.age == 20) {
            this.sound(SoundEvents.HORSE_ANGRY, 1.8F, 0.6F);
         }
         return;
      }
      if (this.age == MOUNTS) {
         this.angle = ride.round(this.getX(), this.getZ());
         this.gone = 0;
         this.lapped = 0;
         this.flag(RUNS, true);
         this.sound(SoundEvents.HORSE_GALLOP, 2.0F, 0.5F);
      }
      ride.light(this.rail, 20);
      if (ride.braked()) {
         // the brake holds him as well
         this.setDeltaMovement(Vec3.ZERO);
         return;
      }
      this.angle += this.way * GALLOP / r;
      this.gone += GALLOP;
      Vec3 to = ride.place(this.angle, r);
      this.setPos(to.x, to.y, to.z);
      this.setDeltaMovement(Vec3.ZERO);
      this.fallDistance = 0.0F;
      float yaw = (float)Math.toDegrees(Math.atan2(Math.cos(this.angle) * this.way, -Math.sin(this.angle) * this.way)) - 90.0F;
      this.setYRot(yaw);
      this.yBodyRot = yaw;
      this.setYHeadRot(yaw);
      if (this.age % 4 == 0) {
         this.sound(SoundEvents.ANVIL_STEP, 1.2F, 1.4F);
      }
      if ((this.age - MOUNTS) % 22 == 4) {
         this.sound(SoundEvents.FIREWORK_ROCKET_BLAST, 1.6F, 1.5F);
         for (ServerPlayer player : this.stage.hunters()) {
            if (ride.deck(player.getX(), player.getY(), player.getZ()) > 0) {
               ride.mark(this, player.getX(), this.getY(), player.getZ(), 1.6 / WIDER, 22, 0.9F, null);
            }
         }
      }
      if (this.gone > this.lapped * 40.0 + 40.0) {
         this.lapped++;
         this.struck.clear();
      }
      for (ServerPlayer player : this.hunters(5.0)) {
         if (flat(this.getX(), this.getZ(), player) < 1.9 && this.off(player) < 100.0F && Math.abs(player.getY() - this.getY()) < 1.8 && this.struck.add(player.getUUID())) {
            if (Fight.hurt(player, this.damageSources().mobAttack(this), this.power(1.2F))) {
               GateD6Ride.aside(player, to, this.angle, this.way, ride.out(player.getX(), player.getZ()) >= r, 4.0);
            }
            if (this.act() != LAP) {
               return;
            }
         }
      }
      if (this.gone >= Math.PI * 2 * r) {
         ride.dark(this.rail);
         this.runDown(65);
      }
   }

   @Override
   protected void parried(ServerPlayer player) {
      switch (this.act()) {
         case CRACK -> {
            if (this.age <= CRACKS + 1) {
               this.flag(STOPPED, true);
            }
         }
         case WHEEL -> this.runDown(55);
         case SEAT -> this.runDown(40);
         case LAP -> {
            this.sound(SoundEvents.ANVIL_LAND, 2.0F, 0.6F);
            this.runDown(80);
         }
         default -> {
         }
      }
   }

   @Override
   public void die(DamageSource source) {
      super.die(source);
      if (!this.level().isClientSide) {
         // off his horse, and the rail goes dark
         this.act(REST);
      }
   }

   /** His own three horses have run into him. False if they cannot just now. */
   boolean riddenDown() {
      int act = this.act();
      if (act == TURN || act == HALF || act == LAP || act == WAKE || act == RIDDEN || !this.isAlive()) {
         return false;
      }
      this.act(RIDDEN);
      this.stage.hurt(this, 0.02F);
      return true;
   }

   // ---------------------------------------------------------------- half

   /** Seventy ticks: thrown upright, everyone pushed off, the whip round the lever, and the floor goes over to its second pace. */
   private void throwLever(ServerLevel level) {
      GateD6Ride ride = this.ride();
      GateStage gate = this.gate();
      if (ride == null || gate == null) {
         return;
      }
      Vec3 lever = gate.world(0, 1, -8.4);
      if (this.age == 1) {
         Holds.drop(this);
         if (gate.clear == GateRoll.Clear.HUNT && ride.out(this.getX(), this.getZ()) > 12.0) {
            // back on his own ground, and he does not leave it again
            Fx.shards(level, this.getX(), this.getY() + 2.0, this.getZ(), 40, 0.8, 0.5, GateD6Ride.GOLD);
            gate.move(this, 0, 1, -2.5);
            Fx.shards(level, this.getX(), this.getY() + 2.0, this.getZ(), 40, 0.8, 0.5, GateD6Ride.GOLD);
         }
         this.sound(SoundEvents.ANVIL_LAND, 2.0F, 0.5F);
         this.sound(SoundEvents.PISTON_EXTEND, 2.0F, 0.5F);
         for (ServerPlayer player : this.hunters(6.0)) {
            Fight.throwBack(player, this.getX(), this.getZ(), 5.0, 0.35);
         }
      }
      this.face(lever.x, lever.z, 12.0F);
      if (this.age == 26) {
         this.sound(SoundEvents.CROSSBOW_SHOOT, 2.0F, 0.6F);
      }
      if (this.age == 34 && gate.gate instanceof GateD6 plan) {
         plan.faster(gate, this.phase() > 1);
      }
      if (this.age > 34 && this.age < 60 && this.age % 3 == 0) {
         double a = this.random.nextDouble() * Math.PI * 2, r = this.random.nextBoolean() ? 12.0 : 20.0;
         Vec3 at = ride.place(a, r);
         Fx.shards(level, at.x, at.y + 0.1, at.z, 8, 0.2, 0.4, 0xFFB040);
         level.playSound(null, at.x, at.y, at.z, SoundEvents.ANVIL_STEP, net.minecraft.sounds.SoundSource.HOSTILE, 1.6F, 0.5F);
      }
   }

   // ---------------------------------------------------------------- the end of him

   @Override
   protected SoundEvent getHurtSound(DamageSource source) {
      return SoundEvents.IRON_GOLEM_HURT;
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SoundEvents.PISTON_CONTRACT;
   }

   @Override
   protected void playStepSound(net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState state) {
      this.playSound(SoundEvents.IRON_GOLEM_STEP, 0.7F, 1.4F);
   }
}
