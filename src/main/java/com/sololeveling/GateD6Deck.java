package com.sololeveling;

import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * The turning floors of gate d6 (docs/gates/d6-iron-carousel.md, section 3). What bears everyone are still blocks; what
 * turns is drawn over them. One formula gives a deck's angle to the server and to every client from the state of its gear
 * wheel, so nothing is sent while it turns. A hunter is carried by their own game, before their own step, by just the
 * angle the drawn deck turns in that tick: the boards never slide under them and nobody is pulled back. The server
 * carries only the creatures ({@link GateD6Ride}).
 *
 * <p>Angles are degrees about the upright axis, as a bone's own turn: a place at (x, z) from the middle goes to
 * (x cos + z sin, z cos - x sin).
 */
public final class GateD6Deck {
   public static final int LITTLE = 0, INNER = 1, OUTER = 2;
   /** The great carousel's middle, and how high its deck lies. */
   public static final int CX = 0, CY = 1, CZ = -14;
   /** Where the decks end: the drum, the seam between inner and outer, the still rim; and the little one's edge. */
   public static final double DRUM = 5.2, SEAM = 12.0, RIM = 20.0, EDGE = 6.4;
   /** The brass rails the horses run on. */
   public static final double[] RAILS = {7.6, 10.4, 13.8, 16.2, 18.6};
   /** The little roundabout's middle, for each arrangement. */
   public static final int[][] SMALL = {{0, 22}, {25, 23}};

   /** Speeds a deck can have, in degrees a tick. {@link #STILL} comes to rest slowly, at the end. */
   public static final int STOP = 0, IDLE = 1, FIRST = 2, SECOND = 3, SECOND_BACK = 4, RED = 5, RED_BACK = 6, CHILD = 7, STILL = 8;
   static final double[] SPEED = {0.0, 0.14, 0.24, 0.38, -0.50, 0.45, -0.60, 0.55, 0.0};

   private GateD6Deck() {
   }

   // ---------------------------------------------------------------- the rule

   /** How long a change to this speed takes. */
   public static int ease(int to) {
      return to == STILL ? 220 : 40;
   }

   static int state(double angle, int from, int to) {
      return (int)Math.round(Mth.positiveModulo(angle, 360.0) * 100.0) % 36000 | from << 16 | to << 21;
   }

   public static int speed(int state) {
      return state >> 21 & 31;
   }

   /** Where a deck stands this long after its gear was told of the last change. */
   public static double angle(int state, double since) {
      double at = (state & 0xFFFF) / 100.0, from = SPEED[state >> 16 & 31], to = SPEED[speed(state)], s = Math.max(0.0, since), e = ease(speed(state));
      return s < e ? at + from * s + (to - from) * s * s / (2.0 * e) : at + (from + to) * e / 2.0 + to * (s - e);
   }

   /** Degrees a tick just now. */
   public static double pace(int state, double since) {
      double from = SPEED[state >> 16 & 31], to = SPEED[speed(state)];
      return Mth.lerp(Mth.clamp(since / ease(speed(state)), 0.0, 1.0), from, to);
   }

   /** What someone this far from the great carousel's middle is turned by, if its decks turn by these: it fades over the last half block before a seam. */
   static double pull(double r, double inner, double outer) {
      if (r < SEAM) {
         return Mth.lerp(Mth.clamp((r - SEAM + 0.25) * 2.0, 0.0, 0.5), inner, outer);
      }
      double seam = Mth.lerp(Mth.clamp((r - SEAM + 0.25) * 2.0, 0.5, 1.0), inner, outer);
      return seam * Mth.clamp((RIM + 0.25 - r) * 2.0, 0.0, 1.0);
   }

   static double pull(double r, double little) {
      return little * Mth.clamp((EDGE + 0.25 - r) * 2.0, 0.0, 1.0);
   }

   /** Someone at this place, counted from a middle, turned by so many degrees: the step that takes. */
   public static Vec3 step(double x, double z, double degrees) {
      double a = Math.toRadians(degrees), c = Math.cos(a), s = Math.sin(a);
      return new Vec3(x * c + z * s - x, 0.0, z * c - x * s - z);
   }

   /** Which deck a place in the gate lies on, or -1. */
   public static int deck(int arrangement, double x, double y, double z) {
      double r = Math.hypot(x - CX, z - CZ);
      if (r < RIM && y > CY - 0.4 && y < CY + 0.7) {
         return r < DRUM - 0.4 ? -1 : r < SEAM ? INNER : OUTER;
      }
      int[] small = SMALL[arrangement & 1];
      return y > -0.4 && y < 0.7 && Math.hypot(x - small[0], z - small[1]) < EDGE ? LITTLE : -1;
   }

   /** The rail nearest to this distance from the middle; {@code deck} narrows it to one deck, or -1. */
   static int rail(double r, int deck) {
      int best = -1;
      for (int i = 0; i < RAILS.length; i++) {
         if ((deck < 0 || (i < 2 ? INNER : OUTER) == deck) && (best < 0 || Math.abs(RAILS[i] - r) < Math.abs(RAILS[best] - r))) {
            best = i;
         }
      }
      return best;
   }

   // ---------------------------------------------------------------- three horses on a rail: one path, for picture and blow

   /** Ticks: down their poles, standing with the rail lit, off; and back up at the end. */
   public static final int DOWN = 24, GO = 40, UP = 24;
   static final double RUN = 0.8, LAP = Math.toRadians(300.0), APART = 6.5;

   static int ride(int rail, boolean back, double from, boolean halt) {
      return rail | (back ? 8 : 0) | (int)Math.round(Mth.positiveModulo(Math.toDegrees(from), 360.0) * 10.0) % 3600 << 4 | (halt ? 1 << 17 : 0);
   }

   public static int rail(int ride) {
      return ride & 7;
   }

   public static boolean back(int ride) {
      return (ride & 8) != 0;
   }

   public static boolean halted(int ride) {
      return (ride >> 17 & 1) != 0;
   }

   /** How long they run. */
   public static double runs(int ride) {
      return LAP * RAILS[rail(ride)] / RUN;
   }

   /** Where horse 0, 1 or 2 is, as an angle from the east toward the south. */
   public static double at(int ride, int horse, double since) {
      double r = RAILS[rail(ride)], way = back(ride) ? -1.0 : 1.0, from = Math.toRadians((ride >> 4 & 0x1FFF) / 10.0);
      double t = halted(ride) ? 0.0 : Mth.clamp(since - GO, 0.0, runs(ride));
      // softly off, and to a stand
      double lag = Math.min(6.0, t * 0.3);
      return from + way * (RUN * (t - lag) - APART * horse) / r;
   }

   // ---------------------------------------------------------------- the hunter's own game

   private static final FloorProp[] GEARS = new FloorProp[3];
   private static final double[] BEFORE = new double[3], NOW = new double[3];
   private static final int[] SEEN = new int[3];
   private static final Map<FloorProp, double[]> BEGAN = new WeakHashMap<>();
   private static int riding = -1, air;
   private static double grip;

   /** The angle of a deck as this client draws it, always counted on: it does not go back to 0 at a full turn. */
   public static double shown(int deck, float partial) {
      return Mth.lerp(partial, BEFORE[deck], NOW[deck]);
   }

   /** How far something put down on a deck has been taken round since, in degrees. */
   public static double rode(FloorProp prop, int deck, float partial) {
      double[] began = BEGAN.computeIfAbsent(prop, k -> {
         double ago = Math.min(20.0, prop.since(0.0F));
         return new double[]{NOW[deck] - (NOW[deck] - BEFORE[deck]) * ago};
      });
      return shown(deck, partial) - began[0];
   }

   /** The middle a deck turns about, on this client, or null. */
   public static Vec3 middle(int deck) {
      return GEARS[deck] == null ? null : GEARS[deck].position();
   }

   /** What the floor alone moved someone on this client in the last tick: take it off, and what is left is their own walking. */
   public static Vec3 carried(net.minecraft.world.entity.Entity one) {
      for (int i = 0; i < 3; i += 2) {
         Vec3 middle = middle(i);
         if (middle != null && Math.abs(one.getY() - middle.y) < 0.7) {
            double x = one.xo - middle.x, z = one.zo - middle.z, r = Math.hypot(x, z);
            if (r < (i == 0 ? EDGE : RIM) + 0.25) {
               return step(x, z, i == 0 ? pull(r, NOW[0] - BEFORE[0]) : pull(r, NOW[1] - BEFORE[1], NOW[2] - BEFORE[2]));
            }
         }
      }
      return Vec3.ZERO;
   }

   private static void look(Player player) {
      boolean all = true;
      for (int i = 0; i < 3; i++) {
         if (GEARS[i] != null && (GEARS[i].isRemoved() || GEARS[i].level() != player.level())) {
            GEARS[i] = null;
         }
         all &= GEARS[i] != null;
      }
      if (all || player.tickCount % 10 != 0) {
         return;
      }
      for (FloorProp prop : player.level().getEntitiesOfClass(FloorProp.class, player.getBoundingBox().inflate(130.0), p -> p.shape().startsWith("gd6/gear"))) {
         int i = prop.shape().charAt(8) - '0';
         if (i >= 0 && i < 3 && GEARS[i] == null) {
            GEARS[i] = prop;
            SEEN[i] = 0;
         }
      }
   }

   private static void run(int i) {
      FloorProp gear = GEARS[i];
      double since = gear.since(0.0F), should = angle(gear.state(), since), pace = pace(gear.state(), since);
      BEFORE[i] = NOW[i];
      double left = Mth.wrapDegrees(should - NOW[i]);
      if (SEEN[i] == 0 || Math.abs(left) > 12.0) {
         NOW[i] += left;
         BEFORE[i] = NOW[i] - pace;
      } else {
         // the level's time is set right every second: the deck only runs a little faster or slower to meet it, and never jumps
         double play = Math.abs(pace) * 0.12 + 0.004;
         NOW[i] += Mth.clamp(left, pace - play, pace + play);
      }
      SEEN[i] = 1;
   }

   /** The hunter whose own game this is, before they take their step. */
   static void carry(PlayerTickEvent.Pre event) {
      Player player = event.getEntity();
      if (!player.level().isClientSide || !player.isLocalPlayer()) {
         return;
      }
      if (!GateSpace.is(player.level())) {
         GEARS[0] = GEARS[1] = GEARS[2] = null;
         riding = -1;
         return;
      }
      look(player);
      for (int i = 0; i < 3; i++) {
         if (GEARS[i] != null) {
            run(i);
         }
      }
      if (GEARS[1] == null || GEARS[2] == null || player.isSpectator() || player.isPassenger() || player.getAbilities().flying) {
         riding = -1;
         grip = 0.0;
         return;
      }
      if (player.onGround()) {
         air = 0;
         riding = on(player);
      } else if (++air > 30 || player.isInWater() || player.isFallFlying()) {
         riding = -1;
      }
      // from still ground, or down from a leap, the pull comes on over four ticks
      grip = riding < 0 ? 0.0 : Math.min(1.0, grip + 0.25);
      if (riding < 0) {
         return;
      }
      Vec3 middle = GEARS[riding == LITTLE ? LITTLE : OUTER].position();
      double x = player.getX() - middle.x, z = player.getZ() - middle.z, r = Math.hypot(x, z);
      double by = riding == LITTLE ? pull(r, NOW[0] - BEFORE[0]) : pull(r, NOW[1] - BEFORE[1], NOW[2] - BEFORE[2]);
      if (Math.abs(by) > 1.0E-6) {
         Floor03Belts.shift(player, step(x, z, by * grip));
      }
   }

   /** 0 for the little deck, 2 for the great ones, -1 for still ground. */
   private static int on(Player player) {
      for (int i = 0; i < 3; i += 2) {
         if (GEARS[i] != null) {
            Vec3 middle = GEARS[i].position();
            double y = player.getY() - middle.y, r = Math.hypot(player.getX() - middle.x, player.getZ() - middle.z);
            if (y > -0.4 && y < 0.7 && r < (i == 0 ? EDGE : RIM) + 0.25) {
               return i;
            }
         }
      }
      return -1;
   }
}
