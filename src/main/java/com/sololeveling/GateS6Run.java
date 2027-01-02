package com.sololeveling;

import com.sololeveling.GateS6Forms.Form;
import com.sololeveling.GateS6Forms.Hit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** One party's time in gate s6: the swords he may take, those in the air, the echoes of a red gate, and what stands in the place. */
final class GateS6Run {
   /** The gate's two colours of light: now he, now you. */
   static final int CRIMSON = 0xFF2A3C, GOLD = 0xFFE9B0;
   private static final Map<GateStage, GateS6Run> ALL = new StageMap<>();

   /** A sword in the Round. */
   static final class Stand {
      /** 0 standing, 1 knocked over, 2 in his hand. */
      static final int HERE = 0, DOWN = 1, TAKEN = 2;
      final int kind;
      final double x, z;
      FloorProp prop;
      int left;

      Stand(int kind, double x, double z) {
         this.kind = kind;
         this.x = x;
         this.z = z;
      }

      boolean here() {
         return this.prop.state() == HERE;
      }
   }

   /** A sword in the air: straight, never faster or slower. Its art flies it by the same numbers ({@link #state}). */
   private final class Flight {
      final FloorMob by;
      final Vec3 from, way;
      final double speed, range, back;
      final float power;
      final FloorProp prop;
      final Set<UUID> hit = new HashSet<>();
      final Runnable returned;
      /** Going home, to whoever threw it. */
      boolean home;
      double gone;

      Flight(FloorMob by, Vec3 from, Vec3 way, double speed, double range, float power, double back, Runnable returned, FloorProp prop) {
         this.by = by;
         this.from = from;
         this.way = way.normalize();
         this.speed = speed;
         this.range = range;
         this.power = power;
         this.back = back;
         this.returned = returned;
         this.prop = prop;
      }

      /** False once it is over. */
      boolean tick() {
         if (!this.by.isAlive()) {
            return this.end();
         }
         Vec3 a = this.from.add(this.way.scale(this.gone));
         this.gone += this.speed;
         Vec3 b = this.from.add(this.way.scale(this.gone));
         if (this.home) {
            if (this.gone >= this.range) {
               GateS6Run.this.stage.hurt(this.by, (float)this.back);
               this.by.level().playSound(null, b.x, b.y, b.z, SoundEvents.TRIDENT_HIT, SoundSource.HOSTILE, 1.4F, 1.2F);
               Fx.slash((ServerLevel)this.by.level(), b.x, b.y, b.z, 2, 0.2, GOLD);
               if (this.returned != null) {
                  this.returned.run();
               }
               return this.end();
            }
            return true;
         }
         for (ServerPlayer player : GateS6Run.this.stage.hunters()) {
            if (this.hit.contains(player.getUUID()) || !this.touches(player, a, b)) {
               continue;
            }
            this.hit.add(player.getUUID());
            GateS6Run.this.turned = null;
            if (Fight.hurt(player, this.by.damageSources().mobAttack(this.by), this.by.power(this.power))) {
               Fight.throwBack(player, player.getX() - this.way.x, player.getZ() - this.way.z, 1.4, 0.24);
               GateS6Run.this.sound(SoundEvents.TRIDENT_HIT, player, 1.0F, 1.4F);
               return this.end();
            }
            if (GateS6Run.this.turned == player) {
               // met with a blade: it goes back the way it came
               Vec3 to = this.by.position().add(0, this.by.getBbHeight() * 0.6, 0);
               GateS6Run.this.homeward(this.by, b, to, this.back, this.returned);
               return this.end();
            }
         }
         if (this.gone >= this.range || GateS6Run.this.solid(b)) {
            Fx.shards((ServerLevel)this.by.level(), b.x, b.y, b.z, 5, 0.1, 0.2, 0xD6D9DC);
            this.by.level().playSound(null, b.x, b.y, b.z, SoundEvents.TRIDENT_HIT_GROUND, SoundSource.HOSTILE, 0.7F, 1.5F);
            return this.end();
         }
         return true;
      }

      private boolean touches(ServerPlayer player, Vec3 a, Vec3 b) {
         Vec3 mid = player.position().add(0, player.getBbHeight() * 0.55, 0), ab = b.subtract(a);
         double t = Math.clamp(mid.subtract(a).dot(ab) / Math.max(1.0E-6, ab.lengthSqr()), 0.0, 1.0);
         Vec3 near = a.add(ab.scale(t)).subtract(mid);
         return Math.hypot(near.x, near.z) < 0.95 && Math.abs(near.y) < 1.35;
      }

      private boolean end() {
         this.prop.discard();
         return false;
      }
   }

   /** The last blow of a chain, struck once more by nobody. */
   private record Echo(FloorMob by, Vec3 at, float yaw, Hit hit, int when) {
   }

   final GateStage stage;
   FloorProp vigil, hedge, near, giants, hall, company, own, candles, fallen;
   final List<Stand> stands = new ArrayList<>();
   private final List<Flight> flights = new ArrayList<>();
   private final List<Flight> coming = new ArrayList<>();
   private final List<Echo> echoes = new ArrayList<>();
   /** Who found the first sword: he will wait for them once. */
   UUID finder;
   /** Who turned a blade aside, while a blow is being reckoned. */
   ServerPlayer turned;
   /** Swords of the thousand sent back to him so far. */
   int sent;
   /** Where he stood when he stopped. */
   double endX, endY, endZ;
   int clock;

   private GateS6Run(GateStage stage) {
      this.stage = stage;
   }

   static GateS6Run of(GateStage stage) {
      return ALL.computeIfAbsent(stage, GateS6Run::new);
   }

   static void forget(GateStage stage) {
      ALL.remove(stage);
   }

   void tick() {
      this.clock++;
      if (this.stage.won) {
         return;
      }
      this.flights.removeIf(f -> !f.tick());
      this.flights.addAll(this.coming);
      this.coming.clear();
      for (Echo echo : List.copyOf(this.echoes)) {
         if (this.clock >= echo.when) {
            this.echoes.remove(echo);
            this.strike(echo);
         }
      }
      for (Stand stand : this.stands) {
         if (stand.left > 0 && --stand.left == 0) {
            stand.prop.state(Stand.HERE);
            this.stage.sound(SoundEvents.TRIDENT_HIT_GROUND, stand.x, 0.5, stand.z, 0.8F, 0.9F);
         }
      }
   }

   /** The fight is over: nothing may hang in the air. */
   void clear() {
      this.flights.forEach(f -> f.prop.discard());
      this.flights.clear();
      this.coming.clear();
      this.echoes.clear();
   }

   // ---------------------------------------------------------------- his swords

   /** Nine stands: long, twin, great, needle. */
   void raise() {
      double[] turns = {62, 96, 130, -160, 164, -130, -96, -62, -28};
      String[] shapes = {"stand_long", "stand_twin", "stand_great", "stand_needle"};
      for (int i = 0; i < turns.length; i++) {
         double a = Math.toRadians(turns[i]);
         Stand stand = new Stand(i % 4, Math.sin(a) * 16.5, Math.cos(a) * 16.5);
         stand.prop = this.stage.prop(shapes[stand.kind], stand.x, 0, stand.z, 0, Stand.HERE, 1.1F, 2.2F, (prop, hunter) -> this.topple(stand, hunter));
         this.stands.add(stand);
      }
   }

   private void topple(Stand stand, ServerPlayer hunter) {
      if (!stand.here() || this.stage.won) {
         return;
      }
      stand.prop.state(Stand.DOWN);
      stand.left = 800;
      this.stage.sound(SoundEvents.ANVIL_LAND, stand.x, 0.5, stand.z, 0.5F, 1.9F);
      this.stage.sound(SoundEvents.CHAIN_BREAK, stand.x, 0.5, stand.z, 1.2F, 0.8F);
      if (this.stage.lord() instanceof GateS6Thole thole && thole.isAlive()) {
         thole.robbed(hunter);
      }
   }

   /** The nearest of this kind that stands, or null. */
   Stand stand(int kind, double x, double z) {
      Stand best = null;
      for (Stand one : this.stands) {
         if (one.kind == kind && one.here() && (best == null || Math.hypot(one.x - x, one.z - z) < Math.hypot(best.x - x, best.z - z))) {
            best = one;
         }
      }
      return best;
   }

   // ---------------------------------------------------------------- in the air

   /** What a flung sword's art is told: hundredths of a block a tick, how it is tilted, whether its edge is lit. */
   static int state(double speed, double pitch, boolean lit) {
      return (lit ? 1_000_000 : 0) + (int)Math.round(pitch + 90) * 1000 + (int)Math.round(speed * 100);
   }

   private FloorProp drawn(Vec3 from, Vec3 way, double speed, boolean lit) {
      double flat = Math.hypot(way.x, way.z);
      float yaw = (float)Math.toDegrees(Mth.atan2(way.z, way.x)) - 90.0F;
      return this.stage.prop("flung", this.stage.x(from.x), this.stage.y(from.y), this.stage.z(from.z), yaw, state(speed, Math.toDegrees(Math.atan2(way.y, flat)), lit));
   }

   /** Throws one. {@code back}: what it costs its thrower, as a share of full health, if it is sent back; then {@code returned}. */
   void fling(FloorMob by, Vec3 from, Vec3 to, double speed, double range, float power, double back, Runnable returned) {
      Vec3 way = to.subtract(from);
      this.coming.add(new Flight(by, from, way, speed, range, power, back, returned, this.drawn(from, way, speed, false)));
   }

   private void homeward(FloorMob by, Vec3 from, Vec3 to, double back, Runnable returned) {
      Vec3 way = to.subtract(from);
      double speed = 1.6;
      Flight f = new Flight(by, from, way, speed, Math.max(1.0, way.length() - 0.4), 0.0F, back, returned, this.drawn(from, way, speed, false));
      f.home = true;
      this.coming.add(f);
   }

   private boolean solid(Vec3 at) {
      BlockPos pos = BlockPos.containing(at);
      var state = this.stage.level.getBlockState(pos);
      return !state.is(Blocks.BARRIER) && !state.getCollisionShape(this.stage.level, pos).isEmpty();
   }

   /** One of the thousand, hanging: it looks at its hunter until it goes. */
   FloorProp hang(Vec3 at, Vec3 to) {
      Vec3 way = to.subtract(at);
      return this.drawn(at, way, 0.0, false);
   }

   // ---------------------------------------------------------------- the echo

   void echo(FloorMob by, Hit hit) {
      this.echoes.add(new Echo(by, by.position(), by.getYRot(), hit, this.clock + 14));
      Vec3 at = by.position();
      FloorProp prop = this.stage.prop("pale", this.stage.x(at.x), this.stage.y(at.y), this.stage.z(at.z), by.getYRot(), hit.arc() > 90 ? 1 : 0);
      prop.passing(26);
      this.stage.level.playSound(null, at.x, at.y + 1.5, at.z, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.HOSTILE, 1.6F, 0.6F);
   }

   private void strike(Echo e) {
      if (!e.by.isAlive()) {
         return;
      }
      for (ServerPlayer player : this.stage.hunters()) {
         float to = (float)Math.toDegrees(Mth.atan2(player.getZ() - e.at.z, player.getX() - e.at.x)) - 90.0F;
         if (Math.hypot(player.getX() - e.at.x, player.getZ() - e.at.z) <= e.hit.reach() + 0.4 && Math.abs(Mth.wrapDegrees(to - e.yaw)) <= e.hit.arc() / 2.0 && Math.abs(player.getY() - e.at.y) < 3.5
            && Fight.hurt(player, e.by.damageSources().mobAttack(e.by), e.by.power((float)e.hit.power() * 0.6F))) {
            Fight.throwBack(player, e.at.x, e.at.z, 1.5, 0.3);
         }
      }
      double a = Math.toRadians(e.yaw);
      Fx.slash(this.stage.level, e.at.x - Math.sin(a) * 2, e.at.y + 1.3, e.at.z + Math.cos(a) * 2, 2, 0.4, 0xFFD8D0);
      this.stage.level.playSound(null, e.at.x, e.at.y + 1.5, e.at.z, SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.HOSTILE, 1.4F, 0.6F);
   }

   // ---------------------------------------------------------------- blows, for all who fight here

   /** What a blow of these numbers does now: everyone in its reach, its sound, its light. How many it hit. */
   static int blow(FloorMob mob, Hit hit, float times, SoundEvent sound, float pitch, int colour) {
      ServerLevel level = (ServerLevel)mob.level();
      int landed = mob.swing(hit.reach(), (float)hit.arc(), (float)hit.power() * times);
      Vec3 at = mob.ahead(Math.min(2.6, hit.reach() * 0.55));
      Fx.slash(level, at.x, at.y + mob.getBbHeight() * 0.55, at.z, hit.arc() > 180 ? 3 : 1, hit.arc() > 180 ? 1.2 : 0.25, colour);
      mob.sound(sound, 1.0F, pitch);
      return landed;
   }

   /**
    * One tick of a form: turns to whoever it is for, steps in, strikes. True in the tick its last blow lands. {@code turn}:
    * degrees a tick it may still turn while a blow is being drawn back.
    */
   static boolean play(FloorMob mob, Form form, ServerPlayer hunter, float turn, float times, SoundEvent sound, float pitch, int colour) {
      Hit next = null;
      for (Hit hit : form.hits) {
         if (hit.at() >= mob.age) {
            next = hit;
            break;
         }
      }
      if (next == null) {
         stand(mob);
         return false;
      }
      int left = next.at() - mob.age;
      if (hunter != null && left > 3) {
         mob.face(hunter.getX(), hunter.getZ(), turn);
      }
      if (left > 4 || left == 0) {
         stand(mob);
      }
      if (left <= 4 && left > 0 && next.step() > 0) {
         // no further than a blade's length before them
         double room = hunter == null ? next.step() : Math.min(next.step(), DeepBoss.flat(mob.getX(), mob.getZ(), hunter) - 1.9);
         if (room > 0.05) {
            go(mob, Math.min(next.step() / 4.0, room / left));
         } else {
            stand(mob);
         }
      }
      if (left == 0 && next.arc() > 0) {
         blow(mob, next, times, sound, pitch * (next == form.last() ? 0.82F : 1.0F), colour);
      }
      return left == 0 && next == form.last();
   }

   static void go(FloorMob mob, double speed) {
      double a = Math.toRadians(mob.getYRot());
      mob.getNavigation().stop();
      mob.move(MoverType.SELF, new Vec3(-Math.sin(a) * speed, 0.0, Math.cos(a) * speed));
      mob.setDeltaMovement(0.0, Math.min(0.0, mob.getDeltaMovement().y), 0.0);
      mob.hasImpulse = true;
   }

   static void stand(FloorMob mob) {
      mob.getNavigation().stop();
      mob.setDeltaMovement(0.0, Math.min(0.0, mob.getDeltaMovement().y), 0.0);
   }

   /** Round a hunter, blade towards them: {@code side} 1 or -1, {@code in} blocks a tick nearer (or, less than 0, further off). */
   static void circle(FloorMob mob, ServerPlayer hunter, int side, double pace, double in) {
      mob.getNavigation().stop();
      mob.face(hunter.getX(), hunter.getZ(), 16.0F);
      double dx = hunter.getX() - mob.getX(), dz = hunter.getZ() - mob.getZ(), l = Math.max(0.1, Math.hypot(dx, dz));
      dx /= l;
      dz /= l;
      Vec3 step = new Vec3(dx * in - dz * side * pace, 0.0, dz * in + dx * side * pace);
      // no further than a step down
      Vec3 to = mob.position().add(step.normalize().scale(0.8));
      BlockPos under = BlockPos.containing(to.x, mob.getY() - 0.2, to.z);
      if (mob.level().getBlockState(under).getCollisionShape(mob.level(), under).isEmpty() && mob.level().getBlockState(under.below()).getCollisionShape(mob.level(), under.below()).isEmpty()) {
         stand(mob);
         return;
      }
      mob.setDeltaMovement(step.x, Math.min(0.0, mob.getDeltaMovement().y), step.z);
      mob.hasImpulse = true;
   }

   // ---------------------------------------------------------------- a cut that crosses a line

   /** The warning: one thin line from its feet, as long as it will go. */
   static void line(FloorMob mob, double length, int colour) {
      ServerLevel level = (ServerLevel)mob.level();
      DustParticleOptions dust = new DustParticleOptions(Vec3.fromRGB24(colour).toVector3f(), 0.8F);
      double a = Math.toRadians(mob.getYRot()), shift = level.random.nextDouble() * 0.45;
      for (double d = 0.8 + shift; d <= length; d += 0.45) {
         double x = mob.getX() - Math.sin(a) * d, z = mob.getZ() + Math.cos(a) * d, y = ground(level, x, mob.getY(), z) + 0.25;
         for (ServerPlayer player : java.util.List.copyOf(level.players())) {
            if (player.distanceToSqr(x, y, z) < 48 * 48) {
               level.sendParticles(player, dust, true, x, y, z, 1, 0.0, 0.0, 0.0, 0.0);
            }
         }
      }
   }

   private static double ground(ServerLevel level, double x, double y, double z) {
      for (int k = 2; k >= -3; k--) {
         BlockPos pos = BlockPos.containing(x, y + k - 0.01, z);
         var shape = level.getBlockState(pos).getCollisionShape(level, pos);
         if (!shape.isEmpty() && !level.getBlockState(pos).is(Blocks.BARRIER)) {
            return pos.getY() + shape.max(net.minecraft.core.Direction.Axis.Y);
         }
      }
      return y;
   }

   /** One tick of the crossing: moves so far along where it looks and cuts whoever is beside the line, each once. */
   static void cross(FloorMob mob, double blocks, double half, float power, Set<UUID> hit) {
      Vec3 a = mob.position();
      double t = Math.toRadians(mob.getYRot()), dx = -Math.sin(t), dz = Math.cos(t);
      go(mob, blocks);
      double gone = Math.max(1.5, (mob.getX() - a.x) * dx + (mob.getZ() - a.z) * dz + 0.8);
      for (ServerPlayer player : mob.hunters(blocks + 8.0)) {
         double rx = player.getX() - a.x, rz = player.getZ() - a.z, along = rx * dx + rz * dz, off = Math.abs(rx * dz - rz * dx);
         if (hit.contains(player.getUUID()) || along < -0.8 || along > gone || off > half + 0.3 || Math.abs(player.getY() - mob.getY()) > 2.6) {
            continue;
         }
         hit.add(player.getUUID());
         Fx.slash((ServerLevel)mob.level(), player.getX(), player.getY() + 1.1, player.getZ(), 2, 0.3, CRIMSON);
         if (Fight.hurt(player, mob.damageSources().mobAttack(mob), mob.power(power))) {
            Wounds.add(player, Wounds.Kind.BLEED, mob, 1);
         }
      }
      Vec3 mid = a.add(mob.position()).scale(0.5);
      Fx.slash((ServerLevel)mob.level(), mid.x, mid.y + mob.getBbHeight() * 0.5, mid.z, 1, 0.2, 0xFFF6E0);
   }

   // ---------------------------------------------------------------- the place

   void barrier(int x0, int y0, int z0, int x1, int y1, int z1, boolean up) {
      for (BlockPos at : BlockPos.betweenClosed(x0, y0, z0, x1, y1, z1)) {
         BlockPos pos = this.stage.middle.offset(at);
         var state = this.stage.level.getBlockState(pos);
         if (up ? state.isAir() : state.is(Blocks.BARRIER)) {
            this.stage.level.setBlock(pos, (up ? Blocks.BARRIER : Blocks.AIR).defaultBlockState(), 2);
         }
      }
   }

   private void sound(SoundEvent sound, Mob at, float volume, float pitch) {
      at.level().playSound(null, at.getX(), at.getY() + 1, at.getZ(), sound, SoundSource.HOSTILE, volume, pitch);
   }

   private void sound(SoundEvent sound, ServerPlayer at, float volume, float pitch) {
      at.level().playSound(null, at.getX(), at.getY() + 1, at.getZ(), sound, SoundSource.HOSTILE, volume, pitch);
   }
}
