package com.sololeveling.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.sololeveling.FloorMob;
import com.sololeveling.FloorProp;
import com.sololeveling.GateD7Bell;
import com.sololeveling.GateD7King;
import com.sololeveling.GateD7Razor;
import com.sololeveling.GateD7Tide;
import com.sololeveling.GateLord;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.joml.Vector3f;

/** How The Low-Tide Court moves and is lit (docs/gates/d7-low-tide-court.md): the King and his shell, his court, the wave, the ships far out, a clear morning. {@link GateD7Glow} draws the water. */
final class GateD7Art extends FloorArt {
   private static final int AIR = 0xFFF0F3EE, STORM = 0xFFB9B6BC;
   /** How far the shine has come in each mood. */
   private static final float[] TIDE = {0.10F, 0.26F, 0.42F, 0.66F, 0.76F, 1.0F};
   private static final int SHIPS = 5, GULLS = 9, WAVES = 26, LINKS = 28;
   private final GateD7Glow glow = new GateD7Glow();
   private double kingX = 1.0E6, kingZ = 1.0E6, middleX, middleZ;

   GateD7Art() {
      NeoForge.EVENT_BUS.addListener(RenderLevelStageEvent.class, event -> {
         if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_ENTITIES) {
            this.glow.draw(event.getCamera().getPosition());
         }
      });
   }

   /** Tips a bone over, away from the middle, towards the place {@code c, s} on a round. */
   private static void tip(DeepArt.Pose p, String bone, double c, double s, double degrees) {
      double a = Math.toRadians(degrees), cos = Math.cos(a), sin = Math.sin(a), k = 1.0 - cos, x = s, z = -c;
      // turned about an axis that lies flat; bones are turned about y, then x, then z
      double r02 = x * z * k, r12 = -x * sin, r22 = cos + z * z * k, r10 = z * sin, r11 = cos;
      p.turn(bone, (float)Math.toDegrees(Math.asin(Math.clamp(-r12, -1.0, 1.0))), (float)Math.toDegrees(Math.atan2(r02, r22)), (float)Math.toDegrees(Math.atan2(r10, r11)));
   }

   // ---------------------------------------------------------------- creatures

   @Override
   void pose(FloorMob mob, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int act, float t, float walk, float step, float dying) {
      double x = Mth.lerp(partial, mob.xo, mob.getX()), y = Mth.lerp(partial, mob.yo, mob.getY()), z = Mth.lerp(partial, mob.zo, mob.getZ());
      float yaw = Mth.rotLerp(partial, mob.yBodyRotO, mob.yBodyRot);
      boolean told = dying == 0.0F && !DeepBake.shadowPass();
      switch (shape) {
         case "bell" -> {
            boolean herald = mob instanceof GateD7Bell one && one.herald();
            if (told && act == GateD7Bell.CLAW && t < GateD7Bell.SNAP) {
               this.glow.sector(x, y, z, -yaw, 50, 3.0 + mob.getBbWidth() * 0.35, t / GateD7Bell.SNAP);
            } else if (told && act == GateD7Bell.TOLL && t < GateD7Bell.RINGS) {
               this.glow.circle(x, y, z, herald ? GateD7Bell.NEAR * 1.15 : GateD7Bell.NEAR, t / GateD7Bell.RINGS);
            } else if (told && herald && act == GateD7Bell.TOLL && t < GateD7Bell.AGAIN) {
               this.glow.circle(x, y, z, GateD7Bell.WIDE, (t - GateD7Bell.RINGS) / (GateD7Bell.AGAIN - GateD7Bell.RINGS));
            }
            this.bell(mob, p, age, act, t, walk, step, dying, herald);
         }
         case "razor" -> {
            if (told && act == GateD7Razor.UP && t < GateD7Razor.SPRINGS) {
               this.glow.circle(x, y, z, GateD7Razor.RING, t / GateD7Razor.SPRINGS);
            } else if (told && act == GateD7Razor.SPURT && t >= 10 && t < GateD7Razor.SPOUTS) {
               this.glow.lane(x, y, z, yaw, 0.4, GateD7Razor.LONG, GateD7Razor.HALF, (t - 10) / (GateD7Razor.SPOUTS - 10));
            }
            this.razor(mob, p, age, act, t, dying);
         }
         default -> {
            this.kingX = x - this.middleX;
            this.kingZ = z - this.middleZ;
            if (told) {
               this.warns(mob, x, y, z, yaw, act, t);
            }
            this.king(p, age, act, t, walk, step, dying);
         }
      }
   }

   private void warns(FloorMob mob, double x, double y, double z, float yaw, int act, float t) {
      switch (act) {
         case GateD7King.SCEPTRE -> {
            if (t < GateD7King.SWINGS) {
               this.glow.sector(x, y, z, -yaw, 80, GateD7King.REACH, t / GateD7King.SWINGS);
            }
         }
         case GateD7King.FEAST -> {
            float last = GateD7King.RAKES + 2 * GateD7King.EACH;
            if (t < last) {
               this.glow.sector(x, y, z, -yaw, 38, GateD7King.CONE, t < GateD7King.RAKES ? t / GateD7King.RAKES : (t - GateD7King.RAKES) % GateD7King.EACH / GateD7King.EACH);
            } else if (t < GateD7King.SNAPS) {
               this.glow.sector(x, y, z, -yaw, 60, GateD7King.CLAPS, (t - last) / (GateD7King.SNAPS - last));
            }
         }
         case GateD7King.WAVE -> {
            // where the water will be quiet
            if (shown == null && roll() == null) {
               return;
            }
            int arrangement = roll() == null ? 0 : roll().arrangement();
            float seen = ramp(t, 4, 24) * (1 - ramp(t, 120, 132));
            for (double[] s : GateD7Tide.seats(arrangement)) {
               this.quiet(s[1], s[2], 2.3, seen);
            }
            for (double[] r : GateD7Tide.rocks(arrangement)) {
               this.quiet(r[0], r[1], r[2], seen);
            }
            this.quiet(this.kingX, this.kingZ, 1.7, seen);
            this.glow.quiet(-2, -29, 9, 4, false, seen);
         }
         default -> {
         }
      }
   }

   private void quiet(double x, double z, double half, float seen) {
      this.glow.quiet(x, z, half, half + GateD7Tide.LEE, false, seen);
      if (phase() > 1) {
         this.glow.quiet(x, z, half, half + GateD7Tide.LEE, true, seen);
      }
   }

   private void bell(FloorMob mob, DeepArt.Pose p, float age, int act, float t, float walk, float step, float dying, boolean herald) {
      float id = mob.getId() * 1.7F, breath = sin(age * 0.09F + id);
      // the bell: over all of it, or tipped back on its shoulders
      float shut = act == FloorMob.WAKE ? 1 - ramp(t, 8, 20) : (float)GateD7Bell.shut(act, t);
      if (act == GateD7Bell.TOLL) {
         shut *= 1 - ramp(t, (herald ? GateD7Bell.AGAIN : GateD7Bell.RINGS) + 14, (herald ? GateD7Bell.AGAIN : GateD7Bell.RINGS) + 24);
      }
      if (dying > 0.0F) {
         // the bell falls over it, rings once and lies on its side
         float falls = ramp(dying, 0.0F, 0.22F), over = ramp(dying, 0.3F, 0.7F);
         p.size("body", 1, 1 - 0.7F * falls, 1).turn("bell", -84 * over + 9 * sin(dying * 40) * (1 - over), 22 * over, 0).move("bell", 0, 0.12F * over, -0.5F * over);
         for (int i = 0; i < 6; i++) {
            p.size("leg" + i, 1 - 0.8F * falls, 1 - 0.6F * falls, 1 - 0.8F * falls);
         }
         p.turn("armL", 20 * falls, 30 * falls, 0).turn("armR", 20 * falls, -30 * falls, 0).size("armL", 1 - 0.5F * falls, 1 - 0.5F * falls, 1 - 0.5F * falls).size("armR", 1 - 0.5F * falls, 1 - 0.5F * falls, 1 - 0.5F * falls);
         return;
      }
      float open = 1 - shut, sway = sin(step * 6.2832F) * walk;
      p.move("bell", 0, 0.42F * open + 0.03F * breath * open, -0.16F * open).turn("bell", -34 * open + 3 * breath * open, 0, 5 * sway * open);
      p.move("body", 0, 0.05F * breath * open + 0.05F * Math.abs(sway), -0.35F * shut).size("body", 1 - 0.42F * shut, 1 - 0.3F * shut, 1 - 0.42F * shut);
      for (int i = 0; i < 6; i++) {
         int q = i < 3 ? -1 : 1;
         float beat = sin(step * 6.2832F * 1.5F + i * 2.1F), lift = Math.max(0, beat) * walk;
         p.turn("leg" + i, 0, q * 14 * sin(step * 6.2832F * 1.5F + i * 2.1F + 1.57F) * walk, q * (24 * lift + 60 * shut)).size("leg" + i, 1 - 0.55F * shut, 1, 1 - 0.55F * shut);
      }
      p.turn("eyeL", 6 * sin(age * 0.13F + id) + 60 * shut, 0, 5 * sin(age * 0.07F)).turn("eyeR", 6 * sin(age * 0.11F + id + 1) + 60 * shut, 0, -5 * sin(age * 0.08F));
      p.turn("armL", -8 * breath - 6, 14 + 52 * shut, 0).turn("armR", 8 * breath - 10, -10 - 56 * shut, 0).size("armL", 1 - 0.4F * shut, 1, 1 - 0.4F * shut).size("armR", 1 - 0.5F * shut, 1 - 0.3F * shut, 1 - 0.5F * shut);
      p.turn("nipL", -10 - 10 * Math.max(0, sin(age * 0.21F + id)), 0, 0).turn("nipR", -8 - 8 * Math.max(0, sin(age * 0.17F + id)), 0, 0);
      switch (act) {
         case GateD7Bell.CLAW -> {
            float back = hold(t, 0, 9, 12, 14.5F), hit = hold(t, 12, 14.5F, 18, 30);
            p.turn("armR", -46 * back - 6 * hit, 62 * back - 34 * hit, 0).turn("nipR", -34 * back + 26 * hit, 0, 0).move("armR", 0, 0.1F * back, -0.15F * back + 0.45F * hit).turn("body", 0, 26 * back - 24 * hit, 0).move("body", 0, 0, -0.15F * back + 0.35F * hit)
               .turn("bell", -8 * back + 14 * hit, 20 * back - 18 * hit, 0);
         }
         case GateD7Bell.TOLL -> {
            // three knocks inside, then it tolls
            float knock = hold(t, 7, 8, 9, 14) + hold(t, 14, 15, 16, 21) + hold(t, 21, 22, 23, 27), rings = Math.max(0, t - GateD7Bell.RINGS), loud = t > GateD7Bell.RINGS ? (float)Math.exp(-rings * 0.09F) : 0.0F;
            if (herald && t > GateD7Bell.AGAIN) {
               loud = (float)Math.exp(-(t - GateD7Bell.AGAIN) * 0.09F);
            }
            p.turn("bell", 0, 0, 4 * knock * sin(t * 2.3F) + 15 * loud * sin(t * 0.9F)).size("bell", 1 + 0.05F * loud * sin(t * 2.2F), 1 - 0.05F * loud * sin(t * 2.2F), 1 + 0.05F * loud * sin(t * 2.2F));
            float dizzy = open * hold(t, GateD7Bell.RINGS + 12, GateD7Bell.RINGS + 22, GateD7Bell.RINGS + 44, GateD7Bell.RINGS + 50);
            p.turn("body", 0, 0, 9 * dizzy * sin(t * 0.5F)).turn("eyeL", 0, 0, 28 * dizzy * sin(t * 0.6F)).turn("eyeR", 0, 0, 28 * dizzy * sin(t * 0.6F + 2));
         }
         case GateD7Bell.TIPPED -> {
            float over = ramp(t, 0, 7) * (1 - ramp(t, 42, 50));
            p.turn("root", -118 * over, 0, 9 * over * sin(t * 0.4F)).move("root", 0, 0.75F * over, -0.2F * over);
            for (int i = 0; i < 6; i++) {
               p.turn("leg" + i, 0, 0, 26 * over * sin(t * 0.9F + i * 1.3F));
            }
            p.turn("armL", -30 * over * sin(t * 0.5F), 0, 0).turn("armR", -30 * over * sin(t * 0.5F + 2), 0, 0);
         }
         case FloorMob.REEL -> {
            float f = hold(t, 0, 3, 8, 14);
            p.move("body", 0, 0, -0.3F * f).turn("body", -14 * f, 0, 10 * f).turn("bell", -16 * f, 0, 18 * f).turn("armL", -40 * f, 0, 0).turn("armR", -50 * f, 0, 0);
         }
         default -> {
         }
      }
   }

   private void razor(FloorMob mob, DeepArt.Pose p, float age, int act, float t, float dying) {
      float id = mob.getId() * 2.3F, sway = sin(age * 0.12F + id), high, gape = 7 + 3 * sin(age * 0.2F + id), lean = 0.0F;
      switch (act) {
         case GateD7Razor.UP -> {
            high = t < GateD7Razor.SPRINGS ? 0.0F : ramp(t, GateD7Razor.SPRINGS - 1, GateD7Razor.SPRINGS + 2) + 0.22F * hold(t, GateD7Razor.SPRINGS, GateD7Razor.SPRINGS + 2, GateD7Razor.SPRINGS + 3, GateD7Razor.SPRINGS + 7);
            // it has sprung too high to go down at once, and wobbles
            lean = 7 * sin((t - GateD7Razor.SPRINGS) * 0.8F) * (float)Math.exp(-Math.max(0, t - GateD7Razor.SPRINGS) * 0.08F);
            gape += 9 * ramp(t, 26, 40);
         }
         case GateD7Razor.SPURT -> {
            float back = hold(t, 10, 24, 28, 30), hit = hold(t, 28.5F, 30.5F, 37, 48);
            high = ramp(t, 0, 7);
            lean = -24 * back + 30 * hit;
            gape += 4 * back + 12 * hit;
            p.size("soft", 1 + 0.5F * back - 0.25F * hit, 1 - 0.12F * back + 0.12F * hit, 1 + 0.5F * back - 0.25F * hit).turn("neck", -20 * back + 50 * hit, 0, 0);
         }
         case GateD7Razor.SINK -> high = 1 - ramp(t, 2, GateD7Razor.SINKS);
         case FloorMob.REEL -> {
            high = 1.0F;
            lean = -30 * hold(t, 0, 3, 8, 16);
         }
         default -> high = dying > 0.0F ? 1.0F : 0.0F;
      }
      if (dying > 0.0F) {
         float opens = ramp(dying, 0, 0.4F), sinks = ramp(dying, 0.5F, 1.0F);
         p.turn("bladeL", 0, 0, 84 * opens).turn("bladeR", 0, 0, -84 * opens).size("soft", 1 + 0.5F * opens, 1 - 0.9F * opens, 1 + 0.5F * opens).move("root", 0, -0.35F * sinks, 0);
         return;
      }
      if (high <= 0.001F) {
         // only the two lips and two eyes in the sand
         p.move("root", 0, -2.36F + 0.03F * sway, 0);
         return;
      }
      p.move("root", 0, -2.45F * (1 - high), 0).turn("root", lean, 0, 3 * sway).turn("bladeL", 0, 0, gape * 0.5F * high).turn("bladeR", 0, 0, -gape * 0.5F * high).turn("neck", 6 * sway, 14 * sin(age * 0.07F + id), 0);
      p.move("neck", 0, 0.12F * high, 0);
   }

   /** All of him. {@code act} and {@code t} say how far his shell is open as well: the server asks the same. */
   private void king(DeepArt.Pose p, float age, int act, float t, float walk, float step, float dying) {
      float slow = sin(age * 0.05F), open = (float)GateD7King.open(act, t), sway = sin(step * 6.2832F) * walk;
      float feed = 0.0F, reach = 0.0F, turn = 0.0F, bow = 0.0F;
      if (act == GateLord.TURN) {
         open = Math.max(open, hold(t, 4, 10, 40, 48));
      }
      if (dying > 0.0F) {
         open = ramp(dying, 0.0F, 0.12F);
      }
      // he goes as something goes that has no feet
      p.turn("skirt", 2 * walk, 5 * sway, 3 * sway).size("skirt", 1 + 0.012F * slow, 1 - 0.012F * slow, 1 + 0.012F * slow).turn("trunk", 3 * walk + slow, 5 * sway, -4 * sway).move("trunk", 0, 0.02F * slow + 0.05F * Math.abs(sway), 0);
      p.turn("fan", 1.6F * sin(age * 0.045F + 1) - 5 * open, 0, 2 * sway).turn("mantle", 0, 0, sway).turn("leftarm", 3 * slow + 10 * sway, 0, 0).turn("leftfore", 4 * slow, 0, 0);
      switch (act) {
         case FloorMob.SLEEP -> {
            p.size("skirt", 1.06F, 0.8F, 1.06F).move("trunk", 0, -0.45F, 0).turn("leftarm", 14, 0, 0).turn("leftfore", -10, 0, 0);
         }
         case FloorMob.WAKE, GateD7King.RISE -> {
            float sits = 1 - ramp(t, 4, 24), stretch = hold(t, 28, 38, 52, 64);
            p.size("skirt", 1 + 0.06F * sits, 1 - 0.2F * sits, 1 + 0.06F * sits).move("trunk", 0, -0.45F * sits, 0).turn("leftarm", 14 * sits - 70 * stretch, 0, 40 * stretch * -1).turn("fan", -12 * stretch, 0, 0);
            feed = stretch;
            bow = -12 * stretch;
         }
         case GateD7King.SCEPTRE -> {
            float back = hold(t, 0, 14, 18, 22), hit = hold(t, 18, 23, 34, 62);
            turn = 62 * back - 74 * hit;
            float flat = Math.min(1, back + hit) * (1 - ramp(t, 52, 66));
            p.turn("rightarm", -26 * flat, 20 * back, 24 * back).turn("rightfore", -18 * flat, 0, 0).turn("anchor", 104 * flat, 0, 0).turn("leftarm", -20 * back + 30 * hit, 0, -24 * hit);
            bow = 6 * back + 12 * hit + 8 * hold(t, 26, 34, 56, 66);
            feed = 0.6F * open;
         }
         case GateD7King.ANCHOR -> {
            float up = hold(t, 0, 7, 16, 19), out = hold(t, 17, 20, 28, 34), haul = ramp(t, 32, 38) * (1 - ramp(t, 100, 106)), tug = haul * sin(t * 0.349F);
            if (t < GateD7King.THROWS) {
               // round his head
               p.turn("rightarm", -128 * up, 0, 16 * up).turn("rightfore", -20 * up, 0, 0).turn("anchor", 0, 0, 0).turn("righthand", 146 * up, 0, 0).turn("anchor", 84 * up, -t * 46 * up, 0);
            } else {
               p.turn("rightarm", -84 * out - 50 * haul + 14 * tug, 0, 0).turn("rightfore", -30 * haul + 12 * tug, 0, 0).turn("leftarm", -66 * haul + 14 * tug, 0, 14 * haul).turn("leftfore", -30 * haul + 12 * tug, 0, 0);
               if (t < 105) {
                  p.hide("anchor");
               } else {
                  p.size("anchor", 1, ramp(t, 104, 109) + 0.02F, 1);
               }
            }
            turn = 24 * up - 14 * out;
            bow = -8 * up + 20 * out - 15 * haul + 5 * tug;
            feed = 0.5F * open + 0.3F * haul;
         }
         case GateD7King.FEAST -> {
            float leans = ramp(t, 4, 18) * (1 - ramp(t, 82, 92)), rake = 0.0F;
            for (int i = 0; i < 3; i++) {
               rake += hold(t, GateD7King.RAKES + i * GateD7King.EACH - 9, GateD7King.RAKES + i * GateD7King.EACH - 3, GateD7King.RAKES + i * GateD7King.EACH - 2, GateD7King.RAKES + i * GateD7King.EACH + 5);
            }
            float gulp = hold(t, 70, 80, 83, 86);
            reach = leans * (0.35F + 0.65F * rake) * (1 - gulp);
            feed = open;
            bow = 20 * leans - 34 * gulp + 30 * hold(t, 82, 85, 88, 95);
            p.turn("leftarm", -40 * leans, 0, -46 * leans).turn("leftfore", -30 * leans, 0, 0).turn("rightarm", 0, 0, 12 * leans).turn("fan", 8 * leans, 0, 0);
         }
         case GateD7King.SPAT -> {
            float back = hold(t, 2, 18, 21, 24), hit = hold(t, 22, 25, 32, 50);
            bow = -20 * back + 26 * hit + 6 * hold(t, 40, 50, 62, 72);
            p.size("head", 1 + 0.16F * back - 0.1F * hit, 1 + 0.2F * back - 0.1F * hit, 1 + 0.16F * back - 0.1F * hit).turn("leftarm", 30 * back - 20 * hit, 0, -30 * back);
            feed = 0.35F * open;
         }
         case GateD7King.WAVE -> {
            float grips = ramp(t, 14, 24) * (1 - ramp(t, 122, 132)), beat = hold(t, 0, 4, 5, 7) + hold(t, 9, 14, 15, 17), wind = sin(age * 0.6F) * hold(t, 40, 60, 100, 126);
            p.move("anchor", 0, 0.7F * beat - 0.5F * grips, 0).turn("rightarm", -26 * beat, 0, 0).turn("leftarm", -46 * grips, 62 * grips, 0).turn("leftfore", -14 * grips, 30 * grips, 0).turn("fan", 16 * grips + 2 * wind, 0, 0);
            bow = 20 * grips + wind;
            feed = 0.45F * open;
         }
         case GateD7King.GAPE -> {
            float f = ramp(t, 0, 5) * (1 - ramp(t, 78, 90));
            bow = -16 * hold(t, 0, 3, 7, 14) + 22 * f;
            turn = 9 * sin(t * 0.13F) * f;
            p.turn("leftarm", 10 * f, 0, -14 * f).turn("rightarm", 10 * f, 0, 12 * f).turn("anchor", 0, 0, -20 * f).turn("head", 14 * f + 4 * sin(t * 0.21F) * f, 0, 8 * sin(t * 0.13F + 1) * f);
            feed = 0.25F * f;
         }
         case GateD7King.CALL, GateLord.TURN -> {
            float beat = hold(t, 2, 8, 9, 11) + hold(t, 14, 22, 23, 25) + hold(t, 28, 36, 37, 39), after = hold(t, 10, 11, 12, 16) + hold(t, 24, 25, 26, 30) + hold(t, 38, 39, 42, 50);
            p.turn("rightarm", -46 * beat, 0, 0).move("anchor", 0, 0.9F * beat, 0).turn("leftarm", -60 * beat, 0, -40 * beat);
            bow = -14 * beat + 12 * after;
            feed = open;
         }
         case FloorMob.REEL -> {
            float f = hold(t, 0, 3, 9, 18);
            bow = -20 * f;
            turn = 14 * f;
            p.turn("leftarm", -40 * f, 0, -40 * f);
            feed = 0.4F;
         }
         default -> {
         }
      }
      if (dying > 0.0F) {
         // he opens once, all of him, and comes down like a rock the sea has had long enough
         float opens = hold(dying, 0, 0.12F, 0.2F, 0.4F), sinks = ramp(dying, 0.2F, 0.85F), falls = ramp(dying, 0.18F, 0.45F);
         bow = -18 * opens + 10 * sinks;
         feed = opens;
         p.size("skirt", 1 + 0.35F * sinks, 1 - 0.92F * sinks, 1 + 0.35F * sinks).move("trunk", 0, -2.2F * sinks, 0).size("trunk", 1 + 0.12F * sinks, 1 - 0.72F * sinks, 1 + 0.12F * sinks).turn("fan", -70 * ramp(dying, 0.3F, 0.6F), 0, 0)
            .turn("leftarm", 0, 0, -50 * sinks).turn("rightarm", 0, 0, 30 * sinks).turn("anchor", 0, 0, 0);
         p.turn("anchor", 0, 0, -84 * falls);
         if (dying > 0.6F) {
            p.hide("anchor");
         }
      }
      p.turn("trunk", bow * 0.7F, turn, 0).turn("head", bow * 0.3F, turn * 0.15F, 0);
      this.crown(p, age, open, feed, reach, dying);
   }

   /** The plates over his head and what comes out between them. */
   private void crown(DeepArt.Pose p, float age, float open, float feed, float reach, float dying) {
      for (int i = 0; i < 8; i++) {
         double a = Math.PI * 2 * (i + 0.5) / 8, c = Math.cos(a), s = Math.sin(a), wide = s > 0.8 ? 104 : s > 0 ? 74 : 56;
         float late = Math.clamp(open * 1.25F - 0.25F * (i * 3 % 8) / 8.0F, 0.0F, 1.0F);
         tip(p, "plate" + i, c, s, wide * late + 1.4 * sin(age * 0.09F + i) * open);
      }
      if (open < 0.12F) {
         for (int i = 0; i < 12; i++) {
            p.hide("feather" + i);
         }
         return;
      }
      float out = ramp(open, 0.12F, 0.9F) * (0.55F + 0.45F * feed) * (1 - ramp(dying, 0.4F, 0.7F)) + 0.02F;
      for (int i = 0; i < 12; i++) {
         double a = Math.PI * 2 * i / 12 + 0.13, c = Math.cos(a), s = Math.sin(a), beat = 9 * sin(age * 0.16F + i * 0.9F) * (0.4 + feed);
         // raking, they all bend forward and stretch
         double cx = c * (1 - 0.72 * reach), cz = s * (1 - reach) + reach, d = Math.max(0.01, Math.hypot(cx, cz));
         tip(p, "feather" + i, cx / d, cz / d, beat * (1 - reach) - 16 * (1 - out) + reach * (s > 0 ? 44 : 78));
         float l = out * (1 + 1.5F * reach);
         p.size("feather" + i, out * (1 + 0.3F * reach), l, out * (1 + 0.3F * reach));
      }
   }

   // ---------------------------------------------------------------- things

   @Override
   void pose(FloorProp prop, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int state, float since) {
      boolean told = !DeepBake.shadowPass();
      switch (shape) {
         case "hall" -> {
            this.middleX = prop.getX();
            this.middleZ = prop.getZ();
            this.hall(p, age);
            if (told) {
               this.glow.place(prop.getX(), prop.getY(), prop.getZ(), state & 1, prop.level().getGameTime() % 1000000L + partial, mood(), moodSince(), tide());
               this.glow.look(prop.level(), BlockPos.containing(prop.getX(), prop.getY() + 0.1, prop.getZ()), prop.getId());
            }
         }
         case "king" -> {
            this.king(p, age, FloorMob.SLEEP, 0, 0, 0, 0);
            if (state == 1) {
               // the horn has been blown: something moves in there
               float f = hold(since, 6, 12, 60, 80);
               p.turn("trunk", 2 * f * sin(since * 0.5F), 3 * f * sin(since * 0.31F), 0).turn("leftarm", 5 * f * sin(since * 0.7F), 0, 0);
            }
         }
         case "cone" -> {
            float grows = ramp(since, 0, 9), k = state == 1 ? 1 - ramp(since, 0, 8) : grows + 0.18F * hold(since, 6, 9, 10, 15);
            p.size("cone", k + 0.01F, k + 0.01F, k + 0.01F);
         }
         case "anchor" -> {
            this.anchor(p, age, state / 16.0F, since);
            if (told && since < 22) {
               this.glow.circle(prop.getX(), prop.getY(), prop.getZ(), GateD7King.FALLS, since / 22.0F);
            }
         }
         case "castle" -> {
            p.turn("flag", 0, 14 * sin(age * 0.13F), 0).turn("crab", 0, 24 * sin(age * 0.05F), 0);
            if (state == 1) {
               // the king of this one salutes
               float up = hold(since, 0, 6, 80, 100);
               p.move("crab", 0, 0.16F * Math.abs(sin(since * 0.45F)) * up, 0.42F * ramp(since, 0, 10)).turn("flag", 0, 50 * sin(since * 0.5F) * up, 0);
            } else {
               p.move("crab", 0, 0, -0.18F);
            }
         }
         case "crown" -> {
            float in = ramp(since, 0, 14);
            p.size("root", 0.5F + 0.5F * in, in + 0.01F, 0.5F + 0.5F * in);
            for (int i = 0; i < 8; i++) {
               double a = Math.PI * 2 * (i + 0.5) / 8;
               tip(p, "plate" + i, Math.cos(a), Math.sin(a), 78 + 16 * ((i * 5) % 8) / 8.0);
            }
            // then the water takes it
            float swims = ramp(since, 70, 130);
            p.move("root", 0, 0.24F * swims + 0.04F * sin(age * 0.07F) * swims, 0.6F * swims).turn("root", 4 * swims * sin(age * 0.05F), 26 * swims, 3 * swims * sin(age * 0.06F));
         }
         case "wave" -> this.wave(p, stack, age, state, since);
         default -> {
         }
      }
   }

   /** How far the shine has come in. */
   private static double tide() {
      int mood = Math.clamp(mood(), 0, 5);
      float was = mood == 0 ? TIDE[0] : mood == GateD7Tide.RED ? TIDE[GateD7Tide.LORD] : mood == GateD7Tide.IN ? TIDE[GateD7Tide.HALF] : TIDE[mood - 1];
      return Mth.lerp(ramp(moodSince(), 0, 160), was, TIDE[mood]);
   }

   /** It flies, falls fluke first, sticks, and is hauled out; its chain runs to his hand, which is this far off. */
   private void anchor(DeepArt.Pose p, float age, float far, float since) {
      float flies = Math.clamp((since - 10) / 12.0F, 0.0F, 1.0F), left = 1 - flies, stuck = hold(since, 22, 23, 88, 95), tug = stuck * sin((since + 8) * 0.349F);
      if (since < 10) {
         p.hide("root");
         return;
      }
      float lean = 200 + 36 * ramp(far, 3.5F, 9), a = (lean + (1 - ramp(flies, 0.7F, 1)) * (flies * 540 - 540)) * Mth.DEG_TO_RAD, y = 0.25F + 3.0F * left + 14 * flies * left, z = (far - 1) * left, pulled = ramp(since, 88, 96);
      y += 1.4F * pulled;
      z += far * 0.7F * pulled;
      p.turn("anchor", a * Mth.RAD_TO_DEG + 1.6F * tug, 0, 0).move("anchor", 0, y - 5.78F, z);
      float ry = y - 5.86F * Mth.cos(a), rz = z - 5.86F * Mth.sin(a), hy = 2.6F, hz = Math.max(far - 1.4F, 0.6F), dy = hy - ry, dz = hz - rz, length = Mth.sqrt(dy * dy + dz * dz);
      int links = Math.clamp((int)Math.ceil(length / 0.36F), 2, LINKS);
      for (int i = 0; i < LINKS; i++) {
         if (i >= links) {
            p.hide("link" + i);
            continue;
         }
         float f = (i + 0.5F) / links;
         p.move("link" + i, 0, ry + dy * f - (0.9F - 0.5F * stuck - 0.3F * tug) * 4 * f * (1 - f) * Math.min(1, length / 8), rz + dz * f).turn("link" + i, (float)-Math.toDegrees(Math.atan2(dy, dz)), 0, 0);
      }
   }

   private void wave(DeepArt.Pose p, PoseStack stack, float age, int state, float since) {
      boolean west = (state & 2) != 0;
      if (west) {
         stack.mulPose(Axis.YP.rotationDegrees(90.0F));
      }
      double on = GateD7Tide.front(since);
      for (int i = 0; i < WAVES; i++) {
         double across = (i - WAVES / 2 + 0.5) * 3, bend = 0.5 * Math.sin(i * 0.9 + since * 0.05), x = west ? on + bend : across, z = west ? -across : on + bend, in = GateD7Tide.inside(x, z);
         if (in < -7.0) {
            p.hide("w" + i);
            continue;
         }
         float free = 0.0F;
         for (int k = -1; k <= 1; k++) {
            free += GateD7Tide.lee(state & 1, west ? x + k * 0.8 : x, west ? z : z + k * 0.8, west, this.kingX, this.kingZ) ? 0.0F : 0.3334F;
         }
         float up = (float)(GateD7Tide.smooth((in + 7.0) / 5.0) * (0.35 + 0.65 * GateD7Tide.smooth((in + 2.0) / 4.0))), high = up * (0.14F + 0.86F * free) * (1 + 0.1F * sin(since * 0.3F + i * 1.7F));
         p.move("w" + i, 0, (float)(-0.6 * (1.0 - GateD7Tide.smooth((in + 1.0) / 1.5))), (float)(on + bend)).size("w" + i, 1, high + 0.01F, 0.5F + 0.5F * free);
      }
   }

   private void hall(DeepArt.Pose p, float age) {
      int mood = mood();
      boolean in = mood == GateD7Tide.IN;
      float t = in ? moodSince() : 0.0F;
      for (int i = 0; i < SHIPS; i++) {
         // aground on one bilge; afloat again when the water has come to them
         float up = ramp(t, 40 + i * 12, 120 + i * 12), side = i % 2 == 0 ? 1 : -1;
         p.turn("ship" + i, 2 * (1 - up) + 0.8F * up * sin(age * 0.03F + i), 0, side * (17 - i) * (1 - up) + 2.4F * up * sin(age * 0.035F + i * 1.3F)).move("ship" + i, 0, 1.0F * up + 0.15F * up * sin(age * 0.04F + i), 0);
      }
      float wind = mood == GateD7Tide.RED ? 1.7F : 1.0F;
      for (int i = 0; i < 5; i++) {
         p.turn("rag" + i, wind * (18 + 12 * sin(age * 0.1F * wind + i * 0.9F)), 0, 4 * sin(age * 0.16F + i));
      }
      for (int i = 0; i < GULLS; i++) {
         double[] was = GateD7Tide.gull(i);
         float way = i % 2 == 0 ? 1 : -1, a = way * age * (0.010F + 0.0014F * i) + i * 2.4F, r = 14 + 3.2F * i, rest = 0.35F + 0.65F * Math.max(0, sin(age * 0.045F + i * 2)), beat = 26 * sin(age * 0.42F + i) * rest;
         float x = Mth.sin(a) * r, z = Mth.cos(a) * r - 10, y = 11 + 2.1F * i + 1.6F * sin(age * 0.03F + i);
         p.move("gull" + i, (float)(x - was[0]), (float)(y - was[1]), (float)(z - was[2])).turn("gull" + i, 0, a * Mth.RAD_TO_DEG + 90 * way, -20 * way);
         p.turn("gull" + i + "L", 0, 0, -beat).turn("gull" + i + "R", 0, 0, beat).turn("tip" + i + "L", 0, 0, -beat * 0.8F).turn("tip" + i + "R", 0, 0, beat * 0.8F);
      }
   }

   // ---------------------------------------------------------------- the air

   private static float storm() {
      return mood() == GateD7Tide.RED ? ramp(moodSince(), 0, 80) : 0.0F;
   }

   @Override
   void sky(GateSky sky) {
      float storm = storm();
      int air = GateSky.mix(AIR, STORM, storm);
      sky.dome(air, air, air, GateSky.mix(0xFFDCE9EE, 0xFF9C9AA8, storm), GateSky.mix(0xFFA9CDE4, 0xFF717890, storm), GateSky.mix(0xFF78B2DC, 0xFF586A88, storm), GateSky.mix(0xFF5C9CD0, 0xFF46587A, storm));
      if (storm < 0.9F) {
         sky.disc(129, 37, 2.6, (int)(255 * (1 - storm)) << 24 | 0xFFFDF2, 17, (int)(120 * (1 - storm)) << 24 | 0xFFF6DC);
      }
      // long thin cloud, and a low bank where the sea is
      sky.bank(-14, 1.6, 1.2, GateSky.mix(0x90D6E2E6, 0xB0706C80, storm), 0.03, 3);
      sky.bank(9, 12.5, 2.6, GateSky.mix(0x5AFFFFFF, 0x80605C70, storm), 0.02, 8);
      sky.bank(19, 21.5, 2.0, GateSky.mix(0x44FFFFFF, 0x70545468, storm), -0.03, 12);
      sky.bank(-14, -0.4, 0.0, 0xFF000000 | air, 0.0, 1);
   }

   @Override
   int fog() {
      return GateSky.mix(AIR, STORM, storm()) & 0xFFFFFF;
   }

   @Override
   float fogNear() {
      return 80.0F;
   }

   @Override
   float fogFar() {
      return 340.0F;
   }

   @Override
   void light(float lit, float sky, Vector3f colours) {
      float storm = storm();
      colours.set(Mth.lerp(storm, 1.0F, 0.78F) + 0.1F * lit, Mth.lerp(storm, 0.97F, 0.76F) + 0.06F * lit, Mth.lerp(storm, 0.9F, 0.84F));
   }
}
