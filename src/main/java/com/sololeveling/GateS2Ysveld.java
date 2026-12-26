package com.sololeveling;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.game.ClientboundExplodePacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.Vec3;

/** Ysveld, the Drowned Helmsman: he would not let his ship go down, so nothing went down. He is at work, and does not run. */
public final class GateS2Ysveld extends GateLord {
   /** How large he is drawn: nine blocks to his hat. */
   public static final float SIZE = 2.0F;
   public static final int BROADSIDE = FIRST, STOCK = FIRST + 1, LETGO = FIRST + 2, CAST = FIRST + 3, COLD = FIRST + 4, HARD = FIRST + 5, RUNNING = FIRST + 6, WHEEL = FIRST + 7, HANDS = FIRST + 8, BRING = FIRST + 9;
   /** Reaching for the Lamp; going under; under; coming up; his anchor fast in the ice; on his face; reeling; his arms in the chain; waiting at the wave's foot. */
   public static final int REACH = 20, SINK = 21, UNDER = 22, RISE = 23, FAST = 24, FALLEN = 25, HURT = 26, BOUND = 27, WAIT = 28;
   /** Flags: the wheel is off his back; the slope goes to the west; the throw caught somebody. */
   public static final int NO_WHEEL = 0, WEST = 1, CAUGHT = 2;
   private static final int[] USUAL = {0, 90, 60, 160, 170, 190, 330, 300, 240, 420, 420};

   private final long[] ready = new long[BRING - FIRST + 1];
   private int last, heavy = -200, open, alone, reaches, reachAt = 400, bolts = 240, sinks, reachPhase = 1;
   private boolean turned, homeward, sixth;
   private float before;
   private Vec3 aim, went;
   private FloorProp thrown, rolled;
   private final Set<UUID> struck = new HashSet<>(), back = new HashSet<>();
   private final List<GateS2Crew.Stillhand> hauling = new ArrayList<>();

   public GateS2Ysveld(EntityType<? extends GateS2Ysveld> type, Level level) {
      super(type, level, BossEvent.BossBarColor.BLUE);
      this.setPathfindingMalus(PathType.WATER, 0.0F);
      this.setPathfindingMalus(PathType.WATER_BORDER, 0.0F);
   }

   @Override
   public String shape() {
      return "ysveld";
   }

   @Override
   public float scale() {
      return SIZE;
   }

   private GateS2Fight storm() {
      return GateS2Fight.of(this.stage);
   }

   private GateStage gate() {
      return (GateStage)this.stage;
   }

   private boolean hunting() {
      return this.gate().clear == GateRoll.Clear.HUNT;
   }

   /** He stands in the Lee. */
   private boolean lee() {
      return Math.hypot(this.stage.x(this.getX()), this.stage.z(this.getZ()) - GateS2Ground.LEE_Z) < 29.5;
   }

   @Override
   protected int dying() {
      return 100;
   }

   @Override
   protected int turns() {
      return this.phase() >= 3 ? 80 : 50;
   }

   @Override
   protected boolean canReel() {
      int act = this.act();
      return act != SINK && act != UNDER && act != RISE && act != WAIT && super.canReel();
   }

   @Override
   protected boolean untouched(DamageSource source) {
      return this.act() == UNDER || this.act() == WAIT || super.untouched(source);
   }

   @Override
   protected void parried(ServerPlayer player) {
      this.turned = true;
   }

   @Override
   protected boolean kicks() {
      return this.act() == REST;
   }

   @Override
   public boolean hurt(DamageSource source, float amount) {
      if (source.getEntity() instanceof ServerPlayer) {
         amount *= switch (this.act()) {
            case BOUND -> 1.33F;
            case FAST, FALLEN, HURT -> 1.25F;
            default -> 1.0F;
         };
      }
      return super.hurt(source, amount);
   }

   @Override
   public boolean causeFallDamage(float distance, float share, DamageSource source) {
      return false;
   }

   @Override
   protected void woken(ServerLevel level) {
      this.sound(SoundEvents.WOODEN_TRAPDOOR_CLOSE, 2.0F, 0.5F);
      this.sound(SoundEvents.CHAIN_BREAK, 2.0F, 0.5F);
   }

   // ---------------------------------------------------------------- between blows

   @Override
   protected void always(ServerLevel level) {
      super.always(level);
      this.fallDistance = 0.0F;
      if (this.stage == null || !this.isAlive()) {
         return;
      }
      if (this.act() != WHEEL && this.flag(NO_WHEEL)) {
         // whatever broke the throw off, it comes back to him
         this.flag(NO_WHEEL, false);
         if (this.rolled != null) {
            this.rolled.discard();
            this.rolled = null;
         }
      }
      if (this.act() != CAST && Holds.of(this) != null) {
         Holds.drop(this);
      }
      if (this.phase() != this.reachPhase) {
         this.reachPhase = this.phase();
         this.reaches = 0;
      }
      int act = this.act();
      if (act == SLEEP || act == WAKE) {
         return;
      }
      if (this.phase() >= 3 && act != TURN && act != WAIT || this.gate().red && this.phase() == 2 && act != TURN && act != UNDER) {
         this.lightning(level);
      }
      if (this.hunting()) {
         this.hunt(level);
      } else if (!this.lee()) {
         Vec3 to = this.stage.world(0, 0, GateS2Ground.LEE_Z).subtract(this.position()).multiply(1, 0, 1).normalize();
         this.getNavigation().stop();
         this.setDeltaMovement(to.x * 0.3, this.getDeltaMovement().y, to.z * 0.3);
      }
      if (this.phase() >= 3 && this.tickCount % 5 == 0 && act != UNDER) {
         level.sendParticles(ParticleTypes.FALLING_WATER, this.getX(), this.getY() + 3.4, this.getZ(), 5, 0.9, 1.0, 0.9, 0);
      }
   }

   /** The bolt tries to finish: one ring under each of up to three hunters, never beside an ice tooth. */
   private void lightning(ServerLevel level) {
      if (--this.bolts > 0) {
         return;
      }
      this.bolts = 240;
      int made = 0;
      for (ServerPlayer player : this.gate().hunters()) {
         double x = this.stage.x(player.getX()), z = this.stage.z(player.getZ());
         if (made >= 3 || GateS2Fight.tooth(x, z) < 6 || !this.storm().may(player, 24)) {
            continue;
         }
         made++;
         Vec3 at = player.position();
         this.markExactly(at.x, at.y, at.z, 1.8, 24, 0.9F, GateS2Fight.ORANGE, () -> {
            for (int i = 0; i < 26; i++) {
               level.sendParticles(ParticleTypes.ELECTRIC_SPARK, at.x + (i % 3 - 1) * 0.12, at.y + i * 0.5, at.z, 3, 0.08, 0.2, 0.08, 0.01);
            }
            level.sendParticles(ParticleTypes.FLASH, at.x, at.y + 1.0, at.z, 1, 0, 0, 0, 0);
            level.playSound(null, at.x, at.y, at.z, SoundEvents.AMETHYST_CLUSTER_BREAK, net.minecraft.sounds.SoundSource.HOSTILE, 1.6F, 0.5F);
         });
      }
   }

   // ---------------------------------------------------------------- the hunt

   private void hunt(ServerLevel level) {
      if (!this.sixth && this.getHealth() < this.getMaxHealth() * 5 / 6) {
         this.sixth = true;
         this.storm().clock(5);
      }
      if (this.act() != REST) {
         return;
      }
      if (this.homeward) {
         this.sink();
         return;
      }
      ServerPlayer near = this.closest();
      this.alone = near == null || near.distanceTo(this) > 20.0F ? this.alone + 1 : 0;
      if (this.alone > 500 && !(this.phase() >= 3)) {
         this.sinks = 20;
         this.sink();
      }
   }

   private void sink() {
      this.alone = 0;
      this.went = this.position();
      this.act(SINK);
      this.sound(SoundEvents.GENERIC_SPLASH, 2.0F, 0.4F);
   }

   /** The plan says that a phase of his has begun. In a hunt he goes under at the first turn, and home to the wave at the second. */
   void goes(int phase) {
      if (this.hunting()) {
         this.homeward = true;
         this.sinks = phase >= 3 ? 20 : 300;
      }
   }

   /** Where he comes up: the nearest of his places to one hunter, or the wave's foot for the last. */
   private double[] place() {
      if (this.phase() >= 3) {
         return new double[]{0, GateS2Ground.LEE_Z};
      }
      List<ServerPlayer> all = this.gate().hunters();
      double[] best = {0, GateS2Ground.LEE_Z};
      if (all.isEmpty()) {
         return best;
      }
      ServerPlayer one = all.get(this.random.nextInt(all.size()));
      double least = 1e9;
      for (int i = 0; i < GateS2Ground.RISES.length; i++) {
         // the crest is no way in one arrangement, the trough none in the other
         if (i == (this.gate().arrangement == 0 ? 2 : 1)) {
            continue;
         }
         int[] r = GateS2Ground.RISES[i];
         double d = Math.hypot(this.stage.x(one.getX()) - r[0], this.stage.z(one.getZ()) - r[1]);
         if (d < least) {
            least = d;
            best = new double[]{r[0], r[1]};
         }
      }
      return best;
   }

   // ---------------------------------------------------------------- what he does next

   @Override
   protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
      GateStage gate = this.gate();
      boolean lee = this.lee();
      if (gate.clear == GateRoll.Clear.HOLD && lee && this.reaches < 2 && --this.reachAt <= 0) {
         Vec3 lamp = this.stage.world(0, 0, -14);
         double far = this.position().subtract(lamp).horizontalDistance();
         if (far < 2.8) {
            this.reaches++;
            this.reachAt = 500;
            this.before = this.getHealth();
            this.act(REACH);
         } else {
            this.getNavigation().moveTo(lamp.x, lamp.y, lamp.z - 1.5, 1.0);
         }
         return;
      }
      if (this.gap <= 0) {
         int next = this.choose(hunter, distance, lee);
         if (next != 0) {
            this.begin(next, hunter);
            return;
         }
      }
      // he does not leave the lee, whoever teases him from outside it
      double hx = this.stage.x(hunter.getX()), hz = this.stage.z(hunter.getZ()) - GateS2Ground.LEE_Z;
      if (!this.hunting() && Math.hypot(hx, hz) > 28) {
         this.getNavigation().stop();
         this.face(hunter.getX(), hunter.getZ(), 5.0F);
      } else {
         this.stalk(hunter, 5.0, this.phase() >= 2 ? 1.2 : 1.0);
      }
   }

   private boolean can(int act) {
      return act != this.last && this.ready[act - FIRST] <= this.tickCount;
   }

   private int choose(ServerPlayer hunter, double distance, boolean lee) {
      List<Integer> all = new ArrayList<>();
      int phase = this.phase();
      if (this.can(STOCK) && distance < 3.6 && this.off(hunter) < 50) {
         all.add(STOCK);
         all.add(STOCK);
      }
      if (this.can(BROADSIDE) && distance < 7.5 && distance > 2.2) {
         all.add(BROADSIDE);
         all.add(BROADSIDE);
         all.add(BROADSIDE);
      }
      if (this.can(LETGO) && distance < 12 && this.tickCount - this.heavy > 200) {
         all.add(LETGO);
         all.add(LETGO);
      }
      if (this.can(CAST) && distance > 6 && distance < 18 && this.hasLineOfSight(hunter)) {
         all.add(CAST);
         all.add(CAST);
         all.add(CAST);
      }
      if (this.can(COLD) && distance < 11) {
         all.add(COLD);
      }
      if (lee) {
         if (this.can(HARD) && distance < 26) {
            all.add(HARD);
         }
         if (phase >= 2 && this.can(RUNNING)) {
            all.add(RUNNING);
            all.add(RUNNING);
         }
         if (phase >= 2 && this.can(WHEEL) && distance > 4 && distance < 15) {
            all.add(WHEEL);
            all.add(WHEEL);
         }
         if (phase >= 2 && this.can(HANDS) && distance > 7 && distance < 20) {
            all.add(HANDS);
            all.add(HANDS);
         }
         if (phase >= 3 && this.can(BRING) && this.tickCount - this.heavy > 200) {
            all.add(BRING);
            all.add(BRING);
            all.add(BRING);
         }
      }
      return all.isEmpty() ? 0 : all.get(this.random.nextInt(all.size()));
   }

   private static int warning(int act) {
      return switch (act) {
         case BROADSIDE, CAST -> 24;
         case STOCK -> 14;
         case LETGO, COLD -> 28;
         case HARD, RUNNING -> 30;
         case WHEEL -> 26;
         case HANDS -> 36;
         default -> 44;
      };
   }

   private void begin(int act, ServerPlayer hunter) {
      if (act == LETGO && this.gate().party > 1) {
         // it goes to whoever keeps farthest off
         for (ServerPlayer other : this.hunters(12.0)) {
            if (other.distanceTo(this) > hunter.distanceTo(this)) {
               hunter = other;
            }
         }
      }
      if (!this.storm().may(hunter, warning(act))) {
         this.gap = 6;
         return;
      }
      this.prey(hunter);
      this.turned = false;
      this.struck.clear();
      this.back.clear();
      this.aim = hunter.position();
      this.last = act;
      this.ready[act - FIRST] = this.tickCount + USUAL[act - FIRST + 1];
      if (act == LETGO || act == BRING) {
         this.heavy = this.tickCount;
      }
      this.act(act);
   }

   /** Rests are a third shorter in the last phase; warnings are not. */
   private void rests(int gap) {
      this.done(this.phase() >= 3 ? gap * 2 / 3 : gap);
   }

   private void opens(int act, int ticks) {
      this.open = ticks;
      this.act(act);
   }

   // ---------------------------------------------------------------- the turns

   @Override
   protected void turning(ServerLevel level, int phase) {
      if (this.age == 1) {
         this.sound(SoundEvents.CHAIN_BREAK, 2.0F, 0.5F);
         this.clearFloor();
      }
      if (phase == 2 && (this.age == 18 || this.age == 26 || this.age == 34)) {
         this.sound(SoundEvents.WOODEN_TRAPDOOR_CLOSE, 2.4F, 0.5F);
      }
      if (this.age == (phase == 2 ? 36 : 50)) {
         circle(level, this.getX(), this.getY() + 0.2, this.getZ(), 6, GateS2Fight.AURORA, 40);
         for (ServerPlayer player : this.hunters(6.0)) {
            Fight.throwBack(player, this.getX(), this.getZ(), 5.0, 0.4);
         }
      }
   }

   // ---------------------------------------------------------------- his attacks

   @Override
   protected void strike(ServerLevel level, int act) {
      ServerPlayer hunter = this.nearest();
      switch (act) {
         case BROADSIDE -> this.broadside(level, hunter);
         case STOCK -> {
            if (this.age < 9 && hunter != null) {
               this.face(hunter.getX(), hunter.getZ(), 9.0F);
            }
            if (this.age == 1) {
               this.sound(SoundEvents.CHAIN_PLACE, 1.6F, 0.5F);
            }
            if (this.age == 15) {
               this.sound(SoundEvents.ANVIL_LAND, 1.0F, 0.8F);
               GateS2Mob.blow(this, 0, 4.0, 80.0F, 0.6F, 4.0, null);
            }
            if (this.age >= 34) {
               this.rests(20);
            }
         }
         case LETGO -> this.letGo(level, hunter);
         case CAST -> this.cast(level, hunter);
         case COLD -> this.cold(level, hunter);
         case HARD -> this.hard(level);
         case RUNNING -> {
            if (this.age == 1) {
               this.sound(SoundEvents.CHAIN_BREAK, 2.0F, 0.5F);
            }
            this.face(this.getX(), this.getZ() - 10, 6.0F);
            if (this.age == 30) {
               this.sound(SoundEvents.ANVIL_LAND, 2.0F, 0.5F);
            }
            int swells = this.phase() >= 3 || this.gate().red ? 3 : 2;
            if (this.age >= 30 && (this.age - 30) % 50 == 0 && (this.age - 30) / 50 < swells) {
               this.storm().swell(0.7F);
            }
            if (this.age >= 80) {
               // the rest of them come while he is at work again
               for (int i = 2; i < swells; i++) {
                  this.stage.after((i - 1) * 50, () -> {
                     if (this.isAlive()) {
                        this.storm().swell(0.7F);
                     }
                  });
               }
               this.rests(30);
            }
         }
         case WHEEL -> this.wheel(level, hunter);
         case HANDS -> this.hands(level, hunter);
         case BRING -> this.bring(level);
         case REACH -> {
            this.face(this.stage.world(0, 0, -14).x, this.stage.world(0, 0, -14).z, 12.0F);
            if (this.before - this.getHealth() > this.getMaxHealth() * 0.04F) {
               this.opens(HURT, 30);
            } else if (this.age >= 80) {
               this.rests(20);
            }
         }
         case SINK -> {
            this.getNavigation().stop();
            if (this.age % 5 == 0) {
               level.sendParticles(ParticleTypes.SPLASH, this.getX(), this.getY() + 0.2, this.getZ(), 30, 1.6, 0.1, 1.6, 0.2);
            }
            if (this.age >= 40) {
               this.act(UNDER);
            }
         }
         case UNDER -> this.beneath(level);
         case RISE -> {
            if (this.age == 1) {
               this.sound(SoundEvents.GENERIC_SPLASH, 3.0F, 0.4F);
            }
            if (this.age >= 40) {
               this.rests(20);
            }
         }
         case WAIT -> {
            // his footprints steam, from where he went down to where he stands
            if (this.went != null && this.age % 6 == 0) {
               Vec3 way = this.position().subtract(this.went);
               int steps = Math.max(1, (int)(way.horizontalDistance() / 3));
               for (int i = 0; i < 4; i++) {
                  double t = (this.age / 6 * 4 + i) % steps / (double)steps, x = this.stage.x(this.went.x + way.x * t), z = this.stage.z(this.went.z + way.z * t);
                  Vec3 at = this.stage.world(x, GateS2Sea.ground(this.gate(), x, z) + 0.1, z);
                  level.sendParticles(ParticleTypes.CLOUD, at.x, at.y, at.z, 3, 0.2, 0.02, 0.2, 0.01);
                  level.sendParticles(ParticleTypes.DRIPPING_WATER, at.x, at.y + 0.2, at.z, 4, 0.3, 0.02, 0.3, 0);
               }
            }
            if (this.gate().near(this.stage.x(this.getX()), this.stage.z(this.getZ()), 24)) {
               this.rests(20);
            }
         }
         default -> {
            // his anchor fast, on his face, reeling, bound: all are open for a while and end by themselves
            if (act == FAST && this.age % 20 == 10) {
               this.sound(SoundEvents.CHAIN_PLACE, 1.6F, 0.5F);
            }
            if (this.age >= Math.max(10, this.open)) {
               this.rests(act == FALLEN ? 20 : 12);
            }
         }
      }
   }

   private void broadside(ServerLevel level, ServerPlayer hunter) {
      if (this.age == 1) {
         this.sound(SoundEvents.CHAIN_BREAK, 1.6F, 0.6F);
      }
      if (this.age < 16 && hunter != null) {
         this.face(hunter.getX(), hunter.getZ(), 6.0F);
      }
      boolean again = this.phase() >= 2;
      if (this.age < 24) {
         if (this.age % 4 == 1) {
            GateS2Mob.arc(this, this.gate(), 7.5, 170.0F);
         }
         Vec3 drag = this.ahead(-3.0);
         level.sendParticles(ParticleTypes.ELECTRIC_SPARK, drag.x, drag.y + 0.1, drag.z, 3, 0.5, 0.05, 0.5, 0.1);
      }
      if (this.age == 25 || again && this.age == 47) {
         this.sound(SoundEvents.ANVIL_LAND, 2.0F, 0.5F);
         GateS2Mob.blow(this, 2.6, 7.5, 170.0F, this.age == 25 ? 1.3F : 0.9F, 7.0, null);
         if (this.turned) {
            this.opens(HURT, 40);
            return;
         }
      }
      if (again && this.age > 26 && this.age < 46 && this.age % 4 == 1) {
         GateS2Mob.arc(this, this.gate(), 7.5, 170.0F);
      }
      if (this.age >= (again ? 62 : 44)) {
         this.rests(28);
      }
   }

   private void letGo(ServerLevel level, ServerPlayer hunter) {
      if (this.age == 1) {
         this.sound(SoundEvents.CHAIN_BREAK, 2.0F, 0.6F);
         Vec3 at = this.aim;
         this.mark(at.x, at.y, at.z, 3.2, 27, 1.6F, GateS2Fight.ORANGE, () -> {
            for (ServerPlayer player : this.hunters(40.0)) {
               if (flat(at.x, at.z, player) < 3.2 && Math.abs(player.getY() - at.y) < 3) {
                  Wounds.add(player, Wounds.Kind.DENT, this, 1);
               }
            }
            level.playSound(null, at.x, at.y, at.z, SoundEvents.ANVIL_LAND, net.minecraft.sounds.SoundSource.HOSTILE, 3.0F, 0.5F);
         });
         this.thrown = this.stage.prop("anchor", this.stage.x(at.x), this.stage.y(at.y), this.stage.z(at.z), this.getYRot(), 4);
         this.thrown.passing(92);
      }
      if (this.aim != null) {
         this.face(this.aim.x, this.aim.z, 8.0F);
      }
      if (this.age >= 29) {
         this.opens(FAST, 60);
      }
   }

   private void cast(ServerLevel level, ServerPlayer hunter) {
      if (this.age == 1 || this.age == 12) {
         this.sound(SoundEvents.CHAIN_PLACE, 2.0F, 0.6F);
         this.flag(CAUGHT, false);
      }
      if (this.age < 18 && hunter != null) {
         this.face(hunter.getX(), hunter.getZ(), 8.0F);
      }
      if (this.age < 24 && this.age % 4 == 1) {
         Vec3 up = new Vec3(0, 0.2, 0);
         GateS2Mob.lane(this.gate(), this.position().add(up), this.ahead(18.0).add(up), 1.2, 1.5);
      }
      if (this.age == 25) {
         this.sound(SoundEvents.CHAIN_BREAK, 2.4F, 0.5F);
         ServerPlayer first = null;
         for (ServerPlayer player : GateS2Mob.before(this, 18.0, 1.2)) {
            if (first == null || player.distanceTo(this) < first.distanceTo(this)) {
               first = player;
            }
         }
         if (first != null) {
            boolean alone = this.gate().party == 1;
            if (GateS2Mob.land(this, first, 0.6F, 0)) {
               this.flag(CAUGHT, Holds.seize(this, first, alone ? 20 : 30, 4.0, 3.0, p -> Holds.toss(this, p, 9.0, this.power(alone ? 0.5F : 0.8F))));
            } else if (this.turned) {
               this.opens(HURT, 30);
               return;
            }
         }
      }
      if (this.age >= 64) {
         this.rests(24);
      }
   }

   private void cold(ServerLevel level, ServerPlayer hunter) {
      if (this.age == 1) {
         this.sound(SoundEvents.BREEZE_INHALE, 2.0F, 0.5F);
      }
      if (this.age < 14 && hunter != null) {
         this.face(hunter.getX(), hunter.getZ(), 7.0F);
      }
      if (this.age < 28 && this.age % 4 == 1) {
         Vec3 up = new Vec3(0, 0.2, 0), from = this.position().add(up);
         for (int k = -1; k <= 1; k += 2) {
            double a = Math.toRadians(this.getYRot() + k * 30);
            GateS2Mob.lane(this.gate(), from, from.add(-Math.sin(a) * 11, 0, Math.cos(a) * 11), 0.02, 1.5);
         }
         GateS2Mob.arc(this, this.gate(), 11.0, 60.0F);
      }
      if (this.age == 29) {
         this.sound(SoundEvents.PLAYER_HURT_FREEZE, 2.0F, 0.5F);
         double yaw = Math.toRadians(this.getYRot());
         for (int i = 1; i < 11; i++) {
            level.sendParticles(ParticleTypes.SNOWFLAKE, this.getX() - Math.sin(yaw) * i, this.getY() + 1.4, this.getZ() + Math.cos(yaw) * i, 10, i * 0.22, 0.7, i * 0.22, 0.06);
         }
         for (ServerPlayer player : this.hunters(16.0)) {
            if (flat(this.getX(), this.getZ(), player) < 11.3 && (this.off(player) < 30 || flat(this.getX(), this.getZ(), player) < 1) && Math.abs(player.getY() - this.getY()) < 5 && this.burnt(player, 0.5F)) {
               this.storm().frost(player, this, 2);
            }
         }
         // let him make you ground
         this.storm().freeze(this.stage.x(this.getX()), this.stage.z(this.getZ()), this.getYRot(), 11.0, 30.0);
      }
      if (this.age >= 54) {
         this.rests(24);
      }
   }

   /** The deck tilts: a steady push, and three spars roll down it. */
   private void hard(ServerLevel level) {
      if (this.age == 1) {
         this.flag(WEST, this.random.nextBoolean());
      }
      int dir = this.flag(WEST) ? -1 : 1;
      if (this.age == 6 || this.age == 16) {
         this.sound(SoundEvents.WOODEN_TRAPDOOR_CLOSE, 2.6F, 0.4F);
      }
      if (this.age < 30 && this.age % 6 == 0) {
         for (int i = 0; i < 9; i++) {
            Vec3 at = this.stage.world((i % 3 - 1) * 14 + this.random.nextInt(6), 0.2, GateS2Ground.LEE_Z + (i / 3 - 1) * 14 + this.random.nextInt(6));
            Vec3 up = new Vec3(dir * 3, 0, 0);
            GateS2Mob.lane(this.gate(), at, at.add(up), 0.02, 1.2);
            level.sendParticles(ParticleTypes.SNOWFLAKE, at.x, at.y, at.z, 0, dir * 0.4, 0.02, 0, 1.0);
         }
      }
      if (this.age == 30 || this.age == 46 || this.age == 62) {
         double z = GateS2Ground.LEE_Z + (this.aim == null ? 0 : Math.clamp(this.stage.z(this.aim.z) - GateS2Ground.LEE_Z, -16, 16)) + (this.age == 30 ? 0 : this.age == 46 ? 7 : -7);
         this.storm().spar(Math.clamp(z, GateS2Ground.LEE_Z - 22, GateS2Ground.LEE_Z + 22), dir);
      }
      if (this.age > 30 && this.age <= 90) {
         if (this.age % 2 == 0) {
            for (ServerPlayer player : this.gate().hunters()) {
               double x = this.stage.x(player.getX()), z = this.stage.z(player.getZ()) - GateS2Ground.LEE_Z;
               if (player.onGround() && Math.hypot(x, z) < 29.5 && this.stage.y(player.getY()) < 1.5) {
                  slide(player, dir * 0.09);
               }
            }
         }
         this.setDeltaMovement(this.getDeltaMovement().add(dir * 0.02, 0, 0));
      }
      if (this.age == 91) {
         this.opens(HURT, 40);
      }
   }

   /** Adds to a hunter's own speed on their own machine, whatever it is: the game has only this one message that does so. It shows as a puff of blown snow. */
   private static void slide(ServerPlayer player, double push) {
      player.connection.send(new ClientboundExplodePacket(player.getX(), player.getY() + 0.1, player.getZ(), 0.1F, List.of(), new Vec3(push, 0, 0), Explosion.BlockInteraction.KEEP, ParticleTypes.SNOWFLAKE,
         ParticleTypes.SNOWFLAKE, SoundEvents.EMPTY));
   }

   /** Where the wheel is on its bow, from his feet: ahead and to the side. Its art follows the same line. */
   public static double[] bow(double t, int side) {
      double a = Math.PI * 2 * Math.clamp(t, 0, 1);
      return new double[]{7 - 7 * Math.cos(a), side * 5.5 * Math.sin(a)};
   }

   private void wheel(ServerLevel level, ServerPlayer hunter) {
      int side = this.flag(WEST) ? -1 : 1;
      if (this.age == 1) {
         this.flag(WEST, this.random.nextBoolean());
         this.sound(SoundEvents.WOODEN_TRAPDOOR_OPEN, 2.0F, 0.6F);
         return;
      }
      if (this.age < 14 && hunter != null) {
         this.face(hunter.getX(), hunter.getZ(), 8.0F);
      }
      double yaw = Math.toRadians(this.getYRot());
      if (this.age < 26) {
         if (this.age >= 12 && this.age % 4 == 1) {
            for (int i = 0; i <= 22; i++) {
               Vec3 p = this.along(yaw, bow(i / 22.0, side));
               GateS2Mob.ring(this.gate(), p.x, p.y + 0.2, p.z, 1.0, 2);
            }
         }
         return;
      }
      if (this.age == 26) {
         this.flag(NO_WHEEL, true);
         this.rolled = this.stage.prop("wheel", this.stage.x(this.getX()), this.stage.y(this.getY()), this.stage.z(this.getZ()), this.getYRot(), side > 0 ? 1 : 2);
         this.sound(SoundEvents.WOODEN_TRAPDOOR_CLOSE, 2.4F, 0.6F);
      }
      double t = (this.age - 26) / 60.0;
      Vec3 at = this.along(yaw, bow(t, side));
      if (this.age % 8 == 0) {
         level.playSound(null, at.x, at.y, at.z, SoundEvents.WOODEN_TRAPDOOR_CLOSE, net.minecraft.sounds.SoundSource.HOSTILE, 1.2F, 0.8F);
      }
      for (ServerPlayer player : this.hunters(22.0)) {
         if (flat(at.x, at.z, player) < 1.3 && Math.abs(player.getY() - at.y) < 3 && (t < 0.5 ? this.struck : this.back).add(player.getUUID())) {
            this.turned = false;
            if (GateS2Mob.land(this, player, 0.8F, 3.0)) {
               Wounds.add(player, Wounds.Kind.BLEED, this, 1);
            } else if (this.turned) {
               // back into him
               this.sound(SoundEvents.WOOD_BREAK, 2.0F, 0.6F);
               this.opens(HURT, 60);
               return;
            }
         }
      }
      if (this.age >= 86) {
         this.rests(24);
      }
   }

   private Vec3 along(double yaw, double[] p) {
      return this.position().add(-Math.sin(yaw) * p[0] + Math.cos(yaw) * p[1], 0, Math.cos(yaw) * p[0] + Math.sin(yaw) * p[1]);
   }

   private void hands(ServerLevel level, ServerPlayer hunter) {
      if (this.age == 1) {
         this.hauling.clear();
         for (GateS2Crew.Stillhand hand : level.getEntitiesOfClass(GateS2Crew.Stillhand.class, this.getBoundingBox().inflate(26.0))) {
            if (hand.isAlive() && hand.act() == REST && this.hauling.size() < 2) {
               this.hauling.add(hand);
            }
         }
         if (this.hauling.size() < 2) {
            this.hauling.clear();
         }
         double hx = this.stage.x(this.aim.x), hz = this.stage.z(this.aim.z) - GateS2Ground.LEE_Z, far = Math.hypot(hx, hz);
         if (far > 25) {
            this.aim = this.stage.world(hx / far * 25, 0, GateS2Ground.LEE_Z + hz / far * 25);
         }
         Vec3 to = this.aim.subtract(this.position()).multiply(1, 0, 1).normalize();
         int k = -1;
         for (GateS2Crew.Stillhand hand : this.hauling) {
            Vec3 at = this.aim.add(to.x * 2 + to.z * 3 * k, 0, to.z * 2 - to.x * 3 * k);
            hand.act(GateS2Crew.Stillhand.HAUL);
            hand.getNavigation().moveTo(at.x, at.y, at.z, 1.9);
            k = 1;
         }
         this.sound(SoundEvents.CHAIN_BREAK, 2.4F, 0.5F);
      }
      this.face(this.aim.x, this.aim.z, 10.0F);
      double wide = this.hauling.isEmpty() ? 3.4 : 4.0;
      if (this.age < 36) {
         if (this.age % 3 == 1) {
            GateS2Mob.ring(this.gate(), this.aim.x, this.aim.y + 0.2, this.aim.z, wide, 24);
         }
         if (this.hauling.stream().anyMatch(hand -> !hand.isAlive())) {
            // one of the two let go
            this.hauling.forEach(hand -> {
               if (hand.isAlive()) {
                  hand.rest(30);
               }
            });
            this.sound(SoundEvents.CHAIN_BREAK, 2.0F, 0.8F);
            this.setDeltaMovement(this.ahead(0.3).subtract(this.position()));
            this.opens(FALLEN, 80);
            return;
         }
      }
      if (this.age == 25) {
         Vec3 to = this.aim.subtract(this.position());
         Fight.fling(this, this.aim, Math.max(0.3, to.horizontalDistance() / 11.0));
      }
      if (this.age == 37) {
         this.teleportTo(this.aim.x, Math.max(this.aim.y, this.stage.world(0, 0, 0).y), this.aim.z);
         this.setDeltaMovement(Vec3.ZERO);
         this.sound(SoundEvents.GENERIC_EXPLODE.value(), 1.6F, 0.6F);
         Fx.shards(level, this.aim.x, this.aim.y + 0.5, this.aim.z, 40, 2.2, 0.4, 0xDDF2FF);
         Fight.burst(this, this.aim.x, this.aim.y, this.aim.z, wide, this.power(1.5F), 7.0);
         this.hauling.forEach(hand -> {
            if (hand.isAlive()) {
               hand.rest(20);
            }
         });
         this.opens(HURT, 40);
      }
   }

   /** Down with the lip: orange over the north strip and nine rings about him. Nothing falls at his own feet. */
   private void bring(ServerLevel level) {
      if (this.age == 1) {
         this.sound(SoundEvents.CHAIN_BREAK, 3.0F, 0.4F);
         this.aim = this.position();
         for (int i = 0; i < 9; i++) {
            double a = i * 2.39996 + this.random.nextDouble() * 0.5, r = 6.5 + 7.4 * Math.sqrt((i + 0.5) / 9), x = this.stage.x(this.getX()) + Math.cos(a) * r, z = this.stage.z(this.getZ()) + Math.sin(a) * r;
            if (Math.hypot(x, z - GateS2Ground.LEE_Z) > 29) {
               continue;
            }
            Vec3 to = this.stage.world(x, 0, z), from = this.stage.world(x, 26, -66);
            this.mark(to.x, to.y, to.z, 2.4, 43, 1.6F, GateS2Fight.ORANGE, null);
            int flight = (int)Math.ceil(Math.max(6.0, to.subtract(from).horizontalDistance() / 1.1));
            this.stage.after(Math.max(1, 43 - flight), () -> {
               if (this.isAlive()) {
                  Fight.hurl(this, from, to, Blocks.BLUE_ICE.defaultBlockState(), 2.2F, 0.0F, 0.0);
               }
            });
         }
      }
      this.face(this.getX(), this.getZ() - 10, 8.0F);
      if (this.age == 16) {
         this.sound(SoundEvents.GLASS_BREAK, 3.0F, 0.4F);
      }
      if (this.age < 44 && this.age % 4 == 1) {
         for (int i = 0; i < 3; i++) {
            double z = -63 + i * 5, wide = Math.sqrt(Math.max(0, 900 - (z - GateS2Ground.LEE_Z) * (z - GateS2Ground.LEE_Z)));
            GateS2Mob.lane(this.gate(), this.stage.world(-wide, 0.2, z), this.stage.world(wide, 0.2, z), 0.4, 1.6);
         }
      }
      if (this.age == 45) {
         this.sound(SoundEvents.GENERIC_EXPLODE.value(), 2.4F, 0.5F);
         this.stage.prop("spill", 0, 0, -62, 0, 0).passing(50);
         for (ServerPlayer player : this.gate().hunters()) {
            double x = this.stage.x(player.getX()), z = this.stage.z(player.getZ());
            if (z < -52 && Math.hypot(x, z - GateS2Ground.LEE_Z) < 30 && flat(this.getX(), this.getZ(), player) > 3 && this.burnt(player, 1.6F)) {
               Fight.throwBack(player, player.getX(), player.getZ() - 1, 6.0, 0.5);
            }
         }
         this.opens(BOUND, 70);
      }
   }

   private void beneath(ServerLevel level) {
      this.getNavigation().stop();
      this.setDeltaMovement(Vec3.ZERO);
      if (this.age < this.sinks || this.gate().hunters().isEmpty() && this.phase() < 3) {
         return;
      }
      if (this.age == this.sinks || this.aim == null || !this.back.isEmpty()) {
         this.back.clear();
         double[] at = this.place();
         this.homeward = false;
         this.gate().move(this, at[0], GateS2Sea.ground(this.gate(), at[0], at[1]), at[1]);
         if (this.phase() >= 3) {
            this.setYRot(180);
            this.act(WAIT);
            return;
         }
         this.sinks = this.age;
         this.stage.prop("depth", at[0], GateS2Sea.ground(this.gate(), at[0], at[1]), at[1], 0, 0).passing(44);
         this.sound(SoundEvents.CHAIN_BREAK, 2.0F, 0.4F);
         this.markExactly(this.getX(), this.getY(), this.getZ(), 3.0, 40, 0.8F, GateS2Fight.ORANGE, null);
      }
      if (this.age >= this.sinks + 40) {
         this.act(RISE);
      }
   }

   @Override
   public void die(DamageSource source) {
      Holds.drop(this);
      this.clearFloor();
      if (this.thrown != null) {
         this.thrown.discard();
      }
      if (this.rolled != null) {
         this.rolled.discard();
      }
      super.die(source);
   }
}
