package com.sololeveling;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;

/**
 * One of the descent's eighteen floors between its bosses (docs/floors/README.md). A floor lives in its own files: a
 * class {@code com.sololeveling.FloorNN} extends this one, {@code com.sololeveling.client.FloorNNArt} says how its shapes
 * move and what its air looks like, and its words and sounds are in {@code assets/floorNN}. All of them are found by the
 * floor's number, so no file is shared between floors. A floor without a class keeps its old landscape.
 *
 * <p>All places are counted from the floor's middle: x east, z south, y 0 where hunters' feet are. The lift stands at
 * {@link #entry}, at the south end, and hunters look north.
 */
public abstract class FloorPlan {
   private static final Map<Integer, FloorPlan> PLANS = new HashMap<>();

   static {
      for (int floor = 1; floor <= 20; floor++) {
         try {
            PLANS.put(floor, (FloorPlan)Class.forName("com.sololeveling.Floor" + two(floor)).getDeclaredConstructor().newInstance());
         } catch (ClassNotFoundException none) {
            if (floor == 19 && Boolean.getBoolean("sololeveling.samplefloor")) {
               PLANS.put(floor, new FloorSample());
            }
         } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Floor " + floor + " cannot be made", e);
         }
      }
   }

   /** The floor's number. */
   public final int floor;

   protected FloorPlan(int floor) {
      this.floor = floor;
   }

   /** Three letters that name its shapes and creatures: {@code f07}, or {@code gb1} for a gate. */
   public String code() {
      return "f" + two(this.floor);
   }

   /** Where its words are kept: {@code floor07}, or {@code gateb1} for a gate. */
   public String words() {
      return "floor" + two(this.floor);
   }

   /** The plan these three letters stand for, floor or gate, or null. */
   public static FloorPlan byCode(String code) {
      if (code.length() != 3) {
         return null;
      }
      if (code.charAt(0) == 'g') {
         return GatePlan.of(code.substring(1));
      }
      if (code.charAt(0) == 'a') {
         return AshPlan.of(code);
      }
      if (code.charAt(0) != 'f' || !Character.isDigit(code.charAt(1)) || !Character.isDigit(code.charAt(2))) {
         return null;
      }
      return of(Integer.parseInt(code.substring(1)));
   }

   /** The plan of a floor, or null. */
   public static FloorPlan of(int floor) {
      return aside ? null : PLANS.get(floor);
   }

   /** For the self-test of the plain landscapes, which stand in for a floor without a plan: true hides the plans. */
   static volatile boolean aside;

   public static List<FloorPlan> all() {
      return PLANS.values().stream().sorted(java.util.Comparator.comparingInt(p -> p.floor)).toList();
   }

   public static String two(int floor) {
      return floor < 10 ? "0" + floor : Integer.toString(floor);
   }

   // ---------------------------------------------------------------- the place

   /** All the room the floor takes, its outermost blocks included. At most 60 down, 190 up and 120 to each side. */
   public abstract BoundingBox room();

   /** Where hunters come in: the middle of the lift's car. It needs 7 x 7 free blocks round it, 6 high, and a floor under it. */
   public abstract BlockPos entry();

   /** Where the fight has its heart. */
   public abstract BlockPos heart();

   /** Every block of the floor. Runs on another thread, once: the same call must always give the same blocks. */
   protected abstract void build(FloorCanvas canvas);

   /** Hunters lower than this have fallen: it costs them {@link #fallCost} of their health and sets them back on the last safe ground. */
   public int fallBelow() {
      return -5;
   }

   public float fallCost() {
      return 0.1F;
   }

   /** This hunter fell and has just been set back, their health already paid. */
   protected void fell(FloorStage stage, net.minecraft.server.level.ServerPlayer player) {
   }

   /**
    * True if this floor reshapes its family's twist: the general one ({@link SpireTwists}) stays away, the plan does its
    * own, and the menu shows floorNN.twist (its name) and floorNN.twist.desc (one line) from the floor's language file.
    */
   public boolean ownTwist() {
      return false;
   }

   /** How far this shape reaches from its own place, in blocks: more than that out of sight and it is not drawn. */
   public double reach(String shape) {
      return 24.0;
   }

   /** False for ground a hunter who fell should not be set back on (a belt, a breaking floe). */
   protected boolean safe(double x, double y, double z) {
      return true;
   }

   /** The floor has no roof and hangs in the dark: a violet sky of stars is drawn round it, as on the last floor. */
   public boolean openVoid() {
      return false;
   }

   /** True where the sky is the Void's: the last floor, and those that say so. */
   public static boolean voidAt(int floor) {
      return floor == Floors.FLOORS || of(floor) != null && of(floor).openVoid();
   }

   /** The view distance in chunks this floor needs to be seen to its far end; 0 if the pack's own will do ({@code client.FarSight}). */
   public int sight() {
      return 0;
   }

   // ---------------------------------------------------------------- its shapes

   /**
    * Draws one of the floor's shapes: a monster, a thing, a piece of machinery. The full name of a shape is
    * {@code fNN/name}; this gets the name alone. Runs on the client, on another thread.
    */
   protected abstract void shape(String name, SculptProps s);

   /** Shapes worked out during the ride, so that nothing pops up on arrival. Names alone. */
   public List<String> shapes() {
      return List.of();
   }

   protected final String full(String shape) {
      return this.code() + "/" + shape;
   }

   /** The shape with this full name, or null if it is no floor's. */
   static SculptProps make(String name) {
      if (name.length() < 5 || name.charAt(3) != '/') {
         return null;
      }
      FloorPlan plan = byCode(name.substring(0, 3));
      if (plan == null) {
         return null;
      }
      SculptProps s = new SculptProps();
      plan.shape(name.substring(4), s);
      return s;
   }

   /**
    * One picture of the floor for looking at it (gradle --offline runDeepClient -Ponly=fNN): where the camera stands, in
    * the floor's own places, 180 being north, and the ticks waited. With {@code act} at least 0 the first creature of
    * that type is stood 6 blocks before the camera, turned to it, and begins that attack.
    */
   public record View(String name, double x, double y, double z, float yaw, float pitch, int after, String creature, int act) {
      public View(String name, double x, double y, double z, float yaw, float pitch) {
         this(name, x, y, z, yaw, pitch, 60, null, -1);
      }
   }

   public List<View> views() {
      BlockPos e = this.entry();
      return List.of(new View("lift", e.getX(), e.getY() + 0.5, e.getZ(), 180, -4));
   }

   // ---------------------------------------------------------------- its creatures and its fight

   /** Registers the floor's creatures: {@code FloorMob.type(...)} into static fields. Runs once, as the mod is loaded. */
   protected void register() {
   }

   /** Their health, damage and speed: {@code event.put(TYPE.get(), FloorMob.stats(...))}. */
   protected void attributes(EntityAttributeCreationEvent event) {
   }

   /** How many the floor menu says hold the floor. */
   public abstract int enemies();

   /** A fight begins: put the floor's things and creatures in their places. */
   protected abstract void begin(FloorStage stage);

   /** Every tick while hunters are here, also after the win ({@link FloorStage#won}). */
   protected void tick(FloorStage stage) {
   }

   /** The last one is down. */
   protected void won(FloorStage stage) {
   }
}
