package com.sololeveling;

import java.util.Arrays;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;

/**
 * How a creature of gate s5 gets about on ground that travels (docs/gates/s5-orrery.md, section 6). The game's own path
 * finding knows only still blocks; this one looks at the world's own columns. One belongs to each creature.
 */
final class GateS5Ways {
   private static final int WIDE = 31;
   final Mob mob;
   private final double climbs;
   /** The world it is on, {@link GateS5Gears#TABLE}, or -1. */
   int way = -1;
   /** Where it last stood, on that world. */
   private double lastX, lastZ;
   /** In a leap or otherwise led by hand: not carried, not kept from edges. */
   boolean led;
   private final short[] far = new short[WIDE * WIDE];
   private int goal = -1, reckoned = -100, goalWay = -2;

   GateS5Ways(Mob mob, double climbs) {
      this.mob = mob;
      this.climbs = climbs;
   }

   /** The gears have moved: take it along. */
   void carried(GateS5Gears g) {
      if (this.led) {
         return;
      }
      if (this.mob.onGround() || this.mob.isNoGravity() || this.way < 0) {
         int now = g.sky.under(g.sky.px(this.mob.getX()) - this.dx(g), this.mob.getY() - g.stage.middle.getY(), g.sky.pz(this.mob.getZ()) - this.dz(g), this.mob.getBbWidth() * 0.4);
         if (now >= 0) {
            this.way = now;
         } else if (Math.hypot(g.stage.x(this.mob.getX()), g.stage.z(this.mob.getZ())) < 14.6) {
            this.way = GateS5Gears.TABLE;
         }
      }
      if (this.way >= 0 && this.way < GateS5Gears.TABLE && g.sky.there[this.way]) {
         double x = g.sky.x[this.way] - g.sky.wasX[this.way], z = g.sky.z[this.way] - g.sky.wasZ[this.way];
         this.mob.setPos(this.mob.getX() + x, this.mob.getY(), this.mob.getZ() + z);
      }
      double u = this.x(g), w = this.z(g);
      if (this.mob.onGround() && this.way >= 0 && g.top(this.way, Mth.floor(u + 0.5), Mth.floor(w + 0.5)) > -1) {
         this.lastX = u;
         this.lastZ = w;
      }
   }

   private double dx(GateS5Gears g) {
      return this.way < 0 || this.way >= GateS5Gears.TABLE ? 0.0 : g.sky.wasX[this.way] - g.sky.x[this.way];
   }

   private double dz(GateS5Gears g) {
      return this.way < 0 || this.way >= GateS5Gears.TABLE ? 0.0 : g.sky.wasZ[this.way] - g.sky.z[this.way];
   }

   /** Its place on the world it is on. */
   double x(GateS5Gears g) {
      return g.localX(this.way, this.mob.getX());
   }

   double z(GateS5Gears g) {
      return g.localZ(this.way, this.mob.getZ());
   }

   /** Its own push must not take it over an edge; one who fell all the same is set back. True if it had fallen. */
   boolean kept(GateS5Gears g) {
      if (this.led) {
         return false;
      }
      if (g.stage.y(this.mob.getY()) < -7.0) {
         this.home(g);
         return true;
      }
      Vec3 go = this.mob.getDeltaMovement();
      if (this.way >= 0 && this.mob.onGround() && go.horizontalDistanceSqr() > 1.0E-4) {
         double u = this.x(g) + go.x * 3.0, w = this.z(g) + go.z * 3.0;
         if (g.top(this.way, Mth.floor(u + 0.5), Mth.floor(w + 0.5)) < -1.0) {
            this.mob.setDeltaMovement(0.0, go.y, 0.0);
         }
      }
      return false;
   }

   /** Back to where it last stood, or to the middle of whatever is still there. */
   void home(GateS5Gears g) {
      int to = this.way >= 0 && (this.way == GateS5Gears.TABLE || g.sky.there[this.way]) ? this.way : GateS5Gears.TABLE;
      double u = this.lastX, w = this.lastZ, top = g.top(to, Mth.floor(u + 0.5), Mth.floor(w + 0.5));
      if (to != this.way || top < -1.0) {
         int[] free = near(g, to, 0, 0);
         u = free[0];
         w = free[1];
         top = g.top(to, free[0], free[1]);
      }
      Vec3 at = g.world(to, u, top + 0.1, w);
      this.way = to;
      this.mob.setDeltaMovement(Vec3.ZERO);
      this.mob.fallDistance = 0.0F;
      this.mob.teleportTo(at.x, at.y, at.z);
   }

   /** The free column nearest to this one that is no higher than a step. */
   static int[] near(GateS5Gears g, int way, int x, int z) {
      double low = way < GateS5Gears.TABLE ? GateS5Orbit.y(way) : 0.0;
      int[] best = {0, 0};
      double least = 1.0E9;
      int r = g.radius(way);
      for (int i = -r; i <= r; i++) {
         for (int j = -r; j <= r; j++) {
            double top = g.top(way, i, j), d = Math.hypot(i - x, j - z) + 0.02 * Math.hypot(i, j);
            if (top > -1.0 && top <= low + 1.0 && d < least) {
               least = d;
               best = new int[]{i, j};
            }
         }
      }
      return best;
   }

   private static int at(int x, int z) {
      return (z + WIDE / 2) * WIDE + x + WIDE / 2;
   }

   private boolean steps(double from, double to) {
      return to > -1.0 && to - from <= this.climbs && from - to <= 3.5;
   }

   /** Walks towards a place of the world it is on. False if there is no way. */
   boolean go(GateS5Gears g, double x, double z, double speed) {
      if (this.way < 0) {
         return false;
      }
      int gx = Mth.floor(x + 0.5), gz = Mth.floor(z + 0.5), r = g.radius(this.way);
      if (g.top(this.way, gx, gz) < -1.0 || g.top(this.way, gx, gz) > 8.5) {
         int[] free = near(g, this.way, gx, gz);
         gx = free[0];
         gz = free[1];
      }
      int cx = Mth.floor(this.x(g) + 0.5), cz = Mth.floor(this.z(g) + 0.5);
      int to = at(gx, gz);
      if (to != this.goal || this.goalWay != this.way || this.mob.tickCount - this.reckoned > 40) {
         this.goal = to;
         this.goalWay = this.way;
         this.reckoned = this.mob.tickCount;
         Arrays.fill(this.far, (short)-1);
         int[] next = new int[WIDE * WIDE];
         int head = 0, tail = 0;
         next[tail++] = to;
         this.far[to] = 0;
         while (head < tail) {
            int k = next[head++], i = k % WIDE - WIDE / 2, j = k / WIDE - WIDE / 2;
            double here = g.top(this.way, i, j);
            for (int d = 0; d < 8; d++) {
               int a = i + DX[d], b = j + DZ[d];
               if (Math.abs(a) > r || Math.abs(b) > r || this.far[at(a, b)] >= 0) {
                  continue;
               }
               double there = g.top(this.way, a, b);
               // reckoned from the goal back: the step is from there to here
               if (!this.steps(there, here) || there < -1.0 || d > 3 && (!this.steps(there, g.top(this.way, a, j)) || !this.steps(there, g.top(this.way, i, b)))) {
                  continue;
               }
               this.far[at(a, b)] = (short)(this.far[k] + 1);
               next[tail++] = at(a, b);
            }
         }
      }
      if (cx == gx && cz == gz) {
         Vec3 there = g.world(this.way, x, 0, z);
         this.mob.getMoveControl().setWantedPosition(there.x, this.mob.getY(), there.z, speed);
         return true;
      }
      int best = Math.abs(cx) > WIDE / 2 || Math.abs(cz) > WIDE / 2 || this.far[at(cx, cz)] < 0 ? Integer.MAX_VALUE : this.far[at(cx, cz)], bx = cx, bz = cz;
      for (int d = 0; d < 8; d++) {
         int a = cx + DX[d], b = cz + DZ[d];
         if (Math.abs(a) > r || Math.abs(b) > r || this.far[at(a, b)] < 0 || this.far[at(a, b)] >= best || !this.steps(this.mob.getY() - g.stage.middle.getY(), g.top(this.way, a, b))) {
            continue;
         }
         if (d > 3 && (!this.steps(this.mob.getY() - g.stage.middle.getY(), g.top(this.way, a, cz)) || !this.steps(this.mob.getY() - g.stage.middle.getY(), g.top(this.way, cx, b)))) {
            continue;
         }
         best = this.far[at(a, b)];
         bx = a;
         bz = b;
      }
      if (bx == cx && bz == cz) {
         return false;
      }
      Vec3 there = g.world(this.way, bx, g.top(this.way, bx, bz), bz);
      this.mob.getMoveControl().setWantedPosition(there.x, there.y, there.z, speed);
      return true;
   }

   private static final int[] DX = {1, -1, 0, 0, 1, 1, -1, -1}, DZ = {0, 0, 1, -1, 1, -1, 1, -1};

   /** The column of a world's edge nearest to a place in the level: where to wait for one on another world, or to leap from. */
   int[] edge(GateS5Gears g, double wx, double wz) {
      double u = g.localX(this.way, wx), w = g.localZ(this.way, wz), d = Math.max(0.1, Math.hypot(u, w)), r = Math.min(d, g.radius(this.way) - 1.2);
      return near(g, this.way, (int)Math.round(u / d * r), (int)Math.round(w / d * r));
   }

   /** Goes sideways or back a little without falling: the push in blocks a tick. True if the ground there bears it. */
   boolean drift(GateS5Gears g, double vx, double vz) {
      double u = this.x(g) + vx * 8.0, w = this.z(g) + vz * 8.0;
      if (this.way < 0 || !this.steps(this.mob.getY() - g.stage.middle.getY(), g.top(this.way, Mth.floor(u + 0.5), Mth.floor(w + 0.5)))) {
         return false;
      }
      this.mob.setDeltaMovement(vx, this.mob.getDeltaMovement().y, vz);
      return true;
   }
}
