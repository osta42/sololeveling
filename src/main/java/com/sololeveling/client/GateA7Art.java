package com.sololeveling.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.sololeveling.FloorMob;
import com.sololeveling.FloorProp;
import com.sololeveling.GateA7Paths;
import com.sololeveling.GateA7Thole;
import com.sololeveling.GateRoll;
import com.sololeveling.HallMath;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/**
 * How gate a7 looks alive: a sea of cloud that heaves, curtains of light that brighten with the whales' voices, and the
 * whales themselves, drawn where {@link GateA7Paths} says they are. The ships and every board one walks on lie still.
 */
final class GateA7Art extends FloorArt {
   private static final int HEAPS = 84, FAR = 7, LINKS = 44, ROPES = 6;
   private static final int TIGHT = 1, SINGS = 2, END = 3;
   /** The heart as the hall last stood, and how much time is left under a time limit (1 all). */
   private Vec3 heart;
   private float left = 1, drawn = 1;
   /** How far the ship's bow is down, in degrees: what is seen of it is the sky. */
   private float down, was = -1;
   private boolean leans;

   private static float hash(int a, int b) {
      return (float)HallMath.hash(a, b, 97);
   }

   private static boolean red() {
      GateRoll.Roll roll = roll();
      return roll != null && roll.red();
   }

   private static boolean dark() {
      GateRoll.Roll roll = roll();
      return roll != null && roll.twist() == GateRoll.Twist.DARKNESS;
   }

   /** Which arrangement the hall was put down in: pictures have no roll to ask. */
   private static boolean mirrored;

   private static boolean second() {
      GateRoll.Roll roll = roll();
      return roll == null ? mirrored : roll.arrangement() == 1;
   }

   private static double clock() {
      Minecraft mc = Minecraft.getInstance();
      return mc.level == null ? 0 : mc.level.getGameTime() % GateA7Paths.ROUND + mc.getTimer().getGameTimeDeltaPartialTick(false);
   }

   /** From 0 to 1 while the morning comes. */
   private static float morning() {
      return mood() == END ? ramp(moodSince(), GateA7Paths.DAWN, GateA7Paths.MORNING) : 0;
   }

   /** 1 while the lights hang there, 0 once the whales have taken them along. */
   private static float lights() {
      return mood() == END ? 1 - ramp(moodSince(), GateA7Paths.GO + 10, GateA7Paths.DARK) : 1;
   }

   /** How far the sky is tipped: a slow swell, and all of it when he leans on the chain. */
   private float lean() {
      return shown != null ? 0 : (float)(.9 * Math.sin(clock() * Mth.TWO_PI / 300)) * (1 - morning() * .7F) + this.down;
   }

   // ---------------------------------------------------------------- the sea

   private void hall(FloorProp prop, DeepArt.Pose p, float age, int state) {
      this.heart = prop.position();
      mirrored = state >= 2000;
      state %= 2000;
      this.left = state >= 1000 ? (state - 1000) / 255F : 1;
      float dt = this.was < 0 || age < this.was ? 0 : Math.min(5, age - this.was);
      this.was = age;
      this.drawn += (this.left - this.drawn) * Math.min(1, dt * .03F);
      this.down += ((this.leans ? 3.6F : 0) - this.down) * Math.min(1, dt * .07F);
      this.leans = false;
      sea(p, age, this.lean(), second() ? 1 : 0);
   }

   static void sea(DeepArt.Pose p, float age, float lean, int arrangement) {
      p.turn("sea", lean, 0, 0);
      for (int i = 0; i < HEAPS; i++) {
         float a = i * 2.39996F, x = Mth.cos(a);
         p.move("h" + i, .7F * sin(age * .011F + i), .36F * sin(age * .024F - x * 3 + i * .3F), .5F * sin(age * .009F + i * 2));
      }
      for (int i = 0; i < FAR; i++) {
         p.turn("far" + i, .8F * sin(age * .021F + i * 2), 0, 1.1F * sin(age * .017F + i)).move("far" + i, 0, .4F * sin(age * .02F + i), 0);
      }
      String on = arrangement == 0 ? "a" : "b";
      p.hide(arrangement == 0 ? "b" : "a");
      for (int i = 0; i < ROPES; i++) {
         p.turn(on + "h" + i, .7F * sin(age * .023F + i), 0, .7F * sin(age * .019F + i * 2)).move(on + "h" + i, 0, .16F * sin(age * .024F + i), 0);
      }
   }

   // ---------------------------------------------------------------- the whales

   private void whale(DeepArt.Pose p, float age, int state, float since) {
      int whale = state / 100, does = state / 10 % 10, spot = state % 10;
      whale(p, age, whale, does, spot, since, clock(), second() ? -1 : 1);
   }

   static void whale(DeepArt.Pose p, float age, int whale, int does, int spot, double since, double clock, int m) {
      double[] at = GateA7Paths.at(whale, does, spot, since, clock);
      p.move("whale", (float)(m * at[0]), (float)at[1], (float)at[2]).turn("whale", (float)-at[4], (float)(m * at[3]), (float)(m * at[5]));
      if (whale == 2) {
         float k = (float)(GateA7Paths.SIZE[2] / GateA7Paths.SIZE[0]);
         p.size("whale", k, k, k);
      }
      float t = (float)since;
      boolean held = does == GateA7Paths.TIED || whale == GateA7Paths.MOTHER && (does == GateA7Paths.HAULED || does == GateA7Paths.SINGS);
      // how hard she swims, how far her wings are folded along her
      float swim = held ? .45F : does == GateA7Paths.OUT ? 1.5F : does == GateA7Paths.OVER ? 1.5F : does == GateA7Paths.END && t < GateA7Paths.GO ? .5F : 1, fold = 0, beat = .055F;
      if (whale == GateA7Paths.MOTHER) {
         fold = does == GateA7Paths.TIED ? .3F : does == GateA7Paths.FREE ? .85F * (1 - ramp(t, 20, 70)) : does == GateA7Paths.END ? (t < GateA7Paths.GO ? .85F : .85F * (1 - ramp(t, GateA7Paths.GO, GateA7Paths.GO + 40))) : .85F;
         beat = .035F;
      } else {
         fold = switch (does) {
            case GateA7Paths.TIED -> .75F;
            case GateA7Paths.OUT -> 1 - ramp(t, GateA7Paths.WIND + 10, GateA7Paths.WIND + 60);
            case GateA7Paths.COME, GateA7Paths.OVER, GateA7Paths.SINK -> 1;
            case GateA7Paths.END -> 1 - ramp(t, GateA7Paths.GO + 10, GateA7Paths.GO + 60);
            default -> 0;
         };
      }
      float w = age * beat * (swim > 1.2F ? 2 : 1);
      p.turn("rear", 3.4F * swim * sin(w), 0, 0).turn("stock", 7 * swim * sin(w - .9F), 0, 0).turn("fluke", 13 * swim * sin(w - 1.7F), 0, 0);
      float wing = 15 * swim * sin(w * .8F) * (1 - .7F * fold);
      p.turn("finL", 0, 62 * fold, wing - 16 * fold).turn("finR", 0, -62 * fold, -wing + 16 * fold).turn("tipL", 0, 16 * fold, 12 * swim * sin(w * .8F - .8F)).turn("tipR", 0, -16 * fold, -12 * swim * sin(w * .8F - .8F));
      // she blinks; the eye on the hunters while they are close
      float blink = (age + whale * 47) % 170;
      if (blink > 6) {
         p.hide("lidL").hide("lidR");
      }
      if (!held) {
         // the band springs open, and falls into the cloud
         float gone = does == GateA7Paths.OUT || does == GateA7Paths.FREE ? t - (does == GateA7Paths.FREE ? 6 : GateA7Paths.RUNS - 4) : 99;
         if (gone > 34) {
            p.hide("band");
         } else if (gone > 0) {
            p.size("band", 1 + gone * .012F, 1 + gone * .012F, 1).move("band", 0, -gone * gone * .045F, -gone * .1F).turn("band", gone * 2, 0, 0);
         }
      }
   }

   // ---------------------------------------------------------------- chains

   private void chain(FloorProp prop, DeepArt.Pose p, float partial, float age, int state, float since) {
      boolean runs = state >= 1000;
      state %= 1000;
      int m = second() ? -1 : 1;
      if (state == 90) {
         GateA7Thole him = null;
         if (this.heart != null) {
            for (GateA7Thole one : prop.level().getEntitiesOfClass(GateA7Thole.class, prop.getBoundingBox().inflate(60, 30, 60))) {
               him = one;
            }
         }
         if (him == null || him.flag(GateA7Thole.AWAY) || runs && since > 60) {
            none(p, 0);
            return;
         }
         double yaw = Math.toRadians(Mth.rotLerp(partial, him.yBodyRotO, him.yBodyRot));
         Vec3 at = him.getPosition(partial).subtract(prop.position());
         double lx = 1.06, lz = .8, y = him.act() == GateA7Thole.KNEEL || him.act() == GateA7Thole.DRAGGED ? 2.2 : 3.2;
         double[] to = {at.x + lx * Math.cos(yaw) - lz * Math.sin(yaw), at.y + y, at.z + lx * Math.sin(yaw) + lz * Math.cos(yaw)};
         if (runs) {
            // over the rail, and up after her
            lay(p, to, new double[]{m * (6 + since * .5), 1 + since * .5, since * .1}, 0, 0, -99);
            return;
         }
         double far = Math.sqrt(to[0] * to[0] + to[2] * to[2]);
         boolean tight = him.act() == GateA7Thole.HEAD || him.act() == GateA7Thole.CHAIN || him.act() == FloorMob.SLEEP;
         lay(p, new double[3], to, tight ? .2 : Math.max(.3, (26 - far) * .16), 0, -1.85);
         return;
      }
      int whale = state / 10, spot = state % 10;
      double[] own = {m * this.off(prop, 0), this.off(prop, 1), this.off(prop, 2)};
      chain(p, whale, spot, runs, mood(), since, clock(), own, m);
   }

   private double off(FloorProp prop, int axis) {
      Vec3 o = this.heart == null ? Vec3.ZERO : this.heart;
      return axis == 0 ? prop.getX() - o.x : axis == 1 ? prop.getY() - o.y : prop.getZ() - o.z;
   }

   static void chain(DeepArt.Pose p, int whale, int spot, boolean runs, int mood, double since, double clock, double[] own, int m) {
      int does = whale == GateA7Paths.MOTHER ? mood == TIGHT ? GateA7Paths.HAULED : mood >= SINGS ? GateA7Paths.SINGS : GateA7Paths.TIED : runs ? GateA7Paths.OUT : GateA7Paths.TIED;
      double t = runs ? Math.min(since, GateA7Paths.RUNS) : whale == GateA7Paths.MOTHER ? shown != null ? 999 : moodSince() : 0;
      double[] b = GateA7Paths.band(whale, GateA7Paths.at(whale, does, spot, t, clock));
      double[] to = {m * (b[0] - own[0]), b[1] - own[1], b[2] - own[2]};
      double fall = runs && (since > GateA7Paths.RUNS || mood == END) ? since - (mood == END ? 0 : GateA7Paths.RUNS) : 0;
      if (fall > 44) {
         none(p, 0);
         return;
      }
      lay(p, new double[3], to, whale == GateA7Paths.MOTHER && does != GateA7Paths.TIED ? .3 : 1.6 + (runs ? 1.4 * Math.sin(since * 1.7) : 0), runs ? since * 1.4 % 2 : 0, -99);
      if (fall > 0) {
         for (int i = 0; i < LINKS; i++) {
            // from the whale's end first
            float f = (float)Math.max(0, fall - (LINKS - i) * .3F);
            p.move("k" + i, 0, -f * f * .045F, 0);
         }
      }
   }

   private static void none(DeepArt.Pose p, int from) {
      for (int i = from; i < LINKS; i++) {
         p.hide("k" + i);
      }
   }

   /** Lays the links from one place to another, sagging so far, no lower than a floor. */
   private static void lay(DeepArt.Pose p, double[] a, double[] b, double sag, double shift, double floor) {
      double dx = b[0] - a[0], dy = b[1] - a[1], dz = b[2] - a[2], l = Math.sqrt(dx * dx + dy * dy + dz * dz) + sag * .6;
      int n = Math.min(LINKS, (int)Math.ceil(l));
      double[] last = null;
      for (int i = 0; i <= n; i++) {
         double t = Math.min(1, (i + shift / 2 % 1) / n), y = Math.max(floor, a[1] + dy * t - sag * 4 * t * (1 - t));
         double[] at = {a[0] + dx * t, y, a[2] + dz * t};
         if (last != null) {
            double x = at[0] - last[0], h = at[1] - last[1], z = at[2] - last[2], f = Math.hypot(x, z);
            p.move("k" + (i - 1), (float)last[0], (float)last[1], (float)last[2]).turn("k" + (i - 1), (float)-Math.toDegrees(Math.atan2(h, f)), (float)Math.toDegrees(Math.atan2(x, z)), 0)
               .size("k" + (i - 1), 1, 1, (float)Math.max(.05, Math.sqrt(x * x + h * h + z * z)));
         }
         last = at;
      }
      none(p, n);
   }

   // ---------------------------------------------------------------- things

   @Override
   void pose(FloorProp prop, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int state, float since) {
      switch (shape) {
         case "hall" -> this.hall(prop, p, age, state);
         case "mother", "kin" -> this.whale(p, age, state, since);
         case "chain" -> this.chain(prop, p, partial, age, state, since);
         default -> thing(shape, p, age, state, since);
      }
   }

   static void thing(String shape, DeepArt.Pose p, float age, int state, float since) {
      switch (shape) {
         case "pin" -> {
            float jump = state == 0 ? 0 : .22F * hold(since, 0, 2, 3, 8);
            if (state < 3) {
               float size = 1 + .07F * sin(age * .12F) + .35F * hold(since, 0, 2, 3, 12) * Math.min(1, state);
               p.move("pin", 0, state * .3F + jump, 0).turn("pin", 0, state * 40, state == 0 ? 0 : 2 * sin(age * 1.3F)).turn("ring", 0, age * .9F, 0).size("ring", size, 1, size);
            } else {
               // out, over a head, and away
               p.move("pin", .02F * since, .6F + since * .42F - since * since * .011F, .03F * since).turn("pin", since * 26, 0, since * 17);
               float s = 1 + since * .12F;
               if (since > 26) {
                  p.hide("ring");
               } else {
                  p.size("ring", s, 1, s);
               }
               if (since > 44) {
                  p.hide("pin");
               }
            }
         }
         case "brow" -> {
            float s = ramp(since, 0, 10) * (1 + .06F * sin(age * .15F));
            if (state == 2) {
               s = 1 + since * .1F;
               p.move("motes", 0, since * .16F, 0);
               if (since > 12) {
                  p.hide("ring").hide("motes");
               }
            }
            p.size("ring", s, 1, s).turn("ring", 0, -age, 0).turn("motes", 0, age * 2, 0).move("motes", 0, .2F * sin(age * .08F), 0);
         }
         case "iron" -> {
            if (state >= 400) {
               // down out of the dark, and it stays
               float t = Math.min(1, since / 29), lean = 5 + 8 * hash(state, 3);
               p.move("iron", 0, 2.5F + 46 * (1 - t * t) - (since > 214 ? (since - 214) * .2F : 0), 0).turn("iron", 90 + (since > 29 ? lean + 5 * sin((since - 29) * 1.3F) * (float)Math.exp(-(since - 29) * .14F) : 0), 0, 0);
            } else if (state >= 200) {
               float far = Math.min(state - 200, since * 2.4F);
               p.move("iron", 0, 0, far).turn("iron", 0, 0, since * 40);
               if (since * 2.4F > state - 200 + 1) {
                  p.hide("iron");
               }
            }
         }
         case "cask" -> {
            if (state == 300) {
               float t = Math.min(1, since / 24);
               p.move("cask", 0, 30 * (1 - t * t), 0).turn("cask", since * 13, since * 5, 0);
               if (since > 25) {
                  p.hide("cask");
               }
            } else if (state >= 100) {
               float far = (float)GateA7Thole.casks(since - 4);
               p.move("cask", 0, .07F * Math.abs(sin(far * .9F)), far).turn("cask", far * 54.6F, 0, 3 * sin(far * .7F));
               if (far > state - 100) {
                  p.hide("cask");
               }
            }
         }
         case "anchor" -> {
            // the more of it is broken, the slower it goes
            p.turn("bars", state > 60 ? 1.6F * sin(age * .9F) : 0, age * (2.4F - state * .016F), 0).turn("glow", 0, -age * .4F, 0);
            for (int k = 0; k < 6; k++) {
               if (state < 12 + k * 15) {
                  p.hide("crack" + k);
               }
            }
         }
         case "bottle" -> {
            if (state == 0) {
               float s = 1 + .3F * sin(age * .11F);
               p.size("spark", s, s, s).move("spark", .03F * sin(age * .05F), .03F * sin(age * .07F), .03F * sin(age * .06F + 1));
            } else {
               float c = ramp(since, 0, 8), t = Math.max(0, since - 10);
               p.move("cork", .26F * c, .3F * sin(c * Mth.PI) - .5F * c, .1F * c).turn("cork", 0, 0, 100 * c);
               p.move("spark", .3F * sin(t * .13F), .004F * t * t + .02F * t, .3F * sin(t * .11F)).size("spark", 1 + t * .03F, 1 + t * .03F, 1 + t * .03F);
               if (t > 130) {
                  p.hide("spark");
               }
            }
         }
         case "coat" -> p.size("coat", 1, ramp(since, 0, 9), 1);
         default -> {
         }
      }
   }

   @Override
   void pose(FloorMob mob, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int act, float t, float walk, float step, float dying) {
      float cast = 14;
      if (mob instanceof GateA7Thole && this.heart != null) {
         cast = (float)GateA7Thole.cast(mob.getX() - this.heart.x, mob.getZ() - this.heart.z, mob.yBodyRot)[0];
         this.leans |= act == GateA7Thole.HEAD && t > 14 && t < GateA7Thole.FIRST_RUN + GateA7Thole.NEXT_RUN + GateA7Thole.RUNS;
      }
      GateA7Poses.pose(mob::flag, phase(), mob.getId(), cast, shape, p, age, act, t, walk, step, dying);
   }

   // ---------------------------------------------------------------- its air

   private static final int[] NIGHT = {0x0B1226, 0x111D36, 0x17294A, 0x0A132A, 0x040713}, WINE = {0x24101C, 0x35162A, 0x451C34, 0x240E22, 0x10060F}, DAY = {0xC9CFDC, 0xE9DDD6, 0xF6D9C6, 0xA9C4DC, 0x6F98C2};

   private static int fade(int colour, float share) {
      return (int)(255 * Math.clamp(share, 0, 1)) << 24 | colour & 0xFFFFFF;
   }

   /** How loud the song is now, as light: slow, and never quite the same twice. */
   private static float voice() {
      float t = shown != null ? 40 : (float)clock();
      float v = .62F + .2F * sin(t * Mth.TWO_PI / 240) + .13F * sin(t * Mth.TWO_PI / 96 + 1);
      return mood() == SINGS ? v * 1.25F : mood() == END ? .8F + .5F * hold(moodSince(), GateA7Paths.SING - 10, GateA7Paths.SING + 30, GateA7Paths.GO, GateA7Paths.DARK) : v;
   }

   @Override
   void sky(GateSky sky) {
      float day = morning(), lights = lights(), voice = voice();
      int mood = mood();
      boolean red = red(), dark = dark();
      int[] dome = (red ? WINE : NIGHT).clone();
      for (int i = 0; i < dome.length; i++) {
         dome[i] = GateSky.mix(dome[i], DAY[i], day);
      }
      sky.roll(this.lean());
      sky.dome(dome);
      float dawn = mood == END ? ramp(moodSince(), GateA7Paths.DARK - 10, GateA7Paths.DAWN + 30) : 0;
      if (dawn > 0) {
         sky.bank(-2, 7, 3, fade(0xE88A8A, dawn * .4F * (1 - day * .5F)), .05, 4);
         sky.disc(118, 2 + 5 * day, 2.3, fade(0xFFF2DC, day), 14, fade(0xFFC9A0, day * .6F));
      }
      if (day < .9F) {
         sky.stars(900, fade(0xE4EEFF, 1 - day), .36);
      }
      if (lights < .02F) {
         return;
      }
      int foot = red ? 0xFF4A56 : 0x3CF0A0, top = red ? 0xFF8FB4 : 0xA45CFF, thread = 0xFF7FC8;
      if (dark) {
         // one thin band, low in the north
         sky.curtain(120, 240, 7, 15, fade(foot, .4F * voice * lights), 3, .3, 3);
         sky.curtain(118, 242, 11, 24, fade(top, .26F * voice * lights), 3, .3, 3);
         return;
      }
      boolean tight = mood == TIGHT;
      float in = mood == END ? hold(moodSince(), 60, GateA7Paths.SING + 20, GateA7Paths.GO, GateA7Paths.GO + 60) : 0;
      // four curtains, each a green foot and a violet head behind it; the time limit takes them one after another
      double[][] hangs = {{128, 262, 15, 38, 3}, {-20, 96, 19, 44, 4}, {212, 330, 24, 52, 5}, {60, 190, 34, 66, 6}};
      for (int i = 0; i < hangs.length; i++) {
         double[] h = hangs[i];
         float on = lights * Math.clamp(this.drawn * 4 - (3 - i), 0, 1) * voice * (1 - .12F * i);
         if (on < .02F) {
            continue;
         }
         double low = h[2] - 9 * in, high = h[3] + (tight ? 7 : 0) + 14 * in, wide = 26 * in;
         float green = tight ? .42F : .88F, violet = tight ? .92F : .70F;
         sky.curtain(h[0] - 3 - wide, h[1] + 3 + wide, low + 9, high + 17, fade(top, violet * on), h[4], .24 + .05 * i, 11 + i);
         sky.curtain(h[0] - wide, h[1] + wide, low, high, fade(foot, green * on), h[4], .24 + .05 * i, 11 + i);
         if (mood == SINGS || in > .1F) {
            sky.curtain(h[0] + 6, h[1] - 6, low + 4, low + 13, fade(thread, .45F * on), h[4] + 1, .3 + .05 * i, 31 + i);
         }
      }
   }

   @Override
   int fog() {
      return GateSky.mix(red() ? 0x3A1629 : 0x14223F, 0xEBDCD6, morning()) & 0xFFFFFF;
   }

   @Override
   float fogNear() {
      return 46;
   }

   @Override
   float fogFar() {
      return 300 + 160 * morning();
   }

   /** The light of the curtains and of the lamps. The deck always stays readable. */
   @Override
   void light(float lit, float sky, Vector3f c) {
      float day = morning(), low = lights(), voice = shown != null ? 0 : .05F * (voice() - .6F);
      Vector3f night = red() ? new Vector3f(.66F, .44F, .48F) : mood() == TIGHT ? new Vector3f(.52F, .48F, .74F) : mood() == SINGS ? new Vector3f(.52F, .70F, .74F) : new Vector3f(.43F, .61F, .66F);
      if (dark()) {
         night.mul(.72F);
      }
      // where no sky is seen it is a little darker, never black
      night.mul((.62F + .38F * sky) * (.72F + .28F * low));
      c.set(night.x + voice + (1.10F - night.x) * lit * .92F, night.y + voice + (.92F - night.y) * lit * .82F, night.z + voice + (.68F - night.z) * lit * .72F);
      c.lerp(new Vector3f(1.0F, .95F, .90F), day);
      c.set(Math.max(c.x, .38F), Math.max(c.y, .38F), Math.max(c.z, .38F));
   }
}
