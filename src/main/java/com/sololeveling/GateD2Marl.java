package com.sololeveling;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Marl, the Lockkeeper (docs/gates/d2-chained-falls.md, section 5): told to hold the river for a little while. What it throws catches, and what holds the river can be caught. */
public final class GateD2Marl extends GateLord {
   public static final int CRANK = FIRST, ANCHOR = FIRST + 1, SLUICE = FIRST + 2, HAUL = FIRST + 3, WHIRL = FIRST + 4, BOUND = FIRST + 5, CLIMBS = FIRST + 6, BREAKS = FIRST + 7, DAZED = FIRST + 8;
   /** While bound: the river came down for it, so it lasts longer. */
   public static final int DRENCHED = 0;
   private static final int LENGTH = 4, BITS = 6;
   /** Ticks. */
   public static final int WAKES = 54, LEAPS = 18, DOWN = 34, STRIKES = 20, CRANK_ENDS = 46, THROWS = 24, OUT = 7, STUCK = 10, BACK = 12, ANCHOR_ENDS = 66, OPENS = 22, SHUTS = 66, SLUICE_ENDS = 86, YANKS = 20, HAUL_ENDS = 54, SPINS = 20, TURNS = 36, WHIRL_ENDS = 80,
      STRAINS = 20, BOUND_WET = 140, BOUND_DRY = 100, UP = 14, FLIES = 24, LANDS = 40, CLIMBS_ENDS = 58, PARTS = 34, BREAKS_ENDS = 56, DAZED_ENDS = 46;
   public static final double KEY = 5.2, ARC = 130.0, LONG = 17.0, WIDE = 1.3, JET = 12.0, NARROW = 9.0, DROP = 1.9, NEAR = 2.6, ROUND = 8.8, SWUNG = 8.0, LANDING = 3.2;
   private Vec3 from, to, along = Vec3.ZERO;
   private final Set<Integer> met = new HashSet<>();
   private int last = -1, since, away, post = -1, wants = -1;
   private double tip;
   private boolean twice;

   public GateD2Marl(EntityType<? extends GateD2Marl> type, Level level) {
      super(type, level, BossEvent.BossBarColor.BLUE);
   }

   @Override
   public String shape() {
      return "marl";
   }

   @Override
   protected int waking() {
      return WAKES;
   }

   @Override
   protected int turns() {
      return 60;
   }

   @Override
   protected double throwing() {
      return 5.5;
   }

   // ---------------------------------------------------------------- what the art asks

   /** How far this throw goes, in blocks: told in the flags. */
   public double length() {
      int n = 0;
      for (int i = 0; i < BITS; i++) {
         n |= this.flag(LENGTH + i) ? 1 << i : 0;
      }
      return n / 2.0;
   }

   private void length(double blocks) {
      int n = Math.clamp((int)Math.round(blocks * 2.0), 2, 63);
      for (int i = 0; i < BITS; i++) {
         this.flag(LENGTH + i, (n & 1 << i) != 0);
      }
   }

   /** How far the anchor is out, so many ticks into a throw that goes {@code length}. */
   public static double out(double t, double length) {
      if (t < THROWS) {
         return 0.0;
      }
      if (t < THROWS + OUT) {
         return length * (t - THROWS) / OUT;
      }
      double back = (t - THROWS - OUT - STUCK) / BACK;
      return length * (1.0 - Math.clamp(back * back, 0.0, 1.0));
   }

   /** Degrees the whirling anchor has turned, from straight ahead. */
   public static double turned(double t) {
      return Math.clamp((t - SPINS) / TURNS, 0.0, 1.0) * 720.0;
   }

   // ---------------------------------------------------------------- phases and tiers

   private GateStage gate() {
      return this.stage instanceof GateStage gate ? gate : null;
   }

   private GateD2Fight fights() {
      GateStage gate = this.gate();
      return gate == null ? null : GateD2Fight.of(gate);
   }

   private int tier() {
      return this.stage == null ? 0 : GateD2Falls.tierOf(this.stage.y(this.getY()));
   }

   /** Health it does not fall below while a chain that it can break still holds. */
   private float holds() {
      GateD2Fight fight = this.fights();
      return fight == null || fight.tier > 1 ? 0.0F : this.getMaxHealth() * (fight.tier == 0 ? 0.67F : 0.34F);
   }

   @Override
   protected float floorHealth() {
      return Math.max(this.holds(), super.floorHealth());
   }

   @Override
   protected void spent(ServerLevel level) {
      float holds = this.holds();
      if (holds > 0.0F && this.getHealth() <= holds + 0.02F) {
         this.act(BREAKS);
      } else {
         super.spent(level);
      }
   }

   @Override
   protected boolean canReel() {
      int act = this.act();
      return super.canReel() && act != BOUND && act != CLIMBS && act != BREAKS;
   }

   @Override
   protected boolean kicks() {
      int act = this.act();
      return act != BOUND && act != DAZED && act != CLIMBS && act != BREAKS && act != WHIRL && super.kicks();
   }

   @Override
   public boolean hurt(DamageSource source, float amount) {
      if (!this.level().isClientSide && (this.act() == BOUND || this.act() == DAZED)) {
         amount *= 1.25F;
      }
      return super.hurt(source, amount);
   }

   @Override
   protected void parried(ServerPlayer player) {
      if (this.act() == CRANK) {
         this.sound(SoundEvents.ANVIL_LAND, 1.2F, 0.9F);
         this.act(DAZED);
      }
   }

   @Override
   protected void woken(ServerLevel level) {
      this.sound(SoundEvents.CHAIN_PLACE, 2.0F, 0.5F);
   }

   @Override
   protected void always(ServerLevel level) {
      super.always(level);
      int act = this.act();
      if (this.isNoGravity() && act != CLIMBS) {
         this.setNoGravity(false);
         this.noPhysics = false;
      }
      if (act == WAKE) {
         if (this.age == LEAPS) {
            this.sound(SoundEvents.CHAIN_FALL, 2.4F, 0.6F);
         }
         if (this.age == DOWN) {
            this.shock(level, 6.0);
            this.sound(SoundEvents.IRON_GOLEM_HURT, 2.0F, 0.4F);
         }
      }
      if (act == REST && this.tickCount % 14 == 0 && this.getDeltaMovement().horizontalDistanceSqr() > 0.001) {
         this.sound(SoundEvents.IRON_GOLEM_STEP, 1.2F, 0.5F);
      }
      if (this.tickCount % 40 == 0 && act == REST) {
         this.sound(SoundEvents.CHAIN_STEP, 0.8F, 0.5F);
      }
   }

   /** From the winch down to the bed. */
   private void jumps() {
      if (this.gate() == null || this.age < LEAPS || this.age > DOWN || this.tier() == 0 && this.age == LEAPS) {
         return;
      }
      double f = (this.age - LEAPS) / (double)(DOWN - LEAPS);
      Vec3 on = this.stage.world(GateD2.STANDS[0], GateD2.STANDS[1], GateD2.STANDS[2]), to = this.stage.world(GateD2.COMES[0], GateD2.COMES[1], GateD2.COMES[2]);
      this.setDeltaMovement(Vec3.ZERO);
      this.fallDistance = 0.0F;
      this.setPos(Mth.lerp(f, on.x, to.x), Mth.lerp(f, on.y, to.y) + 14.0 * f * (1.0 - f), Mth.lerp(f, on.z, to.z));
      if (this.age == DOWN) {
         this.gate().move(this, GateD2.COMES[0], GateD2.COMES[1], GateD2.COMES[2]);
      }
   }

   /** Its chain reaches far beyond its body. */
   @Override
   public net.minecraft.world.phys.AABB getBoundingBoxForCulling() {
      return super.getBoundingBoxForCulling().inflate(LONG, 14.0, LONG);
   }

   /** It comes down hard, and hurts nobody by it. */
   private void shock(ServerLevel level, double wide) {
      this.sound(SoundEvents.MACE_SMASH_GROUND_HEAVY, 2.0F, 0.6F);
      this.sound(SoundEvents.CHAIN_FALL, 2.4F, 0.5F);
      level.sendParticles(ParticleTypes.CLOUD, this.getX(), this.getY() + 0.2, this.getZ(), 50, 1.6, 0.1, 1.6, 0.08);
      for (ServerPlayer one : this.hunters(wide)) {
         Fight.throwBack(one, this.getX(), this.getZ(), 5.0, 0.4);
      }
   }

   // ---------------------------------------------------------------- choosing

   @Override
   protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
      GateD2Fight fight = this.fights();
      int here = this.tier();
      if (fight != null) {
         int there = Math.max(fight.tier, GateD2Falls.tierOf(this.stage.y(hunter.getY())));
         this.away = there != here ? this.away + 1 : 0;
         if (here < fight.tier || this.away > 50) {
            this.away = 0;
            this.wants = there;
            this.act(CLIMBS);
            return;
         }
      }
      this.stalk(hunter, 3.6, 1.0);
      if (this.gap > 0 || Math.abs(hunter.getY() - this.getY()) > 3.0) {
         return;
      }
      int tier = fight == null ? 2 : fight.tier;
      boolean hauls = tier > 0 || this.phase() > 1;
      int[] can = distance < 5.4 ? tier > 1 ? new int[]{CRANK, CRANK, WHIRL, SLUICE, HAUL} : hauls ? new int[]{CRANK, CRANK, SLUICE, HAUL} : new int[]{CRANK, CRANK, SLUICE}
         : distance < 11.0 ? hauls ? new int[]{ANCHOR, ANCHOR, SLUICE, HAUL} : new int[]{ANCHOR, ANCHOR, SLUICE} : hauls ? new int[]{ANCHOR, ANCHOR, HAUL} : new int[]{ANCHOR};
      int next = can[this.random.nextInt(can.length)];
      // never three times without a throw: the throw is what can be used against it
      if (this.since >= 2 && distance > 3.0) {
         next = ANCHOR;
      } else if (next == this.last && next != CRANK) {
         next = can[this.random.nextInt(can.length)];
      }
      this.since = next == ANCHOR ? 0 : this.since + 1;
      this.last = next;
      this.twice = next == ANCHOR && tier > 1 && this.random.nextBoolean();
      this.act(next);
   }

   // ---------------------------------------------------------------- striking

   @Override
   protected void strike(ServerLevel level, int act) {
      ServerPlayer hunter = this.nearest();
      switch (act) {
         case CRANK -> this.crank(hunter);
         case ANCHOR -> this.anchor(level, hunter);
         case SLUICE -> this.sluice(level, hunter);
         case HAUL -> this.haul();
         case WHIRL -> this.whirl(level);
         case BOUND -> this.bound(level);
         case CLIMBS -> this.climbs(level, hunter);
         case BREAKS -> this.breaks(level);
         default -> {
            if (this.age % 16 == 4) {
               this.sound(SoundEvents.IRON_GOLEM_DAMAGE, 1.0F, 0.6F);
            }
            if (this.age >= DAZED_ENDS) {
               this.done(14);
            }
         }
      }
   }

   private void crank(ServerPlayer hunter) {
      if (this.age == 1) {
         this.sound(SoundEvents.GRINDSTONE_USE, 1.4F, 0.6F);
      }
      if (this.age < STRIKES - 6 && hunter != null) {
         this.face(hunter.getX(), hunter.getZ(), 10.0F);
      }
      if (this.age == STRIKES) {
         this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 2.0F, 0.4F);
         this.sound(SoundEvents.ANVIL_LAND, 0.8F, 0.5F);
         this.swing(KEY, (float)ARC, 1.2F);
         if (this.act() != CRANK) {
            return;
         }
      }
      if (this.age >= CRANK_ENDS) {
         this.done(16);
      }
   }

   /** How far one can throw from here in this direction, and what it meets there: {@link #post}. */
   private double reaches(double dx, double dz) {
      GateD2Fight fight = this.fights();
      this.post = -1;
      if (fight == null) {
         return LONG;
      }
      GateStage gate = this.gate();
      double x = this.stage.x(this.getX()), y = this.stage.y(this.getY()), z = this.stage.z(this.getZ()), foot = GateD2Falls.TIER[this.tier()];
      for (double d = 1.0; d < LONG; d += 0.5) {
         double px = x + dx * d, pz = z + dz * d;
         int one = d < 2.0 ? -1 : fight.post(gate, px, y, pz, WIDE + 0.35);
         if (one >= 0) {
            this.post = one;
            double[] at = GateD2Falls.POSTS[gate.arrangement][one / 2][one % 2];
            return Math.max(2.0, Math.hypot(at[0] - x, at[1] - z));
         }
         if (Math.abs(px) > GateD2Falls.wide(pz) - 1.0 || pz > 38.0 || pz < GateD2Falls.CLIFF + 1 || GateD2Falls.ground(gate.arrangement, px, pz) > foot + 1.6) {
            return Math.max(2.0, d - 0.5);
         }
      }
      return LONG;
   }

   private void anchor(ServerLevel level, ServerPlayer hunter) {
      if (this.age == 1) {
         this.met.clear();
         this.tip = 0.0;
         this.along = Vec3.ZERO;
         this.length(LONG);
         this.sound(SoundEvents.CHAIN_PLACE, 2.0F, 0.6F);
      }
      if (this.age < THROWS) {
         if (this.age % 4 == 0) {
            // the drum rattles, faster and faster
            this.sound(SoundEvents.CHAIN_STEP, 1.8F, 0.6F + this.age * 0.03F);
         }
         if (this.age < THROWS - 7 && hunter != null) {
            this.face(hunter.getX(), hunter.getZ(), 11.0F);
         }
         if (this.age == THROWS - 7 || this.age == 2) {
            Vec3 on = this.ahead(1.0).subtract(this.position());
            this.length(this.reaches(on.x, on.z));
         }
         return;
      }
      if (this.along == Vec3.ZERO) {
         this.along = this.ahead(1.0).subtract(this.position());
         this.length(this.reaches(this.along.x, this.along.z));
         this.sound(SoundEvents.TRIDENT_THROW.value(), 2.0F, 0.5F);
         this.sound(SoundEvents.CHAIN_FALL, 2.4F, 0.9F);
      }
      double was = this.tip;
      this.tip = out(this.age, this.length());
      if (this.age <= THROWS + OUT) {
         this.along(was, this.tip, 1.1F, false);
      }
      if (this.act() != ANCHOR) {
         return;
      }
      Vec3 at = this.position().add(this.along.scale(this.tip));
      if (this.age == THROWS + OUT) {
         level.playSound(null, at.x, at.y, at.z, SoundEvents.ANVIL_LAND, net.minecraft.sounds.SoundSource.HOSTILE, 1.6F, 0.6F);
         level.sendParticles(ParticleTypes.CLOUD, at.x, at.y + 0.2, at.z, 16, 0.5, 0.1, 0.5, 0.05);
         if (this.post >= 0) {
            this.act(BOUND);
            return;
         }
      }
      if (this.age == THROWS + OUT + STUCK) {
         this.met.clear();
         this.sound(SoundEvents.GRINDSTONE_USE, 1.4F, 0.8F);
      }
      if (this.age > THROWS + OUT + STUCK && this.age <= THROWS + OUT + STUCK + BACK) {
         this.along(this.tip, was, 0.5F, true);
      }
      if (this.age >= ANCHOR_ENDS) {
         if (this.twice) {
            this.twice = false;
            this.act(ANCHOR);
         } else {
            this.done(14);
         }
      }
   }

   /** Whoever stands between these two places of the lane. */
   private void along(double from, double to, float share, boolean pulls) {
      for (ServerPlayer one : this.hunters(LONG + 4.0)) {
         double x = one.getX() - this.getX(), z = one.getZ() - this.getZ(), far = x * this.along.x + z * this.along.z, by = Math.abs(x * this.along.z - z * this.along.x);
         if (far > Math.max(0.4, from - 0.9) && far < to + 0.9 && by < WIDE + 0.3 && Math.abs(one.getY() - this.getY()) < 2.4 && this.met.add(one.getId())) {
            if (Fight.hurt(one, this.damageSources().mobAttack(this), this.power(share))) {
               if (pulls) {
                  Fight.throwBack(one, one.getX() + this.along.x, one.getZ() + this.along.z, Math.clamp(far - 3.0, 0.5, 5.0), 0.3);
               } else {
                  Wounds.add(one, Wounds.Kind.DENT, this, 1);
                  Fight.throwBack(one, this.getX(), this.getZ(), 5.0, 0.4);
               }
            }
            if (this.act() != ANCHOR) {
               return;
            }
         }
      }
   }

   private void bound(ServerLevel level) {
      GateD2Fight fight = this.fights();
      if (this.age == 1) {
         this.flag(DRENCHED, false);
         this.sound(SoundEvents.CHAIN_HIT, 2.4F, 0.4F);
      }
      if (this.age < STRAINS && this.age % 5 == 0) {
         this.sound(SoundEvents.CHAIN_PLACE, 2.0F, 0.4F + this.age * 0.02F);
         if (this.post >= 0 && this.gate() != null) {
            double[] at = GateD2Falls.POSTS[this.gate().arrangement][this.post / 2][this.post % 2];
            Vec3 w = this.stage.world(at[0], GateD2Falls.TIER[this.post / 2] + 1.0, at[1]);
            GateD2Fight.rust(level, w.x, w.y, w.z, 10, 0.3);
         }
      }
      if (this.age == STRAINS && this.post >= 0 && fight != null) {
         boolean broke = fight.pull(this.gate(), this.post);
         this.flag(DRENCHED, broke);
         this.sound(SoundEvents.IRON_GOLEM_DAMAGE, 2.4F, 0.4F);
      }
      if (this.age == STRAINS + GateD2Falls.LANDS && this.flag(DRENCHED)) {
         GateD2Fight.splash(level, this.getX(), this.getY() + 2.0, this.getZ(), 200, 1.6, 0.5);
         this.sound(SoundEvents.GENERIC_SPLASH, 2.4F, 0.5F);
      }
      if (this.age > STRAINS && this.age % 22 == 0) {
         this.sound(SoundEvents.CHAIN_STEP, 1.6F, 0.5F);
      }
      if (this.age >= (this.flag(DRENCHED) ? BOUND_WET : BOUND_DRY)) {
         this.post = -1;
         this.flag(DRENCHED, false);
         this.done(4);
      }
   }

   private void sluice(ServerLevel level, ServerPlayer hunter) {
      if (this.age == 1) {
         this.sound(SoundEvents.IRON_DOOR_OPEN, 1.8F, 0.4F);
         this.sound(SoundEvents.CHAIN_PLACE, 1.6F, 0.8F);
      }
      if (hunter != null && this.age < SHUTS) {
         this.face(hunter.getX(), hunter.getZ(), this.age < OPENS - 5 ? 10.0F : 1.7F);
      }
      if (this.age >= OPENS && this.age < SHUTS) {
         if (this.age % 6 == 0) {
            this.sound(SoundEvents.PLAYER_SPLASH_HIGH_SPEED, 1.4F, 0.6F);
         }
         Vec3 on = this.ahead(1.0).subtract(this.position());
         double full = Math.min(JET, (this.age - OPENS + 1) * 2.0);
         for (int i = 0; i < 6; i++) {
            double d = 1.5 + this.random.nextDouble() * (full - 1.5);
            level.sendParticles(ParticleTypes.SPLASH, this.getX() + on.x * d, this.getY() + 0.3, this.getZ() + on.z * d, 3, 0.25 + d * 0.05, 0.1, 0.25 + d * 0.05, 0.1);
         }
         for (ServerPlayer one : this.hunters(full + 2.0)) {
            double d = flat(this.getX(), this.getZ(), one);
            double off = Math.toDegrees(Math.atan2(0.6, Math.max(0.6, d)));
            if (d > full + 0.3 || this.off(one) > NARROW + off || Math.abs(one.getY() - this.getY()) > 3.0) {
               continue;
            }
            GateD2Fight.drift(one, on.x * 0.2, on.z * 0.2);
            if (this.age % 8 == 0) {
               this.burnt(one, 0.22F);
            }
         }
      }
      if (this.age == SHUTS) {
         this.sound(SoundEvents.IRON_DOOR_CLOSE, 1.8F, 0.4F);
      }
      if (this.age >= SLUICE_ENDS) {
         this.done(14);
      }
   }

   /** A ring of light on the ground for so many ticks. */
   private void ring(double x, double y, double z, double wide, int ticks) {
      this.stage.prop("ring", x, y, z, 0, (int)Math.round(wide * 10) + ticks * 1000).passing(ticks);
   }

   private void haul() {
      if (this.age == 1) {
         this.sound(SoundEvents.CHAIN_PLACE, 2.0F, 0.5F);
         this.sound(SoundEvents.IRON_GOLEM_STEP, 1.6F, 0.4F);
      }
      if (this.age == 6 && this.stage != null) {
         List<ServerPlayer> hunters = this.hunters(40.0);
         int all = Math.max(5, hunters.size() + 3);
         GateStage gate = this.gate();
         for (int i = 0; i < all; i++) {
            double x = this.stage.x(this.getX()), z = this.stage.z(this.getZ()), a = this.random.nextDouble() * Math.PI * 2, r = 4.0 + 6.0 * this.random.nextDouble();
            if (!hunters.isEmpty()) {
               ServerPlayer one = hunters.get(i % hunters.size());
               x = this.stage.x(one.getX());
               z = this.stage.z(one.getZ());
               r = i < hunters.size() ? 0.0 : 3.6 + 2.6 * this.random.nextDouble();
            }
            x += Math.sin(a) * r;
            z += Math.cos(a) * r;
            if (Math.abs(x) > GateD2Falls.wide(z) - 1.0 || z < GateD2Falls.BACK - 4 || z > 38) {
               continue;
            }
            this.drops(x, GateD2Falls.ground(gate == null ? 0 : gate.arrangement, Math.round(x), Math.round(z)), z, 26 + i * 4);
         }
      }
      if (this.age == YANKS) {
         this.sound(SoundEvents.CHAIN_BREAK, 2.4F, 0.4F);
         this.sound(SoundEvents.PLAYER_SPLASH_HIGH_SPEED, 1.6F, 0.4F);
      }
      if (this.age >= HAUL_ENDS) {
         this.done(14);
      }
   }

   private void drops(double x, double y, double z, int ticks) {
      this.ring(x, y, z, DROP, ticks);
      this.stage.prop("drop", x, y, z, this.random.nextInt(360), ticks).passing(ticks + 6);
      this.stage.after(ticks, () -> {
         if (this.isRemoved() || !(this.level() instanceof ServerLevel level) || this.stage instanceof GateStage gate && gate.won) {
            return;
         }
         Vec3 at = this.stage.world(x, y, z);
         level.playSound(null, at.x, at.y, at.z, SoundEvents.GENERIC_SPLASH, net.minecraft.sounds.SoundSource.HOSTILE, 1.6F, 0.6F);
         GateD2Fight.splash(level, at.x, at.y, at.z, 70, 0.9, 0.35);
         for (ServerPlayer one : this.hunters(60.0)) {
            if (flat(at.x, at.z, one) <= DROP + 0.3 && Math.abs(one.getY() - at.y) < 2.6 && this.burnt(one, 0.8F)) {
               Fight.throwBack(one, at.x, at.z, 2.5, 0.3);
            }
         }
      });
   }

   private void whirl(ServerLevel level) {
      if (this.age == 1) {
         this.met.clear();
         this.sound(SoundEvents.CHAIN_PLACE, 2.0F, 0.7F);
      }
      if (this.age < SPINS) {
         if (this.age % 4 == 0) {
            this.sound(SoundEvents.CHAIN_STEP, 1.8F, 0.8F + this.age * 0.03F);
         }
         return;
      }
      double a = turned(this.age), b = turned(this.age + 1.0);
      if (this.age < SPINS + TURNS) {
         if (this.age == SPINS + TURNS / 2) {
            this.met.clear();
         }
         if (this.age % 6 == 0) {
            this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.8F, 0.4F);
         }
         for (ServerPlayer one : this.hunters(ROUND + 3.0)) {
            double d = flat(this.getX(), this.getZ(), one);
            if (d < NEAR || d > ROUND + 0.3 || one.getY() > this.getY() + 0.9 || one.getY() < this.getY() - 2.0 || !this.passes(one.getX() - this.getX(), one.getZ() - this.getZ(), a, b, 9.0) || !this.met.add(one.getId())) {
               continue;
            }
            if (this.burnt(one, 0.9F)) {
               Fight.throwBack(one, this.getX(), this.getZ(), 4.5, 0.4);
            }
         }
         GateD2Fight fight = this.fights();
         if (fight != null) {
            GateStage gate = this.gate();
            int t = this.tier();
            for (int i = 0; i < 2; i++) {
               double[] at = GateD2Falls.POSTS[gate.arrangement][t][i];
               double x = at[0] - this.stage.x(this.getX()), z = at[1] - this.stage.z(this.getZ()), d = Math.hypot(x, z);
               if (d > NEAR && d < SWUNG && fight.post(gate, at[0], GateD2Falls.TIER[t], at[1], 0.5) >= 0 && this.passes(x, z, a, b, 0.0)) {
                  // round the bollard, and that is the end of it
                  this.setYRot((float)Math.toDegrees(Math.atan2(-x, z)));
                  this.yBodyRot = this.getYRot();
                  this.setYHeadRot(this.getYRot());
                  this.post = t * 2 + i;
                  this.length(d);
                  this.act(BOUND);
                  return;
               }
            }
         }
      }
      if (this.age == SPINS + TURNS + 4) {
         this.sound(SoundEvents.CHAIN_FALL, 2.0F, 0.6F);
      }
      if (this.age >= WHIRL_ENDS) {
         this.done(14);
      }
   }

   /** Whether the chain goes over this place while it turns from one angle to the other. */
   private boolean passes(double x, double z, double from, double to, double more) {
      double at = Math.toDegrees(Math.atan2(-x, z)) - this.getYRot(), d = Mth.positiveModulo(at - from + more, 360.0);
      return d <= to - from + more * 2.0;
   }

   // ---------------------------------------------------------------- up and down

   private void climbs(ServerLevel level, ServerPlayer hunter) {
      if (this.age == 1) {
         GateD2Fight fight = this.fights();
         int t = Math.clamp(Math.max(this.wants < 0 ? this.tier() : this.wants, fight == null ? 0 : fight.tier), 0, 2);
         this.wants = -1;
         this.from = this.to = null;
         if (this.stage != null) {
            GateStage gate = this.gate();
            int arr = gate == null ? 0 : gate.arrangement;
            double[] at = GateD2Fight.spot(arr, t, this.stage.x(hunter == null ? this.getX() : hunter.getX()), this.stage.z(hunter == null ? this.getZ() : hunter.getZ()));
            this.to = this.stage.world(at[0], GateD2Falls.TIER[t], at[1]);
            this.ring(at[0], GateD2Falls.TIER[t], at[1], LANDING, LANDS - 1);
         }
         this.sound(SoundEvents.CHAIN_PLACE, 2.0F, 0.6F);
      }
      if (this.to == null) {
         this.done(10);
         return;
      }
      if (this.age < UP) {
         this.face(this.to.x, this.to.z, 24.0F);
         return;
      }
      if (this.age == UP) {
         this.from = this.position();
         this.sound(SoundEvents.TRIDENT_THROW.value(), 2.0F, 0.5F);
      }
      if (this.age == LANDS - FLIES + 6) {
         this.sound(SoundEvents.GRINDSTONE_USE, 2.0F, 1.2F);
      }
      int t = this.age - (LANDS - FLIES);
      if (this.from == null) {
         this.from = this.position();
      }
      if (t > 0 && t <= FLIES) {
         double f = t / (double)FLIES;
         this.setNoGravity(true);
         this.noPhysics = true;
         this.setDeltaMovement(Vec3.ZERO);
         this.fallDistance = 0.0F;
         this.setPos(Mth.lerp(f, this.from.x, this.to.x), Mth.lerp(f, this.from.y, this.to.y) + 22.0 * f * (1.0 - f), Mth.lerp(f, this.from.z, this.to.z));
      }
      if (this.age == LANDS) {
         this.setNoGravity(false);
         this.noPhysics = false;
         if (this.stage instanceof GateStage gate) {
            // whatever falls out of the place comes back to here from now on
            gate.move(this, gate.x(this.to.x), gate.y(this.to.y), gate.z(this.to.z));
         }
         this.sound(SoundEvents.MACE_SMASH_GROUND_HEAVY, 2.0F, 0.6F);
         this.sound(SoundEvents.CHAIN_FALL, 2.4F, 0.5F);
         level.sendParticles(ParticleTypes.CLOUD, this.getX(), this.getY() + 0.2, this.getZ(), 50, 1.6, 0.1, 1.6, 0.08);
         Fx.ring(level, this.getX(), this.getY() + 0.2, this.getZ(), GateD2Falls.WARNS);
         for (ServerPlayer one : this.hunters(LANDING + 5.0)) {
            if (flat(this.getX(), this.getZ(), one) <= LANDING + 0.3 && Math.abs(one.getY() - this.getY()) < 2.2 && this.burnt(one, 1.0F)) {
               Fight.throwBack(one, this.getX(), this.getZ(), 5.0, 0.4);
            }
         }
      }
      if (this.age >= CLIMBS_ENDS) {
         this.done(12);
      }
   }

   private void breaks(ServerLevel level) {
      GateD2Fight fight = this.fights();
      if (this.age == 1) {
         this.sound(SoundEvents.IRON_GOLEM_HURT, 2.4F, 0.3F);
      }
      if (this.age < PARTS && this.age % 7 == 0) {
         this.sound(SoundEvents.CHAIN_PLACE, 2.4F, 0.4F + this.age * 0.012F);
      }
      if (this.age == PARTS) {
         if (fight != null && fight.tier < 2 && !fight.ready(this.gate())) {
            // the last water is still coming up: it goes on pulling
            this.age = PARTS - 8;
            return;
         }
         if (fight != null) {
            fight.snap(this.gate());
         }
         this.shock(level, 7.0);
      }
      if (this.age >= BREAKS_ENDS) {
         this.done(4);
      }
   }

   @Override
   protected void turning(ServerLevel level, int phase) {
      if (this.age == 2) {
         this.sound(SoundEvents.IRON_GOLEM_HURT, 2.4F, 0.3F);
      }
      if (this.age == 24) {
         this.shock(level, 8.0);
         GateD2Fight.splash(level, this.getX(), this.getY() + 3.0, this.getZ(), 200, 1.4, 0.6);
         this.sound(SoundEvents.PLAYER_SPLASH_HIGH_SPEED, 2.4F, 0.4F);
      }
   }
}
