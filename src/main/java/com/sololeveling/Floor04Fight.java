package com.sololeveling;

import static com.sololeveling.Floor04Ground.*;

import com.sololeveling.Floor04Beasts.Beast;
import com.sololeveling.Floor04Beasts.Hark;
import com.sololeveling.Floor04Beasts.Shorn;
import com.sololeveling.Floor04Beasts.Yoked;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.game.ClientboundStopSoundPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * One fight in the Kennels: five groups in order, the shutters they come out by, the great cage's moment, and the meat.
 * The first beasts run in the middle walk, behind the bars, on whichever side the hunter takes.
 */
final class Floor04Fight {
   /** What the hall is told: 0 as it is, 1 the lamps dimmed, 2 won; and the moment, from its first second to its last. */
   static final int CALM = 0, DIM = 1, WON = 2;
   private static final int SET = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SUPPRESS_DROPS;
   final FloorStage stage;
   final Floor04Net net;
   /** Where fresh meat lies, or null. Each fall is a new one. */
   Vec3 meat;
   private int meatLeft;
   private final FloorProp[] shutters = new FloorProp[SHUTTERS.length];
   /** Ticks until a shutter comes down again, 0 for one that is down, -1 for one that stays up. */
   private final int[] up = new int[SHUTTERS.length];
   private FloorProp hall, wheel, gate;
   private int side, group, since, moment = -1, falls, fall = 200, noise = 160, waited;
   private boolean opened, third, seen;
   private int mask, mode;
   private double phase;

   Floor04Fight(FloorStage stage) {
      this.stage = stage;
      this.doors();
      this.net = new Floor04Net(stage.level, stage.middle);
   }

   // ---------------------------------------------------------------- doors

   private void block(int x, int y, int z, BlockState state) {
      BlockPos pos = this.stage.middle.offset(x, y, z);
      if (this.stage.level.getBlockState(pos) != state) {
         this.stage.level.setBlock(pos, state, SET);
      }
   }

   /** All shut, all lamps as they were: the last fight may have been here. */
   private void doors() {
      for (int i = 0; i < SHUTTERS.length; i++) {
         this.shut(i, true);
      }
      this.southGate(true);
      for (int k = 0; k < 16; k++) {
         this.lamp(k, Floor04.burns(k) ? 15 : 7);
      }
   }

   private void shut(int i, boolean shut) {
      BlockState state = (shut ? Blocks.BARRIER : Blocks.AIR).defaultBlockState();
      int cx = (int)Math.round(x(MIDDLE_IN, SHUTTERS[i])), cz = (int)Math.round(z(MIDDLE_IN, SHUTTERS[i]));
      for (int x = cx - 5; x <= cx + 5; x++) {
         for (int z = cz - 5; z <= cz + 5; z++) {
            if (shutter(x, z, SHUTTERS[i])) {
               for (int y = 0; y < 4; y++) {
                  this.block(x, y, z, state);
               }
            }
         }
      }
   }

   private void southGate(boolean shut) {
      BlockState state = (shut ? Blocks.BARRIER : Blocks.AIR).defaultBlockState();
      for (int x = -6; x <= 6; x++) {
         for (int y = 0; y < 8; y++) {
            BlockState there = this.stage.level.getBlockState(this.stage.middle.offset(x, y, 38));
            if (there.isAir() || there.is(Blocks.BARRIER)) {
               this.block(x, y, 38, state);
            }
         }
      }
   }

   private void lamp(int k, int level) {
      double b = 11.25 + k * 22.5;
      this.block((int)Math.round(x(OUTER_WALK, b)), 11, (int)Math.round(z(OUTER_WALK, b)), Floor04.light(level));
   }

   /** A chain runs, then the shutter goes up; it falls again when they are through, or stays. */
   private void raise(int bearing, boolean stays) {
      int i = Arrays.binarySearch(SHUTTERS, bearing);
      double x = x(MIDDLE_IN, bearing), z = z(MIDDLE_IN, bearing);
      this.stage.sound(SoundEvents.CHAIN_PLACE, x, 5, z, 2.0F, .7F);
      this.stage.sound(SoundEvents.CHAIN_STEP, x, 5, z, 2.0F, .5F);
      if (this.up[i] != 0) {
         this.up[i] = stays ? -1 : Math.max(this.up[i], 120);
         return;
      }
      this.up[i] = stays ? -1 : 120;
      this.stage.after(12, () -> {
         this.shutters[i].state(1);
         this.stage.sound(SoundEvents.IRON_DOOR_OPEN, x, 2, z, 2.4F, .5F);
         this.stage.sound(SoundEvents.CHAIN_HIT, x, 5, z, 2.4F, .6F);
      });
      this.stage.after(26, () -> this.shut(i, false));
   }

   private void shutters() {
      for (int i = 0; i < SHUTTERS.length; i++) {
         if (this.up[i] <= 0) {
            continue;
         }
         double x = x(MIDDLE_IN, SHUTTERS[i]), z = z(MIDDLE_IN, SHUTTERS[i]);
         if (--this.up[i] == 0) {
            int bearing = SHUTTERS[i];
            boolean busy = this.stage.near(x, z, 3.4) || this.awake().stream().anyMatch(b -> !b.route.isEmpty() && b.door == bearing || Math.hypot(this.stage.x(b.getX()) - x, this.stage.z(b.getZ()) - z) < 3.4);
            if (busy) {
               this.up[i] = 20;
            } else {
               this.shut(i, true);
               this.shutters[i].state(2);
               this.stage.sound(SoundEvents.IRON_DOOR_CLOSE, x, 1, z, 2.4F, .5F);
            }
         }
      }
   }

   // ---------------------------------------------------------------- the pack

   /** All beasts of the floor that live and are not asleep. */
   List<Beast> awake() {
      List<Beast> all = new ArrayList<>();
      for (int g = 0; g <= 5; g++) {
         for (FloorMob mob : this.stage.group(g)) {
            if (mob instanceof Beast one && !one.asleep()) {
               all.add(one);
            }
         }
      }
      return all;
   }

   /** Two at a time on one hunter; the others wait on their sides. */
   boolean mayStrike(Beast beast, ServerPlayer hunter) {
      int before = 0;
      double mine = beast.distanceToSqr(hunter);
      for (Beast other : this.awake()) {
         if (other != beast && other.nearest() == hunter && other.route.isEmpty() && !(other instanceof Hark hark && hark.hanging()) && !(other instanceof Shorn shorn && shorn.prowl)
            && (other.busy() || !beast.busy() && other.distanceToSqr(hunter) < mine - 1)) {
            before++;
         }
      }
      return before < 2;
   }

   void fallen(Shorn one) {
      for (Beast other : this.awake()) {
         if (other instanceof Shorn shorn && shorn != one && shorn.distanceTo(one) < 24) {
            shorn.bereft();
         }
      }
   }

   void called(Hark hark) {
      for (Beast other : this.awake()) {
         if (other instanceof Shorn shorn && shorn.distanceTo(hark) < 30) {
            shorn.called = true;
         }
      }
   }

   private Shorn shorn(int group, double r, double bearing, double y) {
      return this.stage.add(group, Floor04.shorn.get(), x(r, bearing), y, z(r, bearing), (float)bearing + 90);
   }

   private Hark hark(int group, double ring, double bearing, double lintel) {
      Hark one = this.stage.add(group, Floor04.hark.get(), x(ring, bearing), Hark.asleepAt(lintel), z(ring, bearing), (float)bearing);
      if (one != null) {
         one.hang(ring, bearing, lintel);
      }
      return one;
   }

   void begin() {
      this.hall = this.stage.prop("hall", 0, 0, 0, 0, CALM);
      this.wheel = this.stage.prop("wheel", 0, 20, 0, 0, 0);
      this.gate = this.stage.prop("gate", 0, 0, 38, 0, 0);
      for (int i = 0; i < SHUTTERS.length; i++) {
         this.shutters[i] = this.stage.prop("shutter", x(MIDDLE_IN, SHUTTERS[i]), 0, z(MIDDLE_IN, SHUTTERS[i]), SHUTTERS[i], 0);
      }
      for (double[] at : LEVERS) {
         FloorProp haunch = this.stage.prop("load", x(at[1], at[0]), 0, z(at[1], at[0]), 0, 10).size(.7F);
         this.stage.prop("lever", x(at[2], at[0]), 0, z(at[2], at[0]), (float)at[0], 0, 1.0F, 2.4F, (lever, hunter) -> {
            if (lever.state() == 0) {
               lever.state(1);
               this.stage.sound(SoundEvents.LEVER_CLICK, x(at[2], at[0]), 1, z(at[2], at[0]), 1.6F, .6F);
               this.stage.sound(SoundEvents.CHAIN_FALL, x(at[1], at[0]), 6, z(at[1], at[0]), 2.0F, .6F);
               haunch.state(11);
               this.drop(x(at[1], at[0]), 0, z(at[1], at[0]), 2.0, 24, haunch);
            }
         });
      }
      // the first five run or sleep behind the bars; the hunter chooses the side they come out on
      this.shorn(1, MIDDLE_WALK, 192, 0);
      this.shorn(1, MIDDLE_WALK, 169, 0);
      this.shorn(2, MIDDLE_WALK, 262, 0);
      this.shorn(2, MIDDLE_WALK, 98, 0);
      this.hark(2, 45.6, 297, 7);
      this.shorn(3, MIDDLE_WALK, 332, 0);
      this.shorn(3, MIDDLE_WALK, 28, 0);
      this.hark(3, 41.6, 22, 7);
      this.stage.add(4, Floor04.yoked.get(), x(MIDDLE_WALK, 48), 0, z(MIDDLE_WALK, 48), 48 - 90);
      this.shorn(4, 22, 51.7, 0);
      Yoked last = this.stage.add(5, Floor04.yoked.get(), 0, PIT_FLOOR, 1.6, 180);
      if (last != null) {
         last.meal = true;
         last.flag(0, true);
      }
      this.shorn(5, 10, 328, PIT_FLOOR);
      this.shorn(5, 10, 32, PIT_FLOOR);
      this.hark(5, 17.9, 9, 4);
   }

   private int left(int group) {
      return this.stage.group(group).size();
   }

   /** Out through the cage at this bearing: behind the bars, the hole, the walk. */
   private void release(Shorn one, int bearing) {
      if (one.asleep()) {
         one.rouse();
      }
      one.prowl = false;
      if (!this.shutIn(one)) {
         return;
      }
      this.raise(bearing, false);
      one.route.clear();
      one.door = bearing;
      double from = this.net.bearingOf(one.position()), way = turn(bearing - from);
      for (int i = 1; i < Math.abs(way) / 15; i++) {
         double b = from + Math.signum(way) * 15 * i;
         one.route.add(this.net.world(x(MIDDLE_WALK, b), 0, z(MIDDLE_WALK, b)));
      }
      one.route.add(this.net.world(x(MIDDLE_WALK + 1, bearing), 0, z(MIDDLE_WALK + 1, bearing)));
      this.stage.after(30, () -> {
         one.route.add(this.net.world(x(36, bearing), 0, z(36, bearing)));
         one.route.add(this.net.world(x(42.4, bearing), 0, z(42.4, bearing)));
      });
   }

   /** Is it still behind the bars of the middle walk? */
   private boolean shutIn(Beast one) {
      double r = this.net.r(one.position());
      return !this.opened && r > INNER_OUT && r < MIDDLE_IN;
   }

   /** One that was woken through the bars and has no way out gets one, by the nearest shutter. */
   private void strays() {
      if (this.since % 60 != 59 || this.opened) {
         return;
      }
      for (Beast beast : this.awake()) {
         if (beast instanceof Shorn one && !one.prowl && one.route.isEmpty() && this.shutIn(one) && this.stage.everyone().stream().noneMatch(h -> this.net.r(h.position()) < MIDDLE_IN)) {
            int best = SHUTTERS[0];
            for (int b : SHUTTERS) {
               if (Math.abs(turn(b - this.net.bearingOf(one.position()))) < Math.abs(turn(best - this.net.bearingOf(one.position())))) {
                  best = b;
               }
            }
            this.release(one, best);
         }
      }
   }

   private List<Shorn> shorn(int group) {
      return this.stage.group(group).stream().filter(Shorn.class::isInstance).map(Shorn.class::cast).toList();
   }

   private void prowl(int group, double first, double second) {
      int n = 0;
      for (Shorn one : this.shorn(group)) {
         if (one.asleep()) {
            one.prowl = true;
            one.beside = n++ == 0 ? first : second;
            one.rouse();
         }
      }
   }

   /** The bearing on this side of the hall for one given for the west. */
   private int here(int west) {
      return this.side < 0 ? west : 360 - west;
   }

   // ---------------------------------------------------------------- the clock

   void tick() {
      this.shutters();
      this.eaten();
      this.air();
      if (this.stage.won) {
         return;
      }
      this.since++;
      List<ServerPlayer> hunters = this.stage.everyone();
      if (hunters.isEmpty()) {
         return;
      }
      // how far round the outer walk the first of them has come: 0 at the lift, 180 at the great cage
      double round = 0;
      boolean out = false, within = false, low = false, rim = false;
      for (ServerPlayer hunter : hunters) {
         double r = this.net.r(hunter.position()), off = turn(this.net.bearingOf(hunter.position()) - 180);
         out |= this.stage.z(hunter.getZ()) < 45.5;
         within |= r < 31.5;
         rim |= r < 18.5;
         low |= r < 14 && this.stage.y(hunter.getY()) < -.4;
         if (r < OUTER && r > MIDDLE_OUT - 8 && Math.abs(off) > round) {
            round = Math.abs(off);
            if (this.side == 0 && round > 12) {
               this.side = off > 0 ? -1 : 1;
               this.mirror();
            }
         }
      }
      if (this.group == 0 && out) {
         this.step(1);
         this.prowl(1, 4, -5);
      }
      if (this.group == 1 && (round > 28 || within)) {
         this.step(2);
         if (within) {
            this.stage.wake(1);
            this.shorn(1).forEach(s -> s.prowl = false);
         } else {
            // both by the one cage ahead
            this.shorn(1).forEach(s -> this.release(s, this.here(225)));
         }
      }
      if (this.group == 2 && this.left(1) <= 1 && (round > 60 || within)) {
         this.step(3);
         this.prowl(2, this.side < 0 ? 14 : -14, this.side < 0 ? -10 : 10);
      }
      if (this.group == 3 && (round > 98 || within)) {
         this.step(4);
         this.stage.wake(2);
         if (within) {
            this.shorn(2).forEach(s -> s.prowl = false);
         } else {
            int n = 0;
            for (Shorn one : this.shorn(2)) {
               this.release(one, this.here(n++ == 0 ? 315 : 270));
            }
         }
      }
      this.strays();
      this.moment(hunters, within);
      if (this.third && !this.opened && this.left(3) == 0 && this.left(1) == 0 && this.left(2) == 0) {
         this.open();
      }
      if (this.opened && this.group == 5 && this.since > 40 && (within || this.since > 500)) {
         this.step(6);
         this.stage.wake(4);
      }
      boolean down = low || rim && this.group >= 6 && this.left(4) <= 1;
      if (this.group < 7 && (down || this.group == 6 && this.left(4) == 0 && this.since > 700)) {
         if (this.opened || this.awake().size() <= 2) {
            this.group = 7;
            this.since = 0;
            this.stage.wake(5);
         }
      }
      if (this.group == 7) {
         this.turnWheel(1);
         this.loads(hunters);
      }
   }

   private void step(int group) {
      this.group = group;
      this.since = 0;
   }

   /** The hunter goes by the east: the Hark that waits in the west is on that side instead, before anyone can have seen it. */
   private void mirror() {
      if (this.side > 0) {
         for (FloorMob mob : this.stage.group(2)) {
            if (mob instanceof Hark hark && hark.asleep()) {
               hark.hang(45.6, 63, 7);
            }
         }
      }
   }

   // ---------------------------------------------------------------- the biggest cage is empty

   private void moment(List<ServerPlayer> hunters, boolean within) {
      if (this.moment < 0) {
         boolean ready = this.left(2) <= 1 && this.left(1) <= 1 && this.group >= 4;
         if (ready && this.group == 4) {
            this.step(5);
            this.prowl(3, 18, -18);
         }
         boolean near = this.stage.near(0, GREAT_FACE, 14), looks = false;
         for (ServerPlayer hunter : hunters) {
            Vec3 to = this.net.world(0, 6, GREAT_FACE - 4).subtract(hunter.getEyePosition());
            looks |= to.horizontalDistance() < 18 && to.normalize().dot(hunter.getLookAngle()) > .6;
         }
         this.waited = near && (ready || this.opened) ? this.waited + 1 : 0;
         if (near && (ready || this.opened) && (looks && this.waited > 5 || this.waited > 120)) {
            this.moment = 0;
         } else if (!this.third && ready && within && this.since > 60) {
            // through the north gate without a look at it: they do not wait
            this.third = true;
            this.stage.wake(3);
            this.shorn(3).forEach(s -> s.prowl = false);
         }
         return;
      }
      int t = this.moment++;
      if (t > 260) {
         return;
      }
      if (t == 0) {
         this.hall.state(DIM);
         for (ServerPlayer hunter : hunters) {
            hunter.connection.send(new ClientboundStopSoundPacket(null, SoundSource.HOSTILE));
         }
      }
      if (t < 32 && t % 4 == 0) {
         // from both sides toward the cage
         int k = t / 4;
         this.lamp(7 - k, 4);
         this.lamp(8 + k, 4);
      }
      if (t == 20) {
         this.stage.sound(SoundEvents.BEACON_AMBIENT, 0, 8, -52, 1.6F, .5F);
      }
      if (t >= 36 && t < 200 && t % 7 == 0) {
         double x = (Sculpt.hash(t, 1, 4) - .5) * 9;
         this.particles(ParticleTypes.CLOUD, x, .1, GREAT_FACE + .5, 2, .5, .02, .01);
         this.particles(ParticleTypes.WHITE_ASH, x * .6, 1, -51.5, 6, 2, .6, 0);
      }
      if (t == 44 || t == 58 || t == 66 || t == 90 || t == 128) {
         this.stage.sound(SoundEvents.CHAIN_STEP, 3, 5, GREAT_FACE + 2, 1.4F, 2.0F);
      }
      if (t == 104) {
         this.stage.sound(SoundEvents.FIRE_EXTINGUISH, -3, 5, GREAT_FACE + 2, .8F, 1.4F);
         this.particles(ParticleTypes.CLOUD, -3, 5, GREAT_FACE + 3, 4, .1, .1, .02);
      }
      if (t == 122) {
         this.stage.sound(SoundEvents.BREEZE_IDLE_GROUND, 0, 12, -40, 2.4F, .5F);
      }
      if (t == 186 && !this.third) {
         // one on the left, and the answer on the right
         this.stage.sound(SoundEvents.WOLF_AMBIENT, x(MIDDLE_WALK, 315), 1, z(MIDDLE_WALK, 315), 3.0F, .5F);
         this.raise(315, false);
      }
      if (t == 200 && !this.third) {
         this.stage.sound(SoundEvents.WOLF_AMBIENT, x(MIDDLE_WALK, 45), 1, z(MIDDLE_WALK, 45), 3.0F, .6F);
         this.third = true;
         this.stage.wake(3);
         int n = 0;
         for (Shorn one : this.shorn(3)) {
            this.release(one, this.net.bearingOf(one.position()) > 180 || n > 0 && this.shorn(3).size() == 2 && this.net.bearingOf(this.shorn(3).getFirst().position()) < 180 ? 315 : 45);
            n++;
         }
      }
      if (t == 204) {
         this.hall.state(CALM);
      }
      if (t >= 204 && t < 236 && t % 4 == 0) {
         int k = (t - 204) / 4;
         this.lamp(k, Floor04.burns(k) ? 15 : 7);
         this.lamp(15 - k, Floor04.burns(15 - k) ? 15 : 7);
      }
   }

   private void particles(net.minecraft.core.particles.ParticleOptions kind, double x, double y, double z, int n, double wide, double high, double speed) {
      Vec3 at = this.net.world(x, y, z);
      this.stage.level.sendParticles(kind, at.x, at.y, at.z, n, wide, high, wide, speed);
   }

   /** Nothing is fenced off any more. */
   private void open() {
      this.opened = true;
      this.group = 5;
      this.since = 0;
      for (int i = 0; i < SHUTTERS.length; i++) {
         int b = SHUTTERS[(i + 5) % SHUTTERS.length];
         this.stage.after(1 + i * 8, () -> this.raise(b, true));
      }
      this.stage.after(50, () -> {
         this.gate.state(1);
         this.stage.sound(SoundEvents.IRON_DOOR_OPEN, 0, 3, 38, 3.0F, .4F);
         this.stage.sound(SoundEvents.CHAIN_FALL, 0, 5, 38, 3.0F, .5F);
      });
      this.stage.after(86, () -> {
         this.southGate(false);
         this.net.open();
      });
   }

   // ---------------------------------------------------------------- meat

   /** The angle the wheel stands at, in degrees: every client reckons the same from what it was told and when. */
   private static double rate(int mode) {
      return mode == 0 ? .2 : mode == 1 ? .6 : 0;
   }

   private double angle() {
      return this.phase + rate(this.mode) * this.wheel.since(0);
   }

   private void turnWheel(int mode) {
      if (mode != this.mode) {
         this.tell(mode, this.mask);
      }
   }

   private void tell(int mode, int mask) {
      this.phase = Math.floor(((this.angle() % 360) + 360) % 360 * 10) / 10;
      this.mode = mode;
      this.mask = mask;
      this.wheel.state((int)Math.round(this.phase * 10) * 1024 + mode * 256 + mask);
   }

   /** Three loads go from the wheel while the last fight lasts, each the nearest to a hunter in the pit. */
   private void loads(List<ServerPlayer> hunters) {
      if (this.falls >= 3 || --this.fall > 0 || this.left(5) == 0) {
         return;
      }
      int best = -1;
      double far = 1e9;
      double bx = 0, bz = 0;
      for (int i = 0; i < 8; i++) {
         double b = this.angle() + 45 * i, x = x(10, b), z = z(10, b);
         if ((this.mask >> i & 1) != 0 || Math.abs(z) < 4.6 && Math.abs(x) > 4) {
            continue;
         }
         for (ServerPlayer hunter : hunters) {
            double d = Math.hypot(this.stage.x(hunter.getX()) - x, this.stage.z(hunter.getZ()) - z);
            if (d < far) {
               far = d;
               best = i;
               bx = x;
               bz = z;
            }
         }
      }
      if (best < 0) {
         return;
      }
      this.falls++;
      this.fall = 280;
      this.tell(this.mode, this.mask | 1 << best);
      this.stage.sound(SoundEvents.CHAIN_FALL, bx, 4, bz, 2.4F, .5F);
      this.drop(bx, PIT_FLOOR, bz, 2.5, 30, this.stage.prop("load", bx, PIT_FLOOR, bz, 0, 1));
   }

   /** Something heavy lands here after these ticks: hurts whoever is under it, beasts too, and then it is food. */
   private void drop(double x, double y, double z, double radius, int ticks, FloorProp what) {
      Vec3 at = this.net.world(x, y, z);
      for (int t = 0; t < ticks; t += 3) {
         this.stage.after(t + 1, () -> DeepBoss.circle(this.stage.level, at.x, at.y + .15, at.z, radius, 0xFF3030, 22));
      }
      this.stage.after(ticks, () -> {
         this.stage.sound(SoundEvents.SLIME_BLOCK_FALL, x, y, z, 2.0F, .5F);
         this.stage.sound(SoundEvents.RAVAGER_STEP, x, y, z, 2.4F, .5F);
         this.particles(new net.minecraft.core.particles.BlockParticleOption(ParticleTypes.BLOCK, Blocks.HAY_BLOCK.defaultBlockState()), x, y + .3, z, 30, 1, .2, .1);
         for (ServerPlayer hunter : this.stage.hunters()) {
            if (Math.hypot(hunter.getX() - at.x, hunter.getZ() - at.z) <= radius && Math.abs(hunter.getY() - at.y) < 3) {
               this.stage.hurt(hunter, .15F);
            }
         }
         for (Beast beast : this.awake()) {
            if (Math.hypot(beast.getX() - at.x, beast.getZ() - at.z) <= radius + beast.getBbWidth() * .4 && Math.abs(beast.getY() - at.y) < 3) {
               this.stage.hurt(beast, .15F);
            }
         }
         this.meat = at;
         this.meatLeft = 120;
      });
      this.stage.after(ticks + 130, () -> {
         what.state(20);
         what.passing(20);
      });
   }

   private void eaten() {
      if (this.meat != null && --this.meatLeft <= 0) {
         this.meat = null;
      }
   }

   // ---------------------------------------------------------------- air, end

   /** Dust in the vent's light, breath of the great cage, and noises from somewhere else. */
   private void air() {
      boolean hush = this.moment >= 0 && this.moment < 200;
      if (this.stage.age % 8 == 0 && !hush) {
         double a = Sculpt.hash(this.stage.age, 2, 9) * 360, r = 9 * Sculpt.hash(this.stage.age, 3, 9);
         this.particles(ParticleTypes.WHITE_ASH, x(r, a), 4 + 14 * Sculpt.hash(this.stage.age, 4, 9), z(r, a), 4, 3, 3, 0);
      }
      if (this.stage.age % 24 == 0 && this.stage.near(0, GREAT_FACE, 30)) {
         this.particles(ParticleTypes.CAMPFIRE_COSY_SMOKE, (Sculpt.hash(this.stage.age, 5, 9) - .5) * 6, .3, -51, 1, .4, .1, .004);
      }
      if (this.stage.age % 225 == 0 && !hush && !this.stage.won) {
         this.stage.sound(SoundEvents.WOODEN_TRAPDOOR_OPEN, 0, 20, 0, 1.6F, .5F);
      }
      if (--this.noise > 0 || hush || this.stage.won) {
         return;
      }
      this.noise = 160 + this.stage.level.random.nextInt(240);
      for (int i = 0; i < 6; i++) {
         double b = this.stage.level.random.nextInt(360), r = this.stage.level.random.nextBoolean() ? 52 : 36;
         if (!this.stage.near(x(r, b), z(r, b), 25)) {
            var sound = switch (this.stage.level.random.nextInt(4)) {
               case 0 -> SoundEvents.CHAIN_HIT;
               case 1 -> SoundEvents.BARREL_CLOSE;
               case 2 -> SoundEvents.FOX_SNIFF;
               default -> SoundEvents.CHAIN_FALL;
            };
            this.stage.sound(sound, x(r, b), 1, z(r, b), 3.0F, .6F);
            return;
         }
      }
   }

   void won() {
      this.turnWheel(2);
      this.hall.state(WON);
      this.stage.sound(SoundEvents.CHAIN_PLACE, 0, 18, 0, 3.0F, .4F);
      if (!this.opened) {
         this.open();
      }
      for (int k = 0; k < 16; k++) {
         int lamp = k;
         this.stage.after(20 + 6 * k, () -> this.lamp(lamp, 15));
      }
   }
}
