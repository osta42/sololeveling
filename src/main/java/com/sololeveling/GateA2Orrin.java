package com.sololeveling;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;

/**
 * Orrin, the Last Gardener: he keeps one tree in flower and cuts away the rest, at last the ground hunters stand on. His
 * blows throw four blocks, not seven, for the lawn gets small. Whatever he does, he will not let a petal land.
 */
public final class GateA2Orrin extends GateLord implements GateA2Run.Keeper {
   static final int SNIP = FIRST, LONGCUT = FIRST + 1, DIBBER = FIRST + 2, THROW = FIRST + 3, GRAFT = FIRST + 4, SKY = FIRST + 5, WINDFALL = FIRST + 6, PRUNE = FIRST + 7, CATCH = FIRST + 8, BOUND = FIRST + 9,
      BENT = FIRST + 10, FETCH = FIRST + 11, MISSED = FIRST + 12, WALK = FIRST + 14, WHISTLE = FIRST + 15, TEND = FIRST + 16, CHOP = SKY + 100;
   private static final double THROWS = 4.0;
   static DeferredHolder<EntityType<?>, EntityType<GateA2Orrin>> TYPE;

   private final int[] waits = new int[8];
   private final Set<ServerPlayer> hit = new HashSet<>();
   private boolean turned;
   private GateA2Run.Drift drift;
   private int caught = -400, snips, last, homeAt = -1;
   private Vec3 aim, way = Vec3.ZERO, from = Vec3.ZERO;
   private double round, spin;
   private FloorProp shears, stake;
   private boolean prunes, windfall;
   private int prunedAt, pruneNext, longWalk;

   public GateA2Orrin(EntityType<? extends GateA2Orrin> type, Level level) {
      super(type, level, BossEvent.BossBarColor.PINK);
   }

   static void register() {
      TYPE = FloorMob.type("ga2", "orrin", GateA2Orrin::new, 2.6F, 8.4F);
   }

   static void attributes(EntityAttributeCreationEvent event) {
      event.put(TYPE.get(), GateLord.lord(Rank.A, 1.6, 0.26).build());
   }

   @Override
   public String shape() {
      return "orrin";
   }

   @Override
   public float scale() {
      return 1.7F;
   }

   @Override
   protected double throwing() {
      return THROWS;
   }

   // ---------------------------------------------------------------- where he is

   private GateA2Run run() {
      return GateA2.of(this.stage);
   }

   private boolean hunt() {
      return this.run() != null && this.run().stage.clear == GateRoll.Clear.HUNT;
   }

   private boolean red() {
      return this.run() != null && this.run().stage.red;
   }

   private double x() {
      return this.stage.x(this.getX());
   }

   private double z() {
      return this.stage.z(this.getZ());
   }

   private double ground(double worldX, double worldZ) {
      GateA2Run run = this.run();
      if (run == null) {
         return this.getY();
      }
      double y = run.ground(run.stage.x(worldX), run.stage.y(this.getY()), run.stage.z(worldZ));
      return y == -99 ? -99 : y + run.stage.middle.getY();
   }

   /** On the lawn between the cuts, where he will not leave the tree. */
   private boolean lawn(double x, double z) {
      return Math.abs(x) < GateA2Garden.SIDE && z > -52 && z < 1 && Math.hypot(x, z + 34) < 33 && (this.run() == null || !this.run().cut(x, z));
   }

   private Vec3 look() {
      double a = Math.toRadians(this.getYRot());
      return new Vec3(-Math.sin(a), 0, Math.cos(a));
   }

   private boolean ready(int i) {
      return this.tickCount >= this.waits[i];
   }

   private void rest(int i, int ticks) {
      this.waits[i] = this.tickCount + ticks;
   }

   /** Comes to a place through the air and goes on from there: the third way of clearing it, and pictures. */
   void over(Vec3 at) {
      this.teleportTo(at.x, at.y, at.z);
      this.setNoGravity(true);
      this.act(WALK);
   }

   /** In a hunt he walks home between his first two phases. */
   boolean turningHome() {
      return this.act() == TURN && this.hunt() && this.phase() == 2 && this.homeAt < 0;
   }

   // ---------------------------------------------------------------- nothing may land

   @Override
   public void called(GateA2Run.Drift drift) {
      if (this.act() == TURN || this.drift != null || this.tickCount - this.caught < 400 || !this.lawn(drift.x, drift.z) || !this.lawn(this.x(), this.z()) && this.act() != SKY) {
         return;
      }
      this.drift = drift;
   }

   @Override
   public boolean holds(GateA2Run.Drift drift) {
      return this.act() == CATCH && this.drift == drift && this.age > 5;
   }

   boolean comes(GateA2Run.Drift drift) {
      return this.drift == drift && this.act() != TURN;
   }

   // ---------------------------------------------------------------- his clock

   @Override
   protected void act(int act) {
      this.turned = false;
      this.hit.clear();
      super.act(act);
   }

   @Override
   protected void parried(ServerPlayer player) {
      this.turned = true;
   }

   private boolean flying(int act) {
      return act == WALK || act == SKY || act == CHOP && this.age < 26 || act == TURN && this.turningHome();
   }

   @Override
   protected void always(ServerLevel level) {
      super.always(level);
      if (this.stage == null) {
         return;
      }
      int act = this.act();
      if (this.deathTime == 0 && !this.flying(act)) {
         // whatever stops him out there, he hangs until he can walk back; over ground he always has his weight again
         boolean over = this.ground(this.getX(), this.getZ()) != -99;
         this.setNoGravity(!over);
         if (!over) {
            this.setDeltaMovement(Vec3.ZERO);
         }
      }
      if (act == REEL || act == TURN || act == REST) {
         this.loose();
      }
      if (this.drift != null && this.drift.state != GateA2Run.Drift.SINKS && act != CATCH) {
         this.drift = null;
      }
      if (act == REST && this.tickCount % 26 == 0 && this.walkAnimation.speed() > 0.1F) {
         this.sound(SoundEvents.ROOTED_DIRT_STEP, 1.6F, 0.5F);
      }
      if (act == REST && this.tickCount % 90 == 0) {
         this.sound(SoundEvents.BREEZE_IDLE_AIR, 0.7F, 0.5F);
      }
   }

   /** Nothing of a broken attack stays behind: the shears in the air, the stake, whoever hangs on it. */
   private void loose() {
      if (this.shears != null) {
         this.shears.discard();
         this.shears = null;
      }
      if (this.stake != null) {
         this.stake.discard();
         this.stake = null;
         Holds.drop(this);
      }
   }

   @Override
   protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
      if (this.stage == null) {
         this.stalk(hunter, 4, 1);
         return;
      }
      GateA2Run run = this.run();
      if (this.hunt() && this.phase() == 1 && run.stage.age < 400) {
         // he does not set out at once
         this.act(TEND);
         return;
      }
      if (this.ground(this.getX(), this.getZ()) == -99) {
         this.act(WALK);
         return;
      }
      if (this.drift != null) {
         this.stride(this.stage.world(this.drift.x, this.drift.y, this.drift.z), 2.0, 0.62, () -> this.act(CATCH));
         return;
      }
      boolean roams = this.hunt() && this.phase() == 1;
      double hx = this.stage.x(hunter.getX()), hz = this.stage.z(hunter.getZ());
      int mine = run.isle(this.x(), this.z()), theirs = run.isle(hx, hz);
      if (roams && mine != theirs && distance > 7) {
         if (theirs == GateA2Garden.A) {
            // the lawn they came in by is theirs: he waits where they must pass
            theirs = GateA2Garden.G;
         }
         if (theirs >= 0 && theirs != mine) {
            this.act(WALK);
            return;
         }
         this.getNavigation().stop();
         this.face(hunter.getX(), hunter.getZ(), 6);
         return;
      }
      boolean hold = run.stage.clear == GateRoll.Clear.HOLD && this.stage.hunters().stream().noneMatch(p -> p.distanceToSqr(this) < 100);
      if (hold) {
         BlockPos a = run.stage.gate.anchor(run.stage.arrangement);
         Vec3 at = this.stage.world(a.getX(), a.getY(), a.getZ());
         if (this.distanceToSqr(at) > 5) {
            if (this.tickCount % 8 == 0) {
               this.getNavigation().moveTo(at.x, at.y, at.z, 1.1);
            }
         } else {
            this.face(at.x, at.z, 8);
         }
         return;
      }
      if (!roams && !this.lawn(hx, hz)) {
         // he will not leave the tree: he waits on the lawn, and tends it
         Vec3 home = this.stage.world(0, 12, -34);
         if (this.distanceToSqr(home) > 16) {
            if (this.tickCount % 10 == 0) {
               this.getNavigation().moveTo(home.x, home.y, home.z, 1.0);
            }
         } else {
            this.face(hunter.getX(), hunter.getZ(), 5);
            if (this.gap <= 0 && distance < 18) {
               this.choose(run, hunter, distance);
            }
         }
         return;
      }
      if (this.phase() >= 3 && this.gap <= 0 && this.great(run)) {
         return;
      }
      if (this.gap > 0 && distance < 7) {
         this.getNavigation().stop();
         this.face(hunter.getX(), hunter.getZ(), 5);
         return;
      }
      this.stalk(hunter, 4.2, this.phase() >= 3 ? 1.25 : 1.0);
      if (this.gap <= 0) {
         this.choose(run, hunter, distance);
      }
   }

   private boolean great(GateA2Run run) {
      int left = this.pruneNext - this.tickCount;
      if (this.windfall && left < 80) {
         // before every second one the crown gives them cover
         this.windfall = false;
         this.act(WINDFALL);
         return true;
      }
      if (left <= 0) {
         this.stride(this.stage.world(0, 12, -45), 1.6, 0.7, () -> this.act(PRUNE));
         return true;
      }
      return false;
   }

   /** Long steps across the lawn, faster than he walks. */
   private void stride(Vec3 at, double near, double speed, Runnable then) {
      double dx = at.x - this.getX(), dz = at.z - this.getZ(), far = Math.hypot(dx, dz);
      if (far <= near || ++this.longWalk > 120) {
         this.longWalk = 0;
         this.setDeltaMovement(0, this.getDeltaMovement().y, 0);
         then.run();
         return;
      }
      this.getNavigation().stop();
      this.face(at.x, at.z, 24);
      double v = Math.min(speed, far * 0.4), up = this.horizontalCollision ? 0.42 : this.getDeltaMovement().y;
      if (this.ground(this.getX() + dx / far * 1.8, this.getZ() + dz / far * 1.8) == -99) {
         v = 0.12;
      }
      this.setDeltaMovement(dx / far * v, up, dz / far * v);
      this.hasImpulse = true;
   }

   private void choose(GateA2Run run, ServerPlayer hunter, double distance) {
      int phase = this.phase();
      boolean here = this.lawn(this.x(), this.z()) || this.hunt() && phase == 1;
      if (!here) {
         return;
      }
      int act = -1;
      if (phase == 2 && this.ready(4) && distance > 5) {
         act = SKY;
      } else if (phase == 2 && this.red() && this.ready(6)) {
         act = WINDFALL;
      } else if (distance <= 6) {
         act = phase >= 2 && this.ready(3) && this.last != GRAFT && Holds.can(hunter) ? GRAFT : this.snips < 2 ? SNIP : LONGCUT;
      } else if (distance <= 13) {
         act = this.last != DIBBER && this.ready(1) ? DIBBER : distance < 7.5 ? LONGCUT : phase >= 2 && this.ready(2) ? THROW : -1;
      } else if (phase >= 2 && this.ready(2) && this.last != THROW && distance < 19) {
         act = THROW;
      }
      if (act < 0) {
         return;
      }
      this.snips = act == SNIP ? this.snips + 1 : act == LONGCUT ? 0 : this.snips;
      this.last = act;
      this.act(act);
   }

   private void end(int gap) {
      int phase = this.phase();
      this.done(phase >= 3 ? Math.min(gap, 18) : gap);
   }

   // ---------------------------------------------------------------- what he does with his shears

   /** Everyone in an arc before him. It can be parried. */
   private int cut(double reach, double arc, float share, boolean bleeds, double inner) {
      int got = 0;
      for (ServerPlayer player : this.hunters(reach + 5)) {
         double far = flat(this.getX(), this.getZ(), player);
         if (far > reach + 0.4 || far < inner || this.off(player) > arc / 2 || Math.abs(player.getY() - this.getY()) > 5.2) {
            continue;
         }
         if (Fight.hurt(player, this.damageSources().mobAttack(this), this.power(share))) {
            Fight.throwBack(player, this.getX(), this.getZ(), THROWS * Math.clamp(share, 0.6, 1.0), 0.36);
            if (bleeds) {
               Wounds.add(player, Wounds.Kind.BLEED, this, 1);
            }
            got++;
         }
      }
      return got;
   }

   /** A ring that lands with his own, shorter throw. */
   private void ring(double x, double y, double z, double radius, int ticks, float share, Runnable then) {
      this.mark(x, y, z, radius, ticks, 0, GateA2.ORANGE, () -> {
         if (this.isAlive()) {
            Fight.burst(this, x, y, z, radius * WIDER, this.power(share), THROWS);
            if (then != null) {
               then.run();
            }
         }
      });
   }

   private void arc(ServerLevel level, double reach, double wide) {
      if (this.age % 4 != 0) {
         return;
      }
      DustParticleOptions dust = new DustParticleOptions(Vec3.fromRGB24(GateA2.ORANGE).toVector3f(), 1.5F);
      for (double a = -wide / 2; a <= wide / 2; a += 300 / (reach * 8)) {
         double r = Math.toRadians(this.getYRot() + a);
         for (ServerPlayer player : java.util.List.copyOf(level.players())) {
            level.sendParticles(player, dust, true, this.getX() - Math.sin(r) * reach, this.getY() + 0.15, this.getZ() + Math.cos(r) * reach, 1, 0, 0, 0, 0);
         }
      }
   }

   private FloorProp row(Vec3 at, Vec3 way, int ticks) {
      float yaw = (float)Math.toDegrees(Math.atan2(-way.x, way.z));
      return this.stage.prop("row", this.stage.x(at.x), this.stage.y(at.y), this.stage.z(at.z), yaw, 0).passing(ticks);
   }

   private List<ServerPlayer> strip(double length, double half) {
      List<ServerPlayer> all = new ArrayList<>();
      for (ServerPlayer player : this.hunters(length + 14)) {
         double x = player.getX() - this.from.x, z = player.getZ() - this.from.z, along = x * this.way.x + z * this.way.z, off = Math.abs(x * this.way.z - z * this.way.x);
         if (along > -0.5 && along < length + 0.3 && off < half + 0.3 && Math.abs(player.getY() - this.from.y) < 5) {
            all.add(player);
         }
      }
      return all;
   }

   @Override
   protected void strike(ServerLevel level, int act) {
      ServerPlayer hunter = this.nearest();
      switch (act) {
         case SNIP -> this.snip(level, hunter);
         case LONGCUT -> this.longCut(level, hunter);
         case DIBBER -> this.dibber(level, hunter);
         case THROW -> this.throwing(level, hunter);
         case FETCH -> this.fetch();
         case GRAFT -> this.graft(level, hunter);
         case BOUND -> this.bound(level);
         case SKY -> this.sky(level, hunter);
         case CHOP -> this.chop(level);
         case WINDFALL -> this.windfall(level);
         case PRUNE -> this.great(level);
         case WALK -> this.walk(level, hunter);
         case CATCH -> this.catching();
         case BENT -> this.until(45);
         case MISSED -> this.until(40);
         case WHISTLE -> {
            if (this.age == 8) {
               this.sound(SoundEvents.NOTE_BLOCK_FLUTE.value(), 4.0F, 0.7F);
            }
            this.until(32);
         }
         case TEND -> this.tend(hunter);
         default -> this.done(10);
      }
   }

   private void until(int ticks) {
      if (this.age >= ticks) {
         this.end(16);
      }
   }

   private void tend(ServerPlayer hunter) {
      if (this.age % 80 == 13 && this.run() != null) {
         this.run().snip();
      }
      if (this.stage != null && (this.run().stage.age >= 400 || hunter != null && flat(this.getX(), this.getZ(), hunter) < 14)) {
         this.done(10);
      }
   }

   private void snip(ServerLevel level, ServerPlayer hunter) {
      if (hunter != null && this.age < 11) {
         this.face(hunter.getX(), hunter.getZ(), 12);
      }
      if (this.age == 1) {
         this.sound(SoundEvents.AMETHYST_BLOCK_RESONATE, 2.0F, 1.8F);
      }
      if (this.age < 14) {
         this.arc(level, 5.5, 60);
      }
      if (this.age == 15) {
         this.sound(SoundEvents.SHEEP_SHEAR, 2.4F, 0.6F);
         Vec3 at = this.ahead(4);
         Fx.shards(level, at.x, this.getY() + 2, at.z, 14, 0.4, 0.3, 0xFFFFFF);
         this.cut(5.5, 60, 0.7F, false, 0);
      }
      if (this.age >= 28) {
         this.end(this.snips < 2 ? 8 : 26);
      }
   }

   private void longCut(ServerLevel level, ServerPlayer hunter) {
      if (hunter != null && this.age < 18) {
         this.face(hunter.getX(), hunter.getZ(), 7);
      }
      if (this.age == 1) {
         this.sound(SoundEvents.TRIDENT_RIPTIDE_1.value(), 1.4F, 0.5F);
      }
      if (this.age < 24) {
         this.arc(level, 7.5, 200);
         if (this.age >= 8 && this.age % 3 == 0) {
            // the petals line up along the arc
            for (int i = 0; i < 9; i++) {
               double r = Math.toRadians(this.getYRot() - 100 + i * 25);
               Fx.motes(level, this.getX() - Math.sin(r) * 6.4, this.getY() + 1.7, this.getZ() + Math.cos(r) * 6.4, 1, 0.2, 0, this.run() == null ? GateA2.PETAL : this.run().petal());
            }
         }
      }
      if (this.age == 25) {
         this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 2.6F, 0.5F);
         this.sound(SoundEvents.SHEEP_SHEAR, 2.0F, 0.5F);
         this.cut(7.5, 200, 1.3F, true, 2.2);
         if (this.run() != null) {
            this.run().trim(this.getX(), this.getZ(), 7.5);
         }
         if (this.turned) {
            this.act(BENT);
            return;
         }
      }
      if (this.age >= 48) {
         this.end(30);
      }
   }

   private void dibber(ServerLevel level, ServerPlayer hunter) {
      if (hunter != null && this.age < 16) {
         this.face(hunter.getX(), hunter.getZ(), 9);
         this.from = new Vec3(this.getX(), Math.min(hunter.getY(), this.getY() + 5), this.getZ());
      }
      this.way = this.look();
      if (this.age == 1) {
         this.sound(SoundEvents.ROOTED_DIRT_BREAK, 2.0F, 0.6F);
      }
      if (this.age < 22) {
         GateA2Mobs.Gardener.lane(level, this.from, this.way, 15, 1.2, this.age);
      } else if (this.age == 23) {
         this.sound(SoundEvents.ANVIL_LAND, 1.4F, 0.5F);
         this.sound(SoundEvents.ROOTED_DIRT_BREAK, 3.0F, 0.4F);
      }
      if (this.age >= 23 && this.age < 28) {
         // it runs along the lane, so far each tick
         double a = (this.age - 23) * 3.0;
         for (double d = a; d < a + 3; d += 0.6) {
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.ROOTED_DIRT.defaultBlockState()), this.from.x + this.way.x * d, this.from.y + 0.4, this.from.z + this.way.z * d, 9, 0.6, 0.5, 0.6, 0.15);
         }
         for (ServerPlayer player : this.strip(a + 3, 1.2)) {
            if (this.hit.add(player) && this.burnt(player, 1.2F)) {
               Fight.throwBack(player, player.getX() - this.way.x, player.getZ() - this.way.z, 2.5, 0.55);
            }
         }
      }
      if (this.age == 48 || this.age == 66) {
         // stuck: he pulls twice
         this.sound(SoundEvents.ANVIL_HIT, 1.2F, 0.6F);
      }
      if (this.age >= 82) {
         this.rest(1, 120);
         this.end(20);
      }
   }

   private void throwing(ServerLevel level, ServerPlayer hunter) {
      if (hunter != null && this.age < 18) {
         this.face(hunter.getX(), hunter.getZ(), 10);
      }
      if (this.age < 24) {
         this.way = this.look();
         this.from = new Vec3(this.getX(), hunter == null ? this.getY() : Math.clamp(hunter.getY(), this.getY() - 1, this.getY() + 5), this.getZ());
         GateA2Mobs.Gardener.lane(level, this.from, this.way, 18, 1.5, this.age);
         if (this.age == 1) {
            this.sound(SoundEvents.TRIDENT_RIPTIDE_1.value(), 1.4F, 0.7F);
         }
         return;
      }
      // out for 18 ticks, back for 16
      double far = this.age <= 42 ? this.age - 24 : Math.max(0, 18 - (this.age - 42) * 18.0 / 16);
      if (this.age == 24) {
         this.sound(SoundEvents.TRIDENT_THROW.value(), 2.4F, 0.5F);
         if (this.stage != null) {
            this.shears = this.stage.prop("shears", this.x(), this.stage.y(this.from.y) + 1.2, this.z(), this.getYRot(), 0).size(1.7F);
         }
      }
      if (this.age == 43) {
         this.hit.clear();
      }
      if (this.age <= 58) {
         if (this.age % 4 == 0) {
            level.playSound(null, this.from.x + this.way.x * far, this.from.y + 1, this.from.z + this.way.z * far, SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.HOSTILE, 1.2F, 0.7F);
         }
         for (ServerPlayer player : this.hunters(30)) {
            double x = this.from.x + this.way.x * far, z = this.from.z + this.way.z * far;
            if (!this.hit.contains(player) && Math.hypot(player.getX() - x, player.getZ() - z) < 2.0 && player.getY() - this.from.y > -2 && player.getY() - this.from.y < 2.4) {
               this.hit.add(player);
               if (Fight.hurt(player, this.damageSources().mobAttack(this), this.power(this.age <= 42 ? 1.1F : 0.7F))) {
                  Fight.throwBack(player, player.getX() - this.way.x, player.getZ() - this.way.z, 3, 0.36);
               }
            }
         }
         if (this.run() != null && this.age % 3 == 0) {
            this.run().trim(this.from.x + this.way.x * far, this.from.z + this.way.z * far, 2);
         }
         if (this.turned) {
            // they drop where they were met, and he has to go and get them
            FloorProp dropped = this.shears;
            this.shears = null;
            this.rest(2, 200);
            this.aim = this.from.add(this.way.scale(far));
            if (dropped != null) {
               dropped.state(100 + (int)Math.round(far));
            }
            this.act(FETCH);
            this.shears = dropped;
            return;
         }
      }
      if (this.age == 59) {
         this.sound(SoundEvents.TRIDENT_RETURN, 1.6F, 0.6F);
         this.loose();
      }
      if (this.age >= 72) {
         this.rest(2, 200);
         this.end(26);
      }
   }

   private void fetch() {
      if (this.age == 1) {
         this.sound(SoundEvents.ANVIL_LAND, 1.4F, 1.4F);
      }
      if (this.age > 4 && this.age < 46 && this.aim != null) {
         double dx = this.aim.x - this.getX(), dz = this.aim.z - this.getZ(), far = Math.hypot(dx, dz);
         this.face(this.aim.x, this.aim.z, 8);
         if (far > 2.6 && this.ground(this.getX() + dx / far * 1.8, this.getZ() + dz / far * 1.8) != -99) {
            double v = Math.min(0.42, far / 20);
            this.setDeltaMovement(dx / far * v, this.getDeltaMovement().y, dz / far * v);
         }
      }
      if (this.age == 60) {
         this.loose();
         this.sound(SoundEvents.SHEEP_SHEAR, 1.4F, 0.7F);
      }
      this.until(70);
   }

   private void graft(ServerLevel level, ServerPlayer hunter) {
      if (hunter != null && this.age < 14) {
         this.face(hunter.getX(), hunter.getZ(), 9);
      }
      this.way = this.look();
      this.from = this.position();
      if (this.age == 1) {
         this.sound(SoundEvents.ROOTED_DIRT_PLACE, 2.0F, 0.6F);
      }
      if (this.age < 20) {
         GateA2Mobs.Gardener.lane(level, this.from, this.way, 7, 1.0, this.age);
      }
      if (this.age == 21) {
         this.rest(3, 260);
         this.sound(SoundEvents.CHERRY_WOOD_BREAK, 2.0F, 0.5F);
         boolean alone = this.stage == null || this.stage.hunters().size() < 2;
         for (ServerPlayer player : this.strip(7, 1.0)) {
            if (Fight.hurt(player, this.damageSources().mobAttack(this), this.power(0.5F)) && Holds.seize(this, player, alone ? 24 : 40, 3.6, 0.35, p -> this.untie(p, alone ? 0.5F : 0.9F))) {
               Wounds.add(player, Wounds.Kind.VENOM, this, 1);
               this.act(BOUND);
               if (this.stage != null) {
                  Vec3 at = this.ahead(4.0);
                  this.stake = this.stage.prop("stake", this.stage.x(at.x), this.stage.y(this.getY()), this.stage.z(at.z), this.getYRot(), 0, 1.4F, 2.6F, (prop, friend) -> {
                     if (friend != player) {
                        Holds.drop(this);
                     }
                  });
               }
               return;
            }
         }
         this.act(MISSED);
      }
   }

   private void untie(ServerPlayer player, float share) {
      if (Fight.hurt(player, Fight.area(this), this.power(share))) {
         player.setDeltaMovement(this.look().x * 0.3, 0.2, this.look().z * 0.3);
         player.hurtMarked = true;
      }
   }

   private void bound(ServerLevel level) {
      if (this.age % 9 == 1) {
         this.sound(SoundEvents.CHERRY_WOOD_HIT, 1.2F, 0.6F);
      }
      if (this.age > 1 && Holds.of(this) == null || this.age > 44) {
         this.loose();
         this.end(24);
      }
   }

   // ---------------------------------------------------------------- over the sky

   private void step(ServerLevel level) {
      if (this.stage != null && this.tickCount % 9 == 0) {
         double side = this.tickCount % 18 == 0 ? 0.8 : -0.8;
         Vec3 look = this.look();
         this.stage.prop("pad", this.x() - look.z * side + look.x, this.stage.y(this.getY()) - 0.25, this.z() + look.x * side + look.z, this.getYRot(), 0).passing(34);
         this.sound(SoundEvents.CHERRY_LEAVES_STEP, 1.8F, 0.5F);
      }
   }

   private void soar(Vec3 to, double speed) {
      this.setNoGravity(true);
      Vec3 d = to.subtract(this.position());
      double len = d.length();
      Vec3 want = len < 0.05 ? Vec3.ZERO : d.scale(Math.min(speed, len * 0.35) / len);
      if (this.horizontalCollision) {
         want = new Vec3(want.x * 0.4, 0.34, want.z * 0.4);
      }
      this.setDeltaMovement(this.getDeltaMovement().scale(0.6).add(want.scale(0.4)));
      this.hasImpulse = true;
      if (Math.hypot(d.x, d.z) > 0.6) {
         this.face(to.x, to.z, 9);
      }
   }

   /** The place on this isle he comes down on: near the hunter, on ground. */
   private Vec3 landing(int isle, ServerPlayer hunter) {
      double[] m = GateA2Garden.ISLES[isle];
      if (isle == GateA2Garden.F) {
         return this.stage.world(0, 12, -24);
      }
      if (this.lands != null && this.landsOn == isle && this.age % 20 != 1) {
         return this.lands;
      }
      this.landsOn = isle;
      double hx = hunter == null ? m[0] : this.stage.x(hunter.getX()), hz = hunter == null ? m[1] : this.stage.z(hunter.getZ());
      for (double part : new double[] {0.55, 0.3, 0.1, 0}) {
         for (int i = 0; i < 17; i++) {
            // there, or round it, wherever there is room for one so tall
            double r = i == 0 ? 0 : i < 9 ? 3 : 6, x = m[0] + (hx - m[0]) * part + Math.cos(i * 0.785) * r, z = m[1] + (hz - m[1]) * part + Math.sin(i * 0.785) * r, y = this.run().ground(x, m[3], z);
            if (y != -99 && y < m[3] + 1.6 && Math.hypot(x - m[0], z - m[1]) < m[2] - 2) {
               Vec3 at = this.stage.world(x, y, z);
               if (this.level().noCollision(this, this.getDimensions(this.getPose()).makeBoundingBox(at).deflate(0.05).move(0, 0.1, 0))) {
                  return this.lands = at;
               }
            }
         }
      }
      return this.lands = this.stage.world(m[0] + 4, m[3], m[1] + 4);
   }

   private void walk(ServerLevel level, ServerPlayer hunter) {
      if (this.stage == null) {
         this.until(60);
         return;
      }
      GateA2Run run = this.run();
      int isle = GateA2Garden.F;
      if (this.hunt() && this.phase() == 1 && hunter != null) {
         isle = run.isle(this.stage.x(hunter.getX()), this.stage.z(hunter.getZ()));
         if (isle < 0 || isle == GateA2Garden.A) {
            isle = this.bound < 0 ? GateA2Garden.G : this.bound;
         }
         this.bound = isle;
      }
      Vec3 to = this.landing(isle, hunter);
      if (this.over(level, to, 0.42)) {
         this.end(20);
      }
      if (this.age > 700) {
         // nothing keeps him out there for ever
         run.stage.move(this, this.stage.x(to.x), this.stage.y(to.y), this.stage.z(to.z));
         this.setNoGravity(false);
         this.end(20);
      }
   }

   private int bound = -1, landsOn = -1;
   private Vec3 lands;

   /** One tick of the way over the sky to a place on the ground. True once he stands there. */
   private boolean over(ServerLevel level, Vec3 to, double speed) {
      double far = Math.hypot(to.x - this.getX(), to.z - this.getZ());
      boolean near = far < 7;
      this.soar(near ? to : new Vec3(to.x, to.y + Math.min(6, far * 0.3), to.z), speed);
      this.step(level);
      if (far < 1.6 && Math.abs(this.getY() - to.y) < 1.2) {
         this.setNoGravity(false);
         this.setDeltaMovement(0, -0.1, 0);
         this.sound(SoundEvents.ROOTED_DIRT_STEP, 2.4F, 0.4F);
         return true;
      }
      return false;
   }

   private void sky(ServerLevel level, ServerPlayer hunter) {
      if (this.stage == null || hunter == null) {
         this.until(20);
         return;
      }
      if (this.drift != null) {
         // petals are falling: he comes down as he is
         Vec3 at = this.stage.world(this.drift.x, this.drift.y, this.drift.z);
         this.soar(at.add(0, 0.2, 0), 1.3);
         if (Math.hypot(at.x - this.getX(), at.z - this.getZ()) < 2.2 && this.getY() < at.y + 2) {
            this.setNoGravity(false);
            this.rest(4, 700);
            this.act(CATCH);
         }
         return;
      }
      if (this.age == 1) {
         this.round = Math.atan2(this.z() + 34, this.x());
         this.spin = this.random.nextBoolean() ? 1 : -1;
         this.sound(SoundEvents.BREEZE_IDLE_AIR, 2.0F, 0.5F);
      }
      // out over the edge, and round the isle
      double out = Math.min(1, this.age / 18.0), a = this.round + this.spin * Math.max(0, this.age - 10) * 0.045;
      double x = Math.cos(a) * 25, z = -30 + Math.sin(a) * 25;
      if (z < -46) {
         // not through the tree
         this.spin = -this.spin;
         this.round = a + this.spin * 0.2;
         z = -46;
      }
      Vec3 to = this.stage.world(x, 14 + 5 * out, z);
      this.soar(to, 0.75);
      this.step(level);
      if (this.age >= 60) {
         Vec3 at = hunter.position();
         if (this.lawn(this.stage.x(at.x), this.stage.z(at.z))) {
            this.aim = at;
            this.rest(4, 700);
            this.act(CHOP);
         } else if (this.age > 160) {
            this.rest(4, 300);
            this.act(WALK);
         }
      }
   }

   private void chop(ServerLevel level) {
      if (this.stage == null || this.aim == null) {
         this.until(72);
         return;
      }
      if (this.age == 1) {
         this.ring(this.aim.x, this.aim.y, this.aim.z, 3.0, 26, 1.5F, null);
         this.sound(SoundEvents.TRIDENT_RIPTIDE_2.value(), 2.0F, 0.5F);
         // where he will stand: before the ring, on ground
         Vec3 off = this.position().subtract(this.aim).multiply(1, 0, 1).normalize();
         this.way = this.aim;
         for (int i = 0; i < 8; i++) {
            double r = Math.atan2(off.z, off.x) + (i % 2 == 0 ? i : -i) * 0.4, x = this.aim.x + Math.cos(r) * 3.6, z = this.aim.z + Math.sin(r) * 3.6;
            if (this.lawn(this.stage.x(x), this.stage.z(z))) {
               this.way = new Vec3(x, this.stage.world(0, 12, 0).y, z);
               break;
            }
         }
         this.from = this.position();
      }
      if (this.age <= 26) {
         double t = Math.min(1, this.age / 24.0);
         Vec3 at = this.from.lerp(this.way, t * t * (3 - 2 * t)).add(0, Math.sin(Math.PI * t) * 4, 0);
         this.setNoGravity(true);
         this.setDeltaMovement(at.subtract(this.position()).scale(0.85));
         this.hasImpulse = true;
         this.face(this.aim.x, this.aim.z, 30);
      }
      if (this.age == 26) {
         this.setNoGravity(false);
         this.setDeltaMovement(0, -0.6, 0);
         this.sound(SoundEvents.ANVIL_LAND, 2.0F, 0.5F);
         this.sound(SoundEvents.ROOTED_DIRT_BREAK, 3.0F, 0.4F);
      }
      if (this.age >= 72) {
         this.end(20);
      }
   }

   // ---------------------------------------------------------------- the crown and the great shears

   private void windfall(ServerLevel level) {
      if (this.age == 1) {
         this.sound(SoundEvents.CHERRY_WOOD_BREAK, 4.0F, 0.4F);
         this.sound(SoundEvents.WARDEN_STEP, 3.0F, 0.5F);
         if (this.stage == null) {
            return;
         }
         List<ServerPlayer> hunters = this.stage.hunters();
         List<Vec3> at = new ArrayList<>();
         for (ServerPlayer player : hunters) {
            at.add(player.position());
         }
         int rings = 5 + Math.max(0, hunters.size() - 1);
         for (int tries = 0; at.size() < rings && tries < 60; tries++) {
            double x = -14 + this.random.nextDouble() * 28, z = -44 + this.random.nextDouble() * 27;
            Vec3 spot = this.stage.world(x, 12, z);
            if (this.lawn(x, z) && at.stream().noneMatch(p -> Math.hypot(p.x - spot.x, p.z - spot.z) < 5)) {
               at.add(spot);
            }
         }
         for (int i = 0; i < Math.min(rings, at.size()); i++) {
            Vec3 spot = at.get(i);
            float yaw = this.random.nextInt(2) * 90.0F;
            this.ring(spot.x, spot.y, spot.z, 1.8, 26, 0.9F, () -> this.lies(spot, yaw));
            this.stage.prop("bough", this.stage.x(spot.x), this.stage.y(spot.y), this.stage.z(spot.z), yaw, 0).passing(29);
         }
      }
      if (this.age == 27) {
         this.sound(SoundEvents.CHERRY_WOOD_FALL, 4.0F, 0.5F);
      }
      if (this.age >= 48) {
         this.rest(6, 500);
         this.end(20);
      }
   }

   /** The bough stays lying where it fell: cover for one great cut. */
   private void lies(Vec3 at, float yaw) {
      GateA2Run run = this.run();
      if (run == null) {
         return;
      }
      String name = "bough" + this.tickCount + at;
      BlockPos mid = BlockPos.containing(at.x, at.y + 0.1, at.z);
      boolean along = yaw == 0;
      for (int i = -1; i <= 1; i++) {
         BlockPos pos = mid.offset(along ? i : 0, 0, along ? 0 : i);
         if (this.lawn(run.stage.x(pos.getX() + 0.5), run.stage.z(pos.getZ() + 0.5))) {
            run.lay(pos, Blocks.STRIPPED_CHERRY_WOOD.defaultBlockState().setValue(RotatedPillarBlock.AXIS, along ? Direction.Axis.X : Direction.Axis.Z), 200, name);
            run.lay(pos.above(), GateA2.state(i == 0 ? GateA2Garden.PINK : GateA2Garden.HEDGE), 200, name);
         }
      }
   }

   private static final double LONG = 34, HALF = Math.toDegrees(Math.atan2(11, 32));

   private void great(ServerLevel level) {
      if (this.stage == null) {
         this.until(136);
         return;
      }
      boolean red = this.red();
      this.setYRot(0);
      this.yBodyRot = 0;
      this.setYHeadRot(0);
      Vec3 apex = this.stage.world(0, 12, -46);
      if (this.age == 1) {
         this.prunedAt++;
         this.sound(SoundEvents.TRIDENT_RIPTIDE_3.value(), 3.0F, 0.4F);
         this.lines(apex, HALF, 54);
      }
      this.blades(level, apex, HALF, 44, 54);
      if (red) {
         if (this.age == 56) {
            this.lines(apex, HALF / 2, 38);
         }
         this.blades(level, apex, HALF / 2, 84, 94);
      }
      int shut = red ? 94 : 54;
      if (this.age == shut || red && this.age == 54) {
         this.sound(SoundEvents.TRIDENT_THUNDER.value(), 1.6F, 1.6F);
         this.sound(SoundEvents.SHEEP_SHEAR, 4.0F, 0.5F);
         this.sound(SoundEvents.ANVIL_LAND, 2.0F, 0.6F);
         this.run().trim(apex.x, apex.z + 16, 14);
      }
      if (this.age > shut && this.age < shut + 70 && this.age % 22 == 0) {
         // jammed in the paving
         this.sound(SoundEvents.ANVIL_HIT, 1.4F, 0.6F);
      }
      if (this.age >= shut + 82) {
         this.pruneNext = this.tickCount + 500 + this.random.nextInt(200);
         this.windfall = this.prunedAt % 2 == 1;
         this.end(18);
      }
   }

   private void lines(Vec3 apex, double half, int ticks) {
      for (int side = -1; side <= 1; side += 2) {
         double a = Math.toRadians(half) * side;
         this.row(apex, new Vec3(Math.sin(a), 0, Math.cos(a)), ticks);
      }
   }

   /** Both blades come in from the lines to the middle between these two ticks. Whoever is between them is met once. */
   private void blades(ServerLevel level, Vec3 apex, double half, int open, int shut) {
      if (this.age == open) {
         this.hit.clear();
      }
      if (this.age < open && this.age >= open - 44) {
         for (int side = -1; side <= 1; side += 2) {
            double a = Math.toRadians(half) * side;
            GateA2Mobs.Gardener.lane(level, apex, new Vec3(Math.sin(a), 0, Math.cos(a)), LONG, 0.12, this.age);
         }
      }
      if (this.age < open || this.age > shut) {
         return;
      }
      double now = half * (1 - (this.age - open) / (double)(shut - open));
      for (int side = -1; side <= 1; side += 2) {
         double a = Math.toRadians(now) * side;
         for (double d = 4; d < LONG; d += 3) {
            Fx.shards(level, apex.x + Math.sin(a) * d, apex.y + 1, apex.z + Math.cos(a) * d, 1, 0.1, 0.1, 0xFFFFFF);
         }
      }
      for (ServerPlayer player : this.hunters(60)) {
         double x = player.getX() - apex.x, z = player.getZ() - apex.z, far = Math.hypot(x, z), at = Math.abs(Math.toDegrees(Math.atan2(x, z)));
         if (far > LONG || at > half + 1 || at < now - 1.5 || Math.abs(player.getY() - apex.y) > 5 || !this.hit.add(player)) {
            continue;
         }
         if (this.run().cover(apex.add(0, 0.6, 0), player.position().add(0, 0.6, 0))) {
            this.sound(SoundEvents.CHERRY_WOOD_BREAK, 3.0F, 0.6F);
            continue;
         }
         if (this.burnt(player, 1.6F)) {
            Wounds.add(player, Wounds.Kind.BLEED, this, 1);
            // along the blades, towards the middle: never over the edge
            Fight.throwBack(player, player.getX() + Math.signum(x) * 2, player.getZ() - 0.4, THROWS * 0.6, 0.4);
         }
      }
   }

   private void catching() {
      if (this.age == 1) {
         this.caught = this.tickCount;
         this.setDeltaMovement(0, this.getDeltaMovement().y, 0);
         this.sound(SoundEvents.BREEZE_IDLE_AIR, 1.4F, 0.7F);
      }
      if (this.drift != null && this.age < 20) {
         Vec3 at = this.stage.world(this.drift.x, this.drift.y, this.drift.z);
         this.face(at.x, at.z, 20);
      }
      if (this.age >= 62) {
         this.drift = null;
         this.end(20);
      }
   }

   // ---------------------------------------------------------------- the turns: he cuts the ground

   @Override
   protected int turns() {
      if (this.hunt() && this.phase() == 2) {
         return this.homeAt < 0 ? Integer.MAX_VALUE : this.homeAt + 90;
      }
      return 90;
   }

   @Override
   protected void turning(ServerLevel level, int phase) {
      if (this.age == 1) {
         this.clearFloor();
         this.loose();
         Holds.drop(this);
         this.drift = null;
         if (phase != 2 || !this.begun()) {
            this.homeAt = -1;
         }
      }
      if (this.stage == null) {
         return;
      }
      int t = this.age;
      if (this.hunt() && phase == 2) {
         if (this.homeAt < 0) {
            this.homewards(level);
            return;
         }
         t = this.age - this.homeAt;
      }
      this.pruning(level, phase, t);
   }

   private boolean stands;

   /** In a hunt: he is home, and the turn itself has begun. Until then he only walks. */
   public boolean begun() {
      return this.flag(1);
   }

   /** In a hunt: he is home and prunes until they come. */
   public boolean tends() {
      return this.flag(2);
   }

   /** In a hunt he turns his back and walks home, and prunes until they come. */
   private void homewards(ServerLevel level) {
      Vec3 home = this.stage.world(0, 12, -42);
      if (this.age == 1) {
         this.stands = false;
         this.flag(2, false);
      }
      if (!this.stands) {
         this.stands = this.over(level, home, 0.6);
         if (this.age > 600) {
            this.run().stage.move(this, 0, 12, -42);
            this.setNoGravity(false);
            this.stands = true;
         }
         this.flag(2, this.stands);
         return;
      }
      this.setNoGravity(false);
      this.setDeltaMovement(0, Math.min(0, this.getDeltaMovement().y), 0);
      if (this.age % 80 == 13) {
         this.run().snip();
      }
      if (this.stage.near(0, -30, 20)) {
         this.homeAt = this.age;
         // his art counts the turn from here
         this.flag(1, true);
         this.homeAt = 0;
         super.act(TURN);
      }
   }

   private void pruning(ServerLevel level, int phase, int t) {
      GateA2Run run = this.run();
      boolean sides = phase == 2;
      this.getNavigation().stop();
      if (t == 1) {
         this.sound(SoundEvents.AMETHYST_BLOCK_RESONATE, 3.0F, 0.5F);
         if (!this.lawn(this.x(), this.z()) || !sides && this.z() > -17 || Math.abs(this.x()) > 13) {
            // never on what he is about to cut
            run.stage.move(this, Math.clamp(this.x(), -10, 10), 12, Math.clamp(this.z(), -44, -22));
         }
      }
      if (t == 15) {
         this.sound(SoundEvents.NOTE_BLOCK_BASS.value(), 5.0F, 0.5F);
         int ticks = 48;
         if (sides) {
            for (int side = -1; side <= 1; side += 2) {
               this.row(this.stage.world(side * 17.5, 12, -64), new Vec3(0, 0, 1), ticks);
               this.row(this.stage.world(side * 17.5, 12, -33), new Vec3(0, 0, 1), ticks);
            }
         } else {
            this.row(this.stage.world(-16.5, 12, -13.5), new Vec3(1, 0, 0), ticks);
         }
      }
      if (t >= 15 && t < 60) {
         if (sides) {
            GateA2Mobs.Gardener.lane(level, this.stage.world(-17.5, 12, -62), new Vec3(0, 0, 1), 58, 0.2, t);
            GateA2Mobs.Gardener.lane(level, this.stage.world(17.5, 12, -62), new Vec3(0, 0, 1), 58, 0.2, t);
         } else {
            GateA2Mobs.Gardener.lane(level, this.stage.world(-17, 12, -13.5), new Vec3(1, 0, 0), 34, 0.2, t);
         }
      }
      if (t == 60) {
         for (ServerPlayer player : this.stage.everyone()) {
            player.playNotifySound(SoundEvents.SHEEP_SHEAR, SoundSource.HOSTILE, 2.0F, 0.5F);
            player.playNotifySound(SoundEvents.TRIDENT_THUNDER.value(), SoundSource.HOSTILE, 0.9F, 1.6F);
         }
         if (sides) {
            run.prune(GateA2Garden.WEST);
            run.prune(GateA2Garden.EAST);
            run.bridges();
         } else {
            run.prune(GateA2Garden.FRONT);
         }
      }
      if (t == 80) {
         this.sound(SoundEvents.ROOTED_DIRT_BREAK, 1.4F, 0.9F);
      }
      if (t == 88) {
         if (sides) {
            run.whistle();
            this.sound(SoundEvents.NOTE_BLOCK_FLUTE.value(), 4.0F, 0.7F);
            this.rest(4, 200);
         } else {
            // the first thing he does now
            this.pruneNext = this.tickCount;
            this.windfall = false;
            this.prunedAt = 0;
         }
      }
   }

   // ---------------------------------------------------------------- being struck

   @Override
   protected boolean canReel() {
      return super.canReel() && this.act() != WALK && this.act() != SKY && !(this.act() == CHOP && this.age < 26);
   }

   @Override
   public boolean hurt(DamageSource source, float amount) {
      return super.hurt(source, this.act() == CATCH ? amount * 1.25F : amount);
   }

   @Override
   public boolean causeFallDamage(float distance, float share, DamageSource source) {
      return false;
   }

   @Override
   public void die(DamageSource source) {
      super.die(source);
      this.loose();
      Holds.drop(this);
      if (this.stage != null && this.ground(this.getX(), this.getZ()) == -99) {
         // he falls on his lawn, not beside it
         Vec3 at = this.stage.world(0, 12, -24);
         this.teleportTo(at.x, at.y, at.z);
      }
      this.setNoGravity(false);
      this.setDeltaMovement(Vec3.ZERO);
   }
}
