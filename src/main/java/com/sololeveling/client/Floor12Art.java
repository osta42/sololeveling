package com.sololeveling.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.sololeveling.Floor12;
import com.sololeveling.Floor12Burden;
import com.sololeveling.Floor12Ice;
import com.sololeveling.Floor12Mob;
import com.sololeveling.Floor12Pendant;
import com.sololeveling.Floor12Skimmer;
import com.sololeveling.Floor12Tender;
import com.sololeveling.FloorMob;
import com.sololeveling.FloorProp;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/** How the Frozen Reservoir moves ({@code Floor12}): legs that stay where they are set, ice that cracks, and the nurse under it. */
final class Floor12Art extends FloorArt {
   private static final float DEG = (float)(180.0 / Math.PI);

   // ---------------------------------------------------------------- its air

   /** The eye is under the ice. */
   private static boolean under() {
      return Minecraft.getInstance().gameRenderer.getMainCamera().getPosition().y < Floor12Ice.WORLD_Y - 0.6;
   }

   @Override
   int fog() {
      return under() ? 0x0C2A33 : 0x0A1018;
   }

   @Override
   float fogNear() {
      return under() ? 6.0F : 60.0F;
   }

   @Override
   float fogFar() {
      return under() ? 45.0F : 240.0F;
   }

   @Override
   void light(float lit, float sky, Vector3f colours) {
      // blue-white over the ice; only what stands right in the ward's lamps goes gold
      float gold = ramp(lit, 0.82F, 1.0F);
      colours.set(0.27F + 0.76F * lit + 0.10F * gold, 0.31F + 0.78F * lit, 0.40F + 0.74F * lit - 0.14F * gold);
   }

   // ---------------------------------------------------------------- joints

   private static float[] at(double x, double y, double z) {
      return new float[] {(float)x, (float)y, (float)z};
   }

   private static float[] mix(float[] a, float[] b, float t) {
      return new float[] {a[0] + (b[0] - a[0]) * t, a[1] + (b[1] - a[1]) * t, a[2] + (b[2] - a[2]) * t};
   }

   /** Puts a part made at the origin somewhere, turned. */
   private static void put(DeepArt.Pose p, String bone, float[] at, float pitch, float yaw, float roll) {
      p.move(bone, at[0], at[1], at[2]).turn(bone, pitch, yaw, roll);
   }

   /** Lays a part one block long from one joint to the next. */
   private static void lay(DeepArt.Pose p, String bone, float[] a, float[] b) {
      float x = b[0] - a[0], y = b[1] - a[1], z = b[2] - a[2], flat = (float)Math.hypot(x, z), l = (float)Math.hypot(flat, y);
      put(p, bone, a, -(float)Math.atan2(y, flat) * DEG, flat < 1.0E-4F ? 0 : (float)Math.atan2(x, z) * DEG, 0);
      p.size(bone, 1, 1, Math.max(0.01F, l));
   }

   /** The middle joint of two lengths between two places, bent toward {@code out}. They stretch if they must. */
   private static float[] knee(float[] a, float[] b, float l1, float l2, float[] out) {
      float x = b[0] - a[0], y = b[1] - a[1], z = b[2] - a[2], d = Math.max(0.01F, (float)Math.sqrt(x * x + y * y + z * z)), s = Math.max(1, d / (l1 + l2) * 1.005F);
      l1 *= s;
      l2 *= s;
      x /= d;
      y /= d;
      z /= d;
      float along = Math.clamp((l1 * l1 - l2 * l2 + d * d) / (2 * d), -l1, l1), off = (float)Math.sqrt(Math.max(0, l1 * l1 - along * along));
      float dot = out[0] * x + out[1] * y + out[2] * z, ox = out[0] - dot * x, oy = out[1] - dot * y, oz = out[2] - dot * z, n = Math.max(0.001F, (float)Math.sqrt(ox * ox + oy * oy + oz * oz));
      return new float[] {a[0] + x * along + ox / n * off, a[1] + y * along + oy / n * off, a[2] + z * along + oz / n * off};
   }

   /** Where a foot is in its step: along it from -1 to 1, and how high. */
   private static float[] foot(float turn) {
      float f = turn - Mth.floor(turn);
      return f < 0.62F ? new float[] {1 - 2 * f / 0.62F, 0} : new float[] {-1 + 2 * (f - 0.62F) / 0.38F, sin((f - 0.62F) / 0.38F * Mth.PI)};
   }

   /** Turns a direction of the world into the creature's own. */
   private static float[] own(double x, double y, double z, float yaw) {
      double a = Math.toRadians(yaw), c = Math.cos(a), s = Math.sin(a);
      return at(x * c + z * s, y, -x * s + z * c);
   }

   private static float reel(float t) {
      return hold(t, 0, 3, 7, 22);
   }

   // ---------------------------------------------------------------- who lives there

   @Override
   void pose(FloorMob mob, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int act, float t, float walk, float step, float dying) {
      float own = mob.getId() * 1.7F;
      switch (shape) {
         case "skimmer" -> skimmer(own, p, age, act, t, dying);
         case "pendant" -> pendant(own, (float)(mob.getPosition(partial).y - Floor12Ice.WORLD_Y), p, age, act, t, walk, step, dying);
         case "burden" -> burden(mob.form(), act == Floor12Burden.SHOVE && mob.flag(Floor12Burden.LOW), own, p, age, act, t, walk, step, dying);
         case "tender" -> {
            if (mob instanceof Floor12Tender she) {
               float yaw = Mth.rotLerp(partial, she.yBodyRotO, she.yBodyRot);
               tender(own(she.aimX(), 0, she.aimZ(), yaw), she.flag(Floor12Tender.LEFT), she.flag(Floor12Tender.HOLDS), p, age, act, t, dying);
            }
         }
         case "below" -> {
            if (mob instanceof Floor12Tender she) {
               swims(she, p, partial, age, act, t);
            }
         }
         default -> {
         }
      }
   }

   private static void skimmer(float own, DeepArt.Pose p, float age, int act, float t, float dying) {
      boolean dead = dying > 0, glide = act == Floor12Skimmer.GLIDE && !dead;
      float low = act == FloorMob.SLEEP && !dead ? 1 : act == FloorMob.WAKE ? 1 - ramp(t, 4, 18) : act == Floor12Mob.KNEEL ? 0.8F * hold(t, 0, 2, 28, 40) : 0;
      float wind = glide ? hold(t, 0, 10, 13, 15) : 0, run = glide ? hold(t, 13, 16, 30, 36) : 0;
      if (act == Floor12Skimmer.EIGHT && !dead) {
         // it leans into each loop: one way, then for the long middle of the figure the other
         wind = hold(t, 0, 10, 13, 15);
         run = 0.8F * hold(t, 13, 18, 84, 91);
         p.turn("root", 0, 0, 17 * hold(t, 14, 20, 80, 90) * Mth.cos(Mth.TWO_PI * Math.clamp((t - Floor12Skimmer.WIND) / Floor12Skimmer.ROUND, 0, 1)));
      }
      float hop = act == Floor12Skimmer.HOP ? hold(t, 0, 4, 5, 8) - 0.8F * hold(t, 6, 9, 13, 20) : 0;
      float y = 0.9F - 0.58F * low - 0.22F * wind - 0.34F * run - 0.3F * hop + 0.03F * sin(age * 0.09F + own) * (1 - low), tilt = 9 * wind - 7 * run, back = 0;
      float[][] feet = new float[4][];
      for (int i = 0; i < 4; i++) {
         float e = (i & 1) == 0 ? -1 : 1, f = i < 2 ? 1 : -1;
         feet[i] = at(e * (1.55F + 0.35F * low - 0.45F * run), 0, f * (1.35F + 0.1F * low + 0.35F * run));
         if (f < 0) {
            feet[i][2] -= 0.55F * wind;
            feet[i][0] -= e * 0.35F * wind;
         } else {
            feet[i][2] += 0.25F * wind;
         }
      }
      if (act == Floor12Skimmer.NICK && !dead) {
         // one skate goes up, and comes round flat
         float up = hold(t, 0, 7, 10, 13), cut = hold(t, 10, 13, 15, 22);
         feet[1][1] += 1.3F * up + 0.35F * cut;
         feet[1][0] += 0.4F * up - 2.1F * cut;
         feet[1][2] += 0.1F * up + 1.0F * cut;
         tilt -= 13 * up - 10 * cut;
         back = -0.2F * up + 0.25F * cut;
      }
      if (act == Floor12Skimmer.SPRAY && !dead) {
         // skates set across, all its weight on the hind ones; then it whips round and the front ones shave the ice off
         float set = hold(t, 0, 10, 12, 15), whip = hold(t, 12, 15.5F, 19, 29), turned = -58 * set + 46 * whip;
         p.turn("root", 0, turned, 0).turn("fan", 0, -turned, 0);
         y += -0.34F * set - 0.12F * whip;
         back = -0.3F * set + 0.2F * whip;
         tilt = -16 * set + 13 * whip;
         for (int i = 0; i < 4; i++) {
            float e = (i & 1) == 0 ? -1 : 1;
            if (i < 2) {
               feet[i][1] += 0.55F * set + 0.12F * whip;
               feet[i][2] += 0.35F * whip;
            } else {
               feet[i][0] += e * 0.4F * set;
               feet[i][2] -= 0.35F * set;
            }
         }
      }
      if (act == Floor12Skimmer.SPRAY && !dead && t < Floor12Skimmer.SPRAYS + 1) {
         float s = ramp(t, 0, 8);
         p.size("fan", 0.35F + 0.65F * s, 1, 0.35F + 0.65F * s);
      } else {
         p.hide("fan");
      }
      float over = 0;
      if (act == Floor12Skimmer.FLIPPED && !dead) {
         over = ramp(t, 0, 7) * (1 - ramp(t, 42, 50));
         p.turn("root", 0, 200 * ramp(t, 0, 16) + 4 * sin(t * 0.5F), 180 * over).move("root", 0, 1.55F * over + 0.7F * hold(t, 0, 4, 5, 9), 0);
      } else if (act == FloorMob.REEL && !dead) {
         float hit = reel(t);
         p.turn("root", -14 * hit, 18 * hit, 12 * hit);
         y -= 0.2F * hit;
      } else if (act == Floor12Mob.DUNK && !dead) {
         p.turn("root", 24 * sin(t * 0.18F), 0, 20 * sin(t * 0.23F + 1));
      }
      if (dead) {
         // the thread goes out; it slides on, and falls apart as it slides
         float apart = ramp(dying, 0.12F, 0.85F);
         y = 0.9F - 0.8F * ramp(dying, 0.15F, 0.55F);
         tilt = 16 * apart;
         p.mode("body", 2).turn("body", 0, 0, 50 * apart);
         for (int i = 0; i < 4; i++) {
            feet[i][0] *= 1 + 0.9F * apart;
            feet[i][2] *= 1 + (0.4F + 0.3F * i) * apart;
         }
         p.size("root", 1, 1 - 0.85F * ramp(dying, 0.72F, 1), 1);
      }
      p.move("body", 0, y - 0.9F, back).turn("body", tilt, 0, 0).turn("head", 6 * sin(age * 0.07F + own) - 10 * wind, 14 * sin(age * 0.043F + own) * (1 - run), 0);
      for (int i = 0; i < 4; i++) {
         float e = (i & 1) == 0 ? -1 : 1, f = i < 2 ? 1 : -1;
         if (over > 0) {
            // on its back the four of them feel for the ice
            feet[i][1] += over * (0.5F + 0.4F * sin(t * 0.55F + i * 1.9F));
            feet[i][0] += over * 0.4F * sin(t * 0.41F + i * 2.3F);
         }
         float[] hip = at(e * 0.13, y, f * 0.28 + back), joint = knee(hip, feet[i], 1.05F, 1.35F, at(e * 0.35, 1, 0));
         if (dead) {
            joint[1] = Math.max(0.08F, joint[1] * (1 - ramp(dying, 0.2F, 0.6F)));
         }
         lay(p, "u" + i, hip, joint);
         put(p, "k" + i, joint, 0, e * 40, 0);
         lay(p, "l" + i, joint, at(feet[i][0], feet[i][1] + 0.08, feet[i][2]));
         put(p, "s" + i, feet[i], act == Floor12Skimmer.NICK && i == 1 ? -30 * hold(t, 0, 7, 10, 13) : 0, e * f * 9 * (1 - run) * (1 - wind), 0);
      }
      if (glide && t < 16) {
         p.size("aim", 1, 1, Math.max(0.02F, ramp(t, 1, 12)));
      } else {
         p.hide("aim");
      }
   }

   private static void pendant(float own, float high, DeepArt.Pose p, float age, int act, float t, float walk, float step, float dying) {
      boolean dead = dying > 0;
      float open = 1, lift = 0.45F, x = 0, z = 0, lean = 0, roll = 0, spread = 0, shake = 0, thread = 0, thin = 1, burst = 0;
      if (dead) {
         open = 1 - ramp(dying, 0, 0.3F);
         lift = 0.45F * open;
      } else {
         switch (act) {
            case FloorMob.SLEEP, Floor12Pendant.FALL -> {
               open = 0;
               lift = 0;
               if (act == Floor12Pendant.FALL && t < 18) {
                  thread = 1;
                  x = 0.05F * sin(t * 2.6F);
                  roll = 2 * sin(t * 2.1F);
               }
            }
            case FloorMob.WAKE -> {
               open = ramp(t, 2, 16);
               lift = 0.45F * ramp(t, 8, 20);
            }
            case Floor12Pendant.STUCK -> {
               // its point is deep in the ice: it hums, then the legs feel for the ground and heave
               float ring = 1 - ramp(t, 0, 16), heave = hold(t, 27, 31, 32, 34) + hold(t, 34, 38, 39, 41);
               open = ramp(t, 14, 27);
               lift = -0.4F + 0.85F * ramp(t, 35, 40) + 0.08F * heave;
               roll = 5 + 5 * ring * sin(t * 1.9F) - 5 * ramp(t, 35, 40);
               lean = -8 * heave;
            }
            case Floor12Pendant.LANCE -> {
               float wind = hold(t, 0, 12, 14, 17), hit = hold(t, 14, 16.5F, 19, 29);
               lean = -46 * wind - 84 * hit;
               z = -0.75F * wind + 1.55F * hit;
               lift += 0.35F * wind - 0.55F * hit;
            }
            case Floor12Pendant.SHED -> {
               shake = hold(t, 0, 20, 23, 26);
               x = 0.07F * shake * sin(t * 2.9F);
               roll = 5 * shake * sin(t * 2.3F);
               lift += 0.3F * shake - 0.25F * hold(t, 23, 26, 28, 36);
            }
            case Floor12Pendant.SHATTER -> {
               // it draws its legs in and rings; what bursts off lies about on the ice, and creeps home to a thin core
               float drawn = hold(t, 0, 16, 22, 26), gone = ramp(t, 24, 26) * (1 - ramp(t, 50, Floor12Pendant.WHOLE));
               shake = 0.8F * hold(t, 4, 20, 23, 25);
               spread = -0.62F * drawn + 0.35F * gone;
               lift += -0.28F * drawn + 0.35F * hold(t, 22, 25, 26, 32) - 0.2F * gone;
               x = 0.05F * shake * sin(t * 3.1F);
               roll = 3 * shake * sin(t * 2.7F) + 3 * gone * sin(t * 0.35F);
               thin = 1 + 0.12F * drawn - 0.46F * gone;
               burst = ramp(t, 24, 30) * (1 - ramp(t, 48, Floor12Pendant.WHOLE));
            }
            case Floor12Pendant.CLIMB -> {
               // a crouch, a spring; then it hangs with its legs drawn up, and its point trails after the swing
               float crouch = hold(t, 0, 10, 12, 15), swing = Math.clamp((t - Floor12Pendant.TOP) / (Floor12Pendant.OVER - Floor12Pendant.TOP), 0, 1);
               thread = ramp(t, 6, 13);
               open = 1 - 0.6F * ramp(t, 15, 24) - 0.4F * ramp(t, 40, 52);
               lift = 0.45F * (1 - ramp(t, 15, 24)) - 0.38F * crouch;
               spread = 0.35F * crouch;
               lean = 20 * sin(Mth.TWO_PI * swing);
               roll = 3 * hold(t, 16, 22, 48, 54) * sin(t * 0.4F);
            }
            case FloorMob.REEL -> {
               float hit = reel(t);
               lean = 22 * hit;
               roll = 12 * hit;
               z = -0.35F * hit;
               lift -= 0.25F * hit;
            }
            case Floor12Mob.DUNK -> {
               lean = 10 * sin(t * 0.16F);
               roll = 12 * sin(t * 0.21F);
               spread = 0.7F;
            }
            case Floor12Mob.KNEEL -> {
               float down = hold(t, 0, 2, 28, 40);
               lift -= 0.43F * down;
               spread = 0.8F * down;
               roll = 6 * down * sin(t * 0.8F);
            }
            default -> {
            }
         }
      }
      float sway = act == FloorMob.REST && !dead ? 1 : 0;
      roll += sway * (1.5F * sin(age * 0.06F + own) + 4 * walk * sin(step));
      lift += sway * 0.05F * sin(age * 0.08F + own);
      p.move("cone", x, lift, z).turn("cone", lean + 5 * walk * sway, 0, roll);
      if (thin != 1) {
         p.size("cone", thin, 1, thin);
      }
      if (thread > 0.01F && !dead) {
         p.move("thread", x, lift, z).size("thread", 1, Math.max(0.05F, (26 - high) * thread), 1);
      } else {
         p.hide("thread");
      }
      p.size("tip", 1 + 0.8F * (act == Floor12Pendant.LANCE && !dead ? hold(t, 2, 12, 17, 24) : 0), 1, 1 + 0.8F * (act == Floor12Pendant.LANCE && !dead ? hold(t, 2, 12, 17, 24) : 0));
      for (int i = 0; i < 10; i++) {
         float swing = shake * 20 * sin(t * 2.6F + i * 1.7F) + 3 * sin(age * 0.1F + i) + 9 * walk * sin(step * 2 + i);
         p.turn("d" + i, swing - lean * 0.6F, 0, swing * 0.5F);
         if (thin != 1) {
            p.size("d" + i, 1 / thin, 1, 1 / thin);
         }
         if (burst > 0) {
            // flung out flat, a hop, and there it lies
            double a = Math.PI * 2 * i / 10;
            float far = (2.5F + 0.9F * noise(i, 17)) * burst / thin, fall = 2.85F + lift;
            p.move("d" + i, far * Mth.cos((float)a), -fall * burst + 0.9F * hold(t, 24, 27, 27, 31), far * sin((float)a)).turn("d" + i, 78 * burst * sin((float)a), 0, -78 * burst * Mth.cos((float)a));
         }
         if (act == Floor12Pendant.SHED && !dead && t > 24 && (i & 1) == 0) {
            float grow = ramp(t, 31, 40);
            p.size("d" + i, Math.max(0.01F, grow), Math.max(0.01F, grow), Math.max(0.01F, grow));
         }
      }
      for (int i = 0; i < 3; i++) {
         if (open < 0.02F) {
            p.hide("t" + i).hide("k" + i).hide("l" + i);
            continue;
         }
         double a = Math.PI * 2 * (i + 0.5) / 3;
         float c = (float)Math.sin(a), s = (float)Math.cos(a);
         float[] gait = foot(step / Mth.TWO_PI + i / 3.0F);
         float[] hip = at(x + c * 0.5, 2.85 + lift, z * 0.8 + s * 0.5), set = at(c * (1.45 + spread), 0.55 * gait[1] * walk, s * (1.45 + spread) + 0.62 * gait[0] * walk);
         float[] folded = at(x + c * 0.62, 1.1 + lift, z + s * 0.62), end = mix(folded, set, open);
         if (act == Floor12Mob.DUNK && !dead) {
            end[1] += 0.6F + 0.5F * sin(t * 0.4F + i * 2);
         }
         float[] joint = knee(hip, end, 1.35F, 2.45F, at(c, 0.9, s));
         joint = mix(at(x + c * 0.6, 2.2 + lift, z + s * 0.6), joint, open);
         lay(p, "t" + i, hip, joint);
         put(p, "k" + i, joint, 0, (float)a * DEG, 0);
         lay(p, "l" + i, joint, end);
      }
      // a moment on its point, quite straight; then it splits from top to bottom
      float split = dead ? ramp(dying, 0.5F, 0.95F) : 0;
      if (split <= 0) {
         p.hide("halfL").hide("halfR");
      } else {
         p.hide("cone");
         split *= split;
         for (int e = -1; e <= 1; e += 2) {
            String half = e < 0 ? "halfL" : "halfR";
            p.turn(half, 0, 0, -e * 86 * split).move(half, 0, 0.2F * split, 0);
         }
      }
   }

   private static void burden(int form, boolean low, float own, DeepArt.Pose p, float age, int act, float t, float walk, float step, float dying) {
      boolean dead = dying > 0;
      float stoop = 0, by = 0, bz = 0, tip = 0, lean = 0, side = 0, flare = 0, wide = 0, shut = 0, out = 0, root = 0, reach = 0, clasp = 0, lifted = 0, sprung = 0;
      float[] sway = {sin(step), sin(step + Mth.HALF_PI)};
      if (dead) {
         // with care, in front of it; then it lies down beside it
         float down = ramp(dying, 0.02F, 0.42F), lie = ramp(dying, 0.45F, 0.85F);
         by = -2.16F * down;
         bz = 2.5F * down;
         lean = 20 * down - 14 * lie;
         stoop = 0.5F * down + 0.42F * lie;
         side = 24 * lie;
         out = lie;
      } else {
         switch (act) {
            case FloorMob.SLEEP -> stoop = 0.95F;
            case FloorMob.WAKE -> {
               stoop = 0.95F * (1 - ramp(t, 6, 32));
               side = 3 * hold(t, 4, 12, 20, 32) * sin(t * 0.7F);
               flare = hold(t, 0, 4, 8, 20) * 0.5F;
            }
            case Floor12Burden.SET -> {
               float up = hold(t, 0, 15, 22, 25), down = hold(t, 22, 26, 36, 52), jolt = t > 26 ? (1 - ramp(t, 26, 34)) * sin((t - 26) * 1.8F) : 0;
               stoop = -0.42F * up + 0.5F * down;
               by = 1.35F * up - 2.2F * down + 0.06F * jolt;
               bz = -0.4F * up + 3.0F * down;
               lean = -14 * up + 24 * down;
               tip = -8 * up + 3 * jolt;
               flare = up;
            }
            case Floor12Burden.TONGS -> {
               wide = hold(t, 0, 13, 15, 18);
               shut = hold(t, 15, 18, 22, 34);
               lean = -5 * wide + 9 * shut;
               stoop = 0.15F * shut;
            }
            case Floor12Burden.SHOVE -> {
               float down = low ? 1 - ramp(t, 36, 52) : hold(t, 0, 11, 36, 52), press = hold(t, 10, 20, 34, 42);
               by = -2.16F * down;
               bz = 2.55F * down;
               stoop = 0.35F * down;
               lean = Math.max(low ? 13 * (1 - ramp(t, 34, 46)) : 0, 26 * press);
               root = 0.25F * press;
            }
            case Floor12Burden.GRAB -> {
               // low, both tongs open before it; they snap to, and if nobody is in them it looks for a moment
               reach = hold(t, 0, 14, 18, 21);
               clasp = hold(t, 18, 21, 28, 41);
               lean = 13 * reach + 8 * clasp;
               stoop = 0.34F * Math.max(reach, clasp);
               tip = -5 * reach;
               bz = -0.2F * Math.max(reach, clasp);
            }
            case Floor12Burden.CARRY -> {
               // up they go, held out before it, the block tipped back to keep the balance
               lifted = ramp(t, 0, 10);
               clasp = 1;
               lean = 8 - 17 * lifted;
               stoop = 0.34F * (1 - lifted) - 0.12F * lifted;
               tip = -11 * lifted;
               bz = -0.2F - 0.15F * lifted;
               side = 2.5F * lifted * sin(t * 0.5F);
            }
            case Floor12Burden.LET -> {
               float back = ramp(t, 9, 23);
               lifted = clasp = 1 - ramp(t, 0, 4);
               sprung = 1 - back;
               lean = -9 * (1 - ramp(t, 0, 5)) + 9 * hold(t, 2, 6, 10, 22);
               stoop = -0.12F * (1 - back);
               tip = -11 * (1 - back);
               bz = -0.35F * (1 - back);
            }
            case Floor12Burden.SHIELD, Floor12Burden.LIFT -> {
               float down = act == Floor12Burden.SHIELD ? ramp(t, 0, 14) : 1 - ramp(t, 2, 17), heave = act == Floor12Burden.SHIELD ? ramp(t, 14, 20) : 0;
               by = -2.16F * down;
               bz = 2.55F * down;
               stoop = 0.35F * down;
               lean = 13 * down + 2.5F * heave * sin(t * 0.3F);
               root = 0.12F * down;
               side = 2 * heave * sin(t * 0.15F);
            }
            case Floor12Burden.STUN -> {
               float down = 1 - ramp(t, 42, 58);
               by = -2.16F * down;
               bz = 2.4F * down;
               stoop = 0.55F * down;
               lean = 14 * down + 5 * down * sin(t * 0.35F);
               side = 9 * down * sin(t * 0.24F);
            }
            case FloorMob.REEL -> {
               float hit = reel(t);
               lean = -12 * hit;
               side = 8 * hit;
               by = -0.2F * hit;
               bz = -0.3F * hit;
               tip = -10 * hit;
            }
            case Floor12Mob.DUNK -> {
               lean = -26;
               by = -0.25F + 0.1F * sin(t * 0.13F);
               bz = -0.55F;
               tip = -20 + 4 * sin(t * 0.17F);
            }
            case Floor12Mob.KNEEL -> {
               float down = hold(t, 0, 2, 26, 40);
               stoop = 0.62F * down;
               side = 4 * down * sin(t * 0.9F);
            }
            default -> {
            }
         }
      }
      if (act == FloorMob.REST && !dead) {
         by += 0.07F * walk * Math.abs(sway[1]) + 0.03F * sin(age * 0.05F + own);
         side += 4.5F * walk * sway[0];
      }
      p.move("body", 0.35F * out, -stoop, root).turn("body", lean, 0, side);
      float blockY = by - stoop * (bz > 0.5F ? 0 : 1), blockZ = bz;
      if (bz > 0.5F) {
         // on the ice before it, however low it kneels
         blockY = Math.max(blockY, -2.18F);
      }
      p.move("block", 0, blockY, blockZ).turn("block", tip, 0, bz > 0.5F ? 0 : side * 0.7F);
      p.turn("lamp", 5 * sin(age * 0.07F + own) + 6 * walk * sway[1], 0, 4 * sin(age * 0.06F) + 8 * walk * sway[0]);
      float glow = (act == FloorMob.SLEEP && !dead ? 0.62F : 1) + 0.55F * flare + 0.03F * sin(age * 0.9F);
      p.size("glow", glow, glow, glow);
      if (form < 2) {
         p.hide("leak");
      } else {
         p.turn("topL", 0, 0, 11).move("topL", -0.16F, 0.05F, 0).turn("topR", 0, 0, -16).move("topR", 0.2F, -0.02F, 0.08F);
      }
      for (int i = 0; i < 4; i++) {
         float e = (i & 1) == 0 ? -1 : 1, off = i == 0 || i == 3 ? 0 : 0.5F;
         float[] gait = foot(step / Mth.TWO_PI + off);
         float go = (act == FloorMob.REST || act == Floor12Burden.SHIELD || act == Floor12Burden.CARRY) && !dead ? walk : 0, press = act == Floor12Burden.SHOVE && !dead ? hold(t, 10, 20, 34, 42) : 0;
         p.move("g" + i, 0.3F * out, 0.24F * gait[1] * go, 0.4F * gait[0] * go - 0.3F * press).turn("g" + i, -12 * gait[1] * go + 24 * press, 0, e * (14 * Math.max(0, stoop)) + 50 * out * e);
         p.size("g" + i, 1, 1 - 0.55F * Math.clamp(stoop, 0, 1), 1);
         if (act == Floor12Mob.DUNK && !dead) {
            p.turn("g" + i, 20 * sin(t * 0.3F + i * 1.4F), 0, 0);
         }
      }
      for (int e = -1; e <= 1; e += 2) {
         String q = e < 0 ? "R" : "L";
         float[] shoulder = at(e * 1.12 + 0.35 * out, 1.72 - stoop, 0.62 + root + lean * 0.006F);
         // at rest the tongs hold the block by its two sides
         float[] hold = at(e * 2.15, 2.75 + blockY, 0.35 + blockZ), hand = hold;
         hand = mix(hand, at(e * 3.7, 2.0, 0.9), wide);
         hand = mix(hand, at(e * 0.75, 1.5, 2.9), shut);
         float yaw = -e * 90, pitch = 8, jaw = 14 + 34 * wide - 6 * shut;
         yaw = Mth.lerp(wide, yaw, e * 30);
         yaw = Mth.lerp(shut, yaw, -e * 24);
         if (sprung > 0) {
            hand = mix(hand, at(e * 2.5, 2.8, 2.0), sprung);
            yaw = Mth.lerp(sprung, yaw, e * 12);
            jaw += 30 * sprung * (1 - clasp);
         }
         if (reach > 0) {
            hand = mix(hand, at(e * 2.5, 1.25, 1.9), reach);
            yaw = Mth.lerp(reach, yaw, -e * 8);
            jaw += 34 * reach;
         }
         if (clasp > 0) {
            hand = mix(hand, at(e * 1.2, 1.2 + 1.95 * lifted, 2.15), clasp);
            yaw = Mth.lerp(clasp, yaw, -e * 42);
         }
         if (act == Floor12Mob.DUNK && !dead) {
            // it hangs by its tongs on the edge
            hand = at(e * 1.5, 2.62 + 0.04 * sin(t * 0.4F + e), 1.9);
            yaw = e * 12;
            pitch = 30;
         }
         if (out > 0) {
            hand = mix(hand, at(e * 1.5, 0.2, 1.3), out);
            yaw = Mth.lerp(out, yaw, e * 20);
         }
         float[] joint = knee(shoulder, hand, 1.55F, 1.6F, at(e, -0.25 + 1.2 * wide, -0.4));
         joint[1] = Math.max(0.25F, joint[1]);
         lay(p, "u" + q, shoulder, joint);
         lay(p, "f" + q, joint, hand);
         put(p, "t" + q, hand, pitch, yaw, act == Floor12Mob.DUNK && !dead ? 90 : 0);
         p.turn("j" + q + 0, 0, -jaw, 0).turn("j" + q + 1, 0, jaw, 0);
      }
      if (act == Floor12Burden.SHOVE && !dead && t > 2 && t < Floor12Burden.SHOVES + 2) {
         p.size("lane", 1, 1, Math.max(0.05F, ramp(t, 2, 14)));
      } else {
         p.hide("lane");
      }
   }

   // ---------------------------------------------------------------- the Tender, out of the ice

   private static void tender(float[] aim, boolean left, boolean holds, DeepArt.Pose p, float age, int act, float t, float dying) {
      boolean dead = dying > 0;
      float up = act == Floor12Tender.RISE ? ramp(t, 0, 13) : act == Floor12Tender.FOLD ? 1 - ramp(t, 3, 16) : 1, bow = 0, twist = 0, roll = 0, nod = 0, sink = 0;
      if (dead) {
         sink = ramp(dying, 0.3F, 1);
         bow = -34 * ramp(dying, 0.15F, 0.75F);
         nod = -12 * ramp(dying, 0.1F, 0.6F);
      }
      float breath = sin(age * 0.055F);
      int reaches = aim[0] >= 0 ? 1 : -1;
      boolean hand = act == Floor12Tender.HAND && !dead, smooth = act == Floor12Tender.SMOOTH && !dead, take = act == Floor12Tender.TAKE && !dead, slab = act == Floor12Tender.SLAB && !dead, held = act == Floor12Tender.HELD && !dead;
      int sweeps = left ? 1 : -1;
      float high = hand ? hold(t, 0, 11, 15, 20) : 0, down = hand ? hold(t, 15, 20, 38, 46) : 0, laid = smooth ? hold(t, 0, 12, 30, 41) : 0, sweep = smooth ? ramp(t, 22, 28) : 0;
      if (hand) {
         bow = -10 * high + 20 * down;
         twist = reaches * (14 * high - 8 * down);
      } else if (smooth) {
         twist = sweeps * (34 - 68 * sweep) * laid;
         bow = 12 * laid;
      } else if (slab) {
         // down to the rim, up over her cap, back, and all of her goes with the throw
         bow = 20 * hold(t, 0, 6, 8, 17) - 15 * hold(t, 12, 23, 25, 28) + 24 * hold(t, 25, 29.5F, 34, 48);
         nod = 9 * hold(t, 0, 6, 8, 15) - 6 * hold(t, 14, 22, 25, 28);
      } else if (take) {
         bow = 14 * ramp(t, 0, 12);
         nod = 8 * ramp(t, 0, 12);
         roll = -reaches * 7 * ramp(t, 0, 12);
      } else if (held) {
         float hold = hold(t, 0, 4, 48, 60);
         bow = 24 * hold + 1.5F * hold * sin(t * 1.3F);
         nod = 16 * hold;
      } else if (act == FloorMob.REEL && !dead) {
         float hit = reel(t);
         bow = -20 * hit;
         twist = 16 * hit;
         nod = -14 * hit;
      } else if (act == Floor12Tender.RISE) {
         bow = 26 * hold(t, 8, 13, 14, 18);
      }
      float y = -5.4F * (1 - up) - 6.5F * sink * sink;
      p.move("t0", 0, y + 0.05F * breath, 0).turn("t0", bow * 0.25F, twist * 0.2F, roll * 0.4F).turn("t1", bow * 0.35F, twist * 0.35F, roll * 0.3F + 1.2F * sin(age * 0.041F)).turn("t2", bow * 0.4F, twist * 0.45F, roll * 0.3F);
      p.turn("neck", -bow * 0.3F, 0, 0).turn("head", nod - bow * 0.4F + 1.5F * breath, -twist * 0.6F + 5 * sin(age * 0.027F), 7 * sin(age * 0.019F) + 4);
      // how far the shoulders have come with the body
      float fz = (float)Math.sin(Math.toRadians(bow)) * 2.2F, fy = y - (1 - (float)Math.cos(Math.toRadians(bow))) * 2.4F, a = (float)Math.toRadians(twist);
      float[] grip = null;
      if (slab) {
         grip = mix(at(1.05, 0.1, 2.3), at(1.05, 6.7, 0.2), ramp(t, 8, 20));
         grip[2] += 1.3F * hold(t, 8, 13, 14, 20);
         grip = mix(grip, at(1.25, 4.3, 3.7), ramp(t, 25, 29));
      }
      if (slab && t > 6 && t < Floor12Tender.THROWS) {
         float s = ramp(t, 6, 8);
         put(p, "slab", at(0, grip[1] + 0.34, grip[2] + 0.45), -12 * hold(t, 12, 23, 25, 28), 0, 3 * sin(t * 0.8F));
         p.size("slab", s, s, s);
      } else {
         p.hide("slab");
      }
      for (int e = -1; e <= 1; e += 2) {
         String q = e < 0 ? "R" : "L";
         for (int i = 0; i < 4; i++) {
            float sx = e * (i == 0 ? 0.92F : 0.86F), sy = i == 0 ? 2.8F : 2.35F - 0.55F * (i - 1);
            float[] shoulder = at(sx * Mth.cos(a), sy + fy, -sx * Mth.sin(a) + fz * sy / 3);
            float[] end;
            float pitch = 0, turned = 0, curl = 10 + 6 * sin(age * 0.06F + i + e);
            Float yawed = null;
            if (i == 0) {
               end = at(e * 2.35, 0.13, 2.0 + 0.06 * breath);
               yawed = e * 14.0F;
               if (act == Floor12Tender.RISE) {
                  // out of the hole first, flung up, and down flat on the ice
                  float flung = hold(t, 0, 4, 6, 11 + (e < 0 ? 2 : 0));
                  end = mix(end, at(e * 1.3, 4.6, 1.2), flung);
                  pitch = -70 * flung;
               } else if (act == Floor12Tender.FOLD) {
                  float slip = ramp(t, 8 + (e < 0 ? 3 : 0), 16);
                  end = mix(end, at(e * 0.8, -2.5, 0.6), slip);
                  pitch = -40 * slip;
               }
               if (hand && e == reaches) {
                  end = mix(end, at(e * 1.3, 7.4, 1.4), high);
                  end = mix(end, at(aim[0], 0.14, aim[2]), down);
                  pitch = -75 * high;
                  curl = 10 - 26 * high + 4 * down;
                  yawed = (float)Math.atan2(aim[0], aim[2]) * DEG;
               } else if (smooth && e == sweeps) {
                  double at = Math.toRadians(sweeps * (100 - 200 * sweep));
                  float far = 7.4F;
                  end = mix(end, at(Math.sin(at) * far, 0.16, Math.cos(at) * far), laid);
                  yawed = Mth.lerp(laid, e * 14.0F, (float)Math.toDegrees(at));
                  curl = -6;
               } else if (take && e == reaches) {
                  float slides = holds || t < 22 ? ramp(t, 0, 5) : 1 - ramp(t, 24, 40), shut = holds ? 1 : hold(t, 16, 18, 22, 28);
                  double d = Math.max(0.1, Math.hypot(aim[0], aim[2])), k = (d - (holds ? 0.9 : 0.6)) / d;
                  end = mix(end, at(aim[0] * k, holds ? 0.85 : 0.16, aim[2] * k), slides);
                  turned = 180 * slides;
                  curl = -8 + 84 * shut;
                  yawed = (float)Math.atan2(aim[0], aim[2]) * DEG;
               } else if (slab) {
                  float on = hold(t, 0, 6, 34, 49), over = ramp(t, 9, 19) * (1 - ramp(t, 26, 30));
                  end = mix(end, at(e * grip[0], grip[1], grip[2]), on);
                  yawed = e * 14.0F * (1 - on) - e * 10 * on;
                  // under it the palms are turned up; they follow the throw through, open
                  turned = 180 * hold(t, 8, 15, 27, 32);
                  pitch = -18 * over + 12 * hold(t, 26, 30, 34, 46);
                  curl = 10 + 16 * hold(t, 4, 7, 26, 28) - 14 * hold(t, 27, 30, 34, 46);
               } else if (held) {
                  end[0] += e * 0.5F;
                  end[2] += 0.5F;
                  curl = 26;
               }
               if (dead) {
                  // she lets go, one hand after the other
                  float go = ramp(dying, e < 0 ? 0.05F : 0.25F, e < 0 ? 0.5F : 0.7F);
                  end = mix(end, at(e * 1.6, 0.4 + 1.6 * go * (1 - go) * 4 - 7 * sink, 0.5), go);
                  pitch = -30 * go;
               }
            } else {
               end = switch (i) {
                  case 1 -> at(e * 0.2, 1.72 + fy + 0.03 * breath + (e < 0 ? 0.16 : 0), 0.72 + fz * 0.6);
                  case 2 -> at(e * (1.35 + 0.05 * breath), 0.62 + y, 0.85 + 0.1 * sin(age * 0.04F + e));
                  default -> at(e * (2.0 + 0.1 * sin(age * 0.05F)), 0.1 + y, -0.7 + 0.25 * sin(age * 0.045F + e * 2));
               };
               if (i == 1) {
                  yawed = -e * 80.0F;
               }
               if (dead) {
                  end = mix(end, at(e * (1.4 + 0.4 * i), 1.6 - 7 * sink, 1.2 - 0.6 * i), ramp(dying, 0.2F, 0.7F));
               }
            }
            float l = i == 0 ? 3.0F : 1.05F;
            float[] joint = knee(shoulder, end, l, l, i == 0 ? at(e * 0.75, 0.9 + high, -0.35) : at(e, i == 1 ? -0.4 : 0.35, -0.3));
            lay(p, "u" + q + i, shoulder, joint);
            put(p, "e" + q + i, joint, 0, 0, 0);
            lay(p, "f" + q + i, joint, end);
            float along = yawed != null ? yawed : (float)Math.atan2(end[0] - joint[0], end[2] - joint[2]) * DEG;
            put(p, "w" + q + i, end, pitch + (i > 0 ? 20 : 0), along, turned);
            p.turn("c" + q + i, curl, 0, 0).turn("h" + q + i, 0, 0, curl * 0.4F);
         }
      }
      if (!smooth || t < 1 || t > 29) {
         p.hide("fan");
      } else {
         float s = ramp(t, 1, 8);
         p.size("fan", 0.6F + 0.4F * s, 1, 0.6F + 0.4F * s);
      }
      if (!take || t > 19) {
         p.hide("path");
      } else {
         p.turn("path", 0, (float)Math.atan2(aim[0], aim[2]) * DEG, 0).size("path", 1, 1, Math.max(0.05F, ramp(t, 0, 10)));
      }
   }

   // ---------------------------------------------------------------- her length

   /** A place on her this far behind the head, in the shape's own blocks. */
   private interface Along {
      float[] at(float far);
   }

   private static void length(DeepArt.Pose p, Along her, float age, float roll, float face, float rush) {
      float[][] at = new float[15][];
      for (int i = 0; i < 15; i++) {
         at[i] = her.at(i * 2);
      }
      for (int i = -1; i < 13; i++) {
         float[] a = i < 0 ? at[0] : at[i], b = i < 0 ? at[1] : at[i + 1];
         float x = a[0] - b[0], y = a[1] - b[1], z = a[2] - b[2];
         String bone = i < 0 ? "head" : "b" + i;
         float wave = (0.16F + 0.14F * rush) * sin(age * 0.12F - i * 0.7F) * (i + 1) / 7;
         float[] mid = i < 0 ? a : mix(a, b, 0.5F);
         p.move(bone, mid[0], mid[1] + wave, mid[2] - (i < 0 ? 0 : -1 - i * 2)).turn(bone, -(float)Math.atan2(y, Math.hypot(x, z)) * DEG + (i < 0 ? face : 0), (float)Math.atan2(x, z) * DEG, i < 0 ? 0 : roll);
      }
      for (int i = 0; i < 4; i++) {
         for (int e = -1; e <= 1; e += 2) {
            String q = (e < 0 ? "R" : "L") + i;
            float swing = sin(age * 0.11F - i * 0.8F + (e < 0 ? 0.5F : 0));
            p.turn("a" + q, 0, e * (22 + 16 * swing * (1 - 0.6F * rush) + 40 * rush), e * (-14 + 10 * swing)).turn("d" + q, 0, e * (18 + 20 * sin(age * 0.11F - i * 0.8F - 0.9F) * (1 - 0.6F * rush)), e * -16).turn("p" + q, 0, e * 14 * swing, e * 12 * swing);
         }
      }
   }

   private static void swims(Floor12Tender she, DeepArt.Pose p, float partial, float age, int act, float t) {
      float yaw = Mth.rotLerp(partial, she.yBodyRotO, she.yBodyRot);
      Vec3 here = she.getPosition(partial);
      boolean knocks = act == Floor12Tender.KNOCK || act == Floor12Tender.WAIT;
      float still = act == Floor12Tender.COMES ? ramp(t, 150, 196) : knocks ? 1 : 0;
      length(p, far -> {
         Vec3 at = she.behind(far, partial).subtract(here);
         return own(at.x, at.y, at.z, yaw);
      }, age, 0, -62 * still, she.flag(Floor12Tender.RUSH) ? ramp(t, 60, 72) : 0);
      if (!knocks) {
         p.hide("ku").hide("kf").hide("kw");
         return;
      }
      // the open hand against the ice from below; then the knuckles
      float under = (float)(Floor12Ice.WORLD_Y - 1.17 - here.y), laid = act == Floor12Tender.WAIT ? 1 : ramp(t, 4, 14), pull = 0, fist = 0;
      if (act == Floor12Tender.KNOCK) {
         fist = hold(t, 14, 17, 48, 60);
         for (int k : Floor12Tender.KNOCKS) {
            pull += hold(t, k - 5, k - 2, k - 1.5F, k);
         }
      }
      float[] hand = at(0.75, Mth.lerp(laid, 0.2F, under) - 0.75F * pull - 0.12F * fist, 0.5), shoulder = at(0.8, -0.2, -1.4), joint = knee(shoulder, hand, 1.9F, 1.9F, at(1, -0.3, -0.4));
      lay(p, "ku", shoulder, joint);
      lay(p, "kf", joint, hand);
      put(p, "kw", hand, -8 - 40 * fist + 25 * pull, 12, 180);
      p.turn("cK", -4 + 95 * fist, 0, 0).turn("hK", 0, 0, 30 * fist);
   }

   /** Ways she passes far off, on the floor's own places. */
   private static final float[][][] WAYS = {{{-20, -95}, {-15, -50}, {0, -35}, {-6, -22}, {-30, -13}, {-85, -12}}, {{85, -6}, {45, -12}, {6, -10}, {-8, -30}, {-14, -95}}};

   private static float[] way(float[][] way, float s) {
      s = Math.max(0, s);
      for (int i = 1; i < way.length; i++) {
         float x = way[i][0] - way[i - 1][0], z = way[i][1] - way[i - 1][1], l = (float)Math.hypot(x, z);
         if (s <= l || i == way.length - 1) {
            return at(way[i - 1][0] + x * s / l, 0, way[i - 1][1] + z * s / l);
         }
         s -= l;
      }
      return at(0, 0, 0);
   }

   // ---------------------------------------------------------------- things

   @Override
   void pose(FloorProp prop, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int state, float since) {
      switch (shape) {
         case "hall" -> {
            for (int k = 0; k < 16; k++) {
               p.turn("lan" + k, 2.2F * sin(age * 0.021F + k * 1.9F), 0, 2.6F * sin(age * 0.017F + k * 2.7F));
            }
            p.turn("sling", 1.5F * sin(age * 0.019F), 14 * sin(age * 0.008F), 1.2F * sin(age * 0.023F)).turn("tongs", 0, 20 * sin(age * 0.011F), 3 * sin(age * 0.026F)).turn("key", 0, 0, 1.4F * sin(age * 0.031F));
         }
         case "lamp" -> {
            boolean bright = state == Floor12.LIT || state == Floor12.TURNED_UP;
            if (!bright) {
               p.hide("bright");
            }
            if (state != Floor12.NIGHT) {
               p.hide("night");
            }
            if (state != Floor12.SPARK) {
               p.hide("spark");
            }
            float flare = state == Floor12.TURNED_UP ? hold(since, 0, 4, 8, 30) : 0;
            if (flare > 0.02F) {
               p.size("flare", flare, 1, flare).turn("flare", 0, 6 * since, 0);
               p.size("bright", 1 + 0.35F * flare, 1 + 0.35F * flare, 1 + 0.35F * flare);
            } else {
               p.hide("flare");
            }
            float own = (float)prop.getZ();
            p.turn("lamp", 1.8F * sin(age * 0.018F + own), 0, 1.4F * sin(age * 0.015F + own * 2));
         }
         case "curtains" -> {
            for (int i = 0; i < 28; i++) {
               for (int k = 0; k < 3; k++) {
                  float w = sin(age * 0.035F - k * 0.9F + i * 1.7F), v = sin(age * 0.027F - k * 0.7F + i * 2.3F);
                  p.turn("c" + i + "_" + k, (4 + 3 * k) * w, 0, (5 + 3 * k) * v);
               }
            }
         }
         case "afloat" -> {
            for (int i = 0; i < 24; i++) {
               p.move("f" + i, 0, 0.12F * sin(age * 0.022F + i * 1.3F), 0).turn("f" + i, 7 * sin(age * 0.016F + i), 12 * sin(age * 0.007F + i * 2), 7 * sin(age * 0.019F + i * 1.7F));
            }
         }
         case "sheet" -> {
            float back = state == 0 ? 0 : ramp(since, 2, 34);
            p.turn("fold", 172 * back, 0, 0).move("fold", 0, 0.05F * back, 0);
         }
         case "pane" -> pane(p, state / 8, state % 8, age, since);
         case "line" -> {
            float l = state / 10.0F, cut = Math.min(l, l * age / Floor12Skimmer.RUN), gone = l * ramp(age, 205, 240);
            p.move("cut", 0, 0, gone).size("cut", 1, 1, Math.max(0.01F, cut - gone));
            for (int i = 0; i < 10; i++) {
               float at = l * (i + 0.5F) / 10;
               if (at < cut && at > gone) {
                  p.move("c" + i, 0, 0, at);
               } else {
                  p.hide("c" + i);
               }
            }
         }
         case "drop" -> {
            // it lets go late, and is there with the ring's end
            float fall = Math.clamp((age - 13) / 11, 0, 1), broke = ramp(age, 24, 30), melt = ramp(age, 34, 44);
            if (age < 24) {
               p.move("ice", 0, 13 * (1 - fall * fall), 0);
            } else {
               p.hide("ice");
            }
            for (int i = 0; i < 6; i++) {
               if (age < 24) {
                  p.hide("b" + i);
                  continue;
               }
               float a = i * 60 + 17 * state, x = sin(a / DEG), z = Mth.cos(a / DEG);
               p.move("b" + i, x * 0.8F * broke, 0.5F * hold(age, 24, 27, 28, 33), z * 0.8F * broke).turn("b" + i, 62 * broke, a, 0).size("b" + i, 1 - 0.95F * melt, 1 - 0.95F * melt, 1 - 0.95F * melt);
            }
         }
         case "hung" -> {
            // the others drip. This one does not, and it turns after whoever is below
            for (int i = 0; i < 3; i++) {
               p.hide("t" + i).hide("k" + i).hide("l" + i);
            }
            Vec3 eye = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
            double x = eye.x - prop.getX(), z = eye.z - prop.getZ();
            if (Math.hypot(x, z) < 30) {
               p.turn("cone", 0, (float)Math.atan2(x, z) * DEG, 0);
            }
            p.turn("tip", 0, 0, 0);
         }
         case "burden" -> burden(state, false, 0, p, age, FloorMob.REST, 0, 0, 0, 1);
         case "print" -> {
            float s = ramp(age, 0, 3);
            p.size("root", s, 1, s);
         }
         case "hand" -> {
            // no knock from this one: it only waves
            float up = ramp(age, 2, 14) * (1 - ramp(age, 78, 91)), y = -3.2F * (1 - up);
            put(p, "wrist", at(0, y, 0), -6, 24 * sin(age * 0.24F) * up, 180);
            lay(p, "arm", at(0.4, y - 2.8, -2.6), at(0, y, 0));
            p.turn("c", 8 * sin(age * 0.24F + 1), 0, 0);
         }
         case "below" -> below(p, age, state);
         default -> {
         }
      }
   }

   private static void below(DeepArt.Pose p, float age, int state) {
      p.hide("ku").hide("kf").hide("kw");
      if (state < Floor12.SINKS) {
         float[][] way = WAYS[state == 2 ? 1 : 0];
         float on = age * 0.7F;
         length(p, far -> {
            // round the corners: the middle of what lies before and behind
            float[] sum = at(0, 0, 0);
            for (int k = -3; k <= 3; k++) {
               float[] one = way(way, on - far + 26 + k * 2.2F);
               sum[0] += one[0] / 7;
               sum[2] += one[2] / 7;
            }
            sum[1] = -5.2F + 0.35F * sin((on - far) * 0.12F);
            return sum;
         }, age, 0, 0, 0);
         return;
      }
      int from = state - Floor12.SINKS;
      float sx = from / 1000 - 80, sz = from % 1000 - 80;
      // on her back, slowly, all her length along the red
      float turn = ramp(age, 10, 90);
      length(p, far -> {
         float down = ramp(age, far * 1.6F, 150 + far * 1.6F);
         down = down * down * (3 - 2 * down);
         float[] there = at(0.45 * sin(far * 0.33F), 0.72 - far * 0.012, far), hangs = at(sx, 13.4 - far * 0.42, sz + far * 0.72);
         float[] one = mix(hangs, there, down);
         one[0] += 0.8F * sin(age * 0.03F + far * 0.15F) * (1 - down);
         return one;
      }, age * (1 - 0.85F * ramp(age, 150, 220)), 180 * turn, -78 * turn, 0);
   }

   /** A pane of ice in one of its steps, along its true edge ({@link Floor12Ice#sides}). */
   private static void pane(DeepArt.Pose p, int pane, int step, float age, float since) {
      int mx = Floor12Ice.midX(pane), mz = Floor12Ice.midZ(pane);
      int[][] sides = Floor12Ice.sides(pane);
      int[] cells = Floor12Ice.cells(pane);
      boolean cracked = step == Floor12Ice.CRACKED, going = step == Floor12Ice.GOING, open = step == Floor12Ice.OPEN, healing = step == Floor12Ice.HEALING;
      // the star: crooked arms, out to where the pane ends
      float reach = cracked ? 0.75F * ramp(since, 0, 7) : going ? 0.75F + 0.25F * ramp(since, 0, 12) : step == Floor12Ice.CLOSING ? 0.75F * (1 - ramp(since, 0, 18)) : 0;
      if (reach < 0.03F) {
         p.hide("star");
      }
      for (int a = 0; a < 7; a++) {
         double angle = Math.PI * 2 * (a + 0.5 * noise(pane, a)) / 7;
         float edge = 0.8F;
         while (edge < 4.2F && Math.abs(mx) < 80 && inside(pane, mx + Math.sin(angle) * edge, mz + Math.cos(angle) * edge)) {
            edge += 0.3F;
         }
         float[] last = at(0, 0, 0);
         for (int k = 0; k < 4; k++) {
            String bone = "a" + a + k;
            float want = edge * (k + 1) / 4, got = Math.min(want, edge * reach), from = edge * k / 4;
            if (got <= from + 0.02F) {
               p.hide(bone);
               continue;
            }
            double bend = angle + (noise(pane + 31 * k, a) - 0.5) * 0.55;
            float[] to = at(Math.sin(bend) * want, 0, Math.cos(bend) * want), end = mix(last, to, (got - from) / (want - from));
            lay(p, bone, last, end);
            last = to;
         }
      }
      for (int i = 0; i < Floor12Ice.MOST_SIDES; i++) {
         boolean there = i < sides.length;
         float x = there ? sides[i][0] - mx + sides[i][2] * 0.5F : 0, z = there ? sides[i][1] - mz + sides[i][3] * 0.5F : 0, yaw = there && sides[i][2] != 0 ? 90 * sides[i][2] : there && sides[i][3] < 0 ? 180 : 0;
         if (there && going) {
            // orange, plain and broad: thirty ticks, always
            float beat = 1 + 0.35F * sin(since * 0.9F), s = ramp(since, 0, 3);
            put(p, "e" + i, at(x, 0.005 + 0.0006 * i, z), 0, yaw, 0);
            p.size("e" + i, 1, s * (1 + 1.2F * ramp(since, 0, 30)), s * beat);
         } else {
            p.hide("e" + i);
         }
         if (there && (open || healing)) {
            float n = noise(pane, i + 9), rise = healing ? 1 - ramp(since, 4, 22) : ramp(since, 0, 5), jolt = open ? 14 * hold(since, 2, 4, 5, 11) : 0;
            put(p, "r" + i, at(x - sides[i][2] * 0.06, -0.55 * (1 - rise) + 0.0007 * i, z - sides[i][3] * 0.06), (12 + 26 * n) * rise + jolt, yaw + 16 * (noise(pane, i + 70) - 0.5F), 14 * (noise(pane, i + 130) - 0.5F));
         } else {
            p.hide("r" + i);
         }
      }
      for (int i = 0; i < Floor12Ice.MOST_CELLS; i++) {
         if (i < cells.length && (open || healing)) {
            p.move("w" + i, Floor12Ice.cellX(cells[i]) - mx, 0.03F * sin(age * 0.08F), Floor12Ice.cellZ(cells[i]) - mz);
         } else {
            p.hide("w" + i);
         }
      }
      for (int i = 0; i < 3; i++) {
         float f = (since * 0.022F + i / 3.0F) % 1, s = (0.4F + 2.0F * f) * (open ? 1 : 0);
         if (s < 0.1F) {
            p.hide("q" + i);
         } else {
            p.size("q" + i, s, 1, s).move("q" + i, 0, 0.03F * sin(age * 0.08F) + 0.01F * i, 0);
         }
      }
   }

   private static boolean inside(int pane, double x, double z) {
      int cx = (int)Math.round(x), cz = (int)Math.round(z);
      for (int c : Floor12Ice.cells(pane)) {
         if (Floor12Ice.cellX(c) == cx && Floor12Ice.cellZ(c) == cz) {
            return true;
         }
      }
      return false;
   }

   private static float noise(int a, int b) {
      int h = a * 374761393 + b * 668265263;
      h = (h ^ h >>> 13) * 1274126177;
      return ((h ^ h >>> 16) & 0xFFFF) / 65536.0F;
   }
}
