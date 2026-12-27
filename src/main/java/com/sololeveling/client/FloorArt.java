package com.sololeveling.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.sololeveling.FloorMob;
import com.sololeveling.FloorPlan;
import com.sololeveling.GatePlan;
import com.sololeveling.GateRoll;
import com.sololeveling.GateSpace;
import com.sololeveling.PlayerData;
import com.sololeveling.Sys;
import com.sololeveling.FloorProp;
import com.sololeveling.Pocket;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import org.joml.Vector3f;

/**
 * How one of the descent's floors looks alive ({@link FloorPlan}): a class {@code com.sololeveling.client.FloorNNArt}
 * extends this one and is found by its floor's number. Its shapes are made in the plan; here their bones are turned, and
 * the floor is given its air. {@code ramp}, {@code hold} and {@code sin} are there for easing.
 */
abstract class FloorArt {
   private static final Map<Integer, FloorArt> ARTS = new HashMap<>();
   private static final FloorArt PLAIN = new FloorArt() {
   };

   static {
      for (FloorPlan plan : FloorPlan.all()) {
         try {
            var make = Class.forName("com.sololeveling.client.Floor" + FloorPlan.two(plan.floor) + "Art").getDeclaredConstructor();
            make.setAccessible(true);
            ARTS.put(plan.floor, (FloorArt)make.newInstance());
         } catch (ClassNotFoundException none) {
            ARTS.put(plan.floor, PLAIN);
         } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("The art of floor " + plan.floor + " cannot be made", e);
         }
      }
   }

   static {
      for (GatePlan plan : GatePlan.gates()) {
         try {
            var make = Class.forName("com.sololeveling.client.Gate" + plan.id.toUpperCase(java.util.Locale.ROOT) + "Art").getDeclaredConstructor();
            make.setAccessible(true);
            ARTS.put(plan.floor, (FloorArt)make.newInstance());
         } catch (ClassNotFoundException none) {
            ARTS.put(plan.floor, plan instanceof com.sololeveling.GateSample ? new GateSampleArt() : PLAIN);
         } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("The art of gate " + plan.id + " cannot be made", e);
         }
      }
   }

   static {
      for (com.sololeveling.AshPlan plan : com.sololeveling.AshPlan.lords()) {
         try {
            var make = Class.forName("com.sololeveling.client.AshLord" + plan.row.name() + "Art").getDeclaredConstructor();
            make.setAccessible(true);
            ARTS.put(plan.floor, (FloorArt)make.newInstance());
         } catch (ClassNotFoundException none) {
            ARTS.put(plan.floor, PLAIN);
         } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("The art of the Lord " + plan.row.name() + " cannot be made", e);
         }
      }
   }

   /** The art of a floor, a gate or a Lord of the ash, or null. */
   static FloorArt of(FloorPlan plan) {
      return plan == null ? null : ARTS.get(plan.floor);
   }

   /** The gate shown whole for pictures, with no fight in it; null in play. */
   static volatile GatePlan shown;

   /** What the gate says of itself now ({@code GateStage.mood}): 0 at first. For sky, fog and light. */
   static int mood() {
      Minecraft mc = Minecraft.getInstance();
      return mc.player == null || shown != null ? shownMood : Sys.data(mc.player).num("sgate.mood");
   }

   /** Ticks since the mood changed. */
   static float moodSince() {
      Minecraft mc = Minecraft.getInstance();
      return mc.player == null || mc.level == null || shown != null ? 1000.0F : Math.max(0.0F,
         (int)mc.level.getGameTime() - Sys.data(mc.player).num("sgate.moodat") + mc.getTimer().getGameTimeDeltaPartialTick(false));
   }

   /** For pictures: the mood {@link #shown} is seen in. */
   static volatile int shownMood;

   /** How the gate was rolled: its arrangement, twist, whether it is red. Null outside one. */
   static GateRoll.Roll roll() {
      Minecraft mc = Minecraft.getInstance();
      return gate() == null || shown != null || mc.player == null ? null : GateRoll.Roll.unpack(Sys.data(mc.player).num("sgate.roll"));
   }

   /** The Lord's phase now, 0 before it has risen. */
   static int phase() {
      Minecraft mc = Minecraft.getInstance();
      return gate() == null || shown != null || mc.player == null ? 0 : Sys.data(mc.player).num("sgate.phase");
   }

   /** The gate the camera's owner is in, or null. */
   static GatePlan gate() {
      Minecraft mc = Minecraft.getInstance();
      if (mc.level == null || mc.player == null || !GateSpace.is(mc.level)) {
         return null;
      }
      if (shown != null) {
         return shown;
      }
      PlayerData data = Sys.data(mc.player);
      return data.num("sgate.state") == 0 ? null : GateRoll.Roll.unpack(data.num("sgate.roll")).plan();
   }

   /** The art of a floor that has a plan, or null. */
   static FloorArt of(int floor) {
      return ARTS.get(floor);
   }

   /** The art of the floor the camera's owner is on, or null. */
   static FloorArt here() {
      Minecraft mc = Minecraft.getInstance();
      if (mc.level == null || mc.player == null) {
         return null;
      }
      return GateSpace.is(mc.level) ? of(gate()) : Pocket.is(mc.level) ? of(Pocket.floorAt(mc.level, mc.player.getBlockX())) : null;
   }

   // ---------------------------------------------------------------- how things move

   /**
    * Turns a creature's bones. {@code act} and {@code t} are what it is doing and for how many ticks
    * ({@link FloorMob#SLEEP}, WAKE, REEL, REST or one of its own), {@code walk} from 0 to 1 how fast it goes and
    * {@code step} how far it has gone, in turns of a leg; {@code dying} is 0 while it lives, then goes to 1.
    */
   void pose(FloorMob mob, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int act, float t, float walk, float step, float dying) {
   }

   /** Turns a thing's bones: {@code state} is what it was told to do, {@code since} for how many ticks. The hall's fittings come here too, as "hall". */
   void pose(FloorProp prop, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int state, float since) {
   }

   // ---------------------------------------------------------------- its air

   /** A gate's sky, drawn anew each frame: {@link GateSky} has a dome of colours, stars, suns and cloud. Black if it draws none. */
   void sky(GateSky sky) {
   }

   /** The colour far things fade into. */
   int fog() {
      return 0x0B0D12;
   }

   float fogNear() {
      return 30.0F;
   }

   float fogFar() {
      return 230.0F;
   }

   /**
    * The colour and strength of light, where {@code lit} goes from 0 in the dark to 1 beside a lamp. Not used while a
    * shader pack draws. Never leave the dark black: a hunter must see where they step.
    */
   void light(float lit, float sky, Vector3f colours) {
      colours.set(0.26F + 0.95F * lit, 0.25F + 0.82F * lit, 0.31F + 0.66F * lit);
   }

   // ---------------------------------------------------------------- easing

   static float ramp(float t, float from, float to) {
      return DeepArt.ramp(t, from, to);
   }

   static float hold(float t, float a, float b, float c, float d) {
      return DeepArt.hold(t, a, b, c, d);
   }

   static float sin(float t) {
      return net.minecraft.util.Mth.sin(t);
   }
}
