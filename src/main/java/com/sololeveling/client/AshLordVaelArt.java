package com.sololeveling.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.sololeveling.AshLordVael.Lord;
import com.sololeveling.FloorMob;
import com.sololeveling.FloorProp;
import com.sololeveling.GateLord;
import net.minecraft.util.Mth;

/** How Vael moves ({@link com.sololeveling.AshLordVael}): a ray's slow stroke, run out from the shoulder to the tip; a tail and a cloth that follow late. */
final class AshLordVaelArt extends FloorArt {
   private static final int WING = 4, TAIL = 9, CLOTH = 9;
   /** How deep it swims (in the shape's blocks): only the fin is out; and so deep that nothing is. */
   private static final float SWIMS = 1.06F, GONE = 2.9F;

   @Override
   void pose(FloorMob mob, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int act, float t, float walk, float step, float dying) {
      boolean glides = mob.form() > 1;
      float low = glides ? 0 : SWIMS, pitch = 0, roll = 0, spin = 0, jaw = 0, head = 0, fold = 0, lift = 0;
      float beat = glides ? 20 : 7, pace = glides ? 0.17F : 0.12F, droop = 0;
      float whip = 5, wag = 0.13F, raise = 0, sweep = 0;
      float fly = glides ? 9 : 4, up = 0, fin = 0;
      float turn = Mth.wrapDegrees(mob.yBodyRot - mob.yBodyRotO);
      roll += Mth.clamp(turn * (glides ? 4.5F : 1.5F), -28, 28);
      sweep += Mth.clamp(-turn * 1.6F, -9, 9);
      if (act == FloorMob.SLEEP) {
         low = SWIMS + 0.1F + 0.06F * sin(age * 0.05F);
         beat = 3;
      } else if (act == FloorMob.WAKE) {
         float leap = hold(t, 18, 28, 30, 42);
         low = SWIMS + (GONE - SWIMS) * hold(t, 0, 12, 16, 22) - (SWIMS + 1.7F) * leap - SWIMS * hold(t, 34, 41, 50, 60);
         pitch = -58 * hold(t, 16, 22, 26, 36) + 24 * hold(t, 32, 38, 42, 48);
         jaw = 22 * hold(t, 18, 24, 34, 42);
         beat = 26 * hold(t, 18, 24, 48, 56) + 5;
         pace = 0.3F;
         raise = 10 * leap;
         up = 14 * leap;
         fly = 13;
      } else if (act == GateLord.TURN) {
         float out = hold(t, 10, 22, 60, 72);
         low = SWIMS * (1 - ramp(t, 8, 18)) - 0.9F * hold(t, 12, 24, 44, 62);
         pitch = -50 * hold(t, 12, 22, 30, 42);
         spin = 360 * ramp(t, 26, 48);
         jaw = 26 * hold(t, 14, 22, 40, 54);
         beat = 14 + 18 * out;
         pace = 0.32F;
         up = 34 * hold(t, 26, 36, 50, 66);
         fly = 9 + 12 * out;
         raise = 9 * hold(t, 14, 24, 44, 60);
      } else if (act == FloorMob.REEL) {
         low = glides ? -0.05F : 0.25F;
         roll += 16 * sin(t * 1.1F) * (1 - ramp(t, 4, 18));
         pitch = -14 * hold(t, 0, 3, 8, 16);
         beat = 5;
      } else if (act == Lord.FIN) {
         float dash = hold(t, Lord.FIN_GOES - 3, Lord.FIN_GOES, Lord.FIN_STOPS - 3, Lord.FIN_STOPS + 3), lies = hold(t, Lord.FIN_STOPS, Lord.FIN_STOPS + 6, Lord.FIN_ENDS - 14, Lord.FIN_ENDS);
         low = SWIMS - 0.34F * hold(t, 0, 10, Lord.FIN_STOPS, Lord.FIN_STOPS + 6) - 0.3F * dash - (SWIMS - 0.04F) * lies;
         fin = 13 * hold(t, 4, 12, Lord.FIN_GOES - 4, Lord.FIN_GOES) - 15 * dash;
         roll += 5 * sin(t * 1.6F) * hold(t, 3, 8, 16, Lord.FIN_GOES);
         whip = 5 + 12 * dash;
         wag = 0.13F + 0.4F * dash;
         beat = 5 + 8 * lies;
         droop = 5 * lies;
         jaw = 8 * lies * (0.5F + 0.5F * sin(t * 0.3F));
      } else if (act == Lord.BREACH) {
         float lies = hold(t, Lord.LANDS, Lord.LANDS + 3, Lord.BREACH_ENDS - 14, Lord.BREACH_ENDS), air = hold(t, Lord.LEAPS - 1, Lord.LEAPS + 2, Lord.LANDS - 1, Lord.LANDS + 1);
         float way = Mth.clamp((t - Lord.LEAPS) / (Lord.LANDS - Lord.LEAPS), 0, 1);
         if (glides) {
            pitch = -20 * hold(t, 4, 14, Lord.LEAPS - 8, Lord.LEAPS) + 62 * hold(t, Lord.LEAPS - 2, Lord.LEAPS + 6, Lord.LANDS - 2, Lord.LANDS + 2);
            low = 0.12F * lies;
            fold = 24 * hold(t, Lord.LEAPS, Lord.LEAPS + 6, Lord.LANDS - 4, Lord.LANDS);
         } else {
            low = t < Lord.LEAPS ? SWIMS + (GONE - SWIMS) * hold(t, 0, Lord.SINKS, Lord.LEAPS - 3, Lord.LEAPS) : t < Lord.LANDS ? 0.25F * (1 - ramp(t, Lord.LEAPS, Lord.LEAPS + 4)) : 0.05F + (SWIMS - 0.05F) * ramp(t, Lord.BREACH_ENDS - 14, Lord.BREACH_ENDS);
            pitch = air * (-62 + 122 * way);
         }
         beat = 6 + 30 * air + 4 * lies;
         pace = 0.17F + 0.12F * air;
         if (air > 0.5F && way > 0.72F) {
            lift = 20 * ramp(way, 0.72F, 0.95F);
         }
         droop = 7 * lies;
         raise = 7 * air * (1 - way) - 5 * air * way;
         up = 16 * air;
         fly = 6 + 7 * air;
         jaw = 24 * air * way + 7 * lies * (0.5F + 0.5F * sin(t * 0.3F));
      } else if (act == Lord.LASH) {
         float lies = hold(t, 0, 10, Lord.LASH_ENDS - 14, Lord.LASH_ENDS);
         low = (glides ? 0.05F : SWIMS) * (1 - lies) + 0.02F;
         float back = hold(t, 5, Lord.LASH_1 - 5, Lord.LASH_1 - 4, Lord.LASH_1), first = ramp(t, Lord.LASH_1 - 5, Lord.LASH_1 + 2), second = ramp(t, Lord.LASH_2 - 6, Lord.LASH_2 + 2), rest = ramp(t, Lord.LASH_2 + 6, Lord.LASH_2 + 24);
         sweep = (17 * ramp(t, 4, 13) - 34 * first + 34 * second) * (1 - rest) + 0.01F * back;
         raise = 9 * hold(t, 3, 12, Lord.LASH_1 - 3, Lord.LASH_1 + 1) + 9 * hold(t, Lord.LASH_1 + 5, Lord.LASH_2 - 8, Lord.LASH_2 - 4, Lord.LASH_2 + 1);
         whip = 2 + 3 * rest;
         roll += (9 * ramp(t, 4, 13) - 18 * first + 18 * second) * (1 - rest);
         pitch = -7 * hold(t, 3, 12, Lord.LASH_2, Lord.LASH_2 + 12);
         beat = 5;
         droop = 5 * lies;
      } else if (act == Lord.UNDERTOW) {
         float in = hold(t, 0, 16, Lord.BITES, Lord.BITES + 6), lies = hold(t, 8, 18, Lord.UNDERTOW_ENDS - 14, Lord.UNDERTOW_ENDS), bite = hold(t, Lord.BITES - 7, Lord.BITES - 2, Lord.BITES, Lord.BITES + 5);
         low = SWIMS * (1 - lies) + 0.32F * in * lies - 0.75F * bite;
         spin = t < Lord.PULLS ? 0 : t < Lord.BITES ? (t - Lord.PULLS) * (t - Lord.PULLS) * 0.3F : 0; // three whole turns
         lift = 13 * in - 20 * bite;
         jaw = 18 * in;
         beat = 3 + 5 * lies;
         sweep = 12 * in;
         whip = 2;
         pitch = -34 * bite;
         droop = 7 * hold(t, Lord.BITES + 2, Lord.BITES + 10, Lord.UNDERTOW_ENDS - 14, Lord.UNDERTOW_ENDS);
      } else if (act == Lord.SPIT) {
         float rears = hold(t, 0, 12, Lord.SPIT_1 + 2 * Lord.SPIT_EACH + 6, Lord.SPIT_ENDS - 8), kick = 0;
         for (int i = 0; i < 3; i++) {
            float at = Lord.SPIT_1 + Lord.SPIT_EACH * i;
            kick += hold(t, at - 2, at, at + 1, at + 8);
         }
         low = (glides ? 0 : SWIMS - 0.95F * rears);
         pitch = -24 * rears + 13 * kick;
         jaw = 8 * rears + 20 * kick;
         head = -10 * rears + 12 * kick;
         beat = 8;
      } else if (act == Lord.STRANDED) {
         float fit = hold(t % 16, 5, 7, 9, 13) * (1 - ramp(t, 62, 68)), drag = hold(t, 64, 70, 76, 80);
         low = 0.03F + (glides ? 0 : SWIMS - 0.03F) * ramp(t, 72, 80);
         lift = 34 * fit;
         roll = 13 * sin(t * 0.39F) * (1 - ramp(t, 58, 66));
         pitch = -9 * fit;
         raise = 13 * fit;
         sweep = 8 * sin(t * 0.2F);
         droop = 9 * (1 - fit) * (1 - drag);
         beat = 14 * drag;
         pace = 0.6F;
         jaw = 16 * (0.5F + 0.5F * sin(t * 0.45F));
      } else if (act == Lord.JARRED) {
         float lies = hold(t, 0, 5, Lord.JARRED_ENDS - 12, Lord.JARRED_ENDS);
         low = glides ? 0.05F * lies : SWIMS * (1 - lies) + 0.05F;
         roll = 26 * hold(t, 0, 6, 16, 30) + 5 * sin(t * 0.8F) * lies;
         pitch = 12 * hold(t, 0, 4, 10, 24);
         jaw = 14 * lies;
         droop = 9 * lies;
         beat = 4;
      } else if (act == Lord.CLOAK) {
         float shake = hold(t, 4, 12, Lord.DROPS - 2, Lord.DROPS + 3);
         pitch = -12 * hold(t, 0, 8, 14, 20) + 16 * hold(t, Lord.DROPS - 3, Lord.DROPS + 2, Lord.DROPS + 6, Lord.DROPS + 16);
         head = 14 * shake;
         jaw = 28 * hold(t, Lord.DROPS - 4, Lord.DROPS, Lord.DROPS + 6, Lord.DROPS + 14);
         up = 20 * shake;
         fly = 9 + 10 * shake;
         beat = 26;
         pace = 0.26F;
      } else if (act == Lord.SKIM) {
         int pass = (int)(t / Lord.PASS);
         float s = t % Lord.PASS, lies = hold(t, Lord.PASS * Lord.PASSES, Lord.PASS * Lord.PASSES + 8, Lord.SKIM_ENDS - 14, Lord.SKIM_ENDS);
         if (pass < Lord.PASSES) {
            float dash = hold(s, Lord.PASS_GOES - 2, Lord.PASS_GOES + 2, Lord.PASS - 5, Lord.PASS), wait = hold(s, 8, 13, Lord.PASS_GOES - 3, Lord.PASS_GOES + 1);
            boolean high = pass % 2 == 1;
            // low: flat over the ash with its wings out; high: they arch over whoever stays down
            low = high ? 0 : 0.42F * ramp(s, 2, 12) * (pass == 0 ? 1 : 1);
            pitch = (high ? -10 : 5) * wait + (high ? 0 : 3) * dash;
            beat = 18 * (1 - dash) * (1 - wait) + 3;
            lift = high ? 16 * Math.max(wait, dash) : 4 * wait;
            sweep += 4 * sin(s * 0.9F) * dash;
            up = 9 * dash;
            fly = 9 + 6 * dash;
            jaw = 10 * wait;
         } else {
            low = 0.1F * lies;
            beat = 6 + 12 * (1 - lies);
            droop = 8 * lies;
            jaw = 9 * lies * (0.5F + 0.5F * sin(t * 0.3F));
         }
      } else if (!glides) {
         low = SWIMS + 0.05F * sin(age * 0.09F);
      } else {
         low = 0.07F * sin(age * 0.085F + 1);
      }
      boolean under = !glides && low > 0.5F;
      if (dying > 0) {
         float falls = ramp(dying, 0, 0.14F), still = ramp(dying, 0.1F, 0.4F), sinks = ramp(dying, 0.64F, 1);
         low = Mth.lerp(falls, low, 0.05F) + 2.8F * sinks;
         pitch = 7 * hold(dying, 0, 0.1F, 0.16F, 0.3F);
         roll = 11 * hold(dying, 0.02F, 0.1F, 0.2F, 0.4F);
         spin = lift = fold = head = 0;
         jaw = 9 * (1 - still);
         beat = 12 * (1 - still);
         droop = 11 * still;
         whip *= 1 - still;
         sweep = 6 * still;
         raise = -1 * still;
         up = 9 * hold(dying, 0, 0.1F, 0.14F, 0.45F);
         fly = 1 + 8 * (1 - still);
         under = false;
         if (dying > 0.42F) {
            p.mode("light", dying % 0.04F < 0.02F && dying < 0.56F ? 0 : 1);
         }
      }
      p.turn("body", pitch, spin, roll).move("body", 0, -low, 0);
      p.turn("fin", 0, 0, 2.5F * sin(age * 0.11F)).turn("tip", fin * 0.5F, 0, 5 * sin(age * 0.11F - 0.9F));
      p.turn("fin", fin, 0, 0);
      p.turn("head", head, -sweep * 0.5F, 0).turn("jaw", jaw, 0, 0);
      p.turn("lobeL", 4 * sin(age * 0.1F), -5 - jaw * 0.4F, 0).turn("lobeR", 4 * sin(age * 0.1F + 0.7F), 5 + jaw * 0.4F, 0);
      float glow = 1 + 0.12F * sin(age * 0.14F) + jaw * 0.012F;
      p.size("light", glow, glow, glow);
      float curl = 0;
      for (int k = 0; k < WING; k++) {
         // the stroke runs outwards: each joint a little later and a little wider than the last
         float a = sin(age * pace * 1.6F - k * 0.75F) * beat * (0.38F + 0.17F * k) + lift * (0.25F + 0.25F * k) - droop * (k == 0 ? 0.55F : 0.75F) - curl;
         float back = fold * (0.4F + 0.2F * k), twist = -0.35F * beat * Mth.cos(age * pace * 1.6F - k * 0.75F) * 0.5F;
         p.turn("wingR" + k, twist, back, a).turn("wingL" + k, twist, -back, -a);
      }
      for (int i = 0; i < TAIL; i++) {
         float late = age * wag - i * 0.55F;
         p.turn("tail" + i, raise * (i < 5 ? 1 : -0.35F) + 1.6F * sin(late * 0.8F) - pitch * 0.055F, sweep * (0.75F + 0.055F * i) + whip * sin(late) * (0.35F + 0.1F * i), 0);
      }
      boolean bare = mob.flag(Lord.BARE);
      if (bare) {
         p.hide("pall");
      }
      if (under) {
         // what it holds drags after it over the ash
         p.move("pall", 0, 0.3F, 0);
      }
      for (int i = 0; i < CLOTH; i++) {
         float late = age * (glides ? 0.22F : 0.15F) - i * 0.72F;
         float rise = up * (i < 3 ? 0.8F : i < 6 ? 0.1F : -0.45F) + fly * sin(late) * (0.25F + 0.09F * i) - pitch * 0.08F;
         p.turn("cloth" + i, under ? (i % 2 == 0 ? 3.5F : -3.5F) * sin(late * 0.5F) - (i == 5 ? 3 : 0) : rise + (dying > 0 ? (i == 0 ? -4 : i == 2 ? -3 : 0) : glides && i == 0 ? 7 : 0), sweep * 0.25F + fly * 0.35F * sin(late * 0.6F + 1), fly * 0.5F * sin(late * 0.8F + 2));
      }
      if (under && low < 1.7F) {
         float swell = 0.92F + 0.08F * sin(age * 0.3F);
         p.size("mound", 1, swell, 1);
      } else {
         p.hide("mound");
      }
   }

   @Override
   void pose(FloorProp prop, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int state, float since) {
      switch (shape) {
         case "pall" -> {
            if (state == 0) {
               // let go eight blocks up: it opens, and comes down on them
               float fall = Mth.clamp(since / (Lord.FALLS - Lord.DROPS), 0, 1), open = ramp(since, 0, 9);
               p.move("cloak", 0, 5.2F * (1 - fall * fall), 0).size("cloak", 0.45F + 0.55F * open, 1.3F - 0.3F * fall, 0.45F + 0.55F * open);
               p.turn("cloak", 9 * sin(since * 0.5F) * (1 - fall), 40 * (1 - fall), 9 * sin(since * 0.4F + 1) * (1 - fall));
            } else if (state == 1 || state == 2) {
               float hit = state == 2 ? hold(since, 0, 2, 3, 10) : 0;
               float s = 1 + 0.035F * sin(age * 0.8F) + 0.12F * hit;
               p.size("cloak", 1 + 0.05F * sin(age * 0.55F) + 0.1F * hit, s, 1 + 0.05F * sin(age * 0.7F + 1) + 0.1F * hit);
            } else {
               float off = ramp(since, 0, 6), small = 1 - 0.82F * ramp(since, 4, 24);
               p.move("cloak", 0, 1.5F * off, 0).size("cloak", small, small * 0.6F, small).turn("cloak", 24 * sin(since * 0.6F) * off, since * 14, 0);
            }
         }
         case "cloud" -> {
            float grow = ramp(since, 0, 8);
            for (int i = 0; i < 3; i++) {
               float s = grow * (1 + 0.1F * sin(age * 0.2F + i * 2));
               p.turn("puff" + i, 14 * sin(age * 0.06F + i), age * (i == 1 ? -5 : 4 + i), 0).size("puff" + i, s, s, s);
            }
         }
         case "lane", "high" -> {
            float grow = ramp(since, 0, 7);
            // as long as it was told, whatever its size
            p.size("lane", 0.4F + 0.6F * grow, 1 / Math.max(1, prop.size()) * (shape.equals("high") ? 1 : 1), Math.max(0.1F, state * grow / prop.size()));
         }
         case "ring", "veil" -> {
            float part = state <= 0 ? 1 : Mth.clamp(since / state, 0, 1);
            p.size("ring", 1, 1 / prop.size(), 1).size("inner", Math.max(0.04F, part), 1 / prop.size(), Math.max(0.04F, part)).turn("inner", 0, age * 3, 0);
         }
         case "fan" -> {
            float grow = 0.4F + 0.6F * ramp(since, 0, 6);
            p.size("fan", grow, 1, grow);
         }
         default -> {
         }
      }
   }
}
