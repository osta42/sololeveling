package com.sololeveling;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import java.util.function.Consumer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/**
 * The server's side of the worlds of gate s5, for one party (docs/gates/s5-orrery.md, sections 2, 3 and 7): how fast each
 * goes, which have locked on to the next, who is carried, and what lands on ground that travels.
 */
final class GateS5Gears {
   private static final Map<GateStage, GateS5Gears> ALL = new WeakHashMap<>();
   /** The still table, where a creature may stand as on a world. */
   static final int TABLE = 5;
   static final int WARN = 0xFF3B5C;

   private static final class Mark {
      int way, left;
      double x, y, z;
      Consumer<Vec3> then;
   }

   final GateStage stage;
   final GateS5Orbit.Sky sky;
   private final FloorProp[] gears = new FloorProp[GateS5Orbit.WAYS];
   /** This one goes with the next inward from now on. */
   final boolean[] locked = new boolean[GateS5Orbit.WAYS];
   private final boolean[] won = new boolean[GateS5Orbit.WAYS];
   private final List<Mark> marks = new ArrayList<>();
   final List<GateS5Ways> feet = new ArrayList<>();
   private final Map<UUID, Integer> last = new HashMap<>();
   private final double[] turned = new double[GateS5Orbit.WAYS];
   private int docking = -1, dockLeft;
   private double dockSpeed;
   /** The table's outer plates are gone. */
   boolean hub;
   /** The first world has left the quay. */
   boolean away;
   private int aboard;

   private GateS5Gears(GateStage stage) {
      this.stage = stage;
      this.sky = new GateS5Orbit.Sky(stage.middle, stage.arrangement);
   }

   static GateS5Gears of(GateStage stage) {
      return ALL.get(stage);
   }

   /** Puts the machine together. {@code line}: all worlds stand in line to the quay. */
   static GateS5Gears begin(GateStage stage, boolean line) {
      GateS5Gears g = new GateS5Gears(stage);
      ALL.put(stage, g);
      GateS5Orbit.SERVER.removeIf(s -> s.middle.equals(stage.middle));
      GateS5Orbit.SERVER.add(g.sky);
      for (int i = 0; i < GateS5Orbit.WAYS; i++) {
         double speed = i == GateS5Orbit.COMET || !line && i > 0 ? g.cruise(i) : 0.0, angle = line && i < GateS5Orbit.COMET ? 90.0 : GateS5Orbit.START[stage.arrangement][i];
         g.gears[i] = stage.prop("gear" + i + stage.arrangement, 0, 0, 0, 0, GateS5Orbit.state(angle, speed, 0)).size(GateS5Orbit.size(speed));
         g.sky.put(i, angle, true);
         g.sky.there[i] = true;
      }
      return g;
   }

   static void end(GateStage stage) {
      GateS5Gears g = ALL.remove(stage);
      if (g != null) {
         GateS5Orbit.SERVER.remove(g.sky);
      }
   }

   // ---------------------------------------------------------------- speeds

   double cruise(int way) {
      return GateS5Orbit.CRUISE[way] * (this.stage.arrangement == 0 ? 1.0 : -1.0);
   }

   double pace(int way) {
      FloorProp gear = this.gears[way];
      return GateS5Orbit.pace(gear.state(), gear.size(), gear.since(0.0F));
   }

   private double wants(int way) {
      return GateS5Orbit.speed(this.gears[way].state());
   }

   private boolean steady(int way) {
      return this.gears[way].since(0.0F) >= GateS5Orbit.EASE;
   }

   void speed(int way, double speed) {
      this.set(way, this.sky.angle[way], this.pace(way), speed, GateS5Orbit.mode(this.gears[way].state()));
   }

   private void set(int way, double angle, double from, double to, int mode) {
      this.gears[way].size(GateS5Orbit.size(from)).state(GateS5Orbit.state(angle, to, mode));
   }

   /** Every world goes its own way again. */
   void loose() {
      this.docking = -1;
      for (int i = 0; i < GateS5Orbit.COMET; i++) {
         this.locked[i] = this.won[i] = false;
         this.speed(i, this.cruise(i));
      }
      this.away = true;
   }

   /** This world is won: it falls in with the next as soon as it can. */
   void fallIn(int way) {
      this.won[way] = true;
   }

   boolean line() {
      return this.locked[0] && this.locked[1] && this.locked[2] && this.docking < 0;
   }

   private int outermost(int way) {
      while (way > 0 && this.locked[way - 1]) {
         way--;
      }
      return way;
   }

   private void dock() {
      if (this.docking >= 0) {
         int way = this.docking, to = way + 1;
         this.dockLeft--;
         if (this.dockLeft == GateS5Orbit.EASE) {
            for (int i = this.outermost(way); i <= way; i++) {
               this.set(i, this.sky.angle[i], this.dockSpeed, this.wants(to), 0);
            }
         } else if (this.dockLeft <= 0) {
            for (int i = this.outermost(way); i <= way; i++) {
               this.set(i, this.sky.angle[to], this.wants(to), this.wants(to), 0);
            }
            this.locked[way] = true;
            this.docking = -1;
            double a = Math.toRadians(this.sky.angle[to]), r = (GateS5Orbit.RADIUS[way] + GateS5Orbit.RADIUS[to]) / 2.0;
            this.stage.sound(SoundEvents.ANVIL_LAND, Math.cos(a) * r, 0, Math.sin(a) * r, 5.0F, 0.5F);
            this.stage.sound(SoundEvents.BELL_BLOCK, Math.cos(a) * r, 0, Math.sin(a) * r, 6.0F, 0.6F + 0.12F * way);
         }
         return;
      }
      for (int way = 0; way < 3; way++) {
         int to = way + 1;
         if (!this.won[way] || this.locked[way] || !this.steady(to) || !this.steady(way) || !this.sky.there[to] || !this.sky.there[way]) {
            continue;
         }
         double had = this.pace(way), will = this.wants(to), gap = Mth.wrapDegrees(this.sky.angle[to] - this.sky.angle[way]);
         // no faster than a block a tick for whoever is still out there
         double most = Math.min(1.55, Math.toDegrees(1.0 / GateS5Orbit.RADIUS[this.outermost(way)]));
         for (int ticks = 120; ticks < 2400; ticks += 10) {
            double best = 99;
            for (int k = -2; k <= 2; k++) {
               double v = (gap + will * ticks + 360.0 * k - 20.0 * (had + will)) / (ticks - 40.0);
               best = Math.abs(v) < Math.abs(best) ? v : best;
            }
            if (Math.abs(best) <= most) {
               this.docking = way;
               this.dockLeft = ticks;
               this.dockSpeed = Math.rint(best * 10000.0) / 10000.0;
               for (int i = this.outermost(way); i <= way; i++) {
                  this.set(i, this.sky.angle[i], had, this.dockSpeed, 0);
               }
               this.stage.sound(SoundEvents.CHAIN_BREAK, this.sky.x[way], 0, this.sky.z[way], 4.0F, 0.5F);
               return;
            }
         }
      }
   }

   /** All worlds come to rest at this angle after so many ticks, the outermost first. */
   void rest(double angle, int ticks, int apart) {
      this.docking = -1;
      for (int i = 0; i < GateS5Orbit.COMET; i++) {
         int way = i, left = ticks + apart * i;
         this.won[i] = false;
         this.locked[i] = false;
         double had = this.pace(i), gap = Mth.wrapDegrees(angle - this.sky.angle[i]), v = (gap - 20.0 * had) / (left - 40.0);
         this.set(i, this.sky.angle[i], had, v, 0);
         this.stage.after(left - 40, () -> this.set(way, this.sky.angle[way], v, 0.0, 0));
         this.stage.after(left, () -> this.set(way, angle, 0.0, 0.0, 0));
      }
   }

   // ---------------------------------------------------------------- a world out of the machine

   /** It falls out: nothing bears anyone there any more. */
   void drop(int way) {
      this.set(way, this.sky.angle[way], this.pace(way), this.wants(way), 1);
      this.stage.sound(SoundEvents.CHAIN_BREAK, this.sky.x[way], 0, this.sky.z[way], 5.0F, 0.5F);
   }

   /** It is about to: its art shakes it. */
   void shake(int way) {
      this.set(way, this.sky.angle[way], this.pace(way), this.wants(way), 3);
   }

   void raise(int way) {
      if (GateS5Orbit.mode(this.gears[way].state()) == 3) {
         this.set(way, this.sky.angle[way], this.pace(way), this.wants(way), 0);
      }
      if (GateS5Orbit.mode(this.gears[way].state()) == 1) {
         this.set(way, this.sky.angle[way], this.pace(way), this.wants(way), 2);
         this.stage.sound(SoundEvents.PISTON_EXTEND, this.sky.x[way], 0, this.sky.z[way], 5.0F, 0.5F);
      }
   }

   /** Degrees between two worlds as seen from the sun. */
   double apart(int a, int b) {
      return Mth.wrapDegrees(this.sky.angle[a] - this.sky.angle[b]);
   }

   // ---------------------------------------------------------------- every tick

   void tick() {
      for (int i = 0; i < GateS5Orbit.WAYS; i++) {
         FloorProp gear = this.gears[i];
         double since = gear.since(0.0F), now = GateS5Orbit.angle(gear.state(), gear.size(), since);
         this.turned[i] += Math.abs(Mth.wrapDegrees(now - this.sky.angle[i]));
         this.sky.put(i, now, false);
         int mode = GateS5Orbit.mode(gear.state());
         this.sky.there[i] = GateS5Orbit.sunk(mode, since) < 0.05;
         if (mode == 2 && since >= GateS5Orbit.SINKS) {
            this.set(i, now, this.pace(i), this.wants(i), 0);
         }
      }
      this.oil();
      this.comet();
      if (!this.stage.won) {
         this.leave();
         this.dock();
      }
      this.feet.removeIf(f -> f.mob.isRemoved());
      for (GateS5Ways f : this.feet) {
         f.carried(this);
      }
      for (Mark m : List.copyOf(this.marks)) {
         if (--m.left <= 0) {
            this.marks.remove(m);
            m.then.accept(this.world(m.way, m.x, m.y, m.z));
         }
      }
      for (ServerPlayer player : this.stage.everyone()) {
         if (player.onGround()) {
            int way = this.under(player);
            if (way >= 0) {
               this.last.put(player.getUUID(), way);
            }
         }
      }
   }

   /** The comet is slow at both quays. */
   private void comet() {
      double a = Mth.positiveModulo(this.sky.angle[GateS5Orbit.COMET], 180.0), near = Math.abs(a - 90.0), usual = this.cruise(GateS5Orbit.COMET);
      if (this.stage.won || !this.steady(GateS5Orbit.COMET)) {
         return;
      }
      double want = near < 9.0 ? usual * 0.16 : usual;
      if (Math.abs(this.wants(GateS5Orbit.COMET) - want) > 0.001) {
         this.speed(GateS5Orbit.COMET, want);
      }
   }

   /** The first world stands at the quay until hunters are on it. */
   private void leave() {
      if (this.away || this.stage.clear == GateRoll.Clear.HOLD) {
         return;
      }
      int on = 0, all = 0;
      for (ServerPlayer hunter : this.stage.hunters()) {
         all++;
         on += this.under(hunter) == 0 ? 1 : 0;
      }
      this.aboard = on == 0 ? 0 : this.aboard + (on >= all ? 6 : 1);
      if (this.aboard > 200) {
         this.away = true;
         this.speed(0, this.cruise(0));
         this.stage.sound(SoundEvents.CHAIN_BREAK, 0, 0, 99, 3.0F, 0.5F);
         this.stage.sound(SoundEvents.BEACON_ACTIVATE, 0, 0, 88, 4.0F, 0.5F);
      }
   }

   // ---------------------------------------------------------------- places

   /** A place on a world (or the table) as it is now in the level. */
   Vec3 world(int way, double x, double y, double z) {
      return way < 0 || way >= TABLE ? this.stage.world(x, y, z) : this.stage.world(x + this.sky.x[way], y, z + this.sky.z[way]);
   }

   double localX(int way, double worldX) {
      return this.stage.x(worldX) - (way < 0 || way >= TABLE ? 0.0 : this.sky.x[way]);
   }

   double localZ(int way, double worldZ) {
      return this.stage.z(worldZ) - (way < 0 || way >= TABLE ? 0.0 : this.sky.z[way]);
   }

   /** The world under this hunter, {@link #TABLE}, or -1. In the air: the one they are over. */
   int under(net.minecraft.world.entity.Entity who) {
      double x = this.stage.x(who.getX()), y = this.stage.y(who.getY()), z = this.stage.z(who.getZ());
      int way = this.sky.under(x, y, z, 0.35);
      return way >= 0 ? way : Math.hypot(x, z) < 14.6 && y > -1 && y < 12 ? TABLE : y > -3 && y < 7.5 ? this.sky.over(x, z) : -1;
   }

   /** Where feet stand on this column of a world or the table, or -9. */
   double top(int way, int x, int z) {
      if (way == TABLE) {
         return Math.hypot(x, z) > 14.4 || this.hub && GateS5Place.falls(x, z) ? -9.0 : GateS5Place.horn(x, z) ? 9.0 : 0.0;
      }
      return !this.sky.there[way] ? -9.0 : this.sky.world(way).top(x, z) + GateS5Orbit.y(way);
   }

   int radius(int way) {
      return way == TABLE ? 14 : this.sky.world(way).r;
   }

   /** Something high enough between two places of one world to stop a blow at this height. */
   boolean covered(int way, double x0, double z0, double x1, double z1, double height) {
      double far = Math.hypot(x1 - x0, z1 - z0);
      for (double d = 0.8; d < far - 0.6; d += 0.4) {
         double t = d / far;
         double top = this.top(way, Mth.floor(x0 + (x1 - x0) * t + 0.5), Mth.floor(z0 + (z1 - z0) * t + 0.5));
         if (top > height) {
            return true;
         }
      }
      return false;
   }

   /** One who fell is set down on the world they were on, or where the fight is. */
   void back(ServerPlayer player) {
      if (!this.last.containsKey(player.getUUID())) {
         return;
      }
      int way = this.last.get(player.getUUID());
      if (this.stage.lord() != null && this.stage.lord().isAlive() && !this.hub) {
         way = TABLE;
      }
      if (way < TABLE && !this.sky.there[way]) {
         way = this.hub && this.sky.there[3] ? 3 : this.sky.there[2] ? 2 : TABLE;
      }
      int r = this.radius(way);
      for (int far = 0; far < r; far++) {
         for (int k = 0; k < 8; k++) {
            int x = (int)Math.round(Math.cos(k * 0.785) * far), z = (int)Math.round(Math.sin(k * 0.785) * far);
            double top = this.top(way, x, z);
            if (top > -1 && top < 1.0 + (way < TABLE ? GateS5Orbit.y(way) : 0)) {
               Vec3 at = this.world(way, x, top + 0.6, z);
               player.teleportTo(this.stage.level, at.x, at.y, at.z, player.getYRot(), player.getXRot());
               player.fallDistance = 0.0F;
               return;
            }
         }
      }
   }

   // ---------------------------------------------------------------- what lands on ground that travels

   /** Something drawn that rides with a world. Its place is the world's own; the art moves it. */
   FloorProp lay(String shape, int way, double x, double y, double z, int state, float size, int ticks) {
      return this.stage.prop(shape, x, y, z, 0, state << 3 | Math.min(way, TABLE) + 1).size(size).passing(ticks);
   }

   void after(int way, double x, double y, double z, int ticks, Consumer<Vec3> then) {
      Mark m = new Mark();
      m.way = way;
      m.x = x;
      m.y = y;
      m.z = z;
      m.left = ticks;
      m.then = then;
      this.marks.add(m);
   }

   /** A ring on the ground, as wide as it says, that rides with it; then the blow. The place is in the level, as it is now. */
   void mark(DeepBoss by, double wx, double wy, double wz, double radius, int ticks, float power, Consumer<Vec3> then) {
      double x = this.stage.x(wx), y = this.stage.y(wy), z = this.stage.z(wz);
      int way = Math.hypot(x, z) < 14.6 ? TABLE : this.sky.over(x, z);
      double u = this.localX(way, wx), w = this.localZ(way, wz);
      double top = way < 0 ? -9 : this.top(way, Mth.floor(u + 0.5), Mth.floor(w + 0.5));
      double foot = top > -1 && top < 6 ? top : Math.max(0.0, y);
      this.lay("mark", way < 0 ? TABLE : way, u, foot + 0.06, w, Math.min(ticks, 255), (float)radius, ticks + 6);
      this.after(way, u, foot, w, ticks, at -> {
         if (!by.isAlive() || this.stage.won) {
            return;
         }
         Fx.ring(this.stage.level, at.x, at.y + 0.2, at.z, WARN);
         Fight.burst(by, at.x, at.y, at.z, radius, by.power(power), by.throwing());
         if (then != null) {
            then.accept(at);
         }
      });
   }

   /** A strip on the ground from here this way, riding with it: a warning alone. Yaw as a creature's. */
   FloorProp lane(int way, double wx, double wy, double wz, float yaw, double length, double width, int ticks) {
      int turn = Mth.floor(Mth.positiveModulo(yaw, 360.0F)), state = Math.min(ticks, 127) | turn << 7 | Math.min(31, (int)Math.round(length)) << 16 | Math.min(31, (int)Math.round(width * 4)) << 21;
      return this.lay("lane", way < 0 ? TABLE : way, this.localX(way, wx), this.stage.y(wy) + 0.07, this.localZ(way, wz), state, 1.0F, ticks + 4);
   }

   // ---------------------------------------------------------------- oil

   private static final class Pool {
      int way, left;
      double x, y, z;
      FloorProp prop;
      boolean lit;
   }

   private final List<Pool> pools = new ArrayList<>();

   void spill(FloorMob by, Vec3 at) {
      double x = this.stage.x(at.x), z = this.stage.z(at.z);
      Pool p = new Pool();
      p.way = Math.hypot(x, z) < 14.6 ? TABLE : this.sky.over(x, z);
      if (p.way < 0) {
         return;
      }
      p.x = this.localX(p.way, at.x);
      p.y = this.stage.y(at.y);
      p.z = this.localZ(p.way, at.z);
      p.left = 160;
      p.prop = this.lay("pool", p.way, p.x, p.y + 0.02, p.z, 0, 1.1F, 164);
      this.pools.add(p);
   }

   /** Oil that does not burn yet lies this near. */
   boolean pool(Vec3 at, double reach) {
      return this.pools.stream().anyMatch(p -> !p.lit && p.left > 40 && this.world(p.way, p.x, p.y, p.z).distanceTo(at) < reach);
   }

   /** Every pool near here goes up a little later. */
   void light(DeepBoss by, Vec3 at, double reach) {
      for (Pool p : this.pools) {
         if (!p.lit && this.world(p.way, p.x, p.y, p.z).distanceTo(at) < reach) {
            p.lit = true;
            p.left = 44;
            p.prop.state(1 << 3 | p.way + 1);
            Vec3 on = this.world(p.way, p.x, p.y, p.z);
            this.mark(by, on.x, on.y, on.z, 2.0, 26, 1.0F, q -> this.stage.level.playSound(null, q.x, q.y, q.z, SoundEvents.FIRECHARGE_USE, net.minecraft.sounds.SoundSource.HOSTILE, 1.4F, 0.7F));
         }
      }
   }

   private void oil() {
      this.pools.removeIf(p -> {
         if (--p.left <= 0) {
            p.prop.discard();
            return true;
         }
         return false;
      });
      if (this.stage.age % 5 == 0) {
         for (Pool p : this.pools) {
            Vec3 at = this.world(p.way, p.x, p.y, p.z);
            for (ServerPlayer hunter : this.stage.hunters()) {
               if (!p.lit && Math.hypot(hunter.getX() - at.x, hunter.getZ() - at.z) < 1.8 && Math.abs(hunter.getY() - at.y) < 1.0) {
                  hunter.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN, 14, 1, false, false));
               }
            }
         }
      }
   }
}
