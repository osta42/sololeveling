package com.sololeveling;

import java.util.List;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * The belts and presses of floor 3 (docs/floors/03-instrument-works.md, "The beat"): one clock, worked out alike by the
 * server and by every client from the state of the hall's prop, so nothing is sent while they run. A hunter on a belt is
 * moved by their own game, before their own step; the server moves only the creatures. That is why nobody is jerked.
 *
 * <p>The clock can be stopped (the moment, the win) and goes on from where it stood, so all that lies on the belts stays
 * in place. The hall's state is the clock's reading when it last changed, times four, plus {@link #RUN}, {@link #HALT},
 * {@link #OVER}, or {@link #RAISED}: running again after the moment, the great dummy's arms up.
 */
public final class Floor03Belts {
   public static final int RUN = 0, HALT = 1, OVER = 2, RAISED = 3;
   /** Ticks from blow to blow of one belt; the belts follow each other a third of it apart. */
   public static final int BEAT = 96, APART = 32;
   /** Counted from the blow: the head goes up, the belt moves, the whistle, the belt stands. */
   public static final int LIFTS = 4, LIFTED = 28, GOES = 8, WARNS = 68, STANDS = 76, DROPS = 90;
   private static final double PACE = 8.0 / 60.0;
   /** The belts' middles, and which way each runs. */
   public static final int[] Z = {20, 0, -20};
   public static final int[] WAY = {1, -1, 1};
   /** Half a belt's width, and where it lets go at each end. */
   public static final double HALF = 2.5;
   private static final double[] WEST = {-46, -46, -46}, EAST = {46, 46, 39};
   /** Where the presses stand on each belt; the third has none. */
   public static final int[][] PRESSES = {{-32, -16, 16, 32}, {-24, -8, 8, 24}, {}};
   /** A grip's state: what the arm does, and four times... the hunter it holds, above. */
   public static final int STIR = 1, GRAB = 2, LETGO = 3, POINT = 4, LIMP = 5;
   /** From an arm's shoulder, on its carriage, to where it holds someone. */
   public static final double HELD_AT = 2.7;

   private Floor03Belts() {
   }

   // ---------------------------------------------------------------- the rule

   public static int state(double clock, int mode) {
      return (int)Math.round(clock) * 4 + mode;
   }

   public static int mode(int state) {
      return (state & 3) == RAISED ? RUN : state & 3;
   }

   public static boolean raised(int state) {
      return (state & 3) == RAISED;
   }

   /** How far what lies on a belt has come since the last blow: 0 to 8 blocks. */
   public static double load(int belt, double clock) {
      return gone(belt, clock) - 8.0 * Math.floor((clock - belt * APART) / BEAT);
   }

   /** What the clock reads this long after the hall's state changed. It never jumps: it comes to rest, and to speed, in 8 ticks. */
   public static double clock(int state, double since) {
      double from = state >> 2, s = Math.max(0.0, since);
      if (mode(state) == RUN) {
         return from + (s < 8.0 ? s * s / 16.0 : s - 4.0);
      }
      return from + (s < 8.0 ? s - s * s / 16.0 : 4.0);
   }

   /** Where a belt is in its own beat, 0 to 96, the blow being at 0. */
   public static double phase(int belt, double clock) {
      double p = (clock - belt * APART) % BEAT;
      return p < 0.0 ? p + BEAT : p;
   }

   /** Blocks a belt has gone, always counted up: exactly eight in a beat. */
   public static double gone(int belt, double clock) {
      double q = clock - belt * APART, n = Math.floor(q / BEAT), r = q - n * BEAT, run;
      if (r < GOES) {
         run = 0.0;
      } else if (r < GOES + 8) {
         run = (r - GOES) * (r - GOES) / 16.0;
      } else if (r < WARNS) {
         run = r - GOES - 4.0;
      } else if (r < STANDS) {
         run = 56.0 + (r - WARNS) - (r - WARNS) * (r - WARNS) / 16.0;
      } else {
         run = 60.0;
      }
      return 8.0 * n + PACE * run;
   }

   /** How high a press's head hangs, 0 on the steel to 1 at rest. */
   public static double head(double phase) {
      if (phase < LIFTS) {
         return 0.0;
      }
      if (phase < LIFTED) {
         double t = (phase - LIFTS) / (LIFTED - LIFTS);
         return t * t * (3.0 - 2.0 * t);
      }
      if (phase < DROPS) {
         return 1.0;
      }
      double t = (phase - DROPS) / (BEAT - DROPS);
      return 1.0 - t * t;
   }

   /** The belt someone standing here is on, or -1. */
   public static int belt(double x, double y, double z) {
      if (y < -0.6 || y > 0.9) {
         return -1;
      }
      for (int b = 0; b < 3; b++) {
         if (Math.abs(z - Z[b]) <= HALF && x > WEST[b] && x < EAST[b]) {
            return b;
         }
      }
      return -1;
   }

   /** The press whose foot reaches here, as its x, or 999. */
   public static int press(int belt, double x, double z, double wide) {
      if (Math.abs(z - Z[belt]) <= HALF + wide) {
         for (int at : PRESSES[belt]) {
            if (Math.abs(x - at) <= HALF + wide) {
               return at;
            }
         }
      }
      return 999;
   }

   /** How far this tick takes someone along x: the belt's own step, and out from under a head that is down. */
   static double step(int belt, double x, double z, double before, double now, boolean live) {
      double go = (gone(belt, now) - gone(belt, before)) * WAY[belt];
      int at = press(belt, x, z, 0.3);
      if (live && at != 999 && head(phase(belt, now)) < 0.4 && phase(belt, now) < LIFTED) {
         go += x < at ? -0.28 : 0.28;
      }
      return go;
   }

   /** Moves it, but not into a wall. {@code setPos}, not {@code move}: that would make footsteps and swing the view. */
   static void shift(Entity entity, Vec3 by) {
      AABB box = entity.getBoundingBox();
      Vec3 can = Entity.collideBoundingBox(entity, by, box, entity.level(), List.of());
      if (can.lengthSqr() > 1.0E-9) {
         entity.setPos(entity.getX() + can.x, entity.getY() + can.y, entity.getZ() + can.z);
      }
   }

   // ---------------------------------------------------------------- the hunter's own game

   private static FloorProp hall, grip;
   private static int seen = Integer.MIN_VALUE, air;
   private static double before, now;
   private static int riding = -1;

   /** The hall's fittings on this client, or null. */
   public static FloorProp hall() {
      return hall == null || hall.isRemoved() ? null : hall;
   }

   /** The arm that is alive just now on this client, or null. */
   public static FloorProp grip() {
      return grip == null || grip.isRemoved() ? null : grip;
   }

   /**
    * The clock as this client shows it. The level's time is set right by the server every second; the clock only runs a
    * little faster or slower to meet it, so the steel on the belts never jumps.
    */
   public static double shown(float partial) {
      return Mth.lerp(partial, before, now);
   }

   private static void look(Player player) {
      Level level = player.level();
      if (Pocket.floorAt(level, player.getBlockX()) != 3 || !Pocket.is(level)) {
         hall = grip = null;
         return;
      }
      if (hall() == null || hall.level() != level) {
         hall = null;
         for (FloorProp prop : level.getEntitiesOfClass(FloorProp.class, player.getBoundingBox().inflate(160.0), p -> p.shape().equals("f03/hall"))) {
            hall = prop;
            seen = Integer.MIN_VALUE;
         }
      }
      if (hall() != null && (grip() == null || player.tickCount % 4 == 0)) {
         grip = null;
         for (FloorProp prop : level.getEntitiesOfClass(FloorProp.class, new AABB(hall.position(), hall.position()).inflate(60.0, 8.0, 30.0), p -> p.shape().equals("f03/grip"))) {
            grip = prop;
         }
      }
   }

   private static void run() {
      double should = clock(hall.state(), hall.since(0.0F));
      before = now;
      if (hall.state() != seen && seen == Integer.MIN_VALUE || Math.abs(should - now) > 20.0) {
         before = now = should;
      } else {
         double left = should - now;
         // as fast as the clock itself goes, a tenth more or less
         double pace = should - clock(hall.state(), Math.max(0.0, hall.since(0.0F) - 1.0));
         now += Math.max(0.0, Mth.clamp(left, pace * 0.9 - 0.01, pace * 1.1 + 0.01));
      }
      seen = hall.state();
   }

   /** The hunter whose own game this is, before they take their step. */
   static void carry(PlayerTickEvent.Pre event) {
      Player player = event.getEntity();
      if (!player.level().isClientSide || !player.isLocalPlayer()) {
         return;
      }
      look(player);
      if (hall() == null) {
         riding = -1;
         return;
      }
      run();
      if (player.isSpectator() || player.isPassenger() || player.getAbilities().flying) {
         riding = -1;
         return;
      }
      FloorProp arm = grip();
      if (arm != null && (arm.state() & 7) == GRAB && arm.state() >> 3 == player.getId()) {
         // held: drawn to the hand, a little off the ground
         Vec3 to = player.position().subtract(arm.position()).multiply(1.0, 0.0, 1.0);
         to = to.lengthSqr() < 0.01 ? new Vec3(0.0, 0.0, 1.0) : to.normalize();
         Vec3 at = arm.position().add(to.x * HELD_AT, 0.55, to.z * HELD_AT);
         player.setDeltaMovement(Vec3.ZERO);
         player.fallDistance = 0.0F;
         shift(player, at.subtract(player.position()).scale(0.35));
         return;
      }
      double x = player.getX() - hall.getX(), y = player.getY() - hall.getY(), z = player.getZ() - hall.getZ();
      if (player.onGround()) {
         air = 0;
         riding = belt(x, y, z);
      } else if (++air > 10 || y > 4.0) {
         // whoever jumps keeps what the belt gave them for a moment
         riding = -1;
      }
      if (riding >= 0) {
         shift(player, new Vec3(step(riding, x, z, before, now, mode(hall.state()) == RUN), 0.0, 0.0));
      }
   }
}
