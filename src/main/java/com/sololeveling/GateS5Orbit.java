package com.sololeveling;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * How the worlds of gate s5 travel (docs/gates/s5-orrery.md, section 2). Each has a gear, a thing that stands still in the
 * middle of the place; from its state server and clients work out by one formula where the world is, so nothing is sent while
 * it goes. A world only slides and never turns. {@link GateS5Path} asks here what of a block is filled just now.
 *
 * <p>A hunter is carried by their own game, before their own step, by just the way the drawn world goes in that tick; the
 * server carries only the creatures ({@link GateS5Gears}).
 */
public final class GateS5Orbit {
   /** The ways, from the outermost in; the comet last. */
   public static final int WAYS = 5, COMET = 4;
   public static final double[] RADIUS = {88, 65, 42, 23, 0};
   /** The comet's ellipse, east to west and north to south, and its height. */
   public static final double WIDE = 36, LONG = 93;
   public static final int HIGH = 8;
   /** Which world goes on which way, for each arrangement ({@link GateS5Worlds}). */
   public static final int[][] WORLD = {{0, 1, 2, 3, 4}, {2, 1, 0, 3, 4}};
   /** Where they stand before the first tick, and in pictures without a fight. */
   public static final double[][] START = {{90, 205, 330, 250, 118}, {90, 335, 210, 290, 62}};
   /** Usual speeds, in degrees a tick; the other way round in arrangement 1. */
   public static final double[] CRUISE = {0.060, -0.085, 0.130, -0.220, 0.28};
   /** How long a change of speed takes. */
   public static final int EASE = 40;
   /** How long a world takes to sink, and to come up again. */
   public static final int SINKS = 50;

   private GateS5Orbit() {
   }

   // ---------------------------------------------------------------- the formula

   /** A gear's state: the angle it begins at, the speed it goes over to, and whether its world is in the machine ({@link #mode}). The speed before is its size: {@link #size}. */
   static int state(double angle, double speed, int mode) {
      int a = (int)Math.round(Mth.positiveModulo(angle, 360.0) * 32768.0 / 360.0) & 0x7FFF;
      int v = Math.clamp(Math.round(speed * 10000.0), -16383, 16383) & 0x7FFF;
      return a | v << 15 | mode << 30;
   }

   static double speed(int state) {
      return ((state >> 15 & 0x7FFF) << 17 >> 17) / 10000.0;
   }

   /** 0 in the machine, 1 falling out of it or gone, 2 coming up again, 3 shaking before it falls. */
   public static int mode(int state) {
      return state >>> 30;
   }

   /** A gear's size carries the speed it had. */
   static float size(double speed) {
      return (float)(10.0 + speed);
   }

   /** The angle this long after the state was set. */
   public static double angle(int state, float size, double since) {
      double at = (state & 0x7FFF) * 360.0 / 32768.0, from = size - 10.0, to = speed(state), s = Math.max(0.0, since);
      return s < EASE ? at + from * s + (to - from) * s * s / (2.0 * EASE) : at + (from + to) * EASE / 2.0 + to * (s - EASE);
   }

   public static double pace(int state, float size, double since) {
      return Mth.lerp(Mth.clamp(since / EASE, 0.0, 1.0), size - 10.0, speed(state));
   }

   public static double x(int way, double angle) {
      return Math.cos(Math.toRadians(angle)) * (way == COMET ? WIDE : RADIUS[way]);
   }

   public static double z(int way, double angle) {
      return Math.sin(Math.toRadians(angle)) * (way == COMET ? LONG : RADIUS[way]);
   }

   public static int y(int way) {
      return way == COMET ? HIGH : 0;
   }

   /** How far down a world has gone that is out of the machine: 0 in its place. */
   public static double sunk(int mode, double since) {
      double t = Mth.clamp(since / SINKS, 0.0, 1.0);
      return mode == 0 || mode == 3 ? 0.0 : mode == 1 ? 60.0 * t * t : 60.0 * (1.0 - t) * (1.0 - t);
   }

   // ---------------------------------------------------------------- where the worlds are now, on one side

   /** The worlds round one middle, as one side of the game sees them. Places are counted from the middle. */
   public static final class Sky {
      public final BlockPos middle;
      /** 0 or 1, or -1 while it is not known. */
      public int arrangement;
      public final double[] angle = new double[WAYS], x = new double[WAYS], z = new double[WAYS], wasX = new double[WAYS], wasZ = new double[WAYS];
      /** Has a body now. */
      public final boolean[] there = new boolean[WAYS];

      Sky(BlockPos middle, int arrangement) {
         this.middle = middle;
         this.arrangement = arrangement;
      }

      public GateS5Worlds.World world(int way) {
         return GateS5Worlds.of(WORLD[this.arrangement & 1][way]);
      }

      void put(int way, double angle, boolean first) {
         this.wasX[way] = this.x[way];
         this.wasZ[way] = this.z[way];
         this.angle[way] = angle;
         this.x[way] = GateS5Orbit.x(way, angle);
         this.z[way] = GateS5Orbit.z(way, angle);
         if (first) {
            this.wasX[way] = this.x[way];
            this.wasZ[way] = this.z[way];
         }
      }

      /** A place in the world as this place's own. */
      double px(double worldX) {
         return worldX - this.middle.getX() - 0.5;
      }

      double pz(double worldZ) {
         return worldZ - this.middle.getZ() - 0.5;
      }

      /** What of this block is filled just now. */
      VoxelShape shape(BlockPos pos) {
         VoxelShape all = Shapes.empty();
         for (int way = 0; way < WAYS; way++) {
            if (!this.there[way]) {
               continue;
            }
            int layer = pos.getY() - this.middle.getY() - y(way);
            if (layer < -1 || layer > GateS5Worlds.BODY) {
               continue;
            }
            // this block's west and north side, counted in the world's own blocks (block i goes from i to i + 1 here)
            double u = pos.getX() - this.middle.getX() - this.x[way], w = pos.getZ() - this.middle.getZ() - this.z[way];
            GateS5Worlds.World world = this.world(way);
            if (u < -world.r - 1 || u > world.r + 1 || w < -world.r - 1 || w > world.r + 1) {
               continue;
            }
            int i = Mth.floor(u), j = Mth.floor(w);
            double fu = u - i, fw = w - j;
            int a = world.body(i, layer, j), b = world.body(i + 1, layer, j), c = world.body(i, layer, j + 1), d = world.body(i + 1, layer, j + 1);
            if (a == b && b == c && c == d) {
               if (a == 0) {
                  continue;
               }
               return a == 2 ? Shapes.block() : Shapes.box(0, 0, 0, 1, 0.5, 1);
            }
            all = part(all, a, 0, 0, 1 - fu, 1 - fw);
            all = part(all, b, 1 - fu, 0, 1, 1 - fw);
            all = part(all, c, 0, 1 - fw, 1 - fu, 1);
            all = part(all, d, 1 - fu, 1 - fw, 1, 1);
         }
         return all;
      }

      private static VoxelShape part(VoxelShape all, int body, double x0, double z0, double x1, double z1) {
         return body == 0 || x1 - x0 < 1.0E-5 || z1 - z0 < 1.0E-5 ? all : Shapes.or(all, Shapes.box(x0, 0, z0, x1, body * 0.5, z1));
      }

      /** Where feet stand on a world's own place, or -9 past its edge. */
      double top(int way, double x, double z) {
         return this.world(way).top(Mth.floor(x + 0.5), Mth.floor(z + 0.5)) + y(way);
      }

      /** The way whose world bears someone of this half width standing here, or -1. The place is counted from the middle. */
      int under(double x, double y, double z, double half) {
         for (int way = 0; way < WAYS; way++) {
            if (!this.there[way] || y < y(way) - 0.6 || y > y(way) + GateS5Worlds.BODY + 1.6) {
               continue;
            }
            double u = x - this.x[way], w = z - this.z[way];
            GateS5Worlds.World world = this.world(way);
            if (Math.abs(u) > world.r + 1.5 || Math.abs(w) > world.r + 1.5) {
               continue;
            }
            int layer = Mth.floor(y - y(way) - 0.02);
            for (int i = Mth.floor(u - half + 0.5); i <= Mth.floor(u + half + 0.5); i++) {
               for (int j = Mth.floor(w - half + 0.5); j <= Mth.floor(w + half + 0.5); j++) {
                  if (world.body(i, layer, j) > 0) {
                     return way;
                  }
               }
            }
         }
         return -1;
      }

      /** The world over whose ground a place lies, bodies or not, or -1. */
      int over(double x, double z) {
         for (int way = 0; way < COMET; way++) {
            if (this.there[way] && Math.hypot(x - this.x[way], z - this.z[way]) < this.world(way).r + 0.6) {
               return way;
            }
         }
         return -1;
      }
   }

   /** The fights that go on, on the server. */
   static final List<Sky> SERVER = new ArrayList<>();
   private static Sky client;

   /** The worlds a block at this place belongs to, or null. */
   static Sky at(boolean clientSide, BlockPos pos) {
      if (clientSide) {
         return client;
      }
      for (Sky sky : SERVER) {
         if (Math.abs(sky.middle.getX() - pos.getX()) < 125 && Math.abs(sky.middle.getZ() - pos.getZ()) < 125) {
            return sky;
         }
      }
      return null;
   }

   // ---------------------------------------------------------------- the hunter's own game

   private static final FloorProp[] GEARS = new FloorProp[WAYS];
   private static final boolean[] SEEN = new boolean[WAYS];
   private static int riding = -1, air;

   /** The worlds as this client sees them, or null. */
   public static Sky sky() {
      return client;
   }

   /** Where a world is drawn, from the middle. */
   public static double shownX(int way, float partial) {
      return Mth.lerp(partial, client.wasX[way], client.x[way]);
   }

   public static double shownZ(int way, float partial) {
      return Mth.lerp(partial, client.wasZ[way], client.z[way]);
   }

   public static double shownY(int way, float partial) {
      return y(way) - (GEARS[way] == null ? 0.0 : sunk(mode(GEARS[way].state()), GEARS[way].since(partial)));
   }

   /** What a world alone moved someone standing here in the last tick. */
   public static Vec3 carried(net.minecraft.world.entity.Entity one) {
      if (client == null || client.arrangement < 0) {
         return Vec3.ZERO;
      }
      int way = client.under(client.px(one.getX()), one.getY() - client.middle.getY(), client.pz(one.getZ()), 0.4);
      return way < 0 ? Vec3.ZERO : new Vec3(client.x[way] - client.wasX[way], 0.0, client.z[way] - client.wasZ[way]);
   }

   private static void look(Player player) {
      boolean all = true;
      for (int i = 0; i < WAYS; i++) {
         if (GEARS[i] != null && (GEARS[i].isRemoved() || GEARS[i].level() != player.level())) {
            GEARS[i] = null;
         }
         all &= GEARS[i] != null;
      }
      if (all || player.tickCount % 5 != 0) {
         return;
      }
      for (FloorProp prop : player.level().getEntitiesOfClass(FloorProp.class, player.getBoundingBox().inflate(130.0), p -> p.shape().startsWith("gs5/gear"))) {
         int i = prop.shape().charAt(8) - '0';
         if (i >= 0 && i < WAYS && GEARS[i] == null) {
            GEARS[i] = prop;
            SEEN[i] = false;
            BlockPos middle = BlockPos.containing(prop.getX(), prop.getY() + 0.01, prop.getZ());
            if (client == null || !client.middle.equals(middle)) {
               client = new Sky(middle, -1);
            }
            client.arrangement = prop.shape().charAt(9) - '0';
         }
      }
   }

   private static void run(int way) {
      FloorProp gear = GEARS[way];
      double since = gear.since(0.0F), should = angle(gear.state(), gear.size(), since), pace = pace(gear.state(), gear.size(), since);
      double left = Mth.wrapDegrees(should - client.angle[way]);
      if (!SEEN[way] || Math.abs(left) > 10.0) {
         client.put(way, should, true);
      } else {
         // the level's time is set right every second: a world only goes a little faster or slower to meet it, and never jumps
         double play = Math.abs(pace) * 0.12 + 0.003;
         client.put(way, client.angle[way] + Mth.clamp(left, pace - play, pace + play), false);
      }
      SEEN[way] = true;
      client.there[way] = sunk(mode(gear.state()), since) < 0.05;
   }

   /** The hunter whose own game this is, before they take their step. */
   static void carry(PlayerTickEvent.Pre event) {
      Player player = event.getEntity();
      if (!player.level().isClientSide || !player.isLocalPlayer()) {
         return;
      }
      if (!GateSpace.is(player.level())) {
         java.util.Arrays.fill(GEARS, null);
         client = null;
         riding = -1;
         return;
      }
      look(player);
      if (client == null || client.arrangement < 0) {
         return;
      }
      // what bears them is asked before anything moves
      if (player.isSpectator() || player.isPassenger() || player.getAbilities().flying) {
         riding = -1;
      } else if (player.onGround()) {
         air = 0;
         riding = client.under(client.px(player.getX()), player.getY() - client.middle.getY(), client.pz(player.getZ()), player.getBbWidth() * 0.5);
      } else if (++air > 40 || player.isInWater() || player.isFallFlying()) {
         riding = -1;
      }
      for (int i = 0; i < WAYS; i++) {
         if (GEARS[i] != null) {
            run(i);
         } else {
            client.there[i] = false;
         }
      }
      if (riding >= 0 && client.there[riding]) {
         // to its world the hunter has not moved at all: nothing of it can be in the way
         player.setPos(player.getX() + client.x[riding] - client.wasX[riding], player.getY(), player.getZ() + client.z[riding] - client.wasZ[riding]);
      }
   }

   static boolean inside(Level level) {
      return GateSpace.is(level);
   }
}
