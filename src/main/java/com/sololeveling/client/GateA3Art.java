package com.sololeveling.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.sololeveling.FloorMob;
import com.sololeveling.FloorProp;
import com.sololeveling.GateA3Creature;
import com.sololeveling.GateA3Creatures.Drift;
import com.sololeveling.GateA3Creatures.Gnomon;
import com.sololeveling.GateA3Creatures.Minute;
import com.sololeveling.GateA3Creatures.OldPendulum;
import com.sololeveling.GateA3Creatures.Unwinder;
import com.sololeveling.GateA3Glass;
import com.sololeveling.GateA3Meridian;
import com.sololeveling.GateA3Sand;
import com.sololeveling.GateLord;
import com.sololeveling.GateRoll;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/**
 * How gate a3 looks alive: the glass, whose world is seen to roll over while the hunters are carried through the neck in a
 * wall of sand; the one tick that all bronze keeps; its creatures; and the evening that comes at last.
 */
final class GateA3Art extends FloorArt {
   private static final float U = 1 / 16F;
   private static final String[] LEGS = {"legA", "legB", "legC", "legD"};
   /** The tick of the game on which bronze moves, as the hall last told it. */
   private int beat;

   // ---------------------------------------------------------------- time

   /** Ticks since the last tick. */
   private float since(Level level, float partial) {
      return Math.floorMod(level.getGameTime() - this.beat, 20L) + partial;
   }

   private long ticks(Level level) {
      return Math.floorDiv(level.getGameTime() - this.beat, 20L);
   }

   /** What a thing does that jumps with the tick: from 0 to 1 in three game ticks, a little over and back. */
   private static float jump(float b) {
      return b >= 9 ? 1 : 1 - (float)(Math.exp(-b * .7) * Math.cos(b * 1.5));
   }

   /** The stride of bronze: up and down again within five ticks. */
   private static float stride(float b) {
      return b < 6 ? sin(b / 6 * Mth.PI) : 0;
   }

   private static boolean red() {
      GateRoll.Roll roll = roll();
      return roll != null && roll.red();
   }

   private static boolean dark() {
      GateRoll.Roll roll = roll();
      return roll != null && roll.twist() == GateRoll.Twist.DARKNESS;
   }

   // ---------------------------------------------------------------- the glass

   /** How far the world outside has rolled over, in degrees. */
   private static float rolled(int state, float since) {
      return switch (state) {
         case GateA3Sand.OVER_GOES -> 180 * ramp(since, 20, 110);
         case GateA3Sand.OVER -> 180;
         case GateA3Sand.BACK_GOES -> 180 + 180 * ramp(since, 20, 110);
         case GateA3Sand.SPIN -> 360 * ramp(since, 4, 56);
         default -> 0;
      };
   }

   private void hall(FloorProp prop, DeepArt.Pose p, float partial, float age, int told, float since) {
      this.beat = GateA3Sand.beat(told);
      int state = GateA3Sand.of(told);
      Level level = prop.level();
      float b = this.since(level, partial);
      long n = this.ticks(level);
      boolean going = state == GateA3Sand.OVER_GOES || state == GateA3Sand.BACK_GOES, ends = state == GateA3Sand.ENDS || state == GateA3Sand.ENDS_LOW;
      // the hunters are in the upper bulb
      boolean above = state == GateA3Sand.OVER || state == GateA3Sand.OVER_GOES && since >= GateA3Sand.CROSSES || state == GateA3Sand.BACK_GOES && since < GateA3Sand.CROSSES;
      boolean bare = !above && state != GateA3Sand.UPRIGHT && state != GateA3Sand.OVER_GOES && state != GateA3Sand.ENDS_LOW;
      p.turn("desert", rolled(state, since), 0, 0);
      // the lines of the glass, red in a red gate; at the end they go out from the neck down
      String on = red() ? "gr" : "gl", off = red() ? "gl" : "gr";
      for (int i = 0; i < 10; i++) {
         p.hide(off + i);
         if (ends && since > 220 + Math.abs(i - 4.5F) * 9) {
            p.hide(on + i);
         }
      }
      p.hide("caps");
      this.clocks(p, state, since, b, above, bare, going, ends);
      this.thread(p, age, state, since, above, bare, going, ends);
      // the sand above, seen from below
      int rings = state >= GateA3Sand.RINGS ? state - GateA3Sand.RINGS : above || state == GateA3Sand.ENDS ? 0 : 12;
      for (int i = 0; i < 12; i++) {
         if (i >= rings) {
            p.hide("up" + i);
         } else if (i == rings - 1 && state >= GateA3Sand.RINGS) {
            p.size("up" + i, 1, 1 - .5F * ramp(since, 0, 60), 1);
         }
      }
      if (rings == 0 && !above) {
         p.hide("funnel");
      }
      // the twelve hours of the dial
      for (int i = 0; i < 12; i++) {
         if (!bare) {
            p.hide("num" + i);
         }
         if (!ends || !bare || since < 220 + i * 5) {
            p.hide("lit" + i);
         } else {
            p.move("lit" + i, 0, .02F, 0).hide("num" + i);
         }
      }
      // the Movement
      boolean stands = going || state == GateA3Sand.SPIN || ends && since > 130;
      float tooth = 15 * (stands ? n : n + jump(b));
      p.turn("gear0", 0, tooth, 0).turn("gear1", 0, -tooth * 1.143F, 0).turn("gear2", 0, -tooth * 1.333F, 0).turn("wheel0", tooth, 0, 0).turn("wheel1", 0, 0, tooth);
      // the last grain
      if (!ends || since < 80) {
         p.hide("last");
      } else {
         float floor = state == GateA3Sand.ENDS_LOW ? 23 : 0, s = Math.min(1, (since - 80) / 50), hop = since > 130 && since < 142 ? 1.4F * sin((since - 130) / 12 * Mth.PI) : 0;
         p.move("last", 0, floor + (92 - floor) * (1 - s * s) + hop, 0).turn("last", s < 1 ? since * 9 : 0, since < 142 ? since * 14 : 0, 0);
      }
      this.shroud(prop, p, age, going, since);
   }

   private void clocks(DeepArt.Pose p, int state, float since, float b, boolean above, boolean bare, boolean going, boolean ends) {
      // jumping on the spot: ten to four, always
      float kick = going || ends && since > 130 ? 0 : 2.2F * sin(b * 1.3F) * (float)Math.exp(-b * .45F);
      float minute = 60 + kick, hour = -115 + kick * .1F;
      if (ends && since > 150) {
         // and then it goes on, by one place
         float s = jump(Math.min(20, since - 150));
         minute = 60 - 30 * s;
         hour = -115 - 2.5F * s;
      }
      if (bare) {
         p.turn("clock", -16.5F, -90, 0).move("clock", 26, 2, 0).hide("struts");
      } else {
         p.turn("clock", -16.5F, -37.8F, 0);
      }
      if (above) {
         p.turn("clocktwo", 16.5F, -37.8F, 180).hide("clock").hide("struts");
      } else {
         p.hide("clocktwo");
      }
      p.turn("minh", 0, 0, minute).turn("hourh", 0, 0, hour).turn("minhtwo", 0, 0, minute).turn("hourhtwo", 0, 0, hour);
   }

   private void thread(DeepArt.Pose p, float age, int state, float since, boolean above, boolean bare, boolean going, boolean ends) {
      String mark = red() ? "r" : "", other = red() ? "" : "r";
      p.hide("thread" + other).hide("spread" + other);
      for (int k = 0; k < 3; k++) {
         p.hide("grain" + other + k);
      }
      float thin = ends ? 1 - .93F * ramp(since, 0, 74) : 1;
      boolean runs = !going && state != GateA3Sand.SPIN && !(ends && since > 78);
      float swell = dark() ? 1.25F : 1;
      if (!runs) {
         p.hide("thread" + mark).hide("spread" + mark);
      } else {
         // on the bare dial, and seen from above, it falls the whole way down
         boolean whole = bare || above;
         float pulse = swell * thin * (1 + .05F * sin(age * .9F));
         p.size("thread" + mark, pulse, whole ? 92 / 70F : 1, pulse).turn("thread" + mark, 0, age * 11, 0);
         if (whole) {
            p.move("spread" + mark, 0, -22.4F, 0);
         }
         p.size("spread" + mark, thin, thin, thin).turn("spread" + mark, 0, age * 5, 0);
      }
      for (int k = 0; k < 3; k++) {
         // grains hang in the air while the glass goes over
         float down = going ? (k * 2.4F + 1) % 7 : (age * .95F + k * 2.4F) % 7;
         if (ends && since > 74 || above) {
            p.hide("grain" + mark + k);
         } else {
            p.move("grain" + mark + k, 0, (going ? 3 * ramp(since, 40, 72) : 0) - down, 0);
         }
      }
   }

   /** Two walls of sand round the camera's own eyes. They follow whoever looks, so nothing has to be sent and nothing is late. */
   private void shroud(FloorProp prop, DeepArt.Pose p, float age, boolean going, float since) {
      if (!going || since < 52 || since > GateA3Sand.LANDS) {
         for (int i = 0; i < 10; i++) {
            p.hide("sh" + i);
         }
         p.hide("shlid").hide("shfloor");
         return;
      }
      Vec3 eye = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
      float x = (float)(eye.x - prop.getX()), y = (float)(eye.y - prop.getY()), z = (float)(eye.z - prop.getZ());
      float up = ramp(since, 52, 63) * 10, left = (1 - ramp(since, 100, 111)) * 10;
      for (int i = 0; i < 10; i++) {
         if (i >= up || i >= left) {
            p.hide("sh" + i);
         } else {
            p.move("sh" + i, x, y, z).turn("sh" + i, 0, age * (7 + i % 3 * 2.4F) * (i % 2 == 0 ? 1 : 1.35F), 0);
         }
      }
      p.move("shlid", x, y, z).move("shfloor", x, y, z).turn("shlid", 0, age * 9, 0).turn("shfloor", 0, age * 9, 0);
      if (up < 9.9F || left < 9.9F) {
         p.hide("shlid");
      }
      if (left < .5F) {
         p.hide("shfloor");
      }
   }

   // ---------------------------------------------------------------- things

   @Override
   void pose(FloorProp prop, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int state, float since) {
      switch (shape) {
         case "hall" -> this.hall(prop, p, partial, age, state, since);
         case "cover" -> {
            if (state == 1) {
               p.move("cover", 0, -1.1F * ramp(since, 0, 44), 0).turn("cover", 0, 50 * ramp(since, 0, 44), 0);
            }
         }
         case "chute" -> {
            for (int k = 0; k < 2; k++) {
               if (state != 1) {
                  p.hide("run" + k);
               } else {
                  float s = (age / 16 + k * .5F) % 1 - .5F;
                  p.move("run" + k, 0, -6.6F * s * .3F, 17 * s * .3F);
               }
            }
         }
         case "fall" -> this.fall(prop, p, age, since);
         case "slip" -> {
            float come = ramp(since, state - 8, state), sink = ramp(since, state + 34, state + 68);
            if (since < state - 8) {
               p.hide("slip");
            }
            p.move("slip", 0, -1.6F * sink, -13 * (1 - come));
         }
         case "noon" -> p.turn("noon", 0, age * .1F, 0);
         case "timer" -> this.timer(p, age, state, since);
         case "anchor" -> {
            // what is left of it; or, round a hunter caught in the Stopped Minute, all of it in two seconds
            float left = state >= 200 ? 1 - since / 36 : 1 - state / 100F;
            left = Math.clamp(left, 0.02F, 1);
            float wide = .35F + .65F * left, heap = .3F + .7F * (1 - left);
            p.size("sandup", wide, left, wide).size("sandlow", .6F + .4F * heap, heap, .6F + .4F * heap).turn("sandrun", 0, age * 20, 0);
            if (left <= .03F) {
               p.hide("sandrun").hide("sandup");
            }
         }
         case "minutehand" -> {
            if (state == 1) {
               p.turn("hand", 76 + 3 * sin(since * 1.7F) * (float)Math.exp(-since * .18F), 0, 0);
            } else {
               p.turn("hand", 0, 0, age * 34);
            }
         }
         case "pillar" -> {
            float t = since - (state - 24);
            if (t < 0) {
               p.hide("pillar");
            } else {
               float s = Math.min(1, t / 24);
               p.move("pillar", 0, 52 * (1 - s * s), 0).turn("pillar", 7 * s, 20 * s, 5 * s);
            }
         }
         case "wedge" -> {
            if (state == 0) {
               p.hide("blaze").move("creep", 0, .02F + .03F * sin(age * .8F), 0);
               if (since > 12 && (int)since % 4 < 2) {
                  p.hide("creep");
               }
            } else {
               p.size("blaze", 1, hold(since, 0, 2, 4, 10), 1).hide("creep");
               if (since > 9) {
                  p.hide("edge").hide("blaze");
               }
            }
         }
         case "mask" -> {
            if (state == 1) {
               // it gets to its feet on a stream of sand
               p.move("mask", 0, 6.2F * ramp(since, 2, 30), 0).turn("mask", 88 * ramp(since, 8, 28), 0, 0);
            }
         }
         default -> {
         }
      }
   }

   private void fall(FloorProp prop, DeepArt.Pose p, float age, float since) {
      FloorProp hall = hall(prop);
      double x = hall == null ? 0 : prop.getX() - hall.getX(), y = hall == null ? 0 : prop.getY() - hall.getY(), z = hall == null ? 0 : prop.getZ() - hall.getZ(), r = Math.hypot(x, z);
      // it comes down the glass, where the glass is over this place
      float high = 90;
      while (high > 14 && GateA3Glass.bulb(y + high) < r + 1) {
         high -= 2;
      }
      float come = Math.clamp(since / 12, .02F, 1), wide = .8F + .2F * sin(age * 1.3F);
      p.size("stream", wide, high * come / 90, wide).move("stream", 0, high - 90, 0).turn("stream", 0, age * 13, 0);
      if (since < 12) {
         p.hide("splash");
      } else {
         float s = .8F + .3F * sin(age * 1.9F);
         p.size("splash", s, s, s).turn("splash", 0, age * 17, 0);
      }
   }

   private FloorProp hall;

   private FloorProp hall(FloorProp by) {
      if (this.hall == null || this.hall.isRemoved() || this.hall.level() != by.level()) {
         this.hall = null;
         for (FloorProp one : by.level().getEntitiesOfClass(FloorProp.class, by.getBoundingBox().inflate(90, 200, 90), q -> q.shape().equals("ga3/hall"))) {
            this.hall = one;
         }
      }
      return this.hall;
   }

   private void timer(DeepArt.Pose p, float age, int state, float since) {
      float up = state == 0 ? 0 : jump(since);
      p.turn("timer", 0, 0, 90 * (1 - up)).move("timer", 0, -1.4F * U * (1 - up), 0);
      float gone = state == 0 ? 0 : Math.clamp((since - 6) / 154, 0, 1);
      p.size("sandup", 1 - .5F * gone, Math.max(.01F, 1 - gone), 1 - .5F * gone).size("sandlow", .5F + .5F * gone, .05F + .95F * gone, .5F + .5F * gone);
      if (state == 0 || gone >= 1) {
         p.hide("sandrun");
      }
      if (gone >= 1) {
         p.hide("sandup");
      }
      for (int i = 0; i < 6; i++) {
         // grains hang still over it, until it is set going
         p.move("hang" + i, 0, state == 0 ? .3F * U * sin(age * .03F + i) : -Math.min(since * since * .02F, 9 + i) * U, 0);
         if (state != 0 && since > 24) {
            p.hide("hang" + i);
         }
      }
   }

   // ---------------------------------------------------------------- creatures

   @Override
   void pose(FloorMob mob, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int act, float t, float walk, float step, float dying) {
      if (act == FloorMob.SLEEP) {
         t = 0;
      }
      switch (shape) {
         case "minute" -> this.minute(mob, p, stack, partial, age, act, t, walk, dying);
         case "drift" -> this.drift(mob, p, stack, age, act, t, walk, step, dying);
         case "gnomon" -> this.gnomon(mob, p, stack, partial, age, act, t, walk, dying);
         case "pendulum" -> this.pendulum(mob, p, stack, partial, age, act, t, walk, dying);
         case "unwinder" -> this.unwinder(mob, p, stack, partial, age, act, t, walk, dying);
         case "meridian" -> this.meridian(mob, p, stack, age, act, t, dying);
         default -> {
         }
      }
   }

   /** Under the sand while it hides; out of it as it wakes. */
   private static void rise(FloorMob mob, PoseStack stack, float high, int act, float t, float ticks) {
      if (mob.flag(GateA3Creature.UNDER)) {
         stack.translate(0, -high * (act == FloorMob.REEL ? ramp(t, 0, 11) : 1), 0);
      } else if (act == FloorMob.WAKE && mob.group() == 0 && t < ticks) {
         stack.translate(0, -high * (1 - ramp(t, 0, ticks)), 0);
      }
   }

   private void minute(FloorMob mob, DeepArt.Pose p, PoseStack stack, float partial, float age, int act, float t, float walk, float dying) {
      rise(mob, stack, 2, act, t, 14);
      float b = this.since(mob.level(), partial), s = stride(b) * Math.min(1, walk * 4);
      int foot = (this.ticks(mob.level()) & 1) == 0 ? 1 : -1;
      if (mob.flag(1)) {
         // wound up: it is never quite still
         s = Math.max(s, stride(b >= 10 ? b - 10 : b) * Math.min(1, walk * 4));
         p.turn("head", 0, age * 24, 0);
      }
      p.move("body", 0, 3 * U * s, 0).turn("body", 0, 24 * s * foot, 0).turn("legL", 26 * s * foot, 0, 0).turn("legR", -26 * s * foot, 0, 0);
      p.turn("head", 0, 5 * sin(age * .07F + mob.getId()), 0);
      boolean glint = false;
      switch (act) {
         case Minute.PRICK -> {
            float up = hold(t, 0, 9, 16, 22), stab = hold(t, 12, 14, 16, 21);
            p.turn("legR", -64 * up - 30 * stab, 0, -20 * up).turn("legL", 14 * stab, 0, 16 * up).turn("body", 16 * stab - 10 * up * (1 - stab), 0, 0).move("body", 0, -2 * U * stab, 9 * U * stab);
            glint = t < 15;
            float g = 1 + 1.6F * up * (.6F + .4F * sin(age * 1.6F));
            p.size("glint", g, g, g);
         }
         case Minute.DESCRIBE -> {
            float wide = hold(t, 0, 13, 22, 29);
            p.turn("legR", 0, 0, 58 * wide).turn("body", 0, 360 * ramp(t, 15, 23), -13 * wide).move("body", 0, -2 * U * wide, 0);
            glint = t < 22;
         }
         case Minute.TOPPLED -> {
            float down = ramp(t, 0, 5) * (1 - ramp(t, 32, 40));
            p.turn("body", -84 * down, 0, 9 * down).move("body", 0, -19 * U * down, 0).turn("legL", 12 * down * sin(age * .7F), 0, -14 * down).turn("legR", -12 * down * sin(age * .6F), 0, 14 * down);
         }
         case FloorMob.REEL -> p.turn("body", -18 * hold(t, 0, 3, 8, 15), 0, 0);
         default -> {
         }
      }
      if (!glint) {
         p.hide("glint");
      }
      if (dying > 0) {
         // the hinge gives
         float f = ramp(dying, 0, .7F), roll = ramp(dying, .1F, 1);
         p.turn("legL", 0, 0, -66 * f).turn("legR", 0, 0, 66 * f).move("body", 0, -19 * U * f, 0).move("head", 17 * U * roll, -5 * U * f, 6 * U * roll).turn("head", 80 * ramp(dying, .6F, 1), 0, -300 * roll);
      }
   }

   private void drift(FloorMob mob, DeepArt.Pose p, PoseStack stack, float age, int act, float t, float walk, float step, float dying) {
      boolean under = mob.flag(GateA3Creature.UNDER);
      float down = under && act != Drift.RISE ? 1 : 0, fill = 1;
      if (under && act == FloorMob.REEL) {
         down = ramp(t, 0, 11);
      } else if (act == FloorMob.WAKE) {
         down = 1 - ramp(t, 2, 16);
      } else if (act == Drift.DIVE) {
         down = ramp(t, 0, 10);
      } else if (act == Drift.RISE) {
         down = 1 - ramp(t, 17, 20);
      } else if (act == Drift.FILL) {
         fill = .5F + .5F * ramp(t, 0, 16);
      }
      // it is thinner the less is left of it
      float health = mob.getHealth() / Math.max(1, mob.getMaxHealth()), full = (.62F + .38F * health) * fill;
      p.size("body", full, 1, full).size("sand", full, 1, full);
      float sway = sin(age * .09F + mob.getId());
      p.turn("body", 6 * walk + 2 * sway, 0, 2.5F * sin(age * .07F)).turn("hood", 4 * sin(age * .08F + 1), 9 * sin(age * .05F), 0).turn("sand", 0, age * 6, 0);
      for (int k = 0; k < 9; k++) {
         double a = Math.PI * 2 * (k + .3) / 9;
         float wave = 9 * sin(age * .16F + k * 1.4F) + 13 * walk;
         p.turn("hem" + k, (float)(wave * -Math.sin(a)), 0, (float)(wave * Math.cos(a)));
      }
      float raise = 0, spread = 8 + 5 * sway, left = 0;
      switch (act) {
         case Drift.WRAP -> {
            float open = hold(t, 0, 13, 15, 18), shut = hold(t, 15, 18, 44, 52);
            spread += 66 * open;
            raise = -18 * open - 78 * shut;
            left = raise;
            p.turn("body", -8 * open + 12 * shut, 0, 0).move("body", 0, 0, 10 * U * shut);
         }
         case Drift.SLEEVE -> {
            float back = hold(t, 0, 9, 11, 14), cut = hold(t, 11, 14, 16, 22);
            raise = -20 * back - 84 * cut;
            spread += 30 * back;
            p.turn("body", 0, -34 * back + 46 * cut, 0);
         }
         case Drift.FLAT -> {
            float f = ramp(t, 0, 5) * (1 - ramp(t, 22, 30));
            p.turn("body", -80 * f, 0, 0).move("body", 0, -15 * U * f, -4 * U * f);
            if (f > .4F) {
               p.hide("sand");
            }
         }
         case FloorMob.REEL -> p.turn("body", -16 * hold(t, 0, 3, 8, 15), 0, 0);
         default -> {
         }
      }
      p.turn("armR", raise, 0, spread).turn("armL", left, 0, -spread);
      if (dying > 0) {
         // the sand runs out all at once, and the sail settles over the heap
         float f = ramp(dying, 0, .75F);
         p.size("body", 1 + .5F * f, 1 - .78F * f, 1 + .5F * f).move("body", 0, -14 * U * f, 0).size("heap", 1 + f, 1 + 1.6F * f, 1 + f).hide("armLrun").hide("armRrun");
         if (dying > .3F) {
            p.hide("sand");
         }
      } else if (down > 0) {
         p.move("body", 0, -46 * U * down, 0);
         if (down > .5F) {
            p.hide("sand");
         }
         float tremble = act == Drift.RISE ? 1 + .16F * sin(age * 2.6F) + t * .02F : 1 + .1F * sin(age * .9F);
         p.size("heap", tremble, .9F + .9F * down, tremble);
      }
      if (down > .9F) {
         p.hide("body");
      }
      if (act == FloorMob.SLEEP && under) {
         p.hide("heap");
      }
   }

   private void gnomon(FloorMob mob, DeepArt.Pose p, PoseStack stack, float partial, float age, int act, float t, float walk, float dying) {
      rise(mob, stack, 3.6F, act, t, 16);
      float b = this.since(mob.level(), partial), hop = stride(b) * Math.min(1, walk * 5);
      if (act == FloorMob.REST) {
         p.move("foot", 0, 7 * U * hop, 0).turn("foot", 9 * hop, 0, 0).turn("stem", -6 * hop, 0, 3 * sin(b * 1.1F) * (float)Math.exp(-b * .3F));
      }
      boolean dim = dark();
      int shown = 0;
      float fallen = dying > 0 ? 1 - ramp(dying, .55F, 1) : 1;
      if (act == Gnomon.POINT && dying == 0) {
         shown = 1;
         float l = Math.max(1, mob.form() - 1) / 18F * ramp(t, 0, 8);
         p.size("shade0", 1, 1, Math.max(.03F, l));
         p.turn("plate", 0, t < 20 ? 12 * sin(t * .5F) : 0, 0);
         float g = 1 + ramp(t, 20, 34);
         p.size("lamp", g, g, g).size("shade0blaze", 1, hold(t, 33, 35, 37, 45), 1);
      } else if (act == Gnomon.THREE && dying == 0) {
         shown = 3;
         float apart = 25 * ramp(t, 0, 12), high = hold(t, 23, 25, 27, 35);
         p.size("shade0", 1, 1, .667F).turn("shade1", 0, apart, 0).turn("shade2", 0, -apart, 0);
         for (int k = 0; k < 3; k++) {
            p.size("shade" + k + "blaze", 1, high, 1);
         }
      } else if (dying > 0) {
         // the shadow stays a little longer than the thing itself
         shown = 1;
         p.size("shade0", fallen, 1, Math.max(.02F, .3F * fallen));
      }
      for (int k = 0; k < 3; k++) {
         if (k >= shown) {
            p.hide("shade" + k);
         }
         if (!dim) {
            p.hide("shade" + k + "rim");
         }
         boolean lit = dying == 0 && (act == Gnomon.POINT && t >= 33 && t < 45 || act == Gnomon.THREE && t >= 23 && t < 35);
         if (!lit) {
            p.hide("shade" + k + "blaze");
         }
      }
      switch (act) {
         case Gnomon.FIN -> {
            float back = hold(t, 0, 10, 11, 14), over = hold(t, 11, 14, 16, 26);
            p.turn("foot", -14 * back + 38 * over, 0, 0).turn("stem", -10 * back + 34 * over, 0, 0);
         }
         case Gnomon.LIES -> {
            float f = 1 - ramp(t, 38, 50);
            p.turn("foot", 98 * f, 0, 0).move("foot", 0, 13 * U * f, 0).turn("plate", 0, 5 * f * sin(age * .8F), 0);
         }
         case FloorMob.REEL -> p.turn("stem", -14 * hold(t, 0, 3, 8, 15), 0, 0);
         default -> {
         }
      }
      if (dying > 0) {
         p.turn("fin", 86 * ramp(dying, 0, .3F), 0, 0).turn("stem", 0, 0, 24 * ramp(dying, .2F, .6F)).move("stem", 0, -26 * U * ramp(dying, .4F, .9F), 0);
         if (dying > .85F) {
            p.hide("foot");
         }
      }
   }

   private void pendulum(FloorMob mob, DeepArt.Pose p, PoseStack stack, float partial, float age, int act, float t, float walk, float dying) {
      rise(mob, stack, 7, act, t, 34);
      Level level = mob.level();
      float b = this.since(level, partial);
      long n = this.ticks(level);
      int way = (n & 1) == 0 ? 1 : -1;
      // from one end to the other, one way each tick
      float swing = 34 * way * (float)Math.cos(b / 20 * Math.PI), aside = 0;
      float own = 1;
      boolean hot = false;
      switch (act) {
         case OldPendulum.SWING -> {
            own = 0;
            swing = 72 * ramp(t, 0, 12) * (1 - ramp(t, 26, 30)) - 78 * hold(t, 26, 31, 32, 44) + 2 * sin(age * 1.8F) * hold(t, 10, 14, 24, 27);
            hot = t < 34;
         }
         case OldPendulum.TWICE -> {
            own = 0;
            swing = 60 * hold(t, 0, 10, 19, 24) - 74 * hold(t, 20, 25, 26, 34) + 60 * hold(t, 28, 36, 39, 43) - 74 * hold(t, 40, 45, 46, 56);
            aside = t < 32 ? 20 : -20;
            hot = t < 48;
         }
         case OldPendulum.STILL -> {
            own = 0;
            swing = -10 + 3 * sin(age * 2.2F) * (1 - t / 80);
            p.turn("body", 0, 0, 2.4F * sin(age * 2.7F)).move("body", .4F * U * sin(age * 3), 0, 0);
         }
         case FloorMob.SLEEP -> swing = 0;
         case FloorMob.WAKE -> swing *= ramp(t, 14, 40);
         default -> {
         }
      }
      if (dying > 0) {
         // less, and less, and it hangs straight down; only then the legs fold
         swing = 34 * (float)Math.cos((n * 20 + b) / 20 * Math.PI) * (1 - ramp(dying, 0, .75F));
         float fold = ramp(dying, .74F, 1);
         p.move("body", 0, -40 * U * fold, 0).move("rod", 0, 40 * U * fold, 0);
         for (int k = 0; k < 4; k++) {
            int sx = k % 2 == 0 ? -1 : 1, sz = k < 2 ? 1 : -1;
            p.turn(LEGS[k], -34 * sz * fold, 0, 40 * sx * fold).turn(LEGS[k] + "low", 0, 0, -30 * sx * fold);
         }
      }
      p.turn("rod", swing, aside, 0);
      if (own > 0 && dying == 0) {
         p.turn("body", swing * -.05F, 0, 0);
      }
      if (!hot) {
         p.hide("hot");
      }
      if (dying == 0) {
         float s = stride(b) * Math.min(1, walk * 4), wide = 0;
         if (act == OldPendulum.WALK) {
            wide = hold(t, 0, 14, 98, 108);
            float into = (t - 20) % 20;
            s = t > 20 && t < 102 && into > 10 ? sin((into - 10) / 10 * Mth.PI) : 0;
            way = (int)Math.max(0, (t - 20) / 20) % 2 == 0 ? 1 : -1;
         } else if (act != FloorMob.REST) {
            s = 0;
         }
         for (int k = 0; k < 4; k++) {
            int sx = k % 2 == 0 ? -1 : 1, sz = k < 2 ? 1 : -1;
            float lift = sx * sz * way > 0 ? s : 0;
            p.turn(LEGS[k], -28 * lift - 5 * sz * wide, 0, 5 * sx * wide).turn(LEGS[k] + "low", 34 * lift, 0, 0);
         }
         p.move("body", 0, (2 * s - 4 * wide) * U, 0);
      }
      if (act == FloorMob.REEL) {
         p.turn("body", -7 * hold(t, 0, 3, 8, 15), 0, 0);
      }
   }

   private void unwinder(FloorMob mob, DeepArt.Pose p, PoseStack stack, float partial, float age, int act, float t, float walk, float dying) {
      rise(mob, stack, 5, act, t, 26);
      Level level = mob.level();
      float b = this.since(level, partial), press = .06F * sin(age * .08F), lean = 0, twist = 0;
      float key = -24 * (this.ticks(level) + jump(b));
      for (int k = 0; k < 11; k++) {
         double a = Math.PI * 2 * k / 11;
         float wave = 3 * sin(age * .1F + k) + 9 * walk * sin(age * .35F + k * .7F);
         p.turn("fold" + k, (float)(wave * -Math.sin(a)), 0, (float)(wave * Math.cos(a)));
      }
      float arm = 6 * sin(age * .06F), fore = 0;
      switch (act) {
         case Unwinder.WIND -> {
            float up = ramp(t, 0, 8);
            arm = -52 * up;
            fore = -20 * up;
            key = -24 * this.ticks(level) + t * 26;
            p.size("threadgold", 1, 1, 1 + .3F * sin(age * .9F));
         }
         case Unwinder.AGAIN -> {
            arm = -30 * ramp(t, 0, 10);
            fore = 30;
            lean = 3 * ramp(t, 0, 12);
            key = t * 17;
         }
         case Unwinder.LETGO -> press = .78F * ramp(t, 0, 17) * (1 - ramp(t, 20, 22)) - .3F * hold(t, 20, 22, 23, 27);
         case Unwinder.WOBBLE -> {
            float w = 1 - t / 40;
            press = -.22F * w * sin(age * 1.1F);
            lean = 7 * w * sin(age * .5F);
         }
         case Unwinder.SPRUNG -> {
            float f = ramp(t, 0, 6) * (1 - ramp(t, 50, 60));
            lean = 11 * f;
            press = -.35F * f + .06F * sin(age * 2);
         }
         case Unwinder.WHIP -> {
            float back = hold(t, 0, 9, 11, 14), cut = hold(t, 11, 14, 16, 24);
            twist = -9 * back + 14 * cut;
            p.turn("whip", -30 * back - 50 * cut, -80 * back + 130 * cut, -40 * cut).size("whip", 1 + 1.1F * cut, 1, 1 + 1.1F * cut);
         }
         case FloorMob.REEL -> lean = -4 * hold(t, 0, 3, 8, 15);
         default -> {
         }
      }
      if (dying > 0) {
         // the spring runs down, whirring, and the skirt sits
         press = .8F * ramp(dying, .1F, .8F);
         twist = 60 * dying;
         key = -900 * dying;
         p.move("skirt", 0, -17 * U * ramp(dying, .5F, 1), 0).size("skirt", 1 + .3F * ramp(dying, .5F, 1), 1 - .3F * ramp(dying, .5F, 1), 1 + .3F * ramp(dying, .5F, 1));
      }
      for (int k = 0; k < 6; k++) {
         p.move("coil" + k, 0, k == 0 ? 0 : -4 * U * press, 0).turn("coil" + k, lean, twist, 0);
      }
      p.move("chest", 0, -4 * U * press, 0).turn("head", -lean * 4, -twist * 4 + 8 * sin(age * .05F), 0).turn("arm", arm, 0, 0).turn("fore", fore, 0, 0).turn("key", 0, 0, key);
      if (act != Unwinder.WIND || t < 6 || dying > 0) {
         p.hide("threadgold");
      }
      if (mob.flag(2)) {
         p.hide("key");
      }
   }

   // ---------------------------------------------------------------- Meridian

   private void meridian(FloorMob mob, DeepArt.Pose p, PoseStack stack, float age, int act, float t, float dying) {
      float high = 7.2F, sunk = 0;
      switch (act) {
         case FloorMob.SLEEP -> sunk = 1;
         case FloorMob.WAKE -> sunk = 1 - ramp(t, 4, 40);
         case GateA3Meridian.SANDSTEP -> sunk = ramp(t, 0, 18);
         case GateA3Meridian.SHAPE -> sunk = 1 - ramp(t, 0, 9);
         case GateA3Meridian.AWAY -> sunk = ramp(t, 0, 20);
         case GateLord.TURN -> {
            // he comes up out of the Bowl; back below he comes down out of the thread
            float away = 1 - ramp(t, GateA3Sand.LANDS, GateA3Sand.LANDS + 34);
            if (t >= GateA3Sand.CROSSES) {
               sunk = mob.form() >= 3 ? -2.4F * away : away;
            }
         }
         default -> {
         }
      }
      if (mob.flag(GateA3Meridian.UNDER) && act != GateA3Meridian.SHAPE) {
         sunk = 1;
      }
      stack.translate(0, -high * sunk, 0);
      // the sand under him never stops, and his heart runs up
      for (int g = 0; g < 3; g++) {
         p.turn("stream" + g, 0, age * (2.4F + g) + g * 40, 0).size("stream" + g, 1 + .06F * sin(age * .5F + g * 2), 1, 1 + .06F * sin(age * .5F + g * 2));
      }
      p.turn("heap", 0, age * 2, 0);
      float down = dying > 0 ? -1 : 1;
      p.move("heartrun", 0, (age * .16F * down % 2.2F) * U, 0);
      float left = Math.clamp(mob.getHealth() / Math.max(1, mob.getMaxHealth()), 0.05F, 1);
      p.size("heartup", .5F + .5F * left, 1, .5F + .5F * left).size("heartlow", 1 - .5F * left, 1, 1 - .5F * left);
      p.move("body", 0, 1.1F * U * sin(age * .05F), 0);
      // his cloth hangs still while everything else ticks
      for (int i = 0; i < 5; i++) {
         float wave = 1.4F * sin(age * .04F + i);
         p.turn("clothM" + i, wave, 0, 0).turn("clothH" + i, wave * .9F, 0, 0);
      }
      p.turn("dial", 0, 0, 0).turn("head", 3 * sin(age * .03F), 7 * sin(age * .021F), 0);
      int lit = -1;
      switch (act) {
         case GateA3Meridian.QUARTER -> {
            float back = hold(t, 0, 10, 11, 14), cut = hold(t, 11, 14, 17, 25), back2 = hold(t, 18, 29, 31, 34), cut2 = hold(t, 31, 34, 36, 40);
            p.turn("body", 5 * (cut + cut2), 62 * back - 56 * cut - 40 * back2 + 58 * cut2, 0);
            p.turn("armM", -26 * back - 34 * cut, 40 * back - 30 * cut, 0).turn("bladeM", 64 * back + 74 * cut, 0, 0);
            p.turn("armH", -30 * back2 - 40 * cut2, -30 * back2 + 30 * cut2, 0).turn("bladeH", -44 * Math.max(back2, cut2), 0, 0);
         }
         case GateA3Meridian.STRIKE -> {
            float up = hold(t, 0, 16, 20, 24), slam = ramp(t, 20, 24);
            p.turn("armH", -140 * up - 34 * slam, 0, 10 * up).turn("bladeH", -30 * up + 14 * slam, 0, 0).turn("body", -12 * up + 26 * slam, 0, 0);
         }
         case GateA3Meridian.THROW -> {
            float back = hold(t, 0, 10, 12, 16), go = hold(t, 12, 15, 24, 34), wait = hold(t, 36, 44, 58, 66);
            p.turn("body", -6 * back + 10 * go, 38 * back - 30 * go, 0).turn("armM", -120 * back - 82 * go - 70 * wait, 0, 0).turn("bladeM", 60 * back + 60 * go, 0, 0);
         }
         case GateA3Meridian.CROWN -> {
            // the dial leaves his back and lies down round him
            float lie = ramp(t, 4, 24);
            float ends = GateA3Art.red() ? 146 : 86;
            lie *= 1 - ramp(t, ends, ends + 8);
            float wide = 1 + 2.7F * lie;
            p.move("dial", 0, -74 * U * lie, 9 * U * lie).turn("dial", 90 * lie, 0, 0).size("dial", wide, wide, 1);
            if (t >= 16) {
               int k = (int)((t - 21) / 5);
               lit = k < 0 ? 0 : k < 12 ? k : GateA3Art.red() && k < 24 ? 23 - k : -1;
            }
            p.turn("armM", -30 * lie, 0, 34 * lie).turn("armH", -30 * lie, 0, -34 * lie).turn("head", -14 * lie, 0, 0);
         }
         case GateA3Meridian.DRAW -> {
            float to = hold(t, 0, 22, 82, 92), shake = to * sin(age * 1.4F);
            p.turn("armM", -58 * to + shake, -14 * to, 0).turn("armH", -58 * to - shake, 14 * to, 0).turn("bladeM", 78 * to, 0, 0).turn("bladeH", -16 * to, 0, 0).turn("body", 16 * to, 0, 0);
         }
         case GateA3Meridian.STOPPED -> {
            float back = hold(t, 0, 16, 18, 22), go = hold(t, 18, 22, 58, 64), toss = hold(t, 56, 59, 60, 66);
            boolean holds = mob.flag(GateA3Meridian.HOLDING);
            float keep = holds || t < 30 ? go : hold(t, 18, 22, 26, 34);
            p.turn("body", 0, -40 * back + 16 * keep + 40 * toss, 0).turn("armH", 40 * back - 66 * keep - 30 * toss, 0, 0).turn("bladeH", -30 * keep, 0, 0);
         }
         case GateA3Meridian.LAST_HOUR -> {
            float up = ramp(t, 0, 30), s = (t - GateA3Meridian.TOLL) % GateA3Meridian.STROKE;
            float nod = t > GateA3Meridian.TOLL && t < 164 ? (float)Math.exp(-s * .5) : 0;
            p.turn("armM", -26 * up, 0, 22 * up).turn("armH", -168 * up, 0, -14 * up).turn("bladeH", 26 * up, 0, 0).turn("bladeM", 14 * up, 0, 0).turn("body", 8 * nod, 0, 0)
               .move("body", 0, (7 * up - 3 * nod) * U, 0).turn("head", -22 * up + 12 * nod, 0, 0);
            p.turn("dial", 0, 0, t > GateA3Meridian.TOLL ? -30 * (int)((t - GateA3Meridian.TOLL) / GateA3Meridian.STROKE) - 30 * jump(s) + 30 : 0);
            lit = t < 20 ? -1 : 0;
         }
         case GateA3Meridian.OPEN -> {
            float f = ramp(t, 0, 5);
            p.turn("body", 20 * f, 0, 5 * sin(age * .2F)).turn("armM", 26 * f, 0, 14 * f).turn("armH", 20 * f, 0, -12 * f).turn("head", 22 * f, 0, 0).turn("bladeM", 96 * f, 0, 0);
         }
         case GateA3Meridian.STUCK -> {
            float pull = sin(age * .55F);
            p.turn("body", 26 + 3 * pull, 0, 0).turn("armH", -34 - 5 * pull, 0, 0).turn("bladeH", 14, 0, 0).turn("armM", 24, 0, 20).turn("head", 12, 0, 0);
         }
         case GateA3Meridian.FETCH -> {
            float f = hold(t, 0, 8, 38, 45);
            p.turn("body", 0, 150 * f, 0).turn("armM", -84 * f, 0, 0).turn("head", 8 * f, 0, 0);
         }
         case GateA3Meridian.KNEEL -> {
            float f = hold(t, 0, 8, 70, 80);
            p.move("body", 0, -15 * U * f, 0).turn("body", 30 * f, 0, 0).turn("armM", -20 * f, 0, 12 * f).turn("armH", -34 * f, 0, -8 * f).turn("bladeM", 130 * f, 0, 0).turn("bladeH", 26 * f, 0, 0)
               .turn("head", 24 * f, 0, 0);
            for (int g = 0; g < 3; g++) {
               p.size("stream" + g, 1 + .2F * f, 1 - .36F * f, 1 + .2F * f);
            }
         }
         case GateLord.TURN -> this.key(p, Math.min(t, 74), age);
         case GateA3Meridian.THIRD -> this.key(p, 10 + t, age);
         case FloorMob.REEL -> p.turn("body", -9 * hold(t, 0, 3, 8, 15), 0, 0);
         default -> {
         }
      }
      for (int i = 0; i < 12; i++) {
         if (i != lit) {
            p.hide("ray" + i);
         }
      }
      boolean hot = dying == 0 && (act == GateA3Meridian.QUARTER && t < 15 || act == GateA3Meridian.THROW && t < 18), hotH = dying == 0 && (act == GateA3Meridian.QUARTER && t > 18 && t < 35
         || act == GateA3Meridian.STRIKE && t < 25 || act == GateA3Meridian.STOPPED && t < 23);
      if (!hot) {
         p.hide("edgeM");
      }
      if (!hotH) {
         p.hide("edgeH");
      }
      if (mob.flag(GateA3Meridian.THROWN)) {
         p.hide("bladeM");
      }
      if (dying > 0) {
         // half raised, as if to turn it once more; then he lets go
         float want = hold(dying, 0, .16F, .4F, .56F), f = ramp(dying, .5F, 1);
         p.turn("armM", -70 * want, 0, 0).turn("armH", -70 * want, 0, 0).turn("head", -20 * want + 30 * f, 0, 0).move("body", 0, -60 * U * f, 0).size("body", 1 - .5F * f, 1 - .4F * f, 1 - .5F * f)
            .size("heap", 1 + f, 1 + 1.4F * f, 1 + f);
         if (dying > .6F) {
            p.hide("bladeM").hide("bladeH");
         }
         if (dying > .88F) {
            p.hide("body");
         }
         for (int g = 0; g < 3; g++) {
            p.size("stream" + g, 1 + f, Math.max(.05F, 1 - f), 1 + f);
         }
      }
   }

   /** He takes hold of the air as of a key, minute hand to twelve, hour hand to six, and turns his wrists over. */
   private void key(DeepArt.Pose p, float t, float age) {
      float up = ramp(t, 8, 34), over = ramp(t, 36, 64);
      p.turn("armM", -58 * up, 0, 0).turn("armH", -40 * up, 0, 0).turn("bladeM", 0, 0, 180 * over).turn("bladeH", 0, 0, 180 * over).turn("body", -6 * up, 0, sin(age * 1.6F) * hold(t, 30, 38, 60, 70))
         .turn("dial", 0, 0, 180 * over).turn("head", -16 * up, 0, 0);
   }

   // ---------------------------------------------------------------- the air

   private static final int[] DAY = {0xB8955F, 0xC9A873, 0xFFE6B8, 0x8FB8CC, 0x5A94C8}, COPPER = {0x5A2418, 0x8A3A20, 0xFF9A50, 0x9A4A38, 0x4A2430}, GOLD = {0x6A4A40, 0x9A6440, 0xFFB45A, 0xC88878, 0x5A70A8},
      NIGHT = {0x241E38, 0x3E3050, 0xC87466, 0x4C4078, 0x161C40};

   private static boolean ending() {
      return mood() == GateA3Sand.ENDS || mood() == GateA3Sand.ENDS_LOW;
   }

   /** How far the evening has come: gold first, then blue. */
   private static float dusk() {
      return ending() ? ramp(moodSince(), 156, 196) : 0;
   }

   private static float night() {
      return ending() ? ramp(moodSince(), 186, 250) : 0;
   }

   @Override
   void sky(GateSky sky) {
      float dusk = dusk(), night = night();
      int[] base = red() ? COPPER : DAY, now = new int[5];
      for (int i = 0; i < 5; i++) {
         now[i] = GateSky.mix(GateSky.mix(base[i], GOLD[i], dusk), NIGHT[i], night);
      }
      sky.roll(rolled(mood(), moodSince()));
      sky.dome(now);
      if (night > .3F) {
         sky.stars(420, (int)(210 * ramp(night, .3F, 1)) << 24 | 0xFFF4E0, .5);
      }
      // the sun that has not moved; when it does, it goes down behind the pyramids in three seconds
      float gone = ending() ? ramp(moodSince(), 158, 224) : 0;
      double high = 38 - 52 * gone, yaw = 147 + 16 * gone;
      if (high > -9) {
         int light = red() ? 0xA0FF8040 : GateSky.mix(0xB0FFF0C8, 0xC0FF9A50, dusk), disc = red() ? 0xFFFFC890 : GateSky.mix(0xFFFFFAE6, 0xFFFFC070, dusk);
         sky.disc(yaw, high, 4, disc, 16, light);
         sky.disc(yaw, high, 2.6, GateSky.mix(0xFFFFFFFF, 0xFFFFE0A0, dusk), 0, 0);
      }
      int cloud = GateSky.mix(red() ? 0x70C06A48 : 0x60FFF6E4, 0x60B06A80, dusk);
      sky.bank(9, 12.5, 3, cloud, .03, 5);
      sky.bank(17, 19, 2.4, (cloud >>> 25) << 24 | cloud & 0xFFFFFF, -.02, 11);
   }

   @Override
   int fog() {
      int day = red() ? 0xA85A3C : 0xCCA875;
      return GateSky.mix(GateSky.mix(day, 0xD08A5C, dusk()), 0x3A3654, night());
   }

   @Override
   float fogNear() {
      return 140;
   }

   @Override
   float fogFar() {
      return 420;
   }

   @Override
   void light(float lit, float sky, Vector3f colours) {
      float dusk = dusk(), night = night(), k = dark() ? .55F : 1;
      float r = .86F + .24F * lit, g = .78F + .22F * lit, b = .66F + .18F * lit;
      if (red()) {
         g *= .84F;
         b *= .78F;
      }
      r = Mth.lerp(night, Mth.lerp(dusk, r, r * 1.02F), .56F + .3F * lit);
      g = Mth.lerp(night, Mth.lerp(dusk, g, g * .84F), .5F + .24F * lit);
      b = Mth.lerp(night, Mth.lerp(dusk, b, b * .78F), .66F + .14F * lit);
      colours.set(r * k, g * k, b * k);
   }
}
