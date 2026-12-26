package com.sololeveling.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.sololeveling.Floor06Machines;
import com.sololeveling.Floor06Machines.Bellows;
import com.sololeveling.Floor06Machines.Governor;
import com.sololeveling.Floor06Machines.Spigot;
import com.sololeveling.Floor06Machines.Turncock;
import com.sololeveling.Floor06Pump;
import com.sololeveling.FloorMob;
import com.sololeveling.FloorProp;
import com.sololeveling.Fx;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import org.joml.Vector3f;

/**
 * Floor 6 alive (docs/floors/06-pump-house.md). The hall's fittings are told each lub by the server's clock
 * ({@link Floor06Pump}); the machines, the light and the lamps take the beat from what the hall was told last.
 */
final class Floor06Art extends FloorArt {
   /** What the hall was told, and the moment of that lub on this side. */
   private static int told;
   private static double lubAt;
   private static long moted;
   /** The wheel on the Main's collar, which only the Governor turns: degrees. */
   private static float great;

   // ---------------------------------------------------------------- the beat

   private static double now(float partial) {
      Minecraft mc = Minecraft.getInstance();
      return mc.level == null ? 0 : mc.level.getGameTime() + (double)partial;
   }

   private static int mode() {
      return Floor06Pump.mode(told);
   }

   private static float period() {
      return mode() == Floor06Pump.WILD ? Floor06Pump.WILD_BEAT : Floor06Pump.BEAT[Floor06Pump.step(told)];
   }

   private static float dub() {
      return mode() == Floor06Pump.WILD ? 4 : Floor06Pump.DUB[Floor06Pump.step(told)];
   }

   /** Ticks since the last lub. It never runs past a beat, except while the engine is stuck. */
   private static float since(float partial) {
      double past = Math.max(0, now(partial) - lubAt);
      return (float)(mode() == Floor06Pump.STILL ? past : past > period() + 6 ? past % period() : Math.min(past, period()));
   }

   /** Beats gone by, of four, with the part of this one. Over four beats it comes round without a jump. */
   private static float turns(float partial) {
      float s = since(partial), part = mode() == Floor06Pump.STILL ? 1 - (float)Math.exp(-s / 9) : Math.min(1, s / period());
      return Floor06Pump.count(told) + part;
   }

   /** How the beam leans: 1 with the west plunger down, -1 with the east. */
   private static float lean(float partial) {
      float s = since(partial);
      if (mode() == Floor06Pump.STILL) {
         // it catches half way, and strains
         float shake = 0.05F * sin(s * 2.2F) * (1 - ramp(s, 8, 40));
         return -0.8F + 1.15F * ramp(s, 0, 3) + shake;
      }
      float quick = mode() == Floor06Pump.WILD ? 3 : 5, d = dub();
      float west = ramp(s, 0, quick), east = ramp(s, d, d + quick), back = ramp(s, d + quick, Math.max(d + quick + 1, period()));
      return -0.8F + 1.8F * west - 2.0F * east + 0.2F * back * east + 0.1F * hold(s, quick - 1, quick, quick, quick + 4) * (1 - east);
   }

   /** How full the glass is: it drains while the engine is stuck and fills when it is taken up again. */
   private static float full(float partial, float from, float to) {
      return switch (mode()) {
         case Floor06Pump.STILL -> 1 - ramp(since(partial), from, to);
         case Floor06Pump.AGAIN -> ramp(since(partial), 2, 36);
         default -> 1;
      };
   }

   /** How far the machines' valves stand open. */
   private static float open(FloorMob mob, float partial) {
      if (mob.flag(Floor06Machines.GAPING)) {
         return 1.0F;
      }
      return mode() == Floor06Pump.STILL ? 0 : hold(since(partial), 0, 1.5F, Floor06Pump.OPEN - 1, Floor06Pump.OPEN + 2);
   }

   /**
    * Moves a slug of fluid ({@code Floor06Pipe.slug}) along its straight tube, for any floor: {@code t} goes from 0 at
    * the start to 1 at the end, {@code dx, dy, dz} is the tube's length in blocks. It melts in and out at the ends.
    */
   static void flow(DeepArt.Pose p, String bone, float t, float dx, float dy, float dz) {
      t -= Mth.floor(t);
      float seen = hold(t, 0.0F, 0.06F, 0.94F, 1.0F);
      if (seen < 0.05F) {
         p.hide(bone);
         return;
      }
      p.move(bone, dx * t, dy * t, dz * t).size(bone, 0.6F + 0.4F * seen, 0.6F + 0.4F * seen, 0.6F + 0.4F * seen);
   }

   // ---------------------------------------------------------------- the hall

   @Override
   void pose(FloorProp prop, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int state, float since) {
      if (shape.equals("wheel")) {
         wheel(p, state, since);
         return;
      }
      if (shape.equals("disc")) {
         // a thrown wheel: its state is how steeply it flies
         float far = since * Turncock.FLIES;
         p.move("disc", 0, far * (state - 1000) / 200.0F, far).turn("disc", 7, since * 49, 0);
         return;
      }
      if (!shape.equals("hall")) {
         return;
      }
      told = state;
      lubAt = now(partial) - since;
      float s = since(partial), lean = lean(partial), turns = turns(partial), beat = period(), d = dub();
      int mode = mode(), count = Floor06Pump.count(state), step = Floor06Pump.step(state);
      boolean still = mode == Floor06Pump.STILL;

      // the engine
      p.turn("beam", 0, 0, 6 * lean);
      for (int k = -1; k <= 1; k += 2) {
         String side = k < 0 ? "W" : "E";
         float down = k * lean * 3.35F;
         p.move("plu" + side, 0, down, 0);
         p.size("flu" + side, 1, (13.4F + down) / 13.4F, 1);
         // a jolt of the lid at its own stroke, bubbles torn off the walls after it
         float own = k < 0 ? s : s - d;
         p.move("lid" + side, 0, still ? 0 : 0.09F * hold(own, 0, 2, 2, 8), 0);
         for (int i = 0; i < 4; i++) {
            float u = age / 58 + i * 0.25F + (k < 0 ? 0 : 0.13F);
            u -= Mth.floor(u);
            float room = 9.2F + down;
            p.move("bub" + side + i, 0, u * room, 0).turn("bub" + side + i, 0, i * 77 + age * 0.3F, 0);
            if (still || u > 0.97F) {
               p.hide("bub" + side + i);
            }
         }
         // rings run out over the tank from each stroke
         for (int i = 0; i < 3; i++) {
            float u = still ? 1 : (own < 0 ? own + beat : own) / beat - i * 0.13F;
            if (u <= 0 || u >= 1) {
               p.hide("rip" + side + i);
            } else {
               float wide = 0.82F + 1.45F * (1 - (1 - u) * (1 - u));
               p.size("rip" + side + i, wide, 1, wide).move("rip" + side + i, 0, 0.16F * sin(u * Mth.PI) - 0.05F * u, 0);
            }
         }
         // the lake turns, the upper streaks quicker than the lower
         p.turn("swirl" + side + 0, 0, k * age * 0.05F, 0).turn("swirl" + side + 1, 0, k * age * 0.11F, 0);
         // the violet climbs from here, and only here
         float up = (own < 0 ? own + beat : own) / beat;
         if (still) {
            p.hide("up" + side);
         } else {
            flow(p, "up" + side, up, 0, 0.4F, -31.2F);
         }
         if (full(partial, 14, 34) < 0.5F) {
            p.mode("riser" + side, 1);
         }
         p.turn("fly" + side, 90 * turns, 0, 0);
         // the gears over the gate step on, tooth by tooth, one against the other
         p.turn("cog" + side, 0, 0, k * 90 * (count + (still ? 1 : ramp(s, 0, Math.min(7, beat * 0.7F)))));
         float needle = -40 + 26 * step + (still ? -70 * ramp(s, 0, 20) : 38 * hold(own, 0, 2, 3, 14));
         p.turn("needle" + side, 0, 0, -needle);
      }

      // what they carry up and what falls
      float head = full(partial, 8, 40), low = full(partial, 28, 84);
      p.size("head", 1, Math.max(0.03F, head), 1).move("head", 0, -1.35F * (1 - head), 0).turn("head", 0, 0, still ? 0 : 0.32F * sin((turns * 0.25F) * Mth.TWO_PI * 2 + 0.7F));
      p.size("main", 1, Math.max(0.02F, low), 1);
      for (int i = 0; i < 4; i++) {
         float u = (turns + i) / 4;
         u -= Mth.floor(u);
         float y = -29.5F * u;
         if (still && s > 26 || mode == Floor06Pump.AGAIN && s < 36 || u > 0.985F) {
            p.hide("fall" + i);
         } else {
            float in = Math.min(1, u * 14);
            p.move("fall" + i, 0, y, 0).size("fall" + i, 0.97F + 0.03F * in, Math.max(0.1F, in), 0.97F + 0.03F * in);
         }
      }
      boolean dry = low < 0.35F;
      for (int k = -1; k <= 1; k += 2) {
         for (int i = 0; i < 2; i++) {
            String run = "run" + (k + 1 + i);
            if (still) {
               p.hide(run);
            } else {
               flow(p, run, turns / 2 + 0.29F * i + (k < 0 ? 0 : 0.5F), 0, -30.9F, 0);
            }
            if (dry) {
               p.mode("drop" + k + i, 1);
            }
         }
         if (dry) {
            p.mode("south" + k, 1);
         }
      }

      // the gauge: its hand sits by the red mark at rest, and starts at every stroke
      float hand = -80 + 38 * step;
      if (mode == Floor06Pump.WILD) {
         hand = 112 + 7 * sin(age * 2.7F);
      } else if (still) {
         hand = 112 - 232 * ramp(s, 0, 16) + 22 * hold(s, 90, 92, 93, 112) + 34 * hold(s, 130, 132, 134, 156);
      } else if (mode == Floor06Pump.AGAIN) {
         hand = -120 + 40 * ramp(s, 0, 8);
      }
      if (!still && mode != Floor06Pump.WILD) {
         hand += 15 * hold(s, 0, 2, 2, 9) + 9 * hold(s, d, d + 2, d + 2, d + 11);
      }
      p.turn("hand", 0, 0, -hand);
      p.turn("great", 0, 0, great);

      vents(p, state, s, count, d, age);
      for (int i = 0; i < 8; i++) {
         float kick = still ? 0 : 1.6F * (float)Math.exp(-s / 12) * sin(s * 0.42F);
         p.turn("lamp" + i, 0.8F * sin(age * 0.031F + i * 1.7F) + kick, 0, 0.7F * sin(age * 0.026F + i * 2.3F) + kick * ((i & 1) == 0 ? 0.6F : -0.6F));
      }
      motes(prop, still);
   }

   private static void vents(DeepArt.Pose p, int state, float s, int count, float d, float age) {
      int hot = Floor06Pump.hot(state);
      boolean wild = mode() == Floor06Pump.WILD;
      for (int i = 0; i < 14; i++) {
         boolean west = i < 7, on = (hot & 1 << i) != 0;
         boolean warm = on && (west ? count == 2 : count == 0 && s >= d || count == 1 && s < d);
         float blown = !on ? -1 : west ? count == 3 ? s : -1 : count == 1 ? s - d : -1;
         p.hide(warm ? "slot" + i : "hot" + i);
         if (warm) {
            float pulse = 1 + 0.03F * sin(age * 0.9F);
            p.size("hot" + i, pulse, 1.5F, pulse);
         }
         for (int j = 0; j < 4; j++) {
            float lift = blown >= 0 ? -74 * hold(blown, 0, 1.5F, 8, 17) : warm ? -5 - 4 * sin(age * 2.3F + j * 1.9F + i) : wild ? -9 - 9 * sin(age * 1.9F + j * 2.1F + i) : 0;
            if (lift != 0) {
               p.turn("flap" + i + "_" + j, lift, 0, 0);
            }
         }
      }
   }

   /** Violet motes rise off the tanks: a few a tick, near whoever looks. */
   private static void motes(FloorProp prop, boolean still) {
      Minecraft mc = Minecraft.getInstance();
      if (mc.level == null || mc.player == null || mc.isPaused() || moted == mc.level.getGameTime()) {
         return;
      }
      moted = mc.level.getGameTime();
      RandomSource r = mc.level.random;
      for (int i = 0; i < (still ? 1 : 3); i++) {
         double a = r.nextDouble() * Math.PI * 2, far = 8.5 + 15 * Math.sqrt(r.nextDouble());
         double x = prop.getX() + (r.nextBoolean() ? -32 : 32) + Math.cos(a) * far, z = prop.getZ() - 6 + Math.sin(a) * far;
         if (mc.player.distanceToSqr(x, mc.player.getY(), z) < 44 * 44) {
            mc.level.addParticle(Fx.of(Fx.MOTE, r.nextInt(3) == 0 ? 0xC9A2FF : 0x8A48E0), x, prop.getY() - 5.6, z, 0, 0.03 + 0.04 * r.nextDouble(), 0);
         }
      }
   }

   private static void wheel(DeepArt.Pose p, int state, float t) {
      // shut: spun down hard. Then the needle creeps back, and it unwinds
      switch (state) {
         case 1 -> p.turn("wheel", 0, -720 * ramp(t, 0, 26), 0).move("wheel", 0, -0.09F * ramp(t, 0, 26), 0).turn("dial", 0, 0, 60 - 130 * ramp(t, 6, 30) + 3 * sin(t * 1.3F));
         case 2 -> p.move("wheel", 0, -0.09F, 0).turn("wheel", 0, 1.2F * sin(t * 2.1F) * hold(t % 40, 0, 2, 4, 8), 0).turn("dial", 0, 0, -70 + 130 * Math.clamp(t / 700, 0, 1));
         default -> p.turn("wheel", 0, 720 * ramp(t, 0, 50), 0).move("wheel", 0, -0.09F * (1 - ramp(t, 0, 50)), 0).turn("dial", 0, 0, 60 + 3 * hold(since(0), 0, 1, 2, 9));
      }
   }

   // ---------------------------------------------------------------- the machines

   @Override
   void pose(FloorMob mob, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int act, float t, float walk, float step, float dying) {
      // 0 asleep, 1 up
      float up = act == FloorMob.SLEEP ? 0 : act == FloorMob.WAKE ? ramp(t, 0, shape.equals("governor") ? 34 : shape.equals("bellows") ? 30 : shape.equals("turncock") ? 24 : 14) : 1;
      // how long the blow is warned of
      float w = mob.form() < 5 ? 20 : mob.form();
      // a jolt passes; staggered, which lasts longer, it hangs there
      float reel = act == FloorMob.REEL ? (float)Math.exp(-t / 9) * (1 - ramp(t, 8, 14)) + 0.32F * ramp(t, 14, 20) : 0;
      switch (shape) {
         case "spigot" -> spigot(mob, p, partial, age, act, t, w, up, reel, walk, dying);
         case "turncock" -> turncock(mob, p, partial, age, act, t, w, up, reel, walk, step, dying);
         case "bellows" -> bellows(mob, p, partial, age, act, t, w, up, reel, walk, step, dying);
         case "governor" -> governor(mob, p, partial, age, act, t, w, up, reel, walk, dying);
         default -> {
         }
      }
   }

   /** Lifts these valves and lets their light out, or shuts them. */
   private static void valves(DeepArt.Pose p, float open, int lids, int seams, float lift) {
      for (int i = 0; i < lids; i++) {
         p.move("lid" + i, 0, lift * open, 0);
      }
      for (int i = 0; i < seams; i++) {
         if (open < 0.08F) {
            p.hide("seam" + i);
         } else {
            p.size("seam" + i, 1 + 0.04F * open, 0.7F + 0.5F * open, 1 + 0.04F * open);
         }
      }
   }

   /** Tips a limb that points outward at this angle round the body: degrees, down and out if above 0. */
   private static void tip(DeepArt.Pose p, String bone, double angle, float degrees) {
      p.turn(bone, degrees * (float)Math.cos(angle), 0, -degrees * (float)Math.sin(angle));
   }

   // ---------------------------------------------------------------- the Spigot

   private static void spigot(FloorMob mob, DeepArt.Pose p, float partial, float age, int act, float t, float w, float up, float reel, float walk, float dying) {
      float s = since(partial), beat = period(), open = open(mob, partial) * up, run = 0;
      boolean air = !mob.onGround() && dying == 0;
      // it gathers itself just before the lub, and gives when it lands
      float crouch = 0.85F * (1 - up), reach = air ? 1 : 0, spin = age * 0.8F * up, nose = 0, swell = 1 + 0.015F * sin(age * 0.13F), pitch = 0, roll = 0, tall = 1;
      if (act == FloorMob.REST && mode() != Floor06Pump.STILL && dying == 0) {
         crouch += 0.6F * ramp(s, beat - 6, beat - 1) + 0.45F * hold(s, 8, 10, 10, 15);
         tall -= 0.06F * ramp(s, beat - 6, beat - 1);
         tall += air ? 0.07F * (1 - ramp(s, 1, 8)) : 0;
         spin += 90 * ramp(s, 0, 9);
      }
      if (act == FloorMob.WAKE) {
         // a shiver, then a small jump on the spot
         roll += 5 * sin(t * 2.4F) * hold(t, 0, 3, 7, 11);
         p.move("root", 0, 0.3F * hold(t, 7, 10, 10, 14), 0);
      } else if (act == Spigot.SPURT) {
         float draw = ramp(t, 0, w * 0.75F) * (1 - ramp(t, w - 1, w + 1)), kick = hold(t, w - 1, w + 0.5F, w + 2, w + 10);
         nose = -46 * draw + 26 * kick;
         pitch = -9 * draw - 17 * kick;
         crouch += 0.35F * draw + 0.3F * kick;
         swell += 0.1F * draw - 0.09F * kick + 0.012F * draw * sin(t * 2.6F);
         spin += 200 * ramp(t, 0, w);
      } else if (act == Spigot.JET) {
         // it plants its feet, swells, then leans against its own jet for as long as that lasts
         float draw = ramp(t, 0, w * 0.7F), blow = hold(t, w - 1, w + 1, w + Spigot.SWEEP - 1, w + Spigot.SWEEP + 7), end = 1 - ramp(t, w - 1, w + 2);
         nose = -30 * draw * end - 13 * blow;
         pitch = 8 * draw * end - 13 * blow + 2 * blow * sin(t * 3.4F);
         roll = 3 * blow * sin(t * 2.6F);
         crouch += 0.55F * draw * (1 - ramp(t, w + Spigot.SWEEP, w + Spigot.SWEEP + 8));
         swell += 0.15F * draw * end - 0.1F * blow * ramp(t, w, w + Spigot.SWEEP);
         spin += 420 * ramp(t, 0, w + Spigot.SWEEP);
         open = Math.max(open, blow);
      } else if (act == Spigot.SCUTTLE) {
         // low and quick on all three, hat whirling
         run = ramp(t, 0, 4) * Math.max(0.35F, walk);
         crouch = 0.5F * ramp(t, 0, 4);
         reach = 0;
         pitch = 11 * run + 3 * sin(t * 2.2F);
         roll = 7 * run * sin(t * 1.5F);
         nose = 16 * run;
         spin += 31 * t;
         p.move("root", 0, 0.05F * run * Math.abs(sin(t * 1.5F)), 0);
      } else if (act == Spigot.BURST) {
         float grow = ramp(t, 0, w), late = t / w;
         crouch += 0.9F * ramp(t, 0, 7);
         swell += 0.24F * grow * grow + 0.03F * late * sin(t * 3.1F);
         roll += 5 * late * sin(t * 2.7F);
         pitch += 4 * late * sin(t * 3.3F + 1);
         spin += 26 * t * late * late;
         nose = -20 + 9 * sin(t * 2.2F);
         open = Math.max(open, grow);
      }
      if (reel > 0) {
         pitch -= 34 * reel;
         roll += 16 * reel * sin(t * 0.9F);
         crouch += 0.3F * reel;
         spin -= 240 * (1 - reel);
         nose = 30 * reel;
      }
      if (dying > 0) {
         if (act == Spigot.BURST) {
            // nothing is left of it but what flew
            p.hide("root");
            return;
         }
         // it runs out through the tap; the legs give; the hat rolls away
         float fold = ramp(dying, 0.1F, 0.6F), off = ramp(dying, 0.3F, 0.95F);
         crouch = Math.max(crouch, 1.25F * fold);
         pitch = 13 * fold;
         roll = 7 * fold;
         nose = 34 * ramp(dying, 0, 0.2F);
         open = 0;
         swell = 1;
         if (dying > 0.45F) {
            p.mode("body", 1);
         }
         float hop = off < 0.35F ? off / 0.35F : 1, fall = ramp(off, 0.3F, 0.75F);
         p.move("wheel", 0.75F * off, 0.22F * sin(hop * Mth.PI) - 0.98F * fall, 0.35F * off).turn("wheel", 0, 0, -84 * hold(off, 0, 0.3F, 0.7F, 1));
         spin += 420 * off;
         sink(p, dying);
      }
      crouch = Math.min(crouch, 1.3F);
      p.move("body", 0, -0.2F * crouch, 0).turn("body", pitch, 0, roll).size("body", swell / (float)Math.sqrt(tall), tall * (2 - swell), swell / (float)Math.sqrt(tall));
      for (int i = 0; i < 3; i++) {
         double a = i == 0 ? Math.PI : i == 1 ? 0.85 : -0.85;
         float bend = -38 * crouch + 26 * reach;
         tip(p, "leg" + i, a, bend);
         tip(p, "shin" + i, a, 34 * crouch - 6 * reach);
         if (run > 0) {
            p.turn("leg" + i, 34 * run * sin(t * 1.5F + i * 2.1F), 0, 0).turn("shin" + i, -20 * run * Math.max(0, Mth.cos(t * 1.5F + i * 2.1F)), 0, 0);
         }
      }
      p.turn("tap", nose, 0, 0).turn("wheel", 0, spin, 0);
      valves(p, open, 3, 3, 0.07F);
      if (up < 0.5F) {
         p.mode("body", 1).mode("tap", 1);
      }
   }

   /** The last tenth of a death: what lies there goes down into the floor. */
   private static void sink(DeepArt.Pose p, float dying) {
      float gone = ramp(dying, 0.88F, 1);
      if (gone > 0) {
         p.move("root", 0, -0.22F * gone, 0).size("root", 1, 1 - 0.96F * gone, 1);
      }
   }

   // ---------------------------------------------------------------- the Turncock

   private static void turncock(FloorMob mob, DeepArt.Pose p, float partial, float age, int act, float t, float w, float up, float reel, float walk, float step, float dying) {
      float s = since(partial), breath = sin(age * 0.09F), swing = sin(step) * walk;
      float bend = 24 * (1 - up) + 1.2F * breath + 3 * walk, twist = 6 * swing, lean = 0, down = 0.16F * (1 - up) + 0.03F * Math.abs(swing), fwd = 0;
      float nod = 22 * (1 - up) - 2 * breath, look = 0, port = 1;
      // shoulders and elbows; the key held upright and used as a staff
      float armR = -14 + 7 * swing, outR = -4, foreR = -8, armL = 10 * swing, outL = 5, foreL = -10 - 6 * walk;
      // the key's own tilt over the ground: 0 upright, 90 its head straight ahead
      float key = 4 - 3 * walk, roll = 0, tap = up * 0.05F * hold(s, 0, 2, 3, 8) * (1 - walk), spin = 0, stride = 1;

      if (act == FloorMob.WAKE) {
         nod += -26 * hold(t, 12, 17, 19, 24);
         port = t < 9 ? 0 : t < 13 && ((int)t & 1) == 0 ? 0 : 1;
      } else if (act == Turncock.LUBDUB) {
         float d = Floor06Pump.DUB[Floor06Pump.step(told)];
         float draw = ramp(t, 0, w * 0.7F), one = ramp(t, w - 3, w + 1), two = ramp(t, w + d - 3, w + d + 1), rest = ramp(t, w + d + 5, w + d + 14);
         float on = draw * (1 - rest);
         twist = (-44 * draw + 92 * one - 88 * two) * (1 - rest);
         bend += (-6 * draw + 17 * one - 3 * two) * (1 - rest);
         armR += (-46 * draw - 22 * one + 8 * two) * (1 - rest);
         outR += (-34 * draw + 24 * one - 26 * two) * (1 - rest);
         foreR += (-38 * draw + 28 * one) * (1 - rest);
         armL += (-34 * draw - 8 * one) * (1 - rest);
         foreL += -34 * on;
         key = Mth.lerp(on, key, Mth.lerp(one, -42, 82));
         roll = on * (-10 * draw + 26 * one - 44 * two);
         fwd = 0.16F * one * (1 - rest) + 0.1F * two * (1 - rest);
         look = -twist * 0.7F;
         lean = on;
         tap = 0;
      } else if (act == Turncock.PROD) {
         float level = ramp(t, 0, w * 0.5F), back = ramp(t, w * 0.35F, w - 3), out = ramp(t, w - 2, w + 1), rest = ramp(t, w + 8, w + 20), on = level * (1 - rest);
         fwd = (-0.3F * back + 0.85F * out) * (1 - rest);
         down += (0.14F * back + 0.1F * out) * (1 - rest);
         bend += (9 * level + 13 * out) * (1 - rest);
         twist = (-24 * back + 34 * out) * (1 - rest);
         armR += (6 * level + 32 * back - 88 * out) * (1 - rest);
         foreR += (-30 * level - 14 * back + 40 * out) * (1 - rest);
         armL += (-52 * level - 14 * out) * (1 - rest);
         foreL += -22 * on;
         key = Mth.lerp(on, key, 90);
         look = -twist * 0.8F;
         lean = on;
         tap = 0;
      } else if (act == Turncock.FORCE) {
         float kneel = ramp(t, 0, 9), rest = ramp(t, w + 3, w + 12), on = kneel * (1 - rest), heave = sin(t * 0.55F);
         down += 0.38F * on;
         bend += (26 + 4 * heave) * on;
         armR += (-24 + 6 * heave) * on;
         armL += -52 * on;
         outL -= 16 * on;
         foreL += -30 * on;
         nod += 12 * on - 34 * hold(t, w - 2, w + 2, w + 5, w + 12);
         key = Mth.lerp(on, key, 3);
         tap = 0.03F * on * Math.abs(heave);
         spin = 150 * Mth.floor(t / 7) * on + 150 * ramp(t % 7, 0, 4) * on;
      } else if (act == Turncock.HURL) {
         // over the shoulder to its own tank, a wrench, the arm swung wide behind, and the whole body lets it go
         float tear = w * 0.4F, grab = ramp(t, 0, tear * 0.7F) * (1 - ramp(t, tear, tear + 5)), pull = hold(t, tear * 0.6F, tear * 0.85F, tear - 1, tear + 2);
         float wind = ramp(t, tear, w - 4), let = ramp(t, w - 3, w + 1), rest = ramp(t, w + 6, w + 16), on = wind * (1 - rest);
         armL += -158 * grab + 12 * pull + (14 - 24 * let) * on;
         outL += -16 * grab + (84 - 14 * let) * on;
         foreL += -62 * grab - 14 * pull + (-26 * (1 - let) + 8 * let) * on;
         twist = 14 * grab + (62 * wind - 118 * let) * (1 - rest);
         bend += 13 * grab - 10 * pull + (-5 * wind + 19 * let) * (1 - rest);
         armR += -14 * on;
         fwd = (-0.12F * wind + 0.26F * let) * (1 - rest);
         down += 0.1F * on;
         look = -twist * 0.75F;
         nod += -8 * pull;
         tap = 0;
      }
      // the wheel is on its tank, or in its hand between the wrench and the throw
      boolean bare = mob.flag(Floor06Machines.GAPING), carried = act == Turncock.HURL && t >= w * 0.4F && t < w && dying == 0;
      if (bare || carried) {
         p.hide("spare");
      }
      if (!carried) {
         p.hide("held");
      }
      if (reel > 0) {
         bend -= 38 * reel;
         nod -= 20 * reel;
         twist += 24 * reel;
         armR += -50 * reel;
         outR -= 40 * reel;
         armL += -30 * reel;
         outL += 46 * reel;
         key = Mth.lerp(reel, key, -34);
         fwd -= 0.22F * reel;
         port = ((int)(t / 2) & 1) == 0 ? 0 : 1;
      }
      float crumble = 0;
      if (dying > 0) {
         // it catches itself on its key, and stays so, empty; then it comes down all at once
         float sag = ramp(dying, 0, 0.16F), last = ramp(dying, 0.12F, 0.5F);
         crumble = ramp(dying, 0.8F, 1);
         bend = 20 * sag + 12 * last + 14 * crumble;
         twist = -12 * sag;
         lean = 0;
         nod = 14 * sag + 26 * last;
         look = 0;
         down = 0.12F * sag + 0.14F * last;
         fwd = 0.12F * sag;
         armR = -44 * sag;
         outR = 4;
         foreR = -22 * sag;
         armL = -58 * sag + 40 * last;
         outL = -14 * sag;
         foreL = -40 * sag + 24 * last;
         key = 3;
         roll = 0;
         tap = 0;
         stride = 0;
         port = dying < 0.3F && ((int)(dying * 60) & 1) == 0 ? 1 : 0;
      }
      down = Math.min(down, 0.62F);
      p.move("body", 0, -down - 0.9F * crumble, fwd).turn("body", bend, twist, 0);
      p.turn("head", nod - bend * 0.55F, look, reel * 9 * sin(t));
      if (crumble > 0) {
         p.size("body", 1 + 0.2F * crumble, 1 - 0.8F * crumble, 1 + 0.2F * crumble);
      }
      // hips come down with the body; the knees take it up
      float knee = (float)Math.toDegrees(Math.acos(Math.clamp(1 - (down + 0.9F * crumble) * 16 / 15, 0.05, 1)));
      for (int k = -1; k <= 1; k += 2) {
         String side = k < 0 ? "R" : "L";
         float go = k * 27 * swing * stride, braced = lean * (k < 0 ? 17 : -20) + (act == Turncock.FORCE ? k * -0.25F * knee : 0);
         p.move("leg" + side, 0, -down - 0.9F * crumble, fwd * 0.55F).turn("leg" + side, -knee + go + braced, 0, 0);
         p.turn("shin" + side, 2 * knee + Math.max(0, -k * Mth.cos(step)) * 32 * walk * stride - Math.min(0, braced) * 0.7F, 0, 0);
         if (crumble > 0.6F) {
            p.size("leg" + side, 1, 1 - 1.6F * (crumble - 0.6F), 1);
         }
      }
      p.turn("armR", armR, 0, outR).turn("foreR", foreR, 0, 0).turn("armL", armL, 0, outL).turn("foreL", foreL, 0, 0);
      // The hand slides on the shaft: while the key is a staff its foot stays on the floor wherever the hand is.
      float tilt = bend + armR + foreR, staff = dying > 0 ? 1 : (1 - lean) * (1 - reel);
      double b = Math.toRadians(bend), a = Math.toRadians(bend + armR), f = Math.toRadians(tilt);
      double hand = 16 - 16 * down + 16 * Math.cos(b) - Math.sin(b) - 8.6 * Math.cos(a) - 6.4 * Math.cos(f) - 8 * Math.sin(f);
      float slip = tap + (crumble > 0 ? 0 : staff * (float)((17 - hand) / 16));
      p.move("key", 0, slip * (float)Math.cos(f), -slip * (float)Math.sin(f));
      // turned about its own length inside a leaning hand: the lean is taken off first, then the turn put on
      double lay = Math.toRadians(key - tilt), round = Math.toRadians(spin);
      p.turn("key", (float)Math.toDegrees(Math.asin(Math.sin(lay) * Math.cos(round))), (float)Math.toDegrees(Math.atan2(Math.sin(round), Math.cos(lay) * Math.cos(round))),
         (float)Math.toDegrees(Math.atan2(Math.sin(lay) * Math.sin(round), Math.cos(lay))) + roll - outR);
      if (port < 0.5F || up < 0.4F) {
         p.mode("port", 1).mode("body", dying > 0.3F || up < 0.4F ? 1 : 0);
      }
      valves(p, dying > 0 ? 0 : open(mob, partial) * up, 1, 1, 0.11F);
   }

   // ---------------------------------------------------------------- the Bellows

   private static void bellows(FloorMob mob, DeepArt.Pose p, float partial, float age, int act, float t, float w, float up, float reel, float walk, float step, float dying) {
      // it breathes with the pumps: thin on the lub, wide on the dub; asleep hardly at all
      float air = -lean(partial) * (0.1F + 0.3F * up) - 0.45F * (1 - up), jaw = 0, mouth = 1, droop = 9 * (1 - up), pitch = 0, rise = -0.17F * (1 - up), fwd = 0, shake = 0, tuck = 0, sway = 2.4F * sin(step) * walk;
      if (act == FloorMob.WAKE) {
         air = -0.45F + 1.5F * hold(t, 4, 20, 22, 30);
         shake = 0.5F * hold(t, 6, 10, 18, 26);
      } else if (act == Bellows.BLAST) {
         float in = ramp(t, 0, w - 2), out = ramp(t, w - 1, w + 1.5F), rest = ramp(t, w + 6, w + 13);
         air = Mth.lerp(rest, Mth.lerp(ramp(t, 0, 5), air, 0) + 1.15F * in - 2.0F * out, air);
         mouth = 1 + 0.12F * in * (1 - out) + 0.38F * hold(t, w - 1, w + 1, w + 3, w + 9);
         pitch = -8 * in * (1 - out) + 7 * out * (1 - rest);
         fwd = -0.1F * in + 0.1F * rest - 0.24F * hold(t, w - 1, w + 1, w + 3, w + 10);
         shake = 0.55F * in * (1 - out);
      } else if (act == Bellows.CLAP) {
         float wide = ramp(t, 0, w * 0.75F), shut = ramp(t, w - 2, w + 0.5F), rest = ramp(t, w + 4, w + 13);
         air = Mth.lerp(rest, 1.7F * wide - 2.75F * shut, air);
         jaw = 24 * wide * (1 - shut) - 13 * shut * (1 - rest);
         fwd = (-0.16F * wide + 0.62F * shut) * (1 - rest);
         pitch = (-5 * wide + 11 * shut) * (1 - rest);
         rise += 0.07F * wide * (1 - shut);
      } else if (act == Bellows.GULP) {
         // the throat gapes and drags the air in; it snaps shut and chews; then everything comes out at once
         float beat = Math.clamp(period(), 20, 40), go = w + beat;
         float in = ramp(t, 0, w - 2), snap = ramp(t, w - 1, w + 1), out = ramp(t, go - 1, go + 1.5F), rest = ramp(t, go + 5, go + 14), full = snap * (1 - out);
         air = Mth.lerp(rest, Mth.lerp(ramp(t, 0, 5), air, 0) + 1.35F * in - 2.2F * out + 0.16F * full * sin(t * 1.3F), air);
         mouth = 1 + 0.42F * in * (1 - snap) - 0.16F * full + 0.5F * hold(t, go - 1, go + 1, go + 3, go + 10);
         droop = -10 * in * (1 - snap) + full * (-14 + 6 * sin(t * 1.3F));
         pitch = 6 * in * (1 - snap) - 10 * full + 12 * out * (1 - rest);
         fwd = 0.16F * in * (1 - snap) - 0.12F * full - 0.32F * hold(t, go - 1, go + 1, go + 3, go + 11);
         shake = 0.9F * in * (1 - snap) + 0.5F * full;
         sway = 3.5F * full * sin(t * 0.65F);
      } else if (act == Bellows.LEAP) {
         float in = ramp(t, 0, w - 2), off = ramp(t, w - 1, w + 2), land = w + Bellows.FLIGHT, down = ramp(t, land - 1, land + 1), rest = ramp(t, land + 6, land + 16), fly = off * (1 - down);
         air = Mth.lerp(rest, 1.3F * in - 2.1F * off + 1.5F * ramp(t, w + 6, land - 2) - 1.5F * down, air);
         rise += (-0.36F * in * (1 - off) - 0.42F * down) * (1 - rest);
         tuck = fly;
         pitch = -7 * in * (1 - off) - 17 * hold(t, w - 1, w + 2, w + 7, w + 14) + 13 * hold(t, w + 9, w + 16, land, land + 8);
         droop = 14 * in * (1 - off) + 30 * hold(t, w - 1, w + 1, w + 6, w + 12) + 18 * down * (1 - rest);
         mouth = 1 + 0.3F * hold(t, w - 1, w + 1, w + 4, w + 10);
         shake = 0.7F * in * (1 - off);
         jaw = 8 * down * (1 - rest);
      } else if (act == Bellows.CHOKE) {
         // it has swallowed its own breath
         float cough = hold(t % 14, 0, 2, 3, 9), end = ramp(t, 50, 60);
         air = Mth.lerp(end, 0.75F - 0.7F * cough, air);
         droop = 24 * (1 - end) - 13 * cough;
         pitch = 10 * (1 - end) - 5 * cough;
         rise = -0.3F * ramp(t, 0, 5) * (1 - end);
         mouth = 0.86F + 0.24F * cough;
         sway = 3 * sin(t * 0.5F) * (1 - end);
      }
      if (reel > 0) {
         pitch -= 13 * reel;
         fwd -= 0.25F * reel;
         air += 0.6F * reel * sin(t * 0.9F);
         jaw += 10 * reel;
      }
      float shut = 0;
      if (dying > 0) {
         // one long falling breath, and the plates close on nothing
         float breath = ramp(dying, 0, 0.7F);
         shut = ramp(dying, 0.7F, 0.8F);
         air = 0.8F - 1.4F * breath - 1.0F * shut;
         jaw = 9 * breath * (1 - shut) - 5 * shut;
         rise = -0.62F * breath - 0.12F * shut;
         pitch = 9 * breath;
         droop = 34 * breath;
         mouth = 1 - 0.15F * breath;
         shake = 0;
         sway = 0;
         sink(p, dying);
      }
      float spread = 0.23F * air, jitter = shake * 0.03F * sin(age * 2.9F);
      p.move("body", 0, rise + 0.02F * sin(age * 0.07F) + 0.045F * Math.abs(sin(step)) * walk, fwd).turn("body", pitch, 0, sway);
      for (int i = 0; i < 9; i++) {
         float fat = 1 + 0.09F * air * (1 - Math.abs(i - 4) / 6.0F);
         p.move("fold" + i, (i - 4) / 4.0F * 0.9F * spread * 1.02F, 0, jitter * ((i & 1) == 0 ? 1 : -1)).size("fold" + i, 1, fat, fat);
      }
      float open = dying > 0 ? 0 : open(mob, partial) * up;
      for (int i = 0; i < 4; i++) {
         float fat = 1 + 0.09F * air;
         p.move("seam" + i, (i * 2 - 3) / 4.0F * 0.9F * spread, 0, 0).size("seam" + i, 1, fat, fat);
         if (open < 0.08F) {
            p.hide("seam" + i);
         }
      }
      // the leather is loose enough to give the plates a little more than the folds
      float squat = Math.max(0, -rise);
      for (int k = -1; k <= 1; k += 2) {
         String side = k < 0 ? "R" : "L";
         p.move("plate" + side, k * spread, 0, 0).turn("plate" + side, 0, k * jaw, 0);
         for (int f = -1; f <= 1; f += 2) {
            String leg = "leg" + side + (f < 0 ? "B" : "F");
            float go = sin(step + (k == f ? 0 : Mth.PI)) * walk, lift = Math.max(0, Mth.cos(step + (k == f ? 0 : Mth.PI))) * walk;
            // the hips go down with the body: the knees go out before and behind
            float bend = Math.min(70, squat * 105 + 38 * tuck);
            go *= 1 - tuck;
            lift *= 1 - tuck;
            p.turn(leg, -f * bend - 20 * go - 12 * lift * f, -k * jaw, 0).turn(leg + "s", f * bend * 1.35F + 17 * go + 9 * lift * f, 0, 0).move(leg, -k * Math.clamp(spread, -0.12F, 0.12F), 0.05F * lift, 0);
         }
      }
      p.turn("throat", droop, 0, 0).size("throat", mouth, mouth, 1 + (mouth - 1) * 0.5F);
      if (up < 0.4F || dying > 0.5F) {
         p.mode("glow", 1).mode("body", 1);
      } else {
         float flare = act == Bellows.BLAST || act == Bellows.GULP ? 1 + 0.5F * ramp(t, 0, w) * (1 - ramp(t, w, w + 5)) : 1 + 0.06F * sin(age * 0.2F);
         p.size("glow", flare, flare, 1);
      }
      for (int k = -1; k <= 1; k += 2) {
         String jar = k < 0 ? "jarR" : "jarL";
         p.turn(jar, 0, 0, jitter * 40 * k + 2 * reel * sin(t * 1.7F));
         if (dying > 0.4F) {
            p.mode(jar, 1);
         }
      }
   }

   // ---------------------------------------------------------------- the Governor

   private static void governor(FloorMob mob, DeepArt.Pose p, float partial, float age, int act, float t, float w, float up, float reel, float walk, float dying) {
      int step = Floor06Pump.step(told);
      float s = since(partial);
      // three arms alike: a third of a turn a beat comes round without a jump
      float spin = 120 * turns(partial), out = 46 + 7 * step + 3 * hold(s, 0, 3, 4, 14), crown = 0, longer = 1 + 0.03F * step, lean = 0, tilt = 0, bob = 0.03F * sin(age * 0.11F) * up, press = 0, beat = 1;
      float reach = (float)Governor.reach(step) - 0.55F;
      float[] one = null;
      // the less is left of it, the faster it runs: its arms fly wider and the mast shivers
      float haste = act == FloorMob.SLEEP || act == FloorMob.WAKE || dying > 0 ? 0 : 1 - Math.clamp(mob.getHealth() / mob.getMaxHealth(), 0, 1);
      out += 8 * haste;
      tilt += 1.3F * haste * sin(age * 1.9F);
      if (act == FloorMob.WAKE) {
         out += 34 * hold(t, 4, 18, 22, 34);
         spin += 120 * ramp(t, 0, 34);
         tilt = 2 * sin(t * 1.4F) * hold(t, 2, 6, 14, 24);
      } else if (act == Governor.ROUND) {
         // up first, for all to see; then down to the height of a chest, at full stretch, on the beat
         float lift = ramp(t, 0, w * 0.55F), fall = ramp(t, w - 7, w - 1), rest = ramp(t, w + 5, w + 14), on = lift * (1 - rest);
         out = Mth.lerp(on, out, Mth.lerp(fall, 100, 88));
         crown = (0.25F * lift - 2.5F * fall) * (1 - rest);
         longer = Mth.lerp(fall * (1 - rest), longer, (reach - 0.34F) / 3.0F);
         spin += 960 * ramp(t, w * 0.1F, w + 14);
         tilt += 1.5F * on * sin(t * 1.9F);
         beat = 1 + 0.2F * lift * (1 - rest);
      } else if (act == Governor.FLY) {
         // the rods draw in with a rattle, level at a hunter's chest; then they shoot out, turning, and come home
         int flight = Governor.flight(period());
         float draw = ramp(t, 0, w * 0.6F), fall = ramp(t, w * 0.35F, w - 3), rest = ramp(t, w + flight, w + flight + 10), away = Math.clamp(t - w, 0, flight);
         out = Mth.lerp(draw * (1 - rest), out, 90);
         crown = -2.5F * fall * (1 - rest);
         longer = Mth.lerp(draw * (1 - rest), longer, ((float)Governor.out(away, flight) - 0.34F) / 3.0F);
         tilt += 2.4F * draw * (1 - ramp(t, w, w + 3)) * sin(t * 2.3F) + 3 * hold(t, w - 1, w + 1, w + 3, w + 9);
         beat = 1 + 0.25F * draw * (1 - rest);
      } else if (act == Governor.DROP) {
         float fold = ramp(t, 0, w * 0.55F), slam = ramp(t, w - 2, w + 0.5F), stuck = w + Math.max(24, period()), rest = ramp(t, stuck - 8, stuck);
         out = Mth.lerp(fold * (1 - rest), out, 5 + 9 * slam);
         crown = (0.34F * fold - 0.68F * slam) * (1 - rest);
         press = (0.05F * fold - 0.1F * slam) * (1 - rest);
         spin += 120 * ramp(t, 0, w * 0.5F);
         // it tugs at them
         tilt = slam * (1 - rest) * 3.5F * sin((t - w) * 0.9F) * hold(t, w + 6, w + 9, stuck - 9, stuck - 5);
         beat = 1 - 0.12F * fold * (1 - rest);
      } else if (act == Governor.OPEN) {
         float on = ramp(t, 0, 12) * (1 - ramp(t, w, w + 10));
         one = new float[] {Mth.lerp(on, out, 96 + 4 * sin(t * 0.8F)), Mth.lerp(on, out, 17), Mth.lerp(on, out, 17)};
         crown = -0.7F * on;
         lean = 7 * on;
         tilt = 2 * on * sin(t * 0.8F);
         beat = 1 + 0.12F * on * sin(t * 1.6F);
         great = 300 * ramp(t, 8, w);
      }
      if (reel > 0) {
         lean -= 12 * reel * Mth.cos(t * 0.5F);
         tilt += 10 * reel * sin(t * 0.7F);
         out += 24 * reel * sin(t * 0.8F);
      }
      float fly = 0;
      if (dying > 0) {
         fly = ramp(dying, 0.04F, 0.3F);
         out = Mth.lerp(fly, out, 91);
         spin += 1500 * (1 - (1 - Math.min(1, dying / 0.66F)) * (1 - Math.min(1, dying / 0.66F)));
         crown = -1.1F * fly;
         longer = 1;
         lean = 0;
         tilt = 3 * sin(dying * 90) * (1 - ramp(dying, 0.2F, 0.32F));
         beat = 1;
         sink(p, dying);
      }
      p.move("body", 0, bob + press, 0).turn("body", lean * 0.35F + 3 * walk, 0, tilt * 0.35F);
      p.turn("spindle", lean * 0.65F, 0, tilt * 0.65F);
      p.move("crown", 0, crown, 0);
      p.turn("gearA", 0, spin * 1.5F, 0).turn("gearB", spin * 2.25F, 0, 0);
      p.size("heart", beat * (1 + 0.1F * hold(s, 0, 2, 3, 10) * up), beat * (1 + 0.1F * hold(s, 0, 2, 3, 10) * up), beat * (1 + 0.1F * hold(s, 0, 2, 3, 10) * up));
      if (dying > 0.06F) {
         p.hide("heart");
      }
      // The stays are of one length: the arms' joints draw the sleeve up the spindle as they go out. In sixteenths.
      float half = 14 * longer, low = one == null ? out : one[1], top = 61 + crown * 16;
      double joint = top - half * Mth.cos(low * Mth.DEG_TO_RAD), wide = 5.4 + half * Mth.sin(low * Mth.DEG_TO_RAD) - 4;
      double sleeve = Math.max(20.5, Math.min(top - 4.5, joint - Math.sqrt(Math.max(9, 225 - wide * wide))));
      p.move("sleeve", 0, (float)(sleeve - 36) / 16, 0);
      for (int i = 0; i < 3; i++) {
         float a = one == null ? out : one[i];
         double y = top - half * Mth.cos(a * Mth.DEG_TO_RAD) - sleeve, z = 5.4 + half * Mth.sin(a * Mth.DEG_TO_RAD) - 4;
         float hinge = a + (float)Math.toDegrees(Math.atan2(z, y)), length = (float)Math.sqrt(y * y + z * z) / 12.5F;
         p.turn("spin" + i, 0, 120 * i + spin, 0);
         p.turn("arm" + i, -a, 0, 0).size("arm" + i, 1, longer, 1);
         p.turn("stay" + i, hinge, 0, 0).size("stay" + i, 1, length / longer, 1);
         p.size("ball" + i, 1, 1 / longer, 1);
         if (dying > 0) {
            // one by one they tear off, along the arm and down to the deck
            float off = dying - (0.34F + 0.1F * i);
            if (off > 0) {
               float far = Math.min(1, off / 0.22F), drop = Math.min(1, off / 0.13F);
               p.move("ball" + i, 0, -2.4F * (1 - (1 - far) * (1 - far)), -2.25F * drop * drop + 0.3F * sin(Math.min(1, Math.max(0, off - 0.13F) / 0.07F) * Mth.PI)).turn("ball" + i, -420 * far, 0, 0);
            }
         }
      }
      if (up < 0.4F) {
         p.mode("heart", 1);
      }
   }

   // ---------------------------------------------------------------- its air

   @Override
   int fog() {
      return mode() == Floor06Pump.STILL ? 0x08060E : 0x0D0917;
   }

   @Override
   float fogNear() {
      return 34.0F;
   }

   @Override
   void light(float lit, float sky, Vector3f colours) {
      // every lamp beats with the pumps, and never falls below its rest
      float s = since(0), half = period() * 0.5F, d = dub();
      float beat = mode() == Floor06Pump.STILL ? -0.24F * ramp(s, 0, 30)
         : 0.12F * ramp(s, 0, 2) * (1 - ramp(s, 2, half + 2)) + 0.06F * ramp(s, d, d + 2) * (1 - ramp(s, d + 2, d + half));
      float strong = lit * (1 + beat);
      colours.set(0.27F + 0.92F * strong, 0.24F + 0.8F * strong, 0.35F + 0.74F * strong);
   }
}
