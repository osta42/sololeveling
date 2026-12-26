package com.sololeveling;

import com.sololeveling.GateS6Forms.Form;
import com.sololeveling.GateS6Forms.Hit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Aurec Thole, the Last Duelist (docs/gates/s6-thousand-swords.md, sections 9 to 11). He hurts by his blade and by nothing
 * else, and every blow of it can be parried. The swords he fights with are borrowed, until his third phase.
 */
public final class GateS6Thole extends GateLord {
   public static final int TAKE = FIRST, LONG_A = FIRST + 1, TWIN_A = FIRST + 3, GREAT_A = FIRST + 5, NEEDLE_A = FIRST + 7, LEND = FIRST + 9, GUARD = FIRST + 10, ANSWER = FIRST + 11, THRUST = FIRST + 12,
      WHEEL = FIRST + 13, BARE = FIRST + 14, OWN_A = FIRST + 15, OWN_B = FIRST + 16, OWN_C = FIRST + 17, LESSON = FIRST + 18, QUIET = FIRST + 19, HILL = FIRST + 20, OPEN = FIRST + 21, KNEE = FIRST + 22,
      NOD = FIRST + 23;
   /** What his hands hold: kept in three flags. */
   public static final int NOTHING = 0, LONG = 1, TWIN = 2, GREAT = 3, NEEDLE = 4, SCABBARD = 5, OWN = 6;
   private static final float OPENED = 1.25F;

   private int uses, lends = 2, last;
   private GateS6Run.Stand goal;
   private int goalFor;
   /** Which ends of each style have been shown: a bit each. */
   private final int[] shown = new int[7];
   /** Whom this chain is for. */
   private ServerPlayer mark;
   private boolean moved, waited, lessonGiven, bowed;
   private int wheeled = -200, quieted, hilled, side = 1, openFor = 44, wasAct;
   private final int[] behind = {-99, -99, -99};
   private final List<ServerPlayer> lines = new ArrayList<>();
   private final Set<UUID> crossed = new HashSet<>();

   /** One of the thousand, before it comes. */
   private record Hang(FloorProp prop, Vec3 at, ServerPlayer hunter, int goes) {
   }

   private final List<Hang> hanging = new ArrayList<>();

   public GateS6Thole(EntityType<? extends GateS6Thole> type, Level level) {
      super(type, level, BossEvent.BossBarColor.WHITE);
   }

   @Override
   public String shape() {
      return "thole";
   }

   // ---------------------------------------------------------------- his hands

   public int held() {
      return (this.flag(0) ? 1 : 0) | (this.flag(1) ? 2 : 0) | (this.flag(2) ? 4 : 0);
   }

   private void held(int kind) {
      for (int bit = 0; bit < 3; bit++) {
         this.flag(bit, (kind >> bit & 1) != 0);
      }
      this.uses = 0;
      this.goal = null;
   }

   private GateS6Run run() {
      return this.stage instanceof GateStage gate ? GateS6Run.of(gate) : null;
   }

   private GateRoll.Clear clear() {
      return this.stage instanceof GateStage gate ? gate.clear : GateRoll.Clear.HUNT;
   }

   private boolean red() {
      return this.stage instanceof GateStage gate && gate.red;
   }

   // ---------------------------------------------------------------- the rise

   @Override
   protected int waking() {
      return 60;
   }

   @Override
   protected void always(ServerLevel level) {
      super.always(level);
      int act = this.act();
      if (act == WAKE) {
         ServerPlayer hunter = this.closest();
         if (this.age == 30) {
            this.sound(SoundEvents.TRIDENT_RETURN, 1.0F, 0.8F);
         }
         if (hunter != null && this.age > 16) {
            this.face(hunter.getX(), hunter.getZ(), 8.0F);
         }
      }
      if (act != HILL && !this.hanging.isEmpty()) {
         this.drop();
      }
      if (this.wasAct == REEL && act != REEL && this.phase() == 1) {
         // he is courteous: a moment more
         this.gap = Math.max(this.gap, 20);
      }
      this.wasAct = act;
      if (act == REST && this.clear() == GateRoll.Clear.HOLD) {
         this.keep();
      }
   }

   /** The fight for the stone is over, the duel is not: he stays four blocks from it. */
   private void keep() {
      GateStage gate = (GateStage)this.stage;
      BlockPos at = gate.gate.anchor(gate.arrangement);
      double dx = gate.x(this.getX()) - at.getX(), dz = gate.z(this.getZ()) - at.getZ(), l = Math.hypot(dx, dz);
      if (l < 4.4) {
         this.getNavigation().stop();
         double away = l < 0.1 ? 1.0 : 1.0 / l;
         this.setDeltaMovement(dx * away * 0.22 + (l < 0.1 ? 0.2 : 0.0), Math.min(0.0, this.getDeltaMovement().y), dz * away * 0.22);
         this.hasImpulse = true;
      }
   }

   // ---------------------------------------------------------------- what he does next

   @Override
   protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
      GateS6Run run = this.run();
      if (!this.bowed) {
         this.bowed = true;
         ServerPlayer finder = run == null || run.finder == null ? null : this.hunters(60.0).stream().filter(p -> p.getUUID().equals(run.finder)).findFirst().orElse(null);
         if (finder != null) {
            // one of them has seen the first sword: he waits for them
            this.mark = finder;
            this.openFor = 60;
            this.act(OPEN);
            return;
         }
      }
      if (this.waited) {
         // in a hunt he has drawn back, and stands where they must come to
         GateS6Run.stand(this);
         this.face(hunter.getX(), hunter.getZ(), 6.0F);
         if (distance > 17.0) {
            return;
         }
         this.waited = false;
      }
      if (this.tickCount % 90 == 0 && this.getRandom().nextBoolean()) {
         this.side = -this.side;
      }
      this.mark = hunter;
      if (this.gap <= 0 && this.wheels(distance)) {
         return;
      }
      if (this.phase() >= 3) {
         this.owned(hunter, distance);
      } else if (this.held() == NOTHING || this.held() == SCABBARD) {
         this.fetch(level, run, hunter, distance);
      } else {
         this.borrowed(hunter, distance);
      }
   }

   /** The full turn: for two who stand at him on different sides, or for blows in the back. */
   private boolean wheels(double distance) {
      if (this.tickCount - this.wheeled < 160 || this.held() == NOTHING || this.held() == SCABBARD) {
         return false;
      }
      List<ServerPlayer> near = this.hunters(4.6);
      boolean round = near.size() > 1 && near.stream().anyMatch(p -> this.off(p) > 80.0F) && this.getRandom().nextInt(3) == 0;
      if (round || this.tickCount - this.behind[0] < 40) {
         this.wheeled = this.tickCount;
         this.behind[0] = -99;
         this.act(WHEEL);
         return true;
      }
      return false;
   }

   /** Walks to a sword, and takes it. In a hunt and a hold any sword of the hill will do. */
   private void fetch(ServerLevel level, GateS6Run run, ServerPlayer hunter, double distance) {
      if (run == null || run.stands.isEmpty()) {
         if (distance > 7.0) {
            this.stalk(hunter, 6.5, 0.9);
         } else if (this.gap <= 0) {
            this.last = this.next(this.last);
            this.act(TAKE);
         } else {
            GateS6Run.circle(this, hunter, this.side, 0.1, 0.0);
         }
         return;
      }
      GateStage gate = (GateStage)this.stage;
      double x = gate.x(this.getX()), z = gate.z(this.getZ());
      if (this.goal == null || !this.goal.here()) {
         this.goal = null;
         int kind = this.last;
         for (int i = 0; i < 4 && this.goal == null; i++) {
            kind = this.next(kind);
            this.goal = run.stand(kind - 1, x, z);
         }
         this.goalFor = 0;
      }
      if (this.goal == null) {
         // they have thrown down all nine: he makes do
         if (this.held() != SCABBARD) {
            this.held(SCABBARD);
            this.sound(SoundEvents.ARMOR_EQUIP_LEATHER.value(), 1.4F, 1.4F);
         }
         if (this.gap <= 0 && distance < 3.6) {
            this.act(BARE);
         } else {
            this.near(hunter, distance, 3.0);
         }
         return;
      }
      double far = Math.hypot(this.goal.x - x, this.goal.z - z);
      if (far > 1.7 && this.goalFor++ < 140) {
         if (this.goalFor % 8 == 1 || this.getNavigation().isDone()) {
            Vec3 to = gate.world(this.goal.x, 0, this.goal.z);
            this.getNavigation().moveTo(to.x, to.y, to.z, 1.15);
         }
         return;
      }
      this.getNavigation().stop();
      if (this.gap <= 0) {
         this.last = this.goal.kind + 1;
         this.goal.prop.state(GateS6Run.Stand.TAKEN);
         // another grows in its place, after a while
         this.goal.left = 500;
         this.act(TAKE);
      }
   }

   /** The order he takes them in; the needle only from his second phase. */
   private int next(int kind) {
      return kind >= (this.phase() >= 2 ? NEEDLE : GREAT) ? LONG : kind + 1;
   }

   private void borrowed(ServerPlayer hunter, double distance) {
      int kind = this.held();
      double reach = kind == TWIN ? 3.6 : kind == NEEDLE ? 5.0 : kind == GREAT ? 4.8 : 4.0;
      if (this.gap <= 0) {
         if (this.uses >= this.lends) {
            this.lends = 2 + this.getRandom().nextInt(2);
            this.mark = this.hunters(48.0).stream().max(Comparator.comparingDouble(p -> p.distanceToSqr(this))).orElse(hunter);
            this.act(LEND);
            return;
         }
         if (distance <= reach && Math.abs(hunter.getY() - this.getY()) < 2.5) {
            this.uses++;
            this.act(FIRST + 1 + (kind - 1) * 2 + this.end(kind, 2));
            return;
         }
         if (distance < 9.0 && distance > reach + 0.6 && this.getRandom().nextInt(40) == 0) {
            this.act(GUARD);
            return;
         }
         this.stalk(hunter, reach - 0.4, 1.1);
         return;
      }
      this.near(hunter, distance, 6.0);
   }

   /** Ends A and B are not mixed until each was seen once. */
   private int end(int kind, int of) {
      for (int i = 0; i < of; i++) {
         if ((this.shown[kind] >> i & 1) == 0) {
            this.shown[kind] |= 1 << i;
            return i;
         }
      }
      return this.getRandom().nextInt(of);
   }

   private void owned(ServerPlayer hunter, double distance) {
      if (this.held() != OWN) {
         this.held(OWN);
      }
      if (this.gap > 0) {
         this.near(hunter, distance, 5.6);
         return;
      }
      if (!this.lessonGiven && this.getHealth() < this.getMaxHealth() * 0.12F) {
         if (distance > 5.0) {
            this.stalk(hunter, 4.4, 1.25);
            return;
         }
         this.lessonGiven = true;
         this.act(LESSON);
         return;
      }
      if (this.tickCount - this.hilled > 760 && this.shown[OWN] == 7) {
         if (this.middle()) {
            this.hilled = this.tickCount;
            this.act(HILL);
         }
         return;
      }
      if (this.tickCount - this.quieted > 380 && distance > 3.0 && distance < 12.0) {
         this.quieted = this.tickCount;
         this.act(QUIET);
         return;
      }
      if (distance <= 4.4 && Math.abs(hunter.getY() - this.getY()) < 2.5) {
         this.act(OWN_A + this.end(OWN, 3));
      } else {
         this.stalk(hunter, 3.8, 1.2);
      }
   }

   private int walked;

   /** On his way to the middle of the Round, if he fights there. True once he may begin. */
   private boolean middle() {
      GateStage gate = this.stage instanceof GateStage g ? g : null;
      if (gate == null || gate.clear == GateRoll.Clear.HOLD) {
         return true;
      }
      double x = gate.x(this.getX()), z = gate.z(this.getZ());
      if (Math.hypot(x, z) > 40.0 || Math.hypot(x, z) < 2.5 || this.walked++ > 110) {
         this.walked = 0;
         return true;
      }
      if (this.walked % 8 == 1 || this.getNavigation().isDone()) {
         Vec3 to = gate.world(0, 0, 0);
         this.getNavigation().moveTo(to.x, to.y, to.z, 1.2);
      }
      return false;
   }

   /** Between two attacks: round them, blade towards them, never square and never running. */
   private void near(ServerPlayer hunter, double distance, double wait) {
      if (distance > wait + 3.0 || Math.abs(hunter.getY() - this.getY()) > 2.0) {
         this.stalk(hunter, wait, 1.0);
      } else {
         GateS6Run.circle(this, hunter, this.side, 0.1, distance < wait - 1.2 ? -0.09 : distance > wait + 0.8 ? 0.07 : 0.0);
      }
   }

   private int rests() {
      int usual = this.phase() == 1 ? 26 : 17;
      return usual + this.getRandom().nextInt(10);
   }

   // ---------------------------------------------------------------- his attacks

   @Override
   protected void strike(ServerLevel level, int act) {
      switch (act) {
         case GUARD -> this.guard();
         case QUIET -> this.quiet(level);
         case HILL -> this.hill(level);
         case OPEN, KNEE, NOD -> {
            GateS6Run.stand(this);
            if (act != KNEE && this.mark != null && this.age < 12) {
               this.face(this.mark.getX(), this.mark.getZ(), 10.0F);
            }
            if (this.age == 2 && act != NOD) {
               Fx.motes(level, this.getX(), this.getY() + 1.6, this.getZ(), 10, 0.4, 0.02, GateS6Run.GOLD);
            }
            if (this.age >= (act == NOD ? 22 : act == KNEE ? 60 : this.openFor)) {
               this.done(act == NOD ? 4 : 14);
            }
         }
         default -> this.form(level, act);
      }
   }

   private void form(ServerLevel level, int act) {
      Form form = GateS6Forms.of("thole", act);
      if (form == null) {
         this.done(10);
         return;
      }
      if (this.age == 1) {
         this.moved = false;
      }
      Hit last = form.last();
      if (this.age == last.at() - 10 && this.phase() >= 2 && form.hits.length > 2 && act != LESSON && this.getRandom().nextBoolean()) {
         // the last blow goes to another: his head turns to them first
         List<ServerPlayer> others = this.hunters(7.0);
         others.remove(this.mark);
         if (!others.isEmpty()) {
            this.mark = others.get(this.getRandom().nextInt(others.size()));
            this.moved = true;
         }
      }
      if (this.age == 1 && act == LESSON) {
         this.sound(SoundEvents.BELL_RESONATE, 1.6F, 1.4F);
      }
      if (act == LEND && this.age == 6) {
         this.sound(SoundEvents.TRIDENT_RETURN, 1.0F, 1.3F);
      }
      boolean done = GateS6Run.play(this, form, this.mark, this.moved ? 24.0F : act == ANSWER ? 26.0F : 9.0F, 1.0F, this.voice(), this.pitch(), this.phase() >= 3 ? 0xFFFFFF : 0xF3E9CC);
      if (done) {
         this.landed(level, act, last);
      }
      if (this.age == Math.min(last.at() + 4, form.end - 1) && act != TAKE && act != LEND) {
         // now you
         Fx.motes(level, this.getX(), this.getY() + 1.7, this.getZ(), 6, 0.3, 0.02, GateS6Run.GOLD);
      }
      if (this.age >= form.end) {
         this.done(act == TAKE || act == LEND ? 6 : this.rests());
      }
   }

   private void landed(ServerLevel level, int act, Hit last) {
      if (act == TAKE) {
         this.held(this.last);
         Fx.shards(level, this.getX(), this.getY() + 0.2, this.getZ(), 8, 0.3, 0.25, 0xC8B484);
         return;
      }
      if (act == LEND) {
         this.lend();
         return;
      }
      if (act == GREAT_A) {
         Vec3 at = this.ahead(3.4);
         Fx.shards(level, at.x, at.y + 0.2, at.z, 14, 0.4, 0.3, 0xC8B484);
         this.sound(SoundEvents.MACE_SMASH_GROUND, 1.2F, 0.8F);
      }
      GateS6Run run = this.run();
      if (this.red() && run != null && act != LESSON && last.arc() > 0) {
         run.echo(this, last);
      }
   }

   private void lend() {
      GateS6Run run = this.run();
      this.held(NOTHING);
      this.sound(SoundEvents.TRIDENT_THROW.value(), 1.3F, 0.9F);
      if (run == null || this.mark == null) {
         return;
      }
      double a = Math.toRadians(this.getYRot());
      Vec3 from = this.position().add(-Math.sin(a) * 0.9 - Math.cos(a) * 0.45, 2.0, Math.cos(a) * 0.9 - Math.sin(a) * 0.45);
      run.fling(this, from, this.mark.position().add(0, 1.05, 0), 1.1, 30.0, 1.1F, 0.03, () -> {
         if (this.isAlive() && this.act() != TURN && this.act() != REEL && this.act() != LESSON) {
            this.openFor = 44;
            this.act(OPEN);
         }
      });
   }

   private void guard() {
      if (this.mark == null || !this.mark.isAlive()) {
         this.done(10);
         return;
      }
      if (this.age == 1) {
         this.sound(SoundEvents.TRIDENT_RETURN, 0.8F, 1.7F);
      }
      double far = flat(this.getX(), this.getZ(), this.mark);
      GateS6Run.circle(this, this.mark, this.side, 0.03, far > 2.8 ? 0.13 : 0.0);
      if (this.age >= 44 || this.age > 24 && far < 3.2) {
         this.act(THRUST);
      }
   }

   /** Nobody hears it. A line from him through one hunter; then he is at its other end. */
   private void quiet(ServerLevel level) {
      if (this.age == 1) {
         this.lines.clear();
         this.lines.add(this.mark);
         List<ServerPlayer> others = this.hunters(24.0);
         others.remove(this.mark);
         others.sort(Comparator.comparingDouble(p -> p.distanceToSqr(this)));
         for (int i = 0; i < Math.min(2, others.size()); i++) {
            this.lines.add(others.get(i));
         }
         this.sound(SoundEvents.TRIPWIRE_CLICK_ON, 1.4F, 1.2F);
      }
      int end = 0;
      boolean still = true;
      for (int i = 0; i < this.lines.size(); i++) {
         int at = GateS6Forms.QUIET + i * GateS6Forms.QUIET_MORE, left = at - this.age;
         end = at + GateS6Forms.QUIET_AFTER;
         ServerPlayer hunter = this.lines.get(i);
         if (left > GateS6Forms.QUIET_LINE && left < 26 + 18 && (i == 0 || left < GateS6Forms.QUIET_MORE - 2) && hunter != null && hunter.isAlive()) {
            this.face(hunter.getX(), hunter.getZ(), 20.0F);
         }
         if (left <= GateS6Forms.QUIET_LINE && left > 1 && left % 2 == 0) {
            GateS6Run.line(this, this.room(), GateS6Run.CRIMSON);
         }
         if (left == 2) {
            this.crossed.clear();
            this.crossing = this.room();
         }
         if (left <= 1 && left >= -1) {
            still = false;
            GateS6Run.cross(this, this.crossing / 3.0, 0.8, 1.6F, this.crossed);
         }
         if (left == 0) {
            this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.6F, 0.6F);
            this.sound(SoundEvents.AMETHYST_BLOCK_CHIME, 2.0F, 0.6F);
         }
      }
      if (still) {
         GateS6Run.stand(this);
      }
      if (this.age == end - 6) {
         this.sound(SoundEvents.TRIPWIRE_CLICK_OFF, 1.2F, 0.9F);
      }
      if (this.age >= end) {
         this.done(this.rests());
      }
   }

   private double crossing;

   /** How far the quiet cut goes: in the Round never into the wall of swords. */
   private double room() {
      double far = GateS6Forms.QUIET_FAR;
      if (!(this.stage instanceof GateStage gate)) {
         return far;
      }
      double x = gate.x(this.getX()), z = gate.z(this.getZ()), a = Math.toRadians(this.getYRot()), dx = -Math.sin(a), dz = Math.cos(a);
      if (Math.hypot(x, z) > 18.0) {
         return far;
      }
      while (far > 2.0 && Math.hypot(x + dx * far, z + dz * far) > 18.0) {
         far -= 0.5;
      }
      return far;
   }

   /** The swords of the hill rise, and come one after another. He stands open meanwhile. */
   private void hill(ServerLevel level) {
      GateS6Run run = this.run();
      List<ServerPlayer> all = this.hunters(48.0);
      if (run == null || all.isEmpty()) {
         this.drop();
         this.done(20);
         return;
      }
      GateS6Run.stand(this);
      int many = 12 + 3 * (Math.min(all.size(), 6) - 1);
      if (this.age == 1) {
         run.sent = 0;
         this.sound(SoundEvents.BELL_RESONATE, 2.6F, 0.7F);
      }
      if (run.sent >= 5) {
         run.sent = 0;
         this.drop();
         this.sound(SoundEvents.ANVIL_LAND, 0.8F, 0.6F);
         this.act(KNEE);
         return;
      }
      for (int i = 0; i < many; i++) {
         int goes = GateS6Forms.hill(i, many);
         if (this.age == goes - GateS6Forms.HILL_HANG) {
            ServerPlayer hunter = all.get(i % all.size());
            // from in front of them, more or less: they must be able to see it
            double a = Math.toRadians(hunter.getYRot() + (this.getRandom().nextDouble() - 0.5) * 100.0), far = 8.5 + this.getRandom().nextDouble() * 2.0;
            Vec3 at = hunter.position().add(-Math.sin(a) * far, 2.6 + this.getRandom().nextDouble() * 1.4, Math.cos(a) * far);
            this.hanging.add(new Hang(run.hang(at, hunter.position().add(0, 1.05, 0)), at, hunter, goes));
            level.playSound(null, at.x, at.y, at.z, SoundEvents.AMETHYST_BLOCK_CHIME, net.minecraft.sounds.SoundSource.HOSTILE, 1.2F, 0.7F + 0.05F * i);
            Fx.shards(level, at.x, at.y - 2.4, at.z, 4, 0.2, 0.2, 0xC8B484);
         }
      }
      for (int i = 0; i < this.hanging.size(); i++) {
         Hang hang = this.hanging.get(i);
         Vec3 to = hang.hunter.position().add(0, 1.05, 0), way = to.subtract(hang.at);
         if (this.age >= hang.goes) {
            hang.prop.discard();
            this.hanging.remove(i--);
            if (hang.hunter.isAlive()) {
               run.fling(this, hang.at, to, 1.0, way.length() + 7.0, 0.5F, 0.01, () -> run.sent++);
               level.playSound(null, hang.at.x, hang.at.y, hang.at.z, SoundEvents.TRIDENT_THROW.value(), net.minecraft.sounds.SoundSource.HOSTILE, 1.2F, 1.3F);
            }
            continue;
         }
         // it looks at them all the time, and glows once it is the next
         hang.prop.setYRot((float)Math.toDegrees(Math.atan2(way.z, way.x)) - 90.0F);
         int state = GateS6Run.state(0.0, Math.toDegrees(Math.atan2(way.y, Math.hypot(way.x, way.z))), hang.goes - this.age <= 10);
         if (hang.prop.state() != state && (this.age % 4 == 0 || hang.goes - this.age == 10)) {
            hang.prop.state(state);
         }
      }
      if (this.age >= GateS6Forms.hill(many - 1, many) + 30) {
         this.hilled = this.tickCount;
         this.done(this.rests());
      }
   }

   private void drop() {
      this.hanging.forEach(h -> h.prop.discard());
      this.hanging.clear();
   }

   private SoundEvent voice() {
      return switch (this.held()) {
         case TWIN -> SoundEvents.TRIDENT_THROW.value();
         case GREAT -> SoundEvents.MACE_SMASH_AIR;
         case NEEDLE -> SoundEvents.ARROW_SHOOT;
         default -> SoundEvents.PLAYER_ATTACK_SWEEP;
      };
   }

   private float pitch() {
      return switch (this.held()) {
         case TWIN -> 1.7F;
         case GREAT -> 0.6F;
         case NEEDLE -> 1.9F;
         case SCABBARD -> 1.4F;
         case OWN -> 0.7F;
         default -> 1.0F;
      };
   }

   // ---------------------------------------------------------------- between the phases

   @Override
   protected void turning(ServerLevel level, int phase) {
      GateS6Run.stand(this);
      if (this.age == 1) {
         this.drop();
         this.held(NOTHING);
         this.last = phase == 2 ? GREAT : 0;
         this.shown[OWN] = 0;
         this.hilled = this.tickCount - 420;
         this.quieted = this.tickCount - 200;
      }
      if (phase == 2 && this.age == 20) {
         this.sound(SoundEvents.ARMOR_EQUIP_CHAIN.value(), 1.6F, 0.6F);
         this.sound(SoundEvents.CHAIN_FALL, 1.6F, 0.7F);
      }
      if (phase >= 3 && this.age == 30) {
         this.held(OWN);
         this.sound(SoundEvents.TRIDENT_RETURN, 2.0F, 0.5F);
         this.sound(SoundEvents.AMETHYST_BLOCK_CHIME, 2.4F, 0.5F);
      }
      if (this.age == this.turns() - 1 && this.clear() == GateRoll.Clear.HUNT && this.stage instanceof GateStage gate) {
         this.away(level, gate, phase);
      }
   }

   /** In a hunt he leaps back up the hill, and waits there. */
   private void away(ServerLevel level, GateStage gate, int phase) {
      Fx.shards(level, this.getX(), this.getY() + 1.4, this.getZ(), 14, 0.5, 0.3, 0xE9E2CF);
      this.sound(SoundEvents.ENDER_DRAGON_FLAP, 1.4F, 1.4F);
      double s = gate.arrangement == 0 ? 1 : -1;
      if (phase >= 3) {
         gate.move(this, 0, 0.1, 0);
      } else {
         gate.move(this, s * -57, GateS6Hill.HIGH + 0.1, 8);
      }
      this.waited = true;
      this.lonely = 0;
   }

   private int lonely;

   /** Asked every tick by the gate in a hunt: nobody has been near him for so long. */
   boolean lonely() {
      if (this.waited || this.act() != REST || !this.hunters(26.0).isEmpty()) {
         this.lonely = 0;
         return false;
      }
      if (++this.lonely < 800) {
         return false;
      }
      this.lonely = 0;
      return true;
   }

   /** He was not there, and now he kneels before them; and gets up. */
   void appears() {
      this.act(WAKE);
   }

   /** Somebody has thrown down a sword he might have taken: well done. */
   void robbed(ServerPlayer hunter) {
      if (this.act() == REST && this.phase() < 3) {
         this.mark = hunter;
         this.act(NOD);
      }
   }

   // ---------------------------------------------------------------- being struck

   /** After the last blow of a chain, and whenever he has given himself away. */
   private boolean open() {
      int act = this.act();
      if (act == OPEN || act == KNEE || act == HILL) {
         return true;
      }
      if (act == QUIET) {
         return this.age > GateS6Forms.QUIET + (this.lines.size() - 1) * GateS6Forms.QUIET_MORE + 2;
      }
      Form form = GateS6Forms.of("thole", act);
      return form != null && act != TAKE && this.age > form.last().at() + 2;
   }

   @Override
   public boolean hurt(DamageSource source, float amount) {
      if (this.level().isClientSide || !(source.getEntity() instanceof ServerPlayer hunter)) {
         return super.hurt(source, amount);
      }
      boolean front = this.off(hunter) < 75.0F;
      if (this.act() == GUARD && front) {
         this.sound(SoundEvents.ANVIL_PLACE, 0.5F, 1.9F);
         boolean done = super.hurt(source, amount * 0.2F);
         if (this.isAlive() && this.act() == GUARD && this.age > 5) {
            this.mark = hunter;
            this.act(ANSWER);
         }
         return done;
      }
      boolean open = this.open();
      boolean done = super.hurt(source, open ? amount * OPENED : amount);
      if (done && !open && this.off(hunter) > 110.0F) {
         // three in the back within two seconds: the oldest is what counts
         this.behind[0] = this.behind[1];
         this.behind[1] = this.behind[2];
         this.behind[2] = this.tickCount;
      }
      if (done && open) {
         Fx.shards((ServerLevel)this.level(), this.getX(), this.getY() + 1.6, this.getZ(), 5, 0.25, 0.25, GateS6Run.GOLD);
      }
      return done;
   }

   @Override
   protected void parried(ServerPlayer player) {
      GateS6Run run = this.run();
      if (run != null) {
         run.turned = player;
      }
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource source) {
      return SoundEvents.WOOL_HIT;
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SoundEvents.AMETHYST_BLOCK_RESONATE;
   }

   /** He does not fall: the ending has him stand where he stood. */
   @Override
   protected int dying() {
      return 1;
   }
}
