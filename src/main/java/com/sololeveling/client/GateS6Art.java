package com.sololeveling.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.sololeveling.FloorMob;
import com.sololeveling.FloorProp;
import com.sololeveling.GateLord;
import com.sololeveling.GateRoll;
import com.sololeveling.GateS6;
import com.sololeveling.GateS6Forms;
import com.sololeveling.GateS6Forms.Form;
import com.sololeveling.GateS6Rig;
import com.sololeveling.GateS6Rig.Key;
import com.sololeveling.GateS6Thole;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.world.entity.Entity;
import org.joml.Vector3f;

/**
 * How gate s6 moves, and its air. Everybody here stands by {@link GateS6Rig} and strikes by {@link GateS6Forms}, the table the
 * server strikes by. Until his third phase nothing moves that is not alive; then the wind comes out of the west.
 */
final class GateS6Art extends FloorArt {
   private static final float[] OUT = new float[GateS6Rig.OUT];
   private static final String[] HELD = {null, "w_long", null, "w_great", "w_needle", "w_scab", "w_own"};
   private static final String[] TAIL = names("tail", 15), END = names("end", 9), HAIR = names("hair", 5), KNOTS = names("knots", 4), NEAR = names("n", GateS6.swordsNear()), RINGS = names("ring", 12), GIANTS = names("g", 11),
      CLOTHS = names("cloth", 11), BODIES = names("b", GateS6.companySize()), MEN = names("c", GateS6.companySize()), FLAMES = names("f", 40), HEDGE = names("h", 14), TRAILS = names("trail", 5);

   private static String[] names(String what, int many) {
      String[] all = new String[many];
      for (int i = 0; i < many; i++) {
         all[i] = what + i;
      }
      return all;
   }

   // ---------------------------------------------------------------- its air

   private static int faded(int colour, double share) {
      return (int)((colour >>> 24) * Math.clamp(share, 0.0, 1.0)) << 24 | colour & 0xFFFFFF;
   }

   private static float night() {
      return mood() == 3 ? ramp(moodSince(), 40, 236) : 0.0F;
   }

   /** From 0 to 1: how far the sun has sunk in his third phase, which takes four minutes. */
   private static float sinks() {
      return mood() == 2 ? Math.min(1.0F, moodSince() / 4800.0F) : mood() == 3 ? 0.6F : 0.0F;
   }

   private static boolean red() {
      GateRoll.Roll roll = roll();
      return mood() == 1 || roll != null && roll.red();
   }

   /** How hard the wind blows, 0 to 1. It holds its breath before his great blow from above ({@code hush}). */
   private static float wind(float hush) {
      float since = moodSince();
      return mood() == 2 ? ramp(since, 4, 70) * (1 - hush) : mood() == 3 ? 1 - ramp(since, 0, 12) : 0.0F;
   }

   @Override
   void sky(GateSky sky) {
      float night = night(), sunk = sinks(), since = moodSince();
      int mood = mood();
      boolean red = red();
      int[] evening = red ? new int[] {0x1E0E12, 0x5A2A26, 0xE0744A, 0x7A3440, 0x2A1626} : new int[] {0x6A5238, 0xB08A5A, 0xF2C988, 0x8E9CB0, 0x4E6484};
      int[] late = red ? new int[] {0x14090E, 0x441C1E, 0xD0502E, 0x5C2436, 0x1C1020} : new int[] {0x4E3A30, 0x966642, 0xF0A25C, 0x6E7898, 0x36476A}, dark = {0x04060E, 0x0A1024, 0x1A2747, 0x0E1735, 0x060A1E};
      int[] now = new int[5];
      for (int i = 0; i < 5; i++) {
         now[i] = GateSky.mix(GateSky.mix(evening[i], late[i], sunk), dark[i], night) & 0xFFFFFF;
      }
      sky.dome(now);
      if (night > 0.2F) {
         // one for every sword, the ring it came from above it
         sky.stars(999, 0xFFF4F0E0, 0.1 + 0.35 * ramp(since, GateS6.LIGHTS + 20, GateS6.LAST) * night);
         float his = ramp(since, GateS6.LAST + 4, GateS6.LAST + 30);
         sky.disc(180, 56, 0.5 * his, faded(0xFFFFFFFF, his), 5 * his, faded(0x80FFF6DC, his));
      }
      double high = 15 - 9 * sunk - (mood == 3 ? 22 * ramp(since, 10, 120) : 0);
      if (high > -9) {
         int body = red ? 0xFFFF5038 : 0xFFFFF0CC, halo = red ? 0x60FF3A20 : 0x58FFDFA0;
         sky.disc(180, high, 13, 0x00FFE0A0, 24, faded(halo, 0.55));
         sky.disc(180, high, 7, body, 12, halo);
      }
      double drift = mood == 2 ? 0.16 : 0;
      int cloud = red ? 0x707A2A30 : 0x60FFE6C0, under = red ? 0x80401420 : 0x58A08C98;
      sky.bank(9, 14, 3, GateSky.mix(under, 0x30101A34, night), drift, 5);
      sky.bank(20, 26, 5, GateSky.mix(cloud, 0x28182444, night), drift * 0.7, 11);
      sky.bank(34, 39, 6, GateSky.mix(faded(cloud, 0.6), 0x18182444, night), drift * 0.5, 17);
   }

   @Override
   int fog() {
      int day = red() ? 0xA85038 : 0xD6A86C;
      return GateSky.mix(GateSky.mix(day, red() ? 0x8A3A2C : 0xC08458, sinks()), 0x16203C, night()) & 0xFFFFFF;
   }

   @Override
   float fogNear() {
      return 60.0F;
   }

   @Override
   float fogFar() {
      return 260.0F;
   }

   @Override
   void light(float lit, float sky, Vector3f colours) {
      colours.set(0.44F + 0.62F * lit, 0.38F + 0.55F * lit, 0.40F + 0.44F * lit);
      if (red()) {
         colours.mul(1.06F, 0.86F, 0.84F);
      }
      colours.lerp(new Vector3f(0.36F + 0.4F * lit, 0.42F + 0.4F * lit, 0.60F + 0.4F * lit), night());
   }

   // ---------------------------------------------------------------- stances, one flowing into the next

   /** How somebody stood when they last did something else, so that no stance jumps. */
   private static final class Flow {
      int act = -1;
      Key from, now;
      float began;
      float held;
   }

   private static final Map<Entity, Flow> FLOWS = new WeakHashMap<>();

   /** From what it did before into this, over so many ticks. */
   private static Key flow(Entity who, int act, float t, float age, float over, Key key) {
      Flow flow = FLOWS.computeIfAbsent(who, e -> new Flow());
      if (flow.act != act) {
         flow.from = flow.now;
         flow.act = act;
         flow.began = age - Math.min(t, 1.0F);
      }
      float in = (age - flow.began) / over;
      if (flow.from != null && in < 1 && in >= 0) {
         key = flow.from.to(key, in * in * (3 - 2 * in));
      } else {
         flow.from = null;
      }
      flow.now = key;
      return key;
   }

   private static void apply(DeepArt.Pose p, Key key, double size) {
      float[] o = GateS6Rig.solve(key, OUT);
      String[] joints = GateS6Rig.JOINTS;
      for (int i = 0; i < joints.length; i++) {
         p.turn(joints[i], o[i * 3], o[i * 3 + 1], o[i * 3 + 2]);
      }
      int m = joints.length * 3;
      float f = (float)(size / 16);
      p.move("body", o[m] * f, o[m + 1] * f, o[m + 2] * f).turn("root", 0, o[m + 3], 0);
   }

   private static Key breath(Key key, float age, float deep) {
      Key k = key.copy();
      k.k[Key.CROUCH] += deep * 0.35F * sin(age * 0.05F);
      k.k[Key.LEAN] += deep * 0.8F * sin(age * 0.05F + 0.6F);
      k.k[Key.RP + 1] += deep * 0.3F * sin(age * 0.05F - 0.5F);
      return k;
   }

   /**
    * Cloth that hangs from a body, blown to the east by {@code blow}: which way that is for a body turned by {@code yaw}
    * is worked out here. {@code sway}: how much it swings with the steps.
    */
   private static void cloth(DeepArt.Pose p, String[] names, int many, float yaw, float blow, float walk, float step, float age, int seed) {
      // the entity's yaw 0 looks at +z; east is +x
      float a = (yaw) * 0.017453F, x = net.minecraft.util.Mth.cos(a), z = -net.minecraft.util.Mth.sin(a);
      float flap = blow * (1 + 0.14F * sin(age * 0.33F + seed));
      for (int i = 0; i < many; i++) {
         float own = flap * (0.8F + 0.2F * sin(age * 0.41F + i * 1.7F)), swing = walk * (9 + 5 * sin(step * 6.2832F * 2 + i));
         p.turn(names[i], -z * own * 46 + swing, 0, x * own * 46 + 1.6F * walk * sin(step * 6.2832F + i));
      }
   }

   // ---------------------------------------------------------------- creatures

   @Override
   void pose(FloorMob mob, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int act, float t, float walk, float step, float dying) {
      float yaw = net.minecraft.util.Mth.rotLerp(partial, mob.yBodyRotO, mob.yBodyRot), turns = step / 6.2832F;
      if (mob instanceof GateS6Thole he) {
         this.thole(p, he, partial, age, act, t, walk, turns, yaw);
         return;
      }
      Form form = GateS6Forms.of(shape, act);
      double size = GateS6.scale(shape);
      Key rest = GateS6Forms.stance(switch (shape) {
         case "magpie" -> "twin";
         case "lender" -> "empty";
         case "answerer" -> "shield";
         case "sunderer" -> "great";
         case "quick" -> "hat";
         default -> "long";
      });
      Key key;
      float over = 5, own = age + mob.getId() * 17;
      boolean kneels = mob.flag(1);
      if (act == FloorMob.SLEEP) {
         key = kneels ? breath(GateS6Forms.stance("kneel"), own * 0.5F, 0.6F) : practise(shape, mob.level().getGameTime() + partial, rest, mob.getId());
         over = 8;
      } else if (act == FloorMob.WAKE) {
         // in the middle of the stroke, for ten ticks nothing; then the salute
         Key asleep = kneels ? GateS6Forms.stance("kneel") : practise(shape, mob.level().getGameTime() + partial - t, rest, mob.getId());
         key = t < 10 ? asleep : asleep.to(GateS6Forms.stance("salute"), ramp(t, 10, 17)).to(rest, ramp(t, 21, 26));
         over = 1;
      } else if (act == FloorMob.REEL) {
         key = breath(GateS6Forms.stance("reel"), age * 4, 1.4F);
         over = 4;
      } else if (form != null) {
         key = form.at(t);
         over = 4;
         if ("sunderer".equals(shape) && act == 12) {
            // he runs with it behind him
            float run = hold(t, 5, 9, 29, 33);
            key = key.to(GateS6Forms.walk(GateS6Forms.stance("great"), turns, 1), run * 0.8F);
         }
      } else if ("answerer".equals(shape) && act == 10) {
         key = GateS6Forms.walk(rest, turns, Math.min(1, walk));
      } else {
         key = GateS6Forms.walk(breath(rest, own, 1), turns, Math.min(1, walk));
      }
      if (dying > 0) {
         // to the knees, and then only cloth
         float down = ramp(dying, 0, 0.5F);
         key = key.to(GateS6Forms.stance("kneel"), down);
         float gone = ramp(dying, 0.45F, 1);
         p.size("root", 1 + 0.25F * gone, 1 - 0.92F * gone, 1 + 0.25F * gone);
      }
      apply(p, flow(mob, act, t, age, over, key), size);
      boolean open = mob.flag(0);
      if (open) {
         float beat = 1 + 0.12F * sin(t * 0.9F);
         p.size("flare", beat, beat, 1).mode("flare", 0);
      } else {
         p.hide("flare");
      }
      if (dying > 0.3F) {
         p.mode("wound", 2);
      }
      int tails = switch (shape) {
         case "magpie" -> 14;
         case "sunderer" -> 15;
         case "novice" -> 6;
         case "answerer" -> 8;
         default -> 9;
      };
      // the coats stand to the east in a wind that has stopped; woken, they fall
      float still = act == FloorMob.SLEEP ? 0.55F : act == FloorMob.WAKE ? 0.55F * (1 - ramp(t, 8, 26)) : 0;
      cloth(p, TAIL, tails, yaw - key.k[Key.YAW], still, walk, turns, still > 0 ? 0 : age, mob.getId());
      switch (shape) {
         case "lender" -> {
            // what he throws is in his hand only as long as he has it
            boolean has = form != null && t > 5 && (act == 12 || t < form.last().at());
            if (!has) {
               p.hide("w_long");
            }
         }
         case "quick" -> {
            p.turn("ribbon", 6 + 24 * walk, 0, 3 * sin(age * 0.1F));
            boolean bare = form != null && (act == 12 ? t > 10 && t < form.end - 8 : t > form.hits[0].at() - 2 && t < form.end - (act == 11 ? 14 : 8));
            if (!bare) {
               // in its sheath: the hilt is all that is seen
               p.size("w_quick", 1, 0.02F, 1);
            }
         }
         default -> {
         }
      }
   }

   /** What a sleeper does: the stroke that lost the duel, slowly; the novices all at once. */
   private static Key practise(String shape, float clock, Key rest, int seed) {
      if ("novice".equals(shape)) {
         float t = clock % GateS6.BEAT;
         return GateS6Forms.of(shape, 10).at(Math.min(t, 33.9F));
      }
      Form form = GateS6Forms.of(shape, switch (shape) {
         case "answerer" -> 12;
         case "lender", "quick" -> 11;
         default -> 10;
      });
      float loop = form.end * 2.4F + 50, t = (clock + seed * 23) % loop;
      return t < form.end * 2.4F ? form.at(t / 2.4F) : rest;
   }

   // ---------------------------------------------------------------- himself

   private static String carries(int held) {
      return switch (held) {
         case GateS6Thole.LONG -> "long";
         case GateS6Thole.TWIN -> "twin";
         case GateS6Thole.GREAT -> "great";
         case GateS6Thole.NEEDLE -> "needle";
         case GateS6Thole.SCABBARD -> "scabbard";
         case GateS6Thole.OWN -> "own";
         default -> "empty";
      };
   }

   private static void hands(DeepArt.Pose p, int held) {
      for (int i = 1; i < HELD.length; i++) {
         if (HELD[i] != null && i != held) {
            p.hide(HELD[i]);
         }
      }
      if (held != GateS6Thole.TWIN) {
         p.hide("w_twinR").hide("w_twinL");
      }
   }

   private void thole(DeepArt.Pose p, GateS6Thole he, float partial, float age, int act, float t, float walk, float turns, float yaw) {
      int held = he.held(), phase = he.phase();
      Key rest = breath(GateS6Forms.stance(carries(held)), age, 1), key;
      float over = 5, hush = 0;
      boolean quiet = false;
      Form form = GateS6Forms.of("thole", act);
      switch (act) {
         case FloorMob.SLEEP -> key = GateS6Forms.stance("kneel");
         case FloorMob.WAKE -> {
            key = GateS6Forms.stance("kneel").to(GateS6Forms.stance("upright"), ramp(t, 2, 24)).to(GateS6Forms.stance("salute"), ramp(t, 34, 42)).to(rest, ramp(t, 52, 60));
            // from one to the next of them
            key.k[Key.LOOK] += 34 * hold(t, 22, 26, 27, 31) - 30 * hold(t, 27, 31, 32, 37);
         }
         case FloorMob.REEL -> {
            key = breath(GateS6Forms.stance("reel"), age * 4, 1.2F);
            over = 4;
         }
         case GateS6Thole.GUARD -> key = GateS6Forms.walk(GateS6Forms.stance("brow"), turns, Math.min(1, walk));
         case GateS6Thole.OPEN -> key = breath(GateS6Forms.stance("upright"), age, 2);
         case GateS6Thole.KNEE -> key = breath(GateS6Forms.stance("kneel"), age * 3, 2).to(rest, ramp(t, 48, 60));
         case GateS6Thole.NOD -> {
            key = GateS6Forms.stance("upright").to(rest, ramp(t, 14, 22));
            key.k[Key.NOD] += 26 * hold(t, 3, 8, 10, 15);
         }
         case GateS6Thole.HILL -> {
            key = breath(GateS6Forms.stance("lift"), age, 1.5F);
            over = 14;
         }
         case GateS6Thole.QUIET -> {
            quiet = true;
            key = quietly(t);
            over = 10;
         }
         case GateLord.TURN -> {
            if (phase < 3) {
               key = GateS6Forms.stance("upright").to(GateS6Forms.stance("shed"), hold(t, 4, 14, 24, 34));
            } else {
               key = GateS6Forms.stance("upright").to(GateS6Forms.stance("sheathing"), hold(t, 6, 18, 27, 34)).to(rest, ramp(t, 32, 48));
               key.k[Key.TURN] = 0;
            }
            over = 7;
         }
         default -> {
            if (form != null) {
               key = form.at(t);
               over = act == GateS6Thole.ANSWER ? 3 : 4;
               if (act == GateS6Thole.OWN_A) {
                  hush = hold(t, 31, 36, 53, 58);
               }
            } else {
               key = GateS6Forms.walk(rest, turns, Math.min(1, walk));
            }
         }
      }
      apply(p, flow(he, act, t, age, over, key), GateS6.scale("thole"));
      hands(p, held);
      dressed(p, phase >= 2, act == GateLord.TURN && phase == 2 ? t : 99);
      this.own(p, phase >= 3 && held == GateS6Thole.OWN, quiet);
      p.hide("wound");
      float blow = 0.62F + 0.38F * wind(hush);
      coat(p, yaw - key.k[Key.TURN] - key.k[Key.YAW], phase >= 3 ? blow : 0.62F, phase >= 3 && wind(hush) > 0, walk, turns, age);
   }

   /** The quiet cut: low and shut, once across, and the sword goes home slowly. */
   private static Key quietly(float t) {
      Form draw = GateS6Forms.of("quick", 10);
      Key low = GateS6Forms.stance("low");
      int first = GateS6Forms.QUIET, more = GateS6Forms.QUIET_MORE;
      int n = Math.clamp((int)((t - first + more - 6) / more), 0, 2);
      float since = t - first - n * more;
      if (since < -4) {
         return low;
      }
      Key cut = draw.at(Math.clamp(26 + since, 21, 30));
      return since < 0 ? low.to(cut, (since + 4) / 4) : cut.to(low, ramp(since, 10, 22));
   }

   private static void dressed(DeepArt.Pose p, boolean bare, float t) {
      if (!bare) {
         return;
      }
      if (t > 40) {
         p.hide("mantle");
         return;
      }
      // it slides from his shoulder and goes out as it falls
      float off = ramp(t, 14, 38);
      p.move("mantle", 0.9F * off, -1.5F * off * off, 0.2F * off).turn("mantle", 0, 30 * off, -46 * off).size("mantle", 1 - 0.5F * off * off, 1 - 0.7F * off * off, 1 - 0.5F * off * off);
   }

   /** His own sword: at his back until he draws it, in his left hand while he waits to draw it again. */
   private void own(DeepArt.Pose p, boolean drawn, boolean quiet) {
      if (!drawn) {
         p.hide("w_sheathL");
         return;
      }
      p.hide("ownhilt");
      if (quiet) {
         p.hide("sheath");
      } else {
         p.hide("w_sheathL");
      }
   }

   private static void coat(DeepArt.Pose p, float yaw, float blow, boolean alive, float walk, float turns, float age) {
      cloth(p, TAIL, 9, yaw, blow, walk, turns, alive ? age : 0, 0);
      float a = yaw * 0.017453F, x = net.minecraft.util.Mth.cos(a), z = -net.minecraft.util.Mth.sin(a), flap = alive ? sin(age * 0.5F) : 0.2F;
      for (int i = 0; i < 9; i++) {
         float own = blow * (16 + 10 * (alive ? sin(age * 0.5F - 1 + i * 1.7F) : 0.3F));
         p.turn(END[i], -z * own, 0, x * own);
      }
      p.turn("sash", -z * blow * 58 + 6 * flap, 0, x * blow * 58);
      for (int i = 0; i < 5; i++) {
         float own = blow * (i == 0 ? 34 : 9 + 5 * (alive ? sin(age * 0.45F - i) : 0.2F));
         p.turn(HAIR[i], -z * own, 0, x * own);
      }
      for (int i = 0; i < 4; i++) {
         float own = blow * (18 + 6 * (alive ? sin(age * 0.6F + i * 2) : 0));
         p.turn(KNOTS[i], -z * own, 0, x * own);
      }
   }

   // ---------------------------------------------------------------- things

   @Override
   void pose(FloorProp prop, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int state, float since) {
      switch (shape) {
         case "vigil" -> vigil(p, prop.getYRot(), state, since, age);
         case "hall" -> {
            float wind = wind(0);
            p.turn("grass", 0, 0, 0);
            if (state == 1) {
               // each ring goes under when its light has left it
               for (int i = 0; i < RINGS.length; i++) {
                  float gone = ramp(since, (float)(i * 7.5 / GateS6.SPREADS) + 6, (float)(i * 7.5 / GateS6.SPREADS) + 46);
                  p.move(RINGS[i], 0, -2.9F * gone, 0);
                  if (gone >= 1) {
                     p.hide(RINGS[i]);
                  }
               }
            }
            if (wind > 0) {
               p.move("grass", 0.05F * wind * sin(age * 0.16F), 0, 0.03F * wind * sin(age * 0.11F));
            }
         }
         case "near" -> near(p, state, since);
         case "giants" -> {
            float wind = wind(0);
            for (int i = 0; i < GIANTS.length; i++) {
               if (state == 1) {
                  float gone = ramp(since, i * 1.5F, 58 + i * 1.2F);
                  p.move(GIANTS[i], 0, -30 * gone * gone, 0);
               }
               p.turn(CLOTHS[i], 0, 0, 14 * wind * sin(age * 0.13F + i * 2) + 5 * wind * sin(age * 0.37F + i));
            }
         }
         case "stand_long", "stand_twin", "stand_great", "stand_needle" -> {
            if (state == 2) {
               p.size("sword", 1, 1 - 0.98F * ramp(since, 12, 16), 1);
               if (since > 16) {
                  p.hide("sword");
               }
            } else if (state == 1) {
               p.turn("sword", 4 * sin(Math.min(since, 14)) * (1 - ramp(since, 8, 14)), 0, 84 * ramp(since, 0, 9)).move("sword", 0, 0.06F, 0);
            } else {
               p.size("sword", 1, 0.02F + 0.98F * ramp(since, 0, 12), 1);
            }
         }
         case "flung" -> flung(p, state, since, age);
         case "pale" -> pale(p, state, since);
         case "hedge" -> {
            for (int i = 0; i < HEDGE.length; i++) {
               if (state == 1) {
                  float side = i % 2 == 0 ? 1 : -1, down = ramp(since, i % 5, 12 + i % 5), under = ramp(since, 60, 110);
                  p.turn(HEDGE[i], 82 * down, 14 * side * down, 30 * side * down).move(HEDGE[i], 0, 0.1F * down - 0.8F * under, 0.5F * down);
                  if (under >= 1) {
                     p.hide(HEDGE[i]);
                  }
               }
            }
         }
         case "company" -> company(p, since);
         case "own" -> {
            if (state == 1) {
               p.mode("sword", since < 26 ? 0 : 3).move("sword", 0, -1.4F * ramp(since, 8, 26), 0);
            } else {
               p.move("sword", 0, 0.8F * (1 - ramp(since, 0, 5)), 0);
            }
         }
         case "candles" -> {
            int lit = (int)Math.ceil(Math.clamp(state, 0, 100) * 0.4);
            for (int i = 0; i < FLAMES.length; i++) {
               if (i * 17 % 40 >= lit) {
                  p.hide(FLAMES[i]);
               } else {
                  float f = 1 + 0.12F * sin(age * 0.55F + i * 2.1F) + 0.08F * sin(age * 1.3F + i);
                  p.size(FLAMES[i], 1, f, 1);
               }
            }
         }
         default -> {
         }
      }
   }

   /** He as he waits, and as he ends: he looks at the cut, bows to whoever gave it, and is gone from the feet up. */
   private static void vigil(DeepArt.Pose p, float yaw, int state, float since, float age) {
      Key key;
      if (state == 0) {
         key = breath(GateS6Forms.stance("kneel"), age * 0.52F, 1.2F);
         hands(p, 0);
         p.hide("wound").hide("w_sheathL");
      } else {
         Key up = GateS6Forms.stance("upright");
         key = GateS6Forms.stance("own").to(up, ramp(since, 0, 12));
         key.k[Key.NOD] += 22 * hold(since, 6, 12, 15, 21);
         key = key.to(GateS6Forms.stance("bow"), hold(since, GateS6.BOW, GateS6.BOW + 18, 72, 90));
         hands(p, 0);
         p.hide("mantle").hide("ownhilt").hide("w_sheathL");
         float gone = ramp(since, GateS6.GOES, GateS6.LIGHTS - 8);
         p.size("root", 1 - 0.5F * gone * gone, 1, 1 - 0.5F * gone * gone);
         // what hangs on a bone goes with it, so his body is the last of him
         String[] order = {"footR", "footL", "shinR", "shinL", "legR", "legL", "handR", "handL", "foreR", "foreL", "armR", "armL", "head", "body"};
         for (int i = 0; i < order.length; i++) {
            if (gone > (i + 1) / (order.length + 1.0F)) {
               p.hide(order[i]);
            }
         }
         if (gone > 0.35F) {
            p.hide("sash").hide("sheath");
            for (int i = 0; i < 9; i++) {
               p.hide(TAIL[i]).hide(END[i]);
            }
         }
         if (gone > 0.85F) {
            p.hide("wound");
            for (String hair : HAIR) {
               p.hide(hair);
            }
         }
      }
      apply(p, key, GateS6.scale("thole"));
      coat(p, yaw - key.k[Key.YAW], state == 0 ? 0.62F : 0.62F * (1 - ramp(since, 4, 30)), false, 0, 0, age);
   }

   private static void near(DeepArt.Pose p, int state, float since) {
      for (int i = 0; i < NEAR.length; i++) {
         double[] w = GateS6.sword(i);
         float far = (float)Math.hypot(w[0], w[2]), down = 0, under = 0;
         if (state == 1) {
            float at = (far - 21) * 4;
            down = ramp(since, at, at + 11);
         } else if (state >= 2) {
            down = state == 3 ? 1 : 0;
            float at = (float)(far / GateS6.SPREADS) + 6;
            under = ramp(since, at, at + 40);
         }
         if (down > 0) {
            // outwards, away from him
            float out = GateS6.lies(i) * down * down;
            p.turn(NEAR[i], out * (float)w[2] / far, 0, -out * (float)w[0] / far).move(NEAR[i], 0, 0.06F * down, 0);
         }
         if (under > 0) {
            p.move(NEAR[i], 0, -(state == 3 ? 0.6F : 2.9F) * under, 0);
            if (under >= 1) {
               p.hide(NEAR[i]);
            }
         }
      }
   }

   /** It is drawn where the server reckons it to be: straight on, at the pace it was given. */
   private static void flung(DeepArt.Pose p, int state, float since, float age) {
      boolean lit = state >= 1_000_000;
      int rest = state % 1_000_000;
      float speed = rest % 1000 / 100.0F, up = rest / 1000 - 90;
      float a = up * 0.017453F, gone = since * speed;
      p.turn("root", -up, 0, 0).move("root", 0, net.minecraft.util.Mth.sin(a) * gone, net.minecraft.util.Mth.cos(a) * gone);
      if (speed > 0) {
         p.turn("spin", 0, 0, age * 38);
         p.size("ribbon", 1, 1, 1.4F);
      } else {
         float rise = ramp(since, 0, 9);
         p.size("spin", rise, rise, rise);
      }
      if (lit) {
         p.size("edge", 1.25F, 1.25F, 1.02F);
      } else {
         p.hide("edge");
      }
   }

   /** Whoever he beat last strikes too, fourteen ticks after him: from above, or across. */
   private static void pale(DeepArt.Pose p, int state, float since) {
      float back = ramp(since, 0, 9), cut = ramp(since, 11.5F, 15), gone = ramp(since, 17, 25);
      float swing = -112 * back + 160 * cut;
      if (state == 1) {
         p.turn("arm", 0, 0, 90 * back);
         p.turn("sword", 0, 0, 0);
         p.turn("root", 0, 100 * back - 200 * cut, 0);
      } else {
         p.turn("arm", swing, 0, 0);
      }
      float s = (0.2F + 0.8F * ramp(since, 0, 5)) * (1 - gone);
      p.size("sword", s, s, 0.3F + 0.7F * s);
      boolean trail = since > 11 && since < 19;
      for (int i = 0; i < TRAILS.length; i++) {
         if (!trail) {
            p.hide(TRAILS[i]);
         }
      }
      if (since > 25) {
         p.hide("sword");
      }
   }

   /** They come up beside their swords, row after row, and bow when he has bowed; and go when he goes. */
   private static void company(DeepArt.Pose p, float since) {
      float bow = GateS6.BOW + 30 - GateS6.COME, goes = GateS6.LIGHTS - GateS6.COME;
      for (int i = 0; i < MEN.length; i++) {
         double[] at = GateS6.company(i);
         float row = Math.max(0, (float)Math.hypot(at[0], at[2]) - 22) * 0.9F, come = ramp(since, row * 0.4F, row * 0.4F + 14), leave = ramp(since, goes + row, goes + row + 26);
         float s = come * (1 - leave);
         if (s <= 0.01F) {
            p.hide(MEN[i]).hide(BODIES[i]);
            continue;
         }
         p.move(MEN[i], 0, -2.6F * (1 - s), 0);
         p.turn(BODIES[i], 46 * hold(since, bow + row * 0.5F, bow + row * 0.5F + 14, bow + row * 0.5F + 38, bow + row * 0.5F + 54), 0, 0);
      }
   }
}
