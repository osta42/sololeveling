package com.sololeveling;

import static com.sololeveling.Floor04Ground.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The beasts' ways through the Kennels: fixed places round the rings and the straight lines between them that a body can
 * walk. The game's own path search is dear round a curved fence and gives up half way; this never does. What is open is
 * read from the blocks as they stand, so it is made again when the shutters go up.
 */
final class Floor04Net {
   private static final double REACH = 13.5;
   /** This near to a place counts as being at it. */
   static final double NEAR = .7;

   private static final class Spot {
      final Vec3 at;
      final boolean cage;
      final List<Spot> to = new ArrayList<>();
      final List<Boolean> wide = new ArrayList<>();
      final int n;

      Spot(Vec3 at, boolean cage, int n) {
         this.at = at;
         this.cage = cage;
         this.n = n;
      }
   }

   /** How far every place is from one hunter, for a slim body and for a broad one. */
   private static final class Field {
      double[] slim, broad;
      long made;
   }

   private final ServerLevel level;
   private final BlockPos middle;
   private final List<Spot> spots = new ArrayList<>();
   private final Map<UUID, Field> fields = new HashMap<>();

   Floor04Net(ServerLevel level, BlockPos middle) {
      this.level = level;
      this.middle = middle;
      for (int i = 0; i < 32; i++) {
         this.ring(OUTER_WALK, i * 11.25, 0, false);
      }
      for (int i = 0; i < 24; i++) {
         this.ring(MIDDLE_WALK, i * 15, 0, false);
         this.ring(RIM, i * 15, 0, false);
      }
      for (int k = 0; k < 16; k++) {
         this.ring(36, k * 22.5, 0, k % 8 != 0);
      }
      for (double[] s : INNER) {
         this.ring(22, (s[0] + s[1]) / 2, 0, true);
      }
      for (int b = 90; b <= 270; b += 90) {
         this.ring(22, b, 0, false);
      }
      for (int side = -1; side <= 1; side += 2) {
         for (int i = 0; i < 7; i++) {
            double[] s = outer(side, i);
            double b = (s[0] + s[1]) / 2;
            this.ring(OUTER_WALK, b, 0, true);
            this.ring(51, b, 0, true);
         }
         this.add(side * 10.5, 0, 0, false);
         this.add(side * 5, 0, 0, false);
         this.add(side * 10, 0, -51.5, true);
      }
      for (int i = 0; i < 8; i++) {
         if (i % 4 != 2) {
            this.ring(9, i * 45, PIT_FLOOR, false);
         }
      }
      this.add(0, PIT_FLOOR, 0, false);
      this.add(0, 0, -50, true);
      this.add(0, 0, 48, false);
      this.open();
   }

   private void ring(double r, double b, int y, boolean cage) {
      this.add(x(r, b), y, z(r, b), cage);
   }

   private void add(double x, double y, double z, boolean cage) {
      Vec3 at = this.world(x, y, z);
      double feet = this.feet(at.x, at.z, y == PIT_FLOOR || Math.hypot(x, z) > PIT ? at.y : at.y - (14.5 - Math.abs(x)) * .5);
      if (!Double.isNaN(feet)) {
         this.spots.add(new Spot(new Vec3(at.x, feet, at.z), cage, this.spots.size()));
      }
   }

   Vec3 world(double x, double y, double z) {
      return new Vec3(this.middle.getX() + .5 + x, this.middle.getY() + y, this.middle.getZ() + .5 + z);
   }

   double r(Vec3 at) {
      return Math.hypot(at.x - this.middle.getX() - .5, at.z - this.middle.getZ() - .5);
   }

   double bearingOf(Vec3 at) {
      return bearing(at.x - this.middle.getX() - .5, at.z - this.middle.getZ() - .5);
   }

   /** Looks again at which places can be walked between. */
   void open() {
      this.fields.clear();
      for (Spot spot : this.spots) {
         spot.to.clear();
         spot.wide.clear();
      }
      for (int i = 0; i < this.spots.size(); i++) {
         for (int k = i + 1; k < this.spots.size(); k++) {
            Spot a = this.spots.get(i), b = this.spots.get(k);
            if (a.at.distanceTo(b.at) > REACH || !this.line(a.at, b.at, .7)) {
               continue;
            }
            boolean wide = !a.cage && !b.cage && !this.caged(a.at, b.at) && this.line(a.at, b.at, 1.3);
            a.to.add(b);
            a.wide.add(wide);
            b.to.add(a);
            b.wide.add(wide);
         }
      }
   }

   /** Does this way lead through a cage? The holes are wide enough for a broad body only if it comes at them dead straight. */
   private boolean caged(Vec3 a, Vec3 b) {
      for (int i = 0; i <= 30; i++) {
         Vec3 at = a.lerp(b, i / 30.0);
         double r = this.r(at);
         if (r > INNER_IN + 1 && r < INNER_OUT - 1 && Floor04.inner(this.bearingOf(at)) != null || r > MIDDLE_IN + 1 && r < MIDDLE_OUT - 1 && Math.abs(at.x - this.middle.getX() - .5) > 6) {
            return true;
         }
      }
      return false;
   }

   // ---------------------------------------------------------------- the ground

   private double top(int x, int y, int z) {
      BlockPos pos = new BlockPos(x, y, z);
      VoxelShape shape = this.level.getBlockState(pos).getCollisionShape(this.level, pos);
      return shape.isEmpty() ? Double.NaN : y + shape.max(Direction.Axis.Y);
   }

   /** The height of the ground within a step of {@code y}, with room for a body over it, or NaN. */
   double feet(double x, double z, double y) {
      int bx = (int)Math.floor(x), bz = (int)Math.floor(z);
      for (int by = (int)Math.floor(y + 1.01); by >= (int)Math.floor(y - 1.6); by--) {
         double top = this.top(bx, by, bz);
         if (Double.isNaN(top)) {
            continue;
         }
         return top > y + 1.05 || top < y - 1.15 || !Double.isNaN(this.top(bx, by + 1, bz)) || !Double.isNaN(this.top(bx, by + 2, bz)) ? Double.NaN : top;
      }
      return Double.NaN;
   }

   /** Can a body this broad (half its width) walk straight from one place to the other? */
   boolean line(Vec3 a, Vec3 b, double half) {
      double dx = b.x - a.x, dz = b.z - a.z, d = Math.hypot(dx, dz);
      if (d < .01) {
         return Math.abs(a.y - b.y) < 1.2;
      }
      int n = (int)Math.ceil(d / .5);
      double px = -dz / d * half, pz = dx / d * half, y = a.y;
      for (int i = 0; i <= n; i++) {
         double x = a.x + dx * i / n, z = a.z + dz * i / n, at = this.feet(x, z, y);
         if (Double.isNaN(at)) {
            return false;
         }
         y = at;
         if (i > 0 && i < n && (Double.isNaN(this.feet(x + px, z + pz, y)) || Double.isNaN(this.feet(x - px, z - pz, y)))) {
            return false;
         }
      }
      return Math.abs(y - b.y) < 1.7;
   }

   /** Nothing but bars, or nothing at all, between two points: walls and posts stop a cry, bars do not. */
   boolean heard(Vec3 a, Vec3 b) {
      int n = (int)Math.ceil(a.distanceTo(b) / .4);
      for (int i = 1; i < n; i++) {
         BlockPos pos = BlockPos.containing(a.lerp(b, i / (double)n));
         var state = this.level.getBlockState(pos);
         if (!state.is(net.minecraft.world.level.block.Blocks.BARRIER) && !state.getCollisionShape(this.level, pos).isEmpty()) {
            return false;
         }
      }
      return true;
   }

   // ---------------------------------------------------------------- the way

   private Field field(UUID who, Vec3 at) {
      long now = this.level.getGameTime();
      Field field = this.fields.computeIfAbsent(who, k -> new Field());
      if (field.slim == null || now - field.made >= 8 || now < field.made) {
         field.made = now;
         Spot from = this.near(at, .3, false);
         field.slim = this.spread(from, at, false);
         Spot broad = this.near(at, .3, true);
         field.broad = this.spread(broad, at, true);
      }
      return field;
   }

   /** The nearest place that can be walked to straight, or simply the nearest. */
   private Spot near(Vec3 at, double half, boolean broad) {
      List<Spot> all = new ArrayList<>(this.spots.stream().filter(s -> !broad || !s.cage).toList());
      all.sort(java.util.Comparator.comparingDouble(s -> s.at.distanceToSqr(at)));
      for (int i = 0; i < Math.min(6, all.size()); i++) {
         if (all.get(i).at.distanceTo(at) < REACH && this.line(all.get(i).at, at, half)) {
            return all.get(i);
         }
      }
      return all.getFirst();
   }

   private double[] spread(Spot from, Vec3 at, boolean broad) {
      double[] far = new double[this.spots.size()];
      Arrays.fill(far, 1e9);
      far[from.n] = from.at.distanceTo(at);
      PriorityQueue<double[]> next = new PriorityQueue<>(java.util.Comparator.comparingDouble(e -> e[0]));
      next.add(new double[] {far[from.n], from.n});
      while (!next.isEmpty()) {
         double[] e = next.poll();
         Spot spot = this.spots.get((int)e[1]);
         if (e[0] > far[spot.n]) {
            continue;
         }
         for (int i = 0; i < spot.to.size(); i++) {
            Spot to = spot.to.get(i);
            double d = e[0] + spot.at.distanceTo(to.at);
            if ((!broad || spot.wide.get(i)) && d < far[to.n]) {
               far[to.n] = d;
               next.add(new double[] {d, to.n});
            }
         }
      }
      return far;
   }

   /** Where to go next on the way to someone, or null if there is no way. */
   Vec3 next(Vec3 at, UUID who, Vec3 to, boolean broad) {
      Field field = this.field(who, to);
      double[] far = broad ? field.broad : field.slim;
      List<Spot> all = new ArrayList<>();
      for (Spot spot : this.spots) {
         if (spot.at.distanceTo(at) < REACH && far[spot.n] < 1e8) {
            if (spot.at.distanceTo(at) < NEAR) {
               // at a place: on by its own ways, which are known to be free
               Vec3 on = null;
               double least = far[spot.n];
               for (int i = 0; i < spot.to.size(); i++) {
                  if ((!broad || spot.wide.get(i)) && far[spot.to.get(i).n] < least) {
                     least = far[spot.to.get(i).n];
                     on = spot.to.get(i).at;
                  }
               }
               if (on != null) {
                  return on;
               }
            }
            all.add(spot);
         }
      }
      all.sort(java.util.Comparator.comparingDouble(s -> far[s.n] + s.at.distanceTo(at)));
      for (Spot spot : all) {
         if (spot.at.distanceTo(at) > NEAR && this.line(at, spot.at, broad ? 1.2 : .5)) {
            return spot.at;
         }
      }
      return null;
   }

   /** The nearest place of all, for one that is stuck. */
   Vec3 nearest(Vec3 at, boolean broad) {
      return this.spots.stream().filter(s -> !broad || !s.cage).min(java.util.Comparator.comparingDouble(s -> s.at.distanceToSqr(at))).orElseThrow().at;
   }
}
