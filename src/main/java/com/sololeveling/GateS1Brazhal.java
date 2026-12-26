package com.sololeveling;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * Brazhal, the Unfinished Smith: a smith of iron whom the giants left before he was done. He taps the anvil where he wants
 * the great hammer to fall, and it falls there on whoever stands under it, himself too. {@link GateS1Hammer} has the hammer,
 * the cracks and the lake; here is only he.
 */
public final class GateS1Brazhal extends GateLord {
   public static final int FULLER = FIRST, UPSET = FIRST + 1, FINGERS = FIRST + 2, DRAW = FIRST + 3, BREATH = FIRST + 4, CALL = FIRST + 5, SLAG = FIRST + 6, CRACKS = FIRST + 7, ROW = FIRST + 8, HEAVE = FIRST + 9;
   /** A leap over the deep, the look before it, the nail pulled out of its block, the hammer he bends for, under the great one, his arm flung open. */
   public static final int STRIDE = FIRST + 10, LOOK = FIRST + 11, PULL = FIRST + 12, FETCH = FIRST + 13, CRUSHED = FIRST + 14, REBOUND = FIRST + 15, QUENCHED = FIRST + 16;
   /** It glows; dents 3 to 5; the nail in his fist; he heaves to the east; he has a hunter in his hand. */
   public static final int HOT = 0, DENTS = 3, NAIL = 6, EAST = 7, HOLDS = 8;
   static final int CROUCH = 24, FLIGHT = 30, HEAVES = 32, SLIDES = 40;
   /** When the taps fall: long, long, short. */
   static final int TAP1 = 30, TAP2 = 58, TAP3 = 72;
   static final int PALE = GateS1Thing.PALE;
   private static final double[][][] LANDS = {{{-62, 12, 50}, {-66, 12, 68}}, {{0, 4, 42}}, {{68, 12, 54}, {74, 12, 66}}, {{-76, 4, -2}, {-74, 4, -20}}, {{78, 4, -8}}};
   private static final GateS1Place.Piece[] ON = {GateS1Place.BENCH, GateS1Place.SWAGE, GateS1Place.SCUTTLE, GateS1Place.BELLOWS, GateS1Place.TROUGH};

   private final long[] ready = new long[24];
   private int opened, twice, last = -1, underThisPhase, reboundFor, side = 1, errand;
   private long softUntil, wetUntil, rootedUntil, arrived, farSince;
   private Vec3 point, from, to;
   private double landing = 3.6;
   private boolean had, walked;
   private Vec3 lies;

   public GateS1Brazhal(EntityType<? extends GateS1Brazhal> type, Level level) {
      super(type, level, BossEvent.BossBarColor.RED);
   }

   @Override
   public String shape() {
      return "brazhal";
   }

   @Override
   public float scale() {
      return 2.1F;
   }

   @Override
   protected int waking() {
      return 100;
   }

   @Override
   protected int dying() {
      return GateS1.DIES;
   }

   @Override
   protected double throwing() {
      return 7.0;
   }

   /** While he is open he does not kick whoever stands behind him: that is where they should be. */
   @Override
   protected boolean kicks() {
      int act = this.act();
      return super.kicks() && !this.flag(HOT) && act != CRUSHED && act != FETCH && act != REBOUND && act != STRIDE && act != TURN;
   }

   @Override
   protected int turns() {
      return this.phase() >= 3 ? 100 : 50;
   }

   private GateStage gate() {
      return this.stage instanceof GateStage gate ? gate : null;
   }

   private GateS1Hammer hammer() {
      return GateS1Hammer.of(this.gate());
   }

   private double mx() {
      return this.stage.x(this.getX());
   }

   private double mz() {
      return this.stage.z(this.getZ());
   }

   private boolean home(double in) {
      return GateS1Place.ANVIL.holds(this.mx(), this.mz(), in) && Math.abs(this.stage.y(this.getY())) < 3.0;
   }

   /** The hold is over: he comes for the nail, takes it, and goes back with it. */
   void fetchNail() {
      this.errand = 1;
   }

   // ---------------------------------------------------------------- soft, struck, crushed

   private void soft(int ticks) {
      long now = this.level().getGameTime();
      if (now >= this.wetUntil) {
         this.softUntil = Math.max(this.softUntil, now + ticks);
         this.flag(HOT, true);
      }
   }

   @Override
   public boolean hurt(DamageSource source, float amount) {
      return super.hurt(source, this.flag(HOT) && source.getEntity() != null ? amount * GateS1Thing.SOFT : amount);
   }

   /** He stands on the anvil's face, and nothing keeps the hammer from him. */
   boolean standsOnFace() {
      return this.isAlive() && this.home(0.0) && this.act() != TURN && this.act() != STRIDE && this.act() != WAKE;
   }

   /** The great hammer has come down on its own smith. */
   void underIt() {
      ServerLevel level = (ServerLevel)this.level();
      this.letGo();
      this.act(CRUSHED);
      this.soft(110);
      this.sound(SoundEvents.SHIELD_BREAK, 4.0F, 0.5F);
      Fx.shards(level, this.getX(), this.getY() + 5, this.getZ(), 60, 2.0, 0.8, 0xFFB050);
      this.hammer().lift();
      if (this.underThisPhase >= 3) {
         return;
      }
      this.underThisPhase++;
      for (int bit = DENTS; bit < DENTS + 3; bit++) {
         if (!this.flag(bit)) {
            this.flag(bit, true);
            break;
         }
      }
      // the most a Lord can lose in a second takes this in too: what it swallowed is made up for
      float should = Math.max(1.0F, this.getHealth() - this.getMaxHealth() * 0.05F);
      if (this.getHealth() > this.getMaxHealth() * 0.05F + 1.0F) {
         this.stage.hurt(this, 0.05F);
      }
      if (this.isAlive() && this.getHealth() > should) {
         this.setHealth(should);
      }
   }

   private void letGo() {
      if (Holds.of(this) != null) {
         Holds.drop(this);
      }
      this.flag(HOLDS, false);
   }

   @Override
   protected boolean canReel() {
      int act = this.act();
      return act != CRUSHED && act != STRIDE && act != PULL && act != WAKE && super.canReel();
   }

   @Override
   protected void always(ServerLevel level) {
      super.always(level);
      if (this.gate() == null || !this.isAlive()) {
         return;
      }
      long now = level.getGameTime();
      boolean hot = now < this.softUntil || this.phase() >= 3 && now >= this.wetUntil && this.act() != TURN;
      if (this.flag(HOT) != hot) {
         this.flag(HOT, hot);
      }
      if (this.act() != CALL) {
         this.hammer().release();
      }
      if (this.act() != STRIDE && this.isNoGravity()) {
         this.setNoGravity(false);
      }
      if (this.flag(HOLDS) && Holds.of(this) == null) {
         this.flag(HOLDS, false);
      }
      if (this.act() == REEL) {
         this.letGo();
      }
      if (this.act() == CRUSHED && this.age > 20 && this.floorHealth() > 0 && this.getHealth() <= this.floorHealth() + 0.01F) {
         // the end of a phase does not wait for him to get up
         this.act(REST);
      }
      if (this.stage.y(this.getY()) < -7.0 && this.act() != STRIDE) {
         this.leap(0, 0, -30, 3.6);
      }
      if (this.tickCount % 11 == 0 && this.act() == REST && this.getDeltaMovement().horizontalDistanceSqr() > 0.002) {
         this.sound(SoundEvents.IRON_GOLEM_STEP, 2.0F, 0.5F);
         this.sound(SoundEvents.ANVIL_PLACE, 0.5F, 0.5F);
      }
      if (this.tickCount % 100 == 0) {
         this.sound(SoundEvents.BREEZE_IDLE_AIR, 1.6F, 0.5F);
      }
   }

   @Override
   protected void turning(ServerLevel level, int phase) {
      this.getNavigation().stop();
      if (this.age == 1) {
         this.letGo();
         this.clearFloor();
         this.underThisPhase = this.opened = 0;
         this.softUntil = 0;
         this.hammer().still();
      }
      if (this.age == 20) {
         this.sound(SoundEvents.ANVIL_LAND, 4.0F, phase == 2 ? 1.6F : 0.6F);
         for (ServerPlayer player : this.hunters(12.0)) {
            if (flat(this.getX(), this.getZ(), player) < 8.0) {
               Fight.throwBack(player, this.getX(), this.getZ(), 7.0, 0.36);
            }
         }
         if (phase == 2) {
            this.hammer().stir();
         } else {
            level.sendParticles(ParticleTypes.LAVA, this.getX(), this.getY() + 6, this.getZ(), 60, 1.5, 1.5, 1.5, 0.3);
            this.sound(SoundEvents.COPPER_BREAK, 3.0F, 0.5F);
         }
      }
   }

   // ---------------------------------------------------------------- what he does next

   private boolean may(int act, int every) {
      long now = this.level().getGameTime();
      if (now < this.ready[act - FIRST]) {
         return false;
      }
      this.ready[act - FIRST] = now + every;
      return true;
   }

   private void begin(int act) {
      this.twice = act == this.last ? this.twice + 1 : 1;
      this.last = act;
      this.had = this.walked = false;
      this.point = null;
      this.getNavigation().stop();
      this.getMoveControl().setWantedPosition(this.getX(), this.getY(), this.getZ(), 0.0);
      this.act(act);
   }

   private void rest() {
      this.done(new int[] {26, 22, 18}[Math.clamp(this.phase() - 1, 0, 2)]);
   }

   @Override
   protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
      if (this.gate() == null) {
         return;
      }
      if (this.errand == 1) {
         this.errand = 2;
         this.leap(0, 4, 38, 4.0);
         return;
      }
      if (this.errand == 3) {
         this.errand = 4;
         this.leap(0, 0, -30, 3.6);
         return;
      }
      if (this.errand == 0 && this.gate().clear == GateRoll.Clear.HUNT ? this.hunting(level, hunter) : !this.home(-2) && this.goHome()) {
         return;
      }
      this.walk(hunter, distance);
      if (this.gap > 0) {
         return;
      }
      this.choose(level, hunter, distance);
   }

   private boolean goHome() {
      this.leap(0, 0, -30, 3.6);
      return true;
   }

   /** Phase 1 of a hunt: over the deep, from piece to piece, to where they are. */
   private boolean hunting(ServerLevel level, ServerPlayer hunter) {
      long now = level.getGameTime();
      boolean home = this.home(-2);
      if (this.phase() > 1) {
         return !home && this.goHome();
      }
      if (this.isInWater() && now >= this.rootedUntil) {
         return this.goHome();
      }
      double x = this.stage.x(hunter.getX()), z = this.stage.z(hunter.getZ());
      GateS1Place.Piece his = GateS1Place.piece(this.mx(), this.mz()), theirs = GateS1Place.piece(x, z);
      if (!home && now - this.arrived > 1000) {
         this.arrived = now + 160;
         return this.goHome();
      }
      if (theirs != null && theirs == his || this.gap > 0 || home && now < this.arrived) {
         return false;
      }
      if (theirs == GateS1Place.ANVIL) {
         return this.goHome();
      }
      if (theirs == GateS1Place.DOORSTEP) {
         if (this.farSince == 0) {
            this.farSince = now;
         }
         if (now - this.farSince > 400) {
            this.farSince = now - 300;
            this.begin(SLAG);
            return true;
         }
         return home;
      }
      this.farSince = 0;
      double[] best = null;
      double least = 30 * 30;
      for (int i = 0; i < ON.length; i++) {
         for (double[] at : LANDS[i]) {
            double far = (at[0] - x) * (at[0] - x) + (at[2] - z) * (at[2] - z);
            // six away, if there is a place so far
            double score = far < 36 ? far + 400 : far;
            if (score < least && (ON[i] != his || theirs == null)) {
               least = score;
               best = at;
            }
         }
      }
      if (best == null || GateS1Place.piece(best[0], best[2]) == his) {
         return false;
      }
      this.to = this.stage.world(best[0], best[1], best[2]);
      this.landing = 3.6;
      this.begin(LOOK);
      return true;
   }

   private void leap(double x, double y, double z, double ring) {
      this.to = this.stage.world(x, y, z);
      this.landing = ring;
      this.letGo();
      this.begin(STRIDE);
   }

   /** Round the middle, not at the hunter, never nearer than five to an edge, and out from under what is coming down. */
   private void walk(ServerPlayer hunter, double distance) {
      if (this.level().getGameTime() < this.rootedUntil) {
         this.face(hunter.getX(), hunter.getZ(), 5.0F);
         return;
      }
      if (this.random.nextInt(120) == 0) {
         this.side = -this.side;
      }
      if (this.tickCount % 6 == 0) {
         double hx = this.stage.x(hunter.getX()), hz = this.stage.z(hunter.getZ()), a = Math.atan2(this.mz() - hz, this.mx() - hx) + this.side * 0.5, want = Math.clamp(distance, 6.0, 9.0);
         this.go(hx + Math.cos(a) * want, hz + Math.sin(a) * want, 0.8);
      }
      this.getLookControl().setLookAt(hunter);
      if (distance < 10.0) {
         this.face(hunter.getX(), hunter.getZ(), 5.0F);
      }
   }

   /** Straight there, on the piece he stands on. */
   private void go(double x, double z, double speed) {
      GateS1Place.Piece on = GateS1Place.piece(this.mx(), this.mz());
      if (on == null) {
         return;
      }
      if (on == GateS1Place.ANVIL) {
         // the shackles stand outside of this
         x = Math.clamp(x, -24.0, 24.0);
         z = Math.clamp(z, -44.0, -16.0);
      } else {
         x = Math.clamp(x, on.x0() + 6.0, on.x1() - 6.0);
         z = Math.clamp(z, on.z0() + 6.0, on.z1() - 6.0);
      }
      Vec3 at = this.stage.world(x, 0, z);
      this.getMoveControl().setWantedPosition(at.x, this.getY(), at.z, speed);
   }

   private void choose(ServerLevel level, ServerPlayer hunter, double distance) {
      GateS1Hammer hammer = this.hammer();
      int phase = this.phase();
      boolean home = this.home(-1), free = home && !hammer.busy();
      if (distance > 18.0 || hunter.getY() > this.getY() + 5.0 || GateS1Place.piece(this.stage.x(hunter.getX()), this.stage.z(hunter.getZ())) != GateS1Place.piece(this.mx(), this.mz())) {
         if (this.may(SLAG, 100)) {
            this.begin(SLAG);
         }
         return;
      }
      if (home) {
         // each phase shows first what is new in it
         if (phase == 1 && this.opened < 3) {
            if (distance > 9.0) {
               this.go(this.stage.x(hunter.getX()), this.stage.z(hunter.getZ()), 1.1);
               return;
            }
            this.begin(new int[] {FULLER, DRAW, UPSET}[this.opened++]);
            return;
         }
         if (phase == 2 && this.opened == 0 && free) {
            this.opened = 1;
            this.may(CALL, 520);
            this.begin(CALL);
            return;
         }
         if (phase >= 3 && this.opened == 0 && free) {
            this.opened = 1;
            this.may(ROW, 600);
            this.begin(ROW);
            return;
         }
         if (phase >= 3 && this.opened == 1 && free) {
            this.opened = 2;
            this.may(HEAVE, 560);
            this.begin(HEAVE);
            return;
         }
         if (free && (phase >= 2 || this.gate().red) && this.may(CALL, phase == 1 ? 800 : phase == 2 ? 520 : 680)) {
            this.begin(CALL);
            return;
         }
         // the row never within twelve seconds of a call
         if (free && phase >= 3 && level.getGameTime() + 240 < this.ready[CALL - FIRST] && this.may(ROW, 600)) {
            this.begin(ROW);
            return;
         }
         if (free && phase >= 3 && this.may(HEAVE, 560)) {
            this.begin(HEAVE);
            return;
         }
      }
      List<Integer> can = new ArrayList<>();
      long now = level.getGameTime();
      boolean near = distance <= 9.0;
      if (near) {
         this.maybe(can, FULLER, 3);
         this.maybe(can, DRAW, 3);
         if (now >= this.ready[FINGERS - FIRST] && Holds.can(hunter) && (phase < 3 || this.random.nextBoolean())) {
            this.maybe(can, FINGERS, 2);
         }
      }
      this.maybe(can, UPSET, near ? 3 : 2);
      if (now >= this.ready[BREATH - FIRST] && now >= this.wetUntil && (!near || this.random.nextInt(3) == 0) && (phase < 3 || this.random.nextBoolean())) {
         this.maybe(can, BREATH, 3);
      }
      if (home && phase >= 2) {
         this.maybe(can, CRACKS, 2);
      }
      if (can.isEmpty()) {
         return;
      }
      int act = can.get(this.random.nextInt(can.size()));
      if (act == FINGERS) {
         this.may(FINGERS, 360);
      } else if (act == BREATH) {
         this.may(BREATH, 320);
      }
      this.begin(act);
   }

   private void maybe(List<Integer> can, int act, int parts) {
      if (act == this.last && this.twice >= 2) {
         return;
      }
      for (int i = 0; i < parts; i++) {
         can.add(act);
      }
   }

   // ---------------------------------------------------------------- the attacks

   /** Turns while he warns, slower than he walks, and not at all in the last five ticks. */
   private void aim(ServerPlayer hunter, int blow) {
      if (hunter != null && this.age <= blow - 5) {
         this.face(hunter.getX(), hunter.getZ(), 4.0F);
      }
   }

   /** What his hands and hammer reach. He is ten high, so what he reaches begins outside his feet. */
   private int hit(double reach, float arc, float power, double blocks, Wounds.Kind wound, double inside) {
      int act = this.act(), hit = 0;
      for (ServerPlayer player : this.hunters(reach + 4.0)) {
         double d = flat(this.getX(), this.getZ(), player);
         if (d <= reach + 0.4 && d >= inside && this.off(player) <= arc / 2.0F && player.getY() - this.getY() > -2.0 && player.getY() - this.getY() < 6.0) {
            if (Fight.hurt(player, this.damageSources().mobAttack(this), this.power(power))) {
               Fight.throwBack(player, this.getX(), this.getZ(), blocks, 0.36);
               if (wound != null) {
                  Wounds.add(player, wound, this, 1);
               }
               hit++;
            }
            if (this.act() != act) {
               return hit;
            }
         }
      }
      return hit;
   }

   @Override
   protected void strike(ServerLevel level, int act) {
      ServerPlayer hunter = this.nearest();
      switch (act) {
         case FULLER -> {
            this.aim(hunter, 22);
            if (this.age == 6) {
               this.sound(SoundEvents.BREEZE_IDLE_AIR, 1.6F, 0.6F);
            }
            if (this.age < 22 && this.age % 4 == 1) {
               this.fan(level, 8.5, 200, PALE);
            }
            if (this.age == 22) {
               this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 2.4F, 0.5F);
               this.hit(8.5, 200, 1.0F, 7.0, null, 3.0);
            }
            if (this.act() == FULLER && this.age >= 46) {
               this.rest();
            }
         }
         case UPSET -> this.upset(level, hunter);
         case FINGERS -> this.fingers(level, hunter);
         case DRAW -> this.draw(level, hunter);
         case BREATH -> this.breath(level, hunter);
         case CALL -> this.call(level, hunter);
         case SLAG -> this.slag(level, hunter);
         case CRACKS -> {
            if (this.age == 1) {
               this.hammer().burn();
               this.sound(SoundEvents.ANVIL_LAND, 2.0F, 0.8F);
            }
            if (this.age >= GateS1Hammer.CRACK_WARN + 40) {
               this.rest();
            }
         }
         case ROW -> {
            if (this.age == 1) {
               this.hammer().row(this.mx() < 0);
            }
            if (this.age < 34 && this.age % 5 == 1) {
               // out of its way himself, to the strip along the nearer edge
               this.go(this.mx(), this.mz() < -30 ? -44 : -16, 1.6);
            }
            if (this.age == 34) {
               this.soft(98);
            }
            if (this.age >= 132) {
               this.rest();
            }
         }
         case HEAVE -> this.heave(level, hunter);
         case LOOK -> {
            if (this.to == null) {
               this.rest();
               return;
            }
            this.face(this.to.x, this.to.z, 6.0F);
            if (this.age == 20) {
               this.sound(SoundEvents.ANVIL_LAND, 4.0F, 1.6F);
            }
            if (this.age >= 60) {
               this.begin(STRIDE);
            }
         }
         case STRIDE -> this.stride(level);
         case PULL -> {
            this.face(this.getX(), this.getZ() + 10, 8.0F);
            if (this.age == 24 && this.gate().gate instanceof GateS1 place) {
               place.nailTaken(this.gate());
               this.flag(NAIL, true);
               this.sound(SoundEvents.GRINDSTONE_USE, 3.0F, 0.5F);
            }
            if (this.age >= 40) {
               this.errand = 3;
               this.done(0);
            }
         }
         case FETCH -> {
            this.soft(5);
            if (this.age >= 50) {
               this.rest();
            }
         }
         case CRUSHED -> {
            if (this.age >= 110) {
               this.rest();
            }
         }
         case REBOUND -> {
            if (this.age >= this.reboundFor) {
               this.rest();
            }
         }
         case QUENCHED -> {
            if (this.age >= 40) {
               this.rest();
            }
         }
         default -> this.rest();
      }
   }

   private void rebound(int ticks) {
      this.letGo();
      this.reboundFor = ticks;
      this.act(REBOUND);
      this.soft(ticks);
      this.sound(SoundEvents.ANVIL_LAND, 1.6F, 0.9F);
   }

   private void fan(ServerLevel level, double reach, double arc, int colour) {
      for (double a = -arc / 2; a <= arc / 2; a += 9) {
         double b = Math.toRadians(this.getYRot() + a);
         GateS1Thing.dot(level, this.getX() - Math.sin(b) * reach, this.getY() + 0.15, this.getZ() + Math.cos(b) * reach, colour);
      }
   }

   private void upset(ServerLevel level, ServerPlayer hunter) {
      if (this.age < 6 && hunter != null) {
         this.face(hunter.getX(), hunter.getZ(), 9.0F);
      }
      if (this.age == 6) {
         double d = hunter == null ? 7.0 : Math.clamp(flat(this.getX(), this.getZ(), hunter), 5.0, 15.0);
         Vec3 at = this.ahead(d);
         if (GateS1Place.piece(this.stage.x(at.x), this.stage.z(at.z)) == null) {
            at = this.ahead(7.0);
         }
         this.point = at;
         Vec3 there = at;
         this.markExactly(at.x, this.getY(), at.z, 4.0, 22, 0.0F, PALE, () -> {
            if (this.act() == UPSET) {
               GateS1Thing.slam(this, there.x, this.getY(), there.z, 4.0, this.power(1.5F), 7.0, Wounds.Kind.DENT);
               this.sound(SoundEvents.GENERIC_EXPLODE.value(), 1.6F, 0.7F);
               this.sound(SoundEvents.ANVIL_LAND, 3.0F, 0.5F);
               level.sendParticles(ParticleTypes.LAVA, there.x, this.getY() + 0.5, there.z, 24, 1.4, 0.2, 1.4, 0.2);
               // it sticks to the iron
               this.soft(50);
            }
         });
         this.sound(SoundEvents.CHAIN_STEP, 2.0F, 0.5F);
      }
      if (this.point != null && this.age > 6 && this.age < 26 && flat2(this.point) > 7.6) {
         Vec3 way = this.point.subtract(this.position()).multiply(1, 0, 1).normalize().scale(0.42);
         this.setDeltaMovement(way.x, this.getDeltaMovement().y, way.z);
      }
      if (this.age >= 78) {
         this.rest();
      }
   }

   private double flat2(Vec3 at) {
      return Math.hypot(at.x - this.getX(), at.z - this.getZ());
   }

   private void fingers(ServerLevel level, ServerPlayer hunter) {
      this.aim(hunter, 20);
      if (this.age < 20 && this.age % 3 == 1) {
         this.fan(level, 7.5, 50, PALE);
         GateS1Thing.lane(level, this.position(), this.getYRot(), 7.5, 1.5, PALE);
      }
      if (this.age == 4) {
         this.sound(SoundEvents.CHAIN_PLACE, 2.0F, 0.5F);
      }
      if (this.age == 20) {
         this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 2.0F, 0.6F);
         for (ServerPlayer player : this.hunters(11.0)) {
            if (flat(this.getX(), this.getZ(), player) <= 7.9 && this.off(player) <= 25.0F && Math.abs(player.getY() - this.getY()) < 5.0) {
               boolean landed = Fight.hurt(player, this.damageSources().mobAttack(this), this.power(0.6F));
               if (this.act() != FINGERS) {
                  return;
               }
               if (landed && Holds.can(player) && Holds.seize(this, player, 36, 4.0, 2.6, this::cast)) {
                  this.had = true;
                  this.flag(HOLDS, true);
                  this.soft(44);
                  break;
               }
            }
         }
      }
      ServerPlayer held = Holds.of(this);
      if (this.had && held != null && (this.age == 32 || this.age == 44)) {
         // before the open furnace
         this.sound(SoundEvents.FIRECHARGE_USE, 1.4F, 0.6F);
         if (this.burnt(held, 0.15F)) {
            Wounds.add(held, Wounds.Kind.BURN, this, 1);
         }
      }
      if (this.had ? held == null && this.age > 24 : this.age >= 50) {
         this.done(this.had ? 40 : 22);
      }
   }

   /** Toward a friend of theirs if there is one, else wherever there is still ground under the end of it. */
   private void cast(ServerPlayer player) {
      ServerPlayer friend = null;
      for (ServerPlayer other : this.hunters(24.0)) {
         if (other != player && (friend == null || other.distanceToSqr(this) < friend.distanceToSqr(this))) {
            friend = other;
         }
      }
      if (friend != null) {
         this.face(friend.getX(), friend.getZ(), 360.0F);
      }
      for (int k = 0; k < 12; k++) {
         Vec3 at = this.ahead(14.0);
         if (GateS1Place.piece(this.stage.x(at.x), this.stage.z(at.z)) == GateS1Place.piece(this.mx(), this.mz())) {
            break;
         }
         this.setYRot(this.getYRot() + 30.0F);
      }
      this.yBodyRot = this.getYRot();
      Holds.toss(this, player, 8.0, this.power(0.8F));
      this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 2.0F, 0.5F);
   }

   private void draw(ServerLevel level, ServerPlayer hunter) {
      int blow = this.age <= 24 ? 24 : this.age <= 50 ? 50 : 63;
      this.aim(hunter, blow);
      if (this.age == 6 || this.age == 12 || this.age == 18) {
         // three small nods, that tell its time
         this.sound(SoundEvents.CHAIN_STEP, 1.4F, 0.8F);
      }
      if (this.age < 63 && this.age % 4 == 1) {
         this.fan(level, 7.0, 70, PALE);
      }
      if (this.age >= blow - 6 && this.age < blow && blow <= 63) {
         Vec3 on = this.ahead(5.0);
         if (GateS1Place.piece(this.stage.x(on.x), this.stage.z(on.z)) != null) {
            this.lunge(0.36, this.getDeltaMovement().y);
         }
      }
      if (this.age == 24 || this.age == 50 || this.age == 63) {
         this.sound(SoundEvents.ANVIL_LAND, 2.0F, 0.8F);
         this.hit(7.0, 70, this.age == 63 ? 0.8F : 0.6F, this.age == 63 ? 7.0 : 2.5, null, 0.0);
      }
      if (this.act() == DRAW && this.age >= 93) {
         this.rest();
      }
   }

   private void breath(ServerLevel level, ServerPlayer hunter) {
      double reach = this.hammer().valve ? 11.0 : 16.0;
      if (this.age == 1) {
         this.sound(SoundEvents.BREEZE_INHALE, 3.0F, 0.6F);
      }
      this.aim(hunter, 26);
      if (this.age < 26 && this.age % 4 == 1) {
         this.fan(level, reach, 50, PALE);
         GateS1Thing.lane(level, this.position(), this.getYRot() - 25, reach, 0.01, PALE);
         GateS1Thing.lane(level, this.position(), this.getYRot() + 25, reach, 0.01, PALE);
      }
      if (this.age >= 26 && this.age < 56) {
         if (hunter != null) {
            this.face(hunter.getX(), hunter.getZ(), 0.84F);
         }
         if (this.age % 5 == 1) {
            this.sound(SoundEvents.FIRECHARGE_USE, 2.0F, 0.5F);
         }
         for (int i = 0; i < 9; i++) {
            double a = Math.toRadians(this.getYRot() + (this.random.nextDouble() - 0.5) * 46), d = reach / 24.0;
            level.sendParticles(ParticleTypes.FLAME, this.getX() - Math.sin(a) * 2.2, this.getY() + 3.4, this.getZ() + Math.cos(a) * 2.2, 0, -Math.sin(a) * d, -0.13, Math.cos(a) * d, 1.0);
         }
         if ((this.age - 26) % 10 == 0) {
            for (ServerPlayer player : this.hunters(reach + 3.0)) {
               if (flat(this.getX(), this.getZ(), player) <= reach + 0.3 && this.off(player) <= 25.0F && player.getY() - this.getY() < 6.0 && player.getY() - this.getY() > -2.0
                  && !(this.home(0) && GateS1Place.sheltered(this.mx(), this.mz(), this.stage.x(player.getX()), this.stage.z(player.getZ()))) && this.burnt(player, 0.35F)) {
                  Wounds.add(player, Wounds.Kind.BURN, this, 1);
               }
            }
         }
      }
      if (this.age == 56) {
         // empty
         this.soft(55);
         this.sound(SoundEvents.FIRE_EXTINGUISH, 2.0F, 0.5F);
      }
      if (this.age >= 111) {
         this.rest();
      }
   }

   private void call(ServerLevel level, ServerPlayer hunter) {
      GateS1Hammer hammer = this.hammer();
      if (this.age == 1) {
         if (hunter == null) {
            this.rest();
            return;
         }
         // one of a party, not always the nearest
         List<ServerPlayer> all = new ArrayList<>();
         for (ServerPlayer player : this.hunters(60.0)) {
            if (GateS1Place.ANVIL.holds(this.stage.x(player.getX()), this.stage.z(player.getZ()), -1)) {
               all.add(player);
            }
         }
         if (!all.isEmpty()) {
            hunter = all.get(this.random.nextInt(all.size()));
         }
         this.prey(hunter);
         hammer.follow(hunter);
      }
      if (this.age <= TAP3) {
         int tap = this.age <= TAP1 ? TAP1 : this.age <= TAP2 ? TAP2 : TAP3;
         if (hunter != null && this.age < tap - 12) {
            if (flat(this.getX(), this.getZ(), hunter) > 5.6) {
               this.go(this.stage.x(hunter.getX()), this.stage.z(hunter.getZ()), 1.5);
            } else {
               this.getMoveControl().setWantedPosition(this.getX(), this.getY(), this.getZ(), 0.0);
            }
            this.face(hunter.getX(), hunter.getZ(), 5.0F);
         }
         if (this.age == tap - 12) {
            this.getMoveControl().setWantedPosition(this.getX(), this.getY(), this.getZ(), 0.0);
            this.point = this.ahead(5.0);
         }
         if (this.point != null && this.age >= tap - 12 && this.age < tap && this.age % 3 == 0) {
            circle(level, this.point.x, this.getY() + 0.15, this.point.z, 1.6, PALE, 16);
         }
         if (this.age == tap && this.point != null) {
            this.tap(level, tap);
         }
         return;
      }
      int falls = TAP3 + (hammer.vice ? 54 : 40);
      if (this.age <= falls) {
         if (!this.walked) {
            this.walked = true;
            this.lies = this.away(hammer);
         }
         if (hammer.under(this.mx(), this.mz(), 3.0)) {
            this.go(this.lies.x, this.lies.z, 1.7);
         } else {
            this.face(this.stage.world(hammer.x(), 0, hammer.z()).x, this.stage.world(hammer.x(), 0, hammer.z()).z, 6.0F);
         }
         return;
      }
      if (this.age <= falls + 14) {
         return;
      }
      if (this.age == falls + 15) {
         this.soft(48);
      }
      Vec3 mid = this.stage.world(hammer.x(), 0, hammer.z());
      this.face(mid.x, mid.z, 9.0F);
      if (this.age == falls + 40) {
         hammer.lift();
      }
      if (this.age >= falls + 62) {
         this.rest();
      }
   }

   /** Out of the square by the shortest way that stays on the face, thirteen from its middle; counted from the place's middle. */
   private Vec3 away(GateS1Hammer hammer) {
      Vec3 best = null;
      double least = 1.0E9;
      for (int k = 0; k < 16; k++) {
         double a = k * Math.PI / 8, m = Math.max(Math.abs(Math.cos(a)), Math.abs(Math.sin(a))), x = hammer.x() + Math.cos(a) / m * 13.6, z = hammer.z() + Math.sin(a) / m * 13.6;
         if (Math.abs(x) <= 24 && z >= -44 && z <= -16) {
            double far = Math.hypot(x - this.mx(), z - this.mz());
            if (far < least) {
               least = far;
               best = new Vec3(x, 0, z);
            }
         }
      }
      return best == null ? new Vec3(hammer.x() > 0 ? -20 : 20, 0, -30) : best;
   }

   private void tap(ServerLevel level, int tap) {
      Vec3 at = this.point;
      GateS1Hammer hammer = this.hammer();
      // the same clear note, three times
      level.playSound(null, at.x, at.y, at.z, SoundEvents.ANVIL_LAND, net.minecraft.sounds.SoundSource.HOSTILE, 4.0F, 1.6F);
      Fx.shards(level, at.x, at.y + 0.3, at.z, 14, 0.3, 0.5, 0xFFF0C0);
      if (tap == TAP3) {
         hammer.hold();
      } else {
         hammer.tapped(tap == TAP1 ? 1 : 2);
      }
      for (ServerPlayer player : this.hunters(12.0)) {
         if (Math.hypot(player.getX() - at.x, player.getZ() - at.z) <= 1.9 && Math.abs(player.getY() - at.y) < 2.5) {
            if (Fight.hurt(player, this.damageSources().mobAttack(this), this.power(0.6F))) {
               Fight.throwBack(player, this.getX(), this.getZ(), 2.0, 0.25);
            }
            if (this.act() != CALL) {
               return;
            }
         }
      }
   }

   private void slag(ServerLevel level, ServerPlayer hunter) {
      if (hunter != null && this.age < 26) {
         this.face(hunter.getX(), hunter.getZ(), 5.0F);
      }
      if (this.age == 8) {
         this.sound(SoundEvents.LAVA_AMBIENT, 2.0F, 0.5F);
      }
      if (this.age == 26 && hunter != null) {
         List<Vec3> to = new ArrayList<>();
         List<ServerPlayer> all = new ArrayList<>(this.hunters(130.0));
         all.sort(Comparator.comparingDouble(p -> -p.distanceToSqr(this)));
         int lumps = all.size() < 3 ? 3 : Math.min(5, all.size());
         for (int i = 0; i < lumps && !all.isEmpty(); i++) {
            ServerPlayer one = all.get(i % all.size());
            Vec3 at = one.position();
            if (i >= all.size()) {
               double a = this.random.nextDouble() * Math.PI * 2;
               at = at.add(Math.cos(a) * 4.5, 0, Math.sin(a) * 4.5);
            }
            to.add(at);
         }
         Vec3 from = this.position().add(0, 9.0, 0);
         for (Vec3 at : to) {
            int ticks = (int)Math.ceil(Math.max(6.0, at.subtract(from).horizontalDistance() / 1.1));
            this.markExactly(at.x, at.y, at.z, 2.6, Math.max(18, ticks), 0.0F, PALE, null);
            Fight.hurl(this, from, at, Blocks.MAGMA_BLOCK.defaultBlockState(), 1.4F, this.power(0.8F), 2.6, Wounds.Kind.BURN);
         }
         this.sound(SoundEvents.FIRECHARGE_USE, 2.0F, 0.5F);
      }
      if (this.age >= 50) {
         this.rest();
      }
   }

   /** He takes hold of a chain, and the whole anvil leans that way. */
   private void heave(ServerLevel level, ServerPlayer hunter) {
      if (this.age == 1) {
         // so that whoever stands in the middle has the most to think of
         this.flag(EAST, hunter == null ? this.random.nextBoolean() : this.stage.x(hunter.getX()) > 0);
         this.sound(SoundEvents.ANVIL_LAND, 3.0F, 0.6F);
      }
      int d = this.flag(EAST) ? 1 : -1;
      this.face(this.getX() + d * 10, this.getZ(), 6.0F);
      if (this.age < HEAVES + SLIDES && this.age % 4 == 1) {
         double run = this.age % 20 * 0.45;
         for (double z = -47; z <= -13; z += 6.8) {
            for (double x = -28; x <= 20; x += 12) {
               for (int k = 0; k < 4; k++) {
                  Vec3 at = this.stage.world((x + run - k * 0.7) * d, 0, z + k * 0.6), b = this.stage.world((x + run - k * 0.7) * d, 0, z - k * 0.6);
                  GateS1Thing.dot(level, at.x, at.y + 0.2, at.z, PALE);
                  GateS1Thing.dot(level, b.x, b.y + 0.2, b.z, PALE);
               }
            }
         }
      }
      if (this.age == HEAVES) {
         this.sound(SoundEvents.CHAIN_FALL, 4.0F, 0.5F);
         this.sound(SoundEvents.WARDEN_HEARTBEAT, 4.0F, 0.5F);
         this.soft(SLIDES + 20);
      }
      if (this.age >= HEAVES + SLIDES + 18) {
         // and strikes where they have slid to
         this.begin(UPSET);
      }
   }

   private void stride(ServerLevel level) {
      if (this.to == null) {
         this.rest();
         return;
      }
      if (this.age < CROUCH) {
         this.face(this.to.x, this.to.z, 9.0F);
         this.from = this.position();
      }
      if (this.age == 1) {
         Vec3 at = this.to;
         double ring = this.landing;
         this.markExactly(at.x, at.y, at.z, ring, CROUCH + FLIGHT, 0.0F, PALE, () -> {
            GateS1Thing.slam(this, at.x, at.y, at.z, ring, this.power(1.4F), 7.0, Wounds.Kind.DENT);
            level.playSound(null, at.x, at.y, at.z, SoundEvents.MACE_SMASH_GROUND_HEAVY, net.minecraft.sounds.SoundSource.HOSTILE, 4.0F, 0.6F);
            level.sendParticles(ParticleTypes.EXPLOSION, at.x, at.y + 0.5, at.z, 6, 2, 0.2, 2, 0);
         });
      }
      if (this.age == CROUCH) {
         this.from = this.position();
         this.setNoGravity(true);
         this.sound(SoundEvents.RAVAGER_STEP, 3.0F, 0.5F);
      }
      if (this.age > CROUCH && this.age <= CROUCH + FLIGHT) {
         double t = (this.age - CROUCH) / (double)FLIGHT;
         Vec3 at = this.from.lerp(this.to, t);
         this.setDeltaMovement(Vec3.ZERO);
         this.setPos(at.x, at.y + 4 * 40 * t * (1 - t) * Math.min(1.0, this.from.distanceTo(this.to) / 40.0 + 0.2), at.z);
         this.fallDistance = 0.0F;
         this.hasImpulse = true;
      }
      if (this.age == CROUCH + FLIGHT) {
         this.setPos(this.to.x, this.to.y, this.to.z);
         this.setNoGravity(false);
         this.landed(level);
      }
      if (this.act() == STRIDE && this.age >= CROUCH + FLIGHT + 20) {
         this.rest();
      }
   }

   private void landed(ServerLevel level) {
      long now = level.getGameTime();
      if (!this.home(-2) || now > this.arrived) {
         this.arrived = this.home(-2) ? now + 160 : now;
      }
      if (this.errand == 2) {
         this.begin(PULL);
      } else if (this.errand == 4) {
         this.errand = 5;
         this.flag(NAIL, false);
         if (this.gate().gate instanceof GateS1 place) {
            place.nailSet(this.gate());
         }
      } else if (this.isInWater() || GateS1Place.piece(this.mx(), this.mz()) == GateS1Place.TROUGH && this.wetAround(level)) {
         this.wetUntil = now + 600;
         this.rootedUntil = now + 120;
         this.softUntil = 0;
         this.sound(SoundEvents.LAVA_EXTINGUISH, 4.0F, 0.6F);
         level.sendParticles(ParticleTypes.CLOUD, this.getX(), this.getY() + 2, this.getZ(), 90, 2.5, 2, 2.5, 0.1);
         this.begin(QUENCHED);
      }
   }

   private boolean wetAround(ServerLevel level) {
      for (int down = 0; down <= 3; down++) {
         if (!level.getFluidState(this.blockPosition().below(down)).isEmpty()) {
            return true;
         }
      }
      return false;
   }

   @Override
   protected void parried(ServerPlayer player) {
      switch (this.act()) {
         case FULLER -> this.rebound(45);
         case FINGERS -> this.rebound(40);
         case DRAW -> {
            if (this.age >= 60) {
               this.rebound(50);
            }
         }
         case CALL -> {
            if (this.age == TAP3) {
               // the hammer has jumped out of his hand, under the great one
               this.act(FETCH);
               this.getMoveControl().setWantedPosition(this.getX(), this.getY(), this.getZ(), 0.0);
               this.sound(SoundEvents.SHIELD_BREAK, 2.0F, 0.8F);
            }
         }
         default -> {
         }
      }
   }

   // ---------------------------------------------------------------- his end

   @Override
   public void die(DamageSource source) {
      super.die(source);
      if (this.level() instanceof ServerLevel && this.stage != null && this.dead && this.stage.memory.get("x") == null) {
         this.letGo();
         this.clearFloor();
         this.hammer().still();
         this.setNoGravity(true);
         this.from = this.position();
         double x = Math.clamp(this.mx(), -22.0, 22.0), z = Math.clamp(this.mz(), -41.0, -27.0);
         // off the line of the chest, so that it can be reached
         x = Math.abs(x) < 4.0 ? x < 0 ? -4.0 : 4.0 : x;
         this.to = this.stage.world(x, 0, z);
         this.stage.memory.put("x", (int)Math.round(x * 100));
         this.stage.memory.put("z", (int)Math.round(z * 100));
         this.stage.memory.put("dents", (this.flag(DENTS) ? 1 : 0) + (this.flag(DENTS + 1) ? 1 : 0) + (this.flag(DENTS + 2) ? 1 : 0));
         this.sound(SoundEvents.ANVIL_LAND, 3.0F, 0.5F);
      }
   }

   @Override
   protected void tickDeath() {
      super.tickDeath();
      if (!this.level().isClientSide && this.to != null && this.from != null && !this.isRemoved()) {
         double t = Mth.clamp(this.deathTime / 40.0, 0.0, 1.0);
         t = t * t * (3 - 2 * t);
         Vec3 at = this.from.lerp(this.to, t);
         this.setDeltaMovement(Vec3.ZERO);
         this.setPos(at.x, at.y, at.z);
         this.hasImpulse = true;
         // toward the door, as the ending will show him
         this.setYRot(Mth.approachDegrees(this.getYRot(), 0.0F, 6.0F));
         this.yBodyRot = this.yHeadRot = this.getYRot();
      }
   }

   // ---------------------------------------------------------------- the slide, in the hunter's own game

   private static GateS1Brazhal seen;

   /** While he heaves, whoever stands on the face slides; reckoned by each hunter's own game, so that a run against it wins. */
   static void slide(PlayerTickEvent.Pre event) {
      Player player = event.getEntity();
      if (!player.level().isClientSide || !player.isLocalPlayer()) {
         return;
      }
      if (seen != null && (seen.isRemoved() || seen.level() != player.level())) {
         seen = null;
      }
      if (seen == null && player.tickCount % 40 == 0) {
         for (GateS1Brazhal one : player.level().getEntitiesOfClass(GateS1Brazhal.class, player.getBoundingBox().inflate(70.0))) {
            seen = one;
         }
      }
      if (seen == null || seen.act() != HEAVE || !player.onGround() || player.isSpectator() || player.isPassenger() || Math.abs(player.getY() - seen.getY()) > 1.2 || player.distanceToSqr(seen) > 70 * 70) {
         return;
      }
      float t = seen.acting(1.0F) - HEAVES;
      if (t >= 0 && t < SLIDES) {
         // nine blocks in all, softly begun and ended
         double v = 9.0 / SLIDES * 1.27 * Math.min(1.0, Math.min(t + 1, SLIDES - t) / 10.0);
         Floor03Belts.shift(player, new Vec3(seen.flag(EAST) ? v : -v, 0, 0));
      }
   }
}
