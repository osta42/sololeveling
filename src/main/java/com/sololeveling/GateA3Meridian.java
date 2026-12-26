package com.sololeveling;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Meridian, the Hourkeeper: the Lord of gate a3. Section 11 of docs/gates/a3-unspent-hour.md. His hands strike on the
 * tick; what he does with sand falls between. When a phase is spent he turns the glass over ({@link GateA3Sand#turn}).
 */
public final class GateA3Meridian extends GateLord {
   public static final int QUARTER = FIRST, STRIKE = FIRST + 1, THROW = FIRST + 2, SANDSTEP = FIRST + 3, CROWN = FIRST + 4, DRAW = FIRST + 5, STOPPED = FIRST + 6, LAST_HOUR = FIRST + 7,
      THIRD = FIRST + 8;
   /** He lies open: his guard is down; the hour hand is stuck; he fetches the other; he kneels; he shapes himself out of sand. */
   public static final int OPEN = FIRST + 9, STUCK = FIRST + 10, FETCH = FIRST + 11, KNEEL = FIRST + 12, SHAPE = FIRST + 13;
   /** A hunt: he has gone under and comes up elsewhere. */
   public static final int AWAY = FIRST + 14;
   /** Flags: the minute hand is not in his hand; he is under the sand; he holds someone. */
   public static final int THROWN = 1, UNDER = 2, HOLDING = 3;
   /** The Last Hour: his strokes begin, one each so many ticks. */
   public static final int TOLL = 40, STROKE = 10;

   private final int[] ready = new int[32];
   private int openFor, parries, hits, last = -1, before = -1, want = -1;
   private boolean buried, held, toMiddle, third;
   private int middleFor;
   private double side = 1;
   private FloorProp hand, glass;
   private double throwLength;
   private Vec3 to;
   private float yaw;
   private int step, waited;
   private int lonely;
   private int visit, visitFrom, comes;
   private float visitHealth;

   GateA3Meridian(EntityType<? extends GateA3Meridian> type, Level level) {
      super(type, level, BossEvent.BossBarColor.YELLOW);
   }

   @Override
   public String shape() {
      return "meridian";
   }

   @Override
   public float scale() {
      return 1.3F;
   }

   @Override
   protected boolean kicks() {
      return false;
   }

   @Override
   protected int dying() {
      return 60;
   }

   // ---------------------------------------------------------------- the clock

   private GateStage gate() {
      return this.stage instanceof GateStage gate ? gate : null;
   }

   private GateA3Sand sand() {
      GateStage gate = this.gate();
      return gate == null ? null : GateA3Sand.of(gate);
   }

   private int clock() {
      return this.stage != null ? this.stage.age : (int)this.level().getGameTime();
   }

   private boolean due(int from) {
      return (this.clock() + from) % 20 == 0;
   }

   private boolean between(int from) {
      int at = (this.clock() + from) % 20;
      return at > 4 && at < 16;
   }

   private boolean ready(int act) {
      return this.tickCount >= this.ready[act - FIRST];
   }

   private void rest(int act, int ticks) {
      this.ready[act - FIRST] = this.tickCount + ticks;
   }

   private double mx() {
      return this.stage == null ? this.getX() - this.home.getX() - .5 : this.stage.x(this.getX());
   }

   private double mz() {
      return this.stage == null ? this.getZ() - this.home.getZ() - .5 : this.stage.z(this.getZ());
   }

   private float share() {
      return this.getHealth() / this.getMaxHealth();
   }

   private boolean red() {
      return this.gate() != null && this.gate().red;
   }

   // ---------------------------------------------------------------- for the place

   void warn(double x, double y, double z, double radius, int ticks, float power, Runnable then) {
      this.markExactly(x, y, z, radius, ticks, power, GateA3Sand.SAND, then);
      if (this.stage != null) {
         GateA3Sand sand = this.sand();
         int now = sand.era;
         for (int k = 1; k < ticks; k += 4) {
            this.stage.after(k, () -> {
               if (now == sand.era && this.level() instanceof ServerLevel level) {
                  GateA3Creature.ring(level, x, y + .12, z, radius + .3, GateA3Sand.DARK, (int)(radius * 6) + 4);
               }
            });
         }
      }
   }

   boolean burn(ServerPlayer player, float power) {
      return this.burnt(player, power);
   }

   ServerPlayer quarry() {
      return this.nearest();
   }

   /** A pillar of his own ceiling has come down on him. */
   void struck() {
      if (this.act() == TURN || this.act() == WAKE) {
         return;
      }
      this.setHealth(Math.max(1, this.getHealth() - this.getMaxHealth() * .02F));
      this.letGo();
      this.sound(SoundEvents.ANVIL_LAND, 1.4F, .6F);
      this.lie(OPEN, 30);
   }

   /** The hill has slipped over him: a hand that is stuck is stuck for longer. */
   void bury() {
      if (this.act() == STUCK && !this.buried) {
         this.buried = true;
         this.openFor += 25;
         this.sound(SoundEvents.SAND_BREAK, 1.6F, .5F);
      }
   }

   /** Everything he has out comes back to him: the hand, the dial, whom he holds. */
   private void letGo() {
      Holds.drop(this);
      this.flag(HOLDING, false);
      this.flag(THROWN, false);
      this.flag(UNDER, false);
      this.want = -1;
      this.toMiddle = false;
      if (this.hand != null) {
         this.hand.discard();
         this.hand = null;
      }
      if (this.glass != null) {
         this.glass.discard();
         this.glass = null;
      }
   }

   private void lie(int act, int ticks) {
      this.openFor = ticks;
      this.buried = false;
      this.want = -1;
      this.act(act);
   }

   private void over(int act, int rest, int gap) {
      this.rest(act, rest);
      this.before = this.last;
      this.last = act;
      this.side = this.random.nextBoolean() ? 1 : -1;
      this.want = -1;
      this.done(gap);
   }

   // ---------------------------------------------------------------- rising, hurting

   @Override
   protected void woken(ServerLevel level) {
      this.sound(SoundEvents.SAND_FALL, 3.0F, .5F);
      this.sound(SoundEvents.BELL_RESONATE, 2.0F, .6F);
      GateA3Sand sand = this.sand();
      if (sand != null) {
         sand.unmask();
      }
      this.visitFrom = this.tickCount;
      this.visitHealth = this.getHealth();
   }

   @Override
   protected boolean untouched(DamageSource source) {
      return this.flag(UNDER) || this.act() == AWAY || this.act() == THIRD || super.untouched(source);
   }

   private static boolean open(int act) {
      return act >= OPEN && act <= SHAPE;
   }

   @Override
   protected boolean canReel() {
      int act = this.act();
      return super.canReel() && !open(act) && act != LAST_HOUR && act != THIRD && act != AWAY && act != SANDSTEP;
   }

   @Override
   public boolean hurt(DamageSource source, float amount) {
      int act = this.act();
      float more = act == KNEEL ? 1.3F : act == CROWN && this.age > 26 ? 1.25F : 1.0F;
      boolean hit = super.hurt(source, amount * more);
      if (hit && !this.level().isClientSide && act == DRAW && this.act() == DRAW && this.age > 10 && source.getEntity() instanceof ServerPlayer && ++this.hits >= 3) {
         this.sound(SoundEvents.GLASS_BREAK, 1.6F, .7F);
         this.rest(DRAW, 220);
         this.before = this.last;
         this.last = DRAW;
         this.lie(OPEN, 50);
      }
      return hit;
   }

   @Override
   protected void parried(ServerPlayer player) {
      this.parries++;
   }

   @Override
   public void die(DamageSource source) {
      this.letGo();
      super.die(source);
   }

   @Override
   protected void always(ServerLevel level) {
      super.always(level);
      GateA3Sand sand = this.sand();
      if (sand == null || this.act() == SLEEP || this.act() == WAKE || !this.isAlive()) {
         return;
      }
      GateStage gate = this.gate();
      switch (this.phase()) {
         case 1 -> {
            if (sand.state == GateA3Sand.UPRIGHT && gate.clear != GateRoll.Clear.HUNT) {
               sand.hill(gate, this);
            }
         }
         case 2 -> {
            if (sand.state == GateA3Sand.OVER) {
               sand.bowl(gate, this, Math.clamp((2 / 3F - this.share()) * 3, 0, 1));
               if (gate.y(this.getY()) < 105) {
                  // he cannot fall out of his own glass
                  double r = Math.max(.1, Math.hypot(this.mx(), this.mz()));
                  gate.move(this, this.mx() / r * 38, 121, this.mz() / r * 38);
                  this.setDeltaMovement(Vec3.ZERO);
               }
            }
         }
         default -> {
            if (sand.state == GateA3Sand.BARE) {
               sand.dial(gate, this, Math.clamp(this.share() * 3, 0, 1));
            }
         }
      }
   }

   // ---------------------------------------------------------------- choosing

   @Override
   protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
      GateStage gate = this.gate();
      if (this.phase() == 3 && this.red() && !this.third && this.share() < .15F) {
         this.third = true;
         this.want = -1;
         this.act(THIRD);
         return;
      }
      if (this.phase() == 1 && gate != null && gate.clear == GateRoll.Clear.HUNT && this.leaves(distance)) {
         this.want = -1;
         this.act(AWAY);
         return;
      }
      this.lonely = this.hunters(12).isEmpty() ? this.lonely + 1 : 0;
      if (this.phase() == 3 && this.gap <= 0 && this.share() < .25F && this.ready(LAST_HOUR)) {
         GateA3Sand sand = this.sand();
         if (sand != null && sand.heaps.size() < 2) {
            sand.hurry(gate);
         } else {
            this.toMiddle = true;
         }
      }
      if (this.toMiddle) {
         double x = this.mx(), z = this.mz();
         if (Math.hypot(x, z) > 1 && ++this.middleFor < 100) {
            this.glide(-x, -z, .3);
            this.face(this.getX() - x, this.getZ() - z, 12);
         } else if (this.due(TOLL)) {
            if (gate != null && Math.hypot(x, z) > 1) {
               gate.move(this, 0, 0, 0);
            }
            this.toMiddle = false;
            this.middleFor = 0;
            this.act(LAST_HOUR);
         }
         return;
      }
      if (this.gap <= 0 && this.want < 0) {
         this.want = this.choose(hunter, distance);
      }
      if (this.want >= 0) {
         boolean now = switch (this.want) {
            case QUARTER -> distance < 6.8 && this.due(14);
            case STRIKE -> distance < 7.6 && this.due(24);
            case THROW -> this.due(18);
            case SANDSTEP -> this.between(44);
            case CROWN -> this.due(26);
            case STOPPED -> distance < 6.6 && this.due(22);
            default -> true;
         };
         if (now) {
            this.act(this.want);
            this.want = -1;
            return;
         }
         if (this.tickCount % 60 == 0) {
            this.want = -1;
         }
      }
      this.wander(gate, hunter, distance);
   }

   private int choose(ServerPlayer hunter, double distance) {
      int[] all = switch (this.phase()) {
         case 1 -> new int[]{QUARTER, STRIKE, THROW, SANDSTEP};
         case 2 -> new int[]{QUARTER, THROW, CROWN, DRAW};
         default -> new int[]{QUARTER, STRIKE, SANDSTEP, CROWN, STOPPED};
      };
      List<Integer> can = new ArrayList<>();
      for (int act : all) {
         if (!this.ready(act) || act == this.last && act == this.before) {
            continue;
         }
         int weight = switch (act) {
            case QUARTER -> distance < 9 ? 4 : 1;
            case STRIKE -> distance < 9 ? 3 : 0;
            case THROW -> distance > 6 && distance < 25 ? 3 : 0;
            case SANDSTEP -> this.phase() == 3 && this.rises(hunter) == null ? 0 : distance > 12 ? 4 : 2;
            case CROWN -> distance < 11 ? 2 : 0;
            case DRAW -> 3;
            default -> distance < 9 && Holds.can(hunter) ? 3 : 0;
         };
         for (int k = 0; k < weight; k++) {
            can.add(act);
         }
      }
      return can.isEmpty() ? -1 : can.get(this.random.nextInt(can.size()));
   }

   /** He glides: five to seven from the one he fights, and after each attack a quarter round them. */
   private void wander(GateStage gate, ServerPlayer hunter, double distance) {
      this.face(hunter.getX(), hunter.getZ(), 10);
      if (gate != null && gate.clear == GateRoll.Clear.HOLD && this.lonely > 160 && this.phase() != 2) {
         var at = gate.gate.anchor(gate.arrangement);
         Vec3 to = gate.world(at.getX(), at.getY(), at.getZ());
         if (Math.hypot(to.x - this.getX(), to.z - this.getZ()) > 2.4) {
            this.glide(to.x - this.getX(), to.z - this.getZ(), .21);
         }
         return;
      }
      if (this.phase() == 1 && gate != null && gate.clear == GateRoll.Clear.HUNT) {
         // out among the ruins he needs his way found for him
         if (distance > 6.5) {
            this.stalk(hunter, 6, 1.0);
         } else {
            this.getNavigation().stop();
         }
         return;
      }
      double a = Math.atan2(this.getZ() - hunter.getZ(), this.getX() - hunter.getX());
      double far = this.want == QUARTER || this.want == STRIKE || this.want == STOPPED ? 4.6 : 6;
      a += this.side * (this.gap > 0 ? .7 : .25);
      double x = hunter.getX() + Math.cos(a) * far, z = hunter.getZ() + Math.sin(a) * far;
      if (gate != null) {
         double gx = gate.x(x), gz = gate.z(z);
         double cz = this.phase() == 1 ? GateA3Glass.COURT_Z : 0, r = Math.hypot(gx, gz - cz);
         double least = this.phase() == 2 ? 24 : 0, most = this.phase() == 1 ? 18.5 : this.phase() == 2 ? 40 : 33;
         if (r > most || r < least) {
            double k = (r > most ? most : least) / Math.max(.1, r);
            gx *= k;
            gz = cz + (gz - cz) * k;
         }
         if (this.phase() == 2) {
            // round the crater, not across it
            double mine = Math.atan2(this.mz(), this.mx()), his = Math.atan2(gz, gx), turn = net.minecraft.util.Mth.wrapDegrees(Math.toDegrees(his - mine));
            if (Math.abs(turn) > 35) {
               double b = mine + Math.toRadians(Math.signum(turn) * 25), radius = Math.clamp(Math.hypot(this.mx(), this.mz()), 28, 39);
               gx = Math.cos(b) * radius;
               gz = Math.sin(b) * radius;
            }
         }
         Vec3 at = gate.world(gx, 0, gz);
         x = at.x;
         z = at.z;
      }
      double dx = x - this.getX(), dz = z - this.getZ(), d = Math.hypot(dx, dz);
      if (d > .6) {
         this.glide(dx, dz, distance > 12 ? .3 : .21);
      }
   }

   private void glide(double x, double z, double speed) {
      double d = Math.hypot(x, z);
      if (d < .05) {
         return;
      }
      if (this.horizontalCollision && this.tickCount % 20 < 10) {
         // slides along what stands in his way
         double t = x;
         x = -z * this.side;
         z = t * this.side;
      }
      double v = Math.min(speed, d);
      this.setDeltaMovement(x / d * v, this.getDeltaMovement().y, z / d * v);
   }

   // ---------------------------------------------------------------- the hunt

   private boolean leaves(double distance) {
      boolean out = this.tickCount - this.visitFrom > 500 || this.visitHealth - this.getHealth() > this.getMaxHealth() * .1F || distance > 20;
      return out && this.tickCount - this.visit > 360 && this.gap <= 0;
   }

   /** Somewhere seven blocks beside a hunter who is not already fighting one of the great ones. */
   private Vec3 beside(ServerLevel level) {
      List<ServerPlayer> all = new ArrayList<>(this.stage.hunters());
      all.removeIf(p -> !level.getEntitiesOfClass(GateA3Creature.class, p.getBoundingBox().inflate(14), m -> m.isAlive() && !m.asleep() && (m instanceof GateA3Creatures.OldPendulum
         || m instanceof GateA3Creatures.Unwinder)).isEmpty());
      if (all.isEmpty()) {
         return null;
      }
      ServerPlayer who = all.get(this.random.nextInt(all.size()));
      double from = this.random.nextDouble() * Math.PI * 2;
      for (int k = 0; k < 12; k++) {
         double x = who.getX() + Math.cos(from + k * .5236) * 7, z = who.getZ() + Math.sin(from + k * .5236) * 7, y = GateA3Creature.ground(level, x, who.getY(), z, 5);
         if (!Double.isNaN(y) && level.noCollision(this, this.getDimensions(net.minecraft.world.entity.Pose.STANDING).makeBoundingBox(x, y + .1, z).deflate(.2))) {
            this.prey(who);
            return new Vec3(x, y, z);
         }
      }
      return null;
   }

   private void away(ServerLevel level) {
      if (this.age == 1) {
         this.letGo();
         this.to = null;
         this.comes = 80 + this.random.nextInt(60);
         this.visit = this.tickCount;
         this.sound(SoundEvents.SAND_BREAK, 2.0F, .5F);
      }
      this.setDeltaMovement(0, this.getDeltaMovement().y, 0);
      if (this.age == 20) {
         this.flag(UNDER, true);
      }
      if (this.age >= this.comes && this.to == null && this.between(30)) {
         this.to = this.beside(level);
         if (this.to == null) {
            this.comes = this.age + 20;
            return;
         }
         this.comes = this.age;
         this.sand().fall(this.gate(), this.stage.x(this.to.x), this.stage.y(this.to.y), this.stage.z(this.to.z), 50);
      }
      if (this.to != null) {
         if (this.age % 3 == 0) {
            GateA3Creature.ring(level, this.to.x, this.to.y + .15, this.to.z, 2.4, GateA3Sand.SAND, 18);
         }
         if (this.age >= this.comes + 30) {
            this.gate().move(this, this.stage.x(this.to.x), this.stage.y(this.to.y), this.stage.z(this.to.z));
            this.flag(UNDER, false);
            this.visitFrom = this.visit = this.tickCount;
            this.visitHealth = this.getHealth();
            this.sound(SoundEvents.BELL_RESONATE, 2.0F, .7F);
            this.lie(SHAPE, 24);
         }
      }
   }

   // ---------------------------------------------------------------- his attacks

   /** A blow of one of his hands at all before him, on whom it lands. */
   private List<ServerPlayer> cut(double reach, float arc, float power) {
      List<ServerPlayer> hit = new ArrayList<>();
      for (ServerPlayer one : this.hunters(reach + 4)) {
         if (flat(this.getX(), this.getZ(), one) <= reach + .4 && this.off(one) <= arc / 2 && Math.abs(one.getY() - this.getY()) < 5
            && Fight.hurt(one, this.damageSources().mobAttack(this), this.power(power))) {
            Fight.throwBack(one, this.getX(), this.getZ(), 4, .36);
            hit.add(one);
         }
      }
      return hit;
   }

   private void outline(ServerLevel level, double length, double wide, int until) {
      if (this.age < until && this.age % 4 == 1) {
         Vec3 way = GateA3Creature.way(this.getYRot());
         GateA3Creature.lane(level, this.position(), way.x, way.z, length, wide, GateA3Sand.BRONZE);
      }
   }

   @Override
   protected void strike(ServerLevel level, int act) {
      ServerPlayer hunter = this.nearest();
      switch (act) {
         case QUARTER -> this.quarter(hunter);
         case STRIKE -> this.hour(level, hunter);
         case THROW -> this.lost(level, hunter);
         case SANDSTEP -> this.sandstep(level, hunter);
         case CROWN -> this.crown(level);
         case DRAW -> this.draw(level);
         case STOPPED -> this.stopped(level, hunter);
         case LAST_HOUR -> this.lastHour(level);
         case THIRD -> this.thirdTurn();
         case AWAY -> this.away(level);
         case OPEN, STUCK, FETCH, KNEEL, SHAPE -> {
            this.setDeltaMovement(0, this.getDeltaMovement().y, 0);
            if (act == FETCH && this.age == this.openFor - 6) {
               this.flag(THROWN, false);
               this.sound(SoundEvents.TRIDENT_RETURN, 1.2F, .8F);
            }
            if (this.age >= this.openFor) {
               this.flag(THROWN, false);
               this.done(16);
            }
         }
         default -> this.done(20);
      }
   }

   /** 1. The minute hand across, the hour hand back. */
   private void quarter(ServerPlayer hunter) {
      if (this.age == 1) {
         this.parries = 0;
         this.sound(SoundEvents.TRIDENT_THROW.value(), 1.2F, .7F);
      }
      if (hunter != null && (this.age < 10 || this.age > 16 && this.age < 28)) {
         this.face(hunter.getX(), hunter.getZ(), 9);
      }
      if (this.age == 14) {
         this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.8F, .6F);
         this.cut(7, 110, .6F);
      }
      if (this.age == 24) {
         this.sound(SoundEvents.TRIDENT_THROW.value(), 1.2F, .55F);
      }
      if (this.age == 34) {
         this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.8F, .45F);
         this.cut(7, 110, .7F).forEach(one -> Wounds.add(one, Wounds.Kind.BLEED, this, 1));
      }
      if (this.act() == QUARTER && this.age >= 40) {
         if (this.parries >= 2) {
            this.over(QUARTER, 80, 0);
            this.lie(OPEN, 40);
         } else {
            this.over(QUARTER, 40, 24);
         }
      }
   }

   /** 2. The hour hand down from twelve. Who is not there has him for a while. */
   private void hour(ServerLevel level, ServerPlayer hunter) {
      if (this.age == 1) {
         this.parries = 0;
         this.sound(SoundEvents.BELL_RESONATE, 2.0F, .7F);
      }
      if (hunter != null && this.age < 14) {
         this.face(hunter.getX(), hunter.getZ(), 8);
      }
      this.outline(level, 8, 2.6, 24);
      if (this.age != 24) {
         return;
      }
      this.sound(SoundEvents.BELL_BLOCK, 2.4F, .5F);
      this.sound(SoundEvents.MACE_SMASH_GROUND_HEAVY, 1.6F, .8F);
      Vec3 way = GateA3Creature.way(this.getYRot());
      boolean hit = false;
      for (ServerPlayer one : GateA3Creature.inLane(this, this.hunters(12), way, 8, 2.6)) {
         if (Fight.hurt(one, this.damageSources().mobAttack(this), this.power(1.5F))) {
            Fight.throwBack(one, this.getX(), this.getZ(), 7, .4);
            hit = true;
         }
      }
      GateA3Sand sand = this.sand();
      boolean split = false;
      if (sand != null && this.phase() == 3) {
         for (double d = 2; d <= 8 && !split; d += 2) {
            GateA3Sand.Heap heap = sand.heapAt(this.mx() + way.x * d, this.mz() + way.z * d, 3.6);
            if (heap != null) {
               split = true;
               sand.split(this.gate(), heap);
               double from = this.random.nextDouble() * 6.28;
               for (int k = 0; k < 5; k++) {
                  double a = from + k * 1.257, r = 4 + this.random.nextDouble() * 3;
                  Vec3 at = this.stage.world(GateA3Sand.hourX(heap.hour(), 26) + Math.cos(a) * r, 0, GateA3Sand.hourZ(heap.hour(), 26) + Math.sin(a) * r);
                  this.warn(at.x, at.y, at.z, 1.2, GateA3Sand.offBeat(this.stage, 24), .6F, null);
               }
            }
         }
      }
      this.over(STRIKE, 60, 0);
      if (!hit || this.parries > 0) {
         this.lie(STUCK, 50 + (split ? 25 : 0));
      } else {
         this.done(30);
      }
   }

   /** 3. The minute hand, thrown; it stands for two ticks of the clock and comes back the same way. */
   private void lost(ServerLevel level, ServerPlayer hunter) {
      if (this.age == 1) {
         this.parries = 0;
         this.sound(SoundEvents.TRIDENT_RETURN, 1.4F, .6F);
      }
      if (hunter != null && this.age < 12) {
         this.face(hunter.getX(), hunter.getZ(), 10);
      }
      if (this.age == 12) {
         this.yaw = this.getYRot();
         Vec3 way = GateA3Creature.way(this.yaw), from = this.position().add(0, 2, 0);
         HitResult wall = level.clip(new ClipContext(from, from.add(way.scale(26)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
         this.throwLength = wall.getType() == HitResult.Type.MISS ? 26 : Math.max(4, wall.getLocation().distanceTo(from) - .6);
      }
      Vec3 way = GateA3Creature.way(this.age < 12 ? this.getYRot() : this.yaw);
      double length = this.age < 12 ? 26 : this.throwLength;
      if (this.age % 4 == 1 && (this.age < 18 || this.age >= 40 && this.age < 58)) {
         GateA3Creature.lane(level, this.position(), way.x, way.z, length, 1.8, GateA3Sand.BRONZE);
      }
      if (this.age == 13 && this.stage != null) {
         this.flag(THROWN, true);
         this.hand = this.stage.prop("minutehand", this.mx(), this.stage.y(this.getY()) + 2.4, this.mz(), this.yaw, 0);
         this.sound(SoundEvents.TRIDENT_THROW.value(), 1.8F, .7F);
      }
      if (this.hand != null) {
         double s = this.age <= 18 ? (this.age - 13) / 5.0 : this.age < 53 ? 1 : 1 - (this.age - 53) / 5.0;
         Vec3 at = this.position().add(way.scale(length * Math.clamp(s, 0, 1)));
         double y = this.getY() + 2.4;
         if (this.age >= 18 && this.age < 53) {
            double foot = GateA3Creature.ground(level, at.x, this.getY(), at.z, 8);
            y = (Double.isNaN(foot) ? this.getY() : foot) + 2.2;
         }
         this.hand.setPos(at.x, y, at.z);
      }
      if (this.age == 18 || this.age == 58) {
         this.sound(this.age == 18 ? SoundEvents.TRIDENT_HIT_GROUND : SoundEvents.TRIDENT_RETURN, 1.8F, .7F);
         this.parries = 0;
         for (ServerPlayer one : GateA3Creature.inLane(this, this.hunters(length + 6), way, length, 1.8)) {
            if (Fight.hurt(one, this.damageSources().mobAttack(this), this.power(.8F))) {
               Fight.throwBack(one, one.getX() - way.x * (this.age == 18 ? 1 : -1), one.getZ() - way.z * (this.age == 18 ? 1 : -1), 3, .3);
            }
         }
         if (this.age == 18 && this.hand != null) {
            this.hand.state(1);
         }
         if (this.age == 58) {
            if (this.hand != null) {
               this.hand.discard();
               this.hand = null;
            }
            this.over(THROW, 90, 26);
            if (this.parries > 0) {
               // it has gone past him
               this.lie(FETCH, 45);
            } else {
               this.flag(THROWN, false);
            }
         }
      }
      if (this.act() == THROW && this.age == 52 && this.hand != null) {
         this.hand.state(2);
      }
   }

   /** Where he can come up for this hunter: on the dial only out of a heap, or outside it. */
   private Vec3 rises(ServerPlayer hunter) {
      GateStage gate = this.gate();
      if (this.phase() != 3 || gate == null) {
         return hunter.position();
      }
      double x = gate.x(hunter.getX()), z = gate.z(hunter.getZ());
      if (Math.hypot(x, z) > 46) {
         return hunter.position();
      }
      return this.sand().heaps.stream().min(Comparator.comparingDouble(h -> Math.hypot(GateA3Sand.hourX(h.hour(), 26) - x, GateA3Sand.hourZ(h.hour(), 26) - z)))
         .map(h -> gate.world(Math.round(GateA3Sand.hourX(h.hour(), 26)), 2, Math.round(GateA3Sand.hourZ(h.hour(), 26)))).orElse(null);
   }

   /** 4. Down with the sand here, up with it there. */
   private void sandstep(ServerLevel level, ServerPlayer hunter) {
      this.setDeltaMovement(0, this.getDeltaMovement().y, 0);
      if (this.age == 1) {
         this.to = null;
         this.sound(SoundEvents.SAND_BREAK, 2.0F, .5F);
         this.sound(SoundEvents.SAND_FALL, 2.0F, .5F);
      }
      if (this.age == 18) {
         this.flag(UNDER, true);
      }
      if (this.age == 20) {
         ServerPlayer far = this.hunters(44).stream().filter(p -> this.gate() == null || this.phase() == 3 || this.gate().clear == GateRoll.Clear.HUNT || GateA3Glass.court(this.stage.x(p.getX()),
            this.stage.z(p.getZ()))).max(Comparator.comparingDouble(p -> p.distanceToSqr(this))).orElse(hunter);
         Vec3 at = far == null ? null : this.rises(far);
         double y = at == null ? Double.NaN : GateA3Creature.ground(level, at.x, at.y, at.z, 6);
         this.to = Double.isNaN(y) ? this.position() : new Vec3(at.x, y, at.z);
         if (this.stage != null) {
            this.gate().move(this, this.stage.x(this.to.x), this.stage.y(this.to.y), this.stage.z(this.to.z));
         }
         this.warn(this.to.x, this.to.y, this.to.z, 3.6, 24, 0, null);
      }
      if (this.age > 20 && this.age < 44 && this.to != null) {
         // a grain dances in the ring
         level.sendParticles(net.minecraft.core.particles.ParticleTypes.END_ROD, this.to.x, this.to.y + .4 + Math.abs(Math.sin(this.age * .7)) * .8, this.to.z, 1, 0, 0, 0, 0);
         if (this.age % 6 == 0) {
            this.level().playSound(null, this.to.x, this.to.y, this.to.z, SoundEvents.SAND_STEP, net.minecraft.sounds.SoundSource.HOSTILE, 1.6F, .5F);
         }
      }
      if (this.age == 44) {
         this.flag(UNDER, false);
         this.sound(SoundEvents.SAND_BREAK, 2.4F, .4F);
         for (ServerPlayer one : this.hunters(6)) {
            if (flat(this.getX(), this.getZ(), one) <= 3.9 && Math.abs(one.getY() - this.getY()) < 4 && this.burnt(one, 1.2F)) {
               Fight.throwBack(one, this.getX(), this.getZ(), 7, .5);
            }
         }
         level.sendParticles(GateA3Sand.dust(), this.getX(), this.getY() + 2, this.getZ(), 120, 1.4, 2, 1.4, 0);
         this.over(SANDSTEP, 100, 0);
         this.lie(SHAPE, 36);
      }
   }

   /** 5. His dial lies down round him, and a light runs round its twelve rays. */
   private void crown(ServerLevel level) {
      this.setDeltaMovement(0, this.getDeltaMovement().y, 0);
      int rounds = this.red() ? 2 : 1;
      if (this.age == 1) {
         this.sound(SoundEvents.BELL_RESONATE, 1.6F, 1.0F);
         this.yaw = this.getYRot();
      }
      Vec3 way = GateA3Creature.way(this.yaw), right = new Vec3(way.z, 0, -way.x);
      for (int k = 0; k < 12 * rounds; k++) {
         int hour = k < 12 ? k : 23 - k, at = 26 + k * 5;
         double a = Math.PI * hour / 6;
         double x = this.getX() + (way.x * Math.cos(a) + right.x * Math.sin(a)) * 8, z = this.getZ() + (way.z * Math.cos(a) + right.z * Math.sin(a)) * 8;
         if (this.age < 26 && this.age % 6 == 1 && k < 12) {
            GateA3Creature.ring(level, x, this.getY() + .15, z, 2.2, 0xB08848, 9);
         }
         if (this.age == at - 10) {
            double y = GateA3Creature.ground(level, x, this.getY(), z, 5);
            double fy = Double.isNaN(y) ? this.getY() : y;
            this.markExactly(x, fy, z, 2.2, 9, 0, GateA3Sand.BRONZE, () -> {
               for (ServerPlayer one : this.hunters(16)) {
                  if (Math.hypot(one.getX() - x, one.getZ() - z) <= 2.4 && Math.abs(one.getY() - fy) < 3 && this.burnt(one, .9F)) {
                     Fight.throwBack(one, x, z, 3, .35);
                     Wounds.add(one, Wounds.Kind.BURN, this, 1);
                  }
               }
            });
         }
         if (this.age == at) {
            this.sound(SoundEvents.AMETHYST_BLOCK_CHIME, 1.8F, (float)(1.0 + k / 3 * .12));
         }
      }
      if (this.age >= 26 + 60 * rounds + 6) {
         this.over(CROWN, 140, 30);
      }
   }

   /** 6. All the sand in the Bowl goes to the neck. What draws the hunters is {@link GateA3Drag}. */
   private void draw(ServerLevel level) {
      this.setDeltaMovement(0, this.getDeltaMovement().y, 0);
      if (this.age == 1) {
         this.hits = 0;
         this.sound(SoundEvents.BREEZE_INHALE, 3.0F, .5F);
      }
      if (this.stage != null) {
         this.face(this.getX() - this.mx(), this.getZ() - this.mz(), 12);
         if (this.age % 2 == 0) {
            for (int i = 0; i < 4; i++) {
               double a = this.random.nextDouble() * Math.PI * 2, r = 8 + this.random.nextDouble() * 32;
               Vec3 at = this.stage.world(Math.cos(a) * r, 120.6, Math.sin(a) * r);
               level.sendParticles(new net.minecraft.core.particles.BlockParticleOption(net.minecraft.core.particles.ParticleTypes.BLOCK, net.minecraft.world.level.block.Blocks.SAND.defaultBlockState()),
                  at.x, at.y, at.z, 0, -Math.cos(a), .06, -Math.sin(a), .5);
            }
         }
         if (this.age % 4 == 0) {
            Vec3 at = this.stage.world(0, 119, 0);
            GateA3Creature.ring(level, at.x, at.y + 1.4, at.z, 38 - this.age * 1.4 % 32, GateA3Sand.SAND, 40);
         }
      }
      if (this.age % 22 == 0) {
         this.sound(SoundEvents.SAND_FALL, 3.0F, .4F);
      }
      if (this.age >= 86) {
         this.over(DRAW, 220, 26);
      }
   }

   /** 7. One hunter caught in the crook of the hour hand, and time closed round them. */
   private void stopped(ServerLevel level, ServerPlayer hunter) {
      if (this.age == 1) {
         this.held = false;
         this.parries = 0;
         this.sound(SoundEvents.BEACON_DEACTIVATE, 1.6F, .8F);
      }
      if (hunter != null && this.age < 14) {
         this.face(hunter.getX(), hunter.getZ(), 9);
      }
      this.outline(level, 7, 2.4, 22);
      if (this.age == 22) {
         this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.6F, .5F);
         Vec3 way = GateA3Creature.way(this.getYRot());
         for (ServerPlayer one : GateA3Creature.inLane(this, this.hunters(10), way, 7, 2.4)) {
            if (Fight.hurt(one, this.damageSources().mobAttack(this), this.power(.5F)) && !this.held && this.parries == 0) {
               one.setDeltaMovement(this.ahead(3).add(0, 1.4, 0).subtract(one.position()).scale(.4));
               one.hurtMarked = true;
               this.held = Holds.seize(this, one, 36, 3, 1.6, who -> {
                  this.flag(HOLDING, false);
                  this.held = false;
                  Holds.toss(this, who, 8, this.power(.8F));
                  Wounds.add(who, Wounds.Kind.UNMOORED, this, 1);
                  this.over(STOPPED, 200, 30);
               });
               this.flag(HOLDING, this.held);
               if (this.held && this.stage != null) {
                  // time closes round them
                  Vec3 at = this.ahead(3);
                  this.glass = this.stage.prop("anchor", this.stage.x(at.x), this.stage.y(at.y) + .9, this.stage.z(at.z), 0, 200);
                  this.glass.passing(37);
               }
            }
         }
         if (this.parries > 0) {
            this.over(STOPPED, 200, 0);
            this.lie(OPEN, 40);
            return;
         }
      }
      if (this.held && this.age > 22) {
         if (Holds.of(this) == null && this.age < 58) {
            // a friend's blow
            this.held = false;
            this.flag(HOLDING, false);
            this.sound(SoundEvents.GLASS_BREAK, 2.0F, .7F);
            if (this.glass != null) {
               this.glass.discard();
            }
            this.over(STOPPED, 200, 0);
            this.lie(OPEN, 60);
            return;
         }
         if (this.age % 10 == 0) {
            this.sound(SoundEvents.SAND_FALL, 1.2F, 1.4F);
         }
      }
      if (this.act() == STOPPED && this.age >= (this.held ? 64 : 34)) {
         this.flag(HOLDING, false);
         this.over(STOPPED, 200, 26);
      }
   }

   /** 8. Twelve strokes, one numeral after the other; heaped ones are safe, and none is struck twice. */
   private void lastHour(ServerLevel level) {
      this.setDeltaMovement(0, this.getDeltaMovement().y, 0);
      if (this.stage == null) {
         this.done(20);
         return;
      }
      if (this.age == 1) {
         this.sound(SoundEvents.BELL_RESONATE, 4.0F, .5F);
      }
      int k = (this.age - TOLL) / STROKE;
      if (this.age >= TOLL - 20 && (this.age - TOLL + 20) % STROKE == 0 && (this.age - TOLL + 20) / STROKE < 12) {
         int hour = (this.age - TOLL + 20) / STROKE;
         this.stage.prop("wedge", 0, 0, 0, hour * 30, 0).passing(32);
      }
      if (this.age >= TOLL && (this.age - TOLL) % STROKE == 0 && k < 12) {
         GateA3Sand sand = this.sand();
         for (FloorProp prop : level.getEntitiesOfClass(FloorProp.class, net.minecraft.world.phys.AABB.ofSize(this.position(), 6, 6, 6), p -> p.shape().equals("ga3/wedge")
            && Math.abs(net.minecraft.util.Mth.wrapDegrees(p.getYRot() - k * 30)) < 1)) {
            prop.state(1);
         }
         this.sound(SoundEvents.BELL_BLOCK, 4.0F, (float)(.9 * Math.pow(2, -k / 12.0)));
         for (ServerPlayer one : this.stage.hunters()) {
            double x = this.stage.x(one.getX()), z = this.stage.z(one.getZ()), r = Math.hypot(x, z);
            double a = Math.toDegrees(Math.atan2(x, -z));
            if (r < 4 || r > 34 || this.stage.y(one.getY()) > 6 || Math.abs(net.minecraft.util.Mth.wrapDegrees(a - k * 30)) > 15 || sand.heapAt(x, z, 4.4) != null) {
               continue;
            }
            if (this.burnt(one, 1.3F)) {
               Fight.throwBack(one, this.getX(), this.getZ(), 5, .4);
            }
         }
      }
      if (this.age >= TOLL + 12 * STROKE + 4) {
         this.over(LAST_HOUR, 580, 0);
         this.lie(KNEEL, 80);
      }
   }

   // ---------------------------------------------------------------- the glass

   @Override
   protected int turns() {
      return GateA3Sand.TURNS + this.waited;
   }

   @Override
   protected void turning(ServerLevel level, int phase) {
      GateA3Sand sand = this.sand();
      if (this.age <= 1) {
         this.clearFloor();
         this.letGo();
         this.step = this.waited = 0;
      }
      this.setDeltaMovement(0, this.getDeltaMovement().y, 0);
      if (sand == null) {
         return;
      }
      if (phase == 3 && this.step == 0 && !sand.swept() && this.waited < 600) {
         // what lies below is not ready to be seen
         this.waited++;
         return;
      }
      sand.turn(this.gate(), this, ++this.step, phase == 2);
      if (this.step == GateA3Sand.TURNS) {
         this.last = this.before = -1;
         this.rest(LAST_HOUR, 200);
      }
   }

   /** A red gate: he turns it once more, and all the sand that lay on the dial is gone. */
   private void thirdTurn() {
      GateA3Sand sand = this.sand();
      if (sand == null) {
         this.done(20);
         return;
      }
      if (this.age == 1) {
         this.clearFloor();
         sand.era++;
         sand.silent = true;
         sand.state(this.gate(), GateA3Sand.SPIN);
         this.stage.everyone().forEach(p -> p.playNotifySound(SoundEvents.WARDEN_DIG, net.minecraft.sounds.SoundSource.HOSTILE, .9F, .5F));
      }
      if (this.age == 10) {
         sand.splitAll(this.gate());
      }
      for (ServerPlayer one : this.stage.everyone()) {
         one.fallDistance = 0;
         if (this.age > 8 && this.age < 50) {
            Vec3 v = one.getKnownMovement();
            one.setDeltaMovement(v.x * .5, this.age < 26 ? .16 : this.age < 34 ? .04 : -.16, v.z * .5);
            one.hurtMarked = true;
         }
      }
      if (this.age >= 60) {
         sand.silent = false;
         sand.state(this.gate(), GateA3Sand.BARE);
         this.sound(SoundEvents.MACE_SMASH_GROUND_HEAVY, 2.0F, .6F);
         this.rest(LAST_HOUR, 160);
         this.done(30);
      }
   }
}
